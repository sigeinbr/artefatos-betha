//no pis colocar valor fixo para pis sem valor
//https://atendimentocloud.movidesk.com/Ticket/Edit/67551

tipo = parametros.tipo.selecionado.valor
arquivo = parametros.arquivo.valor
ignorarCabecalho = parametros.ignorarCabecalho.selecionado.valor //vem true ou false
delimitador = parametros.delimitador.valor //padrao esta ;

competencia = parametros.competencia.valor // "2026-08"
tipoProcessamento = parametros.tipoProcessamento.selecionado.valor // "MENSAL" - so valida 1 competencia por vez
subTipoProcessamento = parametros.subTipoProcessamento.selecionado.valor // "INTEGRAL"
issValor = parametros.issValor.valor // 2.00 - aliquota de ISS informada pelo cliente, nao e fixa em lei
organogramaParam = parametros.organograma.selecionado.valor

urlBase = "https://pessoal.betha.cloud/service-layer/"
token = Variavel.TOKEN_FOLHA // TODO: confirmar nome da Variavel de chave de integracao cadastrada no sistema

// --- conversao de data texto "dd/M/yyyy" ou "d/M/yyyy" (sem zero a esquerda) -> objeto Data ---
converterData = { texto ->
  if (!texto) {
    return nulo
  }
  partes = texto.split('/')
  return Datas.data(partes[2].toInteger(), partes[1].toInteger(), partes[0].toInteger())
}

// --- competencia -> primeiro dia do mes, usado como fallback quando a linha nao traz data ---
// parametro vem como LocalDate, nao String - toString() antes do split
converterCompetenciaParaData = {
  partes = competencia.toString().split('-')
  return Datas.data(partes[0].toInteger(), partes[1].toInteger(), 1)
}

// --- conversao de valor monetario texto " R$ 2.500,00 " -> decimal ---
converterValor = { texto ->
  if (!texto) {
    return nulo
  }
  textoLimpo = texto.replace('R$', '').trim()
  if (textoLimpo == '') {
    return nulo
  }
  return Numeros.decimal(textoLimpo.replace('.', '').replace(',', '.'))
}

// --- busca(primeiro:true) sem resultado nao vem nulo, vem [:] (mapa vazio) - trata os dois casos aqui ---
registroExiste = { valor ->
  if (valor == nulo) {
    return false
  }
  if (valor instanceof Map) {
    return !valor.isEmpty()
  }
  if (valor instanceof List) {
    return !valor.isEmpty()
  }
  return true
}

// --- arquivo de retorno, mostra pro usuario o que foi importado/pulado/deu erro em cada linha ---
// com 'delimitador' configurado, cada .escrever() chamado antes do proximo novaLinha() ja entra
// separado por ';' automaticamente - nao precisa montar a string com join/interpolacao
arquivoRetorno = Arquivo.novo("retorno_${tipo}.csv", 'csv', [delimitador: ';'])
arquivoRetorno.escrever('CPF')
arquivoRetorno.escrever('Nome')
arquivoRetorno.escrever('Situacao')
arquivoRetorno.escrever('Lote')
arquivoRetorno.escrever('Payload')
arquivoRetorno.escrever('Mensagem')

// lote = id do lote retornado pela Service Layer no POST (resposta.json().id), pra conseguir rastrear depois
// payload = o que foi enviado no POST - so preenchido quando situacao é ERRO, pra conferir o que deu problema
// Payload/Mensagem ficam por ultimo no CSV - sao as respostas grandes, nao ajuda ter elas no meio da linha
registrarRetorno = { cpf, nome, situacao, payload, mensagem, lote ->
  payloadLimpo = payload ? payload.toString().replace(';', ',').replace('\n', ' ') : ''
  mensagemLimpa = mensagem ? mensagem.toString().replace(';', ',').replace('\n', ' ') : ''
  loteLimpo = lote ?: ''
  arquivoRetorno.novaLinha()
  arquivoRetorno.escrever("$cpf")
  arquivoRetorno.escrever("$nome")
  arquivoRetorno.escrever("$situacao")
  arquivoRetorno.escrever("$loteLimpo")
  arquivoRetorno.escrever("$payloadLimpo")
  arquivoRetorno.escrever("$mensagemLimpa")
}

// lotes aceitos pela SL ficam pendentes de confirmacao - so sabemos o resultado real depois do GET
lotesPendentes = []

// espera um lote terminar de processar e devolve o idGerado - usado quando o restante da linha
// (ex: montar o endereco da pessoa) depende do id criado por outro POST (bairro/logradouro),
// diferente do lotesPendentes (que so e conferido no final, sem bloquear o restante do script)
consultarLoteAteExecutar = { loteId ->
  se (loteId == nulo || loteId == '') {
    return [id: nulo, erro: 'id do lote vazio']
  }
  tentativas = 0
  aguardando = true
  idGeradoResultado = nulo
  mensagemErro = nulo
  while (aguardando && tentativas < 20) {
    sleep(3000)
    tentativas = tentativas + 1
    loteResposta = Http.servico(urlBase + "v1/api/pessoa/lotes/${loteId}").chaveIntegracao(token).GET()
    loteResposta.imprimir()
    se (loteResposta.sucesso()) {
      loteJson = loteResposta.json()
      se (loteJson.situacao == "EXECUTADO") {
        aguardando = false
        itemRetorno = loteJson.retorno[0]
        se (itemRetorno.situacao == "ERRO") {
          mensagemErro = itemRetorno.mensagem
        } senao {
          idGeradoResultado = itemRetorno.idGerado
        }
      }
    }
  }
  return [id: idGeradoResultado, erro: mensagemErro]
}

// --- localiza a remuneracao/folha calculada de uma pessoa - usado em ALTERAR_DATA_PAGAMENTO e CONFERENCIA ---
buscarRemuneracaoDaPessoa = { cpfLimpoParam ->
  dadosPessoaFisica = Dados.pessoal.v2.pessoaFisica.busca(criterio: Criterio.onde("cpf").igual(cpfLimpoParam), campos: "id, nome, cpf", primeiro: true)
  se (!registroExiste(dadosPessoaFisica)) {
    return [erro: "Pessoa nao encontrada para CPF $cpfLimpoParam"]
  }

  matricula = Dados.pessoal.v2.matriculas.busca(
    criterio: Criterio.onde("pessoa.cpf").igual(cpfLimpoParam).e("tipo").igual("AUTONOMO").e("situacao").igual("EM_SERVICO"),
    campos: "id",
    primeiro: true
  )
  se (!registroExiste(matricula)) {
    return [erro: "Matricula de autonomo nao encontrada para CPF $cpfLimpoParam"]
  }

  // sem delimitador aqui - com [delimitador: "'"] o filtro removia as aspas e nao batia (provavelmente o
  // tipo do campo na fonte nao e o que o delimitador esperava)
  filtroRemuneracoes = Criterio.onde("matricula.id").igual(matricula.id).e("competencia").igual(competencia.toString()).e("tipoProcessamento").igual(tipoProcessamento).e("subTipoProcessamento").igual(subTipoProcessamento)
  imprimir "filtroRemuneracoes: $filtroRemuneracoes"
  remuneracao = Dados.folha.v1.remuneracoes.buscaComEventos(
    criterio: filtroRemuneracoes,
    campos: "id, dataPagamento, totalBruto, valorLiquido, tipoProcessamento, subTipoProcessamento, competencia, eventos(id, tipo, valorReferencia, valorCalculado, codigoEvento, descricaoEvento, classificacaoEvento, configuracaoEventoId), matricula(pessoa(nome, id, cpf)), codigoMatricula(numero)",
    primeiro: true
  )
  // buscaComEventos sem resultado nao devolve [:] vazio (diferente do busca() comum) - devolve um mapa
  // com id: 0 e o resto nulo, por isso o registroExiste sozinho nao pega, precisa checar o id tambem
  se (!registroExiste(remuneracao) || remuneracao.id == nulo || remuneracao.id == 0) {
    return [erro: "Folha/remuneracao nao encontrada para a competencia $competencia"]
  }

  // dataPagamento vem como Date (ex: "Thu Aug 06 00:00:00 BRT 2026"), nao como String "yyyy-MM-dd" -
  // comparar direto com a data convertida do arquivo sempre dava diferente mesmo quando o dia era o mesmo.
  // remuneracao e um mapa de resultado de busca (fonte de dados) - somente leitura, nao aceita atribuicao
  // direta de campo (mesma restricao de lista imutavel do busca()); reconstroi com + pra sobrescrever
  // so o dataPagamento, uma unica vez aqui, pra ALTERAR_DATA_PAGAMENTO e CONFERENCIA compararem string com string
  remuneracao = remuneracao + [dataPagamento: Datas.formatar(remuneracao.dataPagamento, "yyyy-MM-dd")]

  return [remuneracao: remuneracao]
}

// --- leitura do arquivo, comum aos 3 tipos ---
// tipo 'csv' + pularLinhas confirmados; lerLinha() devolve a linha bruta como texto mesmo em modo csv,
// por isso o split do delimitador e feito manualmente abaixo
leitor = Arquivo.ler(arquivo, 'csv', [encoding: 'iso-8859-1']) // UTF-8 deu MalformedInputException nesse arquivo

se (ignorarCabecalho) {
  leitor.pularLinhas(1)
}

linhas = []
while (leitor.contemProximaLinha()) {
  linhaTexto = leitor.lerLinha()
  se (linhaTexto != nulo && linhaTexto.trim() != '') {
    // split com limite -1 preserva campos vazios no final da linha
    linhas << linhaTexto.split(delimitador, -1)
  }
}

imprimir "Linhas lidas do arquivo (sem cabecalho): ${linhas.size()}"

se (tipo == "PESSOA") {
  fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
  fonteMunicipios = Dados.pessoal.v2.municipios
  fonteBairros = Dados.pessoal.v2.bairros
  fonteLogradouros = Dados.pessoal.v2.logradouros

  // endereco da propria entidade - usado como fallback quando a linha nao informa o bairro
  fonteEntidadesDatabase = Dados.pessoal.v2.entidadesDatabase
  entidade = fonteEntidadesDatabase.buscaEntidadesMesmoDatabase(
    campos: "endereco(logradouro(municipio(id, nome, codigoIbge, codigoSiafi, cep), tipoLogradouro(id, descricao, abreviatura), id, descricao, cep), bairro(municipio(id, nome, codigoIbge, codigoSiafi, cep), id, nome, zonaRural), id, cep, numero, complemento, descricao), nome, id, cnpj",
    primeiro: true
  )
  imprimir "entidade (fallback de endereco): $entidade"

  percorrer(linhas) { campos ->
    imprimir "campos: $campos"
    nome = campos[0]
    dataNascimentoTexto = campos[6]
    cpfLimpo = campos[7].replaceAll(/[^0-9]/, '')
    nitLimpo = campos[8].replaceAll(/[^0-9]/, '')
    municipioTexto = campos[18]
    cepTexto = campos[19]
    numeroEnderecoTexto = campos[20]
    logradouroTexto = campos[21]
    bairroTexto = campos[22]

    imprimir "nome: $nome | cpfLimpo: $cpfLimpo | dataNascimentoTexto: $dataNascimentoTexto | nitLimpo: $nitLimpo | municipioTexto: $municipioTexto | bairroTexto: $bairroTexto | logradouroTexto: $logradouroTexto"

    filtroPessoaFisica = Criterio.onde("cpf").igual(cpfLimpo)
    dadosPessoaFisica = fontePessoaFisica.busca(criterio: filtroPessoaFisica, campos: "id, nome, cpf", primeiro: true)
    imprimir "dadosPessoaFisica: $dadosPessoaFisica"

    se (registroExiste(dadosPessoaFisica)) {
      imprimir "Pessoa ja existe: $nome ($cpfLimpo) - id ${dadosPessoaFisica.id}"
      registrarRetorno(cpfLimpo, nome, "JA_EXISTE", '', "id ${dadosPessoaFisica.id}", '')
      continuar()
    }

    // --- resolucao do endereco: bairro/logradouro busca-ou-cria, municipio so busca (sem POST) ---
    enderecoResolvido = nulo
    enderecoObservacao = ''

    se (bairroTexto == nulo || bairroTexto.trim() == '') {
      se (registroExiste(entidade) && registroExiste(entidade.endereco)) {
        enderecoResolvido = [
          logradouro: [id: entidade.endereco.logradouro.id],
          bairro: [id: entidade.endereco.bairro.id],
          cep: entidade.endereco.cep,
          numero: entidade.endereco.numero,
          principal: true
        ]
        enderecoObservacao = "Bairro nao informado no arquivo - endereco da entidade '${entidade.nome}' foi usado"
      } senao {
        enderecoObservacao = "Bairro nao informado no arquivo e endereco da entidade nao encontrado - pessoa criada sem endereco"
      }
      imprimir enderecoObservacao
    } senao {
      municipioEncontrado = fonteMunicipios.busca(criterio: "nome = '$municipioTexto'", campos: "id", primeiro: true)
      imprimir "municipioEncontrado: $municipioEncontrado"

      se (!registroExiste(municipioEncontrado)) {
        enderecoObservacao = "Municipio '$municipioTexto' nao encontrado (so ha consulta, nao cria municipio) - pessoa criada sem endereco"
        imprimir enderecoObservacao
      } senao {
        idMunicipio = municipioEncontrado.id

        bairroEncontrado = fonteBairros.busca(criterio: "nome like '%$bairroTexto%'", campos: "id, nome", primeiro: true)
        imprimir "bairroEncontrado: $bairroEncontrado"

        se (registroExiste(bairroEncontrado)) {
          idBairro = bairroEncontrado.id
        } senao {
          conteudoBairro = [[
            idIntegracao: bairroTexto,
            conteudo: [
              nome: bairroTexto,
              municipio: [id: idMunicipio],
              zonaRural: false
            ]
          ]]
          corpoBairro = JSON.escrever(conteudoBairro)
          imprimir "Criando bairro '$bairroTexto' - payload: $corpoBairro"
          respostaBairro = Http.servico(urlBase + "v1/api/bairro").chaveIntegracao(token).POST(corpoBairro, Http.JSON)
          respostaBairro.imprimir()
          se (respostaBairro.sucesso()) {
            resultadoLoteBairro = consultarLoteAteExecutar(respostaBairro.json()?.id)
            idBairro = resultadoLoteBairro.id
          } senao {
            idBairro = nulo
          }
        }

        logradouroEncontrado = fonteLogradouros.busca(criterio: "descricao like '%$logradouroTexto%'", campos: "id, descricao", primeiro: true)
        imprimir "logradouroEncontrado: $logradouroEncontrado"

        se (registroExiste(logradouroEncontrado)) {
          idLogradouro = logradouroEncontrado.id
        } senao {
          conteudoLogradouro = [[
            idIntegracao: logradouroTexto,
            conteudo: [
              descricao: logradouroTexto,
              municipio: [id: idMunicipio],
              tipoLogradouro: [id: 14],
              cep: cepTexto
            ]
          ]]
          corpoLogradouro = JSON.escrever(conteudoLogradouro)
          imprimir "Criando logradouro '$logradouroTexto' - payload: $corpoLogradouro"
          respostaLogradouro = Http.servico(urlBase + "v1/api/logradouro").chaveIntegracao(token).POST(corpoLogradouro, Http.JSON)
          respostaLogradouro.imprimir()
          se (respostaLogradouro.sucesso()) {
            resultadoLoteLogradouro = consultarLoteAteExecutar(respostaLogradouro.json()?.id)
            idLogradouro = resultadoLoteLogradouro.id
          } senao {
            idLogradouro = nulo
          }
        }

        se (idBairro == nulo || idLogradouro == nulo) {
          enderecoObservacao = "Nao foi possivel resolver bairro/logradouro para $nome - pessoa criada sem endereco"
          imprimir enderecoObservacao
        } senao {
          enderecoResolvido = [
            logradouro: [id: idLogradouro],
            bairro: [id: idBairro],
            cep: cepTexto,
            numero: numeroEnderecoTexto,
            principal: true
          ]
        }
      }
    }

    dataNascimento = converterData(dataNascimentoTexto)
    imprimir "dataNascimento convertida: $dataNascimento"

    // TODO: campos que nao vem no arquivo (estadoCivil, sexo, ric, cns, nacionalidade/paisNascimento)
    // ficam sem valor abaixo - confirmar se a API aceita sem eles ou se precisa de default
    inicioVigenciaPessoa = Datas.formatar(Datas.hoje(), "yyyy-MM-dd") + ' ' + Datas.formatar(Datas.hoje(), "HH:mm:ss")
    payloadPessoa = [
      idIntegracao: cpfLimpo,
      conteudo: [
        nome: nome,
        inicioVigencia: inicioVigenciaPessoa,
        cpf: cpfLimpo,
        dataNascimento: Datas.formatar(dataNascimento, "yyyy-MM-dd"),
        pis: nitLimpo,
        nacionalidade: [id: 29],
        paisNascimento: [id: 29],
        papel: "SERVIDOR",
        tipoPessoa: "FISICA"
      ]
    ]

    se (enderecoResolvido != nulo) {
      payloadPessoa.conteudo.enderecos = [enderecoResolvido]
    }

    corpo = JSON.escrever([payloadPessoa])
    imprimir "Criando pessoa: $nome ($cpfLimpo) - payload: $corpo"
    resposta = Http.servico(urlBase + "v1/api/pessoa").chaveIntegracao(token).POST(corpo, Http.JSON)
    resposta.imprimir()

    se (resposta.sucesso()) {
      loteId = resposta.json()?.id
      lotesPendentes << [cpf: cpfLimpo, nome: nome, loteId: loteId, observacao: enderecoObservacao]
    } senao {
      registrarRetorno(cpfLimpo, nome, "ERRO", corpo, resposta.conteudo(), '')
    }
  }
}

se (tipo == "MATRICULA") {

  criterioOrgan = Criterio.onde("id").igual(organogramaParam, [delimitador: ""])
  imprimir "criterioOrgan: $criterioOrgan"
  organograma = Dados.pessoal.v2.organogramas.busca(criterio: criterioOrgan, campos: "id, descricao, numero", primeiro: true)
  categoriaTrabalhador = Dados.pessoal.v2.vinculoEmpregaticio.buscaCategoriasTrabalhador(criterio: "codigoESocial = '701'", campos: "id, descricao, grupoTrabalhador, codigoESocial", primeiro: true)
  grupoFuncional = Dados.pessoal.v2.grupoFuncional.busca(criterio: "descricao = 'AUTÔNOMOS'", campos: "id, descricao", primeiro: true)

  imprimir "organograma: $organograma | categoriaTrabalhador: $categoriaTrabalhador | grupoFuncional: $grupoFuncional"

  // esses 3 sao buscados uma vez so, fora do loop - se algum vier vazio/sem id, toda linha vai falhar do mesmo jeito, entao aborta direto
  se (!registroExiste(organograma) || organograma.id == nulo || organograma.id == 0) {
    suspender "Organograma 'Autônomo' nao encontrado ou sem id valido - verifique o cadastro antes de importar as matriculas"
  }
  se (!registroExiste(categoriaTrabalhador) || categoriaTrabalhador.id == nulo || categoriaTrabalhador.id == 0) {
    suspender "Categoria do trabalhador (codigoESocial 701) nao encontrada ou sem id valido - verifique o cadastro antes de importar as matriculas"
  }
  se (!registroExiste(grupoFuncional) || grupoFuncional.id == nulo || grupoFuncional.id == 0) {
    suspender "Grupo funcional 'AUTÔNOMOS' nao encontrado ou sem id valido - verifique o cadastro antes de importar as matriculas"
  }

  fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
  fonteMatriculas = Dados.pessoal.v2.matriculas

  NUMERO_MATRICULA_MINIMO = '10000'
  NUMERO_MATRICULA_MAXIMO = '23000'

  // numeracao de matricula de autonomo e reservada nesse range - nao vem mais do arquivo (Identificador).
  // na busca via Criterio, codigoMatricula.numero se comporta como TEXTO - maiorOuIgualQue/menorOuIgualQue +
  // ordenacao desc comparam lexicograficamente, "2" batia como ">= '10000'" e "<= '23000'" (foi assim que
  // uma matricula numero:2 apareceu como "ultimaMatricula" em vez do maior numero real do range, e o script
  // cadastrou tudo com numeracao errada). por isso a busca vem sem filtro/ordenacao de numero (so tipo
  // AUTONOMO, sem filtrar situacao - uma matricula INATIVO continua ocupando o numero dela, reaproveitar
  // geraria erro ao lancar servico/calcular folha) e o filtro pelo range + o maior valor sao calculados
  // aqui em Groovy. Porem o VALOR devolvido por busca() pra esse campo e Long, nao String - .toString()
  // e obrigatorio antes de usar .trim()/.isNumber() (que sao metodos de String), senao da erro.
  criterioMatriculasAutonomo = Criterio.onde("tipo").igual("AUTONOMO")
  imprimir "criterioMatriculasAutonomo: $criterioMatriculasAutonomo"
  todasMatriculasAutonomo = fonteMatriculas.busca(criterio: criterioMatriculasAutonomo, campos: "id, codigoMatricula(numero)")
  imprimir "todasMatriculasAutonomo encontradas: ${todasMatriculasAutonomo.size()}"

  numerosNoRange = []
  percorrer(todasMatriculasAutonomo) { matriculaAutonomo ->
    numeroTexto = matriculaAutonomo.codigoMatricula?.numero?.toString()
    se (numeroTexto != nulo && numeroTexto.trim() != '' && numeroTexto.isNumber()) {
      numeroInt = numeroTexto.toInteger()
      se (numeroInt >= NUMERO_MATRICULA_MINIMO.toInteger() && numeroInt <= NUMERO_MATRICULA_MAXIMO.toInteger()) {
        numerosNoRange << numeroInt
      }
    }
  }
  imprimir "numerosNoRange: $numerosNoRange"

  se (numerosNoRange.size() > 0) {
    proximoNumeroDisponivel = numerosNoRange.max() + 1
  } senao {
    proximoNumeroDisponivel = NUMERO_MATRICULA_MINIMO.toInteger()
  }
  imprimir "proximoNumeroDisponivel inicial: $proximoNumeroDisponivel"

  percorrer(linhas) { campos ->
    imprimir "campos: $campos"
    nome = campos[0]
    cpfLimpo = campos[7].replaceAll(/[^0-9]/, '')
    dataInicialTexto = campos[1]

    imprimir "nome: $nome | cpfLimpo: $cpfLimpo | dataInicialTexto: $dataInicialTexto"

    dadosPessoaFisica = fontePessoaFisica.busca(criterio: Criterio.onde("cpf").igual(cpfLimpo), campos: "id, nome, cpf", primeiro: true)
    imprimir "dadosPessoaFisica: $dadosPessoaFisica"

    se (!registroExiste(dadosPessoaFisica)) {
      imprimir "Pessoa nao encontrada para CPF $cpfLimpo ($nome) - matricula nao criada"
      registrarRetorno(cpfLimpo, nome, "PESSOA_NAO_ENCONTRADA", '', "Cadastre a pessoa antes de importar a matricula", '')
      continuar()
    }

    filtroMatriculas = Criterio.onde("pessoa.cpf").igual(cpfLimpo).e("tipo").igual("AUTONOMO").e("situacao").igual("EM_SERVICO")
    matriculaExistente = fonteMatriculas.busca(criterio: filtroMatriculas, campos: "id, tipo, situacao", primeiro: true)
    imprimir "matriculaExistente: $matriculaExistente"

    se (registroExiste(matriculaExistente)) {
      imprimir "Matricula em servico ja existe para $nome ($cpfLimpo) - id ${matriculaExistente.id}"
      registrarRetorno(cpfLimpo, nome, "JA_EXISTE", '', "id ${matriculaExistente.id}", '')
      continuar()
    }

    se (proximoNumeroDisponivel > NUMERO_MATRICULA_MAXIMO.toInteger()) {
      imprimir "Range de matricula ($NUMERO_MATRICULA_MINIMO-$NUMERO_MATRICULA_MAXIMO) esgotado - matricula nao criada para $nome ($cpfLimpo)"
      registrarRetorno(cpfLimpo, nome, "ERRO", '', "Range de numeracao de matricula ($NUMERO_MATRICULA_MINIMO-$NUMERO_MATRICULA_MAXIMO) esgotado", '')
      continuar()
    }

    numeroMatricula = proximoNumeroDisponivel.toString()

    // layout novo nao traz "Data de Inicio do Servico" preenchida - cai pra 1o dia da competencia
    se (dataInicialTexto != nulo && dataInicialTexto.trim() != '') {
      dataInicial = converterData(dataInicialTexto)
    } senao {
      dataInicial = converterCompetenciaParaData()
    }
    imprimir "dataInicial convertida: $dataInicial | numeroMatricula: $numeroMatricula"

    inicioVigencia = Datas.formatar(dataInicial, "yyyy-MM-dd") + ' 00:00:00'
    payloadMatricula = [
      idIntegracao: numeroMatricula,
      conteudo: [
        dataInicioContrato: Datas.formatar(dataInicial, "yyyy-MM-dd"),
        inicioVigencia: inicioVigencia,
        situacao: "EM_SERVICO",
        tipo: "AUTONOMO",
        pessoa: [id: dadosPessoaFisica.id],
        grupoFuncional: [id: grupoFuncional.id],
        organograma: [id: organograma.id],
        categoriaTrabalhador: [id: categoriaTrabalhador.id],
        codigoMatricula: [numero: numeroMatricula],
        unidadePagamento: "MENSALISTA",
        eSocial: numeroMatricula,
        enviarEsocial: true
      ]
    ]

    corpo = JSON.escrever([payloadMatricula])
    imprimir "Criando matricula $numeroMatricula para $nome ($cpfLimpo) - payload: $corpo"
    resposta = Http.servico(urlBase + "v1/api/matricula").chaveIntegracao(token).POST(corpo, Http.JSON)
    resposta.imprimir()

    se (resposta.sucesso()) {
      proximoNumeroDisponivel = proximoNumeroDisponivel + 1
      loteId = resposta.json()?.id
      lotesPendentes << [cpf: cpfLimpo, nome: nome, loteId: loteId, payload: corpo]
    } senao {
      // nao incrementa o contador aqui - a criacao falhou, o numero continua livre pra proxima linha
      registrarRetorno(cpfLimpo, nome, "ERRO", corpo, resposta.conteudo(), '')
    }
  }
}

se (tipo == "SERVICO") {
  fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
  fonteMatriculas = Dados.pessoal.v2.matriculas
  fonteServicoAutonomo = Dados.folha.v1.servicoAutonomo

  // pre-carrega o mapa codigoClassificacao -> id de CBO, uma unica busca pra todo o arquivo
  cbosPorCodigo = [:]
  todosCbos = Dados.pessoal.v2.cbos.busca(campos: "id, codigoClassificacao, descricao")
  percorrer(todosCbos) { cbo ->
    cbosPorCodigo[cbo.codigoClassificacao] = cbo.id
  }

  percorrer(linhas) { campos ->
    imprimir "campos: $campos"
    nome = campos[0]
    dataInicialTexto = campos[1]
    descricaoServico = campos[4]
    cboLimpo = campos[5].replace('-', '')
    cpfLimpo = campos[7].replaceAll(/[^0-9]/, '')
    valorTexto = campos[9]
    dscIssTexto = campos[12]

    imprimir "nome: $nome | cpfLimpo: $cpfLimpo | cboLimpo: $cboLimpo | descricaoServico: $descricaoServico | dataInicialTexto: $dataInicialTexto | valorTexto: $valorTexto | dscIssTexto: $dscIssTexto"

    dadosPessoaFisica = fontePessoaFisica.busca(criterio: Criterio.onde("cpf").igual(cpfLimpo), campos: "id, nome, cpf", primeiro: true)
    imprimir "dadosPessoaFisica: $dadosPessoaFisica"

    se (!registroExiste(dadosPessoaFisica)) {
      imprimir "Pessoa nao encontrada para CPF $cpfLimpo ($nome) - servico nao lancado"
      registrarRetorno(cpfLimpo, nome, "PESSOA_NAO_ENCONTRADA", '', "Cadastre a pessoa antes de lancar o servico", '')
    } senao {
      matricula = fonteMatriculas.busca(
        criterio: Criterio.onde("pessoa.cpf").igual(cpfLimpo).e("tipo").igual("AUTONOMO").e("situacao").igual("EM_SERVICO"),
        campos: "id",
        primeiro: true
      )
      imprimir "matricula: $matricula"

      se (!registroExiste(matricula)) {
        imprimir "Matricula de autonomo nao encontrada para $nome ($cpfLimpo) - servico nao lancado"
        registrarRetorno(cpfLimpo, nome, "MATRICULA_NAO_ENCONTRADA", '', "Crie a matricula de autonomo antes de lancar o servico", '')
      } senao {
        // layout novo nao traz "Data de Inicio do Servico" preenchida - cai pra 1o dia da competencia
        se (dataInicialTexto != nulo && dataInicialTexto.trim() != '') {
          dataLancamento = converterData(dataInicialTexto)
        } senao {
          dataLancamento = converterCompetenciaParaData()
        }
        dataLancamentoIso = Datas.formatar(dataLancamento, "yyyy-MM-dd")
        imprimir "dataLancamentoIso: $dataLancamentoIso"

        criterioServico = Criterio.onde("matriculaId").igual(matricula.id).e("dataLancamento").igual(dataLancamentoIso, [delimitador: "'"]).e("descricao").igual(descricaoServico)
        imprimir "criterioServico: $criterioServico"
        servicoExistente = fonteServicoAutonomo.busca(
          criterio: criterioServico,
          campos: "id, matriculaId, descricao, dataLancamento",
          primeiro: true
        )
        imprimir "servicoExistente: $servicoExistente"

        se (registroExiste(servicoExistente)) {
          imprimir "Servico ja lancado para $nome ($cpfLimpo) em $dataLancamentoIso - id ${servicoExistente.id}"
          registrarRetorno(cpfLimpo, nome, "JA_EXISTE", '', "id ${servicoExistente.id}", '')
        } senao {
          cboId = cbosPorCodigo[cboLimpo]
          imprimir "cboId: $cboId"

          se (cboId == nulo) {
            imprimir "CBO '$cboLimpo' nao encontrado em Dados.pessoal.v2.cbos - servico nao lancado para $nome ($cpfLimpo)"
            registrarRetorno(cpfLimpo, nome, "ERRO", '', "CBO '$cboLimpo' nao encontrado em Dados.pessoal.v2.cbos", '')
          } senao {
            valorNumerico = converterValor(valorTexto)
            dscIssValor = converterValor(dscIssTexto)
            deduzIss = dscIssValor != nulo && dscIssValor > 0

            // aliquota e obrigatoria quando deduzIss e verdadeiro - arquivo nao traz esse campo,
            // usa o valor informado pelo cliente no parametro issValor (nao e fixo em lei)
            se (deduzIss) {
              aliquota = issValor
            } senao {
              aliquota = nulo
            }
            imprimir "valorNumerico: $valorNumerico | dscIssValor: $dscIssValor | deduzIss: $deduzIss | aliquota: $aliquota"

            payloadServico = [
              idIntegracao: "${cpfLimpo}-${dataLancamentoIso}",
              conteudo: [
                autonomo: [id: matricula.id],
                dataLancamento: dataLancamentoIso,
                descricao: descricaoServico,
                cbo: [id: cboId],
                deduzIss: deduzIss,
                aliquota: aliquota,
                valor: valorNumerico,
                competencia: competencia
              ]
            ]

            corpo = JSON.escrever([payloadServico])
            imprimir "Lancando servico para $nome ($cpfLimpo) em $dataLancamentoIso - payload: $corpo"
            resposta = Http.servico(urlBase + "v1/api/servico-autonomo").chaveIntegracao(token).POST(corpo, Http.JSON)
            resposta.imprimir()

            se (resposta.sucesso()) {
              loteId = resposta.json()?.id
              lotesPendentes << [cpf: cpfLimpo, nome: nome, loteId: loteId]
            } senao {
              registrarRetorno(cpfLimpo, nome, "ERRO", '', resposta.conteudo(), '')
            }
          }
        }
      }
    }
  }
}

se (tipo == "ALTERAR_DATA_PAGAMENTO") {
  se (tipoProcessamento == nulo || tipoProcessamento.isEmpty() || subTipoProcessamento == nulo || subTipoProcessamento.isEmpty()) {
    suspender "Parametros tipoProcessamento/subTipoProcessamento nao foram selecionados"
  }

  percorrer(linhas) { campos ->
    imprimir "campos: $campos"
    nome = campos[0]
    cpfLimpo = campos[7].replaceAll(/[^0-9]/, '')
    dataPagamentoTexto = campos[14]

    imprimir "nome: $nome | cpfLimpo: $cpfLimpo | dataPagamentoTexto: $dataPagamentoTexto"

    resultadoBusca = buscarRemuneracaoDaPessoa(cpfLimpo)
    imprimir "resultadoBusca: $resultadoBusca"

    se (resultadoBusca.erro != nulo) {
      registrarRetorno(cpfLimpo, nome, "ERRO", '', resultadoBusca.erro, '')
      continuar()
    }

    remuneracao = resultadoBusca.remuneracao
    dataPagamentoArquivoIso = Datas.formatar(converterData(dataPagamentoTexto), "yyyy-MM-dd")
    imprimir "dataPagamento sistema: ${remuneracao.dataPagamento} | dataPagamento arquivo: $dataPagamentoArquivoIso"

    se (remuneracao.dataPagamento == dataPagamentoArquivoIso) {
      registrarRetorno(cpfLimpo, nome, "JA_CORRETO", '', "Data de pagamento ja esta correta ($dataPagamentoArquivoIso)", '')
      continuar()
    }

    // TODO: confirmar se v1/api/folha usa o mesmo id da remuneracao (fonte diferente do mesmo registro) e
    // se o PUT espera o objeto completo devolvido pelo GET (com so o campo dataPagamento alterado) ou um payload menor
    respostaFolha = Http.servico(urlBase + "v1/api/folha/${remuneracao.id}").chaveIntegracao(token).GET()
    respostaFolha.imprimir()

    se (!respostaFolha.sucesso()) {
      registrarRetorno(cpfLimpo, nome, "ERRO", '', "Erro ao consultar folha: ${respostaFolha.conteudo()}", '')
      continuar()
    }

    folhaJson = respostaFolha.json()
    folhaJson.dataPagamento = dataPagamentoArquivoIso
    folhaJson.remove("version") // evita erro de versao incompativel no POST
    // mesmo padrao de envelope do POST/DELETE (idIntegracao, idGerado, conteudo) - PUT direto com o objeto
    // solto (sem envelope) estava incorreto
    payloadFolha = [
      idIntegracao: remuneracao.id.toString(),
      idGerado: remuneracao.id,
      conteudo: folhaJson
    ]
    corpoFolha = JSON.escrever([payloadFolha])

    imprimir "Atualizando dataPagamento da folha ${remuneracao.id} de ${remuneracao.dataPagamento} para $dataPagamentoArquivoIso - payload: $corpoFolha"
    // POST no endpoint sem id - o id vai dentro do envelope (idGerado), nao na URL, mesmo padrao de POST/PUT do lote
    respostaAtualizacao = Http.servico(urlBase + "v1/api/folha").chaveIntegracao(token).POST(corpoFolha, Http.JSON)
    respostaAtualizacao.imprimir()

    se (respostaAtualizacao.sucesso()) {
      // POST so devolve o id do lote (igual pessoa/matricula/servico-autonomo) - resultado real
      // so sai no GET do lote, por isso entra em lotesPendentes em vez de registrar aqui direto
      loteId = respostaAtualizacao.json()?.id
      mensagemAlterado = "Data de pagamento alterada de ${remuneracao.dataPagamento} para $dataPagamentoArquivoIso"
      lotesPendentes << [cpf: cpfLimpo, nome: nome, loteId: loteId, payload: corpoFolha, situacaoSucesso: "ALTERADO", mensagemSucesso: mensagemAlterado]
    } senao {
      registrarRetorno(cpfLimpo, nome, "ERRO", corpoFolha, respostaAtualizacao.conteudo(), '')
    }
  }
}

se (tipo == "CONFERENCIA") {
  se (tipoProcessamento == nulo || tipoProcessamento.isEmpty() || subTipoProcessamento == nulo || subTipoProcessamento.isEmpty()) {
    suspender "Parametros tipoProcessamento/subTipoProcessamento nao foram selecionados"
  }

  // a planilha pode ter mais de uma linha para o mesmo CPF (mais de um servico prestado na competencia) -
  // a folha soma tudo num unico calculo, entao agrupa e soma por CPF antes de comparar, senao cada linha
  // isolada nunca vai bater com o total do sistema
  totaisPorCpf = [:]
  percorrer(linhas) { campos ->
    imprimir "campos: $campos"
    nomeLinha = campos[0]
    cpfLinha = campos[7].replaceAll(/[^0-9]/, '')
    valorBrutoLinha = converterValor(campos[9]) ?: 0
    inssLinha = converterValor(campos[10]) ?: 0
    irrfLinha = converterValor(campos[11]) ?: 0
    issLinha = converterValor(campos[12]) ?: 0
    dataPagamentoLinha = campos[14]

    se (totaisPorCpf[cpfLinha] == nulo) {
      totaisPorCpf[cpfLinha] = [
        nome: nomeLinha,
        dataPagamentoTexto: dataPagamentoLinha,
        valorBruto: valorBrutoLinha,
        inss: inssLinha,
        irrf: irrfLinha,
        iss: issLinha,
        linhas: 1
      ]
    } senao {
      totaisPorCpf[cpfLinha].valorBruto += valorBrutoLinha
      totaisPorCpf[cpfLinha].inss += inssLinha
      totaisPorCpf[cpfLinha].irrf += irrfLinha
      totaisPorCpf[cpfLinha].iss += issLinha
      totaisPorCpf[cpfLinha].linhas += 1
    }
  }
  imprimir "totaisPorCpf: $totaisPorCpf"

  // percorrer roda sobre lista, nao mapa - converte pra lista de grupos antes de iterar
  gruposCpf = totaisPorCpf.collect { cpfAgrupado, dados -> [cpf: cpfAgrupado] + dados }
  gruposCpf = gruposCpf.sort { [it.nome, it.cpf] }

  percorrer(gruposCpf) { grupo ->
    cpfLimpo = grupo.cpf
    nome = grupo.nome
    imprimir "cpfLimpo: $cpfLimpo | nome: $nome | linhas somadas: ${grupo.linhas} | valorBruto: ${grupo.valorBruto} | inss: ${grupo.inss} | irrf: ${grupo.irrf} | iss: ${grupo.iss}"

    resultadoBusca = buscarRemuneracaoDaPessoa(cpfLimpo)
    imprimir "resultadoBusca: $resultadoBusca"

    se (resultadoBusca.erro != nulo) {
      registrarRetorno(cpfLimpo, nome, "ERRO", '', resultadoBusca.erro, '')
      continuar()
    }

    remuneracao = resultadoBusca.remuneracao

    // codigoEvento vem como Long da fonte - chave de mapa com Long e int nao bate no lookup
    // (Long.equals(Integer) e sempre falso, mesmo com o mesmo valor numerico), por isso normaliza pra String dos dois lados
    eventosPorCodigo = [:]
    percorrer(remuneracao.eventos) { evento ->
      eventosPorCodigo[evento.codigoEvento.toString()] = evento.valorCalculado
    }
    imprimir "eventosPorCodigo: $eventosPorCodigo"

    dataPagamentoArquivoIso = Datas.formatar(converterData(grupo.dataPagamentoTexto), "yyyy-MM-dd")

    divergencias = []

    // sistema nao lanca o evento quando o valor e zero - eventosPorCodigo[...] vem nulo nesse caso,
    // e nulo != 0 sempre dava divergencia falsa. normaliza nulo pra 0 antes de comparar (e de exibir)
    valorSistema488 = eventosPorCodigo['488'] ?: 0
    valorSistema50 = eventosPorCodigo['50'] ?: 0
    valorSistema58 = eventosPorCodigo['58'] ?: 0
    valorSistema254 = eventosPorCodigo['254'] ?: 0

    se (valorSistema488 != grupo.valorBruto) {
      divergencias << "Servico Autonomo (evento 488): sistema=${valorSistema488} arquivo=${grupo.valorBruto}"
    }
    se (valorSistema50 != grupo.inss) {
      divergencias << "INSS (evento 50): sistema=${valorSistema50} arquivo=${grupo.inss}"
    }
    se (valorSistema58 != grupo.irrf) {
      divergencias << "IRRF (evento 58): sistema=${valorSistema58} arquivo=${grupo.irrf}"
    }
    se (valorSistema254 != grupo.iss) {
      divergencias << "ISS (evento 254): sistema=${valorSistema254} arquivo=${grupo.iss}"
    }
    se (remuneracao.dataPagamento != dataPagamentoArquivoIso) {
      divergencias << "Data pagamento: sistema=${remuneracao.dataPagamento} arquivo=$dataPagamentoArquivoIso"
    }

    imprimir "divergencias: $divergencias"

    se (divergencias.size() > 0) {
      // uma linha por divergencia (nao junta tudo numa so), ordenadas pra ficar sempre na mesma sequencia
      divergencias = divergencias.sort()
      percorrer(divergencias) { divergencia ->
        registrarRetorno(cpfLimpo, nome, "DIVERGENCIA", '', divergencia, '')
      }
    } senao {
      registrarRetorno(cpfLimpo, nome, "OK", '', "Todos os valores conferem (bruto, INSS, IRRF, ISS, data pagamento) - somado de ${grupo.linhas} linha(s)", '')
    }
  }
}

// --- confere o resultado real dos lotes aceitos, sem precisar de GET manual ---
se (lotesPendentes.size() > 0) {
  imprimir "Aguardando processamento de ${lotesPendentes.size()} lote(s)..."
  sleep(5000) // Thread.sleep nao e permitido no sandbox - sleep()/esperar() sao as formas aceitas

  percorrer(lotesPendentes) { pendente ->
    // endpoint de lote e unico (nao filtra por tipo), mesmo para matricula/servico-autonomo
    loteResposta = Http.servico(urlBase + "v1/api/pessoa/lotes/${pendente.loteId}").chaveIntegracao(token).GET()
    loteResposta.imprimir()
    loteJson = loteResposta.json()

    se (loteJson.situacao == "EXECUTANDO") {
      registrarRetorno(pendente.cpf, pendente.nome, "PROCESSANDO", '', "Lote ainda em EXECUTANDO - confira novamente mais tarde", pendente.loteId)
    } senao {
      itemRetorno = loteJson.retorno[0]

      se (itemRetorno.situacao == "ERRO") {
        // pendente.payload so vem preenchido em MATRICULA e ALTERAR_DATA_PAGAMENTO (unicos que guardam o corpo enviado)
        registrarRetorno(pendente.cpf, pendente.nome, "ERRO", pendente.payload, itemRetorno.mensagem, pendente.loteId)
      } senao {
        // pendente.situacaoSucesso/mensagemSucesso so vem preenchidos em ALTERAR_DATA_PAGAMENTO - os outros 3
        // fluxos (PESSOA/MATRICULA/SERVICO) usam a mensagem generica de "importado" abaixo
        se (pendente.situacaoSucesso != nulo && pendente.situacaoSucesso.trim() != '') {
          registrarRetorno(pendente.cpf, pendente.nome, pendente.situacaoSucesso, '', pendente.mensagemSucesso, pendente.loteId)
        } senao {
          // pendente.observacao so vem preenchido no fluxo de PESSOA (fallback de endereco da entidade)
          mensagemImportado = "Importado com sucesso (idGerado: ${itemRetorno.idGerado})"
          // 'se' do BFC nao trata string vazia como falso - comparacao explicita (ver nota de mesmo tipo acima)
          se (pendente.observacao != nulo && pendente.observacao.trim() != '') {
            mensagemImportado = "$mensagemImportado - ${pendente.observacao}"
          }
          registrarRetorno(pendente.cpf, pendente.nome, "IMPORTADO", '', mensagemImportado, pendente.loteId)
        }
      }
    }
  }
}

Resultado.arquivo(arquivoRetorno)
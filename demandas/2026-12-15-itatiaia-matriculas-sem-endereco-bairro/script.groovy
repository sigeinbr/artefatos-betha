// Inclusão de endereço em pessoas EXISTENTES, por lote, a partir de CSV (Itatiaia).
// ATENÇÃO: este script GRAVA (POST bairro, logradouro e historico-pessoa). Só o técnico executa.
// Entrada: parametro "arquivos" (CSV ';' iso-8859-1, com cabecalho):
//   cpf;logradouro;numero;complemento;cep;bairro;cidade
// Parametro "limite" (Inteiro, opcional): quantas linhas processar (padrao 1 - teste com 1 pessoa primeiro).
// Bairro e logradouro: nome igual (sem diferenciar caixa, acento e o prefixo RUA/AV) dentro do municipio; cria se nao existir.
urlBase = "https://pessoal.betha.cloud/service-layer/v1/api/"
urlHistPessoa = urlBase + "historico-pessoa"
urlLogradouro = urlBase + "logradouro"
urlBairro = urlBase + "bairro"
urlLote = urlBase + "pessoa/lotes/"

fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteMunicipios = Dados.pessoal.v2.municipios
fonteBairros = Dados.pessoal.v2.bairros
fonteLogradouros = Dados.pessoal.v2.logradouros

existe = { r -> r != null && r.id != null && r.id != 0 }
aspas = { t -> (t ?: '').toString().trim().replaceAll("'", "''") }
norm = { t -> (t ?: '').toString().trim().toUpperCase().replaceAll(' +', ' ').replaceAll('[ÁÀÂÃÄ]', 'A').replaceAll('[ÉÈÊË]', 'E').replaceAll('[ÍÌÎÏ]', 'I').replaceAll('[ÓÒÔÕÖ]', 'O').replaceAll('[ÚÙÛÜ]', 'U').replaceAll('Ç', 'C') }
semPrefixo = { t -> norm(t).replaceAll('^(RUA|AV|AVENIDA|ESTRADA|TRAVESSA|ALAMEDA|PRACA|PC|RODOVIA|LARGO) ', '') }
fmtData = { d -> d != null ? d.formatar('yyyy-MM-dd') : null }
fmtDataHora = { d -> d != null ? d.formatar('yyyy-MM-dd HH:mm:ss') : null }

limite = 1
se (parametros.limite?.valor != null && parametros.limite.valor.toString().trim() != '') {
  limite = parametros.limite.valor.toString().toInteger()
}

retorno = Arquivo.novo('retorno_enderecos.csv', 'csv', [delimitador: ';'])
retorno.escrever('linha;cpf;status;idPessoa;mensagem')
retorno.novaLinha()
registrar = { linha, cpfLinha, status, idPessoa, msg ->
  retorno.escrever("${linha};${cpfLinha};${status};${idPessoa ?: ''};${(msg ?: '').toString().replaceAll('[;\r\n]', ' ')}".toString())
  retorno.novaLinha()
}

postar = { corpo, url ->
  jsonEnviado = JSON.escrever(corpo)
  imprimir "JSON enviado para ${url}: ${jsonEnviado}"
  respostaPost = Http.servico(url).chaveIntegracao(Variavel.TOKEN_FOLHA).POST(jsonEnviado, Http.JSON)
  retornoPost = [ok: false, lote: null, erro: respostaPost.conteudo()]
  se (respostaPost.sucesso()) {
    retornoPost = [ok: true, lote: respostaPost.json()?.id, erro: null]
  }
  return retornoPost
}

aguardarLote = { loteId ->
  idGerado = null
  erro = null
  tentativas = 0
  aguardando = (loteId != null && loteId != '')
  se (!aguardando) { erro = 'id do lote vazio' }
  while (aguardando && tentativas < 20) {
    sleep(3000)
    tentativas = tentativas + 1
    r = Http.servico(urlLote + loteId).chaveIntegracao(Variavel.TOKEN_FOLHA).GET()
    se (r.sucesso()) {
      j = r.json()
      se (j.situacao == 'EXECUTADO') {
        aguardando = false
        item = j.retorno[0]
        se (item.situacao == 'EXECUTADO') {
          idGerado = item.idGerado
        } senao {
          erro = item.mensagem
        }
      }
    }
  }
  se (idGerado == null && erro == null) { erro = 'lote nao concluiu no tempo limite' }
  return [id: idGerado, erro: erro]
}

cacheBairros = [:]
cacheLogradouros = [:]
indiceBairros = { munId ->
  se (cacheBairros[munId] == null) {
    mapaB = [:]
    percorrer (fonteBairros.busca(criterio: "municipio.id = ${munId}", campos: "id, nome")) { bb ->
      mapaB[norm(bb.nome)] = bb.id
    }
    cacheBairros[munId] = mapaB
  }
  return cacheBairros[munId]
}
indiceLogradouros = { munId ->
  se (cacheLogradouros[munId] == null) {
    mapaL = [:]
    percorrer (fonteLogradouros.busca(criterio: "municipio.id = ${munId}", campos: "id, descricao")) { ll ->
      mapaL[norm(ll.descricao)] = ll.id
      se (mapaL[semPrefixo(ll.descricao)] == null) { mapaL[semPrefixo(ll.descricao)] = ll.id }
    }
    cacheLogradouros[munId] = mapaL
  }
  return cacheLogradouros[munId]
}
achar = { indice, nome ->
  achado = indice[norm(nome)]
  se (achado == null) { achado = indice[semPrefixo(nome)] }
  return achado
}

leitor = Arquivo.ler(parametros.arquivos.valor, 'csv', [encoding: 'iso-8859-1'])
leitor.pularLinhas(1)
linhas = []
while (leitor.contemProximaLinha()) {
  txt = leitor.lerLinha()
  se (txt != null && txt.trim() != '') {
    linhas << txt.split(';', -1)
  }
}
imprimir "Linhas no arquivo: ${linhas.size()} | limite desta execucao: ${limite}"

camposPessoa = "id, nome, cpf, dataNascimento, sexo, estadoCivil, grauEscolaridade, situacaoGrauEscolaridade, raca, corOlhos, naturalidade, nacionalidade, numeroRgIdentidade, orgaoEmissorRg, ufRg, dataEmissaoRg, numeroTituloEleitor, zonaTituloEleitor, secaoTituloEleitor, numeroCarteiraTrabalho, serieCarteiraTrabalho, ufCarteiraTrabalho, dataEmissaoCarteiraTrabalho, numeroPisPasep, dataEmissaoPisPasep, numeroCertificadoReservista, numeroCnh, ufCnh, categoriaCnh, dataEmissaoCnh, dataPrimeiraHabilitacaoCnh, dataVencimentoCnh, observacoesCnh, inicioVigencia"

processadas = 0
percorrer (linhas) { c ->
  se (processadas < limite) {
    processadas = processadas + 1
    n = processadas
    cpf = (c[0] ?: '').replaceAll('[^0-9]', '')
    while (cpf.length() < 11) { cpf = '0' + cpf }
    logradouroNome = (c.size() > 1 ? c[1] : '').trim()
    numero = (c.size() > 2 ? c[2] : '').trim()
    complemento = (c.size() > 3 ? c[3] : '').trim()
    cep = (c.size() > 4 ? c[4] : '').replaceAll('[^0-9]', '')
    bairroNome = (c.size() > 5 ? c[5] : '').trim()
    cidadeNome = (c.size() > 6 ? c[6] : '').trim()

    p = fontePessoaFisica.busca(criterio: "cpf = '${cpf}'", campos: camposPessoa, primeiro: true)
    se (!existe(p)) {
      registrar(n, cpf, 'PESSOA_NAO_ENCONTRADA', null, '')
    } senao {
      atuais = fontePessoaFisica.buscaEndereco(campos: "id", parametros: ["pessoaFisicaId": p.id])
      se (atuais != null && atuais.size() > 0) {
        registrar(n, cpf, 'JA_TEM_ENDERECO', p.id, 'nao alterada')
      } senao {
        cidades = fonteMunicipios.busca(criterio: "nome like '%${aspas(cidadeNome)}%'", campos: "id, nome, estado(sigla)")
        cidade = null
        percorrer (cidades) { cc ->
          se (norm(cc.nome) == norm(cidadeNome)) {
            se (cidade == null || cc.estado?.sigla == 'RJ') { cidade = cc }
          }
        }
        se (cidade == null) {
          registrar(n, cpf, 'CIDADE_NAO_ENCONTRADA', p.id, '')
        } senao {
          erroPasso = null

          idBairro = achar(indiceBairros(cidade.id), bairroNome)
          se (idBairro == null) {
            rb = postar([[idIntegracao: bairroNome, conteudo: [nome: bairroNome, municipio: [id: cidade.id], zonaRural: false]]], urlBairro)
            se (rb.ok) {
              lb = aguardarLote(rb.lote)
              idBairro = lb.id
              se (idBairro == null) { erroPasso = 'bairro: ' + lb.erro } senao { cacheBairros[cidade.id][norm(bairroNome)] = idBairro }
            } senao {
              erroPasso = 'bairro: ' + rb.erro
            }
          }

          idLogradouro = achar(indiceLogradouros(cidade.id), logradouroNome)
          se (idLogradouro == null && erroPasso == null) {
            rl = postar([[idIntegracao: logradouroNome, conteudo: [descricao: logradouroNome, municipio: [id: cidade.id], tipoLogradouro: [id: 14], cep: cep]]], urlLogradouro)
            se (rl.ok) {
              ll2 = aguardarLote(rl.lote)
              idLogradouro = ll2.id
              se (idLogradouro == null) { erroPasso = 'logradouro: ' + ll2.erro } senao { cacheLogradouros[cidade.id][norm(logradouroNome)] = idLogradouro }
            } senao {
              erroPasso = 'logradouro: ' + rl.erro
            }
          }

          se (erroPasso != null) {
            registrar(n, cpf, 'ERRO_BAIRRO_LOGRADOURO', p.id, erroPasso)
          } senao {
            // GET do historico atual (traz telefones, contas, filiacoes, etc.) e so troca os enderecos
            rg = Http.servico(urlHistPessoa + '/' + p.id).chaveIntegracao(Variavel.TOKEN_FOLHA).GET()
            se (!rg.sucesso()) {
              registrar(n, cpf, 'ERRO_GET_HISTORICO_PESSOA', p.id, rg.conteudo())
            } senao {
              atual = rg.json()
              conteudo = [:]
              percorrer(atual.keySet().toList()) { k -> conteudo[k] = atual[k] }
              conteudo.criacaoNovoHistoricoCorrente = true
              // nova vigencia = hoje: o historico antigo fica preservado
              conteudo.inicioVigencia = Datas.hoje().formatar('yyyy-MM-dd') + ' 00:00:00'
              conteudo.enderecos = [[
                logradouro: [id: idLogradouro],
                bairro: [id: idBairro],
                cep: cep,
                numero: numero,
                complemento: complemento,
                principal: true
              ]]
            rp = postar([[idIntegracao: cpf, idGerado: p.id, conteudo: conteudo]], urlHistPessoa)
            se (rp.ok) {
              lp = aguardarLote(rp.lote)
              se (lp.id != null) {
                registrar(n, cpf, 'ENDERECO_INCLUIDO', p.id, '')
              } senao {
                registrar(n, cpf, 'ERRO_HISTORICO_PESSOA', p.id, lp.erro)
              }
            } senao {
              registrar(n, cpf, 'ERRO_POST_HISTORICO_PESSOA', p.id, rp.erro)
            }
            }
          }
        }
      }
    }
  }
}

Resultado.arquivo(retorno)

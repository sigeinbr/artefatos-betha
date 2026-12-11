// Remove a rescisao pendurada em matricula que ja esta TRABALHANDO (ex.: reintegracao que deixou data de saida / folha de rescisao).
// So busca (GET) e DELETE da rescisao. p_confirmar = NAO (padrao) apenas simula; SIM exclui de fato.
// Ticket de origem: Movidesk 71228 (Betha CI-99860)
CONFIRMAR = parametros.p_confirmar.selecionado?.valor ?: 'NAO'
numeros = (parametros.p_matriculas.selecionados.valor ?: []).collect { it.toString() }.join(',').split(/[,; ]+/).findAll { it != null && it.trim() != '' }

urlBase = "https://pessoal.betha.cloud/service-layer/v1/api/"
token = Variavel.TOKEN_FOLHA

arquivo = Arquivo.novo("retorno_rescisao.csv", 'csv', [delimitador: ';'])
arquivo.escrever('Matricula')
arquivo.escrever('Id matricula')
arquivo.escrever('Situacao')
arquivo.escrever('Id rescisao')
arquivo.escrever('Data rescisao')
arquivo.escrever('Afastamentos de demissao')
arquivo.escrever('Resultado')
arquivo.escrever('Mensagem')

registrar = { numero, id, situacao, rescisaoId, rescisaoData, afast, resultado, mensagem ->
  arquivo.novaLinha()
  arquivo.escrever("$numero")
  arquivo.escrever("${id ?: ''}")
  arquivo.escrever("${situacao ?: ''}")
  arquivo.escrever("${rescisaoId ?: ''}")
  arquivo.escrever("${rescisaoData ?: ''}")
  arquivo.escrever("${afast ?: ''}")
  arquivo.escrever("$resultado")
  arquivo.escrever("${(mensagem ?: '').toString().replace(';', ',').replace('\n', ' ')}")
}

percorrer(numeros) { numero ->
  matriculas = Dados.pessoal.v2.matriculas.busca(
    campos: "id, situacao, codigoMatricula(numero, contrato), rescisao(id, data)",
    criterio: "codigoMatricula.numero = '${numero.trim()}'"
  ) ?: []
  imprimir "matricula $numero: ${matriculas.size()} registro(s)"

  se (matriculas.size() == 0) {
    registrar(numero, '', '', '', '', '', 'NAO_ENCONTRADA', 'Nenhuma matricula com este numero')
    continuar()
  }

  percorrer(matriculas) { m ->
    rescisaoId = m.rescisao?.id
    rescisaoData = m.rescisao?.data ? m.rescisao.data.formatar('dd/MM/yyyy') : ''

    afastamentos = Dados.pessoal.v2.afastamentos.busca(
      campos: "id, inicioAfastamento, fimAfastamento, decorrente, tipoAfastamento(descricao, classificacao)",
      criterio: "matricula.id = ${m.id}"
    ) ?: []
    demissao = afastamentos.findAll { a -> a.decorrente?.toString() == 'DEMITIDO' || a.tipoAfastamento?.classificacao?.toString() == 'DEMITIDO' }
    textoAfast = demissao.collect { a -> "${a.id}: ${a.inicioAfastamento} a ${a.fimAfastamento ?: 'aberto'}" }.join(' | ')

    se (rescisaoId == nulo) {
      registrar(numero, m.id, m.situacao, '', '', textoAfast, 'SEM_RESCISAO', 'Matricula nao tem rescisao para excluir')
      continuar()
    }
    se (m.situacao.toString() != 'TRABALHANDO') {
      registrar(numero, m.id, m.situacao, rescisaoId, rescisaoData, textoAfast, 'NAO_EXCLUIDA', "Situacao ${m.situacao}: ajuste a situacao para TRABALHANDO antes (rescisao pode ser legitima)")
      continuar()
    }
    folhaRescisao = Dados.folha.v1.remuneracoes.busca(
      campos: "id",
      criterio: "matricula.id = ${m.id} and tipoProcessamento = 'RESCISAO' and subTipoProcessamento = 'INTEGRAL'"
    ) ?: []
    se (folhaRescisao.size() > 0) {
      registrar(numero, m.id, m.situacao, rescisaoId, rescisaoData, textoAfast, 'NAO_EXCLUIDA', "Nao pode excluir a rescisao enquanto houver folha de rescisao calculada (${folhaRescisao.size()} registro(s))")
      continuar()
    }
    se (demissao.size() > 0) {
      imprimir "ATENCAO matricula $numero: ha afastamento de demissao ($textoAfast). Confira se tem a mesma data da rescisao ($rescisaoData)"
    }

    se (CONFIRMAR != 'SIM') {
      registrar(numero, m.id, m.situacao, rescisaoId, rescisaoData, textoAfast, 'SIMULACAO', 'Seria excluida (p_confirmar = NAO)')
      continuar()
    }

    corpo = JSON.escrever([[idIntegracao: "$rescisaoId", idGerado: rescisaoId, conteudo: [id: rescisaoId]]])
    imprimir "DELETE rescisao $rescisaoId - payload: $corpo"
    resposta = Http.servico(urlBase + "rescisao").chaveIntegracao(token).DELETE(corpo, Http.JSON)
    resposta.imprimir()
    // O Service Layer responde 200 e o DELETE e um LOTE: nao executa em tempo real. Aguarda e consulta o lote ate chegar em
    // EXECUTADO ou ERRO. Qualquer outro status (EXECUTANDO, aguardando...) conta como em andamento.
    lote = resposta.json()
    loteId = lote?.id
    se (loteId == nulo) {
      registrar(numero, m.id, m.situacao, rescisaoId, rescisaoData, textoAfast, 'ERRO', "Sem lote na resposta: ${resposta.conteudo()}")
      continuar()
    }
    situacaoLote = lote.situacao
    tentativas = 0
    while (tentativas < 20 && situacaoLote != "EXECUTADO" && situacaoLote != "ERRO") {
      sleep(5000)
      tentativas = tentativas + 1
      r = Http.servico(urlBase + "pessoa/lotes/${loteId}").chaveIntegracao(token).GET()
      se (r.sucesso()) {
        lote = r.json()
        situacaoLote = lote?.situacao
      }
    }
    item = lote?.retorno ? lote.retorno[0] : nulo
    se (situacaoLote == "EXECUTADO" && (item == nulo || item.situacao == "EXECUTADO")) {
      registrar(numero, m.id, m.situacao, rescisaoId, rescisaoData, textoAfast, 'EXCLUIDA', "Rescisao excluida (lote $loteId)")
    } senao {
      se (situacaoLote == "EXECUTADO" || situacaoLote == "ERRO") {
        registrar(numero, m.id, m.situacao, rescisaoId, rescisaoData, textoAfast, 'ERRO', item?.mensagem ?: "Lote $loteId com situacao $situacaoLote")
      } senao {
        registrar(numero, m.id, m.situacao, rescisaoId, rescisaoData, textoAfast, 'PROCESSANDO', "Lote $loteId ainda em $situacaoLote apos aguardar; confira depois")
      }
    }
  }
}

Resultado.arquivo(arquivo)

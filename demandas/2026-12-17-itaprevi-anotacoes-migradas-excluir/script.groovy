// Exclui em lote movimentacoes pessoais (Service Layer /movimentacao-pessoal) a partir de uma planilha CSV com a coluna "id".
// Ticket de origem: Movidesk 71535 (ITAPREVI). A planilha vem de consulta-ids.sql (m_idGerado das movimentacoes migradas a mais).
// So exclui os ids da planilha (movimentacoes que a migracao criou, ligadas a anotacao da base legada). So consulta no cloud se cada id da planilha ainda existe (pula os ja excluidos); nao busca por criterio:
// registros lancados direto no cloud, fora da migracao, nunca entram.
// EXECUTAR = false (padrao) so simula: le a planilha e lista o que seria excluido. true exclui de fato.
arquivo = parametros.arquivo.valor
ignorarCabecalho = parametros.ignorarCabecalho.selecionado.valor.toString() == 'true' // true = 1a linha e cabecalho
delimitador = parametros.delimitador.valor // padrao ';'
EXECUTAR = parametros.EXECUTAR.selecionado.valor.toString() == 'true' // false = simulacao
pular = (parametros.pular.valor ?: 0).toString().toInteger() // quantos ids pular do inicio (para rodar em partes)
quantidade = (parametros.quantidade.valor ?: 0).toString().toInteger() // quantos ids processar (0 = todos)

urlBase = "https://pessoal.betha.cloud/service-layer/v1/api/"
token = Variavel.TOKEN_FOLHA

LOTE_MAXIMO = 300
// O Studio interrompe o script se o total de sleep/esperar passar de 10 min (ScriptInterruptException) e o arquivo de retorno se perde.
// Por isso o script para de enviar lotes ao chegar em ORCAMENTO_ESPERA segundos esperados; o que sobrar fica como NAO_PROCESSADO: rode de novo (quem ja foi excluido e pulado).
ORCAMENTO_ESPERA = 480
esperado = 0

arquivoRetorno = Arquivo.novo("retorno_exclusao_movimentacao.csv", 'csv', [delimitador: ';'])
arquivoRetorno.escrever('Id')
arquivoRetorno.escrever('Situacao')
arquivoRetorno.escrever('Mensagem')
arquivoRetorno.escrever('Lote')

registrarRetorno = { id, situacao, mensagem, lote ->
  arquivoRetorno.novaLinha()
  arquivoRetorno.escrever("$id")
  arquivoRetorno.escrever("$situacao")
  arquivoRetorno.escrever("${(mensagem ?: '').toString().replace(';', ',').replace('\n', ' ')}")
  arquivoRetorno.escrever("${lote ?: ''}")
}

// O DELETE e um LOTE: a resposta vem 200 mesmo com erro. Espera o lote sair de EXECUTANDO (endpoint de lote e unico).
aguardarLote = { loteId ->
  tentativas = 0
  loteJson = nulo
  while (tentativas < 20 && esperado < ORCAMENTO_ESPERA) {
    sleep(3000)
    esperado = esperado + 3
    tentativas = tentativas + 1
    r = Http.servico(urlBase + "pessoa/lotes/${loteId}").chaveIntegracao(token).GET()
    se (r.sucesso()) {
      loteJson = r.json()
      se (loteJson.situacao != "EXECUTANDO") {
        return loteJson
      }
    }
  }
  return loteJson
}

excluirLote = { ids ->
  corpoLote = []
  percorrer(ids) { id -> corpoLote << [idIntegracao: "$id", idGerado: id, conteudo: [id: id]] }
  imprimir "Excluindo ${ids.size()} movimentacao(oes) pessoal(is)"
  resposta = Http.servico(urlBase + "movimentacao-pessoal").chaveIntegracao(token).DELETE(JSON.escrever(corpoLote), Http.JSON)
  resposta.imprimir()
  se (!resposta.sucesso()) {
    percorrer(ids) { id -> registrarRetorno(id, 'ERRO', resposta.conteudo(), '') }
    return
  }
  loteId = resposta.json()?.id
  se (loteId == nulo) {
    percorrer(ids) { id -> registrarRetorno(id, 'ERRO', "Sem lote na resposta: ${resposta.conteudo()}", '') }
    return
  }
  loteResultado = aguardarLote(loteId)
  se (loteResultado == nulo || loteResultado.situacao == "EXECUTANDO") {
    percorrer(ids) { id -> registrarRetorno(id, 'PROCESSANDO', 'Lote ainda em EXECUTANDO apos aguardar - confira depois', loteId) }
    return
  }
  tratados = [:]
  percorrer(loteResultado.retorno ?: []) { item ->
    tratados["${item.idIntegracao}"] = true
    se (item.situacao == "ERRO") {
      registrarRetorno(item.idGerado ?: item.idIntegracao, 'ERRO', item.mensagem, loteId)
    } senao {
      registrarRetorno(item.idGerado ?: item.idIntegracao, 'EXCLUIDO', 'Excluido com sucesso', loteId)
    }
  }
  percorrer(ids) { id ->
    se (!tratados.containsKey("$id")) {
      registrarRetorno(id, loteResultado.situacao == 'ERRO' ? 'ERRO' : 'SEM_RETORNO', "Lote $loteId ${loteResultado.situacao}, item sem retorno", loteId)
    }
  }
}

leitor = Arquivo.ler(arquivo, 'csv', [encoding: 'iso-8859-1'])
indiceId = 0
se (ignorarCabecalho) {
  cabecalho = leitor.lerLinha().split(delimitador, -1)
  for (i = 0; i < cabecalho.size(); i++) {
    se (cabecalho[i].trim().toUpperCase() == 'ID') {
      indiceId = i
    }
  }
}

ids = []
vistos = [:] // mapa para tirar ids repetidos mantendo a ordem
invalidos = 0
while (leitor.contemProximaLinha()) {
  linhaTexto = leitor.lerLinha()
  se (linhaTexto == nulo || linhaTexto.trim() == '') {
    continuar()
  }
  campos = linhaTexto.split(delimitador, -1)
  texto = campos.size() > indiceId ? campos[indiceId].replaceAll(/[^0-9]/, '') : ''
  se (texto == '') {
    invalidos = invalidos + 1
    continuar()
  }
  idNumero = Long.parseLong(texto)
  se (!vistos.containsKey(idNumero)) {
    vistos[idNumero] = true
    ids << idNumero
  }
}
lista = ids
imprimir "Ids lidos (sem repetidos): ${lista.size()} | linhas sem id valido: $invalidos"

se (pular > 0) {
  lista = lista.size() > pular ? lista.subList(pular, lista.size()) : []
}
se (quantidade > 0 && lista.size() > quantidade) {
  lista = lista.subList(0, quantidade)
}
imprimir "A processar nesta execucao: ${lista.size()} (pular=$pular, quantidade=$quantidade)"

// Quais dos ids ainda existem no cloud (Dados.pessoal.v2.movimentacao). Chave em texto para nao depender de Integer x Long.
existentesDoLote = { ids ->
  achados = Dados.pessoal.v2.movimentacao.busca(campos: "id", criterio: "id in (${ids.join(',')})") ?: []
  mapa = [:]
  percorrer(achados) { m -> mapa["${m.id}"] = true }
  return mapa
}

se (!EXECUTAR) {
  imprimir "EXECUTAR=false - simulacao, nada sera excluido"
}

inicio = 0
while (inicio < lista.size() && esperado < ORCAMENTO_ESPERA) {
  fim = Math.min(inicio + LOTE_MAXIMO, lista.size())
  fatia = lista.subList(inicio, fim)
  existentes = existentesDoLote(fatia)
  pendentes = []
  percorrer(fatia) { id ->
    se (existentes.containsKey("$id")) {
      pendentes << id
    } senao {
      registrarRetorno(id, 'JA_EXCLUIDO', 'Nao existe mais no cloud (pulado)', '')
    }
  }
  imprimir "Lote ${inicio}-${fim}: ${pendentes.size()} existem, ${fatia.size() - pendentes.size()} ja excluidos | esperado ${esperado}s"
  se (!EXECUTAR) {
    percorrer(pendentes) { id -> registrarRetorno(id, 'SIMULACAO', 'Seria excluido (EXECUTAR=false)', '') }
  } senao {
    se (pendentes.size() > 0) {
      excluirLote(pendentes)
    }
  }
  inicio = fim
}

se (inicio < lista.size()) {
  imprimir "Orcamento de espera esgotado: ${lista.size() - inicio} ids nao processados. Rode de novo com os mesmos parametros."
  percorrer(lista.subList(inicio, lista.size())) { id -> registrarRetorno(id, 'NAO_PROCESSADO', 'Orcamento de tempo esgotado; rode de novo', '') }
}

Resultado.arquivo(arquivoRetorno)

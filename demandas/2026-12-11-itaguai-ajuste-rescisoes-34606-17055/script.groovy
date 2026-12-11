// Ticket 71080 - Prefeitura de Itaguaí. ESTE SCRIPT GRAVA: quem executa é o técnico, depois de ver a SIMULAÇÃO.
// ATENÇÃO: no Studio o GET deu "500 Falha ao efetuar o parse da resposta do servidor de autenticação" com Variavel.TOKEN_FOLHA; o ajuste foi aplicado pelo técnico no Postman com este mesmo corpo. Não validado no Studio.
// 1) matrícula 34606: afastamento por demissão (RESCISAO / DEMITIDO) com data final 31/12/2025 -> data final (fimAfastamento) 01/02/2023
// 2) matrícula 17055: excluir o afastamento por rescisão de id 47913205
TOKEN_INTEGRACAO = Variavel.TOKEN_FOLHA
URL_AFASTAMENTO = "https://pessoal.betha.cloud/service-layer/v1/api/afastamento"
NOVA_DATA_FINAL = "2023-02-01"
ID_AFASTAMENTO_EXCLUIR = 47913205

fonteMatriculas = Dados.pessoal.v2.matriculas
fonteAfastamentos = Dados.pessoal.v2.afastamentos
camposAfastamento = "id, inicioAfastamento, fimAfastamento, decorrente, retornoTrabalho, tipoAfastamento(descricao, classificacao), matricula(codigoMatricula(numero), id, situacao, tipo)"

// --- 1) matrícula 34606
matricula = fonteMatriculas.busca(criterio: "codigoMatricula.numero = '34606'", campos: "id, codigoMatricula(numero, contrato)", primeiro: true)
imprimir "matricula 34606 -> id " + matricula?.id
dados = fonteAfastamentos.busca(criterio: "matricula.id = " + matricula.id, campos: camposAfastamento)
alvos = dados.findAll { it.decorrente.toString() == "RESCISAO" && it.fimAfastamento?.formatar("yyyy-MM-dd") == "2025-12-31" }
imprimir "afastamentos por RESCISAO com data final 31/12/2025: " + alvos.size()
if (alvos.size() == 1) {
  a = alvos[0]
  imprimir "ALVO id=" + a.id + " inicio=" + a.inicioAfastamento?.formatar("dd/MM/yyyy") + " fim=" + a.fimAfastamento?.formatar("dd/MM/yyyy")
  conteudo = Http.servico(URL_AFASTAMENTO + "/" + a.id).chaveIntegracao(TOKEN_INTEGRACAO).GET().json()
  imprimir "conteudo antes: " + conteudo
  if (conteudo?.id == null) {
    imprimir "PAROU: o GET nao devolveu o afastamento: " + conteudo
    alvos = []
  }
  if (alvos.size() == 1) {
  // o afastamento passa a ter 1 dia (inicio = fim = retorno), por isso quantidade e quantidadeDias = 1
  conteudo.fimAfastamento = NOVA_DATA_FINAL
  conteudo.retornoTrabalho = NOVA_DATA_FINAL
  conteudo.quantidade = 1
  conteudo.quantidadeDias = 1
  conteudo.remove("version")
  payload = JSON.escrever([[idIntegracao: a.id.toString(), idGerado: a.id, conteudo: conteudo]])
  imprimir "enviando: " + payload
  resposta = Http.servico(URL_AFASTAMENTO).chaveIntegracao(TOKEN_INTEGRACAO).POST(payload, Http.JSON).json()
  imprimir "resposta: " + resposta
  }
} else {
  imprimir "NAO ALTEROU: esperado exatamente 1 afastamento"
}

// --- 2) matrícula 17055
excluir = fonteAfastamentos.busca(criterio: "id = " + ID_AFASTAMENTO_EXCLUIR, campos: camposAfastamento)
excluir.each { e ->
  numero = e.matricula?.codigoMatricula?.numero
  if (numero.toString() == "17055" && e.decorrente.toString() == "RESCISAO") {
    payload = JSON.escrever([[idIntegracao: e.id.toString(), idGerado: e.id, conteudo: [id: e.id]]])
    imprimir "excluindo afastamento " + e.id + " da matricula " + numero + ": " + payload
    resposta = Http.servico(URL_AFASTAMENTO).chaveIntegracao(TOKEN_INTEGRACAO).DELETE(payload, Http.JSON).json()
    imprimir "resposta: " + resposta
  } else {
    imprimir "NAO EXCLUIU: matricula ou decorrente nao conferem"
  }
}

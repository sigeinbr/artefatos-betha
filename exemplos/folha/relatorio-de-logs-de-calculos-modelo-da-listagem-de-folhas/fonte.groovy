UtilParam = importar("utilitario_parametro")

esquema = [
  competencia        	: Esquema.caracter,
  tipoProcessamento  	: Esquema.caracter,
  subTipoProcessamento	: Esquema.caracter,
  tipoMensagem       	: Esquema.caracter,
  mensagem				: Esquema.caracter,
  codigoMatricula		: Esquema.caracter,
  pessoaNome        	: Esquema.caracter
]

// Fonte de logs
fonteLogs = Dados.folha.v2.logs
fonte = Dados.dinamico.v2.novo(esquema)
fonteSelecaoAvancada = Dados.pessoal.v2.selecaoAvancada

// -------------------------- Parâmetro Seleção Avançada --------------------------
filtroSelecaoAvancada = ''
if (parametros.selecaoAvancada.valor != null) {
  selecaoAvancada = ("" + parametros.selecaoAvancada.valor).substituir("[", "").substituir("]", "").split(",")
  selecaoId = ("" + selecaoAvancada).substituir("[", "").substituir("]", "")
  filtroSelecaoAvancada = "id in ($selecaoId)"
  imprimir "filtroSelecaoAvancada: " + filtroSelecaoAvancada
} else {
  suspender "É obrigatório informar uma seleção avançada para gerar o relatório de Logs de Cálculos"
}

// -------------------------- Validando a Seleção Avançada --------------------------
dadosSelecaoAvancada = fonteSelecaoAvancada.buscaSelecaoAvancada(criterio: filtroSelecaoAvancada, campos: "id")
if (dadosSelecaoAvancada.size() <= 0) {
  suspender "A seleção avançada não existe ou já foi removida do sistema. Caso a seleção tenha origem na listagem de folhas, trata-se de uma seleção temporária, que é removida após a execução do relatório. Verifique o parâmetro informado e tente novamente"
}

fonteLogs.buscaLogs(
  campos: "matricula(pessoa(id, nome), codigoMatricula(numero, contrato, digitoVerificador), organograma(configuracao(id, descricao), id, descricao, numero, nivel), grupoFuncional(id, descricao), id, tipo), id, tipoProcessamento, subTipoProcessamento, competencia, tipo, mensagem, dataCalculo",
  parametros: ["selecaoAvancada": filtroSelecaoAvancada]
).each { itemLogs ->
  
  
  fonte.inserirLinha(
    competencia: "${itemLogs.competencia}",
    tipoProcessamento: itemLogs.$tipoProcessamento.get("descricao"),
    subTipoProcessamento: itemLogs.$subTipoProcessamento.get("descricao"),
    tipoMensagem: itemLogs?.$tipo.descricao,
    mensagem: itemLogs.mensagem,
    dataCalculo: itemLogs.dataCalculo,
    codigoMatricula: itemLogs.matricula.codigoMatricula.numero + " / " + (itemLogs.matricula.codigoMatricula.contrato ? itemLogs.matricula.codigoMatricula.contrato : "0"),
    pessoaNome: itemLogs.matricula.pessoa.nome
  )
}

retornar fonte
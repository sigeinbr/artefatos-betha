// [AGENTE] Fonte - Entradas do almoxarifado - Porto Real
// Uma linha por entrada FINALIZADA no período, agrupada por "Entidade - Almoxarifado".
esquema = [
  grupo: Esquema.caracter,
  idEntrada: Esquema.inteiro,
  dataEntrada: Esquema.caracter,
  numeroNF: Esquema.caracter,
  dataNF: Esquema.caracter,
  fornecedor: Esquema.caracter,
  valorEntrada: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema)

// Parâmetros: período obrigatório; entidade e almoxarifado opcionais
p_entidade     = parametros.p_entidade?.selecionado?.valor
p_almoxarifado = parametros.p_almoxarifado?.selecionado?.valor
p_dataInicial  = parametros.p_dataInicial?.valor
p_dataFinal    = parametros.p_dataFinal?.valor

se (!p_dataInicial || !p_dataFinal) {
  suspender('Informe a data inicial e a data final')
}
se (p_dataInicial > p_dataFinal) {
  suspender('A data inicial deve ser menor ou igual à data final')
}

// datas SEM aspas no critério-texto (conhecimento/_geral/licoes/2026-11-26-data-sem-aspas-no-criterio-texto.md)
dataIni = p_dataInicial.formatar("yyyy-MM-dd'T'00:00:00")
dataFim = p_dataFinal.formatar("yyyy-MM-dd'T'23:59:59")
criterio = "situacaoEntrada = 'FINALIZADA' and dataEntrada >= $dataIni and dataEntrada <= $dataFim"
se (p_entidade ?: falso) {
  criterio += " and entidade.id = $p_entidade"
}
se (p_almoxarifado ?: falso) {
  criterio += " and almoxarifado.id = $p_almoxarifado"
}

// R$ Entrada = soma dos itens (valorTotalItens), pedido do técnico em 2026-11-27
campos = "id, dataEntrada, numeroComprovante, valorTotalItens, fornecedor(pessoa(nome)), almoxarifado(id, descricao), entidade(id, nome)"
entradas = Dados.almoxarifado.v1.entradaMaterial.busca(criterio: criterio, campos: campos)

texto = { v -> v ? ("" + v).trim() : "" }

linhas = []
percorrer (entradas) { e ->
  linhas << [
    grupo: "${texto(e.entidade?.nome)} - ${texto(e.almoxarifado?.descricao)}".toString(),
    idEntrada: e.id,
    data: e.dataEntrada,
    numeroNF: texto(e.numeroComprovante),
    fornecedor: texto(e.fornecedor?.pessoa?.nome) ?: "Não informado",
    valorEntrada: e.valorTotalItens ?: 0
  ]
}

// Ordenação: grupo (exigido pelo agrupamento do relatório), data de entrada e id
linhas.sort { a, b -> a.grupo <=> b.grupo ?: a.data <=> b.data ?: a.idEntrada <=> b.idEntrada }

linhas.each { l ->
  fonte.inserirLinha(
    grupo: l.grupo,
    idEntrada: l.idEntrada,
    dataEntrada: l.data ? l.data.formatar("dd/MM/yyyy") : "",
    numeroNF: l.numeroNF,
    dataNF: "",
    fornecedor: l.fornecedor,
    valorEntrada: l.valorEntrada
  )
}

retornar fonte
// 2026-11-27
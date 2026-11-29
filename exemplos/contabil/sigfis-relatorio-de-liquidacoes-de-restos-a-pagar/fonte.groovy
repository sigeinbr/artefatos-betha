//Criado em 20/08/2026 por pedro.correa com base no ticket do movidesk da Custom 68280 - Relatório para conferir os valores do arquivo do SIGFIS RemessaLiquidacaoRestosPagar

dadosSIGFIS = importar("util_sigfis_dados_2026");
utilFormatacao = importar("custom_utilitarios_formatacoes_contabil")

//esquema
esquema = [
  Competencia: Esquema.caracter,
  Empenho: Esquema.caracter,
  Liquidacao: Esquema.caracter,
  DataLiquidacao: Esquema.caracter,
  ValorLiquidacao: Esquema.numero,
  ResponsaveisLiquidacao: Esquema.caracter,
  TipoDocumento: Esquema.caracter,
  CodigoOrgao: Esquema.caracter,
  CodigoUnidadeOrcamentaria: Esquema.caracter,
  SubElementos: Esquema.objeto([
    Valor: Esquema.numero,
    NaturezaDespesa: Esquema.caracter
  ])
  //ConsignacoesRetencoes: ConsignacoesRetencoes
]

fonte = Dados.dinamico.v2.novo(esquema)

//parâmetros
p_exercicio = parametros.p_exercicio.valor
p_entidade = parametros.p_entidade.selecionado.valor
p_mes = parametros.p_mes.selecionado.valor.toInteger()

//pegando dados da busca do SIGFIS
dados = dadosSIGFIS.getRemessaLiquidacaoRestosPagar(p_exercicio, p_entidade, p_mes, 0)

dados.each{ k,irlrp ->
  fonte.inserirLinha(
    Competencia: Date.parse("yyyyMM", irlrp.Competencia).format("MM/yyyy"),
    Empenho: "$irlrp.NumeroEmpenho/$irlrp.AnoEmpenho",
    Liquidacao: "$irlrp.NumeroNotaLiquidacao/$irlrp.AnoLiquidacao",
    DataLiquidacao: Date.parse("yyyy-MM-dd", irlrp.DataLiquidacao).format("dd/MM/yyyy"),
    ValorLiquidacao: irlrp.ValorLiquidacao,
    ResponsaveisLiquidacao: irlrp.ResponsaveisLiquidacao.collect{
      utilFormatacao.formatarCampoPadrao("CPF",it.CPFResponsavel)
    }.join("<br>"),
    TipoDocumento: irlrp.TipoDocumento,
    CodigoOrgao: irlrp.CodigoOrgao,
    CodigoUnidadeOrcamentaria: irlrp.CodigoUnidadeOrcamentaria,
  	SubElementos:[
      Valor: irlrp.SubElementos[0].Valor,
      NaturezaDespesa: irlrp.SubElementos[0].NaturezaDespesa
    ]
  )
}

retornar fonte
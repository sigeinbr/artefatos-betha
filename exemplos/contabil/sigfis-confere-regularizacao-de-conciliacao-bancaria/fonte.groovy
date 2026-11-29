dadosSigfis = importar "util_sigfis_dados_2026"

esquema = [
  CodigoUnidadeGestora: Esquema.caracter,
  //Exercicio: Esquema.caracter,
  Competencia: Esquema.caracter,
  Banco: Esquema.caracter,
  Agencia: Esquema.caracter,
  Conta: Esquema.caracter,
  TipoConta: Esquema.caracter,
  DataPendencia: Esquema.caracter,
  //AnoConciliacaoBancaria: Esquema.caracter,
  ConciliacaoBancaria: Esquema.caracter,
  DataRegularizacao: Esquema.caracter,
  ValorRegularizacao: Esquema.numero,
  Descricao: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

//parametros
p_entidade = parametros.p_entidade.selecionado.valor
p_exercicio = parametros.p_exercicio.valor
p_mes = parametros.p_mes.selecionado.valor.toInteger()

//buscando código da unidade gestora
fonteEntidades = Dados.contabilidade.v1.entidades;
dadosEntidades = fonteEntidades.busca(campos: "camposAdicionais(padrao(unidade_tce))", criterio:"id = $p_entidade", primeiro:true)
codigoUnidadeGestora = dadosEntidades.camposAdicionais.padrao.unidade_tce

//buscando dados que iriam para o arquivo do sigfis
dadosFonte = dadosSigfis.getRemessaRegularizacaoConciliacaoBancaria(p_exercicio, p_entidade, p_mes, codigoUnidadeGestora)

dadosFonte.each{key, irrcb ->
  fonte.inserirLinha(
    CodigoUnidadeGestora: irrcb.CodigoUnidadeGestora,
    //Exercicio: irrcb.Exercicio,
    Competencia: Date.parse("yyyyMM",irrcb.Competencia).format("MM/yyyy"),
    Banco: irrcb.Banco,
    Agencia: irrcb.Agencia_num + (irrcb.Agencia_dig.trim() ? "-$irrcb.Agencia_dig" : ""),
    Conta: irrcb.Conta_num + (irrcb.Conta_dig.trim() ? "-$irrcb.Conta_dig" : ""),
    TipoConta: irrcb.TipoConta,
    DataPendencia: Date.parse("yyyy-MM-dd", irrcb.DataPendencia).format("dd/MM/yyyy"),
    ConciliacaoBancaria: irrcb.NumeroConciliacaoBancaria+"/"+irrcb.AnoConciliacaoBancaria,
    DataRegularizacao: Date.parse("yyyy-MM-dd", irrcb.DataRegularizacao).format("dd/MM/yyyy"),
    ValorRegularizacao: irrcb.ValorRegularização,
    Descricao: irrcb.Descricao
  )
}

retornar fonte
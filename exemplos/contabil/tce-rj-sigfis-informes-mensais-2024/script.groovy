//Importar Componentes
arquivosSIGFIS = importar("util_sigfis_arquivos_2024");
funcoesSIGFIS = importar("util_sigfis_funcoes_2024");

//Definição dos Parametros
loa = parametros.exercicio.selecionado.valor
exercicio = Dados.contabilidade.v1.loa.busca(criterio: "id = $loa", campos: "exercicio.ano", primeiro:true).exercicio?.ano?:0
entidadeId = Numeros.numero(parametros.entidade.selecionado.valor)
arquivos = parametros.arquivos.selecionados.valor
mes = Numeros.numero(parametros.mes.selecionado.valor)

//Mapas e Variáveis
listaValidacoes = [];
fonteEntidades = funcoesSIGFIS.getEntidadesById()[[id: entidadeId]]
codigoUnidadeGestora = fonteEntidades?.unidade_tce?:""
entidadeNome = fonteEntidades?.nome?:""

imprimir "---- PARÂMETROS -----"
imprimir "loa: $loa"
imprimir "exercicio: $exercicio"
imprimir "entidadeId: $entidadeId"
imprimir "codigoUnidadeGestora: $codigoUnidadeGestora"
imprimir "arquivos: $arquivos"
imprimir "mes: $mes"

se(codigoUnidadeGestora == ""){
  listaValidacoes << [
    tipoMsg: 'E',
    msg: "Unidade TCE não preenchido para a entidade: $entidadeNome.",
    sistema: entidadeId,
    link: "",
    solucao: "Acessar o cadastro de entidade (Administrando >> Entidades) e preencher o campo adicional 'Unidade TCE'"
  ]
}

arqsMes0 = [
  "RemessaContaBancaria",
  "RemessaConciliacaoBancaria",
  "RemessaInscricaoRestosPagar"
]

arqsMensais = [
  "RemessaAlteracaoOrcamentariaReceita",
  "RemessaReceitaArrecadada",
  "RemessaAlteracaoOrcamentariaDespesa",
  "RemessaEmpenho",
  "RemessaEmpenhoAtoJuridico",
  "RemessaEmpenhoInstrumentoPrevio",
  "RemessaAnulacaoDeEmpenho",
  "RemessaLiquidacaoDeEmpenho",
  "RemessaLiquidacaoEmpenhoFolhaPagamento",
  "RemessaLiquidacaoEmpenhoAdiantamento",
  "RemessaLiquidacaoEmpenhoDiaria",
  "RemessaLiquidacaoEmpenhoNotaFiscal",
  "RemessaLiquidacaoEmpenhoDocumentoDiverso",
  "RemessaAnulacaoDeLiquidacaoDeEmpenho",
  "RemessaPagamentoDeEmpenho",
  "RemessaPagamentoDeEmpenhoConsignacaoRetencao",
  "RemessaAnulacaoPagamentoDeEmpenho",
  "RemessaAnulacaoPagamentoDeEmpenhoConsignacaoRetencao",
  "RemessaRestosPagarCancelamento",
  "RemessaLiquidacaoRestosPagar",
  "RemessaLiquidacaoRestosPagarFolhaPagamento",
  "RemessaLiquidacaoRestosPagarAdiantamento",
  "RemessaLiquidacaoRestosPagarDiaria",
  "RemessaLiquidacaoRestosPagarNotaFiscal",
  "RemessaLiquidacaoRestosPagarDocumentoDiverso",
  "RemessaLiquidacaoRestosPagarAnulacao",
  "RemessaPagamentoRestosPagar",
  "RemessaPagamentoRestosPagarAnulacao",
  "RemessaPagamentoRestosPagarConsignacaoRetencao",
  "RemessaAnulacaoPagamentoRestosPagarConsignacaoRetencao",
  "RemessaContaBancaria",
  "RemessaConciliacaoBancaria",
  "RemessaRegularizacaoConciliacaoBancaria",
  "RemessaBalancete"
]

arqsMes13 = [
  "RemessaInscricaoRestosPagarM13",
  "RemessaBalanceteM13"
]

switch(mes) {
  case 0:
  	arquivosFiltro = arquivos.size > 0 ? arquivos : arqsMes0
    arquivosGerar = arqsMes0
    break;
  case 13:
  	arquivosFiltro = arquivos.size > 0 ? arquivos : arqsMes13
    arquivosGerar = arqsMes13
    break;
  default:
    arquivosFiltro = arquivos.size > 0 ? arquivos : arqsMensais
    arquivosGerar = arqsMensais
    break;
}

arquivosGerar.each{ arq ->
  se (arquivosFiltro.contains(arq)) {
    imprimir arq
    log = arquivosSIGFIS["get${arq}"](exercicio, entidadeId, mes, codigoUnidadeGestora)
    log.each { listaValidacoes << it }
  }
}

nomeArquivo = 'SIGFIS_INFORMES_MENSAIS_' + codigoUnidadeGestora + '_' + exercicio + Caracteres.direita('00'+mes,2) + '.zip'
if(listaValidacoes.size() > 0){
  logHtml = importar "util.log";
  parametrosHTML = [
    Entidade: [nome: 'Entidade', valor: entidadeId],
    Ano:      [nome: 'Exercício', valor: exercicio],
    Mes:      [nome: 'Mês', valor: mes],
    Assunto:  [nome: 'Assunto', valor: "SIGFIS - Informes Mensais"]
  ]

  logHtml.insereLogHtml(entidadeId, 'SIGFIS - Informes Mensais', listaValidacoes);
  logHtml.montaLogHtml('SIGFIS - Informes Mensais',parametrosHTML)
  logHtml.salvarHtml(nomeArquivo)
}
Resultado.nome(nomeArquivo);
imprimir "-------------------------------------------";
imprimir "Execução Finalizada"
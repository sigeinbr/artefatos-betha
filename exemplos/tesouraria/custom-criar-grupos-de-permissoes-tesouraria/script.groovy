permissoesConsulta = [:];
permissoesPagamento = [:];
permissoesTesouraria = [:];

url = 'https://plataforma-autorizacoes.betha.cloud/user-accounts/v0.1/api/management/groups';

authorization = parametros.authorization.valor;
appContext = parametros.appContext.valor;
userAccess = parametros.userAccess.valor;

requisicaoItem = Http.servico(url);
requisicaoItem.cabecalho('Authorization', authorization);
requisicaoItem.cabecalho('App-Context', appContext);
requisicaoItem.cabecalho('User-Access', userAccess);
requisicaoItem.cabecalho('Content-Type', "application/json");

permissoesConsulta = [  
  name: 'Consulta',
  permissions: [
    [id: "AdministracaoRecursoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AgenciasBancariasPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AjusteBancarioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AjusteRecursoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AnulacaoArrecadacaoExtraClassificacaoPageMapping", revokedOperations:["criar","editar","emitir_nota_anulacao","excluir"]],
    [id: "AnulacaoArrecadacaoExtraPageMapping", revokedOperations:["criar","editar","emitir_nota_anulacao","excluir"]],
    [id: "AnulacaoArrecadacaoOrcamentariaPageMapping", revokedOperations:["criar","editar","emitir_nota_anulacao","excluir"]],
    [id: "AnulacaoDocumentoPagamentoDespesaExtraPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AnulacaoDocumentoPagamentoEmpenhoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AnulacaoDocumentoPagamentoSubempenhoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AplicacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ArrecadacaoExtraClassificacaoPageMapping", revokedOperations:["criar","editar","emitir_nota","emitir_relatorio","excluir"]],
    [id: "ArrecadacaoExtraPageMapping", revokedOperations:["criar","editar","emitir_nota","emitir_relatorio","excluir"]],
    [id: "ArrecadacaoOrcamentariaPageMapping", revokedOperations:["criar","editar","emitir_nota","emitir_relatorio","excluir"]],
    [id: "AssinantePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AssinaturaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AtoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "BairroPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "CartaoCorporativoCredorPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ChequePageMapping", revokedOperations:["anular","criar","editar","emitir","excluir"]],
    [id: "ClassificacaoContaBancariaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConciliacaoBancariaPageMapping", revokedOperations:["fechar","criar","editar","reabrir","excluir"]],
    [id: "CondominioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoNaturezaDespesaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoNaturezaReceitaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ParametroContratoRateioPageMapping", revokedOperations:["editar"]],
    [id: "ConfiguracaoFuncionalPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoOrganogramaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoRecursoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoRemessaBancariaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoCartaoCorporativoPageMapping", revokedOperations:["editar"]],
    [id: "ContaBancariaEntidadePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ContratoRateioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "CredorPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConciliacaoBancariaCriterioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DeducaoReceitaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DepositoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DespesaExtraPageMapping", revokedOperations:["criar","editar","emitir_nota","emitir_relatorio","excluir"]],
    [id: "DevolucaoReceitaPageMapping", revokedOperations:["criar","editar","emitir_nota","excluir"]],
    [id: "DistritoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DividaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "EmendaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "EmpenhoPageMapping", revokedOperations:["criar","editar","emitir_nota","emitir_relatorio","excluir"]],
    [id: "EntidadeCtbPageMapping", revokedOperations:["editar"]],
    [id: "EstadoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "FuncaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "GrupoConfiguracaoAssinaturaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "LogradouroPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "LoteamentoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "MarcadorPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "MovimentoPageMapping", revokedOperations:["criar","editar","emitir","fechar","reabrir","excluir"]],
    [id: "MunicipioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "NaturezaDespesaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "NaturezaReceitaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "OrganogramaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "PagamentoPageMapping", revokedOperations:["criar","editar","emitir_nota","excluir"]],
    [id: "PacotePagamentoPageMapping", revokedOperations:["editar","emitir_relatorio","emitir_ordem","gerar_remessa","pagar","reabrir_pacote"]],
    [id: "ParametroTesourariaPageMapping", revokedOperations:["editar"]],
    [id: "ParametroTesourariaEntidadePageMapping", revokedOperations:["criar","editar"]],
    [id: "ParametroImplantacaoTesourariaPageMapping", revokedOperations:["editar"]],
    [id: "TransparenciaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TransparenciaCloudPageMapping", revokedOperations:["criar"]],
    [id: "PermissionamentoAvancadoGrupoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "PermissionamentoAvancadoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ReceitaExtraPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RecursoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoNaturezaDespesaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoNaturezaReceitaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoOrganogramaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoRecursoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ResgatePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ResponsavelPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RetencaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SaldoInicialEmDinheiroPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SaldoInicialBancarioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SaquePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SubfuncaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoAdministracaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoAplicacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoDocumentoConciliacaoBancariaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoMovimentacaoConciliacaoBancariaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoResponsavelPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TransacaoFinanceiraPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TransferenciaPageMapping", revokedOperations:["criar","editar","emitir_nota","excluir"]],
    [id: "VariacaoRppsPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AreaAtuacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "CargaTransparenciaCloudPageMapping", revokedOperations:["criar"]]
    
    /*[id: "DividaConsolidadaPageMapping", revokedOperations:[]], PERMISSÕES SEM OPERAÇÃO
    [id: "AgenciaBancariaPageMapping", revokedOperations:[]],
    [id: "CartaoCorporativoPageMapping", revokedOperations:[]],
    [id: "CepPageMapping", revokedOperations:[]],
    [id: "CondicaoPageMapping", revokedOperations:[]],
    [id: "ConfiguracaoContaCorrenteCondicaoPageMapping", revokedOperations:[]],
    [id: "CondicaoComponentePageMapping", revokedOperations:[]],
    [id: "LoteContaCorrentePageMapping", revokedOperations:[]],
    [id: "ContaBancariaCredorPageMapping", revokedOperations:[]],
    [id: "DespesaLoaPageMapping", revokedOperations:[]],
    [id: "EncerramentoPeriodoPageMapping", revokedOperations:[]],
    [id: "HistoricoPageMapping", revokedOperations:[]],
    [id: "AnulacaoEmpenhoItemPageMapping", revokedOperations:[]],
    [id: "AnulacaoLiquidacaoItemPageMapping", revokedOperations:[]],
    [id: "EmpenhoItemPageMapping", revokedOperations:[]],
    [id: "LiquidacaoItemPageMapping", revokedOperations:[]],
    [id: "LoteMarcadorPageMapping", revokedOperations:[]],
    [id: "NaturezaJuridicaPageMapping", revokedOperations:[]],
    [id: "PaisPageMapping", revokedOperations:[]],
    [id: "ParametroGlobalPageMapping", revokedOperations:[]],
    [id: "PeriodoPageMapping", revokedOperations:[]],
    [id: "ProjecaoAtuarialPlanoFinanceiroPageMapping", revokedOperations:[]],
    [id: "ProjecaoAtuarialPageMapping", revokedOperations:[]],
    [id: "ReaberturaPeriodoPageMapping", revokedOperations:[]],
    [id: "ReceitaLoaPageMapping", revokedOperations:[]],
    [id: "RegiaoPageMapping", revokedOperations:[]],
    [id: "RegraDesdobramentoContaPageMapping", revokedOperations:[]],
    [id: "TipoLogradouroPageMapping", revokedOperations:[]],
    [id: "TransferenciaLdoPageMapping", revokedOperations:[]],
    [id: "GerenciadorServicoIntegracaoPageMapping", revokedOperations:[]],
    [id: "InicioExercicioPageMapping", revokedOperations:[]],
    [id: "ManagerPeriodoPageMapping", revokedOperations:[]],
    [id: "ClassificacaoContabilScriptPageMapping", revokedOperations:[]],
    [id: "RegraDocumentoEscrituracaoScriptPageMapping", revokedOperations:[]],
    [id: "DespesaOrcamentariaPageMapping", revokedOperations:[]],
    [id: "IntegracaoServicoComprasEmpenhoPageMapping", revokedOperations:[]],
    [id: "IntegracaoServicoFolhaPagamentoPageMapping", revokedOperations:[]]*/
  ]
]

respostaPOST = requisicaoItem.POST(permissoesConsulta, Http.JSON);
respostaPOST.imprimir();

permissoesPagamento = [  
  name: 'Pagamento',
  permissions: [
    [id: "ContaBancariaEntidadePageMapping", revokedOperations: []],
    //[id: "ClassificacaoContaBancariaPageMapping", revokedOperations: []],
    [id: "TransacaoFinanceiraPageMapping", revokedOperations: []],
    [id: "ConciliacaoBancariaPageMapping", revokedOperations: []],
    /*[id: "ConciliacaoBancariaCriterioPageMapping", revokedOperations: []],
    [id: "TipoDocumentoConciliacaoBancariaPageMapping", revokedOperations: []],
    [id: "TipoMovimentacaoConciliacaoBancariaPageMapping", revokedOperations: []],*/
    [id: "PacotePagamentoPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesPagamento, Http.JSON);
respostaPOST.imprimir();

permissoesTesouraria = [  
  name: 'Tesouraria',
  permissions: [
    [id: "AgenciasBancariasPageMapping", revokedOperations: []],
    //[id: "AgenciaBancariaPageMapping", revokedOperations: []],
    [id: "ChequePageMapping", revokedOperations: []],
    [id: "ContaBancariaEntidadePageMapping", revokedOperations: []],
    //[id: "ClassificacaoContaBancariaPageMapping", revokedOperations: []],
    [id: "TransacaoFinanceiraPageMapping", revokedOperations: []],
    [id: "AjusteBancarioPageMapping", revokedOperations: []],
    [id: "AplicacaoPageMapping", revokedOperations: []],
    //[id: "TipoAplicacaoPageMapping", revokedOperations: []],
    [id: "DepositoPageMapping", revokedOperations: []],
    [id: "ResgatePageMapping", revokedOperations: []],
    [id: "SaldoInicialBancarioPageMapping", revokedOperations: []],
    //[id: "SaldoInicialEmDinheiroPageMapping", revokedOperations: []],
    [id: "SaquePageMapping", revokedOperations: []],
    [id: "ConciliacaoBancariaPageMapping", revokedOperations: []],
    /*[id: "ConciliacaoBancariaCriterioPageMapping", revokedOperations: []],
    [id: "TipoDocumentoConciliacaoBancariaPageMapping", revokedOperations: []],
    [id: "TipoMovimentacaoConciliacaoBancariaPageMapping", revokedOperations: []],*/
    [id: "TransferenciaPageMapping", revokedOperations: []],
    //[id: "TransferenciaLdoPageMapping", revokedOperations: []],
    [id: "AjusteRecursoPageMapping", revokedOperations: []],
    [id: "AnulacaoArrecadacaoOrcamentariaPageMapping", revokedOperations: []],
    /*[id: "AnulacaoArrecadacaoExtraPageMapping", revokedOperations: []],
    [id: "AnulacaoArrecadacaoExtraClassificacaoPageMapping", revokedOperations: []],
    [id: "ArrecadacaoExtraClassificacaoPageMapping", revokedOperations: []],
    [id: "ArrecadacaoExtraPageMapping", revokedOperations: []],*/
    [id: "ArrecadacaoOrcamentariaPageMapping", revokedOperations: []],
    [id: "DevolucaoReceitaPageMapping", revokedOperations: []],
    //[id: "DocumentoPagamentoDevolucaoReceitaPageMapping", revokedOperations: []],
    [id: "PacotePagamentoPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesTesouraria, Http.JSON);
respostaPOST.imprimir();
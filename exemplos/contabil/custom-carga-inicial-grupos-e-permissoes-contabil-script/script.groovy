permissoesAdiantamento = [:];
permissoesConsulta = [:];
permissoesEmpenho = [:];
permissoesLiquidacao = [:];
permissoesOrcamento = [:];
permissoesSIGFIS = [:];
permissoesTesouraria = [:];
url = 'https://useraccounts.cloud.betha.com.br/user-accounts/v0.1/api/management/groups';

authorization = parametros.authorization.valor;
appContext = parametros.appContext.valor;
userAccess = parametros.userAccess.valor;

requisicaoItem = Http.servico(url);
requisicaoItem.cabecalho('Authorization', authorization);
requisicaoItem.cabecalho('App-Context', appContext);
requisicaoItem.cabecalho('User-Access', userAccess);
requisicaoItem.cabecalho('Content-Type', "application/json");

permissoesAdiantamento = [  
  name: 'Adiantamento',
  permissions: [
    [id: "AdiantamentoPageMapping", revokedOperations: []],
    [id: "AnulacaoPrestacaoContasPageMapping", revokedOperations: []],
    [id: "PrestacaoContasPageMapping", revokedOperations: []],
    [id: "DevolucaoAdiantamentoPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesAdiantamento, Http.JSON);
respostaPOST.imprimir();

permissoesConsulta = [  
  name: 'Consulta',
  permissions: [
    [id: "AgenciasBancariasPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ContaBancariaEntidadePageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AssinantePageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "CredorPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "OrdenadorDespesaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ResponsavelPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AssinaturaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AtoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "FonteDivulgacaoAtosPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "NaturezaTextoJuridicoAtosPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TipoAtoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "BairroPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "CondominioPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "DistritoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "EstadoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "LogradouroPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "LoteamentoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "MunicipioPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ClassificacaoContabilPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ClassificacaoContaBancariaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "DeducaoReceitaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "DespesaNaoPrevistaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "GrupoConfiguracaoAssinaturaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ValidacaoLotePageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "MarcadorPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "NaturezaDiariaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "OrigemCreditoOrcamentarioPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ReceitaNaoPrevistaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TipoAdministracaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TipoAlteracaoOrcamentariaReceitaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TipoBloqueioPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TipoComprovantePageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TipoDividaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TipoResponsavelPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TipoPrecatorioPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TransacaoFinanceiraPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "UnidadeMedidaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ComprovantePageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ConfiguracaoRecursoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "RecursoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "DiariaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ReceitaExtraPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "RetencaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ConfiguracaoNaturezaDespesaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ConfiguracaoNaturezaReceitaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "NaturezaDespesaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "NaturezaReceitaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ConfiguracaoFuncionalPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "FuncaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "SubfuncaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ConfiguracaoOrganogramaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "EntidadeCtbPageMapping", revokedOperations: ["editar"]],
    [id: "OrganogramaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ComponenteContaCorrentePageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ConfiguracaoContaCorrentePageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ConfiguracaoDesdobramentoContaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ConfiguracaoEquivalenciaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "EquivalenciaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "EventoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ItemEquivalenciaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "RegraDocumentoEscrituracaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ConfiguracaoDesdobramentoContaDescricaoScriptPageMapping", revokedOperations: ["criar"]],
    [id: "ConfiguracaoDesdobramentoContaDetalhamentoScriptPageMapping", revokedOperations: ["criar"]],
    [id: "ParametrosPlanejamentoPageMapping", revokedOperations: ["editar"]],
    [id: "TransparenciaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "BalanceteDinamicoPageMapping", revokedOperations: ["emitir"]],
    [id: "LancamentoAberturaExercicioPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "LancamentoEncerramentoExercicioPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "SaldoInicialPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "LancamentoAberturaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "LancamentoEncerramentoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "SaldoInicialItemPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "DocumentoPageMapping", revokedOperations: ["escriturar"]],
    [id: "DividaConsolidadaPageMapping", revokedOperations: []],
    [id: "AcrescimoDividaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AcrescimoPrecatorioPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "CancelamentoDividaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "CancelamentoPrecatorioPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "DividaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "IncorporacaoEncargosDividaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "IncorporacaoJurosDividaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "PrecatorioPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AdiantamentoPageMapping", revokedOperations: ["editar"]],
    [id: "AnulacaoPrestacaoContasPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "PrestacaoContasPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "DevolucaoAdiantamentoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "CreditoOrcamentarioPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AnulacaoDespesaExtraPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AnulacaoEmLiquidacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AnulacaoEmpenhoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AnulacaoLiquidacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AnulacaoPagamentoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AnulacaoSubempenhoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "EmLiquidacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "EmpenhoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "LiquidacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "PagamentoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "RetencaoEmpenhoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "SubempenhoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "BloqueioPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "DesbloqueioPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "DespesaExtraPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AlteracaoOrcamentariaReceitaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AnulacaoArrecadacaoOrcamentariaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "AnulacaoLancamentoReceitaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ArrecadacaoOrcamentariaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "DevolucaoReceitaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "LancamentoReceitaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "CronogramaDesembolsoMensalDespesaLoaPageMapping", revokedOperations: ["editar"]],
    [id: "ProgramacaoFinanceiraReceitaLoaPageMapping", revokedOperations: ["editar"]],
    [id: "GerenciadorServicoIntegracaoPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesConsulta, Http.JSON);
respostaPOST.imprimir();

permissoesEmpenho = [  
  name: 'Empenho',
  permissions: [
    [id: "CredorPageMapping", revokedOperations: []],
    [id: "BairroPageMapping", revokedOperations: []],
    [id: "CondominioPageMapping", revokedOperations: []],
    [id: "DistritoPageMapping", revokedOperations: []],
    [id: "EstadoPageMapping", revokedOperations: []],
    [id: "LogradouroPageMapping", revokedOperations: []],
    [id: "LoteamentoPageMapping", revokedOperations: []],
    [id: "MunicipioPageMapping", revokedOperations: []],
    [id: "ComprovantePageMapping", revokedOperations: []],
    [id: "DividaConsolidadaPageMapping", revokedOperations: []],
    [id: "AcrescimoDividaPageMapping", revokedOperations: []],
    [id: "AcrescimoPrecatorioPageMapping", revokedOperations: []],
    [id: "CancelamentoDividaPageMapping", revokedOperations: []],
    [id: "CancelamentoPrecatorioPageMapping", revokedOperations: []],
    [id: "DividaPageMapping", revokedOperations: []],
    [id: "IncorporacaoEncargosDividaPageMapping", revokedOperations: []],
    [id: "IncorporacaoJurosDividaPageMapping", revokedOperations: []],
    [id: "PrecatorioPageMapping", revokedOperations: []],
    [id: "AnulacaoEmpenhoPageMapping", revokedOperations: []],
    [id: "EmpenhoPageMapping", revokedOperations: []],
    [id: "BloqueioPageMapping", revokedOperations: []],
    [id: "DesbloqueioPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesEmpenho, Http.JSON);
respostaPOST.imprimir();

permissoesLiquidacao = [  
  name: 'Liquidação',
  permissions: [
    [id: "ContaBancariaEntidadePageMapping", revokedOperations: []],
    [id: "TipoComprovantePageMapping", revokedOperations: []],
    [id: "TransacaoFinanceiraPageMapping", revokedOperations: []],
    [id: "ComprovantePageMapping", revokedOperations: []],
    [id: "DiariaPageMapping", revokedOperations: []],
    [id: "ReceitaExtraPageMapping", revokedOperations: []],
    [id: "RetencaoPageMapping", revokedOperations: []],
    [id: "AnulacaoDespesaExtraPageMapping", revokedOperations: []],
    [id: "AnulacaoLiquidacaoPageMapping", revokedOperations: []],
    [id: "LiquidacaoPageMapping", revokedOperations: []],
    [id: "RetencaoEmpenhoPageMapping", revokedOperations: []],
    [id: "DespesaExtraPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesLiquidacao, Http.JSON);
respostaPOST.imprimir();

permissoesOrcamento = [  
  name: 'Orçamento',
  permissions: [
    [id: "AtoPageMapping", revokedOperations: []],
    [id: "FonteDivulgacaoAtosPageMapping", revokedOperations: []],
    [id: "NaturezaTextoJuridicoAtosPageMapping", revokedOperations: []],
    [id: "TipoAtoPageMapping", revokedOperations: []],
    [id: "DespesaNaoPrevistaPageMapping", revokedOperations: []],
    [id: "ReceitaNaoPrevistaPageMapping", revokedOperations: []],
    [id: "ConfiguracaoNaturezaDespesaPageMapping", revokedOperations: []],
    [id: "ConfiguracaoNaturezaReceitaPageMapping", revokedOperations: []],
    [id: "NaturezaDespesaPageMapping", revokedOperations: []],
    [id: "NaturezaReceitaPageMapping", revokedOperations: []],
    [id: "CreditoOrcamentarioPageMapping", revokedOperations: []],
    [id: "AlteracaoOrcamentariaReceitaPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesOrcamento, Http.JSON);
respostaPOST.imprimir();

permissoesSIGFIS = [  
  name: 'SIGFIS',
  permissions: [
    [id: "ConfiguracaoNaturezaDespesaPageMapping", revokedOperations: []],
    [id: "ConfiguracaoNaturezaReceitaPageMapping", revokedOperations: []],
    [id: "NaturezaDespesaPageMapping", revokedOperations: []],
    [id: "NaturezaReceitaPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesSIGFIS, Http.JSON);
respostaPOST.imprimir();

permissoesTesouraria = [  
  name: 'Tesouraria',
  permissions: [
    [id: "AgenciasBancariasPageMapping", revokedOperations: []],
    [id: "ContaBancariaEntidadePageMapping", revokedOperations: []],
    [id: "CredorPageMapping", revokedOperations: []],
    [id: "TransacaoFinanceiraPageMapping", revokedOperations: []],
    [id: "ReceitaExtraPageMapping", revokedOperations: []],
    [id: "RetencaoPageMapping", revokedOperations: []],
    [id: "DevolucaoAdiantamentoPageMapping", revokedOperations: []],
    [id: "AnulacaoDespesaExtraPageMapping", revokedOperations: []],
    [id: "AnulacaoPagamentoPageMapping", revokedOperations: []],
    [id: "PagamentoPageMapping", revokedOperations: []],
    [id: "DespesaExtraPageMapping", revokedOperations: []],
    [id: "ArrecadacaoOrcamentariaPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesTesouraria, Http.JSON);
respostaPOST.imprimir();
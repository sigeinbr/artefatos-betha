permissoesConsulta = [:];
permissoesAdiantamento = [:];
permissoesEmpenho = [:];
permissoesLiquidacao = [:];
permissoesOrcamento = [:];
permissoesSIGFIS = [:];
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
    [id: "PeriodoFinanceiroPageMapping", revokedOperations:["criar"]],
    [id: "BalanceteDinamicoPageMapping", revokedOperations:["emitir","escriturar"]],
    [id: "LancamentoAberturaExercicioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "LancamentoEncerramentoExercicioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SaldoInicialPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AcrescimoDividaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AcrescimoPrecatorioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AdiantamentoDiariaPageMapping", revokedOperations:["editar"]],
    [id: "AditivoContratoRateioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AdministracaoRecursoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AgenciasBancariasPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AjusteExtraPageMapping", revokedOperations:["criar","editar","emitir_nota","excluir"]],
    [id: "CreditoOrcamentarioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AlteracaoOrcamentariaReceitaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AnulacaoArrecadacaoExtraPageMapping", revokedOperations:["criar","editar","emitir_nota_anulacao","excluir"]],
    [id: "AnulacaoArrecadacaoOrcamentariaPageMapping", revokedOperations:["criar","editar","emitir_nota_anulacao","excluir"]],
    [id: "AnulacaoDespesaExtraPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AnulacaoEmLiquidacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AnulacaoEmpenhoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AnulacaoLiquidacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AnulacaoPagamentoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AnulacaoPrestacaoContasPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AnulacaoLancamentoReceitaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AnulacaoSubempenhoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AnulacaoContratoRateioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ArrecadacaoExtraPageMapping", revokedOperations:["criar","editar","emitir_nota","emitir_relatorio","excluir"]],
    [id: "ArrecadacaoOrcamentariaPageMapping", revokedOperations:["criar","editar","emitir_nota","emitir_relatorio","excluir"]],
    [id: "AssinantePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AssinaturaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AtoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AtuarioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AcaoPpaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "BairroPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "BloqueioPageMapping", revokedOperations:["criar","editar","emitir_nota","excluir"]],
    [id: "CancelamentoDividaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "CancelamentoPrecatorioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "CartaoCorporativoCredorPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ClassificacaoContabilPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ClassificacaoContaBancariaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ComplementoEmpenhoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ComponenteContaCorrentePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ComprovantePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "CondominioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoNaturezaDespesaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoNaturezaReceitaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoContaCorrentePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ParametroContratoRateioPageMapping", revokedOperations:["editar"]],
    [id: "ConfiguracaoDesdobramentoContaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoEquivalenciaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoFuncionalPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoOrganogramaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoRecursoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoServicoTributacaoPageMapping", revokedOperations:["editar"]],
    [id: "ConfiguracaoServicoComprasPageMapping", revokedOperations:["editar"]],
    [id: "ConfiguracaoServicoFolhaPageMapping", revokedOperations:["editar"]],
    [id: "ConfiguracaoAdiantamentoDiariaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoAcaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoCartaoCorporativoPageMapping", revokedOperations:["editar"]],
    [id: "ConfiguracaoFasePageMapping", revokedOperations:["escriturar"]],
    [id: "ConfiguracaoPeriodoEscrituracaoPageMapping", revokedOperations:["escriturar"]],
    [id: "ParametrosPlanejamentoPageMapping", revokedOperations:["editar"]],
    [id: "ContaBancariaEntidadePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ContratoRateioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "CredorPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DespesaContratoExercicioPageMapping", revokedOperations:["criar","excluir"]],
    [id: "DeducaoTributacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DeducaoReceitaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DeducaoReinfPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DesbloqueioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DescarteOrigemExtraPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DesmembramentoReceitaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DespesaConsorcioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DespesaExtraPageMapping", revokedOperations:["criar","editar","emitir_nota","emitir_relatorio","excluir"]],
    [id: "DespesaNaoPrevistaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DevolucaoReceitaPageMapping", revokedOperations:["criar","editar","emitir_nota","excluir"]],
    [id: "DistritoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DiariaPageMapping", revokedOperations:["criar","editar","emitir_nota","excluir"]],
    [id: "DividaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "EmLiquidacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "EmendaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "EmpenhoPageMapping", revokedOperations:["criar","editar","emitir_nota","emitir_relatorio","excluir"]],
    [id: "EncargoFolhaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "EntidadeCtbPageMapping", revokedOperations:["editar"]],
    [id: "EquivalenciaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "EstadoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "EventoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "EventoFolhaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "FasePageMapping", revokedOperations:["escriturar"]],
    [id: "FonteDivulgacaoAtosPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "FuncaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "GrupoConfiguracaoAssinaturaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "GrupoParlamentarPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ImpostoRendaPessoaFisicaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ImpostoRendaPessoaJuridicaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "IncorporacaoEncargosDividaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "IncorporacaoJurosDividaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ItemEquivalenciaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "LancamentoAberturaPageMapping", revokedOperations:["escriturar","excluir"]],
    [id: "LancamentoEncerramentoPageMapping", revokedOperations:["escriturar","excluir"]],
    [id: "LiquidacaoPageMapping", revokedOperations:["criar","editar","emitir_nota","excluir"]],
    [id: "LocalizadorPpaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "LogradouroPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "LoteamentoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ValidacaoLotePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "MarcadorPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "MatriculaSiopePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "MunicipioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "MascaraContaContabilContaCorrentePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "NaturezaDespesaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "NaturezaDiariaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "NaturezaReceitaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "NaturezaTextoJuridicoAtosPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "OrdenadorDespesaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "OrganizadorEventoFolhaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "OrganogramaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "OrganogramaFolhaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "OrigemCreditoOrcamentarioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "PagamentoPageMapping", revokedOperations:["criar","editar","emitir_nota","excluir"]],
    [id: "ParecerPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ParametroEscrituracaoFiscalReinfPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TransparenciaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TransparenciaCloudPageMapping", revokedOperations:["criar"]],
    [id: "PermissionamentoAvancadoGrupoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "PermissionamentoAvancadoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "PrecatorioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DespesaConsorcioPrestacaoContasPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "PrestacaoContasPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ProgramaPpaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "CronogramaDesembolsoMensalDespesaLoaPageMapping", revokedOperations:["editar"]],
    [id: "ProgramacaoFinanceiraReceitaLoaPageMapping", revokedOperations:["editar"]],
    [id: "ProjecaoAtuarialPlanoFinanceiroContabilPageMapping", revokedOperations:["editar"]],
    [id: "ProjecaoAtuarialContabilPageMapping", revokedOperations:["editar"]],
    [id: "PropostaOrcamentariaPageMapping", revokedOperations:["criar","editar"]],
    [id: "ReceitaTributacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ReceitaExtraPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "LancamentoReceitaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ReceitaNaoPrevistaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RecursoOrigemDespesaExtraExercicioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RecursoEmpenhoExercicioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RecursoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ReembolsoReinfPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RegraDocumentoEscrituracaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoDespesaEventoFolhaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoEncargoFolhaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoFuncaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoNaturezaDespesaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoNaturezaReceitaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoOrganogramaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoRecursoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoRetencaoEncargoFolhaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoRetencaoEventoFolhaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelacionamentoSubfuncaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelatorioTransparenciaCloudPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RelatorioTransparenciaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ResponsavelPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RetencaoEmpenhoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RetencaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SaldoInicialItemPageMapping", revokedOperations:["escriturar","excluir"]],
    [id: "SaldoInicialExtraPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SolicitacaoDespesaPageMapping", revokedOperations:["criar","editar","emitir_nota","excluir"]],
    [id: "SubempenhoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SubfuncaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DistribuicaoSuperavitFinanceiroPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoAdministracaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoAlteracaoOrcamentariaReceitaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoAplicacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoAtoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoBloqueioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoComprovantePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoContaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoDividaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoResponsavelPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoPrecatorioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TransacaoFinanceiraPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "UnidadeMedidaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "VinculoFolhaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AreaAtuacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "CargaTransparenciaCloudPageMapping", revokedOperations:["criar"]],
    [id: "ConfiguracaoEscrituracaoPageMapping", revokedOperations:["bloquear","desbloquear"]],
    [id: "BalanceteDinamicoConfiguracaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoBloqueioCadastroPageMapping", revokedOperations:["criar","excluir"]],
    [id: "DocumentoPageMapping", revokedOperations:["escriturar"]],
    [id: "DevolucaoAdiantamentoDiariaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoDesdobramentoContaDescricaoScriptPageMapping", revokedOperations:["criar"]],
    [id: "ConfiguracaoDesdobramentoContaDetalhamentoScriptPageMapping", revokedOperations:["criar"]],
    [id: "GerenciadorServicoIntegracaoScriptPageMapping", revokedOperations:["criar","editar"]],
    [id: "IntegracaoServicoFolhaPagamentoPageMapping", revokedOperations: []], //WIDGET
    [id: "DespesaOrcamentariaPageMapping", revokedOperations: []], //WIDGET
    [id: "IntegracaoServicoComprasEmpenhoPageMapping", revokedOperations: []] //WIDGET
  ]
]

imprimir "Consulta"
respostaPOST = requisicaoItem.POST(permissoesConsulta, Http.JSON);
respostaPOST.imprimir();

permissoesAdiantamento = [  
  name: 'Adiantamento',
  permissions: [
    [id: "AdiantamentoPageMapping", revokedOperations: []],
    //[id: "AdiantamentoDiariaPageMapping", revokedOperations: []],
    //[id: "DevolucaoAdiantamentoDiariaPageMapping", revokedOperations: []],
    //[id: "ConfiguracaoAdiantamentoDiariaPageMapping", revokedOperations: []],
    [id: "AnulacaoPrestacaoContasPageMapping", revokedOperations: []],
    [id: "PrestacaoContasPageMapping", revokedOperations: []],
    //[id: "DespesaConsorcioPrestacaoContasPageMapping", revokedOperations: []],
    [id: "DevolucaoAdiantamentoPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesAdiantamento, Http.JSON);
respostaPOST.imprimir();

permissoesEmpenho = [  
  name: 'Empenho',
  permissions: [
    [id: "CredorPageMapping", revokedOperations: []],
    // [id: "CartaoCorporativoCredorPageMapping", revokedOperations: []],
    // [id: "ContaBancariaCredorPageMapping", revokedOperations: []],
    [id: "BairroPageMapping", revokedOperations: []],
    [id: "CondominioPageMapping", revokedOperations: []],
    [id: "DistritoPageMapping", revokedOperations: []],
    [id: "EstadoPageMapping", revokedOperations: []],
    //[id: "TipoLogradouroPageMapping", revokedOperations: []],
    [id: "LogradouroPageMapping", revokedOperations: []],
    [id: "LoteamentoPageMapping", revokedOperations: []],
    [id: "MunicipioPageMapping", revokedOperations: []],
    //[id: "TipoComprovantePageMapping", revokedOperations: []],
    [id: "ComprovantePageMapping", revokedOperations: []],
    //[id: "TipoDividaPageMapping", revokedOperations: []],
    [id: "DividaConsolidadaPageMapping", revokedOperations: []],
    [id: "AcrescimoDividaPageMapping", revokedOperations: []],
    [id: "AcrescimoPrecatorioPageMapping", revokedOperations: []],
    [id: "CancelamentoDividaPageMapping", revokedOperations: []],
    [id: "CancelamentoPrecatorioPageMapping", revokedOperations: []],
    [id: "DividaPageMapping", revokedOperations: []],
    [id: "IncorporacaoEncargosDividaPageMapping", revokedOperations: []],
    [id: "IncorporacaoJurosDividaPageMapping", revokedOperations: []],
    //[id: "TipoPrecatorioPageMapping", revokedOperations: []],
    [id: "PrecatorioPageMapping", revokedOperations: []],
    [id: "AnulacaoEmpenhoPageMapping", revokedOperations: []],
    //[id: "AnulacaoEmpenhoItemPageMapping", revokedOperations: []],
    [id: "EmpenhoPageMapping", revokedOperations: []],
    //[id: "EmpenhoItemPageMapping", revokedOperations: []],
    //[id: "ComplementoEmpenhoPageMapping", revokedOperations: []],
    //[id: "RecursoEmpenhoExercicioPageMapping", revokedOperations: []],
    //[id: "TipoBloqueioPageMapping", revokedOperations: []],
    //[id: "ConfiguracaoBloqueioCadastroPageMapping", revokedOperations: []],
    [id: "BloqueioPageMapping", revokedOperations: []],
    [id: "DesbloqueioPageMapping", revokedOperations: []],
    [id: "IntegracaoServicoFolhaPagamentoPageMapping", revokedOperations: []], //WIDGET
    [id: "DespesaOrcamentariaPageMapping", revokedOperations: []], //WIDGET
    [id: "IntegracaoServicoComprasEmpenhoPageMapping", revokedOperations: []] //WIDGET
  ]
]

imprimir "Empenho"
respostaPOST = requisicaoItem.POST(permissoesEmpenho, Http.JSON);
respostaPOST.imprimir();

permissoesLiquidacao = [  
  name: 'Liquidação',
  permissions: [
    //[id: "ClassificacaoContaBancariaPageMapping", revokedOperations: []],
    [id: "ContaBancariaEntidadePageMapping", revokedOperations: []],
    //[id: "ContaBancariaCredorPageMapping", revokedOperations: []],
    [id: "TipoComprovantePageMapping", revokedOperations: []],
    [id: "TransacaoFinanceiraPageMapping", revokedOperations: []],
    [id: "ComprovantePageMapping", revokedOperations: []],
    //[id: "AdiantamentoDiariaPageMapping", revokedOperations: []],
    //[id: "ConfiguracaoAdiantamentoDiariaPageMapping", revokedOperations: []],
    //[id: "NaturezaDiariaPageMapping", revokedOperations: []],
    //[id: "DevolucaoAdiantamentoDiariaPageMapping", revokedOperations: []],
    [id: "DiariaPageMapping", revokedOperations: []],
    [id: "ReceitaExtraPageMapping", revokedOperations: []],
    [id: "RetencaoPageMapping", revokedOperations: []],
    //[id: "RelacionamentoRetencaoEncargoFolhaPageMapping", revokedOperations: []],
    //[id: "RelacionamentoRetencaoEventoFolhaPageMapping", revokedOperations: []],
    [id: "AnulacaoDespesaExtraPageMapping", revokedOperations: []],
    [id: "AnulacaoLiquidacaoPageMapping", revokedOperations: []],
    [id: "LiquidacaoPageMapping", revokedOperations: []],
    //[id: "AnulacaoEmLiquidacaoPageMapping", revokedOperations: []],
    //[id: "EmLiquidacaoPageMapping", revokedOperations: []],
    //[id: "AnulacaoLiquidacaoItemPageMapping", revokedOperations: []],
    //[id: "LiquidacaoItemPageMapping", revokedOperations: []],
    [id: "RetencaoEmpenhoPageMapping", revokedOperations: []],
    [id: "DespesaExtraPageMapping", revokedOperations: []],
    //[id: "RecursoOrigemDespesaExtraExercicioPageMapping", revokedOperations: []]
  ]
]

imprimir "Liquidação"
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
    //[id: "OrigemCreditoOrcamentarioPageMapping", revokedOperations: []],
    //[id: "TipoAlteracaoOrcamentariaReceitaPageMapping", revokedOperations: []],
    [id: "AlteracaoOrcamentariaReceitaPageMapping", revokedOperations: []],
    //[id: "RelacionamentoNaturezaDespesaPageMapping", revokedOperations: []],
    //[id: "RelacionamentoNaturezaReceitaPageMapping", revokedOperations: []],
  ]
]

imprimir "Orçamento"
respostaPOST = requisicaoItem.POST(permissoesOrcamento, Http.JSON);
respostaPOST.imprimir();

permissoesSIGFIS = [  
  name: 'SIGFIS',
  permissions: [
    [id: "ConfiguracaoNaturezaDespesaPageMapping", revokedOperations: []],
    [id: "ConfiguracaoNaturezaReceitaPageMapping", revokedOperations: []],
    [id: "NaturezaDespesaPageMapping", revokedOperations: []],
    [id: "NaturezaReceitaPageMapping", revokedOperations: []],
    //[id: "RelacionamentoNaturezaDespesaPageMapping", revokedOperations: []],
    //[id: "RelacionamentoNaturezaReceitaPageMapping", revokedOperations: []],
  ]
]

imprimir "SIGFIS"
respostaPOST = requisicaoItem.POST(permissoesSIGFIS, Http.JSON);
respostaPOST.imprimir();

permissoesTesouraria = [  
  name: 'Tesouraria',
  permissions: [
    [id: "AgenciasBancariasPageMapping", revokedOperations: []],
    [id: "AgenciaBancariaPageMapping", revokedOperations: []],
    [id: "ContaBancariaEntidadePageMapping", revokedOperations: []],
    //[id: "ClassificacaoContaBancariaPageMapping", revokedOperations: []],
    //[id: "ContaBancariaCredorPageMapping", revokedOperations: []],
    //[id: "CartaoCorporativoPageMapping", revokedOperations: []],
    //[id: "CartaoCorporativoCredorPageMapping", revokedOperations: []],
    [id: "CredorPageMapping", revokedOperations: []],
    [id: "TransacaoFinanceiraPageMapping", revokedOperations: []],
    [id: "ReceitaExtraPageMapping", revokedOperations: []],
    //[id: "RelacionamentoRetencaoEncargoFolhaPageMapping", revokedOperations: []],
    //[id: "RelacionamentoRetencaoEventoFolhaPageMapping", revokedOperations: []],
    //[id: "RetencaoEmpenhoPageMapping", revokedOperations: []],
    [id: "RetencaoPageMapping", revokedOperations: []],
    [id: "DevolucaoAdiantamentoPageMapping", revokedOperations: []],
    //[id: "DevolucaoAdiantamentoDiariaPageMapping", revokedOperations: []],
    //[id: "AdiantamentoDiariaPageMapping", revokedOperations: []],
    [id: "AnulacaoDespesaExtraPageMapping", revokedOperations: []],
    [id: "AnulacaoPagamentoPageMapping", revokedOperations: []],
    [id: "PagamentoPageMapping", revokedOperations: []],
    [id: "DespesaExtraPageMapping", revokedOperations: []],
    [id: "ArrecadacaoOrcamentariaPageMapping", revokedOperations: []],
    //[id: "RecursoOrigemDespesaExtraExercicioPageMapping", revokedOperations: []],
    //[id: "IntegracaoServicoFolhaPagamentoPageMapping", revokedOperations: []],
  ]
]

imprimir "Tesouraria"
respostaPOST = requisicaoItem.POST(permissoesTesouraria, Http.JSON);
respostaPOST.imprimir();
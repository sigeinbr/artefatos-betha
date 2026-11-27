permissoesConsulta = [:];
permissoesContratos = [:];
permissoesRecebimento = [:];
permissoesSolicitacaoFornecimento = [:];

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
    [id: "PermissoesOrganogramasPageMapping", revokedOperations:["alterar","excluir","criar"]],
    [id: "TipoDocumentoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "FornecedorDocumentoPageMapping", revokedOperations:["excluir","criar"]],
    [id: "FornecedorAvaliacaoPageMapping", revokedOperations:["excluir","criar","editar"]],
    [id: "FornecedorDocumentoItemPageMapping", revokedOperations:["excluir","criar"]],
    [id: "FornecedorCrcPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "IntegracaoContabilDadosPageMapping", revokedOperations:["enviar"]],
    [id: "IntegracaoAlmoxarifadoDadosPageMapping", revokedOperations:["enviar"]],
    [id: "CancelamentoContratacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ContratacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SancaoAdministrativaPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "ContratacaoEntidadeParticipantePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ContratacaoDespesaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SolicitacaoFornecimentoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "SolFornecRecebimentoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "SolFornecRecebimentoItemPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "SolFornecRecebimentoAnulacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "SolFornecRecebimentoAnulacaoItemPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "SolFornecAnulacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "SolFornecAnulacaoItemPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SolicitacaoFornecimentoItemPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "SolicitacaoFornecimentoTramitacoesPageMapping", revokedOperations:["aguardandoAutorizacao","autorizar"]],
    [id: "ContratacaoTextoPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "ContratacaoPublicacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "InteracaoContabilidadePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ContratacaoDocumentoPageMapping", revokedOperations:["excluir"]],
    [id: "AditivoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "AditivoDocumentoPageMapping", revokedOperations:["excluir","criar"]],
    [id: "RescisaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "SuspensaoContratacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RetornoSuspensaoContratacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ApostilamentoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ApostilamentoItemPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ResponsavelContratacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoAditivoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ObjetoLicitacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "GrupoAssinaturaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoInstrumentoContratacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ConfiguracaoScriptPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoCrcEntidadePageMapping", revokedOperations:["editar"]],
    [id: "TipoApostilamentoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ComprovantePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "MotivoRescisaoContratacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoSancaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "IntegracaoPatrimonioDadosPageMapping", revokedOperations:["enviar"]],
    [id: "ConfiguracaoGeralPageMapping", revokedOperations:["editar","criar","excluir"]],
    [id: "TipoRescisaoContratacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoResponsavelContratoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoPublicacaoContratoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoGarantiaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ConfiguracaoNumeracaoPageMapping", revokedOperations:["criar"]],
    [id: "OrganogramaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "EntidadePageMapping", revokedOperations:["editar"]],
    [id: "VeiculoPublicacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "DespesaPageMapping", revokedOperations:["editar","criar","excluir"]],
    [id: "MaterialPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "UnidadeMedidaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "GrupoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "FornecedorPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ResponsavelPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "EstadoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "MunicipioPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "BairroPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "LogradouroPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "DistritoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "LoteamentoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "CondominioPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "LocalEntregaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "CargoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "FonteDivulgacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "PrazoEntregaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "FormaPagamentoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoAdministracaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ModeloDocumentoContratacaoResoucePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TipoObjetoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoComprovantePageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "AgenciaBancariaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "BancoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ConfiguracaoCasasDecimaisPageMapping", revokedOperations:["editar"]],
    [id: "ConfiguracaoEntidadePageMapping", revokedOperations:["editar"]],
    [id: "ConfiguracaoFundamentosLegaisPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ContratacaoCronogramaPagamentoPageMapping", revokedOperations:["criar"]]
    
    //permissões de contratos sem operação
    
    /*[id: "1", revokedOperations:[]],
    [id: "AlteracaoContratualPageMapping", revokedOperations:[]],
    [id: "TextoDocumentoPageMapping", revokedOperations:[]],
    [id: "DashboardPageMapping", revokedOperations:[]],
    [id: "EspecificacaoMaterialPageMapping", revokedOperations:[]],
    [id: "AtoPageMapping", revokedOperations:[]]*/
  ]
]

respostaPOST = requisicaoItem.POST(permissoesConsulta, Http.JSON);
respostaPOST.imprimir();

permissoesContratos = [  
  name: 'Contratos',
  permissions: [
    [id: "AgenciaBancariaPageMapping", revokedOperations: []],
    [id: "FornecedorPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    /*[id: "FornecedorDocumentoPageMapping", revokedOperations: []],
    [id: "FornecedorDocumentoItemPageMapping", revokedOperations: []],
    [id: "FornecedorAvaliacaoPageMapping", revokedOperations: []],
    [id: "FornecedorCrcPageMapping", revokedOperations: []],*/
    [id: "ResponsavelPageMapping", revokedOperations: []],
    [id: "VeiculoPublicacaoPageMapping", revokedOperations: []],
    [id: "GrupoAssinaturaPageMapping", revokedOperations: []],
    [id: "CondominioPageMapping", revokedOperations: []],
    [id: "EstadoPageMapping", revokedOperations: []],
    [id: "MunicipioPageMapping", revokedOperations: []],
    [id: "BairroPageMapping", revokedOperations: []],
    [id: "LogradouroPageMapping", revokedOperations: []],
    [id: "DistritoPageMapping", revokedOperations: []],
    [id: "LoteamentoPageMapping", revokedOperations: []],
    [id: "FonteDivulgacaoPageMapping", revokedOperations: []],
    [id: "TipoInstrumentoContratacaoPageMapping", revokedOperations: []],
    [id: "TipoGarantiaPageMapping", revokedOperations: []],
    [id: "TipoSancaoPageMapping", revokedOperations: []],
    [id: "TipoRescisaoContratacaoPageMapping", revokedOperations: []],
    [id: "TipoAditivoPageMapping", revokedOperations: []],
    //[id: "AditivoDocumentoPageMapping", revokedOperations: []],
    [id: "MotivoRescisaoContratacaoPageMapping", revokedOperations: []],
    [id: "TipoApostilamentoPageMapping", revokedOperations: []],
    [id: "TipoPublicacaoContratoPageMapping", revokedOperations: []],
    [id: "TipoResponsavelContratoPageMapping", revokedOperations: []],
    [id: "FormaPagamentoPageMapping", revokedOperations: []],
    //[id: "ContratacaoCronogramaPagamentoPageMapping", revokedOperations: []],
    [id: "TipoAdministracaoPageMapping", revokedOperations: []],
    [id: "TipoObjetoPageMapping", revokedOperations: []],
    //[id: "ObjetoLicitacaoPageMapping", revokedOperations: []],
    [id: "TipoDocumentoPageMapping", revokedOperations: []],
    //[id: "ModeloDocumentoContratacaoResoucePageMapping", revokedOperations: []],
    //[id: "ContratacaoDocumentoPageMapping", revokedOperations: []],
    //[id: "TextoDocumentoPageMapping", revokedOperations: []],
    [id: "LocalEntregaPageMapping", revokedOperations: []],
    [id: "PrazoEntregaPageMapping", revokedOperations: []],
    [id: "DespesaPageMapping", revokedOperations: []],
    [id: "TipoComprovantePageMapping", revokedOperations: []],
    [id: "ComprovantePageMapping", revokedOperations: []],
    [id: "OrganogramaPageMapping", revokedOperations: []],
    //[id: "PermissoesOrganogramasPageMapping", revokedOperations: []],
    [id: "UnidadeMedidaPageMapping", revokedOperations: []],
    [id: "MaterialPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "GrupoPageMapping", revokedOperations: []],
    //[id: "EspecificacaoMaterialPageMapping", revokedOperations: []] NAO FOI ENCONTRADO EM TELA
    [id: "ConfiguracaoScriptPageMapping", revokedOperations: []],
    /*[id: "ConfiguracaoCrcEntidadePageMapping", revokedOperations: []],
    [id: "ConfiguracaoGeralPageMapping", revokedOperations: []],*/
    //[id: "ConfiguracaoNumeracaoPageMapping", revokedOperations: []],
    //[id: "EntidadePageMapping", revokedOperations: []],
    //[id: "ConfiguracaoCasasDecimaisPageMapping", revokedOperations: []],
    [id: "ContratacaoPublicacaoPageMapping", revokedOperations: []],
    [id: "ContratacaoPageMapping", revokedOperations: []],
    [id: "AditivoPageMapping", revokedOperations: []],
    [id: "RescisaoPageMapping", revokedOperations: []],
    [id: "RetornoSuspensaoContratacaoPageMapping", revokedOperations: []],
    [id: "SuspensaoContratacaoPageMapping", revokedOperations: []],
    [id: "ApostilamentoPageMapping", revokedOperations: []],
    //[id: "ApostilamentoItemPageMapping", revokedOperations: []],
    [id: "ResponsavelContratacaoPageMapping", revokedOperations: []],
    [id: "ContratacaoTextoPageMapping", revokedOperations: []],
    [id: "SolicitacaoFornecimentoItemPageMapping", revokedOperations: []],
    [id: "SolicitacaoFornecimentoPageMapping", revokedOperations: []],
    //[id: "SolicitacaoFornecimentoTramitacoesPageMapping", revokedOperations: []],
    [id: "SolFornecRecebimentoPageMapping", revokedOperations: []],
    [id: "SolFornecRecebimentoItemPageMapping", revokedOperations: []],
    //[id: "SolFornecAnulacaoPageMapping", revokedOperations: []],
    //[id: "SolFornecAnulacaoItemPageMapping", revokedOperations: []],
    //[id: "SolFornecRecebimentoAnulacaoPageMapping", revokedOperations: []],
    //[id: "SolFornecRecebimentoAnulacaoItemPageMapping", revokedOperations: []],
    [id: "InteracaoContabilidadePageMapping", revokedOperations: []],
    [id: "SancaoAdministrativaPageMapping", revokedOperations: []],
    [id: "ContratacaoEntidadeParticipantePageMapping", revokedOperations: []],
    [id: "ContratacaoDespesaPageMapping", revokedOperations: []],
    [id: "CancelamentoContratacaoPageMapping", revokedOperations: []],
    [id: "AlteracaoContratualPageMapping", revokedOperations: []],
    [id: "IntegracaoContabilDadosPageMapping", revokedOperations: []],
    [id: "IntegracaoAlmoxarifadoDadosPageMapping", revokedOperations: []],
    [id: "IntegracaoPatrimonioDadosPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesContratos, Http.JSON);
respostaPOST.imprimir();

permissoesRecebimento = [  
  name: 'Recebimento',
  permissions: [
    [id: "DespesaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    //[id: "ContratacaoDespesaPageMapping", revokedOperations: []],
    [id: "ConfiguracaoScriptPageMapping", revokedOperations: []],
    [id: "ConfiguracaoGeralPageMapping", revokedOperations: []],
    //[id: "ConfiguracaoCrcEntidadePageMapping", revokedOperations: []],
    //[id: "ConfiguracaoNumeracaoPageMapping", revokedOperations: []],
    //[id: "EntidadePageMapping", revokedOperations: []],
    //[id: "ConfiguracaoCasasDecimaisPageMapping", revokedOperations: []],
    /*[id: "CancelamentoContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ContratacaoEntidadeParticipantePageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ContratacaoDespesaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ContratacaoTextoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ContratacaoPublicacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ContratacaoDocumentoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "SuspensaoContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "RetornoSuspensaoContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ResponsavelContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TipoInstrumentoContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "MotivoRescisaoContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TipoRescisaoContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ModeloDocumentoContratacaoResoucePageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ContratacaoCronogramaPagamentoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],*/
    [id: "SolicitacaoFornecimentoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "SolFornecRecebimentoPageMapping", revokedOperations: []],
    [id: "SolFornecRecebimentoItemPageMapping", revokedOperations: []],
    [id: "SolicitacaoFornecimentoItemPageMapping", revokedOperations: []],
    //[id: "SolicitacaoFornecimentoTramitacoesPageMapping", revokedOperations: []],
    //[id: "SolFornecAnulacaoPageMapping", revokedOperations: []],
    //[id: "SolFornecAnulacaoItemPageMapping", revokedOperations: []],
    //[id: "SolFornecRecebimentoAnulacaoPageMapping", revokedOperations: []],
    //[id: "SolFornecRecebimentoAnulacaoItemPageMapping", revokedOperations: []],
    [id: "IntegracaoAlmoxarifadoDadosPageMapping", revokedOperations: []],
    //[id: "IntegracaoContabilDadosPageMapping", revokedOperations: []],
    //[id: "IntegracaoPatrimonioDadosPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesRecebimento, Http.JSON);
respostaPOST.imprimir();

permissoesSolicitacaoFornecimento = [  
  name: 'Solicitação de Fornecimento',
  permissions: [
    [id: "LocalEntregaPageMapping", revokedOperations: []],
    [id: "PrazoEntregaPageMapping", revokedOperations: []],
    [id: "TipoComprovantePageMapping", revokedOperations: []],
    [id: "ComprovantePageMapping", revokedOperations: []],
    [id: "MaterialPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    //[id: "EspecificacaoMaterialPageMapping", revokedOperations: []] NAO FOI ENCONTRADO EM TELA
    [id: "ContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    /*[id: "CancelamentoContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ContratacaoEntidadeParticipantePageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ContratacaoDespesaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ContratacaoTextoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ContratacaoPublicacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ContratacaoDocumentoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "SuspensaoContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "RetornoSuspensaoContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ResponsavelContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TipoInstrumentoContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "MotivoRescisaoContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TipoRescisaoContratacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ModeloDocumentoContratacaoResoucePageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ContratacaoCronogramaPagamentoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],*/
    [id: "SolicitacaoFornecimentoItemPageMapping", revokedOperations: []],
    [id: "SolicitacaoFornecimentoPageMapping", revokedOperations: []],
    [id: "SolFornecRecebimentoPageMapping", revokedOperations: []],
    [id: "SolFornecRecebimentoItemPageMapping", revokedOperations: []],
    //[id: "SolicitacaoFornecimentoTramitacoesPageMapping", revokedOperations: []],
    //[id: "SolFornecAnulacaoPageMapping", revokedOperations: []],
    //[id: "SolFornecAnulacaoItemPageMapping", revokedOperations: []],
    //[id: "SolFornecRecebimentoAnulacaoPageMapping", revokedOperations: []],
    //[id: "SolFornecRecebimentoAnulacaoItemPageMapping", revokedOperations: []],
    [id: "InteracaoContabilidadePageMapping", revokedOperations: []],
    [id: "IntegracaoContabilDadosPageMapping", revokedOperations: []],
    [id: "IntegracaoAlmoxarifadoDadosPageMapping", revokedOperations: []],
    [id: "IntegracaoPatrimonioDadosPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesSolicitacaoFornecimento, Http.JSON);
respostaPOST.imprimir();
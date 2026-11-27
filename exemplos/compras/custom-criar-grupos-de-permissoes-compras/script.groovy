permissoesConsulta = [:];
permissoesAtaRegistrosPrecos = [:];
permissoesCotacoes = [:];
permissoesFornecedores = [:];
permissoesMateriais = [:];
permissoesProcessos = [:];
permissoesSolicitacoes = [:];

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
    [id: "FeriadoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "PrazoEntregaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ResponsavelPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "CargoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ProcessoAdministrativoPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "RegimeExecucaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "FornecedorDocumentoPageMapping", revokedOperations:["excluir","criar"]],
    [id: "FornecedorAvaliacaoPageMapping", revokedOperations:["excluir","criar","editar"]],
    [id: "FornecedorDocumentoItemPageMapping", revokedOperations:["excluir","criar"]],
    [id: "VeiculoPublicacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ConvidadoLicitacaoPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "ParticipantePageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "PublicacaoPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "SessaoJulgamentoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ProcAdmParticipanteDoctoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ImpugnacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "InterposicaoRecursoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "AtoFinalPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ProcessoAdministrativoParecerPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "SessaoJulgamentoAtaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ProcessoAdministrativoTextoPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "ProcAdmDespesaPageMapping", revokedOperations:["excluir","criar"]],
    [id: "ProcessoAdministrativoEntidadeParticipantePageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "ProcessoAdministrativoAdesaoPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "ConsorcioPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "TipoParecerPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoSessaoJulgamentoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "EstadoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ModeloDocumentoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "FornecedorPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "MunicipioPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "BairroPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "DistritoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "LogradouroPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "LoteamentoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "CondominioPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "AtoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "FonteDivulgacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoPublicacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoAtoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "NaturezaTextoJuridicoAtoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "DespesaPageMapping", revokedOperations:["editar","criar","excluir"]],
    [id: "InteracaoContabilPageMapping", revokedOperations:["excluir","criar"]],
    [id: "ConfiguracaoScriptPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "AtaRegistroPrecoPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "AtaRegistroPrecoItemPageMapping", revokedOperations:["excluir","criar","editar"]],
    [id: "AtaRegistroPrecoEntidadeParticipanteItemPageMapping", revokedOperations:["editar"]],
    [id: "AtaRegistroPrecoOcorrenciaPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "AtaRegistroPrecoOcorrenciaItemPageMapping", revokedOperations:["excluir","criar","editar"]],
    [id: "ConfiguracaoFlyTransparenciaPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "ConfiguracaoPncpPageMapping", revokedOperations:["excluir","editar"]],
    [id: "ConfiguracaoTransparenciaPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "TipoTextoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "GrupoAssinaturaPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "AgenciaBancariaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "BancoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ConfiguracaoCasasDecimaisPageMapping", revokedOperations:["editar"]],
    [id: "FornecedorCrcPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ConfiguracaoCrcEntidadePageMapping", revokedOperations:["editar"]],
    [id: "ObjetoLicitacaoPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "ConfiguracaoGeralPageMapping", revokedOperations:["editar","excluir"]],
    [id: "TipoAtaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "OrganogramaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "SolicitacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "EntidadePageMapping", revokedOperations:["editar"]],
    [id: "CotacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "CotacaoSolicitacaoPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "SolicitacaoItemPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "SolicitacaoDespesaPageMapping", revokedOperations:["criar"]],
    [id: "SolicitacaoTramitacoesPageMapping", revokedOperations:["enviarAutorizacao","autorizar","enviarCotacao","enviarAprovacao","aprovar","atenderManualmente","atender"]],
    [id: "LocalEntregaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "MaterialPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "UnidadeMedidaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "GrupoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "FormaPagamentoPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "CotacaoLotePageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ModalidadeLicitacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoObjetoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "FormaJulgamentoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "OrgaoExternoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoDocumentoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ComissaoLicitacaoPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "TipoInterposicaoRecursoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoRevogacaoAnulacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ConfiguracaoPlataformaLicitacaoPageMapping", revokedOperations:["editar"]],
    [id: "ConfiguracaoEntidadePageMapping", revokedOperations:["editar"]],
    [id: "ConfiguracaoFundamentosLegaisPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "AlterarParticipanteProcHomologadoPageMapping", revokedOperations:["editar"]],
    [id: "DocumentoFormalizacaoDemandaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "DocumentoFormalizacaoDemandaItensPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SancaoAdministrativaPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "TipoSancaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "PlanoContratacaoAnualPageMapping", revokedOperations:["criar","editar","excluir"]]
    
    //compra sem operação
    
    /*[id: "FormaContratacaoPageMapping", revokedOperations:[]],
    [id: "RodadaLancePregaoPageMapping", revokedOperations:[]],
    [id: "ProcAdmDocumentoPageMapping", revokedOperations:[]],
    [id: "ProcessoAdministrativoItemPageMapping", revokedOperations:[]],
    [id: "ProcessoAdministrativoPropostaPageMapping", revokedOperations:[]],
    [id: "AmostraPageMapping", revokedOperations:[]],
    [id: "PropostaClassificacaoPageMapping", revokedOperations:[]],
    [id: "ProcessoAdministrativoLotesPageMapping", revokedOperations:[]],
    [id: "TextoDocumentoPageMapping", revokedOperations:[]],
    [id: "InteracaoContabilDadosPageMapping", revokedOperations:[]],
    [id: "InteracaoContabilDespesaPageMapping", revokedOperations:[]],
    [id: "1", revokedOperations:[]],
    [id: "EspecificacaoMaterialPageMapping", revokedOperations:[]],
    [id: "CotacaoItemPageMapping", revokedOperations:[]],
    [id: "CotacaoLoteItemPageMapping", revokedOperations:[]]*/
  ]
]

respostaPOST = requisicaoItem.POST(permissoesConsulta, Http.JSON);
respostaPOST.imprimir();

permissoesAtaRegistrosPrecos = [  
  name: 'Atas de Registros de Preços',
  permissions: [
    [id: "PrazoEntregaPageMapping", revokedOperations: []],
    [id: "LocalEntregaPageMapping", revokedOperations: []],
    [id: "ResponsavelPageMapping", revokedOperations: []],
    [id: "VeiculoPublicacaoPageMapping", revokedOperations: []],
    [id: "ConsorcioPageMapping", revokedOperations: []],
    [id: "FornecedorPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    /*[id: "FornecedorDocumentoPageMapping", revokedOperations: []],
    [id: "FornecedorDocumentoItemPageMapping", revokedOperations: []],
    [id: "FornecedorAvaliacaoPageMapping", revokedOperations: []],
    [id: "FornecedorCrcPageMapping", revokedOperations: []],*/
    [id: "GrupoAssinaturaPageMapping", revokedOperations: []],
    [id: "ComissaoLicitacaoPageMapping", revokedOperations: []],
    [id: "CargoPageMapping", revokedOperations: []],
    [id: "RegimeExecucaoPageMapping", revokedOperations: []],
    [id: "TipoParecerPageMapping", revokedOperations: []],
    [id: "TipoSessaoJulgamentoPageMapping", revokedOperations: []],
    //[id: "SessaoJulgamentoPageMapping", revokedOperations: []],
    //[id: "SessaoJulgamentoAtaPageMapping", revokedOperations: []],
    [id: "EstadoPageMapping", revokedOperations: []],
    [id: "MunicipioPageMapping", revokedOperations: []],
    [id: "BairroPageMapping", revokedOperations: []],
    [id: "DistritoPageMapping", revokedOperations: []],
    [id: "LogradouroPageMapping", revokedOperations: []],
    [id: "LoteamentoPageMapping", revokedOperations: []],
    [id: "CondominioPageMapping", revokedOperations: []],
    [id: "ModeloDocumentoPageMapping", revokedOperations: []],
    [id: "TipoPublicacaoPageMapping", revokedOperations: []],
	//[id: "PublicacaoPageMapping", revokedOperations: []],
    [id: "TipoTextoPageMapping", revokedOperations: []],
    //[id: "TextoDocumentoPageMapping", revokedOperations: []],
    [id: "FormaPagamentoPageMapping", revokedOperations: []],
    [id: "ModalidadeLicitacaoPageMapping", revokedOperations: []],
    //[id: "ConvidadoLicitacaoPageMapping", revokedOperations: []],
    //[id: "ObjetoLicitacaoPageMapping", revokedOperations: []],
    //[id: "ConfiguracaoPlataformaLicitacaoPageMapping", revokedOperations: []],
    [id: "TipoObjetoPageMapping", revokedOperations: []],
    [id: "FormaJulgamentoPageMapping", revokedOperations: []],
    [id: "TipoDocumentoPageMapping", revokedOperations: []],
    [id: "TipoInterposicaoRecursoPageMapping", revokedOperations: []],
    //[id: "InterposicaoRecursoPageMapping", revokedOperations: []],
    [id: "TipoRevogacaoAnulacaoPageMapping", revokedOperations: []],
    [id: "AtoPageMapping", revokedOperations: []],
    //[id: "TipoAtoPageMapping", revokedOperations: []],
    //[id: "AtoFinalPageMapping", revokedOperations: []],
    [id: "FonteDivulgacaoPageMapping", revokedOperations: []],
    [id: "TipoAtoPageMapping", revokedOperations: []],
    [id: "NaturezaTextoJuridicoAtoPageMapping", revokedOperations: []],
    [id: "OrganogramaPageMapping", revokedOperations: []],
    //[id: "PermissoesOrganogramasPageMapping", revokedOperations: []],
    [id: "OrgaoExternoPageMapping", revokedOperations: []],
    [id: "MaterialPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "UnidadeMedidaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "GrupoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    //[id: "EspecificacaoMaterialPageMapping", revokedOperations: []] NAO FOI ENCONTRADO EM TELA
    [id: "AtaRegistroPrecoPageMapping", revokedOperations: []],
    [id: "AtaRegistroPrecoItemPageMapping", revokedOperations: []],
    [id: "AtaRegistroPrecoOcorrenciaPageMapping", revokedOperations: []]
    //[id: "AtaRegistroPrecoOcorrenciaItemPageMapping", revokedOperations: []]
    //[id: "AtaRegistroPrecoEntidadeParticipanteItemPageMapping", revokedOperations: []]
    //[id: "TipoAtaPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesAtaRegistrosPrecos, Http.JSON);
respostaPOST.imprimir();

permissoesCotacoes = [  
  name: 'Cotações',
  permissions: [
    [id: "PrazoEntregaPageMapping", revokedOperations: []],
    [id: "LocalEntregaPageMapping", revokedOperations: []],
    [id: "ResponsavelPageMapping", revokedOperations: []],
    [id: "FornecedorPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "FormaPagamentoPageMapping", revokedOperations: []],
    [id: "SolicitacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "SolicitacaoItemPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "SolicitacaoDespesaPageMapping", revokedOperations: []],
    [id: "CotacaoPageMapping", revokedOperations: []],
    [id: "CotacaoSolicitacaoPageMapping", revokedOperations: []],
    //[id: "CotacaoLotePageMapping", revokedOperations: ["criar"]],
    //[id: "CotacaoLoteItemPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesCotacoes, Http.JSON);
respostaPOST.imprimir();

permissoesFornecedores = [  
  name: 'Fornecedores',
  permissions: [
    [id: "ResponsavelPageMapping", revokedOperations: []],
    [id: "FornecedorDocumentoPageMapping", revokedOperations: []],
    [id: "FornecedorDocumentoItemPageMapping", revokedOperations: []],
    //[id: "FornecedorAvaliacaoPageMapping", revokedOperations: []],
    //[id: "FornecedorCrcPageMapping", revokedOperations: []],
    [id: "FornecedorPageMapping", revokedOperations: []],
    //[id: "VeiculoPublicacaoPageMapping", revokedOperations: []],
    //[id: "ConsorcioPageMapping", revokedOperations: []],
    [id: "EstadoPageMapping", revokedOperations: []],
    [id: "MunicipioPageMapping", revokedOperations: []],
    [id: "BairroPageMapping", revokedOperations: []],
    [id: "DistritoPageMapping", revokedOperations: []],
    [id: "LogradouroPageMapping", revokedOperations: []],
    [id: "LoteamentoPageMapping", revokedOperations: []],
    [id: "CondominioPageMapping", revokedOperations: []],
    [id: "TipoDocumentoPageMapping", revokedOperations: []],
    [id: "ProcAdmDocumentoPageMapping", revokedOperations: []],
    [id: "ProcAdmParticipanteDoctoPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesFornecedores, Http.JSON);
respostaPOST.imprimir();

permissoesMateriais = [  
  name: 'Materiais',
  permissions: [
    [id: "MaterialPageMapping", revokedOperations: []],
    [id: "UnidadeMedidaPageMapping", revokedOperations: []],
    [id: "GrupoPageMapping", revokedOperations: []],
    //[id: "EspecificacaoMaterialPageMapping", revokedOperations: []] NAO FOI ENCONTRADO EM TELA
  ]
]

respostaPOST = requisicaoItem.POST(permissoesMateriais, Http.JSON);
respostaPOST.imprimir();

permissoesProcessos = [  
  name: 'Processos',
  permissions: [
    [id: "PrazoEntregaPageMapping", revokedOperations: []],
    [id: "LocalEntregaPageMapping", revokedOperations: []],
    [id: "ResponsavelPageMapping", revokedOperations: []],
    [id: "VeiculoPublicacaoPageMapping", revokedOperations: []],
    [id: "ConsorcioPageMapping", revokedOperations: []],
    [id: "FornecedorPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    //[id: "FornecedorDocumentoPageMapping", revokedOperations: []],
    //[id: "FornecedorDocumentoItemPageMapping", revokedOperations: []],
    //[id: "FornecedorAvaliacaoPageMapping", revokedOperations: []],
    //[id: "FornecedorCrcPageMapping", revokedOperations: []],
    //[id: "VeiculoPublicacaoPageMapping", revokedOperations: []],
    //[id: "ConsorcioPageMapping", revokedOperations: []],
    [id: "ComissaoLicitacaoPageMapping", revokedOperations: []],
    [id: "CargoPageMapping", revokedOperations: []],
    [id: "RegimeExecucaoPageMapping", revokedOperations: []],
    [id: "TipoParecerPageMapping", revokedOperations: []],
    [id: "TipoSessaoJulgamentoPageMapping", revokedOperations: []],
    [id: "EstadoPageMapping", revokedOperations: []],
    [id: "MunicipioPageMapping", revokedOperations: []],
    [id: "BairroPageMapping", revokedOperations: []],
    [id: "DistritoPageMapping", revokedOperations: []],
    [id: "LogradouroPageMapping", revokedOperations: []],
    [id: "LoteamentoPageMapping", revokedOperations: []],
    [id: "CondominioPageMapping", revokedOperations: []],
    [id: "ModeloDocumentoPageMapping", revokedOperations: []],
    //[id: "TextoDocumentoPageMapping", revokedOperations: []],
    //[id: "ConfiguracaoPlataformaLicitacaoPageMapping", revokedOperations: []],
    [id: "TipoPublicacaoPageMapping", revokedOperations: []],
    [id: "TipoTextoPageMapping", revokedOperations: []],
    [id: "FormaPagamentoPageMapping", revokedOperations: []],
    [id: "ModalidadeLicitacaoPageMapping", revokedOperations: []],
    [id: "TipoObjetoPageMapping", revokedOperations: []],
    [id: "FormaJulgamentoPageMapping", revokedOperations: []],
    [id: "TipoDocumentoPageMapping", revokedOperations: []],
    [id: "TipoInterposicaoRecursoPageMapping", revokedOperations: []],
    [id: "TipoRevogacaoAnulacaoPageMapping", revokedOperations: []],
    [id: "AtoPageMapping", revokedOperations: []],
    [id: "AtoFinalPageMapping", revokedOperations: []],
    [id: "FonteDivulgacaoPageMapping", revokedOperations: []],
    [id: "TipoAtoPageMapping", revokedOperations: []],
    [id: "NaturezaTextoJuridicoAtoPageMapping", revokedOperations: []],
    [id: "OrgaoExternoPageMapping", revokedOperations: []],
    [id: "MaterialPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "UnidadeMedidaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "GrupoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    //[id: "EspecificacaoMaterialPageMapping", revokedOperations: []] NAO FOI ENCONTRADO EM TELA
    [id: "ProcessoAdministrativoPageMapping", revokedOperations: []],
    [id: "FormaContratacaoPageMapping", revokedOperations: []],
    [id: "RodadaLancePregaoPageMapping", revokedOperations: []],
    [id: "ProcAdmDocumentoPageMapping", revokedOperations: []],
    [id: "ConvidadoLicitacaoPageMapping", revokedOperations: []],
    //[id: "ObjetoLicitacaoPageMapping", revokedOperations: []],
    [id: "ParticipantePageMapping", revokedOperations: []],
    [id: "ProcessoAdministrativoItemPageMapping", revokedOperations: []],
    //[id: "ProcessoAdministrativoLotesPageMapping", revokedOperations: []],
    //[id: "ProcessoAdministrativoAdesaoPageMapping", revokedOperations: []],
    [id: "PublicacaoPageMapping", revokedOperations: []],
    [id: "ProcessoAdministrativoPropostaPageMapping", revokedOperations: []],
    [id: "SessaoJulgamentoPageMapping", revokedOperations: []],
    [id: "ProcAdmParticipanteDoctoPageMapping", revokedOperations: []],
    [id: "ImpugnacaoPageMapping", revokedOperations: []],
    [id: "InterposicaoRecursoPageMapping", revokedOperations: []],
    [id: "PropostaClassificacaoPageMapping", revokedOperations: []],
    [id: "ProcessoAdministrativoParecerPageMapping", revokedOperations: []],
    [id: "SessaoJulgamentoAtaPageMapping", revokedOperations: []],
    [id: "ProcessoAdministrativoTextoPageMapping", revokedOperations: []],
    [id: "ProcAdmDespesaPageMapping", revokedOperations: []],
    [id: "ProcessoAdministrativoEntidadeParticipantePageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesProcessos, Http.JSON);
respostaPOST.imprimir();

permissoesSolicitacoes = [  
  name: 'Solicitações',
  permissions: [
    [id: "PrazoEntregaPageMapping", revokedOperations: []],
    [id: "LocalEntregaPageMapping", revokedOperations: []],
    [id: "DespesaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "OrganogramaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    //[id: "PermissoesOrganogramasPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "MaterialPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    //[id: "EspecificacaoMaterialPageMapping", revokedOperations: []] NAO FOI ENCONTRADO EM TELA
    [id: "SolicitacaoPageMapping", revokedOperations: []],
    [id: "SolicitacaoItemPageMapping", revokedOperations: []],
    [id: "SolicitacaoDespesaPageMapping", revokedOperations: []],
    [id: "SolicitacaoTramitacoesPageMapping", revokedOperations: []]
    //[id: "InteracaoContabilDespesaPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesSolicitacoes, Http.JSON);
respostaPOST.imprimir();

permissoesDFD = [  
  name: 'DFD_PCA',
  permissions: [
    [id: "DocumentoFormalizacaoDemandaPageMapping", revokedOperations: []],
    [id: "DocumentoFormalizacaoDemandaItensPageMapping", revokedOperations: []],
    [id: "PlanoContratacaoAnualPageMapping", revokedOperations: []]
    //[id: "PlanoContratacaoAnualPageMapping", revokedOperations: ["excluir", "criar", "editar"]]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesDFD, Http.JSON);
respostaPOST.imprimir();
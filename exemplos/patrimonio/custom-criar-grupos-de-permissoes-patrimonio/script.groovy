permissoesConsulta = [:];
permissoesCadastroBens = [:];
permissoesMovimentacoes = [:];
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
    [id: "ConfiguracaoScriptPatrimonioPageMapping", revokedOperations:["editar","criar","excluir"]],
    [id: "MetodoDepreciacaoPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "GrupoBemPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "BemPageMapping", revokedOperations:["excluir","criar","editar"]],
    [id: "EncerramentoPeriodoPageMapping", revokedOperations:["criar"]],
    [id: "TipoBaixaPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "MunicipioPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "EstadoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "FornecedorPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ResponsavelPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ConfiguracaoTransparenciaPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "TipoUtilizacaoBemPageMapping", revokedOperations:["excluir","criar","editar"]],
    [id: "LogradouroPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "CondominioPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TransferenciaPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "TipoAquisicaoPageMapping", revokedOperations:["excluir","criar","editar"]],
    [id: "TipoComprovantePageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "DepreciacaoPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "FonteDivulgacaoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "AtoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoComissaoPageMapping", revokedOperations:["excluir","criar","editar"]],
    [id: "ComissaoPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "TipoTransferenciaPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "InventarioPageMapping", revokedOperations:["excluir"]],
    [id: "LoteamentoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "NaturezaTextoJuridicoAtoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "EstadoConservacaoPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "TipoReavaliacaoPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "TipoCoberturaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "TipoConferenciaPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "ApoliceSeguroPageMapping", revokedOperations:["excluir"]],
    [id: "ApoliceSeguroBemPageMapping", revokedOperations:["editar","criar","excluir"]],
    [id: "ReavaliacaoPageMapping", revokedOperations:["excluir","criar"]],
    [id: "IntegracaoTransparenciaPageMapping", revokedOperations:["editar","criar"]],
    [id: "EspecieBemPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "LocalizacaoFisicaPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "ManutencaoPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "OrganogramaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "PortalGestorPageMapping", revokedOperations:["criar"]],
    [id: "EntidadePageMapping", revokedOperations:["editar"]],
    [id: "MaterialPageMapping", revokedOperations:["editar","criar","excluir"]],
    [id: "TipoAtoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "BemRelacionamentoPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "UnidadeMedidaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "GrupoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "CargoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "CedenciaPageMapping", revokedOperations:["excluir","editar","criar"]],
    [id: "DistritoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "BaixaPageMapping", revokedOperations:["editar","criar","excluir"]],
    [id: "BaixaEstornoPageMapping", revokedOperations:["criar"]],
    [id: "TipoBemPageMapping", revokedOperations:["excluir","criar","editar"]],
    [id: "BairroPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "AgenciaBancariaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "BancoPageMapping", revokedOperations:["editar","excluir","criar"]]
    
    //permissões de patrimônio sem operação
    
    /*[id: "ColetaPageMapping", revokedOperations:[]],
    [id: "InteracaoContabilPageMapping", revokedOperations:[]],
    [id: "RecebimentoEntidadeBemPageMapping", revokedOperations:[]],
    [id: "RecebimentoItemPageMapping", revokedOperations:[]],
    [id: "VeiculoPublicacaoPageMapping", revokedOperations:[]],
    [id: "DespesaPageMapping", revokedOperations:[]],
    [id: "EspecificacaoMaterialPageMapping", revokedOperations:[]],
    [id: "BaixaBemParcelaPageMapping", revokedOperations:[]]*/
  ]
]

respostaPOST = requisicaoItem.POST(permissoesConsulta, Http.JSON);
respostaPOST.imprimir();

permissoesCadastroBens = [
  name: 'Cadastro de Bens',
  permissions: [
    [id: "GrupoBemPageMapping", revokedOperations: []],
    [id: "TipoBaixaPageMapping", revokedOperations: []],
    [id: "TipoUtilizacaoBemPageMapping", revokedOperations: []],
    [id: "TipoAquisicaoPageMapping", revokedOperations: []],
    [id: "TipoComissaoPageMapping", revokedOperations: []],
    [id: "TipoTransferenciaPageMapping", revokedOperations: []],
    [id: "EstadoConservacaoPageMapping", revokedOperations: []],
    [id: "TipoReavaliacaoPageMapping", revokedOperations: []],
    [id: "TipoCoberturaPageMapping", revokedOperations: []],
    [id: "TipoConferenciaPageMapping", revokedOperations: []],
    [id: "ApoliceSeguroPageMapping", revokedOperations: []],
    [id: "ApoliceSeguroBemPageMapping", revokedOperations: []],
    [id: "EspecieBemPageMapping", revokedOperations: []],
    [id: "RecebimentoEntidadeBemPageMapping", revokedOperations: []],
    [id: "RecebimentoItemPageMapping", revokedOperations: []],
    [id: "BemRelacionamentoPageMapping", revokedOperations: []],
    [id: "CargoPageMapping", revokedOperations: []],
    [id: "TipoBemPageMapping", revokedOperations: []],
    [id: "FornecedorPageMapping", revokedOperations: []],
    [id: "ResponsavelPageMapping", revokedOperations: []],
    [id: "ComissaoPageMapping", revokedOperations: []],
    [id: "LogradouroPageMapping", revokedOperations: []],
    [id: "TipoComprovantePageMapping", revokedOperations: []],
    [id: "LocalizacaoFisicaPageMapping", revokedOperations: []],
    [id: "UnidadeMedidaPageMapping", revokedOperations: []],
    [id: "FonteDivulgacaoPageMapping", revokedOperations: []],
    [id: "AtoPageMapping", revokedOperations: []],
    [id: "NaturezaTextoJuridicoAtoPageMapping", revokedOperations: []],
    [id: "TipoAtoPageMapping", revokedOperations: []],
    [id: "OrganogramaPageMapping", revokedOperations: []],
    [id: "MetodoDepreciacaoPageMapping", revokedOperations: []],
    [id: "BemPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesCadastroBens, Http.JSON);
respostaPOST.imprimir();

permissoesMovimentacoes = [
  name: 'Movimentação de Bens',
  permissions: [
    [id: "TransferenciaPageMapping", revokedOperations: []],
    [id: "DepreciacaoPageMapping", revokedOperations: []],
    [id: "InventarioPageMapping", revokedOperations: []],
    [id: "ReavaliacaoPageMapping", revokedOperations: []],
    [id: "BemRelacionamentoPageMapping", revokedOperations: []],
    [id: "BaixaPageMapping", revokedOperations: []],
    [id: "BaixaBemParcelaPageMapping", revokedOperations: []],
    [id: "BaixaEstornoPageMapping", revokedOperations: []],
    [id: "EncerramentoPeriodoPageMapping", revokedOperations: []],
    [id: "InteracaoContabilPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesMovimentacoes, Http.JSON);
respostaPOST.imprimir();
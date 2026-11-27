permissoesConsulta = [:];
permissoesEntradas = [:];
permissoesRequisicoes = [:];
permissoesSaidas = [:];
permissoesTransferencias = [:];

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
    [id: "ParametroExercicioAlmoxarifadoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "EstadoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "BairroPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "MunicipioPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "FornecedorPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ResponsavelPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "DistritoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "CargoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "BancoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "AgenciaBancariaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "UnidadeMedidaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "LocalEntregaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "MaterialPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "OrganogramaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "EntidadePageMapping", revokedOperations:["editar"]],
    [id: "GrupoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "LoteMaterialPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "EntradaMaterialPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "ParametroAlmoxarifadoPageMapping", revokedOperations:["editar"]],
    [id: "LogradouroPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "LoteamentoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "CondominioPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "NaturezaMovimentacaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "AlmoxarifadoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RequisicaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "RequisicaoItemPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "EncerramentoPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "ConfiguracaoTransparenciaPageMapping", revokedOperations:["criar","excluir","editar"]],
    [id: "ConfiguracaoModeloRelatorioPageMapping", revokedOperations:["editar"]],
    [id: "EntradaMaterialItemPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SaidaMaterialPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "SaidaMaterialItemPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "LocalizacaoFisicaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "InventarioPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "InventarioItemPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "InventarioAjustePageMapping", revokedOperations:["criar","editar"]],
    [id: "TransferenciaPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "TransferenciaItemPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "PosicaoEstoquePageMapping", revokedOperations:["editar"]],
    [id: "PortalGestorPageMapping", revokedOperations:["criar"]],
    [id: "TransparenciaPageMapping", revokedOperations:["criar","editar"]],
    [id: "UsuarioPermissaoPageMapping", revokedOperations:["criar","editar","excluir"]],
    [id: "CargoFolhaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "AgenciaBancariaPageMapping", revokedOperations:["editar","excluir","criar"]],
    [id: "BancoPageMapping", revokedOperations:["editar","excluir","criar"]]
    
    //permissões de almoxarifado sem operação
    
    /*[id: "EspecificacaoMaterialPageMapping", revokedOperations:[]],
    [id: "VeiculoPublicacaoPageMapping", revokedOperations:[]],
    [id: "DespesaPageMapping", revokedOperations:[]],
    [id: "EspecificacaoMaterialPageMapping", revokedOperations:[]],
    [id: "SolicitacaoEntradaItemPageMapping", revokedOperations:[]]*/
  ]
]

respostaPOST = requisicaoItem.POST(permissoesConsulta, Http.JSON);
respostaPOST.imprimir();

permissoesEntradas = [  
  name: 'Entradas',
  permissions: [
    [id: "ResponsavelPageMapping", revokedOperations: []],
    [id: "FornecedorPageMapping", revokedOperations: []],
    [id: "MunicipioPageMapping", revokedOperations: []],
    [id: "EstadoPageMapping", revokedOperations: []],
    [id: "LogradouroPageMapping", revokedOperations: []],
    [id: "LoteamentoPageMapping", revokedOperations: []],
    [id: "CondominioPageMapping", revokedOperations: []],
    [id: "BairroPageMapping", revokedOperations: []],
    [id: "DistritoPageMapping", revokedOperations: []],
    [id: "NaturezaMovimentacaoPageMapping", revokedOperations: []],
    [id: "CargoPageMapping", revokedOperations: []],
    [id: "CargoFolhaPageMapping", revokedOperations: []],
    [id: "LoteMaterialPageMapping", revokedOperations: []],
    //[id: "EspecificacaoMaterialPageMapping", revokedOperations: []] NAO FOI ENCONTRADO EM TELA
    [id: "MaterialPageMapping", revokedOperations: []],
    [id: "UnidadeMedidaPageMapping", revokedOperations: []],
    [id: "GrupoPageMapping", revokedOperations: []],
    [id: "AlmoxarifadoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "OrganogramaPageMapping", revokedOperations: []],
    [id: "EntradaMaterialPageMapping", revokedOperations: []],
    [id: "EntradaMaterialItemPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesEntradas, Http.JSON);
respostaPOST.imprimir();

permissoesRequisicoes = [  
  name: 'Requisições',
  permissions: [
    [id: "ResponsavelPageMapping", revokedOperations: []],
    [id: "NaturezaMovimentacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "MaterialPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    //[id: "EspecificacaoMaterialPageMapping", revokedOperations: []] NAO FOI ENCONTRADO EM TELA
    [id: "AlmoxarifadoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ParametroExercicioAlmoxarifadoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ParametroAlmoxarifadoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "OrganogramaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "RequisicaoPageMapping", revokedOperations: []],
    [id: "RequisicaoItemPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesRequisicoes, Http.JSON);
respostaPOST.imprimir();

permissoesSaidas = [  
  name: 'Saídas',
  permissions: [
    [id: "ResponsavelPageMapping", revokedOperations: []],
    [id: "FornecedorPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "NaturezaMovimentacaoPageMapping", revokedOperations: []],
    [id: "MaterialPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    //[id: "EspecificacaoMaterialPageMapping", revokedOperations: []] NAO FOI ENCONTRADO EM TELA
    [id: "AlmoxarifadoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "OrganogramaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ParametroExercicioAlmoxarifadoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ParametroAlmoxarifadoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "SaidaMaterialItemPageMapping", revokedOperations: []],
    [id: "SaidaMaterialPageMapping", revokedOperations: []]
  ]
]

respostaPOST = requisicaoItem.POST(permissoesSaidas, Http.JSON);
respostaPOST.imprimir();

permissoesTransferencias = [  
  name: 'Transferências',
  permissions: [
    [id: "ResponsavelPageMapping", revokedOperations: []],
    [id: "NaturezaMovimentacaoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "MaterialPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    //[id: "EspecificacaoMaterialPageMapping", revokedOperations: []] NAO FOI ENCONTRADO EM TELA
    [id: "AlmoxarifadoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ParametroExercicioAlmoxarifadoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "ParametroAlmoxarifadoPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "OrganogramaPageMapping", revokedOperations: ["excluir", "criar", "editar"]],
    [id: "TransferenciaItemPageMapping", revokedOperations: []],
    [id: "TransferenciaPageMapping", revokedOperations: []],
  ]
]

respostaPOST = requisicaoItem.POST(permissoesTransferencias, Http.JSON);
respostaPOST.imprimir();
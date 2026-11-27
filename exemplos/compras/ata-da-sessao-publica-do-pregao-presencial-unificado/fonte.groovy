/*Ata da Sessão Pública do Pregão Presencial (por item, por lote, global)*/

mapaLotes = [:]
listaLotes = []
mapaItens = [:]
listaItens = []
mapaFornecedores = [:]
mapaVencedor = [:]
listaFornecedores = []
listaLances = []
listaVencedor = []
processoItens = [:]
partItens = [:]
lancesPregaoItem = [:]
listaProcessoItens = []
listaPartItens = []
listaLancesItem = []
mapVencedorTemporario = [:]


listaGlobal = []

mapaGlobalPart = [:]
listaGlobalFornecedores = []

mapaLancesGlobal = [:]
listaLancesGlobal = []

status = ""
vencedorGlobal = ""
valorTotalGlobal = 0

listaComissao = []
listaParticipantes = []

cItens = 0
cLote = 0
cGlobal = 0

dataSessao = '';
horaSessao = '';
obsFinais = '';

nroAta = 0
anoAta = 0;

valorNegociado = 0;

dataAssinatura = Datas.data(1800,1,1);

esquema = [
  //dados gerais do processo adm
  entidadeNome: Esquema.caracter,
  entidadeEmail: Esquema.caracter,
  entidadeSite: Esquema.caracter,
  entidadeCnpj: Esquema.caracter,
  entidadeBairro: Esquema.caracter,
  entidadeEndereco: Esquema.caracter,
  entidadeNumero: Esquema.caracter,
  entidadeCep: Esquema.caracter,
  entidadeTelefone: Esquema.caracter,
  entidadeNomeMunicipio: Esquema.caracter,
  entidadeSigla: Esquema.caracter,
  exercProc: Esquema.inteiro,
  dataProcesso: Esquema.caracter,
  numProc: Esquema.inteiro,
  objeto: Esquema.caracter,
  numeroLicitacao: Esquema.inteiro,
  dataAberturaEnvelope: Esquema.caracter,
  horaAberturaEnvelope: Esquema.caracter,
  descModalidade: Esquema.caracter,
  nrAto: Esquema.caracter,
  dataCriacao: Esquema.caracter,
  tipoJulg: Esquema.caracter,
  vencedorGlobal: Esquema.caracter,
  status: Esquema.caracter,
  valorTotalGlobal: Esquema.numero,
  nroAta: Esquema.inteiro,
  anoAta: Esquema.inteiro,
  dataAssinatura: Esquema.caracter,
  
  //fundameto legal
  anoLei: Esquema.inteiro,
  numeroLei: Esquema.inteiro,
  artigoLei: Esquema.inteiro,
  incisoLei: Esquema.caracter,
  
  //dados da sessão
  dataSessao: Esquema.caracter,
  horaSessao: Esquema.caracter,
  observacoesFinais: Esquema.caracter,
  
  //dados dos participantes da licitação
  listaPartLicit: Esquema.lista(Esquema.objeto([
    nomeFornec: Esquema.caracter,
    cnpjFornec: Esquema.caracter
  ])),
  
  //dados dos Itens [Por item]
  listaProcessoItens: Esquema.lista(Esquema.objeto([
    numeroItem: Esquema.inteiro,
    descMaterial: Esquema.caracter,
    status: Esquema.caracter,
    descEspecificacao: Esquema.caracter,
    //dados dos Participantes [Por item]
    listaPartItens: Esquema.lista(Esquema.objeto([
      participante: Esquema.caracter,
      credenciadoItens: Esquema.caracter,
      valorInicialItens: Esquema.numero,
      valorFinalItens: Esquema.numero,
      marca: Esquema.caracter,
    ])),
    //dados do histórico dos lances[Por item]
    listaLancesItem: Esquema.lista(Esquema.objeto([
      numeroRodada: Esquema.inteiro,
      nomePartLances: Esquema.caracter,
      valorLance: Esquema.numero,
      situacaoHistorico: Esquema.caracter,
    ])),
    vencedorItem: Esquema.caracter,
    valorTotalItem: Esquema.numero
  ])),
  
  
  //daados dos itens [Global]
  listaGlobal: Esquema.lista(Esquema.objeto([
    numeroItem: Esquema.inteiro,
    descMaterial: Esquema.caracter,
    descEspecificacao: Esquema.caracter
    
  ])),
  
  //dados dos Participantes [Global]
  listaGlobalFornecedores: Esquema.lista(Esquema.objeto([
    participante: Esquema.caracter,
    credenciadoGlobal: Esquema.caracter,
    valorInicialGlobal: Esquema.numero,
    valorFinalGlobal: Esquema.numero,
    marca: Esquema.caracter,
  ])),
  
  
  //dados do histórico dos lances[Global]
  listaLancesGlobal: Esquema.lista(Esquema.objeto([
    numeroRodada: Esquema.inteiro,
    nomePartLances: Esquema.caracter,
    valorLance: Esquema.numero,
    situacaoHistorico: Esquema.caracter
  ])),
  
  
  //dados do lote [Por Lote]
  listaLotes: Esquema.lista(Esquema.objeto([
    numLote: Esquema.inteiro,
    vencedor: Esquema.caracter,
    valorTotal: Esquema.numero,
    status: Esquema.caracter,
    listaItens: Esquema.lista(Esquema.objeto([
      numeroItem: Esquema.inteiro,
      descMaterial: Esquema.caracter,
      descEspecificacao: Esquema.caracter,
    ])),
    //dados dos Participantes [Por Lote]
    listaFornecedores: Esquema.lista(Esquema.objeto([
      nomePartLotes: Esquema.caracter,
      credenciadoLotes: Esquema.caracter,
      valorIncicialLotes: Esquema.numero,
      valorFinalLotes: Esquema.numero,
      marca: Esquema.caracter
    ])),
    //dados do histórico dos lances[Por Lote]
    listaLances: Esquema.lista(Esquema.objeto([
      numeroRodada: Esquema.inteiro,
      nomePartLances: Esquema.caracter,
      valorLance: Esquema.numero,
      situacaoHistorico: Esquema.caracter,
    ])),
  ])),
  
  //Dados da comissao
  listaComissao: Esquema.lista(Esquema.objeto([
    
    membroComissaoAtribuicao: Esquema.caracter,
    membroComissaoResponsavelPessoaNome: Esquema.caracter
  ])),
  
  //Dados dos representantes
  listaParticipantes: Esquema.lista(Esquema.objeto([
    nomeRepresentante: Esquema.caracter,
    nomeParticipante: Esquema.caracter,
  ])),
  
  listaOutrosPresentes: Esquema.lista(Esquema.objeto([
    funcaoOutrosPresentes: Esquema.caracter,
    nomeOutrosPresentes : Esquema.caracter
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

p_entidadeId = parametros.p_entidadeId?.selecionado?.valor ?: nulo;
p_ata = parametros.p_ata.valor ?: nulo;
p_demonstra_ata = parametros.p_demonstra_ata.selecionado.valor;
p_especificacao = parametros.p_especificacao.selecionado.valor ?: nulo;
p_processoAno = parametros.p_processoAno.selecionado.valor ?: nulo;
processoAdministrativoId = 0;
p_sessao = parametros.p_sessao.valor ?: nulo;
pMarca = parametros.pMarca.selecionado.valor
sessaoJulgamentoId = null;

tipoJulgamento = "";

utilitario = importar('util.convercao.htmltexto');

//Dados do processo(cabeçalho do rel.)
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
filtroProcessosAdministrativos = "id = $p_processoAno and entidade.id = $p_entidadeId"
camposProcessosAdministrativos = "id,formaJulgamento.tipoJulgamento,id, entidade(sigla,nome, cnpj, bairro, endereco, numero, cep, telefone, nomeMunicipio, nomeEstado, email, site), parametroExercicio(exercicio), numeroProcesso, dataProcesso, objeto, formaContratacao(dataAberturaEnvelope,numeroSequencial, anoSequencial, modalidade(descricao), membroComissao(comissaoLicitacao(ato(numeroAto, dataCriacao)))), formaContratacao(fundamentacaoLegal(ano, lei, artigo, inciso))";

dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos, campos: camposProcessosAdministrativos, primeiro: true);

idProc = dadosProcessosAdministrativos.id
tipoJulgamento = dadosProcessosAdministrativos.formaJulgamento.tipoJulgamento ?: "";

processoAdministrativoId = dadosProcessosAdministrativos.id;
entidadeNome = dadosProcessosAdministrativos.entidade.nome ?: "";
entidadeEmail = dadosProcessosAdministrativos.entidade.email ?: "";
entidadeSite = dadosProcessosAdministrativos.entidade.site ?: "";
entidadeCnpj = dadosProcessosAdministrativos.entidade.cnpj ?: "";
entidadeBairro = dadosProcessosAdministrativos.entidade.bairro ?: "";
entidadeEndereco = dadosProcessosAdministrativos.entidade.endereco ?: "";
entidadeNumero = dadosProcessosAdministrativos.entidade.numero ?: "";
entidadeCep = dadosProcessosAdministrativos.entidade.cep ?: "";
entidadeTelefone = dadosProcessosAdministrativos.entidade.telefone ?: "";
entidadeNomeMunicipio = dadosProcessosAdministrativos.entidade.nomeMunicipio ?: "";
entidadeNomeEstado = dadosProcessosAdministrativos.entidade.nomeEstado ?: "";
entidadeSigla = dadosProcessosAdministrativos.entidade.sigla ?: "";
exercProc = dadosProcessosAdministrativos.parametroExercicio.exercicio ?: 0;
dataProcesso = dadosProcessosAdministrativos.dataProcesso.format("dd/MM/yyyy") ?: "";
numProc = dadosProcessosAdministrativos.numeroProcesso ?: "";
objeto = dadosProcessosAdministrativos.objeto ?: "";
numeroLicitacao = dadosProcessosAdministrativos.formaContratacao.numeroSequencial ?: 0;
dataAberturaEnvelope = dadosProcessosAdministrativos.formaContratacao.dataAberturaEnvelope.format("dd/MM/yyyy") ?: ""
horaAberturaEnvelope = dadosProcessosAdministrativos.formaContratacao.dataAberturaEnvelope.format("HH:mm") ?: ""
descModalidade = dadosProcessosAdministrativos.formaContratacao.modalidade.descricao ?: "";
nrAto = dadosProcessosAdministrativos.formaContratacao.membroComissao.comissaoLicitacao.ato.numeroAto ?: 0;
dataCriacao = dadosProcessosAdministrativos.formaContratacao.membroComissao.comissaoLicitacao.ato.dataCriacao.format("dd/MM/yyyy") ?: "";
tipoJulg = dadosProcessosAdministrativos.formaJulgamento.tipoJulgamento ?: "";
anoLei = dadosProcessosAdministrativos.formaContratacao.fundamentacaoLegal.ano?:nulo;
numeroLei = dadosProcessosAdministrativos.formaContratacao.fundamentacaoLegal.lei?:nulo;
artigoLei = dadosProcessosAdministrativos.formaContratacao.fundamentacaoLegal.artigo?:nulo;
incisoLei = dadosProcessosAdministrativos.formaContratacao.fundamentacaoLegal.inciso?: "";

//dados dos Participantes presentes da licitação
listaPartLicit = [];
listaOutrosPresentes = [];

fonteParticipantes = Dados.compras.v1.processosAdministrativos.participantes;
filtroParticipantes = "processoAdministrativo.id = $p_processoAno";
filtroParticipantes += " and entidade.id = $p_entidadeId and situacaoDocumentacaoType != 'I'";

dadosParticipantes = fonteParticipantes.busca(criterio: filtroParticipantes, campos: "processoAdministrativo.formaJulgamento.tipoJulgamento,fornecedor(pessoa(nome, cpfCnpj))")

for (itemParticipantes in dadosParticipantes) {
  
  listaPartLicit << [
    nomeFornec : itemParticipantes.fornecedor.pessoa.nome ?: "",
    cnpjFornec : itemParticipantes.fornecedor.pessoa.cpfCnpj ?: ""
  ];
}

//Busca processos com a forma de julgamento Por item
if (tipoJulgamento == "ITEM") {
  
  fonteItens = Dados.compras.v1.processosAdministrativos.itens;
  
  filtroItens = "configuracao.processoAdministrativo.id = $p_processoAno and entidade.id = $p_entidadeId"
  
  dadosItens = fonteItens.busca(criterio: filtroItens, campos: "id, status, materialEspecificacao(descricao), material(descricao), numero,configuracao.processoAdministrativo.formaJulgamento.tipoJulgamento")
  
  for (def itemItens in dadosItens) {
    
    //imprimir itemItens
    
    idItem = itemItens.id ?: 0
    numeroItem = itemItens.numero ?: 0
    
    kProcItens = [numeroItem: itemItens.numero]
    
    // Mapa dos Itens
    processoItens[kProcItens] = [
      numeroItem: itemItens.numero ?: 0,
      descMaterial: itemItens.material.descricao ?: "",
      descEspecificacao: itemItens.materialEspecificacao.descricao ?: "",
      status: itemItens?.status?: "",
      partItens: [:],
      lancesPregaoItem: [:],
      vencedorItem: "",
      valorTotalItem: 0
    ];
    
    
    //Busca dos participantes
    fontePropostaItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
    
    filtroPropostaItens = "item.id = $idItem"
    
    credenciadoItens = "";
    
    dadosPropostaItens = fontePropostaItens.busca(criterio: filtroPropostaItens, ordenacao: "participante.fornecedor.pessoa.nome asc", campos: "marca, participante(id,fornecedor(pessoa(nome)),representanteLegal,situacaoDocumentacaoType), valorUnitarioPercentual")
    
    for (itemPropostaItens in dadosPropostaItens) {
      
      participanteId = itemPropostaItens.participante.id ?: 0
      
      criterioItemLances = "participante.id = $participanteId and item.numero = $numeroItem";
      
      if (itemPropostaItens.participante.situacaoDocumentacaoType == "I") {
        credenciadoItens = "Não"
      } else if (itemPropostaItens.participante.representanteLegal == true) {
        credenciadoItens = "Sim"
      } else if (credenciadoItens == "") {
        credenciadoItens = "Sem representante"
      } else {
        "Não"
      }
      
      //Busca para pegar o primeiro valor da rodada
      HistoricoLancesPregaoItens = Dados.compras.v1.historicoLancesPregao.busca(criterio: criterioItemLances, campos: "rodadaLancePregao(numeroRodada),valorUnitarioPercentual");
      valorInicialProposta = 0.0;
      
      for (itensLances in HistoricoLancesPregaoItens) {
        
        if (itensLances.rodadaLancePregao.numeroRodada == nulo || itensLances.rodadaLancePregao.numeroRodada == 0) {
          valorInicialProposta = itensLances.valorUnitarioPercentual;
          
          kPartItens = [participante: itemPropostaItens.participante.fornecedor.pessoa.nome]
          
          
          marca = null
          if (itemPropostaItens.marca && pMarca == "SIM") {
           marca = itemPropostaItens.marca
          }
           //Dados dos participantes da licitação e valor inicial da proposta
           processoItens[kProcItens].partItens[kPartItens] = [ 
            participante: itemPropostaItens.participante.fornecedor.pessoa.nome ?: "",
            credenciadoItens: credenciadoItens,
            valorInicialItens: valorInicialProposta,
            valorFinalItens: itemPropostaItens.valorUnitarioPercentual ?: 0.0,
            marca: marca,
          ];
          
        }
      }
    }
    
    fonteHistoricoLancesPregao = Dados.compras.v1.historicoLancesPregao;
    criterioLances = "item.numero = $numeroItem and processoAdministrativo.id = $processoAdministrativoId";
    dadosHistoricoLancesPregao = fonteHistoricoLancesPregao.busca(criterio: criterioLances, campos: "rodadaLancePregao(numeroRodada), valorUnitarioPercentual, valorNegociacao, situacaoHistorico,propostaParticipanteClassificacao(participante(fornecedor(pessoa(nome))))")
    
    for (itemHistoricoLancesPregao in dadosHistoricoLancesPregao) {

      kLancesPregaoItem = [numeroRodada: itemHistoricoLancesPregao.rodadaLancePregao.numeroRodada, nomePartLances: itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome, valorLance: itemHistoricoLancesPregao.valorUnitarioPercentual]
      
      processoItens[kProcItens].lancesPregaoItem[kLancesPregaoItem] = [
        numeroRodada : itemHistoricoLancesPregao.rodadaLancePregao.numeroRodada ?: 0,
        nomePartLances : itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome ?: "",
        valorLance : itemHistoricoLancesPregao.valorNegociacao ?: itemHistoricoLancesPregao.valorUnitarioPercentual ?: 0.0,
        situacaoHistorico : itemHistoricoLancesPregao.situacaoHistorico ?: ""
      ];
      
      mapVencedorTemporario[kProcItens] = [
        vencedorMomentaneo: itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome,
        valorMomentaneo: itemHistoricoLancesPregao.valorUnitarioPercentual,
        valorNegociado: itemHistoricoLancesPregao.valorNegociacao
      ]
    }

    fonteClassificacaoItem = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
    criterioClassificaItem = "situacao = 'VENCEU' and processoAdministrativo.id = $idProc and itemPropostaParticipante.item.id = $idItem";
    camposClassificaItem = "participante.id";
    dadosClassificaItem = fonteClassificacaoItem.busca(criterio: criterioClassificaItem, campos: camposClassificaItem)
    
    //PERCORRER O VENCEDOR DO LOTE
    for (classificacaoItem in dadosClassificaItem) {
      idPartItem = classificacaoItem.participante.id
      
      fonteVencedorItem = Dados.compras.v1.processosAdministrativos.participantes.itens;
      criterioVencedorItem = "participante.id = $idPartItem and processoAdministrativo.id = $idProc and item.id = $idItem";
      
      campoVencedorItem = "participanteClassificacao.situacao, participante(id,fornecedor(pessoa(nome)),representanteLegal), valorTotal,valorUnitarioPercentual"
      
      dadosVencedorItem = fonteVencedorItem.busca(criterio: criterioVencedorItem, campos: campoVencedorItem)
      
      for (vencItem in dadosVencedorItem) {
        processoItens[kProcItens].put('vencedorItem', vencItem.participante.fornecedor.pessoa.nome)
        processoItens[kProcItens].put('valorTotalItem', vencItem.valorUnitarioPercentual)
      } 
    }
  }
  
  // CONVERSÃO DE MAPA PARA LISTA
  processoItens.sort{a, b -> a.key.numeroItem <=> b.key.numeroItem}.each{
    keyProcItens, valueProcItens ->
    
    //imprimir 'keyProcItens: ' + keyProcItens
    //imprimir 'valueProcItens: ' + valueProcItens
    listaProcessoItens << [
      numeroItem: valueProcItens.numeroItem,
      descMaterial: valueProcItens.descMaterial,
      status: valueProcItens.status,
      descEspecificacao: valueProcItens.descEspecificacao,
      vencedorItem: valueProcItens.vencedorItem ? valueProcItens.vencedorItem : mapVencedorTemporario[keyProcItens]?.vencedorMomentaneo ?: '',
      valorTotalItem: (mapVencedorTemporario[keyProcItens] && mapVencedorTemporario[keyProcItens].valorNegociado != 0) ?  mapVencedorTemporario[keyProcItens].valorNegociado : valueProcItens.valorTotalItem != 0 ? valueProcItens.valorTotalItem : mapVencedorTemporario[keyProcItens]?.valorMomentaneo ?: 0.0,
      listaPartItens: [],
      listaLancesItem: []
      //valorNegociacao != 0 ? valueProcItens.valorNegociacao : 
    ]
    
    valueProcItens.partItens.each{
      keyPartItens, valuePartItens ->
      listaProcessoItens[cItens].listaPartItens << [
        participante: valuePartItens.participante,
        credenciadoItens: valuePartItens.credenciadoItens,
        valorInicialItens: valuePartItens.valorInicialItens,
        valorFinalItens: valuePartItens.valorFinalItens,
        marca: valuePartItens.marca
      ]
    }
    
    valueProcItens.lancesPregaoItem.each{
      keyPregaoItens, valuePregaoItens ->
      listaProcessoItens[cItens].listaLancesItem << [
        numeroRodada: valuePregaoItens.numeroRodada,
        nomePartLances: valuePregaoItens.nomePartLances,
        valorLance: valuePregaoItens.valorLance,
        situacaoHistorico: valuePregaoItens.situacaoHistorico
      ]
    }
    
    cItens++
      }  	
  
  //Quando a forma de julgamento é por lote
} else if (tipoJulgamento == "LOTE") {
  
  fonteLotes = Dados.compras.v1.processosAdministrativos.lotes;
  
  filtroLotes = "processoAdministrativo.id = $p_processoAno and entidade.id = $p_entidadeId"
  
  dadosLotes = fonteLotes.busca(criterio: filtroLotes, campos: "id, numeroLote, descricao, status")
  
  
  //PERCORRER OS LOTES
  for (itemLotes in dadosLotes) {
    kLote = [numLote: itemLotes.numeroLote]
    
    if (!mapaLotes[kLote]) {
      mapaLotes[kLote] = [
        numLote: itemLotes.numeroLote,
        mapaItens: [: ],
        mapaFornecedores: [: ],
        mapaLancesLotes: [: ],
        vencedor: "",
        valorTotal: 0,
        status: itemLotes?.status?: "",
      ]
    }
    
    //imprimir "Lote: $itemLotes"
    idLote = itemLotes.id ?: 0;
    numLote = itemLotes.numeroLote
    numeroLote = itemLotes.numeroLote ?: 0;
    descLote = itemLotes.descricao ?: ""
    
    //buscar os itens dos lotes
    fonteItensLotes = Dados.compras.v1.processosAdministrativos.itens;
    
    criterioLotesItens = "loteItem.id.processoAdministrativoLote.id = $idLote"
    
    dadosItensLotes = fonteItensLotes.busca(criterio: criterioLotesItens, campos: "id,numero, material(descricao), materialEspecificacao(descricao)")
    
    // PERCORRER DOS ITENS
    for (itemItensLotes in dadosItensLotes) {
      //imprimir ">>>>>>>>Itens do lote: $itemItensLotes"
      kItem = [idItem: itemItensLotes.id]
      
      if (!mapaLotes[kLote].mapaItens[kItem]) {
        mapaLotes[kLote].mapaItens[kItem] = [
          numeroItem : itemItensLotes.numero ?: 0,
          descMaterial : itemItensLotes.material.descricao ?: "",
          descEspecificacao : itemItensLotes.materialEspecificacao.descricao ?: ""
        ]
      }
      
      idItem = itemItensLotes.id
      idItemLote = itemItensLotes.id ?: 0
      
      //imprimir "vailoteFImitenslotes----------------------------------------------------------"
    }
    //Buscar os participantes dos lotes
    fontePropostaLotes = Dados.compras.v1.processosAdministrativos.participantes.itens;
    
    filtroPropostaLotes = "processoAdministrativo.id = $idProc and item.loteItem.id.processoAdministrativoLote.id =  $idLote"
    
    dadosPropostaLotes = fontePropostaLotes.busca(criterio: filtroPropostaLotes, ordenacao: "participante.fornecedor.pessoa.nome asc", campos: "marca, participante(id,fornecedor(pessoa(nome)),representanteLegal,situacaoDocumentacaoType), valorTotal,valorUnitarioPercentual")
     
    
    // PERCORRER DOS FORNECEDORES
    for (itemPropostaLotes in dadosPropostaLotes) {
      kForn = [fornecedor: itemPropostaLotes.participante.fornecedor.pessoa.nome]
      
      
      
      if (!mapaLotes[kLote].mapaFornecedores[kForn]) {
        
        marca = null
        if (pMarca == "SIM" && itemPropostaLotes.marca) {
          marca = itemPropostaLotes.marca
        }
        
        mapaLotes[kLote].mapaFornecedores[kForn] = [
          nomePartLotes: "Padrao",
          credenciadoLotes: "Padrao",
          valorIncicialLotes: 0,
          valorFinalLotes: 0,
          marca: marca
        ]
      }
      
      mapaLotes[kLote].mapaFornecedores[kForn].put('nomePartLotes', itemPropostaLotes.participante.fornecedor.pessoa.nome)
      mapaLotes[kLote].mapaFornecedores[kForn].put('valorFinalLotes', mapaLotes[kLote].mapaFornecedores[kForn].valorFinalLotes + (itemPropostaLotes.valorTotal ?: 0.0))
      
      
      participanteId = itemPropostaLotes.participante.id ?: 0
      
      criterioLoteLances = "participante.id = $participanteId and processoAdministrativo.id = $idProc and lote.numeroLote = $numLote";
      
      credenciadoLotes = ""
      if (itemPropostaLotes.participante.situacaoDocumentacaoType == "I") {
        credenciadoLotes = "Não"
      } else if (itemPropostaLotes.participante.representanteLegal == true) {
        credenciadoLotes = "Sim"
      } else if (credenciadoLotes == "") {
        credenciadoLotes = "Sem representante"
      } else {
        "Não"
      }
      
      mapaLotes[kLote].mapaFornecedores[kForn].put('credenciadoLotes', credenciadoLotes)
      
      //Busca para pegar o primeiro valor da rodada
      HistoricoLancesPregaoLotes = Dados.compras.v1.historicoLancesPregao.busca(criterio: criterioLoteLances, campos: "rodadaLancePregao(id,numeroRodada),valorUnitarioPercentual");
      valorInicialProposta = 0.0;
      
      for (lotesLances in HistoricoLancesPregaoLotes) {
        //imprimir lotesLances
        if (lotesLances.rodadaLancePregao.numeroRodada == nulo || lotesLances.rodadaLancePregao.numeroRodada == 0) {
          valorInicialProposta = lotesLances.valorUnitarioPercentual;
          //Dados dos participantes da licitação e valor inicial da proposta
          
          mapaLotes[kLote].mapaFornecedores[kForn].put('valorIncicialLotes', valorInicialProposta);
          
          continue;
        }
      }
    }
    
    fonteHistoricoLancesPregao = Dados.compras.v1.historicoLancesPregao;
    criterioLances = "lote.numeroLote = $numLote and processoAdministrativo.id = $processoAdministrativoId";
    dadosHistoricoLancesPregao = fonteHistoricoLancesPregao.busca(criterio: criterioLances, campos: "valorUnitarioPercentual,valorNegociacao,rodadaLancePregao(numeroRodada,lote(precoMaximo)), situacaoHistorico,propostaParticipanteClassificacao(participante(fornecedor(pessoa(nome))))")
    
    //PERCORRER DOS LANCES
    for (loteHistoricoLancesPregao in dadosHistoricoLancesPregao) {     
      kLancesLotes = [numeroRodada : loteHistoricoLancesPregao.rodadaLancePregao.numeroRodada, nomePartLances : loteHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome];
      
      if (!mapaLotes[kLote].mapaLancesLotes[kLancesLotes]) {
        mapaLotes[kLote].mapaLancesLotes[kLancesLotes] = [
          numeroRodada : loteHistoricoLancesPregao.rodadaLancePregao.numeroRodada ?: 0,
          nomePartLances : loteHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome ?: "",
          valorLance : loteHistoricoLancesPregao.valorNegociacao ?: loteHistoricoLancesPregao.valorUnitarioPercentual ?: 0.0,
          situacaoHistorico : loteHistoricoLancesPregao.situacaoHistorico ?: "",
          idLance: loteHistoricoLancesPregao.rodadaLancePregao.id ?: 0
        ]
      }
      
      mapVencedorTemporario[kLote] = [
        vencedorMomentaneo: loteHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome,
        valorMomentaneo: loteHistoricoLancesPregao.valorUnitarioPercentual,
        valorNegociado: loteHistoricoLancesPregao.valorNegociacao
      ]
      
    }

    fonteClassificacao = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
    criterioClassifica = "situacao = 'VENCEU' and processoAdministrativo.id = $idProc and lote.id =  $idLote";
    camposClassifica = "participante.id";
    dadosClassifica = fonteClassificacao.busca(criterio: criterioClassifica, campos: camposClassifica)
    
    //PERCORRER O VENCEDOR DO LOTE
    for (classificacao in dadosClassifica) {
      idPart = classificacao.participante.id
      
      fonteVencedor = Dados.compras.v1.processosAdministrativos.participantes.itens;
      criterioVencedor = "participante.id = $idPart and processoAdministrativo.id = $idProc and item.loteItem.id.processoAdministrativoLote.id =  $idLote";
      
      campoVencedor = "participanteClassificacao.situacao, participante(id,fornecedor(pessoa(nome)),representanteLegal), valorTotal,valorUnitarioPercentual, item(loteItem(id(processoAdministrativoLote(numeroLote))))"
      
      dadosVencedor = fonteVencedor.busca(criterio: criterioVencedor, campos: campoVencedor)
      
      for (vencLote in dadosVencedor) {        
        mapaLotes[kLote].put('vencedor', vencLote.participante.fornecedor.pessoa.nome)
        mapaLotes[kLote].put('valorTotal', mapaLotes[kLote].valorTotal + (vencLote.valorTotal))
      }
      
    }
  }
  
  mapaLotes = mapaLotes.sort{ it.key.numLote }
  
  // CONVERSÃO DE MAPA PARA LISTA
  mapaLotes.each{
    keyLote, valueLote ->
    
    listaLotes << [
      numLote: keyLote.numLote,
      listaItens: [],
      listaFornecedores: [],
      listaLances: [],
      vencedor: valueLote.vencedor ? valueLote.vencedor : mapVencedorTemporario[keyLote]?.vencedorMomentaneo ?: '',
      valorTotal: (mapVencedorTemporario[keyLote] && mapVencedorTemporario[keyLote].valorNegociado != 0) ? mapVencedorTemporario[keyLote].valorNegociado : valueLote.valorTotal != 0 ? valueLote.valorTotal : mapVencedorTemporario[keyLote]?.valorMomentaneo ?: 0.0,
      status: valueLote.status
    ]
    
    valueLote.mapaItens.each{
      keyItem, valueItem ->
      listaLotes[cLote].listaItens << [
        numeroItem: valueItem.numeroItem,
        descMaterial: valueItem.descMaterial,
        descEspecificacao: valueItem.descEspecificacao
      ]
    }
    
    valueLote.mapaFornecedores.each{
      keyForn, valueForn ->
      listaLotes[cLote].listaFornecedores << [
        nomePartLotes: valueForn.nomePartLotes,
        credenciadoLotes: valueForn.credenciadoLotes,
        valorIncicialLotes: valueForn.valorIncicialLotes,
        valorFinalLotes: valueForn.valorFinalLotes,
        marca: valueForn.marca
      ]
    }
    
    valueLote.mapaLancesLotes.each{
      kLancesLotes, valueLancesLotes ->
      listaLotes[cLote].listaLances << [
        numeroRodada: valueLancesLotes.numeroRodada,
        nomePartLances: valueLancesLotes.nomePartLances,
        valorLance: valueLancesLotes.valorLance,
        situacaoHistorico: valueLancesLotes.situacaoHistorico
      ]
    }
    cLote++;
  }
  
}//fim do lote

//PROCESSO GLOBAL
else {  
  
  fonteGlobal = Dados.compras.v1.processosAdministrativos.itens;
  
  filtroGlobal = "configuracao.processoAdministrativo.id = $p_processoAno and entidade.id = $p_entidadeId"
  
  dadosGlobal = fonteGlobal.busca(criterio: filtroGlobal, campos: "id, status, materialEspecificacao(descricao), material(descricao), numero,configuracao.processoAdministrativo.formaJulgamento.tipoJulgamento")
  
  for (itemGlobal in dadosGlobal.sort{a, b -> a.numero <=> b.numero}) {
    
    if (itemGlobal.status in ['DESERTO', 'FRACASSADO']) {
      status = itemGlobal.status
    }
    
    idItem = itemGlobal.id ?: 0
    numeroItem = itemGlobal.numero ?: 0
    
    // Mapa dos Itens
    listaGlobal << [
      numeroItem : itemGlobal.numero ?: 0,
      descMaterial : itemGlobal.material.descricao ?: "",
      descEspecificacao : itemGlobal.materialEspecificacao.descricao ?: ""
    ];
  }
  
  //PARTICIPANTES GLOBAL
  fontePartGlobal = Dados.compras.v1.processosAdministrativoGlobal.participantes.itens;
  filtroPartGlobal = "processoAdministrativo.id = $idProc";
  
  
  dadosPropostaGlobal = fontePartGlobal.busca(criterio: filtroPartGlobal, ordenacao: "participante.fornecedor.pessoa.nome asc", campos: "marca, participante(id,fornecedor(pessoa(nome)),representanteLegal,situacaoDocumentacaoType), valorTotal")
  
  for (itemPropostaGlobal in dadosPropostaGlobal) {
    
    participanteId = itemPropostaGlobal.participante.id ?: 0
    
    criterioGlobalLances = "participante.id = $participanteId";
    
    credenciadoGlobal = ""
    if (itemPropostaGlobal.participante.situacaoDocumentacaoType == "I") {
      credenciadoGlobal = "Não"
    } else if (itemPropostaGlobal.participante.representanteLegal == true) {
      credenciadoGlobal = "Sim"
    } else if (credenciadoGlobal == "") {
      credenciadoGlobal = "Sem representante"
    } else {
      "Não"
    }
    
    //Busca para pegar o primeiro valor da rodada
    HistoricoLancesPregaoGlobal = Dados.compras.v1.historicoLancesPregao.busca(criterio: criterioGlobalLances, campos: "rodadaLancePregao(numeroRodada),valorUnitarioPercentual");
    valorInicialProposta = 0.0;
    
    for (globalLances in HistoricoLancesPregaoGlobal) {
      if (globalLances.rodadaLancePregao.numeroRodada == nulo || globalLances.rodadaLancePregao.numeroRodada == 0) {
        valorInicialProposta = globalLances.valorUnitarioPercentual;
        
        kPartGlobal = [participante: itemPropostaGlobal.participante.fornecedor.pessoa.nome]
        
        
        //Dados dos participantes da licitação e valor inicial da proposta
        if (!mapaGlobalPart[kPartGlobal]) {
          
          marca = null
          if (pMarca == "SIM" && itemPropostaGlobal.marca) {
            marca = itemPropostaGlobal.marca
          }
          
          mapaGlobalPart[kPartGlobal] = [
            participante: itemPropostaGlobal.participante.fornecedor.pessoa.nome ?: "",
            credenciadoGlobal: credenciadoGlobal,
            valorInicialGlobal  : valorInicialProposta,
            valorFinalGlobal : 0,
            marca: marca
          ];
        }
        
        mapaGlobalPart[kPartGlobal].put('participante', itemPropostaGlobal.participante.fornecedor.pessoa.nome);
        mapaGlobalPart[kPartGlobal].put('valorFinalGlobal', mapaGlobalPart[kPartGlobal].valorFinalGlobal + (itemPropostaGlobal.valorTotal ?: 0.0));
      }
    }
  }
  
  fonteHistoricoLancesPregao = Dados.compras.v1.historicoLancesPregao;
  criterioLances = "processoAdministrativo.id = $processoAdministrativoId";
  dadosHistoricoLancesPregao = fonteHistoricoLancesPregao.busca(criterio: criterioLances, campos: "rodadaLancePregao(numeroRodada), valorUnitarioPercentual, valorNegociacao, situacaoHistorico,propostaParticipanteClassificacao(participante(fornecedor(pessoa(nome))))")
  
  for (itemHistoricoLancesPregao in dadosHistoricoLancesPregao) {
    
    kLancesGlobal = [numeroRodada: itemHistoricoLancesPregao.rodadaLancePregao.numeroRodada, nomePartLances: itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome, valorLance: itemHistoricoLancesPregao.valorUnitarioPercentual]
    
    mapaLancesGlobal[kLancesGlobal] = [
      numeroRodada : itemHistoricoLancesPregao.rodadaLancePregao.numeroRodada ?: 0,
      nomePartLances : itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome ?: "",
      valorLance : itemHistoricoLancesPregao.valorNegociacao ?: itemHistoricoLancesPregao.valorUnitarioPercentual ?: 0.0,
      situacaoHistorico : itemHistoricoLancesPregao.situacaoHistorico ?: ""
    ];
    
    vencedorMomentaneo = itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome
    valorMomentaneo = itemHistoricoLancesPregao.valorUnitarioPercentual
    valorNegociado = itemHistoricoLancesPregao.valorNegociacao
  }
  
  fonteClassificacaoGlobal = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
  criterioClassificaGlobal = "situacao = 'VENCEU' and processoAdministrativo.id = $idProc";
  camposClassificaGlobal = "participante.id";
  dadosClassificaGlobal = fonteClassificacaoGlobal.busca(criterio: criterioClassificaGlobal, campos: camposClassificaGlobal)
  
  // and itemPropostaParticipante.item.id = $idItem
  
  //PERCORRER O VENCEDOR GLOBAL
  for (classificacaoGlobal in dadosClassificaGlobal) {
    idPartItem = classificacaoGlobal.participante.id
    
    fonteVencedorGlobal = Dados.compras.v1.processosAdministrativos.participantes.itens;
    criterioVencedorGlobal = "participante.id = $idPartItem and processoAdministrativo.id = $idProc";
    
    // and item.id = $idItem
    
    campoVencedorGlobal = "participanteClassificacao.situacao, participante(id,fornecedor(pessoa(nome)),representanteLegal), valorTotal,valorUnitarioPercentual";
    dadosVencedorGlobal = fonteVencedorGlobal.busca(criterio: criterioVencedorGlobal, campos: campoVencedorGlobal)
    
    for (vencGlobal in dadosVencedorGlobal) {
      //imprimir "vencGlobal: $vencGlobal"
      
      vencedorGlobal = vencGlobal.participante.fornecedor.pessoa.nome ?: vencedorMomentaneo
      valorTotalGlobal += valorNegociado != 0 ? valorNegociado : vencGlobal.valorTotal ?: valorMomentaneo
    }
    
  }
  
}

// CONVERSÃO DE MAPA PARA LISTA

mapaGlobalPart.each{
  keyPartGlobal, valuePartGlobal ->
  
  listaGlobalFornecedores << [
    participante: valuePartGlobal.participante,
    credenciadoGlobal: valuePartGlobal.credenciadoGlobal,
    valorInicialGlobal: valuePartGlobal.valorInicialGlobal,
    valorFinalGlobal: valuePartGlobal.valorFinalGlobal,
    marca: valuePartGlobal.marca
  ]
}

mapaLancesGlobal.each{
  keyLancesGlobal, valueLancesGlobal ->
  listaLancesGlobal << [
    numeroRodada: valueLancesGlobal.numeroRodada,
    nomePartLances: valueLancesGlobal.nomePartLances,
    valorLance: valueLancesGlobal.valorLance,
    situacaoHistorico: valueLancesGlobal.situacaoHistorico
  ]
  
}


fonteSessoesJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento;

filtroSessoesJulgamento = "numeroSessao = $p_sessao and processoAdministrativo.id = $processoAdministrativoId";
camposSessao = "id, dataHoraAbertura";

dadosSessoesJulgamento = fonteSessoesJulgamento.busca(campos: camposSessao, criterio: filtroSessoesJulgamento)

for (itemSessoesJulgamento in dadosSessoesJulgamento) {
  sessaoJulgamentoId = itemSessoesJulgamento.id;
  dataSessao = itemSessoesJulgamento.dataHoraAbertura.format("dd/MM/yyyy") ?: "";
  horaSessao = itemSessoesJulgamento.dataHoraAbertura.format("HH:mm") ?: "";
  
  /*Membros da sessão de julgamento de habilitação*/
  camposMembrosSessaoJulgamento = "membroComissao(responsavel(pessoa(nome)), atribuicao, id)"
  criterioMembrosSessaoJulgamento = "sessaoJulgamento.entidade.id = $p_entidadeId and sessaoJulgamento.processoAdministrativo.id = $p_processoAno and sessaoJulgamento.id = $sessaoJulgamentoId"
  
  fonteMembrosSessaoJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.membros;
  
  buscaMembrosSessaoJulgamento = fonteMembrosSessaoJulgamento.busca(criterio: criterioMembrosSessaoJulgamento, campos: camposMembrosSessaoJulgamento);
  
  for (membroSessaoJulg in buscaMembrosSessaoJulgamento) {
    
    listaComissao << [
      membroComissaoAtribuicao : membroSessaoJulg.membroComissao.atribuicao ?: "",
      membroComissaoResponsavelPessoaNome : membroSessaoJulg.membroComissao.responsavel.pessoa.nome ?: ""
    ];
  }
  
}

/*Participantes da sessão de julgamento de habilitação*/

camposParticipantesSessaoJulgamento = "representanteLegal, participante(nomeRepresentante,fornecedor(pessoa(nome)))"

//sessaoJulgamento(id),
criterioParticipantesSessaoJulgamento = "sessaoJulgamento.processoAdministrativo.id = $p_processoAno and sessaoJulgamento.numeroSessao = $p_sessao"


fonteParticipantesSessaoJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.participantes;

buscaParticipantesSessaoJulgamento = fonteParticipantesSessaoJulgamento.busca(criterio: criterioParticipantesSessaoJulgamento, campos: camposParticipantesSessaoJulgamento);

for (participantesSessaoJulg in buscaParticipantesSessaoJulgamento) {
  
  listaParticipantes << [
    nomeRepresentante: participantesSessaoJulg.representanteLegal ?: "",
    nomeParticipante: participantesSessaoJulg.participante.fornecedor.pessoa.nome ?: ""
  ];
  
}

if (sessaoJulgamentoId) {
  
  //Observações finais, nro e ano da Ata da sessão
  camposAtas = 'textoAta, nroAta, anoAta';
  filtroAtas = "sessaoJulgamento.id = $sessaoJulgamentoId";
  ordemAtas = 'sequencial desc';
  fonteAtas = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.atas;
  
  if (p_ata) {
    filtroAtas += " and sequencial = $p_ata";
  }
  
  buscaAtas = fonteAtas.busca(campos: camposAtas, criterio: filtroAtas, ordenacao: ordemAtas, primeiro: true);
  obsFinais = buscaAtas?.textoAta ?: '';
  nroAta = buscaAtas?.nroAta?:p_ata;
  anoAta = buscaAtas?.anoAta?:exercProc;
  
  /*if(obsFinais != ''){
  	obsFinais = utilitario.converteHtmlEmTexto(obsFinais);
  }*/
  
  //OUTROS PRESENTES NA SESSÃO
  fonteOutrosPresentes = Dados.compras.v1.sessaoJulgamento.outrosPresentes;
  
  filtroOutrosPresentes = "sessaoJulgamento.id = $sessaoJulgamentoId";
  camposOutrosPresentes = 'responsavel(funcao, pessoa(nome))';
  
  dadosOutrosPresentes = fonteOutrosPresentes.busca(criterio: filtroOutrosPresentes, campos: camposOutrosPresentes);
  
  for (def itemOutrosPresentes : dadosOutrosPresentes) {
    listaOutrosPresentes << [
      funcaoOutrosPresentes: itemOutrosPresentes.responsavel.funcao ?: '',
      nomeOutrosPresentes : itemOutrosPresentes.responsavel.pessoa.nome ?: ''
    ];
  }
  
  //Data para assinatura
  fonteAndamentos = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.andamentos;
  filtroAndamentos = "sessaoJulgamento.id = $sessaoJulgamentoId"
  dataAssinatura = fonteAndamentos.busca(criterio: filtroAndamentos,campos: "dataHoraAndamento", ordenacao: 'dataHoraAndamento desc', primeiro: true).dataHoraAndamento.format('dd/MM/yyyy')?:null;
}

if (tipoJulgamento == "LOTE") {
  fonte.inserirLinha([
    entidadeNome: entidadeNome,
    entidadeCnpj: entidadeCnpj,
    entidadeBairro: entidadeBairro,
    entidadeEndereco: entidadeEndereco,
    entidadeNumero: entidadeNumero,
    entidadeCep: entidadeCep,
    entidadeTelefone: entidadeTelefone,
    entidadeNomeMunicipio: entidadeNomeMunicipio,
    entidadeSigla: entidadeSigla,
    exercProc: exercProc,
    dataProcesso: dataProcesso,
    numProc: numProc,
    objeto: objeto,
    numeroLicitacao: numeroLicitacao,
    dataAberturaEnvelope: dataAberturaEnvelope,
    horaAberturaEnvelope: horaAberturaEnvelope,
    dataSessao: dataSessao,
    horaSessao: horaSessao,
    descModalidade: descModalidade,
    nrAto: nrAto,
    dataCriacao: dataCriacao,
    anoLei: anoLei,
	numeroLei: numeroLei,
	artigoLei: artigoLei,
	incisoLei: incisoLei,
    //dados dos participantes
    listaPartLicit: listaPartLicit,
    //dados do processo por item
    listaProcessoItens: listaProcessoItens,
    listaPartItens: listaPartItens,
    listaLancesItem: listaLancesItem,
    //dados do processo por lote
    listaLotes: listaLotes,
    listaItens: listaItens,
    listaFornecedores: listaFornecedores,
    listaLances: listaLances,
    tipoJulg: tipoJulg,
    listaGlobal: listaGlobal,
    listaGlobalFornecedores: listaGlobalFornecedores,
    vencedorGlobal: vencedorGlobal,
    valorTotalGlobal: valorTotalGlobal,
    listaLancesGlobal: listaLancesGlobal,
    listaComissao: listaComissao,
    listaParticipantes: listaParticipantes,
    listaOutrosPresentes: listaOutrosPresentes,
    observacoesFinais: obsFinais,
    nroAta: nroAta,
    anoAta: anoAta,
    dataAssinatura: dataAssinatura
  ]);
}


if (tipoJulgamento == "GLOBAL") {
 
  fonte.inserirLinha([
    entidadeNome: entidadeNome,
    entidadeCnpj: entidadeCnpj,
    entidadeBairro: entidadeBairro,
    entidadeEndereco: entidadeEndereco,
    entidadeNumero: entidadeNumero,
    entidadeCep: entidadeCep,
    entidadeTelefone: entidadeTelefone,
    entidadeNomeMunicipio: entidadeNomeMunicipio,
    entidadeSigla: entidadeSigla,
    exercProc: exercProc,
    dataProcesso: dataProcesso,
    numProc: numProc,
    objeto: objeto,
    numeroLicitacao: numeroLicitacao,
    dataAberturaEnvelope: dataAberturaEnvelope,
    horaAberturaEnvelope: horaAberturaEnvelope,
    dataSessao: dataSessao,
    horaSessao: horaSessao,
    descModalidade: descModalidade,
    nrAto: nrAto,
    dataCriacao: dataCriacao,
    anoLei: anoLei,
	numeroLei: numeroLei,
	artigoLei: artigoLei,
	incisoLei: incisoLei,
    //dados dos participantes
    listaPartLicit: listaPartLicit,
    //dados do processo por item
    listaProcessoItens: listaProcessoItens,
    listaPartItens: listaPartItens,
    listaLancesItem: listaLancesItem,
    //dados do processo por lote
    listaLotes: listaLotes,
    listaItens: listaItens,
    listaFornecedores: listaFornecedores,
    listaLances: listaLances,
    tipoJulg: tipoJulg,
    listaGlobal: listaGlobal,
    listaGlobalFornecedores: listaGlobalFornecedores,
    vencedorGlobal: vencedorGlobal,
    valorTotalGlobal: valorTotalGlobal,
    listaLancesGlobal: listaLancesGlobal,
    listaComissao: listaComissao,
    listaParticipantes: listaParticipantes,
    listaOutrosPresentes: listaOutrosPresentes,
    observacoesFinais: obsFinais,
    nroAta: nroAta,
    anoAta: anoAta,
    dataAssinatura: dataAssinatura,
    status: status,
  ]);
  
}


if (tipoJulgamento == "ITEM") {
  fonte.inserirLinha([
    entidadeNome: entidadeNome,
    entidadeCnpj: entidadeCnpj,
    entidadeBairro: entidadeBairro,
    entidadeEndereco: entidadeEndereco,
    entidadeNumero: entidadeNumero,
    entidadeCep: entidadeCep,
    entidadeTelefone: entidadeTelefone,
    entidadeNomeMunicipio: entidadeNomeMunicipio,
    entidadeSigla: entidadeSigla,
    exercProc: exercProc,
    dataProcesso: dataProcesso,
    numProc: numProc,
    objeto: objeto,
    numeroLicitacao: numeroLicitacao,
    dataAberturaEnvelope: dataAberturaEnvelope,
    horaAberturaEnvelope: horaAberturaEnvelope,
    dataSessao: dataSessao,
    horaSessao: horaSessao,
    descModalidade: descModalidade,
    nrAto: nrAto,
    dataCriacao: dataCriacao,
    anoLei: anoLei,
	numeroLei: numeroLei,
	artigoLei: artigoLei,
	incisoLei: incisoLei,
    //dados dos participantes
    listaPartLicit: listaPartLicit,
    //dados do processo por item
    listaProcessoItens: listaProcessoItens,
    listaPartItens: listaPartItens,
    listaLancesItem: listaLancesItem,
    //dados do processo por lote
    listaLotes: listaLotes,
    listaItens: listaItens,
    listaFornecedores: listaFornecedores,
    listaLances: listaLances,
    tipoJulg: tipoJulg,
    listaGlobal: listaGlobal,
    vencedorGlobal: vencedorGlobal,
    valorTotalGlobal: valorTotalGlobal,
    listaLancesGlobal: listaLancesGlobal,
    listaComissao: listaComissao,
    listaParticipantes: listaParticipantes,
    listaOutrosPresentes: listaOutrosPresentes,
    observacoesFinais: obsFinais,
    nroAta: nroAta,
    anoAta: anoAta,
    dataAssinatura: dataAssinatura
  ]);
}

return fonte
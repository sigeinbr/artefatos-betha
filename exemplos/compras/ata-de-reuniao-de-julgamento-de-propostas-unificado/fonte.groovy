/*Ata da Reunião de Julgamento (por item, por lote, global)*/
esquema = [
  entidadeNome: Esquema.caracter,
  entidadeCnpj: Esquema.caracter,
  entidadeBairro: Esquema.caracter,
  entidadeEndereco: Esquema.caracter,
  entidadeNumero: Esquema.caracter,
  entidadeCep: Esquema.caracter,
  entidadeTelefone: Esquema.caracter,
  entidadeNomeMunicipio: Esquema.caracter,
  exercProc: Esquema.inteiro,
  numProc: Esquema.inteiro,
  objeto: Esquema.caracter,
  numeroLicitacao: Esquema.inteiro,
  
  dataAberturaEnvelope: Esquema.caracter,
  horaAberturaEnvelope: Esquema.caracter,
  
  descModalidade: Esquema.caracter,
  
  nomeFornec: Esquema.caracter,
  descMaterial: Esquema.caracter,
  descEspecificacao: Esquema.caracter,
  numeroItem: Esquema.inteiro,
  numLote: Esquema.inteiro,
  quantidadeItem: Esquema.numero,
  medidaItem: Esquema.caracter,
  marca: Esquema.caracter,
  valorUnitario: Esquema.numero,
  valorTotal: Esquema.numero,
  textoAta: Esquema.caracter,
  dataProcesso: Esquema.caracter,
  dataAbertura: Esquema.caracter,
  idproc : Esquema.inteiro,
  totalGeral: Esquema.numero,
  nrAto: Esquema.caracter,
  dataCriacao: Esquema.caracter,
  nrosAnoAtas: Esquema.caracter,
  percentual: Esquema.caracter,
  
  listaComissao: Esquema.lista(Esquema.objeto([    
    membroComissaoAtribuicao: Esquema.caracter,
    membroComissaoResponsavelPessoaNome: Esquema.caracter    
  ])),
  
  listaParticipantes: Esquema.lista(Esquema.objeto([    
    nomeRepresentante: Esquema.caracter,
    nomeParticipante: Esquema.caracter    
  ]))  
];

fonte = Dados.dinamico.v2.novo(esquema);

p_entidadeId = parametros.p_entidadeId?.selecionado?.valor?:nulo;
p_processoAno    = parametros.p_processoAno.selecionado?.valor?:nulo;
p_ata = parametros.p_ata.valor?:nulo;
p_especificacao  = parametros.p_especificacao.selecionado?.valor?:'nao';
p_sessao = parametros.p_sessao.valor?:nulo;
id  = parametros.id.valor?:nulo;
pAplicarPercentual = parametros.pAplicarPercentual.selecionado?.valor?:nulo;
  
percentual = 'NAO';
idProcesso = p_processoAno?:0;
exercProc = 0;

if (id) {
  filtroSessoesJulgamento = "id = $id"
  fonteSessoesJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento;
  sessaoJulgamento = fonteSessoesJulgamento.busca(campos: "processoAdministrativo(id, entidade(id), numeroProcesso, parametroExercicio(exercicio)), numeroSessao", 
                                                  primeiro: true,
                                                  criterio: filtroSessoesJulgamento);
  
  
  p_entidadeId = sessaoJulgamento.processoAdministrativo.entidade.id;  
  idProcesso = sessaoJulgamento.processoAdministrativo.id;
  p_sessao = sessaoJulgamento.numeroSessao;
} else {
  if (!p_entidadeId) {
    suspender('O parâmetro entidade é obrigatório');
  }
  
  if (!p_processoAno) {
    suspender('O parâmetro Processo / Ano é obrigatório');
  }
  
  if (!p_sessao) {
    suspender('O parâmetro Número da Sessão de Julgamento é obrigatório');
  }
}

totalGeral = 0

if(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 
}

/*começa aqui os itens/lotes/global*/
listaItLotesVencedores = []

fonteItens = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;

filtroItens = [ "situacao in ('VENCEU','CREDENCIADO','CLASSIFICADO_LANCE') and processoAdministrativo.id = $idProcesso"];

// Configura o parâmetro opcional
if(p_entidadeId) {
  filtroItens << "entidade.id = $p_entidadeId";
}

filtroProcessoItens = filtroItens.join(' and ');
mapLances = [:]

camposItens = 'situacao, percentualPropostoDecimal, percentualProposto, processoAdministrativo(id,dataProcesso, numeroProcesso, objeto, formaJulgamento(tipoJulgamento, formaEspecial),entidade(id,nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),parametroExercicio(exercicio),formaContratacao(modalidade(descricao), numeroSequencial, dataAberturaEnvelope)),itemPropostaParticipante(item(numero,configuracao(material(descricao,unidadeMedida(simbolo)),materialEspecificacao(descricao))),quantidade,valorUnitarioPercentual, valorTotal,marca),lote(numeroLote,id),participante(id,fornecedor(pessoa(id,nome),situacao))';
dadosItens = fonteItens.busca(criterio: filtroProcessoItens, campos: camposItens, ordenacao: "processoAdministrativo.numeroProcesso");

for(def itemItens in dadosItens){
  
  //imprimir 'itemItens: ' + itemItens
  
  idLote = itemItens.lote.id
  idFornec = itemItens.participante.fornecedor.pessoa.id
  tipoJulgamento = itemItens.processoAdministrativo.formaJulgamento.tipoJulgamento
  formaEspecial = itemItens.processoAdministrativo.formaJulgamento.formaEspecial;
  
  //Váriaves comuns em
  numLote = itemItens.lote.numeroLote?:0;
  descModalidade = itemItens.processoAdministrativo.formaContratacao.modalidade.descricao?:"";
  numeroLicitacao = itemItens.processoAdministrativo.formaContratacao.numeroSequencial?:0;
  numProc = itemItens.processoAdministrativo.numeroProcesso?:"";
  exercProc = itemItens.processoAdministrativo.parametroExercicio.exercicio?:0;
  objeto = itemItens.processoAdministrativo.objeto?:"";
  entidadeNome = itemItens.processoAdministrativo.entidade.nome?:"";
  entidadeCnpj = itemItens.processoAdministrativo.entidade.cnpj?:"";
  entidadeTelefone = itemItens.processoAdministrativo.entidade.telefone?:"";
  entidadeEndereco = itemItens.processoAdministrativo.entidade.endereco?:"";
  entidadeNumero = itemItens.processoAdministrativo.entidade.numero?:"";
  entidadeBairro = itemItens.processoAdministrativo.entidade.bairro?:"";
  entidadeCep = itemItens.processoAdministrativo.entidade.cep?:"";
  entidadeNomeMunicipio = itemItens.processoAdministrativo.entidade.nomeMunicipio?:"";
  nomeFornec = itemItens.participante.fornecedor.pessoa.nome?:"";
  idPartic = itemItens.participante.id?:0;
  dataProcesso = itemItens.processoAdministrativo.dataProcesso.format("dd/MM/yyyy")?:"";
  valorUnitario= itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0;
  valorTotal= itemItens.itemPropostaParticipante.valorTotal?:0.0;
  percentualProposto = itemItens.percentualPropostoDecimal;
  idProc = itemItens.processoAdministrativo.id?:0;
  
  if (formaEspecial in ['MAIOR_DESCONTO_ITEM','MAIOR_DESCONTO_TABELA','MENOR_ADICIONAL_TABELA','MENOR_TAXA_ADMINISTRATIVA']){
    percentual = 'SIM';
  }  
  
  if(tipoJulgamento == 'ITEM'){
    //idLote == 0
    //Quando é por item
    
    numItemAtual = itemItens.itemPropostaParticipante.item.numero
    
    valorUnitario = itemItens.itemPropostaParticipante.valorUnitarioPercentual ?: 0.0
    valorTotal = itemItens.itemPropostaParticipante.valorTotal ?: 0.0
    quantidadeAtual = itemItens.itemPropostaParticipante.quantidade ?: 0.0
    
    fonteEncerramentoPregao = Dados.compras.v1.encerramentoPregao;
    criterioEncerramento = "item.numero = $numItemAtual and processoAdministrativo.id = $idProc";
    dadosEncerramentoPregao = fonteEncerramentoPregao.busca(criterio: criterioEncerramento, 
                                                            campos: "valorNegociacao, valorNovaProposta, participante(id)");
    
    valorFinal = null
    for (itemEncerramento in dadosEncerramentoPregao) {
      if (itemEncerramento.participante.id == idPartic) {
        valorFinal = itemEncerramento.valorNegociacao ?: itemEncerramento.valorNovaProposta ?: null
      }
    }
    
    if (valorFinal) {
      valorUnitario = valorFinal
      valorTotal = quantidadeAtual * valorFinal
    } else {
      mapLances = [:]  // zera a cada item para não herdar lance do item anterior
      
      fonteHistoricoLancesPregao = Dados.compras.v1.historicoLancesPregao;
      criterioLances = "item.numero = $numItemAtual and processoAdministrativo.id = $idProc";
      dadosHistoricoLancesPregao = fonteHistoricoLancesPregao.busca(criterio: criterioLances, campos: "rodadaLancePregao(numeroRodada), quantidade, valorUnitarioPercentual, valorNegociacao, situacaoHistorico,propostaParticipanteClassificacao(participante(id, fornecedor(pessoa(nome))))")
      
      for (itemHistoricoLancesPregao in dadosHistoricoLancesPregao) {
        
        chaveLances = [
          //numeroRodada: itemHistoricoLancesPregao.rodadaLancePregao.numeroRodada, 
          nomePartLances: itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome, 
        ]
        
        mapLances[chaveLances] = [
          rodada: itemHistoricoLancesPregao.rodadaLancePregao.numeroRodada ?: 0,
          idParticipante: itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.id ?: 0,
          valor: itemHistoricoLancesPregao.valorNegociacao ?: itemHistoricoLancesPregao.valorUnitarioPercentual ?: 0.0,
          valorTotal: itemHistoricoLancesPregao.quantidade * (itemHistoricoLancesPregao.valorNegociacao ?: itemHistoricoLancesPregao.valorUnitarioPercentual ?: 0.0),
          situacao: itemHistoricoLancesPregao.situacaoHistorico ?: ""
        ];
        
      }
      
      if(!mapLances.isEmpty()){
        // Busca valores do lance do participante, removido continue para incluir itens com DECLINOU
        def valoresParticipante = mapLances.findAll{it.value.idParticipante == idPartic}
        if(valoresParticipante){
          valorUnitario = valoresParticipante.collect{it.value.valor}[0]
          valorTotal = valoresParticipante.collect{it.value.valorTotal}[0]
        }
      }
    }
    
    if(pAplicarPercentual && pAplicarPercentual.equals("S")){
      if(formaEspecial in ['MAIOR_DESCONTO_ITEM','MAIOR_DESCONTO_TABELA']){
        valorTotal = (((1 - valorUnitario/100)) * valorTotal);
        //valorUnitario = percentualProposto;
      } else if(formaEspecial in ['MENOR_ADICIONAL_TABELA','MENOR_TAXA_ADMINISTRATIVA']){
        valorTotal = ((1 + (valorUnitario/100)) * valorTotal);
        //valorUnitario = percentualProposto;
      }
    }
    
    totalGeral += valorTotal
    
    listaItLotesVencedores << [
      numLote: numLote,
      descModalidade: descModalidade,
      numeroLicitacao: numeroLicitacao,       
      numProc: numProc,
      exercProc: exercProc,
      objeto: objeto,
      entidadeNome: entidadeNome,
      entidadeCnpj: entidadeCnpj,
      entidadeTelefone: entidadeTelefone,
      entidadeEndereco: entidadeEndereco,
      entidadeNumero: entidadeNumero,
      entidadeBairro: entidadeBairro,
      entidadeCep: entidadeCep,
      entidadeNomeMunicipio: entidadeNomeMunicipio,
      nomeFornec: nomeFornec,
      descMaterial: itemItens.itemPropostaParticipante.item.configuracao.material.descricao?:"",
      descEspecificacao: itemItens.itemPropostaParticipante.item.configuracao.materialEspecificacao.descricao?:"",
      numeroItem: itemItens.itemPropostaParticipante.item.numero?:0,
      quantidadeItem: itemItens.itemPropostaParticipante.quantidade?:0.0,
      medidaItem: itemItens.itemPropostaParticipante.item.configuracao.material.unidadeMedida.simbolo?:"",
      marca: itemItens.itemPropostaParticipante.marca?:"",
      valorUnitario: valorUnitario,
      valorTotal: valorTotal
    ]
    
  } else if (tipoJulgamento == 'LOTE'){
    
    //Quando é por LOTE bate na fonte de itens do participante
    
    fonteParticItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
    
    //filtroParticItens = "participanteClassificacao.lote.numeroLote = $numLote and processoAdministrativo.id = $idProc"
    filtroParticItens = "processoAdministrativo.id = $idProc and participante.fornecedor.id = $idFornec"
    camposParticItens = 'quantidade,valorUnitarioPercentual, valorTotal,marca,processoAdministrativo(numeroProcesso,dataProcesso,formaContratacao(numeroSequencial, dataAberturaEnvelope, modalidade(descricao)),parametroExercicio(exercicio), entidade(nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),objeto),item(material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao), numero, loteItem(id(processoAdministrativoLote(numeroLote)))), participante(fornecedor(pessoa(nome))),participanteClassificacao(situacao)'; 
    
    dadosParticItens = fonteParticItens.busca(criterio: filtroParticItens, campos: camposParticItens, ordenacao: "processoAdministrativo.numeroProcesso");    
    
    for(def itemParticItens in dadosParticItens){
      
      descMaterial = itemParticItens.item.material.descricao;
      valorTotal = itemParticItens.valorTotal?:0.0;
      valorUnitario = itemParticItens.valorUnitarioPercentual?:0.0;
      
      if(pAplicarPercentual && pAplicarPercentual.equals("S")){
        if(formaEspecial in ['MAIOR_DESCONTO_ITEM','MAIOR_DESCONTO_TABELA']){
          valorTotal = (((1 - percentualProposto/100)) * valorTotal);
          valorUnitario = percentualProposto;
        } else if(formaEspecial in ['MENOR_ADICIONAL_TABELA','MENOR_TAXA_ADMINISTRATIVA']){
          valorTotal = ((1 + (percentualProposto/100)) * valorTotal);
          valorUnitario = percentualProposto;
        }
      }
      
      if(itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote == numLote){
        
        /*fonteHistoricoLancesPregao = Dados.compras.v1.historicoLancesPregao;
criterioLances = "lote.numeroLote = $numLote and processoAdministrativo.id = $idProc";
dadosHistoricoLancesPregao = fonteHistoricoLancesPregao.busca(criterio: criterioLances, campos: "rodadaLancePregao(numeroRodada), quantidade, valorUnitarioPercentual, valorNegociacao, situacaoHistorico,propostaParticipanteClassificacao(participante(id, fornecedor(pessoa(nome))))")

for (itemHistoricoLancesPregao in dadosHistoricoLancesPregao) {

chaveLances = [
//numeroRodada: itemHistoricoLancesPregao.rodadaLancePregao.numeroRodada, 
nomePartLances: itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome, 
]

mapLances[chaveLances] = [
rodada: itemHistoricoLancesPregao.rodadaLancePregao.numeroRodada ?: 0,
idParticipante: itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.id ?: 0,
valor: itemHistoricoLancesPregao.valorNegociacao ?: itemHistoricoLancesPregao.valorUnitarioPercentual ?: 0.0,
valorTotal: itemHistoricoLancesPregao.quantidade * (itemHistoricoLancesPregao.valorNegociacao ?: itemHistoricoLancesPregao.valorUnitarioPercentual ?: 0.0),
situacao: itemHistoricoLancesPregao.situacaoHistorico ?: ""
];

}

valorUnitario = itemItens.itemPropostaParticipante.valorUnitarioPercentual ?: 0.0
valorTotal = itemItens.itemPropostaParticipante.valorTotal ?: 0.0

if(!mapLances.isEmpty()){
if(mapLances.findAll{it.value.idParticipante == idPartic && it.value.situacao.equals("DECLINOU")}){
continue
}

valorUnitario = mapLances.findAll{it.value.idParticipante == idPartic}.collect{it.value.valor}[0]
valorTotal = mapLances.findAll{it.value.idParticipante == idPartic}.collect{it.value.valorTotal}[0]
}*/
        
        totalGeral += valorTotal
        
        listaItLotesVencedores << [
          descModalidade: descModalidade?:"",
          numeroLicitacao: numeroLicitacao?:0,
          numProc: numProc?:0,
          exercProc: exercProc?:0,
          objeto: objeto?:"",
          entidadeNome: entidadeNome?:"",
          entidadeCnpj: entidadeCnpj?:"",
          entidadeTelefone: entidadeTelefone?:"",
          entidadeEndereco: entidadeEndereco?:"",
          entidadeNumero: entidadeNumero?:"",
          entidadeBairro: entidadeBairro?:"",
          entidadeCep: entidadeCep?:"",
          entidadeNomeMunicipio: entidadeNomeMunicipio?:"",
          nomeFornec: nomeFornec?:"",
          descMaterial: itemParticItens.item.material.descricao?:"",
          descEspecificacao: itemParticItens.item.materialEspecificacao.descricao?:"",
          numeroItem: itemParticItens.item.numero?:0,
          quantidadeItem: itemParticItens.quantidade?:0.0,
          medidaItem: itemParticItens.item.material.unidadeMedida.simbolo?:"",
          marca: itemParticItens.marca?:"",
          valorUnitario: valorUnitario,
          valorTotal: valorTotal,
          numLote: itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote?:0,
          dataProcesso:itemParticItens.processoAdministrativo.dataProcesso.format("dd/MM/yyyy")?:"" ];
      }
    }    
  } else {
    
    //Aqui busca a forma de julgamento global
    fonteGlobal = Dados.compras.v1.processosAdministrativos.itens;
    
    filtroGlobal = "configuracao.processoAdministrativo.id = $idProc"
    
    dadosGlobal = fonteGlobal.busca(criterio: filtroGlobal, campos: "configuracao(quantidade,valorTotal,valorUnitario), material(descricao, unidadeMedida(simbolo)),materialEspecificacao(descricao),numero")
    
    for(def fonteGlobal in dadosGlobal){
      fontePropostaGlobal = Dados.compras.v1.processosAdministrativos.participantes.itens;
      
      filtroPropostaGlobal = "processoAdministrativo.id = $idProc and participante.fornecedor.id = $idFornec and item.numero = $fonteGlobal.numero"
      
      dadosPropostaGlobal = fontePropostaGlobal.busca(criterio: filtroPropostaGlobal, campos: "quantidade,valorUnitarioPercentual, valorTotal,marca", primeiro: true)
      
      valorUnitario = dadosPropostaGlobal.valorUnitarioPercentual?:0.0
      valorTotal = dadosPropostaGlobal.valorTotal?:0.0
      
      if(pAplicarPercentual && pAplicarPercentual.equals("S")){
        if(formaEspecial in ['MAIOR_DESCONTO_ITEM','MAIOR_DESCONTO_TABELA']){
          valorTotal = (((1 - valorUnitario/100)) * valorTotal);
          //valorUnitario = percentualProposto;
        } else if(formaEspecial in ['MENOR_ADICIONAL_TABELA','MENOR_TAXA_ADMINISTRATIVA']){
          valorTotal = ((1 + (valorUnitario/100)) * valorTotal);
          //valorUnitario = percentualProposto;
        }
      }

      totalGeral += dadosPropostaGlobal.valorTotal?:0.0
      listaItLotesVencedores << [
        descModalidade: descModalidade?:"",
        numeroLicitacao: numeroLicitacao?:0,
        numProc: numProc?:0,
        exercProc: exercProc?:0,
        objeto: objeto?:"",
        entidadeNome: entidadeNome?:"",
        entidadeCnpj: entidadeCnpj?:"",
        entidadeTelefone: entidadeTelefone?:"",
        entidadeEndereco: entidadeEndereco?:"",
        entidadeNumero: entidadeNumero?:"",
        entidadeBairro: entidadeBairro?:"",
        entidadeCep: entidadeCep?:"",
        entidadeNomeMunicipio: entidadeNomeMunicipio?:"",
        nomeFornec: nomeFornec?:"",
        descMaterial: fonteGlobal.material.descricao?:"",
        descEspecificacao: fonteGlobal.materialEspecificacao.descricao?:"",
        numeroItem: fonteGlobal.numero?:0,
        quantidadeItem: dadosPropostaGlobal.quantidade?:0.0,
        medidaItem: fonteGlobal.material.unidadeMedida.simbolo?:"",
        marca: dadosPropostaGlobal.marca?:"",
        valorUnitario: dadosPropostaGlobal.valorUnitarioPercentual?:0.0,
        valorTotal: dadosPropostaGlobal.valorTotal?:0.0,
        numLote: 0,
        dataProcesso: dataProcesso
      ];
    }    
  }
}

//Início da busca pelo ato da comissão
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;

filtroProcessosAdministrativos = "id = $idProcesso and entidade.id = $p_entidadeId"

dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos,campos: "id, entidade(id)")

for(def itemProcessosAdministrativos in dadosProcessosAdministrativos){
  
  idProcesso = itemProcessosAdministrativos.id
  
  fonteFormasContratacao = Dados.compras.v1.processosAdministrativos.formasContratacao;
  
  filtroFormasContratacao = "id = $idProcesso and entidade.id = $p_entidadeId"
  
  dadosFormasContratacao = fonteFormasContratacao.busca(criterio: filtroFormasContratacao,campos: "membroComissao(comissaoLicitacao(ato(numeroAto, dataCriacao)))")
  
  nrAto = ""
  dataCriacao = ""
  
  for(def itemFormasContratacao in dadosFormasContratacao){
    nrAto = itemFormasContratacao.membroComissao.comissaoLicitacao.ato.numeroAto?:"";
    dataCriacao = itemFormasContratacao.membroComissao.comissaoLicitacao.ato.dataCriacao.format("dd/MM/yyyy")?:""
  }  
}

textoAta = ""
listaComissao = [];
listaParticipantes = [];
dataAberturaEnvelope = ""
horaAberturaEnvelope = ""

/*Texto da ata de sessão de julgamento de habilitação*/
fonteAtas = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.atas;

//BUSCAR A DATA DA ABERTURA DA SESSÃO
fonteAndamentos = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.andamentos;

if (p_ata) {
  filtroAtas = "sessaoJulgamento.tipoSessaoJulgamento.classificacao in ('HABILITACAO_PROPOSTAS','PROPOSTA_PRECO','PROPOSTA_TECNICA','HABILITACAO','AMOSTRAS','DIVULGACAO','SORTEIO','SEM_SESSAO') and processoAdministrativo.id = $idProcesso and sessaoJulgamento.entidade.id = $p_entidadeId and sessaoJulgamento.numero = $p_sessao and sequencial = $p_ata "
} else {
  filtroAtas = "sessaoJulgamento.tipoSessaoJulgamento.classificacao in ('HABILITACAO_PROPOSTAS','PROPOSTA_PRECO','PROPOSTA_TECNICA','HABILITACAO','AMOSTRAS','DIVULGACAO','SORTEIO','SEM_SESSAO') and processoAdministrativo.id = $idProcesso and sessaoJulgamento.entidade.id = $p_entidadeId and sessaoJulgamento.numero = $p_sessao"
}

Ata = fonteAtas.busca(criterio: filtroAtas, campos: "textoAta, sessaoJulgamento.id, nroAta, anoAta, sequencial")

idSessao = 0;
textoAta = '';
nrosAnoAtas = [];
for(def bAta in Ata){
  nrosAnoAtas << (bAta.nroAta != 0 ? bAta.nroAta : bAta.sequencial) + '/' + (bAta.anoAta != 0 ? bAta.anoAta : exercProc);
  textoAta += '\n' + bAta.textoAta?:""
  idSessao = bAta.sessaoJulgamento.id;
  
  filtroAndamento =  "situacao in ('ABERTA','ENCERRADA','SEM_SESSAO') and sessaoJulgamento.id = $idSessao"
  
  andamentosAta = fonteAndamentos.busca(criterio: filtroAndamento, campos: "situacao, dataHoraAndamento,id", ordenacao: 'dataHoraAndamento', primeiro: true).dataHoraAndamento;
  dataAberturaEnvelope = andamentosAta.format("dd/MM/yyyy")?:"";
  horaAberturaEnvelope = andamentosAta.format("HH:mm")?:"";  
}

/*Membros da sessão de julgamento de habilitação*/
camposMembrosSessaoJulgamento = "membroComissao(responsavel(pessoa(nome)), atribuicao, id,comissaoLicitacao(ato(numeroAto, dataPublicacao)))"
criterioMembrosSessaoJulgamento = "sessaoJulgamento.id = $idSessao"

fonteMembrosSessaoJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.membros;
dadosMembrosSessaoJulgamento = fonteMembrosSessaoJulgamento.busca(criterio: criterioMembrosSessaoJulgamento, campos:camposMembrosSessaoJulgamento);

for(def membroSessaoJulg in dadosMembrosSessaoJulgamento){
  listaComissao << [    
    membroComissaoAtribuicao : membroSessaoJulg.membroComissao.atribuicao?:"",
    membroComissaoResponsavelPessoaNome : membroSessaoJulg.membroComissao.responsavel.pessoa.nome?:""
  ];
}


/*Outros participantes da sessão de julgamento de habilitação*/
fonteOutrosPresentes = Dados.compras.v1.sessaoJulgamento.outrosPresentes;
filtroOutrosPresentes = "sessaoJulgamento.id = $idSessao"

dadosOutrosPresentes = fonteOutrosPresentes.busca(criterio: filtroOutrosPresentes, campos: "responsavel(pessoa(nome))").each{ itemOutrosPresentes ->
  listaComissao << [
    membroComissaoAtribuicao : "OUTROS PRESENTES",
    membroComissaoResponsavelPessoaNome : itemOutrosPresentes.responsavel.pessoa.nome ?: ""
  ]
}


/*Participantes da sessão de julgamento de habilitação*/

camposParticipantesSessaoJulgamento = "representanteLegal, participante(nomeRepresentante,fornecedor(pessoa(nome)))"

//sessaoJulgamento(id),
criterioParticipantesSessaoJulgamento = "sessaoJulgamento.processoAdministrativo.entidade.id = $p_entidadeId and sessaoJulgamento.processoAdministrativo.id = $idProcesso and sessaoJulgamento.numeroSessao = $p_sessao";

fonteParticipantesSessaoJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.participantes;
dadosParticipantesSessaoJulgamento = fonteParticipantesSessaoJulgamento.busca(criterio:criterioParticipantesSessaoJulgamento,campos:camposParticipantesSessaoJulgamento);

for(def participantesSessaoJulg in dadosParticipantesSessaoJulgamento){  
  listaParticipantes << [    
    nomeRepresentante: participantesSessaoJulg.representanteLegal?:"",
    nomeParticipante: participantesSessaoJulg.participante.fornecedor.pessoa.nome?:""
  ];       
}

listaItLotesVencedores = listaItLotesVencedores.sort{a, b -> a.exercProc <=> b.exercProc ?: a.numProc <=> b.numProc ?: a.numLote <=> b.numLote ?: a.nomeFornec <=> b.nomeFornec ?: a.numeroItem <=> b.numeroItem}

for(def itensLotes in listaItLotesVencedores){
  
  fonte.inserirLinha([
    entidadeNome: itensLotes.entidadeNome,
    entidadeCnpj: itensLotes.entidadeCnpj,
    entidadeBairro: itensLotes.entidadeBairro,
    entidadeEndereco: itensLotes.entidadeEndereco,
    entidadeNumero: itensLotes.entidadeNumero,
    entidadeCep: itensLotes.entidadeCep,
    entidadeTelefone: itensLotes.entidadeTelefone,
    entidadeNomeMunicipio: itensLotes.entidadeNomeMunicipio,
    exercProc: itensLotes.exercProc,
    numProc: itensLotes.numProc,
    objeto: itensLotes.objeto,
    numeroLicitacao: itensLotes.numeroLicitacao,
    descModalidade: itensLotes.descModalidade,
    nomeFornec: itensLotes.nomeFornec,
    descMaterial: itensLotes.descMaterial,
    descEspecificacao: itensLotes.descEspecificacao,
    numeroItem: itensLotes.numeroItem,
    numLote: itensLotes.numLote,
    quantidadeItem: itensLotes.quantidadeItem,
    medidaItem: itensLotes.medidaItem,
    marca: itensLotes.marca,
    valorUnitario: itensLotes.valorUnitario,
    valorTotal: itensLotes.valorTotal,
    textoAta: textoAta,
    dataProcesso: dataProcesso,
    listaComissao: listaComissao,
    listaParticipantes: listaParticipantes,
    dataAberturaEnvelope: dataAberturaEnvelope,  
    horaAberturaEnvelope: horaAberturaEnvelope,
    idproc: idProc,
    totalGeral:totalGeral,
    nrAto: nrAto,
    dataCriacao: dataCriacao,
    nrosAnoAtas: nrosAnoAtas.join(', '),
    percentual: percentual
  ]);  
}

return fonte;

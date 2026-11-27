/*Ata da Sessão de Amostras */

mapaParticipantes = [:]
mapaAmostras = [:]

listaParticipantes = []
listaAmostra = []
cPart = 0

listaRepresentantes = []
listaComissao = []

esquema = [
  //dados gerais do processo adm
  entidadeNome: Esquema.caracter,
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
  valorTotalGlobal: Esquema.numero,
  
  
  listaParticipantes: Esquema.lista(Esquema.objeto([
    participante:Esquema.caracter,
    listaAmostra: Esquema.lista(Esquema.objeto([
      numeroItem:  Esquema.inteiro,
      descMaterial: Esquema.caracter,
      descEspecif: Esquema.caracter,
      lote:  Esquema.caracter,
      situacao:Esquema.caracter
    ])),
  ])),
  
  //Dados da comissao
  listaComissao: Esquema.lista(Esquema.objeto([
    
    membroComissaoAtribuicao: Esquema.caracter,
    membroComissaoResponsavelPessoaNome: Esquema.caracter
  ])),
  
  //Dados dos representantes
  listaRepresentantes: Esquema.lista(Esquema.objeto([
    nomeRepresentante: Esquema.caracter,
    nomeParticipante: Esquema.caracter,
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

p_entidadeId = parametros.p_entidadeId?.selecionado?.valor?:nulo;
p_processoAno = parametros.p_processoAno?.selecionado?.valor?:nulo;
p_ata = parametros.p_ata.valor?:nulo;
p_especificacao  = parametros.p_especificacao.selecionado.valor?:nulo;
processoAdministrativoId = 0;
p_sessao = parametros.p_sessao.valor?:nulo;


//Dados do processo(cabeçalho do rel.)
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
filtroProcessosAdministrativos = "id = $p_processoAno and entidade.id = $p_entidadeId"
camposProcessosAdministrativos = "id,formaJulgamento.tipoJulgamento,id, entidade(sigla,nome, cnpj, bairro, endereco, numero, cep, telefone, nomeMunicipio, nomeEstado), parametroExercicio(exercicio), numeroProcesso, dataProcesso, objeto, formaContratacao(numeroSequencial, anoSequencial, dataAberturaEnvelope,modalidade(descricao), membroComissao(comissaoLicitacao(ato(numeroAto, dataCriacao))))";

dProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos,campos: camposProcessosAdministrativos);

percorrer (dProcessosAdministrativos){ dadosProcessosAdministrativos ->
  
  idProc = dadosProcessosAdministrativos.id
  
  processoAdministrativoId = dadosProcessosAdministrativos.id;
  entidadeNome = dadosProcessosAdministrativos.entidade.nome?:"";
  entidadeCnpj = dadosProcessosAdministrativos.entidade.cnpj?:"";
  entidadeBairro = dadosProcessosAdministrativos.entidade.bairro?:"";
  entidadeEndereco = dadosProcessosAdministrativos.entidade.endereco?:"";
  entidadeNumero = dadosProcessosAdministrativos.entidade.numero?:"";
  entidadeCep = dadosProcessosAdministrativos.entidade.cep?:"";
  entidadeTelefone = dadosProcessosAdministrativos.entidade.telefone?:"";
  entidadeNomeMunicipio = dadosProcessosAdministrativos.entidade.nomeMunicipio?:"";
  entidadeNomeEstado = dadosProcessosAdministrativos.entidade.nomeEstado?:"";
  entidadeSigla = dadosProcessosAdministrativos.entidade.sigla?:"";
  exercProc = dadosProcessosAdministrativos.parametroExercicio.exercicio?:0;
  dataProcesso = dadosProcessosAdministrativos.dataProcesso.format("dd/MM/yyyy")?:"";
  numProc =  dadosProcessosAdministrativos.numeroProcesso?:"";
  objeto = dadosProcessosAdministrativos.objeto?:"";
  numeroLicitacao = dadosProcessosAdministrativos.formaContratacao.numeroSequencial?:0;
  dataAberturaEnvelope = dadosProcessosAdministrativos.formaContratacao.dataAberturaEnvelope.format("dd/MM/yyyy")?:""
  horaAberturaEnvelope = dadosProcessosAdministrativos.formaContratacao.dataAberturaEnvelope.format("HH:mm")?:""
  descModalidade = dadosProcessosAdministrativos.formaContratacao.modalidade.descricao?:"";
  nrAto = dadosProcessosAdministrativos.formaContratacao.membroComissao.comissaoLicitacao.ato.numeroAto?:0;
  dataCriacao = dadosProcessosAdministrativos.formaContratacao.membroComissao.comissaoLicitacao.ato.dataCriacao.format("dd/MM/yyyy")?:""
  
  }

imprimir entidadeSigla;


  fonteAmostras = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.amostras;
  
  filtroAmostras = "processoAdministrativo.id = $idProc and entidade = $p_entidadeId"
  
  dadosAmostras = fonteAmostras.busca(criterio: filtroAmostras,campos: "itemProcesso(numero, material(descricao), especificacao(descricao)), classificacao(lote(numeroLote)), situacao,classificacao(participante(fornecedor(pessoa(nome))))")
  
  percorrer (dadosAmostras) { itemAmostras ->
    
    if(itemAmostras.classificacao.lote.numeroLote == 0){
      lote = ""
    }else{
      lote = itemAmostras.classificacao.lote.numeroLote?:0
    }
    
    
    
    kParticipantes = [participante: itemAmostras.classificacao.participante.fornecedor.pessoa.nome]
    kAmostras = [numeroItem: itemAmostras.itemProcesso.numero]
    
    if(!mapaParticipantes[kParticipantes]){
      mapaParticipantes[kParticipantes] = [
        participante: itemAmostras.classificacao.participante.fornecedor.pessoa.nome,
        mapaAmostras: [:]
      ];
    }
    
    mapaParticipantes[kParticipantes].mapaAmostras[kAmostras] = [
      numeroItem: itemAmostras.itemProcesso.numero?:0,
      descMaterial: itemAmostras.itemProcesso.material.descricao?:"",
      descEspecif: itemAmostras.itemProcesso.especificacao.descricao?:"",
      lote: lote,
      situacao:itemAmostras.situacao?:""
    ]
    
    
  }
  
  //CONVERTER MAPA PARA LISTA
  mapaParticipantes.each{ keyParticipantes, valueParticipantes ->
    
    listaParticipantes << [
      participante: keyParticipantes.participante,
      listaAmostra: []
      
    ];
    
    
    
    valueParticipantes.mapaAmostras.each{keyAmostras, valueAmostras ->
      listaParticipantes[cPart].listaAmostra << [
        numeroItem: valueAmostras.numeroItem,
        descMaterial: valueAmostras.descMaterial,
        descEspecif: valueAmostras.descEspecif,
        lote: valueAmostras.lote,
        situacao: valueAmostras.situacao
        
      ]
    }
    
    
    cPart++
      
      
      }
  
  fonteSessoesJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento;
  
  filtroSessoesJulgamento = "numeroSessao = $p_sessao"
  camposSessao = "id"
  
  dadosSessoesJulgamento = fonteSessoesJulgamento.busca(campos: camposSessao, criterio: filtroSessoesJulgamento)
  
  percorrer (dadosSessoesJulgamento) { itemSessoesJulgamento ->
    
    idSessao = itemSessoesJulgamento.id;
    
    /*Membros da sessão de julgamento de habilitação*/
    camposMembrosSessaoJulgamento = "membroComissao(responsavel(pessoa(nome)), atribuicao, id)"
    criterioMembrosSessaoJulgamento = "sessaoJulgamento.entidade.id = $p_entidadeId and sessaoJulgamento.processoAdministrativo.id = $p_processoAno and sessaoJulgamento.id = $idSessao"
    
    fonteMembrosSessaoJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.membros;
    
    percorrer (fonteMembrosSessaoJulgamento.busca(criterio: criterioMembrosSessaoJulgamento, campos:camposMembrosSessaoJulgamento)){membroSessaoJulg ->
      
      listaComissao << [
        
        membroComissaoAtribuicao : membroSessaoJulg.membroComissao.atribuicao?:"",
        membroComissaoResponsavelPessoaNome : membroSessaoJulg.membroComissao.responsavel.pessoa.nome?:""
      ];
    }
    
  }
  
  /*Participantes da sessão de julgamento de habilitação*/
  
  camposParticipantesSessaoJulgamento = "representanteLegal, participante(nomeRepresentante,fornecedor(pessoa(nome)))"
  
  //sessaoJulgamento(id),
  criterioParticipantesSessaoJulgamento = "sessaoJulgamento.processoAdministrativo.entidade.id = $p_entidadeId and sessaoJulgamento.processoAdministrativo.id = $p_processoAno and sessaoJulgamento.numeroSessao = $p_sessao"
  
  
  fonteParticipantesSessaoJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.participantes;
  
  percorrer (fonteParticipantesSessaoJulgamento.busca(criterio:criterioParticipantesSessaoJulgamento,campos:camposParticipantesSessaoJulgamento)){participantesSessaoJulg ->
    
    listaRepresentantes << [
      
      nomeRepresentante: participantesSessaoJulg.representanteLegal?:"",
      nomeParticipante: participantesSessaoJulg.participante.fornecedor.pessoa.nome?:""
    ];
    
  }
  
  imprimir "entidadeNome $entidadeNome"
  imprimir "entidadeCnpj->"+entidadeCnpj
  imprimir "entidadeBairro->"+entidadeBairro
  imprimir "entidadeEndereco->"+entidadeEndereco
  imprimir "entidadeNumero->"+entidadeNumero
  imprimir "entidadeCep->"+entidadeCep
  imprimir "entidadeTelefone->"+entidadeTelefone
  imprimir "entidadeNomeMunicipio->"+entidadeNomeMunicipio
  imprimir "exercProc->"+exercProc
  imprimir "dataProcesso->"+dataProcesso
  imprimir "numProc->"+numProc
  imprimir "objeto->"+objeto
  imprimir "numeroLicitacao->"+numeroLicitacao
  imprimir "dataAberturaEnvelope->"+dataAberturaEnvelope
  imprimir "horaAberturaEnvelope>"+horaAberturaEnvelope
  imprimir "descModalidade->"+descModalidade
  imprimir "nrAto->"+nrAto
  imprimir "dataCriacao->"+dataCriacao
  imprimir "listaParticipantes->"+listaParticipantes
  imprimir "listaRepresentantes->"+listaRepresentantes
  imprimir "listaComissao->"+listaComissao
  

fonte.inserirLinha([
  entidadeNome: entidadeNome,
  entidadeCnpj: entidadeCnpj,
  entidadeBairro: entidadeBairro,
  entidadeEndereco: entidadeEndereco,
  entidadeNumero: entidadeNumero,
  entidadeCep: entidadeCep,
  entidadeSigla: entidadeSigla,
  entidadeTelefone: entidadeTelefone,
  entidadeNomeMunicipio: entidadeNomeMunicipio,
  exercProc: exercProc,
  dataProcesso: dataProcesso,
  numProc: numProc,
  objeto: objeto,
  numeroLicitacao: numeroLicitacao,
  dataAberturaEnvelope: dataAberturaEnvelope,
  horaAberturaEnvelope: horaAberturaEnvelope,
  descModalidade: descModalidade,
  nrAto: nrAto,
  dataCriacao: dataCriacao,
  listaParticipantes: listaParticipantes,
  listaComissao: listaComissao,
  listaRepresentantes:listaRepresentantes
]);


retornar fonte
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
  
  descModalidade: Esquema.caracter,
  
  textoAta: Esquema.caracter,
  dataProcesso: Esquema.caracter,
  idproc : Esquema.inteiro,
  
  dataAberturaEnvelope : Esquema.caracter,
  horaAberturaEnvelope : Esquema.caracter,
  
  listaComissao: Esquema.lista(Esquema.objeto([
    
    membroComissaoAtribuicao: Esquema.caracter,
    membroComissaoResponsavelPessoaNome: Esquema.caracter
    
  ])),
  
  listaParticipantes: Esquema.lista(Esquema.objeto([
    
    nomeRepresentante: Esquema.caracter,
    nomeParticipante: Esquema.caracter
    
  ]))
  
];

  entidadeNome = null
  entidadeCnpj = null
  entidadeBairro = null
  entidadeEndereco = null
  entidadeNumero = null
  entidadeCep = null
  entidadeTelefone = null
  entidadeNomeMunicipio = null
  exercProc = null
  numProc = null
  objeto = null
  numeroLicitacao = null
  descModalidade = null
  textoAta = null
  dataProcesso = null
  listaComissao = null
  listaParticipantes = null
  idproc = null
  
  fonte = Dados.dinamico.v2.novo(esquema);



p_entidadeId = parametros.p_entidadeId?.selecionado?.valor?:nulo;
//p_idProcesso = parametros.p_idProcesso.selecionado.valor?:nulo;
p_numeroProcesso = parametros.p_numeroProcesso.valor?:nulo;
p_anoProcesso    = parametros.p_anoProcesso.valor?:nulo;
p_ata = parametros.p_ata.valor?:nulo;
p_sessao = parametros.p_sessao.valor?:nulo;
id  = parametros.id.valor?:nulo;

se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 
}


textoAta = ""
listaComissao = [];
listaParticipantes = [];
dataAberturaEnvelope = ""
horaAberturaEnvelope = ""

//BUSCAR PELO ID E NÚMERO DA SESSÃO
fonteSessoesJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento;

filtroSessoesJulgamento = "numeroSessao = $p_sessao"

se(p_entidadeId) {
  filtroSessoesJulgamento += " and entidade.id = $p_entidadeId";
}

se(p_anoProcesso){ filtroSessoesJulgamento += " and processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso";
                 }

se(p_numeroProcesso) {
  filtroSessoesJulgamento += " and processoAdministrativo.numeroProcesso = $p_numeroProcesso";
}

imprimir filtroSessoesJulgamento

camposSessao = "id,processoAdministrativo(id,dataProcesso, numeroProcesso, objeto, formaJulgamento(tipoJulgamento),entidade(id,nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),parametroExercicio(exercicio),formaContratacao(modalidade(descricao), numeroSequencial, dataAberturaEnvelope))"

dadosSessoesJulgamento = fonteSessoesJulgamento.busca(campos: camposSessao, criterio: filtroSessoesJulgamento)

percorrer (dadosSessoesJulgamento) { itemSessoesJulgamento ->
  
  idSessao = itemSessoesJulgamento.id;
  entidadeNome = itemSessoesJulgamento.processoAdministrativo.entidade.nome?:"";
  entidadeCnpj = itemSessoesJulgamento.processoAdministrativo.entidade.cnpj?:"";
  entidadeBairro = itemSessoesJulgamento.processoAdministrativo.entidade.bairro?:"";
  entidadeEndereco = itemSessoesJulgamento.processoAdministrativo.entidade.endereco?:"";
  entidadeNumero = itemSessoesJulgamento.processoAdministrativo.entidade.numero?:"";
  entidadeCep = itemSessoesJulgamento.processoAdministrativo.entidade.cep?:"";
  entidadeTelefone = itemSessoesJulgamento.processoAdministrativo.entidade.telefone?:"";
  entidadeNomeMunicipio = itemSessoesJulgamento.processoAdministrativo.entidade.telefone?:"";
  exercProc = itemSessoesJulgamento.processoAdministrativo.parametroExercicio.exercicio?:0;
  numProc = itemSessoesJulgamento.processoAdministrativo.numeroProcesso?:"";
  objeto = itemSessoesJulgamento.processoAdministrativo.objeto?:"";
  numeroLicitacao = itemSessoesJulgamento.processoAdministrativo.formaContratacao.numeroSequencial?:0;
  descModalidade = itemSessoesJulgamento.processoAdministrativo.formaContratacao.modalidade.descricao?:"";
  dataProcesso = itemSessoesJulgamento.processoAdministrativo.dataProcesso.format("dd/MM/yyyy")?:"";
  idproc= itemSessoesJulgamento.processoAdministrativo.id?:0;
  
  /*Texto da ata de sessão de julgamento de habilitação*/
  fonteAtas = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.atas;
  
  //BUSCAR A DATA DA ABERTURA DA SESSÃO
  fonteAndamentos = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.andamentos;
  
  if (p_ata) {
    filtroAtas = "sessaoJulgamento.tipoSessaoJulgamento.classificacao in ('HABILITACAO_PROPOSTAS','PROPOSTA_PRECO','PROPOSTA_TECNICA','HABILITACAO','AMOSTRAS','DIVULGACAO','SORTEIO','SEM_SESSAO') and processoAdministrativo.numeroProcesso = $p_numeroProcesso and processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso and sessaoJulgamento.entidade.id = $p_entidadeId and sessaoJulgamento.id = $idSessao and sequencial = $p_ata "
  } else {
    filtroAtas = "sessaoJulgamento.tipoSessaoJulgamento.classificacao in ('HABILITACAO_PROPOSTAS','PROPOSTA_PRECO','PROPOSTA_TECNICA','HABILITACAO','AMOSTRAS','DIVULGACAO','SORTEIO','SEM_SESSAO') and processoAdministrativo.numeroProcesso = $p_numeroProcesso and processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso and sessaoJulgamento.entidade.id = $p_entidadeId and sessaoJulgamento.id = $idSessao"
  }
  
  Ata = fonteAtas.busca(criterio: filtroAtas, campos: "textoAta, sessaoJulgamento.id")
  
  
  percorrer (Ata) {bAta -> 
    
    if(Ata) {
      
      textoAta = bAta.textoAta?:""
      
      
      filtroAndamento =  "situacao in ('ABERTA','ENCERRADA') and sessaoJulgamento.id = $idSessao and sessaoJulgamento.entidade.id = $p_entidadeId"
      
      andamentosAta = fonteAndamentos.busca(criterio: filtroAndamento, campos: "situacao, dataHoraAndamento,id");
      
      percorrer (andamentosAta) { andamentos ->
        
        
        dataAberturaEnvelope = andamentos.dataHoraAndamento.format("dd/MM/yyyy")?:"";
        horaAberturaEnvelope = andamentos.dataHoraAndamento.format("HH:mm")?:"";
        
      }
      
      
      /*Membros da sessão de julgamento de habilitação*/
      camposMembrosSessaoJulgamento = "membroComissao(responsavel(pessoa(nome)), atribuicao, id,comissaoLicitacao(ato(numeroAto, dataPublicacao)))"
      criterioMembrosSessaoJulgamento = "sessaoJulgamento.id = $idSessao and sessaoJulgamento.entidade.id = $p_entidadeId"
      
      fonteMembrosSessaoJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.membros;
      
      
      percorrer (fonteMembrosSessaoJulgamento.busca(criterio: criterioMembrosSessaoJulgamento, campos:camposMembrosSessaoJulgamento)){membroSessaoJulg ->
        
        listaComissao << [
          
          membroComissaoAtribuicao : membroSessaoJulg.membroComissao.atribuicao?:"",
          membroComissaoResponsavelPessoaNome : membroSessaoJulg.membroComissao.responsavel.pessoa.nome?:""
        ];
      }
      
      /*Participantes da sessão de julgamento de habilitação*/
      
      camposParticipantesSessaoJulgamento = "representanteLegal, participante(nomeRepresentante,fornecedor(pessoa(nome)))"
      
      //sessaoJulgamento(id),
      criterioParticipantesSessaoJulgamento = "sessaoJulgamento.processoAdministrativo.entidade.id = $p_entidadeId and sessaoJulgamento.processoAdministrativo.numeroProcesso = $p_numeroProcesso and sessaoJulgamento.processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso and sessaoJulgamento.numeroSessao = $p_sessao"
      
      
      fonteParticipantesSessaoJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.participantes;
      
      percorrer (fonteParticipantesSessaoJulgamento.busca(criterio:criterioParticipantesSessaoJulgamento,campos:camposParticipantesSessaoJulgamento)){participantesSessaoJulg ->
        
        listaParticipantes << [
          
          nomeRepresentante: participantesSessaoJulg.representanteLegal?:"",
          nomeParticipante: participantesSessaoJulg.participante.fornecedor.pessoa.nome?:""
        ];
        
      }
      
    }
    
  }
  
}

fonte.inserirLinha([
  entidadeNome: entidadeNome,
  entidadeCnpj: entidadeCnpj,
  entidadeBairro: entidadeBairro,
  entidadeEndereco: entidadeEndereco,
  entidadeNumero: entidadeNumero,
  entidadeCep: entidadeCep,
  entidadeTelefone: entidadeTelefone,
  entidadeNomeMunicipio: entidadeNomeMunicipio,
  exercProc: exercProc,
  numProc: numProc,
  objeto: objeto,
  numeroLicitacao: numeroLicitacao,
  descModalidade: descModalidade,
  textoAta: textoAta,
  dataProcesso: dataProcesso,
  listaComissao: listaComissao,
  listaParticipantes: listaParticipantes,
  idproc: idproc,
  dataAberturaEnvelope : dataAberturaEnvelope,
  horaAberturaEnvelope : horaAberturaEnvelope
]);


imprimir "textoAta: $textoAta"

retornar fonte;


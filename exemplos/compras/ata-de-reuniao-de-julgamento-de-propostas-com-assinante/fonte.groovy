//------------------------------------ parametros e esquema ----------------------------------------

p_entidade = parametros.entidade.selecionado.valor
p_numeroProcesso = parametros.num_processo.valor
p_anoProcesso = parametros.ano_processo.valor
p_ata = parametros.num_ata.valor
p_numDecreto = parametros.num_decreto.valor
p_anoDecreto = parametros.ano_decreto.valor
p_especificacao  = parametros.especificacao.selecionado
tipo_sessao = parametros.tipo_sessao.selecionado
modelo_ata = parametros.modelo_ata.selecionado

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
  aberturaEnvelope: Esquema.caracter,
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

se(p_entidade) { 
  p_entidade = ("" + p_entidade).expressao(~/[\[\]]/).substituirPor(""); 
}

//------------------------------------------------ ITENS ------------------------------------------

fonteItens = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;

listaItLotesVencedores = []
totalGeral = 0

filtroItens = "entidade.id = $p_entidade and processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso and processoAdministrativo.numeroProcesso = $p_numeroProcesso and situacao in ('VENCEU','CREDENCIADO')"
// and itemPropostaParticipante.participanteClassificacao.situacao = 'VENCEU'"

imprimir "filtros dos itens: "+filtroItens

dadosItens = fonteItens.busca(campos: "processoAdministrativo(id,dataProcesso, numeroProcesso, objeto, formaJulgamento(tipoJulgamento),entidade(id,nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),parametroExercicio(exercicio),formaContratacao(modalidade(descricao), numeroSequencial, dataAberturaEnvelope)),itemPropostaParticipante(item(numero,configuracao(material(descricao,unidadeMedida(simbolo)),materialEspecificacao(descricao))),quantidade,valorUnitarioPercentual, valorTotal,marca),lote(numeroLote,id),participante(fornecedor(pessoa(id,nome),situacao)), itemPropostaParticipante.participanteClassificacao.situacao", criterio: filtroItens, ordenacao: "processoAdministrativo.numeroProcesso")

percorrer (dadosItens) { itemItens -> 
    idLote = itemItens.lote.id
    idProc = itemItens.processoAdministrativo.id
    idFornec = itemItens.participante.fornecedor.pessoa.id
    tipoJulgamento = itemItens.processoAdministrativo.formaJulgamento.tipoJulgamento
    imprimir "tipo de julgamento: "+tipoJulgamento
    imprimir itemItens.participante.fornecedor.pessoa.nome
  
    numLote = itemItens.lote.numeroLote?:0;
    descModalidade = itemItens.processoAdministrativo.formaContratacao.modalidade.descricao?:"";
    numeroLicitacao = itemItens.processoAdministrativo.formaContratacao.numeroSequencial?:0;
    aberturaEnvelope = itemItens.processoAdministrativo.formaContratacao.dataAberturaEnvelope.format("dd/MM/yyyy")?:"";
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
    dataProcesso = itemItens.processoAdministrativo.dataProcesso.format("dd/MM/yyyy")?:"";
    valorUnitario= itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0;
    valorTotal= itemItens.itemPropostaParticipante.valorTotal?:0.0;
    idproc= itemItens.processoAdministrativo.id?:0;
  
    if(tipoJulgamento == 'ITEM'){
      totalGeral += itemItens.itemPropostaParticipante.valorTotal?:0.0

      listaItLotesVencedores << [
        numLote: numLote,
        descModalidade: descModalidade,
        numeroLicitacao: numeroLicitacao,
        aberturaEnvelope: aberturaEnvelope,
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
      	valorUnitario: itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0,
      	valorTotal: itemItens.itemPropostaParticipante.valorTotal?:0.0,
        situacao: itemItens.itemPropostaParticipante.participanteClassificacao.situacao
      ]   
    } else if(tipoJulgamento == 'LOTE'){
   
	    fonteParticItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
    
        filtroParticItens = "processoAdministrativo.id = $idProc and participante.fornecedor.id = $idFornec"
      
        dadosParticItens = fonteParticItens.busca(campos: "quantidade,valorUnitarioPercentual, valorTotal,marca,processoAdministrativo(numeroProcesso,dataProcesso,formaContratacao(numeroSequencial, dataAberturaEnvelope, modalidade(descricao)),parametroExercicio(exercicio), entidade(nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),objeto),item(material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao), numero, loteItem(id(processoAdministrativoLote(numeroLote)))), participante(fornecedor(pessoa(nome))),participanteClassificacao(situacao)", criterio: filtroParticItens, ordenacao: "processoAdministrativo.numeroProcesso")
      
        percorrer (dadosParticItens) { itemParticItens ->
          descMaterial = itemParticItens.item.material.descricao
          if(itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote == numLote){ 
            totalGeral += itemParticItens.valorTotal?:0.0
            
            listaItLotesVencedores << [
              descModalidade: descModalidade?:"",
              numeroLicitacao: numeroLicitacao?:0,
              aberturaEnvelope: aberturaEnvelope?:"",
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
      	      valorUnitario: itemParticItens.valorUnitarioPercentual?:0.0,
      	      valorTotal: itemParticItens.valorTotal?:0.0,
              numLote: itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote?:0,
              dataProcesso:itemParticItens.processoAdministrativo.dataProcesso.format("dd/MM/yyyy")?:"" 
            ]               
          }
        } 
     }else{ //forma de julgamento global
      
      fonteGlobal = Dados.compras.v1.processosAdministrativos.itens;
      
      filtroGlobal = "configuracao.processoAdministrativo.id = $idProc"
      
      dadosGlobal = fonteGlobal.busca(criterio: filtroGlobal, campos: "configuracao(quantidade,valorTotal,valorUnitario), material(descricao, unidadeMedida(simbolo)),materialEspecificacao(descricao),numero")
                                 
    percorrer (dadosGlobal) { fonteGlobal -> 
      fontePropostaGlobal = Dados.compras.v1.processosAdministrativos.participantes.itens;
      
      filtroPropostaGlobal = "processoAdministrativo.id = $idProc and participante.fornecedor.id = $idFornec and item.numero = $fonteGlobal.numero"
      
      dadosPropostaGlobal = fontePropostaGlobal.busca(criterio: filtroPropostaGlobal, campos: "quantidade,valorUnitarioPercentual, valorTotal,marca", primeiro: true)
      totalGeral += dadosPropostaGlobal.valorTotal?:0.0
      listaItLotesVencedores << [
            descModalidade: descModalidade?:"",
            numeroLicitacao: numeroLicitacao?:0,
            aberturaEnvelope: aberturaEnvelope?:"",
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
       ]
     }                                                                                 
   }
}
  
percorrer(listaItLotesVencedores){
   imprimir "listagem dos itens encontrados"
   imprimir item.nomeFornec
   imprimir item.descMaterial
   imprimir item.numeroItem
   imprimir "-----------------------------"
}
  
//--------------------------------------------------------- ATA -------------------------------------
listaComissao = []
listaParticipantes = []
dataAbertura = ""
textoAta = "" 
IDsessao = 0
  
fonteAtas = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.atas;
  
filtroAta = "sessaoJulgamento.entidade.id = $p_entidade and processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso and processoAdministrativo.numeroProcesso = $p_numeroProcesso and modeloDocumento.nome = '$modelo_ata'"
imprimir "filtro da ata: "+filtroAta

dadosAtas = fonteAtas.busca(campos: "textoAta, sessaoJulgamento(id, tipoSessaoJulgamento(descricao))", criterio: filtroAta)

percorrer (dadosAtas) {
    textoAta = item.textoAta
    IDsessao = item.sessaoJulgamento.id
    imprimir "ata: "+textoAta
}
  
fonteAndamentos = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.andamentos;
  
filtroAndamento = "sessaoJulgamento.id = $IDsessao and situacao in ('ABERTA','ENCERRADA')"
imprimir "filtro andamento: "+filtroAndamento

dadosAndamentos = fonteAndamentos.busca(campos: "situacao, dataHoraAndamento", criterio: filtroAndamento)

percorrer (dadosAndamentos) {
    dataAbertura = item.dataHoraAndamento.format("dd/MM/yyyy HH:mm")
}
  
//---------------------------------------------- Membros da comissão de sessão de julgamento
fonteMembros = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.membros;
  
filtroMembros = "sessaoJulgamento.id = $IDsessao"

dadosMembros = fonteMembros.busca(campos: "membroComissao(responsavel(pessoa(nome)), atribuicao, id)", criterio: filtroMembros)

percorrer (dadosMembros) {
    listaComissao << [
      membroComissaoAtribuicao: item.membroComissao.atribuicao?:"",
      membroComissaoResponsavelPessoaNome: item.membroComissao.responsavel.pessoa.nome?:""
    ];
}
  
imprimir "Membros da comissão desessão de julgamento: "+listaComissao
  
//--------------------------------------------- Participantes da sessão de julgamento
fonteParticipantes = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.participantes;
  
filtroParticipantes = "sessaoJulgamento.id = $IDsessao"

dadosParticipantes = fonteParticipantes.busca(campos: "sessaoJulgamento(id), participante(nomeRepresentante, fornecedor(pessoa(nome))), id", criterio: filtroParticipantes)

percorrer (dadosParticipantes) {
     listaParticipantes << [
      nomeRepresentante: item.participante.nomeRepresentante?:"",
      nomeParticipante: item.participante.fornecedor.pessoa.nome?:""
    ];
}
  
imprimir "Participantes da sessão de julgamento: "+listaParticipantes
  

percorrer(listaItLotesVencedores){ 
	fonte.inserirLinha([
		entidadeNome: item.entidadeNome,
  		entidadeCnpj: item.entidadeCnpj,
  		entidadeBairro: item.entidadeBairro,
  		entidadeEndereco: item.entidadeEndereco,
  		entidadeNumero: item.entidadeNumero,
  		entidadeCep: item.entidadeCep,
  		entidadeTelefone: item.entidadeTelefone,
  		entidadeNomeMunicipio: item.entidadeNomeMunicipio,
  		exercProc: item.exercProc,
  		numProc: item.numProc,
  		objeto: item.objeto,
  		numeroLicitacao: item.numeroLicitacao,
  		aberturaEnvelope: item.aberturaEnvelope,
  		descModalidade: item.descModalidade,
  		nomeFornec: item.nomeFornec,
  		descMaterial: item.descMaterial,
  		descEspecificacao: item.descEspecificacao,
  		numeroItem: item.numeroItem,
  		numLote: item.numLote,
  		quantidadeItem: item.quantidadeItem,
  		medidaItem: item.medidaItem,
  		marca: item.marca,
  		valorUnitario: item.valorUnitario,
  		valorTotal: item.valorTotal,
        textoAta: textoAta,
        dataProcesso: dataProcesso,
        listaComissao: listaComissao,
        listaParticipantes: listaParticipantes,
        dataAbertura: dataAbertura,
        idproc: idproc,
        totalGeral: totalGeral
	]);
}

retornar fonte;
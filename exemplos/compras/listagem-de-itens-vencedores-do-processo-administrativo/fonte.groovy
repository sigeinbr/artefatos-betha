esquema = [
      exercProc			: Esquema.inteiro,
      numProc			: Esquema.inteiro,  
      nomeFornec		: Esquema.caracter,
      descMaterial		: Esquema.caracter,
      descEspecificacao	: Esquema.caracter,
      numeroItem		: Esquema.inteiro,
      numLote			: Esquema.inteiro,
      descricaoLote		: Esquema.caracter,
      quantidadeItem	: Esquema.numero,
      medidaItem		: Esquema.caracter,
      marca				: Esquema.caracter,
      valorUnitario		: Esquema.numero,
 	  totalLote			: Esquema.numero,
      valorTotal		: Esquema.numero
  	  
];

fonte = Dados.dinamico.v2.novo(esquema);

p_numeroProcesso = parametros.p_numeroProcesso.valor?:nulo;
p_anoProcesso    = parametros.p_anoProcesso.valor?:nulo;

totalGeral = 0

fonteItensProcesso : Dados.compras.v1.processosAdministrativos.itens;
fonteParticipantesItens : Dados.compras.v1.processosAdministrativos.participantes.itens;

/*começa aqui os itens/lotes/global*/

listaItLotesVencedores = []

fonteItens = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;

filtroItens = "processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso and processoAdministrativo.numeroProcesso = $p_numeroProcesso and situacao in ('VENCEU','CREDENCIADO')"

dadosItens = fonteItens.busca(criterio: filtroItens, campos: "itemPropostaParticipante.item.materialEspecificacao.codigoEspecificacao,itemPropostaParticipante.item.material.codigoMaterial,lote.descricao,situacao,percentualProposto,percentualPropostoDecimal,processoAdministrativo(id,dataProcesso, numeroProcesso, objeto, formaJulgamento(tipoJulgamento),entidade(id,nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),parametroExercicio(exercicio),formaContratacao(modalidade(descricao), numeroSequencial, dataAberturaEnvelope)),itemPropostaParticipante(item(numero,configuracao(material(descricao,unidadeMedida(simbolo)),materialEspecificacao(descricao))),quantidade,valorUnitarioPercentual, valorTotal,marca),lote(numeroLote,id), lote.processoAdministrativo.valorTotalItens ,participante(fornecedor(pessoa(id,nome),situacao)),processoAdministrativo.formaContratacao.membroComissao.comissaoLicitacao.ato.numeroAto,processoAdministrativo.formaContratacao.membroComissao.comissaoLicitacao.ato.dataPublicacao,processoAdministrativo.formaJulgamento.formaEspecial,itemPropostaParticipante.item.total,itemPropostaParticipante.valorUnitarioPercentual", ordenacao: "processoAdministrativo.numeroProcesso, participante.fornecedor.pessoa.nome")



percorrer (dadosItens) { itemItens -> 
  
    idLote            			= itemItens.lote.id
    idProc            			= itemItens.processoAdministrativo.id
    idFornec          			= itemItens.participante.fornecedor.pessoa.id 
    tipoJulgamento      		= itemItens.processoAdministrativo.formaJulgamento.tipoJulgamento
  	tipoJulgamentoEspecial    	= itemItens.processoAdministrativo.formaJulgamento.formaEspecial 
 
    if(tipoJulgamentoEspecial == "MAIOR_DESCONTO_ITEM" || tipoJulgamentoEspecial == "MAIOR_DESCONTO_TABELA" || tipoJulgamentoEspecial == "MENOR_ADICIONAL_TABELA" || tipoJulgamentoEspecial == "MENOR_TAXA_ADMINISTRATIVA"){
      tipoJulgamentoEspecial = "PERCENTUAL"
    }else{
      tipoJulgamentoEspecial = "VALOR"
    }

    //Váriaves comuns
    numLote           	= itemItens.lote.numeroLote?:0;    
  	descricaoLote		= itemItens.lote.descricao?:"";
  	totalLote			= itemItens.lote.processoAdministrativo.valorTotalItens?:0.0;
    numProc           	= itemItens.processoAdministrativo.numeroProcesso?:"";
    exercProc           = itemItens.processoAdministrativo.parametroExercicio.exercicio?:0;    
    nomeFornec          = itemItens.participante.fornecedor.pessoa.nome?:"";
    dataProcesso        = itemItens.processoAdministrativo.dataProcesso.format("dd/MM/yyyy")?:"";
    valorUnitario       = itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0;
    valorTotal          = itemItens.itemPropostaParticipante.valorTotal?:0.0;
    idproc            	= itemItens.processoAdministrativo.id?:0;
    percentualProposto  = itemItens.percentualPropostoDecimal?:0.0
 
 
    if(tipoJulgamento == 'ITEM'){
 
      totalGeral += (tipoJulgamentoEspecial == "VALOR" ? (itemItens.itemPropostaParticipante.valorTotal?:0.0) : (itemItens.itemPropostaParticipante.item.total?:0.0))
      codigoMaterial				= '';
      codigoMaterial				= " ("+itemItens.itemPropostaParticipante.item.material.codigoMaterial+"-"+itemItens.itemPropostaParticipante.item.materialEspecificacao.codigoEspecificacao+")"
 
      listaItLotesVencedores << [
        numLote				: numLote,
        descricaoLote		: descricaoLote,
        totalLote			: totalLote,
        numProc				: numProc,
        exercProc			: exercProc,
        nomeFornec			: nomeFornec,
        descMaterial		: (itemItens.itemPropostaParticipante.item.configuracao.material.descricao?:"")+codigoMaterial,
        descEspecificacao	: (itemItens.itemPropostaParticipante.item.configuracao.materialEspecificacao.descricao?:"")+codigoMaterial,
        numeroItem			: itemItens.itemPropostaParticipante.item.numero?:0,
        quantidadeItem		: itemItens.itemPropostaParticipante.quantidade?:0.0,
        medidaItem			: itemItens.itemPropostaParticipante.item.configuracao.material.unidadeMedida.simbolo?:"",
        marca				: itemItens.itemPropostaParticipante.marca?:"",
        valorUnitario		: tipoJulgamentoEspecial == "VALOR" ? (itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0) : (percentualProposto != 0.0 ? percentualProposto : itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0),
        valorTotal			: tipoJulgamentoEspecial == "VALOR" ? (itemItens.itemPropostaParticipante.valorTotal?:0.0) : (itemItens.itemPropostaParticipante.item.total?:0.0)
      ]

    } else if (tipoJulgamento == 'LOTE'){

    //Quando é por LOTE bate na fonte de itens do participante
imprimir " parte que muda para o lote: " + totalLote
    fonteParticItens = Dados.compras.v1.processosAdministrativos.participantes.itens;

    //filtroParticItens = "participanteClassificacao.lote.numeroLote = $numLote and processoAdministrativo.id = $idProc"
    filtroParticItens = "processoAdministrativo.id = $idProc and participante.fornecedor.id = $idFornec"

    dadosParticItens = fonteParticItens.busca(criterio: filtroParticItens, campos: "item.materialEspecificacao.codigoEspecificacao,item.material.codigoMaterial,item.loteItem.id.processoAdministrativoLote.descricao,quantidade,valorUnitarioPercentual, valorTotal,marca,processoAdministrativo(numeroProcesso,dataProcesso,formaContratacao(numeroSequencial, dataAberturaEnvelope, modalidade(descricao)),parametroExercicio(exercicio), entidade(nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),objeto),item(material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao), numero, loteItem(id(processoAdministrativoLote(numeroLote)))),participanteClassificacao(lote(precoMaximo)),item(loteItem(id(processoAdministrativoLote(precoMaximo)))), item.loteItem.id.processoAdministrativoLote.processoAdministrativo.valorTotalItens, participante(fornecedor(pessoa(nome))),participanteClassificacao(situacao),item.total", ordenacao: "processoAdministrativo.numeroProcesso")


      percorrer (dadosParticItens) { itemParticItens ->


		codigoMaterial	= " ("+itemParticItens.item.material.codigoMaterial+"-"+itemParticItens.item.materialEspecificacao.codigoEspecificacao+")" 
        descMaterial 	= itemParticItens.item.material.descricao+codigoMaterial
        
        if(itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote == numLote){ 
          totalGeral += (tipoJulgamentoEspecial == "VALOR" ? (itemParticItens.valorTotal?:0.0) : (itemParticItens.item.total?:0.0))
          listaItLotesVencedores << [            
            numProc					: numProc?:0,
            descricaoLote			: itemParticItens.item.loteItem.id.processoAdministrativoLote.descricao?:"",
            exercProc				: exercProc?:0,          	
            nomeFornec				: nomeFornec?:"",
            descMaterial			: (itemParticItens.item.material.descricao?:"")+codigoMaterial,
            descEspecificacao		: (itemParticItens.item.materialEspecificacao.descricao?:"")+codigoMaterial,
            numeroItem				: itemParticItens.item.numero?:0,
            quantidadeItem			: itemParticItens.quantidade?:0.0,
            medidaItem				: itemParticItens.item.material.unidadeMedida.simbolo?:"",
            marca					: itemParticItens.marca?:"",
            valorUnitario			: tipoJulgamentoEspecial == "VALOR" ? (itemParticItens.valorUnitarioPercentual?:0.0) : (percentualProposto),
            valorTotal				: tipoJulgamentoEspecial == "VALOR" ? (itemParticItens.valorTotal?:0.0) : (itemParticItens.item.total?:0.0),
            numLote					: itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote?:0,
            totalLote				: itemParticItens.item.loteItem.id.processoAdministrativoLote.processoAdministrativo.valorTotalItens?:0.0,
            dataProcesso			: itemParticItens.processoAdministrativo.dataProcesso.format("dd/MM/yyyy")?:""            
          ]
        }
      } 
      //imprimir "essa parte já era pra ter resultado: " + totalLote
    }
  else {
      //Aqui busca a forma de julgamento global
      fonteGlobal = Dados.compras.v1.processosAdministrativos.itens;
      
      filtroGlobal = "configuracao.processoAdministrativo.id = $idProc"
      
      dadosGlobal = fonteGlobal.busca(criterio: filtroGlobal, campos: "materialEspecificacao.codigoEspecificacao,material.codigoMaterial,configuracao(quantidade,valorTotal,valorUnitario), material(descricao, unidadeMedida(simbolo)),materialEspecificacao(descricao),numero")
	  
    percorrer (dadosGlobal) { fonteGlobal -> 
      
	  codigoMaterial	= " ("+fonteGlobal.material.codigoMaterial+"-"+fonteGlobal.materialEspecificacao.codigoEspecificacao+")"


      fontePropostaGlobal = Dados.compras.v1.processosAdministrativos.participantes.itens;

      filtroPropostaGlobal = "processoAdministrativo.id = $idProc and participante.fornecedor.id = $idFornec and item.numero = $fonteGlobal.numero"

      dadosPropostaGlobal = fontePropostaGlobal.busca(criterio: filtroPropostaGlobal, campos: "quantidade,valorUnitarioPercentual, valorTotal,marca,item.total", primeiro: true)
      totalGeral += (tipoJulgamentoEspecial == "VALOR" ? (dadosPropostaGlobal.valorTotal?:0.0) : (dadosPropostaGlobal.item.total?:0.0))
      listaItLotesVencedores << [
            numProc				: numProc?:0,
            exercProc			: exercProc?:0,         
            nomeFornec			: nomeFornec?:"",
            descMaterial		: (fonteGlobal.material.descricao?:"")+codigoMaterial,
            descEspecificacao	: (fonteGlobal.materialEspecificacao.descricao?:"")+codigoMaterial,
            numeroItem			: fonteGlobal.numero?:0,
            quantidadeItem		: dadosPropostaGlobal.quantidade?:0.0,
            medidaItem			: fonteGlobal.material.unidadeMedida.simbolo?:"",
            marca				: dadosPropostaGlobal.marca?:"",
            valorUnitario		: tipoJulgamentoEspecial == "VALOR" ? (dadosPropostaGlobal.valorUnitarioPercentual?:0.0) : (percentualProposto),
          	valorTotal			: tipoJulgamentoEspecial == "VALOR" ? (dadosPropostaGlobal.valorTotal?:0.0) : (dadosPropostaGlobal.item.total?:0.0),
            numLote				: 0,
        	descricaoLote		: "",
        	totalLote			: 0.0,
            dataProcesso		: dataProcesso
        ]
        }                                                                                 

      }
  }
imprimir "parte 4: " + totalLote
/*termina aqui os itens/lotes/global*/

if(listaItLotesVencedores.size() == 0 ){

  fonteProcesso          = Dados.compras.v1.processosAdministrativos
  camposProcesso         = "dataProcesso,formaContratacao(numeroSequencial, dataAberturaEnvelope, modalidade(descricao), membroComissao(comissaoLicitacao(ato(numeroAto, dataPublicacao)))), objeto, entidade(nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio), numeroProcesso, parametroExercicio(exercicio)"
  criterioProcesso       = "entidade.id = $p_entidadeId and parametroExercicio.exercicio = $p_anoProcesso and numeroProcesso = $p_numeroProcesso"
  dadosProcesso          = fonteProcesso.busca(campos: camposProcesso, criterio:criterioProcesso)

  percorrer(dadosProcesso){itemProcesso->

     dataProcesso 			= itemProcesso.dataProcesso.format("dd/MM/yyyy")?:""
     idproc					= itemProcesso.id
     tipoJulgamentoEspecial	= "VALOR"

     listaItLotesVencedores << [
            numLote                   : 0,   
       		descricaoLote			  : "",
       		totalLote				  : 0.0,
            numProc                   : itemProcesso.numeroProcesso,
            exercProc                 : itemProcesso.parametroExercicio.exercicio,            
            nomeFornec                : "",
            descMaterial              : "",
            descEspecificacao         : "",
            numeroItem                : 0,
            quantidadeItem            : 0.0,
            medidaItem                : "",
            marca                     : "",
            valorUnitario             : 0.0,
            valorTotal                : 0.0
    ]
  }
}

percorrer(listaItLotesVencedores){ itensLotes ->

  fonte.inserirLinha([      
      exercProc				: itensLotes.exercProc,
      numProc				: itensLotes.numProc,      
      nomeFornec			: itensLotes.nomeFornec,
      descMaterial			: itensLotes.descMaterial,
      descEspecificacao		: itensLotes.descEspecificacao,
      numeroItem			: itensLotes.numeroItem,
      numLote				: itensLotes.numLote,
      descricaoLote			: itensLotes.descricaoLote,
      totalLote				: itensLotes.totalLote,
      quantidadeItem		: itensLotes.quantidadeItem,
      medidaItem			: itensLotes.medidaItem,
      marca					: itensLotes.marca,
      valorUnitario			: itensLotes.valorUnitario,
      valorTotal			: itensLotes.valorTotal        
  ]);
  }
imprimir "penultima parte: " + totalLote
retornar fonte;
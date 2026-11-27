/*Relatório para Publicação na Imprensa Oficial (Processos Homologados) (por item, por lote, global)*/

esquema = [
  numeroAnoProc: Esquema.caracter,
  numeroAnoLic: Esquema.caracter,
  objeto:  Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  dataHoraAto: Esquema.caracter,
  tipoJulgamento: Esquema.caracter,
  modalidadeLicit: Esquema.caracter,
  
  listaItens: Esquema.lista(Esquema.objeto([
    participanteVencedor: Esquema.caracter,
    valorTotal: Esquema.numero
  ])),
  
  listaLotes: Esquema.lista(Esquema.objeto([
    participanteVencedor: Esquema.caracter,
    valorTotal: Esquema.numero 
  ])),
  
  listaGlobal: Esquema.lista(Esquema.objeto([
    participanteVencedor: Esquema.caracter,
    valorTotal: Esquema.numero
  ]))
  
];

fonte = Dados.dinamico.v2.novo(esquema);

idEntidade = parametros.idEntidade.selecionado.valor?:nulo;
idProc = parametros.idProc.selecionado?.valor?:nulo;

mapaItens = [:]
listaItens = []
mapaLotes = [:]
listaLotes = []
mapaGlobal = [:]
listaGlobal = []

//BUSCA OS PROCESSOS
camposProc = "numeroProcesso, parametroExercicio(exercicio), formaContratacao(numeroSequencial, anoSequencial,modalidade(modalidadeLegal)), objeto, entidade(nome), formaJulgamento(tipoJulgamento, formaEspecial)"
criterioProc = "id = $idProc and entidade.id = $idEntidade"

Dados.compras.v1.processosAdministrativos.busca(campos: camposProc, criterio: criterioProc ).each{ procAdm ->
  
  modalidade = "";
  switch(procAdm.formaContratacao.modalidade.modalidadeLegal){
    case "CONVITE":
    modalidade = "CONVITE";
    break;
    case "TOMADA_PRECO":
    modalidade = "TOMADA DE PREÇO";
    break;
    case "CONCORRENCIA":
    modalidade = "CONCORRÊNCIA";
    break;
    case "LEILAO":
    modalidade = "LEILÃO";
    break;
    case "PREGAO_PRESENCIAL":
    modalidade = "PREGÃO PRESENCIAL";
    break;
    case "PREGAO_ELETRONICO":
    modalidade = "PREGÃO ELETRÔNICO";
    break;
    case "DISPENSA_LICITACAO":
    modalidade = "DISPENSA DE LICITAÇÃO";
    break;
    case "REGIME_DIFERENCIADO":
    modalidade = "REGIME DIFERENCIADO";
    break;
    case "INEXIGIBILIDADE":
    modalidade = "INEXIGIBILIDADE";
    break;
    case "OUTRO":
    modalidade = "OUTRAS MODALIDADES";
    break;
    default:
      modalidade = "";
  }
  
  
  numeroAnoProc = procAdm.numeroProcesso + "/" + procAdm.parametroExercicio.exercicio
  numeroAnoLic = procAdm.formaContratacao.numeroSequencial + "/" + procAdm.formaContratacao.anoSequencial
  objeto = procAdm.objeto
  nomeEntidade = procAdm.entidade.nome
  tipoJulgamento = procAdm.formaJulgamento.tipoJulgamento
  isPercentual = procAdm.formaJulgamento.formaEspecial in  ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA","MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]
  modalidadeLicit = modalidade
  
  
  //BUSCA A HOMOLOGAÇÃO
  camposAtos = "dhAto"
  criterioAtos = "processoAdministrativo.id = $idProc and tipoAto in ('HOMOLOGACAO_E_ADJUDICACAO', 'HOMOLOGACAO_RATIFICACAO')"
  dataHoraAto = ""
  
  Dados.compras.v1.processosAdministrativos.atosFinais.busca(criterio: criterioAtos,campos: camposAtos).each{ dAtos ->
    
    dataHoraAto = dAtos.dhAto.formatar('dd/MM/yyyy HH:mm')
    
  }
  
  //BUSCAR ITENS VENCEDORES
  camposItens =  "lote(id,numeroLote),participante(consorcio(nomeConsorcio, fornecedor(pessoa(nome))), id, fornecedor(pessoa(id, nome))), itemPropostaParticipante(valorTotal)"
  criterioItens = "processoAdministrativo.id = $idProc and situacao in ('VENCEU','CREDENCIADO')"
  
  Dados.compras.v1.processosAdministrativos.participantes.classificacoes.busca(criterio: criterioItens, campos: camposItens).each{ itensProc ->
    
    if (itensProc.participante.consorcio.nomeConsorcio == ""){
      nomeParticipante = itensProc.participante.fornecedor.pessoa.nome    
    }else{
      nomeParticipante = itensProc.participante.consorcio.nomeConsorcio
    }
    
    numLote = itensProc.lote.numeroLote
    idLote = itensProc.lote.id;
    idFornec = itensProc.participante.fornecedor.pessoa.id
    idParticipante = itensProc.participante.id
    nomeFornec = nomeParticipante
    
    if(tipoJulgamento == 'ITEM'){
      
      kProcItens = [participanteVencedor: nomeFornec]
      
      if(!mapaItens[kProcItens]){
        mapaItens[kProcItens] = [
          participanteVencedor: nomeFornec,
          valorTotal: itensProc.itemPropostaParticipante.valorTotal
        ]
      }else{
        
        mapaItens[kProcItens].put('valorTotal', mapaItens[kProcItens].valorTotal + (itensProc.itemPropostaParticipante.valorTotal?:0.0)) 
      }  
      
    }else if (tipoJulgamento == 'LOTE'){
      
      camposLotes = "valorTotal,item(total),item(loteItem(id(processoAdministrativoLote(numeroLote))))"
      criterioLotes = "processoAdministrativo.id = $idProc and participante.id = $idParticipante"
      
      Dados.compras.v1.processosAdministrativos.participantes.itens.busca(criterio: criterioLotes, campos:camposLotes ).each{ loteProc ->
        
        if (procAdm.formaJulgamento.formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
          valorTotalPerc = (((1 - itensProc.percentualPropostoDecimal/100)) * loteProc.item.total)
        }else{
          (procAdm.formaJulgamento.formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"])
          valorTotalPerc = ((1 + (itensProc.percentualPropostoDecimal/100)) * loteProc.item.total)   
        }
        
        
        if(loteProc.item.loteItem.id.processoAdministrativoLote.numeroLote == numLote){ 
          kProcLotes = [participanteVencedor: nomeFornec]
          if(!mapaLotes[kProcLotes]){
            mapaLotes[kProcLotes] = [
              participanteVencedor: nomeFornec,
              valorTotal: isPercentual? valorTotalPerc : (loteProc.valorTotal?:0.0)
            ]
          }else{
            
            mapaLotes[kProcLotes].put('valorTotal', mapaLotes[kProcLotes].valorTotal + (isPercentual? valorTotalPerc : (loteProc.valorTotal?:0.0))) 
          }  
          
        }
        
      }
      
    } else {
      
      fonteGlobal = Dados.compras.v1.processosAdministrativos.itens;
      
      filtroGlobal = "configuracao.processoAdministrativo.id = $idProc"
      
      dadosGlobal = fonteGlobal.busca(criterio: filtroGlobal, campos: "configuracao(quantidade,valorTotal,valorUnitario),   material(descricao, unidadeMedida(simbolo)),materialEspecificacao(descricao),numero")
      
      percorrer (dadosGlobal) { fonteGlobal -> 
        fontePropostaGlobal = Dados.compras.v1.processosAdministrativos.participantes.itens;
        
        filtroPropostaGlobal = "processoAdministrativo.id = $idProc and participante.fornecedor.id = $idFornec and item.numero = $fonteGlobal.numero"
        
        dadosPropostaGlobal = fontePropostaGlobal.busca(criterio: filtroPropostaGlobal, campos: "quantidade,valorUnitarioPercentual, valorTotal,marca", primeiro: true)
        
        
        kProcGlobal = [participanteVencedor: nomeFornec]
        
        if(!mapaGlobal[kProcGlobal]){
          mapaGlobal[kProcGlobal] = [
            participanteVencedor: nomeFornec,
            valorTotal: isPercentual? valorTotalPerc : (dadosPropostaGlobal.valorTotal?:0.0)
          ]
        }else{
          
          mapaGlobal[kProcGlobal].put('valorTotal', mapaGlobal[kProcGlobal].valorTotal + (isPercentual? valorTotalPerc : (dadosPropostaGlobal.valorTotal?:0.0))) 
        } 
        
      }
    }    
  }  
}

//CONVERTER MAPA PARA LISTA
mapaItens.each{keyItem, valueItem ->
  listaItens << [
    participanteVencedor: keyItem.participanteVencedor,
    valorTotal: valueItem.valorTotal
  ]         
}

mapaLotes.each{keyLote, valueLote ->
  listaLotes << [
    participanteVencedor: keyLote.participanteVencedor,
    valorTotal: valueLote.valorTotal
  ]         
}


mapaGlobal.each{keyGlobal, valueGlobal ->
  listaGlobal << [
    participanteVencedor: keyGlobal.participanteVencedor,
    valorTotal: valueGlobal.valorTotal
  ]         
}

fonte.inserirLinha([
  listaItens: listaItens,
  listaGlobal: listaGlobal,
  listaLotes: listaLotes,
  numeroAnoProc: numeroAnoProc,
  numeroAnoLic: numeroAnoLic,
  objeto:  objeto,
  nomeEntidade: nomeEntidade,
  dataHoraAto: dataHoraAto,
  tipoJulgamento: tipoJulgamento,
  modalidadeLicit: modalidadeLicit
]);         

imprimir "mapaLotes: $mapaLotes"

imprimir "listaItens: $listaItens"
imprimir "listaGlobal: $listaGlobal"
imprimir "listaLotes: $listaLotes"
imprimir "modalidadeLicit: $modalidadeLicit"

retornar fonte;
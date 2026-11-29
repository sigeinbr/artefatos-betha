esquema = [
  identificador		 : Esquema.caracter,
  numLancamento		 : Esquema.caracter,
  data				 : Esquema.caracter,
  tipoLancamento	 : Esquema.caracter,
  numeroEvento	 	 : Esquema.caracter,
  descricaoEvento	 : Esquema.caracter,
  mascaraConta		 : Esquema.caracter,
  descricaoConta	 : Esquema.caracter,
  indicadorSuperavit : Esquema.caracter,
  numeroRecurso		 : Esquema.caracter,
  debitoCredito		 : Esquema.caracter,
  valor				 : Esquema.numero,
  historico          : Esquema.caracter
]

//Definindo parâmetros
pDataInicial 	= parametros?.pDataInicial?.valor?.format("yyyy-MM-dd")
pDataFinal 		= parametros?.pDataFinal?.valor?.format("yyyy-MM-dd")
pEntidade		= parametros.pEntidade.selecionado
pExercicio 		= Datas.ano(parametros.pDataInicial.valor)
pLancamento 	= parametros.pLancamento.selecionados
pIdentificador 	= parametros.pIdentificador.selecionados
pEvento 		= parametros.pEvento.selecionados
pMascaraDebito 	= parametros.pMascaraDebito.selecionados
pMascaraCredito = parametros.pMascaraCredito.selecionados
pRecurso 		= parametros.pRecurso.selecionados

if(pDataInicial.esquerda(4) != pDataFinal.esquerda(4)){
  suspender "O Período Inicial e o Período Final devem pertencer ao mesmo exercício"
}

fonte = Dados.dinamico.v2.novo(esquema)
registroContabil = Dados.contabilidade.v1.registroContabil

planoContasId = Dados.contabilidade.v1.parametroEscrituracao.busca(campos: "configuracao.id", criterio : "entidade.id = $pEntidade and exercicio.ano = $pExercicio",primeiro:true).configuracao.id

param = [
  entidadeId : pEntidade,
  exercicio : pExercicio,
  configuracaoPlanoContasId : planoContasId
];
mapaLancamento = [:]

criterioContabil = "data >= $pDataInicial and data <= $pDataFinal"

if(pLancamento){
  criterioContabil += " and documento.documentoEscrituracaoNumeroControle in ('${pLancamento.join("', '")}')"
}
if(pIdentificador){
  criterioContabil += " and documento.documentoEscrituracaoId in ('${pIdentificador.join("', '")}')"
}
if(pEvento){
  criterioContabil += " and evento.numeroEvento in (${pEvento.join(", ")})"
}
if(pMascaraDebito && pMascaraCredito){
  listaMascara = pMascaraDebito.plus(pMascaraCredito)
  criterioContabil += " and conta.mascara in ('${listaMascara.join("', '")}')"
}else if(!pMascaraDebito && pMascaraCredito){
  criterioContabil += " and conta.mascara in ('${pMascaraCredito.join("', '")}') and tipo = 'C'"
}else if(pMascaraDebito && !pMascaraCredito){
  criterioContabil += " and conta.mascara in ('${pMascaraDebito.join("', '")}') and tipo = 'D'"
}
if(pRecurso){
  criterioContabil += " and contasCorrentes.componentes.valor in ('${pRecurso.join("', '")}')"
}

imprimir "Critério: $criterioContabil"

registroContabil = registroContabil.busca(criterio: criterioContabil, ordenacao: "documento.documentoEscrituracaoId, evento.numeroEvento asc", campos: "tipo, evento(numeroEvento, descricaoEvento), documento(tipo, documentoEscrituracaoId, documentoEscrituracaoNumeroControle), identificacao, data, contasCorrentes(valor, lote, descricao, tipo, componentes(valor, propriedade, posicao)), conta(mascaraFormatada, descricao), valor, historico", parametros : param).each{ item ->
  
  //imprimir item
  
  listaGerencial = []
  indicadorSuperavit = ""
  
  item.contasCorrentes.findAll {conta ->
    if(conta.lote == "Gerencial" && conta.descricao == "Destinação de recurso"){
      listaGerencial << conta
      
    }else if(conta.lote == "PCASP" && conta.descricao == "Indicador de superávit financeiro"){
      indicadorSuperavit = conta.componentes.valor[0]
    }
  }
  
  registro = [
    identificador		: item.documento.documentoEscrituracaoId,
    numLancamento		: item.documento.documentoEscrituracaoNumeroControle,
    data				: item.data.format("dd/MM/yyyy"),
    tipoLancamento		: getIdentificacao(item.identificacao),
    numeroEvento		: item.evento.numeroEvento,
    descricaoEvento		: item.evento.descricaoEvento,
    mascaraConta		: item.conta.mascaraFormatada,
    descricaoConta		: item.conta.descricao,
    indicadorSuperavit 	: indicadorSuperavit,
    historico           : item.historico
  ]
  
  if(listaGerencial.isEmpty()){
    registro << [
      debitoCredito: item.tipo,
      valor: item.valor,
      numeroRecurso: ""
    ]
    
    fonte.inserirLinha(registro)
  }else{
    listaGerencial.findAll{ conta ->
      registro << [
        debitoCredito: conta.tipo,
        valor: conta.valor,
        numeroRecurso: conta.componentes.valor[0]
      ]
      
      if(pRecurso){
        pRecurso = pRecurso.collect { it.toString() }
        if(!pRecurso.contains(conta.componentes.valor[0])){
          return
        }
      }
      fonte.inserirLinha(registro)      
    }
  }
  imprimir registro
}

retornar fonte

def getIdentificacao(valor){
  switch(valor){
    case "A":
    return "Saldo de Abertura";
    break;
    case "I":
    return "Saldo Inicial";
    break;
    case "D":
    return"Lançamento Diário";
    break;
    case "E":
    return "Lançamento de Encerramento";
    break;
    default: ""
  }
}
/***************************************************************************************************
PARÂMETROS
****************************************************************************************************/
p_entidade 		  = parametros.p_entidade.selecionado.valor;
p_contratacoes 	  = parametros.p_contratacoes?.selecionados?.valor?:nulo;
p_dataInicio 	  = parametros.p_dataInicio?.valor?:nulo;
p_dataFim 		  = parametros.p_dataFim?.valor?:nulo;
p_dataReferencia  = Datas.dataHora(parametros.p_dataReferencia.valor.ano, parametros.p_dataReferencia.valor.mes, parametros.p_dataReferencia.valor.dia, 23, 59);
imprimir "p_dataReferencia - " + p_dataReferencia
//pListarSemItens   = parametros.p_listarSemItens.selecionado.valor
p_situacao        = parametros.p_situacao.selecionados.valor.collect{"'$it'"}
p_situacao        = p_situacao.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
p_vigente         = parametros.p_vigente.selecionado.valor
p_tipoInstrumento = parametros.p_tipoInstrumento?.selecionados?.valor ? parametros.p_tipoInstrumento.selecionados.valor.collect{"$it"} : nulo;
p_tipoInstrumento = p_tipoInstrumento.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
//imprimir pListarSemItens

mapaDados		 = [:];
mapaContratacoes = [:];
esquema = [
  entidade: Esquema.caracter,
  sequencial: Esquema.numero,
  contratacao: Esquema.caracter,
  dataContratacao: Esquema.data,
  dataInicioVigencia: Esquema.data,
  dataFinalVigencia: Esquema.data,
  processo: Esquema.caracter,
  dataProcesso: Esquema.caracter,
  fornecedor: Esquema.caracter,
  numeroItem: Esquema.numero,
  descItem: Esquema.caracter,
  quantidade: Esquema.numero,
  valorUnitario: Esquema.numero,
  qtdAditivo: Esquema.numero,
  vlAditivoOriginal: Esquema.numero,
  vlAditivo: Esquema.numero,
  qtdSolFornec: Esquema.numero,
  vlSolForcen: Esquema.numero,
  //listaAditivos: Esquema.caracter,
  valorEmpenhado: Esquema.numero,
  valorLiquidado: Esquema.numero,
  valorPago: Esquema.numero,
  saldoContratar: Esquema.numero,
  valorContratacao: Esquema.numero,
  valorTotalRecebimento: Esquema.numero,
  valorOriginal: Esquema.numero,
  vlTotalContratoOriginal: Esquema.numero,
  inconsistente: Esquema.caracter,
  inconsistenteAditivo: Esquema.caracter,
  tipoInstrum: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

/***************************************************************************************************
PREPARAÇÕES
****************************************************************************************************/

//critCont = "entidade.id in ($p_entidade) and tipoInstrumento.classificacao != 'ATA' and tipoInstrumento.exigeTermo = true";
//critCont = "entidade.id in ($p_entidade) and tipoInstrumento.classificacao = 'CONTRATO'";
critCont = "entidade.id in ($p_entidade) and tipoInstrumento.classificacao in ('CONTRATO', 'CONTRATO_TERMO_INICIAL', 'CARTA_CONTRATO', 'COLABORACAO') and situacao not in ('AGUARDANDO_ASSINATURA', 'AGUARDANDO_EXECUCAO', 'AGUARDANDO_TERMO')";

se(p_contratacoes){
  critCont += " and id in (${p_contratacoes.join(', ')})"
}

if(p_dataInicio){
  critCont += " and dataAssinatura >= ${p_dataInicio.format('yyyy-MM-dd')}"
}

if(p_dataFim){
  critCont += " and dataAssinatura <= ${p_dataFim.format('yyyy-MM-dd')}"
}

if(p_vigente == "SIM"){
  critCont += " and situacao = 'EXECUCAO'"
}

if(p_situacao){
  critCont += " and situacao in ($p_situacao)"
}

if(p_tipoInstrumento){
  critCont += " and tipoInstrumento.id in ($p_tipoInstrumento)"
}

//imprimir "CRITÉRIO --> " + critCont

/***************************************************************************************************
ROTINA PRINCIPAL
****************************************************************************************************/

camposContratacao = "id, processoAdministrativo(id, numeroProcesso,dataProcesso, parametroExercicio(exercicio)), entidade(id,nome), sequencial, numeroTermo, ano, dataAssinatura, dataInicioVigencia, dataFimVigencia, dataNovaVigenciaFinal, valorOriginal, valorAditivos, valorSolFornec, fornecedor(pessoa(nome))"

fonteContratacoes = Dados.contratos.v1.contratacoes;
dadosContratacoes = fonteContratacoes.busca(
  criterio: critCont, 
  campos: camposContratacao
);

for (contratacao in dadosContratacoes) {
  
  data = contratacao.dataNovaVigenciaFinal != Datas.data(1800,01,01) ? contratacao.dataNovaVigenciaFinal : contratacao.dataFimVigencia != Datas.data(1800,01,01) ? contratacao.dataFimVigencia : contratacao.dataAssinatura
  
  //SOMENTE VIGENTES
  if(p_vigente == "SIM" && data < Datas.hoje()){
    continue;
  }
  
  temItem = "NAO"
  critItensCont = "contratacao.id = $contratacao.id and contratacao.entidade.id in ($p_entidade)";
  
  if(p_contratacoes){
    critItensCont = (critItensCont)
  }
  
  fonteItensContratacoes = Dados.contratos.v1.contratacoes.itens;
  camposItensContratacoes = "contratacao(id, entidade(id, nome),  tipoInstrumento(descricao), sequencial, valorOriginal, numeroProcesso, anoProcesso, ano, numeroTermo, dataAssinatura, dataInicioVigencia, dataFimVigencia, dataNovaVigenciaFinal, tipoControleSaldo), " + 
    "material(id, descricao, tipoMaterial), contratacao.processoAdministrativo(id, formaEspecial, numeroProcesso, dataProcesso,parametroExercicio(exercicio)), numero, " + 
    "quantidade, valorUnitarioPercentual, qtdAditivo, vlAditivo, valorTotal, qtdSolFornec, vlSolFornec, contratacao(fornecedor(pessoa(id, nome))), valorUnitarioOriginal";
  
  dadosItensContratacoes = fonteItensContratacoes.busca(
    criterio: critItensCont, 
    campos: camposItensContratacoes
  );
  
  // Busca os dados iniciais de itens de contratações
  for (i in dadosItensContratacoes) {
    vlTotalContratoOriginal = 0
    
    temItem = "SIM"
    idContrato = i.contratacao.id
    sequencial = i.contratacao.sequencial
    dProcesso = i.contratacao?.processoAdministrativo?.dataProcesso?:""
    iAnoProc = i.contratacao?.processoAdministrativo?.parametroExercicio?.exercicio?:0
    
    idEntidade = i.contratacao.entidade.id;
    nomeEntidade = i.contratacao.entidade.nome;
    idItem = i.material.id;
    idContratacao = i.contratacao.id;
    termoContratacao = i.contratacao.numeroTermo + "/" + i.contratacao.ano;
    processoAdm = i.contratacao.processoAdministrativo.numeroProcesso?(i.contratacao.processoAdministrativo.numeroProcesso + "/" + iAnoProc):"-"
    dataAssinaturaContratacao = i.contratacao.dataAssinatura;
    dataInicioVigencia = i.contratacao.dataInicioVigencia;
    dataFinalVigencia = i.contratacao.dataNovaVigenciaFinal != Datas.data(1800,1,1) ? i.contratacao.dataNovaVigenciaFinal : i.contratacao?.dataFimVigencia?:nulo;
    dataProcesso = iAnoProc > 1800 ? i.contratacao.processoAdministrativo.dataProcesso.format('dd/MM/yyyy'):"";
    quantidade = i.quantidade;
    valorUnitario = i.valorUnitarioPercentual;
    qtdAditivo = i.qtdAditivo;
    vlAditivo = i.vlAditivo;
    qtdSolFornec = i.qtdSolFornec;
    //vlSolForcen = i.vlSolFornec;
    descItem = i.material.descricao;
    numeroItem = i.numero;
    fornecedor = i.contratacao.fornecedor.pessoa.nome;    
    valorOriginal = i.contratacao?.valorOriginal?:0; 
    valorTotal = i.valorTotal?:0;
    tipoInstrum = i.contratacao?.tipoInstrumento?.descricao?:"";
    
    if(i.contratacao.processoAdministrativo.formaEspecial.equals("MAIOR_DESCONTO_TABELA")){
      
      valorUnitario = i.valorUnitarioOriginal
      
      fonteItens = Dados.contratos.v1.solicitacoesFornecimento.itens;
      
      dadosItens = fonteItens.busca(criterio: "solicitacaoFornecimento.contratacao.id = $idContratacao", campos: "quantidade, valorTotal, valorUnitario").each{ itemItens ->
        qtdSolFornec += itemItens.quantidade
        //vlSolForcen += itemItens.valorTotal
      }
    }
    
    if(i.contratacao.processoAdministrativo.formaEspecial.equals("MAIOR_DESCONTO_ITEM")){
      fonteItens = Dados.compras.v1.processosAdministrativos.itens;
      
      filtroItens = "configuracao.processoAdministrativo.numeroProcesso = $i.contratacao.processoAdministrativo.numeroProcesso"
      
      dadosItens = fonteItens.busca(criterio: filtroItens,campos: "configuracao(valorUnitario, processoAdministrativo(id, numeroProcesso))")
      
      dadosItens.each{ itemItens ->
        valorUnitario = itemItens.configuracao.valorUnitario
      }
    }
    
    contratacaoItemId = i.id
    vlSolForcen = 0
    
    /***************************************************************************************************
SOLICITAÇÕES
****************************************************************************************************/
    imprimir "---------------------------"
    imprimir "SOLICITAÇÕES"
    fonteItens = Dados.contratos.v1.solicitacoesFornecimento.itens;
    filtroItens = "entidade.id in ($p_entidade) and solicitacaoFornecimento.contratacao.id = $idContrato"
    dadosItens = fonteItens.busca(criterio: filtroItens,campos: "valorTotal, valorTotalAnulado, solicitacaoFornecimento(dataSolicitacao)")
    
    percorrer (dadosItens) { iSolicitacao ->
      se(iSolicitacao.solicitacaoFornecimento.dataSolicitacao <= p_dataReferencia){
        vlSolFornAnulado = iSolicitacao.valorTotalAnulado
        imprimir "vlSolFornAnulado - " + vlSolFornAnulado
        vlSolForcen += iSolicitacao.valorTotal
        imprimir "Valor Solicitação Total - " + iSolicitacao.valorTotal
      }
      vlSolForcen = vlSolForcen - vlSolFornAnulado
      imprimir "Depois do calculo - " + vlSolForcen
    }
    imprimir "vlSolForcen - " + vlSolForcen
    
    /***************************************************************************************************
RECEBIMENTOS
****************************************************************************************************/
    
    fonteItens = Dados.contratos.v1.solicitacoesFornecimento.recebimentos.itens;
    filtroItens = "entidade.id in ($p_entidade) and solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.id = $idContrato"
    dadosItens = fonteItens.busca(
      criterio: filtroItens,
      campos: "valorTotal, solicitacaoFornecimentoRecebimento(dataDefinitiva)"
    )
    
    valorTotalRecebimento = 0
    
    percorrer(dadosItens) { recebimento ->
      //imprimir "recebimento - " + recebimento
      
      se(recebimento.solicitacaoFornecimentoRecebimento.dataDefinitiva <= p_dataReferencia){
        valorTotalRecebimento += recebimento.valorTotal
        //imprimir "valorTotal --> " + valorTotalRecebimento
      }
    }
    
    //imprimir "valorTotalRecebimento - " + valorTotalRecebimento
    
    /***************************************************************************************************
ADITIVO
****************************************************************************************************/
    imprimir "---------------------------"
    imprimir "ADITIVO"
    inconsistenteAditivo = "NAO"
    
    fonteContratacoes = Dados.contratos.v1.contratacoes.itens;
    dadosContratacoes = fonteContratacoes.busca(
      criterio: "contratacao.id = $idContrato",
      campos: "vlAditivo"
    )
    totalAditivosItens = dadosContratacoes.collect{it.vlAditivo}.sum()?:0
    
    fonteAditivos = Dados.contratos.v1.contratacoes.aditivos;
    dadosAditivos = fonteAditivos.busca(
      criterio: "contratacao.id = $idContrato",
      campos: "valorAditivo, dataAditivo, tipoAditivo(classificacao)"
    )
    
    totalAditivosManual = 0
    
    percorrer(dadosAditivos) { itemAditivos ->
      imprimir "Aditivo - " + itemAditivos
      imprimir "ClassificacoAditivo - " + itemAditivos.tipoAditivo.classificacao
      se(itemAditivos.dataAditivo <= p_dataReferencia){

        se(!(itemAditivos.tipoAditivo.classificacao == "PRAZO_SUPRESSAO" || itemAditivos.tipoAditivo.classificacao == "SUPRESSAO")){
          imprimir "ENTROU AQUI"
          totalAditivosManual += itemAditivos.valorAditivo
          imprimir "totalAditivosManual concatenando - " + totalAditivosManual
        }senao{
          imprimir "ENTROU AQUI 2"
          totalAditivosManual -= itemAditivos.valorAditivo
          imprimir "totalAditivosManual concatenando - " + totalAditivosManual
        }
      }
    }
    
    imprimir "totalAditivosManual - " + totalAditivosManual
    
    se(totalAditivosItens != totalAditivosManual){
      inconsistenteAditivo = "SIM"
    }
    
    if (mapaContratacoes[idContratacao]) { 
      mapaContratacoes[idContratacao]['qtdContratacao'] += quantidade + qtdAditivo
      mapaContratacoes[idContratacao]['valorContratacao'] += quantidade * valorUnitario
      mapaContratacoes[idContratacao]['vlSolForcen'] += vlSolForcen
      mapaContratacoes[idContratacao]['vlTotalContratoOriginal'] += valorTotal
    } else {      
      mapaContratacoes[idContratacao] = [
        numeroContratacao: i.contratacao.numeroTermo,
        anoContratacao: i.contratacao.ano,
        qtdContratacao: quantidade + qtdAditivo,
        //valorContratacao: (quantidade * valorUnitario) + vlAditivo,
        valorContratacao: quantidade * valorUnitario,
        vlSolForcen: vlSolForcen,
        vlTotalContratoOriginal: valorTotal,
        fornecedorId: i.contratacao.fornecedor.pessoa.id,
        processoId: i.contratacao.processoAdministrativo.id
      ]
    }
    
    // Dados a serem inseridos no contrato
    chave = [
      idEntidade: idEntidade,
      sequencial: sequencial,
      idContratacao: idContratacao,
      /*idItem: idItem,
numeroItem: numeroItem*/
    ];
    
    if(mapaDados[chave]){
      
    } else{
      mapaDados[chave] = [
        entidade: nomeEntidade,
        sequencial: sequencial,
        contratacao: termoContratacao,
        dataContratacao: dataAssinaturaContratacao,
        dataInicioVigencia: dataInicioVigencia,
        dataFinalVigencia: dataFinalVigencia,
        processo: processoAdm,
        dataProcesso: dataProcesso,
        fornecedor: fornecedor,
        numeroItem: numeroItem,
        descItem: descItem,
        quantidade: quantidade,
        valorUnitario: valorUnitario,
        qtdAditivo: qtdAditivo,
        vlAditivo: vlAditivo,
        totalAditivosManual: totalAditivosManual,
        qtdSolFornec: qtdSolFornec,
        valorTotalRecebimento: valorTotalRecebimento,
        valorOriginal: valorOriginal,
        tipoInstrum: tipoInstrum,
        //inconsistente: inconsistente,
        vlSolForcen: vlSolForcen,
        // listaAditivos: listaAditivos.join(', '),
        contratacaoItemId: contratacaoItemId
      ];
    }
  }
}

mapaContratacoes.each { k, v ->
  valorEmpenhado = 0.00
  valorLiquidado = 0.00
  valorPago = 0.00
  
  fonteEmpenhos = Dados.contabilidade.v1.empenhos;
  //filtroEmpenhos = "credor.id = $v.fornecedorId and processoAdministrativo.id = $v.processoId and numero > 0"
  filtroEmpenhos = "processoAdministrativo.id = $v.processoId and numero > 0"
  dadosEmpenhos = fonteEmpenhos.busca(criterio: filtroEmpenhos,campos: "numero, id")
  
  //imprimir dadosEmpenhos.collect{ it.numero }
  
  empenhoIds = dadosEmpenhos.collect { it.id }
  //imprimir "empenhoIds1 --> " + empenhoIds
  
  filtroEmpenhosBase = "entidade.id = $p_entidade"
  
  if (v.numeroContratacao != 0) {
    filtroEmpenhosContrato = "$filtroEmpenhosBase and contrato.numeroContratacao = $v.numeroContratacao and contrato.anoContratacao = $v.anoContratacao"
    dadosEmpenhosContrato = fonteEmpenhos.busca(
      criterio: filtroEmpenhosContrato, 
      campos: "id"
    )
    empenhoIds += dadosEmpenhosContrato.collect { it.id }
    //imprimir "empenhoIds2 --> " + empenhoIds
    
    filtroEmpenhosProcAdm = "$filtroEmpenhosBase and processoAdministrativo.contrato.numeroContratacao = $v.numeroContratacao and processoAdministrativo.contrato.anoContratacao = $v.anoContratacao"
    dadosEmpenhosProcAdm = fonteEmpenhos.busca(
      criterio: filtroEmpenhosProcAdm, 
      campos: "id"
    )
    empenhoIds += dadosEmpenhosProcAdm.collect { it.id }
    //imprimir "empenhoIds3 --> " + empenhoIds
  }
  
  empenhoIds = empenhoIds.unique()
  //imprimir "empenhoId4 --> " + empenhoIds
  
  if (!empenhoIds.isEmpty()) {
    fonteMovimentacao = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa
    filtroMovimentacao = "empenho.id in (${empenhoIds.join(', ')})"
    dadosMovimentacao = fonteMovimentacao.busca(
      criterio: filtroMovimentacao, 
      campos: "empenho(data), valorEmpenhado, valorLiquidado, valorPago",
      ordenacao: "empenho.id"
    )
    
    //imprimir "dadosMovimentacao --> " + dadosMovimentacao.collect{it.valorEmpenhado}
    
    dadosMovimentacao.each { mov ->
      se(mov.empenho.data <= p_dataReferencia){
        valorEmpenhado += mov.valorEmpenhado ?: 0
        imprimir "valorEmpenhado --> " + valorEmpenhado
      }
    }
    
    fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;
    filtroLiquidacoesEmpenhos = "empenho.id in (${empenhoIds.join(', ')})"
    dadosLiquidacoes = fonteLiquidacoesEmpenhos.busca(
      criterio: filtroLiquidacoesEmpenhos,
      campos: "data, valor"
    )
    
    dadosLiquidacoes.each { movLiquida ->
      se(movLiquida.data <= p_dataReferencia){
        valorLiquidado += movLiquida.valor ?: 0
        imprimir "valorLiquidado - " + valorLiquidado
      }
    }
  }
  imprimir "valorEmpenhadoTotal --> " + valorEmpenhado
  imprimir "valorLiquidadoTotal --> " + valorLiquidado
  
  mapaContratacoes[k].put("valorLiquidado", valorLiquidado)
  mapaContratacoes[k].put("valorEmpenhado", valorEmpenhado)
  mapaContratacoes[k].put("valorPago", valorPago)
  mapaContratacoes[k].put("saldoContratar", v.valorContratacao - valorEmpenhado)
  
}

mapaDados = mapaDados.sort{a, b -> a.value.get('contratacao') <=> b.value.get('contratacao') ?: a.value.get('processo') <=> b.value.get('processo') }

mapaDados.each { k, v->
  //imprimir mapaContratacoes[k.idContratacao]
  
  /*fonteItens = Dados.contratos.v1.contratacoes.aditivos.itens;
filtroItens = "contratacaoItem.id = $v.contratacaoItemId and aditivo.contratacao.id = $k.idContratacao" 
dadosItens = fonteItens.busca(
criterio: filtroItens,
campos: "aditivo(sequencial, tipoAditivo(classificacao)), quantidade, valorItem, valorTotal", 
ordenacao: "aditivo.dataAditivo asc"

)
listaAditivos = []
percorrer (dadosItens) { itemItens ->

listaAditivos << itemItens.aditivo.sequencial
}*/
  
  inconsistente = ""
  
  /*imprimir "inconsistente --> " + inconsistente
imprimir "Sequencial --> " + v.sequencial
imprimir "valorOriginal --> " + v.valorOriginal
imprimir "valorContratacao mapa --> " + Numeros.arredonda(mapaContratacoes[k.idContratacao].valorContratacao,2)*/
  
  se(v.valorOriginal == Numeros.arredonda(mapaContratacoes[k.idContratacao].valorContratacao, 2)){
    //imprimir "VALORES IGUAIS"
    inconsistente = "NAO"
  }senao{
    //imprimir "VALORES DIFERENTES"
    inconsistente = "SIM"
  }
  //imprimir "inconsistente --> " + inconsistente
  
  registro = [
    entidade: v.entidade,
    sequencial: v.sequencial,
    contratacao: v.contratacao,
    dataContratacao: v.dataContratacao,
    dataInicioVigencia: v.dataInicioVigencia,
    dataFinalVigencia: v.dataFinalVigencia,
    processo: v.processo,
    dataProcesso: v.dataProcesso,
    fornecedor: v.fornecedor,
    numeroItem: v.numeroItem,
    descItem: v.descItem,
    quantidade: v.quantidade,
    valorUnitario: v.valorUnitario, 
    qtdAditivo: v.qtdAditivo, 
    vlAditivoOriginal: v.totalAditivosManual, 
    vlAditivo: totalAditivosItens,
    qtdSolFornec: v.qtdSolFornec,
    valorTotalRecebimento: v.valorTotalRecebimento,
    valorOriginal: v.valorOriginal,
    vlTotalContratoOriginal: mapaContratacoes[k.idContratacao].vlTotalContratoOriginal,
    inconsistente: inconsistente,
    inconsistenteAditivo: inconsistenteAditivo,
    tipoInstrum: v.tipoInstrum,
    vlSolForcen: v.vlSolForcen,
    //listaAditivos: listaAditivos.join(', '),
    // Campos separados do mapaContratacoes
    valorEmpenhado: mapaContratacoes[k.idContratacao].valorEmpenhado,
    valorLiquidado: mapaContratacoes[k.idContratacao].valorLiquidado,
    valorPago: mapaContratacoes[k.idContratacao].valorPago,
    saldoContratar: mapaContratacoes[k.idContratacao].saldoContratar,
    valorContratacao: mapaContratacoes[k.idContratacao].valorContratacao + totalAditivosItens
    //vlSolForcen: mapaContratacoes[k.idContratacao].vlSolForcen
  ]
  imprimir registro
  fonte.inserirLinha(registro)
}

/***************************************************************************************************
FINALIZA SCRIPT
****************************************************************************************************/

retornar fonte;
//Atualizado por Pedro Souza - 18/11/2025 - Ticket 59487
/*Pedro Souza - pedro.henrique2 - Atualizado dia 05/12/2025, ticket 59693, inclusão do número e ano do protocolo.*/
utilitariosCustom = importar "utilitarios_custom"

/***************************************************************************************************
PARÂMETROS
****************************************************************************************************/
p_entidade 		  = parametros.p_entidade.selecionado.valor;
p_contratacoes 	  = parametros.p_contratacoes?.selecionados?.valor?:nulo;
p_dataInicio 	  = parametros.p_dataInicio?.valor?:nulo;
p_dataFim 		  = parametros.p_dataFim?.valor?:nulo;
p_listar_resumo   = parametros. p_listar_resumo.selecionado.valor
pListarSemItens   = parametros.p_listarSemItens.selecionado.valor
p_situacao        = parametros.p_situacao.selecionados.valor.collect{"'$it'"}
p_situacao        = p_situacao.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
p_vigente         = parametros.p_vigente.selecionado.valor
p_tipoInstrumento = parametros.p_tipoInstrumento?.selecionados?.valor ? parametros.p_tipoInstrumento.selecionados.valor.collect{"$it"} : nulo;
p_tipoInstrumento = p_tipoInstrumento.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
p_demonstrarFiscais = parametros.p_demonstrarFiscais.selecionado.valor

mapaDados		= [:];
mapaContratacoes= [:];
esquema = [
  entidade: Esquema.caracter,
  sequencial: Esquema.numero,
  contratacao: Esquema.caracter,
  dataContratacao: Esquema.data,
  processo: Esquema.caracter,
  numeroProtocolo: Esquema.caracter,
  anoProtocolo: Esquema.caracter,
  dataProcesso: Esquema.caracter,
  modalidade: Esquema.caracter,
  fornecedor: Esquema.caracter,
  fornecedorEmail: Esquema.caracter,
  fornecedorTelefone: Esquema.caracter,
  numeroItem: Esquema.numero,
  descItem: Esquema.caracter,
  quantidade: Esquema.numero,
  valorUnitario: Esquema.numero,
  qtdAditivo: Esquema.numero,
  vlAditivo: Esquema.numero,
  qtdSolFornec: Esquema.numero,
  vlSolForcen: Esquema.numero,
  tipoInstrumento: Esquema.caracter,
  situacaoDesc: Esquema.caracter,
  dataFinalVigencia: Esquema.data,
  listaAditivos: Esquema.caracter,
  resumoEmpenho: Esquema.objeto([
    numeroContratacao: Esquema.numero,
    anoContratacao: Esquema.numero,
    qtdContratacao: Esquema.numero,
    valorContratacao: Esquema.numero,
    numeroSolicitacaoFornecimento: Esquema.numero,
    anoSolicitacaoFornecimento: Esquema.numero,
    valorLiquidado: Esquema.numero,
    valorEmpenhado: Esquema.numero,
    valorPago: Esquema.numero,
    saldoContratar: Esquema.numero
  ]),
  listaRespContr: Esquema.lista(
    Esquema.objeto([
      respNome: Esquema.caracter,
      respCPF: Esquema.caracter,
      respTipo: Esquema.caracter,
      respPeriodo: Esquema.caracter
    ])
  )
];

fonte = Dados.dinamico.v2.novo(esquema);

/***************************************************************************************************
PREPARAÇÕES
****************************************************************************************************/

//critCont = "entidade.id in ($p_entidade) and tipoInstrumento.classificacao != 'ATA' and tipoInstrumento.exigeTermo = true";
//critCont = "entidade.id in ($p_entidade) and tipoInstrumento.classificacao in ('CONTRATO', 'CONTRATO_TERMO_INICIAL', 'CARTA_CONTRATO') and situacao not in ('AGUARDANDO_ASSINATURA', 'AGUARDANDO_EXECUCAO', 'AGUARDANDO_TERMO')";
critCont = "entidade.id in ($p_entidade) and situacao not in ('AGUARDANDO_ASSINATURA', 'AGUARDANDO_EXECUCAO', 'AGUARDANDO_TERMO')";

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

imprimir "CRITÉRIO --> " + critCont

/*if(p_vigente.equals("S")){
//critCont += " and (dataFimVigencia >= ${Datas.hoje().format('yyyy-MM-dd')} or dataNovaVigenciaFinal >= ${Datas.hoje().format('yyyy-MM-dd')})"
critCont += " and situacao = 'EXECUCAO'"
}*/

/***************************************************************************************************
ROTINA PRINCIPAL
****************************************************************************************************/

camposContratacao = "id, processoAdministrativo(id, numeroProcesso,dataProcesso, parametroExercicio(exercicio), modalidadeLegal), entidade(id,nome), tipoInstrumento(descricao), sequencial, situacao, numeroTermo, ano, dataAssinatura, dataFimVigencia, dataNovaVigenciaFinal, valorOriginal, valorAditivos, valorSolFornec, fornecedor(pessoa(id, nome))"
fonteContratacoes = Dados.contratos.v1.contratacoes;
dadosContratacoes = fonteContratacoes.busca(criterio:critCont, campos:camposContratacao);

for(contratacao in dadosContratacoes){
  switch(contratacao.situacao) {
    case "ENCERRADO":
    situacaoDesc = "Encerrado"
    break;
    case "EXECUCAO":
    situacaoDesc = "Em Execução"
    break;
    case "PARALISADO":
    situacaoDesc = "Paralisado"
    break;
    case "RESCINDIDO":
    situacaoDesc = "Rescindido"
    break;
    case "CANCELADO":
    situacaoDesc = "Cancelado"
    break;
    case "SUSPENSO":
    situacaoDesc = "Suspenso"
    break;
  }
  
  //if(p_situacao == "EXECUCAO" && contratacao.dataFimVigencia < contratacao.dataAssinatura){
  //imprimir "------------------"

  fontRespContr = Dados.contratos.v1.contratacoes.responsaveis;
  camposRespContr = "responsavel(pessoa(nome, cpfCnpj)), dataInicioResponsabilidade, dataFinalResponsabilidade, tipoResponsavelContrato.descricao"
  dadosRespContr = fontRespContr.busca(campos:camposRespContr, criterio:"contratacao.id = $contratacao.id")
  listaRespContr = dadosRespContr.collect{[
    respNome: it.responsavel.pessoa.nome,
    respCPF: utilitariosCustom.formatarCpfCnpj(it.responsavel.pessoa.cpfCnpj),
    respTipo: it.tipoResponsavelContrato.descricao,
    respPeriodo: "de ${it.dataInicioResponsabilidade.formatar('dd/MM/yyyy')} a ${it.dataFinalResponsabilidade.formatar('dd/MM/yyyy')}"
  ]}?:[[
    respNome: "SEM FISCAL",
    respCPF: "-",
    respTipo: "-",
    respPeriodo: "-"
  ]]
  
  data = contratacao.dataNovaVigenciaFinal != Datas.data(1800,01,01) ? contratacao.dataNovaVigenciaFinal : contratacao.dataFimVigencia != Datas.data(1800,01,01) ? contratacao.dataFimVigencia : contratacao.dataAssinatura
  //imprimir "Data -- " + data
  
  //if(p_situacao == "EXECUCAO" && (contratacao.dataFimVigencia < contratacao.dataAssinatura || contratacao.dataNovaVigenciaFinal < contratacao.dataAssinatura)){
  if(p_vigente == "SIM" && data < Datas.hoje()){
    imprimir "SOMENTE VIGENTES"
    continue;
  }
  
  /*imprimir "Data hoje -- " + Datas.hoje()
  imprimir "Contrato -- " + contratacao.numeroTermo + "/" + contratacao.ano
  imprimir "Data assinatura -- " + contratacao.dataAssinatura
  imprimir "Data fim vigencia -- " + contratacao.dataFimVigencia
  imprimir "Data nova vigencia -- " + contratacao.dataNovaVigenciaFinal*/
  
  temItem = "NAO"
  critItensCont = "contratacao.id = $contratacao.id and contratacao.entidade.id in ($p_entidade)";
  
  if(p_contratacoes){
    critItensCont = (critItensCont)
  }
  
  numeroProtocolo = ""
  anoProtocolo = ""
  
  fonteItensContratacoes = Dados.contratos.v1.contratacoes.itens;
  camposItensContratacoes = "contratacao(id, entidade(id, nome),  sequencial, numeroProcesso, anoProcesso, ano, numeroTermo, dataAssinatura, tipoControleSaldo, tipoInstrumento(descricao)), material(id, descricao, tipoMaterial), contratacao.processoAdministrativo(id, formaEspecial, numeroProcesso, modalidadeLegal, dataProcesso,parametroExercicio(exercicio)), numero, quantidade, valorUnitarioPercentual, qtdAditivo, vlAditivo, qtdSolFornec, vlSolFornec, contratacao.fornecedor.pessoa(id, nome), valorUnitarioOriginal";
  
  dadosItensContratacoes = fonteItensContratacoes.busca(criterio: critItensCont, campos: camposItensContratacoes);
  
  // Busca os dados iniciais de itens de contratações
  
  //percorrer(dadosItensContratacoes){ i ->
  for (i in dadosItensContratacoes) {
    fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
    filtroProcessosAdministrativos = "numeroProcesso = $i.contratacao.numeroProcesso and parametroExercicio.exercicio = $i.contratacao.anoProcesso and entidade.id = $i.contratacao.entidade.id"
    dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos,campos: "numeroProtocolo, anoProtocolo", primeiro: true)
    
    numeroProtocolo = dadosProcessosAdministrativos.numeroProtocolo?:""
    anoProtocolo = dadosProcessosAdministrativos.anoProtocolo?:""
    
    temItem = "SIM"
    sequencial = i.contratacao.sequencial
    dProcesso = i.contratacao?.processoAdministrativo?.dataProcesso?:""
    iAnoProc = i.contratacao?.processoAdministrativo?.parametroExercicio?.exercicio?:0
    
    idEntidade = i.contratacao.entidade.id;
    nomeEntidade = i.contratacao.entidade.nome;
    idItem = i.material.id;
    idContratacao = i.contratacao.id;
    termoContratacao = i.contratacao.numeroTermo + "/" + i.contratacao.ano;
    processoAdm = i.contratacao.processoAdministrativo.numeroProcesso?(i.contratacao.processoAdministrativo.numeroProcesso + "/" + iAnoProc):"-"
    modalidade = i.contratacao.processoAdministrativo?.modalidadeLegal ? i.contratacao.processoAdministrativo.$modalidadeLegal.descricao : "" 
    dataAssinaturaContratacao = i.contratacao.dataAssinatura;
    dataProcesso = iAnoProc > 1800?i.contratacao.processoAdministrativo.dataProcesso.format('dd/MM/yyyy'):"";
    quantidade = i.quantidade;
    valorUnitario = i.valorUnitarioPercentual;
    qtdAditivo = i.qtdAditivo;
    vlAditivo = i.vlAditivo;
    qtdSolFornec = i.qtdSolFornec;
    vlSolForcen = i.vlSolFornec;
    descItem = i.material.descricao;
    numeroItem = i.numero;
    fornecedor = i.contratacao.fornecedor.pessoa.nome;
    
    fornecedorEmail = Dados.contratos.v1.pessoas.emails.busca(campos: "email, ordem", criterio:"pessoa.id = $i.contratacao.fornecedor.pessoa.id").find{it.ordem == "1"}?.email?:"";
    fornecedorTelefone = Dados.contratos.v1.pessoas.telefones.busca(campos: "numero", criterio:"pessoa.id = $i.contratacao.fornecedor.pessoa.id and ordem = 1", primeiro:true)?.numero?:"";
    fornecedorTelefone = fornecedorTelefone ? utilitariosCustom.formatarTelefone(fornecedorTelefone) : ""
    tipoInstrumento = i.contratacao.tipoInstrumento.descricao;
    
    if(i.contratacao.processoAdministrativo.formaEspecial.equals("MAIOR_DESCONTO_TABELA")){
      
      valorUnitario = i.valorUnitarioOriginal
      
      fonteItens = Dados.contratos.v1.solicitacoesFornecimento.itens;
      
      dadosItens = fonteItens.busca(criterio: "solicitacaoFornecimento.contratacao.id = $idContratacao", campos: "quantidade, valorTotal, valorUnitario").each{ itemItens ->
        qtdSolFornec += itemItens.quantidade
        vlSolForcen += itemItens.valorTotal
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
    
    if (mapaContratacoes[idContratacao]) {    
      mapaContratacoes[idContratacao]['qtdContratacao'] += quantidade + qtdAditivo
      mapaContratacoes[idContratacao]['valorContratacao'] += (quantidade * valorUnitario) + vlAditivo
    } else {      
      mapaContratacoes[idContratacao] = [
        numeroContratacao: i.contratacao.numeroTermo,
        anoContratacao: i.contratacao.ano,
        qtdContratacao: quantidade + qtdAditivo,
        valorContratacao: (quantidade * valorUnitario) + vlAditivo
      ]
    }
    // Dados a serem inseridos no contrato
    chave = [
      idEntidade: idEntidade,
      sequencial: sequencial,
      idContratacao: idContratacao,
      idItem: idItem,
      numeroItem: numeroItem
    ];
    
    if(mapaDados[chave]){
      
    } else{
      mapaDados[chave] = [
        entidade: nomeEntidade,
        sequencial: sequencial,
        contratacao: termoContratacao,
        dataContratacao: dataAssinaturaContratacao,
        processo: processoAdm,
        numeroProtocolo: numeroProtocolo,
        anoProtocolo: anoProtocolo,
        dataProcesso: dataProcesso,
        modalidade: modalidade,
        fornecedor: fornecedor,
        fornecedorEmail: fornecedorEmail,
        fornecedorTelefone: fornecedorTelefone,
        numeroItem: numeroItem,
        descItem: descItem,
        quantidade: quantidade,
        valorUnitario: valorUnitario, 
        qtdAditivo: qtdAditivo, 
        vlAditivo: vlAditivo, 
        qtdSolFornec: qtdSolFornec,
        vlSolForcen: vlSolForcen,
        // listaAditivos: listaAditivos.join(', '),
        listaRespContr: listaRespContr,
        contratacaoItemId: contratacaoItemId,
        tipoInstrumento: tipoInstrumento,
        situacaoDesc: situacaoDesc,
        data: data
      ];
    }
  }
  
  //imprimir "tem item: $temItem // pListarSemItens = $pListarSemItens"  
  if (temItem == 'NAO' && pListarSemItens == 'SIM'){
    
    //Buscar o número/ano do protocolo
    fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
    filtroProcessosAdministrativos = "numeroProcesso = $contratacao.processoAdministrativo.numeroProcesso and parametroExercicio.exercicio = $contratacao.processoAdministrativo.parametroExercicio.exercicio and entidade.id = $contratacao.entidade.id"
    dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos,campos: "numeroProtocolo, anoProtocolo", primeiro: true)
    
    numeroProtocolo = dadosProcessosAdministrativos.numeroProtocolo?:""
    anoProtocolo = dadosProcessosAdministrativos.anoProtocolo?:""
    
    sequencial = contratacao.sequencial
    dProcesso = contratacao?.processoAdministrativo?.dataProcesso?:""
    iAnoProc = contratacao?.processoAdministrativo?.parametroExercicio?.exercicio?:0
    
    idEntidade = contratacao.entidade.id;
    nomeEntidade = contratacao.entidade.nome;
    idItem = 0
    idContratacao = contratacao.id;
    termoContratacao = contratacao.numeroTermo + "/" + contratacao.ano;
    processoAdm = contratacao.processoAdministrativo.numeroProcesso?(contratacao.processoAdministrativo.numeroProcesso + "/" + iAnoProc):"-"
    modalidade = contratacao.processoAdministrativo?.modalidadeLegal ? contratacao.processoAdministrativo.$modalidadeLegal.descricao : ""
    dataAssinaturaContratacao = contratacao.dataAssinatura;
    dataProcesso = iAnoProc > 1800?contratacao.processoAdministrativo.dataProcesso.format('dd/MM/yyyy'):"";
    quantidade = 1;
    valorUnitario = contratacao.valorOriginal;
    qtdAditivo = 0;
    vlAditivo = contratacao.valorAditivos;
    qtdSolFornec = 0;
    vlSolForcen = contratacao.valorSolFornec;
    descItem = "CONTRATO SEM ITENS CADASTRADOS"
    numeroItem = 0;
    fornecedor = contratacao.fornecedor.pessoa.nome;
    fornecedorEmail = Dados.contratos.v1.pessoas.emails.busca(campos: "email, ordem", criterio:"pessoa.id = $contratacao.fornecedor.pessoa.id").find{it.ordem == "1"}?.email?:"";
    fornecedorTelefone = Dados.contratos.v1.pessoas.telefones.busca(campos: "numero", criterio:"pessoa.id = $contratacao.fornecedor.pessoa.id and ordem = 1", primeiro:true)?.numero?:"";
    fornecedorTelefone = fornecedorTelefone ? utilitariosCustom.formatarTelefone(fornecedorTelefone) : ""
    tipoInstrumento = contratacao.tipoInstrumento.descricao;
    situacaoDesc = situacaoDesc;
    
    contratacaoItemId = 0
    
    saldo = (valorUnitario * quantidade + (vlAditivo - vlSolForcen));
    saldoQtd = quantidade + (qtdAditivo - qtdSolFornec)
    
    sTipoControleSaldo = contratacao.tipoControleSaldo?:""
    if((sTipoControleSaldo == 'Q' && saldoQtd == 0.00) || (sTipoControleSaldo == 'V' && saldo == 0.00)){
      continue;
    }
    
    if (mapaContratacoes[idContratacao]) {
      
    } else {     
      mapaContratacoes[idContratacao] = [
        numeroContratacao: contratacao.numeroTermo,
        anoContratacao: contratacao.ano,
        qtdContratacao: 1,
        valorContratacao: contratacao.valorOriginal + contratacao.valorAditivos
      ]
    }
    
    // Dados a serem inseridos no contrato
    chave = [
      idEntidade: idEntidade,
      sequencial: sequencial,
      idContratacao: idContratacao,
      idItem: idItem,
      numeroItem: numeroItem
    ];
    
    if(mapaDados[chave]){
      
    } else{
      mapaDados[chave] = [
        entidade: nomeEntidade,
        sequencial: sequencial,
        contratacao: termoContratacao,
        dataContratacao: dataAssinaturaContratacao,
        processo: processoAdm,
        numeroProtocolo: numeroProtocolo,
        anoProtocolo: anoProtocolo,
        dataProcesso: dataProcesso,
        modalidade: modalidade,
        fornecedor: fornecedor,
        fornecedorEmail: fornecedorEmail,
        fornecedorTelefone: fornecedorTelefone,
        numeroItem: numeroItem,
        descItem: descItem,
        quantidade: quantidade,
        valorUnitario: valorUnitario, 
        qtdAditivo: qtdAditivo, 
        vlAditivo: vlAditivo, 
        qtdSolFornec: qtdSolFornec,
        vlSolForcen: vlSolForcen,
        // listaAditivos: listaAditivos.join(', '),
        listaRespContr: listaRespContr,
        contratacaoItemId: contratacaoItemId,
        tipoInstrumento: tipoInstrumento,
        situacaoDesc: situacaoDesc,
        data: data
      ];
    }
  }
}

mapaContratacoes.each{k,v ->
  //imprimir "contratoID: "+k
  listaEmpenhos = []
  valorEmpenhado = 0.00
  valorLiquidado = 0.00
  valorPago = 0.00
  
  // ======================
  // 1) EMPENHOS VIA DESDOBRAMENTOS CONTÁBEIS
  // ======================
  
  fonteDesdobramentos = Dados.contratos.v1.interacoesContabilidade.desdobramentos;
  filtroDesdobramentos = "empenhoContabil.integracaoContabil.contratacao.id = $k and situacao in ('CONTABILIZADO_MANUALMENTE','CONTABILIZADO_AUTOMATICAMENTE')"
  dadosDesdobramentos = fonteDesdobramentos.busca(criterio: filtroDesdobramentos,campos: "empenhoContabilidade(numeroEmpenho, id, anoEmpenho,valorEmpenho), interacaoContabilidade(contratacao(numeroProcesso, anoProcesso))")
  
  percorrer (dadosDesdobramentos) { itemDesdobramentos ->
    listaEmpenhos <<  itemDesdobramentos.empenhoContabilidade.id
  }
  imprimir "Empenhos via desdobramentos: ${listaEmpenhos.size()}"
  
  // ======================
  // 2) EMPENHOS DIRETOS DA CONTRATAÇÃO
  // ======================
  if (v.numeroContratacao != 0) {
    
    fonteEmpenhos = Dados.contabilidade.v1.empenhos
    
    filtroEmpenhosContratacao = "entidade.id = $p_entidade and contrato.numeroContratacao = $v.numeroContratacao and contrato.anoContratacao = $v.anoContratacao"
    
    dadosEmpenhos = fonteEmpenhos.busca(
      criterio: filtroEmpenhosContratacao,
      campos: "id"
    )
    
    percorrer (dadosEmpenhos) { e ->
      listaEmpenhos << e.id
    }
    
    imprimir "Empenhos após contrato: ${listaEmpenhos.size()}"
  }
  
  if (v.numeroContratacao != 0){
    filtroEmpenhosProcAdmin = "entidade.id = $p_entidade and processoAdministrativo.contrato.numeroContratacao = $v.numeroContratacao and processoAdministrativo.contrato.anoContratacao = $v.anoContratacao"
    
    dadosEmpenhos = fonteEmpenhos.busca(criterio: filtroEmpenhosProcAdmin,campos: "numero, valor, exercicio(ano), numero, exercicio(ano)")
    percorrer (dadosEmpenhos) { itemEmpenhos ->
      listaEmpenhos << itemEmpenhos.id
    }
  }
  imprimir "Empenhos após processo: ${listaEmpenhos.size()}"
  
  listaEmpenhos = listaEmpenhos.unique()
  
  if (!(listaEmpenhos.isEmpty()) && p_listar_resumo == "SIM"){
    fonteMovimentacaoBalanceteMensalDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
    
    filtroMovimentacaoBalanceteMensalDespesa = " empenho.id in (${listaEmpenhos.unique().join(', ')})"
    
    dadosMovimentacaoBalanceteMensalDespesa = fonteMovimentacaoBalanceteMensalDespesa.busca(criterio: filtroMovimentacaoBalanceteMensalDespesa,campos: "valorEmpenhado, valorBloqueado, valorEmLiquidado, valorLiquidado, valorAlteracao, valorPrevisto, valorPago")
    
    percorrer (dadosMovimentacaoBalanceteMensalDespesa) { itemMovimentacaoBalanceteMensalDespesa ->
      valorEmpenhado += itemMovimentacaoBalanceteMensalDespesa.valorEmpenhado
      valorLiquidado += itemMovimentacaoBalanceteMensalDespesa.valorLiquidado
      valorPago += itemMovimentacaoBalanceteMensalDespesa.valorPago
    }
  }
  
  mapaContratacoes[k].put("valorLiquidado", valorLiquidado)
  mapaContratacoes[k].put("valorEmpenhado", valorEmpenhado)
  mapaContratacoes[k].put("valorPago", valorPago)
  mapaContratacoes[k].put("saldoContratar", v.valorContratacao - valorEmpenhado)
  
}

mapaDados = mapaDados.sort{a, b -> a.value.get('contratacao') <=> b.value.get('contratacao') ?: a.value.get('processo') <=> b.value.get('processo')}

mapaDados.each { k, v->
  //imprimir mapaContratacoes[k.idContratacao]
  lista = []
  lista << mapaContratacoes[k.idContratacao]
  fonteItens = Dados.contratos.v1.contratacoes.aditivos.itens;
  
  filtroItens = "contratacaoItem.id = $v.contratacaoItemId and aditivo.contratacao.id = $k.idContratacao" 
  
  
  dadosItens = fonteItens.busca(criterio: filtroItens,campos: "aditivo(sequencial, tipoAditivo(classificacao)), quantidade, valorItem, valorTotal", ordenacao: "aditivo.dataAditivo asc")
  listaAditivos = []
  percorrer (dadosItens) { itemItens ->
    
    listaAditivos << itemItens.aditivo.sequencial
  }
  
  //imprimir lista
  
  registro = [
    entidade: v.entidade,
    sequencial: v.sequencial,
    contratacao: v.contratacao,
    dataContratacao: v.dataContratacao,
    processo: v.processo,
    numeroProtocolo: v.numeroProtocolo,
    anoProtocolo: v.anoProtocolo,
    dataProcesso: v.dataProcesso,
    modalidade: v.modalidade,
    fornecedor: v.fornecedor,
    fornecedorEmail: v.fornecedorEmail,
    fornecedorTelefone: v.fornecedorTelefone,
    numeroItem: v.numeroItem,
    descItem: v.descItem,
    quantidade: v.quantidade,
    valorUnitario: v.valorUnitario, 
    qtdAditivo: v.qtdAditivo, 
    vlAditivo: v.vlAditivo, 
    qtdSolFornec: v.qtdSolFornec,
    vlSolForcen: v.vlSolForcen,
    tipoInstrumento: v.tipoInstrumento,
    situacaoDesc: v.situacaoDesc,
    dataFinalVigencia: v.data,
    listaAditivos: listaAditivos.join(', '),
    resumoEmpenho: lista,
    listaRespContr: listaRespContr
  ]
  fonte.inserirLinha(registro)
  //imprimir registro
}

/***************************************************************************************************
FINALIZA SCRIPT
****************************************************************************************************/

retornar fonte;
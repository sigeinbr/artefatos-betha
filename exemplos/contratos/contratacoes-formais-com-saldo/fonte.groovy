/***************************************************************************************************
PARÂMETROS
****************************************************************************************************/
p_entidade 		  = parametros.p_entidade.selecionado.valor;
p_contratacoes 	  = parametros.p_contratacoes?.selecionados?.valor?:nulo;
p_dataInicio 	  = parametros.p_dataInicio?.valor?:nulo;
p_dataFim 		  = parametros.p_dataFim?.valor?:nulo;
pListarSemItens   = parametros.p_listarSemItens.selecionado.valor
p_vigente		  = parametros.p_vigente.selecionado.valor
p_tipoInstrumento = parametros.p_tipoInstrumento.selecionados?.valor?:nulo;
p_mostraAta		  = parametros.p_mostraAta.selecionado.valor
//imprimir pListarSemItens

mapaDados		= [:];
mapaContratacoes= [:];
esquema = [
  entidade: Esquema.caracter,
  contratacao: Esquema.caracter,
  dataContratacao: Esquema.data,
  processo: Esquema.caracter,
  dataProcesso: Esquema.caracter,
  fornecedor: Esquema.caracter,
  tipoInstrumento: Esquema.caracter,
  numeroItem: Esquema.numero,
  descItem: Esquema.caracter,
  quantidade: Esquema.numero,
  valorUnitario: Esquema.numero,
  qtdAditivo: Esquema.numero,
  vlAditivo: Esquema.numero,
  qtdSolFornec: Esquema.numero,
  vlSolForcen: Esquema.numero,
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
  ])
];

fonte = Dados.dinamico.v2.novo(esquema);

/***************************************************************************************************
PREPARAÇÕES
****************************************************************************************************/
if (p_mostraAta.equals('N')){
critCont = "entidade.id in ($p_entidade) and tipoInstrumento.classificacao != 'ATA' and tipoInstrumento.exigeTermo = true";
}else{
critCont = "entidade.id in ($p_entidade) and  tipoInstrumento.exigeTermo = true";
}

se(p_contratacoes){
  critCont += " and id in (${p_contratacoes.join(', ')})"
}

if(p_dataInicio){
  critCont += " and dataAssinatura >= ${p_dataInicio.format('yyyy-MM-dd')}"
}

if(p_dataFim){
  critCont += " and dataAssinatura <= ${p_dataFim.format('yyyy-MM-dd')}"
}

if(p_tipoInstrumento){
  critCont += " and tipoInstrumento.id in (${p_tipoInstrumento.join(', ')})"
}


if(p_vigente.equals("S")){
  //critCont += " and (dataFimVigencia >= ${Datas.hoje().format('yyyy-MM-dd')} or dataNovaVigenciaFinal >= ${Datas.hoje().format('yyyy-MM-dd')})"
  critCont += " and situacao = 'EXECUCAO'"
}

fonteItensContratacoes = Dados.contratos.v1.contratacoes.itens;
camposItensContratacoes = "contratacao(id, tipoInstrumento(descricao), entidade(id, nome),  sequencial, numeroProcesso, anoProcesso, ano, numeroTermo, dataAssinatura, tipoControleSaldo), " + 
  "material(id, descricao, tipoMaterial), contratacao.processoAdministrativo(id, formaEspecial, numeroProcesso, dataProcesso,parametroExercicio(exercicio)), numero, " + 
  "quantidade, valorUnitarioPercentual, qtdAditivo, vlAditivo, qtdSolFornec, vlSolFornec, contratacao.fornecedor.pessoa.nome, contratacao.fornecedor.pessoa.cpfCnpj, valorUnitarioOriginal";


/***************************************************************************************************
ROTINA PRINCIPAL
****************************************************************************************************/

camposContratacao = "id, processoAdministrativo(id, numeroProcesso,dataProcesso, parametroExercicio(exercicio)), entidade(id,nome), numeroTermo, ano, dataAssinatura, valorOriginal, valorAditivos, valorSolFornec, fornecedor(pessoa(nome, cpfCnpj)), tipoInstrumento(descricao)"

fonteContratacoes = Dados.contratos.v1.contratacoes;

dadosContratacoes = fonteContratacoes.busca(criterio: critCont, campos: camposContratacao);

//percorrer(dadosContratacoes) { contratacao ->

for (contratacao in dadosContratacoes) {
  
  temItem = "NAO"
  critItensCont = "contratacao.id = $contratacao.id and contratacao.entidade.id in ($p_entidade)";
  
  if(p_contratacoes){
    critItensCont = (critItensCont)
  }
  
  
  dadosItensContratacoes = fonteItensContratacoes.busca(criterio: critItensCont, campos: camposItensContratacoes);
  
  // Busca os dados iniciais de itens de contratações
  
  //percorrer(dadosItensContratacoes){ i ->
  for (i in dadosItensContratacoes) {
    
    temItem = "SIM"
    dProcesso = i.contratacao?.processoAdministrativo?.dataProcesso?:""
    iAnoProc = i.contratacao?.processoAdministrativo?.parametroExercicio?.exercicio?:0
    
    idEntidade = i.contratacao.entidade.id;
    nomeEntidade = i.contratacao.entidade.nome;
    idItem = i.material.id;
    idContratacao = i.contratacao.id;
    termoContratacao = i.contratacao.numeroTermo + "/" + i.contratacao.ano;
    tipoInstrumento = i.contratacao.tipoInstrumento.descricao;
    processoAdm = i.contratacao.processoAdministrativo.numeroProcesso?(i.contratacao.processoAdministrativo.numeroProcesso + "/" + iAnoProc):"-"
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
        valorContratacao: (quantidade * valorUnitario) + vlAditivo,
        fornecedor: i.contratacao.fornecedor.pessoa.cpfCnpj
      ]
    }    
    // Dados a serem inseridos no contrato
    chave = [
      idEntidade: idEntidade,
      idContratacao: idContratacao,
      idItem: idItem,
      numeroItem: numeroItem
    ];
    
    if(mapaDados[chave]){
      
    } else{
      mapaDados[chave] = [
        entidade: nomeEntidade,
        contratacao: termoContratacao,
        dataContratacao: dataAssinaturaContratacao,
        processo: processoAdm,
        tipoInstrumento: tipoInstrumento,
        dataProcesso: dataProcesso,
        fornecedor: fornecedor,
        numeroItem: numeroItem,
        descItem: descItem,
        quantidade: quantidade,
        valorUnitario: valorUnitario, 
        qtdAditivo: qtdAditivo, 
        vlAditivo: vlAditivo, 
        qtdSolFornec: qtdSolFornec,
        vlSolForcen: vlSolForcen,
        // listaAditivos: listaAditivos.join(', '),
        contratacaoItemId: contratacaoItemId
      ];
    }
  }
  //imprimir "tem item: $temItem // pListarSemItens = $pListarSemItens"  
  if (temItem == 'NAO' && pListarSemItens == 'SIM'){
    dProcesso = contratacao?.processoAdministrativo?.dataProcesso?:""
    iAnoProc = contratacao?.processoAdministrativo?.parametroExercicio?.exercicio?:0
    
    idEntidade = contratacao.entidade.id;
    nomeEntidade = contratacao.entidade.nome;
    idItem = 0
    idContratacao = contratacao.id;
    termoContratacao = contratacao.numeroTermo + "/" + contratacao.ano;
    processoAdm = contratacao.processoAdministrativo.numeroProcesso?(contratacao.processoAdministrativo.numeroProcesso + "/" + iAnoProc):"-"
    tipoInstrumento = contratacao.tipoInstrumento.descricao;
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
        valorContratacao: contratacao.valorOriginal + contratacao.valorAditivos,
        fornecedor: contratacao.fornecedor.pessoa.cpfCnpj
      ]
    } 
    
    // Dados a serem inseridos no contrato
    chave = [
      idEntidade: idEntidade,
      idContratacao: idContratacao,
      idItem: idItem,
      numeroItem: numeroItem
    ];
    
    if(mapaDados[chave]){
      
    } else{
      mapaDados[chave] = [
        entidade: nomeEntidade,
        contratacao: termoContratacao,
        dataContratacao: dataAssinaturaContratacao,
        processo: processoAdm,
        tipoInstrumento: tipoInstrumento,
        dataProcesso: dataProcesso,
        fornecedor: fornecedor,
        numeroItem: numeroItem,
        descItem: descItem,
        quantidade: quantidade,
        valorUnitario: valorUnitario, 
        qtdAditivo: qtdAditivo, 
        vlAditivo: vlAditivo, 
        qtdSolFornec: qtdSolFornec,
        vlSolForcen: vlSolForcen,
        // listaAditivos: listaAditivos.join(', '),
        contratacaoItemId: contratacaoItemId
      ];
    }  
  }  
}

mapaContratacoes.each{k,v ->
  imprimir 'v: ' + v
  //imprimir "contratoID: "+k
  listaEmpenhos = []
  listaIdsEmpenhos = []
  valorEmpenhado = 0.00
  valorLiquidado = 0.00
  valorPago = 0.00
  
  
  fonteDesdobramentos = Dados.contratos.v1.interacoesContabilidade.desdobramentos;
  filtroDesdobramentos = "empenhoContabil.integracaoContabil.contratacao.id = $k and situacao in ('CONTABILIZADO_MANUALMENTE','CONTABILIZADO_AUTOMATICAMENTE')"
  dadosDesdobramentos = fonteDesdobramentos.busca(criterio: filtroDesdobramentos,campos: "empenhoContabilidade(entidade(id), numeroEmpenho, id, anoEmpenho, valorEmpenho), interacaoContabilidade(fornecedor(pessoa(nome)), contratacao(numeroProcesso, anoProcesso))")
  
  percorrer (dadosDesdobramentos) { itemDesdobramentos ->
    imprimir 'aqui: ' + itemDesdobramentos
    listaEmpenhos << [
      id: itemDesdobramentos.empenhoContabilidade.id,
      numero: itemDesdobramentos.empenhoContabilidade.numeroEmpenho,
      ano: itemDesdobramentos.empenhoContabilidade.anoEmpenho,
      entidade: itemDesdobramentos.empenhoContabilidade.entidade.id
    ]
    
    listaIdsEmpenhos << itemDesdobramentos.empenhoContabilidade.id
    
    
  }
  
  
  fonteEmpenhos = Dados.contabilidade.v1.empenhos;
  
  filtroEmpenhos = "entidade.id = $p_entidade "
  
  /*if (!listaEmpenhos.isEmpty()){
    filtroEmpenhos += " and id not in (${listaEmpenhos.join(', ')})"
  }*/
  
  if (v.numeroContratacao != 0){
    filtroEmpenhosContratacao = filtroEmpenhos + " and (credor.credorJuridica.pessoaJuridica.cnpj = $v.fornecedor or credor.credorFisica.pessoaFisica.cpf = $v.fornecedor) and ((contrato.numeroContratacao = $v.numeroContratacao and contrato.anoContratacao = $v.anoContratacao) or (processoAdministrativo.contrato.numeroContratacao = $v.numeroContratacao and processoAdministrativo.contrato.anoContratacao = $v.anoContratacao))"
  }

  imprimir 'filtroEmpenhosContratacao: ' + filtroEmpenhosContratacao
  dadosEmpenhos = fonteEmpenhos.busca(criterio: filtroEmpenhosContratacao, campos: "id, entidade(id), credor(nome), valor, exercicio(ano), numero, exercicio(ano)").each{ itemEmpenhos ->
    
    if (!listaIdsEmpenhos.isEmpty() && itemEmpenhos.id in listaIdsEmpenhos){
      return
    }
    imprimir 'aqui2'
    listaEmpenhos << [
      id: itemEmpenhos.id,
      numero: itemEmpenhos.numero,
      ano: itemEmpenhos.exercicio.ano,
      entidade: itemEmpenhos.entidade.id
    ]
  }
  
  /*if (v.numeroContratacao != 0){
    filtroEmpenhosProcAdmin = filtroEmpenhos + " and processoAdministrativo.contrato.numeroContratacao = $v.numeroContratacao and processoAdministrativo.contrato.anoContratacao = $v.anoContratacao and (credor.credorJuridica.pessoaJuridica.cnpj = $v.fornecedor or credor.credorFisica.pessoaFisica.cpf = $v.fornecedor)"
  }

  imprimir 'filtroEmpenhosProcAdmin: ' + filtroEmpenhosProcAdmin
  
  dadosEmpenhos = fonteEmpenhos.busca(criterio: filtroEmpenhosProcAdmin, campos: "id, credor(nome), numero, valor, exercicio(ano), numero, exercicio(ano)").each{ itemEmpenhos ->
    
    if (!listaEmpenhos.isEmpty() && itemEmpenhos.id in listaEmpenhos){
      return
    }
    
    listaEmpenhos << itemEmpenhos.id
  }*/
  
  imprimir 'listaEmpenhos: ' + listaEmpenhos
  
  if (!listaEmpenhos.isEmpty()){
    listaEmpenhos.unique().each{ empen ->
      fonteMovimentacaoBalanceteMensalDespesa = Dados.contabilidade.v1.balanceteAnualEmpenhos;
      
      //filtroMovimentacaoBalanceteMensalDespesa = "empenho.id in (${idEmps.join(', ')})"
      filtroMovimentacaoBalanceteMensalDespesa = "entidade.id = ${empen.entidade} and empenho.numeroCadastro.numero = ${empen.numero} and exercicio.ano = ${empen.ano}" //exercicio filtrando diretamente dentro da fonte, pois não tem filtro pro exercicio do empenho, apenas movimento
        
      imprimir 'filtroMovimentacaoBalanceteMensalDespesa: ' + filtroMovimentacaoBalanceteMensalDespesa
      
      dadosMovimentacaoBalanceteMensalDespesa = fonteMovimentacaoBalanceteMensalDespesa.busca(criterio: filtroMovimentacaoBalanceteMensalDespesa,campos: "valorEmpenhado, valorEmLiquidacao, valorLiquidado, valorPago").each{ itemMovimentacaoBalanceteMensalDespesa ->

        imprimir 'mov: ' + itemMovimentacaoBalanceteMensalDespesa
        valorEmpenhado += itemMovimentacaoBalanceteMensalDespesa.valorEmpenhado
        valorLiquidado += itemMovimentacaoBalanceteMensalDespesa.valorLiquidado
        valorPago += itemMovimentacaoBalanceteMensalDespesa.valorPago
      }
    }
  }
  
  mapaContratacoes[k].put("valorLiquidado", valorLiquidado)
  mapaContratacoes[k].put("valorEmpenhado", valorEmpenhado)
  mapaContratacoes[k].put("valorPago", valorPago)
  mapaContratacoes[k].put("saldoContratar", v.valorContratacao - valorEmpenhado)
}

mapaDados = mapaDados.sort{a, b -> a.value.get('contratacao') <=> b.value.get('contratacao') ?: a.value.get('processo') <=> b.value.get('processo') }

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
  
  fonte.inserirLinha(
    entidade: v.entidade,
    contratacao: v.contratacao,
    dataContratacao: v.dataContratacao,
    processo: v.processo,
    tipoInstrumento: v.tipoInstrumento,
    dataProcesso: v.dataProcesso,
    fornecedor: v.fornecedor,
    numeroItem: v.numeroItem,
    descItem: v.descItem,
    quantidade: v.quantidade,
    valorUnitario: v.valorUnitario, 
    qtdAditivo: v.qtdAditivo, 
    vlAditivo: v.vlAditivo, 
    qtdSolFornec: v.qtdSolFornec,
    vlSolForcen: v.vlSolForcen,
    listaAditivos: listaAditivos.join(', '),
    resumoEmpenho: lista
  );
}


/***************************************************************************************************
FINALIZA SCRIPT
****************************************************************************************************/

retornar fonte;
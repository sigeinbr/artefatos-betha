// Gera a definição da fonte de dados dinâmica
esquema = [
  contratacao_entidade_nome: Esquema.caracter,
  contratacao_entidade_cnpj: Esquema.caracter,
  contratacao_entidade_bairro: Esquema.caracter,
  contratacao_entidade_endereco: Esquema.caracter,
  contratacao_entidade_complemento: Esquema.caracter,
  contratacao_entidade_numero: Esquema.caracter,
  contratacao_entidade_email: Esquema.caracter,
  contratacao_entidade_site: Esquema.caracter,
  contratacao_entidade_cep: Esquema.caracter,
  contratacao_entidade_id: Esquema.inteiro,
  contratacao_entidade_telefone: Esquema.caracter,
  contratacao_entidade_nomeEstado: Esquema.caracter,
  contratacao_entidade_nomeMunicipio: Esquema.caracter,
  contratacao_exercicio: Esquema.inteiro,
  contratacao_ano_processo: Esquema.inteiro,
  contratacao_fornecedor_id: Esquema.inteiro,
  contratacao_fornecedor_pessoa_nome: Esquema.caracter,
  contratacao_fornecedor_pessoa_cpfCnpj: Esquema.caracter,
  contratacao_id: Esquema.inteiro,
  contratacao_numeroProcesso: Esquema.inteiro,
  contratacao_numeroTermo: Esquema.inteiro,
  contratacao_processoAdministrativo_id: Esquema.inteiro,
  contratacao_sequencial: Esquema.inteiro,
  contratacao_tipoControleSaldo: Esquema.caracter,
  contratacao_origem: Esquema.caracter,
  contratacao_valorAditivos: Esquema.numero,
  contratacao_aditivos: Esquema.caracter,
  contratacao_apostilamento: Esquema.caracter,
  contratacao_valorSolFornec: Esquema.numero,
  especificacao_descricao: Esquema.caracter,
  especificacao_id: Esquema.inteiro,
  especificacao_material_descricao: Esquema.caracter,
  especificacao_material_id: Esquema.inteiro,
  especificacao_material_unidadeMedida_simbolo: Esquema.caracter,
  id: Esquema.inteiro,
  material_id: Esquema.inteiro,
  numero: Esquema.inteiro,
  qtdAditivo: Esquema.numero,
  qtdSolFornec: Esquema.numero,
  quantidade: Esquema.numero,
  valorTotal: Esquema.numero,
  valorUnitarioPercentual: Esquema.numero,
  vlAditivo: Esquema.numero,
  vlTotalApostilamento: Esquema.numero,
  vlSolFornec: Esquema.numero,
  qtdeRec: Esquema.numero,
  valorRec: Esquema.numero,
  valorApostilamento: Esquema.numero,
  entidadePA: Esquema.caracter,
  foiReajustado: Esquema.caracter,
  organograma: Esquema.caracter,
  descricaoOrganograma: Esquema.caracter,
  ordemOrganograma: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);


contextoExecucao.idEntidade;

// Organiza os parâmetros recebidos;
p_entidadeId      = (parametros?.p_entidadeId?.selecionado?.valor?:contextoExecucao.idEntidade).toLong();
p_entidadeIdContrato    = parametros.p_entidadeIdContrato?.selecionados?.valor?:nulo;
p_ano              = parametros?.p_ano?.valor?:nulo;
p_processo = parametros?.p_processo?.valor?:nulo;
p_item = parametros?.p_item?.selecionados?.valor?:nulo;
p_fornecedor = parametros?.p_fornecedor?.selecionados?.valor?:nulo;
p_dataInicial = parametros.p_dataInicial.valor;
p_dataFinal = parametros.p_dataFinal.valor;
pEntidadeContexto = parametros.pEntidadeContexto.selecionado.valor?:""
p_contratacao = parametros?.p_contratacao?.valor?:nulo;
pNumDespesa = parametros.pNumDespesa?.selecionados?.valor?:nulo;
p_organograma = parametros?.p_organograma?.selecionados?.valor?:nulo;

// Ids dos organogramas escolhidos no filtro (o parâmetro entrega o id; vazio = sem filtro)
listaOrganograma = []
se(p_organograma) {
  p_organograma.each { listaOrganograma << it.toString() }
}

// Diagnóstico: com o filtro informado, emite uma linha para cada divisão que não passou no filtro
debugOrganograma = false


//Formatação de datas
se(p_dataInicial) {
  parametroDtIni = Datas.data(p_dataInicial.ano, p_dataInicial.mes, p_dataInicial.dia).formatar('yyyy-MM-dd');
} senao {
  parametroDtIni = Datas.data(1800,01,01).formatar('yyyy-MM-dd');
}

se(p_dataFinal){
  parametroDtFim = Datas.data(p_dataFinal.ano, p_dataFinal.mes, p_dataFinal.dia).formatar('yyyy-MM-dd');
} senao {
  parametroDtFim =  Datas.hoje();
}

//BUSCA PRINCIPAL
bItensContratacao = Dados.contratos.v1.contratacoes.itens;

// Divisão dos itens da contratação por organograma
fonteDivisaoOrganograma = Dados.contratos.v1.saldoitemcontratoorganograma;
mapaContratacaoComDivisao = [:]

// Configura as variáveis advindas de parâmetros de seleção múltipla
/*
listaEntidadesProcParam = []
if(p_entidadeId) { 
p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 

(p_entidadeId.tokenize(',')).each{p ->
listaEntidadesProcParam << p.toLong()
}
}*/

listaEntidadesContratos = []
if(p_entidadeIdContrato) { 
  p_entidadeIdContrato = ("" + p_entidadeIdContrato).expressao(~/[\[\]]/).substituirPor(""); 
  
  (p_entidadeIdContrato.tokenize(',')).each{p ->
    listaEntidadesContratos << p.toLong()
  }
}

se(p_item) { 
  p_item = ("" + p_item).expressao(~/[\[\]]/).substituirPor(""); 
}

se(p_fornecedor) { 
  p_fornecedor = ("" + p_fornecedor).expressao(~/[\[\]]/).substituirPor(""); 
}

// Declaração de demais variáveis utilizadas na lógica

criteriosItens = "(contratacao.ano > 1800 or contratacao.ano is null)";
filtroDespesas =  "(contratacao.ano > 1800 or contratacao.ano is null)"

if(pEntidadeContexto == 'sim' && contextoExecucao.idEntidade) {
  criteriosItens += " and contratacao.entidade.id = $contextoExecucao.idEntidade";
  filtroDespesas += " and entidade.id = $contextoExecucao.idEntidade";
}else{
  if(p_entidadeIdContrato){
    criteriosItens += " and contratacao.entidade.id in ($p_entidadeIdContrato)";
    filtroDespesas += " and entidade.id in ($p_entidadeIdContrato)";
  }
  
}

se(p_ano) {
  criteriosItens += " and contratacao.anoProcesso = $p_ano";
  filtroDespesas += " and contratacao.anoProcesso = $p_ano";
}

se(p_processo) {
  criteriosItens += " and contratacao.numeroProcesso = $p_processo";
  filtroDespesas += " and contratacao.numeroProcesso = $p_processo";
}

se(p_contratacao) {
  criteriosItens += " and contratacao.sequencial = $p_contratacao";
  filtroDespesas += " and contratacao.sequencial = $p_contratacao";
}

se(p_item) {
  criteriosItens += " and material.id in ($p_item)";
}

se(p_fornecedor) {
  criteriosItens += " and contratacao.fornecedor.id in ($p_fornecedor)";
}

idsDespesasValidas = []

se(pNumDespesa){
  filtroDespesas += " and despesa.numeroDespesa in (${pNumDespesa.join(', ')})" //TODO criar parâmetro
  
  fonteDespesas = Dados.contratos.v1.contratacoes.despesas;
  idsDespesasValidas = fonteDespesas.busca(criterio: filtroDespesas, campos: "contratacao(id)").collect{ it.contratacao.id }
}

// fim teste

// Lista os campos necessários no retorno da busca
camposItens = "contratacao(processoAdministrativo(formaEspecial), entidadePA(id,nome),ano, anoProcesso, id, numeroProcesso, numeroTermo, sequencial, tipoControleSaldo, origem, valorAditivos, valorSolFornec), contratacao(entidade(nome, cnpj, bairro, endereco, complemento, numero, email, site, cep, id, telefone, nomeEstado, nomeMunicipio)), contratacao(processoAdministrativo(id)), contratacao(fornecedor(id,pessoa(nome,cpfCnpj))), especificacao(descricao, id, material(descricao, id, unidadeMedida(simbolo))), material(id, descricao), id, numero, qtdAditivo, qtdSolFornec, quantidade, valorTotal, valorUnitarioPercentual, vlAditivo, vlSolFornec";

// Faz a ordenação do resultado da busca
ordenacaoItens = "contratacao.entidade.id asc, contratacao.numeroProcesso asc, contratacao.id asc, numero asc";

(!idsDespesasValidas.isEmpty() ? idsDespesasValidas : [-1]).collate(100).each{ idsContratacoes ->
  
  if(pNumDespesa){
    criteriosItens += " and contratacao.id in (${idsContratacoes.join(', ')})"
  }

  //INICIAR PERCORRER PRINCIPAL DOS ITENS DA CONTRATAÇÃO 
  percorrer(bItensContratacao.busca(criterio: criteriosItens, campos: camposItens, ordenacao: ordenacaoItens)) { bItensContratacao ->
   
    
    se (bItensContratacao.contratacao.entidadePA.id != p_entidadeId && bItensContratacao.contratacao.origem.equals("PROCESSO_ADMINISTRATIVO")) {
      continuar(); 
    }
    
    contratacao_entidade_nome = bItensContratacao.contratacao.entidade.nome?:"";
    contratacao_entidade_cnpj = formataCpfCnpj(bItensContratacao.contratacao.entidade.cnpj);
    contratacao_entidade_bairro = bItensContratacao.contratacao.entidade.bairro?:"";
    contratacao_entidade_endereco = bItensContratacao.contratacao.entidade.endereco?:"";
    contratacao_entidade_complemento = bItensContratacao.contratacao.entidade.complemento?:"";
    contratacao_entidade_numero = bItensContratacao.contratacao.entidade.numero?:"";
    contratacao_entidade_email = bItensContratacao.contratacao.entidade.email?:"";
    contratacao_entidade_site = bItensContratacao.contratacao.entidade.site?:"";
    contratacao_entidade_cep = formataCep(bItensContratacao.contratacao.entidade.cep);
    contratacao_entidade_id = bItensContratacao.contratacao.entidade.id?:"";
    contratacao_entidade_telefone = formataTelefone(bItensContratacao.contratacao.entidade.telefone);
    contratacao_entidade_nomeEstado = bItensContratacao.contratacao.entidade.nomeEstado?:"";
    contratacao_entidade_nomeMunicipio = bItensContratacao.contratacao.entidade.nomeMunicipio?:"";
    contratacao_exercicio = bItensContratacao.contratacao.ano?:0;
    contratacao_ano_processo = bItensContratacao.contratacao.anoProcesso?:0;
    contratacao_fornecedor_id = bItensContratacao.contratacao.fornecedor.id?:"";
    contratacao_fornecedor_pessoa_nome = bItensContratacao.contratacao.fornecedor.pessoa.nome?:"";
    contratacao_fornecedor_pessoa_cpfCnpj = bItensContratacao.contratacao.fornecedor.pessoa.cpfCnpj?:"";
    contratacao_id = bItensContratacao.contratacao.id?:"";
    contratacao_numeroProcesso = bItensContratacao.contratacao.numeroProcesso?:0;
    contratacao_numeroTermo = bItensContratacao.contratacao.numeroTermo?:0;
    contratacao_processoAdministrativo_id = bItensContratacao.contratacao.processoAdministrativo.id?:0;
    contratacao_sequencial = bItensContratacao.contratacao.sequencial?:0;
    contratacao_tipoControleSaldo = bItensContratacao.contratacao.tipoControleSaldo?:"";
    contratacao_origem = bItensContratacao.contratacao.origem?:"";
    contratacao_valorAditivos = bItensContratacao.contratacao.valorAditivos?:0.0;
    contratacao_valorSolFornec = bItensContratacao.contratacao.valorSolFornec?:0.0;
    especificacao_descricao = bItensContratacao.especificacao.descricao?:"";
    especificacao_id = bItensContratacao.especificacao.id?:"";
    especificacao_material_descricao = bItensContratacao.especificacao.material.descricao?:"";
    especificacao_material_id = bItensContratacao.especificacao.material.id?:0;
    especificacao_material_unidadeMedida_simbolo = bItensContratacao.especificacao.material.unidadeMedida.simbolo?:"";
    id = bItensContratacao.id?:"";
    material_id = bItensContratacao.material.id?:"";
    numero = bItensContratacao.numero?:0;
    qtdAditivo = bItensContratacao.qtdAditivo?:0.0;
    qtdSolFornec = bItensContratacao.qtdSolFornec?:0.0;
    quantidade = bItensContratacao.quantidade?:0.0;
    valorTotal = bItensContratacao.valorTotal?:0.0;
    valorUnitarioPercentual = bItensContratacao.valorUnitarioPercentual?:0.0;
    vlAditivo = bItensContratacao.vlAditivo?:0.0;
    vlSolFornec = bItensContratacao.vlSolFornec?:0.0;
    entidadePA = bItensContratacao.contratacao.entidadePA.nome
    vlTotalApostilamento = 0.0
    valorItemUltimoApostila = 0.0
    contratacao_apostilamento = []
    foiReajustado = false
    
    
    
    
    fonteItens = Dados.contratos.v1.solicitacoesFornecimento.itens;
    
    if(bItensContratacao.contratacao.processoAdministrativo.formaEspecial.equals("MAIOR_DESCONTO_TABELA")){
      dadosItens = fonteItens.busca(criterio: "solicitacaoFornecimento.contratacao.id = $contratacao_id", campos: "valorTotalAnulado, quantidadeTotalAnulada, entidade(id), quantidade, valorTotal, material(id, descricao), solicitacaoFornecimento(contratacao(anoProcesso, numeroProcesso), situacao, contratacaoItem(material(id, descricao)))").each{ itemItens ->

        if(itemItens.solicitacaoFornecimento.contratacaoItem.material.id == material_id){
          qtdSolFornec += (itemItens.quantidade - itemItens.quantidadeTotalAnulada)
          vlSolFornec += (itemItens.valorTotal - itemItens.valorTotalAnulado)
        }

      }
    }
    
    //COM-54548 - Desconsiderar valor de SF Repactuada
    dadosItens = fonteItens.busca(criterio: "solicitacaoFornecimento.contratacao.id = $contratacao_id", campos: "valorTotalAnulado, quantidadeTotalAnulada, quantidade, valorTotal, solicitacaoFornecimento(repactuacao, contratacaoItem(material(id)))").each{ itemItens ->
        imprimir itemItens
        if(itemItens.solicitacaoFornecimento.repactuacao && itemItens.solicitacaoFornecimento.contratacaoItem.material.id == material_id){
          qtdSolFornec -= (itemItens.quantidade - itemItens.quantidadeTotalAnulada)
          vlSolFornec -= (itemItens.valorTotal - itemItens.valorTotalAnulado)
        }
      }
    
    idContratacao = bItensContratacao.contratacao.id;
    numeroItem = bItensContratacao.numero;
    
    qtdeRec = 0.0;
    valorRec = 0.0;
    recQtdPorOrg = [:];
    recVlPorOrg = [:];

    //Início da busca pela da data do recebimento
    dadosFonteRecebimentos = Dados.contratos.v1.solicitacoesFornecimento.recebimentos;
    
    //Configuração dos filtros da busca de recebimentos
    criterioRecebimentos = "solicitacaoFornecimento.contratacao.id = $idContratacao";
    se(p_dataInicial){
      se(p_dataFinal){
        criterioRecebimentos +=	" and ((dataDefinitiva >= $parametroDtIni and dataDefinitiva <= $parametroDtFim) or (dataProvisoria >= $parametroDtIni and dataProvisoria <= $parametroDtFim))";
      }
    }
    
    camposRecebimentos = "id";
    
    ordenacaoRecebimentos = "dataDefinitiva asc, dataProvisoria asc";
    
    // Início do percorrer de recebimentos
    percorrer (dadosFonteRecebimentos.busca(criterio: criterioRecebimentos, campos: camposRecebimentos, ordenacao: ordenacaoRecebimentos)) {bFonteRecebimentos ->
      
      idRecebimento = bFonteRecebimentos.id;
      
      //Busca os Itens do recebimento
      bItensRec = Dados.contratos.v1.solicitacoesFornecimento.recebimentos.itens;
      
      if(bItensContratacao.contratacao.processoAdministrativo.formaEspecial.equals("MAIOR_DESCONTO_TABELA")){
        criteriosItensRec = "solicitacaoFornecimentoRecebimento.id = $idRecebimento"
      }else{
        criteriosItensRec = "solicitacaoFornecimentoRecebimento.id = $idRecebimento and solicitacaoFornecimentoItem.numero = $numeroItem";
      }
   
      camposItensRec = "quantidade, valorTotal, solicitacaoFornecimentoRecebimento(solicitacaoFornecimento(repactuacao, organograma(numero)))";
      ordenacaoItensRec = "solicitacaoFornecimentoItem.numero asc";
  
      //Início do percorrer Itens do Recebimento
      percorrer(bItensRec.busca(criterio: criteriosItensRec, campos: camposItensRec, ordenacao: ordenacaoItensRec)) { bItensRec ->
        if(!bItensRec.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.repactuacao){
          qtdeRec = qtdeRec + bItensRec.quantidade;
          valorRec = valorRec + bItensRec.valorTotal;

          // O recebimento segue o organograma da SF
          orgRec = bItensRec.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.organograma.numero?.toString() ?: "";
          recQtdPorOrg[orgRec] = (recQtdPorOrg[orgRec] ?: 0.0) + (bItensRec.quantidade ?: 0.0);
          recVlPorOrg[orgRec] = (recVlPorOrg[orgRec] ?: 0.0) + (bItensRec.valorTotal ?: 0.0);
        }
      }//Fim do percorrer Itens do Recebimento 
    }// Fim do percorrer de recebimentos
    // Inicio do percorrer aditivos vinculados
    fonteAditivos = Dados.contratos.v1.contratacoes.aditivos;
    contratacao_aditivos = fonteAditivos.busca(criterio: "contratacao.id = $idContratacao", campos: "sequencial").collect{it.sequencial}.join(', ')
    // Fim do percorrer aditivos vinculados
    
    // Início do percorrer aditivos de supressão/reajuste
    fonteItens = Dados.contratos.v1.contratacoes.aditivos.itens;
    
    criterioAditivo = "aditivo.contratacao.id = $idContratacao and contratacaoItem.numero = $numeroItem and aditivo.tipoAditivo.classificacao in ('REAJUSTE', 'SUPRESSAO')"
    dataUltimoAditivoReajuste = ""
    dadosItens = fonteItens.busca(ordenacao: "aditivo.dataAditivo asc", criterio: criterioAditivo, campos: "valorTotal, valorItem, quantidade, aditivo(dataAditivo, tipoAditivo(classificacao))").each{ itemAditivo ->
  
      if(!itemAditivo.aditivo.tipoAditivo.classificacao.equals("SUPRESSAO")){
        //vlAditivo += itemAditivo.valorTotal
        //qtdAditivo += itemAditivo.quantidade
        valorUnitarioPercentual = itemAditivo.valorItem
        foiReajustado = true
        dataUltimoAditivoReajuste = itemAditivo.aditivo.dataAditivo
      }else{
        vlAditivo -= itemAditivo.valorTotal
        qtdAditivo -= itemAditivo.quantidade
      }
      
      
    }// Fim do percorrer de aditivos
  
    // Início do percorrer apostilamentos
    fonteItensApostilamento = Dados.contratos.v1.contratacoes.apostilamentos.itens;

    criterioApostilamentos = "apostilamento.contratacao.id = $idContratacao and contratacaoItem.numero = $numeroItem"
    
    dadosItensApostilamento = fonteItensApostilamento.busca(ordenacao: "apostilamento.dataApostilamento asc", criterio: criterioApostilamentos, campos: "apostilamento(sequencial, tipoApostilamento(classificacao), dataApostilamento), valorItem, valorDiferencaItem").each{ itemApostilamento ->
      
      if(itemApostilamento.apostilamento.tipoApostilamento.classificacao == 'REAJUSTE_PRECO' && (dataUltimoAditivoReajuste == "" || (dataUltimoAditivoReajuste && dataUltimoAditivoReajuste < itemApostilamento.apostilamento.dataApostilamento))){
        valorUnitarioPercentual = itemApostilamento.valorItem
        foiReajustado = true
      }
      
      vlTotalApostilamento += itemApostilamento.valorDiferencaItem
      valorItemUltimoApostila = itemApostilamento.valorItem 
      contratacao_apostilamento << itemApostilamento.apostilamento.sequencial
      
    }
    // Fim do percorrer de apostilamentos
    
    
    linhaBase = [
      contratacao_entidade_nome: contratacao_entidade_nome,
      contratacao_entidade_cnpj: contratacao_entidade_cnpj,
      contratacao_entidade_bairro: contratacao_entidade_bairro,
      contratacao_entidade_endereco: contratacao_entidade_endereco,
      contratacao_entidade_complemento: contratacao_entidade_complemento,
      contratacao_entidade_numero: contratacao_entidade_numero,
      contratacao_entidade_email: contratacao_entidade_email,
      contratacao_entidade_site: contratacao_entidade_site,
      contratacao_entidade_cep: contratacao_entidade_cep,
      contratacao_entidade_id: contratacao_entidade_id,
      contratacao_entidade_telefone: contratacao_entidade_telefone,
      contratacao_entidade_nomeEstado: contratacao_entidade_nomeEstado,
      contratacao_entidade_nomeMunicipio: contratacao_entidade_nomeMunicipio,
      contratacao_exercicio: contratacao_exercicio,
      contratacao_ano_processo: contratacao_ano_processo,
      contratacao_fornecedor_id: contratacao_fornecedor_id,
      contratacao_fornecedor_pessoa_nome: contratacao_fornecedor_pessoa_nome,
      contratacao_fornecedor_pessoa_cpfCnpj: contratacao_fornecedor_pessoa_cpfCnpj,    
      contratacao_id: contratacao_id,
      contratacao_numeroProcesso: contratacao_numeroProcesso,
      contratacao_numeroTermo: contratacao_numeroTermo,
      contratacao_processoAdministrativo_id: contratacao_processoAdministrativo_id,
      contratacao_sequencial: contratacao_sequencial,
      contratacao_tipoControleSaldo: contratacao_tipoControleSaldo,
      contratacao_origem: contratacao_origem,
      contratacao_aditivos: contratacao_aditivos,
      contratacao_apostilamento: contratacao_apostilamento.join(', '),
      contratacao_valorAditivos: contratacao_valorAditivos,	
      contratacao_valorSolFornec: contratacao_valorSolFornec,
      especificacao_descricao: especificacao_descricao,
      especificacao_id: especificacao_id,
      especificacao_material_descricao: especificacao_material_descricao,
      especificacao_material_id: especificacao_material_id,
      especificacao_material_unidadeMedida_simbolo: especificacao_material_unidadeMedida_simbolo,
      id: id,
      material_id: material_id,
      numero: numero,	
      qtdAditivo: qtdAditivo,
      qtdSolFornec: qtdSolFornec,
      quantidade: quantidade,
      valorTotal: valorTotal,
      valorUnitarioPercentual: valorUnitarioPercentual,
      vlAditivo: vlAditivo,
      vlTotalApostilamento: vlTotalApostilamento,
      vlSolFornec: vlSolFornec,
      qtdeRec: qtdeRec,
      valorRec: valorRec,
      valorApostilamento: valorItemUltimoApostila,
      entidadePA: entidadePA,
      foiReajustado: foiReajustado,
      organograma: "",
      descricaoOrganograma: "",
      ordemOrganograma: ""

    ]

    // Início da divisão por organograma
    // A contratação "tem divisão" quando algum item dela possui divisão por organograma
    if (!mapaContratacaoComDivisao.containsKey(idContratacao)) {
      mapaContratacaoComDivisao[idContratacao] = fonteDivisaoOrganograma.busca(criterio: "contratacaoitem.contratacao.id = $idContratacao", campos: "id").size() > 0
    }
    contratacaoComDivisao = mapaContratacaoComDivisao[idContratacao]

    divisoesItem = []
    se(contratacaoComDivisao) {
      divisoesItem = fonteDivisaoOrganograma.busca(criterio: "contratacaoitem.id = $id", campos: "quantidade, quantidadeAditivada, qtdAditivoSupressao, organograma(id, numero, descricao, configuracao(mascara))", ordenacao: "organograma.numero asc")
    }

    if (divisoesItem.size() > 0) {

      // Solicitado por organograma da SF (descontadas as anulações e as SFs repactuadas)
      solQtdPorOrg = [:]
      solVlPorOrg = [:]
      criterioSfOrg = "solicitacaoFornecimento.contratacao.id = $idContratacao"
      especial = bItensContratacao.contratacao.processoAdministrativo.formaEspecial.equals("MAIOR_DESCONTO_TABELA")
      se(!especial) {
        criterioSfOrg += " and numero = $numeroItem"
      }

      Dados.contratos.v1.solicitacoesFornecimento.itens.busca(criterio: criterioSfOrg, campos: "quantidade, valorTotal, quantidadeTotalAnulada, valorTotalAnulado, solicitacaoFornecimento(repactuacao, organograma(numero), contratacaoItem(material(id)))").each{ itemSfOrg ->
        if (itemSfOrg.solicitacaoFornecimento.repactuacao) {
          return
        }
        if (especial && itemSfOrg.solicitacaoFornecimento.contratacaoItem.material.id != material_id) {
          return
        }
        orgSf = itemSfOrg.solicitacaoFornecimento.organograma.numero?.toString() ?: ""
        solQtdPorOrg[orgSf] = (solQtdPorOrg[orgSf] ?: 0.0) + ((itemSfOrg.quantidade ?: 0.0) - (itemSfOrg.quantidadeTotalAnulada ?: 0.0))
        solVlPorOrg[orgSf] = (solVlPorOrg[orgSf] ?: 0.0) + ((itemSfOrg.valorTotal ?: 0.0) - (itemSfOrg.valorTotalAnulado ?: 0.0))
      }

      numerosDivididos = []

      // O apostilamento reajusta somente o saldo ainda disponível do item.
      // Calcula a base global antes de aplicar o filtro para que cada organograma
      // receba sempre a mesma parcela do valor do apostilamento.
      qtdDisponivelTotal = 0.0
      divisoesItem.each{ divisao ->
        numeroOrgDivisao = divisao.organograma.numero?.toString() ?: ""
        qtdDivisao = divisao.quantidade ?: 0.0
        qtdAditDivisao = (divisao.quantidadeAditivada ?: 0.0) - (divisao.qtdAditivoSupressao ?: 0.0)
        qtdDisponivelTotal += qtdDivisao + qtdAditDivisao - (solQtdPorOrg[numeroOrgDivisao] ?: 0.0)
      }

      divisoesItem.each{ divisao ->
        numOrg = divisao.organograma.numero?.toString() ?: ""
        numerosDivididos << numOrg

        if (listaOrganograma && !(divisao.organograma.id?.toString() in listaOrganograma)) {
          if (debugOrganograma) {
            fonte.inserirLinha(linhaBase + [
              descricaoOrganograma: "DEBUG filtro=${listaOrganograma} divisao=${numOrg} id=${divisao.organograma.id}".toString(),
              ordemOrganograma: "DBG" + numOrg
            ])
          }
          return
        }

        qtdOrg = divisao.quantidade ?: 0.0
        qtdAditOrg = (divisao.quantidadeAditivada ?: 0.0) - (divisao.qtdAditivoSupressao ?: 0.0)
        qtdDisponivelOrg = qtdOrg + qtdAditOrg - (solQtdPorOrg[numOrg] ?: 0.0)

        // Preserva os valores agregados da fonte oficial. Recalcular toda a
        // quantidade pelo último valor unitário aplicaria o reajuste também ao
        // que já foi solicitado antes do apostilamento.
        valorTotalOrg = quantidade != 0.0 ? (valorTotal * qtdOrg / quantidade) : 0.0
        vlAditivoOrg = qtdAditivo != 0.0 ? (vlAditivo * qtdAditOrg / qtdAditivo) : 0.0
        vlApostilamentoOrg = qtdDisponivelTotal != 0.0 ? (vlTotalApostilamento * qtdDisponivelOrg / qtdDisponivelTotal) : 0.0

        fonte.inserirLinha(linhaBase + [
          quantidade: qtdOrg,
          qtdAditivo: qtdAditOrg,
          valorTotal: valorTotalOrg,
          vlAditivo: vlAditivoOrg,
          vlTotalApostilamento: vlApostilamentoOrg,
          qtdSolFornec: solQtdPorOrg[numOrg] ?: 0.0,
          vlSolFornec: solVlPorOrg[numOrg] ?: 0.0,
          qtdeRec: recQtdPorOrg[numOrg] ?: 0.0,
          valorRec: recVlPorOrg[numOrg] ?: 0.0,
          organograma: getOrganograma(numOrg, divisao.organograma.configuracao.mascara),
          descricaoOrganograma: divisao.organograma.descricao ?: "",
          ordemOrganograma: numOrg
        ])
      }

      // SF ou recebimento com organograma fora da divisão do item: mantém o valor no grupo "Sem divisão por organograma"
      solForaQtd = 0.0
      solForaVl = 0.0
      recForaQtd = 0.0
      recForaVl = 0.0
      solQtdPorOrg.each{ k, v -> if (!(k in numerosDivididos)) { solForaQtd += v; solForaVl += solVlPorOrg[k] ?: 0.0 } }
      recQtdPorOrg.each{ k, v -> if (!(k in numerosDivididos)) { recForaQtd += v; recForaVl += recVlPorOrg[k] ?: 0.0 } }

      if (!listaOrganograma && (solForaQtd != 0.0 || solForaVl != 0.0 || recForaQtd != 0.0 || recForaVl != 0.0)) {
        fonte.inserirLinha(linhaBase + [
          quantidade: 0.0,
          qtdAditivo: 0.0,
          valorTotal: 0.0,
          vlAditivo: 0.0,
          vlTotalApostilamento: 0.0,
          qtdSolFornec: solForaQtd,
          vlSolFornec: solForaVl,
          qtdeRec: recForaQtd,
          valorRec: recForaVl,
          descricaoOrganograma: "Sem divisão por organograma",
          ordemOrganograma: "ZZZ"
        ])
      }

    } else if (contratacaoComDivisao) {
      // Item sem divisão numa contratação que tem divisão em outros itens
      if (!listaOrganograma) {
        fonte.inserirLinha(linhaBase + [
          descricaoOrganograma: "Sem divisão por organograma",
          ordemOrganograma: "ZZZ"
        ])
      }
    } else {
      // Contratação sem divisão: comportamento anterior, sem quebra por organograma
      if (!listaOrganograma) {
        fonte.inserirLinha(linhaBase)
      }
    }
    // Fim da divisão por organograma

    
  }// FIM DO PERCORRER PRINCIPAL
}

def getOrganograma(organograma, mascara) {
  if (!organograma || !mascara) return ""
  organograma.each {
    mascara = mascara.replaceFirst("#", it)
  }
  mascara = mascara.replaceAll(".#", "").replaceAll("#", "")
  return mascara
}

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

def formataCep(pCep) {
  if (pCep) {
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formataTelefone(pTelefone) {
  if (pTelefone) {
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    } else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
}

retornar fonte;

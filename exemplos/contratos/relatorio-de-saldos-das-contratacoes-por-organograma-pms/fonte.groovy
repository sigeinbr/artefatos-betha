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
  vlSolFornec: Esquema.numero,
  qtdeRec: Esquema.numero,
  valorRec: Esquema.numero,
  valorApostilamento: Esquema.numero,
  entidadePA: Esquema.caracter,
  numeroOrganograma: Esquema.caracter,
  nomeOrganograma: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

contextoExecucao.idEntidade;

// Organiza os parâmetros recebidos;
p_entidadeId      = (parametros?.p_entidadeId?.selecionado?.valor?:contextoExecucao.idEntidade).toLong();
p_entidadeIdContrato    = parametros?.p_entidadeIdContrato?.selecionados?.valor?:nulo;
p_ano              = parametros?.p_ano?.valor?:nulo;
//
p_organograma = parametros.p_organograma.selecionado.valor;
//
p_processo = parametros?.p_processo?.valor?:nulo;
p_item = parametros?.p_item?.selecionados?.valor?:nulo;
p_fornecedor = parametros?.p_fornecedor?.selecionados?.valor?:nulo;
p_dataInicial = parametros.p_dataInicial.valor;
p_dataFinal = parametros.p_dataFinal.valor;
pEntidadeContexto = parametros.pEntidadeContexto.selecionado.valor?:""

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

dadosSolicitacoesFornecimento = Dados.contratos.v1.solicitacoesFornecimento.busca(criterio: "organograma.numero = $p_organograma",campos: "contratacao(id),organograma(numero,descricao)")
percorrer (dadosSolicitacoesFornecimento) { itemSolicitacoesFornecimento ->
  
  
  //BUSCA PRINCIPAL
  bItensContratacao = Dados.contratos.v1.contratacoes.itens;
  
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
  
  
  if(pEntidadeContexto == 'sim' && contextoExecucao.idEntidade) {
    criteriosItens += " and contratacao.entidade.id = $contextoExecucao.idEntidade";
  }else{
    if(p_entidadeIdContrato){
      criteriosItens += " and contratacao.entidade.id in ($p_entidadeIdContrato)";
    }
    
  }
  
  se(p_ano) {
    criteriosItens += " and contratacao.anoProcesso = $p_ano";
  }
  
  se(p_processo) {
    criteriosItens += " and contratacao.numeroProcesso = $p_processo";
  }
  
  se(p_item) {
    criteriosItens += " and material.id in ($p_item)";
  }
  
  se(p_fornecedor) {
    criteriosItens += " and contratacao.fornecedor.id in ($p_fornecedor)";
  }
  
  
  criteriosItens += " and contratacao.id in ($itemSolicitacoesFornecimento.contratacao.id)";
  
  
  // Lista os campos necessários no retorno da busca
  camposItens = "contratacao(entidadePA(id,nome),ano, anoProcesso, id, numeroProcesso, numeroTermo, sequencial, tipoControleSaldo, origem, valorAditivos, valorSolFornec), contratacao(entidade(nome, cnpj, bairro, endereco, complemento, numero, email, site, cep, id, telefone, nomeEstado, nomeMunicipio)), contratacao(processoAdministrativo(id)), contratacao(fornecedor(id,pessoa(nome,cpfCnpj))), especificacao(descricao, id, material(descricao, id, unidadeMedida(simbolo))), material(id), id, numero, qtdAditivo, qtdSolFornec, quantidade, valorTotal, valorUnitarioPercentual, vlAditivo, vlSolFornec";
  
  // Faz a ordenação do resultado da busca
  ordenacaoItens = "contratacao.entidade.id asc, contratacao.numeroProcesso asc, contratacao.id asc, numero asc";
  
  //INICIAR PERCORRER PRINCIPAL DOS ITENS DA CONTRATAÇÃO 
  percorrer(bItensContratacao.busca(criterio: criteriosItens,campos: camposItens,ordenacao: ordenacaoItens)) { bItensContratacao ->
    
    //imprimir bItensContratacao
    
    se (bItensContratacao.contratacao.entidadePA.id != p_entidadeId) {
      continuar(); 
    }
    
    contratacao_entidade_nome = bItensContratacao.contratacao.entidade.nome?:"";
    contratacao_entidade_cnpj = bItensContratacao.contratacao.entidade.cnpj?:"";
    contratacao_entidade_bairro = bItensContratacao.contratacao.entidade.bairro?:"";
    contratacao_entidade_endereco = bItensContratacao.contratacao.entidade.endereco?:"";
    contratacao_entidade_complemento = bItensContratacao.contratacao.entidade.complemento?:"";
    contratacao_entidade_numero = bItensContratacao.contratacao.entidade.numero?:"";
    contratacao_entidade_email = bItensContratacao.contratacao.entidade.email?:"";
    contratacao_entidade_site = bItensContratacao.contratacao.entidade.site?:"";
    contratacao_entidade_cep = bItensContratacao.contratacao.entidade.cep?:"";
    contratacao_entidade_id = bItensContratacao.contratacao.entidade.id?:"";
    contratacao_entidade_telefone = bItensContratacao.contratacao.entidade.telefone?:"";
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
    
    fonteItensApostila = Dados.contratos.v1.contratacoes.apostilamentos.itens;
    
    filtroItensApostila = "apostilamento.contratacao.id = $contratacao_id and contratacaoItem.numero = $numero"
    
    valorItemUltimoApostila = fonteItensApostila.busca(criterio: filtroItensApostila,campos: "valorItem",ordenacao: "apostilamento.dataApostilamento desc", primeiro: true)?.valorItem?:0.0
    
    idContratacao = bItensContratacao.contratacao.id;
    numeroItem = bItensContratacao.numero;
    
    qtdeRec = 0.0;
    valorRec = 0.0;
    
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
      criteriosItensRec = "solicitacaoFornecimentoRecebimento.id = $idRecebimento and solicitacaoFornecimentoItem.numero = $numeroItem";
      camposItensRec = "quantidade, valorTotal";
      ordenacaoItensRec = "solicitacaoFornecimentoItem.numero asc";
      
      //Início do percorrer Itens do Recebimento
      percorrer(bItensRec.busca(criterio: criteriosItensRec,campos: camposItensRec,ordenacao: ordenacaoItensRec)) { bItensRec ->
        qtdeRec = qtdeRec + bItensRec.quantidade; 
        valorRec = valorRec + bItensRec.valorTotal; 
      }//Fim do percorrer Itens do Recebimento 
    }// Fim do percorrer de recebimentos
    
    // Inicio do percorrer aditivos vinculados
    fonteAditivos = Dados.contratos.v1.contratacoes.aditivos;
    contratacao_aditivos = fonteAditivos.busca(criterio: "contratacao.id = $idContratacao",campos: "sequencial").collect{it.sequencial}.join(', ')
    // Fim do percorrer aditivos vinculados
    
    // Início do percorrer aditivos de supressão/reajuste
    fonteItens = Dados.contratos.v1.contratacoes.aditivos.itens;
    
    criterioAditivo = "aditivo.contratacao.id = $idContratacao and contratacaoItem.numero = $numeroItem and aditivo.tipoAditivo.classificacao in ('REAJUSTE', 'SUPRESSAO')"
    
    dadosItens = fonteItens.busca(ordenacao: "aditivo.dataAditivo asc", criterio: criterioAditivo, campos: "valorTotal, valorItem, quantidade, aditivo(tipoAditivo(classificacao))").each{ itemAditivo ->
      
      if(itemAditivo.aditivo.tipoAditivo.classificacao.equals("REAJUSTE")){
        vlAditivo += itemAditivo.valorTotal
        qtdAditivo += itemAditivo.quantidade
        valorUnitarioPercentual = itemAditivo.valorItem
      }else{
        vlAditivo -= itemAditivo.valorTotal
        qtdAditivo -= itemAditivo.quantidade
      }
    }// Fim do percorrer de aditivos
    
    fonte.inserirLinha([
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
      vlSolFornec: vlSolFornec,
      qtdeRec: qtdeRec,
      valorRec: valorRec,
      valorApostilamento: valorItemUltimoApostila,
      entidadePA: entidadePA,
      nomeOrganograma: itemSolicitacoesFornecimento.organograma.descricao,
      numeroOrganograma: itemSolicitacoesFornecimento.organograma.numero
      
    ]);
  }
}// FIM DO PERCORRER PRINCIPAL

retornar fonte;
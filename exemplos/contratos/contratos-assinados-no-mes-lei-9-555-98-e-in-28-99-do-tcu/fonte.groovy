esquema = [
  
  entidade_id: Esquema.inteiro,
  entidade_nome: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_complemento: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  id: Esquema.numero,
  objeto_contratacao: Esquema.caracter,
  numero_termo_contrato: Esquema.inteiro,
  ano_contrato: Esquema.inteiro,
  data_assinatura: Esquema.caracter,
  data_inicio_vigencia: Esquema.caracter,
  data_fim_vigencia: Esquema.caracter,
  valor_original: Esquema.numero,
  ano_processo: Esquema.inteiro,
  nome_fornecedor: Esquema.caracter,
  cnpj_fornecedor: Esquema.caracter,
  numero_processo: Esquema.inteiro,
  numero_licitacao: Esquema.inteiro,
  ano_licitacao: Esquema.inteiro,
  descricao_modalidade: Esquema.caracter,
  fundamento_lei: Esquema.inteiro,
  fundamentolegal_artigo: Esquema.inteiro,
  fundamentolegal_inciso: Esquema.caracter,
  fundamentolegal_texto: Esquema.caracter,
  tipo_instrumento: Esquema.caracter,	
  //sequencial_aditivo: Esquema.inteiro,
  forma_pagamento: Esquema.caracter,  
  id_aditivo: Esquema.numero,
  sequencial: Esquema.inteiro,
  sequencialApostilamento: Esquema.inteiro,
  objeto: Esquema.caracter,
  dataAditivo: Esquema.caracter,
  valor_aditivo: Esquema.numero,
  tipo_aditivo_descricao: Esquema.caracter,
  dataNovaAdit:Esquema.data,
  aditivoPrazo:Esquema.inteiro,
  dataFinal: Esquema.caracter,
  classificApostila: Esquema.caracter,
  dataNovaApost: Esquema.caracter,
  
  //Campos das despesas contratos
  listaDespesasContr: Esquema.lista(Esquema.objeto([
    numeroDespesa: Esquema.caracter,
    dotacao :  Esquema.caracter, 
  ])),
  
  //Campos das despesas aditivos
  listaDespesasAdit: Esquema.lista(Esquema.objeto([
    numeroDespesa: Esquema.caracter,
    dotacao :  Esquema.caracter,    
  ])),
  
   //Campos das despesas apostilamentos
  listaDespesasApost: Esquema.lista(Esquema.objeto([
    numeroDespesa: Esquema.caracter,
    dotacao :  Esquema.caracter,   
  ])),
  
];

fonte = Dados.dinamico.v2.novo(esquema);

/*Organiza os parâmetros recebidos*/
p_entidadeId   = parametros.p_entidadeId.selecionado.valor?:nulo;
p_mes		   = parametros.p_mes.selecionado.valor?:nulo;
p_exercicio    = parametros.p_exercicio.valor?:nulo;
p_ata		   = parametros.p_ata.selecionado.valor?:"S";

/*Percorrer conforme parâmetros*/
bsolicitFornec = Dados.contratos.v1.contratacoes;

/*Configura as variáveis advindas de parâmetros de seleçao múltipla*/

se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 
}

se(p_mes){ 
  //Identifica a data inicial e final com base no parametro mes
  se(p_mes == "1" || p_mes == "3" || p_mes == "5" || p_mes == "7" || p_mes == "8" || p_mes == "10" || p_mes == "12"){
    dia = 31;
  }
  se(p_mes == "4" || p_mes == "6" || p_mes == "9" || p_mes == "11"){
    dia = 30;
  }
  se(p_mes == "2"){
    data = Datas.data(p_exercicio,3,1);
    data = data.removeDias(1);
    dia = Datas.dia(data);
  }
  se(p_mes != "10" && p_mes != "11" && p_mes != "12"){
    p_mes = "0$p_mes"
  }
  
  dataCriterioInicial = "$p_exercicio-$p_mes-01";
  dataCriterioFinal = "$p_exercicio-$p_mes-$dia";
  
}senao{
  
  dataCriterioInicial = "$p_exercicio-01-01";
  dataCriterioFinal = "$p_exercicio-12-31";
  //FIM
  
}

/*Define os campos extraídos da fonte*/
condicao = '';

criteriosContratacao = "entidade.id = $p_entidadeId and dataAssinatura >= $dataCriterioInicial and dataAssinatura <= $dataCriterioFinal";

se (p_ata == "S") {
  condicao =  " and (tipoInstrumento.exigeTermo = true or  tipoInstrumento.classificacao = 'ATA') ";
}senao {
  condicao = " and (tipoInstrumento.classificacao != 'ATA' and tipoInstrumento.exigeTermo = true) ";
  
}
criteriosContratacao += condicao;

camposContratacao = "id,entidade(id, nome, cnpj, bairro, endereco, cep, numero, complemento, telefone, email, site, nomeEstado, nomeMunicipio), id, objetoContratacao, numeroTermo, ano, dataAssinatura, dataInicioVigencia, dataFimVigencia, valorOriginal,dataNovaVigenciaFinal, anoProcesso, numeroProcesso, fornecedor(pessoa(nome, cpfCnpj)),formaPagamento(descricao), processoAdministrativo(numeroSequencial, descricaoModalidade, parametroExercicio(exercicio)), fundamentoLegal(artigo, inciso, texto, lei), tipoInstrumento(descricao, exigeTermo )";

percorrer(bsolicitFornec.busca(criterio: criteriosContratacao, campos: camposContratacao)) 

{	
  bsolicitFornec ->
  idContratacao = bsolicitFornec.id;
  entidade_id = bsolicitFornec.entidade.id?:0;
  entidade_nome = bsolicitFornec.entidade.nome?:"";
  entidade_cnpj = bsolicitFornec.entidade.cnpj?:"";
  entidade_bairro = bsolicitFornec.entidade.bairro?:"";
  entidade_endereco = bsolicitFornec.entidade.endereco?:"";
  entidade_cep = bsolicitFornec.entidade.cep?:"";
  entidade_numero = bsolicitFornec.entidade.numero?:"";
  entidade_complemento = bsolicitFornec.entidade.complemento?:"";
  entidade_telefone = bsolicitFornec.entidade.telefone?:"";
  entidade_email = bsolicitFornec.entidade.email?:"";
  entidade_site = bsolicitFornec.entidade.site?:"";
  entidade_nomeEstado = bsolicitFornec.entidade.nomeEstado?:"";
  entidade_nomeMunicipio = bsolicitFornec.entidade.nomeMunicipio?:"";
  
  id = bsolicitFornec.id?:0;
  objeto_contratacao = bsolicitFornec.objetoContratacao?:"";
  numero_termo_contrato = bsolicitFornec.numeroTermo?:0;
  ano_contrato = bsolicitFornec.ano?:0;
  data_assinatura = bsolicitFornec.dataAssinatura.format("dd/MM/yyyy")?:"";
  
  if(Datas.formatar(bsolicitFornec.dataInicioVigencia,('dd/MM/yyyy')) != '01/01/1800') {
    data_inicio_vigencia = Datas.formatar(bsolicitFornec.dataInicioVigencia,('dd/MM/yyyy'));
  } else {
    data_inicio_vigencia = ""
  };
    
    if(Datas.formatar(bsolicitFornec.dataFimVigencia,('dd/MM/yyyy')) != '01/01/1800') {
      data_fim_vigencia = Datas.formatar(bsolicitFornec.dataFimVigencia,('dd/MM/yyyy'));
    } else {
      data_fim_vigencia = ""
    };
      valor_original = bsolicitFornec.valorOriginal?:0.0;
  nome_fornecedor = bsolicitFornec.fornecedor.pessoa.nome?:"";
  cnpj_fornecedor = bsolicitFornec.fornecedor.pessoa.cpfCnpj?:"";
  numero_processo = bsolicitFornec.numeroProcesso?:0;
  ano_processo = bsolicitFornec.anoProcesso?:0;
  numero_licitacao = bsolicitFornec.processoAdministrativo.numeroSequencial?:0;
  ano_licitacao = bsolicitFornec.processoAdministrativo.parametroExercicio.exercicio?:0;
  descricao_modalidade = bsolicitFornec.processoAdministrativo.descricaoModalidade?:"";
  fundamento_lei = bsolicitFornec.fundamentoLegal.lei?:0;
  fundamentolegal_artigo = bsolicitFornec.fundamentoLegal.artigo?:0;
  fundamentolegal_inciso = bsolicitFornec.fundamentoLegal.inciso?:"";
  fundamentolegal_texto = bsolicitFornec.fundamentoLegal.texto?:"";
  tipo_instrumento = bsolicitFornec.tipoInstrumento.descricao?:"";
  dataFinal = bsolicitFornec.dataNovaVigenciaFinal.format("dd/MM/yyyy")?:"";
  
  forma_pagamento = bsolicitFornec.formaPagamento.descricao?:"";
  valor_aditivo = 0.0;
  id_aditivo = nulo;
  sequencial = 0;
  objeto = "";
  dataAditivo = "";
  tipo_aditivo_descricao = "";
  dataNovaAdit = nulo;
  aditivoPrazo = 0;
  
  
  // Começa a buscar as despesas do Contratos
  listaDespesasContr = [];
  
  fonteDespesas = Dados.contratos.v1.contratacoes.despesas;
  
  filtroDespesas = "entidade.id = $p_entidadeId  and contratacao.id = $idContratacao"
  
  dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas,campos: "despesa(numeroDespesa,descricao, mascara,recursoContabil(descricao, numeroFormatado)),valorEstimado")
  
  
  percorrer (dadosDespesas) { itemDespesas ->
    
    listaDespesasContr << [
      numeroDespesa: itemDespesas.despesa.numeroDespesa?:"",
      dotacao :  itemDespesas.despesa.mascara?:"",
    ]
    
  }
    
  fonte.inserirLinha([
    entidade_id:entidade_id,
    entidade_nome:entidade_nome,
    entidade_cnpj:entidade_cnpj,
    entidade_bairro:entidade_bairro,
    entidade_endereco:entidade_endereco,
    entidade_cep:entidade_cep,
    entidade_numero:entidade_numero,
    entidade_complemento:entidade_complemento,
    entidade_telefone:entidade_telefone,
    entidade_email:entidade_email,
    entidade_site:entidade_site,
    entidade_nomeEstado:entidade_nomeEstado,
    entidade_nomeMunicipio:entidade_nomeMunicipio,    
    id:id,
    objeto_contratacao:objeto_contratacao,
    numero_termo_contrato:numero_termo_contrato,
    ano_contrato:ano_contrato,
    data_assinatura:data_assinatura,
    data_inicio_vigencia:data_inicio_vigencia,
    data_fim_vigencia:data_fim_vigencia,
    valor_original:valor_original,
    ano_processo:ano_processo,
    nome_fornecedor:nome_fornecedor,
    cnpj_fornecedor:cnpj_fornecedor,
    numero_processo:numero_processo,
    numero_licitacao:numero_licitacao,
    ano_licitacao:ano_licitacao,
    descricao_modalidade:descricao_modalidade,
    fundamento_lei:fundamento_lei,
    fundamentolegal_artigo:fundamentolegal_artigo,
    fundamentolegal_inciso:fundamentolegal_inciso,
    fundamentolegal_texto:fundamentolegal_texto,
    tipo_instrumento:tipo_instrumento,
    forma_pagamento:forma_pagamento,
    id_aditivo:id_aditivo,
    sequencial:sequencial,
    dataAditivo:dataAditivo,
    valor_aditivo: valor_aditivo,
    tipo_aditivo_descricao: tipo_aditivo_descricao,
    dataNovaAdit:dataNovaAdit,
    aditivoPrazo:aditivoPrazo,
    dataFinal: dataFinal,
    listaDespesasContr: listaDespesasContr
  ]);
  
}

//BUSCA DE ADITIVOS
condicao_Aditivo = '';

bContratacaoAditivo = Dados.contratos.v1.contratacoes.aditivos;

criteriosContratacaoAditivo = "dataAditivo >= $dataCriterioInicial and dataAditivo <= $dataCriterioFinal and entidade.id = $p_entidadeId";

camposContratacaoAditivo = "id, sequencial, objeto, dataAditivo, dataFinalNova, valorAditivo, contratacao(id, numeroTermo, entidade(id, nome, cnpj, bairro, endereco, cep, numero, complemento, telefone, email, site, nomeEstado, nomeMunicipio)), contratacao(id,objetoContratacao, ano, dataAssinatura, dataInicioVigencia, dataFimVigencia, anoProcesso, numeroProcesso,dataNovaVigenciaFinal), contratacao(fornecedor(pessoa(nome, cpfCnpj)),formaPagamento(descricao),  processoAdministrativo(numeroSequencial, descricaoModalidade, parametroExercicio(exercicio)), fundamentoLegal(artigo, inciso, texto, lei), tipoInstrumento(descricao, exigeTermo)), tipoAditivo(descricao)";

percorrer(bContratacaoAditivo.busca(criterio: criteriosContratacaoAditivo, campos: camposContratacaoAditivo)) 
{ 
  bContratacaoAditivo ->
  contratoAditId = bContratacaoAditivo.contratacao.id;
  entidade_id = bContratacaoAditivo.contratacao.entidade.id?:0;
  entidade_nome = bContratacaoAditivo.contratacao.entidade.nome?:"";
  entidade_cnpj = bContratacaoAditivo.contratacao.entidade.cnpj?:"";
  entidade_bairro = bContratacaoAditivo.contratacao.entidade.bairro?:"";
  entidade_endereco = bContratacaoAditivo.contratacao.entidade.endereco?:"";
  entidade_cep = bContratacaoAditivo.contratacao.entidade.cep?:"";
  entidade_numero = bContratacaoAditivo.contratacao.entidade.numero?:"";
  entidade_complemento = bContratacaoAditivo.contratacao.entidade.complemento?:"";
  entidade_telefone = bContratacaoAditivo.contratacao.entidade.telefone?:"";
  entidade_email = bContratacaoAditivo.contratacao.entidade.email?:"";
  entidade_site = bContratacaoAditivo.contratacao.entidade.site?:"";
  entidade_nomeEstado = bContratacaoAditivo.contratacao.entidade.nomeEstado?:"";
  entidade_nomeMunicipio = bContratacaoAditivo.contratacao.entidade.nomeMunicipio?:"";
  id = bContratacaoAditivo.contratacao.id?:0;
  objeto_contratacao = bContratacaoAditivo.objeto?:""; // trata-se do objeto do aditivo.
  numero_termo_contrato = bContratacaoAditivo.contratacao.numeroTermo?:0;
  ano_contrato = bContratacaoAditivo.contratacao.ano?:0;
  data_assinatura = bContratacaoAditivo.contratacao.dataAssinatura.format("dd/MM/yyyy")?:"";
  
  if(Datas.formatar(bContratacaoAditivo.contratacao.dataInicioVigencia,('dd/MM/yyyy')) != '01/01/1800') {
    data_inicio_vigencia = Datas.formatar(bContratacaoAditivo.contratacao.dataInicioVigencia,('dd/MM/yyyy'));
  } else {
    data_inicio_vigencia  = ""  };
    
    if(Datas.formatar(bContratacaoAditivo.contratacao.dataFimVigencia,('dd/MM/yyyy')) != '01/01/1800') {
      data_fim_vigencia = Datas.formatar(bContratacaoAditivo.contratacao.dataFimVigencia,('dd/MM/yyyy'));
    } else {
      data_fim_vigencia  = "" };
      
  valor_original = bContratacaoAditivo.contratacao.valorOriginal?:0.0; 
  nome_fornecedor = bContratacaoAditivo.contratacao.fornecedor.pessoa.nome?:"";
  cnpj_fornecedor = bContratacaoAditivo.contratacao.fornecedor.pessoa.cpfCnpj?:"";
  numero_processo = bContratacaoAditivo.contratacao.numeroProcesso?:0;
  ano_processo = bContratacaoAditivo.contratacao.anoProcesso?:0;
  numero_licitacao = bContratacaoAditivo.contratacao.processoAdministrativo.numeroSequencial?:0;
  ano_licitacao = bContratacaoAditivo.contratacao.processoAdministrativo.parametroExercicio.exercicio?:0;
  descricao_modalidade = bContratacaoAditivo.contratacao.processoAdministrativo.descricaoModalidade?:"";
  fundamento_lei = bContratacaoAditivo.contratacao.fundamentoLegal.lei?:0;
  fundamentolegal_artigo = bContratacaoAditivo.contratacao.fundamentoLegal.artigo?:0;
  fundamentolegal_inciso = bContratacaoAditivo.contratacao.fundamentoLegal.inciso?:"";
  fundamentolegal_texto = bContratacaoAditivo.contratacao.fundamentoLegal.texto?:"";
  tipo_instrumento = bContratacaoAditivo.contratacao.tipoInstrumento.descricao?:"";	
  forma_pagamento = bContratacaoAditivo.contratacao.formaPagamento.descricao?:"";
  valor_aditivo =  bContratacaoAditivo.valorAditivo?:0.0;
  id_aditivo = bContratacaoAditivo.id?:0;
  sequencial = bContratacaoAditivo.sequencial?:0;
  objeto = bContratacaoAditivo.objeto?:"";
  dataAditivo = bContratacaoAditivo.dataAditivo.format("dd/MM/yyyy")?:"";
  dataNovaAdit = bContratacaoAditivo.dataFinalNova?:"";
  tipo_aditivo_descricao = bContratacaoAditivo.tipoAditivo.descricao?:"";
  dataFinal = bContratacaoAditivo.contratacao.dataNovaVigenciaFinal.format("dd/MM/yyyy")?:"";
  
  
  se(Datas.formatar( bContratacaoAditivo.dataFinalNova,('yyyy-MM-dd')) == "1800-01-01"){
    aditivoPrazo = 0 }senao{
    aditivoPrazo = 1} ;
    
    // Começa a buscar as despesas do Contratos
    
    listaDespesasAdit = [];
  
  fonteDespesas = Dados.contratos.v1.contratacoes.despesas;
  
  filtroDespesas = "entidade.id = $p_entidadeId  and contratacao.id = $contratoAditId"
  
  dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas,campos: "despesa(numeroDespesa,descricao, mascara,recursoContabil(descricao, numeroFormatado)),valorEstimado")
  
  percorrer (dadosDespesas) { itemDespesas ->
    
    listaDespesasAdit << [
      numeroDespesa: itemDespesas.despesa.numeroDespesa?:"",
      dotacao :  itemDespesas.despesa.mascara?:"",
    ]
    
  }
    
  fonte.inserirLinha([
    entidade_id:entidade_id,
    entidade_nome:entidade_nome,
    entidade_cnpj:entidade_cnpj,
    entidade_bairro:entidade_bairro,
    entidade_endereco:entidade_endereco,
    entidade_cep:entidade_cep,
    entidade_numero:entidade_numero,
    entidade_complemento:entidade_complemento,
    entidade_telefone:entidade_telefone,
    entidade_email:entidade_email,
    entidade_site:entidade_site,
    entidade_nomeEstado:entidade_nomeEstado,
    entidade_nomeMunicipio:entidade_nomeMunicipio,   
    id:id,
    objeto_contratacao:objeto,  // trata-se do objeto do aditivo.
    numero_termo_contrato:numero_termo_contrato,
    ano_contrato:ano_contrato,
    data_assinatura:data_assinatura,  
    data_inicio_vigencia: data_inicio_vigencia, 
    data_fim_vigencia: data_fim_vigencia,
    valor_original:valor_original, 
    valor_aditivo:valor_aditivo,     
    ano_processo:ano_processo,
    nome_fornecedor:nome_fornecedor,
    cnpj_fornecedor:cnpj_fornecedor,
    numero_processo:numero_processo,
    numero_licitacao:numero_licitacao,
    ano_licitacao:ano_licitacao,
    descricao_modalidade:descricao_modalidade,
    fundamento_lei:fundamento_lei,
    fundamentolegal_artigo:fundamentolegal_artigo,
    fundamentolegal_inciso:fundamentolegal_inciso,
    fundamentolegal_texto:fundamentolegal_texto,
    tipo_instrumento:tipo_instrumento,
    tipo_aditivo_descricao:tipo_aditivo_descricao,     
    forma_pagamento:forma_pagamento,      
    id_aditivo:id_aditivo,
    sequencial:sequencial,
    dataAditivo:dataAditivo,
    dataNovaAdit:dataNovaAdit,
    aditivoPrazo:aditivoPrazo,
    dataFinal:dataFinal,
    listaDespesasAdit: listaDespesasAdit
  ]);
  
}

//BUSCA DE APOSTILAMENTOS
fonteApostila = Dados.contratos.v1.contratacoes.apostilamentos;

criteriosApostilamento = "dataApostilamento >= $dataCriterioInicial and dataApostilamento <= $dataCriterioFinal and entidade.id = $p_entidadeId";

imprimir "criteriosApostilamento: $criteriosApostilamento"

dadosApostila = fonteApostila.busca(criterio: criteriosApostilamento, campos: "id, sequencial, tipoApostilamento(classificacao,descricao), contratacao(dataInicioVigencia,dataFimVigencia,anoProcesso,entidade(nome,cnpj,bairro,endereco,cep,numero,complemento,telefone,email,site,nomeEstado,nomeMunicipio),id,fornecedor(pessoa(nome, cpfCnpj)), fundamentoLegal(lei, artigo, inciso, texto), processoAdministrativo(parametroExercicio(exercicio),numeroSequencial,numeroProcesso,descricaoModalidade), tipoInstrumento(descricao), numeroTermo, ano), descricao, dataApostilamento, novaDataFinal")

percorrer (dadosApostila) { contratoApostilamento ->
  
  imprimir 'contratoApostilamento: ' + contratoApostilamento
  
  sequencial = contratoApostilamento.sequencial?:0;
  contratoApostId = contratoApostilamento.contratacao.id;
  entidade_nome = contratoApostilamento.contratacao.entidade.nome?:"";
  entidade_cnpj = contratoApostilamento.contratacao.entidade.cnpj?:"";
  entidade_bairro = contratoApostilamento.contratacao.entidade.bairro?:"";
  entidade_endereco = contratoApostilamento.contratacao.entidade.endereco?:"";
  entidade_cep = contratoApostilamento.contratacao.entidade.cep?:"";
  entidade_numero = contratoApostilamento.contratacao.entidade.numero?:"";
  entidade_complemento = contratoApostilamento.contratacao.entidade.complemento?:"";
  entidade_telefone = contratoApostilamento.contratacao.entidade.telefone?:"";
  entidade_email = contratoApostilamento.contratacao.entidade.email?:"";
  entidade_site = contratoApostilamento.contratacao.entidade.site?:"";
  entidade_nomeEstado = contratoApostilamento.contratacao.entidade.nomeEstado?:"";
  entidade_nomeMunicipio = contratoApostilamento.contratacao.entidade.nomeMunicipio?:"";
  objeto_contratacao = contratoApostilamento.descricao?:"";
  numero_termo_contrato = contratoApostilamento.contratacao.numeroTermo?:0;
  ano_contrato = contratoApostilamento.contratacao.ano?:0;
  nome_fornecedor = contratoApostilamento.contratacao.fornecedor.pessoa.nome?:"";
  cnpj_fornecedor = contratoApostilamento.contratacao.fornecedor.pessoa.cpfCnpj?:"";
  descricao_modalidade = contratoApostilamento.contratacao.processoAdministrativo.descricaoModalidade?:"";
  fundamento_lei = contratoApostilamento.contratacao.fundamentoLegal.lei?:0;
  fundamentolegal_artigo = contratoApostilamento.contratacao.fundamentoLegal.artigo?:0;
  fundamentolegal_inciso = contratoApostilamento.contratacao.fundamentoLegal.inciso?:"";
  fundamentolegal_texto = contratoApostilamento.contratacao.fundamentoLegal.texto?:"";
  tipo_instrumento = contratoApostilamento.contratacao.tipoInstrumento.descricao?:"";	
  valor_aditivo = getValorApostilamento(contratoApostilamento.id);
  sequencialApostilamento = contratoApostilamento.sequencial?:0;
  objeto = contratoApostilamento.descricao?:"";
  dataAditivo = contratoApostilamento.dataApostilamento.format("dd/MM/yyyy")?:"";
  dataNovaApost = contratoApostilamento.novaDataFinal.format("dd/MM/yyyy")?:"";
  tipo_aditivo_descricao = contratoApostilamento.tipoApostilamento.descricao?:"";
  classificApostila =  contratoApostilamento.tipoApostilamento.classificacao?:"";
  numero_processo = contratoApostilamento.contratacao.processoAdministrativo.numeroProcesso?:0;
  ano_processo = contratoApostilamento.contratacao.anoProcesso?:0;
  numero_licitacao = contratoApostilamento.contratacao.processoAdministrativo.numeroSequencial?:0;
  ano_licitacao = contratoApostilamento.contratacao.processoAdministrativo.parametroExercicio.exercicio?:0;
  
  if(Datas.formatar(contratoApostilamento.contratacao.dataInicioVigencia,('dd/MM/yyyy')) != '01/01/1800') {
    data_inicio_vigencia = Datas.formatar(contratoApostilamento.contratacao.dataInicioVigencia,('dd/MM/yyyy'));
  } else {
    data_inicio_vigencia  = ""  };
    
    if(Datas.formatar(contratoApostilamento.contratacao.dataFimVigencia,('dd/MM/yyyy')) != '01/01/1800') {
      data_fim_vigencia = Datas.formatar(contratoApostilamento.contratacao.dataFimVigencia,('dd/MM/yyyy'));
    } else {
      data_fim_vigencia  = "" };
  
  // Começa a buscar as despesas do Contratos
  listaDespesasApost = [];
  
  fonteDespesas = Dados.contratos.v1.contratacoes.despesas;
  
  filtroDespesas = "entidade.id = $p_entidadeId  and contratacao.id = $contratoApostId"
  
  dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas,campos: "despesa(numeroDespesa,descricao, mascara,recursoContabil(descricao, numeroFormatado)),valorEstimado")
  
  percorrer (dadosDespesas) { itemDespesas ->
    
    listaDespesasApost << [
      numeroDespesa: itemDespesas.despesa.numeroDespesa?:"",
      dotacao :  itemDespesas.despesa.mascara?:"",
    ]
    
  }
  
  fonte.inserirLinha([
    entidade_nome:entidade_nome,
    entidade_cnpj:entidade_cnpj,
    entidade_bairro:entidade_bairro,
    entidade_endereco:entidade_endereco,
    entidade_cep:entidade_cep,
    entidade_numero:entidade_numero,
    entidade_complemento:entidade_complemento,
    entidade_telefone:entidade_telefone,
    entidade_email:entidade_email,
    entidade_site:entidade_site,
    entidade_nomeEstado:entidade_nomeEstado,
    entidade_nomeMunicipio:entidade_nomeMunicipio,
    objeto_contratacao:objeto,
    numero_termo_contrato:numero_termo_contrato,
    ano_contrato:ano_contrato,
    valor_aditivo: valor_aditivo, 
    nome_fornecedor:nome_fornecedor,
    cnpj_fornecedor:cnpj_fornecedor,
    descricao_modalidade:descricao_modalidade,
    fundamento_lei:fundamento_lei,
    fundamentolegal_artigo:fundamentolegal_artigo,
    fundamentolegal_inciso:fundamentolegal_inciso,
    fundamentolegal_texto:fundamentolegal_texto,
    tipo_instrumento:tipo_instrumento,
    tipo_aditivo_descricao:tipo_aditivo_descricao,     
    sequencialApostilamento:sequencialApostilamento,
    dataAditivo:dataAditivo,
    dataNovaApost:dataNovaApost,
    listaDespesasApost: listaDespesasApost,
    classificApostila: classificApostila,
    numero_processo:numero_processo,
    numero_licitacao:numero_licitacao,
    ano_licitacao:ano_licitacao,
    sequencial:sequencial,
    data_inicio_vigencia: data_inicio_vigencia,
    data_fim_vigencia: data_fim_vigencia,
    ano_processo: ano_processo
  ]); 
   
}

def getValorApostilamento(idApostilamento){
  valorApostilamento = 0
  
  fonteItens = Dados.contratos.v1.contratacoes.apostilamentos.itens;

  dadosItens = fonteItens.busca(criterio: "apostilamento.id = $idApostilamento",campos: "valorDiferencaItem").each{ itemItens ->
    valorApostilamento += itemItens.valorDiferencaItem
  }
  
  retornar valorApostilamento
}


retornar fonte;
// importando um componente
utilitarios = Scripts.utilitarios_tesouraria_cloud.importar();
// Gera a definição da fonte de dados dinâmica
esquema = [
  bancoArrecadacao: Esquema.caracter,
  contaArrecadacao: Esquema.caracter,
  contaId: Esquema.caracter,
  dataArrecadacao: Esquema.data,
  descricaoReceita: Esquema.caracter,
  descricaoRecurso: Esquema.caracter,
  digitoArrecadacao: Esquema.caracter,
  entidadeID: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  naturezaClassificacao: Esquema.caracter,
  numeroDoc: Esquema.caracter,
  numeroRecurso: Esquema.caracter,
  receitaArrecadacaoId: Esquema.caracter,
  recursoID: Esquema.caracter,
  transacaoArrecadacao: Esquema.caracter,
  valorAnulacaoReceita: Esquema.numero,  
  valorAnulacaoRecurso: Esquema.numero,
  tipo: Esquema.caracter,
  ordenador: Esquema.caracter,
  motivo: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
p_exercicio    =  parametros.p_exercicio.valor;
p_consolidado  = parametros.consolidado.selecionado.valor;
p_entidade   = parametros.p_entidade?.valor?:nulo;
p_data_inicial = parametros.p_data_inicial?.valor?:nulo;
p_data_final   = parametros.p_data_final?.valor?:nulo;
p_natureza     = parametros.p_natureza.valor?:nulo;
p_recurso      = parametros.p_recurso.valor?:nulo;
p_conta = parametros.p_conta?.selecionados?.valor?:nulo;
p_receita        = parametros.p_receita?.valor?:nulo;
p_tipo = parametros.p_tipo.valor?:nulo;
p_classificacao = parametros.p_classificacao.valor?:nulo;
p_agruparPor  = parametros.p_agruparPor?.selecionado?.valor?:"";

p_data_inicial = Datas.formatar(p_data_inicial,'yyyy-MM-dd');
p_data_final = Datas.formatar(p_data_final,'yyyy-MM-dd');

imprimir p_conta + "-" + p_agruparPor;

se(p_entidade){
  p_entidade = (""+p_entidade).expressao(~/[\[\]]/).substituirPor("");
}
se (p_conta){
  p_conta = (""+p_conta).expressao(~/[\[\]]/).substituirPor("");
}
se (p_receita){
  p_receita = (""+p_receita).expressao(~/[\[\]]/).substituirPor("");
}
se (p_natureza){
  p_natureza = (""+p_natureza).expressao(~/[\[\]]/).substituirPor("");
}
se (p_classificacao){
  p_classificacao = (""+p_classificacao).expressao(~/[\[\]]/).substituirPor("");
}
bancoArrecadacao= "";
contaArrecadacao= "";
contaId= "";
dataArrecadacao= "";
descricaoReceita= "";
descricaoRecurso= "";
digitoArrecadacao= "";
entidadeID= "";
entidadeNome= "";
naturezaClassificacao= ""; 
numeroDoc= "";
numeroRecurso= "";
receitaArrecadacaoId= "";
recursoID= "";
transacaoArrecadacao= "";
valorAnulacaoReceita= 0.0;

tipo= "";

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaMascara = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
  // pegando as formatações das mascaras de configurações do sistema
  mascaraNatureza = utilitarios.formatacaoMascara(idNaturezaMascara);

se(p_tipo == "TD" || p_tipo =="O"){
  mapaAnulacaoReceita = [:];
  mapaAnulacaoReceitaRecurso = [:];
  
  /*FONTE ANULACAO ARRECADACAO*/
  camposAnulacoes = "valor, entidade(id, nome), exercicio(ano), receitaAnulacaoArrecadacao(id, valor, receitaArrecadacao(arrecadacao(data, especificacao, numeroDocumento, valor, transacaoFinanceiraExercicio(transacaoFinanceira(descricao)), contaBancariaEntidade(conta(banco(sigla), numero, digito, id), id)), id, valor, receitaOrcamentaria(id, natureza(numero, descricao)), totalDeducoes), anulacaoArrecadacao(anulacao(data, motivo))), recursoArrecadacao(receitaArrecadacao.id, valor), recurso(id, numero, descricao)";
  criteriosAnulacoes = "receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.exercicio.ano = $p_exercicio and receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data >= $p_data_inicial and receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data <= $p_data_final";
  se(p_entidade != nulo){
    criteriosAnulacoes += " and receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.entidade.id in ($p_entidade)"; 
  }
  se(p_natureza != nulo){
    criteriosAnulacoes += " and receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.natureza.id in ($p_natureza)"; 
  }
  se(p_receita != nulo){
    criteriosAnulacoes += " and receitaAnulacaoArrecadacao.receitaOrcamentaria.id in ($p_receita)";
  }
  se(p_recurso != nulo){
    criteriosAnulacoes += " and recurso.id in ($p_recurso)"; 
  }
  se(p_conta != nulo){    
    criteriosAnulacoes += " and receitaAnulacaoArrecadacao.anulacaoArrecadacao.arrecadacao.contaBancariaEntidade.id in ($p_conta)";    
  }        
  fonteAnulacoes = Dados.contabilidade.v1.recursos.receitas.anulacoes.arrecadacoes;
  dadosAnulacoes = fonteAnulacoes.busca(criterio: criteriosAnulacoes, campos: camposAnulacoes,ordenacao: "receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data desc");
  
  percorrer(dadosAnulacoes) { anl ->
    valorAnulacaoReceita = 0.0;
    valorAnulacaoRecurso = 0.0;
    
    tipo = "Orçamentária";
    descricaoReceita = "";
    receitaArrecadacaoId = anl.recursoArrecadacao.receitaArrecadacao.id;
    receitaOrcamentariaID = anl.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.id
    recursoID = anl.recurso.id;
    entidadeID = anl.entidade.id;
    entidadeNome = anl.entidade.nome;
    numeroDoc = anl.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.numeroDocumento;
    naturezaClassificacao = anl.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.natureza.numero;
    naturezaClassificacao = utilitarios.formatarCampo(mascaraNatureza, naturezaClassificacao);
    se(anl.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.especificacao!=""){descricaoReceita = anl.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.especificacao +" "}
    descricaoReceita+= ""+anl.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.natureza.descricao;
    dataArrecadacao = anl.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data;   
    transacaoArrecadacao = anl.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao;
    contaID = anl.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.id;
    contaID2 = anl.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.id;
    bancoArrecadacao = anl.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.sigla;
    contaArrecadacao = anl.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero;
    digitoArrecadacao = anl.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito;
    numeroRecurso = anl.recurso.numero;
    descricaoRecurso = anl.recurso.descricao;
    motivo = anl.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.motivo;
    valorAnulacaoReceita = anl.receitaAnulacaoArrecadacao.valor;
    valorAnulacaoRecurso = anl.valor;
    imprimir "anulação: " + valorAnulacaoRecurso;
    chaveMapaAnulacaoReceita = [
      receitaArrecadacaoId: receitaArrecadacaoId,
      receitaOrcamentariaID: receitaOrcamentariaID
    ];
    
    se(mapaAnulacaoReceita[chaveMapaAnulacaoReceita]){
      valorAnulacaoReceita = mapaAnulacaoReceita[chaveMapaAnulacaoReceita].valorAnulacaoReceita + valorAnulacaoReceita;
      valorAnulacaoRecurso = mapaAnulacaoReceita[chaveMapaAnulacaoReceita].valorAnulacaoRecurso + valorAnulacaoRecurso;
    }
	
    //Identifica a ordenação
    se(p_agruparPor=="N"){
      ordenador = naturezaClassificacao;
    }
    se(p_agruparPor=="C"){
      ordenador = contaArrecadacao;
    }
    se(p_agruparPor==""){
      ordenador = dataArrecadacao.formatar("yyyy-MM-dd");
    }
    imprimir "$entidadeID $ordenador $dataArrecadacao $numeroDoc $receitaArrecadacaoId $recursoID";
    mapaAnulacaoReceita[chaveMapaAnulacaoReceita] = [
      tipo: tipo,
      receitaArrecadacaoId: receitaArrecadacaoId,
      entidadeID: entidadeID,
      entidadeNome: entidadeNome,
      numeroDoc: numeroDoc,
      naturezaClassificacao: naturezaClassificacao,
      descricaoReceita: descricaoReceita,
      dataArrecadacao: dataArrecadacao,
      transacaoArrecadacao: transacaoArrecadacao,
      bancoArrecadacao: bancoArrecadacao,
      contaArrecadacao: contaArrecadacao,
      digitoArrecadacao: digitoArrecadacao,
      numeroRecurso: numeroRecurso,
      recursoID: recursoID,
      descricaoRecurso: descricaoRecurso,
      valorAnulacaoReceita: valorAnulacaoReceita,
      valorAnulacaoRecurso: valorAnulacaoRecurso,
      ordenador: ordenador,
      motivo: motivo
    ]
  }
  imprimir mapaAnulacaoReceita
  mapaAnulacaoReceita.each{ k,v ->
    
    fonte.inserirLinha([
      tipo: v.tipo,
      receitaArrecadacaoId: v.receitaArrecadacaoId,
      entidadeID: v.entidadeID,
      entidadeNome: v.entidadeNome,
      numeroDoc: v.numeroDoc,
      naturezaClassificacao: v.naturezaClassificacao,
      descricaoReceita: v.descricaoReceita,
      dataArrecadacao: v.dataArrecadacao,
      transacaoArrecadacao: v.transacaoArrecadacao,
      bancoArrecadacao: v.bancoArrecadacao,
      contaArrecadacao: v.contaArrecadacao,
      digitoArrecadacao: v.digitoArrecadacao,
      numeroRecurso: v.numeroRecurso,
      recursoID: v.recursoID,
      descricaoRecurso: v.descricaoRecurso,
      valorAnulacaoReceita: v.valorAnulacaoReceita,
      valorAnulacaoRecurso: v.valorAnulacaoRecurso,
      ordenador: v.ordenador,
      motivo: v.motivo
    ]);
  }
  
}
se(p_tipo == "TD" || p_tipo =="E"){
  valorAnulacaoRecurso = 0.0; 
  mapaAnulacaoExtra = [:];
  mapaAnulacaoExtraRecurso = [:];
  /*ARRECADACOES EXTRAS*/
  camposAnulacoesExtras = "receitaAnulacaoArrecadacao.receitaArrecadacao.id, receitaAnulacaoArrecadacao.id, receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.sigla,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.id,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.data,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.especificacao,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.id,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.numeroDocumento,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.situacao,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.valor,receitaAnulacaoArrecadacao.receitaArrecadacao.id,receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao,receitaAnulacaoArrecadacao.receitaArrecadacao.valor,recursoVinculo.entidade.id,recursoVinculo.entidade.nome,recursoVinculo.entidade.uf,recursoVinculo.recurso.descricao,recursoVinculo.recurso.id,recursoVinculo.recurso.numero,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.id,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.tipoClassificacao, receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data,receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.motivo, receitaAnulacaoArrecadacao.valor, recursoVinculo.valor";
  
  criterioAnulacoesExtras = "receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.data >= $p_data_inicial and receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.data <= $p_data_final and receitaAnulacaoArrecadacao.receitaArrecadacao.exercicio.ano = $p_exercicio";
  se(p_entidade!= nulo){
    criterioAnulacoesExtras += " and receitaAnulacaoArrecadacao.receitaArrecadacao.entidade.id in ($p_entidade)"; 
  }
  se(p_classificacao != nulo){
    criterioAnulacoesExtras += " and receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.id in ($p_classificacao)"; 
  }
  se(p_recurso != nulo){
    criterioAnulacoesExtras += " and recursoVinculo.recurso.id in ($p_recurso)"; 
  }
  se(p_conta != nulo){    
    criterioAnulacoesExtras += " and receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.id in ($p_conta)"; 
  }
  imprimir criterioAnulacoesExtras;
  fonteAnulacoesExtras = Dados.contabilidade.v1.recursos.receitas.anulacoes.arrecadacaosExtrasOrcamentarias;
  dadosAnulacoesExtras = fonteAnulacoesExtras.busca(campos: camposAnulacoesExtras, criterio: criterioAnulacoesExtras)
  
  percorrer (dadosAnulacoesExtras) { ane ->
    // COLOCANDO ZERO PARA ZERAR O CALCULO;
    valorAnulacaoReceita = 0.0;
    
    tipo = "Extra";
    receitaArrecadacaoId = ane.receitaAnulacaoArrecadacao.receitaArrecadacao.id;
    entidadeID = ane.recursoVinculo.entidade.id;
    entidadeNome = ane.recursoVinculo.entidade.nome;
    numeroDoc = ane.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.numeroDocumento;
    descricaoReceita = ane.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.especificacao;
    dataArrecadacao = ane.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data;
    transacaoArrecadacao = ane.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao;
    contaId = ane.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.id;
    bancoArrecadacao = ane.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.sigla;
    contaArrecadacao = ane.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero;
    digitoArrecadacao = ane.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito;
    numeroRecurso = ane.recursoVinculo.recurso.numero;
    recursoID = ane.recursoVinculo.recurso.id;
    descricaoRecurso = ane.recursoVinculo.recurso.descricao;
    naturezaClassificacao = ane.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao;
    valorAnulacaoReceita = ane.receitaAnulacaoArrecadacao.valor;
	motivo = ane.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.motivo;
    valorAnulacaoRecurso = ane.recursoVinculo.valor;
    se(p_agruparPor=="N"){
      ordenador = naturezaClassificacao;
    }
    se(p_agruparPor=="C"){
      ordenador = contaArrecadacao;
    }
    se(p_agruparPor==""){
      ordenador = dataArrecadacao.formatar("yyyy-MM-dd");
    }
    chaveMapaAnulacaoExtra = [
      receitaArrecadacaoId: receitaArrecadacaoId,
    ];
    
    se(mapaAnulacaoExtra[chaveMapaAnulacaoExtra]){
      valorAnulacaoReceita = mapaAnulacaoExtra[chaveMapaAnulacaoExtra].valorAnulacaoReceita + valorAnulacaoReceita;
      valorAnulacaoRecurso = mapaAnulacaoExtra[chaveMapaAnulacaoExtra].valorAnulacaoRecurso + valorAnulacaoRecurso;
    }

    mapaAnulacaoExtra[chaveMapaAnulacaoExtra] = [
      tipo: tipo,
      receitaArrecadacaoId: receitaArrecadacaoId,
      entidadeID: entidadeID,
      entidadeNome: entidadeNome,
      numeroDoc: numeroDoc,
      naturezaClassificacao: naturezaClassificacao,
      descricaoReceita: descricaoReceita,
      dataArrecadacao: dataArrecadacao,
      transacaoArrecadacao: transacaoArrecadacao,
      bancoArrecadacao: bancoArrecadacao,
      contaArrecadacao: contaArrecadacao,
      digitoArrecadacao: digitoArrecadacao,
      numeroRecurso: numeroRecurso,
      recursoID: recursoID,
      descricaoRecurso: descricaoRecurso,
      valorAnulacaoReceita: valorAnulacaoReceita,
      valorAnulacaoRecurso: valorAnulacaoRecurso,
      ordenador: ordenador,
      motivo: motivo
    ]
  }  
  imprimir mapaAnulacaoExtra
  mapaAnulacaoExtra.each{ k,v ->   
    fonte.inserirLinha([
      tipo: v.tipo,
      receitaArrecadacaoId: v.receitaArrecadacaoId,
      entidadeID: v.entidadeID,
      entidadeNome: v.entidadeNome,
      numeroDoc: v.numeroDoc,
      naturezaClassificacao: v.naturezaClassificacao,
      descricaoReceita: v.descricaoReceita,
      dataArrecadacao: v.dataArrecadacao,
      transacaoArrecadacao: v.transacaoArrecadacao,
      bancoArrecadacao: v.bancoArrecadacao,
      contaArrecadacao: v.contaArrecadacao,
      digitoArrecadacao: v.digitoArrecadacao,
      numeroRecurso: v.numeroRecurso,
      recursoID: v.recursoID,
      descricaoRecurso: v.descricaoRecurso,
      valorAnulacaoReceita: v.valorAnulacaoReceita,
      valorAnulacaoRecurso: v.valorAnulacaoRecurso,
      ordenador: v.ordenador,
      motivo: v.motivo
    ]);
  }
}
retornar fonte;
/***************
16/04/2019 - Alteração do componente e parametros - José Vitor
15/05/2019 - Parametro de Recurso - CI-64114 - José Vitor
29/05/2019 - Agrupador por natureza/classificação - CI-63975 - Gabriel Jose
30/05/2019 - Incorporadas as retenções das liquidações ao relatório - CI-64825 - Gabriel Jose
04/06/2019 - Anulações estavam na receita errada e não somavam- Gabriel Jose
*/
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
  valorArrecadado: Esquema.numero,
  valorReceita: Esquema.numero,
  valorRecurso: Esquema.numero,
  valorDeduzido: Esquema.numero,
  valorDeducaoRecurso: Esquema.numero,
  valorAnulacaoRecurso: Esquema.numero,
  tipo: Esquema.caracter,
  ordenador: Esquema.caracter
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
valorArrecadado= 0.0;
valorReceita= 0.0;
valorRecurso= 0.0;
tipo= "";

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaMascara = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
  // pegando as formatações das mascaras de configurações do sistema
  mascaraNatureza = utilitarios.formatacaoMascara(idNaturezaMascara);

//Encontra as Retenções
listaRetencoes = [];
listaRetencoesEx = [];
criterioLiquidacoes = "retencaoVinculo.retencaoExercicio.exercicio.ano = $p_exercicio";
criterioLiquidacoes += " and liquidacao.data >= $p_data_inicial and liquidacao.data <= $p_data_final";
se(p_entidade != nulo){
  criterioLiquidacoes += " and retencaoVinculo.entidade.id in ($p_entidade)"; 
}
se(p_natureza != nulo){
  criterioLiquidacoes += " and retencaoVinculo.retencaoExercicio.receita.natureza.id in ($p_natureza)"; 
}
camposLiquidacoes = "retencaoVinculo(id, valor, retencaoExercicio(id, retencao(tipo), receita(id,natureza(numero, descricao),";
camposLiquidacoes += "entidade(id, nome)))), liquidacao(data, empenho(recursoVinculo(recurso(id, numero, descricao), valor)))";

fonteLiquidacoes = Dados.contabilidade.v1.retencoes.liquidacoes;
dadosLiquidacoes = fonteLiquidacoes.busca(criterio: criterioLiquidacoes,campos: camposLiquidacoes);

percorrer (dadosLiquidacoes) { rt ->
  entidadeID = rt.retencaoVinculo.retencaoExercicio.receita.entidade.id;
  se(entidadeID!=0){
    retencaoId = rt.retencaoVinculo.id;
    reTipo = rt.retencaoVinculo.retencaoExercicio.retencao.tipo;
    
    entidadeNome = rt.retencaoVinculo.retencaoExercicio.receita.entidade.nome;
    naturezaClassificacao = rt.retencaoVinculo.retencaoExercicio.receita.natureza.numero;
    naturezaClassificacao = utilitarios.formatarCampo(mascaraNatureza, naturezaClassificacao);
    receitaArrecadacaoId = rt.retencaoVinculo.id;
    descricaoReceita = rt.retencaoVinculo.retencaoExercicio.receita.natureza.descricao;
    dataArrecadacao = rt.liquidacao.data;
    valorReceita = rt.retencaoVinculo.valor;
    
    se(p_agruparPor=="N"){
      ordenador = naturezaClassificacao;
    }
    se(p_agruparPor=="C"){
      ordenador = contaArrecadacao;
    }
    se(p_agruparPor==""){
      ordenador = dataArrecadacao.formatar("yyyy-MM-dd");
    }
    imprimir entidadeID+"-"+ordenador+"-"+dataArrecadacao+"-"+receitaArrecadacaoId+"-"+valorReceita;
    //Obtenção do recurso 
    criteriosRecursosRetencoes = "retencaoVinculo.id = $retencaoId";
    se(p_recurso != nulo){
      criteriosRecursosRetencoes += " and recurso.id in ($p_recurso)"; 
    }
    fonteRecursos = Dados.contabilidade.v1.recursos.retencoesVinculos;
    retencaoRecurso = fonteRecursos.busca(campos: 
                                          "recursoVinculo(valor, id, recurso(id,numero, descricao))",
                                          criterio: criteriosRecursosRetencoes);
    percorrer(retencaoRecurso){ rr ->
      recursoID = rr.recursoVinculo.id;
      numeroRecurso = rr.recursoVinculo.recurso.numero;
      descricaoRecurso = rr.recursoVinculo.recurso.descricao;
      valorRecurso = rr.recursoVinculo.valor;
      
      imprimir recursoID +"-"+numeroRecurso
      se(reTipo == "ORCAMENTARIA"){
        listaRetencoes << [
          tipo: "Orçamentária",
          entidadeID: entidadeID,
          entidadeNome: entidadeNome,
          naturezaClassificacao: naturezaClassificacao,
          descricaoReceita: descricaoReceita,
          dataArrecadacao: dataArrecadacao,
          receitaArrecadacaoId: receitaArrecadacaoId,
          valorReceita: valorReceita,
          numeroRecurso: numeroRecurso,
          recursoID: recursoID,
          descricaoRecurso: descricaoRecurso,
          valorRecurso: valorRecurso,
          ordenador: ordenador
        ]
      }
      se(reTipo == "EXTRAORCAMENTARIA"){
        listaRetencoesEx << [
          tipo: "Extra",
          entidadeID: entidadeID,
          entidadeNome: entidadeNome,
          naturezaClassificacao: naturezaClassificacao,
          descricaoReceita: descricaoReceita,
          dataArrecadacao: dataArrecadacao,
          receitaArrecadacaoId: receitaArrecadacaoId,
          valorReceita: valorReceita,
          numeroRecurso: numeroRecurso,
          recursoID: recursoID,
          descricaoRecurso: descricaoRecurso,
          valorRecurso: valorRecurso,
          ordenador: ordenador
        ]
      }
    }
  }
  
  
}
se(p_tipo == "TD" || p_tipo =="O"){
  /*RECURSOS DAS RECEITAS */
  camposRecursoReceitas =  "entidade(id,nome),exercicio.ano,valor,receitaArrecadacao.arrecadacao.numeroDocumento,receitaArrecadacao.id,"
  camposRecursoReceitas += "receitaArrecadacao.valor,receitaArrecadacao.arrecadacao(data,valor),receitaArrecadacao.valor,"
  camposRecursoReceitas += "receitaArrecadacao.arrecadacao.tipoConta,receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao,"
  camposRecursoReceitas += "receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta(numero,digito,id),receitaArrecadacao.receitaOrcamentaria.id,"
  camposRecursoReceitas += "receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.sigla,receitaArrecadacao.receitaOrcamentaria.natureza(numero,descricao),"
  camposRecursoReceitas += "recurso(numero,descricao),receitaArrecadacao.arrecadacao.contaBancariaEntidade.id, "
  camposRecursoReceitas += "receitaArrecadacao.totalDeducoes,receitaArrecadacao.receitaOrcamentaria.natureza.id,recurso.id"
  
  criteriosRecursosReceitas = "exercicio.ano = $p_exercicio and receitaArrecadacao.arrecadacao.data >= $p_data_inicial and receitaArrecadacao.arrecadacao.data <= $p_data_final";
  
  se(p_entidade != nulo){
    criteriosRecursosReceitas += " and entidade.id in ($p_entidade)"; 
  }
  
  se(p_natureza != nulo){
    criteriosRecursosReceitas += " and receitaArrecadacao.receitaOrcamentaria.natureza.id in ($p_natureza)"; 
  }
  
  se(p_receita != nulo){
    criteriosRecursosReceitas += " and receitaArrecadacao.receitaOrcamentaria.id in ($p_receita)";
  }
  
  se(p_recurso != nulo){
    criteriosRecursosReceitas += " and recurso.id in ($p_recurso)"; 
  }
  
  se(p_conta != nulo){    
    criteriosRecursosReceitas += " and receitaArrecadacao.arrecadacao.contaBancariaEntidade.id in ($p_conta)";    
  }                                  
  
  /*variaveis*/
  mapaAnulacaoReceita = [:];
  mapaDeducaoRecurso = [:];
  mapaAnulacaoReceitaRecurso = [:];
    
  /*FONTE DAS DEDUCOES DOS RECURSOS*/
  
  camposRecursoDeducao =  "exercicio.ano,entidade.id,deducaoArrecadacao.receitaArrecadacao.arrecadacao.data, deducaoArrecadacao.receitaArrecadacao.id,valor,recurso.id"
  criteriosRecursosDeducao = "exercicio.ano = $p_exercicio and deducaoArrecadacao.receitaArrecadacao.arrecadacao.data >= $p_data_inicial and deducaoArrecadacao.receitaArrecadacao.arrecadacao.data <= $p_data_final";
    
  se(p_entidade != nulo){
    criteriosRecursosDeducao += " and entidade.id in ($p_entidade)"; 
  }
  
  recursoReceitasDeducao = Dados.contabilidade.v1.recurso.deducao.arrecadacaoOrcamentaria.busca(criterio: criteriosRecursosDeducao, campos: camposRecursoDeducao);
  valorDeducaoRecurso = 0.0;
  percorrer(recursoReceitasDeducao) { recursoReceitasDeducao ->
    
    idArrecadacao = recursoReceitasDeducao.deducaoArrecadacao.receitaArrecadacao.id;
    deducaoRecursoId = recursoReceitasDeducao.recurso.id;
    valorDeducaoRecursos = recursoReceitasDeducao.valor;
    
    chaveMapaDeducaoRecurso = [
      idArrecadacao: idArrecadacao,
      deducaoRecursoId: deducaoRecursoId
    ];
    
    se(mapaDeducaoRecurso[chaveMapaDeducaoRecurso]){
      mapaDeducaoRecurso[chaveMapaDeducaoRecurso] = [
        valorDeducaoRecursos: mapaDeducaoRecurso[chaveMapaDeducaoRecurso].valorDeducaoRecursos + valorDeducaoRecursos
      ];
    }senao{
      mapaDeducaoRecurso[chaveMapaDeducaoRecurso] = [
        valorDeducaoRecursos: valorDeducaoRecursos
      ]
    }
  }
  
  
  /*FONTE ANULACAO ARRECADACAO*/
  camposReceitaDeducao =  "exercicio.ano,entidade.id,valor,receitaAnulacaoArrecadacao.receitaArrecadacao.id,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.data,recursoArrecadacao.receitaArrecadacao.id"
  camposReceitaDeducao += ",recurso.id,receitaAnulacaoArrecadacao.valor,receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.id"
  criteriosReceitaDeducao = "exercicio.ano = $p_exercicio and receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.data >= $p_data_inicial and receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.data <= $p_data_final";
  ordenacaoReceiaDeducao = "receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data desc"
  
  valorAnulacaoReceita = 0.0;
  valorAnulacaoRecurso = 0.0;
  
  se(p_entidade != nulo){
    criteriosReceitaDeducao += " and entidade.id in ($p_entidade)"; 
  }
  
  
  receitasDeducao = Dados.contabilidade.v1.recursos.receitas.anulacoes.arrecadacoes.busca(criterio: criteriosReceitaDeducao, campos: camposReceitaDeducao,ordenacao: ordenacaoReceiaDeducao);
  
  percorrer(receitasDeducao) { receitasDeducao ->
    idRecurso = receitasDeducao.recurso.id;
    idArrecadacao = receitasDeducao.recursoArrecadacao.receitaArrecadacao.id;
    receitaOrcamentariaID = receitasDeducao.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.id
    valorAnulacaoReceita = receitasDeducao.receitaAnulacaoArrecadacao.valor;
    valorAnulacaoRecurso = receitasDeducao.valor;
    
    chaveMapaAnulacaoReceita = [
      idArrecadacao: idArrecadacao,
      receitaOrcamentariaID: receitaOrcamentariaID,
      idRecurso: idRecurso
    ];
    
    se(mapaAnulacaoReceita[chaveMapaAnulacaoReceita]){
      mapaAnulacaoReceita[chaveMapaAnulacaoReceita] = [
        valorAnulacaoReceita: mapaAnulacaoReceita[chaveMapaAnulacaoReceita].valorAnulacaoReceita + valorAnulacaoReceita
      ];
    }senao{
      mapaAnulacaoReceita[chaveMapaAnulacaoReceita] = [
        valorAnulacaoReceita: valorAnulacaoReceita
      ]
    }
    
    //recurso
    
    chaveMapaAnulacaoReceitaRecurso = [
      idArrecadacao: idArrecadacao,
      receitaOrcamentariaID: receitaOrcamentariaID,
      idRecurso: idRecurso
      
    ];
    
    se(mapaAnulacaoReceitaRecurso[chaveMapaAnulacaoReceitaRecurso]){
      mapaAnulacaoReceitaRecurso[chaveMapaAnulacaoReceitaRecurso] = [
        valorAnulacaoRecurso: mapaAnulacaoReceitaRecurso[chaveMapaAnulacaoReceitaRecurso].valorAnulacaoRecurso + valorAnulacaoRecurso
      ];
    }senao{
      mapaAnulacaoReceitaRecurso[chaveMapaAnulacaoReceitaRecurso] = [
        valorAnulacaoRecurso: valorAnulacaoRecurso
      ]
    }  
  }
  imprimir mapaAnulacaoReceita;
  /*FONTE DAS ARRECADACOES*/
  recursoReceitas = Dados.contabilidade.v1.recursos.receitas.arrecadacoes.busca(criterio: criteriosRecursosReceitas,campos: camposRecursoReceitas,ordenacao: "receitaArrecadacao.arrecadacao.data desc");
  
  percorrer(recursoReceitas) { recursoReceitas ->
    // COLOCANDO ZERO PARA ZERAR O CALCULO;
    valorDeducaoRecurso = 0.0;
    valorAnulacaoReceita = 0.0;
    valorAnulacaoRecurso = 0.0; 
    
    tipo = "Orçamentária";
    descricaoReceita = "";
    receitaArrecadacaoId = recursoReceitas.receitaArrecadacao.id;
    receitaOrcamentariaID = recursoReceitas.receitaArrecadacao.receitaOrcamentaria.id;
    entidadeID = recursoReceitas.entidade.id;
    entidadeNome = recursoReceitas.entidade.nome;
    numeroDoc = recursoReceitas.receitaArrecadacao.arrecadacao.numeroDocumento;
    naturezaClassificacao = recursoReceitas.receitaArrecadacao.receitaOrcamentaria.natureza.numero;
    naturezaClassificacao = utilitarios.formatarCampo(mascaraNatureza, naturezaClassificacao);
    se(recursoReceitas.receitaArrecadacao.arrecadacao.especificacao!=""){descricaoReceita = recursoReceitas.receitaArrecadacao.arrecadacao.especificacao +" "}
    descricaoReceita+= ""+recursoReceitas.receitaArrecadacao.receitaOrcamentaria.natureza.descricao;
    dataArrecadacao = recursoReceitas.receitaArrecadacao.arrecadacao.data;
    transacaoArrecadacao = recursoReceitas.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao;
    contaID = recursoReceitas.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.id;
    contaID2 = recursoReceitas.receitaArrecadacao.arrecadacao.contaBancariaEntidade.id;
    bancoArrecadacao = recursoReceitas.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.sigla;
    contaArrecadacao = recursoReceitas.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero;
    digitoArrecadacao = recursoReceitas.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito;
    valorReceita = recursoReceitas.receitaArrecadacao.valor
    valorArrecadado = recursoReceitas.receitaArrecadacao.arrecadacao.valor;
    recursoID = recursoReceitas.recurso.id;
    numeroRecurso = recursoReceitas.recurso.numero;
    descricaoRecurso = recursoReceitas.recurso.descricao;
    valorRecurso = recursoReceitas.valor;
    valorDeduzido = recursoReceitas.receitaArrecadacao.totalDeducoes;
    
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
    
    //IDENTIFICA VALOR DA DEUDUÇÃO DO RECURSO
    
    chaveMapaDeducaoRecurso = [
      idArrecadacao: receitaArrecadacaoId,
      deducaoRecursoId: recursoID
    ]
    
    se(mapaDeducaoRecurso[chaveMapaDeducaoRecurso]){
      valorDeducaoRecurso = mapaDeducaoRecurso[chaveMapaDeducaoRecurso].valorDeducaoRecursos  
    }
    //-----------------------------------------------------//
    
    
    //IDENTIFICA VALOR DA ANULACAO DA RECEITA
    chaveMapaAnulacaoReceita = [
      idArrecadacao: receitaArrecadacaoId,
      receitaOrcamentariaID: receitaOrcamentariaID,
      idRecurso: recursoID
    ]  
    
    se(mapaAnulacaoReceita[chaveMapaAnulacaoReceita]){
      valorAnulacaoReceita = mapaAnulacaoReceita[chaveMapaAnulacaoReceita].valorAnulacaoReceita
    }
    //-----------------------------------------------------//
    
    //IDENTIFICA VALOR DA ANULACAO DA RECEITA
    chaveMapaAnulacaoReceitaRecurso = [
      idArrecadacao: receitaArrecadacaoId,
      receitaOrcamentariaID: receitaOrcamentariaID,
      idRecurso: recursoID
    ]  
    
    se(mapaAnulacaoReceitaRecurso[chaveMapaAnulacaoReceitaRecurso]){
      valorAnulacaoRecurso = mapaAnulacaoReceitaRecurso[chaveMapaAnulacaoReceitaRecurso].valorAnulacaoRecurso
    }  

    fonte.inserirLinha([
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
      valorReceita: valorReceita,
      valorArrecadado: valorArrecadado,
      numeroRecurso: numeroRecurso,
      recursoID: recursoID,
      descricaoRecurso: descricaoRecurso,
      valorRecurso: valorRecurso,
      valorDeduzido: valorDeduzido,
      valorDeducaoRecurso: valorDeducaoRecurso,
      valorAnulacaoReceita: valorAnulacaoReceita,
      valorAnulacaoRecurso: valorAnulacaoRecurso,
      ordenador: ordenador
    ]);
 
  }  
  percorrer(listaRetencoes){ ro ->
    fonte.inserirLinha([
      tipo: ro.tipo,
      entidadeID: ro.entidadeID,
      entidadeNome: ro.entidadeNome,
      naturezaClassificacao: ro.naturezaClassificacao,
      descricaoReceita: ro.descricaoReceita,
      dataArrecadacao: ro.dataArrecadacao,
      receitaArrecadacaoId: ro.receitaArrecadacaoId,
      valorReceita: ro.valorReceita,
      numeroRecurso: ro.numeroRecurso,
      recursoID: ro.recursoID,
      descricaoRecurso: ro.descricaoRecurso,
      valorRecurso: ro.valorRecurso,
      ordenador: ro.ordenador,
      valorDeduzido: 0.0,
      valorAnulacaoReceita: 0.0,
      valorDeducaoRecurso: 0.0,
      valorAnulacaoRecurso: 0.0
    ]);
  }
  
}

se(p_tipo == "TD" || p_tipo =="E"){
  valorDeduzido = 0;
  valorDeducaoRecurso= 0;
  valorAnulacaoRecurso = 0.0;  
  
  mapaAnulacaoExtra = [:];
  mapaAnulacaoExtraRecurso = [:];
  
  //Identifica as anulações da arrecadação extra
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
  fonteAnulacoesExtras = Dados.contabilidade.v1.recursos.receitas.anulacoes.arrecadacaosExtrasOrcamentarias;  
  dadosAnulacoesExtras = fonteAnulacoesExtras.busca(campos: "recursoVinculo(recurso(id)), receitaAnulacaoArrecadacao(valor, receitaArrecadacao(id,receitaExtraExercicio.receitaExtra.id), anulacaoArrecadacao(anulacao(valor)))", criterio: criterioAnulacoesExtras)
  
  valorAnulacaoReceita = 0;
  percorrer (dadosAnulacoesExtras) { anx ->
    valorAnulacaoReceita += anx.receitaAnulacaoArrecadacao.valor;
    receitaArrecadacaoId = anx.receitaAnulacaoArrecadacao.receitaArrecadacao.id;
    idRecurso = anx.recursoVinculo.recurso.id;
    receitaOrcamentariaID = anx.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.id;
    valorAnulacaoReceita = anx.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.valor;
    valorAnulacaoRecurso = anx.receitaAnulacaoArrecadacao.valor;
    
    chaveMapaAnulacaoExtra = [
      receitaArrecadacaoId: receitaArrecadacaoId
    ];
    
    se(mapaAnulacaoExtra[chaveMapaAnulacaoExtra]){
      valorAnulacaoReceita = mapaAnulacaoExtra[chaveMapaAnulacaoExtra].valorAnulacaoReceita + valorAnulacaoReceita;
      mapaAnulacaoExtra[chaveMapaAnulacaoExtra] = [
        valorAnulacaoReceita: valorAnulacaoReceita
      ];
    }senao{
      mapaAnulacaoExtra[chaveMapaAnulacaoExtra] = [
        valorAnulacaoReceita: valorAnulacaoReceita
      ]
    }
    //recurso
    chaveMapaAnulacaoExtraRecurso = [
      receitaArrecadacaoId: receitaArrecadacaoId,
      receitaOrcamentariaID: receitaOrcamentariaID,
      recursoID: recursoID    
    ];
    
    se(mapaAnulacaoExtraRecurso[chaveMapaAnulacaoExtraRecurso]){
      valorAnulacaoRecurso = mapaAnulacaoExtraRecurso[chaveMapaAnulacaoExtraRecurso].valorAnulacaoRecurso + valorAnulacaoRecurso;
      mapaAnulacaoExtraRecurso[chaveMapaAnulacaoExtraRecurso] = [
        valorAnulacaoRecurso: valorAnulacaoRecurso
      ];
    }senao{
      mapaAnulacaoExtraRecurso[chaveMapaAnulacaoExtraRecurso] = [
        valorAnulacaoRecurso: valorAnulacaoRecurso
      ]
    }
  }
  
  /*ARRECADACOES EXTRAS*/
  camposArrecadacoesExtras = "receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.sigla,receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito,receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero,receitaArrecadacao.arrecadacao.contaBancariaEntidade.id,receitaArrecadacao.arrecadacao.data,receitaArrecadacao.arrecadacao.especificacao,receitaArrecadacao.arrecadacao.id,receitaArrecadacao.arrecadacao.numeroDocumento,receitaArrecadacao.arrecadacao.situacao,receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao,receitaArrecadacao.arrecadacao.valor,receitaArrecadacao.id,receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao,receitaArrecadacao.valor,recursoVinculo.entidade.id,recursoVinculo.entidade.nome,recursoVinculo.entidade.uf,recursoVinculo.recurso.descricao,recursoVinculo.recurso.id,recursoVinculo.recurso.numero,receitaArrecadacao.arrecadacao.contaBancariaEntidade.id,receitaArrecadacao.arrecadacao.tipoClassificacao";
  criterioArrecadacoesExtras = "receitaArrecadacao.arrecadacao.data >= $p_data_inicial and receitaArrecadacao.arrecadacao.data <= $p_data_final and receitaArrecadacao.exercicio.ano = $p_exercicio";
  se(p_entidade!= nulo){
    criterioArrecadacoesExtras += " and receitaArrecadacao.entidade.id in ($p_entidade)"; 
  }
  se(p_classificacao != nulo){
    criterioArrecadacoesExtras += " and receitaArrecadacao.receitaExtraExercicio.receitaExtra.id in ($p_classificacao)"; 
  }
  se(p_recurso != nulo){
    criterioArrecadacoesExtras += " and recursoVinculo.recurso.id in ($p_recurso)"; 
  }
  se(p_conta != nulo){    
    criterioArrecadacoesExtras += " and receitaArrecadacao.arrecadacao.contaBancariaEntidade.id in ($p_conta)"; 
  }

  fonteRecursosExtras = Dados.contabilidade.v1.recursos.receitas.arrecadacoesExtrasOrcamentarias;
  dadosRecursosExtras = fonteRecursosExtras.busca(campos: camposArrecadacoesExtras, criterio: criterioArrecadacoesExtras)
  
  percorrer (dadosRecursosExtras) { ArrecadacaoExtra ->
    // COLOCANDO ZERO PARA ZERAR O CALCULO;
    valorAnulacaoReceita = 0.0;
    
    tipo = "Extra";
    receitaArrecadacaoId = ArrecadacaoExtra.receitaArrecadacao.id;//receitaArrecadacao.arrecadacao.id
    entidadeID = ArrecadacaoExtra.recursoVinculo.entidade.id;
    entidadeNome = ArrecadacaoExtra.recursoVinculo.entidade.nome;
    numeroDoc = ArrecadacaoExtra.receitaArrecadacao.arrecadacao.numeroDocumento;
    descricaoReceita = ArrecadacaoExtra.receitaArrecadacao.arrecadacao.especificacao;
    dataArrecadacao = ArrecadacaoExtra.receitaArrecadacao.arrecadacao.data;
    transacaoArrecadacao = ArrecadacaoExtra.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao;
    contaId = ArrecadacaoExtra.receitaArrecadacao.arrecadacao.contaBancariaEntidade.id;
    bancoArrecadacao = ArrecadacaoExtra.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.sigla;
    contaArrecadacao = ArrecadacaoExtra.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero;
    digitoArrecadacao = ArrecadacaoExtra.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito;
    valorReceita = ArrecadacaoExtra.receitaArrecadacao.valor;
    valorArrecadado = ArrecadacaoExtra.receitaArrecadacao.arrecadacao.valor;
    valorRecurso = ArrecadacaoExtra.receitaArrecadacao.arrecadacao.valor;
    numeroRecurso = ArrecadacaoExtra.recursoVinculo.recurso.numero;
    recursoID = ArrecadacaoExtra.recursoVinculo.recurso.id;
    descricaoRecurso = ArrecadacaoExtra.recursoVinculo.recurso.descricao;
    naturezaClassificacao = ArrecadacaoExtra.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao;
    
    se(p_agruparPor=="N"){
      ordenador = naturezaClassificacao;
    }
    se(p_agruparPor=="C"){
      ordenador = contaArrecadacao;
    }
    se(p_agruparPor==""){
      ordenador = dataArrecadacao.formatar("yyyy-MM-dd");
    }
     
    //IDENTIFICA VALOR DA ANULACAO DA RECEITA
    chaveMapaAnulacaoExtra = [
      receitaArrecadacaoId: receitaArrecadacaoId
    ]  
    
    se(mapaAnulacaoExtra[chaveMapaAnulacaoExtra]){
      valorAnulacaoReceita = mapaAnulacaoExtra[chaveMapaAnulacaoExtra].valorAnulacaoReceita
    }
    //-----------------------------------------------------//
    
    //IDENTIFICA VALOR DA ANULACAO DA RECEITA
    chaveMapaAnulacaoExtraRecurso = [
      receitaArrecadacaoId: receitaArrecadacaoId,
      recursoID: recursoID
    ]  
    
    se(mapaAnulacaoExtraRecurso[chaveMapaAnulacaoExtraRecurso]){
      valorAnulacaoRecurso = mapaAnulacaoExtraRecurso[chaveMapaAnulacaoExtraRecurso].valorAnulacaoRecurso
    }  
    fonte.inserirLinha([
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
      valorReceita: valorReceita,
      valorArrecadado: valorArrecadado,
      numeroRecurso: numeroRecurso,
      recursoID: recursoID,
      descricaoRecurso: descricaoRecurso,
      valorRecurso: valorRecurso,
      valorDeduzido: valorDeduzido,
      valorDeducaoRecurso: valorDeducaoRecurso,
      valorAnulacaoReceita: valorAnulacaoReceita,
      valorAnulacaoRecurso: valorAnulacaoRecurso,
      ordenador: ordenador
    ]);
    // COLOCANDO ZERO PARA ZERAR O CALCULO;
    valorAnulacaoReceita = 0.0;
  } 
  percorrer(listaRetencoesEx){ re ->
    fonte.inserirLinha([
      tipo: re.tipo,
      entidadeID: re.entidadeID,
      entidadeNome: re.entidadeNome,
      naturezaClassificacao: re.naturezaClassificacao,
      descricaoReceita: re.descricaoReceita,
      dataArrecadacao: re.dataArrecadacao,
      receitaArrecadacaoId: re.receitaArrecadacaoId,
      valorReceita: re.valorReceita,
      numeroRecurso: re.numeroRecurso,
      recursoID: re.recursoID,
      descricaoRecurso: re.descricaoRecurso,
      valorRecurso: re.valorRecurso,
      ordenador: re.ordenador,
      valorDeduzido: 0.0,
      valorAnulacaoReceita: 0.0,
      valorDeducaoRecurso: 0.0,
      valorAnulacaoRecurso: 0.0
    ]);
  }
  
}
retornar fonte;
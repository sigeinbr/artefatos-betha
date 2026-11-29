// Monta o objeto contendo a definição da fonte de dados
esquema = [
  entidadeDespesa: Esquema.caracter,
  entidadeDespesaNome : Esquema.caracter,
  numOrganograma: Esquema.caracter,
  descOrganograma: Esquema.caracter,
  numOrganogramaOrgao: Esquema.caracter,
  descOrganogramaOrgao: Esquema.caracter,
  numNatureza: Esquema.caracter,
  descNatureza: Esquema.caracter,
  nivel: Esquema.caracter,
  nivelDespesa: Esquema.caracter,
  tipoNatureza: Esquema.caracter,
  valorRelatorio: Esquema.numero,
  mesInicio : Esquema.caracter,
  mesFim : Esquema.caracter,
  nomeAssinante1 : Esquema.caracter,
  funcaoAssinante1 : Esquema.caracter,
  nomeAssinante2 : Esquema.caracter,
  funcaoAssinante2 : Esquema.caracter,
  nomeAssinante3 : Esquema.caracter,
  funcaoAssinante3 : Esquema.caracter,
  nomeAssinante4 : Esquema.caracter,
  funcaoAssinante4 : Esquema.caracter,
  nomeAssinante5 : Esquema.caracter,
  funcaoAssinante5 : Esquema.caracter
];

// Cria a fonte dinâmica propriamente dita
fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros inseridos pelo usuário
p_exercicio       = parametros.p_exercicio.valor;
p_consolidado     = parametros.p_consolidado?.selecionado.valor;
p_entidadeId      = parametros.p_entidadeId?.selecionados?.valor?:nulo;
p_periodo_inicial = parametros.p_periodo_inicial?.valor?:nulo;
p_periodo_final = parametros.p_periodo_final?.valor?:nulo;
p_liquidada     = parametros.p_liquidada.selecionado.valor;
p_assinantes = parametros.p_assinantes?.selecionado?.valor?:nulo;
p_tipoPeriodo = parametros.p_tipoPeriodo?.selecionado.valor;
p_nivel_natureza = Integer.valueOf(String.valueOf(parametros.p_nivel_natureza.valor));
// Se o tipo de período for 'Anual', seta o valor dos meses de acordo
// Se for mensal e o usuário deixar mesInicio em branco, seta valor 1
// Se for mensal e o usuário deixar mesFim em branco, seta como o mês atual

se(p_tipoPeriodo == "A") {
  p_periodo_inicial = 1;
  p_periodo_final    = 12;
} senao {
  se(!p_periodo_inicial) { p_periodo_inicial = 1;  }
  se(!p_periodo_final)    { p_periodo_final    = 12; }
}

if(p_periodo_inicial > 12 || p_periodo_final > 12){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' e 'Mês Fim', deve ser compreendido entre 1 e 12!")
}

if(p_periodo_inicial > p_periodo_final){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' não pode ser maior que o argumento 'Mês Fim'!")
}


valorRelatorio = 0.0;

auxConfiguracaoOrganograma = ""

// Define variáveis utilizadas durante a lógica
mapaBalanceteDespesa = [:];

// Faz a busca na fonte de dados de movimentação da despesa
criteriosBalDespesa = "exercicio.ano = $p_exercicio and mes >= $p_periodo_inicial and mes <= $p_periodo_final";

// Configura o parâmetro opcional de entidade
se(p_entidadeId){
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 
  criteriosBalDespesa += " and entidade.id in ($p_entidadeId)";}

// Cria variável organizando a ordenação da busca na fonte de balancete de despesa
ordenacaoBalDespesa = "entidade.id, despesa.organograma.numero, despesa.natureza.numero";

// Campos que serão lidos do balancete de despesas
camposBalDespesa = "exercicio.ano,entidade(id,nome), despesa.organograma(numero, descricao,nivel,configuracao.id),despesa.organograma.organogramaPai(nivel,numero,descricao), despesa.natureza(numero, descricao), valorEmpenhado, valorLiquidado, valorPago, mes, tipoRegistro, despesa.natureza.nivel,naturezaNivel1(numero, nivel, descricao, tipo),naturezaNivel2(numero, nivel, descricao, tipo), naturezaNivel3(numero, nivel, descricao, tipo), naturezaNivel4(numero, nivel, descricao, tipo), naturezaNivel5(numero, nivel, descricao, tipo), naturezaNivel6(numero, nivel, descricao, tipo), naturezaNivel7(numero, nivel, descricao, tipo), naturezaNivel8(numero, nivel, descricao, tipo),naturezaNivel9(numero, nivel, descricao, tipo),naturezaNivel10(numero, nivel, descricao, tipo),empenho.natureza(descricao,nivel,numero)";

// Objeto de busca na fonte de balancetes de despesa
movimentacaoDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa.busca(criterio: criteriosBalDespesa, campos: camposBalDespesa,ordenacao: ordenacaoBalDespesa);

// Loop percorrendo os dados retornados 
nivelMaxElemento = "";

// Objeto de busca na fonte de balancetes de despesa
movimentacaoDespesa = Dados.contabilidade
.v1
.movimentacaoBalanceteMensalDespesa
.busca(criterio: criteriosBalDespesa, 
       campos: camposBalDespesa,
       ordenacao: ordenacaoBalDespesa);

// Loop percorrendo os dados retornados 
percorrer(movimentacaoDespesa) {bDespesa ->
  
  // Organiza os campos relevantes da fonte para serem utilizados no relatório
  mes           = bDespesa.mes;    
  entidadeDespesa = bDespesa.entidade.id;
  entidadeDespesaNome = bDespesa.entidade.nome;
  nivelDespesa = bDespesa.despesa.natureza.nivel;
  valorEmpenhado = bDespesa.valorEmpenhado?:0.0;
  valorLiquidado = bDespesa.valorLiquidado?:0.0;
  valorPago = bDespesa.valorPago?:0.0;
  auxConfiguracaoOrganograma = bDespesa.despesa.organograma.configuracao.id
  //identifica Orgao/Unidade
  
  //Orgao
  numOrganogramaOrgao  = bDespesa.despesa.organograma.organogramaPai.numero;
  nivelOrganogramaOrgao  = bDespesa.despesa.organograma.organogramaPai.nivel;
  descOrganogramaOrgao = bDespesa.despesa.organograma.organogramaPai.descricao;
  
  //Unidade
  numOrganograma  = bDespesa.despesa.organograma.numero;
  nivelOrganograma  = bDespesa.despesa.organograma.nivel;
  descOrganograma = bDespesa.despesa.organograma.descricao;
  
  
  //Identifica o Nivel mais analitico da Despesa
  /*switch(p_nivel_natureza) {
    case 10 :
    numNaturezaDespesa = bDespesa.naturezaNivel10.numero
    descNaturezaDespesa = bDespesa.naturezaNivel10.descricao
    nivelnaturezaDespesa = bDespesa.naturezaNivel10.nivel
    break; 
    case 9 : 
    numNaturezaDespesa = bDespesa.naturezaNivel9.numero
    descNaturezaDespesa = bDespesa.naturezaNivel9.descricao
    nivelnaturezaDespesa = bDespesa.naturezaNivel9.nivel
    break; 
    case 8 : 
    numNaturezaDespesa = bDespesa.naturezaNivel8.numero
    descNaturezaDespesa = bDespesa.naturezaNivel8.descricao
    nivelnaturezaDespesa = bDespesa.naturezaNivel8.nivel
    break; 
    case 7 : 
    numNaturezaDespesa = bDespesa.naturezaNivel7.numero
    descNaturezaDespesa = bDespesa.naturezaNivel7.descricao
    nivelnaturezaDespesa = bDespesa.naturezaNivel7.nivel
    break; 
    case 6 : 
    numNaturezaDespesa = bDespesa.naturezaNivel6.numero
    descNaturezaDespesa = bDespesa.naturezaNivel6.descricao
    nivelnaturezaDespesa = bDespesa.naturezaNivel6.nivel
    break; 
    case 5 : 
    numNaturezaDespesa = bDespesa.naturezaNivel5.numero
    descNaturezaDespesa = bDespesa.naturezaNivel5.descricao
    nivelnaturezaDespesa = bDespesa.naturezaNivel5.nivel
    break; 
    case 4 : 
    numNaturezaDespesa = bDespesa.naturezaNivel4.numero
    descNaturezaDespesa = bDespesa.naturezaNivel4.descricao
    nivelnaturezaDespesa = bDespesa.naturezaNivel4.nivel  
    break; 
    case 3 : 
    numNaturezaDespesa = bDespesa.naturezaNivel3.numero
    descNaturezaDespesa = bDespesa.naturezaNivel3.descricao
    nivelnaturezaDespesa = bDespesa.naturezaNivel3.nivel
    break; 
  }*/
  
  
se(bDespesa.naturezaNivel10.nivel == bDespesa.empenho.natureza.nivel){
numNaturezaDespesa = bDespesa.naturezaNivel10.numero;
descNaturezaDespesa = bDespesa.naturezaNivel10.descricao;
nivelnaturezaDespesa = bDespesa.naturezaNivel10.nivel;
}senao{
se(bDespesa.naturezaNivel9.nivel == bDespesa.empenho.natureza.nivel){
numNaturezaDespesa = bDespesa.naturezaNivel9.numero;
descNaturezaDespesa = bDespesa.naturezaNivel9.descricao;
nivelnaturezaDespesa = bDespesa.naturezaNivel9.nivel;
}senao{  
se(bDespesa.naturezaNivel8.nivel == bDespesa.empenho.natureza.nivel){
numNaturezaDespesa = bDespesa.naturezaNivel8.numero;
descNaturezaDespesa = bDespesa.naturezaNivel8.descricao;
nivelnaturezaDespesa = bDespesa.naturezaNivel8.nivel;
}senao{
se(bDespesa.naturezaNivel7.nivel == bDespesa.empenho.natureza.nivel){
numNaturezaDespesa = bDespesa.naturezaNivel7.numero;
descNaturezaDespesa = bDespesa.naturezaNivel7.descricao;
nivelnaturezaDespesa = bDespesa.naturezaNivel7.nivel;
}senao{
se(bDespesa.naturezaNivel6.nivel == bDespesa.empenho.natureza.nivel){
numNaturezaDespesa = bDespesa.naturezaNivel6.numero;
descNaturezaDespesa = bDespesa.naturezaNivel6.descricao;
nivelnaturezaDespesa = bDespesa.naturezaNivel6.nivel;
}senao{
se(bDespesa.naturezaNivel5.nivel == bDespesa.empenho.natureza.nivel){
numNaturezaDespesa = bDespesa.naturezaNivel5.numero;
descNaturezaDespesa = bDespesa.naturezaNivel5.descricao;
nivelnaturezaDespesa = bDespesa.naturezaNivel5.nivel;
}senao{
se(bDespesa.naturezaNivel4.nivel == bDespesa.empenho.natureza.nivel){
numNaturezaDespesa = bDespesa.naturezaNivel4.numero;
descNaturezaDespesa = bDespesa.naturezaNivel4.descricao;
nivelnaturezaDespesa = bDespesa.naturezaNivel4.nivel;
}senao{  
se(bDespesa.naturezaNivel3.nivel == bDespesa.empenho.natureza.nivel){
numNaturezaDespesa = bDespesa.naturezaNivel3.numero;
descNaturezaDespesa = bDespesa.naturezaNivel3.descricao;
nivelnaturezaDespesa = bDespesa.naturezaNivel3.nivel;
}senao{
se(bDespesa.naturezaNivel2.nivel == bDespesa.empenho.natureza.nivel){
numNaturezaDespesa = bDespesa.naturezaNivel2.numero;
descNaturezaDespesa = bDespesa.naturezaNivel2.descricao;
nivelnaturezaDespesa = bDespesa.naturezaNivel2.nivel;
continuar(); }senao{
se(bDespesa.naturezaNivel1.nivel == bDespesa.empenho.natureza.nivel){
numNaturezaDespesa = bDespesa.naturezaNivel1.numero;
descNaturezaDespesa = bDespesa.naturezaNivel1.descricao;
nivelnaturezaDespesa = bDespesa.naturezaNivel1.nivel;}
}}}}}}}}}

  
  
  // Objeto contendo os campos que agruparão os resultados
  grupo = [
    entidadeDespesa: entidadeDespesa,
    entidadeDespesaNome: entidadeDespesaNome,
    numOrganograma: numOrganograma,
    descOrganograma: descOrganograma,
    numOrganogramaOrgao: numOrganogramaOrgao,
    descOrganogramaOrgao: descOrganogramaOrgao,
    numNaturezaDespesa: numNaturezaDespesa,
    descNaturezaDespesa: descNaturezaDespesa,
    nivelnaturezaDespesa: nivelnaturezaDespesa
  ];
  
  // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
  se(mapaBalanceteDespesa[grupo]) {
    mapaBalanceteDespesa[grupo] = [
      valorEmpenhado: mapaBalanceteDespesa[grupo].valorEmpenhado + valorEmpenhado,
      valorLiquidado: mapaBalanceteDespesa[grupo].valorLiquidado + valorLiquidado,
      valorPago: mapaBalanceteDespesa[grupo].valorPago + valorPago,   
      tipoNatureza: "A"
    ];    
  } senao {
    mapaBalanceteDespesa[grupo] = [
      valorEmpenhado: valorEmpenhado,
      valorLiquidado: valorLiquidado,
      valorPago: valorPago,
      tipoNatureza: "A"
    ];
  }
  //imprimir mapaBalanceteDespesa;
  
  // percorrer(de: 1, ate: (nivelnaturezaDespesa - 1)) { i ->
  percorrer(de: 1, ate: (p_nivel_natureza - 1)) { i ->
    se(i == 1) {
      nivelNaturezaDespesaAtual = bDespesa.naturezaNivel1.nivel;
      numNaturezaDespesaAtual = bDespesa?.naturezaNivel1?.numero?:null;
      descNaturezaDespesaAtual = bDespesa.naturezaNivel1.descricao;
      se(numNaturezaDespesaAtual == null){continuar()}
    }    
    se(i == 2) {
      nivelNaturezaDespesaAtual = bDespesa.naturezaNivel2.nivel;
      numNaturezaDespesaAtual = bDespesa?.naturezaNivel2?.numero?:null;
      descNaturezaDespesaAtual = bDespesa.naturezaNivel2.descricao;
      se(numNaturezaDespesaAtual == null || bDespesa.naturezaNivel2.tipo == 'ANALITICO'){continuar()}
    }        
    se(i == 3) {
      nivelNaturezaDespesaAtual = bDespesa.naturezaNivel3.nivel;
      numNaturezaDespesaAtual = bDespesa?.naturezaNivel3?.numero?:null;
      descNaturezaDespesaAtual = bDespesa.naturezaNivel3.descricao;
      se(numNaturezaDespesaAtual == null || bDespesa.naturezaNivel3.tipo == 'ANALITICO'){continuar()}
    }    
    se(i == 4) {
      nivelNaturezaDespesaAtual = bDespesa.naturezaNivel4.nivel;
      numNaturezaDespesaAtual = bDespesa?.naturezaNivel4?.numero?:null;
      descNaturezaDespesaAtual = bDespesa.naturezaNivel4.descricao;
      se(numNaturezaDespesaAtual == null || bDespesa.naturezaNivel4.tipo == 'ANALITICO'){continuar()}
    }
    se(i == 5) {
      nivelNaturezaDespesaAtual = bDespesa.naturezaNivel5.nivel;
      numNaturezaDespesaAtual = bDespesa?.naturezaNivel5?.numero?:null;
      descNaturezaDespesaAtual = bDespesa.naturezaNivel5.descricao;
      se(numNaturezaDespesaAtual == null || bDespesa.naturezaNivel5.tipo == 'ANALITICO'){continuar()}
    }
    se(i == 6) {
      nivelNaturezaDespesaAtual = bDespesa.naturezaNivel6.nivel;
      numNaturezaDespesaAtual = bDespesa?.naturezaNivel6?.numero?:null;
      descNaturezaDespesaAtual = bDespesa.naturezaNivel6.descricao;
      se(numNaturezaDespesaAtual == null || bDespesa.naturezaNivel6.tipo == 'ANALITICO'){continuar()}
    }
    se(i == 7) {
      nivelNaturezaDespesaAtual = bDespesa.naturezaNivel7.nivel;
      numNaturezaDespesaAtual = bDespesa?.naturezaNivel7?.numero?:null;
      descNaturezaDespesaAtual = bDespesa.naturezaNivel7.descricao;
      se(numNaturezaDespesaAtual == null || bDespesa.naturezaNivel7.tipo == 'ANALITICO'){continuar()}
    }
    se(i == 8) {
      nivelNaturezaDespesaAtual = bDespesa.naturezaNivel8.nivel;
      numNaturezaDespesaAtual = bDespesa?.naturezaNivel8?.numero?:null;
      descNaturezaDespesaAtual = bDespesa.naturezaNivel8.descricao;
      se(numNaturezaDespesaAtual == null || bDespesa.naturezaNivel8.tipo == 'ANALITICO'){continuar()}
    }      
    se(i == 9) {
      nivelNaturezaDespesaAtual = bDespesa.naturezaNivel9.nivel;
      numNaturezaDespesaAtual = bDespesa?.naturezaNivel9?.numero?:null;
      descNaturezaDespesaAtual = bDespesa.naturezaNivel9.descricao;
      se(numNaturezaDespesaAtual == null || bDespesa.naturezaNivel9.tipo == 'ANALITICO'){continuar()}
    }      
    se(i == 10) {
      nivelNaturezaDespesaAtual = bDespesa.naturezaNivel10.nivel;
      numNaturezaDespesaAtual = bDespesa?.naturezaNivel10?.numero?:null;
      descNaturezaDespesaAtual = bDespesa.naturezaNivel10.descricao;
      se(numNaturezaDespesaAtual == null || bDespesa.naturezaNivel10.tipo == 'ANALITICO'){continuar()}
    }      
    se(nivelNaturezaDespesaAtual != i) { continuar(); } // isso if existe porque pode acontecer que na movimentação sintetica o nivel de uma para outra pode dar um saldo, exemplo : pular do nivel 5 para o 3.
    
    grupo = [
      entidadeDespesa: entidadeDespesa,
      entidadeDespesaNome: entidadeDespesaNome,
      numOrganograma: numOrganograma,
      descOrganograma: descOrganograma,
      numOrganogramaOrgao: numOrganogramaOrgao,
      descOrganogramaOrgao: descOrganogramaOrgao,
      numNaturezaDespesa: numNaturezaDespesaAtual,
      descNaturezaDespesa: descNaturezaDespesaAtual,
      nivelnaturezaDespesa: nivelNaturezaDespesaAtual
    ];
    
    se(mapaBalanceteDespesa[grupo]) {
      mapaBalanceteDespesa[grupo] = [
        valorEmpenhado: mapaBalanceteDespesa[grupo].valorEmpenhado + valorEmpenhado,
        valorLiquidado: mapaBalanceteDespesa[grupo].valorLiquidado + valorLiquidado,
        valorPago: mapaBalanceteDespesa[grupo].valorPago + valorPago,   
        tipoNatureza: "S"
      ];    
    } senao {
      mapaBalanceteDespesa[grupo] = [
        valorEmpenhado: valorEmpenhado,
        valorLiquidado: valorLiquidado,
        valorPago: valorPago,
        tipoNatureza: "S"
      ];
    }
  }  //fim percorrrerNivel
}//fim percorrer despesa

/*FONTE DOS ASSINANTES*/
assinantes = Dados.contabilidade.v1.assinatura ;
camposAssinantes = "assinante.nome,assinante.cpfFormatado,assinante.funcao,assinante.complemento,ordem";

se (p_assinantes != nulo){
  criterioAssinantes = "grupoConfiguracaoAssinatura.id = $p_assinantes";
}senao{
  criterioAssinantes = "grupoConfiguracaoAssinatura.id = 0";
}


nomeAssinante1 ="";
funcaoAssinante1 ="";
nomeAssinante2 ="";
funcaoAssinante2 ="";
nomeAssinante3 ="";
funcaoAssinante3 ="";
nomeAssinante4 ="";
funcaoAssinante4 ="";
nomeAssinante5 ="";
funcaoAssinante5 ="";

percorrer(assinantes.busca(campos: camposAssinantes,criterio:criterioAssinantes,ordenacao:"assinante.ordem asc")){ assinatura ->
  
  
  se(assinatura.ordem == 1){
    nomeAssinante1 = assinatura.assinante.nome;
    funcaoAssinante1 = assinatura.assinante.funcao;
    continuar();
  }
  se(assinatura.ordem == 2){
    nomeAssinante2 = assinatura.assinante?.nome;
    funcaoAssinante2 = assinatura.assinante?.funcao;
    continuar();
  }
  se(assinatura.ordem == 3){
    nomeAssinante3 = assinatura.assinante?.nome;
    funcaoAssinante3 = assinatura.assinante?.funcao;
    continuar();
  }
  se(assinatura.ordem == 4){
    nomeAssinante4 = assinatura.assinante?.nome;
    funcaoAssinante4 = assinatura.assinante?.funcao;
    continuar();
  }
  se(assinatura.ordem == 5){
    nomeAssinante5 = assinatura.assinante?.nome;
    funcaoAssinante5 = assinatura.assinante?.funcao;
    continuar();
  }
}

/*Nivel Organograma*/

niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas
camposNiveisOrganogramas = "configuracao.id,nivel,digitos"
criterioNiveisOrganogramas = "nivel in (1,2)"


se(auxConfiguracaoOrganograma != ""){
  criterioNiveisOrganogramas += " and configuracao.id = $auxConfiguracaoOrganograma";
}

niveisOrganogramas = niveisOrganogramas.busca(campos: camposNiveisOrganogramas,
                                              criterio: criterioNiveisOrganogramas,
                                              ordenacao: "nivel asc");
auxOrgan = "";
auxUnid = "";
percorrer(niveisOrganogramas){ niveis -> 
  se(niveis.nivel == 1){
    auxOrgan = niveis.digitos;
  }senao{
    se(niveis.nivel == 2){
      auxUnid = niveis.digitos;
    }senao{
      parar();
    }
  }
}
// 

array_debug = []

// Retorna os resultados gerados na coleção
mapaBalanceteDespesa.each{ k, v ->
  
  se(p_liquidada == "E") { valorRelatorio = v.valorEmpenhado; }
  se(p_liquidada == "L") { valorRelatorio = v.valorLiquidado; }
  se(p_liquidada == "P") { valorRelatorio = v.valorPago;} 
  
  // debug 
  array_debug << [
    entidadeDespesa: k.entidadeDespesa,
    entidadeDespesaNome: k.entidadeDespesaNome,
    numOrganograma: k.numOrganograma.subTexto(auxOrgan,auxUnid),
    descOrganograma: k.descOrganograma,
    numOrganogramaOrgao: k.numOrganogramaOrgao.subTexto(0,auxOrgan),
    descOrganogramaOrgao: k.descOrganogramaOrgao,
    numNatureza: k.numNaturezaDespesa,
    descNatureza: k.descNaturezaDespesa,
    nivel: k.nivelnaturezaDespesa,
    nivelDespesa: k.nivelDespesa,
    tipoNatureza: v.tipoNatureza,
    valorRelatorio: valorRelatorio,
    mesInicio: "" + p_periodo_inicial,
    mesFim: "" + p_periodo_final,
    nomeAssinante1 : nomeAssinante1,
    funcaoAssinante1 : funcaoAssinante1,
    nomeAssinante2 : nomeAssinante2,
    funcaoAssinante2 : funcaoAssinante2,
    nomeAssinante3 : nomeAssinante3,
    funcaoAssinante3 : funcaoAssinante3,
    nomeAssinante4 : nomeAssinante4,
    funcaoAssinante4 : funcaoAssinante4,
    nomeAssinante5 : nomeAssinante5,
    funcaoAssinante5 : funcaoAssinante5   
  ]

  
  se((p_consolidado == "S" && k.numNaturezaDespesa.subTexto(2,2) != '91' && valorRelatorio != 0) ||
     (p_consolidado == "N" && valorRelatorio != 0)){
    fonte.inserirLinha([
      entidadeDespesa: k.entidadeDespesa,
      entidadeDespesaNome: k.entidadeDespesaNome,
      numOrganograma: k.numOrganograma.subTexto(auxOrgan,auxUnid),
      descOrganograma: k.descOrganograma,
      numOrganogramaOrgao: k.numOrganogramaOrgao.subTexto(0,auxOrgan),
      descOrganogramaOrgao: k.descOrganogramaOrgao,
      numNatureza: k.numNaturezaDespesa,
      descNatureza: k.descNaturezaDespesa,
      nivel: k.nivelnaturezaDespesa,
      nivelDespesa: k.nivelDespesa,
      tipoNatureza: v.tipoNatureza,
      valorRelatorio: valorRelatorio,
      mesInicio: "" + p_periodo_inicial,
      mesFim: "" + p_periodo_final,
      nomeAssinante1 : nomeAssinante1,
      funcaoAssinante1 : funcaoAssinante1,
      nomeAssinante2 : nomeAssinante2,
      funcaoAssinante2 : funcaoAssinante2,
      nomeAssinante3 : nomeAssinante3,
      funcaoAssinante3 : funcaoAssinante3,
      nomeAssinante4 : nomeAssinante4,
      funcaoAssinante4 : funcaoAssinante4,
      nomeAssinante5 : nomeAssinante5,
      funcaoAssinante5 : funcaoAssinante5   
    ]);
  }    
}
imprimir array_debug
retornar fonte;
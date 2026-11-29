utilitarios = Scripts.utilitarios_contabil_cloud.importar()
def siaficIdentificacao = utilitarios.siaficIdentificacao()

// Gera a definição da fonte de dados dinâmica
esquema = [
    entidadeId: Esquema.caracter,
    entidadeNome: Esquema.caracter,
    numeroNaturezaReceita: Esquema.caracter,
    descNaturezaReceita: Esquema.caracter,
  	nivelNaturezaReceita: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descRecurso: Esquema.caracter,
    ehDeducao: Esquema.caracter,
    descDeducao: Esquema.caracter,
    valorPrevisto: Esquema.numero,
    valorAlteracao: Esquema.numero,
    valorRealizado: Esquema.numero,
    valorInicioPeriodo: Esquema.numero,
    valorFimPeriodo: Esquema.numero,
    valorPeriodo: Esquema.numero,
    tipoNatureza: Esquema.caracter,
    mesInicio : Esquema.caracter,
    mesFim : Esquema.caracter,
    listaAssinaturas: Esquema.lista(Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
  ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
p_exercicio   =  parametros.p_exercicio.valor;
p_consolidado = parametros.p_consolidado.selecionado.valor;
p_entidadeId  = parametros.p_entidadeId.valor?:nulo;
p_assinantes  = parametros.p_assinantes?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

/*LISTA ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)		

// Configura as variáveis advindas de parâmetros de seleção múltipla
se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); }
 
  mesInicio = 1;
  mesFim  = 12;  

// Declaração de demais variáveis utilizadas na lógica
mapaReceitas = [:];
objReceita = [];

// Configuração dos filtros da busca 
criteriosReceitas = "exercicio.ano = $p_exercicio"            

// Configura o parâmetro opcional de entidade
se(p_entidadeId) {
    criteriosReceitas += " and entidade.id in ($p_entidadeId)"; }

// Lista os campos necessários no retorno da busca
camposReceitas = "receita.numero,receita.natureza(numero, descricao, tipo, nivel), valorPrevisto, valorAlteracao, valorRealizado, deducaoExercicio.deducaoReceita.descricao, recurso(numero, descricao), mes, entidade(id, nome), naturezaNivel1(numero, descricao, tipo), naturezaNivel2(numero, descricao, tipo), naturezaNivel3(numero, descricao, tipo), naturezaNivel4(numero, descricao, tipo), naturezaNivel5(numero, descricao, tipo), naturezaNivel6(numero, descricao, tipo), naturezaNivel7(numero, descricao, tipo), naturezaNivel8(numero, descricao, tipo), naturezaNivel9(numero, descricao, tipo), naturezaNivel10(numero, descricao, tipo)";

// Faz a ordenação do resultado da busca
ordenacaoReceitas = "receita.natureza.numero asc, deducaoExercicio.id desc, recurso.id asc";

// Realiza a busca propriamente dita nos balancetes de receitas
bReceitas = Dados.contabilidade
                  .v1
                  .movimentacaoBalanceteMensalReceita
                  .busca(criterio: criteriosReceitas,
                         campos: camposReceitas,
                         ordenacao: ordenacaoReceitas);

// Loop dos dados retornados
percorrer(bReceitas) { bReceitas ->
  //Organiza variáveis e trata resultados
  entidadeId      = bReceitas.entidade.id?:"";
  entidadeNome      = bReceitas.entidade.nome?:"";
  mes           = bReceitas.mes;
  valorPrevisto     = bReceitas.valorPrevisto?:0.0;
  valorAlteracao    = bReceitas.valorAlteracao?:0.0;
  valorRealizado    = bReceitas.valorRealizado?:0.0;
  valorInicioPeriodo  = 0.0;
  valorFimPeriodo     = 0.0;
  valorPeriodo        = 0.0;
  descDeducao       = bReceitas.deducaoExercicio?.deducaoReceita?.descricao?:"nulo";
  
  valorFimPeriodo = bReceitas.valorRealizado;
    
  se(mes >= mesInicio && mes <= mesFim){
  	valorPeriodo = bReceitas.valorRealizado;
  }
   
  // Gera flag indicadora de dedução para simplificar lógica no jasper
  se(descDeducao != "nulo") {
    ehDeducao = "S"; 
  } senao {
    ehDeducao = "N"; 
  }
    
  grupo = [
    entidadeId: entidadeId,
    entidadeNome: entidadeNome,
    numeroNaturezaReceita: bReceitas.receita.natureza.numero,
    descNaturezaReceita: bReceitas.receita.natureza.descricao,
    nivelNaturezaReceita: bReceitas.receita.natureza.nivel,
    numeroRecurso: bReceitas.recurso.numero,
    descRecurso: bReceitas.recurso.descricao,
    ehDeducao: ehDeducao,
    descDeducao: descDeducao
  ];
  
  se(mapaReceitas[grupo]) {
    mapaReceitas[grupo] = [
      valorPrevisto: mapaReceitas[grupo].valorPrevisto + valorPrevisto,
      valorAlteracao: mapaReceitas[grupo].valorAlteracao + valorAlteracao,
      valorRealizado: mapaReceitas[grupo].valorRealizado + valorRealizado,
    valorInicioPeriodo: mapaReceitas[grupo].valorInicioPeriodo + valorInicioPeriodo,
    valorFimPeriodo: mapaReceitas[grupo].valorFimPeriodo + valorFimPeriodo,
    valorPeriodo: mapaReceitas[grupo].valorPeriodo + valorPeriodo,
    tipoNatureza: "A"
    ];
  } senao {
    mapaReceitas[grupo] = [
      valorPrevisto: valorPrevisto,
      valorAlteracao: valorAlteracao,
      valorRealizado: valorRealizado,
      valorInicioPeriodo: valorInicioPeriodo,
      valorFimPeriodo: valorFimPeriodo,
      valorPeriodo:  valorPeriodo,
      tipoNatureza: "A"
    ];    
  }

  // FAZ AS VERIFICAÇÕES DE NATUREZAS SINTÉTICAS 
    nivelMaxNatureza = bReceitas.receita.natureza.nivel;
    percorrer(de: 1, ate: (nivelMaxNatureza - 1)) { i ->
      numeroNaturezaAtual   = "";
      descNaturezaAtual   = "";      
      // Deduz de qual campo será lido as informações da natureza
      se(i == 1) {
        numeroNaturezaAtual = bReceitas.naturezaNivel1.numero;
        descNaturezaAtual = bReceitas.naturezaNivel1.descricao; }
      se(i == 2) {
        numeroNaturezaAtual = bReceitas.naturezaNivel2.numero;
        descNaturezaAtual = bReceitas.naturezaNivel2.descricao; }
      se(i == 3) {
        numeroNaturezaAtual = bReceitas.naturezaNivel3.numero;
        descNaturezaAtual = bReceitas.naturezaNivel3.descricao; }
      se(i == 4) {
        numeroNaturezaAtual = bReceitas.naturezaNivel4.numero;
        descNaturezaAtual = bReceitas.naturezaNivel4.descricao; }
      se(i == 5) {
        numeroNaturezaAtual = bReceitas.naturezaNivel5.numero;
        descNaturezaAtual = bReceitas.naturezaNivel5.descricao; }
      se(i == 6) {
        numeroNaturezaAtual = bReceitas.naturezaNivel6.numero;
        descNaturezaAtual = bReceitas.naturezaNivel6.descricao; }
      se(i == 7) {
        numeroNaturezaAtual = bReceitas.naturezaNivel7.numero;
        descNaturezaAtual = bReceitas.naturezaNivel7.descricao; }
      se(i == 8) {
        numeroNaturezaAtual = bReceitas.naturezaNivel8.numero;
        descNaturezaAtual = bReceitas.naturezaNivel8.descricao; }
      se(i == 9) {
        numeroNaturezaAtual = bReceitas.naturezaNivel9.numero;
        descNaturezaAtual = bReceitas.naturezaNivel9.descricao; }
      se(i == 10) {
        numeroNaturezaAtual = bReceitas.naturezaNivel10.numero;
        descNaturezaAtual = bReceitas.naturezaNivel10.descricao; } 
      
     se(numeroNaturezaAtual == "" ||descNaturezaAtual == "") { continuar(); }
      
     grupo = [
        entidadeId: entidadeId,
        entidadeNome: entidadeNome,
        numeroNaturezaReceita: numeroNaturezaAtual,
        descNaturezaReceita: descNaturezaAtual,
        nivelNaturezaReceita: i,
        numeroRecurso: bReceitas.recurso.numero,
        descRecurso: bReceitas.recurso.descricao,
        ehDeducao: ehDeducao,
        descDeducao: descDeducao
      ];
      
      se(mapaReceitas[grupo]) {
        mapaReceitas[grupo] = [
          valorPrevisto: mapaReceitas[grupo].valorPrevisto + valorPrevisto,
          valorAlteracao: mapaReceitas[grupo].valorAlteracao + valorAlteracao,
          valorRealizado: mapaReceitas[grupo].valorRealizado + valorRealizado,
          valorInicioPeriodo: mapaReceitas[grupo].valorInicioPeriodo + valorInicioPeriodo,
          valorFimPeriodo: mapaReceitas[grupo].valorFimPeriodo + valorFimPeriodo,
          valorPeriodo: mapaReceitas[grupo].valorPeriodo + valorPeriodo,
          tipoNatureza: "S"
        ];
      } senao {
        mapaReceitas[grupo] = [
          valorPrevisto: valorPrevisto,
          valorAlteracao: valorAlteracao,
          valorRealizado: valorRealizado,
          valorInicioPeriodo: valorInicioPeriodo,
          valorFimPeriodo: valorFimPeriodo,
          valorPeriodo: valorPeriodo,
          tipoNatureza: "S"
        ];    
      } 
    } // Fim PercorrerNivel
  //}  // Fim SeListarNatureza
}

mapaReceitas.each { k, v ->
  
fonte.inserirLinha([
    entidadeId: k.entidadeId,
    entidadeNome: k.entidadeNome,
    numeroNaturezaReceita: k.numeroNaturezaReceita,
    descNaturezaReceita: k.descNaturezaReceita,
  	nivelNaturezaReceita: k.nivelNaturezaReceita,
    numeroRecurso: k.numeroRecurso,
    descRecurso: k.descRecurso,
    ehDeducao: k.ehDeducao,
    descDeducao:  k.descDeducao,
    valorPrevisto: v.valorPrevisto,
    valorAlteracao: v.valorAlteracao,
    valorRealizado: v.valorRealizado,
    valorInicioPeriodo: v.valorInicioPeriodo,
    valorFimPeriodo: v.valorFimPeriodo,
    valorPeriodo: v.valorPeriodo,
    tipoNatureza: v.tipoNatureza,
    mesInicio: "" + mesInicio,
    mesFim: "" + mesFim, 
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
]);
}

retornar fonte;
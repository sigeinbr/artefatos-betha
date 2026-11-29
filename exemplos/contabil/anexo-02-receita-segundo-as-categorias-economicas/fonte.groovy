utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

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
  valorRealizado: Esquema.numero,
  tipoNatureza: Esquema.caracter,
  mesInicio : Esquema.caracter,
  mesFim : Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                    cpf: Esquema.caracter,
                                    funcao: Esquema.caracter,
                                    complemento: Esquema.caracter ]),
  siaficIdentificacao: Esquema.caracter,
  totalizador : Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
p_exercicio =  parametros.p_exercicio.valor;
p_consolidado = parametros.p_consolidado.selecionado?.valor;
p_entidadeId = parametros.p_entidadeId.selecionados?.valor?:nulo;
p_periodo_inicial = parametros.p_periodo_inicial?.valor?:nulo;
p_periodo_final = parametros.p_periodo_final?.valor?:nulo;
p_deducao = parametros.p_deducao.selecionado?.valor?:nulo;
p_assinantes = parametros.p_assinantes?.selecionado?.valor?:nulo;
p_tipoPeriodo = parametros.p_tipoPeriodo?.selecionado?.valor?:nulo;
p_desconsideraIntra = parametros.p_desconsideraIntra?.selecionado?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null; 

// LISTA ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                          				     false, 
       										 ordemAcertividadeAssinatura,
                                             criterioRegex)	

se(p_tipoPeriodo == "A") {
  p_periodo_inicial = 1;
  p_periodo_final = 12;
} senao {
  se(!p_periodo_inicial) { p_periodo_inicial = 1; }
  se(!p_periodo_final) { p_periodo_final = 12; }
}

if(p_periodo_inicial > 12 || p_periodo_final > 12){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' e 'Mês Fim', deve ser compreendido entre 1 e 12!")
}

if(p_periodo_inicial > p_periodo_final){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' não pode ser maior que o argumento 'Mês Fim'!")
}

listarNaturezasSinteticas = "S";

mapaReceitas = [:];
objReceita = [];

criteriosReceitas = "exercicio.ano = $p_exercicio and mes >= $p_periodo_inicial and mes <= $p_periodo_final";

se(p_entidadeId) {
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 
  criteriosReceitas += " and entidade.id in ($p_entidadeId)"; 
}

se(p_desconsideraIntra == "S"){
  criteriosReceitas += " and (receita.natureza.numero like '1%' or receita.natureza.numero like '2%')"
}

camposReceitas = "receita.natureza(numero, descricao, tipo, nivel), valorPrevisto, valorAlteracao, valorRealizado, deducaoExercicio.deducaoReceita.descricao, recurso(numero, descricao), mes, entidade(id, nome), naturezaNivel1(numero, descricao, tipo), naturezaNivel2(numero, descricao, tipo), naturezaNivel3(numero, descricao, tipo), naturezaNivel4(numero, descricao, tipo), naturezaNivel5(numero, descricao, tipo), naturezaNivel6(numero, descricao, tipo), naturezaNivel7(numero, descricao, tipo), naturezaNivel8(numero, descricao, tipo), naturezaNivel9(numero, descricao, tipo), naturezaNivel10(numero, descricao, tipo)";
ordenacaoReceitas = "receita.natureza.numero asc, deducaoExercicio.id desc, recurso.id asc";

bReceitas = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita.busca(criterio: criteriosReceitas,campos: camposReceitas,ordenacao: ordenacaoReceitas);

percorrer(bReceitas) { bReceitas ->
  entidadeId = bReceitas.entidade.id?:"";
  entidadeNome = bReceitas.entidade.nome?:"";
  valorRealizado = bReceitas.valorRealizado?:0.0;
  descDeducao = bReceitas.deducaoExercicio?.deducaoReceita?.descricao?:"nulo";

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
    valorRealizado: mapaReceitas[grupo].valorRealizado + valorRealizado,
    tipoNatureza: "A",
      foiAnaliticaUmDia : "A"
    ];
  } senao {
    mapaReceitas[grupo] = [
      valorRealizado: valorRealizado,
      tipoNatureza: "A",
      foiAnaliticaUmDia : "A"
    ];    
  }

  // FAZ AS VERIFICAÇÕES DE NATUREZAS SINTÉTICAS
  se(listarNaturezasSinteticas == "S") {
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
          valorRealizado: mapaReceitas[grupo].valorRealizado + valorRealizado,
          tipoNatureza: "S"
        ];
      } senao {
        mapaReceitas[grupo] = [
          valorRealizado: valorRealizado,
          tipoNatureza: "S"
        ];    
      } 
    } // Fim PercorrerNivel
  }  // Fim SeListarNatureza
}

listaRelatorio = [];
totalizadorGeral = 0.00;

if(mapaReceitas){
    def key1 = mapaReceitas.entrySet().iterator().next().key.numeroNaturezaReceita;
    def tamanhoMascara = key1.size();
    def listNaturezas = ["1","2","8","7","9"].collect{ it.concat("0".multiply(tamanhoMascara - it.size()))}
    // Soma TODOS os valores (incluindo deduções) das naturezas de nível 1
    // Mesma lógica da variável Categoria do Jasper
    totalizadorGeral = mapaReceitas.findAll{
        it.key.numeroNaturezaReceita in listNaturezas &&
        Integer.parseInt(it.key.nivelNaturezaReceita.toString()) == 1 &&
        it.value.valorRealizado != 0.00
    }.values().valorRealizado.sum() ?: 0.00;
}

mapaReceitas.each { k, v ->
  se(v.valorRealizado != 0){
    listaRelatorio.add([
      entidadeId: k.entidadeId,
      entidadeNome: k.entidadeNome,
      numeroNaturezaReceita: k.numeroNaturezaReceita,
      descNaturezaReceita: k.descNaturezaReceita,
      nivelNaturezaReceita: k.nivelNaturezaReceita,
      numeroRecurso: k.numeroRecurso,
      descRecurso: k.descRecurso,
      ehDeducao: k.ehDeducao,
      descDeducao: k.descDeducao,
      valorRealizado: v.valorRealizado,
      tipoNatureza: v.tipoNatureza,
      mesInicio: "" + p_periodo_inicial,
      mesFim: "" + p_periodo_final,
      siaficIdentificacao: siaficIdentificacao,
      totalizador : totalizadorGeral,
      listaAssinaturas: listaAssinaturas
    ])
  }  
}

for(it in listaRelatorio){
  fonte.inserirLinha(it);
}

retornar fonte;
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

utilitarioCadastral = importar "bth.contabil.utilitarios.auxiliar.cadastral";

esquema = [
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  numeroNaturezaReceita: Esquema.caracter,
  descNaturezaReceita: Esquema.caracter,
  numeroRecurso: Esquema.caracter,
  descRecurso: Esquema.caracter,
  ehDeducao: Esquema.caracter,
  descDeducao: Esquema.caracter,
  tipoRegistro: Esquema.inteiro,
  valorPrevisto: Esquema.numero,
  valorAlteracao: Esquema.numero,
  valorRealizado: Esquema.numero,
  valorInicioPeriodo: Esquema.numero,
  valorFimPeriodo: Esquema.numero,
  valorPeriodo: Esquema.numero,
  valorPrevistoSoma: Esquema.numero,
  valorAlteracaoSoma: Esquema.numero,
  valorRealizadoSoma: Esquema.numero,
  valorInicioPeriodoSoma: Esquema.numero,
  valorFimPeriodoSoma: Esquema.numero,
  valorPeriodoSoma: Esquema.numero,
  tipoNatureza: Esquema.caracter,
  mesInicio : Esquema.caracter,
  mesFim : Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ])
];

fonte = Dados.dinamico.v2.novo(esquema)

p_exercicio =  parametros.p_exercicio.valor;
p_consolidado = parametros.p_consolidado.selecionado.valor;
p_entidadeId = parametros.p_entidadeId.valor?:nulo;
p_tipoPeriodo = parametros.p_tipoPeriodo.selecionado.valor;
p_periodo = parametros.p_periodo.valor?:nulo;
p_periodo_final = parametros.p_periodo_final.valor?:nulo;
p_naturezaReceita = parametros.p_natureza.valor?:nulo;
p_recurso = parametros.p_recurso.valor?:nulo;
p_listarNaturezasSinteticas = parametros.p_listarNaturezasSinteticas.selecionado.valor?:"S";
p_assinantes = parametros.p_assinantes?.valor?:nulo;
p_demonstrarDeducoes = parametros.p_demonstrarDeducoes?.selecionado?.valor?:"N";
p_desconsideraIntra = parametros.p_desconsideraIntra?.selecionado?.valor?:"N";
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null;

p_demonstrarRecursoNivel = parametros?.p_demonstrarRecursoNivel?.valor?:null;
isRecursoByNivel = (p_demonstrarRecursoNivel ? true : false);


// parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

//? @CON-139257: Criada a possibilidade de demonstração do recurso com base no nível
def mapRecursos = utilitarioCadastral.getRecursos(p_exercicio,"numero");
def mapNiveisRecursos = utilitarioCadastral.getRecursosNiveis(p_exercicio);

def maxNivelRecurso = (isRecursoByNivel ? (mapNiveisRecursos.isEmpty() ? 0 : mapNiveisRecursos.keySet().max()) : 0);
def qtdDigitosAteNivel = (isRecursoByNivel ? (mapNiveisRecursos[p_demonstrarRecursoNivel.toInteger()]?.digitosAteNivel ?: 0) : 0);
def totalDigitosMaxNivel = (isRecursoByNivel ? (mapNiveisRecursos[maxNivelRecurso]?.digitosAteNivel ?: 0) : 0);


// LISTA ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [];
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

// Lógica para calcular a vigência do período
se(p_tipoPeriodo == "M") {
  mesInicio = p_periodo;
  mesFim  = p_periodo_final;
  se(!mesInicio) { mesInicio = 1; }
  se(!mesFim) { mesFim = 12; }
} senao {
  mesInicio = 1;
  mesFim = 12;
}

if(mesInicio > 12 || mesFim > 12){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' e 'Mês Fim', deve ser compreendido entre 1 e 12!")
}

if(mesInicio > mesFim){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' não pode ser maior que o argumento 'Mês Fim'!")
}

mapaReceitas = [:];
objReceita = [];

criteriosReceitas = "exercicio.ano = $p_exercicio and mes <= $mesFim";

se(p_entidadeId) {
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("");
  criteriosReceitas += " and entidade.id in ($p_entidadeId)";
}

se(p_naturezaReceita) {
  criteriosReceitas += " and (";
  p_naturezaReceita = Caracteres.dividir(p_naturezaReceita, ~/\,/)

  percorrer(p_naturezaReceita) {
    n = ("" + item).expressao(~/[\.]/).substituirPor("")
    se(indice == 0){
      criteriosReceitas += "receita.natureza.numero like '$n%'";
    } senao {
      criteriosReceitas +=" or receita.natureza.numero like '$n%'";
    }
  }
  criteriosReceitas += ")";
}

se(p_recurso) {
  criteriosReceitas += " and (";
  p_recurso = Caracteres.dividir(p_recurso, ~/\,/)

  percorrer(p_recurso) {
    n = ( "" + item).expressao(~/[\[\]]/).substituirPor("");
    se(indice == 0){
      criteriosReceitas += "recurso.numero like '$n'";
    } senao {
      criteriosReceitas +=" or recurso.numero like '$n'";
    }
  }
  criteriosReceitas += ")";
}


fonteReceitas = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita;
camposReceitas = "receita.numero,receita.natureza(numero, descricao, tipo, nivel, naturezaReceitaPai(numero)), valorPrevisto, valorAlteracao, valorRealizado, deducaoExercicio.deducaoReceita.descricao, recurso(numero, descricao), mes, entidade(id, nome), naturezaNivel1(numero, descricao, tipo), naturezaNivel2(numero, descricao, tipo), naturezaNivel3(numero, descricao, tipo), naturezaNivel4(numero, descricao, tipo), naturezaNivel5(numero, descricao, tipo), naturezaNivel6(numero, descricao, tipo), naturezaNivel7(numero, descricao, tipo), naturezaNivel8(numero, descricao, tipo), naturezaNivel9(numero, descricao, tipo), naturezaNivel10(numero, descricao, tipo)";
ordenacaoReceitas = "receita.natureza.numero asc, deducaoExercicio.id desc, recurso.id asc";

dadosReceitas = fonteReceitas.busca(campos: camposReceitas,
                                    criterio: criteriosReceitas,
                                    ordenacao: ordenacaoReceitas);

percorrer(dadosReceitas) { bReceitas ->

  se(p_desconsideraIntra == "S" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["7","8"]) { continuar(); }

  entidadeId          = bReceitas.entidade.id?:"";
  entidadeNome        = bReceitas.entidade.nome?:"";
  mes                 = bReceitas.mes;
  valorPrevisto       = bReceitas.valorPrevisto?:0.0;
  valorAlteracao      = bReceitas.valorAlteracao?:0.0;
  valorRealizado      = bReceitas.valorRealizado?:0.0;
  valorInicioPeriodo  = 0.0;
  valorFimPeriodo     = 0.0;
  valorPeriodo        = 0.0;
  descDeducao         = bReceitas.deducaoExercicio?.deducaoReceita?.descricao?:"nulo";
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

  //? @CON-139257: Regra para demonstração do recurso com base no nível
  numeroRecurso = bReceitas.recurso.numero;
  descricaoRecurso = bReceitas.recurso.descricao;

  if(isRecursoByNivel) {
    numeroRecurso = numeroRecurso.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
    descricaoRecurso = mapRecursos[numeroRecurso]?.descricao?:"";
  }


  grupo = [
    entidadeId: entidadeId,
    entidadeNome: entidadeNome,
    numeroNaturezaReceita: bReceitas.receita.natureza.numero,
    descNaturezaReceita: bReceitas.receita.natureza.descricao,
    nivelNaturezaReceita: bReceitas.receita.natureza.nivel,
    numeroRecurso: numeroRecurso,
    descRecurso: descricaoRecurso,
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
      valorPrevistoSoma: mapaReceitas[grupo].valorPrevistoSoma + valorPrevisto,
      valorAlteracaoSoma: mapaReceitas[grupo].valorAlteracaoSoma + valorAlteracao,
      valorRealizadoSoma: mapaReceitas[grupo].valorRealizadoSoma + valorRealizado,
      valorInicioPeriodoSoma: mapaReceitas[grupo].valorRealizadoSoma + valorInicioPeriodo,
      valorFimPeriodoSoma: mapaReceitas[grupo].valorFimPeriodoSoma + valorFimPeriodo,
      valorPeriodoSoma: mapaReceitas[grupo].valorPeriodoSoma + valorPeriodo,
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
      valorPrevistoSoma: valorPrevisto,
      valorAlteracaoSoma: valorAlteracao,
      valorRealizadoSoma: valorRealizado,
      valorInicioPeriodoSoma: valorInicioPeriodo,
      valorFimPeriodoSoma: valorFimPeriodo,
      valorPeriodoSoma: valorPeriodo,
      tipoNatureza: "A"
    ];
  }

  numeroNaturezaPai = bReceitas.receita.natureza.naturezaReceitaPai.numero?:"";
  listarSintetica = false;
  nivelMaxNatureza = bReceitas.receita.natureza.nivel;

  se(p_listarNaturezasSinteticas == "S"){listarSintetica = true};

  // FAZ AS VERIFICAÇÕES DE NATUREZAS SINTÉTICAS
  se(listarSintetica){
    percorrer(de: 1, ate: (nivelMaxNatureza - 1)) { i ->
      numeroNaturezaAtual = "";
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
        numeroRecurso: numeroRecurso,
        descRecurso: descricaoRecurso,
        ehDeducao: ehDeducao,
        descDeducao: descDeducao
      ];

      se(mapaReceitas[grupo]) {
        mapaReceitas[grupo] << [
          valorPrevisto: mapaReceitas[grupo].valorPrevisto + valorPrevisto,
          valorAlteracao: mapaReceitas[grupo].valorAlteracao + valorAlteracao,
          valorRealizado: mapaReceitas[grupo].valorRealizado + valorRealizado,
          valorInicioPeriodo: mapaReceitas[grupo].valorInicioPeriodo + valorInicioPeriodo,
          valorFimPeriodo: mapaReceitas[grupo].valorFimPeriodo + valorFimPeriodo,
          valorPeriodo: mapaReceitas[grupo].valorPeriodo + valorPeriodo
        ];
      } senao {
        mapaReceitas[grupo] = [
          valorPrevisto: valorPrevisto,
          valorAlteracao: valorAlteracao,
          valorRealizado: valorRealizado,
          valorInicioPeriodo: valorInicioPeriodo,
          valorFimPeriodo: valorFimPeriodo,
          valorPeriodo: valorPeriodo,
          valorPrevistoSoma: 0.00,
          valorAlteracaoSoma: 0.00,
          valorRealizadoSoma: 0.00,
          valorInicioPeriodoSoma: 0.00,
          valorFimPeriodoSoma: 0.00,
          valorPeriodoSoma: 0.00,
          tipoNatureza: "S"
        ];
      }
    } // Fim PercorrerNivel

    totalPrevisto = 0;
    mapaReceitas.each { k, v ->
      totalPrevisto +=  v.valorPrevisto;
    }
  }

}


mapaReceitas.each { k, v ->
  fonte.inserirLinha([
    entidadeId: k.entidadeId,
    entidadeNome: k.entidadeNome,
    numeroNaturezaReceita: utilitarios.formatarCampo(mascaraNaturezaReceita,k.numeroNaturezaReceita),
    descNaturezaReceita: k.descNaturezaReceita,
    numeroRecurso: utilitarios.formatarCampo(mascaraRecurso,k.numeroRecurso),
    descRecurso: k.descRecurso,
    ehDeducao: k.ehDeducao,
    descDeducao:  k.descDeducao,
    tipoRegistro: ( p_demonstrarDeducoes == "S" ? (k.ehDeducao == "N" ? 1 : 2) : 0 ),
    valorPrevisto: v.valorPrevisto,
    valorAlteracao: v.valorAlteracao,
    valorRealizado: v.valorRealizado,
    valorInicioPeriodo: v.valorInicioPeriodo,
    valorFimPeriodo: v.valorFimPeriodo,
    valorPeriodo: v.valorPeriodo,
    valorPrevistoSoma: v.valorPrevistoSoma,
    valorAlteracaoSoma: v.valorAlteracaoSoma,
    valorRealizadoSoma: v.valorRealizadoSoma,
    valorInicioPeriodoSoma: v.valorInicioPeriodoSoma,
    valorFimPeriodoSoma: v.valorFimPeriodoSoma,
    valorPeriodoSoma: v.valorPeriodoSoma,
    tipoNatureza: v.tipoNatureza,
    mesInicio: "" + mesInicio,
    mesFim: "" + mesFim,
    siaficIdentificacao: siaficIdentificacao,
    listaAssinaturas: listaAssinaturas
  ]);
}

retornar fonte;
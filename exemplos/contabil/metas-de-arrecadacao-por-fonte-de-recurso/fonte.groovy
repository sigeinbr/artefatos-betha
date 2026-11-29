// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// Gera a definição da fonte de dados dinâmica
esquema = [
  entidadeNome: Esquema.caracter,
  numeroRecurso: Esquema.caracter,
  descricaoRecurso: Esquema.caracter,
  mes: Esquema.numero,
  ehUltimoMes: Esquema.caracter,
  visao: Esquema.caracter,
  arrecadado: Esquema.caracter,
  valorProgramado: Esquema.numero,
  valorExecutado: Esquema.numero,
  valorProgramadoAnalitico: Esquema.numero,
  valorExecutadoAnalitico: Esquema.numero,
  listaAssinaturas: Esquema.objeto([ 
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ])
];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
pExercicio   = parametros.pExercicio.valor;
pEntidade  = parametros.pEntidade.valor?:nulo;
pRecurso     = parametros.pRecurso?.selecionados?.valor?:nulo;
pVisao       = parametros.pVisao?.selecionado?.valor?:"MENSAL";
pArrecadado  = parametros.pArrecadado?.selecionado?.valor?:"NAO";
pAssinatura  = parametros.pAssinatura?.valor?:nulo;

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(pExercicio);
idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
idConfiguracaoRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);
mascaraRecurso = utilitarios.formatacaoMascara(idConfiguracaoRecurso);

mapaReceita = [:];

/* PROGRAMACAO FINANCEIRA RECEITA LOA */
camposProgramacaoFinanceira = "receita.id, receita.natureza(id, numero, descricao, nivel), cronogramaMensal(recurso(id, numero, descricao), mes, valorMensal), receita.entidade(id, nome), cronogramaMensal.deducao.id"

criteriosProgramacaoFinanceira = "receita.loa.exercicio.ano = $pExercicio"

if(pEntidade){
  criteriosProgramacaoFinanceira += " and receita.entidade.id in ($pEntidade)"
}

if(pRecurso){
  criteriosProgramacaoFinanceira += " and recurso.numero in ('${pRecurso.join("', '")}')"
}

fonteProgramacaoFinanceira = Dados.contabilidade.v1.programacaoFinanceiraReceitaLoa

dadosProgramacaoFinanceira = fonteProgramacaoFinanceira.busca(criterio: criteriosProgramacaoFinanceira, campos: camposProgramacaoFinanceira, ordenacao: "receita.natureza.numero, cronogramaMensal.mes,cronogramaMensal.id").each{ programacaoFinanceira ->
  
  if(programacaoFinanceira.cronogramaMensal.valorMensal == 0){
    return
  }
  
  valorProgramado = 0.0
  valorExecutado = 0.0
  
  entidadeNome = programacaoFinanceira.receita.entidade.nome
  
  // CORREÇÃO: Usar recurso ao invés de natureza
  descricaoRecurso = programacaoFinanceira.cronogramaMensal.recurso.descricao
  numeroRecurso = programacaoFinanceira.cronogramaMensal.recurso.numero
  
  if(!programacaoFinanceira.cronogramaMensal.deducao.id){
    valorProgramado = programacaoFinanceira.cronogramaMensal.valorMensal
  }else{
    valorProgramado = programacaoFinanceira.cronogramaMensal.valorMensal * -1
  }
  
  mes = programacaoFinanceira.cronogramaMensal.mes
  
  switch (mes){
    case 'JANUARY': mes = 1
    break
    case 'FEBRUARY': mes = 2
    break
    case 'MARCH': mes = 3
    break
    case 'APRIL': mes = 4
    break
    case 'MAY': mes = 5
    break
    case 'JUNE': mes = 6
    break
    case 'JULY': mes = 7
    break
    case 'AUGUST': mes = 8
    break
    case 'SEPTEMBER': mes = 9
    break
    case 'OCTOBER': mes = 10
    break
    case 'NOVEMBER': mes = 11
    break
    default: mes = 12
    break
  }
  
  chaveMapa = [ 
    numeroRecurso: numeroRecurso,
    descricaoRecurso: descricaoRecurso,
    mes: mes 
  ]
  
  if(mapaReceita[chaveMapa]){
    mapaReceita[chaveMapa] = [ 
      entidadeNome: entidadeNome,
      valorProgramado: mapaReceita[chaveMapa].valorProgramado + valorProgramado,
      valorExecutado: mapaReceita[chaveMapa].valorExecutado + valorExecutado,
      valorProgramadoAnalitico: mapaReceita[chaveMapa].valorProgramadoAnalitico + valorProgramado,
      valorExecutadoAnalitico: mapaReceita[chaveMapa].valorExecutadoAnalitico + valorExecutado 
    ]
  }else{
    mapaReceita[chaveMapa] = [ 
      entidadeNome: entidadeNome,
      valorProgramado: valorProgramado,
      valorExecutado: valorExecutado,
      valorProgramadoAnalitico: valorProgramado,
      valorExecutadoAnalitico: valorExecutado 
    ]
  }
}

if(pArrecadado == "SIM"){
  
  camposMovBalReceita = "recurso(id, numero, descricao), receita.id, receita.natureza.numero, receita.natureza.descricao, receita.natureza.nivel, entidade.id, entidade.nome, valorRealizado, mes, "
  camposMovBalReceita += "naturezaNivel1(numero, descricao, tipo), naturezaNivel2(numero, descricao, tipo), naturezaNivel3(numero, descricao, tipo), "
  camposMovBalReceita += " naturezaNivel4(numero, descricao, tipo), naturezaNivel5(numero, descricao, tipo), naturezaNivel6(numero, descricao, tipo), "
  camposMovBalReceita += " naturezaNivel7(numero, descricao, tipo), naturezaNivel8(numero, descricao, tipo), naturezaNivel9(numero, descricao, tipo), "
  camposMovBalReceita += " naturezaNivel10(numero, descricao, tipo) "
  
  criteriosMovBalReceita = "exercicio.ano = $pExercicio"
  
  if(pEntidade){
    criteriosMovBalReceita += " and entidade.id in ($pEntidade)"
  }
  
  if(pRecurso){
    criteriosMovBalReceita += " and recurso.numero in ('${pRecurso.join("', '")}')"
  }
  
  fonteMovBalReceita = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita;

  dadosMovBalReceita = fonteMovBalReceita.busca(criterio: criteriosMovBalReceita, campos: camposMovBalReceita, ordenacao: "receita.natureza.numero, mes").each{ movMovBalReceita ->
    
    if(movMovBalReceita.valorRealizado == 0){
      return
    }
    
    valorProgramado = 0.0
    valorExecutado = 0.0
    
    entidadeNome = movMovBalReceita.entidade.nome
    mes = movMovBalReceita.mes
    
    // CORREÇÃO: Usar recurso ao invés de natureza
    descricaoRecurso = movMovBalReceita.recurso.descricao
    numeroRecurso = movMovBalReceita.recurso.numero
    
    valorExecutado = movMovBalReceita.valorRealizado
    
    chaveMapa = [ 
      numeroRecurso: numeroRecurso,
      descricaoRecurso: descricaoRecurso,
      mes: mes 
    ]
    
    if(mapaReceita[chaveMapa]){
      mapaReceita[chaveMapa] = [ 
        entidadeNome: entidadeNome,
        valorProgramado: mapaReceita[chaveMapa].valorProgramado + valorProgramado,
        valorExecutado: mapaReceita[chaveMapa].valorExecutado + valorExecutado,
        valorProgramadoAnalitico: mapaReceita[chaveMapa].valorProgramadoAnalitico + valorProgramado,
        valorExecutadoAnalitico: mapaReceita[chaveMapa].valorExecutadoAnalitico + valorExecutado
      ]
    }else{
      mapaReceita[chaveMapa] = [ 
        entidadeNome: entidadeNome,
        valorProgramado: valorProgramado,
        valorExecutado: valorExecutado,
        valorProgramadoAnalitico: valorProgramado,
        valorExecutadoAnalitico: valorExecutado
      ]
    }
  }
}

/*ASSINATURAS*/
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(pAssinatura)
/* FIM ASSINATURAS */

def getBimestre(mes){
  switch(mes) {
    case 1..2 : return 1 
    break
    case 3..4 : return 2 
    break
    case 5..6 : return 3 
    break
    case 7..8 : return 4 
    break
    case 9..10 : return 5 
    break
    case 11..12 : return 6 
    break
  }
}

def ultimoMesPorRecurso = [:]
mapaReceita.each{ chave, valor ->
  def numeroRecurso = chave.numeroRecurso
  def mesAtual = chave.mes
  
  if(!ultimoMesPorRecurso[numeroRecurso] || mesAtual > ultimoMesPorRecurso[numeroRecurso]){
    ultimoMesPorRecurso[numeroRecurso] = mesAtual
  }
}

mapaReceita.each{ chave, valor ->
  
  def mesUltimo = ultimoMesPorRecurso[chave.numeroRecurso]
  ehUltimoMes = (chave.mes >= mesUltimo) ? "S" : "N"
  
  mes = chave.mes.intValue()
  
  if (pVisao == "BIMESTRAL"){
    mes = getBimestre(mes)
  }
  
  // CORREÇÃO: APLICAR FORMATAÇÃO PARA O CÓDIGO DE RECURSO
  numeroRecursoFormatado = utilitarios.formatarCampo(mascaraRecurso, chave.numeroRecurso)
  
  fonte.inserirLinha(
    [
      numeroRecurso: numeroRecursoFormatado,
      descricaoRecurso: chave.descricaoRecurso,
      mes: mes,
      ehUltimoMes: ehUltimoMes,
      entidadeNome: valor.entidadeNome,
      visao: pVisao,
      arrecadado: pArrecadado,
      valorProgramado: Numeros.arredonda(valor.valorProgramado,2),
      valorExecutado: Numeros.arredonda(valor.valorExecutado,2),
      valorProgramadoAnalitico: Numeros.arredonda(valor.valorProgramadoAnalitico,2),
      valorExecutadoAnalitico: Numeros.arredonda(valor.valorExecutadoAnalitico,2),
      listaAssinaturas: listaAssinaturas
    ]
  ); 
}

retornar fonte;
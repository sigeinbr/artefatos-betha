/*MELHORIAS CONFORME CI-64840 - 28/05/2019 - NEEMIAS*/
/*IMPORTAR COMPONENTE DE FORMATACAO*/
componente_formatacoes = importar("custom_utilitarios_formatacoes_contabil");

esquema = [
  mod_12 : Esquema.numero,
  mod_10 : Esquema.numero,
  mat_consumido_entidade : Esquema.numero,
  exercicio : Esquema.numero,
  entidadeId : Esquema.caracter,
  entidadeNome : Esquema.caracter,
  entidadeCNPJ : Esquema.caracter,
  mesInicial : Esquema.numero,
  mesFinal : Esquema.numero,
  
  despesaId : Esquema.numero,
  despesaNumero : Esquema.numero,
  programaNumero : Esquema.numero,
  programaDescricao : Esquema.caracter,
  acaoNumero : Esquema.caracter,
  acaoDescricao : Esquema.caracter,
  organogramaNumero : Esquema.caracter,
  organogramaDescricao : Esquema.caracter,
  funcaoNumero : Esquema.caracter,
  funcaoDescricao : Esquema.caracter,
  subfuncaoNumero : Esquema.caracter,
  subfuncaoDescricao : Esquema.caracter,
  naturezaNumero : Esquema.caracter,
  naturezaDescricao : Esquema.caracter,
  recursoNumero : Esquema.caracter,
  recursoDescricao : Esquema.caracter,
    
  valorPrevisto : Esquema.numero,
  valorAlteracao : Esquema.numero,
  valorAtualizado : Esquema.numero, /*novo*/
  
  valorEmpenhadoPeriodo: Esquema.numero,
  valorEmpenhadoAtePeriodo: Esquema.numero,
  saldoDotacao: Esquema.numero,
  
  valorLiquidadoPeriodo: Esquema.numero,
  valorLiquidadoAtePeriodo: Esquema.numero,
  
  empenhadoALiquidar: Esquema.numero,
  valorPagoPeriodo: Esquema.numero,
  valorPagoAtePeriodo: Esquema.numero,
  
  liquidadoAPagar: Esquema.numero,
  empenhadoAPagar: Esquema.numero,
  
  valorBloqueado : Esquema.numero,
  
  /*agrupadores*/
  agrupador0 : Esquema.caracter,
  agrupador1 : Esquema.caracter,
  agrupador2 : Esquema.caracter,
  agrupador3 : Esquema.caracter,
  agrupador4 : Esquema.caracter,
  agrupador5 : Esquema.caracter,
  agrupador6 : Esquema.caracter,
  
  descAgrupador0 : Esquema.caracter,
  descAgrupador1 : Esquema.caracter,
  descAgrupador2 : Esquema.caracter,
  descAgrupador3 : Esquema.caracter,
  descAgrupador4 : Esquema.caracter,
  descAgrupador5 : Esquema.caracter,
  descAgrupador6 : Esquema.caracter,
  
  descCampoDinamico: Esquema.caracter,
  valorCampoDinamico : Esquema.caracter,
  
  quadroResumo : Esquema.lista(Esquema.objeto([
    numeroRecurso : Esquema.caracter,
    descricaoRecurso : Esquema.caracter,
    valorRecurso : Esquema.numero
  ])), /*novo*/
  somaRecurso : Esquema.numero,
  assinantesRelatorio : Esquema.lista(Esquema.objeto([
    ordem : Esquema.caracter,
    nome : Esquema.caracter,
    funcao : Esquema.caracter,
    complemento : Esquema.caracter
  ]))
]
/*PARAMETROS*/
fonte = Dados.dinamico.v2.novo(esquema);
exercicio = parametros.exercicio.valor;

/*idLoa = parametros.exercicio.selecionado.valor
exercicio = Dados.contabilidade.v1.loa.busca(criterio: "id = $idLoa", campos: "exercicio.ano", primeiro:true).exercicio?.ano?:0;*/
organogramas = parametros.organogramas?.selecionados?.valor?:0
recursos = parametros.recursos?.selecionados?.valor?:0
consolidado = parametros.consolidado?.selecionado?.valor
entidades = parametros.entidades.selecionados?.valor?:0
p_assinantes = parametros.assinantes.selecionado?.valor?:0
mes_ini = parametros.mes_ini.valor
mes_fim = parametros.mes_fim.valor

agrupador = (""+parametros.agrupador.valor).dividir(~/\,/)
campo_dinamico = (""+parametros.campo_dinamico.valor).dividir(~/\,/)
imprimir "agrupador: $agrupador; campo: $campo_dinamico"



/*ASSINATURAS*/
assinaturas = Dados.contabilidade.v1.assinatura.busca(campos: "assinante(nome,funcao, complemento),ordem",criterio:"grupoConfiguracaoAssinatura.id = $p_assinantes",ordenacao:"assinante.ordem asc");

assinantesRelatorio = [];
assinantes = [:];
percorrer(assinaturas) { a ->
  assinantes[[ordem:a.ordem]] = [
    nome   : a.assinante.nome, 
    funcao : a.assinante.funcao,
    ordem  : a.ordem,
    complemento : a.assinante.complemento
  ]
}
assinantes.each { k, v ->
  assinantesRelatorio << [
    nome   : v.nome, 
    funcao : v.funcao,
    ordem  : v.ordem,
    complemento : v.complemento
  ]
}
/*DADOS DAS DESPESAS MENSAL*/
cCriterio = "exercicio.ano = $exercicio and mes <= $mes_fim ";
se(organogramas != 0){
  organogramas = ("" + organogramas).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and despesa.organograma.id in ($organogramas) "
}
imprimir "Recursos 1 : $recursos"
se(recursos != 0){
  recursos = ("" + recursos).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and recurso.id in ($recursos) "
  imprimir "Recursos 2 : $recursos"
}
se(consolidado == 'N' && entidades != 0){
  entidades = ("" + entidades).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and entidade.id in ($entidades) "
}
imprimir cCriterio;
cCampos  = "exercicio.ano, entidade(id,nome,cnpj), recurso(numero,descricao),";
cCampos += "despesa(id,numero, programa(numero,descricao), acao(numero,descricao), organograma(numero,descricao)),";
cCampos += "despesa(funcao(numero, descricao), subfuncao(numero,descricao), natureza(numero,descricao)),";
cCampos += "mes, valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago, valorBloqueado";

oOrdenacao = "";
se(consolidado == 'N'){
  oOrdenacao = "entidade.id, ";
} 
oOrdenacao += "despesa.organograma.numero, despesa.programa.numero, despesa.acao.numero, despesa.natureza.numero, recurso.numero";


balDespesa = Dados.
  contabilidade.
  v1.
  movimentacaoBalanceteMensalDespesa.
  busca(criterio: cCriterio, campos: cCampos, ordenacao: oOrdenacao);

//para formatar cnpj
configuracoesCloud = componente_formatacoes.configuracoesCloud(exercicio);
formatacaoRecurso = componente_formatacoes.formatacaoMascara(configuracoesCloud[[configuracao: "RECURSO"]]);
formatacaoOrganograma = componente_formatacoes.formatacaoMascara(configuracoesCloud[[configuracao: "ORGANOGRAMA"]]);
formatacaoNatureza = componente_formatacoes.formatacaoMascara(configuracoesCloud[[configuracao: "NATUREZA_DESPESA"]]);
formatacaoFuncional = componente_formatacoes.formatacaoMascara(configuracoesCloud[[configuracao: "FUNCIONAL"]]);

mapaBalDespesa = [:];
mapaQuadroResumo = [:];
quadroResumo = [];
somaRecurso = 0;
percorrer(balDespesa){ d ->
  /*desc agrupadores*/
  valores = [0,1,2,3,4,5,6]
  
  totalCampo = 0
  percorrer(campo_dinamico){ totalCampo++ }
  
  valorCampoDinamico = "";
  descCampoDinamico = "";
  descAgrupador = "";
  valorAgrupador = "";
  
  percorrer(valores){
    se(agrupador[item] == "E") { descAgrupador =  "Entidade"; valorAgrupador = d.entidade.nome; }
    se(agrupador[item] == "O") { descAgrupador =  "Organograma"; valorAgrupador = d.despesa.organograma.numero + "-" + d.despesa.organograma.descricao; }
    se(agrupador[item] == "P") { descAgrupador =  "Programa" ; valorAgrupador = d.despesa.programa.numero + "-" + d.despesa.programa.descricao;}
    se(agrupador[item] == "A") { descAgrupador =  "Ação"; valorAgrupador = d.despesa.acao.numero + "-" + d.despesa.acao.descricao }
    se(agrupador[item] == "F") { descAgrupador =  "Função"; valorAgrupador = d.despesa.funcao.numero + "-" + d.despesa.funcao.descricao }
    se(agrupador[item] == "SF") { descAgrupador =  "Subfunção"; valorAgrupador = d.despesa.subfuncao.numero + "-" + d.despesa.subfuncao.descricao}
    se(agrupador[item] == "R") { descAgrupador =  "Recurso"; valorAgrupador = d.recurso.numero + "-" + d.recurso.descricao }
    
    
    
    se(campo_dinamico[item] == "N"){ descCampoDinamico += "Natureza"; valorCampoDinamico += "$d.despesa.natureza.numero" }
    se(campo_dinamico[item] == "R"){ descCampoDinamico += "Recurso "; valorCampoDinamico += "$d.recurso.numero" }
    se(campo_dinamico[item] == "O"){ descCampoDinamico += "Organograma"; valorCampoDinamico += "$d.despesa.organograma.numero" }
    se(campo_dinamico[item] == "F"){ descCampoDinamico += "Funcional"; valorCampoDinamico += "$d.despesa.funcao.numero.$d.despesa.subfuncao.numero" }
    se(campo_dinamico[item] == "P"){ descCampoDinamico += "Programa"; valorCampoDinamico += "$d.despesa.programa.numero" }
    se(campo_dinamico[item] == "A"){ descCampoDinamico += "Ação"; valorCampoDinamico += "$d.despesa.acao.numero" }
    
    se(totalCampo > (indice+1)) { descCampoDinamico += "/ "; valorCampoDinamico += "."; }
    
    se(item == 0){ descAgrupador0 = descAgrupador; agrupador0 = valorAgrupador; valorAgrupador = ""; descAgrupador = "";}
    se(item == 1){ descAgrupador1 = descAgrupador; agrupador1 = valorAgrupador; valorAgrupador = ""; descAgrupador = "";}
    se(item == 2){ descAgrupador2 = descAgrupador; agrupador2 = valorAgrupador; valorAgrupador = ""; descAgrupador = "";}
    se(item == 3){ descAgrupador3 = descAgrupador; agrupador3 = valorAgrupador; valorAgrupador = ""; descAgrupador = "";}
    se(item == 4){ descAgrupador4 = descAgrupador; agrupador4 = valorAgrupador; valorAgrupador = ""; descAgrupador = "";}
    se(item == 5){ descAgrupador5 = descAgrupador; agrupador5 = valorAgrupador; valorAgrupador = ""; descAgrupador = "";}
    se(item == 6){ descAgrupador6 = descAgrupador; agrupador6 = valorAgrupador; valorAgrupador = ""; descAgrupador = "";}
  }
  imprimir "agrupador0: $agrupador0; agrupador1: $agrupador1; agrupador2: $agrupador2; agrupador3: $agrupador3; agrupador4: $agrupador4; agrupador5: $agrupador5;"
  imprimir "DescCampoDinamico:$descCampoDinamico; ValorCampo Dinamico: $valorCampoDinamico"
  
  /*fim agrupadores*/
  
  se(consolidado == 'S'){
    idEntidade = 0
    nomeEntidade = ""
  } senao {
    idEntidade = d.entidade.id
    nomeEntidade = d.entidade.nome
  }
  chaveBalancete = [
    entidade: idEntidade, 
    organograma :d.despesa.organograma.numero, 
    natureza: d.despesa.natureza.numero,
    programa : d.despesa.programa.numero,
    acao : d.despesa.acao.numero,
    recurso : d.recurso.numero,
    funcao : d.despesa.funcao.numero,
    subfuncao : d.despesa.subfuncao.numero
  ]
  
  ano = d.exercicio.ano;
  
  previsto = d.valorPrevisto?:0.0;
  alterado = d.valorAlteracao?:0.0;
  empenhado = d.valorEmpenhado?:0.0;
  liquidado = d.valorLiquidado?:0.0;
  pago = d.valorPago?:0.0;
  // Custos
  
  executado_12 = d.despesa.funcao.numero=='12'?:0.0;
  executado_10 = d.despesa.funcao.numero=='10'?:0.0;
  desp_mat_consumido_entidade = d.despesa.natureza=='33903900000000'?:0.00;
  
  atualizado = previsto + alterado;
  bloqueado = d.valorBloqueado?:0.0;
  
  somaRecurso += previsto + alterado - empenhado -bloqueado;
  chaveRecurso = [
    id : d.recurso.numero
  ]
  
  se(mapaQuadroResumo[chaveRecurso]){
    mapaQuadroResumo[chaveRecurso].valorRecurso += previsto + alterado - empenhado - bloqueado
  }senao{
    mapaQuadroResumo[chaveRecurso] = [
      numeroRecurso : componente_formatacoes.formatarCampo( formatacaoRecurso, d.recurso.numero),
      descricaoRecurso : d.recurso.descricao,
      valorRecurso : previsto + alterado - empenhado - bloqueado
    ]
  }
  
  se(mapaBalDespesa[chaveBalancete]){
    mapaBalDespesa[chaveBalancete].valorPrevisto += previsto
    mapaBalDespesa[chaveBalancete].valorAlteracao += previsto + alterado
    
    mapaBalDespesa[chaveBalancete].valorEmpenhadoPeriodo += d.mes >= mes_ini ? empenhado : 0.0
    mapaBalDespesa[chaveBalancete].valorEmpenhadoAtePeriodo += empenhado
    mapaBalDespesa[chaveBalancete].saldoDotacao += previsto + alterado - empenhado
    
    mapaBalDespesa[chaveBalancete].valorLiquidadoPeriodo +=  d.mes >= mes_ini? liquidado : 0.0
    mapaBalDespesa[chaveBalancete].valorLiquidadoAtePeriodo += liquidado
    
    mapaBalDespesa[chaveBalancete].empenhadoALiquidar += empenhado - liquidado
    mapaBalDespesa[chaveBalancete].valorPagoPeriodo += d.mes >= mes_ini ? pago : 0.0
    mapaBalDespesa[chaveBalancete].valorPagoAtePeriodo += pago
    
    mapaBalDespesa[chaveBalancete].liquidadoAPagar += liquidado - pago
    mapaBalDespesa[chaveBalancete].empenhadoAPagar += empenhado - pago
    mapaBalDespesa[chaveBalancete].valorAtualizado += atualizado
    mapaBalDespesa[chaveBalancete].valorBloqueado += bloqueado
    
     mapaBalDespesa[chaveBalancete].executado_12 += executado_12
  mapaBalDespesa[chaveBalancete].executado_10 += executado_10
  mapaBalDespesa[chaveBalancete].desp_mat_consumido_entidade += desp_mat_consumido_entidade
     
  } senao{
    mapaBalDespesa[chaveBalancete] = [
      exercicio : ano,
      entidadeId : idEntidade,
      entidadeNome : nomeEntidade,
      entidadeCNPJ : componente_formatacoes.formatarCampoPadrao("CNPJ",d.despesa.entidade.cnpj),
      mesInicial : mes_ini,
      mesFinal : mes_fim,
      
      despesaId : d.despesa.id,
      despesaNumero : d.despesa.numero,
      programaNumero : d.despesa.programa.numero,
      programaDescricao : d.despesa.programa.descricao,
      acaoNumero : d.despesa.acao.numero,
      acaoDescricao : d.despesa.acao.descricao,
      organogramaNumero : componente_formatacoes.formatarCampo( formatacaoOrganograma, d.despesa.organograma.numero),
      organogramaDescricao : d.despesa.organograma.descricao,
      funcaoNumero : d.despesa.funcao.numero,
      funcaoDescricao : d.despesa.funcao.descricao,
      subfuncaoNumero : d.despesa.subfuncao.numero,
      subfuncaoDescricao : d.despesa.subfuncao.descricao,
      naturezaNumero : componente_formatacoes.formatarCampo( formatacaoNatureza, d.despesa.natureza.numero),
      naturezaDescricao : d.despesa.natureza.descricao,
      recursoNumero : componente_formatacoes.formatarCampo( formatacaoRecurso, d.recurso.numero),
      recursoDescricao : d.recurso.descricao,
      
      valorPrevisto : previsto,
      valorAlteracao : previsto + alterado,
      
      valorEmpenhadoPeriodo : d.mes >= mes_ini ? empenhado : 0.0,
      valorEmpenhadoAtePeriodo : empenhado,
      saldoDotacao : previsto + alterado - empenhado,
      
      valorLiquidadoPeriodo : d.mes >= mes_ini? liquidado : 0.0,
      valorLiquidadoAtePeriodo : liquidado,
      
      empenhadoALiquidar : empenhado - liquidado,
      valorPagoPeriodo : d.mes >= mes_ini ? pago : 0.0,
      valorPagoAtePeriodo : pago,
      
      liquidadoAPagar : liquidado - pago,
      empenhadoAPagar : empenhado - pago,
      
      valorAtualizado : atualizado,
      valorBloqueado : bloqueado,
      
// Custos
  executado_12 : d.despesa.funcao.numero=='12'?:0.0,
  executado_10 : d.despesa.funcao.numero=='10'?:0.0,
  desp_mat_consumido_entidade : d.despesa.natureza=='33903900000000'?:0.00,  
      
      agrupador0: agrupador0,
      agrupador1: agrupador1,
      agrupador2: agrupador2,
      agrupador3: agrupador3,
      agrupador4: agrupador4,
      agrupador5: agrupador5,
      agrupador6: agrupador6,
      
      descAgrupador0 : descAgrupador0,
      descAgrupador1 : descAgrupador1,
      descAgrupador2 : descAgrupador2,
      descAgrupador3 : descAgrupador3,
      descAgrupador4 : descAgrupador4,
      descAgrupador5 : descAgrupador5,
      descAgrupador6 : descAgrupador6,
      
      descCampoDinamico: descCampoDinamico,
      valorCampoDinamico: valorCampoDinamico
    ]
  }
}

mapaQuadroResumo.each{ k, v -> 
  quadroResumo << [
    numeroRecurso : v.numeroRecurso,
    descricaoRecurso : v.descricaoRecurso,
    valorRecurso : v.valorRecurso
  ]
}

mapaBalDespesa.each{ k, v ->
  fonte.inserirLinha(
    exercicio : v.exercicio,
    entidadeId : v.entidadeId,
    entidadeNome : v.entidadeNome,
    entidadeCNPJ : v.entidadeCNPJ,
    mesInicial : v.mesInicial,
    mesFinal : v.mesFinal,
    
    despesaId : v.despesaId,
    despesaNumero : v.despesaNumero,
    programaNumero : v.programaNumero,
    programaDescricao : v.programaDescricao,
    acaoNumero : v.acaoNumero,
    acaoDescricao : v.acaoDescricao,
    organogramaNumero : v.organogramaNumero,
    organogramaDescricao : v.organogramaDescricao,
    funcaoNumero : v.funcaoNumero,
    funcaoDescricao : v.funcaoDescricao,
    subfuncaoNumero : v.subfuncaoNumero,
    subfuncaoDescricao : v.subfuncaoDescricao,
    naturezaNumero : v.naturezaNumero,
    naturezaDescricao : v.naturezaDescricao,
    recursoNumero : v.recursoNumero,
    recursoDescricao : v.recursoDescricao,
    
    valorPrevisto : v.valorPrevisto,
    valorAlteracao : v.valorAlteracao,
    
    valorEmpenhadoPeriodo: v.valorEmpenhadoPeriodo,
    valorEmpenhadoAtePeriodo: v.valorEmpenhadoAtePeriodo,
    saldoDotacao: v.saldoDotacao,
    
    valorLiquidadoPeriodo: v.valorLiquidadoPeriodo,
    valorLiquidadoAtePeriodo: v.valorLiquidadoAtePeriodo,
    
    empenhadoALiquidar: v.empenhadoALiquidar,
    valorPagoPeriodo: v.valorPagoPeriodo,
    valorPagoAtePeriodo: v.valorPagoAtePeriodo,
    
    liquidadoAPagar: v.liquidadoAPagar,
    empenhadoAPagar: v.empenhadoAPagar,
    
    valorBloqueado : v.valorBloqueado,
    quadroResumo : quadroResumo,
    somaRecurso : somaRecurso,
    valorAtualizado : v.valorAtualizado,
    
      mod_12 : executado_12 ,
      mod_10 : executado_10 ,
      mat_consumido_entidade : desp_mat_consumido_entidade,
    
    assinantesRelatorio : assinantesRelatorio,
    
    agrupador0: v.agrupador0,
    agrupador1: v.agrupador1,
    agrupador2: v.agrupador2,
    agrupador3: v.agrupador3,
    agrupador4: v.agrupador4,
    agrupador5: v.agrupador5,
    agrupador6: v.agrupador6,
    
    descAgrupador0 : v.descAgrupador0,
    descAgrupador1 : v.descAgrupador1,
    descAgrupador2 : v.descAgrupador2,
    descAgrupador3 : v.descAgrupador3,
    descAgrupador4 : v.descAgrupador4,
    descAgrupador5 : v.descAgrupador5,
    descAgrupador6 : v.descAgrupador6,
    
    descCampoDinamico: v.descCampoDinamico,
    valorCampoDinamico: v.valorCampoDinamico
  );
}
retornar fonte;
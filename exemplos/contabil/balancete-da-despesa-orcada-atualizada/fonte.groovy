/* CI-70211 - Inserção de novos parâmetros - Gabriel José - 09/10/19 */
/*IMPORTAR COMPONENTE DE FORMATACAO*/
componente_formatacoes = importar("custom_utilitarios_formatacoes_contabil");

esquema = [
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
  
  valorBloqueado : Esquema.numero, /*novo*/
  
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
consolidado = parametros.consolidado.selecionado.valor
entidades = parametros.entidades.selecionados?.valor?:0
p_assinantes = parametros.assinantes.selecionado?.valor?:0

p_funcao = parametros.funcao.selecionados?.valor?:0
p_subfuncao = parametros.subfuncao.selecionados?.valor?:0
p_despesas = parametros.despesas.selecionados?.valor?:0
p_programa = parametros.programa.selecionados?.valor?:0
p_natureza = parametros.natureza.valor?:0
p_acao = parametros.acao.selecionados?.valor?:0

mes_ini = parametros.mes_ini.valor
mes_fim = parametros.mes_fim.valor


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
imprimir "ASSINATURAS >> $assinantes";
/*DADOS DAS DESPESAS MENSAL*/
cCriterio = "exercicio.ano = $exercicio and mes <= $mes_fim ";
se(consolidado == 'N' && entidades != 0){
  entidades = ("" + entidades).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and entidade.id in ($entidades) "
}
se(organogramas != 0){
  organogramas = ("" + organogramas).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and despesa.organograma.id in ($organogramas) "
}
se(recursos != 0){
  recursos = ("" + recursos).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and recurso.id in ($recursos) "
}
se(p_funcao != 0){
  p_funcao = ("" + p_funcao).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and despesa.funcao.id in ($p_funcao) "
}
se(p_subfuncao != 0){
  p_subfuncao = ("" + p_subfuncao).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and despesa.subfuncao.id in ($p_subfuncao) "
}
se(p_natureza != 0) {
    nat = p_natureza.dividir(~/,/);
    cCriterio += "and (";
    index = 0
    percorrer(nat) { item ->
        se(index == 0){
            cCriterio += "despesa.natureza.numero like '$item%' or empenho.natureza.numero like '$item%'";
        } senao {
            cCriterio +=" or despesa.natureza.numero like '$item%' or empenho.natureza.numero like '$item%'";
        }
        index++
    }
    cCriterio += ") ";
}
se(p_despesas != 0){
  p_despesas = ("" + p_despesas).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and despesa.numero in ($p_despesas) "
}
se(p_programa != 0){
  p_programa = ("" + p_programa).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and despesa.programa.id in ($p_programa) "
}
se(p_acao != 0){
  p_acao = ("" + p_acao).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and despesa.acao.id in ($p_acao) "
}

imprimir "CRITERIOS >> " + cCriterio;
cCampos  = "exercicio.ano, entidade(id,nome,cnpj), recurso(numero,descricao),";
cCampos += "despesa(id,numero, programa(numero,descricao), acao(numero,descricao), organograma(numero,descricao)),";
cCampos += "despesa(funcao(numero, descricao), subfuncao(numero,descricao), natureza(numero,descricao)),";
cCampos += "mes, valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago, valorBloqueado, empenho.natureza.numero";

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
      valorBloqueado : bloqueado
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
    
    assinantesRelatorio : assinantesRelatorio
  );
}
retornar fonte;
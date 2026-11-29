// Modificado por Pedro Correa - SIGEIN - DEV-420 - 08/08/2022
// Modificado por Pedro Correa - SIGEIN - DEV-420 - 02/09/2022
// Modificado por Pedro Correa - SIGEIN - DEV-505 - 12/09/2022
// Modificado por Pedro Correa - SIGEIN - Ticket 61601 - 21/01/2026 - ajustar formatação da ação

/*IMPORTAR COMPONENTE DE FORMATACAO*/
componente_formatacoes = importar("custom_utilitarios_formatacoes_contabil");
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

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
organogramas = parametros.organogramas?.selecionados?.valor?:nulo
acoes = parametros.p_acao?.selecionados?.valor?:nulo
programas = parametros.p_programa?.selecionados?.valor?:nulo
recursos = parametros.recursos?.selecionados?.valor?:nulo
consolidado = parametros.consolidado.selecionado.valor
entidades = parametros.entidades.selecionados?.valor?:0
p_assinantes = parametros.assinantes.selecionado?.valor?:0
mes_ini = parametros.mes_ini.valor
mes_fim = parametros.mes_fim.valor
naturezasDespesa = parametros.naturezasDespesa?.selecionados?.valor?:nulo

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
cCriterio = Criterio.onde("exercicio.ano").igual(exercicio)
.e("mes").menorOuIgualQue(mes_fim)
.e("despesa.acao.id").contidoEm(acoes, [delimitador:""])
.e("despesa.programa.id").contidoEm(programas, [delimitador:""])
.e("despesa.organograma.id").contidoEm(organogramas, [delimitador:""])
.e("recurso.id").contidoEm(recursos, [delimitador:""])

se(consolidado == 'N' && entidades != 0){
  entidades = ("" + entidades).expressao(~/[\[\]]/).substituirPor("")
  cCriterio = "$cCriterio and entidade.id in ($entidades) "
}
imprimir cCriterio
cCampos  = "exercicio.ano, entidade(id,nome,cnpj), recurso(numero,descricao),";
cCampos += "despesa(id,numero, programa(numero,descricao), acao(numero,descricao), organograma(numero,descricao)),";
cCampos += "despesa(funcao(numero, descricao), subfuncao(numero,descricao), natureza(numero,descricao), programa(id,numero,descricao),acao(id,numero,descricao)),";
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

// TRAZENDO TODOS OS QUE COMEÇAREM PELAS NATUREZAS DE DESPESAS ESCOLHIDAS, EXEMPLO: nd=31 => 31000 31001 31002
imprimir "aqui1"
  
balDespesaNatureza = []

// VERIFICANDO SE O naturezasDespesa FOI PREENCHIDO, CASO NÃO TIVER SIDO PREENCHIDO, NÃO SERÁ APLICADO NENHUM FILTRO
if(naturezasDespesa){
  percorrer(naturezasDespesa){ nd ->
    imprimir "aqui2"
    ndFormatado = nd.substituir('.','')
    
    balDespesaFiltrado = balDespesa.findAll{it.despesa.natureza.numero.toString().esquerda(ndFormatado.tamanho()) == ndFormatado }
    
    percorrer(balDespesaFiltrado){baldf ->
      imprimir "aqui3"
      balDespesaNatureza << baldf
    }
  }
  
  balDespesaNatureza = balDespesaNatureza.unique() //AGRUPANDO ITENS REPETIDOS
}else{
  balDespesaNatureza = balDespesa
}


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
percorrer(balDespesaNatureza){ d ->
  imprimir "aqui4"
  imprimir "acao.id"+d.despesa.acao.id
  imprimir "programa.id"+d.despesa.programa.id
  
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
  imprimir d
}

mapaQuadroResumo.each{ k, v -> 
  quadroResumo << [
    numeroRecurso : v.numeroRecurso,
    descricaoRecurso : v.descricaoRecurso,
    valorRecurso : v.valorRecurso
  ]
}

//buscando configuração da ação para formatar
fonteNCA = Dados.contabilidade.v1.niveisConfiguracoesAcoes;
criterioNCA = "configuracao.ppa.quadrienio.inicio <= $exercicio and configuracao.ppa.quadrienio.fim >= $exercicio"
dadosNCA = fonteNCA.busca(campos: "separador, digitos, nivel", criterio:criterioNCA).collect{it}.sort{it.nivel}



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
    acaoNumero : utilitarios.formatarCampo(dadosNCA, v.acaoNumero),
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
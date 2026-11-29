/* CI-70211 - Inserção de novos parâmetros - Gabriel José - 09/10/19 */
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
consolidado = parametros.consolidado.selecionado.valor
entidades = parametros.entidades.selecionados?.valor?:[]
mes_ini = parametros.mes_ini.valor
mes_fim = parametros.mes_fim.valor

/*idLoa = parametros.exercicio.selecionado.valor
exercicio = Dados.contabilidade.v1.loa.busca(criterio: "id = $idLoa", campos: "exercicio.ano", primeiro:true).exercicio?.ano?:0;*/
p_tipoRecurso = parametros.p_tipoRecurso.selecionado.valor//
p_categoriaRecurso = parametros.p_categoriaRecurso.selecionado.valor//
recursos = parametros.recursos?.selecionados?.valor?:[]
p_nivelRecurso = (parametros.p_nivelRecurso?.valor?:'').toString().tokenize(', ;[]"').collect{ Numeros.numero(it) }.unique().sort() // aceita '1,2' vindo do relatorio (ticket 69855)
p_conteudo_recurso = parametros?.p_conteudoRecurso?.selecionados?.valor?:[]
p_recursoTCE = parametros.p_recursoTCE.selecionados?.valor?:[]

p_funcao = parametros.funcao.selecionados?.valor?:[]
p_subfuncao = parametros.subfuncao.selecionados?.valor?:[]
p_despesas = parametros.despesas.selecionados?.valor?:[]
p_programa = parametros.programa.selecionados?.valor?:[]
p_natureza = parametros.natureza.selecionados?.valor?:[]

p_acao = parametros.acao.selecionados?.valor?:[]
p_nivelAcao = Numeros.numero(parametros.p_nivelAcao?.selecionado?.valor?:"0")//
p_conteudo_acao = parametros.p_conteudo_acao?.selecionados?.valor?:[]//

organogramas = parametros.organogramas?.selecionados?.valor?:[]
p_nivelOrganograma = Numeros.numero(parametros.p_nivelOrganograma?.selecionado?.valor?:"0")//
p_conteudo_organograma = parametros.p_conteudo_organograma?.selecionados?.valor?:[]//

p_assinantes = parametros.assinantes.selecionado?.valor?:0

/* VALIDAÇÕES */
if(p_conteudo_recurso.size() > 0 && p_nivelRecurso.size() == 0){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, é necessário selecionar um nível!")
}
if(recursos.size() > 0 && p_conteudo_recurso.size() > 0){
  suspender("\n[ERRO] - Não podemos aplicar o filtro por recurso e por conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_conteudo_organograma.size() > 0 && p_nivelOrganograma == 0){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(organogramas.size() > 0 && p_conteudo_organograma.size() > 0){
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_conteudo_acao.size() > 0 && p_nivelAcao == 0){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do ação, é necessário selecionar um nível!")
}
if(p_acao.size() > 0 && p_conteudo_acao.size() > 0){
  suspender("\n[ERRO] - Não podemos aplicar o filtro por ação e por conteúdo do nível de uma ação ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}

// FILTRO DINÂMICO POR RECURSO => preparando filtro dinâmico por parte do número do recurso
filtroRecurso = [];
idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos: "configRecurso(id)", criterio: "exercicio.ano = $exercicio", primeiro: true)?.configRecurso?.id?:null
niveisRecurso = []
if(p_conteudo_recurso.size() > 0){
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso valida!")
  }
  niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(campos: "nivel, descricao, digitos", criterio: "configuracao.id = $idConfigRecurso").collect{it}.sort{it.nivel}
  for(it in p_conteudo_recurso){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  // Nível do recurso aceita mais de um nível: o conteúdo informado é a junção dos dígitos dos níveis selecionados (ex.: níveis 1+2 e conteúdo 1500)
  nvSelecionados = niveisRecurso.findAll{ nv -> p_nivelRecurso.any{ sel -> sel == nv.nivel } }
  if(nvSelecionados.size() != p_nivelRecurso.size()){
    suspender("\n[ERRO] - Nível do recurso selecionado não existe na configuração de recurso do exercício!")
  }
  qtdSel = nvSelecionados.digitos.sum()
  nivelMax = p_nivelRecurso.max()
  descSel = nvSelecionados.collect{ nv -> "${nv.nivel}-${nv.descricao}" }.join(" + ")
  for(conteudo in p_conteudo_recurso){
    txtConteudo = "${conteudo}".substituir(".","")
    aux = qtdSel - txtConteudo.tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade dos níveis selecionados. \nNível(is) : '${descSel}' aceita(m) no máximo ${qtdSel} caracteres, \nconteúdo informado: ${conteudo}!")
    }
    preenchido = "${"_".multiply(aux)}${txtConteudo}".toString()
    pos = 0
    padrao = ""
    for(nv in niveisRecurso.findAll{ n -> n.nivel <= nivelMax }){
      if(p_nivelRecurso.any{ sel -> sel == nv.nivel }){
        padrao += preenchido.substring(pos.intValue(), (pos + nv.digitos).intValue())
        pos += nv.digitos
      } else {
        padrao += "_".multiply(nv.digitos)
      }
    }
    filtroRecurso.add("numero like '${padrao}%'")
  }
}//FIM DA PREPARAÇÃO DO FILTRO DINÂMICO POR RECURSO

// FILTRO DINÂMICO POR ORGANOGRAMA => preparando filtro dinâmico por parte do número do organograma
filtroListOrg = [];
idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos: "configOrganograma(id)", criterio: "exercicio.ano = $exercicio", primeiro: true)?.configOrganograma?.id?:null
niveisOrganogramas = [:];

for(niv in Dados.contabilidade.v1.niveisOrganogramas.busca(campos: "nivel, descricao, digitos", criterio: "configuracao.id = $idConfigOrganograma", ordenacao: "nivel asc")){
  chave = [nivel: niv.nivel]
  chaveAnt = [nivel: niv.nivel - 1]
  if(!niveisOrganogramas[chave]){
    niveisOrganogramas[chave] = [digitos: niv.digitos,
                                 soma: niv.nivel == 1 ? niv.digitos : niveisOrganogramas[chaveAnt].soma + niv.digitos + 1]
  }
}

if(p_conteudo_organograma.size() > 0){
  if(idConfigOrganograma == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de organograma valida!")
  }
  for(it in p_conteudo_organograma){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível organograma' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisOrganogramas.findAll{it.key.nivel < p_nivelOrganograma}.size() > 0) ? niveisOrganogramas.findAll{it.key.nivel < p_nivelOrganograma}.collect{it.value}.digitos.sum() : 0
  def nvOrganograma = niveisOrganogramas.find{it.key.nivel == p_nivelOrganograma}
  for(it in p_conteudo_organograma){
    def aux = nvOrganograma.value.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do organograma informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvOrganograma.nivel}-${nvOrganograma.descricao}' aceita no máximo ${nvOrganograma.digitos} caracteres, \nconteúdo informado: ${it}!")
    }
    filtroListOrg.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}//FIM DA PREPARAÇÃO DO FILTRO DINÂMICO POR ORGANOGRAMA

// FILTRO DINÂMICO POR AÇÃO => preparando filtro dinâmico por parte do número do ação
criterioAcoes = "ppa.quadrienio.inicio <= $exercicio and ppa.quadrienio.fim >= $exercicio"
fonteAcoes = Dados.contabilidade.v1.acoes.busca(criterio: criterioAcoes, 
                                                    campos: "configuracaoAcao(id),nivel,numero,numeroFormatado,numeroFormatadoReduzido,descricao",
                                                    ordenacao: "numero asc", primeiro:true)
idConfigAcao = fonteAcoes.configuracaoAcao.id;
filtroListAcao = [];
niveisAcoes = []
if(p_conteudo_acao.size() > 0){
  if(idConfigAcao == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de ação valida!")
  }
  niveisAcoes = Dados.contabilidade.v1.niveisConfiguracoesAcoes.busca(campos: "nivel, descricao, digitos",criterio : "configuracaoAcao.id = $idConfigAcao").collect{it}.sort{it.nivel}
  for(it in p_conteudo_acao){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível ação' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisAcoes.findAll{it.nivel < p_nivelAcao}.size() > 0) ? niveisAcoes.findAll{it.nivel < p_nivelAcao}.digitos.sum() : 0
  def nvAcao = niveisAcoes.find{it.nivel == p_nivelAcao}
  for(it in p_conteudo_acao){
    def aux = nvAcao.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do ação informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvAcao.nivel}-${nvAcao.descricao}' aceita no máximo ${nvAcao.digitos} caracteres, \nconteúdo informado: ${it}!")
    }
    filtroListAcao.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}//FIM DA PREPARAÇÃO DO FILTRO DINÂMICO POR AÇÃO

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
se(consolidado == 'N' && entidades.size() > 0){
  entidades = ("" + entidades).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and entidade.id in ($entidades) "
}
se(organogramas.size() > 0){
  organogramas = ("" + organogramas).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and despesa.organograma.id in ($organogramas) "
}
if(p_conteudo_organograma.size() > 0) {
  cCriterio += " and (${filtroListOrg.collect{"despesa.organograma.${it}"}.join(' or ')}) "
}
/*if((p_tipoRecurso?:false) && p_tipoRecurso == "VINCULADO") {
  cCriterio += " and (recurso.tipo = 'VINCULADO' or empenho.recursoDetalhamento.tipo = 'VINCULADO') ";
}else if((p_tipoRecurso?:false) && p_tipoRecurso == "ORDINARIO"){
  cCriterio += " and (recurso.tipo = 'ORDINARIO' or empenho.recursoDetalhamento.tipo = 'ORDINARIO') ";
}*/
se(recursos?:false){
  cCriterio += " and recurso.numero in ('${recursos.join("','")}') "// or (empenho.recursoDetalhamento.numero in ('${recursos.join("','")}'))) "
}
if(p_categoriaRecurso == "PRINCIPAL") {
  cCriterio += " and (recurso.superavitFinanceiro = false and empenho.recursoDetalhamento.superavitFinanceiro = false) ";
}else if(p_categoriaRecurso == "SUPERAVIT") {
  cCriterio += " and (recurso.superavitFinanceiro = true or empenho.recursoDetalhamento.superavitFinanceiro = true) ";
}
se(p_conteudo_recurso.size() > 0) {
  cCriterio += "and (${filtroRecurso.collect{"recurso.${it}"}.join(' or ')}) "//or (${filtroRecurso.collect{"empenho.recursoDetalhamento.${it}"}.join(' or ')})) "
}
se(p_funcao.size() > 0){
  p_funcao = ("" + p_funcao).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and despesa.funcao.id in ($p_funcao) "
}
se(p_subfuncao.size() > 0){
  p_subfuncao = ("" + p_subfuncao).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += "and despesa.subfuncao.id in ($p_subfuncao) "
}
se(p_natureza.size() > 0) {
  nat = p_natureza.collect{it.substituir("?","_")}
  cCriterio += "and (";
  index = 0
  percorrer(nat) { item ->
    se(index == 0){
      cCriterio += "despesa.natureza.numero like '$item%' or empenho.natureza.numero like '$item%' ";
    } senao {
      cCriterio +=" or despesa.natureza.numero like '$item%' or empenho.natureza.numero like '$item%' ";
    }
    index++
      }
  cCriterio += ") ";
}
se(p_despesas.size() > 0){
  p_despesas = ("" + p_despesas).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += " and despesa.numero in ($p_despesas) "
}
se(p_programa.size() > 0){
  p_programa = ("" + p_programa).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += " and despesa.programa.id in ($p_programa) "
}
se(p_acao.size() > 0){
  p_acao = ("" + p_acao).expressao(~/[\[\]]/).substituirPor("")
  cCriterio += " and despesa.acao.id in ($p_acao) "
}
if(p_conteudo_acao.size() > 0) {
  cCriterio += " and (${filtroListAcao.collect{"despesa.acao.${it}"}.join(' or ')}) "
}

imprimir "CRITERIOS >> " + cCriterio;
cCampos  = "exercicio.ano, entidade(id,nome,cnpj), recurso(id,numero,descricao,tipo, camposAdicionais.padrao.recursos_tce),";
cCampos += "despesa(id,numero, programa(numero,descricao), acao(numero,descricao), organograma(numero,descricao)),";
cCampos += "despesa(funcao(numero, descricao), subfuncao(numero,descricao), natureza(numero,descricao)),";
cCampos += "mes, valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago, valorBloqueado,";
cCampos += "empenho(natureza.numero, recursoVinculo.recurso(id, camposAdicionais.padrao.recursos_tce))";

oOrdenacao = "";
se(consolidado == 'N'){
  oOrdenacao = "entidade.id, ";
} 
oOrdenacao += "despesa.organograma.numero, despesa.programa.numero, despesa.acao.numero, despesa.natureza.numero, recurso.numero";

balDespesa = Dados.
  contabilidade.
  v1.
  movimentacaoBalanceteMensalDespesa.
  busca(criterio:cCriterio, campos:cCampos, ordenacao:oOrdenacao);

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

// filtrando por recursos do TCE presentes em um campo adicional do recurso
se(p_recursoTCE?:false){
  balDespesa = balDespesa.findAll{
    (it.recurso?.camposAdicionais?.padrao?.recursos_tce?:"") in p_recursoTCE.collect{a -> a.toString()} ||
    (it.empenho.recursoVinculo.recurso?.camposAdicionais?.padrao?.recursos_tce?:"") in p_recursoTCE.collect{a -> a.toString()}
  }
}

//filtrando pelo tipo do recurso
se(p_tipoRecurso != "TODOS"){
  balDespesa = balDespesa.findAll{
    (it.recurso?.tipo?:"") == p_tipoRecurso || (it.empenho?.recursoVinculo?.recurso?.tipo?:"") == p_tipoRecurso
  }
}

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
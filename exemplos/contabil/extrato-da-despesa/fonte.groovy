utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

// FUNCAO RESPONSAVEL POR GERAR O AGRUPAMENTO, CONFORME SELECAO DO USUÁRIO
def setAgrupamentos = { grupo, dados ->
  aux = [
    grupo1: null,
    descGrupo1: null,
    agrupador1: null,
    grupo2: null,
    descGrupo2: null,
    agrupador2: null,
    grupo3: null,
    descGrupo3: null,
    agrupador3: null,
    grupo4: null,
    descGrupo4: null,
    agrupador4: null,
    grupo5: null,
    descGrupo5: null,
    agrupador5: null,
    grupo6: null,
    descGrupo6: null,
    agrupador6: null,
    grupo7: null,
    descGrupo7: null,
    agrupador7: null,
    grupo8: null,
    descGrupo8: null,
    agrupador8: null,
  ]
  
  getValor = { a, b ->
    log = []
    switch(a){
      case "ORGN1": log = [ numero: b.orgao + '.' + "0" * b.unidade.size() + (b.unidadeGestora != '' ? '.' + "0" * unidadeGestora.size() : '') + (unidadeGestoraResponsavel != '' ? '.' + "0" * unidadeGestoraResponsavel.size() : ''), descricao: (" - " + b.descricaoOrganogramaPai), agrupador: "Organograma Nível 1" ]; break;
      case "ORGN2": log = [ numero: b.orgao + '.' + b.unidade + (b.unidadeGestora != '' ? '.' + "0" * unidadeGestora.size() : '') + (unidadeGestoraResponsavel != '' ? '.' + "0" * unidadeGestoraResponsavel.size() : ''), descricao: (" - " + b.descricaoOrganograma), agrupador: "Organograma Nível 2" ]; break;
      case "ORGN3": log = [ numero: b.orgao + '.' + b.unidade + '.' + b.unidadeGestora + (unidadeGestoraResponsavel != '' ? '.' + "0" * unidadeGestoraResponsavel.size() : ''), descricao: (" - " + b.descricaoOrganograma), agrupador: "Organograma Nível 3" ]; break;
      case "ORGN4": log = [ numero: b.orgao + '.' + b.unidade + '.' + b.unidadeGestora + '.' + b.unidadeGestoraResponsavel, descricao: (" - " + b.descricaoOrganograma), agrupador: "Organograma Nível 4" ]; break;
      case "FUNC":  log = [ numero: b.funcao, descricao: (" - " + b.descricaoFuncao), agrupador: "Função" ]; break;
      case "SFUNC": log = [ numero: b.subfuncao, descricao: (" - " + b.descricaoSubfuncao), agrupador: "Subfunção" ]; break;
      case "ACAO":  log = [ numero: b.acao, descricao: (" - " + b.descricaoAcao), agrupador: "Ação" ]; break;
      case "PROG":  log = [ numero: b.programa, descricao: (" - " + b.descricaoPrograma), agrupador: "Programa" ]; break;
      case "DATA":  log = [ numero: b.dateMovimento, descricao: "", agrupador: "Data" ]; break;
      case "DESPESA":  log = [ numero: "Despesa: " + b.despesa + " "+ b.recurso + " - " + b.descricaoRecurso, descricao: "", agrupador: "Despesa" ]; break;
    }
    return log
  }
  
  grupo.eachWithIndex{ k, v ->
    valores = getValor(k,dados)
    posicao = (v+1);
    aux["grupo$posicao"] = valores.numero
    aux["descGrupo$posicao"] = valores.descricao
    aux["agrupador$posicao"] = valores.agrupador
  }
  
  return aux
}

esquema = [ entidadeNome: Esquema.caracter,
           grupo1: Esquema.caracter,
           descGrupo1: Esquema.caracter,
           agrupador1: Esquema.caracter,
           grupo2: Esquema.caracter,
           descGrupo2: Esquema.caracter,
           agrupador2: Esquema.caracter,
           grupo3: Esquema.caracter,
           descGrupo3: Esquema.caracter,
           agrupador3: Esquema.caracter,
           grupo4: Esquema.caracter,
           descGrupo4: Esquema.caracter,
           agrupador4: Esquema.caracter,
           grupo5: Esquema.caracter,
           descGrupo5: Esquema.caracter,
           agrupador5: Esquema.caracter,
           grupo6: Esquema.caracter,
           descGrupo6: Esquema.caracter,
           agrupador6: Esquema.caracter,
           grupo7: Esquema.caracter,
           descGrupo7: Esquema.caracter,
           agrupador7: Esquema.caracter,
           grupo8: Esquema.caracter,
           descGrupo8: Esquema.caracter,
           agrupador8: Esquema.caracter,
           despesa: Esquema.inteiro,
           recurso: Esquema.caracter,
           descricaoRecurso: Esquema.caracter,
           organograma: Esquema.caracter,
           descricaoOrganograma: Esquema.caracter,
           organogramaPai: Esquema.caracter,
           descricaoOrganogramaPai: Esquema.caracter,
           funcao: Esquema.caracter,
           descricaoFuncao: Esquema.caracter,
           subfuncao: Esquema.caracter,
           descricaoSubfuncao: Esquema.caracter,
           acao: Esquema.caracter,
           descricaoAcao: Esquema.caracter,
           programa: Esquema.caracter,
           descricaoPrograma: Esquema.caracter,
           p_dataInicial: Esquema.caracter,
           dataMovimento: Esquema.caracter,
           dateMovimento: Esquema.data,
           tipoMovimento: Esquema.caracter,
           ordemMovimento: Esquema.inteiro,
           tipoRegistroDetalhamento: Esquema.caracter,
           historico: Esquema.caracter,
           vlDotacao: Esquema.numero,
           vlBloqueado: Esquema.numero,
           vlEmpenhado: Esquema.numero,
           vlDotacao2: Esquema.numero,
           vlBloqueado2: Esquema.numero,
           vlEmpenhado2: Esquema.numero,
           saldoTotal: Esquema.numero,
           vlLiquidado: Esquema.numero,
           vlPago: Esquema.numero,
           listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                             cpf: Esquema.caracter,
                                             funcao: Esquema.caracter,
                                             complemento: Esquema.caracter ]),
           siaficIdentificacao: Esquema.caracter,
           agrupar_data: Esquema.caracter
          ];

fonte = Dados.dinamico.v2.novo(esquema);

p_exercicio        = parametros.p_exercicio?.valor?:null;
p_entidadeId       = parametros.p_entidadeId?.valor?:null;
p_dataInicial      = parametros.p_dataInicial?.valor?:null;
p_dataFinal        = parametros.p_dataFinal?.valor?:null;
p_agrupar          = parametros.p_agrupar?.valor?:null;
p_visao            = parametros.p_visao?.selecionado?.valor?:null;
p_numeroDespesa    = parametros.p_numeroDespesa?.valor?:null;
p_natureza         = parametros.p_natureza?.valor?:null;
p_tipoRecurso      = parametros.p_tipoRecurso?.selecionado?.valor?:null;
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:null;
p_nivel            = (parametros.p_nivelRecurso.valor?:null != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null
p_conteudo_nivel   = parametros?.p_conteudoNivel?.selecionados?.valor?:[]
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_nivelAcao        = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null
p_conteudo_acao    = parametros?.p_conteudo_acao?.selecionados?.valor?:[]
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[]
p_recurso          = parametros.p_recurso?.selecionados?.valor?:null;
p_organograma      = parametros.p_organograma?.selecionados?.valor?:null;
p_funcao           = parametros.p_funcao?.selecionados?.valor?:null;
p_subfuncao        = parametros.p_subFuncao?.selecionados?.valor?:null;
p_programa         = parametros.p_programa?.selecionados?.valor?:null;
p_acao             = parametros.p_acao?.selecionados?.valor?:null;
p_movimento        = parametros.p_movimentos?.selecionados?.valor?:null;
p_empenho          = parametros.p_empenho?.selecionados?.valor?:null;
p_marcadorDespesa  = parametros.p_marcadorDespesa?.selecionados?.valor?:null;
p_loteMarcadorDespesa = parametros.p_loteMarcadorDespesa?.selecionados?.valor?:null;
p_marcadorRecurso  = parametros.p_marcadorRecurso?.selecionados?.valor?:null;
p_loteMarcadorRecurso = parametros.p_loteMarcadorRecurso?.selecionados?.valor?:null;
p_statusMigracao   = parametros.p_statusMigracao?.selecionado?.valor?:null;
codigoAssinatura   = parametros.codigoAssinatura?.selecionado?.valor?:null;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null 

// Validações
if(p_conteudo_nivel.size() > 0 && p_nivel == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, é necessário selecionar um nível!")
}
if(p_recurso != null && p_conteudo_nivel.size() > 0){
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e por conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_conteudo_organograma.size() > 0 && p_nivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(p_organograma != null && p_conteudo_organograma.size() > 0){
  suspender("\n[ERRO] - Não é possível aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_conteudo_acao.size() > 0 && p_nivelAcao == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do ação, é necessário selecionar um nível!")
}
if(p_acao != null && p_conteudo_acao.size() > 0){ 
  suspender("\n[ERRO] - Não é possível aplicar o filtro por ação e por conteúdo do nível de uma ação ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}

gp = ""
if(p_agrupar){
  gp = p_agrupar.split(",")
}

indiceGp = gp.findIndexOf{ it == "DATA"}

gp2 = [];
gp.eachWithIndex{ valor, posicao ->
  if(indiceGp == posicao){
    gp2 << "DESPESA"
  }
  gp2 << valor
}

p_agrupar = gp2.join(",")
if(p_agrupar){ p_agrupar = p_agrupar.split(",") };

// configurações cloud
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);
mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

def filtroList = [];
def idConfigRecurso = idRecurso?.id?:null;
def niveisRecurso = []
if(p_conteudo_nivel.size() > 0){
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso valida!")
  }
  niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigRecurso"
  ).collect{it}.sort{it.nivel}
  for(it in p_conteudo_nivel){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivel}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivel}.digitos.sum() : 0
  def nvRecurso = niveisRecurso.find{it.nivel == p_nivel}
  for(it in p_conteudo_nivel){
    def aux = nvRecurso.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}

// ORGANOGRAMAS
def filtroListOrg = [];
def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configOrganograma(id)",criterio : "exercicio.ano = $p_exercicio", primeiro : true)?.configOrganograma?.id?:null
def niveisOrganogramas = []

if(p_agrupar.contains("ORGN3") || p_agrupar.contains("ORGN4")){

  niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigOrganograma"
  ).collect{it}.sort{it.nivel}
  
  ultimoNivel = niveisOrganogramas[-1].nivel
  
  if(p_agrupar.contains('ORGN3') && ultimoNivel < 3){
    suspender("[ERRO] - Para o exercício selecionado não existe configuração de organograma nível 3 válida!")
  }
  
  if(p_agrupar.contains('ORGN4') && ultimoNivel < 4){
    suspender("[ERRO] - Para o exercício selecionado não existe configuração de organograma nível 4 válida!")
  }
  
}

if(p_conteudo_organograma.size() > 0){
  if(idConfigOrganograma == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de organograma valida!")
  }
  niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigOrganograma"
  ).collect{it}.sort{it.nivel}

  for(it in p_conteudo_organograma){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível organograma' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisOrganogramas.findAll{it.nivel < p_nivelOrganograma}.size() > 0) ? niveisOrganogramas.findAll{it.nivel < p_nivelOrganograma}.digitos.sum() : 0
  def nvOrganograma = niveisOrganogramas.find{it.nivel == p_nivelOrganograma}
  
  for(it in p_conteudo_organograma){
    def aux = nvOrganograma.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do organograma informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvOrganograma.nivel}-${nvOrganograma.descricao}' aceita no máximo ${nvOrganograma.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroListOrg.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}

// AÇÕES
def filtroListAcao = [];
def idConfigAcao = Dados.contabilidade.v1.acoes.busca(criterio: "ppa.quadrienio.inicio <= $p_exercicio and ppa.quadrienio.fim >= $p_exercicio", campos: "configuracaoAcao(id)", primeiro : true)?.configuracaoAcao?.id?:null
def niveisAcoes = []
if(p_conteudo_acao.size() > 0){
  if(idConfigAcao == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de ação valida!")
  }
  niveisAcoes = Dados.contabilidade.v1.niveisConfiguracoesAcoes.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracaoAcao.id = $idConfigAcao"
  ).collect{it}.sort{it.nivel}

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
      suspender("\n[ERRO] O conteúdo do nível do ação informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvAcao.nivel}-${nvAcao.descricao}' aceita no máximo ${nvAcao.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroListAcao.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}

fonteAcoes = Dados.contabilidade.v1.acoes;
mapFormatacaoAcoes = [:]

mapFormatacaoAcoes = fonteAcoes.busca(criterio: "ppa.quadrienio.inicio <= $p_exercicio and ppa.quadrienio.fim >= $p_exercicio", campos: "numero, numeroFormatado").collectEntries {[it.numero, it.numeroFormatado]}

def getAcaoFormatada(numeroAcao){
  numeroFormatado = ''
  numeroFormatado = mapFormatacaoAcoes[numeroAcao]
  retornar numeroFormatado
}

// LISTA ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                       						 false, 
    										 ordemAcertividadeAssinatura,
                                             criterioRegex)		

mapDados = [:];
listaIdsBloqueio = [];
listaIdsEmpenho = [];
listaIdsLiquidacao = [];
listaIdsPagamento = [];
listaIdsDesbloqueio = [];
listaIdsAnlEmpenho = [];
listaIdsAnlLiquidacao = [];
listaIdsAnlPagamento = [];
listaIdsAltOrcamentaria = [];
listaIdsComplEmpenho = [];

fonteExtratoDespesas = Dados.contabilidade.v1.registrosExtratoDespesas;

camposExtratoDespesas = "id, idRegistro, tipoRegistro, tipoRegistroDetalhamento, data, valor, despesa(id,numero,marcadores,lotesMarcadores), recurso(id,numero,descricao,tipo,superavitFinanceiro),"
camposExtratoDespesas += "entidade(id,nome), despesa.organograma(id,numero,descricao, nivel), despesa.organograma.organogramaPai(id,numero,descricao),"
camposExtratoDespesas += "despesa.funcao(id,numero,descricao), despesa.subfuncao(id,numero,descricao),recurso(marcadores,lotesMarcadores),recursoEmpenho.marcadores,"
camposExtratoDespesas += "despesa.acao(id,numero,descricao), despesa.programa(id,numero,descricao),recursoEmpenho.tipo, naturezaDespesaEmpenho.numero, naturezaDespesa.numero"

criterioExtratoDespesas = "despesa.ano = $p_exercicio and entidade.id in ($p_entidadeId)";

listaIdsEmp = [];

if(p_movimento){
  listaFinal = p_movimento?['DESPESA_INICIAL','BLOQUEIO','DESBLOQUEIO','ALTERACAO_ORCAMENTARIA_DESPESA'].intersect(p_movimento):['DESPESA_INICIAL','BLOQUEIO','DESBLOQUEIO','ALTERACAO_ORCAMENTARIA_DESPESA']
  listaEmpenhos = p_movimento - listaFinal

  if(p_statusMigracao != null && p_statusMigracao != "PRONTO" && (listaFinal != [] || listaEmpenhos != [])) { 
    listaFinal = listaFinal.intersect(['BLOQUEIO','DESBLOQUEIO'])
    listaEmpenhos = listaEmpenhos.intersect(['BLOQUEIO','DESBLOQUEIO','EMPENHO','LIQUIDACAO','PAGAMENTO','ANULACAO_EMPENHO','ANULACAO_LIQUIDACAO','ANULACAO_PAGAMENTO'])
    if(listaFinal == [] && listaEmpenhos == []){
      suspender("[ERRO] É necessário selecionar ao menos um tipo de movimento \nválido para o argumento 'Status migração'")
    }
  }

  criterioAux = []
  if(listaEmpenhos != [] && !p_empenho && listaFinal){
    criterioAux << "(tipoRegistro in ('${listaEmpenhos.join("','")}')";
  }else if(listaEmpenhos != []){
    criterioAux << "tipoRegistro in ('${listaEmpenhos.join("','")}')";
  }
  
  if(p_empenho){
    
    p_empenho = ("" + p_empenho).expressao(~/[\[\]]/).substituirPor(""); 
    
    if(p_movimento.contains("EMPENHO")){
      Dados.contabilidade.v1.empenhos.busca(criterio: "entidade.id = $p_entidadeId and exercicio.ano = $p_exercicio and numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    }
    
    if(p_movimento.contains("ANULACAO_EMPENHO")){
      Dados.contabilidade.v1.anulacoes.empenhos.busca(criterio: "empenho.entidade.id = $p_entidadeId and empenho.exercicio.ano = $p_exercicio and empenho.numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    }
    
    if(p_movimento.contains("LIQUIDACAO")){
      Dados.contabilidade.v1.liquidacoesEmpenhos.busca(criterio: "empenho.entidade.id = $p_entidadeId and empenho.exercicio.ano = $p_exercicio and empenho.numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    }
    
    if(p_movimento.contains("ANULACAO_LIQUIDACAO")){
      Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos.busca(criterio: "liquidacao.empenho.entidade.id = $p_entidadeId and liquidacao.empenho.exercicio.ano = $p_exercicio and liquidacao.empenho.numeroCadastro.numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    }
    
    if(p_movimento.contains("PAGAMENTO")){
      Dados.contabilidade.v1.pagamentosEmpenhos.busca(criterio: "empenho.entidade.id = $p_entidadeId and empenho.exercicio.ano = $p_exercicio and empenho.numeroCadastro.numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    }
    
    if(p_movimento.contains("ANULACAO_PAGAMENTO")){
      Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(criterio: "pagamento.empenho.entidade.id = $p_entidadeId and pagamento.empenho.exercicio.ano = $p_exercicio and pagamento.empenho.numeroCadastro.numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    }
    
    if(p_movimento.contains("COMPLEMENTO_EMPENHO")){
      Dados.contabilidade.v1.complementosEmpenhos.busca(criterio: "empenho.entidade.id = $p_entidadeId and empenho.exercicio.ano = $p_exercicio and empenho.numeroCadastro.numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    }
    
    listaIdsEmp = ("" + listaIdsEmp).expressao(~/[\[\]]/).substituirPor("");
    listaIdsEmp = listaIdsEmp == "" ? "0" : listaIdsEmp
    if(listaEmpenhos != []){
      criterioAux << "idRegistro in ($listaIdsEmp)";
    }else{
      criterioAux << "(idRegistro in ($listaIdsEmp)";
    }
  }
  
  if(criterioAux != [] && criterioAux.size() > 1){
    if(listaFinal != [] && criterioAux != []){
      criterioExtratoDespesas += " and (${criterioAux.join(' and ')}";
    } else {
      criterioExtratoDespesas += " and (${criterioAux.join(' and ')})";
    }
  }else if(criterioAux != []){
    criterioExtratoDespesas += " and ${criterioAux.join(' and ')}";
  }
  
  if(listaFinal != [] && criterioAux != []){
    criterioExtratoDespesas += " or tipoRegistro in ('${listaFinal.join("','")}')"
    criterioExtratoDespesas += ")"
  }else if(listaFinal != []){
    criterioExtratoDespesas += " and tipoRegistro in ('${listaFinal.join("','")}')"
  }
  
}else{

  if(p_visao == "SD"){
    criterioExtratoDespesas += (p_statusMigracao != null && p_statusMigracao != "PRONTO") ? " and tipoRegistro in ('BLOQUEIO','DESBLOQUEIO','EMPENHO','ANULACAO_EMPENHO')" : " and tipoRegistro in ('DESPESA_INICIAL','ALTERACAO_ORCAMENTARIA_DESPESA','BLOQUEIO','DESBLOQUEIO','EMPENHO','ANULACAO_EMPENHO','COMPLEMENTO_EMPENHO')";
  }else if(p_visao == "LP"){
    criterioExtratoDespesas += (p_statusMigracao != null && p_statusMigracao != "PRONTO") ? " and tipoRegistro in ('EMPENHO','LIQUIDACAO','PAGAMENTO','ANULACAO_EMPENHO','ANULACAO_LIQUIDACAO','ANULACAO_PAGAMENTO')" : " and tipoRegistro in ('EMPENHO','LIQUIDACAO','PAGAMENTO','ANULACAO_EMPENHO','ANULACAO_LIQUIDACAO','ANULACAO_PAGAMENTO','COMPLEMENTO_EMPENHO')"
  }

  if(p_empenho){
    
    p_empenho = ("" + p_empenho).expressao(~/[\[\]]/).substituirPor(""); 
    
    Dados.contabilidade.v1.empenhos.busca(criterio: "entidade.id = $p_entidadeId and exercicio.ano = $p_exercicio and numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    
    Dados.contabilidade.v1.anulacoes.empenhos.busca(criterio: "empenho.entidade.id = $p_entidadeId and empenho.exercicio.ano = $p_exercicio and empenho.numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    
    Dados.contabilidade.v1.liquidacoesEmpenhos.busca(criterio: "empenho.entidade.id = $p_entidadeId and empenho.exercicio.ano = $p_exercicio and empenho.numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    
    Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos.busca(criterio: "liquidacao.empenho.entidade.id = $p_entidadeId and liquidacao.empenho.exercicio.ano = $p_exercicio and liquidacao.empenho.numeroCadastro.numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    
    Dados.contabilidade.v1.pagamentosEmpenhos.busca(criterio: "empenho.entidade.id = $p_entidadeId and empenho.exercicio.ano = $p_exercicio and empenho.numeroCadastro.numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    
    Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(criterio: "pagamento.empenho.entidade.id = $p_entidadeId and pagamento.empenho.exercicio.ano = $p_exercicio and pagamento.empenho.numeroCadastro.numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    
    Dados.contabilidade.v1.complementosEmpenhos.busca(criterio: "empenho.entidade.id = $p_entidadeId and empenho.exercicio.ano = $p_exercicio and empenho.numeroCadastro.numero in ($p_empenho)", campos: "id").each{ i -> listaIdsEmp << i.id }
    
    listaIdsEmp = ("" + listaIdsEmp).expressao(~/[\[\]]/).substituirPor("");
    
    criterioExtratoDespesas += " and idRegistro in ($listaIdsEmp)";
  }

}

if(p_dataInicial){
  p_dataInicial = p_dataInicial.format("yyyy-MM-dd");
  criterioExtratoDespesas += " and dataMovimentacao >= $p_dataInicial";
}

if(p_dataFinal){
  p_dataFinal = p_dataFinal.format("yyyy-MM-dd");
  criterioExtratoDespesas += " and dataMovimentacao <= $p_dataFinal";
}

if(p_numeroDespesa){
  p_numeroDespesa = p_numeroDespesa.toString().expressao(~/[\[\]\"]/).substituirPor("");
  criterioExtratoDespesas += " and despesa.numero in ($p_numeroDespesa)";
}

if(p_natureza){
  p_natureza = p_natureza.replace("?", "_")
  natureza = p_natureza.split(",");
  criterioExtratoDespesas += " and (";
  index = 0;
  for(item in natureza){
    if(index == 0){
      criterioExtratoDespesas += "naturezaDespesa.numero like '$item%' or naturezaDespesaEmpenho.numero like '$item%'";
    }else{
      criterioExtratoDespesas +=" or naturezaDespesa.numero like '$item%' or naturezaDespesaEmpenho.numero like '$item%'";
    }
    index++
      }
  criterioExtratoDespesas += ")";
}

if(p_tipoRecurso == "ORDINARIO"){
  criterioExtratoDespesas += " and (recurso.tipo = 'ORDINARIO' or recursoEmpenho.tipo = 'ORDINARIO')";
}else if(p_tipoRecurso == "VINCULADO"){
  criterioExtratoDespesas += " and (recurso.tipo = 'VINCULADO' or recursoEmpenho.tipo = 'VINCULADO')";
}

if(p_categoriaRecurso == "PRINCIPAL") {
  criterioExtratoDespesas += " and recurso.superavitFinanceiro = false";
}else if(p_categoriaRecurso == "SUPERAVIT") {
  criterioExtratoDespesas += " and recurso.superavitFinanceiro = true";
}

if(p_conteudo_nivel.size() > 0) {
  criterioExtratoDespesas += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')} or ${filtroList.collect{"recursoEmpenho.${it}"}.join(' or ')})"
}

if(p_conteudo_organograma.size() > 0) {
  criterioExtratoDespesas += " and (${filtroListOrg.collect{"despesa.organograma.${it}"}.join(' or ')})"
}

if(p_conteudo_acao.size() > 0) {
  criterioExtratoDespesas += " and (${filtroListAcao.collect{"despesa.acao.${it}"}.join(' or ')})"
}

if(p_recurso){
  p_recurso = p_recurso.toString().expressao(~/[\[\]]/).substituirPor("");
  criterioExtratoDespesas += " and (recurso.id in ($p_recurso) or recursoEmpenho.id in ($p_recurso))";
}

if(p_organograma){
  p_organograma = p_organograma.sort{it}
}
p_organograma_aux = "";

if(p_organograma){
  criterioExtratoDespesas += " and (";
  for(item in p_organograma){
    if(p_organograma_aux != ""){ p_organograma_aux += "," }
    p_organograma_aux += "'$item'"
  }
  
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigOrganograma = "configuracao.id = $idOrganograma.id and numero in ($p_organograma_aux)"
  
  //percorre a fonte de organogramas para identificar o numero formatado
  def index = 0
  for(configOrganograma in fonteConfigOrganograma.busca(campos:camposConfigOrganograma, criterio:criterioConfigOrganograma, ordenacao:"numero asc")){
    for(item in p_organograma){
      if(configOrganograma.numero == item){
        numOrganograma = configOrganograma.numeroFormatadoReduzido;
        o =  Caracteres.substituir(numOrganograma,".", "");
        if(index == 0){
          criterioExtratoDespesas += "despesa.organograma.numero like '$o%'";
        } else {
          criterioExtratoDespesas +=" or despesa.organograma.numero like '$o%'"
        }
        break;
      }
      index++
    }
  }
  criterioExtratoDespesas += ")"
}

if(p_funcao){
  p_funcao = p_funcao.toString().expressao(~/[\[\]]/).substituirPor("");
  criterioExtratoDespesas += " and despesa.funcao.id in ($p_funcao)";
}

if(p_subfuncao){
  p_subfuncao = p_subfuncao.toString().expressao(~/[\[\]]/).substituirPor("");
  criterioExtratoDespesas += " and despesa.subfuncao.id in ($p_subfuncao)"
}

if(p_programa){
  p_programa = p_programa.toString().expressao(~/[\[\]]/).substituirPor("");
  criterioExtratoDespesas += " and despesa.programa.id in ($p_programa)"
}

index = 0
if(p_acao){
  criterioExtratoDespesas += " and ("
  for(item in p_acao){
      o =  Caracteres.substituir(item,".", "");
      if(index == 0){
        criterioExtratoDespesas += " despesa.acao.numero like '$o%'";
      } else {
        criterioExtratoDespesas +=" or despesa.acao.numero like '$o%'"
      }
      index++
  }
  criterioExtratoDespesas += ")"
}

idsDespesas = [];
idsRecursos = [];

ordenacaoExtratoDespesas = "entidade.id, dataMovimentacao asc";

// ====================================================================
// PROCESSAMENTO MENSAL - mantido por causa de timeout em entidades grandes
// ====================================================================
// CORRECAO CON-141259: esta versao continua buscando mes a mes (necessario
// para performance), mas nao descarta mais silenciosamente um mes inteiro
// quando a busca falha. A versao anterior fazia "catch(Exception e){
// println ...; continuar proximo mes }" - isso perdia, sem nenhum aviso,
// TODOS os registros daquele mes, incluindo DESPESA_INICIAL (sempre em
// janeiro) e ALTERACAO_ORCAMENTARIA_DESPESA (concentrada no inicio do
// exercicio) - exatamente o padrao observado no bug (dotacao inicial some,
// saldo fica negativo). Agora, se a busca de um periodo falhar, ele e
// subdividido recursivamente (ate 1 dia); se mesmo 1 dia falhar, o
// relatorio e interrompido com suspender() em vez de sair incompleto.
println "=========================================="
println "PROCESSAMENTO DE EXTRATO DE DESPESAS"
println "Processando mês a mês (com subdivisão em caso de falha) para evitar timeout"
println "=========================================="

dadosExtratoDespesas = []

def buscarExtratoPeriodo
buscarExtratoPeriodo = { criterioBase, dataIni, dataFim, listaDestino ->
  def criterioPeriodo = criterioBase + " and dataMovimentacao >= $dataIni and dataMovimentacao <= $dataFim"
  try {
    def dados = fonteExtratoDespesas.busca(
      campos: camposExtratoDespesas,
      criterio: criterioPeriodo,
      ordenacao: ordenacaoExtratoDespesas
    )
    listaDestino.addAll(dados)
    println "  ✓ ${dataIni} a ${dataFim}: ${dados.size()} registros"
  } catch(Exception e) {
    if(dataIni == dataFim){
      // já é o menor período possível (1 dia): não há como subdividir mais.
      // Aborta a emissão em vez de gerar um relatório com dados incompletos.
      suspender("[ERRO] Falha ao consultar o extrato de despesas em ${dataIni}: ${e.message}")
    }
    // "as int" e cast (int) sao bloqueados pelo sandbox de scripts (metodo
    // asType nao autorizado). Usamos Integer.valueOf (ja usado em outros
    // pontos deste mesmo script) e intdiv() para divisao inteira.
    def diaIni = Integer.valueOf(dataIni.substring(8,10))
    def diaFim = Integer.valueOf(dataFim.substring(8,10))
    def prefixoAnoMes = dataIni.substring(0,7)
    def diaMeio = diaIni + (diaFim - diaIni).intdiv(2)
    def dataMeio = prefixoAnoMes + "-" + String.format('%02d', diaMeio)
    def dataMeioSeguinte = prefixoAnoMes + "-" + String.format('%02d', diaMeio + 1)
    println "  ✗ ERRO no período ${dataIni} a ${dataFim}: ${e.message}. Subdividindo..."
    buscarExtratoPeriodo(criterioBase, dataIni, dataMeio, listaDestino)
    buscarExtratoPeriodo(criterioBase, dataMeioSeguinte, dataFim, listaDestino)
  }
}

// Processa mês a mês
for(mes in 1..12) {
  
  def dataInicio = "${p_exercicio}-${String.format('%02d', mes)}-01"
  def dataFim = utilitarios.ultimoDiaMes(mes, p_exercicio).formatar('yyyy-MM-dd')
  
  println "Processando mês ${mes}/12 (${getMesNome(mes)})..."
  
  buscarExtratoPeriodo(criterioExtratoDespesas, dataInicio, dataFim, dadosExtratoDespesas)
}

println "=========================================="
println "Busca concluída: ${dadosExtratoDespesas.size()} registros"
println "=========================================="

// Função auxiliar para nome do mês
def getMesNome(mesNum) {
  switch(mesNum) {
    case 1: return "Janeiro"
    case 2: return "Fevereiro"
    case 3: return "Março"
    case 4: return "Abril"
    case 5: return "Maio"
    case 6: return "Junho"
    case 7: return "Julho"
    case 8: return "Agosto"
    case 9: return "Setembro"
    case 10: return "Outubro"
    case 11: return "Novembro"
    case 12: return "Dezembro"
  }
}


for(item in dadosExtratoDespesas) {
  
  //Desmembra valores do Organograma por agrupamento
  numOrganograma = utilitarios.formatarCampo(mascaraOrganograma,item.despesa.organograma.numero);
  nivelOrganograma = item.despesa.organograma.nivel
  orgao = ''
  unidade = ''
  unidadeGestora = ''
  unidadeGestoraResponsavel = ''
  
  if(nivelOrganograma == 2){
    (orgao, unidade) = numOrganograma.split('\\.')
  }
  if(nivelOrganograma == 3){
    (orgao, unidade, unidadeGestora) = numOrganograma.split('\\.')
  }
  if(nivelOrganograma == 4){
    (orgao, unidade, unidadeGestora, unidadeGestoraResponsavel) = numOrganograma.split('\\.')
  }
  
  entidadeNome = item.entidade.nome;
  despesa = item.despesa.numero;
  recurso = utilitarios.formatarCampo(mascaraRecurso,item.recurso.numero);
  recursoSuperavit = item.recurso.superavitFinanceiro;
  descricaoRecurso = ((recursoSuperavit == true ? "(SF) - " : "" ) + item.recurso.descricao);
  organograma = utilitarios.formatarCampo(mascaraOrganograma,item.despesa.organograma.numero);
  descricaoOrganograma = item.despesa.organograma.descricao;
  organogramaPai = utilitarios.formatarCampo(mascaraOrganograma,item.despesa.organograma.organogramaPai.numero);
  descricaoOrganogramaPai = item.despesa.organograma.organogramaPai.descricao;
  nivelOrganograma = nivelOrganograma
  orgao = orgao
  unidade = unidade
  unidadeGestora = unidadeGestora
  unidadeGestoraResponsavel = unidadeGestoraResponsavel
  funcao = String.format("%02d",item.despesa.funcao.numero);
  descricaoFuncao = item.despesa.funcao.descricao;
  subfuncao = String.format("%03d",item.despesa.subfuncao.numero);
  descricaoSubfuncao = item.despesa.subfuncao.descricao;
  acao = getAcaoFormatada(item.despesa.acao.numero);
  descricaoAcao = item.despesa.acao.descricao;
  programa = String.format("%04d",item.despesa.programa.numero);
  descricaoPrograma = item.despesa.programa.descricao;
  dataMovimento = item.data.format("dd/MM/yyyy");
  dateMovimento = item.data;
  tipoMovimento = "";
  ordemMovimento = 0;
  historico = "";
  vlDotacao = 0.0;
  vlBloqueado = 0.0;
  vlEmpenhado = 0.0;
  saldoTotal = 0.0;
  vlLiquidado = 0.0;
  vlPago = 0.0;
  
  existeMarcador = "false"
  marcadoresDespesa = item.despesa.marcadores?:"";
  marcadoresRecurso = item.recurso.marcadores?:"";
  marcadoresEmpenho = item.recursoEmpenho.marcadores?:"";
  
  if((marcadoresDespesa == "" && p_marcadorDespesa != null) || ((marcadoresRecurso == "" && marcadoresEmpenho == "") && p_marcadorRecurso != null)){
    continue;
  }else{
    if(marcadoresDespesa != "" && p_marcadorDespesa != null){
      for(item2 in p_marcadorDespesa){
        if(marcadoresDespesa.expressao(~/$item2/).encontrouPadrao() == true){
          existeMarcador = "true"; break;
        }
      }
    }
    if((marcadoresRecurso != "" || marcadoresEmpenho != "") && p_marcadorRecurso != null){
      for(item2 in p_marcadorRecurso){
        if(marcadoresRecurso.expressao(~/$item2/).encontrouPadrao() == true || marcadoresEmpenho.expressao(~/$item2/).encontrouPadrao() == true){
          existeMarcador = "true"; break;
        }
      }
    }
    if((p_marcadorDespesa != null || p_marcadorRecurso != null) && existeMarcador == "false"){continue;}
  }

  existeLote = "false"
  lotesMarcadoresDespesa = item.despesa.lotesMarcadores?:"";
  lotesMarcadoresRecurso = item.recurso.lotesMarcadores?:"";
  lotesMarcadoresEmpenho = item.recursoEmpenho.lotesMarcadores?:"";
  
  if((lotesMarcadoresDespesa == "" && p_loteMarcadorDespesa != null) || ((lotesMarcadoresRecurso == "" && lotesMarcadoresEmpenho == "") && p_loteMarcadorRecurso != null)){
    continue;
  }else{
    if(lotesMarcadoresDespesa != "" && p_loteMarcadorDespesa != null){
      for(item2 in p_loteMarcadorDespesa){
        if(lotesMarcadoresDespesa.expressao(~/$item2/).encontrouPadrao() == true){
          existeLote = "true"; break;
        }
      }
    }
    if((lotesMarcadoresRecurso != "" || lotesMarcadoresEmpenho != "") && p_loteMarcadorRecurso != null){
      for(item2 in p_loteMarcadorRecurso){
        if(lotesMarcadoresRecurso.expressao(~/$item2/).encontrouPadrao() == true || lotesMarcadoresEmpenho.expressao(~/$item2/).encontrouPadrao() == true){
          existeLote = "true"; break;
        }
      }
    }
    if((p_loteMarcadorDespesa != null || p_loteMarcadorRecurso != null) && existeLote == "false"){continue;}
  }
  
  switch(item.tipoRegistro.key){
    case "DESPESA_INICIAL":
    tipoMovimento = "Previsão";
    ordemMovimento = 1;
    vlDotacao = item.valor;
    break;
    case "ALTERACAO_ORCAMENTARIA_DESPESA":
    tipoMovimento = "Alteração orçamentária";
    ordemMovimento = 2;
    vlDotacao = item.valor;
    listaIdsAltOrcamentaria << item.idRegistro;
    switch(item.tipoRegistroDetalhamento.key){
      case "ALTERACAO_ORCAMENTARIA_RESERVA":
      tipoMovimento = "Reserva de dotação";
      vlBloqueado = item.valor;
      vlDotacao = 0.0;
      break;
      case "ALTERACAO_ORCAMENTARIA_LIBERACAO":
      tipoMovimento = "Liberação de dotação";
      vlBloqueado = (item.valor * -1);
      vlDotacao = 0.0;
      break;
      case "ALTERACAO_ORCAMENTARIA_ORIGEM":
      vlDotacao = (item.valor * -1);
      break;
    }
    break;
    case "BLOQUEIO":
    tipoMovimento = "Bloqueio";
    ordemMovimento = 3;
    vlBloqueado = item.valor;
    listaIdsBloqueio << item.idRegistro;
    break;
    case "DESBLOQUEIO":
    tipoMovimento = "Desbloqueio";
    ordemMovimento = 4;
    vlBloqueado = (item.valor * -1);
    listaIdsDesbloqueio << item.idRegistro;
    break;
    case "EMPENHO":
    tipoMovimento = "Empenho";
    ordemMovimento = 5;
    vlEmpenhado = item.valor;
    listaIdsEmpenho << item.idRegistro;
    break;
    case "COMPLEMENTO_EMPENHO":
    tipoMovimento = "Complemento de empenho";
    ordemMovimento = 6;
    vlEmpenhado = item.valor;
    listaIdsComplEmpenho << item.idRegistro;
    break;
    case "ANULACAO_EMPENHO":
    tipoMovimento = "Anulação de empenho";
    ordemMovimento = 7;
    vlEmpenhado = (item.valor * -1);
    listaIdsAnlEmpenho << item.idRegistro;
    break;
    case "LIQUIDACAO":
    tipoMovimento = "Liquidação";
    ordemMovimento = 8;
    if(item.tipoRegistroDetalhamento.key == "LIQUIDACAO_RETENCAO"){
      vlPago = item.valor;
    }else{
      vlLiquidado = item.valor;
    }
    listaIdsLiquidacao << item.idRegistro;
    break;
    case "ANULACAO_LIQUIDACAO":
    tipoMovimento = "Anulação de liquidação";
    ordemMovimento = 9;
    if(item.tipoRegistroDetalhamento.key == "ANULACAO_LIQUIDACAO_RETENCAO"){
      vlPago = (item.valor * -1);
    }else{
      vlLiquidado = (item.valor * -1);
    }
    listaIdsAnlLiquidacao << item.idRegistro;
    break;
    case "PAGAMENTO":
    tipoMovimento = "Pagamento";
    ordemMovimento = 10;
    vlPago = item.valor;
    listaIdsPagamento << item.idRegistro;
    break;
    case "ANULACAO_PAGAMENTO":
    tipoMovimento = "Anulação de pagamento";
    ordemMovimento = 11;
    vlPago = (item.valor * -1);
    listaIdsAnlPagamento << item.idRegistro;
    break;
    default: tipoMovimento = "Não identificado"; break;
  }
  
  chave = [ id: item.id,
            idRegistro: item.idRegistro ]
  
  if(mapDados[chave]){
    
    mapDados[chave] = [ entidadeNome: entidadeNome,
                       despesa: despesa,
                       recurso: recurso,
                       descricaoRecurso: descricaoRecurso,
                       organograma: organograma,
                       descricaoOrganograma: descricaoOrganograma,
                       organogramaPai : organogramaPai,
                       orgao: orgao,
                       unidade: unidade,
                       unidadeGestora: unidadeGestora,
                       unidadeGestoraResponsavel: unidadeGestoraResponsavel,
                       descricaoOrganogramaPai: descricaoOrganogramaPai,
                       funcao: funcao,
                       descricaoFuncao: descricaoFuncao,
                       subfuncao: subfuncao,
                       descricaoSubfuncao: descricaoSubfuncao,
                       acao: acao,
                       descricaoAcao: descricaoAcao,
                       programa: programa,
                       descricaoPrograma: descricaoPrograma,
                       dataMovimento: dataMovimento,
                       dateMovimento: dateMovimento,
                       tipoMovimento: tipoMovimento,
                       ordemMovimento: ordemMovimento,
                       tipoRegistroDetalhamento: item.tipoRegistroDetalhamento.key,
                       historico: historico,
                       vlDotacao: vlDotacao,
                       vlBloqueado: vlBloqueado,
                       vlEmpenhado: vlEmpenhado,
                       saldoTotal: saldoTotal,
                       vlLiquidado: vlLiquidado,
                       vlPago: vlPago,
                       estadoCadastro: item.tipoRegistro.key in ["DESPESA_INICIAL","ALTERACAO_ORCAMENTARIA_DESPESA","COMPLEMENTO_EMPENHO","ANULACAO_PAGAMENTO"] ? "PRONTO" : false ,
                       despesaId: item.despesa.id
                      ];
    
  }else{
    mapDados[chave] = [ entidadeNome: entidadeNome,
                       despesa: despesa,
                       recurso: recurso,
                       descricaoRecurso: descricaoRecurso,
                       organograma: organograma,
                       descricaoOrganograma: descricaoOrganograma,
                       organogramaPai : organogramaPai,
                       orgao: orgao,
                       unidade: unidade,
                       unidadeGestora: unidadeGestora,
                       unidadeGestoraResponsavel: unidadeGestoraResponsavel,
                       descricaoOrganogramaPai: descricaoOrganogramaPai,
                       funcao: funcao,
                       descricaoFuncao: descricaoFuncao,
                       subfuncao: subfuncao,
                       descricaoSubfuncao: descricaoSubfuncao,
                       acao: acao,
                       descricaoAcao: descricaoAcao,
                       programa: programa,
                       descricaoPrograma: descricaoPrograma,
                       dataMovimento: dataMovimento,
                       dateMovimento: dateMovimento,
                       tipoMovimento: tipoMovimento,
                       ordemMovimento: ordemMovimento,
                       tipoRegistroDetalhamento: item.tipoRegistroDetalhamento.key,
                       historico: historico,
                       vlDotacao: vlDotacao,
                       vlBloqueado: vlBloqueado,
                       vlEmpenhado: vlEmpenhado,
                       saldoTotal: saldoTotal,
                       vlLiquidado: vlLiquidado,
                       vlPago: vlPago,
                       estadoCadastro: item.tipoRegistro.key in ["DESPESA_INICIAL","ALTERACAO_ORCAMENTARIA_DESPESA","COMPLEMENTO_EMPENHO","ANULACAO_PAGAMENTO"] ? "PRONTO" : false ,
                       despesaId: item.despesa.id
                    ];
  }
  
  idsDespesas << despesa
  idsRecursos << "'"+item.recurso.numero+"'"
  
} // Fim fonteExtratoDespesas

// Iniciar com 'XXXX-01-01'
mapa = [:];
vlBloqueado2 = 0.0;
vlEmpenhado2 = 0.0;
vlDotacao2 = 0.0;
vlDotacaoTotal2 = 0.0;
vlBloqueadoTotal2 = 0.0;
vlEmpenhadoTotal2 = 0.0;
dataMov = "";
if(p_dataInicial == null){
  p_dataInicial = p_exercicio+"-01-01"
}
dataValida = parametros.p_dataInicial?.valor?.format("MM-dd")?: "";
criterioExtratoDespesas2 = "";
if(dataValida != "01-01" && dataValida != ""){
  dataMov = parametros.p_dataInicial.valor.format("yyyy") + "-01-01"
  if(p_dataInicial && p_dataFinal){
    criterioExtratoDespesas2 = criterioExtratoDespesas.replaceAll(">= "+p_dataInicial, ">= "+dataMov)//.replaceAll("<= "+p_dataFinal,"<= "+p_dataInicial)
  } else {
    criterioExtratoDespesas2 = criterioExtratoDespesas.replaceAll(">= "+p_dataInicial, ">= "+dataMov)
  }
  
  if(idsDespesas != [] && !p_numeroDespesa){
    idsDespesas = ("" + idsDespesas.unique()).expressao(~/[\[\]]/).substituirPor(""); 
    criterioExtratoDespesas2 += " and despesa.numero in ($idsDespesas)"
  }
  if(idsRecursos != [] && !p_recurso){
    idsRecursos = ("" + idsRecursos.unique()).expressao(~/[\[\]]/).substituirPor(""); 
    criterioExtratoDespesas2 += " and recurso.numero in ($idsRecursos)"
  }
  
  dadosExtratoDespesas2 = fonteExtratoDespesas.busca(campos: camposExtratoDespesas,
                                                     criterio: criterioExtratoDespesas2,
                                                     ordenacao: ordenacaoExtratoDespesas)
  
  mapa = [:]
  
  dadosExtratoDespesas2.groupBy{ i -> i.despesa.numero + utilitarios.formatarCampo(mascaraRecurso,i.recurso.numero) }.collect{
    vlBloqueado2 = 0.0;
    vlEmpenhado2 = 0.0;
    vlDotacao2 = 0.0;
    
    it.value.each{ item ->
      switch(item.tipoRegistro.key){
        case "DESPESA_INICIAL":
        vlDotacao2 += item.valor;
        vlDotacaoTotal2 += item.valor;
        break;
        case "ALTERACAO_ORCAMENTARIA_DESPESA":
        vlDotacao2 += item.valor;
        vlDotacaoTotal2 += item.valor;
        switch(item.tipoRegistroDetalhamento.key){
          case "ALTERACAO_ORCAMENTARIA_RESERVA":
          vlBloqueado2 += item.valor;
          vlBloqueadoTotal2 += item.valor;
          vlDotacao2 = 0.0;
          vlDotacaoTotal2 = 0.0;
          break;
          case "ALTERACAO_ORCAMENTARIA_LIBERACAO":
          vlBloqueado2 += (item.valor * -1);
          vlBloqueadoTotal2 += (item.valor * -1);
          vlDotacao2 = 0.0;
          vlDotacaoTotal2 = 0.0;
          break;
          case "ALTERACAO_ORCAMENTARIA_ORIGEM":
          vlDotacao2 += (item.valor * -1);
          vlDotacaoTotal2 += (item.valor * -1);
          break;
        }
        break;
        case "BLOQUEIO":
        vlBloqueado2 += item.valor;
        vlBloqueadoTotal2 += item.valor;
        break;
        case "DESBLOQUEIO":
        vlBloqueado2 += (item.valor * -1);
        vlBloqueadoTotal2 += (item.valor * -1);
        break;
        case "EMPENHO":
        vlEmpenhado2 += item.valor;
        vlEmpenhadoTotal2 += item.valor;
        break;
        case "COMPLEMENTO_EMPENHO":
        vlEmpenhado2 += item.valor;
        vlEmpenhadoTotal2 += item.valor;
        break;
        case "ANULACAO_EMPENHO":
        vlEmpenhado2 += (item.valor * -1);
        vlEmpenhadoTotal2 += (item.valor * -1);
        break;
      }
    }
    
    mapa[it.key] = [
      vlBloqueado2: vlBloqueado2,
      vlEmpenhado2: vlEmpenhado2,
      vlDotacao2: vlDotacao2,
      estadoCadastro: false
    ]
    
  }
}

// ELIMINANDO DUPLICIDADES NA LISTA PARA BUSCA NOS CADASTROS
listaIdsBloqueio = listaIdsBloqueio.unique();
listaIdsEmpenho = listaIdsEmpenho.unique();
listaIdsLiquidacao = listaIdsLiquidacao.unique();
listaIdsPagamento = listaIdsPagamento.unique();
listaIdsDesbloqueio = listaIdsDesbloqueio.unique();
listaIdsAnlEmpenho = listaIdsAnlEmpenho.unique();
listaIdsAnlLiquidacao = listaIdsAnlLiquidacao.unique();
listaIdsAnlPagamento = listaIdsAnlPagamento.unique();
listaIdsAltOrcamentaria = listaIdsAltOrcamentaria.unique();
listaIdsComplEmpenho = listaIdsComplEmpenho.unique();


// INICIO DA BUSCA NAS FONTES CADASTRAIS, PARA COMPOSICAO DO HISTÓRICO

// FAZ A BUSCA DOS BLOQUEIOS
if(listaIdsBloqueio.size() > 0){
  for(ids in listaIdsBloqueio.collate(500)){
    idsBloqueio = ids.join(",");
    fonteBloqueios = Dados.contabilidade.v1.bloqueios;
    camposBloqueios = "id, finalidade, estadoCadastro.estado"
    criterioBloqueios = "entidade.id in ($p_entidadeId) and id in ($idsBloqueio)"
    if(p_statusMigracao != null) { criterioBloqueios += " and estadoCadastro.estado = '$p_statusMigracao'"}
    
    dadosBloqueios = fonteBloqueios.busca(campos: camposBloqueios,
                                          criterio: criterioBloqueios)
    
    for(itemBloqueios in dadosBloqueios){
      
      idRegistro = itemBloqueios.id;
      
      historico = itemBloqueios.finalidade.expressao(~/\s/).substituirPor(" ");
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        chave = map.key

        mapDados[chave] << [
          historico: historico,
          estadoCadastro: itemBloqueios.estadoCadastro.estado.value
        ]
        
      }
    }
  }
}

// FAZ A BUSCA DOS EMPENHOS
if(listaIdsEmpenho.size() > 0){
  
  for(ids in listaIdsEmpenho.collate(500)){
    
    idsEmpenho = ids.join(",");
    
    fonteEmpenhos = Dados.contabilidade.v1.empenhos;
    camposEmpenhos = "id, numeroCadastro.numero, especificacao, estadoCadastro.estado"
    criterioEmpenhos = "entidade.id in ($p_entidadeId) and id in ($idsEmpenho)"
    if(p_statusMigracao != null) { criterioEmpenhos += " and estadoCadastro.estado = '$p_statusMigracao'"}

    dadosEmpenhos = fonteEmpenhos.busca(campos: camposEmpenhos,
                                        criterio: criterioEmpenhos)
    
    for(itemEmpenho in dadosEmpenhos){
      
      idRegistro = itemEmpenho.id;
      numeroEmpenho = itemEmpenho.numeroCadastro.numero;
      
      historico = "Emissão do empenho de nº $numeroEmpenho: $itemEmpenho.especificacao";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
        
        chave = map.key
        
        mapDados[chave] << [
          historico: historico,
          estadoCadastro: itemEmpenho.estadoCadastro.estado.value
        ]
        
      }
    }
  }
}

// FAZ A BUSCA DAS LIQUIDACOES
if(listaIdsLiquidacao.size() > 0){
  
  for(ids in listaIdsLiquidacao.collate(500)){
    
    idsLiquidacao = ids.join(",");
    
    fonteLiquidacoes = Dados.contabilidade.v1.liquidacoesEmpenhos;
    camposLiquidacoes = "id, numeroCadastro.numero, empenho.id, empenho.numeroCadastro.numero, especificacao, estadoCadastro.estado"
    criterioLiquidacoes = "entidade.id in ($p_entidadeId) and id in ($idsLiquidacao)"
    if(p_statusMigracao != null) { criterioLiquidacoes += " and estadoCadastro.estado = '$p_statusMigracao'"}
    
    dadosLiquidacoes = fonteLiquidacoes.busca(campos: camposLiquidacoes,
                                              criterio: criterioLiquidacoes)
    
    for(itemLiquidacoes in dadosLiquidacoes){
      
      idRegistro = itemLiquidacoes.id;
      numeroLiquidacao = itemLiquidacoes.numeroCadastro.numero;
      numeroEmpenho = itemLiquidacoes.empenho.numeroCadastro.numero;
      
      historicoL = "Liquidação nº $numeroLiquidacao do empenho de nº $numeroEmpenho: $itemLiquidacoes.especificacao";
      historicoR = "Retenção da liquidação nº $numeroLiquidacao do empenho de nº $numeroEmpenho";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
        
        chave = map.key
        historico = (map.value.tipoRegistroDetalhamento == "LIQUIDACAO" ? historicoL : historicoR);
        
        mapDados[chave] << [
          historico: historico,
          estadoCadastro: itemLiquidacoes.estadoCadastro.estado.value
        ]
        
      }
    }
  }
}

// FAZ A BUSCA DOS PAGAMENTOS
if(listaIdsPagamento.size() > 0){
  
  for(ids in listaIdsPagamento.collate(500)){
    
    idsPagamento = ids.join(",");
    
    fontePagamentos = Dados.contabilidade.v1.pagamentosEmpenhos;
    camposPagamentos = "id, numeroCadastro.numero, empenho.id, empenho.numeroCadastro.numero, estadoCadastro.estado"
    criterioPagamentos = "entidade.id in ($p_entidadeId) and id in ($idsPagamento)"
    if(p_statusMigracao != null) { criterioPagamentos += " and estadoCadastro.estado = '$p_statusMigracao'"}
    
    dadosPagamentos = fontePagamentos.busca(campos: camposPagamentos,
                                            criterio: criterioPagamentos)
    
    for(itemPagamentos in dadosPagamentos){
      
      idRegistro = itemPagamentos.id;
      numeroPagamento = itemPagamentos.numeroCadastro.numero;
      numeroEmpenho = itemPagamentos.empenho.numeroCadastro.numero;
      
      historicoP = "Baixa do pagamento nº $numeroPagamento do empenho de nº $numeroEmpenho";
      historicoR = "Retenção do pagamento nº $numeroPagamento do empenho de nº $numeroEmpenho";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
        
        chave = map.key
        historico = (map.value.tipoRegistroDetalhamento == "PAGAMENTO_BAIXA" ? historicoP : historicoR);
        
        mapDados[chave] << [
          historico: historico,
          estadoCadastro: itemPagamentos.estadoCadastro.estado.value
        ]
        
      }
    }
  }
}

// FAZ A BUSCA DOS DESBLOQUEIOS
if(listaIdsDesbloqueio.size() > 0){
  
  for(ids in listaIdsDesbloqueio.collate(500)){
    
    idsDesbloqueio = ids.join(",");
    
    fonteDesbloqueios = Dados.contabilidade.v1.desbloqueios;
    camposDesbloqueios = "id, finalidade, estadoCadastro.estado";
    criterioDesbloqueios = "entidade.id in ($p_entidadeId) and id in ($idsDesbloqueio)"
    if(p_statusMigracao != null) { criterioDesbloqueios += " and estadoCadastro.estado = '$p_statusMigracao'"}
    
    dadosDesbloqueios = fonteDesbloqueios.busca(campos: camposDesbloqueios,
                                                criterio: criterioDesbloqueios)
    
    for (itemDesbloqueios in dadosDesbloqueios){
      
      idRegistro = itemDesbloqueios.id;
      historico = itemDesbloqueios.finalidade.expressao(~/\s/).substituirPor(" ");
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){    

        chave = map.key
        
        mapDados[chave] << [
          historico: historico,
          estadoCadastro: itemDesbloqueios.estadoCadastro.estado.value
        ]
        
      }
    }
  }
}

// FAZ A BUSCA DAS ANULAÇÕES DE EMPENHO
if(listaIdsAnlEmpenho.size() > 0){
  
  for(ids in listaIdsAnlEmpenho.collate(500)){
    
    idsAnlEmpenho = ids.join(",");
    
    fonteAnlEmpenhos = Dados.contabilidade.v1.anulacoes.empenhos;
    camposAnlEmpenhos = "id, numeroCadastro.numero, empenho.id, empenho.numeroCadastro.numero, anulacao.motivo, estadoCadastro.estado"
    criterioAnlEmpenhos = "anulacao.entidade.id in ($p_entidadeId) and id in ($idsAnlEmpenho)"
    if(p_statusMigracao != null) { criterioAnlEmpenhos += " and estadoCadastro.estado = '$p_statusMigracao'"}
    
    dadosAnlEmpenhos = fonteAnlEmpenhos.busca(campos: camposAnlEmpenhos,
                                              criterio: criterioAnlEmpenhos)
    
    for(itemAnlEmpenho in dadosAnlEmpenhos){
      
      idRegistro = itemAnlEmpenho.id;
      numeroAnulacao = itemAnlEmpenho.numeroCadastro.numero;
      numeroEmpenho = itemAnlEmpenho.empenho.numeroCadastro.numero;
      
      historico = "Anulação nº $numeroAnulacao do empenho de nº $numeroEmpenho: $itemAnlEmpenho.anulacao.motivo";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
        
        chave = map.key
        
        mapDados[chave] << [
          historico: historico,
          estadoCadastro: itemAnlEmpenho.estadoCadastro.estado.value
        ]
        
      }
    }
  }
}

// FAZ A BUSCA DAS ANULAÇÕES DE LIQUIDACAO
if(listaIdsAnlLiquidacao.size() > 0){
  
  for(ids in listaIdsAnlLiquidacao.collate(500)){
    
    idsAnlLiquidacao = ids.join(",");
    
    fonteAnlLiquidacoes = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
    camposAnlLiquidacoes = "id, numeroCadastro.numero, liquidacao.empenho.id, liquidacao.empenho.numeroCadastro.numero, anulacao.motivo, estadoCadastro.estado"
    criterioAnlLiquidacoes = "anulacao.entidade.id in ($p_entidadeId) and id in ($idsAnlLiquidacao)"
    if(p_statusMigracao != null) { criterioAnlLiquidacoes += " and estadoCadastro.estado = '$p_statusMigracao'"}
    
    dadosAnlLiquidacoes = fonteAnlLiquidacoes.busca(campos: camposAnlLiquidacoes,
                                                    criterio: criterioAnlLiquidacoes)
    
    for(itemAnlLiquidacoes in dadosAnlLiquidacoes){
      
      idRegistro = itemAnlLiquidacoes.id;
      numeroAnulacao = itemAnlLiquidacoes.numeroCadastro.numero;
      numeroEmpenho = itemAnlLiquidacoes.liquidacao.empenho.numeroCadastro.numero;
      
      historicoAL = "Anulação de liquidação nº $numeroAnulacao do empenho de nº $numeroEmpenho: $itemAnlLiquidacoes.anulacao.motivo";
      historicoAR = "Retenção da anulação de liquidação nº $numeroAnulacao do empenho de nº $numeroEmpenho";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
        
        chave = map.key
        historico = (map.value.tipoRegistroDetalhamento == "ANULACAO_LIQUIDACAO" ? historicoAL : historicoAR);
        
        mapDados[chave] << [
          historico: historico,
          estadoCadastro: itemAnlLiquidacoes.estadoCadastro.estado.value
        ]
        
      }
    }
  }
}

// FAZ A BUSCA DAS ANULAÇÕES DE PAGAMENTO
if(listaIdsAnlPagamento.size() > 0 && (p_statusMigracao == null || p_statusMigracao == "PRONTO")){
  
  for(ids in listaIdsAnlPagamento.collate(500)){
    
    idsAnlPagamento = ids.join(",");
    
    fonteAnlPagamentos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
    camposAnlPagamentos = "id, numeroCadastro.numero, pagamento.empenho.id, pagamento.empenho.numeroCadastro.numero, anulacao.motivo"
    criterioAnlPagamentos = "anulacao.entidade.id in ($p_entidadeId) and anulacao.id in ($idsAnlPagamento)"
    
    dadosAnlPagamentos = fonteAnlPagamentos.busca(campos: camposAnlPagamentos,
                                                  criterio: criterioAnlPagamentos)
    
    for(itemAnlPagamentos in dadosAnlPagamentos){
      
      idRegistro = itemAnlPagamentos.id;
      numeroAnulacao = itemAnlPagamentos.numeroCadastro.numero;
      numeroEmpenho = itemAnlPagamentos.pagamento.empenho.numeroCadastro.numero;
      
      historicoAP = "Anulação de pagamento nº $numeroAnulacao do empenho de nº $numeroEmpenho: $itemAnlPagamentos.anulacao.motivo";
      historicoAR = "Retenção da anulação de pagamento nº $numeroAnulacao do empenho de nº $numeroEmpenho";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
        
        chave = map.key 
        historico = (map.value.tipoRegistroDetalhamento == "ANULACAO_PAGAMENTO_BAIXA" ? historicoAP : historicoAR);
        
        mapDados[chave] << [
          historico: historico
        ]
        
      }
    }
  }
}

// FAZ A BUSCA DAS ALTERAÇÕES ORÇAMENTÁRIAS
if(listaIdsAltOrcamentaria.size() > 0 && (p_statusMigracao == null || p_statusMigracao == "PRONTO")){
  
  println "Processando ${listaIdsAltOrcamentaria.size()} alterações orçamentárias..."
  
  for(ids in listaIdsAltOrcamentaria.collate(100)){
    
    idsAltOrcamentaria = ids.join(",");
    
    fonteCreditoPropOrcam = Dados.contabilidade.v1.creditoPropostaOrcamentaria;
    camposCreditoPropOrcam = "id,creditoOrcamentario.valor,creditoOrcamentario.motivo,creditoOrcamentario.despesa(id,numero,acao(finalidade)),creditoOrcamentario.solicitacaoDespesa.finalidade, propostaOrcamentaria.id, creditoOrcamentario(id,finalidade), propostaOrcamentaria.atoAbertura(id,numero,anoCriacao),"
    camposCreditoPropOrcam += " propostaOrcamentaria.atoAbertura.tipo(id,descricao)"
    
    criterioCreditoPropOrcam = "propostaOrcamentaria.id in ($idsAltOrcamentaria)"
    
    dadosCreditoPropOrcam = fonteCreditoPropOrcam.busca(campos: camposCreditoPropOrcam, 
                                                        criterio: criterioCreditoPropOrcam).collect{it}
    def lCreditos = dadosCreditoPropOrcam.collect{it.creditoOrcamentario.id}.toSet()                                         
    def gbCreditos = Dados.contabilidade.v1.creditosOrcamentarios.busca(
          campos: "id,finalidade", criterio: "id in (${lCreditos.join(',')})")
          .groupBy{it.id}
          .collectEntries{[(it.key): it.value[0].finalidade.expressao(~/\s/).substituirPor(" ")]}
    for(itemCreditoPropOrcam in dadosCreditoPropOrcam){
      
      idRegistro = itemCreditoPropOrcam.propostaOrcamentaria.id;
      atoAlteracao = itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.tipo.descricao + " " + itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.numero + "/" + itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.anoCriacao
      finalidade = itemCreditoPropOrcam.creditoOrcamentario.finalidade.expressao(~/\s/).substituirPor(" ");

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro /*&& it.value.historico == ""*/ }){
        chave = map.key
        
        historico = (map.value.tipoRegistroDetalhamento == "ALTERACAO_ORCAMENTARIA_RESERVA" ? finalidade : (atoAlteracao + ": " + finalidade));
        if(map.value.despesaId != itemCreditoPropOrcam.creditoOrcamentario.despesa.id && map.value.historico != ""){
          continue
        }
        historico = (atoAlteracao + ": " + gbCreditos[itemCreditoPropOrcam.creditoOrcamentario.id])
        mapDados[chave] << [
          historico: historico      
        ]
        
      }
    }
  }
}

// FAZ A BUSCA DOS COMPLEMENTOS DE EMPENHOS
if(listaIdsComplEmpenho.size() > 0 && (p_statusMigracao == null || p_statusMigracao == "PRONTO")){
  
  println "Processando ${listaIdsComplEmpenho.size()} complementos de empenho..."
  
  for(ids in listaIdsComplEmpenho.collate(100)){
    
    idsComplEmpenho = ids.join(",");
    
    fonteComplEmpenhos = Dados.contabilidade.v1.complementosEmpenhos;
    camposComplEmpenhos = "id, numeroCadastro.numero, empenho.numeroCadastro.numero, motivo"
    criterioComplEmpenhos = "entidade.id in ($p_entidadeId) and id in ($idsComplEmpenho)"
    
    dadosComplEmpenhos = fonteComplEmpenhos.busca(campos: camposComplEmpenhos,
                                                  criterio: criterioComplEmpenhos)
    
    for(itemComplEmpenho in dadosComplEmpenhos){
      
      idRegistro = itemComplEmpenho.id;
      numeroComplemento = itemComplEmpenho.numeroCadastro.numero;
      numeroEmpenho = itemComplEmpenho.empenho.numeroCadastro.numero;
      
      historico = "Complemento nº $numeroComplemento do empenho de nº $numeroEmpenho: $itemComplEmpenho.motivo";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){         
        chave = map.key
        
        mapDados[chave] << [
          historico: historico
        ]
        
      }
    }
  }
}

// FIM DA BUSCA NAS FONTES CADASTRAIS, PARA COMPOSICAO DO HISTÓRICO

if(p_statusMigracao != null){
  mapDados = mapDados.findAll{it.value.estadoCadastro == p_statusMigracao}
}

// GERA O AGRUPAMENTO, CONFORME SELECAO DO USUÁRIO
def newListDatabase = []
for(ln in mapDados.values()){
  linha = setAgrupamentos(p_agrupar,ln)
  linha += ln
  newListDatabase << linha
}

agrupar_data = "nao"
if(p_agrupar.contains("DATA")){
  agrupar_data = "sim"
}

listaDados = []
for(it in newListDatabase){
  listaDados << [ 
    grupo1: it.grupo1,
    descGrupo1: it.descGrupo1,
    agrupador1: it.agrupador1,
    grupo2: it.grupo2,
    descGrupo2: it.descGrupo2,
    agrupador2: it.agrupador2,
    grupo3: it.grupo3,
    descGrupo3: it.descGrupo3,
    agrupador3: it.agrupador3,
    grupo4: it.grupo4,
    descGrupo4: it.descGrupo4,
    agrupador4: it.agrupador4,
    grupo5: it.grupo5,
    descGrupo5: it.descGrupo5,
    agrupador5: it.agrupador5,
    grupo6: it.grupo6,
    descGrupo6: it.descGrupo6,
    agrupador6: it.agrupador6,
    grupo7: it.grupo7,
    descGrupo7: it.descGrupo7,
    agrupador7: it.agrupador7,
    grupo8: it.grupo8,
    descGrupo8: it.descGrupo8,
    agrupador8: it.agrupador8,
    despesa: it.despesa,
    entidadeNome: it.entidadeNome,
    recurso: it.recurso,
    descricaoRecurso: it.descricaoRecurso,
    organograma: it.organograma,
    descricaoOrganograma: it.descricaoOrganograma,
    organogramaPai: it.organogramaPai,
    descricaoOrganogramaPai: it.descricaoOrganogramaPai,
    funcao: it.funcao,
    descricaoFuncao: it.descricaoFuncao,
    subfuncao: it.subfuncao,
    descricaoSubfuncao: it.descricaoSubfuncao,
    acao: it.acao,
    descricaoAcao: it.descricaoAcao,
    programa: it.programa,
    descricaoPrograma: it.descricaoPrograma,
    p_dataInicial: p_dataInicial,
    dataMovimento: it.dataMovimento,
    dateMovimento: it.dateMovimento,
    tipoMovimento: it.tipoMovimento,
    ordemMovimento: it.ordemMovimento,
    tipoRegistroDetalhamento: it.tipoRegistroDetalhamento,
    historico: it?.historico?:"Cadastro não gerou histórico",
    saldoTotal: vlDotacaoTotal2 - (Numeros.absoluto(vlBloqueadoTotal2) + Numeros.absoluto(vlEmpenhadoTotal2)),
    vlDotacao2: mapa[it.despesa+it.recurso]?.vlDotacao2?:0.0,
    vlBloqueado2: mapa[it.despesa+it.recurso]?.vlBloqueado2?:0.0,
    vlEmpenhado2: mapa[it.despesa+it.recurso]?.vlEmpenhado2?:0.0,
    vlDotacao: it.vlDotacao,
    vlBloqueado: it.vlBloqueado,
    vlEmpenhado: it.vlEmpenhado,
    vlLiquidado: it.vlLiquidado,
    vlPago: it.vlPago,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao,
    agrupar_data: agrupar_data
  ];
}

listaDados.each{ i ->
  fonte.inserirLinha(i)
}

retornar fonte;
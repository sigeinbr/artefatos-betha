utilitarios = importar "utilitarios_contabil_cloud";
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
    agrupador4: null
  ]
  
  getValor = { a, b ->
    log = []
    switch(a){
      case "EMP": log = [ numero: b.empenho, descricao: ("Empenho nº "), agrupador: "Empenho" ]; break;
      case "ORG": log = [ numero: b.organograma, descricao: (" - " + b.descricaoOrganograma), agrupador: "Organograma" ]; break;
      case "SUB": log = [ numero: b.subfuncao, descricao: (" - " + b.descricaoSubfuncao), agrupador: "Subfunção" ]; break;
      case "REC": log = [ numero: b.recurso, descricao: (" - " + b.descricaoRecurso), agrupador: "Recurso" ]; break;
      case "DESP": log = [ numero: b.numeroDespesa, descricao: ("Despesa nº "), agrupador: "Despesa" ]; break;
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

esquema = [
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
  nomeFuncionario: Esquema.caracter,
  cpfFuncionario: Esquema.caracter,
  numeroDespesa: Esquema.caracter,
  naturezaDespesa: Esquema.caracter,
  organograma: Esquema.caracter,
  programa: Esquema.caracter,
  acao: Esquema.caracter,
  subfuncao: Esquema.caracter,
  empenho: Esquema.caracter,
  valorEmpenho: Esquema.numero,
  valorFuncionario: Esquema.numero,
  valorRetencao: Esquema.numero,
  recurso: Esquema.caracter,
  descricaoRecurso: Esquema.caracter,
  exercicio: Esquema.caracter,
  competencia: Esquema.caracter,
  status: Esquema.caracter,
  listaRetencoes: Esquema.lista(Esquema.objeto([
    descricao: Esquema.caracter,
    documento: Esquema.caracter,
    valor: Esquema.numero ])),
  listaRetencoesTotal: Esquema.lista(Esquema.objeto([
    descricao: Esquema.caracter,
    documento: Esquema.caracter,
    valor: Esquema.numero ])),
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter ])),
  siaficIdentificacao: Esquema.caracter
];


fonte = Dados.dinamico.v2.novo(esquema);  

p_exercicio   = parametros.p_exercicio?.valor?:nulo;
p_competencia = (parametros.p_competencia?.selecionado?.valor?:nulo); 
p_consolidado = parametros.p_consolidado?.selecionado?.valor?:nulo;
p_entidade    = parametros.p_entidade?.valor?:nulo;
p_agrupar     = parametros.p_agrupar?.valor?:nulo;
p_despesa     = parametros.p_despesa?.valor?:nulo;
p_natureza    = parametros.p_natureza?.valor?:nulo;
p_organograma = parametros.p_organograma.selecionados?.valor?:nulo;
p_acao        = parametros.p_acao?.selecionados?.valor?:nulo;
// p_funcao      = parametros.p_funcao?.selecionado?.valor?:nulo;
p_subfuncao   = parametros.p_subfuncao.selecionados?.valor?:nulo;
p_programa    = (parametros.p_programa.selecionados?.valor?:[]).collect{Integer.valueOf(it)};
  p_funcionario = parametros.p_funcionario.selecionados?.valor?:nulo;
p_empenho     = parametros.p_empenho?.selecionados?.valor?:nulo;
p_recurso     = parametros.p_recurso?.selecionados?.valor?:nulo;
p_assinatura  = parametros.p_assinatura?.selecionado?.valor?:nulo;
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null;
p_nivelAcao = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null;
p_conteudo_acao = parametros?.p_conteudo_acao?.selecionados?.valor?:[];
  p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[];
    p_status = parametros.p_status.selecionado.valor;
p_detalharRetencoes = parametros.p_detalharRetencoes.selecionado.valor;

// ORGANOGRAMAS
if(p_conteudo_organograma.size() > 0 && p_nivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(p_organograma != null && p_conteudo_organograma.size() > 0){ 
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}

def filtroListOrg = [];
def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configOrganograma(id)",criterio : "exercicio.ano = $p_exercicio", primeiro : true)?.configOrganograma?.id?:null
def niveisOrganogramas = []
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
if(p_conteudo_acao.size() > 0 && p_nivelAcao == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do ação, é necessário selecionar um nível!")
}
if(p_acao != null && p_conteudo_acao.size() > 0){
  suspender("\n[ERRO] - Não podemos aplicar o filtro por ação e por conteúdo do nível de um ação ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}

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
mapFormatacaoAcoes = [:];

mapFormatacaoAcoes = fonteAcoes.busca(criterio: "ppa.quadrienio.inicio <= $p_exercicio and ppa.quadrienio.fim >= $p_exercicio", campos: "numero, numeroFormatado").collectEntries {[it.numero, it.numeroFormatado]}

def getAcaoFormatada(numeroAcao){
  numeroFormatado = '';
  numeroFormatado = mapFormatacaoAcoes[numeroAcao];
  retornar numeroFormatado;
}

dataFinal = utilitarios.ultimoDiaMes(p_competencia,p_exercicio).formatar('yyyy-MM-dd');

if(p_agrupar){ p_agrupar = p_agrupar.split(",") };
  
  //configurações cloud
  configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

//ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: p_assinatura, entidade: (p_consolidado == "S" || (p_consolidado == "N" && p_entidade == "")) ? contextoExecucao.idEntidade : p_entidade);
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(p_assinatura)


//Entidades
def fonteEntidades = Dados.suite.licenciamento.v1.entidades
def camposEntidades = "id"
def criterioEntidades = "";

if(p_consolidado == "N" && p_entidade != nulo){
  criterioEntidades = "id in ($p_entidade)";
}else{
  criterioEntidades = "id > 0 ";  
}

def dadosEntidade = fonteEntidades.busca(campos:camposEntidades, 
                                         criterio: criterioEntidades)

listaEntidade = [];
for(e in dadosEntidade){
  listaEntidade << e.id;
}

mapDados = [:];
listaEmpenhos = [];

fonteFuncionarioEmpenhoContabil = Dados.contabilidade.v1.funcionarioEmpenhoContabil;

camposFuncionarioEmpenhoContabil = "empenho(id, exercicio(ano), entidade(id), valor, despesa(id, organograma(id, numero, descricao, nivel), programa(id, numero, descricao), acao(id, numero, descricao), funcao(numero),";
camposFuncionarioEmpenhoContabil += "subfuncao(id, numero, descricao), natureza(numero, descricao, nivel), numero),natureza(id, numero, descricao, nivel), recursoVinculoDetalhamento(recurso(id, numero, descricao)), recursoVinculo(recurso(id, numero, descricao)),";
camposFuncionarioEmpenhoContabil += "data, especificacao, numero, tipo, valor), funcionario(id, matricula, cpf, nome), valor";

filtroFuncionarioEmpenhoContabil = "empenho.entidade.id in (${listaEntidade.join(',')}) and empenho.estadoCadastro.prontoOuEmConversao = true";
filtroFuncionarioEmpenhoContabil += " and empenho.exercicio.ano = $p_exercicio and empenho.data >= $p_exercicio-$p_competencia-01 and empenho.data <= $dataFinal";

if(p_despesa){
  p_despesa = ("" + p_despesa).expressao(~/[\[\]\"]/).substituirPor("");
  filtroFuncionarioEmpenhoContabil += " and empenho.despesa.numero in ($p_despesa)" 
}

if(p_organograma){
  filtroFuncionarioEmpenhoContabil += " and empenho.despesa.organograma.id in (${p_organograma.join(',')})";
}

if(p_conteudo_organograma.size() > 0) {
  filtroFuncionarioEmpenhoContabil += " and (${filtroListOrg.collect{"empenho.despesa.organograma.${it}"}.join(' or ')})";
}

if(p_subfuncao){
  filtroFuncionarioEmpenhoContabil += " and empenho.despesa.subfuncao.id in (${p_subfuncao.join(',')})";
}

if(p_funcionario){
  filtroFuncionarioEmpenhoContabil += " and funcionario.id in (${p_funcionario.join(',')})";
}

if(p_empenho){
  empenhosLote = utilitarios.numeracaoDocumentosLotesEmp(p_empenho);
  filtroFuncionarioEmpenhoContabil += " and $empenhosLote";
}

if(p_recurso){
  filtroFuncionarioEmpenhoContabil += " and empenho.recursoVinculo.recurso.numero in ('${p_recurso.join("', '")}')";
}

imprimir 'filtroFuncionarioEmpenhoContabil: ' + filtroFuncionarioEmpenhoContabil

dadosFuncionarioEmpenhoContabil = fonteFuncionarioEmpenhoContabil.lista(criterio: filtroFuncionarioEmpenhoContabil, campos: camposFuncionarioEmpenhoContabil, ordenacao: "funcionario.nome asc").collect{ it }

if(p_natureza){
  idsEmpenhosFuncionarios = dadosFuncionarioEmpenhoContabil.empenho.id.toSet()
  
  fonteEmpenhos = Dados.contabilidade.v1.empenhos;
  
  idsEmpenhosFuncionarios.collate(100).each{ idEmp ->
    
    criterioEmpenho = "id in (${idEmp.join(', ')})"
    
    if(p_natureza) {
      natureza = p_natureza.replace("?", "_").split(",");
      criterioEmpenho += " and (";
      index = 0
      for(item in natureza) {
        if(index == 0){
          criterioEmpenho += "despesa.natureza.numero like '$item%' or natureza.numero like '$item%'";
        } else {
          criterioEmpenho +=" or despesa.natureza.numero like '$item%' or natureza.numero like '$item%'";
        }
        index++;
      }
      criterioEmpenho += ")";
    }
    
    idsEmpenhosNatureza = fonteEmpenhos.busca(campos: "id", criterio: criterioEmpenho).collect{ it.id }
  }
  
  dadosFuncionarioEmpenhoContabil = dadosFuncionarioEmpenhoContabil.findAll{it.empenho.id in idsEmpenhosNatureza}
}

if(dadosFuncionarioEmpenhoContabil){
  
  for (itemFuncionarioEmpenhoContabil in dadosFuncionarioEmpenhoContabil) {
    
    if(p_programa.size() > 0 && ((itemFuncionarioEmpenhoContabil.empenho.despesa.programa.numero in p_programa) == false)){ continue; }
    
    acaoFormat = getAcaoFormatada(itemFuncionarioEmpenhoContabil.empenho.despesa.acao.numero);
    if(p_acao && ((acaoFormat.esquerda(5) in p_acao) == false)){ continue; }
    
    if(p_conteudo_acao.size() > 0) {
      
      acaoNiveis = acaoFormat.split(/\./);
      
      p_nivelAcao = p_nivelAcao - 1;
      conteudoNivel = acaoNiveis[p_nivelAcao];
      
      validaAcao = false;
      
      for(item in p_conteudo_acao){
        tamConteudo = item.length();
        if(conteudoNivel.direita(tamConteudo) == item){
          validaAcao = true;
          break;
        }
      }
      
      if(!validaAcao){ continue; }
    }
    
    listaEmpenhos << itemFuncionarioEmpenhoContabil.empenho.id;
    
    chave = [ id: itemFuncionarioEmpenhoContabil.empenho.id,
             funcionario: itemFuncionarioEmpenhoContabil.funcionario.id ];
    
    if(mapDados[chave]){
      mapDados[chave] << [ valorFuncionario: mapDados[chave].valorFuncionario + itemFuncionarioEmpenhoContabil.valor ];
    }else{
      mapDados[chave] = [ nomeFuncionario: itemFuncionarioEmpenhoContabil.funcionario.nome.concat(" (${itemFuncionarioEmpenhoContabil.funcionario.matricula})"),
                         cpfFuncionario: utilitarios.formatacoesUtilitarias("CPF",itemFuncionarioEmpenhoContabil.funcionario.cpf),
                         cpfSemFormat: itemFuncionarioEmpenhoContabil.funcionario.cpf,
                         matriculaFuncionario: itemFuncionarioEmpenhoContabil.funcionario.matricula.toString(),
                         numeroDespesa: itemFuncionarioEmpenhoContabil.empenho.despesa.numero,
                         naturezaDespesa: utilitarios.formatarCampo(mascaraNaturezaDespesa, itemFuncionarioEmpenhoContabil.empenho.natureza.numero),
                         organograma: utilitarios.formatarCampo(mascaraOrganograma, itemFuncionarioEmpenhoContabil.empenho.despesa.organograma.numero),
                         descricaoOrganograma: itemFuncionarioEmpenhoContabil.empenho.despesa.organograma.descricao,
                         programa: itemFuncionarioEmpenhoContabil.empenho.despesa.programa.numero,
                         acao: getAcaoFormatada(itemFuncionarioEmpenhoContabil.empenho.despesa.acao.numero),
                         subfuncao: itemFuncionarioEmpenhoContabil.empenho.despesa.subfuncao.numero,
                         descricaoSubfuncao: itemFuncionarioEmpenhoContabil.empenho.despesa.subfuncao.descricao,
                         empenho: itemFuncionarioEmpenhoContabil.empenho.numero,
                         valorEmpenho: itemFuncionarioEmpenhoContabil.empenho.valor,
                         valorFuncionario: itemFuncionarioEmpenhoContabil.valor,
                         valorRetencao: 0.0,
                         listaRetencoes: [],
                         recurso: utilitarios.formatarCampo(mascaraRecurso,itemFuncionarioEmpenhoContabil.empenho.recursoVinculoDetalhamento.recurso.numero ?: itemFuncionarioEmpenhoContabil.empenho.recursoVinculo.recurso.numero),
                         descricaoRecurso: itemFuncionarioEmpenhoContabil.empenho.recursoVinculoDetalhamento.recurso.descricao ?: itemFuncionarioEmpenhoContabil.empenho.recursoVinculo.recurso.descricao,
                         exercicio: itemFuncionarioEmpenhoContabil.empenho.exercicio.ano,
                         competencia: itemFuncionarioEmpenhoContabil.empenho.data.format('MM'),
                         status: ''
                        ];
    }
    
  }
  
  fonteFuncionarioLiquidacaoContabil = Dados.contabilidade.v1.funcionarioLiquidacaoContabil;
  
  camposFuncionarioLiquidacaoContabil = "liquidacao(id, valor, data, exercicio.ano, empenho(id, estadoCadastro.prontoOuEmConversao, exercicio(ano), entidade(id), valor, despesa(id, organograma(id, numero, descricao, nivel), programa(id, numero, descricao), acao(id, numero, descricao),";
  camposFuncionarioLiquidacaoContabil += "funcao(numero), subfuncao(id, numero, descricao), natureza(numero, descricao, nivel), numero),natureza(id, numero, descricao, nivel), recursoVinculo(recurso(id, numero, descricao)), recursoVinculoDetalhamento(recurso(id, numero, descricao)),";
  camposFuncionarioLiquidacaoContabil += "data, especificacao, numero, tipo, valor)), funcionario(id, matricula, cpf, nome), valor";
  
  filtroFuncionarioLiquidacaoContabil = filtroFuncionarioEmpenhoContabil.replaceAll("empenho.exercicio.ano","liquidacao.exercicio.ano").replaceAll("empenho.data","liquidacao.data")
  
  if(p_natureza){
    filtroFuncionarioLiquidacaoContabil += " and empenho.id in (${idsEmpenhosNatureza.join(', ')})"
  }
  
  dadosFuncionarioLiquidacaoContabil = fonteFuncionarioLiquidacaoContabil.busca(campos: camposFuncionarioLiquidacaoContabil, criterio: filtroFuncionarioLiquidacaoContabil, ordenacao: "funcionario.nome asc")
  
  for(itemFuncionarioLiquidacaoContabil in dadosFuncionarioLiquidacaoContabil) { 
    
    if(p_programa.size() > 0 && ((itemFuncionarioLiquidacaoContabil.liquidacao.empenho.despesa.programa.numero in p_programa) == false)){ continue; }
    
    acaoFormat = getAcaoFormatada(itemFuncionarioLiquidacaoContabil.liquidacao.empenho.despesa.acao.numero);
    if(p_acao && ((acaoFormat.esquerda(5) in p_acao) == false)){ continue; }
    
    if(p_conteudo_acao.size() > 0) {
      
      acaoNiveis = acaoFormat.split(/\./);
      
      p_nivelAcao = p_nivelAcao - 1;
      conteudoNivel = acaoNiveis[p_nivelAcao];
      
      validaAcao = false;
      
      for(item in p_conteudo_acao){
        tamConteudo = item.length();
        if(conteudoNivel.direita(tamConteudo) == item){
          validaAcao = true;
          break;
        }
      }
      
      if(!validaAcao){ continue; }
    }
    
    listaEmpenhos << itemFuncionarioLiquidacaoContabil.liquidacao.empenho.id;
    
    chave = [ id: itemFuncionarioLiquidacaoContabil.liquidacao.empenho.id,
             funcionario: itemFuncionarioLiquidacaoContabil.funcionario.id ];
    
    if(mapDados[chave]){
      mapDados[chave] << [ valorFuncionario: mapDados[chave].valorFuncionario + itemFuncionarioLiquidacaoContabil.valor ];
    }else{
      mapDados[chave] = [ nomeFuncionario: itemFuncionarioLiquidacaoContabil.funcionario.nome.concat(" (${itemFuncionarioLiquidacaoContabil.funcionario.matricula})"),
                         cpfFuncionario: utilitarios.formatacoesUtilitarias("CPF",itemFuncionarioLiquidacaoContabil.funcionario.cpf),
                         cpfSemFormat: itemFuncionarioLiquidacaoContabil.funcionario.cpf,
                         matriculaFuncionario: itemFuncionarioLiquidacaoContabil.funcionario.matricula.toString(),
                         numeroDespesa: itemFuncionarioLiquidacaoContabil.liquidacao.empenho.despesa.numero,
                         naturezaDespesa: utilitarios.formatarCampo(mascaraNaturezaDespesa, itemFuncionarioLiquidacaoContabil.liquidacao.empenho.natureza.numero),
                         organograma: utilitarios.formatarCampo(mascaraOrganograma, itemFuncionarioLiquidacaoContabil.liquidacao.empenho.despesa.organograma.numero),
                         descricaoOrganograma: itemFuncionarioLiquidacaoContabil.liquidacao.empenho.despesa.organograma.descricao,
                         programa: itemFuncionarioLiquidacaoContabil.liquidacao.empenho.despesa.programa.numero,
                         acao: getAcaoFormatada(itemFuncionarioLiquidacaoContabil.liquidacao.empenho.despesa.acao.numero),
                         subfuncao: itemFuncionarioLiquidacaoContabil.liquidacao.empenho.despesa.subfuncao.numero,
                         descricaoSubfuncao: itemFuncionarioLiquidacaoContabil.liquidacao.empenho.despesa.subfuncao.descricao,
                         empenho: itemFuncionarioLiquidacaoContabil.liquidacao.empenho.numero,
                         valorEmpenho: itemFuncionarioLiquidacaoContabil.liquidacao.valor,
                         valorFuncionario: itemFuncionarioLiquidacaoContabil.valor,
                         valorRetencao: 0.0,
                         listaRetencoes: [],
                         recurso: utilitarios.formatarCampo(mascaraRecurso,itemFuncionarioLiquidacaoContabil.liquidacao.empenho.recursoVinculoDetalhamento.recurso.numero ?: itemFuncionarioLiquidacaoContabil.liquidacao.empenho.recursoVinculo.recurso.numero),
                         descricaoRecurso: itemFuncionarioLiquidacaoContabil.liquidacao.empenho.recursoVinculoDetalhamento.recurso.descricao ?: itemFuncionarioLiquidacaoContabil.liquidacao.empenho.recursoVinculo.recurso.descricao,
                         exercicio: itemFuncionarioLiquidacaoContabil.liquidacao.exercicio.ano,
                         competencia: itemFuncionarioLiquidacaoContabil.liquidacao.data.format('MM'),
                         status: ''
                        ];
    }
    
  }
}

if(mapDados.size() > 0){
  
  listaEmpenhos = listaEmpenhos.unique();
  
  for(i in listaEmpenhos.collate(300)){
    
    camposDescontos = "valor,funcionario(id,matricula,cpf,nome),retencaoEmpenho(empenho(id,data,valor,despesa(organograma(descricao,numero),numero,subfuncao(numero,descricao),acao(numero)),natureza(numero),numero,recursoVinculo(recurso(numero,descricao)), recursoVinculoDetalhamento(recurso(id, numero, descricao)))),retencaoEmpenho.retencaoVinculo.retencaoExercicio.retencao(pagamentoAntecipado,descricao),retencaoEmpenho.retencaoVinculo.id"
    
    movimentacaoDescontos = Dados.contabilidade.v1.funcionarioRetencaoContabil.lista(campos: camposDescontos,
                                                                                     ordenacao: "id asc",
                                                                                     criterio: "retencaoEmpenho.empenho.id in (${i.join(',')})");
    for(mD in movimentacaoDescontos){
      
      if ((mD.retencaoEmpenho.empenho.data.format("yyyy-MM-dd") >= "$p_exercicio-$p_competencia-01" && mD.retencaoEmpenho.empenho.data.format("yyyy-MM-dd") <= dataFinal && mD.retencaoEmpenho.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado != true) == false) {
        continue;
      }
      
      chave = [ id: mD.retencaoEmpenho.empenho.id,
               funcionario: mD.funcionario.id ];   
      
      if(mapDados[chave]) {
        listaRetencoes = mapDados[chave].listaRetencoes;
        listaRetencoes << [ descricao: mD.retencaoEmpenho.retencaoVinculo.retencaoExercicio.retencao.descricao,
                           documento: "Empenho",
                           valor: mD.valor ]
        
        mapDados[chave] << [ valorRetencao: mapDados[chave].valorRetencao + mD.valor,
                            listaRetencoes: listaRetencoes ];
      }else{
        mapDados[chave] = [ nomeFuncionario: mD.funcionario.nome.concat(" (${mD.funcionario.matricula})"),
                           cpfFuncionario: utilitarios.formatacoesUtilitarias("CPF",mD.funcionario.cpf),
                           cpfSemFormat: mD.funcionario.cpf,
                           matriculaFuncionario: mD.funcionario.matricula.toString(),
                           numeroDespesa: mD.retencaoEmpenho.empenho.despesa.numero,
                           naturezaDespesa: utilitarios.formatarCampo(mascaraNaturezaDespesa, mD.retencaoEmpenho.empenho.natureza.numero),
                           organograma: utilitarios.formatarCampo(mascaraOrganograma, mD.retencaoEmpenho.empenho.despesa.organograma.numero),
                           descricaoOrganograma: mD.retencaoEmpenho.empenho.despesa.organograma.descricao,
                           programa: mD.retencaoEmpenho.empenho.despesa.programa.numero,
                           acao: getAcaoFormatada(mD.retencaoEmpenho.empenho.despesa.acao.numero),
                           subfuncao: mD.retencaoEmpenho.empenho.despesa.subfuncao.numero,
                           descricaoSubfuncao: mD.retencaoEmpenho.empenho.despesa.subfuncao.descricao,
                           empenho: mD.retencaoEmpenho.empenho.numero,
                           valorEmpenho: mD.retencaoEmpenho.empenho.valor,
                           valorFuncionario: 0.0,
                           valorRetencao: mD.valor,
                           listaRetencoes: [[ descricao: mD.retencaoEmpenho.retencaoVinculo.retencaoExercicio.retencao.descricao, documento: "Empenho", valor: mD.valor ]],
                           recurso: utilitarios.formatarCampo(mascaraRecurso, mD.retencaoEmpenho.empenho.recursoVinculoDetalhamento.recurso.numero ?: mD.retencaoEmpenho.empenho.recursoVinculo.recurso.numero),
                           descricaoRecurso: mD.retencaoEmpenho.empenho.recursoVinculoDetalhamento.recurso.descricao ?: mD.retencaoEmpenho.empenho.recursoVinculo.recurso.descricao,
                           exercicio: mD.retencaoEmpenho.empenho.exercicio.ano,
                           competencia: mD.retencaoEmpenho.empenho.data.format('MM'),
                           status: ''
                          ];
        
      }
    }
    
    camposDescontosLiquidacao = "valor,funcionario(id,matricula,cpf,nome),retencaoLiquidacao(liquidacao(id,exercicio.ano,data,empenho(id,data,valor,despesa(organograma(descricao,numero),numero,subfuncao(numero,descricao),acao(numero)),natureza(numero),numero,recursoVinculo(recurso(numero,descricao)), recursoVinculoDetalhamento(recurso(id, numero, descricao))))),retencaoLiquidacao.retencaoVinculo.retencaoExercicio.retencao(pagamentoAntecipado,descricao),retencaoLiquidacao.retencaoVinculo.id"
    
    movimentacaoDescontosLiquidacao = Dados.contabilidade.v1.funcionarioRetencaoLiquidacaoContabil.lista(campos: camposDescontosLiquidacao,
                                                                                                         ordenacao: "id asc",
                                                                                                         criterio: "retencaoLiquidacao.empenho.id in (${i.join(',')})");
    for(mD in movimentacaoDescontosLiquidacao){
      
      if ((mD.retencaoLiquidacao.liquidacao.data.format("yyyy-MM-dd") >= "$p_exercicio-$p_competencia-01" && mD.retencaoLiquidacao.liquidacao.data.format("yyyy-MM-dd") <= dataFinal && mD.retencaoLiquidacao.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado != true) == false) {
        continue;
      }
      
      chave = [ id: mD.retencaoLiquidacao.liquidacao.empenho.id,
               funcionario: mD.funcionario.id ];
      
      if(mapDados[chave]) {
        listaRetencoes = mapDados[chave].listaRetencoes;
        listaRetencoes << [ descricao: mD.retencaoLiquidacao.retencaoVinculo.retencaoExercicio.retencao.descricao,
                           documento: "Liquidação",
                           valor: mD.valor ]
        
        mapDados[chave] << [ valorRetencao: mapDados[chave].valorRetencao + mD.valor,
                            listaRetencoes: listaRetencoes ];
      }else{
        mapDados[chave] = [ nomeFuncionario: mD.funcionario.nome.concat(" (${mD.funcionario.matricula})"),
                           cpfFuncionario: utilitarios.formatacoesUtilitarias("CPF",mD.funcionario.cpf),
                           cpfSemFormat: mD.funcionario.cpf,
                           matriculaFuncionario: mD.funcionario.matricula.toString(),
                           numeroDespesa: mD.retencaoLiquidacao.liquidacao.empenho.despesa.numero,
                           naturezaDespesa: utilitarios.formatarCampo(mascaraNaturezaDespesa, mD.retencaoLiquidacao.liquidacao.empenho.natureza.numero),
                           organograma: utilitarios.formatarCampo(mascaraOrganograma, mD.retencaoLiquidacao.liquidacao.empenho.despesa.organograma.numero),
                           descricaoOrganograma: mD.retencaoLiquidacao.liquidacao.empenho.despesa.organograma.descricao,
                           programa: mD.retencaoLiquidacao.liquidacao.empenho.despesa.programa.numero,
                           acao: getAcaoFormatada(mD.retencaoLiquidacao.liquidacao.empenho.despesa.acao.numero),
                           subfuncao: mD.retencaoLiquidacao.liquidacao.empenho.despesa.subfuncao.numero,
                           descricaoSubfuncao: mD.retencaoLiquidacao.liquidacao.empenho.despesa.subfuncao.descricao,
                           empenho: mD.retencaoLiquidacao.liquidacao.empenho.numero,
                           valorEmpenho: mD.retencaoLiquidacao.liquidacao.valor,
                           valorFuncionario: 0.0,
                           valorRetencao: mD.valor,
                           listaRetencoes: [[ descricao: mD.retencaoLiquidacao.retencaoVinculo.retencaoExercicio.retencao.descricao, documento: "Liquidação", valor: mD.valor ]],
                           recurso: utilitarios.formatarCampo(mascaraRecurso, mD.retencaoLiquidacao.liquidacao.empenho.recursoVinculoDetalhamento.recurso.numero ?: mD.retencaoLiquidacao.liquidacao.empenho.recursoVinculo.recurso.numero),
                           descricaoRecurso: mD.retencaoLiquidacao.liquidacao.empenho.recursoVinculoDetalhamento.recurso.descricao ?: mD.retencaoLiquidacao.liquidacao.empenho.recursoVinculo.recurso.descricao,
                           exercicio: mD.retencaoLiquidacao.liquidacao.exercicio.ano,
                           competencia: mD.retencaoLiquidacao.liquidacao.data.format('MM'),
                           status: ''
                          ];
        
      }
    }
    
    camposDescontosPagamento = "valor,funcionario(id,matricula,cpf,nome),retencaoPagamento(pagamento(id,data,exercicio.ano,empenho(id,data,valor,despesa(organograma(descricao,numero),numero,subfuncao(numero,descricao),acao(numero)),natureza(numero),numero,recursoVinculo(recurso(numero,descricao)), recursoVinculoDetalhamento(recurso(id, numero, descricao))))),retencaoPagamento.retencaoVinculo.retencaoExercicio.retencao(pagamentoAntecipado,descricao),retencaoPagamento.retencaoVinculo.id"
    
    movimentacaoDescontosPagamento = Dados.contabilidade.v1.funcionarioRetencaoPagamentoContabil.lista(campos: camposDescontosPagamento,
                                                                                                       ordenacao: "id asc",
                                                                                                       criterio: "retencaoPagamento.empenho.id in (${i.join(',')})");
    for(mD in movimentacaoDescontosPagamento){
      
      if ((mD.retencaoPagamento.pagamento.data.format("yyyy-MM-dd") >= "$p_exercicio-$p_competencia-01" && mD.retencaoPagamento.pagamento.data.format("yyyy-MM-dd") <= dataFinal && mD.retencaoPagamento.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado != true) == false) {
        continue;
      }
      
      chave = [ id: mD.retencaoPagamento.pagamento.empenho.id,
               funcionario: mD.funcionario.id ];
      
      if(mapDados[chave]) {
        listaRetencoes = mapDados[chave].listaRetencoes;
        listaRetencoes << [ descricao: mD.retencaoPagamento.retencaoVinculo.retencaoExercicio.retencao.descricao,
                           documento: "Pagamento",
                           valor: mD.valor ]
        
        mapDados[chave] << [ valorRetencao: mapDados[chave].valorRetencao + mD.valor,
                            listaRetencoes: listaRetencoes ];
      }else{
        mapDados[chave] = [ nomeFuncionario: mD.funcionario.nome.concat(" (${mD.funcionario.matricula})"),
                           cpfFuncionario: utilitarios.formatacoesUtilitarias("CPF",mD.funcionario.cpf),
                           cpfSemFormat: mD.funcionario.cpf,
                           matriculaFuncionario: mD.funcionario.matricula.toString(),
                           numeroDespesa: mD.retencaoPagamento.pagamento.empenho.despesa.numero,
                           naturezaDespesa: utilitarios.formatarCampo(mascaraNaturezaDespesa, mD.retencaoPagamento.pagamento.empenho.natureza.numero),
                           organograma: utilitarios.formatarCampo(mascaraOrganograma, mD.retencaoPagamento.pagamento.empenho.despesa.organograma.numero),
                           descricaoOrganograma: mD.retencaoPagamento.pagamento.empenho.despesa.organograma.descricao,
                           programa: mD.retencaoPagamento.pagamento.empenho.despesa.programa.numero,
                           acao: getAcaoFormatada(mD.retencaoPagamento.pagamento.empenho.despesa.acao.numero),
                           subfuncao: mD.retencaoPagamento.pagamento.empenho.despesa.subfuncao.numero,
                           descricaoSubfuncao: mD.retencaoPagamento.pagamento.empenho.despesa.subfuncao.descricao,
                           empenho: mD.retencaoPagamento.pagamento.empenho.numero,
                           valorEmpenho: mD.retencaoPagamento.pagamento.valor,
                           valorFuncionario: 0.0,
                           valorRetencao: mD.valor,
                           listaRetencoes: [[ descricao: mD.retencaoPagamento.retencaoVinculo.retencaoExercicio.retencao.descricao, documento: "Pagamento", valor: mD.valor ]],
                           recurso: utilitarios.formatarCampo(mascaraRecurso, mD.retencaoPagamento.pagamento.empenho.recursoVinculoDetalhamento.recurso.numero ?: mD.retencaoPagamento.pagamento.empenho.recursoVinculo.recurso.numero),
                           descricaoRecurso: mD.retencaoPagamento.pagamento.empenho.recursoVinculoDetalhamento.recurso.descricao ?: mD.retencaoPagamento.pagamento.empenho.recursoVinculo.recurso.descricao,
                           exercicio: mD.retencaoPagamento.pagamento.exercicio.ano,
                           competencia: mD.retencaoPagamento.pagamento.data.format('MM'),
                           status: ''
                          ];
        
      }
    }
  }
  
  mapMatriculas = [:];
  listIntegracao = [];
  
  fonteFuncionarioFolhaSiope2021 = Dados.contabilidade.v1.funcionarioFolhaSiope2021;
  
  dadosFuncionarioFolhaSiope2021 = fonteFuncionarioFolhaSiope2021.busca(parametros:["mes":p_competencia,"exercicio":p_exercicio]).each{ itemFuncionario ->
    listIntegracao << itemFuncionario.matricula;
  }  
}

mapRetencoes = [:];
mapDados.each{ chave, valor ->
  if(listIntegracao.contains(valor.matriculaFuncionario)){
    mapDados[chave]['status'] = 'C';
  }else{
    mapDados[chave]['status'] = 'I';
  } 
  
  for(it in valor.listaRetencoes){
    chave = [it.descricao]
    if(!mapRetencoes[chave]){
      mapRetencoes[chave] = [descricao: it.descricao,
                             valor: it.valor];
    }else{
      mapRetencoes[chave] << [valor: mapRetencoes[chave].valor + it.valor]
    }
  }
}

// GERA O AGRUPAMENTO, CONFORME SELECAO DO USUÁRIO
def newListDatabase = []
for(ln in mapDados.values()){
  linha = setAgrupamentos(p_agrupar,ln);
  linha += ln;
  newListDatabase << linha;
}


def mFuncionarioFolhaCpfChave = [:]
for(mes in ("$p_competencia".toInteger())..("$p_competencia".toInteger())){
  fonteFuncionarioFolhaSiope2021 = Dados.contabilidade.v1.funcionarioFolhaSiope2021;
  dadosFuncionarioFolhaSiope2021 = fonteFuncionarioFolhaSiope2021.busca(parametros:["mes":mes,"exercicio":p_exercicio])
  for(funcionario  in dadosFuncionarioFolhaSiope2021) { 
    if(!mFuncionarioFolhaCpfChave[funcionario.cpf]){
      mFuncionarioFolhaCpfChave[funcionario.cpf] = [matriculas: [].toSet()]
    }
    
    mFuncionarioFolhaCpfChave[funcionario.cpf].matriculas.add(funcionario.matricula)
  }
}

for(it in newListDatabase){
  
  if(it.empenho == 0 || !it.empenho || (p_status.equals('C') && it.status.equals('I')) || (p_status.equals('I') && it.status.equals('C'))){ continue; }
  def nome = it.nomeFuncionario  
  if(it.status=="I" && mFuncionarioFolhaCpfChave[it.cpfFuncionario.replaceAll("[^\\d]", "")]){
    //nome = "${nome} - (${mFuncionarioFolhaCpfChave[it.cpfFuncionario.replaceAll("[^\\d]", "")].matriculas.join('|')})"
  }
  
  fonte.inserirLinha([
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
    nomeFuncionario: nome,
    cpfFuncionario: it.cpfFuncionario,
    numeroDespesa: it.numeroDespesa,
    naturezaDespesa: it.naturezaDespesa,
    organograma: it.organograma,
    programa: it.programa,
    acao: it.acao,
    subfuncao: it.subfuncao,
    empenho: it.empenho,
    valorEmpenho: it.valorEmpenho,
    valorFuncionario: it.valorFuncionario,
    valorRetencao: it.valorRetencao,
    listaRetencoes: it.listaRetencoes,
    listaRetencoesTotal: mapRetencoes.collect{it.value}.sort(),
    recurso: it.recurso,
    descricaoRecurso: it.descricaoRecurso,
    exercicio: it.exercicio,
    competencia: it.competencia,
    status: it.status,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
  ]);
}

retornar fonte;
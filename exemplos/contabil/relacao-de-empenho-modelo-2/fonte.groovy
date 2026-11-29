utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

// FUNÇÔES INTERNAS DO SCRIPT
def ultimoDiaMes = { mes, ano ->
  mes = mes.toInteger();
  ano = ano.toInteger();
  return ultimoDia = (mes == 12 ? (Datas.data(ano,mes,31)) : (Datas.data(ano,(mes+1),1) - 1.dia) )
}

def getAcaoFormatada = { numeroAcao ->
  numeroFormatado = ''
  if(numeroAcao){
    numeroFormatado = mapFormatacaoAcoes[numeroAcao]
  }
  return numeroFormatado
}

def descquebra = { quebra ->
  desc = ""
  switch (quebra) {
    case "QO_N1" : desc = "Organograma Nível 1"; break;
    case "QO_N2": desc = "Organograma Nível 2"; break;
    case "QO_N3" : desc = "Organograma Nível 3"; break;
    case "QO_N4": desc = "Organograma Nível 4"; break;
    case "QF": desc = "Função"; break;
    case "QS": desc = "Subfunção"; break;
    case "QA": desc = "Ação" ; break;
    case "QP": desc = "Programa"; break;
    case "QE": desc = "Entidade"; break ;
    case "QNPO": desc = "Natureza da despesa (LOA)"; break;
    case "QNPE": desc = "Natureza da despesa (Executada)"; break;
    case "QRO": desc = "Recurso (LOA)"; break;
    case "QRE": desc = "Recurso (Executado)"; break;
    case "QC" : desc = "Credor"; break;
  }
  return desc
}

def defineQuebra = { p_p_quebra,params ->
  quebra = []
  switch (p_p_quebra) {
    case "QO_N1": //Quebra por - Organograma Primiero Nivel
    numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganogramaPai)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descOrganogramaPai
    ]
    break; 
    case "QO_N2": //Quebra por - Organograma Segundo Nivel
    numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganogramaSegundo)
    quebra = [
      quebra : numeroFormatado ,
      descricao : params.descOrganogramaSegundo
    ]
    break;
    case "QO_N3": //Quebra por - Organograma Terceiro Nivel
    numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganogramaTerceiro)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descOrganogramaTerceiro
    ]
    break;
    case "QO_N4":  //Quebra por - Organograma Quarto Nivel
    numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganogramaQuarto)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descOrganogramaQuarto
    ]
    break; 
    case "QF":
    quebra = [
      quebra : params.numFuncao,
      descricao : params.descFuncao
    ]
    break; //Quebra por  - Função
    case "QS":
    quebra = [
      quebra : params.numSubFuncao,
      descricao : params.descSubFuncao
    ]
    break; //Quebra por  - Subfunção
    case "QA":
    quebra = [
      quebra : params.numAcao,
      descricao : params.descAcao
    ]
    break; //Quebra por  - Ação
    case "QP":
    quebra = [
      quebra : params.numPrograma,
      descricao : params.descPrograma
    ]
    break; //Quebra por - Programa
    case "QE":
    quebra = [
      quebra : params.entidadeNumero,
      descricao : params.entidadeDespesa
    ]
    break; //Quebra por  - Entidade
    case "QNPO":
    numeroFormatado = utilitarios.formatarCampo(params.mascaraNaturezaDespesa, params.numNaturezaDesp)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descNaturezaDesp
    ]
    break; //Quebra por - Natureza da despesa (LOA)
    case "QNPE":
    numeroFormatado = utilitarios.formatarCampo(params.mascaraNaturezaDespesa, params.numNaturezaEmp)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descNaturezaEmp
    ]
    break; //Quebra por - Natureza da despesa (Executada)
    case "QRO":
    numeroFormatado = utilitarios.formatarCampo(params.mascaraRecurso, params.numRecurso)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descRecurso
    ]
    break; //Quebra por  - Recurso (LOA)
    case "QRE":
    if(params.numRecursoExecutado != "0"){ numeroFormatado = utilitarios.formatarCampo(params.mascaraRecurso,params.numRecursoExecutado) } else { numeroFormatado = params.numRecursoExecutado }
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descRecursoExecutado
    ]
    break; //Quebra por  - Recurso (Executado)
    case "QC":
    quebra = [
      quebra : params.nomeCredor,
      descricao : ""
    ]
    break; //Quebra por  - Credor
  }
  return quebra
}

esquema = [
  quebra: Esquema.caracter,
  descricaoQuebra: Esquema.caracter,
  segundaQuebra: Esquema.caracter,
  descricaoSegundaQuebra: Esquema.caracter,
  terceiraQuebra: Esquema.caracter,
  descricaoTerceiraQuebra: Esquema.caracter,
  isPrimeiraQuebra : Esquema.caracter,
  isSegundaQuebra : Esquema.caracter,
  isTerceiraQuebra : Esquema.caracter,
  q1 : Esquema.caracter,
  q2 : Esquema.caracter,
  q3 : Esquema.caracter,
  idEntidade : Esquema.caracter,
  nomeEntidade : Esquema.caracter,
  numeroEmpenho : Esquema.inteiro,
  anoEmpenho : Esquema.caracter,
  tipoEmpenho : Esquema.caracter,
  numProcesso : Esquema.caracter,
  anoProcesso : Esquema.caracter,
  proc: Esquema.caracter,
  SF: Esquema.caracter,
  especificacao : Esquema.caracter,
  data : Esquema.data,
  numContaCredor : Esquema.caracter,
  digContaCredor : Esquema.caracter,
  ContaCredor: Esquema.caracter,
  numFuncao : Esquema.caracter,
  numSubfuncao : Esquema.caracter,
  numPrograma : Esquema.caracter,
  numFuncional: Esquema.caracter,
  numRecurso : Esquema.caracter,
  numAcao : Esquema.caracter,
  numDespesa : Esquema.caracter,
  numNaturezaDesp : Esquema.caracter,
  numNaturezaEmp : Esquema.caracter,
  idCredor : Esquema.caracter,
  idEmpenho : Esquema.inteiro,
  nomeCredor : Esquema.caracter,
  valorEmpenhadoBruto : Esquema.numero,
  valorEmpenhadoAnulado : Esquema.numero,
  valorLiquidadoBruto : Esquema.numero,
  valorLiquidadoAnulado : Esquema.numero,
  valorBaixadoBruto : Esquema.numero,
  valorBaixadoAnulado : Esquema.numero,
  valorRetidoBruto : Esquema.numero,
  valorRetidoAnulado : Esquema.numero,
  valorPagoRestosPagarProcessados : Esquema.numero,
  valorPagoRestosPagarNaoProcessados : Esquema.numero,
  valorPagoAnuladoRestosPagarProcessados : Esquema.numero,
  valorPagoAnuladoRestosPagarNaoProcessados : Esquema.numero,
  saldoBaixado : Esquema.numero,
  saldoAnulado : Esquema.numero,
  saldoPagar : Esquema.numero,
  especificacaoEmpenho : Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

empenhos = parametros.numero.valor?:null; 
entidade= parametros.entidade?.selecionados?.valor?:null; 
credor  = parametros.credor.valor?:null;
dataIni = parametros.dataIni?.valor?:null;
anoDataIni = Datas.ano(dataIni)
mesInicio = Integer.valueOf(dataIni.format("MM"));
exercicioInicio = Datas.ano(dataIni);
dataIni = dataIni.format("yyyy-MM-dd");
dataFim = parametros.dataFim?.valor?:null;
mesFinal = Integer.valueOf(dataFim.format("MM"));
exercicioFinal = Datas.ano(dataFim);
dataFim = dataFim.format("yyyy-MM-dd");

// OTIMIZAÇÃO: Validar período para evitar timeout
def diasPeriodo = Datas.diferencaDias(parametros.dataIni.valor, parametros.dataFim.valor)
if(diasPeriodo > 365 && !empenhos && !entidade && !credor && !numeroDespesa) {
  suspender("\n[AVISO] - Período muito grande (${diasPeriodo} dias) sem filtros específicos.\n" +
            "Para evitar timeout, recomenda-se:\n" +
            "1. Reduzir o período para no máximo 12 meses, OU\n" +
            "2. Adicionar filtros específicos (Entidade, Credor, Número do Empenho, etc.)")
}
//@CON29189 - Adicionado filtro exercício, para restrição do período abrangendo multiplos exercício (data inicial e final)
//exercicio = Datas.ano(dataFim);
exercicio = parametros.exercicio?.valor?:Datas.ano(dataFim);
p_quebra         = parametros.p_quebra?.valor?:'';
p_segunda_quebra = parametros.p_segunda_quebra?.valor?:'';
p_terceira_quebra = parametros.p_terceira_quebra?.valor?:'';
p_tipoRecurso      = parametros.p_tipoRecurso?.selecionado?.valor?:nulo;
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:nulo;
p_nivelRecurso     = (parametros.p_nivelRecurso.valor != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null
p_conteudoNivel    = parametros.p_conteudoNivel?.selecionados?.valor?:nulo
recurso     = parametros.recurso?.selecionados?.valor?:null;
numeroDespesa =  parametros.numeroDespesa?.valor?:null;
p_natureza = parametros.natureza?.valor?:null;
organograma = parametros.organograma?.selecionados.valor?:null;
funcao = parametros.funcao?.selecionados?.valor?:null;
subFuncao = parametros.subFuncao?.selecionados?.valor?:null;
programa = parametros.programa?.selecionados?.valor?:null;
acao   = parametros.acao?.selecionados?.valor?:null;
nao_incluir_empenho_tipo = parametros.nao_incluir_empenho_tipo?.selecionados?.valor?:null;
anoProcesso = parametros.anoProcesso?.valor?:null;
numeroProcesso = parametros.numeroProcesso?.valor?:null;
identificador = parametros.identificador?.selecionados?.valor?:null;
valorInicial = parametros.valorInicial?.valor?:null;
valorFinal = parametros.valorFinal?.valor?:null;
conta = parametros.conta?.selecionados?.valor?:null;
divida = parametros.divida?.selecionados?.valor?:null;
emitirPor = parametros.emitirPor?.selecionado?.valor?:null;
marcador = parametros.marcador?.selecionados?.valor?:null;
marcadorEmp = "";
p_loteMarcador = parametros.p_loteMarcador?.selecionados?.valor?:null;
ordena = parametros.ordena?.selecionado?.valor?:null;
isEmissao = ((parametros.tipoData.selecionado.valor == "EMISSAO") ? true : false)
isHistorico = ((parametros.especificacaoEmpenho.selecionado.valor == "SIM") ? true : false)
solicitacaoFornecimento = parametros.solicitacaoFornecimento.valor?:null;
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_nivelAcao = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null
p_conteudo_acao = parametros?.p_conteudo_acao?.selecionados?.valor?:[]
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[]
codigoAssinatura = parametros.assinatura?.valor?:null;

// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)

mapFormatacaoAcoes = [:]
mapFormatacaoAcoes = Dados.contabilidade.v1.acoes.busca(criterio: "ppa.quadrienio.inicio <= $exercicio and ppa.quadrienio.fim >= $exercicio", campos: "numero, numeroFormatado").collectEntries {[it.numero, it.numeroFormatado]}

nivelOrg = 0
if(p_quebra == "QO_N3" || p_segunda_quebra == "QO_N3" || p_terceira_quebra == "QO_N3"){
  nivelOrg = 3
} else if(p_quebra == "QO_N4" || p_segunda_quebra == "QO_N4" || p_terceira_quebra == "QO_N4") {
  nivelOrg = 4
}

if(nivelOrg != 0){
  a = Dados.contabilidade.v1.niveisOrganogramas.busca(criterio: "nivel = $nivelOrg and configuracao.ano = $exercicio",campos: "nivel", primeiro: true).nivel?:0
  if(a != 3 && (p_quebra == 'QO_N3' || p_segunda_quebra == 'QO_N3' || p_terceira_quebra == 'QO_N3')){
    suspender "Não existe organograma nível 3"
  }else if(a != 4 && (p_quebra == 'QO_N4' || p_segunda_quebra == 'QO_N4' || p_terceira_quebra == 'QO_N4')){
    suspender "Não existe organograma nível 4"
  }
}

if(p_conteudoNivel != null && p_nivelRecurso == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(recurso != null && p_conteudoNivel != null){ // quando tiver filtro por recurso e por nível deve 
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_nivelRecurso != null && p_conteudoNivel == null){
  suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")
  
}

// condições para verificar se existe quebras
def isPrimeiraQuebra = false
def isSegundaQuebra = false
def isTerceiraQuebra = false

// trata o preenchimento dos dados da quebra no paramentro do relatório
switch ([p_quebra,p_segunda_quebra,p_terceira_quebra]){
  case {it -> it[0] != '' && it[1] != '' && it[2] != ''} :
    isPrimeiraQuebra = true
  isSegundaQuebra = true
  isTerceiraQuebra = true; break;
  case {it -> it[0] != '' && it[1] != '' && it[2] == ''} :
    isPrimeiraQuebra = true
  isSegundaQuebra = true; break;
  case {it -> it[0] == '' && it[1] != '' && it[2] != ''  } :
    isPrimeiraQuebra = true
  isSegundaQuebra = true
  p_quebra = p_segunda_quebra
  p_segunda_quebra = p_terceira_quebra
  p_terceira_quebra = ''; break;
  case {it -> it[0] == '' && it[1] == '' && it[2] != ''} :
    isPrimeiraQuebra = true
  p_quebra = p_terceira_quebra
  p_terceira_quebra = ''; break;
  case {it -> it[0] != '' && it[1] == '' && it[2] != ''} :
    isPrimeiraQuebra = true
  isSegundaQuebra = true
  p_segunda_quebra = p_terceira_quebra
  p_terceira_quebra = ''; break;
  case {it -> it[0] == '' && it[1] != '' && it[2] == ''} :
    isPrimeiraQuebra = true
  p_quebra = p_segunda_quebra
  p_segunda_quebra = ''; break;
  case {it -> it[0] != '' && it[1] == '' && it[2] == ''} :
    isPrimeiraQuebra = true; break;
}


if(isPrimeiraQuebra) { // se tivermos um quebra
  // case que trata a igualdade que os campos parametros possuem agora, visto que eles foram alterados no switch de preenchimento
  switch ([p_quebra, p_segunda_quebra, p_terceira_quebra,isPrimeiraQuebra,isSegundaQuebra,isTerceiraQuebra]) {
    case { it -> it[0] == it[1] && it[0] == it[2] }:
      isPrimeiraQuebra = true
    isSegundaQuebra = false
    isTerceiraQuebra = false
    p_segunda_quebra = ''
    p_terceira_quebra = ''; break;
    case { it -> it[0] != it[1] && it[1] == it[2] }:
      isTerceiraQuebra = false
    p_terceira_quebra = ''; break;
    case { it -> it[0] == it[1] && it[1] != it[2] }:
      isPrimeiraQuebra = true
    isSegundaQuebra = true
    isTerceiraQuebra = false
    p_terceira_quebra = ''; break;
  }
}

p_solicitacaoFornecimento = [];
se(solicitacaoFornecimento){
  solicitacaoFornecimento = solicitacaoFornecimento.dividir(~/,/)
  percorrer(solicitacaoFornecimento){
    p_solicitacaoFornecimento << Integer.valueOf(item)
  }
}

// ORGANOGRAMAS
if(p_conteudo_organograma.size() > 0 && p_nivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(organograma != null && p_conteudo_organograma.size() > 0){ // quando tiver filtro por organograma e por nível deve 
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}


def filtroListOrg = [];
def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configOrganograma(id)",criterio : "exercicio.ano = $exercicio", primeiro : true)?.configOrganograma?.id?:null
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
if(acao != null && p_conteudo_acao.size() > 0){ // quando tiver filtro por acao e por nível deve 
  suspender("\n[ERRO] - Não podemos aplicar o filtro por ação e por conteúdo do nível de um ação ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}


def filtroListAcao = [];
def idConfigAcao = Dados.contabilidade.v1.acoes.busca(criterio: "ppa.quadrienio.inicio <= $exercicio and ppa.quadrienio.fim >= $exercicio", campos: "configuracaoAcao(id)", primeiro : true)?.configuracaoAcao?.id?:null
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

//montando dados para executar o filtro do organograma corretamente
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      // pegando as formatações das mascaras de configurações do sistema
      mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

idOrganograma = idOrganograma.id;
if(organograma){
  organograma = organograma.sort{it}
}
p_organograma_aux = ""

if (conta){
  conta = (""+conta).substituir("[","").substituir("]","");  
}

if (divida){
  divida = (""+divida).substituir("[","").substituir("]","");  
}

parametrosCredores = [];
if(credor){
  credor = credor.dividir(~/,/)
  percorrer(credor){
    parametrosCredores << Integer.valueOf(item)
  }
}

if(recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel != null){
  
  idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $exercicio", primeiro : true)?.configRecurso?.id?:null
  filtroList = []
  niveisRecurso = []
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
  }
  
  listaIdsRecursos = [];
  fonteRecursos = Dados.contabilidade.v1.recursos;
  
  filtroRecursos = "configuracao.id = $idConfigRecurso"
  
  if(recurso){
    recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("'").replaceAll(",","','").replaceAll(" ","");
    filtroRecursos += " and numero in ($recurso)"; 
  }
  
  if(p_tipoRecurso == "ORDINARIO"){
    filtroRecursos += " and tipo = 'ORDINARIO'";
  }else if(p_tipoRecurso == "VINCULADO"){
    filtroRecursos += " and tipo = 'VINCULADO'";
  }
  
  if(p_categoriaRecurso == 'PRINCIPAL'){
    filtroRecursos += " and superavitFinanceiro = false"
  }else if(p_categoriaRecurso == 'SUPERAVIT'){
    filtroRecursos += " and superavitFinanceiro = true"
  }
  
  if(p_conteudoNivel != null){
    
    niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
      campos: "nivel, descricao, digitos",
      criterio : "configuracao.id = $idConfigRecurso"
    ).collect{it}.sort{it.nivel}
    for(it in p_conteudoNivel){
      if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
        suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
      }
    }
    def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivelRecurso}.digitos.sum() : 0
    def nvRecurso = niveisRecurso.find{it.nivel == p_nivelRecurso}
    for(it in p_conteudoNivel){
      def aux = nvRecurso.digitos - "$it".tamanho()
      if(aux < 0){
        suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
    filtroRecursos += " and (${filtroList.collect{"${it}"}.join(' or ')})"
  }
  
  dadosRecursos = fonteRecursos.busca(criterio: filtroRecursos,campos: "id, numero, tipo, superavitFinanceiro")
  
  percorrer (dadosRecursos) { itemRecursos ->
    listaIdsRecursos << itemRecursos.id
  }
  
  listaIdsRecursos = (listaIdsRecursos.size() > 0) ? listaIdsRecursos.unique() : [0];
    }

mapa = [:];
mapaFin = [:];
mapaAux = [:];

// Usando tabela padrão com otimizações de filtros e lotes
fonteMovimentoEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;

camposEmpenhos = ""

camposFonte  = "dataMovimentacao,tipoRegistro, entidade(id,nome), empenho.id, "
camposFonte += "valorEmpenhadoBruto, valorEmpenhadoAnulado,"
camposFonte += "valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado,valorLiquidadoBruto,"
camposFonte += "valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados,"
camposFonte += "valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados"
// Removido: empenho.marcadores, empenho.lotesMarcadores (já filtrados antes se necessário)

camposEmpenhos += "id, valor,data, tipo, identificador, especificacao, numeroCadastro.numero, "
camposEmpenhos += "recursoVinculo.recurso(numero, superavitFinanceiro,descricao), despesa.numero, exercicio.ano, credor(id,nome,tipo), "
camposEmpenhos += "processoAdministrativo(numeroProcesso,anoProcesso), "
camposEmpenhos += "contaBancariaCredor.conta(numero,digito), recursoVinculoDetalhamento.recurso(numero,superavitFinanceiro,descricao),"
camposEmpenhos += "contaBancariaCredor.credor.nome, despesa.programa(numero,descricao), despesa.acao(numero,descricao),"
camposEmpenhos += "despesa.funcao(numero,descricao), despesa.subfuncao(numero,descricao), despesa.natureza(numero,descricao), natureza(numero,descricao),divida(id),"
camposEmpenhos += "despesa.organograma(nivel, numero,descricao), despesa.organograma.organogramaPai(numero, descricao), despesa.organograma.organogramaPai.organogramaPai(numero, descricao), despesa.organograma.organogramaPai.organogramaPai.organogramaPai(numero, descricao),"
camposEmpenhos += "processoAdministrativo.contrato.numeroSolicitacaoFornecimento,contrato.numeroSolicitacaoFornecimento"

// Critério para busca de EMPENHOS
criterioFonte = ""

if(valorInicial != null && valorFinal != null){
  criterioFonte +=" and (empenho.valor >= $valorInicial and empenho.valor <= $valorFinal)";  
}else{
  if(valorInicial != null && (valorFinal == null || valorFinal == "")){
    criterioFonte +=" and (empenho.valor >= $valorInicial)";        
  }else{
    if(valorInicial == null && (valorFinal != null || valorFinal == "")){
      criterioFonte +=" and (empenho.valor <= $valorFinal)";      
    }
  }  
}

if(nao_incluir_empenho_tipo){
  criterioFonte += " and (";
  percorrer(nao_incluir_empenho_tipo){ tipoEmp ->
    if(indice == 0){
      criterioFonte += "tipo not in ('$tipoEmp')"; 
    } else {
      criterioFonte +=" and tipo not in ('$tipoEmp')"; 
    }    
  }
  criterioFonte += ")";
}

if(anoProcesso){
  criterioFonte += " and processoAdministrativo.anoProcesso in ($anoProcesso)";
}

if(numeroProcesso){
  criterioFonte += " and processoAdministrativo.numeroProcesso in ($numeroProcesso)";
}

if(entidade) { 
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and entidade.id in ($entidade)"; 
}

if(credor){
  credorAux = credor.join(",")
  criterioFonte += " and credor.id in ($credorAux)"; 
}

if(numeroDespesa) {
  numeroDespesa = ("" + numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
  criterioFonte += " and despesa.numero in ($numeroDespesa)";    
}

if (empenhos){
  empenhos = Caracteres.esquerda(""+empenhos,10000)
  empenhos = Caracteres.substituir(empenhos,"]", "");
  empenhos = Caracteres.substituir(empenhos,"[", "");
  
  empenhos = empenhos.expressao(~/["|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("");
  empenhos = ("" + empenhos).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and numero in ($empenhos)";
}

if(recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel != null){
  criterioFonte += " and (recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')}) or recursoVinculoDetalhamento.id in (${listaIdsRecursos.join(',')}))"; 
}

if(funcao) {
  fonteDespesaOrcamentaria = Dados.contabilidade.v1.despesaOrcamentaria;
  idsDespesasFuncao = fonteDespesaOrcamentaria.busca(criterio: "funcao.id in (${funcao.join(', ')})", campos: "id").collect{ it.id }
  criterioFonte += " and despesa.id in (${idsDespesasFuncao.join(', ')})";  
}

if(subFuncao) {
  fonteDespesaOrcamentaria = Dados.contabilidade.v1.despesaOrcamentaria;
  idsDespesasSubFuncao = fonteDespesaOrcamentaria.busca(criterio: "subfuncao.id in (${subFuncao.join(', ')})", campos: "id").collect{ it.id }
  criterioFonte += " and despesa.id in (${idsDespesasSubFuncao.join(', ')})";   
}

if(programa) {
  programa = ("" + programa).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and despesa.programa.id in ($programa)";    
}

index = 0
if(acao) {
  criterioFonte += " and ("
  for(item in acao){
    o =  Caracteres.substituir(item,".", "");
    if(index == 0){
      criterioFonte += "despesa.acao.numero like '$o%'";
    } else {
      criterioFonte +=" or despesa.acao.numero like '$o%'"
    }
    index++
      } 
  
  criterioFonte += ")"
}

if(p_natureza) {
  p_natureza = p_natureza.replace("?", "_")
  natureza = p_natureza.dividir(~/,/);
  criterioFonte += " and (";
  percorrer(natureza) {
    if(indice == 0){
      criterioFonte += "natureza.numero like '$item%'"; 
    } else {
      criterioFonte +=" or natureza.numero like '$item%'"; 
    }    
  }
  criterioFonte += ")";
}

if(divida){    
  criterioFonte += " and divida.id in ($divida)"; 
}

if(p_conteudo_organograma.size() > 0) {
  criterioFonte += " and (${filtroListOrg.collect{"despesa.organograma.${it}"}.join(' or ')})"
}

if(p_conteudo_acao.size() > 0) {
  criterioFonte += " and (${filtroListAcao.collect{"despesa.acao.${it}"}.join(' or ')})"
}

if(organograma){
  criterioFonte += " and (";
  percorrer(organograma){
    if(p_organograma_aux != ""){p_organograma_aux += ","}
    p_organograma_aux += "'$item'"
  }
  
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"    
  
  //percorre a fonte de organogramas para identificar o numero formatado 
  percorrer(fonteConfigOrganograma.busca(campos:camposConfigOrganograma,criterio:criterioConfigOrganograma,ordenacao:"numero asc")){ configOrganograma ->
    percorrer(organograma){
      if(configOrganograma.numero == item){
        numOrganograma = configOrganograma.numeroFormatadoReduzido;
        o =  Caracteres.substituir(numOrganograma,".", "");
        if(indice == 0){
          criterioFonte += "despesa.organograma.numero like '$o%'"; 
        } else {
          criterioFonte +=" or despesa.organograma.numero like '$o%'"; 
        }  
        parar();
      }
    }
  }
  criterioFonte += ")";
}  

if(marcador) {
  criterioFonte += " and marcador.descricao in ('${marcador.join('\',\'')}') "
}

if(p_loteMarcador) {
  criterioFonte += " and marcador.lote in ('${p_loteMarcador.join('\',\'')}') "
}

fonteEmpenhos = Dados.contabilidade.v1.empenhos;

// OTIMIZAÇÃO 1: Fazer uma única consulta para todo o período em vez de loop mês a mês
def criterio = "data >= $dataIni and data <= $dataFim".concat(criterioFonte)
dadosEmpenhos = fonteEmpenhos.busca(campos: camposEmpenhos, criterio: criterio)

idsEmpenhos = dadosEmpenhos*.id;
mapEmpenhos = dadosEmpenhos.groupBy{it.id.toString()}

//@CON29189 - Adicionado filtro exercício, para restrição do período abrangendo multiplos exercício (data inicial e final)

valorEmpenhadoBruto = 0.0;
valorEmpenhadoAnulado = 0.0;
valorLiquidadoBruto = 0.0;
valorLiquidadoAnulado = 0.0;
valorBaixadoBruto = 0.0;
valorBaixadoAnulado = 0.0;
valorRetidoBruto = 0.0;
valorRetidoAnulado = 0.0;
valorPagoRestosPagarProcessados = 0.0;
valorPagoRestosPagarNaoProcessados = 0.0;
valorPagoAnuladoRestosPagarProcessados = 0.0;
valorPagoAnuladoRestosPagarNaoProcessados = 0.0;
valorAnulacaoEmpenho = 0.0;
saldoBaixado = 0.0;
saldoAnulado = 0.0;
saldoPagar = 0.0;


if(conta){
  //FONTE PARA PEGAR A CONTA BANCARIA DA BAIXA
  fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
  camposPag = "entidade.id,baixa(contaBancariaEntidade(id,conta(numero, digito, id))), empenho(id)";  
  
  if(entidade) { 
    entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
    criterioPagEmpenhos = "entidade.id in ($entidade)"; 
  }
  criterioPagEmpenhos+= " and baixa.contaBancariaEntidade.id in ($conta) and data <=$dataFim and data >= $dataIni";
  
  dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: camposPag, criterio: criterioPagEmpenhos).findAll{0 < 1};  
    }

switch(ordena){
  case "EMPENHO": ordenacaoFonte = "entidade.id asc, dataMovimentacao asc, empenho.id asc"; break;
  case "ELEMENTO": ordenacaoFonte = "entidade.id asc, dataMovimentacao asc, empenho.id asc"; break;
  case "RECURSO": ordenacaoFonte = "entidade.id asc, dataMovimentacao asc, empenho.id asc"; break;  
}

arrayEmp = [].toSet()  // armazena os ids de empenhos para que seja novamente batido na fonte de dados  para buscar os saldos corretos dos empenhos
if(idsEmpenhos && idsEmpenhos.size() > 0) {
  
  // OTIMIZAÇÃO: Lotes de 200 e filtros de data otimizados
  for(ids in idsEmpenhos.unique().collate(200)) {
    // Critério simplificado para movimentacaoContabilEmpenho
    // Usar apenas campos que existem nesta tabela
    criterioMovimentacao = "empenho.id in (${ids.join(',')})"
    if(isEmissao){ 
    	criterioMovimentacao += " and (empenho.data >= $dataIni and empenho.data <= $dataFim)";
  	}else{
    	//dataInicial = Datas.data(anoDataIni,1,1).formatar('yyyy-MM-dd');
        //criterioMovimentacao += " and (dataMovimentacao >= $dataInicial and dataMovimentacao <= $dataFim)";
        criterioMovimentacao += " and (dataMovimentacao >= $dataIni and dataMovimentacao <= $dataFim)";
  	}

    //criterioMovimentacao += " and dataMovimentacao >= $dataIni and dataMovimentacao <= $dataFim"
    
    if(!isEmissao){ 
      // Filtro já aplicado acima
    }
    percorrer(fonteMovimentoEmpenho.busca(campos:camposFonte, criterio:criterioMovimentacao, ordenacao: ordenacaoFonte)){ emp ->   
      //Condição que confere o marcador
      empenho = mapEmpenhos[emp.empenho.id.toString()][0];
      
      if(identificador && !(empenho.identificador in identificador)) {
        continuar();
      }
      
      idEmpenho = empenho.id;
      if(!isEmissao && empenho.data < emp.dataMovimentacao) {
        arrayEmp << idEmpenho // armazena os ids de empenhos para que seja novamente batido na fonte de dados  para buscar os saldos corretos dos empenhos
        //arrayEmp = arrayEmp.unique()
      }
      saldoBaixado = 0.0;
      saldoAnulado = 0.0;
      saldoPagar = 0.0;
      idEntidade = emp.entidade.id;
      nomeEntidade = emp.entidade.nome;
      numeroEmpenho = empenho.numeroCadastro.numero;
      anoEmpenho = empenho.exercicio.ano;
      tipoEmpenho = empenho.tipo;
      especificacao = empenho.especificacao;
      numProcessoEmpenho = empenho.processoAdministrativo.numeroProcesso?:"";
      anoProcessoEmpenho = empenho.processoAdministrativo.anoProcesso?:"";
      if(numProcessoEmpenho){    
        proc = numProcessoEmpenho+"/"+anoProcessoEmpenho;
      }else{
        proc = "";
      }
      SF = empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento?:empenho.contrato.numeroSolicitacaoFornecimento?:"";
      data = empenho.data;
      numContaCredor = empenho.contaBancariaCredor.conta.numero;
      digContaCredor = empenho.contaBancariaCredor.conta.digito;
      if(digContaCredor){
        ContaCredor = numContaCredor+"-"+digContaCredor
      }else{
        ContaCredor = numContaCredor
      }
      entidadeNumero  = emp.entidade.id
      entidadeDespesa = emp.entidade.nome
      numFuncao = empenho.despesa.funcao.numero;
      descFuncao = empenho.despesa.funcao.descricao;
      numSubfuncao = empenho.despesa.subfuncao.numero;
      descSubFuncao = empenho.despesa.subfuncao.descricao;
      numPrograma = empenho.despesa.programa.numero;
      descPrograma = empenho.despesa.programa.descricao;
      numFuncional = numFuncao+"."+numSubfuncao+"."+numPrograma;  
      numRecurso = utilitarios.formatarCampo(mascaraRecurso,empenho.recursoVinculo.recurso.numero);
      descRecurso = empenho.recursoVinculo.recurso.descricao;
      numRecursoExecutado =       (empenho?.recursoVinculoDetalhamento?.recurso?.numero?:              empenho.recursoVinculo.recurso.numero);
      recursoExecutadoSuperavit = (empenho?.recursoVinculoDetalhamento?.recurso?.superavitFinanceiro?: empenho.recursoVinculo.recurso.superavitFinanceiro);
      descRecursoExecutado = ((recursoExecutadoSuperavit == true ? "(SF) - " : "" ) + (empenho.recursoVinculoDetalhamento.recurso.descricao != "" ? empenho.recursoVinculoDetalhamento.recurso.descricao : empenho.recursoVinculo.recurso.descricao));
      numAcao = getAcaoFormatada(empenho.despesa.acao.numero);
      descAcao = empenho.despesa.acao.descricao;
      numDespesa = empenho.despesa.numero;
      numNaturezaDesp = empenho.despesa.natureza.numero;
      descNaturezaDesp = empenho.despesa.natureza.descricao;
      numNaturezaEmp = empenho.natureza.numero;
      descNaturezaEmp = empenho.natureza.descricao;
      
      if(empenho.despesa.organograma.nivel == 2){
        numOrganogramaPai = empenho.despesa.organograma.organogramaPai.numero;
        descOrganogramaPai = empenho.despesa.organograma.organogramaPai.descricao;
        numOrganogramaSegundo = empenho.despesa.organograma.numero;
        descOrganogramaSegundo = empenho.despesa.organograma.descricao;
        numOrganogramaTerceiro = ""
        descOrganogramaTerceiro = ""
        numOrganogramaQuarto = ""
        descOrganogramaQuarto = ""
      }else if(empenho.despesa.organograma.nivel == 3){
        numOrganogramaPai = empenho.despesa.organograma.organogramaPai.organogramaPai.numero ;
        descOrganogramaPai = empenho.despesa.organograma.organogramaPai.organogramaPai.descricao ;
        numOrganogramaSegundo = empenho.despesa.organograma.organogramaPai.numero;
        descOrganogramaSegundo = empenho.despesa.organograma.organogramaPai.descricao;
        numOrganogramaTerceiro = empenho.despesa.organograma.numero;
        descOrganogramaTerceiro = empenho.despesa.organograma.descricao;
        numOrganogramaQuarto = ""
        descOrganogramaQuarto = ""
      }else if(empenho.despesa.organograma.nivel == 4){
        numOrganogramaPai = empenho.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.numero ;
        descOrganogramaPai = empenho.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.descricao ;
        numOrganogramaSegundo = empenho.despesa.organograma.organogramaPai.organogramaPai.numero;
        descOrganogramaSegundo = empenho.despesa.organograma.organogramaPai.organogramaPai.descricao;
        numOrganogramaTerceiro = empenho.despesa.organograma.organogramaPai.numero;
        descOrganogramaTerceiro = empenho.despesa.organograma.organogramaPai.descricao;
        numOrganogramaQuarto = empenho.despesa.organograma.numero;
        descOrganogramaQuarto = empenho.despesa.organograma.descricao;
      }    
      
      //numNaturezaEmp = utilitarios.formatarCampo(mascaraNaturezaDespesa,empenho.natureza.numero);
      idCredor = empenho?.credor?.id?:0;
      nomeCredor = empenho?.credor?.nome?:"";
      valorEmpenhadoBruto = emp.valorEmpenhadoBruto //((emp.valorEmpenhadoBruto != 0.00) ?  emp.valorEmpenhadoBruto : empenho.valor);
      valorEmpenhadoAnulado = emp.valorEmpenhadoAnulado;
      valorLiquidadoBruto = emp.valorLiquidadoBruto;
      valorLiquidadoAnulado = emp.valorLiquidadoAnulado;
      valorBaixadoBruto = emp.valorBaixadoBruto;
      valorBaixadoAnulado = emp.valorBaixadoAnulado;
      valorRetidoBruto = emp.valorRetidoBruto;
      valorRetidoAnulado = emp.valorRetidoAnulado;
      valorPagoRestosPagarProcessados = emp.valorPagoRestosPagarProcessados;
      valorPagoRestosPagarNaoProcessados = emp.valorPagoRestosPagarNaoProcessados;
      valorPagoAnuladoRestosPagarProcessados = emp.valorPagoAnuladoRestosPagarProcessados;
      valorPagoAnuladoRestosPagarNaoProcessados = emp.valorPagoAnuladoRestosPagarNaoProcessados;
      
      param = [
        entidadeNumero : entidadeNumero,
        entidadeDespesa : entidadeDespesa,
        numDespesa      : numDespesa,
        numOrganogramaPai  : numOrganogramaPai,
        descOrganogramaPai : descOrganogramaPai,
        numOrganogramaSegundo : numOrganogramaSegundo,
        descOrganogramaSegundo : descOrganogramaSegundo,
        numOrganogramaTerceiro : numOrganogramaTerceiro,
        descOrganogramaTerceiro : descOrganogramaTerceiro,
        numOrganogramaQuarto : numOrganogramaQuarto,
        descOrganogramaQuarto : descOrganogramaQuarto,
        numFuncao       : numFuncao,
        descFuncao      : descFuncao,
        numSubFuncao    : numSubfuncao,
        descSubFuncao   : descSubFuncao,
        numPrograma     : numPrograma,
        descPrograma    : descPrograma,
        numAcao         : numAcao,
        descAcao        : descAcao,
        numNaturezaDesp : numNaturezaDesp,
        descNaturezaDesp : descNaturezaDesp,
        numNaturezaEmp : numNaturezaEmp,
        descNaturezaEmp : descNaturezaEmp,
        numRecurso : numRecurso,
        descRecurso : descRecurso,
        numRecursoExecutado   : numRecursoExecutado,
        descRecursoExecutado  : descRecursoExecutado,
        mascaraOrganograma : mascaraOrganograma,
        mascaraNaturezaDespesa : mascaraNaturezaDespesa,
        mascaraRecurso : mascaraRecurso,
        idCredor : idCredor,
        nomeCredor : nomeCredor
      ]
      if(emp.tipoRegistro == "RESTO"){
        valorRetidoBruto = 0.0
        valorRetidoAnulado = 0.0;
      }
      
      saldoBaixado = (valorBaixadoBruto + valorPagoRestosPagarProcessados + valorPagoRestosPagarNaoProcessados + valorRetidoBruto);
      saldoAnulado = (valorBaixadoAnulado + valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarNaoProcessados + valorRetidoAnulado);
      saldoPagar = (valorEmpenhadoBruto - valorEmpenhadoAnulado) - (saldoBaixado - saldoAnulado);
      
      contaId = 0;
      if(conta){ contaId = dadosPagamentosEmpenhos.find{k -> k.empenho.id == idEmpenho}?.baixa?.contaBancariaEntidade?.id?:0}
      
      // Alimenta a quebra da listagem
      quebraChave = "";
      quebraDescricao = "";
      defquebra = defineQuebra(p_quebra,param);
      quebraChave = defquebra.quebra
      quebraDescricao = defquebra.descricao
      // segunda quebra
      segundaQuebraChave = "";
      segundaQuebraDescricao = "";
      if(isSegundaQuebra) { // verifica se existe segunda quebra para entrar aqui
        defquebra = defineQuebra(p_segunda_quebra,param);
        segundaQuebraChave = defquebra.quebra
        segundaQuebraDescricao = defquebra.descricao
      }
      // terceira quebra
      terceiraQuebraChave = "";
      terceiraQuebraDescricao = "";
      if(isTerceiraQuebra) { // verifica se existe segunda quebra para entrar aqui
        defquebra = defineQuebra(p_terceira_quebra,param);
        terceiraQuebraChave = defquebra.quebra
        terceiraQuebraDescricao = defquebra.descricao
      }
      
      grupo = [
        idEmpenho: idEmpenho,
        contaId: contaId,
      ];
      // incrementando o agrupamento caso necessário
      if(isPrimeiraQuebra){
        grupo << [quebra : quebraChave, descricaoQuebra: quebraDescricao]
      }
      if(isSegundaQuebra){
        grupo << [segundaQuebra: segundaQuebraChave , descricaoSegundaQuebra: segundaQuebraDescricao]
      }
      if(isTerceiraQuebra){
        grupo << [terceiraQuebra: terceiraQuebraChave , descricaoTerceiraQuebra: terceiraQuebraDescricao]
      }
      
      if(mapa[grupo]) {
        mapa[grupo] << [
          valorEmpenhadoBruto: mapa[grupo].valorEmpenhadoBruto + valorEmpenhadoBruto,
          valorEmpenhadoAnulado: mapa[grupo].valorEmpenhadoAnulado + valorEmpenhadoAnulado,
          valorLiquidadoBruto: mapa[grupo].valorLiquidadoBruto + valorLiquidadoBruto,
          valorLiquidadoAnulado: mapa[grupo].valorLiquidadoAnulado + valorLiquidadoAnulado,
          valorBaixadoBruto: mapa[grupo].valorBaixadoBruto + valorBaixadoBruto,
          valorBaixadoAnulado: mapa[grupo].valorBaixadoAnulado + valorBaixadoAnulado,
          valorRetidoBruto: mapa[grupo].valorRetidoBruto + valorRetidoBruto,
          valorRetidoAnulado: mapa[grupo].valorRetidoAnulado + valorRetidoAnulado,
          valorPagoRestosPagarProcessados: mapa[grupo].valorPagoRestosPagarProcessados + valorPagoRestosPagarProcessados,
          valorPagoRestosPagarNaoProcessados: mapa[grupo].valorPagoRestosPagarNaoProcessados + valorPagoRestosPagarNaoProcessados,
          valorPagoAnuladoRestosPagarProcessados: mapa[grupo].valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarProcessados,
          valorPagoAnuladoRestosPagarNaoProcessados: mapa[grupo].valorPagoAnuladoRestosPagarNaoProcessados + valorPagoAnuladoRestosPagarNaoProcessados,
          saldoBaixado: mapa[grupo].saldoBaixado + saldoBaixado,
          saldoAnulado: mapa[grupo].saldoAnulado + saldoAnulado,
          saldoPagar: mapa[grupo].saldoPagar + saldoPagar
        ];
      } else {
        mapa[grupo] = [
          idEntidade: idEntidade,
          nomeEntidade: nomeEntidade,
          numeroEmpenho: numeroEmpenho,
          anoEmpenho: anoEmpenho,
          tipoEmpenho: tipoEmpenho,
          especificacao: especificacao,
          numProcesso: numProcessoEmpenho,
          anoProcesso: anoProcessoEmpenho,
          proc: proc,
          SF: SF,
          data : data,
          numContaCredor : numContaCredor,
          digContaCredor : digContaCredor,
          ContaCredor: ContaCredor,
          contaId: contaId,
          numFuncao : numFuncao,
          numSubfuncao : numSubfuncao,
          numPrograma : numPrograma,
          numFuncional: numFuncional,
          numRecurso : utilitarios.formatarCampo(mascaraRecurso,numRecursoExecutado),
          numAcao : numAcao,
          numDespesa : numDespesa,
          numNaturezaDesp : numNaturezaDesp,
          numNaturezaEmp : numNaturezaEmp,
          idCredor : idCredor,
          idEmpenho : idEmpenho,
          nomeCredor : nomeCredor,
          valorEmpenhadoBruto : valorEmpenhadoBruto,
          valorEmpenhadoAnulado : valorEmpenhadoAnulado,
          valorLiquidadoBruto : valorLiquidadoBruto,
          valorLiquidadoAnulado : valorLiquidadoAnulado,
          valorBaixadoBruto : valorBaixadoBruto,
          valorBaixadoAnulado : valorBaixadoAnulado,
          valorRetidoBruto : valorRetidoBruto,
          valorRetidoAnulado : valorRetidoAnulado,
          valorPagoRestosPagarProcessados : valorPagoRestosPagarProcessados,
          valorPagoRestosPagarNaoProcessados : valorPagoRestosPagarNaoProcessados,
          valorPagoAnuladoRestosPagarProcessados : valorPagoAnuladoRestosPagarProcessados,
          valorPagoAnuladoRestosPagarNaoProcessados : valorPagoAnuladoRestosPagarNaoProcessados,
          saldoBaixado : saldoBaixado,
          saldoAnulado : saldoAnulado,
          saldoPagar  : saldoPagar
        ];    
      }  
    }//percorrer
    //}//Fim paginação
  }
}

// buscando alimenando os saldos anteriores... 
if(!isEmissao){
  // OTIMIZAÇÃO: Lotes de 500 (mais conservador que 1000 para tabela padrão)
  for(getPage in arrayEmp.collate(500)){
    idPage = getPage.join(",")
    dataInicial = Datas.data(anoDataIni,1,1).formatar('yyyy-MM-dd');
    
    // Critério simplificado para movimentações
    criterioMovimentacao = "empenho.id in ($idPage)" 
    criterioMovimentacao += " and dataMovimentacao >= $dataInicial and dataMovimentacao < $dataIni"
    
    for(emp in fonteMovimentoEmpenho.busca(campos:camposFonte, criterio:criterioMovimentacao, ordenacao: ordenacaoFonte)){ 
      idEmpenho = empenho.id;
      idEntidade = emp.entidade.id;
      numeroEmpenho = empenho.numeroCadastro.numero;
      anoEmpenho = empenho.exercicio.ano;
      saldoBaixado = 0.0;
      saldoAnulado = 0.0;
      saldoPagar = 0.0;
      valorEmpenhadoBruto = emp.valorEmpenhadoBruto //((emp.valorEmpenhadoBruto != 0.00) ?  emp.valorEmpenhadoBruto : empenho.valor);
      valorEmpenhadoAnulado = emp.valorEmpenhadoAnulado;
      valorLiquidadoBruto = emp.valorLiquidadoBruto;
      valorLiquidadoAnulado = emp.valorLiquidadoAnulado;
      valorBaixadoBruto = emp.valorBaixadoBruto;
      valorBaixadoAnulado = emp.valorBaixadoAnulado;
      valorRetidoBruto = emp.valorRetidoBruto;
      valorRetidoAnulado = emp.valorRetidoAnulado;
      valorPagoRestosPagarProcessados = emp.valorPagoRestosPagarProcessados;
      valorPagoRestosPagarNaoProcessados = emp.valorPagoRestosPagarNaoProcessados;
      valorPagoAnuladoRestosPagarProcessados = emp.valorPagoAnuladoRestosPagarProcessados;
      valorPagoAnuladoRestosPagarNaoProcessados = emp.valorPagoAnuladoRestosPagarNaoProcessados;
      
      entidadeNumero  = emp.entidade.id
      entidadeDespesa = emp.entidade.nome
      numFuncao = empenho.despesa.funcao.numero;
      descFuncao = empenho.despesa.funcao.descricao;
      numSubfuncao = empenho.despesa.subfuncao.numero;
      descSubFuncao = empenho.despesa.subfuncao.descricao;
      numPrograma = empenho.despesa.programa.numero;
      descPrograma = empenho.despesa.programa.descricao;
      numFuncional = numFuncao+"."+numSubfuncao+"."+numPrograma;  
      numRecurso = utilitarios.formatarCampo(mascaraRecurso,empenho.recursoVinculo.recurso.numero);
      descRecurso = empenho.recursoVinculo.recurso.descricao;
      umRecursoExecutado =       (empenho?.recursoVinculoDetalhamento?.recurso?.numero?:              empenho.recursoVinculo.recurso.numero);
      recursoExecutadoSuperavit = (empenho?.recursoVinculoDetalhamento?.recurso?.superavitFinanceiro?: empenho.recursoVinculo.recurso.superavitFinanceiro);
      descRecursoExecutado = ((recursoExecutadoSuperavit == true ? "(SF) - " : "" ) + (empenho.recursoVinculoDetalhamento.recurso.descricao != "" ? empenho.recursoVinculoDetalhamento.recurso.descricao : empenho.recursoVinculo.recurso.descricao));
      numAcao = getAcaoFormatada(empenho.despesa.acao.numero);
      descAcao = empenho.despesa.acao.descricao;
      numDespesa = empenho.despesa.numero;
      numNaturezaDesp = empenho.despesa.natureza.numero;
      descNaturezaDesp = empenho.despesa.natureza.descricao;
      numNaturezaEmp = empenho.natureza.numero;
      descNaturezaEmp = empenho.natureza.descricao;
      if(empenho.despesa.organograma.nivel == 2){
        numOrganogramaPai = empenho.despesa.organograma.organogramaPai.numero;
        descOrganogramaPai = empenho.despesa.organograma.organogramaPai.descricao;
        numOrganogramaSegundo = empenho.despesa.organograma.numero;
        descOrganogramaSegundo = empenho.despesa.organograma.descricao;
        numOrganogramaTerceiro = ""
        descOrganogramaTerceiro = ""
        numOrganogramaQuarto = ""
        descOrganogramaQuarto = ""
      }else if(empenho.despesa.organograma.nivel == 3){
        numOrganogramaPai = empenho.despesa.organograma.organogramaPai.organogramaPai.numero ;
        descOrganogramaPai = empenho.despesa.organograma.organogramaPai.organogramaPai.descricao ;
        numOrganogramaSegundo = empenho.despesa.organograma.organogramaPai.numero;
        descOrganogramaSegundo = empenho.despesa.organograma.organogramaPai.descricao;
        numOrganogramaTerceiro = empenho.despesa.organograma.numero;
        descOrganogramaTerceiro = empenho.despesa.organograma.descricao;
        numOrganogramaQuarto = ""
        descOrganogramaQuarto = ""
      }else if(empenho.despesa.organograma.nivel == 4){
        numOrganogramaPai = empenho.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.numero ;
        descOrganogramaPai = empenho.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.descricao ;
        numOrganogramaSegundo = empenho.despesa.organograma.organogramaPai.organogramaPai.numero;
        descOrganogramaSegundo = empenho.despesa.organograma.organogramaPai.organogramaPai.descricao;
        numOrganogramaTerceiro = empenho.despesa.organograma.organogramaPai.numero;
        descOrganogramaTerceiro = empenho.despesa.organograma.organogramaPai.descricao;
        numOrganogramaQuarto = empenho.despesa.organograma.numero;
        descOrganogramaQuarto = empenho.despesa.organograma.descricao;
      }
      
      param = [
        entidadeNumero : entidadeNumero,
        entidadeDespesa : entidadeDespesa,
        numDespesa      : numDespesa,
        numOrganogramaPai  : numOrganogramaPai,
        descOrganogramaPai : descOrganogramaPai,
        numOrganogramaSegundo : numOrganogramaSegundo,
        descOrganogramaSegundo : descOrganogramaSegundo,
        numOrganogramaTerceiro : numOrganogramaTerceiro,
        descOrganogramaTerceiro : descOrganogramaTerceiro,
        numOrganogramaQuarto : numOrganogramaQuarto,
        descOrganogramaQuarto : descOrganogramaQuarto,
        numFuncao       : numFuncao,
        descFuncao      : descFuncao,
        numSubFuncao    : numSubfuncao,
        descSubFuncao   : descSubFuncao,
        numPrograma     : numPrograma,
        descPrograma    : descPrograma,
        numAcao         : numAcao,
        descAcao        : descAcao,
        numNaturezaDesp : numNaturezaDesp,
        descNaturezaDesp : descNaturezaDesp,
        numNaturezaEmp : numNaturezaEmp,
        descNaturezaEmp : descNaturezaEmp,
        numRecurso : numRecurso,
        descRecurso : descRecurso,
        numRecursoExecutado   : numRecursoExecutado,
        descRecursoExecutado  : descRecursoExecutado,
        mascaraOrganograma : mascaraOrganograma,
        mascaraNaturezaDespesa : mascaraNaturezaDespesa,
        mascaraRecurso : mascaraRecurso
      ]
      
      
      if(emp.tipoRegistro == "RESTO"){
        valorRetidoBruto = 0.0
        valorRetidoAnulado = 0.0;
      }
      
      saldoBaixado = (valorBaixadoBruto + valorPagoRestosPagarProcessados + valorPagoRestosPagarNaoProcessados + valorRetidoBruto);
      saldoAnulado = (valorBaixadoAnulado + valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarNaoProcessados + valorRetidoAnulado);
      saldoPagar = (valorEmpenhadoBruto - valorEmpenhadoAnulado) - (saldoBaixado - saldoAnulado);
      
      contaId = 0;
      if(conta){ contaId = dadosPagamentosEmpenhos.find{k -> k.empenho.id == idEmpenho}?.baixa?.contaBancariaEntidade?.id?:0}
      // Alimenta a quebra da listagem
      quebraChave = "";
      quebraDescricao = "";
      defquebra = defineQuebra(p_quebra,param);
      quebraChave = defquebra.quebra
      quebraDescricao = defquebra.descricao
      // segunda quebra
      segundaQuebraChave = "";
      segundaQuebraDescricao = "";
      if(isSegundaQuebra) { // verifica se existe segunda quebra para entrar aqui
        defquebra = defineQuebra(p_segunda_quebra,param);
        segundaQuebraChave = defquebra.quebra
        segundaQuebraDescricao = defquebra.descricao
      }
      // terceira quebra
      terceiraQuebraChave = "";
      terceiraQuebraDescricao = "";
      if(isTerceiraQuebra) { // verifica se existe segunda quebra para entrar aqui
        defquebra = defineQuebra(p_terceira_quebra,param);
        terceiraQuebraChave = defquebra.quebra
        terceiraQuebraDescricao = defquebra.descricao
      }
      
      grupo = [
        idEmpenho: idEmpenho,
        contaId: contaId,
      ];
      // incrementando o agrupamento caso necessário
      if(isPrimeiraQuebra){
        grupo <<  [quebra : quebraChave, descricaoQuebra: quebraDescricao]
      }
      if(isSegundaQuebra){
        grupo <<  [segundaQuebra: segundaQuebraChave , descricaoSegundaQuebra: segundaQuebraDescricao]
      }
      if(isTerceiraQuebra){
        grupo <<  [terceiraQuebra: terceiraQuebraChave , descricaoTerceiraQuebra: terceiraQuebraDescricao]
      }
      
      if(mapa[grupo]) {
        mapa[grupo] << [
          valorEmpenhadoBruto: mapa[grupo].valorEmpenhadoBruto + valorEmpenhadoBruto,
          valorEmpenhadoAnulado: mapa[grupo].valorEmpenhadoAnulado + valorEmpenhadoAnulado,
          valorLiquidadoBruto: mapa[grupo].valorLiquidadoBruto + valorLiquidadoBruto,
          valorLiquidadoAnulado: mapa[grupo].valorLiquidadoAnulado + valorLiquidadoAnulado,
          valorBaixadoBruto: mapa[grupo].valorBaixadoBruto + valorBaixadoBruto,
          valorBaixadoAnulado: mapa[grupo].valorBaixadoAnulado + valorBaixadoAnulado,
          valorRetidoBruto: mapa[grupo].valorRetidoBruto + valorRetidoBruto,
          valorRetidoAnulado: mapa[grupo].valorRetidoAnulado + valorRetidoAnulado,
          valorPagoRestosPagarProcessados: mapa[grupo].valorPagoRestosPagarProcessados + valorPagoRestosPagarProcessados,
          valorPagoRestosPagarNaoProcessados: mapa[grupo].valorPagoRestosPagarNaoProcessados + valorPagoRestosPagarNaoProcessados,
          valorPagoAnuladoRestosPagarProcessados: mapa[grupo].valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarProcessados,
          valorPagoAnuladoRestosPagarNaoProcessados: mapa[grupo].valorPagoAnuladoRestosPagarNaoProcessados + valorPagoAnuladoRestosPagarNaoProcessados,
          saldoBaixado: mapa[grupo].saldoBaixado + saldoBaixado,
          saldoAnulado: mapa[grupo].saldoAnulado + saldoAnulado,
          saldoPagar: mapa[grupo].saldoPagar + saldoPagar
        ];
      }
    }
  }
}

if(conta){
  mapaAux = mapa.findAll{a -> a.key.get("contaId") != 0};
    }else{
  mapaAux = mapa;
}

switch(emitirPor){
  case "EMPENHO":
  mapaFin = mapaAux;
  break;  
  case "PAGOS":
  mapaFin = mapaAux.findAll{a -> a.value.get("saldoPagar") == 0}; 
    break;
  case "PAGAR":
  mapaFin = mapaAux.findAll{a -> a.value.get("saldoPagar") != 0}; 
    break;
  case "LIQUIDAR":
  mapaFin = mapaAux.findAll{a -> ((a.value.get("valorEmpenhadoBruto") - a.value.get("valorEmpenhadoAnulado")) - (a.value.get("valorLiquidadoBruto") - a.value.get("valorLiquidadoAnulado"))) != 0}; 
    break;
}  

q1 = (isPrimeiraQuebra == true) ? descquebra(p_quebra) : ''
q2 = (isSegundaQuebra == true) ? descquebra(p_segunda_quebra) : ''
q3 = (isTerceiraQuebra == true) ? descquebra(p_terceira_quebra) : ''

mapaFin.each { k, v ->
  se(solicitacaoFornecimento != null){
    se(v.SF in p_solicitacaoFornecimento ){
      fonte.inserirLinha([
        quebra: k?.quebra?:'',
        descricaoQuebra: k?.descricaoQuebra?:'',
        segundaQuebra: k?.segundaQuebra?:'',
        descricaoSegundaQuebra: k?.descricaoSegundaQuebra?:'',
        terceiraQuebra: k?.terceiraQuebra?:'',
        descricaoTerceiraQuebra: k?.descricaoTerceiraQuebra?:'',
        isPrimeiraQuebra :  isPrimeiraQuebra,
        isSegundaQuebra : isSegundaQuebra,
        isTerceiraQuebra : isTerceiraQuebra,
        q1 : q1,
        q2 : q2,
        q3 : q3,
        idEntidade : v.idEntidade,
        nomeEntidade : v.nomeEntidade,
        numeroEmpenho : Integer.valueOf(String.valueOf(v.numeroEmpenho)),
        anoEmpenho : v.anoEmpenho,
        tipoEmpenho : v.tipoEmpenho,
        especificacao : v.especificacao,
        numProcesso: v.numProcesso,
        anoProcesso: v.anoProcesso,
        proc : v.proc,
        SF: v.SF,
        data : v.data,
        numContaCredor : v.numContaCredor,
        digContaCredor : v.digContaCredor,
        ContaCredor: v.ContaCredor,
        numFuncao : v.numFuncao,
        numSubfuncao : v.numSubfuncao,
        numPrograma : v.numPrograma,
        numFuncional: v.numFuncional,
        numRecurso : v.numRecurso,
        numAcao : v.numAcao,
        numDespesa : v.numDespesa,
        numNaturezaDesp : v.numNaturezaDesp,
        numNaturezaEmp : v.numNaturezaEmp,
        idCredor : v.idCredor,
        idEmpenho : Integer.valueOf(String.valueOf(k.idEmpenho)),
        nomeCredor : v.nomeCredor,
        valorEmpenhadoBruto : v.valorEmpenhadoBruto,
        valorEmpenhadoAnulado : v.valorEmpenhadoAnulado,
        valorLiquidadoBruto : v.valorLiquidadoBruto,
        valorLiquidadoAnulado : v.valorLiquidadoAnulado,
        valorBaixadoBruto : v.valorBaixadoBruto,
        valorBaixadoAnulado : v.valorBaixadoAnulado,
        valorRetidoBruto : v.valorRetidoBruto,
        valorRetidoAnulado : v.valorRetidoAnulado,
        valorPagoRestosPagarProcessados : v.valorPagoRestosPagarProcessados,
        valorPagoRestosPagarNaoProcessados : v.valorPagoRestosPagarNaoProcessados,
        valorPagoAnuladoRestosPagarProcessados : v.valorPagoAnuladoRestosPagarProcessados,
        valorPagoAnuladoRestosPagarNaoProcessados : v.valorPagoAnuladoRestosPagarNaoProcessados,
        valorAnulacaoEmpenho : v.valorAnulacaoEmpenho,
        saldoBaixado : v.saldoBaixado,
        saldoAnulado : v.saldoAnulado,
        saldoPagar : v.saldoPagar,
        listaAssinaturas: listaAssinaturas,
        siaficIdentificacao: siaficIdentificacao
      ]); // finaliza a inserção das linhas
    }
  }senao{
    fonte.inserirLinha([
      quebra: k?.quebra?:'',
      descricaoQuebra: k?.descricaoQuebra?:'',
      segundaQuebra: k?.segundaQuebra?:'',
      descricaoSegundaQuebra: k?.descricaoSegundaQuebra?:'',
      terceiraQuebra: k?.terceiraQuebra?:'',
      descricaoTerceiraQuebra: k?.descricaoTerceiraQuebra?:'',
      isPrimeiraQuebra :  isPrimeiraQuebra,
      isSegundaQuebra : isSegundaQuebra,
      isTerceiraQuebra : isTerceiraQuebra,
      q1 : q1,
      q2 : q2,
      q3 : q3,
      idEntidade : v.idEntidade,
      nomeEntidade : v.nomeEntidade,
      numeroEmpenho : Integer.valueOf(String.valueOf(v.numeroEmpenho)),
      anoEmpenho : v.anoEmpenho,
      tipoEmpenho : v.tipoEmpenho,
      especificacao : v.especificacao,
      numProcesso: v.numProcesso,
      anoProcesso: v.anoProcesso,
      proc : v.proc,
      SF: v.SF,
      data : v.data,
      numContaCredor : v.numContaCredor,
      digContaCredor : v.digContaCredor,
      ContaCredor: v.ContaCredor,
      numFuncao : v.numFuncao,
      numSubfuncao : v.numSubfuncao,
      numPrograma : v.numPrograma,
      numFuncional: v.numFuncional,
      numRecurso : v.numRecurso,
      numAcao : v.numAcao,
      numDespesa : v.numDespesa,
      numNaturezaDesp : v.numNaturezaDesp,
      numNaturezaEmp : v.numNaturezaEmp,
      idCredor : v.idCredor,
      idEmpenho : Integer.valueOf(String.valueOf(k.idEmpenho)),
      nomeCredor : v.nomeCredor,
      valorEmpenhadoBruto : v.valorEmpenhadoBruto,
      valorEmpenhadoAnulado : v.valorEmpenhadoAnulado,
      valorLiquidadoBruto : v.valorLiquidadoBruto,
      valorLiquidadoAnulado : v.valorLiquidadoAnulado,
      valorBaixadoBruto : v.valorBaixadoBruto,
      valorBaixadoAnulado : v.valorBaixadoAnulado,
      valorRetidoBruto : v.valorRetidoBruto,
      valorRetidoAnulado : v.valorRetidoAnulado,
      valorPagoRestosPagarProcessados : v.valorPagoRestosPagarProcessados,
      valorPagoRestosPagarNaoProcessados : v.valorPagoRestosPagarNaoProcessados,
      valorPagoAnuladoRestosPagarProcessados : v.valorPagoAnuladoRestosPagarProcessados,
      valorPagoAnuladoRestosPagarNaoProcessados : v.valorPagoAnuladoRestosPagarNaoProcessados,
      valorAnulacaoEmpenho : v.valorAnulacaoEmpenho,
      saldoBaixado : v.saldoBaixado,
      saldoAnulado : v.saldoAnulado,
      saldoPagar : v.saldoPagar,
      listaAssinaturas: listaAssinaturas, 
      siaficIdentificacao: siaficIdentificacao
    ]); // finaliza a inserção das linhas
  }  
}

// retornar fonte de dados
retornar fonte
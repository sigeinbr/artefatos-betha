// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

def descquebra = { quebra ->
  desc = ""
  switch (quebra) {
    case "QO_N1" : desc = "Organograma Nível 1"; break;
    case "QO_N2": desc = "Organograma Nível 2"; break;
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
    case "QI" : desc = "Identificador"; break;
    case "QD" : desc = "Número Despesa"; break;
    case "QDT" : desc = "Data"; break;
    case "QTP" : desc = "Tipo"; break;
    case "QEX" : desc = "Exercício"; break; // [AGENTE] quebra por ano de origem do resto
  }
  return desc
}

def defineQuebra = { p_p_quebra,params ->
  quebra = []
  switch (p_p_quebra) {
    case "QO_N1":
    numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganogramaPai)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descOrganogramaPai
    ]
    break; //Quebra por - Organograma Primiero Nivel
    case "QO_N2":
    numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganograma)
    quebra = [
      quebra : numeroFormatado ,
      descricao : params.descOrganograma
    ]
    break; //Quebra por - Organograma Segundo Nivel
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
      quebra : params.entidadeId,
      descricao : params.entidadeNome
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
    numeroFormatado = utilitarios.formatarCampo(params.mascaraRecurso, params.numRecurso.replace(".",""))
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descRecurso
    ]
    break; //Quebra por  - Recurso (LOA)
    case "QRE":
    if(params.numRecursoExecutado != "0"){
      numeroFormatado = utilitarios.formatarCampo(params.mascaraRecurso,params.numRecursoExecutado)
    } else {
      numeroFormatado = params.numRecursoExecutado
    }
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
    case "QI":
    quebra = [
      quebra : params.identificador,
      descricao : "Identificador"
    ]
    break; //Quebra por  - Identificador do empenho
    case "QD":
    quebra = [
      quebra : params.numeroDespesa,
      descricao : "Número da Despesa"
    ]
    break; //Quebra por  - Despesa
    case "QDT":
    quebra = [
      quebra : params.dataEmissao,
      descricao : "Data"
    ]
    break; //Quebra por  - Data
    case "QTP":
    quebra = [
      quebra : params.tipoEmp,
      descricao : "Tipo Empenho"
    ]
    break; //Quebra por  - Tipo do empenho
    case "QEX":
    quebra = [
      quebra : params.anoResto?.toString(),
      descricao : "Exercício"
    ]
    break; //[AGENTE] Quebra por  - Exercício (ano de origem do resto)
  }

  return quebra
}

// função para pegar os dados de comprovantes e de retenções
def GET_COMPRO_RET = { param -> 
  
  def mapLiq = [:]
  def fonteLiq = Dados.contabilidade.v1.liquidacoesEmpenhos 
  def camposFonte = "empenho.id,id,numeroCadastro.numero,valor,data,exercicio.ano"
  def criterioFonte = "data <= $param.data"//"exercicio.ano = $param.exercicio and data <= $param.data"
  if(!param.entidades.isEmpty()){
    criterioFonte += " and entidade.id in (${param.entidades})"
  }

  def liqBuscadas = fonteLiq.busca(campos: camposFonte , criterio: criterioFonte) // [AGENTE] nome próprio para o resultado (o classificador lia groupBy como operação de tema)
  liqBuscadas.groupBy({it.empenho.id}).collect{ emp, liquidacao -> 

    def liq = [:]
    for(it in liquidacao){
      liq[it.id] = [
        numero : it.numeroCadastro.numero,
        valor : it.valor,
        data : it.data,
        comprovantes :[] ,
        retencoes : []
      ]
    }
    if(!liq.isEmpty()){
      mapLiq[emp] = [liquidacoes: liq]
    }
  }

  // busca todos os ids de liquidação necessarios para acessar os comprovantes
  def listLiquidacoesId = []
  for(i in mapLiq.values()){
    for(y in i.values()){
      listLiquidacoesId += y.keySet()
    }
  }

  for(i in listLiquidacoesId.collate(500)){

    def fonteComprovante = Dados.contabilidade.v1.comprovantesLiquidacoes
    camposFonte  = "comprovanteVinculo.comprovante(numero,serie,data,valor,valorDesconto,valorLiquido),comprovanteVinculo.comprovante.tipo.descricao,"
    camposFonte += "comprovanteVinculo.comprovante.credor.nome,"
    camposFonte += "liquidacao.id,liquidacao.empenho.id"
    criterioFonte = "liquidacao.id in (${i.join(',')})"
    for(ln in fonteComprovante.busca( campos: camposFonte , criterio: criterioFonte)){
      def result = mapLiq[ln.liquidacao.empenho.id].liquidacoes[ln.liquidacao.id].comprovantes
      result << [
        numero : ln.comprovanteVinculo.comprovante.numero,
        data : ln.comprovanteVinculo.comprovante.data.formatar('dd/MM/yyyy'),
        credor : ln.comprovanteVinculo.comprovante.credor.nome?:"" ,
        valor : ln.comprovanteVinculo.comprovante.valor
      ]
    }
  }
  return mapLiq
}

def getMapaAnoResto(pAno) {
  configuracoesOrcamentariasAux = utilitarios.configuracoesCloud(pAno).find{it.configuracao == "RECURSO"}

  trocaConfiguracao = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}.id != configuracoesOrcamentariasAux.id
  idRecurso = trocaConfiguracao ? configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"} : configuracoesOrcamentariasAux

  mapaAnoResto[pAno] = [
    trocaConfiguracao: trocaConfiguracao,
    mascara: utilitarios.formatacaoMascara(idRecurso)
  ]
}


//DEFININDO A ESTRUTURA DA FONTE DINAMICA, ESSES CAMPOS IRÃO COMPOR AS FIELDS DO JRXML
esquema = [
  entidadeId: Esquema.caracter,
  naturezaDespesa: Esquema.caracter,
  numeroDespesa: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  empenhoID: Esquema.caracter,
  numeroEmpenho: Esquema.inteiro,
  especificacao: Esquema.caracter,
  anoResto: Esquema.caracter,
  dataEmissao: Esquema.caracter,
  processo: Esquema.caracter, // [AGENTE] número/ano do processo administrativo do empenho
  nomeCredor: Esquema.caracter,
  recursoEmpenho: Esquema.caracter,
  valorInscrito: Esquema.numero,
  valorInscritoProcessado: Esquema.numero,
  valorInscritoNaoProcessado: Esquema.numero,
  valorCancelado: Esquema.numero,
  valorLiquidado: Esquema.numero,
  valorLiquidar: Esquema.numero,
  valorPago: Esquema.numero,
  valorSaldo: Esquema.numero,
  listaComprovantes: Esquema.lista(
    Esquema.objeto([
      numero: Esquema.caracter,
      data: Esquema.caracter,
      credor: Esquema.caracter,
      valor: Esquema.numero
    ])),
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  siaficIdentificacao: Esquema.caracter,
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
];

fonte = Dados.dinamico.v2.novo(esquema);

entidade = parametros.entidades?.valor?:nulo;
dataFinal = parametros.dataFinal?.valor?:nulo;
exercicioFinal = Datas.ano(dataFinal)
mesFinal = dataFinal.mes
dataFinal = dataFinal.format("yyyy-MM-dd");
anoOrigemResto = parametros.anoOrigemResto.valor?:nulo;
numeroOrigemResto = parametros.numeroOrigemResto.valor?:nulo;
p_tipoRecurso      = parametros.p_tipoRecurso?.selecionado?.valor?:null;
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:nulo;
p_nivelRecurso     = (parametros.p_nivelRecurso.valor != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null
p_conteudoNivel    = parametros.p_conteudoNivel?.selecionados?.valor?:null;
recurso = parametros.recurso.valor?:nulo;
credor = parametros.credor.valor?:nulo;
natureza = parametros.natureza?.valor?:null;
listagem  = parametros.listagem?.selecionado?.valor?:"TODOS";
organNum = parametros.organNum?.selecionados?.valor?:nulo;
tipoResto = parametros.tipoResto?.selecionado?.valor?:null;
tipoEmpenho = parametros.tipoEmpenho?.selecionados?.valor?:null;
acao = parametros.acao.selecionados?.valor?:null;
funcao = parametros.funcao.valor?:nulo;
subFuncao = parametros.subFuncao.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:null;
isComprovanteRetencao = parametros.p_comprovante.selecionado.valor;
isComprovanteRetencao = ((isComprovanteRetencao == "SIM") ? true : false);
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_nivelAcao = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null
p_conteudo_acao = parametros?.p_conteudo_acao?.selecionados?.valor?:[]
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[]
p_contrato = parametros?.p_contrato?.selecionados.valor?.collect{ it.toString() }?:[]
p_processo = parametros?.p_processo?.selecionados.valor?.collect{ it.toString() }?:[]

p_quebra         = parametros.p_quebra?.valor?:'';
p_segunda_quebra = parametros.p_segunda_quebra?.valor?:'';
p_terceira_quebra = parametros.p_terceira_quebra?.valor?:'';

if(isComprovanteRetencao){
  def p_params = [
    exercicio : exercicioFinal,
    entidades : (entidade == null) ? [] : entidade,
    data	  : dataFinal,
  ]
  RESULT_GET = GET_COMPRO_RET(p_params)
}

// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)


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


if(p_conteudoNivel != null && p_nivelRecurso == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(recurso != null && p_conteudoNivel != null){ // quando tiver filtro por recurso e por nível deve 
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_nivelRecurso != null && p_conteudoNivel == null){
  suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")
}

// ORGANOGRAMAS
if(p_conteudo_organograma.size() > 0 && p_nivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(organNum != null && p_conteudo_organograma.size() > 0){ // quando tiver filtro por organograma e por nível deve 
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}


if(p_nivelOrganograma){
  filtroListOrg = [];
  def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configOrganograma(id)", criterio : "exercicio.ano in ($anoOrigemResto)", primeiro : true)?.configOrganograma?.id?:null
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
}

// AÇÕES
if(p_conteudo_acao.size() > 0 && p_nivelAcao == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do ação, é necessário selecionar um nível!")
}
if(acao != null && p_conteudo_acao.size() > 0){ // quando tiver filtro por acao e por nível deve 
  suspender("\n[ERRO] - Não podemos aplicar o filtro por ação e por conteúdo do nível de um ação ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}


def filtroListAcao = [];
if(p_nivelAcao){

  listaAnos = anoOrigemResto.split(",")
  listaAnosInteiro = listaAnos.collect {it.toInteger()}
  maiorAno = listaAnosInteiro.max()
  menorAno = listaAnosInteiro.min()

  def idConfigAcao = Dados.contabilidade.v1.acoes.busca(criterio: "ppa.quadrienio.inicio <= $menorAno or ppa.quadrienio.fim >= $maiorAno", campos: "configuracaoAcao(id)", primeiro : true)?.configuracaoAcao?.id?:null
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
}
hasTrocaConfiguracao = false;

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioFinal);
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);

if (anoOrigemResto) {
  anoOrigemResto = anoOrigemResto.split(",")
  temAnoResto = true
} else {
  anoOrigemResto = [exercicioFinal - 1]
  temAnoResto = false
}

mapaAnoResto = [:]

anoOrigemResto.each { anoRestoUnit ->
  getMapaAnoResto(anoRestoUnit)
}

criterioMovEmpenhos = "exercicio.ano = $exercicioFinal and data <= $dataFinal";

mapaMovEmp = [:];

/*if(entidade){
criterioMovEmpenhos += " and entidade.id in ($entidade)"
}*/

//Criar regra para alimentar lista de entidade, e posteriormente aplicá-la como filtro.
listEntidades = [];
if(entidade != nulo){
  listEntidades = entidade.split(",");
}else{
  listEntidades = Dados.contabilidade.v1.entidades.busca(campos : "id").collect{ it.id };
    }

// Adiciona o filtros opcional de recurso, caso inseridos pelo usuario
if(p_tipoRecurso == "ORDINARIO"){
  criterioMovEmpenhos += " and recurso.tipo = 'ORDINARIO'";
}else if(p_tipoRecurso == "VINCULADO"){
  criterioMovEmpenhos += " and recurso.tipo = 'VINCULADO'";
}

// Adiciona filtro pela categoria do recurso
if(p_categoriaRecurso == 'PRINCIPAL'){
  criterioMovEmpenhos += " and recurso.superavitFinanceiro = false"
}else if(p_categoriaRecurso == 'SUPERAVIT'){
  criterioMovEmpenhos += " and recurso.superavitFinanceiro = true"
}

// Adiciona filtro pelo nível e conteúdo do nível do recurso
filtroList = []
idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $exercicioFinal", primeiro : true)?.configRecurso?.id?:null
niveisRecurso = []
if(p_conteudoNivel != null){
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
  }
  niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigRecurso"
  ).collect{it}.sort{it.nivel}
  for(it in p_conteudoNivel){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  //p_conteudoNivel = p_conteudoNivel.collect{Integer.valueOf(it)}
  def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivelRecurso}.digitos.sum() : 0
  def nvRecurso = niveisRecurso.find{it.nivel == p_nivelRecurso}
  for(it in p_conteudoNivel){
    def aux = nvRecurso.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
  
  if (!temAnoResto){
    criterioMovEmpenhos += " and ((${filtroList.collect{"recurso.${it}"}.join(' or ')}) or (${filtroList.collect{"recursoEmpenho.${it}"}.join(' or ')}))"
  }else{
    criterioMovEmpenhos += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')})"
  }
}

if(numeroOrigemResto){
  numeroOrigemResto = numeroOrigemResto.expressao(~/["|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("");
  numeroOrigemResto = ("" + numeroOrigemResto).expressao(~/[\[\]]/).substituirPor("");

  criterioMovEmpenhos += " and empenho.numero in ($numeroOrigemResto)";
}

if(tipoEmpenho){
  tipoEmpenho = tipoEmpenho.toString().replace(", ","','").expressao(~/[\[\]]/).substituirPor("'");
  criterioMovEmpenhos += " and empenho.tipo in ($tipoEmpenho)"
}

if(natureza){
  natureza = natureza.replace("?", "_")
  natureza = natureza.dividir(~/,/);
  criterioMovEmpenhos += " and (";
  percorrer(natureza){
    if(indice == 0){
      criterioMovEmpenhos += "empenho.naturezaDespesa.numero like '$item%'";
    }else{
      criterioMovEmpenhos +=" or empenho.naturezaDespesa.numero like '$item%'";
    }
  }
  criterioMovEmpenhos += ")";
}

//montando dados para executar o filtro do organograma corretamente
idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
  mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);

idOrganograma = idOrganograma.id;
if(organNum){
  organNum = organNum.sort{it}
}
organNum_aux = "";

// Configura o parâmetro opcional de organograma no filtro
if(organNum){
  criterioMovEmpenhos += " and (";
  for(item in organNum){
    if(organNum_aux != ""){organNum_aux += ","}
    organNum_aux += "'$item'"
  }

  def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos: "configOrganograma(id)", criterio: "exercicio.ano in (${anoOrigemResto.join(', ')})", primeiro : true)?.configOrganograma?.id?:null

  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigOrganograma = "configuracao.id = $idConfigOrganograma and numero in ($organNum_aux)"

  //percorre a fonte de organogramas para identificar o numero formatado
  def index = 0
  for(configOrganograma in fonteConfigOrganograma.busca(campos: camposConfigOrganograma, criterio: criterioConfigOrganograma, ordenacao:"numero asc")){
    for(item in organNum){
      if(configOrganograma.numero == item){
        numOrganograma = configOrganograma.numeroFormatadoReduzido;
        o =  Caracteres.substituir(numOrganograma,".", "");
        if(index == 0){
          criterioMovEmpenhos += "organograma.numero like '$o%'";
        } else {
          criterioMovEmpenhos +=" or organograma.numero like '$o%'";
        }
        break;
      }
      index++
    }
  }
  criterioMovEmpenhos += ")";
}


index = 0
if(acao) {
  //criterioMovEmpenhos += " and acao.id in ($acao)" 
  criterioMovEmpenhos += " and ("
  for(item in acao){
    o = Caracteres.substituir(item,".", "");
    if(index == 0){
      criterioMovEmpenhos += " acao.numero like '$o%'";
    }else{
      criterioMovEmpenhos +=" or acao.numero like '$o%'"
    }
    index++
  }
  criterioMovEmpenhos += ")"
}

if(funcao) { criterioMovEmpenhos += " and funcao.id in ($funcao)" }

if(subFuncao) { criterioMovEmpenhos += " and subfuncao.id in ($subFuncao)" }

// Adiciona o filtros opcional pelo conteúdo do nível do organograma, caso inseridos pelo usuario
if(p_conteudo_organograma.size() > 0) {
  criterioMovEmpenhos += " and (${filtroListOrg.collect{"organograma.${it}"}.join(' or ')})"
}

// Adiciona o filtros opcional pelo conteúdo do nível do ação, caso inseridos pelo usuario
if(p_conteudo_acao.size() > 0) {
  criterioMovEmpenhos += " and (${filtroListAcao.collect{"acao.${it}"}.join(' or ')})"
}

anoOrigemResto.each { anoRestoUnit ->

  hasTrocaConfiguracao = mapaAnoResto[anoRestoUnit].trocaConfiguracao
  mascaraRecurso = mapaAnoResto[anoRestoUnit].mascara

  criterioMovEmpenhosAux = criterioMovEmpenhos

  if (temAnoResto) {
    criterioMovEmpenhosAux += " and anoOrigemRestosPagar = $anoRestoUnit" 

    if (recurso) {
      criterioMovEmpenhosAux += " and recurso.id in ($recurso)"
      if (hasTrocaConfiguracao) {
        criterioMovEmpenhosAux = criterioMovEmpenhosAux.replaceAll("recurso.","recursoEmpenho.")
      }
    }

    if(p_conteudoNivel != null){
      if (hasTrocaConfiguracao) { 
        criterioMovEmpenhosAux = criterioMovEmpenhosAux.replaceAll("recurso.","recursoEmpenho.")
      }
    }
  } else if (recurso) {
    criterioMovEmpenhosAux += " and (recurso.id in ($recurso) or recursoEmpenho.id in ($recurso))"
  }

  fonteBalanceteRestosDiario = Dados.contabilidade.v1.balanceteRestosDiario;
  camposBalanceteRestos = "exercicioOrigem, despesa(programa(numero, descricao), acao(numero, descricao), funcao(numero, descricao), subfuncao(numero, descricao), numero, natureza(numero, descricao), organograma(numero, descricao, organogramaPai(numero, descricao))), empenho(id, tipo, natureza(numero, descricao), especificacao, numeroCadastro(numero), data, recursoVinculo(recurso(numero, descricao)), recursoVinculoDetalhamento(recurso(numero, descricao)), identificador, credor(id, nome), diaria(credor(id, nome)), precatorio(credor(id, nome)), divida(credor(id, nome)), valor, contrato(numeroContratacao, anoContratacao), processoAdministrativo(numeroProcesso, anoProcesso, contrato(numeroContratacao, anoContratacao))), entidade(id, nome), data, recurso(numero), valorRetidoBruto, valorRetidoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarNaoProcessados, valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados"

  for(ent in listEntidades){

    listIdsEmpenhosCredor = []
    if(credor){
      fonteBalanceteAnualEmpenhos = Dados.contabilidade.v1.balanceteAnualEmpenhos;

      listIdsEmpenhosCredor = fonteBalanceteAnualEmpenhos.busca(ordenacao: "empenho.numeroCadastro.numero desc", criterio: "entidade.id = $ent and empenho.credor.id in ($credor)", campos: "empenho(id)").collect{it.empenho.id}
      if(!listIdsEmpenhosCredor){
        continue
      }
    }

    for(idsEmpenhos in (listIdsEmpenhosCredor.size() > 0 ? listIdsEmpenhosCredor.collate(100) : 1)){

      for(mes in 1..mesFinal){

        criterioMovEmpenhosAux2 = listIdsEmpenhosCredor.size() > 0 ? criterioMovEmpenhosAux + " and entidade.id = $ent and mes = $mes and empenho.id in (${idsEmpenhos.join(', ')})" : criterioMovEmpenhosAux + " and entidade.id = $ent and mes = $mes"

        dadosBalanceteRestosDiario = fonteBalanceteRestosDiario.busca(criterio: criterioMovEmpenhosAux2, campos: camposBalanceteRestos).each{ itemBalanceteRestosDiario ->

          if(p_contrato){
            contrato = itemBalanceteRestosDiario.empenho.contrato.numeroContratacao == 0 ? itemBalanceteRestosDiario.empenho.processoAdministrativo.contrato.numeroContratacao + '/' + itemBalanceteRestosDiario.empenho.processoAdministrativo.contrato.anoContratacao : itemBalanceteRestosDiario.empenho.contrato.numeroContratacao + '/' + itemBalanceteRestosDiario.empenho.contrato.anoContratacao

            if(!(contrato in (p_contrato))){
              return
            }
          }

          if(p_processo){
            processo = itemBalanceteRestosDiario.empenho.processoAdministrativo.numeroProcesso + '/' + itemBalanceteRestosDiario.empenho.processoAdministrativo.anoProcesso

            if(!(processo in (p_processo))){
              return
            }
          }

          anoResto = itemBalanceteRestosDiario.exercicioOrigem

          if (!temAnoResto) {
            if (!mapaAnoResto[anoResto]) {
              getMapaAnoResto(anoResto)
            }
            hasTrocaConfiguracao = mapaAnoResto[anoResto].trocaConfiguracao
            mascaraRecurso = mapaAnoResto[anoResto].mascara
          }

          empenhoID = itemBalanceteRestosDiario.empenho.id;
          entidadeId = itemBalanceteRestosDiario.entidade.id;
          entidadeNome = itemBalanceteRestosDiario.entidade.nome;
          especificacao = itemBalanceteRestosDiario.empenho.especificacao;
          numeroEmpenho = itemBalanceteRestosDiario.empenho.numeroCadastro.numero;
          dataEmissao = itemBalanceteRestosDiario.empenho.data.formatar('dd/MM/yy');
          dataOrdem = itemBalanceteRestosDiario.empenho.data.formatar('yyyyMMdd'); // [AGENTE] chave de ordenação
          // [AGENTE] processo administrativo do empenho; vazio vem como 0/0
          numProc = itemBalanceteRestosDiario.empenho.processoAdministrativo?.numeroProcesso
          anoProc = itemBalanceteRestosDiario.empenho.processoAdministrativo?.anoProcesso
          processo = (numProc && numProc.toString() != '0') ? (numProc.toString() + (anoProc && anoProc.toString() != '0' ? '/' + anoProc : '')) : ''
          dataMov = itemBalanceteRestosDiario.data;
          numeroDespesa = itemBalanceteRestosDiario.despesa.numero;
          naturezaDespesa = itemBalanceteRestosDiario.despesa.natureza.numero;
          recursoEmpenho = hasTrocaConfiguracao ? utilitarios.formatarCampo(mascaraRecurso,itemBalanceteRestosDiario.recurso.numero) : 
          itemBalanceteRestosDiario.empenho.recursoVinculoDetalhamento.recurso.numero ?
            utilitarios.formatarCampo(mascaraRecurso,itemBalanceteRestosDiario.empenho.recursoVinculoDetalhamento.recurso.numero) :
            utilitarios.formatarCampo(mascaraRecurso,itemBalanceteRestosDiario.empenho.recursoVinculo.recurso.numero);


          numOrganogramaPai = itemBalanceteRestosDiario.despesa.organograma.organogramaPai.numero
          descOrganogramaPai = itemBalanceteRestosDiario.despesa.organograma.organogramaPai.descricao
          numOrganograma = itemBalanceteRestosDiario.despesa.organograma.numero
          descOrganograma = itemBalanceteRestosDiario.despesa.organograma.descricao
          numFuncao = itemBalanceteRestosDiario.despesa.funcao.numero
          descFuncao = itemBalanceteRestosDiario.despesa.funcao.descricao
          numSubFuncao = itemBalanceteRestosDiario.despesa.subfuncao.numero
          descSubFuncao = itemBalanceteRestosDiario.despesa.subfuncao.descricao
          numAcao = itemBalanceteRestosDiario.despesa.acao.numero
          descAcao =itemBalanceteRestosDiario.despesa.acao.descricao
          numPrograma = itemBalanceteRestosDiario.despesa.programa.numero
          descPrograma = itemBalanceteRestosDiario.despesa.programa.descricao
          numNaturezaDesp = itemBalanceteRestosDiario.despesa.natureza.numero
          descNaturezaDesp = itemBalanceteRestosDiario.despesa.natureza.descricao
          numNaturezaEmp = itemBalanceteRestosDiario.empenho.natureza.numero
          descNaturezaEmp = itemBalanceteRestosDiario.empenho.natureza.descricao
          numRecurso = itemBalanceteRestosDiario.empenho.recursoVinculo.recurso.numero
          descRecurso = itemBalanceteRestosDiario.empenho.recursoVinculo.recurso.descricao
          numRecursoExecutado = itemBalanceteRestosDiario.empenho.recursoVinculoDetalhamento.recurso.numero ?: itemBalanceteRestosDiario.empenho.recursoVinculo.recurso.numero
          descRecursoExecutado = itemBalanceteRestosDiario.empenho.recursoVinculoDetalhamento.recurso.descricao ?: itemBalanceteRestosDiario.empenho.recursoVinculo.recurso.descricao
          identificador = itemBalanceteRestosDiario.empenho.identificador
          tipoEmp = itemBalanceteRestosDiario.empenho.tipo


          if(recursoEmpenho == ""){recursoEmpenho = "Recurso Não Vinculado"}

          //IDENTIFICA NOME DO CREDOR
          if(itemBalanceteRestosDiario.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
            idCredor = itemBalanceteRestosDiario.empenho.credor.id;  
            nomeCredor = itemBalanceteRestosDiario.empenho.credor.nome;  
          }else{
            if(itemBalanceteRestosDiario.empenho.identificador in ["DIARIA"]){
              idCredor = itemBalanceteRestosDiario.empenho.diaria.credor.id;
              nomeCredor = itemBalanceteRestosDiario.empenho.diaria.credor.nome;
            }else{
              if(itemBalanceteRestosDiario.empenho.identificador in ["PRECATORIO"]){
                idCredor = itemBalanceteRestosDiario.empenho.precatorio.credor.id;
                nomeCredor = itemBalanceteRestosDiario.empenho.precatorio.credor.nome;
              }else{
                if(itemBalanceteRestosDiario.empenho.identificador in ["DIVIDA"]){
                  idCredor = itemBalanceteRestosDiario.empenho.divida.credor.id;
                  nomeCredor = itemBalanceteRestosDiario.empenho.divida.credor.nome;
                }
              }
            }
          }


          def listaComprovantes = []
          if(isComprovanteRetencao){
            if(RESULT_GET[empenhoID]){
              for(map in RESULT_GET[empenhoID].liquidacoes){
                listaComprovantes += map.value.comprovantes
              }
            }
          }


          chaveMapaMovEmp = [empenhoID: empenhoID];

          if(mapaMovEmp[chaveMapaMovEmp]){
            mapaMovEmp[chaveMapaMovEmp] << [
              empenhadoBruto: mapaMovEmp[chaveMapaMovEmp].empenhadoBruto + itemBalanceteRestosDiario.empenho.valor,
              //empenhadoAnulado: mapaMovEmp[chaveMapaMovEmp].empenhadoAnulado + itemBalanceteRestosDiario.valorEmpenhadoAnulado,
              retidoBruto: mapaMovEmp[chaveMapaMovEmp].retidoBruto + itemBalanceteRestosDiario.valorRetidoBruto,
              retidoAnulado: mapaMovEmp[chaveMapaMovEmp].retidoAnulado + itemBalanceteRestosDiario.valorRetidoAnulado,
              liquidadoBruto: mapaMovEmp[chaveMapaMovEmp].liquidadoBruto + itemBalanceteRestosDiario.valorLiquidadoBruto,
              liquidadoAnulado: mapaMovEmp[chaveMapaMovEmp].liquidadoAnulado + itemBalanceteRestosDiario.valorLiquidadoAnulado,
              //baixadoBruto: mapaMovEmp[chaveMapaMovEmp].baixadoBruto + itemBalanceteRestosDiario.valorBaixadoBruto,
              //baixadoAnulado: mapaMovEmp[chaveMapaMovEmp].baixadoAnulado + itemBalanceteRestosDiario.valorBaixadoAnulado,
              inscritoRestosPagarNaoProcessados: mapaMovEmp[chaveMapaMovEmp].inscritoRestosPagarNaoProcessados + itemBalanceteRestosDiario.valorInscritoRestosPagarNaoProcessados, 
              inscritoRestosPagarNaoProcessadosEmLiquidacao: mapaMovEmp[chaveMapaMovEmp].inscritoRestosPagarNaoProcessadosEmLiquidacao + itemBalanceteRestosDiario.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,
              canceladoRestosPagarNaoProcessados: mapaMovEmp[chaveMapaMovEmp].canceladoRestosPagarNaoProcessados + itemBalanceteRestosDiario.valorCanceladoRestosPagarNaoProcessados,
              canceladoRestosPagarNaoProcessadosEmLiquidacao: mapaMovEmp[chaveMapaMovEmp].canceladoRestosPagarNaoProcessadosEmLiquidacao + itemBalanceteRestosDiario.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,
              pagoRestosPagarNaoProcessados: mapaMovEmp[chaveMapaMovEmp].pagoRestosPagarNaoProcessados + itemBalanceteRestosDiario.valorPagoRestosPagarNaoProcessados,
              pagoAnuladoRestosPagarNaoProcessados: mapaMovEmp[chaveMapaMovEmp].pagoAnuladoRestosPagarNaoProcessados + itemBalanceteRestosDiario.valorPagoAnuladoRestosPagarNaoProcessados,
              inscritoRestosPagarProcessados: mapaMovEmp[chaveMapaMovEmp].inscritoRestosPagarProcessados + itemBalanceteRestosDiario.valorInscritoRestosPagarProcessados,
              canceladoRestosPagarProcessados: mapaMovEmp[chaveMapaMovEmp].canceladoRestosPagarProcessados + itemBalanceteRestosDiario.valorCanceladoRestosPagarProcessados,
              pagoRestosPagarProcessados: mapaMovEmp[chaveMapaMovEmp].pagoRestosPagarProcessados + itemBalanceteRestosDiario.valorPagoRestosPagarProcessados,
              pagoAnuladoRestosPagarProcessados: mapaMovEmp[chaveMapaMovEmp].pagoAnuladoRestosPagarProcessados + itemBalanceteRestosDiario.valorPagoAnuladoRestosPagarProcessados,
            ];
          }else{

            mapaMovEmp[chaveMapaMovEmp] = [
              empenhoID: empenhoID,
              numeroDespesa: numeroDespesa,
              naturezaDespesa: naturezaDespesa,

              numOrganogramaPai: numOrganogramaPai,
              descOrganogramaPai: descOrganogramaPai,
              numOrganograma: numOrganograma,
              descOrganograma: descOrganograma,
              numFuncao: numFuncao,
              descFuncao: descFuncao,
              numSubFuncao: numSubFuncao,
              descSubFuncao: descSubFuncao,
              numAcao: numAcao,
              descAcao: descAcao,
              numPrograma: numPrograma,
              descPrograma: descPrograma,
              numNaturezaDesp: numNaturezaDesp,
              descNaturezaDesp: descNaturezaDesp,
              numNaturezaEmp: numNaturezaEmp,
              descNaturezaEmp: descNaturezaEmp,
              numRecurso: numRecurso,
              descRecurso: descRecurso,
              numRecursoExecutado: numRecursoExecutado,
              mascaraRecurso: mascaraRecurso,
              mascaraOrganograma: mascaraOrganograma,
              descRecursoExecutado: descRecursoExecutado,
              identificador: identificador,
              tipoEmp: tipoEmp,
              mascaraNaturezaDespesa: mascaraNaturezaDespesa,
              entidadeId: entidadeId,
              entidadeNome: entidadeNome,
              numeroEmpenho: numeroEmpenho,
              especificacao: especificacao,
              listaComprovantes: listaComprovantes,
              anoResto: anoResto,
              dataEmissao: dataEmissao,
              dataOrdem: dataOrdem,
              processo: processo,
              recursoEmpenho: recursoEmpenho,
              nomeCredor:nomeCredor,
              idCredor: idCredor,
              empenhadoBruto: itemBalanceteRestosDiario.empenho.valor,
              //empenhadoAnulado: itemBalanceteRestosDiario.valorEmpenhadoAnulado,
              retidoBruto: itemBalanceteRestosDiario.valorRetidoBruto,
              retidoAnulado: itemBalanceteRestosDiario.valorRetidoAnulado,
              liquidadoBruto: itemBalanceteRestosDiario.valorLiquidadoBruto,
              liquidadoAnulado: itemBalanceteRestosDiario.valorLiquidadoAnulado,
              //baixadoBruto: itemBalanceteRestosDiario.valorBaixadoBruto,
              //baixadoAnulado: itemBalanceteRestosDiario.valorBaixadoAnulado,
              //Restos
              inscritoRestosPagarNaoProcessados: itemBalanceteRestosDiario.valorInscritoRestosPagarNaoProcessados,
              inscritoRestosPagarNaoProcessadosEmLiquidacao: itemBalanceteRestosDiario.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,
              canceladoRestosPagarNaoProcessados: itemBalanceteRestosDiario.valorCanceladoRestosPagarNaoProcessados,
              canceladoRestosPagarNaoProcessadosEmLiquidacao: itemBalanceteRestosDiario.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,
              pagoRestosPagarNaoProcessados: itemBalanceteRestosDiario.valorPagoRestosPagarNaoProcessados,
              pagoAnuladoRestosPagarNaoProcessados: itemBalanceteRestosDiario.valorPagoAnuladoRestosPagarNaoProcessados,
              inscritoRestosPagarProcessados: itemBalanceteRestosDiario.valorInscritoRestosPagarProcessados,
              canceladoRestosPagarProcessados: itemBalanceteRestosDiario.valorCanceladoRestosPagarProcessados,
              pagoRestosPagarProcessados: itemBalanceteRestosDiario.valorPagoRestosPagarProcessados,
              pagoAnuladoRestosPagarProcessados: itemBalanceteRestosDiario.valorPagoAnuladoRestosPagarProcessados
            ]
          }
        }
      }
    }
  }
}

// [AGENTE] as linhas são guardadas e ordenadas antes de inserir (antes saíam na ordem da busca: entidade, mês)
def linhasSaida = []

// [AGENTE] chave de ordenação de uma quebra: a data vai como yyyyMMdd; o resto, como texto
def chaveOrdemQuebra = { p_q, resultado, valor ->
  if (p_q == "QDT") return resultado.dataOrdem ?: ''
  return (valor ?: '').toString()
}

mapaMovEmp.each{ chave, resultado ->

  // Alimenta a quebra da listagem
  quebraChave = "";
  quebraDescricao = "";
  defquebra = defineQuebra(p_quebra,resultado);
  quebraChave = defquebra.quebra
  quebraDescricao = defquebra.descricao

  // segunda quebra
  segundaQuebraChave = "";
  segundaQuebraDescricao = "";
  if(isSegundaQuebra) {
    defquebra = defineQuebra(p_segunda_quebra,resultado);
    segundaQuebraChave = defquebra.quebra
    segundaQuebraDescricao = defquebra.descricao
  }
  // terceira quebra
  terceiraQuebraChave = "";
  terceiraQuebraDescricao = "";
  if(isTerceiraQuebra) {
    defquebra = defineQuebra(p_terceira_quebra,resultado);
    terceiraQuebraChave = defquebra.quebra
    terceiraQuebraDescricao = defquebra.descricao
  }

  q1 = (isPrimeiraQuebra == true) ? descquebra(p_quebra) : ''
  q2 = (isSegundaQuebra == true) ? descquebra(p_segunda_quebra) : ''
  q3 = (isTerceiraQuebra == true) ? descquebra(p_terceira_quebra) : ''


  valorInscrito = 0
  valorInscritoProcessado = 0
  valorInscritoNaoProcessado = 0
  valorCancelado = 0
  valorLiquidado = 0
  valorPago = 0
  valorSaldo = 0

  empenhoID = resultado.empenhoID;
  entidadeId = resultado.entidadeId;
  entidadeNome = resultado.entidadeNome;
  numeroEmpenho = resultado.numeroEmpenho;
  especificacao = resultado.especificacao;
  listaComprovantes = resultado.listaComprovantes;
  anoResto = resultado.anoResto;
  dataEmissao = resultado.dataEmissao;
  recursoEmpenho = resultado.recursoEmpenho;
  nomeCredor = resultado.nomeCredor;
  numeroDespesa = resultado.numeroDespesa;
  naturezaDespesa = resultado.naturezaDespesa;

  //valorInscrito (CON-33472)
  if(tipoResto == "PROCESSADOS"){
    valorInscrito = resultado.inscritoRestosPagarProcessados
  }else{
    if(tipoResto == "NAOPROCESSADOS"){
      valorInscrito = resultado.inscritoRestosPagarNaoProcessados + resultado.inscritoRestosPagarNaoProcessadosEmLiquidacao
    }else{
      valorInscrito = resultado.inscritoRestosPagarNaoProcessados + resultado.inscritoRestosPagarNaoProcessadosEmLiquidacao + resultado.inscritoRestosPagarProcessados
    }
  }

  //valorInscritoProcessado (CON-33472) 
  if(tipoResto == null || tipoResto == "PROCESSADOS"){
    valorInscritoProcessado = resultado.inscritoRestosPagarProcessados
  }else{
    valorInscritoProcessado = 0
  }

  //valorInscritoNaoProcessado (CON-33472)
  if(tipoResto == null || tipoResto == "NAOPROCESSADOS"){
    valorInscritoNaoProcessado = resultado.inscritoRestosPagarNaoProcessados + resultado.inscritoRestosPagarNaoProcessadosEmLiquidacao
  }else{
    valorInscritoNaoProcessado = 0
  }

  //valorCancelado (CON-33472)
  if(tipoResto == "PROCESSADOS"){
    valorCancelado = resultado.canceladoRestosPagarProcessados// - resultado.retidoAnulado [DE-17981]
  }else{
    if(tipoResto == "NAOPROCESSADOS"){
      valorCancelado = resultado.canceladoRestosPagarNaoProcessados + resultado.canceladoRestosPagarNaoProcessadosEmLiquidacao// + resultado.retidoAnulado [DE-17981]
    }else{
      valorCancelado = resultado.canceladoRestosPagarNaoProcessados + resultado.canceladoRestosPagarNaoProcessadosEmLiquidacao + resultado.canceladoRestosPagarProcessados
    }
  }

  //valorCancelado (DE-14214)
  if(tipoResto == null || tipoResto == "PROCESSADOS"){
    valorCanceladoProcessado = resultado.canceladoRestosPagarProcessados// - resultado.retidoAnulado[DE-17981]
  }else{
    valorCanceladoProcessado = 0
  }

  //valorCancelado (DE-14214)
  if(tipoResto == null || tipoResto == "NAOPROCESSADOS"){
    valorCanceladoNaoProcessado = resultado.canceladoRestosPagarNaoProcessados + resultado.canceladoRestosPagarNaoProcessadosEmLiquidacao// + resultado.retidoAnulado [DE-17981]
  }else{
    valorCanceladoNaoProcessado = 0
  }

  //valorLiquidado (CON-33472)
  if(tipoResto == "PROCESSADOS"){
    valorLiquidado = 0
  }else{
    if(tipoResto == "NAOPROCESSADOS"){
      valorLiquidado = (resultado.liquidadoBruto - resultado.liquidadoAnulado)
    }else{
      //* @CON-121753: Alterada regra do calculo do valorLiquidado para considerar os valores movimentados no exercício
      valorLiquidado = (resultado.liquidadoBruto - resultado.liquidadoAnulado) /*+ resultado.inscritoRestosPagarProcessados*/
    }
  }

  //valorPago (CON-33472)
  if(tipoResto == "PROCESSADOS"){
    valorPago = resultado.pagoRestosPagarProcessados - resultado.pagoAnuladoRestosPagarProcessados
  }else{
    if(tipoResto == "NAOPROCESSADOS"){
      valorPago = resultado.pagoRestosPagarNaoProcessados - resultado.pagoAnuladoRestosPagarNaoProcessados + (resultado.canceladoRestosPagarNaoProcessados.abs() == resultado.retidoAnulado ? resultado.retidoAnulado : 0.0)
    }else{
      valorPago = resultado.pagoRestosPagarNaoProcessados - resultado.pagoAnuladoRestosPagarNaoProcessados + (resultado.pagoRestosPagarProcessados - resultado.pagoAnuladoRestosPagarProcessados) + (resultado.canceladoRestosPagarNaoProcessados.abs() == resultado.retidoAnulado ? resultado.retidoAnulado : 0.0)
    }
  }

  valorSaldo = valorInscrito - (valorCancelado + valorPago)

  //* @CON-121753: Alterada regra do calculo do valorLiquidar para deduzir o inscrito processado
  valorLiquidar = ((valorInscritoNaoProcessado + valorInscritoProcessado) - (valorLiquidado + valorInscritoProcessado + valorCanceladoNaoProcessado))

  if((tipoResto == null || ((tipoResto == "PROCESSADOS") && ( valorInscritoProcessado > 0 )) || ((tipoResto == "NAOPROCESSADOS") && ( valorInscritoNaoProcessado > 0 ))) && valorInscritoProcessado > 0 || valorInscritoNaoProcessado > 0) {
    if( /*((listagem == "A_LIQUIDAR") && ((valorInscrito > valorLiquidado) && valorSaldo > 0) )*/ ((listagem == "A_LIQUIDAR") && (valorLiquidar > 0 && valorSaldo > 0) )|| //@DE-14214: Alterado para validar valores de saldo a liquidar para restos NÃO processados, uma vez que apenas estes são passíveis de serem liquidados.
       ((listagem == "LIQUIDADOS") && (valorLiquidado > 0 ) ) ||
       ((listagem == "A_PAGAR") && (((valorInscrito > valorLiquidado || valorLiquidado > valorPago) && valorSaldo > 0  ))) || //@CON-68631: Cfe. Lucas D., alterado de || valorSaldo > 0 para && valorSaldo > 0 e adicionado valorInscrito > valorLiquidado ||
       ((listagem == "PAGOS") && ((valorInscrito > valorCancelado) && valorPago > 0 /*&& valorSaldo == 0*/) ) || //@CON-31326: Cfe. Thiago, regra para trazer pagos parcialmente
       ((listagem == "CANCELADOS") && (valorCancelado > 0 && valorSaldo >= 0)) ||
       ((listagem == "TODOS") && (valorInscrito >= 0 || valorCancelado >= 0 || valorLiquidado >= 0 || valorPago >= 0) ) ){

      linha = [
        entidadeId: entidadeId,
        numeroDespesa: numeroDespesa,
        naturezaDespesa: utilitarios.formatarCampo(mascaraNaturezaDespesa, naturezaDespesa),
        entidadeNome: entidadeNome,
        empenhoID: empenhoID,
        numeroEmpenho: numeroEmpenho,
        especificacao: especificacao,
        listaComprovantes: listaComprovantes,
        anoResto: anoResto,
        dataEmissao: dataEmissao,
        processo: resultado.processo ?: '',
        nomeCredor: nomeCredor,
        recursoEmpenho: recursoEmpenho,
        valorInscrito: valorInscrito,
        valorInscritoProcessado: valorInscritoProcessado,
        valorInscritoNaoProcessado: valorInscritoNaoProcessado,
        valorCancelado: valorCancelado,
        valorLiquidado: valorLiquidado,
        valorLiquidar: valorLiquidar,
        valorPago: valorPago,
        valorSaldo: valorSaldo,
        listaAssinaturas: listaAssinaturas,
        siaficIdentificacao: siaficIdentificacao,
        isPrimeiraQuebra:  isPrimeiraQuebra,
        isSegundaQuebra: isSegundaQuebra,
        isTerceiraQuebra: isTerceiraQuebra,
        q1: q1,
        q2: q2,
        q3: q3,
        quebra: quebraChave ?: '',
        descricaoQuebra: quebraDescricao ?: '',
        segundaQuebra: segundaQuebraChave ?: '',
        descricaoSegundaQuebra: segundaQuebraDescricao ?: '',
        terceiraQuebra: terceiraQuebraChave ?: '',
        descricaoTerceiraQuebra: terceiraQuebraDescricao ?: '',
      ]

      linhasSaida << [
        linha: linha,
        o1: isPrimeiraQuebra ? chaveOrdemQuebra(p_quebra, resultado, quebraChave) : '',
        o2: isSegundaQuebra ? chaveOrdemQuebra(p_segunda_quebra, resultado, segundaQuebraChave) : '',
        o3: isTerceiraQuebra ? chaveOrdemQuebra(p_terceira_quebra, resultado, terceiraQuebraChave) : '',
        entidade: (entidadeId ?: '').toString(),
        ano: (anoResto ?: '').toString(),
        numero: (numeroEmpenho ?: 0) as Long,
        data: resultado.dataOrdem ?: ''
      ]
    }
  }
}

// [AGENTE] ordem: quebras > entidade > exercício de origem > número do empenho > data de emissão
linhasSaida.sort{ a, b ->
  a.o1 <=> b.o1 ?: a.o2 <=> b.o2 ?: a.o3 <=> b.o3 ?: a.entidade <=> b.entidade ?:
  a.ano <=> b.ano ?: a.numero <=> b.numero ?: a.data <=> b.data
}.each{ fonte.inserirLinha(it.linha) }

retornar fonte;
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
  }
  return desc
}

def defineQuebra = { p_p_quebra,params ->
  quebra = []
  switch (p_p_quebra) {
    case "QO_N1":
    numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma, params.numOrganogramaPai)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descOrganogramaPai
    ]
    break; //Quebra por - Organograma Primiero Nivel
    case "QO_N2":
    numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma, params.numOrganograma)
    quebra = [
      quebra : numeroFormatado,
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
      quebra : params.numSubfuncao,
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
      quebra : params.idEntidade,
      descricao : params.nomeEntidade
    ]
    break; //Quebra por  - Entidade
    case "QNPO":
    numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, params.numNaturezaDesp)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descNaturezaDesp
    ]
    break;
    case "QNPE":
    numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, params.numNaturezaEmp)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descNaturezaEmp
    ]
    break; //Quebra por - Natureza da despesa (Executada)
    case "QRO":
    numeroFormatado = utilitarios.formatarCampo(mascaraRecurso, params.numRecurso.replace(".",""))
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descRecurso
    ]
    break; //Quebra por  - Recurso (LOA)
    case "QRE":       
    if(params.numRecursoExecutado != "0"){      
      numeroFormatado = utilitarios.formatarCampo(mascaraRecurso,params.numRecursoExecutado)      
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
      quebra : params.tipoEmpenho,
      descricao : "Tipo Empenho"
    ]
    break; //Quebra por  - Tipo do empenho
  }
  
  imprimir 'RETURN: ' + quebra
  return quebra
}

// criando esquema
esquema = [ 
  idEntidade: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  numeroEmpenho: Esquema.caracter,
  anoEmpenho: Esquema.caracter,
  tipoEmpenho: Esquema.caracter,
  numProcesso: Esquema.caracter,
  anoProcesso: Esquema.caracter,
  proc: Esquema.caracter,
  SF: Esquema.caracter,
  especificacao: Esquema.caracter,
  data: Esquema.data,
  numContaCredor: Esquema.caracter,
  digContaCredor: Esquema.caracter,
  ContaCredor: Esquema.caracter,
  numFuncao: Esquema.caracter,
  numSubfuncao: Esquema.caracter,
  numPrograma: Esquema.caracter,
  numFuncional: Esquema.caracter,
  numRecurso: Esquema.caracter,
  numRecursoLOA: Esquema.caracter,
  descRecursoLOA: Esquema.caracter,
  numRecursoExecutado: Esquema.caracter,
  descRecursoExecutado: Esquema.caracter,
  numAcao: Esquema.caracter,
  numDespesa: Esquema.caracter,
  numNaturezaDesp: Esquema.caracter,
  numNaturezaEmp: Esquema.caracter,
  idCredor: Esquema.caracter,
  idEmpenho: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  valorEmpenhadoBruto: Esquema.numero,
  valorEmpenhadoAnulado: Esquema.numero,
  valorCancelado: Esquema.numero,
  valorLiquidadoBruto: Esquema.numero,
  valorLiquidadoAnulado: Esquema.numero,
  valorBaixadoBruto: Esquema.numero,
  valorBaixadoAnulado: Esquema.numero,
  valorRetidoBruto: Esquema.numero,
  valorRetidoAnulado: Esquema.numero,
  valorPagoRestosPagarProcessados: Esquema.numero,
  valorPagoRestosPagarNaoProcessados: Esquema.numero,
  valorPagoAnuladoRestosPagarProcessados: Esquema.numero,
  valorPagoAnuladoRestosPagarNaoProcessados: Esquema.numero,
  saldoBaixado: Esquema.numero,
  saldoAnulado: Esquema.numero,
  saldoPagar: Esquema.numero,
  
  cancelamentoRestos: Esquema.objeto([
    data: Esquema.caracter,
    tipo: Esquema.caracter,
    numero: Esquema.inteiro,
    valor: Esquema.numero,
    motivo: Esquema.caracter,
  ]),
  
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ 
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ]),
  
  quebra: Esquema.caracter,
  descricaoQuebra: Esquema.caracter,
  segundaQuebra: Esquema.caracter,
  descricaoSegundaQuebra: Esquema.caracter,
  terceiraQuebra: Esquema.caracter,
  descricaoTerceiraQuebra: Esquema.caracter,
  isPrimeiraQuebra: Esquema.caracter,
  isSegundaQuebra: Esquema.caracter,
  isTerceiraQuebra: Esquema.caracter,
  q1: Esquema.caracter,
  q2: Esquema.caracter,
  q3: Esquema.caracter,
];

// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

// acessando os dados do parâmetro
consolidado = parametros.consolidado?.selecionado?.valor?:null;
entidade = parametros.entidade?.selecionados?.valor?:null; 
dataIni = parametros.dataIni?.valor?:null;
mesDataIni = Datas.mes(dataIni)
dataIni2 = parametros.dataIni?.valor?:null;
anoDataIni = Datas.ano(dataIni)
dataIni = dataIni.format("yyyy-MM-dd");
dataFim = parametros.dataFim?.valor?:null;
dataFim2 = parametros.dataFim?.valor?:null;
mesDataFim = Datas.mes(dataFim)
exercicio = parametros.exercicio.valor
dataFim = dataFim.format("yyyy-MM-dd");
emitirPor = parametros.emitirPor?.selecionado?.valor?:null;
empenhos = parametros.numero.valor?:null;
identificador = parametros.identificador?.selecionados?.valor?:null;
recurso = parametros.recurso?.selecionados?.valor?:null;
valorInicial = parametros.valorInicial?.valor?:null;
valorFinal = parametros.valorFinal?.valor?:null;
numeroDespesa = parametros.numeroDespesa?.valor?:null;
p_natureza = parametros.natureza?.valor?:null;
organograma = parametros.organograma?.selecionados.valor?:null;
funcao = parametros.funcao?.selecionados?.valor?:null;
subFuncao = parametros.subFuncao?.selecionados?.valor?:null;
programa = parametros.programa?.selecionados?.valor?:null;
acao = parametros.acao?.selecionados?.valor?:null;
nao_incluir_empenho_tipo = parametros.nao_incluir_empenho_tipo?.selecionados?.valor?:null;
credor = parametros.credor.valor?:null;
anoProcesso = parametros.anoProcesso?.valor?:null;
numeroProcesso = parametros.numeroProcesso?.valor?:null;
divida = parametros.divida?.selecionados?.valor?:null;
conta = parametros.conta?.selecionados?.valor?:null;
marcador = parametros.marcador?.selecionados?.valor?:null;
ordena = parametros.ordena?.selecionado?.valor?:null;
assinatura = parametros.assinatura?.valor?:null;
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_nivelAcao = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null
p_conteudo_acao = parametros?.p_conteudo_acao?.selecionados?.valor?:[]
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[]
numeroCancelAnulacao = parametros.numeroCancelAnulacao.selecionados?.valor.collect{it.toInteger()}

p_quebra         = parametros.p_quebra?.valor?:'';
p_segunda_quebra = parametros.p_segunda_quebra?.valor?:'';
p_terceira_quebra = parametros.p_terceira_quebra?.valor?:'';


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


//organograma = ["11001"]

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

fonteAcoes = Dados.contabilidade.v1.acoes;
mapFormatacaoAcoes = [:]

mapFormatacaoAcoes = fonteAcoes.busca(campos: "numero, numeroFormatado").collectEntries {[it.numero, it.numeroFormatado]}

def getAcaoFormatada(numeroAcao){
  numeroFormatado = ''
  numeroFormatado = mapFormatacaoAcoes[numeroAcao]
  retornar numeroFormatado
}

// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(assinatura)

hasTrocaConfiguracao = false

// Pegando as configurações orçamentárias no exercício
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio)
configuracoesOrcamentariasAux = utilitarios.configuracoesCloud(exercicio - 1)

if(configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}.id != configuracoesOrcamentariasAux.find{item -> item.configuracao == "RECURSO"}.id) {hasTrocaConfiguracao = true}

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idOrganograma   = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso     = hasTrocaConfiguracao ? configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"} : configuracoesOrcamentariasAux.find{item -> item.configuracao == "RECURSO"}

// pegando as formatações das mascaras de configurações do sistema
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa)
mascaraOrganograma   = utilitarios.formatacaoMascara(idOrganograma)
mascaraRecurso     = utilitarios.formatacaoMascara(idRecurso)

idOrganograma = idOrganograma.id;
if(organograma){
  organograma = organograma.sort{it}
}
p_organograma_aux = ""

if(conta){
  conta = (""+conta).substituir("[","").substituir("]","");
}

if(divida){
  divida = (""+divida).substituir("[","").substituir("]","");
}

fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
fonteMovimentoEmpenho = Dados.contabilidade.v1.balanceteRestosDiario;

camposFonte = "exercicio(ano), data, entidade(id, nome), empenho(id, valor, data, tipo, identificador, especificacao, numeroCadastro(numero), recursoVinculo(recurso(numero, descricao)), recursoVinculoDetalhamento(recurso(numero, descricao)), despesa(numero, programa(numero, descricao), organograma(numero, descricao, organogramaPai(numero, descricao)), acao(numero, descricao), funcao(numero, descricao), subfuncao(numero, descricao), natureza(numero, descricao)), exercicio(ano), credor(id, nome, tipo), processoAdministrativo(numeroProcesso, anoProcesso, contrato(numeroSolicitacaoFornecimento)), contaBancariaCredor(conta(numero, digito), credor(nome)), natureza(numero, descricao), divida(id), contrato(numeroSolicitacaoFornecimento)), recurso(id, numero, descricao, tipo, superavitFinanceiro), valorLiquidadoAnulado, valorRetidoBruto, valorRetidoAnulado, valorLiquidadoBruto, valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarNaoProcessados, valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarProcessados, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados"

filtroMovimentacaoContabilEmpenho = "tipoRegistro = 'RESTO' and exercicio.ano = $exercicio and dataMovimentacao >= $dataIni and dataMovimentacao <= $dataFim"
criterioFonte = "exercicio.ano = $exercicio"

if (!organograma) {
  switch(emitirPor){
    case "RESTOS":
    criterioFonte += " and (valorCanceladoRestosPagarProcessados > 0 or valorCanceladoRestosPagarNaoProcessadosEmLiquidacao > 0 or valorCanceladoRestosPagarNaoProcessados > 0)"
    break;
    case "PROCESSADOS":
    criterioFonte += " and (valorCanceladoRestosPagarProcessados > 0)"
    break;
    case "NAO_PROCESSADOS":
    criterioFonte += " and (valorCanceladoRestosPagarNaoProcessadosEmLiquidacao > 0 or valorCanceladoRestosPagarNaoProcessados > 0)"
    break;
  }
}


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

index = 0
if(nao_incluir_empenho_tipo){
  criterioFonte += " and (";
  for(tipoEmp in nao_incluir_empenho_tipo){
    if(index == 0){
      criterioFonte += "empenho.tipo not in ('$tipoEmp')";
    } else {
      criterioFonte +=" and empenho.tipo not in ('$tipoEmp')";
    }
    index++
      }
  criterioFonte += ")";
}

index = 0
if(identificador){
  criterioFonte += " and (";
  for(ident in identificador){
    if(index == 0){
      criterioFonte += "empenho.identificador in ('$ident')";
    } else {
      criterioFonte +=" or empenho.identificador in ('$ident')";
    }
    index++
      }
  criterioFonte += ")";
}

if(anoProcesso){
  criterioFonte += " and processoAdministrativo.anoProcesso in ($anoProcesso)";
}

if(numeroProcesso){
  criterioFonte += " and processoAdministrativo.numero in ($numeroProcesso)";
}

parametrosCredores = [];
if(credor){
  credor = credor.dividir(~/,/)
  for(item in credor){
    parametrosCredores << Integer.valueOf(item)
  }
}

/*if(entidade){
criterioFonte += " and entidade.id in (${entidade.join(', ')})";
}*/

// QUANDO NÃO INFORMADA ENTIDADE, FAZ A BUSCA POR TODAS PARA EMISSÃO CONSOLIDADA
if (!entidade) {
  criterioEntidade = "id > 0"
} else {
  criterioEntidade = "id in (${entidade.join(', ')})"
}

dadosEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id", criterio: criterioEntidade);
entidadeIds = [];
for (ent in dadosEntidades) {
  entidadeIds << ent.id;
}


if(credor){
  credorAux = credor.join(",")
  filtroMovimentacaoContabilEmpenho += " and credor.id in ($credorAux)";
}

if(numeroDespesa){
  numeroDespesa = ("" + numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
  criterioFonte += " and despesa.numero in ($numeroDespesa)";
}

if(empenhos){
  empenhos = Caracteres.esquerda(""+empenhos,10000)
  empenhos = Caracteres.substituir(empenhos,"]", "");
  empenhos = Caracteres.substituir(empenhos,"[", "");
  
  empenhos = empenhos.expressao(~/["|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("");
  empenhos = ("" + empenhos).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and empenho.numero in ($empenhos)";
}

if(recurso){
  recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and recurso.id in ($recurso)";
}

if(funcao){
  funcao = ("" + funcao).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and funcao.id in ($funcao)";
}

// Adiciona o filtros opcional de subfunção, caso inseridos pelo usuario
if(subFuncao){
  subFuncao = ("" + subFuncao).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and subfuncao.id in ($subFuncao)";
}

// Adiciona o filtros opcional de programa, caso inseridos pelo usuario
if(programa){
  programa = ("" + programa).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and programa.id in ($programa)";
}

// Adiciona o filtros opcional de programa, caso inseridos pelo usuario
index = 0
if(acao){
  criterioFonte += " and ("
  for(item in acao){
    o =  Caracteres.substituir(item,".", "");
    if(index == 0){
      criterioFonte += " acao.numero like '$o%'";
    } else {
      criterioFonte +=" or acao.numero like '$o%'"
    }
    index++
      }
  criterioFonte += ")"
}

index = 0
if(p_natureza){
  natureza = p_natureza.dividir(~/,/);
  criterioFonte += " and (";
  for(item in natureza){
    if(index == 0){
      criterioFonte += "empenho.naturezaDespesa.numero like '$item%'";
    } else {
      criterioFonte +=" or empenho.naturezaDespesa.numero like '$item%'";
    }
    index++
      }
  criterioFonte += ")";
}

if(divida){
  filtroMovimentacaoContabilEmpenho += " and divida.id in ($divida)";
}

index = 0
if(marcador){
  criterioFonte += " and (";
  for(item in marcador){
    if(index == 0){
      criterioFonte += "empenho.marcador.descricao like '$item%'";
    } else {
      criterioFonte +=" or empenho.marcador.descricao like '$item%'";
    }
    index++
      }
  criterioFonte += ")";
}

// Configura o parâmetro opcional de organograma no filtro
index = 0
if(organograma){
  criterioFonte += " and (";
  for(item in organograma){
    if(p_organograma_aux != ""){p_organograma_aux += ","}
    p_organograma_aux += "'$item'"
  }
  
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"
  
  //percorre a fonte de organogramas para identificar o numero formatado
  for(configOrganograma in fonteConfigOrganograma.busca(campos:camposConfigOrganograma,criterio:criterioConfigOrganograma,ordenacao:"numero asc")){
    for(item in organograma){
      if(configOrganograma.numero == item){
        numOrganograma = configOrganograma.numeroFormatadoReduzido;
        o =  Caracteres.substituir(numOrganograma,".", "");
        if(index == 0){
          criterioFonte += "organograma.numero like '$o%'";
        } else {
          criterioFonte +=" or organograma.numero like '$o%'";
        }
        index++
          break
      }
    }
  }
  criterioFonte += ")";
}

if(p_conteudo_organograma.size() > 0) {
  criterioFonte += " and (${filtroListOrg.collect{"organograma.${it}"}.join(' or ')})"
}

if(p_conteudo_acao.size() > 0) {
  criterioFonte += " and (${filtroListAcao.collect{"acao.${it}"}.join(' or ')})"
}

if(hasTrocaConfiguracao) { criterioFonte = criterioFonte.replaceAll("recurso.","recursoEmpenho.") }

valorEmpenhadoBruto = 0.0;
valorEmpenhadoAnulado = 0.0;
valorCancelado = 0.0;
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
mapa = [:];
mapaFin = [:];
mapaAux = [:];

if(conta){
  //FONTE PARA PEGAR A CONTA BANCARIA DA BAIXA
  fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
  camposPag = "entidade.id,baixa(contaBancariaEntidade(id,conta(numero, digito, id))), empenho(id)"
  
  if(entidade){
    entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("")
    criterioPagEmpenhos = "entidade.id in ($entidade)"
  }
  criterioPagEmpenhos+= " and baixa.contaBancariaEntidade.id in ($conta) and data <=$dataFim and data >= $dataIni";
  
  dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: camposPag, criterio: criterioPagEmpenhos).findAll{0 < 1}
}

idsEmpenhosAux = [-1]
if(divida || credor){
  idsEmpenhosAux = fonteMovimentacaoContabilEmpenho.busca(criterio: filtroMovimentacaoContabilEmpenho, campos: "empenho(id)").collect{ it.empenho.id }.unique()
}

arrayEmp = []  // armazena os ids de empenhos para que seja novamente batido na fonte de dados  para buscar os saldos corretos dos empenhos
criterioFonteAux = criterioFonte

def intervaloDatas = utilitarios.rangeDate(dataIni2,dataFim2,30)

for (ent in entidadeIds) {
  
  for(intervalo in intervaloDatas){
    
    idsEmpenhosAux.collate(100).each{ idsEmpenhos ->
      
      criterioFonte = criterioFonteAux
      criterioFonte += " and data >= ${intervalo[0]} and data <= ${intervalo[1]} and entidade.id in ($ent)"
      
      if(!(idsEmpenhosAux.contains(-1))){
        criterioFonte += " and empenho.id in (${idsEmpenhos.join(', ')})"
      }
      
      fonteMovimentoEmpenho.busca(campos: camposFonte, criterio: criterioFonte).each{ emp ->
        
        idEmpenho = emp.empenho.id;
        //arrayEmp << idEmpenho // armazena os ids de empenhos para que seja novamente batido na fonte de dados  para buscar os saldos corretos dos empenhos
        idEntidade = emp.entidade.id;
        nomeEntidade = emp.entidade.nome;
        numeroEmpenho = emp.empenho.numeroCadastro.numero;
        numeroDespesa = emp.empenho.despesa.numero;
        anoEmpenho = emp.empenho.exercicio.ano;
        dataEmissao = emp.empenho.data.formatar('dd/MM/yy');
        tipoEmpenho = emp.empenho.tipo;
        especificacao = emp.empenho.especificacao;
        numProcesso = emp.empenho.processoAdministrativo.numeroProcesso?:"";
        anoProcesso = emp.empenho.processoAdministrativo.anoProcesso?:"";
        
        if(numProcesso){
          proc = numProcesso+"/"+anoProcesso;
        }else{
          proc = "";
        }
        
        SF = emp.empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento?:emp.empenho.contrato.numeroSolicitacaoFornecimento?:"";
        data = emp.empenho.data;
        numContaCredor = emp.empenho.contaBancariaCredor.conta.numero;
        digContaCredor = emp.empenho.contaBancariaCredor.conta.digito;
        
        if(digContaCredor){
          ContaCredor = numContaCredor+"-"+digContaCredor
        }else{
          ContaCredor = numContaCredor
        }
        
        numOrganogramaPai = emp.empenho.despesa.organograma.organogramaPai.numero;
        descOrganogramaPai = emp.empenho.despesa.organograma.organogramaPai.descricao;
        numOrganograma = emp.empenho.despesa.organograma.numero;
        descOrganograma = emp.empenho.despesa.organograma.descricao;
        numFuncao = emp.empenho.despesa.funcao.numero;
        descFuncao = emp.empenho.despesa.funcao.descricao;
        numSubfuncao = emp.empenho.despesa.subfuncao.numero;
        descSubFuncao = emp.empenho.despesa.subfuncao.descricao;
        numPrograma = emp.empenho.despesa.programa.numero;
        descPrograma = emp.empenho.despesa.programa.descricao;
        numFuncional = numFuncao+"."+numSubfuncao+"."+numPrograma;
        numRecurso = hasTrocaConfiguracao ? (utilitarios.formatarCampo(mascaraRecurso,emp.recurso.numero) != "" ? utilitarios.formatarCampo(mascaraRecurso,emp.recurso.numero) : "Recurso Não Vinculado") : 
                                             utilitarios.formatarCampo(mascaraRecurso,emp.empenho.recursoVinculo.recurso.numero);
        descRecurso = emp.empenho.recursoVinculo.recurso.descricao;
        numRecursoExecutado = emp.empenho.recursoVinculoDetalhamento.recurso.numero ?: emp.empenho.recursoVinculo.recurso.numero;
        descRecursoExecutado = emp.empenho.recursoVinculoDetalhamento.recurso.descricao ?: emp.empenho.recursoVinculo.recurso.descricao;
        numAcao = getAcaoFormatada(emp.empenho.despesa.acao.numero);
        descAcao = emp.empenho.despesa.acao.descricao;
        numDespesa = emp.empenho.despesa.numero;
        numNaturezaDesp = emp.empenho.despesa.natureza.numero;
        descNaturezaDesp = emp.empenho.despesa.natureza.descricao;
        numNaturezaEmp = emp.empenho.natureza.numero;
        descNaturezaEmp = emp.empenho.natureza.descricao;
        idCredor = emp.empenho.credor.id;
        nomeCredor = emp.empenho.credor.nome;
        identificador = emp.empenho.identificador;
        
        if(emitirPor == "PROCESSADOS"){
          valorCancelado = emp.valorCanceladoRestosPagarProcessados - emp.valorRetidoAnulado
        }else if(emitirPor == "NAO_PROCESSADOS"){
          valorCancelado = emp.valorCanceladoRestosPagarNaoProcessados + emp.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao + emp.valorRetidoAnulado
        }else{
          valorCancelado = emp.valorCanceladoRestosPagarNaoProcessados + emp.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao + emp.valorCanceladoRestosPagarProcessados
        }
        
        contaId = 0;
        if(conta){
          contaId = dadosPagamentosEmpenhos.find{k -> k.empenho.id == idEmpenho}?.baixa?.contaBancariaEntidade?.id?:0
        }
        
        grupo = idEmpenho        
        
        if(!mapa[grupo]){
          mapa[grupo] = [
            idEntidade: idEntidade,
            nomeEntidade: nomeEntidade,
            idEmpenho: idEmpenho,
            numeroEmpenho: numeroEmpenho,
            numeroDespesa: numeroDespesa,
            anoEmpenho: anoEmpenho,
            dataEmissao: dataEmissao,
            tipoEmpenho: tipoEmpenho,
            especificacao: especificacao,
            numProcesso: numProcesso,
            anoProcesso: anoProcesso,
            proc: proc,
            SF: SF,
            data: data,
            numContaCredor: numContaCredor,
            digContaCredor: digContaCredor,
            ContaCredor: ContaCredor,
            contaId: contaId,
            numOrganogramaPai: numOrganogramaPai,
            descOrganogramaPai: descOrganogramaPai,
            numOrganograma: numOrganograma,
            descOrganograma: descOrganograma,
            numFuncao: numFuncao,
            descFuncao: descFuncao,
            numSubfuncao: numSubfuncao,
            descSubFuncao: descSubFuncao,
            numPrograma: numPrograma,
            descPrograma: descPrograma,
            numFuncional: numFuncional,
            numRecurso: numRecurso,
            descRecurso: descRecurso,
            numRecursoExecutado: numRecursoExecutado,
            descRecursoExecutado: descRecursoExecutado,
            numAcao: numAcao,
            descAcao: descAcao,
            numDespesa: numDespesa,
            numNaturezaDesp: numNaturezaDesp,
            descNaturezaDesp: descNaturezaDesp,
            numNaturezaEmp: numNaturezaEmp,
            descNaturezaEmp: descNaturezaEmp,
            idCredor: idCredor,
            idEmpenho: idEmpenho,
            nomeCredor: nomeCredor,
            identificador: identificador,
            valorEmpenhadoBruto: 0.0,
            valorEmpenhadoAnulado: 0.0,
            valorCancelado: valorCancelado,
            valorLiquidadoBruto: 0.0,
            valorLiquidadoAnulado: 0.0,
            valorBaixadoBruto: 0.0,
            valorBaixadoAnulado: 0.0,
            valorRetidoBruto: 0.0,
            valorRetidoAnulado: 0.0,
            valorPagoRestosPagarProcessados: 0.0,
            valorPagoRestosPagarNaoProcessados: 0.0,
            valorPagoAnuladoRestosPagarProcessados: 0.0,
            valorPagoAnuladoRestosPagarNaoProcessados: 0.0,
            saldoBaixado: 0.0,
            saldoAnulado: 0.0,
            saldoPagar: 0.0,
            cancelamentoRestos: [],
          ];
        }else{
          mapa[grupo]['valorCancelado'] += valorCancelado
        }
      }//percorrer
    }//Fim collate empenhos
  }//Fim percorrer mes
}//Fim percorrer entidade

//arrayEmp = arrayEmp.unique()

mapa.keySet().collate(100).each{ getPage ->
  
  //Dados histórico cancelamento de restos
  fonteEmpenhos = Dados.contabilidade.v1.anulacoes.empenhos;
  fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
  fonteLiquidacoes = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;
  
  filtroEmpenhos = "empenho.id in (${getPage.join(', ')}) and anulacao.data >= $dataIni and anulacao.data <= $dataFim and numeroCadastro.numero is not null and cancelamentoResto = true"
  
  for(anulacao in fonteEmpenhos.busca(criterio: filtroEmpenhos, campos: "cancelamentoResto, cancelamentoConcomitante, numeroCadastro(numero), empenho(id, numeroCadastro(numero)), anulacao(data, valor, motivo)")){
    
    grupo = anulacao.empenho.id
    
    if(!anulacao.cancelamentoConcomitante){
      mapa[grupo]['cancelamentoRestos'] << [
        data: anulacao.anulacao.data.format("dd/MM/yyyy"),
        numero: anulacao.numeroCadastro.numero,
        tipo: 'Não Processado',
        valor: anulacao.anulacao.valor,
        motivo: anulacao.anulacao.motivo,
      ]
    }
  }
  
  filtroLiquidacoesEmpenhos = "liquidacao.empenho.id in (${getPage.join(', ')}) and anulacao.data >= $dataIni and anulacao.data <= $dataFim and restoPagar = true"
  
  for (anulacaoLiq in fonteLiquidacoesEmpenhos.busca(criterio: filtroLiquidacoesEmpenhos,campos: "cancelamentoResto, restoPagar, numeroCadastro(numero), anulacao(valor, data, motivo), liquidacao(id, empenho(numeroCadastro(numero), id))")){

    grupo = anulacaoLiq.liquidacao.empenho.id
    
    valorAnulado = anulacaoLiq.anulacao.valor
    
    for (anulacaoLiqRet in fonteLiquidacoes.busca(criterio: "anulacao.liquidacao.id = $anulacaoLiq.liquidacao.id", campos: "retencaoVinculo(valor)")){
      valorAnulado -= anulacaoLiqRet.retencaoVinculo.valor
    }
    
    mapa[grupo]['cancelamentoRestos'] << [
      data: anulacaoLiq.anulacao.data.format("dd/MM/yyyy"),
      numero: anulacaoLiq.numeroCadastro.numero,
      tipo: 'Processado',
      valor: valorAnulado,
      motivo: anulacaoLiq.anulacao.motivo,
    ]
    
  }
  //Fim dados histórico cancelamento de restos
  
  //for(getPage in arrayEmp.collate(75)){
  
  // buscando alimentando os saldos anteriores...
  criterioFonte = "empenho.id in (${getPage.join(', ')}) and data <= $dataFim and exercicio.ano = $exercicio"
  
  for(emp in fonteMovimentoEmpenho.busca(ordenacao: "data asc", campos: camposFonte, criterio: criterioFonte)){
    
    idEmpenho = emp.empenho.id;
    idEntidade = emp.entidade.id;
    numeroEmpenho = emp.empenho.numeroCadastro.numero;
    anoEmpenho = emp.empenho.exercicio.ano;
    saldoBaixado = 0.0;
    saldoAnulado = 0.0;
    saldoPagar = 0.0;
    valorCancelado = (emp.valorCanceladoRestosPagarProcessados?:0.00) + (emp.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao?:0.00) + (emp.valorCanceladoRestosPagarNaoProcessados?:0.00);
    valorLiquidadoBruto = emp.valorLiquidadoBruto;
    valorLiquidadoAnulado = emp.valorLiquidadoAnulado;
    valorRetidoBruto = emp.valorRetidoBruto;
    valorRetidoAnulado = emp.valorRetidoAnulado;
    valorPagoRestosPagarProcessados = emp.valorPagoRestosPagarProcessados;
    valorPagoRestosPagarNaoProcessados = emp.valorPagoRestosPagarNaoProcessados;
    valorPagoAnuladoRestosPagarProcessados = emp.valorPagoAnuladoRestosPagarProcessados;
    valorPagoAnuladoRestosPagarNaoProcessados = emp.valorPagoAnuladoRestosPagarNaoProcessados;  
    
    if(emitirPor == "PROCESSADOS"){
      valorEmpenhadoBruto = emp.valorInscritoRestosPagarProcessados
      valorCancelado = emp.valorCanceladoRestosPagarProcessados - emp.valorRetidoAnulado
      valorLiquidadoBruto = emp.valorInscritoRestosPagarProcessados
      valorPago = emp.valorPagoRestosPagarProcessados - emp.valorPagoAnuladoRestosPagarProcessados
      valorAnulado = emp.valorPagoAnuladoRestosPagarProcessados
    }else if(emitirPor == "NAO_PROCESSADOS"){
      valorEmpenhadoBruto = emp.valorInscritoRestosPagarNaoProcessados + emp.valorInscritoRestosPagarNaoProcessadosEmLiquidacao
      valorCancelado = emp.valorCanceladoRestosPagarNaoProcessados + emp.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao //+ emp.valorRetidoAnulado retirado por CON-134896
      valorLiquidadoBruto = emp.valorLiquidadoBruto 
      valorLiquidadoAnulado = emp.valorLiquidadoAnulado
      valorPago = emp.valorPagoRestosPagarNaoProcessados - emp.valorPagoAnuladoRestosPagarNaoProcessados + emp.valorRetidoAnulado
      valorAnulado = emp.valorPagoAnuladoRestosPagarNaoProcessados
    }else{
      valorEmpenhadoBruto = emp.valorInscritoRestosPagarProcessados + emp.valorInscritoRestosPagarNaoProcessados + emp.valorInscritoRestosPagarNaoProcessadosEmLiquidacao
      valorCancelado = emp.valorCanceladoRestosPagarNaoProcessados + emp.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao + emp.valorCanceladoRestosPagarProcessados
      valorLiquidadoBruto = emp.valorLiquidadoBruto + emp.valorInscritoRestosPagarProcessados
      valorLiquidadoAnulado = emp.valorLiquidadoAnulado
      valorPago = (emp.valorPagoRestosPagarProcessados - emp.valorPagoAnuladoRestosPagarProcessados) + (emp.valorPagoRestosPagarNaoProcessados - emp.valorPagoAnuladoRestosPagarNaoProcessados) //+ emp.valorRetidoAnulado retirado por CON-134896
      valorAnulado = emp.valorPagoAnuladoRestosPagarNaoProcessados + emp.valorPagoAnuladoRestosPagarProcessados
    }
    
    grupo = idEmpenho
    
    saldoBaixado = valorPago
    saldoAnulado = 
      saldoPagar = valorEmpenhadoBruto - valorPago - valorCancelado
    
    contaId = 0;
    if(conta){
      contaId = dadosPagamentosEmpenhos.find{k -> k.empenho.id == idEmpenho}?.baixa?.contaBancariaEntidade?.id ?: 0
    }
    
    grupo = idEmpenho
    
    if(mapa[grupo]){
      mapa[grupo]['valorEmpenhadoBruto'] += valorEmpenhadoBruto
      mapa[grupo]['valorEmpenhadoAnulado'] += valorEmpenhadoAnulado
      //mapa[grupo]['valorCancelado'] += valorCancelado
      mapa[grupo]['valorLiquidadoBruto'] += valorLiquidadoBruto
      mapa[grupo]['valorLiquidadoAnulado'] += valorLiquidadoAnulado
      mapa[grupo]['valorBaixadoBruto'] += valorPago
      mapa[grupo]['valorRetidoBruto'] += valorRetidoBruto
      mapa[grupo]['valorRetidoAnulado'] += valorRetidoAnulado
      mapa[grupo]['valorPagoRestosPagarProcessados'] += valorPagoRestosPagarProcessados
      mapa[grupo]['valorPagoRestosPagarNaoProcessados'] += valorPagoRestosPagarNaoProcessados
      mapa[grupo]['valorPagoAnuladoRestosPagarProcessados'] += valorPagoAnuladoRestosPagarProcessados
      mapa[grupo]['valorPagoAnuladoRestosPagarNaoProcessados'] += valorPagoAnuladoRestosPagarNaoProcessados
      mapa[grupo]['saldoBaixado'] += saldoBaixado
      mapa[grupo]['saldoAnulado'] += saldoAnulado
      mapa[grupo]['saldoPagar'] += saldoPagar
    }
  }
}

if(conta){
  mapaAux = mapa.findAll{a -> a.key.get("contaId") != 0}
}else{
  mapaAux = mapa;
}

if(ordena){
  switch(ordena){
    case "EMPENHO":  mapaAux = mapaAux.sort{a, b -> a.value.get('nomeEntidade') <=> b.value.get('nomeEntidade') ?: a.value.get('numeroEmpenho') <=> b.value.get('numeroEmpenho')}; break;
    case "ELEMENTO": mapaAux = mapaAux.sort{a, b -> a.value.get('nomeEntidade') <=> b.value.get('nomeEntidade') ?: a.value.get('numNaturezaEmp') <=> b.value.get('numNaturezaEmp') ?: a.value.get('numeroEmpenho') <=> b.value.get('numeroEmpenho')}; break;
    case "RECURSO":  mapaAux = mapaAux.sort{a, b -> a.value.get('nomeEntidade') <=> b.value.get('nomeEntidade') ?: (a.value.get('numRecursoExecutado') ?: a.value.get('numRecurso')) <=> (b.value.get('numRecursoExecutado') ?: b.value.get('numRecurso')) ?: a.value.get('numeroEmpenho') <=> b.value.get('numeroEmpenho')}; break;
  }
}else{
  mapaAux = mapaAux.sort{a, b -> a.value.get('nomeEntidade') <=> b.value.get('nomeEntidade') ?: a.value.get('numeroEmpenho') <=> b.value.get('numeroEmpenho')}
}

mapaAux.each { k, v ->
  
  if(numeroCancelAnulacao && !(v.cancelamentoRestos.collect{it.numero.toInteger()}.intersect(numeroCancelAnulacao))){
    return
  }
  
   // Alimenta a quebra da listagem
  quebraChave = "";
  quebraDescricao = "";
  defquebra = defineQuebra(p_quebra,v);
  quebraChave = defquebra.quebra
  quebraDescricao = defquebra.descricao
  // segunda quebra
  segundaQuebraChave = "";
  segundaQuebraDescricao = "";
  if(isSegundaQuebra) {    
    defquebra = defineQuebra(p_segunda_quebra,v);    
    segundaQuebraChave = defquebra.quebra
    segundaQuebraDescricao = defquebra.descricao
  }   
  // terceira quebra
  terceiraQuebraChave = "";
  terceiraQuebraDescricao = "";
  if(isTerceiraQuebra) {
    defquebra = defineQuebra(p_terceira_quebra,v);
    terceiraQuebraChave = defquebra.quebra
    terceiraQuebraDescricao = defquebra.descricao
  }
   
  q1 = (isPrimeiraQuebra == true) ? descquebra(p_quebra) : ''
  q2 = (isSegundaQuebra == true) ? descquebra(p_segunda_quebra) : ''
  q3 = (isTerceiraQuebra == true) ? descquebra(p_terceira_quebra) : ''
  
  
  fonte.inserirLinha([ 
    idEntidade: v.idEntidade,
    nomeEntidade: v.nomeEntidade,
    numeroEmpenho: v.numeroEmpenho,
    anoEmpenho: v.anoEmpenho,
    tipoEmpenho: v.tipoEmpenho,
    especificacao: v.especificacao,
    numProcesso: v.numProcesso,
    anoProcesso: v.anoProcesso,
    proc: v.proc,
    SF: v.SF,
    data: v.data,
    numContaCredor: v.numContaCredor,
    digContaCredor: v.digContaCredor,
    ContaCredor: v.ContaCredor,
    numFuncao: v.numFuncao,
    numSubfuncao: v.numSubfuncao,
    numPrograma: v.numPrograma,
    numFuncional: v.numFuncional,
    numRecurso: v.numRecurso,
    numRecursoLOA: v.numRecurso,
    descRecursoLOA: v.descRecurso,
    numRecursoExecutado: v.numRecursoExecutado,
    descRecursoExecutado: v.descRecursoExecutado,
    numAcao: v.numAcao,
    numDespesa: v.numDespesa,
    numNaturezaDesp: v.numNaturezaDesp,
    numNaturezaEmp: v.numNaturezaEmp,
    idCredor: v.idCredor,
    idEmpenho: v.idEmpenho,
    nomeCredor: v.nomeCredor,
    valorEmpenhadoBruto: v.valorEmpenhadoBruto,
    valorEmpenhadoAnulado: v.valorEmpenhadoAnulado,
    valorCancelado: v.valorCancelado,
    valorLiquidadoBruto: v.valorLiquidadoBruto,
    valorLiquidadoAnulado: v.valorLiquidadoAnulado,
    valorBaixadoBruto: v.valorBaixadoBruto,
    valorBaixadoAnulado: v.valorBaixadoAnulado,
    valorRetidoBruto: v.valorRetidoBruto,
    valorRetidoAnulado: v.valorRetidoAnulado,
    valorPagoRestosPagarProcessados: v.valorPagoRestosPagarProcessados,
    valorPagoRestosPagarNaoProcessados: v.valorPagoRestosPagarNaoProcessados,
    valorPagoAnuladoRestosPagarProcessados: v.valorPagoAnuladoRestosPagarProcessados,
    valorPagoAnuladoRestosPagarNaoProcessados: v.valorPagoAnuladoRestosPagarNaoProcessados,
    valorAnulacaoEmpenho: v.valorAnulacaoEmpenho,
    saldoBaixado: v.saldoBaixado,
    saldoAnulado: v.saldoAnulado,
    saldoPagar: v.saldoPagar,
    cancelamentoRestos: v.cancelamentoRestos.sort{a, b -> a.numero <=> b.numero},
    siaficIdentificacao: siaficIdentificacao,
    listaAssinaturas: listaAssinaturas,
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
  ]);
}

retornar fonte
/**
* Modelo de dado do relatório
*/
esquema = [
  cnpjEntidade                    : Esquema.caracter,
  nomeEntidade                    : Esquema.caracter,
  cnaePrepondenderante            : Esquema.caracter,
  nomeFuncionario                 : Esquema.caracter,
  cpfFuncionario				  : Esquema.caracter,
  eSocialCodigo					  : Esquema.caracter,
  brPdh                           : Esquema.caracter,
  pis                             : Esquema.caracter,
  dataNascimento                  : Esquema.caracter,
  sexo                            : Esquema.caracter,
  ctps                            : Esquema.caracter,
  dataAdmissao                    : Esquema.caracter,
  regimeRevezamento               : Esquema.caracter,
  
  catRegistrada                   : Esquema.lista(
    Esquema.objeto([
      dataRegistro: Esquema.caracter,
      numeroCat   : Esquema.caracter
    ])
  ),
  
  lotacaoAtribuicao               : Esquema.lista(
    Esquema.objeto([
      dataInicial    : Esquema.caracter,
      dataFinal      : Esquema.caracter,
      cnpjEntidade   : Esquema.caracter,
      setor          : Esquema.caracter,
      cargo          : Esquema.caracter,
      funcao         : Esquema.caracter,
      cbo            : Esquema.caracter,
      ocorrenciaSefip: Esquema.caracter
    ])
  ),
  
  profissiografia                 : Esquema.lista(
    Esquema.objeto([
      dataInicial: Esquema.caracter,
      dataFinal  : Esquema.caracter,
      descricao  : Esquema.caracter
    ])
  ),
  
  exposicaoFatoresRisco           : Esquema.lista(
    Esquema.objeto([
      dataInicial   : Esquema.caracter,
      dataFinal     : Esquema.caracter,
      tipoFator     : Esquema.caracter,
      fatorRisco    : Esquema.caracter,
      intensidade   : Esquema.caracter,
      tecnicaMedicao: Esquema.caracter,
      epcEficaz     : Esquema.caracter, 
      epiEficaz     : Esquema.caracter, 
      caEpi         : Esquema.caracter,
      medidaProtecao              : Esquema.caracter,
      condicaoFuncionamentoEPI    : Esquema.caracter,
      validadeEPI                 : Esquema.caracter,
      periodicidadeTrocaEPI       : Esquema.caracter,
      higienizacaoEPI             : Esquema.caracter
    ])
  ),
  
  mediasProtecaoColetiva          : Esquema.caracter,
  epiContinuo                     : Esquema.caracter,
  prazoValidadeCA                 : Esquema.caracter,
  trocaPeriodica                  : Esquema.caracter,
  higienizacao                    : Esquema.caracter,
  
  responsaveisRegistroAmbiental   : Esquema.lista(
    Esquema.objeto([
      dataInicial     : Esquema.caracter,
      dataFinal       : Esquema.caracter,
      nomeProfissional: Esquema.caracter,
      cpf             : Esquema.caracter,
      registroConselho: Esquema.caracter
    ])
  ),
  
  examesMedicos                   : Esquema.lista(
    Esquema.objeto([
      data                     : Esquema.caracter,
      tipoExameAso             : Esquema.caracter,
      natureza                 : Esquema.caracter,
      exameAvaliacaoClinica    : Esquema.caracter,
      resultadoAvaliacaoClinica: Esquema.caracter
    ])
  ),
  
  responsaveisMonitoracaoBiologica: Esquema.lista(
    Esquema.objeto([
      dataInicial     : Esquema.caracter,
      dataFinal       : Esquema.caracter,
      nomeProfissional: Esquema.caracter,
      nit             : Esquema.caracter,
      registroConselho: Esquema.caracter
    ])
  ),
  
  emissao                         : Esquema.caracter,
  cpfRepresentanteEmpresa         : Esquema.caracter,
  nomeRepresentanteEmpresa        : Esquema.caracter,
  observacao                      : Esquema.caracter
]


/*/
* Criando esquema
*/
fonte = Dados.dinamico.v2.novo(esquema)


/**
* Fonte de dados
*/
fontePpp = Dados.rh.v1.ppp;
fonteProfissional = Dados.rh.v1.profissional;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

/**
* Parâmetros
*/
idFuncionario = parametros.funcionario.selecionado.toString()

dataEmissao = parametros.dataEmissao.valor
mediasProtecaoColetiva = parametros.mediasProtecaoColetiva.selecionado.toString()
epiContinuo = parametros.epiContinuo.selecionado.toString()
prazoValidadeCA = parametros.prazoValidadeCA.selecionado.toString()
trocaPeriodica = parametros.trocaPeriodica.selecionado.toString()
higienizacao = parametros.higienizacao.selecionado.toString()
observacao = parametros.observacao.valor ?: ''

responsavelRegistroAmbiental = parametros.responsavelRegistroAmbiental.selecionado
dataInicialRegistroAmbiental = parametros.dataRegistroAmbiental.valor ? parametros.dataRegistroAmbiental.valor.format('dd/MM/yyyy') : ''
dataFinalRegistroAmbiental = parametros.dataFinalRegistroAmbiental.valor ? parametros.dataFinalRegistroAmbiental.valor.format('dd/MM/yyyy') : ''

/**
* Constantes
*/
def TIPO_BOLEAN = [
  'false': 'Não',
  'true' : 'Sim'
];

def DATA_FORMAT = 'dd/MM/yyyy';

/**
* Busca dados relatório
*/
fontePpp.busca(campos:"cpf, esocial, responsaveisMonitoracaoBiologica(dataInicial, dataFinal, nit, registroConselho, nomeProfissional),examesMedicos(data, tipoExameAso, natureza, exameAvaliacaoClinica, resultadoAvaliacaoClinica),fatoresRiscos(observouUsoIninterrupto, realizouCurso, observouPrazoValidade, observouPeriodicidade, observouCondicaoFuncionamento, observouHigienizacao, dataInicial, dataFinal, tipoFator, fatorRisco, intensidade, tecnicaMedicao, epcEficaz, epiEficaz, caEpi, epcInviavel),profissiografias(dataInicial, dataFinal, descricao),lotacaoAtribuicoes(dataInicial, dataFinal, cnpjEntidade, setor, cargo, funcao, cbo, ocorrenciaSefip),cats(data,numeroCat),representanteEmpresa(nit,nome),regimeRevezamento,dataAdmissao,ctps,sexo,dataNascimento,pis,brPdh,nomeFuncionario,idFuncionario,cnaePreponderante,nomeEntidade,cnpjEntidade",parametros: ["idFuncionario": idFuncionario]).each { item ->
  
  imprimir item.fatoresRiscos.dataInicial// + " - " + item.fatoresRiscos.dataFinal
  
  def responsaveisRegistroAmbiental = factoryResponsaveisRegistroAmbiental()
  
  def cats = item.cats.stream().map { o -> factoryCatRegistrada(o) }.collect()
  def lotacaoAtribuicoes = item.lotacaoAtribuicoes.stream().map { o -> factoryLotacaoAtribuicao(o) }.collect()
  def profissiografias = item.profissiografias.stream().map { o -> factoryProfissiografia(o) }.collect()
  def fatoresRiscos = item.fatoresRiscos.stream().map { o -> factoryExposicaoFatoresRisco(o) }.collect()
  def examesMedicos = item.examesMedicos.stream().map { o -> factoryExamesMedicos(o) }.collect()
  def responsaveisMonitoracaoBiologica = item.responsaveisMonitoracaoBiologica.stream().map { o -> factoryResponsaveisMonitoracaoBiologica(o) }.collect()  
  
  cats = adequarCatsLayoutRelatorio(cats)
  
  fonte.inserirLinha(
    cnpjEntidade: item.cnpjEntidade,
    nomeEntidade: item.nomeEntidade,
    cnaePrepondenderante: item.cnaePreponderante,
    nomeFuncionario: getNomeSocial(item.nomeFuncionario, item.cpf) ?: item.nomeFuncionario,
    cpfFuncionario: formataCpfCnpj(item.cpf),
    eSocialCodigo: item.esocial,
    brPdh: item.brPdh,
    pis: item.pis,
    dataNascimento: item.dataNascimento,
    sexo: item.sexo,
    ctps: item.ctps,
    dataAdmissao: item.dataAdmissao,
    regimeRevezamento: item.regimeRevezamento,
    catRegistrada: cats,
    lotacaoAtribuicao: lotacaoAtribuicoes,
    profissiografia: profissiografias,
    exposicaoFatoresRisco: fatoresRiscos,
    mediasProtecaoColetiva: TIPO_BOLEAN[mediasProtecaoColetiva],
    epiContinuo: TIPO_BOLEAN[epiContinuo],
    prazoValidadeCA: TIPO_BOLEAN[prazoValidadeCA],
    trocaPeriodica: TIPO_BOLEAN[trocaPeriodica],
    higienizacao: TIPO_BOLEAN[higienizacao],
    responsaveisRegistroAmbiental: responsaveisRegistroAmbiental,
    examesMedicos: examesMedicos,
    responsaveisMonitoracaoBiologica: responsaveisMonitoracaoBiologica,
    emissao: dataEmissao.format(DATA_FORMAT),
    cpfRepresentanteEmpresa: item.representanteEmpresa.nit,
    nomeRepresentanteEmpresa: item.representanteEmpresa.nome,
    observacao: observacao
  )
}

/**
*  Funções
*/
def factoryCatRegistrada(item) {
  return [
    dataRegistro: item.data,
    numeroCat   : item.numeroCat
  ]
}

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

def factoryLotacaoAtribuicao(item) {
  return [
    dataInicial    : item.dataInicial,
    dataFinal      : item.dataFinal,
    cnpjEntidade   : item.cnpjEntidade,
    setor          : item.setor,
    cargo          : item.cargo,
    funcao         : item.funcao,
    cbo            : item.cbo,
    ocorrenciaSefip: item.ocorrenciaSefip
  ]
}

def factoryProfissiografia(item) {
  return [
    dataInicial: item.dataInicial,
    dataFinal  : item.dataFinal,
    descricao  : item.descricao
  ]
}

def factoryExposicaoFatoresRisco(item) {
  return [
    dataInicial   : item.dataInicial,
    dataFinal     : item.dataFinal,
    tipoFator     : item.tipoFator,
    fatorRisco    : item.fatorRisco,
    intensidade   : item.intensidade,
    tecnicaMedicao: item.tecnicaMedicao,
    epcEficaz     : item.epcEficaz?"S":"N",
    epiEficaz     : item.epiEficaz?"S":"N",
    caEpi         : item.caEpi,
    medidaProtecao: item.epcInviavel ?  "S" : "N",
    condicaoFuncionamentoEPI: item.observouCondicaoFuncionamento ?  "S" : "N",
    validadeEPI: item.observouPrazoValidade ?  "S" : "N",
    periodicidadeTrocaEPI: item.observouPeriodicidade ?  "S" : "N",
    higienizacaoEPI: item.observouHigienizacao ?  "S" : "N"
  ]
}

def factoryResponsaveisRegistroAmbiental() {
  def responsaveisRegistroAmbiental = []
  
  if (!responsavelRegistroAmbiental) {
    return responsaveisRegistroAmbiental
  }
  
  imprimir "id = ${responsavelRegistroAmbiental}"
  profissional = fonteProfissional.busca(campos:"nome,cpf,numeroConselho",criterio: "id = ${responsavelRegistroAmbiental}", primeiro: true)
  
  responsaveisRegistroAmbiental << [
    dataInicial     : dataInicialRegistroAmbiental,
    dataFinal       : dataFinalRegistroAmbiental,
    nomeProfissional: profissional.nome,
    cpf             : formataCpfCnpj(profissional.cpf),
    registroConselho: profissional.numeroConselho
  ]
  
  return responsaveisRegistroAmbiental
}

def factoryExamesMedicos(item) {
  return [
    data                     : item.data,
    tipoExameAso             : item.tipoExameAso,
    natureza                 : item.natureza,
    exameAvaliacaoClinica    : item.exameAvaliacaoClinica,
    resultadoAvaliacaoClinica: item.resultadoAvaliacaoClinica
  ]
}

def factoryResponsaveisMonitoracaoBiologica(item) {
  return [
    dataInicial     : item.dataInicial,
    dataFinal       : item.dataFinal,
    nomeProfissional: item.nomeProfissional,
    nit             : item.nit,
    registroConselho: item.registroConselho
  ]
}

def adequarCatsLayoutRelatorio(cats) {
  def TOTAL_CATS_LINHA_RELATORIO = 3
  
  def numeroCatsASeremCriadasCompletarLayoutRelatorio = 0
  
  if (cats.size() == 0) {
    return cats
  }
  
  if (cats.size() == 1) {
    numeroCatsASeremCriadasCompletarLayoutRelatorio = 2
  }
  
  if (cats.size() == 2) {
    numeroCatsASeremCriadasCompletarLayoutRelatorio = 1
  }
  
  if (cats.size() > 2) {
    numeroCatsASeremCriadasCompletarLayoutRelatorio = cats.size() % TOTAL_CATS_LINHA_RELATORIO
  }
  
  def nullObject = [dataRegistro: "", numeroCat: ""]
  
  (1..numeroCatsASeremCriadasCompletarLayoutRelatorio).each { item ->
    cats << nullObject
  }
  
  return cats
}

retornar fonte

def getNomeSocial(nome, cpf){
    nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "nome = '${nome}' and cpf = '${cpf}'", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}
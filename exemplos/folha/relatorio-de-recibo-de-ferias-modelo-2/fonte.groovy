// Importação de Componentes
def UtilParam = importar("utilitario_parametro")
def getValorPorExtenso = importar("valor_por_extenso").getValorPorExtenso

// Montagem do Esquema da Fonte Dinâmica de Dados
def esquema = [
  tipoProcessamento                : Esquema.caracter,
  subTipoProcessamento             : Esquema.caracter,
  dataPagamento                    : Esquema.data,
  totalBruto                       : Esquema.numero,
  totalDesconto                    : Esquema.numero,
  valorLiquido                     : Esquema.numero,
  valorExtenso                     : Esquema.caracter,
  rendimentoMensal                 : Esquema.numero,
  diasAbono                        : Esquema.inteiro,
  diasGozo                         : Esquema.inteiro,
  matriculaContrato                : Esquema.inteiro,
  matriculaNum                     : Esquema.inteiro,
  dataInicioGozo                   : Esquema.data,
  dataFimGozo                      : Esquema.data,
  organograma                      : Esquema.caracter,
  organogramaNum                   : Esquema.caracter,
  organogramaNivel                 : Esquema.inteiro,
  nome                             : Esquema.caracter,
  cpf                              : Esquema.caracter,
  endereco                         : Esquema.caracter,
  cargo                            : Esquema.caracter,
  ctps                             : Esquema.caracter,
  serieCtps                        : Esquema.caracter,
  ufEmissaoCtps                    : Esquema.caracter,
  dataInicioPeriodoAquisitivoFerias: Esquema.data,
  dataFinalPeriodoAquisitivoFerias : Esquema.data,
  faltasNaoJustificadas            : Esquema.numero,
  faltasProporcionais              : Esquema.numero,
  eventosProventos                 : Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero,
    parcela              : Esquema.caracter,
    parcelaAtual         : Esquema.caracter
  ])),
  eventosDescontos                 : Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero,
    parcela              : Esquema.caracter,
    parcelaAtual         : Esquema.caracter
  ]))
]

// --- PARÂMETROS ---
def competencia = UtilParam.retornaInicioFimMes(parametros.competencia.valor)

def matriculaSelecao = parametros.matriculaSelecao?.selecionados?.collect { it.valor } ?: null
def selecoesSelecao  = parametros.selecaoAvancada?.selecionados?.collect { it.valor } ?: null
def subTipoProcessamentoSelecao = parametros.subTipoProcessamento?.selecionados?.collect { it.valor } ?: []

def liquidoInicial = parametros.liquidoInicial?.valor
def liquidoFinal   = parametros.liquidoFinal?.valor

def ordenar = (parametros.pOrdenacao?.selecionado?.toString() == 'NOME') ? "matricula.pessoa.nome asc" : "matricula.codigoMatricula.numero asc"
def processamentos = 'FERIAS'

// --- FONTES ---
fonte = Dados.dinamico.v2.novo(esquema)
def dadosFolha = Dados.folha.v2.remuneracoes
def dadosPeriodoAquisitivo = Dados.folha.v2.periodoAquisitivo
def fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

// --- BUSCA DA ENTIDADE / ENDEREÇO ---
def enderecoFormatado = getEnderecoEntidadeFormatado() ?: " "

// --- CRITÉRIOS ---
def criterioFolha = Criterio.onde('competencia').igual(competencia.inicio.formatar('yyyy-MM'))
                            .e('valorLiquido').maiorOuIgualQue(liquidoInicial)
                            .e('valorLiquido').menorOuIgualQue(liquidoFinal)
                            .e('tipoProcessamento').igual(processamentos)

if (matriculaSelecao) {
  criterioFolha = criterioFolha.e('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
}

def criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

def camposFolha = "id, tipoProcessamento, subTipoProcessamento, dataPagamento, totalBruto, totalDesconto, valorLiquido, competencia, " +
                  "ferias(dataInicioGozo, dataFimGozo, diasGozo, diasAbono, dataInicioPeriodoAquisitivoFerias, dataFinalPeriodoAquisitivoFerias, faltasEnquadradas, diasAdquiridos, faltasNaoJustificadas, faltasProporcionais, saldoDias, diasDireito)," +
                  "parametrosCalculoFerias(faltasEnquadradas, diasAdquiridos, diasDireito, dataInicioGozo, faltasProporcionais, diasAbono, diasGozo, dataFimGozo, dataInicioPeriodoAquisitivoFerias, dataFinalPeriodoAquisitivoFerias, faltasNaoJustificadas)," +
                  "matricula(organograma(configuracao(id, descricao, emUso, niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador)), id, numero, nivel, descricao), pessoa(id, nome, cpf, ctps, serieCtps, ufEmissaoCtps), id, codigoMatricula(numero, contrato), funcionario(cargo(descricao)), rendimentoMensal)"

def cacheNomeSocial = [:]

// --- ITERAÇÃO DE FOLHAS ---
dadosFolha.busca(ordenacao: ordenar, campos: camposFolha, criterio: criterioFolha, parametros: [selecaoAvancada: criterioSelecaoAvancada]).each { folhas ->
  
  def dadosFerias = getFeriasAtiva(folhas)
  /*
  def faltasDescontadas = getDiasFaltasDescontadasPeriodoAquisitivo(
    dadosFerias.dataInicioPeriodoAquisitivoFerias?.formatar("yyyy-MM-dd"), 
    dadosFerias.dataFinalPeriodoAquisitivoFerias?.formatar("yyyy-MM-dd"),
    folhas.matricula.id, 
    dadosFerias.dataInicioGozo, 
    dadosPeriodoAquisitivo
  )*/
  
  def eventos = getEventosDaFolha(folhas.id, dadosFolha)
  
  fonte.inserirLinha(
    tipoProcessamento                 : folhas.tipoProcessamento,
    subTipoProcessamento              : folhas.subTipoProcessamento,
    dataPagamento                     : folhas.dataPagamento,
    totalBruto                        : folhas.totalBruto,
    totalDesconto                     : folhas.totalDesconto,
    valorLiquido                      : folhas.valorLiquido,
    valorExtenso                      : getValorPorExtenso(folhas.valorLiquido),
    rendimentoMensal                  : folhas.matricula.rendimentoMensal,
    diasAbono                         : dadosFerias.diasAbono,
    diasGozo                          : dadosFerias.diasGozo, //dadosFerias.diasGozo - faltasDescontadas,
    matriculaContrato                 : folhas.matricula.codigoMatricula.contrato,
    matriculaNum                      : folhas.matricula.codigoMatricula.numero,
    dataInicioGozo                    : ehDataValida(dadosFerias.dataInicioGozo) ? dadosFerias.dataInicioGozo : null,
    dataFimGozo                       : ehDataValida(dadosFerias.dataFimGozo) ? dadosFerias.dataFimGozo : null, //calcularDataFimGozo(dadosFerias.dataFimGozo, faltasDescontadas),
    organograma                       : folhas.matricula.organograma.descricao,
    organogramaNum                    : folhas.matricula.organograma.numero,
    organogramaNivel                  : folhas.matricula.organograma.nivel,
    nome                              : resolverNomePessoa(folhas.matricula.pessoa, cacheNomeSocial, fontePessoaFisica),
    cpf                               : folhas.matricula.pessoa.cpf,
    endereco                          : enderecoFormatado ?: " ",
    cargo                             : folhas.matricula.funcionario.cargo.descricao,
    ctps                              : folhas.matricula.pessoa.ctps,
    serieCtps                         : folhas.matricula.pessoa.serieCtps,
    ufEmissaoCtps                     : folhas.matricula.pessoa.ufEmissaoCtps,
    dataInicioPeriodoAquisitivoFerias : dadosFerias.dataInicioPeriodoAquisitivoFerias,
    dataFinalPeriodoAquisitivoFerias  : dadosFerias.dataFinalPeriodoAquisitivoFerias,
    faltasNaoJustificadas             : dadosFerias.faltasNaoJustificadas,
    faltasProporcionais               : dadosFerias.faltasProporcionais,
    eventosProventos                  : eventos.proventos,
    eventosDescontos                  : eventos.descontos
  )
}

// --- FUNÇÕES ---
def getFeriasAtiva(folhas) {
  // Se o objeto 'ferias' existir e não for um mapa vazio
  if (folhas.ferias && folhas.ferias.size() > 0) {
    return folhas.ferias
  }
  // Usa os parametrosCalculoFerias se as férias estiverem nulas/vazias
  return folhas.parametrosCalculoFerias
}

def getDiasFaltasDescontadasPeriodoAquisitivo(inicioPeriodo, finalPeriodo, matriculaId, dataInicioGozo, dadosPeriodoAquisitivo) {  
  def diasFalta = 0
  def camposPeriodoAquisitivo = "dataInicial, dataFinal, movimentacoes(tipo, diasFalta, dataInicioGozo)"
  def criterioPeriodoAquisitivo = "dataInicial = ${inicioPeriodo} and dataFinal = ${finalPeriodo}"
    
  dadosPeriodoAquisitivo.buscaPeriodoAquisitivo(criterio: criterioPeriodoAquisitivo, parametros:["matriculaId":matriculaId], campos: camposPeriodoAquisitivo).each { itemPeriodoAquisitivo ->
    itemPeriodoAquisitivo.movimentacoes.each { movimentacao ->
      if(movimentacao.tipo == "CONCESSAO" && dataInicioGozo == movimentacao.dataInicioGozo){
        diasFalta = movimentacao.diasFalta.toInteger()
      }
    }
  }

  return diasFalta
}

def getEnderecoEntidadeFormatado() {
  def camposEntidade = "endereco.logradouro.tipoLogradouro.descricao, endereco.logradouro.descricao, endereco.bairro.nome, endereco.numero , endereco.bairro.municipio.nome, endereco.bairro.municipio.estado.sigla, endereco.logradouro.cep, cnpj, nome"
  def dadosEntidade = Dados.pessoal.v2.entidade.buscaEntidade(campos: camposEntidade).find()
  
  if (!dadosEntidade) return " "
  
  def end = dadosEntidade.endereco
  def logradouro = end?.logradouro?.descricao ? "no endereço ${end.logradouro.descricao}" : ""
  def numero     = end?.numero ? ", ${end.numero}" : ""
  def bairro     = end?.bairro?.nome ? ", ${end.bairro.nome}" : ""
  def municipio  = end?.bairro?.municipio?.nome ?: ""
  
  return " estabelecida ${logradouro}${numero}${bairro} em ${municipio} ".toString().replaceAll(" +", " ")
}

def getEventosDaFolha(idFolha, dadosFolha) {
  def proventos = []
  def descontos = []
  
  def camposEventos = "codigoEvento, descricaoEvento, tipo, valorReferencia, valorCalculado, parcelasEvento(parcela, totalParcela, valorTotal)"
  
  dadosFolha.buscaEventosDaFolha(campos: camposEventos, parametros: [idFolha: idFolha]).each { eventos ->
    
    def mapEvento = [
      eventoCodigo         : eventos.codigoEvento,
      eventoDescricao      : eventos.descricaoEvento,
      eventoTipo           : eventos.tipo,
      eventoValorReferencia: eventos.valorReferencia,
      eventoValorCalculado : eventos.valorCalculado,
      parcela              : eventos.parcelasEvento.totalParcela[0],
      parcelaAtual         : eventos.parcelasEvento.parcela.size() > 1 ? eventos.parcelasEvento.parcela.sort().join(", ") : eventos.parcelasEvento.parcela[0],
      valorTotal           : eventos.parcelasEvento?.collect{it.valorTotal}?.sum() ?: 0.0
    ]
    
    if (eventos.tipo in ['VENCIMENTO', 'INFORMATIVO_MAIS']) {
      proventos << mapEvento
    } else if (eventos.tipo in ['DESCONTO', 'INFORMATIVO_MENOS']) {
      descontos << mapEvento
    }
  }
  
  // Retorna um mapa contendo as duas listas separadas
  return [proventos: proventos, descontos: descontos]
}

def ehDataValida(data) {
  if (data == null) return false
  return data.formatar("yyyy-MM-dd") != '1800-01-01'
}

def calcularDataFimGozo(dataFim, faltasDescontadas) {
  if (ehDataValida(dataFim)) {
    return Datas.removeDias(dataFim, faltasDescontadas)
  }
  
  return null
}

def resolverNomePessoa(pessoa, cacheNomeSocial, fontePessoaFisica) {
  def pessoaId = pessoa.id
  
  if (!cacheNomeSocial.containsKey(pessoaId)) {
    cacheNomeSocial[pessoaId] = getNomeSocial(pessoaId, fontePessoaFisica)
  }
  
  // Retorna o Nome Social se existir, senão retorna o Nome Civil
  return cacheNomeSocial[pessoaId] ?: pessoa.nome
}

def getNomeSocial(idPessoa, fontePessoaFisica){
  return fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{ it.nomeSocial }.join(',')
}

// Retorno dos dados
retornar fonte
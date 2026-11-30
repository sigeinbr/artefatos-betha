//Lista a fonte de remunerações coletando as folhas dos servidores, dessa forma é possível o reuso sem precisar consultar o banco várias vezes

//Fontes
def fonteRemuneracoes = Dados.folha.v2.remuneracoes
def eventosFolhasMap = [:]
def folhasServidoresAgrupadaPessoa = [:]
def folhasServidoresAnterioresAgrupadaPessoa = [:]

//Importações
def utils = importar('dirf_utils')

def getAnoDaCompetencia = { competencia ->
  def ano = competencia.toString().substring(0, 4)
  if (!ano.isNumber()) {
    return 0
  }
  return ano.toInteger()
}

def verificaSeEeventoFerias = { tipoProcessamento, ehReplicado, ehDeProcessamentoFerias, ehDeProcessamentoMensal ->
  if (!tipoProcessamento.equals('MENSAL')) return false

  if (ehReplicado) return true

  return false
}

def buscaEventos = { folha, configuracaoEventos, tipoProcessamento ->
  def camposEventosFolha = "codigoEvento, tipo, classificacaoEvento, valorReferencia, valorCalculado, parametrosEvento(feriasIntegral, mensalIntegral), descricaoEvento"
  def eventos = fonteRemuneracoes.buscaEventosDaFolha(campos: camposEventosFolha, parametros: ["idFolha": folha]).collect { it }
  eventos = eventos.groupBy { el -> [id: configuracaoEventos.find { it.codigo == el.codigoEvento }?.id, feriasIntegral: el.parametrosEvento.feriasIntegral, mensalIntegral: el.parametrosEvento.mensalIntegral, codigoEvento: el.codigoEvento, tipo: el.tipo, classificacaoEvento: el.classificacaoEvento, valorReferencia: el.valorReferencia, valorCalculado: el.valorCalculado, replicado: el.replicado, descricaoEvento: el.descricaoEvento] }

  eventos = eventos.collect { k ->
    [
      id                 : configuracaoEventos.find { it.codigo == k.codigoEvento }?.id,
      codigoEvento       : k.codigoEvento,
      tipo               : k.tipo,
      classificacaoEvento: k.classificacaoEvento,
      valorReferencia    : k.valorReferencia,
      valorCalculado     : k.valorCalculado,
      replicado          : verificaSeEeventoFerias(tipoProcessamento, k.replicado, k.parametrosEvento.feriasIntegral, k.parametrosEvento.mensalIntegral),
      descricaoEvento    : k.descricaoEvento
    ]
  }

  return eventos
}

// Criado por performance FOL-59540
def buscaEventoPorFolhas = { folhasIds = [], configuracaoEventos = [] ->
  def camposEventosFolha = "id, folhaId, codigoEvento, tipo, classificacaoEvento, valorReferencia, valorCalculado, descricaoEvento, replicado, planoPrevidenciaComplementar"
  def eventos = fonteRemuneracoes.buscaEventosDeFolhas(campos: camposEventosFolha, parametros: ["folhasIds": folhasIds.join(',')]).collect { it }

  eventos.each { evento ->

    if (!eventosFolhasMap[evento.folhaId]) {
      eventosFolhasMap[evento.folhaId] = [].toSet()
    }
    eventosFolhasMap[evento.folhaId] << [
      idEvento           : evento.id,
      id                 : configuracaoEventos.find { it.codigo == evento.codigoEvento }?.id,
      codigoEvento       : evento.codigoEvento,
      tipo               : evento.tipo,
      classificacaoEvento: configuracaoEventos.find { it.codigo == evento.codigoEvento }?.classificacao,
      valorReferencia    : evento.valorReferencia,
      valorCalculado     : evento.valorCalculado,
      replicado          : evento.replicado,
      descricaoEvento    : evento.descricaoEvento,
      planoPrevidenciaComplementar: evento.planoPrevidenciaComplementar
    ]

  }
  imprimir "Finalizado a busca das ${folhasIds.size()} folhas"
}

//Faz uma agrupamento de folhas por competência e matrícula, o resultado poderá ser utilizado quantas vezes necessário
def buscaFolhas = { anobase, selecaoServidores, configuracaoEventos, somente_com_retencao = false ->
  def folhasCompetencia
  def folhasServidores = []
  def folhasServidoresAnteriores = []
  boolean continuar = true
  int offset = 0
  int quantidadeMatriculas = selecaoServidores.size()
  def matriculas = selecaoServidores.collect { it.matriculas }.flatten()

  def inicioAno = Datas.data(anobase, 1, 1).formatar('yyyy-MM-dd')
  def finalAno = Datas.data(anobase, 12, 31).formatar('yyyy-MM-dd')
  def dataPagamentoFinalDezembro = Datas.data(anobase + 1, 12, 31).formatar('yyyy-MM-dd')
  String ultimaCompetenciaAnoAnterior = (anobase - 1).toString() + '-12'
  String primeiraCompetenciaAnoPosterior = (anobase + 1).toString() + '-01'
  def folhasIds = [].toSet()

  for (int mes = 1; mes <= 13; mes++) { //meses do ano, 13 é 13º salário
    imprimir "Buscando dados do ${mes < 13 ? 'mês '.concat(mes.toString()) : '13º salário'}"

    def competencia = anobase + '-' + mes.toString().padLeft(2, '0')
    def dataPagamentoInicial = Datas.data(anobase, mes, 1).formatar('yyyy-MM-dd')
    def dataPagamentoFinal = Datas.data(anobase, mes, 31).formatar('yyyy-MM-dd')

    boolean decimo = false
    String filtro = ''

    String filtroPeriodoPagamento = "dataPagamento >= $dataPagamentoInicial and dataPagamento <= $dataPagamentoFinal"

    if (!mes.equals(13)) {
      if (matriculas.size() > 300) { //Caso tenha mais que 300 matrículas traz todas e filtra apenas no final
        filtro = "$filtroPeriodoPagamento and dataFechamento is not null and tipoProcessamento not in ('DECIMO_TERCEIRO_SALARIO')"
      } else {
        filtro = "$filtroPeriodoPagamento and dataFechamento is not null and matricula.id in (${matriculas.join(",")}) and tipoProcessamento not in ('DECIMO_TERCEIRO_SALARIO')"
      }
    } else {
      decimo = true
      if (matriculas.size() > 300) { //Caso tenha mais que 300 matrículas traz todas e filtra apenas no final
        filtro = "dataFechamento is not null and competencia >= '${anobase}-01' and competencia <= '${anobase}-12' and tipoProcessamento in ('DECIMO_TERCEIRO_SALARIO') and dataPagamento >= $inicioAno and dataPagamento <= $finalAno"
      } else {
        filtro = "dataFechamento is not null and matricula.id in (${matriculas.join(",")}) and competencia >= '${anobase}-01' and competencia <= '${anobase}-12' and tipoProcessamento in ('DECIMO_TERCEIRO_SALARIO') and dataPagamento >= $inicioAno and dataPagamento <= $finalAno"
      }
    }


    folhasCompetencia = fonteRemuneracoes.busca(criterio: filtro, campos: "id, matricula(pessoa(id, cpf), id, tipo), " +
      "pagamentoAnterior(id, contemRra, valorDespesasCustoJudicial, numeroProcessoRRA), competencia, tipoProcessamento, dataPagamento, " +
      "pagamentoAnteriorParcela(id, numero, rra, competenciaInicial, competenciaFinal, dataPagamento), quantidadeMesesRra, isPagamentoMesAnterior13",
      valorPadrao: false)
    imprimir "Encotrado ${folhasCompetencia.size()} folhas com o filtro ${filtro}"

    def folhasAnteriores = folhasCompetencia.findAll {
        it.pagamentoAnteriorParcela != null && it.pagamentoAnteriorParcela.rra == true && matriculas.contains(it.matricula.id)
      }

    folhasAnteriores = folhasAnteriores.groupBy { el -> [id: el.id, tipoProcessamento: el.tipoProcessamento, matricula: el.matricula.id, pessoa: el.matricula.pessoa.id] }
      .collect { k, v ->
        folhasIds << k.id
        return [
          id                        : k.id,
          mes                       : mes,
          pessoa                    : k.pessoa,
          tipoProcessamento         : k.tipoProcessamento,
          dataPagamento             : v.dataPagamento.collect { it }.flatten().get(0),
          quantidadeMesesRra        : v.quantidadeMesesRra,
          isPagamentoMesAnterior13  : v.isPagamentoMesAnterior13[0],
          pagamentoAnterior         : [
            id       : v.pagamentoAnterior.collect { it.id }.flatten().get(0),
            contemRra: v.pagamentoAnterior.collect { it.contemRra }.flatten().get(0)
          ],
          pagamentoAnteriorParcela  : [
            id                : v.pagamentoAnteriorParcela.collect { it.id }.flatten().get(0),
            numero            : v.pagamentoAnteriorParcela.collect { it.numero }.flatten().get(0),
            rra               : v.pagamentoAnteriorParcela.collect { it.rra }.flatten().get(0),
            competenciaInicial: v.pagamentoAnteriorParcela.collect { it.competenciaInicial }.flatten().get(0),
            competenciaFinal  : v.pagamentoAnteriorParcela.collect { it.competenciaFinal }.flatten().get(0),
            dataPagamento     : v.pagamentoAnteriorParcela.collect { it.dataPagamento }.flatten().get(0)
          ],
          matricula                 : k.matricula,
          //eventos          : buscaEventos(k.id, configuracaoEventos, k.tipoProcessamento),
          eventos                   : [],
          numeroProcesso            : v.pagamentoAnterior.numeroProcessoRRA,
          valorDespesasCustoJudicial: v.pagamentoAnterior.valorDespesasCustoJudicial
        ]
      }

    //imprimir "Folhas anteriores: " + JSON.escrever(folhasAnteriores)

    def folhasAnterioresIds = folhasAnteriores.collect { it.id }
    def folhas = folhasCompetencia.findAll {
      (getAnoDaCompetencia(it.competencia) == anobase || it.competencia.toString() == ultimaCompetenciaAnoAnterior || it.competencia.toString() == primeiraCompetenciaAnoPosterior) && matriculas.contains(it.matricula.id) && !folhasAnterioresIds.contains(it.id)
    }.groupBy { el -> [id: el.id, tipoProcessamento: el.tipoProcessamento, matricula: el.matricula.id, pessoa: el.matricula.pessoa.id, cpf: el.matricula.pessoa.cpf, matriculaTipo: el.matricula.tipo] }
      .collect { k, v ->
        folhasIds << k.id
        return [
          id                      : k.id,
          mes                     : mes,
          competencia			  : v.competencia?.collect { it }?.flatten()?.get(0),
          pessoa                  : k.pessoa,
          cpf                     : k.cpf,
          matriculaTipo           : k.matriculaTipo,
          dataPagamento           : v.dataPagamento.collect { it }.flatten().get(0),
          tipoProcessamento       : k.tipoProcessamento,
          matricula               : k.matricula,
          isPagamentoMesAnterior13: v.isPagamentoMesAnterior13[0],
          //eventos          : buscaEventos(k.id, configuracaoEventos, k.tipoProcessamento)
          eventos                 : []
        ]
      }

    //imprimir "999 - folhas: " + folhas
    imprimir "Encotrada(s) ${folhas.size()} folhas não anteriores"
    imprimir "Encotrada(s) ${folhasAnteriores.size()} folhas anteriores"

    folhasIds.collate(100).each { ids ->
      buscaEventoPorFolhas(ids, configuracaoEventos)
    }


    def addEventos = { list ->
      for (def folha in list) {
        def eventos = eventosFolhasMap[folha.id]
        if (eventos) {
          folha.eventos.addAll(eventos)
        }
      }
    }

    addEventos(folhasAnteriores)
    addEventos(folhas)

    eventosFolhasMap = [:]
    folhasIds = [].toSet()

    folhasServidores.push(folhas)
    folhasServidoresAnteriores.push(folhasAnteriores)
  }

  folhasServidoresAnteriores = folhasServidoresAnteriores.flatten()
  folhasServidores = folhasServidores.flatten()


  if (somente_com_retencao) {
    if (folhasServidores.size() > 0) {
      def matriculasComRetencao = getMatriculasComRetencao(folhasServidores)
      //imprimir JSON.escrever(folhasServidores)
      folhasServidores = folhasServidores.findAll { matriculasComRetencao.contains(it.cpf) }
    }
    if (folhasServidoresAnteriores.size() > 0) {
      def matriculasComRetencao = getMatriculasComRetencao(folhasServidoresAnteriores)
      folhasServidoresAnteriores = folhasServidoresAnteriores.findAll { matriculasComRetencao.contains(it.cpf) }
    }
  }

  // Criado por performance na pesquisa
  folhasServidoresAgrupadaPessoa = folhasServidores.groupBy { el -> el.pessoa }
  folhasServidoresAnterioresAgrupadaPessoa = folhasServidoresAnteriores.groupBy { el -> el.pessoa }


  return [
    folhasServidoresAnteriores: folhasServidoresAnteriores,
    folhasServidores: folhasServidores,
    folhasServidoresAgrupadaPessoa: folhasServidoresAgrupadaPessoa,
    folhasServidoresAnterioresAgrupadaPessoa: folhasServidoresAnterioresAgrupadaPessoa
  ]
}

def getMatriculasComRetencao(folhasDosServidores) {
  // FOL-72052
  // As Matrículas com retenção devem ser obtidas através de CPF, não pela matrícula específica para a declaração 
  def matriculasComRetencao = folhasDosServidores.groupBy { el -> [cpf: el.cpf] }.collect { k, v ->
    [cpf: k.cpf, eventos: v.eventos.collect { it }.flatten().findAll {
      ['IRRF', 'IRRF13', 'IRRFFER'].contains(it.classificacaoEvento)
    }]
  }.findAll { it.eventos.size() > 0 }.collect { it.cpf }

  return matriculasComRetencao
}

exportar(buscaFolhas: buscaFolhas)
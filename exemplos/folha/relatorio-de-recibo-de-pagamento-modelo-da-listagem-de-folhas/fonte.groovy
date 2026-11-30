UtilParam = importar("utilitario_parametro")

// Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  processamento               : Esquema.caracter,
  subProcessamento            : Esquema.caracter,
  matriculaNumero             : Esquema.inteiro,
  matriculaContrato           : Esquema.inteiro,
  bruto                       : Esquema.numero,
  desconto                    : Esquema.numero,
  liquido                     : Esquema.numero,
  dataPagamento               : Esquema.data,
  valorBasePrevFed            : Esquema.numero,
  valorBasePrevEst            : Esquema.numero,
  valorBaseFundoAssist        : Esquema.numero,
  valorBaseFundoPrev          : Esquema.numero,
  valorBaseFundoFin           : Esquema.numero,
  valorBaseFgts               : Esquema.numero,
  ValorMesFgts                : Esquema.numero,
  valorBaseIRRF               : Esquema.numero,
  TaxaIRRF                    : Esquema.numero,
  pessoaNome                  : Esquema.caracter,
  pessoaCPF                   : Esquema.caracter,
  pessoaPis                   : Esquema.caracter,
  matriculaCargoNome          : Esquema.caracter,
  matriculaOrganogramaNumero  : Esquema.caracter,
  matriculaOrganogramaNome    : Esquema.caracter,
  matriculaSalario            : Esquema.numero,
  matriculaNivelDescricao     : Esquema.caracter,
  matriculaClasseDescricao    : Esquema.caracter,
  matriculaReferenciaDescricao: Esquema.caracter,
  matriculaCategoria          : Esquema.caracter,
  matriculaDataAdmissao       : Esquema.caracter,
  categoria                   : Esquema.caracter,
  competenciaFiltro           : Esquema.caracter,
  grupoFuncional              : Esquema.caracter,
  matriculaHorasMes           : Esquema.numero,
  vinculoEmpregaticio         : Esquema.caracter,
  competencia                 : Esquema.data,
  mensagem                    : Esquema.caracter,
  formaPagamento              : Esquema.caracter,
  agencia                     : Esquema.caracter,
  banco                       : Esquema.caracter,
  bancoNome                   : Esquema.caracter,
  matriculaId				  : Esquema.inteiro,
  eventosProventos            : Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero,
    exibeParcela         : Esquema.caracter,
    parcelas             : Esquema.caracter,
    parcelaAtual         : Esquema.caracter
  ])),
  dadosEmprestimoRh           : Esquema.lista(Esquema.objeto([
    razaoSocial : Esquema.caracter,
    parcela     : Esquema.inteiro,
    totalParcela: Esquema.inteiro,
    valorParcela: Esquema.numero,
  ]))
]

//Competência para filtro
competenciaParaFiltro = null

//Validação de valores do líquido da folha
liquidoInicial = 0.00
liquidoFinal = 999999.99

// -------------------------- Fontes de Dados --------------------------
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v1.remuneracoes
dadosMatricula = Dados.pessoal.v2.matriculas
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica



// -------------------------- Parâmetro Seleção Avançada --------------------------
filtroSelecaoAvancada = ''
if (parametros.selecaoAvancada.valor != null) {
  selecaoAvancada = ("" + parametros.selecaoAvancada.valor).substituir("[", "").substituir("]", "").split(",")
  imprimir "selecaoAvancada: " + selecaoAvancada
  selecaoId = ("" + selecaoAvancada).substituir("[", "").substituir("]", "")
  filtroSelecaoAvancada = "id in ($selecaoId)"
  imprimir "filtroSelecaoAvancada: " + filtroSelecaoAvancada
} else {
  suspender "É obrigatório informar uma seleção avançada para gerar o relatório de listagem das folhas"
}

// -------------------------- Validando a Seleção Avançada --------------------------
fonteSelecaoAvancada = Dados.pessoal.v2.selecaoAvancada
dadosSelecaoAvancada = fonteSelecaoAvancada.buscaSelecaoAvancada(criterio: filtroSelecaoAvancada, campos: "id")
if (dadosSelecaoAvancada.size() <= 0) {
  suspender "A seleção avançada não existe ou já foi removida do sistema. Caso a seleção tenha origem na listagem de folhas, trata-se de uma seleção temporária, que é removida após a execução do relatório. Verifique o parâmetro informado e tente novamente"
}


// -------------------------- Percorrer das Folhas --------------------------
camposFolha = "tipoProcessamento, subTipoProcessamento, dataPagamento, id, competencia, matricula(id, rendimentoMensal, codigoMatricula(numero, contrato))"
dadosFolha.busca(campos: camposFolha, parametros: [selecaoAvancada: filtroSelecaoAvancada], ordenacao: "matricula.pessoa.nome asc, matricula.codigoMatricula.numero asc, matricula.codigoMatricula.contrato asc").each { folhas ->
  adicionadoMensagemEConsignado = false
  processamento = folhas.$tipoProcessamento.get("descricao")
  subProcessamento = folhas.$subTipoProcessamento.get("descricao")
  dataPagamento = folhas.dataPagamento
  competencia = folhas.competencia
  rendimentoMensalFolha = folhas.matricula.rendimentoMensal
  matriculaNumero = folhas.matricula.codigoMatricula.numero
  matriculaContrato = folhas.matricula.codigoMatricula.contrato
  matriculaIdFolha = folhas.matricula.id
  
  imprimir "matriculaIdFolha: " + matriculaIdFolha
  
  competenciaParaFiltro = competencia.toString()
  
  imprimir "competenciaParaFiltro: " + competenciaParaFiltro
  
  // ------------------ Busca matrículas conforme a lista de folhas encontrada --------------------
  criterioMatricula = Criterio.onde('id').igual(matriculaIdFolha)
  
  imprimir "criterioMatricula: " + criterioMatricula
  
  // -------------------------- Percorrendo matrículas --------------------------
  camposMatricula = "id, pessoa(id, nome, cpf, pis), organograma(numero, descricao), grupoFuncional(descricao), dataInicioContrato, " +
    "rendimentoMensal, formaPagamento, contaBancariaPagamento(agencia(numero, digito, banco(nome)), numero, digito), " +
    "funcionario(nivelSalarial(descricao), classeReferencia(classe, referencia), cargo(descricao), quantidadeHorasMes, " +
    "vinculoEmpregaticio(descricao), previdenciaFederal, previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, " +
    "previdenciaFundoFinanceiro, unidadePagamento), estagiario(cargo(descricao), quantidadeHorasMes, unidadePagamento)," +
    "conselheiroTutelar(nivelSalarial(descricao), classeReferencia(classe, referencia), cargo(descricao), quantidadeHorasMes, " +
    "vinculoEmpregaticio(descricao), previdenciaFederal, previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, " +
    "previdenciaFundoFinanceiro, unidadePagamento), aposentado(nivelSalarial(descricao), classeReferencia(classe, referencia), " +
    "previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro), " +
    "pensionista(nivelSalarial(descricao), classeReferencia(classe, referencia), previdenciaEstadual, previdenciaFundoAssistencia, " +
    "previdenciaFundoPrevidencia, previdenciaFundoFinanceiro), codigoMatricula(numero, contrato)"
  dadosMatricula.busca(campos: camposMatricula, criterio: criterioMatricula).each { matriculas ->
    matriculaId = matriculas.id
    nomeSocial = getNomeSocial(matriculas.pessoa.id)
    pessoaNome = matriculas.pessoa.nome
    pessoaPis = matriculas.pessoa.pis
    pessoaCPF = matriculas.pessoa?.cpf?:null
    matriculaOrganogramaNumero = matriculas.organograma.numero
    matriculaOrganogramaNome = matriculas.organograma.descricao
    grupoFuncional = matriculas.grupoFuncional.descricao
    matriculaSalario = matriculas.rendimentoMensal
    matriculaDataAdmissao = matriculas.dataInicioContrato.formatar('dd/MM/yyyy')
    formaPagamento = matriculas.formaPagamento
    matriculaNivelDescricao = matriculas.funcionario.nivelSalarial.descricao ?: matriculas.conselheiroTutelar.nivelSalarial.descricao ?: matriculas.aposentado.nivelSalarial.descricao ?: matriculas.pensionista.nivelSalarial.descricao
    matriculaClasseDescricao = matriculas.funcionario.classeReferencia.classe ?: matriculas.conselheiroTutelar.classeReferencia.classe ?: matriculas.aposentado.classeReferencia.classe ?: matriculas.pensionista.classeReferencia.classe
    matriculaReferenciaDescricao = matriculas.funcionario.classeReferencia.referencia ?: matriculas.conselheiroTutelar.classeReferencia.referencia ?: matriculas.aposentado.classeReferencia.referencia ?: matriculas.pensionista.classeReferencia.referencia
    matriculaCargoNome = matriculas.funcionario.cargo.descricao ?: matriculas.conselheiroTutelar.cargo.descricao ?: matriculas.estagiario.cargo.descricao
    matriculaHorasMes = matriculas.funcionario.quantidadeHorasMes ?: matriculas.conselheiroTutelar.quantidadeHorasMes ?: matriculas.estagiario.quantidadeHorasMes
    vinculoEmpregaticio = matriculas.funcionario.vinculoEmpregaticio.descricao ?: matriculas.conselheiroTutelar.vinculoEmpregaticio.descricao
    previdenciaFederal = matriculas.funcionario.previdenciaFederal ?: matriculas.conselheiroTutelar.previdenciaFederal
    previdenciaEstadual = matriculas.funcionario.previdenciaEstadual ?: matriculas.conselheiroTutelar.previdenciaEstadual ?: matriculas.aposentado.previdenciaEstadual ?: matriculas.pensionista.previdenciaEstadual
    previdenciaFundoAssistencia = matriculas.funcionario.previdenciaFundoAssistencia ?: matriculas.conselheiroTutelar.previdenciaFundoAssistencia ?: matriculas.aposentado.previdenciaFundoAssistencia ?: matriculas.pensionista.previdenciaFundoAssistencia
    previdenciaFundoPrevidencia = matriculas.funcionario.previdenciaFundoPrevidencia ?: matriculas.conselheiroTutelar.previdenciaFundoPrevidencia ?: matriculas.aposentado.previdenciaFundoPrevidencia ?: matriculas.pensionista.previdenciaFundoPrevidencia
    previdenciaFundoFinanceiro = matriculas.funcionario.previdenciaFundoFinanceiro ?: matriculas.conselheiroTutelar.previdenciaFundoFinanceiro ?: matriculas.aposentado.previdenciaFundoFinanceiro ?: matriculas.pensionista.previdenciaFundoFinanceiro
    matriculaCategoria = matriculas.funcionario.unidadePagamento ?: matriculas.conselheiroTutelar.unidadePagamento ?: matriculas.estagiario.unidadePagamento
    categoria = matriculas.funcionario.$unidadePagamento != "" ? matriculas.funcionario.$unidadePagamento.get("descricao") : ''
    agencia = matriculas.contaBancariaPagamento.agencia.numero + "-" + matriculas.contaBancariaPagamento.agencia.digito
    banco = matriculas.contaBancariaPagamento.numero + "-" + matriculas.contaBancariaPagamento.digito
    bancoNome = matriculas.contaBancariaPagamento.agencia.banco.nome
    
    // -------------------------- Dados históricos da matricula --------------------------        
    primeiroDiaMesCompetencia = competencia.toString() + "-01"
    competenciaInicioHistorico = primeiroDiaMesCompetencia.toString() + "T00:00:00.000"
    
    ultimoDiaMesCompetencia = UtilParam.retornaInicioFimMes(competenciaParaFiltro).fim
    competenciaFimHistorico = ultimoDiaMesCompetencia.formatar("yyyy-MM-dd")
    competenciaFimHistorico = competenciaFimHistorico.toString() + "T00:00:00.000"
    
    imprimir "competenciaInicioHistorico.toString(): " + competenciaInicioHistorico
    imprimir "competenciaFimHistorico.toString(): " + competenciaFimHistorico
    
    def criterioHistorico = "(origem.id in ($matriculaId) or id in ($matriculaId)) and inicioVigencia <= \"$competenciaFimHistorico\""
    imprimir "criterioMatricula: " + criterioHistorico
    def objeto = fonteHistoricoMatricula.buscaHistoricoMatricula(campos: "rendimentoMensal, funcionario(classeReferencia(classe, referencia), nivelSalarial(descricao), cargo(descricao)), conselheiroTutelar(classeReferencia(classe, referencia), nivelSalarial(descricao)), aposentado(classeReferencia(classe, referencia), nivelSalarial(descricao)), pensionista(classeReferencia(classe, referencia), nivelSalarial(descricao)), organograma(numero, descricao)", criterio: criterioHistorico, ordenacao: "inicioVigencia desc", primeiro: true, parametros: [limit: 1])
    imprimir "objeto: " + objeto
    
    if (objeto.size() > 0) {
      matriculaNivelDescricao = objeto.funcionario.nivelSalarial.descricao ?: objeto.conselheiroTutelar.nivelSalarial.descricao ?: objeto.aposentado.nivelSalarial.descricao ?: objeto.pensionista.nivelSalarial.descricao
      matriculaClasseDescricao = objeto.funcionario.classeReferencia.classe ?: objeto.conselheiroTutelar.classeReferencia.classe ?: objeto.aposentado.classeReferencia.classe ?: objeto.pensionista.classeReferencia.classe
      matriculaReferenciaDescricao = objeto.funcionario.classeReferencia.referencia ?: objeto.conselheiroTutelar.classeReferencia.referencia ?: objeto.aposentado.classeReferencia.referencia ?: objeto.pensionista.classeReferencia.referencia
      matriculaOrganogramaNumero = objeto.organograma.numero
      matriculaOrganogramaNome = objeto.organograma.descricao
      matriculaCargoNome = objeto.funcionario.cargo.descricao
      matriculaSalario = objeto.rendimentoMensal
    }
    
    // -------------------------- Percorrer de Eventos das Folhas --------------------------
    eventosProventos = []
    desconto = 0.0
    bruto = 0.0
    liquido = 0.0
    TaxaIRRF = 0.0
    mensagem = ""
    def camposEventos = "replicado, tipo, codigoEvento, descricaoEvento, valorReferencia, valorCalculado, classificacaoEvento, " +
      "lancamentoVariavel, lancamentoEvento(id, parcelas, dataInicial, dataFinal), " +
      "parcelasEvento(parcela, totalParcela, isEmprestimoRh, razaoSocial, valorParcela)"
    def eventosFolha = dadosFolha.buscaEventosDaFolha(campos: camposEventos, parametros: [idFolha: folhas.id]).collect { it }
    def dadosEmprestimoRh = [];
    for (eventos in eventosFolha) {
      
      def descricaoParcelas = ""
      exibeParcela = 'FALSO'
      
      def parcelasEventosLancadoVariavel = []
      def parcelasEventosLancadoRH = []      
      for (def it in eventos.parcelasEvento) {
        if (it.isEmprestimoRh) {
          parcelasEventosLancadoRH << it
          continue
        }
        parcelasEventosLancadoVariavel << it
      }
      
      
      parcelas = ''
      parcelaAtual = ''
      if (parcelasEventosLancadoVariavel.size() > 0 && parcelasEventosLancadoRH.size() == 0) {
        exibeParcela = 'VERDADEIRO'
        parcela = parcelasEventosLancadoVariavel.get(0)
        parcelaAtual = "${parcela.parcela}"
        parcelas = "${parcela.totalParcela}"        
      }
      
      
      def listParcela = getParcelasPagasPelaRh(matriculas, parcelasEventosLancadoRH)
      dadosEmprestimoRh.addAll(listParcela)
      if (listParcela.size() >= 1 && parcelasEventosLancadoVariavel.size() == 0) {
        exibeParcela = 'VERDADEIRO'
        parcela = dadosEmprestimoRh.last()
        parcelaAtual = "${parcela.parcela}"
        parcelas = "${parcela.totalParcela}"
      }
      
      
      eventoCodigo = eventos.codigoEvento
      eventoDescricao = eventos.descricaoEvento
      eventoTipo = eventos.tipo
      eventoValorReferencia = eventos.valorReferencia
      eventoValorCalculado = eventos.valorCalculado
      eventoClassificacao = eventos.classificacaoEvento
      
      if (eventos.replicado) continue
      
      if (eventoTipo == 'DESCONTO') {
        desconto += eventos.valorCalculado
      }
      if (eventoTipo == 'VENCIMENTO') {
        bruto += eventos.valorCalculado
      }
      liquido = bruto - desconto
      
      if ((eventoTipo == 'VENCIMENTO') || (eventoTipo == 'DESCONTO')) {
        eventosProventos << [
          eventoCodigo         : eventoCodigo,
          eventoDescricao      : eventoDescricao + descricaoParcelas,
          eventoTipo           : eventoTipo,
          eventoValorReferencia: eventoValorReferencia,
          eventoValorCalculado : eventoValorCalculado,
          exibeParcela         : exibeParcela,
          parcelas             : parcelas,
          parcelaAtual         : parcelaAtual
        ]
      }
      
      eventosProventos = eventosProventos.sort { a, b -> b.eventoTipo <=> a.eventoTipo ?: a.eventoCodigo <=> b.eventoCodigo }
      
      if ((eventoClassificacao == 'IRRF') || (eventoClassificacao == 'IRRF13SAL')) {
        TaxaIRRF += eventoValorReferencia
      }
      
      if(eventoClassificacao == 'DIFERENCAECONSIGNADO'){
        if(!adicionadoMensagemEConsignado){
          adicionadoMensagemEConsignado = true
          mensagem += "Atenção: Valor de ${formatarValorMonetario(eventos.valorCalculado)} do eConsignado não foi descontado em folha. Contate a instituição financeira para regularizar a parcela do mês ${ultimoDiaMesCompetencia.formatar("MM/yyyy")}."
        }  
      }
    }
    
    valorBaseFgts = 0
    valorBaseIRRF = 0
    valorBasePrevEst = 0
    valorBasePrevFed = 0
    valorBaseFundoAssist = 0
    valorBaseFundoFin = 0
    valorBaseFundoPrev = 0
    basesFolha = dadosFolha.buscaComposicoesBasesFolha(campos: "classificacaoBaseCalculo, valor", parametros: [idFolha: folhas.id])
    for (bases in basesFolha) {
      imprimir "bases.classificacaoBaseCalculo: " + bases.classificacaoBaseCalculo
      // -------------------------- Percorrendo bases da Previdência Federal --------------------------
      if (previdenciaFederal && ['INSS_13_SALARIO', 'INSS', 'INSS_FERIAS'].contains(bases.classificacaoBaseCalculo)) {
        valorBasePrevFed += bases.valor
      }
      
      // -------------------------- Percorrendo bases da Previdência Estadual --------------------------
      if (previdenciaEstadual && ['PREV_ESTADUAL', 'PREV_ESTADUAL_13_SALARIO', 'PREV_ESTADUAL_FERIAS'].contains(bases.classificacaoBaseCalculo)) {
        valorBasePrevEst += bases.valor
      }
      
      /*
* Esta base de cálculo não é considerada como base de cálculo oficial
*      
* // -------------------------- Percorrendo bases do Fundo Assistência --------------------------
*if (previdenciaFundoAssistencia && ['FUNDO_ASSISTENCIA','FUNDO_ASSISTENCIA_13_SALARIO','FUNDO_ASSISTENCIA_FERIAS'].contains(bases.classificacaoBaseCalculo)) {
valorBaseFundoAssist += bases.valor
*}
*
*/
      
      // -------------------------- Percorrendo bases do Fundo de Previdência --------------------------
      if (previdenciaFundoPrevidencia && ['FUNDO_PREVIDENCIA', 'FUNDO_PREVIDENCIA_13_SALARIO', 'FUNDO_PREVIDENCIA_FERIAS'].contains(bases.classificacaoBaseCalculo)) {
        valorBaseFundoPrev += bases.valor
      }
      
      // -------------------------- Percorrendo bases do Fundo Financeiro --------------------------
      if (previdenciaFundoFinanceiro && ['FUNDO_FINANCEIRO', 'FUNDO_FINANCEIRO_13_SALARIO', 'FUNDO_FINANCEIRO_FERIAS'].contains(bases.classificacaoBaseCalculo)) {
        valorBaseFundoFin += bases.valor
      }
      
      // -------------------------- Percorrendo bases do FGTS --------------------------
      if (['FGTS_13_SALARIO', 'FGTS_AVISO_PREVIO', 'FGTS_FERIAS', 'FGTS'].contains(bases.classificacaoBaseCalculo)) {
        valorBaseFgts += bases.valor
      }
      
      // -------------------------- Percorrendo bases de IRRF --------------------------
      if (['IRRF', 'IRRF_13_SALARIO', 'IRRF_FERIAS_RESCISAO', 'IRRF_FERIAS'].contains(bases.classificacaoBaseCalculo)) {
        valorBaseIRRF += bases.valor
      }
    }
    
    // -------------------------- Percorrer de FGTS Mês das Folhas --------------------------
    ValorMesFgts = 0
    for (eventoFGTS in eventosFolha) {
      if (['FGTS13SAL', 'FGTSAVPRE', 'FGTSSOBFERIAS', 'FGTS'].contains(eventoFGTS.classificacaoEvento)) {
        ValorMesFgts += eventoFGTS.valorCalculado
      }
    }
    
    // Inserção de Linha na Fonte Dinâmica
    fonte.inserirLinha(
      processamento: processamento,
      subProcessamento: subProcessamento,
      matriculaNumero: matriculaNumero,
      matriculaContrato: matriculaContrato,
      bruto: bruto,
      desconto: desconto,
      liquido: liquido,
      dataPagamento: dataPagamento,
      valorBasePrevFed: valorBasePrevFed,
      valorBasePrevEst: valorBasePrevEst,
      valorBaseFundoAssist: valorBaseFundoAssist,
      valorBaseFundoPrev: valorBaseFundoPrev,
      valorBaseFundoFin: valorBaseFundoFin,
      valorBaseFgts: valorBaseFgts,
      ValorMesFgts: ValorMesFgts,
      valorBaseIRRF: valorBaseIRRF,
      TaxaIRRF: TaxaIRRF,
      pessoaNome: nomeSocial ?: pessoaNome,
      pessoaCPF: pessoaCPF,
      pessoaPis: pessoaPis,
      matriculaCargoNome: Caracteres.capitaliza(matriculaCargoNome),
      matriculaOrganogramaNumero: matriculaOrganogramaNumero,
      matriculaOrganogramaNome: Caracteres.capitaliza(matriculaOrganogramaNome),
      matriculaSalario: matriculaSalario,
      matriculaNivelDescricao: matriculaNivelDescricao,
      matriculaClasseDescricao: matriculaClasseDescricao,
      matriculaReferenciaDescricao: matriculaReferenciaDescricao,
      matriculaCategoria: matriculaCategoria,
      matriculaDataAdmissao: matriculaDataAdmissao,
      categoria: categoria,
      grupoFuncional: grupoFuncional,
      matriculaHorasMes: matriculaHorasMes,
      mensagem: mensagem ?: "",
      formaPagamento: formaPagamento,
      agencia: agencia,
      banco: banco,
      bancoNome: bancoNome,
      competenciaFiltro: competenciaParaFiltro,
      vinculoEmpregaticio: vinculoEmpregaticio,
      eventosProventos: eventosProventos,
      dadosEmprestimoRh: dadosEmprestimoRh,
      matriculaId: matriculaId
    )
  }
}

def getParcelasPagasPelaRh(matricula, List parcelasEventos) {
  def resultList = []
  parcelasEventos.each { parcela ->
    resultList << [
      razaoSocial : parcela.razaoSocial,
      parcela     : parcela.parcela,
      totalParcela: parcela.totalParcela,
      valorParcela: parcela.valorParcela
    ]
  }
  
  return resultList
}

def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

def formatarValorMonetario(valor) {
  if (valor == nulo) {
    return "R\$ 0,00"
  }

  valor = Numeros.arredonda(valor, 2)
  def valorTexto = (valor + "").substituir(".", ",")
  return "R\$ ${valorTexto}"
}


//Retorno dos Dados
retornar fonte
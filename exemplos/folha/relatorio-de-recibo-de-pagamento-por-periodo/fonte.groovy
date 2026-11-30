UtilParam = importar("utilitario_parametro")
histMatricula = importar('dados_historico_matricula')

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
  valorBaseFundoPrev          : Esquema.numero,
  valorBaseFundoFin           : Esquema.numero,
  valorBaseFgts               : Esquema.numero,
  ValorMesFgts                : Esquema.numero,
  valorBaseIRRF               : Esquema.numero,
  TaxaIRRF                    : Esquema.numero,
  pessoaNome                  : Esquema.caracter,
  pessoaCPF                   : Esquema.caracter,
  pessoaPis					  : Esquema.caracter,
  matriculaCargoNome          : Esquema.caracter,
  matriculaOrganogramaNumero  : Esquema.caracter,
  matriculaOrganogramaNome    : Esquema.caracter,
  matriculaSalario            : Esquema.numero,
  matriculaNivelDescricao     : Esquema.caracter,
  matriculaClasseDescricao    : Esquema.caracter,
  matriculaReferenciaDescricao: Esquema.caracter,
  matriculaCategoria          : Esquema.caracter,
  matriculaDataAdmissao       : Esquema.data,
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
  eventosProventos            : Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero,
    exibeParcela         : Esquema.caracter,
    parcelas             : Esquema.caracter,
    parcelaAtual         : Esquema.caracter
  ]))
]

// Parâmetro de Matrículas
/*matriculaSelecao = nulo
if (parametros.matriculaSelecao.selecionado.size() > 0) {
matriculaSelecao = ("" + parametros.matriculaSelecao.selecionados).substituir("[", "").substituir("]", "")
}*/

matriculaSelecao = parametros.matriculaSelecao?.selecionado?.valor?:nulo

// Parâmetro Competência
competenciaInicialAux = parametros.competenciaInicial.valor
competenciaInicial = UtilParam.retornaInicioFimMes(competenciaInicialAux).inicio

competenciaFinalAux = parametros.competenciaFinal.valor
competenciaFinal = UtilParam.retornaInicioFimMes(competenciaFinalAux).fim

// Parâmetro Seleção Avançada
filtroSelecaoAvancada = ''
  if (parametros.selecaoAvancada?.selecionados?.size() > 0) {
    selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
    filtroSelecaoAvancada = "id in ($selecaoId)"
  }


// Parâmetro de Processamentos
processamentosSelecao = []
parametros.processamentos.selecionados.each() { item ->
  processamentosSelecao << item.valor
}

// Parâmetro de Sub-Processamentos
subTipoProcessamentoSelecao = []
parametros.subTipoProcessamento.selecionados.each() { item ->
  subTipoProcessamentoSelecao << item.valor
}

// Parâmetros de Líquidos
liquidoInicial = parametros.liquidoInicial.valor// != null ? parametros.liquidoInicial.valor : 0.00
liquidoFinal = parametros.liquidoFinal.valor// != null ? parametros.liquidoFinal.valor : 9999999.99

// Parâmetros de Salário Contratual
salContratualInicial = parametros.salContratualInicial.valor// != null ? parametros.salContratualInicial.valor : 0.00
salContratualFinal = parametros.salContratualFinal.valor// != null ? parametros.salContratualFinal.valor : 9999999.99

// Parâmetro de Mensagem
mensagem = parametros.mensagem.valor


// Parâmetro de eventos de réplica
exibeEventoFerias = parametros.exibeEventoFerias.selecionado
paramExibeParcelas = parametros.paramExibeParcelas.selecionado
//exibirDadosHistoricos = parametros.exibirDadosHistoricos.selecionado


// Fontes de Dados Utilizadas
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes
dadosMatricula = Dados.pessoal.v2.matriculas
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula 
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

listaIdMatricula = []
mapaEventosDaFolha = [:]
registro = []

criterioFolha = "competencia >= '${competenciaInicial.formatar("yyyy-MM")}' and competencia <= '${competenciaFinal.formatar("yyyy-MM")}' and tipoProcessamento in ('${processamentosSelecao.join("','")}') and subTipoProcessamento in ('${subTipoProcessamentoSelecao.join("','")}')"

if (matriculaSelecao) {
  criterioFolha += " and matricula.id = ${matriculaSelecao}"
}

if (liquidoInicial) {
  criterioFolha += " and valorLiquido >= ${liquidoInicial}"
}
if (liquidoFinal) {
  criterioFolha += " and valorLiquido <= ${liquidoFinal}"
}
if (salContratualInicial) {
  criterioFolha += " and matricula.rendimentoMensal >= ${salContratualInicial}"
}
if (salContratualFinal) {
  criterioFolha += " and matricula.rendimentoMensal <= ${salContratualFinal}"
}

imprimir "criterioFolha: " + criterioFolha



// -------------------------- Percorrer das Folhas --------------------------
camposFolha = "tipoProcessamento, subTipoProcessamento, dataPagamento, id, competencia, matricula(id)"
listaFolhas = dadosFolha.busca(campos: camposFolha, criterio: criterioFolha,  parametros: [selecaoAvancada: filtroSelecaoAvancada]).collect{it}

listaIdMatricula = listaFolhas.matricula.id

listIdsFolhas = listaFolhas.id

listIdsFolhas.collate(50).each { listIds -> 
  getMapEventosFolhas(listIds)
}

camposMatricula = "codigoMatricula(numero, contrato),pessoa(id, nome, cpf, pis), organograma(numero, descricao), grupoFuncional(descricao), dataInicioContrato, rendimentoMensal, formaPagamento, contaBancariaPagamento(agencia(numero, digito, banco(nome)), numero, digito), funcionario(nivelSalarial(descricao), classeReferencia(classe, referencia), cargoComissionado(descricao), cargo(descricao), quantidadeHorasMes, vinculoEmpregaticio(descricao), previdenciaFederal, previdenciaEstadual, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, unidadePagamento), conselheiroTutelar(nivelSalarial(descricao), classeReferencia(classe, referencia)), aposentado(nivelSalarial(descricao), classeReferencia(classe, referencia)), pensionista(nivelSalarial(descricao), classeReferencia(classe, referencia)), id"

mapMatricula = [:]


listaIdMatricula.collate(100).each { item -> 
  criterioMatricula = "id in (${item.join(',')})"
  mapMatricula += dadosMatricula.busca(campos: camposMatricula, criterio: criterioMatricula).collectEntries{[it.id, it]}
}



listaFolhas.each{ folhas ->
  //imprimir folhas
  matriculas = mapMatricula[folhas.matricula.id]
  
  //imprimir mapMatricula
  matriculaId = matriculas.id
  nomeSocial = getNomeSocial(matriculas.pessoa.id)
  pessoaNome = matriculas.pessoa.nome
  pessoaPis = matriculas.pessoa.pis
  pessoaCPF = matriculas.pessoa?.cpf?:null
  matriculaOrganogramaNumero = matriculas.organograma.numero
  matriculaOrganogramaNome = matriculas.organograma.descricao
  grupoFuncional = matriculas.grupoFuncional.descricao
  matriculaSalario = matriculas.rendimentoMensal
  matriculaDataAdmissao = matriculas.dataInicioContrato
  formaPagamento = matriculas.formaPagamento
  matriculaNivelDescricao = matriculas.funcionario.nivelSalarial.descricao ?: matriculas.conselheiroTutelar.nivelSalarial.descricao ?: matriculas.aposentado.nivelSalarial.descricao ?: matriculas.pensionista.nivelSalarial.descricao
  matriculaClasseDescricao = matriculas.funcionario.classeReferencia.classe ?: matriculas.conselheiroTutelar.classeReferencia.classe ?: matriculas.aposentado.classeReferencia.classe ?: matriculas.pensionista.classeReferencia.classe
  matriculaReferenciaDescricao = matriculas.funcionario.classeReferencia.referencia ?: matriculas.conselheiroTutelar.classeReferencia.referencia ?: matriculas.aposentado.classeReferencia.referencia ?: matriculas.pensionista.classeReferencia.referencia
  matriculaCargoNome = matriculas.funcionario.cargoComissionado.descricao ? matriculas.funcionario.cargoComissionado.descricao : matriculas.funcionario.cargo.descricao
  matriculaHorasMes = matriculas.funcionario.quantidadeHorasMes
  vinculoEmpregaticio = matriculas.funcionario.vinculoEmpregaticio.descricao
  previdenciaFederal = matriculas.funcionario.previdenciaFederal
  previdenciaEstadual = matriculas.funcionario.previdenciaEstadual
  previdenciaFundoPrevidencia = matriculas.funcionario.previdenciaFundoPrevidencia
  previdenciaFundoFinanceiro = matriculas.funcionario.previdenciaFundoFinanceiro  
  matriculaCategoria = matriculas.funcionario.unidadePagamento
  categoria = matriculas.funcionario.unidadePagamento
  agencia = matriculas.contaBancariaPagamento.agencia.numero + "-" + matriculas.contaBancariaPagamento.agencia.digito
  banco = matriculas.contaBancariaPagamento.numero + "-" + matriculas.contaBancariaPagamento.digito
  bancoNome = matriculas.contaBancariaPagamento.agencia.banco.nome
  
  processamento = folhas.$tipoProcessamento.get("descricao")
  subProcessamento = folhas.$subTipoProcessamento.get("descricao")
  dataPagamento = folhas.dataPagamento
  competenciaPrimeiroDia = UtilParam.retornaInicioFimMes(folhas.competencia).inicio
  competencia = Date.parse("yyyy-MM", folhas.competencia.toString()).format("MM/yyyy")
  rendimentoMensalFolha = matriculas.rendimentoMensal
  matriculaNumero = matriculas.codigoMatricula.numero
  matriculaContrato = matriculas.codigoMatricula.contrato
  
  // -------------------------- Dados históricos da matricula -------------------------- 
  
  competenciaUltimoDia = UtilParam.retornaInicioFimMes(folhas.competencia).fim
  competenciaFimHistorico = competenciaUltimoDia.formatar("yyyy-MM-dd") + 'T00:00:00.000'
  def criterioHistorico = " (origem.id in ($matriculaId) or id in ($matriculaId)) and inicioVigencia <= \"$competenciaFimHistorico\"" //(origem.id in ($matriculaId) or id in ($matriculaId))
  //imprimir "criterioMatricula: " + criterioHistorico
  def objeto = fonteHistoricoMatricula.buscaHistoricoMatricula(campos: "rendimentoMensal, funcionario(classeReferencia(classe, referencia), nivelSalarial(descricao), cargo(descricao)), conselheiroTutelar(classeReferencia(classe, referencia), nivelSalarial(descricao)), aposentado(classeReferencia(classe, referencia), nivelSalarial(descricao)), pensionista(classeReferencia(classe, referencia), nivelSalarial(descricao)), organograma(numero, descricao)", criterio: criterioHistorico, ordenacao: "inicioVigencia desc" ,primeiro: true, parametros: [limit: 1])
  //imprimir "objeto: " + objeto
  
  if(objeto.size() > 0){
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
  camposEventos = "replicado, tipo, codigoEvento, descricaoEvento, valorReferencia, valorCalculado, classificacaoEvento, lancamentoVariavel, lancamentoEvento(id, parcelas, dataInicial, dataFinal)"
  eventosFolha = mapaEventosDaFolha[folhas.id]//dadosFolha.buscaEventosDaFolha(campos: camposEventos, parametros: [idFolha: folhas.id])
  for (eventos in eventosFolha) {
    exibeParcela = 'FALSO'
    parcelas = ''
    parcelaAtual = ''
    
    if (exibeEventoFerias.toString() == "NAO" && eventos.replicado) {
      continue
    }
    
    eventoCodigo = eventos.codigoEvento
    eventoDescricao = eventos.descricaoEvento
    eventoTipo = eventos.tipo
    eventoValorReferencia = eventos.valorReferencia
    eventoValorCalculado = eventos.valorCalculado
    eventoClassificacao = eventos.classificacaoEvento
    
    if (eventoTipo == 'DESCONTO'){
      desconto += eventos.valorCalculado
    }
    if (eventoTipo == 'VENCIMENTO'){
      bruto += eventos.valorCalculado
    }
    liquido = bruto - desconto
    
    if ((eventoTipo == 'DESCONTO') || (eventoTipo == 'INFORMATIVO_MENOS')) {
      codigoLancamentoEvento = eventos.lancamentoEvento.id
      if (eventos.lancamentoVariavel) {
        if (codigoLancamentoEvento != '' && codigoLancamentoEvento != 0) {
          totalParcelas = eventos.lancamentoEvento.parcelas
          dataInicial = eventos.lancamentoEvento.dataInicial
          dataFinal = eventos.lancamentoEvento.dataFinal
          
          if ((Datas.diferencaMeses(dataInicial, competenciaPrimeiroDia) > 0 || Datas.diferencaDias(dataInicial, competenciaPrimeiroDia) > 0) || dataInicial.formatar('01/MM/yyyy') == competenciaPrimeiroDia.formatar('dd/MM/yyyy')) {
            if(paramExibeParcelas.toString() == "SIM"){
              exibeParcela = 'VERDADEIRO'
              parcelas = totalParcelas + 1
              parcelaAtual = (Datas.diferencaMeses(dataInicial, competenciaPrimeiroDia) + 1)
            }
          } else {
            if(paramExibeParcelas.toString() == "SIM"){
              exibeParcela = 'VERDADEIRO'
              parcelas = totalParcelas.toString()
              parcelaAtual = totalParcelas.toString()
            }
          }       
          
        }
      }
    }
    
    if ((eventoTipo == 'VENCIMENTO') || (eventoTipo == 'DESCONTO')) {
      eventosProventos << [
        eventoCodigo         : eventoCodigo,
        eventoDescricao      : eventoDescricao,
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
  }         
  
  valorBaseFgts = 0
  valorBaseIRRF = 0
  valorBasePrevEst = 0
  valorBasePrevFed = 0
  valorBaseFundoFin = 0
  valorBaseFundoPrev = 0
  basesFolha = dadosFolha.buscaComposicoesBasesFolha(campos: "classificacaoBaseCalculo, valor", parametros: [idFolha: folhas.id])
  for (bases in basesFolha) {
    // imprimir "bases.classificacaoBaseCalculo: " + bases.classificacaoBaseCalculo
    // -------------------------- Percorrer da Base de Previdência Federal --------------------------
    if (previdenciaFederal && ['INSS_13_SALARIO','INSS','INSS_FERIAS'].contains(bases.classificacaoBaseCalculo)) {
      valorBasePrevFed += bases.valor
    }
    
    // -------------------------- Percorrer da Base de Previdência Estadual --------------------------
    if (previdenciaEstadual && ['PREV_ESTADUAL','PREV_ESTADUAL_13_SALARIO','PREV_ESTADUAL_FERIAS'].contains(bases.classificacaoBaseCalculo)) {
      valorBasePrevEst += bases.valor
    }
    
    // -------------------------- Percorrer de Base FundoPrev das Folhas --------------------------
    if (previdenciaFundoPrevidencia && ['FUNDO_PREVIDENCIA','FUNDO_PREVIDENCIA_13_SALARIO','FUNDO_PREVIDENCIA_FERIAS'].contains(bases.classificacaoBaseCalculo)) {
      valorBaseFundoPrev += bases.valor
    }
    
    // -------------------------- Percorrer de Base FundoFin das Folhas --------------------------
    if (previdenciaFundoFinanceiro && ['FUNDO_FINANCEIRO','FUNDO_FINANCEIRO_13_SALARIO','FUNDO_FINANCEIRO_FERIAS'].contains(bases.classificacaoBaseCalculo)) {
      valorBaseFundoFin += bases.valor
    }
    
    // -------------------------- Percorrer de Base FGTS das Folhas --------------------------
    if (['FGTS_13_SALARIO','FGTS_AVISO_PREVIO','FGTS_FERIAS','FGTS'].contains(bases.classificacaoBaseCalculo)) {
      valorBaseFgts += bases.valor
    }
    
    // -------------------------- Percorrer de Base IRRF das Folhas --------------------------
    if (['IRRF','IRRF_13_SALARIO','IRRF_FERIAS_RESCISAO','IRRF_FERIAS'].contains(bases.classificacaoBaseCalculo)) {
      valorBaseIRRF += bases.valor
    }
  }
  // -------------------------- Percorrer de FGTS Mês das Folhas --------------------------
  ValorMesFgts = 0
  for (eventoFGTS in eventosFolha) {
    if (['FGTS13SAL','FGTSAVPRE','FGTSSOBFERIAS','FGTS'].contains(eventoFGTS.classificacaoEvento)) {
      ValorMesFgts += eventoFGTS.valorCalculado
    }
  }
  
  // Inserção de Linha na Fonte Dinâmica
  imprimir "bruto:" + bruto.getClass()
  registro << [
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
    valorBaseFundoPrev: valorBaseFundoPrev,
    valorBaseFundoFin: valorBaseFundoFin,
    valorBaseFgts: valorBaseFgts,
    ValorMesFgts: ValorMesFgts,
    valorBaseIRRF: valorBaseIRRF,
    TaxaIRRF: TaxaIRRF,
    pessoaNome : nomeSocial ?: pessoaNome,
    pessoaCPF : pessoaCPF,
    pessoaPis : pessoaPis,
    matriculaCargoNome: matriculaCargoNome.capitaliza,
    matriculaOrganogramaNumero: matriculaOrganogramaNumero,
    matriculaOrganogramaNome: matriculaOrganogramaNome.capitaliza,
    matriculaSalario: matriculaSalario,
    matriculaNivelDescricao: matriculaNivelDescricao,
    matriculaClasseDescricao: matriculaClasseDescricao,
    matriculaReferenciaDescricao: matriculaReferenciaDescricao,
    matriculaCategoria: matriculaCategoria,
    matriculaDataAdmissao: matriculaDataAdmissao,
    categoria: categoria,
    grupoFuncional: grupoFuncional,
    matriculaHorasMes: matriculaHorasMes,
    mensagem: mensagem == null ? '' : mensagem.toString(),
    formaPagamento: formaPagamento,
    agencia: agencia,
    banco: banco,
    bancoNome: bancoNome,
    competenciaFiltro: competencia,
    competenciaSort: folhas.competencia.toString(),
    vinculoEmpregaticio: vinculoEmpregaticio,
    eventosProventos: eventosProventos
  ]
}

def getMapEventosFolhas(folhasIds) {
  dadosFolha.buscaEventosDeFolhas(campos: "folhaId, replicado, tipo, codigoEvento, descricaoEvento, valorReferencia, valorCalculado, classificacaoEvento, lancamentoVariavel, lancamentoEvento(id, parcelas, dataInicial, dataFinal)", parametros: [folhasIds: folhasIds.join(',')]).each { 
    if (!mapaEventosDaFolha[it.folhaId]) {
      mapaEventosDaFolha[it.folhaId] = [it]  
    } else {
      mapaEventosDaFolha[it.folhaId] << it  
    }
  }
}


registro.sort { it.competenciaSort }


for (item in registro) {
  fonte.inserirLinha(item)
  //imprimir item
}


def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

//Retorno dos Dados
retornar fonte
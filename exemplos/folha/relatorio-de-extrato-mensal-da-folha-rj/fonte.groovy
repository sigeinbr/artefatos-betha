UtilParam = importar("utilitario_parametro")
//Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  competencia                 : Esquema.data,
  processamento               : Esquema.caracter,
  subProcessamento            : Esquema.caracter,
  matriculaNumero             : Esquema.inteiro,
  matriculaContrato           : Esquema.inteiro,
  numeroMatriculaFormatado	  : Esquema.caracter,
  optanteFgts                 : Esquema.caracter,
  matriculaLotacaoFisica      : Esquema.caracter,
  bruto                       : Esquema.numero,
  desconto                    : Esquema.numero,
  liquido                     : Esquema.numero,
  dataPagamento               : Esquema.data,
  eventosProventos            : Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero,
    eventoExibeParcela   : Esquema.caracter,
    eventoParcelas       : Esquema.caracter,
    eventoParcelaAtual   : Esquema.caracter
  ])),
  eventosDescontos            : Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero,
    exibeParcela         : Esquema.caracter,
    parcelas             : Esquema.caracter,
    parcelaAtual         : Esquema.caracter
  ])),
  valorBaseFGTS               : Esquema.numero,
  valorTotalBasePrevidencia   : Esquema.numero,
  valorBaseIRRF               : Esquema.numero,
  pessoaNome                  : Esquema.caracter,
  pessoaCPF                   : Esquema.caracter,
  matriculaCargoNome          : Esquema.caracter,
  matriculaCargoComissionadoNome:Esquema.caracter,
  matriculaOrganogramaNumero  : Esquema.caracter,
  matriculaOrganogramaNome    : Esquema.caracter,
  matriculaSalario            : Esquema.numero,
  matriculaNivelDescricao     : Esquema.caracter,
  matriculaClasseDescricao    : Esquema.caracter,
  matriculaReferenciaDescricao: Esquema.caracter,
  matriculaCategoria          : Esquema.caracter,
  matriculaDataAdmissao       : Esquema.caracter,
  grupoFuncional              : Esquema.caracter,
  matriculaHorasMes           : Esquema.numero,
  matriculaVinculoDescricao   : Esquema.caracter,
  tipoProcessamentoString     : Esquema.caracter,
  subTipoProcessamentoString  : Esquema.caracter,
  secretariaQuebra            : Esquema.caracter,
  quebraCampo 				  : Esquema.caracter
]

//Parâmetros
exibeEventoFerias = parametros.exibeEventoFerias.selecionado
exibeEventosInformativos = parametros.exibeEventosInformativos.selecionado.valor
tipoPrevidencia = parametros.tipoPrevidencia.selecionado.valor

//Primeiro dia do mes da competencia

competenciaParam = parametros.competencia.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam).inicio
primeiroDiaMesCompetencia = competencia

String matriculasSelecao = ''
if(parametros.matriculaSelecao.selecionados.size() > 0) {
  matriculaSelecao = ("" + parametros.matriculaSelecao.selecionados).substituir("[", "").substituir("]", "");
  matriculasSelecao = "matricula.id in ($matriculaSelecao)"
}

String filtroSelecaoAvancada = ''
if(parametros.selecaoAvancada.selecionados.size() > 0) {
  String selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
} 

// Parâmetro de Processamentos
List processamentosSelecao = parametros.processamentos.selecionados.collect{ it.valor }

// Parâmetro de Sub Tipo de Processamentos
List subProcessamentosSelecao = parametros.subTipoProcessamento.selecionados.collect{ it.valor }

// Parâmetros de Líquidos
liquidoInicial = parametros.liquidoInicial.valor != null ? parametros.liquidoInicial.valor : -9999999.99
liquidoFinal = parametros.liquidoFinal.valor != null ? parametros.liquidoFinal.valor : 9999999.99

String matriculaLotacaoFisica = ''

// -------------------------- Ordenações e Quebras --------------------------

String ordenar = "${parametros.ordem.selecionado}"
String quebra = 'SEM_QUEBRA'

if ( parametros.quebra.selecionado ) quebra = "${parametros.quebra.selecionado}";
imprimir "quebra: " + quebra

// ------------ Criando String Tipo Processamento para exibir cabeçalho ---------------

Map tiposProcessamento = [
  MENSAL                 : 'Mensal',
  DECIMO_TERCEIRO_SALARIO: '13° Salário',
  RESCISAO               : 'Rescisão',
  FERIAS                 : 'Férias'
]

List listTipoProcessamento = processamentosSelecao.collect{ el -> tiposProcessamento[el] }
String tipoProcessamentoString = listTipoProcessamento.join(", ")

// ------------ Criando String Sub Tipo Processamento para exibir cabeçalho ---------------

Map subTiposProcessamento = [
  ADIANTAMENTO: 'Adiantamento',
  INTEGRAL    : 'Integral',
  COMPLEMENTAR: 'Complementar'
]

List listSubTipoProcessamento = subProcessamentosSelecao.collect{ el -> subTiposProcessamento[el] }
String subTipoProcessamentoString = listSubTipoProcessamento.join(", ")


//Fontes utilizadas
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes
dadosMatricula = Dados.pessoal.v2.matriculas

//Percorrer das fontes utilizadas
// -------------------------- Folhas --------------------------
// -------------------------- Matrículas --------------------------
retornoLista = []
dadosListaMatricula = []
secretaria = ''
matriculaOrganogramaNome = ''

// ------------------ Busca folha da matrícula de acordo com o filtro passado --------------------
mesPosterior = Datas.adicionaMeses(competencia, 1)
dataPagamentoInicio = Datas.data(Datas.ano(competencia), Datas.mes(competencia), 1)
dataPagamentoFim = Datas.removeDias(mesPosterior, 1)

imprimir "Mês Posterior : " + mesPosterior
imprimir "Data de Pagamento Inicio : " + dataPagamentoInicio
imprimir "Data de Pagamento Fim : " + dataPagamentoFim

// Parâmetro de Data de Referência
String dataReferencia = parametros.dataReferencia.selecionado.toString()
dataPagamento = parametros.dataPagamento?.valor?:competencia

if (dataReferencia == 'dataPagamento') {
  criterioFolha = Criterio.onde('valorLiquido').maiorOuIgualQue(liquidoInicial)
  .e('valorLiquido').menorOuIgualQue(liquidoFinal)
  .e('dataPagamento').igual(dataPagamento, [formatacao: 'yyyy-MM-dd'])
  .e('subTipoProcessamento').contidoEm(subProcessamentosSelecao)
  .e('tipoProcessamento').contidoEm(processamentosSelecao);
} else {
  criterioFolha = Criterio.onde('valorLiquido').maiorOuIgualQue(liquidoInicial)
  .e('valorLiquido').menorOuIgualQue(liquidoFinal)
  .e('competencia').igual(competencia.formatar("yyyy-MM"))
  .e('subTipoProcessamento').contidoEm(subProcessamentosSelecao)
  .e('tipoProcessamento').contidoEm(processamentosSelecao);
}

criterioFolha = criterioFolha.toString()
if ( matriculasSelecao != '' ){
  criterioFolha += " and $matriculasSelecao"
}

imprimir "criterioFolha : " + criterioFolha

camposMat = "id, tipoProcessamento, subTipoProcessamento, codigoMatricula(numero, contrato, digitoVerificador), matricula(codigoMatricula(numero, contrato), grupoFuncional(descricao, id), organograma(configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso), id, numero, nivel, descricao), funcionario(previdenciaFederal, previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, unidadePagamento, quantidadeHorasMes, classeReferencia(id, classe, referencia), nivelSalarial(id, descricao, valor, cargaHoraria), vinculoEmpregaticio(descricao), cargo(id, descricao, tipo(id, descricao, classificacao), cbo(id, codigoClassificacao, descricao, nivel)), cargoComissionado(id, descricao, tipo(id, descricao, classificacao), cbo(id, codigoClassificacao, descricao, nivel))), pessoa(nome, id, cpf, dataNascimento, pis), tipo, dataInicioContrato, formaPagamento, situacao, rendimentoMensal)"

def dadosFolhasMatriculas = dadosFolha.busca(criterio: criterioFolha, campos : camposMat, parametros:["selecaoAvancada": filtroSelecaoAvancada] ) 

se(tipoPrevidencia == "FUNDO_PREVIDENCIA"){
  dadosFolhasMatriculas = dadosFolhasMatriculas.findAll{s -> s.matricula.funcionario.previdenciaFundoPrevidencia == true}.collect()
}
se(tipoPrevidencia == "FUNDO_FINANCEIRO"){
  dadosFolhasMatriculas = dadosFolhasMatriculas.findAll{s -> s.matricula.funcionario.previdenciaFundoFinanceiro == true}.collect()
}
se(tipoPrevidencia == "PREVIDENCIA_FEDERAL"){
  dadosFolhasMatriculas = dadosFolhasMatriculas.findAll{s -> s.matricula.funcionario.previdenciaFederal == true}.collect()
}

for (folhas in dadosFolhasMatriculas) {
  def matriculas = folhas.matricula
  
  pessoaNome = matriculas.pessoa.nome
  pessoaCPF = matriculas.pessoa.cpf
  matriculaCargoNome = matriculas.funcionario?.cargo?.descricao?:""
  matriculaCargoComissionadoNome = matriculas.funcionario?.cargoComissionado?.descricao?:""
  matriculaOrganogramaNumero = matriculas.organograma.numero
  matriculaOrganogramaNome = matriculas.organograma.descricao
  matriculaOrganogramaId = matriculas.organograma.id
  matriculaSalario = matriculas.rendimentoMensal
  matriculaNivelDescricao = matriculas.funcionario.nivelSalarial.descricao
  matriculaClasseDescricao = matriculas.funcionario.classeReferencia.classe
  matriculaReferenciaDescricao = matriculas.funcionario.classeReferencia.referencia
  matriculaCategoria = matriculas.funcionario.unidadePagamento.capitaliza
  matriculaDataAdmissao = matriculas.dataInicioContrato.formatar('dd/MM/yyyy')
  grupoFuncional = matriculas.grupoFuncional.descricao
  matriculaHorasMes = matriculas.funcionario.quantidadeHorasMes
  matriculaVinculoDescricao = matriculas.funcionario.vinculoEmpregaticio.descricao
  
  
  // ------------------ Busca lotação fisica da matrícula --------------------
  criterioLotacaoFisica = Criterio.onde('dataInicio').menorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd']).e(Criterio.grupo(Criterio.onde('dataFim').maiorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd']).ou('dataFim').ehNulo()))
  
  dadosMatricula.buscaMatriculaLotacaoFisica(campos: "lotacaoFisica.descricao", parametros: [matriculaId: matriculas.id], criterio: criterioLotacaoFisica).each { lotacao ->
    matriculaLotacaoFisica = lotacao.lotacaoFisica.descricao
  }
  
  
  id = folhas.id
  processamento = Caracteres.capitaliza(folhas.tipoProcessamento)
  subProcessamento = Caracteres.capitaliza(folhas.subTipoProcessamento)
  
  imprimir "processamento: " + processamento
  imprimir "subProcessamento: " + subProcessamento
  
  matriculaNumero = matriculas.codigoMatricula.numero
  matriculaContrato = matriculas.codigoMatricula.contrato
  numeroMatriculaFormatado = codigoMatriculaFormatado(matriculaNumero, matriculaContrato)
  dataPagamento = folhas.dataPagamento
  optanteFgts = folhas.matricula.funcionario.optanteFgts
  
  quebraCampo = ""
  if(quebra == 'grupoFuncional') {
    quebraCampo = 'grupoFuncional: ' + grupoFuncional
  } else if(quebra == 'organogramaNivel3') {
    quebraCampo = 'Organograma: ' + matriculaOrganogramaNumero + ' - ' +matriculaOrganogramaNome
  } else if(quebra == 'secretaria') {
    quebraCampo = UtilParam.retornaDescricaoQuebraSecretaria(matriculas.organograma)
  }
  
  
  // -------------------------- Eventos da Folha --------------------------
  eventosProventos = []
  eventosDescontos = []
  bruto = 0.0
  desconto = 0.0
  liquido = 0.0
  
  def eventosDaFolha = dadosFolha.buscaEventosDaFolha(campos: "id, lancamentoEvento(id, dataInicial, dataFinal, parcelas), id, tipo, classificacaoEvento, lancamentoVariavel, valorReferencia, valorCalculado, codigoEvento, descricaoEvento, replicado", parametros: [idFolha: folhas.id])
  for (eventos in eventosDaFolha ) {
    if (exibeEventoFerias.toString() == "NAO" && eventos.replicado) {
      continue
    }
    imprimir "Exibe: $exibeEventosInformativos; $eventos.tipo"
    if(exibeEventosInformativos.toString() == "NAO" && eventos.tipo in ["INFORMATIVO_MAIS", "INFORMATIVO_MENOS"]){
      continue
    }
    eventoCodigo = eventos.codigoEvento
    eventoDescricao = eventos.descricaoEvento
    eventoTipo = eventos.tipo
    eventoValorReferencia = eventos.valorReferencia
    eventoValorCalculado = eventos.valorCalculado
    
    
    if ((eventoTipo == 'VENCIMENTO') || (eventoTipo == 'INFORMATIVO_MAIS')) {
      bruto += eventoTipo == 'VENCIMENTO' ? eventos.valorCalculado : 0
      codigoLancamentoEvento = eventos.lancamentoEvento.id
      exibeParcela = 'FALSO'
      parcelas = ''
      parcelaAtual = ''
      if (eventos.lancamentoVariavel) {
        if (codigoLancamentoEvento != '' && codigoLancamentoEvento != 0) {
          
          totalParcelas = eventos.lancamentoEvento.parcelas
          dataInicial = eventos.lancamentoEvento.dataInicial
          dataFinal = eventos.lancamentoEvento.dataFinal
          
          if ((Datas.diferencaMeses(dataInicial, primeiroDiaMesCompetencia) > 0 || Datas.diferencaDias(dataInicial, primeiroDiaMesCompetencia) > 0) ||
              dataInicial.formatar('01/MM/yyyy') == primeiroDiaMesCompetencia.formatar('dd/MM/yyyy')) {
            eventoExibeParcela = 'VERDADEIRO'
            eventoParcelas = totalParcelas + 1
            eventoParcelaAtual = (Datas.diferencaMeses(dataInicial, primeiroDiaMesCompetencia) + 1)
          } else {
            eventoExibeParcela = 'VERDADEIRO'
            eventoParcelas = totalParcelas.toString()
            eventoParcelaAtual = totalParcelas.toString()
          }
        }
      }
      
      eventosProventos << [
        eventoCodigo         : eventoCodigo,
        eventoDescricao      : eventoDescricao,
        eventoTipo           : eventoTipo,
        eventoValorReferencia: eventoValorReferencia,
        eventoValorCalculado : eventoValorCalculado,
        eventoExibeParcela   : exibeParcela,
        eventoParcelas       : parcelas,
        eventoParcelaAtual   : parcelaAtual
      ]
    }
    
    if ((eventoTipo == 'DESCONTO') || (eventoTipo == 'INFORMATIVO_MENOS')) {
      desconto += eventoTipo == 'DESCONTO' ? eventos.valorCalculado : 0
      codigoLancamentoEvento = eventos.lancamentoEvento.id
      exibeParcela = 'FALSO'
      parcelas = ''
      parcelaAtual = ''
      if (eventos.lancamentoVariavel) {
        if (codigoLancamentoEvento != '' && codigoLancamentoEvento != 0) {
          
          totalParcelas = eventos.lancamentoEvento.parcelas
          dataInicial = eventos.lancamentoEvento.dataInicial
          dataFinal = eventos.lancamentoEvento.dataFinal
          
          
          if ((Datas.diferencaMeses(dataInicial, primeiroDiaMesCompetencia) > 0 || Datas.diferencaDias(dataInicial, primeiroDiaMesCompetencia) > 0) ||
              dataInicial.formatar('01/MM/yyyy') == primeiroDiaMesCompetencia.formatar('dd/MM/yyyy')) {
            exibeParcela = 'VERDADEIRO'
            parcelas = totalParcelas + 1
            parcelaAtual = (Datas.diferencaMeses(dataInicial, primeiroDiaMesCompetencia) + 1)
          } else {
            exibeParcela = 'VERDADEIRO'
            parcelas = totalParcelas.toString()
            parcelaAtual = totalParcelas.toString()
          }
        }
      }
      
      eventosDescontos << [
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
    
    liquido = bruto - desconto
  }
  
  List composicaoBases = dadosFolha.buscaComposicoesBasesFolha(campos : "id, valor, siglaBase, codigoEvento, descricaoEvento, descricaoBase, classificacaoBaseCalculo", parametros: [idFolha: folhas.id]).findAll()
  
  // -------------------------- Base FGTS da Folha --------------------------
  aliquotaFgts = 0
  aliquotaFgts = eventosDaFolha.sum(0 , { e ->  ['FGTS13SAL','FGTSAVPRE','FGTSSOBFERIAS','FGTS'].contains(e.classificacaoEvento) ? e.valorCalculado : 0 } )
  
  //imprimir '**aliquotaFgts**' + aliquotaFgts
  
  // -------------------------- Base FGTS da Folha --------------------------
  def valorBaseFGTS = 0
  valorBaseFgts = composicaoBases.sum(0, { b -> ['FGTS_13_SALARIO','FGTS_AVISO_PREVIO','FGTS_FERIAS','FGTS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )
  if (valorBaseFGTS > 0) {
    valorBaseFGTS = valorBaseFGTS * (aliquotaFgts / 100)
    valorBaseFGTS = Numeros.trunca(valorBaseFGTS, 2)
  }
  
  // -------------------------- Base IRRF da Folha --------------------------
  def valorBaseIRRF = 0
  valorBaseIRRF = composicaoBases.sum(0, { b -> ['IRRF','IRRF_13_SALARIO','IRRF_FERIAS_RESCISAO','IRRF_FERIAS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )
  
  valorTotalBasePrevidencia = 0
  // -------------------------- Base PrevidFed da Folha --------------------------
  def valorBasePrevFed = 0
  valorBasePrevFed = composicaoBases.sum(0, { b -> ['INSS_13_SALARIO','INSS','INSS_FERIAS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )
  
  // -------------------------- Base PreviEst da Folha --------------------------
  def valorBasePrevEst = 0
  valorBasePrevEst = composicaoBases.sum(0, { b -> ['PREV_ESTADUAL','PREV_ESTADUAL_13_SALARIO','PREV_ESTADUAL_FERIAS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )
  
  // -------------------------- Base Assis da Folha --------------------------
  def valorBaseAssis = 0
  valorBaseAssis = valorBasePrevEst = composicaoBases.sum(0, { b -> ['FUNDO_ASSISTENCIA','FUNDO_ASSISTENCIA_13_SALARIO','FUNDO_ASSISTENCIA_FERIAS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )
  
  // -------------------------- Base FundoPrev da Folha --------------------------
  def valorBaseFundoPrev = 0
  valorBaseFundoPrev = composicaoBases.sum(0, { b -> ['FUNDO_PREVIDENCIA','FUNDO_PREVIDENCIA_13_SALARIO','FUNDO_PREVIDENCIA_FERIAS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )
  
  // -------------------------- Base FundoFin da Folha --------------------------
  def valorBaseFundoFin = 0
  valorBaseFundoFin = composicaoBases.sum(0, { b -> ['FUNDO_FINANCEIRO','FUNDO_FINANCEIRO_13_SALARIO','FUNDO_FINANCEIRO_FERIAS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )
  
  valorTotalBasePrevidencia += Numeros.arredonda((valorBasePrevFed + valorBasePrevEst + valorBaseAssis + valorBaseFundoPrev + valorBaseFundoFin), 2)    
  
  retornoLista << [quebraCampo: quebraCampo, matriculaOrganogramaId: matriculaOrganogramaId, competencia: competencia, processamento: processamento, subProcessamento: subProcessamento, matriculaNumero: matriculaNumero,matriculaContrato: matriculaContrato,numeroMatriculaFormatado: numeroMatriculaFormatado, bruto: bruto, desconto: desconto, liquido: liquido,dataPagamento: dataPagamento,eventosProventos: eventosProventos,eventosDescontos: eventosDescontos,valorBaseFGTS: valorBaseFGTS,valorTotalBasePrevidencia: valorTotalBasePrevidencia,valorBaseIRRF: valorBaseIRRF,pessoaNome: pessoaNome,pessoaCPF: pessoaCPF,  matriculaCargoComissionadoNome: matriculaCargoComissionadoNome, matriculaCargoNome: matriculaCargoNome,matriculaOrganogramaNumero: matriculaOrganogramaNumero,matriculaOrganogramaNome: matriculaOrganogramaNome,matriculaLotacaoFisica: matriculaLotacaoFisica,matriculaSalario: matriculaSalario,matriculaNivelDescricao: matriculaNivelDescricao,matriculaClasseDescricao: matriculaClasseDescricao,  matriculaReferenciaDescricao: matriculaReferenciaDescricao,matriculaCategoria: matriculaCategoria,matriculaDataAdmissao: matriculaDataAdmissao, grupoFuncional: grupoFuncional, optanteFgts: optanteFgts, matriculaHorasMes: matriculaHorasMes,matriculaVinculoDescricao: matriculaVinculoDescricao,tipoProcessamentoString: tipoProcessamentoString,subTipoProcessamentoString: subTipoProcessamentoString,secretariaQuebra: secretaria]
  // ===================================================== FIM DO PERCORRER PRINCIPAL =====================================================  
}

//----- Ordenação lista ----
if (ordenar == 'codigo') {
  sorted = retornoLista.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.matriculaNumero <=> o2.matriculaNumero }
} else if (ordenar == 'nome') {
  sorted = retornoLista.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.pessoaNome <=> o2.pessoaNome }
}


sorted.each { item ->
  fonte.inserirLinha(
    quebraCampo: item.quebraCampo,
    competencia: item.competencia,
    processamento: item.processamento,
    subProcessamento: item.subProcessamento,
    matriculaNumero: item.matriculaNumero,
    matriculaContrato: item.matriculaContrato,
    numeroMatriculaFormatado : item.numeroMatriculaFormatado,
    bruto: item.bruto,
    desconto: item.desconto,
    liquido: item.liquido,
    dataPagamento: item.dataPagamento,
    eventosProventos: item.eventosProventos,
    eventosDescontos: item.eventosDescontos,
    valorBaseFGTS: item.valorBaseFGTS,
    valorTotalBasePrevidencia: item.valorTotalBasePrevidencia,
    valorBaseIRRF: item.valorBaseIRRF,
    pessoaNome: item.pessoaNome,
    pessoaCPF: item.pessoaCPF,
    matriculaCargoNome: item.matriculaCargoNome,
    matriculaCargoComissionadoNome: item.matriculaCargoComissionadoNome,
    matriculaOrganogramaNumero: item.matriculaOrganogramaNumero,
    matriculaOrganogramaNome: item.matriculaOrganogramaNome,
    matriculaLotacaoFisica: item.matriculaLotacaoFisica,
    matriculaSalario: item.matriculaSalario,
    matriculaNivelDescricao: item.matriculaNivelDescricao,
    matriculaClasseDescricao: item.matriculaClasseDescricao,
    matriculaReferenciaDescricao: item.matriculaReferenciaDescricao,
    matriculaCategoria: item.matriculaCategoria,
    matriculaDataAdmissao: item.matriculaDataAdmissao,
    grupoFuncional: item.grupoFuncional,
    optanteFgts: item.optanteFgts,
    matriculaHorasMes: item.matriculaHorasMes,
    matriculaVinculoDescricao: item.matriculaVinculoDescricao,
    tipoProcessamentoString: item.tipoProcessamentoString,
    subTipoProcessamentoString: item.subTipoProcessamentoString,
    secretariaQuebra: item.secretariaQuebra
  )
}

def codigoMatriculaFormatado(numero, contrato){
  if ( contrato == null || contrato == 0 ) return numero.toString()
  return "$numero/$contrato"
}


//Retorno dos dados
retornar fonte
UtilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula')

// Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  tipoProcessamento         : Esquema.caracter,
  subTipoProcessamento      : Esquema.caracter,
  totalBruto                : Esquema.numero,
  totalDesconto             : Esquema.numero,
  valorLiquido              : Esquema.numero,
  rendimentoMensal          : Esquema.numero,
  nome                      : Esquema.caracter,
  matriculaContrato         : Esquema.inteiro,
  matriculaNum              : Esquema.inteiro,
  valorBaseIRRF             : Esquema.numero,
  valorBaseFundoFin         : Esquema.numero,
  valorBaseFundoPrev        : Esquema.numero,
  valorBasePrevEst          : Esquema.numero,
  valorBasePrevFed          : Esquema.numero,
  valorSalarioFamilia       : Esquema.numero,
  previdencias              : Esquema.numero,
  matriculaLotacaoFisica    : Esquema.caracter,
  matriculaVinculoDescricao : Esquema.caracter,
  competenciaInicial1       : Esquema.data,
  competenciaFinal1         : Esquema.data,
  assinatura                : Esquema.caracter,
  tipoProcessamentoString   : Esquema.caracter,
  subTipoProcessamentoString: Esquema.caracter,
  quebraDescricao           : Esquema.caracter
]

// Parâmetro de competência inicial e final
competenciaInicialParam = parametros.competenciaInicial.valor
competenciaFinalParam = parametros.competenciaFinal.valor
competenciaInicial1 = UtilParam.retornaInicioFimMes(competenciaInicialParam).inicio
competenciaFinal1 = UtilParam.retornaInicioFimMes(competenciaFinalParam).fim
competenciaInicial = competenciaInicial1.formatar("yyyy-MM")
competenciaFinal = competenciaFinal1.formatar("yyyy-MM")
competenciaLocalDate = competenciaFinal1.formatar("yyyy-MM-dd") + 'T00:00:00.000'

//imprimir "competenciaFinalParam: " + competenciaFinalParam
//imprimir "competenciaFinal: " + competenciaFinal
//imprimir "competenciaLocalDate: " + competenciaLocalDate

// Parâmetro de Processamentos
processamentosSelecao = []
parametros.processamentos.selecionados.each() { item ->
  processamentosSelecao << item.valor
}

// Parâmetro de Subtipo de Processamentos
subTipoProcessamentoSelecao = []
parametros.subTipoProcessamento.selecionados.each() { item ->
  subTipoProcessamentoSelecao << item.valor
}

// Parâmetro de Matrículas
if (parametros.matriculaSelecao.selecionados.size() > 0) {
  matriculaSelecao = ("" + parametros.matriculaSelecao.selecionados).substituir("[", "").substituir("]", "")
} else {
  matriculaSelecao = nulo
}

// Parâmetro de limite Mínimo
liquidoInicial = parametros.liquidoInicial.valor != null ? parametros.liquidoInicial.valor : -9999999.99
liquidoFinal = parametros.liquidoFinal.valor != null ? parametros.liquidoFinal.valor : 9999999.99

// Parâmetro de eventos
if (parametros.evento.selecionados.size() > 0) {
  eventoSelecao = ("" + parametros.evento.selecionados).substituir("[", "").substituir("]", "")
} else {
  eventoSelecao = nulo
}

// Parâmetro Seleção Avançada
if (parametros.selecaoAvancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
} else {
  filtroSelecaoAvancada = ''
}
//Parametro de data de pagamento 
dataPagamentoInicial = parametros.dataPagamentoInicial.valor?.format('yyyy-MM-dd')
dataPagamentoFinal = parametros.dataPagamentoFinal.valor?.format('yyyy-MM-dd')

//Eventos de replica
exibeEventoFerias = parametros.exibeEventoFerias.selecionado
// Parâmetro de assinatura
assinatura = parametros.assinatura.selecionado

// Criando String para exibir os tipos de processamento
tiposProcessamento = [
  MENSAL                 : 'Mensal',
  DECIMO_TERCEIRO_SALARIO: '13° Salário',
  RESCISAO               : 'Rescisão',
  FERIAS                 : 'Férias'
]

ListTipoProcessamento = []
processamentosSelecao.each() { item ->
  ListTipoProcessamento << tiposProcessamento[item]
}

tipoProcessamentoString = ListTipoProcessamento.join(", ")

// Criando String para exibir os sub-tipos de processamento
subTipoProcessamento = [
  ADIANTAMENTO: 'Adiantamento',
  INTEGRAL    : 'Integral',
  COMPLEMENTAR: 'Complementar'
]

ListSubTipoProcessamento = []
subTipoProcessamentoSelecao.each() { item ->
  ListSubTipoProcessamento << subTipoProcessamento[item]
}

subTipoProcessamentoString = ListSubTipoProcessamento.join(", ")

// Ordenações e Quebras
ordenar = "${parametros.ordem.selecionado}"
if (ordenar == 'codigo') {
  ordenacao = "matricula.codigoMatricula.numero"
} else {
  ordenacao = "matricula.pessoa.nome"
}

quebra = "${parametros.quebra.selecionado}"
if (quebra == 'grupoFuncional') {
  ordem = "matricula.grupoFuncional.descricao," + ordenacao
} else if (quebra == 'organogramaNivel3') {
  ordem = "matricula.organograma.descricao," + ordenacao
} else if (quebra == 'secretaria') {
  ordem = "matricula.organograma.descricao," + ordenacao
} else {
  ordem = ordenacao
}

// Busca folha de acordo com o filtro passado
criterioFolha = Criterio.onde('competencia').maiorOuIgualQue(competenciaInicial)
.e('competencia').menorOuIgualQue(competenciaFinal)
.e('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
.e('tipoProcessamento').contidoEm(processamentosSelecao)
.e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)
.e('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('dataPagamento').maiorOuIgualQue(dataPagamentoInicial, [delimitador: ''])
.e('dataPagamento').menorOuIgualQue(dataPagamentoFinal,  [delimitador: '']);

// Fontes de Dados
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes
dadosMatricula = Dados.pessoal.v2.matriculas

// Percorrer de Folhas
listDadosFolha = []
secretaria = ''
secretariaNumero = ''
camposFolha = "matricula(id, organograma(id)), id, tipoProcessamento, subTipoProcessamento, totalBruto, totalDesconto, valorLiquido, competencia"
dadosFolha.busca(campos: camposFolha, criterio: criterioFolha, parametros: [selecaoAvancada: filtroSelecaoAvancada], ordenacao: ordem).each() { folhas ->
  imprimir folhas  
  listDadosFolha << folhas
}

retornoLista = []
quebraDescricao = ''
for (folhas in listDadosFolha) {
   def dadosSecretaria = UtilParam.getDescricaoOrganograma(folhas.matricula.organograma.id, true, 0)
  if (quebra == 'secretaria') {
    secretaria = dadosSecretaria.secretariaDescricao
    secretariaNumero = dadosSecretaria.secretariaNumero
  }
  
  imprimir "folhas.matricula.id: " + folhas.matricula.id
  historicoMatricula = histMatricula.getHistorico(folhas.matricula.id, competenciaLocalDate)
  
  if (historicoMatricula) {
    if (quebra == 'grupoFuncional') {
      quebraDescricao = historicoMatricula.grupoFuncional.descricao
    } else if (quebra == 'organogramaNivel3') {
      quebraDescricao = historicoMatricula.organograma.descricao
    } else if (quebra == 'secretaria') {
      quebraDescricao = UtilParam.retornaDescricaoQuebraSecretaria(historicoMatricula.organograma)
      
      if (!quebraDescricao) continue
      
    } else {
      quebraDescricao = ''
    }
    
    id = folhas.id
    tipoProcessamento = folhas.tipoProcessamento
    subTipoProcessamento = folhas.subTipoProcessamento
    totalBruto = folhas.totalBruto
    totalDesconto = folhas.totalDesconto
    valorLiquido = folhas.valorLiquido
    nome = historicoMatricula?.pessoa?.nome != null ? historicoMatricula?.pessoa?.nome : ""
    competencia = folhas.competencia
    matriculaNum = historicoMatricula.codigoMatricula.numero
    matriculaContrato = historicoMatricula.codigoMatricula.contrato
    rendimentoMensal = historicoMatricula.rendimentoMensal
    idMatricula = historicoMatricula.id
    
    previdenciaEstadual = historicoMatricula.funcionario.previdenciaEstadual
    previdenciaFederal = historicoMatricula.funcionario.previdenciaFederal
    previdenciaFundoPrevidencia = historicoMatricula.funcionario.previdenciaFundoPrevidencia
    previdenciaFundoFinanceiro = historicoMatricula.funcionario.previdenciaFundoFinanceiro
    previdenciaFundoAssistencia = historicoMatricula.funcionario.previdenciaFundoAssistencia
    
    if (historicoMatricula.conselheiroTutelar) {
      previdenciaEstadual = historicoMatricula.conselheiroTutelar.previdenciaEstadual
      previdenciaFederal = historicoMatricula.conselheiroTutelar.previdenciaFederal
      previdenciaFundoPrevidencia = historicoMatricula.conselheiroTutelar.previdenciaFundoPrevidencia
      previdenciaFundoFinanceiro = historicoMatricula.conselheiroTutelar.previdenciaFundoFinanceiro
      previdenciaFundoAssistencia = historicoMatricula.conselheiroTutelar.previdenciaFundoAssistencia
    }
  }
    
  // Percorrer de Eventos da Folha
  descricao = ''
  matriculaVinculoDescricao = ''
  criterioEventos = Criterio.onde('configuracao.codigo').contidoEm(eventoSelecao, [delimitador: ''])
  dadosFolha.buscaEventosDaFolha(campos: "codigoEvento, descricaoEvento, replicado", criterio: criterioEventos, parametros: [idFolha: folhas.id]).each() { eventos ->
    codigo = eventos.codigoEvento
    descricao = eventos.descricaoEvento
  }
  
  if (!descricao.vazio) {
    dadosFolha.buscaEventosDaFolha(campos: "codigoEvento, descricaoEvento, replicado", "valorCalculado", "parametrosEvento.classificacao", parametros: [idFolha: folhas.id]).each() { eventosFonte ->
      codigoEvento = eventosFonte.codigoEvento
      descricaoEvento = eventosFonte.descricaoEvento
      valorCalculado = eventosFonte.valorCalculado
      Classif = eventosFonte.parametrosEvento.classificacao
    }
    
    // Busca lotação fisica da matrícula
    matriculaLotacaoFisica = ''
    criterioLotacaoFisica = Criterio.onde('dataInicio').menorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd']).e(Criterio.grupo(Criterio.onde('dataFim').maiorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd']).ou('dataFim').ehNulo()))
    dadosMatricula.buscaMatriculaLotacaoFisica(campos: "lotacaoFisica.descricao", parametros: [matriculaId: idMatricula], criterio: criterioLotacaoFisica).each() { lotacao ->
      matriculaLotacaoFisica = lotacao.lotacaoFisica.descricao
    }
    
    // Busca lotação Vinculo empregaticio
    criterioPmatri = Criterio.onde('id').igual(idMatricula)
    dadosMatricula.busca(campos: "funcionario.vinculoEmpregaticio.descricao", criterio: criterioPmatri).each() { pmatri ->
      matriculaVinculoDescricao = pmatri.funcionario.vinculoEmpregaticio.descricao
    }
    
    // Percorrer de Base Previdência Federal das Folhas
    imprimir "previdenciaFederal: " + previdenciaFederal
    valorBasePrevFed = 0
    dadosFolha.buscaEventosDaFolha(campos: "valorCalculado, replicado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('INSS13SAL','INSS')").each() { base_prev_fed ->
      se (exibeEventoFerias.toString() == "NAO" && base_prev_fed.replicado) {
      } senao{
        if (previdenciaFederal) {
          valorBasePrevFed += base_prev_fed.valorCalculado
        }
      }
    }
    imprimir "valorBasePrevFed: " + valorBasePrevFed
    
    // Percorrer de Base Previdência Estadual das Folhas
    valorBasePrevEst = 0
    dadosFolha.buscaEventosDaFolha(campos: "valorCalculado, replicado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('PREVEST','PREVESTDECSAL')").each() { base_prev_est ->
      se (exibeEventoFerias.toString() == "NAO" && base_prev_est.replicado) {
      }senao{
        if (previdenciaEstadual) {
          valorBasePrevEst += base_prev_est.valorCalculado
        }
      }
    }
    
    // Percorrer de Base Fundo de Previdência das Folhas
    valorBaseFundoPrev = 0
    dadosFolha.buscaEventosDaFolha(campos: "valorCalculado, replicado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('FUNDPREV','FUNDPREV13SAL')").each() { base_fprev ->
      se (exibeEventoFerias.toString() == "NAO" && base_fprev.replicado) { 
      }senao{
        if (previdenciaFundoPrevidencia) {
          valorBaseFundoPrev += base_fprev.valorCalculado
        }
      }
    }
    
    // Percorrer de Base Fundo Financeiro das Folhas
    valorBaseFundoFin = 0
    dadosFolha.buscaEventosDaFolha(campos: "valorCalculado,replicado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('FUNDFIN','FUNDFIN13SAL')").each() { base_ffinanc ->
      se (exibeEventoFerias.toString() == "NAO" && base_ffinanc.replicado) {
        
      }senao{
        if (previdenciaFundoFinanceiro) {
          valorBaseFundoFin += base_ffinanc.valorCalculado
        }
      }
    }
    
    // Percorrer de Base Fundo de Assitência das Folhas
    valorBaseFundoAssitencia = 0
    dadosFolha.buscaEventosDaFolha(campos: "valorCalculado,replicado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('FUNDASS','FUNDASS13SAL')").each() { base_fassist ->
      se (exibeEventoFerias.toString() == "NAO" && base_fassist.replicado) {
      }senao{
        if (previdenciaFundoAssistencia) {
          valorBaseFundoAssitencia += base_fassist.valorCalculado
        }
      }
    }
    
    // Soma Previdências
    previdencias = valorBaseFundoFin + valorBaseFundoPrev + valorBasePrevEst + valorBasePrevFed + valorBaseFundoAssitencia
    
    // Percorrer de Base IRRF das Folhas
    valorBaseIRRF = 0
    dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('IRRF','IRRF13SAL','IRRFFERIASRESC')").each() { base_irrf ->
      valorBaseIRRF += base_irrf.valorCalculado
    }
    
    // Percorrer de Base IRRF das Folhas
    valorSalarioFamilia = 0
    dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('SALFAMAPOS', 'SALFAMCEL', 'SALFAMESP', 'SALFAMEST','SALFAMPAGMAIOR')").each() { base_salFamilia ->
      valorSalarioFamilia += base_salFamilia.valorCalculado
    }
    
    //  ----------------------- Ordenação dos dados para quebra ------------------
    retornoLista << [
      secretaria: secretaria,
      secretariaNumero: secretariaNumero,
      tipoProcessamento: tipoProcessamento,
      subTipoProcessamento: subTipoProcessamento,
      totalBruto: totalBruto,
      valorLiquido: valorLiquido,
      rendimentoMensal: rendimentoMensal,
      totalDesconto: totalDesconto,
      matriculaContrato: matriculaContrato,
      matriculaNum: matriculaNum,
      nome: nome,
      valorBaseIRRF: valorBaseIRRF,
      valorBaseFundoFin: valorBaseFundoFin,
      valorBaseFundoPrev: valorBaseFundoPrev,
      tipoProcessamentoString: tipoProcessamentoString,
      subTipoProcessamentoString: subTipoProcessamentoString,
      valorBasePrevEst: valorBasePrevEst,
      valorBasePrevFed: valorBasePrevFed,
      valorSalarioFamilia: valorSalarioFamilia,
      previdencias: previdencias,
      matriculaLotacaoFisica: matriculaLotacaoFisica,
      matriculaVinculoDescricao: matriculaVinculoDescricao,
      competenciaInicial1: competenciaInicial1,
      competenciaFinal1: competenciaFinal1,
      assinatura: assinatura,
      quebraDescricao: quebraDescricao
    ]
  }
  descricao = ''
} // FIM do for em Folhas

if (ordem == 'codigo') {
  sorted = retornoLista.sort { o1, o2 -> o1.quebraDescricao <=> o2.quebraDescricao ?: o1.secretariaNumero <=> o2.secretariaNumero ?: o1.codigoMatricula <=> o2.codigoMatricula ?: o1.nome <=> o2.nome} 
} else {
  sorted = retornoLista.sort { o1, o2 -> o1.quebraDescricao <=> o2.quebraDescricao ?: o1.secretariaNumero <=> o2.secretariaNumero ?: o1.nome <=> o2.nome ?: o1.codigoMatricula <=> o2.codigoMatricula}
}

sorted.each { item ->
    fonte.inserirLinha(
      tipoProcessamento: item.tipoProcessamento,
      subTipoProcessamento: item.subTipoProcessamento,
      totalBruto: item.totalBruto,
      valorLiquido: item.valorLiquido,
      rendimentoMensal: item.rendimentoMensal,
      totalDesconto: item.totalDesconto,
      matriculaContrato: item.matriculaContrato,
      matriculaNum: item.matriculaNum,
      nome: item.nome,
      valorBaseIRRF: item.valorBaseIRRF,
      valorBaseFundoFin: item.valorBaseFundoFin,
      valorBaseFundoPrev: item.valorBaseFundoPrev,
      tipoProcessamentoString: item.tipoProcessamentoString,
      subTipoProcessamentoString: item.subTipoProcessamentoString,
      valorBasePrevEst: item.valorBasePrevEst,
      valorBasePrevFed: item.valorBasePrevFed,
      valorSalarioFamilia: item.valorSalarioFamilia,
      previdencias: item.previdencias,
      matriculaLotacaoFisica: item.matriculaLotacaoFisica,
      matriculaVinculoDescricao: item.matriculaVinculoDescricao,
      competenciaInicial1: item.competenciaInicial1,
      competenciaFinal1: item.competenciaFinal1,
      assinatura: item.assinatura,
      quebraDescricao: item.quebraDescricao
    )
}


retornar fonte
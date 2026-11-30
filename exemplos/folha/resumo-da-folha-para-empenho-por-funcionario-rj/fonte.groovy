UtilParam = importar('utilitario_parametro')
assinaturas = importar('assinaturas_tabelas_auxiliares')

// Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  tipoProcessamento         : Esquema.caracter,
  subTipoProcessamento      : Esquema.caracter,
  rendimentoMensal          : Esquema.numero,
  nome                      : Esquema.caracter,
  matriculaContrato         : Esquema.inteiro,
  matriculaNum              : Esquema.inteiro,
  totalBruto                : Esquema.numero,
  valorSalarioFamilia       : Esquema.numero,
  valorAuxAli               : Esquema.numero,
  valorHoraExtra            : Esquema.numero,
  valorTrienio              : Esquema.numero,
  valorGrati                : Esquema.numero,
  valorCef                  : Esquema.numero,
  valorVTransp              : Esquema.numero,
  valorBB                   : Esquema.numero,
  valorPensao               : Esquema.numero,
  valorBaseIRRF             : Esquema.numero,
  valorBaseFundoFin         : Esquema.numero,
  valorBaseFundoPrev        : Esquema.numero,
  valorBasePrevEst          : Esquema.numero,
  valorBasePrevFed          : Esquema.numero,
  totalDesconto             : Esquema.numero,
  valorLiquido              : Esquema.numero,
  previdencias              : Esquema.numero,
  matriculaLotacaoFisica    : Esquema.caracter,
  matriculaVinculoDescricao : Esquema.caracter,
  competenciaInicial1       : Esquema.data,
  competenciaFinal1         : Esquema.data,
  tipoProcessamentoString   : Esquema.caracter,
  subTipoProcessamentoString: Esquema.caracter,
  quebraDescricao           : Esquema.caracter,
  
  exibeAssinaturas 		  : Esquema.caracter,
  listaAssinaturas        : Esquema.lista(
    Esquema.objeto([
      nomeFuncionario : Esquema.caracter,
      funcao : Esquema.caracter,
      ordem: Esquema.numero,
    ]))
]

// Parâmetro de competência inicial e final
competenciaInicialParam = parametros.competenciaInicial.valor
competenciaFinalParam = parametros.competenciaFinal.valor

competenciaInicial1 = UtilParam.retornaInicioFimMes(competenciaInicialParam).inicio
competenciaFinal1 = UtilParam.retornaInicioFimMes(competenciaFinalParam).fim

competenciaInicial = competenciaInicial1.formatar("yyyy-MM")
competenciaFinal = competenciaFinal1.formatar("yyyy-MM")
dataPagamento = parametros.dataPagamento?.valor?.formatar("yyyy-MM-dd")?:""

imprimir competenciaFinalParam
imprimir competenciaInicialParam

imprimir competenciaFinal1
imprimir competenciaInicial1

imprimir competenciaFinal
imprimir competenciaInicial
imprimir dataPagamento

// Parâmetro de Processamentos
processamentosSelecao = []
percorrer(parametros.processamentos.selecionados) {
  processamentosSelecao << item.valor
}

// Parâmetro de Subtipo de Processamentos
subTipoProcessamentoSelecao = []
percorrer(parametros.subTipoProcessamento.selecionados) {
  subTipoProcessamentoSelecao << item.valor
}

// Parâmetro de Matrículas
se(parametros.matriculaSelecao.selecionados.size() > 0) {
  matriculaSelecao = ("" + parametros.matriculaSelecao.selecionados).substituir("[", "").substituir("]", "")
}senao {
  matriculaSelecao = nulo
}
imprimir "Matriculas: $matriculaSelecao"

// Parâmetro de limite Mínimo
liquidoInicial = parametros.liquidoInicial?.valor?:0

// Parâmetro de limite Máximo
liquidoFinal = parametros.liquidoFinal?.valor?:999999

// Parâmetro de eventos
contadorEvento = 0
percorrer(parametros.evento.selecionados) {
  contadorEvento++
    }
se(contadorEvento > 0) {
  eventoSelecao = ("" + parametros.evento.selecionados).substituir("[", "").substituir("]", "")
}senao {
  eventoSelecao = nulo
}

// Parâmetro Seleção Avançada
contador = 0
percorrer(parametros.selecaoAvancada.selecionados) {
  contador++
    }
se(contador > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
}senao {
  filtroSelecaoAvancada = ''
}


// Criando String para exibir os tipos de processamento
tiposProcessamento = [
  MENSAL                 : 'Mensal',
  DECIMO_TERCEIRO_SALARIO: '13° Salário',
  RESCISAO               : 'Rescisão',
  FERIAS                 : 'Férias'
]

ListTipoProcessamento = []
percorrer(processamentosSelecao) {
  ListTipoProcessamento << tiposProcessamento[item]
}

tipoProcessamentoString = ListTipoProcessamento = ("" + parametros.processamentos.selecionados).substituir("[", "").substituir("]", "")

// Criando String para exibir os sub-tipos de processamento
subTipoProcessamento = [
  ADIANTAMENTO: 'Adiantamento',
  INTEGRAL    : 'Integral',
  COMPLEMENTAR: 'Complementar'
]

ListSubTipoProcessamento = []
percorrer(subTipoProcessamentoSelecao) {
  ListSubTipoProcessamento << subTipoProcessamento[item]
}

subTipoProcessamentoString = ListSubTipoProcessamento = ("" + parametros.subTipoProcessamento.selecionados).substituir("[", "").substituir("]", "")

// Ordenações e Quebras
ordenar = "${parametros.ordem.selecionado}"
se(ordenar == 'codigo') {
  ordenacao = "matricula.codigoMatricula.numero"
}senao {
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

//Assinaturas
exibeAssinaturas = parametros.exibeAssinaturas.selecionado.valor

listaAssinaturas = assinaturas.getAssinaturas()

//fim assinaturas

// Busca folha de acordo com o filtro passado

criterioFolha = "competencia >= '$competenciaInicial' and competencia <= '$competenciaFinal'"
criterioFolha += " and valorLiquido >= $liquidoInicial and valorLiquido <= $liquidoFinal"
criterioFolha += " and tipoProcessamento in ($tipoProcessamentoString) and subTipoProcessamento in ($subTipoProcessamentoString)"
se(matriculaSelecao != nulo){
  criterioFolha += " and matricula.id in ($matriculaSelecao)"
}
se(dataPagamento != ""){
  criterioFolha += " and dataPagamento = $dataPagamento"
}
/*criterioFolha = Criterio.onde('competencia').maiorOuIgualQue(competenciaInicial)
.e('competencia').menorOuIgualQue(competenciaFinal)
.e('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
.e('tipoProcessamento').contidoEm(processamentosSelecao)
.e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)
.e('matricula.id').contidoEm(matriculaSelecao, [delimitador: '']);

se(dataPagamento != ""){
criterioFolha += " and dataPagamento = $dataPagamento"
}*/

imprimir criterioFolha
// Fontes de Dados
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes
dadosMatricula = Dados.pessoal.v2.matriculas


// Percorrer de Folhas
listDadosFolha = []
imprimir "filtro avancado: $filtroSelecaoAvancada"
dadosFolha.busca(campos: "id, competencia, tipoProcessamento, subTipoProcessamento, totalBruto, totalDesconto, valorLiquido,  matricula.pessoa.nome, matricula.codigoMatricula.numero, matricula.codigoMatricula.contrato, matricula.rendimentoMensal, matricula.funcionario.previdenciaEstadual, matricula.funcionario.previdenciaFederal, matricula.funcionario.previdenciaFundoPrevidencia, matricula.funcionario.previdenciaFundoFinanceiro, matricula.organograma.descricao, matricula.grupoFuncional.descricao ", criterio: criterioFolha, parametros: [selecaoAvancada: filtroSelecaoAvancada], ordenacao: ordem).each { folhas ->
  imprimir folhas  
  listDadosFolha << folhas
}

quebraDescricao = ''
for (folhas in listDadosFolha) {
  if (quebra == 'grupoFuncional') {
    quebraDescricao = folhas.matricula.grupoFuncional.descricao
  } else if (quebra == 'organogramaNivel3') {
    quebraDescricao = folhas.matricula.organograma.descricao
  } else if (quebra == 'secretaria') {
    quebraDescricao = UtilParam.retornaDescricaoQuebraSecretaria(folhas.matricula.organograma)
    if (!quebraDescricao) {
      continue
    }
  } else {
    quebraDescricao = ''
  }
  
  imprimir folhas.competencia
  
  id = folhas.id
  tipoProcessamento = folhas.tipoProcessamento
  subTipoProcessamento = folhas.subTipoProcessamento
  totalBruto = folhas.totalBruto
  totalDesconto = folhas.totalDesconto
  valorLiquido = folhas.valorLiquido
  nome = folhas.matricula.pessoa.nome
  competencia = folhas.competencia
  matriculaNum = folhas.matricula.codigoMatricula.numero
  matriculaContrato = folhas.matricula.codigoMatricula.contrato
  rendimentoMensal = 0
  previdenciaEstadual = folhas.matricula.funcionario.previdenciaEstadual
  previdenciaFederal = folhas.matricula.funcionario.previdenciaFederal
  previdenciaFundoPrevidencia = folhas.matricula.funcionario.previdenciaFundoPrevidencia
  previdenciaFundoFinanceiro = folhas.matricula.funcionario.previdenciaFundoFinanceiro
  idMatricula = folhas.matricula.id
  
  // Criterio Busca eventos
  criterioEventos = Criterio.onde('configuracao.codigo').contidoEm(eventoSelecao, [delimitador: ''])
  imprimir criterioEventos
  // Percorrer de Eventos da Folha
  descricao = ''
  percorrer(dadosFolha.buscaEventosDaFolha(campos: "codigoEvento, descricaoEvento", criterio: criterioEventos, parametros: [idFolha: folhas.id])) { eventos ->
    codigo = eventos.codigoEvento
    descricao = eventos.descricaoEvento
  }
	
  
  //BUSCAR O RENDIMENTO MENSAL DO EVENTO PELA CLASSIFICACAO E NAO PELO SALARIO CONTRATUAL.
  fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;
  filtroConfiguracaoEvento = "naturezaRubrica in ('SALARIO_VENCIMENTO_SOLDO')"
  dadosConfiguracaoEvento = fonteConfiguracaoEvento.busca(criterio: filtroConfiguracaoEvento,campos: "naturezaRubrica, id, codigo")
  imprimir filtroConfiguracaoEvento
  
  listaEventosRendimento = []
  percorrer (dadosConfiguracaoEvento) { e ->
    listaEventosRendimento << e.codigo
  }
  	
  imprimir listaEventosRendimento
  listaEventosRendimento = (""+listaEventosRendimento).substituir("[","").substituir("]","")
  dadosRemuneracoes = dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha:folhas.id], criterio: "configuracao.codigo in ($listaEventosRendimento)")
  percorrer (dadosRemuneracoes) { r ->
    rendimentoMensal += r.valorCalculado
  }

  se(descricao) {
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "codigoEvento, descricaoEvento", "valorCalculado", "parametrosEvento.classificacao", parametros: [idFolha: folhas.id])) { eventosFonte ->
      codigoEvento = eventosFonte.codigoEvento
      descricaoEvento = eventosFonte.descricaoEvento
      valorCalculado = eventosFonte.valorCalculado
      Classif = eventosFonte.parametrosEvento.classificacao
    }
   
    // Busca lotação fisica da matrícula
    matriculaLotacaoFisica = ''
    criterioLotacaoFisica = Criterio.onde('dataInicio').menorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd']).e(Criterio.grupo(Criterio.onde('dataFim').maiorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd']).ou('dataFim').ehNulo()))
    
    percorrer(dadosMatricula.buscaMatriculaLotacaoFisica(campos: "lotacaoFisica.descricao", parametros: [matriculaId: idMatricula], criterio: criterioLotacaoFisica)) { lotacao ->
      matriculaLotacaoFisica = lotacao.lotacaoFisica.descricao
    }
    
    // Busca lotação Vinculo empregaticio
    criterioPmatri = Criterio.onde('id').igual(idMatricula)
    matriculaVinculoDescricao = ""
    percorrer(dadosMatricula.busca(campos: "funcionario.vinculoEmpregaticio.descricao", criterio: criterioPmatri)) { pmatri ->
      matriculaVinculoDescricao = pmatri.funcionario?.vinculoEmpregaticio?.descricao?:""
    }
    
    // Percorrer de Base PrevidFed das Folhas
    valorBasePrevFed = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('INSS13SAL','INSS')")) { base_prev_fed ->
      se(previdenciaFederal) {
        valorBasePrevFed += base_prev_fed.valorCalculado
      }
    }
    
    // Percorrer de Base PreviEst das Folhas
    valorBasePrevEst = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('PREVEST','PREVESTDECSAL')")) { base_prev_est ->
      se(previdenciaEstadual) {
        valorBasePrevEst += base_prev_est.valorCalculado
      }
    }
    
    // Percorrer de Base FundoPrev das Folhas
    valorBaseFundoPrev = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('FUNDPREV','FUNDPREV13SAL')")) { base_fprev ->
      se(previdenciaFundoPrevidencia) {
        valorBaseFundoPrev += base_fprev.valorCalculado
      }
    }
   
    // Percorrer de Base FundoFin das Folhas
    valorBaseFundoFin = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('FUNDFIN','FUNDFIN13SAL')")) { base_ffinanc ->
      se(previdenciaFundoFinanceiro) {
        valorBaseFundoFin += base_ffinanc.valorCalculado
      }
    }
    
    // Soma Previdências
    previdencias = valorBaseFundoFin + valorBaseFundoPrev + valorBasePrevEst + valorBasePrevFed
    
    // Percorrer de Base IRRF das Folhas
    valorBaseIRRF = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('IRRF','IRRF13SAL','IRRFFERIASRESC')")) { base_irrf ->
      valorBaseIRRF += base_irrf.valorCalculado
    }
    
    // Percorrer de Base IRRF das Folhas
    valorSalarioFamilia = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('SALFAMAPOS', 'SALFAMCEL', 'SALFAMESP', 'SALFAMEST','SALFAMPAGMAIOR')")) { base_salFamilia ->
      valorSalarioFamilia += base_salFamilia.valorCalculado
    }
    
    /* Campos customizados */
    // Percorrer de Auxílio alimentação das Folhas
    valorAuxAli = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id],
                                             criterio: "configuracao.codigo = 215")) { eventoFolha ->
      valorAuxAli += eventoFolha.valorCalculado
    }
    // Percorrer de Hora Extra das Folhas
    valorHoraExtra = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id], 
                                             criterio: "configuracao.codigo = 22")) { eventoFolha ->
      valorHoraExtra += eventoFolha.valorCalculado
    }
    // Percorrer de Trienio das Folhas
    valorTrienio = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id],
                                             criterio: "configuracao.codigo = 18")) { eventoFolha ->
      valorTrienio += eventoFolha.valorCalculado
    }
    // Percorrer de Gratificacao das Folhas
    valorGrati = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id],
                                             criterio: "configuracao.codigo = 226")) { eventoFolha ->
      valorGrati += eventoFolha.valorCalculado
    }
    // Percorrer de Férias das Folhas
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id],
                                             criterio: "configuracao.codigo = 212")) { eventoFolha ->
      valorGrati += eventoFolha.valorCalculado
    }
    // Percorrer de Cef das Folhas
    valorCef = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id], 
                                             criterio: "configuracao.codigo in (210,288,1002)")) { eventoFolha ->
      valorCef += eventoFolha.valorCalculado
    }
    // Percorrer de Vale Transporte das Folhas
    valorVTransp = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id],
                                             criterio: "configuracao.codigo = 42")) { eventoFolha ->
      valorVTransp += eventoFolha.valorCalculado
    }
    // Percorrer de BB das Folhas
    valorBB = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id],
                                             criterio: "configuracao.codigo = 289")) { eventoFolha ->
      valorBB += eventoFolha.valorCalculado
    }
    // Percorrer de PensaoJudicial das Folhas
    valorPensao = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id],
                                             criterio: "configuracao.classificacao = 'PENSAOALIMENTICIA'")) { eventoFolha ->
      valorPensao += eventoFolha.valorCalculado
    }
    imprimir valorAuxAli
    /* Fim Campos customizados */
    fonte.inserirLinha(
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
      valorAuxAli: valorAuxAli,
      valorHoraExtra: valorHoraExtra,
      valorTrienio: valorTrienio,
      valorGrati: valorGrati,
      valorCef: valorCef,
      valorVTransp: valorVTransp,
      valorBB: valorBB,
      valorPensao: valorPensao,
      previdencias: previdencias,
      matriculaLotacaoFisica: matriculaLotacaoFisica,
      matriculaVinculoDescricao: matriculaVinculoDescricao,
      competenciaInicial1: competenciaInicial1,
      competenciaFinal1: competenciaFinal1,
      quebraDescricao: quebraDescricao,
      exibeAssinaturas: exibeAssinaturas,
      listaAssinaturas: listaAssinaturas
    )
  }
  descricao = ''
}

retornar fonte
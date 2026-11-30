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
  quebraCampo           	: Esquema.caracter,
  descricaoQuebra			: Esquema.caracter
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

// Parâmetro de Eventos
eventoSelecao = []
parametros.evento.selecionados.each { it ->
  eventoSelecao << it.valor.toInteger()
}
if (eventoSelecao.size() == 0) {
  eventoSelecao = nulo
}

// Parâmetro Seleção Avançada
if (parametros.selecaoAvancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
} else {
  filtroSelecaoAvancada = ''
}

// Parâmetro de assinatura
assinatura = parametros.assinatura.selecionado

//Parâmetro Históricos
pHistorico = parametros.pHistorico.selecionado

//Parâmetro de Replicas
pReplicas = parametros?.pReplicas?.selecionado?.toString()?: "SIM"

//Parâmetro de Eventos informativos
pInformativos = parametros?.pInformativos?.selecionado?.toString()?: "NAO"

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
} /*else if (quebra == 'lotacaoFisica') {
ordem = "matricula.lotacoesFisicas.descricao "
} else if (quebra == 'vinculoEmpregaticio') {
ordem = "funcionario.vinculoEmpregaticio.descricao "
}*/ 

// Busca folha de acordo com o filtro passado
criterioFolha = Criterio.onde('competencia').maiorOuIgualQue(competenciaInicial)
                        .e('competencia').menorOuIgualQue(competenciaFinal)
                        .e('valorLiquido').maiorOuIgualQue(liquidoInicial)
                        .e('valorLiquido').menorOuIgualQue(liquidoFinal)
                        .e('tipoProcessamento').contidoEm(processamentosSelecao)
                        .e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)
                        .e('matricula.id').contidoEm(matriculaSelecao, [delimitador: '']);

// Fontes de Dados
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes
dadosMatricula = Dados.pessoal.v2.matriculas
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteEventos = Dados.folha.v2.configuracaoEvento

param = [selecaoAvancada: filtroSelecaoAvancada]

if(pHistorico.toString() == "SIM" && filtroSelecaoAvancada){ 
  param << [vigenciaHistoricaSelecao: competenciaLocalDate]
}

// Percorrer de Folhas
listDadosFolha = []
secretaria = ''
secretariaNumero = ''
camposFolha = "matricula(rendimentoMensal, pessoa(id, nome), codigoMatricula(numero, contrato), grupoFuncional(descricao, id), conselheiroTutelar(previdenciaFederal, previdenciaFundoPrevidencia, previdenciaFundoAssistencia, previdenciaEstadual, previdenciaFundoFinanceiro), funcionario(previdenciaFederal, previdenciaFundoPrevidencia, previdenciaFundoAssistencia, previdenciaEstadual, previdenciaFundoFinanceiro, vinculoEmpregaticio(descricao), cargo(descricao)),id, organograma(id, configuracao(id, descricao, emUso, niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador)), id, numero, nivel, descricao)), id, tipoProcessamento, subTipoProcessamento, totalBruto, totalDesconto, valorLiquido, competencia"
camposFolha += ",eventos(id, tipo, lancamentoVariavel, codigoEvento, valorReferencia, descricaoEvento, valorCalculado, classificacaoEvento, configuracaoEventoId, replicado)"
listDadosFolha = dadosFolha.buscaComEventos(campos: camposFolha, criterio: criterioFolha, parametros: param, ordenacao: ordem).collect()

retornoLista = []
mEventos = [:]

//Criando mapas dos eventos"
fonteEventos.busca(campos: "codigo, classificacao").each { itEvento ->
  mEventos[itEvento.codigo] = itEvento
}

for (folhas in listDadosFolha) {
  
  if(eventoSelecao){
    codigoEvento = folhas.eventos.codigoEvento.collect{it.toInteger()}
    if(!eventoSelecao.any{codigoEvento.contains(it)}){ 
      continue
    }
  }
  
  def dadosSecretaria = UtilParam.getDescricaoOrganograma(folhas.matricula.organograma.id, true, 0)
  if (quebra == 'secretaria') {
    secretaria = dadosSecretaria.secretariaDescricao
    secretariaNumero = dadosSecretaria.secretariaNumero
  }
  
  if(pHistorico.toString() == "SIM"){
    matriculas = histMatricula.getHistorico(folhas.matricula.id, competenciaLocalDate)
  }else{
    matriculas = folhas.matricula
  }
  
  if (matriculas) {
    quebraCampo = ''
    descricaoQuebra = ''
    if (quebra == 'grupoFuncional') {
      quebraCampo = matriculas.grupoFuncional.descricao
      descricaoQuebra = "Grupo funcional"
    } else if (quebra == 'organogramaNivel3') {
      quebraCampo = matriculas.organograma.descricao
      descricaoQuebra = "Estrutura organizacional"
    } else if (quebra == 'vinculoEmpregaticio') {
      quebraCampo = matriculas.funcionario.vinculoEmpregaticio.descricao
      descricaoQuebra = "Vinculo Empregatício"    
    } else if (quebra == 'lotacaoFisica') {
      dadosMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros:["matriculaId":matriculas.id]).each{ itemLotacao ->      	
        quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
      } 
      descricaoQuebra = "Lotação Física Principal"    
    } else if (quebra == 'cargo') {
      quebraCampo = matriculas.funcionario.cargo.descricao
      descricaoQuebra = "Cargo"
      
    } else if (quebra == 'secretaria') {
      vSecretaria = UtilParam.retornaDescricaoQuebraSecretaria(matriculas.organograma)
      descricaoQuebra = "Secretaria"
      if(vSecretaria){
        quebraCampo = vSecretaria.substring(11)
      }
      if (!quebraCampo) continue
      
    } else {
      quebraCampo = ''
    }
    
    id = folhas.id
    tipoProcessamento = folhas.tipoProcessamento
    subTipoProcessamento = folhas.subTipoProcessamento
    totalBruto = 0
    totalDesconto = 0
    valorLiquido = 0
    nomeSocial = getNomeSocial(matriculas.pessoa.id)
    nome = matriculas?.pessoa?.nome != null ? matriculas?.pessoa?.nome : ""
    competencia = folhas.competencia
    matriculaNum = matriculas.codigoMatricula.numero
    matriculaContrato = matriculas.codigoMatricula.contrato
    rendimentoMensal = matriculas.rendimentoMensal
    idMatricula = matriculas.id
    
    previdenciaEstadual = matriculas.funcionario.previdenciaEstadual
    previdenciaFederal = matriculas.funcionario.previdenciaFederal
    previdenciaFundoPrevidencia = matriculas.funcionario.previdenciaFundoPrevidencia
    previdenciaFundoFinanceiro = matriculas.funcionario.previdenciaFundoFinanceiro
    previdenciaFundoAssistencia = matriculas.funcionario.previdenciaFundoAssistencia
    
    if (matriculas.conselheiroTutelar) {
      previdenciaEstadual = matriculas.conselheiroTutelar.previdenciaEstadual
      previdenciaFederal = matriculas.conselheiroTutelar.previdenciaFederal
      previdenciaFundoPrevidencia = matriculas.conselheiroTutelar.previdenciaFundoPrevidencia
      previdenciaFundoFinanceiro = matriculas.conselheiroTutelar.previdenciaFundoFinanceiro
      previdenciaFundoAssistencia = matriculas.conselheiroTutelar.previdenciaFundoAssistencia
    }
  }
  
  dadosFolha.buscaEventosDaFolha(campos: "id, tipo, lancamentoVariavel, valorReferencia, valorCalculado, codigoEvento, descricaoEvento, replicado",parametros: ["idFolha": id]).each { evento ->
    
    if (pInformativos == "NAO"){
      if (['INFORMATIVO_MAIS','INFORMATIVO_MENOS'].contains(evento.tipo)) {
        return
      }
    }
    
    if(pReplicas == "NAO"){    
      if(evento.replicado){
        return 
      }
    }
    
    imprimir "Evento considerado: " + evento
    
    if(evento.tipo == "VENCIMENTO" || evento.tipo == "INFORMATIVO_MAIS"){
      totalBruto += evento.valorCalculado
    }else {
      totalDesconto += evento.valorCalculado
    }
  }
  
  valorLiquido = totalBruto - totalDesconto
  
  /*imprimir "totalBruto: " + totalBruto 
    imprimir "totalDesconto: " + totalDesconto
    imprimir "valorLiquido: " + valorLiquido*/
  
  // Busca lotação fisica da matrícula
  matriculaLotacaoFisica = ''
  criterioLotacaoFisica = Criterio.onde('dataInicio').menorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd']).e(Criterio.grupo(Criterio.onde('dataFim').maiorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd']).ou('dataFim').ehNulo()))
  dadosMatricula.buscaMatriculaLotacaoFisica(campos: "lotacaoFisica.descricao", parametros: [matriculaId: idMatricula], criterio: criterioLotacaoFisica).each() { lotacao ->
    matriculaLotacaoFisica = lotacao.lotacaoFisica.descricao
  }
  
  matriculaVinculoDescricao = folhas.matricula.funcionario.vinculoEmpregaticio.descricao
  
  //imprimir "Evento para encargos: " + folhas.eventos
  
  previdencias = 0
  
  valorBasePrevFed = 0
  valorBasePrevFed = calcularBaseSoma(folhas, pReplicas, ['INSS13SAL','INSS'])
  
  def valorBasePrevEst = 0
  valorBasePrevEst = calcularBaseSoma(folhas, pReplicas, ['PREVEST','PREVESTDECSAL'])
  
  def valorBaseFundoPrev = 0 
  valorBaseFundoPrev = calcularBaseSoma(folhas, pReplicas,['FUNDPREV','FUNDPREV13SAL'])
  
  def valorBaseFundoFin = 0 
  valorBaseFundoFin = calcularBaseSoma(folhas, pReplicas,['FUNDFIN','FUNDFIN13SAL'])
  
  def valorBaseAssis = 0
  valorBaseAssis = calcularBaseSoma(folhas, pReplicas,['FUNDASS','FUNDASS13SAL'])
  
  previdencias += Numeros.arredonda((valorBasePrevFed + valorBasePrevEst + valorBaseAssis + valorBaseFundoPrev + valorBaseFundoFin), 2)    
  
  def valorBaseIRRF = 0
  valorBaseIRRF = calcularBaseSoma(folhas, pReplicas,['IRRF', 'IRRF13SAL', 'IRRFFERIASRESC'])
  
  def valorSalarioFamilia = 0
  valorSalarioFamilia = folhas.eventos.sum(0, { b -> ['SALFAMAPOS', 'SALFAMCEL', 'SALFAMESP', 'SALFAMEST','SALFAMPAGMAIOR'].contains(b.classificacaoEvento) ? b.valorCalculado : 0 } )
  
  //  ----------------------- Ordenação dos dados para quebra ------------------
  retornoLista << [
    secretaria                : secretaria,
    secretariaNumero          : secretariaNumero,
    tipoProcessamento         : tipoProcessamento,
    subTipoProcessamento      : subTipoProcessamento,   
    valorLiquido              : valorLiquido,
    rendimentoMensal          : rendimentoMensal,
    totalBruto                : totalBruto,
    totalDesconto             : totalDesconto,
    matriculaContrato         : matriculaContrato,
    matriculaNum              : matriculaNum,
    nome                      : nomeSocial ?: nome,
    valorBaseIRRF             : valorBaseIRRF,
    valorBaseFundoFin         : valorBaseFundoFin,
    valorBaseFundoPrev        : valorBaseFundoPrev,
    tipoProcessamentoString   : tipoProcessamentoString,
    subTipoProcessamentoString: subTipoProcessamentoString,
    valorBasePrevEst          : valorBasePrevEst,
    valorBasePrevFed          : valorBasePrevFed,
    valorSalarioFamilia       : valorSalarioFamilia,
    previdencias              : previdencias,
    matriculaLotacaoFisica    : matriculaLotacaoFisica,
    matriculaVinculoDescricao : matriculaVinculoDescricao,
    competenciaInicial1       : competenciaInicial1,
    competenciaFinal1         : competenciaFinal1,
    assinatura                : assinatura,
    quebraCampo               : quebraCampo,
    descricaoQuebra           : descricaoQuebra
  ]
  
} // FIM do for em Folhas

if (ordenar == 'codigo') {
  sorted = retornoLista.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.secretariaNumero <=> o2.secretariaNumero ?: o1.matriculaNum <=> o2.matriculaNum ?: o1.nome <=> o2.nome} 
} else {
  sorted = retornoLista.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.secretariaNumero <=> o2.secretariaNumero ?: o1.nome <=> o2.nome ?: o1.matriculaNum <=> o2.matriculaNum}
}

sorted.each { item ->
  //imprimir "Inserindo: " + item
  fonte.inserirLinha(
    tipoProcessamento         : item.tipoProcessamento,
    subTipoProcessamento      : item.subTipoProcessamento,
    totalBruto                : item.totalBruto,
    valorLiquido              : item.valorLiquido,
    rendimentoMensal          : item.rendimentoMensal,
    totalDesconto             : item.totalDesconto,
    matriculaContrato         : item.matriculaContrato,
    matriculaNum              : item.matriculaNum,
    nome                      : item.nome,
    valorBaseIRRF             : item.valorBaseIRRF,
    valorBaseFundoFin         : item.valorBaseFundoFin,
    valorBaseFundoPrev        : item.valorBaseFundoPrev,
    tipoProcessamentoString   : item.tipoProcessamentoString,
    subTipoProcessamentoString: item.subTipoProcessamentoString,
    valorBasePrevEst          : item.valorBasePrevEst,
    valorBasePrevFed          : item.valorBasePrevFed,
    valorSalarioFamilia       : item.valorSalarioFamilia,
    previdencias              : item.previdencias,
    matriculaLotacaoFisica    : item.matriculaLotacaoFisica,
    matriculaVinculoDescricao : item.matriculaVinculoDescricao,
    competenciaInicial1       : item.competenciaInicial1,
    competenciaFinal1         : item.competenciaFinal1,
    assinatura                : item.assinatura,
    quebraCampo               : item.quebraCampo,
    descricaoQuebra           : item.descricaoQuebra
  )
}

def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect { itemPessoa -> itemPessoa.nomeSocial }.join(',')
  return nomeSocial
}

def calcularBaseSoma(folhas, pReplicas, classificacoesLista) {

  def valorBase = folhas.eventos.sum(0, { b ->
    String sClassificacaoEvento = b.classificacaoEvento

    if (!sClassificacaoEvento || sClassificacaoEvento == 'NENHUMA') {
      sClassificacaoEvento = mEventos[b?.codigoEvento]?.classificacao ?: ''
    }
    
    boolean classificacaoRelevante = classificacoesLista.contains(sClassificacaoEvento)
    
    boolean ignorarReplicado = (pReplicas == "NAO" && b.replicado)
    
    if (classificacaoRelevante && !ignorarReplicado) {
      return b.valorCalculado
    } else {
      return 0
    }
  })
  
  return valorBase
}

retornar fonte
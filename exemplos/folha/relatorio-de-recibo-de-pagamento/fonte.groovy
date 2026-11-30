UtilParam = importar("utilitario_parametro")
histMatricula = importar('dados_historico_matricula')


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
  matriculaId				  : Esquema.inteiro,
  cargoComissionadoDesc		  : Esquema.caracter,
  cargoComissionadoCBO		  : Esquema.caracter,
  dadosCnpj                   : Esquema.caracter,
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


fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v1.remuneracoes
dadosMatricula = Dados.pessoal.v2.matriculas
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula 
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteEntidade = Dados.pessoal.v2.entidade;

filtroSelecaoAvancada = ''
if (parametros.selecaoAvancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
}


competenciaAux = parametros.competencia.valor
competencia = UtilParam.retornaInicioFimMes(competenciaAux).inicio
competenciaAtual = UtilParam.retornaInicioFimMes(Datas.hoje().format('yyyy-MM')).inicio

competenciaUltimoDia = UtilParam.retornaInicioFimMes(competenciaAux).fim
competenciaFimHistorico = competenciaUltimoDia.formatar("yyyy-MM-dd") + 'T00:00:00.000'


matriculaSelecao = parametros.matriculaSelecao.selecionados
processamentosSelecao = parametros.processamentos.selecionados
subTipoProcessamentoSelecao = parametros.subTipoProcessamento.selecionados
liquidoInicial = parametros.liquidoInicial.valor// != null ? parametros.liquidoInicial.valor : 0.00
liquidoFinal = parametros.liquidoFinal.valor// != null ? parametros.liquidoFinal.valor : 9999999.99
salContratualInicial = parametros.salContratualInicial.valor// != null ? parametros.salContratualInicial.valor : 0.00
salContratualFinal = parametros.salContratualFinal.valor// != null ? parametros.salContratualFinal.valor : 9999999.99
mensagem = parametros.mensagem.valor ?: ""
ordenar = parametros.ordem.selecionado?.valor
exibeEventoFerias = parametros.exibeEventoFerias.selecionado
paramExibeDetalhaParcelas = parametros.paramExibeDetalhaParcelas.selecionado.toString().toBoolean()


//exibirDadosHistoricos = parametros.exibirDadosHistoricos.selecionado //Removido pelo [DE-14602]
if (competencia < competenciaAtual) {
  exibirDadosHistoricos = "SIM"
} else {
  exibirDadosHistoricos = "NAO"
}

listaIdMatricula = []
mapaEventosDaFolha = [:]
registro = []

criterioFolha = "competencia = '${competencia.formatar("yyyy-MM")}' and tipoProcessamento in ('${processamentosSelecao.join("','")}') and subTipoProcessamento in ('${subTipoProcessamentoSelecao.join("','")}')"

if (matriculaSelecao) {
  criterioFolha += " and matricula.id in (${matriculaSelecao.join(',')})"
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

//imprimir "criterioFolha: "+criterioFolha

// -------------------------- Percorrer das Folhas --------------------------
camposFolha = "tipoProcessamento, subTipoProcessamento, dataPagamento, id, competencia, matricula(id)"
listaFolhas = dadosFolha.busca(campos: camposFolha, criterio: criterioFolha, parametros: [selecaoAvancada: filtroSelecaoAvancada]).collect{it}

listaIdMatricula = listaFolhas.matricula.id

listIdsFolhas = listaFolhas.id

listIdsFolhas.collate(50).each { listIds -> 
  getMapEventosFolhas(listIds)
}

//--------------------- CNPJ ----------------------//

dadosEntidade = fonteEntidade.buscaEntidade(campos: "cnpj")
dadosEntidade.each {itemEntidade -> 
  dadosCnpj = itemEntidade.cnpj
}

/*Recebe um CNPJ e formata adicionando os '.', '/' e '-'
*/
def String formatCNPJ(String dadosCnpj) {
  //cnpj: cnpj em formato de string, deve conter 14 caracteres
  return dadosCnpj.trim().take(14).replaceAll(/(\d{2})(\d{3})(\d{3})(\d{4})(\d{2})/) { match ->
    "${match[1]}.${match[2]}.${match[3]}/${match[4]}-${match[5]}"
  }
}
formatCNPJ("12332112332112");


camposMatricula = "codigoMatricula(numero, contrato),pessoa(id, nome, cpf, pis), organograma(numero, descricao), grupoFuncional(descricao), dataInicioContrato, rendimentoMensal, formaPagamento, contaBancariaPagamento(agencia(numero, digito, banco(nome)), numero, digito), funcionario(nivelSalarial(descricao), classeReferencia(classe, referencia), cargoComissionado(descricao, cbo(descricao)), cargo(descricao, cbo(descricao)), quantidadeHorasMes, vinculoEmpregaticio(descricao), previdenciaFederal, previdenciaEstadual, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, unidadePagamento), conselheiroTutelar(nivelSalarial(descricao), classeReferencia(classe, referencia)), aposentado(nivelSalarial(descricao), classeReferencia(classe, referencia)), pensionista(nivelSalarial(descricao), classeReferencia(classe, referencia)), id"

mapMatricula = [:]

if (exibirDadosHistoricos == "NAO") {
    listaIdMatricula.collate(100).each { item -> 
        // ------------------ Busca folha da matrícula de acordo com o filtro passado --------------------
        criterioMatricula = "id in (${item.join(',')})"
        
        mapMatricula += dadosMatricula.busca(campos: camposMatricula, criterio: criterioMatricula).collectEntries{[it.id, it]}
    } 
} else {
    camposMatricula += ", origem(id)"
    mapMatricula = histMatricula.getMapHistoricos(listaIdMatricula, competenciaFimHistorico, camposMatricula) ?: [:]
  
    def idsEncontrados = mapMatricula.keySet()
    def idsFaltantes = listaIdMatricula.unique() - idsEncontrados

    if (idsFaltantes) {
        idsFaltantes.collate(100).each { item ->
            criterioMatricula = "id in (${item.join(',')})"
            
            mapMatricula += dadosMatricula.busca(campos: camposMatricula, criterio: criterioMatricula).collectEntries{[it.id, it]}
        }
    }
}





// -------------------------- Percorrer de Matrículas --------------------------
listaFolhas.each{ folhas ->
 
  //imprimir folhas
  matriculas = mapMatricula[folhas.matricula.id]
  
  
  //imprimir matriculas
  matriculaId = matriculas.id
  pessoaNome = matriculas.pessoa.nome
  nomeSocial = getNomeSocial(matriculas.pessoa.id)
  pessoaPis = matriculas.pessoa.pis
  pessoaCPF = matriculas.pessoa.cpf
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
  cargoComissionadoDesc = matriculas.funcionario.cargoComissionado.descricao
  cargoComissionadoCBO = matriculas.funcionario.cargoComissionado.cbo.descricao ? matriculas.funcionario.cargoComissionado.cbo.descricao : matriculas.funcionario.cargo.cbo.descricao
  
  processamento = folhas.$tipoProcessamento.get("descricao")
  subProcessamento = folhas.$subTipoProcessamento.get("descricao")
  dataPagamento = folhas.dataPagamento
  competenciaPrimeiroDia = UtilParam.retornaInicioFimMes(folhas.competencia).inicio
  competencia = Date.parse("yyyy-MM", folhas.competencia.toString()).format("MM/yyyy")
  rendimentoMensalFolha = matriculas.rendimentoMensal
  matriculaNumero = matriculas.codigoMatricula.numero
  matriculaContrato = matriculas.codigoMatricula.contrato
  adicionadoMensagemEConsignado = false
  mensagemEConsignado = ""
  
  // -------------------------- Percorrer de Eventos das Folhas --------------------------
  eventosProventos = []
  desconto = 0
  bruto = 0
  liquido = 0
  TaxaIRRF = 0
  camposEventos = "replicado, tipo, codigoEvento, descricaoEvento, valorReferencia, valorCalculado, classificacaoEvento, lancamentoVariavel, lancamentoEvento(id, parcelas, dataInicial, dataFinal)," +
    "parcelasEvento(parcela, totalParcela, isEmprestimoRh, razaoSocial, valorParcela)"
  eventosFolha = mapaEventosDaFolha[folhas.id]//dadosFolha.buscaEventosDaFolha(campos: camposEventos, parametros: [idFolha: folhas.id])
  def dadosEmprestimoRh = [];
  for (eventos in eventosFolha) {
    if (exibeEventoFerias.toString() == "NAO" && eventos.replicado) {
      continue
    }
    
    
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
    if(paramExibeDetalhaParcelas){
      dadosEmprestimoRh.addAll(listParcela)
    }
    if (listParcela.size() == 1 && parcelasEventosLancadoVariavel.size() == 0) {
      exibeParcela = 'VERDADEIRO'
      parcela = listParcela.get(0)
      parcelaAtual = "${parcela.parcela}"
      parcelas = "${parcela.totalParcela}"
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
            if(paramExibeDetalhaParcelas){
              exibeParcela = 'VERDADEIRO'
              parcelas = totalParcelas + 1
              parcelaAtual = (Datas.diferencaMeses(dataInicial, competenciaPrimeiroDia) + 1)
            }
          } else {
            if(paramExibeDetalhaParcelas){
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
    
    if(eventoClassificacao == 'DIFERENCAECONSIGNADO'){ 
      if(!adicionadoMensagemEConsignado){
        adicionadoMensagemEConsignado = true
        mensagemEConsignado += "Atenção: Valor de ${formatarValorMonetario(eventos.valorCalculado)} do eConsignado não foi descontado em folha. Contate a instituição financeira para regularizar a parcela do mês ${competenciaUltimoDia.formatar('MM/yyyy')}."
      }  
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
  //imprimir "dadosEmprestimoRh: " + JSON.escrever(dadosEmprestimoRh)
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
    pessoaNome: nomeSocial ?: pessoaNome,
    pessoaCPF: pessoaCPF,
    pessoaPis: pessoaPis,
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
    mensagem: mensagemEConsignado != "" ? "${mensagemEConsignado}\n${mensagem}" : "${mensagem}",
    formaPagamento: formaPagamento,
    agencia: agencia,
    banco: banco,
    bancoNome: bancoNome,
    cargoComissionadoDesc: cargoComissionadoDesc,
    cargoComissionadoCBO: cargoComissionadoCBO,
    competenciaFiltro: competencia,
    vinculoEmpregaticio: vinculoEmpregaticio,
    eventosProventos: eventosProventos,
    dadosEmprestimoRh: dadosEmprestimoRh,
    matriculaId: matriculaId,
    dadosCnpj: formatCNPJ(dadosCnpj)
  ]
}


if (ordenar == "codigo"){
  registro.sort{it.matriculaNumero}
} else {
  registro.sort{it.pessoaNome}
}

for (item in registro) {
  imprimir item
  fonte.inserirLinha(item)
}

//Retorno dos Dados
retornar fonte

// Funções //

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

def getMapEventosFolhas(folhasIds) {
  dadosFolha.buscaEventosDeFolhas(campos: "folhaId, replicado, tipo, codigoEvento, descricaoEvento, valorReferencia, valorCalculado, classificacaoEvento, lancamentoVariavel, lancamentoEvento(id, parcelas, dataInicial, dataFinal), parcelasEvento(parcela, totalParcela, isEmprestimoRh, razaoSocial, valorParcela)", parametros: [folhasIds: folhasIds.join(',')]).each { 
    if (!mapaEventosDaFolha[it.folhaId]) {
      mapaEventosDaFolha[it.folhaId] = [it]  
    } else {
      mapaEventosDaFolha[it.folhaId] << it  
    }
  }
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

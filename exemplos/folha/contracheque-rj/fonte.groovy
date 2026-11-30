// ALTERADO POR PEDRO CORREA - SIGEIN EM 28/03/2022 ATENDENDO AO DEV-197 - Divisão do parâmetro competencia em competencia inicial e final e ajustes no código para suportar essa mudança

UtilParam = importar("utilitario_parametro")

// Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  processamento               : Esquema.caracter,
  subProcessamento            : Esquema.caracter,
  matriculaNumero             : Esquema.caracter,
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
  margem                      : Esquema.numero,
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
matriculaSelecao = nulo
if (parametros.matriculaSelecao.selecionados.size() > 0) {
  matriculaSelecao = ("" + parametros.matriculaSelecao.selecionados).substituir("[", "").substituir("]", "")
}

// Parâmetro Seleção Avançada
filtroSelecaoAvancada = ''
if (parametros.selecaoAvancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
}

// Parâmetro Competência inicial
competenciaInicialParam = parametros.competencia_inicial.valor
primeiroDiaMesCompetencia = UtilParam.retornaInicioFimMes(competenciaInicialParam).inicio
competenciaIni = primeiroDiaMesCompetencia.formatar('yyyy-MM')
dataIniEmprestimo = primeiroDiaMesCompetencia.formatar("yyyy-MM-dd")

// Parâmetro Competência final
competenciaFinalParam = parametros.competencia_final.valor
ultimoDiaMesCompetencia = UtilParam.retornaInicioFimMes(competenciaFinalParam).fim
competenciaFim = ultimoDiaMesCompetencia.formatar('yyyy-MM')
dataFimEmprestimo = ultimoDiaMesCompetencia.formatar("yyyy-MM-dd")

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
liquidoInicial = parametros.liquidoInicial.valor != null ? parametros.liquidoInicial.valor : 0.00
liquidoFinal = parametros.liquidoFinal.valor != null ? parametros.liquidoFinal.valor : 999999.99

// Parâmetros de Salário Contratual
salContratualInicial = parametros.salContratualInicial.valor != null ? parametros.salContratualInicial.valor : 0
salContratualFinal = parametros.salContratualFinal.valor != null ? parametros.salContratualFinal.valor : 999999.99

// Parâmetro de Mensagem
mensagem = parametros.mensagem.valor

//Parâmetro de Ordenação
ordenar = "${parametros.ordem.selecionado}"
ordenacao = "pessoa.nome"
if (ordenar == 'codigo') {
  ordenacao = "codigoMatricula.numero"
}

// Parâmetro de eventos de réplica
exibeEventoFerias = parametros.exibeEventoFerias.selecionado
paramExibeParcelas = "SIM" //parametros.paramExibeParcelas.selecionado

// Fontes de Dados Utilizadas
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes
dadosMatricula = Dados.pessoal.v2.matriculas

// Percorrer das Fontes Utilizadas Forma de pagamento

// ------------------ Busca folha da matrícula de acordo com o filtro passado --------------------
criterioMatricula = Criterio.onde('id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('rendimentoMensal').maiorOuIgualQue(salContratualInicial)
.e('rendimentoMensal').menorOuIgualQue(salContratualFinal)

//imprimir "criterioMatricula: " + criterioMatricula

// -------------------------- Percorrer de Matrículas --------------------------
camposMatricula = "pessoa(nome, cpf, pis), organograma(numero, descricao), grupoFuncional(descricao), dataInicioContrato, rendimentoMensal, formaPagamento, contaBancariaPagamento(agencia(numero, digito, banco(nome)), numero, digito), funcionario(nivelSalarial(descricao), classeReferencia(classe, referencia), cargo(descricao), quantidadeHorasMes, vinculoEmpregaticio(descricao), previdenciaFederal, previdenciaEstadual, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, unidadePagamento), id"
dadosMatricula.busca(campos: camposMatricula, criterio: criterioMatricula, parametros: [selecaoAvancada: filtroSelecaoAvancada], ordenacao: ordenacao).each { matriculas ->
  pessoaNome = matriculas.pessoa.nome
  pessoaPis = matriculas.pessoa.pis
  pessoaCPF = matriculas.pessoa.cpf
  matriculaOrganogramaNumero = matriculas.organograma.numero
  matriculaOrganogramaNome = matriculas.organograma.descricao
  grupoFuncional = matriculas.grupoFuncional.descricao
  matriculaSalario = matriculas.rendimentoMensal
  matriculaDataAdmissao = matriculas.dataInicioContrato
  formaPagamento = matriculas.formaPagamento
  matriculaNivelDescricao = matriculas.funcionario.nivelSalarial.descricao
  matriculaClasseDescricao = matriculas.funcionario.classeReferencia.classe
  matriculaReferenciaDescricao = matriculas.funcionario.classeReferencia.referencia
  matriculaCargoNome = matriculas.funcionario.cargo.descricao
  matriculaHorasMes = matriculas.funcionario.quantidadeHorasMes
  vinculoEmpregaticio = matriculas.funcionario.vinculoEmpregaticio.descricao
  previdenciaFederal = matriculas.funcionario.previdenciaFederal
  previdenciaEstadual = matriculas.funcionario.previdenciaEstadual
  previdenciaFundoPrevidencia = matriculas.funcionario.previdenciaFundoPrevidencia
  previdenciaFundoFinanceiro = matriculas.funcionario.previdenciaFundoFinanceiro  
  matriculaCategoria = matriculas.funcionario.unidadePagamento
  categoria = matriculas.funcionario.$unidadePagamento != "" ? matriculas.funcionario.$unidadePagamento.get("descricao") : ''
  agencia = matriculas.contaBancariaPagamento.agencia.numero + "-" + matriculas.contaBancariaPagamento.agencia.digito
  banco = matriculas.contaBancariaPagamento.numero + "-" + matriculas.contaBancariaPagamento.digito
  bancoNome = matriculas.contaBancariaPagamento.agencia.banco.nome
  
  mapaEmprestimo = [:]
  
  // ------------------ Busca folha da matrícula de acordo com o filtro passado --------------------
  criterioFolha = Criterio.onde('matricula.id').igual(matriculas.id)
  .e('valorLiquido').maiorOuIgualQue(liquidoInicial)
  .e('valorLiquido').menorOuIgualQue(liquidoFinal)
  .e('competencia').maiorOuIgualQue(competenciaIni)
  .e('competencia').menorOuIgualQue(competenciaFim)
  .e('tipoProcessamento').contidoEm(processamentosSelecao)
  .e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)
  
  ordenacaoFolha = "competencia asc"
  
  //imprimir "criterioFolha: " + criterioFolha
  
  // -------------------------- Percorrer das Folhas --------------------------
  camposFolha = "matricula.id, tipoProcessamento, subTipoProcessamento, dataPagamento, id, competencia, matricula(rendimentoMensal), codigoMatricula(numero, contrato)"
  dadosFolha.busca(campos: camposFolha, criterio: criterioFolha, ordenacao: ordenacaoFolha).each { folhas ->
    
    //BUSCAR DADOS DAS PARCELAS DE EMPRESTIMO - Neemias - 28/09/2020
    fonteEmprestimo = Dados.rh.v1.emprestimos;
    filtroEmprestimo = "parcelas.situacao != 'PENDENTE' and matricula.id = $matriculas.id and dataInicial <= $dataIniEmprestimo and dataFinal >= $dataFimEmprestimo"
    camposEmprestimo = "matricula(id), verba(descricao,configuracoesEvento(codigo)), numeroParcelas, parcelas(numero, dataParcela, valorParcela)"
    dadosEmprestimo = fonteEmprestimo.busca(criterio: filtroEmprestimo,campos: camposEmprestimo)
    
    percorrer (dadosEmprestimo) { emp ->
      //imprimir "emp: $emp.verba.descricao, $emp.numeroParcelas"
      //imprimir "Codigo evento $emp.verba.configuracoesEvento.codigo"
      if(!emp.verba.descricao){
        imprimir "Verba vazia. Continuar em verba: $emp.verba.descricao"
        continuar()
      }
      parcela = emp.parcelas.find{s -> s.dataParcela == folhas.competencia}        
     // imprimir "$parcela.dataParcela; competenciaInicialParam: $competenciaInicialParam; competenciaFinalParam: $competenciaFinalParam"
      
      codEvento = emp.verba.configuracoesEvento.codigo.toString().replace("[","").replace("]","")
      codEvento = codEvento == 0? emp.verba.descricao: codEvento
      chaveEmprestimo = [matricula: emp.matricula.id.toString(), codEvento: codEvento.toString()]
      //imprimir "Key emp: $chaveEmprestimo; parcela: $parcela; codigoEvento: $codEvento"
      mapaEmprestimo[chaveEmprestimo] = [
        matricula: emp.matricula.id,
        codigoVerba: codEvento,
        numeroParcelas: emp.numeroParcelas,
        dataaParcela: parcela.dataParcela,
        parcelaAtual: parcela.numero,
        valorParcela: parcela.valorParcela
      ]
    }
      
    
   // imprimir "Mapa de emprestimo" + mapaEmprestimo
    //dados das pacelas emprestimos
    
    
    processamento = folhas.$tipoProcessamento.get("descricao")
    subProcessamento = folhas.$subTipoProcessamento.get("descricao")
    dataPagamento = folhas.dataPagamento
    competencia = folhas.competencia
    rendimentoMensalFolha = folhas.matricula.rendimentoMensal
    matriculaNumero = "$folhas.codigoMatricula.numero-$folhas.codigoMatricula.contrato"
    matriculaId = folhas.matricula.id.toString()
    
    // -------------------------- Percorrer de Eventos das Folhas --------------------------
    eventosProventos = []
    margem = 0
    desconto = 0
    bruto = 0
    liquido = 0
    TaxaIRRF = 0
    camposEventos = "replicado, tipo, codigoEvento, descricaoEvento, valorReferencia, valorCalculado, classificacaoEvento, lancamentoVariavel, lancamentoEvento(id, parcelas, dataInicial, dataFinal)"
    eventosFolha = dadosFolha.buscaEventosDaFolha(campos: camposEventos, parametros: [idFolha: folhas.id])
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
      if(eventoCodigo == 957){
      	margem += eventos.valorCalculado
      }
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
            
            if ((Datas.diferencaMeses(dataInicial, primeiroDiaMesCompetencia) > 0 || Datas.diferencaDias(dataInicial, primeiroDiaMesCompetencia) > 0) || dataInicial.formatar('01/MM/yyyy') == primeiroDiaMesCompetencia.formatar('dd/MM/yyyy')) {
              if(paramExibeParcelas.toString() == "SIM"){
                exibeParcela = 'VERDADEIRO'
                parcelas = totalParcelas + 1
                parcelaAtual = (Datas.diferencaMeses(dataInicial, primeiroDiaMesCompetencia) + 1)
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
      chaveEmprestimos = [matricula: matriculaId, codEvento: eventoCodigo.toString()]
      //imprimir "ChaveEmprestimos> $chaveEmprestimos"
      se(mapaEmprestimo[chaveEmprestimos]){
        //imprimir "mapa do emprestimo ->" + chaveEmprestimos
        exibeParcela = 'VERDADEIRO'
        parcelaAtual = mapaEmprestimo[chaveEmprestimos].parcelaAtual
        parcelas = mapaEmprestimo[chaveEmprestimos].numeroParcelas
        totalParcelas = mapaEmprestimo[chaveEmprestimos].numeroParcelas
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
      //imprimir "bases.classificacaoBaseCalculo: " + bases.classificacaoBaseCalculo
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
    fonte.inserirLinha(
      processamento: processamento,
      subProcessamento: subProcessamento,
      matriculaNumero: matriculaNumero,
      bruto: bruto,
      desconto: desconto,
      liquido: liquido,
      margem: margem,
      dataPagamento: dataPagamento,
      valorBasePrevFed: valorBasePrevFed,
      valorBasePrevEst: valorBasePrevEst,
      valorBaseFundoPrev: valorBaseFundoPrev,
      valorBaseFundoFin: valorBaseFundoFin,
      valorBaseFgts: valorBaseFgts,
      ValorMesFgts: ValorMesFgts,
      valorBaseIRRF: valorBaseIRRF,
      TaxaIRRF: TaxaIRRF,
      pessoaNome : pessoaNome,
      pessoaCPF : pessoaCPF,
      pessoaPis : pessoaPis,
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
      mensagem: mensagem == null ? '' : mensagem.toString(),
      formaPagamento: formaPagamento,
      agencia: agencia,
      banco: banco,
      bancoNome: bancoNome,
      competenciaFiltro: competencia.toString(),
      vinculoEmpregaticio: vinculoEmpregaticio,
      eventosProventos: eventosProventos
    )
  }
}

//Retorno dos Dados
retornar fonte
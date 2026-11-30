// IMPORTANTE: ESSE SCRIPT É UTILIZADO NOS MODELOS DE RELATÓRIOS I E II DE MOVIMENTOS POR EVENTOS. LOGO, SEMPRE QUE MUDAR ALGO, DEVE-SE GARANTIR OS TESTES EM AMBOS OS MODELOS DE RELATÓRIOS.

// Componenetes Utilizados
_ = importar("utilitarios_folha")
UtilParam = importar("utilitario_parametro")
histMatricula = importar('dados_historico_matricula')

formatarCpf = { cpf -> 
  
  return cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})','$1\\.$2\\.$3-$4')
}

// Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  competencia                   	: Esquema.caracter,
  processamento                 	: Esquema.caracter,
  subProcessamento              	: Esquema.caracter,
  eventoCodigo                  	: Esquema.inteiro,
  eventoDescricao               	: Esquema.caracter,
  eventoTipo                    	: Esquema.caracter,
  eventoValorReferencia         	: Esquema.numero,
  eventoValorCalculado          	: Esquema.numero,
  exibeParcela         : Esquema.caracter,
  parcelas             : Esquema.caracter,
  parcelaAtual         : Esquema.caracter,
  pessoaNome                    	: Esquema.caracter,
  matriculaId                   	: Esquema.caracter,
  matriculaNumero               	: Esquema.inteiro,
  contratoNumero                	: Esquema.caracter,
  matriculaOrganogramaNome      	: Esquema.caracter,
  matriculaOrganogramaNumeroNome	: Esquema.caracter,
  matriculaCargo 					: Esquema.caracter,
  grupoFuncional                	: Esquema.caracter,
  secretariaDescricao           	: Esquema.caracter,
  descricaoQuebra					: Esquema.caracter,
  quebraCampo						: Esquema.caracter,
  quebraCodigo						: Esquema.caracter,
  dataEntrada						: Esquema.caracter,
  matriculaCpf						: Esquema.caracter,
  matriculaComissionado				: Esquema.caracter,
]

//Parâmetro Históricos
pHistorico = parametros.pHistorico.selecionado

// Parâmetro de eventos de réplica
exibeEventoFerias = parametros.exibeEventoFerias.selecionado

// Parâmetro de Empréstimo
paramExibeDetalhaParcelas = parametros.paramExibeDetalhaParcelas.selecionado.toString().toBoolean()


// Parâmetros competencia
competenciaParam = parametros.competencia.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam).inicio

competenciaFinal = UtilParam.retornaInicioFimMes(competenciaParam).fim
competenciaLocalDate = competenciaFinal.formatar("yyyy-MM-dd") + 'T00:00:00.000'

// Parâmetro de matricula
matriculaSelecao = _.getDinamicoCriterio(parametros.matriculaSelecao.selecionados)

// Parâmetro Seleção Avançada
selecoesSelecao = _.getDinamicoCriterio(parametros.selecaoAvancada.selecionados)

// Parâmetro de Processamentos
processamentosSelecao = []
parametros.processamentos.selecionados.each { it ->
  processamentosSelecao << it.valor
}

// Parâmetro de Sub Tipo de Processamentos
subProcessamentosSelecao = []
parametros.subTipoProcessamento.selecionados.each { it ->
  subProcessamentosSelecao << it.valor
}

//Parametro de data de pagamento 
dataPagamentoInicial = parametros.dataPagamentoInicial.valor?.format('yyyy-MM-dd')
dataPagamentoFinal = parametros.dataPagamentoFinal.valor?.format('yyyy-MM-dd')

// Processamento Emissão
processamentoEmissao = processamentosSelecao.toString()substituir("[","").substituir("]","").substituir(","," - ").substituir("_"," ").capitaliza
subTipoProcessamentoEmissao = subProcessamentosSelecao.toString().substituir("[","").substituir("]","").substituir(","," - ").capitaliza

//imprimir "processamentoEmissao: " + processamentoEmissao
//imprimir "subTipoProcessamentoEmissao: " + subTipoProcessamentoEmissao

// Parâmetro de Eventos
eventosSelecao = []
parametros.eventoSelecao.selecionados.each { it ->
  eventosSelecao << it.valor
}
if (eventosSelecao.size() == 0) {
  eventosSelecao = nulo
}

// Parâmetros de Líquidos
liquidoInicial = parametros.liquidoInicial.valor != null ? parametros.liquidoInicial.valor : -9999999.99
liquidoFinal = parametros.liquidoFinal.valor != null ? parametros.liquidoFinal.valor : 9999999.99

//Fontes utilizadas
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes
fonteOrganogramas = Dados.pessoal.v2.organogramas
fonteMatricula = Dados.pessoal.v2.matriculas
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

// -------------------------- Ordenações e Quebras --------------------------
ordenar = parametros.ordem.selecionado?.valor
quebra = parametros.quebra.selecionado?.valor
ordemGeral = parametros.ordemGeral.selecionado?.valor
ordenacaoEvento = nulo
ordenacao = ""

if (quebra == 'grupoFuncional') {
  if (ordenar == 'codigo') {
    ordenacao = "matricula.grupoFuncional.id"
  } else {
    ordenacao = "matricula.grupoFuncional.descricao"
  }
} else if (quebra == 'organogramaNivel3') {
  if (ordenar == 'codigo') {
    ordenacao = "matricula.organograma.numero"
  } else {
    ordenacao = "matricula.organograma.descricao"
  }
} else if (quebra == 'secretaria') {
  if (ordenar == 'codigo') {
    ordenacao = "matricula.organograma.numero"
  } else {
    ordenacao = "matricula.organograma.descricao"
  }
} 

if ((quebra && ordemGeral) && !(quebra.toString() in ['cargo', 'vinculoEmpregaticio', 'lotacaoFisica'])) {
  ordenacao = ordenacao + ","
}

if (ordemGeral == 'codigo_evento_numero_matricula') {
  ordenacao = ordenacao + "matricula.codigoMatricula.numero"
  ordenacaoEvento = "configuracao.codigo"
} else {
  if (ordemGeral == 'codigo_evento_nome_pessoa') {
    ordenacao = ordenacao + "matricula.pessoa.nome"
    ordenacaoEvento = "configuracao.codigo"
  } else {
    if (ordemGeral == 'descricao_evento_numero_matricula') {
      ordenacao = ordenacao + "matricula.codigoMatricula.numero"
      ordenacaoEvento = "configuracao.descricao"
    } else {
      if (ordemGeral == 'descricao_evento_nome_pessoa') {
        ordenacao = ordenacao + "matricula.pessoa.nome"
        ordenacaoEvento = "configuracao.descricao"
      }
    }
  }
}

ordenacao = ordenacao + ", matricula.id asc"

//EVENTOS DA FOLHA
criterioTipoEventoFolha = nulo
tipoEvento = "${parametros.tipo_evento.selecionados}"

if (tipoEvento.contains('somente_proventos')) {
  criterioTipoEventoFolha = Criterio.onde('tipo').contidoEm(['INFORMATIVO_MAIS', 'VENCIMENTO'])
}
if (tipoEvento.contains('somente_descontos')) {
  if (criterioTipoEventoFolha) {
    criterioTipoEventoFolha.e(Criterio.grupo(Criterio.onde('tipo').contidoEm(['INFORMATIVO_MENOS', 'DESCONTO'])))
  } else {
    criterioTipoEventoFolha = Criterio.onde('tipo').contidoEm(['INFORMATIVO_MENOS', 'DESCONTO'])
  }
}
if (tipoEvento.contains('somente_eventos_compoem_liquido')) {
  if (criterioTipoEventoFolha) {
    criterioTipoEventoFolha.e(Criterio.grupo(Criterio.onde('tipo').contidoEm(['VENCIMENTO', 'DESCONTO'])))
  } else {
    criterioTipoEventoFolha = Criterio.onde('tipo').contidoEm(['VENCIMENTO', 'DESCONTO'])
  }
}

// Parâmetros de Eventos
if (eventosSelecao) {
  if (criterioTipoEventoFolha) {
    criterioTipoEventoFolha.e('configuracao.codigo').contidoEm(eventosSelecao, [delimitador: ''])
  } else {
    criterioTipoEventoFolha = Criterio.onde('configuracao.codigo').contidoEm(eventosSelecao, [delimitador: ''])
  }
}

// Parâmetro de Eventos a Calcular
eventosCalcular = []
parametros.eventos_a_calcular.selecionados.each { e ->
  eventosCalcular << e.valor
}

//Parâmetro de situações de matrículas para gerar no relatório
def situacoesMatricula = parametros.situacoesMatricula.selecionados

eventosOrdenar = []
eventosOrdenarSecretaria = [:]
matriculas = ''

// Percorrer de Folhas
criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])
criterioFolha = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('tipoProcessamento').contidoEm(processamentosSelecao)
.e('subTipoProcessamento').contidoEm(subProcessamentosSelecao)
.e('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
.e('competencia').igual(competencia.formatar("yyyy-MM"))
.e('dataPagamento').maiorOuIgualQue(dataPagamentoInicial, [delimitador: ''])
.e('dataPagamento').menorOuIgualQue(dataPagamentoFinal,  [delimitador: ''])

boolean possuiFiltroSituacoes = situacoesMatricula.size() > 0

secretariaDescricao = ''
camposFolha = "id, tipoProcessamento, subTipoProcessamento, competencia, matricula(dataInicioContrato,funcionario(vinculoEmpregaticio(id, descricao), cargo(id, descricao),cargoComissionado(id, descricao)), id, grupoFuncional(id, descricao), codigoMatricula(numero, contrato), pessoa(id, nome, cpf), organograma(numero, descricao, id, nivel))"

imprimir "207" + criterioFolha
dados = dadosFolha.busca(campos: camposFolha, criterio: criterioFolha, parametros: [selecaoAvancada: criterioSelecaoAvancada], ordenacao: ordenacao)//.toList()

dadosHistorico = [:]
mapFolhas = [:]


if(pHistorico.toString() == "SIM"){
  idMatriculas = dados.collect{it.matricula.id}.unique()
  dadosHistorico = histMatricula.getMapHistoricos(idMatriculas, competenciaLocalDate)
}

for(folhas in dados) {
  
  
  if (possuiFiltroSituacoes) {
    if ( _.isSituacaoParametro(folhas.matricula.id, situacoesMatricula, _.competenciaParaData(folhas.competencia) ) ) continue
  }
  
   
  
  if(pHistorico.toString() == "SIM"){
    matriculas = dadosHistorico[folhas.matricula.id]
  }else{
    matriculas = folhas.matricula
  }
  
  descricaoQuebra = ''
  quebraCampo = ''
  quebraCodigo = ''
  if (quebra == 'secretaria') {    
    organogramaDescricaoSecretaria = getDescricaoOrganograma(matriculas.organograma.id, true)
    secretariaDescricao = organogramaDescricaoSecretaria
    quebraCampo = secretariaDescricao
    descricaoQuebra = "Secretaria"
    if (!secretariaDescricao) {
      return
    }
  }
  
  organogramaDescricaoCompleta = getDescricaoOrganograma(matriculas.organograma.id, false, matriculas.organograma.nivel)
  
  processamento = processamentoEmissao //folhas.$tipoProcessamento.get("descricao")
  subProcessamento = subTipoProcessamentoEmissao //folhas.$subTipoProcessamento.get("descricao")
  nomeSocial = getNomeSocial(matriculas.pessoa.id)
  pessoaNome = matriculas.pessoa.nome
  matriculaId = matriculas.id.toString()
  matriculaNumero = matriculas.codigoMatricula.numero
  contratoNumero = matriculas.codigoMatricula.contrato
  grupoFuncional = matriculas.grupoFuncional.descricao
  matriculaOrganogramaNumeroNome = organogramaDescricaoCompleta
  matriculaOrganogramaNome = matriculas.organograma.descricao
  grupoFuncionalId = matriculas.grupoFuncional.id
  matriculaOrganogramaId = matriculas.organograma.id
  vinculoEmpregaticio = matriculas.funcionario.vinculoEmpregaticio.descricao
  vinculoEmpregaticioId = matriculas.funcionario.vinculoEmpregaticio.id
  cargo = matriculas.funcionario.cargo.descricao
  cargoId = matriculas.funcionario.cargo.id
  organogramaNumero = matriculas.organograma.numero
  organograma = matriculas.organograma.descricao
  dataEntrada =  matriculas.dataInicioContrato
  matriculaCpf	= matriculas.pessoa.cpf
  matriculaComissionado = matriculas.funcionario?.cargoComissionado?.descricao?:""
  
  //--------------------------- Definindo Quebras --------------------------------
  
  if(quebra == 'grupoFuncional') {
    quebraCodigo = grupoFuncionalId
    quebraCampo = grupoFuncional
    descricaoQuebra = "Grupo funcional"
    
  } else if(quebra == 'organogramaNivel3') {
    quebraCodigo = organogramaNumero
    quebraCampo = organogramaDescricaoCompleta
    descricaoQuebra = "Estrutura organizacional"
    
  } else if (quebra == 'vinculoEmpregaticio') {
    quebraCodigo = vinculoEmpregaticioId
    quebraCampo = vinculoEmpregaticio
    descricaoQuebra = "Vinculo Empregatício"    
    
  } else if (quebra == 'lotacaoFisica') {
    fonteMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros:["matriculaId":matriculaId]).each{ itemLotacao ->      	
      quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
      quebraCodigo = itemLotacao.lotacaoFisica.numero
    } 
    descricaoQuebra = "Lotação Física Principal"   
    
  } else if (quebra == 'cargo') {
    quebraCampo = cargo
    quebraCodigo = cargoId
    descricaoQuebra = "Cargo"  
  }
  
  //imprimir "Quebra Codigo: " + quebraCodigo
  
  mapFolhas[folhas.id] = [
    competencia                   	: competencia.formatar("MM/yyyy"),
    processamento                 	: processamento,
    subProcessamento              	: subProcessamento,
    eventosFolha					: [],
    pessoaNome                    	: nomeSocial ?: pessoaNome,
    matriculaNumero               	: matriculaNumero,
    matriculaId                   	: matriculaId,
    contratoNumero                	: contratoNumero,
    matriculaOrganogramaNome      	: matriculaOrganogramaNome,
    matriculaOrganogramaNumeroNome	: matriculaOrganogramaNumeroNome,
    matriculaCargo					: cargo,
    grupoFuncional                	: grupoFuncional,
    secretariaDescricao           	: secretariaDescricao,
    quebraCampo						: quebraCampo,
    descricaoQuebra					: descricaoQuebra,
    quebraCodigo					: quebraCodigo,
    matriculaOrganogramaId        	: matriculaOrganogramaId,
    grupoFuncionalId              	: grupoFuncionalId,
    dataEntrada 				    : dataEntrada,
    matriculaCpf 					: matriculaCpf,
    matriculaComissionado			: matriculaComissionado,
  ]
  
  
}//FIM DADOS FOLHA

// -------------------------- Eventos da Folha --------------------------

fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;

mapFolhas.keySet().collate(50).each{ folhasIds ->
  
  def listaEventosFolha = []
  camposEventosFolha = "configuracaoEventoId, folhaId, valorCalculado, valorReferencia, tipo, codigoEvento, descricaoEvento, replicado, lancamentoVariavel ,parcelasEvento(emprestimoParcelaId, parcela, totalParcela, valorTotal, numeroContrato, razaoSocial, valorLancado, valorParcela, observacao, isEmprestimoRh), lancamentoEvento(id, dataInicial, dataFinal, parcelas)"
  
  dadosFolha.buscaEventosDeFolhas(campos: camposEventosFolha, criterio: criterioTipoEventoFolha, parametros: [folhasIds: folhasIds.join(', ')]).each { evento -> 
    
    // Empréstimo //
    def dadosEmprestimoRh = [];    
    def parcelasEventosLancadoVariavel = []
    def parcelasEventosLancadoRH = []      
    def descricaoParcelas = ""
    exibeParcela = 'FALSO'
    parcelas = ''
    parcelaAtual = ''
    
    for (def it in evento.parcelasEvento) {
      if (it.isEmprestimoRh) {
        parcelasEventosLancadoRH << it
        continue
      }
      parcelasEventosLancadoVariavel << it
    }
    
    if (parcelasEventosLancadoVariavel.size() > 0 && parcelasEventosLancadoRH.size() == 0) {
      parcela = parcelasEventosLancadoVariavel.get(0)
      parcelaAtual = "${parcela.parcela}"
      parcelas = "${parcela.totalParcela}"        
    }
    
    eventoCodigo = evento.codigoEvento
    eventoDescricao = evento.descricaoEvento
    eventoTipo = evento.tipo
    eventoValorReferencia = evento.valorReferencia
    eventoValorCalculado = evento.valorCalculado
    eventoClassificacao = evento.classificacaoEvento
    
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
    
    if ((eventoTipo == 'DESCONTO') || (eventoTipo == 'INFORMATIVO_MENOS')) {
      codigoLancamentoEvento = evento.lancamentoEvento.id
      if (evento.lancamentoVariavel) {
        if (codigoLancamentoEvento != '' && codigoLancamentoEvento != 0) {
          totalParcelas = evento.lancamentoEvento.parcelas
          dataInicial = evento.lancamentoEvento.dataInicial
          dataFinal = evento.lancamentoEvento.dataFinal
          
          if ((Datas.diferencaMeses(dataInicial, competencia) > 0 || Datas.diferencaDias(dataInicial, competencia) > 0) || dataInicial.formatar('01/MM/yyyy') == competencia.formatar('dd/MM/yyyy')) {
            if(paramExibeDetalhaParcelas){
              exibeParcela = 'VERDADEIRO'
              parcelas = totalParcelas + 1
              parcelaAtual = (Datas.diferencaMeses(dataInicial, competencia) + 1)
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
    
    
    /// FIMM ///
    
    
    //imprimir evento
    
    if (exibeEventoFerias.toString() == "NAO" && evento.replicado) {
      return
    }
    
    inserirLancados = "false"
    inserirAutomaticos = "false"
    
    if (eventosCalcular.contains('sem_eventos_calcular') && evento.lancamentoVariavel) { //Lancado
      inserirLancados = "true"
    }
    
    if (eventosCalcular.contains('somente_eventos_calcular') && !evento.lancamentoVariavel) { //automatico
      
      dadosConfiguracaoEvento = fonteConfiguracaoEvento.busca(criterio: "id = $evento.configuracaoEventoId",campos: "processamentoMensal, processamentoFerias, processamento13Salario, processamentoRescisao").each{ itemConfiguracaoEvento -> 
        processamentoMensal = itemConfiguracaoEvento.processamentoMensal
        processamentoFerias = itemConfiguracaoEvento.processamentoFerias
        processamento13Salario = itemConfiguracaoEvento.processamento13Salario
        processamentoRescisao = itemConfiguracaoEvento.processamentoRescisao
      }
      
      if (processamentosSelecao.contains('MENSAL') && subProcessamentosSelecao.contains('INTEGRAL') && processamentoMensal.equals("INTEGRAL")) {
        inserirAutomaticos = "true"
      } else {
        if (processamentosSelecao.contains('MENSAL') && subProcessamentosSelecao.contains('ADIANTAMENTO') && processamentoMensal.equals("ADIANTAMENTO")) {
          inserirAutomaticos = "true"
        } else {
          if (processamentosSelecao.contains('FERIAS') && subProcessamentosSelecao.contains('INTEGRAL') && processamentoFerias.equals("INTEGRAL")) {
            inserirAutomaticos = "true"
          } else {
            if (processamentosSelecao.contains('DECIMO_TERCEIRO_SALARIO') && subProcessamentosSelecao.contains('INTEGRAL') && processamento13Salario.equals("INTEGRAL")) {
              inserirAutomaticos = "true"
            } else {
              if (processamentosSelecao.contains('DECIMO_TERCEIRO_SALARIO') && subProcessamentosSelecao.contains('ADIANTAMENTO') && processamento13Salario.equals("ADIANTAMENTO")) {
                inserirAutomaticos = "true"
              } else {
                if (processamentosSelecao.contains('RESCISAO') && subProcessamentosSelecao.contains('INTEGRAL') && processamentoRescisao.equals("INTEGRAL")) {
                  inserirAutomaticos = "true"
                }
              }
            }
          }
        }
      }
    }
    
    if ((eventosCalcular.isEmpty()) || (!eventosCalcular.isEmpty() && inserirLancados == "true") || (!eventosCalcular.isEmpty() && inserirAutomaticos == "true")) {
      
      if (quebra == 'secretaria') {
        
        def objetoEventoMontado = [
          competencia                   	: mapFolhas[evento.folhaId].competencia,
          processamento                 	: mapFolhas[evento.folhaId].processamento,
          subProcessamento              	: mapFolhas[evento.folhaId].subProcessamento,
          eventoCodigo                  	: evento.codigoEvento,
          eventoDescricao               	: evento.descricaoEvento,
          eventoTipo                    	: evento.tipo,
          eventoValorReferencia         	: evento.valorReferencia,
          eventoValorCalculado          	: evento.valorCalculado,
          exibeParcela         : exibeParcela,
          parcelas             : parcelas,
          parcelaAtual         : parcelaAtual,
          pessoaNome                    	: mapFolhas[evento.folhaId].pessoaNome,
          matriculaNumero               	: mapFolhas[evento.folhaId].matriculaNumero,
          matriculaId                   	: mapFolhas[evento.folhaId].matriculaId,
          contratoNumero                	: mapFolhas[evento.folhaId].contratoNumero,
          matriculaOrganogramaNome      	: mapFolhas[evento.folhaId].matriculaOrganogramaNome,
          matriculaOrganogramaNumeroNome	: mapFolhas[evento.folhaId].matriculaOrganogramaNumeroNome,
          matriculaCargo					: mapFolhas[evento.folhaId].matriculaCargo,
          grupoFuncional                	: mapFolhas[evento.folhaId].grupoFuncional,
          secretariaDescricao           	: mapFolhas[evento.folhaId].secretariaDescricao,
          quebraCampo						: mapFolhas[evento.folhaId].quebraCampo,
          descricaoQuebra					: mapFolhas[evento.folhaId].descricaoQuebra,
          quebraCodigo						: mapFolhas[evento.folhaId].quebraCodigo,
          matriculaOrganogramaId        	: mapFolhas[evento.folhaId].matriculaOrganogramaId,
          grupoFuncionalId              	: mapFolhas[evento.folhaId].grupoFuncionalId,
          dataEntrada 				    	: mapFolhas[evento.folhaId].dataEntrada,
      	  matriculaCpf 					    : mapFolhas[evento.folhaId].matriculaCpf,
          matriculaComissionado				: mapFolhas[evento.folhaId].matriculaComissionado,
        ]
        
        def id = secretariaDescricao + evento.codigoEvento + evento.descricaoEvento
        if (eventosOrdenarSecretaria[(id.toString())] == null) {
          eventosOrdenarSecretaria << [(id.toString()): [objetoEventoMontado]]
        } else {
          eventosOrdenarSecretaria[(id.toString())].add(objetoEventoMontado)
        }
        return
      }
      
      eventosOrdenar << [
        competencia                   	: mapFolhas[evento.folhaId].competencia,
        processamento                 	: mapFolhas[evento.folhaId].processamento,
        subProcessamento              	: mapFolhas[evento.folhaId].subProcessamento,
        eventoCodigo                  	: evento.codigoEvento,
        eventoDescricao               	: evento.descricaoEvento,
        eventoTipo                    	: evento.tipo,
        eventoValorReferencia         	: evento.valorReferencia,
        eventoValorCalculado          	: evento.valorCalculado,
        exibeParcela         : exibeParcela,
        parcelas             : parcelas,
        parcelaAtual         : parcelaAtual,
        pessoaNome                    	: mapFolhas[evento.folhaId].pessoaNome,
        matriculaNumero               	: mapFolhas[evento.folhaId].matriculaNumero,
        matriculaId                   	: mapFolhas[evento.folhaId].matriculaId,
        contratoNumero                	: mapFolhas[evento.folhaId].contratoNumero,
        matriculaOrganogramaNome      	: mapFolhas[evento.folhaId].matriculaOrganogramaNome,
        matriculaOrganogramaNumeroNome	: mapFolhas[evento.folhaId].matriculaOrganogramaNumeroNome,
        matriculaCargo					: mapFolhas[evento.folhaId].matriculaCargo,
        grupoFuncional                	: mapFolhas[evento.folhaId].grupoFuncional,
        secretariaDescricao           	: mapFolhas[evento.folhaId].secretariaDescricao,
        quebraCampo						: mapFolhas[evento.folhaId].quebraCampo,
        descricaoQuebra					: mapFolhas[evento.folhaId].descricaoQuebra,
        quebraCodigo					: mapFolhas[evento.folhaId].quebraCodigo,
        matriculaOrganogramaId        	: mapFolhas[evento.folhaId].matriculaOrganogramaId,
        grupoFuncionalId              	: mapFolhas[evento.folhaId].grupoFuncionalId,
        dataEntrada 				    : mapFolhas[evento.folhaId].dataEntrada,
      	matriculaCpf 					: mapFolhas[evento.folhaId].matriculaCpf,
        matriculaComissionado 		    : mapFolhas[evento.folhaId].matriculaComissionado,
      ]
      imprimir eventosOrdenar
    }
  }//FIM EVENTOS FOLHA
}//FIM COLLATE FOLHAS

sorted = []
if (quebra == 'secretaria') {
  eventosOrdenarSecretaria.each { chave, valor ->
    valor.each { item ->
      sorted << item
    }
  }
}

//json = JSON.escrever(sorted)

if (ordenacaoEvento == "configuracao.codigo" && (eventosOrdenar || sorted)) {
  if (quebra.toString() in ['grupoFuncional', 'organogramaNivel3', 'vinculoEmpregaticio', 'lotacaoFisica', 'cargo']) {
    if (ordenar == 'codigo') {
      if (['codigo_evento_numero_matricula'].contains(ordemGeral)) {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.quebraCodigo <=> o2.quebraCodigo ?: o1.eventoCodigo <=> o2.eventoCodigo ?: o1.matriculaNumero <=> o2.matriculaNumero }
      } else {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.quebraCodigo <=> o2.quebraCodigo ?: o1.eventoCodigo <=> o2.eventoCodigo ?: o1.pessoaNome <=> o2.pessoaNome }
      }
    } else {
      if (['codigo_evento_numero_matricula'].contains(ordemGeral)) {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.eventoCodigo <=> o2.eventoCodigo ?: o1.matriculaNumero <=> o2.matriculaNumero }
      } else {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.eventoCodigo <=> o2.eventoCodigo ?: o1.pessoaNome <=> o2.pessoaNome }
      }
    }
  } else if (quebra == 'secretaria') {
    if (ordenar == 'codigo') {
      if (['codigo_evento_numero_matricula'].contains(ordemGeral)) {
        sorted = sorted.sort { o1, o2 -> getOrdemQuebra(o1.secretariaDescricao, ordenar) <=> getOrdemQuebra(o2.secretariaDescricao, ordenar) ?: o1.eventoCodigo <=> o2.eventoCodigo ?: o1.matriculaNumero <=> o2.matriculaNumero }
      } else {
        sorted = sorted.sort { o1, o2 -> getOrdemQuebra(o1.secretariaDescricao, ordenar) <=> getOrdemQuebra(o2.secretariaDescricao, ordenar) ?: o1.eventoCodigo <=> o2.eventoCodigo ?: o1.pessoaNome <=> o2.pessoaNome }
      }
    } else {
      if (['codigo_evento_numero_matricula'].contains(ordemGeral)) {
        sorted = sorted.sort { o1, o2 -> getOrdemQuebra(o1.secretariaDescricao, ordenar) <=> getOrdemQuebra(o2.secretariaDescricao, ordenar) ?: o1.eventoCodigo <=> o2.eventoCodigo ?: o1.matriculaNumero <=> o2.matriculaNumero }
      } else {
        sorted = sorted.sort { o1, o2 -> getOrdemQuebra(o1.secretariaDescricao, ordenar) <=> getOrdemQuebra(o2.secretariaDescricao, ordenar) ?: o1.eventoCodigo <=> o2.eventoCodigo ?: o1.pessoaNome <=> o2.pessoaNome }
      }
    }
  } else {
    if (ordenar == 'codigo') {
      if (['codigo_evento_numero_matricula'].contains(ordemGeral)) {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.eventoCodigo <=> o2.eventoCodigo ?: o1.matriculaNumero <=> o2.matriculaNumero }
      } else {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.eventoCodigo <=> o2.eventoCodigo ?: o1.pessoaNome <=> o2.pessoaNome }
      }
    } else { 
      if (['codigo_evento_numero_matricula'].contains(ordemGeral)) {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.eventoCodigo <=> o2.eventoCodigo ?: o1.matriculaNumero <=> o2.matriculaNumero }
      } else {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.eventoCodigo <=> o2.eventoCodigo ?: o1.pessoaNome <=> o2.pessoaNome }
      }
    }
  }
}

if (ordenacaoEvento == "configuracao.descricao" && (eventosOrdenar || sorted)) {
  if (quebra.toString() in ['grupoFuncional', 'organogramaNivel3', 'vinculoEmpregaticio', 'lotacaoFisica', 'cargo']) {
    if (ordenar == 'codigo') {
      if (['descricao_evento_numero_matricula'].contains(ordemGeral)) {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.quebraCodigo <=> o2.quebraCodigo ?: o1.eventoDescricao <=> o2.eventoDescricao ?: o1.matriculaNumero <=> o2.matriculaNumero }
      } else {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.quebraCodigo <=> o2.quebraCodigo ?: o1.eventoDescricao <=> o2.eventoDescricao ?: o1.pessoaNome <=> o2.pessoaNome }
      }
    } else {
      if (['descricao_evento_numero_matricula'].contains(ordemGeral)) {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.eventoDescricao <=> o2.eventoDescricao ?: o1.matriculaNumero <=> o2.matriculaNumero }
      } else {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.eventoDescricao <=> o2.eventoDescricao ?: o1.pessoaNome <=> o2.pessoaNome }
      }
    }
  } else if (quebra == 'secretaria') {
    if (ordenar == 'codigo') {
      if (['descricao_evento_numero_matricula'].contains(ordemGeral)) {
        sorted = sorted.sort { o1, o2 -> getOrdemQuebra(o1.secretariaDescricao, ordenar) <=> getOrdemQuebra(o2.secretariaDescricao, ordenar) ?: o1.eventoDescricao <=> o2.eventoDescricao ?: o1.matriculaNumero <=> o2.matriculaNumero }
      } else {
        sorted = sorted.sort { o1, o2 -> getOrdemQuebra(o1.secretariaDescricao, ordenar) <=> getOrdemQuebra(o2.secretariaDescricao, ordenar) ?: o1.eventoDescricao <=> o2.eventoDescricao ?: o1.pessoaNome <=> o2.pessoaNome }
      }
    } else {
      if (['descricao_evento_numero_matricula'].contains(ordemGeral)) {
        sorted = sorted.sort { o1, o2 -> getOrdemQuebra(o1.secretariaDescricao, ordenar) <=> getOrdemQuebra(o2.secretariaDescricao, ordenar) ?: o1.eventoDescricao <=> o2.eventoDescricao ?: o1.matriculaNumero <=> o2.matriculaNumero }
      } else {
        sorted = sorted.sort { o1, o2 -> getOrdemQuebra(o1.secretariaDescricao, ordenar) <=> getOrdemQuebra(o2.secretariaDescricao, ordenar) ?: o1.eventoDescricao <=> o2.eventoDescricao ?: o1.pessoaNome <=> o2.pessoaNome }
      }
    }
  } else {
    
    if (ordenar == 'codigo') {
      if (['descricao_evento_numero_matricula'].contains(ordemGeral)) {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.eventoDescricao <=> o2.eventoDescricao ?: o1.matriculaNumero <=> o2.matriculaNumero }
      } else {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.eventoDescricao <=> o2.eventoDescricao ?: o1.pessoaNome <=> o2.pessoaNome }
      }
    } else {
      if (['descricao_evento_numero_matricula'].contains(ordemGeral)) {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.eventoDescricao <=> o2.eventoDescricao ?: o1.matriculaNumero <=> o2.matriculaNumero }
      } else {
        sorted = eventosOrdenar.sort { o1, o2 -> o1.eventoDescricao <=> o2.eventoDescricao ?: o1.pessoaNome <=> o2.pessoaNome }
      }
    }
  }
}

sorted.each { item ->
  imprimir "/////////////////"
  imprimir item.exibeParcela.getClass()
  imprimir item.parcelas.getClass()
  imprimir item.parcelaAtual.getClass()
  imprimir "/////////////////"
  
  fonte.inserirLinha (
    competencia						: item.competencia,
    processamento					: item.processamento,
    subProcessamento				: item.subProcessamento,
    eventoCodigo					: item.eventoCodigo,
    eventoDescricao					: item.eventoDescricao,
    eventoTipo						: item.eventoTipo,
    eventoValorReferencia			: item.eventoValorReferencia,
    eventoValorCalculado			: item.eventoValorCalculado,
    exibeParcela         : item.exibeParcela.toString(),
    parcelas             : item.parcelas.toString(),
    parcelaAtual         : item.parcelaAtual.toString(),
    pessoaNome						: item.pessoaNome,
    matriculaNumero					: item.matriculaNumero,
    matriculaId						: item.matriculaId,
    contratoNumero					: item.contratoNumero,
    matriculaOrganogramaNome		: item.matriculaOrganogramaNome,
    matriculaOrganogramaNumeroNome	: item.matriculaOrganogramaNumeroNome,
    matriculaCargo					: item.matriculaCargo,
    grupoFuncional					: item.grupoFuncional,
    secretariaDescricao				: item.secretariaDescricao,
    descricaoQuebra					: item.descricaoQuebra,
    quebraCampo						: item.quebraCampo,
    quebraCodigo					: item.quebraCodigo,
    dataEntrada 				    : item.dataEntrada.format("dd/MM/yyyy"),
    matriculaCpf 					: formatarCpf(item.matriculaCpf),
    matriculaComissionado           : matriculaComissionado,
  )
}

//imprimir 'Finalizando o Script'

//Funções
def getDescricaoConfiguracaoOrganograma(Object organograma, Boolean secretaria = true, int nivel = 0) {
  if (secretaria) {
    return organograma.configuracao.niveis.find { n -> n.nivelSecretaria }?.descricao
  }
  return organograma.configuracao.niveis.find { n -> n.nivel.toInteger().equals(nivel) }?.descricao
}

def getQuebra(String quebra, Object objeto) {
  switch (quebra) {
    case 'grupoFuncional':
    return objeto.grupoFuncional
    break;
    case 'organogramaNivel3':
    return objeto.organogramaDescricao
    break;
    case 'secretaria':
    return objeto.secretariaDescricao
    break;
  }
}

def getDescricaoOrganograma(long id, boolean nivelSecretaria = true, int nivelRetorno = 0) {
  def camposOrganogramaFind = "nivel, sigla, numero, descricao, id, configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso)"
  
  Object organograma = fonteOrganogramas.busca(campos: camposOrganogramaFind, criterio: "id = ${id}").find()
  
  if (!organograma) {
    return "Descrição não encontrada"
  }
  
  int nivel = organograma.nivel
  int nivelBusca = nivelRetorno
  
  try {
    List niveisConfiguracao = organograma.configuracao.niveis
    
    if (nivelSecretaria) nivelBusca = niveisConfiguracao.find { no -> no.nivelSecretaria }.nivel
    
    int tamanhoOrganograma = organograma.numero.toString().length()
    
    int quantidadeDigitos = niveisConfiguracao.findAll { it.nivel <= nivelBusca }.sort { it.nivel }.sum(0, { o -> o.quantidadeDigitos })
    
    String mascara = niveisConfiguracao.findAll().sort {
      it.nivel
    }.collect { o -> "(\\w{${o.quantidadeDigitos}})" }.toString().replaceAll(/\[|\]|\,|\s*/, '')
    
    String numeroOrganogramaBusca = organograma.numero.take(quantidadeDigitos).toString().padRight(tamanhoOrganograma, '0')
    
    camposOrganogramas = "nivel, sigla, numero, descricao, id, configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso)"
    Object organogramaBusca = fonteOrganogramas.busca(campos: camposOrganogramas, criterio: "numero = '${numeroOrganogramaBusca}'").find { o -> o.configuracao.id.equals(organograma.configuracao.id) }
    
    String formatado = ''
    organogramaBusca.numero.toString().replaceAll(mascara) { matcher ->
      matcher.eachWithIndex { entry, int i ->
        i > 0 ? formatado = formatado + (entry + getSeparador(niveisConfiguracao.find {
          it.nivel == 1
        }.separador, i == niveisConfiguracao.size())) : ''
      }
    }
    return formatado + " - " + organogramaBusca.descricao
  } catch (e) {
    return "Não foi possível formatar o organograma. Erro : $e"
  }
}


def getSeparador(sep, ultimoNivel = false) {
  if (ultimoNivel) return ''
  switch (sep) {
    case 'PONTO':
    return '.';
    break;
    case 'HIFEN':
    return '-';
    break;
    case 'BARRA':
    return '/';
    break;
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


def getOrdemQuebra(String quebra, String ordem) {
  if (quebra.indexOf(/-/) <= 0) return quebra
  
  String numero = quebra.replaceAll(/-.*/, '')
  
  Long codigo = numero.replaceAll(/\D+/, '').toLong()
  
  String descricao = quebra.replaceAll(/.*-/, '').trim()
  
  if (ordem.equals('codigo')) {
    //imprimir "codigo: " + codigo
    return codigo
  }
  //imprimir "descricao: " + descricao
  return descricao
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}




//Retorno dos dados
retornar fonte
// Importação de Componentes
UtilParam = importar("utilitario_parametro")
getValorPorExtenso = importar("valor_por_extenso").getValorPorExtenso

// Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  tipoProcessamento                : Esquema.caracter,
  subTipoProcessamento             : Esquema.caracter,
  dataPagamento                    : Esquema.data,
  totalBruto                       : Esquema.numero,
  totalDesconto                    : Esquema.numero,
  valorLiquido                     : Esquema.numero,
  valorExtenso                     : Esquema.caracter,
  rendimentoMensal                 : Esquema.numero,
  diasAbono                        : Esquema.inteiro,
  diasGozo                         : Esquema.inteiro,
  matriculaContrato                : Esquema.inteiro,
  matriculaNum                     : Esquema.inteiro,
  dataInicioGozo                   : Esquema.data,
  dataFimGozo                      : Esquema.data,
  organograma                      : Esquema.caracter,
  organogramaNum                   : Esquema.caracter,
  organogramaNivel                 : Esquema.inteiro,
  nome                             : Esquema.caracter,
  cpf                              : Esquema.caracter,
  cargo                            : Esquema.caracter,
  ctps                             : Esquema.caracter,
  serieCtps                        : Esquema.caracter,
  ufEmissaoCtps                    : Esquema.caracter,
  dataInicioPeriodoAquisitivoFerias: Esquema.data,
  dataFinalPeriodoAquisitivoFerias : Esquema.data,
  faltasNaoJustificadas            : Esquema.numero,
  faltasProporcionais			   : Esquema.numero,
  eventosProventos                 : Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero
  ])),
  eventosDescontos                 : Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero
  ]))
]

// Parâmetro de competência
competenciaParam = parametros.competencia.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam)

// Parâmetro de matricula
contador = 0
matriculaSelecao = []
parametros.matriculaSelecao.selecionados.each() { item ->
  matriculaSelecao << item.valor
  contador++
    }
if (contador == 0) { matriculaSelecao = nulo }

// Parâmetro Seleção Avançada
contador = 0
selecoesSelecao = []
parametros.selecaoAvancada.selecionados.each() { item ->
  selecoesSelecao << item.valor
  contador++
    }
if (contador == 0) { selecoesSelecao = nulo }

// Parâmetro de Processamento
processamentos = 'FERIAS'

// Parâmetro de Subtipo de Processamentos
subTipoProcessamentoSelecao = []
parametros.subTipoProcessamento.selecionados.each() { item ->
  subTipoProcessamentoSelecao << item.valor
}

// Parâmetro de limite Mínimo
liquidoInicial = parametros.liquidoInicial.valor

// Parâmetro de limite Máximo
liquidoFinal = parametros.liquidoFinal.valor

// Fontes de Dados
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes

// Percorrer de Folhas
// ------------------ Busca folha de acordo com o filtro passado --------------------
criterioFolha = Criterio.onde('competencia').igual(competencia.inicio.formatar('yyyy-MM'))
.e('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
.e('tipoProcessamento').igual(processamentos)
//.e('folhaPagamento').ehVerdadeiro()

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])
camposFolha = "id, competencia, tipoProcessamento, subTipoProcessamento, matricula.funcionario.cargo.descricao, totalBruto, totalDesconto, valorLiquido, dataPagamento, parametrosCalculoFerias.diasAbono, parametrosCalculoFerias.dataInicioGozo, parametrosCalculoFerias.dataFimGozo, parametrosCalculoFerias.diasGozo,  matricula.organograma.descricao,matricula.pessoa.nome, matricula.pessoa.cpf, matricula.codigoMatricula.numero, matricula.codigoMatricula.contrato, matricula.rendimentoMensal, matricula.pessoa.ctps, matricula.pessoa.serieCtps, matricula.pessoa.ufEmissaoCtps, parametrosCalculoFerias.dataInicioPeriodoAquisitivoFerias, parametrosCalculoFerias.dataFinalPeriodoAquisitivoFerias, parametrosCalculoFerias.faltasNaoJustificadas, parametrosCalculoFerias.faltasProporcionais"
dadosFolha.busca(campos: camposFolha, criterio: criterioFolha, parametros: [selecaoAvancada: criterioSelecaoAvancada]).each() { folhas ->
  id 								= folhas.id
  tipoProcessamento 				= folhas.tipoProcessamento
  subTipoProcessamento 				= folhas.subTipoProcessamento
  dataPagamento 					= folhas.dataPagamento
  totalBruto 						= 0 //folhas.totalBruto
  totalDesconto 					= 0 //folhas.totalDesconto
  valorLiquido 						= 0 //folhas.valorLiquido
  faltasProporcionais				= folhas.parametrosCalculoFerias.faltasProporcionais
  diasAbono 						= folhas.parametrosCalculoFerias.diasAbono
  diasGozo 							= folhas.parametrosCalculoFerias.diasGozo - faltasProporcionais.toInteger()
  dataInicioGozo 					= folhas.parametrosCalculoFerias.dataInicioGozo
  dataFimGozo 						= Datas.removeDias(folhas.parametrosCalculoFerias.dataFimGozo, faltasProporcionais.toInteger())
  organograma 						= folhas.matricula.organograma.descricao
  organogramaNum 					= folhas.matricula.organograma.numero
  organogramaNivel 					= folhas.matricula.organograma.nivel
  nome 								= folhas.matricula.pessoa.nome
  cpf 								= folhas.matricula.pessoa.cpf
  competencia 						= folhas.competencia
  matriculaNum 						= folhas.matricula.codigoMatricula.numero
  matriculaContrato 				= folhas.matricula.codigoMatricula.contrato
  cargo 							= folhas.matricula.funcionario.cargo.descricao
  rendimentoMensal 					= folhas.matricula.rendimentoMensal
  ctps 								= folhas.matricula.pessoa.ctps
  serieCtps 						= folhas.matricula.pessoa.serieCtps
  ufEmissaoCtps 					= folhas.matricula.pessoa.ufEmissaoCtps
  dataInicioPeriodoAquisitivoFerias = folhas.parametrosCalculoFerias.dataInicioPeriodoAquisitivoFerias
  dataFinalPeriodoAquisitivoFerias  = folhas.parametrosCalculoFerias.dataFinalPeriodoAquisitivoFerias
  faltasNaoJustificadas 			= folhas.parametrosCalculoFerias.faltasNaoJustificadas
  
  imprimir "matricula : " + matriculaNum
  imprimir "dataInicioPeriodoAquisitivoFerias : " + dataInicioPeriodoAquisitivoFerias
  imprimir "dataFinalPeriodoAquisitivoFerias : " + dataFinalPeriodoAquisitivoFerias
  
  // Percorrer de Eventos da Folha
  eventosProventos = []
  eventosDescontos = []
  
  imprimir "eventosProventos antes : " + eventosProventos
  imprimir "eventosDescontos antes : " + eventosDescontos
  
  camposEventos = "codigoEvento, descricaoEvento, tipo, valorReferencia, valorCalculado"
  dadosFolha.buscaEventosDaFolha(campos: camposEventos, parametros: [idFolha: folhas.id]).each() { eventos ->
    eventoCodigo 		  = eventos.codigoEvento
    eventoDescricao 	  = eventos.descricaoEvento
    eventoTipo 			  = eventos.tipo
    eventoValorReferencia = eventos.valorReferencia
    eventoValorCalculado  = eventos.valorCalculado
    
    if ( (eventoTipo == 'VENCIMENTO') || (eventoTipo == 'INFORMATIVO_MAIS') ) {
      eventosProventos << [
        eventoCodigo         : eventoCodigo,
        eventoDescricao      : eventoDescricao,
        eventoTipo           : eventoTipo,
        eventoValorReferencia: eventoValorReferencia,
        eventoValorCalculado : eventoValorCalculado
      ]
      se(eventoTipo == 'VENCIMENTO'){
        totalBruto += eventoValorCalculado
        valorLiquido += eventoValorCalculado
      }
    }
    
    if ( (eventoTipo == 'DESCONTO') || (eventoTipo == 'INFORMATIVO_MENOS') ) {
      eventosDescontos << [
        eventoCodigo         : eventoCodigo,
        eventoDescricao      : eventoDescricao,
        eventoTipo           : eventoTipo,
        eventoValorReferencia: eventoValorReferencia,
        eventoValorCalculado : eventoValorCalculado
      ]
      se(eventoTipo == 'DESCONTO'){
        totalDesconto += eventoValorCalculado
        valorLiquido -= eventoValorCalculado
      }
    }
  }
  
  imprimir "eventosProventos depois : " + eventosProventos
  imprimir "eventosDescontos depois : " + eventosDescontos
  imprimir "valorLiquido depois : " + valorLiquido
  imprimir "=========================================================================================="
  
  fonte.inserirLinha(
    tipoProcessamento					: tipoProcessamento,
    subTipoProcessamento				: subTipoProcessamento,
    dataPagamento						: dataPagamento,
    totalBruto							: totalBruto,
    totalDesconto						: totalDesconto,
    valorLiquido						: valorLiquido,
    valorExtenso						: getValorPorExtenso(valorLiquido),
    rendimentoMensal					: rendimentoMensal,
    diasAbono							: diasAbono,
    diasGozo							: diasGozo,
    matriculaContrato					: matriculaContrato,
    matriculaNum						: matriculaNum,
    dataInicioGozo						: dataInicioGozo,
    dataFimGozo							: dataFimGozo,
    organograma							: organograma,
    organogramaNum						: organogramaNum,
    organogramaNivel					: organogramaNivel,
    nome								: nome,
    cpf									: cpf,
    cargo								: cargo,
    ctps								: ctps,
    serieCtps							: serieCtps,
    ufEmissaoCtps						: ufEmissaoCtps,
    dataInicioPeriodoAquisitivoFerias	: dataInicioPeriodoAquisitivoFerias,
    dataFinalPeriodoAquisitivoFerias 	: dataFinalPeriodoAquisitivoFerias,
    faltasNaoJustificadas				: faltasNaoJustificadas,
    faltasProporcionais					: faltasProporcionais,
    eventosProventos					: eventosProventos,
    eventosDescontos					: eventosDescontos
  )
}

imprimir "Vai retornar no relatório"

// Retorno dos dados
retornar fonte
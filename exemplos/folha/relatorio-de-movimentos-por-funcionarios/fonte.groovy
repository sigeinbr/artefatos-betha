def UtilParam = importar('utilitario_parametro')
def histMatricula = importar('dados_historico_matricula')

//Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  competenciaInicio     : Esquema.caracter,
  competenciaFim     : Esquema.caracter,
  processamento   : Esquema.caracter,
  subProcessamento: Esquema.caracter,
  totalBruto      : Esquema.numero,
  totalDesconto   : Esquema.numero,
  eventos         : Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero
  ])),
  pessoaNome      : Esquema.caracter,
  matriculaNumero : Esquema.inteiro,
  contratoNumero  : Esquema.caracter,
  quebraCampo		: Esquema.caracter,
  descricaoQuebra : Esquema.caracter,
]

//Parâmetros historico
pHistorico = parametros.pHistorico.selecionado.valor

// Parâmetros competencia
competenciaInicioParam = parametros.competenciaInicio.valor
competenciaFimParam = parametros.competenciaFim.valor
competenciaInicio = UtilParam.retornaInicioFimMes(competenciaInicioParam).inicio
competenciaFim = UtilParam.retornaInicioFimMes(competenciaFimParam).fim

// Parâmetro de eventos de réplica
exibeEventoFerias = parametros.exibeEventoFerias.selecionado

//Parâmetro de matricula
contador = 0
matriculaSelecao = []
percorrer(parametros.matriculaSelecao.selecionados) {
  matriculaSelecao << item.valor
  contador++
    }

if (contador == 0) {
  matriculaSelecao = nulo
}

// Parâmetro Seleção Avançada
contador = 0
selecoesSelecao = []
percorrer(parametros.selecaoAvancada.selecionados) {
  selecoesSelecao << item.valor
  contador++
    }

if (contador == 0) {
  selecoesSelecao = nulo
}

// Parâmetro de Processamentos
processamentosSelecao = []
percorrer(parametros.processamentos.selecionados) {
  processamentosSelecao << item.valor
}

// Parâmetro de Sub Tipo de Processamentos
subProcessamentosSelecao = []
percorrer(parametros.subTipoProcessamento.selecionados) {
  subProcessamentosSelecao << item.valor
}

// Parâmetro de Eventos
contador = 0
eventosSelecao = []
percorrer(parametros.eventoSelecao.selecionados) {
  eventosSelecao << item.valor
  contador++
    }

if (contador == 0) {
  eventosSelecao = nulo
}

// Parâmetros de Líquidos
liquidoInicial = parametros.liquidoInicial.valor != null ? parametros.liquidoInicial.valor : -9999999.99
liquidoFinal = parametros.liquidoFinal.valor != null ? parametros.liquidoFinal.valor : 9999999.99

// -------------------------- Ordenações e Quebras --------------------------
ordenar = "${parametros.ordem.selecionado}"
quebra = "${parametros.quebra.selecionado}"

ordenacao = ""
if (quebra == 'grupoFuncional') {
  if (ordenar == 'codigo') {
    ordenacao = "matricula.grupoFuncional.id"
  } else {
    ordenacao = "matricula.grupoFuncional.descricao"
  }
} else if (quebra == 'organogramaNivel3') {
  if (ordenar == 'codigo') {
    ordenacao = "matricula.organograma.id"
  } else {
    ordenacao = "matricula.organograma.descricao"
  }
} else if (quebra == 'secretaria') {
  ordenacao = "matricula.organograma.descricao"
} /*else if (quebra == 'lotacaoFisica') {
if (ordenar == 'codigo') {
ordenacao = "matricula.lotacoesFisicas.id"
} else {
ordenacao = "matricula.lotacoesFisicas.descricao"
}
} else if (quebra == 'vinculoEmpregaticio') {
if (ordenar == 'codigo') {
ordenacao = "funcionario.vinculoEmpregaticio.id"
} else {
ordenacao = "funcionario.vinculoEmpregaticio.descricao"
}
}*/ 


ordenacaoEvento = nulo
ordemGeral = "${parametros.ordemGeral.selecionado}"

if ((quebra != "null" && ordemGeral != "null") && !(quebra.toString() in ['cargo', 'vinculoEmpregaticio', 'lotacaoFisica'])) {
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
parametros.eventos_a_calcular.selecionado.each { e ->
  eventosCalcular << e.valor
}

//Fontes utilizadas
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes
fonteMatricula = Dados.pessoal.v2.matriculas
fonteOrganogramas = Dados.pessoal.v2.organogramas
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

// Percorrer de Folhas
criterioFolha = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('tipoProcessamento').contidoEm(processamentosSelecao)
.e('subTipoProcessamento').contidoEm(subProcessamentosSelecao)
.e('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
.e('competencia').maiorOuIgualQue(competenciaInicio.formatar("yyyy-MM"))
.e('competencia').menorOuIgualQue(competenciaFim.formatar("yyyy-MM"));

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

listFolhas = []
camposFolhas = "competencia, id, matricula(id, grupoFuncional(descricao), organograma(descricao, id, configuracao(id, descricao, emUso, niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador)), numero, nivel), pessoa(id, nome), codigoMatricula(numero, contrato), funcionario(vinculoEmpregaticio(descricao), recebido(descricaoLotacaoFisicaOrigem), cargo(descricao))), tipoProcessamento, subTipoProcessamento, codigoMatricula(numero, contrato)"
dadosFolha.busca(campos: camposFolhas, parametros: [selecaoAvancada: criterioSelecaoAvancada], ordenacao: ordenacao, criterio: criterioFolha).each { folha ->
  listFolhas << folha
}

String secretariaDescricao = ''
List listMovimentoFuncionario = []

for (folhas in listFolhas) {
  
  if (pHistorico.toString() == 'SIM'){
    matricula = histMatricula.getHistorico(folhas.matricula.id, "${folhas.competencia}-01T00:00:00.000")
  }else{
    matricula = folhas.matricula 
  }
  
  
  String quebraCampo = ""
  String descricaoQuebra = ""
  if (quebra.toString() == "grupoFuncional") {
    quebraCampo = matricula.grupoFuncional.descricao
    descricaoQuebra = "Grupo funcional"
  } else if (quebra.toString() == "organogramaNivel3") {
    quebraCampo = matricula.organograma.descricao
    descricaoQuebra = "Estrutura organizacional"
  } else if (quebra.toString() == 'vinculoEmpregaticio') {
    quebraCampo = matricula.funcionario.vinculoEmpregaticio.descricao
    descricaoQuebra = "Vinculo Empregatício"    
  } else if (quebra.toString() == 'lotacaoFisica') {
    fonteMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros:["matriculaId":folhas.matricula.id]).each{ itemLotacao ->      	
      quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
    }
    descricaoQuebra = "Lotação Física Principal"    
  } else if (quebra.toString() == 'cargo') {
    quebraCampo = folhas.matricula.funcionario.cargo.descricao
    descricaoQuebra = "Cargo"
    
  }else if (quebra.toString() == "secretaria") {
    secretaria = UtilParam.getDescricaoOrganograma(folhas.matricula.organograma.id, true, 0)
    
    if(secretaria){
      quebraCampo = secretaria.secretariaDescricao.substring(11)
    }
    descricaoQuebra = "Secretaria"
    if (!quebraCampo) {
      return
    }
  }
  processamento = folhas.$tipoProcessamento.get("descricao")
  subProcessamento = folhas.$subTipoProcessamento.get("descricao")
  nomeSocial = getNomeSocial(folhas.matricula.pessoa.id)
  pessoaNome = folhas.matricula.pessoa.nome
  matriculaNumero = folhas.matricula.codigoMatricula.numero
  contratoNumero = folhas.matricula.codigoMatricula.contrato != "" ? " / " + folhas.matricula.codigoMatricula.contrato : ""
  
  
  // -------------------------- Eventos da Folha --------------------------
  eventosFolha = []
  bruto = 0
  desconto = 0
  camposEventos = "lancamentoVariavel, parametrosEvento(mensalIntegral, mensalAdiantamento, feriasIntegral, decimoTerceiroIntegral, decimoTerceiroAdiantamento, rescisaoIntegral), valorCalculado, codigoEvento, descricaoEvento, tipo, valorReferencia, replicado"
  percorrer(dadosFolha.buscaEventosDaFolha(campos: camposEventos, criterio: criterioTipoEventoFolha, ordenacao: ordenacaoEvento, parametros: [idFolha: folhas.id])) { evento ->
    
    if (exibeEventoFerias.toString() == "NAO" && evento.replicado) {
      return
    }
    inserirLancados = "false"
    inserirAutomaticos = "false"
    
    if (eventosCalcular.contains('sem_eventos_calcular') && evento.lancamentoVariavel) { //Lancado
      inserirLancados = "true"
    }
    
    if (eventosCalcular.contains('somente_eventos_calcular') && evento.lancamentoVariavel) { //automatico
      if (processamentosSelecao.contains('MENSAL') && subProcessamentosSelecao.contains('INTEGRAL') && evento.parametrosEvento.mensalIntegral) {
        inserirAutomaticos = "true"
      } else {
        if (processamentosSelecao.contains('MENSAL') && subProcessamentosSelecao.contains('ADIANTAMENTO') && evento.parametrosEvento.mensalAdiantamento) {
          inserirAutomaticos = "true"
        } else {
          if (processamentosSelecao.contains('FERIAS') && subProcessamentosSelecao.contains('INTEGRAL') && evento.parametrosEvento.feriasIntegral) {
            inserirAutomaticos = "true"
          } else {
            if (processamentosSelecao.contains('DECIMO_TERCEIRO_SALARIO') && subProcessamentosSelecao.contains('INTEGRAL') && evento.parametrosEvento.decimoTerceiroIntegral) {
              inserirAutomaticos = "true"
            } else {
              if (processamentosSelecao.contains('DECIMO_TERCEIRO_SALARIO') && subProcessamentosSelecao.contains('ADIANTAMENTO') && evento.parametrosEvento.decimoTerceiroAdiantamento) {
                inserirAutomaticos = "true"
              } else {
                if (processamentosSelecao.contains('RESCISAO') && subProcessamentosSelecao.contains('INTEGRAL') && evento.parametrosEvento.rescisaoIntegral) {
                  inserirAutomaticos = "true"
                }
              }
            }
          }
        }
      }
    }
    
    if ((eventosCalcular.isEmpty()) || (!eventosCalcular.isEmpty() && inserirLancados == "true") || !eventosCalcular.isEmpty() && inserirAutomaticos == "true") {
      
      if (evento.tipo == "VENCIMENTO") {
        bruto += evento.valorCalculado
      }
      
      if (evento.tipo == "DESCONTO") {
        desconto += evento.valorCalculado
      }
      
      eventosFolha << [
        eventoCodigo         : evento.codigoEvento,
        eventoDescricao      : evento.descricaoEvento,
        eventoTipo           : evento.tipo,
        eventoValorReferencia: evento.valorReferencia,
        eventoValorCalculado : evento.valorCalculado
      ]
      
    }
  }
  
  /**
* Inserir no relatório apenas as folhas onde contém eventos
**/
  if (eventosFolha.size() > 0) {
    listMovimentoFuncionario << [
      competenciaInicio  : competenciaInicio.formatar("MM/yyyy"),
      competenciaFim     : competenciaFim.formatar("MM/yyyy"),
      processamento      : processamento,
      subProcessamento   : subProcessamento,
      totalBruto         : bruto,
      totalDesconto      : desconto,
      eventos            : eventosFolha,
      matriculaNumero    : matriculaNumero,
      contratoNumero     : contratoNumero,
      pessoaNome         : nomeSocial ?: pessoaNome,
      quebraCampo    	   : quebraCampo,
      descricaoQuebra	   : descricaoQuebra
    ]
  }
}


if (quebra.toString() == 'secretaria' && ordemGeral.toString() == 'codigo_evento_nome_pessoa') {
  listMovimentoFuncionario.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.pessoaNome <=> o2.pessoaNome }
  
} 

if (quebra.toString() in ["vinculoEmpregaticio", "lotacaoFisica", "cargo"] && ordemGeral.toString() in ["codigo_evento_nome_pessoa", "descricao_evento_nome_pessoa"]) {
  
  listMovimentoFuncionario.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.pessoaNome <=> o2.pessoaNome }
  
} else if(quebra.toString() in ['vinculoEmpregaticio', 'lotacaoFisica', 'cargo'] && ordemGeral.toString() in ['codigo_evento_numero_matricula', 'descricao_evento_numero_matricula']) {	
  listMovimentoFuncionario.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.matriculaNumero <=> o2.matriculaNumero }
}

listMovimentoFuncionario.each { item ->
  fonte.inserirLinha(
    competenciaInicio: item.competenciaInicio,
    competenciaFim: item.competenciaFim,
    processamento: item.processamento,
    subProcessamento: item.subProcessamento,
    totalBruto: item.totalBruto,
    totalDesconto: item.totalDesconto,
    eventos: item.eventos,
    matriculaNumero: item.matriculaNumero,
    contratoNumero: item.contratoNumero,
    pessoaNome: item.pessoaNome,
    quebraCampo: item.quebraCampo,
    descricaoQuebra: item.descricaoQuebra
  )
}

def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}


//Retorno dos dados
retornar fonte
// Importação de Componentes
UtilParam = importar('utilitario_parametro')
IntegracaoService = Dados.'folha-integracao'.v1
histMatricula = importar('dados_historico_matricula')

// Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  entidadeContabil    : Esquema.caracter,
  competenciaInicial  : Esquema.caracter,
  competenciaFinal    : Esquema.caracter,
  tipoProcessamento   : Esquema.caracter,
  subTipoProcessamento: Esquema.caracter,
  totalBruto          : Esquema.numero,
  totalDesconto       : Esquema.numero,
  totalLiquido        : Esquema.numero,
  totalProventos      : Esquema.numero,
  totalDescontos      : Esquema.numero,
  eventosProventos: Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero,
    quantidadeFuncionario: Esquema.numero
  ])),
  eventosDescontos: Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero,
    quantidadeFuncionario: Esquema.numero
  ])),
  totalEventosReplica: Esquema.numero,
  eventosReplica: Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero,
    quantidadeFuncionario: Esquema.numero
  ])),
  tituloQuebra              : Esquema.caracter,
  quantidadeFuncionario     : Esquema.numero,
  quantidadeFuncionarioGeral: Esquema.numero,
  descricaoQuebra			: Esquema.caracter,
]

//Parâmetro Históricos
pHistorico = parametros.pHistorico.selecionado

// Parâmetro competencia inicial e final
competenciaInicialAux = parametros.competenciaInicial.valor
competenciaInicial = UtilParam.retornaInicioFimMes(competenciaInicialAux).inicio
competenciaFinalAux = parametros.competenciaFinal.valor
competenciaFinal = UtilParam.retornaInicioFimMes(competenciaFinalAux).inicio

competenciaFinal1 = UtilParam.retornaInicioFimMes(competenciaFinalAux).fim
competenciaLocalDate = competenciaFinal1.formatar("yyyy-MM-dd") + 'T00:00:00.000'

dataPagamento = parametros.dataPagamento.valor

// Parâmetros de Líquidos
liquidoInicial = parametros.liquidoInicial.valor != null ? parametros.liquidoInicial.valor : -9999999.99
liquidoFinal = parametros.liquidoFinal.valor != null ? parametros.liquidoFinal.valor : 9999999.99

// Parâmetros de Eventos de Réplica
exibeEventoFerias = parametros.exibeEventoFerias.selecionado

// Parâmetros para Gerar Somente Eventos do SIOPE
somenteEventosSiope = parametros.somenteEventosSiope.selecionado

// Parâmetro de matricula
matriculaSelecao = []
paramMatriculas = parametros.matriculaSelecao.selecionados
if (paramMatriculas.size() > 0) {
  paramMatriculas.each() { item ->
    matriculaSelecao << item.valor
  }
} else {
  matriculaSelecao = nulo
}

// Parâmetro de Processamentos
processamentosSelecao = []
parametros.processamentos.selecionados.each() { item ->
  processamentosSelecao << item.valor
}

// Parâmetro de Sub Tipo de Processamentos
subProcessamentosSelecao = []
parametros.subTipoProcessamento.selecionados.each() { item ->
  subProcessamentosSelecao << item.valor
}

// Parâmetro de Eventos
eventosSelecao = []
paramEventos = parametros.eventos.selecionados
if (paramEventos.size() > 0) {
  paramEventos.each() { item ->
    eventosSelecao << item.valor
  }
} else {
  eventosSelecao = nulo
}

// Parâmetro Seleção Avançada
selecoesSelecao = []
paramSelecaoAvancada = parametros.selecaoAvancada.selecionados
if (paramSelecaoAvancada.size() > 0) {
  paramSelecaoAvancada.each() { item ->
    selecoesSelecao << item.valor
  }
} else {
  selecoesSelecao = nulo
}

// Parâmetro Entidade na Contabilidade
def entidadeContabil = ("" + parametros.entidadeContabil.selecionado).substituir("[", "").substituir("]", "")
def cnpjEntidadeOrigem = ""
filtroIntegracaoContabil = "id = ${entidadeContabil}"

Dados.folha.v2.configuracaoIntegracaoContabil.busca(campos: "id, nomeEntidade, cnpjEntidade, exercicio, organogramasId, eventosId", criterio: filtroIntegracaoContabil) .each {item ->
  entidadeContabil = 'CNPJ: ' + item.cnpjEntidade + ' - ' + item.nomeEntidade
  listaOrganograma = item.organogramasId
  listaEventos = item.eventosId
}

// Ordenações e Quebras
quebra = "${parametros.quebra.selecionado}"
ordem = ''
if (quebra == 'grupoFuncional') {
  ordem = "matricula.grupoFuncional.descricao, id asc "// + ordenacaoParametro **Não remover id asc
} else if (quebra == 'organogramaNivel3') {
  ordem = "matricula.organograma.descricao, id asc "// + ordenacaoParametro **Não remover id asc
} else if (quebra == 'secretaria') {
  ordem = "matricula.organograma.descricao, id asc "// **Não remover id asc
} /*else if (quebra == 'lotacaoFisica') {
  ordem = "matricula.lotacoesFisicas.descricao "
} else if (quebra == 'vinculoEmpregaticio') {
  ordem = "funcionario.vinculoEmpregaticio.descricao "
}*/ 

pInformativo = parametros.pInformativo.selecionado?.valor

quantidadeFuncionarioGeral = 0
matriculaLotacaoFisica = ''
agrupaQuebra = [:]
agrupaProvDesc = [:]
agrupaProvDescReplica = [:]
listaNumeroContratoMatricula = []
matriculas = ''

// Fontes de Dados
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes
fonteOrganogramas = Dados.pessoal.v2.organogramas
fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento
fonteMatriculas = Dados.pessoal.v2.matriculas;

def configuracaoEventos = fonteConfiguracaoEvento.busca(campos: "codigo, id, camposAdicionais(betha_siope_padrao(gerar_siope), betha_padrao(replica_ferias_na_mensal))").collect()

List eventosReplicamFolhaNaMensal = configuracaoEventos.findAll{ it?.camposAdicionais?.betha_padrao?.replica_ferias_na_mensal?.valor == 'S' }.collect{ it.codigo.toString().toInteger() }
//imprimir "teste Lediel: " + matriculaSelecao
criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])
criterioFolha = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
                        .e('tipoProcessamento').contidoEm(processamentosSelecao)
                        .e('subTipoProcessamento').contidoEm(subProcessamentosSelecao)
                        .e('valorLiquido').maiorOuIgualQue(liquidoInicial)
                        .e('valorLiquido').menorOuIgualQue(liquidoFinal)
                        .e('competencia').maiorOuIgualQue(competenciaInicial.formatar("yyyy-MM"))
                        .e('competencia').menorOuIgualQue(competenciaFinal.formatar("yyyy-MM"))
                        .e('dataPagamento').igual(dataPagamento, [formatacao: 'yyyy-MM-dd'])

imprimir "criterioFolha : " + criterioFolha

tipoProcessamento = processamentosSelecao.toString().substituir("["," ").substituir("]"," ")
subTipoProcessamento = subProcessamentosSelecao.toString().substituir("["," ").substituir("]"," ")

// Percorrer de Folhas
camposFolha = "id, valorLiquido, totalDesconto, totalBruto, subTipoProcessamento, tipoProcessamento, matricula(id, grupoFuncional(descricao), organograma(id, descricao, configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), descricao, id), numero, descricao), funcionario(vinculoEmpregaticio(descricao), recebido(descricaoLotacaoFisicaOrigem), cargo(descricao))), codigoMatricula(numero, contrato)"
camposFolha += ",eventos(configuracaoEventoId, replicado, id, classificacaoEvento, codigoEvento, descricaoEvento, tipo, valorReferencia, valorCalculado, parametrosEvento(id))"

param = [selecaoAvancada: criterioSelecaoAvancada]

if(pHistorico.toString() == "SIM" && selecoesSelecao){ 
  param << [vigenciaHistoricaSelecao: competenciaLocalDate]
}

listaDadosFolhas = dadosFolha.buscaComEventos(campos: camposFolha, parametros: param, ordenacao: ordem, criterio: criterioFolha)
listaDadosFolhas.each{ folhas ->

  if(pHistorico.toString() == "SIM"){
    matriculas = histMatricula.getHistorico(folhas.matricula.id, competenciaLocalDate)
  }else{
    matriculas = folhas.matricula
  }
  
  if (listaOrganograma.contains(matriculas.organograma.id)) {
    quebraCampo = ''
    descricaoQuebra = ''
    if (quebra == 'grupoFuncional') {
      quebraCampo = matriculas.grupoFuncional.descricao
      descricaoQuebra = "Grupo funcional"
        
    } else if (quebra == 'organogramaNivel3') {
      quebraCampo = matriculas.organograma.numero + ' - ' + matriculas.organograma.descricao
      descricaoQuebra = "Estrutura organizacional"
      
    } else if (quebra == 'vinculoEmpregaticio') {
      quebraCampo = matriculas.funcionario.vinculoEmpregaticio.descricao
      descricaoQuebra = "Vinculo Empregatício"
    
    } else if (quebra == 'lotacaoFisica') {
      fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros:["matriculaId":matriculas.id]).each{ itemLotacao ->      	
        quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
      }
      descricaoQuebra = "Lotação Física Principal"
    
    } else if (quebra == 'cargo') {
      quebraCampo = matriculas.funcionario.cargo.descricao
      descricaoQuebra = "Cargo"
    
    } else if (quebra == 'secretaria') {
      quebraCampo = getDescricaoOrganograma(matriculas.organograma.id, true)
      descricaoQuebra = "Secretaria"
      if (!quebraCampo) {
        return
      }
    } else {
      quebraCampo = ""
      descricaoQuebra = ""
    }

    totalBruto = folhas.totalBruto
    totalDesconto = folhas.totalDesconto
    totalLiquido = folhas.valorLiquido
    
    i = 1
    numeroContradoMatricula = (folhas.codigoMatricula.numero.toString() + " / " + folhas.codigoMatricula.contrato.toString())
    
    listaNumeroContratoMatricula.each { numContrato ->
      if (numContrato == numeroContradoMatricula) {
        i = 0
        return;
      }
    }
    
    chaveMapaQuebra = [
      chave: quebraCampo
    ]
    
    if (agrupaQuebra[chaveMapaQuebra]) {
      agrupaQuebra[chaveMapaQuebra] << [
        tituloQuebra: quebraCampo,
        qtdFunc: agrupaQuebra[chaveMapaQuebra].qtdFunc += i
      ]
    } else {
      agrupaQuebra[chaveMapaQuebra] = [
        tituloQuebra: quebraCampo,
        qtdFunc: 1
      ]
    }
    
    //Parâmetro de Ordenação de Eventos
    ordenarEvento = "${parametros.ordem.selecionado}"
    if (ordenarEvento == 'codigo') {
      ordenacaoParametroEvento = "configuracao.codigo asc"
    } else if (ordenarEvento == 'nome') {
      ordenacaoParametroEvento = "configuracao.descricao asc"
    } else {
      ordenacaoParametroEvento = "configuracao.codigo asc"
    }
    
    // Percorrer de Eventos da Folha
    criterioEvento = ''
    if (eventosSelecao != null && eventosSelecao != '') {
      criterioEvento = Criterio.onde('configuracao.codigo').contidoEm(eventosSelecao, [delimitador: ''])
    }
    dadosEventosFolha = []
    folhas.eventos.sort{it.codigoEvento}.each{ eventoDaFolha -> 
      if (!listaEventos.contains(eventoDaFolha.configuracaoEventoId)) {
        return
      }
      
      if(pInformativo == 'NAO' && eventoDaFolha.tipo in ["INFORMATIVO_MENOS", "INFORMATIVO_MAIS"]){
        return
      }
      
      def gerarEventoSiope = true
      def contribuicaoPrevidenciariaReplicadaDeFeriasNaMensal = false
      filtroConfiguracaoEvento = "id = ${eventoDaFolha.parametrosEvento.id}"
      dadosConfiguracaoEvento = configuracaoEventos.findAll{ it.id == eventoDaFolha.parametrosEvento.id }        
       //fonteConfiguracaoEvento.busca(criterio: filtroConfiguracaoEvento, campos: "camposAdicionais(betha_siope_padrao(gerar_siope), betha_padrao(replica_ferias_na_mensal))")
      for (configuracaoEvento in dadosConfiguracaoEvento) {
        gerarEventoSiope = configuracaoEvento?.camposAdicionais?.betha_siope_padrao?.gerar_siope?.valor ?: false
        contribuicaoPrevidenciariaReplicadaDeFeriasNaMensal = configuracaoEvento?.camposAdicionais?.betha_padrao?.replica_ferias_na_mensal?.valor == "S" ? true : false
      }
      
      if (exibeEventoFerias.toString() == "NAO" && (eventoDaFolha.replicado && !contribuicaoPrevidenciariaReplicadaDeFeriasNaMensal)) {
        return
      }
      
      if (somenteEventosSiope.toString() == "SIM" && gerarEventoSiope.toString() == "false") {
        return
      }
      
      
      
      if (eventoDaFolha.classificacaoEvento == 'DESCDEP') { return }
      
      dadosEventosFolha << eventoDaFolha
    }
    
    if (dadosEventosFolha.size() > 0) {
      listaNumeroContratoMatricula << (folhas.codigoMatricula.numero.toString() + " / " + folhas.codigoMatricula.contrato.toString())
    } else {
      return;
    }
    
    dadosEventosFolha.each { evento ->
      chaveMapa = [
        chave: quebraCampo + "$evento.codigoEvento$evento.descricaoEvento$evento.tipo"
      ]
      
      if (agrupaProvDesc[chaveMapa]) {
        agrupaProvDesc[chaveMapa] << [
          tituloQuebra         : quebraCampo,
          eventoCodigo         : evento.codigoEvento,
          eventoDescricao      : evento.descricaoEvento,
          eventoTipo           : evento.tipo,
          eventoValorReferencia: agrupaProvDesc[chaveMapa].eventoValorReferencia + evento.valorReferencia,
          eventoValorCalculado : agrupaProvDesc[chaveMapa].eventoValorCalculado + evento.valorCalculado,
          quantidadeFuncionario: (agrupaProvDesc[chaveMapa].quantidadeFuncionario += i)
        ]
      } else {
        agrupaProvDesc[chaveMapa] = [
          tituloQuebra         : quebraCampo,
          eventoCodigo         : evento.codigoEvento,
          eventoDescricao      : evento.descricaoEvento,
          eventoTipo           : evento.tipo,
          eventoValorReferencia: evento.valorReferencia,
          eventoValorCalculado : evento.valorCalculado,
          quantidadeFuncionario: 1
        ]
      }
    }
  }
}
imprimir agrupaQuebra
agrupaQuebra.each { chaveQuebra, quebra ->
  eventosProventos = []
  eventosDescontos = []
  eventosReplica = []
  totalProventos = 0
  totalDescontos = 0
  totalEventosReplica = 0
  quantidadeFuncionarioListaProvento = 0
  quantidadeFuncionarioListaDesconto = 0
  quantidadeFuncionarioListaEventosReplica = 0
  
  agrupaProvDesc.each { chave, valor ->
    def contribuicaoPrevidenciariaReplicadaDeFeriasNaMensal = false
     
    contribuicaoPrevidenciariaReplicadaDeFeriasNaMensal = eventosReplicamFolhaNaMensal.contains(valor.eventoCodigo.toInteger())
    
    if (((valor.eventoTipo == 'VENCIMENTO') || (valor.eventoTipo == 'INFORMATIVO_MAIS')) && (quebra.tituloQuebra == valor.tituloQuebra) && !contribuicaoPrevidenciariaReplicadaDeFeriasNaMensal) {
      eventosProventos << [
        eventoCodigo         : valor.eventoCodigo,
        eventoDescricao      : valor.eventoDescricao,
        eventoTipo           : valor.eventoTipo,
        eventoValorReferencia: valor.eventoValorReferencia,
        eventoValorCalculado : valor.eventoValorCalculado,
        quantidadeFuncionario: valor.quantidadeFuncionario
      ]
      quantidadeFuncionarioListaProvento = Numeros.maximo(quantidadeFuncionarioListaProvento, valor.quantidadeFuncionario)
      if (valor.eventoTipo == 'VENCIMENTO') {
        totalProventos += valor.eventoValorCalculado
      }
    }    
    if (((valor.eventoTipo == 'DESCONTO') || (valor.eventoTipo == 'INFORMATIVO_MENOS')) && (quebra.tituloQuebra == valor.tituloQuebra) && !contribuicaoPrevidenciariaReplicadaDeFeriasNaMensal) {
      eventosDescontos << [
        eventoCodigo         : valor.eventoCodigo,
        eventoDescricao      : valor.eventoDescricao,
        eventoTipo           : valor.eventoTipo,
        eventoValorReferencia: valor.eventoValorReferencia,
        eventoValorCalculado : valor.eventoValorCalculado,
        quantidadeFuncionario: valor.quantidadeFuncionario
      ]
      quantidadeFuncionarioListaDesconto = Numeros.maximo(quantidadeFuncionarioListaDesconto, valor.quantidadeFuncionario)
      if (valor.eventoTipo == 'DESCONTO') {
        totalDescontos += valor.eventoValorCalculado
      }
    }
    if (contribuicaoPrevidenciariaReplicadaDeFeriasNaMensal && (quebra.tituloQuebra == valor.tituloQuebra)){
      eventosReplica << [
        eventoCodigo         : valor.eventoCodigo,
        eventoDescricao      : valor.eventoDescricao,
        eventoTipo           : valor.eventoTipo,
        eventoValorReferencia: valor.eventoValorReferencia,
        eventoValorCalculado : valor.eventoValorCalculado,
        quantidadeFuncionario: valor.quantidadeFuncionario
      ]
      quantidadeFuncionarioListaEventosReplica = Numeros.maximo(quantidadeFuncionarioListaEventosReplica, valor.quantidadeFuncionario)
      if (valor.eventoTipo == 'DESCONTO') {
        totalEventosReplica -= valor.eventoValorCalculado
      }
      if ((valor.eventoTipo == 'VENCIMENTO') || (valor.eventoTipo == 'INFORMATIVO_MAIS')) {
        totalEventosReplica += valor.eventoValorCalculado
      }
    }
  }
  
  quantidadeFuncionario = quantidadeFuncionarioListaDesconto + quantidadeFuncionarioListaProvento
  quantidadeFuncionarioGeral = contadorMatricula(listaNumeroContratoMatricula)
  
  // --- Ordenação de proventos ---
  eventosProventos = ordenacaoLista(eventosProventos)
  eventosDescontos = ordenacaoLista(eventosDescontos)
  eventosReplica = ordenacaoLista(eventosReplica)
  
  registro = [
    entidadeContabil          : entidadeContabil,
    competenciaInicial        : competenciaInicial.formatar("MM/yyyy"),
    competenciaFinal          : competenciaFinal.formatar("MM/yyyy"),
    tipoProcessamento         : tipoProcessamento.capitaliza,
    subTipoProcessamento      : subTipoProcessamento.capitaliza,
    totalBruto                : totalBruto,
    totalDesconto             : totalDesconto,
    totalLiquido              : totalLiquido,
    totalProventos            : totalProventos,
    totalDescontos            : totalDescontos,
    eventosProventos          : eventosProventos,
    eventosDescontos          : eventosDescontos,
    eventosReplica            : eventosReplica,
    totalEventosReplica       : totalEventosReplica,
    tituloQuebra              : quebra.tituloQuebra,    
    descricaoQuebra           : descricaoQuebra,
    quantidadeFuncionario     : quebra.qtdFunc,
    quantidadeFuncionarioGeral: quantidadeFuncionarioGeral
  ]
  fonte.inserirLinha(registro)
  //imprimir registro
}

//Funções
def getDescricaoOrganograma(long id, boolean nivelSecretaria = true, int nivelRetorno = 0) {
  def camposOrgangorama = "nivel, configuracao(niveis(nivelSecretaria, nivel, quantidadeDigitos, separador, descricao, id), id, descricao, emUso), numero, id, descricao, sigla"
  Object organograma = fonteOrganogramas.busca(campos: camposOrgangorama, criterio: "id = $id").find()
  int nivel = organograma.nivel
  int nivelBusca = nivelRetorno
  
  try {
    List niveisConfiguracao = organograma.configuracao.niveis
    
    if (nivelSecretaria) nivelBusca = niveisConfiguracao.find { no -> no.nivelSecretaria }.nivel
    
    int tamanhoOrganograma = organograma.numero.toString().length()
    
    int quantidadeDigitos = niveisConfiguracao.findAll { it.nivel <= nivelBusca }.sort {
      it.nivel
    }.sum(0, { o -> o.quantidadeDigitos })
    
    String mascara = niveisConfiguracao.findAll().sort {
      it.nivel
    }.collect { o -> "(\\w{${o.quantidadeDigitos}})" }.toString().replaceAll(/\[|\]|\,|\s*/, '')
    
    String numeroOrganogramaBusca = organograma.numero.take(quantidadeDigitos).toString().padRight(tamanhoOrganograma, '0')
    
    Object organogramaBusca = fonteOrganogramas.busca(campos: camposOrgangorama, criterio: "numero = '$numeroOrganogramaBusca'").find { o -> o.configuracao.id.equals(organograma.configuracao.id) }
    
    String formatado = ''
    organogramaBusca.numero.toString().replaceAll(mascara) { matcher ->
      matcher.eachWithIndex { entry, int i ->
        i > 0 ? formatado = formatado + (entry + getSeparador(niveisConfiguracao.find {
          it.nivel == 1
        }.separador, i == niveisConfiguracao.size())) : ''
      }
    };
      
      return formatado + " - " + organogramaBusca.descricao
  } catch (e) {
    return "Não foi possível formatar o organograma. Erro : $e"
  }
}

def getSeparador(sep, ultimoNivel = false) {
  if (ultimoNivel) return '';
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

def ordenacaoLista(lista) {
  lista = lista.stream()
  .sorted({ x, y -> Long.compare(x.eventoCodigo, y.eventoCodigo) })
  listaAux = []
  lista.each { listaOrdenado ->
    listaAux << listaOrdenado
  }
  return listaAux
}

def contadorMatricula(lista) {
  return lista.stream()
  .map({ numeroContrato -> numeroContrato })
  .distinct()
  .count()
}

// Retorno dos dados
retornar fonte
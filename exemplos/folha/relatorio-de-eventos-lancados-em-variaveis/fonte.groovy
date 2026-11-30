//Revisado em 23/03/2020 por André Brunelli : #FOL-15197

def UtilParam = importar('utilitario_parametro')

esquema = [
  codigoEvento        	: Esquema.caracter,
  descricaoEvento     	: Esquema.caracter,
  unidadeEvento       	: Esquema.caracter,
  tipoEvento          	: Esquema.caracter,
  desativadoEvento    	: Esquema.caracter,
  observacaoEvento    	: Esquema.caracter,
  observacaoLancamento	: Esquema.caracter,
  codigoMatricula    	: Esquema.caracter,
  nomeMatricula       	: Esquema.caracter,
  periodoMatricula    	: Esquema.caracter,
  valorMatricula      	: Esquema.numero,
  processamento       	: Esquema.caracter,
  subTipoProcessamento	: Esquema.caracter,
  dataInicial         	: Esquema.caracter,
  dataFinal           	: Esquema.caracter,
  imprimirObservacoes 	: Esquema.caracter,
  imprimirObsLancamento : Esquema.caracter, 
  quebraDescricao     	: Esquema.caracter
  
]

//Lista de fonte de dados utilizado para relatório.
fonte = Dados.dinamico.v2.novo(esquema)
fonteLancamentoEvento = Dados.folha.v2.lancamentoEvento;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteOrganogramas = Dados.pessoal.v2.organogramas;
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
//fonteLancamentoEvento = Dados.folha.v1.lancamentoEvento;

//Parâmetro
pDemitido = parametros.pDemitido.selecionado

// Parâmetro das datas
competenciaInicio = parametros.dataInicial.valor
competenciaFim = parametros.dataFinal.valor

dataInicio = UtilParam.retornaInicioFimMes(competenciaInicio).inicio
dataFinal = UtilParam.retornaInicioFimMes(competenciaFim).fim
// Final dos parâmetros da data

// Parâmetro de Processamentos
processamentosSelecao = parametros.processamento.selecionados.collect { it.toString() }

// Parâmetro de Sub Tipo de Processamentos
subProcessamentosSelecao = parametros.subTipoProcessamento.selecionados.collect { it.toString() }

// Parâmetro ordem
ordem = parametros.ordem.selecionado
ordemMatricula = parametros.ordemMatricula.selecionado
quebra = parametros.quebra.selecionado
// Final do parâmetro ordem

// Parâmetro Seleção Avançada
selecaoAvancada = parametros.selecaoAvancada.selecionados

// Parâmetro Matriculas
matriculas = parametros.matriculas.selecionados

// Parâmetro Evento
evento = parametros.evento.selecionados

if(selecaoAvancada){
  filtroSelecaoAvancada = "id in (${selecaoAvancada.join(', ')})"
} else {
  filtroSelecaoAvancada = ''
}

if(evento){
  filtroSelecaoEvento = "configuracao.codigo in (${evento.join(', ')})"
} else {
  filtroSelecaoEvento = ''
}

// Parâmetro imprimirObservacao
imprimirObservacoes = parametros.imprimirObservacoes.selecionado
imprimirObsLancamento = parametros.imprimirObsLancamento.selecionado

//MAPS E LISTS
listaIdMatricula = []

quebra = quebra.toString()
ordem = ordem.toString()
ordemMatricula = ordemMatricula.toString()
/*ordenacao = ""
quebra = quebra.toString()
if (quebra == "SECRETARIA"){ordenacao = "matricula.organograma.numero, ".toString()}
if (quebra == "organogramaNivel3"){ordenacao = "matricula.organograma.numero, ".toString()}

ordem = ordem.toString()
if (ordem == "CODIGO_EVENTO") {
ordenacao += "configuracao.codigo, configuracao.descricao, ".toString()
} else if (ordem == "DESCRICAO_EVENTO") {
ordenacao += "configuracao.descricao, configuracao.codigo,  ".toString()
}
ordemMatricula = ordemMatricula.toString()
if (ordemMatricula == "CODIGO_MATRICULA") {
ordenacao += "matricula.codigoMatricula.numero asc".toString()
} else if (ordemMatricula == "NOME_MATRICULA") {
ordenacao += "matricula.pessoa.nome asc".toString()
}*/

//FUNÇÕES
def formatarProcessamento(processamentoLista) {
  processamentoFormatado = ''
  def processamentoMap = [
    'MENSAL'                 : 'Mensal',
    'DECIMO_TERCEIRO_SALARIO': '13° Salário',
    'RESCISAO'               : 'Rescisão',
    'FERIAS'                 : 'Férias'
  ]
  processamentoLista.each { processamento ->
    processamentoFormatado = processamentoFormatado + (processamentoLista.size() > 1
                                                       ? ", " + processamentoMap[processamento]
                                                       : processamentoMap[processamento])
  }
  
  return processamentoFormatado
}

def formatarSubTipoProcessamento(subTipoProcessamentoLista) {
  def subTipoProcessamentoFormatado = ''
  def subTipoMap = [
    'ADIANTAMENTO': 'Adiantamento',
    'INTEGRAL'    : 'Integral',
    'COMPLEMENTAR': 'Complementar'
  ]
  
  subTipoProcessamentoLista.each { subTipProcessamento ->
    processamentoFormatado = processamentoFormatado + (subTipoProcessamentoLista.size() > 1
                                                       ? ", " + subTipoMap[subTipProcessamento]
                                                       : subTipoMap[subTipProcessamento])
  }
  
  return subTipoProcessamentoFormatado
}

// Retorna a descrição do Enum por dafault caso o valor seja vazio ou nulo
def formatarUnidadeEvento(item) {
  def mapDescricaoEnum = [
    'AUTOMATICO': 'Automático',
    'AVOS'      : 'Avos',
    'DIAS'      : 'Dias',
    'HORAS'     : 'Horas',
    'PERCENTUAL': 'Percentual',
    'QUANTIDADE': 'Quantidade',
    'VALOR'     : 'Valor'
  ]
  
  return mapDescricaoEnum[item] ? mapDescricaoEnum[item] : ' ';
}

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
  camposOrg = "configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso), id, descricao, numero, sigla, nivel"
  Object organograma = fonteOrganogramas.busca(/*campos: camposOrg,*/ criterio: "id = $id").find()
  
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
    
    Object organogramaBusca = fonteOrganogramas.busca(/*campos: "numero, descricao",*/ criterio: "numero = '$numeroOrganogramaBusca'").find { o -> o.configuracao.id.equals(organograma.configuracao.id) }
    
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

//CRITERIOS
dataInicioFormat = dataInicio.format("yyyy-MM-dd")
dataFinalFormat = dataFinal.format("yyyy-MM-dd")

criterioLancamento = "dataFinal >= $dataInicioFormat"

if(matriculas){
  criterioLancamento += " and matricula.id in (${matriculas.join(', ')})"
}
if(evento){
  criterioLancamento += " and configuracao.codigo in (${evento.join(', ')})"
}
if(processamentosSelecao){
  criterioLancamento += " and tipoProcessamento in ('${processamentosSelecao.join("', '")}')"
}
if(subProcessamentosSelecao){
  criterioLancamento += " and subTipoProcessamento in ('${subProcessamentosSelecao.join("', '")}')"
}
if(dataFinal){
  criterioLancamento += " and dataInicial <= $dataFinalFormat"
}

mapLancamentos = [:]
mapMatriculas = [:]
mapSituacaoAnterior = [:]
listTrabalhando = []
listDemitido = []
listMatriculas = []

competenciaLocalDate = dataFinal.format("yyyy-MM-dd'T'23:59:59")

camposLancamento = "configuracao(codigo, descricao, unidade, tipo, desabilitado, observacao), observacao, valor, matricula(id, codigoMatricula(numero, contrato), organograma(id, numero, descricao), pessoa(id, nome)), dataInicial, dataFinal, id"

for (lancamento in fonteLancamentoEvento.buscaLacamentoEvento(campos: camposLancamento, parametros: ["selecaoAvancada": filtroSelecaoAvancada], criterio: criterioLancamento/*, ordenacao: ordenacao.toString()*/)) {
  
  chave = lancamento.id
  descricaoEvento = (lancamento.configuracao.descricao).toString()
  unidadeEvento = lancamento.configuracao.unidade
  def valor = BigDecimal.valueOf(lancamento.valor)
  def quebraDescricao = ''
  if (quebra == "SECRETARIA") {
    quebraDescricao = getDescricaoOrganograma(lancamento.matricula.organograma.id, true )
    if (!quebraDescricao) {
      continue
    }
  }else if (quebra == "organogramaNivel3") {
    organogramaNum = lancamento.matricula.organograma.numero
    organogramaNum = organogramaNum.substring(0,2) + "." + organogramaNum.substring(2);
    
    quebraDescricao =  organogramaNum + " - " + lancamento.matricula.organograma.descricao
    
    if (!quebraDescricao) {
      continue
    }
  }else if (quebra == "localTrabalho") {
    quebraDescricao = '00 - Não definido'
    fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros: ["matriculaId": lancamento.matricula.id]).each { itemLotacao ->
      quebraDescricao = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
    }
  }else if (quebra == "cargo") {
    quebraDescricao = 'Não definido'
    fonteMatriculas.busca(criterio: "id = $lancamento.matricula.id", campos: "funcionario(cargo(descricao))").each{ itemMatriculas -> 
      quebraDescricao = itemMatriculas.funcionario.cargo.descricao
    }
  }
  
  
  listMatriculas << lancamento.matricula.id
  //imprimir lancamento.configuracao
  mapLancamentos[chave] = [
    codigoEvento: lancamento.configuracao.codigo,
    descricaoEvento: descricaoEvento,
    unidadeEvento: formatarUnidadeEvento(lancamento.configuracao.unidade),
    tipoEvento: lancamento.configuracao.tipo == 'VENCIMENTO' || lancamento.configuracao.tipo == 'INFORMATIVO_MAIS' ? 'P' : 'D',
    desativadoEvento: lancamento.configuracao.desabilitado ? 'Sim' : 'Não',
    observacaoEvento: lancamento.configuracao.observacao ? lancamento.configuracao.observacao : ' ',
    observacaoLancamento: lancamento.observacao?.replaceAll('\n', ' ')?: '',
    idMatricula: lancamento.matricula.id,
    codigoMatricula: lancamento.matricula.codigoMatricula.numero.toString() + " / " + lancamento.matricula.codigoMatricula.contrato.toString(),
    codigoMatriculaSorted: lancamento.matricula.codigoMatricula.numero,
    contratoSorted: lancamento.matricula.codigoMatricula.contrato,
    nomeSocial: getNomeSocial(lancamento.matricula.pessoa.id),
    nomeMatricula: nomeSocial ?: lancamento.matricula.pessoa.nome ? lancamento.matricula.pessoa.nome : ' ',
    periodoMatricula: lancamento.dataInicial.formatar('dd/MM/yyyy') + " a " + lancamento.dataFinal.formatar('dd/MM/yyyy'),
    valorMatricula: valor,
    processamento: formatarProcessamento(processamentosSelecao),
    subTipoProcessamento: formatarSubTipoProcessamento(subProcessamentosSelecao),
    dataInicial: dataInicio.formatar('dd/MM/yyyy'),
    dataFinal: dataFinal.formatar('dd/MM/yyyy'),
    imprimirObservacoes: imprimirObservacoes.toString(),
    imprimirObsLancamento: imprimirObsLancamento.toString(),
    quebraDescricao: quebraDescricao
  ]
  //imprimir mapLancamentos[chave]
}

if(pDemitido.toString() == 'NAO'){
  idMatriculas = listMatriculas.unique()

  camposHist = "origem(id), inicioVigencia, situacao, id" 
  
  mapHistorico = [:]
  
  idMatriculas.collate(50).each{ it ->
    
    def criterioHistorico = "(origem.id in (${it.join(', ')}) or id in (${it.join(', ')})) and inicioVigencia <= \"$competenciaLocalDate\""
    
    dadosHistoricoMatricula = fonteHistoricoMatricula.buscaHistoricoMatricula(criterio: criterioHistorico, campos: camposHist, ordenacao: "inicioVigencia desc").each{ itemHistoricos ->
      
      chave = itemHistoricos.origem.id ?: itemHistoricos.id
      
      if(!mapHistorico[chave]){
        mapHistorico[chave] = [itemHistoricos]
      }else{
        mapHistorico[chave] << itemHistoricos
      }
    }
  }

  mapLancamentos.each{ chave, valor ->
    
    chaveAux = valor.idMatricula
    
    mapHistorico[chaveAux].each{ item ->    
    
        if(item.inicioVigencia >= dataInicio){ //SITUAÇÕES DENTRO DO PERÍODO INDICADO
          
          if(!(["DEMITIDO", "CESSADO", "INATIVO"].contains(item.situacao))){
            listTrabalhando << chaveAux
          }else{
            if((item.inicioVigencia.ano > dataInicio.ano) || (item.inicioVigencia.ano == dataInicio.ano && item.inicioVigencia.mes > dataInicio.mes)){
              listTrabalhando << chaveAux
            }else{
              listDemitido << chaveAux
            }
          }
        }
        
        if(item.inicioVigencia < dataInicio){ //ULTIMA SITUAÇÃO ANTES DO PERÍODO INDICADO
          if(!mapSituacaoAnterior[chaveAux]){
            mapSituacaoAnterior[chaveAux] = item.situacao
          }
        }
      }
    
  }

  listTrabalhando = listTrabalhando.unique()
  listDemitido = listDemitido.unique()
  
  listAux = mapSituacaoAnterior.findAll{!(["DEMITIDO", "CESSADO", "INATIVO"].contains(it.value))}.keySet()
  listDemitido = listDemitido.minus(listTrabalhando)
  listTrabalhando.addAll(listAux.minus(listDemitido))
  listTrabalhando = listTrabalhando.unique()

  mapLancamentos = mapLancamentos.findAll{ listTrabalhando.contains(it.value.idMatricula) }
}


if(quebra && !ordem && !ordemMatricula){
  mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao')}
} else if(quebra && ordem && !ordemMatricula){
  if(ordem == "DESCRICAO_EVENTO"){
    mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao') ?: a.value.get('descricaoEvento') <=> b.value.get('descricaoEvento')}
  }else{
    mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao') ?: a.value.get('codigoEvento') <=> b.value.get('codigoEvento')}
  }
} else if(quebra && ordem && ordemMatricula){
  if(ordem == "DESCRICAO_EVENTO"){
    if(ordemMatricula == "NOME_MATRICULA"){
      mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao') ?: a.value.get('descricaoEvento') <=> b.value.get('descricaoEvento') ?: a.value.get('nomeMatricula') <=> b.value.get('nomeMatricula')}
    }else{
      mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao') ?: a.value.get('descricaoEvento') <=> b.value.get('descricaoEvento') ?: a.value.get('codigoMatriculaSorted') <=> b.value.get('codigoMatriculaSorted')}
    }
  }else{
    if(ordemMatricula == "NOME_MATRICULA"){
      mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao') ?: a.value.get('codigoEvento') <=> b.value.get('codigoEvento') ?: a.value.get('nomeMatricula') <=> b.value.get('nomeMatricula')}
    }else{
      mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao') ?: a.value.get('codigoEvento') <=> b.value.get('codigoEvento') ?: a.value.get('codigoMatriculaSorted') <=> b.value.get('codigoMatriculaSorted')}
    }
  }
} else if(quebra && !ordem && ordemMatricula){
  if(ordemMatricula == "NOME_MATRICULA"){
    mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao') ?: a.value.get('nomeMatricula') <=> b.value.get('nomeMatricula')}
  }else{
    mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao') ?: a.value.get('codigoMatriculaSorted') <=> b.value.get('codigoMatriculaSorted')}
  }
} else if(!quebra && ordem && ordemMatricula){
  
  if(ordem == "DESCRICAO_EVENTO"){
    if(ordemMatricula == "NOME_MATRICULA"){
      mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('descricaoEvento') <=> b.value.get('descricaoEvento') ?: a.value.get('nomeMatricula') <=> b.value.get('nomeMatricula')}
    }else{
      mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('descricaoEvento') <=> b.value.get('descricaoEvento') ?: a.value.get('codigoMatriculaSorted') <=> b.value.get('codigoMatriculaSorted')}
    }
  }else{
    if(ordemMatricula == "NOME_MATRICULA"){
      mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('codigoEvento') <=> b.value.get('codigoEvento') ?: a.value.get('nomeMatricula') <=> b.value.get('nomeMatricula')}
    }else{
      mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('codigoEvento') <=> b.value.get('codigoEvento') ?: a.value.get('codigoMatriculaSorted') <=> b.value.get('codigoMatriculaSorted')}
    }
  }
} else if(!quebra && !ordem && ordemMatricula){
  if(ordemMatricula == "NOME_MATRICULA"){
    mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('nomeMatricula') <=> b.value.get('nomeMatricula')}
  }else{
    mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('codigoMatriculaSorted') <=> b.value.get('codigoMatriculaSorted')}
  }
} else if(!quebra && ordem && !ordemMatricula){
  if(ordem == "DESCRICAO_EVENTO"){
    mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('descricaoEvento') <=> b.value.get('descricaoEvento')}
  }else{
    mapLancamentos = mapLancamentos.sort{a, b -> a.value.get('codigoEvento') <=> b.value.get('codigoEvento')}
  }
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

mapLancamentos.each{ chave, valor ->
  fonte.inserirLinha(valor)
}

retornar fonte
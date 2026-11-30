//ESQUEMA
esquema = [
  tipoProcessamento: Esquema.caracter,
  subTipoProcessamento: Esquema.caracter,
  idMatricula: Esquema.caracter,
  pessoa: Esquema.caracter,
  codigoMatricula: Esquema.caracter,
  contratoMatricula: Esquema.caracter,
  competencia1: Esquema.caracter,
  competencia2: Esquema.caracter,
  codigoEvento: Esquema.caracter,
  descricaoEvento: Esquema.caracter,
  referencia: Esquema.numero,
  tipo: Esquema.caracter,
  valorLiquido1: Esquema.numero,
  valorLiquido2: Esquema.numero,
  pQuebra: Esquema.caracter,
  variacaoPercentual: Esquema.numero,
  totalVariacao: Esquema.numero
]

//FONTES
fonte = Dados.dinamico.v2.novo(esquema)
fonteRemuneracoes = Dados.folha.v2.remuneracoes;

//PARÂMETROS
pQuebraMatricula = parametros?.pQuebraMatricula?.selecionado?: 'NAO'
pSepararPorTipo = parametros?.pSepararPorTipo?.selecionado?: 'NAO'
pInformativo = parametros?.pInformativo?.selecionado
pCompetencia1 = parametros?.pCompetencia1?.valor
pCompetencia2 = parametros?.pCompetencia2?.valor
pMatricula = parametros?.pMatricula?.selecionados
pQuebraTipo = parametros?.pQuebraTipo?.selecionado?: 'NAO'
filtroSelecaoAvancada = ''
pSelecao = parametros?.pSelecao?.selecionados

// Parâmetro de Processamentos
pProcessamentos = parametros?.processamentos?.selecionados?.join("','")

// Parâmetro de Sub Tipo de Processamentos
pSubProcessamentosSelecao = parametros?.subTipoProcessamento?.selecionados?.join("','")

criterioRemuneracao = "competencia in ('$pCompetencia1', '$pCompetencia2') and tipoProcessamento in ('${pProcessamentos}') and subTipoProcessamento in ('${pSubProcessamentosSelecao}')"

if(pMatricula){
  criterioRemuneracao += " and matricula.id in (${pMatricula.join(', ')})"
}

if(pSelecao) {
  pSelecao = pSelecao.join(', ')
  filtroSelecaoAvancada = "id in ($pSelecao)"
}

//MAPS
mapCompetencia = [:]
mapVariacaoTotal = [:]

//imprimir "criterioRemuneracao: " + criterioRemuneracao

dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: criterioRemuneracao, campos: "totalBruto, totalDesconto, valorLiquido, competencia, tipoProcessamento, subTipoProcessamento, matricula(id, codigoMatricula(contrato, numero, digitoVerificador), pessoa(nome)), eventos(id, tipo, valorReferencia, valorCalculado, codigoEvento, descricaoEvento, replicado)", parametros:["selecaoAvancada": filtroSelecaoAvancada]).each{ itemRemuneracoes ->
  
  //imprimir "itemRemuneracoes: " + itemRemuneracoes
  
  for(evento in itemRemuneracoes.eventos){
    
    if(pInformativo.toString() == 'NAO'){
      if(evento.tipo == "INFORMATIVO_MENOS" || evento.tipo == "INFORMATIVO_MAIS"){
        continue
      }
    }
    
    if(pQuebraMatricula.toString() == 'SIM'){
      pQuebra = itemRemuneracoes.matricula.id
    }else{
      pQuebra = evento.codigoEvento
    }
    
    chaveVariacao = [
      codigoEvento: evento.codigoEvento,
      tipoProcessamento: itemRemuneracoes.tipoProcessamento,
      subTipoProcessamento: itemRemuneracoes.subTipoProcessamento
    ]
    
    if(!mapVariacaoTotal[chaveVariacao]){
      if(itemRemuneracoes.competencia == pCompetencia1){
        mapVariacaoTotal[chaveVariacao] = [
          totalEvento1: evento.valorCalculado,
          totalEvento2: 0
        ]
      }else{
        mapVariacaoTotal[chaveVariacao] = [
          totalEvento2: evento.valorCalculado,
          totalEvento1: 0
        ]
      }
    }else{
      if(itemRemuneracoes.competencia == pCompetencia1){
        mapVariacaoTotal[chaveVariacao]['totalEvento1'] += evento.valorCalculado
      }else{
        mapVariacaoTotal[chaveVariacao]['totalEvento2'] += evento.valorCalculado
      }
    }
    
    chave = [
      codigoEvento: evento.codigoEvento,
      matricula: itemRemuneracoes.matricula.id,
      tipoProcessamento: itemRemuneracoes.tipoProcessamento,
      subTipoProcessamento: itemRemuneracoes.subTipoProcessamento
    ]
    
    tipoEvento = trataTipoEvento(evento.tipo.toString())
    
    if(!mapCompetencia[chave]){
      mapCompetencia[chave] = [
        tipoProcessamento: itemRemuneracoes.$tipoProcessamento.descricao,
        subTipoProcessamento: itemRemuneracoes.$subTipoProcessamento.descricao,
        idMatricula: itemRemuneracoes.matricula.id,
        pessoa: itemRemuneracoes.matricula.pessoa.nome,
        codigoMatricula: itemRemuneracoes.matricula.codigoMatricula.numero,
        contratoMatricula: itemRemuneracoes.matricula.codigoMatricula.contrato,
        codigoEvento: evento.codigoEvento,
        descricaoEvento: evento.descricaoEvento,
        referencia: evento.valorReferencia,
        tipo: tipoEvento,
        valorLiquido1: 0,
        valorLiquido2: 0,
        pQuebra: pQuebra,
      ]
    }
    
    if(itemRemuneracoes.competencia == pCompetencia1){
      mapCompetencia[chave]['valorLiquido1'] = evento.valorCalculado
      mapCompetencia[chave]['competencia1'] = pCompetencia1.toString()
      
    }else{
      mapCompetencia[chave]['valorLiquido2'] = evento.valorCalculado
      mapCompetencia[chave]['competencia2'] = pCompetencia2.toString()
    }
  }
}

if(pQuebraMatricula.toString() == 'SIM'){
  if(pSepararPorTipo.toString() == 'SIM'){
    mapCompetencia = mapCompetencia.sort{a, b -> a.value.get('codigoMatricula') <=> b.value.get('codigoMatricula') ?: a.value.get('contratoMatricula') <=> b.value.get('contratoMatricula') ?: a.value.get('tipoProcessamento') <=> b.value.get('tipoProcessamento') ?: a.value.get('subTipoProcessamento') <=> b.value.get('subTipoProcessamento') ?: a.value.get('tipo') <=> b.value.get('tipo') ?: a.value.get('codigoEvento') <=> b.value.get('codigoEvento')}
  } else {
    mapCompetencia = mapCompetencia.sort{a, b -> a.value.get('codigoMatricula') <=> b.value.get('codigoMatricula') ?: a.value.get('contratoMatricula') <=> b.value.get('contratoMatricula') ?: a.value.get('tipoProcessamento') <=> b.value.get('tipoProcessamento') ?: a.value.get('subTipoProcessamento') <=> b.value.get('subTipoProcessamento') ?: a.value.get('codigoEvento') <=> b.value.get('codigoEvento')}
  }
} else if(pSepararPorTipo.toString() == 'SIM'){
  mapCompetencia = mapCompetencia.sort{a, b -> a.value.get('tipoProcessamento') <=> b.value.get('tipoProcessamento') ?: a.value.get('subTipoProcessamento') <=> b.value.get('subTipoProcessamento') ?: a.value.get('tipo') <=> b.value.get('tipo') ?: a.value.get('codigoEvento') <=> b.value.get('codigoEvento')}
}  else {
  mapCompetencia = mapCompetencia.sort{a, b -> a.value.get('tipoProcessamento') <=> b.value.get('tipoProcessamento') ?: a.value.get('subTipoProcessamento') <=> b.value.get('subTipoProcessamento') ?: a.value.get('codigoEvento') <=> b.value.get('codigoEvento')}
}

mapCompetencia.each { chave, valor ->
  
  def totalVariacao = 0.0
  def chaveBuscaTotal = [
    codigoEvento: chave.codigoEvento,
    tipoProcessamento: chave.tipoProcessamento,
    subTipoProcessamento: chave.subTipoProcessamento
  ]
  
  def totaisGlobais = mapVariacaoTotal[chaveBuscaTotal]
  
  if(totaisGlobais) {
    if (totaisGlobais.totalEvento1 != 0) {
      totalVariacao = ((totaisGlobais.totalEvento2 - totaisGlobais.totalEvento1) / totaisGlobais.totalEvento1) * 100
    } else if (totaisGlobais.totalEvento2 > 0) {
      totalVariacao = 100.0 // Regra: V1 = 0 e V2 Positivo = 100%
    } else if (totaisGlobais.totalEvento2 < 0) {
      totalVariacao = -100.0 // Regra: V1 = 0 e V2 Negativo = -100%
    }
  }
  
  def varPerc = 0.0
  if (valor.valorLiquido1 != 0) {
    varPerc = ((valor.valorLiquido2 - valor.valorLiquido1) / valor.valorLiquido1) * 100
  } else if (valor.valorLiquido2 > 0) {
    varPerc = 100.0 // Regra: V1 = 0 e V2 Positivo = 100%
  } else if (valor.valorLiquido2 < 0) {
    varPerc = -100.0 // Regra: V1 = 0 e V2 Negativo = -100%
  }
  
  fonte.inserirLinha(        
    tipoProcessamento: valor.tipoProcessamento,
    subTipoProcessamento: valor.subTipoProcessamento,
    idMatricula: valor.idMatricula,
    pessoa: valor.pessoa,
    codigoMatricula: valor.codigoMatricula,
    contratoMatricula: valor.contratoMatricula,
    competencia1: valor.competencia1,
    competencia2: valor.competencia2,
    codigoEvento: valor.codigoEvento,
    descricaoEvento: valor.descricaoEvento,
    referencia: valor.referencia,
    tipo: valor.tipo,
    valorLiquido1: valor.valorLiquido1,
    valorLiquido2: valor.valorLiquido2,
    pQuebra: valor.pQuebra,
    variacaoPercentual: varPerc != null ? varPerc : 0.0,
    totalVariacao: totalVariacao != null ? totalVariacao : 0.0,
  )
}

retornar fonte

// ------------------ FUNÇÕES ESPECIFICAS ------------------ //

def tipoProcessamento(tipo) {
  tipoProcessamento = [
    ADIANTAMENTO : 'Adiantamento',
    INTEGRAL : 'Integral',
    COMPLEMENTAR : 'Complementar'
  ]
  return tipoProcessamento[tipo] ? tipoProcessamento[tipo] : ''
}

def subTipoProcessamento(subtipo) {
  subTipoProcessamento = [
    PAGAMENTO_ANTERIOR: 'Pagamentos anteriores',
    FERIAS      : 'Férias',
    RESCISAO   : 'Rescisão',
    DECIMO_TERCEIRO_SALARIO     : '13° Salário',
    MENSAL   : 'Mensal'
  ]
  return subTipoProcessamento[subtipo] ? subTipoProcessamento[subtipo] : ''
}

def trataTipoEvento(tipoEvento) {
  trataTipoEvento = [
    "INFORMATIVO_MENOS": "Desconto (-)",
    "INFORMATIVO_MAIS"     : "Vencimento (+)",
    "DESCONTO"  : "Desconto",
    "VENCIMENTO"     : "Vencimento"
  ]
  return trataTipoEvento[tipoEvento] ? trataTipoEvento[tipoEvento] : ''
}


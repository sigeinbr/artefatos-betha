//ESQUEMA
esquema = [
  codigo: Esquema.inteiro,
  descricao: Esquema.caracter,
  imovel: Esquema.caracter,
  solicitante: Esquema.caracter,
  proprietario: Esquema.caracter,
  dataInicio: Esquema.caracter,
  dataFim: Esquema.caracter,
  situacao: Esquema.caracter,
  
  alvara: Esquema.objeto([
    numero: Esquema.caracter,
    ano: Esquema.caracter,
    validade: Esquema.caracter
  ]),
  
  habitese: Esquema.objeto([
    numero: Esquema.caracter,
    ano: Esquema.caracter
  ]),
  
  lancamentos: Esquema.objeto([
    credito: Esquema.caracter,
    valor: Esquema.numero,
    situacao: Esquema.caracter
  ]),
  
]

//FONTES
fonte = Dados.dinamico.v2.novo(esquema)
fonteObras = Dados.tributos.v2.obras;
fonteHabitese = Dados.tributos.v2.obra.habitese;
fonteEmissaoAlvara = Dados.tributos.v2.emissaoAlvara;
fonteDebitos = Dados.tributos.v2.debitos;
fonteDividas = Dados.tributos.v2.dividas;

//PARAMETROS
pImovel = parametros.pImovel.selecionados
pCodigoObra = parametros.pCodigoObra.selecionados
pDataInicio = parametros.pDataInicio?.valor?.format("yyyy-MM-dd")
pDataFim = parametros.pDataFim?.valor?.format("yyyy-MM-dd")
pSolicitante = parametros.pSolicitante.selecionado
pProprietario = parametros?.pProprietario?.selecionado?.toString()
pAlvara = parametros.pAlvara.selecionado.toString()
pHabitese = parametros.pHabitese.selecionado.toString()

//MAPS E LISTS
mapObra = [:]
listAlvara = []
listHabitese = []
listLancamentos = []

//FUNÇÕES
def getSituacaoObra(sit){
  
  situacao = ''
  
  switch(sit){
    case 'EM_ANDAMENTO': situacao = 'Em andamento';break;
    case 'CONCLUIDA': situacao = 'Concluída';break;
    case 'DEFERIDA': situacao = 'Deferida';break;
    case 'CONCLUIDA_PARCIALMENTE': situacao = 'Concluída parcialmente';break;
    case 'NAO_ANALISADA': situacao = 'Não analisada';break;
    case 'EM_ANALISE': situacao = 'Em análise';break;
  }
  
  return situacao
}

//CRITERIOS
criterioObra = ''

if(pImovel){
  if(criterioObra == ''){
    criterioObra = "imovel.id in (${pImovel.join(', ')})"
  }else{
    criterioObra += " and imovel.id in (${pImovel.join(', ')})"
  }
}
if(pCodigoObra){
  if(criterioObra == ''){
    criterioObra = "id in (${pCodigoObra.join(', ')})"
  }else{
    criterioObra += " and id in (${pCodigoObra.join(', ')})"
  }
}
if(pDataInicio){
  if(criterioObra == ''){
    criterioObra = "dataEntrada >= $pDataInicio"
  }else{
    criterioObra += " and dataEntrada >= $pDataInicio"
  }
}
if(pDataFim){
  if(criterioObra == ''){
    criterioObra = "dataLiberacao <= $pDataFim"
  }else{
    criterioObra += " and dataLiberacao <= $pDataFim"
  }
}
if(pSolicitante){
  if(criterioObra == ''){
    criterioObra = "solicitante.id = $pSolicitante"
  }else{
    criterioObra += " and solicitante.id = $pSolicitante"
  }
}
/*if(pProprietario){
if(criterioObra == ''){
criterioObra = "responsavel.id = $pProprietario"
}else{
criterioObra += " and responsavel.id = $pProprietario"
}
}*/


dadosObras = fonteObras.busca(criterio: criterioObra, campos: "id, descricao, codigo, imovel(responsavel(id, nome)), solicitante(nome), dataEntrada, dataLiberacao, situacao").each{ itemObras ->
  
  if(pProprietario){
    if(!pProprietario.equals(itemObras.imovel.responsavel.id.toString())){
      return
    }
  }
  
  chave = itemObras.id
  
  mapObra[chave] = [
    codigo: itemObras.codigo,
    descricao: itemObras.descricao,
    imovel: itemObras.imovel.codigo,
    solicitante: itemObras.solicitante.nome,
    proprietario: itemObras.imovel.responsavel.nome,
    dataInicio: itemObras.dataEntrada.format("dd/MM/yyyy"),
    dataFim: itemObras.dataLiberacao.format("dd/MM/yyyy"),
    situacao: getSituacaoObra(itemObras.situacao),
    alvara: [],
    habitese: [],
    lancamentos: []
  ]
}

mapObra.keySet().each{ idObra ->
  
  //criterioAlvara = "obra.id in (${idObra.join(', ')})"
  criterioAlvara = "situacaoAlvara != 'CANCELADO'"
  
  dadosEmissaoAlvara = fonteEmissaoAlvara.busca(criterio: criterioAlvara, campos: "ano, situacaoAlvara, nroDocumento, tipoAlvara, dtValidade, dtEmissao, informacoesComplementares, obra(id)",parametros:["idObra":idObra]).each { itemAlvara ->
    
    chave = itemAlvara.obra.id
    
    listAlvara = [
      numero: itemAlvara.nroDocumento,
      ano: itemAlvara.ano,
      validade: itemAlvara.dtValidade.format("dd/MM/yyyy")
    ]
    mapObra[chave]['alvara'] << listAlvara
  } 
  
  //criterioHabitese = "idObra in (${idObra.join(', ')})"
  criterioHabitese = "situacaoHabitese != 'CANCELADO'"
  
  dadosHabitese = fonteHabitese.busca(criterio: criterioHabitese, campos: "ano, nroDocumento, tipo, dtEmissao, metragem, restricao, idModelo, situacaoHabitese, idObra, restricaoObservacao",parametros:["idObra":idObra]).each { itemHabitese ->
    
    chave = itemHabitese.idObra
    
    listHabitese = [
      numero: itemHabitese.nroDocumento,
      ano: itemHabitese.ano,
    ]
    mapObra[chave]['habitese'] << listHabitese
  }
  
  //criterioDebitos = "idObra in (${idObra.join(', ')})"
  criterioDebitos = "idObra = $idObra and debito.tipoCadastro = 'PROJETOS'"
  
  dadosDebitos = fonteDebitos.busca(criterio: criterioDebitos).each { itemDebitos ->
    
    chave = itemDebitos.idObra
    
    listLancamentos = [
      credito: itemDebitos.descricaoCredito,
      valor: itemDebitos.vlLancado,
      situacao: itemDebitos.situacao.descricao
    ]
    mapObra[chave]['lancamentos'] << listLancamentos
  }
  
  criterioDividas = "idObra = $idObra and tipoReferente = 'PROJETOS'"
  
  dadosDividas = fonteDividas.busca(criterio: criterioDividas).each { itemDividas ->
    
    chave = itemDividas.idObra
    
    listLancamentos = [
      credito: itemDividas.creditoTributario.descricao,
      valor: itemDividas.valorTributoInscrito,
      situacao: itemDividas.situacaoDivida.descricao
    ]
    mapObra[chave]['lancamentos'] << listLancamentos
    
  }
  
}

mapObra = mapObra.sort{a, b -> a.value.get("codigo") <=> b.value.get("codigo")}


mapObra.each{ chave, valor ->
  
  if(pAlvara == 'SIM'){
    if(!valor.alvara){
      return
    }
  }
  if(pAlvara == 'NAO'){
    if(valor.alvara){
      return
    }
  }
  if(pHabitese == 'SIM'){
    if(!valor.habitese){
      return
    }
  }
  if(pHabitese == 'NAO'){
    if(valor.habitese){
      return
    }
  }
  
  fonte.inserirLinha(
    codigo: valor.codigo,
    descricao: valor.descricao,
    imovel: valor.imovel,
    solicitante: valor.solicitante,
    proprietario: valor.proprietario,
    dataInicio: valor.dataInicio,
    dataFim: valor.dataFim,
    situacao: valor.situacao,
    alvara: valor.alvara,
    habitese: valor.habitese,
    lancamentos: valor.lancamentos
  )
}

retornar fonte
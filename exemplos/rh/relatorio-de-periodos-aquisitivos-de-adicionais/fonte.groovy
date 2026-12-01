esquema = [
  matriculaId: Esquema.caracter,
  nome: Esquema.caracter,
  codigo: Esquema.caracter,
  cargo: Esquema.caracter,
  
  listaPeriodos: Esquema.objeto([
    dataInicial: Esquema.caracter,
    dataFinal: Esquema.caracter,
    situacao: Esquema.caracter,
    direito: Esquema.numero,
    suspensos: Esquema.numero,
    qtdDias: Esquema.caracter,
    tipo: Esquema.caracter,
    composicao: Esquema.lista(Esquema.objeto([
      dataFim         		  : Esquema.caracter,
      dataInicio       		  : Esquema.caracter,
      origem : Esquema.caracter,
      quantidade: Esquema.inteiro,
    ])),  
  ])
  
]

fonte = Dados.dinamico.v2.novo(esquema)

fontePeriodoAquisitivoAdicional = Dados.rh.v1.periodoAquisitivoAdicional;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;


pMatriculas = parametros.pMatriculas.selecionados
pTipo = parametros.pTipo.selecionados
pSelecao = parametros.pSelecao.selecionados
pSituacao = parametros.pSituacao.selecionados
pDemonstrarComposicao = parametros?.pDemonstrarComposicao?.selecionado?: 'NAO'

fSelecao = ""
if (pSelecao) {
  fSelecao = "id in (${pSelecao.join(', ')})"
}

imprimir fSelecao

filtroPeriodos = ""
if(pMatriculas){
  filtroPeriodos += "matricula.id in (${pMatriculas.join(', ')})"
}
if(pTipo){
  verificaFiltro()
  filtroPeriodos += "configuracaoAdicional.id in (${pTipo.join(', ')})"
}
if(pSituacao){
  verificaFiltro()
  filtroPeriodos += "situacao in ('${pSituacao.join("', '")}')"
}

imprimir "Critério: $filtroPeriodos"

mapaPeriodos = [:]

fontePeriodoAquisitivoAdicional.busca(criterio: filtroPeriodos, campos: "direito, cancelados, suspensos, situacao, dataInicial, dataFinal, id, configuracaoAdicional(descricao, classificacaoAdicional), matricula(id), composicoes(quantidade, dataFim, dataInicio, origem, id)", ordenacao: "dataInicial desc", parametros: [selecaoAvancada: fSelecao]).each{ itemPeriodoAquisitivoAdicional ->
  
  imprimir itemPeriodoAquisitivoAdicional
  matriculaId = itemPeriodoAquisitivoAdicional.matricula.id
  
  dataInicial = itemPeriodoAquisitivoAdicional.dataInicial.format("dd/MM/yyyy")
  
  if(itemPeriodoAquisitivoAdicional.situacao != "EM_ANDAMENTO"){
    dataFinal = itemPeriodoAquisitivoAdicional.dataFinal.format("dd/MM/yyyy")
    qtdDias = Datas.diferencaDias(itemPeriodoAquisitivoAdicional.dataInicial, itemPeriodoAquisitivoAdicional.dataFinal)
  }else{
    dataFinal = ""
    qtdDias = ""
  }
  composicao = []
  if(pDemonstrarComposicao.toString() == 'SIM'){
    itemPeriodoAquisitivoAdicional.composicoes.each{ it ->
      composicao << [
        dataFim: it.dataFim.format("dd/MM/yyyy"),
        dataInicio: it.dataInicio.format("dd/MM/yyyy"),
        origem: it.$origem.descricao,
        quantidade: it.quantidade
      ]
    }
  }
  periodos = [
    dataInicial: dataInicial,
    dataFinal: dataFinal,
    situacao: getSituacao(itemPeriodoAquisitivoAdicional.situacao),
    direito: itemPeriodoAquisitivoAdicional.direito,
    suspensos: itemPeriodoAquisitivoAdicional.suspensos,
    qtdDias: qtdDias, 
    tipo: getTipo(itemPeriodoAquisitivoAdicional.configuracaoAdicional.classificacaoAdicional),
    composicao: composicao
  ]
  
  if(!mapaPeriodos[matriculaId]){
    mapaPeriodos[matriculaId] = [listaPeriodos: [periodos]]
  }else{
    mapaPeriodos[matriculaId]["listaPeriodos"] << periodos
  }
}


mapaPeriodos.keySet().collate(100).each{ listId ->
  dadosMatriculas = fonteMatriculas.busca(criterio: "id in (${listId.join(', ')})",campos: "id, pessoa(nome, id), funcionario(cargo(descricao)), codigoMatricula(numero, contrato)").each{ itemMatriculas ->
    //imprimir itemMatriculas
    mapaPeriodos[itemMatriculas.id] << [
      matriculaId: itemMatriculas.id,
      nome: getNomeSocial(itemMatriculas.pessoa.id)?:itemMatriculas.pessoa.nome, 
      codigo: itemMatriculas.codigoMatricula.numero + "/" + itemMatriculas.codigoMatricula.contrato,
      cargo: itemMatriculas.funcionario.cargo.descricao
    ]
  }
}

mapaPeriodos = mapaPeriodos.sort{a, b -> a.value.get("nome") <=> b.value.get("nome")}

mapaPeriodos.each{ chave, valor ->
  imprimir valor
  fonte.inserirLinha(valor)
}


def getSituacao(pSituacao){
  switch(pSituacao){
    case "EM_ANDAMENTO": 
    return "Em andamento";
    break;
    case "QUITADO": 
    return "Quitado";
    break;
    case "CANCELADO": 
    return "Cancelado";
    break;
    case "ADQUIRIDO": 
    return "Adquirido";
    break;
    case"ANULADO": 
    return "Anulado em rescisão";
    break;
    default :
    return "";
  }
}

def getTipo(pTIpo){
  switch(pTIpo){  
    case "ANUENIO":    
    return "Anuênio";
    break;
    case "BIENIO": 
    return "Biênio";
    break;
    case "TRIENIO": 
    return "Triênio";
    break;
    case "QUADRIENIO": 
    return "Quadriênio";
    break;
    case "QUINQUENIO": 
    return "Quinquênio";   
    default :
    return "";
  }
}

def verificaFiltro(){
  if(!!filtroPeriodos){
    filtroPeriodos += " and "
  }
}


retornar fonte

def getNomeSocial(idPessoa){
    nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}
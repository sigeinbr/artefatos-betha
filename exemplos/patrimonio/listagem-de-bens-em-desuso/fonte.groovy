esquema = [
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,  
  numero: Esquema.caracter,
  descricao: Esquema.caracter,
  placa: Esquema.caracter,
  dataAquisicao: Esquema.caracter,    
  comprovante: Esquema.caracter,  
  conservacao: Esquema.caracter,
  valorAquisicao: Esquema.numero, 
  valorAtual: Esquema.numero,
  vidaUtil: Esquema.caracter,  
  dataDesuso: Esquema.caracter,
]

//Parametros
pEntidade = parametros.pEntidade.selecionado
pDataInicialAux = parametros?.pDataInicial?.valor?.format("yyyy-MM-dd")
pDataFinalAux = parametros?.pDataFinal?.valor?.format("yyyy-MM-dd")
pDataFinal = parametros?.pDataFinal?.valor?.format("yyyy-MM-dd") + " 23:59:59"
pPlaca = parametros.pPlaca.selecionados
pGrupo = parametros.pGrupo.selecionados
pEspecie = parametros.pEspecie.selecionados
pResponsavel = parametros.pResponsavel.selecionados
pLocalizacao = parametros.pLocalizacao.selecionados
pDescricao = parametros.pDescricao.selecionados

//Fontes
fonte = Dados.dinamico.v2.novo(esquema)
fonteHistSituacoes = Dados.patrimonio.v1.bens.historicosituacoes;
fonteBens = Dados.patrimonio.v1.bens;
fonteEntidades = Dados.patrimonio.v1.entidades;

camposHistSituacoes = "bem(id, descricao, numeroRegistro, descricao), situacao, dhHistorico, id"
camposEntidades = "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio"
camposBens = "numeroPlaca, numeroRegistro, descricao, dataAquisicao, tipoComprovante(tipo), numeroComprovante, bemValores(vlAquisicao, vlLiquidoContabil, anosVidaUtil), estadoConservacao(descricao)"
criterioBens = "entidade.id = $pEntidade"
criterioHistSituacoes = ""
criterioEntidades = "id = $contextoExecucao.idEntidade"

listaIdsBens = []
listaHist = []
mapIdsBens = [:]
mapDhHistorico = [:]
registro = []
registroDesuso = []
listDesuso = [-1]
mapHistorico = [:]

dadosEntidades = fonteEntidades.busca(campos: camposEntidades, criterio: criterioEntidades).each{item ->
  registroEntidade = [
    entidade_cnpj: formataCpfCnpj(item.cnpj),
    entidade_bairro: item?.bairro?:"",
    entidade_endereco: item?.endereco?:"",
    entidade_cep: formataCep(item.cep),
    entidade_numero: item?.numero?:"",
    entidade_telefone: formatarTelefone(item.telefone),
    entidade_email: item?.email?:null,
    entidade_site: item?.site?:"",
    entidade_nomeEstado: item?.nomeEstado?:"",
    entidade_nomeMunicipio: item?.nomeMunicipio?:"",
  ]
}

if(pPlaca){
  criterioBens += " and numeroPlaca in ('${pPlaca.join("', '")}')"
}
if(pGrupo){
  criterioBens += " and grupoBem.id in (${pGrupo.join(', ')})"
}
if(pEspecie){
  criterioBens += " and especieBem.id in (${pEspecie.join(', ')})"
}
if(pResponsavel){
  criterioBens += " and responsavel.id in (${pResponsavel.join(', ')})"
}
if(pLocalizacao){
  criterioBens += " and localizacaoFisica.id in (${pLocalizacao.join(', ')})"
}
if(pDescricao){
  criterioBens += " and id in (${pDescricao.join(', ')})"
}
if(pDataInicialAux){
  criterioBens += " and dataAquisicao >= $pDataInicialAux"
}
if(pDataFinalAux){
  criterioBens += " and dataAquisicao <= $pDataFinalAux"
}

idsBens = fonteBens.busca(criterio: criterioBens, campos: "id").collect{it.id}

idsBens.collate(100).each{ idBensDesuso ->
  
  criterioHistSituacoes = "bem.id in (${idBensDesuso.join(', ')})"

  if(pDataFinal){
    if(criterioHistSituacoes.equals('')){
      criterioHistSituacoes = "dhHistorico <= '$pDataFinal'"
    }else{
      criterioHistSituacoes += " and dhHistorico <= '$pDataFinal'"
    }
  }

  dadosHistSituacoes = fonteHistSituacoes.busca(ordenacao: "dhHistorico desc", campos: camposHistSituacoes, criterio: criterioHistSituacoes).each { item ->
    chave = item.bem.id
    if(!mapHistorico[chave]){
      mapHistorico[chave] = [
        situacao: item.$situacao.valor,
        dhHistorico: item.dhHistorico
      ]
    }
  }
}

listDesuso = mapHistorico.findAll{chave, valor -> valor.situacao.equals("EM_DESUSO")}.keySet().toList()

listDesuso.collate(100).each{ idsBensAux ->
  
  criterioBensDesuso = "id in (${idsBensAux.join(', ')})"
  
  dadosBens = fonteBens.busca(campos: camposBens, criterio: criterioBensDesuso).each{itemBens ->
    
    registroBem = [
      id: itemBens.id,
      numero: itemBens.numeroRegistro,
      descricao: itemBens.descricao,
      placa: itemBens.numeroPlaca,
      dataAquisicao: itemBens.dataAquisicao.format("dd/MM/yyyy"),    
      comprovante: getTipoComprovante(itemBens.tipoComprovante.tipo) + itemBens?.numeroComprovante?:"",    
      conservacao: itemBens.estadoConservacao.descricao,
      valorAquisicao: itemBens.bemValores.vlAquisicao, 
      valorAtual: itemBens.bemValores.vlLiquidoContabil,
      vidaUtil: itemBens.bemValores.anosVidaUtil,
      dataDesuso: mapHistorico[itemBens.id].dhHistorico.format("dd/MM/yyyy")
    ]
    
    registroBem += registroEntidade
    
    fonte.inserirLinha(registroBem)  
  }
}

//Funções
def getTipoComprovante(tipo){
  switch(tipo){
    case "NOTA_FISCAL": 
    return "NF ";
    break;
    case "SENTENCA_JUDICIAL": 
    return "SJ ";
    break;
    case "GUIA_RECOLHIMENTO": 
    return "GR ";
    break;
    case "OUTROS": 
    return "OU ";
    break;
    case "RECIBO": 
    return "RE ";
    break;
    case "FATURA": 
    return "FA ";
    break;
    case "BILHETE_PASSAGEM": 
    return "BP ";
    break;
    case "CUPOM_FISCAL": 
    return "CF ";
    break;
    case "CONHECIMENTO": 
    return "CN ";
    default: return ""    
  }
}

def formataCpfCnpj(pCpfCnpj){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

def formataCep(pCep){
  if(pCep){
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formatarTelefone(pTelefone){
  if(pTelefone){
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    }
    else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
}

retornar fonte
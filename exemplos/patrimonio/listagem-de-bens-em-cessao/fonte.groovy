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
  observacaoEnvio: Esquema.caracter,
  comprovante: Esquema.caracter,  
  conservacao: Esquema.caracter,
  valorAquisicao: Esquema.numero, 
  valorAtual: Esquema.numero,
  vidaUtil: Esquema.caracter,  
  cessionario: Esquema.caracter,
  dataInicioCessao: Esquema.caracter,
  dataTerminoCessao: Esquema.caracter,
  dataPrazoRetorno: Esquema.caracter,
  observacaoRetorno: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteCedenciasBens = Dados.patrimonio.v1.cedenciasBens;
fonteEntidades = Dados.patrimonio.v1.entidades;

//Parametros
pEntidade = parametros.pEntidade.selecionado
pDataInicial = parametros?.pDataInicial?.valor?.format("yyyy-MM-dd")
pDataFinal = parametros?.pDataFinal?.valor?.format("yyyy-MM-dd")
pPlaca = parametros.pPlaca.selecionados
pGrupo = parametros.pGrupo.selecionados
pEspecie = parametros.pEspecie.selecionados
pResponsavel = parametros.pResponsavel.selecionados
pLocalizacao = parametros.pLocalizacao.selecionados
pDescricao = parametros.pDescricao.selecionados
pCessionario = parametros.pCessionario.selecionados
pSituacao = parametros?.pSituacao?.selecionado?.toString()?:"TODOS"


fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = formataCpfCnpj(itemEntidades.cnpj);  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = formataCep(itemEntidades.cep);  
  entidade_telefone = formatarTelefone(itemEntidades.telefone);
  entidade_email = itemEntidades?.email ?: null;
  entidade_site = itemEntidades?.site ?: null;
}

criterioCedencias = "cedencia.entidade.id = $pEntidade"
if(pDataInicial){
  criterioCedencias += " and cedencia.dtCedencia >= $pDataInicial"
}
if(pDataFinal){
  criterioCedencias += " and cedencia.dtCedencia <= $pDataFinal"
}
if(pPlaca){
  criterioCedencias += " and bem.numeroPlaca in ('${pPlaca.join("', '")}')"
}
if(pGrupo){
  criterioCedencias += " and bem.grupoBem.id in (${pGrupo.join(', ')})"
}
if(pEspecie){
  criterioCedencias += " and bem.especieBem.id in (${pEspecie.join(', ')})"
}
if(pResponsavel){
  criterioCedencias += " and bem.responsavel.id in (${pResponsavel.join(', ')})"
}
if(pLocalizacao){
  criterioCedencias += " and bem.localizacaoFisica.id in (${pLocalizacao.join(', ')})"
}
if(pDescricao){
  criterioCedencias += " and id in (${pDescricao.join(', ')})"
}
if(pCessionario){
  criterioCedencias += " and cedencia.cessionario.id in (${pCessionario.join(', ')})"
}

imprimir criterioCedencias

dadosCedenciasBens = fonteCedenciasBens.busca(criterio: criterioCedencias, campos: "bem(localizacaoFisica(id), id, numeroComprovante, descricao, numeroPlaca, numeroRegistro, dataAquisicao, tipoComprovante(tipo), estadoConservacao(descricao), bemValores(vlAquisicao, vlLiquidoContabil, anosVidaUtil)), cedencia(dtRetorno, dtPrazoRetorno, dtCedencia, observacao, obsRetorno, responsavel(pessoa(nome)))").each{ itemCedenciasBens ->
  
  
  dataTerminoCessao = itemCedenciasBens.cedencia.dtRetorno
  dataPrazoRetorno = itemCedenciasBens.cedencia.dtPrazoRetorno
  //imprimir getSituacao(dataPrazoRetorno, dataTerminoCessao)
  if(pSituacao != "TODOS"){
    situacao = getSituacao(dataPrazoRetorno, dataTerminoCessao)
    if(pSituacao != situacao){
      return
    }
  }
  
  registro = [
    entidade_cnpj: entidade_cnpj,
    entidade_bairro: entidade_bairro,
    entidade_endereco: entidade_endereco,
    entidade_cep: entidade_cep,
    entidade_numero: entidade_numero,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio,    
    numero: itemCedenciasBens.bem.numeroRegistro,
    descricao: itemCedenciasBens.bem.descricao,
    placa: itemCedenciasBens.bem.numeroPlaca,
    dataAquisicao: itemCedenciasBens.bem.dataAquisicao.format("dd/MM/yyyy"),       
    comprovante: getTipoComprovante(itemCedenciasBens.bem.tipoComprovante.tipo) + itemCedenciasBens?.bem?.numeroComprovante?:"",    
    conservacao: itemCedenciasBens.bem.estadoConservacao.descricao,
    valorAquisicao: itemCedenciasBens.bem.bemValores.vlAquisicao,   
    valorAtual: itemCedenciasBens.bem.bemValores.vlLiquidoContabil,
    vidaUtil: itemCedenciasBens.bem.bemValores.anosVidaUtil,    
    cessionario: itemCedenciasBens.cedencia.responsavel.pessoa.nome,
    dataInicioCessao: itemCedenciasBens.cedencia.dtCedencia.format("dd/MM/yyyy"),
    dataTerminoCessao: dataTerminoCessao.format("dd/MM/yyyy"),
    dataPrazoRetorno: dataPrazoRetorno.format("dd/MM/yyyy"),
    observacaoEnvio: itemCedenciasBens.cedencia.observacao,
    observacaoRetorno: itemCedenciasBens.cedencia.obsRetorno,  
    
  ]
  fonte.inserirLinha(registro)
}

def getSituacao(prazo, retorno){
  
  prazo = prazo.ano().equals(1800) ? null : prazo
  retorno = retorno.ano().equals(1800) ? null : retorno
  
  if(!prazo){
    return "ATIVAS"
  }
  if(retorno){
    if(prazo >= retorno){
      return "ATIVAS" 
    }else{
      return "VENCIDAS"
    }
  }else{
    if(prazo >= Datas.hoje()){
      return "ATIVAS" 
    }else{
      return "VENCIDAS"
    }
  }
}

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


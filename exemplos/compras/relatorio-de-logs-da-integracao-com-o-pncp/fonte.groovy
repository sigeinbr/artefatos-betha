esquema = [
  assunto: Esquema.caracter,
  ordem: Esquema.caracter,
  descricaoNegocio: Esquema.caracter,
  operacao: Esquema.caracter,
  dataHoraCriacao: Esquema.caracter,
  dataHoraCriacaoSort: Esquema.data,
  usuario: Esquema.caracter,
  status: Esquema.caracter,
  ambiente: Esquema.caracter,
  sequencialAno: Esquema.caracter,
  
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
]

fonte = Dados.dinamico.v2.novo(esquema)
assuntoObj = [
	assunto: "",
  	ordem: 0
]
fonteControle = Dados.compras.v1.pncp.controle;
fonteEntidades = Dados.compras.v1.entidades;
fonteAditivos = Dados.contratos.v1.contratacoes.aditivos;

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

if(parametros.pDataInicial.valor > parametros.pDataFinal.valor){
  suspender "A data inicial deve ser menor ou igual a data final informada!"
}

pDataInicial = parametros.pDataInicial.valor.format("yyyy-MM-dd'T'00:00:00")
pDataFinal = parametros.pDataFinal.valor.format("yyyy-MM-dd'T'23:59:59")
pAssuntos = parametros?.pAssuntos?.selecionados?.collect{it.toString()}
pProcessos = parametros?.pProcessos?.selecionados
pCompras = parametros.pCompras.selecionados
pAta = parametros.pAta.selecionados
pContratos = parametros.pContratos.selecionados
pSeqAdtivo = parametros.pSeqAdtivo.selecionados
pSeqRegistro = parametros.pSeqRegistro.selecionados
pAnosRegistros = parametros.pAnosRegistros.selecionados
pAmbiente = parametros.pAmbiente.selecionado
pOperacao = parametros.pOperacao.selecionado
pStatus = parametros.pStatus.selecionado
pConsiderar = parametros?.pConsiderar?.selecionado?.toString()?: "NAO"

criterioPncp = "(dataHoraCriacao >= $pDataInicial and dataHoraCriacao <= $pDataFinal)"

if(pAssuntos){
  pTipoDado = []
  if(pAssuntos.contains("COMPRA")){
    pTipoDado.addAll(['Dados.compras.v1.processosAdministrativos.busca()', 'Dados.contratos.v1.contratacoes.compraDireta.busca()'])
  }
  if(pAssuntos.contains("RESULTADO_COMPRA")){
    pTipoDado.addAll(['Dados.compras.v1.processosAdministrativos.participantes.itens.busca()', 'Dados.contratos.v1.contratacoes.itens.busca().CompraDireta()'])
  }
  if(pAssuntos.contains("ATAS")){
    pTipoDado.addAll(['Dados.compras.v1.atasregistropreco.busca()'])
  }
  if(pAssuntos.contains("CONTRATOS")){
    pTipoDado.addAll(['Dados.contratos.v1.contratacoes.busca()'])
  }
  if(pAssuntos.contains("TERMOS_CONTRATOS")){
    pTipoDado.addAll(['Dados.contratos.v1.contratacoes.rescisoes.busca()', 'Dados.contratos.v1.contratacoes.apostilamentos.busca()', 'Dados.contratos.v1.contratacoes.aditivos.busca()'])
  }
  criterioPncp += " and tipoDado in ('${pTipoDado.join("', '")}')"
}

if(pProcessos || pCompras || pAta || pContratos || pSeqAdtivo){
  pIdDado = []
  if(pProcessos){
    pIdDado.addAll(pProcessos)
  }
  if(pCompras){
    pIdDado.addAll(pCompras)
  }
  if(pAta){
    pIdDado.addAll(pAta)
  }
  if(pContratos){
    pIdDado.addAll(pContratos)
  }  
  if(pSeqAdtivo){
    if(!pContratos){
      suspender "Quando preenchido o parâmetro de Sequenciais de aditivos/apostilamentos, o parâmetro Contratos é obrigatório."
    }
    
    filtroAditivos = "contratacao.id in (${pContratos.join(', ')}) and sequencial in (${pSeqAdtivo.join(', ')})"
    dadosAditivos = fonteAditivos.busca(criterio: filtroAditivos, campos: "id, sequencial, contratacao(numeroProcesso, id)").each{ itemAditivos ->
      pIdDado << itemAditivos.id
    }
  }
  if(pIdDado){
    criterioPncp += " and idDado in (${pIdDado.join(', ')})"
  }
}

if(pSeqRegistro){
  criterioPncp += " and sequencialRegistroPncp in ('${pSeqRegistro.join("', '")}')"
}
if(pAnosRegistros){
  criterioPncp += " and anoRegistroPncp in ('${pAnosRegistros.join("', '")}')"
}
if(pAmbiente){
  criterioPncp += " and ambiente = '$pAmbiente'"
}
if(pOperacao){
  criterioPncp += " and operacao = '$pOperacao'"
}
if(pStatus){
  criterioPncp += " and situacao = '$pStatus'"
}
if(pConsiderar == "SIM"){
  criterioPncp += " and usuarioCriacao = '${usuario.id}'"
}

imprimir "Critério: " + criterioPncp

registros = []

fonteControle.busca(criterio: criterioPncp, campos: "descricaoNegocio, tipoDado, idDado, operacao, situacao, ambiente, sequencialRegistroPncp, anoRegistroPncp,usuarioCriacao, dataHoraCriacao").each{ itemControle ->
  imprimir itemControle
  
  sDescricaoNegocio = ""
  if(itemControle.descricaoNegocio){
    mDescricaoNegocio = JSON.ler(itemControle.descricaoNegocio)
    
    mDescricaoNegocio.each{ sChaveDescricao, sValorDescricao ->
      if(sDescricaoNegocio){
        sDescricaoNegocio += ", "
      }
      sDescricaoNegocio += "<b>" + sChaveDescricao + "</b>" + ": " + sValorDescricao
    }
  }
  
  assuntoObj = getAssunto(itemControle.tipoDado)
  sequencial = itemControle?.sequencialRegistroPncp?:""
  ano = itemControle?.anoRegistroPncp?:""
  
  registros << [
    assunto: assuntoObj.assunto,
    ordem: assuntoObj.ordem,
    descricaoNegocio: sDescricaoNegocio,
    operacao: itemControle.operacao=='INCLUIR'?'Inclusão':'Exclusão',
    dataHoraCriacao: itemControle.dataHoraCriacao.format("dd/MM/yyyy HH:mm:ss"),
    dataHoraCriacaoSort: itemControle.dataHoraCriacao,
    usuario: itemControle.usuarioCriacao,
    status: itemControle.situacao.capitaliza,
    sequencialAno: sequencial + "/" + ano,
    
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
  ]
}

registros = registros.sort{a ,b -> a.ordem <=> b.ordem ?: a.dataHoraCriacaoSort <=> b.dataHoraCriacaoSort}

registros.findAll{fonte.inserirLinha(it)}



def getAssunto(dado){
  switch(dado){
    
    case { ['Dados.compras.v1.processosAdministrativos.busca()', 'Dados.contratos.v1.contratacoes.compraDireta.busca()'].contains(it) }:
    return [assunto: "Compra/Edital/Aviso", ordem: 1]
    break
    
    case { ['Dados.compras.v1.processosAdministrativos.participantes.itens.busca()', 'Dados.contratos.v1.contratacoes.itens.busca().CompraDireta()'].contains(it) }:
    return [assunto: "Resultados dos Itens de Compra/Edital/Aviso", ordem: 2]
    break
    
    case 'Dados.compras.v1.atasregistropreco.busca()':
    return [assunto: "Atas de Registros de Preço", ordem: 3]
    break
    
    case 'Dados.contratos.v1.contratacoes.busca()':
    return [assunto: "Contratos", ordem: 4]
    break  
    
    case { ['Dados.contratos.v1.contratacoes.rescisoes.busca()', 'Dados.contratos.v1.contratacoes.apostilamentos.busca()', 'Dados.contratos.v1.contratacoes.aditivos.busca()'].contains(it) }:
    return [assunto: "Termos de Contratos", ordem: 5]
    break    
    
    default: [assunto: "Sem Assunto", ordem: null]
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
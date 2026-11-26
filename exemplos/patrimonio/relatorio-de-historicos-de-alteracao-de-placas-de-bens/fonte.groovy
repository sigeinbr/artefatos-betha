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
  
  entidade: Esquema.caracter,
  placaAtual: Esquema.caracter,
  descricao: Esquema.caracter,
  organograma: Esquema.caracter,
  dataAquisicao: Esquema.caracter,
  tipoBem: Esquema.caracter,
  grupoBem: Esquema.caracter,
  placa: Esquema.caracter,
  dataAlteracao: Esquema.caracter,
  usuarioAlteracao: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidades = Dados.patrimonio.v1.entidades;
fontePlacas = Dados.patrimonio.v1.bens.placas;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "nome, endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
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

pEntidade = parametros.pEntidade.selecionado.valor
pOrganograma = parametros.pOrganograma.selecionados.valor
pBem = parametros.pBem.selecionados.valor
pDataInicialAquisicao = parametros.pDataInicialAquisicao.valor?.format("yyyy-MM-dd")
pDataFinalAquisicao = parametros.pDataFinalAquisicao.valor?.format("yyyy-MM-dd")
pTipoBem = parametros.pTipoBem.selecionados.valor
pGrupoBem = parametros.pGrupoBem.selecionados.valor

criterioHistorico = "bem.entidade.id = $pEntidade"

if(pOrganograma){
  criterioHistorico += " and bem.organograma.id in (${pOrganograma.join(', ')})"
}

if(pBem){
  criterioHistorico += " and bem.id in (${pBem.join(', ')})"
}

if(pDataInicialAquisicao){
  criterioHistorico += " and bem.dataAquisicao >= $pDataInicialAquisicao"
}

if(pDataFinalAquisicao){
  criterioHistorico += " and bem.dataAquisicao <= $pDataFinalAquisicao"
}

if(pTipoBem){
  criterioHistorico += " and bem.tipoBem.id in (${pTipoBem.join(', ')})"
}

if(pGrupoBem){
  criterioHistorico += " and bem.grupoBem.id in (${pGrupoBem.join(', ')})"
}
   
listHistoricos = []

dadosPlacas = fontePlacas.busca(criterio: criterioHistorico, campos: "numeroPlaca, usuarioCriacao, dataHoraCriacao, usuarioAlteracao, dataHoraAlteracao, bem(numeroPlaca, descricao, entidade(nome), organograma(numero, descricao), dataAquisicao, tipoBem(classificacao), grupoBem(descricao))").each{ itemPlacas ->
  
  listHistoricos << [
    entidade: itemPlacas.bem.entidade.nome,
    placaAtual: itemPlacas.bem.numeroPlaca,
    descricao: itemPlacas.bem.descricao,
    organograma: itemPlacas.bem.organograma.numero,// ? (itemPlacas.bem.organograma.numero + " - " + itemPlacas.bem.organograma.descricao) : "",
    dataAquisicao: itemPlacas.bem.dataAquisicao.format("dd/MM/yyyy"),
    tipoBem: getTipoBem(itemPlacas.bem.tipoBem.classificacao),
    grupoBem: itemPlacas.bem.grupoBem.descricao,
    
    placa: itemPlacas.numeroPlaca,
    dataAlteracaoSort: itemPlacas.dataHoraAlteracao,
    dataAlteracao: itemPlacas.dataHoraAlteracao.format("dd/MM/yyyy hh:mm:ss"),
    usuarioAlteracao: itemPlacas.usuarioAlteracao,
    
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

listHistoricos = listHistoricos.sort{a, b -> a.placaAtual <=> b.placaAtual ?: a.dataAlteracaoSort <=> b.dataAlteracaoSort }

listHistoricosComAlteracao = listHistoricos.groupBy { it.placaAtual }.findAll { it.value.size() > 1 }.values().flatten()

listHistoricosComAlteracao.each{
  imprimir it
  fonte.inserirLinha(it)
}


//FUNÇÕES RESERVADAS
def getTipoBem(classificacao){
  
  switch(classificacao){
    case 'MOVEIS': tipo = 'Móveis';break;
    case 'IMOVEIS': tipo = 'Imóveis';break;
    case 'INTANGIVEIS': tipo = 'Intangíveis';break;
    case 'RECURSOS_NATURAIS': tipo = 'Recursos naturais';break;
    default: tipo = "";
  }
  
  return tipo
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
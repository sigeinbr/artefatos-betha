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
  tipo_bem: Esquema.caracter,
  numero_placa: Esquema.caracter,
  numeroRegistro: Esquema.inteiro,
  descricao: Esquema.caracter,
  tipobem_descricao: Esquema.caracter,
  grupoBem_descricao: Esquema.caracter,
  especie_bem_descricao: Esquema.caracter,
  dataAquisicao: Esquema.caracter,
  bem_organograma: Esquema.caracter,
  bemValores_dtInicioDepreciacao: Esquema.caracter,
  bemValores_moeda_sigla: Esquema.caracter,
  bemValores_vlAquisicaoConvertido: Esquema.numero,
  bemValores_vlAquisicao: Esquema.numero,
  bemValores_vlResidual: Esquema.numero,
  bemValores_vlDepreciavel: Esquema.numero,
  bemValores_vlDepreciado: Esquema.numero,
  bemValores_saldoDepreciar: Esquema.numero,
  bemValores_vlLiquidoContabil: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidades = Dados.patrimonio.v1.entidades;
fonteBens = Dados.patrimonio.v1.bens;

pPlacas = parametros.pPlacas?.selecionados
pEntidade = parametros.pEntidade?.selecionado
pDataInicial = parametros.pDataInicial?.valor?.format("yyyy-MM-dd")
pDataFinal = parametros.pDataFinal?.valor?.format("yyyy-MM-dd")
pDemonstrarBens = parametros.pDemonstrarBens?.selecionado?.valor

criterioBens = "entidade.id = $pEntidade"

if(pPlacas){
  criterioBens += " and numeroPlaca in ('${pPlacas.join("', '")}')"
}

if(pDataInicial){
  criterioBens += " and dataAquisicao >= $pDataInicial"
}

if(pDataFinal){
  criterioBens += " and dataAquisicao <= $pDataFinal"
}

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = formataCpfCnpj(itemEntidades.cnpj)
  entidade_endereco = itemEntidades?.endereco ?: ""
  entidade_numero = itemEntidades?.numero ?: ""
  entidade_bairro = itemEntidades?.bairro ?: ""
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: ""
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: ""
  entidade_cep = formataCep(itemEntidades.cep)
  entidade_telefone = formatarTelefone(itemEntidades.telefone)
  entidade_email = itemEntidades?.email ?: ""
  entidade_site = itemEntidades?.site ?: ""
}

listaBens = []
dadosBens = fonteBens.busca(criterio: criterioBens, campos: "entidade(id), numeroPlaca,numeroRegistro, descricao, tipoBem(descricao), grupoBem(descricao), especieBem(descricao), dataAquisicao, bemValores(moeda(sigla),vlAquisicao,vlAquisicaoConvertido ,vlResidual, vlDepreciavel, vlDepreciado, saldoDepreciar, vlLiquidoContabil, dtInicioDepreciacao),organograma(configuracao(mascara),descricao,numero)").each{ itemBens ->
  
  listaBens << [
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
    numero_placa: itemBens.numeroPlaca,
    numeroRegistro: itemBens.numeroRegistro,
    descricao:  itemBens.descricao,
    tipobem_descricao:  itemBens.tipoBem.descricao,
    grupoBem_descricao:  itemBens.grupoBem.descricao,
    especie_bem_descricao:  itemBens.especieBem.descricao,
    dataAquisicao:  itemBens.dataAquisicao.formatar("dd/MM/yyyy"),
    bem_organograma:  (formataOrganograma(itemBens.organograma.numero,itemBens.organograma.configuracao.mascara) + (itemBens.organograma.descricao ? " - " + itemBens.organograma.descricao : "")),
    bemValores_dtInicioDepreciacao:  itemBens.bemValores.dtInicioDepreciacao.formatar("dd/MM/yyyy"),
    bemValores_moeda_sigla:  itemBens.bemValores.moeda.sigla,
    bemValores_vlAquisicao:  itemBens.bemValores.vlAquisicao,
    bemValores_vlAquisicaoConvertido: itemBens.bemValores.vlAquisicaoConvertido,
    bemValores_vlResidual:  itemBens.bemValores.vlResidual,
    bemValores_vlDepreciavel:  itemBens.bemValores.vlDepreciavel,
    bemValores_vlDepreciado:  itemBens.bemValores.vlDepreciado,
    bemValores_saldoDepreciar:  itemBens.bemValores.saldoDepreciar,
    bemValores_vlLiquidoContabil: itemBens.bemValores.vlLiquidoContabil    
  ]
}

if(pDemonstrarBens){
  if(pDemonstrarBens.equals("SALDO_DEPRECIAR")){
    listaBens = listaBens.findAll{ it.bemValores_saldoDepreciar > 0}
  }else{
    listaBens = listaBens.findAll{ it.bemValores_saldoDepreciar == 0}
  }
}

listaBens.sort{a, b-> a.numeroPlaca <=> b.numeroPlaca}

listaBens.each{
  fonte.inserirLinha(it)
}

def formataOrganograma(organograma, mascara) {
  organograma.each{
    mascara = mascara.replaceFirst("#",it)  
  }
  mascara = mascara.replaceAll(".#","").replaceAll("#","")
  return mascara
}

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

def formataCep(pCep) {
  if (pCep) {
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formatarTelefone(pTelefone) {
  if (pTelefone) {
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    } else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
}

retornar fonte
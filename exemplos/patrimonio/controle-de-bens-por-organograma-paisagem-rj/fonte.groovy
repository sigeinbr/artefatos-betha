// Atualizado por Pedro Souza 11/04/2025, ticket 50445, criado filtro para considerar ou nao bens baixados
esquema = [
  id: Esquema.inteiro, 
  numeroRegistro: Esquema.inteiro, 
  descricao: Esquema.caracter,
  dataAquisicao:  Esquema.caracter,
  numeroPlaca: Esquema.caracter,
  situacaoBem: Esquema.caracter,
  numeroAnoEmpenho: Esquema.caracter,
  numeroAnoProcesso: Esquema.caracter,
  organograma: Esquema.caracter,
  responsavelNome: Esquema.caracter,
  grupoBemDescricao: Esquema.caracter,
  vlLiquidoContabil: Esquema.numero,
  taxaDepreciacaoAnual: Esquema.numero,
  dtInicioDepreciacao: Esquema.caracter,
  vlAquisicao: Esquema.numero,
  localizacaoFisicaDescricao: Esquema.caracter,
  situacao: Esquema.caracter,
  metodoDepreciacao: Esquema.caracter,
  vlUltimaDepreciacao: Esquema.numero,
  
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


fonteBens = Dados.patrimonio.v1.bens;
fonteEntidades = Dados.patrimonio.v1.entidades;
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


entidade = parametros.entidade.selecionado
Data_inicial = parametros?.Data_inicial?.valor?.format("yyyy-MM-dd")
Data_final = parametros?.Data_final?.valor?.format("yyyy-MM-dd")
numeroPlaca = parametros.numeroPlaca.selecionados
grupoBem = parametros.grupoBem.selecionados
especiesBem = parametros.especiesBem.selecionados
responsavel = parametros.responsavel.selecionados
localizacaoFisica = parametros.localizacaoFisica.selecionados
descricaoBem = parametros.descricaoBem.valor

fornecedor = parametros.fornecedor.selecionado
tipoAquisicao = parametros.tipoAquisicao.selecionado
numeroComprovante = parametros.numeroComprovante.selecionados
emp_ano = parametros.emp_ano.valor
numeroAnoProcesso = parametros.numeroAnoProcesso.valor 
//processoAdm = parametros.processoAdm.valor
agrupar_organograma = parametros.agrupar_organograma.selecionado.valor
agrupar_grupo = parametros.agrupar_grupo.selecionado.valor
p_baixado = parametros.p_baixado.selecionado.valor
//pSituacao = parametros?.situacao?.selecionado?.toString()

filtroBens = "entidade.id = $entidade"

if(Data_inicial){
  filtroBens += " and dataAquisicao >= $Data_inicial"
}
if(Data_inicial){
  filtroBens += " and dataAquisicao <= $Data_final"
}
if(numeroPlaca){
  filtroBens += " and numeroPlaca in ('${numeroPlaca.join("', '")}')"
}
if(grupoBem){
  filtroBens += " and grupoBem.id in (${grupoBem.join(', ')})"
}
if(responsavel){
  filtroBens += " and responsavel.id in (${responsavel.join(', ')})"
}
if(especiesBem){
  filtroBens += " and especieBem.id in (${especiesBem.join(', ')})"
}
if(localizacaoFisica){
  filtroBens += " and localizacaoFisica.id in (${localizacaoFisica.join(', ')})"
}
if(descricaoBem){
  filtroBens += " and descricao like '%$descricaoBem%'"
}
if(fornecedor){
  filtroBens += " and fornecedor.id = $fornecedor"
}
if(tipoAquisicao){
  filtroBens += " and tipoAquisicao.id = $tipoAquisicao"
}
if(numeroComprovante){
  filtroBens += " and numeroComprovante in ('${numeroComprovante.join("', '")}')"
}
if(emp_ano){
  filtroBens += " and numeroAnoEmpenho = '$emp_ano'"
}
if(p_baixado.equals("NAO")){
 filtroBens += " and situacaoBem != 'BAIXADO'" 
}
/*if(numeroAnoProcesso){
filtroBens += " and numeroAnoProcesso = '$numeroAnoProcesso'"
}*/

imprimir filtroBens

if(numeroAnoProcesso){
  imprimir "Numero do Processo informado"
  
  camposBens = "id, numeroRegistro, descricao, dataAquisicao, numeroPlaca, situacaoBem, numeroAnoEmpenho, grupoBem(descricao), organograma(id, numero, descricao), responsavel(pessoa(nome)), bemValores(metodoDepreciacao.descricao, vlUltimaReavaliacao, vlLiquidoContabil, taxaDepreciacaoAnual, dtInicioDepreciacao, vlAquisicao), localizacaoFisica(descricao), camposAdicionais(BensDoados(processoNumAno)), numeroAnoProcesso"
  dadosBens = fonteBens.busca(campos:camposBens, criterio:filtroBens, ordenacao:"numeroPlaca").collect{it}.findAll{it.camposAdicionais.BensDoados.processoNumAno == numeroAnoProcesso || it.numeroAnoProcesso == numeroAnoProcesso}
  
  //ordenando a lista conforme o agrupamento escolhido
  se(agrupar_grupo == "SIM"){
    dadosBens = dadosBens.sort{it?.grupoBem?.descricao?.take(30)}
  }
  se(agrupar_organograma == "SIM"){
    dadosBens = dadosBens.sort{it.organograma.numero + " - " + it.organograma.descricao}
  }
  
  percorrer(dadosBens){ itemBens ->
    // adicionar filtro pelo campo adicional camposAdicionais.padrao.processo_adm comparando com o parametro processoAdm
    
    /*se(processoAdm == null ? false : (processoAdm != (itemBens?.numeroAnoProcesso?:null))){
continuar()
}*/
    
    dtInicioDepreciacao = itemBens.bemValores.dtInicioDepreciacao.format("dd/MM/yyyy")
    
    registro = [
      id: itemBens.id, 
      numeroRegistro: itemBens.numeroRegistro, 
      descricao: itemBens.descricao, 
      dataAquisicao: itemBens.dataAquisicao.format("dd/MM/yyyy"), 
      numeroPlaca: itemBens.numeroPlaca, 
      situacaoBem: itemBens.situacaoBem,
      numeroAnoEmpenho: itemBens.numeroAnoEmpenho, 
      numeroAnoProcesso: itemBens?.numeroAnoProcesso?:"Sem informação",
      organograma: (itemBens.organograma.numero + " - " + itemBens.organograma.descricao).take(30),
      responsavelNome: itemBens.responsavel.pessoa.nome,
      grupoBemDescricao: itemBens?.grupoBem?.descricao?.take(30), 
      vlLiquidoContabil: itemBens.bemValores.vlLiquidoContabil, 
      taxaDepreciacaoAnual: itemBens?.bemValores?.taxaDepreciacaoAnual, 
      dtInicioDepreciacao:  dtInicioDepreciacao == '01/01/1800' ? "Sem informação" : dtInicioDepreciacao, 
      vlAquisicao:  itemBens.bemValores.vlAquisicao, 
      localizacaoFisicaDescricao:  itemBens?.localizacaoFisica?.descricao?: "Sem informação", 
      metodoDepreciacao: itemBens?.bemValores?.metodoDepreciacao?.descricao?: "Sem informação",
      vlUltimaDepreciacao: itemBens?.bemValores?.vlUltimaReavaliacao,
      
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
    imprimir registro
    fonte.inserirLinha(registro)
  }
}else{
  imprimir "Numero do Processo nao informado"
  
  camposBens = "id, numeroRegistro, descricao, dataAquisicao, numeroPlaca, situacaoBem, numeroAnoEmpenho, grupoBem(descricao), organograma(id, numero, descricao), responsavel(pessoa(nome)), bemValores(metodoDepreciacao.descricao, vlUltimaReavaliacao, vlLiquidoContabil, taxaDepreciacaoAnual, dtInicioDepreciacao, vlAquisicao), localizacaoFisica(descricao), camposAdicionais(BensDoados(processoNumAno)), numeroAnoProcesso"
  dadosBens = fonteBens.busca(campos:camposBens, criterio:filtroBens, ordenacao:"numeroPlaca")
  
  //ordenando a lista conforme o agrupamento escolhido
  se(agrupar_grupo == "SIM"){
    dadosBens = dadosBens.sort{it?.grupoBem?.descricao?.take(30)}
  }
  se(agrupar_organograma == "SIM"){
    dadosBens = dadosBens.sort{it.organograma.numero + " - " + it.organograma.descricao}
  }
  
  percorrer(dadosBens){ itemBens ->
    // adicionar filtro pelo campo adicional camposAdicionais.padrao.processo_adm comparando com o parametro processoAdm
    
    /*se(processoAdm == null ? false : (processoAdm != (itemBens?.numeroAnoProcesso?:null))){
continuar()
}*/
    
    dtInicioDepreciacao = itemBens.bemValores.dtInicioDepreciacao.format("dd/MM/yyyy")
    
    registro = [
      id: itemBens.id, 
      numeroRegistro: itemBens.numeroRegistro, 
      descricao: itemBens.descricao, 
      dataAquisicao: itemBens.dataAquisicao.format("dd/MM/yyyy"), 
      numeroPlaca: itemBens.numeroPlaca, 
      situacaoBem: itemBens.situacaoBem,
      numeroAnoEmpenho: itemBens.numeroAnoEmpenho, 
      numeroAnoProcesso: itemBens?.numeroAnoProcesso?:"Sem informação",
      organograma: (itemBens.organograma.numero + " - " + itemBens.organograma.descricao).take(30),
      responsavelNome: itemBens.responsavel.pessoa.nome,
      grupoBemDescricao: itemBens?.grupoBem?.descricao?.take(30), 
      vlLiquidoContabil: itemBens.bemValores.vlLiquidoContabil, 
      taxaDepreciacaoAnual: itemBens?.bemValores?.taxaDepreciacaoAnual, 
      dtInicioDepreciacao:  dtInicioDepreciacao == '01/01/1800' ? "Sem informação" : dtInicioDepreciacao, 
      vlAquisicao:  itemBens.bemValores.vlAquisicao, 
      localizacaoFisicaDescricao:  itemBens?.localizacaoFisica?.descricao?: "Sem informação", 
      metodoDepreciacao: itemBens?.bemValores?.metodoDepreciacao?.descricao?: "Sem informação",
      vlUltimaDepreciacao: itemBens?.bemValores?.vlUltimaReavaliacao,
      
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
    imprimir registro
    fonte.inserirLinha(registro)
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

def getSituacao(vLiquido, vAquisicao){
  if(vLiquido < vAquisicao){
    return "Desincorporado"
  }else if(vLiquido > vAquisicao){
    return "Incorporado"
  }else{
    return ""
  }
}


retornar fonte
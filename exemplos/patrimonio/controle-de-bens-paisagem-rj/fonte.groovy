// Atualizado por Pedro Souza 11/04/2025, ticket 50445, criado filtro de bens baixados
esquema = [
  id: Esquema.inteiro, 
  numeroRegistro: Esquema.inteiro, 
  descricao: Esquema.caracter,
  dataAquisicao: Esquema.caracter,
  dhTombamento: Esquema.caracter,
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
dataFinal = parametros.Data_final?.valor
Data_final = dataFinal?.format("yyyy-MM-dd")

dtInicialTombamento = parametros?.dtInicialTombamento?.valor
dtInicialTombamento = Datas.dataHora(dtInicialTombamento.ano, dtInicialTombamento.mes, dtInicialTombamento.dia, 0, 0)

dtFinalTombamento = parametros?.dtFinalTombamento?.valor
dtFinalTombamento = Datas.dataHora(dtFinalTombamento.ano, dtFinalTombamento.mes, dtFinalTombamento.dia, 23, 59) + 59.segundos

numeroPlaca = parametros.numeroPlaca.selecionados
grupoBem = parametros.grupoBem.selecionados
especiesBem = parametros.especiesBem.selecionados
responsavel = parametros.responsavel.selecionados
localizacaoFisica = parametros.localizacaoFisica.selecionados
descricaoBem = parametros.descricaoBem.valor 
baixado = parametros.baixado.selecionado.valor

fornecedor = parametros.fornecedor.selecionado
tipoAquisicao = parametros.tipoAquisicao.selecionado
numeroComprovante = parametros.numeroComprovante.selecionados
emp_ano = parametros.emp_ano.valor
numeroAnoProcesso = parametros.numeroAnoProcesso.valor
//pSituacao = parametros?.situacao?.selecionado?.toString()

filtroBens = "entidade.id = $entidade"
filtroHistorico = ''

if(Data_inicial){
  filtroBens += " and dataAquisicao >= $Data_inicial"
}
if(dataFinal){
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
if(baixado.equals('NAO')){
  filtroBens += " and situacaoBem not in ('BAIXADO')"
}
/*if(numeroAnoProcesso){
filtroBens += " and numeroAnoProcesso = '$numeroAnoProcesso'"
}*/

imprimir filtroBens

if(numeroAnoProcesso){
  imprimir "Numero do Processo informado"
  
  dadosBens = fonteBens.busca(criterio: filtroBens, campos: "id, numeroRegistro, descricao, dataAquisicao, numeroPlaca, situacaoBem, numeroAnoEmpenho, grupoBem(descricao), organograma(id, numero, descricao), responsavel(pessoa(nome)), bemValores(metodoDepreciacao.descricao, vlUltimaReavaliacao, vlLiquidoContabil, taxaDepreciacaoAnual, dtInicioDepreciacao, vlAquisicao), localizacaoFisica(descricao), camposAdicionais(BensDoados(processoNumAno)), numeroAnoProcesso, dhTombamento").collect{it}.findAll{it.camposAdicionais.BensDoados.processoNumAno == numeroAnoProcesso || it.numeroAnoProcesso == numeroAnoProcesso}.each{ itemBens ->
    
    //imprimir itemBens
    
    /*situacao = getSituacao(itemBens.bemValores.vlLiquidoContabil, itemBens.bemValores.vlAquisicao)
if(pSituacao && pSituacao != situacao){
return
}*/
    registro = [
      id: itemBens.id, 
      numeroRegistro: itemBens.numeroRegistro, 
      descricao: itemBens.descricao, 
      dataAquisicao: itemBens.dataAquisicao.format("dd/MM/yyyy"),
      dhTombamento: itemBens.dhTombamento.format("dd/MM/yyyy"),
      numeroPlaca: itemBens.numeroPlaca, 
      situacaoBem: itemBens.situacaoBem,
      numeroAnoEmpenho: itemBens.numeroAnoEmpenho, 
      numeroAnoProcesso: itemBens?.numeroAnoProcesso?:null,
      organograma: itemBens.organograma.numero + " - " + itemBens.organograma.descricao,
      responsavelNome: itemBens.responsavel.pessoa.nome,
      grupoBemDescricao: itemBens?.grupoBem?.descricao?.take(30), 
      vlLiquidoContabil: itemBens.bemValores.vlLiquidoContabil, 
      taxaDepreciacaoAnual: itemBens?.bemValores?.taxaDepreciacaoAnual?: null, 
      dtInicioDepreciacao:  itemBens.bemValores.dtInicioDepreciacao.format("dd/MM/yyyy"), 
      vlAquisicao:  itemBens.bemValores.vlAquisicao, 
      localizacaoFisicaDescricao:  itemBens?.localizacaoFisica?.descricao?: null, 
      //situacao: situacao,
      metodoDepreciacao: itemBens?.bemValores?.metodoDepreciacao?.descricao,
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
  imprimir "Numero Processo nao informado"
  
  se(dtInicialTombamento){
    dadosBens = fonteBens.busca(criterio: filtroBens, campos: "id, numeroRegistro, descricao, dataAquisicao, numeroPlaca, situacaoBem, numeroAnoEmpenho, grupoBem(descricao), organograma(id, numero, descricao), responsavel(pessoa(nome)), bemValores(metodoDepreciacao.descricao, vlUltimaReavaliacao, vlLiquidoContabil, taxaDepreciacaoAnual, dtInicioDepreciacao, vlAquisicao), localizacaoFisica(descricao), camposAdicionais(BensDoados(processoNumAno)), numeroAnoProcesso, dhTombamento").findAll{it.dhTombamento >= dtInicialTombamento && it.dhTombamento <= dtFinalTombamento}
    
  }senao{
    dadosBens = fonteBens.busca(criterio: filtroBens, campos: "id, numeroRegistro, descricao, dataAquisicao, numeroPlaca, situacaoBem, numeroAnoEmpenho, grupoBem(descricao), organograma(id, numero, descricao), responsavel(pessoa(nome)), bemValores(metodoDepreciacao.descricao, vlUltimaReavaliacao, vlLiquidoContabil, taxaDepreciacaoAnual, dtInicioDepreciacao, vlAquisicao), localizacaoFisica(descricao), camposAdicionais(BensDoados(processoNumAno)), numeroAnoProcesso")
  }
  
  percorrer(dadosBens){ itemBens ->
    
    //imprimir itemBens
    
    /*situacao = getSituacao(itemBens.bemValores.vlLiquidoContabil, itemBens.bemValores.vlAquisicao)
if(pSituacao && pSituacao != situacao){
return
}*/
    registro = [
      id: itemBens.id, 
      numeroRegistro: itemBens.numeroRegistro, 
      descricao: itemBens.descricao, 
      dataAquisicao: itemBens.dataAquisicao.format("dd/MM/yyyy"),
      dhTombamento: itemBens.dhTombamento.format("dd/MM/yyyy"),
      numeroPlaca: itemBens.numeroPlaca, 
      situacaoBem: itemBens.situacaoBem,
      numeroAnoEmpenho: itemBens.numeroAnoEmpenho, 
      numeroAnoProcesso: itemBens?.numeroAnoProcesso?:null,
      organograma: itemBens.organograma.numero + " - " + itemBens.organograma.descricao,
      responsavelNome: itemBens.responsavel.pessoa.nome,
      grupoBemDescricao: itemBens?.grupoBem?.descricao?.take(30), 
      vlLiquidoContabil: itemBens.bemValores.vlLiquidoContabil, 
      taxaDepreciacaoAnual: itemBens?.bemValores?.taxaDepreciacaoAnual?: null, 
      dtInicioDepreciacao:  itemBens.bemValores.dtInicioDepreciacao.format("dd/MM/yyyy"), 
      vlAquisicao:  itemBens.bemValores.vlAquisicao, 
      localizacaoFisicaDescricao:  itemBens?.localizacaoFisica?.descricao?: null, 
      //situacao: situacao,
      metodoDepreciacao: itemBens?.bemValores?.metodoDepreciacao?.descricao,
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
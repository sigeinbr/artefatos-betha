// Gera a definição da fonte de dados dinâmica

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
  
  descricao: Esquema.caracter,
  classificacao: Esquema.caracter,
  codigo: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  tipo: Esquema.caracter,
  dataVencimento: Esquema.caracter,
  diasVencimento: Esquema.caracter,
]

//FONTES DE DADOS
fonte = Dados.dinamico.v2.novo(esquema);
fonteEntidades = Dados.frotas.v1.entidades;
fonteMateriais = Dados.compras.v1.materiais;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades?.cep ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

//PARÂMETROS E CRITÉRIOS
pMaterial = parametros.pMaterial?.selecionados?.valor
pClassificacao = parametros.pClassificacao?.selecionados?.valor

criterioMateriais = ""

if(pMaterial){
  if(criterioMateriais == ""){
    criterioMateriais = "id in (${pMaterial.join(', ')})"
  }else{
    criterioMateriais += " and id in (${pMaterial.join(', ')})"
  }
}

if(pClassificacao){
  if(criterioMateriais == ""){
    criterioMateriais = "classificacao in ('${pClassificacao.join("', '")}')"
  }else{
    criterioMateriais += " and classificacao in ('${pClassificacao.join("', '")}')"
  }
}

hoje = Datas.hoje()

dadosMateriaisPereciveis = fonteMateriais.busca(criterio: criterioMateriais, ordenacao: "descricao asc", campos: "camposAdicionais(padrao(perecivel, dtvalid)), descricaoCompleta, unidadeMedida(simbolo), tipoMaterial, classificacao, codigoMaterial, ativo").findAll{it.camposAdicionais.padrao.perecivel && it.ativo}

dadosMateriaisPereciveis.each{ itemMateriaisPereciveis ->
  
  imprimir itemMateriaisPereciveis
  
  fonte.inserirLinha(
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
    
    descricao: itemMateriaisPereciveis.descricaoCompleta,
    classificacao: getClassificacao(itemMateriaisPereciveis.classificacao),
    codigo: itemMateriaisPereciveis.codigoMaterial,
    unidadeMedida: itemMateriaisPereciveis.unidadeMedida.simbolo,
    tipo: itemMateriaisPereciveis.$tipoMaterial.descricao,
    dataVencimento: itemMateriaisPereciveis.camposAdicionais.padrao.dtvalid ? itemMateriaisPereciveis.camposAdicionais.padrao.dtvalid.format("dd/MM/yyyy") : "",
    diasVencimento: itemMateriaisPereciveis.camposAdicionais.padrao.dtvalid ? hoje.diferencaDias(itemMateriaisPereciveis.camposAdicionais.padrao.dtvalid) : "",
  )
}


def getClassificacao(classificacao){
  
  switch(classificacao){
    case 'OUTROS': dado = "Outros";break;
    case 'GENEROS_ALIMENTICIOS': dado = "Gêneros Alimentícios";break;
    case 'MEDICAMENTO': dado = "Medicamento";break;
    case 'COMBUSTIVEL': dado = "Combustível";break;
    case 'LUBRIFICANTE': dado = "Lubrificante";break;
    case 'PNEU': dado = "Pneu";break;
    default: dado = "";
  }
  
  retornar dado
}

retornar fonte;    
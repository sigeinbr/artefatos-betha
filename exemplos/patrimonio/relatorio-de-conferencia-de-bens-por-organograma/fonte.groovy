esquema = [
  numeroRegistro: Esquema.caracter,
  numeroPlaca: Esquema.inteiro,
  descricao: Esquema.caracter,
  numOrg: Esquema.caracter,
  descricaoOrg: Esquema.caracter,
  localizacao: Esquema.caracter,
  
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteBens = Dados.patrimonio.v1.bens;
fonteEntidades = Dados.patrimonio.v1.entidades;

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

p_entidade = parametros.p_entidade.selecionado.valor
p_dataInicial = parametros.p_dataInicial?.valor?.formatar("yyyy-MM-dd")?:null
p_dataFinal = parametros.p_dataFinal?.valor?.formatar("yyyy-MM-dd")?:null

p_placa = parametros.p_placa?.selecionados?.valor?.collect{it}?:null
se(p_placa){
  p_placa = p_placa.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
}

p_organograma = parametros.p_organograma?.selecionado?.valor?:null
p_localizacao = parametros.p_localizacao?.selecionados?.valor?.collect{it}?:null
se(p_localizacao){
 p_localizacao = p_localizacao.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ") 
}

criterioBens = "entidade.id = $p_entidade"

se(p_dataInicial){
  criterioBens += " and dataAquisicao >= $p_dataInicial"
}
se(p_dataFinal){
  criterioBens += " and dataAquisicao <= $p_dataFinal"
}
se(p_placa){
  criterioBens += " and numeroPlaca in ($p_placa)"
}
se(p_organograma){
  criterioBens += " and organograma.id = $p_organograma"
}
se(p_localizacao){
  criterioBens += " and localizacaoFisica.id in ($p_localizacao)"
}

imprimir "criterioBens: " + criterioBens

dadosBens = fonteBens.busca(
  criterio: criterioBens, 
  campos: "numeroRegistro, numeroPlaca, descricao, organograma(numero, descricao), localizacaoFisica(descricao)"
)

percorrer (dadosBens) { itemBens ->
  
  registro = [
    numeroRegistro: itemBens.numeroRegistro,
    numeroPlaca: itemBens.numeroPlaca,
    descricao: itemBens.descricao,
    numOrg: itemBens.organograma?.numero?:"",
    descricaoOrg: itemBens.organograma?.descricao?:"",
    localizacao: itemBens.localizacaoFisica?.descricao?:"",
    
    entidade_cnpj: entidade_cnpj,
    entidade_bairro: entidade_bairro,
    entidade_endereco: entidade_endereco,
    entidade_cep: entidade_cep,
    entidade_numero: entidade_numero,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio
    
  ]
  imprimir registro
  
  fonte.inserirLinha(registro)
  
}

//FUNÇÕES RESERVADAS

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
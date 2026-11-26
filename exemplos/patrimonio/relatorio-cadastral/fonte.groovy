esquema = [
  descricao: Esquema.caracter,
  tipoBem: Esquema.caracter,
  metodoDepreciacao: Esquema.caracter,
  depreciacaoAnual: Esquema.numero,
  valorResidual: Esquema.numero,
  vidaUtil: Esquema.numero,
  classe: Esquema.caracter,
  grupoBem: Esquema.caracter,
  
  nome: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  matricula: Esquema.caracter,
  cargo: Esquema.caracter,
  naturezaCargo: Esquema.caracter,
  funcao: Esquema.caracter,
  complemento: Esquema.caracter,
  funcionarioMunicipio: Esquema.caracter,
  endereco: Esquema.caracter,
  email: Esquema.caracter,
  telefone: Esquema.caracter,
  contaBancaria: Esquema.caracter,
  porte: Esquema.caracter,
  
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

pCadastro = parametros.pCadastro.selecionado.valor

mapGeral = [:]

if(pCadastro.equals("G")){
  
  fonteGruposBem = Dados.patrimonio.v1.gruposBem;
  
  dadosGruposBem = fonteGruposBem.busca(campos: "id, descricao, tipoBem(descricao), metodoDepreciacao(descricao), percentualDepreciacaoAnual, percentualValorResidual, vidaUtil").each{ itemGruposBem ->
    
    chave = itemGruposBem.id
    
    mapGeral[chave] = [
      descricao: itemGruposBem.descricao,
      tipoBem: itemGruposBem.tipoBem.descricao,
      metodoDepreciacao: itemGruposBem.metodoDepreciacao.descricao ?: "Não Utiliza",
      depreciacaoAnual: itemGruposBem.percentualDepreciacaoAnual,
      valorResidual: itemGruposBem.percentualValorResidual,
      vidaUtil: itemGruposBem.vidaUtil,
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
  
  mapGeral = mapGeral.sort{a, b -> a.value.get('descricao') <=> b.value.get('descricao')}
  
}else if(pCadastro.equals("E")){
  
  fonteEspeciesBem = Dados.patrimonio.v1.especiesBem;
  
  dadosEspeciesBem = fonteEspeciesBem.busca(campos: "descricao, codClasse, grupoBem(descricao), id").each{ itemEspeciesBem ->
    
    chave = itemEspeciesBem.id
    
    mapGeral[chave] = [
      descricao: itemEspeciesBem.descricao,
      grupoBem: itemEspeciesBem.grupoBem.descricao,
      classe: getClasse(itemEspeciesBem.codClasse),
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
  
  mapGeral = mapGeral.sort{a, b -> a.value.get('descricao') <=> b.value.get('descricao')}
  
}else if(pCadastro.equals("F")){
  
  fonteFornecedores = Dados.patrimonio.v1.pessoas.fornecedores;
  
  dadosFornecedores = fonteFornecedores.busca(campos: "id, pessoa(id, nome, cpfCnpj, email, celular, telefone), porteEmpresa").each{ itemFornecedores ->
    
    chave = itemFornecedores.id
    
    mapGeral[chave] = [
      nome: itemFornecedores.pessoa.nome,
      cpfCnpj: formataCpfCnpj(itemFornecedores.pessoa.cpfCnpj),
      endereco: getEndereco(itemFornecedores.pessoa.id),
      email: itemFornecedores.pessoa.email,
      telefone: formatarTelefone(itemFornecedores.pessoa.telefone),
      //celular: formatarTelefone(itemFornecedores.pessoa.celular),
      contaBancaria: getContaBancaria(itemFornecedores.pessoa.id),
      porte: getPorte(itemFornecedores.porteEmpresa),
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
  
  mapGeral = mapGeral.sort{a, b -> a.value.get('nome') <=> b.value.get('nome')}
  
}else if(pCadastro.equals("R")){
  
  fonteResponsaveis = Dados.patrimonio.v1.pessoas.responsaveis;
  
  dadosResponsaveis = fonteResponsaveis.busca(campos: "id, pessoa(id, nome, cpfCnpj, email, telefone), matricula, cargo(nome), naturezaCargo, funcao, complementoFuncao, funcionarioMunicipio").each{ itemResponsaveis ->
    
    chave = itemResponsaveis.id
    
    mapGeral[chave] = [
      nome: itemResponsaveis.pessoa.nome,
      cpfCnpj: formataCpfCnpj(itemResponsaveis.pessoa.cpfCnpj),
      matricula: itemResponsaveis.matricula,
      cargo: itemResponsaveis.cargo.nome,
      naturezaCargo: itemResponsaveis.naturezaCargo,
      funcao: itemResponsaveis.funcao,
      complemento: itemResponsaveis.complementoFuncao,
      funcionarioMunicipio: itemResponsaveis.funcionarioMunicipio ? 'Sim' : 'Não',
      endereco: getEndereco(itemResponsaveis.pessoa.id),
      email: itemResponsaveis.pessoa.email,
      telefone: formatarTelefone(itemResponsaveis.pessoa.telefone),
      //celular: formatarTelefone(itemFornecedores.pessoa.celular),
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
  
  mapGeral = mapGeral.sort{a, b -> a.value.get('nome') <=> b.value.get('nome')}
  
}

mapGeral.each{ chave, valor ->
  imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte



//FUNÇÕES RESERVADAS
def getClasse(idClasse){
  fonteClasses = Dados.compras.v1.classes;
  
  classe = ''
  
  dadosClasses = fonteClasses.busca(criterio: "id = $idClasse", campos: "id, descricao").each{ itemClasses ->
    classe = itemClasses.descricao
  }
  
  retornar classe
}


def getContaBancaria(idPessoa){
  conta = ''
  
  fontePessoascontasbancarias = Dados.compras.v1.pessoascontasbancarias;
  
  dadosPessoasContasBancarias = fontePessoascontasbancarias.busca(criterio: "pessoa.id = $idPessoa and padrao = true", campos: "pessoa(id), numero, digito, agencia(numeroAgencia, digitoAgencia, banco(numeroBanco))").each{ itemContasBancarias ->
    conta = itemContasBancarias.agencia.banco.numeroBanco + ' ' + itemContasBancarias.agencia.numeroAgencia + (itemContasBancarias.agencia.digitoAgencia ? '-' + itemContasBancarias.agencia.digitoAgencia : '') + ' ' + itemContasBancarias.numero + (itemContasBancarias.digito ? '-' + itemContasBancarias.digito : '')
  }
  
  retornar conta
}

def getPorte(item){
  porte = ''
  
  switch(item){
    case 'NAO_CLASSIFICADA': porte = 'Não Classificada';break;
    case 'MICROEMPRESA': porte = 'Microempresa';break;
    case 'EMPRESA_PEQUENO_PORTE': porte = 'Empresa de Pequeno Porte';break;
    case 'EMPRESA_MEDIO_PORTE': porte = 'Empresa de Médio Porte';break;
    case 'EMPRESA_GRANDE_PORTE': porte = 'Empresa de Grande Porte';break;
    case 'MICROEMPREENDEDOR_INDIVIDUAL': porte = 'Microempreendedor Individual';break;
  }
  
  retornar porte
}

def getEndereco(idPessoa){
  fonteEnderecos = Dados.patrimonio.v1.pessoas.enderecos;
  endereco = ''
  
  dadosEnderecos = fonteEnderecos.busca(criterio: "pessoa.id = $idPessoa",campos: "logradouro(tipoLogradouro(descricao), nome), municipio(nome, estado(uf)), bairro(nome), cep, numero").each{ itemEnderecos ->
    
    endereco = itemEnderecos.logradouro.tipoLogradouro.descricao + " " + itemEnderecos.logradouro.nome + ", " + (itemEnderecos.numero ? itemEnderecos.numero + ", " : ", ") + itemEnderecos.bairro.nome + " - " + itemEnderecos.municipio.nome + "/" + itemEnderecos.municipio.estado.uf + (itemEnderecos.cep ? " - " + formataCep(itemEnderecos.cep) : "") 
    
  }
  
  retornar endereco
}

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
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
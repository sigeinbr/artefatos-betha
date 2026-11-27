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
  
  razaoSocial: Esquema.caracter,
  porte: Esquema.caracter,
  cidadeEstado: Esquema.caracter,
  inscricaoEstadual: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  objetoSocial: Esquema.caracter,
  
  telefone: Esquema.objeto([
    numero: Esquema.caracter,
  ]),
  
  email: Esquema.objeto([
    email: Esquema.caracter,
  ]),
]

fonte = Dados.dinamico.v2.novo(esquema);
fonteEntidades = Dados.frotas.v1.entidades;
fonteFornecedores = Dados.compras.v1.pessoas.fornecedores;
fonteTelefones = Dados.compras.v1.pessoas.telefones;
fonteEmails = Dados.compras.v1.pessoas.emails;
fonteEnderecos = Dados.compras.v1.pessoas.enderecos;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = formataCep(itemEntidades?.cep) ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

pFornecedor = parametros.pFornecedor.selecionados?.valor
pPorte = parametros.pPorte.selecionados?.valor
pTipo = parametros.pTipo.selecionado?.valor
pOptanteSimples = parametros.pOptanteSimples.selecionado?.valor
pSituacao = parametros.pSituacao.selecionado?.valor
pObjetoSocial = parametros.pObjetoSocial.selecionados?.valor

criterioFornecedor = "id > 0"

if(pFornecedor){
  criterioFornecedor += " and id in (${pFornecedor.join(', ')})"
}

if(pPorte){
  criterioFornecedor += " and porteEmpresa in ('${pPorte.join("', '")}')"
}

if(pTipo){
  criterioFornecedor += " and pessoa.tipo = '$pTipo'"
}

if(pOptanteSimples){
  criterioFornecedor += " and optanteSimples = $pOptanteSimples"
}

if(pSituacao){
  criterioFornecedor += " and situacao = '$pSituacao'"
}

dadosFornecedores = fonteFornecedores.busca(criterio: criterioFornecedor, campos: "pessoa(id, tipo, nome, cpfCnpj, pessoaJuridica(inscricaoEstadual)), porteEmpresa, optanteSimples, situacao, camposAdicionais(padrao(objetoSocial))").each{ itemFornecedores ->
  
  if(pObjetoSocial && !(itemFornecedores.camposAdicionais.padrao.objetoSocial in pObjetoSocial)){
    return
  }
  
  objDados = [
    razaoSocial: itemFornecedores.pessoa.nome,
    cpfCnpj: formataCpfCnpj(itemFornecedores.pessoa.cpfCnpj, false),
    porte: getPorteEmpresa(itemFornecedores.porteEmpresa),
    cidadeEstado: getCidadeEstado(itemFornecedores.pessoa.id) ?: "",
    inscricaoEstadual: itemFornecedores.pessoa.pessoaJuridica.inscricaoEstadual ?: "",
    
    telefone: getTelefone(itemFornecedores.pessoa.id),
    email: getEmail(itemFornecedores.pessoa.id),
    objetoSocial: itemFornecedores.camposAdicionais.padrao.objetoSocial ?: "",
    
    entidade_cnpj: entidade_cnpj,
    entidade_endereco: entidade_endereco,
    entidade_numero: entidade_numero,
    entidade_bairro: entidade_bairro,
    entidade_nomeMunicipio: entidade_nomeMunicipio,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_cep: entidade_cep,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site
  ]
  
  imprimir objDados
  
  fonte.inserirLinha(objDados)
}


//Funções reservadas
def getCidadeEstado(idPessoa){
  cidadeEstado = ''
  cidadeEstado = fonteEnderecos.busca(criterio: "pessoa.id = $idPessoa", campos: "municipio(nome, estado(uf))").collect{it.municipio.nome + "/" + it.municipio.estado.uf}[0]
  return cidadeEstado
}

def getPorteEmpresa(porte){
 
  switch(porte){
    case 'NAO_CLASSIFICADA': porteEmpresa = 'NA';break;
    case 'MICROEMPRESA': porteEmpresa = 'ME';break;
    case 'EMPRESA_PEQUENO_PORTE': porteEmpresa = 'EPP';break;
    case 'EMPRESA_MEDIO_PORTE': porteEmpresa = 'EMP';break;
    case 'EMPRESA_GRANDE_PORTE': porteEmpresa = 'EGP';break;
    case 'MICROEMPREENDEDOR_INDIVIDUAL': porteEmpresa = 'MEI';break;
    default: porteEmpresa = '';break;
  }

  return porteEmpresa
}


def getTelefone(idPessoa){  
  listTelefone = []
  dadosTelefones = fonteTelefones.busca(criterio: "pessoa.id = $idPessoa", campos: "numero, tipo").each{ itemTelefones ->
    listTelefone << [
      numero: formatarTelefone(itemTelefones.numero, false) + " (" + itemTelefones.tipo.capitaliza+ ")"
    ]
  }
  
  return listTelefone
}

def getEmail(idPessoa){
  listEmail = []
  dadosEmails = fonteEmails.busca(criterio: "pessoa.id = $idPessoa", campos: "email").each{ itemEmails ->
    listEmail << [
      email: itemEmails.email
    ]
  }
  
  return listEmail
}

def formataCpfCnpj(pCpfCnpj, ehEntidade){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      if(ehEntidade){
        return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
      }else{
        return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}"
      }
    } else if (pCpfCnpj.length() == 14) {
      if(ehEntidade){
        return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
      }else{
        return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}"
      }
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

def formatarTelefone(pTelefone, ehEntidade){
  if(pTelefone){
    if (pTelefone.length() == 10) {
      if(ehEntidade){
        return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
      }else{
        return "(${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
      }
    }
    else if (pTelefone.length() == 11) {
      if(ehEntidade){
        return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
      }else{
        return "(${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
      }
    }
  }
  return ""
}


retornar fonte;    
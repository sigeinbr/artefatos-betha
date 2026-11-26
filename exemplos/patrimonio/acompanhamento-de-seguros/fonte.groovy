esquema = [
  apolice: Esquema.caracter,
  seguradora: Esquema.caracter,
  vigenciaInicial: Esquema.caracter,
  vigenciaFinal: Esquema.caracter,
  tipoCobertura: Esquema.caracter,
  qtdBens: Esquema.inteiro,
  totalPremio: Esquema.numero,
  totalFranquia: Esquema.numero,
  totalSegurado: Esquema.numero,
  situacao: Esquema.caracter,
  bens: Esquema.objeto([
    codigo: Esquema.caracter,
    placa: Esquema.caracter,
    descricao: Esquema.caracter,
    estadoConservacao: Esquema.caracter,
    valorPremio: Esquema.numero,
    valorFranquia: Esquema.numero,
    valorSegurado: Esquema.numero,
  ]),
  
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
fonteApolicesSeguro = Dados.patrimonio.v1.apolicesSeguro;
fonteApoliceSeguroBem = Dados.patrimonio.v1.apoliceSeguroBem;
fonteApoliceSeguroCobertura = Dados.patrimonio.v1.apoliceSeguroCobertura;


pSeguradora = parametros.pSeguradora.selecionado?.valor
pApolice = parametros.pApolice.selecionados?.valor.collect{it.toString()}
pVencimentoInicial = parametros.pVencimentoInicial?.valor?.format("yyyy-MM-dd")
pVencimentoFinal = parametros.pVencimentoFinal?.valor?.format("yyyy-MM-dd")
pBem = parametros.pBem.selecionados?.valor.collect{it.toString()}
pSituacao = parametros.pSituacao.selecionado

criterioApolice = ''
criterioApoliceBem = ''

if(pSeguradora){
  if(criterioApolice.equals('')){
    criterioApolice = "fornecedor.pessoa.id = $pSeguradora"
  }else{
    criterioApolice += " and fornecedor.pessoa.id = $pSeguradora"
  }
}

if(pApolice){
  if(criterioApolice.equals('')){
    criterioApolice = "numeroApolice in ('${pApolice.join("', '")}')"
  }else{
    criterioApolice += " and numeroApolice in ('${pApolice.join("', '")}')"
  }
}

if(pSituacao){
  if(criterioApolice.equals('')){
    criterioApolice = "situacao = '$pSituacao'"
  }else{
    criterioApolice += " and situacao = '$pSituacao'"
  }
}

if(pVencimentoInicial){
  if(criterioApolice.equals('')){
    criterioApolice = "vigenciaFinal >= $pVencimentoInicial"
  }else{
    criterioApolice += " and vigenciaFinal >= $pVencimentoInicial"
  }
}

if(pVencimentoFinal){
  if(criterioApolice.equals('')){
    criterioApolice = "vigenciaFinal <= $pVencimentoFinal"
  }else{
    criterioApolice += " and vigenciaFinal <= $pVencimentoFinal"
  }
}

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

mapSeguros = [:]

imprimir criterioApolice
idsApolices = fonteApolicesSeguro.busca(criterio: criterioApolice).collect{ it.id }

idsApolices.collate(100).each{ idApolice ->
  
  criterioApoliceBem = "apolice.id in (${idApolice.join(', ')})"
  
  if(pBem){
    criterioApoliceBem += " and bem.numeroPlaca in ('${pBem.join("', '")}')"
  }
  
  dadosApoliceSeguroBem = fonteApoliceSeguroBem.busca(criterio: criterioApoliceBem, campos: "id, bem(id, numeroRegistro, descricao, numeroPlaca, estadoConservacao(descricao)), valorPremio, valorFranquia, valorSegurado, apolice(id, situacao, numeroApolice, valorPremio, valorFranquia, valorSegurado, quantidadeBens, vigenciaInicial, vigenciaFinal, fornecedor(pessoa(nome, cpfCnpj)))").each{ itemApoliceSeguroBem ->
    
    chave = itemApoliceSeguroBem.apolice.id
    
    objBens = [
      codigo: itemApoliceSeguroBem.bem.numeroRegistro,
      placa: itemApoliceSeguroBem.bem.numeroPlaca,
      descricao: itemApoliceSeguroBem.bem.descricao,
      estadoConservacao: itemApoliceSeguroBem.bem.estadoConservacao.descricao,
      valorPremio: itemApoliceSeguroBem.valorPremio,
      valorFranquia: itemApoliceSeguroBem.valorFranquia,
      valorSegurado: itemApoliceSeguroBem.valorSegurado,
    ]
    
    if(!mapSeguros[chave]){
      mapSeguros[chave] = [
        apolice: itemApoliceSeguroBem.apolice.numeroApolice,
        seguradora: itemApoliceSeguroBem.apolice.fornecedor.pessoa.nome,
        vigenciaInicial: itemApoliceSeguroBem.apolice.vigenciaInicial.format("dd/MM/yyyy"),
        vigenciaFinal: itemApoliceSeguroBem.apolice.vigenciaFinal.format("dd/MM/yyyy"),
        tipoCobertura: getCobertura(itemApoliceSeguroBem.apolice.id),
        situacao: itemApoliceSeguroBem.apolice.situacao?.capitaliza,
        qtdBens: itemApoliceSeguroBem.apolice.quantidadeBens,
        totalPremio: itemApoliceSeguroBem.apolice.valorPremio,
        totalFranquia: itemApoliceSeguroBem.apolice.valorFranquia,
        totalSegurado: itemApoliceSeguroBem.apolice.valorSegurado,
        bens: [objBens],
        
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
      
    }else{
      mapSeguros[chave]['bens'] << objBens
    }
  }
}

mapSeguros = mapSeguros.sort{a, b -> a.value.get('seguradora') <=> b.value.get('seguradora')?:a.value.get('apolice') <=> b.value.get('apolice')}

mapSeguros.each{ chave, valor ->
  fonte.inserirLinha(valor)
}

retornar fonte

def getCobertura(idApolice){
  
  cobertura = fonteApoliceSeguroCobertura.busca(criterio: "apolice.id = $idApolice",campos: "id(cobertura(descricao))").collect{it.id.cobertura.descricao}.join(', ')
  
  return cobertura
}

def formataCpfCnpj(pCpfCnpj){
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

def formataCep(pCep){
  if (pCep) {
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formatarTelefone(pTelefone){
  if (pTelefone) {
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    } else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
}
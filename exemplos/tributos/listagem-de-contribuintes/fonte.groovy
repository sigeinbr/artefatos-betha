//ESQUEMA
esquema = [
  codigo: Esquema.inteiro,
  nome: Esquema.caracter,
  documentoCredor: Esquema.caracter,
  endereco: Esquema.caracter,
  situacao: Esquema.caracter
]

//FONTES
fonteContribuintes = Dados.tributos.v2.contribuintes;
fonteEnderecos = Dados.tributos.v2.contribuintes.enderecos;
fonte = Dados.dinamico.v2.novo(esquema)

//PARAMETROS
pPeriodoInicial = parametros.pPeriodoInicial.valor.format("yyyy-MM-dd")
pPeriodoFinal = parametros.pPeriodoFinal.valor.format("yyyy-MM-dd")
pContribuinte = parametros.pContribuinte.selecionados
pSituacao = parametros.pSituacao.selecionado
pTipo = parametros.pTipo.selecionado
pEspolio = parametros.pEspolio.selecionado

ordenacaoContribuinte = "nome asc"
criterioContribuinte = "createdIn >= '$pPeriodoInicial' and createdIn <= '$pPeriodoFinal'"

if(pContribuinte){
  criterioContribuinte += " and id in (${pContribuinte.join(', ')})"
}
if(pSituacao){
  criterioContribuinte += " and situacao = '$pSituacao'"
}
if(pTipo){
  criterioContribuinte += " and tipoPessoa = '$pTipo'"
}
if(pEspolio.toString() == 'SIM'){
  criterioContribuinte += " and nome like '%ESPÓLIO%'"
}

mapContribuinte = [:]

dadosContribuintes = fonteContribuintes.busca(criterio: criterioContribuinte, campos: "codigo, id, nome, cpfCnpj, situacao, createdIn").each { itemContribuintes ->

  chave = itemContribuintes.id
  
  mapContribuinte[chave] = [
    codigo: itemContribuintes.codigo,
    nome: itemContribuintes.nome,
    documentoCredor: itemContribuintes.cpfCnpj,
    endereco: '',
    situacao: itemContribuintes.situacao.descricao,
  ]
}

mapContribuinte.keySet().collate(100).each{ idContribuinte ->
  
  criterioEndereco = "idContribuinte in (${idContribuinte.join(', ')}) and principal = 'SIM'"
  
  dadosEnderecos = fonteEnderecos.busca(criterio: criterioEndereco, campos: "idContribuinte, enderecoFormatado").each { itemEnderecos ->
    chave = itemEnderecos.idContribuinte
    mapContribuinte[chave]['endereco'] = itemEnderecos.enderecoFormatado
  } 
}

mapContribuinte.each{ chave, valor ->
  
  fonte.inserirLinha(
    codigo: valor.codigo,
    nome: valor.nome,
    documentoCredor: valor.documentoCredor,
    endereco: valor.endereco,
    situacao: valor.situacao,
  )
}

retornar fonte
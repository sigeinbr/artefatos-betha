//ESQUEMA
esquema = [
  codigoImovel: Esquema.inteiro,
  matriculaImovel: Esquema.caracter,
  inscricaoImobiliaria: Esquema.caracter,
  enderecoLogradouro: Esquema.caracter,
  enderecoBairro: Esquema.caracter,
  enderecoNumero: Esquema.caracter,
  enderecoLoteamento: Esquema.caracter,
  enderecoCEP: Esquema.caracter,
  enderecoApto: Esquema.caracter,
  enderecoBloco: Esquema.caracter,
  enderecoDistrito: Esquema.caracter,
  enderecoCondominio: Esquema.caracter,
  proprietarioImovel: Esquema.caracter,
  situacao: Esquema.caracter,
  tipoImovel: Esquema.caracter,
  corresponsavel: Esquema.caracter,
  listHistorico: Esquema.objeto([
    dataAlteracao: Esquema.caracter,
    horarioAlteracao: Esquema.caracter,
    usuario: Esquema.caracter,
    campoAlterado: Esquema.caracter,
    itemAlterado: Esquema.caracter,
    dadoAnterior: Esquema.caracter,
    dadoAtual: Esquema.caracter,
    descricaoItem: Esquema.caracter
  ]),
]

//FONTES
fonteHistorico = Dados.tributos.v2.imoveis.historico;
fonteAutorizacoes = Dados.suite.autorizacoes.v1.autorizacoes;
fonteImoveis = Dados.tributos.v2.imoveis;
fonteProprietarios = Dados.tributos.v2.imovel.proprietarios;

fonte = Dados.dinamico.v2.novo(esquema)

//LISTAS/MAPS
mapImoveis = [:]
listDados = []

//PARAMETROS
pUsuario = parametros.pUsuario.selecionado
pPeriodoInicial = parametros.pPeriodoInicial.valor - 1.dias // REALIZADO ESTE MÉTODO POIS A FONTE NÃO ACEITA A FORMATAÇÃO DIRETA COM HORAS
pPeriodoInicial = pPeriodoInicial.format("yyyy-MM-dd")
pPeriodoFinal = parametros.pPeriodoFinal.valor + 1.dias
pPeriodoFinal = pPeriodoFinal.format("yyyy-MM-dd")
pCodigoImovel = parametros.pCodigoImovel.selecionado
pInscricaoImobiliaria = parametros.pInscricaoImobiliaria.selecionado
pProprietario = parametros.pProprietario.selecionado
pCorresponsavel = parametros.pCorresponsavel.selecionado
pLogradouro = parametros.pLogradouro.selecionado
pLoteamento = parametros.pLoteamento.selecionado

criterioImovel = ""
criterioHistoricoImovel = "dhAlteracao > $pPeriodoInicial and dhAlteracao < $pPeriodoFinal"

if(pUsuario){
  criterioHistoricoImovel += " and usuario = '$pUsuario'"
}

if(pCodigoImovel){
  if(criterioImovel == ""){
    criterioImovel = "id = $pCodigoImovel"
  }else{
    criterioImovel += " and id = $pCodigoImovel"
  }
}

if(pInscricaoImobiliaria){
  if(criterioImovel == ""){
    criterioImovel = "inscricaoImobiliariaFormatada = '$pInscricaoImobiliaria'"
  }else{
    criterioImovel += " and inscricaoImobiliariaFormatada = '$pInscricaoImobiliaria'"
  }
}

if(pProprietario){
  if(criterioImovel == ""){
    criterioImovel = "responsavel.id = $pProprietario"
  }else{
    criterioImovel += " and responsavel.id = $pProprietario"
  }
}

if(pCorresponsavel){
  if(criterioImovel == ""){
    criterioImovel = "corresponsavel.id = $pCorresponsavel"
  }else{
    criterioImovel += " and corresponsavel.id = $pCorresponsavel"
  }
}

if(pLogradouro){
  if(criterioImovel == ""){
    criterioImovel = "logradouro.id = $pLogradouro"
  }else{
    criterioImovel += " and logradouro.id = $pLogradouro"
  }
}

if(pLoteamento){
  if(criterioImovel == ""){
    criterioImovel = "loteamento.id = $pLoteamento"
  }else{
    criterioImovel += " and loteamento.id = $pLoteamento"
  }
}

dadosImoveis = fonteImoveis.busca(ordenacao: "codigo asc", criterio: criterioImovel, campos: "id, cep, codigo, tipoImovel, responsavel(nome, cpfCnpj), bairro(nome), condominio(nome), logradouro(nome), loteamento(nome), apartamento, bloco, distrito(nome), numero, corresponsavel(nome), matricula, situacao, inscricaoImobiliariaFormatada").each{ itemImoveis ->
  
  chave = itemImoveis.id
  
  mapImoveis[chave] = [
    codigoImovel: itemImoveis.codigo,
    matriculaImovel: itemImoveis.matricula,
    inscricaoImobiliaria: itemImoveis.inscricaoImobiliariaFormatada,
    enderecoLogradouro: itemImoveis.logradouro?.nome?:'',
    enderecoBairro: itemImoveis.bairro?.nome?:'',
    enderecoNumero: itemImoveis.numero?:'',
    enderecoLoteamento: itemImoveis.loteamento?.nome?:'',
    enderecoCEP: itemImoveis.cep,
    enderecoApto: itemImoveis.apartamento,
    enderecoBloco: itemImoveis.bloco,
    enderecoDistrito: itemImoveis.distrito.nome,
    enderecoCondominio: itemImoveis.condominio.nome,
    corresponsavel: itemImoveis.corresponsavel.nome,
    proprietarioImovel: itemImoveis.responsavel.nome,
    tipoImovel: itemImoveis.tipoImovel.descricao,
    situacao: itemImoveis.situacao.descricao,
    listHistorico: []
  ]
}

mapImoveis.keySet().collate(100).each{ idImovel ->
  
  criterioAux = criterioHistoricoImovel
  criterioAux += " and idImovel in (${idImovel.join(', ')})"
  
  dadosHistorico = fonteHistorico.busca(ordenacao: "dhAlteracao desc", criterio: criterioAux, campos: "dhAlteracao, usuario, idReferente, campo, descricao, anterior, atual, descricaoItem, idItem, campoItem, descricaoCampoItem").each{ itemHistorico ->
    
    chave = itemHistorico.idReferente
    
    listHistorico = [
      dataAlteracao: itemHistorico.dhAlteracao.formatar("dd-MM-yyyy"),
      horarioAlteracao: itemHistorico.dhAlteracao.formatar("hh:MM:ss").toString(),
      usuario: itemHistorico.usuario,
      campoAlterado: itemHistorico.descricao,
      itemAlterado: itemHistorico.descricaoCampoItem,
      dadoAnterior: itemHistorico.anterior,
      dadoAtual: itemHistorico.atual,
      descricaoItem: itemHistorico.descricaoItem
    ];
    
    mapImoveis[chave]['listHistorico'] << listHistorico
  }
}


mapImoveis.each{ chave, valor -> 
  if(valor.listHistorico){
    fonte.inserirLinha(valor); 
  }
}

retornar fonte
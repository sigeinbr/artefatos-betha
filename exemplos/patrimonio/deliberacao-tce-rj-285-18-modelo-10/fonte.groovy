esquema = [
  endereco: Esquema.caracter,
  municipio: Esquema.caracter,
  proprietario: Esquema.caracter,
  matricula: Esquema.caracter,
  imvTombado: Esquema.caracter,
  dtIncorporacao: Esquema.caracter,
  afetacao: Esquema.caracter,
  instrJuridico: Esquema.caracter,
  atualOcupante: Esquema.caracter,
  vlPatrimTerreno: Esquema.caracter,
  dtUltAvaliacaoTerreno: Esquema.caracter,
  vlPatrimEdificacao: Esquema.caracter,
  dtUltAvaliacaoEdificacao: Esquema.caracter,
  respPatriNome: Esquema.caracter,
  respPatriMatricula: Esquema.caracter,
  respPatriCargo: Esquema.caracter,
  respContNome: Esquema.caracter,
  respContMatricula: Esquema.caracter,
  respContCRC: Esquema.caracter,
  nomePrefeito: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema);

p_entidades = parametros.entidade.selecionado.valor
responsavelElaboracao = parametros.responsavelElaboracao.selecionado.valor;
responsavelContabilidade = parametros.responsavelContabilidade.selecionado.valor;
p_CRC = parametros.CRC?.valor?:null;

//Busca do prefeito
fonteResponsaveis = Dados.patrimonio.v1.pessoas.responsaveis;
dadosPrefeito = fonteResponsaveis.busca(
  campos: "id, matricula, complementoFuncao, pessoa(nome), cargo(nome), camposAdicionais(responsaveis(crc_responsavel))"
);

nomePrefeito = dadosPrefeito.find{ it.cargo.nome == "Prefeito" }?.pessoa?.nome?:null
//imprimir nomePrefeito

//Busca dos responsáveis
fonteResponsaveis = Dados.patrimonio.v1.pessoas.responsaveis;
dadosResponsaveis = fonteResponsaveis.busca(
  criterio: "id in ($responsavelElaboracao, $responsavelContabilidade)",
  campos: "id, matricula, complementoFuncao, pessoa(nome), cargo(nome), camposAdicionais(responsaveis(crc_responsavel))"
);

percorrer (dadosResponsaveis) { resp ->

  se(""+resp.id==""+responsavelElaboracao){
    respPatriNome = resp.pessoa.nome;
    respPatriMatricula = resp.matricula;
    respPatriCargo = resp.cargo.nome;
  }
  se(""+resp.id==""+responsavelContabilidade){
    CRC = resp.camposAdicionais?.responsaveis?.crc_responsavel?:null
    respContNome = resp.pessoa.nome;
    respContMatricula = resp.matricula;
    respContCRC = CRC != null ? resp.camposAdicionais.responsaveis.crc_responsavel : p_CRC
  }
}

fonteBens = Dados.patrimonio.v1.bens;
filtroBens = "entidade.id = $p_entidades and tipoBem.classificacao = 'IMOVEIS' and situacaoBem = 'EM_USO'"
dadosBens = fonteBens.busca(criterio: filtroBens,campos: "localizacaoFisica(endereco(logradouro(nome), numero, bairro(nome), municipio(nome))), entidade(nomeMunicipio, sigla), grupoBem(descricao), responsavel(pessoa(nome)), fornecedor(pessoa(nome)), bemImovel(matricula), situacaoBem, dataInclusao, dataAquisicao, descricao, tipoUtilizacaoBem(classificacao), organograma(descricao), bemValores(vlAquisicao, vlUltimaReavaliacao, dtUltimaReavaliacao)")

percorrer (dadosBens) { itemBens ->
  
  endereco = ""
  tombado = ""
  dtUltReavTerrenos = ""
  vlUltReavTerrenos = ""
  dataUltReavEdificacao = ""
  vlUltReavEdificacao = ""
  instJuridico = "n/d - uso próprio"
  
  se(itemBens.localizacaoFisica.endereco.logradouro.nome != ""){
    endereco = itemBens.localizacaoFisica.endereco.logradouro.nome + ", " + itemBens.localizacaoFisica.endereco.numero + ", " + itemBens.localizacaoFisica.endereco.complemento + ", " + itemBens.localizacaoFisica.endereco.bairro.nome + ", " + itemBens.localizacaoFisica.endereco.municipio.nome
  }senao{
    endereco = itemBens.descricao
  }
  
  se(itemBens.situacaoBem == "AGUARDANDO_TOMBAMENTO"){
    tombado = "NÃO"
  }senao{
    tombado = "SIM"
  }
  
  se(itemBens.tipoUtilizacaoBem.classificacao == "USO_ESPECIAL"){
    afetacao = "Uso próprio"
  }senao{
    afetacao = "Sem destinação"
  }
  
  se(itemBens.grupoBem.descricao.contains("Terrenos")){
    //imprimir "terrenos"
    se(itemBens.bemValores.dtUltimaReavaliacao == Datas.data(1800,1,1)){
      dtUltReavTerrenos = itemBens.dataAquisicao.formatar("dd/MM/yyyy")
      vlUltReavTerrenos = itemBens.bemValores.vlAquisicao
      
      dataUltReavEdificacao = "n/d"
      vlUltReavEdificacao = "n/d"
      
    }senao{
      dtUltReavTerrenos = itemBens.bemValores.dtUltimaReavaliacao.formatar("dd/MM/yyyy")
      vlUltReavTerrenos = itemBens.bemValores.vlUltimaReavaliacao
      
      dataUltReavEdificacao = "n/d"
      vlUltReavEdificacao = "n/d"
    }
  }senao{
    //imprimir "edificacao"
    se(itemBens.bemValores.dtUltimaReavaliacao == Datas.data(1800,1,1)){
      dataUltReavEdificacao = itemBens.dataAquisicao.formatar("dd/MM/yyyy")
      vlUltReavEdificacao = itemBens.bemValores.vlAquisicao
      
      dtUltReavTerrenos = "n/d"
      vlUltReavTerrenos = "n/d"
      
    }senao{
      dataUltReavEdificacao = itemBens.bemValores.dtUltimaReavaliacao.formatar("dd/MM/yyyy")
      vlUltReavEdificacao = itemBens.bemValores.vlUltimaReavaliacao
      
      dtUltReavTerrenos = "n/d"
      vlUltReavTerrenos = "n/d"
    }
  }
  /*imprimir "vlUltReavTerrenos -- $vlUltReavTerrenos"
  imprimir "dtUltReavTerrenos -- $dtUltReavTerrenos"
  imprimir "vlUltReavEdificacao -- $vlUltReavEdificacao"
  imprimir "dataUltReavEdificacao -- $dataUltReavEdificacao"*/
  
  dataIncorp = itemBens.dataInclusao.formatar("dd/MM/yyyy")
  
  //arquivo.escrever("$endereco| $itemBens.entidade.nomeMunicipio| PMI| $itemBens.bemImovel.matricula| Não| $dataIncorp| Uso Próprio| Uso Próprio| $itemBens.organograma.descricao| $vlUltReavTerrenos| $dtUltReavTerrenos| $vlUltReavEdificacao| $dataUltReavEdificacao")
  
  registro = [
    endereco: endereco,
    municipio: itemBens.entidade?.nomeMunicipio?:null,
    proprietario: itemBens.entidade?.sigla?:null,
    matricula: itemBens.bemImovel?.matricula?:null,
    imvTombado: "Não",
    dtIncorporacao: dataIncorp,
    afetacao: "Uso Próprio",
    instrJuridico: "Uso Próprio",
    atualOcupante: itemBens.organograma?.descricao?:null,
    vlPatrimTerreno: vlUltReavTerrenos,
    dtUltAvaliacaoTerreno: dtUltReavTerrenos,
    vlPatrimEdificacao: vlUltReavEdificacao,
    dtUltAvaliacaoEdificacao: dataUltReavEdificacao,
    respPatriNome: respPatriNome,
    respPatriMatricula: respPatriMatricula,
    respPatriCargo: respPatriCargo,
    respContNome: respContNome,
    respContMatricula: respContMatricula,
    respContCRC: respContCRC,
    nomePrefeito: nomePrefeito
  ]
  //imprimir registro
  
  fonte.inserirLinha(registro)
}

retornar fonte
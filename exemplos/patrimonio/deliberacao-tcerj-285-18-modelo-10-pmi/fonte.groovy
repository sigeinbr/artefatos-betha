esquema = [
  endereco: Esquema.caracter,
  nomeMunicipio: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  matricula: Esquema.caracter,
  tombado: Esquema.caracter,
  dataIncorp: Esquema.caracter,
  afetacao: Esquema.caracter,
  instrJuridico: Esquema.caracter,
  descOrganograma: Esquema.caracter,
  vlUltReavTerrenos: Esquema.caracter,
  dtUltReavTerrenos: Esquema.caracter,
  vlUltReavEdificacao: Esquema.caracter,
  dataUltReavEdificacao: Esquema.caracter
  ]

fonte = Dados.dinamico.v2.novo(esquema)

p_entidades = parametros.entidade.selecionado.valor

fonteBens = Dados.patrimonio.v1.bens;
filtroBens = "entidade.id = $p_entidades and tipoBem.classificacao = 'IMOVEIS' and situacaoBem = 'EM_USO'"
dadosBens = fonteBens.busca(criterio: filtroBens,campos: "localizacaoFisica(endereco(logradouro(nome), numero, bairro(nome), municipio(nome))), entidade(nomeMunicipio), grupoBem(descricao), responsavel(pessoa(nome)), fornecedor(pessoa(nome)), bemImovel(matricula), situacaoBem, dataInclusao, dataAquisicao, descricao, tipoUtilizacaoBem(classificacao), organograma(descricao), bemValores(vlAquisicao, vlUltimaReavaliacao, dtUltimaReavaliacao)")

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
    imprimir "terrenos"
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
    imprimir "edificacao"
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
  
  registro = [
    endereco: endereco,
    nomeMunicipio: itemBens.entidade.nomeMunicipio,
    nomeEntidade: "PMI",
    matricula: itemBens?.bemImovel?.matricula?:"",
    tombado: "Não",
    dataIncorp: dataIncorp,
    afetacao: "Uso Próprio",
    instrJuridico: "Uso Próprio",
    descOrganograma: itemBens.organograma.descricao,
    vlUltReavTerrenos: vlUltReavTerrenos,
    dtUltReavTerrenos: dtUltReavTerrenos,
    vlUltReavEdificacao: vlUltReavEdificacao,
    dataUltReavEdificacao: dataUltReavEdificacao
    ]
	
  imprimir registro
  
  fonte.inserirLinha(registro)
  
}

retornar fonte;
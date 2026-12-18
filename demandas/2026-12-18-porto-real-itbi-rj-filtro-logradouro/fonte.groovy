//Importações
enumerador = importar "enumerador";

//Funções
funcaoComprador = { busqComprador, anoCadastro ->
  imprimir "busqComprador -> " + busqComprador
  filtroCompra = "comprador.id = ${busqComprador} and transferenciaImovel.anoCadastro = " + anoCadastro
  retornoCompra = Dados.tributos.v2.transferenciasImoveis.compra.busca(criterio:filtroCompra)
  
  ListaCompra = []
  retornoCompra.each{ itCompra ->
    ListaCompra.add(itCompra.dadosVenda.item.transferenciaImovel.codigo)
  }
  retornar ListaCompra.unique().join(',')
}

funcaoVendedor = { busqVendedor, anoCadastro ->
  imprimir "busqVendedor -> " + busqVendedor 
  filtroVenda = "vendedor.id = ${busqVendedor} and transferenciaImovel.anoCadastro = " + anoCadastro
  retornoVenda = Dados.tributos.v2.transferenciasImoveis.venda.busca(criterio:filtroVenda)
  
  ListaVenda = []
  retornoVenda.each{ itVenda ->
    ListaVenda.add(itVenda.item.transferenciaImovel.codigo)
  }   
  retornar ListaVenda.unique().join(',')
}

funcaoImovel = { busqImovel, anoCadastro ->
  imprimir "busqImovel -> " + busqImovel
  filtroImovel = "imovel.id = ${busqImovel} and transferenciaImovel.anoCadastro = " + anoCadastro
  retornoImovel = Dados.tributos.v2.transferenciasImoveis.itens.busca(criterio:filtroImovel)
  
  ListaImovel = []
  retornoImovel.each{ itImovel ->
    ListaImovel.add(itImovel.transferenciaImovel.codigo)
  }
  retornar ListaImovel.join(',')
}

funcaoBairro = { busqBairro, anoCadastro ->
  imprimir "busqBairro -> " + busqBairro
  // Imóveis do bairro (a fonte de itens do ITBI não filtra por bairro)
  mapaImoveisBairro = [:]
  Dados.tributos.v2.imoveis.busca(criterio: "bairro.id = ${busqBairro}", campos: "id").each { itImovelBairro ->
    mapaImoveisBairro[itImovelBairro.id.toString()] = true
  }
  se (mapaImoveisBairro.size() == 0){
    retornar ""
  }

  criterioItensBairro = ""
  se (anoCadastro){
    criterioItensBairro = "transferenciaImovel.anoCadastro = " + anoCadastro
  }

  ListaBairro = []
  Dados.tributos.v2.transferenciasImoveis.itens.busca(criterio: criterioItensBairro, campos: "imovel(id), transferenciaImovel(codigo)").each { itItemBairro ->
    se (itItemBairro.imovel?.id && mapaImoveisBairro[itItemBairro.imovel.id.toString()]){
      ListaBairro.add(itItemBairro.transferenciaImovel.codigo)
    }
  }
  retornar ListaBairro.unique().join(',')
}

funcaoLogradouro = { busqLogradouro, anoCadastro ->
  imprimir "busqLogradouro -> " + busqLogradouro
  // Imóveis do logradouro (a fonte de itens do ITBI não filtra por logradouro)
  mapaImoveisLogradouro = [:]
  Dados.tributos.v2.imoveis.busca(criterio: "logradouro.id = ${busqLogradouro}", campos: "id").each { itImovelLogradouro ->
    mapaImoveisLogradouro[itImovelLogradouro.id.toString()] = true
  }
  se (mapaImoveisLogradouro.size() == 0){
    retornar ""
  }

  criterioItensLogradouro = ""
  se (anoCadastro){
    criterioItensLogradouro = "transferenciaImovel.anoCadastro = " + anoCadastro
  }

  ListaLogradouro = []
  Dados.tributos.v2.transferenciasImoveis.itens.busca(criterio: criterioItensLogradouro, campos: "imovel(id), transferenciaImovel(codigo)").each { itItemLogradouro ->
    se (itItemLogradouro.imovel?.id && mapaImoveisLogradouro[itItemLogradouro.imovel.id.toString()]){
      ListaLogradouro.add(itItemLogradouro.transferenciaImovel.codigo)
    }
  }
  retornar ListaLogradouro.unique().join(',')
}

//Critérios
criterioTransferencia = ""

//Listas
ListaGeral = [:]

contador = 1

//Fontes
FonteTransferencia = Dados.tributos.v2.transferenciasImoveis
FonteItens = Dados.tributos.v2.transferenciasImoveis.itens
FonteCompra = Dados.tributos.v2.transferenciasImoveis.compra
FonteVenda = Dados.tributos.v2.transferenciasImoveis.venda
FonteProcessos = Dados.tributos.v2.transferenciaImoveis.processos

//Esquema
esquema = [
  idTransferencia: Esquema.inteiro,
  nroItbi: Esquema.inteiro,
  situacao: Esquema.caracter,
  dataCadastro: Esquema.caracter,
  dataTransferencia: Esquema.caracter,
  anoCadastro: Esquema.numero,
  tipoCobranca: Esquema.caracter,
  statusCertidaoITBI: Esquema.caracter,
  geral: Esquema.lista(Esquema.objeto([
    tipo: Esquema.caracter,
    inscricao: Esquema.caracter,
    inscricaoIncra : Esquema.caracter,
    enderecoImovel: Esquema.caracter,
    codigoReduzido: Esquema.inteiro,
    nomeComprador: Esquema.caracter,
    codigoComprador: Esquema.caracter,
    valorDeclarado: Esquema.numero, //base de calculo do ITBI
    valorAVista: Esquema.numero, //quando ha financiamento, e o valor da entrada
    valorFinanciado: Esquema.numero,
    valorItbi: Esquema.numero,
    nomeVendedor: Esquema.caracter,
    codigoVendedor: Esquema.caracter,
    percVendedor: Esquema.numero,
    percVendido: Esquema.numero,
    nomeCartorio: Esquema.caracter,
    aliqConstruida: Esquema.numero, //aliquota benfeitora
    aliqFinanciado: Esquema.numero,
    aliqOutros: Esquema.numero,
    areaTerreno: Esquema.numero,
    areaConstruida: Esquema.numero,
    valorVendaTerreno: Esquema.numero,
    valorVendaConstrucao: Esquema.numero,
    valorFinanciado: Esquema.numero,
    valorOutros: Esquema.numero,
    valorITBI: Esquema.numero,
    comentario: Esquema.caracter
  ]))
  
]

fonte = Dados.dinamico.v2.novo(esquema);

//PARAMETROS TRANSFERENCIA
se (parametros.situacao?.valor){
  paramSituacao = parametros.situacao?.valor
  
  se (criterioTransferencia != ''){
    criterioTransferencia += " and "
  }
  criterioTransferencia += "situacao = '$paramSituacao'"
}

se (parametros.tipo?.valor){
  paramtipo = parametros.tipo?.valor
  
  se (criterioTransferencia != ''){
    criterioTransferencia += ' and '
  }
  criterioTransferencia += "tipoCobranca = '$paramtipo'"
}

se (parametros.nroItbi?.valor){
  paramnroItbi = parametros.nroItbi?.valor
  
  se (criterioTransferencia != ''){
    criterioTransferencia += ' and '
  }
  criterioTransferencia += "codigo = $paramnroItbi"
}

se (parametros.anoCadastro?.valor){
  paramnroAno = parametros.anoCadastro?.valor
  
  se (criterioTransferencia != ''){
    criterioTransferencia += ' and '
  }
  criterioTransferencia += "anoCadastro = $paramnroAno"
}

se (parametros.comprador?.valor){
  paramComprador = funcaoComprador(parametros.comprador?.valor, parametros.anoCadastro?.valor)
  
  se (paramComprador.size() == 0){
    suspender "Nenhuma transferencia encontrada para esse comprador! "
  }
  
  se (criterioTransferencia != ''){
    criterioTransferencia += ' and '
  }
  criterioTransferencia += "codigo in ($paramComprador)"
}

se (parametros.vendedor?.valor){
  paramVendedor = funcaoVendedor(parametros.vendedor?.valor, parametros.anoCadastro?.valor)
  
  se (paramVendedor.size() == 0){
    suspender "Nenhuma transferencia encontrada para esse vendedor! "
  }
  
  se (criterioTransferencia != ''){
    criterioTransferencia += ' and '
  }
  criterioTransferencia += "codigo in ($paramVendedor)"
}

se (parametros.imovel?.valor){
  paramImovel = funcaoImovel(parametros.imovel?.valor, parametros.anoCadastro?.valor)
  
  se (paramImovel.size() == 0){
    suspender "Nenhuma transferencia encontrada nesse imóvel! "
  }

  se (criterioTransferencia != ''){
    criterioTransferencia += ' and '
  }
  criterioTransferencia += "codigo in ($paramImovel)"
}

se (parametros.bairro?.valor){
  paramBairro = funcaoBairro(parametros.bairro?.valor, parametros.anoCadastro?.valor)
  
  se (paramBairro.size() == 0){
    suspender "Nenhum ITBI encontrado para imóveis desse bairro! "
  }
  
  se (criterioTransferencia != ''){
    criterioTransferencia += ' and '
  }
  criterioTransferencia += "codigo in ($paramBairro)"
}

se (parametros.logradouro?.valor){
  paramLogradouro = funcaoLogradouro(parametros.logradouro?.valor, parametros.anoCadastro?.valor)
  
  se (paramLogradouro.size() == 0){
    suspender "Nenhum ITBI encontrado para imóveis desse logradouro! "
  }
  
  se (criterioTransferencia != ''){
    criterioTransferencia += ' and '
  }
  criterioTransferencia += "codigo in ($paramLogradouro)"
}

comentario = ""

// Endereço de cada imóvel (cache: o mesmo imóvel pode estar em vários ITBIs)
mapaEnderecoImovel = [:]

//Começo do Relatório
imprimir "Critério: " + criterioTransferencia


//transferencia = FonteTransferencia.busca(criterio:criterioTransferencia)
transferencia = FonteTransferencia.busca(criterio: criterioTransferencia, campos: "id, codigo, dataCadastro, dataTransferencia, tipoCobranca, statusCertidaoITBI, situacao, anoCadastro")
transferencia.each { itTransferencia ->
  
  ListaImovel = []
  idTransferencia = itTransferencia.id
  nroItbi = itTransferencia.codigo
  situacao = enumerador.converter(itTransferencia.situacao).valor
  dataCadastro = Datas.formatar(itTransferencia.dataCadastro, "dd/MM/yyyy")
  dataTransferencia = Datas.formatar(itTransferencia.dataTransferencia, "dd/MM/yyyy")
  // 01/01/1800 = ITBI ainda nao transferido (data vazia no sistema)
  se (dataTransferencia == "01/01/1800"){
    dataTransferencia = ""
  }
  anoCadastro =itTransferencia.anoCadastro
  tipoCobranca = itTransferencia.tipoCobranca.descricao
  statusCertidaoITBI = itTransferencia.statusCertidaoITBI
  
  
  
  itens = FonteItens.busca(criterio:"transferenciaImovel.id = ${itTransferencia.id}")
  itens.each{ itItens ->
      tipo = enumerador.converter(itItens.imovel.tipoImovel).valor
      inscricao = itItens.imovel.inscricaoImobiliariaFormatada
      codigoReduzido = itItens.imovel.codigo
      inscricaoIncra = itItens.inscricaoIncra
      enderecoImovel = ""
      chaveImovel = itItens?.imovel?.id?.toString()
      se (chaveImovel && chaveImovel != "0"){
        se (mapaEnderecoImovel[chaveImovel] == null){
          mapaEnderecoImovel[chaveImovel] = ""
          Dados.tributos.v2.imoveis.busca(criterio: "id = ${chaveImovel}", campos: "id, enderecoFormatado").each { itEndereco ->
            mapaEnderecoImovel[chaveImovel] = itEndereco.enderecoFormatado ?: ""
          }
        }
        enderecoImovel = mapaEnderecoImovel[chaveImovel]
      }
    
    
    
    
    se (itItens?.imovel?.id.toString() != "0"){
      criterioCompra = "transferenciaImovel.id = ${itTransferencia.id} and imovel.id = ${itItens.imovel.id}"
    } senao {
      criterioCompra = "transferenciaImovel.id = ${itTransferencia.id}"
    }
    
    compra = FonteCompra.busca(criterio:criterioCompra)
    compra.each { itCompra ->
      nomeComprador = itCompra.comprador.nome
      codigoComprador = itCompra.comprador.codigo
      valorDeclarado = itCompra.vlDeclarado
      valorAVista = itCompra.vlVendaAVista
      valorFinanciado = itCompra.vlFinanciado
      valorItbi = itCompra.vlItbi
      
      percVendedor = itCompra.dadosVenda.percentualVendedor
      percVendido = itCompra.percVendido
      nomeCartorio = itCompra.dadosVenda.item.cartorio.nome
      aliqConstruida = itCompra.dadosVenda.item.aliquotaBenfeitoria //aliquota benfeitora
      aliqFinanciado = itCompra.dadosVenda.item.aliquotaFinanciado
      aliqOutros = itCompra.dadosVenda.item.aliquotaOutros
      areaTerreno = itCompra.dadosVenda.item.vlAreaTotalTerrenoUnidade
      areaConstruida = itCompra.dadosVenda.item.vlAreaTotalConstruidaUnidade
      valorVendaTerreno = itCompra.dadosVenda.item.vlVendaTerreno
      valorVendaConstrucao = itCompra.dadosVenda.item.vlVendaConstrucao
      valorFinanciado = itCompra.vlFinanciado
      valorOutros = itCompra.vlOutros
    }
    
    se (itItens?.imovel?.id.toString() != "0"){
      criterioVenda = "transferenciaImovel.id = ${itTransferencia.id} and imovel.id = ${itItens.imovel.id}"
    } senao {
      criterioVenda = "transferenciaImovel.id = ${itTransferencia.id}"
    }
    
    venda = FonteVenda.busca(criterio:criterioVenda)
    venda.each { itVenda ->    
      nomeVendedor = itVenda.vendedor.nome
      codigoVendedor = itVenda.vendedor.codigo
    }
    
    processos = FonteProcessos.busca(parametros:["idTransferenciaImoveis":itTransferencia.id])
    processos.each { itProcessos ->
      comentario = itProcessos.comentario
    }
    
    ListaImovel << [
      tipo: tipo,
      inscricao: inscricao,
      inscricaoIncra : inscricaoIncra,
      enderecoImovel: enderecoImovel,
      codigoReduzido: codigoReduzido,
      nomeComprador: nomeComprador,
      codigoComprador: codigoComprador,
      valorDeclarado: valorDeclarado,
      valorAVista: valorAVista,
      valorFinanciado: valorFinanciado,
      valorItbi: valorItbi,
      nomeVendedor: nomeVendedor,
      codigoVendedor: codigoVendedor,
      percVendedor: percVendedor,
      percVendido: percVendido,
      nomeCartorio: nomeCartorio,
      aliqConstruida: aliqConstruida, //aliquota benfeitora
      aliqFinanciado: aliqFinanciado,
      aliqOutros: aliqOutros,
      areaTerreno: areaTerreno,
      areaConstruida: areaConstruida,
      valorVendaTerreno: valorVendaTerreno,
      valorVendaConstrucao: valorVendaConstrucao,
      valorFinanciado: valorFinanciado,
      valorOutros: valorOutros,
      comentario: comentario.replace("\r", "").replace("\n", "")
    ]
  }

  ListaGeral << [
    idTransferencia: idTransferencia,
  	nroItbi: nroItbi,
  	situacao: situacao,
  	dataCadastro: dataCadastro,
  	dataTransferencia: dataTransferencia,
  	anoCadastro: anoCadastro,
  	tipoCobranca: tipoCobranca,
  	statusCertidaoITBI: statusCertidaoITBI,
    geral:ListaImovel
  ]
  
  fonte.inserirLinha(ListaGeral)
  imprimir ListaGeral
}
retornar fonte
// 2026-12-18
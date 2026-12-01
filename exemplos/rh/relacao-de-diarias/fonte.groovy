//Esquema
esquema = [
  matricula: 	   Esquema.caracter,
  nome: 	  	   Esquema.caracter,
  cargo: 	  	   Esquema.caracter,
  cpf: 		  	   Esquema.caracter,
  organograma: 	   Esquema.caracter,
  dataSolicitacao:   Esquema.caracter,
  observacao:      Esquema.caracter,
  numeroControle:  Esquema.caracter,
  destino: 		   Esquema.caracter,
  finalidade: 	   Esquema.caracter,
  dataAutorizacao: Esquema.caracter,
  dataPartidaInicial: Esquema.caracter,
  dataRetornoFinal: Esquema.caracter,
  valorTotalDiarias:   Esquema.numero,
  
  listDestinos:    Esquema.objeto([
    cidadeOrigem:	 Esquema.caracter,
    cidadeChegada:   Esquema.caracter,
    dataPartida:	 Esquema.caracter,
    dataRetorno:	 Esquema.caracter,
    descricao:       Esquema.caracter,
    transporte:      Esquema.caracter,    
  ]),
  
  listDespesas:    Esquema.objeto([
    tipoDiaria:    Esquema.caracter,
    quantidade:    Esquema.caracter,
    valorUnitario: Esquema.numero,
    valorTotal:    Esquema.numero,
  ]),
]

//Todas as fontes que estão sendo usadas
fonte = Dados.dinamico.v2.novo(esquema);
fonteDiaria = Dados.rh.v1.diaria;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

//parametros
pMatricula = parametros.pMatricula?.selecionados?.valor?:nulo;
pDataInicial =  parametros.pDataInicial.valor.format('yyyy-MM-dd');
pDataFinal =  parametros.pDataFinal.valor.format('yyyy-MM-dd');

//filtro
filtroDiaria  = "dataSolicitacao >= $pDataInicial and dataSolicitacao <= $pDataFinal"

if(pMatricula){
  filtroDiaria += " and matricula.id in (${pMatricula.join(', ')})"
}

//Cria o map
mapDiaria = [:]
mapMatriculas = [:]

//DADOS GERAIS DA DIÁRIA
dadosDiaria = fonteDiaria.busca(criterio: filtroDiaria, campos: "matricula(id), destinos(distancia(id, cidadeSaida, cidadeChegada, distanciaPercorrida, latitudeSaida, longitudeSaida, latitudeChegada, longitudeChegada), id, descricao, meioTransporte, dataPartida, dataRetorno), despesas(tipoDiaria(id, descricao, valorUnitario, inicioVigencia, vigencia), id, quantidade, valorUnitario, valorTotal), responsavelAprovacao(id, tipo), id, observacao, dataSolicitacao, numeroControle, finalidade, dataAutorizacao").collect{ it }

idsMatriculas = dadosDiaria.matricula.id

idsMatriculas.collate(100).each{ idMatricula ->
  
  dadosMatriculas = fonteMatriculas.busca(criterio: "id in (${idMatricula.join(', ')})", campos: "id, funcionario(cargoComissionado(descricao)), organograma(numero, descricao), pessoa(nome, cpf, id), codigoMatricula(numero, contrato)").each{ itemMatriculas ->
    
    chave = itemMatriculas.id
    
    mapMatriculas[chave] = [
      matricula: itemMatriculas.codigoMatricula.numero + (itemMatriculas.codigoMatricula.contrato != 0 ? "-" + itemMatriculas.codigoMatricula.contrato : ""),
      nome: getNomeSocial(itemMatriculas.pessoa.id)?:itemMatriculas.pessoa.nome,
      cargo: itemMatriculas.funcionario.cargoComissionado.descricao,
      cpf: itemMatriculas.pessoa.cpf,
      organograma: itemMatriculas.organograma.numero + ' - ' + itemMatriculas.organograma.descricao,
    ]
  }
}


dadosDiaria.each{ itemDiaria ->
  
  objDados = [
    dataSolicitacao: itemDiaria.dataSolicitacao.format("dd/MM/yyyy"),
    observacao: itemDiaria.observacao,
    numeroControle: itemDiaria.numeroControle,
    finalidade: itemDiaria.finalidade,
    dataAutorizacao: itemDiaria.dataAutorizacao.format("dd/MM/yyyy"),
    valorTotalDiarias: 0.0,
    dataPartidaInicial: '',
    dataRetornoFinal: '',
    listDestinos: [],
    listDespesas: []
  ]
  
  objDados << mapMatriculas[itemDiaria.matricula.id]
  
  // PREENCHER DADOS DOS DESTINOS
  
  destinoFinal = ""
  primeiraSaida = Datas.data(2999,12,31)
  ultimoRetorno = Datas.data(1900,01,01)
  
  itemDiaria.destinos.each{ itemDestinos ->
    
    if(itemDestinos.dataPartida < primeiraSaida) {
      primeiraSaida = itemDestinos.dataPartida
      objDados.dataPartidaInicial = itemDestinos.dataPartida.format("dd/MM/yyyy")
    }
    
    if(itemDestinos.dataRetorno > ultimoRetorno) {
      ultimoRetorno = itemDestinos.dataRetorno
      objDados.dataRetornoFinal = itemDestinos.dataRetorno.format("dd/MM/yyyy")
    }
    
    
    objDados.listDestinos << [
      cidadeOrigem:  itemDestinos.distancia.cidadeSaida,
      cidadeChegada: itemDestinos.distancia.cidadeChegada,
      dataPartida: 	 itemDestinos.dataPartida.format("dd/MM/yyyy"),
      dataRetorno: 	 itemDestinos.dataRetorno.format("dd/MM/yyyy"),
      descricao: 	 itemDestinos.descricao,
      transporte:    itemDestinos.$meioTransporte.descricao,
    ]
  }
  
  itemDiaria.despesas.each{ itemDespesas ->
    objDados.dataPartidaInicial = objDados.dataPartidaInicial
    objDados.dataRetornoFinal = objDados.dataRetornoFinal
    objDados.valorTotalDiarias += itemDespesas.valorTotal
    objDados.listDespesas << [
      tipoDiaria: itemDespesas.tipoDiaria.descricao,
      quantidade: itemDespesas.quantidade,
      valorUnitario: itemDespesas.valorUnitario,
      valorTotal: itemDespesas.valorTotal,
    ]
  }
  
  chave = [
    idMatricula: itemDiaria.matricula.id,
    idDiaria: itemDiaria.id,
  ]
  
  
  if(!mapDiaria[chave]){
    mapDiaria[chave] = objDados
  }else{
    mapDiaria[chave]  << objDados
  }
}

mapDiaria.each{ chave, valor ->
  imprimir valor
  fonte.inserirLinha(valor);
}

retornar fonte;

def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}
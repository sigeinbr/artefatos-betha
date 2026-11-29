/*fonteRotas = Dados.frotas.v1.controlesViagem.rotas;
filtroRotas = "controleViagem.id = 4928563"
dadosRotas = fonteRotas.busca(criterio: filtroRotas,campos: "controleViagem(dataRegistro, dataSaida, dataChegada, funcionario(pessoa(nome)), organograma(id)), rotasTrafego(enderecoSaida, enderecoChegada)")

percorrer (dadosRotas) { itemRotas ->
  organograma = itemRotas.organograma.id
  nome = itemRotas.controleViagem.funcionario.pessoa.nome
  dataDiaria = itemRotas.controleViagem.dataRegistro
  dataPartida = itemRotas.controleViagem.dataSaida
  dataRetorno = itemRotas.controleViagem.dataChegada
  enderecoPartida = itemRotas.rotasTrafego.enderecoSaida
  enderecoRetorno = itemRotas.rotasTrafego.enderecoChegada*/
  
  dados = [
    exercicio: 2026,
    numeroCadastro: 5,
    data: "2026-10-02",
    credor: [id: 8086604],
    organograma: [id: 0],
    finalidade: "Teste",
    destinos: [
      municipioOrigem: [id: 9702],
      municipioDestino: [id: 9702],
      dataPartida: "",
      horaPartida: "",
      dataRetorno: "",
      horaRetorno: "",
      naturezaDiaria: [id: 11118],
      quantidade: 1,
      valor: 100
    ]
  ]
  imprimir dados
  
  url = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/diarias"
  requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  /*requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', 'Bearer ' + token);*/
  requisicao = requisicao.POST(dados , Http.JSON);
  requisicao.conteudo()
  
//}
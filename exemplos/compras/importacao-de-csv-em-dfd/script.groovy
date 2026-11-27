p_entidade = parametros.p_entidade.selecionado.valor
p_exercicio = parametros.p_exercicio.valor
// Recebe o CSV
conteudoCSV = parametros.conteudoCSV?.valor ?: nulo

arquivo = Arquivo.ler(conteudoCSV, 'csv', [
  encoding: 'UTF-8'
])

// Pula cabeçalho
arquivo.pularLinhas(1)

percorrer(enquanto: { arquivo.contemProximaLinha() }) {
  
  linha = arquivo.lerLinha()
  
  se(!linha){
    continuar()
  }
  
  // separa manualmente pelo |
  dados = linha.split("\\|", -1)
  
  se(dados.length < 13){
    imprimir "Linha ignorada: ${linha}"
    continuar()
  }
  
  numero = dados[0]?.trim()
  organograma = dados[1]?.trim()
  objeto = dados[2]?.trim()
  descricao = dados[3]?.trim()
  categoria = dados[4]?.trim()
  quantidade = dados[5]?.trim()
  unidade = dados[6]?.trim()
  valor = dados[7]?.trim()
  natureza = dados[8]?.trim()
  modalidade = dados[9]?.trim()
  prazo = dados[10]?.trim()
  situacao = dados[11]?.trim()
  prioridade = dados[12]?.trim()
  
  /*fonteOrganogramas = Dados.compras.v1.organogramas;
  filtroOrganogramas = ""
  dadosOrganogramas = fonteOrganogramas.busca(
    criterio: filtroOrganogramas,
    campos: "id, descricao"
  )
  
  percorrer (dadosOrganogramas) { itemOrganogramas ->
    imprimir "organograma_descricao" + itemOrganogramas
  }*/
  
  fonteOrganogramas = Dados.compras.v1.organogramas;
  filtroOrganogramas = "descricao like '%$organograma'%"
  dadosOrganogramas = fonteOrganogramas.busca(
    criterio: filtroOrganogramas,
    campos: "id, descricao"
  )
  
  percorrer (dadosOrganogramas) { itemOrganogramas ->
    imprimir "organograma_descricao" + itemOrganogramas
  }
  
  conteudo = [
    organograma: [id: organograma],
    //data: ipa.processoAdministrativo.dataProcesso + 1.anos,
    //responsavel: [id: responsavel],
    entidadeGestora: [id: p_entidade],
    entidade: [id: p_entidade],
    justificativaContratacao: descricao,
    descricao: objeto,
    grauPrioridade: [
      valor: prioridade, 
      descricao: prioridade
    ],
    dfdVinculado: [id: 0],
    dataEstimada: "",
    codigoContratacaoFutura: "",
    nomeContratacaoFutura: "",
    situacao: [
      valor: "EM_EDICAO",
      descricao: "EM_EDICAO"
    ],
    planoContratacaoAnual: [id: null],
    qtdTotal: quantidade,
    valorTotal: valor,
    exercicio: p_exercicio
  ]
  //imprimir "JSON --> " + JSON.escrever(conteudo)
  
  /*url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${p_exercicio}/documento-formalizacao-demanda"
requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
requisicao = requisicao.POST(conteudo , Http.JSON);
requisicao.imprimir()
idDFD = requisicao.conteudo()*/
  
}
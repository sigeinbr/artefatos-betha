p_exercicio = parametros.exercicio.valor;
p_almoxarifado = parametros.almoxarifadoId.valor;
p_token = parametros.token.valor;
p_organograma = parametros.organogramaId.valor;

imprimir "parametros: $p_almoxarifado - $p_organograma"

endPoint = "https://services.almoxarifado.betha.cloud/estoque-services/api"

fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
criterioMovimento = "almoxarifado.id = $p_almoxarifado"
campos = "almoxarifado(id, descricao), material(id, descricao), materialEspecificacao(id), id, tipoMovimento, dataHoraMovimento, quantidadeMovimento, valorTotalMovimento, saldoFisico, saldoFinanceiro, organograma(id)"

listaItens = []

dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(criterio: criterioMovimento, campos: campos).groupBy{it.material.id}.each { k, v ->
  saldoFisico = v.sum{ a ->
    a.tipoMovimento == "ENTRADA" ? a.quantidadeMovimento : -a.quantidadeMovimento
  }?:0
  saldoFinanceiro = v.sum{ a ->
    a.tipoMovimento == "ENTRADA" ? a.valorTotalMovimento : -a.valorTotalMovimento
  }?:0
  
  se(saldoFinanceiro < 0  && saldoFisico == 0){
    valorAjustar = -saldoFinanceiro
    //imprimir "materialId: ${k}, saldoFinanceiro: ${saldoFinanceiro}, valor do ajuste: ${valorAjustar}"
    imprimir "materialId: ${k}, Almoxarifado: ${v[0].almoxarifado.id}, saldoFinanceiro: ${saldoFinanceiro}, valor do ajuste: ${valorAjustar}, organograma: ${v[0].organograma.id}"
    
    
    listaItens << [
      material: [
        id: k
      ],
      materialEspecificacao: [
        id: v[0].materialEspecificacao.id
      ],
      quantidadeItem: 0,
      saldoFinanceiro: valorAjustar
    ]
  }
}

soma = listaItens.sum{it.saldoFinanceiro}

// post entrada

conteudoEntrada = [
  almoxarifado: [
    id: p_almoxarifado
  ],
  organograma: [
    id: p_organograma
  ],
  dataCadastro: "2024-12-26 17:00:00",
  objeto: "Ajuste item com saldo financeiro errado.",
  valorEntrada: soma,
]

json = JSON.escrever(conteudoEntrada)
imprimir "Conteudo Entrada: " + json

url = "${endPoint}/exercicios/${p_exercicio}/almoxarifados/${p_almoxarifado}/entradas"
servico = Http.servico(url).cabecalho('Authorization', "Bearer ${p_token}").POST(json, Http.JSON)
respostaEntrada = servico.json()

if(servico.codigo() == 201){
  imprimir "Sucesso! Status: ${servico.codigo()}"
}else{
  imprimir "Erro de requisição! Status: ${servico.codigo()}"
}
imprimir "RespostaEntrada: $respostaEntrada"

idEntrada = respostaEntrada

//post entradaItem

listaItens.each{ it ->
  conteudoEntradaItem = [
    entrada: [
      id: idEntrada
    ],
    material: [
      id: it.material.id
    ],
    materialEspecificacao: [
      id: it.materialEspecificacao.id
    ],
    quantidadeItem: 0,
    valorUnitario: 0,
    valorTotal: it.saldoFinanceiro,
    precoMedio: 0,
    saldoFisico: 0,
    saldoFinanceiro: 0
  ]
  
  json = JSON.escrever(conteudoEntradaItem)
  
  urlItens = "${url}/${idEntrada}/itens"
  
  servicoItem = Http.servico(urlItens).cabecalho('Authorization', "Bearer ${p_token}").POST(json, Http.JSON)
  respostaEntradaItem = servicoItem.json()
  
  if(servicoItem.codigo() == 201){
    imprimir "Sucesso! Status: ${servicoItem.codigo()}"
  }else{
    imprimir "Erro de requisição! Status: ${servicoItem.codigo()}"
  }
  imprimir "RespostaEntradaItem: $respostaEntradaItem"
} 
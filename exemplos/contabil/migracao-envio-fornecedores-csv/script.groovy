arquivoCSV = parametros.arquivoCSV.valor
arquivoCSV = Arquivo.ler(arquivoCSV, 'csv')
listaEnvio = []

percorrer(enquanto: {arquivoCSV.contemProximaLinha()}) {
  linha = arquivoCSV.lerLinha().split('¬')
  
  listaEnvio << [
    conteudo:[
      nome: linha[1].trim(),
      cpfCnpj: linha[2].trim(),
      tipo:[
        valor:'J'
      ],
      inscricaoEstudual:linha[4].trim(),
      estadoInscricao:null,
      inscricaoMunicial:linha[5].trim(),
      municipioInscricao:null,
      situacao:[
        valor: 'ATIVO'
      ],
      dataInclusao: linha[6] ? linha[6].trim().take(19) : ""// ? Date.parse(linha[6].trim().take(19).toString(),'yyyy-MM-dd HH:mm:ss').formatar('yyyy-MM-dd HH:mm:ss') : null,
    ],
    hash:"fornecedor_${linha[0].trim()}"
  ]
}

[listaEnvio.collate(50)[0]].each{lote ->
  urlEnvio = "https://services.almoxarifado.betha.cloud/estoque-services/api//conversoes/lotes/fornecedores"
  requisicaoEnvio = Http.servico(urlEnvio).chaveIntegracao(Variavel.chaveIntegracao)
  requisicaoEnvio = requisicaoEnvio.POST(JSON.escrever(lote),Http.JSON)
  imprimir "a: ${requisicaoEnvio.codigo()} -- ${requisicaoEnvio.conteudo()}"
}
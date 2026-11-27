arquivoCSV = parametros.arquivoCSV.valor
arquivoCSV = Arquivo.ler(arquivoCSV, 'csv')
mapaEnvio = [:]

percorrer(enquanto: {arquivoCSV.contemProximaLinha()}) {
  linha = arquivoCSV.lerLinha().split('¬')
  
  mapaEnvio[] = [
    conteudo:[
      nome: linha[1].trim(),
      cpfCnpj: linha[2].trim(),
      tipo:[
        valor:'JURIDICA' //alterado
      ],
      inscricaoEstadual:linha[4].trim(),
      estadoInscricao:null,
      inscricaoMunicipal:linha[5].trim(),
      municipioInscricao:null,
      situacao:[
        valor: 'ATIVO'
      ],
      dataInclusao: linha[6] ? linha[6].trim().take(10) : ""
    ],
    hash: Hash.padraoMD5().codifica("${linha[0]}${linha[2].trim()}").texto()
  ]
}

listaIdLotes = [
  
]

percorrer(listaIdLotes){ lote ->
  urlConsulta = "https://services.almoxarifado.betha.cloud/estoque-services/api/conversoes/lotes/fornecedores/$lote"
  requisicaoConsulta = Http.servico(urlConsulta).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  requisicaoConsulta = requisicaoConsulta.GET()
  
  se(requisicaoConsulta.codigo() in 200..204){
    conteudoLote = requisicaoConsulta.conteudo()
  }senao{
    imprimir "[ERRO] FALHA AO CONSULTAR LOTE $lote"
  }
}
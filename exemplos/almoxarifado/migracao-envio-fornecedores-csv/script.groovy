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
        valor:'JURIDICA' //alterado
      ],
      inscricaoEstadual:linha[4].trim(),
      estadoInscricao:null,
      inscricaoMunicipal:linha[5].trim(),
      municipioInscricao:null,
      situacao:[
        valor: 'ATIVO'
      ],
      dataInclusao: linha[6] ? linha[6].trim().take(10) : ""// ? Date.parse(linha[6].trim().take(19).toString(),'yyyy-MM-dd HH:mm:ss').formatar('yyyy-MM-dd HH:mm:ss') : null,
    ],
    //hash:"fornecedor_${linha[0].trim()}"
    //hash(@gaCnpj+@gaTipoRegistro+ldtAgora+liCount, "MD5");
    hash: Hash.padraoMD5().codifica("${linha[0]}${linha[2].trim()}").texto()
  ]
}

[listaEnvio.collate(3)[0]].each{lote ->
  imprimir JSON.escrever(lote)
  
  urlEnvio = "https://services.almoxarifado.betha.cloud/estoque-services/api/conversoes/lotes/fornecedores"
  requisicaoEnvio = Http.servico(urlEnvio).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  requisicaoEnvio = requisicaoEnvio.POST(JSON.escrever(lote),Http.JSON)
  imprimir "idLote: ${requisicaoEnvio.codigo()} -- ${requisicaoEnvio.conteudo()}"
}
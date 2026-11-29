consultaLote = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/lotes/"

arq = parametros.log.valor
log = Arquivo.ler(arq,'csv')

if(Variavel.BTH_CONTABIL_CHAVE == null){
  suspender("\n[ERRO] - A variável de ambiente não está configurada para essa entidade. Entre em contato com seu Canal de Atendimento.")
}

loteExclusao = []
percorrer(enquanto: { log.contemProximaLinha() }) {
    linha = log.lerLinha()
    linha = linha.dividir(~/,/)
  	//imprimir consultaLote.concat(linha[1])
    getLote = Http.servico(consultaLote.concat(linha[1]))
  			 .chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
  			 .GET();
  imprimir getLote.conteudo()	
  returnLote = getLote.json()
  loteExclusao <<  returnLote.retorno[0].idGerado.id
  //if(indice == 2){parar();}
}

content = []
count = 0
for(lote in loteExclusao){
	count++
	content << [
      idIntegracao : String.valueOf(count),
      idGerado : [
        id : lote	
      ],
      content: [
        exercicio : 2019
      ]
    ]  
}

percorrer(content.collate(50)){
  api = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/contas-correntes-lancamentos-aberturas-itens"
	delete = Http.servico(api)
  			 .chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
             .cabecalho('Content-Type','application/json')
  			 .DELETE(item,Http.JSON)
  	imprimir delete.conteudo()
}

// {
//   "idIntegracao": "1",
//   "idGerado": {
//     "id": 123
//   },
//   "content": {
//     "exercicio": 2017
//   }
// }

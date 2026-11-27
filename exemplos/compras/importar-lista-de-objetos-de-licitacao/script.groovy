///entidade = 3663//parametros.entidade.selecionado.valor;
//Desenvolvido por Isac Lemos para Sapucaia
//Necessita de detalhamento do formato do arquivo de texto para importar

authorization = 'Bearer <REDIGIDO>'//parametros.authorization.valor;
contentType = "application/json"
userAccess = "<REDIGIDO>"
url = 'https://compras.betha.cloud/compras/api/objeto-licitacao'

arquivoTxt = Arquivo.ler(parametros.txt.valor, 'txt', [encoding: 'iso-8859-1' ])

percorrer (enquanto: {arquivoTxt.contemProximaLinha()}){
	
  	objeto =  arquivoTxt.lerLinha().split(';')
  	
  	variavel = Numeros.numero(objeto[0])*100 + (Numeros.numero(objeto[1]))
 
  	objeto2 = [ 
      descricao: "$variavel - ${objeto[2].substituir("'", "")}".toString()
    ]
  
  
  imprimir objeto2.descricao.getClass()
  
  	resposta = Http.servico(url)
    			   .cabecalho('Authorization', authorization)
					.cabecalho('content-type', contentType)
					.cabecalho('User-Access', userAccess)
                   .POST(objeto2, Http.JSON);
  
  
  
  imprimir resposta.json()
  				
}



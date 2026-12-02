arquivoLido = Arquivo.ler(parametros.arquivoLido.valor, 'csv', [delimitador: '|', encoding: 'iso-8859-1']);

// PERCORRENDO AS LINHAS DO ARQUIVO LIDO //
percorrer(enquanto: { arquivoLido.contemProximaLinha() }){
  
  linha = arquivoLido.lerLinha();
  composicao = Caracteres.dividir(linha, ~/\|/);  
  
  conteudo = [
    
    [
      idIntegracao: "${composicao[14]}",
      contribuintes: [
        idGerado:[
          iPessoas: composicao[14],
          iEntidades: 3663,  
        ],
        permiteGerarDeclPorDoc: "1"
      ]
    ]
    
  ];
  
  imprimir JSON.escrever(conteudo);
  
  url = "https://iss.betha.cloud/service-layer-arrecadacao/api/contribuintes"
  requisicao = Http.servico(url).cabecalho('Authorization', 'Bearer <REDIGIDO>')
  requisicao.cabecalho('Content-Type', "application/json");
  requisicao = requisicao.PATCH(JSON.escrever(conteudo), Http.JSON)
  
  imprimir "envio => ${requisicao.codigo()} => ${requisicao.conteudo()}"
  se(!(requisicao.codigo() in 200..205)){
    imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
  }
}

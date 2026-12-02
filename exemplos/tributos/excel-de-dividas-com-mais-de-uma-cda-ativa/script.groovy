arquivo = Arquivo.novo('DividasComMultiplasCDAs.csv', 'csv', [ encoding: 'iso-8859-1', delimitador: ';' ]);

arquivo.escrever("CDAs")
arquivo.escrever("COD DIVIDA")
arquivo.escrever("INSC DIVIDA")
arquivo.escrever("DT VENCIMENTO DIVIDA")
arquivo.escrever("NOME PESSOA")
arquivo.escrever("DOC PESSOA")
arquivo.novaLinha()

dadosDividas = Dados.procuradoria.v2.dividas.buscar(ordenacao: "id asc")
percorrer (dadosDividas) { div -> 
  
  documentos = Dados.procuradoria.v2.documentosDividaScript.buscar(criterio: "idMotivoCanc is null and dtCanc is null and tipoDocumento = 'C' and idDivida = $div.id").collect{"$it.idDocumento/$it.anoDocumento"}
  
  se(documentos.size() >= 2){
    
    arquivo.escrever(documentos.join(" , "))
    arquivo.escrever(div.idUnico)
    arquivo.escrever(div.numeroInscricao)
    arquivo.escrever(div.dataVencimento.formatar("dd/MM/yyyy"))
    arquivo.escrever(div.nomePessoa)
    arquivo.escrever("$div.cpfCnpj")
    arquivo.novaLinha()
    
  }
  
}

Resultado.arquivo(arquivo);
arquivo = Arquivo.novo('LançamentosITBI.csv', 'csv', [ encoding: 'iso-8859-1', delimitador: ';' ]);

arquivo.escrever("Nº do processo administrativo")
arquivo.escrever("Inscrição imobiliária ")
arquivo.escrever("Data do lançamento")
arquivo.escrever("Valor declarado pelo contribuinte")
arquivo.escrever("Valor utilizado na base de cálculo")
arquivo.escrever("Alíquota aplicada") 
arquivo.escrever("Valor lançado")
arquivo.escrever("Valor pago")
arquivo.escrever("Observação")
arquivo.novaLinha()

dadosItens = Dados.tributos.v2.transferenciasImoveis.itens.busca(criterio:"transferenciaImovel.situacao != 'CANCELADA' and transferenciaImovel.anoCadastro in (2023,2024)")

percorrer (dadosItens) { itemItens ->

  vlItbi = Dados.tributos.v2.transferenciasImoveis.compra.busca(criterio: "transferenciaImovel.id = $itemItens.transferenciaImovel.id").collect{it.vlItbi}
  
  vlDeclarado = Dados.tributos.v2.transferenciasImoveis.compra.busca(criterio: "transferenciaImovel.id = $itemItens.transferenciaImovel.id",primeiro:true).vlDeclarado
  
  vlPago = 0
  
  debitoPagamento = Dados.tributos.v2.pagamentos.busca(criterio: "debito.idTransferenciaImoveis = $itemItens.transferenciaImovel.id and tipoLancamento = 'DEBITO'",primeiro:true).valorPago
                                        
  dividaPagamento = Dados.tributos.v2.pagamentos.busca(criterio: "divida.idTransferenciaImoveis = $itemItens.transferenciaImovel.id and tipoLancamento = 'DIVIDA_ATIVA'",primeiro:true).valorPago

  se(debitoPagamento){
    vlPago = debitoPagamento;
  }senao{
    vlPago = dividaPagamento;
  }
  
  vlPago = vlPago+0.00
  vlDeclarado = vlDeclarado+0.00
  vlItbi = vlItbi.sum()+0.00
  
  observacao = itemItens.transferenciaImovel.observacao.substituir(";","")
  se(vlItbi>0){
  arquivo.escrever(itemItens.transferenciaImovel.processoGeral)
  arquivo.escrever(itemItens.imovel.inscricaoImobiliariaFormatada)
  arquivo.escrever(itemItens.transferenciaImovel.dataCadastro.format("dd-MM-yyyy"))
  arquivo.escrever(vlDeclarado)
  arquivo.escrever(itemItens.vlVenalUnidade)
  arquivo.escrever(itemItens.aliquotaVista)
  arquivo.escrever(vlItbi)
  arquivo.escrever(vlPago)
  arquivo.escrever(observacao)
  arquivo.novaLinha()
  }
  imprimir itemItens

}

Resultado.arquivo(arquivo);

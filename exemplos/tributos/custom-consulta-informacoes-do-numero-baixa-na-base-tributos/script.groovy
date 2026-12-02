arquivo = Arquivo.novo('Registro_de_execucao.txt');

fonteNumerosBaixa = Dados.tributos.v2.numerosBaixa;

valorguia = parametros.VlGuia.valor
verifica = 0 
idbaixaini = 0
//idbaixafin = 0
se(parametros.Numerobaixa?.valor  != null) {   
  
  idbaixaini = parametros.Numerobaixa.valor
}


filtroNumerosBaixa = "dtVencimento >= ${parametros.Dtvencimentoini.valor.format("yyyy-MM-dd")} and dtVencimento  <= ${parametros.Dtvencimentofinal.valor.format("yyyy-MM-dd")} and id >= ${idbaixaini}"

//filtroNumerosBaixa =  "id >= ${idbaixaini}"

dadosNumerosBaixa = fonteNumerosBaixa.busca(criterio: filtroNumerosBaixa)

percorrer (dadosNumerosBaixa) { dadosNumerosBaixa ->  
  
   se (dadosNumerosBaixa.vlGuia == valorguia){    
  
  arquivo.novaLinha()
  imprimir "Informação da base Dados.tributos.v2.numerosBaixa" 
  imprimir "Numero baixa: " + dadosNumerosBaixa.id
  arquivo.escrever("Numero baixa: " + dadosNumerosBaixa.id)
  arquivo.novaLinha()
  imprimir "Sistema Origem: " + dadosNumerosBaixa.sistemaOrigem.descricao
  arquivo.escrever( "Sistema Origem: " + dadosNumerosBaixa.sistemaOrigem.descricao)
  arquivo.novaLinha()
  imprimir "Valor da guia: " + dadosNumerosBaixa.vlGuia
  arquivo.escrever("Valor da guia: " + dadosNumerosBaixa.vlGuia)
  arquivo.novaLinha()
  imprimir "Data Vencimento: " + dadosNumerosBaixa.dtVencimento.formatar('dd/MM/yyyy');
  arquivo.escrever("Data Vencimento: " + dadosNumerosBaixa.dtVencimento.formatar('dd/MM/yyyy'))
  arquivo.novaLinha()
  imprimir "Crédito: " + dadosNumerosBaixa.debito.abreviaturaCredito + " Nº parcela: " + dadosNumerosBaixa.debito.nroParcela
  arquivo.escrever("Crédito: " + dadosNumerosBaixa.debito.abreviaturaCredito + " Nº parcela: " + dadosNumerosBaixa.debito.nroParcela)
  arquivo.novaLinha()
  imprimir "Contribuinte: " + dadosNumerosBaixa.debito.contribuinte.codigo + " - " + dadosNumerosBaixa.debito.contribuinte.nome
  arquivo.escrever("Contribuinte: " + dadosNumerosBaixa.debito.contribuinte.codigo + " - " + dadosNumerosBaixa.debito.contribuinte.nome)
  arquivo.novaLinha()
  imprimir "----------------------------------------------------------------------------------------------------"
  arquivo.escrever ("----------------------------------------------------------------------------------------------------")
  arquivo.novaLinha()
  arquivo.novaLinha()
  verifica ++ 
    }
}       

se (verifica == 0 ){
  
  imprimir 'Não foi encontrado registros de retorno para o número de baixa informado!  '  
  arquivo.escrever('Não foi encontrado registros de retorno para o número de baixa informado!  ')
  arquivo.novaLinha()
  arquivo.novaLinha()
}

arquivo.escrever("Fim da execução")
Resultado.arquivo(arquivo);

imprimir 'Iniciando a geração do arquivo de extrato bancário.'

extratosBancarios = Dados.contabilidade.v1.movimentacoes.bancarias
contasBancariasEntidades = Dados.contabilidade.v1.contasBancariasEntidades
dadosExtratos = Dados.contabilidade.v1.transparencia.dadosExtratosBancarios

/***************************************************************/
dataHoraAtual = parametros.dataHoraAtual
databaseTransparenciaId = parametros.databaseTransparenciaId
entidadeTransparenciaId = parametros.entidadeTransparenciaId
/***************************************************************/

/***************************************************************/
hoje = Datas.hoje()
dataFinal = hoje.ano + '-12-31'
dataInicial = "";

percorrer(dadosExtratos.busca(campos:"dataInicial")) {
  dataInicial = item.dataInicial
}
se (!dataInicial) {
  dataInicial = dataFinal
}

/***************************************************************/
separador = "|"

imprimir 'dataInicial > ' + dataInicial
imprimir 'dataFinal > ' + dataFinal

arquivoTxt = Arquivo.novo('extrato.txt', 'txt')

arquivoTxt.escrever('i_databases|i_entidades|i_entidades_desktop|agencia|ano_exercicio|bancaria|cod_banco|cod_conta|conta_banco|data_lancamento|descr_tipo_lancamento|descricao_lancamento|dh_carga|funcao|nome_banco|saldo_cta_antes_dta_lanc|saldo_cta_ate_dta_lanc|valor_lancamento float|competencia')

percorrer (extratosBancarios.busca(campos:"databaseId," +
                                          "entidadeId," +
                                          "exercicio.ano," +
                                          "dataMovimentacaoFormatada," +
                                          "contaBancariaEntidade.id," +
                                          "valorMovimentacao," +
                                          "descricaoTipoEntradaSaida," +
                                          "finalidade," +
                                          "tipoConta," +
                                          "deleted")) {

  se (item.dataMovimentacaoFormatada >= dataInicial && item.deleted == false) {

    databaseId = item.databaseId
    entidadeId = item.entidadeId
    exercicio  = item.exercicio.ano
    dataMovimentacaoFormatada = item.dataMovimentacaoFormatada
    valorMovimentacao = item.valorMovimentacao
    descricaoTipoEntradaSaida = item.descricaoTipoEntradaSaida
    contaBancariaEntidadeId = item.contaBancariaEntidade.id
    saldoAntesDataMovimentacao = 0
    saldoAteDataMovimentacao = 0
    numeroBanco = ''
    nomeBanco = ''
    numeroAgencia = ''
    numeroConta = ''
    correnteAplicacao = item.tipoConta
    
    finalidade = separador
    se (item.finalidade && !Caracteres.vazio(item.finalidade)) {
      finalidade = Caracteres.esquerda(item.finalidade, 1000)      
      finalidade = "'" + Caracteres.substituir(finalidade, "'", "") + "'" + separador
      finalidade = Caracteres.substituir(finalidade, "\n", " ")      
    }
    tipoConta = separador
    se (item.tipoConta && !Caracteres.vazio(item.tipoConta)) {
      tipoConta = "'" + item.tipoConta + "'" + separador
    }

    percorrer (contasBancariasEntidades.busca(campos:"conta.banco.numeroBanco," +
                                              "conta.banco.nome," +
                                              "conta.agencia.numeroAgencia," +
                                              "conta.numero",criterio: 'id=' + contaBancariaEntidadeId)) {
      numeroBanco = item.conta.banco.numeroBanco
      nomeBanco = Caracteres.substituir(item.conta.banco.nome, "'", "")
      numeroAgencia = item.conta.agencia.numeroAgencia
      numeroConta = item.conta.numero
    }

   //Busca saldos da conta bancária no dia da movimentação ***************************************************************************************************************
    dataSaldo = dataMovimentacaoFormatada
    
      
   camposAnterior   = "entidade.id,contaBancariaEntidade.id,saldoAnteriorCorrente,saldoAtualCorrente,saldoAnteriorAplicacao,saldoAtualAplicacao"
   criterioAnterior = "entidadeId = $entidadeId and contaBancariaEntidade.id in ($contaBancariaEntidadeId)"
    
   SaldoAnterior = Dados.contabilidade.v1.saldoBancario.busca(criterio: criterioAnterior, campos:camposAnterior,parametros:[dataInicial:"$dataSaldo",dataFinal:"$dataSaldo"]);  
 
   percorrer(SaldoAnterior){ ant ->    
    
     se(correnteAplicacao=='C'){
		saldoAntesDataMovimentacao = ant.saldoAnteriorCorrente
        saldoAteDataMovimentacao   = ant.saldoAtualCorrente    
     }
     se(correnteAplicacao=='P'){
		saldoAntesDataMovimentacao = ant.saldoAnteriorAplicacao
        saldoAteDataMovimentacao   = ant.saldoAtualAplicacao 
     
     }     
   }

      
/*    
    imprimir "Conta: " + numeroConta
    imprimir "tipo " + correnteAplicacao 
    imprimir "Data Movimentação: " + dataMovimentacaoFormatada
    imprimir "Historico: " + finalidade
    imprimir valorMovimentacao
    imprimir "Saldo anterior: " + saldoAntesDataMovimentacao
    imprimir "Saldo final: " + saldoAteDataMovimentacao
    imprimir "**************************" 

*/
    
   //Prepara o envio ao Transparência
    
    arquivoTxt.novaLinha()

    arquivoTxt.escrever("'" + databaseTransparenciaId + "'" + separador)
    arquivoTxt.escrever("'" + entidadeTransparenciaId + "'" + separador)
    arquivoTxt.escrever("'0'" + separador) //entidade desktop
    arquivoTxt.escrever("'" + numeroAgencia + "'" + separador)
    arquivoTxt.escrever("'" + exercicio + "'" + separador)
    arquivoTxt.escrever(tipoConta)
    arquivoTxt.escrever("'" + numeroBanco + "'" + separador)
    arquivoTxt.escrever("'" + contaBancariaEntidadeId + "'" + separador)
    arquivoTxt.escrever("'" + numeroConta + "'" + separador)
    arquivoTxt.escrever("'" + dataMovimentacaoFormatada + "'" + separador)
    arquivoTxt.escrever("'" + descricaoTipoEntradaSaida + "'" + separador)
    arquivoTxt.escrever(finalidade)
    arquivoTxt.escrever("'" + dataHoraAtual + "'" + separador)
    arquivoTxt.escrever(separador) //função da conta
    arquivoTxt.escrever("'" + nomeBanco + "'" + separador)
    arquivoTxt.escrever("'" + saldoAntesDataMovimentacao + "'" + separador)
    arquivoTxt.escrever("'" + saldoAteDataMovimentacao + "'" + separador)
    arquivoTxt.escrever("'" + valorMovimentacao + "'" + separador)
    arquivoTxt.escrever("'" + dataMovimentacaoFormatada + "'") //competencia
  }
}

arquivoTxt.salvar()

imprimir 'Geração do arquivo finalizada.'

retornar arquivoTxt

//Script para layout FEBRABAN
//Parâmetro obrigatório para baixa que é utilizado no momento do registro da baixa
//Deve ser declarado o parametro com o tipo CARACTER, na engrenagem
//Se der a mensagem de valor nulo, é pq o parâmetro não foi declarado
objectId = parametros.baixaAutomaticaId.valor; 

nroLinha = 0;
 // Similar ao execArqjoblet
// Scripts.IDENTIFICADOR.executar([NOME_DO_PARAMETRO_DO_TIPO_ARQUIVO2: parametros.NOME_DO_PARAMETRO_DO_TIPO_ARQUIVO1.valor])
// Onde:
//IDENTIFICADOR: deve ser configurado no script de validação, no campo identificador que fica ao lado esquerdo das opções.
// NOME_DO_PARAMETRO_DO_TIPO_ARQUIVO2: nome do parâmetro do tipo arquivo informado no script de validação (engrenagem)
// NOME_DO_PARAMETRO_DO_TIPO_ARQUIVO1: nome do parâmetro do tipo arquivo informado neste script de baixa (engrenagem)

Scripts.valida.febraban.dev.atu.executar([arquivo : parametros.arquivo.valor, baixaAutomaticaId : objectId]);
imprimir "Processo de validação do arquivo encerrado !";
arquivo = Arquivo.ler(parametros.arquivo.valor, 'txt'); //Função para pegar informações do arquivo passado como parâmetro
percorrer(enquanto: { arquivo.contemProximaLinha() }) { //Verificar se o arquivo que está sendo lido contém uma próxima linha.
  nroLinha = nroLinha + 1;
  linha = arquivo.lerLinha();//Realiza a leitura de uma linha do arquivo e retorna o conteúdo lido.

  se (linha.subTexto(0, 1) == 'A') { //Verifica o primeiro caracter da linha.
    dataArquivo = linha.subTexto(65,8);
    nroArquivo = linha.subTexto(73,6);
    dataArquivo = dataArquivo.subTexto(0,4) + '-' + dataArquivo.subTexto(4,2) + '-' +  dataArquivo.subTexto(6,2);
  } senao {
    se (linha.subTexto(0, 1) == 'G') {
      NroSegmento = linha.subTexto(38,1);
      se (NroSegmento == '1'){
        dataPagamento = linha.subTexto(21,8);
	    dataPagamento = dataPagamento.subTexto(0,4) + '-' + dataPagamento.subTexto(4,2) + '-' + 			  dataPagamento.subTexto(6,2);
      	dataCredito   = linha.subTexto(29,8);
      	dataCredito   = dataCredito.subTexto(0,4) + '-' + dataCredito.subTexto(4,2) + '-' + dataCredito.subTexto(6,2);
      	valorPago     = linha.subTexto(81,12);
      	valorPago     = Numeros.numero(valorPago)/100;
      	codBarras     = linha.subTexto(37, 44);
      	nroBaixa      = codBarras.subTexto(27,9);
      	nroBaixa      = Numeros.numero(nroBaixa);
      } 
      se (NroSegmento == '5') {
        dataPagamento = linha.subTexto(21,8);
	    dataPagamento = dataPagamento.subTexto(0,4) + '-' + dataPagamento.subTexto(4,2) + '-' + 			  dataPagamento.subTexto(6,2);
      	dataCredito   = linha.subTexto(29,8);
      	dataCredito   = dataCredito.subTexto(0,4) + '-' + dataCredito.subTexto(4,2) + '-' + dataCredito.subTexto(6,2);
      	valorPago     = linha.subTexto(81,12);
      	valorPago     = Numeros.numero(valorPago)/100;
      	codBarras     = linha.subTexto(37, 44);
      	nroBaixa      = codBarras.subTexto(33,8);
      	nroBaixa      = Numeros.numero(nroBaixa);
      } 
        
   se  (NroSegmento == '6'){
        dataPagamento = linha.subTexto(21,8);
	    dataPagamento = dataPagamento.subTexto(0,4) + '-' + dataPagamento.subTexto(4,2) + '-' + 			  dataPagamento.subTexto(6,2);
      	dataCredito   = linha.subTexto(29,8);
      	dataCredito   = dataCredito.subTexto(0,4) + '-' + dataCredito.subTexto(4,2) + '-' + dataCredito.subTexto(6,2);
      	valorPago     = linha.subTexto(81,12);
      	valorPago     = Numeros.numero(valorPago)/100;
      	codBarras     = linha.subTexto(37, 44);
      	nroBaixa      = codBarras.subTexto(35,9);
      	nroBaixa      = Numeros.numero(nroBaixa);
      }       
      //Dados a serem repassados à aplicação para efetuar a baixa do pagamento
	  //Similar a composição do "@gaLinha" do Desktop  
        
      dadosBaixa = [
        dataArquivo: dataArquivo,
        dataCredito: dataCredito,
        dataPagamento: dataPagamento,
        nroArquivo: nroArquivo,
        nroBaixa: nroBaixa,
        nroLinha: nroLinha,
        valorPago: valorPago
      	];
      imprimir dadosBaixa;
      //Função obrigatória para aplicação fazer a baixa
	  //Similar ao "BaixaArquivo" do Desktop
      Dados.arrecadacao.v1.baixaAutomaticaPagamentos.cria(parametros: [baixaAutomaticaId:objectId], conteudo: dadosBaixa);
      /*Também pode ser conforme abaixo
      apiBaixaAutomatica = Dados.arrecadacao.v1.baixaAutomaticaPagamentos; 
      apiBaixaAutomatica.cria(parametros: [baixaAutomaticaId:objectId], conteudo: dadosBaixa);
      */ 
    }
  }
}

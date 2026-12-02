//Script para layout CBR643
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

Scripts.valida.cbr643.executar([arquivo : parametros.arquivo.valor]);
imprimir "Processo de validação do arquivo encerrado !";
arquivo = Arquivo.ler(parametros.arquivo.valor, 'txt'); //Função para pegar informações do arquivo passado como parâmetro
percorrer(enquanto: { arquivo.contemProximaLinha() }) { //Verificar se o arquivo que está sendo lido contém uma próxima linha.
  nroLinha = nroLinha + 1;
  linha = arquivo.lerLinha();//Realiza a leitura de uma linha do arquivo e retorna o conteúdo lido.

  se (linha.subTexto(0, 1) == '0') { //Verifica o primeiro caracter da linha.
    dataArquivo = linha.subTexto(94,6);
    nroArquivo = linha.subTexto(100,7);
    dataArquivo = 20 + dataArquivo.subTexto(4,2) + '-' + dataArquivo.subTexto(2,2) + '-' +  dataArquivo.subTexto(0,2);
  } senao{
      se (linha.subTexto(0, 1) == '1') {
        dataPagamento = linha.subTexto(110,6);
	    dataPagamento = 20 + dataPagamento.subTexto(4,2) + '-' + dataPagamento.subTexto(2,2) + '-' + 			  dataPagamento.subTexto(0,2);
      	dataCredito   = linha.subTexto(175,6);
      	dataCredito   = 20 + dataCredito.subTexto(4,2) + '-' + dataCredito.subTexto(2,2) + '-' + dataCredito.subTexto(0,2);
      	valorPago     = linha.subTexto(253,13);
      	valorPago     = Numeros.numero(valorPago)/100;
      	nroBaixa      = linha.subTexto(51, 10);
      	     
     //Dados a serem repassados à aplicação para efetuar a baixa do pagamento
	  //Similar a composição do "@gaLinha" do Desktop  
      dadosBaixa = [
        dataArquivo: dataArquivo,
        dataCredito: dataCredito,
        dataPagamento: dataPagamento, //2018-01-15', 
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

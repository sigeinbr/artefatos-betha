// FONTE
FONTE_TRIBUTOS = Dados.tributos.v2;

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

Scripts.valida.febraban.executar([arquivo : parametros.arquivo.valor]);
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
      valorTarifa   = null;
      codigoOcorrencia1 = null;
      codigoOcorrencia2 = null;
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
        valorTarifa   = linha.subTexto(93,7);
        valorTarifa   = Numeros.numero(valorTarifa)/100;
        codigoOcorrencia1 = linha.subTexto(116,1);
        codigoOcorrencia2 = linha.subTexto(140,1);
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
      
      //Valida se é uma divida e se foi paga pelo boleto do débito
      idDivida = nulo;
      dadosNumerosBaixa = FONTE_TRIBUTOS.numerosBaixa.busca(criterio: "id = ${nroBaixa} and debito.situacao = 'INSCRITA'", primeiro: true);
      se(dadosNumerosBaixa.debito.id > 0){
      	dadosDividas = FONTE_TRIBUTOS.dividas.busca(criterio: "idDebito = ${dadosNumerosBaixa.debito.id}", primeiro: true)
   	    se(dadosDividas.id > 0){
           idDivida = dadosDividas.id;
        } senao {
          dadosDebitosInscritos = FONTE_TRIBUTOS.dividas.debitosInscritos.busca(criterio: "idDebito = ${dadosNumerosBaixa.debito.id}", primeiro: true);
          se(dadosDebitosInscritos.idDivida > 0){
            idDivida = dadosDebitosInscritos.idDivida;
          }
        }
      }
      
      // Valida se é uma divida e se foi paga pela cota unica
      if(idDivida == nulo){
        dadosNumerosBaixa = FONTE_TRIBUTOS.numerosBaixa.busca(criterio: "id = ${nroBaixa} and debito.situacao = 'ELIMINADA'", primeiro: true);
        se(dadosNumerosBaixa.debito.id > 0 && dadosNumerosBaixa.debito.unica.valor == 'SIM'){
          // Pega os ids das parcelas dos debitos vinculados ao lançamento da cota unica
          listaIdDebitos = []
          dadosDebitos = FONTE_TRIBUTOS.debitos.busca(criterio: "idLancamento = ${dadosNumerosBaixa.debito.idLancamento} and unica = 'NAO'")
          for(def item : dadosDebitos){
            listaIdDebitos << item.id
          }
          
          // Pega os ids das dividas vinculadas as parcelas do débito
          listaDividas = [];
          dadosDividas = FONTE_TRIBUTOS.dividas.debitosInscritos.busca(criterio: "idDebito in ("+listaIdDebitos.join(',')+")")
          for(def item : dadosDividas){
            listaDividas << item.idDivida
          }
          
          // Verifica se as dividas são agrupadas ou não
          listaDividas = listaDividas.unique()
          se(listaDividas.size() > 1){
            // NÃO AGRUPADAS
            // Pega a divida com o vencimento menor e menor parcela
            idDivida = FONTE_TRIBUTOS.dividas.busca(criterio: "id in ("+listaDividas.join(',')+")", ordenacao:"dataVencimento, parcela asc", primeiro: true).id
          } senao {
            // AGRUPADA
            if(listaDividas.size() > 0){
              idDivida = listaDividas.join(',')
            } else {
              idDivida = nulo
            }
          }
        }
      }
      
      dadosBaixa = [
        dataArquivo: dataArquivo,
        dataCredito: dataCredito,
        dataPagamento: dataPagamento,
        nroArquivo: nroArquivo,
        nroLinha: nroLinha,
        valorPago: valorPago,
        valorTarifa: valorTarifa,
        codigoOcorrencia1: codigoOcorrencia1,
        codigoOcorrencia2: codigoOcorrencia2
      ];
      
      se(idDivida == nulo) {
        dadosBaixa.nroBaixa = nroBaixa
      } senao {
        dadosBaixa.idDivida = idDivida
      }
      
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

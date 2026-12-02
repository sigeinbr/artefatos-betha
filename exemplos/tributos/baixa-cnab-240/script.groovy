/*
	Script de baixa automática 
*/

//Script para layout CNAB240
//Parâmetro obrigatório para baixa que é utilizado no momento do registro da baixa
//Deve ser declarado o parametro com o tipo CARACTER, na engrenagem
//Se der a mensagem de valor nulo, é pq o parâmetro não foi declarado
objectId = parametros.baixaAutomaticaId.valor; 

nroLinha = 0;
valorPago = 0;
dadosBaixa = [];

// Similar ao execArqjoblet
// Scripts.IDENTIFICADOR.executar([NOME_DO_PARAMETRO_DO_TIPO_ARQUIVO2: parametros.NOME_DO_PARAMETRO_DO_TIPO_ARQUIVO1.valor])
// Onde:
//IDENTIFICADOR: deve ser configurado no script de validação, no campo identificador que fica ao lado esquerdo das opções.
// NOME_DO_PARAMETRO_DO_TIPO_ARQUIVO2: nome do parâmetro do tipo arquivo informado no script de validação (engrenagem)
// NOME_DO_PARAMETRO_DO_TIPO_ARQUIVO1: nome do parâmetro do tipo arquivo informado neste script de baixa (engrenagem)

Scripts.valida.cnab240.executar([arquivo : parametros.arquivo.valor]);

arquivo = Arquivo.ler(parametros.arquivo.valor, 'txt'); 

percorrer(enquanto: { arquivo.contemProximaLinha() }) { 
  nroLinha = nroLinha + 1;
  linha = arquivo.lerLinha();
    
  se (linha.subTexto(7, 1) == '0') { 
    dataArquivo = linha.subTexto(147,4) + '-' + linha.subTexto(145,2) + '-' + linha.subTexto(143,2);
    nroArquivo = linha.subTexto(157,6);
  } senao {
    se ((linha.subTexto(13,1) == 'T') && (linha.subTexto(15,2) == '06')) {
      nroBaixa = linha.subTexto(47,9);      
      nroBaixa = Numeros.numero(nroBaixa);
      
    } senao {
      se ((linha.subTexto(13,1) == 'U') && (linha.subTexto(15,2) == '06')) {
        dataPagamento = linha.subTexto(137,8);
        dataCredito = linha.subTexto(145,8);
        dataPagamento = dataPagamento.subTexto(4,4) + '-' + dataPagamento.subTexto(2,2) + '-' + dataPagamento.subTexto(0,2);
        dataCredito = dataCredito.subTexto(4,4) + '-' + dataCredito.subTexto(2,2) + '-' + dataCredito.subTexto(0,2);
        valorPago = linha.subTexto(77,15);
        valorPago = Numeros.numero(valorPago)/100;
        
        
        dadosBaixa = [
          nroLinha: nroLinha-1,
          nroBaixa: nroBaixa,
          dataCredito: dataCredito,
          dataPagamento: dataPagamento,
          nroArquivo: nroArquivo,
          dataArquivo: dataArquivo,
          valorPago: valorPago
        ];                  
        imprimir 'Dados da Baixa: ' + dadosBaixa;
        
        Dados.arrecadacao.v1.baixaAutomaticaPagamentos.cria(parametros: [baixaAutomaticaId:objectId], conteudo: dadosBaixa);
      }
    }
  }
}

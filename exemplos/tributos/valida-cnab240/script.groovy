/*VALIDAÇÕES FALTANTES
1- Verificar se o arquivo já foi baixado
2- Verificar se o banco do arquivo é o mesmo que o informado no cadastro do convênio
3- Verificar se o convênio/cedente do arquivo é o mesmo que o informado no cadastro do convênio
*/
//arquivo: parâmetro do tipo ARQUIVO declarado na engrenagem

arquivo = Arquivo.ler(parametros.arquivo.valor, 'txt');
lnValorLinhas = 0.00;
liCnt = 0;

imprimir "Iniciando validação do arquivo de baixa";


percorrer(enquanto: { arquivo.contemProximaLinha() }) { //Verificar se o arquivo que está sendo lido contém uma próxima linha.
  liCnt = liCnt + 1;
  lalinha = arquivo.lerLinha();//Realiza a leitura de uma linha do arquivo e retorna o conteúdo lido.
  laTipoReg = lalinha.subTexto(7, 1); //Pega o Tipo do Registro  
  
  se (laTipoReg == '0') {
    liNSA = lalinha.subTexto(157, 6); 
    ldDataArq = Datas.data(lalinha.subTexto(147,4).toInteger(), lalinha.subTexto(145,2).toInteger(), lalinha.subTexto(143,2).toInteger());
    
    se ((lalinha.subTexto(0,3) != '104') && (lalinha.subTexto(0,3) != '001')) {
      suspender "Não é um arquivo de retorno padrão CNAB 240 !";
    }
    
    se (lalinha.subTexto(142,1) != '2') {
      suspender "Este é um arquivo de remessa padrão CNAB 240 !";
    }
    
    se (lalinha.tamanho != 240) {
      suspender "Número total de colunas do cabeçalho do arquivo difere de 240 caracteres !";
    }
  }
}

imprimir "Processo de validação do arquivo encerrado !"
/*VALIDAÇÕES FALTANTES
1- Verificar se o arquivo já foi baixado
2- Verificar se o banco do arquivo é o mesmo que o informado no cadastro do convênio
3- Verificar se o convênio/cedente do arquivo é o mesmo que o informado no cadastro do convênio
*/
//arquivo: parâmetro do tipo ARQUIVO declarado na engrenagem
arquivo = Arquivo.ler(parametros.arquivo.valor, 'txt');
lnValorLinhas = 0.00;
liCnt = 0;
percorrer(enquanto: { arquivo.contemProximaLinha() }) { //Verificar se o arquivo que está sendo lido contém uma próxima linha.
  liCnt = liCnt + 1;
  lalinha = arquivo.lerLinha();//Realiza a leitura de uma linha do arquivo e retorna o conteúdo lido.
  laTipoReg = lalinha.subTexto(0, 1); //Pega o Tipo do Registro    
  se ((laTipoReg != '0') && (laTipoReg != '1') && (laTipoReg != '9')) {
    suspender "Não é um arquivo de retorno padrão CBR643!";
  }senao {
    se (lalinha.tamanho != 400){
      suspender "Número total de colunas do cabeçalho do arquivo difere de 400 caracteres!";
    }senao {
      se (laTipoReg == '0') {  //Tipo de Registro "0" HEADER
        se (lalinha.subTexto(1, 1) != '2') { 
           suspender "Este é um arquivo de remessa padrão CBR643 !";
        }
        liNSA = Numeros.numero(lalinha.subTexto(100, 7)); //Número sequencial do arquivo
        liBancoArq = Numeros.numero(lalinha.subTexto(76, 3)); //Número do banco;
        NrConv = Caracteres.removeEspacos(lalinha.subTexto(40, 6));
      }
   }
  }
}

  
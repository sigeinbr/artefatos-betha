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
  se ((laTipoReg != 'A') && (laTipoReg != 'B') && (laTipoReg != 'F') && (laTipoReg != 'G') && (laTipoReg != 'Z')) {
    suspender "Pra arquivos FEBRABAN, os caracteres iniciais de cada linha devem ser somente 'A', 'B', 'F', 'G' ou 'Z'!";
  }senao {
    se (lalinha.tamanho != 150){
      suspender "Para o Arquivo da FEBRABAN todas as linha devem conter 150 Caracteres !";
    }senao {
      se (laTipoReg == 'A') { //Tipo de Registro "A" HEADER
        se (lalinha.subTexto(1, 1) != '2') {
          suspender "O arquivo informado não é uma arquivo de retorno padrão FEBRABAN!";
        }
        liNSA = Numeros.numero(lalinha.subTexto(73, 6)); //Número sequencial do arquivo
        liBancoArq = Numeros.numero(lalinha.subTexto(42, 3)); //Número do banco;
        NrConv = Caracteres.removeEspacos(lalinha.subTexto(2, 20));
      }senao {
        se (laTipoReg == 'G') { //Tipo de Registro "G" DETALHE
          lnValorLinhas = lnValorLinhas + (Numeros.numero(lalinha.subTexto(81, 12)) / 100);
        }senao {
          se (laTipoReg == 'F') { //Tipo de Registro "F" DETALHE
            lnValorLinhas = lnValorLinhas + (Numeros.numero(lalinha.subTexto(52, 15)) / 100);
          }senao {
            se (laTipoReg == 'Z') { //Tipo de Registro "Z" TRAILER
              registros = Numeros.numero(lalinha.subTexto(1, 6));
              se (registros != liCnt) { //Quantidade de linhas no arquivo, menos o HEADER e TRAILER
                suspender "A quantidade de Linha ( $liCnt ) difere da quantidade informada no Arquivo ( $registros )!";
              }senao {
                se ((Numeros.numero(lalinha.subTexto(7, 17)) / 100) != lnValorLinhas) {
                  suspender "O Valor Total dos Débitos difere do valor informado no Arquivo !";
                }
              }
            }
          }
        }
      }
    }
  }
}
/*VALIDAÇÕES FALTANTES
1- Verificar se o arquivo já foi baixado == FEITO
2- Verificar se o banco do arquivo é o mesmo que o informado no cadastro do convênio == FEITO
3- Verificar se o convênio/cedente do arquivo é o mesmo que o informado no cadastro do convênio == FEITO
*/
//arquivo: parâmetro do tipo ARQUIVO declarado na engrenagem
dadosConvenios = Dados.tributos.v2.convenios.busca()
mapaBancos = [:]
mapaConvenios = [:]
percorrer (dadosConvenios) { conv ->
  chaveBanco = Numeros.numero(conv.agenciaBancaria.banco.numero)
  se(!mapaBancos[chaveBanco]){
    mapaBancos[chaveBanco] = [
     idBanco: conv.agenciaBancaria.banco.id,
     numero: conv.agenciaBancaria.banco.numero,
     nome: conv.agenciaBancaria.banco.nome
    ]
  }
  chaveConv = conv.id
  se(!mapaConvenios[chaveConv]){
    mapaConvenios[chaveConv] = [
     idBanco: conv.agenciaBancaria.banco.id,
     numeroBanco: Numeros.numero(conv.agenciaBancaria.banco.numero),
     nroConvenio: conv.nroConvenio
    ]
  }
}


// Conforme entedimento com o Rodrigo a validação de mesmo arquivo se o nr do arquivo estiver Homologado, Não Homologado ou Em Processamento
// Desta forma esta parte foi comentada

def verificaArquivoBaixado = { numeroArquivo, banco ->
  dadosNaoHomologadas = fonteBaixaNaoHomologadas.busca(criterio: "nroArquivo = $numeroArquivo and banco.id = ${mapaBancos[banco]?.idBanco}", primeiro: true, ordenacao: 'dhInicio desc')
  dadosHomologadasEstornadas = fonteBaixasHomologadasEstornadas.busca(criterio: "nroArquivo = $numeroArquivo and situacao != 'ESTORNADA'")
  
  if(dadosNaoHomologadas){
      if(dadosNaoHomologadas.situacao.valor == 'HOMOLOGADA' || dadosNaoHomologadas.situacao.valor == 'NÂO_HOMOLOGADO' || dadosNaoHomologadas.situacao.valor == 'EM_PROCESSAMENTO'){
        percorrer(dadosHomologadasEstornadas){
          se(banco == mapaConvenios[item.convenio.id].numeroBanco){
          	suspender "O arquivo Nº ($numeroArquivo) já foi baixado nesse banco($banco). SITUAÇÃO = [${item.situacao.descricao}]"
            imprimir "Aqui" + item.situacao.descricao
            suspender()
          }
        }
        
      }else{
      	//suspender "O arquivo Nº ($numeroArquivo) já foi baixado nesse banco($banco). SITUAÇÃO = ['$dadosNaoHomologadas.situacao.valor']"
      }
  }else{
    percorrer(dadosHomologadasEstornadas){
      se(banco == mapaConvenios[item.convenio.id].numeroBanco){
      	//suspender "O arquivo Nº ($numeroArquivo) já foi baixado nesse banco($banco). SITUAÇÃO = ['NÂO_HOMOLOGADO']"
      }
    }
  }
}

def verificaBancoConvenio = { baixaID, banco, convenio ->
  dados = fonteBaixaNaoHomologadas.busca(criterio: "id = '$baixaID'", primeiro: true);
  if(dados){
    if(mapaConvenios[dados.convenio.id.longValue()]){
      bancoConv = mapaConvenios[dados.convenio.id.longValue()].numeroBanco
      convenioConv = mapaConvenios[dados.convenio.id.longValue()].nroConvenio
      imprimir "$bancoConv - $banco ; $convenioConv - $convenio"
      //Valida se Banco do conveio selecionado é diferente no arquivo
      if(banco != bancoConv){
        suspender "O Nº. do Banco($banco) é diferente do Nº. no cadastro do convênio($bancoConv)" 
      }
      //Valida se o nº do convenio selecionado é diferente no arquivo
      if(convenio != convenioConv){
        suspender "O Nº. do Convênio($convenio) é diferente do Nº. no cadastro do convênio($convenioConv)" 
      }
    }
  }
}

arquivo = Arquivo.ler(parametros.arquivo.valor, 'txt');
lnValorLinhas = 0.00;
liCnt = 0;
fonteBaixaNaoHomologadas = Dados.tributos.v2.baixaAutomaticaNaoHomologadas;
fonteBaixasHomologadasEstornadas = Dados.tributos.v2.baixasAutomaticasHomologadasEstornadas;
baixaID = parametros?.baixaAutomaticaId?.valor?:""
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
        //Verifica se o arquivo ja foi baixado
        verificaArquivoBaixado(liNSA, liBancoArq);
        //Verifica os numeros de Banco e Convenio se estão de acordo com o arquivo/cadastro
        verificaBancoConvenio(baixaID, liBancoArq, NrConv);
        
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
dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade
comprovantesDados = Dados.contabilidade.v1.comprovantes.prestacoesContas

buscaTipo = { tipo -> 
  ret = ""
  se(tipo == "NOTA_FISCAL") {
    ret = "1";
  } senao {
    se(tipo == "RECIBO") {
      ret = "2";
    } senao {
      se(tipo == "BILHETE_PASSAGEM") {
        ret = "3";
      } senao {
        se(tipo == "OUTROS" || 
           tipo == "CONHECIMENTO" || 
           tipo == "CUPOM_FISCAL" ||
           tipo == "SENTENCA_JUDICIAL") {
          ret = "6";
        } senao {
          se(tipo == "GUIA_RECOLHIMENTO") {
            ret = "10";
          } senao {
            se(tipo == "FATURA") {
              ret = "12";
            } senao {
              ret = "0";
            }
          }
        }
      }
    }
  }
  retornar ret;
}

retiraCaracteresEspeciais = { texto ->
  ret = "";
  ret += texto;
  ret = ret.substituir("|","").substituir("´´","").substituir("º","").substituir(";","").substituir(",","").substituir("\n","").substituir("–","-");
  retornar ret;
}

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'COMPROVANTE_PRESTACAO'",
          campoId: "id",
          campoEntidade: "comprovanteVinculo.entidade.id",
          campoData: "prestacaoContas.dataPrestacao"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;
dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'COMPROVANTE'",
          campoId: "comprovanteVinculo.comprovante.id",
          campoEntidade: "comprovanteVinculo.entidade.id",
          campoData: ""
         ];
retornoComprovante = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;
dadosTransparenciaInserirComprovante = retornoComprovante.inserir;
existeDadosComprovante = retornoComprovante.existeDados;

se (existeDadosComprovante == true) {
  totalItens = 0;
  dadosTransparenciaInserir.each{
    totalItens++;
  }
  dadosTransparenciaInserirComprovante.each{ item, valor ->
    totalItens++;
    dadosTransparenciaInserir[totalItens] = valor + " and prestacaoContas.dataPrestacao >= "+dataPrimeiroEnvio;
  }
}

arquivo = Arquivo.novo('comprovantes_cartao.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true || existeDadosComprovante == true) {
  arquivo.escrever("/");
  arquivo.novaLinha();
  arquivo.escrever('Dados_Docto_Cartao');
  arquivo.novaLinha();
  arquivo.escrever('Exercicio;AnoEmpenho;Origem;Documento;NumDocto;TipoDoctoFiscal;'+
                          'NumeroDctoFiscal;TipoDocto;DtEmissao;Historico;ValorPago;'+
                          'Credor;CpfCnpj;Operacao');
  arquivo.novaLinha()

  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";"
    dadosExcluir += dado.exercicioEmpenho + ";"
    se(dado.resto == true) {
      dadosExcluir += "RP;";
    } senao {
      dadosExcluir += "OP;";
    }
    dadosExcluir += dado.idPagamento + ";";
    dadosExcluir += dado.idPagamento + ";";
    dadosExcluir += buscaTipo(dado.tipoComprovante)+";";
    
    dadosExcluir += retiraCaracteresEspeciais(dado.numeroComprovante) +";";
    se(dado.resto == true) {
      dadosExcluir += "R;";
    } senao {
      dadosExcluir += "O;";
    }
    dadosExcluir += ";;;;;D"
    arquivo.escrever(dadosExcluir);
    arquivo.novaLinha();
  }
  
  fields = "prestacaoContas.adiantamentoDiaria.pagamento.restoPagar,"+
    "prestacaoContas.adiantamentoDiaria.pagamento.id,"+
    "prestacaoContas.dataPrestacao,"+
    "prestacaoContas.adiantamentoDiaria.pagamento.empenho.exercicio.ano,"+
    "comprovanteVinculo.comprovante.numero, comprovanteVinculo.comprovante.tipo.tipoPadrao,"+
    "comprovanteVinculo.comprovante.credor.credorFisica.pessoaFisica.cpf,"+
    "comprovanteVinculo.comprovante.credor.credorJuridica.pessoaJuridica.cnpj,"+
    "comprovanteVinculo.comprovante.credor.nome, comprovanteVinculo.comprovante.data,"+
    "comprovanteVinculo.comprovante.finalidade, comprovanteVinculo.comprovante.valorLiquido"

  dadosTransparenciaInserir.each{ k, filtroDados ->  
    comprovantes = comprovantesDados.busca(criterio: filtroDados, campos: fields)
    percorrer(comprovantes){item ->
  	  arquivo.escrever(Datas.ano(item.prestacaoContas.dataPrestacao) + ";")  //Exercicio
  	  arquivo.escrever(item.prestacaoContas.adiantamentoDiaria.pagamento.empenho.exercicio.ano + ";")  //AnoEmpenho
      se(item.prestacaoContas.adiantamentoDiaria.pagamento.restoPagar == true) {
        arquivo.escrever("RP;")
      } senao {
        arquivo.escrever("OP;")
      }
      arquivo.escrever(item.prestacaoContas.adiantamentoDiaria.pagamento.id + ";")  //Documento // numeroCadastro.numero
      
      numeroDoc = item.prestacaoContas.adiantamentoDiaria.pagamento.id // numeroCadastro.numero
      arquivo.escrever(numeroDoc + ";")  //NumDocto
      
      tipoComprovante = item.comprovanteVinculo.comprovante.tipo.tipoPadrao  //TipoDoctoFiscal
      arquivo.escrever(buscaTipo(tipoComprovante) + ";")
      
      numero = item.comprovanteVinculo.comprovante.numero;
      numero = retiraCaracteresEspeciais(numero);
  	  arquivo.escrever(numero + ";"); //NumeroDctoFiscal
      se(item.prestacaoContas.adiantamentoDiaria.pagamento.restoPagar == true) {  //TipoDocto
        arquivo.escrever("R;")
      } senao {
        arquivo.escrever("O;")
      }
  	  arquivo.escrever(item.comprovanteVinculo.comprovante.data.formatar('yyyy-MM-dd') + ";")  //DtEmissao
      
      finalidade = item.comprovanteVinculo.comprovante.finalidade
      finalidade = finalidade.replace("\n", "").replace(",", "").replace("|", "").replace(";", "").expressao(~/\s/).substituirPor(" ")
      finalidade = finalidade.replace("´´","").replace("º","").replace(";",",").replace("\n","").replace("–","-").replace("“","'").replace("”","'")
      finalidade = finalidade.replace("\r","").replace("’","'").replace("...",".").replace("..",".").replaceAll("•", "").replace("¿","");
      finalidade = finalidade.replace(BaseCodec.padrao64().decodifica('4peL', 'UTF-8').texto(),'').replace(BaseCodec.padrao64().decodifica('4bq8', 'UTF-8').texto(),'E');    
      finalidade = finalidade.replace(BaseCodec.padrao64().decodifica('QcyB', 'UTF-8').texto(),'Á').replace(BaseCodec.padrao64().decodifica('VcyB', 'UTF-8').texto(),'Ú');
      finalidade = finalidade.replace(BaseCodec.padrao64().decodifica('Q8yn', 'UTF-8').texto(),'Ç').replace(BaseCodec.padrao64().decodifica('QcyD', 'UTF-8').texto(),'Ã');
      finalidade = finalidade.replace(BaseCodec.padrao64().decodifica('RcyB', 'UTF-8').texto(),'É').replace(BaseCodec.padrao64().decodifica('xZQ=', 'UTF-8').texto(),'R');
      finalidade = finalidade.replace(BaseCodec.padrao64().decodifica('zpw=', 'UTF-8').texto(),'M');

      finalidade = Caracteres.esquerda(finalidade,120)
        
      try{
         arquivo.escrever(finalidade + ";")  //Historico
       }catch(e){            
         stringError = "$e" 
         condicao = false;
         while(condicao == false){
           if(stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/).encontrouPadrao() == true){           
              encontraErro = stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/);
              posicaoFinal = 0;
              percorrer(encontraErro){ posicao ->
                posicaoFinal = posicao.posicaoFinal()
              }
             encontraErro = stringError.subTexto(posicaoFinal,stringError.tamanho() - posicaoFinal).replaceAll(/\[|\]|\s/,"").split("")[0]               
             finalidade = finalidade.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
             try{                     
                  arquivo.escrever(finalidade + ";")  //Historico
                  condicao = true;              
                }catch(err){
                  stringError = "$err"              
                  continue;
                }            
           }else{
             suspender(stringError)
           }  
         }      
       }
      
  	  arquivo.escrever(item.comprovanteVinculo.comprovante.valorLiquido + ";")  //ValorPago
      
      nome = ""+item.comprovanteVinculo.comprovante.credor.nome;
      nome = nome.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-");
  	  arquivo.escrever(Caracteres.esquerda(nome,40) + ";")  //Credor
      cnpj = item.comprovanteVinculo.comprovante.credor.credorJuridica.pessoaJuridica.cnpj
      se(cnpj.tamanho > 0) {  // CpfCnpj
        arquivo.escrever(cnpj + ";") 
      } senao {
        arquivo.escrever(item.comprovanteVinculo.comprovante.credor.credorFisica.pessoaFisica.cpf + ";")   
      }
  	  arquivo.escrever("I")  //Operação
      arquivo.novaLinha()
    }
  }
  Resultado.arquivo(arquivo)
}

retornar arquivo
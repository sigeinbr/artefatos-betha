PrestacaoDados = Dados.contabilidade.v1.prestacoesContasAdiantamentos 
dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
entidade = "" + parametros.idEntidade
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
ano = Caracteres.esquerda(dhUltimoEnvio,4);  

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'PRESTACAO_CONTAS'",
          campoId: "id",
          campoEntidade: "entidade.id",
          campoData: "dataPrestacao"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;
//imprimir "dadosTransparenciaInserir: "+dadosTransparenciaInserir;
//imprimir "dadosTransparenciaExcluir: "+dadosTransparenciaExcluir;
//imprimir "existeDados: "+existeDados;

arquivoPrestacao = Arquivo.novo('cadastroprestacao.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true) {
  arquivoPrestacao.escrever("/");
  arquivoPrestacao.novaLinha();
  arquivoPrestacao.escrever('Dados_Prestacoes_Cartao');
  arquivoPrestacao.novaLinha();
  arquivoPrestacao.escrever('Ano;Prestacao;Origem;Documento;AnoDoc;AnoEmpenho;Empenho;DataPrestacao;'
                            +'DataAprovacao;DataDocumento;Historico;Valor;Operacao');
  arquivoPrestacao.novaLinha();
  
  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";"
    dadosExcluir += dado.codigo + ";"
    dadosExcluir += ";;;;;;;;;;D"
    arquivoPrestacao.escrever(dadosExcluir);
    arquivoPrestacao.novaLinha();
  }
  
  fields = "id, adiantamento.pagamento.empenho.data,adiantamento.pagamento.restoPagar,numeroCadastro.numero,entidade.id,"+
    "adiantamento.pagamento.exercicio.ano,adiantamento.pagamento.empenho.id,"+
    "adiantamento.pagamento.id,adiantamento.pagamento.empenho.numero,adiantamento.pagamento.empenho.exercicio.ano,"+
    "adiantamento.pagamento.empenho.data,adiantamento.pagamento.data,dataPrestacao,adiantamento.pagamento.empenho.especificacao,valor";
  
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    //  imprimir "filtroDados: "+filtroDados;
    cadastroPrestacao = PrestacaoDados.busca(criterio: filtroDados, campos: fields);
    
    percorrer(cadastroPrestacao){item ->      
      arquivoPrestacao.escrever(Datas.ano(item.dataPrestacao) + ";"); //Ano da Prestacao
      arquivoPrestacao.escrever(item.id + ";"); //Prestacao
      se(item.adiantamento.pagamento.restoPagar == true){
        arquivoPrestacao.escrever("RP;") 
      }senao{
        arquivoPrestacao.escrever("OP;");
      }         
      arquivoPrestacao.escrever(item.adiantamento.pagamento.id + ";"); //Documento
      arquivoPrestacao.escrever(item.adiantamento.pagamento.exercicio.ano + ";"); //AnoDoc
      arquivoPrestacao.escrever(item.adiantamento.pagamento.empenho.exercicio.ano + ";"); //Ano Empenho
      arquivoPrestacao.escrever(item.adiantamento.pagamento.empenho.id + ";"); //Empenho
      arquivoPrestacao.escrever(item.dataPrestacao.formatar('yyyy-MM-dd') + ";"); //Data Prestacao
      arquivoPrestacao.escrever("" + ";"); //Data Aprovação
      arquivoPrestacao.escrever(item.adiantamento.pagamento.data.formatar('yyyy-MM-dd') + ";"); //Data Documento    
      especificacao = item.adiantamento.pagamento.empenho.especificacao;
      
      especificacao = especificacao.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","")
      	.substituir("’","'").substituir("...",".").substituir("..",".").replaceAll("•", "").substituir("¿","").substituir("—","-");
      
      especificacao = especificacao.replace(BaseCodec.padrao64().decodifica('4peL', 'UTF-8').texto(),'').replace(BaseCodec.padrao64().decodifica('4bq8', 'UTF-8').texto(),'E');    
      especificacao = especificacao.replace(BaseCodec.padrao64().decodifica('QcyB', 'UTF-8').texto(),'Á').replace(BaseCodec.padrao64().decodifica('VcyB', 'UTF-8').texto(),'Ú');
      especificacao = especificacao.replace(BaseCodec.padrao64().decodifica('Q8yn', 'UTF-8').texto(),'Ç').replace(BaseCodec.padrao64().decodifica('QcyD', 'UTF-8').texto(),'Ã');
      especificacao = especificacao.replace(BaseCodec.padrao64().decodifica('RcyB', 'UTF-8').texto(),'É').replace(BaseCodec.padrao64().decodifica('xZQ=', 'UTF-8').texto(),'R');
      especificacao = especificacao.replace(BaseCodec.padrao64().decodifica('zpw=', 'UTF-8').texto(),'M').replace(BaseCodec.padrao64().decodifica('LA==', 'UTF-8').texto(),',');
      especificacao = especificacao.replace(BaseCodec.padrao64().decodifica('IOKAi+KAiw==', 'UTF-8').texto(),' ').replace(BaseCodec.padrao64().decodifica('IOKAiw==', 'UTF-8').texto(),' ');
        
       try{
         arquivoPrestacao.escrever(especificacao + ";");  //Historico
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
             especificacao = especificacao.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
             try{                    
                  arquivoPrestacao.escrever(especificacao + ";");  //Historico  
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
      
      arquivoPrestacao.escrever(item.valor + ";"); 
      //arquivoPrestacao.escrever(item.numeroCadastro.numero + ";"); //Prestacao
      arquivoPrestacao.escrever("I"); //Operacao
      arquivoPrestacao.novaLinha();
    }
  }
  Resultado.arquivo(arquivoPrestacao);
}
retornar arquivoPrestacao; 
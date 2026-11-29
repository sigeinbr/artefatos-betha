identificaRecursos = Dados.contabilidade.v1.parametrosOrcamentarios
RecursosDados = Dados.contabilidade.v1.recursos
idConfigRecursos = []
dtPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio 
ano = Caracteres.esquerda(dtPrimeiroEnvio,4);

def estado = Dados.contabilidade.v1.entidades.busca(campos: "uf",criterio : "id = $contextoExecucao.idEntidade", primeiro : true);
estado = estado.uf


//criterios = Criterio.onde("exercicio.ano").igual(ano);
percorrer(identificaRecursos.busca(campos:"id, exercicio.ano, configRecurso.id,configRecurso.emUso",criterio:"exercicio.ano >="+ ano)){ 
  se(item.configRecurso.emUso == true){
    idConfigRecursos << [
      ano : item.exercicio.ano,
      configRecurso : item.configRecurso.id
    ];  
  }
}

arquivoRecursos = Arquivo.novo('Especificacao_Tce.txt','txt', [encoding: 'iso-8859-1' ]);
arquivoRecursos.escrever("/");
arquivoRecursos.novaLinha();
arquivoRecursos.escrever('Especificacao_Tce');
arquivoRecursos.novaLinha();
arquivoRecursos.escrever('Ano;Recurso;EspecificacaoTCE;Descricao;Operacao');
arquivoRecursos.novaLinha();

//criterios2 = Criterio.onde("configuracao.id").igual(idConfigRecursos)
idConfigRecursos = idConfigRecursos.unique()
for(config in idConfigRecursos) {  
  criterios2 = "configuracao.id in ($config.configRecurso) "
  fields = "numero,descricao,tipo,recursoSuperavitFinanceiro.recursoSuperavitFinanceiroAutomatico"; 
  cadastroRecursos = RecursosDados.busca(criterio: criterios2, campos: fields, ordenação: "numero");
  
  percorrer(cadastroRecursos){item ->    
    
    if(item.recursoSuperavitFinanceiro.recursoSuperavitFinanceiroAutomatico) continuar();
    ano = config.ano
    arquivoRecursos.escrever(ano + ";");
    arquivoRecursos.escrever(item.numero.take(19) + ";");  
    numeroRec = item.numero.take(19)
    
    if(estado == 'SP'){
      if(numeroRec.size() >= 5){
        arquivoRecursos.escrever(numeroRec.substring(2,5) + ";");
      }else{
        arquivoRecursos.escrever("" + ";");    
      }
    }else{
      if(estado == 'PR'){ 
        if(Integer.valueOf(ano) <= 2022){
          if(numeroRec.size() >= 11){
            arquivoRecursos.escrever(numeroRec.substring(6,11) + ";");    
          }else{
            arquivoRecursos.escrever("" + ";");    
          }
        }else{
          if(numeroRec.size() >= 10){
            arquivoRecursos.escrever(numeroRec.substring(5,10) + ";");    
          }else{
            arquivoRecursos.escrever("" + ";");    
          }
        }
      }else{
        if((estado in['BA','MT','RJ'] && Integer.valueOf(ano) >= 2022) || (Integer.valueOf(ano) >= 2023) || estado in['ES']){         
          if(numeroRec.size() >= 4){            
            arquivoRecursos.escrever(numeroRec.substring(1,4) + ";");  
          }else{
            arquivoRecursos.escrever("" + ";");    
          }
        }else{
          if(estado == 'BA' && Integer.valueOf(ano) <= 2021){  
            if(numeroRec.size() >= 8){ 
              arquivoRecursos.escrever(numeroRec.substring(4,8) + ";");
            }else{
              arquivoRecursos.escrever("" + ";");    
            }
          }else{
            if(estado == 'MT' && Integer.valueOf(ano) <= 2021){   
              if(numeroRec.size() >= 6){               
                arquivoRecursos.escrever(numeroRec.substring(2,6) + ";");
              }else{
                arquivoRecursos.escrever("" + ";");    
              }
            }else{
              if(estado == 'RJ' && Integer.valueOf(ano) <= 2021){       
                if(numeroRec.size() >= 3){   
                  arquivoRecursos.escrever(numeroRec.substring(1,3) + ";");
                }else{
                  arquivoRecursos.escrever("" + ";");    
                }
              }else{
                if(estado == 'SC' && Integer.valueOf(ano) <= 2022){       
                  if(numeroRec.size() >= 4){
                    arquivoRecursos.escrever(numeroRec.substring(2,4) + ";");
                  }else{
                    arquivoRecursos.escrever("" + ";");                       
                  }
                }else{                
                  if(estado in['MG','AL','RS','AM']){                      
                    if(Integer.valueOf(ano) <= 2022){                      
                      if(String.valueOf(contextoExecucao.idEntidade) in ["2301","558"]){                        
                        arquivoRecursos.escrever("0000;");                     	  
                      }else{
                        if(numeroRec.size() >= 8){
                          arquivoRecursos.escrever(numeroRec.substring(4,8) + ";"); 
                        }else{
                          arquivoRecursos.escrever("" + ";");                       
                        }
                      }
                    }
                  }else{                    
                    if(estado in['MS','AC']  && Integer.valueOf(ano) <= 2022){    
                      if(numeroRec.size() >= 3){
                        arquivoRecursos.escrever(numeroRec.substring(1,3) + ";");   
                      }else{
                        arquivoRecursos.escrever("" + ";");                       
                      }
                    }else{                      
                      arquivoRecursos.escrever("" + ";");                       
                    }
                  }
                }
              }
            }
          }
        }
      }
    }  
    descricao = item.descricao.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","").substituir("’","'").substituir("...",".").substituir("..",".").replaceAll("•", "").substituir("¿","").substituir("—","-");
    arquivoRecursos.escrever(descricao + ";");   
    arquivoRecursos.escrever("I");
    arquivoRecursos.novaLinha();
  }
}

Resultado.arquivo(arquivoRecursos);

retornar arquivoRecursos; 
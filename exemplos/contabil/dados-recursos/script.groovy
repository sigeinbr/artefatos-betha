identificaRecursos = Dados.contabilidade.v1.parametrosOrcamentarios
RecursosDados = Dados.contabilidade.v1.recursos
idConfigRecursos = []
dtPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio 
ano = Caracteres.esquerda(dtPrimeiroEnvio,4);

//criterios = Criterio.onde("exercicio.ano").igual(ano);
percorrer(identificaRecursos.busca(campos:"id, exercicio.ano, configRecurso.id,configRecurso.emUso",criterio:"exercicio.ano >="+ ano)){ 
  se(item.configRecurso.emUso == true){
    idConfigRecursos << item.configRecurso.id ; 
  }
}

//criterios2 = Criterio.onde("configuracao.id").igual(idConfigRecursos)
idConfigRecursos = ("" + idConfigRecursos).expressao(~/[\[\]]/).substituirPor("")
criterios2 = "configuracao.id in ($idConfigRecursos)"
fields = "numero,descricao,tipo";
arquivoRecursos = Arquivo.novo('cadastrorecursos.txt','txt', [encoding: 'iso-8859-1' ]);
arquivoRecursos.escrever("/");
arquivoRecursos.novaLinha();
arquivoRecursos.escrever('Recursos');
arquivoRecursos.novaLinha();
arquivoRecursos.escrever('Recurso;Descricao;TipoRecurso;Finalidade');
arquivoRecursos.novaLinha();

cadastroRecursos = RecursosDados.busca(criterio: criterios2, campos: fields);

percorrer(cadastroRecursos){item ->
  arquivoRecursos.escrever(item.numero.take(19) + ";");  
  descricao = item.descricao
  descricao = descricao.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","")
      	.substituir("’","'").substituir("...",".").substituir("..",".").replaceAll("•", "").substituir("¿","").substituir("—","-");
      
      descricao = descricao.replace(BaseCodec.padrao64().decodifica('4peL', 'UTF-8').texto(),'').replace(BaseCodec.padrao64().decodifica('4bq8', 'UTF-8').texto(),'E');    
      descricao = descricao.replace(BaseCodec.padrao64().decodifica('QcyB', 'UTF-8').texto(),'Á').replace(BaseCodec.padrao64().decodifica('VcyB', 'UTF-8').texto(),'Ú');
      descricao = descricao.replace(BaseCodec.padrao64().decodifica('Q8yn', 'UTF-8').texto(),'Ç').replace(BaseCodec.padrao64().decodifica('QcyD', 'UTF-8').texto(),'Ã');
      descricao = descricao.replace(BaseCodec.padrao64().decodifica('RcyB', 'UTF-8').texto(),'É').replace(BaseCodec.padrao64().decodifica('xZQ=', 'UTF-8').texto(),'R');
      descricao = descricao.replace(BaseCodec.padrao64().decodifica('zpw=', 'UTF-8').texto(),'M').replace(BaseCodec.padrao64().decodifica('LA==', 'UTF-8').texto(),',');
      descricao = descricao.replace(BaseCodec.padrao64().decodifica('IOKAi+KAiw==', 'UTF-8').texto(),' ').replace(BaseCodec.padrao64().decodifica('IOKAiw==', 'UTF-8').texto(),' ');
      descricao = descricao.replace(BaseCodec.padrao64().decodifica('zIE=', 'UTF-8').texto(),' ').replace(BaseCodec.padrao64().decodifica('zIM=', 'UTF-8').texto(),' ')
      
      try{
         arquivoRecursos.escrever(descricao.take(50) + ";");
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
             descricao = descricao.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
             try{                    
                  arquivoRecursos.escrever(descricao.take(50) + ";");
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
  
  se(item.tipo == "ORDINARIO") {
    arquivoRecursos.escrever("O"+";") 
  } senao {
    arquivoRecursos.escrever("V"+";");
  }
  arquivoRecursos.escrever(" ");
  arquivoRecursos.novaLinha();
}

Resultado.arquivo(arquivoRecursos);

retornar arquivoRecursos; 
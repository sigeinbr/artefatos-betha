identificaNaturezaReceita = Dados.contabilidade.v1.parametrosOrcamentarios
naturezaReceitaDados = Dados.contabilidade.v1.naturezasReceitas
idConfigNaturReceita = " "
dtPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio 
ano = Caracteres.esquerda(dtPrimeiroEnvio,4);

criouArquivo = 0

percorrer(identificaNaturezaReceita.busca(campos:"id, exercicio.ano, configNaturezaReceita.id", criterio:"exercicio.ano >="+ ano)){ item0 ->
  idConfigNaturReceita = item0.configNaturezaReceita.id  
  
  criterios2 = Criterio.onde("configuracao.id").igual(idConfigNaturReceita)
  fields = "numero,descricao,nivel,tipo";
  
  se(criouArquivo == 0) {
    criouArquivo = 1
    arquivoNaturezaReceita = Arquivo.novo('cadastroNaturezaReceita.txt','txt', [encoding: 'iso-8859-1' ]);
    arquivoNaturezaReceita.escrever("/");
    arquivoNaturezaReceita.novaLinha();
    arquivoNaturezaReceita.escrever('Rubrica');
    arquivoNaturezaReceita.novaLinha();
    arquivoNaturezaReceita.escrever('Ano;Rubrica;Descricao;Nivel;Tipo');
    arquivoNaturezaReceita.novaLinha();
  }
  cadastroNaturezaReceita = naturezaReceitaDados.busca(criterio: criterios2, campos: fields);
  arquivoNaturezaReceita.escrever(item0.exercicio.ano+";400000000000000;RECEITAS;1;S");
  arquivoNaturezaReceita.novaLinha();
  
  percorrer(cadastroNaturezaReceita){item ->
    arquivoNaturezaReceita.escrever(item0.exercicio.ano + ";");
    arquivoNaturezaReceita.escrever("4"+item.numero + ";");
           
    descricaoRubrica = item.descricao.substituir("|","").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-");
    descricaoRubrica = Caracteres.esquerda(descricaoRubrica,50)
    
    try{
         arquivoNaturezaReceita.escrever(descricaoRubrica + ";");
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
             descricaoRubrica = descricaoRubrica.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
             try{                     
                  arquivoNaturezaReceita.escrever(descricaoRubrica + ";");   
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
    
    arquivoNaturezaReceita.escrever((item.nivel + 1) + ";");
    se(item.tipo == "SINTETICO") {
      arquivoNaturezaReceita.escrever("S") 
    } senao {
      arquivoNaturezaReceita.escrever("A");
    }
    arquivoNaturezaReceita.novaLinha();
  }
}

Resultado.arquivo(arquivoNaturezaReceita);

retornar arquivoNaturezaReceita;
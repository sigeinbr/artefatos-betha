/***********************
Parâmetros de Geração
************************/
dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio;
entidade = "" + parametros.idEntidade;
//dadosTransparencia = Dados.contabilidade.v1.dadoTransparencia; 

/***********************
Criação do Arquivo
************************/
arquivoCredor = Arquivo.novo("dados_credor.txt", 'txt', [encoding: 'iso-8859-1' ]);
hora = Datas.hoje();
arquivoCredor.escrever("/");
arquivoCredor.novaLinha();
arquivoCredor.escrever("Credores");
arquivoCredor.novaLinha();
arquivoCredor.escrever("Credor;Nome;NatJuridica;CpfCnpj");
arquivoCredor.novaLinha();


credores = Dados.contabilidade.v1.credores;
camposCredor = "id,nome,tipo,inscricaoMunicipal,inscricaoEstadual,";
camposCredor += "credorFisica.pessoaFisica.cpf,credorFisica.pessoaFisica.rg,credorJuridica.pessoaJuridica.cnpj";
escreverCredor = "";
percorrer(credores.busca(campos:camposCredor)){
  escreverCredor   = (item.id+1000000) + ";" ;
  
  nomeCredor = item.nome;
  nomeCredor = nomeCredor.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","")
      	                  .substituir("’","'").substituir("...",".").substituir("..",".").replaceAll("•", "").substituir("¿","").substituir("—","-").substituir("А", "A");      
  nomeCredor = nomeCredor.replace(BaseCodec.padrao64().decodifica('4peL', 'UTF-8').texto(),'').replace(BaseCodec.padrao64().decodifica('4bq8', 'UTF-8').texto(),'E');    
  nomeCredor = nomeCredor.replace(BaseCodec.padrao64().decodifica('QcyB', 'UTF-8').texto(),'Á').replace(BaseCodec.padrao64().decodifica('VcyB', 'UTF-8').texto(),'Ú');
  nomeCredor = nomeCredor.replace(BaseCodec.padrao64().decodifica('Q8yn', 'UTF-8').texto(),'Ç').replace(BaseCodec.padrao64().decodifica('QcyD', 'UTF-8').texto(),'Ã');
  nomeCredor = nomeCredor.replace(BaseCodec.padrao64().decodifica('RcyB', 'UTF-8').texto(),'É').replace(BaseCodec.padrao64().decodifica('xZQ=', 'UTF-8').texto(),'R');
  nomeCredor = nomeCredor.replace(BaseCodec.padrao64().decodifica('zpw=', 'UTF-8').texto(),'M').replace(BaseCodec.padrao64().decodifica('LA==', 'UTF-8').texto(),',');
  nomeCredor = nomeCredor.replace(BaseCodec.padrao64().decodifica('IOKAi+KAiw==', 'UTF-8').texto(),' ').replace(BaseCodec.padrao64().decodifica('IOKAiw==', 'UTF-8').texto(),' ');
  nomeCredor = nomeCredor.replace(BaseCodec.padrao64().decodifica('zIE=', 'UTF-8').texto(),' ').replace(BaseCodec.padrao64().decodifica('zIM=', 'UTF-8').texto(),' ')
  nomeCredor = Caracteres.esquerda(nomeCredor,50);
  try{
         escreverCredor  += nomeCredor + ";";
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
             nomeCredor = nomeCredor.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
             try{                    
                   escreverCredor  += nomeCredor + ";";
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
  
  se(item.tipo == "FISICA"){
      escreverCredor += "F;"+item.credorFisica.pessoaFisica.cpf;
  }senao{
      escreverCredor += "J;"+item.credorJuridica.pessoaJuridica.cnpj;
  }
  arquivoCredor.escrever(escreverCredor);
  arquivoCredor.novaLinha();
  //imprimir escreverCredor;
}

Resultado.arquivo(arquivoCredor);
retornar arquivoCredor;
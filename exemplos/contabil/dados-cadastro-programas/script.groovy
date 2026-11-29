//identificaPpa = Dados.contabilidade.v1.ppa
parametrosOrc = Dados.contabilidade.v1.parametrosOrcamentarios
programaDados = Dados.contabilidade.v1.programas
idPPA = " "
dtPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio 
ano = Caracteres.esquerda(dtPrimeiroEnvio,4);

criouArquivo = 0

percorrer(parametrosOrc.busca(campos:"id, exercicio.ano", criterio:"exercicio.ano >= "+ ano)){ item0 ->
  filtro = "ppa.quadrienio.inicio <=" + item0.exercicio.ano
  filtro = filtro + " and ppa.quadrienio.fim >=" + item0.exercicio.ano
  
  //criterios2 = (criterio: "ppa.quadrienio.inicio > 2018");
  fields = "numero,descricao";
  
  se(criouArquivo == 0) {
    criouArquivo = 1
    arquivoprograma = Arquivo.novo('cadastroprogramas.txt','txt', [encoding: 'iso-8859-1' ]);
    arquivoprograma.escrever("/");
    arquivoprograma.novaLinha();
    arquivoprograma.escrever('Programa');
    arquivoprograma.novaLinha();
    arquivoprograma.escrever('Ano;Programa;Descricao');
    arquivoprograma.novaLinha();
  }
  
  cadastroprograma = programaDados.busca(criterio: filtro, campos: fields);
  
  percorrer(cadastroprograma){item ->

    descricao = item.descricao.substituir(";","").substituir(",","").substituir("|","");

    arquivoprograma.escrever(item0.exercicio.ano + ";");
    arquivoprograma.escrever(item.numero + ";");
    
      
      descricao = Caracteres.esquerda(descricao,50)  
      try{
         arquivoprograma.escrever(descricao);  //Historico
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
                  arquivoprograma.escrever(descricao);  //Historico 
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

    arquivoprograma.novaLinha();
  }
}

Resultado.arquivo(arquivoprograma);
retornar arquivoprograma;
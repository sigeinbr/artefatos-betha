identificaFuncional = Dados.contabilidade.v1.parametrosOrcamentarios
funcaoDados = Dados.contabilidade.v1.funcao
idConfigFuncional = " "
dtPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
ano = Caracteres.esquerda(dtPrimeiroEnvio,4);

criouArquivo = 0

//criterios = Criterio.onde("exercicio.ano").igual(ano);
percorrer(identificaFuncional.busca(campos:"id, exercicio.ano, configFuncional.id,configFuncional.emUso", criterio:"exercicio.ano >="+ ano)){ item0 -> 
  se(item0.configFuncional.emUso == true){
	idConfigFuncional = item0.configFuncional.id ; 

    criterios2 = Criterio.onde("configuracao.id").igual(idConfigFuncional)
    fields = "numero,descricao";
    
    se(criouArquivo == 0) {
      criouArquivo = 1
      arquivofuncao = Arquivo.novo('cadastrofuncoes.txt','txt', [encoding: 'iso-8859-1' ]);
      arquivofuncao.escrever("/");
      arquivofuncao.novaLinha();
      arquivofuncao.escrever('Funcao');
      arquivofuncao.novaLinha();
      arquivofuncao.escrever('Ano;Funcao;Descricao');
      arquivofuncao.novaLinha();
    }
    
    cadastrofuncao = funcaoDados.busca(criterio: criterios2, campos: fields);
    
    percorrer(cadastrofuncao){item ->
      arquivofuncao.escrever(item0.exercicio.ano + ";");
      arquivofuncao.escrever(item.numero + ";");      
      arquivofuncao.escrever(Caracteres.esquerda( item.descricao.substituir(";","").substituir(",","").substituir("|",""),50));   
      arquivofuncao.novaLinha();
    }
  }
}

Resultado.arquivo(arquivofuncao);
retornar arquivofuncao;
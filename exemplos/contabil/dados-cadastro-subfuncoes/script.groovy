identificaFuncional = Dados.contabilidade.v1.parametrosOrcamentarios
subfuncaoDados = Dados.contabilidade.v1.subfuncao
idConfigFuncional = " "
dtPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio 
ano = Caracteres.esquerda(dtPrimeiroEnvio,4);

criouArquivo = 0

//criterios = Criterio.onde("exercicio.ano").igual(ano);
percorrer(identificaFuncional.busca(campos:"id, exercicio.ano, configFuncional.id,configFuncional.emUso", criterio:"exercicio.ano >=" + ano)){ item0 -> 
  se(item0.configFuncional.emUso == true){
	idConfigFuncional = item0.configFuncional.id ; 

    criterios2 = Criterio.onde("configuracao.id").igual(idConfigFuncional)
    fields = "numero,descricao";
    
    se(criouArquivo == 0) {
      criouArquivo = 1
      arquivosubfuncao = Arquivo.novo('cadastroSubs.txt','txt', [encoding: 'iso-8859-1' ]);
      arquivosubfuncao.escrever("/");
      arquivosubfuncao.novaLinha();
      arquivosubfuncao.escrever('Subs');
      arquivosubfuncao.novaLinha();
      arquivosubfuncao.escrever('Ano;Subs;Descricao');
      arquivosubfuncao.novaLinha();
    }
    
    cadastrosubfuncao = subfuncaoDados.busca(criterio: criterios2, campos: fields);
    
    percorrer(cadastrosubfuncao){item ->
       arquivosubfuncao.escrever(item0.exercicio.ano + ";");
       arquivosubfuncao.escrever(item.numero + ";");   arquivosubfuncao.escrever(Caracteres.esquerda(item.descricao.substituir(";","").substituir(",","").substituir("|",""),50));   
     arquivosubfuncao.novaLinha();
    }
  }
}

Resultado.arquivo(arquivosubfuncao);
retornar arquivosubfuncao;
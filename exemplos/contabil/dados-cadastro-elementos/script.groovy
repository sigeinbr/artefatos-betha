identificaNaturezaDespesa = Dados.contabilidade.v1.parametrosOrcamentarios
naturezaDespesaDados = Dados.contabilidade.v1.naturezasDespesas
idConfigNaturDespesa = " "
dtPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio 
ano = Caracteres.esquerda(dtPrimeiroEnvio,4);

criouArquivo = 0


percorrer(identificaNaturezaDespesa.busca(campos:"id, exercicio.ano, configNaturezaDespesa.id", criterio:"exercicio.ano >="+ ano)){ item0 ->
  idConfigNaturDespesa = item0.configNaturezaDespesa.id  
  
  criterios2 = Criterio.onde("configuracao.id").igual(idConfigNaturDespesa)
  fields = "numero,descricao,nivel";
  se(criouArquivo == 0) {
    criouArquivo = 1
    arquivoNaturezaDespesa = Arquivo.novo('cadastroNaturezaDespesa.txt','txt', [encoding: 'iso-8859-1' ]);
    arquivoNaturezaDespesa.escrever("/");
    arquivoNaturezaDespesa.novaLinha();
    arquivoNaturezaDespesa.escrever('Elemento');
    arquivoNaturezaDespesa.novaLinha();
    arquivoNaturezaDespesa.escrever('Ano;Elemento;Descricao;grau');
    arquivoNaturezaDespesa.novaLinha();
  }
  cadastroNaturezaDespesa = naturezaDespesaDados.busca(criterio: criterios2, campos: fields);
  
  percorrer(cadastroNaturezaDespesa){item ->
    descricaoElemento  = item.descricao.substituir("|","").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-");
    							

    arquivoNaturezaDespesa.escrever(item0.exercicio.ano + ";");
    arquivoNaturezaDespesa.escrever(item.numero + ";");
    arquivoNaturezaDespesa.escrever(Caracteres.esquerda(descricaoElemento,50) + ";");
    arquivoNaturezaDespesa.escrever(item.nivel);
    arquivoNaturezaDespesa.novaLinha();
  }
}

Resultado.arquivo(arquivoNaturezaDespesa);

retornar arquivoNaturezaDespesa;
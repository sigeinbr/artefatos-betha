identificaOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios
organogramaDados = Dados.contabilidade.v1.organogramas
idConfigOrgan = " "
dtPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio 
ano = Caracteres.esquerda(dtPrimeiroEnvio,4);

criouArquivo = 0

percorrer(identificaOrganograma.busca(campos:"id, exercicio.ano, configOrganograma.id", criterio:"exercicio.ano >="+ ano)){ item0 ->
  idConfigOrgan = item0.configOrganograma.id  
  criterios2 = Criterio.onde("configuracao.id").igual(idConfigOrgan).e("nivel").igual(2)
  fields = "numero,descricao";
  se(criouArquivo == 0) {
    criouArquivo = 1
    arquivoUnidade = Arquivo.novo('cadatrounidades.txt','txt', [encoding: 'iso-8859-1' ]);
    arquivoUnidade.escrever("/");
    arquivoUnidade.novaLinha();
    arquivoUnidade.escrever('Unidades');
    arquivoUnidade.novaLinha();
    arquivoUnidade.escrever('Ano;Orgao;Unidade;Descricao');
    arquivoUnidade.novaLinha();
  }
  cadastroUnidades = organogramaDados.busca(criterio: criterios2, campos: fields);

  percorrer(cadastroUnidades){item ->
    arquivoUnidade.escrever(item0.exercicio.ano + ";");
    arquivoUnidade.escrever(Caracteres.esquerda(item.numero,2) + ";");
    arquivoUnidade.escrever(Caracteres.subTexto(item.numero, 2, 3) + ";");       
    arquivoUnidade.escrever(Caracteres.esquerda(item.descricao.substituir(";","").substituir(",","").substituir("|",""),50));
    arquivoUnidade.novaLinha();
  }

}
  
Resultado.arquivo(arquivoUnidade);

retornar arquivoUnidade;
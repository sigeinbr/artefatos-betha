unidadesMedidas = Dados.contabilidade.v1.unidadesMedidas

fields = "abreviatura,descricao";
arquivoUnidadesMedidas = Arquivo.novo('cadastrounidadesmedida.txt','txt', [encoding: 'iso-8859-1' ]);
arquivoUnidadesMedidas.escrever("/");
arquivoUnidadesMedidas.novaLinha();
arquivoUnidadesMedidas.escrever('Unidades_Medidas');
arquivoUnidadesMedidas.novaLinha();
arquivoUnidadesMedidas.escrever('Unid;Descricao');
arquivoUnidadesMedidas.novaLinha();

cadastroUnidadesMedida = unidadesMedidas.busca(campos: fields);

percorrer(cadastroUnidadesMedida){item ->
  arquivoUnidadesMedidas.escrever(Caracteres.esquerda(item.abreviatura.substituir(";","").substituir(",","").substituir("|",""),10) + ";");
  arquivoUnidadesMedidas.escrever(Caracteres.esquerda(item.descricao.substituir(";","").substituir(",","").substituir("|",""),50));   
  arquivoUnidadesMedidas.novaLinha();
}

Resultado.arquivo(arquivoUnidadesMedidas);

retornar arquivoUnidadesMedidas; 
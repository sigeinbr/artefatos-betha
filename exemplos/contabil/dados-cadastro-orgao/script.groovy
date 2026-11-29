identificaOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios
organogramaDados = Dados.contabilidade.v1.organogramas
dtPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio 
idConfigOrgan = " "
ano = Caracteres.esquerda(dtPrimeiroEnvio,4);

criouArquivo = 0

percorrer(identificaOrganograma.busca(campos:"id, exercicio.ano, configOrganograma.id", criterio:"exercicio.ano >= "+ ano)){ item0 ->
  idConfigOrgan = item0.configOrganograma.id  

  criterios2 = Criterio.onde("configuracao.id").igual(idConfigOrgan).e("nivel").igual(1)
  fields = "numero,descricao,tipoAdministracao.poder";
  
  se(criouArquivo == 0) {
    criouArquivo = 1
    arquivoOrgao = Arquivo.novo('cadatroorgao.txt','txt', [encoding: 'iso-8859-1' ]);
    arquivoOrgao.escrever("/");
    arquivoOrgao.novaLinha();
    arquivoOrgao.escrever('Orgao');
    arquivoOrgao.novaLinha();
    arquivoOrgao.escrever('Ano;Orgao;Descricao;Poder');
    arquivoOrgao.novaLinha();
  }
  
  cadastroOrgao = organogramaDados.busca(criterio: criterios2, campos: fields);
  
  percorrer(cadastroOrgao){item ->
     arquivoOrgao.escrever(item0.exercicio.ano + ";");
     arquivoOrgao.escrever(Caracteres.esquerda(item.numero, 2) + ";");   arquivoOrgao.escrever(Caracteres.esquerda(item.descricao.substituir(";","").substituir(",","").substituir("|",""),50) + ";");
     se(item.tipoAdministracao.poder == "EXECUTIVO") {
          arquivoOrgao.escrever("E") 
        } senao {
          arquivoOrgao.escrever("L");
        }     
   arquivoOrgao.novaLinha();
  }
}

//arquivoOrgao.escrever(dadosExcluir);
Resultado.arquivo(arquivoOrgao);

retornar arquivoOrgao;
  

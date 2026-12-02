fonteEntidades = Dados.suite.licenciamento.v1.entidades;
dadosEntidades = fonteEntidades.busca(campos: "municipio(codigoIBGE, id), id, nome")
formato = parametros?.formato?.selecionado.toString() ;

percorrer (dadosEntidades) { itemEntidades ->
municipioIBGEEntidade =  itemEntidades.municipio.codigoIBGE;
nomeEntidade = Caracteres.substituir(itemEntidades.nome, ' ', '');
}

fonteSecoes = Dados.tributos.v2.secoes;
filtroSecoes = "id >= 1"
dadosSecoes = fonteSecoes.busca(criterio: filtroSecoes)
tamanhoMapa =  dadosSecoes.size();

se(formato == 'csv' ){
arquivo = Arquivo.novo('secoes' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'csv', [encoding: 'iso-8859-1']);
}senao{
  se(formato == 'txt' ){
    arquivo = Arquivo.novo('secoes' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'txt', [encoding: 'iso-8859-1']);
  }senao{
     arquivo = Arquivo.novo('secoes' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd')+'.json', 'txt');
     arquivo.escrever('[')
  }
}

percorrer (dadosSecoes) { itemSecoes ->
    se(formato == 'json' ){
       se( indice + 1 == tamanhoMapa){
          arquivo.escrever(itemSecoes.toString());
       }senao{
          arquivo.escrever(itemSecoes.toString() + ',');
       }
          arquivo.novaLinha() 
    }senao{
  arquivo.escrever(itemSecoes.id + ';' + 
                   itemSecoes.nroSecao + ';' + 
                   itemSecoes.logradouro.id + ';' + 
                   itemSecoes.face.id + ';' +
                   itemSecoes.face.abreviatura + ';' +
                   itemSecoes.face.descricao );
  arquivo.novaLinha()  
  }
}

se(formato ==  'json'){
arquivo.escrever(']')
}
Resultado.arquivo(arquivo)
Resultado.nome("Seçoes - ${nomeEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");








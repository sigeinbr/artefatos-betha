fonteEntidades = Dados.suite.licenciamento.v1.entidades;
dadosEntidades = fonteEntidades.busca(campos: "municipio(codigoIBGE, id), id, nome")
formato = parametros?.formato?.selecionado.toString() ;

percorrer (dadosEntidades) { itemEntidades ->
municipioIBGEEntidade =  itemEntidades.municipio.codigoIBGE;
nomeEntidade = Caracteres.substituir(itemEntidades.nome, ' ', '');
}

fonteMunicipios = Dados.tributos.v2.municipios;
filtroMunicipios = "codigoIBGE = $municipioIBGEEntidade"
dadosMunicipios = fonteMunicipios.busca(criterio: filtroMunicipios,primeiro:true)

fonteDistritos = Dados.tributos.v2.distritos;
filtroDistritos = "id is not null"
dadosDistritos = fonteDistritos.busca(criterio: filtroDistritos)
dadosDistritos = dadosDistritos.findAll{ item ->
  item.municipio.id == dadosMunicipios.id
};
tamanhoMapa =  dadosDistritos.size();


se(formato == 'csv' ){
arquivo = Arquivo.novo('distritos' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'csv', [encoding: 'iso-8859-1']);
}senao{
  se(formato == 'txt' ){
    arquivo = Arquivo.novo('distritos' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'txt', [encoding: 'iso-8859-1']);
  }senao{
     arquivo = Arquivo.novo('distritos' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd')+'.json', 'txt');
     arquivo.escrever('[')
  }
}

percorrer (dadosDistritos) { itemDistritos ->
     se(formato == 'json' ){
       se( indice + 1 == tamanhoMapa){
          arquivo.escrever(itemDistritos.toString());
       }senao{
          arquivo.escrever(itemDistritos.toString() + ',');
       }
          arquivo.novaLinha() 
    }senao{
  arquivo.escrever(itemDistritos.id + ';' + 
                   itemDistritos.nome);
  arquivo.novaLinha();  
  }
}
se(formato ==  'json'){
arquivo.escrever(']')
}

Resultado.arquivo(arquivo)
Resultado.nome("Distritos - ${nomeEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");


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

fonteBairros = Dados.tributos.v2.bairros;
filtroBairros = "municipioId = '$dadosMunicipios.id'"
dadosBairros = fonteBairros.busca(criterio: filtroBairros)
tamanhoMapa =  dadosBairros.size();

se(formato == 'csv' ){
arquivo = Arquivo.novo('bairros' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'csv', [encoding: 'iso-8859-1']);
}senao{
  se(formato == 'txt' ){
    arquivo = Arquivo.novo('bairros' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'txt', [encoding: 'iso-8859-1']);
  }senao{
     arquivo = Arquivo.novo('bairros' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd')+'.json', 'txt');
     arquivo.escrever('[')
  }
}

percorrer (dadosBairros) { itemBairros ->
    se(formato == 'json' ){
       se( indice + 1  == tamanhoMapa){
          arquivo.escrever(itemBairros.toString());
       }senao{
          arquivo.escrever(itemBairros.toString() + ',');
       }
          arquivo.novaLinha() 
    }senao{
         arquivo.escrever(itemBairros.id + ';' + 
                          itemBairros.nome);
         arquivo.novaLinha() 
    }
}
se(formato ==  'json'){
arquivo.escrever(']')
}

Resultado.arquivo(arquivo)
Resultado.nome("Bairros - ${nomeEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");
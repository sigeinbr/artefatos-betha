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

fonteLogradouros = Dados.tributos.v2.logradouros.entidade;
filtroLogradouros = "municipioId = '$dadosMunicipios.id'"
dadosLogradouros = fonteLogradouros.busca(criterio: filtroLogradouros)
tamanhoMapa =  dadosLogradouros.size();

se(formato == 'csv' ){
arquivo = Arquivo.novo('logradouros' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'csv', [encoding: 'iso-8859-1']);
}senao{
  se(formato == 'txt' ){
    arquivo = Arquivo.novo('logradouros' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'txt', [encoding: 'iso-8859-1']);
  }senao{
     arquivo = Arquivo.novo('logradouros' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd')+'.json', 'txt');
     arquivo.escrever('[')
  }
}

percorrer (dadosLogradouros) { itemLogradouro ->
    se(formato == 'json' ){
       se( indice + 1 == tamanhoMapa){
          arquivo.escrever(itemLogradouro.toString());
       }senao{
          arquivo.escrever(itemLogradouro.toString() + ',');
       }
          arquivo.novaLinha() 
    }senao{
   arquivo.escrever(itemLogradouro.id + ';' + 
                   itemLogradouro.codigo + ';' + 
                   itemLogradouro.nome + ';' + 
                   itemLogradouro.tipoLogradouroDescricao + ';' + 
                   itemLogradouro.tipoLogradouroAbreviatura + ';' + 
                   itemLogradouro.cep + ';' +
                   itemLogradouro.zonaFiscal + ';' +
                   itemLogradouro.extensao);
     arquivo.novaLinha();  
  }
}

se(formato ==  'json'){
arquivo.escrever(']')
}  

Resultado.arquivo(arquivo)
Resultado.nome("Logradouros - ${nomeEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");







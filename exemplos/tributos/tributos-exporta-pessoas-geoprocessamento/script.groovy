enumerador = importar "enumerador";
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

fonteContribuintes = Dados.tributos.v2.contribuintes;
filtroContribuintes = "situacao = 'ATIVADO'"
dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuintes)
tamanhoMapa =  dadosContribuintes.size();

se(formato == 'csv' ){
arquivo = Arquivo.novo('pessoas' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'csv', [encoding: 'iso-8859-1']);
}senao{
  se(formato == 'txt' ){
    arquivo = Arquivo.novo('pessoas' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'txt', [encoding: 'iso-8859-1']);
  }senao{
     arquivo = Arquivo.novo('pessoas' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd')+'.json', 'txt');
     arquivo.escrever('[')
  }
}

percorrer (dadosContribuintes) { itemContribuintes ->
    pessoaTipo = enumerador.converter(itemContribuintes.tipoPessoa).valor;
    se(formato == 'json' ){
       se( indice + 1 == tamanhoMapa){
          arquivo.escrever(itemContribuintes.toString());
       }senao{
          arquivo.escrever(itemContribuintes.toString() + ',');
       }
          arquivo.novaLinha() 
    }senao{
    arquivo.escrever(itemContribuintes.id           +';'+ 
                     itemContribuintes.codigo       +';'+ 
                     itemContribuintes.cpfCnpj      +';'+ 
                     itemContribuintes.nome         +';'+ 
                     itemContribuintes.nomeFantasia +';'+ 
                     pessoaTipo );
    arquivo.novaLinha()   
  }
 }
se(formato ==  'json'){
arquivo.escrever(']')
}
Resultado.arquivo(arquivo)
Resultado.nome("Pessoas - ${nomeEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");


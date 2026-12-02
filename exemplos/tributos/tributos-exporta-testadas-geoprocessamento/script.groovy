enumerador = importar "enumerador";
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
dadosEntidades = fonteEntidades.busca(campos: "municipio(codigoIBGE, id), id, nome")
formato = parametros?.formato?.selecionado.toString() ;
fonteTestadas = Dados.tributos.v2.imovel.testadas;
filtroTestadas = [];

percorrer (dadosEntidades) { itemEntidades ->
  municipioIBGEEntidade =  itemEntidades.municipio.codigoIBGE;
  nomeEntidade = Caracteres.substituir(itemEntidades.nome, ' ', '');
}

fonteMunicipios = Dados.tributos.v2.municipios;
filtroMunicipios = "codigoIBGE = $municipioIBGEEntidade"
dadosMunicipios = fonteMunicipios.busca(criterio: filtroMunicipios,primeiro:true)

fonteImoveis = Dados.tributos.v2.imoveis;
filtroImoveis = "situacao = 'ATIVADO'"
dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)
tamanhoMapa =  dadosImoveis.size();


se(formato == 'csv' ){
arquivo = Arquivo.novo('testadas' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'csv', [encoding: 'iso-8859-1']);
}senao{
  se(formato == 'txt' ){
    arquivo = Arquivo.novo('testadas' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'txt', [encoding: 'iso-8859-1']);
  }senao{
     arquivo = Arquivo.novo('testadas' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd')+'.json', 'txt');
     arquivo.escrever('[')
  }
}

percorrer (dadosImoveis) { itemImoveis ->
  indiceImovel =  indice + 1;
  dadosTestadas = fonteTestadas.busca(parametros:["idImovel":itemImoveis.id])
  percorrer (dadosTestadas) { itemTestadas ->
     principal = enumerador.converter(itemTestadas.principal).valor;
     se(formato == 'json' ){
       se( indiceImovel == tamanhoMapa){
          arquivo.escrever(itemTestadas.toString());
       }senao{
          arquivo.escrever(itemTestadas.toString() + ',');
       }
          arquivo.novaLinha() 
    }senao{
   arquivo.escrever(itemTestadas.id + ';' + 
                     principal + ';' + 
                     itemTestadas.numero + ';' + 
                     itemImoveis.inscricaoImobiliariaFormatada + ';' + 
                     itemTestadas.logradouro.id + ';' + 
                     itemTestadas.extensao + ';' + 
                     itemTestadas.anoBase + ';' +
                     itemTestadas.anoDesativacao + ';' + 
                     itemTestadas.bairro.id + ';' + 
                     itemImoveis.distrito.id + ';' +
                     itemTestadas.face.id + ';' +
                     itemTestadas.face.abreviatura + ';' + 
                     itemTestadas.face.descricao + ';' + 
                     itemTestadas.secao.id + ';' + 
                     itemImoveis.id + ';' +
                     itemImoveis.inscricaoImobiliaria.campo1 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo2 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo3 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo4 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo5 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo6 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo7 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo8 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo9 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo10 );
    arquivo.novaLinha()   
  }
    
  } 
}
se(formato ==  'json'){
arquivo.escrever(']')
}
Resultado.arquivo(arquivo)
Resultado.nome("Testadas - ${nomeEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");
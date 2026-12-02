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

fontePlantaValores = Dados.tributos.v2.plantaValores;
dadosPlantaValores = fontePlantaValores.busca(ordenacao: "ano desc")

se(formato == 'csv' ){
arquivo = Arquivo.novo('plantaValores' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'csv', [encoding: 'iso-8859-1']);
}senao{
  se(formato == 'txt' ){
    arquivo = Arquivo.novo('plantaValores' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'txt', [encoding: 'iso-8859-1']);
  }senao{
    
     arquivo = Arquivo.novo('plantaValores' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd')+'.json', 'txt');
     arquivo.escrever('[')
  }
}
tamanhoMapa =  dadosPlantaValores.size();
percorrer (dadosPlantaValores) { itemPlantaValores ->
    indicePlanta = indice ;
    bairro  = itemPlantaValores.bairro.id ;
    logradouro = itemPlantaValores.logradouro.id ;
    distrito = itemPlantaValores.distrito.id; 
    secao = itemPlantaValores.secao.id;
    face = itemPlantaValores.face.id ;
    campo1 = itemPlantaValores.inscricaoImobiliaria.campo1;
    campo2 = itemPlantaValores.inscricaoImobiliaria.campo2;
    campo3 = itemPlantaValores.inscricaoImobiliaria.campo3;
    campo4 = itemPlantaValores.inscricaoImobiliaria.campo4 ;
    campo5 = itemPlantaValores.inscricaoImobiliaria.campo5 ;
    campo6 = itemPlantaValores.inscricaoImobiliaria.campo6 ;
    campo7 = itemPlantaValores.inscricaoImobiliaria.campo7 ;
    campo8 = itemPlantaValores.inscricaoImobiliaria.campo8 ;
    campo9 = itemPlantaValores.inscricaoImobiliaria.campo9 ;
    campo10 = itemPlantaValores.inscricaoImobiliaria.campo10 ;
    ano = itemPlantaValores.ano;
  
  //Criterios
  criLogradouro = logradouro?"logradouro.id = $logradouro and ":"logradouro.id is null and " ;
  criFace = face?"face.id = $face and ":"face.id is null and " ;
  criBairro = bairro?"bairro.id = $bairro and ":"bairro.id is null and " ;
  criDistrito = distrito?"distrito.id = $distrito and ":"distrito.id is null and " ;
  criCampo1 = campo1?"inscricaoImobiliaria.campo1 = '$campo1' and ":"inscricaoImobiliaria.campo1 is null and " ;
  criCampo2 = campo2?"inscricaoImobiliaria.campo2 = '$campo2' and ":"inscricaoImobiliaria.campo2 is null and " ;
  criCampo3 = campo3?"inscricaoImobiliaria.campo3 = '$campo3' and ":"inscricaoImobiliaria.campo3 is null and " ;
  criCampo4 = campo4?"inscricaoImobiliaria.campo4 = '$campo4' and ":"inscricaoImobiliaria.campo4 is null and " ;
  criCampo5 = campo5?"inscricaoImobiliaria.campo5 = '$campo5' and ":"inscricaoImobiliaria.campo5 is null and " ;
  criCampo6 = campo6?"inscricaoImobiliaria.campo6 = '$campo6' and ":"inscricaoImobiliaria.campo6 is null and " ;
  criCampo7 = campo7?"inscricaoImobiliaria.campo7 = '$campo7' and ":"inscricaoImobiliaria.campo7 is null and " ;
  criCampo8 = campo8?"inscricaoImobiliaria.campo8 = '$campo8' and ":"inscricaoImobiliaria.campo8 is null and " ;
  criCampo9 = campo9?"inscricaoImobiliaria.campo9 = '$campo9' and ":"inscricaoImobiliaria.campo9 is null and " ;
  criCampo10 = campo10?"inscricaoImobiliaria.campo10 = '$campo10' and ":"inscricaoImobiliaria.campo10 is null and " ;
  criSecao = secao?"secao.id = $secao":"secao.id is null" ;
  
  fontePlantaValores2 = Dados.tributos.v2.plantaValores;
  filtroPlantaValores2 = criLogradouro + 
                         criCampo1     + 
                         criCampo2     +
                         criCampo3     +
                         criCampo4     +
                         criCampo5     +
                         criCampo6     +
                         criCampo7     +
                         criCampo8     +
                         criCampo9     +
                         criCampo10    +
                         criFace       +
                         criBairro     +
                         criDistrito   +
                         criSecao       ;
   dadosPlantaValores2 = fontePlantaValores2.busca(criterio: filtroPlantaValores2,ordenacao: "ano desc",primeiro:true)
  
  se(formato == 'json' ){
   se( indicePlanta + 1  == tamanhoMapa){
      arquivo.escrever(dadosPlantaValores2.toString());
    }senao{
      arquivo.escrever(dadosPlantaValores2.toString() + ',');
    }
      arquivo.novaLinha() 
      
  }senao{
   arquivo.escrever(dadosPlantaValores2.id                                  + ';' + 
                    dadosPlantaValores2.ano                                 + ';' +
                    dadosPlantaValores2.bairro.id                           + ';' +
                    dadosPlantaValores2.logradouro.id                       + ';' +
                    dadosPlantaValores2.distrito.id                         + ';' +
                    dadosPlantaValores2.secao.id                            + ';' +  
                    dadosPlantaValores2.face.id                             + ';' +
                    dadosPlantaValores2.inscricaoImobiliaria.campo1         + ';' +  
                    dadosPlantaValores2.inscricaoImobiliaria.campo2         + ';' +
                    dadosPlantaValores2.inscricaoImobiliaria.campo3         + ';' +
                    dadosPlantaValores2.inscricaoImobiliaria.campo4         + ';' +
                    dadosPlantaValores2.inscricaoImobiliaria.campo5         + ';' +
                    dadosPlantaValores2.inscricaoImobiliaria.campo6         + ';' +
                    dadosPlantaValores2.inscricaoImobiliaria.campo7         + ';' + 
                    dadosPlantaValores2.inscricaoImobiliaria.campo8         + ';' +
                    dadosPlantaValores2.inscricaoImobiliaria.campo9         + ';' +
                    dadosPlantaValores2.inscricaoImobiliaria.campo10        + ';' +
                    dadosPlantaValores2.vlMetroQuadrado );
   arquivo.novaLinha() 
 }
}
se(formato ==  'json'){
arquivo.escrever(']')
}

Resultado.arquivo(arquivo)
Resultado.nome("PlantaValores - ${nomeEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");








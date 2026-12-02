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

se(formato == 'csv' ){
arquivo = Arquivo.novo('logradourosCeps' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'csv', [encoding: 'iso-8859-1']);
}senao{
  arquivo = Arquivo.novo('logradourosCeps' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'txt', [encoding: 'iso-8859-1']);
}

fonteLogradouros = Dados.tributos.v2.logradouros.entidade;
filtroLogradouros = "municipioId = '$dadosMunicipios.id'"
dadosLogradouros = fonteLogradouros.busca(criterio: filtroLogradouros)

percorrer (dadosLogradouros) { itemLogradouro ->
  
  percorrer(itemLogradouro.ceps){cepsLog ->
    imprimir cepsLog
    arquivo.escrever(itemLogradouro.id + ';' + 
                       cepsLog.id + ';' +
                       cepsLog.cep + ';' +
                       cepsLog.nroInicial + ';' +
                       cepsLog.nroFinal + ';' +
                       cepsLog.face.id + ';' +
                       cepsLog.face.abreviatura + ';' +
                       cepsLog.face.descricao);
  arquivo.novaLinha();
  }
   
  
}

Resultado.arquivo(arquivo)
Resultado.nome("Logradouros_CEPs - ${nomeEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");







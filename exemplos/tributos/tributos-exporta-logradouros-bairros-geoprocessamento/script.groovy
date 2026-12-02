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
arquivo = Arquivo.novo('logradourosBairros' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'csv', [encoding: 'iso-8859-1']);
}senao{
  arquivo = Arquivo.novo('logradourosBairros' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'txt', [encoding: 'iso-8859-1']);
}

fonteLogradouros = Dados.tributos.v2.logradouros.entidade;
filtroLogradouros = "municipioId = '$dadosMunicipios.id'"
dadosLogradouros = fonteLogradouros.busca(criterio: filtroLogradouros)

percorrer (dadosLogradouros) { itemLogradouro ->
  
  percorrer(itemLogradouro.bairros){ bairrosLog ->
    imprimir bairrosLog
    arquivo.escrever(itemLogradouro.id + ';' + 
                       bairrosLog.id);
  arquivo.novaLinha();
  }
   
  
}

Resultado.arquivo(arquivo)
Resultado.nome("Logradouros_Bairros - ${nomeEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");







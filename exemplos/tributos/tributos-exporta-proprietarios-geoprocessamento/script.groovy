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

se(formato == 'csv' ){
arquivo = Arquivo.novo('responsavelImovel' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'csv', [encoding: 'iso-8859-1']);
}senao{
  arquivo = Arquivo.novo('responsavelImovel' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'txt', [encoding: 'iso-8859-1']);
}

fonteContribuintes = Dados.tributos.v2.contribuintes;
filtroContribuintes = "situacao = 'ATIVADO'"
dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuintes)


  fonteImoveis = Dados.tributos.v2.imoveis;
  filtroImoveis = "idResponsavel is not null "
  dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)
  
  percorrer (dadosImoveis) { itemImoveis ->
  arquivo.escrever(itemImoveis.responsavel.id      +';'+ 
                   itemImoveis.responsavel.codigo  +';'+ 
                   itemImoveis.responsavel.cpfCnpj +';'+ 
                   itemImoveis.responsavel.nome    +';'+ 
                   itemImoveis.id                  +';'+ 
                   itemImoveis.inscricaoImobiliariaFormatada);
    arquivo.novaLinha()  
  } 

Resultado.arquivo(arquivo)
Resultado.nome("ResponsavelImovel - ${nomeEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");






enumerador = importar "enumerador";
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
dadosEntidades = fonteEntidades.busca(campos: "municipio(codigoIBGE, id), id, nome")
formato = parametros?.formato?.selecionado.toString() ;
idEnderecoPessoa =0 ;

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
  arquivo = Arquivo.novo('imoveis' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'csv', [encoding: 'iso-8859-1']);
}senao{
  se(formato == 'txt' ){
    arquivo = Arquivo.novo('imoveis' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd'), 'txt', [encoding: 'iso-8859-1']);
  }senao{
    arquivo = Arquivo.novo('imoveis' + Datas.formatar(Datas.hoje(), 'yyyy_MM_dd')+'.json', 'txt');
    arquivo.escrever('[')
  }
}

percorrer (dadosImoveis) { itemImoveis ->
  enderecoClassificacao =  enumerador.converter(itemImoveis.enderecoCorrespondencia).valor;
  se (enderecoClassificacao == 'PROPRIETARIO'  ||  enderecoClassificacao == 'CORRESPONSAVEL' || enderecoClassificacao == 'IMOBILIARIA' ){
    enderecoClassificacaoEnderecos = 'CONTRIBUINTE';
    idEnderecoPessoa = itemImoveis.idPessoasEnderecos;
    fonteEnderecos = Dados.tributos.v2.contribuintes.enderecos;
    filtroEnderecos = "id = $idEnderecoPessoa" 
    dadosEnderecos = fonteEnderecos.busca(criterio: filtroEnderecos, primeiro:true)
    enderecoCorrespondencia =   dadosEnderecos.enderecoFormatado;
  }senao {
    enderecoCorrespondencia = itemImoveis.enderecoFormatado ;
  }
  
  se(formato == 'json' ){
    se( indice + 1 == tamanhoMapa){
      arquivo.escrever(itemImoveis.toString());
    }senao{
      arquivo.escrever(itemImoveis.toString() + ',');
    }
    arquivo.novaLinha() 
  }senao{
    
    arquivo.escrever(itemImoveis.id + ';' + 
                     itemImoveis.codigo + ';' + 
                     itemImoveis.responsavel.id + ';' + 
                     itemImoveis.logradouro.id + ';' + 
                     itemImoveis.secao + ';' + 
                     itemImoveis.face.id + ';' +
                     itemImoveis.face.abreviatura + ';' +
                     itemImoveis.face.descricao + ';' +
                     itemImoveis.distrito.id + ';' + 
                     itemImoveis.bairro.id + ';' + 
                     itemImoveis.loteamento.id + ';' +
                     Caracteres.substituir(itemImoveis.inscricaoImobiliariaFormatada, '.', ''  ) + ';' + 
                     itemImoveis.unidade + ';' + 
                     itemImoveis.inscricaoImobiliariaFormatada  + ';' + 
                     itemImoveis.numero + ';' + 
                     itemImoveis.bloco + ';' + 
                     itemImoveis.apartamento + ';' + 
                     itemImoveis.complemento + ';' +
                     itemImoveis.condominio.id + ';' + 
                     itemImoveis.cep + ';' + 
                     itemImoveis.enderecoFormatado  + ';' + 
                     enderecoCorrespondencia + ';' + 
                     enderecoClassificacao + ';' +
                     itemImoveis.inscricaoImobiliaria.campo1 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo2 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo3 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo4 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo5 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo6 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo7 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo8 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo9 + ';' +
                     itemImoveis.inscricaoImobiliaria.campo10 + ';' +
                     itemImoveis.idImovelPrincipal + ';' +
                     itemImoveis.corresponsavel.id + ';' +
                     enumerador.converter(itemImoveis.situacao).valor + ';' +
                     itemImoveis.dtConstrucao
                    );
    arquivo.novaLinha()    
  }
}

se(formato ==  'json'){
  arquivo.escrever(']')
}
Resultado.arquivo(arquivo)
Resultado.nome("Imoveis - ${nomeEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");









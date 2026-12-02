
nomeArquivo = ['geoprocessamento - opcoesCamposAdicionaisSecoes.CSV'].join('')
arquivo = Arquivo.novo(nomeArquivo, 'csv', [encoding: 'UTF-8', entreAspas: 'N', delimitador:';'])
arquivo.escrever("idCampoAdicionalItem");
arquivo.escrever("descricao");
arquivo.escrever("tipo_campo");
arquivo.escrever("ano");
arquivo.escrever("vlCampo");
arquivo.escrever("dhCampo");
arquivo.escrever("texto");
arquivo.escrever("id_opcao");
arquivo.escrever("descricaoOpcao");
arquivo.escrever("idSecao");
arquivo.escrever("códigoSecao");
arquivo.novaLinha();

fonteSecoes = Dados.tributos.v2.secoes;


//**********************************************************************************************************//
//*                                      Bloco Principal                                                   *//
//**********************************************************************************************************//


camposAdicionaisImovel = { pSecao ->
  
  retornoCamposAdicionais = Dados.tributos.v2.secao.camposAdicionais.busca(parametros:["idSecao":pSecao])
  
  retornoCamposAdicionais.each{ camposAdicionais ->
    dataCampo = ""  
    id = camposAdicionais.id
    tipoCampo = camposAdicionais.campoAdicional.tipo.valor
    tipoCampoExporta = camposAdicionais.campoAdicional.tipo.descricao
    idCampoAdicional = camposAdicionais.campoAdicional.id
    titulo = camposAdicionais.campoAdicional.titulo
    ano = camposAdicionais.ano
    numerico = camposAdicionais.vlCampo
    texto = camposAdicionais.texto
    areaTexto  = camposAdicionais.areaTexto
    opcao = camposAdicionais.opcoes
    idCampoOpcao = camposAdicionais.opcoesIds
    se(camposAdicionais.campoAdicional.tipo?.valor == 'DATA' || camposAdicionais.campoAdicional.tipo?.valor == 'DATAHORA' || camposAdicionais.campoAdicional.tipo?.valor == 'HORA'){
      dataCampo = camposAdicionais.dhCampo
      dataCampo = dataCampo.formatar("yyyy-MM-dd")
    }
    
    arquivo.escrever(idCampoAdicional);
    arquivo.escrever(titulo);
    arquivo.escrever(tipoCampoExporta);
    arquivo.escrever(ano);
    arquivo.escrever(numerico);
    arquivo.escrever(dataCampo);
    arquivo.escrever(texto);
    arquivo.escrever(idCampoOpcao);
    arquivo.escrever(opcao);
    arquivo.escrever(idSecao);
    arquivo.escrever(codigoSecao);
    arquivo.novaLinha();
  }
}

fonteSecoes.busca(criterio: "id > 0").each{ secao ->
  idSecao  = secao.id
  codigoSecao = secao.nroSecao
  buscaCampo = camposAdicionaisImovel(secao.id)
  
}
Resultado.arquivo(arquivo);

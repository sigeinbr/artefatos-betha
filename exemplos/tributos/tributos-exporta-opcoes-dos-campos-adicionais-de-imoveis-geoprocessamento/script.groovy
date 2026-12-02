codigoInicial  = parametros.codigoInicial.valor
codigoFinal  = parametros.codigoFinal.valor
situacao = parametros.situacao.selecionados

criterio = ""
se (parametros.convenio?.selecionados) {
  situacao = parametros.situacao.selecionados.toString().substituir('[', '').substituir('[, ]','');
  se(stSubGrupo!=''){
    criterio =  "situacao in ($stSubGrupo)";
  }
}

se (parametros.codigoInicial?.valor) {
  se (!criterio.vazio()) {
    criterio += ' and '
  }
  criterio += 'codigo >= ' + codigoInicial;
}

se (parametros.codigoFinal?.valor) {
  se (!criterio.vazio()) {
    criterio += ' and '
  }
  criterio += 'codigo <= ' + codigoFinal;
}

nomeArquivo = ['geoprocessamento - opcoesCamposAdicionais - ',Datas.formatar(Datas.hoje(),'yyyy-MM-dd'),' - ',codigoInicial,'-',codigoFinal,'.CSV'].join('')
arquivo = Arquivo.novo(nomeArquivo, 'csv', [encoding: 'UTF-8', entreAspas: 'N', delimitador:';'])
arquivo.escrever("idcampoadicional");
arquivo.escrever("descricao");
arquivo.escrever("tipo_campo");
arquivo.escrever("ano");
arquivo.escrever("vlCampo");
arquivo.escrever("dhCampo");
arquivo.escrever("texto");
arquivo.escrever("idCampoAdicionalOpcao");
arquivo.escrever("descricaoOpcao");
arquivo.escrever("idImovel");
arquivo.escrever("codigoImovel");
arquivo.novaLinha();


fonteImoveis = Dados.tributos.v2.imoveis;

//**********************************************************************************************************//
//*                                      Bloco Principal                                                   *//
//**********************************************************************************************************//


camposAdicionaisImovel = { pImovel ->
  params = "idImovel = ${pImovel}"
  retornoCamposAdicionais = Dados.tributos.v2.imoveis.camposAdicionais.busca(criterio: params, ordenacao: "ano asc")
  
  retornoCamposAdicionais.each{ camposAdicionais ->
    dataCampo = ""
    id = camposAdicionais.id
    tipoCampo = camposAdicionais.campoAdicional.tipo.valor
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
    arquivo.escrever(tipoCampo);
    arquivo.escrever(ano);
    arquivo.escrever(numerico);
    arquivo.escrever(dataCampo);
    arquivo.escrever(texto);
    arquivo.escrever(idCampoOpcao);
    arquivo.escrever(opcao);
    arquivo.escrever(idImovel);
    arquivo.escrever(codigo);
    arquivo.novaLinha();
  }
}

fonteImoveis.busca(criterio: criterio).each{ imovel ->
  idImovel  = imovel.id
  codigo = imovel.codigo
  buscaCampo = camposAdicionaisImovel(imovel.id)
  
}
Resultado.arquivo(arquivo);

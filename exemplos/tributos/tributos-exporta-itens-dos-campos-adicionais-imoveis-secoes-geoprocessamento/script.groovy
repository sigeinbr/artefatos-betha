nomeArquivo = ['geoprocessamento - Itens dos campos adicionais.CSV'].join('')
arquivo = Arquivo.novo(nomeArquivo, 'csv', [encoding: 'UTF-8', entreAspas: 'N', delimitador:';'])
arquivo.escrever("tipoitem");
arquivo.escrever("idcampoadional");
arquivo.escrever("iditemprincipal");
arquivo.escrever("descricao");
arquivo.escrever("tipoCadastro");
arquivo.escrever("tipocampo");
arquivo.escrever("tipounidade");
arquivo.escrever("ordem");
arquivo.novaLinha();


fonteImoveis = Dados.tributos.v2.imoveis;

//**********************************************************************************************************//
//*                                      Bloco Principal                                                   *//
//**********************************************************************************************************//


fonteCamposAdicionais = Dados.tributos.v2.camposAdicionais;

filtroCamposAdicionais = "id > 0"

dadosCamposAdicionais = fonteCamposAdicionais.busca(criterio: filtroCamposAdicionais)

percorrer (dadosCamposAdicionais) { itemCamposAdicionais ->
  tipoCampo = ""
  ordem = "NULL"
  idVinculo = "NULL"
  tipoUnidade = ""
  
  idPrincipal = itemCamposAdicionais.id
  se (itemCamposAdicionais?.tipoUnidade != ""){
    tipoUnidade = itemCamposAdicionais?.tipoUnidade?.descricao ?: ''
  }
  idCampoAdicional = itemCamposAdicionais.id
  tipoCampoAdicional = itemCamposAdicionais.tipo.descricao
  titulo = itemCamposAdicionais.titulo
  tipo = "Item"
  se(itemCamposAdicionais.tipo.valor == 'ITEM_SELECAO'){
    tipo = "SubItem"
    idVinculo = itemCamposAdicionais.idCamposAdicionais
    idPrincipal = itemCamposAdicionais.idCamposAdicionais
  }  
  
  
  
  dadosAgrupamentoCampoAdicional = Dados.tributos.v2.agrupamentoCampoAdicional.busca(criterio: "campoAdicional.id = ${idCampoAdicional}")
  percorrer (dadosAgrupamentoCampoAdicional) { itemAgrupamentoCampoAdicional ->
    ordem = itemAgrupamentoCampoAdicional.ordemApresentacao
  }
  
  fonteAgrupamentoTipoCadastro = Dados.tributos.v2.agrupamentoCampoAdicional.busca(criterio: "campoAdicional.id = ${idPrincipal}")
  percorrer (fonteAgrupamentoTipoCadastro) { itemAgrupamentoCadastro ->
    se (itemAgrupamentoCadastro.agrupamento.cadastro != ""){
      se (itemAgrupamentoCadastro.agrupamento.cadastro.valor == 'IMOVEIS' || itemAgrupamentoCadastro.agrupamento.cadastro.valor == 'SECOES'){
        tipoCampo = itemAgrupamentoCadastro.agrupamento.cadastro.valor
        
        arquivo.escrever(tipo);
        arquivo.escrever(idCampoAdicional);
        arquivo.escrever(idVinculo);
        arquivo.escrever(titulo);
        arquivo.escrever(tipoCampo);
        arquivo.escrever(tipoCampoAdicional);
        arquivo.escrever(tipoUnidade);
        arquivo.escrever(ordem);
        arquivo.novaLinha();}}
  }
  
}


Resultado.arquivo(arquivo);

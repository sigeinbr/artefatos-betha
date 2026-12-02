multiplicador = parametros.multiplicador.valor; // 4,71 % taxa a aumentar nos campos abaixo
anoNovo = parametros.anoNovo.valor; // ano a ser preenchido
anoBase = parametros.anoBase.valor; // ano a ser preenchido

//fonte de dados
imoveis = Dados.tributos.v2.imoveis.busca()
percorrer (imoveis) { i ->
  
  //já que a fonte só registra quando há alteração, é necessário uma ordenação por ano e um primeiro true, pegando o último valor no campoAdicional
  ultimoVenalTerreno = Dados.tributos.v2.imoveis.camposAdicionais.busca(criterio: "idImovel = $i.id and campoAdicional.titulo = 'Valor Venal do Terreno' and ano >= $anoBase",ordenacao: "ano desc",primeiro:true).vlCampo?:0
  ultimoVenalCasa = Dados.tributos.v2.imoveis.camposAdicionais.busca(criterio: "idImovel = $i.id and campoAdicional.titulo = 'Valor Venal da Construção' and ano >= $anoBase",ordenacao: "ano desc",primeiro:true).vlCampo?:0
  ultimoVenalImovel = Dados.tributos.v2.imoveis.camposAdicionais.busca(criterio: "idImovel = $i.id and campoAdicional.titulo = 'Valor Venal do Imóvel' and ano >= $anoBase",ordenacao: "ano desc",primeiro:true).vlCampo?:0
  
  //novo valor venal
  novoValorTerreno = (ultimoVenalTerreno * multiplicador) + ultimoVenalTerreno
  novoValorCasa = (ultimoVenalCasa * multiplicador) + ultimoVenalCasa
  novoValorImovel = (ultimoVenalImovel * multiplicador) + ultimoVenalImovel
  
  //atualizando o valor venal
  attValorTerreno = Dados.tributos.v2.imovel.campoAdicional.preenche(parametros:[idImovel: i.id , ano: anoNovo , nomeCampo: 'Valor Venal do Terreno'],conteudo:[idImovel: i.id , ano: anoNovo , nomeCampo: 'Valor Venal do Terreno' , valor: novoValorTerreno])
  attValorCasa = Dados.tributos.v2.imovel.campoAdicional.preenche(parametros:[idImovel: i.id , ano: anoNovo , nomeCampo: 'Valor Venal da Construção'],conteudo:[idImovel: i.id , ano: anoNovo , nomeCampo: 'Valor Venal da Construção' , valor: novoValorCasa])
  attValorImovel = Dados.tributos.v2.imovel.campoAdicional.preenche(parametros:[idImovel: i.id , ano: anoNovo , nomeCampo: 'Valor Venal do Imóvel'],conteudo:[idImovel: i.id , ano: anoNovo , nomeCampo: 'Valor Venal do Imóvel', valor: novoValorImovel])
  
  //pra gerar log
  imprimir i 
}
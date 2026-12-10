// Conferência: Maiores Contribuintes Devedores com créditos de ISS (Porto Real)
// Rota independente: em vez de um "creditoTributario.id in (...)", consulta crédito por crédito
// e contribuinte por contribuinte, soma os acréscimos e compara com o relatório.
acrescimos = importar "acrescimos";
FT = Dados.tributos.v2;

creditos = [297557, 293985, 297517, 297497, 298477, 297377, 293986, 293988, 293987];
dataBase = Datas.hoje();

// 1) Mesma seleção do relatório: os 10 primeiros contribuintes com saldo, na ordem da fonte
contribuintes = [];
percorrer (FT.maioresDevedores.busca(criterio: "creditoTributario.id in (${creditos.join(',')})")) { d ->
  bruto = (d.valorDebitos ?: 0) + (d.valorDividas ?: 0) + (d.valorParcelamentos ?: 0);
  se (bruto > 0 && !contribuintes.contains(d.contribuinte.id)) {
    contribuintes << d.contribuinte.id;
  }
  se (contribuintes.size() == 10) {
    parar();
  }
}

// 2) Para cada contribuinte, um crédito por vez
totalDeb = 0; totalDiv = 0; totalPar = 0; comEndereco = 0;
contribuintes.each { c ->
  idsDeb = []; idsDiv = []; idsPar = [];
  creditos.each { cr ->
    percorrer (FT.maioresDevedores.busca(criterio: "creditoTributario.id = ${cr} and contribuinte.id = ${c}")) { d ->
      se (d.idsDebitos != nulo && !Caracteres.vazio(d.idsDebitos)) { idsDeb.addAll(d.idsDebitos.split(",").findAll{ !Caracteres.vazio("${it}") }) }
      se (d.idsDividas != nulo && !Caracteres.vazio(d.idsDividas)) { idsDiv.addAll(d.idsDividas.split(",").findAll{ !Caracteres.vazio("${it}") }) }
      se (d.idsParcelamentos != nulo && !Caracteres.vazio(d.idsParcelamentos)) { idsPar.addAll(d.idsParcelamentos.split(",").findAll{ !Caracteres.vazio("${it}") }) }
    }
  }
  idsDeb = idsDeb.unique(); idsDiv = idsDiv.unique(); idsPar = idsPar.unique();
  se (idsDeb.size() > 0) {
    totalDeb += acrescimos.calcular('debitos', idsDeb, dataBase).sum { x -> (x.valor + x.correcao + x.juro + x.multa) - x.valorBeneficio } ?: 0;
  }
  se (idsDiv.size() > 0) {
    totalDiv += acrescimos.calcular('dividas', idsDiv, dataBase).sum { x -> (x.valor + x.correcao + x.juro + x.multa) - x.valorRemissao - x.valorAnistiaTributo - x.valorAnistiaCorrecao - x.valorAnistiaJuro - x.valorAnistiaMulta } ?: 0;
  }
  se (idsPar.size() > 0) {
    totalPar += acrescimos.calcular('parcelamentos', idsPar, dataBase).sum { x -> (x.valor + x.taxas + x.correcaoPreFixada + x.juroDeFinanciamento + x.correcao + x.juro + x.multa) - x.desconto } ?: 0;
  }
  end = FT.contribuinte.enderecos.busca(parametros: [idContribuinte: c], criterio: "principal = 'SIM'", primeiro: true);
  se (end?.enderecoFormatado) { comEndereco++ }
}

suspender "CONFERENCIA registros=${contribuintes.size()} debitos=${totalDeb} dividas=${totalDiv} parcelamentos=${totalPar} total=${totalDeb + totalDiv + totalPar} comEnderecoPrincipal=${comEndereco}";

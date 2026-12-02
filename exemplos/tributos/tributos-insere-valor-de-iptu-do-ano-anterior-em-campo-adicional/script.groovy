fonteReceitas = Dados.tributos.v2.debitos.receitas;
fonteCampoAdicional = Dados.tributos.v2.imovel.campoAdicional;

pCampoAdicional = parametros.pCampoAdicional.valor
pReceita = parametros.pReceita.selecionado.valor
pAno = parametros.pAno.valor
pAnoSeguinte = pAno + 1

def insereCampo(id, ano, titulo, valor) {
  println ('id : ' + id +  '   ano : ' +  ano  + '   titulo : ' + titulo +  '   valor : ' + valor );
  fonteCampoAdicional.preenche(conteudo: [
    idImovel: id,
    ano: ano,
    nomeCampo: titulo,
    valor: valor
  ])
}

fonteImoveis = Dados.tributos.v2.imoveis;
filtroImoveis = "situacao = 'ATIVADO'"
dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)

percorrer (dadosImoveis) { itemImoveis ->
  filtroReceitas = "debito.unica = 'SIM' and debito.ano = $pAno and receita.abreviatura = '$pReceita' and debito.idImovel = $itemImoveis.id"
  dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas, campos: "creditoReceita(receita(abreviatura)), vlLancado, debito(situacao, unica, ano, idImovel)")
  percorrer (dadosReceitas) { itemReceitas ->
    insereCampo(itemReceitas.debito.idImovel, pAnoSeguinte, pCampoAdicional, item.vlLancado);
  }
}
idContribuinte = parametros.idContribuinte.selecionado.valor;

esquema = [
  nome: Esquema.caracter,
  doc: Esquema.caracter,
  endereco: Esquema.caracter,
  tipoMov: Esquema.caracter,
  dataMov: Esquema.caracter,
  userMov: Esquema.caracter,
  nomeCampo: Esquema.caracter,
  atual: Esquema.caracter,
  anterior: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

contribuinte = Dados.tributos.v2.contribuintes.busca(criterio: "id = $idContribuinte", primeiro:true)
historico = Dados.tributos.v2.contribuintes.historico.busca(criterio: "idContribuinte = $contribuinte.id")
percorrer (historico) { h ->
  linha = [
    nome: contribuinte.nome?:"-",
    doc: contribuinte.cpfCnpj?:"-",
    endereco: contribuinte.enderecoPrincipalFormatado?:"-",
    tipoMov: h.tipoMovimentacao.descricao?:"-",
    dataMov: h.dhMovimentacao.formatar("dd/MM/yyyy")?:"-",
    userMov: h.usuario?:"-",
    nomeCampo: h.alteracaoCadastral.alteracoes.descricao.size() >= 1 ? h.alteracaoCadastral.alteracoes.descricao[0] : "-",
    atual: h.alteracaoCadastral.alteracoes.atual.size() >= 1 ? h.alteracaoCadastral.alteracoes.atual[0] : "-",
    anterior: h.alteracaoCadastral.alteracoes.anterior.size() >= 1 ? h.alteracaoCadastral.alteracoes.anterior[0] : "-"
  ];
  imprimir linha
  fonte.inserirLinha(linha);
}
retornar fonte;
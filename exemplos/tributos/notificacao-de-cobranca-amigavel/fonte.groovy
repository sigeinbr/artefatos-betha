//parametros
p_ano = parametros.ano?.valor?:nulo;
p_contribuinte = parametros.contribuinte.selecionado.valor;
//esquema
esquema = [
  codigoPessoa: Esquema.caracter,
  nomePessoa: Esquema.caracter,
  cpfPessoa: Esquema.caracter,
  enderecoPessoa: Esquema.caracter,
  listaCreditos: Esquema.lista(Esquema.objeto([
    receita: Esquema.caracter,
    referente: Esquema.caracter,
    ano: Esquema.caracter,
    valorAtual: Esquema.numero
  ]))
];
fonte = Dados.dinamico.v2.novo(esquema);
//lista de créditos
listaCreditos = []
//contribuinte
contribuinte = Dados.tributos.v2.contribuintes.busca(criterio: "id = $p_contribuinte")
percorrer (contribuinte) { c ->
  //debitos
  criterioDebito = Criterio.onde('situacao').igual('ABERTO').e('contribuinte.id').igual(c.id).e('ano').igual(p_ano)
  debitos = Dados.tributos.v2.debitos.busca(criterio: criterioDebito)
  percorrer (debitos) { d ->
    //valor atual do débito
    valorDebito = Dados.tributos.v2.acrescimos.debitos.calcula(parametros:["debitos":d.id],primeiro:true)?.total?:nulo;
    //montagem da lista
    listaCreditos << [
      receita: "$d.abreviaturaCredito - $d.descricaoCredito",
      referente: "$d.referente.tipoDescricao - $d.referente.codigo",
      ano: d.ano,
      valorAtual: valorDebito
    ];    
  }
  linha = [
    codigoPessoa: c.codigo?:"",
    nomePessoa: c.nome?:"",
    cpfPessoa: c.cpfCnpj?:"",
    enderecoPessoa: c.enderecoPrincipalFormatado?:"",
    listaCreditos: listaCreditos
  ];
  fonte.inserirLinha(linha);
  imprimir linha
}
retornar fonte;
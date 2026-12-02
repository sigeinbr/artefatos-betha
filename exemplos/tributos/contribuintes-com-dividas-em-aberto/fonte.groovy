esquema = [
  codigo: Esquema.caracter,
  nome: Esquema.caracter,
  cpf: Esquema.caracter,
  endereco: Esquema.caracter,
  telefone: Esquema.caracter,
  email: Esquema.caracter,
  receitas: Esquema.caracter,
  anos: Esquema.caracter,
  valorTotal: Esquema.numero
];

p_credito = parametros.credito?.selecionado?.valor?:nulo;
fonte = Dados.dinamico.v2.novo(esquema);

contribuinte = Dados.tributos.v2.contribuintes.busca()
percorrer (contribuinte) { c ->
  //info da pessoa
  filtroDividas = Criterio.onde('creditoTributario.id').igual(p_credito?.toInteger()).e('ano').igual(parametros.ano?.valor).e('situacao').igual('ABERTO').e('contribuinte.id').igual(c.id)  
  dadosDividas = Dados.tributos.v2.dividas.busca(criterio: filtroDividas)
  //variaveis
  valorTotal = 0
  receitas = []
  anos = []
  //dividas
  percorrer (dadosDividas) { d ->
    receitas << [d.creditoTributario.abreviatura]
    anos << [d.ano]
    valorAtual = Dados.tributos.v2.acrescimos.dividas.calcula(parametros:["dividas":d.id,"dataBase":Datas.hoje()]).collect{it.total}.sum()?:0
    valorRemissao = Dados.tributos.v2.acrescimos.dividas.calcula(parametros:["dividas":d.id,"dataBase":Datas.hoje()]).collect{it.valorRemissao}.sum()?:0
    valorTotal += (valorAtual-valorRemissao)   
  }
  //listagens
  receitas = receitas.unique().sort()
  anos = anos.unique().sort()
  listaReceitas = "$receitas"
  listaAnos = "$anos"
  //removendo casos zerados  
  se(valorTotal==0){continuar()}
  //linha de dados
  linha = [
    codigo: c.codigo?:"",
    nome: c.nome?:"",
    cpf: c.cpfCnpj?:"",
    endereco: c.enderecoPrincipalFormatado?:"",
    telefone: c.telefone?:"",
    email: c.email?:"",
    receitas: listaReceitas.replace("[","").replace("]",""),
    anos: listaAnos.replace("[","").replace("]",""),
    valorTotal: valorTotal
  ];
  imprimir linha
  fonte.inserirLinha(linha)
}
retornar fonte;
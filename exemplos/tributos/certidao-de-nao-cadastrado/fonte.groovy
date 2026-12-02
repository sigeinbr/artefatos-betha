esquema = [
  nome: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  texto: Esquema.caracter,
  grupo: Esquema.inteiro
];

fonte = Dados.dinamico.v2.novo(esquema);

contrib = Dados.tributos.v2.contribuintes.busca(criterio: "cpfCnpj = '$parametros.cpfCnpj.valor'", primeiro:true)?:nulo
imprimir contrib

se(contrib!=nulo){
  fonte.inserirLinha(
    nome: contrib.nome,
    cpfCnpj: contrib.cpfCnpj,
    texto: "O documento informado consta cadastrado em nome de $contrib.nome .",
    grupo: 0
  )
   imprimir "Consta"
}
se(contrib==nulo){
  fonte.inserirLinha(
    nome: parametros.nome.valor,
    cpfCnpj: parametros.cpfCnpj.valor,
    texto: "	Certifica-se para os devidos fins que o requerente em epígrafe não de encontra cadastrado em sistemas de banco de dados mobiliários (ou imobiliários) junto á Secretaria Muicipal de Fazenda no município de Itatiaia.",
    grupo: 1
  )
  imprimir "Não Consta"
}
retornar fonte;

//Certifica-se para os devidos fins que o requerente em epígrafe não de encontra cadastrado em sistemas de banco de dados mobiliários (ou imobiliários) junto á Secretaria Muicipal de Fazenda no município de Itatiaia.
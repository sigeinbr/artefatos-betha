anoInicial = parametros.anoInicial?.valor?:nulo;
anoFinal = parametros.anoFinal?.valor?:nulo;
quantidadeMinima = parametros.qntd?.valor?:1;

esquema = [
  contribuinteNome: Esquema.caracter,
  contribuinteCodigo: Esquema.caracter,
  contribuinteCpfCnpj: Esquema.caracter,
  imovelCodigo: Esquema.caracter,
  imovelInscricao: Esquema.caracter,
  imovelEndereco: Esquema.caracter,
  dividas: Esquema.lista(Esquema.objeto([  
    ano: Esquema.caracter,
    receita: Esquema.caracter,
    situacao: Esquema.caracter,
    executada: Esquema.caracter,
    valor: Esquema.numero,
    correcao: Esquema.numero,
    multa: Esquema.numero,
    juro: Esquema.numero,
    total: Esquema.numero
  ])),
  somaValor: Esquema.numero,
  somaCorrecao: Esquema.numero,
  somaMulta: Esquema.numero,
  somaJuro: Esquema.numero,
  somaTotal: Esquema.numero
];
fonte = Dados.dinamico.v2.novo(esquema);

dadosImoveis = Dados.tributos.v2.imoveis.busca(ordenacao: "id asc")
percorrer (dadosImoveis) { im ->
  
  dividas = []
  contaDivida = 0
  
  criterioDivida = Criterio.onde('ano').maiorOuIgualQue(anoInicial).e('ano').menorOuIgualQue(anoFinal)
  dadosDividas = Dados.tributos.v2.dividas.busca(criterio: "idImovel = $im.id and situacaoDivida in ('ABERTO', 'PARCELADA')")  
  percorrer (dadosDividas) { d ->
    
    acr = Dados.tributos.v2.acrescimos.dividas.calcula(parametros:["dividas":d.id],primeiro:true)?:nulo   
    dividas << [
      ano: d.ano,
      receita: d.creditoTributario.abreviatura,
      situacao: d.situacaoDivida.descricao,
      executada: d.executada?.valor?:"",  
      valor: acr?.valor?:0,
      correcao: acr?.correcao?:0,
      multa: acr?.multa?:0,
      juro: acr?.juro?:0,
      total: acr?.total?:0     
    ]; 
    contaDivida += 1    
  }
  
  se(contaDivida >= quantidadeMinima){    
    imovel=[ 
      contribuinteNome: im.responsavel.nome,
      contribuinteCodigo: im.responsavel.codigo,
      contribuinteCpfCnpj: im.responsavel.cpfCnpj,
      imovelCodigo: im.codigo,
      imovelInscricao: im.inscricaoImobiliariaFormatada,
      imovelEndereco: im.enderecoFormatado,
      dividas: dividas,
      somaValor: dividas.valor.sum(),
      somaCorrecao: dividas.correcao.sum(),
      somaMulta: dividas.multa.sum(),
      somaJuro: dividas.juro.sum(),
      somaTotal: dividas.total.sum()
    ];     
    imprimir imovel
    fonte.inserirLinha(imovel)
  }  
}
retornar fonte

esquema = [
  codigo: Esquema.caracter,
  ano: Esquema.caracter,
  imovel: Esquema.caracter,
  dataEmissao: Esquema.data,  
];

fonte = Dados.dinamico.v2.novo(esquema);

transferencias = Dados.tributos.v2.transferenciasImoveis.busca(criterio: "situacao = 'CALCULADA'")
percorrer (transferencias) { i ->
  imprimir i
  fonteItens = Dados.tributos.v2.transferenciasImoveis.itens.busca(criterio: "transferenciaImovel.id = $i.id",primeiro:true)?:nulo  
  
  debito = Dados.tributos.v2.debitos.busca(criterio: "idTransferenciaImoveis = $i.id and situacao = 'PAGA'",primeiro:true)?:nulo
  se(debito!=nulo){
    linha = [
      codigo: i.codigo?:"",
      ano: i.anoCadastro?:"",
      imovel: fonteItens.imovel.codigo?:"",
      dataEmissao: i.dataCadastro?:"",  
    ];
    
    imprimir linha;
    
    fonte.inserirLinha(linha);
  }  
}
retornar fonte;
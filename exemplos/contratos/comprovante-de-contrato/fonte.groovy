numContrato = parametros.numContrato.valor
entidade = parametros.entidade.selecionado.valor

listaItens = []
linha=[]

esquema = [
  numeroTermo: Esquema.caracter,
  sequencial: Esquema.caracter,
  processo: Esquema.caracter,
  fornecedor: Esquema.caracter,
  prazoEntrega: Esquema.caracter,
  formaPagamento: Esquema.caracter,
  tipoObjeto: Esquema.caracter,
  dataAssinatura: Esquema.caracter,
  objetoContratacao: Esquema.caracter,
  listaItens: Esquema.lista(Esquema.objeto([
      lote: Esquema.caracter,
      numero: Esquema.caracter,
      descricao: Esquema.caracter,
      unidade: Esquema.caracter,
      marca: Esquema.caracter,
      quantidade: Esquema.numero,
      valorUnit: Esquema.numero,
      valorTotal: Esquema.numero
    ]))
]

fonte = Dados.dinamico.v2.novo(esquema);

dadosContratacoes = Dados.contratos.v1.contratacoes.busca(criterio:"entidade.id = $entidade and sequencial = $numContrato",campos: "entidade(nome), tipoObjeto(tipoObjeto), fornecedor(pessoa(nome, cpfCnpj)), prazoEntrega(descricao), formaPagamento(descricao), camposAdicionais(padrao(codigoTipoAtoJuridico, numeroAtoJuridicoTCE)), processoAdministrativo(id,numeroProcesso), numeroProcesso, sequencial, anoProcesso, numeroTermo, ano, objetoContratacao, dataAssinatura, situacao")

percorrer (dadosContratacoes) { c ->
  
  dadosCompras = Dados.compras.v1.processosAdministrativos.busca(criterios:"id = c.processoAdministrativo.id",campos: "formaPagamento(descricao), prazoEntrega(descricao)",primeiro:true)

  dadosItens = Dados.contratos.v1.contratacoes.itens.busca(criterio: "contratacao.id = $c.id",campos: "numeroLote, descricaoLote, quantidade, numero, valorTotal, valorUnitarioPercentual, material(tipoMaterial, descricaoCompleta, descricao, codigoMaterial, unidadeMedida(nome, simbolo), classe(descricao), grupo(descricao)), marca(descricao), especificacao(descricao)")     
  percorrer (dadosItens) { i ->
    
    listaItens << [
      lote: i.numeroLote?:"S/L",
      numero: i.numero?:0,
      descricao: i.material?.descricao?:"",
      unidade: i.material?.unidadeMedida?.simbolo?:"",
      marca: i.marca?.descricao?:"",
      quantidade: i.quantidade?:0,
      valorUnit: i.valorUnitarioPercentual?:0,
      valorTotal: i.valorTotal?:0
    ]    
  }  
  
  linha<<[
    numeroTermo: c.numeroTermo +" / "+ c.ano?:"",
    sequencial: c.sequencial?:"",
    processo: c.numeroProcesso +" / "+ c.anoProcesso?:"",
    fornecedor: c.fornecedor?.pessoa?.nome +" - "+ c.fornecedor?.pessoa?.cpfCnpj?:"",
    prazoEntrega: dadosCompras.prazoEntrega?.descricao?:c.prazoEntrega?.descricao?:"",
    formaPagamento: dadosCompras.formaPagamento?.descricao?:c.formaPagamento?.descricao?:"",
    tipoObjeto: c.tipoObjeto?.tipoObjeto?:"",
    dataAssinatura: c.dataAssinatura?.formatar("dd/MM/yyyy")?:"",
    objetoContratacao: c.objetoContratacao?:"",
    listaItens: listaItens
  ]
  
  imprimir linha 
  fonte.inserirLinha(linha)  
}
retornar fonte;
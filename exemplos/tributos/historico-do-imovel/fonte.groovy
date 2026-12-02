enderecoUtils = importar "endereco_utils"

esquema = [
  enderecoFormatado:Esquema.caracter,
  inscricaoImobiliariaFormatada: Esquema.caracter,
  inscricaoMunicipal: Esquema.caracter,
  nomeResponsavel: Esquema.caracter,
  imovelInscricao: Esquema.inteiro,
  cpfCnpjResponsavel: Esquema.caracter,
  codigoResponsavel: Esquema.caracter,
  movimentacoes: Esquema.lista(Esquema.objeto([
    descricao: Esquema.caracter,
    dhMovimentacao: Esquema.data,
    nroProcesso: Esquema.caracter
  ]))
];
fonte = Dados.dinamico.v2.novo(esquema);

movimentacoes = []

dadosImoveis = Dados.tributos.v2.imoveis.busca(criterio: "id in (" + parametros.idImovel.selecionados.collect{ item -> item }.join(',') + ")")

percorrer (dadosImoveis) { itemImoveis ->
  enderecoFormatado = enderecoUtils.imoveis(itemImoveis, itemImoveis.id)
  inscricaoImobiliariaFormatada = itemImoveis.inscricaoImobiliariaFormatada
  inscricaoMunicipal = itemImoveis.responsavel.inscricaoMunicipal
  nomeResponsavel = itemImoveis.responsavel.nome
  cpfCnpjResponsavel = itemImoveis.responsavel.cpfCnpj
  codigoResponsavel  = itemImoveis.responsavel.codigo
  codigoImovel = itemImoveis.codigo
  
  dadosMovimentacoes = Dados.tributos.v2.imoveis.movimentacoes.busca(criterio: "tipoMovimentacao = 'AVERBACAO' and idImovel in (" +  itemImoveis.id + ")")
  
  percorrer (dadosMovimentacoes) { itemMovimentacoes ->
    imprimir "aqui", itemMovimentacoes
    movimentacoes << [
      descricao: itemMovimentacoes.descricao,
      dhMovimentacao: itemMovimentacoes.dhMovimentacao,
      nroProcesso: itemMovimentacoes.nroProcesso
    ]
  }
}

//ORDENANDO MOVIMENTAÇÕES POR DATA DA MAIS ANTIGA PARA A MAIS RECENTE
movimentacoes.sort{it.dhMovimentacao}.reverse(true)

linha = [
  enderecoFormatado: enderecoFormatado,
  inscricaoImobiliariaFormatada: inscricaoImobiliariaFormatada,
  inscricaoMunicipal: inscricaoMunicipal,
  nomeResponsavel: nomeResponsavel,
  cpfCnpjResponsavel: cpfCnpjResponsavel,
  codigoResponsavel: codigoResponsavel,
  movimentacoes: movimentacoes,
  imovelInscricao: codigoImovel,
]

fonte.inserirLinha(linha);

retornar fonte;
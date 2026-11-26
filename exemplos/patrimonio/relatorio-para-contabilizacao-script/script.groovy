esquema = [
  origem  : Esquema.caracter,
  placaBem: Esquema.caracter,
  
  
]


dataInicio = '1900-01-01T00:00:00'
dataFinal = '2023-12-31T23:59:59'

mapaConta = [:]

fonteMovimentos = Dados.patrimonio.v1.bens.movimentos;
filtroMovimentos = "dhMovimento >= '$dataInicio' and dhMovimento <= '$dataFinal'"
dadosMovimentos = fonteMovimentos.busca(campos: "origem, dhMovimento, vlMovimento, bem.numeroRegistro, tipoReavaliacao.variacao, reavaliacao.tipoReavaliacaoDesvalorizacao.descricao, reavaliacao.tipoReavaliacaoValorizacao.descricao, grupoBem.descricao", criterio: filtroMovimentos)

percorrer (dadosMovimentos) { i ->
  chave = i.origem
  valor = i.vlMovimento
  se (i.origem == "REAVALIACAO"){
    se (i.tipoReavaliacao.variacao == "V"){
      chave = i.reavaliacao.tipoReavaliacaoValorizacao.descricao
    }
    se (i.tipoReavaliacao.variacao == "D"){
      chave = i.reavaliacao.tipoReavaliacaoDesvalorizacao.descricao
    }
  }
  chave = [tipo: chave, grupo: i.grupoBem.descricao]
  se (mapaConta[chave]){
    mapaConta[chave] += valor
  }senao{
    mapaConta[chave] = valor
  }
}

mapaConta = mapaConta.sort{it.key.tipo+it.key.grupo}

imprimir "filtroMovimentos: $filtroMovimentos"
mapaConta.each{k,v ->
  imprimir "$k -> ${Numeros.arredonda(v,2)}"
}



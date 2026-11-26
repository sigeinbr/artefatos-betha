esquema = [
  tipo   : Esquema.caracter,
  grupo : Esquema.caracter,
  valor    : Esquema.numero,
]

fonte = Dados.dinamico.v2.novo(esquema)

dataInicial = parametros.dataInicial.valor.formatar("yyyy-MM-dd'T'00:00:00")
dataFinal = parametros.dataFinal.valor.formatar("yyyy-MM-dd'T'23:59:59")

imprimir "parametro" + dataInicial

mapaConta = [:]

fonteMovimentos = Dados.patrimonio.v1.bens.movimentos;

filtroMovimentos = "dhMovimento >= '$dataInicial' and dhMovimento <= '$dataFinal'"

dadosMovimentos = fonteMovimentos.busca(campos: "origem, dhMovimento, vlMovimento, bem.numeroRegistro, tipoReavaliacao.variacao, reavaliacao.tipoReavaliacaoDesvalorizacao.descricao, reavaliacao.tipoReavaliacaoValorizacao.descricao, grupoBem.descricao, bem.numeroPlaca", criterio: filtroMovimentos)

percorrer (dadosMovimentos) { i ->
 // imprimir i.dhMovimento
  
  chave = i.origem
  valor = i.vlMovimento
  tipoMovimento = i.origem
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
	imprimir "$k ->> $v"
  fonte.inserirLinha(
  	tipo: k.tipo,
    grupo: k.grupo,
    valor: v
  )
}


retornar fonte
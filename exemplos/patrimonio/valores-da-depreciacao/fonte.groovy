esquema = [
  numeroLote: Esquema.caracter,
  competencia: Esquema.caracter,
  responsavel: Esquema.caracter,
  valorDepreciacao: Esquema.numero,
  dataHoraDepreciacao: Esquema.caracter
]

//Fontes
fonte = Dados.dinamico.v2.novo(esquema)
fonteDepreciacoes = Dados.patrimonio.v1.depreciacoes;

//Parâmetros
pDataInicial = parametros.pDataInicial.valor
pDataFinal = parametros.pDataFinal.valor
pEntidade = parametros.pEntidade.selecionado.valor?.toLong()

//Campos
camposDepreciacoes = "id, nroLote, mesAno, vlTotalDepreciacao, usuarioCriacao, dhDepreciacao, responsavel(pessoa(nome)), entidade(id)"

//Critérios
criterioDepreciacoes = " "

if(pDataInicial && !pDataFinal){
	suspender("É preciso informar a data final")
}
if(pDataFinal && !pDataInicial){
	suspender("É preciso informar a data inicial")
}

if(pDataInicial){
  pDataInicial = pDataInicial.format("yyyy-MM-dd'T'HH:mm:SS")  
  criterioDepreciacoes += " dhDepreciacao >= $pDataInicial"
}
if(pDataFinal){
  pDataFinal = pDataFinal.format("yyyy-MM-dd'T'HH:mm:SS")  
  criterioDepreciacoes += " and dhDepreciacao <= $pDataFinal"
}

dadosDepreciacoes = fonteDepreciacoes.busca(campos: camposDepreciacoes, criterio: criterioDepreciacoes)

dadosDepreciacoes.each{ itemDepreciacoes ->

  if(itemDepreciacoes.entidade.id == pEntidade){
     linha = [
        numeroLote: itemDepreciacoes.nroLote,
        competencia: itemDepreciacoes.mesAno,
        responsavel: itemDepreciacoes.responsavel.pessoa.nome?:"NÃO INFORMADO",
        valorDepreciacao: itemDepreciacoes.vlTotalDepreciacao,
        dataHoraDepreciacao: itemDepreciacoes.dhDepreciacao.format("dd/MM/yyyy HH:mm:SS")
       
      ]
      imprimir linha
     fonte.inserirLinha(linha)
  }
}

retornar fonte
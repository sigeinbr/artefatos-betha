esquema = [
  contribuinte: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    codigo: Esquema.numero,
    dataLancamento: Esquema.caracter,
    abreviaturaCredito: Esquema.caracter,
    vlDesconto: Esquema.numero,
    vlLancado: Esquema.numero
  ]))
]
//29665,29515,29492
fonte = Dados.dinamico.v2.novo(esquema)
fonteContribuintes = Dados.tributos.v2.contribuintes;

////---- Variáveis -----////


listaContribuinte = [];
mapContribuintes = [:]

////---- Função -------////
getContribuinte = { idContribuinte ->
  contribuinte = []
  tentar{
    if(mapContribuintes[idContribuinte]){
      contribuinte =[
        nome   : mapContribuintes[idContribuinte].nome,
        codigo : mapContribuintes[idContribuinte].codigo,
      ]    	
    }else{
      Dados.tributos.v2
      .contribuintes
      .busca(criterio: "id = ${idContribuinte}").each{ pessoa ->
        mapContribuintes[idContribuinte] = [
          nome   : pessoa.nome,
          codigo : pessoa.codigo
        ]
        contribuinte = [
          nome   : pessoa.nome,
          codigo : pessoa.codigo,
        ]  
      }
    }
  }tratar{
    imprimir "Erro ao executar função 'getContribuinte'. Erro: $excecao"; 
  }
  retornar contribuinte
}


dtInicio = parametros.dtInicio?.valor?.formatar("yyyy-MM-dd");
dtFim    = parametros.dtFim?.valor?.formatar("yyyy-MM-dd");
creditos = parametros.creditos.valor


//
criterio = "dtLancamento >= '${dtInicio}' and dtLancamento <= '${dtFim}' and situacao = 'ABERTO'"

se(creditos) {  
  criterio += " and idCredito in (${creditos})"
}

imprimir criterio

Dados.tributos.v2.debitos.busca(criterio: criterio).each{ itemdebitos ->
  dadosContribuinte = getContribuinte(itemdebitos.idContribuinte)
  listaContribuinte << [
    nome		       : dadosContribuinte.nome,
    codigo		       : dadosContribuinte.codigo,
    vlLancado		   : itemdebitos.vlLancado,
    vlDesconto		   : itemdebitos.vlDesconto,
    dataLancamento     : Datas.formatar(itemdebitos.dhLancamento,"dd/MM/yyyy"),
    abreviaturaCredito : itemdebitos.abreviaturaCredito,
  ]
}

imprimir listaContribuinte

fonte.inserirLinha(linha = [
  contribuinte: listaContribuinte
])

retornar fonte
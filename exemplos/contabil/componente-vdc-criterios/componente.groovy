tipos = importar "vdc.tipos"

between = { nomeColuna, valorInicial, valorFinal, inclusive = true -> 
    return nomeColuna
      	.concat(inclusive ? " >= " : " > ")
      	.concat(tipos.isTexto(valorInicial) ? "'${valorInicial}'" : valorInicial.toString())
      	.concat(" and $nomeColuna")
	    .concat(inclusive ? " <= " : " < ")
    	.concat(tipos.isTexto(valorFinal) ? "'${valorFinal}'" : valorFinal.toString())  
}

paginarIn = { coluna, valores, clausula = "in", pegarCaracteres = 1, direcao = "esquerda", tamanhoLote = 400, tamanhoPagina = 600 ->
    def filtros = []
  
  	montaIn = { lista ->
  		return "${coluna} ${clausula} " + lista.collect { "'$it'" }.toString().replaceAll("\\[", "(").replaceAll("]", ")")    
    }
  
  	if (pegarCaracteres == 0) {
      valores.unique { a, b -> a <=> b }.collate(tamanhoPagina).each { filtros << [filtro: montaIn(it), 
                                                                                   pesquisa: null, 
                                                                                   direcao: null, 
                                                                                   clausula: clausula, 
                                                                                   valorClausula: it.collect { it.toString() }] }        
      return filtros
  	}
	
  	Map agrupados = valores.groupBy { direcao = 'esquerda' ? it.toString().esquerda(pegarCaracteres) : it.toString().direita(pegarCaracteres) }

  	agrupados.keySet().each {
        if (agrupados.get(it).size() > tamanhoLote) {
          filtros.addAll(paginarIn(coluna, agrupados.get(it), clausula, pegarCaracteres + 1, 300, 300 ))
        } else {
          def filtro = coluna.concat(" like '$it*'")
          agrupados.get(it).collate(tamanhoPagina).each { grupo -> filtro = filtro.concat(" and ${montaIn(grupo)}") }
          filtros << [filtro: filtro, 
                      pesquisa: it, 
                      direcao: direcao, 
                      clausula: clausula, 
                      valorClausula: agrupados.get(it).collect { it.toString() } ]
        }
    }  
	return filtros
}

andLike = { coluna, valores ->
  return clausulaLike(coluna, "like", "and", valores)
}

orLike = { coluna, valores ->
  return clausulaLike(coluna, "like", "or", valores)
}

andNotLike = { coluna, valores ->
  return clausulaLike(coluna, "not like", "and", valores)
}

orNotLike = { coluna, valores ->
  return clausulaLike(coluna, "not like", "or", valores)
}

clausulaLike = { coluna, clausula, operador, valores ->
  return "($coluna $clausula '".concat(valores.join("' $operador $coluna $clausula '")).concat("')")
}

Scripts.exportar (
  between: between,
  andLike: andLike,
  orLike: orLike,  
  andNotLike: andNotLike,
  orNotLike: orNotLike,
  paginarIn: paginarIn
)
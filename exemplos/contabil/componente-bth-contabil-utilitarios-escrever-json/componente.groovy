// 'bth.contabil.utilitarios.escrever.json'
// ESTRUTURA DE ESCRITA DE JSON
//@recebe string json
def iniciaJSON = {
    return " { "
}
//@recebe string json
def finalizaJSON = { param ->
    return param.concat(" } ")
}
def separador = { json ->
    return json.concat(" , ")
}
//@atributo string para adicionao o atrubito ao json
//@json string json
def atributo = { valor,json ->
    return json.concat(" \"$valor\" : ")
}
def atributoNumero = { valor, json ->
    descricao = String.valueOf(Numeros.arredonda(BigDecimal.valueOf(valor), 2) + 0.00)//.replace('.',',')
    return json.concat(" $descricao ")
}
def atributoTexto = { valor, json ->
    return json.concat(" \"$valor\"  ")
}
def atributoInteiro = { valor, json ->
    return json.concat(" $valor ")
}
def objeto = { objeto,json ->
    return json.concat(" \"$objeto\" : ")
}
def iniciaObjeto = { json ->
    return json.concat(" { ")
}
def finalizaObjeto = { json ->
    return json.concat(" } ")
}
def objetoAtributo = { valor,json ->
    return json.concat(" \"$valor\" : ")
}
def objetoAtributoNumero = { valor, json ->
    descricao = String.valueOf(Numeros.arredonda(BigDecimal.valueOf(valor), 2) + 0.00)//.replace('.',',')
    return json.concat(" $descricao ")
}
def objetoAtributoTexto = { valor, json ->
    return json.concat(" \"$valor\"  ")
}
def objetoAtributoInteiro = { valor, json ->
    return json.concat(" $valor ")
}
def lista = { valor,json ->
    return json.concat(" \"$valor\" : [")
}
def finalizaLista = {json ->
        return json.concat(" ] ")
}
def iniciaAtributoLista = { json ->
    return json.concat( " { ")
}
def finalizaAtributoLista = { json ->
    return json.concat( " } ")
}

Scripts.exportar(
	iniciaJSON : iniciaJSON,
	finalizaJSON  : finalizaJSON,
	separador : separador,
	atributo  : atributo,
	atributoNumero  : atributoNumero,
	atributoTexto  : atributoTexto,
	atributoInteiro : atributoInteiro,
	objeto  : objeto,
	iniciaObjeto  : iniciaObjeto,
	finalizaObjeto : finalizaObjeto,
	objetoAtributo  : objetoAtributo,
	objetoAtributoNumero  : objetoAtributoNumero,
	objetoAtributoTexto : objetoAtributoTexto,
	objetoAtributoInteiro : objetoAtributoInteiro,
	lista : lista,
	finalizaLista : finalizaLista,
	iniciaAtributoLista  : iniciaAtributoLista,
	finalizaAtributoLista : finalizaAtributoLista
)

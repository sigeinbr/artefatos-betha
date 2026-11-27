esquemaMaterial =[
	descricao:Esquema.caracter,
  	codigo:Esquema.caracter,
  	grupo:Esquema.caracter,
  	classe:Esquema.caracter,
  	tipo:Esquema.caracter,
    ativo:Esquema.caracter
]

//PREPARAÇÃO DOS PARÂMETROS
//---------------------------------------------------------------------------------------------------------------------------------------
p_grupo=parametros.grupo.selecionado?:nulo //se o parametro não for informado, retornará nulo
p_classe=parametros.classe.selecionado?:nulo //se o parametro não for informado, retornará nulo
p_tipo=parametros.tipo.selecionados?:nulo //se o parametro não for informado, retornará nulo
p_ativo=parametros.ativo.selecionado?:nulo //se o parametro não for informado, retornará nulo

imprimir "-------------------------------------\n"+
  	     "		PARÂMETROS INFORMADOS\n"+
         "		Grupo----> ${p_grupo} \n"+
		 "		Classe---> ${p_classe} \n"+
 		 "		Tipo-----> ${p_tipo} \n"+
         "		Ativo----> ${p_ativo} \n"+
         "-------------------------------------"
imprimir('Preparação dos Parâmetros finalizada com sucesso') 
//-------------------------------------------------------------------------------------------------------------------------------------------

//CRIAÇÃO DE FILTROS DE ACORDO COMS OS PARÂMETROS INFORMADOS
imprimir "----------------------------------------\n"+
         "CRIAÇÃO DO FILTRO DA FONTE DE DADOS"


filtroMateriais =''
se(p_grupo){ 
  filtroMateriais = filtroMateriais +"grupo.id = ${p_grupo}"
  imprimir 'Incluído o parâmetro Grupo junto ao filtro ------> '+ filtroMateriais
}senao{
  imprimir 'Filtro Grupo não foi gerado'
}

se(p_classe){ 
  se(filtroMateriais!= ''){  
    filtroMateriais=filtroMateriais+' and '
  }
  filtroMateriais = filtroMateriais +"classe.id = ${p_classe}" //informa o novo filtro
  imprimir 'Incluído o parâmetro Classe junto ao filtro ------> '+ filtroMateriais
}senao{
  imprimir 'Filtro Classe não foi gerado'
}

se(p_tipo){ 
  se(filtroMateriais!=''){   
	filtroMateriais=filtroMateriais+' and ' 
  }
  p_tipo=p_tipo.toString().replace("[","'").replace("]","'").replace(",","','").replace(" ","") //Transoforma a lista de tipos em uma string para busca
  filtroMateriais=filtroMateriais+" tipoMaterial in(${p_tipo})"
  imprimir 'Incluído o parâmetro Tipo junto ao filtro ------> '+ filtroMateriais
}senao{ 
  imprimir 'Filtro Tipo não foi gerado'
}
imprimir "----------------------------------------\n"+
		 "Preparação dos filtros finalizada com sucesso"
//------------------------------------------------------------------------------------------------------------------------------------

imprimir "----------------------------------------\n"+
		 "Realizando consulta na fonte de dados"
minhaFonte = Dados.dinamico.v2.novo(esquemaMaterial)

fonteMateriais = Dados.almoxarifado.v1.materiais
dadosMateriais = fonteMateriais.busca(criterio: filtroMateriais,campos: "grupo(descricao),  classe(descricao), codigoMaterial, descricao, tipoMaterial, ativo", ordenacao:'grupo.descricao')

percorrer (dadosMateriais) { itemMateriais ->
  imprimir p_ativo
  imprimir itemMateriais.ativo  
  
  se(p_ativo == nulo){ // enviar todos os materias, independente do parametro ativo
    imprimir "Entrou com parametro ativo vazio"
    imprimir item
    minhaFonte.inserirLinha(
      descricao:itemMateriais.descricao,
      codigo:itemMateriais.codigoMaterial,
      grupo:itemMateriais.grupo.descricao,
      classe:itemMateriais.classe.descricao,
      tipo:itemMateriais.tipoMaterial,
      ativo:itemMateriais.ativo
    )
  }senao{
    se("'"+p_ativo+"'" == "'"+itemMateriais.ativo+"'"){ // enviar somente os materias filtrados pelo parametro ativo
      imprimir "Entrou com parametro ativo preenchido igual ao cadastrado"
      imprimir item
      minhaFonte.inserirLinha(
        descricao:itemMateriais.descricao,
        codigo:itemMateriais.codigoMaterial,
        grupo:itemMateriais.grupo.descricao,
        classe:itemMateriais.classe.descricao,
        tipo:itemMateriais.tipoMaterial,
        ativo:itemMateriais.ativo
      )
    }
  }
}

imprimir('Execução da fonte de dados realizada com sucesso')
retornar minhaFonte



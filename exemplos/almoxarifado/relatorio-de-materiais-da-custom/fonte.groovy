fonteMateriais = Dados.almoxarifado.v1.materiais;

esquema = [
  material: Esquema.caracter,
  nomeGrupo: Esquema.caracter,
  nomeClasse: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  tipoMaterial: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema);

p_grupo = parametros.grupo?.selecionado?.valor
p_classe = parametros.classe?.selecionado?.valor

criterio = Criterio.onde("grupo.id").igual(p_grupo).e("classe.id").igual(p_classe)

campos = "descricao, grupo(descricao), classe(descricao), unidadeMedida(simbolo), tipoMaterial"

dadosMateriais = fonteMateriais.busca(criterio: criterio, campos: campos)

percorrer (dadosMateriais) { itemMateriais ->
  imprimir itemMateriais
  
  fonte.inserirLinha(
    material: itemMateriais.descricao,
    nomeGrupo: itemMateriais.grupo.descricao,
    nomeClasse: itemMateriais.classe.descricao,
    unidadeMedida: itemMateriais.unidadeMedida.simbolo,
    tipoMaterial: itemMateriais.tipoMaterial
  )

}

retornar fonte


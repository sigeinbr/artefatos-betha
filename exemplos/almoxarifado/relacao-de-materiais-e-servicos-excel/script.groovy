//arquivo = Arquivo.novo('arquivo.csv', 'csv', [encoding: 'iso-8859-1'])
arquivo = Arquivo.novo('arquivo.csv', 'csv')
arquivo.escrever("Codigo | Descricao | Grupo | Classe | Tipo | Situacao")
arquivo.novaLinha()

fonteMateriais = Dados.almoxarifado.v1.materiais;
dadosMateriais = fonteMateriais.busca(campos: "codigoMaterial, descricao, grupo(descricao), classe(descricao), tipoMaterial, ativo")
percorrer (dadosMateriais) { itemMateriais ->
  situacao = "ATIVO"
  
  se(itemMateriais.ativo == false){
    situacao = "INATIVO"
  }
  
  arquivo.escrever("$itemMateriais.codigoMaterial | $itemMateriais.descricao | $itemMateriais.grupo.descricao | $itemMateriais.classe.descricao | $itemMateriais.tipoMaterial | $situacao")
  arquivo.novaLinha()
}

Resultado.arquivo(arquivo)
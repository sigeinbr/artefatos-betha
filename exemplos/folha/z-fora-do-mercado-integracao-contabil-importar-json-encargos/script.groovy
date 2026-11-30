arquivo = parametros.arquivo.valor
resultado = Arquivo.ler(arquivo, 'txt')
resultado = resultado.lerLinha()
json = JSON.ler("${resultado}")

Object conteudo = json.conteudo

List listaEncargos = []
for (encargo in conteudo.encargos) {
  Object e = [descricaoEncargo: encargo.descricaoEncargo, valor: encargo.valor]
  listaEncargos.add(e)
}

List listaAgrupada = listaEncargos.groupBy { el -> [descricaoEncargo: el.descricaoEncargo] }.collect { k, v ->
  [
          descricaoEncargo : k.descricaoEncargo,
          valor            : v.collect { it.valor }.sum()
  ]
}

listaAgrupada.sort { it.descricaoEncargo }
listaAgrupada.each { imprimir(it) }
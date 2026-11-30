arquivo = parametros.arquivo.valor
resultado = Arquivo.ler(arquivo, 'txt')
resultado = resultado.lerLinha()
json = JSON.ler("${resultado}")
                
Object conteudo = json.conteudo

List listaEventos = []
for (evento in conteudo.eventos) {
  Object e = [numeroEvento: evento.numeroEvento, valor: evento.valor]
  listaEventos.add(e)
}

List listaAgrupada = listaEventos.groupBy { el -> [numeroEvento: el.numeroEvento,] }.collect { k, v ->
  [
          numeroEvento   : k.numeroEvento.toInteger(),
          valor          : v.collect { it.valor }.sum()
  ]
}

listaAgrupada.sort { it.numeroEvento }
listaAgrupada.each { imprimir(it) }
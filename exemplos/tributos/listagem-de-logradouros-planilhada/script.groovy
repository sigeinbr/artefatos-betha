rec = Arquivo.novo('logradouros.html', 'txt');

rec.escrever('<table>')
rec.novaLinha()
rec.escrever('<tr>')
rec.novaLinha() 
// - - - - - -
rec.escrever('<th>Codigo</th>')
rec.novaLinha()
rec.escrever('<th>Tipo</th>')
rec.novaLinha()
rec.escrever('<th>Nome</th>')
rec.novaLinha()
rec.escrever('<th>Municipio</th>')
rec.novaLinha()
rec.escrever('<th>Qtd.Bairros</th>')
rec.novaLinha()
rec.escrever('<th>Bairros</th>')
rec.novaLinha()
rec.escrever('<th>CEP</th>')
rec.novaLinha()
// - - - - - -
rec.escrever('</tr>')
rec.novaLinha()  

removerAcentos = {a ->
  return a.expressao(~/[à|á|ã|â]/).substituirPor("a")
  .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|É]/).substituirPor("E")
  .expressao(~/[í|î]/).substituirPor("i")  
  .expressao(~/[Í|Î]/).substituirPor("I")  
  .expressao(~/[õ|ó|ô]/).substituirPor("o")  
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú|û]/).substituirPor("u")
  .expressao(~/[Ú|Ü|Û]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  .expressao(~/  /).substituirPor(" ")
  .expressao(~/[,|\\n\|\/\|-|_||.|!|@|#|$|%|¨|&||^|´|.||:|;|)|(|%|\-|]/).substituirPor("")
}


logradouros = Dados.tributos.v2.logradouros.busca()

percorrer (logradouros) { l ->
  
  
  rec.escrever('<tr>')
  rec.novaLinha()
  rec.escrever('<td>'+l.codigo+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+l.tipoLogradouroDescricao+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+l.nome+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+l.municipio.nome+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+l.bairros.size()+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+l.bairros.nome.join(",")+'</td>')
  rec.novaLinha()
    rec.escrever('<td>'+l.cep+'</td>')
  rec.novaLinha()
  
}
rec.novaLinha()
rec.escrever('</table>')

Resultado.arquivo(rec, 'logradouros.xls', 'logradouros');
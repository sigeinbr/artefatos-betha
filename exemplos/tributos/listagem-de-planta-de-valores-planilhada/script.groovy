rec = Arquivo.novo('planta_de_valores.html', 'txt');

rec.escrever('<table>')
rec.novaLinha()
rec.escrever('<tr>')
rec.novaLinha() 
// - - - - - -
rec.escrever('<th>Ano</th>')
rec.novaLinha()
rec.escrever('<th>Logradouro</th>')
rec.novaLinha()
rec.escrever('<th>Bairro</th>')
rec.novaLinha()
rec.escrever('<th>Distrito</th>')
rec.novaLinha()
rec.escrever('<th>Seção</th>')
rec.novaLinha()
rec.escrever('<th>Face</th>')
rec.novaLinha()
rec.escrever('<th>Valor M2</th>')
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


plantaValores = Dados.tributos.v2.plantaValores.busca(ordenacao: "ano desc")

percorrer (plantaValores) { p ->
  
  
  rec.escrever('<tr>')
  rec.novaLinha()
  rec.escrever('<td>'+p.ano+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+p.logradouro.codigo+' - '+p.logradouro.tipoLogradouroDescricao+' '+p.logradouro.nome+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+(p.bairro.codigo == 0 ?"":p.bairro.codigo+' - ') +p.bairro.nome+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+(p.distrito.codigo == 0 ?"":p.distrito.codigo+' - ') +p.distrito.nome+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+"'$p.secao.nroSecao'"+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+p.face.descricao+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+("$p.vlMetroQuadrado").replace(".",",")+'</td>')
  rec.novaLinha()
  
}


rec.novaLinha()
rec.escrever('</table>')

Resultado.arquivo(rec, 'planta_de_valores.xls', 'planta_de_valores');
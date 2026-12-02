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
  .expressao(~/[,|\/\|-|_||.|!|@|#|$|%|¨|&||^|´|.||:|;|)|(|%|\-|]/).substituirPor("")
}


fonteContribuintes = Dados.tributos.v2.contribuintes;
fonteImoveis = Dados.tributos.v2.imoveis;

rec = Arquivo.novo('contribuinte.html', 'txt');

rec.escrever('<table>')
rec.novaLinha()  
rec.escrever('<tr>')
rec.novaLinha()    
rec.escrever('<th>Codigo</th>')
rec.novaLinha()  
rec.escrever('<th>Nome</th>')
rec.novaLinha()
rec.escrever('<th>CPF/CNPJ</th>')
rec.novaLinha()
rec.escrever('<th>Email</th>')
rec.novaLinha()
rec.escrever('<th>Telefone</th>')
rec.novaLinha()
rec.escrever('<th>Endereco</th>')
rec.novaLinha()
rec.escrever('<th>Tipo Divida</th>')
rec.novaLinha()
rec.escrever('<th>Possui Imovel</th>')
rec.novaLinha()
rec.escrever('<th>Codigo Imovel</th>')
rec.novaLinha()
rec.escrever('<th>Inscricao Municipal</th>')
rec.novaLinha()
rec.escrever('</tr>')
rec.novaLinha()  

codigo = ""
nome = ""
cpfCnpj = ""
email = ""
telefone = ""
endereco = ""

//criterioContribuintes = "id in(54146279,54243807)"
filtroContribuinte = "situacao != 'DESATIVADO'"

dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuinte, ordenacao:"nome asc")

percorrer (dadosContribuintes) { c ->
  
  // VERIFICAÇÕES <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<
  possuiDivida = parametros.possuiDivida?.selecionado?.valor?:nulo;
  tipoDivida = ""
  se(possuiDivida != nulo){
    apenasExecutada = parametros.apenasExecutada?.selecionado?.valor?:nulo;
    anoInicialDivida = parametros.anoInicialDivida?.valor?:1990;
    anoFinalDivida = parametros.anoFinalDivida?.valor?:2099;
    dividaNormal = Dados.tributos.v2.dividas.busca(criterio: "contribuinte.id = $c.id and ano >= $anoInicialDivida and ano <= $anoFinalDivida and executada = 'NAO' and situacaoDivida = 'ABERTO' ",primeiro:true)? 'SIM' : 'NÃO'
    dividaExec = Dados.tributos.v2.dividas.busca(criterio: "contribuinte.id = $c.id and ano >= $anoInicialDivida and ano <= $anoFinalDivida and executada = 'SIM' and situacaoDivida = 'ABERTO'",primeiro:true)? 'SIM' : 'NÃO'   
    se(possuiDivida == 'SIM' && dividaNormal == 'NÃO' && dividaExec == 'NÃO'){continuar()}
    se(possuiDivida == 'NÃO' && (dividaNormal == 'SIM' || dividaExec == 'SIM')){continuar()}
    se(possuiDivida == 'SIM' && apenasExecutada == 'SIM' && dividaExec == 'NÃO'){continuar()}
    se(dividaNormal == 'NÃO' && dividaExec == 'SIM'){tipoDivida = "AJUIZADA"}
    se(dividaNormal == 'SIM' && dividaExec == 'NÃO'){tipoDivida = "NORMAL"}
    se(dividaNormal == 'SIM' && dividaExec == 'SIM'){tipoDivida = "AMBAS"}
  }
  // VERIFICAÇÕES <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<
  
  possuiImovel = "";
  verificaImovel = false;
  filtroImoveis = "responsavel.id = $c.id"
  imv = fonteImoveis.busca(criterio: filtroImoveis,campos: "responsavel(id, nome), corresponsavel(id, nome),codigo", primeiro:true)
  imprimir imv
  se(imv == null || imv.responsavel.nome == ""){
    imv = fonteImoveis.busca(criterio: "corresponsavel.id = $c.id",campos: "responsavel(id, nome), corresponsavel(id, nome),codigo", primeiro:true)
    imprimir "Passei aqui"
  }
  se(imv.responsavel.nome != "" || imv.corresponsavel.nome != ""){
    verificaImovel = true
    possuiImovel = "Sim"
  }
  se(!verificaImovel){
    imprimir "Não Possui Imóvel"
    possuiImovel = "Não"
  }senao{
    imprimir "Dados Imovel: $imv.codigo - $imv.responsavel.nome / Contribuinte: $c.nome / Corresponsavel: $imv.corresponsavel.nome"
  }
  codigo = c.codigo
  nome = c.nome.replace("'","")
  cpfCnpj = c.cpfCnpj
  email = c.email
  telefone = c.telefone
  endereco = c.enderecoPrincipalFormatado
  inscricaoMunicipal = c.inscricaoMunicipal
  
  rec.escrever('<tr>')
  rec.novaLinha()
  rec.escrever('<td>'+codigo+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+removerAcentos(nome)+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+"'"+cpfCnpj+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+email+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+telefone+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+removerAcentos(endereco)+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+tipoDivida+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+possuiImovel+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+imv.codigo+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+inscricaoMunicipal+'</td>')
  rec.novaLinha()
}


rec.novaLinha()
rec.escrever('</table>')


Resultado.arquivo(rec, 'contribuinte.xls', 'contribuintes');
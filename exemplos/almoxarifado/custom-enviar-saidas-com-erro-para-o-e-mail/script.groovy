fonteSMI = Dados.almoxarifado.v1.saidaMaterialItem;
camposSMI = "entidade.nome, situacao, numeroItem, saidaMaterial(numeroSaida, situacaoSaida, almoxarifado.descricao, dataSaida)"
criterioSMI = "situacao not in ('FINALIZADO') and saida.situacaoSaida not in ('EDICAO','FINALIZADA')"
dadosSMI = fonteSMI.busca(campos:camposSMI, criterio:criterioSMI)
entiAlmo = dadosSMI.groupBy{[entidade:it.entidade.nome, almoxarifado:it.saidaMaterial.almoxarifado.descricao]}.groupBy{it.key.entidade}

textoEmail = ""

entiAlmo.sort{it.key}.each{ a,b ->
  imprimir "-"
  imprimir "-"
  imprimir "ENTIDADE: $a"
  
  textoEmail += "<h2><b>$a</b></h2>"
  
  b.each.sort{it.key}{ c,d ->
    imprimir "---"
    imprimir "---"
    imprimir "ALMOXARIFADO: $c.almoxarifado"
    
    textoEmail += "<h3><b>ALMOXARIFADO:</b> $c.almoxarifado</h3>"
	textoEmail += "<table style='border:1px solid black; width:100%'>"
    textoEmail += "<tr><th style='border:1px solid black'>Nº do saída</th>"
    textoEmail += "<th style='border:1px solid black'>Situação da saída</th>"
    textoEmail += "<th style='border:1px solid black'>Data de saída</th>"
    textoEmail += "<th style='border:1px solid black'>Nº do item</th>"
    textoEmail += "<th style='border:1px solid black'>Situação do item</th></tr>"
    
    
    d.sort{e,f -> e.saidaMaterial.numeroSaida <=> f.saidaMaterial.numeroSaida ?: e.numeroItem <=> f.numeroItem}.each{ ismi ->
      imprimir "saida ($ismi.saidaMaterial.numeroSaida -- $ismi.saidaMaterial.situacaoSaida) -- item ($ismi.numeroItem -- $ismi.situacao)"
      
      textoEmail += "<tr><td style='border:1px solid black'>$ismi.saidaMaterial.numeroSaida</td>"
      textoEmail += "<td style='border:1px solid black'>${(ismi.saidaMaterial.situacaoSaida ? ismi.saidaMaterial.$situacaoSaida.descricao : " - ")}</td>"
      textoEmail += "<td style='border:1px solid black'>${ismi.saidaMaterial.dataSaida.formatar('dd/MM/yyyy')}</td>"
      textoEmail += "<td style='border:1px solid black'>$ismi.numeroItem</td>"
      textoEmail += "<td style='border:1px solid black'>${(ismi.situacao ? ismi.$situacao.descricao : " - ")}</td></tr>"
    }
  }
  
  textoEmail += "</table>"
}

percorrer(parametros.emails.selecionados.valor){email ->
  msg = Email.novo()
  .de("betha@betha.com.br","Betha Sistemas")
  .para(email,"Usuário interessado")
  .mensagemHtml(textoEmail)
  .assunto("Saídas com erro")
  .enviar()
}
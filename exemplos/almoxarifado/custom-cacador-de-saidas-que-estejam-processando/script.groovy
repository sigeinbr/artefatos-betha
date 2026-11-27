fonteSMI = Dados.almoxarifado.v1.saidaMaterialItem;
camposSMI = "entidade.nome, situacao, numeroItem, saidaMaterial(numeroSaida, situacaoSaida, almoxarifado.descricao)"
criterioSMI = "situacao not in ('FINALIZADO') and saida.situacaoSaida not in ('EDICAO','FINALIZADA')"
dadosSMI = fonteSMI.busca(campos:camposSMI, criterio:criterioSMI)
entiAlmo = dadosSMI.groupBy{[entidade:it.entidade.nome, almoxarifado:it.saidaMaterial.almoxarifado.descricao]}.groupBy{it.key.entidade}

entiAlmo.each{ a,b ->
  imprimir "-"
  imprimir "-"
  imprimir "ENTIDADE: $a"
  
  b.each{ c,d ->
    imprimir "---"
    imprimir "---"
    imprimir "ALMOXARIFADO: $c.almoxarifado"
    
    d.sort{e,f -> e.saidaMaterial.numeroSaida <=> f.saidaMaterial.numeroSaida ?: e.numeroItem <=> f.numeroItem}.each{ ismi ->
   		imprimir "saida ($ismi.saidaMaterial.numeroSaida -- $ismi.saidaMaterial.situacaoSaida) -- item ($ismi.numeroItem -- $ismi.situacao)"   
    }
  }
}
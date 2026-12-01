//parametros
selecaoAvancada = parametros.selecaoAvancada.selecionado?.valor?:""
competencia = parametros.competencia.valor
ordenacao = parametros.ordenacao.selecionado.valor
rotaParam = parametros.rota.selecionados.valor

se(selecaoAvancada != ""){
  selecaoAvancada = "id in (${selecaoAvancada.substituir("[","").substituir("]","")})"
}

rota = []
percorrer(rotaParam){ r ->
  rota << r.toInteger()
  
}


imprimir "rota: $rota; ordem: $ordenacao; selecao Avancada: $selecaoAvancada"

esquema = [
  ordem: Esquema.caracter,
  matricula: Esquema.caracter,
  nomeFuncionario: Esquema.caracter,
  linhaOnibus: Esquema.caracter,
  faixa: Esquema.caracter,
  quantidadeDias: Esquema.caracter,
  valorUnitario: Esquema.numero,
  valorServidor: Esquema.numero,
  valorEntidade: Esquema.numero,
  valorOrganograma:  Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema);

//BUSCA DADOS
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteDespesasValeTransporte = Dados.rh.v1.despesasValeTransporte;
dadosDespesasValeTransporte = fonteDespesasValeTransporte.busca(campos: "quantidadeDias, quantidadePasses, valorUnitario, valorEntidade, valorServidor, linhaTrajeto(rota(id, linha, empresa(cnpj, nomeFantasia)), faixa(descricao), id), valeTransporteDespesa(competencia, id, valorTotalServidor, valorTotalEntidade, matricula(id, numero, pessoa(cpf, nome, id))), id", parametros:["selecaoAvancada":selecaoAvancada])
imprimir "Total itens fonte: " + dadosDespesasValeTransporte.size()

//FILTROS DINAMICOS
dadosDespesasValeTransporte = dadosDespesasValeTransporte.findAll{i -> i.valeTransporteDespesa.competencia == competencia}
se(rota.size() > 0){
  dadosDespesasValeTransporte = dadosDespesasValeTransporte.findAll{i -> i.linhaTrajeto.rota.id.toInteger() in rota}
}

imprimir "Total itens fonte filtrado: " + dadosDespesasValeTransporte.size()

ordem = ""
se(ordenacao == "matricula"){
  imprimir "ordenando pela matricula"
  dadosDespesasValeTransporte = dadosDespesasValeTransporte.sort{ s -> s.valeTransporteDespesa.matricula.numero}
  
}
se(ordenacao == "nome"){
  imprimir "ordenando pelo nome do funcionario"
  dadosDespesasValeTransporte = dadosDespesasValeTransporte.sort{ s -> s.valeTransporteDespesa.matricula.pessoa.nome}
}

percorrer(dadosDespesasValeTransporte) { vale ->

  filtroMatriculas = "id = ${vale.valeTransporteDespesa.matricula.id}"

  dadosMatriculas = fonteMatriculas.busca(
    criterio: filtroMatriculas,
    campos: "id, organograma(descricao)"
  )

  organogramaDescricao = ""

  imprimir "Matrícula consultada: ${filtroMatriculas}"
  imprimir "Matrículas encontradas: ${dadosMatriculas.size()}"

  if (ordenacao == "matricula") {
    ordem = vale.valeTransporteDespesa.matricula.numero.toString()
  } else {
    ordem = vale.valeTransporteDespesa.matricula.pessoa.nome.toString()
  }

  valorTotal = vale.valorEntidade + vale.valorServidor
percorrer(dadosMatriculas) { item ->
 organogramaDescricao = item.organograma.descricao?:""
}
  registro = [
    ordem: ordem,
    matricula: vale.valeTransporteDespesa.matricula.numero,
    nomeFuncionario: vale.valeTransporteDespesa.matricula.pessoa.nome,
    linhaOnibus: vale.linhaTrajeto.rota.linha,
    faixa: vale.linhaTrajeto.faixa.descricao,
    quantidadeDias: vale.quantidadeDias.toString(),
    valorUnitario: Numeros.arredonda(vale.valorUnitario, 2),
    valorServidor: Numeros.arredonda(vale.valorServidor, 2),
    valorEntidade: Numeros.arredonda(valorTotal, 2),
    valorOrganograma: organogramaDescricao
  ]

  imprimir "Registro adicionado: ${registro}"

  fonte.inserirLinha(registro)
}

retornar fonte
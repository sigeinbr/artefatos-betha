// [AGENTE] Fonte - Relação de Vales Transportes - PMP (ajuste)
// Base: fonte "Relação de Vales Transportes -PMP" (Piraí). Ajuste: quebra por empresa (Local de Compra) e por servidor.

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
  empresaCodigo: Esquema.caracter,
  empresaNome: Esquema.caracter,
  empresaCnpj: Esquema.caracter,
  ordem: Esquema.caracter,
  matricula: Esquema.caracter,
  nomeFuncionario: Esquema.caracter,
  linhaOnibus: Esquema.caracter,
  faixa: Esquema.caracter,
  quantidadeDias: Esquema.caracter,
  diasUtilizados: Esquema.caracter,
  quantidadePasses: Esquema.numero,
  valorUnitario: Esquema.numero,
  valorServidor: Esquema.numero,
  valorEntidade: Esquema.numero,
  valorOrganograma: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema);

//BUSCA DADOS
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteDespesasValeTransporte = Dados.rh.v1.despesasValeTransporte;
dadosDespesasValeTransporte = fonteDespesasValeTransporte.busca(campos: "quantidadeDias, quantidadePasses, valorUnitario, valorEntidade, valorServidor, linhaTrajeto(rota(id, linha, empresa(id, cnpj, razaoSocial, nomeFantasia)), faixa(descricao), id), valeTransporteDespesa(competencia, id, valorTotalServidor, valorTotalEntidade, matricula(id, numero, pessoa(cpf, nome, id))), id", parametros:["selecaoAvancada":selecaoAvancada])
imprimir "Total itens fonte: " + dadosDespesasValeTransporte.size()

//FILTROS DINAMICOS
dadosDespesasValeTransporte = dadosDespesasValeTransporte.findAll{i -> i.valeTransporteDespesa.competencia == competencia}
se(rota.size() > 0){
  dadosDespesasValeTransporte = dadosDespesasValeTransporte.findAll{i -> i.linhaTrajeto.rota.id.toInteger() in rota}
}

imprimir "Total itens fonte filtrado: " + dadosDespesasValeTransporte.size()

// organograma por matrícula, buscado uma vez por matrícula
organogramas = [:]

percorrer (dadosDespesasValeTransporte) { vale ->
  matriculaId = vale.valeTransporteDespesa.matricula.id
  se(!organogramas.containsKey(matriculaId)){
    organogramaDescricao = ""
    percorrer(fonteMatriculas.busca(criterio: "id = ${matriculaId}", campos: "id, organograma(descricao)")) { item ->
      organogramaDescricao = item.organograma?.descricao?:""
    }
    organogramas[matriculaId] = organogramaDescricao
  }

  se(ordenacao == "matricula"){
    ordem = vale.valeTransporteDespesa.matricula.numero.toString().padLeft(12, "0")
  } senao {
    ordem = vale.valeTransporteDespesa.matricula.pessoa.nome.toString()
  }

  empresa = vale.linhaTrajeto?.rota?.empresa
  empresaNome = empresa?.nomeFantasia ?: (empresa?.razaoSocial ?: "Empresa não informada")

  valorTotal = (vale.valorEntidade?:0) + (vale.valorServidor?:0)
  registro = [
    empresaCodigo: empresa?.id ? empresa.id.toString() : "",
    empresaNome: empresaNome,
    empresaCnpj: empresa?.cnpj ?: "",
    ordem: ordem,
    matricula: vale.valeTransporteDespesa.matricula.numero.toString(),
    nomeFuncionario: vale.valeTransporteDespesa.matricula.pessoa.nome,
    linhaOnibus: vale.linhaTrajeto.rota.linha,
    faixa: vale.linhaTrajeto.faixa?.descricao ?: "",
    quantidadeDias: vale.quantidadeDias.toString(),
    diasUtilizados: "${vale.quantidadeDias}/30",
    quantidadePasses: vale.quantidadePasses ?: 0,
    valorUnitario: Numeros.arredonda(vale.valorUnitario, 2),
    valorServidor: Numeros.arredonda(vale.valorServidor, 2),
    valorEntidade: Numeros.arredonda(valorTotal, 2),
    valorOrganograma: organogramas[matriculaId]
  ]

  fonte.inserirLinha(registro)
}

retornar fonte
// 2026-12-01
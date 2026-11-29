p_exercicio = parametros.p_exercicio.valor
p_mes = parametros.p_mes.valor
p_entidadeId = parametros.p_entidade.selecionado.valor

fonteDespesas = Dados.contabilidade.v1.loa.despesas;
dadosDespesas = fonteDespesas.busca(campos:"acao.id, programa.id", criterio:"loa.exercicio.ano = $p_exercicio and entidade.id = $p_entidadeId")

acoesLOA = dadosDespesas.collect{it.acao.id}.unique()
programasLOA = dadosDespesas.collect{it.programa.id}.unique()



/*fonteMBMD = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
camposMBMD = "acao(numero, id, camposAdicionais(padrao(dataAcao))), programa(numero, camposAdicionais(padrao(dataPrograma)), id),tipoRegistro"
criterioMBMD = "entidade.id = $p_entidadeId and exercicio.ano = $p_exercicio and mes = $p_mes"
dadosMBMD = fonteMBMD.busca(campos:camposMBMD, criterio:criterioMBMD)

acoesDespesaMov = dadosMBMD.collect{it.acao}.unique()
programasDespesaMov = dadosMBMD.collect{it.programa}.unique()

programasNaoLOA = programasDespesaMov.findAll{!(it.id in programasLOA)}
acoesNaoLOA = acoesDespesaMov.findAll{!(it.id in acoesLOA)}
*/

imprimir "Entidade: ${ parametros.p_entidade.selecionado.descricao}"
imprimir "Competência: ${"00$p_mes".direita(2)}/${"00$p_exercicio".direita(4)}"

dataInicial = Datas.data(p_exercicio,p_mes,1)
dataFinal = dataInicial + 1.mes - 1.dia
dataInicial = dataInicial.formatar('yyyy-MM-dd')
dataFinal = dataFinal.formatar('yyyy-MM-dd')

fonteCO = Dados.contabilidade.v1.creditosOrcamentarios;
camposCO = "despesa(acao(numero, id, camposAdicionais(padrao(dataAcao))), programa(numero, id, camposAdicionais(padrao(dataPrograma))))"
criterioCO = "despesa.entidade.id = $p_entidadeId and dataSancao >= $dataInicial and dataSancao <= $dataFinal"
dadosCO = fonteCO.busca(campos:camposCO, criterio:criterioCO)

programasDespesaCO = dadosCO.collect{it.despesa.programa}.unique()
acoesDespesaCO = dadosCO.collect{it.despesa.acao}.unique()

programasNaoLOA = programasDespesaCO.findAll{!(it.id in programasLOA)}
acoesNaoLOA = acoesDespesaCO.findAll{!(it.id in acoesLOA)}

//trazendo os programas, ações e suas datas, assim é possível saber quem tem quem não tem da data do campo adicional preenchida
imprimir "========================="
imprimir "||||||| PROGRAMAS |||||||"
imprimir "========================="
se(programasNaoLOA.size() == 0){
  imprimir "sem programas fora da LOA"
}

percorrer(programasNaoLOA.sort{it.numero}){ pnl ->
  imprimir "programa: $pnl.numero => ${pnl.camposAdicionais?.padrao?.dataPrograma?.formatar('dd/MM/yyyy')?:"Não informado"}"
}

imprimir "========================"
imprimir "||||||||| AÇÕES |||||||||"
imprimir "========================"
se(acoesNaoLOA.size() == 0){
  imprimir "sem ações fora da LOA"
}

percorrer(acoesNaoLOA.sort{it.numero}){ anl ->
  imprimir "acao: $anl.numero => ${anl.camposAdicionais?.padrao?.dataAcao?.formatar('dd/MM/yyyy')?:"Não informado"}"
}
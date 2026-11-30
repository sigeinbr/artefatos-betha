estruturaBaseGov = importar("arquivos_atuariais_basegov_estrutura_2024");
competenciaInicialParam = parametros.competenciaInicial.valor
competenciaFinalParam = parametros.competenciaFinal.valor
tipoProcessamentoParam = parametros.tipoProcessamento.selecionados
subTipoProcessamentoParam = parametros.subTipoProcessamento.selecionados
selecaoAvancadaParam = parametros.selecaoAvancada.selecionado
matriculasParam = parametros.matriculas?.selecionados?:[]
arquivosParam = parametros.arquivos.selecionados


//OUTROS
populacaoCoberta = parametros.populacaoCoberta.selecionado.valor
tipoFundo = parametros.tipoFundo.selecionado.valor
composicaoMassa = parametros.composicaoMassa.selecionado.valor

se(selecaoAvancadaParam != null){
  selecaoAvancadaParam = "id in (${(""+selecaoAvancadaParam).substituir("[","").substituir("]","")})"
}senao{
  selecaoAvancadaParam = ""
}

matriculasIds = []
se(matriculasParam.size() > 0){
  percorrer(matriculasParam){ m ->
    matriculasIds << Numeros.numero(""+m)
  }
}senao{
  matriculasIds = nulo
}

tipoProcessamento = []
percorrer(tipoProcessamentoParam){ p ->
  tipoProcessamento << p.valor
}
subTipoProcessamento = []
percorrer(subTipoProcessamentoParam){ p ->
  subTipoProcessamento << p.valor
}

arquivos = []
se(arquivosParam.size() > 0){
  percorrer(arquivosParam){
    arquivos << item.toString()
  }
}

//DATA INICIAL
ano = Numeros.numero((""+competenciaInicialParam).esquerda(4))
mes = Numeros.numero((""+competenciaInicialParam).direita(2))
dataInicialDate = Datas.data(ano, mes,1)
//DATAFINAL
ano = Numeros.numero((""+competenciaFinalParam).esquerda(4))
mes = Numeros.numero((""+competenciaFinalParam).direita(2))
dataFinalDate = Datas.data(ano, mes,1)
//ULTIMO DIA
ultimoDia = dataFinalDate + 1.mes - 1.dia

param = [
  tipoFundo: tipoFundo,
  populacaoCoberta: populacaoCoberta,
  composicaoMassa: composicaoMassa,
  competenciaInicial: competenciaInicialParam, 
  competenciaFinal: competenciaFinalParam, 
  tipoProcessamento: tipoProcessamento,
  subTipoProcessamento: subTipoProcessamento, 
  matriculasIds: matriculasIds, 
  selecaoAvancada: selecaoAvancadaParam,
  arquivos: arquivos,
  dataInicialDate: dataInicialDate,
  dataFinalDate: dataFinalDate,
  ultimoDia: ultimoDia
]

se("SERVIDORES" in arquivos){
  imprimir "Arquivo servidores."
  //tipoFundo, populacaoCoberta, composicaoMassa, competencia, tipoProcessamento, subTipoProcessamento, matriculasId, selecaoAvancada -> 
  estruturaBaseGov.getServidores(param);
  imprimir "Final Arquivo servidores."
}

se("APOSENTADOS" in arquivos){
  imprimir "Arquivo aposentados."
  //tipoFundo, populacaoCoberta, composicaoMassa, competencia, tipoProcessamento, subTipoProcessamento, matriculasId, selecaoAvancada -> 
  estruturaBaseGov.getAposentados(param);
  imprimir "Final Arquivo aposentados."
}

se("PENSIONISTAS" in arquivos){
  imprimir "Arquivo pensionistas."
  //tipoFundo, populacaoCoberta, composicaoMassa, competencia, tipoProcessamento, subTipoProcessamento, matriculasId, selecaoAvancada -> 
  estruturaBaseGov.getPensionistas(param);
  imprimir "Final Arquivo pensionistas."
  
}
se("DEPENDENTES" in arquivos){
  imprimir "Arquivo dependentes."
  estruturaBaseGov.getDependentes(param);
  imprimir "Final Arquivo dependentes."
  
}

se("SERVIDORES_BAIXAS" in arquivos){
  imprimir "Arquivo servidores baixas."
  estruturaBaseGov.getServidoresBaixas(param);
  imprimir "Final Arquivo aposentados baixas."
}

se("APOSENTADOS_BAIXAS" in arquivos){
  imprimir "Arquivo aposentados baixas."
  estruturaBaseGov.getAposentadosBaixas(param);
  imprimir "Final Arquivo aposentados baixas."
}
se("PENSIONISTAS_BAIXAS" in arquivos){
  imprimir "Arquivo pensionistas baixas."
  estruturaBaseGov.getPensionistasBaixas(param);
  imprimir "Final Arquivo pensionistas baixas."
}
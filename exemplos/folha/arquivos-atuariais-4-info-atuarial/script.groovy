estrutura = importar("arquivos_fourinfo_estrutura_2023");
competenciaInicialParam = parametros.competenciaInicial.valor
exoneradosDataParam = parametros.exoneradosData.valor
competenciaFinalParam = parametros.competenciaFinal.valor
tipoProcessamentoParam = parametros.tipoProcessamento.selecionados
subTipoProcessamentoParam = parametros.subTipoProcessamento.selecionados
selecaoAvancadaParam = parametros.selecaoAvancada.selecionado
matriculasParam = parametros.matriculas?.selecionados?:[]
arquivosParam = parametros.arquivos.selecionados
formato = parametros.formato.selecionado.valor
informarCodigoMatricula = parametros.informarCodigoMatricula.selecionado.valor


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
  competenciaInicial: competenciaInicialParam, 
  competenciaFinal: competenciaFinalParam, 
  tipoProcessamento: tipoProcessamento,
  subTipoProcessamento: subTipoProcessamento, 
  matriculasIds: matriculasIds, 
  selecaoAvancada: selecaoAvancadaParam,
  arquivos: arquivos,
  dataInicialDate: dataInicialDate,
  dataFinalDate: dataFinalDate,
  ultimoDia: ultimoDia,
  formato: formato,
  exoneradosDataParam: exoneradosDataParam,
  informarCodigoMatricula: informarCodigoMatricula.toBoolean()
]
imprimir "PARAM ENVIADO: $param"
se("CONTRIBUICOES" in arquivos){
  imprimir "Arquivo contribuicoes."
  estrutura.getContribuicoes(param);
  imprimir "Final Arquivo contribuicoes."
}

se("SEGURADOS" in arquivos ){
  imprimir "Arquivo segrurados."
  estrutura.getSegurados(param);
  imprimir "Final Arquivo segurados."
}

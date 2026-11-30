pFuncionario  = parametros.funcionario?.selecionado?.valor
pCompetencia1 = parametros.competencia1?.valor?.formatar("yyyy-MM-dd")
pCompetencia2 = parametros.competencia2?.valor?.formatar("yyyy-MM-dd")
selecoesAvancadas = parametros?.selecoesAvancadas?.selecionados ?: nulo

esquema = [
  funcionario		: Esquema.caracter,  
  codigo			: Esquema.caracter,
  admissao			: Esquema.caracter,
  substituido		: Esquema.caracter,
  titular           : Esquema.caracter,
  dataini			: Esquema.caracter,
  datafim			: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

//Valida parâmetros de competência
if((!pCompetencia1 && pCompetencia2) || (pCompetencia1 && !pCompetencia2)){
suspender "Quando preenchido uma competência, ambos os parâmetros devem ser informados"
}

dados = []
filtros = []

if (selecoesAvancadas) {
  selecao = "id in (${selecoesAvancadas.join()})"
} else {
  selecao = ""
}

if (pFuncionario) {
  filtros << "titular.id = $pFuncionario"
} 
if (pCompetencia1 && pCompetencia2) {
  filtros << "(dataInicio >= $pCompetencia1 and dataFim <= $pCompetencia2 or (dataInicio <= $pCompetencia2 and (dataFim >= $pCompetencia1 and dataFim <= $pCompetencia2)))"
}

criterioFiltro = filtros.join(" and ")

imprimir "criterio: " + criterioFiltro
imprimir "selecao avançada: " + selecao

dadosSubstituicao = Dados.rh.v1.matriculaSubstituicao.busca(campos: "titular(id), substitutos(id), dataInicio, dataFim", criterio: criterioFiltro, parametros:["selecaoAvancada":selecao])
dadosSubstituicao.each { item ->
  
  dadosTitular  = Dados.pessoal.v2.matriculas.busca(campos: "pessoa(nome), codigoMatricula(numero, contrato)", criterio: "id = ${item.titular.id}")
  dadosTitular.each{ dt ->
    Substituido = dt.pessoa.nome
    idTitular   = dt.codigoMatricula.numero + " / " + (dt.codigoMatricula.contrato ?: "0")
  }
  
  dadosSubstituto = Dados.pessoal.v2.matriculas.busca(campos: "pessoa(nome), dataInicioContrato, codigoMatricula(numero, contrato)", criterio: "id = ${item.substitutos.id?.join(',')}")
  dadosSubstituto.each{ ds ->
    Funcionario = ds.pessoa.nome
    Admissao    = ds.dataInicioContrato
    idSub 		= ds.codigoMatricula.numero + " / " + (ds.codigoMatricula.contrato ?: "0")
  }
  
  fonte.inserirLinha(
    funcionario		: Funcionario,  
    codigo			: idSub,
    admissao		: Admissao?.format("dd/MM/yyyy"),
    substituido		: Substituido,
    titular         : idTitular,
    dataini			: item.dataInicio?.format("dd/MM/yyyy"),
    datafim			: item.dataFim?.format("dd/MM/yyyy")
  )
}


imprimir dados

return fonte
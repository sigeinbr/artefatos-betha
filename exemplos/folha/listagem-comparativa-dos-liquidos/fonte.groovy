// Componentes Utilizados
_ = importar("utilitarios_folha")
UtilParam = importar("utilitario_parametro")
DadoSalFamMat = importar('sefip_arquivo_dez')

//Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  matricula: Esquema.caracter,
  codigoMatricula:  Esquema.caracter,
  contratoMatricula: Esquema.caracter,
  competenciaFolha1: Esquema.caracter,
  valorLiquido: Esquema.numero,
  competenciaFolhaComp : Esquema.caracter,
  valorLiquidoComp : Esquema.numero,
  diferenca : Esquema.numero
]

// -------------------------- Parâmetro Diferença -----------------------
dif = parametros.diferenca.selecionado.valor

// -------------------------- Fontes de Dados Utilizadas ----------------------

fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes

// -------------------------- Parâmetro competência -----------------------
/*
competencia1 = parametros.competencia1.valor
competencia = UtilParam.retornaInicioFimMes(competencia1)

competenciaInicio = competencia.inicio

//imprimir "competencia1"
//imprimir competenciaInicio.getClass()

competencia2 = parametros.competencia2.valor

competencia2 = parametros.competencia2.valor
competenciaComp = UtilParam.retornaInicioFimMes(competencia2)

competenciaFim = competenciaComp.inicio
*/
competenciaInicio = parametros.competencia1.valor.toString()

competenciaFim = parametros.competencia2.valor.toString()
// -------------------------- Parâmetro de Matrículas -----------------------
contadorMatricula = 0
pMatricula = ''
percorrer(parametros.matriculaSelecao.selecionados) {
  contadorMatricula++
    }
se(contadorMatricula > 0) {
  selecaoId = ("" + parametros.matriculaSelecao.selecionados).substituir("[", "").substituir("]", "")
  pMatricula = "and matricula.id in ($selecaoId)"
} senao {
  pMatricula = ''
}
// -------------------------- Parâmetro Seleção Avançada ----------------------

contador = 0
percorrer(parametros.selecaoAvancada.selecionados) {
  contador++
    }
se(contador > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
}senao {
  filtroSelecaoAvancada = ''
}

// -------------------------- Parâmetro de Processamentos ---------------------

processamentosSelecao = []
percorrer(parametros.processamentos.selecionados) {
  processamentosSelecao << item.valor
}

// -------------------------- Parâmetro de Sub-Processamentos -----------------


subTipoProcessamentoSelecao = []
percorrer(parametros.subTipoProcessamento.selecionados) {
  subTipoProcessamentoSelecao << item.valor
}

// -------------------------- Parâmetro de Quebra ---------------------- 
quebra = parametros.quebra.selecionado.toString()

// Ordenação
ordenacaoPadrao = "matricula.pessoa.nome asc"
if (quebra == "organogramaNivel3") {
  ordenacao = "matricula.organograma.numero asc, " + ordenacaoPadrao
} else {
  ordenacao = ordenacaoPadrao
}


// --------------------------Definições -------------------------------

def valorLiquidoComp = 0
def competenciaFolhaComp = competenciaFim



// --------------------------- Critério --------------------------------
/*criterioFolha = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('competencia').igual(competenciaInicio.formatar('yyyy-MM'))
.e('tipoProcessamento').contidoEm(processamentosSelecao)
.e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)
*/
def criterioFolha = "competencia = '" + competenciaInicio + "' and tipoProcessamento in ('" + processamentosSelecao.join("','") + "') and subTipoProcessamento in ('" + subTipoProcessamentoSelecao.join("','") + "') $pMatricula"

//imprimir "criterioFolha: " + criterioFolha

dadosFolha.busca(campos: "matricula(id, pessoa(nome), codigoMatricula(numero, contrato)), competencia, valorLiquido", criterio: criterioFolha, parametros: [selecaoAvancada: filtroSelecaoAvancada]/*ordenacao: ordenacao*/).each { folhas ->
  matriculaId = folhas.matricula.id
  matricula = folhas.matricula.pessoa.nome
  codigoMatricula = folhas.codigoMatricula.numero
  contratoMatricula = folhas.codigoMatricula.contrato
  competenciaFolha1 = folhas.competencia
  valorLiquido = folhas.valorLiquido
  
  //percorrer de comparação
  /*criterioFolhaComp = Criterio.onde('matricula.id').igual(matriculaId)
.e('competencia').igual(competenciaFim.formatar('yyyy-MM'))
.e('tipoProcessamento').contidoEm(processamentosSelecao)
.e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)
*/
  def criterioFolhaComp= "matricula.id = $matriculaId and competencia = '" + competenciaFim + "' and tipoProcessamento in ('" + processamentosSelecao.join("','") + "') and subTipoProcessamento in ('" + subTipoProcessamentoSelecao.join("','") + "')"
  
  //imprimir "criterioFolhaComp: " + criterioFolhaComp
  
  dadosFolha.busca(campos: "competencia, valorLiquido", criterio: criterioFolhaComp).each { folhasComp ->
    competenciaFolhaComp = folhasComp.competencia
    valorLiquidoComp = folhasComp.valorLiquido
  }
  /**
imprimir "matricula" + matricula
imprimir "codigoMatricula" + codigoMatricula
imprimir "contratoMatricula" + contratoMatricula
imprimir "competenciaFolha1" + competenciaFolha1
imprimir "valorLiquido" + valorLiquido
imprimir "competenciaFolhaComp" + competenciaFolhaComp
imprimir "valorLiquidoComp" + valorLiquidoComp
imprimir "-- // -- " 
imprimir competenciaFolha1.getClass()
*/
  if (dif == "sim") {
    
    if(valorLiquido != valorLiquidoComp) {
      fonte.inserirLinha(
        matricula: matricula,
        codigoMatricula: codigoMatricula,
        contratoMatricula: contratoMatricula,
        competenciaFolha1: '' + competenciaFolha1.toString(),
        competenciaFolhaComp: competenciaFolhaComp.toString(),
        valorLiquido: valorLiquido,
        valorLiquidoComp: valorLiquidoComp,
        diferenca : valorLiquidoComp - valorLiquido
      )
      imprimir "diferença selecionado sim"
    }
  }
  if (dif == "nao"){
    fonte.inserirLinha(
      matricula: matricula,
      codigoMatricula: codigoMatricula,
      contratoMatricula: contratoMatricula,
      competenciaFolha1: '' + competenciaFolha1.toString(),
      competenciaFolhaComp: competenciaFolhaComp.toString(),
      valorLiquido: valorLiquido,
      valorLiquidoComp: valorLiquidoComp,
      diferenca : valorLiquidoComp - valorLiquido
    )
    imprimir "diferença selecionado não"
  }
  
}
imprimir "SAI"

retornar fonte
utilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula')

esquema = [
  quebraCampo: Esquema.caracter,
  descricaoQuebra: Esquema.caracter,
  numeroMatricula: Esquema.caracter,
  nome: Esquema.caracter,
  cargo: Esquema.caracter,
  dataAdmissao: Esquema.caracter,
  dataDemissao: Esquema.caracter,
  motivoRescisao: Esquema.caracter,
  salario: Esquema.numero,
  lotacaoFisica: Esquema.caracter,
  situacao: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

pCompetencia = parametros.pCompetencia.valor
pEmissao = parametros.pEmissao.selecionado?.valor
pQuebra = parametros.pQuebra.selecionado?.valor
pSelecaoAvancada = parametros.pSelecaoAvancada.selecionados
pGruposFuncionais = parametros.pGruposFuncionais.selecionados
pCargos = parametros.pCargos.selecionados?.valor.collect { it.toLong() }

competenciaData = utilParam.retornaInicioFimMes(pCompetencia)

pDataInicial = competenciaData.inicio.format('yyyy-MM-dd')
pDataFinal = competenciaData.fim.format('yyyy-MM-dd')
competenciaLocalDate = competenciaData.fim?.format("yyyy-MM-dd'T'00:00:00.000")


addAdmitidos = false
addDemitidos = false

criterioMatricula = ""
if (pEmissao == "ADMITIDOS") {
  addAdmitidos = true
  criterioMatricula = "dataInicioContrato >= ${pDataInicial} and dataInicioContrato <= ${pDataFinal}"
} else if (pEmissao == "DEMITIDOS") {
  criterioMatricula = "rescisao.data >= ${pDataInicial} and rescisao.data <= ${pDataFinal}"
  addDemitidos = true
} else {
  criterioMatricula = "((dataInicioContrato >= ${pDataInicial} and dataInicioContrato <= ${pDataFinal}) or (rescisao.data >= ${pDataInicial} and rescisao.data <= ${pDataFinal}))"
  addAdmitidos = true
  addDemitidos = true
}

if (pGruposFuncionais) {
  criterioMatricula += " and grupoFuncional.id in (${pGruposFuncionais.join(',')})"
}


filtroSelecaoAvancada = ''
if (pSelecaoAvancada) {
  filtroSelecaoAvancada = "id in (${pSelecaoAvancada.join(',')})"
}


fonteMatriculas = Dados.pessoal.v2.matriculas;
camposMatricula = "id, rendimentoMensal, dataInicioContrato, codigoMatricula(numero, contrato), pessoa(nome), rescisao(data, motivoRescisao(classificacao)), funcionario(cargo(descricao), vinculoEmpregaticio(descricao)), grupoFuncional(descricao), organograma(id, numero, descricao)"

dadosMatricula = fonteMatriculas.busca(camposMatricula, criterio: criterioMatricula, parametros: [selecaoAvancada: filtroSelecaoAvancada]).collect { it }

listIdsMatriculas = dadosMatricula.id

camposHistorico = "id, origem(id), rendimentoMensal, funcionario(cargo(id, descricao), vinculoEmpregaticio(descricao)), grupoFuncional(descricao), organograma(id, numero, descricao, configuracao(id))"
mapMatriculasHistoricas = histMatricula.getMapHistoricos(listIdsMatriculas, competenciaLocalDate, camposHistorico)


registro = []
listaAdmitidos = []
listaDemitidos = []
dadosMatricula.each { itemMatriculas ->
  //imprimir itemMatriculas
  
  if (mapMatriculasHistoricas && mapMatriculasHistoricas[itemMatriculas.id]) {
    matricula = mapMatriculasHistoricas[itemMatriculas.id]
  } else {
    matricula = itemMatriculas
  }
  
  if (pCargos && !(pCargos.contains(matricula.funcionario.cargo.id))) { //Não é possivel filtrar pela fonte por conta dos dados históricos
    return
  }
  
  lotacaoFisica = ""
  fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", campos: "id, lotacaoFisica(numero, descricao)", parametros: ["matriculaId": itemMatriculas.id]).each { itemLotacao ->
    lotacaoFisica = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
  }
  
  quebra = getQuebra(matricula)
  
  dataAdmissao = itemMatriculas.dataInicioContrato
  dataDemissao = itemMatriculas.rescisao.data
  
  foiAdmitido = verificaData(dataAdmissao)
  foiDemitido = verificaData(dataDemissao)
  
  
  dado = [
    quebraCampo: quebra.quebraCampo,
    descricaoQuebra: quebra.descricaoQuebra,
    numeroMatricula: itemMatriculas.codigoMatricula.numero + "/" + itemMatriculas.codigoMatricula.contrato,
    nome: itemMatriculas.pessoa.nome,
    cargo: matricula.funcionario.cargo.descricao,
    dataAdmissao: dataAdmissao.format('dd/MM/yyyy'),
    dataDemissao: dataDemissao.format('dd/MM/yyyy'),
    dataAdmissaoSort: dataAdmissao,
    dataDemissaoSort: dataDemissao,
    motivoRescisao: getDescricao(itemMatriculas.rescisao?.motivoRescisao?.$classificacao),
    salario: matricula.rendimentoMensal,
    lotacaoFisica: lotacaoFisica,
    situacao: ""
  ]
  //imprimir dado

  if (foiAdmitido && addAdmitidos) {
    dado.situacao = "Admitido"
    listaAdmitidos << dado.clone()
  }
  if (foiDemitido && addDemitidos) {
    dado.situacao = "Demitido"
    listaDemitidos << dado
  }
  
  //imprimir "foiAdmitido: " + foiAdmitido
  //imprimir "foiDemitido: " + foiDemitido
}


listaAdmitidos = listaAdmitidos.sort { a, b -> a.dataAdmissaoSort <=> b.dataAdmissaoSort ?: a.numeroMatricula <=> b.numeroMatricula }
listaDemitidos = listaDemitidos.sort { a, b -> a.dataDemissaoSort <=> b.dataDemissaoSort ?: a.numeroMatricula <=> b.numeroMatricula }

registro.addAll(listaAdmitidos)
registro.addAll(listaDemitidos)

registro = registro.sort { a, b -> a.quebraCampo <=> b.quebraCampo }

registro.each {
  fonte.inserirLinha(it)
}

def getDescricao(obj) {
  
  if (obj) {
    return obj.descricao
  } else {
    return ""
  }
}

def verificaData(data) {
  if (data.ano != 1800 && data >= competenciaData.inicio && data <= competenciaData.fim) {
    return true
  }
  return false
}

def getQuebra(mat) {
  quebraCampoAux = ""
  descricaoQuebraAux = ""
  if (pQuebra) {
    if (pQuebra == 'GRUPO_FUNCIONAL') {
      quebraCampoAux = mat.grupoFuncional.descricao
      descricaoQuebraAux = "Grupo funcional"
      
    } else if (pQuebra == 'ORGANOGRAMA') {
      if (mat.organograma.id) {
        numeroOrganogramaFormatado = utilParam.criarMascara(mat.organograma.numero, mat.organograma.configuracao.id)
        quebraCampoAux = numeroOrganogramaFormatado + " - " + mat.organograma.descricao
      }
      descricaoQuebraAux = "Estrutura organizacional"
      
    } else if (pQuebra == 'VINCULO_EMPREGATICIO') {
      quebraCampoAux = mat.funcionario.vinculoEmpregaticio.descricao
      descricaoQuebraAux = "Vinculo Empregatício"
      
    } else if (pQuebra == 'LOTACAO_FISICA') {
      quebraCampoAux = lotacaoFisica
      descricaoQuebraAux = "Lotação Física Principal"
      
    } else if (pQuebra == 'CARGO') {
      quebraCampoAux = mat.funcionario.cargo.descricao
      descricaoQuebraAux = "Cargo"
      
    } else if (pQuebra == 'SECRETARIA') {
      dadosSecretaria = utilParam.getDescricaoOrganograma(mat.organograma.id, true, 0)
      quebraCampoAux = dadosSecretaria.secretariaDescricao?.substring(11)
      descricaoQuebraAux = "Secretaria"
    }
  }
  return [
    quebraCampo: quebraCampoAux,
    descricaoQuebra: descricaoQuebraAux
  ]
}


retornar fonte
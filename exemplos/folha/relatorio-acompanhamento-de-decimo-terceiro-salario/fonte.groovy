utilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula')

esquema = [
  quebraCampo: Esquema.caracter,
  descricaoQuebra: Esquema.caracter,
  matriculaId: Esquema.inteiro,
  matricula: Esquema.caracter,
  nome: Esquema.caracter,
  tipo: Esquema.caracter,
  situacao: Esquema.caracter,
  periodo: Esquema.caracter,
  organograma: Esquema.caracter,
  cargo: Esquema.caracter,
  vinculoEmpregaticio: Esquema.caracter,
  idMovimento: Esquema.caracter,
  motivoMovimento: Esquema.caracter,
  consideraAvosPerdidos: Esquema.caracter,
  competenciaMovimento: Esquema.caracter,
  valorMovimento: Esquema.numero,
]

fonte = Dados.dinamico.v2.novo(esquema)

fontePeriodoAquisitivo = Dados.folha.v2.periodoAquisitivo
fonteMatriculas = Dados.pessoal.v2.matriculas
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

pExercicio = parametros.pExercicio.valor
pSituacao = parametros.pSituacao.selecionados
pMatriculas = parametros.pMatriculas.selecionados
pSelecaoAvancada = parametros.pSelecaoAvancada.selecionados
pQuebra = parametros.pQuebra.selecionado?.valor

dataFinalAno = "${pExercicio}-12-31T23:59:59"


criterioPeriodoAquisitivo = "anoExercicio = ${pExercicio}"

if (pSituacao) {
  criterioPeriodoAquisitivo += " and situacao in ('${pSituacao.join("','")}')"
}

criterioMatricula = "tipo not in ('AUTONOMO')"

if (pMatriculas) {
  criterioMatricula += " and id in (${pMatriculas.join(',')})"
}

filtroSelecaoAvancada = ''
if (pSelecaoAvancada) {
  filtroSelecaoAvancada = "id in (${pSelecaoAvancada.join(',')})"
}

param = [selecaoAvancada: filtroSelecaoAvancada]

if (filtroSelecaoAvancada) {
  param << [vigenciaHistoricaSelecao: dataFinalAno]
}

/*def pessoaFisica(matIdFuncPessoaFisica) {
  criterioFiltroFuncionario = Criterio.onde('id').igual(matIdFuncPessoaFisica)
  camposPessoaFisica = "numeroPisPasep, id, nome, nomeSocial, dataNascimento, nacionalidade, estadoCivil, sexo, numeroRgIdentidade, dataEmissaoRg, orgaoEmissorRg, numeroTituloEleitor, zonaTituloEleitor, secaoTituloEleitor, numeroCarteiraTrabalho, serieCarteiraTrabalho, cpf, numeroCnh, categoriaCnh, numeroCertificadoReservista, estatura, peso, naturalidade, estadoNaturalidade,ufNaturalidade, paisNascimento,nacionalidade, raca, corOlhos, dataEmissaoPisPasep, ufRg"
  pessoaFisica.busca(campos: camposPessoaFisica, criterio: criterioFiltroFuncionario).each() { pessoaFisica ->
    nomeSocial = pessoaFisica.nomeSocial
  }
}*/



dadosMatriculas = fonteMatriculas.busca(criterio: criterioMatricula, campos: "id, tipo, codigoMatricula(numero, contrato), pessoa(id, nome), funcionario(dataBase), pensionista(recebeDecimoTerceiro), aposentado(recebeDecimoTerceiro)", parametros: param).collect { it }

listIdsMatriculas = dadosMatriculas.id

camposHistorico = "id, origem(id), tipo, pessoa(id, nome), codigoMatricula(numero, contrato), organograma(id, descricao), funcionario(cargo(descricao), vinculoEmpregaticio(descricao)), grupoFuncional(descricao)"
mapMatriculasHistoricas = histMatricula.getMapHistoricos(listIdsMatriculas, dataFinalAno, camposHistorico)
registro = []
dadosMatriculas.each { itemMatriculas ->
  dadosPeriodoAquisitivo = fontePeriodoAquisitivo.buscaPeriodoDecimoTerceiro(criterio: criterioPeriodoAquisitivo, parametros:["matriculaId":itemMatriculas.id]).each { itemPeriodo ->
    //imprimir itemPeriodo
    
    movimentacoes = itemPeriodo.movimentacoes
    matricula = mapMatriculasHistoricas[itemMatriculas.id]
    
    nomeSocial = getNomeSocial(itemMatriculas.pessoa.id)
    
    quebraCampo = ""
    descricaoQuebra = ""
    if (pQuebra) {
      getQuebra()
    }

    if (movimentacoes) {
      movimentacoes.each { itemMovimentacao ->
        registro << [
          quebraCampo: quebraCampo,
          descricaoQuebra: descricaoQuebra,
          matriculaId: itemMatriculas.id,
          matricula: matricula.codigoMatricula.numero + "/" + matricula.codigoMatricula.contrato,
          nome: nomeSocial ?: matricula.pessoa.nome,
          tipo: matricula.$tipo?.descricao?:"",
          situacao: getSituacao(itemPeriodo.situacao),
          periodo: formataPeriodo(itemPeriodo.dataInicial, itemPeriodo.dataFinal),
          organograma: matricula.organograma.descricao,
          cargo: matricula.funcionario.cargo.descricao,
          vinculoEmpregaticio: matricula.funcionario.vinculoEmpregaticio.descricao,
          idMovimento: itemMovimentacao.id,
          motivoMovimento: itemMovimentacao.$motivo.descricao,
          consideraAvosPerdidos:itemMovimentacao.consideraAvosPerdidos? "Sim" : "Não",
          competenciaMovimento: formataCompetencia(itemMovimentacao.competencia),
          valorMovimento: itemMovimentacao.valor
        ]
      }
    } else {
      registro << [
        quebraCampo: quebraCampo,
        descricaoQuebra: descricaoQuebra,
        matriculaId: itemMatriculas.id,
        matricula: matricula.codigoMatricula.numero + "/" + matricula.codigoMatricula.contrato,
        nomeSocial: getNomeSocial(matricula.pessoa.id),
        nome: nomeSocial ?: matricula.pessoa.nome,
        tipo: matricula.$tipo?.descricao?:"",
        situacao: getSituacao(itemPeriodo.situacao),
        periodo: formataPeriodo(itemPeriodo.dataInicial, itemPeriodo.dataFinal),
        organograma: matricula.organograma.descricao,
        cargo: matricula.funcionario.cargo.descricao,
        vinculoEmpregaticio: matricula.funcionario.vinculoEmpregaticio.descricao,
        idMovimento: null,
        motivoMovimento: null,
        consideraAvosPerdidos: null,
        competenciaMovimento: null,
        valorMovimento: null
      ]
    }
  }
}
//imprimir registro
registro = registro.sort { a, b -> a.quebraCampo <=> b.quebraCampo ?: a.situacao <=> b.situacao ?: a.nome <=> b.nome }

registro.each {
  //imprimir it
  fonte.inserirLinha(it)
}

def getQuebra() {
  if (pQuebra == 'GRUPO_FUNCIONAL') {
    quebraCampo = matricula.grupoFuncional.descricao
    descricaoQuebra = "Grupo funcional"
    
  } else if (pQuebra == 'ORGANOGRAMA') {
    quebraCampo = matricula.organograma.descricao
    descricaoQuebra = "Estrutura organizacional"
    
  } else if (pQuebra == 'VINCULO_EMPREGATICIO') {
    quebraCampo = matricula.funcionario.vinculoEmpregaticio.descricao
    descricaoQuebra = "Vinculo Empregatício"
    
  } else if (pQuebra == 'LOTACAO_FISICA') {
    fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros: ["matriculaId": matricula.id]).each { itemLotacao ->
      quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
      quebraCodigo = itemLotacao.lotacaoFisica.numero
    }
    descricaoQuebra = "Lotação Física Principal"
    
  } else if (pQuebra == 'CARGO') {
    quebraCampo = matricula.funcionario.cargo.descricao
    descricaoQuebra = "Cargo"
    
  } else if (pQuebra == 'SECRETARIA') {
    dadosSecretaria = utilParam.getDescricaoOrganograma(matricula.organograma.id, true, 0)
    secretaria = dadosSecretaria.secretariaDescricao
    secretariaNumero = dadosSecretaria.secretariaNumero
    quebraCampo = secretaria.substring(11)
    descricaoQuebra = "Secretaria"
  }
}


def getSituacao(situacao) {
  def mapSituacao = [
    "ATRASADO": "Atrasado",
    "EM_ANDAMENTO": "Em débito",
    "PERDA_DIREITO": "Perda de direito",
    "QUITADO": "Quitado",
    "QUITADO_PARCIALMENTE": "Quitado parcialmente",
    "ANULADO": "Anulado"	
  ]
  return mapSituacao[situacao]
}

def formataPeriodo(dataInicial, dataFinal) {
  return "${dataInicial.format('dd/MM/yyyy')} até ${dataFinal.format('dd/MM/yyyy')}"
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

def formataCompetencia(pComp) {
  if (pComp) {
    pComp = pComp.toString()
    return "${pComp[5..6]}/${pComp[0..3]}"
  }
  return ""
}


retornar fonte
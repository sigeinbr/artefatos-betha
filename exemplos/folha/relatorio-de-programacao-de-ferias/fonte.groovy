utilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula')

esquema = [
  nome: Esquema.caracter,
  cargo: Esquema.caracter,
  secretaria: Esquema.caracter,
  periodoGozo: Esquema.caracter,
  dataPagamento: Esquema.caracter,
  dataAgendamento: Esquema.caracter,
  situacao: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteProgramacaoFerias = Dados.folha.v2.programacaoFerias;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

pPeriodoGozoInicial = parametros.pPeriodoGozoInicial.valor
pPeriodoGozoFinal = parametros.pPeriodoGozoFinal.valor
pDataPagamentoInicial = parametros.pDataPagamentoInicial.valor?.format("yyyy-MM-dd")
pDataPagamentoFinal = parametros.pDataPagamentoFinal.valor?.format("yyyy-MM-dd")
pDataAgendamentoInicial = parametros.pDataAgendamentoInicial.valor?.format("yyyy-MM-dd")
pDataAgendamentoFinal = parametros.pDataAgendamentoFinal.valor?.format("yyyy-MM-dd")
pVinculoFolhas = parametros.pVinculoFolhas.selecionado?.valor
pSituacao = parametros.pSituacao.selecionados?.valor
pOrdem = parametros.pOrdem.selecionado?.valor

competenciaLocalDate = pPeriodoGozoFinal?.format("yyyy-MM-dd'T'23:59:59.000")

criterio = ""

if (pVinculoFolhas) {
  criterio += "folhaFeriasExcluida = $pVinculoFolhas"
}

if (pDataPagamentoInicial) {
  verificaCriterio()
  criterio += "dataPagamento >= $pDataPagamentoInicial"
}

if (pDataPagamentoFinal) {
  verificaCriterio()
  criterio += "dataPagamento <= $pDataPagamentoFinal"
}

if (pDataAgendamentoInicial) {
  verificaCriterio()
  criterio += "dataAgendamento >= $pDataAgendamentoInicial"
}

if (pDataAgendamentoFinal) {
  verificaCriterio()
  criterio += "dataAgendamento <= $pDataAgendamentoFinal"
}

dadosProgramacaoFerias = fonteProgramacaoFerias.busca(valorPadrao: false, criterio: criterio, campos: "matricula(id), dataAgendamento, dataPagamento, dataInicialGozo, dataFinalGozo, diasGozo, situacao, mensagens(tipo, mensagem), folhaFeriasExcluida")

if (pSituacao) {
  dadosProgramacaoFerias = dadosProgramacaoFerias.findAll { it.dataInicialGozo >= pPeriodoGozoInicial && it.dataFinalGozo <= pPeriodoGozoFinal && it.situacao in pSituacao }
} else {
  dadosProgramacaoFerias = dadosProgramacaoFerias.findAll { it.dataInicialGozo >= pPeriodoGozoInicial && it.dataFinalGozo <= pPeriodoGozoFinal }
}

listIdsMatriculas = dadosProgramacaoFerias.matricula.id.unique()
imprimir "listIdsMatriculas: " + listIdsMatriculas

camposMatricula = "id, origem(id), pessoa(id, nome), funcionario(cargo(descricao)), organograma(id)"
mapMatriculasHistoricas = histMatricula.getMapHistoricos(listIdsMatriculas, competenciaLocalDate, camposMatricula)

imprimir mapMatriculasHistoricas


registro = []

percorrer (dadosProgramacaoFerias) { item ->
  //imprimir item
  
  matricula = mapMatriculasHistoricas[item.matricula.id]
  
  secretaria = utilParam.getDescricaoOrganograma(matricula.organograma.id, true, 0)?.secretariaDescricao?.replace("Secretaria: ", "")
  
  periodoGozo = getPeriodo(item.dataInicialGozo, item.dataFinalGozo)
    
  registro << [
    nomeSocial: getNomeSocial(matricula.pessoa.id),
    nome: nomeSocial.toUpperCase() ?: matricula.pessoa.nome.toUpperCase(),
    cargo: matricula.funcionario.cargo.descricao,
    secretaria: secretaria,
    periodoGozo: periodoGozo,
    dataInicioGozoSorted: item.dataInicialGozo,
    dataPagamento: item.dataPagamento.format("dd/MM/yyyy"),
    dataPagamentoSorted: item.dataPagamento,
    dataAgendamento: item.dataAgendamento.format("dd/MM/yyyy"),
    situacao: getSituacao(item.situacao),
  ]
  
  //imprimir registro
  
}


registro = registro.sort { it."${pOrdem}"}

registro.each {
  imprimir it
  fonte.inserirLinha(it)
}

def getPeriodo(pDataInicial, pDataFinal) {
  def pDataInicialFormat = pDataInicial.format("dd/MM/yyyy")
  def pDataFinalFormat = pDataFinal.format("dd/MM/yyyy")
  
  return "${pDataInicialFormat} até ${pDataFinalFormat}"
}

def getSituacao(situacao) {
  mapSituacao = [
    "AGENDADA": "Agendada",
    "ALERTA": "Com problemas",
    "CALCULADA": "Sucesso",
    "ERRO":  "Com erros"
  ]
  return mapSituacao[situacao]
}

def verificaCriterio() {
  if (criterio) {
    criterio += " and "
  }
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}




retornar fonte
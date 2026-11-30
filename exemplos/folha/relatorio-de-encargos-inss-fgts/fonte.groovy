// Componentes Utilizados
CommonsSefip = importar('commons_sefip')
UtilParam = importar('utilitario_parametro')
_ = importar("utilitarios_folha")
histMatricula = importar('dados_historico_matricula')

//Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  codigoMatricula                 : Esquema.numero,
  contrato                        : Esquema.numero,
  nome                            : Esquema.caracter,
  sefip                           : Esquema.caracter,
  competenciaEnc                  : Esquema.data,
  competenciaFiltro               : Esquema.data,
  inss                            : Esquema.numero,
  inss13Salario                   : Esquema.numero,
  abatimentoInss                  : Esquema.numero,
  fgts                            : Esquema.numero,
  fgts13Salario                   : Esquema.numero,
  codigoTerceiros                 : Esquema.numero,
  cnae                            : Esquema.caracter,
  fpas                            : Esquema.caracter,
  descontadoSegurado              : Esquema.numero,
  descontadoSegurado13            : Esquema.numero,
  codigoGps                       : Esquema.caracter,
  cnpj                            : Esquema.caracter,
  salarioFamilia                  : Esquema.numero,
  salarioMaternidade              : Esquema.numero,
  percentualInssEmpregador        : Esquema.numero,
  percentualInssEmpregadorAutonomo: Esquema.numero,
  codigoGpsAutonomo               : Esquema.caracter,
  ocorrenciaSefip                 : Esquema.caracter,
  aliquotaFgts                    : Esquema.numero,
  valorFGTS                       : Esquema.numero,
  baseRealInss                    : Esquema.numero,
  devolucaoSegurado               : Esquema.numero,
  excedenteInss                   : Esquema.numero,
  baseprevsoc                     : Esquema.numero,
  baseprevsocSegurado             : Esquema.numero, 
  baseprevsocAutonomo             : Esquema.numero,
  baseCalc15                      : Esquema.numero,
  baseCalc20                      : Esquema.numero,
  baseCalc25                      : Esquema.numero,
  totalCalc15                     : Esquema.numero,
  totalCalc20                     : Esquema.numero,
  totalCalc25                     : Esquema.numero,
  patronal                        : Esquema.numero,
  EncargosRat                     : Esquema.numero,
  EncargosRatXFap                 : Esquema.numero,
  PercentualRatXFap               : Esquema.numero,
  percentualGilRat                : Esquema.numero,
  fap                             : Esquema.numero,
  percentualIsencaoFilantropia    : Esquema.numero,
  totalAposentEspecial            : Esquema.numero,
  totalEncargosPatronais          : Esquema.numero,
  salFamMat                       : Esquema.numero,
  totalDescSegurado               : Esquema.numero,
  vlor_bas                        : Esquema.numero,
  excendenteTeto                  : Esquema.numero,
  diasSemDireito                  : Esquema.numero,
  baseRealInss13                  : Esquema.numero,
  valorINSS                       : Esquema.numero,
  valorINSS13                     : Esquema.numero,
  devolucaoInss                   : Esquema.numero,
  deducoes                        : Esquema.numero,
  valorSestSenat                  : Esquema.numero,
  baseFgts                        : Esquema.numero,
  baseFgts13                      : Esquema.numero,
  valorTotalFgts                  : Esquema.numero,
  vlrOutrasEntidades2003          : Esquema.numero,
  vlrOutrasEntidades              : Esquema.numero,
  alicotaTerceiros                : Esquema.numero,
  totalOutrasEntidades            : Esquema.numero,
  baseRecolherTd                  : Esquema.numero,
  baseRecolherCat7                : Esquema.numero,
  valorDepTd                      : Esquema.numero,
  valorDepCat7                    : Esquema.numero,
  contribSocialTd                 : Esquema.numero,
  contribSocialCat7               : Esquema.numero,
  encargoSocialTd                 : Esquema.numero,
  encargoSocialCat7               : Esquema.numero,
  valorJamTd                      : Esquema.numero,
  valorJamCat7                    : Esquema.numero,
  totalRecolherTd                 : Esquema.numero,
  totalRecolherCat7               : Esquema.numero,
  baseRecolhidoTd                 : Esquema.numero,
  baseRecolhidoCat7               : Esquema.numero,
  valorJamRecolhidoTd             : Esquema.numero,
  valorJamRecolhidoCat7           : Esquema.numero,
  encargoSocialRecolhidoTd        : Esquema.numero,
  encargoSocialRecolhidoCat7      : Esquema.numero,
  contribSocialRecolhidoTd        : Esquema.numero,
  contribSocialRecolhidoCat7      : Esquema.numero,
  valorDepRecolhidoTd             : Esquema.numero,
  valorDepRecolhidoCat7           : Esquema.numero,
  totalRecolhidoTd                : Esquema.numero,
  totalRecolhidoCat7              : Esquema.numero,
  baseCalcResumoTd                : Esquema.numero,
  baseCalcResumoCat7              : Esquema.numero,
  valorDepResumoTd                : Esquema.numero,
  valorDepResumoCat7              : Esquema.numero,
  contribSocResumoTd              : Esquema.numero,
  contribSocResumoCat7            : Esquema.numero,
  encargoSocResumoTd              : Esquema.numero,
  encargoSocResumoCat7            : Esquema.numero,
  valorResumoJamTd                : Esquema.numero,
  valorResumoJamCat7              : Esquema.numero,
  totalResumoTd                   : Esquema.numero,
  totalResumoCat7                 : Esquema.numero,
  quebraAliquota                  : Esquema.numero,
  organograma                     : Esquema.caracter,
  grupoFuncional                  : Esquema.caracter,
  secretaria                      : Esquema.caracter,
  tipoProcessamentoString         : Esquema.caracter,
  subTipoProcessamentoString      : Esquema.caracter,
  quebraCampo                     : Esquema.caracter,
  descricaoQuebra                 : Esquema.caracter
]

// -------------------------- Parâmetro de Matrículas -----------------------
matriculaSelecao = nulo
if (parametros.matriculaSelecao.selecionados.size() > 0) {
  matriculaSelecao = ("" + parametros.matriculaSelecao.selecionados).substituir("[", "").substituir("]", "")
}

pHistorico = parametros.pHistorico.selecionado?.valor

// -------------------------- Parâmetro Seleção Avançada ----------------------
filtroSelecaoAvancada = ''
if (parametros.selecaoAvancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
}

// -------------------------- Parâmetro Competência --------------------------
competenciaParam = parametros.competenciaFiltro.valor
competenciaFiltro = UtilParam.retornaInicioFimMes(competenciaParam).inicio
competenciaYM = competenciaFiltro.formatar("yyyy-MM")

primeiroDiaAno = Datas.data(competenciaFiltro.ano, 1, 1)

competencia2015 = UtilParam.retornaInicioFimMes('2015-10').fim
competenciaFinal = UtilParam.retornaInicioFimMes(competenciaParam).fim
competenciaLocalDate = competenciaFinal.formatar("yyyy-MM-dd") + 'T00:00:00.000'

// -------------------------- Parâmetro de Processamentos ---------------------
processamentosSelecao = []
parametros.processamentos.selecionados.each() { item ->
  processamentosSelecao << item.valor
  procSelecaoCabecalho = ("" + parametros.processamentos.selecionados).substituir("[", "").substituir("]", "")
}

if (processamentosSelecao.containsAll(["MENSAL", "DECIMO_TERCEIRO_SALARIO"]) || processamentosSelecao.containsAll(["RESCISAO", "DECIMO_TERCEIRO_SALARIO"])) {
  suspender 'Não é possível emitir o relatório de encargos de INSS - FGTS selecionando os processamentos mensal e/ou rescisão combinados com o processamento de 13º salário. Para gerá-los, é necessário emitir o relatório de encargos para o(s) processamento(s) mensal e/ou rescisão e, separadamente, emitir para o processamento de 13º salário.'
}

// -------------------------- Parâmetro de Sub-Processamentos -----------------
subTipoProcessamentoSelecao = []
parametros.subTipoProcessamento.selecionados.each() { item ->
  subTipoProcessamentoSelecao << item.valor
  subProcSelecaoCabecalho = ("" + parametros.subTipoProcessamento.selecionados).substituir("[", "").substituir("]", "")
}

// -------------------------- Parâmetro visualiza 13 inss -----------------
visualiza13inss = parametros.visualiza13inss.selecionado.toString()

// -------------------------- Parâmetros FAP ----------------------------
truncaFap = parametros.truncaFap.selecionado

// -------------------------- Parâmetro Coeficiente de atraso --------------------------
coefAtraso = parametros.coefAtrasoFgts.valor.substituir(",", ".")
coefAtrasoFgts = Numeros.numero(coefAtraso)

// ------------ Criando String Tipo Processamento para exibir cabeçalho ---------------
tiposProcessamento = [
  MENSAL                 : 'Mensal',
  DECIMO_TERCEIRO_SALARIO: '13° Salário',
  RESCISAO               : 'Rescisão',
  FERIAS                 : 'Férias'
]

ListTipoProcessamento = []
processamentosSelecao.each() { item ->
  ListTipoProcessamento << tiposProcessamento[item]
  tipoProcessamentoString = ListTipoProcessamento.join(", ")
}

// ------------ Criando String Sub Tipo Processamento para exibir cabeçalho ---------------
subTiposProcessamento = [
  ADIANTAMENTO: 'Adiantamento',
  INTEGRAL    : 'Integral',
  COMPLEMENTAR: 'Complementar'
]

ListSubTipoProcessamento = []
subTipoProcessamentoSelecao.each() { item ->
  ListSubTipoProcessamento << subTiposProcessamento[item]
  subTipoProcessamentoString = ListSubTipoProcessamento.join(", ")
}

//--------------------------- Parametro para emitir valores Décimo Terceiro de conselheiros tutelares separadamente -----------------------------
pConselheiroSeparado = parametros.pConselheiroSeparado?.selecionado?.toString() ?: "NAO"

//--------------------------- Parametro para gerar regra de distribuição de diferenças de FGTS (SEFIP) -----------------------------
pRegraDistribuicao = parametros.pRegraDistribuicao.selecionado?.valor

//--------------------------- Parametro para gerar FGTS de 13º no processamento de 13º salário -----------------------------
pEmitirFgts13 = parametros.pEmitirFgts13.selecionado?.valor

//--------------------------- Ordenações e quebras -----------------------------
ordenar = "${parametros.ordem.selecionado}"
quebra = "${parametros.quebra.selecionado}"
ordemGeral = "${parametros.ordemGeral.selecionado}"
ordenacao = ''

if (quebra == 'grupoFuncional') {
  if (ordenar == 'codigo') {
    ordenacao = "matricula.grupoFuncional.id"
  } else {
    ordenacao = "matricula.grupoFuncional.descricao"
  }
} else if (quebra == 'organogramaNivel3') {
  if (ordenar == 'codigo') {
    ordenacao = "matricula.organograma.numero"
  } else {
    ordenacao = "matricula.organograma.descricao"
  }
} else if (quebra == 'secretaria') {
  if (ordenar == 'codigo') {
    ordenacao = "matricula.organograma.id"
  } else {
    ordenacao = "matricula.organograma.descricao"
  }
} 

if ((quebra != "null" && ordemGeral != "null") && !(quebra.toString() in ['cargo', 'vinculoEmpregaticio', 'lotacaoFisica'])) {
  ordenacao = ordenacao + ","
}

if (ordemGeral == 'codigo') {
  ordenacao = ordenacao + "matricula.codigoMatricula.numero desc"
} else {
  if (ordemGeral == 'codigo') {
    ordenacao = ordenacao + "matricula.codigoMatricula.numero desc"
  } else {
    if (ordemGeral == 'nome') {
      ordenacao = ordenacao + "matricula.pessoa.nome"
    } else {
      if (ordemGeral == 'pis_pasep') {
        ordenacao = ordenacao + "matricula.pessoa.pis"
      }
    }
  }
}

// --- Parâmetro para considerar ou não 1 centavo na geração da base de INSS ---
consideraUmCentavoParam = parametros.consideraUmCentavo.selecionado.toString()

// -------------------------- Fontes de Dados Utilizadas ----------------------
fonte = Dados.dinamico.v2.novo(esquema)
dadosEncargos = Dados.folha.v2.encargosInssFgts
dadosFolha = Dados.folha.v2.remuneracoes
afastamento = Dados.pessoal.v2.afastamentos
dadosMatricula = Dados.pessoal.v2.matriculas
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

// --------------------------- Critério Encargos --------------------------------
criterioEncargos = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
                           .e('competencia').igual(competenciaYM)
                           .e('tipoProcessamento').contidoEm(processamentosSelecao)
                           .e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)

// --------------------------- Inicializando váriáveis --------------------------
valorFGTS = 0
EncargosRat = 0
EncargosRatXFap = 0
PercentualRatXFap = 0
vlFgtsIncremental = 0
vlFgtsIncremental2Percento = 0
baseFgtsIncremental = 0
baseFgtsIncremental2Percento = 0
baseFgts13Incremental = 0
baseFgts13Incremental2Percento = 0
percentualIsencaoFilantropia = 0
retornoLista = []
listaPisOitoPorcento = []
listaPisDoisPorcento = []
matriculas = ''

mapaEventosDaFolha = [:]
mapRemuneracoes = []
mapGrrfMatricula = []
mapAposentados = [:]

param = [selecaoAvancada: filtroSelecaoAvancada]

if(pHistorico == "SIM" && filtroSelecaoAvancada){ 
  param << [vigenciaHistoricaSelecao: competenciaLocalDate]
}

// --------------------------- Percorrer das fontes utilizadas ---------------------------
def camposEnc = "abatimentoSalarioMaternidade, isConselheiroTutelar, descontadoSegurado13,configuracaoEncargosSociais(encargosGeral(codigoGps,fap, percentualInssEmpregador, percentualInssEmpregadorAutonomo, cnaePreponderante, codigoFpas, codigoGpsAutonomo, codigoTerceiros, percentualGilRat, percentualIsencaoFilantropia, percentualTerceiros)), matricula(grupoFuncional(descricao, id), organograma(descricao, numero, nivel,id), id, codigoMatricula(numero, contrato), pessoa(id, nome, sexo, pis), conselheiroTutelar(vinculoEmpregaticio(sefip), previdenciaFederal), estagiario(previdenciaFederal),funcionario(cargo(id, descricao), vinculoEmpregaticio(id, descricao, sefip), ocorrenciaSefip, previdenciaFederal, optanteFgts), tipo, situacao), id, inss, inss13Salario, inssFerias, abatimentoInss, fgts, fgtsAvisoPrevio, aliquotaFgts, fgts13Salario, devolucaoSegurado, totalSest, totalSenat, entidade(cnpj), descontadoSegurado, salarioFamilia, salarioMaternidade, competencia, excedenteInss, excedenteInssFerias, excedenteInss13Salario, tipoProcessamento, subTipoProcessamento, devolucaoFgts13Salario"
def listDadosEncargos = dadosEncargos.busca(campos: camposEnc, criterio: criterioEncargos, parametros: param, ordenacao: ordenacao).collect { it }

secretaria = ''
secretariaNumero = ''

listIdsMatriculas = listDadosEncargos.matricula.id

mapaAfastamento = [:]
mapaAfastamentoComRecisao = [:]
mapaAfastamentoSemRecisao = [:]

afastDescPatronal = ['LICENCA_MATERNIDADE', 'PRORROGACAO_DA_LICENCA_MATERNIDADE', 'ABORTO_NAO_CRIMINOSO', 'ADOCAO_GUARDA_JUDICIAL_DE_CRIANCA']

listIdsMatriculas.collate(70).each { listIds ->
  
  criterioGeralEncargos = Criterio.onde('matricula.id').contidoEm(listIds).e('competencia').igual(competenciaYM)
  mapRemuneracoes += dadosEncargos.busca(campos: "abatimentoSalarioMaternidade, inssFerias, inss13Salario, descontadoSegurado, descontadoSegurado13, id, subTipoProcessamento, tipoProcessamento, fgts13Salario, matricula(id)", criterio: criterioGeralEncargos).collect { it }
  
  mapGrrfMatricula += Dados.folha.v2.grrfMatricula.buscarMatricula(campos: "id, matricula(id)", criterio: "matricula.id in (${listIds.join(',')}) and competencia='${competenciaYM}'").collect { it }
  
  
  criterioApo = Criterio.onde('matricula.id').contidoEm(listIds).e('competencia').igual(competenciaYM).e('tipoProcessamento').igual('RESCISAO')
  dadosFolha.busca(campos: "parametrosCalculoRescisao(motivoRescisao, classificacaoSefip), matricula(id)", criterio: criterioApo).each {
    if (!mapAposentados[it.matricula.id]) {
      mapAposentados[it.matricula.id] = it
    }
  }
  criterioAfastamento = "matricula.id in (${listIds.join(',')}) and (inicioAfastamento <= ${competenciaFinal.format('yyyy-MM-dd')} and (fimAfastamento >= ${primeiroDiaAno.format('yyyy-MM-dd')} or fimAfastamento is null))"
  //imprimir criterioAfastamento
  afastamento.busca(campos: "decorrente, tipoAfastamento.classificacao, inicioAfastamento, fimAfastamento, matricula.id", valorPadrao: false, criterio: criterioAfastamento, ordenacao: "inicioAfastamento desc").each {
    //imprimir competenciaFiltro
    //imprimir competenciaFinal
    
    if (!mapaAfastamento[it.matricula.id]) {
      if (it.inicioAfastamento <= competenciaFinal && (it.fimAfastamento >= competenciaFinal || it.fimAfastamento == null)) {
        mapaAfastamento[it.matricula.id] = it
      }
    }
    
    if (it.decorrente != "FERIAS") {
      if (!mapaAfastamentoSemRecisao[it.matricula.id]) {
        if (afastDescPatronal.contains(it.tipoAfastamento.classificacao.toString())) {
          if (it.inicioAfastamento <= competenciaFinal && (it.fimAfastamento >= competenciaFiltro || it.fimAfastamento == null)) {
            mapaAfastamentoSemRecisao[it.matricula.id] = it
          }
        }
      }
      if (!mapaAfastamentoComRecisao[it.matricula.id]) {
        if (afastDescPatronal.contains(it.tipoAfastamento.classificacao.toString())) {
          if (it.inicioAfastamento <= competenciaFinal && (it.fimAfastamento >= primeiroDiaAno || it.fimAfastamento == null)) {  
            mapaAfastamentoComRecisao[it.matricula.id] = it
          }
        }
      }
    }
  }
}

mapRemuneracoes = mapRemuneracoes.groupBy { it.matricula.id }
mapGrrfMatricula = mapGrrfMatricula.groupBy { it.matricula.id }

listIdsFolhas = mapRemuneracoes.values().id.flatten().unique()

listIdsFolhas.collate(50).each { listIds -> 
  getMapEventosFolhas(listIds)
}

if (pHistorico == "SIM") {
  mapMatriculasHistoricas = histMatricula.getMapHistoricos(listIdsMatriculas, competenciaLocalDate)
}

for (folhas in listDadosEncargos) {
  quebraCampo = ""
  descricaoQuebra = ""
  quebraCodigo = ""
  if (pHistorico == "SIM" && mapMatriculasHistoricas && mapMatriculasHistoricas[folhas.matricula.id]) {
    matriculas = mapMatriculasHistoricas[folhas.matricula.id]
  } else {
    matriculas = folhas.matricula
  }
  def dadosSecretaria = UtilParam.getDescricaoOrganograma(matriculas.organograma.id, true, 0)
  if (quebra == 'secretaria') {
    secretaria = dadosSecretaria.secretariaDescricao
    secretariaNumero = dadosSecretaria.secretariaNumero
    quebraCampo = secretaria.substring(11)
    descricaoQuebra = "Secretaria"
    if (!secretaria) {
      continue
    }
  }
  
  // -------------------------- Variável para identificar os processamentos e subProcessamentos do percorrer atual --------------------------------
  def tipoProcessamentoUtil = _.processamento(folhas.tipoProcessamento, folhas.subTipoProcessamento)
  
  // -------------------------- Desconsiderar conselheiros no processamento de 13º salário --------------------------------
  def isConselheiroTutelar = folhas.isConselheiroTutelar
  isEstagio902 = false
  if(matriculas.tipo == 'ESTAGIARIO'){
    if(matriculas.estagiario.previdenciaFederal){
      isEstagio902 = matriculas.estagiario.previdenciaFederal
    }
  }
  if ((tipoProcessamentoUtil.isDecimoTerceiroIntegral) && isConselheiroTutelar) {
    //if (pConselheiroSeparado == "NAO") { // Removido pelo INCIDENTE DE-13719
    imprimir "A matrícula não será gerada no relatório. Conselheiros tutelares não são gerados no processamento de 13º salário."
    continue
    //}
  }
  
  def recolhidoFGTS = false;
  //def listaGrrfMatricula = Dados.folha.v2.grrfMatricula.buscarMatricula(campos: "id", criterio: "matricula.id=${matriculas.id} and competencia='${competenciaYM}'").collect()
  
  if (mapGrrfMatricula[matriculas.id]) {
    recolhidoFGTS = true
  }
  
  if (isConselheiroTutelar) {
    previdenciaFederal = matriculas?.conselheiroTutelar?.previdenciaFederal ?: matriculas?.estagiario?.previdenciaFederal ?: false
  } else {
    previdenciaFederal = matriculas?.funcionario?.previdenciaFederal ?: matriculas?.estagiario?.previdenciaFederal ?: false
  }
  
  fap = folhas.configuracaoEncargosSociais.encargosGeral.fap
  if (truncaFap.toString() == "SIM") {
    fap = Numeros.trunca(fap, 2)
  }
  
  tipoMatricula = matriculas.tipo
  nivelOrganograma = matriculas.organograma.nivel
  matriculaId = matriculas.origem.id ?: matriculas.id
  codigoMatricula = matriculas.codigoMatricula.numero
  contrato = matriculas.codigoMatricula.contrato
  nomeSocial = getNomeSocial(matriculas.pessoa.id)
  nome = matriculas.pessoa.nome
  sexo = matriculas.pessoa.sexo
  if (matriculas.conselheiroTutelar.vinculoEmpregaticio.sefip) {
    sefipEnum = matriculas.conselheiroTutelar.vinculoEmpregaticio.sefip
  } else {
    sefipEnum = matriculas.funcionario.vinculoEmpregaticio.sefip ? matriculas.funcionario.vinculoEmpregaticio.sefip : ''
  }
  sefip = matriculas.funcionario.vinculoEmpregaticio.$sefip != "" ? matriculas.funcionario.vinculoEmpregaticio.$sefip.get("descricao") : ''
  sefip = sefip.take(2)
  inss = folhas.inss
  inss13Salario = folhas.inss13Salario
  inssFerias = folhas.inssFerias
  abatimentoInss = folhas.abatimentoInss
  fgts = folhas.fgts
  fgtsAvisoPrevio = folhas.fgtsAvisoPrevio
  aliquotaFgts = folhas.aliquotaFgts
  fgts13Salario = ((tipoProcessamentoUtil.isDecimoTerceiroAdiantamento || tipoProcessamentoUtil.isDecimoTerceiroIntegral) && pEmitirFgts13.equals('N')) ? 0 : folhas.fgts13Salario.compareTo(0.0) < 0 ? 0 : folhas.fgts13Salario
  devolucaoSegurado = folhas.devolucaoSegurado
  valorSestSenat = folhas.totalSest + folhas.totalSenat
  percentualInssEmpregador = folhas.configuracaoEncargosSociais.encargosGeral.percentualInssEmpregador
  percentualInssEmpregadorAutonomo = folhas.configuracaoEncargosSociais.encargosGeral.percentualInssEmpregadorAutonomo
  cnae = folhas?.configuracaoEncargosSociais?.encargosGeral?.cnaePreponderante ? folhas.configuracaoEncargosSociais.encargosGeral.cnaePreponderante : ''
  fpas = folhas.configuracaoEncargosSociais.encargosGeral.$codigoFpas != "" ? folhas.configuracaoEncargosSociais.encargosGeral.$codigoFpas.get("descricao") : ''
  codigoGpsAutonomo = folhas.configuracaoEncargosSociais.encargosGeral.$codigoGpsAutonomo != "" ? folhas.configuracaoEncargosSociais.encargosGeral.$codigoGpsAutonomo.get("descricao").substring(0, 4) : ''
  codigoGps = folhas.configuracaoEncargosSociais.encargosGeral.$codigoGps != "" ? folhas.configuracaoEncargosSociais.encargosGeral.$codigoGps.get("descricao") : ''
  codigoTerceiros = folhas.configuracaoEncargosSociais.encargosGeral.codigoTerceiros
  cnpj = folhas.entidade.cnpj
  ocorrenciaSefip = matriculas.funcionario.ocorrenciaSefip
  descontadoSegurado = folhas.descontadoSegurado
  descontadoSegurado13 = folhas.descontadoSegurado13
  salarioMaternidade = folhas.salarioMaternidade
  competenciaEnc = folhas.competencia
  excedenteInss = Numeros.absoluto(folhas.excedenteInss)
  excedenteInssFerias = folhas.excedenteInssFerias
  percentualGilRat = folhas.configuracaoEncargosSociais.encargosGeral.percentualGilRat
  percentualIsencaoFilantropia = folhas.configuracaoEncargosSociais.encargosGeral.percentualIsencaoFilantropia
  salFamMat = folhas.salarioFamilia + folhas.salarioMaternidade
  optanteFgts = matriculas.funcionario.optanteFgts
  matriculaSituacao = matriculas.situacao
  tipoProcessamento = folhas.tipoProcessamento
  subTipoProcessamento = folhas.subTipoProcessamento
  excedenteInss13Salario = Numeros.absoluto(folhas.excedenteInss13Salario)
  devolucaoFgts13Salario = folhas.devolucaoFgts13Salario
  alicotaTerceiros = folhas.configuracaoEncargosSociais.encargosGeral.percentualTerceiros
  numeroPis = matriculas.pessoa.pis
  
  // --------------------------- Pecorrer Grupo funcional e organograma --------------------------------
  organograma = matriculas.organograma.descricao
  organogramaNumero = matriculas.organograma.numero
  grupoFuncional = matriculas.grupoFuncional.descricao
  grupoFuncionalId = matriculas.grupoFuncional.id
  vinculoEmpregaticio = matriculas.funcionario.vinculoEmpregaticio.descricao
  vinculoEmpregaticioId = matriculas.funcionario.vinculoEmpregaticio.id
  cargo = matriculas.funcionario.cargo.descricao
  cargoId = matriculas.funcionario.cargo.id
  
  //--------------------------- Definindo Quebras --------------------------------
  //imprimir "MATRICULA ID: " + matriculaId
  if (quebra == 'grupoFuncional') {
    quebraCodigo    = grupoFuncionalId
    quebraCampo     = grupoFuncional
    descricaoQuebra = "Grupo funcional"
    
  } else if (quebra == 'organogramaNivel3') {
    quebraCodigo    = organogramaNumero
    if (ordenar == 'nome') {
      quebraCampo = "$organograma ($organogramaNumero)"
    } else {
      quebraCampo = "$organogramaNumero - $organograma"
    }
    descricaoQuebra = "Estrutura organizacional"
    
  } else if (quebra == 'vinculoEmpregaticio') {
    quebraCodigo    = vinculoEmpregaticioId
    quebraCampo     = vinculoEmpregaticio
    descricaoQuebra = "Vinculo Empregatício"
    
  } else if (quebra == 'lotacaoFisica') {
    dadosMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros: ["matriculaId": matriculaId]).each { itemLotacao ->
      quebraCampo  = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
      quebraCodigo = itemLotacao.lotacaoFisica.numero
    }
    descricaoQuebra = "Lotação Física Principal"
    
  } else if (quebra == 'cargo') {
    quebraCampo     = cargo
    quebraCodigo    = cargoId
    descricaoQuebra = "Cargo"
  }
  
  //imprimir "####################################################"
  //imprimir "------- ${codigoMatricula}/${contrato} - ${nome}"
  
  // ----------------------Váriaveis regras de negócio -------------
  // *** Soma processamento anterior *** \\
  soma_ant = false
  /*if (tipoProcessamentoUtil.isMensalComplementar) {
if ((processamentosSelecao.contains('MENSAL') || processamentosSelecao.contains('FERIAS')) && subTipoProcessamentoSelecao.contains('INTEGRAL')) {
soma_ant = true
}
}*/
  
  //def criterioGeral = Criterio.onde('matricula.id').igual(matriculaId).e('competencia').igual(competenciaYM)
  //def dadosRemuneracoes = dadosEncargos.busca(campos: "abatimentoSalarioMaternidade, inssFerias, inss13Salario, descontadoSegurado, descontadoSegurado13, id, subTipoProcessamento, tipoProcessamento, fgts13Salario", criterio: criterioGeral).collect { it }
  dadosRemuneracoes = mapRemuneracoes[matriculaId]
  
  def folhaMensalIntegral = getFolha(dadosRemuneracoes, 'MENSAL', 'INTEGRAL')
  def folhaFeriasIntegral = getFolha(dadosRemuneracoes, 'FERIAS', 'INTEGRAL')
  def folhaDecimoTerceiroIntegral = getFolha(dadosRemuneracoes, 'DECIMO_TERCEIRO_SALARIO', 'INTEGRAL')
  def folhaRescisaoIntegral = getFolha(dadosRemuneracoes, 'RESCISAO', 'INTEGRAL')
  def folhaDecimoterceiroAdiantamento = getFolha(dadosRemuneracoes, 'DECIMO_TERCEIRO_SALARIO', 'ADIANTAMENTO')
  
  temMensal = folhaMensalIntegral != [:] ? true : false
  temFerias = folhaFeriasIntegral != [:] ? true : false
  temFolha13 = folhaDecimoTerceiroIntegral != [:] ? true : false
  temRescisao = folhaRescisaoIntegral != [:] ? true : false
  temFolha13Adt = folhaDecimoterceiroAdiantamento != [:] ? true : false
  idMensal = temMensal && folhas.id != folhaMensalIntegral?.id ? folhaMensalIntegral.id : 0
  idFerias = temFerias && folhas.id != folhaFeriasIntegral?.id ? folhaFeriasIntegral.id : 0
  idfolha13 = temFolha13 && folhas.id != folhaDecimoTerceiroIntegral?.id ? folhaDecimoTerceiroIntegral.id : 0
  idRescisao = temRescisao && folhas.id != folhaRescisaoIntegral?.id ? folhaRescisaoIntegral.id : 0
  idfolha13Adt = temFolha13Adt && folhas.id != folhaDecimoterceiroAdiantamento?.id ? folhaDecimoterceiroAdiantamento.id : 0
  
  def temRecolhimentoFgtsRescisaoIntegral = recolhidoFGTS && tipoProcessamentoUtil.isRescisaoIntegral
  
  // *** Regra para identificar a baseINSS e descontado segurado do conselheiro tutelar *** \\
  baseTotalConselheiro = 0
  inssConselheiroMensal = inss + inssFerias
  descontadoSeguradoConselheiroMensal = descontadoSegurado
  if (isConselheiroTutelar) {
    baseTotalConselheiro = Numeros.absoluto(folhas.inss) + Numeros.absoluto(folhas.inssFerias) + Numeros.absoluto(folhas.inss13Salario)
    baseTotalConselheiro = Numeros.arredonda(baseTotalConselheiro, 2)
    
    // regra para considerar os valores de base13 e descontadoSegurado13 da folha de 13º do conselheiro aos valores mensais
    if (temFolha13 && subTipoProcessamento != "COMPLEMENTAR") {
      inss += folhaDecimoTerceiroIntegral.inss13Salario
      descontadoSegurado += folhaDecimoTerceiroIntegral.descontadoSegurado13
    }
    
    if (temRescisao && !processamentosSelecao.containsAll(["RESCISAO"])) {
      inss += folhaRescisaoIntegral.inss13Salario
      descontadoSegurado += folhaRescisaoIntegral.descontadoSegurado13
    }
  }
  // *** Situação *** \\
  def competenciaUtil = _.competenciaUtil(competenciaFiltro)
  situacao = 'TRABALHANDO'
  inicioAfastamento = ''
  
  /*criterioAfastamento = Criterio.onde('matricula.id').igual(matriculaId)
.e('inicioAfastamento').menorOuIgualQue(competenciaUtil.ultimoDiaFormatado, [delimitador: ''])
.e(Criterio.grupo(Criterio.onde('fimAfastamento').maiorOuIgualQue(competenciaUtil.ultimoDiaFormatado, [delimitador: ''])
.ou('fimAfastamento').ehNulo()))*/
  //imprimir "criterioAfastamento: " + criterioAfastamento
  /*afast = afastamento.busca(campos: "tipoAfastamento.classificacao, inicioAfastamento", criterio: criterioAfastamento, ordenacao: "inicioAfastamento desc", primeiro: true)*/
  afast = mapaAfastamento[matriculaId]
  if (afast) {
    inicioAfastamento = afast.inicioAfastamento
    situacao = afast.tipoAfastamento.classificacao
    id = afast.id
  }
  
  // *** Data Situação *** \\
  if (situacao != 'TRABALHANDO') {
    datasit = inicioAfastamento
  } else {
    datasit = nulo
  }
  
  // *** Motivo aposentadoria *** \\
  moti_apos = ''
  
  //criterioApo = Criterio.onde('matricula.id').igual(matriculaId).e('competencia').igual(competenciaYM).e('tipoProcessamento').igual('RESCISAO')
  //def dadosFolhaAposentado = dadosFolha.busca(campos: "parametrosCalculoRescisao(motivoRescisao, classificacaoSefip)", criterio: criterioApo, primeiro: true, parametros: [limit: 1])
  def dadosFolhaAposentado = mapAposentados[matriculaId]?:[]
  
  if (situacao == 'APOSENTADO') {
    moti_apos = dadosFolhaAposentado?.parametrosCalculoRescisao?.motivoRescisao
  }
  
  // *** Motivo GFIP *** \\
  mot_gfip = nulo
  if (moti_apos != '') {
    if (dadosFolhaAposentado != [:] && dadosFolhaAposentado?.parametrosCalculoRescisao.classificacaoSefip == '') {
      mot_gfip = 'APOSENTADORIA'
    }
  } else {
    if (situacao == 'APOSENTADO') {
      mot_gfip = 'APOSENTADORIA'
    } else {
      if (dadosFolhaAposentado != [:] && dadosFolhaAposentado?.parametrosCalculoRescisao.classificacaoSefip == '') {
        mot_gfip = 'OUTROS_MOTIVOS_RESCISAO'
      }
    }
  }
  eventosFolha = []
  eventosFolha = mapaEventosDaFolha[folhas.id].collect { [dado: it, id: folhas.id] }
  eventosFolha += mapaEventosDaFolha[idfolha13].collect { [dado: it, id: idfolha13] }
  eventosFolha += mapaEventosDaFolha[idfolha13Adt].collect { [dado: it, id: idfolha13Adt] }
  eventosFolha += mapaEventosDaFolha[idMensal].collect { [dado: it, id: idMensal] }
  eventosFolha += mapaEventosDaFolha[idFerias].collect { [dado: it, id: idFerias] }
  
  //imprimir eventosFolha
  // *** basepresc *** \\
  irrfOutrasEmp = 0
  basepresc = 0
  if ((visualiza13inss == 'sim') || (situacao == 'DEMITIDO') || (situacao == 'INATIVO')) {
    if (tipoProcessamentoUtil.isDecimoTerceiroIntegral) {
      basepresc = 0
    } else {
      if (!tipoProcessamentoUtil.isDecimoTerceiroIntegral) {
        irrfOutrasEmp += getValorEventoFolha(folhas.id, ['BASIRRFOUTEMP13SAL'])
        basepresc = inss13Salario - irrfOutrasEmp
      } else {
        basepresc = 0
      }
    }
  } else {
    basepresc = 0
  }
  basepresc = Numeros.trunca(basepresc, 2)
  
  // *** bins13_aux *** \\
  motivo_bins13 = ['MUDANCA_REGIME_ESTATUTARIO', 'RESCISAO_COM_JUSTA_CAUSA_INICIATIVA_EMPREGADOR', 'TRANSFERENCIA_MESMA_EMPRESA', 'TRANSFERENCIA_OUTRA_EMPRESA', 'APOSENTADORIA_INVALIDEZ'].contains(mot_gfip)
  avos13 = 1 //Será criado este campo na fonte de dados - Aguardando campo na fonte de dados FOL-8927
  if (((basepresc < 0) || (motivo_bins13) || (sefipEnum == 'TRABALHADOR_NAO_VINCULADO_RGPS_COM_FGTS') || (tipoMatricula == 'AUTONOMO') || (situacao == 'DEMITIDO')) && (visualiza13inss == 'nao')) {
    bins13_aux = 0
  } else {
    bins13_aux = basepresc
    if ((basepresc == 0) && (!motivo_bins13)) {
      if (((situacao != 'DEMITIDO' || situacao != 'INATIVO') && (avos13 == 0)) || ((situacao == 'DEMITIDO' || situacao != 'INATIVO') && (avos13 == 0) && (Datas.dia(datasit) > 14))) {
        bins13_aux += 0.01
      } else {
        bins13_aux += 0.00
      }
    } else {
      bins13_aux += 0.00
    }
  }
  bins13_aux = Numeros.trunca(bins13_aux, 2)
  
  // *** abat_inss_aux  *** \\
  abat_inss_aux = Numeros.absoluto(abatimentoInss)
  
  // *** proporcional_afast  *** \\
  proporcional_afast = 1
  
  // *** valorbase7_11  *** \\
  valorbase7_11 = 0
  if (temMensal) {
    valorbase7_11 += folhaMensalIntegral.fgts13Salario
    //getValorComposicaoBase("valor", idMensal, "base.classificacao in ('FGTS_13_SALARIO')")
  }
  
  // *** ad13sal_ad  *** \\
  ad13sal_ad = 0
  if ((tipoProcessamentoUtil.isDecimoTerceiroAdiantamento) || (tipoProcessamentoUtil.isDecimoTerceiroIntegral)) {
    ad13sal_ad = 0
  } else {
    ad13sal_ad += getValorEventoFolha(folhas.id, ['ADI13SAL'])
  }
  
  // *** valorbase7_2  *** \\
  valorbase7_2 = 0
  if (temFolha13) {
    valorbase7_2 += folhaDecimoTerceiroIntegral.fgts13Salario
    //getValorComposicaoBase("valor", idfolha13, "base.classificacao in ('FGTS_13_SALARIO')")
  }
  
  // *** sal13int *** \\
  sal13int = 0
  if (temFolha13) {
    sal13int += getValorEventoFolha(idfolha13, ['INTEG13SAL'])
  }
  
  // *** basepresc_fgts *** \\
  basepresc_fgts = 0.00
  if (situacao == 'DEMITIDO' || situacao == 'INATIVO' || situacao == 'APOSENTADO') {
    basepresc_fgts = fgts13Salario
  }
  
  // *** ad13sal *** \\
  ad13sal = 0
  if (temFolha13Adt) {
    ad13sal += getValorEventoFolha(idfolha13Adt, ['ADI13SAL'])
  }
  
  valorbase7_1 = 0
  tipoProcMensalFerias = ['MENSAL', 'FERIAS']
  subTipoProcMensalFerias = ['INTEGRAL', 'COMPLEMENTAR']
  
  if (valorbase7_11 == 0 && !temFolha13 && temFolha13Adt && temRescisao) {
    if (temMensal) {
      valorbase7_1 += getValorEventoFolha(idMensal, ['INTEG13SAL'])
    }
    if (temFerias) {
      valorbase7_1 += getValorEventoFolha(idFerias, ['INTEG13SAL'])
    }
  } else {
    if (temFolha13Adt) {
      valorbase7_1 += folhaDecimoterceiroAdiantamento.fgts13Salario
      // getValorComposicaoBase("valor", idfolha13Adt, "base.classificacao in ('FGTS_13_SALARIO')")
    }
  }
  
  // *** valorpresc_aux *** \\"
  valorpresc_aux = 0.00
  if ((((situacao == 'DEMITIDO' || situacao == 'INATIVO') || (visualiza13inss == 'sim')) && (bins13_aux > 0.00)) || ((situacao == 'DEMITIDO' || situacao == 'INATIVO') && (inss13Salario > 0.00) && ((tipoProcessamentoUtil.isMensalIntegral) || (tipoProcessamentoUtil.isMensalComplementar) || (tipoProcessamentoUtil.isRescisaoIntegral) || (tipoProcessamentoUtil.isRescisaoComplementar)))) {
    valorpresc_aux = descontadoSegurado13
  }
  
  // *** existe_sestsenat_func *** \\
  existe_sestsenat_func = 0
  if (valorSestSenat > 0) {
    existe_sestsenat_func = 1
  }
  
  // *** classifeve3_11 *** \\
  classifeve3_11 = 0
  if (!tipoProcessamentoUtil.isDecimoTerceiroIntegral && temMensal) {
    classifeve3_11 += getValorEventoFolha(idMensal, ['FGTS13SAL'])
  }
  
  // *** classifeve3_2 *** \\
  classifeve3_2 = 0
  if (temFolha13) {
    classifeve3_2 += getValorEventoFolha(idfolha13, ['FGTS13SAL'])
  }
  
  // *** classifeve3_1 *** \\
  classifeve3_1 = 0
  if (temFolha13Adt) {
    classifeve3_1 += getValorEventoFolha(idfolha13Adt, ['FGTS13SAL'])
  }
  
  // *** classifeve2_1 *** \\
  classifeve2_1 = getValorEventoFolha(folhas.id, ['FGTS', 'FGTSAVPRE'])
  
  // *** proporcional_aux_mat *** \\
  if ((tipoProcessamentoUtil.isMensalIntegral) || (tipoProcessamentoUtil.isMensalComplementar)) {
    proporcional_aux_mat = 1
  } else {
    proporcional_aux_mat = _.getDiasAfastados(matriculaId, competenciaFiltro, 'LICENCA_MATERNIDADE')
  }
  
  // *** salarioFamilia *** \\
  salarioFamilia = 0
  salFamCeletista = 0
  salFamPagoMaior = 0
  if ((!tipoProcessamentoUtil.isDecimoTerceiroIntegral) && (!competenciaFiltro.before(Datas.data(1998, 10, 01)))) {
    salarioFamilia = folhas.salarioFamilia
  }
  
  // *** salarioMaternidade *** \\
  abatSalMat13 = 0.00
  salarioMaternidade = 0.00
  abatSalMaternidade = 0.00
  horasAuxMatNaoPagas = 0.00
  
  if (!competenciaFiltro.before(Datas.data(1998, 10, 01))) {
    if (!tipoProcessamentoUtil.isDecimoTerceiroIntegral) {
      abatSalMaternidade += folhas.abatimentoSalarioMaternidade
      horasAuxMatNaoPagas += getValorEventoFolha(folhas.id, ['HAUXMATNPAG']) * proporcional_aux_mat
      if (situacao == 'DEMITIDO' || situacao == 'INATIVO') {
        abatSalMat13 += getValorEventoFolha(folhas.id, ['ABATSALM13'])
      }
    } else {
      abatSalMaternidade += getValorEventoFolha(folhas.id, ['ABATSALM13'])
    }
    salarioMaternidade = abatSalMaternidade + horasAuxMatNaoPagas + abatSalMat13
  }
  
  // *** QuebraAliquota *** \\
  quebraAliquota = 2
  if (sefipEnum != 'MENOR_APRENDIZ') {
    quebraAliquota = 1
  }
  
  // -------------------------- Abatimento INSS patronal --------------------------
  def categoriaTrabalhadorConvertido = CommonsSefip.getVinculoEmpregaticioSefip(sefipEnum)
  def categoriaTrabalhadorPermitidaGeraUmCentavo = ["12", "19", "20", "21"].contains(categoriaTrabalhadorConvertido)
  
  def paramentroIsencaoInssPatronalSobreAfastamento = UtilParam.getIsencaoInssPatronalAfastamento()
  def gerarComAfastamentoDescPatronal = getGerarComAfastamentoDescPatronal(categoriaTrabalhadorConvertido, tipoProcessamentoUtil.isMensalIntegral, tipoProcessamentoUtil.isMensalComplementar, tipoProcessamentoUtil.isRescisaoIntegral, tipoProcessamentoUtil.isRescisaoComplementar, tipoProcessamentoUtil.isDecimoTerceiroIntegral, competenciaFiltro, situacao, folhas.matricula.id)
  //imprimir "paramentroIsencaoInssPatronalSobreAfastamento:" + paramentroIsencaoInssPatronalSobreAfastamento
  //imprimir "gerarComAfastamentoDescPatronal:" + gerarComAfastamentoDescPatronal
  def isentaINSSPatronalSobreAfastamentos = paramentroIsencaoInssPatronalSobreAfastamento && gerarComAfastamentoDescPatronal
  // ================================================================== COLUNAS DO RELATÓRIO  ==================================================================
  
  // -------------------------- Coluna Base INSS --------------------------
  
  categoriaSefipBaseInss = ['EMPREGADO', 'CONTRATO_PRAZO_DETERMINADO', 'MENOR_APRENDIZ', 'AGENTE_PUBLICO', 'AGENTE_POLITICO', 'SERVIDOR_PUBLICO_COMISSAO', 'SERVIDOR_PUBLICO_EFETIVO']
  if (((previdenciaFederal == false) && (tipoMatricula != 'AUTONOMO')) || (tipoProcessamentoUtil.isDecimoTerceiroIntegral && !categoriaSefipBaseInss.contains(sefipEnum)) || (inss + inssFerias < 0)) {
    vlor_bas = 0.00
  } else {
    if ((tipoProcessamentoUtil.isDecimoTerceiroAdiantamento) || (tipoProcessamentoUtil.isDecimoTerceiroIntegral)) {
      if (isConselheiroTutelar) {
        if (pConselheiroSeparado == "NAO") {
          vlor_bas = inss + inss13Salario
        } else {
          vlor_bas = inss13Salario
        }
      } else {
        vlor_bas = inss + inss13Salario
      }
    } else {
      if (isConselheiroTutelar) {
        if (pConselheiroSeparado == "NAO") {
          vlor_bas = inss + inssFerias
        } else {
          vlor_bas = inssConselheiroMensal
        }
      } else {
        vlor_bas = inss + inssFerias
      }
    }
    
    if (tipoProcessamentoUtil.isRescisaoIntegral) {
      if (temFerias && !temMensal) {
        vlor_bas += folhaFeriasIntegral.inss13Salario
      }
    }
    
    vlor_bas = Numeros.arredonda(vlor_bas, 2)
  }
  
  if ((tipoProcessamentoUtil.isMensalIntegral) || (tipoProcessamentoUtil.isMensalComplementar) || (tipoProcessamentoUtil.isRescisaoIntegral) || (tipoProcessamentoUtil.isRescisaoComplementar)) {
    if (competenciaFinal > competencia2015) {
      prorrogAuxMat11770 = getValorEventoFolha(folhas.id, ['PRORROGAUXMAT11770'])
      vlor_bas -= prorrogAuxMat11770
    }
  }
  
  // -------------------------- Coluna Excedente sobre teto  --------------------------
  excf_bsf = 0.00
  if ((tipoProcessamentoUtil.isDecimoTerceiroAdiantamento) || (tipoProcessamentoUtil.isDecimoTerceiroIntegral)) {
    excf_bsf = excedenteInss13Salario
  }
  excendenteTeto = excedenteInss + excf_bsf + excedenteInssFerias
  
  // -------------------------- Coluna Dias sem direito  --------------------------
  diasSemDireito = abatimentoInss * proporcional_afast
  
  // -------------------------- Coluna base real INSS --------------------------
  //imprimir "isentaINSSPatronalSobreAfastamentos: " + isentaINSSPatronalSobreAfastamentos
  if (isentaINSSPatronalSobreAfastamentos) {
    def valorDescontoPatronalFolhaCorrent = getValorEventoFolha(folhas.id, ['ABATSALM', 'DESCHAUXMAT'])
    vlor_bas -= valorDescontoPatronalFolhaCorrent
  }
  baseRealInss = vlor_bas - diasSemDireito
  
  // -------------------------- Coluna base INSS 13º --------------------------
  
  baseRealInss13 = bins13_aux
  def valorDescontoPatronal13Salario = 0.00
  //imprimir "tipoProcessamentoUtil.isDecimoTerceiro:" + tipoProcessamentoUtil.isDecimoTerceiro
  if (isentaINSSPatronalSobreAfastamentos) {
    if (tipoProcessamentoUtil.isDecimoTerceiro) {
      valorDescontoPatronal13Salario = getValorEventoFolha(temFolha13 ? folhaDecimoTerceiroIntegral.id : 0, ['ABATSALM13', 'DESCHAUXMAT13SAL'])
      //valorDescontoPatronal13Salario = getValorEventoFolha( idfolha13 , ['ABATSALM13','DESCHAUXMAT13SAL'])
    } else if (tipoProcessamentoUtil.isRescisao) {
      valorDescontoPatronal13Salario = getValorEventoFolha(folhas.id, ['ABATSALM13', 'DESCHAUXMAT13SAL'])
    }
  }
  //imprimir "valorDescontoPatronal13Salario:" + valorDescontoPatronal13Salario
  
  def regraProcessamentoSelecaoMensalRescisao = processamentosSelecao.size() <= 2 && ((processamentosSelecao.contains("MENSAL") && processamentosSelecao.contains("RESCISAO")) || processamentosSelecao.contains("DECIMO_TERCEIRO_SALARIO") || processamentosSelecao.contains("RESCISAO"))
  
  if (regraProcessamentoSelecaoMensalRescisao) {
    if (baseRealInss13 > 0) {
      baseRealInss13 -= valorDescontoPatronal13Salario
    } else {
      vlor_bas -= valorDescontoPatronal13Salario
      baseRealInss = vlor_bas - diasSemDireito
    }
  }
  
  def regraGerarUmCentavo = isentaINSSPatronalSobreAfastamentos && categoriaTrabalhadorPermitidaGeraUmCentavo && (consideraUmCentavoParam == "true")
  
  if (vlor_bas <= 0.00) {
    if (regraGerarUmCentavo) {
      vlor_bas = 0.01
    } else {
      vlor_bas = 0.00
    }
  }
  
  if (baseRealInss <= 0.00) {
    if (regraGerarUmCentavo) {
      baseRealInss = 0.01
    } else {
      baseRealInss = 0.00
    }
  }
  
  if (baseRealInss13 <= 0.00) {
    if (regraGerarUmCentavo && temRescisao && !isConselheiroTutelar) {
      baseRealInss13 = 0.01
    } else {
      baseRealInss13 = 0.00
    }
  }
  
  def regraProcessamentoSelecao13Salario = processamentosSelecao.size() == 1 && processamentosSelecao.contains("DECIMO_TERCEIRO_SALARIO")
  if (regraProcessamentoSelecao13Salario && baseRealInss13 > 0.01) {
    baseRealInss13 -= valorDescontoPatronal13Salario
    vlor_bas = baseRealInss13
    baseRealInss = vlor_bas - diasSemDireito
  }
  
  // -------------------------- Coluna Valor INSS --------------------------
  
  vprf_mat = 0.00
  vprf_inss = 0.00
  if (tipoProcessamentoUtil.isDecimoTerceiroIntegral) {
    vprf_inss = descontadoSegurado13
  } else {
    if (isConselheiroTutelar) {
      if (pConselheiroSeparado == "NAO") {
        vprf_inss = descontadoSegurado
      } else {
        vprf_inss = descontadoSeguradoConselheiroMensal
      }
    } else {
      vprf_inss = descontadoSegurado
    }
    vprf_mat = getValorEventoFolha(folhas.id, ['INSSSOBHAUXMATNPAG'])
  }
  
  if (tipoProcessamentoUtil.isRescisaoIntegral) {
    if (temFerias && !temMensal) {
      vprf_inss += folhaFeriasIntegral.descontadoSegurado13
    }
  }
  
  valorINSS = vprf_inss + vprf_mat
  
  // -------------------------- Coluna Valor INSS 13º --------------------------
  valorINSS13 = valorpresc_aux
  
  // -------------------------- Coluna devolução INSS --------------------------
  devolucaoInss = devolucaoSegurado
  
  // -------------------------- Coluna Deduções --------------------------------
  deducoes = salarioMaternidade + salarioFamilia
  
  // -------------------------- Coluna SEST/SENAT --------------------------------
  valorSestSenat = folhas.totalSest + folhas.totalSenat
  
  // -------------------------- Coluna Base FGTS ------------------------------
  baseFgts = 0.00
  if (optanteFgts || tipoMatricula != 'AUTONOMO') {
    baseFgts = fgts + fgtsAvisoPrevio
  }
  
  if(!temRecolhimentoFgtsRescisaoIntegral){
    if (sefipEnum == "MENOR_APRENDIZ") {
      baseFgtsIncremental2Percento += baseFgts
    } else {
      baseFgtsIncremental += baseFgts
    }
  }
  
  // -------------------------- Coluna Base FGTS 13º --------------------------
  base3 = 0
  base4 = 0
  base5 = 0
  baseFgts13 = 0
  
  if (!optanteFgts || tipoMatricula == 'AUTONOMO' || !(tipoProcessamentoUtil.isMensalIntegral || tipoProcessamentoUtil.isMensalComplementar || tipoProcessamento != 'FERIAS' || tipoProcessamentoUtil.isRescisaoIntegral || tipoProcessamentoUtil.isDecimoTerceiroIntegral) || ((tipoProcessamentoUtil.isDecimoTerceiroAdiantamento || tipoProcessamentoUtil.isDecimoTerceiroIntegral) && pEmitirFgts13.equals('N'))) {
    baseFgts13 = 0
  } else {
    if (((tipoProcessamentoUtil.isMensalIntegral) || (tipoProcessamento == 'FERIAS')) || ((tipoProcessamentoUtil.isMensalComplementar && soma_ant) && ((temMensal) || (temFerias))) || (tipoProcessamentoUtil.isRescisaoIntegral) || (tipoProcessamentoUtil.isDecimoTerceiroIntegral)) {
      if (situacao == 'DEMITIDO' || situacao == 'INATIVO' || situacao == 'APOSENTADO') {
      //imprimir "Calculando FGTS 13 para matrícula em rescisão..."
        baseFgts13 = basepresc_fgts
        if (ad13sal > 0) {
          //imprimir "matricula possuí adiantamento (ad13sal): " + ad13sal
          baseFgts13 += ad13sal
        }
        if (sal13int > 0) {
          baseFgts13 += valorbase7_2
        }
      } else {
        //imprimir "Calculando FGTS 13 para matrícula ativa..."
        if (tipoProcessamentoUtil.isDecimoTerceiroIntegral || tipoProcessamentoUtil.isMensalIntegral || tipoProcessamentoUtil.isMensalComplementar || tipoProcessamentoUtil.isRescisaoIntegral || (tipoProcessamentoUtil.isFeriasInegral && ad13sal_ad == 0.00 && temMensal)) {
          if (tipoProcessamentoUtil.isDecimoTerceiroIntegral) {
            base3 = valorbase7_2
          } else {
            base3 = valorbase7_1 + valorbase7_2
          }
        } else {
          base3 = 0.00
        }
      }
      
      if (tipoProcessamentoUtil.isMensalIntegral && !(situacao == 'DEMITIDO' || situacao == 'INATIVO' || situacao == 'APOSENTADO')) {
        base4 = valorbase7_11
      } else {
        base4 = 0.00
      }
      if ((valorbase7_11 == 0.00) || (tipoProcessamentoUtil.isMensalComplementar && soma_ant)) {
        base5 = ad13sal_ad
      } else {
        base5 = 0.00
      }

      baseFgts13 += base3 + base4 + base5
    } else {
      baseFgts13 = 0
    }
  }
  // if (baseFgts13 == BigDecimal.ZERO && optanteFgts) {
  //   baseFgts13 = valorbase7_2
  // }
  
  if(!temRecolhimentoFgtsRescisaoIntegral){
    if (sefipEnum == "MENOR_APRENDIZ") {
      baseFgts13Incremental2Percento += baseFgts13
    } else {
      baseFgts13Incremental += baseFgts13
    }
  }
  
  // -------------------------- Coluna Valor FGTS --------------------------
  valorFgts13 = 0.00
  valorFgts = 0.00
  valor1 = 0.00
  valor2 = 0.00
  valor3 = 0.00
  valor4 = 0.00
  valor5 = 0.00
  valor6 = 0.00
  valor7 = 0.00
  valorFGTS13SAL = 0.00
  valorDEVFGTS = 0.00
  if (!tipoProcessamentoUtil.isDecimoTerceiroIntegral || (classifeve2_1 > 0) || (optanteFgts == true)) {
    valorFgts = classifeve2_1
    
  }
  if (!optanteFgts || tipoMatricula == 'AUTONOMO' || !(tipoProcessamentoUtil.isMensalIntegral || tipoProcessamentoUtil.isMensalComplementar || tipoProcessamento != 'FERIAS' || tipoProcessamentoUtil.isRescisaoIntegral || tipoProcessamentoUtil.isDecimoTerceiroIntegral) || ((tipoProcessamentoUtil.isDecimoTerceiroAdiantamento || tipoProcessamentoUtil.isDecimoTerceiroIntegral) && pEmitirFgts13.equals('N'))) {
    valorFgts13 = 0
  } else {
    if ((tipoProcessamento == 'MENSAL') || ((tipoProcessamentoUtil.isMensalComplementar && soma_ant) && ((temMensal) || (temFerias))) || (tipoProcessamentoUtil.isRescisaoIntegral) || (tipoProcessamentoUtil.isDecimoTerceiroIntegral)) {
      if (situacao == 'DEMITIDO' || situacao == 'INATIVO' || situacao == 'APOSENTADO') {
        valorFGTS13SAL += getValorEventoFolha(folhas.id, ['FGTS13SAL'])
        valorDEVFGTS += folhas.devolucaoFgts13Salario
        
        if (valorFGTS13SAL > 0) {
          valor1 = valorFGTS13SAL + valorDEVFGTS
        }
        
        if (ad13sal > 0) {
          valor2 = classifeve3_1
        }
        
        if (sal13int > 0) {
          valor3 = classifeve3_2
        }
        
        valorFgts13 += valor1 + valor2 + valor3
      } else {
        
        if (tipoProcessamentoUtil.isMensalIntegral || (tipoProcessamentoUtil.isMensalComplementar && soma_ant) || tipoProcessamentoUtil.isRescisaoIntegral || (tipoProcessamentoUtil.isFeriasInegral && ad13sal_ad == 0.00 && temMensal)) {
          valor4 = classifeve3_1 + classifeve3_2
        }
      }
      
      if (tipoProcessamentoUtil.isMensalIntegral) {
        valor5 = classifeve3_11
      }
      if ((classifeve3_11 == 0.00 && !tipoProcessamentoUtil.isRescisaoIntegral) || tipoProcessamentoUtil.isMensalComplementar) {
        valor6 += getValorEventoFolha(folhas.id, ['FGTS13SAL'])
      }
      if (temFerias) {
        valor7 += getValorEventoFolha(idFerias, ['FGTS13SAL']) //Adicionado pelo incidente DE-14255 (BTHSC-31509). Caso vier incidentes futuros de valor duplicado, é necessário alterar a regra da função, para aceitar um parametro novo de eventos de replicas. Pegando nesse caso somente os "false"
      }
      
      valorFgts13 += valor4 + valor5 + valor6 + valor7
    } else {
      
      valorFgts13 = 0
    }
  }
  
  valorTotalFgtsArecolher = 0.0
  valorTotalFgts = valorFgts + valorFgts13  
  valorTotalFgts = Numeros.trunca(valorTotalFgts, 2)
  valorTotalFgtsRecolhido = temRecolhimentoFgtsRescisaoIntegral ? valorFgts + valorFgts13 : 0.00
  valorTotalFgtsRecolhido = Numeros.trunca(valorTotalFgtsRecolhido, 2)
  
  if(!temRecolhimentoFgtsRescisaoIntegral){
    valorTotalFgtsArecolher = valorTotalFgts
    if (sefipEnum == "MENOR_APRENDIZ") {
      vlFgtsIncremental2Percento += valorTotalFgts
    } else {
      vlFgtsIncremental += valorTotalFgts
    }
  }
  // ===================================================== QUADRO DE RESUMO DE INFORMAÇÕES PARA O CÁLCULO DO VALOR DEVIDO À PREVIDÊNCIA SOCIAL =====================================================
  // imprimir "baseRealInss: "+baseRealInss
  //  imprimir "baseRealInss13: "+baseRealInss13
  //   imprimir "valorINSS: "+valorINSS
  //  imprimir "valorINSS13: "+valorINSS13
  // ************************** Base de cálculo da previdência Social **************************
  baseprevsoc = baseRealInss + baseRealInss13
  baseprevsocSegurado = 0
  baseprevsocAutonomo = 0
  
  if ( (tipoMatricula != 'AUTONOMO') && (!isConselheiroTutelar && !isEstagio902) ) {
    baseprevsocSegurado = baseprevsoc
  } else {
    baseprevsocAutonomo = baseprevsoc
  }
  
  // ************************** Contribuição descontada dos funcionários **********************
  totalDescSegurado = valorINSS + valorINSS13
  
  // ************************** Valor de outras entidades SEST + SENAT ************************
  // valorSestSenat (Esse totalizador foi tratado no Jasper)
  
  // ************************** Devolução da contribuição descontada a maior: *****************
  // devolucaoInss (Esse totalizador foi tratado no Jasper)
  
  // ************************** Aposentadoria especial ****************************************
  baseCalc15 = 0.00
  totalCalc15 = 0.00
  baseCalc20 = 0.00
  totalCalc20 = 0.00
  baseCalc25 = 0.00
  totalCalc25 = 0.00
  totalAposentEspecial = 0.00
  salarreal = vlor_bas - diasSemDireito
  
  if (ocorrenciaSefip == 'EXPOSTO_APOSENTADORIA_15_ANOS') {
    baseCalc15 = baseRealInss + baseRealInss13
    totalCalc15 = (baseCalc15 * 12) / 100
    totalCalc15 = Numeros.trunca(totalCalc15, 2)
  }
  if (ocorrenciaSefip == 'EXPOSTO_APOSENTADORIA_20_ANOS') {
    baseCalc20 = baseRealInss + baseRealInss13
    totalCalc20 = (baseCalc20 * 9) / 100
    totalCalc20 = Numeros.trunca(totalCalc20, 2)
  }
  if (ocorrenciaSefip == 'EXPOSTO_APOSENTADORIA_25_ANOS') {
    baseCalc25 = baseRealInss + baseRealInss13
    totalCalc25 = (baseCalc25 * 6) / 100
    totalCalc25 = Numeros.trunca(totalCalc25, 2)
  }
  totalAposentEspecial = totalCalc15 + totalCalc20 + totalCalc25
  
  //************************** Valor dos encargos patronais **************************************
  patronal = 0.00
  patronal = baseprevsoc * (percentualInssEmpregador / 100)
  patronal = Numeros.trunca(patronal, 2)
  
  // ************************** Valor dos encargos patronais RAT até 01/2003 *********************
  EncargosRat = 0.00
  if (competenciaFiltro.before(Datas.data(2003, 1, 1)) && (sefipEnum == 'CONTRATO_PRAZO_DETERMINADO')) {
    EncargosRat = baseprevsoc
  }
  
  // ************************** Valor dos encargos patronais  RAT x FAP **************************
  
  if ((tipoMatricula != 'AUTONOMO') && (!competenciaFiltro.before(Datas.data(2010, 1, 1))) && (!isConselheiroTutelar && !isEstagio902)) {
    EncargosRatXFap = baseprevsoc
    PercentualRatXFap = percentualGilRat * fap
  } else {
    EncargosRatXFap = 0.00
    PercentualRatXFap = percentualGilRat * fap
  }
  
  // *************************** Valor total encargos patronais **************************
  imprimir "*************************** Valor total encargos patronais **************************"
  totalEncargosPatronais = 0.00
  descontoFilantropia = 0.00
  descontoFilantropia = (EncargosRatXFap + EncargosRat + patronal + totalAposentEspecial) * (percentualIsencaoFilantropia / 100)
  descontoFilantropia = Numeros.trunca(descontoFilantropia, 2)
  
  totalEncargosPatronais = (EncargosRatXFap + EncargosRat + patronal + totalAposentEspecial) - descontoFilantropia
  totalEncargosPatronais = Numeros.trunca(totalEncargosPatronais, 2)
  imprimir "EncargosRatXFap: " + EncargosRatXFap
  imprimir "EncargosRat: " +  EncargosRat
  imprimir "patronal: " + patronal 
  imprimir "totalAposentEspecial: " + totalAposentEspecial
  imprimir "percentualIsencaoFilantropia: " + percentualIsencaoFilantropia 
  imprimir "descontoFilantropia: " + descontoFilantropia
  imprimir "totalEncargosPatronais: " + totalEncargosPatronais
  
  // ************************** Valor de outras entidades até 01/2003 - Terceiros (categoria 4) 0,00% **************************
  // Inicialmente não será atendido no cloud
  vlrOutrasEntidades2003 = 0.00
  
  // ************************** Valor de outras entidades - Terceiros (demais categorias ) 0,00% *******************************
  totalAutonomo = 0
  totalCat4 = 0
  vlrOutrasEntidades = 0
  if (alicotaTerceiros) {
    if (tipoMatricula == 'AUTONOMO') {
      totalAutonomo = salarreal + bins13_aux
    }
    
    vlrOutrasEntidades = (baseprevsoc - totalAutonomo) * (alicotaTerceiros / 100)
    vlrOutrasEntidades = Numeros.trunca(vlrOutrasEntidades, 2)
  }
  
  //  ************************** Valor total de outras entidades **************************************************************
  totalOutrasEntidades = 0
  descontoOutrasEntidades = (vlrOutrasEntidades + vlrOutrasEntidades2003) * (percentualIsencaoFilantropia / 100)
  descontoOutrasEntidades = Numeros.trunca(descontoOutrasEntidades, 2)
  
  totalOutrasEntidades = (vlrOutrasEntidades + vlrOutrasEntidades2003) - descontoOutrasEntidades
  totalOutrasEntidades = Numeros.trunca(totalOutrasEntidades, 2)
  
  // ===================================================== QUADRO RESUMO DE INFORMAÇÕES PARA O CÁLCULO DO VALOR À RECOLHER DE FGTS =====================================================
  //  +++++++++++++++++++++++  Coluna Base de Calculo +++++++++++++++++++++++++
  //Base de Calculo(todas)
  baseRecolherTd = 0
  baseRecolhidoTd = 0
  if (((optanteFgts == true) && (sefipEnum != 'MENOR_APRENDIZ')) && ((sefipEnum != 'CONTRATO_PRAZO_DETERMINADO') || ((sefipEnum == 'CONTRATO_PRAZO_DETERMINADO') && (!competenciaFiltro.before(Datas.data(2003, 01, 01)))))) {
    
    if (temRecolhimentoFgtsRescisaoIntegral && !temFolha13) {
      baseRecolherTd = 0.0
      baseRecolhidoTd = baseFgts + baseFgts13
    } else {
      baseRecolherTd = temRecolhimentoFgtsRescisaoIntegral ? baseFgts13 : baseFgts + baseFgts13
      baseRecolhidoTd = temRecolhimentoFgtsRescisaoIntegral ? baseFgts : 0.0
    }
  }
  
  //Base de Calculo (Categoria 7)
  baseRecolherCat7 = 0
  baseRecolhidoCat7 = 0
  if ((((sefipEnum == 'CONTRATO_PRAZO_DETERMINADO') && (competenciaFiltro.before(Datas.data(2003, 01, 01)))) || (sefipEnum == 'MENOR_APRENDIZ')) && (optanteFgts == true)) {
    baseRecolherCat7 = temRecolhimentoFgtsRescisaoIntegral ? baseFgts13 : baseFgts + baseFgts13
    baseRecolhidoCat7 = baseRecolherCat7 + baseFgts13
  }
  
  //  +++++++++++++++++++++++  Coluna Valor do depósito +++++++++++++++++++++++
  //Valor do depósito(todos)
  valorDepTd = 0
  valorDepRecolhidoTd = 0
  if (((sefipEnum != 'CONTRATO_PRAZO_DETERMINADO') && (sefipEnum != 'MENOR_APRENDIZ')) || ((sefipEnum == 'CONTRATO_PRAZO_DETERMINADO') && (!competenciaFiltro.before(Datas.data(2003, 01, 01))))) {
    valorDepTd = valorTotalFgtsArecolher
    valorDepRecolhidoTd = valorTotalFgtsRecolhido
  }
  
  //Valor do depósito(Categoria 7)
  valorDepCat7 = 0
  valorDepRecolhidoCat7 = 0
  if (((sefipEnum == 'CONTRATO_PRAZO_DETERMINADO') && (competenciaFiltro.before(Datas.data(2003, 01, 01)))) || (sefipEnum == 'MENOR_APRENDIZ')) {
    valorDepCat7 = valorTotalFgts
    valorDepRecolhidoCat7 = valorTotalFgtsRecolhido
  }
  
  //  +++++++++++++++++++++++  Coluna Contrib. Social +++++++++++++++++++++++
  //Contrib. Social(todos)
  contribSocialTd = 0
  contribSocialRecolhidoTd = 0
  if (competenciaFiltro.before(Datas.data(2007, 01, 01))) {
    contribSocialTd = (baseRecolherTd * 0.085) - valorDepTd
    contribSocialTd = Numeros.trunca(contribSocialTd, 2)
    contribSocialRecolhidoTd = (baseRecolhidoTd * 0.085) - valorDepTd
    contribSocialRecolhidoTd = Numeros.trunca(contribSocialRecolhidoTd, 2)
  }
  
  //Contrib. Social(categoria 7)
  contribSocialCat7 = 0
  contribSocialRecolhidoCat7 = 0
  if (competenciaFiltro.before(Datas.data(2007, 01, 01))) {
    contribSocialCat7 = (baseRecolherCat7 * 0.025) - valorDepCat7
    contribSocialCat7 = Numeros.trunca(contribSocialCat7, 2)
    contribSocialRecolhidoCat7 = (baseRecolhidoCat7 * 0.025) - valorDepCat7
    contribSocialRecolhidoCat7 = Numeros.trunca(contribSocialRecolhidoCat7, 2)
  }
  
  //  +++++++++++++++++++++++  Coluna Enc. Contrib. Social ++++++++++++++++++
  //Enc. Contrib. Social(todos)
  encargoSocialTd = 0
  encargoSocialRecolhidoTd = 0
  if (coefAtrasoFgts != 0) {
    encargoSocialTd = ((baseRecolherTd * coefAtrasoFgts) - valorDepTd) / 16
    encargoSocialTd = Numeros.trunca(encargoSocialTd, 2)
    encargoSocialRecolhidoTd = ((baseRecolhidoTd * coefAtrasoFgts) - valorDepTd) / 16
    encargoSocialRecolhidoTd = Numeros.trunca(encargoSocialRecolhidoTd, 2)
  }
  
  //Enc. Contrib. Social(categoria 7)
  encargoSocialCat7 = 0
  encargoSocialRecolhidoCat7 = 0
  if (coefAtrasoFgts != 0) {
    encargoSocialCat7 = ((baseRecolherCat7 * coefAtrasoFgts) * 0.25) - (valorDepCat7 / 4)
    encargoSocialCat7 = Numeros.trunca(encargoSocialCat7, 2)
    encargoSocialRecolhidoCat7 = ((baseRecolhidoCat7 * coefAtrasoFgts) * 0.25) - (valorDepCat7 / 4)
    encargoSocialRecolhidoCat7 = Numeros.trunca(encargoSocialRecolhidoCat7, 2)
  }
  
  //  +++++++++++++++++++++++  Coluna Valor JAM / Multa dep +++++++++++++++++
  //Valor JAM/Multadep(Todos)
  valorJamTd = 0
  valorJamRecolhidoTd = 0
  if (coefAtrasoFgts != 0) {
    valorJamTd = (baseRecolherTd * coefAtrasoFgts) * (1.0625) - valorDepTd - contribSocialTd - encargoSocialTd
    valorJamTd = Numeros.trunca(valorJamTd, 2)
    valorJamRecolhidoTd = (baseRecolhidoTd * coefAtrasoFgts) * (1.0625) - valorDepTd - contribSocialTd - encargoSocialTd
    valorJamRecolhidoTd = Numeros.trunca(valorJamRecolhidoTd, 2)
  }
  
  //Valor JAM/Multadep(categoria 7)
  valorJamCat7 = 0
  valorJamRecolhidoCat7 = 0
  if (coefAtrasoFgts != 0) {
    valorJamCat7 = (baseRecolherCat7 * coefAtrasoFgts) * (0.3125) - valorDepCat7 - contribSocialCat7 - encargoSocialCat7
    valorJamCat7 = Numeros.trunca(valorJamCat7, 2)
    valorJamRecolhidoCat7 = (baseRecolhidoCat7 * coefAtrasoFgts) * (0.3125) - valorDepCat7 - contribSocialCat7 - encargoSocialCat7
    valorJamRecolhidoCat7 = Numeros.trunca(valorJamRecolhidoCat7, 2)
  }
  
  //  +++++++++++++++++++++++  Coluna Total a recolher ++++++++++++++++++++++
  //Total a recolher(Todos)
  totalRecolherTd = valorDepTd + valorJamTd + contribSocialTd + encargoSocialTd
  totalRecolhidoTd = valorDepRecolhidoTd + valorJamRecolhidoTd + contribSocialRecolhidoTd + encargoSocialRecolhidoTd
  
  //Total a recolher(categoria 7)
  totalRecolherCat7 = (((valorDepCat7 + contribSocialCat7) - valorJamCat7) - encargoSocialCat7)
  totalRecolhidoCat7 = (((valorDepRecolhidoCat7 + contribSocialCat7) - valorJamRecolhidoCat7) - encargoSocialRecolhidoCat7)
  
  //Facilitar alteração futura sem presicar ajustar campos relatório
  if (!recolhidoFGTS) {
    //definir RECOLHIDO FGTS igual ao RECOLHER
    baseRecolhidoTd = 0.0
    baseRecolhidoCat7 = 0.0
    valorJamRecolhidoTd = 0.0
    valorJamRecolhidoCat7 = 0.0
    encargoSocialRecolhidoTd = 0.0
    encargoSocialRecolhidoCat7 = 0.0
    contribSocialRecolhidoTd = 0.0
    contribSocialRecolhidoCat7 = 0.0
    valorDepRecolhidoTd = 0.0
    valorDepRecolhidoCat7 = 0.0
    totalRecolhidoTd = 0.0
    totalRecolhidoCat7 = 0.0
  }
  
  // ===================================================== QUADRO RESUMO GERAL DE INFORMAÇÕES PARA O CÁLCULO DO VALOR TOTAL À RECOLHER DE FGTS =====================================================
  //  ************************** Coluna Base de Calculo ****************************
  //Base de Calculo(todas)
  baseCalcResumoTd = 0
  
  if (((optanteFgts == true) && (sefipEnum != 'MENOR_APRENDIZ')) && ((sefipEnum != 'CONTRATO_PRAZO_DETERMINADO') || ((sefipEnum == 'CONTRATO_PRAZO_DETERMINADO') && (!competenciaFiltro.before(Datas.data(2003, 01, 01)))))) {
    baseCalcResumoTd = baseFgts + baseFgts13
  }
  
  //Base de Calculo (Categoria 7)
  baseCalcResumoCat7 = 0
  if ((((sefipEnum == 'CONTRATO_PRAZO_DETERMINADO') && (competenciaFiltro.before(Datas.data(2003, 01, 01)))) || (sefipEnum == 'MENOR_APRENDIZ')) && (optanteFgts == true)) {
    baseCalcResumoCat7 = baseFgts + baseFgts13
  }
  
  //  ************************** Coluna Valor do deposito **************************
  //Valor do deposito (todas)
  valorDepResumoTd = 0
  if (((sefipEnum != 'MENOR_APRENDIZ') && (sefipEnum != 'CONTRATO_PRAZO_DETERMINADO')) || ((sefipEnum == 'CONTRATO_PRAZO_DETERMINADO') && (!competenciaFiltro.before(Datas.data(2003, 01, 01))))) {
    valorDepResumoTd = valorFgts + valorFgts13
  }
  
  //Valor do deposito (Categoria 7)
  valorDepResumoCat7 = 0
  if ((sefipEnum == 'CONTRATO_PRAZO_DETERMINADO') && (competenciaFiltro.before(Datas.data(2003, 01, 01))) || (sefipEnum == 'MENOR_APRENDIZ')) {
    valorDepResumoCat7 = valorTotalFgts
  }
  
  //  ****************************** Coluna Contrib. Social ************************
  //Contrib. Social(todos)
  contribSocResumoTd = 0
  if (competenciaFiltro.before(Datas.data(2007, 01, 01))) {
    contribSocResumoTd = (baseCalcResumoTd * 0.085) - valorDepResumoTd
    contribSocResumoTd = Numeros.trunca(contribSocResumoTd, 2)
  }
  
  //Contrib. Social(categoria 7)
  contribSocResumoCat7 = 0
  if (competenciaFiltro.before(Datas.data(2007, 01, 01))) {
    contribSocResumoCat7 = (baseCalcResumoCat7 * 0.025) - valorDepResumoCat7
    contribSocResumoCat7 = Numeros.trunca(contribSocResumoCat7, 2)
  }
  
  //  ****************************** Coluna Enc. Contrib. Social *******************
  //Enc. Contrib. Social(todos)
  encargoSocResumoTd = 0
  if (coefAtrasoFgts != 0) {
    encargoSocResumoTd = ((baseCalcResumoTd * coefAtrasoFgts) - valorDepResumoTd) / 16
    encargoSocResumoTd = Numeros.trunca(encargoSocResumoTd, 2)
  }
  
  //Enc. Contrib. Social(categoria 7)
  encargoSocResumoCat7 = 0
  if (coefAtrasoFgts != 0) {
    encargoSocResumoCat7 = ((baseCalcResumoCat7 * coefAtrasoFgts) * 0.25) - (valorDepResumoCat7 / 4)
    encargoSocResumoCat7 = Numeros.trunca(encargoSocResumoCat7, 2)
  }
  
  //  ************************ Coluna Valor JAM / Multa dep ************************
  //Valor JAM/Multadep(Todos)
  valorResumoJamTd = 0
  if (coefAtrasoFgts != 0) {
    valorResumoJamTd = (baseCalcResumoTd * coefAtrasoFgts) * (1.0625) - valorDepResumoTd - contribSocResumoTd - encargoSocResumoTd
    valorResumoJamTd = Numeros.trunca(valorResumoJamTd, 2)
  }
  
  //Valor JAM/Multadep(categoria 7)
  valorResumoJamCat7 = 0
  if (coefAtrasoFgts != 0) {
    valorResumoJamCat7 = (baseCalcResumoCat7 * coefAtrasoFgts) * (0.3125) - valorDepResumoCat7 - contribSocResumoCat7 - encargoSocResumoCat7
    valorResumoJamCat7 = Numeros.trunca(valorResumoJamCat7, 2)
  }
  
  //  ************************ Coluna Total a recolher *****************************
  //Total a recolher(Todos)
  totalResumoTd = valorDepResumoTd + valorResumoJamTd + contribSocResumoTd + encargoSocResumoTd
  
  //Total a recolher(categoria 7)
  totalResumoCat7 = valorDepResumoCat7 + contribSocResumoCat7 + valorResumoJamCat7 + encargoSocResumoCat7
  
  //  ************************ Lista de distribuição de centavos *****************************
  if (optanteFgts) {
    
    temBaseParaEntrarNaLista = fgts + fgtsAvisoPrevio + fgts13Salario
    if (temBaseParaEntrarNaLista && !temRecolhimentoFgtsRescisaoIntegral) {
      if (sefipEnum == "MENOR_APRENDIZ") {
        listaPisDoisPorcento << [id: matriculaId, numeroPis: numeroPis]
      }
      if (sefipEnum != "MENOR_APRENDIZ") {
        listaPisOitoPorcento << [id: matriculaId, numeroPis: numeroPis]
      }
    }
  }
  
  //  ----------------------- Ordenação dos dados para quebra ------------------
  retornoLista << [
    secretariaNumero: secretariaNumero, 
    numeroPis: numeroPis, 
    organogramaNumero: organogramaNumero, 
    grupoFuncionalId: grupoFuncionalId, 
    tipoMatricula: tipoMatricula, 
    contribuintePrevidenciaFederal: previdenciaFederal, 
    nivelOrganograma: nivelOrganograma, 
    sefipEnum: sefipEnum, 
    matriculaId: matriculaId, 
    codigoMatricula: codigoMatricula, 
    contrato: contrato, 
    nome: nomeSocial ?: nome, 
    sefip: sefip, 
    inss: inss, 
    inss13Salario: inss13Salario, 
    abatimentoInss: abatimentoInss, 
    fgts: fgts, 
    fgts13Salario: fgts13Salario, 
    codigoTerceiros: codigoTerceiros, 
    cnae: cnae, 
    descontadoSegurado: descontadoSegurado, 
    fpas: fpas, 
    codigoGps: codigoGps, 
    cnpj: cnpj, 
    salarioFamilia: salarioFamilia, 
    salarioMaternidade: salarioMaternidade, 
    descontadoSegurado13: descontadoSegurado13, 
    codigoGpsAutonomo: codigoGpsAutonomo, 
    aliquotaFgts: aliquotaFgts, 
    valorFGTS: valorFGTS, 
    devolucaoSegurado: devolucaoSegurado, 
    excedenteInss: excedenteInss, 
    ocorrenciaSefip: ocorrenciaSefip, 
    baseCalc15: baseCalc15, 
    baseCalc20: baseCalc20, 
    baseCalc25: baseCalc25, 
    totalCalc15: totalCalc15, 
    totalCalc20: totalCalc20, 
    totalCalc25: totalCalc25, 
    percentualInssEmpregador: percentualInssEmpregador, 
    percentualInssEmpregadorAutonomo: percentualInssEmpregadorAutonomo, 
    patronal: patronal, 
    EncargosRat: EncargosRat, 
    EncargosRatXFap: EncargosRatXFap, 
    PercentualRatXFap: PercentualRatXFap, 
    percentualGilRat: percentualGilRat, 
    fap: fap, 
    percentualIsencaoFilantropia: percentualIsencaoFilantropia, 
    totalAposentEspecial: totalAposentEspecial, 
    totalEncargosPatronais: totalEncargosPatronais, 
    salFamMat: salFamMat, 
    totalDescSegurado: totalDescSegurado, 
    vlor_bas: vlor_bas, 
    excendenteTeto: excendenteTeto, 
    diasSemDireito: diasSemDireito, 
    baseRealInss: baseRealInss, 
    baseRealInss13: baseRealInss13, 
    valorINSS: valorINSS, 
    valorINSS13: valorINSS13, 
    devolucaoInss: devolucaoInss, 
    deducoes: deducoes, 
    valorSestSenat: valorSestSenat, 
    baseFgts: baseFgts, 
    baseFgts13: baseFgts13, 
    valorTotalFgts: valorTotalFgts, 
    baseprevsoc: baseprevsoc, 
    baseprevsocSegurado: baseprevsocSegurado, 
    baseprevsocAutonomo: baseprevsocAutonomo, 
    vlrOutrasEntidades2003: vlrOutrasEntidades2003, 
    vlrOutrasEntidades: vlrOutrasEntidades, 
    alicotaTerceiros: alicotaTerceiros, 
    totalOutrasEntidades: totalOutrasEntidades,
    baseRecolherTd: baseRecolherTd,
    baseRecolherCat7: baseRecolherCat7, 
    valorDepTd: valorDepTd, 
    valorDepCat7: valorDepCat7, 
    contribSocialTd: contribSocialTd, 
    contribSocialCat7: contribSocialCat7, 
    encargoSocialTd: encargoSocialTd, 
    encargoSocialCat7: encargoSocialCat7, 
    valorJamTd: valorJamTd, 
    valorJamCat7: valorJamCat7, 
    totalRecolherTd: totalRecolherTd, 
    totalRecolherCat7: totalRecolherCat7,
    baseRecolhidoTd: baseRecolhidoTd, 
    baseRecolhidoCat7: baseRecolhidoCat7, 
    valorDepRecolhidoTd: valorDepRecolhidoTd, 
    valorDepRecolhidoCat7: valorDepRecolhidoCat7, 
    contribSocialRecolhidoTd: contribSocialRecolhidoTd, 
    contribSocialRecolhidoCat7: contribSocialRecolhidoCat7, 
    encargoSocialRecolhidoTd: encargoSocialRecolhidoTd, 
    encargoSocialRecolhidoCat7: encargoSocialRecolhidoCat7, 
    valorJamRecolhidoTd: valorJamRecolhidoTd, 
    valorJamRecolhidoCat7: valorJamRecolhidoCat7, 
    totalRecolhidoTd: totalRecolhidoTd, 
    totalRecolhidoCat7: totalRecolhidoCat7,
    baseCalcResumoTd: baseCalcResumoTd, 
    baseCalcResumoCat7: baseCalcResumoCat7, 
    valorDepResumoTd: valorDepResumoTd, 
    valorDepResumoCat7: valorDepResumoCat7, 
    contribSocResumoTd: contribSocResumoTd, 
    contribSocResumoCat7: contribSocResumoCat7, 
    encargoSocResumoTd: encargoSocResumoTd, 
    encargoSocResumoCat7: encargoSocResumoCat7, 
    valorResumoJamTd: valorResumoJamTd, 
    valorResumoJamCat7: valorResumoJamCat7, 
    totalResumoTd: totalResumoTd, 
    totalResumoCat7: totalResumoCat7, 
    quebraAliquota: quebraAliquota, 
    organograma: organograma, 
    grupoFuncional: grupoFuncional, 
    secretaria: secretaria, 
    tipoProcessamentoString: tipoProcessamentoString, 
    subTipoProcessamentoString: subTipoProcessamentoString, 
    competenciaFiltro: competenciaFiltro, 
    quebraCampo: quebraCampo, 
    descricaoQuebra: descricaoQuebra, 
    quebraCodigo: quebraCodigo]
  
  // ===================================================== FIM DO PERCORRER PRINCIPAL =====================================================
}

def getMapEventosFolhas(folhasIds) {
  dadosFolha.buscaEventosDeFolhas(campos: "folhaId, id, valorCalculado,classificacaoEvento", parametros: [folhasIds: folhasIds.join(',')]).each { 
    if (!mapaEventosDaFolha[it.folhaId]) {
      mapaEventosDaFolha[it.folhaId] = [it]  
    } else {
      mapaEventosDaFolha[it.folhaId] << it  
    }
  }
}

def getValorComposicaoBase(campos, idFolha, criterio) {
  def valor = 0.00;
  dadosFolha.buscaComposicoesBasesFolha(campos: campos, parametros: [idFolha: idFolha], criterio: criterio).each() { item ->
    valor += item.valor
  }
  return valor;
}

def getValorEventoFolha(identificadorFolha, criterio) {
  def valor = 0.00;
  if (identificadorFolha) {
    valor = eventosFolha.findAll { it.id.toInteger() == identificadorFolha.toInteger() }.dado.sum(0, { b -> criterio.contains(b.classificacaoEvento) ? b.valorCalculado : 0 })
  }
  return valor;
}

def getFolha(List dadosRemuneracoes, tipoProcessamento, subTipoProcessamento) {
  
  def folha = dadosRemuneracoes.find { it ->
    if (it.tipoProcessamento == tipoProcessamento && it.subTipoProcessamento == subTipoProcessamento) {
      return true;
    }
  }
  
  if (folha) {
    return folha
  }
  
  return [:];
}

mapaAfastamentoSemRecisao
mapaAfastamentoComRecisao
// ------------ Desconto patronal de auxilio maternidade  ---------
def getGerarComAfastamentoDescPatronal(categoriaTrabalhador, mensalIntegral, mensalComplementar, rescisaoIntegral, rescisaoComplementar, decimoTerceiroIntegral, competenciaFiltro, situacao, matriculaId) {
  if (decimoTerceiroIntegral) {
    if (competenciaFiltro.before(Datas.data(2015, 12, 01))) {
      return false
    }
  } else {
    if (competenciaFiltro.before(Datas.data(2015, 11, 01))) {
      return false
    }
  }
  
  def categoriaTrabalhadorPermitida = ["01", "04", "07", "12", "19", "20", "21"].contains(categoriaTrabalhador)
  
  if (categoriaTrabalhadorPermitida) {
    if (mensalIntegral || mensalComplementar || rescisaoIntegral || rescisaoComplementar) {
      if (rescisaoIntegral) {
        afastamentos = mapaAfastamentoComRecisao[matriculaId]
      } else {
        afastamentos = mapaAfastamentoSemRecisao[matriculaId]
      }
      
      if (afastamentos) {
        return true
      }
    }
    if (decimoTerceiroIntegral) {
      return true
    }
  }
  return false
}

def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{ itemPessoa -> itemPessoa.nomeSocial }.join(',')
  return nomeSocial
}

def getAfastamento(competenciaFiltro, matriculaId, rescisaoIntegral) {  
  def filtroAfastamento = CommonsSefip.getCriarFiltroBuscarAfastamentos(competenciaFiltro, matriculaId, rescisaoIntegral)
  return afastamento.busca(campos: "tipoAfastamento.classificacao, inicioAfastamento", criterio: filtroAfastamento, ordenacao: "id").collect { it }
}

//----- Ordenação lista ----
if (quebra.toString() in ['grupoFuncional', 'organogramaNivel3', 'vinculoEmpregaticio', 'lotacaoFisica', 'cargo']) {
  if (ordenar == 'codigo') {
    if (ordemGeral == 'codigo') {
      sorted = retornoLista.sort { o1, o2 -> o1.quebraCodigo <=> o2.quebraCodigo ?: o1.quebraAliquota <=> o2.quebraAliquota ?: o1.codigoMatricula <=> o2.codigoMatricula }
    } else if (ordemGeral == 'nome') {
      sorted = retornoLista.sort { o1, o2 -> o1.quebraCodigo <=> o2.quebraCodigo ?: o1.quebraAliquota <=> o2.quebraAliquota ?: o1.nome <=> o2.nome }
    } else {
      sorted = retornoLista.sort { o1, o2 -> o1.quebraCodigo <=> o2.quebraCodigo ?: o1.quebraAliquota <=> o2.quebraAliquota ?: o1.numeroPis <=> o2.numeroPis }
    }
  } else {
    if (ordemGeral == 'codigo') {
      sorted = retornoLista.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.quebraAliquota <=> o2.quebraAliquota ?: o1.codigoMatricula <=> o2.codigoMatricula }
    } else if (ordemGeral == 'nome') {
      sorted = retornoLista.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.quebraAliquota <=> o2.quebraAliquota ?: o1.nome <=> o2.nome }
    } else {
      sorted = retornoLista.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.quebraAliquota <=> o2.quebraAliquota ?: o1.numeroPis <=> o2.numeroPis }
    }
  }
} else if (quebra == 'secretaria') {
  if (ordenar == 'codigo') {
    if (ordemGeral == 'codigo') {
      sorted = retornoLista.sort { o1, o2 -> o1.quebraAliquota <=> o2.quebraAliquota ?: o2.secretariaNumero <=> o1.secretariaNumero ?: o1.codigoMatricula <=> o2.codigoMatricula }
    } else if (ordemGeral == 'nome') {
      sorted = retornoLista.sort { o1, o2 -> o1.quebraAliquota <=> o2.quebraAliquota ?: o2.secretariaNumero <=> o1.secretariaNumero ?: o1.nome <=> o2.nome }
    } else {
      sorted = retornoLista.sort { o1, o2 -> o1.quebraAliquota <=> o2.quebraAliquota ?: o2.secretariaNumero <=> o1.secretariaNumero ?: o1.numeroPis <=> o2.numeroPis }
    }
  } else {
    if (ordemGeral == 'codigo') {
      sorted = retornoLista.sort { o1, o2 -> o1.quebraAliquota <=> o2.quebraAliquota ?: o1.secretaria <=> o2.secretaria ?: o1.codigoMatricula <=> o2.codigoMatricula }
    } else if (ordemGeral == 'nome') {
      sorted = retornoLista.sort { o1, o2 -> o1.quebraAliquota <=> o2.quebraAliquota ?: o1.secretaria <=> o2.secretaria ?: o1.nome <=> o2.nome }
    } else {
      sorted = retornoLista.sort { o1, o2 -> o1.quebraAliquota <=> o2.quebraAliquota ?: o1.secretaria <=> o2.secretaria ?: o1.numeroPis <=> o2.numeroPis }
    }
  }
} else {
  if (ordemGeral == 'codigo') {
    sorted = retornoLista.sort { o1, o2 -> o1.quebraAliquota <=> o2.quebraAliquota ?: o1.codigoMatricula <=> o2.codigoMatricula }
  } else if (ordemGeral == 'nome') {
    sorted = retornoLista.sort { o1, o2 -> o1.quebraAliquota <=> o2.quebraAliquota ?: o1.nome <=> o2.nome }
  } else {
    sorted = retornoLista.sort { o1, o2 -> o1.quebraAliquota <=> o2.quebraAliquota ?: o1.numeroPis <=> o2.numeroPis }
  }
}

// ------------- Distribuição da Diferença FGTS ordenado por Aliquota e PIS -------------
if (pRegraDistribuicao == "SIM") {
  //diferença em centavos
  
  difValorFgtsOitoPorcento = Numeros.trunca(((baseFgtsIncremental + baseFgts13Incremental) * (8) / 100) - vlFgtsIncremental, 2)
  difValorFgtsDoisPorcento = Numeros.trunca(((baseFgtsIncremental2Percento + baseFgts13Incremental2Percento) * (2) / 100) - vlFgtsIncremental2Percento, 2)
  
  //ordena a lista pelo numero do PIS
  listaPis8Sorted = listaPisOitoPorcento.sort { a, b -> a.numeroPis <=> b.numeroPis }
  listaPis2Sorted = listaPisDoisPorcento.sort { a, b -> a.numeroPis <=> b.numeroPis }
  
  //Cortar lista pela quantidade de centavos (lista de distribuição de diferença) Numeros.absoluto(folhas.excedenteInss13Salario)
  listPis8pct = listaPis8Sorted.id.take((Numeros.absoluto(difValorFgtsOitoPorcento) / 0.01).toInteger())
  listPis2pct = listaPis2Sorted.id.take((Numeros.absoluto(difValorFgtsDoisPorcento) / 0.01).toInteger())
  
  //Identificar quantidade de centavos de sobra em comparação a Difereça de valor e tamanho da lista
  sobraOitoPorcento = Numeros.trunca(difValorFgtsOitoPorcento.toDouble() % (listPis8pct.size() / 100), 2)
  sobraDoisPorcento = Numeros.trunca(difValorFgtsDoisPorcento.toDouble() % (listPis2pct.size() / 100), 2)
  
  //Identifica o valor exato de centavos para cada matricula da lista
  valorIncrementarMatriculaOitoPorcento = 0.01
  valorIncrementarMatriculaDoisPorcento = 0.01
  
  if (sobraOitoPorcento != 0) {
    valorIncrementarMatriculaOitoPorcento = (difValorFgtsOitoPorcento - sobraOitoPorcento) / listPis8pct.size()
    existeSobraOitoPorcento = true
  }
  
  if (sobraDoisPorcento != 0) {
    valorIncrementarMatriculaDoisPorcento = (difValorFgtsDoisPorcento - sobraDoisPorcento) / listPis2pct.size()
    existeSobraDoisPorcento = true
  }
  
  if (difValorFgtsOitoPorcento != 0) {
    imprimir "--------- / Distribuição de centavos no valor calculado de FGTS / ---------"
    imprimir "Quantidde de matriculas optantes FGTS: " + listPis8pct.size
    imprimir "Diferença Total do Valor Fgts 8%: " + (difValorFgtsOitoPorcento.toDouble())
    imprimir "Valor distribuido por todas matricula optantes: " + valorIncrementarMatriculaOitoPorcento
    imprimir "Sobra distribuida em 0.01 por ordem de Num.PIS: " + sobraOitoPorcento + " (" + (sobraOitoPorcento / 0.01) + " centavos)"
    imprimir "--------- /                                                     / ---------"
  }
  
  if (difValorFgtsDoisPorcento != 0) {
    imprimir "--------- / Distribuição de centavos no valor calculado de FGTS / ---------"
    imprimir "Quantidde de matriculas MENOR_APRENDIZ optantes FGTS: " + listPis2pct.size
    imprimir "Diferença Total do Valor Fgts 2%: " + (difValorFgtsDoisPorcento.toDouble())
    imprimir "Valor distribuido por todas matricula optantes: " + valorIncrementarMatriculaDoisPorcento
    imprimir "Sobra distribuida em 0.01 por ordem de Num.PIS: " + sobraDoisPorcento + " (" + (sobraDoisPorcento / 0.01) + " centavos)"
    imprimir "--------- /                                                     / ---------"
  }
}

//Distruição de diferença dos centavos sobre as listas de distribuição e campos totalizadores da matricula
sorted.each { item ->
  
  valorTotalFgtsDif = item.valorTotalFgts
  valorDepCat7Dif = item.valorDepCat7
  valorDepTdDif = item.valorDepTd
  valorDepRecolhidoCat7Dif = item.valorDepRecolhidoCat7
  valorDepRecolhidoTdDif = item.valorDepRecolhidoTd
  totalRecolhidoTdDif = item.totalRecolhidoTd
  totalRecolhidoCat7Dif = item.totalRecolhidoCat7
  totalRecolherCat7Dif = item.totalRecolherCat7
  totalRecolherTdDif = item.totalRecolherTd
  valorDepResumoCat7Dif = item.valorDepResumoCat7
  valorDepResumoTdDif = item.valorDepResumoTd
  totalResumoCat7Dif = item.totalResumoCat7
  totalResumoTdDif = item.totalResumoTd
  
  if (pRegraDistribuicao == "SIM") {
    if (item.sefipEnum == 'MENOR_APRENDIZ') {
      if (listPis2pct.contains(item.matriculaId)) {
        valorTotalFgtsDif += valorIncrementarMatriculaDoisPorcento
        valorDepCat7Dif += valorDepCat7Dif ? valorIncrementarMatriculaDoisPorcento : 0
        valorDepResumoCat7Dif += valorIncrementarMatriculaDoisPorcento
        totalRecolherCat7Dif += totalRecolherCat7Dif ? valorIncrementarMatriculaDoisPorcento : 0
        totalResumoCat7Dif += valorIncrementarMatriculaDoisPorcento
        if (sobraDoisPorcento > 0 && existeSobraDoisPorcento) {
          if (sobraDoisPorcento < 0) {
            cents = -0.01
          } else {
            cents = 0.01
          }
          valorTotalFgtsDif += cents
          valorDepCat7Dif += valorDepCat7Dif ? cents : 0
          valorDepRecolhidoCat7Dif += valorDepRecolhidoCat7Dif ? cents : 0
          valorDepResumoCat7Dif += cents
          totalRecolherCat7Dif += totalRecolherCat7Dif ? cents : 0
          totalRecolhidoCat7Dif += totalRecolhidoCat7Dif ? cents : 0
          totalResumoCat7Dif += cents
          sobraDoisPorcento -= cents
        }
      }
    } else {
      if (listPis8pct.contains(item.matriculaId) ) {
        valorTotalFgtsDif += valorIncrementarMatriculaOitoPorcento
        valorDepTdDif += valorIncrementarMatriculaOitoPorcento
        valorDepResumoTdDif += valorIncrementarMatriculaOitoPorcento
        totalRecolherTdDif += valorIncrementarMatriculaOitoPorcento
        totalResumoTdDif += valorIncrementarMatriculaOitoPorcento
        
        if (sobraOitoPorcento != 0 && existeSobraOitoPorcento) {
          if (sobraOitoPorcento < 0) {
            cents = -0.01
          } else {
            cents = 0.01
          }
          valorTotalFgtsDif += cents
          valorDepTdDif += valorDepTdDif ? cents : 0
          valorDepResumoTdDif += cents
          totalRecolherTdDif += totalRecolherTdDif ? cents : 0
          totalResumoTdDif += cents
          sobraOitoPorcento -= cents
        }
      }
    }
  }
  
  //  ----------------------- Inserir linhas no relatório ------------------
  if ((item.contribuintePrevidenciaFederal && item.tipoMatricula != 'AUTONOMO') || item.tipoMatricula == 'AUTONOMO') {
    fonte.inserirLinha(sefipEnum: item.sefipEnum, codigoMatricula: item.codigoMatricula, contrato: item.contrato, nome: item.nome, sefip: item.sefip, inss: item.inss, inss13Salario: item.inss13Salario, abatimentoInss: item.abatimentoInss, fgts: item.fgts, fgts13Salario: item.fgts13Salario, codigoTerceiros: item.codigoTerceiros, cnae: item.cnae, descontadoSegurado: item.descontadoSegurado, fpas: item.fpas, codigoGps: item.codigoGps, cnpj: item.cnpj, salarioFamilia: item.salarioFamilia, salarioMaternidade: item.salarioMaternidade, descontadoSegurado13: item.descontadoSegurado13, codigoGpsAutonomo: item.codigoGpsAutonomo, aliquotaFgts: item.aliquotaFgts, valorFGTS: item.valorFGTS, devolucaoSegurado: item.devolucaoSegurado, excedenteInss: item.excedenteInss, ocorrenciaSefip: item.ocorrenciaSefip, baseCalc15: item.baseCalc15, baseCalc20: item.baseCalc20, baseCalc25: item.baseCalc25, totalCalc15: item.totalCalc15, totalCalc20: item.totalCalc20, totalCalc25: item.totalCalc25, percentualInssEmpregador: item.percentualInssEmpregador, percentualInssEmpregadorAutonomo: item.percentualInssEmpregadorAutonomo, patronal: item.patronal, EncargosRat: item.EncargosRat, EncargosRatXFap: item.EncargosRatXFap, PercentualRatXFap: item.PercentualRatXFap, percentualGilRat: item.percentualGilRat, fap: item.fap, percentualIsencaoFilantropia: item.percentualIsencaoFilantropia, totalAposentEspecial: item.totalAposentEspecial, totalEncargosPatronais: item.totalEncargosPatronais, salFamMat: item.salFamMat, totalDescSegurado: item.totalDescSegurado, vlor_bas: item.vlor_bas, excendenteTeto: item.excendenteTeto, diasSemDireito: item.diasSemDireito, baseRealInss: item.baseRealInss, baseRealInss13: item.baseRealInss13, valorINSS: item.valorINSS, valorINSS13: item.valorINSS13, devolucaoInss: item.devolucaoInss, deducoes: item.deducoes, valorSestSenat: item.valorSestSenat, baseFgts: item.baseFgts, baseFgts13: item.baseFgts13, valorTotalFgts: valorTotalFgtsDif, baseprevsoc: item.baseprevsoc, baseprevsocSegurado: item.baseprevsocSegurado, baseprevsocAutonomo: item.baseprevsocAutonomo, vlrOutrasEntidades2003: item.vlrOutrasEntidades2003, vlrOutrasEntidades: item.vlrOutrasEntidades, alicotaTerceiros: item.alicotaTerceiros, totalOutrasEntidades: item.totalOutrasEntidades,
                       baseRecolhidoTd: item.baseRecolhidoTd, baseRecolhidoCat7: item.baseRecolhidoCat7, valorDepRecolhidoTd: valorDepRecolhidoTdDif, valorDepRecolhidoCat7: valorDepRecolhidoCat7Dif, contribSocialRecolhidoTd: item.contribSocialRecolhidoTd, contribSocialRecolhidoCat7: item.contribSocialRecolhidoCat7, encargoSocialRecolhidoTd: item.encargoSocialRecolhidoTd, encargoSocialRecolhidoCat7: item.encargoSocialRecolhidoCat7, valorJamRecolhidoTd: item.valorJamRecolhidoTd, valorJamRecolhidoCat7: item.valorJamRecolhidoCat7, totalRecolhidoTd: totalRecolhidoTdDif, totalRecolhidoCat7: totalRecolhidoCat7Dif,
                       baseRecolherTd: item.baseRecolherTd, baseRecolherCat7: item.baseRecolherCat7, valorDepTd: valorDepTdDif, valorDepCat7: valorDepCat7Dif, contribSocialTd: item.contribSocialTd, contribSocialCat7: item.contribSocialCat7, encargoSocialTd: item.encargoSocialTd, encargoSocialCat7: item.encargoSocialCat7, valorJamTd: item.valorJamTd, valorJamCat7: item.valorJamCat7, totalRecolherTd: totalRecolherTdDif, totalRecolherCat7: totalRecolherCat7Dif,
                       baseCalcResumoTd: item.baseCalcResumoTd, baseCalcResumoCat7: item.baseCalcResumoCat7, valorDepResumoTd: valorDepResumoTdDif, valorDepResumoCat7: valorDepResumoCat7Dif, contribSocResumoTd: item.contribSocResumoTd, contribSocResumoCat7: item.contribSocResumoCat7, encargoSocResumoTd: item.encargoSocResumoTd, encargoSocResumoCat7: item.encargoSocResumoCat7, valorResumoJamTd: item.valorResumoJamTd, valorResumoJamCat7: item.valorResumoJamCat7, totalResumoTd: totalResumoTdDif, totalResumoCat7: totalResumoCat7Dif, quebraAliquota: item.quebraAliquota, organograma: item.organograma, grupoFuncional: item.grupoFuncional, secretaria: item.secretaria, tipoProcessamentoString: item.tipoProcessamentoString, subTipoProcessamentoString: item.subTipoProcessamentoString, competenciaFiltro: item.competenciaFiltro, quebraCampo: item.quebraCampo, descricaoQuebra: item.descricaoQuebra)
  }
}

// ===================================================== RETORNO DOS DADOS =====================================================
retornar fonte
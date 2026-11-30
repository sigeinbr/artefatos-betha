// Componentes Utilizados
_ = importar('utilitarios_folha')
CommonsSefip = importar('commons_sefip')
UtilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula_v2')

//Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  entidade         	: Esquema.caracter,
  cnpj             	: Esquema.caracter,
  rua              	: Esquema.caracter,
  numero           	: Esquema.caracter,
  cep              	: Esquema.caracter,
  bairro           	: Esquema.caracter,
  cidade           	: Esquema.caracter,
  complemento      	: Esquema.caracter,
  tipoLogradouro   	: Esquema.caracter,
  estado           	: Esquema.caracter,
  DescontoSeg      	: Esquema.numero,
  gps              	: Esquema.caracter,
  valorTotal       	: Esquema.numero,
  empregadorPercent	: Esquema.numero,
  gilRat           	: Esquema.inteiro,
  Processamento    	: Esquema.caracter,
  competenciaFiltro	: Esquema.caracter,
  matricula        	: Esquema.inteiro,
  editJuros        	: Esquema.numero,
  edit7            	: Esquema.numero,
  edit7Desc        	: Esquema.caracter,
  editValorInss    	: Esquema.numero,
  edit8            	: Esquema.numero,
  situacao         	: Esquema.caracter,
  edit8Desc        	: Esquema.caracter,
  editCodPag       	: Esquema.caracter,
  quebraDescricao  	: Esquema.caracter,
  valorSestSenat   	: Esquema.numero
]

// -------------------------- Parâmetro de Matrículas -----------------------
pHistorico = parametros.pHistorico.selecionado

String matriculaSelecao = nulo
if (parametros.matriculaSelecao.selecionados.size() > 0) {
  matriculaSelecao = ("" + parametros.matriculaSelecao.selecionados).substituir("[", "").substituir("]", "")
}

// -------------------------- Parâmetro de Estrutura Organizacional -----------------------
estruturaOrganizacional = nulo
if (parametros.estruturaOrganizacional.selecionados.size() > 0) {
  estruturaOrganizacional = ("" + parametros.estruturaOrganizacional.selecionados).substituir("[", "").substituir("]", "")
}

// -------------------------- Parâmetro de Grupo Funcional -----------------------
GrupoFuncional = nulo
if (parametros.GrupoFuncional.selecionados.size() > 0) {
  GrupoFuncional = ("" + parametros.GrupoFuncional.selecionados).substituir("[", "").substituir("]", "")
}

// Parâmetro de Quebra
quebra = parametros.quebra.selecionado.toString()

// Ordenação
ordenacao = "situacao"
if (quebra == "secretaria") {
  ordenacao = "matricula.organograma.descricao, " + ordenacao
} else if (quebra == "organograma") {
  ordenacao = "matricula.organograma.descricao, " + ordenacao
}

// -------------------------- Parâmetro Seleção Avançada ----------------------
filtroSelecaoAvancada = ''
if (parametros.selecaoAvancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "")
  filtroSelecaoAvancada = "id in ($selecaoId)"
}


// -------------------------- Parâmetro Competência --------------------------
competenciaParam = parametros.competencia.valor
competenciaFiltro = UtilParam.retornaInicioFimMes(competenciaParam).inicio
competenciaYM = competenciaFiltro.formatar("yyyy-MM")
competenciaFinal = UtilParam.retornaInicioFimMes(competenciaParam).fim
competenciaLocalDate = competenciaFinal.formatar("yyyy-MM-dd") + 'T00:00:00.000'

imprimir "competenciaFiltro: " + competenciaFiltro

// -------------------------- Parâmetro de Processamentos ---------------------
criterioProcessamentosSelecao = []
parametros.processamentos.selecionados.each() { item ->
  criterioProcessamentosSelecao << item.valor
}

processamentosSelecao = []
parametros.processamentos.selecionados.each() { item ->
  processamentosSelecao << item.valor
}

if (processamentosSelecao.containsAll(["MENSAL", "DECIMO_TERCEIRO_SALARIO"]) || processamentosSelecao.containsAll(["RESCISAO", "DECIMO_TERCEIRO_SALARIO"])) {
  suspender 'Não é possível emitir o relatório da guia de INSS selecionando os processamentos mensal e/ou rescisão combinados com o processamento de 13º salário. Para gerá-los, é necessário emitir o relatório da guia para o(s) processamento(s) mensal e/ou rescisão e, separadamente, emitir para o processamento de 13º salário.'
}

// -------------------------- Parâmetro de Sub-Processamentos -----------------
criterioSubTipoProcessamentoSelecao = []
parametros.subTipoProcessamento.selecionados.each() { item ->
  criterioSubTipoProcessamentoSelecao << item.valor
}

subTipoProcessamentoSelecao = []
parametros.subTipoProcessamento.selecionados.each() { item ->
  subTipoProcessamentoSelecao << item.valor
}

// -------------------------- Parâmetros editáveis ----------------------------
editJuros = parametros.editJuros.valor
editCodPag = parametros.editCodPag.valor
edit7 = parametros.edit7.valor
edit7Desc = parametros.edit7Desc.valor
edit8 = parametros.edit8.valor
edit8Desc = parametros.edit8Desc.valor
editValorInss = parametros.editValorInss.valor

if (edit7 == nulo) { edit7 = 0 }
if (edit8 == nulo) { edit8 = 0 }

// -------------------------- Parâmetros FAP ----------------------------
truncaFap = parametros.truncaFap.selecionado

// -------------------------- Parâmetro visualiza 13 inss -----------------
visualiza13inss = parametros.visualiza13inss.selecionado.toString()

// -------------------------- Exibir log de execução? ----------------------------
exibeLog = parametros.exibeLog.selecionado

// -------------------------- Fontes de Dados Utilizadas ----------------------
fonte = Dados.dinamico.v2.novo(esquema)
DadosEnc = Dados.folha.v2.encargosInssFgts
dadosFolha = Dados.folha.v2.remuneracoes
afastamento = Dados.pessoal.v2.afastamentos
DadosMatricula = Dados.pessoal.v2.matriculas

// --------------------------- Critério Encargos --------------------------------
criterioEncargos = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
                           .e('competencia').igual(competenciaFiltro.formatar('yyyy-MM'))
                           .e('tipoProcessamento').contidoEm(criterioProcessamentosSelecao)
                           .e('subTipoProcessamento').contidoEm(criterioSubTipoProcessamentoSelecao)
                           .e('matricula.organograma.id').contidoEm(estruturaOrganizacional, [delimitador: ''])
                           .e('matricula.grupoFuncional.id').contidoEm(GrupoFuncional, [delimitador: ''])

// ------------------- inicializando variáveis de cálculo ---------------------------
empregadorPercent = 0
gilRat = 0
fap = 0
Processamento = ''
totalAposentEspecial = 0
totalCalcApo15 = 0
totalCalcApo20 = 0
totalCalcApo25 = 0
abat_ratfap_aut_conse = 0
inss13Salario = 0
abatimentoInss = 0
contadortotalCalcApo25 = 0
baseTotalConselheiro = 0
salFamilia = 0
salMaternidade = 0
inssFeriasRescisao = 0
descontadoSeguradoFeriasRescisao = 0
contadorMatricula = 0
baseCalculoPrev = 0
baseInssTotal = 0
diasSemDireitoTotal = 0
baseRealInssTotal = 0
baseInss13Total = 0
baseCalcRatFap = 0
valorInssTotal = 0
valorInss13Total = 0
totalSalarioFamilia = 0
totalSalarioMaternidade = 0
DescontoSeg = 0
deducaoInssPatronalTotal = 0
totalSestSenat = 0
dadosRelatorio = []

baseCalculoPrevAux = 0
patronal = 0

// =============================================================== PERCORRER DAS FONTES UTILIZADAS ===============================================================
// -------------------------- Encargos INSS FGTS--------------------------
listEncargos = []
camposEncargos = "id, tipoProcessamento, subTipoProcessamento, isConselheiroTutelar, totalLiquido, configuracaoEncargosSociais(encargosGeral(fap, codigoGps, percentualInssEmpregador, percentualInssEmpregadorAutonomo, percentualGilRat)), matricula(tipo, funcionario(ocorrenciaSefip, previdenciaFederal, vinculoEmpregaticio(sefip)), id, situacao, pessoa(nome, sexo), codigoMatricula(numero, contrato), organograma(configuracao(id, descricao, emUso, niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador)), id, numero, nivel, descricao), conselheiroTutelar(vinculoEmpregaticio(sefip), previdenciaFederal)), entidade(nome, cnpj, endereco(logradouro(descricao, tipoLogradouro(descricao)), numero, cep, bairro(nome, municipio(nome, estado(sigla))), complemento)), abatimentoSalarioMaternidade, descontadoSegurado, descontadoSegurado13, salarioFamilia, salarioMaternidade, salarioMaternidade13, situacao, inss, inss13Salario, inssFerias, abatimentoInss, devolucaoSegurado,totalSest, totalSenat, fgts13Salario"
DadosEnc.busca(campos: camposEncargos, criterio: criterioEncargos, parametros: [selecaoAvancada: filtroSelecaoAvancada], ordenacao: ordenacao).each { encargos ->
  listEncargos << encargos
}



quebraAtual = ""
quebraDescricao = ""
devolucaoSegurado = 0
contadorMatriculasQuebra = 0
for (encargos in listEncargos) {  
  
  if(pHistorico.toString() == "SIM"){
    matriculas = histMatricula.getHistorico(encargos.matricula.id, competenciaLocalDate)  
  }else{
    matriculas = encargos.matricula
  }
  
  if (quebra) {    
    objetoContadorMatricula = [:]
    if (contadorMatriculasQuebra <= listEncargos.size()) {
      objetoContadorMatricula = listEncargos[contadorMatriculasQuebra + 1]
    }
    
    if (quebra == 'secretaria') {
      quebraDescricao = UtilParam.getDescricaoOrganograma(matriculas.organograma.id, true, 0)
      
      if (!quebraDescricao) continue
      
      if (quebraAtual == "") {
        quebraAtual = quebraDescricao.secretariaDescricao
      }
      
      if (objetoContadorMatricula != null) {
        if (quebraAtual != objetoContadorMatricula.matricula.organograma.descricao) {
          getCalculoAposentadoriaEspecial()
        }
      }
      
      if (quebraDescricao.secretariaDescricao != quebraAtual) {
        getCalculaValorINSS()
        insereLinhaRelatorio()
        limpaValores()
        quebraAtual = quebraDescricao.secretariaDescricao
      }
    } else if (quebra == 'organograma') {
      quebraDescricao = matriculas.organograma.descricao
      
      if (!quebraDescricao) continue
      
      if (quebraAtual == "") {
        quebraAtual = quebraDescricao
      }
      
      if (objetoContadorMatricula != null) {
        if (quebraAtual != objetoContadorMatricula.matricula.organograma.descricao) {
          getCalculoAposentadoriaEspecial()
        }
      }
      
      if (quebraDescricao != quebraAtual) {
        getCalculaValorINSS()
        insereLinhaRelatorio()
        limpaValores()
        quebraAtual = quebraDescricao
      }
    }
    contadorMatriculasQuebra++;
    objetoContadorMatricula = [:]
  }
  
  competenciaFiltro = UtilParam.retornaInicioFimMes(competenciaParam).inicio
  
  // -------------------------- Variável para identificar os processamentos e subProcessamentos do percorrer atual --------------------------------
  def tipoProcessamentoUtil = _.processamento(encargos.tipoProcessamento, encargos.subTipoProcessamento)
  
  // -------------------------- Desconsiderar conselheiros no processamento de 13º salário --------------------------------  
  def isConselheiroTutelar = encargos.isConselheiroTutelar
  
  if ((tipoProcessamentoUtil.isDecimoTerceiroIntegral) && isConselheiroTutelar) {
    imprimir "A matrícula não será gerada no relatório. Conselheiros tutelares não são gerados no processamento de 13º salário."
    continue
  }
  
  if (isConselheiroTutelar) {
    previdenciaFederal = matriculas.conselheiroTutelar.previdenciaFederal
  } else {
    previdenciaFederal = matriculas.funcionario.previdenciaFederal
  }
  
  // -------------------------- Desconsiderar matrículas que não fazem parte da guia de INSS --------------------------------  
  tipoMatricula = matriculas.tipo
  if ((previdenciaFederal == false && tipoMatricula != 'AUTONOMO')) {
    continue
  }
  
  fap = encargos.configuracaoEncargosSociais.encargosGeral.fap
  if (truncaFap.toString() == "SIM") {
    fap = Numeros.trunca(fap, 2)
  }
  
  if (matriculas.conselheiroTutelar.vinculoEmpregaticio.sefip) {
    sefipEnum = matriculas.conselheiroTutelar.vinculoEmpregaticio.sefip
  } else {
    sefipEnum = matriculas.funcionario.vinculoEmpregaticio.sefip ? matriculas.funcionario.vinculoEmpregaticio.sefip : ''
  }  
  
  cnpj = encargos.entidade.cnpj 
  entidade = encargos.entidade.nome
  matriculaId = matriculas.id
  valorSestSenat = encargos.totalSest + encargos.totalSenat
  sexo = matriculas.pessoa.sexo
  rua = encargos.entidade.endereco.logradouro.descricao
  numero = encargos.entidade.endereco.numero
  cep = encargos.entidade.endereco.cep
  bairro = encargos.entidade.endereco.bairro.nome
  cidade = encargos.entidade.endereco.bairro.municipio.nome
  estado = encargos.entidade.endereco.bairro.municipio.estado.sigla
  complemento = encargos.entidade.endereco.complemento
  ocorrenciaSefip = matriculas.funcionario.ocorrenciaSefip
  tipoLogradouro = encargos.entidade.endereco.logradouro.tipoLogradouro.descricao
  descontadoSegurado = encargos.descontadoSegurado
  descontadoSegurado13 = encargos.descontadoSegurado13
  gps = encargos.configuracaoEncargosSociais.encargosGeral.$codigoGps != "" ? encargos.configuracaoEncargosSociais.encargosGeral.$codigoGps.get("descricao") : ''
  empregadorPercent = encargos.configuracaoEncargosSociais.encargosGeral.percentualInssEmpregador
  empregadorPercentAutonomo = encargos.configuracaoEncargosSociais.encargosGeral.percentualInssEmpregadorAutonomo
  gilRat = encargos.configuracaoEncargosSociais.encargosGeral.percentualGilRat
  Processamento = encargos.tipoProcessamento
  subTipoProcessamento = encargos.subTipoProcessamento
  matricula = matriculas.id
  situacao = encargos.situacao
  matriculaSituacao = matriculas.situacao
  nome = matriculas.pessoa.nome
  codigoMatricula = matriculas.codigoMatricula.numero
  contrato = matriculas.codigoMatricula.contrato
  inss = encargos.inss
  inssFerias = encargos.inssFerias
  inss13Salario = encargos.inss13Salario
  abatimentoInss = encargos.abatimentoInss
  devolucaoSegurado += encargos.devolucaoSegurado
  
  // ------------ Variável para desconto RATxFAP em autônomos ------------- 
  if (tipoMatricula == 'AUTONOMO') {
    abat_ratfap_aut_conse += encargos.inss + encargos.inssFerias + encargos.inss13Salario
  }
  
  // ------------ -------------------------------------------- -------------  
  dadosRemuneracoes = []
 /* def criterioGeral = Criterio.onde('matricula.id').igual(matricula).e('competencia').igual(competenciaParam)
  def dadosRemuneracoes = DadosEnc.busca(campos: "abatimentoSalarioMaternidade, inssFerias, inss13Salario, descontadoSegurado, descontadoSegurado13, id, subTipoProcessamento, tipoProcessamento, fgts13Salario", criterio: criterioGeral).collect {it}*/
  
  //imprimir matricula
  
  def criterioGeral = Criterio.onde('matricula.id').igual(matriculaId).e('competencia').igual(competenciaFiltro.formatar('yyyy-MM'))
  def dadosRemuneracoes = DadosEnc.busca(campos: "abatimentoSalarioMaternidade, inssFerias, inss13Salario, descontadoSegurado, descontadoSegurado13, id, subTipoProcessamento, tipoProcessamento, fgts13Salario", criterio: criterioGeral).collect { it }
  
  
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
  
  idMensal = temMensal ? folhaMensalIntegral.id : 0
  idFerias = temFerias ? folhaFeriasIntegral.id : 0
  idfolha13 = temFolha13 ? folhaDecimoTerceiroIntegral.id : 0
  idRescisao = temRescisao ? folhaRescisaoIntegral.id : 0
  idfolha13Adt = temFolha13Adt ? folhaDecimoterceiroAdiantamento.id : 0

  
  
  // *** Regra para identificar a baseINSS e descontado segurado do conselheiro tutelar *** \\  
  if (isConselheiroTutelar) {
    baseTotalConselheiro += Numeros.absoluto(encargos.inss) + Numeros.absoluto(encargos.inssFerias) + Numeros.absoluto(encargos.inss13Salario)
    baseTotalConselheiro = Numeros.arredonda(baseTotalConselheiro, 2)
    
    // regra para considerar os valores de base13 e descontadoSegurado13 da folha de 13º do conselheiro aos valores mensais
    if (temFolha13) {
      inss += folhaDecimoTerceiroIntegral.inss13Salario
      descontadoSegurado += folhaDecimoTerceiroIntegral.descontadoSegurado13
    }
    if (temRescisao && !processamentosSelecao.containsAll(["RESCISAO"])) {
      inss += folhaRescisaoIntegral.inss13Salario
      descontadoSegurado += folhaRescisaoIntegral.descontadoSegurado13
    }
  }
  
  // *** Situação *** \\
  situacaoMatricula = 'TRABALHANDO'
  inicioAfastamento = ''
  //imprimir "competenciaFiltro: " + competenciaFiltro
  competenciaUtil = _.competenciaUtil(competenciaFiltro)
  criterioAfastamento = Criterio.onde('matricula.id').igual(matriculaId)
                                .e('inicioAfastamento').menorOuIgualQue(competenciaUtil.ultimoDiaFormatado, [delimitador: ''])
                                .e(Criterio.grupo(Criterio.onde('fimAfastamento').maiorOuIgualQue(competenciaUtil.ultimoDiaFormatado, [delimitador: ''])
                    									  .ou('fimAfastamento').ehNulo()))
  afastamento.busca(campos: "tipoAfastamento.classificacao, inicioAfastamento", criterio: criterioAfastamento, ordenacao: "id").each() { afast ->
    inicioAfastamento = afast.inicioAfastamento
    situacaoMatricula = afast.tipoAfastamento.classificacao
    id = afast.id
  }
  
  // *** Data Situação *** \\
  if (situacaoMatricula != 'TRABALHANDO') {
    datasit = inicioAfastamento
  } else {
    datasit = nulo
  }
  
  // *** basepresc *** \\
  irrfOutrasEmp = 0
  basepresc = 0
  if ((visualiza13inss == 'sim') || (situacaoMatricula == 'DEMITIDO') || (situacaoMatricula == 'INATIVO')) {
    if (tipoProcessamentoUtil.isDecimoTerceiroIntegral) {
      basepresc = 0
    } else {
      if (!tipoProcessamentoUtil.isDecimoTerceiroIntegral) {
        irrfOutrasEmp += getValorEventoFolha("valorCalculado", encargos.id, "configuracao.classificacao in ('BASIRRFOUTEMP13SAL')")
        basepresc = inss13Salario - irrfOutrasEmp
      } else {
        basepresc = 0
      }
    }
  } else {
    basepresc = 0
  }
  basepresc = Numeros.trunca(basepresc, 2)
  //imprimir "basepresc: " + basepresc
  
  // *** Motivo aposentadoria *** \\
  moti_apos = ''
  criterioApo = Criterio.onde('matricula.id').igual(matricula)
  .e('competencia').igual(competenciaFiltro.formatar('yyyy-MM'))
  .e('tipoProcessamento').igual('RESCISAO')
  
  def dadosAposentado = dadosFolha.busca(campos: "parametrosCalculoRescisao(motivoRescisao, classificacaoSefip)", criterio: criterioApo, primeiro: true, parametros: [limit:1]) 
  
  if (situacaoMatricula == 'APOSENTADO') {
    moti_apos = dadosAposentado?.parametrosCalculoRescisao?.motivoRescisao
  }
  
  // *** Motivo GFIP *** \\
  mot_gfip = nulo
  if (moti_apos != '') {
    if (dadosAposentado != [:] && dadosAposentado.parametrosCalculoRescisao.classificacaoSefip == '') {
      mot_gfip = 'APOSENTADORIA'
    }
  } else {
    if (situacaoMatricula == 'APOSENTADO') {
      mot_gfip = 'APOSENTADORIA'
    } else {
      if (dadosAposentado != [:] && dadosAposentado.parametrosCalculoRescisao.classificacaoSefip == '') {
        mot_gfip = 'OUTROS_MOTIVOS_RESCISAO'
      }
    }
  }
  
  // *** bins13_aux *** \\
  motivo_bins13 = ['MUDANCA_REGIME_ESTATUTARIO', 'RESCISAO_COM_JUSTA_CAUSA_INICIATIVA_EMPREGADOR', 'TRANSFERENCIA_MESMA_EMPRESA', 'TRANSFERENCIA_OUTRA_EMPRESA', 'APOSENTADORIA_INVALIDEZ'].contains(mot_gfip)
  avos13 = 1 //Será criado este campo na fonte de dados - Aguardando campo na fonte de dados FOL-8927
  if (((basepresc < 0) || (motivo_bins13) || (sefipEnum == 'TRABALHADOR_NAO_VINCULADO_RGPS_COM_FGTS') || (tipoMatricula == 'AUTONOMO') || (situacaoMatricula == 'DEMITIDO')) && (visualiza13inss == 'nao')) {
    bins13_aux = 0
  } else {
    bins13_aux = basepresc
    
    if ((basepresc == 0) && (!motivo_bins13)) {
      if (((situacaoMatricula != 'DEMITIDO' && situacaoMatricula != 'INATIVO') && (avos13 == 0)) || ((situacaoMatricula != 'DEMITIDO' && situacaoMatricula != 'INATIVO') && (avos13 == 0) && (Datas.dia(datasit) > 14))) {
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
  proporcional_afast = 0
  if (!tipoProcessamentoUtil.isMensalIntegral && !tipoProcessamentoUtil.isMensalComplementar) {
    proporcional_afast = 1
  } else {
    acidTrabPrev1 = _.getDiasAfastados(matricula, competenciaFiltro, 'ACIDENTE_DE_TRABALHO_PREVIDENCIA')
    servicoMilitar1 = _.getDiasAfastados(matricula, competenciaFiltro, 'SERVICO_MILITAR')
    acidTrajPrev1 = _.getDiasAfastados(matricula, competenciaFiltro, 'ACIDENTE_DE_TRAJETO_PREVIDENCIA')
    
    proporcional_afast = acidTrabPrev1 + servicoMilitar1 + acidTrajPrev1
    if (proporcional_afast <= 0) {
      abat_inss_aux = 0
    }
    
    proporcional_afast = 1
  }
  
  // *** valorpresc_aux *** \\"
  valorpresc_aux = 0.00
  if (((situacaoMatricula == 'DEMITIDO' || situacaoMatricula == 'INATIVO' || visualiza13inss == 'sim') && (bins13_aux > 0.00)) || ((situacaoMatricula == 'DEMITIDO' || situacaoMatricula == 'INATIVO') && (inss13Salario > 0.00) && ((tipoProcessamentoUtil.isMensalIntegral) || (tipoProcessamentoUtil.isMensalComplementar) || (tipoProcessamentoUtil.isRescisaoIntegral) || (tipoProcessamentoUtil.isRescisaoComplementar)))) {
    valorpresc_aux = descontadoSegurado13
  }
  
  // *** salarioFamilia *** \\
  salFamilia = 0.00
  if ((previdenciaFederal == true) && (!tipoProcessamentoUtil.isDecimoTerceiroIntegral) && (!competenciaFiltro.before(Datas.data(1998, 10, 01)))) {
    salFamilia = encargos.salarioFamilia
  }
  
  // *** proporcional_aux_mat *** \\
  if ((tipoProcessamentoUtil.isMensalIntegral) || (tipoProcessamentoUtil.isMensalComplementar)) {
    proporcional_aux_mat = 1
  } else {
    proporcional_aux_mat = _.getDiasAfastados(matriculaId, competenciaFiltro, 'LICENCA_MATERNIDADE')
  }
  
  // *** salarioMaternidade *** \\
  abatSalMat13 = 0.00
  salarioMaternidade = 0.00
  abatSalMaternidade = 0.00
  horasAuxMatNaoPagas = 0.00
  if (!competenciaFiltro.before(Datas.data(1998, 10, 01))) {
    if (!tipoProcessamentoUtil.isDecimoTerceiroIntegral) {
      abatSalMaternidade += encargos.abatimentoSalarioMaternidade
      horasAuxMatNaoPagas += getValorEventoFolha("valorCalculado", encargos.id, "configuracao.classificacao in ('HAUXMATNPAG')") * proporcional_aux_mat
      if (situacaoMatricula == 'DEMITIDO' || situacaoMatricula == 'INATIVO') {
        abatSalMat13 += getValorEventoFolha("valorCalculado", encargos.id, "configuracao.classificacao in ('ABATSALM13')")
      }      
    } else {
      abatSalMaternidade += getValorEventoFolha("valorCalculado", encargos.id, "configuracao.classificacao in ('ABATSALM13')")
    }
    salMaternidade = abatSalMaternidade + horasAuxMatNaoPagas + abatSalMat13
  }
  
  // -------------------------- Abatimento INSS patronal -------------------------- 
  def categoriaTrabalhadorConvertido = CommonsSefip.getVinculoEmpregaticioSefip(sefipEnum)
  //imprimir "sefipEnum: " + sefipEnum
  def categoriaTrabalhadorPermitidaGeraUmCentavo = ["12", "19", "20", "21"].contains(categoriaTrabalhadorConvertido)
  
  def paramentroIsencaoInssPatronalSobreAfastamento = UtilParam.getIsencaoInssPatronalAfastamento()
  def gerarComAfastamentoDescPatronal = getGerarComAfastamentoDescPatronal(categoriaTrabalhadorConvertido, tipoProcessamentoUtil.isMensalIntegral, tipoProcessamentoUtil.isMensalComplementar, tipoProcessamentoUtil.isRescisaoIntegral, tipoProcessamentoUtil.isRescisaoComplementar, tipoProcessamentoUtil.isDecimoTerceiroIntegral, competenciaFiltro, situacao, matriculaId)
 
  def isentaINSSPatronalSobreAfastamentos = paramentroIsencaoInssPatronalSobreAfastamento && gerarComAfastamentoDescPatronal
  //imprimir "paramentroIsencaoInssPatronalSobreAfastamento: " + paramentroIsencaoInssPatronalSobreAfastamento
 // imprimir "gerarComAfastamentoDescPatronal: " + gerarComAfastamentoDescPatronal
  
  // -------------------------- Base do INSS --------------------------
  categoriaSefipBaseInss = ['EMPREGADO', 'CONTRATO_PRAZO_DETERMINADO', 'MENOR_APRENDIZ', 'AGENTE_PUBLICO', 'AGENTE_POLITICO', 'SERVIDOR_PUBLICO_COMISSAO', 'SERVIDOR_PUBLICO_EFETIVO']
  if (((previdenciaFederal == false) && (tipoMatricula != 'AUTONOMO')) || (tipoProcessamentoUtil.isDecimoTerceiroIntegral && !categoriaSefipBaseInss.contains(sefipEnum)) || (inss + inssFerias < 0)) {
    vlor_bas = 0.00
  } else {
    if ((tipoProcessamentoUtil.isDecimoTerceiroAdiantamento) || (tipoProcessamentoUtil.isDecimoTerceiroIntegral)) {
      vlor_bas = inss + inss13Salario
    } else {
      vlor_bas = inss + inssFerias
    }
    
    if (tipoProcessamentoUtil.isRescisaoIntegral) {
      if (temFerias && !temMensal) {
        vlor_bas += folhaFeriasIntegral.inssFerias + folhaFeriasIntegral.inss13Salario
      }
    }
    vlor_bas = Numeros.arredonda(vlor_bas, 2)
  }
  
  // -------------------------- Dias sem direito ---------------------------
  diasSemDireito = abat_inss_aux * proporcional_afast
  
  // -------------------------- Base Real do INSS --------------------------
  def valorDescontroPatronal = 0.00
  if (isentaINSSPatronalSobreAfastamentos) {
    valorDescontroPatronal = getValorEventoFolha("valorCalculado", encargos.id, "configuracao.classificacao in ('ABATSALM', 'PRORROGAUXMAT11770','DESCHAUXMAT')")//('ABATSALM','PRORROGAUXMAT11770', 'DESCHAUXMAT')")
    vlor_bas -= valorDescontroPatronal
    deducaoInssPatronalTotal += valorDescontroPatronal
  }
  
  baseRealInss = vlor_bas - diasSemDireito
  
  // -------------------------- Base de INSS 13º salário --------------------------
  baseRealInss13 = bins13_aux
  
  def valorDescontoPatronal13Salario = 0.00
  if (isentaINSSPatronalSobreAfastamentos) {
    if (tipoProcessamentoUtil.isDecimoTerceiro) {
      valorDescontoPatronal13Salario = getValorEventoFolha("valorCalculado", idfolha13, "configuracao.classificacao in ('ABATSALM13','DESCHAUXMAT13SAL')")
    } else if (tipoProcessamentoUtil.isRescisao) {
      valorDescontoPatronal13Salario = getValorEventoFolha("valorCalculado", encargos.id, "configuracao.classificacao in ('ABATSALM13','DESCHAUXMAT13SAL')")
    }
  }
  
  def regraProcessamentoSelecaoMensalRescisao = processamentosSelecao.size() <= 2 && ((processamentosSelecao.contains("MENSAL") && processamentosSelecao.contains("RESCISAO")) || processamentosSelecao.contains("DECIMO_TERCEIRO_SALARIO") || processamentosSelecao.contains("RESCISAO"))
  if (regraProcessamentoSelecaoMensalRescisao) {
    if (baseRealInss13 > 0) {
      baseRealInss13 -= valorDescontoPatronal13Salario
    } else {
      vlor_bas -= valorDescontoPatronal13Salario
      baseRealInss = vlor_bas - diasSemDireito
    }
    deducaoInssPatronalTotal += valorDescontoPatronal13Salario
  }


  
  // -------------------------- Valor do INSS/INSS 13 --------------------------
  vprf_mat = 0.00
  vprf_inss = 0.00
  if (tipoProcessamentoUtil.isDecimoTerceiroIntegral) {
    vprf_inss = descontadoSegurado13
  } else {
    vprf_inss = descontadoSegurado
    vprf_mat = getValorEventoFolha("valorCalculado", encargos.id, "configuracao.classificacao in ('INSSSOBHAUXMATNPAG')")
  }
  
  if (tipoProcessamentoUtil.isRescisaoIntegral) {
    if (temFerias && !temMensal) {
      vprf_inss += folhaFeriasIntegral.descontadoSegurado + folhaFeriasIntegral.descontadoSegurado13
    }
  }
  
  valorINSS = vprf_inss + vprf_mat
  valorINSS13 = valorpresc_aux
  
  // --------------------- Regra para gerar 1 centavo -------------------------
  def regraGerarUmCentavo = isentaINSSPatronalSobreAfastamentos && categoriaTrabalhadorPermitidaGeraUmCentavo
  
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
  if (regraProcessamentoSelecao13Salario && baseRealInss13 > 0.0) {
    baseRealInss13 -= valorDescontoPatronal13Salario
    vlor_bas = baseRealInss13
    baseRealInss = vlor_bas - diasSemDireito
  }
  
  // ------------ Aposentadoria especial -------------
  baseCalcApo = baseRealInss + baseRealInss13
  
  if (ocorrenciaSefip == 'EXPOSTO_APOSENTADORIA_15_ANOS') {
    totalCalcApo15 += baseCalcApo
  }
  if (ocorrenciaSefip == 'EXPOSTO_APOSENTADORIA_20_ANOS') {
    totalCalcApo20 += baseCalcApo
  }
  if (ocorrenciaSefip == 'EXPOSTO_APOSENTADORIA_25_ANOS') {
    totalCalcApo25 += baseCalcApo
  }
  
  // --------------------- Soma totalizadores ---------------------
  
  baseInssTotal += vlor_bas
  diasSemDireitoTotal += diasSemDireito
  baseRealInssTotal += baseRealInss
  baseInss13Total += baseRealInss13
  valorInssTotal += valorINSS
  valorInss13Total += valorINSS13
  totalSalarioFamilia += salFamilia
  totalSalarioMaternidade += salMaternidade
  
  
  
  
  
  
 
  //Cálculo da Base de cálculo da previdência Social 
  if (Processamento == 'DECIMO_TERCEIRO_SALARIO') {
    baseCalculoPrevAux = baseRealInss
  } else {
    baseCalculoPrevAux = baseRealInss + baseRealInss13
  }
  
  if (isConselheiroTutelar || tipoMatricula == 'AUTONOMO') {
    imprimir "empregadorPercentAutonomo: " + empregadorPercentAutonomo
    patronal += baseCalculoPrevAux * (empregadorPercentAutonomo / 100) 
  } else {
    patronal += baseCalculoPrevAux * (empregadorPercent / 100)
  }
  
  
  
  
  
  
  
  
  
  
  if ((tipoMatricula != 'AUTONOMO') && (!competenciaFiltro.before(Datas.data(2010, 1, 1))) && (!isConselheiroTutelar)) {
    baseCalcRatFap += baseRealInss + baseRealInss13
  }
  
  // --------------------- LOG de matrículas geradas na guia ---------------------
  totalSestSenat += valorSestSenat
  if (exibeLog.toString() == "SIM" && salFamilia) {
    contadorMatricula++;
    imprimir "---> Total Sest/Senat: ${valorSestSenat} " + totalSestSenat
    imprimir "####################################################"
    imprimir "${codigoMatricula}/${contrato} - ${nome}"
    imprimir "---"
    imprimir "Tipo de matrícula: ${tipoMatricula}"
    imprimir "É conselheiro tutelar? ${isConselheiroTutelar}"
    imprimir "Isenta INSS patronal sobre afastamentos na matrícula? ${isentaINSSPatronalSobreAfastamentos}"
    if (isentaINSSPatronalSobreAfastamentos) {
      imprimir "Valor descontado do patronal: ${valorDescontroPatronal}"
    }
    imprimir "---"
    imprimir "Base do INSS: ${vlor_bas}"
    imprimir "Dias sem direito ${diasSemDireito}"
    imprimir "Base real do INSS: ${baseRealInss}"
    imprimir "Base INSS 13º salário: ${baseRealInss13}"
    imprimir "---"
    imprimir "Valor do INSS: ${valorINSS}"
    imprimir "Valor do INSS 13º: ${valorINSS13}"
    imprimir "---"
    imprimir "Valor de Salário Família: ${salFamilia}"
    imprimir "Valor de Salário Maternidade: ${salMaternidade}"
    imprimir "####################################################"
  }
}
//=============================================================== FIM DO PERCORRER DAS FONTES UTILIZADAS ===============================================================//

// -------------------------- Totalizadores da Guia -----------------------------------
// Calcula valores e insere linha, caso não possua quebra
getCalculoAposentadoriaEspecial()

// Calcula valores e insere linha, caso não possua quebra
getCalculaValorINSS()

// Caso possua quebra, insere a última linha
insereLinhaRelatorio()

// -------------------------- Funcões do script ---------------------------------------

// Cálculo da Aposentadoria Especial
def getCalculoAposentadoriaEspecial() {
  //aposentadoria especial 15 anos
  totalCalc15 = (totalCalcApo15 * 12) / 100
  apo15 = Numeros.trunca(totalCalc15, 2)
  //aposentadoria especial 20 anos
  totalCalc20 = (totalCalcApo20 * 9) / 100
  apo20 = Numeros.trunca(totalCalc20, 2)
  //aposentadoria especial 25 anos
  totalCalc25 = (totalCalcApo25 * 6) / 100
  apo25 = Numeros.trunca(totalCalc25, 2)
  
  totalAposentEspecial = apo15 + apo20 + apo25
}

// Composição cálculo do valor INSS
def getCalculaValorINSS() {
  
  //apagar esta linha na conclusão da FOL-8653 e subtituir pelo 'processamento' selecionado no filtro do relatório
  TipoProcessamentoFamMat = 'MENSAL'
  tipoRecolhimento = "RECOLHIMENTO_FGTS_INFORMACOES_PREVIDENCIA"
  
  // Salário maternidade + Salário família
  DeducaoFamMat = totalSalarioFamilia + totalSalarioMaternidade
  
  // Arredonda totalizadores das bases
  baseInssTotal = Numeros.arredonda(baseInssTotal, 2)
  baseRealInssTotal = Numeros.arredonda(baseRealInssTotal, 2)
  baseInss13Total = Numeros.arredonda(baseInss13Total, 2)
  DescontoSeg = valorInssTotal + valorInss13Total
  // totalSestSenat += valorSestSenat
  
  
  

  
  
  //Cálculo da Base de cálculo da previdência Social 
  if (Processamento == 'DECIMO_TERCEIRO_SALARIO') {
    baseCalculoPrev = baseRealInssTotal
  } else {
    baseCalculoPrev = baseRealInssTotal + baseInss13Total
  }
  
  //baseCalculoPrev -= diasSemDireitoTotal
  baseCalculoPrev = Numeros.arredonda(baseCalculoPrev, 2)
  
  //Cálculo patronal
 //patronal = baseCalculoPrev * (empregadorPercent / 100)
  
  patronal = Numeros.trunca(patronal, 2)
  
  
  //imprimir "baseCalculoPrev: " + baseCalculoPrev
  //imprimir "patronal: " + patronal
  
  
  //Cálculo RATxFAP
  ratXfap = baseCalcRatFap * ((gilRat * fap) / 100)
  ratXfap = Numeros.trunca(ratXfap, 2)
  
  //Cálculo do Valor Total da Guia
  valorTotal = (((patronal + ratXfap + DescontoSeg + totalAposentEspecial) - DeducaoFamMat - devolucaoSegurado))
  
  // ------------ LOG DETOTALIZADORES DA GUIA -------------
  if (exibeLog.toString() == "SIM") {
    imprimir "-- INICIANDO LOG DE TOTALIZADORES --"
    //imprimir "---> Total Sest/Senat: ${valorSestSenat} " + totalSestSenat
    imprimir "Total de matrículas encontradas na seleção: " + contadorMatricula
    imprimir "-------- COLUNAS DO RELATÓRIO DE ENCARGOS --------"
    imprimir "---> Coluna Base do INSS: " + baseInssTotal
    imprimir "---> Coluna Dias sem direito: " + diasSemDireitoTotal
    imprimir "---> Coluna Base real do INSS: " + baseRealInssTotal
    imprimir "---> Coluna Base INSS 13º Salário: " + baseInss13Total
    imprimir "."
    imprimir "---> Dedução do INSS Patronal aplicado: " + deducaoInssPatronalTotal
    imprimir "."
    imprimir "----- QUADRO RESUMO DO RELATÓRIO DE ENCARGOS -----"
    imprimir "---> Base de cálculo da Previdência Social: " + baseCalculoPrev
    imprimir "---> Contribuição descontada dos funcionários: " + DescontoSeg
    imprimir "---> Valor total de aposentadorias especiais: " + totalAposentEspecial
    imprimir "---> Valor dos encargos patronais - INSS 20%: " + patronal
    imprimir ".............patronal = baseCalculoPrev * (empregadorPercent / 100)"
    imprimir ".............empregadorPercent: " + empregadorPercent
    imprimir "---> Valor dos encargos patronais - RATxFAP: " + ratXfap
    imprimir ".............ratXfap = baseCalcRatFap * ((gilRat * fap) / 100)"
    imprimir ".............baseCalcRatFap: " + baseCalcRatFap
    imprimir ".............gilRat: " + gilRat + " | fap: " + fap
    imprimir "."
    imprimir "---> Valor total das deduções: " + DeducaoFamMat
    imprimir ".............salarioFamilia: " + totalSalarioFamilia
    imprimir ".............salarioMaternidade: " + totalSalarioMaternidade
    imprimir "----------------------------------------------------------"
    imprimir "valorTotal = (patronal + ratXfap + DescontoSeg + totalAposentEspecial) - DeducaoFamMat"
    imprimir "Valor devido à Previdência Social: " + valorTotal
    imprimir "-- FINALIZANDO LOG DE TOTALIZADORES --"
  }
  
  // ----------- Parâmetro de juros - o cálculo é realizado no relatório/jasper -----------
  if (editValorInss > 0 && editJuros > 0) {
    editJuros = (editValorInss * editJuros) / 100
    editJuros = Numeros.trunca(editJuros, 2)
  } else {
    if (editValorInss == 0 && editJuros > 0) {
      editJuros = (valorTotal * editJuros) / 100
      editJuros = Numeros.trunca(editJuros, 2)
    }
  }
  if (processamentosSelecao.contains('DECIMO_TERCEIRO_SALARIO')) {
    competenciaFiltro = competenciaFiltro.formatar('13/yyyy')
  } else {
    competenciaFiltro = competenciaFiltro.formatar('MM/yyyy')
  }
  
  // fim função getCalculaValorINSS()
}

// ------------ Desconto patronal de auxilio maternidade  ---------
def getGerarComAfastamentoDescPatronal(categoriaTrabalhador, mensalIntegral, mensalComplementar, rescisaoIntegral, rescisaoComplementar, decimoTerceiroIntegral, competenciaFiltro , situacao, matriculaId) {
  if (decimoTerceiroIntegral) {
    if (competenciaFiltro.before(Datas.data(2015, 12, 01))) {
      return false
    }
  } else {
    if (competenciaFiltro.before(Datas.data(2015, 11, 01))) {
      return false
    }
  }
  
  eDescAfastamento = false
  def categoriaTrabalhadorPermitida = ["01", "04", "07", "12", "19", "20", "21"].contains(categoriaTrabalhador)
  if (categoriaTrabalhadorPermitida) {
    if (mensalIntegral || mensalComplementar || rescisaoIntegral || rescisaoComplementar) {
      def afastDescPatronal = ['LICENCA_MATERNIDADE', 'PRORROGACAO_DA_LICENCA_MATERNIDADE', 'ABORTO_NAO_CRIMINOSO', 'ADOCAO_GUARDA_JUDICIAL_DE_CRIANCA']
      def afastamentos = getAfastamento(competenciaFiltro, matriculaId, rescisaoIntegral)
      for(afast in afastamentos) {
        if (afastDescPatronal.contains(afast.tipoAfastamento.classificacao.toString())){
          eDescAfastamento = true
        }
      }
      return eDescAfastamento
    }
    if (decimoTerceiroIntegral) {
      eDescAfastamento = true
    }
  }
  return eDescAfastamento
}

def getAfastamento(competenciaFiltro, matriculaId, rescisaoIntegral) {  
  def filtroAfastamento = CommonsSefip.getCriarFiltroBuscarAfastamentos(competenciaFiltro, matriculaId, rescisaoIntegral)
  return afastamento.busca(campos: "tipoAfastamento.classificacao, inicioAfastamento", criterio: filtroAfastamento, ordenacao: "id").collect { it }
}

def getFolha(List dadosRemuneracoes, tipoProcessamento, subTipoProcessamento) {
  def folha = dadosRemuneracoes.find { it ->
    if (it.tipoProcessamento == tipoProcessamento && it.subTipoProcessamento == subTipoProcessamento) {
      return true
    }
  }
  
  if (folha) {
    return folha
  }
  
  return [:]
}


def getValorEventoFolha(campos, idFolha, criterio) {
  def valor = 0.00
  dadosFolha.buscaEventosDaFolha(campos: campos, parametros: [idFolha: idFolha], criterio: criterio).each() { item ->
    valor += item.valorCalculado
  }
  return valor
}


def limpaValores() {
  entidade = ""
  cnpj = ""
  rua = ""
  numero = ""
  cep = ""
  bairro = ""
  cidade = ""
  estado = ""
  gps = ""
  empregadorPercent = 0
  gilRat = 0
  Processamento = ""
  matricula = 0
  valorTotal = 0
  complemento = ""
  tipoLogradouro = ""
  situacao = ""
  DescontoSeg = 0
  baseInssTotal = 0
  diasSemDireitoTotal = 0
  baseRealInssTotal = 0
  baseInss13Total = 0
  baseCalcRatFap = 0
  valorInssTotal = 0
  valorInss13Total = 0
  totalSalarioFamilia = 0
  totalSalarioMaternidade = 0
  totalCalcApo15 = 0
  totalCalcApo20 = 0
  totalCalcApo25 = 0
  totalSestSenat = 0
  patronal = 0 //Incidente DE-14526
}


// Insere Linha no relatório
def insereLinhaRelatorio() {
  if (exibeLog.toString() == "SIM") {
    imprimir "inserindo linha ${matricula}"
  }
  if ((baseInssTotal + baseInss13Total) > 0) {
    dadosRelatorio << [
      entidade         	: entidade,
      cnpj             	: cnpj,
      rua              	: rua,
      numero           	: numero,
      cep              	: cep,
      bairro           	: bairro,
      cidade           	: cidade,
      estado           	: estado,
      DescontoSeg      	: DescontoSeg,
      gps              	: gps,
      empregadorPercent	: empregadorPercent,
      gilRat           	: gilRat,
      Processamento    	: Processamento,
      matricula        	: matricula,
      editJuros        	: editJuros,
      valorTotal       	: valorTotal,
      edit7            	: edit7,
      edit7Desc        	: edit7Desc,
      edit8            	: edit8,
      edit8Desc        	: edit8Desc,
      editValorInss    	: editValorInss,
      competenciaFiltro	: competenciaFiltro,
      complemento      	: complemento,
      tipoLogradouro   	: tipoLogradouro,
      situacao         	: situacao,
      editCodPag       	: editCodPag,
      quebraDescricao  	: quebraAtual,
      valorSestSenat  	: totalSestSenat
    ]
  }
}

if (quebra == 'secretaria') {
  dadosRelatorio.sort { o1, o2 -> o1.quebraDescricao <=> o2.quebraDescricao }
}

dadosRelatorio.each { item ->
  imprimir item.valorTotal
  fonte.inserirLinha (
    entidade			: item.entidade,
    cnpj				: item.cnpj,
    rua					: item.rua,
    numero				: item.numero,
    cep					: item.cep,
    bairro				: item.bairro,
    cidade				: item.cidade,
    estado				: item.estado,
    DescontoSeg			: item.DescontoSeg,
    gps					: item.gps,
    empregadorPercent	: item.empregadorPercent,
    gilRat				: item.gilRat,
    Processamento		: item.Processamento,
    matricula			: item.matricula,
    editJuros			: item.editJuros,
    valorTotal			: item.valorTotal,
    edit7				: item.edit7,
    edit7Desc			: item.edit7Desc,
    edit8				: item.edit8,
    edit8Desc			: item.edit8Desc,
    editValorInss		: item.editValorInss,
    competenciaFiltro	: item.competenciaFiltro,
    complemento			: item.complemento,
    tipoLogradouro		: item.tipoLogradouro,
    situacao			: item.situacao,
    editCodPag			: item.editCodPag,
    quebraDescricao		: item.quebraDescricao,
    valorSestSenat		: item.valorSestSenat
  )
}

retornar fonte
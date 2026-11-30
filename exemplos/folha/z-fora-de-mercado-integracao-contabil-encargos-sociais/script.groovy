fonteDados = [
  folha  : Dados.folha.v2,
  minhafolha  : Dados."folha-minhafolha".v1,
  pessoal: Dados.pessoal.v2
]

UtilParam = importar('utilitario_parametro') 
def IntegracaoService = importar('integracao_contabil_service').inicializar(Dados.'folha-integracao'.v1)
def commonsContabil = importar('integracao_contabil_commons')

def protocoloExecucao = Execucao.atual.protocolo
def integracaoId = parametros.integracaoId.valor
def configuracaoIntegracaoId = parametros.configuracaoIntegracaoId.valor
def tipoDespesa = parametros.classificacao.valor
def tipoIntegracao = parametros.tipoIntegracao.valor

descricaoEncargos = [
  [descricao: "Previdência Federal"],
  [descricao: "FGTS"],
  [
    tipo     : "PREVIDENCIA_ESTADUAL",
    descricao: "Previdência Estadual - Patronal Fundo",
    base     : "totalBaseCalculoPrevEstadual",
    base13Sal: "totalBaseCalculoPrevEstadual13Salario"
  ],
  [
    tipo     : "PREVIDENCIA_ESTADUAL",
    descricao: "Previdência Estadual - Patronal Taxa",
    base     : "totalBaseCalculoPrevEstadual",
    base13Sal: "totalBaseCalculoPrevEstadual13Salario"
  ],
  [
    tipo     : "PREVIDENCIA_ESTADUAL",
    descricao: "Previdência Estadual - Patronal Aportes",
    base     : "totalBaseCalculoPrevEstadual",
    base13Sal: "totalBaseCalculoPrevEstadual13Salario"
  ],
  [
    tipo     : "PREVIDENCIA_PROPRIA",
    descricao: "Previdência Municipal - Patronal Fundo",
    base     : "totalBaseCalculoFundoPrev",
    base13Sal: "totalBaseCalculoFundoPrev13Salario"
  ],
  [
    tipo     : "PREVIDENCIA_PROPRIA",
    descricao: "Previdência Municipal - Patronal Taxa",
    base     : "totalBaseCalculoFundoPrev",
    base13Sal: "totalBaseCalculoFundoPrev13Salario"
  ],
  [
    tipo     : "PREVIDENCIA_PROPRIA",
    descricao: "Previdência Municipal - Patronal Aportes",
    base     : "totalBaseCalculoFundoPrev",
    base13Sal: "totalBaseCalculoFundoPrev13Salario"
  ],
  [
    tipo     : "ASSISTENCIA_MUNICIPAL",
    descricao: "Assistência Municipal - Patronal Fundo",
    base     : "totalBaseCalculoFundoAssist",
    base13Sal: "totalBaseCalculoFundoAssist13Salario"
  ],
  [
    tipo     : "ASSISTENCIA_MUNICIPAL",
    descricao: "Assistência Municipal - Patronal Taxa",
    base     : "totalBaseCalculoFundoAssist",
    base13Sal: "totalBaseCalculoFundoAssist13Salario"
  ],
  [
    tipo     : "ASSISTENCIA_MUNICIPAL",
    descricao: "Assistência Municipal - Patronal Aportes",
    base     : "totalBaseCalculoFundoAssist",
    base13Sal: "totalBaseCalculoFundoAssist13Salario"
  ],
  [
    tipo     : "FUNDO_FINANCEIRO",
    descricao: "Fundo Financeiro - Patronal Fundo",
    base     : "totalBaseCalculoFundoFinanc",
    base13Sal: "totalBaseCalculoFundoFinanc13Salario"
  ],
  [
    tipo     : "FUNDO_FINANCEIRO",
    descricao: "Fundo Financeiro - Patronal Taxa",
    base     : "totalBaseCalculoFundoFinanc",
    base13Sal: "totalBaseCalculoFundoFinanc13Salario"
  ],
  [
    tipo     : "FUNDO_FINANCEIRO",
    descricao: "Fundo Financeiro - Patronal Aportes",
    base     : "totalBaseCalculoFundoFinanc",
    base13Sal: "totalBaseCalculoFundoFinanc13Salario"
  ]
]

def integracaoContabil = IntegracaoService.getIntegracaoContabil(integracaoId)
imprimir integracaoContabil

def configuracaoIntegracaoContabil = IntegracaoService.getConfiguracaoIntegracaoContabil(configuracaoIntegracaoId, tipoDespesa)
listMatricula = [:]

tipoProcessamentoConsolidacao = integracaoContabil.tipoProcessamento
if (tipoProcessamentoConsolidacao == "DECIMO_TERCEIRO_SALARIO") {
  tipoProcessamentoConsolidacao = "DECIMO_TERCEIRO"
}

if (integracaoContabil.subTipoProcessamento && integracaoContabil.subTipoProcessamento != "INTEGRAL") {
  tipoProcessamentoConsolidacao = tipoProcessamentoConsolidacao + "_" + integracaoContabil.subTipoProcessamento
}

selecaoAvancada = null
if (integracaoContabil.selecaoAvancada) {
  selecaoAvancada = "id in (${integracaoContabil.selecaoAvancada.id})"
}

criterioMatriculasHistoricas = null
if (integracaoContabil.matriculasId) {
  criterioMatriculasHistoricas = "(origem.id in (${integracaoContabil.matriculasId.join(',')}) or id in (${integracaoContabil.matriculasId.join(',')}))"  
}
camposMatriculasHistoricas = "id,inicioVigencia,organograma(id,descricao,numero),origem(id)"
matriculasHistoricas = fonteDados.pessoal.historicoMatricula.buscaHistoricoMatricula(campos: camposMatriculasHistoricas, criterio: criterioMatriculasHistoricas,parametros:["selecaoAvancada": selecaoAvancada?:"","inicioVigencia":"${UtilParam.retornaInicioFimMes(integracaoContabil.competencia).fim.format("yyyy-MM-dd'T'23:59:59")}"]).collect{[id:it.origem?.id?: it.id,organograma:it.organograma]}
imprimir "matriculasHistoricas: " +matriculasHistoricas

competencia = UtilParam.retornaInicioFimMes(integracaoContabil.competencia).inicio
tipoProcessamento = integracaoContabil.tipoProcessamento
subTipoProcessamento = integracaoContabil.subTipoProcessamento
matriculasIds = integracaoContabil.matriculasId.toString()

def criterioFolha = "matricula.tipo in ('FUNCIONARIO', 'AUTONOMO') and competencia = '${competencia.formatar('yyyy-MM')}' and tipoProcessamento = '${tipoProcessamento}' and subTipoProcessamento = '${subTipoProcessamento}' "
if (!isDateNull(integracaoContabil.dataPagamentoInicial) && !isDateNull(integracaoContabil.dataPagamentoFinal)) {
  criterioFolha += " and (dataPagamento >= ${integracaoContabil.dataPagamentoInicial.formatar("yyyy-MM-dd")} and dataPagamento <= ${integracaoContabil.dataPagamentoFinal.formatar("yyyy-MM-dd")})"
}
camposFolhasMatriculas = "subTipoProcessamento, tipoProcessamento, id, matricula(organograma(id, numero, descricao), tipo, codigoMatricula(numero, contrato), pessoa(nome, cpf,sexo, id), id, funcionario(ocorrenciaSefip, vinculoEmpregaticio(descricao, id), previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro,previdenciaFederal, optanteFgts), conselheiroTutelar(vinculoEmpregaticio(descricao, id), previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, previdenciaFederal)), isConselheiroTutelar, competencia, abatimentoInss, totalBaseCalculoINSSFerias, totalBaseCalculoINSSEventosReplicados, totalBaseCalculoINSS13Salario, totalEventoABATSALM13, totalBaseCalculoINSS, totalEventoABATSALM, totalEventoDESCHAUXMAT, totalEventoFGTS, totalEventoFGTS13SAL, totalEventoFGTSAVPRE, totalBaseCalculoPrevEstadual, totalBaseCalculoPrevEstadual13Salario, totalBaseCalculoFundoPrev, totalBaseCalculoFundoPrev13Salario, totalBaseCalculoFundoAssist, totalBaseCalculoFundoAssist13Salario, totalBaseCalculoFundoFinanc, totalBaseCalculoFundoFinanc13Salario, totalBaseCalculoFgts, totalBaseCalculoFgts13Salario, totalBaseCalculoFgtsAvisoPrevio, totalEventoFGTSSOBFERIAS, totalEventoAUXDOENCA15DIAS, totalEventoPRORROGAUXMAT11770, eventos(configuracaoEventoId, replicado, tipo, descricaoEvento, codigoEvento, valorCalculado)"

imprimir "criterioFolha: " + criterioFolha   
fonteFolhasMatriculas = fonteDados.folha.remuneracoes.buscaComEventos(campos: camposFolhasMatriculas, criterio: criterioFolha)  
matriculasHistoricas = matriculasHistoricas.findAll{configuracaoIntegracaoContabil.organogramasId.contains(it.organograma.id)}
folhasIntegracao = fonteFolhasMatriculas.findAll{f->matriculasHistoricas?.id.contains(f.matricula.id)}

imprimir "folhasIntegracao: " + folhasIntegracao

organogramasMatricula = [:]
organogramasIntegracao = [:]
inconsistenciaOrganograma = []
inconsistenciaFuncionario = []

imprimir "INICIANDO A BUSCA DE DADOS DAS FOLHAS"
for (folha in folhasIntegracao) {
  def organogramaNumero = ""
  def organogramaDescricao = ""
  def isConselheiroTutelar = folha.isConselheiroTutelar
  
  if (folha.matricula.organograma.numero != null || folha.matricula.organograma.numero != "") {
    organogramaNumero = folha.matricula.organograma.numero
    organogramaDescricao = folha.matricula.organograma.descricao
  }
  
  historico = matriculasHistoricas.find{it.id==folha.matricula.id}
  if(historico){
    organogramaNumero = historico.organograma.numero
    organogramaDescricao = historico.organograma.descricao
  }
  
  if (!organogramasIntegracao.containsKey(organogramaNumero)) {
    organogramasIntegracao[organogramaNumero] = organogramaDescricao
  }
  
  if (!organogramasMatricula.containsKey(organogramaNumero)) {
    organogramasMatricula[organogramaNumero] = [:]
  }
  
  def vinculoEmpregaticio = "Não Informado"
  if (folha.matricula.tipo.toUpperCase() == 'APOSENTADO') {
    vinculoEmpregaticio = "APOSENTADO"
  } else if (folha.matricula.tipo.toUpperCase() == 'PENSIONISTA') {
    vinculoEmpregaticio = "PENSIONISTA"
  } else if (folha.matricula.tipo.toUpperCase() == 'ESTAGIARIO') {
    vinculoEmpregaticio = "ESTAGIARIO"
  } else if (folha.matricula.tipo.toUpperCase() == 'AUTONOMO') {
    vinculoEmpregaticio = "AUTONOMO"
  } else if (folha.matricula.tipo.toUpperCase() == 'FUNCIONARIO') {
    vinculoEmpregaticio = folha?.matricula?.funcionario?.vinculoEmpregaticio?.descricao
    if (isConselheiroTutelar) {
      vinculoEmpregaticio = folha?.matricula?.conselheiroTutelar?.vinculoEmpregaticio?.descricao
    }
  }
  
  if (!organogramasMatricula[organogramaNumero].containsKey(vinculoEmpregaticio)) {
    organogramasMatricula[organogramaNumero][vinculoEmpregaticio] = []
  }
  
  organogramasMatricula[organogramaNumero][vinculoEmpregaticio] << folha
}

imprimir "INICIANDO A GERAÇÃO DOS DADOS OBTIDOS NA CONSULTA DAS FOLHAS"
def encargosConteudo = []
organogramasMatricula.each { organogramaNumero, vinculoEmpregaticio ->
  vinculoEmpregaticio.each { keyVinculo, folhas ->
    def encargosListaConteudo = [:]    
    def eventosDeducao = [:]
    def vinculoEmpregaticioId = ""
    for (folha in folhas) {
      def matriculaFolha = folha.matricula
      def isConselheiroTutelar = folha.isConselheiroTutelar
      if (matriculaFolha.tipo == "FUNCIONARIO") {
        vinculoEmpregaticioId = matriculaFolha.funcionario.vinculoEmpregaticio.id
        if (isConselheiroTutelar) {
          vinculoEmpregaticioId = matriculaFolha.conselheiroTutelar.vinculoEmpregaticio.id
        }
      }    
      
      def codMatricula
      if (matriculaFolha.codigoMatricula.contrato != null && matriculaFolha.codigoMatricula.contrato != 0) {
        codMatricula = matriculaFolha.codigoMatricula.numero + "/" + matriculaFolha.codigoMatricula.contrato
      } else {
        codMatricula = matriculaFolha.codigoMatricula.numero
      }
      imprimir "###############################################"
      imprimir "${codMatricula} - ${matriculaFolha.pessoa.nome}"
      
      // -------------------------- Abatimento INSS patronal --------------------------
      if(matriculaFolha.funcionario.previdenciaFederal || matriculaFolha.conselheiroTutelar.previdenciaFederal || matriculaFolha.tipo == "AUTONOMO"){
        def paramentroIsencaoInssPatronalSobreAfastamento = IntegracaoService.getParametroIsencaoPatronalByFonteFolha(fonteDados)
        def categoriaTrabalhador = IntegracaoService.vinculoEmpregaticioByFonteFolha(fonteDados, matriculaFolha.tipo, vinculoEmpregaticioId).codigoSefip
        def categoriaTrabalhadorINSSPatronal = ["01", "04", "07", "12", "19", "20", "21"].contains(categoriaTrabalhador)
        def afastamentoLicencaMaternidadeAbortoAdocao = IntegracaoService.afastamentoLicencaMaternidadeAbortoAdocaoByFonteFolha(fonteDados, integracaoContabil.competencia, matriculaFolha.id, integracaoContabil.tipoProcessamento)
        
        isentaINSSPatronalSobreAfastamentos = paramentroIsencaoInssPatronalSobreAfastamento && categoriaTrabalhadorINSSPatronal && afastamentoLicencaMaternidadeAbortoAdocao
      }else{
        isentaINSSPatronalSobreAfastamentos = false
      }
      // ------------------------------------------------------------------------------
      
      def filtroConfigEncargoSocial = "inicioVigencia <= '${folha.competencia.toString()}'"
      def configuracaoEncargoSocial = IntegracaoService.configuracaoEncargoSocialByFonteFolha(fonteDados, filtroConfigEncargoSocial)
      
      if (!configuracaoEncargoSocial) {
        suspender "Não foi possível localizar a configuração de encargos sociais vigente para a competência ${Datas.formatar(commonsContabil.converterYearmonthParaLocalDate(folha.competencia), "dd-MM-yyyy")}. Encerrando execução."
      }
      
      if (!encargosListaConteudo.containsKey(keyVinculo)) {
        encargosListaConteudo[keyVinculo] = [:]
      }
      
      deducoes = []
      descricaoEncargos.each { encargo ->
        def valorEncargo = 0.0
        def baseExcedente = 0.0
        def descricaoEncargo = encargo.descricao
        
        if (descricaoEncargo == 'Previdência Federal') {
          baseExcedente = folha.abatimentoInss
          if (folha.totalBaseCalculoINSSFerias > 0 || folha.totalBaseCalculoINSSEventosReplicados > 0) {
            imprimir ">>> Férias"
            descricaoEncargo = 'Previdência Federal de Férias'
            
            def baseInssFerias = folha.totalBaseCalculoINSSFerias > 0 ? folha.totalBaseCalculoINSSFerias : folha.totalBaseCalculoINSSEventosReplicados
            imprimir "- Base de INSS Férias ou Férias replicadas: ${baseInssFerias}"
            
            valorEncargo = calcularPrevidenciaFederal(baseInssFerias, matriculaFolha, configuracaoEncargoSocial, isConselheiroTutelar)
            imprimir "-- Valor de encargo calculado: ${valorEncargo}"
            
            adicionarEncargoNaLista(encargosListaConteudo, valorEncargo, integracaoContabil.arredondarValores, keyVinculo, descricaoEncargo, organogramaNumero, organogramasIntegracao, folha, isentaINSSPatronalSobreAfastamentos)
          }
          
          if (folha.totalBaseCalculoINSS13Salario > 0) {
            imprimir ">>> 13º"
            descricaoEncargo = 'Previdência Federal de Décimo Terceiro'
            
            def baseInss13 = folha.totalBaseCalculoINSS13Salario          
            if (isentaINSSPatronalSobreAfastamentos) {
              baseInss13 -= folha.totalEventoABATSALM13
              //baseInss13 -= folha.totalEventoDESCHAUXMAT13SAL
              if (baseInss13 < 0) {
                baseInss13 = 0
              }
            }
            imprimir "- Base de INSS 13º: ${baseInss13}"
            
            valorEncargo = calcularPrevidenciaFederal(baseInss13, matriculaFolha, configuracaoEncargoSocial, isConselheiroTutelar)
            imprimir "-- Valor de encargo calculado: ${valorEncargo}"
            
            adicionarEncargoNaLista(encargosListaConteudo, valorEncargo, integracaoContabil.arredondarValores, keyVinculo, descricaoEncargo, organogramaNumero, organogramasIntegracao, folha, isentaINSSPatronalSobreAfastamentos)
          }
          
          if (folha.totalBaseCalculoINSS > 0) {
            imprimir ">>> Mensal"
            descricaoEncargo = 'Previdência Federal'
            
            def baseInssMensal = folha.totalBaseCalculoINSS - folha.totalBaseCalculoINSSEventosReplicados - baseExcedente           
            if (isentaINSSPatronalSobreAfastamentos) {
              baseInssMensal -= folha.totalEventoABATSALM
              baseInssMensal -= folha.totalEventoDESCHAUXMAT
              if (baseInssMensal < 0) {
                baseInssMensal = 0
              }
            }
            imprimir "- Base de INSS: ${baseInssMensal}"
            
            valorEncargo = calcularPrevidenciaFederal(baseInssMensal, matriculaFolha, configuracaoEncargoSocial, isConselheiroTutelar)
            imprimir "-- Valor de encargo calculado: ${valorEncargo}"
            
            adicionarEncargoNaLista(encargosListaConteudo, valorEncargo, integracaoContabil.arredondarValores, keyVinculo, descricaoEncargo, organogramaNumero, organogramasIntegracao, folha, isentaINSSPatronalSobreAfastamentos)
          }
        }
        
        if (matriculaFolha.tipo == 'FUNCIONARIO') {
          def matriculaPrevidenciaEstadual = (matriculaFolha.funcionario.previdenciaEstadual || matriculaFolha.conselheiroTutelar.previdenciaEstadual) && encargo.tipo == "PREVIDENCIA_ESTADUAL"
          def matriculaFundoAssistencia = (matriculaFolha.funcionario.previdenciaFundoAssistencia || matriculaFolha.conselheiroTutelar.previdenciaFundoAssistencia) && encargo.tipo == "ASSISTENCIA_MUNICIPAL"
          def matriculaPrevidenciaPropria = (matriculaFolha.funcionario.previdenciaFundoPrevidencia || matriculaFolha.conselheiroTutelar.previdenciaFundoPrevidencia) && encargo.tipo == "PREVIDENCIA_PROPRIA"
          def matriculaFundoFinanceiro = (matriculaFolha.funcionario.previdenciaFundoFinanceiro || matriculaFolha.conselheiroTutelar.previdenciaFundoFinanceiro) && encargo.tipo == "FUNDO_FINANCEIRO"
          
          if (descricaoEncargo == 'FGTS' && matriculaFolha.funcionario != [:] && matriculaFolha.funcionario.optanteFgts) {            
            if (integracaoContabil.tipoProcessamento == 'DECIMO_TERCEIRO_SALARIO' && integracaoContabil.subTipoProcessamento == 'ADIANTAMENTO') {
              valorEncargo = 0
              imprimir "${codMatricula} - ${matriculaFolha.pessoa.nome}: O valor do 'FGTS 13º', quando existente no processamento 13º salário (adiantamento), é encaminhado juntamente com os encargos de FGTS do processamento mensal (integral) da competência. Por isso o valor do FGTS do 13º da matrícula será zerado"
            } else {
              def totalEventoFGTS = folha.totalEventoFGTS ? folha.totalEventoFGTS : 0
              def totalEventoFGTS13SAL = folha.totalEventoFGTS13SAL ? folha.totalEventoFGTS13SAL : 0
              def totalEventoFGTSAVPRE = folha.totalEventoFGTSAVPRE ? folha.totalEventoFGTSAVPRE : 0
              totalFGTS13ADT = getFgts13Adt(matriculaFolha.id, fonteDados)
              
              valorEncargo = totalEventoFGTS + totalEventoFGTS13SAL + totalEventoFGTSAVPRE + totalFGTS13ADT
            }                        
            
            adicionarEncargoNaLista(encargosListaConteudo, valorEncargo, integracaoContabil.arredondarValores, keyVinculo, descricaoEncargo, organogramaNumero, organogramasIntegracao, folha, isentaINSSPatronalSobreAfastamentos)
          } else if (encargo.tipo && encargo.base && encargo.base13Sal && (matriculaPrevidenciaEstadual || matriculaFundoAssistencia || matriculaPrevidenciaPropria || matriculaFundoFinanceiro)) {
            def previdencia = configuracaoEncargoSocial.previdencias.find { it.tipoPrevidencia == encargo.tipo }
            def percentual = 0
            
            if (comparaSubTipoEncargo(descricaoEncargo, "taxa")) {
              percentual = previdencia.taxaAdministrativaContribuicaoEntidade ? previdencia.taxaAdministrativaContribuicaoEntidade : 0
            } else if (comparaSubTipoEncargo(descricaoEncargo, "aportes")) {
              percentual = previdencia.indiceAporteContribuicaoEntidade ? previdencia.indiceAporteContribuicaoEntidade : 0
            } else if (comparaSubTipoEncargo(descricaoEncargo, "fundo")) {
              percentual = previdencia.fundoContribuicaoEntidade ? previdencia.fundoContribuicaoEntidade : 0
            }
            
            def valorBase = folha[encargo.base]
            def valorBase13Sal = folha[encargo.base13Sal]
            valorEncargo = (percentual / 100) * ((valorBase ? valorBase : 0) + (valorBase13Sal ? valorBase13Sal : 0))
            
            adicionarEncargoNaLista(encargosListaConteudo, valorEncargo, integracaoContabil.arredondarValores, keyVinculo, descricaoEncargo, organogramaNumero, organogramasIntegracao, folha, isentaINSSPatronalSobreAfastamentos)
          }
        }
        
        if (!encargo.tipo || comparaSubTipoEncargo(descricaoEncargo, "fundo")) {
          for (evento in folha.eventos) {
            def listTiposEventos = ['VENCIMENTO', 'PROVENTO', 'INFORMATIVO_MENOS']
            
            if (configuracaoIntegracaoContabil.eventosId.contains(evento.configuracaoEventoId) && listTiposEventos.contains(evento.tipo)) {
              def filtroConfiguracaoEvento = "id = ${evento.configuracaoEventoId}"
              def dadosConfiguracaoEvento = fonteDados.folha.configuracaoEvento.busca(campos: "tiposPrevidencia", criterio: filtroConfiguracaoEvento, primeiro: true)
              
              if ((descricaoEncargo == 'Previdência Federal' && dadosConfiguracaoEvento.tiposPrevidencia.contains("FEDERAL")) ||
                  (descricaoEncargo == 'Previdência Federal de Férias' && dadosConfiguracaoEvento.tiposPrevidencia.contains("FEDERAL")) ||
                  (descricaoEncargo == 'Previdência Federal de Décimo Terceiro' && dadosConfiguracaoEvento.tiposPrevidencia.contains("FEDERAL")) ||
                  (encargo.tipo == 'PREVIDENCIA_ESTADUAL' && dadosConfiguracaoEvento.tiposPrevidencia.contains("ESTADUAL")) ||
                  (encargo.tipo == 'ASSISTENCIA_MUNICIPAL' && dadosConfiguracaoEvento.tiposPrevidencia.contains("FUNDO_ASSISTENCIA")) ||
                  (encargo.tipo == 'PREVIDENCIA_PROPRIA' && dadosConfiguracaoEvento.tiposPrevidencia.contains("FUNDO_PREVIDENCIA")) ||
                  (encargo.tipo == 'FUNDO_FINANCEIRO' && dadosConfiguracaoEvento.tiposPrevidencia.contains("FUNDO_FINANCEIRO"))) {
                
                if (!eventosDeducao.containsKey(descricaoEncargo)) {
                  eventosDeducao[descricaoEncargo] = [:]
                }
                
                if (!eventosDeducao[descricaoEncargo].containsKey(evento.configuracaoEventoId)) {
                  eventosDeducao[descricaoEncargo][evento.configuracaoEventoId] = [
                    descricaoEvento: evento.descricaoEvento,
                    numeroEvento   : evento.codigoEvento.toString(),
                    valor          : evento.valorCalculado
                  ]
                } else {
                  eventosDeducao[descricaoEncargo][evento.configuracaoEventoId].valor += evento.valorCalculado
                }
              }
            }
          }
        }
      }
    }
    
    encargosListaConteudo.each { conteudos ->
      conteudos.value.each { key, conteudo ->
        eventosDeducao[conteudo.descricaoEncargo].each { deducao ->
          if (!conteudo.containsKey('deducoes')) {
            conteudo << [deducoes: []]
          }
          conteudo.deducoes << deducao.value
        }
        encargosConteudo << conteudo
      }
    }
  }
}

imprimir "MONTANDO O JSON DE DADOS PARA ENVIO"
identificadorNegocio = integracaoContabil.id.toString().concat(configuracaoIntegracaoContabil.idOrigem.toString()).concat(integracaoContabil.idOrigem.toString())
jsonRetornoResultadoConsolidacao = [
  identificadorNegocio    : identificadorNegocio,
  configuracaoIntegracaoId: integracaoId,
  classificacao           : tipoDespesa,
  entidadeContabilId      : configuracaoIntegracaoContabil.id,
  conteudo                : [
    idIntegracao     : identificadorNegocio,
    entidade         : [
      nome: configuracaoIntegracaoContabil.nomeEntidade,
      cnpj: configuracaoIntegracaoContabil.cnpjEntidade
    ],
    tipoProcessamento: tipoProcessamentoConsolidacao,
    competencia      : integracaoContabil.competencia.substring(5).toInteger(),
    exercicio        : configuracaoIntegracaoContabil.exercicio.toInteger(),
    encargos         : encargosConteudo
  ],
  relacionados            : [],
  tipoIntegracao          : tipoIntegracao
]

def jsonEnvio = JSON.escrever(jsonRetornoResultadoConsolidacao)
imprimir "jsonEnvio : " + jsonEnvio

mensagemInconsistencia = ""
if(!jsonRetornoResultadoConsolidacao.conteudo.encargos){
  mensagemInconsistencia += "Não há valores a serem integrados nesta competência!"
}
if(inconsistenciaOrganograma){
  mensagemInconsistencia += "Existem organogramas que tiveram o valor a empenhar menor que o valor de dedução, este valor deverá ser efetivado manualmente no contábil para estes organogramas. Por este motivo não foram integrados os seguintes organogramas: ${inconsistenciaOrganograma.join(',')}"
}
if(inconsistenciaFuncionario){
  mensagemInconsistencia += "Existem funcionarios que tiveram o valor zerado, segue as matriculas com inconsitencia: ${inconsistenciaFuncionario.join(',')}"
}
if(mensagemInconsistencia){
  imprimir "Adicionado inconsistencia '${mensagemInconsistencia}' na integração ${integracaoContabil.idOrigem}"
  fonteDados.minhafolha.integracaoContabilInconsistencia.criar(
    conteudo: [
      integracaoContabil:[
        id: integracaoContabil.idOrigem
      ],    
      situacao: "ALERTA",
      mensagem: mensagemInconsistencia.substring(0,Math.min(mensagemInconsistencia.length(), 1000))	
    ]
  )
}

IntegracaoService.consolidar([jsonRetornoResultadoConsolidacao])
IntegracaoService.finalizar(protocoloExecucao, integracaoContabil, tipoIntegracao)

// FIM DA EXECUÇÃO DO ENVIO DE DADOS

def getClassificacaoProvisao(folha, descricaoEncargo) {
  if (hasDecimoTerceiroIntegralCompetenciaAnterior(folha)) {
    return '';
  }
  def filtroProvisaoMatricula = "matricula.id = ${folha.matricula.id} and competencia = '${folha.competencia.toString()}'"
  if ("Previdência Federal de Férias".equals(descricaoEncargo)) {
    filtroProvisaoMatricula += " and tipoProvisao = 'FERIAS'"
    def possuiBaixa = false
    for (item in fonteDados.folha.provisao.busca(campos: "id, competencia", criterio: filtroProvisaoMatricula)) {
      possuiBaixa = getConsultaProvisaoMatriculaEncargo(item)
      if (possuiBaixa)
      break;
    }
    return possuiBaixa ? "BAIXA_APROPRIACAO_FERIAS" : ''
  } else if ("Previdência Federal de Décimo Terceiro".equals(descricaoEncargo)) {
    filtroProvisaoMatricula += " and tipoProvisao = 'DECIMO_TERCEIRO'"
    def possuiBaixa13 = false
    for (item in fonteDados.folha.provisao.busca(campos: "id, competencia", criterio: filtroProvisaoMatricula)) {
      possuiBaixa13 = getConsultaProvisaoMatriculaEncargo(item)
      if (possuiBaixa13)
      break;
    }
    return possuiBaixa13 ? "BAIXA_APROPRIACAO_DECIMO_TERCEIRO" : ''
  }
  return ''
}

def hasDecimoTerceiroIntegralCompetenciaAnterior(folha) {
  if (folha.tipoProcessamento == 'DECIMO_TERCEIRO_SALARIO' && folha.subTipoProcessamento == 'INTEGRAL' && folha.competencia.getMonthValue() == 12) {
    codigoMatricula = folha.matricula.codigoMatricula;
    
    fonteRemuneracoes = Dados.folha.v2.remuneracoes;
    filtroRemuneracoes = "competencia >= '${folha.competencia.getYear()}-01' and competencia < '${folha.competencia}' and subTipoProcessamento = 'INTEGRAL' and tipoProcessamento = 'DECIMO_TERCEIRO_SALARIO' and matricula.codigoMatricula.numero = ${codigoMatricula.numero} and matricula.codigoMatricula.contrato = ${codigoMatricula.contrato}";
    
    return fonteRemuneracoes.busca(criterio: filtroRemuneracoes).size() > 0;
  }
  return false;
}

def getConsultaProvisaoMatriculaEncargo(provisaoMatricula) {
  def valor = 0.0
  if (provisaoMatricula.id == null || provisaoMatricula.id == 0) {
    return false
  }
  def filtroProvisaoEncargo = 'id = ' + provisaoMatricula.id
  fonteDados.folha.provisao.buscaEncargos(campos: "valorBaixa(total, patronal, ratFap, fundo, aporte, taxa)", parametros: [id: provisaoMatricula.id]).each { item ->
    valor += item.valorBaixa.patronal
    valor += item.valorBaixa.ratFap
    valor += item.valorBaixa.fundo
    valor += item.valorBaixa.aporte
    valor += item.valorBaixa.taxa
  }
  return valor.compareTo(BigDecimal.ZERO) > 0
}

def calcularPrevidenciaFederal(baseInss, matriculaFolha, configuracaoEncargoSocial, isConselheiroTutelar) {
  def rat = 0, fap = 0, valorTotalPrevFed = 0
  
  if (matriculaFolha.tipo == 'FUNCIONARIO' && !isConselheiroTutelar) {
    rat = configuracaoEncargoSocial.encargosGeral.percentualGilRat ? configuracaoEncargoSocial.encargosGeral.percentualGilRat : 0
    fap = configuracaoEncargoSocial.encargosGeral.fap ? configuracaoEncargoSocial.encargosGeral.fap : 0
  }
  
  def percentualInssEmpregador = configuracaoEncargoSocial.encargosGeral.percentualInssEmpregador ? configuracaoEncargoSocial.encargosGeral.percentualInssEmpregador : 0
  def ocorrenciaSefip = ''
  def baseCalc15 = 0
  def baseCalc20 = 0
  def baseCalc25 = 0
  
  if (matriculaFolha.tipo == 'FUNCIONARIO' && !isConselheiroTutelar) {
    
    if (matriculaFolha.funcionario.ocorrenciaSefip.toString() == 'EXPOSTO_APOSENTADORIA_15_ANOS') {
      baseCalc15 = (baseInss * 12) / 100
    }
    
    if (matriculaFolha.funcionario.ocorrenciaSefip.toString() == 'EXPOSTO_APOSENTADORIA_20_ANOS') {
      baseCalc20 = (baseInss * 9) / 100
    }
    
    if (matriculaFolha.funcionario.ocorrenciaSefip.toString() == 'EXPOSTO_APOSENTADORIA_25_ANOS') {
      baseCalc25 = (baseInss * 6) / 100
    }
  }
  
  def encargos = baseInss * (percentualInssEmpregador / 100)
  def ratXFap = baseInss * ((rat * fap) / 100)
  valorTotalPrevFed = encargos + ratXFap + baseCalc15 + baseCalc20 + baseCalc25
  
  return valorTotalPrevFed
}

def adicionarEncargoNaLista(encargosListaConteudo, valorEncargo, arredondarValores, keyVinculo, descricaoEncargo, organogramaNumero, organogramasIntegracao, folha, isentaINSSPatronalSobreAfastamentos) {
  valorEncargo = arredondarValores ? Numeros.arredonda(valorEncargo, 2) : Numeros.trunca(valorEncargo, 2)
  
  if (valorEncargo <= 0 && isentaINSSPatronalSobreAfastamentos) {
    inconsistenciaOrganograma << organogramaNumero
    return
  }
  
  def classificacaoProvisao = getClassificacaoProvisao(folha, descricaoEncargo)
  
  if (valorEncargo > 0 || isentaINSSPatronalSobreAfastamentos || classificacaoProvisao) {
    if (!encargosListaConteudo[keyVinculo].containsKey(descricaoEncargo)) {
      encargosListaConteudo[keyVinculo][descricaoEncargo] = [
        numeroOrganograma           : organogramaNumero,
        descricaoOrganograma        : organogramasIntegracao[organogramaNumero],
        descricaoVinculoEmpregaticio: keyVinculo,
        provisaoBaixada             : false,
        descricaoEncargo            : descricaoEncargo,
        valor                       : valorEncargo,
        funcionarios                : []
      ]
      
      if (classificacaoProvisao) {
        encargosListaConteudo[keyVinculo][descricaoEncargo]['classificacao'] = classificacaoProvisao
        encargosListaConteudo[keyVinculo][descricaoEncargo]['provisaoBaixada'] = true
      }
    } else {
      encargosListaConteudo[keyVinculo][descricaoEncargo].valor += valorEncargo
    }
  }
}


def getFgts13Adt(matriculaId, fonteDado) {
  totalEventoFGTS13SALadt13 = 0
  def criterioFolhaAdt = "matricula.tipo in ('FUNCIONARIO', 'AUTONOMO') and competencia = '${competencia.formatar('yyyy-MM')}' and matricula.id = ${matriculaId} and tipoProcessamento = 'DECIMO_TERCEIRO_SALARIO' and subTipoProcessamento = 'ADIANTAMENTO'"
  fonteDado.folha.remuneracoes.buscaComEventos(campos: 'totalEventoFGTS13SAL', criterio: criterioFolhaAdt).each() { adt13 ->
    totalEventoFGTS13SALadt13 = adt13.totalEventoFGTS13SAL
  }
  return totalEventoFGTS13SALadt13
}

def isDateNull(data) {
  if (data == null) {
    return true
  }
  return Datas.formatar(data, "yyyy-MM-dd").equals('1800-01-01')
}

def comparaSubTipoEncargo(descricao, subTipo) {
  return descricao.expressao(~/\b(\w+)$/).concatenarValoresEncontrados().toUpperCase() == subTipo.toUpperCase()
}
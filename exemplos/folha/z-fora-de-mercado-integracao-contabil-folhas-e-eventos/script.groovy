fonteDados = [
  folha			: Dados.folha.v2,
  pessoal		: Dados.pessoal.v2,
  integracao	: Dados.'folha-integracao'.v1,
  minhafolha	: Dados.'folha-minhafolha'.v1,
]

UtilParam = importar("utilitario_parametro")
IntegracaoService = importar('integracao_contabil_service').inicializar(fonteDados.integracao)

protocoloExecucao = Execucao.atual.protocolo
integracaoId = parametros.integracaoId.valor
configuracaoIntegracaoId = parametros.configuracaoIntegracaoId.valor
tipoDespesa = parametros.classificacao.valor

tipoIntegracao = parametros.tipoIntegracao.valor

mensagemInconsistencia = ""
operacaoDiferenteRemover = "operacao != 'REMOVER'"
BAIXA_APROPRIACAO_FERIAS = [
  'FERIAS', 'UM_TERCO_FERIAS', 'MEDIA_VANTAGEM_FERIAS',
  'FERIAS_ABONO_RESCISAO', 'UM_TERCO_FERIAS_ABONO_RESCISAO', 'MEDIA_VANTAGEM_FERIAS_ABONO_RESCISAO',
  'BAIXA_FERIAS_PROPORCIONAL_RESCISAO', 'BAIXA_UM_TERCO_FERIAS_PROPORCIONAL_RESCISAO', 'BAIXA_MEDIA_VANTAGEM_FERIAS_PROPORCIONAL_RESCISAO',
  'BAIXA_FERIAS_VENCIDAS_RESCISAO', 'BAIXA_UM_TERCO_FERIAS_VENCIDAS_RESCISAO', 'BAIXA_MEDIA_VANTAGEM_FERIAS_VENCIDAS_RESCISAO',
  'BAIXA_INSS_SOBRE_FERIAS', 'BAIXA_IRRF_SOBRE_FERIAS', 'BAIXA_FUNDO_PREVIDENCIA_SOBRE_FERIAS',
  'BAIXA_FUNDO_ASSISTENCIA_SOBRE_FERIAS', 'BAIXA_FUNDO_FINANCEIRO_SOBRE_FERIAS', 'BAIXA_IPESC_SOBRE_FERIAS'
]
BAIXA_APROPRIACAO_DECIMO_TERCEIRO = [
  'DECIMO_TERCEIRO_SALARIO', 'MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO', 'BAIXA_INSS_DECIMO_TERCEIRO',
  'BAIXA_IRRF_DECIMO_TERCEIRO', 'BAIXA_FUNDO_PREVIDENCIA_DECIMO_TERCEIRO', 'BAIXA_FUNDO_ASSISTENCIA_DECIMO_TERCEIRO',
  'BAIXA_FUNDO_FINANCEIRO_DECIMO_TERCEIRO', 'BAIXA_IPESC_DECIMO_TERCEIRO'
]
ADIANTAMENTO_DECIMO_TERCEIRO = [
  'BAIXA_DECIMO_TERCEIRO_ADIANTADO', 'BAIXA_MEDIA_VANTAGEM_DECIMO_TERCEIRO_ADIANTADO'
]

integracaoContabil = IntegracaoService.getIntegracaoContabil(integracaoId)
configuracaoIntegracaoContabil = IntegracaoService.getConfiguracaoIntegracaoContabil(configuracaoIntegracaoId, tipoDespesa)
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
def criterioFolha = "competencia = '${competencia.formatar('yyyy-MM')}' and tipoProcessamento = '${tipoProcessamento}' and subTipoProcessamento = '${subTipoProcessamento}' "
if (!isDateNull(integracaoContabil.dataPagamentoInicial) && !isDateNull(integracaoContabil.dataPagamentoFinal)) {
  criterioFolha += " and (dataPagamento >= ${integracaoContabil.dataPagamentoInicial.formatar("yyyy-MM-dd")} and dataPagamento <= ${integracaoContabil.dataPagamentoFinal.formatar("yyyy-MM-dd")})"
}
camposFolhasMatriculas = "competencia, subTipoProcessamento, tipoProcessamento, matricula(organograma(id, numero, descricao), tipo, conselheiroTutelar(vinculoEmpregaticio(descricao)), funcionario(vinculoEmpregaticio(descricao)), id, pessoa(nome, cpf, id), codigoMatricula(numero, contrato)), id, eventos(configuracaoEventoId, parametrosEvento(id), replicado, codigoEvento, descricaoEvento, tipo, valorCalculado)"

//matriculasHistoricas?.id.collate(100).each{ ids ->}  
imprimir "criterioFolha: " + criterioFolha   
fonteFolhasMatriculas = fonteDados.folha.remuneracoes.buscaComEventos(campos: camposFolhasMatriculas, criterio: criterioFolha)  
matriculasHistoricas = matriculasHistoricas.findAll{configuracaoIntegracaoContabil.organogramasId.contains(it.organograma.id)}
folhasIntegracao = fonteFolhasMatriculas.findAll{f->matriculasHistoricas?.id.contains(f.matricula.id)}

imprimir "folhasIntegracao: " + folhasIntegracao

organogramasMatricula = [:]
organogramasIntegracao = [:]

imprimir "INICIANDO A BUSCA DE DADOS DAS FOLHAS"
for (folha in folhasIntegracao) {
  def organogramaNumero    = ""
  def organogramaDescricao = ""
  
  criterioisConselheiroTutelar = Criterio.onde('id').igual(folha.matricula.id)
  fonteDados.pessoal.matriculas.busca(campos: "isConselheiroTutelar", criterio: criterioisConselheiroTutelar).each { conse ->
    isConselheiroTutelar = conse.isConselheiroTutelar   
  }
  
  if (folha.matricula.organograma.numero != null || folha.matricula.organograma.numero != "" ) {    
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
  
  vinculoEmpregaticio = "Não Informado"
  if (folha.matricula.tipo.toUpperCase() == 'APOSENTADO') {
    vinculoEmpregaticio = "APOSENTADO"
  }
  if (folha.matricula.tipo.toUpperCase() == 'PENSIONISTA') {
    vinculoEmpregaticio = "PENSIONISTA"
  }
  if (folha.matricula.tipo.toUpperCase() == 'ESTAGIARIO') {
    vinculoEmpregaticio = "ESTAGIARIO"
  }
  if (folha.matricula.tipo.toUpperCase() == 'AUTONOMO') {
    vinculoEmpregaticio = "AUTONOMO"
  }  
  if (folha.matricula.tipo.toUpperCase() == 'FUNCIONARIO') {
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

def cpf = ''
def nome = ''
def matriculas = []
def eventosConteudo = []
def matriculaContrato = ''
configuracoesEventoIntegracao = [:]
imprimir "organogramasIntegracao: " + organogramasIntegracao
imprimir "INICIANDO A GERAÇÃO DOS DADOS OBTIDOS NA CONSULTA DAS FOLHAS"
organogramasMatricula.each { organogramaNumero, vinculoEmpregaticio ->
  vinculoEmpregaticio.each { keyVinculo, folha ->
    def conteudoListaEventosVinculo = [:]
    for (folhas in folha) {
      codigoMatriculaNumero = folhas.matricula.codigoMatricula.numero.toString()
      codigoMatriculaContrato = (folhas.matricula.codigoMatricula.contrato != null && folhas.matricula.codigoMatricula.contrato != 0) ? folhas.matricula.codigoMatricula.contrato.toString() : ''
      matriculaContrato = codigoMatriculaNumero + codigoMatriculaContrato
      nome = folhas.matricula.pessoa.nome
      cpf = folhas.matricula.pessoa.cpf
      def gerarEventoSiope = true
      def contribuicaoPrevidenciariaReplicadaDeFeriasNaMensal = false
      for (evento in folhas.eventos) {
        if (!conteudoListaEventosVinculo.containsKey(keyVinculo)) {
          conteudoListaEventosVinculo[keyVinculo] = [:]
        }
        
        eventoId = evento.configuracaoEventoId
        eventoCodigo = evento.codigoEvento
        eventoDescricao = evento.descricaoEvento
        eventoTipo = evento.tipo
        filtroConfiguracaoEvento = "id = ${eventoId}"        
        camposConfiguracaoEvento = "classificacaoBaixaProvisao, camposAdicionais(betha_padrao(replica_ferias_na_mensal), betha_siope_padrao(gerar_siope))"
        dadosConfiguracaoEvento = fonteDados.folha.configuracaoEvento.busca(campos: camposConfiguracaoEvento, criterio: filtroConfiguracaoEvento).each(){ itemConfiguracaoEvento ->
          gerarEventoSiope = itemConfiguracaoEvento?.camposAdicionais?.betha_siope_padrao?.gerar_siope?.valor == "false" ? false : true
          contribuicaoPrevidenciariaReplicadaDeFeriasNaMensal = itemConfiguracaoEvento?.camposAdicionais?.betha_padrao?.replica_ferias_na_mensal?.valor == "S" ? true : false
          classificacaoBaixaProvisao = itemConfiguracaoEvento.classificacaoBaixaProvisao          
        }
        
        if (evento.replicado && !contribuicaoPrevidenciariaReplicadaDeFeriasNaMensal) {
          imprimir "Ignora eventos replicados"
          continue  
        }
        
        if (configuracaoIntegracaoContabil.eventosId.contains(eventoId)) {
          configuracoesEventoIntegracao[eventoId] = [
            codigo        : eventoCodigo,
            descricao     : eventoDescricao,
            classificacao : getClassificacaoEvento(classificacaoBaixaProvisao, folhas)
          ]
          
          if (eventoTipo == 'VENCIMENTO' || eventoTipo == 'INFORMATIVO_MAIS') {
            eventoTipo = "PROVENTO"
          } else if (eventoTipo == 'INFORMATIVO_MENOS' && eventoCodigo.toString() != "41" && eventoCodigo.toString() != "149") {
            eventoTipo = "DESCONTO"
          }
          
          def EVENTO_PROVENTO = eventoTipo == 'PROVENTO'
          def EVENTO_DESCONTO = eventoTipo == 'DESCONTO'
          
          if (EVENTO_PROVENTO || EVENTO_DESCONTO ) {
            def eventoValor = integracaoContabil.arredondarValores ? Numeros.arredonda(evento.valorCalculado, 2) : evento.valorCalculado
            def configEvento = configuracoesEventoIntegracao[eventoId]
            def chaveListmatriculas = organogramaNumero + keyVinculo + eventoCodigo
            
            //imprimir "chaveListmatriculas: " + chaveListmatriculas
            
            if (gerarEventoSiope.toString() == "true") {
              objeto = [
                matricula : matriculaContrato,
                nome      : nome,
                cpf       : cpf,
                valor     : eventoValor
              ]
              
              if (objeto.matricula.length() <= 9) {
                if (listMatricula[(chaveListmatriculas.toString())] == null) {
                  listMatricula << [(chaveListmatriculas.toString()): [objeto]]
                } else {
                  listaMatriculaEvento = listMatricula[(chaveListmatriculas.toString())]
                  
                  //imprimir "listaMatriculaEvento: " + listaMatriculaEvento
                  
                  for (int i = 0; i < listaMatriculaEvento.size(); i++) {
                    if ( listaMatriculaEvento.get(i).matricula == objeto.matricula ) {
                      objeto.valor += listaMatriculaEvento.get(i).valor
                      listaMatriculaEvento.set(i, objeto)
                    }
                  }
                  if ( !listMatricula[(chaveListmatriculas.toString())].matricula.contains(objeto.matricula) ) { 
                    listMatricula[(chaveListmatriculas.toString())].add(objeto)
                  }
                }
              }
              if(listMatricula[chaveListmatriculas] == null){
                matriculas = []
              } else {
                matriculas = listMatricula[chaveListmatriculas]
              }
            } else {
              matriculas = []
            }
            
            if (!conteudoListaEventosVinculo[keyVinculo].containsKey(eventoId)) {
              conteudoListaEventosVinculo[keyVinculo][eventoId] = [
                numeroOrganograma            : organogramaNumero,
                descricaoOrganograma         : organogramasIntegracao[organogramaNumero],
                descricaoVinculoEmpregaticio : keyVinculo,
                provisaoBaixada              : false,
                numeroEvento                 : configEvento.codigo.toString(),
                descricaoEvento              : configEvento.descricao,
                tipoEvento                   : eventoTipo,
                valor                        : eventoValor,
                funcionarios                 : matriculas
              ]
              
              if (configEvento.classificacao) {
                conteudoListaEventosVinculo[keyVinculo][eventoId]['classificacao'] = configEvento.classificacao
              }
            } else {
              conteudoListaEventosVinculo[keyVinculo][eventoId].valor += eventoValor
            }
            def funcionarios = conteudoListaEventosVinculo[keyVinculo][eventoId].funcionarios
          }
        } else {
          imprimir "Não foi encontrado o evento ${eventoCodigo} na fonte de dados de integração ou o evento não está configurado para ser enviado na integração contábil."
        }
      }
    }
    
    conteudoListaEventosVinculo.each { conteudos ->
      conteudos.value.each { conteudo ->
        eventosConteudo << conteudo.value
      }
    }
  }
}

jsonRetornoResultadoConsolidacao = []
imprimir "MONTANDO O JSON DE DADOS PARA ENVIO"
imprimir "total organograma: " + eventosConteudo.size()

if(eventosConteudo.size() >= 7000){    
  jsonEnviar = eventosConteudo.collect{e->[e.funcionarios.collect{f->f.size()}.sum(),e]}.sort{it[0]}
  contadorEnviar = 0
  totalEnviar = 0
  eventosEnviar = []
  jsonEnviar.each{ chave, valor ->
    if(totalEnviar+chave>=7000){
      identificadorNegocio = integracaoContabil.id.toString().concat(configuracaoIntegracaoContabil.idOrigem.toString()).concat(integracaoContabil.idOrigem.toString()).concat(contadorEnviar.toString())
      jsonRetornoResultadoConsolidacao << [
        identificadorNegocio     : identificadorNegocio,
        configuracaoIntegracaoId : integracaoId,
        classificacao            : tipoDespesa,
        entidadeContabilId       : configuracaoIntegracaoContabil.id,
        conteudo                 : [
          idIntegracao     : identificadorNegocio,
          entidade         : [
            nome : configuracaoIntegracaoContabil.nomeEntidade,
            cnpj : configuracaoIntegracaoContabil.cnpjEntidade
          ],
          tipoProcessamento : tipoProcessamentoConsolidacao,
          competencia       : integracaoContabil.competencia.substring(5).toInteger(),
          exercicio         : configuracaoIntegracaoContabil.exercicio.toInteger(),
          eventos           : eventosEnviar
        ],
        relacionados            : [],
        tipoIntegracao          : tipoIntegracao
      ]
      totalEnviar=0
      eventosEnviar=[]
      contadorEnviar+=1
    }else{      
      eventosEnviar+=valor
      totalEnviar+=chave
    }  
  }
}else{
  identificadorNegocio = integracaoContabil.id.toString().concat(configuracaoIntegracaoContabil.idOrigem.toString()).concat(integracaoContabil.idOrigem.toString())
  jsonRetornoResultadoConsolidacao <<
    [
      identificadorNegocio     : identificadorNegocio,
      configuracaoIntegracaoId : integracaoId,
      classificacao            : tipoDespesa,
      entidadeContabilId       : configuracaoIntegracaoContabil.id,
      conteudo                 : [
        idIntegracao     : identificadorNegocio,
        entidade         : [
          nome : configuracaoIntegracaoContabil.nomeEntidade,
          cnpj : configuracaoIntegracaoContabil.cnpjEntidade
        ],
        tipoProcessamento : tipoProcessamentoConsolidacao,
        competencia       : integracaoContabil.competencia.substring(5).toInteger(),
        exercicio         : configuracaoIntegracaoContabil.exercicio.toInteger(),
        eventos           : eventosConteudo
      ],
      relacionados            : [],
      tipoIntegracao          : tipoIntegracao
    ]  
}

if (!eventosConteudo || !jsonRetornoResultadoConsolidacao.conteudo.eventos.findAll{it}) {  
  mensagemInconsistencia += "Não há valores a serem integrados nesta competência!"
}

imprimir "total organograma: " + jsonRetornoResultadoConsolidacao.conteudo.eventos.size()
//imprimir "jsonEnvio : " + JSON.escrever(jsonRetornoResultadoConsolidacao)

if (mensagemInconsistencia) {
  imprimir "Adicionado inconsistencia '${mensagemInconsistencia}' na integração ${integracaoContabil.idOrigem}"
  fonteDados.minhafolha.integracaoContabilInconsistencia.criar(
    conteudo : [
      integracaoContabil : [
        id : integracaoContabil.idOrigem
      ],    
      situacao : "ALERTA",
      mensagem : mensagemInconsistencia,		
    ]
  )
}

tentar{
  IntegracaoService.consolidar(jsonRetornoResultadoConsolidacao)
}tratar{
  fonteDados.minhafolha.integracaoContabilInconsistencia.criar(
    conteudo : [
      integracaoContabil : [
        id : integracaoContabil.idOrigem
      ],    
      situacao : "ERRO_ENVIO",
      mensagem : 'O tamanho do envio excedeu o limite esperado: ' + excecao,		
    ]
  )
}

IntegracaoService.finalizar(protocoloExecucao, integracaoContabil, tipoIntegracao)

imprimir "Consolidação finalizada com sucesso"

arquivo = Arquivo.novo("INTEGRACA_CONTABIL_${integracaoContabil.idOrigem}.json", 'json')
arquivo.escreverObjeto(jsonRetornoResultadoConsolidacao)
Resultado.arquivo(arquivo, "INTEGRACA_CONTABIL_${integracaoContabil.idOrigem}.json")
Resultado.nome("INTEGRACA_CONTABIL_${integracaoContabil.idOrigem}.zip")

// FIM DA EXECUÇÃO DO ENVIO DE DADOS

def getClassificacaoEvento(classificacaoBaixaProvisao, folha) {
  if (hasDecimoTerceiroIntegralCompetenciaAnterior(folha)) {
      return '';
  }
  def classificaoRetorno = BAIXA_APROPRIACAO_FERIAS.contains(classificacaoBaixaProvisao) ? 'BAIXA_APROPRIACAO_FERIAS' :
  BAIXA_APROPRIACAO_DECIMO_TERCEIRO.contains(classificacaoBaixaProvisao) ? 'BAIXA_APROPRIACAO_DECIMO_TERCEIRO' :
  ADIANTAMENTO_DECIMO_TERCEIRO.contains(classificacaoBaixaProvisao) ? 'ADIANTAMENTO_DECIMO_TERCEIRO' : ''
  return classificaoRetorno
}

def isDateNull(data) {
  if (data == null) {
    return true
  }
  return Datas.formatar(data, "yyyy-MM-dd").equals('1800-01-01')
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
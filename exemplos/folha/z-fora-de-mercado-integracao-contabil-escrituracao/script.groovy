def fontesIntegracao = Dados.'folha-integracao'.v1

def IntegracaoService = importar('integracao_contabil_service').inicializar(fontesIntegracao)
def EscrituracaoService = importar('integracao_contabil_escrituracao_service').inicializar(fontesIntegracao)

def protocoloExecucao = Execucao.atual.protocolo
def integracaoId = parametros.integracaoId.valor
def configuracaoIntegracaoId = parametros.configuracaoIntegracaoId.valor
def tipoDespesa = parametros.classificacao.valor
def tipoIntegracao = parametros.tipoIntegracao.valor

def integracaoContabil = IntegracaoService.getIntegracaoContabil(integracaoId)
def configuracaoIntegracao = IntegracaoService.getConfiguracaoIntegracaoContabil(configuracaoIntegracaoId, tipoDespesa)

def provisaoMatriculaIds = EscrituracaoService.getIdsProvisaoMatricula(integracaoContabil, configuracaoIntegracao)
if (!provisaoMatriculaIds) {
  suspender "Não foi encontrado nenhuma provisão para a entidade contábil ${configuracaoIntegracao.nomeEntidade}."  
}

def valores = [
  APROPRIACAO_FERIAS              : 0.00,
  APROPRIACAO_13_SALARIO          : 0.00,
  BAIXA_APROPRIACAO_FERIAS        : 0.00,
  BAIXA_APROPRIACAO_13_SALARIO    : 0.00,
  DESCONTO_ADIANTAMENTO_13_SALARIO: 0.00
]

valores = EscrituracaoService.getValoresApropriacaoFerias(valores, provisaoMatriculaIds.feriasTotal)
valores = EscrituracaoService.getValoresApropriacaoDecimo(valores, provisaoMatriculaIds.decimoTotal)
valores = EscrituracaoService.getValoresDescontoApropriacaoDecimo(valores, provisaoMatriculaIds.decimo)

imprimir "Valores obtidos para a escrituração: ${valores}"
def dados = EscrituracaoService.montarDadosParaConsolidacao(valores, integracaoContabil, configuracaoIntegracao)
IntegracaoService.consolidar(dados)

IntegracaoService.finalizar(protocoloExecucao, integracaoContabil, tipoIntegracao)
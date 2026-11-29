// =========================================================================
// IMPORTAÇÃO DE UTILITÁRIOS
// =========================================================================
EncerramentoUtil = importar 'bth.contabil.utilitarios.encerramento.inicio'

// =========================================================================
// VARIÁVEIS DE CONFIGURAÇÃO - ALTERE AQUI
// =========================================================================
def contaOrigemMascara  = parametros.contaZerar.selecionado.valor // CONTA 1 - De onde sai (será zerada)
def contaDestinoMascara = parametros.contaContraPartida.selecionado.valor // CONTA 2 - Para onde vai o saldo
def historicoLancamento = parametros.descricaoLancamento.valor ?: "Ajuste Contábil - Transferencia de saldo automatizada da conta: ${contaOrigemMascara.replaceFirst(/0+$/, "")} para a conta: ${contaDestinoMascara.replaceFirst(/0+$/, "")}."

if(Variavel.BTH_CONTABIL_CHAVE == null){
  suspender("\n[ERRO] - A variável de ambiente BTH_CONTABIL_CHAVE não está configurada para essa entidade. Entre em contato com seu Canal de Atendimento.")
}

def dataFinal = parametros.dataFinal.valor.formatar('yyyy-MM-dd')
def entidade = parametros.entidade.selecionado.valor
def ano = Caracteres.esquerda(dataFinal, 4)
def datainicial = ano + '-01-01'
// =========================================================================

def count = 0
def jsonEnvio = []  
def listaPost = []

// Pega configuração do plano de contas
def contaContabil_configuracao_id = Dados.contabilidade.v1.parametroEscrituracao.busca(
  campos : "configuracao.id", 
  criterio : "exercicio.ano = $ano and entidade.id = $entidade",
  primeiro : true
)?.configuracao?.id ?: null

// Closures auxiliares
def pegaidconta = { masc ->
  def filtro = "mascara = '${masc}' and configuracao.id = ${contaContabil_configuracao_id}"
  return Dados.contabilidade.v1.contaContabil.busca(primeiro:true, criterio: filtro, campos: "id").id
}

def pegaidlanc = { id_lanc ->
  return Dados.contabilidade.v1.lancamentosContabeis.busca(primeiro:true, criterio: "id = ${id_lanc}", campos: "numero", parametros:["exercicio":ano,"entidadeId":entidade,"configuracaoPlanoContasId":contaContabil_configuracao_id]).numero
}

def pegaitemlanc = { mascaconta, tipoConta, idlanc ->
  def filtro = "tipoLancamento = '${tipoConta}' and contaContabil.mascara = '${mascaconta}' and lancamentoContabil.numero = ${pegaidlanc(idlanc)}"
  return Dados.contabilidade.v1.lancamentosContabeisItens.busca(primeiro:true, criterio: filtro, campos: "id", parametros:["exercicio":ano,"entidadeId":entidade,"configuracaoPlanoContasId":contaContabil_configuracao_id]).id
}

// =========================================================================
// MAPAS DE CONFIGURAÇÃO DAS CONTAS CORRENTES (BASEADO NO CÓDIGO INSPIRAÇÃO)
// =========================================================================
def mapConfig = EncerramentoUtil.getConfigContaCorrente(entidade, ano.toInteger())
def mapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade, ano.toInteger())

// =========================================================================
// 1. BUSCA O SALDO E CONTAS CORRENTES DA CONTA DE ORIGEM
// =========================================================================
def fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteComSaldo
def filtroBalancete = "conta.mascara = '${contaOrigemMascara}' and entidade.id = ${entidade} and conta.tipo = 'A'"

def camposBalancete = "conta(id, mascara,tipo), saldoAtual, contasCorrentes(contaCorrente(descricao, lote, componentes(propriedade, valor)), saldoAtual)"

def dadosBalancete = fonteBalancete.busca(
  criterio: filtroBalancete, 
  campos: camposBalancete, 
  parametros:["dataFinal":dataFinal, "dataInicial":datainicial, "configuracaoPlanoContasId":contaContabil_configuracao_id, "entidadeId":entidade, "exercicio":ano]
)

if (!dadosBalancete || dadosBalancete.size() == 0 || dadosBalancete[0].saldoAtual == 0) {
  suspender "A conta de origem ${contaOrigemMascara} nao possui saldo no periodo selecionado."
}

def saldoRealDaConta = 0

if (dadosBalancete[0].contasCorrentes && !dadosBalancete[0].contasCorrentes.isEmpty()) {
  def ccAgrupadoPorLote = dadosBalancete[0].contasCorrentes.groupBy { "${it.contaCorrente.lote}|${it.contaCorrente.descricao}"}
  saldoRealDaConta = ccAgrupadoPorLote.values().first().sum { it.saldoAtual ?: 0 }
} else {
  saldoRealDaConta = dadosBalancete[0].saldoAtual 
}

// ===== CORREÇÃO DA LÓGICA DE DEBITO/CREDITO =====
// Na Betha: Positivo = DEBITO, Negativo = CREDITO
def isNegativoTotal = (saldoRealDaConta < 0)

def naturezaSaldoOrigem = isNegativoTotal ? "CREDITO" : "DEBITO" 
def naturezaParaZerarOrigem = isNegativoTotal ? "DEBITO" : "CREDITO" 
def valorAbsolutoTotal = saldoRealDaConta.abs()
// =================================================

// =========================================================================
// 2. CRIA O LANÇAMENTO CONTÁBIL PRINCIPAL
// =========================================================================
def idContaOrigem = pegaidconta(contaOrigemMascara)
def idContaDestino = pegaidconta(contaDestinoMascara)

def itensLancamento = [
  [
    "contaContabil": [ "id": idContaOrigem ],
    "tipoLancamento": naturezaParaZerarOrigem, // Oposta para zerar
    "valor": valorAbsolutoTotal,
    "par": 1
  ],
  [
    "contaContabil": [ "id": idContaDestino ],
    "tipoLancamento": naturezaSaldoOrigem, // A mesma natureza para manter o saldo na nova conta
    "valor": valorAbsolutoTotal,
    "par": 1
  ]
]

def ultimojson = [[
  "idIntegracao": "INTEGRACAOTRANSF${ano}",
  "content": [
    "exercicio": ano.toInteger(),
    "configuracao": [ "id": contaContabil_configuracao_id.toInteger() ],
    "numero": 0,
    "data": "${dataFinal}",
    "historico": historicoLancamento,
    "itens": itensLancamento
  ]
]]

// Envio do Lançamento Contábil Capa
def svcdadossiconfi = Http.servico("https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/lancamentos-contabeis")
.chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
.POST(JSON.escrever(ultimojson), Http.JSON) 

def lote = svcdadossiconfi.json()
if(!(svcdadossiconfi.codigo() in [200,204])){ 
  imprimir svcdadossiconfi.conteudo()
  suspender "Deu erro na criação do lançamento contábil base. Codigo: ${svcdadossiconfi.codigo()}"
}

imprimir "Lote Gerado: " + lote.idLote
esperar 1.minuto

def getlote = Http.servico("https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/lotes/" + lote.idLote)
.chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
.GET()   

def getdolote = getlote.json()
def idlancoff = getdolote.retorno.idGerado.id.join(',')

if(!idlancoff){
  suspender "Lote não processou a tempo. Aumente o tempo de espera ou verifique no sistema."
}

def idItemOrigem = pegaitemlanc(contaOrigemMascara, naturezaParaZerarOrigem, idlancoff)
def idItemDestino = pegaitemlanc(contaDestinoMascara, naturezaSaldoOrigem, idlancoff)

// =========================================================================
// 3. PROCESSA AS CONTAS CORRENTES DE FORMA DINÂMICA
// =========================================================================
dadosBalancete[0].contasCorrentes.each { cc ->
  def saldoCC = cc.saldoAtual
  if (saldoCC != 0) {
    
    // ===== APLICA A MESMA CORREÇÃO PARA AS CONTAS CORRENTES =====
    def isNegativoCC = (saldoCC < 0)
    def naturezaCC = isNegativoCC ? "CREDITO" : "DEBITO"
    def naturezaReversaCC = isNegativoCC ? "DEBITO" : "CREDITO"
    def valorAbsolutoCC = saldoCC.abs()
    // ============================================================
    
    def loteCC = cc.contaCorrente.lote
    def descCC = cc.contaCorrente.descricao
    
    // Busca o ID da configuração usando o mapa gerado pelo utilitário
    def idConfiguracaoCC = mapConfig[[lote: loteCC, descricao: descCC]]?.idConfiguracao
    
    if(!idConfiguracaoCC) {
      imprimir "[AVISO] ID da Configuração não encontrado para Lote: ${loteCC} | Descrição: ${descCC}. Pulando..."
      return // Vai para a próxima iteração do CC
    }
    
    // Pega todos os componentes dinamicamente (ano, cnpj, contrato, etc) e cruza com o mapa
    def componentesDinamicos = []
    cc.contaCorrente.componentes.each { comp ->
      def idComp = mapConfigComponente[[lote: loteCC, descricao: descCC, componente: comp.propriedade]]?.idComponente
      
      if(idComp) {
        componentesDinamicos << [
          "componente": [ "id": idComp.toInteger() ],
          "valor": comp.valor.toString()
        ]
      }
    }
    
    // Adiciona baixa da CC de Origem
    count++
      jsonEnvio << JSON.escrever([
        "idIntegracao": "CCORIG${count}",
        "content": [
          "exercicio": ano.toInteger(),
          "lancamentoContabilItem": [ "id": idItemOrigem.toInteger() ],
          "contaCorrente": [ "id": idConfiguracaoCC.toInteger() ],
          "tipo": naturezaReversaCC, // Zera a origem
          "valor": valorAbsolutoCC,
          "componentes": componentesDinamicos
        ]
      ])
    
    // Adiciona entrada na CC de Destino
    count++
      jsonEnvio << JSON.escrever([
        "idIntegracao": "CCDEST${count}",
        "content": [
          "exercicio": ano.toInteger(),
          "lancamentoContabilItem": [ "id": idItemDestino.toInteger() ],
          "contaCorrente": [ "id": idConfiguracaoCC.toInteger() ],
          "tipo": naturezaCC, // Repassa pro destino
          "valor": valorAbsolutoCC,
          "componentes": componentesDinamicos
        ]
      ])
  }
}

// =========================================================================
// 4. ENVIA OS ITENS DE CONTA CORRENTE EM LOTES DE 50
// =========================================================================
def lotesCC = [] // Lista para guardar os IDs dos lotes gerados

percorrer (jsonEnvio){ it ->
  listaPost << it
  if(listaPost.size() == 50){
    def svcPostCC = Http.servico("https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/contas-correntes-lancamentos-contabeis-itens")
    .chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
    .POST(listaPost.toString(), Http.JSON) 
    
    def retornoCC = svcPostCC.json()
    if(retornoCC?.idLote) {
      lotesCC << retornoCC.idLote
      imprimir "Lote CC(50) enviado: " + retornoCC.idLote
    }
    listaPost = []
  }
}

// Envia o que sobrou
if(listaPost.size() != 0){
  def svcPostCC = Http.servico("https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/contas-correntes-lancamentos-contabeis-itens")
  .chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
  .POST(listaPost.toString(), Http.JSON)  
  
  def retornoCC = svcPostCC.json()
  if(retornoCC?.idLote) {
    lotesCC << retornoCC.idLote
    imprimir "Lote CC (Resto) enviado: " + retornoCC.idLote
  }
}

// =========================================================================
// 5. AGUARDA O PROCESSAMENTO DOS LOTES DE CONTA CORRENTE
// =========================================================================
if (lotesCC.size() > 0) {
  imprimir "Aguardando o processamento de ${lotesCC.size()} lote(s) de Conta Corrente..."
  
  lotesCC.each { idLoteCC ->
    def finalizado = false
    while (!finalizado) {
      def checkLote = Http.servico("https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/lotes/" + idLoteCC)
      .chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
      .GET()
      
      def respLote = checkLote.json()
      
      if (respLote.status == 'EXECUTADO') {
        finalizado = true
        imprimir "Lote ${idLoteCC} EXECUTADO com sucesso."
      } else if (respLote.status == 'ERRO' || respLote.status == 'EXECUTADO_PARCIALMENTE') {
        finalizado = true
        imprimir "[AVISO] Lote ${idLoteCC} finalizou com ERRO. Verifique no sistema."
      } else {
        // Aguarda 10 segundos antes de consultar novamente
        esperar 10.segundos 
      }
    }
  }
}

// =========================================================================
// 6. FINALIZA / ESCRITURA O LANÇAMENTO CONTÁBIL
// =========================================================================
imprimir "Iniciando a escrituração do lançamento contábil base (ID: ${idlancoff})..."

def jsonEscrituracao = [
  [
    "idIntegracao": "ESCRITURACAO${idlancoff}",
    "content": [
      "exercicio": ano.toInteger(),
      "idOrigem": idlancoff.toInteger(),
      "tipoOrigem": "LANCAMENTO_CONTABIL"
    ]
  ]
]

def svcEscrituracao = Http.servico("https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/inicia-escrituracao")
.chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
.POST(JSON.escrever(jsonEscrituracao), Http.JSON)

if (svcEscrituracao.codigo() in [200, 204]) {
  def retornoEscrituracao = svcEscrituracao.json()
  imprimir "Escrituração iniciada! Lote: " + retornoEscrituracao.idLote
  imprimir "Processo de transferência e finalização concluído com sucesso."
} else {
  imprimir "Falha ao iniciar escrituração. Código: ${svcEscrituracao.codigo()} - Retorno: ${svcEscrituracao.conteudo()}"
}
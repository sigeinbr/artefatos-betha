def paramsExecucao = importar "siops.params.execucao_2022"
def validator = importar "siops.validator_2022"
def log = importar "siops.log_2022"

msg = "\n\nATENÇÃO!!!\nNo momento não está sendo possível realizar a geração do arquivo SIOPS 2022. Estamos realizando alterações na geração dos arquivos conforme publicação do Ministério da Saúde do dia 02/09/2021. Assim que liberarmos as alterações, informaremos a todos, através dos nossos canais de comunicações."
//suspender("$msg")

log.info("Validando layouts...")
def validations = validator.validateAllLayouts()

if (validations) {
  log.info("Os seguintes layouts não passaram na validação:")
  validations.each {
    log.aviso("Arquivo: ${it.layout}, Problema(s): ${it.mensagens.join(', ')}")
  }
  log.erro("Um ou mais layouts não passaram na validação.")
}

log.info("Layouts validados com sucesso.")

def params = paramsExecucao.resolver(parametros)

log.info("Gerando dados com os parâmetros: Exercício: ${params.exercicio}, Bimestre: ${params.bimestre.mesInicial}, Data inicial: ${params.bimestre.inicial}, Data final: ${params.bimestre.final}, Gerar: ${params.gerar.descricao}")

def executar = { componente ->
  log.info("Gerando ${componente.METADADOS.nome}")
  componente.gerar(params)
  log.info("Geração ${componente.METADADOS.nome} finalizada")
}

if (paramsExecucao.gerarReceitas()) {
  def receitas = importar "siops.apuracao.receitas_2022"
  executar(receitas)
}

if (paramsExecucao.gerarDespesas()) {
  def despesas = importar "siops.apuracao.despesas_2022"
  executar(despesas)
}

if (paramsExecucao.gerarDisponibilidadeCaixa()) {
  def disponibilidadeCaixa = importar "siops.apuracao.despesas.disponibilidade.caixa_2022"
  executar(disponibilidadeCaixa)
}

if (paramsExecucao.gerarRestosPagar()) {
  def restosPagar = importar "siops.apuracao.despesas.restos.pagar_2022"
  executar(restosPagar)
}

if (paramsExecucao.gerarDespesaCusteadaLimiteNaoCumprido()) {
  def despesaCusteadaLimiteNaoCumprido = importar "siops.apuracao.despesa.limite.nao.cumprido_2022"
  executar(despesaCusteadaLimiteNaoCumprido)
}

if (paramsExecucao.gerarDespesaCusteadaRestosPagarCancelados()) {
  def despesaCusteadaRestosPagar = importar "siops.apuracao.despesa.resto.pagar.cancelado_2022"
  executar(despesaCusteadaRestosPagar)
}

if (paramsExecucao.gerarDespesasCovid19()) {
  def despesasCovid19 = importar "siops.apuracao.despesas.covid19_2022"
  executar(despesasCovid19)
}

if (paramsExecucao.gerarReceitasCovid19()) {
  def receitasCovid19 = importar "siops.apuracao.receitas.covid19_2022"
  executar(receitasCovid19)
}

if (paramsExecucao.gerarRestosPagarCovid19()) {
  def restosPagarCovid19 = importar "siops.apuracao.despesas.restos.covid19_2022"
  executar(restosPagarCovid19)
}


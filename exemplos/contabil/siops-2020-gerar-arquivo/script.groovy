def paramsExecucao = importar "siops.params.execucao"
def validator = importar "siops.validator"
def log = importar "siops.log"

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
  def receitas = importar "siops.apuracao.receitas"
  executar(receitas)
}

if (paramsExecucao.gerarDespesas()) {
  def despesas = importar "siops.apuracao.despesas"
  executar(despesas)
}

if (paramsExecucao.gerarDisponibilidadeCaixa()) {
  def disponibilidadeCaixa = importar "siops.apuracao.despesas.disponibilidade.caixa"
  executar(disponibilidadeCaixa)
}

if (paramsExecucao.gerarRestosPagar()) {
  def restosPagar = importar "siops.apuracao.despesas.restos.pagar"
  executar(restosPagar)
}

if (paramsExecucao.gerarDespesaCusteadaLimiteNaoCumprido()) {
  def despesaCusteadaLimiteNaoCumprido = importar "siops.apuracao.despesa.limite.nao.cumprido"
  executar(despesaCusteadaLimiteNaoCumprido)
}

if (paramsExecucao.gerarDespesaCusteadaRestosPagarCancelados()) {
  def despesaCusteadaRestosPagar = importar "siops.apuracao.despesa.resto.pagar.cancelado"
  executar(despesaCusteadaRestosPagar)
}

if (paramsExecucao.gerarDespesasCovid19()) {
  def despesasCovid19 = importar "siops.apuracao.despesas.covid19"
  executar(despesasCovid19)
}

if (paramsExecucao.gerarReceitasCovid19()) {
  def receitasCovid19 = importar "siops.apuracao.receitas.covid19"
  executar(receitasCovid19)
}

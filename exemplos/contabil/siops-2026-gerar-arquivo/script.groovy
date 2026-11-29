//[ID]9346156
//[TITULO][SIOPS 2026] - Gerar arquivo
//[ARQUIVO][script] - [SIOPS 2026] - Gerar arquivo.groovy
//[TAG]SIOPS 2026
//[NATUREZA]
//[IDENTIFICADOR]
def paramsExecucao = importar "siops.params.execucao_2026"
def validator = importar "siops.validator_2026"
def log = importar "siops.log_2026"

//msg = "\n\nATENÇÃO!!!\nNo momento não está sendo possível realizar a geração do arquivo SIOPS 2026. Estamos realizando alterações na geração dos arquivos conforme publicação do Ministério da Saúde do dia 02/09/2021. Assim que liberarmos as alterações, informaremos a todos, através dos nossos canais de comunicações."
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

try{

  def params = paramsExecucao.resolver(parametros)
  
  log.info("Gerando dados com os parâmetros: Exercício: ${params.exercicio}, Bimestre: ${params.bimestre.mesInicial}, Data inicial: ${params.bimestre.inicial}, Data final: ${params.bimestre.final}, Gerar: ${params.gerar.descricao}")
  
  def executar = { componente ->
    log.info("Gerando ${componente.METADADOS.nome}")
    componente.gerar(params)
    log.info("Geração ${componente.METADADOS.nome} finalizada")
  }
  
  if (paramsExecucao.gerarReceitas()) {
    def receitas = importar "siops.apuracao.receitas_2026"
    executar(receitas)
  }
  
  if (paramsExecucao.gerarReceitasPorFonte()) {
    def receitasPorFonte = importar "siops.apuracao.receitas.fonte_2026"
    executar(receitasPorFonte)
  }
  
  if (paramsExecucao.gerarDespesas()) {
    def despesas = importar "siops.apuracao.despesas_2026"
    executar(despesas)
  }
  
  if (paramsExecucao.gerarDisponibilidadeCaixa()) {
    def disponibilidadeCaixa = importar "siops.apuracao.despesas.disponibilidade.caixa_2026"
    executar(disponibilidadeCaixa)
  }
  
  if (paramsExecucao.gerarRestosPagar()) {
    def restosPagar = importar "siops.apuracao.despesas.restos.pagar_2026"
    executar(restosPagar)
  }
  
  if (paramsExecucao.gerarDespesaCusteadaLimiteNaoCumprido()) {
    def despesaCusteadaLimiteNaoCumprido = importar "siops.apuracao.despesa.limite.nao.cumprido_2026"
    executar(despesaCusteadaLimiteNaoCumprido)
  }
  
  if (paramsExecucao.gerarDespesaCusteadaRestosPagarCancelados()) {
    def despesaCusteadaRestosPagar = importar "siops.apuracao.despesa.resto.pagar.cancelado_2026"
    executar(despesaCusteadaRestosPagar)
  }


}catch(msgError){

  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'

  notificacoesUtil.setMsgError(tipo: "SIOPS", isMsgApp: true, exercicio: parametros.exercicio.valor);
  suspender("${msgError.toString()}");

}
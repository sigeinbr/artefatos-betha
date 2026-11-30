//[ID]359991
//[TITULO]Betha Contábil Utilitários Encerramento Inicio/Exercício
//[ARQUIVO]Betha Contábil Utilitários Encerramento Inicio Exercício.groovy
//[TAG]Utilitários Contábil
//[NATUREZA]
//[IDENTIFICADOR]bth.contabil.utilitarios.encerramento.inicio

utilitarios = importar('utilitarios_contabil_cloud');

def inverteTipoLancto = { param ->
  return (param == "D") ? "C" : "D"
}

def getMultiploRoteiro = { param ->
  ((param.roteiro[0]['saldoInvertido'] == null) ? (param.roteiro[0] << [saldoInvertido: param.saldoInvertido]): (param.roteiro[0]['saldoInvertido'] = param.saldoInvertido))
  return param.roteiro
}

/*GET ID PLANO DE CONTAS*/
def getPlanoContas = { idEntidade, exercicio ->
  return Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id ="+ idEntidade + " and exercicio.ano = " + exercicio, campos: "configuracao.id", primeiro: true)?.configuracao?.id?:null
}

// TODO: criar um componente generico que pegue todas essas informações
def getConfigContaCorrenteComponente = { idEntidade, anoExercicio ->
  def newMapConfigComp = [:]
  def idPlanoContas = getPlanoContas(idEntidade, anoExercicio)
  def camposCC = "componente(id, descricao), componenteDescricao, id, posicao, configuracao(id,lote,descricao)"
  def fonteConfig = Dados.contabilidade.v1.configuracaoContaCorrenteComponentes
  //fonteConfig = fonteConfig.busca(campos: camposCC , criterio: "configuracao.entidade.id = $idEntidade and configuracao.exercicio.ano = $anoExercicio")
  fonteConfig = fonteConfig.busca(campos: camposCC, criterio: "configuracao.entidade.id = $idEntidade and configuracao.exercicio.ano = $anoExercicio and configuracao.configuracao.id = $idPlanoContas")
  for(config in fonteConfig){
    newMapConfigComp[[lote: config.configuracao.lote, descricao: config.configuracao.descricao, componente: config.componente.descricao ]] = [ idComponente: config.componente.id ]
  }
  return newMapConfigComp
}


def getConfigContaCorrente = { idEntidade, anoExercicio ->
  def newMapConfig = [:]
  def idPlanoContas = getPlanoContas(idEntidade , anoExercicio)
  def camposCC = "componente(id, descricao), componenteDescricao, id, posicao, configuracao(id,lote,descricao)"
  def fonteConfig = Dados.contabilidade.v1.configuracaoContaCorrenteComponentes
  fonteConfig = fonteConfig.busca(campos: camposCC, criterio: "configuracao.entidade.id = $idEntidade and configuracao.exercicio.ano = $anoExercicio and configuracao.configuracao.id = $idPlanoContas")
  for(config in fonteConfig){
    newMapConfig[[lote: config.configuracao.lote, descricao: config.configuracao.descricao]] = [idConfiguracao: config.configuracao.id]
  }
  return newMapConfig
}

def getContasContabeis = {param ->
  map = [:]
  fonteConta = Dados.contabilidade.v1.contasContabeisExercicios.busca(
    campos: "id, mascara, tipo, mascaraFormatada, descricao, nivel",
    criterio: "exercicio.ano = $param.exercicio and entidade.id = $param.entidade", 
    ordenacao: "id desc")
  for(conta in fonteConta){
    if(!map[conta.mascara]){
      map[conta.mascara] = [
        id: conta.id,
        mascara: conta.mascara,
        tipo: conta.tipo,
        mascaraFormatada: conta.mascaraFormatada,
        descricao: conta.descricao,
        nivel: conta.nivel
      ]
    }
  }
  return map
}

def getContasRelacContaCorrente = { param ->
  def mascaras = []
  criterioFonte = "configuracao.configuracao.id = $param.idPlanoContas and "
  criterioFonte += "configuracao.exercicio.ano = $param.exercicio and "
  criterioFonte += "configuracao.entidade.id = $param.entidade"
  //criterioFonte += " and configuracao.condicaoScriptId is null" @CON-73562: Não está repassando os contas correntes da conta "X" para a conta "Y". Ambas as contas possuem o mesmo configurado
  dadosConfiguracao = Dados.contabilidade.v1.configuracaoContaCorrenteMascarasContas.busca(campos: "configuracao(lote,descricao), mascaraReduzida",
                                                                                           criterio: criterioFonte)

  for (dado in dadosConfiguracao) {
    mascaras << [ mascaraReduzida: dado.mascaraReduzida, lote: dado.configuracao.lote, descricao: dado.configuracao.descricao ]
  }
  return mascaras.groupBy { it -> it.mascaraReduzida }
}

def getRelacRecursos = { param ->

  def mapRelacRecursos = [:];

  idConfiguracaoRecursosAnoAnt = utilitarios.configuracoesCloud(param.exercicio-1).find{item -> item.configuracao == "RECURSO"}.id?:0;
  idConfiguracaoRecursos = utilitarios.configuracoesCloud(param.exercicio).find{item -> item.configuracao == "RECURSO"}.id?:0;

  fonteRelacRecursos = Dados.contabilidade.v1.relacionamentoRecurso;
  camposRelacRecursos = "id, recursoOrigem.numero, recursoDestino.numero, recursoOrigem.configuracao.id";

  filtroRelacRecursos = "recursoDestino.configuracao.id = $idConfiguracaoRecursos";
  
  if(idConfiguracaoRecursosAnoAnt == idConfiguracaoRecursos){//* @CON-117471: Inserida regra para identificar quando houve troca de configuração de recurso ou relacionamento individual
    filtroRelacRecursos += " and recursoOrigem.configuracao.id = $idConfiguracaoRecursos";
  }

  dadosRelacRecursos = fonteRelacRecursos.busca(campos: camposRelacRecursos,
                                                criterio: filtroRelacRecursos,
                                                ordenacao: "recursoDestino.superavitFinanceiro asc")

  for(itRelac in dadosRelacRecursos) {

    if(!mapRelacRecursos[itRelac.recursoOrigem.numero]){
      mapRelacRecursos[itRelac.recursoOrigem.numero] = [ numero: itRelac.recursoDestino.numero ]
    }

  }

  return mapRelacRecursos.sort{ it.key }
}

revendaContexto = {
  return Dados.suite.licenciamento.v1.entidades.busca(campos: "revenda(id, nome, email, cnpj), id, nome, cnpj, sigla", criterio : "id = ${contextoExecucao.idEntidade}", primeiro:true)?.revenda?.nome?:"N/A"
}

getRelacConta = { p_exercicio,p_entidade,p_pl -> 
  def RelacionamentoContas = [:]
  def fonteRelacionamentoContaContabil = Dados.contabilidade.v1.relacionamentoContaContabil.busca(
    campos: "configuracaoPlanoContasDestino(id),contaOrigem(mascara, mascaraFormatada, descricao, mascaraFormatadaReduzida, nivel, tipo), contaDestino(mascara, id, mascaraFormatada, mascaraFormatadaReduzida, descricao, tipo, nivel), anoExercicio, entidade"
  ).findAll{
    it.anoExercicio == p_exercicio && 
    it.entidade == p_entidade && 
    it.configuracaoPlanoContasDestino.id == p_pl
  }.each{
    RelacionamentoContas[it.contaOrigem.mascara] = [
      "id": it.contaDestino.id,
      "mascara": it.contaDestino.mascara,
      "descricao":  it.contaDestino.descricao,
      "tipo": it.contaDestino.tipo,
      "nivel": it.contaDestino.nivel
    ]
  }
  return RelacionamentoContas
}

def contasCorrentesComponentes  = { param ->
  def gbContaCorrenteComponente = Dados.contabilidade.v1.configuracaoContaCorrenteComponentes
  .busca(campos: "componenteDescricao, posicao,componente(descricao), configuracao(lote, descricao, id)",
         criterio: "configuracao.entidade.id = ${param.entidade} and configuracao.configuracao.id = ${param.idPlanoContas} and configuracao.exercicio.ano = ${param.exercicio}")
  .groupBy({it.configuracao.lote},{it.configuracao.descricao})
  gbContaCorrenteComponente.each{
    it.value.each{ yy ->
      gbContaCorrenteComponente[it.key][yy.key] = yy.value.sort{it.posicao}.collect{ el -> ["posicao": el.posicao,"descricao": el.componente.descricao] }
    }
  }
  return gbContaCorrenteComponente
}


def retornaIdPorMascaraConta = { arrayMascara,planoContasId,delimitador = '%', tipo = 'ANALITICO' -> 
  def filterAccounts = "(mascara like '".concat(arrayMascara.join("${delimitador}' or mascara like '")).concat("${delimitador}')")
  filterAccounts += " and tipo in ('${tipo}') and configuracao.id = ${planoContasId}"
  def lContas = Dados.contabilidade.v1.contaContabil.busca(campos: "id",criterio: filterAccounts).collect{it.id}
  return lContas
}



Scripts.exportar(
  inverteTipoLancto : inverteTipoLancto,
  getMultiploRoteiro : getMultiploRoteiro,
  getConfigContaCorrenteComponente : getConfigContaCorrenteComponente,
  getConfigContaCorrente : getConfigContaCorrente,
  getPlanoContas : getPlanoContas,
  getContasContabeis : getContasContabeis,
  getContasRelacContaCorrente : getContasRelacContaCorrente,
  getRelacRecursos : getRelacRecursos,
  revendaContexto : revendaContexto,
  getRelacConta : getRelacConta,
  contasCorrentesComponentes : contasCorrentesComponentes,
  retornaIdPorMascaraConta : retornaIdPorMascaraConta
)
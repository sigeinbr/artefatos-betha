// 88b08d19-8614-4fd6-a2f3-d030d830f603
def leiautes = parametros.leiautes.selecionado.valor
def dtCompetencia = Datas.data(parametros.competencia.valor.year, parametros.competencia.valor.month.value, 1)
def lModelos = [].toSet()
def cfgCarga = importar("ctb.efd.reinf.config.emergencial")
def configuracao = importar "ctb.efd.reinf.configuracao"
def utils = importar "utilitarios_contabil_cloud"

def getDominios = {
  // println "'${enumDominios.values().join("','")}'"
  def configDominios = Dados.pessoal.esocial.v1.configuracaoDominio.busca(
    campos: "id, descricao, urlIntegracao, deliverySystem, situacaoConfiguracaoDominio",
    criterio : "deliverySystem = 'ESOCIAL_CONTABIL'")
  .groupBy{ it.descricao }
  .collectEntries{ k, v -> [(k):v.first()] }
  return configDominios
}

def getPeriodo = { dt -> 
    return [
        "inicial" : "${dt.formatar('yyyy-MM-dd')}T00:00:00", 
        "final" :  "${utils.ultimoDiaMes(dt.mes(),dt.ano()).formatar('yyyy-MM-dd')}T23:59:59"
    ]
}

def enumDominios = [
  'produtorRuralItem' : 'Produtor Rural Itens',
  'tomadorServicoItem' : 'Tomador de Serviços Itens',
  'creditoPessoaFisicaItem' : 'Credito pessoa física itens',
  'creditoPessoaJuridicaItem' : 'Credito pessoa jurídica itens',
  //   'associacaoDesportivaItens' : 'Associação Desportiva Itens',
  // 'contribuinte' : 'Contribuinte',
  // 'associacaoDesportiva' : 'Associação Desportiva',
  // 'produtorRural' : 'Produtor Rural',
  // 'tomadorServico' : 'Tomador de Serviços',
  // 'creditoPessoaJuridica' : 'Credito pessoa jurídica',
  // 'creditoPessoaFisica' : 'Credito pessoa física',
  // 'reaberturaEventosPeriodicos' : 'Reabertura Eventos Periódicos',
  // 'fechamentoEventosPeriodicos' : 'Fechamento Eventos Periódicos',
  // 'reaberturaEventosPeriodicos4000' : 'Reabertura eventos periodicos R4000',
  // 'fechamentoEventosPeriodicos4000' : 'Fechamento eventos periodicos R4000'
]

def enumLayout = [
  "tomadorServicoItem" : "RETENCAO_CONTRIBUICAO_PREVIDENCIARIA_ITENS",
  "produtorRuralItem" : "AQUISICAO_PRODUCAO_RURAL_ITENS",
  "creditoPessoaFisicaItem" : "PAGAMENTO_CREDITO_PESSOA_FISICA_ITENS",
  "creditoPessoaJuridicaItem" : "PAGAMENTO_CREDITO_PESSOA_JURIDICA_ITENS",
]
def cfgDominioEsocial = getDominios();
if(leiautes == "TODOS"){
  lModelos = enumDominios.keySet()
}else{
  lModelos = [leiautes]
}
def intervalo = getPeriodo(dtCompetencia)

def getConteudoEsocial = { cfgEsocialId -> 
  def campos = "configuracaoDominio(schema, deliverySystem, situacaoConfiguracaoDominio, urlIntegracao, descricao, id), situacaoEsocial, situacao, vigenciaUltimaAlteracao, vigenteDesde, descricao, codigo, idNegocio, id, historicos(recibo, debitoCorrecao, situacaoEsocial, situacao, codigo, vigencia, identificador, descricao, id)"
  def ftDominios = Dados.pessoal.esocial.v1.dominiosIntegrados.busca(
    campos: campos,
    criterio: "configuracaoDominio.modulo = 'ESOCIAL_CONTABIL' and configuracaoDominio.id = '${cfgEsocialId}' and situacao = 'SEM_ERRO' and vigenteDesde >= '${intervalo.inicial}' and vigenteDesde <= '${intervalo.final}'",
    // primeiro:true
  )
  .collect{ it }
    return ftDominios
}




for(ll in lModelos){
  imprimir "====================="
  imprimir "@@@ Modelos: ${ll}"
  def cfgEsocialId = cfgDominioEsocial[enumDominios["${ll}"]].id  
  def layout = enumLayout["${ll}"]
  parametros.put('layout', ["selecionado" : ["valor" : "${layout}"]] )
  cfgCarga.registros(
    parametros.competencia.valor,
    layout,
    parametros
  )
  configuracao.integracao(parametros)
  if(parametros.dadosEntidadeEFD.dataReferencia > dtCompetencia){
    parametros.put('dadosEntidadeEFD',parametros.dadosEntidadeEFD.dadosEntidadeEFDAlternativa)
  }
  //* sumulando uma nova geração do reinf para o layout em questão!
  (dadosEnvioCP, dadosExclusao) = parametros.integracao.executar(parametros,false)
  //* buscando os dados já enviados para esta competencia ao reinf, dados estes que estão em nossa tabela de controle!
  def enviosCompetencia = configuracao.controleEnvioMensal(contextoExecucao.idEntidade,layout,dtCompetencia.mes(),dtCompetencia.ano())
  def enviosOutrasEntidades = []
  Dados.contabilidade.v1.entidades
  .busca("campos":"id", criterio: "id not in (${contextoExecucao.idEntidade})")
  .collect{it.id}
  .each{ 
    def conteudo = configuracao.controleEnvioMensal(it,layout,dtCompetencia.mes(),dtCompetencia.ano())
    conteudo = conteudo.collect{ el -> 
        [idEntidade: it] + el
    }
    enviosOutrasEntidades += conteudo
  }

//   imprimir "enviosOutrasEntidades >> ${JSON.escrever(enviosOutrasEntidades.flatten())}"
    // enviosOutrasEntidades.flatten()
//   break

  if(enviosCompetencia.isEmpty()){
    imprimir "[INFO] - Não foi enviado nenhum registro do layout '${enumDominios["${ll}"]}' para a competência ${dtCompetencia.mes()}/${dtCompetencia.ano()}"
  }
  //* buscando dados dentro do e-social, pegando tudo que foi enviado para aquele modelo/layout
  def dadosEsocial = getConteudoEsocial(cfgEsocialId)
      
  def lIdNegocioEnviando = dadosEnvioCP.idNegocio.toSet() //* dados que eu estou enviando neste momento
  def lIdNegocioEnviado = enviosCompetencia.idNegocio.toSet() //*
  def lIdNegocioEnviadoEsocial = dadosEsocial.idNegocio.toSet()
  def lIdNegocioEnviadoEsocialOutraEntidade = enviosOutrasEntidades.idNegocio.toSet()

  def lExisteEsocialNaoExisteContabil = lIdNegocioEnviadoEsocial - lIdNegocioEnviando.intersect(lIdNegocioEnviadoEsocial) //* registros que estão no eSocial mas não estão nas tabelas de controle.
  lExisteEsocialNaoExisteContabil = lExisteEsocialNaoExisteContabil - lIdNegocioEnviadoEsocialOutraEntidade.intersect(lExisteEsocialNaoExisteContabil) //* tirando os envios feitos por outras entidades que enviam para a mesma entidade do esocial
  def lExisteContabilNaoExisteEsocial = lIdNegocioEnviando - lIdNegocioEnviadoEsocial.intersect(lIdNegocioEnviando) //* registros que estão no Contábil mas não estão no eSocial.
  def lExisteContabilNaoTabelaControle = lIdNegocioEnviando - lIdNegocioEnviado.intersect(lIdNegocioEnviando) //* registros que estão sendo enviados no Contábil mas não estão em nossa tabela de controle.
//   break
  //? temos que pegar os dados que não estão no e-social, bater novamente na fonte do e-social pegando pelo idNegocio, isso porque temos a limitação da vigenteData
  //? caso lá não tenha o dado ai sim, ok, caso tenha, retirar ele do mapa ou informar operiodo que ele 

//   imprimir "lIdNegocioEnviado >> ${lIdNegocioEnviado.sort{it}}"
//   imprimir "lIdNegocioEnviando >> ${lIdNegocioEnviando.sort{it}}"
//   imprimir "lIdNegocioEnviadoEsocial >> ${lIdNegocioEnviadoEsocial.sort{it}}"
//   imprimir "lExisteEsocialNaoExisteContabil >> ${lExisteEsocialNaoExisteContabil.sort{it}}"
//   imprimir "lExisteContabilNaoExisteEsocial >> ${lExisteContabilNaoExisteEsocial.sort{it}}"
//   imprimir "lExisteContabilNaoTabelaControle >> ${lExisteContabilNaoTabelaControle.sort{it}}"
  
  if(!lExisteEsocialNaoExisteContabil.isEmpty()){
    imprimir ">> Registros que estão no e-Social e não foram enviados pelo Contábil Cloud <<"
    imprimir "[INFO] - Os registros abaixo podem ser de outras entidades que enviam dados para este e-Social"
    dadosEsocial.findAll{ it.idNegocio in lExisteEsocialNaoExisteContabil }.each{
        imprimir "Número Registro: ${Integer.valueOf(it.codigo)}"
        imprimir "Chave de Negócio: ${it.idNegocio}"
        imprimir "Data: ${it.vigenteDesde.formatar('dd/MM/yyyy')}"
        imprimir "Credor: $it.descricao"
        imprimir '---------------------'
    }
  }

  if(!lExisteContabilNaoExisteEsocial.isEmpty()){
    imprimir ">> Registros está sendo enviado ao e-Social nesta carga <<"
    dadosEnvioCP.findAll{it.idNegocio in lExisteContabilNaoExisteEsocial}.each{ 
        def data = it.vigencia.take(10).split('-')
        imprimir "Número Registro: ${Integer.valueOf(it.conteudo.codigoFormatado)}" 
        imprimir "Chave de Negócio: ${it.idNegocio}"
        imprimir "Data: ${data[2]}/${data[1]}/${data[0]}"
        imprimir "Credor: ${it.conteudo.dscDominio}"
        imprimir '---------------------'
    }
  }

  if(!lExisteContabilNaoTabelaControle.isEmpty()){
    imprimir ">> Registros que precisam ser enviados ao e-Social e que não estão nos controles do Contábil Cloud (reestimular) <<"
    dadosEnvioCP.findAll { it.idNegocio in lExisteContabilNaoTabelaControle}.each{
        def data = it.vigencia.take(10).split('-')
        imprimir "Número Registro: ${Integer.valueOf(it.conteudo.codigoFormatado)}" 
        imprimir "Chave de Negócio: ${it.idNegocio}"
        imprimir "Data: ${data[2]}/${data[1]}/${data[0]}"
        imprimir "Credor: ${it.conteudo.dscDominio}"
        imprimir '---------------------'
    }
  }

  //   enviosCompetencia.each{ el ->
  //         imprimir "${el}"
  //   }
  //   dadosEnvioCP.each{
  //     imprimir it
  //   }
  
  //break
}



// def campos = "configuracaoDominio(descricao, id), situacaoEsocial, situacao, vigenciaUltimaAlteracao, vigenteDesde, descricao, codigo, idNegocio, id, historicos(recibo, debitoCorrecao, situacaoEsocial, situacao, codigo, vigencia, identificador, descricao, id)"
// def ftDominios = Dados.pessoal.esocial.v1.dominiosIntegrados.busca(
//     campos: campos,
//     criterio: "configuracaoDominio.modulo = 'ESOCIAL_CONTABIL' and configuracaoDominio.id = '${configDominios[enumDominios.creditoPessoaFisicaItem].id}' and situacao = 'SEM_ERRO' and vigenteDesde > '2023-09-13T00:00:00'",
//     // primeiro:true
//     )
//     .collect{ it }
// // imprimir ftDominios
// for(it in ftDominios){
//     imprimir it 
//     // break
// }
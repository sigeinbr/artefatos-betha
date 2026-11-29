try{
  
  def utilitarios = importar "utilitarios_contabil_cloud"
  def log = importar "betha.contabil.sl.logs"
  def utilitariosEnvio = importar "ctb.transparencia.utilitarios"
  def utilArquivo = importar "ctb.transparencia.utilitario.arquivos"
  def despesaOrcamentaria = importar("ctb.transparencia.despesas.orcamentarias")
  def adiantamentos = importar("ctb.transparencia.adiantamentos")
  def diarias = importar("ctb.transparencia.diarias")
  def despesasViagens = importar("ctb.transparencia.despesas.viagens")      
  def conveniosRecebidos = importar("ctb.transparencia.convenios.recebidos")
  def conveniosRepassados = importar("ctb.transparencia.convenios.repassados")
  def empenhosLiquidacoes = importar("ctb.transparencia.empenhos.liquidacoes")
  def empenhosPagamentos = importar "ctb.transparencia.empenhos.pagamentos"
  def empenhosInformacoes = importar("ctb.transparencia.empenhos.info")
  def empenhosSaldos = importar("ctb.transparencia.empenhos.saldos")
  def despesaCredor = importar("ctb.transparencia.despesa.credor")
  def documentosFiscais = importar("ctb.transparencia.documentos.fiscais")
  def transferenciasFinanceirasRecebidas = importar("ctb.transparencia.transferencia.recebida")
  def transferenciasFinanceirasConcedidas = importar("ctb.transparencia.transferencia.concedida")
  def movimentacoesBancarias = importar("ctb.transparencia.movimentacoes.bancarias")
  def receitaOrcamentaria = importar("ctb.transparencia.receita.orcamentaria")
  def receitaOrcamentariaDiaria = importar("ctb.transparencia.rec.orc.diaria")
  def movimentacaoExtra = importar("ctb.transparencia.movimentacao.extra")
  def ordemCronologicaEmpenhosPagos = importar("ctb.transparencia.ordem.cronologica.empenhos.pagos")
  def ordemCronologicaEmpenhosPagar = importar("ctb.transparencia.ordem.cronologica.empenhos.pagar")
  def emendas = importar("ctb.transparencia.emendas")
  def repasses = importar("ctb.transparencia.repasses")
  
  
  def QUANTIDADE_REGISTROS_CONSULTA = 50
  def QUANTIDADE_REGISTROS_JSON = 50
  
  //Exemplo JSON para passar no parâmetro
  arquivo = Arquivo.ler(parametros.identificadores.valor, 'txt')
  JSON_IDENTIFICADORES = JSON.ler(arquivo.lerLinha())
  
  def resultado = []
  switch(parametros.layout.selecionado) {
    case "DESPESA_ORCAMENTARIA":
    resultado = despesaOrcamentaria.interacao(ids: JSON_IDENTIFICADORES,
                                              layout: parametros.layout.selecionado, 
                                              limite: QUANTIDADE_REGISTROS_CONSULTA,
                                              log: log,
                                              util: utilitariosEnvio)
    break;
    case "EMPENHO_INFORMACAO" : 
    resultado = empenhosInformacoes.interacao(ids: JSON_IDENTIFICADORES, 
                                              layout: parametros.layout.selecionado, 
                                              limite: QUANTIDADE_REGISTROS_CONSULTA,
                                              log: log,
                                              util: utilitariosEnvio)
    break;
    case "EMPENHO_PAGAMENTO":
    resultado = empenhosPagamentos.interacao(ids: JSON_IDENTIFICADORES, 
                                             layout: parametros.layout.selecionado, 
                                             limite: QUANTIDADE_REGISTROS_CONSULTA,
                                             log: log,
                                             util: utilitariosEnvio)
    break;
    case "EMPENHO_LIQUIDACAO":
    resultado = empenhosLiquidacoes.interacao(ids: JSON_IDENTIFICADORES, 
                                              layout: parametros.layout.selecionado, 
                                              limite: QUANTIDADE_REGISTROS_CONSULTA,
                                              log: log,
                                              util: utilitariosEnvio)
    break;  
    case "EMPENHO_SALDO":
    resultado = empenhosSaldos.interacao(ids: JSON_IDENTIFICADORES,      								     
                                         layout: parametros.layout.selecionado, 
                                         limite: QUANTIDADE_REGISTROS_CONSULTA,
                                         log: log,
                                         util: utilitariosEnvio)
    break;
    case "DESPESA_CREDOR":
    resultado = despesaCredor.interacao(ids: JSON_IDENTIFICADORES,      								     
                                        layout: parametros.layout.selecionado, 
                                        limite: QUANTIDADE_REGISTROS_CONSULTA,
                                        log: log,
                                        util: utilitariosEnvio)
    break;
    case "DIARIA":
    resultado = diarias.interacao(ids: JSON_IDENTIFICADORES, 
                                       layout: parametros.layout.selecionado, 
                                       limite: QUANTIDADE_REGISTROS_CONSULTA,
                                       log: log,
                                       util: utilitariosEnvio)
    break;
    case "DESPESA_VIAGEM":
    resultado = despesasViagens.interacao(ids: JSON_IDENTIFICADORES, 
                                          layout: parametros.layout.selecionado, 
                                          limite: QUANTIDADE_REGISTROS_CONSULTA,
                                          log: log,
                                          util: utilitariosEnvio)
    break;
    case "RECEITA_ORCAMENTARIA" :
    resultado = receitaOrcamentaria.interacao(ids: JSON_IDENTIFICADORES, 
                                              layout: parametros.layout.selecionado, 
                                              limite: QUANTIDADE_REGISTROS_CONSULTA,
                                              log: log,
                                              util: utilitariosEnvio)
    break;
    case "RECEITA_ORCAMENTARIA_DIARIA" :
    resultado = receitaOrcamentariaDiaria.interacao(ids: JSON_IDENTIFICADORES, 
                                                    layout: parametros.layout.selecionado, 
                                                    limite: QUANTIDADE_REGISTROS_CONSULTA,
                                                    log: log,
                                                    util: utilitariosEnvio)
    break;
    case "TRANSFERENCIA_FINANCEIRA_RECEBIDA":
    resultado = transferenciasFinanceirasRecebidas.interacao(ids: JSON_IDENTIFICADORES, 
                                                             layout: parametros.layout.selecionado, 
                                                             limite: QUANTIDADE_REGISTROS_CONSULTA,
                                                             log: log,
                                                             util: utilitariosEnvio)
    break;
    case "TRANSFERENCIA_FINANCEIRA_CONCEDIDA":
    resultado = transferenciasFinanceirasConcedidas.interacao(ids: JSON_IDENTIFICADORES, 
                                                              layout: parametros.layout.selecionado, 
                                                              limite: QUANTIDADE_REGISTROS_CONSULTA,
                                                              log: log,
                                                              util: utilitariosEnvio)
    break;
    /*case "TRANSFERENCIA_VOLUNTARIA_RECEBIDA"
break;*/
    case "ADIANTAMENTO":
    resultado = adiantamentos.interacao(ids: JSON_IDENTIFICADORES, 
                                        layout: parametros.layout.selecionado, 
                                        limite: QUANTIDADE_REGISTROS_CONSULTA,
                                        log: log,
                                        util: utilitariosEnvio,
                                        utilArquivo: utilArquivo)
    break;
    case "CONVENIO_RECEB":
    resultado = conveniosRecebidos.interacao(ids: JSON_IDENTIFICADORES, 
                                             layout: parametros.layout.selecionado, 
                                             limite: QUANTIDADE_REGISTROS_CONSULTA,
                                             log: log,
                                             util: utilitariosEnvio,
                                             utilArquivo: utilArquivo)
    break;
    case "DOCUMENTO_FISCAL" : 
    resultado = documentosFiscais.interacao(ids: JSON_IDENTIFICADORES, 
                                            layout: parametros.layout.selecionado, 
                                            limite: QUANTIDADE_REGISTROS_CONSULTA,
                                            log: log,
                                            util: utilitariosEnvio,
                                            utilArquivo: utilArquivo)
    break;  
    case "CONVENIO_REPAS":
    resultado = conveniosRepassados.interacao(ids: JSON_IDENTIFICADORES, 
                                              layout: parametros.layout.selecionado, 
                                              limite: QUANTIDADE_REGISTROS_CONSULTA,
                                              log: log,
                                              util: utilitariosEnvio,
                                              utilArquivo: utilArquivo)
    break;  
    case "EXECUCAO_EXTRA_ORCAMENTARIA":
    resultado = movimentacaoExtra.interacao(ids: JSON_IDENTIFICADORES, 
                                            layout: parametros.layout.selecionado, 
                                            limite: QUANTIDADE_REGISTROS_CONSULTA,
                                            log: log,
                                            util: utilitariosEnvio)
    break;
    case "MOVIMENTACAO_BANCARIA":
    resultado = movimentacoesBancarias.interacao(ids: JSON_IDENTIFICADORES, 
                                                 layout: parametros.layout.selecionado, 
                                                 limite: QUANTIDADE_REGISTROS_CONSULTA,
                                                 log: log,
                                                 util: utilitariosEnvio) 
    //QUANTIDADE_REGISTROS_JSON = 1
    break;
    case "ORDEM_CRONOLOGICA_EMPENHOS_PAGOS":
    resultado = ordemCronologicaEmpenhosPagos.interacao(ids: JSON_IDENTIFICADORES, 
                                                        layout: parametros.layout.selecionado, 
                                                        limite: QUANTIDADE_REGISTROS_CONSULTA,
                                                        log: log,
                                                        util: utilitariosEnvio) 
    break;  
    case "ORDEM_CRONOLOGICA_EMPENHOS_PAGAR":
    resultado = ordemCronologicaEmpenhosPagar.interacao(ids: JSON_IDENTIFICADORES, 
                                                        layout: parametros.layout.selecionado, 
                                                        limite: QUANTIDADE_REGISTROS_CONSULTA,
                                                        log: log,
                                                        util: utilitariosEnvio) 
    break;  
    case "EMENDA_PARLAMENTAR":
    resultado = emendas.interacao(ids: JSON_IDENTIFICADORES, 
                                       layout: parametros.layout.selecionado, 
                                       limite: QUANTIDADE_REGISTROS_CONSULTA,
                                       log: log,
                                       util: utilitariosEnvio)
    break;
    case "REPASSE_LEGISLATIVO":
    resultado = repasses.interacao(ids: JSON_IDENTIFICADORES, 
                                   layout: parametros.layout.selecionado, 
                                   limite: QUANTIDADE_REGISTROS_CONSULTA,
                                   log: log,
                                   util: utilitariosEnvio)
    break;
  }
  
  def JSON_LAYOUT = ""
  def cont = 1
  def limparTexto = { str -> 
    return str.replaceAll(/[^\x20-\x7EÀ-ÿ]/, "") // Remove caracteres não-ASCII
  }
  if (QUANTIDADE_REGISTROS_JSON > 0) {
    for(i in resultado.collate(QUANTIDADE_REGISTROS_JSON)){
      JSON_LAYOUT = limparTexto(JSON.escrever(i))
      def txt = Arquivo.novo("layout_"+String.valueOf(cont)+".json", "txt")
      txt.escrever(JSON_LAYOUT)
      //Personaliza o nome do arquivo no zip do resultado
      Resultado.arquivo(txt, "$contextoExecucao.idDatabase-$contextoExecucao.idEntidade-".concat(String.valueOf(parametros.layout.selecionado)).concat("-").concat(String.valueOf(cont)).concat(".json"))      
      cont++    
        }
  } else {
    JSON_LAYOUT = JSON.escrever(resultado)
    def txt = Arquivo.novo("layout.json", "txt")
    txt.escrever(JSON_LAYOUT)
    //Personaliza o nome do arquivo no zip do resultado
    Resultado.arquivo(txt, "$contextoExecucao.idDatabase-$contextoExecucao.idEntidade-".concat(String.valueOf(parametros.layout.selecionado)).concat(".json"))
  }
  Resultado.nome("$contextoExecucao.idDatabase-$contextoExecucao.idEntidade-".concat(String.valueOf(parametros.layout.selecionado)).concat("-").concat(String.valueOf(Datas.hoje().formatar('yyyy-MM-dd-hh-mm-ss'))).concat(".zip"))
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "TRANSPARENCIA", isMsgApp: true);
  suspender("${msgError.toString()}");
}
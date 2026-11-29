ultimoDia = { param ->
  if(param.mes == 12){
    dataFim = Datas.data(param.exercicio,param.mes,31);
  }else{
    dataFim = (Datas.data(param.exercicio,(param.mes + 1),1) - 1.dia)
  }
  return dataFim
}
  
try{
  
  relatorioValidacoes = []
  dados1 = []
  dados2 = []
  dados3 = []
  
  // verifica se existe o componente do De x Para estadual
  getDexPara = {
    tentar{
      relacionamentoContas = importar "betha.contabil.msc.relacionado.contas.estadual2024";
    }tratar{
      relacionamentoContas = nulo
    }
    return relacionamentoContas
  }
  
  /*
  1 . Utilizar a fonte de dados balancete dinamico por conta corrente...
  2 . Vamos precisar o saldo conta por conta corrente validando o ultimo dia dos mês anteriores...
  3 . Renomear o arquivo 
  */
  
  // componente
  utilitarios = importar "betha.contabil.msc.utilitarios2024";
  validacoes = importar "betha.contabil.msc.validacoes2024";
  componentesMSC = importar "betha.contabil.msc_2024";
  
  // Parâmetros Gerais
  exercicio = parametros.exercicio.valor
  mes = Integer.valueOf(parametros.mes.selecionado.valor)
  isEncerramento = ((mes == 13) ? true : false)
  tipoArq = parametros.extensao.selecionado.valor
  descarteEntid = parametros.descarteEntid?.selecionados?.valor?:nulo
  arquivo = parametros.arq?.valor?:nulo
  
  ident = Dados.suite.licenciamento.v1.entidades.busca(campos: "municipio.codigoIBGE",criterio:"id = ${contextoExecucao.idEntidade}",primeiro:true).municipio.codigoIBGE
  ident = String.valueOf(ident).concat("EX")
  
  def lEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id").collect{it.id.toString()}
  if(descarteEntid){
    descarteEntid = descarteEntid.collect{it.toString()}
    def result = lEntidades - lEntidades.intersect(descarteEntid)
    if(result.isEmpty()){
      return 
    }
  }
  
  // Busca todas as entidades
  listEntid = ""
  listEntid = utilitarios.dadosEntidades(descarteEntid) // função com dados das entidades
  dataIni = Datas.data(exercicio,mes,1).formatar('yyyy-MM-dd')
  dataFin = utilitarios.ultimoDia([exercicio: exercicio, mes: mes])
  dataFinValidacao = ultimoDia([exercicio: exercicio, mes: mes])
  mesAno = (isEncerramento == true) ? "$exercicio-13" : dataFin.esquerda(7)
  encerramento = (isEncerramento == true ) ? importar ("betha.contabil.msc.encerramento2024") : null // componente da matriz de encerramento..
  contador = 0
  tipoLancamento = ""
  periodo = ""
  relacionamentoContas = getDexPara() // verifica se existe o componente
  planoSTN = validacoes.getPlanoContasSTN()
  
  
  // arquivo de log
  csvLog = Arquivo.novo("Arquivo de Conferencia MSC.csv",'csv')
  csvLog = utilitarios.escreveCabecalhoLogCsv(csvLog)
  
  
  nomeArq = ("MatrizSaldosContabeis - $ident - $mesAno")
  // geração do arquivo
  if(tipoArq == "XML") { // cria xml 
    arq = Arquivo.novo(nomeArq.concat(".xml"), 'xml', [indentar:'S'])
    arq = utilitarios.escreveCabecalhoXml([ident: ident, dataIni: dataIni, dataFin: dataFin, mesAno: mesAno, xml: arq, encerramento: isEncerramento, exercicio: exercicio]) // escrevendo o cabeçalho do xml
    arq.escreverInicioElemento('gl-cor:entryHeader') // escreve lançamentos
  }else{ // cria csv
    arq = Arquivo.novo(nomeArq.concat(".csv"),'csv',[delimitador:';'])
    arq = utilitarios.escreveCabecalhoCsv([identificacao: ident, exercicio: exercicio, mes: mes, arq: arq, encerramento: isEncerramento, exercicio: exercicio]) // escreve cabeçalho
  }
  
  def isGeracao = true;
  
  relatorioValidacoes = componentesMSC.gerarValidacao([listEntid: listEntid, exercicio: exercicio, dataIni: dataIni, dataFin: dataFin, dataFinValidacao: dataFinValidacao])
  
  if(relatorioValidacoes.size() == 0){
    if(isEncerramento) {
      imprimir "Geração Encerramento"
  
      fonteEncerramento = encerramento.geraMSCEncerramento(    
        paramEncerramento = [
          listEntid: listEntid,
          exercicio: exercicio,
          mes: 12,
          dataIni: "$exercicio-01-01",
          dataFin: "$exercicio-12-31",
          tipoArq: tipoArq,
          arq: arq,
          planoSTN: planoSTN,
          relacionamentoContas: relacionamentoContas,
          relatorioValidacoes: relatorioValidacoes
        ]
      )
      
      fonteEncerramento.each{ a, b ->
        relatorioValidacoes += b.relatorioValidacoes
        dados1 += b.dados
        arq = b.arq
      }
      
      for(item in dados1){
        csvLog.escrever(item.entidade) // nome entidade
        csvLog.escrever(item.contaContabil) // conta contabil
        csvLog.escrever(item.contaGeracaoArquivo) // conta STN
        csvLog.escrever(item.valor) // valor
        csvLog.escrever(item.tipoLancamento) // tipo lancamento
        csvLog.escrever(item.tipoPeriodo) // tipo periodo
        csvLog.escrever(item.contaCorrente) // conta corrente
        csvLog.escrever(item.informacaoComplementar1)
        csvLog.escrever(item.tipoInformacaoComplementar1)
        csvLog.escrever(item.informacaoComplementar2)
        csvLog.escrever(item.tipoInformacaoComplementar2)
        csvLog.escrever(item.informacaoComplementar3)
        csvLog.escrever(item.tipoInformacaoComplementar3)
        csvLog.escrever(item.informacaoComplementar4)
        csvLog.escrever(item.tipoInformacaoComplementar4)
        csvLog.escrever(item.informacaoComplementar5)
        csvLog.escrever(item.tipoInformacaoComplementar5)
        csvLog.escrever(item.informacaoComplementar6)
        csvLog.escrever(item.tipoInformacaoComplementar6)
        csvLog.novaLinha()
      }
      
    }else{
      
      imprimir "Geração Mensal - Agregada"
      
      fonteBalanceteDinamico = componentesMSC.fonteBalanceteDinamico(
        [exercicio: exercicio, 
         relatorioValidacoes: relatorioValidacoes,
         entidades: listEntid, 
         relacionamentoContas: relacionamentoContas, 
         dataIni: dataIni,
         dataFin: dataFin,
         planoSTN: planoSTN,
         tipoArq: tipoArq,
         arq: arq]
      )
      
      fonteBalanceteDinamico.each{ a, b ->
        relatorioValidacoes += b.relatorioValidacoes
        dados2 += b.dados
        arq = b.arq
      }
      
      for(item in dados2){
        csvLog.escrever(item.entidade) // nome entidade
        csvLog.escrever(item.contaContabil) // conta contabil
        csvLog.escrever(item.contaGeracaoArquivo) // conta STN
        csvLog.escrever(item.valor) // valor
        csvLog.escrever(item.tipoLancamento) // tipo lancamento
        csvLog.escrever(item.tipoPeriodo) // tipo periodo
        csvLog.escrever(item.contaCorrente) // conta corrente
        csvLog.escrever(item.informacaoComplementar1)
        csvLog.escrever(item.tipoInformacaoComplementar1)
        csvLog.escrever(",,,,,,,,,,")
        csvLog.novaLinha()
      }
      
      fonteBalanceteDinamicoCC = componentesMSC.fonteBalanceteDinamicoCC(
        [exercicio: exercicio, 
         relatorioValidacoes: relatorioValidacoes,
         entidades: listEntid, 
         relacionamentoContas: relacionamentoContas, 
         dataIni: dataIni,
         dataFin: dataFin,
         mes: mes,
         planoSTN: planoSTN,
         tipoArq: tipoArq,
         arq: arq]
      )
          
      fonteBalanceteDinamicoCC.each{ a, b ->
        relatorioValidacoes += b.relatorioValidacoes
        dados3 += b.dados
        arq = b.arq
      }
      
      for(item in dados3){
        csvLog.escrever(item.entidade) // nome entidade
        csvLog.escrever(item.contaContabil) // conta contabil
        csvLog.escrever(item.contaGeracaoArquivo) // conta STN
        csvLog.escrever(item.valor) // valor
        csvLog.escrever(item.tipoLancamento) // tipo lancamento
        csvLog.escrever(item.tipoPeriodo) // tipo periodo
        csvLog.escrever(item.contaCorrente) // conta corrente
        csvLog.escrever(item.informacaoComplementar1)
        csvLog.escrever(item.tipoInformacaoComplementar1)
        csvLog.escrever(item.informacaoComplementar2)
        csvLog.escrever(item.tipoInformacaoComplementar2)
        csvLog.escrever(item.informacaoComplementar3)
        csvLog.escrever(item.tipoInformacaoComplementar3)
        csvLog.escrever(item.informacaoComplementar4)
        csvLog.escrever(item.tipoInformacaoComplementar4)
        csvLog.escrever(item.informacaoComplementar5)
        csvLog.escrever(item.tipoInformacaoComplementar5)
        csvLog.escrever(item.informacaoComplementar6)
        csvLog.escrever(item.tipoInformacaoComplementar6)
        csvLog.novaLinha()
      }
      
    }
    
    arquivoConteudo = componentesMSC.fonteArquivo(arquivo: arquivo)
    // consolida dados 
    if(arquivo != nulo){
      for(arqCont in arquivoConteudo){
        if(tipoArq == "XML"){
          arq = utilitarios.escreveXmlTagLancamento([contador: arqCont.contador, contaContabil: arqCont.conta, xml: arq]) // lancamento
          for( info in arqCont.infoComplementar) { // percorre os dados de lancamento
            arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(info.info), contaCorrente: info.tipo]) // conta corrente
          }
          arq = utilitarios.finalizaTagLancamentoXml([valorLancamento: arqCont.valor, tipoLancamento: arqCont.tipoLancamento, periodo: arqCont.identificacao, xml: arq]) // finaliza
        }else{
          arq = utilitarios.consolidaCsv([dados: arqCont, csv: arq]);
        }
      }
    }
    
    // TODO: antes de finalizar o XML temos que consolidar as informações... ler o arquivo do argumento e depois 
    if(tipoArq == "XML"){// finaliza arquivo xml
      arq = utilitarios.finalizaXML(arq)
    }
    Resultado.arquivo(csvLog)
    Resultado.arquivo(arq)
  }
  
  // TODO: consolidação da entidade não betha.
  // TODO1: verificar com o Rokson a questão de mais de uma entidade fora do cloud... verificar consorcios como vamos fazer geramos as informações gerais...
  
  // resultado dos arquivos zip, xml e validações
  if(relatorioValidacoes.size() > 0){
    logHtml = importar "util.log";
    listaValidacoes = [];
    for(valid in relatorioValidacoes.sort{it.entidade}){
      listaValidacoes << [
        tipoMsg: valid.msg,
        msg: valid.validacao,
        sistema: valid.entidade,
        link: valid.link,
        solucao: valid.resolucao
      ]
    }
    parametrosHTML = [
      Entidade: [nome: 'Entidade', valor: listEntid[0].id],
      Ano:      [nome: 'Exercício', valor: exercicio],
      Mes:      [nome: 'Mês', valor: mes],
      Assunto:  [nome: 'Assunto', valor: "Matriz de Saldos Contábeis"]
    ]
    
    logHtml.insereLogHtml(listEntid[0].id, 'Validações da Matriz de Saldos Contábeis', listaValidacoes);
    logHtml.montaLogHtml('Validações da Matriz de Saldos Contábeis',parametrosHTML)
    logHtml.salvarHtml(nomeArq)
  }

}catch(msgError){

  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao';

  notificacoesUtil.setMsgError(tipo: "MSC", isMsgApp: true, exercicio: parametros.exercicio.valor);
  suspender("${msgError.toString()}");

}

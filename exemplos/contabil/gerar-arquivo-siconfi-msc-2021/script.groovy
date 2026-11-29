relatorioValidacoes = [] 

objContaCorrente = {
  return [
    PO : null , 
    FP : null , 
    FR : null , 
    NR : null , 
    ND : null , 
    AI : null , 
    FS : null , 
    DC : null ,
    CF : null
  ]
}

getTokenContabil = { idEntidade ->
  databaseId = 0
  fonteEntidades = Dados.contabilidade.v1.entidades;
  filtroEntidades = "id = $idEntidade"
  dadosEntidades = fonteEntidades.busca(criterio: filtroEntidades,campos: "databaseId, id")
  percorrer (dadosEntidades) { itemEntidades ->
    databaseId = itemEntidades.databaseId
  }
  token = BaseCodec.padrao64().codifica("database:$databaseId,entity:$idEntidade").texto()
  //imprimir token
  retornar token
}

// verifica se existe o componente do De x Para estadual
getDexPara = {
  tentar{
    relacionamentoContas = importar "betha.contabil.msc.relacionado.contas.estadual2021"
  }tratar{
    relacionamentoContas = nulo
  }
  return relacionamentoContas
}

/*
1 . Utilizar a fonte de dados balancete dinamico por conta corrente...
2 . Vamos precisar o saldo conta por conta corrente  validando o ultimo dia dos mês anteriores... 
3 . Renomear o arquivo 
*/

// componente
utilitarios = importar "betha.contabil.msc.utilitarios2021";
validacoes = importar "betha.contabil.msc.validacoes2021"

//Parâmetros Gerais
exercicio = parametros.exercicio.valor
mes = Integer.valueOf(parametros.mes.selecionado.valor)
isEncerramento = ((mes == 13) ? true : false)
ident = parametros.ident.valor
tipoArq = parametros.extensao.selecionado.valor
descarteEntid = parametros.descarteEntid?.selecionados?.valor?:nulo
arquivo = parametros.arq?.valor?:nulo

//Busca todas as entidades
listEntid = ""
listEntid = utilitarios.dadosEntidades(descarteEntid) // função com dados das entidades
dataIni = Datas.data(exercicio,mes,1).formatar('yyyy-MM-dd')
dataFin = utilitarios.ultimoDia([exercicio : exercicio , mes : mes])
mesAno = (isEncerramento == true) ? "$exercicio-13" : dataFin.esquerda(7)
encerramento = (isEncerramento == true ) ? importar ("betha.contabil.msc.encerramento2021") : null  // componente da matriz de encerramento..
contador = 0
tipoLancamento = ""
periodo = ""
relacionamentoContas = getDexPara() // verifica se existe o componente
planoSTN = validacoes.getPlanoContasSTN()
linkContabil = "https://contabil.cloud.betha.com.br/#/entidades/"
hiperlinkSTN = "<a href='https://sisweb.tesouro.gov.br/apex/f?p=2501:9::::9:P9_ID_PUBLICACAO_ANEXO:11360' target='#blank'>PCASP da MSC</a>"


// arquivo de log
csvLog = Arquivo.novo("Arquivo de Conferencia MSC.csv",'csv')
csvLog = utilitarios.escreveCabecalhoLogCsv(csvLog)


nomeArq = ("MatrizSaldosContabeis - $ident - $mesAno")
// geração do arquivo
if(tipoArq == "XML" ){ // cria xml 
  arq = Arquivo.novo(nomeArq.concat(".xml"), 'xml', [indentar:'S']) 
  arq =  utilitarios.escreveCabecalhoXml([ident : ident, dataIni : dataIni,dataFin : dataFin,mesAno : mesAno, xml : arq , encerramento : isEncerramento, exercicio : exercicio]) // escrevendo o cabeçalho do xml
  arq.escreverInicioElemento('gl-cor:entryHeader') //escreve lançamentos
}else{ // cria csv
  arq = Arquivo.novo(nomeArq.concat(".csv"),'csv',[delimitador:';']) 
  arq = utilitarios.escreveCabecalhoCsv([identificacao  :ident , exercicio : exercicio ,mes : mes , arq :arq , encerramento : isEncerramento, exercicio : exercicio]) // escreve cabeçalho
}

if(isEncerramento){
  imprimir "Geração Encerramento"
  paramEncerramento = [
    listEntid : listEntid ,
    exercicio : exercicio , 
    mes  : 12 , 
    dataIni : "$exercicio-01-01", 
    dataFin : "$exercicio-12-31",
    tipoArq : tipoArq , 
    linkContabil : linkContabil ,
    csvLog : csvLog,
    arq : arq,
    relacionamentoContas : relacionamentoContas,
    utilitarios : utilitarios,
    validacoes : validacoes,
    relatorioValidacoes : relatorioValidacoes,
    hiperlinkSTN : hiperlinkSTN
  ]
  encerramento.geraMSCEncerramento(paramEncerramento)
}else{
  imprimir "Geração Mensal - Agregada"
  // percorre as entidades para gerar os dados de cada uma
  // listEntid = listEntid.find{it -> it.id == 32}
  // listEntid = [listEntid] 
  // imprimir listEntid
  for(entidades in listEntid) {
    idPlanoContas = utilitarios.planoContas([exercicio : exercicio, entidade : entidades.id])
    base64Token = getTokenContabil(entidades.id)
    linkPlanoContas = linkContabil.concat(base64Token).concat("/escrituracao/planos-contas/$idPlanoContas")
    
    newMapContas = utilitarios.getAccountSTN(idPlanoContas) 
    // parametros balancete
    parametrosLancamento = [
      exercicio: exercicio, 
      entidadeId: entidades.id, 
      configuracaoPlanoContasId: idPlanoContas ,  // pega o plano de contas
      dataInicial: dataIni, 
      dataFinal: dataFin
    ]
    
    //CONTAS QUE NÃO POSSUEM O CONTA CORRENTE DO SICONFI NO CLOUD*/

    camposDinamicos = "conta(id,mascara,mascaraReduzidaFormatada,tipo),contasSuperiores, saldoAnterior, totalDebito, totalCredito, saldoAtual"
    criterioDinamicos = "conta.tipo = 'A' and identificacao.tipo != 'E' and "
    //criterio de contas para pegar as contas analiticas e com inicio nas mascaras abaixo, regras de negócio ver com o rokson:
    //as contas abaixo não tem conta corrente do siconfi no sistema contábil, porem para o siconfi tem que enviar dados dessas contas.(PO que é gerado fixo no script).
    
    criterioDinamicos += "(conta.mascara like '23*' or conta.mascara like '3*' or conta.mascara like '4*' or " 
    criterioDinamicos += "conta.mascara like '51*' or conta.mascara like'5223*' or conta.mascara like '5229*' or "
    criterioDinamicos += "conta.mascara like '61*' or conta.mascara like '6229*'or conta.mascara like '71*' or "
    criterioDinamicos += "conta.mascara like '722*' or conta.mascara like '723*' or conta.mascara like '724*' or "
    criterioDinamicos += "conta.mascara like '729*' or conta.mascara like '73*' or conta.mascara like '74*' or " 
    criterioDinamicos += "conta.mascara like '752*' or conta.mascara like '78*' or conta.mascara like '79*' or "
    criterioDinamicos += "conta.mascara like '81*' or conta.mascara like '822*' or conta.mascara like '823*' or "
    criterioDinamicos += "conta.mascara like '824*' or conta.mascara like '83*' or conta.mascara like '84*' or "
    criterioDinamicos += "conta.mascara like '852*' or conta.mascara like '88*' or conta.mascara like '89*')"
    //criterioDinamicos = "conta.id = 682197"
    
    BalanceteDinamico = Dados.contabilidade
    .v1
    .balanceteDinamico
    .busca(campos: camposDinamicos,
           criterio : criterioDinamicos, 
           parametros: parametrosLancamento);
    //Fim leitura da fonte
    if(entidades.UF != "BA"){ // para BA vamos pegar direto do componente
      for(balanceteD in BalanceteDinamico){ 
        // imprimir balanceteD
        saldoInicialCC1 = 0
        valorDebitoCC1 = 0
        valorCreditoCC1 = 0
        saldoFinalCC1 = 0  
        valorLancamentoCC1 = 0
        
        saldoInicialCC1 = balanceteD.saldoAnterior
        valorDebitoCC1 = balanceteD.totalDebito
        valorCreditoCC1 = balanceteD.totalCredito
        saldoFinalCC1 = balanceteD.saldoAtual
        dadosContas = [mascara : balanceteD.conta.mascara , descricao : balanceteD.conta.descricao ]

        contaContabilCC1 = null
        chave = [idConta : balanceteD.conta.id]    
        
        if(newMapContas[chave]){ // primeira camada de validação de contas
          contaContabilCC1 = newMapContas[chave]?.mascaraSTN?:null // aplica o dado adicional
          //imprimir "1. -> " + newMapContas[chave]?.mascaraSTN + " >> " + balanceteD.conta.mascara ; imprimir "----------------------" ; }
          if(planoSTN.find{aux -> aux == contaContabilCC1} == null){
            relatorioValidacoes << [ 
              entidade : entidades.nome , 
              tipo : "RELACIONAMENTO_CONTAS" , 
              msg : "E" ,
              validacao : "A conta contábil $dadosContas.mascara - $dadosContas.descricao deve possuir o campo 'Conta STN' preenchido com uma conta de último nível do $hiperlinkSTN" , 
              resolucao : "Acesso o cadastro de conta contábil, vá a guia campos adicionais, e verique o conteúdo do campo 'Conta STN'",
              link : linkPlanoContas
            ]
          }
        }
        if(relacionamentoContas){ // verifica se o componente existe
          if(!contaContabilCC1){ // aplica o de x para 
            contaContabilCC1 = relacionamentoContas.DexPara(balanceteD.conta.mascara)
            //  if(contaContabilCC1 != null){imprimir "2. -> " + relacionamentoContas.DexPara(balanceteD.conta.mascara) + " >> " + balanceteD.conta.mascara ; imprimir "----------------------" ; }
          }
        }
        if(!contaContabilCC1){ // aplica a conta pai
          contaContabilCC1 = planoSTN.find{aux -> aux == balanceteD.conta.mascara.esquerda(9)}
          //if(contaContabilCC1 != null){imprimir "3. -> " + contaContabilCC1 + " >> " + balanceteD.conta.mascara ; imprimir "----------------------" ;}
          if(contaContabilCC1 == null){
            contaContabilCC1 = utilitarios.getContaPai([contasSuperiores : balanceteD.contasSuperiores, planoSTN : planoSTN])
            //if(contaContabilCC1 != null){imprimir "3. -> " + contaContabilCC1  + " >> " + balanceteD.conta.mascara ; imprimir "----------------------" ; }
          }
        }
        if(!contaContabilCC1){ // pega os 9 digitos
          contaContabilCC1 = balanceteD.conta.mascara.esquerda(9)
          //imprimir "4. -> " + contaContabilCC1 + " >> " + balanceteD.conta.mascara
          relatorioValidacoes << [ 
            entidade : entidades.nome , 
            tipo : "RELACIONAMENTO_CONTAS" , 
            msg : "E" ,
            validacao : "A conta contábil $dadosContas.mascara - $dadosContas.descricao deve possuir o campo 'Conta STN' preenchido com uma conta de último nível do $hiperlinkSTN" , 
            resolucao : "Acesso o cadastro de conta contábil, vá a guia campos adicionais, e verique o conteúdo do campo 'Conta STN', ou contete seu canal de atendimento.",
            link : linkPlanoContas
          ]
          /*imprimir "----------------------"*/
        }
        
        tipoLancamento = ""
        
        //contaContabilCC1 = contaSTN(balanceteD.conta.id) // chama a função de de x para e retorna a mascara da conta
        chave = [idConta : balanceteD.conta.id]
        contaContabilCC1 = newMapContas[chave]?.mascaraSTN?:contaContabilCC1
        
        // TODO :  Não gerar tag's para valores zerados.. as tag abaixo representam o saldo inical da conta, total debitos e creditos e o saldo atual...
        percorrer(ate:4){
          contador = contador + 1 
          if (indice == 1){ 
            periodo = "beginning_balance" // saldo inicial
            if (saldoInicialCC1 < 0){
              tipoLancamento = "C"
              valorLancamentoCC1 = saldoInicialCC1 * -1
            }
            if (saldoInicialCC1 > 0){
              tipoLancamento = "D"
              valorLancamentoCC1 = saldoInicialCC1
            }          
          }else{
            if (indice == 2){
              valorLancamentoCC1 = valorDebitoCC1
              tipoLancamento = "D"
              periodo = "period_change" // valor credito ou debito do periodo
            }else{
              if (indice == 3){
                valorLancamentoCC1 = valorCreditoCC1
                tipoLancamento = "C"
                periodo = "period_change" // valor credito ou debito do periodo
              }else{
                if (indice == 4){               
                  periodo = "ending_balance" // saldo atual 
                  if (saldoFinalCC1 < 0){
                    tipoLancamento = "C"
                    valorLancamentoCC1 = saldoFinalCC1 * -1
                  }
                  if (saldoFinalCC1 >= 0){
                    tipoLancamento = "D"
                    valorLancamentoCC1 = saldoFinalCC1
                  }
                }
              }
            }
          }
          
          
          // geração do arquivo
          if (valorLancamentoCC1 != 0){     
            // geração do log
            csvLog.escrever(entidades.nome) // nome entidade
            csvLog.escrever(dadosContas.mascara) // conta contabil
            csvLog.escrever(contaContabilCC1) // conta STN
            csvLog.escrever(String.valueOf(valorLancamentoCC1)) // valor
            csvLog.escrever(tipoLancamento) // tipo lancamento
            csvLog.escrever(periodo) // tipo periodo
            csvLog.escrever("Poder e Órgão") // conta corrnete
            csvLog.escrever("$entidades.PO")
            csvLog.escrever("PO")
            csvLog.escrever(",,,,,,,,,,")
            csvLog.novaLinha()
            
            if(tipoArq == "XML"){ // escreve no xml 
              arq = utilitarios.escreveXmlLancamentoSemContaCorrente([
                contador : contador ,
                contaContabil : contaContabilCC1,
                valor : valorLancamentoCC1,
                tipoLancamento : tipoLancamento,
                periodo : periodo,
                PO : entidades.PO,
                xml : arq
              ])
            }else{ // escreve no csv
              param = []
              param << [
                csv : arq, 
                contador : contador ,
                contaContabil : contaContabilCC1,
                valorLancamento : valorLancamentoCC1 , 
                tipoLancamento : tipoLancamento , 
                periodo : periodo,
                infoComplementar  : []
              ]             
              param[0].infoComplementar << [contaCorrente : "PO" , valor : String.valueOf(entidades.PO)]
              arq = utilitarios.escreveLancamentoCsv(param);
            }
          }
        }
      }
    }

    //BALANCETE DINAMICO CONTA CORRENTE
    campoFonte  = "conta(id,mascara,mascaraFormatada,mascaraReduzida,mascaraReduzidaFormatada,descricao,tipo,nivel),saldoAnterior,saldoAtual,totalDebito,totalCredito,contasCorrentes,contasSuperiores"
    // filtro 
    criterioFonte  = "lote = 'SICONFI'"
    if(mes == 12) {
      criterioFonte += " and (identificacao.tipo in ('D','A','I') or (identificacao.tipo = 'E' and historico = 'Encerramento de exercício: inscrição de restos a pagar do exercício - Parte 1.'))"
    }else{
      criterioFonte += " and identificacao.tipo != 'E'"
    }

    // criterioFonte += " and conta.id = 5200635"
    imprimir "balanceteDinamicoContaCorrente"
    imprimir campoFonte
    imprimir criterioFonte
    //criterioFonte = "lote = 'SICONFI' and conta.id = 682197"
    fonteBalancedeDinamicoContaCorrente = Dados.contabilidade
    .v1
    .balanceteDinamicoContaCorrente
    .busca(campos:campoFonte,
           criterio:criterioFonte, 
           ordenacao : "conta.id asc",
           parametros: parametrosLancamento)
    // monta o relatório para contas correntes
    for(fonteContaCorrente in fonteBalancedeDinamicoContaCorrente) { 
      // imprimir fonteContaCorrente
      dadosContas = [mascara : fonteContaCorrente.conta.mascara , descricao : fonteContaCorrente.conta.descricao ]
      valorLancamento = 0
      saldoFinal = 0
      valorDebito = 0
      valorCredito = 0
      saldoFinal = 0  
      saldoInicial = 0
      PO = (entidades.UF == "BA") ? null : entidades.PO
      FP = ""
      FR = ""
      NR = ""
      ND = ""
      AI = ""
      FS = ""
      DC = ""
      CF = ""

      //contaContabil = Caracteres.esquerda(fonteContaCorrente.conta.mascaraReduzida.concat(Caracteres.repetir('0',9)),9)
      //contaContabil = utilitarios.DexPara(contaContabil)
      //contaContabil = contaSTN(fonteContaCorrente.conta.id)
      //contaContabil = newMapContas[chave].mascaraSTN  // TODO : Implementação do novo metodo de pegar as contas... 
      chave = [idConta : fonteContaCorrente.conta.id]
      contaContabil = null
      if(newMapContas[chave]){ // primeira camada de validação de contas
        contaContabil = newMapContas[chave]?.mascaraSTN?:null // aplica o dado adicional
        //imprimir "1. -> " + newMapContas[chave]?.mascaraSTN + " >> " + balanceteD.conta.mascara ; imprimir "----------------------" ; }
        if(planoSTN.find{aux -> aux == contaContabil} == null){
          relatorioValidacoes << [ 
            entidade : entidades.nome , 
            tipo : "RELACIONAMENTO_CONTAS" , 
            msg : "E" ,
            validacao : "A conta contábil $dadosContas.mascara - $dadosContas.descricao deve possuir o campo 'Conta STN' preenchido com uma conta de último nível do $hiperlinkSTN" , 
            resolucao : "Acesso o cadastro de conta contábil, vá a guia campos adicionais, e verique o conteúdo do campo 'Conta STN'",
            link : linkPlanoContas
          ]
        }
      }
      
      
      if(relacionamentoContas){ // verifica se o componente existe
        if(!contaContabil){ // aplica o de x para 
          contaContabil = relacionamentoContas.DexPara(fonteContaCorrente.conta.mascara)
          //if(contaContabil != null){imprimir "2. -> " + relacionamentoContas.DexPara(fonteContaCorrente.conta.mascara) + " >> " + fonteContaCorrente.conta.mascara ; imprimir "----------------------" ; }
        }
      }
      if(!contaContabil){ // aplica a conta pai
        contaContabil = planoSTN.find{aux -> aux == fonteContaCorrente.conta.mascara.esquerda(9)}
        //if(contaContabil != null){imprimir "3. -> " + contaContabil + " >> " + fonteContaCorrente.conta.mascara ; imprimir "----------------------" ;}
        if(contaContabil == null){
          contaContabil = utilitarios.getContaPai([contasSuperiores : fonteContaCorrente.contasSuperiores, planoSTN : planoSTN])
          //if(contaContabil != null){imprimir "3. -> " + contaContabil  + " >> " + fonteContaCorrente.conta.mascara ; imprimir "----------------------" ; }
        }
      }
      if(!contaContabil){ // pega os 9 digitos
        contaContabil = fonteContaCorrente.conta.mascara.esquerda(9)
        relatorioValidacoes << [ 
          entidade : entidades.nome , 
          tipo : "RELACIONAMENTO_CONTAS" , 
          msg : "E" ,
          validacao : "A conta contábil $dadosContas.mascara - $dadosContas.descricao deve possuir o campo 'Conta STN' preenchido com uma conta de último nível do $hiperlinkSTN" , 
          resolucao : "Acesso o cadastro de conta contábil, vá a guia campos adicionais, e verique o conteúdo do campo 'Conta STN', ou contete seu canal de atendimento.",
          link : linkPlanoContas
        ]
        //imprimir "4. -> " + contaContabil + " >> " + fonteContaCorrente.conta.mascara
        /*imprimir "----------------------"*/
      }
      
      contaCorrente = ""
      for(contCorr in fonteContaCorrente.contasCorrentes){

        // if(fonteContaCorrente.conta.id == 5200635){
        //     imprimir ">> ${fonteContaCorrente.conta.mascara} - Contas Correntes : ${contCorr}"
        // }
        // começa zerando para depois alimentar
        valorLancamento = 0
        valorDebito = 0
        valorCredito = 0
        saldoFinal = 0  
        saldoInicial = 0
        
        contaCorrente = contCorr.contaCorrente.descricao // pega o conta corrente que estamos usando no momento
        if(contaCorrente == "Fonte/Destinação"){imprimir contCorr}
        for(comp in contCorr.contaCorrente.componentes) {
          switch(comp.propriedade) {
            case "Poder ou Órgão" : PO = comp.valor ; break ;
            case "Atributo" :  FP = comp.valor ; break;
            case "Fonte/Destinação" :  FR = comp.valor ; break;
            case "NR-Natureza de receita" : NR = comp.valor ; break;
            case "ND-Natureza de despesa" : ND = comp.valor ; break;
            case "Ano restos" : AI = comp.valor ; break;
            case "Funcional" : FS = comp.valor ; break;
            case "Dívida Consolidada" : DC = comp.valor ; break;
            case "Complemento Fonte/Destinação" : CF = comp.valor ; break;
            default : nulo
          }
        }

        saldoInicial = contCorr.saldoAnterior
        saldoFinal = contCorr.saldoAtual
        valorDebito = contCorr.totalDebito
        valorCredito = contCorr.totalCredito
        if (FP == "F"){
          FP = '1'
        }else{
          if (FP == "P"){
            FP = '2'
          }
        }
        // TODO : Saldo inicial não está sendo calculado 100%, por isso trocar de fonte também...
        percorrer(ate:4){
          contador = contador + 1       
          if (indice == 1){ 
            periodo = "beginning_balance"
            if (saldoInicial < 0){
              tipoLancamento = "C"
              valorLancamento = saldoInicial.abs()
            }
            if (saldoInicial > 0){
              tipoLancamento = "D"
              valorLancamento = saldoInicial
            } 
          }else{
            if (indice == 2){
              valorLancamento = valorDebito
              tipoLancamento = "D"
              periodo = "period_change"
            }else{
              if (indice == 3){
                valorLancamento = valorCredito
                tipoLancamento = "C"
                periodo = "period_change"  
              }else{
                if (indice == 4){
                  periodo = "ending_balance"
                  if (saldoFinal < 0){
                    tipoLancamento = "C"
                    valorLancamento = saldoFinal.abs()
                  }
                  if (saldoFinal >= 0){
                    tipoLancamento = "D"
                    valorLancamento = saldoFinal
                  }
                }
              }
            }
          }
          
          if (valorLancamento != 0){
            // if(fonteContaCorrente.conta.id == 5200635){
            //     imprimir ">> (Valor diferente de zero) - ${fonteContaCorrente.conta.mascara} - Contas Correntes : ${contCorr}"
            // }
           /* if(fonteContaCorrente.conta.mascara == "1111119000402000032"){
                imprimir ">>>>>>>>>>>>>>>>>>>>>>>>"
                imprimir fonteContaCorrente
                imprimir contCorr
                imprimir entidades.nome
                imprimir dadosContas.mascara
                imprimir contaContabil
                imprimir String.valueOf(valorLancamento)
                imprimir tipoLancamento
                imprimir periodo
                imprimir "<<<<<<<<<<<<<<<<<<<<<<<"
            }*/
            // geração do log
            csvLog.escrever(entidades.nome) // nome entidade
            csvLog.escrever(dadosContas.mascara) // conta contabil
            csvLog.escrever(contaContabil) // conta STN
            csvLog.escrever(String.valueOf(valorLancamento)) // valor
            csvLog.escrever(tipoLancamento) // tipo lancamento
            csvLog.escrever(periodo) // tipo periodo
            
            // gerando aquivo 
            if(tipoArq == "XML"){
              arq = utilitarios.escreveXmlTagLancamento([contador : contador , contaContabil : contaContabil , xml : arq])
            }else{
              param = []
              param << [
                csv : arq, 
                contador : contador ,
                contaContabil : contaContabil,
                valorLancamento : valorLancamento , 
                tipoLancamento : tipoLancamento , 
                periodo : periodo,
                infoComplementar  : []
              ] 
            }

            // conta corrente 1 - poder e orgao
            if (contaCorrente == "1-Poder ou órgão"){
                // geração do log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; csvLog.escrever(",,,,,,,,,,,,") ; csvLog.novaLinha() ; // finaliza log                 
                if(tipoArq == "XML"){ // escreve no xml 
                    arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(PO) , contaCorrente: "PO"]) //Poder e Órgão - PO
                }else{ // escreve no csv
                    param[0].infoComplementar << [contaCorrente : "PO" , valor : String.valueOf(PO)]
                    arq = utilitarios.escreveLancamentoCsv(param); 
                }
            }

            //conta corrente 2
            if (contaCorrente == "2-Atributos do Superávit Financeiro"){    
              if(tipoArq == "XML"){
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(PO) , contaCorrente: "PO"]) //Poder e Órgão - PO
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(FP) , contaCorrente: "FP"]) // conta corrente
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FP != nulo && FP != ""){csvLog.escrever(String.valueOf(FP)) ; csvLog.escrever("FP") ;}; csvLog.escrever(",,,,,,,,") ; csvLog.novaLinha() ; // finaliza log 
                
              }else{
                param[0].infoComplementar << [contaCorrente : "PO" , valor : String.valueOf(PO)]
                if (FP != nulo && FP != ""){
                	param[0].infoComplementar << [contaCorrente : "FP" , valor : String.valueOf(FP)]
                }
                arq = utilitarios.escreveLancamentoCsv(param);
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FP != nulo && FP != ""){csvLog.escrever(String.valueOf(FP)) ; csvLog.escrever("FP") ;}; csvLog.escrever(",,,,,,,,") ; csvLog.novaLinha() ; // finaliza log 
              }
            }
            
            //Conta Corrente 4
            if (contaCorrente == "4-Financeiro por fonte"){ 
                // if(fonteContaCorrente.conta.id == 5200635){
                //     imprimir ">> (Entrando no if do conta corrente 4-Financeiro por fonte) - ${fonteContaCorrente.conta.mascara} - Contas Correntes : ${contCorr}"
                // }  
              if(tipoArq == "XML"){ 
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(PO) , contaCorrente: "PO"])//Poder e Órgão - PO
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(FP) , contaCorrente: "FP"])// conta corrente 1 
                if(String.valueOf(FP) == '1'){
                	arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(FR) , contaCorrente: "FR"])// conta corrente 2
                }
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FP != nulo && FP != ""){csvLog.escrever(String.valueOf(FP)) ; csvLog.escrever("FP") ;}; if(String.valueOf(FP) == '1' && FR != nulo && FR != ""){csvLog.escrever(String.valueOf(FR)) ; csvLog.escrever("FR") ;}; csvLog.escrever(",,,,,,") ; csvLog.novaLinha() ; // finaliza log 
              }else{
                param[0].infoComplementar << [contaCorrente : "PO" , valor : String.valueOf(PO)]
                if (FP != nulo && FP != ""){
                	param[0].infoComplementar << [contaCorrente : "FP" , valor : String.valueOf(FP)]
                }
                if(String.valueOf(FP) == '1' && FR != nulo && FR != ""){
                  param[0].infoComplementar << [contaCorrente : "FR" , valor : String.valueOf(FR)]
                }
                arq = utilitarios.escreveLancamentoCsv(param); 
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FP != nulo && FP != ""){csvLog.escrever(String.valueOf(FP)) ; csvLog.escrever("FP") ;}; if(String.valueOf(FP) == '1' && FR != nulo && FR != ""){csvLog.escrever(String.valueOf(FR)) ; csvLog.escrever("FR") ;}; csvLog.escrever(",,,,,,") ; csvLog.novaLinha() ; //finaliza log 
              }
            }
            
            //Conta Corrente 5
            if (contaCorrente == "5-Fonte de recursos"){  
              if(tipoArq == "XML"){   
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(PO) , contaCorrente: "PO"])//Poder e Órgão - PO                
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(FR) , contaCorrente: "FR"])// conta corrente 1
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FR != nulo && FR != ""){csvLog.escrever(String.valueOf(FR)) ; csvLog.escrever("FR") ;}; csvLog.escrever(",,,,,,,,") ; csvLog.novaLinha() ; // finaliza log 
              }else{
                param[0].infoComplementar << [contaCorrente : "PO" , valor : String.valueOf(PO)]
                if (FR != nulo && FR != ""){
                	param[0].infoComplementar << [contaCorrente : "FR" , valor : String.valueOf(FR)]
                }
                arq = utilitarios.escreveLancamentoCsv(param); 
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FR != nulo && FR != ""){csvLog.escrever(String.valueOf(FR)) ; csvLog.escrever("FR") ;}; csvLog.escrever(",,,,,,,,") ; csvLog.novaLinha() ; // finaliza log 
              }
            }
            
            //Conta Corrente 6
            if (contaCorrente == "6-Célula da Receita"){    
              if(tipoArq == "XML"){   
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(PO) , contaCorrente: "PO"])//Poder e Órgão - PO
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(FR) , contaCorrente: "FR"])// conta corrente 1
                if (CF != nulo && CF != ""){
                	arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(CF) , contaCorrente: "CF"])// conta corrente 2
                }
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(NR) , contaCorrente: "NR"])// conta corrente 3
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FR != nulo && FR != ""){csvLog.escrever(String.valueOf(FR)) ; csvLog.escrever("FR") ;}; if (CF != nulo && CF != ""){csvLog.escrever(String.valueOf(CF)) ; csvLog.escrever("CF") ;}; if (NR != nulo && NR != ""){csvLog.escrever(String.valueOf(NR)) ; csvLog.escrever("NR") ;}; csvLog.escrever(",,,,") ; csvLog.novaLinha() ; // finaliza log 
              }else{
                param[0].infoComplementar << [contaCorrente : "PO" , valor : String.valueOf(PO)]
                if (FR != nulo && FR != ""){
                	param[0].infoComplementar << [contaCorrente : "FR" , valor : String.valueOf(FR)]
                }
                if (CF != nulo && CF != ""){
                	param[0].infoComplementar << [contaCorrente : "CF" , valor : String.valueOf(CF)]
                }
                if (NR != nulo && NR != ""){
                	param[0].infoComplementar << [contaCorrente : "NR" , valor : String.valueOf(NR)]
                }
                arq = utilitarios.escreveLancamentoCsv(param); 
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FR != nulo && FR != ""){csvLog.escrever(String.valueOf(FR)) ; csvLog.escrever("FR") ;}; if (CF != nulo && CF != ""){ csvLog.escrever(String.valueOf(CF)) ; csvLog.escrever("CF") ;}; if (NR != nulo && NR != ""){csvLog.escrever(String.valueOf(NR)) ; csvLog.escrever("NR") ;}; csvLog.escrever(",,,,") ; csvLog.novaLinha() ; // finaliza log 
              }
            }
            
            //Conta Corrente 7
            if (contaCorrente == "7-Célula da Despesa"){    
              if(tipoArq == "XML"){   
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(PO) , contaCorrente: "PO"])//Poder e Órgão - PO
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(FS) , contaCorrente: "FS"])// conta corrente 1
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(FR) , contaCorrente: "FR"])// conta corrente 2                
                if (CF != nulo && CF != ""){                  
                	arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(CF) , contaCorrente: "CF"])// conta corrente 3
                }
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(ND) , contaCorrente: "ND"])// conta corrente 4
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FS != nulo && FS != ""){csvLog.escrever(String.valueOf(FS)) ; csvLog.escrever("FS") ;}; if (FR != nulo && FR != ""){csvLog.escrever(String.valueOf(FR)) ; csvLog.escrever("FR") ;}; if (CF != nulo && CF != ""){csvLog.escrever(String.valueOf(CF)) ; csvLog.escrever("CF") ;}; if (ND != nulo && ND != ""){csvLog.escrever(String.valueOf(ND)) ; csvLog.escrever("ND") ;}; csvLog.novaLinha() ; // finaliza log 
              }else{
                param[0].infoComplementar << [contaCorrente : "PO" , valor : String.valueOf(PO)]
                if (FS != nulo && FS != ""){
                	param[0].infoComplementar << [contaCorrente : "FS" , valor : String.valueOf(FS)]
                }
                if (FR != nulo && FR != ""){
                	param[0].infoComplementar << [contaCorrente : "FR" , valor : String.valueOf(FR)]
                }
                if (CF != nulo && CF != ""){
                	param[0].infoComplementar << [contaCorrente : "CF" , valor : String.valueOf(CF)]
                }
                if (ND != nulo && ND != ""){
                	param[0].infoComplementar << [contaCorrente : "ND" , valor : String.valueOf(ND)]
                }
                arq = utilitarios.escreveLancamentoCsv(param);  
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FS != nulo && FS != ""){csvLog.escrever(String.valueOf(FS)) ; csvLog.escrever("FS") ;}; if (FR != nulo && FR != ""){csvLog.escrever(String.valueOf(FR)) ; csvLog.escrever("FR") ;}; if (CF != nulo && CF != ""){ csvLog.escrever(String.valueOf(CF)) ; csvLog.escrever("CF") ;}; if (ND != nulo && ND != ""){csvLog.escrever(String.valueOf(ND)) ; csvLog.escrever("ND") ;}; csvLog.novaLinha() ; // finaliza log 
              }
            }     
            
            //Conta Corrente 8
            if (contaCorrente == "8-Financeiro por fonte mais dívida consolidada"){               
              if(tipoArq == "XML"){  
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(PO) , contaCorrente: "PO"])//Poder e Órgão - PO
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(FP) , contaCorrente: "FP"])// conta corrente 1
                if(DC == 1){
                  arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(DC) , contaCorrente: "DC"])// conta corrente 2
                }
                if(String.valueOf(FP) == '1'){
                	arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(FR) , contaCorrente: "FR"])// conta corrente 3
                }
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FP != nulo && FP != ""){csvLog.escrever(String.valueOf(FP)) ; csvLog.escrever("FP") ;}; if(DC == 1){csvLog.escrever(String.valueOf(DC)) ; csvLog.escrever("DC") ;}; if(String.valueOf(FP) == '1' && FR != nulo && FR != ""){csvLog.escrever(String.valueOf(FR)) ; csvLog.escrever("FR") ;}; csvLog.escrever(",,,,") ; csvLog.novaLinha() ; // finaliza log 
              }else{
                param[0].infoComplementar << [contaCorrente : "PO" , valor : String.valueOf(PO)]
                if (FP != nulo && FP != ""){
                	param[0].infoComplementar << [contaCorrente : "FP" , valor : String.valueOf(FP)]
                }
                if(DC == 1){
                  param[0].infoComplementar << [contaCorrente : "DC" , valor : String.valueOf(DC)]
                }
                if(String.valueOf(FP) == '1' && FR != nulo && FR != ""){
                	param[0].infoComplementar << [contaCorrente : "FR" , valor : String.valueOf(FR)]
                }
                arq = utilitarios.escreveLancamentoCsv(param);   
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FP != nulo && FP != ""){csvLog.escrever(String.valueOf(FP)) ; csvLog.escrever("FP") ;}; if(DC == 1){csvLog.escrever(String.valueOf(DC)) ; csvLog.escrever("DC") ;}; if(String.valueOf(FP) == '1' && FR != nulo && FR != ""){csvLog.escrever(String.valueOf(FR)) ; csvLog.escrever("FR") ;}; csvLog.escrever(",,,,") ; csvLog.novaLinha() ; // finaliza log 
              }
            }
            
            //Conta Corrente 9
            if (contaCorrente == "9-Restos a Pagar"){    
              if(tipoArq == "XML"){   
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(PO) , contaCorrente: "PO"])//Poder e Órgão - PO
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(FS) , contaCorrente: "FS"])// conta corrente 1
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(FR) , contaCorrente: "FR"])// conta corrente 2
                if (CF != nulo && CF != ""){
                	arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(CF) , contaCorrente: "CF"])// conta corrente 3
                }
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(ND) , contaCorrente: "ND"])// conta corrente 4
                arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(AI) , contaCorrente: "AI"])// conta corrente 5
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FS != nulo && FS != ""){csvLog.escrever(String.valueOf(FS)) ; csvLog.escrever("FS") ;}; if (FR != nulo && FR != ""){csvLog.escrever(String.valueOf(FR)) ; csvLog.escrever("FR") ;}; if (CF != nulo && CF != ""){csvLog.escrever(String.valueOf(CF)) ; csvLog.escrever("CF") ;}; if (ND != nulo && ND != ""){csvLog.escrever(String.valueOf(ND)) ; csvLog.escrever("ND") ;}; if (AI != nulo && AI != ""){csvLog.escrever(String.valueOf(AI)) ; csvLog.escrever("AI")  ;}; csvLog.novaLinha() ; // finaliza log 
              }else{
                param[0].infoComplementar << [contaCorrente : "PO" , valor : String.valueOf(PO)]
                if (FS != nulo && FS != ""){
                	param[0].infoComplementar << [contaCorrente : "FS" , valor : String.valueOf(FS)]
                }
                if (FR != nulo && FR != ""){
                	param[0].infoComplementar << [contaCorrente : "FR" , valor : String.valueOf(FR)]
                }
                if (CF != nulo && CF != ""){
                	param[0].infoComplementar << [contaCorrente : "CF" , valor : String.valueOf(CF)]
                }
                if (ND != nulo && ND != ""){
                	param[0].infoComplementar << [contaCorrente : "ND" , valor : String.valueOf(ND)]
                }
                if (AI != nulo && AI != ""){
                	param[0].infoComplementar << [contaCorrente : "AI" , valor : String.valueOf(AI)]
                }
                arq = utilitarios.escreveLancamentoCsv(param);   
                // gera log
                csvLog.escrever(contaCorrente) ;  csvLog.escrever(String.valueOf(PO)) ; csvLog.escrever("PO") ; if (FS != nulo && FS != ""){csvLog.escrever(String.valueOf(FS)) ; csvLog.escrever("FS") ;}; if (FR != nulo && FR != ""){csvLog.escrever(String.valueOf(FR)) ; csvLog.escrever("FR") ;}; if (CF != nulo && CF != ""){ csvLog.escrever(String.valueOf(CF)) ; csvLog.escrever("CF") ;}; if (ND != nulo && ND != ""){csvLog.escrever(String.valueOf(ND)) ; csvLog.escrever("ND") ;}; if (AI != nulo && AI != ""){csvLog.escrever(String.valueOf(AI)) ; csvLog.escrever("AI")  ;}; csvLog.novaLinha() ; // finaliza log 
              }
            }   
            if(tipoArq == "XML"){
              arq = utilitarios.finalizaTagLancamentoXml([valorLancamento : valorLancamento , tipoLancamento : tipoLancamento, periodo : periodo ,xml : arq])
            }
          }
        }
      }
    }
  }
}

// TODO : consolidação da entidade não betha.
// TODO1 : verificar com o Rokson a questão de mais de uma entidade fora do cloud... verificar consorcios como vamos fazer geramos as informações gerais...

// consolida dados 
if(arquivo != nulo){
  arquivoConteudo = utilitarios.lerArquivoParametro(arquivo) // função que lê o arquivo e retorna um array 
  for(arqCont in arquivoConteudo){
    if(tipoArq == "XML"){
      arq = utilitarios.escreveXmlTagLancamento([contador : arqCont.contador , contaContabil : arqCont.conta , xml : arq]) // lancamento
      for( info in arqCont.infoComplementar) { // percorre os dados de lancamento
        arq = utilitarios.escreveXmlContaCorrente([xml : arq , valor : String.valueOf(info.info) , contaCorrente: info.tipo]) // conta corrente      
      }
      arq = utilitarios.finalizaTagLancamentoXml([valorLancamento : Numeros.numero(arqCont.valor) , tipoLancamento : arqCont.tipoLancamento, periodo : arqCont.identificacao ,xml : arq]) //finaliza
    }else{
      arq = utilitarios.consolidaCsv([dados : arqCont , csv : arq]);
    }
  }
}

//TODO : antes de finalizar o XML temos que consolidar as informações... ler o arquivo do argumento e depois 
if(tipoArq == "XML"){// finaliza arquivo xml 
  arq = utilitarios.finalizaXML(arq)
}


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
    Entidade:   [nome: 'Entidade', valor: listEntid[0].id],
    Ano:      [nome: 'Exercício', valor: exercicio],
    Mes:      [nome: 'Mês', valor: mes],
    Assunto:      [nome: 'Assunto', valor: "Matriz de Saldos Contábeis"]
  ]
  
  logHtml.insereLogHtml(listEntid[0].id, 'Validações da Matriz de Saldos Contábeis', listaValidacoes);
  logHtml.montaLogHtml('Validações da Matriz de Saldos Contábeis',parametrosHTML)
  logHtml.salvarHtml(nomeArq)
}

Resultado.arquivo(csvLog)
Resultado.arquivo(arq)

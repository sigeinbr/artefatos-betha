ultimoDia = { param ->
  if(param.mes == 12){
    dataFim = Datas.data(param.exercicio,param.mes,31);
  }else{
    dataFim = (Datas.data(param.exercicio,(param.mes + 1),1) - 1.dia)
  }
  return dataFim
}

relatorioValidacoes = []

// verifica se existe o componente do De x Para estadual
getDexPara = {
  tentar{
    relacionamentoContas = importar "betha.contabil.msc.relacionado.contas.estadual2022";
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
utilitarios = importar "betha.contabil.msc.utilitarios2022";
validacoes = importar "betha.contabil.msc.validacoes2022";

// Parâmetros Gerais
exercicio = parametros.exercicio.valor
mes = Integer.valueOf(parametros.mes.selecionado.valor)
isEncerramento = ((mes == 13) ? true : false)
ident = parametros.ident.valor
tipoArq = parametros.extensao.selecionado.valor
descarteEntid = parametros.descarteEntid?.selecionados?.valor?:nulo
arquivo = parametros.arq?.valor?:nulo

// Busca todas as entidades
listEntid = ""
listEntid = utilitarios.dadosEntidades(descarteEntid) // função com dados das entidades
dataIni = Datas.data(exercicio,mes,1).formatar('yyyy-MM-dd')
dataFin = utilitarios.ultimoDia([exercicio: exercicio, mes: mes])
dataFinValidacao = ultimoDia([exercicio: exercicio, mes: mes])
mesAno = (isEncerramento == true) ? "$exercicio-13" : dataFin.esquerda(7)
encerramento = (isEncerramento == true ) ? importar ("betha.contabil.msc.encerramento2022") : null // componente da matriz de encerramento..
contador = 0
tipoLancamento = ""
periodo = ""
relacionamentoContas = getDexPara() // verifica se existe o componente
planoSTN = validacoes.getPlanoContasSTN()
linkContabil = "https://contabil.cloud.betha.com.br/#/entidades/"
hiperlinkSTN = "<a href='https://sisweb.tesouro.gov.br/apex/f?p=2501:9::::9:P9_ID_PUBLICACAO_ANEXO:15200' target='#blank'>PCASP da MSC</a>"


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


for(entidades in listEntid){ //? nova validação do encerramento do periodo 
  idPlanoContas = utilitarios.planoContas([exercicio: exercicio, entidade: entidades.id])
  base64Token = utilitarios.getTokenContabil(entidades.id)
  linkEntidade = linkContabil.concat(base64Token).concat("/escrituracao/periodos")

  fonteRegistroContabil = Dados.contabilidade.v1.registroContabil.busca(
    campos: "id, identificacao, tipo, data, valor",
    criterio : "data >= ${dataIni} and data <= ${dataFin}",
    parametros:["exercicio":exercicio,"entidadeId":entidades.id,"configuracaoPlanoContasId":idPlanoContas])
  for(reg in fonteRegistroContabil){
    def fonteEncerramentoPeriodo = Dados.contabilidade.v1.encerramentoPeriodo.busca(
      criterio: "data >= ${dataFin} and status = 'PERIODO_ENCERRADO' and exercicio.ano = ${exercicio} and entidade.id = ${entidades.id}",
      campos: "data, id, exercicio(ano), entidade(id), status"
    ).collect{it}
    if(fonteEncerramentoPeriodo.size() == 0){
      relatorioValidacoes << [
        entidade: entidades.nome,
        tipo: "ENCERRAMENTO_PERIODO",
        msg: "E",
        validacao: "O período contábil da entidade deve estar encerrado (pelo menos) até ${dataFinValidacao.format('dd/MM/yyyy')}.",
        resolucao: "Vá até a opção Escriturando > Períodos > Encerrar período e encerre o período da entidade até ${dataFinValidacao.format('dd/MM/yyyy')}.",
        link: linkEntidade
      ]
    }
    break
  }
}


if(relatorioValidacoes.size() == 0){
  if(isEncerramento) {
    imprimir "Geração Encerramento"

    paramEncerramento = [
      listEntid: listEntid,
      exercicio: exercicio,
      mes: 12,
      dataIni: "$exercicio-01-01",
      dataFin: "$exercicio-12-31",
      tipoArq: tipoArq,
      linkContabil: linkContabil,
      csvLog: csvLog,
      arq: arq,
      relacionamentoContas: relacionamentoContas,
      utilitarios: utilitarios,
      validacoes: validacoes,
      relatorioValidacoes: relatorioValidacoes,
      hiperlinkSTN: hiperlinkSTN
    ]

    encerramento.geraMSCEncerramento(paramEncerramento)

  }else{

    imprimir "Geração Mensal - Agregada"

    // percorre as entidades para gerar os dados de cada uma
    for(entidades in listEntid) {
      idPlanoContas = utilitarios.planoContas([exercicio: exercicio, entidade: entidades.id])
      base64Token = utilitarios.getTokenContabil(entidades.id)
      linkPlanoContas = linkContabil.concat(base64Token).concat("/escrituracao/planos-contas/$idPlanoContas")

      newMapContas = utilitarios.getAccountSTN(idPlanoContas)

      // parametros balancete
      parametrosLancamento = [
        exercicio: exercicio,
        entidadeId: entidades.id,
        configuracaoPlanoContasId: idPlanoContas, // pega o plano de contas
        dataInicial: dataIni,
        dataFinal: dataFin
      ]

      // CONTAS QUE NÃO POSSUEM O CONTA CORRENTE DO SICONFI NO CLOUD*/
      camposDinamicos = "conta(id,mascara,mascaraReduzidaFormatada,tipo),contasSuperiores, saldoAnterior, totalDebito, totalCredito, saldoAtual"
      criterioDinamicos = "conta.tipo = 'A' and identificacao.tipo != 'E' and "
      // criterio de contas para pegar as contas analiticas e com inicio nas mascaras abaixo, regras de negócio ver com o rokson:
      // as contas abaixo não tem conta corrente do siconfi no sistema contábil, porem para o siconfi tem que enviar dados dessas contas.(PO que é gerado fixo no script).

      criterioDinamicos += "(conta.mascara like '23*' or conta.mascara like '3*' or conta.mascara like '4*' or "
      criterioDinamicos += "conta.mascara like '51*' or conta.mascara like'5223*' or conta.mascara like '5229*' or "
      criterioDinamicos += "conta.mascara like '61*' or conta.mascara like '6229*'or conta.mascara like '71*' or "
      criterioDinamicos += "conta.mascara like '722*' or conta.mascara like '723*' or conta.mascara like '724*' or "
      criterioDinamicos += "conta.mascara like '729*' or conta.mascara like '73*' or conta.mascara like '74*' or "
      criterioDinamicos += "conta.mascara like '752*' or conta.mascara like '78*' or conta.mascara like '79*' or "
      criterioDinamicos += "conta.mascara like '81*' or conta.mascara like '822*' or conta.mascara like '823*' or "
      criterioDinamicos += "conta.mascara like '824*' or conta.mascara like '83*' or conta.mascara like '84*' or "
      criterioDinamicos += "conta.mascara like '852*' or conta.mascara like '88*' or conta.mascara like '89*' or "
      criterioDinamicos += "conta.mascara like '76*' or conta.mascara like '86*' or "
      criterioDinamicos += "(conta.mascara like '721*' and conta.mascara not like '7212*' and conta.mascara not like '7213*' and conta.mascara not like '7219*'))"

      BalanceteDinamico = Dados.contabilidade.v1.balanceteDinamico.busca(campos: camposDinamicos,
                                                                         criterio: criterioDinamicos,
                                                                         parametros: parametrosLancamento);
      // Inicio da leitura da fonte
      if(entidades.UF != "BA"){ // para BA vamos pegar direto do componente
        for(balanceteD in BalanceteDinamico){

          saldoInicialCC1 = 0
          valorDebitoCC1 = 0
          valorCreditoCC1 = 0
          saldoFinalCC1 = 0
          valorLancamentoCC1 = 0

          saldoInicialCC1 = balanceteD.saldoAnterior
          valorDebitoCC1 = balanceteD.totalDebito
          valorCreditoCC1 = balanceteD.totalCredito
          saldoFinalCC1 = balanceteD.saldoAtual
          dadosContas = [mascara: balanceteD.conta.mascara, descricao: balanceteD.conta.descricao ]

          contaContabilCC1 = null
          chave = [idConta: balanceteD.conta.id]

          if(newMapContas[chave]){ // primeira camada de validação de contas
            contaContabilCC1 = newMapContas[chave]?.mascaraSTN?:null // aplica o dado adicional
            if(planoSTN.find{aux -> aux == contaContabilCC1} == null){
              relatorioValidacoes << [
                entidade: entidades.nome,
                tipo: "RELACIONAMENTO_CONTAS",
                msg: "E",
                validacao: "A conta contábil $dadosContas.mascara - $dadosContas.descricao deve possuir o campo 'Conta STN' preenchido com uma conta de último nível do $hiperlinkSTN",
                resolucao: "Acesso o cadastro de conta contábil, vá a guia campos adicionais, e verique o conteúdo do campo 'Conta STN'",
                link: linkPlanoContas
              ]
            }
          }
          if(relacionamentoContas){ // verifica se o componente existe
            if(!contaContabilCC1){ // aplica o de x para
              contaContabilCC1 = relacionamentoContas.DexPara(balanceteD.conta.mascara)
            }
          }
          if(!contaContabilCC1){ // aplica a conta pai
            contaContabilCC1 = planoSTN.find{aux -> aux == balanceteD.conta.mascara.esquerda(9)}
            if(contaContabilCC1 == null){
              contaContabilCC1 = utilitarios.getContaPai([contasSuperiores: balanceteD.contasSuperiores, planoSTN: planoSTN])
            }
          }
          if(!contaContabilCC1){ // pega os 9 digitos
            contaContabilCC1 = balanceteD.conta.mascara.esquerda(9)
            relatorioValidacoes << [
              entidade: entidades.nome,
              tipo: "RELACIONAMENTO_CONTAS",
              msg: "E",
              validacao: "A conta contábil $dadosContas.mascara - $dadosContas.descricao deve possuir o campo 'Conta STN' preenchido com uma conta de último nível do $hiperlinkSTN",
              resolucao: "Acesso o cadastro de conta contábil, vá a guia campos adicionais, e verique o conteúdo do campo 'Conta STN', ou contete seu canal de atendimento.",
              link: linkPlanoContas
            ]
          }

          tipoLancamento = ""

          // contaContabilCC1 = contaSTN(balanceteD.conta.id) // chama a função de de x para e retorna a mascara da conta
          chave = [idConta: balanceteD.conta.id]
          contaContabilCC1 = newMapContas[chave]?.mascaraSTN?:contaContabilCC1

          // TODO: Não gerar tag's para valores zerados.. as tag abaixo representam o saldo inical da conta, total debitos e creditos e o saldo atual...
          percorrer(ate:4) {
            contador = contador + 1
            if(indice == 1){
              periodo = "beginning_balance" // saldo inicial
              if(saldoInicialCC1 < 0){
                tipoLancamento = "C"
                valorLancamentoCC1 = saldoInicialCC1 * -1
              }
              if(saldoInicialCC1 > 0){
                tipoLancamento = "D"
                valorLancamentoCC1 = saldoInicialCC1
              }
            }else{
              if(indice == 2){
                valorLancamentoCC1 = valorDebitoCC1
                tipoLancamento = "D"
                periodo = "period_change" // valor credito ou debito do periodo
              }else{
                if(indice == 3){
                  valorLancamentoCC1 = valorCreditoCC1
                  tipoLancamento = "C"
                  periodo = "period_change" // valor credito ou debito do periodo
                }else{
                  if(indice == 4){
                    periodo = "ending_balance" // saldo atual 
                    if(saldoFinalCC1 < 0){
                      tipoLancamento = "C"
                      valorLancamentoCC1 = saldoFinalCC1 * -1
                    }
                    if(saldoFinalCC1 >= 0){
                      tipoLancamento = "D"
                      valorLancamentoCC1 = saldoFinalCC1
                    }
                  }
                }
              }
            }


            // geração do arquivo
            if(valorLancamentoCC1 != 0) {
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
                  contador: contador,
                  contaContabil: contaContabilCC1,
                  valor: valorLancamentoCC1,
                  tipoLancamento: tipoLancamento,
                  periodo: periodo,
                  PO: entidades.PO,
                  xml: arq
                ])
              }else{ // escreve no csv
                param = []
                param << [
                  csv: arq,
                  contador: contador,
                  contaContabil: contaContabilCC1,
                  valorLancamento: valorLancamentoCC1,
                  tipoLancamento: tipoLancamento,
                  periodo: periodo,
                  infoComplementar: []
                ]
                param[0].infoComplementar << [contaCorrente: "PO", valor: String.valueOf(entidades.PO)]
                arq = utilitarios.escreveLancamentoCsv(param);
              }
            }
          }
        }
      }

      // BALANCETE DINAMICO CONTA CORRENTE
      campoFonte = "conta(id,mascara,mascaraFormatada,mascaraReduzida,mascaraReduzidaFormatada,descricao,tipo,nivel),saldoAnterior,saldoAtual,totalDebito,totalCredito,contasCorrentes,contasSuperiores"
      criterioFonte = "lote = 'SICONFI'"
      if(mes == 12) {
        criterioFonte += " and (identificacao.tipo in ('D','A','I') or (identificacao.tipo = 'E' and historico = 'Encerramento de exercício: inscrição de restos a pagar do exercício - Parte 1.'))"
      }else{
        criterioFonte += " and identificacao.tipo != 'E'"
      }

      fonteBalancedeDinamicoContaCorrente = Dados.contabilidade.v1.balanceteDinamicoContaCorrente.busca(campos:campoFonte,
                                                                                                        criterio:criterioFonte, 
                                                                                                        ordenacao: "conta.id asc",
                                                                                                        parametros: parametrosLancamento)
      // monta o relatório para contas correntes
      for(fonteContaCorrente in fonteBalancedeDinamicoContaCorrente) {

        dadosContas = [mascara: fonteContaCorrente.conta.mascara, descricao: fonteContaCorrente.conta.descricao ]
        valorLancamento = 0
        saldoFinal = 0
        valorDebito = 0
        valorCredito = 0
        saldoFinal = 0
        saldoInicial = 0

        // Variavel que recebe o Conta Corrente zerado
        CC = utilitarios.newObjContaCorrente();


        // contaContabil = newMapContas[chave].mascaraSTN // TODO: Implementação do novo metodo de pegar as contas... 
        chave = [idConta: fonteContaCorrente.conta.id]
        contaContabil = null
        if(newMapContas[chave]){ // primeira camada de validação de contas
          contaContabil = newMapContas[chave]?.mascaraSTN?:null // aplica o dado adicional
          if(planoSTN.find{aux -> aux == contaContabil} == null){
            relatorioValidacoes << [ 
              entidade: entidades.nome,
              tipo: "RELACIONAMENTO_CONTAS",
              msg: "E",
              validacao: "A conta contábil $dadosContas.mascara - $dadosContas.descricao deve possuir o campo 'Conta STN' preenchido com uma conta de último nível do $hiperlinkSTN",
              resolucao: "Acesso o cadastro de conta contábil, vá a guia campos adicionais, e verique o conteúdo do campo 'Conta STN'",
              link: linkPlanoContas
            ]
          }
        }


        if(relacionamentoContas){ // verifica se o componente existe
          if(!contaContabil){ // aplica o de x para 
            contaContabil = relacionamentoContas.DexPara(fonteContaCorrente.conta.mascara)
          }
        }
        if(!contaContabil){ // aplica a conta pai
          contaContabil = planoSTN.find{aux -> aux == fonteContaCorrente.conta.mascara.esquerda(9)}
          if(contaContabil == null){
            contaContabil = utilitarios.getContaPai([contasSuperiores: fonteContaCorrente.contasSuperiores, planoSTN: planoSTN])
          }
        }
        if(!contaContabil){ // pega os 9 digitos
          contaContabil = fonteContaCorrente.conta.mascara.esquerda(9)
          relatorioValidacoes << [
            entidade: entidades.nome,
            tipo: "RELACIONAMENTO_CONTAS",
            msg: "E",
            validacao: "A conta contábil $dadosContas.mascara - $dadosContas.descricao deve possuir o campo 'Conta STN' preenchido com uma conta de último nível do $hiperlinkSTN",
            resolucao: "Acesso o cadastro de conta contábil, vá a guia campos adicionais, e verique o conteúdo do campo 'Conta STN', ou contete seu canal de atendimento.",
            link: linkPlanoContas
          ]
        }

        contaCorrente = ""
        for(contCorr in fonteContaCorrente.contasCorrentes){

          // começa zerando para depois alimentar
          valorLancamento = 0
          valorDebito = 0
          valorCredito = 0
          saldoFinal = 0
          saldoInicial = 0

          contaCorrente = contCorr.contaCorrente.descricao // pega o conta corrente que estamos usando no momento

          // busca o conteúdo do componente do Conta Corrente
          conteudoConponenteCC = utilitarios.getConteudoConponenteContaCorrente(contCorr.contaCorrente)

          // Atualiza o Objeto do conta corrente para geração
          CC.put('PO', (entidades.UF == "BA" ? conteudoConponenteCC.PO : entidades.PO));
          CC.put('FP', conteudoConponenteCC.FP);
          CC.put('FR', conteudoConponenteCC.FR);
          CC.put('NR', conteudoConponenteCC.NR);
          CC.put('ND', conteudoConponenteCC.ND);
          CC.put('AI', conteudoConponenteCC.AI);
          CC.put('FS', conteudoConponenteCC.FS);
          CC.put('DC', conteudoConponenteCC.DC);
          CC.put('CF', conteudoConponenteCC.CF);
          CC.put('CO', conteudoConponenteCC.CO);


          saldoInicial = contCorr.saldoAnterior
          saldoFinal = contCorr.saldoAtual
          valorDebito = contCorr.totalDebito
          valorCredito = contCorr.totalCredito


          // TODO: Saldo inicial não está sendo calculado 100%, por isso trocar de fonte também...
          percorrer(ate:4) {
            contador = contador + 1
            if(indice == 1){
              periodo = "beginning_balance"
              if(saldoInicial < 0){
                tipoLancamento = "C"
                valorLancamento = saldoInicial.abs()
              }
              if(saldoInicial > 0){
                tipoLancamento = "D"
                valorLancamento = saldoInicial
              }
            }else{
              if(indice == 2){
                valorLancamento = valorDebito
                tipoLancamento = "D"
                periodo = "period_change"
              }else{
                if(indice == 3){
                  valorLancamento = valorCredito
                  tipoLancamento = "C"
                  periodo = "period_change"
                }else{
                  if(indice == 4){
                    periodo = "ending_balance"
                    if(saldoFinal < 0){
                      tipoLancamento = "C"
                      valorLancamento = saldoFinal.abs()
                    }
                    if(saldoFinal >= 0){
                      tipoLancamento = "D"
                      valorLancamento = saldoFinal
                    }
                  }
                }
              }
            }

            if(valorLancamento != 0) {

              // geração do log
              csvLog.escrever(entidades.nome) // nome entidade
              csvLog.escrever(dadosContas.mascara) // conta contabil
              csvLog.escrever(contaContabil) // conta STN
              csvLog.escrever(String.valueOf(valorLancamento)) // valor
              csvLog.escrever(tipoLancamento) // tipo lancamento
              csvLog.escrever(periodo) // tipo periodo

              // gerando aquivo 
              if(tipoArq == "XML"){
                arq = utilitarios.escreveXmlTagLancamento([contador: contador, contaContabil: contaContabil, xml: arq])
              }else{
                param = []
                param << [
                  csv: arq,
                  contador: contador,
                  contaContabil: contaContabil,
                  valorLancamento: valorLancamento,
                  tipoLancamento: tipoLancamento,
                  periodo: periodo,
                  infoComplementar: []
                ] 
              }

              // conta corrente 1 - poder e orgao
              if(contaCorrente == "1-Poder ou órgão") {
                if(tipoArq == "XML"){ // escreve no xml
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.PO), contaCorrente: "PO"]) // Poder e Órgão - PO
                }else{ // escreve no csv
                  param[0].infoComplementar << [contaCorrente: "PO", valor: String.valueOf(CC.PO)]
                  arq = utilitarios.escreveLancamentoCsv(param);
                }
                // geração do log
                csvLog.escrever(contaCorrente);
                csvLog.escrever(String.valueOf(CC.PO));
                csvLog.escrever("PO");
                csvLog.escrever(",,,,,,,,,,");
                csvLog.novaLinha(); // finaliza log
              }

              // conta corrente 2
              if(contaCorrente == "2-Atributos do Superávit Financeiro") {
                if(tipoArq == "XML"){
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.PO), contaCorrente: "PO"]) // Poder e Órgão - PO
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.FP), contaCorrente: "FP"]) // conta corrente
                }else{
                  param[0].infoComplementar << [contaCorrente: "PO", valor: String.valueOf(CC.PO)]
                  if(CC.FP != nulo && CC.FP != ""){
                    param[0].infoComplementar << [contaCorrente: "FP", valor: String.valueOf(CC.FP)]
                  }
                  arq = utilitarios.escreveLancamentoCsv(param);
                }
                // gera log
                csvLog.escrever(contaCorrente);
                csvLog.escrever(String.valueOf(CC.PO));
                csvLog.escrever("PO");
                if(CC.FP != nulo && CC.FP != ""){csvLog.escrever(String.valueOf(CC.FP)); csvLog.escrever("FP");};
                csvLog.escrever(",,,,,,,,");
                csvLog.novaLinha(); // finaliza log
              }

              // Conta Corrente 4
              if(contaCorrente == "4-Financeiro por fonte") {
                if(tipoArq == "XML"){
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.PO), contaCorrente: "PO"]) // Poder e Órgão - PO
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.FP), contaCorrente: "FP"]) // conta corrente 1 
                  if(String.valueOf(CC.FP) == '1'){
                    arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.FR), contaCorrente: "FR"]) // conta corrente 2
                  }
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.CO), contaCorrente: "CO"]) // conta corrente 3
                }else{
                  param[0].infoComplementar << [contaCorrente: "PO", valor: String.valueOf(CC.PO)]
                  if(CC.FP != nulo && CC.FP != ""){
                    param[0].infoComplementar << [contaCorrente: "FP", valor: String.valueOf(CC.FP)]
                  }
                  if(String.valueOf(CC.FP) == '1' && CC.FR != nulo && CC.FR != ""){
                    param[0].infoComplementar << [contaCorrente: "FR", valor: String.valueOf(CC.FR)]
                  }
                  if(CC.CO != nulo && CC.CO != ""){
                    param[0].infoComplementar << [contaCorrente: "CO", valor: String.valueOf(CC.CO)]
                  }
                  arq = utilitarios.escreveLancamentoCsv(param);
                }
                // gera log
                csvLog.escrever(contaCorrente);
                csvLog.escrever(String.valueOf(CC.PO));
                csvLog.escrever("PO");
                if(CC.FP != nulo && CC.FP != ""){csvLog.escrever(String.valueOf(CC.FP)); csvLog.escrever("FP");};
                if(String.valueOf(CC.FP) == '1' && CC.FR != nulo && CC.FR != ""){csvLog.escrever(String.valueOf(CC.FR)); csvLog.escrever("FR");};
                if(CC.CO != nulo && CC.CO != ""){csvLog.escrever(String.valueOf(CC.CO)); csvLog.escrever("CO");};
                csvLog.escrever(",,,,");
                csvLog.novaLinha(); //finaliza log
              }

              // Conta Corrente 5
              if(contaCorrente == "5-Fonte de recursos") {
                if(tipoArq == "XML"){
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.PO), contaCorrente: "PO"]) // Poder e Órgão - PO
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.FR), contaCorrente: "FR"]) // conta corrente 1
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.CO), contaCorrente: "CO"]) // conta corrente 2
                }else{
                  param[0].infoComplementar << [contaCorrente: "PO", valor: String.valueOf(CC.PO)]
                  if(CC.FR != nulo && CC.FR != ""){
                    param[0].infoComplementar << [contaCorrente: "FR", valor: String.valueOf(CC.FR)]
                  }
                  if(CC.CO != nulo && CC.CO != ""){
                    param[0].infoComplementar << [contaCorrente: "CO", valor: String.valueOf(CC.CO)]
                  }
                  arq = utilitarios.escreveLancamentoCsv(param);
                }
                // gera log
                csvLog.escrever(contaCorrente);
                csvLog.escrever(String.valueOf(CC.PO));
                csvLog.escrever("PO");
                if(CC.FR != nulo && CC.FR != ""){csvLog.escrever(String.valueOf(CC.FR)); csvLog.escrever("FR");};
                if(CC.CO != nulo && CC.CO != ""){csvLog.escrever(String.valueOf(CC.CO)); csvLog.escrever("CO");};
                csvLog.escrever(",,,,,,");
                csvLog.novaLinha(); // finaliza log
              }

              // Conta Corrente 6
              if(contaCorrente == "6-Célula da Receita") {
                if(tipoArq == "XML"){
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.PO), contaCorrente: "PO"]) // Poder e Órgão - PO
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.FR), contaCorrente: "FR"]) // conta corrente 1
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.CO), contaCorrente: "CO"]) // conta corrente 2
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.NR), contaCorrente: "NR"]) // conta corrente 3
                }else{
                  param[0].infoComplementar << [contaCorrente: "PO", valor: String.valueOf(CC.PO)]
                  if(CC.FR != nulo && CC.FR != ""){
                    param[0].infoComplementar << [contaCorrente: "FR", valor: String.valueOf(CC.FR)]
                  }
                  if(CC.CO != nulo && CC.CO != ""){
                    param[0].infoComplementar << [contaCorrente: "CO", valor: String.valueOf(CC.CO)]
                  }
                  if(CC.NR != nulo && CC.NR != ""){
                    param[0].infoComplementar << [contaCorrente: "NR", valor: String.valueOf(CC.NR)]
                  }
                  arq = utilitarios.escreveLancamentoCsv(param);
                }
                // gera log
                csvLog.escrever(contaCorrente);
                csvLog.escrever(String.valueOf(CC.PO));
                csvLog.escrever("PO");
                if(CC.FR != nulo && CC.FR != ""){csvLog.escrever(String.valueOf(CC.FR)); csvLog.escrever("FR");};
                if(CC.CO != nulo && CC.CO != ""){csvLog.escrever(String.valueOf(CC.CO)); csvLog.escrever("CO");};
                if(CC.NR != nulo && CC.NR != ""){csvLog.escrever(String.valueOf(CC.NR)); csvLog.escrever("NR");};
                csvLog.escrever(",,,,");
                csvLog.novaLinha(); // finaliza log
              }

              // Conta Corrente 7
              if(contaCorrente == "7-Célula da Despesa") {
                if(tipoArq == "XML"){
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.PO), contaCorrente: "PO"]) // Poder e Órgão - PO
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.FS), contaCorrente: "FS"]) // conta corrente 1
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.FR), contaCorrente: "FR"]) // conta corrente 2
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.CO), contaCorrente: "CO"]) // conta corrente 3
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.ND), contaCorrente: "ND"]) // conta corrente 4
                }else{
                  param[0].infoComplementar << [contaCorrente: "PO", valor: String.valueOf(CC.PO)]
                  if(CC.FS != nulo && CC.FS != ""){
                    param[0].infoComplementar << [contaCorrente: "FS", valor: String.valueOf(CC.FS)]
                  }
                  if(CC.FR != nulo && CC.FR != ""){
                    param[0].infoComplementar << [contaCorrente: "FR", valor: String.valueOf(CC.FR)]
                  }
                  if(CC.CO != nulo && CC.CO != ""){
                    param[0].infoComplementar << [contaCorrente: "CO", valor: String.valueOf(CC.CO)]
                  }
                  if(CC.ND != nulo && CC.ND != ""){
                    param[0].infoComplementar << [contaCorrente: "ND", valor: String.valueOf(CC.ND)]
                  }
                  arq = utilitarios.escreveLancamentoCsv(param);
                }
                // gera log
                csvLog.escrever(contaCorrente);
                csvLog.escrever(String.valueOf(CC.PO));
                csvLog.escrever("PO");
                if(CC.FS != nulo && CC.FS != ""){csvLog.escrever(String.valueOf(CC.FS)); csvLog.escrever("FS");};
                if(CC.FR != nulo && CC.FR != ""){csvLog.escrever(String.valueOf(CC.FR)); csvLog.escrever("FR");};
                if(CC.CO != nulo && CC.CO != ""){csvLog.escrever(String.valueOf(CC.CO)); csvLog.escrever("CO");};
                if(CC.ND != nulo && CC.ND != ""){csvLog.escrever(String.valueOf(CC.ND)); csvLog.escrever("ND");};
                csvLog.novaLinha(); // finaliza log
              }

              // Conta Corrente 8
              if(contaCorrente == "8-Financeiro por fonte mais dívida consolidada") {
                if(tipoArq == "XML"){
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.PO), contaCorrente: "PO"]) // Poder e Órgão - PO
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.FP), contaCorrente: "FP"]) // conta corrente 1
                  if(CC.DC == 1){
                    arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.DC), contaCorrente: "DC"]) // conta corrente 2
                  }
                  if(String.valueOf(CC.FP) == '1'){
                    arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.FR), contaCorrente: "FR"]) // conta corrente 3
                  }
                }else{
                  param[0].infoComplementar << [contaCorrente: "PO", valor: String.valueOf(CC.PO)]
                  if(CC.FP != nulo && CC.FP != ""){
                    param[0].infoComplementar << [contaCorrente: "FP", valor: String.valueOf(CC.FP)]
                  }
                  if(CC.DC == 1){
                    param[0].infoComplementar << [contaCorrente: "DC", valor: String.valueOf(CC.DC)]
                  }
                  if(String.valueOf(CC.FP) == '1' && CC.FR != nulo && CC.FR != ""){
                    param[0].infoComplementar << [contaCorrente: "FR", valor: String.valueOf(CC.FR)]
                  }
                  arq = utilitarios.escreveLancamentoCsv(param);
                }
                // gera log
                csvLog.escrever(contaCorrente);
                csvLog.escrever(String.valueOf(CC.PO));
                csvLog.escrever("PO");
                if(CC.FP != nulo && CC.FP != ""){csvLog.escrever(String.valueOf(CC.FP)); csvLog.escrever("FP");};
                if(CC.DC == 1){csvLog.escrever(String.valueOf(CC.DC)); csvLog.escrever("DC");};
                if(String.valueOf(CC.FP) == '1' && CC.FR != nulo && CC.FR != ""){csvLog.escrever(String.valueOf(CC.FR)); csvLog.escrever("FR");};
                csvLog.escrever(",,,,");
                csvLog.novaLinha(); // finaliza log
              }

              // Conta Corrente 9
              if(contaCorrente == "9-Restos a Pagar") {
                if(tipoArq == "XML"){
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.PO), contaCorrente: "PO"]) // Poder e Órgão - PO
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.FS), contaCorrente: "FS"]) // conta corrente 1
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.FR), contaCorrente: "FR"]) // conta corrente 2
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.CO), contaCorrente: "CO"]) // conta corrente 3
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.ND), contaCorrente: "ND"]) // conta corrente 4
                  arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(CC.AI), contaCorrente: "AI"]) // conta corrente 5
                }else{
                  param[0].infoComplementar << [contaCorrente: "PO", valor: String.valueOf(CC.PO)]
                  if(CC.FS != nulo && CC.FS != ""){
                    param[0].infoComplementar << [contaCorrente: "FS", valor: String.valueOf(CC.FS)]
                  }
                  if(CC.FR != nulo && CC.FR != ""){
                    param[0].infoComplementar << [contaCorrente: "FR", valor: String.valueOf(CC.FR)]
                  }
                  if(CC.CO != nulo && CC.CO != ""){
                    param[0].infoComplementar << [contaCorrente: "CO", valor: String.valueOf(CC.CO)]
                  }
                  if(CC.ND != nulo && CC.ND != ""){
                    param[0].infoComplementar << [contaCorrente: "ND", valor: String.valueOf(CC.ND)]
                  }
                  if(CC.AI != nulo && CC.AI != ""){
                    param[0].infoComplementar << [contaCorrente: "AI", valor: String.valueOf(CC.AI)]
                  }
                  arq = utilitarios.escreveLancamentoCsv(param);
                }
                // gera log
                csvLog.escrever(contaCorrente);
                csvLog.escrever(String.valueOf(CC.PO));
                csvLog.escrever("PO");
                if(CC.FS != nulo && CC.FS != ""){csvLog.escrever(String.valueOf(CC.FS)); csvLog.escrever("FS");};
                if(CC.FR != nulo && CC.FR != ""){csvLog.escrever(String.valueOf(CC.FR)); csvLog.escrever("FR");};
                if(CC.CO != nulo && CC.CO != ""){csvLog.escrever(String.valueOf(CC.CO)); csvLog.escrever("CO");};
                if(CC.ND != nulo && CC.ND != ""){csvLog.escrever(String.valueOf(CC.ND)); csvLog.escrever("ND");};
                if(CC.AI != nulo && CC.AI != ""){csvLog.escrever(String.valueOf(CC.AI)); csvLog.escrever("AI");};
                csvLog.novaLinha(); // finaliza log
              }
              if(tipoArq == "XML"){
                arq = utilitarios.finalizaTagLancamentoXml([valorLancamento: valorLancamento, tipoLancamento: tipoLancamento, periodo: periodo, xml: arq])
              }
            }
          }
        }
      }
    }
  }

    // consolida dados 
    if(arquivo != nulo){
    arquivoConteudo = utilitarios.lerArquivoParametro(arquivo) // função que lê o arquivo e retorna um array 
    for(arqCont in arquivoConteudo){
        if(tipoArq == "XML"){
        arq = utilitarios.escreveXmlTagLancamento([contador: arqCont.contador, contaContabil: arqCont.conta, xml: arq]) // lancamento
        for( info in arqCont.infoComplementar) { // percorre os dados de lancamento
            arq = utilitarios.escreveXmlContaCorrente([xml: arq, valor: String.valueOf(info.info), contaCorrente: info.tipo]) // conta corrente
        }
        arq = utilitarios.finalizaTagLancamentoXml([valorLancamento: Numeros.numero(arqCont.valor), tipoLancamento: arqCont.tipoLancamento, periodo: arqCont.identificacao, xml: arq]) // finaliza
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

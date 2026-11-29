utilitarios = Scripts.utilitarios_contabil_cloud.importar()
def siaficIdentificacao = utilitarios.siaficIdentificacao()

// parametros
entidade = parametros.entidade.valor
dataInicial = parametros.dataIni.valor
dataFinal = parametros.dataFim.valor
exercicio = Datas.ano(dataFinal)
contasContabeis = parametros.contaContabil.selecionados.valor?:null
componenteContaCorrente = parametros.componenteContaCorrente?.selecionado?.valor?:null
conteudoComponente = parametros.conteudoComponente?.selecionados?.valor?:null
// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;
//imprimir "codigoAssinatura : $codigoAssinatura"
def mapSaldoContas = [:]

// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: entidade)
// imprimir "listaAssinaturas: $listaAssinaturas"

dataSaldoInicial = (Datas.ano((dataInicial - 1.dia)) != Datas.ano(dataInicial)) ? dataInicial : (dataInicial - 1.dia)
ehDiaPrimeiro = (Datas.ano((dataInicial - 1.dia)) != Datas.ano(dataInicial)) ? true : false
mesSaldoInicial = Datas.mes(dataSaldoInicial)
dataSaldoInicial = dataSaldoInicial.formatar('yyyy-MM-dd')
dataInicial = dataInicial.formatar('yyyy-MM-dd');
dataFinal = dataFinal.formatar('yyyy-MM-dd');


def isContaCorrente = (componenteContaCorrente != null) ? true : false ;
if(isContaCorrente && !conteudoComponente){
  suspender("Para uma visão de conta corrente é necessário alimentar os argumentos 'Componente' e 'Conteúdo'")
}


//imprimir "contasContabeis: $contasContabeis"

listaId = []

filtroContasContabeisExercicios = "entidade.id = ${entidade} and exercicio.ano = ${exercicio}"

se(contasContabeis){
  filtroContasContabeisExercicios += " and mascara in (${contasContabeis.join(",")})"
}

imprimir "filtroContasContabeisExercicios: $filtroContasContabeisExercicios"

dadosContasContabeisExercicios = Dados.contabilidade.v1.contasContabeisExercicios.busca(
  criterio: filtroContasContabeisExercicios, campos: "id, mascara")

for (ft in dadosContasContabeisExercicios) {
  listaId << ft.id
  mapSaldoContas[Integer.valueOf(String.valueOf(ft.id))] = [totalDebito : 0.00, totalCredito : 0.00 , saldoConta : 0.00 , saldoContaFormatada : ""]
}

imprimir "listaId: $listaId"
imprimir "mapSaldoContas: $mapSaldoContas"

//configConta = (Dados.contabilidade.v1.contaContabil.busca(campos: "configuracao.id", criterio: "id in (${listaId.join(",")})", primeiro: true)?.configuracao.id?:"")
configContaLista = Dados.contabilidade.v1.contaContabil.busca(campos: "configuracao.id, id")
configConta = ""

//A FILTRAGEM DE IDS, PELOS QUE ESTÃO NA listaId, NÃO PODE SER FEITA NO criterio PORQUE CASO NÃO AJA O PARAMETRO contaContabil A listaId FICA MUITO GRANDE E A FONTE contaContabil NÃO AGUENTA FILTRAR
percorrer(configContaLista){ ccl ->
  if(ccl.id in listaId){
    configConta = ccl.configuracao.id
    parar()
  }
}

configPlano = (Dados.contabilidade.v1.parametroEscrituracao.busca(campos: "configuracao.id", criterio: "entidade.id = $entidade and exercicio.ano = $exercicio", primeiro: true)?.configuracao.id?:"")

imprimir "configConta: $configConta"
imprimir "configPlano: $configPlano"

if(configConta != configPlano){
  suspender("\nPara emissão deste relatório em exercícios distintos, é necessário selecionar novamente as Contas Contábeis informadas nos parâmetros para emissão, a fim de que pertençam a configuração de plano de contas vigente para o exercício de $exercicio.")
}

def valorString = { descricao ->
  descricao = String.valueOf(Numeros.arredonda(BigDecimal.valueOf(descricao), 2) + 0.00).replace('.',',')
  pulo = 6
  for(def i = 0; i < descricao.length(); i++){
    if(descricao.length() - pulo > 0){
      esquerda = descricao.esquerda(descricao.length() - pulo)
      direita = descricao.direita(pulo)
      descricao = esquerda + '.' + direita
      pulo += 4
    }
  }
  descricao = descricao.replace('-.','-')
  return descricao
}

def saldoConta = { params ->
  idConta = (mapSaldoContas.keySet()[0].getClass().getSimpleName() == 'Integer') ? Integer.valueOf(String.valueOf(params.idConta)) : String.valueOf(params.idConta)
  if(params.tipo == "D") {
    mapSaldoContas[idConta] << [ totalDebito : mapSaldoContas[idConta].totalDebito + params.valor.abs()  ]
  }else{
    mapSaldoContas[idConta] << [ totalCredito : mapSaldoContas[idConta].totalCredito + params.valor.abs()  ]
  }
  
  //imprimir "mapSaldoContas: $mapSaldoContas"
  saldo = mapSaldoContas[idConta].totalDebito - mapSaldoContas[idConta].totalCredito
  tipoSaldo = (saldo > 0) ? " D" : " C"
  mapSaldoContas[idConta] << [
    saldoConta : saldo ,
    saldoContaFormatada : valorString(saldo.abs()).concat(tipoSaldo)
  ]
}

// convertendo uma data do tipo string em uma data do tipo datetime
// @param : recebe uma data string
// @return : retorna uma data do tipo datetime
def convertStringDateToDate = { data -> // recebe uma string de data no formato 'yyyy-MM-dd'
  data = String.valueOf(data)
  ano = Integer.valueOf(String.valueOf(data.take(4)));
  mes = Integer.valueOf(String.valueOf(data.substring(5,7)));
  dia = Integer.valueOf(String.valueOf(data.reverse().take(2).reverse()));
  return Datas.data(ano,mes,dia)
}

esquema = [
  cabecalo : Esquema.caracter,
  isContaCorrente: Esquema.caracter,
  dataLancamento: Esquema.data,
  conta : Esquema.caracter,
  conteudo :  Esquema.caracter,
  contaCorrente : Esquema.caracter,
  listaLancamento: Esquema.lista(
    Esquema.objeto([
      conta : Esquema.caracter,
      descricaoConta : Esquema.caracter,
      data : Esquema.data,
      dataFomatada : Esquema.caracter,
      valor : Esquema.numero,
      saldo : Esquema.caracter,
      tipo : Esquema.caracter,
      historico : Esquema.caracter,
      isContaCorrente : Esquema.caracter
    ])),
  saldoInicial :  Esquema.numero,
  tipoSaldoInicial : Esquema.caracter,
  totalDebito : Esquema.numero,
  totalCredito: Esquema.numero,
  saldoAtual : Esquema.numero,
  tipoSaldoAtual : Esquema.caracter,
  saldoContaCorrente : Esquema.caracter,
  saldoConta : Esquema.numero,
  totalDiaDebito: Esquema.numero,
  totalDiaCredito: Esquema.numero,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  siaficIdentificacao: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema);


// mapa geral das contas
mapContas = [:]
mapSaldosInicias = [:]

// parametros da fonte
planoContasId = Dados.contabilidade.v1.parametroEscrituracao.busca(campos: "configuracao.id",criterio : "entidade.id = $entidade and exercicio.ano = $exercicio",primeiro:true).configuracao.id
param = [
  entidadeId : entidade,
  exercicio : exercicio,
  configuracaoPlanoContasId : planoContasId
];

// mascara contas saldo inicial

contaSaldoInicial = [];
fonteConta = Dados.contabilidade.v1.contaContabil.busca(campos:"id,mascaraFormatada,mascara,descricao")
for(contas in fonteConta) {
  if(contas.id in listaId){
    contaSaldoInicial << [mascara : contas.mascara , mascaraFormatada : contas.mascaraFormatada]
  }
}
// parametros formatados

/*imprimir "dataSaldoInicial: " + dataSaldoInicial
imprimir "mesSaldoInicial: " + mesSaldoInicial
imprimir "dataSaldoInicial: " + dataSaldoInicial*/

// incrementando os criterios a serem buscados
if(componenteContaCorrente != null){
  // TODO : voltar e colocar o filtro quando marcel liberar
  //criterioFonte +=  " and "
}
if(conteudoComponente != null){
  conteudoComponente = conteudoComponente.join(',')
}else{
  conteudoComponente = ""
}

// BUSCA POR CONTA CORRENTE QUANDO FOR FILTRADO POR COMPONENTE E CONTEUDO
if(isContaCorrente) {
  // busca os dados do saldo inicial das contas e seus contas corretes informados
  balanceteContaCorrente = Dados.contabilidade.v1.balanceteMensalContaCorrente; // fonte
  camposBalancete = "conta(id, mascara, mascaraFormatada,descricao),"
  camposBalancete += "mes,valorCredito,valorDebito,identificacao,contaCorrente(lote, descricao, componentes)"
  criterioBalancete = "data <= $dataSaldoInicial"
  balanceteContaCorrente = balanceteContaCorrente.busca(campos: camposBalancete, criterio: criterioBalancete, parametros: param)// requisição
  for (balancConta in balanceteContaCorrente) {
    // FILTRA APENAS OS BALANCETES CUJO O ID DA CONTA EXISTE NA listaId
    if(!listaId.contains(balancConta.conta.id)){
    	continue;
    }
    
    imprimir 1
    
    if ((balancConta.contaCorrente.componentes.find { it -> it.propriedade == componenteContaCorrente && conteudoComponente.expressao(~/$it.valor/).encontrouPadrao() == true } ?: false)){
      // verifica se existe componente de conta corrente que desejamos utilizar
      conteudo = balancConta.contaCorrente.componentes.find { it -> it.propriedade == componenteContaCorrente && conteudoComponente.expressao(~/$it.valor/).encontrouPadrao() == true }
      // chave do agrupamento
      chave = [
        conta        : (contaSaldoInicial.find { aux -> aux.mascara == balancConta.conta.mascara }.mascaraFormatada).concat(" - ").concat(balancConta.conta.descricao),
        conteudo     : conteudo.valor,
        contaCorrente: "$balancConta.contaCorrente.descricao($balancConta.contaCorrente.lote) : " + String.valueOf(balancConta.contaCorrente.componentes.sort { it -> it.posicao }.valor.join('|'))
      ]
      // criando o agrupamento dos dados
      if (mapSaldosInicias[chave]) {
        mapSaldosInicias[chave] << [
          saldoInicial: mapSaldosInicias[chave].saldoInicial + (balancConta.valorDebito - balancConta.valorCredito),
          tipo        : (((mapSaldosInicias[chave].saldoInicial + (balancConta.valorDebito - balancConta.valorCredito)) >= 0) ? "D" : "C")
        ]
      } else {
        mapSaldosInicias[chave] = [
          saldoInicial: (balancConta.valorDebito - balancConta.valorCredito),
          tipo        : (((balancConta.valorDebito - balancConta.valorCredito) >= 0) ? "D" : "C"),
          check : false
        ]
      }
    }
    // TODO : Caso não tenha nada de conta corrente que desejamos o script passa para o proximo registro visto que não entrou no 'if' que alimenta os dados do agrupamento
  }
  
  // busca dados analiticos dos contas correntes e suas contas
  // campos
  camposFonte = "entidade(id), exercicio(ano), configuracao(id, descricao), conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel),"
  camposFonte += "documento(id, tipo, documentoOrigemId, tipoSubdocumento, subdocumentoOrigemId, documentoEscrituracaoId, documentoEscrituracaoNumeroControle, estorno),"
  camposFonte += "contaCorrenteRegistroContabilId, registroContabilId, historico, identificacao, tipo, data, valor, lote, descricao, componentes"
  // requisição fonte
  fonteDados = Dados.contabilidade.v1.contaCorrenteRegistroContabil;
  // criterios fonte
  criterioFonte = "entidade.id = $entidade and data <= $dataFinal and data >= $dataInicial and identificacao.tipo != 'I'"
  
  fonteDados = fonteDados.busca(campos: camposFonte, criterio: criterioFonte, ordernacao: "conta.mascara,data asc", parametros: param)
  for (balancete in fonteDados) {
    // FILTRA APENAS OS BALANCETES CUJO O ID DA CONTA EXISTE NA listaId
    if(!listaId.contains(balancete.conta.id)){
    	continue;
    }
    
    imprimir 2
    
    // verifica se a conta possui o conta corrente desejado para filtro
    if ((balancete.componentes.find { it -> it.propriedade == componenteContaCorrente && conteudoComponente.expressao(~/$it.valor/).encontrouPadrao() == true } ?: false)) {
      // verifica se existe componente de conta corrente que desejamos utilizar
      conteudo = balancete.componentes.find { it -> it.propriedade == componenteContaCorrente && conteudoComponente.expressao(~/$it.valor/).encontrouPadrao() == true }
      // chave do agrupamento
      chave = [
        conta        : balancete.conta.mascaraFormatada.concat(" - ").concat(balancete.conta.descricao),
        conteudo     : conteudo.valor,
        contaCorrente: "$balancete.descricao($balancete.lote) : " + String.valueOf(balancete.componentes.sort { it -> it.posicao }.valor.join('|')),
        data          : balancete.data
      ]
      // verificando os valores a serem somados ou diminuidos
      valorDebito = ((balancete.tipo == "D") ? balancete.valor : 0.00)
      valorCredito = ((balancete.tipo == "C") ? balancete.valor : 0.00)
      // criando o agrupamento dos dados
      if (mapContas[chave]) {
        // alimenta array
        lancamentos = mapContas[chave].lancamentos
        lancamentos << [
          conta         : balancete.conta.mascaraFormatada,
          descricaoConta: balancete.conta.descricao,
          data          : balancete.data,
          //                        dataFomatada  : balancete.data,
          dataFomatada  : balancete.data.formatar('dd/MM/yyyy'),
          valor         : balancete.valor,
          saldo         : (mapSaldoContas.keySet()[0].getClass().getSimpleName() == 'Integer') ? mapSaldoContas[Integer.valueOf(String.valueOf(balancete.conta.id))].saldoContaFormatada : mapSaldoContas[String.valueOf(balancete.conta.id)].saldoContaFormatada ,
          tipo          : balancete.tipo,
          historico     : balancete.historico,
          isContaCorrente: isContaCorrente
        ]
        
        totalDiaDebito = mapContas[chave]?.totalDiaDebito?:0.00
        totalDiaCredito =  mapContas[chave]?.totalDiaCredito?:0.00
        saldoConta([idConta : balancete.conta.id , tipo : balancete.tipo , valor : balancete.valor ]) // alimenta com o lancamento normal...
        
        mapContas[chave] << [
          lancamentos       : lancamentos.sort { it -> it.data }, // TODO : Voltar aqui caso não funcione o saldo visto que estou ordenando por data na mão...
          totalDebito       : mapContas[chave].totalDebito + valorDebito,
          totalCredito      : mapContas[chave].totalCredito + valorCredito,
          saldoConta        : mapSaldoContas[Integer.valueOf(String.valueOf(balancete.conta.id))].saldoConta,
          totalDiaDebito    : ((balancete.tipo == "D") ? totalDiaDebito  + balancete.valor : totalDiaDebito),
          totalDiaCredito   : ((balancete.tipo == "C") ? totalDiaCredito + balancete.valor : totalDiaCredito)
        ]
      } else {
        // saldo inicial
        chaveSaldoIni = [
          conta        : balancete.conta.mascaraFormatada.concat(" - ").concat(balancete.conta.descricao),
          conteudo     : conteudo.valor,
          contaCorrente: "$balancete.descricao($balancete.lote) : " + String.valueOf(balancete.componentes.sort { it -> it.posicao }.valor.join('|'))
        ]
        saldoInicial = 0.00 
        if(mapSaldosInicias[chaveSaldoIni]){
          if(!mapSaldosInicias[chaveSaldoIni].check){
            saldoInicial = (mapSaldosInicias[chaveSaldoIni] != null) ? mapSaldosInicias[chaveSaldoIni].saldoInicial : 0.00
            tipoSaldoIni = (mapSaldosInicias[chaveSaldoIni] != null) ? mapSaldosInicias[chaveSaldoIni].tipo : "D"
            saldoConta([idConta : balancete.conta.id , tipo : tipoSaldoIni , valor : saldoInicial ]) // alimenta o saldo da conta com o saldo inicial
            mapSaldosInicias[chaveSaldoIni] << [check : true]
          }
        }
        saldoConta([idConta : balancete.conta.id , tipo : balancete.tipo , valor : balancete.valor ]) // alimenta com o lancamento normal...
        // alimenta array
        lancamentos = []
        lancamentos << [
          conta         : balancete.conta.mascaraFormatada,
          descricaoConta: balancete.conta.descricao,
          data          : balancete.data,
          //                        dataFomatada  : balancete.data,
          dataFomatada  : balancete.data.formatar('dd/MM/yyyy'),
          valor         : balancete.valor,
          saldo         : (mapSaldoContas.keySet()[0].getClass().getSimpleName() == 'Integer') ? mapSaldoContas[Integer.valueOf(String.valueOf(balancete.conta.id))].saldoContaFormatada : mapSaldoContas[String.valueOf(balancete.conta.id)].saldoContaFormatada ,
          tipo          : balancete.tipo,
          historico     : balancete.historico,
          isContaCorrente: isContaCorrente
        ]
        
        // calculando o saldo do conta corrente
        //                saldoContaCorrente = 0.00
        //                saldoContaCorrente = ((saldoInicial >= 0) ? ((saldoInicial + valorDebito) - valorCredito) : (valorDebito - (saldoInicial.abs() + valorCredito)))
        
        // alimenta mapa
        mapContas[chave] = [
          lancamentos       : lancamentos,
          saldoInicial      : saldoInicial,
          tipoSaldoInicial  : ((saldoInicial >= 0) ? "D" : "C"),
          totalDebito       : valorDebito,
          totalCredito      : valorCredito,
          saldoConta        : mapSaldoContas[Integer.valueOf(String.valueOf(balancete.conta.id))].saldoConta,
          totalDiaDebito    : ((balancete.tipo == "D") ? balancete.valor : 0.00),
          totalDiaCredito   : ((balancete.tipo == "C") ? balancete.valor : 0.00)
        ]
      }
    } // fim da alimentação dos dados da memória
    // TODO : Caso não tenha nada de conta corrente que desejamos o script passa para o proximo registro visto que não entrou no 'if' que alimenta os dados do agrupamento
  }
}else{ // BUSCA DADOS PARA ALIMENTAR O RAZÃO ANALITICO SEM CONTA CORRENTE...
  // TODO : Voltar aqui e criar esse filtro para todas as contas, e não somente para quando ele estiver informando contas especificas.
  // buscando o saldo incial
  paramBalancete = [
    exercicio  : exercicio,
    entidadeId : entidade,
    configuracaoPlanoContasId : planoContasId,
    dataInicial : dataInicial,
    dataFinal : dataFinal
  ]
  fonteBalanceteDinamico = Dados.contabilidade.v1.balanceteDinamico;
  fonteBalanceteDinamico = fonteBalanceteDinamico.busca(campos: "saldoAnterior, saldoAtual, totalDebito, totalCredito, conta(id,descricao,mascara,mascaraReduzidaFormatada)",ordenacao: "conta.mascara asc",parametros : paramBalancete)
  
  for(itemBalanceteDinamico in fonteBalanceteDinamico){
    // FILTRA APENAS OS ITENS DE BALANCETE DINÂMICO CUJO O ID DA CONTA EXISTE NA listaId
    if(!listaId.contains(itemBalanceteDinamico.conta.id)){
    	continue;
    }
    
    imprimir 3
    
    chave = [
      conta: (contaSaldoInicial.find { aux -> aux.mascara == itemBalanceteDinamico.conta.mascara }.mascaraFormatada).concat(" - ").concat(itemBalanceteDinamico.conta.descricao)
    ];
    // criando o agrupamento dos dados
    if (!mapSaldosInicias[chave]) {
      mapSaldosInicias[chave] = [
        saldoInicial: itemBalanceteDinamico.saldoAnterior,
        tipoSaldoIni: ((itemBalanceteDinamico.saldoAnterior >= 0) ? "D" : "C"),
        saldoAtual : itemBalanceteDinamico.saldoAtual,
        tipoSaldoAt :((itemBalanceteDinamico.saldoAtual >= 0) ? "D" : "C"),
        totalDebito: itemBalanceteDinamico.totalDebito,
        totalCredito : itemBalanceteDinamico.totalCredito,
        check : false
      ]
    }
  }
  // ACESSANDO OS REGISTROS CONTABEIS
  ordenaRegistro = "conta.mascara.id asc ,conta.mascara asc, data asc"
  camposRegistro = "registroContabilId,historico,identificacao,tipo,data,valor,"
  camposRegistro+= "conta(id,mascara,mascaraFormatada,mascaraReduzida,mascaraReduzidaFormatada,descricao,tipo,nivel)"
  // Cria variável atribuindo os valores dos parâmetros que são passados para a fonte.
  p_registro =  [exercicio: exercicio,
                 entidadeId: entidade,
                 configuracaoPlanoContasId: planoContasId ]
  criterioRegistro = "data >= $dataInicial and data <= $dataFinal and identificacao.tipo != 'I'"
  registro = Dados.contabilidade.v1.registroContabil.busca(campos : camposRegistro , criterio : criterioRegistro , parametros: p_registro , ordenacao: ordenaRegistro)
  
  for(reg in registro){
    
    //FILTRA APENAS OS REGISTROS CUJO O ID DA CONTA EXISTIR NA listaId
    if(!listaId.contains(reg.conta.id)){
    	continue;
    }
    
    imprimir 4
    
    dataReg = reg.data
    chave = [
      conta         : reg.conta.mascaraFormatada.concat(" - ").concat(reg.conta.descricao),
      data          : dataReg
    ]
    // criando o agrupamento dos dados
    if (mapContas[chave]) {
      saldoConta([idConta : reg.conta.id , tipo : reg.tipo , valor : reg.valor ]) // alimenta com o lancamento normal...
      // alimenta array
      lancamentos = mapContas[chave].lancamentos
      lancamentos << [
        conta         : reg.conta.mascaraFormatada,
        descricaoConta: reg.conta.descricao,
        data          : dataReg,
        //                    dataFomatada  : dataReg,
        dataFomatada  : dataReg.formatar('dd/MM/yyyy'),
        valor         : reg.valor,
        saldo         : (mapSaldoContas.keySet()[0].getClass().getSimpleName() == 'Integer') ? mapSaldoContas[Integer.valueOf(String.valueOf(reg.conta.id))].saldoContaFormatada : mapSaldoContas[String.valueOf(reg.conta.id)].saldoContaFormatada ,
        tipo          : reg.tipo,
        historico     : reg.historico,
        isContaCorrente: isContaCorrente
      ]
      // atualizando o totalizador por dia
      totalDiaDebito = mapContas[chave]?.totalDiaDebito?:0.00
      totalDiaCredito =  mapContas[chave]?.totalDiaCredito?:0.00
      mapContas[chave] << [
        lancamentos       : lancamentos.sort { it -> it.data }, // TODO : Voltar aqui caso não funcione o saldo visto que estou ordenando por data na mão...
        totalDiaDebito    : ((reg.tipo == "D") ? totalDiaDebito  + reg.valor : totalDiaDebito),
        totalDiaCredito   : ((reg.tipo == "C") ? totalDiaCredito + reg.valor : totalDiaCredito),
        saldoContaCorrente:  (mapSaldoContas.keySet()[0].getClass().getSimpleName() == 'Integer') ? mapSaldoContas[Integer.valueOf(String.valueOf(reg.conta.id))].saldoContaFormatada : mapSaldoContas[String.valueOf(reg.conta.id)].saldoContaFormatada ,
      ]
    } else {
      // saldo inicial
      chaveSaldoIni = [ conta         : reg.conta.mascaraFormatada.concat(" - ").concat(reg.conta.descricao)]
      isChave = false
      if(mapSaldosInicias[chaveSaldoIni]) {
        isChave = true
        if(!mapSaldosInicias[chaveSaldoIni].check){
          saldoInicial = (isChave == true) ? mapSaldosInicias[chaveSaldoIni].saldoInicial : 0.00
          tipoSaldoIni = (isChave == true) ? mapSaldosInicias[chaveSaldoIni].tipoSaldoIni : "D"             
          saldoConta([idConta : reg.conta.id , tipo :tipoSaldoIni , valor : saldoInicial ]) // alimenta o saldo da conta com o saldo inicial
          mapSaldosInicias[chaveSaldoIni] << [ check : true ]
        }
      }
      
      saldoConta([idConta : reg.conta.id , tipo : reg.tipo , valor : reg.valor ]) // alimenta com o lancamento normal...
      // alimenta array
      lancamentos = []
      lancamentos << [
        conta         : reg.conta.mascaraFormatada,
        descricaoConta: reg.conta.descricao,
        data          : dataReg,
        //                    dataFomatada  : dataReg,
        dataFomatada  : dataReg.formatar('dd/MM/yyyy'),
        valor         : reg.valor,
        tipo          : reg.tipo,
        saldo         : (mapSaldoContas.keySet()[0].getClass().getSimpleName() == 'Integer') ? mapSaldoContas[Integer.valueOf(String.valueOf(reg.conta.id))].saldoContaFormatada : mapSaldoContas[String.valueOf(reg.conta.id)].saldoContaFormatada ,
        historico     : reg.historico,
        isContaCorrente: isContaCorrente
      ]
      // alimenta mapa
      mapContas[chave] = [
        lancamentos       : lancamentos,
        saldoInicial      : (isChave == true) ? mapSaldosInicias[chaveSaldoIni].saldoInicial : 0.00,
        tipoSaldoInicial  : (isChave == true) ? mapSaldosInicias[chaveSaldoIni].tipoSaldoIni: "",
        totalDebito       : (isChave == true) ? mapSaldosInicias[chaveSaldoIni].totalDebito: 0.00,
        totalCredito      : (isChave == true) ? mapSaldosInicias[chaveSaldoIni].totalCredito: 0.00,
        saldoAtual        : (isChave == true)   ? mapSaldosInicias[chaveSaldoIni].saldoAtual: 0.00,
        tipoSaldoAtual    : (isChave == true) ? mapSaldosInicias[chaveSaldoIni].tipoSaldoAt: "",
        totalDiaDebito    : ((reg.tipo == "D") ? reg.valor : 0.00),
        totalDiaCredito   : ((reg.tipo == "C") ? reg.valor : 0.00),
        saldoContaCorrente:  (mapSaldoContas.keySet()[0].getClass().getSimpleName() == 'Integer') ? mapSaldoContas[Integer.valueOf(String.valueOf(reg.conta.id))].saldoContaFormatada : mapSaldoContas[String.valueOf(reg.conta.id)].saldoContaFormatada
      ]
    }
  }
}

if(isContaCorrente) {
  mapContas = mapContas.sort{a,b -> a.key.conta <=> b.key.conta ?: a.key.data <=> b.key.data}
}

for(map in mapContas) {
  tipoSaldoCC = (((map?.value?.saldoConta?:0.00) > 0) ? "D" : "C")
  fonte.inserirLinha([
    cabecalo : "LIVRO RAZÃO",
    isContaCorrente : isContaCorrente,
    conta : map.key.conta,
    dataLancamento : map.key.data ,
    conteudo :  map?.key?.conteudo?:"",
    contaCorrente : map?.key?.contaCorrente?:"",
    listaLancamento: map.value.lancamentos,
    saldoInicial :  map.value.saldoInicial,
    tipoSaldoInicial : map.value.tipoSaldoInicial,
    totalDiaDebito: map.value.totalDiaDebito,
    totalDiaCredito: map.value.totalDiaCredito,
    totalDebito : map.value.totalDebito,
    totalCredito: map.value.totalCredito,
    saldoAtual : map?.value?.saldoAtual?:0.00,
    tipoSaldoAtual : (isContaCorrente == true) ? tipoSaldoCC : (map?.value?.tipoSaldoAtual?:""),
    saldoContaCorrente : map?.value?.saldoContaCorrente?:"0.00",
    saldoConta       : map?.value?.saldoConta?:0.00,
    listaAssinaturas: listaAssinaturas, 
    siaficIdentificacao: siaficIdentificacao
  ])
}

retornar fonte
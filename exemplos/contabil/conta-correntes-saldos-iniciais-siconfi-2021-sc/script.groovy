DexParaNaturezaDespesa = { natureza_despesa -> 
  natureza_despesa_aux = ""
  // Camada 1 (válido p/ todas UFs): NDs "Modalidade" e seus "Elementos genéricos"
  switch(natureza_despesa) {
    case ~/^31[378]0.*|^319[0156].*|^329[056].*|^332[02].*|^333[01256].*/:
    case ~/^334[01256].*|^33[56]0.*|^337[0256].*|^33[89]0.*|^339[13456].*|^4422.*/:
    case ~/^44[34][01256].*|^44[257]0.*|^447[256].*|^44[89]0.*|^449[56].*|^453[12].*|^4542.*|^45[79]0.*|^459[156].*|^469[056].*/:
        natureza_despesa_aux = natureza_despesa.esquerda(4) + "9900"
  }
 // imprimir "1. "  + natureza_despesa_aux
  // Camada 2 (válido p/ todas UFs): NDs "Modalidade" e "Elemento" de último nível no siconfi
  switch(natureza_despesa) {  
    case ~/^31(2[02]|3[1256]|4[01256]|[56]0|67|7[123456]|9[349]).*/:
    case ~/^32(2[02]|3[01256]|4[01256]|[56]0|67|7[0123456]|80|9[1349]).*/:
    case ~/^33(7[134]|9[29]).*|^44(60|7[134]|99).*|^45(2[02]|3[56]|4[156]|60|7[123456]|80|9[349]).*/:
    case ~/^46(2[02]|3[01256]|4[01256]|[56]0|67|7[0123456]|80|9[1349]).*/:
       natureza_despesa_aux = natureza_despesa.esquerda(4) + "0000"
      break
    case ~/^31[37]0(41|99).*|^3180(04|99).*|^3190(67|99).*|^3191(04|99).*|^319[56](0[47]|1[136]|67|9[1269]).*|^32909[1239].*/:
    case ~/^3295(2[12]|9[29]).*|^3296(2[12]|9[29]).*|^3320(41|99).*|^3322(14|3[0569]|99).*|^3330([48]1|9[239]).*|^3331(41|9[29]).*/:
    case ~/^3332(1[48]|[23]0|3[23569]|47|9[239]).*|^3335(41|9[29]).*|^3336(41|9[29]).*|^3340([48]1|9[1239]).*/:
    case ~/^3341(41|9[29]).*|^3342(1[48]|3[023569]|47|9[239]).*|^334[56](41|9[129]).*|^3350(1[48]|20|3[01356]|4[137]|9[29]).*/:
    case ~/^3360(45|9[29]).*|^3367(45|8[23]).*|^3370(41|99).*|^3372(39|99).*|^337[56](41|99).*|^3380(04|14|3[0345679]|41|9[29]).*/:
    case ~/^3390(04|1[4589]|2[06789]|3[134578]|4[15679]|5[3456789]|67|9[5689]).*/:
    case ~/^3391(2[89]|3[01259]|4[07]|62|9[36789]).*|^339[34](3[029]|99).*|^3395(0[48]|1[48]|[23]0|3[123456789]|4[156789]|67|9[12369]).*/:
    case ~/^3396(0[48]|1[48]|[23]0|3[123456789]|4[156789]|67|9[12369]).*|^4420(4[12]|99).*|^4422(5[12]|9[239]).*|^4430(4[12]|99).*/:
    case ~/^4431(4[12]|9[29]).*|^4432(20|5[12]|9[239]).*|^443[56](4[12]|9[29]).*|^444[01](4[12]|9[29]).*|^4442(14|5[12]|9[29]).*/:
    case ~/^444[56](4[12]|9[29]).*|^4450(14|3[069]|4[127]|5[12]|99).*|^44678[23].*|^4470(4[12]|99).*|^4472(51|99).*|^4475(4[12]|99).*/:
    case ~/^4476(4[12]|99).*|^4480(4[12]|5[12]|99).*|^4490(04|1[4578]|20|3[035679]|4[07]|61|9[1359]).*|^4491(39|47|5[12]|9[19]).*/:
    case ~/^449[34](5[12]|99).*|^4495(5[12]|61|9[1239]).*|^4496(5[12]|61|9[1239]).*|^453[01](4[12]|99).*|^4532(6[1456]|99).*/:
    case ~/^454(04[12]|099|26[46]|299).*|^4550(42|66|99).*|^45678[23].*|^4570(4[12]|99).*|^4590(27|6[1234567]|84|9[139]).*/:
    case ~/^4591(47|6[1256]|84|9[129]).*|^459[56](6[17]|9[1239]).*|^4690(75|9[1239]).*|^4695(7[17]|9[1239]).*|^4696(7[17]|9[1239]).*/:
       natureza_despesa_aux = natureza_despesa.esquerda(6) + "00"
      break
    case ~/^9999.*/:
       natureza_despesa_aux = natureza_despesa.esquerda(4) + "9999"
  }
 // imprimir "2. " + natureza_despesa_aux

  // Camada 3 (válido p/ UF): Grupos de NDs da UF c/ sua ND mais analítica no SICONFI
  switch(natureza_despesa) {  
    case ~/^33[345]041.*|^3350(43|92).*|^337239.*|^3390(04|1[48]|3[13457]|4[679]|98).*/:
       natureza_despesa_aux = natureza_despesa.esquerda(6) + "00"
      break
    case ~/^3393[47]0.*/:
       natureza_despesa_aux = "33939900"
      break
    case ~/^339005.*/:
       natureza_despesa_aux = "33909900"
      break
    case ~/^319093.*/:
       natureza_despesa_aux = "31909900"
      break
    case ~/^3190(0[1345]|1[136]|9[14]).*|^3191(13|92).*|^32902[12].*|^335039.*|^3390(3[0269]|4[08]|9[123]).*|^339192.*|^4490(5[12]|92).*|^469071.*/:
       natureza_despesa_aux = natureza_despesa.esquerda(6) + "99"
  }
 // imprimir "3. " + natureza_despesa_aux
  //está fora do case para poder atender as duas regras (4493 e 449351)
  if (natureza_despesa.expressao(~/^4493.*/).encontrouPadrao() == true){
     natureza_despesa_aux = natureza_despesa.esquerda(4) + "9900"
  }
  //imprimir "4. " + natureza_despesa
  if (natureza_despesa.expressao(~/^3391(39|47).*|^33933[09].*|^443042.*|^44504[12].*|^4490(3[059]|40|61|93).*|^449351.*|^319104.*/).encontrouPadrao() == true){
     natureza_despesa_aux = natureza_despesa.esquerda(6) + "00"
  }
  //imprimir "5. " + natureza_despesa_aux
  // Camada 4 (válido p/ UF): NDs c/ de-para definido
  switch(natureza_despesa) {
    case ~/^31900(10[16]|301).*|^319011(0[157]|3[137]|4[2345]).*|^31901(30[12]|644).*|^319092(05|16).*|^31911302.*/:
    case ~/^32902101.*|^33900801.*|^339030(0[19]|1[01467]|2[038]|3[569]).*|^339036(3[024]|4[56]).*|^339039(1[7]|4[347]|5[03]|65|7[278]|90).*|^449030(0[9]|1[0]|3[56]).*/:
    case ~/^339092(1[48]|3[029]|47|93).*|^3390930[123].*|^449051(80|91).*|^4690710[12].*|^4490(5208|9252).*/:
       natureza_despesa_aux = natureza_despesa.esquerda(8)
      break
    case ~/^31911303.*|^31911314.*/:
       natureza_despesa_aux = "31911308"
      break
    case ~/^31900551.*/:
       natureza_despesa_aux = "31900509"
      break
    case ~/^31900555.*/:
       natureza_despesa_aux = "31900510"
      break
    case ~/^31900570.*/:
       natureza_despesa_aux = "31900503"
      break
    case ~/^31900571.*/:
       natureza_despesa_aux = "31900505"
      break
    case ~/^31909407.*/:
       natureza_despesa_aux = "31909498"
      break
    case ~/^32902102.*/:
       natureza_despesa_aux = "32902101"
      break
    case ~/^33900803.*/:
       natureza_despesa_aux = "33900805"
      break
    case ~/^33903003.*/:
       natureza_despesa_aux = "33903001"
      break
    case ~/^33903201.*/:
       natureza_despesa_aux = "33903204"
      break
    case ~/^33903956.*/:
       natureza_despesa_aux = "33903964"
      break
    case ~/^33903988.*/:
       natureza_despesa_aux = "33903990"
      break
    case ~/^33904001.*/:
       natureza_despesa_aux = "33904006"
      break
    case ~/^33904005.*/:
       natureza_despesa_aux = "33904014"
      break
    case ~/^33904009.*/:
       natureza_despesa_aux = "33904012"
      break
    case ~/^33909115.*/:
       natureza_despesa_aux = "33909105"
      break
    case ~/^33909226.*/:
       natureza_despesa_aux = "33909296"
      break
    case ~/^33909304.*/:
       natureza_despesa_aux = "33909305"
      break
    case ~/^33909306.*/:
       natureza_despesa_aux = "33909308"    
    case ~/^33900802.*/: 
        natureza_despesa_aux = "33900853"
		break
    case ~/^33903021.*/: 
        natureza_despesa_aux = "33903022"    
  }
  //imprimir "6. " + natureza_despesa_aux
  natureza_despesa = natureza_despesa_aux
  return natureza_despesa 
}

getUf = {
  fonte = Dados.contabilidade.v1.entidades.busca(campos: "uf" , primeiro : true)
  return fonte.uf
}

if(getUf() != "SC"){suspender("Esse Scripts não pode ser executado para este estado! Entre em contato com a Betha Sistema.");}

utilitariosCloud = importar "utilitarios_contabil_cloud"; // importanto componente utilitários cloud
utilitariosInicioExercicio = importar "utilitarios_encerramento_inicio_exercicio"; // importanto componente utilitários inicio encerramento 
entidade = parametros.entidade.selecionado.valor;
exercicio = parametros.exercicio.valor;
tokenAux = parametros.token.valor;
token = "Bearer " + tokenAux; 
idPlanoContas = utilitariosCloud.getPlanoContas(entidade,exercicio);
lotesEnvioServiceLayer = []; // array que controla o envio de lotes para o service layer
contasReprocessa = parametros.contas?.selecionados?.valor?:nulo;
if(contasReprocessa){contasReprocessa = contasReprocessa.join(",")};
  
  fonteEntidades = Dados.suite.licenciamento.v1.entidades.busca(campos: "natureza(id), id",criterio:"id = $entidade")
  
  for(e in fonteEntidades) {
      natureza_juridica = e.natureza.id
    //imprimir "natureza_juridica: " + natureza_juridica
  }  

logExecucao = Arquivo.novo('logSaldosIniciais.csv','csv');

escreverLog = { logExecucao,conta,lote -> 
  logExecucao.escrever(conta);
  logExecucao.escrever(lote);
  logExecucao.novaLinha();
  return logExecucao
}

consultaToken = { tokenClosure -> 
  acessoToken = utilitariosCloud.getToken(tokenClosure);
  entidadeToken = acessoToken.user.attributes.singleAccess.expressao(~/$entidade/).encontrouPadrao()
  if(acessoToken.expired){
    suspender("Token Expirado!");
  }
  if(acessoToken.user.attributes.singleAccess.expressao(~/$entidade/).encontrouPadrao() == false){
    suspender("Este token não é desta entidade!");
  }
  
  imprimir "Validação Token : Ok!"
}

consultaToken(tokenAux); // consulta validade do token de service layer antes de fazer qualquer coisa.
usuarioLogado = usuario.id; // usuario logado
servicoServiceLayer = "ENVIO_CONTAS_CORRENTES_SICONFI_SALDO_INICIAL"; // chave de envio 

// busca dados da fonte de movimentação de empenhos para trazer os restos a pagar
getEmpenhosRestos = { entidade, exercicio, criterioAuxiliar, consideraValorResto -> 
  
  fonteEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho
  camposEmpenho = "anoOrigemRestosPagar,tipoRegistro,dataMovimentacao,"
  camposEmpenho += "valorInscritoRestosPagarNaoProcessados,valorInscritoRestosPagarNaoProcessadosEmLiquidacao,"
  camposEmpenho += "valorInscritoRestosPagarProcessados,valorCanceladoRestosPagarNaoProcessados,"
  camposEmpenho += "valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,valorCanceladoRestosPagarProcessados,"
  camposEmpenho += "valorPagoRestosPagarProcessados,valorPagoAnuladoRestosPagarProcessados,valorPagoRestosPagarNaoProcessados,valorPagoAnuladoRestosPagarNaoProcessados,"
  // dados da despesa 
  camposEmpenho += "empenho.despesa.programa(id,numero,descricao),"
  camposEmpenho += "empenho.despesa.acao(numero,descricao,id),"
  camposEmpenho += "empenho.despesa.funcao(id,numero,descricao),"
  camposEmpenho += "empenho.despesa.subfuncao(id,numero,descricao),"
  // dados do empenho
  camposEmpenho += "empenho.natureza(id,numero,descricao),empenho.numeroCadastro.numero,"
  camposEmpenho += "empenho.recursoVinculo.recurso(id,numero,descricao),empenho.id"
  
  // criterio de busca
  criterioRestos = "tipoRegistro = 'RESTO' and exercicio.ano = $exercicio and entidade.id = $entidade"
  criterioRestos += criterioAuxiliar;
  
   imprimir "criterioRestos_:" +criterioRestos
  // formando requisição
  fonteEmpenho = fonteEmpenho.busca(campos:camposEmpenho,criterio:criterioRestos);
  mapEmpenhos = [:] // mapa para guardar os empenhos referentes ao conta corrente desejado
  for(regEmpenho in fonteEmpenho) {
    imprimir "regEmpenho: " + regEmpenho
    
    valorLancamento = 0.00;
    switch(consideraValorResto) {
      case "RP_NAO_PROCESSADOS_EXERCICIOS_ANTERIORES" : valorLancamento = regEmpenho.valorInscritoRestosPagarNaoProcessados ; break;
      case "RP_NAO_PROCESSADOS_INSCRICAO_EXERCICIO"   : valorLancamento = regEmpenho.valorInscritoRestosPagarNaoProcessados ; break;
      case "RP_PROCESSADOS_EXERCICIOS_ANTERIORES"     : valorLancamento = regEmpenho.valorInscritoRestosPagarProcessados    ; break;
      case "RP_PROCESSADOS_INSCRICAO_EXERCICIO"       : valorLancamento = regEmpenho.valorInscritoRestosPagarProcessados    ; break;
      default: ""
      break;
    }
    // imprimir regEmpenho
    chave = [
      // idEmpenho : regEmpenho.empenho.id,
      // numeroEmpenho : regEmpenho.empenho.numeroCadastro.numero,
      anoResto : regEmpenho.anoOrigemRestosPagar,
      funcao : regEmpenho.empenho.despesa.funcao.numero,
      subFuncao : regEmpenho.empenho.despesa.subfuncao.numero,
      recurso : DeParaRecursosSICONFI(regEmpenho.empenho.recursoVinculo.recurso.numero,natureza_juridica),
      naturezaDespesa  : DexParaNaturezaDespesa(regEmpenho.empenho.natureza.numero),
      complementoFD : DeParaComplementoFonteDestinacaoSICONFI(regEmpenho.empenho.natureza.numero,regEmpenho.empenho.recursoVinculo.recurso.numero,natureza_juridica)      
    ]   
    // alimentando o mapa e computando os valores...
    if(mapEmpenhos[chave]){
      mapEmpenhos[chave] = [valorResto : mapEmpenhos[chave].valorResto + valorLancamento]
    }else{
      mapEmpenhos[chave] = [
        valorResto : valorLancamento
      ]
    }
  }
  
  // transformaJSON = "{content:[" + String.valueOf(mapEmpenhos).substituir("}={",",") + "]}";
  // transformaJSON = transformaJSON.substituir("[{{","[{")
  // transformaJSON = transformaJSON.substituir("=",":") 
  //imprimir transformaJSON
  imprimir "mapEmpenhos1: " + mapEmpenhos
  return mapEmpenhos
}


/*
FUNÇÃO QUE FARÁ O DE X PARA DOS RECURSOS DO SICONFI 
*/


// função que fará o De x Para dos Recursos versus os Recursos do SICONFI
DeParaRecursosSICONFI = { recurso,natureza_juridica ->
  recursoSICONFI = ""
  if(recurso.subTexto(1, 3) == "100"){recursoSICONFI = "10010000"}
  if(recurso.subTexto(1, 3) == "101"){recursoSICONFI = "11110000"}
  if(recurso.subTexto(1, 3) == "102"){recursoSICONFI = "12110000"}
  if(recurso.subTexto(1, 3) == "103" && natureza_juridica != "1066"){recursoSICONFI = "14100000"}
  if(recurso.subTexto(1, 3) == "103" && natureza_juridica == "1066"){recursoSICONFI = "14100000"}
  if(recurso.subTexto(1, 3) == "104" && natureza_juridica != "1066"){recursoSICONFI = "14200000"}
  if(recurso.subTexto(1, 3) == "104" && natureza_juridica == "1066"){recursoSICONFI = "14200000"}
  if(recurso.subTexto(1, 3) == "105"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "106"){recursoSICONFI = "10010000"}
  if(recurso.subTexto(1, 3) == "107"){recursoSICONFI = "16100000"}
  if(recurso.subTexto(1, 3) == "108"){recursoSICONFI = "16200000"}
  if(recurso.subTexto(1, 3) == "109"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "110"){recursoSICONFI = "16300000"}
  if(recurso.subTexto(1, 3) == "111"){recursoSICONFI = "16300000"}
  if(recurso.subTexto(1, 3) == "112"){recursoSICONFI = "16300000"}
  if(recurso.subTexto(1, 3) == "118"){recursoSICONFI = "11120000"}
  if(recurso.subTexto(1, 3) == "119"){recursoSICONFI = "11130000"}  
  if(recurso.subTexto(1, 3) == "120"){recursoSICONFI = "11290000"}  
  if(recurso.subTexto(1, 3) == "131"){recursoSICONFI = "13120000"}
  if(recurso.subTexto(1, 3) == "132"){recursoSICONFI = "11250000"}
  if(recurso.subTexto(1, 3) == "133"){recursoSICONFI = "12200000"}
  if(recurso.subTexto(1, 3) == "134"){recursoSICONFI = "15100000"}
  if(recurso.subTexto(1, 3) == "135"){recursoSICONFI = "13110000"}
  if(recurso.subTexto(1, 3) == "136"){recursoSICONFI = "11200000"}
  if(recurso.subTexto(1, 3) == "137"){recursoSICONFI = "11240000"}
  if(recurso.subTexto(1, 3) == "138"){recursoSICONFI = "12140000"}
  if(recurso.subTexto(1, 3) == "139"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "140"){recursoSICONFI = "11400000"}
  if(recurso.subTexto(1, 3) == "141"){recursoSICONFI = "12400000"}
  if(recurso.subTexto(1, 3) == "142"){recursoSICONFI = "19400000"}  
  if(recurso.subTexto(1, 3) == "143"){recursoSICONFI = "11220000"}
  if(recurso.subTexto(1, 3) == "144"){recursoSICONFI = "11230000"}
  if(recurso.subTexto(1, 3) == "145"){recursoSICONFI = "11210000"}
  if(recurso.subTexto(1, 3) == "146"){recursoSICONFI = "11900000"}
  if(recurso.subTexto(1, 3) == "150"){recursoSICONFI = "19900000"}    
  if(recurso.subTexto(1, 3) == "151"){recursoSICONFI = "19900000"} 
  if(recurso.subTexto(1, 3) == "152"){recursoSICONFI = "12140000"} 
  if(recurso.subTexto(1, 3) == "153"){recursoSICONFI = "12140000"} 
  if(recurso.subTexto(1, 3) == "161"){recursoSICONFI = "13120000"}
  if(recurso.subTexto(1, 3) == "162"){recursoSICONFI = "11250000"}
  if(recurso.subTexto(1, 3) == "163"){recursoSICONFI = "12200000"}
  if(recurso.subTexto(1, 3) == "164"){recursoSICONFI = "15200000"}
  if(recurso.subTexto(1, 3) == "165"){recursoSICONFI = "13110000"}
  if(recurso.subTexto(1, 3) == "166"){recursoSICONFI = "11900000"}
  if(recurso.subTexto(1, 3) == "167"){recursoSICONFI = "12130000"}
  if(recurso.subTexto(1, 3) == "168"){recursoSICONFI = "19400000"}
  if(recurso.subTexto(1, 3) == "175"){recursoSICONFI = "14300000"}  
  if(recurso.subTexto(1, 3) == "176"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "177"){recursoSICONFI = "19900000"}    
  if(recurso.subTexto(1, 3) == "178"){recursoSICONFI = "19900000"}  
  if(recurso.subTexto(1, 3) == "179"){recursoSICONFI = "19900000"}    
  if(recurso.subTexto(1, 3) == "180"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "181"){recursoSICONFI = "11300000"}
  if(recurso.subTexto(1, 3) == "182"){recursoSICONFI = "12300000"}
  if(recurso.subTexto(1, 3) == "183"){recursoSICONFI = "19200000"}
  if(recurso.subTexto(1, 3) == "184"){recursoSICONFI = "11300000"}
  if(recurso.subTexto(1, 3) == "185"){recursoSICONFI = "12300000"}
  if(recurso.subTexto(1, 3) == "186"){recursoSICONFI = "19200000"}
  if(recurso.subTexto(1, 3) == "187"){recursoSICONFI = "19300000"}
  if(recurso.subTexto(1, 3) == "188"){recursoSICONFI = "19300000"}
  if(recurso.subTexto(1, 3) == "189"){recursoSICONFI = "19300000"}
  if(recurso.subTexto(1, 3) == "193"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "195"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "200"){recursoSICONFI = "10010000"}
  if(recurso.subTexto(1, 3) == "201"){recursoSICONFI = "11110000"}
  if(recurso.subTexto(1, 3) == "202"){recursoSICONFI = "12110000"}
  if(recurso.subTexto(1, 3) == "203" && natureza_juridica != "1066"){recursoSICONFI = "14100000"}
  if(recurso.subTexto(1, 3) == "203" && natureza_juridica == "1066"){recursoSICONFI = "14100000"}
  if(recurso.subTexto(1, 3) == "204" && natureza_juridica != "1066"){recursoSICONFI = "14200000"}
  if(recurso.subTexto(1, 3) == "204" && natureza_juridica == "1066"){recursoSICONFI = "14200000"}
  if(recurso.subTexto(1, 3) == "205"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "206"){recursoSICONFI = "10010000"}
  if(recurso.subTexto(1, 3) == "207"){recursoSICONFI = "16100000"}
  if(recurso.subTexto(1, 3) == "208"){recursoSICONFI = "16200000"}
  if(recurso.subTexto(1, 3) == "209"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "210"){recursoSICONFI = "16300000"}
  if(recurso.subTexto(1, 3) == "211"){recursoSICONFI = "16300000"}
  if(recurso.subTexto(1, 3) == "212"){recursoSICONFI = "16300000"}
  if(recurso.subTexto(1, 3) == "218"){recursoSICONFI = "11120000"}
  if(recurso.subTexto(1, 3) == "219"){recursoSICONFI = "11130000"}  
  if(recurso.subTexto(1, 3) == "220"){recursoSICONFI = "11290000"}  
  if(recurso.subTexto(1, 3) == "231"){recursoSICONFI = "13120000"}
  if(recurso.subTexto(1, 3) == "232"){recursoSICONFI = "11250000"}
  if(recurso.subTexto(1, 3) == "233"){recursoSICONFI = "12200000"}
  if(recurso.subTexto(1, 3) == "234"){recursoSICONFI = "15100000"}
  if(recurso.subTexto(1, 3) == "235"){recursoSICONFI = "13110000"}
  if(recurso.subTexto(1, 3) == "236"){recursoSICONFI = "11200000"}
  if(recurso.subTexto(1, 3) == "237"){recursoSICONFI = "11240000"}
  if(recurso.subTexto(1, 3) == "238"){recursoSICONFI = "12140000"}
  if(recurso.subTexto(1, 3) == "239"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "240"){recursoSICONFI = "11400000"}
  if(recurso.subTexto(1, 3) == "241"){recursoSICONFI = "12400000"}
  if(recurso.subTexto(1, 3) == "242"){recursoSICONFI = "19400000"}  
  if(recurso.subTexto(1, 3) == "243"){recursoSICONFI = "11220000"}
  if(recurso.subTexto(1, 3) == "244"){recursoSICONFI = "11230000"}
  if(recurso.subTexto(1, 3) == "245"){recursoSICONFI = "11210000"}
  if(recurso.subTexto(1, 3) == "246"){recursoSICONFI = "11900000"}
  if(recurso.subTexto(1, 3) == "250"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "251"){recursoSICONFI = "19900000"}  
  if(recurso.subTexto(1, 3) == "252"){recursoSICONFI = "12140000"}  
  if(recurso.subTexto(1, 3) == "253"){recursoSICONFI = "12140000"}   
  if(recurso.subTexto(1, 3) == "261"){recursoSICONFI = "13120000"}
  if(recurso.subTexto(1, 3) == "262"){recursoSICONFI = "11250000"}
  if(recurso.subTexto(1, 3) == "263"){recursoSICONFI = "12200000"}
  if(recurso.subTexto(1, 3) == "264"){recursoSICONFI = "15200000"}
  if(recurso.subTexto(1, 3) == "265"){recursoSICONFI = "13110000"}
  if(recurso.subTexto(1, 3) == "266"){recursoSICONFI = "11900000"}
  if(recurso.subTexto(1, 3) == "267"){recursoSICONFI = "12130000"}
  if(recurso.subTexto(1, 3) == "268"){recursoSICONFI = "19400000"}
  if(recurso.subTexto(1, 3) == "275"){recursoSICONFI = "14300000"}  
  if(recurso.subTexto(1, 3) == "276"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "277"){recursoSICONFI = "19900000"}    
  if(recurso.subTexto(1, 3) == "278"){recursoSICONFI = "19900000"}  
  if(recurso.subTexto(1, 3) == "279"){recursoSICONFI = "19900000"}    
  if(recurso.subTexto(1, 3) == "280"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "281"){recursoSICONFI = "11300000"}
  if(recurso.subTexto(1, 3) == "282"){recursoSICONFI = "12300000"}
  if(recurso.subTexto(1, 3) == "283"){recursoSICONFI = "19200000"}
  if(recurso.subTexto(1, 3) == "284"){recursoSICONFI = "11300000"}
  if(recurso.subTexto(1, 3) == "285"){recursoSICONFI = "12300000"}
  if(recurso.subTexto(1, 3) == "286"){recursoSICONFI = "19200000"}
  if(recurso.subTexto(1, 3) == "287"){recursoSICONFI = "19300000"}
  if(recurso.subTexto(1, 3) == "288"){recursoSICONFI = "19300000"}
  if(recurso.subTexto(1, 3) == "289"){recursoSICONFI = "19300000"}
  if(recurso.subTexto(1, 3) == "293"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "295"){recursoSICONFI = "19900000"}
  if(recurso.subTexto(1, 3) == "300"){recursoSICONFI = "20010000"}
  if(recurso.subTexto(1, 3) == "301"){recursoSICONFI = "21110000"}
  if(recurso.subTexto(1, 3) == "302"){recursoSICONFI = "22110000"}
  if(recurso.subTexto(1, 3) == "303" && natureza_juridica != "1066"){recursoSICONFI = "24100000"}
  if(recurso.subTexto(1, 3) == "303" && natureza_juridica == "1066"){recursoSICONFI = "24100000"}
  if(recurso.subTexto(1, 3) == "304" && natureza_juridica != "1066"){recursoSICONFI = "24200000"}
  if(recurso.subTexto(1, 3) == "304" && natureza_juridica == "1066"){recursoSICONFI = "24200000"}
  if(recurso.subTexto(1, 3) == "305"){recursoSICONFI = "29900000"}
  if(recurso.subTexto(1, 3) == "306"){recursoSICONFI = "20010000"}
  if(recurso.subTexto(1, 3) == "307"){recursoSICONFI = "26100000"}
  if(recurso.subTexto(1, 3) == "308"){recursoSICONFI = "26200000"}
  if(recurso.subTexto(1, 3) == "309"){recursoSICONFI = "29900000"}
  if(recurso.subTexto(1, 3) == "310"){recursoSICONFI = "26300000"}
  if(recurso.subTexto(1, 3) == "311"){recursoSICONFI = "26300000"}
  if(recurso.subTexto(1, 3) == "312"){recursoSICONFI = "26300000"}
  if(recurso.subTexto(1, 3) == "318"){recursoSICONFI = "21120000"}
  if(recurso.subTexto(1, 3) == "319"){recursoSICONFI = "21130000"}  
  if(recurso.subTexto(1, 3) == "320"){recursoSICONFI = "21290000"}  
  if(recurso.subTexto(1, 3) == "331"){recursoSICONFI = "23120000"}
  if(recurso.subTexto(1, 3) == "332"){recursoSICONFI = "21250000"}
  if(recurso.subTexto(1, 3) == "333"){recursoSICONFI = "22200000"}
  if(recurso.subTexto(1, 3) == "334"){recursoSICONFI = "25100000"}
  if(recurso.subTexto(1, 3) == "335"){recursoSICONFI = "23110000"}
  if(recurso.subTexto(1, 3) == "336"){recursoSICONFI = "21200000"}
  if(recurso.subTexto(1, 3) == "337"){recursoSICONFI = "21240000"}
  if(recurso.subTexto(1, 3) == "338"){recursoSICONFI = "22140000"}
  if(recurso.subTexto(1, 3) == "339"){recursoSICONFI = "29900000"}
  if(recurso.subTexto(1, 3) == "340"){recursoSICONFI = "21400000"}
  if(recurso.subTexto(1, 3) == "341"){recursoSICONFI = "22400000"}
  if(recurso.subTexto(1, 3) == "342"){recursoSICONFI = "29400000"}  
  if(recurso.subTexto(1, 3) == "343"){recursoSICONFI = "21220000"}
  if(recurso.subTexto(1, 3) == "344"){recursoSICONFI = "21230000"}
  if(recurso.subTexto(1, 3) == "345"){recursoSICONFI = "21210000"}
  if(recurso.subTexto(1, 3) == "346"){recursoSICONFI = "21900000"}
  if(recurso.subTexto(1, 3) == "350"){recursoSICONFI = "29900000"}    
  if(recurso.subTexto(1, 3) == "351"){recursoSICONFI = "29900000"}  
  if(recurso.subTexto(1, 3) == "352"){recursoSICONFI = "22140000"}  
  if(recurso.subTexto(1, 3) == "353"){recursoSICONFI = "22140000"}    
  if(recurso.subTexto(1, 3) == "361"){recursoSICONFI = "23120000"}
  if(recurso.subTexto(1, 3) == "362"){recursoSICONFI = "21250000"}
  if(recurso.subTexto(1, 3) == "363"){recursoSICONFI = "22200000"}
  if(recurso.subTexto(1, 3) == "364"){recursoSICONFI = "25200000"}
  if(recurso.subTexto(1, 3) == "365"){recursoSICONFI = "23110000"}
  if(recurso.subTexto(1, 3) == "366"){recursoSICONFI = "21900000"}
  if(recurso.subTexto(1, 3) == "367"){recursoSICONFI = "22130000"}
  if(recurso.subTexto(1, 3) == "368"){recursoSICONFI = "29400000"}
  if(recurso.subTexto(1, 3) == "375"){recursoSICONFI = "24300000"}  
  if(recurso.subTexto(1, 3) == "376"){recursoSICONFI = "29900000"}
  if(recurso.subTexto(1, 3) == "377"){recursoSICONFI = "29900000"}    
  if(recurso.subTexto(1, 3) == "378"){recursoSICONFI = "29900000"}  
  if(recurso.subTexto(1, 3) == "379"){recursoSICONFI = "29900000"}    
  if(recurso.subTexto(1, 3) == "380"){recursoSICONFI = "29900000"}
  if(recurso.subTexto(1, 3) == "381"){recursoSICONFI = "21300000"}
  if(recurso.subTexto(1, 3) == "382"){recursoSICONFI = "22300000"}
  if(recurso.subTexto(1, 3) == "383"){recursoSICONFI = "29200000"}
  if(recurso.subTexto(1, 3) == "384"){recursoSICONFI = "21300000"}
  if(recurso.subTexto(1, 3) == "385"){recursoSICONFI = "22300000"}
  if(recurso.subTexto(1, 3) == "386"){recursoSICONFI = "29200000"}
  if(recurso.subTexto(1, 3) == "387"){recursoSICONFI = "29300000"}
  if(recurso.subTexto(1, 3) == "388"){recursoSICONFI = "29300000"}
  if(recurso.subTexto(1, 3) == "389"){recursoSICONFI = "29300000"}
  if(recurso.subTexto(1, 3) == "393"){recursoSICONFI = "29900000"}
  if(recurso.subTexto(1, 3) == "395"){recursoSICONFI = "29900000"}
  if(recurso.subTexto(1, 3) == "600"){recursoSICONFI = "20010000"}
  if(recurso.subTexto(1, 3) == "601"){recursoSICONFI = "21110000"}
  if(recurso.subTexto(1, 3) == "602"){recursoSICONFI = "22110000"}
  if(recurso.subTexto(1, 3) == "603" && natureza_juridica != "1066"){recursoSICONFI = "24100000"}
  if(recurso.subTexto(1, 3) == "603" && natureza_juridica == "1066"){recursoSICONFI = "24100000"}
  if(recurso.subTexto(1, 3) == "604" && natureza_juridica != "1066"){recursoSICONFI = "24200000"}
  if(recurso.subTexto(1, 3) == "604" && natureza_juridica == "1066"){recursoSICONFI = "24200000"}
  if(recurso.subTexto(1, 3) == "605"){recursoSICONFI = "29900000"}
  if(recurso.subTexto(1, 3) == "606"){recursoSICONFI = "20010000"}
  if(recurso.subTexto(1, 3) == "607"){recursoSICONFI = "26100000"}
  if(recurso.subTexto(1, 3) == "608"){recursoSICONFI = "26200000"}
  if(recurso.subTexto(1, 3) == "609"){recursoSICONFI = "29900000"}
  if(recurso.subTexto(1, 3) == "610"){recursoSICONFI = "26300000"}
  if(recurso.subTexto(1, 3) == "611"){recursoSICONFI = "26300000"}
  if(recurso.subTexto(1, 3) == "612"){recursoSICONFI = "26300000"}
  if(recurso.subTexto(1, 3) == "618"){recursoSICONFI = "21120000"}
  if(recurso.subTexto(1, 3) == "619"){recursoSICONFI = "21130000"}  
  if(recurso.subTexto(1, 3) == "620"){recursoSICONFI = "21290000"}  
  if(recurso.subTexto(1, 3) == "631"){recursoSICONFI = "23120000"}
  if(recurso.subTexto(1, 3) == "632"){recursoSICONFI = "21250000"}
  if(recurso.subTexto(1, 3) == "633"){recursoSICONFI = "22200000"}
  if(recurso.subTexto(1, 3) == "634"){recursoSICONFI = "25100000"}
  if(recurso.subTexto(1, 3) == "635"){recursoSICONFI = "23110000"}
  if(recurso.subTexto(1, 3) == "636"){recursoSICONFI = "21200000"}
  if(recurso.subTexto(1, 3) == "637"){recursoSICONFI = "21240000"}
  if(recurso.subTexto(1, 3) == "638"){recursoSICONFI = "22140000"}
  if(recurso.subTexto(1, 3) == "639"){recursoSICONFI = "29900000"}
  if(recurso.subTexto(1, 3) == "640"){recursoSICONFI = "21400000"}
  if(recurso.subTexto(1, 3) == "641"){recursoSICONFI = "22400000"}
  if(recurso.subTexto(1, 3) == "642"){recursoSICONFI = "29400000"}  
  if(recurso.subTexto(1, 3) == "643"){recursoSICONFI = "21220000"}
  if(recurso.subTexto(1, 3) == "644"){recursoSICONFI = "21230000"}
  if(recurso.subTexto(1, 3) == "645"){recursoSICONFI = "21210000"}
  if(recurso.subTexto(1, 3) == "646"){recursoSICONFI = "21900000"}
  if(recurso.subTexto(1, 3) == "650"){recursoSICONFI = "29900000"}    
  if(recurso.subTexto(1, 3) == "651"){recursoSICONFI = "29900000"}  
  if(recurso.subTexto(1, 3) == "652"){recursoSICONFI = "22140000"}  
  if(recurso.subTexto(1, 3) == "653"){recursoSICONFI = "22140000"}    
  if(recurso.subTexto(1, 3) == "661"){recursoSICONFI = "23120000"}
  if(recurso.subTexto(1, 3) == "662"){recursoSICONFI = "21250000"}
  if(recurso.subTexto(1, 3) == "663"){recursoSICONFI = "22200000"}
  if(recurso.subTexto(1, 3) == "664"){recursoSICONFI = "25200000"}
  if(recurso.subTexto(1, 3) == "665"){recursoSICONFI = "23110000"}
  if(recurso.subTexto(1, 3) == "666"){recursoSICONFI = "21900000"}
  if(recurso.subTexto(1, 3) == "667"){recursoSICONFI = "22130000"}
  if(recurso.subTexto(1, 3) == "668"){recursoSICONFI = "29400000"}
  if(recurso.subTexto(1, 3) == "675"){recursoSICONFI = "24300000"}  
  if(recurso.subTexto(1, 3) == "676"){recursoSICONFI = "29900000"}
  if(recurso.subTexto(1, 3) == "677"){recursoSICONFI = "29900000"}    
  if(recurso.subTexto(1, 3) == "678"){recursoSICONFI = "29900000"}  
  if(recurso.subTexto(1, 3) == "679"){recursoSICONFI = "29900000"}    
  if(recurso.subTexto(1, 3) == "680"){recursoSICONFI = "29900000"}
  if(recurso.subTexto(1, 3) == "681"){recursoSICONFI = "21300000"}
  if(recurso.subTexto(1, 3) == "682"){recursoSICONFI = "22300000"}
  if(recurso.subTexto(1, 3) == "683"){recursoSICONFI = "29200000"}
  if(recurso.subTexto(1, 3) == "684"){recursoSICONFI = "21300000"}
  if(recurso.subTexto(1, 3) == "685"){recursoSICONFI = "22300000"}
  if(recurso.subTexto(1, 3) == "686"){recursoSICONFI = "29200000"}
  if(recurso.subTexto(1, 3) == "687"){recursoSICONFI = "29300000"}
  if(recurso.subTexto(1, 3) == "688"){recursoSICONFI = "29300000"}
  if(recurso.subTexto(1, 3) == "689"){recursoSICONFI = "29300000"}
  if(recurso.subTexto(1, 3) == "693"){recursoSICONFI = "29900000"}
  if(recurso.subTexto(1, 3) == "695"){recursoSICONFI = "29900000"}
  
  return recursoSICONFI
}

DeParaComplementoFonteDestinacaoSICONFI = { natureza_rec,recurso,natureza_juridica ->  
	complementoSICONFI = ""
  	if(natureza_rec.subTexto(4, 2) == "01" || natureza_rec.subTexto(4, 2) == "03" || natureza_rec.subTexto(4, 2) == "05" || natureza_rec.subTexto(4, 2) == "07" || natureza_rec.subTexto(4, 2) == "13"){
      if(String.valueOf(natureza_juridica) == "1066"){
        if(recurso.subTexto(1, 3) != "141"){complementoSICONFI = "2121"}
        if(recurso.subTexto(1, 3) != "241"){complementoSICONFI = "2121"} 
        if(recurso.subTexto(1, 3) == "141"){complementoSICONFI = "1121"}
        if(recurso.subTexto(1, 3) == "241"){complementoSICONFI = "1121"}
      }else{
        if(recurso.subTexto(1, 3) != "141"){complementoSICONFI = "2111"}
        if(recurso.subTexto(1, 3) != "241"){complementoSICONFI = "2111"} 
        if(recurso.subTexto(1, 3) == "141"){complementoSICONFI = "1121"}
        if(recurso.subTexto(1, 3) == "241"){complementoSICONFI = "1121"}
      }
    }
  return complementoSICONFI
}

/*
DADOS DAS FASES DE SALDO INICIAL 
*/

APIServiceLayer = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/contas-correntes-saldos-iniciais-itens"

idFaseSaldoInicial = nulo; // criando a variavel que vai guardar o id da fase

getFaseSaldoInicial = { token,exercicio,idPlanoContas -> 
  
  limit = 100;
  offset = 0
  consultaGET = [];
  // fazendo uma consulta paginada para achar os itens dos lancamentos dos saldos iniciais
  percorrer(1..2){ item ->
    urlConsulta = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/fases/?limit=$limit&offset=$offset"
    offset = offset + limit; // somando a paginação do offset
    httpConsulta = Http.servico(urlConsulta).cabecalho('Authorization',token).GET();
    httpConsulta = httpConsulta.json();
    for(get in httpConsulta.content) {
      consultaGET << get ; // alimentando o array com os itens do retorno get;
    }
  }
  consultaGET = consultaGET.find{aux -> aux.content.configuracao.id == idPlanoContas && aux.content.tipo.key == "SALDO_INICIAL" && Integer.valueOf(aux.content.exercicio.ano) == exercicio}
  return consultaGET.idGerado.id;
}

idFaseSaldoInicial = getFaseSaldoInicial(token,exercicio,idPlanoContas); // id da fase de saldo inicial

getRegistrosSaldosIniciais = { token,exercicio,idPlanoContas,idFaseSaldoInicial -> 
  limit = 100;
  offset = 0
  consultaGET = [];
  // fazendo uma consulta paginada para achar os itens dos lancamentos dos saldos iniciais
  percorrer(1..15){ item ->
    urlConsulta = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/saldos-iniciais-itens?limit=$limit&offset=$offset"
    offset = offset + limit; // somando a paginação do offset
    httpConsulta = Http.servico(urlConsulta).cabecalho('Authorization',token).GET();
    httpConsulta = httpConsulta.json();
    for(get in httpConsulta.content) {
      consultaGET << get ; // alimentando o array com os itens do retorno get;
    }
  }  
  return consultaGET.findAll{aux -> aux.content.fase.id == Integer.valueOf(idFaseSaldoInicial)}.unique()  
}


// busca natureza juridica da entidade
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
filtroEntidades = "id = $entidade";
fonteEntidades = fonteEntidades.busca(filtro: filtroEntidades,campos: "natureza(id, descricao), nome")//.natureza.id;
for(natJuridica in fonteEntidades){ if(natJuridica.id == entidade){ natureza_juridica = natJuridica.natureza.id}}
// cabeçalho de parametros
entidadeTitulo = "entidade : $entidade" ;  entidadeTamanho = entidadeTitulo.tamanho();
exercicioTitulo = "exercicio : $exercicio" ;  exercicioTamanho = exercicioTitulo.tamanho();
idPlanoContasTitulo = "idPlanoContas : $idPlanoContas" ;  idPlanoContasTamanho = idPlanoContasTitulo.tamanho();
natureza_juridica_titulo = "natureza_juridica : $natureza_juridica" ;  natureza_juridica_tamanho = natureza_juridica_titulo.tamanho();
entidadeTitulo = "* " + entidadeTitulo + Caracteres.repetir(" ",((40-entidadeTamanho) - 3)) + "*"
exercicioTitulo = "* " + exercicioTitulo + Caracteres.repetir(" ",((40-exercicioTamanho) - 3)) + "*"
idPlanoContasTitulo = "* " + idPlanoContasTitulo+ Caracteres.repetir(" ",((40-idPlanoContasTamanho) - 3)) + "*"
natureza_juridica_titulo = "* " + natureza_juridica_titulo + Caracteres.repetir(" ",((40-natureza_juridica_tamanho) - 3)) + "*"

imprimir "****************************************"
imprimir "*             PARAMETROS               *"
imprimir "****************************************"
imprimir entidadeTitulo
imprimir exercicioTitulo
imprimir idPlanoContasTitulo
imprimir natureza_juridica_titulo
imprimir "****************************************"

// função que gera uma lista de todos os componentes, lote e contas correntes para uso porterior nas fases;
geraContasCorrentes = { idPlanoContas, entidade , exercicio -> 
  
  componenteCC = Dados.contabilidade.v1.configuracaoContaCorrenteComponentes;
  camposComponente = "configuracao.configuracao(id, descricao),"
  camposComponente += "configuracao.entidade(databaseId, id, nome, cnpj, fusoHorario, uf, descricaoNatureza, codigoNatureza),"
  camposComponente += "configuracao.exercicio(ano)," 
  camposComponente += "configuracao(id, lote, descricao, dataVigenciaInicial, dataVigenciaFinal, status),"
  camposComponente += "componente.configuracao(id, descricao),"
  camposComponente += "componente.exercicio(ano)," 
  camposComponente += "componente(id, descricao, tipo, mensagem, expressao, mascara, numeroLimitacaoMinima, numeroLimitacaoMaxima, dataLimitacaoMinima, dataLimitacaoMaxima, ativoId, metadado, campoFiltro),"
  camposComponente += "id, posicao, principal"
  criterioComponentes = "configuracao.exercicio.ano = $exercicio and componente.configuracao.id = $idPlanoContas and configuracao.entidade.id = $entidade and configuracao.lote = 'SICONFI'"
  
  componenteCC = componenteCC.busca(campos: camposComponente, criterio: criterioComponentes)
  listaContasCorrentes = [];
  estruturaContaCorrente = [:]
  for(item in componenteCC){ 
    chave = [ 
      lote : item.configuracao.lote,
      idContaCorrente : item.configuracao.id,
      descricaoContaCorrente : item.configuracao.descricao
    ];
    
    if(estruturaContaCorrente[chave]){
      // monta a lista que atualizará a lista já existente no map;
      componente = []; // iniciando uma lista zerada
      componente = [
        posicao : item.posicao,
        idComponente : item.componente.id,
        descricaoComponente : item.componente.descricao
      ]
      
      estruturaContaCorrente[chave] << [ componentes : estruturaContaCorrente[chave].componentes  << componente]
    }else{
      componente = []; // iniciando uma lista zerada
      componente << [
        posicao : item.posicao,
        idComponente : item.componente.id,
        descricaoComponente : item.componente.descricao
      ]
      estruturaContaCorrente[chave] = [ componentes :  componente ]
    }
  }
  retornar estruturaContaCorrente
}

// gera o relacionamento contas correntes contas;
contasCorrenteMascaras = { entidade,exercicio,idPlanoContas ->  
  // executando as funções para gerar as contas dos contas correntes, e os contas correntes
  mapContasCorrentes = geraContasCorrentes(idPlanoContas, entidade , exercicio);
  
  contasCorrentesContas = []; // lista que ira receber os dados das contas e dos contas correntes
  fonteConfiguracaoContaCorrenteMascarasContas = Dados.contabilidade.v1.configuracaoContaCorrenteMascarasContas;
  camposContaCorrente = "configuracao(configuracao(id, descricao), "
  camposContaCorrente += "entidade(databaseId, id, nome, cnpj, fusoHorario, uf, descricaoNatureza, codigoNatureza)," 
  camposContaCorrente += "exercicio(ano), id, lote, descricao, dataVigenciaInicial, dataVigenciaFinal, status), mascaraReduzida, mascara, id";
  //criterioContaCorrente = "configuracao.configuracao.id = $idPlanoContas and configuracao.status = 'CONCLUIDO' and configuracao.lote = 'SICONFI'"
  criterioContaCorrente = "configuracao.configuracao.id = $idPlanoContas and configuracao.lote = 'SICONFI'"
  
  dadosConfiguracaoContaCorrenteMascarasContas = fonteConfiguracaoContaCorrenteMascarasContas.busca(campos:camposContaCorrente,criterio: criterioContaCorrente);
  mapContaCorrenteMascaraContas = [:];
  for(contasCorrentes in dadosConfiguracaoContaCorrenteMascarasContas) { 
    for(mapContas in mapContasCorrentes.findAll{key,value -> key.lote == contasCorrentes.configuracao.lote && key.descricaoContaCorrente == contasCorrentes.configuracao.descricao}){
      listaContasCorrentes << [
        mascaraReduzida : contasCorrentes.mascaraReduzida,
        mascaraConta : contasCorrentes.mascara,
        lote : mapContas.key.lote,
        idContaCorrente : mapContas.key.idContaCorrente,
        descricaoContaCorrente : mapContas.key.descricaoContaCorrente,
        componentes : mapContas.value.componentes
      ]
    }
  }
  //return  mapContaCorrenteMascaraContas
  return listaContasCorrentes
}

// Gera uma lista com as mascaras reduzidas existentes nos contas correntes.
getMascaraReduzida = { mascaraConta,contasCorrentesContas  -> 
  mascaraReduzida = "";
  //imprimir contasCorrentesContas.mascaraReduzida.sort()
  for(reduzida in contasCorrentesContas.mascaraReduzida.sort()){   
    if(mascaraConta.expressao(~/^$reduzida/).encontrouPadrao()){
      mascaraReduzida = reduzida;
      break;
    }
  }
  return mascaraReduzida
}

/*
FUNÇÕES RESPONSAVEIS POR ALIMENTAR OS CONTAS CORRENTES.
*/

// alimenta o conta corrente do siconfi  2 - Atributos do Superávit Financeiro
setSiconfiSupevitFinanceiro = {regContabil,contaCorrenteSICONFI,mapLacamentosContasCorrentes,lotesEnvioServiceLayer,exercicio,token,usuarioLogado,servicoServiceLayer,APIServiceLayer,getLancamentosSaldosIniciais,logExecucao -> 
  tipoLancamentoContaCorrente = ""
  if(regContabil.tipo == "C"){tipoLancamentoContaCorrente = "CREDITO"}else{tipoLancamentoContaCorrente = "DEBITO"}  
  dadosLancamento = getLancamentosSaldosIniciais.find{aux -> aux.content.contaContabil.id == regContabil.conta.id && aux.content.tipo.key == tipoLancamentoContaCorrente}
  // imprimir "======================================"
  // imprimir dadosLancamento
  // imprimir "======================================"
  idLancamento = dadosLancamento.idGerado.id;
  idContaCorrente = contaCorrenteSICONFI.idContaCorrente
  idComponente = contaCorrenteSICONFI.componentes.idComponente
  valorLancamentoContaCorrente = ""
  
  valorContaCorrente = ""
  // dados para compor o conta corrente a ser inserido
  idContaCorrente = contaCorrenteSICONFI.idContaCorrente
  // imprimir "*******************"
  // imprimir contaCorrenteSICONFI
  chave = [
    idConta: regContabil.conta.id,
    mascara : regContabil.conta.mascara,
    tipoLancamento : tipoLancamentoContaCorrente
  ];
  // imprimir chave
  // imprimir "*******************"
  // acessa os contas correntes 
  arrayContaCorrentes = nulo
  if(mapLacamentosContasCorrentes[chave]){ arrayContaCorrentes  = mapLacamentosContasCorrentes[chave].listaContasCorrentes}
  if(arrayContaCorrentes){
    ehAtributoFinanc = arrayContaCorrentes.findAll{item -> item.lote == "PCASP" && item.descricao == "Indicador de superávit financeiro"}
    for(ehAtributoFinancAux in ehAtributoFinanc) {
      valorLancamentoContaCorrente = ehAtributoFinancAux.valor
      for(ehComponente in ehAtributoFinancAux.componentes){
        valorContaCorrente = ehComponente.valor
      }
    }
  }
  
  ehComponente = [];
  ehComponente << [
    componente : [
      id : Integer.valueOf(idComponente.join(","))
    ],
    valor : valorContaCorrente
  ];
  
  registroServiceLayer = [
    idIntegracao : "1",
    content : [
      exercicio : exercicio ,
      saldoInicialItem : [ 
        id : idLancamento
      ],
      contaCorrente : [
        id : idContaCorrente
      ],
      tipo : tipoLancamentoContaCorrente,
      valor : valorLancamentoContaCorrente,
      componentes : ehComponente
    ]
  ]
  
  //imprimir registroServiceLayer
  lote = ""
  lote = utilitariosInicioExercicio.enviaLoteServiceLayer(APIServiceLayer,registroServiceLayer,token,servicoServiceLayer,usuarioLogado)
  logExecucao = escreverLog(logExecucao,regContabil.conta.mascara,lote);
  lotesEnvioServiceLayer << lote;
  //suspender();
  return lotesEnvioServiceLayer
}

// alimenta o conta corrente do siconfi 4 - Financeiro por fonte
setSiconfiFinanceiroFonte = {regContabil,contaCorrenteSICONFI,mapLacamentosContasCorrentes,lotesEnvioServiceLayer,exercicio,token,usuarioLogado,servicoServiceLayer,APIServiceLayer,getLancamentosSaldosIniciais,logExecucao -> 
  
  dadosContaCorrente = [];
  ehGeraContaCorrente = false
  tipoLancamentoContaCorrente = ""
  if(regContabil.tipo == "C"){tipoLancamentoContaCorrente = "CREDITO"}else{tipoLancamentoContaCorrente = "DEBITO"}  
  dadosLancamento = getLancamentosSaldosIniciais.find{aux -> aux.content.contaContabil.id == regContabil.conta.id && aux.content.tipo.key == tipoLancamentoContaCorrente}
  idLancamento = dadosLancamento.idGerado.id;
  idContaCorrente = contaCorrenteSICONFI.idContaCorrente
  listaComponentes = contaCorrenteSICONFI.componentes // lista de componentes deste conta corrente. Utilizaremos ele no futuro;
  valorLancamentoContaCorrente = ""
  valorContaCorrente = ""
  // dados para compor o conta corrente a ser inserido
  idContaCorrente = contaCorrenteSICONFI.idContaCorrente
  // imprimir "*******************"
  // imprimir contaCorrenteSICONFI
  chave = [
    idConta: regContabil.conta.id,
    mascara : regContabil.conta.mascara,
    tipoLancamento : tipoLancamentoContaCorrente
  ];
  // imprimir chave
  // imprimir "*******************"
  //acessa os contas correntes 
  atributoFinanceiro = "";
  ehAtributo = true;
  arrayContaCorrentes = []
  if(mapLacamentosContasCorrentes[chave]){ arrayContaCorrentes  = mapLacamentosContasCorrentes[chave].listaContasCorrentes}
  if(arrayContaCorrentes){
    // pegando o conta corrente do atributo financeiro
    ehAtributoFinanc = arrayContaCorrentes.findAll{item -> item.lote == "PCASP" && item.descricao == "Indicador de superávit financeiro"}
    for(ehAtributoFinancAux in ehAtributoFinanc) {
      valorLancamentoContaCorrente = ehAtributoFinancAux.valor
      for(ehComponente in ehAtributoFinancAux.componentes){
        if(ehComponente.valor != "F"){ ehAtributo = false; continue;} // alimenta o conta corrente somente se o atributo for F
        atributoFinanceiro = ehComponente.valor
      }
    }
  }
  
  // pegando os recursos do conta corrente em questão
  if(ehAtributo){
    chave = [
      idConta: regContabil.conta.id,
      mascara : regContabil.conta.mascara,
      tipoLancamento : "CREDITO"
    ];
    arrayContaCorrentes  = []
    if(mapLacamentosContasCorrentes[chave]){ arrayContaCorrentes  = mapLacamentosContasCorrentes[chave].listaContasCorrentes}
    ehAtributoFinanc = arrayContaCorrentes.findAll{item -> item.lote == "Gerencial" && item.descricao == "Destinação de recurso"}
    for(ehAtributoFinancAux in ehAtributoFinanc) {
      valorLancamentoContaCorrente = ehAtributoFinancAux.valor
      for(ehComponente in ehAtributoFinancAux.componentes){
        if (ehComponente.posicao == 1) {
          recursosDePara = DeParaRecursosSICONFI(ehComponente.valor,natureza_juridica); // fazendo o de x para de recursos, para fechar com o recurso do SICONFI
          dadosContaCorrente << [
            atributo : atributoFinanceiro,
            numeroRecurso : recursosDePara,
            valorLancamento : valorLancamentoContaCorrente,
            tipoLancamento : "CREDITO"
          ]          
        }
      }
    }
    chave = [
      idConta: regContabil.conta.id,
      mascara : regContabil.conta.mascara,
      tipoLancamento : "DEBITO"
    ];
    arrayContaCorrentes  = []
    if(mapLacamentosContasCorrentes[chave]){ arrayContaCorrentes  = mapLacamentosContasCorrentes[chave].listaContasCorrentes}
    ehAtributoFinanc = arrayContaCorrentes.findAll{item -> item.lote == "Gerencial" && item.descricao == "Destinação de recurso"}
    for(ehAtributoFinancAux in ehAtributoFinanc) {
      valorLancamentoContaCorrente = ehAtributoFinancAux.valor
      for(ehComponente in ehAtributoFinancAux.componentes){
        if (ehComponente.posicao == 1) {
          recursosDePara = DeParaRecursosSICONFI(ehComponente.valor,natureza_juridica); // fazendo o de x para de recursos, para fechar com o recurso do SICONFI
          dadosContaCorrente << [
            atributo : atributoFinanceiro,
            numeroRecurso : recursosDePara,
            valorLancamento : valorLancamentoContaCorrente,
            tipoLancamento : "DEBITO"
          ]          
        }
      }
    }
    // interando sobre a lista de contas correntes que já formei para enviar os lancamentos e seus contas correntes.
    for(dadosCC in dadosContaCorrente) {
      ehComponente = [];
      // enviando os lancamentos de conta corrente
      for(cc in listaComponentes) {  
        valorContaCorrente = ""
        switch(cc.posicao) {
          case 1 : valorContaCorrente = dadosCC.atributo ; break;
          case 2 : valorContaCorrente = dadosCC.numeroRecurso ; break;
          default: ""
        }
        ehComponente << [
          componente : [
            id : Integer.valueOf(String.valueOf(cc.idComponente))
          ],
          valor : valorContaCorrente
        ];    
      }
      //imprimir "ehComponente : " + ehComponente
      registroServiceLayer = [
        idIntegracao : "1",
        content : [
          exercicio : exercicio ,
          saldoInicialItem : [ 
            id : idLancamento
          ],
          contaCorrente : [
            id : idContaCorrente
          ],
          tipo : dadosCC.tipoLancamento,
          valor : dadosCC.valorLancamento , // pegando o valor dentro da lista que contem os dados dos contas correntes. Essa lista foi criada dentro desse metodo.
          componentes : ehComponente
        ]
      ]
      
      //imprimir registroServiceLayer
      lote = ""
      lote = utilitariosInicioExercicio.enviaLoteServiceLayer(APIServiceLayer,registroServiceLayer,token,servicoServiceLayer,usuarioLogado)
      logExecucao = escreverLog(logExecucao,regContabil.conta.mascara,lote);
      lotesEnvioServiceLayer << lote;
    }
  }
  //suspender("4 - Financeiro por fonte");
  return lotesEnvioServiceLayer
}



// alimenta o conta corrente do siconfi 5 - Fonte de recursos
setSiconfiFonteRecurso = {regContabil,contaCorrenteSICONFI,mapLacamentosContasCorrentes,lotesEnvioServiceLayer,exercicio,token,usuarioLogado,servicoServiceLayer,APIServiceLayer,getLancamentosSaldosIniciais,logExecucao -> 
  
  tipoLancamentoContaCorrente = ""
  if(regContabil.tipo == "C"){tipoLancamentoContaCorrente = "CREDITO"}else{tipoLancamentoContaCorrente = "DEBITO"}  
  dadosLancamento = getLancamentosSaldosIniciais.find{aux -> aux.content.contaContabil.id == regContabil.conta.id && aux.content.tipo.key == tipoLancamentoContaCorrente}
  // imprimir "======================================"
  // imprimir dadosLancamento
  // imprimir "======================================"
  idLancamento = dadosLancamento.idGerado.id;
  idContaCorrente = contaCorrenteSICONFI.idContaCorrente
  idComponente = contaCorrenteSICONFI.componentes.idComponente.join(",")
  valorLancamentoContaCorrente = ""
  imprimir "////////////"
  imprimir mapLacamentosContasCorrentes
  imprimir "////////////"
  valorContaCorrente = ""
  // dados para compor o conta corrente a ser inserido
  idContaCorrente = contaCorrenteSICONFI.idContaCorrente
  imprimir "*******************"
  imprimir contaCorrenteSICONFI
  chave = [
    idConta: regContabil.conta.id,
    mascara : regContabil.conta.mascara,
    tipoLancamento : "CREDITO"
  ];
  imprimir "Chave :" + chave
  imprimir "*******************"

  dadosContaCorrente = []  
  // pegando os recursos do conta corrente em questão
  arrayContaCorrentes = []
  if(mapLacamentosContasCorrentes[chave]){ arrayContaCorrentes  = mapLacamentosContasCorrentes[chave].listaContasCorrentes}
  ehDestinacaoRecurso = arrayContaCorrentes.findAll{item -> item.lote == "Gerencial" && item.descricao == "Destinação de recurso"}
  //imprimir ehDestinacaoRecurso
  for(ehDestinacaoRecursoAux in ehDestinacaoRecurso) {
    valorLancamentoContaCorrente = ehDestinacaoRecursoAux.valor
    //imprimir "valorLancamentoContaCorrente : " + valorLancamentoContaCorrente
    for(ehComponente in ehDestinacaoRecursoAux.componentes){
      //imprimir "ehComponente : " + ehComponente
      if (ehComponente.posicao == 1) {
        recursosDePara = DeParaRecursosSICONFI(ehComponente.valor,natureza_juridica); // fazendo o de x para de recursos, para fechar com o recurso do SICONFI
        dadosContaCorrente << [
          tipoLancamento : "CREDITO",
          numeroRecurso : recursosDePara,
          valorLancamento : valorLancamentoContaCorrente
        ]          
      }
    }
  }
  // TESTANDO A PROXIMA CHAVE
  chave = [
    idConta: regContabil.conta.id,
    mascara : regContabil.conta.mascara,
    tipoLancamento : "DEBITO"
  ];
  imprimir "Chave :" + chave
  imprimir "*******************"
  // pegando os recursos do conta corrente em questão
  arrayContaCorrentes = []
  if(mapLacamentosContasCorrentes[chave]){ arrayContaCorrentes  = mapLacamentosContasCorrentes[chave].listaContasCorrentes}
  ehDestinacaoRecurso = arrayContaCorrentes.findAll{item -> item.lote == "Gerencial" && item.descricao == "Destinação de recurso"}
  //imprimir ehDestinacaoRecurso
  for(ehDestinacaoRecursoAux in ehDestinacaoRecurso) {
    valorLancamentoContaCorrente = ehDestinacaoRecursoAux.valor
    //imprimir "valorLancamentoContaCorrente : " + valorLancamentoContaCorrente
    for(ehComponente in ehDestinacaoRecursoAux.componentes){
      //imprimir "ehComponente : " + ehComponente
      if (ehComponente.posicao == 1) {
        recursosDePara = DeParaRecursosSICONFI(ehComponente.valor,natureza_juridica); // fazendo o de x para de recursos, para fechar com o recurso do SICONFI
        dadosContaCorrente << [
          tipoLancamento : "DEBITO",
          numeroRecurso : recursosDePara,
          valorLancamento : valorLancamentoContaCorrente
        ]          
      }
    }
  }

  // interando sobre a lista de contas correntes que já formei para enviar os lancamentos e seus contas correntes.
  for(dadosCC in dadosContaCorrente) {
    ehComponente = [];
    ehComponente << [
      componente : [
        id : Integer.valueOf(idComponente)
      ],
      valor : dadosCC.numeroRecurso
    ];    
    imprimir "ehComponente : " + ehComponente
    registroServiceLayer = [
      idIntegracao : "1",
      content : [
        exercicio : exercicio ,
        saldoInicialItem : [ 
          id : idLancamento
        ],
        contaCorrente : [
          id : idContaCorrente
        ],
        tipo : dadosCC.tipoLancamento,
        valor : dadosCC.valorLancamento , // pegando o valor dentro da lista que contem os dados dos contas correntes. Essa lista foi criada dentro desse metodo.
        componentes : ehComponente
      ]
    ];
    
    // envio do lote, e alimentação dos log's
    lote = ""
    lote = utilitariosInicioExercicio.enviaLoteServiceLayer(APIServiceLayer,registroServiceLayer,token,servicoServiceLayer,usuarioLogado)
    logExecucao = escreverLog(logExecucao,regContabil.conta.mascara,lote);
    lotesEnvioServiceLayer << lote;
    
  }
  // imprimir lotesEnvioServiceLayer
  // suspender();
  return lotesEnvioServiceLayer
}

// alimenta o conta corrente do siconfi 8 - Financeiro por fonte mais dívida consolidada
setSiconfiDividaConsolidada = { regContabil,contaCorrenteSICONFI,mapLacamentosContasCorrentes,lotesEnvioServiceLayer,exercicio,token,usuarioLogado,servicoServiceLayer,APIServiceLayer,getLancamentosSaldosIniciais,logExecucao -> 
  tipoLancamentoContaCorrente = ""
  dadosContaCorrente = []; 
  if(regContabil.tipo == "C"){tipoLancamentoContaCorrente = "CREDITO"}else{tipoLancamentoContaCorrente = "DEBITO"}  
  dadosLancamento = getLancamentosSaldosIniciais.find{aux -> aux.content.contaContabil.id == regContabil.conta.id && aux.content.tipo.key == tipoLancamentoContaCorrente}
  idLancamento = dadosLancamento.idGerado.id;
  idContaCorrente = contaCorrenteSICONFI.idContaCorrente
  listaComponentes = contaCorrenteSICONFI.componentes
  valorLancamentoContaCorrente = ""
  valorContaCorrente = ""
  // dados para compor o conta corrente a ser inserido
  // idContaCorrente = contaCorrenteSICONFI.idContaCorrente
  // imprimir "*******************"
  // imprimir contaCorrenteSICONFI
  chave = [
    idConta: regContabil.conta.id,
    mascara : regContabil.conta.mascara,
    tipoLancamento : tipoLancamentoContaCorrente
  ];
  // imprimir chave
  // imprimir "*******************"
  //acessa os contas correntes 
  atributoFinanceiro = "";
  ehAtributo = true;
  arrayContaCorrentes = [];
  if(mapLacamentosContasCorrentes[chave]){ arrayContaCorrentes  = mapLacamentosContasCorrentes[chave].listaContasCorrentes}
  if(arrayContaCorrentes){
    // pegando o conta corrente do atributo financeiro
    ehAtributoFinanc = arrayContaCorrentes.findAll{item -> item.lote == "PCASP" && item.descricao == "Indicador de superávit financeiro"}
    for(ehAtributoFinancAux in ehAtributoFinanc) {
      valorLancamentoContaCorrente = ehAtributoFinancAux.valor
      for(ehComponente in ehAtributoFinancAux.componentes){
        if(ehComponente.valor != "F"){ ehAtributo = false; continue;} // alimenta o conta corrente somente se o atributo for F
        atributoFinanceiro = ehComponente.valor
      }
    }
  }
  // pegando os recursos do conta corrente em questão
  if(ehAtributo){
    for(tipoLancamento in ["DEBITO","CREDITO"]) {  
      chave = [
        idConta: regContabil.conta.id,
        mascara : regContabil.conta.mascara,
        tipoLancamento : tipoLancamento
       ];
      arrayContaCorrentes = []
      if(mapLacamentosContasCorrentes[chave]){ arrayContaCorrentes  = mapLacamentosContasCorrentes[chave].listaContasCorrentes}
      ehAtributoFinanc = arrayContaCorrentes.findAll{item -> item.lote == "Gerencial" && item.descricao == "Destinação de recurso"}
      for(ehAtributoFinancAux in ehAtributoFinanc) {
        valorLancamentoContaCorrente = ehAtributoFinancAux.valor
        for(ehComponente in ehAtributoFinancAux.componentes){
          if (ehComponente.posicao == 1) {
            recursosDePara = DeParaRecursosSICONFI(ehComponente.valor,natureza_juridica); // fazendo o de x para de recursos, para fechar com o recurso do SICONFI
            dadosContaCorrente << [
              atributo : atributoFinanceiro,
              divida : "1",
              numeroRecurso : recursosDePara,
              valorLancamento : valorLancamentoContaCorrente,
              tipoLancamento : tipoLancamento
            ]          
          }
        }
      }
    }
    // interando sobre a lista de contas correntes que já formei para enviar os lancamentos e seus contas correntes.
    for(dadosCC in dadosContaCorrente) {
      ehComponente = [];
      // enviando os lancamentos de conta corrente
      for(cc in listaComponentes) {  
        valorContaCorrente = ""
        switch(cc.posicao) {
          case 1 : valorContaCorrente = dadosCC.atributo ; break;
          case 2 : valorContaCorrente = dadosCC.divida ; break;
          case 3 : valorContaCorrente = dadosCC.numeroRecurso ; break;
          default: ""
        }
        ehComponente << [
          componente : [
            id : Integer.valueOf(String.valueOf(cc.idComponente))
          ],
          valor : valorContaCorrente
        ];    
      }
      //imprimir "ehComponente : " + ehComponente
      
      registroServiceLayer = [
        idIntegracao : "1",
        content : [
          exercicio : exercicio ,
          saldoInicialItem : [ 
            id : idLancamento
          ],
          contaCorrente : [
            id : idContaCorrente
          ],
          tipo : dadosCC.tipoLancamento,
          valor : dadosCC.valorLancamento , // pegando o valor dentro da lista que contem os dados dos contas correntes. Essa lista foi criada dentro desse metodo.
          componentes : ehComponente
        ]
      ];
      
      // envio do lote, e alimentação dos log's
      lote = ""
      lote = utilitariosInicioExercicio.enviaLoteServiceLayer(APIServiceLayer,registroServiceLayer,token,servicoServiceLayer,usuarioLogado)
      logExecucao = escreverLog(logExecucao,regContabil.conta.mascara,lote);
      lotesEnvioServiceLayer << lote;
    }
  } 
  //  suspender("8 - Divida");
  return lotesEnvioServiceLayer
}


// alimenta o conta corrente do siconfi 9 - Restos a Pagar
setSiconfiRestosPagar = { regContabil,contaCorrenteSICONFI,mapLacamentosContasCorrentes,lotesEnvioServiceLayer,exercicio,token,usuarioLogado,servicoServiceLayer,APIServiceLayer,getLancamentosSaldosIniciais,logExecucao ->
  criterioAuxiliar = "";
  imprimir "-------------------------"
  imprimir "Dados do Resto a Pagar"
  // pega a mascara da conta para ver qual tratamento será feito para resgatar os contas correntes
  mascaraConta = regContabil.conta.mascara;
  imprimir "mascaraConta : " + mascaraConta;
  mapEmpenhos = "";
  switch(mascaraConta) {
    case {it.expressao(~/^5312|^6311/).encontrouPadrao() == true} : 
      criterioAuxiliar = " and anoOrigemRestosPagar < ${(exercicio -1)} and valorInscritoRestosPagarNaoProcessados > 0" 
    mapEmpenhos = getEmpenhosRestos(entidade, exercicio, criterioAuxiliar, "RP_NAO_PROCESSADOS_EXERCICIOS_ANTERIORES")  
    break;
    case {it.expressao(~/^5317|^63171/).encontrouPadrao() == true} : 
      criterioAuxiliar = " and anoOrigemRestosPagar = ${(exercicio -1)} and valorInscritoRestosPagarNaoProcessados > 0"
    mapEmpenhos = getEmpenhosRestos(entidade, exercicio, criterioAuxiliar, "RP_NAO_PROCESSADOS_INSCRICAO_EXERCICIO")  
    break;
    case {it.expressao(~/^5322|^6321/).encontrouPadrao() == true} : 
      criterioAuxiliar = " and anoOrigemRestosPagar < ${(exercicio -1)} and valorInscritoRestosPagarProcessados > 0" 
    mapEmpenhos = getEmpenhosRestos(entidade, exercicio, criterioAuxiliar, "RP_PROCESSADOS_EXERCICIOS_ANTERIORES") 
    break;
    case {it.expressao(~/^5327|^6327/).encontrouPadrao() == true} : 
      criterioAuxiliar = " and anoOrigemRestosPagar = ${(exercicio -1)} and valorInscritoRestosPagarProcessados > 0" 
    mapEmpenhos = getEmpenhosRestos(entidade, exercicio, criterioAuxiliar, "RP_PROCESSADOS_INSCRICAO_EXERCICIO") 
    break;
    default : "" 
  }
  imprimir mapEmpenhos
  
  // começando a montar o conta corrente
  
  tipoLancamentoContaCorrente = ""
  dadosContaCorrente = []; 
  if(regContabil.tipo == "C"){tipoLancamentoContaCorrente = "CREDITO"}else{tipoLancamentoContaCorrente = "DEBITO"}  
  dadosLancamento = getLancamentosSaldosIniciais.find{aux -> aux.content.contaContabil.id == regContabil.conta.id && aux.content.tipo.key == tipoLancamentoContaCorrente}
  idLancamento = dadosLancamento.idGerado.id;
  idContaCorrente = contaCorrenteSICONFI.idContaCorrente
  listaComponentes = contaCorrenteSICONFI.componentes
  valorLancamentoContaCorrente = ""
  valorContaCorrente = ""
  // dados para compor o conta corrente a ser inserido
  idContaCorrente = contaCorrenteSICONFI.idContaCorrente
  
  imprimir "*******************"
  imprimir contaCorrenteSICONFI
  imprimir "*******************"
  
  // acassando os dados do mapa de empenhos para buscar os dados para o conta corrente de restos.
  for(regEmpenhos in mapEmpenhos) {
    // criando a funcional (função + subFunção)
    funcional = Caracteres.direita(("00" + regEmpenhos.key.funcao),2) + Caracteres.direita(("000" + regEmpenhos.key.subFuncao),3);
    // interando sobre a lista de contas correntes que já formei para enviar os lancamentos e seus contas correntes.
    ehComponente = [];
    // enviando os lancamentos de conta corrente
    for(cc in listaComponentes) {  
      valorContaCorrente = ""
      switch(cc.posicao) {
        case 1 : valorContaCorrente = funcional; break;
        case 2 : valorContaCorrente = regEmpenhos.key.recurso ; break;
        case 3 : valorContaCorrente = regEmpenhos.key.complementoFD ; break;
        case 4 : valorContaCorrente = regEmpenhos.key.naturezaDespesa ; break;
        case 5 : valorContaCorrente = regEmpenhos.key.anoResto ; break;
        default: ""
      }
      ehComponente << [
        componente : [
          id : Integer.valueOf(String.valueOf(cc.idComponente))
        ],
        valor : String.valueOf(valorContaCorrente)
      ];    
    }
    
    //imprimir "ehComponente : " + ehComponente
    registroServiceLayer = [
      idIntegracao : "1",
      content : [
        exercicio : exercicio,
        saldoInicialItem : [ 
          id : idLancamento
        ],
        contaCorrente : [
          id : Integer.valueOf(String.valueOf(idContaCorrente))
        ],
        tipo : tipoLancamentoContaCorrente,
        valor : regEmpenhos.value.valorResto, // pegando o valor dentro da lista que contem os dados dos contas correntes. Essa lista foi criada dentro desse metodo.
        componentes : ehComponente
      ]
    ];
    // envio do lote, e alimentação dos log's
    lote = ""
    lote = utilitariosInicioExercicio.enviaLoteServiceLayer(APIServiceLayer,registroServiceLayer,token,servicoServiceLayer,usuarioLogado)
    logExecucao = escreverLog(logExecucao,regContabil.conta.mascara,lote);
    lotesEnvioServiceLayer << lote;
  }
  
  //imprimir lotesEnvioServiceLayer
  //suspender("9 - Restos a Pagar");
  return   lotesEnvioServiceLayer
}

// {
//   "idIntegracao": "1",
//   "content": {
//     "exercicio": 2019,
//     "saldoInicialItem": {
//       "id": 14524
//     },
//     "contaCorrente": {
//       "id": 3961
//     },
//     "tipo": "DEBITO",
//     "valor": 500,
//     "componentes": [{
//         "componente": {
//           "id": 4155
//         },
//         "valor": "F"
//       }
//     ]
//   }
// }


// gera os dados dos contas correntes
contasCorrentesContas = contasCorrenteMascaras(entidade,exercicio,idPlanoContas);

// fonte de dados do balancete mensal da escrituração por conta corrente
fonteBalanceteContaCorrente = Dados.contabilidade.v1.balanceteMensalContaCorrente
// campos da fonte de dados
camposBalanceteContaCorrente = "conta(id,mascara,mascaraFormatada,mascaraReduzida,mascaraReduzidaFormatada,descricao,tipo,nivel),";
camposBalanceteContaCorrente += "contaCorrente(lote,descricao),";
camposBalanceteContaCorrente += "contaCorrente.componentes(posicao,propriedade,valor),";
camposBalanceteContaCorrente += "mes,identificacao,valorDebito,valorCredito";
imprimir camposBalanceteContaCorrente
// criterio para uso na fonte de dados
criterioBalanceteContaCorrente  = "identificacao.tipo = 'I' and entidade.id = $entidade and exercicio.ano = $exercicio"; //and conta.id in (539093,539096)
if(contasReprocessa){criterioBalanceteContaCorrente += " and conta.id in ($contasReprocessa)"}

imprimir criterioBalanceteContaCorrente
// ordenação da fonte de dados
ordebacaoBalanceteContaCorrente = "conta.mascara asc"
imprimir ordebacaoBalanceteContaCorrente
// montagem dos parâmetros obrigatórios da fonte
parametrosAux = [exercicio:exercicio, 
                 entidadeId:entidade, 
                 configuracaoPlanoContasId:idPlanoContas]
// criando a requisição de busca da fonte
fonteBalanceteContaCorrente = fonteBalanceteContaCorrente.busca(campos:camposBalanceteContaCorrente,criterio:criterioBalanceteContaCorrente,ordenacao: ordebacaoBalanceteContaCorrente, parametros:parametrosAux);
// cria o mapa que ficará reponsável por acumular os saldos e os contas correntes.
mapLacamentosContasCorrentes = [:]
// percorrendo os registros da fonte de dados para calcular o saldo dos contas correntes
for(regContabil in fonteBalanceteContaCorrente){ 
  
  // validações para alimentar o map
  valores = [valorDebito : regContabil.valorDebito , valorCredito : regContabil.valorCredito]
  ehLancDobrado = false;
  switch(valores) {
    case {it -> it.valorDebito > 0 && it.valorCredito > 0} : 
      ehLancDobrado = true  
    break;
    case {it -> it.valorDebito > 0 } : 
      valor = regContabil.valorDebito  
    tipoLancamento = "DEBITO"
    break;
    default: 
      valor = regContabil.valorCredito
    tipoLancamento = "CREDITO"
    ; 
      }
  
  listaContaCorrente  = [];
  auxComponente = [];
  // adicona os componentes ao conta corrente.
  for(componente in regContabil.contaCorrente.componentes){
    auxComponente << [ 
      posicao : componente.posicao,
      propriedade : componente.propriedade,
      valor : componente.valor
    ]
  }
  
  if(!ehLancDobrado){
    listaContaCorrente  = [];
    chave = [
      idConta: regContabil.conta.id,
      mascara : regContabil.conta.mascara,
      tipoLancamento : tipoLancamento
    ];
    if(mapLacamentosContasCorrentes[chave]){
      // adiciona os itens na lista de lancamentos
      listaContaCorrente  = [
        lote : regContabil.contaCorrente.lote,
        descricao : regContabil.contaCorrente.descricao,
        //tipoLancamento : tipoLancamento, 
        valor : valor , 
        componentes : auxComponente
      ];
      mapLacamentosContasCorrentes[chave]  << [
        listaContasCorrentes : mapLacamentosContasCorrentes[chave].listaContasCorrentes << listaContaCorrente
      ]
    }else{
      // adiciona os itens na lista de lancamentos
      listaContaCorrente  << [
        lote : regContabil.contaCorrente.lote,
        descricao : regContabil.contaCorrente.descricao,
        //tipoLancamento : tipoLancamento, 
        valor : valor , 
        componentes : auxComponente
      ];
      mapLacamentosContasCorrentes[chave]  = [
        listaContasCorrentes : listaContaCorrente
      ]
    }
  }else{
    // lancamento 1 
    listaContaCorrente  = [];
    chave = [
      idConta: regContabil.conta.id,
      mascara : regContabil.conta.mascara,
      tipoLancamento : "DEBITO"
    ];
    if(mapLacamentosContasCorrentes[chave]){
      // adiciona os itens na lista de lancamentos
      listaContaCorrente  = [
        lote : regContabil.contaCorrente.lote,
        descricao : regContabil.contaCorrente.descricao,
        //tipoLancamento : tipoLancamento, 
        valor : regContabil.valorDebito , 
        componentes : auxComponente
      ];
      mapLacamentosContasCorrentes[chave]  << [
        listaContasCorrentes : mapLacamentosContasCorrentes[chave].listaContasCorrentes << listaContaCorrente
      ]
    }else{
      listaContaCorrente  = [];
      // adiciona os itens na lista de lancamentos
      listaContaCorrente  << [
        lote : regContabil.contaCorrente.lote,
        descricao : regContabil.contaCorrente.descricao,
        //tipoLancamento : tipoLancamento, 
        valor : regContabil.valorDebito , 
        componentes : auxComponente
      ];
      mapLacamentosContasCorrentes[chave]  = [
        listaContasCorrentes : listaContaCorrente
      ]
    }
    // lancamento 2
    chave = [
      idConta: regContabil.conta.id,
      mascara : regContabil.conta.mascara,
      tipoLancamento : "CREDITO"
    ];
    if(mapLacamentosContasCorrentes[chave]){
      listaContaCorrente  = [];
      // adiciona os itens na lista de lancamentos
      listaContaCorrente  = [
        lote : regContabil.contaCorrente.lote,
        descricao : regContabil.contaCorrente.descricao,
        //tipoLancamento : tipoLancamento, 
        valor : regContabil.valorCredito , 
        componentes : auxComponente
      ];
      mapLacamentosContasCorrentes[chave]  << [
        listaContasCorrentes : mapLacamentosContasCorrentes[chave].listaContasCorrentes << listaContaCorrente
      ]
    }else{
      listaContaCorrente  = [];
      // adiciona os itens na lista de lancamentos
      listaContaCorrente  << [
        lote : regContabil.contaCorrente.lote,
        descricao : regContabil.contaCorrente.descricao,
        //tipoLancamento : tipoLancamento, 
        valor : regContabil.valorCredito , 
        componentes : auxComponente
      ];
      mapLacamentosContasCorrentes[chave]  = [
        listaContasCorrentes : listaContaCorrente
      ]
    }
  }
}

/*
CHAMANDO A FUNÇÃO QUE IRÁ TRAZER TODOS OS DADOS DE LANCAMENTOS DE SALDO INICIAL FEITOS NO INICIO DO EXERCICIO
*/
getLancamentosSaldosIniciais = getRegistrosSaldosIniciais(token,exercicio,idPlanoContas,idFaseSaldoInicial);

// chamada da fonte de registro contabil 
// campos
camposRegContabil = "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel)," 
camposRegContabil += "exercicio(ano),"
camposRegContabil += "entidade(id),"
camposRegContabil += "registroContabilId, historico, identificacao, tipo, data, valor";
// criterio
criterioRegContabil = "entidade.id = $entidade"
criterioRegContabil += " and exercicio.ano = $exercicio"
criterioRegContabil += " and identificacao.tipo = 'I'"; //and conta.id in (539093,539096)
if(contasReprocessa){criterioRegContabil += " and conta.id in ($contasReprocessa)"}
parametrosRegContabil = [
  exercicio : exercicio,
  entidadeId : entidade,
  configuracaoPlanoContasId : idPlanoContas
]
imprimir "camposRegContabil: " + camposRegContabil
imprimir "criterioRegContabil: " + criterioRegContabil
imprimir "parametrosRegContabil: " + parametrosRegContabil
// CAMADA PRINCIPAL, ELA SERÁ RESPONSAVEL POR CHAMAR A FONTE DE DADOS DE REGISTRO CONTABIL PARA VERIFICAR OS LANCAMENTOS DE SALDO INICIAL
fonteRegistroContabil = Dados.contabilidade.v1.registroContabil
fonteRegistroContabil = fonteRegistroContabil.busca(campos:camposRegContabil,criterio:criterioRegContabil,parametros: parametrosRegContabil)
percorrer(fonteRegistroContabil) { regContabil ->
  imprimir "regContabil: " + regContabil
  ehReduzida = getMascaraReduzida(regContabil.conta.mascara,contasCorrentesContas);
  // caso o conta corrente não exista para conta em questão continuamos;
  if(!ehReduzida){continuar();}
  imprimir ehReduzida + " >> " + regContabil.conta.mascara
  contaCorrenteSICONFI = contasCorrentesContas.find{ it.mascaraReduzida == ehReduzida }
  // imprimir contaCorrenteSICONFI
  // imprimir regContabil.contasCorrentes
  // imprimir contaCorrenteSICONFI.descricaoContaCorrente
  
  // chama as funções de acordo com o conta corrente;
  imprimir "contaCorrenteSICONFI.descricaoContaCorrente: " + contaCorrenteSICONFI.descricaoContaCorrente
  switch(contaCorrenteSICONFI.descricaoContaCorrente){
    case "2-Atributos do Superávit Financeiro": 
    imprimir "--------------------------------------------------"
    imprimir "2-Atributos do Superávit Financeiro"
    setSiconfiSupevitFinanceiro(regContabil,contaCorrenteSICONFI,mapLacamentosContasCorrentes,lotesEnvioServiceLayer,exercicio,token,usuarioLogado,servicoServiceLayer,APIServiceLayer,getLancamentosSaldosIniciais,logExecucao); 
    imprimir "--------------------------------------------------"
    break;
    case "4-Financeiro por fonte": 
    imprimir "--------------------------------------------------"
    imprimir "4-Financeiro por fonte"
    setSiconfiFinanceiroFonte(regContabil,contaCorrenteSICONFI,mapLacamentosContasCorrentes,lotesEnvioServiceLayer,exercicio,token,usuarioLogado,servicoServiceLayer,APIServiceLayer,getLancamentosSaldosIniciais,logExecucao); 
    imprimir "--------------------------------------------------"
    break;
    case "5-Fonte de recursos": 
    imprimir "--------------------------------------------------"
    imprimir "5-Fonte de recursos"
    setSiconfiFonteRecurso(regContabil,contaCorrenteSICONFI,mapLacamentosContasCorrentes,lotesEnvioServiceLayer,exercicio,token,usuarioLogado,servicoServiceLayer,APIServiceLayer,getLancamentosSaldosIniciais,logExecucao); 
    imprimir "--------------------------------------------------"
    break;
    // case "6-Célula da Receita ": imprimir "meu conta corrente é 6-Célula da Receita "; break;
    // case "7-Célula da Despesa": imprimir "meu conta corrente é 7-Célula da Despesa"; break;
    case "8-Financeiro por fonte mais dívida consolidada": 
    imprimir "--------------------------------------------------"
    imprimir "8-Financeiro por fonte mais dívida consolidada"
    setSiconfiDividaConsolidada(regContabil,contaCorrenteSICONFI,mapLacamentosContasCorrentes,lotesEnvioServiceLayer,exercicio,token,usuarioLogado,servicoServiceLayer,APIServiceLayer,getLancamentosSaldosIniciais,logExecucao); 
    imprimir "--------------------------------------------------"
    break;
    case "9-Restos a Pagar": 
    imprimir "--------------------------------------------------"
    imprimir "9-Restos a Pagar"
    setSiconfiRestosPagar(regContabil,contaCorrenteSICONFI,mapLacamentosContasCorrentes,lotesEnvioServiceLayer,exercicio,token,usuarioLogado,servicoServiceLayer,APIServiceLayer,getLancamentosSaldosIniciais,logExecucao); 
    imprimir "--------------------------------------------------"
    break;
    default:""   
  }
  imprimir "**************"
  //  imprimir lotesEnvioServiceLayer
  //  suspender();
}

// imprimir "Enviando Lotes para Escrituração.."
// escrituraLancamentoSaldoAbertura(getLancamentosSaldosIniciais,exercicio,token,usuarioLogado);
// imprimir "Fim da Escrituração!"


imprimir lotesEnvioServiceLayer
Resultado.arquivo(logExecucao)     



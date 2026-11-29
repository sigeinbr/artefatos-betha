DexParaNaturezaDespesa = { natureza_despesa -> 
  natureza_despesa_aux = ""
  // Camada 1 (válido p/ todas UFs): NDs "Modalidade" e seus "Elementos genéricos"
  switch(natureza_despesa) {
	case ~/^31[378]0.*|^319[0156].*|^329[056].*|^332[02].*|^333[01256].*/:
	case ~/^334[01256].*|^33[56]0.*|^337[0256].*|^33[89]0.*|^339[13456].*|^4422.*/:
	case ~/^44[34][01256].*|^44[257]0.*|^447[256].*|^44[89]0.*|^4491.*|^449[56].*|^453[12].*|^4542.*|^45[79]0.*|^459[156].*|^469[056].*/:
		natureza_despesa_aux = natureza_despesa.esquerda(4) + "0000"
  }

  // Camada 2 (válido p/ todas UFs): NDs "Modalidade" e "Elemento" de último nível no siconfi
  switch(natureza_despesa) {	
	case ~/^31(2[02]|3[1256]|4[01256]|[56]0|67|7[123456]|9[349]).*/:
	case ~/^32(2[02]|3[01256]|4[01256]|[56]0|67|7[0123456]|80|9[1349]).*/:
	case ~/^33(7[134]|9[29]).*|^44(60|7[134]|99).*|^45(2[02]|3[56]|4[156]|60|7[123456]|80|9[349]).*/:
	case ~/^46(2[02]|3[01256]|4[01256]|[56]0|67|7[0123456]|80|9[1349]).*/:
		natureza_despesa_aux = natureza_despesa.esquerda(4) + "0000"
		break
	case ~/^31[37]0(41|99).*|^3180(04|99).*|^3190(67|99).*|^3191(04|99).*|^319[56](0[47]|1[136]|67|9[1269]).*|^32909[1239].*/:
	case ~/^3295(2[12]|9[29]).*|^3296(2[12]|9[29]).*|^3320(41|99).*|^3322(14|3[0569]|99).*|^3330([4]1|9[239]).*|^3331(41|9[29]).*/:
	case ~/^3332(1[48]|[23]0|3[23569]|47|9[239]).*|^3335(41|9[29]).*|^3336(41|9[29]).*|^3340([48]1|9[1239]).*/:
	case ~/^3341(41|9[29]).*|^3342(1[48]|3[023569]|47|9[239]).*|^334[56](41|9[129]).*|^3350(1[48]|20|3[01356]|4[17]|9[29]).*/:
	case ~/^3360(45|9[29]).*|^3367(45|8[23]).*|^3370(41|99).*|^3372(39|99).*|^337[56](41|99).*|^3380(04|14|3[0345679]|41|9[29]).*/:
	case ~/^3390(04|1[4589]|2[06789]|3[134578]|4[15679]|5[3456789]|67|9[5689]).*/:
	case ~/^3391(2[89]|3[01259]|4[07]|62|9[36789]).*|^3394(3[029]|99).*|^3395(0[48]|1[48]|[23]0|3[123456789]|4[156789]|67|9[12369]).*/:
	case ~/^3396(0[48]|1[48]|[23]0|3[123456789]|4[156789]|67|9[12369]).*|^4420(4[12]|99).*|^4422(5[12]|9[239]).*|^4430(4[12]|99).*/:
	case ~/^4431(4[12]|9[29]).*|^4432(20|5[12]|9[239]).*|^443[56](4[12]|9[29]).*|^444[01](4[12]|9[29]).*|^4442(14|5[12]|9[29]).*/:
	case ~/^444[56](4[12]|9[29]).*|^4450(14|3[069]|4[127]|5[12]|99).*|^44678[23].*|^4470(4[12]|99).*|^4472(51|99).*|^4475(4[12]|99).*/:
	case ~/^4476(4[12]|99).*|^4480(4[12]|5[12]|99).*|^4490(04|1[4578]|20|3[35679]|4[07]|61|9[1359]).*|^4491(39|47|5[12]|9[19]).*/:
	case ~/^449[34](5[12]|99).*|^4495(5[12]|61|9[1239]).*|^4496(5[12]|61|9[1239]).*|^453[01](4[12]|99).*|^4532(6[1456]|99).*/:
	case ~/^454(04[12]|099|26[46]|299).*|^4550(42|66|99).*|^45678[23].*|^4570(4[12]|99).*|^4590(27|6[1234567]|84|9[139]).*/:
	case ~/^4591(47|6[1256]|84|9[129]).*|^459[56](6[17]|9[1239]).*|^4690(75|9[1239]).*|^4695(7[17]|9[1239]).*|^4696(7[17]|9[1239]).*/:
		natureza_despesa_aux = natureza_despesa.esquerda(6) + "00"
		break
  
	case ~/^9999.*/:
		natureza_despesa_aux = natureza_despesa.esquerda(4) + "9999"
  		break
   case ~/^999.*/:
		natureza_despesa_aux = natureza_despesa.esquerda(3) + "99999"
  }

  // Camada 3 (válido p/ todas UFs): NDs "Elemento" e seus encaixes genéricos no SICONFI
  switch(natureza_despesa) {	
	case ~/^33[345]041.*|^335092.*|^337239.*|^3390(04|1[48]|3[13457]|4[679]|98).*/:
		natureza_despesa_aux = natureza_despesa.esquerda(6) + "00"
		break
	case ~/^3393[47]0.*/:
		natureza_despesa_aux = "33939900"
		break
	case ~/^319005.*/:
		natureza_despesa_aux = "31909900"
		break
    case ~/^339005.*/:
		natureza_despesa_aux = "33909900"
		break
	case ~/^319093.*/:
		natureza_despesa_aux = "31909900"
		break
	case ~/^3190(0[1345]|1[136]|9[14]).*|^3191(13|92).*|^32902[12].*|^3350(39|43).*|^3390(0[68]|3[0269]|4[08]|9[123]).*|^339192.*|^4490(5[12]|92).*|^469071.*|^333081.*|^339339.*|^339330.*|^449030.*/:
		natureza_despesa_aux = natureza_despesa.esquerda(6) + "99"
  }

  //está fora do case para poder atender as duas regras (4493 e 449351)
  if (natureza_despesa.expressao(~/^4493.*/).encontrouPadrao() == true){
  	natureza_despesa_aux = natureza_despesa.esquerda(4) + "9900"
  }

  if (natureza_despesa.expressao(~/^3391(39|47).*|^443042.*|^44504[12].*|^4490(3[59]|40|61|93).*|^449351.*|^319104.*/).encontrouPadrao() == true){
  	natureza_despesa_aux = natureza_despesa.esquerda(6) + "00"
  }

  // Camada 4 (válido p/ UF): NDs c/ de-para definido
  switch(natureza_despesa) {
	case ~/^31900(10[16]|301).*|^319011(0[157]|3[137]|4[2345]|5[0]).*|^31901(30[12]|644).*|^31909216.*|^31911302.*/:
	case ~/^32902101.*|^33900801.*|^339030(0[19]|1[01467]|2[038]|3[569]).*|^339036(0[7]|2[3]|3[0245]|4[56]).*|^339039(1[7]|4[347]|5[03]|65|7[0278]|90).*|^449030(0[9]|1[0]|3[56]).*/:
	case ~/^339092(1[48]|3[029]|40|47|93).*|^3390930[123].*|^449051(80|91).*|^4690710[12].*|^4490(5208|5248|5252|9252).*|^33903950.*|^33933009.*|^339330(1[01]|35|36).*/:
		natureza_despesa_aux = natureza_despesa.esquerda(8)
		break
  
	case ~/^31911303.*|^31911314.*/:
		natureza_despesa_aux = "31911308"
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
		break
    case ~/^33900802.*/: 
        natureza_despesa_aux = "33900853"
		break
    case ~/^33903022.*/: 
        natureza_despesa_aux = "33903021"
		break
    case ~/^31901151.*/: 
        natureza_despesa_aux = "31901152"
		break
    case ~/^33900807.*/: 
        natureza_despesa_aux = "33900856"
		break
    case ~/^31900404.*/: 
        natureza_despesa_aux = "31900415"
		break
    case ~/^33504301.*/: 
        natureza_despesa_aux = "33504307"
		break  
    case ~/^33504302.*/: 
        natureza_despesa_aux = "33504306"
		break
    case ~/^33903926.*/: 
        natureza_despesa_aux = "33903932"
  		break
    case ~/^33670000.*/: 
        natureza_despesa_aux = "33678300"
  		break
    case ~/^45670000.*/: 
        natureza_despesa_aux = "45678300"
  		break
    case ~/^779900.*/: 
        natureza_despesa_aux = "99999999"
		break  
  }

  // Camada 5 (válido p/ UF): Novas NDs inseridas em 2022/2023
  if (Caracteres.esquerda(""+natureza_despesa, 8) in ["33903007","44905242"]) {
    natureza_despesa_aux = natureza_despesa.esquerda(8)
  }
    
  if (Caracteres.esquerda(""+natureza_despesa, 6) in ["319008","319086","319108","319186","339062","339186"]) {
    natureza_despesa_aux = natureza_despesa.esquerda(6) + "00"
  }
  
  if (Caracteres.esquerda(""+natureza_despesa, 8) in ["33903925","33909134","33913925","33913999"]) {
    natureza_despesa_aux = natureza_despesa.esquerda(8)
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

utilitariosCloud = Scripts.utilitarios_contabil_cloud.importar(); // importanto componente utilitários cloud
utilitariosInicioExercicio = Scripts.utilitarios_encerramento_inicio_exercicio.importar(); // importanto componente utilitários inicio encerramento 
entidade = parametros.entidade.selecionado.valor;
exercicio = parametros.exercicio.valor;
tokenAux = parametros.token.valor;
token = "Bearer " + tokenAux; 
idPlanoContas = utilitariosCloud.getPlanoContas(entidade,exercicio);
lotesEnvioServiceLayer = []; // array que controla o envio de lotes para o service layer
contasReprocessa = parametros.contas?.selecionados?.valor?:nulo;
if(contasReprocessa){contasReprocessa = contasReprocessa.join(",")};
  

//entidade = 2145; // camara de lajeado grande
//entidade = 32; // prefeitura de jaragua
//entidade = 249; // meio ambiente de jaragua 
//exercicio = 2019;
//tokenAux = "<REDIGIDO>"; // prefeitura de jaragua 
//tokenAux = "<REDIGIDO>"; // meio ambiente valido  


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
natureza_juridica = "1000" // natureza juridica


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
  camposEmpenho += "empenho.recursoVinculo.recurso(id,numero,descricao),empenho.id,recursoEmpenho.numero,empenho.recursoVinculoDetalhamento.recurso.numero"
  
  // criterio de busca
  criterioRestos = "tipoRegistro = 'RESTO' and exercicio.ano = $exercicio and entidade.id = $entidade"
  criterioRestos += criterioAuxiliar;
  //imprimir "Criterios de Restos a Pagar: "
  //imprimir criterioRestos
    
  // imprimir camposEmpenho
  // imprimir criterioRestos
  // formando requisição
  fonteEmpenho = fonteEmpenho.busca(campos:camposEmpenho,criterio:criterioRestos);
  mapEmpenhos = [:] // mapa para guardar os empenhos referentes ao conta corrente desejado
  for(regEmpenho in fonteEmpenho) {   
    valorLancamento = 0.00;
    switch(consideraValorResto) {
      case "RP_NAO_PROCESSADOS_EXERCICIOS_ANTERIORES" : valorLancamento = regEmpenho.valorInscritoRestosPagarNaoProcessados ; break;
      case "RP_NAO_PROCESSADOS_INSCRICAO_EXERCICIO"   : valorLancamento = regEmpenho.valorInscritoRestosPagarNaoProcessados ; break;
      case "RP_PROCESSADOS_EXERCICIOS_ANTERIORES"     : valorLancamento = regEmpenho.valorInscritoRestosPagarProcessados    ; break;
      case "RP_PROCESSADOS_INSCRICAO_EXERCICIO"       : valorLancamento = regEmpenho.valorInscritoRestosPagarProcessados    ; break;
      default: ""
      break;
    }
    recurso = regEmpenho?.recursoEmpenho?.numero?:(regEmpenho?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?:regEmpenho.empenho.recursoVinculo.recurso.numero);
    // imprimir regEmpenho
    chave = [
      // idEmpenho : regEmpenho.empenho.id,
      // numeroEmpenho : regEmpenho.empenho.numeroCadastro.numero,
      anoResto : regEmpenho.anoOrigemRestosPagar,
      funcao : regEmpenho.empenho.despesa.funcao.numero,
      subFuncao : regEmpenho.empenho.despesa.subfuncao.numero,
      recurso : DeParaRecursosSICONFI(recurso),
      naturezaDespesa  : DexParaNaturezaDespesa(regEmpenho.empenho.natureza.numero),
      codExecOrcamentaria : DeParaCodigoExecOrcamentariaSICONFI(recurso)      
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
  return mapEmpenhos
}


/*
FUNÇÃO QUE FARÁ O DE X PARA DOS RECURSOS DO SICONFI 
*/


// função que fará o De x Para dos Recursos versus os Recursos do SICONFI
DeParaRecursosSICONFI = { recurso ->
  recursoSICONFI = recurso.subTexto(0,4); 
  return recursoSICONFI
}

DeParaCodigoExecOrcamentariaSICONFI = { recurso ->
  codExecOrcamentariaSICONFI = recurso.subTexto(4,4);  
  if(codExecOrcamentariaSICONFI == "0000") {codExecOrcamentariaSICONFI = ""}
  return codExecOrcamentariaSICONFI
} 

/*
DADOS DAS FASES DE SALDO INICIAL 
*/

APIServiceLayer = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/contas-correntes-lancamentos-aberturas-itens"

idFaseAbertura = nulo; // criando a variavel que vai guardar o id da fase


getFaseSaldoAbertura2 = { token,exercicio,idPlanoContas -> 
  
  limit = 100;
  offset = 0
  consultaGET = [];
  // fazendo uma consulta paginada para achar os itens dos lancamentos dos saldos iniciais
  percorrer(1..6){ item ->
    urlConsulta = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/fases/?limit=$limit&offset=$offset"
    offset = offset + limit; // somando a paginação do offset
    httpConsulta = Http.servico(urlConsulta).cabecalho('Authorization',token).GET();
    httpConsulta = httpConsulta.json();
    for(get in httpConsulta.content) {
      consultaGET << get ; // alimentando o array com os itens do retorno get;
    }
  }
  //Inscrição de Restos a Pagar Não Processados a Liquidar (subsistema O-Orçamentário)
  imprimir "idPlanoContas: $idPlanoContas"
  consultaGET = consultaGET.find{aux -> aux.content.configuracao.id == idPlanoContas && aux.content.tipo.key == "LANCAMENTO_ABERTURA" && Integer.valueOf(aux.content.exercicio.ano) == exercicio && aux.content.descricao == "Inscrição de Restos a Pagar Processados (subsistema O-Orçamentário)"}
  imprimir "consultaGET: $consultaGET"
  return consultaGET.idGerado.id;
  
}


getFaseSaldoAbertura = { token,exercicio,idPlanoContas -> 
  
  limit = 100;
  offset = 0
  consultaGET = [];
  // fazendo uma consulta paginada para achar os itens dos lancamentos dos saldos iniciais
  percorrer(1..6){ item ->
    urlConsulta = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/fases/?limit=$limit&offset=$offset"
    offset = offset + limit; // somando a paginação do offset
    httpConsulta = Http.servico(urlConsulta).cabecalho('Authorization',token).GET();
    httpConsulta = httpConsulta.json();
    for(get in httpConsulta.content) {
      consultaGET << get ; // alimentando o array com os itens do retorno get;
    }
  }
  //Inscrição de Restos a Pagar Não Processados a Liquidar (subsistema O-Orçamentário)
  consultaGET = consultaGET.find{aux -> aux.content.configuracao.id == idPlanoContas && aux.content.tipo.key == "LANCAMENTO_ABERTURA" && Integer.valueOf(aux.content.exercicio.ano) == exercicio && aux.content.descricao == "Inscrição de Restos a Pagar Não Processados a Liquidar (subsistema O-Orçamentário)"}
  return consultaGET.idGerado.id;
}

idFaseAbertura = getFaseSaldoAbertura(token,exercicio,idPlanoContas); // id da fase de saldo inicial
imprimir "idFaseAbertura : " + idFaseAbertura

getRegistrosSaldosAbertura = { token,exercicio,idPlanoContas,idFaseAbertura -> 
  limit = 100;
  offset = 0
  consultaGET = [];
  // fazendo uma consulta paginada para achar os itens dos lancamentos dos saldos iniciais
  percorrer(1..15){ item ->
    urlConsulta = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/lancamentos-aberturas?limit=$limit&offset=$offset"
    offset = offset + limit; // somando a paginação do offset
    httpConsulta = Http.servico(urlConsulta).cabecalho('Authorization',token).GET();
    httpConsulta = httpConsulta.json();
    //imprimir httpConsulta.content
    //dadosLancamento = httpConsulta.content.findAll{aux -> aux.content.fase.id == Integer.valueOf(idFaseAbertura)}
    for(get in httpConsulta.content) {
      if(Integer.valueOf(String.valueOf(get.content.fase.id)) != Integer.valueOf(String.valueOf(idFaseAbertura))){continue;}
      //imprimir get
      idGerado = get.idGerado.id
      for(aux in get.content.itens){
        //imprimir aux
        consultaGET << [
          idGerado : idGerado,
          idItem : aux.id,
          idContaContabil : aux.contaContabil.id,
          tipoLancamento : aux.tipoLancamento.key
        ];
      }
    }  
  }
  return consultaGET.unique();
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
  return estruturaContaCorrente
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
    // imprimir "reduzida : " + reduzida
    // imprimir "mascaraConta : " + mascaraConta 
    // imprimir "*****************"
    if(mascaraConta.expressao(~/^$reduzida/).encontrouPadrao()){
      mascaraReduzida = reduzida;
      break;
    }
  }
  return mascaraReduzida
}


// imprimir contasCorrenteMascaras(entidade,exercicio,idPlanoContas);
// suspender();

/*
FUNÇÕES RESPONSAVEIS POR ALIMENTAR OS CONTAS CORRENTES.
*/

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
    case {it.expressao(~/^5311/).encontrouPadrao() == true} : 
      criterioAuxiliar = " and anoOrigemRestosPagar = ${(exercicio -1)} and valorInscritoRestosPagarNaoProcessados > 0"
      mapEmpenhos = getEmpenhosRestos(entidade, exercicio, criterioAuxiliar, "RP_NAO_PROCESSADOS_INSCRICAO_EXERCICIO")  
    break;
    case {it.expressao(~/^5312/).encontrouPadrao() == true} : 
      criterioAuxiliar = " and anoOrigemRestosPagar < ${(exercicio -1)} and valorInscritoRestosPagarNaoProcessados > 0" 
      mapEmpenhos = getEmpenhosRestos(entidade, exercicio, criterioAuxiliar, "RP_NAO_PROCESSADOS_EXERCICIOS_ANTERIORES")  
    break;
    case {it.expressao(~/^5317/).encontrouPadrao() == true} : 
      criterioAuxiliar = " and anoOrigemRestosPagar = ${(exercicio -1)} and valorInscritoRestosPagarNaoProcessados > 0"
      mapEmpenhos = getEmpenhosRestos(entidade, exercicio, criterioAuxiliar, "RP_NAO_PROCESSADOS_INSCRICAO_EXERCICIO")  
    break;
    case {it.expressao(~/^6311/).encontrouPadrao() == true} : 
      criterioAuxiliar = " and anoOrigemRestosPagar = ${(exercicio -1)} and valorInscritoRestosPagarNaoProcessados > 0" 
      mapEmpenhos = getEmpenhosRestos(entidade, exercicio, criterioAuxiliar, "RP_NAO_PROCESSADOS_EXERCICIOS_ANTERIORES")  
    break;
    case {it.expressao(~/^63171/).encontrouPadrao() == true} : 
      criterioAuxiliar = " and anoOrigemRestosPagar = ${(exercicio -1)} and valorInscritoRestosPagarNaoProcessados > 0"
      mapEmpenhos = getEmpenhosRestos(entidade, exercicio, criterioAuxiliar, "RP_NAO_PROCESSADOS_INSCRICAO_EXERCICIO")  
    break;
    case {it.expressao(~/^5321/).encontrouPadrao() == true} : 
      imprimir "Entrei na 5321!!!!" 
      criterioAuxiliar = " and anoOrigemRestosPagar = ${(exercicio -1)} and valorInscritoRestosPagarProcessados > 0"
      mapEmpenhos = getEmpenhosRestos(entidade, exercicio, criterioAuxiliar, "RP_PROCESSADOS_INSCRICAO_EXERCICIO")  
    break;
    case {it.expressao(~/^5327/).encontrouPadrao() == true} : 
      criterioAuxiliar = " and anoOrigemRestosPagar = ${(exercicio -1)} and valorInscritoRestosPagarProcessados > 0" 
      mapEmpenhos = getEmpenhosRestos(entidade, exercicio, criterioAuxiliar, "RP_PROCESSADOS_INSCRICAO_EXERCICIO") 
    break;
    case {it.expressao(~/^6321/).encontrouPadrao() == true} :
      imprimir "Entrei na 6321!!!!" 
      criterioAuxiliar = " and anoOrigemRestosPagar = ${(exercicio -1)} and valorInscritoRestosPagarProcessados > 0" 
      mapEmpenhos = getEmpenhosRestos(entidade, exercicio, criterioAuxiliar, "RP_PROCESSADOS_INSCRICAO_EXERCICIO") 
    break;
    case {it.expressao(~/^6327/).encontrouPadrao() == true} : 
      criterioAuxiliar = " and anoOrigemRestosPagar = ${(exercicio -1)} and valorInscritoRestosPagarProcessados > 0" 
      mapEmpenhos = getEmpenhosRestos(entidade, exercicio, criterioAuxiliar, "RP_PROCESSADOS_INSCRICAO_EXERCICIO") 
    break;
    default : "" 
  }
  imprimir "mapEmpenhos: $mapEmpenhos"
  imprimir "----------------"
  //suspender();
  
  // começando a montar o conta corrente
  
  tipoLancamentoContaCorrente = ""
  dadosContaCorrente = []; 
  if(regContabil.tipo == "C"){tipoLancamentoContaCorrente = "CREDITO"}else{tipoLancamentoContaCorrente = "DEBITO"}  
  imprimir tipoLancamentoContaCorrente
  imprimir regContabil.conta.id
  dadosLancamento = getLancamentosSaldosIniciais.find{aux -> aux.idContaContabil == regContabil.conta.id && aux.tipoLancamento == tipoLancamentoContaCorrente}
  imprimir "dadosLancamento : " + dadosLancamento
  //idLancamento = dadosLancamento.idGerado.id;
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
    imprimir regEmpenhos
    // criando a funcional (função + subFunção)
    funcional = Caracteres.direita(("00" + regEmpenhos.key.funcao),2) + Caracteres.direita(("000" + regEmpenhos.key.subFuncao),3);
    // interando sobre a lista de contas correntes que já formei para enviar os lancamentos e seus contas correntes.
    ehComponente = [];
    // enviando os lancamentos de conta corrente
    for(cc in listaComponentes) {  
      imprimir cc
      valorContaCorrente = ""
      switch(cc.posicao) {
        case 1 : valorContaCorrente = funcional; break;
        case 2 : valorContaCorrente = regEmpenhos.key.recurso ; break;
        case 3 : valorContaCorrente = regEmpenhos.key.codExecOrcamentaria ; break;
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
    imprimir "------------------"
    //imprimir "ehComponente : " + ehComponente
    registroServiceLayer = [
      idIntegracao : "1",      
      content : [
        exercicio : exercicio,
        lancamentoAberturaItem : [ 
          id : Integer.valueOf(String.valueOf(dadosLancamento.idItem))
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
   /* imprimir "========= REGISTRO ENVIADO ========="
    imprimir registroServiceLayer
    imprimir '------------------------------------'
*/
    lote = ""
    lote = utilitariosInicioExercicio.enviaLoteServiceLayer(APIServiceLayer,registroServiceLayer,token,servicoServiceLayer,usuarioLogado)
    /*imprimir "Lote : " + lote
    imprimir "===================================="*/
    logExecucao = escreverLog(logExecucao,regContabil.conta.mascara,lote);
    lotesEnvioServiceLayer << lote;
  }
  imprimir "=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-"
  imprimir lotesEnvioServiceLayer
  imprimir "=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-"
  //suspender("9 - Restos a Pagar");
  return   lotesEnvioServiceLayer
}

mapLacamentosContasCorrentes = [:]

// gera os dados dos contas correntes
contasCorrentesContas = contasCorrenteMascaras(entidade,exercicio,idPlanoContas);

/*
CHAMANDO A FUNÇÃO QUE IRÁ TRAZER TODOS OS DADOS DE LANCAMENTOS DE SALDO INICIAL FEITOS NO INICIO DO EXERCICIO
*/
envio5311 = false
envio5317 = false
getLancamentosSaldosIniciais = getRegistrosSaldosAbertura(token,exercicio,idPlanoContas,idFaseAbertura);
imprimir getLancamentosSaldosIniciais

// chamada da fonte de registro contabil 
// campos
camposRegContabil = "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel)," 
camposRegContabil += "exercicio(ano),"
camposRegContabil += "entidade(id),"
camposRegContabil += "registroContabilId, historico, identificacao, tipo, data, valor";
// criterio
criterioRegContabil = "entidade.id = $entidade"
criterioRegContabil += " and exercicio.ano = $exercicio"
criterioRegContabil += " and identificacao.tipo = 'A'"; 
idContas = getLancamentosSaldosIniciais.idContaContabil.join(",") // pegando as contas do lancamento e fazendo a validação.
criterioRegContabil += " and conta.id in ($idContas)"
//criterioRegContabil += " and conta.id in (599594)"
parametrosRegContabil = [
  exercicio : exercicio,
  entidadeId : entidade,
  configuracaoPlanoContasId : idPlanoContas
]
imprimir "1"
imprimir idContas
imprimir idContas.getClass()
imprimir getLancamentosSaldosIniciais.size()
if(getLancamentosSaldosIniciais.size() > 0){
  imprimir camposRegContabil
  imprimir criterioRegContabil
  // CAMADA PRINCIPAL, ELA SERÁ RESPONSAVEL POR CHAMAR A FONTE DE DADOS DE REGISTRO CONTABIL PARA VERIFICAR OS LANCAMENTOS DE SALDO INICIAL
  fonteRegistroContabil = Dados.contabilidade.v1.registroContabil
  fonteRegistroContabil = fonteRegistroContabil.busca(campos:camposRegContabil,criterio:criterioRegContabil,parametros: parametrosRegContabil)
  percorrer(fonteRegistroContabil) { regContabil ->
    if(envio5311 == false && regContabil.conta.mascara.expressao(~/^5311/).encontrouPadrao() == true){
      envio5311 = true
    }else{
      if(envio5311 == true && regContabil.conta.mascara.expressao(~/^5311/).encontrouPadrao() == true){
        continuar()
      }
    }
    if(envio5317 == false && regContabil.conta.mascara.expressao(~/^5317/).encontrouPadrao() == true){
      envio5317 = true
    }else{
      if(envio5317 == true && regContabil.conta.mascara.expressao(~/^5317/).encontrouPadrao() == true){
        continuar()
      }
    }

    ehReduzida = getMascaraReduzida(regContabil.conta.mascara,contasCorrentesContas);
    // caso o conta corrente não exista para conta em questão continuamos;
    if(!ehReduzida){continuar();}
    imprimir ehReduzida + " >> " + regContabil.conta.mascara
    contaCorrenteSICONFI = contasCorrentesContas.find{ it.mascaraReduzida == ehReduzida }
    // imprimir contaCorrenteSICONFI
    // imprimir regContabil.contasCorrentes
    // imprimir contaCorrenteSICONFI.descricaoContaCorrente
    
    // chama as funções de acordo com o conta corrente;
    switch(contaCorrenteSICONFI.descricaoContaCorrente){
      case "9-Restos a Pagar": 
      imprimir "--------------------------------------------------"
      imprimir "9-Restos a Pagar"
      setSiconfiRestosPagar(regContabil,contaCorrenteSICONFI,mapLacamentosContasCorrentes,lotesEnvioServiceLayer,exercicio,token,usuarioLogado,servicoServiceLayer,APIServiceLayer,getLancamentosSaldosIniciais,logExecucao); 
      imprimir "--------------------------------------------------"
      break;
      default: "continue"
    }
    imprimir "**************"
    //  imprimir lotesEnvioServiceLayer
    //  suspender();
  }
}


mapLacamentosContasCorrentes = [:]

idFaseAbertura = "";
idFaseAbertura = getFaseSaldoAbertura2(token,exercicio,idPlanoContas); // id da fase de saldo inicial
imprimir "idFaseAbertura2 : " + idFaseAbertura

getLancamentosSaldosIniciais = ""
getLancamentosSaldosIniciais = getRegistrosSaldosAbertura(token,exercicio,idPlanoContas,idFaseAbertura);
imprimir getLancamentosSaldosIniciais

// chamada da fonte de registro contabil 
// campos
camposRegContabil = "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel)," 
camposRegContabil += "exercicio(ano),"
camposRegContabil += "entidade(id),"
camposRegContabil += "registroContabilId, historico, identificacao, tipo, data, valor";
// criterio
criterioRegContabil = "entidade.id = $entidade"
criterioRegContabil += " and exercicio.ano = $exercicio"
criterioRegContabil += " and identificacao.tipo = 'A'"; 
idContas = getLancamentosSaldosIniciais.idContaContabil.join(",") // pegando as contas do lancamento e fazendo a validação.
criterioRegContabil += " and conta.id in ($idContas)"
parametrosRegContabil = [
  exercicio : exercicio,
  entidadeId : entidade,
  configuracaoPlanoContasId : idPlanoContas
]
imprimir "2"
imprimir idContas
imprimir idContas.getClass()
imprimir getLancamentosSaldosIniciais.size()
if(getLancamentosSaldosIniciais.size() > 0){
  imprimir camposRegContabil
  imprimir criterioRegContabil
  // CAMADA PRINCIPAL, ELA SERÁ RESPONSAVEL POR CHAMAR A FONTE DE DADOS DE REGISTRO CONTABIL PARA VERIFICAR OS LANCAMENTOS DE SALDO INICIAL
  fonteRegistroContabil = Dados.contabilidade.v1.registroContabil
  fonteRegistroContabil = fonteRegistroContabil.busca(campos:camposRegContabil,criterio:criterioRegContabil,parametros: parametrosRegContabil)
  percorrer(fonteRegistroContabil) { regContabil ->
    ehReduzida = getMascaraReduzida(regContabil.conta.mascara,contasCorrentesContas);
    // caso o conta corrente não exista para conta em questão continuamos;
    if(!ehReduzida){continuar();}
    imprimir ehReduzida + " >> " + regContabil.conta.mascara
    contaCorrenteSICONFI = contasCorrentesContas.find{ it.mascaraReduzida == ehReduzida }
    // imprimir contaCorrenteSICONFI
    // imprimir regContabil.contasCorrentes
    // imprimir contaCorrenteSICONFI.descricaoContaCorrente
    
    // chama as funções de acordo com o conta corrente;
    switch(contaCorrenteSICONFI.descricaoContaCorrente){
      case "9-Restos a Pagar": 
      imprimir "--------------------------------------------------"
      imprimir "9-Restos a Pagar"
      setSiconfiRestosPagar(regContabil,contaCorrenteSICONFI,mapLacamentosContasCorrentes,lotesEnvioServiceLayer,exercicio,token,usuarioLogado,servicoServiceLayer,APIServiceLayer,getLancamentosSaldosIniciais,logExecucao); 
      imprimir "--------------------------------------------------"
      break;
      default: "continue"
    }
    imprimir "**************"
    //  imprimir lotesEnvioServiceLayer
    //  suspender();
  }
}




imprimir lotesEnvioServiceLayer


Resultado.arquivo(logExecucao)     



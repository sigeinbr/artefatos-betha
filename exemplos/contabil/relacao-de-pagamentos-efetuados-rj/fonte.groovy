//ajustado por pedro.correa em 10/09/2026 com base no ticket
//ajustado por pedro.correa em 23/10/2026 com base no ticket 69975 - adicionado filtro de valor pago abaixo ou acima de


//não sei se pegar o numeroProcesso a partir do listaIdsPagamentoLiquidacao foi uma boa ideia, mas o tempo dirá

def listDataBase = []
// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// /* INICIO PARAMETROS ORCAMETARIOS*/
buscaParametros = { exercicio ->
  fonteParametros = Dados.contabilidade.v1.parametrosOrcamentarios;
  camposParametros = "exercicio.ano,estagioEfetivacaoRetencao"
  criterioParametros = "exercicio.ano = $exercicio"
  
  dadosParametros = fonteParametros.busca(campos:camposParametros, criterio:criterioParametros)
  
  for(parametroOrc in dadosParametros){ 
    if(parametroOrc.estagioEfetivacaoRetencao == 'LIQUIDACAO'){
      estagioEfetivacaoRetencao = 'L'
    }else{
      estagioEfetivacaoRetencao = 'P'
    }
  }
  return estagioEfetivacaoRetencao
}

//DEFININDO A ESTRUTURA DA FONTE DINAMICA, ESSES CAMPOS IRÃO COMPOR AS FIELDS DO JRXML
esquema = [
  g1: Esquema.caracter,
  g1Desc: Esquema.caracter,
  g2: Esquema.caracter,
  g2Desc: Esquema.caracter,
  g3: Esquema.caracter,
  g3Desc: Esquema.caracter,
  principalId: Esquema.caracter,
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  dataMov: Esquema.data,
  tipoDoc: Esquema.caracter,
  numeroDoc: Esquema.caracter,
  numeroPagamento: Esquema.caracter,
  numeroEmpenho: Esquema.caracter,
  anoExerc: Esquema.caracter,
  naturezaElemento: Esquema.caracter,
  numeroConta: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  valorBruto: Esquema.numero,
  valorAnulado: Esquema.numero,
  valorDesconto: Esquema.numero,
  valorPago: Esquema.numero,
  valorRecurso: Esquema.numero,
  numeroRecurso: Esquema.caracter,
  descricaoRecurso: Esquema.caracter,
  
  marcador: Esquema.caracter,
  
  listaDescricao: Esquema.lista(
    Esquema.objeto([
      descricaoEspecificacao: Esquema.caracter,
    ])),
  listaComprovantes: Esquema.lista(
    Esquema.objeto([
      tipoComprovante: Esquema.caracter,
      numeroComprovante: Esquema.caracter,
      dataComprovante: Esquema.caracter,
      nomeCredorComprovante: Esquema.caracter,
      valorLiquidoComprovante: Esquema.numero,
      comprovantes: Esquema.caracter
    ])),
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

def listaTipos = parametros.tipoOrigens.selecionados.valor;
def exercicio = parametros.exercicio.valor?:nulo;
def entidade = parametros.entidades.valor?:nulo;
def dataInicial = parametros.dataInicial?.valor?:nulo; 
dataInicial = dataInicial.format("yyyy-MM-dd");
def dataFinal = parametros.dataFinal?.valor?:nulo;
dataFinal = dataFinal.format("yyyy-MM-dd");
def tipoDocumento = parametros.tipoDocumento.selecionado.valor?:nulo;
def conta = parametros.conta.valor?:nulo;
def credor = parametros.credor.valor?:nulo;
def acao = parametros.acao?.selecionados?.valor?:nulo;
def comprovantes = parametros.comprovantes.selecionado.valor?:nulo;
def anulacoes = parametros.anulacoes.selecionado.valor?:nulo;
def p_especificacao = parametros.p_especificacao.selecionado.valor?:nulo;
def organograma = parametros.organograma?.selecionados.valor?:nulo;
def natureza = parametros.natureza?.valor?:nulo;
def numerosEmpenhos = parametros.numerosEmpenhos?.selecionados?.valor?:nulo;
def recurso = parametros.recurso?.selecionados?.valor?:nulo;
def g1 = parametros?.agrupador1?.valor?:null
def g2 = parametros?.agrupador2?.valor?:null
def g3 = parametros?.agrupador3?.valor?:null
def p_funcao = ((parametros?.funcao?.valor?:false) ? parametros.funcao.valor.dividir(~/,/) : null)
def p_subfuncao = ((parametros?.subfuncao?.valor?:false) ? parametros.subfuncao.valor.dividir(~/,/) : null)
def p_processos = ((parametros?.processos?.selecionados?.descricao?:false) ? parametros.processos.selecionados.descricao : [])
def p_tipoProcesso = parametros.tipoProcesso.selecionado.valor
def p_pagamentos_acima = parametros.pagamentos_acima?.valor?:nulo
def p_pagamentos_abaixo = parametros.pagamentos_abaixo?.valor?:nulo

//chegando se os processos informados são válidos e formatando números
p_processos = p_processos.collect{ p ->
    if(!(p =~ "/")){
        suspender("$p não é um processo válido!")
    }

    p.replace(" ","").split("/").collect{q ->
      if(!Numeros.ehNumero(q)){
        suspender("$p não é um processo válido!")
      }

      Numeros.numero(q).toInteger()
    }.join("/")
}

p_marcador = parametros.marcador?.valor?:nulo;
marcador = "'%$p_marcador%'"

// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;

/*ASSINATURAS*/
listaAssinaturas = [];
// chama função utilitária que gera a assintura dos relatórios
listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: entidade)
/* FIM DAS ASSINATURAS */

// Chama função que alimenta os dados de identificação da 
def siaficIdentificacao = utilitarios.siaficIdentificacao();

// chama função que busca o estagio de efetivação das retenções
estagioEfetivacaoRetencao = buscaParametros(exercicio);

parametrosCredores = [];
if(credor){
  credor = credor.dividir(~/,/)
  for(item in credor){
    parametrosCredores << Integer.valueOf(item);
  }
}

if(recurso){
  recurso = recurso.toString().expressao(~/[\[\]]/).substituirPor("");
}

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"}
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"}
      
// pegando as formatações das mascaras de configurações do sistema
marcaraRecurso     = utilitarios.formatacaoMascara(idRecurso)
mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma)
mascaraNarureza    = utilitarios.formatacaoMascara(idNaturezaDespesa)

idOrganograma = idOrganograma.id;
if(organograma){
  organograma = organograma.sort{it}
}
p_organograma_aux = "";
arrayFilterOrgan = [];

// Configura o parâmetro opcional de organograma no filtro
if(organograma){
  criterioOrganograma = " and (";
  for(item in organograma){
    if(p_organograma_aux != ""){ p_organograma_aux += "," }
    p_organograma_aux += "'$item'"
  }
  
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"
  
  //percorre a fonte de organogramas para identificar o numero formatado
  for(configOrganograma in fonteConfigOrganograma.busca(campos: camposConfigOrganograma, criterio: criterioConfigOrganograma, ordenacao: "numero asc")){
    for(map in organograma.indexed()){
      if(configOrganograma.numero == map.value){
        numOrganograma = configOrganograma.numeroFormatadoReduzido;
        o =  Caracteres.substituir(numOrganograma,".", "");
        if(map.key == 0){
          arrayFilterOrgan << "$o"
          criterioOrganograma += "pagamento.empenho.despesa.organograma.numero like '$o%'";
        } else {
          criterioOrganograma +=" or pagamento.empenho.despesa.organograma.numero like '$o%'";
          arrayFilterOrgan << "$o"
        }
        break;
      }
    }
  }
  criterioOrganograma += ")";
}

if(numerosEmpenhos){
  criterioEmpenhos = " and " + utilitarios.numeracaoDocumentosLotes(numerosEmpenhos);
}

/*BUSCA IDS DAS CONTAS BANCÁRIAS*/
if(conta) {
  idContas = [];
  idContas = conta;
  idContas = Caracteres.esquerda(""+idContas,500)
  idContas = Caracteres.substituir(idContas,"]", "");
  idContas = Caracteres.substituir(idContas,"[", "");
}

// QUANDO NÃO INFORMADA ENTIDADE, FAZ A BUSCA POR TODAS PARA EMISSÃO CONSOLIDADA
if(!entidade) {
  entidade = [];
  dadosEntidades = Dados.suite.licenciamento.v1.entidades.busca(campos:"id", criterio: "id > 0");
  for(ent in dadosEntidades) {
    entidade << ent.id;
  }
  entidade = entidade.join(",");
}

/*BUSCA DADOS DOS PAGAMENTOS DOS EMPENHOS*/
mapaRetencao = [:];
mapaAnulacaoEmp = [:];
mapaRetencoesAnlLiq = [:];
mapComprovantePagamentos = [:];
mapComprovanteLiquidacao = [:];
listaIdsPagamentoLiquidacao = [];
listaComprovantesLiquidacao = [];

if(tipoDocumento != "D") { //inicio documentos de empenho
  /*VALORES DE PAGAMENTOS ANULADOS*/
  fonteAnulacaoPagamentos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
  
  camposAnulacaoPagamentos = "pagamento.id,anulacao.entidade.id,anulacao.exercicio.ano,valorTotalRetencao,valorAnulacaoBaixa,anulacao.valor,anulacao.data,"
  camposAnulacaoPagamentos += "pagamento.baixa.contaBancariaEntidade.conta(numero,id),"
  camposAnulacaoPagamentos += "pagamento.empenho.credor.id,pagamento.empenho.precatorio.credor.id,pagamento.empenho.divida.credor.id,"
  camposAnulacaoPagamentos += "pagamento.empenho(processoAdministrativo(numeroProcesso, anoProcesso), camposAdicionais.padrao(processo_desp, ano_processo_desp))"
  ordenacaoPagamentosEmpenhos = "pagamento.id asc";
  criterioAnulacaoPagamentos = "anulacao.exercicio.ano = $exercicio";
  
  if(anulacoes == "N"){
    criterioAnulacaoPagamentos += " and anulacao.data >= $dataInicial and anulacao.data <= $dataFinal";
  }
  if(entidade){
    criterioAnulacaoPagamentos += " and anulacao.entidade.id in ($entidade)";
  }
  if(conta){
    criterioAnulacaoPagamentos += " and pagamento.baixa.contaBancariaEntidade.id in ($idContas)";
  }
  if(tipoDocumento == "E"){
    criterioAnulacaoPagamentos += " and restoPagar = false";
  }
  if(tipoDocumento == "R"){
    criterioAnulacaoPagamentos += " and restoPagar = true";
  }
  if(acao){
    acao = ("" + acao).expressao(~/[\[\]]/).substituirPor("");
    criterioAnulacaoPagamentos += " and pagamento.empenho.despesa.acao.id in ($acao)";
  }
  if(organograma){
    criterioAnulacaoPagamentos += criterioOrganograma;
  }
  
  if(natureza){
    natureza = natureza.dividir(~/,/);
    criterioAnulacaoPagamentos += " and (";
    for(map in natureza.indexed()) {
      if(map.key == 0){
        criterioAnulacaoPagamentos += "pagamento.empenho.natureza.numero like '$map.value%'";
      } else {
        criterioAnulacaoPagamentos +=" or pagamento.empenho.natureza.numero like '$map.value%'";
      }
    }
    criterioAnulacaoPagamentos += ")";
  }
  
  if(numerosEmpenhos){
    criterioAnulacaoPagamentos += Caracteres.substituir(criterioEmpenhos,"numeroCadastro.numero", "pagamento.empenho.numeroCadastro.numero");
  }
  if(recurso){ 
    //recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
    criterioAnulacaoPagamentos += " and pagamento.empenho.recursoVinculo.recurso.id in ($recurso)";
  }
  if(p_funcao){
    criterioAnulacaoPagamentos += " and pagamento.empenho.despesa.funcao.id in (${p_funcao.join(',')})";
  }
  if(p_subfuncao){
    criterioAnulacaoPagamentos += " and pagamento.empenho.despesa.subfuncao.id in (${p_subfuncao.join(',')})";
  }
  //@CON-37717: Adicionado creitério pelo idCredor. Avaliar
  if(credor){
    criterioAnulacaoPagamentos += " and pagamento.empenho.credor.id in (${credor.join(',')})";
  }
  if(p_marcador){
    criterioAnulacaoPagamentos += " and empenho.marcador.descricao like $marcador"
  }
  
  valorAnuladoPago = 0.0;
  valorAnuladoRetido = 0.0;
  valorAnuladoBruto = 0.0;
  
  dadosAnulacaoPagamentos = fonteAnulacaoPagamentos.busca(campos: camposAnulacaoPagamentos,
                                                          criterio: criterioAnulacaoPagamentos,
                                                          ordenacao: ordenacaoPagamentosEmpenhos)
  
  for(anulacaoEmp in dadosAnulacaoPagamentos) {
    anulacaoPagamentoId = anulacaoEmp.pagamento.id;
    valorAnuladoBruto = anulacaoEmp.anulacao.valor;
    valorAnuladoPago = anulacaoEmp.valorAnulacaoBaixa;
    valorAnuladoRetido = anulacaoEmp.valorTotalRetencao;
    
    //Criação do Mapa com valor da Anulação por Id da Despesa Extra
    chaveMapaAnulacaoEmp = [ anulacaoPagamentoId: anulacaoPagamentoId ];
    
    if(mapaAnulacaoEmp[chaveMapaAnulacaoEmp]){
      mapaAnulacaoEmp[chaveMapaAnulacaoEmp] = [
        valorAnuladoPago: mapaAnulacaoEmp[chaveMapaAnulacaoEmp].valorAnuladoPago + valorAnuladoPago,
        valorAnuladoRetido: mapaAnulacaoEmp[chaveMapaAnulacaoEmp].valorAnuladoRetido + valorAnuladoRetido,
        valorAnuladoBruto: mapaAnulacaoEmp[chaveMapaAnulacaoEmp].valorAnuladoBruto + valorAnuladoBruto
      ];
    }else{
      mapaAnulacaoEmp[chaveMapaAnulacaoEmp] = [
        valorAnuladoPago: valorAnuladoPago,
        valorAnuladoRetido: valorAnuladoRetido,
        valorAnuladoBruto: valorAnuladoBruto
      ]
    }
  } //FIM ANULAÇÃO PAGAMENTOS
  
  //if(comprovantes == "S" || p_especificacao == "L") {
    fonteLiquidacoesVinculadas = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
    camposLiquidacoesVinculadas = "liquidacao(id, especificacao, camposAdicionais.padrao(processo_desp, ano_processo_desp)), pagamento(id, empenho(processoAdministrativo(numeroProcesso, anoProcesso), camposAdicionais.padrao(processo_desp, ano_processo_desp)))";
    criterioLiquidacoesVinculadas = "pagamento.exercicio.ano = $exercicio and pagamento.data >= $dataInicial and pagamento.data <= $dataFinal";
    
    if(entidade){
      criterioLiquidacoesVinculadas += " and entidade.id in ($entidade)";
    }
    if(conta){
      criterioLiquidacoesVinculadas += " and pagamento.baixa.contaBancariaEntidade.id in ($idContas)";
    }
    if(tipoDocumento == "E"){
      criterioLiquidacoesVinculadas += " and pagamento.restoPagar = false";
    }
    if(tipoDocumento == "R"){
      criterioLiquidacoesVinculadas += " and pagamento.restoPagar = true";
    }
    if(acao){
      acao = ("" + acao).expressao(~/[\[\]]/).substituirPor("");
      criterioLiquidacoesVinculadas += " and pagamento.empenho.despesa.acao.id in ($acao)";
    }
    if(organograma){
      criterioLiquidacoesVinculadas += criterioOrganograma
      //criterioLiquidacoesVinculadas += Caracteres.substituir(criterioOrganograma,"pagamento.", "");
    }
    
    if(natureza){
      criterioLiquidacoesVinculadas += " and (";
      for(map in natureza.indexed()) {
        if(map.key == 0){
          criterioLiquidacoesVinculadas += "pagamento.empenho.natureza.numero like '$map.value%'";
        }else{
          criterioLiquidacoesVinculadas +=" or pagamento.empenho.natureza.numero like '$map.value%'";
        }
      }
      criterioLiquidacoesVinculadas += ")";
    }
    
    if(numerosEmpenhos){
      criterioLiquidacoesVinculadas += Caracteres.substituir(criterioEmpenhos,"numeroCadastro.numero", "pagamento.empenho.numeroCadastro.numero");
    }
    if(recurso){
      criterioLiquidacoesVinculadas += " and pagamento.empenho.recursoVinculo.recurso.id in ($recurso)";
    }
    if(p_funcao){
      criterioLiquidacoesVinculadas += " and pagamento.empenho.despesa.funcao.id in (${p_funcao.join(',')})";
    }
    if(p_subfuncao){
      criterioLiquidacoesVinculadas += " and pagamento.empenho.despesa.subfuncao.id in (${p_subfuncao.join(',')})";
    }
    //@CON-37717: Adicionado critério pelo idCredor. Avaliar
    if(credor){
      criterioLiquidacoesVinculadas += " and pagamento.empenho.credor.id in (${credor.join(',')})";
    }
    
    dadosLiquidacoesVinculadas = fonteLiquidacoesVinculadas.busca(campos: camposLiquidacoesVinculadas,
                                                                  criterio: criterioLiquidacoesVinculadas)
    
    if(p_marcador){
      dadosLiquidacoesVinculadas = dadosLiquidacoesVinculadas.findAll{it.pagamento.empenho.marcadores.expressao(~/"$marcador"/).encontrouPadrao()}
    }
    
    for(liquidacoesVinculadas in dadosLiquidacoesVinculadas){
      liquidacaoId = liquidacoesVinculadas.liquidacao.id;
      pagamentoId = liquidacoesVinculadas.pagamento.id;
      descricaoEspecificacao = liquidacoesVinculadas.liquidacao.especificacao;

      //buscando processo do empenho OU da liquidação, de acordo com a escolha do usuário
      numeroProcesso = "0/0"
      
      if(p_tipoProcesso == "EMPENHO"){
        if((liquidacoesVinculadas.pagamento.empenho.camposAdicionais.padrao.processo_desp?:false) && (liquidacoesVinculadas.pagamento.empenho.camposAdicionais.padrao.ano_processo_desp?:false)){
          numeroProcesso = "${liquidacoesVinculadas?.pagamento?.empenho?.camposAdicionais?.padrao?.processo_desp?:"0"}/${liquidacoesVinculadas?.pagamento?.empenho?.camposAdicionais?.padrao?.ano_processo_desp?:"0"}"
        }else{
          numeroProcesso = (liquidacoesVinculadas.pagamento.empenho.processoAdministrativo.numeroProcesso?:"0")+"/"+(liquidacoesVinculadas.pagamento.empenho.processoAdministrativo.anoProcesso?:"0")
        }  
      }else{
          numeroProcesso = "${liquidacoesVinculadas?.liquidacao?.camposAdicionais?.padrao?.processo_desp?:"0"}/${liquidacoesVinculadas?.liquidacao?.camposAdicionais?.padrao?.ano_processo_desp?:"0"}"
      }

      //filtrando por processo
      if((p_processos?:false) && !(numeroProcesso.toString() in p_processos)){
        continue
      }
      
      listaIdsPagamentoLiquidacao << [
        liquidacaoId: liquidacaoId,
        pagamentoId: pagamentoId,
        descricaoEspecificacao: descricaoEspecificacao,
        numeroProcesso: numeroProcesso
      ]
    }
    
    if(comprovantes == "S") {
      if(listaIdsPagamentoLiquidacao.size() > 0 ) {
        for(ids in listaIdsPagamentoLiquidacao.collate(500)) {
          idsLiquidacao = ids.liquidacaoId.join(",")
          
          //IDENTIFICA OS COMPROVANTES DA LIQUIDACAO
          fonteComprovantesPag = Dados.contabilidade.v1.comprovantesLiquidacoes;
          camposComprovantesPag  = "comprovanteVinculo(id,valor), liquidacao(id,especificacao), comprovanteVinculo.comprovante.credor.nome, "
          camposComprovantesPag += "comprovanteVinculo.comprovante.tipo.descricao, comprovanteVinculo.comprovante(numero,data,valorLiquido)"; 
          criterioComprovantesPag = "comprovanteVinculo.entidade.id in ($entidade) and liquidacao.id in ($idsLiquidacao)";
          ordenacaoComprovantes = "comprovanteVinculo.comprovante.data asc"
          
          dadosComprovantesPag = fonteComprovantesPag.busca(campos: camposComprovantesPag,
                                                            criterio: criterioComprovantesPag,
                                                            ordenacao: ordenacaoComprovantes)
          if(p_marcador){
            dadosComprovantesPag = dadosComprovantesPag.findAll{it.liquidacao.empenho.marcadores.expressao(~/"$marcador"/).encontrouPadrao()}
          }
          
          for(comprovantesPag in dadosComprovantesPag) {
            listaComprovantesPagamentos = [];
            listaComprovantesLiquidacao = [];
            listaDescricaoEmpenhoLiquidacao = [];
            
            pagamentoIds = listaIdsPagamentoLiquidacao.findAll{ it.liquidacaoId == comprovantesPag.liquidacao.id }.pagamentoId;
            
            for(pagamentoId in pagamentoIds) {
              listaComprovantesPagamentos = [];
              listaDescricaoEmpenhoLiquidacao = [];
              
              // Criação do Mapa com os comprovantes do pagamento/liquidacao
              chaveComprovantePagamentos = [ pagamentoId: pagamentoId ];
              
              // MAP DOS COMPROVANTES DO PAGAMENTO
              if(mapComprovantePagamentos[chaveComprovantePagamentos]) {
                if(mapComprovantePagamentos[chaveComprovantePagamentos].listaComprovantesPagamentos) {
                  listaComprovantesPagamentos = mapComprovantePagamentos[chaveComprovantePagamentos].listaComprovantesPagamentos;
                  
                  listaComprovantesPagamentos << [
                    tipoComprovante: comprovantesPag.comprovanteVinculo.comprovante.tipo.descricao,
                    numeroComprovante: comprovantesPag.comprovanteVinculo.comprovante.numero,
                    dataComprovante: comprovantesPag.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy"),
                    nomeCredorComprovante: comprovantesPag.comprovanteVinculo.comprovante.credor.nome,
                    valorLiquidoComprovante: Numeros.arredonda(comprovantesPag.comprovanteVinculo.valor,2),
                    comprovantes: comprovantes
                  ]
                  
                  mapComprovantePagamentos[chaveComprovantePagamentos] << [ listaComprovantesPagamentos: listaComprovantesPagamentos ]
                }
              }else{
                listaComprovantesPagamentos << [
                  tipoComprovante: comprovantesPag.comprovanteVinculo.comprovante.tipo.descricao,
                  numeroComprovante: comprovantesPag.comprovanteVinculo.comprovante.numero,
                  dataComprovante: comprovantesPag.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy"),
                  nomeCredorComprovante: comprovantesPag.comprovanteVinculo.comprovante.credor.nome,
                  valorLiquidoComprovante: Numeros.arredonda(comprovantesPag.comprovanteVinculo.valor,2),
                  comprovantes: comprovantes
                ]
                
                listaDescricaoEmpenhoLiquidacao << [descricaoEspecificacao: comprovantesPag.liquidacao.especificacao]
                
                mapComprovantePagamentos[chaveComprovantePagamentos] = [
                  listaComprovantesPagamentos: listaComprovantesPagamentos,
                  listaDescricaoEmpenhoLiquidacao: listaDescricaoEmpenhoLiquidacao
                ]
              }
            }
            
            chaveComprovanteLiquidacao = [liquidacaoId: comprovantesPag.liquidacao.id];
            
            // MAP DOS COMPROVANTES DA LIQUIDACAO
            if(mapComprovanteLiquidacao[chaveComprovanteLiquidacao]) {
              if(mapComprovanteLiquidacao[chaveComprovanteLiquidacao].listaComprovantesLiquidacao){
                listaComprovantesLiquidacao = mapComprovanteLiquidacao[chaveComprovanteLiquidacao].listaComprovantesLiquidacao;
                
                listaComprovantesLiquidacao << [
                  tipoComprovante: comprovantesPag.comprovanteVinculo.comprovante.tipo.descricao,
                  numeroComprovante: comprovantesPag.comprovanteVinculo.comprovante.numero,
                  dataComprovante: comprovantesPag.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy"),
                  nomeCredorComprovante: comprovantesPag.comprovanteVinculo.comprovante.credor.nome,
                  valorLiquidoComprovante: Numeros.arredonda(comprovantesPag.comprovanteVinculo.valor,2),
                  comprovantes: comprovantes
                ]
                
                mapComprovanteLiquidacao[chaveComprovanteLiquidacao] << [ listaComprovantesLiquidacao: listaComprovantesLiquidacao ]
              }
            }else{
              listaComprovantesLiquidacao << [
                tipoComprovante: comprovantesPag.comprovanteVinculo.comprovante.tipo.descricao,
                numeroComprovante: comprovantesPag.comprovanteVinculo.comprovante.numero,
                dataComprovante: comprovantesPag.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy"),
                nomeCredorComprovante: comprovantesPag.comprovanteVinculo.comprovante.credor.nome,
                valorLiquidoComprovante: Numeros.arredonda(comprovantesPag.comprovanteVinculo.valor,2),
                comprovantes: comprovantes
              ]
              
              mapComprovanteLiquidacao[chaveComprovanteLiquidacao] = [ listaComprovantesLiquidacao: listaComprovantesLiquidacao ]
            }
          }
        } // FIM DO FOR listaIdsPagamentoLiquidacao
      } // FIM DO IF listaIdsPagamentoLiquidacao > 0
    } // FIM DO IF comprovantes
  //}
  
  //DADOS PAGAMENTOS EFETUADOS DE EMPENHOS
  fontePagamentoEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
  camposPagamentoEmpenhos = "numeroCadastro.numero,id,data,empenho.exercicio.ano,exercicio.ano,entidade(id,nome),valorTotalPagamento,valorTotalRetencao,restoPagar,baixa.numeroDocumento,baixa.contaBancariaEntidade.conta(id,numero,digito),"
  camposPagamentoEmpenhos += "empenho(id,identificador,marcadores),empenho.recursoVinculo.recurso(numero,descricao),empenho.numeroCadastro.numero,empenho.natureza.numero,"
  camposPagamentoEmpenhos += "empenho.processoAdministrativo(numeroProcesso, anoProcesso),baixa.valor,empenho.recursoVinculo.recurso.descricao,baixa.contaBancariaEntidade.id,"
  camposPagamentoEmpenhos += "empenho.credor(id,nome),empenho.divida.credor(id,nome),empenho.precatorio.credor(id,nome),empenho.diaria.credor(id,nome),empenho.especificacao,"
  camposPagamentoEmpenhos += "empenho.camposAdicionais.padrao(processo_desp, ano_processo_desp)"
  criterioPagamentoEmpenhos = "exercicio.ano = $exercicio and data >= $dataInicial and data <= $dataFinal";
  ordenacaoPagamentosEmpenhos = "id asc";
  
  if(entidade){
    criterioPagamentoEmpenhos += " and entidade.id in ($entidade)";
  }
  if(conta){
    criterioPagamentoEmpenhos += " and baixa.contaBancariaEntidade.id in ($idContas)";
  }
  if(tipoDocumento == "E"){
    criterioPagamentoEmpenhos += " and restoPagar = false";
  }
  if(tipoDocumento == "R"){
    criterioPagamentoEmpenhos += " and restoPagar = true";
  }
  if(acao){
    acao = ("" + acao).expressao(~/[\[\]]/).substituirPor("");
    criterioPagamentoEmpenhos += " and empenho.despesa.acao.id in ($acao)";
  }
  if(organograma){
    criterioPagamentoEmpenhos += Caracteres.substituir(criterioOrganograma,"pagamento.", "");
  }
  if(natureza){
    criterioPagamentoEmpenhos += " and (";
    for(map in natureza.indexed()) {
      if(map.key == 0){
        criterioPagamentoEmpenhos += "empenho.natureza.numero like '$map.value%'";
      }else{
        criterioPagamentoEmpenhos += " or empenho.natureza.numero like '$map.value%'";
      }
    }
    criterioPagamentoEmpenhos += ")";
  }
  if(numerosEmpenhos){
    criterioPagamentoEmpenhos += Caracteres.substituir(criterioEmpenhos,"numeroCadastro.numero", "empenho.numeroCadastro.numero");
  }
  if(recurso){
    criterioPagamentoEmpenhos += " and empenho.recursoVinculo.recurso.id in ($recurso)"; 
  }
  if(p_funcao){
    criterioPagamentoEmpenhos += " and empenho.despesa.funcao.id in (${p_funcao.join(',')})";
  }
  if(p_subfuncao){
    criterioPagamentoEmpenhos += " and empenho.despesa.subfuncao.id in (${p_subfuncao.join(',')})";
  }
  //@CON-37717: Adicionado critério pelo idCredor. Avaliar
  if(credor){
    criterioPagamentoEmpenhos += " and empenho.credor.id in (${credor.join(',')})";
  }
  if(p_marcador){
    criterioPagamentoEmpenhos += " and empenho.marcador.descricao like $marcador"
  }
    
  numeroDoc = "";
  
  dadosPagamentoEmpenhos = fontePagamentoEmpenhos.busca(campos: camposPagamentoEmpenhos, criterio: criterioPagamentoEmpenhos, ordenacao: ordenacaoPagamentosEmpenhos)

  for(pagamentosEmpenho in dadosPagamentoEmpenhos) {
    //ZERA VARIAVEL PRA REUTILIZAR
    valorAnuladoPago = 0.0;
    valorAnuladoRetido = 0.0;
    valorAnuladoBruto = 0.0;
    valorBruto = 0.0; 
    valorDesconto = 0.0;
    valorPago = 0.0;
    
        
    principalId = pagamentosEmpenho.id;
    pagamentoId = pagamentosEmpenho.id;
    empenhoId = pagamentosEmpenho.empenho.id;
    entidadeId = pagamentosEmpenho.entidade.id;
    entidadeNome = pagamentosEmpenho.entidade.nome;
    dataMov = pagamentosEmpenho.data;
    tipoDoc = (pagamentosEmpenho.restoPagar == true ? "RESTO" : "EMP.")
    numeroDoc = pagamentosEmpenho.baixa.numeroDocumento;
    numeroPagamento = pagamentosEmpenho.numeroCadastro.numero;
    numeroEmpenho = pagamentosEmpenho.empenho.numeroCadastro.numero;
    anoExerc = Caracteres.subTexto((pagamentosEmpenho.empenho.exercicio.ano+""),2,2);
    naturezaElemento = utilitarios.formatarCampo(mascaraNarureza,pagamentosEmpenho.empenho.natureza.numero);
    numeroConta = "$pagamentosEmpenho.baixa.contaBancariaEntidade.conta.numero-$pagamentosEmpenho.baixa.contaBancariaEntidade.conta.digito";
    numeroRecurso = utilitarios.formatarCampo(marcaraRecurso,pagamentosEmpenho.empenho.recursoVinculo.recurso.numero);
    descricaoRecurso = pagamentosEmpenho?.empenho?.recursoVinculo?.recurso?.descricao?:"";
    marcador = pagamentosEmpenho.empenho.marcadores

    //aproveitando a listaIdsPagamentoLiquidacao para pegar o número do processo
    //já que fazer uma busca em outra fonte aqui seria pesado (eu já testei)
    numeroProcesso = listaIdsPagamentoLiquidacao.find{ it.pagamentoId == pagamentosEmpenho.id }?.numeroProcesso?:"0/0"
    
    //se houver filtro por processo, estarei filtrando com este IF
    if(((p_processos?:false) && (numeroProcesso.toString() in p_processos)) || !(p_processos?:false)){
      listaDescricaoEmpenhoLiquidacao = [];
      
      if(p_especificacao == "E") {
        listaDescricaoEmpenhoLiquidacao << [ descricaoEspecificacao: pagamentosEmpenho.empenho.especificacao ]
      }else if (p_especificacao == "L"){
        listaDescricaoEmpenhoLiquidacao << [ descricaoEspecificacao: listaIdsPagamentoLiquidacao.find{ it.pagamentoId == pagamentosEmpenho.id }.descricaoEspecificacao ]
      }
      
      valorBruto = pagamentosEmpenho.valorTotalPagamento;
      valorDesconto = pagamentosEmpenho.valorTotalRetencao;
      valorPago = pagamentosEmpenho.baixa.valor;
      idCredor = 0;
      nomeCredor = "";
      
      if(pagamentosEmpenho.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
        idCredor = pagamentosEmpenho.empenho.credor.id;  
        nomeCredor = pagamentosEmpenho.empenho.credor.nome;  
      }else{
        if(pagamentosEmpenho.empenho.identificador in ["DIARIA"]){
          idCredor = pagamentosEmpenho.empenho.diaria.credor.id;
          nomeCredor = pagamentosEmpenho.empenho.diaria.credor.nome;
        }else{
          if(pagamentosEmpenho.empenho.identificador in ["PRECATORIO"]){
            idCredor = pagamentosEmpenho.empenho.precatorio.credor.id;
            nomeCredor = pagamentosEmpenho.empenho.precatorio.credor.nome;
          }else{
            if(pagamentosEmpenho.empenho.identificador in ["DIVIDA"]){
              idCredor = pagamentosEmpenho.empenho.divida.credor.id;
              nomeCredor = pagamentosEmpenho.empenho.divida.credor.nome;
            }
          }
        }
      }
      
      //IDENTIFICA VALOR DA ANULACAO DA DE.
      chaveMapaAnulacaoEmp = [ anulacaoPagamentoId: pagamentoId ];
      
      if(mapaAnulacaoEmp[chaveMapaAnulacaoEmp]){
        valorAnuladoPago = mapaAnulacaoEmp[chaveMapaAnulacaoEmp].valorAnuladoPago;
        valorAnuladoRetido = mapaAnulacaoEmp[chaveMapaAnulacaoEmp].valorAnuladoRetido;
        valorAnuladoBruto = mapaAnulacaoEmp[chaveMapaAnulacaoEmp].valorAnuladoBruto;
      }
      
      valorBruto = (valorBruto - valorAnuladoBruto);
      valorDesconto = (valorDesconto - valorAnuladoRetido);
      valorPago = (valorPago - valorAnuladoPago);
      
      //IDENTIFICA AS LIQUIDAÇÕES VINCULADAS AO PAGAMENTO
      listaComprovantesPagamentos = [];
      
      chaveComprovantePagamentos = [ pagamentoId: pagamentoId ];
      
      if(mapComprovantePagamentos[chaveComprovantePagamentos]) {
        listaComprovantesPagamentos = mapComprovantePagamentos[chaveComprovantePagamentos].listaComprovantesPagamentos;
        listaDescricaoEmpenhoLiquidacao = (p_especificacao == "L" ? mapComprovantePagamentos[chaveComprovantePagamentos].listaDescricaoEmpenhoLiquidacao : listaDescricaoEmpenhoLiquidacao );
      }
      
      //DSI-11839 - Complementado a condição "|| valorDesconto != 0"
      if(valorPago != 0 || valorDesconto != 0){
        if(credor != nulo){
          if(Integer.valueOf(idCredor+ "") in parametrosCredores ){
            listDataBase << [
              principalId: principalId,
              entidadeId: entidadeId,
              entidadeNome: entidadeNome,
              dataMov: dataMov,
              tipoDoc: tipoDoc,
              numeroDoc: numeroDoc,
              numeroPagamento: numeroPagamento,
              numeroEmpenho: numeroEmpenho,
              anoExerc: anoExerc,
              naturezaElemento: naturezaElemento,
              numeroConta: numeroConta,
              numeroProcesso: numeroProcesso,
              nomeCredor: nomeCredor,
              valorBruto: valorBruto,
              valorAnulado: valorAnuladoPago,
              valorDesconto: valorDesconto,
              valorPago: valorPago,
              valorRecurso: 0,
              numeroRecurso: numeroRecurso,
              descricaoRecurso: descricaoRecurso,
              listaDescricao: listaDescricaoEmpenhoLiquidacao,
              listaComprovantes: listaComprovantesPagamentos,
              listaAssinaturas: listaAssinaturas,
              marcador: marcador
            ] 
          }
        }else{
          listDataBase << [
            principalId: principalId,
            entidadeId: entidadeId,
            entidadeNome: entidadeNome,
            dataMov: dataMov,
            tipoDoc: tipoDoc,
            numeroDoc: numeroDoc,
            numeroPagamento: numeroPagamento,
            numeroEmpenho: numeroEmpenho,
            anoExerc: anoExerc,
            naturezaElemento: naturezaElemento,
            numeroConta: numeroConta,
            numeroProcesso: numeroProcesso,
            nomeCredor: nomeCredor,
            valorBruto: valorBruto,
            valorAnulado: valorAnuladoPago,
            valorDesconto: valorDesconto,
            valorPago: valorPago,
            valorRecurso: 0,
            numeroRecurso: numeroRecurso,
            descricaoRecurso: descricaoRecurso,
            listaDescricao: listaDescricaoEmpenhoLiquidacao,
            listaComprovantes: listaComprovantesPagamentos,
            listaAssinaturas: listaAssinaturas,
            marcador: marcador
          ]
        }
      } //fim verificação valor
    } //fim filtro processo
  }
  
  /*VALORES DE RETENÇÕES ANULADAS*/
  fonteAnulacaoRetencao = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;
  camposAnulacaoRetencao = "id,anulacao.id, anulacao.anulacao.entidade.id, anulacao.anulacao.exercicio.ano, retencaoVinculo.valor, anulacao.anulacao.data, anulacao.restoPagar," 
  camposAnulacaoRetencao += "anulacao.liquidacao.empenho.despesa.acao.id, anulacao.liquidacao.empenho.despesa.organograma.numero, anulacao.liquidacao.empenho.despesa.natureza.numero,"
  camposAnulacaoRetencao += "anulacao.liquidacao.empenho.numeroCadastro.numero, anulacao.liquidacao.empenho.recursoVinculo.recurso.id, anulacao.liquidacao.empenho.credor.id,"
  camposAnulacaoRetencao += "anulacao.liquidacao.empenho.divida.credor.id, anulacao.liquidacao.empenho.precatorio.credor.id, anulacao.liquidacao.id"
  ordenacaoAnulacaoRetencao = "anulacao.id asc";
  criterioAnulacaoRetencao = "anulacao.exercicio.ano = $exercicio";
  
  if(entidade){
    criterioAnulacaoRetencao += " and anulacao.entidade.id in ($entidade)";
  }
  //@CON-37717: Adicionado critério pelo idCredor. Avaliar
  if(credor){
    criterioAnulacaoRetencao += " and retencaoVinculo.credor.id in (${credor.join(',')})";
  }
  if(p_marcador){
    criterioAnulacaoRetencao += " and empenho.marcador.descricao like $marcador"
  }
  
  dadosAnulacaoRetencao = fonteAnulacaoRetencao.busca(campos: camposAnulacaoRetencao,
                                                      criterio: criterioAnulacaoRetencao,
                                                      ordenacao: ordenacaoAnulacaoRetencao )
  
  for(anulacaoRet in dadosAnulacaoRetencao) {
    valorRetidoAnl = anulacaoRet?.retencaoVinculo?.valor?:0.0;
    
    ChaveRet = [ liquidacao: anulacaoRet.anulacao.liquidacao.id ];
    
    if(mapaRetencoesAnlLiq[ChaveRet]){
      mapaRetencoesAnlLiq[ChaveRet] = [ valorRetidoAnl: mapaRetencoesAnlLiq[ChaveRet].valorRetidoAnl + valorRetidoAnl ]
    }else{
      mapaRetencoesAnlLiq[ChaveRet] = [ valorRetidoAnl: valorRetidoAnl ]
    }
    
  } //FIM ANULAÇÃO RETENÇÃO
  
  /*VALORES DE RETENÇÕES LIQUIDACÃO*/
  fonteRetencao = Dados.contabilidade.v1.retencoes.liquidacoes;
  camposRetencao = "id,liquidacao(entidade(id,nome), exercicio(ano), id, especificacao, data, restoPagar,numeroCadastro(numero),empenho(id,numeroCadastro(numero), recursoVinculo(recurso(id,numero,descricao))," 
  camposRetencao += "credor(id,nome),diaria(credor(id,nome)), divida(credor(id,nome)), precatorio(credor(id,nome)),especificacao,identificador, processoAdministrativo(numeroProcesso,anoProcesso)," 
  camposRetencao += "despesa(acao(id), natureza(numero),organograma(numero)), natureza(numero),exercicio(ano))), retencaoVinculo(valor), retencaoVinculo.id,"
  camposRetencao += "liquidacao.camposAdicionais.padrao(ano_processo_desp, processo_desp)"
  criterioRetencao = "liquidacao.exercicio.ano = $exercicio";
  ordenacaoRetencao = "liquidacao.id asc";
  
  if(anulacoes == "N"){
    criterioRetencao += " and liquidacao.data >= $dataInicial and liquidacao.data <= $dataFinal";
  }
  if(entidade){
    criterioRetencao += " and liquidacao.entidade.id in ($entidade)";
  }
  if(tipoDocumento == "E"){
    criterioRetencao += " and liquidacao.restoPagar = false";
  }
  if(tipoDocumento == "R"){
    criterioRetencao += " and liquidacao.restoPagar = true";
  }
  if(acao){
    acao = ("" + acao).expressao(~/[\[\]]/).substituirPor("");
    criterioRetencao += " and liquidacao.empenho.despesa.acao.id in ($acao)";
  }
  if(organograma){
    criterioRetencao += Caracteres.substituir(criterioOrganograma,"pagamento.", "liquidacao.");
  }
  
  if(natureza) {
    criterioRetencao += " and (";
    for(map in natureza.indexed()) {
      if(map.key == 0){
        criterioRetencao += "liquidacao.empenho.natureza.numero like '$map.value%'";
      } else {
        criterioRetencao += " or liquidacao.empenho.natureza.numero like '$map.value%'";
      }
    }
    criterioRetencao += ")";
  }
  
  if(numerosEmpenhos){
    criterioRetencao += Caracteres.substituir(criterioEmpenhos,"numeroCadastro.numero", "liquidacao.empenho.numeroCadastro.numero");
  }
  if(recurso){
    //recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
    criterioRetencao += " and liquidacao.empenho.recursoVinculo.recurso.id in ($recurso)";
  }
  if(p_funcao){
    criterioRetencao += " and liquidacao.empenho.despesa.funcao.id in (${p_funcao.join(',')})";
  }
  if(p_subfuncao){
    criterioRetencao += " and liquidacao.empenho.despesa.subfuncao.id in (${p_subfuncao.join(',')})";
  }
  //@CON-37717: Adicionado critério pelo idCredor. Avaliar
  if(credor){
    criterioAnulacaoRetencao += " and retencaoVinculo.credor.id in (${credor.join(',')})";
  }
  
  liquidacaoIdAux = 0
  
  dadosRetencao = fonteRetencao.busca(campos: camposRetencao,
                                      criterio: criterioRetencao,
                                      ordenacao: ordenacaoRetencao)
  
  if(p_marcador){
    dadosRetencao = dadosRetencao.findAll{it.liquidacao.empenho.marcadores.expressao(~/"$marcador"/).encontrouPadrao()}
  }
  
  for(ret in dadosRetencao) {
    fonteEmpRet = Dados.contabilidade.v1.empenhos;
    camposEmpRet = "id,numeroCadastro(numero),recursoVinculo(recurso(id,numero,descricao)),credor(id,nome),diaria(credor(id,nome)),divida(credor(id,nome)),precatorio(credor(id,nome)),especificacao,identificador,processoAdministrativo(numeroProcesso,anoProcesso),despesa(acao(id),natureza(numero),organograma(numero)),natureza(numero),exercicio(ano), camposAdicionais.padrao(processo_desp, ano_processo_desp)"
    criterioEmpRet = "id = $ret.liquidacao.empenho.id"
    dadosEmpRet = fonteEmpRet.busca(campos:camposEmpRet, criterio:criterioEmpRet, primeiro:true)

    //ZERA VARIAVEL PRA REUTILIZAR
    valorAnuladoPago = 0.0;
    valorAnuladoRetido = 0.0;
    valorAnuladoBruto = 0.0;
    valorBruto = 0.0;
    valorDesconto = 0.0;
    valorPago = 0.0;
    valorRetidoAnl = 0.0;
    
    principalId = ret.liquidacao.id;
    pagamentoId = ret.liquidacao.id;
    empenhoId = dadosEmpRet.id;
    entidadeId = dadosEmpRet.entidade.id;
    entidadeNome = ret.liquidacao.entidade.nome;
    dataMov = ret.liquidacao.data;
    tipoDoc = (ret.liquidacao.restoPagar == true ? "RESTO" : "EMP.");
    numeroDoc = "";
    numeroPagamento = ret.liquidacao.numeroCadastro.numero;
    numeroEmpenho = dadosEmpRet.numeroCadastro.numero;
    anoExerc = Caracteres.subTexto((dadosEmpRet.exercicio.ano+""),2,2);
    naturezaElemento = utilitarios.formatarCampo(mascaraNarureza, dadosEmpRet.natureza.numero);
    numeroConta = "0";
    numeroRecurso = utilitarios.formatarCampo(marcaraRecurso, dadosEmpRet.recursoVinculo.recurso.numero);
    descricaoRecurso = dadosEmpRet.recursoVinculo.recurso.descricao;

    //aproveitando a listaIdsPagamentoLiquidacao para pegar o número do processo
    //já que fazer uma busca em outra fonte aqui seria pesado (eu já testei)
    numeroProcesso = listaIdsPagamentoLiquidacao.find{ it.liquidacaoId == ret.liquidacao.id }?.numeroProcesso?:"0/0"
    
    //se houver filtro por processo, estarei filtrando com este IF
    if(((p_processos?:false) && (numeroProcesso.toString() in p_processos)) || !(p_processos?:false)){
      listaDescricaoEmpenhoLiquidacao = [];
      
      if(p_especificacao in ["E","L"]) {
        if(p_especificacao == "E") {
          listaDescricaoEmpenhoLiquidacao << [ descricaoEspecificacao: dadosEmpRet.especificacao ]
        }else{
          listaDescricaoEmpenhoLiquidacao << [ descricaoEspecificacao: ret.liquidacao.especificacao ]
        }
      }
      
      //IDENTIFICA OS COMPROVANTES DA LIQUIDACAO
      listaComprovantesLiquidacao = [];
      
      chaveComprovanteLiquidacao = [ liquidacaoId: ret.liquidacao.id ];
      
      if(mapComprovanteLiquidacao[chaveComprovanteLiquidacao]){
        listaComprovantesLiquidacao = mapComprovanteLiquidacao[chaveComprovanteLiquidacao].listaComprovantesLiquidacao;
      }
      
      if(dadosEmpRet.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
        idCredor = dadosEmpRet.credor.id;
        nomeCredor = dadosEmpRet.credor.nome;
      }else{
        if(dadosEmpRet.identificador in ["DIARIA"]){
          idCredor = dadosEmpRet.diaria.credor.id;
          nomeCredor = dadosEmpRet.diaria.credor.nome;
        }else{
          if(dadosEmpRet.identificador in ["PRECATORIO"]){
            idCredor = dadosEmpRet.precatorio.credor.id;
            nomeCredor = dadosEmpRet.precatorio.credor.nome;
          }else{
            if(dadosEmpRet.identificador in ["DIVIDA"]){
              idCredor = dadosEmpRet.divida.credor.id;
              nomeCredor = dadosEmpRet.divida.credor.nome;
            }
          }
        }
      }
      
      valorBruto = 0.00;
      valorDesconto = ret.retencaoVinculo.valor;
      valorPago = 0.00;
      
      //Criação do Mapa com valor da retencao
      //IDENTIFICA VALOR DA ANULACAO DA RET.
      ChaveRet = [ liquidacao: ret.liquidacao.id ];
      
      if(mapaRetencoesAnlLiq[ChaveRet]){
        valorRetidoAnl = mapaRetencoesAnlLiq[ChaveRet].valorRetidoAnl
      }
      
      if(liquidacaoIdAux != ret.liquidacao.id){
        valorDesconto = (valorDesconto - valorRetidoAnl);
      }
      
      liquidacaoIdAux = ret.liquidacao.id;
      valorRetidoAnl = 0.0;
      
      if(valorDesconto != 0) {
        if(credor != nulo) {
          if(Integer.valueOf(idCredor+ "") in parametrosCredores) {
            Chave = [
              principalId: principalId,
              entidadeId: entidadeId,
              entidadeNome: entidadeNome,
              dataMov: dataMov,
              tipoDoc: tipoDoc,
              numeroDoc: numeroDoc,
              numeroPagamento: numeroPagamento,
              numeroEmpenho: numeroEmpenho,
              anoExerc: anoExerc,
              naturezaElemento: naturezaElemento,
              numeroConta: numeroConta,
              numeroProcesso: numeroProcesso,
              nomeCredor: nomeCredor,
              valorBruto: valorBruto,
              valorAnulado: valorAnuladoPago,
              valorPago: valorPago,
              valorRecurso: 0,
              numeroRecurso: numeroRecurso,
              descricaoRecurso: descricaoRecurso,
              listaDescricao: listaDescricaoEmpenhoLiquidacao,
              listaComprovantes: listaComprovantesLiquidacao,
              marcador: marcador
            ];
            
            if(mapaRetencao[Chave]) {
              mapaRetencao[Chave] = [ valorDesconto: mapaRetencao[Chave].valorDesconto + valorDesconto ]
            }else{
              mapaRetencao[Chave] = [ valorDesconto: valorDesconto ]
            }
          }
        }else{
          Chave = [
            principalId: principalId,
            entidadeId: entidadeId,
            entidadeNome: entidadeNome,
            dataMov: dataMov,
            tipoDoc: tipoDoc,
            numeroDoc: numeroDoc,
            numeroPagamento: numeroPagamento,
            numeroEmpenho: numeroEmpenho,
            anoExerc: anoExerc,
            naturezaElemento: naturezaElemento,
            numeroConta: numeroConta,
            numeroProcesso: numeroProcesso,
            nomeCredor: nomeCredor,
            valorBruto: valorBruto,
            valorAnulado: valorAnuladoPago,
            valorPago: valorPago,
            valorRecurso: 0,
            numeroRecurso: numeroRecurso,
            descricaoRecurso: descricaoRecurso,
            listaDescricao: listaDescricaoEmpenhoLiquidacao,
            listaComprovantes: listaComprovantesLiquidacao,
            marcador: marcador
          ];
          
          if(mapaRetencao[Chave]){
            mapaRetencao[Chave] = [ valorDesconto: mapaRetencao[Chave].valorDesconto + valorDesconto ]
          }else{
            mapaRetencao[Chave] = [ valorDesconto: valorDesconto ]
          }
        }
      } //fim verificação valor
    } //fim filtro processo
  } //FIM RETENÇÃO LIQUIDAÇÃO 
  
  //@CON-27933 - Adicionada condição não apresentar dados das retenções quando utilizado filtro por Conta Bancária.
  if(conta == null){
    mapaRetencao.each { a, b ->
      listDataBase << [
        principalId: a.principalId,
        entidadeId: a.entidadeId,
        entidadeNome: a.entidadeNome,
        dataMov: a.dataMov,
        tipoDoc: a.tipoDoc,
        numeroDoc: a.numeroDoc,
        numeroPagamento: a.numeroPagamento,
        numeroEmpenho: a.numeroEmpenho,
        anoExerc: a.anoExerc,
        naturezaElemento: a.naturezaElemento,
        numeroConta: a.numeroConta,
        numeroProcesso: a.numeroProcesso,
        nomeCredor: a.nomeCredor,
        valorBruto: b.valorDesconto,
        valorAnulado: a.valorAnuladoPago,
        valorDesconto: b.valorDesconto,
        valorPago: a.valorPago,
        valorRecurso: 0,
        numeroRecurso: a.numeroRecurso,
        descricaoRecurso: a.descricaoRecurso,
        listaDescricao: a.listaDescricaoEmpenhoLiquidacao,
        listaComprovantes: a.listaComprovantesLiquidacao,
        listaAssinaturas: listaAssinaturas,
        marcador: a.marcador
      ]
    }
  }
} //fim documentos de empenho

/*BUSCA DADOS DOS PAGAMENTOS DAS DESPESA EXTRA*/
mapRecursoDex = [:];
mapaRetencaoDex = [:];
mapaAnulacaoDex = [:];
mapComprovanteDex = [:];
listaComprovantesDex = [];

//DADOS DA RETENÇÃO DA DESPESA EXTRA
def idDespesaExtra = [];

if(tipoDocumento in ["T","D"]) {
  fonteDE = Dados.contabilidade.v1.despesasExtras.busca(
    campos: "id", 
    criterio: "entidade.id in ($entidade) and baixa.data >= $dataInicial and baixa.data <= $dataFinal and estadoCadastro.prontoOuEmConversao = true") // TODO : Talvez criar um filtro pela(s) entidade(s) para agilizar essas informações
     
  fonteDE = fonteDE.collect{it}.findAll{it.tipo in listaTipos}
    idDespesaExtra = fonteDE.collect{ it -> it.id }
      
  if(idDespesaExtra.size() == 0) idDespesaExtra << 0 ; // criando esse critério fake para não trazer nada de movimentação e o relatório cair fora dessa logica...
  
  if(recurso) {
    criteriosDE = "despesaExtra.baixa.data >= $dataInicial and despesaExtra.baixa.data <= $dataFinal and estadoCadastro.prontoOuEmConversao = true";
    criterioRecDE = "despesaExtra.baixa.data >= $dataInicial and despesaExtra.baixa.data <= $dataFinal";
    
    ordenacaoDespesaExtra = "despesaExtra.id asc";
    
    if(entidade){
      criteriosDE += " and despesaExtra.entidade.id in ($entidade)";
      criterioRecDE += " and despesaExtra.entidade.id in ($entidade)";
    }
    if(conta){
      criteriosDE += " and despesaExtra.baixa.contaBancariaEntidade.id in ($idContas)";
      criterioRecDE += " and despesaExtra.baixa.contaBancariaEntidade.id in ($idContas)";
    }
    if(credor){
      criteriosDE += " and despesaExtra.credor.id in (${credor.join(',')})";
      criterioRecDE += " and despesaExtra.credor.id in (${credor.join(',')})";
    }
    criteriosDE += " and recursoVinculo.recurso.id in ($recurso)";
    criterioRecDE += " and recursoVinculo.recurso.id in ($recurso)";
    
    def idDespesaExtraRecurso = [];
    for(pag in idDespesaExtra.collate(300)){
      newCriterio = criterioRecDE.concat(" and despesaExtra.id in (${pag.join(',')})");
      for(de in Dados.contabilidade.v1.recursos.despesasExtras.busca(campos: "despesaExtra.id", criterio: newCriterio)) {
        idDespesaExtraRecurso << de.despesaExtra.id;
      }
    }
    
        if(idDespesaExtraRecurso.size() > 0){
      idDespesaExtra = idDespesaExtraRecurso.unique();
    }else{
      idDespesaExtra = [];
      idDespesaExtra << 0
    }
  }
  
  // @CON-27634 - Inclusão de filtro pelo organograma na Despesa extra (organograma de origem da classificação)
  if(organograma) {
    def criterioOrigem = "";
    def idDespesaExtraOrigem = [];
    if(estagioEfetivacaoRetencao == "L"){
      //criterioOrganograma = Caracteres.substituir(criterioOrganograma,"pagamento.empenho.despesa.organograma.", "liquidacaoOrganograma.");
      //criterioOrigem = criterioOrganograma.substituir("and (pagamento.empenho.despesa.organograma.", "liquidacaoOrganograma.").substituir("or pagamento.empenho.despesa.organograma.", "or liquidacaoOrganograma.");
    }else{
      //criterioOrganograma = Caracteres.substituir(criterioOrganograma,"pagamento.empenho.despesa.organograma.", "pagamentoOrganograma.");
      //criterioOrigem = criterioOrganograma.substituir("and (pagamento.empenho.despesa.organograma.", "pagamentoOrganograma.").substituir("or pagamento.empenho.despesa.organograma.", "or pagamentoOrganograma.");
    }
    criterioOrigem = Caracteres.substituir(criterioOrigem,")", "");    
        for(pag in idDespesaExtra.collate(300)){
      newCriterio = criterioOrigem.concat("classificacaoDespesaExtra.despesaExtra.id in (${pag.join(",")})")
      fonteOrgan = Dados.contabilidade.v1.origensClassificacoesDespesasExtras.busca(
        campos: "classificacaoDespesaExtra.despesaExtra.id,liquidacaoOrigem.empenho.despesa.organograma.numero,pagamentoOrigem.empenho.despesa.organograma.numero", 
        criterio: newCriterio
      )
      
      if(p_marcador){
        fonteOrgan = fonteOrgan.findAll{it.liquidacaoOrigem.empenho.marcadores(~/"$marcador"/).encontrouPadrao()}
      }
      
      for(origem in fonteOrgan){
        if(estagioEfetivacaoRetencao == "L"){
                              if("$origem.liquidacaoOrigem.empenho.despesa.organograma.numero" in arrayFilterOrgan){
            idDespesaExtraOrigem << origem.classificacaoDespesaExtra.despesaExtra.id;
          }
        }else{
                              if("$origem.pagamentoOrigem.empenho.despesa.organograma.numero" in arrayFilterOrgan){
                                    idDespesaExtraOrigem << origem.classificacaoDespesaExtra.despesaExtra.id;
          }
        }
      }
    }
    
        if(idDespesaExtraOrigem.size() > 0) {
      idDespesaExtra = idDespesaExtraOrigem.unique()
    }else{
      idDespesaExtra = [] 
      idDespesaExtra << 0
    }
    
  }
  
  // @CON-38822 - Inclusão de filtro pela ação na Despesa extra (ação de origem da classificação)
  if(acao) {
    // acao = acao.join(',');
    arrayFilterAcao = acao;
    // arrayFilterAcao = acao.dividir(~/,/)
                    def idDespesaExtraAcao = [];
    for(pag in idDespesaExtra.collate(300)){
      fonteOrgan = Dados.contabilidade.v1.origensClassificacoesDespesasExtras.busca(
        campos: "classificacaoDespesaExtra.despesaExtra.id,liquidacaoOrigem.empenho.despesa.acao(id,numero),pagamentoOrigem.empenho.despesa.acao(id,numero)", 
        criterio: "classificacaoDespesaExtra.despesaExtra.id in (${pag.join(',')})"
      )
      
      if(p_marcador){
        fonteOrgan = fonteOrgan.findAll{it.liquidacaoOrigem.empenho.marcadores(~/"$marcador"/).encontrouPadrao()}
      }
      
      for(origem in fonteOrgan){
        if(estagioEfetivacaoRetencao == "L"){
          idAcao = origem.liquidacaoOrigem.empenho.despesa.acao.id;
          for(i in arrayFilterAcao) {
            if(i == String.valueOf(idAcao)) idDespesaExtraAcao << origem.classificacaoDespesaExtra.despesaExtra.id;
          }
        }else{
          idAcao = origem.pagamentoOrigem.empenho.despesa.acao.id
          for(i in arrayFilterAcao) {
            if(i == String.valueOf(idAcao)) idDespesaExtraAcao << origem.pagamentoOrigem.empenho.despesa.acao.id;
          }
        }
      }
    }
        if(idDespesaExtraAcao.size() > 0) {
      idDespesaExtra = idDespesaExtraAcao.unique()
    }else{
      idDespesaExtra = [] 
      idDespesaExtra << 0
    }
    
  }
  
  // @Adicionado para paranavai, visita dirlei..
  if(p_funcao || p_subfuncao) {
    
    def arrayFuncao = p_funcao;
    def arraySubfuncao = p_subfuncao;
    def isFuncao = (p_funcao == null) ? false : true;
    def isSubfuncao = (p_subfuncao == null) ? false : true;
    def idDespesaExtraFunSubFunc = [];
    
    for(pag in idDespesaExtra.collate(300)){
      
      fonteOrgan = Dados.contabilidade.v1.origensClassificacoesDespesasExtras.busca(
        campos: "classificacaoDespesaExtra.despesaExtra.id,liquidacaoOrigem.empenho.despesa(funcao(id,numero),subfuncao(id,numero)),pagamentoOrigem.empenho.despesa(funcao(id,numero),subfuncao(id,numero))", 
        criterio: "classificacaoDespesaExtra.despesaExtra.id in (${pag.join(',')})"
      )
      
            if(p_marcador){
        fonteOrgan = fonteOrgan.findAll{it.liquidacaoOrigem.empenho.marcadores(~/"$marcador"/).encontrouPadrao()}
      }
      
      for(origem in fonteOrgan){
        
        if(estagioEfetivacaoRetencao == "L"){
          idFuncao = origem.liquidacaoOrigem.empenho.despesa.funcao.id;
          idSubfuncao = origem.liquidacaoOrigem.empenho.despesa.subfuncao.id;
          if(isFuncao){
            for(i in arrayFuncao){
              if(i == String.valueOf(idFuncao)) idDespesaExtraFunSubFunc << origem.classificacaoDespesaExtra.despesaExtra.id;
            }
          }
          if(isSubfuncao){
            for(i in arraySubfuncao){
              if(i == String.valueOf(idSubfuncao)) idDespesaExtraFunSubFunc << origem.classificacaoDespesaExtra.despesaExtra.id;
            }
          }
        }else{
          idFuncao = origem.pagamentoOrigem.empenho.despesa.funcao.id;
          idSubfuncao = origem.pagamentoOrigem.empenho.despesa.subfuncao.id;
          if(isFuncao && isSubfuncao){ // os dois são filtros;
                        isTrue = false; // variavel coringa que trabalha com as duas possibilidades de filtro
            for(i in arrayFuncao){
                            if(i == String.valueOf(idFuncao)){
                isTrue = true ;
                break;
              }
            }
            if(isTrue){
              for(i in arraySubfuncao){
                                if(i == String.valueOf(idSubfuncao)){
                  isTrue = true;
                  break;
                }else{
                  isTrue = false;
                }
              }
            }
            if(isTrue){
              idDespesaExtraFunSubFunc << origem.classificacaoDespesaExtra.despesaExtra.id;
            }
          }else if(isFuncao){ //funcao 
                        for(i in arrayFuncao){
              if(i == String.valueOf(idFuncao)) idDespesaExtraFunSubFunc << origem.classificacaoDespesaExtra.despesaExtra.id;
            }
          }else{ // subfuncao
                        for(i in arraySubfuncao){
              if(i == String.valueOf(idSubfuncao)) idDespesaExtraFunSubFunc << origem.classificacaoDespesaExtra.despesaExtra.id;
            }
          }
        }
      }
    }
    
        if(idDespesaExtraFunSubFunc.size() > 0){
      idDespesaExtra = idDespesaExtraFunSubFunc.unique();
    }else{
      idDespesaExtra = [];
      //idDespesaExtra << 0
    }
    
  }
  
  if(idDespesaExtra.size() > 0 && !(p_processos?:false)) {
    for(i in idDespesaExtra.collate(300)) {
      fonteRetencao = Dados.contabilidade.v1.retencoes.despesasExtras;
      camposRetencao = "id,retencaoVinculo.valor,despesaExtra.baixa.data,despesaExtra.exercicio.ano,despesaExtra.entidade.id,despesaExtra.id,despesaExtra.credor.id";
      
      criterioRetencao = "despesaExtra.baixa.data >= $dataInicial and despesaExtra.baixa.data <= $dataFinal and despesaExtra.id in (${i.join(',')})";
      if(entidade){
        criterioRetencao += " and despesaExtra.entidade.id in ($entidade)";
      }
      if(conta){
        criterioRetencao += " and despesaExtra.baixa.contaBancariaEntidade.id in ($idContas)";
      }
      if(credor){
        criterioRetencao += " and despesaExtra.credor.id in (${credor.join(",")})";
      }
      
      valorRetencao = 0.0;
      
      dadosRetencaoDE = fonteRetencao.busca(campos: camposRetencao, 
                                            criterio: criterioRetencao)
      
      for(retencao in dadosRetencaoDE) { 
        despesaExtraId = retencao.despesaExtra.id;
        valorRetencao = retencao.retencaoVinculo.valor;
        
        //Criação do Mapa com valor da Retenção por Id da Despesa Extra
        chaveMapaRetencaoDex = [ despesaExtraId: despesaExtraId ];
        
        if(mapaRetencaoDex[chaveMapaRetencaoDex]){
          mapaRetencaoDex[chaveMapaRetencaoDex] = [ valorRetencao: mapaRetencaoDex[chaveMapaRetencaoDex].valorRetencao + valorRetencao ]
        }else{
          mapaRetencaoDex[chaveMapaRetencaoDex] = [ valorRetencao: valorRetencao ]
        }
        
      } //FIM RETENCÂO
      
      
      //DADOS DA ANULAÇÃO DA DESPESA EXTRA
      fonteAnulacao = Dados.contabilidade.v1.anulacoes.despesasExtras;
      camposAnulacao = "id,anulacao(id,data,valor),despesaExtra.id,despesaExtra.entidade.id,despesaExtra.exercicio.ano,despesaExtra.credor.id";
      
      criterioAnulacao = "id > 0";
      if(anulacoes == "N"){
        criterioAnulacao += " and anulacao.data >= $dataInicial and anulacao.data <= $dataFinal";
      }
      if(entidade){
        criterioAnulacao += " and despesaExtra.entidade.id in ($entidade)";
      }
      if(conta){
        criterioAnulacao += " and despesaExtra.baixa.contaBancariaEntidade.id in ($idContas)";
      }
      if(credor){
        criterioAnulacao += " and despesaExtra.credor.id in (${credor.join(',')})";
      }
      if(idDespesaExtra.size() > 0){
        criterioAnulacao += " and despesaExtra.id in (${i.join(',')})";
      }
      
      dadosAnulacaoDE = fonteAnulacao.busca(campos: camposAnulacao,
                                            criterio: criterioAnulacao)
      
      for(anulacao in dadosAnulacaoDE) {
        
        despesaExtraId = anulacao.despesaExtra.id;
        valorAnulado = anulacao.anulacao.valor;
        
        //Criação do Mapa com valor da Anulação por Id da Despesa Extra
        chaveMapaAnulacaoDex = [ despesaExtraId: despesaExtraId ];
        
        if(mapaAnulacaoDex[chaveMapaAnulacaoDex]){
          mapaAnulacaoDex[chaveMapaAnulacaoDex] << [ valorAnulado: mapaAnulacaoDex[chaveMapaAnulacaoDex].valorAnulado + valorAnulado ];
        }else{
          mapaAnulacaoDex[chaveMapaAnulacaoDex] = [ valorAnulado: valorAnulado ]
        }
        
      } //FIM ANULAÇÃO
      
      
      //IDENTIFICA OS COMPROVANTES DA DESPESA EXTRA  
      if(comprovantes == "S") {
        fonteComprovantesDex = Dados.contabilidade.v1.comprovantes.despesasExtras;
        
        camposComprovantesDex  = "despesaExtra.id, comprovanteVinculo.valor, comprovanteVinculo.comprovante.credor.nome, comprovanteVinculo.comprovante.tipo.descricao,"
        camposComprovantesDex += " comprovanteVinculo.comprovante.numero, comprovanteVinculo.comprovante.data, comprovanteVinculo.comprovante.valorLiquido";
        
        criterioComprovantesDex = "despesaExtra.id in (${i.join(',')}) and despesaExtra.baixa.data >= $dataInicial and despesaExtra.baixa.data <= $dataFinal";
        if(entidade){
          criterioComprovantesDex += " and comprovanteVinculo.entidade.id in ($entidade)";
        }
        if(conta){
          criterioComprovantesDex += " and despesaExtra.baixa.contaBancariaEntidade.id in ($idContas)";
        }
        if(credor){
          criterioComprovantesDex += " and despesaExtra.credor.id in (${credor.join(',')})";
        }
        
        ordenacaoComprovantesDex = "comprovanteVinculo.comprovante.data asc";
        
        dadosComprovantesDex = fonteComprovantesDex.busca(campos: camposComprovantesDex,
                                                          criterio: criterioComprovantesDex,
                                                          ordenacao: ordenacaoComprovantesDex)
        
        for(comprovantesDex in dadosComprovantesDex) {
          
          listaComprovantesDex = [];
          
          chaveComprovanteDex = [ despesaExtraId: comprovantesDex.despesaExtra.id ];
          
          // MAP DOS COMPROVANTES DA DESPESA EXTRA
          if(mapComprovanteDex[chaveComprovanteDex]) {
            
            if(mapComprovanteDex[chaveComprovanteDex].listaComprovantesDex) {
              
              listaComprovantesDex = mapComprovanteDex[chaveComprovanteDex].listaComprovantesDex
              
              listaComprovantesDex << [ tipoComprovante: comprovantesDex.comprovanteVinculo.comprovante.tipo.descricao,
                                       numeroComprovante: comprovantesDex.comprovanteVinculo.comprovante.numero,
                                       dataComprovante: comprovantesDex.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy"),
                                       nomeCredorComprovante: comprovantesDex.comprovanteVinculo.comprovante.credor.nome,
                                       valorLiquidoComprovante: Numeros.arredonda(comprovantesDex.comprovanteVinculo.valor,2),
                                       comprovantes: comprovantes ]
              
              mapComprovanteDex[chaveComprovanteDex] << [ listaComprovantesDex: listaComprovantesDex ]
              
            }
            
          }else{
            
            listaComprovantesDex << [ tipoComprovante: comprovantesDex.comprovanteVinculo.comprovante.tipo.descricao,
                                     numeroComprovante: comprovantesDex.comprovanteVinculo.comprovante.numero,
                                     dataComprovante: comprovantesDex.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy"),
                                     nomeCredorComprovante: comprovantesDex.comprovanteVinculo.comprovante.credor.nome,
                                     valorLiquidoComprovante: Numeros.arredonda(comprovantesDex.comprovanteVinculo.valor,2),
                                     comprovantes: comprovantes ]
            
            mapComprovanteDex[chaveComprovanteDex] = [ listaComprovantesDex: listaComprovantesDex ]
            
          }
          
        }
        
      }
      
      
      //DADOS DO RECURSO DA DESPESA EXTRA
      fonteRecurso = Dados.contabilidade.v1.recursos.despesasExtras;
      
      camposRecurso = "recursoVinculo.recurso(id,descricao,numero),recursoVinculo.valor,despesaExtra.id"
      
      criterioRecurso = "despesaExtra.id in (${i.join(',')}) and despesaExtra.baixa.data >= $dataInicial and despesaExtra.baixa.data <= $dataFinal";
      
      if(entidade){
        criterioRecurso += " and recursoVinculo.entidade.id in ($entidade)";
      }
      if(conta){
        criterioRecurso += " and despesaExtra.baixa.contaBancariaEntidade.id in ($idContas)";
      }
      if(credor){
        criterioRecurso += " and despesaExtra.credor.id in (${credor.join(',')})";
      }
      
      dadosRecursosDE = fonteRecurso.busca(campos: camposRecurso, 
                                           criterio: criterioRecurso, 
                                           ordenacao: "id desc")
      
      for(recursoDespesaExtra in dadosRecursosDE) {
        
        valorRecurso = recursoDespesaExtra.recursoVinculo.valor;
        numeroRecurso = utilitarios.formatarCampo(marcaraRecurso,recursoDespesaExtra.recursoVinculo.recurso.numero);
        descricaoRecurso = recursoDespesaExtra.recursoVinculo.recurso.descricao;
        
        chaveRecursoDex = [ despesaExtraId: recursoDespesaExtra.despesaExtra.id ];
        
        // MAP DOS RECURSOS DA DESPESA EXTRA
        if(mapRecursoDex[chaveRecursoDex]) {
          
          mapRecursoDex[chaveRecursoDex] << [ valorRecurso: mapRecursoDex[chaveRecursoDex].valorRecurso + valorRecurso ]
          
        }else{
          
          mapRecursoDex[chaveRecursoDex] = [ valorRecurso: valorRecurso,
                                            numeroRecurso: numeroRecurso,
                                            descricaoRecurso: descricaoRecurso ]
          
        }
        
      }
      
      
      //DADOS DA DESPESA EXTRA
      fonteDespesaExtra = Dados.contabilidade.v1.despesasExtras;
      camposDespesaExtra ="id,entidade(id,nome,uf),exercicio.ano, data, credor(nome,id), baixa.data, numeroCadastro.numero, paga, baixa(numeroDocumento,data), dataVencimento, valor, especificacao, tipo,";  
      camposDespesaExtra += "baixa.contaBancariaEntidade.conta(id,numero,digito),especificacao"
      
      criteriosDespesaExtra = "baixa.data >= $dataInicial and baixa.data <= $dataFinal and estadoCadastro.prontoOuEmConversao = true";
      
      ordenacaoDespesaExtra = "id asc";
      
      if(entidade){
        criteriosDespesaExtra += " and entidade.id in ($entidade)";
      }
      if(conta){
        criteriosDespesaExtra += " and baixa.contaBancariaEntidade.id in ($idContas)";
      }
      if(credor){
        criteriosDespesaExtra += " and credor.id in (${credor.join(',')})";
      }
      if(idDespesaExtra.size() > 0){
        criteriosDespesaExtra += " and id in (${i.join(',')})";
      }
      
      valorDesconto = 0.0;
      valorAnulado = 0.0;
      valorRecurso = 0.0;
      numeroDoc = "";
      numeroConta = "";
      
      dadosDespesaExtra = fonteDespesaExtra.busca(campos: camposDespesaExtra,
                                                  criterio: criteriosDespesaExtra,
                                                  ordenacao: ordenacaoDespesaExtra)
      
      for(despesaExtra in dadosDespesaExtra) {
        principalId = despesaExtra.id;
        despesaExtraId = despesaExtra.id;
        entidadeId = despesaExtra.entidade.id;
        entidadeNome = despesaExtra.entidade.nome;
        dataMov = despesaExtra.baixa.data;
        tipoDoc = "D.EX.";
        numeroDoc = despesaExtra.baixa.numeroDocumento;
        numeroEmpenho = despesaExtra.numeroCadastro.numero;
        naturezaElemento = "";
        numeroConta = "$despesaExtra.baixa.contaBancariaEntidade.conta.numero-$despesaExtra.baixa.contaBancariaEntidade.conta.digito";
        numeroProcesso = "0/0";
        nomeCredor = despesaExtra.credor.nome;
        valorBruto = despesaExtra.valor;
        valorPago = despesaExtra.valor;
        anoExerc = Caracteres.subTexto((despesaExtra.exercicio.ano+""),2,2);
        marcador = "";
        
        listaDescricaoDE = [];
        if(p_especificacao != "N"){
          listaDescricaoDE << [ descricaoEspecificacao: despesaExtra.especificacao ]
        }
        
        //IDENTIFICA OS RECURSOS DA DESPESA EXTRA
        
        valorRecurso = 0;
        numeroRecurso = "";
        descricaoRecurso = "";
        
        chaveRecursoDex = [ despesaExtraId: despesaExtra.id ];
        
        if(mapRecursoDex[chaveRecursoDex]) {
          valorRecurso = mapRecursoDex[chaveRecursoDex].valorRecurso;
          numeroRecurso = mapRecursoDex[chaveRecursoDex].numeroRecurso;
          descricaoRecurso = mapRecursoDex[chaveRecursoDex].descricaoRecurso;
        }
        
        
        //IDENTIFICA OS COMPROVANTES DA DESPESA EXTRA
        listaComprovantesDex = [];
        
        chaveComprovanteDex = [ despesaExtraId: despesaExtra.id ];
        
        if(mapComprovanteDex[chaveComprovanteDex]){
          listaComprovantesDex = mapComprovanteDex[chaveComprovanteDex].listaComprovantesDex;
        }
        
        //IDENTIFICA VALOR DA ANULACAO DA DE.
        chaveMapaAnulacao = [ despesaExtraId: despesaExtra.id ];
        
        if(mapaAnulacaoDex[chaveMapaAnulacao]){
          valorAnulado = mapaAnulacaoDex[chaveMapaAnulacao].valorAnulado
        }
        
        //IDENTIFICA VALOR DA RETENCAO DA DE.
        chaveMapaRetencao = [ despesaExtraId: despesaExtra.id ];
        
        if(mapaRetencaoDex[chaveMapaRetencao]){
          valorDesconto = mapaRetencaoDex[chaveMapaRetencao].valorRetencao
        }
        
        
        valorBruto = (valorBruto - valorAnulado);
        valorPago = ((valorPago - valorDesconto) - valorAnulado);
        if(valorPago < 0){ valorPago = 0.0; }
        
        if(valorPago != 0){
          listDataBase << [
            principalId: principalId,
            entidadeId: entidadeId,
            entidadeNome: entidadeNome,
            dataMov: dataMov,
            tipoDoc: tipoDoc,
            numeroDoc: numeroDoc,
            numeroPagamento: numeroDoc,
            numeroEmpenho: numeroEmpenho,
            anoExerc: anoExerc,
            naturezaElemento: naturezaElemento,
            numeroConta: numeroConta,
            numeroProcesso: numeroProcesso,
            nomeCredor: nomeCredor,
            valorBruto: valorBruto,
            valorAnulado: valorAnulado,
            valorDesconto: valorDesconto,
            valorPago: valorPago,
            valorRecurso: valorRecurso,
            numeroRecurso: numeroRecurso,
            descricaoRecurso: descricaoRecurso,
            listaDescricao: listaDescricaoDE,
            listaComprovantes: listaComprovantesDex,
            listaAssinaturas: listaAssinaturas,
            marcador: marcador
          ]
          
        }
        //ZERA VARIAVEL PRA REUTILIZAR
        valorDesconto = 0.0;
        valorAnulado = 0.0;
      } // FIM PERCORRER DESPESA EXTRA
    } //FIM COLLATE
  }//FIM DO IF
}


def AGRUPADORES(param){
  value = []
  for(i in param.group){
    switch(i){
      case 'ENTID':
      value += param.dados.entidadeNome
      value += 'Entidade'
      break;
      case 'REC':
      value += param.dados.numeroRecurso
      value += 'Recurso'
      break;
      case 'CRE':
      value += param.dados.nomeCredor
      value += 'Credor'
      break;
      case 'CONTA':
      value += param.dados.numeroConta
      value += 'Conta Bancária'
      break;
      case 'DATA':
      value += param.dados.dataMov.formatar('dd/MM/yyyy')
      value += 'Data'
      break;
      case 'TIPO':
      value += param.dados.tipoDoc
      value += 'Tipo Documento'
      break;
      case 'DESP':
      value += param.dados.naturezaElemento
      value += 'Despesa'
      break;
      case 'MARC':
      value += param.dados.marcador
      value += 'Marcador'
      case 'PROC':
      value += param.dados.numeroProcesso
      value += 'Processo administrativo'
      break;
    }
  }
  return value
}

def group = [g1,g2,g3].unique()
(!group.findAll{it == null}.isEmpty()) ? group.remove(group.indexOf(null)) : group  // garantindo que teremos apenas os 
def newBaseList = []
for(i in listDataBase){
  def agrupador = AGRUPADORES([group : group , dados : i])
  def ln = [
    g1: agrupador[0]?:null,
    g1Desc: agrupador[1]?:null, 
    g2: agrupador[2]?:null,
    g2Desc: agrupador[3]?:null,
    g3: agrupador[4]?:null,
    g3Desc: agrupador[5]?:null,
  ]
  println ln
  ln += i
  newBaseList << ln
}

//filtrando pelo valor
if(p_pagamentos_acima?:false){
  newBaseList = newBaseList.findAll{it.valorPago >= p_pagamentos_acima}
}
if(p_pagamentos_abaixo?:false){
  newBaseList = newBaseList.findAll{it.valorPago <= p_pagamentos_abaixo}
}

for(i in newBaseList){
  fonte.inserirLinha([
    g1: i.g1 ,
    g1Desc: i.g1Desc,
    g2: i.g2 ,
    g2Desc: i.g2Desc,
    g3: i.g3 ,
    g3Desc: i.g3Desc,
    principalId: i.principalId,
    entidadeId: i.entidadeId,
    entidadeNome: i.entidadeNome,
    dataMov: i.dataMov,
    tipoDoc: i.tipoDoc,
    numeroDoc: i.numeroDoc,
    numeroPagamento: i.numeroPagamento,
    numeroEmpenho: i.numeroEmpenho,
    anoExerc: i.anoExerc,
    naturezaElemento: i.naturezaElemento,
    numeroConta: i.numeroConta,
    numeroProcesso: i.numeroProcesso,
    nomeCredor: i.nomeCredor,
    valorBruto: i.valorBruto,
    valorAnulado: i.valorAnulado,
    valorDesconto: i.valorDesconto,
    valorPago: i.valorPago,
    valorRecurso: i.valorRecurso,
    numeroRecurso: i.numeroRecurso[-1] == "." ? i.numeroRecurso.esquerda(i.numeroRecurso.size() - 1) : i.numeroRecurso,
    descricaoRecurso: i.descricaoRecurso,
    listaDescricao: i.listaDescricao,
    listaComprovantes: i.listaComprovantes,
    listaAssinaturas: i.listaAssinaturas,
    marcador: i.marcador,
    siaficIdentificacao: siaficIdentificacao
  ])
}

retornar fonte
//FONTES TRIBUTOS
FONTE_TRIBUTOS = Dados.tributos.v2;

fonteCobrancaCompartilhada = FONTE_TRIBUTOS.cobrancaCompartilhada;
fonteRegistros = FONTE_TRIBUTOS.tabelaAuxiliar.registros;
fonteParcelamentos = FONTE_TRIBUTOS.parcelamentos;
fonteParcelamentosComposicao = FONTE_TRIBUTOS.parcelamentos.composicoes;
fonteTabelasAuxiliares = FONTE_TRIBUTOS.tabelasAuxiliares;
fonteGuiasEmitidas = FONTE_TRIBUTOS.guiasEmitidas

//FONTE PROCURADORIA
FONTE_PROCURADORIA = Dados.procuradoria.v2;

fonteDividas = FONTE_PROCURADORIA.dividas;
fonteResumoDivida = FONTE_PROCURADORIA.resumoDivida;

fonteExecucoesFiscaisDividas = FONTE_PROCURADORIA.execucoesFiscaisDividas;
fonteExecucoesFiscais = FONTE_PROCURADORIA.execucoesFiscais;
fonteDocumentosDividaScript = FONTE_PROCURADORIA.documentosDividaScript;

// PARAMETROS
idsCobrancas = parametros.cobrancasCompartilhadas?.selecionados;

// MAPA ERROS
def codigosErros = [
  '00': 'Envio sem nenhuma verificação de pendência',
  '01': 'Código do município inválido.',
  '02': 'Nosso número com tamanho diferente do permitido.',
  '03': 'Nosso número já cadastrado.',
  '04': 'Data de vencimento nulo ou inválido.',
  '05': 'Valor do documento nulo ou inválido.',
  '06': 'Número de processo nulo ou inválido.',
  '07': 'Número de processo e certidão nulos.',
  '08': 'Data de distribuição nula ou inválida.',
  '09': 'Valor total da dívida nula ou inválida.',
  '10': 'Número de parcela inválido.',
  '11': 'Total de parcelas inválido.',
  '12': 'Valor Atos dos Oficiais de Justiça Avaliadores distinto da tabela de custas atual.',
  '13': 'Valor Citação pelo Correio distinto da tabela de custas atual.',
  '14': 'Valor Atos dos Escrivães distinto da tabela de custas atual.',
  '15': 'Valor CAARJ distinto.',
  '16': 'Valor Atos dos Distribuidores distinto da tabela de custas atual.',
  '17': 'Valor Acréscimo de 20% distinto da tabela de custas atual.',
  '18': 'Valor FUNDPERJ distinto da tabela de custas atual.',
  '19': 'Valor FUNPERJ distinto da tabela de custas atual.',
  '20': 'Valor FUNARPEN distinto da tabela de custas atual.',
  '21': 'Valor da Taxa Judiciária abaixo do mínimo da tabela de custas atual.',
  '22': 'Valor da Taxa Judiciária acima do máximo da tabela de custas atual.',
  '23': 'Valor da Taxa Judiciária incorreto.',
  '24': 'Valor 2% Distribuidores – Lei 6370/12 distinto da tabela de custas atual.',
  '40': 'Cadastro de contatos desatualizado.',
  '50': 'Data de pagamento nula ou inválida.',
  '99': 'Convênio não configurado para produção.',
]

login = ""
senha = ""
codOrgao = ""
codCid = ""
urlCobrancaCompartilhada = ""

dadosCobrancaCompartilhada = fonteCobrancaCompartilhada.configuracao()
percorrer (dadosCobrancaCompartilhada) { itemCobrancaCompartilhada ->
  login = itemCobrancaCompartilhada.usuarioRj ?: '';
  senha = itemCobrancaCompartilhada.senhaRj ?: '';
  codOrgao = itemCobrancaCompartilhada.codigoRj ?: '';
  codCid = itemCobrancaCompartilhada.codigoCidadeRj ?: '';
  urlCobrancaCompartilhada = itemCobrancaCompartilhada.urlCobrancaCompartilhada ?: '';
}

if(login == "" || senha == "" || codOrgao == "" || codCid == "" || urlCobrancaCompartilhada == ""){
  suspender "Favor preencher corretamente as configurações da cobrança compartilhada em: Central de Configurações >> Dividas Ativas"
}

mapaTaxas = [:]

codigoTabelaAux = fonteTabelasAuxiliares.busca(criterio: "descricao = 'Configuração Cobrança Compartilhada'", primeiro: true)
if(codigoTabelaAux.size() <= 0){
  suspender "Não foi identificado a tabela auxiliar. Favor executar o script: 'Criar tabela auxiliar de cobrança compartilhada'"
}

dadosRegistros = fonteRegistros.busca(parametros:["codigoTabelaAuxiliar":codigoTabelaAux.codigoTabelaAuxiliar])
percorrer (dadosRegistros) { itemRegistros ->
  mapaTaxas[itemRegistros.campo2] = [taxa: itemRegistros.campo1, valorTaxa: 0.00];
}

percorrer (parametros.cobrancasCompartilhadas?.selecionados) { itParam ->
  dadosPendente = fonteCobrancaCompartilhada.busca(criterio: "id = $itParam.valor")
  percorrer (dadosPendente) { itemPendente ->
    xmlBody = Arquivo.novo("body.xml", "xml", [indentar: 'S'])
    xmlBody.escreverInicioDocumento('UTF-8', '1.0')
    xmlBody.escreverInicioElemento("tem:EnviarGuiaCompartilhadaWin32_V2")
    xmlBody.escreverElementoTexto('tem:pLogin', login.toString())
    xmlBody.escreverElementoTexto('tem:pSenha', senha.toString())
    xmlBody.escreverElementoTexto('tem:pCodOrgao', codOrgao.toString())
    xmlBody.escreverElementoTexto('tem:pCodCid', codCid.toString())
    
    dtVencimento = itemPendente.parcela.dtVencimento.format('dd/MM/yyyy')
    vlrDocumento = itemPendente.valorPago
    vlrTaxas = itemPendente.valorTotalTaxas
    nossoNumero = itemPendente.nroBaixa?.toString() ?: '0';
    imprimir "nossoNumeroantes", nossoNumero, itemPendente.parcela.id
    // Como o número baixa estava vindo em branco na fonte principal, foi utilizada a fonte de guias emitidas, 
    // como pode ter mais de uma emissão e não temos como ter certeza qual foi a paga, é verificado se existe somente uma emissão até que a betha resolva o chamado CI-97418
    se (nossoNumero == '0') {
      guia = fonteGuiasEmitidas.busca(criterio: "idParcela = ${itemPendente.parcela.id} and boletoRegistrado = true")
      se (guia.size() == 1) {
        nossoNumero = guia[0].numeroBaixa.toString();
      } senao {
        nossoNumero = '0';
      }
      imprimir "nossoNumero", nossoNumero, itemPendente.parcela.id
    }
    numParcela = itemPendente.parcela.nroParcela
    numProcesso = ""
    dataUltimaDistrib = ""
    numCertidao = ""
    pDataEmissao = itemPendente.parcelamento.dhParcelamento.format('dd/MM/yyyy')
    dataPagamento = itemPendente.dataPagamento.format('dd/MM/yyyy')
    totalParcelas = itemPendente.parcelamento.qtdParcela
    
    filtroParcelamentos = "id = $itemPendente.parcelamento.id"
    dadosParcelamentos = fonteParcelamentos.busca(criterio: filtroParcelamentos)
    for(def itemParcelamentos : dadosParcelamentos){
      idTributos = fonteParcelamentosComposicao.busca(criterio: "parcelamento.id = ${itemParcelamentos.id}").collect{it -> it.divida.codigo}.min()?:0
      if(idTributos.toInteger() > 0){
        // BUSCA AS INFORMAÇÕES DO NRO PROCESSO E CDA
        dividaProc = fonteDividas.buscar(criterio: "idUnico = ${idTributos}", primeiro: true);
        idsExecucaoFiscal = fonteExecucoesFiscaisDividas.buscar(criterio: "idDivida = ${dividaProc.id} and desativado = 'NAO'").collect{it.idExecucaoFiscal}.join(",");
        execucaoFiscalProc = fonteExecucoesFiscais.buscar(criterio: "id in (${idsExecucaoFiscal}) and situacao != 'CANCELADO'", primeiro:true)
        // Caso não encontre execução ativa, busca a cancelada
        se (!execucaoFiscalProc) { execucaoFiscalProc = fonteExecucoesFiscais.buscar(criterio: "id in (${idsExecucaoFiscal}) and situacao = 'CANCELADO'", primeiro:true) }
        
        numProcesso = execucaoFiscalProc.processo
        dataUltimaDistrib = execucaoFiscalProc.dataCadastro.format('dd/MM/yyyy')
        numCertidao = fonteDocumentosDividaScript.buscar(criterio: "idDivida = $dividaProc.id").collect{it-> it.listaCdas}.min()
      }
    }
      imprimir itemPendente.taxas
      itemPendente.taxas.each{taxa ->
        imprimir taxa
        se(mapaTaxas[taxa.abreviatura]?:false){
        mapaTaxas[taxa.abreviatura]['valorTaxa'] = taxa?.valorTaxa?:0
        }
      }

    pValAtoOfJustica = mapaTaxas.find{k,v -> v.taxa == 'pValAtoOfJustica'}.value.valorTaxa
    pValAtoCitacao = mapaTaxas.find{k,v -> v.taxa == 'pValAtoCitacao'}.value.valorTaxa
    pValAtoEscrivaes = mapaTaxas.find{k,v -> v.taxa == 'pValAtoEscrivaes'}.value.valorTaxa
    pValCAARJ = mapaTaxas.find{k,v -> v.taxa == 'pValCAARJ'}.value.valorTaxa
    pValAtoDistrib = mapaTaxas.find{k,v -> v.taxa == 'pValAtoDistrib'}.value.valorTaxa
    pValAcrescimo20 = mapaTaxas.find{k,v -> v.taxa == 'pValAcrescimo20'}.value.valorTaxa
    pValTaxaJudiciaria = mapaTaxas.find{k,v -> v.taxa == 'pValTaxaJudiciaria'}.value.valorTaxa
    pValFUNDPERJ = mapaTaxas.find{k,v -> v.taxa == 'pValFUNDPERJ'}.value.valorTaxa
    pValFUNPERJ = mapaTaxas.find{k,v -> v.taxa == 'pValFUNPERJ'}.value.valorTaxa
    pValFUNARPEN = mapaTaxas.find{k,v -> v.taxa == 'pValFUNARPEN'}.value.valorTaxa
    pValDistrib2PorCento = mapaTaxas.find{k,v -> v.taxa == 'pValDistrib2PorCento'}.value.valorTaxa
    
    if (nossoNumero.size() < 7){ nossoNumero = Caracteres.repetir('0', 8 - nossoNumero.size()) + nossoNumero}
    
    xmlBody.escreverElementoTexto('tem:pNossoNumero', nossoNumero.toString())
    xmlBody.escreverElementoTexto('tem:pDataVencimento', dtVencimento.toString())
    xmlBody.escreverElementoTexto('tem:pValorDocumento', vlrDocumento.toString())
    xmlBody.escreverElementoTexto('tem:pNumProcesso', numProcesso.toString())
    xmlBody.escreverElementoTexto('tem:pDataUltimaDistrib', dataUltimaDistrib.toString())
    xmlBody.escreverElementoTexto('tem:pValTotalDivida', (vlrDocumento + vlrTaxas).toString())
    xmlBody.escreverElementoTexto('tem:pNumCertidao', numCertidao.toString().direita(11))
    xmlBody.escreverElementoTexto('tem:pNumParcela', numParcela.toString())
    xmlBody.escreverElementoTexto('tem:pTotalParcelas', totalParcelas.toString())
    xmlBody.escreverElementoTexto('tem:pValAtoOfJustica', pValAtoOfJustica.toString())
    xmlBody.escreverElementoTexto('tem:pValAtoCitacao', pValAtoCitacao.toString())
    xmlBody.escreverElementoTexto('tem:pValAtoEscrivaes', pValAtoEscrivaes.toString())
    xmlBody.escreverElementoTexto('tem:pValCAARJ', pValCAARJ.toString())
    xmlBody.escreverElementoTexto('tem:pValAtoDistrib', pValAtoDistrib.toString())
    xmlBody.escreverElementoTexto('tem:pValAcrescimo20', pValAcrescimo20.toString())
    xmlBody.escreverElementoTexto('tem:pValTaxaJudiciaria', pValTaxaJudiciaria.toString())
    xmlBody.escreverElementoTexto('tem:pValFUNDPERJ', pValFUNDPERJ.toString())
    xmlBody.escreverElementoTexto('tem:pValFUNPERJ', pValFUNPERJ.toString())
    xmlBody.escreverElementoTexto('tem:pValFUNARPEN', pValFUNARPEN.toString())
    xmlBody.escreverElementoTexto('tem:pValDistrib2PorCento', pValDistrib2PorCento.toString())
    xmlBody.escreverElementoTexto('tem:pDataEmissao', pDataEmissao.toString())
    xmlBody.escreverElementoTexto('tem:pDataPagamento', dataPagamento.toString())
    xmlBody.escreverFimElemento()
    xmlBody.escreverFimDocumento()
    
    servico = Soap.servico(urlCobrancaCompartilhada, 'http://tempuri.org/', 'tem')
    .mensagem()
    .corpo(xmlBody)
    .executar()
    
    retornoXml = servico.xml()
    
    retorno = ""
    if (retornoXml.proximoElemento("EnviarGuiaCompartilhadaWin32_V2Result")){
      retorno = retornoXml.valor()
    }
    
    imprimir "----------------------------------------------------------------------------"
    imprimir "pNumProcesso: " + numProcesso.toString()
    imprimir "pNumCertidao: " + numCertidao.toString()
    imprimir "retorno: " + retorno
    imprimir "servico", servico.conteudo()
    
    status = ""
    situacaoEnvio = ""
    motivoErro = [];
    
    retornoCods = retorno.tokenize('-')
    retornoCods.each { codigo ->
      def texto = codigosErros[codigo]
      if (texto) {
        motivoErro.add(texto)
      }
    }
    
    checkList = retornoCods.intersect(['01','02','03','04','05','06','07','08','09','10','11','40','50','99'])
    imprimir "checkList", checkList
    imprimir "retornoCods", retornoCods
    imprimir "motivoErro", motivoErro
    se (checkList.size() > 0) {
      se (checkList.contains('03')) {
        status = "RECEBIDA_TJ"
        situacaoEnvio = "ENVIADA"
        mensagemErro = null
      } senao {
        imprimir "aqui erro", 1
        status = "ENVIO_COM_ERRO"
        situacaoEnvio = "COM_ERRO"
        mensagemErro = motivoErro.join(';')
      }
    } senao {
      se (retorno == "") {
        imprimir "aqui erro", 1, "retorno", retorno
        status = "ENVIO_COM_ERRO"
        situacaoEnvio = "COM_ERRO"
        mensagemErro = servico.conteudo()
      } senao {
        status = "RECEBIDA_TJ"
        situacaoEnvio = "ENVIADA"
        mensagemErro = null
      }
    }
    
    cobrancaCompartilhada = [
      id: itemPendente.id,
      status: status,
      usuarioEnvio: usuario.id,
      situacaoEnvio: situacaoEnvio,
      idPagamento: itemPendente.idPagamento, 
      idContribuinte: itemPendente.contribuinte.id, 
      idParcela: itemPendente.parcela.id,
      motivoErro: mensagemErro
    ];
    
    imprimir "Dados: ${cobrancaCompartilhada}";
    retorno = Dados.tributos.v2.cobrancaCompartilhada.preenche(conteudo: cobrancaCompartilhada);
    imprimir "Retorno: ${retorno}";
  }
}

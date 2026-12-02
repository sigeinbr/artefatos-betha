dadosCancelar = []
dadosBusca = []
dataBusca = parametros?.dataBusca?.valor?:""
fonteTabelasAuxiliares = Dados.tributos.v2.tabelasAuxiliares;
fonteRegistros = Dados.tributos.v2.tabelaAuxiliar.registros;

// CAPTURA DADOS PARCELAMENTO
if (dataBusca == "") {
  dtCancelamento = Datas.formatar(Datas.hoje(), 'yyyy-MM-dd');
  dataValidade = Datas.hoje().formatar('yyyy-MM-dd')
} else {
  dtCancelamento = Datas.formatar(dataBusca, 'yyyy-MM-dd');
  dataValidade = dataBusca.formatar('yyyy-MM-dd')
}

fonteParcelas = Dados.tributos.v2.parcelamentos.parcelas;
fonteDebitos = Dados.tributos.v2.debitos;
fonteDividas = Dados.tributos.v2.dividas;
fonteNumerosBaixa = Dados.tributos.v2.numerosBaixa;
fonteGuiasEmitidas = Dados.tributos.v2.guiasEmitidas;


// Busca Parcelamentos Cancelados
filtroParcelas = "parcelamento.dtCancelamento >= '${dtCancelamento}' and situacao = 'CANCELADA'"
dadosParcelas = fonteParcelas.busca(criterio: filtroParcelas)
percorrer (dadosParcelas) { itemParcelas ->
  dadosBusca << [
    idDadoCanc: itemParcelas.id,
    tipoCanc : "Parcelamento"
  ]
}

// Busca Débitos Cancelados
filtroDebitos = "dhCancelamento >= '${dtCancelamento}T00:00:00.01' and dhCancelamento <= '${dtCancelamento}T23:59:59.00' and situacao in ('CANCELADA', 'ELIMINADA')"
dadosDebitos = fonteDebitos.busca(criterio: filtroDebitos)
percorrer (dadosDebitos) { itemDebitos ->
  dadosBusca << [
    idDadoCanc: itemDebitos.id,
    tipoCanc : "Debitos"
  ]
}

// Busca Dividas Cancelados
filtroDividas = "situacaoDivida = 'CANCELADA' and dataCancelamento = '${dtCancelamento}'"
dadosDividas = fonteDividas.busca(criterio: filtroDividas)
percorrer (dadosDividas) { itemDividas ->
  dadosBusca << [
    idDadoCanc: itemDividas.id,
    tipoCanc : "Dividas"
  ]  
}

listDados = dadosBusca.unique()
imprimir listDados

percorrer (listDados) {itemDados ->
  possuiGuia = "NAO"
  if (itemDados.tipoCanc == "Parcelamento") {
    filtroGuiasEmitidas = "idParcela = ${itemDados.idDadoCanc} and dtValidade >= '${dataValidade}' and idBanco = 137"
  } else if(itemDados.tipoCanc == "Debitos") {
    filtroGuiasEmitidas = "idDebito = ${itemDados.idDadoCanc} and dtValidade >= '${dataValidade}' and idBanco = 137"
  } else if (itemDados.tipoCanc == "Dividas") {
    filtroGuiasEmitidas = "idDivida = ${itemDados.idDadoCanc} and dtValidade >= '${dataValidade}' and idBanco = 137"
  }
  
  dadosGuiasEmitidas = fonteGuiasEmitidas.busca(criterio: filtroGuiasEmitidas)
  percorrer (dadosGuiasEmitidas) { itemGuiasEmitidas ->
    possuiGuia = "SIM"
    dadosCancelar << [
      nroBoleto: itemGuiasEmitidas.numeroBaixa,
      nroConvenio: itemGuiasEmitidas.convenio.nroConvenio,
      contribuinteNome: itemGuiasEmitidas?.contribuinte?.nome?:"Sem Nome Informado",
      contribuinteCpf: itemGuiasEmitidas?.contribuinte?.cpfCnpj?:"Sem Nome Informado",        
    ]
  }
  if (possuiGuia == "NAO") {
    filtroNumerosBaixa = "debito.id = ${itemDados.idDadoCanc} and dtValidade >= '${dataValidade}'"
    dadosNumerosBaixa = fonteNumerosBaixa.busca(criterio: filtroNumerosBaixa)
    percorrer (dadosNumerosBaixa) { itemNumerosBaixa ->
      dadosCancelar << [
        nroBoleto: itemNumerosBaixa.id,
        nroConvenio: itemNumerosBaixa.nroConvenio,
        contribuinteNome: itemNumerosBaixa?.debito?.contribuinte?.nome?:"Sem Nome Informado",
        contribuinteCpf: itemNumerosBaixa?.debito?.contribuinte?.cpfCnpj?:"Sem Nome Informado",        
      ]
    }
  }
}

// INICIA PROCESSO DE CANCELAMENTO
percorrer (dadosCancelar) {itemCancelamento ->  
  paramConvenio = Numeros.inteiro(itemCancelamento.nroConvenio.toString());
  paramNroBaixa = Numeros.inteiro(itemCancelamento.nroBoleto.toString());
  
  filtroTabelasAuxiliaresBol = "descricao = 'Configuração Registro Pix - BB Negocial'"
  codigoTabelaBol = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliaresBol, campos: "codigoTabelaAuxiliar", ordenacao: "id desc", primeiro: true).codigoTabelaAuxiliar
  
  dadosRegistrosBol = fonteRegistros.busca(criterios: "campo1 = ${paramConvenio}",parametros:["codigoTabelaAuxiliar":codigoTabelaBol])
  percorrer (dadosRegistrosBol) { itemRegistros ->
    convenioNro  	= itemRegistros?.campo1?:""
    qtdDiasAposVenc = Numeros.inteiro(itemRegistros?.campo2?:'0')
    qtdDiasProtesto = Numeros.inteiro(itemRegistros?.campo3?:'0')
    qtdDiasNegativ 	= Numeros.inteiro(itemRegistros?.campo4?:'0')
    orgaoNegativad	= Numeros.inteiro(itemRegistros?.campo5?:'0')
    vlrMulta	    = itemRegistros?.campo6?:""
    vlrJuros 	    = itemRegistros?.campo7?:""
    VariacaoCarteir = itemRegistros?.campo8?:""
    boletoPix		= Caracteres.maiusculo(itemRegistros?.campo9?:"")
    numeroConfig  	= Numeros.inteiro(itemRegistros?.campo10?:'0')
  }
  
  if (orgaoNegativad == 0 && qtdDiasNegativ > 0) {
    Notificacao.nova("O Órgão Negativador deve ser Preenchido quando a quantidade de dias para negativação for maior que 0. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Registro Pix - BB Negocial")
    .para(usuario.id)
    .enviar()
    
    suspender 'O Órgão Negativador deve ser Preenchido quando a quantidade de dias para negativação for maior que 0. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Registro Pix - BB Negocial'     
  }
  
  if (convenioNro == "" || VariacaoCarteir == "" || boletoPix == "" || numeroConfig == 0) {
    Notificacao.nova("Os campos Número do Convênio, Variação da Carteira, Aceita Pix e Número da Configuração são obrigatórios. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Registro Pix - BB Negocial")
    .para(usuario.id)
    .enviar()
    
    suspender 'Os campos Número do Convênio, Variação da Carteira, Aceita Pix e Número da Configuração são obrigatórios. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Registro Pix - BB Negocial'                   
  }
  
  if (boletoPix != "SIM" && boletoPix != "NAO") {
    Notificacao.nova("Informar o campo Aceita Pix como SIM, para que tenha o QRCode e NAO para que seja sem o QRCode. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Registro Pix - BB Negocial")
    .para(usuario.id)
    .enviar()
    
    suspender 'Os campos Número do Convênio, Variação da Carteira, Aceita Pix e Número da Configuração são obrigatórios. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Registro Pix - BB Negocial'
  }
  
  filtroTabelasAuxiliaresAPI = "descricao = 'Configuração Dados API - BB'"
  codigoTabelaAPI = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliaresAPI, campos: "codigoTabelaAuxiliar", ordenacao: "id desc", primeiro: true).codigoTabelaAuxiliar
  
  dadosRegistrosAPI = fonteRegistros.busca(criterios: "campo9int = ${numeroConfig}",parametros:["codigoTabelaAuxiliar":codigoTabelaAPI])
  percorrer (dadosRegistrosAPI) { itemRegistros ->
    gwAppKey  	= itemRegistros?.campo1?:""
    clientID 		= itemRegistros?.campo2?:""
    client_secret = itemRegistros?.campo3?:""
    autorization 	= itemRegistros?.campo4?:""
    nomeEntidade	= itemRegistros?.campo5?:""
    cnpjEntidade   = itemRegistros?.campo6?:""
    ambienteUsad  = Caracteres.maiusculo(itemRegistros?.campo7?:"")
    entidadeTrib  = Caracteres.maiusculo(itemRegistros?.campo8?:"")
    numeroConfig  = Numeros.inteiro(itemRegistros?.campo9?:'0')
  }
  
  if (gwAppKey == "" || clientID == "" || client_secret == "" || autorization == "" || ambienteUsad == "" || numeroConfig == 0) {
    Notificacao.nova("Os campos AppKey, Client ID, Client Secreat, Autorization, Ambiente usado e Número da Configuração são obrigatórios. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Dados API - BB")
    .para(usuario.id)
    .enviar()
    
    suspender 'Os campos AppKey, Client ID, Client Secreat, Autorization, Ambiente usado e Número da Configuração são obrigatórios. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Dados API - BB'                   
  }
  
  if (Caracteres.maiusculo(ambienteUsad) == "HOMOLOGACAO") {
    urlAuth = "https://oauth.hm.bb.com.br/oauth/token"
    urlBoleto = "https://api.hm.bb.com.br/cobrancas/v2"
  } else if (Caracteres.maiusculo(ambienteUsad) == "PRODUCAO") {
    urlAuth = "https://oauth.bb.com.br/oauth/token"
    urlBoleto = "https://api.bb.com.br/cobrancas/v2"
  } else {
    Notificacao.nova("O campo Ambiente deve ser igual a 'PRODUCAO' ou 'Homologacao'. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Dados API - BB")
    .para(usuario.id)
    .enviar()
    
    suspender "O campo Ambiente deve ser igual a 'PRODUCAO' ou 'HOMOLOGACAO'. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Dados API - BB"  
  }
  
  if (entidadeTrib != "SIM" && entidadeTrib != "NAO") {
    Notificacao.nova("O campo Mesma Entidade do Tributos deve ser igual a 'SIM' ou 'NAO'. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Dados API - BB")
    .para(usuario.id)
    .enviar()
    
    suspender "O campo Mesma Entidade do Tributos deve ser igual a 'SIM' ou 'NAO'. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Dados API - BB"
  }
  
  if (entidadeTrib == "NAO" && (nomeEntidade == "" || cnpjEntidade == "")) {
    Notificacao.nova("É obrigatório o preenchimento do campo nome da entidade e/ou o cnpj da Entidade nas hipóteses que não for a mesma entidade do Tributos. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Dados API - BB")
    .para(usuario.id)
    .enviar()
    
    suspender "É obrigatório o preenchimento do campo nome da entidade e/ou o cnpj da Entidade nas hipóteses que não for a mesma entidade do Tributos. Verifique a configuração em Configurando >> Tabelas >> Cadastros Gerais >> Configuração Dados API - BB"       
  }
  
  if (entidadeTrib == "SIM") {
    fonteEntidades = Dados.suite.licenciamento.v1.entidades;
    filtroEntidades = "id = $contextoExecucao.idEntidade"
    dadosEntidades = fonteEntidades.busca(criterio: filtroEntidades,campos: "nome, cnpj, cep, endereco, bairro, municipio(nome, estado(uf))")
    
    percorrer (dadosEntidades) { itemEntidades ->
      nomeEntidade = itemEntidades.nome
      cnpjEntidade = itemEntidades.cnpj
    }
  }    
  
  nroBoleto = "000" + paramConvenio.toString() + Caracteres.repetir('0',10 - Caracteres.tamanho(paramNroBaixa+'')) + paramNroBaixa
  imprimir 'Cancelando boleto nº: ' + itemCancelamento.nroBoleto
  
  // ******************* REGISTRA BANCO *******************************************
  
  json = Arquivo.novo ('json', 'json')
  
  json.escreverObjeto ([
    numeroConvenio: paramConvenio
  ])
  
  if (Cache.contem('token BB')) {
  imprimir "Token recuperado do Cache..."
  imprimir "Access Token: " + Cache.recuperar('token BB', '')
  accessToken = Cache.recuperar('token BB', '')
} else {
    payload = "grant_type=client_credentials&scope=cobrancas.boletos-info%20cobrancas.boletos-requisicao&client_id=" + clientID + "&client_secret=" + client_secret
    imprimir 'Autenticando serviços...'
    
    respostaAuth = Http.servico(urlAuth)
    .cabecalho("Authorization", autorization)
    .cabecalho("Content-Type", "application/json")
    .POST(payload, "application/x-www-form-urlencoded")
    
    if(respostaAuth){
      imprimir 'autenticação concluída. Obtendo Token de acesso...'
      imprimir respostaAuth.conteudo()
    }
    
    accessToken 	= respostaAuth.json().access_token
    tokenType		= respostaAuth.json().token_type
    expiresIn		= respostaAuth.json().expires_in
    
    //if(accessToken!='' || accessToken != nulo ||  accessToken != 'null'){
    if(accessToken !=nulo){
      imprimir 'Token de acesso obtido com Sucesso! Expira em '+ expiresIn/60 + ' minutos.'
      Cache.adicionar('token BB', accessToken, 7.minuto)
    }else{
      suspender 'Erro ao obter Token de Acesso!'
    }
  }
  
  //=====================================================================  
  //=====================================================================  
  // REGISTRANDO DADOS
  
  montarLink = urlBoleto + '/boletos/' + nroBoleto + '/baixar'
  //imprimir "ver se formou link -> $montarLink"
  
  envioResposta = Http.servico(montarLink)
  .parametro('gw-dev-app-key', gwAppKey)
  .cabecalho('Authorization', 'Bearer ' + accessToken )
  .cabecalho("Content-Type", "application/json")
  .POST(json, Http.JSON);
  
  imprimir '=================== DADOS ENVIADOS E REGISTRADOS ==================='
  
  //statusLote = envioResposta.codigo() + '- ' + envioResposta.resposta()
  statusLote = envioResposta.codigo()
  //imprimir 'Status -> ' + statusLote
  retorno = envioResposta.json()
  //imprimir retorno
  
  se(statusLote == 404){
    imprimir "BOLETO INEXISTENTE OU JÁ CANCELADO. VERIFIQUE O STATUS DESSE BOLETO NO RELATÓRIO DE CONSULTA DE BOLETOS. NUMERO BAIXA "+paramNroBaixa
    imprimir retorno
    imprimir '*************************************************************************************************'
  }
  se(statusLote >= 200 && statusLote <= 299) {
    retorno = envioResposta.json()
    
    imprimir "BOLETO NÚMERO: $nroBoleto CANCELADO"
    imprimir 'Retorno : ' + retorno;
    imprimir '*************************************************************************************************'
  }
  
  se(statusLote != 404 && statusLote >= 300){
    imprimir "ERRO AO CANCELAR BOLETO NÚMERO "+paramNroBaixa
    imprimir retorno
    imprimir '*************************************************************************************************'
  }
}
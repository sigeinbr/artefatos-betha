//Executa a Baixa

dataBusca = parametros?.dataBusca?.valor?:""
convenio = parametros.convenio.selecionado.valor
objectId = ""

if (dataBusca == "") {
  dataBusca = Datas.hoje()
}

fonteBaixasAutomaticas = Dados.tributosServices.v1.baixasAutomaticas;
apiBaixaAutomatica = Dados.arrecadacao.v1.baixaAutomaticaPagamentos;
fontePagamentos = Dados.tributos.v2.pagamentos;
fonteTabelasAuxiliares = Dados.tributos.v2.tabelasAuxiliares;
fonteRegistros = Dados.tributos.v2.tabelaAuxiliar.registros;

/* =========================== BUSCANDO DADOS ============================================ */

fonteConvenios = Dados.tributos.v2.convenios;
filtroConvenios = "id = $convenio"
dadosConvenios = fonteConvenios.busca(criterio: filtroConvenios,campos: "agenciaBancaria(banco(id), id), id")
percorrer (dadosConvenios) { itemConvenios ->
  convenioID = itemConvenios.id
  nroConvenio = itemConvenios.nroConvenio
  agenciaBanco = itemConvenios.agenciaBancaria.id
  bancoConvenio = itemConvenios.agenciaBancaria.banco.id
  agenciaNumero = itemConvenios.agenciaBancaria.nroAgencia
  contaCorrente = Numeros.inteiro(Caracteres.substituir(itemConvenios.contaBancaria, ".", "")).toString()
  carteira = itemConvenios.carteira 
  
  filtroTabelasAuxiliaresBol = "descricao = 'Configuração Registro Pix - BB Negocial'"
  codigoTabelaBol = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliaresBol, campos: "codigoTabelaAuxiliar", ordenacao: "id desc", primeiro: true).codigoTabelaAuxiliar
  
  dadosRegistrosBol = fonteRegistros.busca(criterios: "campo1 = ${nroConvenio}",parametros:["codigoTabelaAuxiliar":codigoTabelaBol])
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
}


/********************************************************************/
/*						GERA TOKEN JUNTO AO BB   					*/
/********************************************************************/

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

listaBoletos = []
paramIndice = 0
next = "S"
while(next != "N"){
  envioResposta = Http.servico(urlBoleto)
  .caminho('boletos')
  .parametro('gw-dev-app-key', gwAppKey)
  .parametro('indicadorSituacao', "B")
  .parametro('agenciaBeneficiario', agenciaNumero)
  .parametro('contaBeneficiario', contaCorrente)
  .parametro('carteiraConvenio', carteira)
  .parametro('variacaoCarteiraConvenio', VariacaoCarteir)
  .parametro('dataInicioMovimento', Datas.formatar(dataBusca, "dd.MM.yyyy"))
  .parametro('dataFimMovimento', Datas.formatar(dataBusca, "dd.MM.yyyy"))
  .parametro('codigoEstadoTituloCobranca', 6)
  .parametro('indice', paramIndice?:0)
  .cabecalho('Authorization', 'Bearer ' + accessToken )
  .cabecalho("Content-Type", "application/json")
  .GET()
  
  retorno = envioResposta.json()
  
  codigoRtorno = envioResposta.codigo()
  //imprimir "codigoRtorno "+codigoRtorno
  se (codigoRtorno == 400) {
    Notificacao.nova("Erro nos dados informados. Retorno: " + retorno)
    .para(usuario.id)
    .enviar()
    
    suspender "Erro nos dados informados. Retorno: " + retorno
  }
  
  if (codigoRtorno == 401 || codigoRtorno == 500){
    Notificacao.nova("Erro ao contactar API Bancária. Não encontrado dados ou API fora do ar... Tente novamente mais tarde!!")
    .para(usuario.id)
    .enviar()
    
    suspender "Erro ao contactar API Bancária. Não encontrado dados ou API fora do ar... Tente novamente mais tarde!!"
  } else if (codigoRtorno == 404) {
    Notificacao.nova("Não houveram pagamentos na data e no convenio pesquisados")
    .para(usuario.id)
    .enviar()
    
    suspender "Não houveram pagamentos na data e no convenio pesquisados"
  }
  if (retorno || retorno != null) {
    listaBoletos += retorno.boletos
    paramIndice = retorno.proximoIndice
    next = retorno.indicadorContinuidade
  } else {
    next = "N"
  }
}
numeroRegistros = paramIndice
nomeArquivo = []

buscaArquivo = (Datas.hoje() - 5)
fonteBaixasAutomaticasHomologadasEstornadas = Dados.tributos.v2.baixasAutomaticasHomologadasEstornadas;
filtroBaixasAutomaticasHomologadasEstornadas = "situacao = 'HOMOLOGADA'"
dadosBaixasAutomaticasHomologadasEstornadas = fonteBaixasAutomaticasHomologadasEstornadas.busca(criterio: filtroBaixasAutomaticasHomologadasEstornadas,campos: "convenio(id), nroArquivo", ordenacao: "id desc", primeiro:true)
numeroArquivo = Numeros.inteiro(dadosBaixasAutomaticasHomologadasEstornadas.nroArquivo.toString())

numeroArquivo ++
  possuidados = false

//imprimir listaBoletos
percorrer (listaBoletos) { itemBoletos ->
  nroBaixa = Numeros.inteiro(Caracteres.direita(itemBoletos.numeroBoletoBB,10)).toString()
  imprimir "Baixando Boleto número: " + nroBaixa
  
  dataPagamento = Date.parse("dd.MM.yyyy", itemBoletos.dataMovimento).format("yyyy-MM-dd")
  // verifica se já foi baixado algo
  filtroPagamentos = "nroBaixa = ${nroBaixa} and idConvenio = ${convenio} and dataPagamentoString = ${dataPagamento} and dataHoraEstorno is null";
  dadosPagamentos = fontePagamentos.busca(criterio: filtroPagamentos, primeiro:true);      
  se(dadosPagamentos.id > 0){
    imprimir "Boleto Já Baixado, enviando Próximo"
    continuar();
  } senao {
    possuidados = true
  }
}
if (possuidados == true) {
  dadosBaixaID = [
    dataArquivo: dataBusca,
    nomeArquivoReduzido: "BB"+Datas.formatar(dataBusca, "dd-MM-yyyy"),
    situacao: 0,
    nroArquivo:numeroArquivo,
    convenioId: convenio,
    protocoloExecucao: Execucao.atual.protocolo
  ]
  
  if (dadosBaixaID) {
    baixaAutomatica = fonteBaixasAutomaticas.cria(conteudo: dadosBaixaID);
    objectId = baixaAutomatica.id
    // imprimir 'ver se deu boa:' + objectId
  }
}
nroLinha = 0

if (objectId != "") {
  percorrer (listaBoletos) { it ->
    
    dataPagamento = Date.parse("dd.MM.yyyy", it.dataMovimento).format("yyyy-MM-dd")
    dataCredito = Date.parse("dd.MM.yyyy", it.dataCredito.toString()).format("yyyy-MM-dd")
    
    if (dataCredito == "2001-01-01" || dataCredito == "0001-01-01") {
      continuar()
    }
    
    nroBaixa = Numeros.inteiro(Caracteres.direita(it.numeroBoletoBB,10)).toString()

    nroArquivo = numeroArquivo
    dataArquivo = Datas.formatar(dataBusca, 'yyyy-MM-dd')
    valorPago = Numeros.numero(it.valorPago.toString())
    
    filtroPagamentos = "nroBaixa = ${nroBaixa} and idConvenio = ${convenio} and dataPagamentoString = ${dataPagamento.toString()} and dataHoraEstorno is null";
    dadosPagamentos = fontePagamentos.busca(criterio: filtroPagamentos, primeiro:true);
    se(dadosPagamentos.id > 0){
      continuar();
    }
    
    nroLinha ++
      
      dadosBaixa = [
        nroLinha: nroLinha,
        nroBaixa: nroBaixa,
        dataCredito: dataCredito,
        dataPagamento: dataPagamento,
        nroArquivo: nroArquivo,
        dataArquivo: dataArquivo,
        valorPago: valorPago
      ];
    imprimir 'ver Dados: ' + dadosBaixa
    imprimir 'Título Liquidado !!!';
    imprimir '---'
    apiBaixaAutomatica.cria(parametros: [baixaAutomaticaId:objectId], conteudo: dadosBaixa);
  }
}
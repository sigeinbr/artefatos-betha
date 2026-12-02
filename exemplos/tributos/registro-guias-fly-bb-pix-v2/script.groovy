FonteTributos = Dados.tributos.v2
idConvenio = parametros.idConvenio.selecionado.valor;
convenio = FonteTributos.convenios.busca(criterio: "id = ${idConvenio}", primeiro: true);
convenioGuia = convenio.cedente +''+convenio.dvCedente
removeCaracterEspecial = Scripts.removedor.importar()
guiasParaRegistrar = []
entidade = Dados.suite.licenciamento.v1.entidades.busca(primeiro: true);
fonteTabelasAuxiliares = Dados.tributos.v2.tabelasAuxiliares;
fonteRegistros = Dados.tributos.v2.tabelaAuxiliar.registros;

filtroTabelasAuxiliaresBol = "descricao = 'Configuração Registro Pix - BB Negocial'"
codigoTabelaBol = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliaresBol, campos: "codigoTabelaAuxiliar", ordenacao: "id desc", primeiro: true).codigoTabelaAuxiliar

dadosRegistrosBol = fonteRegistros.busca(criterios: "campo1 = ${convenio.nroConvenio}",parametros:["codigoTabelaAuxiliar":codigoTabelaBol])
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

// INICIA BUSCA DE DADOS PARA REGISTRO

dthj = Datas.formatar(Datas.hoje(), 'yyyy-MM-dd')
dtVencimento = Datas.formatar(Datas.hoje(), 'yyyy-MM-dd')
criterios = "sistemaOrigem != 'PROTOCOLO' and sistemaOrigem != 'TRIBUTOS' and sistemaOrigem != 'GESTAO_FISCAL' and integrado = false and guiaUnificada.id is null and dtVencimento >= '$dthj'"
imprimir criterios
camposGuia= "guiaEmitida(dtValidade, nroConvenio, convenio(cedente, carteira), valorTotal, valorMulta, valorJuro, valorCorrecao, valorDesconto, contribuinte(nome, tipoPessoa, cpfCnpj, nomeFantasia, endereco(logradouro(nome), bairro(nome), municipio(nome, estado(uf)), cep)), debito(contribuinte(tipoPessoa, endereco(cep, logradouro(nome), bairro(nome), municipio(nome, estado(uf))), cpfCnpj, nomeFantasia))), dtVencimento, dtValidade, nroConvenio, sistemaOrigem, id, cedente, vlGuia, debito(contribuinte(nome))"

guias = FonteTributos.numerosBaixa.busca(criterio: criterios, campos: camposGuia, ordenacao: 'id desc');
percorrer(guias) { numeroBaixa -> 
  if((Datas.formatar(numeroBaixa.guiaEmitida.dtValidade,'yyyy-MM-dd') >= Datas.formatar(Datas.hoje(), 'yyyy-MM-dd')) || (Datas.formatar(numeroBaixa.dtVencimento,'yyyy-MM-dd') >= Datas.formatar(Datas.hoje(), 'yyyy-MM-dd'))){    
    if((numeroBaixa.guiaEmitida.nroConvenio == convenio.nroConvenio) || (numeroBaixa.nroConvenio == convenio.nroConvenio)){
      if((numeroBaixa.sistemaOrigem.valor == 'LIVRO_ELETRONICO') || (numeroBaixa.sistemaOrigem.valor == 'E_NOTA' || numeroBaixa.sistemaOrigem.valor == 'PROTOCOLO')){
        dtVecto = numeroBaixa.dtVencimento                   
        nrosBoleto = "000" + numeroBaixa.nroConvenio + Caracteres.repetir('0',10 - Caracteres.tamanho(numeroBaixa.id+'')) + numeroBaixa.id
      }else{       
        if(numeroBaixa.sistemaOrigem.valor == 'CIDADAO_WEB'){
          dtVecto = numeroBaixa.guiaEmitida.dtValidade
          if(Datas.formatar(dtVecto, 'yyyy-MM-dd') == '1800-01-01' || dtVecto==nulo || dtVecto == ""){
            dtVecto = numeroBaixa.dtVencimento
          }
          nrosBoleto = "000" + numeroBaixa.guiaEmitida.nroConvenio + Caracteres.repetir('0',10 - Caracteres.tamanho(numeroBaixa.id+'')) + numeroBaixa.id
        }         
      }
      guiasParaRegistrar << [
        nroBaixa    : numeroBaixa.id,
        convenio	  :	numeroBaixa.guiaEmitida.nroConvenio?:numeroBaixa.nroConvenio,
        cedente	  : numeroBaixa.guiaEmitida.convenio.cedente?:numeroBaixa.cedente?:numeroBaixa.id,
        nroBoleto	  : nrosBoleto,
        carteira	  : numeroBaixa.guiaEmitida.convenio.carteira?:17,
        numeroVariacaoCarteira : numeroVariacaoCarteira,
        nossoNumero : convenioGuia+''+ Caracteres.repetir('0',10 - Caracteres.tamanho(numeroBaixa.id+'')) + numeroBaixa.id,
        dtVencimento: dtVecto,
        dtEmissao   : Datas.hoje(),
        valor       : numeroBaixa.vlGuia?:numeroBaixa.guiaEmitida.valorTotal + 0.00,
        valorJuros  : numeroBaixa.guiaEmitida.valorJuro?:0.00,
        ValorCorrecao : numeroBaixa.guiaEmitida.valorCorrecao?:0.00,
        valorMulta	: numeroBaixa.guiaEmitida.valorMulta?:0.00,
        valorDesconto : numeroBaixa.guiaEmitida.valorDesconto?:0.00,
        origemSistema : numeroBaixa.sistemaOrigem,
        pagador     : [
          nome        : removeCaracterEspecial.xdb(numeroBaixa.guiaEmitida?.contribuinte?.nome?:numeroBaixa.debito.contribuinte.nome)?:'',
          tipoPessoa	: numeroBaixa.guiaEmitida?.contribuinte?.tipoPessoa?:numeroBaixa.debito.contribuinte.tipoPessoa,
          cpf         : numeroBaixa.guiaEmitida?.contribuinte?.cpfCnpj?:numeroBaixa.debito.contribuinte.cpfCnpj?:'',
          nomeFantasia: removeCaracterEspecial.xdb(numeroBaixa.guiaEmitida?.contribuinte?.nomeFantasia?:numeroBaixa.debito.contribuinte.nomeFantasia)?:'',
          logradouro  : removeCaracterEspecial.xdb(numeroBaixa.guiaEmitida?.contribuinte?.endereco?.logradouro?.nome?:numeroBaixa.debito.contribuinte.endereco?.logradouro?.nome?:''),
          bairro      : removeCaracterEspecial.xdb(numeroBaixa.guiaEmitida?.contribuinte.endereco?.bairro?.nome?:numeroBaixa.debito.contribuinte.endereco?.bairro?.nome?:''),
          cidade      : removeCaracterEspecial.xdb(numeroBaixa.guiaEmitida?.contribuinte?.endereco?.municipio?.nome?:numeroBaixa.debito.contribuinte.endereco?.municipio?.nome?:''),
          uf          : numeroBaixa?.guiaEmitida?.contribuinte?.endereco?.municipio?.estado?.uf?:numeroBaixa?.debito?.contribuinte?.endereco?.municipio?.estado?.uf?:'',
          cep         : numeroBaixa?.guiaEmitida?.contribuinte?.endereco?.cep?:numeroBaixa?.debito?.contribuinte?.endereco?.cep?:''
        ],
        dadosAdicionais		: numeroBaixa.debito.descricaoCredito?:"."
        
      ]
    }
  }
}

//imprimir guiasParaRegistrar

//imprimir '**************************** REGISTRANDO GUIAS SELECIONADAS ******************************************'
// ******************* REGISTRA BANCO *******************************
//imprimir guiasParaRegistrar
guiasParaRegistrar.each {it ->
  dadosIntegracao = [integrado: false]
  imprimir 'Registrando Guia Numero Baixa: ' + it.nroBaixa
  
  tipoDesconto = ''
  if(it.valorDesconto == 0.00){
    tipoDesconto = 0
  } else {
    if(it.valorDesconto > 0.00){
      tipoDesconto = 1
    }
  }
  
  dataExpiracao = ''
  if(tipoDesconto == 1){
    dataExpiracao = Datas.formatar(it.dtVencimento, 'dd/MM/yyyy')
  }
  
  valorDesconto = ''
  if(tipoDesconto == 1){
    valorDesconto = it.valorDesconto
  }
  
   tipoJuros = '' 
  if(qtdDiasAposVenc.toString() == '0'){
    tipoJuros = 0
    variavelJuros = ""
  } else {
    tipoJuros = 2
  }
  
  valorJuros = ''
  if(tipoJuros == 2){
    valorJuros = vlrJuros
  }
  
  tipoMulta = '' 
  if(qtdDiasAposVenc.toString() == '0'){
    tipoMulta = 0
  } else {
    tipoMulta = 2
  }
  
  dataMulta = ''
  if(tipoMulta == 2){
    dataMulta = Datas.formatar(it.dtVencimento+1, 'dd/MM/yyyy')
  }
  
  valorMulta = ''
  if(tipoMulta == 2){
    valorMulta = vlrMulta
  }
  
  if (boletoPix == "SIM") {
    pixBoleto = "S"
  } else {
    pixBoleto = "N"
  }
  
  if (qtdDiasAposVenc.toString() == '0'){
    aceiteDiasVenc = "N"
  } else {
    aceiteDiasVenc = "S"
  }
  
  tipoInscricao = ''
  if(it.pagador.tipoPessoa.valor == 'FISICA'){
    tipoInscricao = "1"
  } else {
    if(it.pagador.tipoPessoa.valor == 'JURIDICA'){
      tipoInscricao = "2"
    }
  }
  
  json = Arquivo.novo ('json', 'json')
  
  json.escreverObjeto ([
    numeroConvenio: it.convenio,
    dataVencimento: Datas.formatar(it.dtVencimento, 'dd/MM/yyyy'),
    valorOriginal: it.valor,
    numeroCarteira: 17,
    numeroVariacaoCarteira: VariacaoCarteir,
    codigoModalidade: 1,
    dataEmissao: Datas.formatar(Datas.hoje(), 'dd/MM/yyyy'),
    valorAbatimento: 0.00,
    quantidadeDiasProtesto: qtdDiasProtesto,
    quantidadeDiasNegativacao: qtdDiasNegativ, 
    orgaoNegativador: orgaoNegativad,
    indicadorAceiteTituloVencido: aceiteDiasVenc,
    numeroDiasLimiteRecebimento: qtdDiasAposVenc,
    codigoAceite: "N",
    codigoTipoTitulo: 2, 
    descricaoTipoTitulo: "Arrecadação",
    indicadorPermissaoRecebimentoParcial: "N", 
    numeroTituloBeneficiario: it.cedente, 
    textCampoUtilizacaoBeneficiario: "GUIA INTEGRADA FLY",
    numeroTituloCliente: it.nroBoleto,
    mensagemBloquetoOcorrencia: Caracteres.esquerda(it.dadosAdicionais?:".", 30),
    desconto: [
      tipo: tipoDesconto,
      dataExpiracao: dataExpiracao,
      porcentagem: "",
      valor: valorDesconto
    ],
    segundoDesconto: [			
      dataExpiracao: "",
      porcentagem: "",
      valor: 0
    ],
    terceiroDesconto: [
      dataExpiracao: "",
      porcentagem: "",
      valor: 0
    ],
    jurosMora: [
      tipo: tipoJuros,
      porcentagem: valorJuros
    ],
    multa: [
      tipo: tipoMulta,
      data: dataMulta,
      porcentagem: valorMulta
    ],
    pagador: [
      tipoInscricao: tipoInscricao,
      numeroInscricao: it.pagador.cpf,
      nome: it.pagador.nome,
      endereco: it.pagador.logradouro,
      cep: it.pagador.cep,
      cidade: it.pagador.cidade,
      bairro: it.pagador.bairro,
      uf: it.pagador.uf,
      telefone: "",
    ],
    indicadorPix: pixBoleto
  ])
  
  //====================================================================
  //AUTENTICANDO E OBTENDO BEARER TOKEN PARA ENVIO
  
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
  
  // imprimir "*******************ENVIANDO POST JSON..."
  
  envioResposta = Http.servico(urlBoleto)
  .caminho('boletos')
  .parametro('gw-dev-app-key', gwAppKey)
  .cabecalho('Authorization', 'Bearer ' + accessToken )
  .cabecalho("Content-Type", "application/json")
  .POST(json, Http.JSON);
  
  //imprimir '=================== DADOS ENVIADOS E REGISTRADOS ==================='
  
  statusLote = envioResposta.codigo()
  retorno = envioResposta.json()
  
  if (statusLote != 201 && statusLote != 200) {
    se(retorno.errors) {
      imprimir "ERRO NA EMISSÃO DA GUIA. MOTIVO -> " + retorno.errors.message
      imprimir "*****************************************************************************"
    }
    se (retorno.erros) {
      // Notificacao.nova("ERRO NA EMISSÃO DA GUIA. MOTIVO -> " + retorno.erros.menssagem)
      // .para(usuario.id)
      // .enviar()
      se (retorno.erros.codigo[0] == '4874915') {
        dadosIntegracao = [integrado: true]
        imprimir "GUIA JÁ REGISTRADA"
        imprimir "*****************************************************************************"
      }
      imprimir "Dados errados ou Incompletos. Motivo." + retorno
      imprimir "*****************************************************************************"
    }   
  } else {
    dadosIntegracao = [integrado: true]
    imprimir "Boleto registrado com sucesso. Numero baixa: " + Caracteres.direita(retorno.numero, 9)
    imprimir "********************************************************************************"
  }
  FonteTributos.numeroBaixa.altera(parametros: [nroBaixa: it.nroBaixa], conteudo: dadosIntegracao)
}
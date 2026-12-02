/***********************************************************************************************************************************/
/*				EMISSÃO DE BOLETOS PELO WEBSERVICE DO BANCO DO BRASIL - COBRANÇAS COM PIX										   */
/***********************************************************************************************************************************/
/* Desenvolvido por Gabriel Aita Rocha																							   */
/* Dia 03/01/2021																												   */
/* Versão 1.0 - Conforme Manual 																								   */
/**********************************************************************************************************************************/

//Para funcionamento, é necessario preencher as variaveis abaixo:

//Variaveis de autorização, conseguidas atravez de um cadastro no bb developers
vGwAppKey		= ""
vClient_id     	= ""
vClient_secret  = ""
vAutorization 	= "" //Certificar que o "Basic" veio

//Variavel da variação da Carteira (tem que botar na mão, nao possui campo no cadastro)
vNumeroVariacaoCarteira = 00

//Informação para o Beneficiário do boleto, caso tenha
vCampoUtilizacaoBeneficiario = "PREFEITURA MUNICIPAL DE COLOCAR NOME"

//BeneficiarioFinal
vTipoInscricao = 2 //alterar caso necessario 
vNumeroInscricao = 0000000000000
vNomeBeneficiario = "MUNICIPIO DE COLOCAR NOME"




/*****************************************************************************************************************************************/

gwAppKey		= vGwAppKey
client_id     	= vClient_id
client_secret  	= vClient_secret
autorization 	= vAutorization


esquema = [ 
  idTransferenciaImoveis: Esquema.caracter,
  nroConvenio: Esquema.caracter,
  boletoNumero: Esquema.caracter,
  nroBaixa: Esquema.caracter,
  idReceitaDiversa: Esquema.caracter,
  receitas: Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter, 
      abreviatura: Esquema.caracter,
      valor: Esquema.numero
    ])
  ),
  nroParcela: Esquema.caracter,
  classificacaoGuia: Esquema.caracter,
  idImovel: Esquema.caracter,
  parcelaUnica: Esquema.caracter,
  idContribuinte: Esquema.caracter,
  nomeContribuinte: Esquema.caracter,
  ano: Esquema.caracter,
  valorDocumento: Esquema.numero,
  valorTaxas: Esquema.numero,
  valorDevido: Esquema.numero,
  valorJuro: Esquema.numero,
  valorMulta: Esquema.numero,
  valorCorrecao: Esquema.numero,
  valorTributo: Esquema.numero,
  valorDesconto: Esquema.numero,
  valorBeneficios: Esquema.numero,
  valorJurosFinan: Esquema.numero,
  valorTotal: Esquema.numero,
  idContribuicoes: Esquema.caracter,
  idEconomico: Esquema.caracter,
  dataVencimento: Esquema.caracter,
  totalAcrescimos: Esquema.numero,
  endereco: Esquema.caracter,
  quantidadeParcelas: Esquema.caracter,
  tipoCadastro: Esquema.caracter,
  descricaoServico: Esquema.caracter,
  observacao: Esquema.caracter,
  descricaoCreditoTributario: Esquema.caracter,
  dataVencimentoOriginal: Esquema.caracter,
  nroParcelamento: Esquema.caracter,
  cedente: Esquema.caracter,
  carteira: Esquema.caracter,
  referente: Esquema.caracter,
  inscricaoImobiliaria: Esquema.caracter,
  quadra: Esquema.caracter,
  lote: Esquema.caracter,
  loteamento: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  qrCodeUrl: Esquema.caracter,
  qrCodeTxId: Esquema.caracter,
  qrCodeEmv: Esquema.caracter,
  linhaDigitavel: Esquema.caracter,
  codigoBarraNumerico: Esquema.caracter,
  beneficiarioAgencia: Esquema.caracter
];
registraLinha = []
gerarGuias = []

fonte = Dados.dinamico.v2.novo(esquema);

FONTE_TRIBUTOS = Dados.tributos.v2;

enumerador = importar "enumerador";

emitir = FONTE_TRIBUTOS.emissaoGuias.busca(parametros: [ protocoloEmissao: parametros.protocolo?.valor ]);

composicoes = [];
idsParcelamentos = emitir.collect { it.parcela?.parcelamento?.id }.findAll { it != null}.collate(10);
idsParcelamentos.each { values ->
  idString = values.join(',');
  se (idString && !idString.vazio()) {
    composicoes += FONTE_TRIBUTOS.parcelamentos.composicoes.agrupadas
    .busca(criterio: "parcelamento.id in ($idString)")
    .collect { item -> item };
      }
}

agrp = emitir.groupBy { it -> it.numeroBaixa };
  
  agrp.each { numeroBaixa, guias ->
    
    percorrer(guias) { guia->
      
      idEconomico = null;
      idTransferenciaImoveis = null;
      idReceitaDiversa = null;
      idProjeto = null;
      nroParcela = null;
      idImovel = null;
      parcelaUnica = 'NAO';
      idContribuinte=null;
      codigoContribuinte=null;
      nomeContribuinte = null;
      ano = '';
      idContribuicoes = null;
      tipoCadastro = null;
      receitas = [];
      valorTaxas = 0;
      valorDesconto = 0;
      valorBeneficio = 0;
      quantidadeParcelas = 0;
      descricaoServico = null;
      observacao = null;
      descricaoCredito = null;
      nroParcelamento = "";
      codigoContribuinte = null;
      valorMulta = 0;
      valorJuro = 0;
      valorCorrecao = 0;
      valorTributo = 0;
      inscricaoImobiliaria = "";
      quadra = "";
      lote = "";
      loteamento = "";
      cpfCnpj = "";
      criterioEndereco = "";
      referente = null;
      
      se (enumerador.converter(guia.classificacao).valor == "DEBITO") {
        se(guia.debito.dtVencimento < Datas.hoje()) {
          dataVencimentoOriginal = guia.dtValidade
        } senao {
          dataVencimentoOriginal = guia.debito.dtVencimento
        }
        idTransferenciaImoveis = guia.debito.idTransferenciaImoveis;
        idReceitaDiversa = guia.debito.idReceitaDiversa;
        idProjeto = guia.debito.idObra;
        nroParcela = guia.debito.nroParcela;
        idImovel = guia.debito.idImovel;
        parcelaUnica = enumerador.converter(guia.debito.unica).valor;
        idContribuinte = guia.debito.contribuinte.id;
        codigoContribuinte = guia.debito.contribuinte.codigo;
        nomeContribuinte = guia.debito.contribuinte.nome;
        idContribuicoes = guia.debito.idContribuicao;
        idEconomico = guia.debito.idEconomico;
        ano = '' + guia.debito.ano;
        tipoCadastro = enumerador.converter(guia.debito.tipoCadastro).valor;
        descricaoServico = guia.debito.descricaoTipoServico;
        observacao = guia.debito.comentarioReceitaDiversa;
        descricaoCredito = guia.debito.descricaoCredito;
        dataVencimentoOriginal = dataVencimentoOriginal;
        dataValidade = guia.dtValidade;
        quantidadeParcelas = guia.debito.qtdParcelas;
        referente = guia.debito.referente.descricao;
        cpfCnpj = guia.debito.contribuinte.cpfCnpj;
        inscricaoImobiliaria = inscricaoImobiliaria;
        lote = lote;
        quadra = quadra;
        loteamento = loteamento;
      } senao {
        se (enumerador.converter(guia.classificacao).valor == "DIVIDA_ATIVA") {
          se(guia.divida.dataVencimento < Datas.hoje()) {
            dataVencimentoOriginal = guia.dtValidade
          } senao {
            dataVencimentoOriginal = guia.divida.dataVencimento
          }
          idTransferenciaImoveis = guia.divida.idTransferenciaImoveis
          idReceitaDiversa = guia.divida.idReceitaDiversa;
          idProjeto = guia.divida.idObra;
          idContribuicoes = guia.divida.idContribuicaoMelhoria;
          nroParcela = guia.divida.parcela;
          idImovel = guia.divida.idImovel;
          idEconomico = guia.divida.idEconomico;
          codigoContribuinte = guia.divida.contribuinte.codigo;
          idContribuinte = guia.divida.contribuinte.id;
          nomeContribuinte = guia.divida.contribuinte.nome;
          ano = '' + guia.divida.ano;
          tipoCadastro = enumerador.converter(guia.divida.referente.tipo).valor;;
            descricaoServico = guia.divida.descricaoTipoServico;
          observacao = guia.divida.comentarioReceitaDiversa;
          descricaoCredito = guia.divida.creditoTributario.descricao;
          dataVencimentoOriginal = dataVencimentoOriginal;
          dataValidade = guia.dtValidade;
          referente = guia.divida.referente.descricao;
          cpfCnpj = guia.contribuinte.cpfCnpj;
        } senao {
          
          ano = composicoes.findAll{it.idParcelamento == guia.parcela.parcelamento.id}.collect{it.ano}.minus(nulo).sort().join(', ');
          se (ano.vazio()) {
            ano = guia.parcela.parcelamento.anoParcelamento;
          }
          se(guia.parcela.dtVencimento < Datas.hoje()) {
            dataVencimentoOriginal = guia.dtValidade
          } senao {
            dataVencimentoOriginal = guia.parcela.dtVencimento
          }
          nroParcela = guia.parcela.nroParcela;
          idContribuinte = guia.parcela.parcelamento.contribuinte.id;
          codigoContribuinte = guia.parcela.parcelamento.contribuinte.codigo;
          nomeContribuinte = guia.parcela.parcelamento.contribuinte.nome;
          tipoCadastro = "PARCELAMENTO";
          dataVencimentoOriginal = dataVencimentoOriginal;
          nroParcelamento = guia.parcela.parcelamento.nroParcelamento;
          quantidadeParcelas = guia.parcela.parcelamento.qtdParcela;
          descricaoCredito = "Parcelamento";
          descricaoServico = "";
          cpfCnpj = guia.contribuinte.cpfCnpj;
        }
      }
      
      criterioEndereco = "classificacao = 'CONTRIBUINTE' and id = $idContribuinte";
      
      se (tipoCadastro == 'IMOVEIS') {
        retornoImoveis = FONTE_TRIBUTOS.imoveis.busca(criterio: "id = $idImovel");
        inscricaoImobiliaria = "";  
        percorrer(retornoImoveis) {
          inscricaoImobiliaria = item.inscricaoImobiliariaFormatada;
          quadra = item.quadra;
          lote = item.lote;
          loteamento = item.loteamento.nome
        }
        
        criterioEndereco = "classificacao = 'IMOVEIS' and id = $idImovel";
        
      } senao {
        se (tipoCadastro == 'ECONOMICOS') {
          criterioEndereco = "classificacao = 'ECONOMICOS' and id = $idEconomico";
        }
      }
      
      enderecoCarne = FONTE_TRIBUTOS.enderecoCorrespondencia.busca(criterio: criterioEndereco, primeiro: true);
      enderecoDescritivo = '';
      
      se (enderecoCarne?.logradouro != null) {
        enderecoDescritivo = enderecoCarne.logradouro?.tipoLogradouroDescricao + ' ' + 
          enderecoCarne.logradouro?.nome + ', Nº ' + enderecoCarne.numero + ' - ' + 
          enderecoCarne.bairro?.nome + '  - ' + enderecoCarne.logradouro?.municipio?.nome + 
          "(" + enderecoCarne.logradouro?.municipio?.estado?.uf + ")" + "(" + enderecoCarne.cep + ")";
      }
      
      percorrer(guia.receitas) { r -> 
        receitas << [descricao: r.receita.descricao, abreviatura: r.receita.abreviatura, valor: (r.valorOriginal - r.valorDesconto)];
      }
      
      dtVencimento = Datas.dataHora(guia.dataVcto?.ano, guia.dataVcto?.mes, guia.dataVcto?.dia, 12, 00); //resolve datas no horário de verão
      dataValidade = guia.dtValidade;
      
      linha = [
        idTransferenciaImoveis: idTransferenciaImoveis,
        nroConvenio: guia.convenio.nroConvenio,
        boletoNumero: "000" + guia.convenio.nroConvenio + Caracteres.repetir('0',10 - Caracteres.tamanho(guia.numeroBaixa+'')) + guia.numeroBaixa, //Composto de 000 + número do convênio (7 digitos) + 10 digitos qualquer de identificador (Usado o número de baixa) EX: 00031285570000032798,
        nroBaixa: guia.numeroBaixa,
        //configParcela_descricao: guia?.parcela?.parcelamento?.configParcelamento?.descricao?:'',
        idReceitaDiversa: idReceitaDiversa,
        idProjeto: idProjeto,
        nroParcela: nroParcela,
        classificacaoGuia: enumerador.converter(guia.classificacao).valor,
        idImovel: idImovel,
        parcelaUnica: parcelaUnica,
        idContribuinte: codigoContribuinte,
        nomeContribuinte: nomeContribuinte,
        codigoIdCont: idContribuinte,
        ano: ano,
        valorDocumento: guia.valorOriginal,
        receitas: receitas,
        valorTaxas: valorTaxas,
        valorDevido: guia.valorOriginal + guia.valorJuroFinanciamento + guia.valorJuro + guia.valorMulta + guia.valorCorrecao,
        valorJuro: guia.valorJuro,
        valorMulta: guia.valorMulta,
        valorCorrecao: guia.valorCorrecao,
        valorTributo: guia.valorDevido,
        valorDesconto: guia.valorDesconto,
        valorBeneficios: guia.valorBeneficio,
        valorJurosFinan: guia.valorJuroFinanciamento,
        idContribuicoes: idContribuicoes,
        idEconomico: idEconomico,
        dataVencimento: dtVencimento,
        dataValidade: guia.dtValidade,
        totalAcrescimos: guia.valorCorrecao + guia.valorJuro + guia.valorMulta,
        endereco: enderecoDescritivo,
        quantidadeParcelas: quantidadeParcelas,
        tipoCadastro: tipoCadastro,
        descricaoServico: descricaoServico,
        observacao: observacao,
        descricaoCreditoTributario: descricaoCredito,
        dataVencimentoOriginal: dataVencimentoOriginal,
        nroParcelamento: nroParcelamento?:0,
        cedente: guia.convenio.cedente,
        aceite: 'SIM',
        carteira: guia.convenio.carteira,
        moeda: 'R$',
        referente: referente,
        inscricaoImobiliaria: inscricaoImobiliaria?:0,
        quadra: quadra?:0,
        lote: lote?:0,
        loteamento: loteamento?:0,
        cpfCnpj: cpfCnpj,
        tipoPessoa: guia.contribuinte.tipoPessoa,
        cep: guia.contribuinte.endereco.cep,
        cidade: guia.contribuinte.endereco.municipio.nome,
        bairro: guia.contribuinte.endereco.bairro.nome,
        uf: guia.contribuinte.endereco.municipio.estado.uf,
      ];
      //imprimir linha
      registraLinha << linha
    }  
  }

// ******************* REGISTRA BANCO *******************************

imprimir 'ver linhas registro: ' + registraLinha

registraLinha.each { it ->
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
    dataExpiracao = Datas.formatar(it.dataVencimento, 'dd/MM/yyyy')
  }
  
  valorDesconto = ''
  if(tipoDesconto == 1){
    valorDesconto = it.valorDesconto
  }
  
  tipoJuros = '' 
  if(it.valorJuros == 0.00){
    tipoJuros = 0
  } else {
    if(it.valorJuros > 0.00){
      tipoJuros = 1
    }
  }
  
  valorJuros = ''
  if(tipoJuros == 1){
    valorJuros = it.valorJuros
  }
  
  tipoMulta = '' 
  if(it.valorMulta == 0.00){
    tipoMulta = 0
  } else {
    if(it.valorMulta > 0.00){
      tipoMulta = 1
    }
  }
  
  dataMulta = ''
  if(tipoMulta == 1){
    dataMulta = Datas.formatar(it.dataValidade+1, 'dd/MM/yyyy')
  }
  imprimir "Data da multa: $dataMulta"
  
  valorMulta = ''
  if(tipoMulta == 1){
    valorMulta = it.valorMulta
  }
  
  tipoInscricao = ''
  if(it.tipoPessoa.valor == 'FISICA'){
    tipoInscricao = "1"
  } else {
    if(it.tipoPessoa.valor == 'JURIDICA'){
      tipoInscricao = "2"
    }
  }
  
  json = Arquivo.novo ('json', 'json')
 
  json.escreverObjeto ([
    numeroConvenio: it.nroConvenio,
    dataVencimento: Datas.formatar(it.dataVencimentoOriginal, 'dd/MM/yyyy'),
    valorOriginal: it.valorDevido,
    numeroCarteira: it.carteira,
    numeroVariacaoCarteira: vNumeroVariacaoCarteira, //não possui campo na base, informado na mão
    codigoModalidade: 1, //não possui na base, informado na mão
    dataEmissao: Datas.formatar(Datas.hoje(), 'dd/MM/yyyy'),
    valorAbatimento: it.valorBeneficios,
    quantidadeDiasProtesto: 0.00, //verificar com o cliente se utiliza esse campo
    quantidadeDiasNegativacao: 0.00, //verificar com o cliente se utiliza esse campo
    orgaoNegativador: 0, //caso use o campo acima, informe o orgão a ser usado (10 - SERASA ou 11)
    indicadorAceiteTituloVencido: "N", //Informa se aceita o pagamento do titulo vencido, acrescido de multa e juros
    numeroDiasLimiteRecebimento: "0", //Quantidade de dias a serem considerados, caso a resposta do campo anterior seja "S"
    codigoAceite: "N", //Equivalente ao "SIM", onde o pagador tem ciência da cobrança
    codigoTipoTitulo: 2, //Ler manual referente aos tipos de Titulos de pagamentos
    descricaoTipoTitulo: "Arrecadação", //Descrição qualquer referente ao tipo acima
    indicadorPermissaoRecebimentoParcial: "N", //Permite ou não receber somente parte do valor do boleto
    numeroTituloBeneficiario: it.nroBaixa, //Número que identificará o beneficiário no boleto (exemplo, o ID da entidade)
    campoUtilizacaoBeneficiario: vCampoUtilizacaoBeneficiario, //Informação para o Beneficiário do boleto, caso tenha
    numeroTituloCliente: it.boletoNumero, //Composto de 000 + número do convênio (7 digitos) + 10 digitos qualquer de identificador (Usado o número de baixa) EX: 00031285570000032798
    mensagemBloquetoOcorrencia: Caracteres.esquerda(it.observacao?:'.',30),
    desconto: [
      tipo: tipoDesconto,
      dataExpiracao: dataExpiracao, //Até quando o desconto pode ser dado
      porcentagem: "",
      valor: valorDesconto
    ],
    segundoDesconto: [			//Usar apenas nas hipóteses de mais de um tipo de desconto no mesmo boleto
      dataExpiracao: "",
      porcentagem: "",
      valor: 0
    ],
    terceiroDesconto: [			//Usar apenas nas hipóteses de mais de um tipo de desconto no mesmo boleto
      dataExpiracao: "",
      porcentagem: "",
      valor: 0
    ],
    jurosMora: [
      tipo: "",
      valor: ""
    ],
    multa: [
      tipo: 0,
      data: "",
      valor: ""
    ],
    pagador: [
      tipoInscricao: tipoInscricao,
      numeroInscricao: it.cpfCnpj,
      nome: it.nomeContribuinte,
      endereco: it.endereco,
      cep: it.cep,
      cidade: it.cidade,
      bairro: it.bairro,
      uf: it.uf,
      telefone: "", // seria bom ter nessa fonte o telefone do contribuinte
    ],
    

    beneficiarioFinal: [				//dados do cliente
      tipoInscricao: vTipoInscricao,
      numeroInscricao: vNumeroInscricao,
      nome: vNomeBeneficiario
    ],
    indicadorPix: "S" //informa se terá PIX.
  ])
  imprimir json
  
  //====================================================================
  //AUTENTICANDO E OBTENDO BEARER TOKEN PARA ENVIO
  
  urlAuth = "https://oauth.bb.com.br"
  payload = "grant_type=client_credentials&scope=cobrancas.boletos-info%20cobrancas.boletos-requisicao&client_id=" + client_id + "&client_secret=" + client_secret
  imprimir 'Autenticando serviços...'
  
  respostaAuth = Http.servico(urlAuth)
  .caminho("/oauth/token")
  .cabecalho("Authorization", autorization)
  .cabecalho("Content-Type", "application/json")
  .POST(payload, "application/x-www-form-urlencoded")
  
  
  //	ESCREVE RESPOSTA AUTENTICACAO
  //	jsonRespAuth = Arquivo.novo('RespAuth.txt', 'txt', [indentar: 'N'])
  //    jsonRespAuth.escrever(respostaAuth.conteudo())
  //    jsonRespAuth.fechar()
  //    Resultado.arquivo(jsonRespAuth)
  //    jsonRespAuth = Arquivo.ler(jsonRespAuth, 'txt')
  
  if(respostaAuth){
    imprimir 'autenticação concluída. Obtendo Token de acesso...'
  }
  
  accessToken 	= respostaAuth.json().access_token
  tokenType		= respostaAuth.json().token_type
  expiresIn		= respostaAuth.json().expires_in
  imprimir accessToken
  
  //if(accessToken!='' || accessToken != nulo ||  accessToken != 'null'){
  if(accessToken !=nulo){
    imprimir 'Token de acesso obtido com Sucesso! Expira em '+ expiresIn/60 + ' minutos.'
  }else{
    suspender 'Erro ao obter Token de Acesso!'
  }
  
  //=====================================================================  
  //=====================================================================  
  // REGISTRANDO DADOS
  
  
  imprimir "*******************ENVIANDO POST JSON..."
  
  envioResposta = Http.servico('https://api.bb.com.br/cobrancas/v2/boletos')
  .parametro('gw-dev-app-key', gwAppKey)
  .cabecalho('Authorization', 'Bearer ' + accessToken )
  .cabecalho("Content-Type", "application/json")
  .POST(json, Http.JSON);
  imprimir '=================== DADOS ENVIADOS E REGISTRADOS ==================='
  
  retorno = envioResposta.json()
  imprimir 'REGISTRO DADOS ' + retorno
  
  carteiraRet = retorno.numeroCarteira
  QRCodeURL = retorno.qrCode?.url?:''
  QRCodeTXID = retorno.qrCode?.txId?:''
  QRCodeTXEMV = retorno.qrCode?.emv?:''
  linhaDigitavelRet = retorno.linhaDigitavel
  codigoBarrasRet = retorno.codigoBarraNumerico
  agenciaRet = retorno.beneficiario?.agencia?:0
  
  statusCode = envioResposta.codigo()
  imprimir statusCode
  
  idTransferenciaImoveis = it.idTransferenciaImoveis
  nroConvenio = it.nroConvenio
  idReceitaDiversa = it.idReceitaDiversa
  nroParcela = it.nroParcela
  classificacaoGuia = it.classificacaoGuia
  idImovel = it.idImovel
  parcelaUnica = it.parcelaUnica
  codigoContribuinte = it.codigoIdCont
  idContribuinte = it.idContribuinte
  nomeContribuinte = it.nomeContribuinte
  ano = it.ano
  valorDocumento = it.valorDocumento
  receitas = it.receitas
  valorTaxas = it.valorTaxas
  valorDevido  = it.valorDevido
  valorJuro = it.valorJuro
  valorMulta = it.valorMulta
  valorCorrecao = it.valorCorrecao
  valorTributo = it.valorDevido
  valorDesconto  = it.valorDesconto
  valorBeneficios = it.valorBeneficios
  valorJurosFinan = it.valorJurosFinan
  idContribuicoes = it.idContribuicoes
  idEconomico = it.idEconomico
  dataVencimento = Datas.formatar(it.dataVencimento,'dd.MM.yyyy')
  totalAcrescimos = it.totalAcrescimos
  endereco = it.endereco
  quantidadeParcelas = it.quantidadeParcelas
  tipoCadastro = it.tipoCadastro
  descricaoServico = it.descricaoServico
  observacao = it.observacao
  descricaoCreditoTributario = it.descricaoCreditoTributario
  dataVencimentoOriginal = Datas.formatar(it.dataVencimentoOriginal, 'dd.MM.yyyy')
  nroParcelamento = it.nroParcelamento
  cedente = it.cedente
  carteira = carteiraRet
  referente = it.referente
  inscricaoImobiliaria = it.inscricaoImobiliaria
  quadra = it.quadra
  lote = it.lote
  loteamento = it.loteamento
  cpfCnpj = it.cpfCnpj
  convenioCont = it.nroConvenio
  nroBaixaCont = it.nroBaixa
  nroBoletoCont = it.boletoNumero
  // ########################################## VERIFICA A SEGUNDA VIA #######################################################
  se (statusCode >= 300 && (statusCode == 400 && retorno.erros.codigo[0] != '4874915')) {
    se(retorno.erros){
      Notificacao.nova("ERRO NA EMISSÃO DA GUIA T. MOTIVO -> " + retorno.erros.mensagem?:'')
      .para(usuario.id)
      .enviar()
      suspender "ERRO NA EMISSÃO DA GUIA T. MOTIVO -> " + retorno.erros.mensagem?:''
    }
    se(retorno.errors){
      Notificacao.nova("ERRO NA EMISSÃO DA GUIA. MOTIVO -> " + retorno.errors.message?:'')
      .para(usuario.id)
      .enviar()
      suspender "ERRO NA EMISSÃO DA GUIA. MOTIVO -> " + retorno.errors.message?:''   
    }
  }
  
  se (statusCode >= 200 && statusCode <= 299){
    linhas = [
      idTransferenciaImoveis: idTransferenciaImoveis,
      nroConvenio: nroConvenio,
      boletoNumero: nroBoletoCont,
      nroBaixa: nroBaixaCont,
      idReceitaDiversa: idReceitaDiversa,
      nroParcela: nroParcela,
      classificacaoGuia: classificacaoGuia,
      idImovel: idImovel,
      parcelaUnica: parcelaUnica,
      codigoContribuinte: codigoContribuinte,
      idContribuinte: idContribuinte,
      nomeContribuinte: nomeContribuinte,
      ano: ano,
      valorDocumento: valorDocumento,
      receitas: receitas,
      valorTaxas: valorTaxas,
      valorDevido: valorDevido,
      valorJuro: valorJuro,
      valorMulta: valorMulta,
      valorCorrecao: valorCorrecao,
      valorTributo: valorDevido,
      valorDesconto: valorDesconto,
      valorBeneficios: valorBeneficios,
      valorJurosFinan: valorJurosFinan,
      idContribuicoes: idContribuicoes,
      idEconomico: idEconomico,
      dataVencimento: dataVencimento,
      totalAcrescimos: totalAcrescimos,
      endereco: endereco,
      quantidadeParcelas: quantidadeParcelas,
      tipoCadastro: tipoCadastro,
      descricaoServico: descricaoServico,
      observacao: observacao,
      descricaoCreditoTributario: descricaoCreditoTributario,
      dataVencimentoOriginal: dataVencimentoOriginal,
      nroParcelamento: nroParcelamento,
      cedente: cedente,
      carteira: carteira,
      referente: referente,
      inscricaoImobiliaria: inscricaoImobiliaria,
      quadra: quadra,
      lote: lote,
      loteamento: loteamento,
      cpfCnpj: cpfCnpj,
      qrCodeUrl: QRCodeURL,
      qrCodeTxId: QRCodeTXID,
      qrCodeEmv: QRCodeTXEMV,
      linhaDigitavel: linhaDigitavelRet,
      codigoBarraNumerico: codigoBarrasRet,
      beneficiarioAgencia: agenciaRet    
    ];
  }
  se (statusCode == 400 && retorno.erros.codigo[0] == '4874915'){
    
    paramConvenio = convenioCont;
    paramNroBaixa = nroBaixaCont;
    enumerador = importar "enumerador";
    FONTE_TRIBUTOS = Dados.tributos.v2
    
    nroBoleto = nroBoletoCont    
    
    // ######################################### BUSCA CADASTROS BANCÁRIOS ###################################################
    
    httpServico = 'https://api.bb.com.br/cobrancas/v2/boletos'    
    imprimir 'URL ' + urlAuth
    
    // ########################################## INICIO DE GERAÇÃO DAS GUIAS #############################################
    
    fonteGuias = Dados.tributos.v2.guiasEmitidas;
    filtroNumerosBaixa = "numeroBaixa = $paramNroBaixa"
    dadosGuias = fonteGuias.busca(criterio: filtroNumerosBaixa)
    percorrer (dadosGuias) { guia ->
      idEconomico = null;
      idTransferenciaImoveis = null;
      idReceitaDiversa = null;
      idProjeto = null;
      nroParcela = null;
      idImovel = null;
      parcelaUnica = 'NAO';
      idContribuinte=null;
      codigoContribuinte=null;
      nomeContribuinte = null;
      ano = '';
      idContribuicoes = null;
      tipoCadastro = null;
      receitas = [];
      valorTaxas = 0;
      valorDesconto = 0;
      valorBeneficio = 0;
      quantidadeParcelas = 0;
      descricaoServico = null;
      observacao = null;
      descricaoCredito = null;
      nroParcelamento = "";
      codigoContribuinte = null;
      valorMulta = 0;
      valorJuro = 0;
      valorCorrecao = 0;
      valorTributo = 0;
      inscricaoImobiliaria = "";
      quadra = "";
      lote = "";
      loteamento = "";
      cpfCnpj = "";
      criterioEndereco = "";
      referente = null;
      
      se (enumerador.converter(guia.classificacao).valor == "DEBITO") {
        se(guia.debito.dtVencimento < Datas.hoje()) {
          dataVencimentoOriginal = guia.dtValidade
        } senao {
          dataVencimentoOriginal = guia.debito.dtVencimento
        }
        idTransferenciaImoveis = guia.debito.idTransferenciaImoveis;
        idReceitaDiversa = guia.debito.idReceitaDiversa;
        idProjeto = guia.debito.idObra;
        nroParcela = guia.debito.nroParcela;
        idImovel = guia.debito.idImovel;
        parcelaUnica = enumerador.converter(guia.debito.unica).valor;
        idContribuinte = guia.debito.contribuinte.id;
        codigoContribuinte = guia.debito.contribuinte.codigo;
        nomeContribuinte = guia.debito.contribuinte.nome;
        idContribuicoes = guia.debito.idContribuicao;
        idEconomico = guia.debito.idEconomico;
        ano = '' + guia.debito.ano;
        tipoCadastro = enumerador.converter(guia.debito.tipoCadastro).valor;
        descricaoServico = guia.debito.descricaoTipoServico;
        observacao = guia.debito.comentarioReceitaDiversa;
        descricaoCredito = guia.debito.descricaoCredito;
        dataVencimentoOriginal = dataVencimentoOriginal;
        dataValidade = guia.dtValidade;
        quantidadeParcelas = guia.debito.qtdParcelas;
        referente = guia.debito.referente.descricao;
        cpfCnpj = guia.debito.contribuinte.cpfCnpj;
        inscricaoImobiliaria = inscricaoImobiliaria;
        lote = lote;
        quadra = quadra;
        loteamento = loteamento;
      } senao {
        se (enumerador.converter(guia.classificacao).valor == "DIVIDA_ATIVA") {
          se(guia.divida.dataVencimento < Datas.hoje()) {
            dataVencimentoOriginal = guia.dtValidade
          } senao {
            dataVencimentoOriginal = guia.divida.dataVencimento
          }
          idTransferenciaImoveis = guia.divida.idTransferenciaImoveis
          idReceitaDiversa = guia.divida.idReceitaDiversa;
          idProjeto = guia.divida.idObra;
          idContribuicoes = guia.divida.idContribuicaoMelhoria;
          nroParcela = guia.divida.parcela;
          idImovel = guia.divida.idImovel;
          idEconomico = guia.divida.idEconomico;
          codigoContribuinte = guia.divida.contribuinte.codigo;
          idContribuinte = guia.divida.contribuinte.id;
          nomeContribuinte = guia.divida.contribuinte.nome;
          ano = '' + guia.divida.ano;
          tipoCadastro = enumerador.converter(guia.divida.referente.tipo).valor;;
            descricaoServico = guia.divida.descricaoTipoServico;
          observacao = guia.divida.comentarioReceitaDiversa;
          descricaoCredito = guia.divida.creditoTributario.descricao;
          dataVencimentoOriginal = dataVencimentoOriginal;
          dataValidade = guia.dtValidade;
          referente = guia.divida.referente.descricao;
          cpfCnpj = guia.contribuinte.cpfCnpj;
        } senao {
          ano = composicoes.findAll{it.idParcelamento == guia.parcela.parcelamento.id}.collect{it.ano}.minus(nulo).sort().join(', ');
          se (ano.vazio()) {
            ano = guia.parcela.parcelamento.anoParcelamento;
          }
          se(guia.parcela.dtVencimento < Datas.hoje()) {
            dataVencimentoOriginal = guia.dtValidade
          } senao {
            dataVencimentoOriginal = guia.parcela.dtVencimento
          }
          nroParcela = guia.parcela.nroParcela;
          idContribuinte = guia.parcela.parcelamento.contribuinte.id;
          codigoContribuinte = guia.parcela.parcelamento.contribuinte.codigo;
          nomeContribuinte = guia.parcela.parcelamento.contribuinte.nome;
          tipoCadastro = "PARCELAMENTO";
          dataVencimentoOriginal = dataVencimentoOriginal;
          nroParcelamento = guia.parcela.parcelamento.nroParcelamento;
          quantidadeParcelas = guia.parcela.parcelamento.qtdParcela;
          descricaoCredito = "Parcelamento";
          descricaoServico = "";
          cpfCnpj = guia.contribuinte.cpfCnpj;
        }
      }
      
      criterioEndereco = "classificacao = 'CONTRIBUINTE' and id = $idContribuinte";
      
      se (tipoCadastro == 'IMOVEIS') {
        retornoImoveis = FONTE_TRIBUTOS.imoveis.busca(criterio: "id = $idImovel");
        inscricaoImobiliaria = "";  
        percorrer(retornoImoveis) {
          inscricaoImobiliaria = item.inscricaoImobiliariaFormatada;
          quadra = item.quadra;
          lote = item.lote;
          loteamento = item.loteamento.nome
        }
        
        criterioEndereco = "classificacao = 'IMOVEIS' and id = $idImovel";
        
      } senao {
        se (tipoCadastro == 'ECONOMICOS') {
          criterioEndereco = "classificacao = 'ECONOMICOS' and id = $idEconomico";
        }
      }
      
      enderecoCarne = FONTE_TRIBUTOS.enderecoCorrespondencia.busca(criterio: criterioEndereco, primeiro: true);
      enderecoDescritivo = '';
      
      se (enderecoCarne?.logradouro != null) {
        enderecoDescritivo = enderecoCarne.logradouro?.tipoLogradouroDescricao + ' ' + 
          enderecoCarne.logradouro?.nome + ', Nº ' + enderecoCarne.numero + ' - ' + 
          enderecoCarne.bairro?.nome + '  - ' + enderecoCarne.logradouro?.municipio?.nome + 
          "(" + enderecoCarne.logradouro?.municipio?.estado?.uf + ")" + "(" + enderecoCarne.cep + ")";
      }
      
      percorrer(guia.receitas) { r -> 
        receitas << [descricao: r.receita.descricao, abreviatura: r.receita.abreviatura, valor: (r.valorOriginal - r.valorDesconto)];
      }
      
      dtVencimento = Datas.dataHora(guia.dataVcto?.ano, guia.dataVcto?.mes, guia.dataVcto?.dia, 12, 00); //resolve datas no horário de verão
      dataValidade = guia.dtValidade;
      
      linha = [
        idTransferenciaImoveis: idTransferenciaImoveis,
        nroConvenio: guia.convenio.nroConvenio,
        boletoNumero: nroBoleto,
        nroBaixa: guia.numeroBaixa,
        idReceitaDiversa: idReceitaDiversa,
        idProjeto: idProjeto,
        nroParcela: nroParcela,
        classificacaoGuia: enumerador.converter(guia.classificacao).valor,
        idImovel: idImovel,
        parcelaUnica: parcelaUnica,
        idContribuinte: codigoContribuinte,
        codigoIdCont: idContribuinte,
        ano: ano,
        valorDocumento: guia.valorOriginal,
        receitas: receitas,
        valorTaxas: valorTaxas,
        valorDevido: guia.valorDevido + guia.valorJuroFinanciamento + guia.valorJuro + guia.valorMulta + guia.valorCorrecao,
        valorJuro: guia.valorJuro,
        valorMulta: guia.valorMulta,
        valorCorrecao: guia.valorCorrecao,
        valorTributo: guia.valorDevido,
        valorDesconto: guia.valorDesconto,
        valorBeneficios: guia.valorBeneficio,
        valorJurosFinan: guia.valorJuroFinanciamento,
        idContribuicoes: idContribuicoes,
        idEconomico: idEconomico,
        dataVencimento: dtVencimento,
        dataValidade: guia.dtValidade,
        totalAcrescimos: guia.valorCorrecao + guia.valorJuro + guia.valorMulta,
        endereco: enderecoDescritivo,
        quantidadeParcelas: quantidadeParcelas,
        tipoCadastro: tipoCadastro,
        descricaoServico: descricaoServico,
        observacao: observacao,
        descricaoCreditoTributario: descricaoCredito,
        nroParcelamento: nroParcelamento?:0,
        cedente: guia.convenio.cedente,
        aceite: 'NÃO',
        carteira: guia.convenio.carteira,
        moeda: 'R$',
        referente: referente,
        inscricaoImobiliaria: inscricaoImobiliaria?:0,
        quadra: quadra?:0,
        lote: lote?:0,
        loteamento: loteamento?:0,
        tipoPessoa: guia.contribuinte.tipoPessoa,
        cep: guia.contribuinte.endereco.cep,
        cidade: guia.contribuinte.endereco.municipio.nome,
        bairro: guia.contribuinte.endereco.bairro.nome,
        uf: guia.contribuinte.endereco.municipio.estado.uf
      ]
    }
    //====================================================================
    //AUTENTICANDO E OBTENDO BEARER TOKEN PARA ENVIO
    
    /*payload = "grant_type=client_credentials&scope=cobrancas.boletos-info%20cobrancas.boletos-requisicao&client_id=" + client_id + "&client_secret=" + client_secret
imprimir 'Autenticando serviços...'

respostaAuth = Http.servico(urlAuth)
.caminho("/oauth/token")
.cabecalho("Authorization", autorization)
.cabecalho("Content-Type", "application/json")
.POST(payload, "application/x-www-form-urlencoded")

if(respostaAuth){
imprimir 'autenticação concluída. Obtendo Token de acesso...'
}

accessToken 	= respostaAuth.json().access_token
tokenType		= respostaAuth.json().token_type
expiresIn		= respostaAuth.json().expires_in
imprimir accessToken

//if(accessToken!='' || accessToken != nulo ||  accessToken != 'null'){
if(accessToken !=nulo){
imprimir 'Token de acesso obtido com Sucesso! Expira em '+ expiresIn/60 + ' minutos.'
}else{
suspender 'Erro ao obter Token de Acesso!'
}*/
    
    //=====================================================================  
    //=====================================================================  
    // REGISTRANDO DADOS
    
    
    imprimir "*******************CAPTURANDO GET JSON...***************************"
    
    envioRespostaC = Http.servico(httpServico)
    .caminho(nroBoleto)
    .parametro('gw-dev-app-key', gwAppKey)
    .parametro('numeroConvenio', paramConvenio)
    .cabecalho('Authorization', 'Bearer ' + accessToken )
    .cabecalho("Content-Type", "application/json")
    .GET();
    fechaResposta = Http.close()
    
    imprimir '=================== DADOS ENVIADOS E REGISTRADOS ==================='
    
    retornoC = envioRespostaC.json()
    imprimir "retorno: $retornoC"
    
    statusCodeC = envioRespostaC.codigo()
    imprimir statusCodeC
    
    se(retornoC.erros){
      Notificacao.nova("A CONSULTA DA SEGUNDA VIA NÃO PODE SER FEITA. MOTIVO: " + retornoC.erros.mensagem[0])
      .para(usuario.id)
      .enviar()
      suspender 'A CONSULTA NÃO PODE SER FEITA.'
    }
    se(retornoC.errors){
      Notificacao.nova("A CONSULTA DA SEGUNDA VIA NÃO PODE SER FEITA. MOTIVO: " + retornoC.errors.message[0])
      .para(usuario.id)
      .enviar()
      suspender 'A CONSULTA NÃO PODE SER FEITA.'
    }
    
    
    // BUSCA QRCODE
    
    httpQrcode = 'https://api.bb.com.br/cobrancas/v2/boletos/' + nroBoleto + '/pix'
    imprimir 'Link formado -> ' + httpQrcode
    
    envioRespostaQrcode = Http.servico(httpQrcode)
    .parametro('gw-dev-app-key', gwAppKey)
    .parametro('numeroConvenio', paramConvenio)
    .cabecalho('Authorization', 'Bearer ' + accessToken )
    .cabecalho("Content-Type", "application/json")
    .GET();
    fechaRespostaQrcode = Http.close()
    
    retornoQrcode = envioRespostaQrcode.json()
    imprimir "retorno: $retornoQrcode"
    
    statusCodeQrcode = envioRespostaQrcode.codigo()
    imprimir statusCodeQrcode
    
    se(statusCodeQrcode == 403 && retornoQrcode.erros.codigo[0] == '5208499'){
      qrCodeUrl = '';
      qrCodeEmv = '';
      qrCodeTxId = ''
    }
    
    se(statusCodeQrcode == 403 && retornoQrcode.erros.codigo[0] != '5208499'){
      se (statusCodeQrcode >= 300){
        se(retornoQrcode.erros){
          Notificacao.nova("A CONSULTA NÃO PODE SER FEITA. MOTIVO: " + retornoQrcode.erros.mensagem[0])
          .para(usuario.id)
          .enviar()
          suspender 'A CONSULTA NÃO PODE SER FEITA.'
        }
        se(retornoQrcode.errors){
          Notificacao.nova("A CONSULTA NÃO PODE SER FEITA. MOTIVO: " + retornoQrcode.errors.message[0])
          .para(usuario.id)
          .enviar()
          suspender 'A CONSULTA NÃO PODE SER FEITA.'
        }
      }
    }
    
    linhas = [
      linhaDigitavel: retornoC.codigoLinhaDigitavel,
      dataEmissaoTituloCobranca: retornoC.dataEmissaoTituloCobranca,
      dataVencimento: retornoC.dataVencimentoTituloCobranca,
      valorJuro: retornoC.valorJuroMoraTitulo,
      valorMulta: retornoC.valorMultaTituloCobranca,
      nomeContribuinte: retornoC.nomeSacadoCobranca,
      cpfCnpj: retornoC.numeroInscricaoSacadoCobranca,
      codigoBarraNumerico: retornoC.textoCodigoBarrasTituloCobranca,
      beneficiarioAgencia: retornoQrcode.agenciaBeneficiario,
      idTransferenciaImoveis: linha.idTransferenciaImoveis,
      nroConvenio: linha.nroConvenio,
      boletoNumero: linha.boletoNumero,
      nroBaixa: linha.nroBaixa,
      idReceitaDiversa: linha.idReceitaDiversa,
      idProjeto: linha.idProjeto,
      nroParcela: linha.nroParcela,
      classificacaoGuia: linha.classificacaoGuia,
      idImovel: linha.idImovel,
      parcelaUnica: linha.parcelaUnica,
      idContribuinte: linha.idContribuinte,
      codigoContribuinte: linha.codigoIdCont,
      ano: linha.ano,
      valorDocumento: linha.valorDocumento,
      receitas: linha.receitas,
      valorTaxas: linha.valorTaxas,
      valorDevido: linha.valorDevido,
      valorCorrecao: linha.valorCorrecao,
      valorTributo: linha.valorTributo,
      valorDesconto: linha.valorDesconto,
      valorBeneficios: linha.valorBeneficios,
      valorJurosFinan: linha.valorJurosFinan,
      valorTotal: (linha.valorDocumento + linha.valorTaxas + linha.valorCorrecao + linha.valorJurosFinan) - (linha.valorDesconto + linha.valorBeneficios),
      idContribuicoes: linha.idContribuicoes,
      idEconomico: linha.idEconomico,
      totalAcrescimos: linha.totalAcrescimos,
      endereco: linha.endereco,
      quantidadeParcelas: linha.quantidadeParcelas,
      tipoCadastro: linha.tipoCadastro,
      descricaoServico: linha.descricaoServico,
      observacao: linha.observacao,
      descricaoCreditoTributario: linha.descricaoCreditoTributario,
      nroParcelamento: linha.nroParcelamento,
      cedente: linha.cedente,
      aceite: 'NÃO',
      carteira: linha.carteira,
      moeda: 'R$',
      referente: linha.referente,
      inscricaoImobiliaria: linha.inscricaoImobiliaria?:0,
      quadra: linha.quadra?:0,
      lote: linha.lote?:0,
      loteamento: linha.loteamento,
      tipoPessoa: linha.tipoPessoa,
      cep: linha.cep,
      cidade: linha.cidade,
      bairro: linha.bairro,
      uf: linha.uf,
      qrCodeUrl: retornoQrcode.'qrCode.url',
      qrCodeEmv: retornoQrcode.'qrCode.emv',
      qrCodeTxId: retornoQrcode.'qrCode.txId'
    ]
    //gerarGuias << linhas
  }
  imprimir 'ver linhas: ' + linhas

  gerarGuias << linhas
}


imprimir gerarGuias

gerarGuias.each { it ->
  esquemaGuias = [
    idTransferenciaImoveis: it.idTransferenciaImoveis,
    nroConvenio: it.nroConvenio,
    boletoNumero: it.boletoNumero,
    nroBaixa: it.nroBaixa,
    idReceitaDiversa: it.idReceitaDiversa,
    nroParcela: it.nroParcela,
    classificacaoGuia: it.classificacaoGuia,
    idImovel: it.idImovel,
    parcelaUnica: it.parcelaUnica,
    idContribuinte: it.idContribuinte,
    nomeContribuinte: it.nomeContribuinte,
    ano: it.ano,
    valorDocumento: it.valorDocumento,
    valorTotal: (it.valorDocumento + it.valorTaxas + it.valorCorrecao + it.valorJurosFinan) - (it.valorDesconto + it.valorBeneficios),
    receitas: it.receitas,
    valorTaxas: it.valorTaxas,
    valorDevido: it.valorDevido,
    valorJuro: it.valorJuro,
    valorMulta: it.valorMulta,
    valorCorrecao: it.valorCorrecao,
    valorTributo: it.valorTributo,
    valorDesconto: it.valorDesconto,
    valorBeneficios: it.valorBeneficios,
    valorJurosFinan: it.valorJurosFinan,
    idContribuicoes: it.idContribuicoes,
    idEconomico: it.idEconomico,
    dataVencimento: it.dataVencimento,
    totalAcrescimos: it.totalAcrescimos,
    endereco: it.endereco,
    quantidadeParcelas: it.quantidadeParcelas,
    tipoCadastro: it.tipoCadastro,
    descricaoServico: it.descricaoServico,
    observacao: it.observacao,
    descricaoCreditoTributario: it.descricaoCreditoTributario,
    dataVencimentoOriginal: it.dataVencimentoOriginal,
    nroParcelamento: it.nroParcelamento,
    cedente: it.cedente,
    carteira: it.carteira,
    referente: it.referente,
    inscricaoImobiliaria: it.inscricaoImobiliaria,
    quadra: it.quadra,
    lote: it.lote,
    loteamento: it.loteamento,
    cpfCnpj: it.cpfCnpj,
    qrCodeUrl: it.qrCodeUrl?:'',
    qrCodeTxId: it.qrCodeTxId?:'',
    qrCodeEmv: it.qrCodeEmv?:'',
    linhaDigitavel: it.linhaDigitavel,
    codigoBarraNumerico: it.codigoBarraNumerico,
    beneficiarioAgencia: it.beneficiarioAgencia,
    dataEmissaoTituloCobranca: Datas.formatar(Datas.hoje(),'dd.MM.yyyy')
  ]
  fonte.inserirLinha(esquemaGuias)
  imprimir 'ver fonte: ' + esquemaGuias
}



retornar fonte
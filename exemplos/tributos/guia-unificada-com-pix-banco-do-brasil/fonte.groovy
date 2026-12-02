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
vNumeroInscricao = 0000000000000000
vNomeBeneficiario = "MUNICIPIO DE COLOCAR NOME"


/**********************************************************************************************************************************************************************/

esquemaContribuinte = Esquema.objeto([
  id: Esquema.inteiro,
  nome: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  endereco: Esquema.caracter
])
esquema = [
  qrCodeUrl: Esquema.caracter,
  qrCodeTxId: Esquema.caracter,
  qrCodeEmv: Esquema.caracter,
  boletoNumero: Esquema.caracter,
  linhaDigitavel: Esquema.caracter,
  codigoBarraNumerico: Esquema.caracter,
  beneficiarioAgencia: Esquema.caracter,
  carteira: Esquema.caracter,
  contribuinte: esquemaContribuinte,
  vias: Esquema.lista(Esquema.objeto([
    linhaDigitavel: Esquema.caracter,
    codigoBarraNumerico: Esquema.caracter,
    dataDocumento: Esquema.data,
    dataProcessamento: Esquema.data,
    dataVencimento: Esquema.data,
    cedente: Esquema.caracter,
    agencia: Esquema.caracter,
    dataDocumento: Esquema.data,
    nroBaixa: Esquema.inteiro,
    nroParcela: Esquema.inteiro,
    carteira: Esquema.caracter,
    especieMoeda: Esquema.caracter,
    valorPagar: Esquema.numero,
    valorDesconto: Esquema.numero,
    taxaExpediente: Esquema.numero,
    vlTotalJuros: Esquema.numero,
    vlTotalMulta: Esquema.numero,
    vlTributo: Esquema.numero,
    correcao: Esquema.numero,
    acrescimos: Esquema.numero,
    valorTotal: Esquema.numero,
    contribuinte: esquemaContribuinte
  ])),
  composicao: Esquema.lista(Esquema.objeto([
    sequencia: Esquema.inteiro,
    tipo: Esquema.caracter,
    ano: Esquema.inteiro,
    referente: Esquema.caracter,
    parcelamento: Esquema.caracter,
    nrParcelamento: Esquema.caracter,
    receita: Esquema.caracter,
    nroParcela: Esquema.inteiro, 
    dtVencimento: Esquema.data,
    valor: Esquema.numero,
    correcao: Esquema.numero,
    juros: Esquema.numero,
    multa: Esquema.numero,
    total: Esquema.numero
  ]))
];
fonte = Dados.dinamico.v2.novo(esquema);

fonteGuiaUnificada = Dados.tributos.v2.guiaUnificada;

guiaUnificada = fonteGuiaUnificada.busca(parametros: [
  idGuiaUnificada: parametros.idGuiaUnificada.valor
], primeiro: true);

enderecoCompleto = "";
endereco = guiaUnificada?.contribuinte?.endereco;
  
se(!Caracteres.vazio(endereco?.logradouro?.nome)) {
  enderecoCompleto += endereco.logradouro.nome;
}
se(!Caracteres.vazio(endereco?.numero)) {
  enderecoCompleto += " - " + endereco.numero;
}
se (!Caracteres.vazio(endereco?.bairro?.nome)) {
  enderecoCompleto += ", " + endereco.bairro.nome;
}
se (!Caracteres.vazio(endereco?.municipio?.nome)) {
  enderecoCompleto += " - " + endereco.municipio.nome;
  se (!Caracteres.vazio(endereco?.municipio?.estado?.uf)) {
    enderecoCompleto += " - " + endereco.municipio.estado.uf;
  }
}

contribuinte = [
  id: guiaUnificada.contribuinte.id,
  nome: guiaUnificada.contribuinte.nome,
  cpfCnpj: guiaUnificada.contribuinte.cpfCnpj,
  endereco: enderecoCompleto,
  tipoPessoa: guiaUnificada.contribuinte.tipoPessoa,
  cep: guiaUnificada?.contribuinte?.endereco?.cep,
  municipio: guiaUnificada?.contribuinte?.endereco?.municipio?.nome,
  uf: guiaUnificada?.contribuinte?.endereco?.municipio?.estado?.uf,
  bairro: guiaUnificada?.contribuinte?.endereco?.bairro?.nome,
]
vias = [];

percorrer(de:1, ate:2){
  via = [
    dataVencimento: guiaUnificada.dtVencimento,
    dataValidade: guiaUnificada.dtValidade,
    cedente: guiaUnificada.convenio.cedente,
    //agencia: guiaUnificada.convenio.agenciaBancaria.nome,
    agencia: guiaUnificada.convenio.agenciaBancaria.nroAgencia + '-' + guiaUnificada.convenio.agenciaBancaria.digAgencia,
    dataDocumento: Datas.hoje(),
    dataProcessamento: Datas.hoje(),
    especieMoeda: guiaUnificada.siglaIndexador,
    nroBaixa: guiaUnificada.nroBaixa,
    nroParcela: 1,
    carteira: guiaUnificada.convenio.carteira,
    valorPagar: guiaUnificada.vlTributo,
    valorDesconto: guiaUnificada.vlDescontoGuiaUnificada,
    taxaExpediente: guiaUnificada.vlTaxaExpediente ,
    vlTotalAcrescimos: guiaUnificada.vlTotalAcrescimos,
    vlTotalCorrecao: guiaUnificada.vlTotalCorrecao,
    vlTotalJuros: guiaUnificada.vlTotalJuros,
    vlTotalMulta: guiaUnificada.vlTotalMulta,
    vlTributo: guiaUnificada.vlTributo,
    correcao: 0,
    acrescimos: 0,
    valorTotal: guiaUnificada.vlTotalGuiaUnificada,
    contribuinte: contribuinte,
    idConvenio: guiaUnificada.convenio.id
  ];
  vias << via;
}

idConvenio = vias.idConvenio.first()

fonteConvenios = Dados.tributos.v2.convenios;
filtroConvenios = "id = $idConvenio"
dadosConvenios = fonteConvenios.busca(criterio: filtroConvenios,campos: "nroConvenio")
percorrer (dadosConvenios) { itemConvenios ->
	numeroConvenio = itemConvenios.nroConvenio
}
nroConvenio = numeroConvenio
imprimir nroConvenio

nroBoleto = "000" + nroConvenio + Caracteres.repetir('0',10 - Caracteres.tamanho(vias.nroBaixa.first()+'')) + vias.nroBaixa.first() //Composto de 000 + número do convênio (7 digitos) + 10 digitos qualquer de identificador (Usado o número de baixa) EX: 00031285570000032798,
imprimir nroBoleto

composicao = [];
sequencia = 1;
percorrer(fonteGuiaUnificada.composicao.busca(parametros: [
  idGuiaUnificada: parametros.idGuiaUnificada.valor
])) {
  
  fonteTributos = Dados.tributos.v2;
parcelamento = fonteTributos.parcelamentos.busca(criterio: "id = $item.referente.id",  primeiro: true);

     
  comp = [
    sequencia: sequencia,
    tipo: item.tipoLancamentoDescricao,
    ano: item.ano,
    referente: item.referente.identificador,
    
    parcelamento: item.referente.id,
    nrParcelamento: parcelamento.nroParcelamento,
    
    receita: item.abreviaturaCredito,
    nroParcela: item.nroParcela,
    dtVencimento: item.dtVencimentoParcela,
    valor: item.vlTributo,
    correcao: item.vlCorrecao,
    juros: item.vlJuros,
    multa: item.vlMulta,
    total: item.vlTotalParcela
  ]
  sequencia = sequencia + 1;
  composicao << comp
}


linha = [
  contribuinte: contribuinte,
  vias: vias,
  composicao: composicao
];

imprimir linha
imprimir linha.vias.vlTotalJuros.first()

/********************************************************************/
/*			VALIDA DESCONTOS PARA REPASSAR BANCO 					*/
/********************************************************************/

dataVencimentoGU = linha.vias.dataValidade.first()


tipoDesconto = '' 
if(Numeros.numero(linha.vias.valorDesconto.join(', ')) == 0.00){
  tipoDesconto = 0
} else {
  if(Numeros.numero(linha.vias.valorDesconto.join(', ')) > 0.00){
    tipoDesconto = 1
  }
}
imprimir tipoDesconto

dataExpiracao = ''
if(tipoDesconto == 1){
  dataExpiracao = Datas.formatar(dataVencimentoGU, 'dd/MM/yyyy')
}
imprimir dataExpiracao
  
valorDesconto = ''
if(tipoDesconto == 1){
  valorDesconto = linha.vias.valorDesconto
}
imprimir valorDesconto

tipoInscricao = ''
if(linha.contribuinte.tipoPessoa.valor == 'FISICA'){
  tipoInscricao = "1"
} else {
  if(linha.contribuinte.tipoPessoa.valor == 'JURIDICA'){
    tipoInscricao = "2"
  }
}

/*************************************************************************************************/
/*							INICIA PROCESSO DE REGISTRO BANCÁRIO								 */
/*************************************************************************************************/

json = Arquivo.novo ('json', 'json')

json.escreverObjeto ([
  numeroConvenio: nroConvenio,
  dataVencimento: Datas.formatar(dataVencimentoGU, 'dd/MM/yyyy'),
  valorOriginal: linha.vias.valorTotal.first(),
  numeroCarteira: linha.vias.carteira.first(),
  numeroVariacaoCarteira: vNumeroVariacaoCarteira, //não possui campo na base, informado na mão
  codigoModalidade: 1, //não possui na base, informado na mão
  dataEmissao: Datas.formatar(Datas.hoje(), 'dd/MM/yyyy'),
  //valorAbatimento: linha.valorBeneficios,
  quantidadeDiasProtesto: 0.00, //verificar com o cliente se utiliza esse campo
  quantidadeDiasNegativacao: 0.00, //verificar com o cliente se utiliza esse campo
  orgaoNegativador: 0, //caso use o campo acima, informe o orgão a ser usado (10 - SERASA ou 11)
  indicadorAceiteTituloVencido: "S", //Informa se aceita o pagamento do titulo vencido, acrescido de multa e juros
  numeroDiasLimiteRecebimento: "3", //Quantidade de dias a serem considerados, caso a resposta do campo anterior seja "S"
  codigoAceite: "N", //Equivalente ao "SIM", onde o pagador tem ciência da cobrança
  codigoTipoTitulo: 2, //Ler manual referente aos tipos de Titulos de pagamentos
  descricaoTipoTitulo: "GUIA UNIFICADA", //Descrição qualquer referente ao tipo acima
  indicadorPermissaoRecebimentoParcial: "N", //Permite ou não receber somente parte do valor do boleto
  numeroTituloBeneficiario: guiaUnificada.nroBaixa, //Número que identificará o beneficiário no boleto (exemplo, o ID do contribuinte)
  campoUtilizacaoBeneficiario: vCampoUtilizacaoBeneficiario, //Informação para o Beneficiário do boleto, caso tenha
  numeroTituloCliente: nroBoleto, //Composto de 000 + número do convênio (7 digitos) + 10 digitos qualquer de identificador (Usado o número de baixa) EX: 00031285570000032798
  mensagemBloquetoOcorrencia: Caracteres.esquerda("GUIA UNIFICADA - REFERENTE: $linha.composicao.receita",30),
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
    tipo: 0,
    valor: ""
  ],
  multa: [
    tipo: 0,
    data: "",
    valor: ""
  ],
  pagador: [
    tipoInscricao: tipoInscricao,
    numeroInscricao: linha.contribuinte.cpfCnpj,
    nome: linha.contribuinte.nome,
    endereco: linha.contribuinte.endereco,
    cep: linha.contribuinte.cep,
    cidade: linha.contribuinte.municipio,
    bairro: linha.contribuinte.bairro,
    uf: linha.contribuinte.uf,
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

gwAppKey		= vGwAppKey
client_id     	= vClient_id
client_secret  	= vClient_secret
autorization 	= vAutorization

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
imprimir "RETORNO -> $retorno"
statusCode = envioResposta.codigo()
imprimir "statusCode: " + statusCode

se (statusCode >= 200 && statusCode < 300){
linhas = [
  contribuinte: contribuinte,
  vias: vias,
  composicao: composicao,
  boletoNumero: retorno.numero,
  carteira: retorno.numeroCarteira,
  qrCodeUrl: retorno.qrCode?.url?:'',
  qrCodeTxId: retorno.qrCode?.txId?:'',
  qrCodeEmv: retorno.qrCode?.emv?:'',
  linhaDigitavel: retorno.linhaDigitavel,
  codigoBarraNumerico: retorno.codigoBarraNumerico,
  beneficiarioAgencia: retorno.beneficiario?.agencia?:0,
]

imprimir linhas;
  fonte.inserirLinha(linhas);
} senao {
  Notificacao.nova("ERRO AO EMITIR GUIA: " +retorno.erros?.mensagem)
  .para(usuario.id)
  .enviar()
  
  suspender "GUIA NÃO EMITIDA PELO BANCO. MOTIVO: "+retorno.erros?.mensagem
}


retornar fonte;
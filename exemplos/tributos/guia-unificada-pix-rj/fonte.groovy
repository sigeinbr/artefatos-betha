// Origem (ticket) : 40236

enderecoUtils = importar "endereco_utils"
data_limite = importar("valida_data_limite")
enumerador = importar "enumerador";      

esquemaContribuinte = Esquema.objeto([
  id: Esquema.inteiro,
  nome: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  endereco: Esquema.caracter
])
esquema = [
  contribuinte: esquemaContribuinte,
    vias: Esquema.lista(Esquema.objeto([
    representacaoNumerica: Esquema.caracter,
    qrCode: Esquema.caracter,
    codigoBarras: Esquema.caracter,
    qrCode: Esquema.caracter,  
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
    informacoesGuia: Esquema.caracter,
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
  ]))];
  
fonte = Dados.dinamico.v2.novo(esquema);

fonteGuiaUnificada = Dados.tributos.v2.guiaUnificada;

guiaUnificada = fonteGuiaUnificada.busca(parametros: [
  idGuiaUnificada: parametros.protocolo.valor
], primeiro: true);
enderecoContrib = Dados.tributos.v2.contribuintes.enderecos.busca(criterio:"idContribuinte = $guiaUnificada.contribuinte.id and principal = 'SIM'", primeiro:true)

contribuinte = [
  id: guiaUnificada.contribuinte.id,
  nome: guiaUnificada.contribuinte.nome,
  cpfCnpj: guiaUnificada.contribuinte.cpfCnpj,
  endereco: enderecoUtils.contribuinteEndereco(enderecoContrib, guiaUnificada.contribuinte.id)
]

//PEGANDO INFORMAÇÕES DA COMPOSIÇÃO DA GUIA UNIFICADA
compGuia = Dados.tributos.v2.guiaUnificada.composicao.busca(parametros:[idGuiaUnificada:guiaUnificada.id], primeiro:true)
informacoesGuia = "$compGuia.abreviaturaCredito - $compGuia.ano"

se(compGuia.referente.tipo.valor == "IMOVEIS"){
  fonteImoveis = Dados.tributos.v2.imoveis;
  dadosImoveis = fonteImoveis.busca(criterio:"id = $compGuia.referente.id", primeiro:true)
  
  se(dadosImoveis?.id?:false){
    referencialCadastral = dadosImoveis?.inscricaoImobiliariaFormatada?.substring(0,14) + Caracteres.direita('000' + dadosImoveis?.unidade?:"", 3)
    informacoesGuia = "$informacoesGuia - $referencialCadastral"
    
    imprimir "inscricaoImobiliariaFormatada: ${dadosImoveis.inscricaoImobiliariaFormatada}"
  }
}

fonteComposicao = Dados.tributos.v2.guiaUnificada.composicao;
dadosComposicao = fonteComposicao.busca(parametros:[idGuiaUnificada:guiaUnificada.id])

percorrer (dadosComposicao) { itemComposicao ->
  	se(enumerador.converter(itemComposicao.tipoLancamento).valor == 'DEBITO'){
      	i_debitos = itemComposicao.debito.id
      	
      	fonteDebitos = Dados.tributos.v2.debitos;
		filtroDebitos = "id = $i_debitos"
		dtVctoOrig = fonteDebitos.busca(criterio: filtroDebitos,campos: "dtVencimento",primeiro: true).dtVencimento
    	data_limite.validaData(dtVctoOrig,guiaUnificada.dtVencimento,itemComposicao.abreviaturaCredito,contribuinte.nome,enumerador.converter(itemComposicao.referente.tipo).descricao)  	
    }  
}

vias = [];

	 
  	cpf = null;
	cnpj = null ;

	se (guiaUnificada.contribuinte.tipoPessoa.valor == 'FISICA') {
    	cpf  = guiaUnificada.contribuinte.cpfCnpj;
	}senao{
    	cnpj  = guiaUnificada.contribuinte.cpfCnpj;
	} 

   nome_contribuinte = ''   
   se (cpf == '' && cnpj == ''){
     nome_contribuinte = ''   
   }senao{  
     nome_contribuinte = guiaUnificada.contribuinte.nome	
   }   


	imprimir 'cpf '+ cpf + ' '+cnpj

      /* Verifica Pix*/
      
      dataAtual = Datas.hoje();  
      dataPix = guiaUnificada.dtVencimento + 23.horas + 59.minutos + 59.segundos;
	  imprimir 	'Data Pix '+dataPix		

      diferencaDias = Datas.diferencaDias(dataAtual, dataPix) ; 
	  imprimir 'diferença dias : '+diferencaDias
      
      fonteEmails = Dados.tributos.v2.contribuinte.emails;
      filtroEmails = "principal = 'SIM'"
      dadosEmails = fonteEmails.busca(criterio: filtroEmails,parametros:["idContribuinte":guiaUnificada.contribuinte.id],primeiro: true )
      
      fonteTelefones = Dados.tributos.v2.contribuinte.telefones;
      filtroTelefones = "principal = 'SIM'"
      dadosTelefones = fonteTelefones.busca(criterio: filtroTelefones,parametros:["idContribuinte":guiaUnificada.contribuinte.id],primeiro: true)
      
      ddd = '';
      telefone = '';
      
      if (dadosTelefones) {
        telefoneCompleto = dadosTelefones?.numero
        tam =  Caracteres.tamanho(telefoneCompleto);
        if (tam > 2) {
          ddd = Caracteres.esquerda(telefoneCompleto, 2);
          telefone = Caracteres.subTexto(dadosTelefones.numero, 2, tam);
        }
      }
      
      /*Mensagens*/   
      informacaoAdicionalQRCode = [] ;
      quantidadeinfoQRCode = 1 ;    
            
      informacaoAdicionalQRCode << [codigoInformacaoAdicional: 1000, textoInformacaoAdicional:'Mensagem'];   
      autentica = importar 'configpixbb_v_2';
      chDict = autentica.autorizar();  
      
      vence = Datas.dataHora(guiaUnificada.dtVencimento.ano, guiaUnificada.dtVencimento.mes, guiaUnificada.dtVencimento.dia, 23,59) + 55.segundos;
      
      expiraEm = Datas.diferencaSegundos(Datas.hoje(),vence);

	  imprimir 'Data da validade : '+guiaUnificada.dtValidade	

	  imprimir 'conv '+ guiaUnificada.convenio.cedente     


      if (expiraEm <= 0) {
        expiraEm = null;
      }

		imprimir "Não foi permitido emitir o boleto para o contribuinte " + guiaUnificada.contribuinte.nome + ", para utilização do Pix a data para pagamento : " + Datas.formatar(dataPix,'dd/MM/yyyy HH:mm:ss') + " deve ser igual ou maior que a data atual " + Datas.formatar(dataAtual,'dd/MM/yyyy HH:mm:ss')  + "!"
      
      se (dataPix < dataAtual) {
        Notificacao
        .nova('Não foi permitido emitir o boleto para o contribuinte '+  guiaUnificada.contribuinte.nome +', para utilização do Pix a data para pagamento : ' + Datas.formatar(dataPix,'dd/MM/yyyy') + ' deve ser igual ou maior que a data atual '+ Datas.formatar(dataAtual,'dd/MM/yyyy')  + '!' )
        .para(usuario.id)
        .enviar();
        suspender 'Não foi permitido emitir o boleto para o contribuinte '+  guiaUnificada.contribuinte.nome +', para utilização do Pix a data para pagamento : ' + Datas.formatar(dataPix,'dd/MM/yyyy HH:mm:ss') + ' deve ser igual ou maior que a data atual '+ Datas.formatar(dataAtual,'dd/MM/yyyy HH:mm:ss') + '!' ;
      } senao {
        conteudo = [  
          "numeroConvenio": '760206',
          "indicadorCodigoBarras": "S",
          "codigoGuiaRecebimento": guiaUnificada.codigoBarras,
          "emailDevedor": dadosEmails.email,
          "codigoPaisTelefoneDevedor": 55,
          "dddTelefoneDevedor": ddd,
          "numeroTelefoneDevedor": telefone,
          "codigoSolicitacaoBancoCentralBrasil": chDict.codigoSolicitacaoBancoCentralBrasil ,
          "descricaoSolicitacaoPagamento": "Pagamento de Guia Unificada",
          "valorOriginalSolicitacao": guiaUnificada.vlTotalGuiaUnificada,
          "valorDescontoSolicitacao":  null,
          "valorJurosSolicitacao": null,
          "valorMultaSolicitacao": null,
          "cpfDevedor": cpf,
          "cnpjDevedor": cnpj,
          "nomeDevedor": nome_contribuinte,
          "quantidadeSegundoExpiracao": expiraEm,
          "dataVencimentoSolicitacao": Datas.formatar(guiaUnificada.dtValidade,'dd.MM.yyyy') ,
          "quantidadeInformacaoAdicional":  quantidadeinfoQRCode,
          "listaInformacaoAdicional": informacaoAdicionalQRCode, 
        ]
     //   imprimir 'json pix : ' + conteudo ;  
      }
      
      pixbb = importar 'pixbb_v_2' ;     
      qrCode  =  pixbb.qrCode(conteudo);
      
     imprimir 'QRCode----->'  + qrCode ;  
      
      /*fim Pix*/



percorrer(de:1, ate:2){
  via = [
    representacaoNumerica: guiaUnificada.representacaoNumerica,
    codigoBarras: guiaUnificada.codigoBarras,
    qrCode: qrCode == nulo ? '' : qrCode.qrCode,
    dataVencimento: guiaUnificada.dtVencimento,
    cedente: guiaUnificada.convenio.cedente,
    //agencia: guiaUnificada.convenio.agenciaBancaria.nome,
    agencia: guiaUnificada.convenio.agenciaBancaria.nroAgencia + '-' + guiaUnificada.convenio.agenciaBancaria.digAgencia,
    dataDocumento: Datas.hoje(),
    dataProcessamento: Datas.hoje(),
    especieMoeda: guiaUnificada.siglaIndexador,
    nroBaixa: guiaUnificada.nroBaixa,
    nroParcela: 1,
    carteira: guiaUnificada.convenio.carteira,
    valorPagar: guiaUnificada.vlTotalGuiaUnificada,
    valorDesconto: guiaUnificada.vlDescontoGuiaUnificada,
    taxaExpediente: guiaUnificada.vlTaxaExpediente,
    informacoesGuia: informacoesGuia,
    correcao: 0,
    acrescimos: 0,
    valorTotal: 0,
    contribuinte: contribuinte
  ];
  vias << via;
}




composicao = [];
sequencia = 1;
percorrer(fonteGuiaUnificada.composicao.busca(parametros: [
  idGuiaUnificada: parametros.protocolo.valor
])) {
  
  fonteTributos = Dados.tributos.v2;
  parcelamento = fonteTributos.parcelamentos.busca(criterio: "id = $item.referente.id",  primeiro: true);
  
  comp = [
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
  qrCode: qrCode == nulo ? '' : qrCode.qrCode,
  composicao: composicao.sort{it.nroParcela}
];
imprimir linha;

fonte.inserirLinha(linha);

retornar fonte;
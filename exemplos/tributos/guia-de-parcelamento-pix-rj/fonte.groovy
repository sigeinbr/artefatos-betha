 // Origem (ticket) : 39577

camposAdicionaisImovel = { pImovel, pAno ->
  params =[idImovel: pImovel, ano: pAno];

retornoCamposAdicionais = Dados.tributos.v2.imovel.camposAdicionais.busca(parametros: params)

mapCamposAdicionais = [: ]
retornoCamposAdicionais.each{
  camposAdicionais ->
    chave = camposAdicionais.campoAdicional.titulo
  mapCamposAdicionais[chave] = camposAdicionais
}
retornar mapCamposAdicionais
}

enumerador = importar "enumerador";

FONTE_TRIBUTOS = Dados.tributos.v2;

esquema = [ 
  areaDoTerreno: Esquema.caracter,
  areaConstruida: Esquema.caracter,
  fracaoIdeal: Esquema.caracter,
  topografia: Esquema.caracter,
  pedologia: Esquema.caracter,
  localizacao: Esquema.caracter,
  usoDoSolo: Esquema.caracter,
  frentes: Esquema.caracter,
  pavimentacao: Esquema.caracter,
  galeriaPluvial: Esquema.caracter,
  redeAgua: Esquema.caracter,
  redeEsgoto: Esquema.caracter,
  energiaEletrica: Esquema.caracter,
  fatorGleba: Esquema.caracter,
  valorMQuadTerreno: Esquema.caracter,
  venalTerreno: Esquema.caracter,
  isencao: Esquema.caracter,
  posicaoUnidade: Esquema.caracter,
  estadoConservacao: Esquema.caracter,
  fatorTipologia: Esquema.caracter,
  valorMQuadEdificacao: Esquema.caracter,
  venalEdificacao: Esquema.caracter,
  venalTotal: Esquema.caracter,
  aliquota: Esquema.caracter,
  valorImposto: Esquema.caracter,
  creditosNfs: Esquema.caracter,
  outrosCreditos: Esquema.caracter,
  totalExercicio: Esquema.caracter,

  idTransferenciaImoveis: Esquema.inteiro,
  nossoNumero: Esquema.caracter,
  isVencido: Esquema.caracter,
  representacaoNumerica: Esquema.caracter,
  codigoBarras: Esquema.caracter,
  textoCobranca: Esquema.caracter,
  abreviatura: Esquema.caracter,
  nroBaixa: Esquema.inteiro,
  agencia: Esquema.caracter,
  aceite: Esquema.caracter,
  carteira: Esquema.caracter,
  moeda: Esquema.caracter,
  configParcela_descricao: Esquema.caracter,
  idReceitaDiversa: Esquema.inteiro,
  idProjeto: Esquema.inteiro,
  nroParcela: Esquema.inteiro,
  classificacaoGuia: Esquema.caracter, //DIVIDA ATIVA, DEBITO OU PARCELAMENTO
  isAjuizada: Esquema.caracter,
  idImovel: Esquema.inteiro,
  parcelaUnica: Esquema.caracter,
  idContribuinte: Esquema.inteiro,
  nomeContribuinte: Esquema.caracter,
  ano: Esquema.caracter,
  valorDocumento: Esquema.numero,
  cpfCnpj: Esquema.caracter,
  anoEreceita: Esquema.caracter,
  valorMulta: Esquema.numero,
  valorJuro: Esquema.numero,
  valorCorrecao: Esquema.numero,
  valorTaxas: Esquema.numero,
  valorDevido: Esquema.numero,
  valorDesconto: Esquema.numero,
  valorBeneficios: Esquema.numero,
  honorario: Esquema.numero,
  idContribuicoes: Esquema.inteiro,
  idEconomico: Esquema.inteiro,
  dataVencimento: Esquema.data,
  totalAcrescimos: Esquema.numero,
  areaDoLote: Esquema.caracter,
  areaDaUnidade: Esquema.caracter,
  valorVenalDoImovel: Esquema.numero,
  quantidadeParcelas: Esquema.inteiro,
  tipoCadastro: Esquema.caracter,
  descricaoServico: Esquema.caracter,
  observacao: Esquema.caracter,
  descricaoCreditoTributario: Esquema.caracter,
  dataVencimentoOriginal: Esquema.data,
  nroParcelamento: Esquema.inteiro,
  nroProcesso: Esquema.caracter,
  referente: Esquema.caracter,
  inscricaoImobiliaria: Esquema.caracter,
  situacaoParcela: Esquema.caracter,
  temCusta: Esquema.caracter,
  qrCode: Esquema.caracter
];

relatorio = Dados.dinamico.v2.novo(esquema);

emitir = FONTE_TRIBUTOS.emissaoGuias.busca(parametros: [ protocoloEmissao: parametros.protocolo?.valor ]);

composicoes = [];
idsParcelamentos = emitir
  .collect { it.parcela?.parcelamento?.id }
  .findAll { it != nulo }
  .collate(10);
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
    idEconomico = guia.debito.idEconomico;
    isAjuizada = false
    idImovel = guia.debito.idImovel;
    idTransferenciaImoveis = null;
    idReceitaDiversa = null;
	  idProjeto = null;
    nroParcela = null;
    parcelaUnica = 'NAO';
    idContribuinte=null;
    nomeContribuinte = null;
    ano = '';
    idContribuicoes = null;
    tipoCadastro = null;
    valorDesconto = 0;
    valorBeneficio = 0;
    quantidadeParcelas = 0;
    descricaoServico = null;
    observacao = null;
    descricaoCredito = null;
    nroParcelamento = null;
    codigoContribuinte = null;
    inscricaoImobiliaria = [];
    lote = "";
    loteamento = "";
    cpfCnpj = "";
    criterioEndereco = "";
    referente = null;
    abreviaturaCobranca = "";
    textoCobranca = "";
    abreviatura = "";

    //PEGANDO ANO E NOME DE RECEITA
    anoEreceita = composicoes.findAll{it.idParcelamento == guia.parcela.parcelamento.id && it.ano}.collect{"$it.ano ($it.abreviatura)"}.sort()
    anoEreceita = anoEreceita.unique()
    anoEreceita = anoEreceita.join('\n')
    
    imprimir "antes: $anoEreceita"
    
    se(anoEreceita.vazio()) {
      percorrer(guia.receitas){ r -> 
      	anoEreceita << "$guia.parcela.parcelamento.anoParcelamento ($r.receita.abreviatura)";
      }
      
      anoEreceita = anoEreceita.unique()
      anoEreceita = anoEreceita.join('\n')
      
      imprimir "depois: $anoEreceita"
    }
    
    
    ///////////////////////////////
    
    nroParcela = guia.parcela.nroParcela;
    abreviatura = "Parcelamento";
    idContribuinte = guia.parcela.parcelamento.contribuinte.id;
    codigoContribuinte = guia.parcela.parcelamento.contribuinte.codigo;
    nomeContribuinte = guia.parcela.parcelamento.contribuinte.nome + " ("+codigoContribuinte+")" ;
    tipoCadastro = "PARCELAMENTO";
    dataVencimentoOriginal = guia.parcela.dtVencimento;
    nroParcelamento = guia.parcela.parcelamento.nroParcelamento;
    quantidadeParcelas = guia.parcela.parcelamento.qtdParcela;
    descricaoCredito = "Parcelamento";
    descricaoServico = "";
    cpfCnpj = guia.parcela.parcelamento.contribuinte.cpfCnpj;
    

    
    dadosDividas = Dados.tributos.v2.dividas.busca(criterio: "statusDivida = 'AJUIZADA' and id = " + guia.divida.id, primeiro: true)
    
    tipoParcelamento = guia?.parcela?.parcelamento?.configParcelamento?.descricao?.indexOf('Ajuizado') ?: -1
    
    isAjuizada = (tipoParcelamento > 0 && nroParcela <= 10 && dadosDividas.size() > 0)      

    criterioEndereco = "classificacao = 'CONTRIBUINTE' and id = $idContribuinte";
    // se (tipoCadastro == 'IMOVEIS') {
    dadosComposicoes = Dados.tributos.v2.parcelamentos.composicoes.busca(criterio: "parcelamento.id = " + guia.parcela.parcelamento.id).collect{it.divida.idImovel}
	  
    if(dadosComposicoes.findAll{it > 0}.size() > 0){
      retornoImoveis = FONTE_TRIBUTOS.imoveis.busca(criterio: "id in (${dadosComposicoes.join(",")})");
      percorrer(retornoImoveis) {
        se(item?.inscricaoImobiliaria?:false){
           inscricaoImobiliaria << "${item?.inscricaoImobiliariaFormatada?.substring(0,14) + Caracteres.direita('000' + item?.unidade?:"", 3)}" + " ("+item.codigo+")";
          
        }
      }
    }
      criterioEndereco = "classificacao = 'IMOVEIS' and id = $idImovel";
      
   /*  } senao {
      se (tipoCadastro == 'ECONOMICOS') {
        criterioEndereco = "classificacao = 'ECONOMICOS' and id = $idEconomico";
      }
    } */

    dadosImoveis = Dados.tributos.v2.imoveis.busca(criterio:  "id = " + idImovel)

    dtVencimento = Datas.dataHora(guia.dataVcto?.ano, guia.dataVcto?.mes, guia.dataVcto?.dia, 12, 00);
    
    abreviaturaCobranca = enumerador.converter(guia.classificacao).valor == "DEBITO" ? abreviatura : enumerador.converter(guia.classificacao).valor
    se(abreviaturaCobranca?:"" != ""){
      
      fonteRegistros = Dados.tributos.v2.tabelaAuxiliar.registros;
      filtroRegistros = "campo1 = '$abreviaturaCobranca'"
      dadosRegistros = fonteRegistros.busca(criterio: filtroRegistros, parametros:["codigoTabelaAuxiliar":2], primeiro: true)
      
      se(dadosRegistros.size() > 0){
        textoCobranca += "<b>Após o vencimento, cobrar:</b><br><br>"
        textoCobranca +=   dadosRegistros?.campo2 == "" ?  "" : " - " + dadosRegistros?.campo2 + "<br>"
        textoCobranca +=   dadosRegistros?.campo3 == "" ?  "" : " - " + dadosRegistros?.campo3 + "<br>"
      }
    }

    // PEGANDO ACRESCIMOS DO PARCELAMENTO
    acrescimosParc = Dados.tributos.v2.acrescimos.parcelamentos.calcula(parametros:[parcelamentos:guia.parcela.parcelamento.id, dataBase:guia.dataVcto]).collect{it}.findAll{it.numeroParcela == nroParcela}
    vencido = guia.parcela.dtVencimento < guia.dataVcto//Datas.hoje()
    totalAcrescimos = vencido && acrescimosParc ? acrescimosParc.sum{it.correcao + it.juro + it.multa} : 0
 imprimir acrescimosParc
    // PEGANDO HONORÁRIOS DO PARCELAMENTO
    receitas = guia?.receitas?:[]
    
    //VERIFICANDO SE O LANÇAMENTO TEM CUSTAS
    dadosTaxas = Dados.tributos.v2.parcelamentos.taxas.busca(criterio:"parcela.id = $guia.parcela.id")
    temCustas = dadosTaxas.findAll{it.abreviatura in ['FUNARP','CPC','2%D','FUNP','FUND','TxJud','AED','CAARJ','A20%','AEDA']}.size()
    
    
    
    cpf = ''
    cnpj = ''
    
    se (cpfCnpj.size() == 11){
       cpf  = cpfCnpj;
    }senao{
       cnpj  = cpfCnpj;
    }	
    
   nome_contribuinte = ''   
   se (cpf == '' && cnpj == ''){
     nome_contribuinte = ''   
   }senao{  
     nome_contribuinte = guia.parcela.parcelamento.contribuinte.nome
   }  
    
      /* Verifica Pix*/
      
      dataAtual = Datas.hoje();  
      dataPix =  dtVencimento ;
      diferencaDias = Datas.diferencaDias(dataAtual, dataPix) ; 
      
      fonteEmails = Dados.tributos.v2.contribuinte.emails;
      filtroEmails = "principal = 'SIM'"
      dadosEmails = fonteEmails.busca(criterio: filtroEmails,parametros:["idContribuinte":idContribuinte],primeiro: true )
      
      fonteTelefones = Dados.tributos.v2.contribuinte.telefones;
      filtroTelefones = "principal = 'SIM'"
      dadosTelefones = fonteTelefones.busca(criterio: filtroTelefones,parametros:["idContribuinte":idContribuinte],primeiro: true)
      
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
      autentica = importar 'configpixbb_v_2' ;
      chDict = autentica.autorizar();  
      
      vence = Datas.dataHora(dtVencimento.ano, dtVencimento.mes, dtVencimento.dia, 23,59) + 55.segundos;
      
      expiraEm = Datas.diferencaSegundos(Datas.hoje(),vence);
      
      if (expiraEm <= 0) {
        expiraEm = null;
      }
      
      se (diferencaDias < 0 ){
        Notificacao
        .nova('Não foi permitido emitir o boleto para o contribuinte '+ guia.parcela.parcelamento.contribuinte.nome +', para utilização do Pix a data para pagamento : ' + Datas.formatar(dataPix,'dd/MM/yyyy') + ' deve ser igual ou maior que a data atual '+ Datas.formatar(dataAtual,'dd/MM/yyyy')  + '!' )
        .para(usuario.id)
        .enviar();
        suspender 'Não foi permitido emitir o boleto para o contribuinte '+ guia.parcela.parcelamento.contribuinte.nome +', para utilização do Pix a data para pagamento : ' + Datas.formatar(dataPix,'dd/MM/yyyy') + ' deve ser igual ou maior que a data atual '+ Datas.formatar(dataAtual,'dd/MM/yyyy') + '!' ;
      } senao {
        conteudo = [  
          "numeroConvenio": guia.convenio.nroConvenio,
          "indicadorCodigoBarras": "S",
          "codigoGuiaRecebimento": guia.codigoBarras,
          "emailDevedor": dadosEmails.email,
          "codigoPaisTelefoneDevedor": 55,
          "dddTelefoneDevedor": ddd,
          "numeroTelefoneDevedor": telefone,
          "codigoSolicitacaoBancoCentralBrasil": chDict.codigoSolicitacaoBancoCentralBrasil ,
          "descricaoSolicitacaoPagamento": "Pagamento de Acordo",
          "valorOriginalSolicitacao": guia.valorTotal,
          "valorDescontoSolicitacao":  null,
          "valorJurosSolicitacao": null,
          "valorMultaSolicitacao": null,
          "cpfDevedor": cpf,
          "cnpjDevedor": cnpj,
          "nomeDevedor": nome_contribuinte,
          "quantidadeSegundoExpiracao": expiraEm,
          "dataVencimentoSolicitacao": Datas.formatar(guia.dtValidade,'dd.MM.yyyy') ,
          "quantidadeInformacaoAdicional":  quantidadeinfoQRCode,
          "listaInformacaoAdicional": informacaoAdicionalQRCode, 
        ]
        imprimir 'json pix : ' + conteudo ;  
      }
      
      pixbb = importar 'pixbb_v_2' ;     
      qrCode  =  pixbb.qrCode(conteudo);
      
      imprimir 'QRCode----->'  + qrCode ;  
      
      /*fim Pix*/  
    
    
    

    linha = [
      // honorario: guia?.receitas.findAll{it?.receita?.id?.toString() in ['417214','417203','453154','454814']}.sum{it?.valorTotal} ?: 0.00,
      honorario: guia?.receitas.findAll{it?.receita?.id?.toString() in ['470794','454814','417203','453734','417213']}.sum{it?.valorTotal} ?: 0.00,
      isAjuizada: isAjuizada,
      idTransferenciaImoveis: idTransferenciaImoveis,
      nossoNumero: guia.parcela.parcelamento.nroParcelamento,
      representacaoNumerica: guia.represNumerica,
      codigoBarras: guia.codigoBarras,
      textoCobranca: textoCobranca,
      nroBaixa: guia.numeroBaixa,
      configParcela_descricao: guia.debito?.descricaoParcelamento,
      idReceitaDiversa: idReceitaDiversa,
      idProjeto: idProjeto,
      nroParcela: nroParcela,
      classificacaoGuia: enumerador.converter(guia.classificacao).valor,
      idImovel: idImovel,
      parcelaUnica: parcelaUnica,
      idContribuinte: codigoContribuinte,
      nomeContribuinte: nomeContribuinte,
      ano: ano,
      valorDocumento: (acrescimosParc ? acrescimosParc.sum{it.valor + it.taxas - it.desconto} : 0) + totalAcrescimos,
      valorTaxas: acrescimosParc ? acrescimosParc.sum{it.taxas} : 0,
      valorDevido: acrescimosParc ? acrescimosParc.sum{it.valor} : 0,
      valorJuro: vencido && acrescimosParc ? acrescimosParc.sum{it.juro} : 0,
      valorMulta: vencido && acrescimosParc ? acrescimosParc.sum{it.multa} : 0,
      valorCorrecao: vencido && acrescimosParc ? acrescimosParc?.sum{it.correcao} : 0,
      valorDesconto: acrescimosParc ? acrescimosParc.sum{it.desconto} : 0,
      valorBeneficios: valorBeneficio,
      idContribuicoes: idContribuicoes,
      idEconomico: idEconomico,
      dataVencimento: dtVencimento,
      totalAcrescimos: totalAcrescimos,
      quantidadeParcelas: quantidadeParcelas,
      tipoCadastro: tipoCadastro,
      descricaoServico: descricaoServico,
      observacao: observacao,
      descricaoCreditoTributario: descricaoCredito,
      dataVencimentoOriginal: dataVencimentoOriginal,
      nroParcelamento: nroParcelamento,
      nroProcesso: guia.parcela.parcelamento.nroProcesso,
      agencia: guia.convenio.agenciaBancaria.nroAgencia + '-' + guia.convenio.agenciaBancaria.digAgencia,
      aceite: 'SIM',
      carteira: guia.convenio.carteira,
      moeda: 'R$',
      referente: referente,
      inscricaoImobiliaria: inscricaoImobiliaria.join(", "),
      cpfCnpj: cpfCnpj,
      anoEreceita: anoEreceita,
      isVencido: Datas.hoje().formatar('yyyy-MM-dd') > dtVencimento.formatar('yyyy-MM-dd') ? '1' : '0',
      situacaoParcela: guia.parcela.$situacao.descricao,
      temCusta: temCustas == 0 ? "NAO" : "SIM",
      qrCode: qrCode.qrCode
    ];
    
    imprimir "r: $guia.represNumerica"
    imprimir "s: $temCustas"

    imprimir linha
    relatorio.inserirLinha(linha);
  }
}

retornar relatorio;

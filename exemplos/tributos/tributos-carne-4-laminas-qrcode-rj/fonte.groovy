/* Atualizado por Gabriel Teixeira - SIGEIN - DEV-306 - 30/06/2022 */

//5 laminas
enumerador = importar "enumerador";

fonteBase = Dados.tributos.v2;
fonte = fonteBase.emissaoGuias;
fonteEndereco = fonteBase.enderecoCorrespondencia;
fonteImoveis = fonteBase.imoveis;

fields = [
  idTransferenciaImoveis    : Esquema.inteiro,
  idProjetos                : Esquema.inteiro,
  nossoNumero               : Esquema.caracter,
  representacaoNumerica     : Esquema.caracter,
  codigoBarras              : Esquema.caracter,
  textoCobranca			  : Esquema.caracter,
  coResp                    : Esquema.caracter,
  nroBaixa                  : Esquema.inteiro,
  agencia                   : Esquema.caracter,
  aceite                    : Esquema.caracter,
  carteira                  : Esquema.caracter,
  moeda                     : Esquema.caracter,
  configParcela_descricao   : Esquema.caracter,
  idReceitaDiversa          : Esquema.inteiro,
  abreviatura				  : Esquema.caracter,
  nroParcela                : Esquema.inteiro,
  classificacaoGuia         : Esquema.caracter, //DIVIDA ATIVA, DEBITO OU PARCELAMENTO
  idImovel                  : Esquema.inteiro,
  parcelaUnica              : Esquema.caracter,
  idContribuinte            : Esquema.inteiro,
  nomeContribuinte          : Esquema.caracter,
  ano                       : Esquema.inteiro,
  anoResumo				  : Esquema.caracter,
  valorDocumento            : Esquema.numero,
  cpfCnpj                   : Esquema.caracter,
  receitas                  : Esquema.lista(
    Esquema.objeto([
      descricao  : Esquema.caracter,
      abreviatura: Esquema.caracter,
      valor      : Esquema.numero
    ])
  ),
  valorTributo              : Esquema.numero,
  valorMulta                : Esquema.numero,
  valorJuro                 : Esquema.numero,
  valorCorrecao             : Esquema.numero,
  valorTaxas                : Esquema.numero,
  valorDevido               : Esquema.numero,
  valorDesconto             : Esquema.numero,
  valorBeneficios           : Esquema.numero,
  idContribuicoes           : Esquema.inteiro,
  idEconomico               : Esquema.inteiro,
  dataVencimento            : Esquema.data,
  totalAcrescimos           : Esquema.numero,
  endereco                  : Esquema.caracter,
  quantidadeParcelas        : Esquema.inteiro,
  tipoCadastro              : Esquema.caracter,
  descricaoServico          : Esquema.caracter,
  observacao                : Esquema.caracter,
  descricaoCreditoTributario: Esquema.caracter,
  dataVencimentoOriginal    : Esquema.data,
  nroParcelamento           : Esquema.inteiro,
  referente                 : Esquema.caracter,
  inscricaoImobiliaria      : Esquema.caracter,
  quadra                    : Esquema.caracter,
  lote                      : Esquema.caracter,
  loteamento                : Esquema.caracter,
  formasPagamento           : Esquema.lista(
    Esquema.objeto([
      parcelaUnica  : Esquema.caracter,
      descricao     : Esquema.caracter,
      nroParcela    : Esquema.inteiro,
      qtdParcelas   : Esquema.inteiro,
      dataVencimento: Esquema.data
    ])
  ),
  qrCode			       	 : Esquema.caracter
];


listaAuxiliar = [lista: Esquema.lista(Esquema.objeto(fields))];

esquema = fields + listaAuxiliar;

relatorio = Dados.dinamico.v2.novo(esquema);

emitir = fonte.busca(parametros: [protocoloEmissao: parametros.protocolo.valor]);

guias = emitir.collect { item -> item };
  
  lista = [];
linha = [];

composicoes = [];
idsParcelamentos = emitir
.collect { it.parcela?.parcelamento?.id }
.findAll { it != nulo }
.collate(10);
idsParcelamentos.each { values ->
  idString = values.join(',');
  se (idString && !idString.vazio()) {
    composicoes += fonteBase.parcelamentos.composicoes.agrupadas
    .busca(criterio: "parcelamento.id in ($idString)")
    .collect { item -> item };
      }
}

percorrer(guias){ guia ->
  
  idEconomico = null;
  idProjeto = null; 
  idTransferenciaImoveis = null;
  idReceitaDiversa = null;
  abreviatura = null;
  abreviaturaCobranca = "";  
  textoCobranca = "";
  coResp = null;
  nroParcela = null;
  idImovel = null;
  parcelaUnica = 'NAO';
  idContribuinte = null;
  nomeContribuinte = null;
  ano = null;
  anoResumo = "";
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
  nroParcelamento = null;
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
  cpf = null;
  cnpj = null;
  
  criterioEndereco = "";
  referente = null;
  
  se(enumerador.converter(guia.classificacao).valor == "DEBITO") {
    
    idTransferenciaImoveis = guia.debito.idTransferenciaImoveis;
    idProjeto = guia.debito.idObra;
    idReceitaDiversa = guia.debito.idReceitaDiversa;
    abreviatura = guia.debito.abreviaturaCredito;
    nroParcela = guia.debito.nroParcela;
    idImovel = guia.debito.idImovel;
    parcelaUnica = enumerador.converter(guia.debito.unica).valor;
    idContribuinte = guia.debito.contribuinte.id;
    codigoContribuinte = guia.debito.contribuinte.codigo;
    nomeContribuinte = guia.debito.contribuinte.nome;
    idContribuicoes = guia.debito.idContribuicao;
    idEconomico = guia.debito.idEconomico;
    ano = guia.debito.ano;
    tipoCadastro = enumerador.converter(guia.debito.tipoCadastro).valor;
    descricaoServico = guia.debito.descricaoTipoServico;
    observacao = guia.debito.comentarioReceitaDiversa;
    descricaoCredito = guia.debito.descricaoCredito;
    dataVencimentoOriginal = guia.debito.dtVencimento;
    quantidadeParcelas = guia.debito.qtdParcelas;
    //referente = guia.debito.referente.descricao;
    referente = guia.debito.referente.identificador;
    cpfCnpj = guia.debito.contribuinte.cpfCnpj;
    inscricaoImobiliaria = inscricaoImobiliaria;
    lote = lote;
    quadra = quadra;
    loteamento = loteamento;
  } senao {
    se(enumerador.converter(guia.classificacao).valor == "DIVIDA_ATIVA") {
      
      idTransferenciaImoveis = guia.divida.idTransferenciaImoveis
      idProjeto = guia.divida.idObra;
      idReceitaDiversa = guia.divida.idReceitaDiversa;
      idContribuicoes = guia.divida.idContribuicaoMelhoria;
      abreviatura = guia.divida.creditoTributario.abreviatura;
      nroParcela = guia.divida.parcela;
      quantidadeParcelas = guia.divida.parcela;
      idImovel = guia.divida.idImovel;
      idEconomico = guia.divida.idEconomico;
      codigoContribuinte = guia.divida.contribuinte.codigo;
      idContribuinte = guia.divida.contribuinte.id;
      nomeContribuinte = guia.divida.contribuinte.nome;
      ano = guia.divida.ano;
      tipoCadastro = enumerador.converter(guia.divida.referente.tipo).valor;
      descricaoServico = guia.divida.descricaoTipoServico;
      observacao = guia.divida.comentarioReceitaDiversa;
      descricaoCredito = guia.divida.creditoTributario.descricao;
      dataVencimentoOriginal = guia.divida.dataVencimento;
      //referente = guia.divida.referente.descricao;
      referente = guia.divida.referente.identificador;
      cpfCnpj = guia.divida.contribuinte.cpfCnpj;
    } senao {
      
      nroParcela = guia.parcela.nroParcela;
      idContribuinte = guia.parcela.parcelamento.contribuinte.id;
      codigoContribuinte = guia.parcela.parcelamento.contribuinte.codigo;
      abreviatura = "Parcelamento";
      nomeContribuinte = guia.parcela.parcelamento.contribuinte.nome;
      ano = guia.parcela.parcelamento.anoParcelamento;
      tipoCadastro = "PARCELAMENTO";
      dataVencimentoOriginal = guia.parcela.dtVencimento;
      nroParcelamento = guia.parcela.parcelamento.nroParcelamento;
      quantidadeParcelas = guia.parcela.parcelamento.qtdParcela;
      descricaoCredito = "Parcelamento";
      descricaoServico = "";
      referente = guia.parcela.parcelamento.nroParcelamento;
      cpfCnpj = guia.parcela.parcelamento.contribuinte.cpfCnpj;
      anoResumo = composicoes.findAll{it.idParcelamento == guia.parcela.parcelamento.id}.collect{it.ano}.minus(nulo).sort()
      anoResumo = anoResumo.unique()
      anoResumo = anoResumo.join(', ')
      se (anoResumo.vazio()) {
        anoResumo = guia.parcela.parcelamento.anoParcelamento;
      }
    }
  }
  
  criterioEndereco = "classificacao = 'CONTRIBUINTE' and id = $idContribuinte";
  
  se(tipoCadastro == 'IMOVEIS') {
    
    fonteImoveis = fonteBase.imoveis.busca(criterio: "id = $idImovel");
    
    inscricaoImobiliaria = "";
    percorrer(fonteImoveis) {
      inscricaoImobiliaria = item.inscricaoImobiliariaFormatada;
      quadra = item.quadra;
      lote = item.lote;
      loteamento = item.loteamento.nome;
      if(item?.corresponsavel?.codigo){
        coResp = item?.corresponsavel?.codigo.toString()?:""
        coResp += " - "+item?.corresponsavel?.nome?:"";
      }
      
    }
    
    criterioEndereco = "classificacao = 'IMOVEIS' and id = $idImovel";
    
  } senao {
    se(tipoCadastro == 'ECONOMICOS') {
      criterioEndereco = "classificacao = 'ECONOMICOS' and id = $idEconomico";
      consultaEconomico = Dados.tributos.v2.economicos.busca(criterio: "contribuinte.codigo = $codigoContribuinte", primeiro: true)
      se(consultaEconomico?.codigo){
        codigoContribuinte = consultaEconomico?.codigo
        cpfCnpj = consultaEconomico?.contribuinte.cpfCnpj
      }
    }
  }
  
  enderecoCarne = fonteEndereco.busca(criterio: criterioEndereco, primeiro: true);
  enderecoDescritivo = '';
  
  se(enderecoCarne?.logradouro != null) {
    enderecoDescritivo = enderecoCarne.logradouro?.tipoLogradouroDescricao + ' ' + enderecoCarne.logradouro?.nome + ', Nº ' + enderecoCarne.numero + ' - ' + enderecoCarne.bairro?.nome + '  - ' + enderecoCarne.logradouro?.municipio?.nome + " (" + enderecoCarne.logradouro?.municipio?.estado?.uf + ")" + "(" + enderecoCarne.cep + ")";
  }
  percorrer(guia.receitas) {
    r -> receitas << [descricao: r.receita.descricao, abreviatura: r.receita.abreviatura, valor: r.valorTotal];
  }
  
  guiasDoLancamento = guias.findAll { item ->
    item.debito != null &&
      item.debito.contribuinte.id == guia.debito.contribuinte.id &&
      item.debito.referente.descricao == guia.debito.referente.descricao &&
      item.debito.idCredito == guia.debito.idCredito &&
      item.debito.ano == guia.debito.ano
  }
  
  formasPagamento = guiasDoLancamento.collect { item ->
    count = guiasDoLancamento.findAll {
      it.debito?.idConfigParcelamento == item.debito?.idConfigParcelamento
    }.size();
    return [
      parcelaUnica  : enumerador.converter(item.debito?.unica).valor,
      descricao     : item.debito?.descricaoParcelamento,
      nroParcela    : item.debito?.nroParcela,
      qtdParcelas   : count,
      dataVencimento: item.debito?.dtVencimento
    ]
    
  }
  
  
  
  dtVencimento = Datas.dataHora(guia.dataVcto?.ano, guia.dataVcto?.mes, guia.dataVcto?.dia, 12, 00); //resolve datas no horário de verão
  
  /*if(enumerador.converter(guia.classificacao).valor == "DEBITO") {
quantidadeParcelas = formasPagamento.size()
}*/
  
  
  /*** Texto de cobrança de guia de pagamento ***/
  
  abreviaturaCobranca = enumerador.converter(guia.classificacao).valor == "DEBITO" ? abreviatura : enumerador.converter(guia.classificacao).valor
  
  imprimir "abreviaturaCobranca: $abreviaturaCobranca"
  
  se(abreviaturaCobranca?:"" != ""){
    
    fonteRegistros = Dados.tributos.v2.tabelaAuxiliar.registros;
    filtroRegistros = "campo1 = '$abreviaturaCobranca'"
    dadosRegistros = fonteRegistros.busca(criterio: filtroRegistros, parametros:["codigoTabelaAuxiliar":2], primeiro: true)
    
    imprimir "dadosRegistros: $dadosRegistros"
    
    se(dadosRegistros.size() > 0){
      textoCobranca +=   dadosRegistros?.campo2 == "" ?  "" : "" + dadosRegistros?.campo3 + "<br>"
      textoCobranca +=   dadosRegistros?.campo3 == "" ?  "" : "e " + dadosRegistros?.campo2 + "<br>"
    }
  }
  
  imprimir "textoCobranca: $textoCobranca"
  
  /*** QRCODE ***/
  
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
  
  se (guia.debito.contribuinte.tipoPessoa == 'FISICA') {
    cpf  = guia.debito.contribuinte.cpfCnpj;
  }senao{
    cnpj  = guia.debito.contribuinte.cpfCnpj;
  }  
  
  se (diferencaDias < 0 ){
    Notificacao
    .nova('Não foi permitido emitir o boleto para o contribuinte '+ guia.debito.contribuinte.nome +', para utilização do Pix a data para pagamento : ' + Datas.formatar(dataPix,'dd/MM/yyyy') + ' deve ser igual ou maior que a data atual '+ Datas.formatar(dataAtual,'dd/MM/yyyy')  + '!' )
    .para(usuario.id)
    .enviar();
    suspender 'Não foi permitido emitir o boleto para o contribuinte '+ guia.debito.contribuinte.nome +', para utilização do Pix a data para pagamento : ' + Datas.formatar(dataPix,'dd/MM/yyyy') + ' deve ser igual ou maior que a data atual '+ Datas.formatar(dataAtual,'dd/MM/yyyy') + '!' ;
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
      "descricaoSolicitacaoPagamento": "Pagamento de : "  + guia.debito.descricaoCredito,
      "valorOriginalSolicitacao": guia.valorTotal,
      "valorDescontoSolicitacao":  null,
      "valorJurosSolicitacao": null,
      "valorMultaSolicitacao": null,
      "cpfDevedor": cpf,
      "cnpjDevedor": cnpj,
      "nomeDevedor": guia.debito.contribuinte.nome,
      "quantidadeSegundoExpiracao": expiraEm,
      "dataVencimentoSolicitacao": Datas.formatar(guia.dtValidade,'dd.MM.yyyy') ,
      "quantidadeInformacaoAdicional":  quantidadeinfoQRCode,
      "listaInformacaoAdicional": informacaoAdicionalQRCode, 
    ]
    // imprimir 'json pix : ' + conteudo ;  
  }
  
  pixbb = importar 'pixbb_v_2' ;     
  qrCode  =  pixbb.qrCode(conteudo);
  
  // imprimir 'QRCode----->'  + qrCode ;
  
  ////////////////////////////////////////////////////////////////////////////////////////////
  
  linha = [];
  
  se(qrCode.qrCode != null) {
    linha = [
      idTransferenciaImoveis    : idTransferenciaImoveis,
      idProjeto                 : idProjeto,
      nossoNumero               : guia.nossoNumero,
      representacaoNumerica     : guia.represNumerica,
      codigoBarras              : guia.codigoBarras,
      textoCobranca			  : textoCobranca,
      coResp: coResp,
      nroBaixa                  : guia.numeroBaixa,
      configParcela_descricao   : guia.debito?.descricaoParcelamento,
      idReceitaDiversa          : idReceitaDiversa,
      abreviatura  	          : abreviatura,
      nroParcela                : nroParcela,
      classificacaoGuia         : enumerador.converter(guia.classificacao).valor,
      idImovel                  : idImovel,
      parcelaUnica              : parcelaUnica,
      idContribuinte            : codigoContribuinte,
      nomeContribuinte          : nomeContribuinte,
      ano                       : ano,
      anoResumo				  : anoResumo,
      valorDocumento            : guia.valorTotal,
      receitas                  : receitas,
      valorTaxas                : valorTaxas,
      valorDevido               : guia.valorDevido,
      valorJuro                 : guia.valorJuro,
      valorMulta                : guia.valorMulta,
      valorCorrecao             : guia.valorCorrecao,
      valorTributo              : guia.valorDevido,
      valorDesconto             : guia.valorDesconto,
      valorBeneficios           : valorBeneficio,
      idContribuicoes           : idContribuicoes,
      idEconomico               : idEconomico,
      dataVencimento            : dtVencimento,
      totalAcrescimos           : guia.valorCorrecao + guia.valorJuro + guia.valorMulta,
      endereco                  : enderecoDescritivo,
      quantidadeParcelas        : quantidadeParcelas,
      tipoCadastro              : tipoCadastro,
      descricaoServico          : descricaoServico,
      observacao                : observacao,
      descricaoCreditoTributario: descricaoCredito,
      dataVencimentoOriginal    : dataVencimentoOriginal,
      nroParcelamento           : nroParcelamento,
      agencia                   : guia.convenio.agenciaBancaria.nroAgencia + '-' + guia.convenio.agenciaBancaria.digAgencia,
      aceite                    : 'SIM',
      carteira                  : guia.convenio.carteira,
      moeda                     : 'R$',
      referente                 : referente,
      inscricaoImobiliaria      : inscricaoImobiliaria,
      quadra                    : quadra,
      lote                      : lote,
      loteamento                : loteamento,
      cpfCnpj                   : cpfCnpj,
      formasPagamento           : formasPagamento,
      qrCode					: qrCode.qrCode
    ];
  } senao {
    linha = [
      idTransferenciaImoveis    : idTransferenciaImoveis,
      idProjeto                 : idProjeto,
      nossoNumero               : guia.nossoNumero,
      representacaoNumerica     : guia.represNumerica,
      codigoBarras              : guia.codigoBarras,
      textoCobranca			  : textoCobranca,
      coResp: coResp,
      nroBaixa                  : guia.numeroBaixa,
      configParcela_descricao   : guia.debito?.descricaoParcelamento,
      idReceitaDiversa          : idReceitaDiversa,
      abreviatura  	          : abreviatura,
      nroParcela                : nroParcela,
      classificacaoGuia         : enumerador.converter(guia.classificacao).valor,
      idImovel                  : idImovel,
      parcelaUnica              : parcelaUnica,
      idContribuinte            : codigoContribuinte,
      nomeContribuinte          : nomeContribuinte,
      ano                       : ano,
      anoResumo				  : anoResumo,
      valorDocumento            : guia.valorTotal,
      receitas                  : receitas,
      valorTaxas                : valorTaxas,
      valorDevido               : guia.valorDevido,
      valorJuro                 : guia.valorJuro,
      valorMulta                : guia.valorMulta,
      valorCorrecao             : guia.valorCorrecao,
      valorTributo              : guia.valorDevido,
      valorDesconto             : guia.valorDesconto,
      valorBeneficios           : valorBeneficio,
      idContribuicoes           : idContribuicoes,
      idEconomico               : idEconomico,
      dataVencimento            : dtVencimento,
      totalAcrescimos           : guia.valorCorrecao + guia.valorJuro + guia.valorMulta,
      endereco                  : enderecoDescritivo,
      quantidadeParcelas        : quantidadeParcelas,
      tipoCadastro              : tipoCadastro,
      descricaoServico          : descricaoServico,
      observacao                : observacao,
      descricaoCreditoTributario: descricaoCredito,
      dataVencimentoOriginal    : dataVencimentoOriginal,
      nroParcelamento           : nroParcelamento,
      agencia                   : guia.convenio.agenciaBancaria.nroAgencia + '-' + guia.convenio.agenciaBancaria.digAgencia,
      aceite                    : 'SIM',
      carteira                  : guia.convenio.carteira,
      moeda                     : 'R$',
      referente                 : referente,
      inscricaoImobiliaria      : inscricaoImobiliaria,
      quadra                    : quadra,
      lote                      : lote,
      loteamento                : loteamento,
      cpfCnpj                   : cpfCnpj,
      formasPagamento           : formasPagamento
    ];
  }
  
  lista << linha;
  
}


grouped = lista.groupBy { it ->
  [idContribuinte        : it.idContribuinte,
   idCredito             : it.idCredito,
   ano                   : it.ano,
   idImovel              : it.idImovel,
   idEconomico           : it.idEconomico,
   idTransferenciaImoveis: it.idTransferenciaImoveis,
   idContribuicoes       : it.idContribuicoes,
   idReceitaDiversa      : it.idReceitaDiversa,
   idProjeto             : it.idProjeto,
   formasPagamento       : it.formasPagamento]
}
.each { group, itens ->
  imprimir group;
  imprimir '----------------------------';
  imprimir itens;
  imprimir itens.anoResumo;
  
  
  relatorio.inserirLinha([
    formasPagamento: group.formasPagamento,
    lista          : itens
  ])
}

retornar relatorio;
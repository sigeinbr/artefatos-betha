// Origem (Ticket) : 39572
// Atualização: 40583 (se o contribuinte possuir o cpf e cnpj nulo então não deve ser enviado o nome do contribuinte no pix
// Ticket 59540 : Aplicação da regra da data de validade

enderecoUtils = importar "endereco_utils"
data_limite = importar("valida_data_limite")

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
  valorMQuadTerreno: Esquema.numero,
  venalTerreno: Esquema.numero,
  isencao: Esquema.numero,
  posicaoUnidade: Esquema.caracter,
  estadoConservacao: Esquema.caracter,
  fatorTipologia: Esquema.caracter,
  valorMQuadEdificacao: Esquema.numero,
  venalEdificacao: Esquema.numero,
  venalTotal: Esquema.numero,
  aliquota: Esquema.caracter,
  valorImposto: Esquema.numero,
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
  idImovel: Esquema.inteiro,
  parcelaUnica: Esquema.caracter,
  idContribuinte: Esquema.inteiro,
  nomeContribuinte: Esquema.caracter,
  ano: Esquema.caracter,
  valorDocumento: Esquema.numero,
  cpfCnpj: Esquema.caracter,
//    --------------------------------  
 		 nomeSolidario: Esquema.caracter,
 		 cpfSolidario: Esquema.caracter,
//    --------------------------------
  receitas: Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter, 
      abreviatura: Esquema.caracter,
      valor: Esquema.numero
    ])
  ),
  valorTributo: Esquema.numero,
  valorMulta: Esquema.numero,
  valorJuro: Esquema.numero,
  valorCorrecao: Esquema.numero,
  valorTaxas: Esquema.numero,
  valorDevido: Esquema.numero,
  valorDesconto: Esquema.numero,
  valorBeneficios: Esquema.numero,
  idContribuicoes: Esquema.inteiro,
  idEconomico: Esquema.inteiro,
  dataVencimento: Esquema.data,
  totalAcrescimos: Esquema.numero,
  endereco: Esquema.caracter,
  enderecoDescritivoImovel: Esquema.caracter,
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
  referente: Esquema.caracter,
  inscricaoImobiliaria: Esquema.caracter,
  ehDivida: Esquema.caracter,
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
    .collect { item -> item }
  }
}

agrp = emitir.groupBy { it -> it.numeroBaixa }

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
    nroParcelamento = null;
    codigoContribuinte = null;
    valorMulta = 0;
    valorJuro = 0;
    valorCorrecao = 0;
    valorTributo = 0;
    inscricaoImobiliaria = "";
    cpfCnpj = "";
    criterioEndereco = "";
    referente = null;
    abreviaturaCobranca = "";
    textoCobranca = "";
    abreviatura = "";
    ehDivida = "N";
    dtVencimento = "";
    
    se (enumerador.converter(guia.classificacao).valor == "DEBITO") {
      idTransferenciaImoveis = guia.debito.idTransferenciaImoveis;
      idReceitaDiversa = guia.debito.idReceitaDiversa;
      abreviatura = guia.debito.abreviaturaCredito;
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
      dataVencimentoOriginal = guia.debito.dtVencimento;
      quantidadeParcelas = guia.debito.qtdParcelas;
      referente = guia.debito.referente.identificador;
      cpfCnpj = guia.debito.contribuinte.cpfCnpj;
      inscricaoImobiliaria = inscricaoImobiliaria;
    } senao {
      se (enumerador.converter(guia.classificacao).valor == "DIVIDA_ATIVA") {
        idTransferenciaImoveis = guia.divida.idTransferenciaImoveis
        idReceitaDiversa = guia.divida.idReceitaDiversa;
        abreviatura = guia.divida.creditoTributario.abreviatura;
        idProjeto = guia.divida.idObra;
        idContribuicoes = guia.divida.idContribuicaoMelhoria;
        nroParcela = guia.divida.parcela;
        idImovel = guia.divida.idImovel;
        idEconomico = guia.divida.idEconomico;
        codigoContribuinte = guia.divida.contribuinte.codigo;
        idContribuinte = guia.divida.contribuinte.id;
        nomeContribuinte = guia.divida.contribuinte.nome;
        ano = '' + guia.divida.ano;
        tipoCadastro = enumerador.converter(guia.divida.referente.tipo).valor;
        descricaoServico = guia.divida.descricaoTipoServico;
        observacao = guia.divida.comentarioReceitaDiversa;
        descricaoCredito = guia.divida.creditoTributario.descricao;
        dataVencimentoOriginal = guia.divida.dataVencimento;
        referente = guia.divida.referente.identificador;
        cpfCnpj = guia.divida.contribuinte.cpfCnpj;
        ehDivida = "S"
      } senao {
        //ano = composicoes.findAll{it.idParcelamento == guia.parcela.parcelamento.id}.collect{it.ano}.minus(nulo).sort().join(', ').unique();
        ano = composicoes.findAll{it.idParcelamento == guia.parcela.parcelamento.id}.collect{it.ano}.minus(nulo).sort()
        ano = ano.unique()
        ano = ano.join(', ')
        
        se (ano.vazio()) {
          ano = guia.parcela.parcelamento.anoParcelamento;
        }
        nroParcela = guia.parcela.nroParcela;
        abreviatura = "Parcelamento";
        idContribuinte = guia.parcela.parcelamento.contribuinte.id;
        codigoContribuinte = guia.parcela.parcelamento.contribuinte.codigo;
        nomeContribuinte = guia.parcela.parcelamento.contribuinte.nome;
        tipoCadastro = "PARCELAMENTO";
        dataVencimentoOriginal = guia.parcela.dtVencimento;
        nroParcelamento = guia.parcela.parcelamento.nroParcelamento;
        quantidadeParcelas = guia.parcela.parcelamento.qtdParcela;
        descricaoCredito = "Parcelamento";
        descricaoServico = "";
        cpfCnpj = guia.parcela.parcelamento.contribuinte.cpfCnpj;
      }
    }
    
    
    vencimentoOriginal = dataVencimentoOriginal?:guia.dataVcto
    imprimir 'vencimentoOriginal '+vencimentoOriginal
    data_limite.validaData(dataVencimentoOriginal,guia.dataVcto,abreviatura,guia.debito.contribuinte.nome,enumerador.converter(guia.debito.tipoCadastro).descricao)
    
    // Informações do solidário
    nomeBusca = Dados.tributos.v2.contribuinte.camposAdicionais.multiplos.busca(criterio:"idContribuinte = $idContribuinte and campoAdicional.titulo = 'Nome Solidário'").collect{it->it.texto}
    nomeSolidario = nomeBusca [0]
    cpfBusca = Dados.tributos.v2.contribuinte.camposAdicionais.multiplos.busca(criterio:"idContribuinte = $idContribuinte and campoAdicional.titulo = 'CPF / CNPJ Solidário'").collect{it->it.texto}
    cpfSolidario = cpfBusca [0]
    
    enderecoDescritivo = ""
    se (tipoCadastro == 'IMOVEIS') { //PEGANDO ENDEREÇO DO IMÓVEL
      retornoImoveis = FONTE_TRIBUTOS.imoveis.busca(criterio: "id = $idImovel", primeiro:true);
      
      enderecoDescritivo = enderecoUtils.imoveis(retornoImoveis, idImovel)
      inscricaoImobiliaria = retornoImoveis?.inscricaoImobiliariaFormatada?:"";
    } senao {
      se (tipoCadastro == 'ECONOMICOS') {
        retornoEcono = FONTE_TRIBUTOS.economicos.busca(criterio: "id = $idImovel", primeiro:true);        
        enderecoDescritivo = enderecoUtils.economicos(retornoEcono, idImovel)
      }
    }
    
    percorrer(guia.receitas) { r -> 
      receitas << [descricao: r.receita.descricao, abreviatura: r.receita.abreviatura, valor: r.valorOriginal];
    }
    
    dadosImoveis = Dados.tributos.v2.imoveis.busca(criterio:  "id = " + idImovel)
    
    percorrer (dadosImoveis) { itemImoveis ->
      enderecoDescritivoImovel = enderecoUtils.imoveis(itemImoveis, idImovel)
      buscaCampo = camposAdicionaisImovel(itemImoveis.id, Datas.hoje().ano)
      areaDoLote  = buscaCampo['Area do Lote']?.vlCampo ?: ''
      areaDaUnidade  = buscaCampo['Area da Unidade']?.vlCampo ?: ''
      valorVenalDoImovel = buscaCampo['Valor Venal do Imovel']?.vlCampo?:0
    }
    
    dtVencimento = Datas.dataHora(guia.dataVcto?.ano, guia.dataVcto?.mes, guia.dataVcto?.dia, 12, 00); //resolve datas no horário de verão
    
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
      
   cpf = ''
   cnpj = ''	
   se (guia.debito.contribuinte.tipoPessoa.valor == 'FISICA') {
        cpf  = guia.debito.contribuinte.cpfCnpj;
      }senao{
        cnpj  = guia.debito.contribuinte.cpfCnpj;
      } 
      
   nome_contribuinte = ''   
   se (cpf == '' && cnpj == ''){
     nome_contribuinte = ''   
   }senao{  
     nome_contribuinte = guia.debito.contribuinte.nome	
   }   
    
   imprimir  nome_contribuinte  
      
    /* Verifica Pix*/
    
    dataAtual = Datas.hoje();  
    dataPix =  dtVencimento ;
    diferencaDias = Datas.diferencaDias(dataAtual, dataPix) ; 
    
    imprimir idContribuinte
    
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
        "descricaoSolicitacaoPagamento": "Pagamento de IPTU ",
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
 }
    
    
    linha = [
      idTransferenciaImoveis: idTransferenciaImoveis,
      nossoNumero: guia.nossoNumero,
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
      //    --------------------------------  
      nomeSolidario: nomeSolidario,
      cpfSolidario: cpfSolidario,
      //    --------------------------------
      valorDocumento: guia.valorTotal,
      receitas: receitas,
      valorTaxas: valorTaxas,
      valorDevido: guia.valorOriginal - guia.valorBeneficio,
      valorJuro: guia.valorJuro,
      valorMulta: guia.valorMulta,
      valorCorrecao: guia.valorCorrecao,
      valorTributo: guia.valorDevido,
      valorDesconto: guia.valorDesconto,
      valorBeneficios: valorBeneficio,
      idContribuicoes: idContribuicoes,
      idEconomico: idEconomico,
      dataVencimento: dtVencimento,
      totalAcrescimos: guia.valorJuro + guia.valorMulta + guia.valorCorrecao,
      endereco: enderecoDescritivo,
      enderecoDescritivoImovel : enderecoDescritivoImovel,
      areaDoLote : areaDoLote,
      areaDaUnidade : areaDaUnidade,
      valorVenalDoImovel : valorVenalDoImovel,
      quantidadeParcelas: quantidadeParcelas,
      tipoCadastro: tipoCadastro,
      descricaoServico: descricaoServico,
      observacao: observacao,
      descricaoCreditoTributario: descricaoCredito,
      dataVencimentoOriginal: dataVencimentoOriginal,
      nroParcelamento: nroParcelamento,
      agencia: guia.convenio.agenciaBancaria.nroAgencia + '-' + guia.convenio.agenciaBancaria.digAgencia,
      aceite: 'SIM',
      carteira: guia.convenio.carteira,
      moeda: 'R$',
      referente: referente,
      inscricaoImobiliaria: inscricaoImobiliaria,
      cpfCnpj: cpfCnpj,
      isVencido: Datas.hoje().formatar('yyyy-MM-dd') > dtVencimento.formatar('yyyy-MM-dd') ? '1' : '0',
      
      areaDoTerreno:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Área Terreno'].vlCampo ,
      areaConstruida:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Área Construída'].vlCampo ,
      fracaoIdeal:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Fração Ideal'].texto ,
      topografia:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Topografia'].opcoes ,
      pedologia:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Pedologia'].opcoes ,
      localizacao:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Localização'].opcoes ,
      usoDoSolo:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Solo'].texto ,
      frentes:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Frentes'].vlCampo ,
      pavimentacao:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Pavimentação'].opcoes ,
      galeriaPluvial:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Galeria Pluvial'].opcoes ,
      redeAgua:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Água'].opcoes ,
      redeEsgoto:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Esgoto'].opcoes ,
      energiaEletrica:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Energia'].opcoes ,
      fatorGleba:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Fator Gleba'].vlCampo ,
      valorMQuadTerreno:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Valor do m² da Terreno'].vlCampo ,
      venalTerreno:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Valor Venal do Terreno'].vlCampo ,
      isencao:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Tipo de Isenção'].vlCampo ,
      posicaoUnidade:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Posição da Unidade'].opcoes ,
      estadoConservacao:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Estado de Conservação'].opcoes ,
      fatorTipologia:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Fator Tipologia'].opcoes ,
      valorMQuadEdificacao:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Valor do m² da Construção'].vlCampo ,
      venalEdificacao:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Valor Venal do Imóvel'].vlCampo ,
      valorImposto:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Valor do Imposto (Calculado)'].vlCampo ,
      outrosCreditos:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Valor de crédito (outros)'].vlCampo ,
      
      venalTotal:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Valor Venal do Imóvel'].vlCampo ,
      aliquota:(camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Alíquota'].vlCampo?:0) * 100 ,
      //creditosNfs:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Topografia'].opcoes ,
      //totalExercicio:camposAdicionaisImovel(idImovel, Datas.hoje().ano())['Topografia'].opcoes
      ehDivida: ehDivida,
      qrCode: qrCode.qrCode
    ];
    
    imprimir 'Linha > '+linha
    
    relatorio.inserirLinha(linha);
  }
}

retornar relatorio;
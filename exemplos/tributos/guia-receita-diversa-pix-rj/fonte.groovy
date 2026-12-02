// Origem (ticket) : 39579

utils = importar "utils"
data_limite = importar("valida_data_limite")

camposAdicionaisImovel = { pImovel, pAno ->
  params =[idImovel: pImovel, ano: pAno];
  
  retornoCamposAdicionais = Dados.tributos.v2.imovel.camposAdicionais.busca(parametros: params)
  
  mapCamposAdicionais = [:]
  retornoCamposAdicionais.each{
    camposAdicionais ->
    chave = camposAdicionais.campoAdicional.titulo
    mapCamposAdicionais[chave] = camposAdicionais
  }
  retornar mapCamposAdicionais
}

enumerador = importar "enumerador";
enderecoUtils = importar "endereco_utils"

FONTE_TRIBUTOS = Dados.tributos.v2;

esquema = [ 
  idTransferenciaImoveis: Esquema.inteiro,
  nossoNumero: Esquema.caracter,
  isVencido: Esquema.caracter,
  representacaoNumerica: Esquema.caracter,
  codigoBarras: Esquema.caracter,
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
  cpfCnpj: Esquema.caracter,
  nomeContribuinteSolidario: Esquema.caracter,
  cpfCnpjContribuinteSolidario: Esquema.caracter,
  ano: Esquema.caracter,
  valorDocumento: Esquema.numero,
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
  quadra: Esquema.caracter,
  lote: Esquema.caracter,
  loteamento: Esquema.caracter,
  ehDivida: Esquema.caracter,
  qrCode: Esquema.caracter,
  abreviatura: Esquema.caracter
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

agrp = emitir.groupBy{ it -> it.numeroBaixa }

agrp.each { numeroBaixa, guias ->
  
  percorrer(guias) { guia->
    idEconomico = guia.debito.idEconomico;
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
    criterioEndereco = "";
    referente = null;
    abreviatura = "";
    ehDivida = "N"
    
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
      referente = guia.debito.referente.descricao;
      cpfCnpj = guia.debito.contribuinte.cpfCnpj;
      inscricaoImobiliaria = inscricaoImobiliaria;
      lote = lote;
      quadra = quadra;
      loteamento = loteamento;
      
      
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
        referente = guia.divida.referente.descricao;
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
    
    // Informações do solidário
    
    nomeBusca = Dados.tributos.v2.contribuinte.camposAdicionais.multiplos.busca(criterio:"idContribuinte = $idContribuinte and campoAdicional.titulo = 'Nome Solidário'").collect{it->it.texto}
    nomeSolidario = nomeBusca [0]
    cpfBusca = Dados.tributos.v2.contribuinte.camposAdicionais.multiplos.busca(criterio:"idContribuinte = $idContribuinte and campoAdicional.titulo = 'CPF / CNPJ Solidário'").collect{it->it.texto}
    cpfSolidario = cpfBusca [0]
    
    //-------------------------
    
    criterioEndereco = "classificacao = 'CONTRIBUINTE' and id = $idContribuinte";
    
    se (tipoCadastro == "RECEITAS_DIVERSAS"){//in ['IMOVEIS','TRANSFERENCIA_IMOVEIS']) {
      retornoImoveis = FONTE_TRIBUTOS.imoveis.busca(criterio: "id = $idImovel");
      percorrer(retornoImoveis) {        
        inscricaoImobiliaria = utils.montarInscricaoImobiliaria(item);
        quadra = item.quadra;
        lote = item.lote;
        loteamento = item.loteamento.nome;
      }
      
      criterioEndereco = "classificacao = 'IMOVEIS' and id = $idImovel";
      
    } senao {     
      se (tipoCadastro == 'ECONOMICOS') {
        criterioEndereco = "classificacao = 'ECONOMICOS' and id = $idEconomico";
      }
    }
    
    enderecoCarne = FONTE_TRIBUTOS.enderecoCorrespondencia.busca(criterio: criterioEndereco, primeiro: true);
    enderecoDescritivo = '';
    
    //PEGANDO ENDEREÇO DO CONTRIBUINTE SE NÃO HOUVER O ENDEREÇO DO CARNÊ
    se (enderecoCarne != [:]) {     
      enderecoDescritivo = enderecoUtils.enderecoCorrespondencia(enderecoCarne, enderecoCarne.id)
    }senao{
      fonteEnderecos = Dados.tributos.v2.contribuinte.enderecos;
      camposEnderecos = "logradouro(tipoLogradouroDescricao, nome), numero, bairro(nome), municipio(nome, estado(uf)), cep"
      endContrib = fonteEnderecos.busca(campos:camposEnderecos, parametros:["idContribuinte":idContribuinte], primeiro:true)
      
      enderecoDescritivo = enderecoUtils.contribuinteEndereco2(endContrib, idContribuinte)
    }
    
    percorrer(guia.receitas) { r -> 
      receitas << [descricao: r.receita.descricao, abreviatura: r.receita.abreviatura, valor: r.valorOriginal];
    }
    
    fonteImoveis = Dados.tributos.v2.imoveis
    camposImoveis = "logradouro(tipoLogradouroDescricao,nome),bairro(nome),localidade(municipio(nome,uf)),id,numero,cep"
    dadosImoveis = fonteImoveis.busca(campos:camposImoveis, criterio:"id = $idImovel")
    enderecoDescritivoImovel = ""
    areaDoLote = ""
    areaDaUnidade = ""
    valorVenalDoImovel = 0
    
    percorrer (dadosImoveis) { itemImoveis ->
      enderecoDescritivoImovel = itemImoveis.logradouro?.tipoLogradouroDescricao + ' ' + 
        itemImoveis.logradouro?.nome + ', Nº ' + itemImoveis.numero + ' - ' + 
        itemImoveis.bairro?.nome + '  - ' + itemImoveis.localidade?.municipio?.nome + 
        "(" + itemImoveis.localidade?.municipio?.uf + ")" + "(" + itemImoveis.cep + ")";
      buscaCampo = camposAdicionaisImovel(itemImoveis.id, Datas.hoje().ano)
      areaDoLote  = buscaCampo['Area do Lote']?.vlCampo ?: ''
      areaDaUnidade  = buscaCampo['Area da Unidade']?.vlCampo ?: ''
      valorVenalDoImovel = buscaCampo['Valor Venal do Imovel']?.vlCampo?:0
    }
    
    dtVencimento = Datas.dataHora(guia.dataVcto?.ano, guia.dataVcto?.mes, guia.dataVcto?.dia, 12, 00); //resolve datas no horário de verão
    
    //CASO EXISTIR ALGUMA RECEITAS COM AS ABREVIATURAS (RecDiv, REST, READ ou ReTCE) DEVE SER TRAZIDO O NOME E CPF DO CONTRIBUINTE SOLIDÁRIO
    nomeContribuinteSolidario = ""
    cpfCnpjContribuinteSolidario = ""
    se(receitas.findAll{it.abreviatura == "REST"}.size() != 0){
      fonteCA = Dados.tributos.v2.contribuinte.camposAdicionais;
      dadosCA = fonteCA.busca(parametros:[idContribuinte:idContribuinte]).groupBy{it.campoAdicional.titulo}
      
      nomeContribuinteSolidario = ""
      cpfCnpjContribuinteSolidario = ""
      
      se(dadosCA["Nome Solidário"]){
        nomeContribuinteSolidario = dadosCA["Nome Solidário"]?.texto[0]
      }
      
      se(dadosCA["CPF / CNPJ Solidário"]){ 
        cpfCnpjContribuinteSolidario = utils.formatarCpfCnpj(dadosCA["CPF / CNPJ Solidário"].texto[0])
      }
    }
    
    dtVencimentoOriginal = dataVencimentoOriginal?:guia.dataVcto
    data_limite.validaData(dataVencimentoOriginal,guia.dataVcto,guia.debito.abreviaturaCredito,guia.debito.contribuinte.nome,enumerador.converter(guia.debito.tipoCadastro).descricao )
    
    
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
    
    cpf = ''
    cnpj = ''
    
    
    se (Caracteres.tamanho(cpfCnpj) == 11){
      	//cpf = utils.formatarCpfCnpj(cpfCnpj)?:""
      	cpf = Numeros.inteiro(pfCnpj)?:""
    }
     
    se (Caracteres.tamanho(cpfCnpj) == 14){
      	//cnpj = utils.formatarCpfCnpj(cpfCnpj)?:""
      	cnpj = Numeros.inteiro(cpfCnpj)?:""
    }		
    
    nome_contribuinte = ''   
   se (cpf == '' && cnpj == ''){
     nome_contribuinte = ''   
   }senao{  
     nome_contribuinte = guia.debito.contribuinte.nome	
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
          "descricaoSolicitacaoPagamento": "Pagamento de Receita Diversas",
          "valorOriginalSolicitacao": guia.valorTotal,
          "valorDescontoSolicitacao":  null,
          "valorJurosSolicitacao": null,
          "valorMultaSolicitacao": null,
          "cpfDevedor": cpf?:'',
          "cnpjDevedor": cnpj?:'',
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
      idTransferenciaImoveis: idTransferenciaImoveis,
      nossoNumero: guia.nossoNumero,
      representacaoNumerica: guia.represNumerica,
      codigoBarras: guia.codigoBarras,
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
      cpfCnpj: utils.formatarCpfCnpj(cpfCnpj),
      nomeContribuinteSolidario:nomeContribuinteSolidario?:'',
      cpfCnpjContribuinteSolidario:cpfCnpjContribuinteSolidario?:'',
      ano: ano,
      valorDocumento: guia.valorTotal,
      //    --------------------------------  
      nomeSolidario: nomeSolidario?:'',
      cpfSolidario: cpfSolidario?:'',
      //    --------------------------------
      receitas: receitas,
      valorTaxas: valorTaxas,
      valorDevido: guia.valorOriginal,
      valorJuro: guia.valorJuro,
      valorMulta: guia.valorMulta,
      valorCorrecao: guia.valorCorrecao,
      valorTributo: guia.valorDevido,
      valorDesconto: guia.valorDesconto,
      valorBeneficios: valorBeneficio,
      idContribuicoes: idContribuicoes,
      idEconomico: idEconomico,
      dataVencimento: dtVencimento,
      totalAcrescimos: guia.valorCorrecao + guia.valorJuro + guia.valorMulta,
      endereco: enderecoDescritivo,
      enderecoDescritivoImovel : enderecoDescritivoImovel,
      areaDoLote : areaDoLote,
      areaDaUnidade : areaDaUnidade,
      valorVenalDoImovel : valorVenalDoImovel,
      quantidadeParcelas: quantidadeParcelas,
      tipoCadastro: tipoCadastro,
      descricaoServico: descricaoServico,
      observacao: observacao?:"",
      descricaoCreditoTributario: descricaoCredito,
      dataVencimentoOriginal: dataVencimentoOriginal,
      nroParcelamento: nroParcelamento,
      agencia: guia.convenio.agenciaBancaria.nroAgencia + '-' + guia.convenio.agenciaBancaria.digAgencia,
      aceite: 'SIM',
      carteira: guia.convenio.carteira,
      moeda: 'R$',
      referente: referente,
      inscricaoImobiliaria: inscricaoImobiliaria,
      quadra: quadra,
      lote: lote,
      loteamento: loteamento,
      isVencido: Datas.hoje().formatar('yyyy-MM-dd') > dtVencimento.formatar('yyyy-MM-dd') ? '1' : '0',
      ehDivida: ehDivida,
      qrCode: qrCode.qrCode,
      abreviatura: abreviatura
    ];
    
    relatorio.inserirLinha(linha);
  }
}

retornar relatorio;
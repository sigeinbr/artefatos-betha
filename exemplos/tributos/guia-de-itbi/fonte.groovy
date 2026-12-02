enumerador = importar "enumerador";

FONTE_TRIBUTOS = Dados.tributos.v2;

esquema = [ 
  idTransferenciaImoveis: Esquema.inteiro,
  nossoNumero: Esquema.caracter,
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
  ano: Esquema.caracter,
  anoExecucao: Esquema.inteiro,
  valorDocumento: Esquema.numero,
  cpfCnpj: Esquema.caracter,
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
  corresponsavel: Esquema.caracter,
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
];

relatorio = Dados.dinamico.v2.novo(esquema);

emitir = FONTE_TRIBUTOS.emissaoGuias.busca(parametros: [ protocoloEmissao: parametros.protocolo?.valor ]);

anoExecucao = Datas.ano(Datas.hoje())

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
    quadra = "";
    lote = "";
    loteamento = "";
    cpfCnpj = "";
    criterioEndereco = "";
    referente = null;
    corresponsavel = null;

    se (enumerador.converter(guia.classificacao).valor == "DEBITO") {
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
        dataVencimentoOriginal = guia.divida.dataVencimento;
        referente = guia.divida.referente.descricao;
        cpfCnpj = guia.divida.contribuinte.cpfCnpj;
      } senao {
        ano = composicoes.findAll{it.idParcelamento == guia.parcela.parcelamento.id}.collect{it.ano}.minus(nulo).sort().join(', ');
        se (ano.vazio()) {
          ano = guia.parcela.parcelamento.anoParcelamento;
        }
        nroParcela = guia.parcela.nroParcela;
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

    criterioEndereco = "classificacao = 'CONTRIBUINTE' and id = $idContribuinte";

    se (tipoCadastro == 'IMOVEIS') {
      retornoImoveis = FONTE_TRIBUTOS.imoveis.busca(criterio: "id = $idImovel");
      inscricaoImobiliaria = "";
      percorrer(retornoImoveis) {
        inscricaoImobiliaria = item.inscricaoImobiliariaFormatada;
        quadra = item.quadra;
        lote = item.lote;
        loteamento = item.loteamento.nome
        corresponsavel = item.corresponsavel.nome ? item.corresponsavel.nome + " (" + item.corresponsavel.cpfCnpj + ")" : null
      }
        
      criterioEndereco = "classificacao = 'IMOVEIS' and id = $idImovel";
      
    } senao {
      se (tipoCadastro == "TRANSFERENCIA_IMOVEIS"){
        se(enumerador.converter(guia.classificacao).valor == "DEBITO"){
          buscaTranferencia = Dados.tributos.v2.transferenciasImoveis.busca(criterio:"codigo = " + guia.debito.referente.codigo + " and anoCadastro = " + guia.debito.ano, primeiro: true);
        } senao {
          se(enumerador.converter(guia.classificacao).valor == "DIVIDA_ATIVA"){
            buscaTranferencia = Dados.tributos.v2.transferenciasImoveis.busca(criterio:"codigo = " + guia.divida.referente.identificador + " and anoCadastro = " + guia.divida.ano, primeiro: true);
          }
        }
        idTransferenciaImoveis = buscaTranferencia.id
      }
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
      receitas << [descricao: r.receita.descricao, abreviatura: r.receita.abreviatura, valor: r.valorTotal];
    }
    
    dtVencimento = Datas.dataHora(guia.dataVcto?.ano, guia.dataVcto?.mes, guia.dataVcto?.dia, 12, 00); //resolve datas no horário de verão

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
      ano: ano,
      anoExecucao: anoExecucao,
      valorDocumento: guia.valorTotal,
      receitas: receitas,
      valorTaxas: valorTaxas,
      valorDevido: guia.valorDevido,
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
      corresponsavel: corresponsavel,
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
      quadra: quadra,
      lote: lote,
      loteamento: loteamento,
      cpfCnpj: cpfCnpj
    ];
    
    //imprimir linha
    
    relatorio.inserirLinha(linha);

  }

}

retornar relatorio;

enumerador = importar "enumerador";
FONTE_TRIBUTOS = Dados.tributos.v2;

esquema = [
  contribuinte: Esquema.inteiro,
  nomeContribuinte: Esquema.caracter,
  pagtoDe: Esquema.caracter,
  referente: Esquema.objeto([
    codigo: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  ano: Esquema.inteiro,
  creditoAbreviatura: Esquema.caracter,
  parcela: Esquema.inteiro,
  dataVcto: Esquema.data,
  dataPagamento: Esquema.data,
  tipoPagamento: Esquema.caracter,
  convenio: Esquema.caracter,
  valorParcela: Esquema.numero,
  valorDevidoCorrecao: Esquema.numero,
  valorDevidoJuros: Esquema.numero,
  valorDevidoMulta: Esquema.numero,
  valorPagoParcela: Esquema.numero,
  valorPagoCorrecao: Esquema.numero,
  valorPagoJuros: Esquema.numero,
  valorPagoMulta: Esquema.numero,
  valorDiferenca: Esquema.numero
];

relatorio = Dados.dinamico.v2.novo(esquema);

anoParc = parametros.ano?.valor;
dataPgtoInicial = parametros.dataPgtoInicial?.valor;
dataPgtoFinal = parametros.dataPgtoFinal?.valor;

se ((!parametros.tipoGuia) || (!parametros.tipoGuia.valor) || (parametros.tipoGuia?.valor == 'DEBITO')) {
  criteriosDebitos = ["dataHoraEstorno is null"];
  
  se (parametros.id?.valor) {
    criteriosDebitos << "id = " + parametros.id.valor;
  }
  se (parametros.contribuinte?.valor) {
    criteriosDebitos << "idContribuinte in ($parametros.contribuinte.valor)";
  }
  se (parametros.bairro?.valor) {
    criteriosDebitos << "contribuinte.endereco.bairro.id = " + parametros.bairro.valor;
  }
  se (parametros.logradouro?.valor) {
    criteriosDebitos << "contribuinte.endereco.logradouro.id = " + parametros.logradouro.valor;
  }
  se (dataPgtoInicial) {
    criteriosDebitos << "dataPagamento >= '" + Datas.formatar(parametros.dataPgtoInicial.valor, "yyyy-MM-dd") + "'";
  }
  se (dataPgtoFinal) {
    criteriosDebitos << "dataPagamento <= '" + Datas.formatar(parametros.dataPgtoFinal.valor, "yyyy-MM-dd") + "'"
  }
  se (parametros.convenio?.valor) {
    criteriosDebitos << "idConvenio in ($parametros.convenio.valor)";
  }
  se (parametros.tipoPagamento?.valor) {
    tp = parametros.tipoPagamento.valor.split(',').collect{item -> "'$item'"}.join(',');
    criteriosDebitos << "tipoPagamento in ($tp)";
  }
  se (parametros.valorDiferenca?.valor) {
    criteriosDebitos << "valorDiferenca >= " + parametros.valorDiferenca.valor;
  }
  se (parametros.receita?.valor) {
    criteriosDebitos << "receita in ($parametros.receita.valor)";
  }
  se (parametros.complementar?.selecionado) {
    criteriosDebitos << "complementar = '" + parametros.complementar.selecionado + "'";
  }
  se (anoParc) {
    criteriosDebitos << "debito.ano in ($anoParc)";
  }
  se (parametros.credito?.valor) {
    criteriosDebitos << "debito.idCredito in ($parametros.credito.valor)";
  }
  se (parametros.imovel?.valor) {
    criteriosDebitos << "debito.idImovel in ($parametros.imovel.valor)";
  }
  se (parametros.economico?.valor) {
    criteriosDebitos << "debito.idEconomico in ($parametros.economico.valor)";
  }
  se (parametros.nroParcelaDebito?.valor) {
    criteriosDebitos << "debito.nroParcela in ($parametros.nroParcelaDebito.valor)";
  }
  
  camposPagamentosDebitos = "id, idConvenio, contribuinte(id, codigo, nome), tipoLancamento, tipoPagamento, dataPagamento, valorParcela, valorDiferenca, debito(id, abreviaturaCredito, ano, nroParcela, dtVencimento, referente(identificador, descricao))";
  dadosPagamentosDebitos = FONTE_TRIBUTOS.pagamentos.debitos.busca(criterio: criteriosDebitos.join(' and '), campos: camposPagamentosDebitos, ordenacao: "idContribuinte asc, id asc").toList();
  def valor = 0
  debitosPorPagamento = dadosPagamentosDebitos.groupBy{it.id};
    
    debitosPorPagamento.keySet().collate(200).each { loteIdsDebitosPorPagamento ->
      
      criterioDetalhesPagamentosDebitos = "pagamento.id in(${loteIdsDebitosPorPagamento.join(",")})" + (parametros.receita.valor && !parametros.receita.valor.vazio() ? " and idReceita in ($parametros.receita.valor)" : "");
      camposDetalhesPagamentosDebitos = "id, pagamento(id), valorDevidoCorrecao, valorDevidoJuros, valorDevidoMulta, valorPagoLancado, valorPagoMultaParcelada, valorPagoJurosParcelado, valorPagoCorrecaoParcelada, outrosDescCorrecao, outrosDescJuros, outrosDescMulta, outrosDescLancado, valorDiferencaTributo, valorPagoCorrecao, valorPagoJuros, valorPagoMulta";
      detalhesPagamentosDebitos = FONTE_TRIBUTOS.pagamentos.detalhes.busca(criterio: criterioDetalhesPagamentosDebitos, campos: camposDetalhesPagamentosDebitos, ordenacao: "id asc").collect({it});
      
      loteDebitosPorPagamento = loteIdsDebitosPorPagamento.collect{debitosPorPagamento[it]}.flatten()
      
      forLotDebPag:for(pgtoDebito in loteDebitosPorPagamento){
        if(!pgtoDebito) continue forLotDebPag
        convenio = FONTE_TRIBUTOS.convenios.busca(criterio : "id = $pgtoDebito.idConvenio", primeiro : true);
        
        creditoAbreviatura = '';
        referente = [];
        dataVcto = nulo;
        nroParcela = nulo;
        ano = nulo;
        
        detalhesPagamento = detalhesPagamentosDebitos.findAll{item -> item.pagamento.id == pgtoDebito.id};
          
          valorDiferencaJuros = detalhesPagamentosDebitos.each { itemDetalhes ->
            valorDiferencaJuros = itemDetalhes.valorDiferencaJuros
          }
        //valor += valorDiferencaJuros
        imprimir "valorDiferencaJuros: " + valorDiferencaJuros
        
        valorParcela = detalhesPagamento.sum {
          (it.valorPagoLancado  + 
           it.valorPagoMultaParcelada + 
           it.valorPagoJurosParcelado + 
           it.valorPagoCorrecaoParcelada + 
           it.outrosDescCorrecao + 
           it.outrosDescJuros + 
           it.outrosDescMulta + 
           it.outrosDescLancado) - it.valorDiferencaTributo
        };
          
          creditoAbreviatura = pgtoDebito.debito?.abreviaturaCredito;
        referente = [
          codigo: pgtoDebito.debito?.referente?.identificador,
          descricao: pgtoDebito.debito?.referente?.descricao
        ];
        nroParcela = pgtoDebito.debito?.nroParcela;
        dataVcto = pgtoDebito.debito?.dtVencimento;
        ano = pgtoDebito.debito?.ano;
        
        //imprimir "id: ${pgtoDebito.id} - valorDiferenca: ${valorDiferenca}"
        
        pagamento = [
          contribuinte: pgtoDebito.contribuinte?.codigo,
          nomeContribuinte : pgtoDebito.contribuinte.nome,
          pagtoDe: enumerador.converter(pgtoDebito.tipoLancamento),
          referente: referente,
          ano: ano,
          creditoAbreviatura: creditoAbreviatura,
          parcela: nroParcela,
          dataVcto: dataVcto,
          dataPagamento: pgtoDebito.dataPagamento,
          tipoPagamento: enumerador.converter(pgtoDebito.tipoPagamento),
          convenio: convenio.nroConvenio,
          valorParcela: valorParcela,
          valorDevidoCorrecao: detalhesPagamento.sum { it.valorDevidoCorrecao },
          valorDevidoJuros: detalhesPagamento.sum { it.valorDevidoJuros },
          valorDevidoMulta: detalhesPagamento.sum { it.valorDevidoMulta },
          valorPagoParcela: detalhesPagamento.sum { it.valorPagoLancado },
          valorPagoCorrecao: detalhesPagamento.sum { it.valorPagoCorrecao },
          valorPagoJuros: detalhesPagamento.sum { it.valorPagoJuros },
          valorPagoMulta: detalhesPagamento.sum { it.valorPagoMulta },
          valorDiferenca: detalhesPagamento.sum { it.valorDiferencaTributo }
        ];
        relatorio.inserirLinha(pagamento);
      }
    }
  //imprimir "valor: ${valor}"
}

se ((!parametros.tipoGuia) || (!parametros.tipoGuia.valor) || (parametros.tipoGuia?.valor == 'DIVIDA_ATIVA')) {
  criteriosDividas = ["dataHoraEstorno is null"];
  
  se (parametros.id?.valor) {
    criteriosDividas << "id = " + parametros.id.valor;
  }
  se (parametros.contribuinte?.valor) {
    criteriosDividas << "idContribuinte in ($parametros.contribuinte.valor)";
  }
  se (parametros.bairro?.valor) {
    criteriosDividas << "contribuinte.endereco.bairro.id = " + parametros.bairro.valor;
  }
  se (parametros.logradouro?.valor) {
    criteriosDividas << "contribuinte.endereco.logradouro.id = " + parametros.logradouro.valor;
  }
  se (dataPgtoInicial) {
    criteriosDividas << "dataPagamento >= '" + Datas.formatar(parametros.dataPgtoInicial.valor, "yyyy-MM-dd") + "'";
  }
  se (dataPgtoFinal) {
    criteriosDividas << "dataPagamento <= '" + Datas.formatar(parametros.dataPgtoFinal.valor, "yyyy-MM-dd") + "'"
  }
  se (parametros.convenio?.valor) {
    criteriosDividas << "idConvenio in ($parametros.convenio.valor)";
  }
  se (parametros.tipoPagamento?.valor) {
    tp = parametros.tipoPagamento.valor.split(',').collect{item -> "'$item'"}.join(',');
    criteriosDividas << "tipoPagamento in ($tp)";
  }
  se (parametros.valorDiferenca?.valor) {
    criteriosDividas << "valorDiferenca >= " + parametros.valorDiferenca.valor;
  }
  se (parametros.receita?.valor) {
    criteriosDividas << "receita in ($parametros.receita.valor)";
  }
  se (anoParc) {
    criteriosDividas << "divida.ano in ($anoParc)";
  }
  se (parametros.credito?.valor) {
    criteriosDividas << "divida.creditoTributario.id in ($parametros.credito.valor)";
  }
  se (parametros.imovel?.valor) {
    criteriosDividas << "divida.idImovel in ($parametros.imovel.valor)";
  }
  se (parametros.economico?.valor) {
    criteriosDividas << "divida.idEconomico in ($parametros.economico.valor)";
  }
  se (parametros.nroParcelaDebito?.valor) {
    criteriosDividas << "divida.nroParcela in ($parametros.nroParcelaDebito.valor)";
  }
  
  camposPagamentosDividas = "id, idConvenio, contribuinte(id, codigo, nome), tipoLancamento, tipoPagamento, dataPagamento, valorParcela, valorDiferenca, divida(id, ano, parcela, dataVencimento, abreviaturaCredito, referente(tipo, codigo))";
  dadosPagamentosDividas = FONTE_TRIBUTOS.pagamentos.dividas.busca(criterio: criteriosDividas.join(' and '), campos: camposPagamentosDividas).collect({it});
  
  dadosPagamentosDividas.collate(20).each { pagamentosDividas ->
    
    idsPagamentos = pagamentosDividas.collect({it.id});
    
    criterioDetalhesPagamentosDividas = "pagamento.id in(${idsPagamentos.join(",")})" + (parametros.receita.valor && !parametros.receita.valor.vazio() ? " and idReceita in ($parametros.receita.valor)" : "");
    camposDetalhesPagamentosDividas = "id, pagamento(id), valorDevidoCorrecao, valorDevidoJuros, valorDevidoMulta, valorPagoLancado, valorPagoMultaParcelada, valorPagoJurosParcelado, valorPagoCorrecaoParcelada, outrosDescCorrecao, outrosDescJuros, outrosDescMulta, outrosDescLancado, valorDiferencaTributo, valorPagoCorrecao, valorPagoJuros, valorPagoMulta";
    detalhesPagamentosDividas = FONTE_TRIBUTOS.pagamentos.detalhes.busca(criterio: criterioDetalhesPagamentosDividas, campos: camposDetalhesPagamentosDividas).collect({it});
    
    pagamentosDividas.each { pgtoDivida ->
      
      convenio = FONTE_TRIBUTOS.convenios.busca(criterio : "id = $pgtoDivida.idConvenio", primeiro : true);
      
      creditoAbreviatura = '';
      referente = [];
      dataVcto = nulo;
      nroParcela = nulo;
      ano = nulo;
      
      detalhesPagamento = detalhesPagamentosDividas.findAll{item -> item.pagamento.id == pgtoDivida.id};
        
        valorParcela = detalhesPagamento.sum {
          (it.valorPagoLancado  + 
           it.valorPagoMultaParcelada + 
           it.valorPagoJurosParcelado + 
           it.valorPagoCorrecaoParcelada + 
           it.outrosDescCorrecao + 
           it.outrosDescJuros + 
           it.outrosDescMulta + 
           it.outrosDescLancado) - it.valorDiferencaTributo
        };
          
          tiporef = enumerador.converter(pgtoDivida.divida?.referente?.tipo);
      creditoAbreviatura = pgtoDivida.divida?.abreviaturaCredito;
      referente = [
        codigo: pgtoDivida.divida?.referente?.codigo,
        descricao: tiporef.descricao + ' ' + pgtoDivida.divida?.referente?.codigo
      ];
      nroParcela = pgtoDivida.divida?.parcela;
      dataVcto = pgtoDivida.divida?.dataVencimento;
      ano = pgtoDivida.divida?.ano;
      
      pagamento = [
        contribuinte: pgtoDivida.contribuinte?.codigo,
        nomeContribuinte : pgtoDivida.contribuinte.nome,
        pagtoDe: enumerador.converter(pgtoDivida.tipoLancamento),
        referente: referente,
        ano: ano,
        creditoAbreviatura: creditoAbreviatura,
        parcela: nroParcela,
        dataVcto: dataVcto,
        dataPagamento: pgtoDivida.dataPagamento,
        tipoPagamento: enumerador.converter(pgtoDivida.tipoPagamento),
        convenio: convenio.nroConvenio,
        valorParcela: valorParcela,
        valorDevidoCorrecao: detalhesPagamento.sum { it.valorDevidoCorrecao },
        valorDevidoJuros: detalhesPagamento.sum { it.valorDevidoJuros },
        valorDevidoMulta: detalhesPagamento.sum { it.valorDevidoMulta },
        valorPagoParcela: detalhesPagamento.sum { it.valorPagoLancado },
        valorPagoCorrecao: detalhesPagamento.sum { it.valorPagoCorrecao },
        valorPagoJuros: detalhesPagamento.sum { it.valorPagoJuros },
        valorPagoMulta: detalhesPagamento.sum { it.valorPagoMulta },
        valorDiferenca: pgtoDivida.valorDiferenca
      ];
      relatorio.inserirLinha(pagamento);
    }
  }
}

se ((!parametros.tipoGuia) || (!parametros.tipoGuia.valor) || (parametros.tipoGuia?.valor == 'PARCELAMENTO')) {
  criteriosParcelamentos = ["dataHoraEstorno is null"];
  
  se (parametros.id?.valor) {
    criteriosParcelamentos << "id = " + parametros.id.valor;
  }
  se (parametros.contribuinte?.valor) {
    criteriosParcelamentos << "idContribuinte in ($parametros.contribuinte.valor)";
  }
  se (parametros.bairro?.valor) {
    criteriosParcelamentos << "contribuinte.endereco.bairro.id = " + parametros.bairro.valor;
  }
  se (parametros.logradouro?.valor) {
    criteriosParcelamentos << "contribuinte.endereco.logradouro.id = " + parametros.logradouro.valor;
  }
  se (dataPgtoInicial) {
    criteriosParcelamentos << "dataPagamento >= '" + Datas.formatar(parametros.dataPgtoInicial.valor, "yyyy-MM-dd") + "'";
  }
  se (dataPgtoFinal) {
    criteriosParcelamentos << "dataPagamento <= '" + Datas.formatar(parametros.dataPgtoFinal.valor, "yyyy-MM-dd") + "'"
  }
  se (parametros.convenio?.valor) {
    criteriosParcelamentos << "idConvenio in ($parametros.convenio.valor)";
  }
  se (parametros.tipoPagamento?.valor) {
    tp = parametros.tipoPagamento.valor.split(',').collect{item -> "'$item'"}.join(',');
    criteriosParcelamentos << "tipoPagamento in ($tp)";
  }
  se (parametros.valorDiferenca?.valor) {
    criteriosParcelamentos << "valorDiferenca >= " + parametros.valorDiferenca.valor;
  }
  se (parametros.receita?.valor) {
    criteriosParcelamentos << "receita in ($parametros.receita.valor)";
  }
  se (anoParc) {
    criteriosParcelamentos << "(parcela.parcelamento.anoParcelamento in ($anoParc) or anoItemPago in ($anoParc))";
  }
  se (parametros.credito?.valor) {
    criteriosParcelamentos << "idCreditoTributario in ($parametros.credito.valor)";
  }
  se (parametros.imovel?.valor) {
    criteriosParcelamentos << "idImovelItemPago in ($parametros.imovel.valor)";
  }
  se (parametros.economico?.valor) {
    criteriosParcelamentos << "idEconomicoItemPago in ($parametros.economico.valor)";
  }
  se (parametros.nroParcelaDebito?.valor) {
    criteriosParcelamentos << "parcela.nroParcela in ($parametros.nroParcelaDebito.valor)";
  }
  
  camposPagamentosParcelamentos = "id, idConvenio, contribuinte(id, codigo, nome), tipoLancamento, tipoPagamento, dataPagamento, valorParcela, valorDiferenca, parcela(id, nroParcela, dtVencimento, parcelamento(nroParcelamento, anoParcelamento))";
  dadosPagamentosParcelamentos = FONTE_TRIBUTOS.pagamentos.parcelamentos.busca(criterio: criteriosParcelamentos.join(' and '), campos: camposPagamentosParcelamentos).collect({it});
  
  dadosPagamentosParcelamentos.collate(20).each { pagamentosParcelamentos ->
    
    idsPagamentos = pagamentosParcelamentos.collect({it.id});
    
    criterioDetalhesPagamentosParcelamentos = "pagamento.id in(${idsPagamentos.join(",")})" + (parametros.credito.valor && !parametros.credito.valor.vazio() ? " and idCredito in ($parametros.credito.valor)" : "") + (parametros.receita.valor && !parametros.receita.valor.vazio() ? " and idReceita in ($parametros.receita.valor)" : "") + (parametros.imovel.valor && !parametros.imovel.valor.vazio() ? " and idImovel in ($parametros.imovel.valor)" : "") + (parametros.economico.valor && !parametros.economico.valor.vazio() ? " and idEconomico in ($parametros.economico.valor)" : "");
    camposDetalhesPagamentosParcelamentos = "id, pagamento(id), valorDevidoCorrecao, valorDevidoJuros, valorDevidoMulta, valorPagoLancado, valorPagoMultaParcelada, valorPagoJurosParcelado, valorPagoCorrecaoParcelada, outrosDescCorrecao, outrosDescJuros, outrosDescMulta, outrosDescLancado, valorDiferencaTributo, valorPagoCorrecao, valorPagoJuros, valorPagoMulta";
    detalhesPagamentosParcelamentos = FONTE_TRIBUTOS.pagamentos.detalhes.busca(criterio: criterioDetalhesPagamentosParcelamentos, campos: camposDetalhesPagamentosParcelamentos).collect({it});
    
    pagamentosParcelamentos.each { pgtoParcelamento ->
      
      convenio = FONTE_TRIBUTOS.convenios.busca(criterio : "id = $pgtoParcelamento.idConvenio", primeiro : true);
      
      creditoAbreviatura = '';
      referente = [];
      dataVcto = nulo;
      nroParcela = nulo;
      ano = nulo;
      
      detalhesPagamento = detalhesPagamentosParcelamentos.findAll{item -> item.pagamento.id == pgtoParcelamento.id};
        
        valorParcela = detalhesPagamento.sum {
          (it.valorPagoLancado  + 
           it.valorPagoMultaParcelada + 
           it.valorPagoJurosParcelado + 
           it.valorPagoCorrecaoParcelada + 
           it.outrosDescCorrecao + 
           it.outrosDescJuros + 
           it.outrosDescMulta + 
           it.outrosDescLancado) - it.valorDiferencaTributo
        };
          
          referente = [
            codigo: pgtoParcelamento.parcela?.parcelamento?.nroParcelamento,
            descricao: 'Parcelamento ' + pgtoParcelamento.parcela?.parcelamento?.nroParcelamento
          ];
      nroParcela = pgtoParcelamento.parcela?.nroParcela;
      dataVcto = pgtoParcelamento.parcela?.dtVencimento;
      ano = pgtoParcelamento.parcela?.parcelamento?.anoParcelamento;
      valorParcela = pgtoParcelamento.valorParcela;
      
      pagamento = [
        contribuinte: pgtoParcelamento.contribuinte?.codigo,
        nomeContribuinte : pgtoParcelamento.contribuinte.nome,
        pagtoDe: enumerador.converter(pgtoParcelamento.tipoLancamento),
        referente: referente,
        ano: ano,
        creditoAbreviatura: creditoAbreviatura,
        parcela: nroParcela,
        dataVcto: dataVcto,
        dataPagamento: pgtoParcelamento.dataPagamento,
        tipoPagamento: enumerador.converter(pgtoParcelamento.tipoPagamento),
        convenio: convenio.nroConvenio,
        valorParcela: valorParcela,
        valorDevidoCorrecao: detalhesPagamento.sum { it.valorDevidoCorrecao },
        valorDevidoJuros: detalhesPagamento.sum { it.valorDevidoJuros },
        valorDevidoMulta: detalhesPagamento.sum { it.valorDevidoMulta },
        valorPagoParcela: detalhesPagamento.sum { (it.valorPagoLancado + it.valorPagoMultaParcelada + it.valorPagoJurosParcelado + it.valorPagoCorrecaoParcelada) },
        valorPagoCorrecao: detalhesPagamento.sum { it.valorPagoCorrecao },
        valorPagoJuros: detalhesPagamento.sum { it.valorPagoJuros },
        valorPagoMulta: detalhesPagamento.sum { it.valorPagoMulta },
        valorDiferenca: pgtoParcelamento.valorDiferenca
      ];
      relatorio.inserirLinha(pagamento);
    }
  }
}

if (parametros.tipoPagamento?.valor?.split(',')?.contains('SEM_PARCELA')) {
  criterio = ["dataHoraEstorno is null and tipoPagamento = 'SEM_PARCELA'"];
  
  se (parametros.id?.valor) {
    criterio << "id = " + parametros.id.valor;
  }
  se (parametros.contribuinte?.valor) {
    criterio << "idContribuinte in ($parametros.contribuinte.valor)";
  }
  se (parametros.bairro?.valor) {
    criterio << "contribuinte.endereco.bairro.id = " + parametros.bairro.valor;
  }
  se (parametros.logradouro?.valor) {
    criterio << "contribuinte.endereco.logradouro.id = " + parametros.logradouro.valor;
  }
  se (dataPgtoInicial) {
    criterio << "dataPagamento >= '" + Datas.formatar(parametros.dataPgtoInicial.valor, "yyyy-MM-dd") + "'";
  }
  se (dataPgtoFinal) {
    criterio << "dataPagamento <= '" + Datas.formatar(parametros.dataPgtoFinal.valor, "yyyy-MM-dd") + "'"
  }
  se (parametros.convenio?.valor) {
    criterio << "idConvenio in ($parametros.convenio.valor)";
  }
  se (parametros.valorDiferenca?.valor) {
    criterio << "valorDiferenca >= " + parametros.valorDiferenca.valor;
  }
  se (parametros.receita?.valor) {
    criterio << "receita in ($parametros.receita.valor)";
  }
  se (anoParc) {
    criterio << "(parcela.parcelamento.anoParcelamento in ($anoParc) or anoItemPago in ($anoParc))";
  }
  se (parametros.credito?.valor) {
    criterio << "idCreditoTributario in ($parametros.credito.valor)";
  }
  se (parametros.imovel?.valor) {
    criterio << "idImovelItemPago in ($parametros.imovel.valor)";
  }
  se (parametros.economico?.valor) {
    criterio << "idEconomicoItemPago in ($parametros.economico.valor)";
  }
  se (parametros.nroParcelaDebito?.valor) {
    criterio << "parcela.nroParcela in ($parametros.nroParcelaDebito.valor)";
  }
  
  dadosPagamentosParcelamentos = FONTE_TRIBUTOS.pagamentos.busca(criterio: criterio.join(' and ')).collect({it});
  
  dadosPagamentosParcelamentos.collate(20).each { pagamentosSemParcela ->
    
    idsPagamentos = pagamentosSemParcela.collect({it.id});
    
    criterioDetalhesPagamentosParcelamentos = "pagamento.id in(${idsPagamentos.join(",")})" + (parametros.credito.valor && !parametros.credito.valor.vazio() ? " and idCredito in ($parametros.credito.valor)" : "") + (parametros.receita.valor && !parametros.receita.valor.vazio() ? " and idReceita in ($parametros.receita.valor)" : "") + (parametros.imovel.valor && !parametros.imovel.valor.vazio() ? " and idImovel in ($parametros.imovel.valor)" : "") + (parametros.economico.valor && !parametros.economico.valor.vazio() ? " and idEconomico in ($parametros.economico.valor)" : "");
    camposDetalhesPagamentosParcelamentos = "id, pagamento(id), valorDevidoCorrecao, valorDevidoJuros, valorDevidoMulta, valorPagoLancado, valorPagoMultaParcelada, valorPagoJurosParcelado, valorPagoCorrecaoParcelada, outrosDescCorrecao, outrosDescJuros, outrosDescMulta, outrosDescLancado, valorDiferencaTributo, valorPagoCorrecao, valorPagoJuros, valorPagoMulta";
    detalhesPagamentosParcelamentos = FONTE_TRIBUTOS.pagamentos.detalhes.busca(criterio: criterioDetalhesPagamentosParcelamentos, campos: camposDetalhesPagamentosParcelamentos).collect({it});
    
    pagamentosSemParcela.each { pgto ->
      
      convenio = FONTE_TRIBUTOS.convenios.busca(criterio : "id = $pgto.idConvenio", primeiro : true);
      
      creditoAbreviatura = '';
      referente = [];
      dataVcto = nulo;
      nroParcela = nulo;
      ano = nulo;
      
      detalhesPagamento = detalhesPagamentosParcelamentos.findAll{item -> item.pagamento.id == pgto.id};
        
        valorParcela = detalhesPagamento.sum {
          (it.valorPagoLancado  + 
           it.valorPagoMultaParcelada + 
           it.valorPagoJurosParcelado + 
           it.valorPagoCorrecaoParcelada + 
           it.outrosDescCorrecao + 
           it.outrosDescJuros + 
           it.outrosDescMulta + 
           it.outrosDescLancado) - it.valorDiferencaTributo
        };
          
          referente = [
            codigo: pgto.parcela?.parcelamento?.nroParcelamento,
            descricao: 'Parcelamento ' + pgto.parcela?.parcelamento?.nroParcelamento
          ];
      nroParcela = pgto.parcela?.nroParcela;
      dataVcto = pgto.parcela?.dtVencimento;
      ano = pgto.parcela?.parcelamento?.anoParcelamento;
      valorParcela = pgto.valorParcela;
      
      pagamento = [
        contribuinte: 0,
        nomeContribuinte : "CONTRIBUINTE_SEM_PARCELA",
        pagtoDe: enumerador.converter(pgto.tipoLancamento),
        referente: referente,
        ano: ano,
        creditoAbreviatura: creditoAbreviatura,
        parcela: nroParcela,
        dataVcto: dataVcto,
        dataPagamento: pgto.dataPagamento,
        tipoPagamento: enumerador.converter(pgto.tipoPagamento),
        convenio: convenio.nroConvenio,
        valorParcela: valorParcela,
        valorDevidoCorrecao: 0,
        valorDevidoJuros: 0,
        valorDevidoMulta: 0,
        valorPagoParcela: valorParcela,
        valorPagoCorrecao: 0,
        valorPagoJuros: 0,
        valorPagoMulta: 0,
        valorDiferenca: 0
      ];
      relatorio.inserirLinha(pagamento);
    }
  }
}

retornar relatorio;

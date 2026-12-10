acrescimos = importar "acrescimos";

FonteTributos = Dados.tributos.v2;

// Tipo de lançamento e crédito tributário viraram listas múltiplas
// Compara com == (contains() falha quando o item vem como GString)
tiposSelecionados = (parametros.tipo?.selecionados?.valor ?: []).findAll{ it != nulo && "${it}" != "" };
BUSCA_DEBITOS = tiposSelecionados.find{ it == "DEBITOS" } != nulo;
BUSCA_DIVIDAS = tiposSelecionados.find{ it == "DIVIDAS" } != nulo;
BUSCA_PARCELAMENTOS = tiposSelecionados.find{ it == "PARCELAMENTOS" } != nulo;

filtro = [];

creditosSelecionados = (parametros.creditoTributario?.selecionados?.valor ?: []).findAll{ it != nulo && "${it}" != "" };
se (creditosSelecionados.size() > 0) {
  filtro << "creditoTributario.id in (${creditosSelecionados.join(',')})";
}

se (parametros.ano?.valor != nulo) {
  filtro << "(ano = $parametros.ano.valor or anoComposicao = $parametros.ano.valor)";
}

se (parametros.tipoPessoa?.valor != nulo) {
  filtro << "contribuinte.tipoPessoa = '$parametros.tipoPessoa.valor'";
}

se (parametros.dataVencimentoInicial?.valor != nulo && parametros.dataVencimentoFinal?.valor != nulo) {
  dataInicial = parametros.dataVencimentoInicial.valor;
  dataFinal = parametros.dataVencimentoFinal.valor;

  diaInicial = Datas.dia(dataInicial);
  mesInicial = Datas.mes(dataInicial);

  se (Caracteres.tamanho(diaInicial + '') == 1) {
    diaInicial = '0' + diaInicial;
  }
  se (Caracteres.tamanho(mesInicial + '') == 1) {
    mesInicial = '0' + mesInicial;
  }

  diaFinal = Datas.dia(dataFinal);
  mesFinal = Datas.mes(dataFinal);

  se (Caracteres.tamanho(diaFinal + '') == 1) {
    diaFinal = '0' + diaFinal;
  }
  se (Caracteres.tamanho(mesFinal + '') == 1) {
    mesFinal = '0' + mesFinal;
  }

  dataInicialStr = Datas.ano(dataInicial) + '-' + mesInicial + '-' + diaInicial;
  dataFinalStr = Datas.ano(dataFinal) + '-' + mesFinal + '-' + diaFinal;
  filtro << "dataVencimento >= " + dataInicialStr + " and dataVencimento <= " + dataFinalStr;
}

se (!BUSCA_DEBITOS) {
  filtro << "valorDebitos = 0"
}

se (!BUSCA_DIVIDAS) {
  filtro << "valorDividas = 0"
}

se (!BUSCA_PARCELAMENTOS) {
  filtro << "valorParcelamentos = 0"
}

//imprimir "Critério: " + filtro.join(' and ');

esquema = [
  idReduzidoContribuinte: Esquema.inteiro,
  nomeContribuinte: Esquema.caracter,
  enderecoContribuinte: Esquema.caracter,
  valorDebitos: Esquema.numero,
  valorDividas: Esquema.numero,
  valorParcelamentos: Esquema.numero,
  valorTotal: Esquema.numero
];
fonte = Dados.dinamico.v2.novo(esquema);

quantidadeSolicitada = parametros.quantidadeContribuintes?.valor;

dataBase = Datas.hoje();
se (parametros.dataBase?.valor != nulo) {
  dataBase = parametros.dataBase.valor;
}

output = [];

//imprimir "Iniciando processamento...";
percorrer (FonteTributos.maioresDevedores.busca(criterio: filtro.join(' and '))) { dado, index ->
  se (index % 250 == 0) {
    //imprimir "Processando dados ${index} ${dado}";
  }

  valorDebitos = 0;
  se (BUSCA_DEBITOS && dado.idsDebitos != nulo && !Caracteres.vazio(dado.idsDebitos)) {
    idsDebitos = dado.idsDebitos.split(",").collect{idDebito -> idDebito};
    acrescimosDebitos = acrescimos.calcular('debitos', idsDebitos, dataBase);
    valorDebitos = acrescimosDebitos.sum { debito -> (debito.valor + debito.correcao + debito.juro + debito.multa) - debito.valorBeneficio};
  }

  valorDividas = 0;
  se (BUSCA_DIVIDAS && dado.idsDividas != nulo && !Caracteres.vazio(dado.idsDividas)) {
    idsDividas = dado.idsDividas.split(",").collect{idDivida -> idDivida};
    acrescimosDividas = acrescimos.calcular('dividas', idsDividas, dataBase);
    valorDividas = acrescimosDividas.sum { divida -> (divida.valor + divida.correcao + divida.juro + divida.multa) - divida.valorRemissao - divida.valorAnistiaTributo - divida.valorAnistiaCorrecao - divida.valorAnistiaJuro - divida.valorAnistiaMulta};
  }

  valorParcelamentos = 0;
  se (BUSCA_PARCELAMENTOS && dado.idsParcelamentos != nulo && !Caracteres.vazio(dado.idsParcelamentos)) {
    idsParcelamentos = dado.idsParcelamentos.split(",").collect{idParcelamento -> idParcelamento};
    idsParcelamentos = idsParcelamentos.groupBy{item -> item}.collect{item, itens-> item};
    acrescimosParcelamentos = acrescimos.calcular('parcelamentos', idsParcelamentos, dataBase);
    valorParcelamentos = acrescimosParcelamentos.sum { parcela -> (parcela.valor + parcela.taxas + parcela.correcaoPreFixada + parcela.juroDeFinanciamento + parcela.correcao + parcela.juro + parcela.multa) - parcela.desconto};
  }

  se (valorDebitos == nulo) {
    valorDebitos = 0;
  }
  se (valorDividas == nulo) {
    valorDividas = 0;
  }
  se (valorParcelamentos == nulo) {
    valorParcelamentos = 0;
  }
  valorTotal = valorDebitos + valorDividas + valorParcelamentos;

  se (valorTotal > 0) {
    linha = [
      idReduzidoContribuinte: dado.contribuinte.codigo,
      idContribuinte: dado.contribuinte.id,
      nomeContribuinte: dado.contribuinte.nome,
      valorDebitos: valorDebitos,
      valorDividas: valorDividas,
      valorParcelamentos: valorParcelamentos,
      valorTotal: valorTotal
    ];
	output << linha;

    se (output.size() == quantidadeSolicitada) {
      //imprimir "Encontrado limite em ${output.size()}";
      parar();
    }
  }
}
//imprimir "Finalizado processamento";

//imprimir "Processando ordenação e fonte...";
// ATENÇÂO para ordenação decrescente
output = output.sort{it -> -it.valorTotal};
// Endereço principal do contribuinte, buscado só para as linhas que vão para o relatório
output.each { linha ->
  endereco = FonteTributos.contribuinte.enderecos.busca(parametros: [idContribuinte: linha.idContribuinte], criterio: "principal = 'SIM'", primeiro: true);
  se (endereco == nulo) {
    endereco = FonteTributos.contribuinte.enderecos.busca(parametros: [idContribuinte: linha.idContribuinte], primeiro: true);
  }
  fonte.inserirLinha([
    idReduzidoContribuinte: linha.idReduzidoContribuinte,
    nomeContribuinte: linha.nomeContribuinte,
    enderecoContribuinte: endereco?.enderecoFormatado ?: "",
    valorDebitos: linha.valorDebitos,
    valorDividas: linha.valorDividas,
    valorParcelamentos: linha.valorParcelamentos,
    valorTotal: linha.valorTotal
  ]);
}
//imprimir "Ordenação e eonte processada.";
retornar fonte;

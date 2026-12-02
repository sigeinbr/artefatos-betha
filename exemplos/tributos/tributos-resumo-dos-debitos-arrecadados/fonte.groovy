esquema = [
  credito: Esquema.objeto([
    abreviatura: Esquema.caracter, 
    descricao: Esquema.caracter
  ]),
  configuracao: Esquema.objeto([ 
    descricao: Esquema.caracter 
  ]),
  nroParcela: Esquema.inteiro,
  receita: Esquema.objeto([
    abreviatura: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  valorPagoParcela: Esquema.numero,
  valorPagoCorrecao: Esquema.numero,
  valorPagoJuros: Esquema.numero,
  valorPagoMulta: Esquema.numero,
  valorDiferenca: Esquema.numero,
  quebraId: Esquema.caracter,
  quebraCampo: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

fontePagamentos = Dados.tributos.v2.pagamentos.detalhes;

criterio = "pagamento.debito.id is not null"; // PADRÃO APRESENTARÁ APENAS OS DÉBITOS



if (parametros.credito?.valor) {
	criterio +=  " and idCredito in ($parametros.credito.valor)";
}

if (parametros.receita?.valor) {
    criterio +=  " and idReceita in ($parametros.receita.valor)";
}

if (parametros.ano?.valor) {
	criterio +=  " and ano = " + parametros.ano.valor;  
}

if (parametros.pessoa?.valor) {
	criterio +=  " and idContribuinte in ($parametros.pessoa.valor)";
}

bairro = parametros.bairro.valor;
if (bairro && bairro != '') {
	criterio +=  " and ( economico.endereco.bairro.id in ($parametros.bairro.valor)" +
    " or contribuinte.endereco.bairro.id in ($parametros.bairro.valor)" + 
    " or imovel.endereco.bairro.id in ($parametros.bairro.valor) )";    
}

if (parametros.tipoBaixa?.valor) {
	criterio +=  " and tipoBaixa in ('$parametros.tipoBaixa.valor')";
}

logradouro = parametros.logradouro.valor;
if (logradouro && logradouro != '') {
	criterio +=  " and ( economico.endereco.logradouro.id in ($logradouro)" +
    " or contribuinte.endereco.logradouro.id in ($logradouro)" + 
    " or imovel.endereco.logradouro.id in ($logradouro) )";
}

parcelas = parametros.nroParcela.selecionados
if (parcelas) {
  criterio +=  " and nroParcela in (${parcelas.join(',')})";
}

//criterio += " and nroParcela in (1, 2, 3)"


if (parametros.configuracao?.valor) {
	criterio +=  " and idConfigParcelamento = " + parametros.configuracao.valor;
}


if (parametros.dataPgtoInicial?.valor) {
  	criterio += " and dataPagamentoString >= '" + Datas.formatar(parametros.dataPgtoInicial.valor, "yyyy-MM-dd") + "'";
}
if (parametros.dataPgtoFinal?.valor) {
	criterio +=  " and dataPagamentoString <= '" + Datas.formatar(parametros.dataPgtoFinal.valor, "yyyy-MM-dd") + "'"
}


if (parametros.dataVencimentoInicial?.valor) {
  	criterio += " and dtVencimento >= '" + Datas.formatar(parametros.dataVencimentoInicial.valor, "yyyy-MM-dd") + "'";
}
if (parametros.dataVencimentoFinal?.valor) {
	criterio +=  " and dtVencimento <= '" + Datas.formatar(parametros.dataVencimentoFinal.valor, "yyyy-MM-dd") + "'"
}


if (parametros.dataCreditoInicial?.valor) {
  	criterio += " and dataCreditoString >= '" + Datas.formatar(parametros.dataCreditoInicial.valor, "yyyy-MM-dd") + "'";
}
if (parametros.dataCreditoFinal?.valor) {
	criterio +=  " and dataCreditoString <= '" + Datas.formatar(parametros.dataCreditoFinal.valor, "yyyy-MM-dd") + "'"
}


if (parametros.dataLancamentoInicial?.valor) {
  	criterio += " and dtLancamento >= '" + Datas.formatar(parametros.dataLancamentoInicial.valor, "yyyy-MM-dd") + "'";
}
if (parametros.dataLancamentoFinal?.valor) {
	criterio +=  " and dtLancamento <= '" + Datas.formatar(parametros.dataLancamentoFinal.valor, "yyyy-MM-dd") + "'"
}

quebra = parametros.quebra.selecionado?.valor
modelo = parametros.modelo.selecionado?.valor
def valorTotalDiferenca = 0
//criterio =  "ano = 2021"
//imprimir "criterio: " + criterio;
linha = []
pagamentos = fontePagamentos.busca(criterio: criterio);

percorrer (pagamentos) { pgto ->
  //imprimir pgto
  
  quebraId = ""
  quebraCampo = ""
  quebraDescricao = ""
  if (quebra) {
    endereco = pgto.pagamento.contribuinte.endereco
    if (quebra == "BAIRRO") {
      quebraId = endereco?.bairro?.id
	  quebraCampo = endereco?.bairro?.nome
      if (quebraCampo && endereco.bairro.municipio.nome) {
        quebraCampo += " - $endereco.bairro.municipio.nome"
      }
      quebraDescricao = "Bairro: "
      
    } else if (quebra == "LOGRADOURO") {
      quebraId = endereco?.logradouro?.id
	  quebraCampo = endereco?.logradouro?.nome
      quebraDescricao = "Logradouro: "
      
    } else if (quebra == "DISTRITO") {
      quebraId = endereco?.distrito?.id
	  quebraCampo = endereco?.distrito?.nome
      quebraDescricao = "Distrito: "
      
    } else if (quebra == "CONDOMINIO") {
      quebraId = endereco?.condominio?.id
	  quebraCampo = endereco?.condominio?.nome
      quebraDescricao = "Condomínio: "
      
    } else if (quebra == "CONTRIBUINTE") {
      quebraId = pgto.pagamento.contribuinte.id
      quebraCampo = pgto.pagamento.contribuinte.nome?.toUpperCase()
      quebraDescricao = "Contribuinte: "
    }
    if (quebraCampo) {
      quebraCampo = quebraDescricao + quebraCampo
    } else {
      quebraCampo = quebraDescricao + "Não informado"
    }
  }
  
  //imprimir pgto.debito.descricaoParcelamento
  
  configParcelamento = pgto.debito?.descricaoParcelamento
  if (!configParcelamento) {
    configParcelamento = "Sem configuração"
  }
  valorDiferenca = pgto.valorDiferencaJuros
  valorTotalDiferenca += valorDiferenca
  //imprimir "total valor da diferença: ${valorTotalDiferenca}"
  linha << [
    credito: [
      descricao: pgto.debito?.descricaoCredito,
      abreviatura: pgto.debito?.abreviaturaCredito
    ],
    nroParcela: pgto.debito?.nroParcela,
    configuracao: [
      descricao: configParcelamento
    ],
    receita: [
      descricao: pgto.receita?.descricao,
      abreviatura: pgto.receita?.abreviatura
    ],
    valorPagoParcela: pgto.valorPagoLancado + pgto.valorPagoMultaParcelada + pgto.valorPagoJurosParcelado + pgto.valorPagoCorrecaoParcelada,
    valorPagoCorrecao: pgto.valorPagoCorrecao,
    valorPagoJuros: pgto.valorPagoJuros,
    valorPagoMulta: pgto.valorPagoMulta,
    valorDiferenca: pgto.valorDiferencaTributo,
    quebraId: quebraId,
    quebraCampo: quebraCampo
  ];
  //imprimir quebraCampo
  
  //imprimir "total valor da diferença: ${valorTotalDiferenca}"
}
imprimir "total valor da diferença: ${valorTotalDiferenca}"
if (modelo == "ANALITICO") {
  linha = linha.sort { a, b -> 
    a.quebraCampo <=> b.quebraCampo ?:
    a.quebraId <=> b.quebraId ?:
    a.credito.abreviatura <=> b.credito.abreviatura ?:
    a.configuracao.descricao <=> b.configuracao.descricao ?:
    a.nroParcela <=> b.nroParcela ?:
    a.receita.descricao <=> b.receita.descricao
  }
} else {
  linha = linha.sort { a, b -> 
    a.quebraCampo <=> b.quebraCampo ?:
    a.quebraId <=> b.quebraId ?:
    a.configuracao.descricao <=> b.configuracao.descricao ?:
    a.credito.abreviatura <=> b.credito.abreviatura 
  }
}



linha.each {
  fonte.inserirLinha(it);
}

retornar fonte;

fonteParcelamentos = Dados.tributos.v2.parcelamentos;

esquema = [
 ano_parcelamento : Esquema.inteiro,
 quantidade_parcelas : Esquema.inteiro,
 situacao_parcelas : Esquema.caracter,
 numero_parcelamento : Esquema.inteiro,
 data_parcelamento : Esquema.data,
 data_vencimento : Esquema.data,
 referente_codigo : Esquema.caracter,
 nome_referente : Esquema.caracter,
 div_executada : Esquema.caracter,
 conf_parcela : Esquema.caracter
]
fonte = Dados.dinamico.v2.novo(esquema);

// filtros
anoDeParam = parametros.anoDe?.valor;
anoAteParam = parametros.anoAte?.valor;
situacaoParam = parametros.situacao?.valor;
par_executa = parametros.executada?.valor;
configParcelamentoParam = parametros.configParcelamento?.valor;
idContribuinte = parametros.idContribuinte?.valor;
nroParcelamentoDeParam = parametros.nroParcelamentoDe?.valor;
nroParcelamentoAteParam = parametros.nroParcelamentoAte?.valor;
qtd_parcelas = parametros.qtdParcelas?.valor;

criterio = '';


se (parametros.qtdadeParcelasInicial?.valor) {
  criterio += 'qtdParcela >=' + parametros.qtdadeParcelasInicial?.valor;
}
se (parametros.qtdadeParcelasFinal?.valor) {
  se (!criterio.vazio()) {
    criterio += ' and '
  }
  criterio += 'qtdParcela <=' + parametros.qtdadeParcelasFinal?.valor;
}

se (anoDeParam) {
  se (!criterio.vazio()) {
    criterio += ' and ';
  }
  criterio += 'anoParcelamento >=' + anoDeParam;
}
se (anoAteParam) {
  se (!criterio.vazio()) {
    criterio += ' and ';
  }
  criterio += 'anoParcelamento <=' + anoAteParam;
}

se (situacaoParam) {
  se (!criterio.vazio()) {
    criterio += ' and ';
  }
  criterio += "situacao = '" + situacaoParam + "'";
}
se (par_executa) {
  se (!criterio.vazio()) {
    criterio += ' and ';
  }
  criterio += "dividaExecutada = '" + par_executa + "'";
}

se (configParcelamentoParam) {
  se (!criterio.vazio()) {
    criterio += ' and ';
  }
  criterio += "configParcelamento.id in ($configParcelamentoParam)";
}

se (nroParcelamentoDeParam) {
  se (!criterio.vazio()) {
    criterio += ' and ';
  }
  criterio += 'nroParcelamento >=' + nroParcelamentoDeParam;
}
se (nroParcelamentoAteParam) {
  se (!criterio.vazio()) {
    criterio += ' and ';
  }
  criterio += 'nroParcelamento <=' + nroParcelamentoAteParam;
}

imprimir "criterio -> " + criterio
dadosParcelamentos = fonteParcelamentos.busca(criterio: criterio);

percorrer (dadosParcelamentos) { par ->
 ano_parcelamento = par.anoParcelamento
 quantidade_parcelas = par.qtdParcela
 situacao_parcelas = par.situacao
 numero_parcelamento = par.nroParcelamento
 data_parcelamento = par.dhParcelamento
 data_vencimento = par.dtVencimento
 referente_codigo = par.contribuinte.codigo
 nome_referente = par.contribuinte.nome
  
 linha = [
 ano_parcelamento : ano_parcelamento,
 quantidade_parcelas : quantidade_parcelas,
 situacao_parcelas : situacao_parcelas.descricao,
 numero_parcelamento : numero_parcelamento,
 data_parcelamento : data_parcelamento,
 data_vencimento : data_vencimento,
 referente_codigo : referente_codigo,
 nome_referente : nome_referente,
 div_executada : par.dividaExecutada.descricao.toString(),
 conf_parcela : par.configParcelamento.descricao
 ] 
  imprimir linha;
  
  fonte.inserirLinha(linha);
  
}

retornar fonte;



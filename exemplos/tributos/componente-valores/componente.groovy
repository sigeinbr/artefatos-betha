enumerador = importar "enumerador";
DadosDebitos = Dados.tributos.v2.debitos;

lancamentosStorage = [:];
formasPagtoStorage = [:];

fnLancamento = { idLancamento, listagemReceitas ->
  lancamentos = [];
  if (lancamentosStorage[idLancamento]) {
  	 lancamentos = lancamentosStorage[idLancamento].collect{item -> item};
  } else {
    if (listagemReceitas) {
      lancamentosStorage[idLancamento] = listagemReceitas.findAll { item -> 
        item.debito.idLancamento == idLancamento 
      };
    } else {
      lancamentosStorage[idLancamento] = DadosDebitos.receitas.busca(
        criterio: "debito.idLancamen = $idLancamento"
      ).collect { item -> item };
    }
    lancamentos = lancamentosStorage[idLancamento].collect{item -> item};
  }
  return lancamentos;
}

fnReceitas = { receitas, dataBase -> 
  novaListagemReceitas = [];
  receitas.each { receita ->
  	rec = fnReceita(receita, dataBase, receitas);
    se (rec.vlLancamento > 0) {
      novaListagemReceitas << receita;
    }
  }
  return novaListagemReceitas;
}

fnReceita = { receita, dataBase, listagemReceitas ->
  receitas = [];
  if (listagemReceitas) {
   	receitas = fnLancamento(receita.debito.idLancamento, listagemReceitas); 
  } else {
  	receitas = fnLancamento(receita.debito.idLancamento);
  }
  idFormaPagtoPrincipal = 0;
  retorno = [
    vlLancamento: 0,
    vlDescontoLancamento: 0
  ];
  if (!(receita.debito.situacao.valor in ('CANCELADA'))) {
    if (formasPagtoStorage[receita.debito.idLancamento]) {
      idFormaPagtoPrincipal = formasPagtoStorage[receita.debito.idLancamento];
    } else {
      unicasNaoVencidasAndParceladas = receitas.findAll { it -> it.debito.dtVencimento >= dataBase || enumerador.converter(it.debito.unica).valor == 'NAO' };
        
      if(unicasNaoVencidasAndParceladas.size() == 0){
      	unicasNaoVencidasAndParceladas = receitas.findAll { it -> it.debito.dtVencimento >= dataBase || enumerador.converter(it.debito.unica).valor == 'SIM'};
      }  
      
      formaPagtoPrincipal = unicasNaoVencidasAndParceladas
        .groupBy { enumerador.converter(it.debito.unica).valor == 'SIM' ? (it.debito.id * -1) : (it.debito.idConfigParcelamento ?: 0) }
        .collectEntries { [ (it.key): it.value.sum { s -> s.vlLancado - s.vlDesconto } ] }
        .min { it.value };
      idFormaPagtoPrincipal = formaPagtoPrincipal?.key ?: 0;
      formasPagtoStorage[receita.debito.idLancamento] = idFormaPagtoPrincipal;  
    }
    if (
        (receita.debito.id * -1 == idFormaPagtoPrincipal) || 
        (receita.debito.idConfigParcelamento == idFormaPagtoPrincipal && enumerador.converter(receita.debito.unica).valor == 'NAO')
    ) {
      retorno['vlLancamento'] = receita.vlLancado;
      retorno['vlDescontoLancamento'] = receita.vlDesconto;
    }
  }
  retornar retorno;
}

Scripts.exportar(
  receita: fnReceita, 
  receitas: fnReceitas
);
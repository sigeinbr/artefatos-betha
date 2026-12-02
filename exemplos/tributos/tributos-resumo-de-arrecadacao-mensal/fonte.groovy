enumerador = importar "enumerador";

fonte = Dados.tributos.v2.pagamentos.detalhes.mensal;

esquema = [ 
	creditos: Esquema.caracter,
	ano: Esquema.inteiro,
	mes: Esquema.inteiro,
	valorPagoUnica: Esquema.numero,
	valorPagoNaoUnica: Esquema.numero,
	qtdUnica: Esquema.inteiro,
qtdNaoUnica: Esquema.inteiro
];

relatorio = Dados.dinamico.v2.novo(esquema);
criterio = '';
se (parametros.dataPgtoInicial?.valor) {
	se (criterio!='') {
		criterio += ' and ';
	}
	criterio += "dataPagamento >= " + Datas.formatar(parametros.dataPgtoInicial.valor, "yyyy-MM-dd");
}

se (parametros.dataPgtoFinal?.valor) {
	se (criterio!='') {
		criterio += ' and ';
	}
	criterio +=  "dataPagamento <= " + Datas.formatar(parametros.dataPgtoFinal.valor, "yyyy-MM-dd");
}

se (parametros.credito?.valor) {
	se (criterio!='') {
		criterio += ' and ';
	}
	criterio +=  "debito.idCredito in ($parametros.credito.valor)";
}

se (parametros.receita?.valor) {
	se (criterio!='') {
		criterio += ' and ';
	}
	criterio +=  "debito.idReceita in ($parametros.receita.valor)";
}

se (parametros.ano?.valor) {
	se (criterio!='') {
		criterio += ' and ';
	}
	criterio +=  "debito.ano = " + parametros.ano.valor;
}

se (parametros.tipoReferente?.selecionado) {
	se (criterio!='') {
		criterio += ' and ';
	}
	criterio +=  "debito.tipoCadastro = '" + parametros.tipoReferente.selecionado + "'";
}

imprimir criterio;

pagamentos = fonte.busca(criterio: criterio);

agrp = pagamentos.groupBy {it->it.anoPagto+'/'+it.mes};

creditos = '';

agrp.each {periodo, pgtos->
	valorUnica = 0;
	valorNaoUnica = 0;
	qtdUnica = 0;
	qtdNaoUnica = 0;
	mes = 0;
	ano = 0;
  
	percorrer (pgtos) { pgto->
		mes = pgto.mes;
		ano = pgto.anoPagto;
		imprimir pgto;
		creditos = pgto.abreviaturaCreditos + ',' + creditos;
		unica = enumerador.converter(pgto.unica);
		se (unica.valor =='SIM') {
			valorUnica = valorUnica + pgto.totalArrecadado;
			qtdUnica += pgto.qtdadePagamentos;
		} senao {
			valorNaoUnica = valorNaoUnica + pgto.totalArrecadado;
			qtdNaoUnica += pgto.qtdadePagamentos;	
		}
		se (valorUnica && qtdUnica && valorNaoUnica && qtdNaoUnica == nulo) {
			qtdNaoUnica = 0; 
			qtdUnica = 0;
			valorNaoUnica = 0;
			qtdNaoUnica = 0;
		}
	}

	linha = [
		creditos: '',
		ano: ano,
		mes: mes,
		valorPagoUnica: valorUnica,
		valorPagoNaoUnica: valorNaoUnica,
		qtdUnica: qtdUnica,
		qtdNaoUnica: qtdNaoUnica
	];

	relatorio.inserirLinha(linha);  
}

resumo = creditos.split(',').collect().toSet();

linha = [
  creditos: resumo.toString()
]

relatorio.inserirLinha(linha);  

retornar relatorio;
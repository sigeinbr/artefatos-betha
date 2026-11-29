dataInicio 		= parametros.dataInicio.valor.format("yyyy-MM-dd");
dataFinal 		= parametros.dataFinal.valor.format("yyyy-MM-dd");
p_consolidado	= parametros.p_consolidado?.selecionado?.valor;
filtroCredor	= parametros.credor.selecionados.valor?:null;
filtroEntidade 	= parametros.entidade.selecionados.valor?:null;
filtroLiq 		= parametros.numLiquidacao.selecionados.valor?:null;
filtroRec 		= parametros.numRecurso?.selecionados.valor?:null;
filtroNat 		= parametros.natureza.selecionados.valor?:null;
dataInicio2 	= parametros.dataInicio.valor.format("yyyy");
imprimir filtroRec
liquidacoes = [:];
criterioLiquidacao = "data >= $dataInicio and data <= $dataFinal";
criterio = "liquidacao.data >= $dataInicio and liquidacao.data <= $dataFinal";

if(filtroNat) {
  filtroNat = filtroNat.join(",");
  criterio += " and liquidacao.empenho.natureza.numero in ($filtroNat)";
  criterioLiquidacao += " and empenho.natureza.numero in ($filtroNat)";
}

if(filtroRec) {
  filtroRec = filtroRec.join(",");
  criterio += " and liquidacao.empenho.recursoVinculo.recurso.id in ($filtroRec)";
  criterioLiquidacao += " and empenho.recursoVinculo.recurso.id in ($filtroRec)";
}

if(filtroLiq) {
  filtroLiq = filtroLiq.join(",");
  criterio += " and liquidacao.numeroCadastro.numero in ($filtroLiq)";
  criterioLiquidacao += " and numeroCadastro.numero in ($filtroLiq)";
}

if(filtroCredor) {
  filtroCredor = filtroCredor.join(",");
  criterio += " and liquidacao.empenho.credor.id in ($filtroCredor)";
  criterioLiquidacao += " and empenho.credor.id in ($filtroCredor)";
}

if(filtroEntidade && p_consolidado == "N") {
  filtroEntidade = filtroEntidade.join(",");
  criterio += " and liquidacao.entidade.id in ($filtroEntidade)";
  criterioLiquidacao += " and entidade.id in ($filtroEntidade)";
}

dataBase = Dados.dinamico.v2.novo(  
  valorLiquidacao 			: Esquema.numero,
  valorRetencao 			: Esquema.numero,
  valorAnulacao				: Esquema.numero,
  valorPago					: Esquema.numero,
  saldoLiquidacao			: Esquema.numero,
  entidadeNome				: Esquema.caracter,
  dataEmissao 				: Esquema.data,
  dataVencimento			: Esquema.caracter,
  numeroEmpenho				: Esquema.numero,
  numeroDespesa 			: Esquema.caracter,
  numeroLiquidacao 			: Esquema.caracter,
  numeroDotacao				: Esquema.caracter,
  naturezaEmpenho 			: Esquema.caracter,
  recursoEmpenho 			: Esquema.caracter,
  credor					: Esquema.caracter,
  funcionalEmpenho 			: Esquema.caracter,
  programaEmpenho 			: Esquema.caracter,
  proAtiv 					: Esquema.caracter,
  marcadorEmpenho 			: Esquema.caracter,
  orgUnid					: Esquema.caracter,
  docs						: Esquema.caracter
);
imprimir criterio
imprimir criterioLiquidacao
Dados.contabilidade.v1.liquidacoesEmpenhos.busca(
  criterio : criterioLiquidacao, 
  campos : "entidade.nome, numeroCadastro.numero, id, data, valor, empenho.numero, empenho.natureza.id, empenho.despesa.natureza.numero, empenho.despesa.numero, empenho.recursoVinculo.recurso.numero, empenho.credor.nome, empenho.natureza.numero, empenho.despesa.funcao.numero, empenho.despesa.programa.numero, empenho.despesa.acao.numero, empenho.marcadores, empenho.despesa.subfuncao.numero, empenho.despesa.organograma.numero", 
  ordenacao : "entidade.id asc, data asc, numeroCadastro.numero asc"
).each{ liq -> 
  liquidacoes[liq.id] = [
    id						: liq.id,
    numeroLiquidacao 		: liq.numeroCadastro.numero,
    dataEmissao 			: liq.data,
    valorLiquidacao 		: liq.valor, 
    valorAnulacao 			: 0.0,
    valorRetencao			: 0.0, 
    valorPago 				: 0.0,
    saldoLiquidacao			: liq.valor,
    numeroEmpenho			: liq.empenho.numero,
    pagamentos				: 0,
    recursoEmpenho 			: liq.empenho.recursoVinculo.recurso.numero.replaceAll(
      '([0-9]{1})([0-9]{1})([0-9]{2})([0-9]{4})','$1\\.$2\\.$3\\.$4'),
    funcionalEmpenho 		: liq.empenho.despesa.funcao.numero + "." +
    liq.empenho.despesa.subfuncao.numero + "." +
    liq.empenho.despesa.programa.numero,
    proAtiv		 			: liq.empenho.despesa.acao.numero.replaceAll('([0-9]{1})([0-9]{3})','$1\\.$2'),
    numeroDotacao 			: liq.empenho.despesa.numero,
    dataVencimento			: "",
    credor					: liq.empenho.credor.nome,
    naturezaEmpenho 		: liq.empenho.natureza.numero.replaceAll(
      '([0-9]{1})([0-9]{1})([0-9]{2})([0-9]{2})([0-9]{2})([0-9]{6})',
      '$1\\.$2\\.$3\\.$4\\.$5'),
    orgUnid					: liq.empenho.despesa.organograma.numero.replaceAll('([0-9]{2})([0-9]{3})','$1\\.$2'),
    entidadeNome 			: liq.entidade.nome,
    docs					: ""
  ];                          
}

Dados.contabilidade.v1.vencimentos.busca(
  criterio : criterio,
  campos : "vencimento.data, liquidacao.id"
).each{venc -> 
  liquidacoes[venc.liquidacao.id].dataVencimento += venc.vencimento.data.format("dd/MM/yyyy");
}

Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos.busca(
  criterio : criterio,
  campos : "id, liquidacao.id, anulacao.valor"
).each{anulLiqEmp -> 
  liquidacoes[anulLiqEmp.liquidacao.id].valorAnulacao += anulLiqEmp.anulacao.valor
  liquidacoes[anulLiqEmp.liquidacao.id].saldoLiquidacao -= anulLiqEmp.anulacao.valor       
}

Dados.contabilidade.v1.retencoes.liquidacoes.busca(
  criterio : criterio, 
  campos : "retencaoVinculo.valor, liquidacao.id"
).each{retLiq -> 
  liquidacoes[retLiq.liquidacao.id].valorRetencao += retLiq.retencaoVinculo.valor
  liquidacoes[retLiq.liquidacao.id].saldoLiquidacao -= retLiq.retencaoVinculo.valor
}

Dados.contabilidade.v1.pagamentosVinculosLiquidacoes.busca(
  criterio : criterio, 
  campos : "pagamento.id , liquidacao.especificacao, liquidacao.id, valor, pagamento.numeroCadastro.numero, pagamento.id"
).each{ pag -> 
  liquidacoes[pag.liquidacao.id].valorPago += pag.valor
  liquidacoes[pag.liquidacao.id].saldoLiquidacao -= pag.valor
  liquidacoes[pag.liquidacao.id].pagamentos += pag.pagamento.id
 
  fontePagamentosEmpenhos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
filtroPagamentosEmpenhos = "pagamento.id = $pag.pagamento.id "
   if(filtroEntidade){
    filtroPagamentosEmpenhos += " and anulacao.entidade.id in ($filtroEntidade)"
  }
dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: "valorAnulacaoBaixa", criterio: filtroPagamentosEmpenhos)
percorrer (dadosPagamentosEmpenhos) { anulpag ->
liquidacoes[pag.liquidacao.id].saldoLiquidacao += anulpag.valorAnulacaoBaixa
}
}

listaAnulacoes = [:]
Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(
  criterio : "pagamento.empenho.data >= $dataInicio and pagamento.empenho.data <= $dataFinal", 
  campos : "anulacao.valor, pagamento.id"
).each{ ape ->
  listaAnulacoes[ape.pagamento.id] = [valorAnulacao : ape.anulacao.valor, indice : ape.pagamento.id]
}

liquidacoes.each{t,item->
  se(listaAnulacoes[item.pagamentos]){
    liquidacoes[item.id].valorPago -= listaAnulacoes[item.pagamentos].valorAnulacao
    liquidacoes[item.id].saldoLiquidacao -= listaAnulacoes[item.pagamentos].valorAnulacao
  }
}

Dados.contabilidade.v1.comprovantesLiquidacoes.busca( 
  criterio: criterio,
  campos: "liquidacao.id, comprovanteVinculo(comprovante(numero,valor,serie,data,credor(nome)))"
).each{ comp ->
  liquidacoes[comp.liquidacao.id].docs += 
    " Documento: Nota fiscal eletrônica: $comp.comprovanteVinculo.comprovante.numero " + 
    " Data: " + comp.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy") + 
    " Credor: $comp.comprovanteVinculo.comprovante.credor.nome " + 
    " Valor Comprovante: $comp.comprovanteVinculo.comprovante.valor ";
}
imprimir "LISTA: "+liquidacoes

liquidacoes = liquidacoes.findAll{
  ((it.value.valorLiquidacao - it.value.valorRetencao - it.value.valorAnulacao) > it.value.valorPago ) &&
    (it.value.valorAnulacao != it.value.valorLiquidacao) &&
    (it.value.numeroLiquidacao != 0)
}.collect{it.value}

liquidacoes.each{
  imprimir it
  dataBase.inserirLinha(it)
}

return dataBase
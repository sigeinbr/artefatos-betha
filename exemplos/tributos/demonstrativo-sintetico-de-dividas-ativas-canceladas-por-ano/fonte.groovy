// Origem : Ticket 57544

//ESQUEMA
	esquema = [
		vlr_cancelado: Esquema.numero,
		vlr_remido: Esquema.numero,
		vlr_prescrito: Esquema.numero,
		vlr_anistia: Esquema.numero,
		total:Esquema.numero
	]

//FONTES
	fonte = Dados.dinamico.v2.novo(esquema)

// VARIÁVEIS GLOBAIS
	
	data_base = Datas.formatar(Datas.hoje(), "yyyy-MM-dd")	
	
	ano_refer = parametros.ano_refer.valor
	data_ini = ano_refer+'-01-01'
	data_fim = ano_refer+'-12-31'

	data_h_ini = ano_refer+'-01-01'+ ' 00:00:00'
	data_h_fim = ano_refer+'-12-31'+ ' 23:59:59'

	vlr_cancelado = 0.00
	vlr_remido = 0.00
	vlr_prescrito = 0.00
	vlr_remido = 0.00
	vlr_anistia = 0.00
	total_cancelado = 0.00



// ----------------------------------------------------------------------------------------------------------------------------|
// ----------------------------------------------- INÍCIO DOS CÁLCULOS --------------------------------------------------------|
// ----------------------------------------------------------------------------------------------------------------------------|

// 1 VALORES CANCELADOS
	vlr_cancelado = 0.00
	vlr_cancelado = Dados.tributos.v2.dividas.busca(criterio: "situacao = 'CANCELADA' and dataCancelamento >= '$data_ini' and dataCancelamento <= '$data_fim'").sum{it.valorTributoInscrito}?:0 
	total_cancelado += vlr_cancelado

// 2. VALORES PRESCRITOS
	vlr_prescrito = 0.00
	vlr_prescrito = Dados.tributos.v2.dividas.busca(criterio: "situacao = 'PRESCRITA' and dataPrescricao >= '$data_ini' and dataPrescricao <= '$data_fim'").sum{it.valorTributoInscrito}?:0 
	total_cancelado += vlr_prescrito

// 3. VALORES REMIDOS
	listaDividas = Dados.tributos.v2.dividas.busca(criterio: "situacao = 'REMIDA'").collect{it.id}
	fonteMovimentacoes = Dados.tributos.v2.dividas.movimentacoes;

	vlr_remido = 0.00

	percorrer(listaDividas){w_div->

		fonteMovimentacoes = Dados.tributos.v2.dividas.movimentacoes;
		filtroMovimentacoes = "tipoMovimentacao = 'REMISSAO' and idDivida = $w_div and dhMovimentacao >= '$data_h_ini' and dhMovimentacao <= '$data_h_fim' and situacaoAtual = 'REMIDA'"
		dadosMovimentacoes = fonteMovimentacoes.busca(criterio: filtroMovimentacoes,ordenacao: "dhMovimentacao desc").take(1)

		percorrer (dadosMovimentacoes) { itemMovimentacoes ->
      		vlr_remido+=itemMovimentacoes.vlRemissaoSaldo
      		total_cancelado += vlr_remido
		}
	}

	imprimir vlr_remido

// 4. VALORES ANISTIADOS
	listaDividas = Dados.tributos.v2.dividas.busca(criterio: "situacao = 'REMIDA'").collect{it.id}
	fonteMovimentacoes = Dados.tributos.v2.dividas.movimentacoes;

	vlr_anistia = 0.00

	percorrer(listaDividas){w_divida->

		fonteMovimentacoes = Dados.tributos.v2.dividas.movimentacoes;
		filtroMovimentacoes = "tipoMovimentacao = 'ANISTIA' and idDivida = $w_divida and dhMovimentacao >= '$data_h_ini' and dhMovimentacao <= '$data_h_fim' and situacaoAtual = 'ISENTA'"
		dadosMovimentacoes = fonteMovimentacoes.busca(criterio: filtroMovimentacoes,ordenacao: "dhMovimentacao desc").take(1)

		percorrer (dadosMovimentacoes) { itemMovimentacoes ->
      		vlr_anistia+=itemMovimentacoes.vlRemissaoSaldo
      		total_cancelado += vlr_anistia
		}
	}

// ----------------------------------------------------------------------------------------------------------------------------|
// ------------------------------------------------------   FINAL -------------------------------------------------------------|
// ----------------------------------------------------------------------------------------------------------------------------|

lista = []

  	lista = [
      			vlr_cancelado: vlr_cancelado?:0.00,
				vlr_remido: vlr_remido?:0.00,
				vlr_prescrito: vlr_prescrito?:0.00,
				vlr_anistia: vlr_anistia?:0.00,
				total:total_cancelado?:0.00,
  		 ]
  
	fonte.inserirLinha(lista)
  	


retornar fonte





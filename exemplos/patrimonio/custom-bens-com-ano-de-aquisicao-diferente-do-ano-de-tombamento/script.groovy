fonteMovimentos = Dados.patrimonio.v1.bens.movimentos;
criterioMov = "bem.entidade.id = 198 and origem = 'AQUISICAO'"
dadosMovimentos = fonteMovimentos.busca(campos: "id, origem, vlMovimento, bem(numeroPlaca,dataAquisicao),dhMovimento",criterio:criterioMov)
dadosMovimentos = dadosMovimentos
					.collect{it}
					.findAll{it.bem.dataAquisicao.ano != it.dhMovimento.ano}

percorrer (dadosMovimentos) { im ->
	imprimir "$im.bem.numeroPlaca -- $im.dhMovimento -- $im.bem.dataAquisicao"
}
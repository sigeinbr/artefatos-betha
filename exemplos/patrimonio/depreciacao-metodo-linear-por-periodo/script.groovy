//Baseado no script Depreciação - Método Linear - Único
//Verifica a data da última depreciação do bem e calcula a partir dela, lançando na competência escolhida na tela de cadastro da depreciação

idDepreciacao = parametros.idDepreciacao.valor;
idScript = parametros.idScript.valor;
depreciacaoBensDados = Dados.patrimonio.v1.depreciacaoBens;
filtro = "depreciacao.id = " + idDepreciacao + " and bemValores.metodoDepreciacao.idScript = " + idScript;
fields = "vlDepreciado, bem.bemValores.vlDepreciavel, bem.bemValores.taxaDepreciacaoAnual, bem.bemValores.vlLiquidoContabil, depreciacao.dhDepreciacao, bem.bemValores.dtInicioDepreciacao, bem.dataUltimaDepreciacao, bem.id, bem.numeroPlaca";
depreciacaoBens = depreciacaoBensDados.busca(criterio: filtro, campos: fields);
depreciacaoBensToSave = [];
contador = 0;

percorrer(depreciacaoBens){
	contador = contador + 1;
  	percDepreciacaoMensal = (item.bem.bemValores.taxaDepreciacaoAnual / 12) / 100;
  	valorDepreciado = Numeros.trunca(item.bem.bemValores.vlDepreciavel * percDepreciacaoMensal, 2);
  
  	dataInicio = null;
  
  	se(item.bem.dataUltimaDepreciacao && item.bem.dataUltimaDepreciacao.ano != 1800){
      	dataInicio = item.bem.dataUltimaDepreciacao + 1.dia;
    }senao{
      	dataInicio = item.bem.bemValores.dtInicioDepreciacao
    }
  
  	qtdMesesParaDepreciar = (Datas.diferencaMeses(dataInicio, item.depreciacao.dhDepreciacao)) + 1;

  	valorDepreciado = valorDepreciado * qtdMesesParaDepreciar

  
 se(valorDepreciado == 0.00){
      valorDepreciado = 0.01;
    }

	depreciacaoBem =[
		id: item.id,
		vlDepreciado: valorDepreciado
	]
	depreciacaoBensToSave << depreciacaoBem;

	se(contador == 100){
		depreciacaoBensDados.atualizarDepreciacao(conteudo: depreciacaoBensToSave);
		contador = 0;
		depreciacaoBensToSave = [];
	}
}

se(depreciacaoBensToSave != []){
  	depreciacaoBensDados.atualizarDepreciacao(conteudo: depreciacaoBensToSave);
}
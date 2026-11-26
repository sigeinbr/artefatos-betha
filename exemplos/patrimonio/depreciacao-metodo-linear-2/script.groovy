/* Parâmetros:
Nome: idDepreciacao 
Descrição: idDepreciacao
Tipo do dado: inteiro
Obrigatório: Sim

Nome: idScript
Descrição: idScript
Tipo do dado: caracter
Obrigatório: Sim
*/

idDepreciacao = parametros.idDepreciacao.valor;
idScript = parametros.idScript.valor;
depreciacaoBensDados = Dados.patrimonio.v1.depreciacaoBens;
filtro = "depreciacao.id = " + idDepreciacao + " and bemValores.metodoDepreciacao.idScript = '${idScript}'";
fields = "vlDepreciado, bem.bemValores.vlDepreciavel, bem.bemValores.taxaDepreciacaoAnual, bem.bemValores.vlLiquidoContabil";
depreciacaoBens = depreciacaoBensDados.busca(criterio: filtro, campos: fields);
depreciacaoBensToSave = [];
contador = 0;

percorrer(depreciacaoBens){
	contador = contador + 1;
  	
  	percDepreciar =  item.bem.bemValores.taxaDepreciacaoAnual / 100;
  
  	valorDepreciado = Numeros.trunca((item.bem.bemValores.vlDepreciavel * percDepreciar) / 12, 2);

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
fonteItens = Dados.compras.v1.cotacoes.itens;

filtroItens = "cotacao.numero = 1 and cotacao.parametroExercicio.exercicio = 2025"

dadosItens = fonteItens.busca(criterio: filtroItens,campos: "mediaSaneada, desvioPadrao, mediaAritmetica, coeficienteVariacao, limiteInferior, limiteSuperior, numeroItem")

percorrer (dadosItens) { itemItens ->
imprimir itemItens
}
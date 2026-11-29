//Daniel, 07/04/2026, script para identificar os eventos que estão em status INCONSISTENTE, bandeira vermelha na tela Configurando-Escrituração-Eventos contábeis

fonteEventoContabil = Dados.contabilidade.v1.eventoContabil;

p_exercicio = parametros.p_exercicio.valor
p_entidade = contextoExecucao.idEntidade
filtroEventoContabil = "entidade.id = $p_entidade and exercicio.ano = $p_exercicio"

dadosEventoContabil = fonteEventoContabil.lista(criterio: filtroEventoContabil,campos: "status, id, numero, titulo, documento")

//aqui eu quero reduzir o resultado, objetivo é trazer somente status = INVALIDO
//opção de comparação de conteúdo de um campo que não está disponível nos filtros da fonte de dados, lido como string
//dadosEventoContabil = dadosEventoContabil.findAll{it.status.key == "INVALIDO"}
//opção de comparação de conteúdo de um campo que não está disponível nos filtros da fonte de dados, lido como objeto
dadosEventoContabil = dadosEventoContabil.findAll{it.$status.key == "INVALIDO"}
percorrer (dadosEventoContabil) { itemEventoContabil ->
imprimir itemEventoContabil
}
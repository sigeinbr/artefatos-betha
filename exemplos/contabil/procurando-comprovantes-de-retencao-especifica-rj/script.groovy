p_entidade = parametros.p_entidade.selecionado.valor
p_retencao = parametros.p_retencao.selecionado.valor

fonteC = Dados.contabilidade.v1.retencoes.comprovantes;
camposC = "comprovante(numero, data), entidade.nome, retencao.descricao"
criterioC = "retencao.id = $p_retencao"
criterioC += (p_entidade ? " and entidade.id = $p_entidade" : "")
dadosC = fonteC.busca(campos:camposC, criterio:criterioC)

percorrer (dadosC) { ic ->
  imprimir "$ic.comprovante.numero -- ${ic.comprovante.data.formatar('dd/MM/yyyy')}"
}
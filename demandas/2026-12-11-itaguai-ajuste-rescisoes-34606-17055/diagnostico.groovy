// Diagnóstico só de leitura (v3): matrículas e afastamentos do ticket 71080
fonteMatriculas = Dados.pessoal.v2.matriculas
fonteAfastamentos = Dados.pessoal.v2.afastamentos
linhas = []
idsMatricula = []
[["num numerico", "codigoMatricula.numero = 34606"], ["num texto", "codigoMatricula.numero = '34606'"], ["num17055", "codigoMatricula.numero = 17055"]].each { t ->
  try {
    lista = fonteMatriculas.busca(campos: "id, codigoMatricula(numero, contrato), situacao, tipo", criterio: t[1])
    linhas << "[matriculas " + t[0] + "] OK " + lista.size()
    lista.take(10).each { m -> linhas << "   " + m; idsMatricula << m.id }
  } catch (Exception e) {
    linhas << "[matriculas " + t[0] + "] ERRO " + e.message
  }
}
idsMatricula = idsMatricula.unique()
(idsMatricula + [49716703]).unique().each { idm ->
  try {
    lista = fonteAfastamentos.busca(campos: "id, inicioAfastamento, fimAfastamento, retornoTrabalho, decorrente, tipoAfastamento(descricao)", criterio: "matricula.id = " + idm)
    linhas << "[afastamentos matricula.id=" + idm + "] OK " + lista.size()
    lista.take(20).each { a -> linhas << "   " + a }
  } catch (Exception e) {
    linhas << "[afastamentos matricula.id=" + idm + "] ERRO " + e.message
  }
}
imprimir linhas.join("\n")
suspender("debug:\n" + linhas.join("\n"))

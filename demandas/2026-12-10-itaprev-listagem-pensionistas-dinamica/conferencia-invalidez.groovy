// [AGENTE] Conferência - Folha (só leitura): deficiências dos pensionistas, por grau e tipo
fonteMatriculas = Dados.pessoal.v2.matriculas

dados = fonteMatriculas.busca(
  criterio: "tipo = 'PENSIONISTA' and situacao = 'PENSIONISTA'",
  campos: "id, pessoa(deficiencias(tipo, grau))"
)

mot = [:]
dados.each { m ->
  m.pessoa?.deficiencias?.each { d ->
    def n = (d.grau?.toString() ?: "sem grau") + "/" + (d.$tipo?.descricao ?: ("raw:" + d.tipo))
    mot[n] = (mot[n] ?: 0) + 1
  }
}

suspender("CONFERENCIA total=${dados.size()} deficiencias=${mot}")

// [AGENTE] Conferência - Folha (só leitura): conta pensionistas por outro caminho (matriculas.busca, sem histórico)
fonteMatriculas = Dados.pessoal.v2.matriculas

dados = fonteMatriculas.busca(
  criterio: "tipo = 'PENSIONISTA' and situacao = 'PENSIONISTA'",
  campos: "id, pensionista(matriculaOrigemId, duracaoBeneficio, responsavel(id), camposAdicionais(padrao(cota_rateio)))"
)

total = dados.size()
comResponsavel = dados.count { it.pensionista?.responsavel?.id }
comInstituidor = dados.count { it.pensionista?.matriculaOrigemId }
comCota = dados.count { (it.pensionista?.camposAdicionais?.padrao?.cota_rateio ?: "").toString().trim() != "" }
vitalicia = dados.count { it.pensionista?.duracaoBeneficio?.toString() == 'VITALICIA' }
temporaria = dados.count { it.pensionista?.duracaoBeneficio?.toString() == 'TEMPORARIA' }

suspender("CONFERENCIA registros=${total} comResponsavel=${comResponsavel} comInstituidor=${comInstituidor} comCota=${comCota} vitalicia=${vitalicia} temporaria=${temporaria}")

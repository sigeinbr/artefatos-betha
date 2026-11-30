// [AGENTE] Conferência - patrimonio  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-30-brejetuba-exportacao-bens-csv-importacao
// Rota independente do script: busca TODOS os bens, sem critério, e conta/soma no código por entidade e situação.
r = { v -> Numeros.arredonda(v ?: 0, 2) }
fora = ['BAIXADO', 'EM_EDICAO', 'AGUARDANDO_TOMBAMENTO']
porSit = [:]
qtd = 0
total = 0
semPlaca = 0
Dados.patrimonio.v1.bens.busca(campos: "situacaoBem, numeroPlaca, entidade(nome), bemValores(vlAquisicao)").each { b ->
  chave = "${b.entidade?.nome}|${b.situacaoBem}"
  porSit[chave] = (porSit[chave] ?: 0) + 1
  se (b.entidade?.nome == 'PREFEITURA MUNICIPAL DE BREJETUBA' && !(b.situacaoBem.toString() in fora)) {
    qtd++
    total = total + (b.bemValores?.vlAquisicao ?: 0)
    se (!(b.numeroPlaca ?: falso)) { semPlaca++ }
  }
}
suspender("CONFERENCIA prefeitura_ativos=${qtd} total=${r(total)} semPlaca=${semPlaca} || " + porSit.collect { k, v -> "${k}=${v}" }.join(" ; "))
// 2026-11-30

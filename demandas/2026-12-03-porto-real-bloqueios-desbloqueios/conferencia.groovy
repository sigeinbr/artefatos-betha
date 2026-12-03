// [AGENTE] Conferência - contabil  (reescrito a cada demanda; só leitura)
// Demanda 2026-12-03-porto-real-bloqueios-desbloqueios: soma direta dos temas, sem chave bloqueio|recurso
// Rodada 2: data final 30/06/2026 e natureza começando com 339039, filtrados em memória
ano = 2026
dataFinal = "2026-06-30"
prefixo = "339039"
n = 0
tBloq = 0
ids = [:]
percorrer (Dados.contabilidade.v1.recursos.bloqueios.busca(
    campos: "recursoVinculo(valor), bloqueio(id, data, despesa(natureza(numero)))",
    criterio: "bloqueio.exercicio.ano = ${ano} and bloqueio.estadoCadastro.prontoOuEmConversao = true")) { b ->
  nat = "${b.bloqueio.despesa?.natureza?.numero}".expressao(~/[^0-9]/).substituirPor("")
  se (b.bloqueio.data.formatar("yyyy-MM-dd") <= dataFinal && nat.startsWith(prefixo)) {
    n = n + 1
    tBloq = tBloq + (b.recursoVinculo.valor ?: 0)
    ids[b.bloqueio.id] = true
  }
}
tDesb = 0
nDesb = 0
percorrer (Dados.contabilidade.v1.recursos.desbloqueios.busca(
    campos: "recursoVinculo(valor), desbloqueio(data, bloqueio(id))",
    criterio: "desbloqueio.bloqueio.exercicio.ano = ${ano} and desbloqueio.estadoCadastro.prontoOuEmConversao = true")) { d ->
  se (ids.containsKey(d.desbloqueio.bloqueio.id) && d.desbloqueio.data.formatar("yyyy-MM-dd") <= dataFinal) {
    nDesb = nDesb + 1
    tDesb = tDesb + (d.recursoVinculo.valor ?: 0)
  }
}
suspender("CONFERENCIA linhas=${n} bloqueios=${ids.size()} bloqueado=${Numeros.arredonda(tBloq, 2)} desbloqueios=${nDesb} desbloqueado=${Numeros.arredonda(tDesb, 2)} saldo=${Numeros.arredonda(tBloq - tDesb, 2)}")
// 2026-12-03

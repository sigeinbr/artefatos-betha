// [AGENTE] Conferência - contabil  (reescrito a cada demanda; só leitura)
// Demanda 2026-12-03-porto-real-bloqueios-desbloqueios: soma direta dos temas, sem chave bloqueio|recurso
// Rodada 3: escolhe as 2 despesas com mais linhas e o recurso mais comum nelas; filtra em memória
ano = 2026
porDesp = [:]
todos = []
percorrer (Dados.contabilidade.v1.recursos.bloqueios.busca(
    campos: "recursoVinculo(valor, recurso(numero)), bloqueio(id, despesa(numero))",
    criterio: "bloqueio.exercicio.ano = ${ano} and bloqueio.estadoCadastro.prontoOuEmConversao = true")) { b ->
  dn = "${b.bloqueio.despesa?.numero}".toString()
  porDesp[dn] = (porDesp[dn] ?: 0) + 1
  todos << [id: b.bloqueio.id, desp: dn, rec: "${b.recursoVinculo.recurso?.numero}".toString(), valor: b.recursoVinculo.valor ?: 0]
}
desps = porDesp.keySet().toList().sort{ -porDesp[it] }.take(2)
porRec = [:]
percorrer (todos.findAll{ desps.contains(it.desp) }) { l -> porRec[l.rec] = (porRec[l.rec] ?: 0) + 1 }
rec = porRec.keySet().toList().sort{ -porRec[it] }[0]

n = 0
tBloq = 0
ids = [:]
percorrer (todos.findAll{ desps.contains(it.desp) && it.rec == rec }) { l ->
  n = n + 1
  tBloq = tBloq + l.valor
  ids[l.id] = true
}
tDesb = 0
nDesb = 0
percorrer (Dados.contabilidade.v1.recursos.desbloqueios.busca(
    campos: "recursoVinculo(valor, recurso(numero)), desbloqueio(bloqueio(id))",
    criterio: "desbloqueio.bloqueio.exercicio.ano = ${ano} and desbloqueio.estadoCadastro.prontoOuEmConversao = true")) { d ->
  se (ids.containsKey(d.desbloqueio.bloqueio.id) && "${d.recursoVinculo.recurso?.numero}".toString() == rec) {
    nDesb = nDesb + 1
    tDesb = tDesb + (d.recursoVinculo.valor ?: 0)
  }
}
suspender("CONFERENCIA despesas=${desps.join(',')} recurso=${rec} linhas=${n} bloqueios=${ids.size()} bloqueado=${Numeros.arredonda(tBloq, 2)} desbloqueios=${nDesb} desbloqueado=${Numeros.arredonda(tDesb, 2)} saldo=${Numeros.arredonda(tBloq - tDesb, 2)}")
// 2026-12-03

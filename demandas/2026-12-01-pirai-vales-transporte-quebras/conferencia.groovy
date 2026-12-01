// [AGENTE] Conferência - rh
// Demanda 2026-12-01 vales-transporte por empresa: soma direto do tema, sem esquema nem agrupamento.
alvo = "2026-11"
linhas = 0
passes = 0
valor = 0
matriculas = [:]
porEmpresa = [:]

percorrer(Dados.rh.v1.despesasValeTransporte.busca(campos: "quantidadePasses, valorServidor, valorEntidade, linhaTrajeto(rota(empresa(id))), valeTransporteDespesa(competencia, matricula(id))")) { d ->
  se(d.valeTransporteDespesa.competencia.toString() == alvo){
    linhas++
    passes += (d.quantidadePasses ?: 0)
    v = (d.valorServidor ?: 0) + (d.valorEntidade ?: 0)
    valor += v
    matriculas[d.valeTransporteDespesa.matricula.id] = true
    chave = (d.linhaTrajeto?.rota?.empresa?.id ?: 0).toString()
    porEmpresa[chave] = (porEmpresa[chave] ?: 0) + v
  }
}

suspender("CONFERENCIA competencia=${alvo} linhas=${linhas} servidores=${matriculas.size()} passes=${passes} total=${valor} empresas=${porEmpresa.size()} porEmpresa=${porEmpresa}")
// 2026-12-01
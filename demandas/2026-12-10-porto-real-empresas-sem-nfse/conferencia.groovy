// [AGENTE] Conferência - e-Nota
// Demanda 2026-12-10-porto-real-empresas-sem-nfse: refaz a contagem por outro caminho.
// - econômicos: situação filtrada no critério (servidor), não no código
// - notas: uma busca por dia do período, em vez de uma busca só
// - amostra: para 20 CNPJs da lista, procura nota do prestador no período (esperado: nenhuma)
// Só leitura. Saída por suspender, só com contagens.

dataInicial = parametros.dataInicial?.valor
dataFinal = parametros.dataFinal?.valor
fimTexto = dataFinal.format('yyyy-MM-dd')

soDoc = { t ->
  d = "${t ?: ''}".replaceAll('[^0-9A-Za-z]', '').toUpperCase()
  retornar d
}
dtTxt = { d ->
  x = d ? d.format('yyyy-MM-dd') : ''
  retornar x
}

// Notas dia a dia
emitiram = [:]
notas = 0
dia = dataInicial
percorrer(enquanto: { dia.format('yyyyMMdd') <= dataFinal.format('yyyyMMdd') }) {
  d1 = dia.format('yyyy-MM-dd')
  d2 = Datas.adicionaDias(dia, 1).format('yyyy-MM-dd')
  Dados.notaEletronicaParc.v1.notasFiscais.busca(criterio: "dhEmissao >= ${d1} and dhEmissao < ${d2}", campos: "homolog, situacao, dadosPrestador(inscricao)").each { n ->
    s = n.situacao == nulo ? '' : "${n.situacao}"
    se ("${n.homolog}" != 'true' && s != 'RASCUNHO' && s != 'EMISSAO_REJEITADA_PELO_AMBIENTE_NACIONAL') {
      notas++
      emitiram[soDoc(n.dadosPrestador?.inscricao)] = true
    }
  }
  dia = Datas.adicionaDias(dia, 1)
}

// Econômicos ativos: situação ativa pelo critério + encerrados depois da data final
ativos = [:]
campos = "situacao, dtSituacao, dhInicioAtividade, contribuinte(cpfCnpj, tipoPessoa)"
guarda = { e ->
  doc = soDoc(e.contribuinte?.cpfCnpj)
  ini = dtTxt(e.dhInicioAtividade)
  se (e.contribuinte?.tipoPessoa?.valor == 'JURIDICA' && doc.length() == 14 && (!ini || ini <= fimTexto)) {
    ativos[doc] = true
  }
}
nAtivosCrit = 0
Dados.tributos.v2.economicos.busca(criterio: "situacao in ('ATIVADO', 'INICIO', 'REINICIO', 'PROVISORIO', 'REGULAR', 'IRREGULAR')", campos: campos).each { e ->
  nAtivosCrit++
  guarda(e)
}
nEncerradosDepois = 0
Dados.tributos.v2.economicos.busca(criterio: "situacao in ('BAIXADO', 'SUSPENSO', 'CANCELADO')", campos: campos).each { e ->
  se (dtTxt(e.dtSituacao) > fimTexto) {
    nEncerradosDepois++
    guarda(e)
  }
}

semNota = ativos.keySet().findAll { !emitiram[it] }.sort()
comNota = ativos.keySet().findAll { emitiram[it] }

// Amostra: 20 CNPJs da lista, nota do prestador no período por critério (aceita CNPJ com ou sem máscara).
// Confere o CNPJ da nota achada: se o filtro por prestador não for aplicado pela fonte, o controle sai 0.
mascara = { c -> c.length() == 14 ? "${c.substring(0,2)}.${c.substring(2,5)}.${c.substring(5,8)}/${c.substring(8,12)}-${c.substring(12)}" : c }
amostraComNota = 0
amostra = semNota.take(20)
amostra.each { c ->
  achou = Dados.notaEletronicaParc.v1.notasFiscais.busca(criterio: "dadosPrestador.inscricao in ('${c}', '${mascara(c)}') and dhEmissao >= ${dataInicial.format('yyyy-MM-dd')} and dhEmissao < ${Datas.adicionaDias(dataFinal, 1).format('yyyy-MM-dd')}", campos: "id, dadosPrestador(inscricao)", primeiro: true)
  se (achou && soDoc(achou.dadosPrestador?.inscricao) == c) { amostraComNota++ }
}
// Controle da amostra: 5 CNPJs que emitiram devem ser achados pela mesma busca
controleAchados = 0
comNota.take(5).each { c ->
  achou = Dados.notaEletronicaParc.v1.notasFiscais.busca(criterio: "dadosPrestador.inscricao in ('${c}', '${mascara(c)}') and dhEmissao >= ${dataInicial.format('yyyy-MM-dd')} and dhEmissao < ${Datas.adicionaDias(dataFinal, 1).format('yyyy-MM-dd')}", campos: "id, dadosPrestador(inscricao)", primeiro: true)
  se (achou && soDoc(achou.dadosPrestador?.inscricao) == c) { controleAchados++ }
}

suspender "CONFERENCIA notas -> ${notas} | cnpjsEmitiram -> ${emitiram.size()} | economicosAtivosCriterio -> ${nAtivosCrit} | encerradosDepoisDaDataFinal -> ${nEncerradosDepois} | cnpjsPJAtivos -> ${ativos.size()} | ativosComNota -> ${comNota.size()} | semNota -> ${semNota.size()} | amostra20ComNota -> ${amostraComNota} | controle5Achados -> ${controleAchados}"
// 2026-12-10 
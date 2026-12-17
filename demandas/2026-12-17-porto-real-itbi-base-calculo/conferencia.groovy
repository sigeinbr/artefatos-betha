// Consulta independente de ITBI: so contagens e totais
ano = 2026
n = 0; somaV = 0; somaF = 0; somaO = 0; somaB = 0; somaD = 0; somaI = 0
difDecl = 0; difItbi = 0; comFin = 0; finSemVista = 0
porImovel = [:]
amostra = ""
Dados.tributos.v2.transferenciasImoveis.compra.busca(criterio: "transferenciaImovel.anoCadastro = ${ano}").each { c ->
  n = n + 1
  i = c.dadosVenda.item
  v = c.vlVendaAVista ?: 0; f = c.vlFinanciado ?: 0; o = c.vlOutros ?: 0; b = c.vlBenfeitorias ?: 0; d = c.vlDeclarado ?: 0; t = c.vlItbi ?: 0
  somaV = somaV + v; somaF = somaF + f; somaO = somaO + o; somaB = somaB + b; somaD = somaD + d; somaI = somaI + t
  s = v + f + o + b
  se (s != d) { difDecl = difDecl + 1 }
  calc = (v * (i.aliquotaVista ?: 0) + f * (i.aliquotaFinanciado ?: 0) + o * (i.aliquotaOutros ?: 0) + b * (i.aliquotaBenfeitoria ?: 0)) / 100
  dif = calc - t
  se (dif > 0.05 || dif < -0.05) { difItbi = difItbi + 1 }
  se (f > 0) { comFin = comFin + 1
    se (v == 0) { finSemVista = finSemVista + 1 } }
  k = i.id.toString()
  porImovel[k] = (porImovel[k] ?: 0) + 1
  se (n <= 3 || (f > 0 && comFin <= 3)) {
    amostra = amostra + " #" + [v, f, o, b, d, i.vlVenalUnidade, i.vlVendaTerreno, i.vlVendaConstrucao, i.aliquotaVista, i.aliquotaFinanciado, i.aliquotaOutros, i.aliquotaBenfeitoria, t, c.percVendido].join("/")
  }
}
multi = 0
porImovel.each { k, q -> se (q > 1) { multi = multi + 1 } }
sem = 0; tr = 0
Dados.tributos.v2.transferenciasImoveis.busca(criterio: "anoCadastro = ${ano}", campos: "id, dataTransferencia").each { x ->
  tr = tr + 1
  se (!x.dataTransferencia || Datas.ano(x.dataTransferencia) == 1800) { sem = sem + 1 }
}
suspender("CONFERENCIA ano=${ano} itbis=${tr} semData=${sem} compras=${n} itens=${porImovel.size()} multi=${multi} vista=${somaV} financ=${somaF} outros=${somaO} benf=${somaB} decl=${somaD} itbi=${somaI} difDeclarado=${difDecl} difItbi=${difItbi} comFin=${comFin} finSemVista=${finSemVista} AMOSTRA ${amostra}")

// DIAGNOSTICO 4 SOMENTE LEITURA (ticket 67984): so busca; nao grava nada.
saida = []
matId = 0
try {
  ms = Dados.pessoal.v2.matriculas.busca(campos: "id, situacao, rescisao(id, data, motivoRescisao(id))", criterio: "codigoMatricula.numero = '39232'") ?: []
  saida << "MAT n=${ms.size()}"
  ms.each { m -> saida << "mat.id=${m.id} sit=${m.situacao} resc.id=${m.rescisao?.id} resc.data=${m.rescisao?.data} motivo.id=${m.rescisao?.motivoRescisao?.id}"; matId = m.id }
} catch (Exception e) { saida << "ERRO mat: ${e.message}".take(160) }

try {
  rems = Dados.folha.v2.remuneracoes.busca(campos: "id, competencia, subTipoProcessamento", criterio: "matricula.id = ${matId} and tipoProcessamento = 'RESCISAO'") ?: []
  saida << "REM por matricula.id n=${rems.size()}"
  rems.each { r -> saida << "rem.id=${r.id} comp=${r.competencia} sub=${r.subTipoProcessamento}" }
} catch (Exception e) { saida << "ERRO rem: ${e.message}".take(160) }

try {
  c = Dados.folha.v2.calculoFolha.buscaCalculoRescisao(campos: "id, dataDesligamentoRetroativo, motivoRescisao(id)", criterio: "id = 354537069") ?: []
  c.each { x -> saida << "calc.id=${x.id} retro=${x.dataDesligamentoRetroativo} motivo.id=${x.motivoRescisao?.id}" }
} catch (Exception e) { saida << "ERRO calc: ${e.message}".take(160) }

suspender("DIAG4 " + saida.join(" | "))
// 2026-12-15

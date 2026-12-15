// DIAGNOSTICO 3 SOMENTE LEITURA (ticket 67984): so busca; nao grava nada.
saida = []
matId = null
try {
  ms = Dados.pessoal.v2.matriculas.busca(campos: "id, situacao, rescisao(id, data, motivoRescisao(id, descricao))", criterio: "codigoMatricula.numero = '39232'") ?: []
  saida << "MAT n=${ms.size()}"
  ms.each { m -> saida << "mat.id=${m.id} sit=${m.situacao} resc.id=${m.rescisao?.id} resc.data=${m.rescisao?.data} motivo=${m.rescisao?.motivoRescisao?.id}-${m.rescisao?.motivoRescisao?.descricao}"; matId = m.id }
} catch (Exception e) { saida << "ERRO mat: ${e.message}".take(160) }

try {
  rems = Dados.folha.v2.remuneracoes.busca(campos: "id, competencia, subTipoProcessamento", criterio: "matricula.id = ${matId} and tipoProcessamento = 'RESCISAO'") ?: []
  saida << "REM por matricula.id n=${rems.size()}"
  rems.each { r -> saida << "rem.id=${r.id} comp=${r.competencia} sub=${r.subTipoProcessamento}" }
} catch (Exception e) { saida << "ERRO rem: ${e.message}".take(160) }

try {
  c = Dados.folha.v2.calculoFolha.buscaCalculoRescisao(campos: "id, dataDesligamentoRetroativo", criterio: "motivoRescisao.descricao = 'Aposentadoria por Invalidez'") ?: []
  comR = c.findAll { it.dataDesligamentoRetroativo && it.dataDesligamentoRetroativo.formatar("yyyy").toInteger() > 1900 }
  saida << "CALC motivo=Aposentadoria por Invalidez total=${c.size()} comRetro=${comR.size()}"
} catch (Exception e) { saida << "ERRO motivo: ${e.message}".take(160) }

suspender("DIAG3 " + saida.join(" | "))
// 2026-12-15

// DIAGNOSTICO 2 SOMENTE LEITURA (ticket 67984): so busca; nao grava nada.
saida = []
try {
  rems = Dados.folha.v2.remuneracoes.busca(
    campos: "id, competencia, subTipoProcessamento, matricula(id), parametrosCalculoRescisao(dataDesligamento)",
    criterio: "matricula.codigoMatricula.numero = '39232' and tipoProcessamento = 'RESCISAO'") ?: []
  saida << "REM(matricula.codigoMatricula.numero) n=${rems.size()}"
  rems.each { r -> saida << "rem.id=${r.id} comp=${r.competencia} mat.id=${r.matricula?.id} deslig=${r.parametrosCalculoRescisao?.dataDesligamento}" }
} catch (Exception e) { saida << "ERRO rem: ${e.message}".take(160) }

try {
  todos = Dados.folha.v2.calculoFolha.buscaCalculoRescisao(campos: "id, dataRescisao, dataDesligamentoRetroativo") ?: []
  comRetro = todos.findAll { it.dataDesligamentoRetroativo && it.dataDesligamentoRetroativo.formatar("yyyy").toInteger() > 1900 }
  saida << "CALCULOS total=${todos.size()} comRetro=${comRetro.size()}"
  mesmaData = comRetro.findAll { it.dataRescisao && it.dataRescisao.formatar("yyyy-MM-dd") == '2026-04-01' }
  saida << "retro com dataRescisao=2026-04-01: ${mesmaData.size()}"
} catch (Exception e) { saida << "ERRO todos: ${e.message}".take(160) }

try {
  r3 = Dados.folha.v2.remuneracoes.busca(campos: "id, codigoMatricula(numero)", criterio: "calculoId in (354537069, 1) and tipoProcessamento = 'RESCISAO'") ?: []
  saida << "REM calculoId in: n=${r3.size()}"
} catch (Exception e) { saida << "ERRO in: ${e.message}".take(160) }

suspender("DIAG2 " + saida.join(" | "))
// 2026-12-15

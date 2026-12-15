// DIAGNOSTICO SOMENTE LEITURA (ticket 67984): so busca; nao grava nada.
// Descobre como ligar a rescisao (calculo) a matricula 39232 e se buscaCalculoRescisao devolve dataDesligamentoRetroativo.
saida = []
try {
  rems = Dados.folha.v2.remuneracoes.busca(
    campos: "id, competencia, tipoProcessamento, subTipoProcessamento, matricula(id), parametrosCalculoRescisao(dataDesligamento)",
    criterio: "codigoMatricula.numero = '39232' and tipoProcessamento = 'RESCISAO'") ?: []
  saida << "REM n=${rems.size()}"
  rems.each { r -> saida << "rem.id=${r.id} comp=${r.competencia} sub=${r.subTipoProcessamento} mat.id=${r.matricula?.id} deslig=${r.parametrosCalculoRescisao?.dataDesligamento}" }
} catch (Exception e) { saida << "ERRO rem: ${e.message}".take(200) }

try {
  c = Dados.folha.v2.calculoFolha.buscaCalculoRescisao(campos: "id, dataRescisao, dataPagamento, dataDesligamentoRetroativo", criterio: "id = 354537069") ?: []
  saida << "CALC id=354537069 n=${c.size()}"
  c.each { x -> saida << "calc.id=${x.id} resc=${x.dataRescisao} pag=${x.dataPagamento} retro=${x.dataDesligamentoRetroativo}" }
} catch (Exception e) { saida << "ERRO calc: ${e.message}".take(200) }

try {
  r2 = Dados.folha.v2.remuneracoes.busca(campos: "id, tipoProcessamento, codigoMatricula(numero)", criterio: "calculoId = 354537069") ?: []
  saida << "REM por calculoId n=${r2.size()}"
  r2.each { x -> saida << "rem.id=${x.id} tp=${x.tipoProcessamento} mat=${x.codigoMatricula?.numero}" }
} catch (Exception e) { saida << "ERRO calculoId: ${e.message}".take(200) }

suspender("DIAG " + saida.join(" | "))

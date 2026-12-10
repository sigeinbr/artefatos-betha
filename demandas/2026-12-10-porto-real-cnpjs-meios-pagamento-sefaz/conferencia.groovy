// [AGENTE] Conferência: CNPJs de econômicos com início de atividade a partir de 01/01/2022 (só leitura)
// Caminho independente: busca todos os econômicos sem critério e filtra a data no código.
corte = '2022-01-01'
total = 0
semData = 0
aPartir = 0
porTipo = [:]
porSituacao = [:]
cnpjs = []
cnpjsCurtos = 0
cnpjsOutros = 0
Dados.tributos.v2.economicos.busca(campos: "id, codigo, situacao, dhInicioAtividade, contribuinte(tipoPessoa, cpfCnpj)").each { e ->
  total++
  dia = e.dhInicioAtividade == nulo ? '' : e.dhInicioAtividade.format('yyyy-MM-dd')
  se (dia == '') {
    semData++
  }
  se (dia != '' && dia >= corte) {
  aPartir++
  tp = "${e.contribuinte?.tipoPessoa?.valor}"
  porTipo[tp] = (porTipo[tp] ?: 0) + 1
  sit = "${e.situacao?.valor}"
  porSituacao[sit] = (porSituacao[sit] ?: 0) + 1
  se (tp == 'JURIDICA') {
    doc = "${e.contribuinte?.cpfCnpj ?: ''}"
    so = doc.replaceAll('[^0-9A-Za-z]', '')
    se (so.length() == 14) {
      cnpjs << so.toUpperCase()
    } senao {
      se (so.length() > 0 && so.length() < 14) {
        cnpjsCurtos++
        cnpjs << so.padLeft(14, '0')
      } senao {
        cnpjsOutros++
      }
    }
  }
  }
}
texto = "CONFERENCIA total -> ${total} | semDataInicio -> ${semData} | aPartirDe2022 -> ${aPartir} | porTipo: " + porTipo.collect { k, v -> "${k} -> ${v}" }.join('; ')
texto += " | porSituacao: " + porSituacao.collect { k, v -> "${k} -> ${v}" }.join('; ')
texto += " | cnpjsJuridica -> ${cnpjs.size()} | distintos -> ${cnpjs.unique().size()} | completadosComZero -> ${cnpjsCurtos} | invalidos -> ${cnpjsOutros}"
// Mesmo caminho do script (critério na busca), para comparar
viaCriterio = []
totalCriterio = 0
Dados.tributos.v2.economicos.busca(criterio: "dhInicioAtividade >= '2022-01-01T00:00:00'", campos: "id, contribuinte(tipoPessoa, cpfCnpj)").each { e ->
  totalCriterio++
  se (e.contribuinte?.tipoPessoa?.valor == 'JURIDICA') {
    so = "${e.contribuinte?.cpfCnpj ?: ''}".replaceAll('[^0-9A-Za-z]', '').toUpperCase()
    se (so.length() > 0 && so.length() < 14 && so.matches('[0-9]+')) {
      so = so.padLeft(14, '0')
    }
    se (so.length() == 14) {
      viaCriterio << so
    }
  }
}
texto += " || viaCriterio: economicos -> ${totalCriterio} | cnpjsDistintos -> ${viaCriterio.unique().size()} | iguaisAoIndependente -> ${viaCriterio.unique().sort() == cnpjs.unique().sort()}"
suspender(texto)

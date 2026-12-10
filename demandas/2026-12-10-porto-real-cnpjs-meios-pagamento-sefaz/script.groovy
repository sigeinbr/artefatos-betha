// [AGENTE] CNPJs dos econômicos para a extração de meios eletrônicos de pagamento (SEFAZ-RJ)
// Layout da SEFAZ: arquivo CSV compactado em .ZIP, um CNPJ por linha, 14 caracteres, terminado em ";".
// Só leitura: não grava nada no sistema.

dataInicial = parametros.dataInicial?.valor
se (!dataInicial) {
  suspender "Informe a data inicial do início de atividade."
}

criterio = "dhInicioAtividade >= '${dataInicial.format("yyyy-MM-dd'T'00:00:00")}'"

cnpjs = []
totalEconomicos = 0
ignoradosPessoaFisica = 0
ignoradosSemCnpj = 0

Dados.tributos.v2.economicos.busca(criterio: criterio, campos: "id, codigo, contribuinte(tipoPessoa, cpfCnpj)", ordenacao: "codigo").each { economico ->
  totalEconomicos++
  se (economico.contribuinte?.tipoPessoa?.valor != 'JURIDICA') {
    ignoradosPessoaFisica++
  } senao {
    // CNPJ só com letras e números (o CNPJ alfanumérico também tem 14 caracteres)
    cnpj = "${economico.contribuinte?.cpfCnpj ?: ''}".replaceAll('[^0-9A-Za-z]', '').toUpperCase()
    se (cnpj.length() > 0 && cnpj.length() < 14 && cnpj.matches('[0-9]+')) {
      cnpj = cnpj.padLeft(14, '0')
    }
    se (cnpj.length() == 14) {
      cnpjs << cnpj
    } senao {
      ignoradosSemCnpj++
    }
  }
}

cnpjs = cnpjs.unique()

nomeBase = "CNPJS_MEIOS_PAGAMENTO_${dataInicial.format('yyyyMMdd')}"
csv = Arquivo.novo("${nomeBase}.csv", 'txt', [encoding: 'iso-8859-1', lineSeparator: 'Windows'])
cnpjs.each { cnpj ->
  csv.escrever("${cnpj};")
  csv.novaLinha()
}

Resultado.arquivo(csv, "${nomeBase}.csv")
Resultado.nome("${nomeBase}.zip")

imprimir "Econômicos com início de atividade a partir de ${dataInicial.format('dd/MM/yyyy')}: ${totalEconomicos}"
imprimir "Ignorados por ser pessoa física: ${ignoradosPessoaFisica}"
imprimir "Ignorados sem CNPJ válido (14 caracteres): ${ignoradosSemCnpj}"
imprimir "CNPJs no arquivo (sem repetição): ${cnpjs.size()}"

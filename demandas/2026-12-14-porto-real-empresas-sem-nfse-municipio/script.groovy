// [AGENTE] Empresas sem emissão de NFS-e no período (CSV) (ajuste)
// e-Nota: empresas (cadastro econômico do Tributos, pessoa jurídica) ativas no período
// que não emitiram nenhuma NFS-e entre a data inicial e a final.
// Colunas: nome, CNPJ, município, telefone, e-mail e se é optante do Simples Nacional na data final.
// Município = do endereço do cadastro econômico (Tributos), no formato "NOME - UF".
// Só leitura: não grava nada no sistema.

dataInicial = parametros.dataInicial?.valor
dataFinal = parametros.dataFinal?.valor
filtroSimples = parametros.optanteSimples?.selecionado?.valor ?: 'TODOS'

se (!dataInicial || !dataFinal) {
  suspender "Informe a data inicial e a data final."
}
se (dataInicial.format('yyyyMMdd') > dataFinal.format('yyyyMMdd')) {
  suspender "A data inicial é maior que a data final."
}

// No critério em texto da fonte de notas, a data vai sem aspas e sem hora (com hora dá erro).
// "dhEmissao < dia seguinte à data final" pega o dia final inteiro.
ini = dataInicial.format('yyyy-MM-dd')
fimExclusivo = Datas.adicionaDias(dataFinal, 1).format('yyyy-MM-dd')
fimTexto = dataFinal.format('yyyy-MM-dd')

// Situações do econômico (Tributos) que contam como "em atividade"
SITUACOES_ATIVAS = ['ATIVADO', 'INICIO', 'REINICIO', 'PROVISORIO', 'REGULAR', 'IRREGULAR']
SITUACOES_NOTA_IGNORADAS = ['RASCUNHO', 'EMISSAO_REJEITADA_PELO_AMBIENTE_NACIONAL']

soDocumento = { t ->
  doc = "${t ?: ''}".replaceAll('[^0-9A-Za-z]', '').toUpperCase()
  retornar doc
}
municipioTexto = { m ->
  nomeMun = "${m?.nome ?: ''}".trim()
  uf = "${m?.uf ?: ''}".trim()
  txt = nomeMun && uf ? "${nomeMun} - ${uf}" : nomeMun
  retornar txt
}
textoCsv = { t ->
  txt = "${t ?: ''}".replaceAll('[;\\r\\n]+', ' ').trim()
  retornar txt
}
// As datas chegam como objeto de data: compara em texto yyyy-MM-dd
dataTexto = { d ->
  txt = d ? d.format('yyyy-MM-dd') : ''
  retornar txt
}

// 1. CNPJs que emitiram nota no período (e-Nota). Na fonte notaEletronicaParc a situação vem como texto.
emitiu = [:]
totalNotas = 0
Dados.notaEletronicaParc.v1.notasFiscais.busca(criterio: "dhEmissao >= ${ini} and dhEmissao < ${fimExclusivo}", campos: "id, homolog, situacao, dadosPrestador(inscricao)").each { nota ->
  situacaoNota = nota.situacao == nulo ? '' : "${nota.situacao}"
  homologacao = "${nota.homolog}" == 'true'
  se (!homologacao && !SITUACOES_NOTA_IGNORADAS.contains(situacaoNota)) {
    totalNotas++
    doc = soDocumento(nota.dadosPrestador?.inscricao)
    se (doc) {
      emitiu[doc] = true
    }
  }
}

// 2. Simples Nacional na data final: último movimento do Tributos com data de efeito até ela.
//    Sem movimento, vale o "optante do Simples" atual do econômico.
simplesPorCnpj = [:]
Dados.tributos.v2.movimentacoesSimples.busca(campos: "id, dtEfeito, optante, contribuinte(cpfCnpj)").each { mov ->
  efeito = dataTexto(mov.dtEfeito)
  doc = soDocumento(mov.contribuinte?.cpfCnpj)
  se (doc && efeito && efeito <= fimTexto) {
    atual = simplesPorCnpj[doc]
    se (!atual || efeito > atual.efeito || (efeito == atual.efeito && mov.id > atual.id)) {
      simplesPorCnpj[doc] = [efeito: efeito, id: mov.id, optante: mov.optante?.valor]
    }
  }
}

// 3. Econômicos pessoa jurídica ativos no período, sem nota no período (um por CNPJ)
//    Ativo no período = início de atividade até a data final e
//    situação ativa, ou situação de encerramento (baixado/suspenso/cancelado) com data depois da data final.
empresas = [:]
totalEconomicos = 0
foraPessoaFisica = 0
foraInativo = 0
foraEmitiu = 0
foraSimples = 0
Dados.tributos.v2.economicos.busca(campos: "id, codigo, situacao, dtSituacao, dhInicioAtividade, optanteSimples, municipio(nome, uf), contribuinte(nome, cpfCnpj, tipoPessoa, email, telefone)", ordenacao: "codigo").each { e ->
  totalEconomicos++
  doc = soDocumento(e.contribuinte?.cpfCnpj)
  se (e.contribuinte?.tipoPessoa?.valor != 'JURIDICA' || doc.length() != 14) {
    foraPessoaFisica++
  } senao {
    situacao = e.situacao?.valor
    inicio = dataTexto(e.dhInicioAtividade)
    dtSit = dataTexto(e.dtSituacao)
    ativo = SITUACOES_ATIVAS.contains(situacao) || (dtSit && dtSit > fimTexto)
    se (!ativo || (inicio && inicio > fimTexto)) {
      foraInativo++
    } senao {
      se (emitiu[doc]) {
        foraEmitiu++
      } senao {
        mov = simplesPorCnpj[doc]
        optante = (mov ? mov.optante : e.optanteSimples?.valor) == 'SIM' ? 'SIM' : 'NAO'
        se (filtroSimples != 'TODOS' && filtroSimples != optante) {
          foraSimples++
        } senao {
          se (!empresas[doc]) {
            empresas[doc] = [nome: e.contribuinte?.nome, cnpj: doc, municipio: textoCsv(municipioTexto(e.municipio)), optante: optante, telefone: textoCsv(e.contribuinte?.telefone), email: textoCsv(e.contribuinte?.email)]
          }
        }
      }
    }
  }
}

// 4. CSV
nomeBase = "EMPRESAS_SEM_NFSE_${dataInicial.format('yyyyMMdd')}_${dataFinal.format('yyyyMMdd')}"
csv = Arquivo.novo("${nomeBase}.csv", 'txt', [encoding: 'iso-8859-1', lineSeparator: 'Windows'])
csv.escrever('NOME;CNPJ;MUNICIPIO;TELEFONE;EMAIL;OPTANTE_SIMPLES')
csv.novaLinha()
semTelefone = 0
semEmail = 0
semMunicipio = 0
optantes = 0
empresas.values().sort { "${it.nome}" }.each { emp ->
  se (!emp.telefone) { semTelefone++ }
  se (!emp.email) { semEmail++ }
  se (!emp.municipio) { semMunicipio++ }
  se (emp.optante == 'SIM') { optantes++ }
  csv.escrever("${textoCsv(emp.nome)};${emp.cnpj};${emp.municipio};${emp.telefone};${emp.email};${emp.optante}")
  csv.novaLinha()
}

linhasResumo = [
  "Período: ${dataInicial.format('dd/MM/yyyy')} a ${dataFinal.format('dd/MM/yyyy')} | Optante do Simples: ${filtroSimples}",
  "Notas consideradas no período: ${totalNotas} (CNPJs que emitiram: ${emitiu.size()})",
  "Econômicos lidos: ${totalEconomicos}",
  "Fora por pessoa física ou sem CNPJ: ${foraPessoaFisica}",
  "Fora por não estarem ativos no período: ${foraInativo}",
  "Fora por terem emitido nota no período: ${foraEmitiu}",
  "Fora pelo filtro do Simples: ${foraSimples}",
  "Empresas no arquivo (um por CNPJ): ${empresas.size()} (optantes: ${optantes}; sem telefone: ${semTelefone}; sem e-mail: ${semEmail}; sem município: ${semMunicipio})",
  "CNPJs com movimento do Simples até a data final: ${simplesPorCnpj.size()}"
]
resumo = Arquivo.novo('RESUMO.txt', 'txt', [encoding: 'iso-8859-1', lineSeparator: 'Windows'])
linhasResumo.each { l ->
  resumo.escrever(l)
  resumo.novaLinha()
  imprimir l
}

Resultado.arquivo(csv, "${nomeBase}.csv")
Resultado.arquivo(resumo, 'RESUMO.txt')
Resultado.nome("${nomeBase}.zip")
// 2026-12-14
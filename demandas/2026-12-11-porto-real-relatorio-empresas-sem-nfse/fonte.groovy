// [AGENTE] Fonte - Empresas sem emissão de NFS-e no período
// Relatório da natureza "Relatório de notas fiscais" (tela "Gerando relatório de notas fiscais" do e-Nota).
// A tela manda os filtros como texto entre aspas simples: p_dtEmissaoInicial = "'2026-11-01'", p_optanteSimples = "'SIM'".
// Uma linha por empresa (CNPJ) ativa no período que não emitiu nenhuma NFS-e entre as datas.
// Mesma regra do script "[AGENTE] Empresas sem emissão de NFS-e no período (CSV)" (9393502). Só leitura.

esquema = [
  nome: Esquema.caracter,
  cnpj: Esquema.caracter,
  telefone: Esquema.caracter,
  email: Esquema.caracter,
  optanteSimples: Esquema.caracter
]
fonte = Dados.dinamico.v2.novo(esquema)

semAspas = { v ->
  txt = "${v ?: ''}".replaceAll("'", '').trim()
  retornar txt
}
ini = semAspas(parametros.p_dtEmissaoInicial?.valor)
fim = semAspas(parametros.p_dtEmissaoFinal?.valor)
filtroSimples = semAspas(parametros.p_optanteSimples?.selecionado?.valor)
se (!filtroSimples) {
  filtroSimples = 'TODOS'
}

se (!(ini ==~ /\d{4}-\d{2}-\d{2}/) || !(fim ==~ /\d{4}-\d{2}-\d{2}/)) {
  suspender "Informe o período de emissão (data inicial e data final) no filtro."
}
se (ini > fim) {
  suspender "A data inicial do período de emissão é maior que a data final."
}

// No critério da fonte de notas a data vai sem aspas e sem hora; "< dia seguinte" pega o dia final inteiro.
partes = fim.split('-')
fimExclusivo = Datas.adicionaDias(Datas.data(partes[0].toInteger(), partes[1].toInteger(), partes[2].toInteger()), 1).format('yyyy-MM-dd')

SITUACOES_ATIVAS = ['ATIVADO', 'INICIO', 'REINICIO', 'PROVISORIO', 'REGULAR', 'IRREGULAR']
SITUACOES_NOTA_IGNORADAS = ['RASCUNHO', 'EMISSAO_REJEITADA_PELO_AMBIENTE_NACIONAL']

soDocumento = { t ->
  doc = "${t ?: ''}".replaceAll('[^0-9A-Za-z]', '').toUpperCase()
  retornar doc
}
dataTexto = { d ->
  txt = d ? d.format('yyyy-MM-dd') : ''
  retornar txt
}
formataCnpj = { d ->
  txt = d.size() == 14 ? "${d.substring(0, 2)}.${d.substring(2, 5)}.${d.substring(5, 8)}/${d.substring(8, 12)}-${d.substring(12)}" : d
  retornar txt
}
limpa = { t ->
  txt = "${t ?: ''}".replaceAll('[\\r\\n]+', ' ').trim()
  retornar txt
}

// 1. CNPJs que emitiram nota no período
emitiu = [:]
Dados.notaEletronicaParc.v1.notasFiscais.busca(criterio: "dhEmissao >= ${ini} and dhEmissao < ${fimExclusivo}", campos: "id, homolog, situacao, dadosPrestador(inscricao)").each { nota ->
  situacaoNota = nota.situacao == nulo ? '' : "${nota.situacao}"
  se ("${nota.homolog}" != 'true' && !SITUACOES_NOTA_IGNORADAS.contains(situacaoNota)) {
    doc = soDocumento(nota.dadosPrestador?.inscricao)
    se (doc) {
      emitiu[doc] = true
    }
  }
}

// 2. Simples Nacional na data final (último movimento com efeito até ela; sem movimento, o cadastro)
simplesPorCnpj = [:]
Dados.tributos.v2.movimentacoesSimples.busca(campos: "id, dtEfeito, optante, contribuinte(cpfCnpj)").each { mov ->
  efeito = dataTexto(mov.dtEfeito)
  doc = soDocumento(mov.contribuinte?.cpfCnpj)
  se (doc && efeito && efeito <= fim) {
    atual = simplesPorCnpj[doc]
    se (!atual || efeito > atual.efeito || (efeito == atual.efeito && mov.id > atual.id)) {
      simplesPorCnpj[doc] = [efeito: efeito, id: mov.id, optante: mov.optante?.valor]
    }
  }
}

// 3. Econômicos PJ ativos no período e sem nota (um por CNPJ)
empresas = [:]
Dados.tributos.v2.economicos.busca(campos: "id, codigo, situacao, dtSituacao, dhInicioAtividade, optanteSimples, contribuinte(nome, cpfCnpj, tipoPessoa, email, telefone)", ordenacao: "codigo").each { e ->
  doc = soDocumento(e.contribuinte?.cpfCnpj)
  se (e.contribuinte?.tipoPessoa?.valor == 'JURIDICA' && doc.length() == 14 && !emitiu[doc] && !empresas[doc]) {
    inicio = dataTexto(e.dhInicioAtividade)
    dtSit = dataTexto(e.dtSituacao)
    ativo = SITUACOES_ATIVAS.contains(e.situacao?.valor) || (dtSit && dtSit > fim)
    se (ativo && !(inicio && inicio > fim)) {
      mov = simplesPorCnpj[doc]
      optante = (mov ? mov.optante : e.optanteSimples?.valor) == 'SIM' ? 'SIM' : 'NAO'
      se (filtroSimples == 'TODOS' || filtroSimples == optante) {
        empresas[doc] = [nome: limpa(e.contribuinte?.nome), cnpj: formataCnpj(doc), telefone: limpa(e.contribuinte?.telefone), email: limpa(e.contribuinte?.email), optanteSimples: optante == 'SIM' ? 'Sim' : 'Não']
      }
    }
  }
}

empresas.values().sort { "${it.nome}" }.each { emp ->
  fonte.inserirLinha(emp)
}
retornar fonte
// 2026-12-11
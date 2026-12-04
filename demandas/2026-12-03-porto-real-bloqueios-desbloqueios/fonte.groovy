// Relatório de bloqueios/desbloqueios por bloqueio e recurso
utilitarios = Scripts.utilitarios_contabil_cloud.importar()

esquema = [
  entidadeNome: Esquema.caracter,
  agrupar: Esquema.caracter,
  organograma: Esquema.caracter,
  numeroBloqueio: Esquema.inteiro,
  dataBloqueio: Esquema.caracter,
  numeroDespesa: Esquema.inteiro,
  recurso: Esquema.caracter,
  dotacao: Esquema.caracter,
  descricao: Esquema.caracter,
  valorBloqueado: Esquema.numero,
  valorDesbloqueado: Esquema.numero,
  saldo: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema)

// Parâmetros
p_entidade    = (parametros.p_entidade?.selecionados?.valor ?: []).findAll{ it != null && "${it}" != "" }
p_exercicio   = parametros.p_exercicio?.valor
p_dataInicial = parametros.p_dataInicial?.valor ?: nulo
p_dataFinal   = parametros.p_dataFinal?.valor ?: nulo
// Despesa é texto: números separados por vírgula (a lista da plataforma não busca pelo número)
p_despesa     = "${parametros.p_despesa?.valor ?: ''}".expressao(~/[^0-9]+/).substituirPor(",").tokenize(",").findAll{ it.size() > 0 }
p_recurso     = (parametros.p_recurso?.selecionados?.valor ?: []).findAll{ it != null && "${it}" != "" }
// Natureza: lista indefinida (digitada sem pontos, ex.: 339030); ? funciona como coringa de um dígito (ex.: ??01)
p_natureza    = (parametros.p_natureza?.valor ?: []).join(',').collect{ "${it}".substituir("?","_").expressao(~/[^0-9_]/).substituirPor("") }.findAll{ it.size() > 0 }
p_agrupar     = parametros.p_agrupar?.selecionado?.valor ?: 'N'
p_somenteSaldo = parametros.p_somenteSaldo?.selecionado?.valor ?: 'N'

se (p_exercicio == null) { p_exercicio = Datas.ano(Datas.hoje()) }
se (p_dataInicial != null) { p_dataInicial = p_dataInicial.formatar("yyyy-MM-dd") }
se (p_dataFinal != null) { p_dataFinal = p_dataFinal.formatar("yyyy-MM-dd") }

// Máscaras do exercício
configs = utilitarios.configuracoesCloud(p_exercicio)
mascaraNatureza = utilitarios.formatacaoMascara(configs.find{ it.configuracao == "NATUREZA_DESPESA" })
mascaraRecurso = utilitarios.formatacaoMascara(configs.find{ it.configuracao == "RECURSO" })
mascaraOrganograma = utilitarios.formatacaoMascara(configs.find{ it.configuracao == "ORGANOGRAMA" })

fmt = { mascara, numero ->
  se (numero == null) { retornar "" }
  se (mascara == null) { retornar "${numero}" }
  retornar utilitarios.formatarCampo(mascara, "${numero}")
}

// Natureza "começa com": tira os níveis finais zerados pela máscara (3.1.90.10.00 -> 319010)
prefixoNatureza = { valor ->
  dig = "${valor}".expressao(~/[^0-9]/).substituirPor("")
  pos = 0
  fim = dig.size()
  se (mascaraNatureza != null) {
    fimNaoZero = 0
    percorrer (mascaraNatureza) { nv ->
      d = Integer.valueOf("${nv.digitos ?: 0}")
      trecho = pos < dig.size() ? dig.substring(pos, Math.min(pos + d, dig.size())) : ""
      se (trecho.expressao(~/[1-9]/).encontrouPadrao()) { fimNaoZero = Math.min(pos + d, dig.size()) }
      pos = pos + d
    }
    fim = fimNaoZero
  }
  retornar dig.take(fim)
}

// Filtros comuns (sobre o bloqueio)
filtroBloqueio = { pref ->
  // desbloqueio.bloqueio.estadoCadastro não é filtrável; a situação do bloqueio só entra na busca de bloqueios
  c = "${pref}bloqueio.exercicio.ano = ${p_exercicio}"
  se (pref == "") { c += " and bloqueio.estadoCadastro.prontoOuEmConversao = true" }
  se (p_entidade.size() > 0) { c += " and ${pref}bloqueio.entidade.id in (${p_entidade.join(',')})" }
  se (p_despesa.size() > 0) { c += " and ${pref}bloqueio.despesa.numero in (${p_despesa.join(',')})" }
  se (p_natureza.size() > 0) {
    prefs = p_natureza
    se (prefs.size() > 0) { c += " and (" + prefs.collect{ "${pref}bloqueio.despesa.natureza.numero like '${it}%'" }.join(' or ') + ")" }
  }
  retornar c
}
filtroRecurso = p_recurso.size() > 0 ? " and recursoVinculo.recurso.numero in (" + p_recurso.collect{ "'${it}'" }.join(',') + ")" : ""

// Desbloqueios até a data final, somados por bloqueio + recurso
critDesb = filtroBloqueio("desbloqueio.") + filtroRecurso
critDesb += " and desbloqueio.estadoCadastro.prontoOuEmConversao = true"
se (p_dataFinal != null) { critDesb += " and desbloqueio.data <= ${p_dataFinal}" }
desbloqueado = [:]
percorrer (Dados.contabilidade.v1.recursos.desbloqueios.busca(
    campos: "recursoVinculo(valor, recurso(id)), desbloqueio(bloqueio(id))",
    criterio: critDesb)) { d ->
  k = "${d.desbloqueio.bloqueio.id}|${d.recursoVinculo.recurso.id}"
  desbloqueado[k] = (desbloqueado[k] ?: 0) + (d.recursoVinculo.valor ?: 0)
}

// Bloqueios
critBloq = filtroBloqueio("") + filtroRecurso
se (p_dataInicial != null) { critBloq += " and bloqueio.data >= ${p_dataInicial}" }
se (p_dataFinal != null) { critBloq += " and bloqueio.data <= ${p_dataFinal}" }

linhas = []
percorrer (Dados.contabilidade.v1.recursos.bloqueios.busca(
    campos: "recursoVinculo(valor, recurso(id, numero)), bloqueio(id, data, finalidade, entidade(id, nome), despesa(numero, organograma(numero, descricao), funcao(numero), subfuncao(numero), programa(numero), acao(numero), natureza(numero)))",
    criterio: critBloq)) { b ->
  desp = b.bloqueio.despesa
  org = fmt(mascaraOrganograma, desp.organograma?.numero)
  dotacao = org + "." + Caracteres.direita("00" + (desp.funcao?.numero ?: ""), 2) +
    "." + Caracteres.direita("000" + (desp.subfuncao?.numero ?: ""), 3) +
    "." + Caracteres.direita("0000" + (desp.programa?.numero ?: ""), 4) +
    "." + Caracteres.direita("0000" + (desp.acao?.numero ?: ""), 4) +
    "." + fmt(mascaraNatureza, desp.natureza?.numero)
  vBloq = b.recursoVinculo.valor ?: 0
  vDesb = desbloqueado["${b.bloqueio.id}|${b.recursoVinculo.recurso.id}"] ?: 0
  linhas << [
    entidadeNome: b.bloqueio.entidade?.nome,
    agrupar: p_agrupar,
    organograma: p_agrupar == 'S' ? (org + " - " + (desp.organograma?.descricao ?: "")) : "",
    orgNumero: p_agrupar == 'S' ? (desp.organograma?.numero ?: "") : "",
    numeroBloqueio: b.bloqueio.id,
    dataBloqueio: b.bloqueio.data.formatar("dd/MM/yyyy"),
    dataOrdem: b.bloqueio.data.formatar("yyyy-MM-dd"),
    numeroDespesa: desp.numero,
    recurso: fmt(mascaraRecurso, b.recursoVinculo.recurso.numero),
    dotacao: dotacao,
    descricao: b.bloqueio.finalidade ?: "",
    valorBloqueado: vBloq,
    valorDesbloqueado: vDesb,
    saldo: vBloq - vDesb
  ]
}

// Somente bloqueios com saldo (bloqueado - desbloqueado > 0)
se (p_somenteSaldo == 'S') { linhas = linhas.findAll{ (it.saldo ?: 0) > 0 } }

// Ordem: (organograma), data, número do bloqueio, recurso
linhas.sort{ a, b2 ->
  a.orgNumero <=> b2.orgNumero ?: a.dataOrdem <=> b2.dataOrdem ?: a.numeroBloqueio <=> b2.numeroBloqueio ?: a.recurso <=> b2.recurso
}

percorrer (linhas) { l ->
  fonte.inserirLinha(
    entidadeNome: l.entidadeNome, agrupar: l.agrupar, organograma: l.organograma,
    numeroBloqueio: l.numeroBloqueio, dataBloqueio: l.dataBloqueio, numeroDespesa: l.numeroDespesa,
    recurso: l.recurso, dotacao: l.dotacao, descricao: l.descricao,
    valorBloqueado: l.valorBloqueado, valorDesbloqueado: l.valorDesbloqueado, saldo: l.saldo
  )
}

retornar fonte
// 2026-12-03
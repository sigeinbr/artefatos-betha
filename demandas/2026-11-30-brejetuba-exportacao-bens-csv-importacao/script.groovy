// Exportação de bens ativos no layout CSV de importação de bens (24 colunas, separador ;)
// Parâmetro opcional: p_entidade (lista simples, "Listagem de entidades da Suíte"). Vazio = todas as entidades do contexto.

p_entidade = parametros.p_entidade?.selecionado?.valor ?: nulo

colunas = ["identificacao", "descricao", "data_aquisicao", "valor_aquisicao", "classificacao", "categoria",
  "vida_util", "percentual_depreciacao_anual", "percentual_residual", "tipo_bem", "estado_conservacao",
  "centro_custo", "unidade_fisica", "localizacao_fisica", "responsavel", "responsavel_cpf", "tag",
  "observacoes", "fornecedor", "fornecedor_cpf_cnpj", "comprovante_numero", "comprovante_data",
  "empenho", "processo"]
obrigatorias = ["identificacao", "descricao", "data_aquisicao", "valor_aquisicao", "classificacao",
  "centro_custo", "unidade_fisica", "localizacao_fisica"]

categorias = [MOVEIS: "BENS MOVEIS", IMOVEIS: "BENS IMOVEIS", INTANGIVEIS: "BENS INTANGIVEIS",
  RECURSOS_NATURAIS: "RECURSOS NATURAIS"]

// ---------- funções de formatação ----------
texto = { v ->
  (v == nulo ? "" : v.toString()).replace("\r", " ").replace("\n", " ").replace("\t", " ").trim()
}
campoCsv = { v ->
  s = texto(v)
  se (s.contains(";") || s.contains("\"")) {
    s = "\"" + s.replace("\"", "\"\"") + "\""
  }
  retornar s
}
decimal2 = { v ->
  c = Numeros.arredonda((v ?: 0) * 100, 0).toLong()
  sinal = c < 0 ? "-" : ""
  c = c < 0 ? -c : c
  retornar sinal + c.intdiv(100) + "," + (c % 100).toString().padLeft(2, "0")
}
data = { d ->
  d == nulo ? "" : d.formatar("dd/MM/yyyy")
}
soDigitos = { v ->
  texto(v).replaceAll("[^0-9]", "")
}
cpf = { v ->
  n = soDigitos(v)
  n.size() == 11 ? n.take(3) + "." + n.drop(3).take(3) + "." + n.drop(6).take(3) + "-" + n.drop(9) : ""
}
cpfCnpj = { v ->
  n = soDigitos(v)
  se (n.size() == 14) {
    retornar n.take(2) + "." + n.drop(2).take(3) + "." + n.drop(5).take(3) + "/" + n.drop(8).take(4) + "-" + n.drop(12)
  }
  retornar cpf(n)
}

// ---------- centro de custo: organograma nível 2 do bem (nível 1 se o bem não tiver nível 2) ----------
// O número do organograma é um texto de dígitos completado com zeros. Para cada configuração e nível,
// k = quantidade máxima de dígitos significativos dos organogramas daquele nível; o organograma de nível N
// de um bem é o daquele nível que tem os mesmos k primeiros dígitos.
NIVEL_CENTRO = 2
orgs = Dados.patrimonio.v1.organogramas.busca(campos: "id, numero, descricao, nivel, configuracao(id)")
orgPorId = [:]
porNivel = [:]   // "cfg|nivel" -> [prefixo: org]
digitos = [:]    // "cfg|nivel" -> k
percorrer (orgs) { o ->
  orgPorId[o.id] = o
  chave = "${o.configuracao?.id ?: 0}|${o.nivel ?: 0}"
  sig = texto(o.numero).replaceAll("0+\$", "").size()
  digitos[chave] = Numeros.maximo(digitos[chave] ?: 1, sig ?: 1)
}
percorrer (orgs) { o ->
  chave = "${o.configuracao?.id ?: 0}|${o.nivel ?: 0}"
  se (!porNivel[chave]) { porNivel[chave] = [:] }
  porNivel[chave][texto(o.numero).take(digitos[chave])] = o
}
orgDoNivel = { o, nivel ->
  chave = "${o.configuracao?.id ?: 0}|${nivel}"
  k = digitos[chave]
  se (!k) { retornar nulo }
  achado = porNivel[chave][texto(o.numero).take(k)]
  retornar achado ? [org: achado, k: k] : nulo
}
centroCusto = [:]
centroDoOrganograma = { orgId ->
  se (orgId == nulo) { retornar "" }
  se (centroCusto.containsKey(orgId)) { retornar centroCusto[orgId] }
  o = orgPorId[orgId]
  r = ""
  se (o) {
    nivel = Numeros.minimo(NIVEL_CENTRO, o.nivel ?: 1)
    c = orgDoNivel(o, nivel) ?: orgDoNivel(o, 1)
    se (c) { r = texto(c.org.numero).take(c.k) + "-" + texto(c.org.descricao) }
  }
  centroCusto[orgId] = r
  retornar r
}

// vida útil do grupo; se 0 e houver % anual, calcula 100 / % anual (arredondado)
vidaUtil = { g ->
  se (g == nulo) { retornar "" }
  v = g.vidaUtil ?: 0
  pct = g.percentualDepreciacaoAnual ?: 0
  se (v == 0 && pct > 0) { v = Numeros.arredonda(100 / pct, 0).toLong() }
  retornar texto(v)
}

// ---------- bens ----------
criterio = "situacaoBem not in ('BAIXADO', 'EM_EDICAO', 'AGUARDANDO_TOMBAMENTO')"
se (p_entidade) { criterio += " and entidade.id = ${p_entidade}" }

campos = "id, numeroRegistro, numeroPlaca, descricao, dataAquisicao, observacao, numeroComprovante, " +
  "numeroAnoEmpenho, numeroAnoProcesso, entidade(id, nome), bemValores(vlAquisicao), " +
  "grupoBem(descricao, vidaUtil, percentualDepreciacaoAnual, percentualValorResidual, tipoBem(classificacao)), " +
  "tipoBem(classificacao), especieBem(descricao), estadoConservacao(descricao), organograma(id), " +
  "localizacaoFisica(descricao), responsavel(pessoa(nome, cpfCnpj)), fornecedor(pessoa(nome, cpfCnpj))"

bens = Dados.patrimonio.v1.bens.busca(campos: campos, criterio: criterio, ordenacao: "numeroPlaca asc")

arquivo = Arquivo.novo("importacao-bens.csv", "txt")
arquivo.escrever(colunas.join(";"))

hoje = Datas.hoje().formatar("yyyy-MM-dd")
qtd = 0
total = 0
vistos = [:]
repetidas = 0
avisos = [:]   // coluna -> quantidade de linhas com o obrigatório vazio
foraFaixa = 0
valorZero = 0
porEntidade = [:]
amostraAvisos = []

percorrer (bens) { b ->
  ident = texto(b.numeroPlaca)
  se (!(ident ?: falso)) { ident = texto(b.numeroRegistro) }

  classifTipo = b.grupoBem?.tipoBem?.classificacao ?: b.tipoBem?.classificacao
  valor = b.bemValores?.vlAquisicao ?: 0

  linha = [
    identificacao: ident.take(30),
    descricao: texto(b.descricao),
    data_aquisicao: data(b.dataAquisicao),
    valor_aquisicao: decimal2(valor),
    classificacao: texto(b.grupoBem?.descricao),
    categoria: categorias[texto(classifTipo)] ?: "",
    vida_util: vidaUtil(b.grupoBem),
    percentual_depreciacao_anual: b.grupoBem?.percentualDepreciacaoAnual != nulo ? decimal2(b.grupoBem.percentualDepreciacaoAnual) : "",
    percentual_residual: b.grupoBem?.percentualValorResidual != nulo ? decimal2(b.grupoBem.percentualValorResidual) : "",
    tipo_bem: texto(b.especieBem?.descricao),
    estado_conservacao: texto(b.estadoConservacao?.descricao),
    centro_custo: centroDoOrganograma(b.organograma?.id),
    unidade_fisica: texto(b.entidade?.nome),
    localizacao_fisica: texto(b.localizacaoFisica?.descricao) ?: texto(orgPorId[b.organograma?.id]?.descricao),
    responsavel: texto(b.responsavel?.pessoa?.nome),
    responsavel_cpf: cpf(b.responsavel?.pessoa?.cpfCnpj),
    tag: "",
    observacoes: texto(b.observacao),
    fornecedor: texto(b.fornecedor?.pessoa?.nome),
    fornecedor_cpf_cnpj: cpfCnpj(b.fornecedor?.pessoa?.cpfCnpj),
    comprovante_numero: texto(b.numeroComprovante).take(20),
    comprovante_data: "",
    empenho: texto(b.numeroAnoEmpenho).take(50),
    processo: texto(b.numeroAnoProcesso).take(50)
  ]

  arquivo.novaLinha()
  arquivo.escrever(colunas.collect { c -> campoCsv(linha[c]) }.join(";"))

  // conferência (só contagens, sem dados pessoais)
  qtd++
  total = total + valor
  chaveEnt = texto(b.entidade?.nome)
  porEntidade[chaveEnt] = (porEntidade[chaveEnt] ?: 0) + 1
  se (vistos[ident]) { repetidas++ } senao { vistos[ident] = 1 }
  vazias = obrigatorias.findAll { c -> !(linha[c] ?: falso) }
  vazias.each { c -> avisos[c] = (avisos[c] ?: 0) + 1 }
  se (vazias && amostraAvisos.size() < 20) { amostraAvisos << "bem id ${b.id}: vazio em ${vazias.join(', ')}" }
  se (b.dataAquisicao) {
    d = b.dataAquisicao.formatar("yyyy-MM-dd")
    se (d < "1900-01-01" || d > hoje) { foraFaixa++ }
  }
  se (valor == 0) { valorZero++ }
}

resumo = Arquivo.novo("resumo.txt", "txt")
resumo.escrever("Bens exportados: ${qtd}"); resumo.novaLinha()
resumo.escrever("Valor total de aquisicao: ${decimal2(total)}"); resumo.novaLinha()
porEntidade.each { k, v -> resumo.escrever("Entidade ${k}: ${v} bens"); resumo.novaLinha() }
resumo.escrever("Identificacoes repetidas: ${repetidas}"); resumo.novaLinha()
resumo.escrever("Data de aquisicao fora da faixa (antes de 1900 ou futura): ${foraFaixa}"); resumo.novaLinha()
resumo.escrever("Valor de aquisicao igual a zero: ${valorZero}"); resumo.novaLinha()
avisos.each { k, v -> resumo.escrever("Obrigatorio vazio em ${k}: ${v} linhas"); resumo.novaLinha() }
amostraAvisos.each { a -> resumo.escrever(a); resumo.novaLinha() }

Resultado.arquivo(arquivo)
Resultado.arquivo(resumo)
// 2026-11-30 v2

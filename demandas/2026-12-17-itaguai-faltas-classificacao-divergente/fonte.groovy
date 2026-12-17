// Faltas lançadas com unidade (dias/horas) diferente da descrição do tipo de afastamento
esquema = [
  matricula_id                        : Esquema.inteiro,
  matricula_numero                    : Esquema.caracter,
  pessoa_nome                         : Esquema.caracter,
  matricula_situacao                  : Esquema.caracter,
  afastamento_id                      : Esquema.inteiro,
  tipoAfastamento_descricao           : Esquema.caracter,
  tipoAfastamento_classificacao       : Esquema.caracter,
  decorrente                          : Esquema.caracter,
  inicioAfastamento                   : Esquema.data,
  fimAfastamento                      : Esquema.data,
  quantidade                          : Esquema.numero,
  unidade                             : Esquema.caracter,
  quantidadeDias                      : Esquema.numero,
  unidadeEsperada                     : Esquema.caracter,
  situacaoLancamento                  : Esquema.caracter,
  abonado                             : Esquema.caracter,
  competenciaAbono                    : Esquema.caracter,
  quantidadeAbono                     : Esquema.numero,
  descontar                           : Esquema.caracter,
  competenciaDesconto                 : Esquema.caracter
]
fonte = Dados.dinamico.v2.novo(esquema)
fonteAfastamentos = Dados.pessoal.v2.afastamentos

// Parâmetros
p_dataInicial = parametros.p_dataInicial.valor.formatar('yyyy-MM-dd')
p_dataFinal   = parametros.p_dataFinal.valor.formatar('yyyy-MM-dd')
p_somenteDivergentes = ("" + (parametros.p_somenteDivergentes?.selecionado?.valor ?: 'false')).toBoolean()
p_somenteAbonadas    = ("" + (parametros.p_somenteAbonadas?.selecionado?.valor ?: 'false')).toBoolean()

// Seleção avançada (ids de seleções; vazio = sem filtro)
filtroSelecaoAvancada = ''
se (parametros.selecaoAvancada?.selecionados?.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "")
  filtroSelecaoAvancada = "id in (${selecaoId})"
}

// Matrículas (matricula.id; vazio = todas)
filtroMatriculas = ''
se (parametros.matriculas?.selecionados?.size() > 0) {
  matriculaIds = ("" + parametros.matriculas.selecionados).substituir("[", "").substituir("]", "")
  filtroMatriculas = " and matricula.id in (${matriculaIds})"
}

// Critério fixo do pedido: decorrente FALTAS e classificação FALTA, início no período
criterio = "decorrente = 'FALTAS' and tipoAfastamento.classificacao = 'FALTA' and inicioAfastamento >= ${p_dataInicial} and inicioAfastamento <= ${p_dataFinal}" + filtroMatriculas

campos = "id, inicioAfastamento, fimAfastamento, quantidade, unidade, quantidadeDias, decorrente, competenciaAbono, quantidadeAbono, abonar, competenciaDesconto, descontar, tipoAfastamento(id, descricao, classificacao), matricula(id, situacao, codigoMatricula(numero, contrato), pessoa(id, nome))"
dados = fonteAfastamentos.busca(criterio: criterio, campos: campos, parametros: [selecaoAvancada: filtroSelecaoAvancada])

linhas = []
percorrer (dados) { item ->
  descTipo = ("" + item.tipoAfastamento.descricao).toUpperCase()
  se (descTipo.contains('EM DIAS') || descTipo.contains('EM HORAS')) {
    esperada = descTipo.contains('EM HORAS') ? 'HORAS' : 'DIAS'
    unidadeLancada = item.unidade ? ("" + item.unidade).toUpperCase() : ''
    divergente = unidadeLancada != esperada
    se ((!p_somenteDivergentes || divergente) && (!p_somenteAbonadas || item.abonar)) {
      codigo = item.matricula.codigoMatricula.numero
      contrato = item.matricula.codigoMatricula.contrato
      fimValido = item.fimAfastamento
      se (fimValido && fimValido.format("dd/MM/yyyy") == "01/01/1800") { fimValido = null }
      linhas << [
        matricula_id                  : item.matricula.id,
        matricula_numero              : contrato ? "${codigo}/${contrato}" : "${codigo}",
        pessoa_nome                   : item.matricula.pessoa.nome,
        matricula_situacao            : "" + item.matricula.situacao,
        afastamento_id                : item.id,
        tipoAfastamento_descricao     : item.tipoAfastamento.descricao,
        tipoAfastamento_classificacao : "" + item.tipoAfastamento.classificacao,
        decorrente                    : "" + item.decorrente,
        inicioAfastamento             : item.inicioAfastamento,
        fimAfastamento                : fimValido,
        quantidade                    : item.quantidade,
        unidade                       : unidadeLancada,
        quantidadeDias                : item.quantidadeDias,
        unidadeEsperada               : esperada,
        situacaoLancamento            : divergente ? 'DIVERGENTE' : 'OK',
        abonado                       : item.abonar ? 'Sim' : 'Não',
        competenciaAbono              : (item.competenciaAbono && !("" + item.competenciaAbono).startsWith('1800')) ? ("" + item.competenciaAbono) : '',
        quantidadeAbono               : item.quantidadeAbono,
        descontar                     : item.descontar ? 'Sim' : 'Não',
        competenciaDesconto           : (item.competenciaDesconto && !("" + item.competenciaDesconto).startsWith('1800')) ? ("" + item.competenciaDesconto) : ''
      ]
    }
  }
}

linhas = linhas.sort { a, b -> a.pessoa_nome <=> b.pessoa_nome ?: a.inicioAfastamento <=> b.inicioAfastamento }
linhas.each { l -> fonte.inserirLinha(l) }

retornar fonte
// 2026-12-17
// 2026-12-17 v2
// 2026-12-17 v3
// 2026-12-17 v4
// 2026-12-17 v5
// 2026-12-17 v6

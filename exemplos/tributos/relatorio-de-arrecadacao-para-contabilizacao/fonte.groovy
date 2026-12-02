/*
 * Fonte Dinâmica: Arrecadação diária por convênio, receita e classificação do valor (com estornos)
 * Tipo de artefato: Fonte Dinâmica
 * Fontes de dados:
 *   Dados.tributos.v2.pagamentos.detalhes.busca
 *   Dados.tributos.v2.convenios.busca
 *
 * Parâmetros de execução (cadastrar na fonte e vincular aos parâmetros do relatório):
 *   convenio     -> Lista simples (OPCIONAL) valor = id do convênio (Dados.tributos.v2.convenios.busca)
 *   dataInicial  -> Data  (OBRIGATÓRIO)
 *   dataFinal    -> Data  (OBRIGATÓRIO)
 *
 * Filtro: período (data inicial e final). Resultado: quebrado POR DATA.
 *   (+) pagamentos com DATA DE CRÉDITO no período  -> entram na data de crédito
 *   (-) pagamentos com DATA DO ESTORNO no período  -> entram negativos na data do estorno
 *
 * Convênio (filtro opcional) resumido no retorno como "nome do banco - conta bancária".
 * Origem: detalhe com "divida" preenchida = Dívida Ativa; sem dívida = Exercício.
 *
 * Cada linha = 1 data + convênio + receita + origem + classificação (Tributo/Correção/Juros/Multa).
 * Totais e agrupamentos ficam a cargo do relatório (somar "valor" e "desconto").
 */

// ---------- 1. Esquema da fonte (colunas disponíveis no relatório) ----------
esquema = [
  dataCredito        : Esquema.caracter,  // dd/MM/yyyy (data de crédito ou do estorno)
  convenio           : Esquema.caracter,  // "Nome do banco - conta bancária"
  idReceita          : Esquema.inteiro,
  abreviaturaReceita : Esquema.caracter,
  receita            : Esquema.caracter,
  ordemOrigem        : Esquema.inteiro,   // 1 = Exercício, 2 = Dívida Ativa
  origem             : Esquema.caracter,
  ordemClassificacao : Esquema.inteiro,   // 1 Tributo, 2 Correção, 3 Juros, 4 Multa
  classificacao      : Esquema.caracter,
  valor              : Esquema.numero,
  desconto           : Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)

// ---------- 2. Parâmetros ----------
convenio    = parametros.convenio?.selecionado?.valor   // opcional
dataInicial = parametros.dataInicial?.valor
dataFinal   = parametros.dataFinal?.valor

se (!dataInicial || !dataFinal) {
  suspender 'Informe a data inicial e a data final.'
}
se (dataInicial > dataFinal) {
  suspender 'A data inicial não pode ser maior que a data final.'
}

di = dataInicial.formatar('yyyy-MM-dd')
df = dataFinal.formatar('yyyy-MM-dd')

// Pagos no período (pela data de crédito)
// Convênio é opcional: só entra no filtro se foi informado
filtroConvenio = convenio ? " and pagamento.idConvenio = ${convenio}" : ''

filtroPagos = "dataCredito >= '${di}' and dataCredito <= '${df}'" + filtroConvenio

// Estornados no período (dataHoraEstorno é data+hora: cobre o dia inteiro)
filtroEstornados = "dataHoraEstorno >= '${di}T00:00:00' and dataHoraEstorno <= '${df}T23:59:59'" + filtroConvenio

// ---------- Composição dos valores por classificação ----------
// Cada classificação soma os campos listados (todos do tipo PagamentoDetalhado).
// Para tirar ou incluir um componente, basta editar as listas abaixo.
composicao = [
  'Tributo' : [
    valor   : ['valorPagoLancado'],
    desconto: ['valorDescontoConcedidoLancado',   // desconto concedido no pagamento (ex.: à vista)
               'outrosDescLancado',               // guia unificada / pagamento a menor
               'valorAnistiadoLancado',           // anistia (dívida ativa)
               'valorDescontoLancado',            // desconto do cálculo/parcelamento
               'valorRemidoLancado']              // remissão
  ],
  'Correção': [
    valor   : ['valorPagoCorrecao',               // correção por atraso
               'valorPagoCorrecaoParcelada'],     // correção parcelada
    desconto: ['valorDescontoConcedidoCorrecao',
               'outrosDescCorrecao',
               'valorAnistiadoCorrecao',
               'valorDescontoCorrecao',
               'valorRemidoCorrecao']
  ],
  'Juros'   : [
    valor   : ['valorPagoJuros',                  // juros por atraso
               'valorPagoJurosParcelado'],        // juros parcelados
    desconto: ['valorDescontoConcedidoJuros',
               'outrosDescJuros',
               'valorAnistiadoJuros',
               'valorDescontoJuros',
               'valorRemidoJuros']
  ],
  'Multa'   : [
    valor   : ['valorPagoMulta',                  // multa por atraso
               'valorPagoMultaParcelada'],        // multa parcelada
    desconto: ['valorDescontoConcedidoMulta',
               'outrosDescMulta',
               'valorAnistiadoMulta',
               'valorDescontoMulta',
               'valorRemidoMulta']
  ]
]

classificacoes = ['Tributo', 'Correção', 'Juros', 'Multa']

// Monta a lista de campos da busca a partir da composição
camposValores = []
percorrer(classificacoes) { c ->
  percorrer(composicao[c].valor)    { f -> camposValores << f }
  percorrer(composicao[c].desconto) { f -> camposValores << f }
}

camposBusca = "id, receita(id, descricao, abreviatura), divida(id), " +
              "pagamento(id, idConvenio, dataCredito, dataHoraEstorno), " +
              camposValores.join(', ')

// ---------- 3. Convênios resumidos (banco + conta), indexados por id ----------
// Fonte: Dados.tributos.v2.convenios.busca
convenios = [:]
percorrer(Dados.tributos.v2.convenios.busca(
  campos: "id, contaBancaria, dvContaBancaria, agenciaBancaria(banco(nome))"
)) { c ->
  banco = c.agenciaBancaria?.banco?.nome ?: ''
  conta = c.contaBancaria ? (c.contaBancaria + (c.dvContaBancaria ? '-' + c.dvContaBancaria : '')) : ''
  // Ex.: "Banco do Brasil - 12345-6"
  convenios[c.id] = [banco, conta].findAll { it }.join(' - ')
}

// ---------- 4. Acumulação por data + convênio + receita + origem ----------
zero     = Numeros.decimal('0')
positivo = Numeros.decimal('1')
negativo = Numeros.decimal('-1')

grupos = [:]   // chave "data|idConvenio|idReceita|ordemOrigem" -> dados acumulados

// campoData: 'dataCredito' para pagos, 'dataHoraEstorno' para estornados
acumular = { detalhes, sinal, campoData ->
  percorrer(detalhes) { item ->
    se (item.receita?.id == nulo) {
      continuar()
    }
    dataMov = item.pagamento?."$campoData"
    se (dataMov == nulo) {
      continuar()
    }
    dataFmt     = dataMov.formatar('dd/MM/yyyy')
    idConvenio  = item.pagamento?.idConvenio
    ehDivida    = item.divida?.id ? true : false
    ordemOrigem = ehDivida ? 2 : 1
    chave       = "${dataFmt}|${idConvenio}|${item.receita.id}|${ordemOrigem}"

    se (!grupos[chave]) {
      g = [
        data       : dataFmt,
        idConvenio : idConvenio,
        idReceita  : item.receita.id,
        abreviatura: item.receita.abreviatura,
        receita    : item.receita.descricao,
        ordemOrigem: ordemOrigem,
        origem     : ehDivida ? 'Dívida Ativa' : 'Exercício',
        valores    : [:]
      ]
      percorrer(classificacoes) { c -> g.valores[c] = [valor: zero, desconto: zero] }
      grupos[chave] = g
    }
    v = grupos[chave].valores

    // Soma os campos de cada classificação conforme a "composicao"
    percorrer(classificacoes) { c ->
      percorrer(composicao[c].valor) { f ->
        v[c].valor += (item."$f" ?: zero) * sinal
      }
      percorrer(composicao[c].desconto) { f ->
        v[c].desconto += (item."$f" ?: zero) * sinal
      }
    }
  }
}

// ---------- 5. Buscas ----------
// incluirEstornados: true nas duas, senão os estornados não retornam
imprimir "filtroPagos: $filtroPagos"
pagos = Dados.tributos.v2.pagamentos.detalhes.busca(
  criterio: filtroPagos,
  campos: camposBusca,
  parametros: [incluirEstornados: true]
)
acumular(pagos, positivo, 'dataCredito')

imprimir "filtroEstornados: $filtroEstornados"
estornados = Dados.tributos.v2.pagamentos.detalhes.busca(
  criterio: filtroEstornados,
  campos: camposBusca,
  parametros: [incluirEstornados: true]
)
acumular(estornados, negativo, 'dataHoraEstorno')

// ---------- 6. Preenche a fonte ----------
percorrer(grupos.values()) { g ->
  conv = convenios[g.idConvenio]

  percorrer(classificacoes) { c ->
    acumulado = g.valores[c]
    // não gera linha para classificação sem movimento
    se (acumulado.valor == zero && acumulado.desconto == zero) {
      continuar()
    }

    linha = [
      dataCredito        : g.data,
      convenio           : conv ?: 'Sem convênio',
      idReceita          : g.idReceita,
      abreviaturaReceita : g.abreviatura,
      receita            : g.receita,
      ordemOrigem        : g.ordemOrigem,
      origem             : g.origem,
      ordemClassificacao : classificacoes.indexOf(c) + 1,
      classificacao      : c,
      valor              : Numeros.arredonda(acumulado.valor, 2),
      desconto           : Numeros.arredonda(acumulado.desconto, 2)
    ]

    imprimir linha
    fonte.inserirLinha(linha)
  }
}

retornar fonte
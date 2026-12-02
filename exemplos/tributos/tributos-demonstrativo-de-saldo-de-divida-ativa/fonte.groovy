// INICIO
// Saldos dos créditos tributários INSCRITOS EM DÍVIDA ATIVA.
// Mesma estrutura do relatório de lançamentos não inscritos; muda a fonte
// (buscaMovimentacoesDividas), o valor Inscrito e os tipos de receita de dívida ativa.
DadosPrincipal = Dados.tributos.v2;
fonteEncerramentoMensal = DadosPrincipal.encerramentoMensal;
fonteCreditoTributario = DadosPrincipal.creditosTributarios;
fonteReceitas = DadosPrincipal.receitas;
fonteReceitasTributacaoExercicio = Dados.contabilidade.v1.receitasTributacaoExercicio;
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
fonteUnidadesGestorasCreditos = Dados.tributos.v2.unidadesGestorasCreditos;

// [CODIGO_TCE] Descrição do código TCE por estado 
mapCodigoTceReceitaSC = [
  '1': 'IPTU',
  '2': 'ITBI (Urbano)',
  '3': 'ISS',
  '4': 'Contribuição de Melhoria',
  '5': 'Taxas',
  '6': 'COSIP',
  '7': 'Multas do TCE/SC',
  '8': 'Outros (Empréstimos, Foros, Aluguéis etc.)',
  '9': 'Tarifas',
  '10': 'Outras Multas',
  '11': 'ITBI (Rural)',
  '12': 'ITBI (Sobrepartilha/Direitos Reais)',
  '13': 'IPTU de Leilão',
  '14': 'ISS Retido',
  '15': 'ISS Simples Nacional',
  '16': 'IBS'
]

mapCodigoTceReceitaPR = [
  '1': 'IPTU',
  '2': 'ITBI',
  '3': 'ISS',
  '4': 'Contribuição de Melhoria',
  '5': 'Taxas',
  '7': 'COSIP'
]

// Esquema da fonte dinâmica.
// Modo CREDITO: uma linha por RECEITA dentro de cada CRÉDITO.
// Modo RUBRICA: uma linha por RUBRICA (número da natureza), usando rubrica/descricaoNatureza.
// Modo CODIGO_TCE: uma linha por RECEITA dentro de cada CÓDIGO TCE da receita.
// [ENTIDADE] Em qualquer modo, quando o estado separa por entidade (hoje só SC),
//            as linhas também são separadas por entidade.
esquema = [
  entidadeCodigo     : Esquema.caracter, // [ENTIDADE] código da entidade (null = estado não separa ou crédito sem entidade)
  entidadeNome       : Esquema.caracter, // [ENTIDADE] nome da entidade
  semEntidade        : Esquema.caracter, // [ENTIDADE] 'S' = estado separa por entidade, mas o crédito não tem entidade vinculada
  idCredito          : Esquema.inteiro,
  creditoAbreviatura : Esquema.caracter,
  creditoDescricao   : Esquema.caracter,
  idReceita          : Esquema.inteiro,
  receitaAbreviatura : Esquema.caracter,
  receitaDescricao   : Esquema.caracter,
  codigoTce          : Esquema.caracter, // [CODIGO_TCE] código normalizado ("01" -> "1")
  codigoTceDescricao : Esquema.caracter, // [CODIGO_TCE] descrição (SC) ou o próprio código
  rubrica            : Esquema.caracter, 
  descricaoNatureza  : Esquema.caracter,
  semRubrica         : Esquema.caracter,
  avisoSemCodigoTce  : Esquema.caracter, // [FILTRO_CODIGO_TCE] receitas sem código TCE (mesmo valor em todas as linhas)
  valorInscrito       : Esquema.numero,
  valorSaldo         : Esquema.numero,
  valorCorrecao      : Esquema.numero,
  valorCorrecaoMes   : Esquema.numero,
  valorJuros         : Esquema.numero,
  valorJurosMes      : Esquema.numero,
  valorMulta         : Esquema.numero,
  valorMultaMes      : Esquema.numero,
  total              : Esquema.numero
];
fonte = Dados.dinamico.v2.novo(esquema);

// Validação de parâmetros obrigatórios
if (!parametros.competencia?.valor) {
  suspender "A Competencia de encerramento é obrigatório!";
}

if (!parametros.ano?.valor) {
  suspender "O ano de encerramento é obrigatório!";
}

if (!parametros.agrupamento?.selecionado) {
  suspender "O agrupamento é obrigatório!";
}

agrupamento = parametros.agrupamento.selecionado.toString();

// Monta o critério de busca do encerramento mensal (comum aos dois agrupamentos)
criterio = [
  "mesEncerramento = '$parametros.competencia.valor'",
  "anoEncerramento = $parametros.ano.valor"
]

if (parametros.creditos?.selecionados) {
  criterio << "idCreditoTributario in (${parametros.creditos.selecionados.join(',')})"
}

// Receitas do Tributos
// O código TCE já sai normalizado ("01" -> "1"; em branco = null).
receitas = fonteReceitas.busca(campos: "id, abreviatura, descricao, codigoTCE").collect { r ->
  [
    id         : r.id,
    abreviatura: r.abreviatura,
    descricao  : r.descricao,
    codigoTce  : normalizarCodigoTce(r.codigoTCE)
  ]
};

// [FILTRO_CODIGO_TCE] Parâmetro opcional: lista de códigos TCE.
// Quando preenchido, o encerramento traz só as receitas com os códigos selecionados OU sem código (null/vazio), para o usuário ver o que falta configurar.
codigosTce = parametros.codigosTce?.selecionados?.valor ?: null;
dadosEncerramentoMensal = [];

if (codigosTce) {
  // Normaliza os códigos selecionados do mesmo jeito que o código da receita ("01" -> "1").
  codigosTceFiltro = codigosTce.collect { normalizarCodigoTce(it) }.findAll { it != null };

  idsReceitasFiltro = receitas
    .findAll { it.codigoTce == null || it.codigoTce in codigosTceFiltro }
    .collect { it.id };
      
  idsReceitasFiltro.collate(100).each { loteIds ->
    criterioLote = criterio + ["idReceita in (${loteIds.join(',')})"];
    dadosEncerramentoMensal += fonteEncerramentoMensal.buscaMovimentacoesDividas(criterio: criterioLote.join(' and ')) ?: []
  }
} else {
  dadosEncerramentoMensal += fonteEncerramentoMensal.buscaMovimentacoesDividas(criterio: criterio.join(' and ')) ?: []
}

// [FILTRO_CODIGO_TCE] Aviso das receitas sem código TCE que tiveram movimento.
// Só quando o filtro por código TCE foi usado e o agrupamento NÃO é por código TCE
// (nesse modo a faixa vermelha do próprio grupo já mostra essas receitas).
avisoSemCodigoTce = null;
if (codigosTce && agrupamento != 'CODIGO_TCE') {

  idsComMovimento = dadosEncerramentoMensal.collect { it.idReceita?.toString() }.toSet()
  receitasSemCodigo = receitas.findAll { it.codigoTce == null && it.id?.toString() in idsComMovimento };
  if (receitasSemCodigo) {
    avisoSemCodigoTce = receitasSemCodigo
      .collect { (it.abreviatura ? it.abreviatura + ' - ' : '') + (it.descricao ?: '') }
      .sort()
      .join('<br>');
  }
}

// =========================================================================
// [ENTIDADE] ENTIDADE POR CRÉDITO TRIBUTÁRIO
// Em SC a entidade de cada crédito vem do vínculo com a "unidade gestora" (termo do TCE/SC).
// =========================================================================

// UF do município (define se separa por entidade e a descrição do código TCE).
licencasEntidade = fonteEntidades.busca(campos: "id, nome, cnpj, municipio(estado(uf))");
ufMunicipio = licencasEntidade.find { it.id == contextoExecucao.idEntidade }?.municipio?.estado?.uf;

// Estados que separam o relatório por entidade.
// Para incluir outro estado no futuro: adicione a UF aqui e, se a origem do
// vínculo crédito -> entidade for diferente, trate em resolverEntidade.
ufsSeparamPorEntidade = ['SC'];
separaPorEntidade = (ufMunicipio in ufsSeparamPorEntidade);

// [SC] crédito tributário -> unidade gestora (chave como texto para evitar Integer x Long).
mapCreditoEntidade = [:];
if (ufMunicipio == 'SC') {
  fonteUnidadesGestorasCreditos.busca().each { item ->
    if (item.creditoTributario?.id != null) {
      mapCreditoEntidade[item.creditoTributario.id.toString()] = item.unidadeGestora;
    }
  }
}

// Devolve a entidade de um crédito: [entidadeCodigo, entidadeNome, semEntidade].
resolverEntidade = { idCredito ->
  if (!separaPorEntidade) {
    return [entidadeCodigo: null, entidadeNome: null, semEntidade: 'N'];
  }
  def vinculo = mapCreditoEntidade[idCredito?.toString()];
  if (vinculo == null) {
    return [entidadeCodigo: null, entidadeNome: null, semEntidade: 'S'];
  }
  return [entidadeCodigo: vinculo.codigo?.toString(), entidadeNome: vinculo.nome, semEntidade: 'N'];
};

// Ordem da entidade: créditos sem entidade primeiro (para o usuário ver logo o que ajustar),
// depois pelo código numérico.
ordemEntidade = { entidadeCodigo ->
  if (entidadeCodigo == null) {
    return -1;
  }
  return Numeros.ehNumero(entidadeCodigo) ? Numeros.numero(entidadeCodigo) : 0;
};
compararEntidade = { a, b ->
  return (ordemEntidade(a.entidadeCodigo) <=> ordemEntidade(b.entidadeCodigo)) ?: ((a.entidadeCodigo ?: '') <=> (b.entidadeCodigo ?: ''));
};

if (agrupamento == 'RUBRICA') {
  // =========================================================================
  // AGRUPAMENTO POR RUBRICA (número da natureza)
  // =========================================================================

  // [MASCARA] Máscara da natureza da receita do exercício (funções no fim do script).
  mascaraNaturezaReceita = buscarMascaraNaturezaReceita(parametros.ano.valor);

  // Tipos de receita de tributação relevantes; os demais são ignorados no mapa.
  tiposValidos = ['DIVIDA_ATIVA_TRIBUTARIA', 'CORRECAO_DIVIDA_ATIVA_TRIBUTARIA', 'JUROS_DIVIDA_ATIVA_TRIBUTARIA', 'MULTA_DIVIDA_ATIVA_TRIBUTARIA'];

  // Campos obrigatórios da fonte de receitas de tributação por exercício.
  camposReceitaTributacao = "exercicio(ano), receitaTributacao(configuracao(entidade(databaseId, id, nome, cnpj, fusoHorario, uf, descricaoNatureza, codigoNatureza), id), id, descricao, tipo), receitaOrcamentaria(loa(exercicio(ano), ppa(id, situacao, rateiaMetasAnuais), ldo(id, situacao), envioLegislativo(data), id, situacao), parametroOrcamentario(exercicio(ano), configNaturezaDespesa(id, descricao), configNaturezaReceita(id, descricao), configOrganograma(id, descricao), configRecurso(id, descricao, nivelMinimo, permiteVinculoManualRecursoSuperavitFinanceiro, atualizarRecursoSuperavitFinanceiroAutomatico, emUso), configFuncional(id, descricao, emUso), id, estagioEfetivacaoRetencao, utilizaOrdemBaixa), entidade(databaseId, id, nome, cnpj, fusoHorario, uf, descricaoNatureza, codigoNatureza), organograma(tipoAdministracao(id, descricao, tipo, poder), configuracao(id, descricao), organogramaPai(id, numero, descricao, nivel, cnpj, site), id, numero, descricao, nivel, cnpj, site), natureza(configuracao(id, descricao), naturezaReceitaPai(id, numero, descricao, tipo, nivel, marcadores, lotesMarcadores), id, numero, descricao, tipo, nivel, marcadores, lotesMarcadores), id, numero, metaFinanceira, tipo, marcadores, lotesMarcadores), id";

  filtroReceitasTributacaoExercicio = "exercicio.ano = $parametros.ano.valor";
  dadosReceitasTributacaoExercicio = fonteReceitasTributacaoExercicio.busca(
    criterio: filtroReceitasTributacaoExercicio,
    campos: camposReceitaTributacao
  );

  // Mapa de lookup para traduzir a movimentação -> rubrica.
  // Não existe FK entre a receita do tributos e a natureza contábil: o vínculo é
  // feito por DESCRIÇÃO + TIPO. Chave: descricaoReceita(normalizada) + '|' + tipo.
  // Valor: rubrica (natureza.numero) + descrição exibida (natureza.descricao).
  mapaRubrica = [:];

  dadosReceitasTributacaoExercicio.each { r ->
    tipo = r.receitaTributacao?.tipo;

    // Ignora qualquer receita cujo tipo não seja um dos 4 relevantes.
    if (!(tipo in tiposValidos)) {
      return;
    }

    descReceita       = r.receitaTributacao?.descricao;
    rubrica           = r.receitaOrcamentaria?.natureza?.numero;
    descricaoNatureza = r.receitaOrcamentaria?.natureza?.descricao;

    // Exige rubrica e descrição NÃO vazias (numero em branco = sem rubrica válida -> cai no bloco "sem correspondência").
    if (descReceita?.trim() && rubrica?.trim()) {
      chaveMapa = descReceita.trim().toUpperCase() + '|' + tipo;
      if (!mapaRubrica.containsKey(chaveMapa)) {
        mapaRubrica[chaveMapa] = [
          rubrica           : formatarNatureza(rubrica, mascaraNaturezaReceita),
          descricaoNatureza : descricaoNatureza
        ];
      }
    }
  }

  // Cache: idReceita (tributos) -> descrição da receita já normalizada.
  cacheReceitaDescricao = [:];

  // Acumulador por RUBRICA. Cada coluna da movimentação (Saldo/Correção/Juros/
  // Multa) é roteada para a rubrica do TIPO correspondente, achada no mapa por
  // (descriçãoReceita + tipo). Uma mesma movimentação pode alimentar rubricas
  // diferentes (ex.: Principal recebe o Saldo; Multas e Juros recebe Juros/Multa).
  agrupadoRubrica = [:];

  // Receitas SEM correspondencia de rubrica, agrupadas pela descricao da receita
  // (bloco separado; entram no Total Geral para bater com o agrupamento por CREDITO).
  semCorrespondencia = [:];

  // Cria uma linha zerada do acumulador (com as colunas acumuladas e as de mês).
  novaLinhaRubrica = { numeroRubrica, descNatureza, flagSem, infoEntidade ->
    return [
      entidadeCodigo     : infoEntidade.entidadeCodigo,
      entidadeNome       : infoEntidade.entidadeNome,
      semEntidade        : infoEntidade.semEntidade,
      rubrica           : numeroRubrica,
      descricaoNatureza : descNatureza,
      semRubrica        : flagSem,
      valorSaldo        : 0.0,
      valorCorrecao     : 0.0,
      valorCorrecaoMes  : 0.0,
      valorJuros        : 0.0,
      valorJurosMes     : 0.0,
      valorMulta        : 0.0,
      valorMultaMes     : 0.0
    ];
  };

  dadosEncerramentoMensal.each { item ->
    idReceita = item.idReceita;

    // Descrição da receita do tributos (com cache), normalizada para o match.
    if (!cacheReceitaDescricao.containsKey(idReceita)) {
      rec = receitas.find { it.id == idReceita };
      cacheReceitaDescricao[idReceita] = (rec?.descricao != null) ? rec.descricao.trim() : null;
    }
    descReceita = cacheReceitaDescricao[idReceita];

    if (descReceita == null) {
      return;
    }

    // [ENTIDADE] Entidade do crédito; entra na chave para separar os valores por entidade.
    infoEntidade = resolverEntidade(item.idCreditoTributario);
    chaveEntidade = (infoEntidade.entidadeCodigo ?: '') + '|' + infoEntidade.semEntidade;

    // Cada tipo roteia para a rubrica correspondente (Saldo=DIVIDA_ATIVA_TRIBUTARIA, Correção=CORRECAO_..., Juros=JUROS_..., Multa=MULTA_...).
    // Correção/Juros/Multa levam TAMBÉM o valor "do mês" para a mesma rubrica.
    contribuicoes = [
      [tipo: 'DIVIDA_ATIVA_TRIBUTARIA',          valores: [[campo: 'valorSaldo',       valor: (item.valorSaldo       ?: 0.0)]]],
      [tipo: 'CORRECAO_DIVIDA_ATIVA_TRIBUTARIA', valores: [[campo: 'valorCorrecao',    valor: (item.valorCorrecao    ?: 0.0)],
                                                         [campo: 'valorCorrecaoMes', valor: (item.valorCorrecaoMes ?: 0.0)]]],
      [tipo: 'JUROS_DIVIDA_ATIVA_TRIBUTARIA',    valores: [[campo: 'valorJuros',       valor: (item.valorJuros       ?: 0.0)],
                                                         [campo: 'valorJurosMes',    valor: (item.valorJurosMes    ?: 0.0)]]],
      [tipo: 'MULTA_DIVIDA_ATIVA_TRIBUTARIA',    valores: [[campo: 'valorMulta',       valor: (item.valorMulta       ?: 0.0)],
                                                         [campo: 'valorMultaMes',    valor: (item.valorMultaMes    ?: 0.0)]]]
    ];

    contribuicoes.each { c ->
      // Ignora o tipo se todos os seus valores (acumulado e mês) forem zero.
      if (!c.valores.any { it.valor != 0.0 }) {
        return;
      }

      info = mapaRubrica[descReceita.toUpperCase() + '|' + c.tipo];

      alvo = null;
      if (info != null) {
        // COM correspondencia: soma na rubrica encontrada.
        chaveRubrica = chaveEntidade + '|' + info.rubrica;
        alvo = agrupadoRubrica[chaveRubrica];
        if (alvo == null) {
          alvo = novaLinhaRubrica(info.rubrica, info.descricaoNatureza, 'N', infoEntidade);
          agrupadoRubrica[chaveRubrica] = alvo;
        }
      } else {
        // SEM correspondencia: agrupa pela descricao da receita (bloco separado).
        chaveSem = chaveEntidade + '|' + descReceita;
        alvo = semCorrespondencia[chaveSem];
        if (alvo == null) {
          alvo = novaLinhaRubrica('', descReceita, 'S', infoEntidade);
          semCorrespondencia[chaveSem] = alvo;
        }
      }

      c.valores.each { v ->
        alvo[v.campo] = alvo[v.campo] + v.valor;
      }
    }
  }

  // Total de cada linha = Saldo + Correção + Juros + Multa.
  calcularTotal = { acc ->
    acc.total = (acc.valorSaldo    ?: 0.0) +
      (acc.valorCorrecao ?: 0.0) +
      (acc.valorJuros    ?: 0.0) +
      (acc.valorMulta    ?: 0.0);
  };

  // [ENTIDADE] Ordena por entidade e, dentro de cada entidade:
  //   1) Receitas SEM correspondencia primeiro, para o usuário ver logo o que ajustar.
  //   2) Rubricas COM correspondencia, ordenadas pelo numero da rubrica.
  linhasRubrica = [];
  linhasRubrica.addAll(semCorrespondencia.values());
  linhasRubrica.addAll(agrupadoRubrica.values());

  linhasRubrica
  .sort { a, b ->
    compararEntidade(a, b)
      ?: (b.semRubrica <=> a.semRubrica) // 'S' antes de 'N'
      ?: (a.rubrica <=> b.rubrica)
      ?: (a.descricaoNatureza <=> b.descricaoNatureza)
  }
  .each { acc ->
    calcularTotal(acc);
    acc.avisoSemCodigoTce = avisoSemCodigoTce; // [FILTRO_CODIGO_TCE]
    fonte.inserirLinha(acc);
  }

} else {
  // =========================================================================
  // AGRUPAMENTO POR CREDITO (comportamento original)
  // e POR CODIGO_TCE da receita (mesma lógica, muda só a chave e a ordenação)
  // =========================================================================

  porCodigoTce = (agrupamento == 'CODIGO_TCE'); // [CODIGO_TCE]

  // [CODIGO_TCE] Ordem numérica do código (sem código vai para o topo, para o usuário ver logo o que ajustar).
  ordemCodigoTce = { codigo ->
    return (codigo != null && Numeros.ehNumero(codigo)) ? Numeros.numero(codigo) : -1;
  };

  // Caches para evitar consultas repetidas na mesma API (performance)
  cacheCreditos = [:];   // idCreditoTributario -> [abreviatura, descricao]
  cacheReceitas = [:];   // idReceita           -> [abreviatura, descricao, codigoTce, codigoTceDescricao]

  // Acumulador por CRÉDITO + RECEITA (mesma receita em créditos diferentes soma separado)
  // ou, no modo CODIGO_TCE, por CÓDIGO TCE + RECEITA.
  agrupado = [:];

  dadosEncerramentoMensal.each { item ->
    idCredito = item.idCreditoTributario;
    idReceita = item.idReceita;

    // Consulta o crédito apenas na primeira vez que ele aparece
    if (!cacheCreditos.containsKey(idCredito)) {
      credito = fonteCreditoTributario.busca(criterio: "id = $idCredito", primeiro: true);
      cacheCreditos[idCredito] = [
        abreviatura: credito?.abreviatura,
        descricao  : credito?.descricao
      ];
    }

    if (!cacheReceitas.containsKey(idReceita)) {
      receita = receitas.find { it.id == idReceita };

      codigoTce = receita?.codigoTce;
      codigoTceDescricao = (ufMunicipio == 'SC') ? (mapCodigoTceReceitaSC[codigoTce] ?: codigoTce) : 
      					   (ufMunicipio == 'PR') ? (mapCodigoTceReceitaPR[codigoTce] ?: codigoTce) : codigoTce;

      cacheReceitas[idReceita] = [
        abreviatura       : receita?.abreviatura,
        descricao         : receita?.descricao,
        codigoTce         : codigoTce?.toString(),
        codigoTceDescricao: codigoTceDescricao?.toString()
      ];
    }

    infoCredito = cacheCreditos[idCredito];
    infoReceita = cacheReceitas[idReceita];

    // [CODIGO_TCE] No modo por código TCE, a mesma receita de créditos diferentes soma junto.
    if (porCodigoTce) {
      chave = (infoReceita.codigoTce ?: 'SEM_CODIGO') + '_' + idReceita.toString();
    } else {
      chave = idCredito.toString() + '_' + idReceita.toString();
    }

    // [ENTIDADE] A entidade entra na chave para separar os valores por entidade.
    infoEntidade = resolverEntidade(idCredito);
    chave = (infoEntidade.entidadeCodigo ?: '') + '|' + infoEntidade.semEntidade + '|' + chave;

    // Inicializa o acumulador da combinação crédito/receita, se necessário
    if (!agrupado.containsKey(chave)) {
      agrupado[chave] = [
        entidadeCodigo     : infoEntidade.entidadeCodigo,
        entidadeNome       : infoEntidade.entidadeNome,
        semEntidade        : infoEntidade.semEntidade,
        // [CODIGO_TCE] Por código TCE a linha pode juntar vários créditos: não leva o crédito.
        idCredito          : porCodigoTce ? null : idCredito,
        creditoAbreviatura : porCodigoTce ? null : infoCredito.abreviatura,
        creditoDescricao   : porCodigoTce ? null : infoCredito.descricao,
        idReceita          : idReceita,
        receitaAbreviatura : infoReceita.abreviatura,
        receitaDescricao   : infoReceita.descricao,
        codigoTce          : infoReceita.codigoTce,
        codigoTceDescricao : infoReceita.codigoTceDescricao,
        valorInscrito       : 0.0,
        valorSaldo         : 0.0,
        valorCorrecao      : 0.0,
        valorCorrecaoMes   : 0.0,
        valorJuros         : 0.0,
        valorJurosMes      : 0.0,
        valorMulta         : 0.0,
        valorMultaMes      : 0.0
      ];
    }

    // Acumula os valores da linha na respectiva receita
    acc = agrupado[chave];
    acc.valorInscrito     += (item.valorInscrito     ?: 0.0);
    acc.valorSaldo       += (item.valorSaldo       ?: 0.0);
    acc.valorCorrecao    += (item.valorCorrecao    ?: 0.0);
    acc.valorCorrecaoMes += (item.valorCorrecaoMes ?: 0.0);
    acc.valorJuros       += (item.valorJuros       ?: 0.0);
    acc.valorJurosMes    += (item.valorJurosMes    ?: 0.0);
    acc.valorMulta       += (item.valorMulta       ?: 0.0);
    acc.valorMultaMes    += (item.valorMultaMes    ?: 0.0);
  }

  // Insere ordenado por crédito e depois por receita (ou por código TCE e depois receita).
  // IMPORTANTE: o relatório agrupa por idCredito (ou codigoTce), e o JasperReports só
  // mantém o grupo unificado se TODAS as linhas do mesmo grupo estiverem contíguas.
  // Total da receita = Saldo (A) + Acréscimos Acumulados (B): valorCorrecao + valorJuros + valorMulta
  agrupado.values()
  .sort { a, b ->
    // [ENTIDADE] Primeiro separa por entidade (sem entidade no topo).
    cmpEntidade = compararEntidade(a, b);
    if (cmpEntidade != 0) {
      return cmpEntidade;
    }
    if (porCodigoTce) { // [CODIGO_TCE]
      return (ordemCodigoTce(a.codigoTce) <=> ordemCodigoTce(b.codigoTce))
        ?: (a.codigoTce          <=> b.codigoTce)
        ?: (a.receitaAbreviatura <=> b.receitaAbreviatura)
        ?: (a.idReceita          <=> b.idReceita);
    }
    return (a.creditoAbreviatura <=> b.creditoAbreviatura)
      ?: (a.creditoDescricao <=> b.creditoDescricao)
      ?: (a.idCredito         <=> b.idCredito)
      ?: (a.receitaAbreviatura <=> b.receitaAbreviatura);
  }
  .each { acc ->
    acc.total = (acc.valorSaldo    ?: 0.0) +
      (acc.valorCorrecao ?: 0.0) +
      (acc.valorJuros    ?: 0.0) +
      (acc.valorMulta    ?: 0.0);
    acc.avisoSemCodigoTce = avisoSemCodigoTce; // [FILTRO_CODIGO_TCE]
    fonte.inserirLinha(acc);
  }
}

retornar fonte;

// =========================================================================
// FUNÇÕES
// =========================================================================

// [CODIGO_TCE] Normaliza o código TCE da receita para comparar e agrupar:
// remove espaços, tira zeros à esquerda quando numérico ("01" -> "1")
// e devolve null quando vazio ("" ou só espaços = sem código).
def normalizarCodigoTce(codigo) {
  def texto = codigo?.toString()?.trim();
  if (!texto) {
    return null;
  }
  return Numeros.ehNumero(texto) ? Numeros.numero(texto).toString() : texto;
}

// [MASCARA] Busca a máscara da natureza da receita configurada no Contábil para o exercício.
// Devolve uma lista de níveis em ordem: [[digitos: 1, separador: '.'], [digitos: 1, separador: '.'], ...]
// Lista vazia = sem configuração (a natureza sai sem formatação).
def buscarMascaraNaturezaReceita(ano) {
  def parametroOrcamentario = Dados.contabilidade.v1.parametrosOrcamentarios.busca(
    campos  : "configNaturezaReceita(id)",
    criterio: "exercicio.ano = $ano",
    primeiro: true
  );

  def idConfigNaturezaReceita = parametroOrcamentario?.configNaturezaReceita?.id;
  if (idConfigNaturezaReceita == null) {
    return [];
  }

  def mascara = [];
  Dados.contabilidade.v1.nivelNaturezaReceita.busca(
    campos   : "separador, digitos",
    criterio : "configuracao.id = $idConfigNaturezaReceita",
    ordenacao: "nivel asc"
  ).each { nivel ->
    mascara << [digitos: (nivel.digitos ?: 0).intValue(), separador: (nivel.separador ?: '')];
  }
  return mascara;
}

// [MASCARA] Formata o número da natureza com a máscara (ex.: "1112500100" -> "1.1.1.2.50.0.1.00").
// O separador de cada nível vai antes dos dígitos daquele nível.
// Se o número for menor que a máscara, formata só até onde houver dígitos.
def formatarNatureza(numero, mascara) {
  if (!numero || !mascara) {
    return numero;
  }

  def digitos = numero.toString().replaceAll(/\D/, '');
  def formatado = '';
  def inicio = 0;

  mascara.each { nivel ->
    if (inicio >= digitos.length() || nivel.digitos <= 0) {
      return;
    }
    def fim = Math.min(inicio + nivel.digitos, digitos.length());
    formatado += (formatado ? nivel.separador : '') + digitos.substring(inicio, fim);
    inicio = fim;
  }

  return formatado;
}
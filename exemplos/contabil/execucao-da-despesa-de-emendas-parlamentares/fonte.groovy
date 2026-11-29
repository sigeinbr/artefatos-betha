// =============================================================================
// EMENDAS PARLAMENTARES - EXECUCAO DA DESPESA (planilha C.1)
// Notificacao 001/2026 TCMPA - Acao 12 Rede Integrar - Anexo II, Tabela II.2
// =============================================================================
//
// REGRA DE NEGOCIO (confirmada com o usuario em 10/10/2026)
//   - O RECURSO E O PILOTO. Entra todo empenho cujo recursoVinculo.recurso
//     tem CO de emenda federal nas posicoes 5-8 do numero:
//        3110 3111 individual | 3120 3121 bancada | 3130 comissao | 3140 relator
//     Fora: 3101 (calamidade, nao e emenda) e 32xx (emenda estadual).
//   - O empenho e lido pelo recurso E pelo desdobramento do recurso
//     (recursoVinculoDetalhamento). Se a emenda estiver no desdobramento, a
//     linha usa o desdobramento (12/10/2026, caso KENISTOM INCREMENTO PAP).
//   - A emenda vinculada ao recurso (cadastro de emendas) e so
//     enriquecimento: se o recurso nao tiver emenda, a linha entra igual.
//   - Uma linha por empenho, com as liquidacoes e os pagamentos dele.
//   - Empenhos do exercicio inicial em diante + empenhos de anos anteriores
//     que tiveram movimento no periodo (restos a pagar). Busca limitada aos
//     exercicios (ano inicial - 5) a ano final (12/11/2026, ANOS_RP).
//   - Todo valor e LIQUIDO de anulacao. Liquidado e pago saem dos DOCUMENTOS
//     (pago BRUTO de retencoes). A movimentacao (baixado + RP pagos) e o pago
//     LIQUIDO: a diferenca vai na coluna conferencia como retencao.
//   - Todas as entidades (Prefeitura, FMS, secretarias), salvo filtro.
//
// O QUE FOI PROVADO EM ALTAMIRA (zz_diag_emendas_betha v1, v2, v3)
//   NUMERO DO RECURSO = E FFF CCCC DDDDDD (14 digitos)
//     E = 1 exercicio corrente / 2 exercicios anteriores
//     FFF = fonte, CCCC = CO, DDDDDD = detalhamento
//   recurso sem emenda devolve emenda:[id:0], NAO nulo -> testar id != 0.
//   empenhos.recursoVinculo.recurso.id in (...) e criterio aceito.
//   No v3: 266 empenhos nesses recursos, R$ 17.716.101,27 empenhado bruto.
//
// CAMPOS NAO PROVADOS NESTE WORKSPACE
//   Conta debitada, forma de pagamento, CNPJ da entidade, CPF/CNPJ do credor,
//   funcional programatica e processo no empenho direto: cada um e TESTADO
//   na execucao. O que nao passar sai como "nao informado" e o log diz qual.
//   Criterios por empenho.id / liquidacao.id / pagamento.id tem plano B pelo
//   criterio de entidade, que ja e provado (fonte contas a pagar).
//
// AUTOCONFERENCIA
//   Liquidado e pago sao calculados por dois caminhos independentes:
//   movimentacaoContabilEmpenho (totais) x documentos (liquidacoes e
//   pagamentos menos anulacoes). Divergencia vai na coluna "conferencia" e
//   no log como AVISO.
//
// PARAMETROS (todos opcionais)
//   p_entidadeId  entidades, selecao multipla (vazio = todas) - mesmo
//                 cadastro do p_entidadeId da fonte contas a pagar
//   emenda        lista de emendas (devolve o id), selecao unica ou multipla
//                 (vazio = todas). Fica so o recurso vinculado a emenda.
//   p_dataIni     tipo Data - inicio do periodo (vazio = 01/01/2025)
//   p_dataFim     tipo Data - fim do periodo    (vazio = hoje)
//   Periodo (12/10/2026): entra empenho com DATA no periodo + empenho
//   anterior com movimento no periodo. Liquidacoes e pagamentos da linha sao
//   os do empenho ate a data final (acumulado, nao so os da janela).
//   No PDF cada entidade comeca em pagina nova, com subtotal proprio.
// =============================================================================

try {

  imprimir "==================================================================";
  imprimir "EMENDAS - EXECUCAO DA DESPESA (C.1)";
  imprimir "==================================================================";

  COS_EMENDA = ["3110", "3111", "3120", "3121", "3130", "3140"];

  txt = { v -> (v == null || ("" + v) == "null") ? "" : ("" + v) };
  val0 = { v -> (v == null) ? 0.0 : v };
  arred = { v -> Numeros.arredonda(val0(v), 2) };
  // valor em texto no padrao brasileiro: 122301.6 -> 122.301,60
  brl = { v ->
    nB = Numeros.arredonda(val0(v), 2);
    negB = (nB < 0);
    if (negB) { nB = 0 - nB; }
    sB = "" + nB;
    pB = sB.indexOf(".");
    intB = (pB < 0) ? sB : sB.substring(0, pB);
    decB = (pB < 0) ? "" : sB.substring(pB + 1);
    decB = (decB + "00").substring(0, 2);
    milB = "";
    (1..6).each { iB ->
      if (intB.length() > 3) {
        milB = "." + intB.substring(intB.length() - 3) + milB;
        intB = intB.substring(0, intB.length() - 3);
      }
    };
    (negB ? "-" : "") + intB + milB + "," + decB
  };
  // primeira sequencia de digitos com o tamanho pedido (12 = codigo federal
  // da emenda, 8 = codigo sem o ano, ex. "BANCADA 71150002")
  acharCodigo = { textoC, tamC ->
    sC = txt(textoC) + " ";
    runC = "";
    achadoC = "";
    (0..(sC.length() - 1)).each { iC ->
      chC = sC.substring(iC, iC + 1);
      if ("0123456789".indexOf(chC) >= 0) {
        runC = runC + chC;
      } else {
        if (achadoC == "" && runC.length() == tamC) { achadoC = runC; }
        runC = "";
      }
    };
    achadoC
  };
  // campo adicional vazio chega como mapa vazio ("[:]") - trata como vazio
  txtAdic = { v ->
    sA = txt(v);
    (sA == "[:]" || sA.startsWith("[")) ? "" : sA
  };
  so_digitos = { v ->
    sD = txt(v);
    outD = "";
    (0..(sD.length() - 1)).each { iD -> chD = sD.substring(iD, iD + 1); if ("0123456789".indexOf(chD) >= 0) { outD = outD + chD; } };
    outD
  };
  fmtDoc = { v ->
    dg = so_digitos(v);
    if (dg.length() == 14) { return dg.substring(0, 2) + "." + dg.substring(2, 5) + "." + dg.substring(5, 8) + "/" + dg.substring(8, 12) + "-" + dg.substring(12, 14); }
    if (dg.length() == 11) { return dg.substring(0, 3) + "." + dg.substring(3, 6) + "." + dg.substring(6, 9) + "-" + dg.substring(9, 11); }
    return txt(v);
  };
  // natureza 33903999000000 -> 3.3.90.39.99 (zeros finais do desdobramento fora)
  fmtNat = { v ->
    dn = so_digitos(v);
    if (dn.length() < 8) { return txt(v); }
    outN = dn.substring(0, 1) + "." + dn.substring(1, 2) + "." + dn.substring(2, 4) + "." + dn.substring(4, 6) + "." + dn.substring(6, 8);
    restoN = dn.substring(8);
    if (restoN.length() >= 2 && restoN.substring(0, 2) != "00") { outN = outN + "." + restoN.substring(0, 2); }
    return outN;
  };
  // plano de acao (proposta FNS) 36000743474202600 -> 36000.743474/2026-00
  fmtPlano = { v ->
    sPl = txt(v);
    dPl = "";
    (0..(sPl.length() - 1)).each { iPl -> chPl = sPl.substring(iPl, iPl + 1); if ("0123456789".indexOf(chPl) >= 0) { dPl = dPl + chPl; } };
    if (dPl.length() == 17) { return dPl.substring(0, 5) + "." + dPl.substring(5, 11) + "/" + dPl.substring(11, 15) + "-" + dPl.substring(15, 17); }
    return sPl;
  };
  dataBr = { d -> (d == null) ? "" : d.formatar('dd/MM/yyyy') };
  dataIso = { d -> (d == null) ? "" : d.formatar('yyyy-MM-dd') };
  testarCampo = { fonteT, campoT ->
    okT = false;
    try {
      fonteT.busca(campos: "id, " + campoT, primeiro: true);
      okT = true;
    } catch (eT) {
      okT = false;
    }
    return okT;
  };

  // ---------------------------------------------------------------------------
  // PARAMETROS
  // ---------------------------------------------------------------------------
  p_ent = null;
  try { p_ent = parametros.p_entidadeId?.selecionados?.valor; } catch (eP1) { p_ent = null; }
  if (p_ent == null) { try { p_ent = parametros.p_entidadeId?.selecionado?.valor; } catch (eP2) { p_ent = null; } }
  if (p_ent == null) { try { p_ent = parametros.p_entidadeId?.valor; } catch (eP3) { p_ent = null; } }
  entFiltro = "";
  if (p_ent != null) {
    entFiltro = ("" + p_ent).expressao(~/[\[\] ]/).substituirPor("");
    if (entFiltro == "null") { entFiltro = ""; }
  }

  dataIniStr = "2025-01-01";
  try {
    dPi = parametros.p_dataIni?.valor;
    if (dPi != null) { dataIniStr = dPi.format("yyyy-MM-dd"); }
  } catch (eP4) { dataIniStr = "2025-01-01"; }

  dataFimStr = Datas.formatar(Datas.hoje(), "yyyy-MM-dd");
  try {
    dPf = parametros.p_dataFim?.valor;
    if (dPf != null) { dataFimStr = dPf.format("yyyy-MM-dd"); }
  } catch (eP5) { dataFimStr = Datas.formatar(Datas.hoje(), "yyyy-MM-dd"); }

  if (dataIniStr > dataFimStr) {
    suspender("\n[ERRO] - A data inicial deve ser menor ou igual a data final.");
  }
  anoIni = Integer.valueOf(dataIniStr.substring(0, 4));
  anoFim = Integer.valueOf(dataFimStr.substring(0, 4));
  periodoTxt = dataIniStr.substring(8, 10) + "/" + dataIniStr.substring(5, 7) + "/" + dataIniStr.substring(0, 4);
  periodoTxt = periodoTxt + " a " + dataFimStr.substring(8, 10) + "/" + dataFimStr.substring(5, 7) + "/" + dataFimStr.substring(0, 4);

  imprimir "DEBUG: entidades = " + (entFiltro == "" ? "TODAS" : entFiltro);
  imprimir "DEBUG: periodo   = " + dataIniStr + " a " + dataFimStr;

  // FILTRO DE EMENDA (16/10/2026): parametro "emenda" (lista de emendas que
  // devolve o id). Vazio = todas. Ficam so os recursos vinculados a emenda
  // escolhida; empenhos, documentos e tesouraria seguem esses recursos.
  p_em = null;
  try { p_em = parametros.emenda?.selecionados?.valor; } catch (eE1) { p_em = null; }
  if (p_em == null) { try { p_em = parametros.emenda?.selecionado?.valor; } catch (eE2) { p_em = null; } }
  if (p_em == null) { try { p_em = parametros.emenda?.valor; } catch (eE3) { p_em = null; } }
  emFiltro = "";
  if (p_em != null) { emFiltro = txt(p_em).expressao(~/[^0-9,]/).substituirPor(""); }
  filtroEmBusca = "," + emFiltro + ",";
  imprimir "DEBUG: emenda    = " + (emFiltro == "" ? "TODAS" : "id " + emFiltro) + " (recebido: " + txt(p_em).take(80) + ")";
  imprimir "DEBUG: formato BR = " + brl(122301.6) + " | " + brl(3497.21) + " | " + brl(1234567.891) + " | " + brl(0.5) + " | " + brl(-70717.4);

  // ---------------------------------------------------------------------------
  // 1) RECURSOS DE EMENDA (o piloto)
  // ---------------------------------------------------------------------------
  camposRec = "id, numero, descricao, emenda(id, descricao, modalidade, transferenciaEspecial, valorPrevisto, situacao, numeroPlanoAcao, numeroCadastro, beneficiario(id, nome))";
  recursos = [:];

  // ano de cada emenda (emendas.exercicio(ano) provado no diag v2)
  anoEmenda = [:];
  try {
    for (em in Dados.contabilidade.v1.emendas.busca(campos: "id, exercicio(ano)")) { anoEmenda["" + em.id] = txt(em?.exercicio?.ano); }
  } catch (eAno) { imprimir "AVISO: ano da emenda nao lido (" + eAno.toString().take(100) + ")"; }
  for (r in Dados.contabilidade.v1.recursos.busca(campos: camposRec)) {
    numR = txt(r?.numero);
    if (numR.length() < 8) { continue; }
    coR = numR.substring(4, 8);
    if (!(coR in COS_EMENDA)) { continue; }

    temEmenda = (r?.emenda?.id != null && ("" + r.emenda.id) != "0");
    // filtro de emenda: recurso sem emenda ou de outra emenda fica de fora
    if (emFiltro != "" && (!temEmenda || filtroEmBusca.indexOf("," + r.emenda.id + ",") < 0)) { continue; }

    tipoR = "";
    if (coR == "3110" || coR == "3111") {
      tipoR = "RP6 - individual";
      if (temEmenda) {
        if (r.emenda.transferenciaEspecial == true) {
          tipoR = "RP6 - transferencia especial";
        } else {
          tipoR = "RP6 - finalidade definida";
        }
      }
    }
    if (coR == "3120" || coR == "3121") { tipoR = "RP7 - bancada"; }
    if (coR == "3130") { tipoR = "RP8 - comissao"; }
    if (coR == "3140") { tipoR = "RP9 - relator"; }

    // Identificacao da emenda (Tabela II.1/II.2: numero, autor, ano).
    // Ordem do numero: numeroCadastro da emenda (ver abaixo); senao 12 digitos
    // na descricao da emenda ou do recurso; senao 8 digitos (ex. "BANCADA
    // 71150002") prefixados com o ano.
    // Autor: descricao do recurso "EMENDA PARLAMENTAR - <AUTOR>".
    anoEm = (temEmenda ? txt(anoEmenda["" + r.emenda.id]) : "");
    codEm = "";
    // NUMERO DA EMENDA (diag v6, 15/10/2026 - TCM acusou a falta): o cadastro
    // tem emendas.numeroCadastro = "44040003 - KENISTOM" (codigo de 8 digitos +
    // autor). Codigo federal de 12 digitos = ano + 8 digitos (202644040003).
    // Emendas municipais vem "001", "003"... e saem como estao.
    cadEm = (temEmenda ? txt(r.emenda?.numeroCadastro).trim() : "");
    if (cadEm == "0" || cadEm == "[:]") { cadEm = ""; }
    numCadEm = cadEm;
    autorCadEm = "";
    pCad = cadEm.indexOf(" - ");
    if (pCad > 0) { numCadEm = cadEm.substring(0, pCad).trim(); autorCadEm = cadEm.substring(pCad + 3).trim(); }
    if (numCadEm != "") {
      soNumCad = (numCadEm.expressao(~/[0-9]/).substituirPor("") == "");
      codEm = (soNumCad && numCadEm.length() == 8 && anoEm != "") ? anoEm + numCadEm : numCadEm;
    }
    if (codEm == "" && temEmenda) { codEm = acharCodigo(r.emenda?.descricao, 12); }
    if (codEm == "") { codEm = acharCodigo(r?.descricao, 12); }
    if (codEm == "" && anoEm != "") {
      cod8 = acharCodigo(r?.descricao, 8);
      if (cod8 == "" && temEmenda) { cod8 = acharCodigo(r.emenda?.descricao, 8); }
      if (cod8 != "") { codEm = anoEm + cod8; }
    }
    descRec = txt(r?.descricao);
    autorEm = "";
    pAut = descRec.indexOf(" - ");
    if (descRec.toUpperCase().startsWith("EMENDA PARLAMENTAR") && pAut > 0) { autorEm = descRec.substring(pAut + 3); }
    // autor: descricao do recurso (nome completo); senao o do numeroCadastro
    if (autorEm == "" && autorCadEm != "") { autorEm = autorCadEm; }
    planoEm = (temEmenda ? txt(r.emenda?.numeroPlanoAcao) : "");
    if (planoEm == "0" || planoEm == "[:]") { planoEm = ""; }
    identEm = "";
    if (temEmenda || codEm != "") {
      identEm = "";
      if (codEm != "") { identEm = "Emenda n " + codEm; }
      if (planoEm != "") { identEm = (identEm == "" ? "" : identEm + " - ") + "Plano de acao n " + fmtPlano(planoEm); }
      if (identEm == "") { identEm = "Emenda n (numero nao cadastrado)"; }
      if (autorEm != "") { identEm = identEm + " - autor: " + autorEm; }
      if (anoEm != "") { identEm = identEm + " - ano " + anoEm; }
      if (temEmenda) { identEm = identEm + " - " + txt(r.emenda?.descricao) + " (" + txt(r.emenda?.modalidade?.description) + ")"; }
    }

    recursos["" + r.id] = [
      identEmenda     : identEm,
      codigoEmenda    : codEm,
      numero          : numR,
      descricao       : txt(r?.descricao),
      fonte           : numR.substring(1, 4),
      co              : coR,
      origemRec       : (numR.substring(0, 1) == "2" ? "exercicios anteriores" : "exercicio corrente"),
      tipologia       : tipoR,
      temEmenda       : temEmenda,
      emendaDescricao : (temEmenda ? txt(r.emenda?.descricao) : ""),
      emendaModalidade: (temEmenda ? txt(r.emenda?.modalidade?.description) : ""),
      emendaPrevisto  : (temEmenda ? val0(r.emenda?.valorPrevisto) : 0.0),
      emendaSituacao  : (temEmenda ? txt(r.emenda?.situacao) : ""),
      emendaBenef     : (temEmenda ? txt(r.emenda?.beneficiario?.nome) : ""),
      emendaId        : (temEmenda ? ("" + r.emenda.id) : "")
    ];
  }
  imprimir "DEBUG: recursos com CO de emenda: " + recursos.size();
  if (emFiltro != "" && recursos.size() == 0) {
    suspender("\nA emenda escolhida (id " + emFiltro + ") nao esta vinculada a nenhum recurso com CO de emenda (3110 a 3140).");
  }
  recursos.each { kRi, vRi ->
    if (vRi.identEmenda != "") { imprimir "EMENDA: recurso " + vRi.numero + " -> " + vRi.identEmenda; }
  };
  if (recursos.size() == 0) {
    suspender("\n[ERRO] - Nenhum recurso com CO de emenda (3110 a 3140) no cadastro de recursos.");
  }

  // ---------------------------------------------------------------------------
  // 2) EMPENHOS DESSES RECURSOS
  // ---------------------------------------------------------------------------
  fonteEmp = Dados.contabilidade.v1.empenhos;

  CREDOR_DOC = "credor(id, nome, tipo, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)))";
  campoEntidade = "entidade(id, nome)";
  if (testarCampo(fonteEmp, "entidade(id, nome, cnpj)")) { campoEntidade = "entidade(id, nome, cnpj)"; }
  campoCredor = "credor(id, nome)";
  if (testarCampo(fonteEmp, CREDOR_DOC)) { campoCredor = CREDOR_DOC; }
  campoNatureza = "natureza(numero)";
  if (testarCampo(fonteEmp, "natureza(numero, descricao)")) { campoNatureza = "natureza(numero, descricao)"; }

  // O empenho tem o recurso (fonte) e o DESDOBRAMENTO dele. A emenda pode
  // estar vinculada so no desdobramento (ex. 1.500.3110 -> desdobramento com
  // "Emenda: 44040003 - KENISTOM/2026 - INCREMENTO PAP"). Os dois caminhos
  // foram aceitos como criterio no zz_diag v3.
  camposEmp = "id, exercicio.ano, numeroCadastro.numero, data, valor, recursoVinculo.recurso(id, numero), recursoVinculoDetalhamento.recurso(id, numero), ";
  camposEmp = camposEmp + campoEntidade + ", " + campoCredor + ", " + campoNatureza;

  opcEmp = [:];
  [
    ["tipo", "tipo"],
    ["especificacao", "especificacao"],
    ["funcao", "despesa.funcao.numero"],
    ["subfuncao", "despesa.subfuncao.numero"],
    ["programa", "despesa.programa.numero"],
    ["acao", "despesa.acao(numero, descricao)"],
    ["natDespesa", "despesa.natureza.numero"],
    ["processo", "processoAdministrativo(numeroProcesso, anoProcesso)"],
    // processo no CAMPO ADICIONAL do empenho (usuario; provado na fonte contas
    // a pagar: 4670/4762 preenchidos). processoAdministrativo vem 0/0.
    ["procAdic", "camposAdicionais(padrao(numeroprocesso, anoprocesso))"]
  ].each { par ->
    if (testarCampo(fonteEmp, par[1])) {
      camposEmp = camposEmp + ", " + par[1];
      opcEmp[par[0]] = true;
    } else {
      imprimir "AVISO: empenhos nao aceita '" + par[1] + "' - coluna sai como nao informado";
    }
  };
  imprimir "DEBUG: entidade=" + campoEntidade + " | credor=" + campoCredor + " | natureza=" + campoNatureza;

  // FILTRO DE ANO (12/11/2026): so empenhos do ano final do periodo e dos
  // ANOS_RP anos antes do ano inicial (restos a pagar). Sem isso a busca lia
  // todos os anos e estourava o tempo em municipio grande (Resende).
  ANOS_RP = 5;
  anoMinEmp = anoIni - ANOS_RP;
  imprimir "DEBUG: empenhos dos exercicios " + anoMinEmp + " a " + anoFim;
  empenhos = [:];
  idsRec = recursos.keySet().collect { it };
  qtdPorCaminho = [:];
  ["recursoVinculo.recurso.id", "recursoVinculoDetalhamento.recurso.id"].each { caminhoE ->
    qtdC = 0;
    for (loteR in idsRec.collate(200)) {
      critE = caminhoE + " in (" + loteR.join(", ") + ")";
      if (entFiltro != "") { critE = critE + " and entidade.id in (" + entFiltro + ")"; }
      critE = critE + " and exercicio.ano >= " + anoMinEmp + " and exercicio.ano <= " + anoFim;
      for (e in fonteEmp.busca(campos: camposEmp, criterio: critE)) {
        qtdC = qtdC + 1;
        empenhos["" + e.id] = e;
      }
    }
    qtdPorCaminho[caminhoE] = qtdC;
  };
  imprimir "DEBUG: empenhos pelo recurso: " + qtdPorCaminho["recursoVinculo.recurso.id"] + " | pelo desdobramento: " + qtdPorCaminho["recursoVinculoDetalhamento.recurso.id"];
  imprimir "DEBUG: empenhos nesses recursos (" + anoMinEmp + " a " + anoFim + ", sem repetir): " + empenhos.size();
  if (empenhos.size() == 0) {
    suspender("\nNao ha empenhos com recursos de emenda para os filtros informados.");
  }

  // ---------------------------------------------------------------------------
  // 3) MOVIMENTACAO (totais) - por dataMovimentacao, ate o fim do periodo
  // ---------------------------------------------------------------------------
  fonteMov = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
  camposMov = "dataMovimentacao, empenho.id, valorEmpenhadoBruto, valorEmpenhadoAnulado, ";
  camposMov = camposMov + "valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, ";
  camposMov = camposMov + "valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados, ";
  camposMov = camposMov + "valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados";

  mov = [:];
  idsEmpTodos = empenhos.keySet().collect { it };
  for (loteM in idsEmpTodos.collate(200)) {
    critM = "empenho.id in (" + loteM.join(", ") + ") and dataMovimentacao <= " + dataFimStr;
    for (m in fonteMov.busca(campos: camposMov, criterio: critM)) {
      kE = "" + m.empenho.id;
      ac = mov[kE];
      if (ac == null) {
        ac = [emp: 0.0, empAnul: 0.0, liq: 0.0, pag: 0.0, bx: 0.0, rp: 0.0, empAte: 0.0, liqAte: 0.0, pagAte: 0.0, janela: false];
        mov[kE] = ac;
      }
      dM = dataIso(m.dataMovimentacao);
      vE = val0(m.valorEmpenhadoBruto) - val0(m.valorEmpenhadoAnulado);
      vL = val0(m.valorLiquidadoBruto) - val0(m.valorLiquidadoAnulado);
      vB = val0(m.valorBaixadoBruto) - val0(m.valorBaixadoAnulado);
      vRP = val0(m.valorPagoRestosPagarProcessados) - val0(m.valorPagoAnuladoRestosPagarProcessados);
      vRP = vRP + val0(m.valorPagoRestosPagarNaoProcessados) - val0(m.valorPagoAnuladoRestosPagarNaoProcessados);
      vP = vB + vRP;

      ac.emp = ac.emp + vE;
      ac.empAnul = ac.empAnul + val0(m.valorEmpenhadoAnulado);
      ac.liq = ac.liq + vL;
      ac.pag = ac.pag + vP;
      ac.bx = ac.bx + vB;
      ac.rp = ac.rp + vRP;

      fimAnoEmp = "" + empenhos[kE]?.exercicio?.ano + "-12-31";
      if (dM <= fimAnoEmp) {
        ac.empAte = ac.empAte + vE;
        ac.liqAte = ac.liqAte + vL;
        ac.pagAte = ac.pagAte + vB;
      }
      if (dM >= dataIniStr && (vE != 0 || vL != 0 || vP != 0)) { ac.janela = true; }
    }
  }

  // Fica: empenho com DATA dentro do periodo, ou empenho anterior ao periodo
  // com movimento (empenho/liquidacao/pagamento/anulacao) dentro dele - resto a
  // pagar ou empenho do ano que so liquidou/pagou no periodo. Empenho com data
  // depois do fim do periodo nao entra.
  manter = [:];
  empenhos.each { kE2, e2 ->
    dE2 = dataIso(e2?.data);
    ac2 = mov[kE2];
    if (dE2 >= dataIniStr && dE2 <= dataFimStr) { manter[kE2] = e2; }
    if (dE2 < dataIniStr && ac2 != null && ac2.janela == true) { manter[kE2] = e2; }
  };
  imprimir "DEBUG: empenhos no escopo (data no periodo " + periodoTxt + " + anteriores com movimento no periodo): " + manter.size();
  if (manter.size() == 0) {
    suspender("\nNao ha empenhos com recursos de emenda no periodo informado.");
  }
  idsEmp = manter.keySet().collect { it };
  entsEmp = manter.values().collect { "" + it.entidade.id }.unique();

  // ---------------------------------------------------------------------------
  // 4) LIQUIDACOES e anulacoes
  // ---------------------------------------------------------------------------
  fonteLiq = Dados.contabilidade.v1.liquidacoesEmpenhos;
  camposLiq = "id, numeroCadastro.numero, data, valor, empenho(id)";
  liqIndex = [:];
  registrarLiq = { l ->
    kEl = "" + l?.empenho?.id;
    if (manter[kEl] != null && dataIso(l?.data) <= dataFimStr) {
      liqIndex["" + l.id] = [kE: kEl, numero: txt(l?.numeroCadastro?.numero), data: l?.data, valor: val0(l?.valor), anulado: 0.0];
    }
  };
  try {
    for (loteL in idsEmp.collate(200)) {
      for (l in fonteLiq.busca(campos: camposLiq, criterio: "empenho.id in (" + loteL.join(", ") + ")")) { registrarLiq(l); }
    }
    imprimir "DEBUG: liquidacoes por empenho.id: " + liqIndex.size();
  } catch (eL1) {
    imprimir "AVISO: liquidacoesEmpenhos recusou empenho.id (" + eL1.toString().take(120) + ") - lendo por entidade";
    liqIndex = [:];
    for (l in fonteLiq.busca(campos: camposLiq, criterio: "entidade.id in (" + entsEmp.join(", ") + ") and data <= " + dataFimStr)) { registrarLiq(l); }
    imprimir "DEBUG: liquidacoes por entidade: " + liqIndex.size();
  }

  fonteAnlLiq = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
  camposAnlLiq = "id, anulacao(id, valor, data), liquidacao(id)";
  somarAnlLiq = { a ->
    kL = "" + a?.liquidacao?.id;
    if (liqIndex[kL] != null && dataIso(a?.anulacao?.data) <= dataFimStr) { liqIndex[kL].anulado = liqIndex[kL].anulado + val0(a?.anulacao?.valor); }
  };
  idsLiq = liqIndex.keySet().collect { it };
  if (idsLiq.size() > 0) {
    try {
      for (loteAL in idsLiq.collate(200)) {
        for (a in fonteAnlLiq.busca(campos: camposAnlLiq, criterio: "liquidacao.id in (" + loteAL.join(", ") + ")")) { somarAnlLiq(a); }
      }
    } catch (eL2) {
      imprimir "AVISO: anulacoes de liquidacao recusou liquidacao.id - lendo por entidade";
      liqIndex.each { kz, vz -> vz.anulado = 0.0; };
      for (a in fonteAnlLiq.busca(campos: camposAnlLiq, criterio: "liquidacao.entidade.id in (" + entsEmp.join(", ") + ")")) { somarAnlLiq(a); }
    }
  }

  // ---------------------------------------------------------------------------
  // 5) PAGAMENTOS e anulacoes (conta e forma testadas aqui)
  // ---------------------------------------------------------------------------
  fontePag = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
  camposPag = "id, liquidacao(id), pagamento(id, data, numeroCadastro.numero), valor";

  campoConta = "";
  ["pagamento.contaBancariaEntidade(id, descricao)", "pagamento.contaBancariaEntidade(id)", "contaBancariaEntidade(id)", "pagamento.contaBancaria(id)"].each { c ->
    if (campoConta == "" && testarCampo(fontePag, c)) { campoConta = c; }
  };
  if (campoConta != "") { camposPag = camposPag + ", " + campoConta; } else { imprimir "DEBUG: conta nao vem em pagamentosVinculosLiquidacoes - lida em pagamentosEmpenhos.baixa (5b)"; }

  campoForma = "";
  ["pagamento.formaPagamento", "pagamento.tipoPagamento", "pagamento.tipo", "pagamento.meioPagamento"].each { c ->
    if (campoForma == "" && testarCampo(fontePag, c)) { campoForma = c; }
  };
  if (campoForma != "") { camposPag = camposPag + ", " + campoForma; } else { imprimir "DEBUG: forma nao vem em pagamentosVinculosLiquidacoes - lida na tesouraria (5b)"; }
  imprimir "DEBUG: conta=" + (campoConta == "" ? "(nenhum)" : campoConta) + " | forma=" + (campoForma == "" ? "(nenhum)" : campoForma);

  pagIndex = [:];
  registrarPag = { p ->
    kLp = "" + p?.liquidacao?.id;
    liqP = liqIndex[kLp];
    if (liqP != null && dataIso(p?.pagamento?.data) <= dataFimStr) {
      kPg = "" + p?.pagamento?.id;
      contaP = "";
      if (campoConta == "pagamento.contaBancariaEntidade(id, descricao)") {
        contaP = txt(p?.pagamento?.contaBancariaEntidade?.descricao);
        if (contaP == "") { contaP = "conta id " + txt(p?.pagamento?.contaBancariaEntidade?.id); }
      }
      if (campoConta == "pagamento.contaBancariaEntidade(id)") { contaP = "conta id " + txt(p?.pagamento?.contaBancariaEntidade?.id); }
      if (campoConta == "contaBancariaEntidade(id)") { contaP = "conta id " + txt(p?.contaBancariaEntidade?.id); }
      if (campoConta == "pagamento.contaBancaria(id)") { contaP = "conta id " + txt(p?.pagamento?.contaBancaria?.id); }
      formaP = "";
      if (campoForma == "pagamento.formaPagamento") { formaP = txt(p?.pagamento?.formaPagamento); }
      if (campoForma == "pagamento.tipoPagamento") { formaP = txt(p?.pagamento?.tipoPagamento); }
      if (campoForma == "pagamento.tipo") { formaP = txt(p?.pagamento?.tipo); }
      if (campoForma == "pagamento.meioPagamento") { formaP = txt(p?.pagamento?.meioPagamento); }
      pg = pagIndex[kPg];
      if (pg == null) {
        pg = [kE: liqP.kE, numero: txt(p?.pagamento?.numeroCadastro?.numero), data: p?.pagamento?.data, valor: 0.0, anulado: 0.0, conta: contaP, forma: formaP, documento: ""];
        pagIndex[kPg] = pg;
      }
      pg.valor = pg.valor + val0(p?.valor);
    }
  };
  if (idsLiq.size() > 0) {
    try {
      for (loteP in idsLiq.collate(200)) {
        for (p in fontePag.busca(campos: camposPag, criterio: "liquidacao.id in (" + loteP.join(", ") + ")")) { registrarPag(p); }
      }
      imprimir "DEBUG: pagamentos por liquidacao.id: " + pagIndex.size();
    } catch (eG1) {
      imprimir "AVISO: pagamentosVinculosLiquidacoes recusou liquidacao.id (" + eG1.toString().take(120) + ") - lendo por entidade";
      pagIndex = [:];
      for (p in fontePag.busca(campos: camposPag, criterio: "entidade.id in (" + entsEmp.join(", ") + ")")) { registrarPag(p); }
      imprimir "DEBUG: pagamentos por entidade: " + pagIndex.size();
    }
  }

  // ---------------------------------------------------------------------------
  // 5b) CONTA DEBITADA e FORMA DE PAGAMENTO (provado no zz_diag v4, 10/10/2026)
  //   pagamentosEmpenhos.id = pagamento.id da C.1 (200/200);
  //   baixa.contaBancariaEntidade(id, descricao) e baixa(numeroDocumento) existem;
  //   tesouraria.movimentacoes.financeiras PAG/PAG_BAIXA: idRegistro = pagamento,
  //   transacaoFinanceira.descricao = forma ("Credito Bancario" etc.).
  //   Numero da conta: contasBancariasEntidades (conta(numero, digito, banco)).
  // ---------------------------------------------------------------------------
  contaTxt = [:];
  try {
    for (cb in Dados.contabilidade.v1.contasBancariasEntidades.busca(campos: "id, descricao, conta(numero, digito, agencia(numeroAgencia, digitoAgencia, banco(nome, sigla)))")) {
      ctN = txt(cb?.conta?.numero);
      ctD = txt(cb?.conta?.digito);
      bco = txt(cb?.conta?.agencia?.banco?.sigla);
      if (bco == "") { bco = txt(cb?.conta?.agencia?.banco?.nome); }
      ctT = bco + " ag " + txt(cb?.conta?.agencia?.numeroAgencia) + " cc " + ctN + (ctD != "" ? "-" + ctD : "");
      contaTxt["" + cb.id] = ctT + " (" + txt(cb?.descricao) + ")";
    }
  } catch (eCb) { imprimir "AVISO: contasBancariasEntidades nao lida (" + eCb.toString().take(100) + ") - conta sai pela descricao"; }

  idsPagC = pagIndex.keySet().collect { it };
  qtdConta = 0;
  if (idsPagC.size() > 0) {
    try {
      for (lotePC in idsPagC.collate(200)) {
        for (pe in Dados.contabilidade.v1.pagamentosEmpenhos.busca(campos: "id, baixa(numeroDocumento), baixa.contaBancariaEntidade(id, descricao)", criterio: "id in (" + lotePC.join(", ") + ")")) {
          pgC = pagIndex["" + pe.id];
          if (pgC == null) { continue; }
          idCt = txt(pe?.baixa?.contaBancariaEntidade?.id);
          if (idCt != "") {
            pgC.conta = (contaTxt[idCt] != null) ? contaTxt[idCt] : txt(pe?.baixa?.contaBancariaEntidade?.descricao) + " (id " + idCt + ")";
            qtdConta = qtdConta + 1;
          }
          pgC.documento = txt(pe?.baixa?.numeroDocumento);
        }
      }
    } catch (ePC) { imprimir "AVISO: conta debitada nao lida em pagamentosEmpenhos (" + ePC.toString().take(120) + ")"; }

    qtdForma = 0;
    try {
      numsRecF = recursos.values().collect { it.numero };
      critRecF = "recurso.numero in ('" + numsRecF.join("', '") + "')";
      for (entF in entsEmp) {
        critF = "entidade.id = " + entF + " and data >= " + dataIniStr + " and data <= " + dataFimStr + " and contaBancariaEntidade.id > 0 and " + critRecF;
        for (mvF in Dados.tesouraria.v1.movimentacoes.financeiras.busca(criterio: critF, campos: "tipoRegistro, tipoRegistroDetalhado, idRegistro, transacaoFinanceiraExercicio(transacaoFinanceira(descricao))")) {
          if (txt(mvF?.tipoRegistroDetalhado?.value) != "PAG_BAIXA") { continue; }
          pgF = pagIndex[txt(mvF?.idRegistro)];
          fmF = txt(mvF?.transacaoFinanceiraExercicio?.transacaoFinanceira?.descricao);
          if (pgF != null && fmF != "" && pgF.forma == "") { pgF.forma = fmF; qtdForma = qtdForma + 1; }
        }
      }
    } catch (eF) { imprimir "AVISO: forma de pagamento nao lida na tesouraria (" + eF.toString().take(120) + ")"; }
    imprimir "DEBUG: conta debitada em " + qtdConta + " e forma de pagamento em " + qtdForma + " de " + idsPagC.size() + " pagamentos";
  }

  fonteAnlPag = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
  camposAnlPag = "id, anulacao(id, valor, data), pagamento(id)";
  somarAnlPag = { a ->
    kPa = "" + a?.pagamento?.id;
    if (pagIndex[kPa] != null && dataIso(a?.anulacao?.data) <= dataFimStr) { pagIndex[kPa].anulado = pagIndex[kPa].anulado + val0(a?.anulacao?.valor); }
  };
  idsPag = pagIndex.keySet().collect { it };
  if (idsPag.size() > 0) {
    try {
      for (loteAP in idsPag.collate(200)) {
        for (a in fonteAnlPag.busca(campos: camposAnlPag, criterio: "pagamento.id in (" + loteAP.join(", ") + ")")) { somarAnlPag(a); }
      }
    } catch (eG2) {
      imprimir "AVISO: anulacoes de pagamento recusou pagamento.id - lendo por entidade";
      pagIndex.each { kz, vz -> vz.anulado = 0.0; };
      for (a in fonteAnlPag.busca(campos: camposAnlPag, criterio: "pagamento.entidade.id in (" + entsEmp.join(", ") + ")")) { somarAnlPag(a); }
    }
  }

  // Agrupa documentos por empenho.
  liqPorEmp = [:];
  liqIndex.each { kLx, lx ->
    if (liqPorEmp[lx.kE] == null) { liqPorEmp[lx.kE] = []; }
    liqPorEmp[lx.kE] << lx;
  };
  pagPorEmp = [:];
  pagIndex.each { kPx, px ->
    if (pagPorEmp[px.kE] == null) { pagPorEmp[px.kE] = []; }
    pagPorEmp[px.kE] << px;
  };

  // ---------------------------------------------------------------------------
  // 6) MONTAGEM DAS LINHAS + AUTOCONFERENCIA
  // ---------------------------------------------------------------------------
  linhas = [];
  divergencias = 0;
  // raio-x das divergencias (so log): tipo, sinal, ano e exemplos
  rx = [soLiq: 0, soPag: 0, ambos: 0, liqDocMaior: 0, liqDocMenor: 0, pagDocMaior: 0, pagDocMenor: 0,
        difLiq: 0.0, difPag: 0.0, anoCorrente: 0, anoAnterior: 0, semDocLiq: 0, semDocPag: 0];
  rxExemplos = [];
  totEmp = 0.0;
  totLiq = 0.0;
  totPag = 0.0;
  totRetido = 0.0;
  qtdProcesso = 0;
  qtdComRetencao = 0;
  qtdViaDesdobr = 0;
  qtdEmendaDesdobr = 0;
  qtdComEmenda = 0;

  manter.each { kE3, e3 ->
    ac3 = mov[kE3];
    if (ac3 == null) { ac3 = [emp: 0.0, empAnul: 0.0, liq: 0.0, pag: 0.0, bx: 0.0, rp: 0.0, empAte: 0.0, liqAte: 0.0, pagAte: 0.0, janela: false]; }
    // recurso da linha: o desdobramento manda quando ele traz a emenda (ou
    // quando o recurso nao e de emenda); senao fica o recurso.
    recV = recursos["" + e3?.recursoVinculo?.recurso?.id];
    recD = recursos["" + e3?.recursoVinculoDetalhamento?.recurso?.id];
    numV = txt(e3?.recursoVinculo?.recurso?.numero);
    numD = txt(e3?.recursoVinculoDetalhamento?.recurso?.numero);
    rec3 = recV;
    if (recD != null && (recV == null || recD.identEmenda != "" || recV.identEmenda == "")) { rec3 = recD; }
    if (rec3 == null) { rec3 = [identEmenda: "", codigoEmenda: "", numero: numV, descricao: "", fonte: "", co: "", origemRec: "", tipologia: "", temEmenda: false, emendaDescricao: "", emendaModalidade: "", emendaPrevisto: 0.0, emendaSituacao: "", emendaBenef: ""]; }
    viaDesdobr = (recD != null && rec3.numero == recD.numero);
    if (viaDesdobr) { qtdViaDesdobr = qtdViaDesdobr + 1; }
    if (viaDesdobr && rec3.identEmenda != "") { qtdEmendaDesdobr = qtdEmendaDesdobr + 1; }
    anoE3 = Integer.valueOf("" + e3?.exercicio?.ano);

    // liquidacoes
    listaL = (liqPorEmp[kE3] ?: []).sort { x, y -> dataIso(x.data) <=> dataIso(y.data) };
    textoL = [];
    liqDocs = 0.0;
    listaL.each { lq ->
      t = "n " + lq.numero + " de " + dataBr(lq.data) + ": " + brl(lq.valor);
      if (lq.anulado != 0) { t = t + " (anulado " + brl(lq.anulado) + ")"; }
      textoL << t;
      liqDocs = liqDocs + lq.valor - lq.anulado;
    };

    // pagamentos
    listaP = (pagPorEmp[kE3] ?: []).sort { x, y -> dataIso(x.data) <=> dataIso(y.data) };
    textoP = [];
    contas = [];
    formas = [];
    pagDocs = 0.0;
    pagDocsAte = 0.0;
    fimAno3 = "" + anoE3 + "-12-31";
    listaP.each { pq ->
      t = "n " + pq.numero + " de " + dataBr(pq.data) + ": " + brl(pq.valor);
      if (pq.anulado != 0) { t = t + " (anulado " + brl(pq.anulado) + ")"; }
      if (txt(pq.forma) != "") { t = t + " - " + pq.forma; }
      if (txt(pq.documento) != "") { t = t + " doc " + pq.documento; }
      if (txt(pq.conta) != "") { t = t + " - " + pq.conta; }
      textoP << t;
      pagDocs = pagDocs + pq.valor - pq.anulado;
      if (dataIso(pq.data) <= fimAno3) { pagDocsAte = pagDocsAte + pq.valor - pq.anulado; }
      if (pq.conta != "" && !(pq.conta in contas)) { contas << pq.conta; }
      if (pq.forma != "" && !(pq.forma in formas)) { formas << pq.forma; }
    };

    // autoconferencia: documentos x movimentacao
    // Provado no log de 10/10/2026 16:12: o "baixado" da movimentacao e o pago
    // LIQUIDO de retencoes (98.000,00 -> 96.824,00 = 1,2% IR; 5.213,00 ->
    // 4.952,35 = 5% ISS). O pagamento por documento e o BRUTO. Entao pago doc
    // maior que mov, sem passar do liquidado, e retencao - nao divergencia.
    conf = "OK";
    difL = liqDocs - ac3.liq;
    difP = pagDocs - ac3.pag;
    divL = (difL > 0.01 || difL < -0.01);
    retido = 0.0;
    if (difP > 0.01 && pagDocs <= liqDocs + 0.01) {
      retido = difP;
      difP = 0.0;
      qtdComRetencao = qtdComRetencao + 1;
      totRetido = totRetido + retido;
      conf = "OK - retencoes " + brl(retido) + " (liquido pago " + brl(ac3.pag) + ")";
    }
    if (divL || difP > 0.01 || difP < -0.01) {
      conf = "DIVERGE: liq docs " + brl(liqDocs) + " x mov " + brl(ac3.liq) + " | pag docs " + brl(pagDocs) + " x mov " + brl(ac3.pag);
      if (divL && liqDocs < ac3.liq) { conf = conf + " - anulacao de liquidacao no documento que a movimentacao nao reflete, conferir"; }
      divergencias = divergencias + 1;
      dL = (difL > 0.01 || difL < -0.01);
      dP = (difP > 0.01 || difP < -0.01);
      if (dL && dP) { rx.ambos = rx.ambos + 1; }
      if (dL && !dP) { rx.soLiq = rx.soLiq + 1; }
      if (dP && !dL) { rx.soPag = rx.soPag + 1; }
      if (dL && difL > 0) { rx.liqDocMaior = rx.liqDocMaior + 1; }
      if (dL && difL < 0) { rx.liqDocMenor = rx.liqDocMenor + 1; }
      if (dP && difP > 0) { rx.pagDocMaior = rx.pagDocMaior + 1; }
      if (dP && difP < 0) { rx.pagDocMenor = rx.pagDocMenor + 1; }
      if (dL && listaL.size() == 0) { rx.semDocLiq = rx.semDocLiq + 1; }
      if (dP && listaP.size() == 0) { rx.semDocPag = rx.semDocPag + 1; }
      rx.difLiq = rx.difLiq + difL;
      rx.difPag = rx.difPag + difP;
      if (anoE3 < anoFim) { rx.anoAnterior = rx.anoAnterior + 1; } else { rx.anoCorrente = rx.anoCorrente + 1; }
      if (rxExemplos.size() < 12) {
        ex1 = "emp " + txt(e3?.numeroCadastro?.numero) + "/" + anoE3 + " id " + kE3 + " ent " + txt(e3?.entidade?.id);
        ex1 = ex1 + " | liq docs " + arred(liqDocs) + " (" + listaL.size() + " doc) x mov " + arred(ac3.liq);
        ex1 = ex1 + " | pag docs " + arred(pagDocs) + " (" + listaP.size() + " doc) x mov " + arred(ac3.pag);
        ex1 = ex1 + " = baixado " + arred(ac3.bx) + " + RP " + arred(ac3.rp) + " | emp mov " + arred(ac3.emp);
        rxExemplos << ex1;
      }
    }

    // situacao
    situ = "";
    if (anoE3 < anoFim) {
      rpp = ac3.liqAte - pagDocsAte;
      rpnp = ac3.empAte - ac3.liqAte;
      if ((rpp < 0.01 && rpp > -0.01) && (rpnp < 0.01 && rpnp > -0.01)) {
        situ = "Executada no exercicio " + anoE3;
      } else {
        situ = "Inscrita em RP em 31/12/" + anoE3 + ": RPP " + brl(rpp) + " / RPNP " + brl(rpnp);
      }
    } else {
      saldo3 = ac3.emp - pagDocs;
      situ = "Em execucao no exercicio " + anoE3;
      if (saldo3 > 0.01) { situ = situ + " - saldo a pagar " + brl(saldo3); }
    }

    // credor
    docCredor = "";
    if (campoCredor == CREDOR_DOC) {
      docCredor = txt(e3?.credor?.credorJuridica?.pessoaJuridica?.cnpj);
      if (docCredor == "") { docCredor = txt(e3?.credor?.credorFisica?.pessoaFisica?.cpf); }
    }
    if (docCredor == "") { docCredor = "nao informado"; } else { docCredor = fmtDoc(docCredor); }

    // funcional programatica
    funcional = "nao informado";
    if (opcEmp["funcao"] && opcEmp["subfuncao"] && opcEmp["programa"] && opcEmp["acao"]) {
      funcional = txt(e3?.despesa?.funcao?.numero) + "." + txt(e3?.despesa?.subfuncao?.numero) + "." + txt(e3?.despesa?.programa?.numero) + "." + txt(e3?.despesa?.acao?.numero);
    }

    natDesp = txt(e3?.natureza?.numero);
    if (natDesp == "" && opcEmp["natDespesa"]) { natDesp = txt(e3?.despesa?.natureza?.numero); }
    natDesp = fmtNat(natDesp);

    processo = "nao informado";
    numPa = "";
    anoPa = "";
    if (opcEmp["procAdic"]) {
      numPa = txtAdic(e3?.camposAdicionais?.padrao?.numeroprocesso);
      anoPa = txtAdic(e3?.camposAdicionais?.padrao?.anoprocesso);
    }
    if ((numPa == "" || numPa == "0") && opcEmp["processo"]) {
      numPa = txtAdic(e3?.processoAdministrativo?.numeroProcesso);
      anoPa = txtAdic(e3?.processoAdministrativo?.anoProcesso);
    }
    if (numPa != "" && numPa != "0") {
      processo = numPa + ((anoPa != "" && anoPa != "0") ? "/" + anoPa : "");
      qtdProcesso = qtdProcesso + 1;
    }

    cnpjEnt3 = "nao informado";
    if (campoEntidade == "entidade(id, nome, cnpj)" && txt(e3?.entidade?.cnpj) != "") { cnpjEnt3 = fmtDoc(e3.entidade.cnpj); }

    vinculo = "Recurso " + rec3.numero + " - " + rec3.descricao;
    if (viaDesdobr && numV != "" && numV != rec3.numero) { vinculo = "Recurso " + numV + " - desdobramento " + rec3.numero + " - " + rec3.descricao; }
    if (rec3.identEmenda != "") {
      qtdComEmenda = qtdComEmenda + 1;
      vinculo = vinculo + " | " + rec3.identEmenda;
    } else {
      vinculo = vinculo + " | sem emenda vinculada no cadastro do recurso";
    }

    totEmp = totEmp + ac3.emp;
    totLiq = totLiq + liqDocs;
    totPag = totPag + pagDocs;

    linhas << [
      entidadeNome     : txt(e3?.entidade?.nome),
      entidadeCnpj     : cnpjEnt3,
      vinculoReceita   : vinculo,
      recursoNumero    : rec3.numero,
      recursoDescricao : rec3.descricao,
      fonte            : rec3.fonte,
      co               : rec3.co,
      origemRecurso    : rec3.origemRec,
      tipologia        : rec3.tipologia,
      emendaDescricao  : (rec3.identEmenda != "" ? rec3.identEmenda : "nao vinculada no cadastro do recurso"),
      empenhoNumero    : txt(e3?.numeroCadastro?.numero),
      empenhoAno       : "" + anoE3,
      empenhoData      : dataBr(e3?.data),
      empenhoModalidade: (opcEmp["tipo"] ? txt(e3?.tipo) : "nao informado"),
      credorNome       : txt(e3?.credor?.nome),
      credorDocumento  : docCredor,
      funcional        : funcional,
      acaoDescricao    : (opcEmp["acao"] ? txt(e3?.despesa?.acao?.descricao) : ""),
      naturezaDespesa  : natDesp,
      processo         : processo,
      especificacao    : (opcEmp["especificacao"] ? txt(e3?.especificacao) : ""),
      valorEmpenhado   : Numeros.arredonda(ac3.emp, 2),
      valorAnulado     : Numeros.arredonda(ac3.empAnul, 2),
      valorLiquidado   : Numeros.arredonda(liqDocs, 2),
      valorPago        : Numeros.arredonda(pagDocs, 2),
      saldoAPagar      : Numeros.arredonda(ac3.emp - pagDocs, 2),
      liquidacoes      : (textoL.size() == 0 ? "sem liquidacao" : textoL.join("; ")),
      pagamentos       : (textoP.size() == 0 ? "sem pagamento" : textoP.join("; ")),
      contaDebitada    : (contas.size() == 0 ? (listaP.size() == 0 ? "nao se aplica" : "nao informado") : contas.join("; ")),
      formaPagamento   : (formas.size() == 0 ? (listaP.size() == 0 ? "nao se aplica" : "nao informado") : formas.join("; ")),
      situacao         : situ,
      conferencia      : conf,
      // grupo do PDF: a EMENDA (recurso e desdobramento da mesma emenda
      // ficam juntos); sem emenda, o grupo e o recurso
      grupoChave       : (txt(rec3.emendaId) != "" ? "E" + rec3.emendaId : "R" + rec3.numero),
      grupoTitulo      : (txt(rec3.emendaId) != "" ? rec3.identEmenda : "Recurso " + rec3.numero + " - " + rec3.descricao + " (sem emenda vinculada no cadastro)"),
      ordemNumero      : val0(e3?.numeroCadastro?.numero)
    ];
  };

  // recursos de cada grupo (entidade + emenda): cabecalho do grupo e,
  // quando o grupo tem mais de um recurso, o recurso vai na linha do empenho
  recPorGrupo = [:];
  linhas.each { lg ->
    kG = lg.entidadeNome + "|" + lg.grupoChave;
    if (recPorGrupo[kG] == null) { recPorGrupo[kG] = []; }
    if (!(lg.recursoNumero in recPorGrupo[kG])) { recPorGrupo[kG] << lg.recursoNumero; }
  };
  qtdGrupoMulti = 0;
  recPorGrupo.each { kGm, vGm -> if (vGm.size() > 1) { qtdGrupoMulti = qtdGrupoMulti + 1; imprimir "GRUPO COM MAIS DE UM RECURSO: " + kGm + " -> " + vGm.sort().join(", "); } };
  linhas.each { lg ->
    lsG = recPorGrupo[lg.entidadeNome + "|" + lg.grupoChave].sort();
    lg.grupoOrdem = lsG[0];
    lg.grupoRecursos = (lsG.size() > 1 ? "Recursos " : "Recurso ") + lsG.join(", ");
    lg.recursoNaLinha = (lsG.size() > 1 ? "rec " + lg.recursoNumero : "");
  };

  linhas = linhas.sort { a, b ->
    cmp = a.entidadeNome <=> b.entidadeNome;
    if (cmp == 0) { cmp = a.grupoOrdem <=> b.grupoOrdem; }
    if (cmp == 0) { cmp = a.grupoChave <=> b.grupoChave; }
    if (cmp == 0) { cmp = a.recursoNumero <=> b.recursoNumero; }
    if (cmp == 0) { cmp = a.empenhoAno <=> b.empenhoAno; }
    if (cmp == 0) { cmp = a.ordemNumero <=> b.ordemNumero; }
    return cmp;
  };

  imprimir "------------------------------------------------------------------";
  imprimir "LINHAS: " + linhas.size();
  imprimir "TOTAL EMPENHADO (liquido): " + arred(totEmp);
  imprimir "TOTAL LIQUIDADO (liquido): " + arred(totLiq);
  imprimir "TOTAL PAGO (bruto de retencoes, por documento): " + arred(totPag);
  imprimir "PROCESSO ADMINISTRATIVO preenchido: " + qtdProcesso + " de " + linhas.size() + " empenhos (campo adicional numeroprocesso/anoprocesso)";
  imprimir "EMENDA IDENTIFICADA: " + qtdComEmenda + " de " + linhas.size() + " empenhos | recurso da linha veio do DESDOBRAMENTO em " + qtdViaDesdobr + " (com emenda: " + qtdEmendaDesdobr + ") | grupos com mais de um recurso: " + qtdGrupoMulti;
  imprimir "RETENCOES (pago doc - baixado mov): " + arred(totRetido) + " em " + qtdComRetencao + " empenho(s)";
  if (divergencias > 0) {
    imprimir "RAIO-X: so liquidacao " + rx.soLiq + " | so pagamento " + rx.soPag + " | ambos " + rx.ambos;
    imprimir "RAIO-X: liq doc>mov " + rx.liqDocMaior + " doc<mov " + rx.liqDocMenor + " | pag doc>mov " + rx.pagDocMaior + " doc<mov " + rx.pagDocMenor;
    imprimir "RAIO-X: soma dif liq (docs-mov) " + arred(rx.difLiq) + " | soma dif pag (docs-mov) " + arred(rx.difPag);
    imprimir "RAIO-X: empenho do exercicio " + anoFim + ": " + rx.anoCorrente + " | anos anteriores: " + rx.anoAnterior;
    imprimir "RAIO-X: divergentes sem nenhum documento de liquidacao " + rx.semDocLiq + " | sem documento de pagamento " + rx.semDocPag;
    rxExemplos.each { ex -> imprimir "EXEMPLO: " + ex; };
    imprimir "AVISO: " + divergencias + " empenho(s) com documentos divergentes da movimentacao - ver coluna CONFERENCIA";
  } else {
    imprimir "CONFERENCIA: liquidado e pago por documento batem com a movimentacao em todos os empenhos";
  }
  imprimir "------------------------------------------------------------------";

  // ---------------------------------------------------------------------------
  // 7) FONTE DINAMICA
  // ---------------------------------------------------------------------------
  esquema = [
    entidadeNome     : Esquema.caracter,
    entidadeCnpj     : Esquema.caracter,
    vinculoReceita   : Esquema.caracter,
    recursoNumero    : Esquema.caracter,
    recursoDescricao : Esquema.caracter,
    fonte            : Esquema.caracter,
    co               : Esquema.caracter,
    origemRecurso    : Esquema.caracter,
    tipologia        : Esquema.caracter,
    emendaDescricao  : Esquema.caracter,
    empenhoNumero    : Esquema.caracter,
    empenhoAno       : Esquema.caracter,
    empenhoData      : Esquema.caracter,
    empenhoModalidade: Esquema.caracter,
    credorNome       : Esquema.caracter,
    credorDocumento  : Esquema.caracter,
    funcional        : Esquema.caracter,
    acaoDescricao    : Esquema.caracter,
    naturezaDespesa  : Esquema.caracter,
    processo         : Esquema.caracter,
    especificacao    : Esquema.caracter,
    valorEmpenhado   : Esquema.numero,
    valorAnulado     : Esquema.numero,
    valorLiquidado   : Esquema.numero,
    valorPago        : Esquema.numero,
    saldoAPagar      : Esquema.numero,
    liquidacoes      : Esquema.caracter,
    pagamentos       : Esquema.caracter,
    contaDebitada    : Esquema.caracter,
    formaPagamento   : Esquema.caracter,
    situacao         : Esquema.caracter,
    conferencia      : Esquema.caracter,
    grupoChave       : Esquema.caracter,
    grupoTitulo      : Esquema.caracter,
    grupoRecursos    : Esquema.caracter,
    recursoNaLinha   : Esquema.caracter,
    periodo          : Esquema.caracter,
    abrangencia      : Esquema.caracter,
    totalEmpenhado   : Esquema.numero,
    totalLiquidado   : Esquema.numero,
    totalPago        : Esquema.numero,
    totalLinhas      : Esquema.inteiro,
    totalDivergencias: Esquema.inteiro
  ];

  // cabecalho: CONSOLIDADO (sem filtro) ou as entidades escolhidas
  abrangenciaTxt = "CONSOLIDADO";
  if (entFiltro != "") {
    abrangenciaTxt = "ENTIDADE(S): " + linhas.collect { it.entidadeNome }.unique().join(", ");
  }

  fonte = Dados.dinamico.v2.novo(esquema);
  for (lnBase in linhas) {
    ln = lnBase.findAll { kq, vq -> kq != "ordemNumero" && kq != "grupoOrdem" };
    ln.periodo = periodoTxt;
    ln.abrangencia = abrangenciaTxt;
    ln.totalEmpenhado = Numeros.arredonda(totEmp, 2);
    ln.totalLiquidado = Numeros.arredonda(totLiq, 2);
    ln.totalPago = Numeros.arredonda(totPag, 2);
    ln.totalLinhas = linhas.size();
    ln.totalDivergencias = divergencias;
    fonte.inserirLinha(ln);
  }

  retornar fonte;

} catch (erro) {
  suspender("\n[ERRO] - " + erro.toString());
}

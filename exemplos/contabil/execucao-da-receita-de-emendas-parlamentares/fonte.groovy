// =============================================================================
// EMENDAS PARLAMENTARES - RECEITA (recursos recebidos) - planilha B.1
// Relatorio gerencial do sistema. Atende tambem a Tabela II.1 do Anexo II da
// Notificacao 001/2026 TCMPA (Acao 12 Rede Integrar).
//
// O RECURSO E O PILOTO (mesma regra da C.1): recursos cujo numero tem CO de
// emenda federal nas posicoes 5-8 (E|FFF|CCCC|DDDDDD):
//   3110/3111 individual, 3120/3121 bancada, 3130 comissao, 3140 relator.
//
// CAMINHO (provado no zz_diag v4, 10/10/2026 16:55):
//   1) Dados.tesouraria.v1.movimentacoes.financeiras, por entidade, com
//      recurso.numero in (...): ARR_ORC = credito da receita na conta.
//      Traz data, valor, fator (TEXTO "POSITIVO"/"NEGATIVO"), conta bancaria
//      (banco, numero, digito, descricao), recurso, idRegistro (= id da
//      arrecadacao), historico.
//   2) Dados.contabilidade.v1.arrecadacoesOrcamentarias por id:
//      numeroDocumento, especificacao, valor, contaBancariaEntidade(id),
//      origemIntegracao. (data/historico/tipo NAO existem nela.)
//   3) Dados.contabilidade.v1.recursos.receitas.arrecadacoes por
//      receitaArrecadacao.arrecadacao.id: natureza da receita (numero,
//      descricao) e receitaArrecadacao.valor.
//   Anulacao de arrecadacao: tipoRegistro ANL_ARR_ORC (fator NEGATIVO), se
//   houver, entra com valor negativo.
//   Rendimento de aplicacao (natureza 1321...) e receita do recurso tambem:
//   sai na lista, classificado, com total separado.
//
// PARAMETROS (todos opcionais)
//   p_entidadeId  entidades (vazio = todas as que usam esses recursos)
//   emenda        lista de emendas (devolve o id), selecao unica ou multipla
//                 (vazio = todas). Fica so o recurso vinculado a emenda,
//                 com qualquer CO (sem filtro, so CO 3110 a 3140).
//   p_dataIni     inicio do periodo (vazio = 01/01/2025)
//   p_dataFim     fim do periodo    (vazio = hoje)
//   p_tipoReceita lista com 3 opcoes (valor ou descricao):
//                   TODOS ................... todas as receitas (vazio = TODOS)
//                   SO_RENDIMENTOS .......... so rendimentos de aplicacao (B.4)
//                   SEM_RENDIMENTOS ......... tudo que NAO e rendimento
//                 Reconhece tambem "SO RENDIMENTO", "DIFERENTE DE RENDIMENTO",
//                 "EXCETO/SEM/NAO RENDIMENTO". A negacao e testada ANTES de
//                 "REND" (o texto "diferente de rendimento" contem "REND").
//
// B.4 (rendimentos): mesmo relatorio com p_tipoReceita = RENDIMENTOS. Mostra
// natureza da receita e fonte/destinacao (recurso). Rendimento de conta de
// emenda lancado em natureza de recurso NAO VINCULADO (1.3.2.1.01.1.1.20) sai
// marcado "conferir" e conta no log.
// =============================================================================

try {

  imprimir "==================================================================";
  imprimir "EMENDAS - RECEITA (B.1)";
  imprimir "==================================================================";

  COS_EMENDA = ["3110", "3111", "3120", "3121", "3130", "3140"];

  txt = { v -> (v == null || ("" + v) == "null") ? "" : ("" + v) };
  val0 = { v -> (v == null) ? 0.0 : v };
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
  // plano de acao (proposta FNS) 36000743474202600 -> 36000.743474/2026-00
  fmtPlano = { v ->
    sPl = txt(v);
    dPl = "";
    if (sPl == "") { return ""; }
    (0..(sPl.length() - 1)).each { iPl -> chPl = sPl.substring(iPl, iPl + 1); if ("0123456789".indexOf(chPl) >= 0) { dPl = dPl + chPl; } };
    if (dPl.length() == 17) { return dPl.substring(0, 5) + "." + dPl.substring(5, 11) + "/" + dPl.substring(11, 15) + "-" + dPl.substring(15, 17); }
    return sPl;
  };
  so_digitos = { v ->
    sD = txt(v);
    outD = "";
    if (sD == "") { return ""; }
    (0..(sD.length() - 1)).each { iD -> chD = sD.substring(iD, iD + 1); if ("0123456789".indexOf(chD) >= 0) { outD = outD + chD; } };
    outD
  };
  fmtDoc = { v ->
    dg = so_digitos(v);
    if (dg.length() == 14) { return dg.substring(0, 2) + "." + dg.substring(2, 5) + "." + dg.substring(5, 8) + "/" + dg.substring(8, 12) + "-" + dg.substring(12, 14); }
    if (dg.length() == 11) { return dg.substring(0, 3) + "." + dg.substring(3, 6) + "." + dg.substring(6, 9) + "-" + dg.substring(9, 11); }
    return txt(v);
  };
  // natureza da receita 13210111102000 -> 1.3.2.1.01.1.1.10.20.00 (mesma
  // mascara que a tesouraria mostra no historico)
  fmtNatRec = { v ->
    dr = so_digitos(v);
    if (dr.length() != 14) { return txt(v); }
    return dr.substring(0, 1) + "." + dr.substring(1, 2) + "." + dr.substring(2, 3) + "." + dr.substring(3, 4) + "." + dr.substring(4, 6) + "." + dr.substring(6, 7) + "." + dr.substring(7, 8) + "." + dr.substring(8, 10) + "." + dr.substring(10, 12) + "." + dr.substring(12, 14);
  };
  dataBr = { d -> (d == null) ? "" : d.formatar('dd/MM/yyyy') };
  dataIso = { d -> (d == null) ? "" : d.formatar('yyyy-MM-dd') };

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

  filtroTipo = "";
  sTipo = "";
  try {
    pTipo = null;
    try { pTipo = parametros.p_tipoReceita?.selecionado?.valor; } catch (eT1) { pTipo = null; }
    if (pTipo == null) { try { pTipo = parametros.p_tipoReceita?.valor; } catch (eT2) { pTipo = null; } }
    sTipo = txt(pTipo).toUpperCase();
    if (sTipo == "[:]" || sTipo == "NULL") { sTipo = ""; }
    // negacao primeiro: "DIFERENTE DE RENDIMENTO" tambem contem "REND"
    ehNegacao = (sTipo.indexOf("SEM") >= 0 || sTipo.indexOf("DIFERENTE") >= 0 || sTipo.indexOf("EXCETO") >= 0 || sTipo.indexOf("NAO") >= 0 || sTipo.indexOf("OUTRAS") >= 0 || sTipo.indexOf("TRANSF") >= 0);
    if (sTipo.indexOf("TODOS") >= 0 || sTipo.indexOf("TODAS") >= 0) {
      filtroTipo = "";
    } else if (ehNegacao) {
      filtroTipo = "X";
    } else if (sTipo.indexOf("REND") >= 0) {
      filtroTipo = "R";
    }
  } catch (eP6) { filtroTipo = ""; }
  imprimir "DEBUG: p_tipoReceita recebido = [" + sTipo + "] -> " + (filtroTipo == "R" ? "SO RENDIMENTOS (B.4)" : (filtroTipo == "X" ? "SEM RENDIMENTOS" : "TODAS"));

  // ---------------------------------------------------------------------------
  // 1) RECURSOS DE EMENDA (o piloto) + identificacao da emenda (igual a C.1)
  // ---------------------------------------------------------------------------
  anoEmenda = [:];
  try {
    for (em in Dados.contabilidade.v1.emendas.busca(campos: "id, exercicio(ano)")) { anoEmenda["" + em.id] = txt(em?.exercicio?.ano); }
  } catch (eAno) { imprimir "AVISO: ano da emenda nao lido (" + eAno.toString().take(100) + ")"; }

  camposRec = "id, numero, descricao, emenda(id, descricao, modalidade, transferenciaEspecial, numeroPlanoAcao, numeroCadastro)";
  recursos = [:];
  for (r in Dados.contabilidade.v1.recursos.busca(campos: camposRec)) {
    numR = txt(r?.numero);
    if (numR.length() < 8) { continue; }
    coR = numR.substring(4, 8);
    temEmenda = (r?.emenda?.id != null && ("" + r.emenda.id) != "0");
    // Sem filtro: so recurso com CO de emenda (3110 a 3140). Com filtro de
    // emenda: qualquer recurso vinculado a emenda escolhida, seja qual for o
    // CO (16/10/2026: emenda 23411 nao tinha recurso com CO 31xx).
    if (emFiltro == "") {
      if (!(coR in COS_EMENDA)) { continue; }
    } else {
      if (!temEmenda || filtroEmBusca.indexOf("," + r.emenda.id + ",") < 0) { continue; }
    }
    tipoR = "";
    if (coR == "3110" || coR == "3111") {
      tipoR = "RP6 - individual";
      if (temEmenda) {
        if (r.emenda.transferenciaEspecial == true) { tipoR = "RP6 - transferencia especial"; } else { tipoR = "RP6 - finalidade definida"; }
      }
    }
    if (coR == "3120" || coR == "3121") { tipoR = "RP7 - bancada"; }
    if (coR == "3130") { tipoR = "RP8 - comissao"; }
    if (coR == "3140") { tipoR = "RP9 - relator"; }
    if (tipoR == "") { tipoR = (temEmenda ? "emenda em recurso CO " + coR : "CO " + coR); }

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

    recursos[numR] = [
      id          : "" + r.id,
      numero      : numR,
      descricao   : descRec,
      fonte       : numR.substring(1, 4),
      co          : coR,
      tipologia   : tipoR,
      identEmenda : identEm
    ];
  }
  imprimir "DEBUG: recursos com CO de emenda: " + recursos.size();
  if (emFiltro != "" && recursos.size() == 0) {
    suspender("\nA emenda escolhida (id " + emFiltro + ") nao esta vinculada a nenhum recurso no cadastro de recursos (recursos.emenda).");
  }
  if (recursos.size() == 0) {
    suspender("\n[ERRO] - Nenhum recurso com CO de emenda (3110 a 3140) no cadastro de recursos.");
  }
  idsRec = recursos.values().collect { it.id };
  numsRec = recursos.keySet().collect { it };

  // ---------------------------------------------------------------------------
  // 2) ENTIDADES (nome e CNPJ): as que empenham ou tem emenda nesses recursos
  // ---------------------------------------------------------------------------
  entidades = [:];
  for (loteR in idsRec.collate(200)) {
    for (e in Dados.contabilidade.v1.empenhos.busca(campos: "id, entidade(id, nome, cnpj)", criterio: "recursoVinculo.recurso.id in (" + loteR.join(", ") + ")")) {
      entidades["" + e.entidade.id] = [nome: txt(e.entidade.nome), cnpj: txt(e.entidade.cnpj)];
    }
  }
  try {
    for (ee in Dados.contabilidade.v1.emendasEntidades.busca(campos: "emenda(id), entidade(id, nome, cnpj)")) {
      if (entidades["" + ee.entidade.id] == null) { entidades["" + ee.entidade.id] = [nome: txt(ee.entidade.nome), cnpj: txt(ee.entidade.cnpj)]; }
    }
  } catch (eEE) { imprimir "AVISO: emendasEntidades nao lida (" + eEE.toString().take(100) + ")"; }
  if (entFiltro != "") {
    filtroBusca = "," + entFiltro + ",";
    entidades = entidades.findAll { kF, vF -> filtroBusca.indexOf("," + kF + ",") >= 0 };
    if (entidades.size() == 0) {
      suspender("\nAs entidades escolhidas nao usam recursos de emenda.");
    }
  }
  imprimir "DEBUG: entidades consultadas: " + entidades.keySet();

  // ---------------------------------------------------------------------------
  // 3) TESOURARIA: creditos (ARR_ORC) e anulacoes (ANL_ARR_ORC) por recurso
  // ---------------------------------------------------------------------------
  fonteFin = Dados.tesouraria.v1.movimentacoes.financeiras;
  camposFin = "contaBancariaEntidade(conta(banco(nome, numeroBanco), numero, digito, id), id, descricao), ";
  camposFin = camposFin + "tipoRegistro, tipoRegistroDetalhado, idRegistro, recurso(id, numero), historico, fator, valor, data, entidade.id";
  critRec = "recurso.numero in ('" + numsRec.join("', '") + "')";

  creditos = [];
  outrosTipos = [:];
  entidades.each { kEnt, vEnt ->
    critF = "entidade.id = " + kEnt + " and data >= " + dataIniStr + " and data <= " + dataFimStr + " and contaBancariaEntidade.id > 0 and " + critRec;
    for (mv in fonteFin.busca(criterio: critF, campos: camposFin, ordenacao: "data asc")) {
      tp = txt(mv?.tipoRegistro?.value);
      if (tp != "ARR_ORC" && tp != "ANL_ARR_ORC") {
        if (outrosTipos[tp] == null) { outrosTipos[tp] = 0; }
        outrosTipos[tp] = outrosTipos[tp] + 1;
        continue;
      }
      sinal = (txt(mv?.fator) == "NEGATIVO") ? -1.0 : 1.0;
      cc = mv?.contaBancariaEntidade;
      contaT = txt(cc?.conta?.banco?.numeroBanco) + " " + txt(cc?.conta?.banco?.nome) + " cc " + txt(cc?.conta?.numero);
      if (txt(cc?.conta?.digito) != "") { contaT = contaT + "-" + txt(cc?.conta?.digito); }
      if (txt(cc?.descricao) != "") { contaT = contaT + " (" + txt(cc?.descricao) + ")"; }
      creditos << [
        entId   : kEnt,
        tipo    : tp,
        idArr   : txt(mv?.idRegistro),
        data    : mv?.data,
        valor   : val0(mv?.valor) * sinal,
        conta   : contaT,
        recurso : txt(mv?.recurso?.numero),
        historico: txt(mv?.historico)
      ];
    }
  };
  imprimir "DEBUG: creditos de receita (ARR_ORC + ANL_ARR_ORC) na tesouraria: " + creditos.size();
  imprimir "DEBUG: outros movimentos desses recursos, fora da B.1: " + outrosTipos;
  if (creditos.size() == 0) {
    suspender("\nNao ha receitas arrecadadas nos recursos de emenda para os filtros informados.");
  }

  // ---------------------------------------------------------------------------
  // 4) ARRECADACAO: documento e especificacao
  // ---------------------------------------------------------------------------
  idsArr = creditos.findAll { it.tipo == "ARR_ORC" }.collect { it.idArr }.findAll { it != "" }.unique();
  arrInfo = [:];
  for (loteA in idsArr.collate(200)) {
    for (ao in Dados.contabilidade.v1.arrecadacoesOrcamentarias.busca(campos: "id, numeroDocumento, especificacao, valor, origemIntegracao", criterio: "id in (" + loteA.join(", ") + ")")) {
      arrInfo["" + ao.id] = [documento: txt(ao?.numeroDocumento), especificacao: txt(ao?.especificacao), integracao: (ao?.origemIntegracao == true)];
    }
  }
  imprimir "DEBUG: arrecadacoes com documento/especificacao: " + arrInfo.size() + " de " + idsArr.size();

  // ---------------------------------------------------------------------------
  // 5) NATUREZA DA RECEITA
  // ---------------------------------------------------------------------------
  natInfo = [:];
  for (loteN in idsArr.collate(200)) {
    for (ra in Dados.contabilidade.v1.recursos.receitas.arrecadacoes.busca(campos: "receitaArrecadacao.arrecadacao.id, receitaArrecadacao.receitaOrcamentaria.natureza(numero, descricao)", criterio: "receitaArrecadacao.arrecadacao.id in (" + loteN.join(", ") + ")")) {
      kN = txt(ra?.receitaArrecadacao?.arrecadacao?.id);
      if (natInfo[kN] == null) {
        natInfo[kN] = [numero: txt(ra?.receitaArrecadacao?.receitaOrcamentaria?.natureza?.numero), descricao: txt(ra?.receitaArrecadacao?.receitaOrcamentaria?.natureza?.descricao)];
      }
    }
  }
  imprimir "DEBUG: arrecadacoes com natureza: " + natInfo.size() + " de " + idsArr.size();

  // ---------------------------------------------------------------------------
  // 6) LINHAS
  // ---------------------------------------------------------------------------
  linhas = [];
  totTransf = 0.0;
  totRend = 0.0;
  totOutras = 0.0;
  qtdSemNat = 0;
  qtdNaoVinc = 0;
  totNaoVinc = 0.0;
  creditos.each { c ->
    rc = recursos[c.recurso];
    if (rc == null) { rc = [numero: c.recurso, descricao: "", fonte: "", co: "", tipologia: "", identEmenda: ""]; }
    ai = arrInfo[c.idArr];
    if (ai == null) { ai = [documento: "", especificacao: "", integracao: false]; }
    ni = natInfo[c.idArr];
    if (ni == null) { ni = [numero: "", descricao: ""]; qtdSemNat = qtdSemNat + 1; }

    tipoRec = "Outras receitas";
    if (ni.numero.startsWith("1321")) { tipoRec = "Rendimento de aplicacao financeira"; }
    if (ni.numero.startsWith("17") || ni.numero.startsWith("24")) { tipoRec = "Transferencia"; }
    if (filtroTipo == "R" && !tipoRec.startsWith("Rendimento")) { return; }
    if (filtroTipo == "X" && tipoRec.startsWith("Rendimento")) { return; }
    // 1.3.2.1.01.1.1.20 = rendimento de recurso NAO vinculado: em conta de
    // emenda deveria ser vinculado (1.3.2.1.01.1.1.10 SUS etc.)
    if (ni.numero.startsWith("13210111200")) {
      tipoRec = tipoRec + " - natureza de recurso nao vinculado (conferir)";
      qtdNaoVinc = qtdNaoVinc + 1;
      totNaoVinc = totNaoVinc + c.valor;
    }
    if (c.tipo == "ANL_ARR_ORC") { tipoRec = tipoRec + " (anulacao)"; }
    if (tipoRec.startsWith("Rendimento")) { totRend = totRend + c.valor; }
    else if (tipoRec.startsWith("Transferencia")) { totTransf = totTransf + c.valor; }
    else { totOutras = totOutras + c.valor; }

    obs = "";
    if (ai.integracao) { obs = "arrecadacao por integracao"; }
    if (rc.identEmenda == "") { obs = (obs == "" ? "" : obs + "; ") + "recurso sem emenda vinculada no cadastro"; }

    ent = entidades[c.entId];
    linhas << [
      entidadeNome      : (ent == null ? "" : ent.nome),
      entidadeCnpj      : (ent == null || ent.cnpj == "" ? "nao informado" : fmtDoc(ent.cnpj)),
      dataCredito       : dataBr(c.data),
      dataOrdem         : dataIso(c.data),
      contaBancaria     : c.conta,
      recursoNumero     : rc.numero,
      recursoDescricao  : rc.descricao,
      fonte             : rc.fonte,
      co                : rc.co,
      tipologia         : rc.tipologia,
      emendaDescricao   : (rc.identEmenda != "" ? rc.identEmenda : "nao vinculada no cadastro do recurso"),
      tipoReceita       : tipoRec,
      naturezaReceita   : fmtNatRec(ni.numero),
      naturezaDescricao : ni.descricao,
      documento         : ai.documento,
      especificacao     : ai.especificacao,
      registroContabil  : (c.tipo == "ANL_ARR_ORC" ? "anulacao de arrecadacao id " : "arrecadacao id ") + c.idArr,
      historico         : c.historico,
      valor             : Numeros.arredonda(c.valor, 2),
      observacoes       : obs
    ];
  };

  linhas = linhas.sort { a, b ->
    cmp = a.entidadeNome <=> b.entidadeNome;
    if (cmp == 0) { cmp = a.recursoNumero <=> b.recursoNumero; }
    if (cmp == 0) { cmp = a.dataOrdem <=> b.dataOrdem; }
    return cmp;
  };

  totGeral = totTransf + totRend + totOutras;
  imprimir "------------------------------------------------------------------";
  imprimir "LINHAS: " + linhas.size();
  imprimir "TOTAL TRANSFERENCIAS: " + brl(totTransf);
  imprimir "TOTAL RENDIMENTOS DE APLICACAO: " + brl(totRend);
  imprimir "TOTAL OUTRAS RECEITAS: " + brl(totOutras);
  imprimir "TOTAL GERAL: " + brl(totGeral);
  if (qtdSemNat > 0) { imprimir "AVISO: " + qtdSemNat + " credito(s) sem natureza da receita localizada"; }
  if (qtdNaoVinc > 0) { imprimir "AVISO: " + qtdNaoVinc + " rendimento(s) de conta de emenda em natureza de recurso NAO VINCULADO: " + brl(totNaoVinc) + " - conferir classificacao"; }
  porNat = [:];
  linhas.each { l -> kNt = l.naturezaReceita + " " + l.naturezaDescricao; porNat[kNt] = (porNat[kNt] == null ? 0.0 : porNat[kNt]) + l.valor; };
  porNat.each { kNt, vNt -> imprimir "NATUREZA " + kNt + ": " + brl(vNt); };
  imprimir "------------------------------------------------------------------";

  abrangenciaTxt = "CONSOLIDADO";
  if (entFiltro != "") { abrangenciaTxt = "ENTIDADE(S): " + linhas.collect { it.entidadeNome }.unique().join(", "); }
  if (filtroTipo == "R") { abrangenciaTxt = abrangenciaTxt + " - SOMENTE RENDIMENTOS DE APLICACAO FINANCEIRA"; }
  if (filtroTipo == "X") { abrangenciaTxt = abrangenciaTxt + " - EXCETO RENDIMENTOS DE APLICACAO FINANCEIRA"; }

  // ---------------------------------------------------------------------------
  // 7) FONTE DINAMICA
  // ---------------------------------------------------------------------------
  esquema = [
    entidadeNome      : Esquema.caracter,
    entidadeCnpj      : Esquema.caracter,
    dataCredito       : Esquema.caracter,
    contaBancaria     : Esquema.caracter,
    recursoNumero     : Esquema.caracter,
    recursoDescricao  : Esquema.caracter,
    fonte             : Esquema.caracter,
    co                : Esquema.caracter,
    tipologia         : Esquema.caracter,
    emendaDescricao   : Esquema.caracter,
    tipoReceita       : Esquema.caracter,
    naturezaReceita   : Esquema.caracter,
    naturezaDescricao : Esquema.caracter,
    documento         : Esquema.caracter,
    especificacao     : Esquema.caracter,
    registroContabil  : Esquema.caracter,
    historico         : Esquema.caracter,
    valor             : Esquema.numero,
    observacoes       : Esquema.caracter,
    periodo           : Esquema.caracter,
    abrangencia       : Esquema.caracter,
    totalTransferencias : Esquema.numero,
    totalRendimentos  : Esquema.numero,
    totalOutras       : Esquema.numero,
    totalGeral        : Esquema.numero,
    totalLinhas       : Esquema.inteiro
  ];

  fonte = Dados.dinamico.v2.novo(esquema);
  for (lnBase in linhas) {
    ln = lnBase.findAll { kq, vq -> kq != "dataOrdem" };
    ln.periodo = periodoTxt;
    ln.abrangencia = abrangenciaTxt;
    ln.totalTransferencias = Numeros.arredonda(totTransf, 2);
    ln.totalRendimentos = Numeros.arredonda(totRend, 2);
    ln.totalOutras = Numeros.arredonda(totOutras, 2);
    ln.totalGeral = Numeros.arredonda(totGeral, 2);
    ln.totalLinhas = linhas.size();
    fonte.inserirLinha(ln);
  }

  retornar fonte;

} catch (erro) {
  suspender("\n[ERRO] - " + erro.toString());
}

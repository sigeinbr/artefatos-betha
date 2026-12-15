// Índice de aplicação em educação (MDE): só o que entra no percentual do Anexo 08 do RREO
// Regras: componente_rreo_anexo8_2026_rj. As linhas (L20, L22...) são as do Anexo 08.
utilitarios = importar "utilitarios_contabil_cloud";
utilitarioCadastral = importar "bth.contabil.utilitarios.auxiliar.cadastral";

esquema = [
  periodo: Esquema.caracter,
  bimestre: Esquema.caracter,
  regra: Esquema.caracter,
  receitaImpostos: Esquema.numero,
  empenhado: Esquema.numero,
  liquidado: Esquema.numero,
  pago: Esquema.numero,
  percentual: Esquema.numero,
  despesaConsiderada: Esquema.numero,
  destinadoFundeb: Esquema.numero,
  fundebNaoAplicado: Esquema.numero,
  superavitNaoAplicado: Esquema.numero,
  restosSemDisponibilidade: Esquema.numero,
  restosCancelados: Esquema.numero,
  totalAplicado: Esquema.numero,
  minimoExigido: Esquema.numero,
  diferenca: Esquema.numero,
  situacao: Esquema.caracter
];
fonte = Dados.dinamico.v2.novo(esquema);

// ---------- Parâmetros ----------
dataFinal = parametros.p_dataFinal.valor;
p_entidade = (parametros.p_entidade?.selecionados?.valor ?: []).findAll{ it != null && "${it}" != "" };
// Mesmos campos opcionais do Anexo 08 (linha 19): vazio ou zero = calcula pelo sistema
superavitManual = parametros.p_superavitAnterior?.valor ?: nulo;
permitidoManual = parametros.p_superavitPermitido?.valor ?: nulo;

exercicio = Datas.ano(dataFinal);
exercicioAnt = exercicio - 1;
mes = Datas.mes(dataFinal);
numBimestre = [1,1,2,2,3,3,4,4,5,5,6,6][mes - 1];

// 1º ao 5º bimestre: liquidada. 6º bimestre: empenhada
ultimo = (mes >= 11);

fimDoMes = { m -> utilitarios.ultimoDiaMes(m, exercicio).formatar('yyyy-MM-dd') };
fimPeriodo = fimDoMes(mes);

entidades = [];
if (p_entidade.size() > 0) {
  entidades = p_entidade;
} else {
  percorrer (Dados.suite.licenciamento.v1.entidades.busca(campos: "id", criterio: "id > 0")) { e -> entidades << e.id }
}
idsEntidades = entidades.join(",");

// ---------- Cadastros ----------
cfg = utilitarios.configRecursosSTN(exercicio);
cfgAnt = utilitarios.configRecursosSTN(exercicioAnt);
if (cfg.size() == 0) {
  suspender("A entidade não usa a codificação de recursos da STN em ${exercicio}. Este relatório não se aplica.");
}
mapRecursos = utilitarioCadastral.getRecursos();

// Exceção do Anexo 08 para uma entidade (CON-70837)
funcoes = "${contextoExecucao.idEntidade}" == "2934" ? "(despesa.funcao.numero = 12 or (despesa.funcao.numero = 4 and despesa.subfuncao.numero = 306))" : "despesa.funcao.numero = 12";
funcoesResto = funcoes.replace("despesa.", "");

zero = 0.0;
val = { v -> v == null ? 0.0 : Numeros.arredonda(v, 2) };
positivo = { v -> v > 0 ? v : 0.0 };
fonteDe = { mapa, recurso -> mapa[recurso] ? "${mapa[recurso].fonteDestinacao}".toString() : "" };
coDe = { mapa, recurso -> mapa[recurso] ? "${mapa[recurso].codExecucao}".toString() : "" };

// ---------- Listas de regra ----------
FONTES_IMPOSTOS = ["1500","2500","1502","2502","1718","2718"];
FONTES_FUNDEB = ["1540","1541","1542","1543","1546"];
GRUPO = ["1540": "IMP", "1541": "VAAF", "1546": "VAAF", "1542": "VAAT", "1543": "VAAR"];
SUBFUNCOES = [121,122,123,125,126,128,131,331,361,362,363,364,365,366,367,368,722,781,782,783,784,785,841,842,846];
SUBFUNCOES_L26 = [361,365,366,367];
DESCARTE_8D = ["31909109","31909110","31909112","31909113","31909115","31909116","31909118","31909119","31909123","31909124","31909128","31909129","31909130","31909131","31909136","31909137","31909201","31909203","31909403","31909404","31909406","31909413","31911310","31911312","31911321","31911323"];

// Naturezas que contam como MDE (tira consórcio 71, inativos, pensionistas, 31xx86 e os desdobramentos acima)
naturezaMDE = { n ->
  g = n.take(1);
  m = n.drop(2).take(2);
  r = false;
  if (g == "3") {
    r = m != "71" && !(n.take(6) in ["319001","319003"]) && !(n.take(2) == "31" && n.drop(4).take(2) == "86") && !(n.take(8) in DESCARTE_8D);
  } else if (g == "4") {
    r = m != "71";
  }
  retornar r;
};

FUNDEB_PRINCIPAL = ["175150": ["1540"], "171551": ["1541","1546"], "171553": ["1541","1546"], "171550": ["1542"], "171552": ["1543"]];
FUNDEB_ACESSORIA = ["132101","132102","132103","132105","132999","192251"];
ehReceitaFundeb = { n6, f ->
  r = false;
  if (FUNDEB_PRINCIPAL[n6]) {
    r = f in FUNDEB_PRINCIPAL[n6];
  } else if (n6 in FUNDEB_ACESSORIA) {
    r = f in FONTES_FUNDEB;
  }
  retornar r;
};

// A receita intra (7) segue a mesma regra da receita 1
comoReceita1 = { numero -> numero.startsWith("7") ? "1" + numero.drop(1) : numero };
criterioNaturezas = { prefixos ->
  partes = [];
  prefixos.each { p ->
    partes << "receita.natureza.numero like '${p}%'";
    partes << "receita.natureza.numero like '7${p.drop(1)}%'";
  }
  retornar "(" + partes.join(" or ") + ")";
};

// ---------- Receita (L1 a L6) ----------
IMPOSTOS = ["111250","111253","1114511","1114512","111303"];
COM_FUNDEB = ["1711511","172150","172152","171152","172151","171961","172953"]; // 20% vai para o FUNDEB
SEM_FUNDEB = ["1711512","171155"];                                             // FPM art. 159 d/e, IOF-ouro
NAT_FUNDEB = ["175150","171551","171553","171550","171552"] + FUNDEB_ACESSORIA;

receitaImpostos = 0.0;
baseFundeb = 0.0;
receitaFundeb = [IMP: 0.0, VAAF: 0.0, VAAT: 0.0, VAAR: 0.0];

receitas = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita.busca(
  campos: "valorRealizado, receita.natureza.numero, recurso.numero, deducaoExercicio.deducaoReceita.tipo",
  criterio: "entidade.id in (${idsEntidades}) and exercicio.ano = ${exercicio} and mes <= ${mes} and " + criterioNaturezas(IMPOSTOS + COM_FUNDEB + SEM_FUNDEB + NAT_FUNDEB));

percorrer (receitas) { it ->
  n = comoReceita1("${it.receita.natureza.numero}".toString());
  n6 = n.take(6);
  n7 = n.take(7);
  rec = it.recurso?.numero ?: "";
  f = fonteDe(cfg, rec);
  v = val(it.valorRealizado);

  if (n6 == "111303") {
    receitaImpostos += v;
  } else if (n6 in IMPOSTOS || n7 in IMPOSTOS) {
    if (f != "" && coDe(cfg, rec) != "5001") { receitaImpostos += v; }
  } else if (n6 in COM_FUNDEB || n7 in COM_FUNDEB || n6 in SEM_FUNDEB || n7 in SEM_FUNDEB) {
    if (it.deducaoExercicio?.deducaoReceita?.tipo != "FUNDEB") {
      receitaImpostos += v;
      if (n6 in COM_FUNDEB || n7 in COM_FUNDEB) { baseFundeb += v; }
    }
  }
  if (ehReceitaFundeb(n6, f)) { receitaFundeb[GRUPO[f]] += v; }
}

// ---------- Despesa do exercício (L11, L19, L20, L26) ----------
mde = [emp: 0.0, liq: 0.0, pag: 0.0];
empFundeb = [IMP: 0.0, VAAF: 0.0, VAAT: 0.0, VAAR: 0.0];
liqFundeb = [IMP: 0.0, VAAF: 0.0, VAAT: 0.0, VAAR: 0.0];
empL26 = 0.0;
liqL26 = 0.0;
aplicadoAteQuadrimestre = 0.0;

despesas = Dados.contabilidade.v1.balanceteMensalEmpenhos.busca(
  campos: "mes, despesa(subfuncao.numero, natureza.numero), recursoValidoExercicio.id, empenho(natureza.numero, recursoVinculoDetalhamento.recurso.id), valorEmpenhado, valorLiquidado, valorPago",
  criterio: "exercicio.ano = ${exercicio} and entidade.id in (${idsEntidades}) and ${funcoes} and resto = false and mes <= ${mes}");

percorrer (despesas) { it ->
  n = "${it.empenho?.natureza?.numero ?: it.despesa?.natureza?.numero ?: ''}".toString();
  if (n.drop(2).take(2) != "71") {
    valido = mapRecursos[it.recursoValidoExercicio?.id];
    rec = mapRecursos[it.empenho?.recursoVinculoDetalhamento?.recurso?.id]?.numero ?: (valido?.numero ?: "");
    sf = valido?.superavitFinanceiro ?: false;
    f = fonteDe(cfg, rec);
    co = coDe(cfg, rec);
    sub = Integer.valueOf("${it.despesa?.subfuncao?.numero ?: 0}".toString());
    e = val(it.valorEmpenhado);
    l = val(it.valorLiquidado);

    if (sub in SUBFUNCOES && naturezaMDE(n)) {
      if (f in FONTES_IMPOSTOS && co == "1001") {
        mde.emp += e;
        mde.liq += l;
        mde.pag += val(it.valorPago);
      }
      if (!sf && f in FONTES_FUNDEB) {
        empFundeb[GRUPO[f]] += e;
        liqFundeb[GRUPO[f]] += l;
      }
    }
    if (sub in SUBFUNCOES_L26 && f == "1500" && co == "1001") {
      empL26 += e;
      liqL26 += l;
    }
    if (f in ["2540","2541","2542","2543","2546"] && it.mes <= 4) { aplicadoAteQuadrimestre += l; }
  }
}

// ---------- Consórcios: a prestação de contas entra nas mesmas linhas ----------
prestacoes = [:];
percorrer (Dados.contabilidade.v1.despesaConsorcioPrestacaoContas.busca(
  campos: "id, valorEmpenhado, valorLiquidado, valorPago, despesaConsorcio(numeroCadastro.numero, recurso(numero, superavitFinanceiro), natureza(numero), subfuncao(numero)), despesaConsorcio.credor.nome",
  criterio: "despesaConsorcio.contrato.entidade.id in (${idsEntidades}) and data >= ${exercicio}-01-01 and data <= ${fimPeriodo} and despesaConsorcio.funcao.descricao = 'Educação' and despesaConsorcio.natureza.numero not like '__71%'")) { it ->
  chave = "${it.despesaConsorcio.numeroCadastro.numero}|${it.despesaConsorcio.credor.nome}".toString();
  if (!prestacoes[chave]) {
    prestacoes[chave] = [emp: 0.0, liq: 0.0, pag: 0.0, n: "${it.despesaConsorcio.natureza.numero}".toString(), rec: it.despesaConsorcio.recurso.numero, sf: it.despesaConsorcio.recurso.superavitFinanceiro, sub: Integer.valueOf("${it.despesaConsorcio.subfuncao.numero ?: 0}".toString())];
  }
  p = prestacoes[chave];
  // os valores são acumulados na prestação: vale o maior
  if (val(it.valorEmpenhado) > p.emp) { p.emp = val(it.valorEmpenhado); }
  if (val(it.valorLiquidado) > p.liq) { p.liq = val(it.valorLiquidado); }
  if (val(it.valorPago) > p.pag) { p.pag = val(it.valorPago); }
}
prestacoes.each { k, p ->
  if (p.sub in SUBFUNCOES && !(p.sub in [362,363,364,368]) && naturezaMDE(p.n)) {
    f = fonteDe(cfg, p.rec);
    if (f in FONTES_IMPOSTOS && coDe(cfg, p.rec) == "1001") {
      mde.emp += p.emp;
      mde.liq += p.liq;
      mde.pag += p.pag;
    }
    if (f in FONTES_FUNDEB) {
      empFundeb[GRUPO[f]] += p.emp;
      liqFundeb[GRUPO[f]] += p.liq;
    }
  }
}

// ---------- Restos a pagar (L19 e L30.1) ----------
naturezaDespesas = [:];
percorrer (Dados.contabilidade.v1.despesaOrcamentaria.busca(campos: "id, natureza.numero", criterio: "situacao not in ('EM_EXCLUSAO','EXCLUIDA') and ${funcoesResto}")) { it ->
  naturezaDespesas[it.id] = "${it.natureza.numero}".toString();
}
inscritoL30 = 0.0;
canceladoL30 = 0.0;
// separado em até abril / depois de abril porque a L19 trata o 1º quadrimestre de outro jeito
intervalos = [[ini: "${exercicio}-01-01", fim: fimDoMes(mes < 4 ? mes : 4), quadrimestre: true]];
if (mes > 4) { intervalos << [ini: "${exercicio}-05-01", fim: fimPeriodo, quadrimestre: false]; }

intervalos.each { itv ->
  restos = Dados.contabilidade.v1.movimentacaoContabilEmpenho.busca(
    campos: "despesa.id, recursoEmpenho.id, empenho.recursoVinculo.recurso.id, empenho.recursoVinculoDetalhamento.recurso.id, valorInscritoRestosPagarProcessados, valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarNaoProcessados, valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarProcessados",
    criterio: "exercicio.ano = ${exercicio} and entidade.id in (${idsEntidades}) and tipoRegistro = 'RESTO' and dataMovimentacao >= ${itv.ini} and dataMovimentacao <= ${itv.fim} and ${funcoesResto}");
  percorrer (restos) { it ->
    n = naturezaDespesas[it.despesa?.id] ?: "";
    rec = mapRecursos[it.recursoEmpenho?.id]?.numero ?: (mapRecursos[it.empenho?.recursoVinculoDetalhamento?.recurso?.id]?.numero ?: (mapRecursos[it.empenho?.recursoVinculo?.recurso?.id]?.numero ?: ""));
    f = fonteDe(cfg, rec);
    if (f != "" && n.drop(2).take(2) != "71") {
      if (f in FONTES_IMPOSTOS && coDe(cfg, rec) == "1001" && n.take(8) != "31909259" && naturezaMDE(n)) {
        inscritoL30 += val(it.valorInscritoRestosPagarNaoProcessados) + val(it.valorInscritoRestosPagarNaoProcessadosEmLiquidacao) + val(it.valorInscritoRestosPagarProcessados);
        canceladoL30 += val(it.valorCanceladoRestosPagarNaoProcessados) + val(it.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao) + val(it.valorCanceladoRestosPagarProcessados);
      }
      if (f in ["2540","2541","2542","2543","2546"]) {
        if (itv.quadrimestre) { aplicadoAteQuadrimestre += val(it.valorInscritoRestosPagarProcessados); }
        aplicadoAteQuadrimestre -= val(it.valorCanceladoRestosPagarProcessados);
      }
    }
  }
}

// ---------- Exercício anterior: superávit do FUNDEB (L19) ----------
primeiroSaldo = Dados.contabilidade.v1.operacoesBancarias.saldosIniciaisBancarios.busca(campos: "id, operacaoBancaria(exercicio(ano))", criterio: "operacaoBancaria.entidade.id > 0", primeiro: true);
implantacao = (primeiroSaldo?.operacaoBancaria?.exercicio?.ano == exercicio);

dispAnterior = 0.0;
compAnterior = 0.0;
superavitPermitido = 0.0;

if (!implantacao) {
  percorrer (Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita.busca(
    campos: "valorRealizado, receita.natureza.numero, recurso.numero",
    criterio: "entidade.id in (${idsEntidades}) and exercicio.ano = ${exercicioAnt} and " + criterioNaturezas(NAT_FUNDEB))) { it ->
    n6 = comoReceita1("${it.receita.natureza.numero}".toString()).take(6);
    if (ehReceitaFundeb(n6, fonteDe(cfgAnt, it.recurso?.numero ?: ""))) { dispAnterior += val(it.valorRealizado); }
  }
  superavitPermitido = dispAnterior * 0.1;

  percorrer (Dados.contabilidade.v1.balanceteMensalEmpenhos.busca(
    campos: "despesa.natureza.numero, recursoValidoExercicio.id, empenho(natureza.numero, recursoVinculo.recurso.id), valorEmpenhado",
    criterio: "resto = false and exercicio.ano = ${exercicioAnt} and entidade.id in (${idsEntidades}) and ${funcoes}")) { it ->
    nDespesa = "${it.despesa?.natureza?.numero ?: ''}".toString();
    n = "${it.empenho?.natureza?.numero ?: nDespesa}".toString();
    valido = mapRecursos[it.recursoValidoExercicio?.id];
    rec = mapRecursos[it.empenho?.recursoVinculo?.recurso?.id]?.numero ?: (valido?.numero ?: "");
    if (nDespesa.drop(2).take(2) != "71" && !(valido?.superavitFinanceiro ?: false) && fonteDe(cfgAnt, rec) in FONTES_FUNDEB && naturezaMDE(n)) {
      compAnterior += val(it.valorEmpenhado);
    }
  }
}

// ---------- Disponibilidade de caixa: só consulta quando muda o índice ----------
buscaSaldos = { enquadramento, ini, fim, tratar1 ->
  entidades.each { ent ->
    percorrer (Dados.contabilidade.v1.saldosDisponibilidadeRecursos.busca(
      campos: "saldoAnterior, saldoAtual, dinheiro, contaBancariaEntidade.id, recurso.id, entidade.id",
      criterio: "entidade.id = ${ent} and enquadramento = '${enquadramento}'",
      parametros: [dataInicial: ini, dataFinal: fim])) { s ->
      rec = mapRecursos[s.recurso?.id]?.numero ?: "";
      fisico = (s.dinheiro == true || (s.contaBancariaEntidade?.id ?: 0) > 0);
      tratar1(s, fonteDe(cfg, rec), coDe(cfg, rec), fisico);
    }
  }
};

dispImpostosInicio = 0.0;
dispImpostosFim = 0.0;
dispFundeb = [IMP: 0.0, VAAF: 0.0, VAAT: 0.0, VAAR: 0.0];

if (ultimo || canceladoL30 > 0 || implantacao) {
  buscaSaldos("DISPONIVEL", "${exercicio}-01-01".toString(), fimPeriodo, { s, f, co, fisico ->
    if (fisico) {
      if (f == "1500" && co == "1001") { dispImpostosFim += val(s.saldoAtual); }
      if (f in FONTES_IMPOSTOS && co == "1001") { dispImpostosInicio += val(s.saldoAnterior); }
      if (implantacao && f in ["1540","2540","1541","2541","1542","2542","1543","2543"]) { dispAnterior += val(s.saldoAnterior); }
    }
  });
}
if (implantacao) {
  buscaSaldos("COMPROMETIDO", "${exercicio}-01-01".toString(), fimPeriodo, { s, f, co, fisico ->
    if (f in ["1540","2540","1541","2541","1542","2542","1543","2543"]) { compAnterior += val(s.saldoAnterior); }
  });
  linhaSTN = Dados.contabilidade.v1.siconfiRREOAnexoIII.busca(
    campos: "cod_conta, periodo, valor, coluna",
    parametros: ["exercicio": exercicioAnt]).collect{ it }.find{ it.periodo == "6" && it.cod_conta == "RREO3TransferenciasDoFUNDEB" && it.coluna == "TOTAL (ÚLTIMOS 12 MESES)" };
  if (linhaSTN?.valor != null) { superavitPermitido = Numeros.numero(linhaSTN.valor) * 0.1; }
}
if (ultimo) {
  buscaSaldos("DISPONIVEL", fimPeriodo, fimPeriodo, { s, f, co, fisico ->
    if (fisico && f in FONTES_FUNDEB) { dispFundeb[GRUPO[f]] += val(s.saldoAnterior); }
  });
}

// ---------- Apuração ----------
somaGrupos = { mapa -> mapa.IMP + mapa.VAAF + mapa.VAAT + mapa.VAAR };

// L22 e L23
despesaConsiderada = ultimo ? mde.emp : mde.liq;
destinadoFundeb = positivo(baseFundeb) * 0.2;

// L18 -> L24: FUNDEB recebido e não aplicado acima de 10%
totalFundeb = somaGrupos(receitaFundeb);
despesaFundeb = ultimo ? somaGrupos(empFundeb) : somaGrupos(liqFundeb);
restosFundebSemCaixa = 0.0;
if (ultimo) {
  ["IMP","VAAF","VAAT","VAAR"].each { g1 ->
    restosFundebSemCaixa += positivo(positivo(empFundeb[g1] - liqFundeb[g1]) - positivo(dispFundeb[g1]));
  }
}
naoAplicado = positivo(totalFundeb - despesaFundeb);
aposAjuste = positivo(naoAplicado + restosFundebSemCaixa - positivo(despesaFundeb - totalFundeb));
fundebNaoAplicado = positivo(aposAjuste - positivo(totalFundeb) * 0.1);

// L19 -> L25: superávit do FUNDEB do ano anterior não aplicado até o 1º quadrimestre
superavitAnterior = positivo(dispAnterior - compAnterior);
if (superavitManual != null) { superavitAnterior = Numeros.numero(superavitManual); }
if (permitidoManual != null) { superavitPermitido = Numeros.numero(permitidoManual); }
superavitNaoAplicado = 0.0;
if (aplicadoAteQuadrimestre < superavitAnterior) {
  superavitNaoAplicado = (superavitAnterior <= superavitPermitido ? superavitAnterior : superavitPermitido) - aplicadoAteQuadrimestre;
}

// L26: restos não processados sem disponibilidade (só no 6º bimestre)
restosSemDisponibilidade = ultimo ? positivo((empL26 - liqL26) - positivo(dispImpostosFim)) : 0.0;

// L27: cancelamento de restos inscritos com disponibilidade
limiteL30 = positivo(dispImpostosInicio);
if (inscritoL30 <= limiteL30) { limiteL30 = inscritoL30; }
restosCancelados = canceladoL30 > limiteL30 ? limiteL30 : canceladoL30;

// L28 e L29
totalAplicado = despesaConsiderada + destinadoFundeb - fundebNaoAplicado - superavitNaoAplicado - restosSemDisponibilidade - restosCancelados;
minimoExigido = positivo(receitaImpostos) * 0.25;
percentual = receitaImpostos > 0 ? (totalAplicado / receitaImpostos) * 100 : 0.0;
diferenca = totalAplicado - minimoExigido;

fonte.inserirLinha([
  periodo: "01/01/${exercicio} a ${utilitarios.ultimoDiaMes(mes, exercicio).formatar('dd/MM/yyyy')}".toString(),
  bimestre: "${numBimestre}º bimestre".toString(),
  regra: ultimo ? "Despesa empenhada, menos os restos a pagar não processados sem disponibilidade financeira" : "Despesa liquidada (empenho ainda não liquidado não entra)",
  receitaImpostos: Numeros.arredonda(receitaImpostos, 2),
  empenhado: Numeros.arredonda(mde.emp, 2),
  liquidado: Numeros.arredonda(mde.liq, 2),
  pago: Numeros.arredonda(mde.pag, 2),
  percentual: Numeros.arredonda(percentual, 2),
  despesaConsiderada: Numeros.arredonda(despesaConsiderada, 2),
  destinadoFundeb: Numeros.arredonda(destinadoFundeb, 2),
  fundebNaoAplicado: Numeros.arredonda(fundebNaoAplicado, 2),
  superavitNaoAplicado: Numeros.arredonda(superavitNaoAplicado, 2),
  restosSemDisponibilidade: Numeros.arredonda(restosSemDisponibilidade, 2),
  restosCancelados: Numeros.arredonda(restosCancelados, 2),
  totalAplicado: Numeros.arredonda(totalAplicado, 2),
  minimoExigido: Numeros.arredonda(minimoExigido, 2),
  diferenca: Numeros.arredonda(diferenca, 2),
  situacao: diferenca >= 0 ? "Mínimo de 25% atingido" : "Abaixo do mínimo de 25%"
]);

retornar fonte;
// 2026-12-15
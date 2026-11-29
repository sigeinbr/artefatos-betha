// =============================================================================
// CONFERENCIA DA ARRECADACAO: TRIBUTOS x CONTABIL PELO DE-PARA - fonte dinamica
//
// Spec:  docs/superpowers/specs/2026-09-30-conferencia-arrecadacao-tributos-contabil-design.md
// Plano: docs/superpowers/plans/2026-09-30-conferencia-arrecadacao-tributos-contabil.md
// Prova: logs/log_zz_diag_conferencia_tributos_contabil.txt (Resende, ago/2026)
//
// Por natureza de receita que aparece no de-para, no periodo (datas):
//   TRIBUTOS: pagos pela dataCredito (+) e estornados pela dataHoraEstorno (-),
//             levados a natureza pelo de-para (DESCRICAO da receita + TIPO).
//             bruto   = valor pago + valorDescontoConcedido*
//             deducao = valorDescontoConcedido*
//   CONTABIL: so o que veio da INTEGRACAO (arrecadacao.origemIntegracao = true)
//             entra na comparacao; o lancado sem integracao sai na coluna
//             contSemIntegracao, so para informar (IRRF da folha, restituicoes,
//             e arrecadacao de tributo digitada a mao - que e o erro a olhar).
//             bruto   = arrecadacao diaria (receitas.arrecadacoesOrcamentarias)
//                       no periodo - anulacao com data no periodo
//                       (recursos.receitas.anulacoes.arrecadacoes);
//                       jan-ago/2026 = balancete, centavo a centavo.
//             deducao = Dados.contabilidade.v1.deducao.arrecadacaoOrcamentaria,
//                       tipo DESCONTOS_CONCEDIDOS, pela data da arrecadacao
//                       (ago/2026 = balancete, centavo a centavo). FUNDEB fora.
//
// tipoLinha:  N natureza | R receita do Tributos (abaixo de toda N impressa)
//             X natureza sem receita do Tributos no de-para, mas com valor no Contabil
//             T total geral | H titulo do quadro sem de-para | S sem de-para
//
// Parametros (cadastrar na aba Parametros; mesmos nomes da fonte de
// arrecadacao do Tributos):
//   dataInicial          data              obrigatorio
//   dataFinal            data              obrigatorio (mesmo exercicio)
//   p_somenteDiferencas  lista S/N         opcional (padrao N)
//   p_contaBancaria      lista (multipla) opcional - contas bancarias do Contabil
//                        (valor = id da contaBancariaEntidade). Filtra os dois
//                        lados: no Tributos pelos convenios da mesma conta, casados
//                        por NOME DO BANCO + AGENCIA + CONTA-DIGITO.
// =============================================================================

utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
  tipoLinha: Esquema.caracter,
  ordem: Esquema.inteiro,
  naturezaNumero: Esquema.caracter,
  naturezaDescricao: Esquema.caracter,
  receitaTributos: Esquema.caracter,
  tribBruto: Esquema.numero,
  contBruto: Esquema.numero,
  difBruto: Esquema.numero,
  contSemIntegracao: Esquema.numero,
  tribDeducao: Esquema.numero,
  contDeducao: Esquema.numero,
  difDeducao: Esquema.numero,
  temDiferenca: Esquema.caracter,
  periodo: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

// -----------------------------------------------------------------------------
// PARAMETROS
// -----------------------------------------------------------------------------
pDataInicial = parametros.dataInicial?.valor;
pDataFinal = parametros.dataFinal?.valor;
somenteDif = "" + (parametros.p_somenteDiferencas?.selecionado?.valor ?: "N");

if(!pDataInicial || !pDataFinal){
  suspender "Informe a data inicial e a data final."
}
if(pDataInicial > pDataFinal){
  suspender "A data inicial nao pode ser maior que a data final."
}

dataIni = pDataInicial.format("yyyy-MM-dd");
dataFim = pDataFinal.format("yyyy-MM-dd");
p_exercicio = pDataInicial.format("yyyy").toInteger();
if(pDataFinal.format("yyyy").toInteger() != p_exercicio){
  suspender "A data inicial e a data final precisam ser do mesmo exercicio."
}
periodo = "Período: " + pDataInicial.format("dd/MM/yyyy") + " a " + pDataFinal.format("dd/MM/yyyy");
imprimir "PERIODO " + dataIni + " a " + dataFim + " | somente diferencas: " + somenteDif;

// -----------------------------------------------------------------------------
// FILTRO POR CONTA BANCARIA (opcional)
// -----------------------------------------------------------------------------
// chave = NOME DO BANCO | agencia | conta-digito (so digitos, sem zero a esquerda).
// O Contabil nao tem o numero do banco, so o nome - e o nome e igual no Tributos.
soDigitos = { v ->
  s = ("" + (v ?: "")).expressao(~/[^0-9]/).substituirPor("")
  s = s.expressao(~/^0+/).substituirPor("")
  return s ?: "0"
}
chaveConta = { bancoNome, agencia, conta, digito ->
  return ("" + (bancoNome ?: "")).toUpperCase().trim() + "|" + soDigitos(agencia) + "|" + soDigitos(conta) + "-" + soDigitos(digito)
}

contasSel = [];
try {
  contasSel = (parametros.p_contaBancaria?.selecionados?.valor ?: []).collect{ c -> "" + c }
} catch(eSel) {
  try {
    umaConta = parametros.p_contaBancaria?.selecionado?.valor
    if(umaConta){
      contasSel = ["" + umaConta]
    }
  } catch(eSel2) {
    contasSel = []
  }
}
filtraConta = contasSel.size() > 0;
contasOk = [:];       // id da conta do Contabil selecionada -> "S"
conveniosOk = [:];    // id do convenio do Tributos na mesma conta -> "S"

if(filtraConta){
  contasSel.each{ c -> contasOk[c] = "S" }
  chavesSel = [:]
  nomesContas = []
  Dados.contabilidade.v1.contasBancariasEntidades.busca(campos: "id, descricao, conta(numero, digito, agencia(numeroAgencia, digitoAgencia, banco(nome, sigla)))").each{ c ->
    if(contasOk["" + c.id]){
      k = chaveConta(c.conta?.agencia?.banco?.nome, c.conta?.agencia?.numeroAgencia, c.conta?.numero, c.conta?.digito)
      chavesSel[k] = "S"
      nomesContas << ("" + (c.conta?.agencia?.banco?.sigla ?: c.conta?.agencia?.banco?.nome ?: "") + " ag " + (c.conta?.agencia?.numeroAgencia ?: "") + " c/c " + (c.conta?.numero ?: "") + "-" + (c.conta?.digito ?: ""))
      imprimir "CONTA SELECIONADA [" + c.id + "] " + c.descricao + " | chave " + k
    }
  }
  Dados.tributos.v2.convenios.busca(campos: "id, contaBancaria, dvContaBancaria, agenciaBancaria(nroAgencia, banco(nome))").each{ cv ->
    k = chaveConta(cv.agenciaBancaria?.banco?.nome, cv.agenciaBancaria?.nroAgencia, cv.contaBancaria, cv.dvContaBancaria)
    if(chavesSel[k]){
      conveniosOk["" + cv.id] = "S"
    }
  }
  imprimir "CONVENIOS DO TRIBUTOS NAS CONTAS: " + conveniosOk.keySet()
  periodo = periodo + "  |  Conta(s): " + nomesContas.join("; ")
  if(conveniosOk.size() == 0){
    periodo = periodo + "  |  Nenhum convênio do Tributos nesta(s) conta(s)"
  }
}

configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idNaturezaReceita = configuracoesOrcamentarias.find{ item -> item.configuracao == "NATUREZA_RECEITA" };
mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);

// -----------------------------------------------------------------------------
// 1. DE-PARA: "DESCRICAO|TIPO" -> natureza
// -----------------------------------------------------------------------------
dePara = [:];
ambiguo = [:];
naturezasDoDePara = [:];
descNatureza = [:];

Dados.contabilidade.v1.receitasTributacaoExercicio.busca(criterio: "exercicio.ano = " + p_exercicio, campos: "receitaTributacao(id, descricao, tipo), receitaOrcamentaria(id, natureza(numero, descricao))").each{ r ->
  kDP = ("" + (r.receitaTributacao?.descricao ?: "")).toUpperCase().trim() + "|" + r.receitaTributacao?.tipo
  nat = "" + (r.receitaOrcamentaria?.natureza?.numero ?: "")
  if(nat){
    if(dePara[kDP] && dePara[kDP] != nat){
      ambiguo[kDP] = dePara[kDP] + " / " + nat
    }
    dePara[kDP] = nat
    naturezasDoDePara[nat] = "S"
    descNatureza[nat] = "" + (r.receitaOrcamentaria?.natureza?.descricao ?: "")
  }
}
imprimir "DE-PARA " + dePara.size() + " receita+tipo | naturezas " + naturezasDoDePara.size() + " | ambiguos " + ambiguo.size();
ambiguo.each{ k, v ->
  imprimir "AMBIGUO " + k + " -> " + v
}

// -----------------------------------------------------------------------------
// 2. TRIBUTOS
// -----------------------------------------------------------------------------
classificacoes = ["Tributo", "Correção", "Juros", "Multa"];
tipoExercicio  = ["TRIBUTO", "CORRECAO", "JUROS", "MULTA"];
tipoDivida     = ["DIVIDA_ATIVA", "CORRECAO_DIVIDA_ATIVA", "JUROS_DIVIDA_ATIVA", "MULTA_DIVIDA_ATIVA"];
camposPago = [
  ["valorPagoLancado"],
  ["valorPagoCorrecao", "valorPagoCorrecaoParcelada"],
  ["valorPagoJuros", "valorPagoJurosParcelado"],
  ["valorPagoMulta", "valorPagoMultaParcelada"]
];
camposConcedido = ["valorDescontoConcedidoLancado", "valorDescontoConcedidoCorrecao", "valorDescontoConcedidoJuros", "valorDescontoConcedidoMulta"];

listaCampos = [];
for (i in 0..3) {
  camposPago[i].each{ f -> listaCampos << f }
  listaCampos << camposConcedido[i]
}
// so o que a conta usa: o filtro por dataCredito/dataHoraEstorno nao precisa
// que o campo venha na resposta (cada campo a mais pesa em ~35 mil detalhes/mes)
camposBusca = "receita(descricao, abreviatura), divida(id), pagamento(idConvenio), " + listaCampos.join(", ");

tribBrutoNat = [:];    // natureza -> bruto
tribDedNat = [:];      // natureza -> deducao
tribBrutoRec = [:];    // "natureza|rotulo" -> bruto
tribDedRec = [:];      // "natureza|rotulo" -> deducao
rotuloDaChave = [:];   // "natureza|rotulo" -> rotulo
semDePara = [:];       // rotulo -> bruto
qtdDetalhes = 0;

acumular = { detalhes, sinal ->
  detalhes.each{ d ->
    if(filtraConta && !conveniosOk["" + (d.pagamento?.idConvenio ?: 0)]){
      return
    }
    qtdDetalhes = qtdDetalhes + 1
    descU = ("" + (d.receita?.descricao ?: "")).toUpperCase().trim()
    ehDivida = d.divida?.id ? true : false
    for (i in 0..3) {
      pago = 0.0
      camposPago[i].each{ f -> pago = pago + (d."$f" ?: 0.0) }
      conc = d."${camposConcedido[i]}" ?: 0.0
      if(pago != 0.0 || conc != 0.0){
        if(ehDivida){
          tipoDP = tipoDivida[i] + "_TRIBUTARIA"
          if(!dePara[descU + "|" + tipoDP] && dePara[descU + "|" + tipoDivida[i] + "_NAO_TRIBUTARIA"]){
            tipoDP = tipoDivida[i] + "_NAO_TRIBUTARIA"
          }
        } else {
          tipoDP = tipoExercicio[i]
        }
        rotulo = "" + (d.receita?.abreviatura ?: "") + " - " + (d.receita?.descricao ?: "") + " / " + (ehDivida ? "Dívida Ativa" : "Exercício") + " - " + classificacoes[i]
        bruto = (pago + conc) * sinal
        ded = conc * sinal
        nat = dePara[descU + "|" + tipoDP]
        if(nat){
          tribBrutoNat[nat] = (tribBrutoNat[nat] ?: 0.0) + bruto
          tribDedNat[nat] = (tribDedNat[nat] ?: 0.0) + ded
          kR = nat + "|" + rotulo
          rotuloDaChave[kR] = rotulo
          tribBrutoRec[kR] = (tribBrutoRec[kR] ?: 0.0) + bruto
          tribDedRec[kR] = (tribDedRec[kR] ?: 0.0) + ded
        } else {
          semDePara[rotulo] = (semDePara[rotulo] ?: 0.0) + bruto
        }
      }
    }
  }
}

filtroPagos = "dataCredito >= '" + dataIni + "' and dataCredito <= '" + dataFim + "'";
acumular(Dados.tributos.v2.pagamentos.detalhes.busca(criterio: filtroPagos, campos: camposBusca, parametros: [incluirEstornados: true]), 1.0);
filtroEstornados = "dataHoraEstorno >= '" + dataIni + "T00:00:00' and dataHoraEstorno <= '" + dataFim + "T23:59:59'";
acumular(Dados.tributos.v2.pagamentos.detalhes.busca(criterio: filtroEstornados, campos: camposBusca, parametros: [incluirEstornados: true]), -1.0);
imprimir "TRIBUTOS " + qtdDetalhes + " detalhes (pagos + estornados)";

// -----------------------------------------------------------------------------
// 3. CONTABIL
// -----------------------------------------------------------------------------
contBrutoNat = [:];     // integracao
contManualNat = [:];    // sem integracao (so informa)
contDedNat = [:];

ehIntegracao = { origem -> ("" + origem) == "true" }

// 3a. bruto: arrecadacao diaria no periodo, separada pela origem
criterioArr = "exercicio.ano = " + p_exercicio + " and arrecadacao.data >= " + dataIni + " and arrecadacao.data <= " + dataFim;
Dados.contabilidade.v1.receitas.arrecadacoesOrcamentarias.busca(criterio: criterioArr, campos: "valor, arrecadacao(id, data, origemIntegracao, contaBancariaEntidade(id)), receitaOrcamentaria(id, natureza(numero, descricao))").each{ a ->
  natC = "" + (a.receitaOrcamentaria?.natureza?.numero ?: "")
  integ = ehIntegracao(a.arrecadacao?.origemIntegracao)
  // natureza fora do de-para so entra se veio da INTEGRACAO: e a integracao
  // lancando onde o de-para nao conhece (sem integracao seria FPM, ICMS...)
  if((naturezasDoDePara[natC] || integ) && (!filtraConta || contasOk["" + a.arrecadacao?.contaBancariaEntidade?.id])){
    if(!descNatureza[natC]){
      descNatureza[natC] = "" + (a.receitaOrcamentaria?.natureza?.descricao ?: "") + " (FORA DO DE-PARA)"
    }
    if(integ){
      contBrutoNat[natC] = (contBrutoNat[natC] ?: 0.0) + (a.valor ?: 0.0)
    } else {
      contManualNat[natC] = (contManualNat[natC] ?: 0.0) + (a.valor ?: 0.0)
    }
  }
}

// 3b. menos a anulacao com data no periodo (poucas por ano: filtra a data aqui).
// A origem da arrecadacao anulada nao foi provada nesta fonte: se o campo for
// recusado, busca sem ele e desconta da integracao (avisa no log).
qtdAnul = 0;
camposAnulBase = "valor, receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao(id, data, valor), receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.natureza(numero)";
descontarAnulacao = { x, comOrigem ->
  natC = "" + (x.receitaAnulacaoArrecadacao?.receitaArrecadacao?.receitaOrcamentaria?.natureza?.numero ?: "")
  dataAnul = x.receitaAnulacaoArrecadacao?.anulacaoArrecadacao?.anulacao?.data
  diaAnul = dataAnul ? dataAnul.format("yyyy-MM-dd") : ""
  contaAnul = "" + x.receitaAnulacaoArrecadacao?.receitaArrecadacao?.arrecadacao?.contaBancariaEntidade?.id
  integAnul = comOrigem && ehIntegracao(x.receitaAnulacaoArrecadacao?.receitaArrecadacao?.arrecadacao?.origemIntegracao)
  if((naturezasDoDePara[natC] || integAnul) && diaAnul >= dataIni && diaAnul <= dataFim && (!filtraConta || (comOrigem && contasOk[contaAnul]))){
    if(!comOrigem || ehIntegracao(x.receitaAnulacaoArrecadacao?.receitaArrecadacao?.arrecadacao?.origemIntegracao)){
      contBrutoNat[natC] = (contBrutoNat[natC] ?: 0.0) - (x.valor ?: 0.0)
    } else {
      contManualNat[natC] = (contManualNat[natC] ?: 0.0) - (x.valor ?: 0.0)
    }
    qtdAnul = qtdAnul + 1
  }
}
try {
  Dados.contabilidade.v1.recursos.receitas.anulacoes.arrecadacoes.busca(criterio: "exercicio.ano = " + p_exercicio, campos: camposAnulBase + ", receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao(id, origemIntegracao, contaBancariaEntidade(id))").each{ x -> descontarAnulacao(x, true) }
} catch(eAnul) {
  imprimir "AVISO anulacao sem origem/conta da arrecadacao (" + eAnul + ") - descontada da integracao" + (filtraConta ? "; com filtro de conta ela NAO e descontada" : "")
  qtdAnul = 0
  Dados.contabilidade.v1.recursos.receitas.anulacoes.arrecadacoes.busca(criterio: "exercicio.ano = " + p_exercicio, campos: camposAnulBase).each{ x -> descontarAnulacao(x, false) }
}
imprimir "CONTABIL anulacoes descontadas no periodo: " + qtdAnul;

// 3c. deducao "Descontos Concedidos" pela data da arrecadacao (vem positiva)
criterioDed = "exercicio.ano = " + p_exercicio + " and receitaArrecadacao.arrecadacao.data >= " + dataIni + " and receitaArrecadacao.arrecadacao.data <= " + dataFim;
Dados.contabilidade.v1.deducao.arrecadacaoOrcamentaria.busca(criterio: criterioDed, campos: "valor, receitaArrecadacao(arrecadacao(id, data, origemIntegracao, contaBancariaEntidade(id)), receitaOrcamentaria(natureza(numero))), deducaoReceitaExercicio(deducaoReceita(id, tipo))").each{ x ->
  natC = "" + (x.receitaArrecadacao?.receitaOrcamentaria?.natureza?.numero ?: "")
  if((naturezasDoDePara[natC] || ehIntegracao(x.receitaArrecadacao?.arrecadacao?.origemIntegracao)) && (!filtraConta || contasOk["" + x.receitaArrecadacao?.arrecadacao?.contaBancariaEntidade?.id]) && ("" + (x.deducaoReceitaExercicio?.deducaoReceita?.tipo ?: "")) == "DESCONTOS_CONCEDIDOS"){
    if(ehIntegracao(x.receitaArrecadacao?.arrecadacao?.origemIntegracao)){
      contDedNat[natC] = (contDedNat[natC] ?: 0.0) + (x.valor ?: 0.0)
    } else {
      imprimir "DEDUCAO SEM INTEGRACAO (fora da comparacao) " + natC + " = " + x.valor
    }
  }
}

// -----------------------------------------------------------------------------
// 4. LINHAS
// -----------------------------------------------------------------------------
todas = [:];
tribBrutoNat.each{ k, v -> todas[k] = "S" };
contBrutoNat.each{ k, v -> todas[k] = "S" };
contDedNat.each{ k, v -> todas[k] = "S" };
contManualNat.each{ k, v -> todas[k] = "S" };

ordem = 0;
totTB = 0.0;
totCB = 0.0;
totTD = 0.0;
totCD = 0.0;
totCM = 0.0;
qtdDif = 0;

todas.sort{ x, y -> x.key <=> y.key }.each{ nat, s ->
  tb = Numeros.arredonda(tribBrutoNat[nat] ?: 0.0, 2)
  cb = Numeros.arredonda(contBrutoNat[nat] ?: 0.0, 2)
  cm = Numeros.arredonda(contManualNat[nat] ?: 0.0, 2)
  td = Numeros.arredonda(tribDedNat[nat] ?: 0.0, 2)
  cdBruto = Numeros.arredonda(contDedNat[nat] ?: 0.0, 2)
  cd = cdBruto < 0 ? -cdBruto : cdBruto
  difB = tb - cb
  difD = td - cd
  tem = (difB != 0 || difD != 0)
  if(tem){
    qtdDif = qtdDif + 1
  }
  totTB = totTB + tb
  totCB = totCB + cb
  totTD = totTD + td
  totCD = totCD + cd
  totCM = totCM + cm

  if(somenteDif != "S" || tem){
    ordem = ordem + 1
    fonte.inserirLinha([
      tipoLinha: "N",
      ordem: ordem,
      naturezaNumero: utilitarios.formatarCampo(mascaraNaturezaReceita, nat),
      naturezaDescricao: descNatureza[nat] ?: "(FORA DO DE-PARA)",
      receitaTributos: "",
      tribBruto: tb,
      contBruto: cb,
      difBruto: difB,
      contSemIntegracao: cm,
      tribDeducao: td,
      contDeducao: cd,
      difDeducao: difD,
      temDiferenca: tem ? "S" : "N",
      periodo: periodo
    ])
    imprimir "NAT " + nat + " | " + tb + " | " + cb + " | " + difB + " | sem integracao " + cm + " | " + td + " | " + cd + " | " + difD
  }

  // detalhamento: as receitas do Tributos de TODA natureza impressa; se nenhuma
  // cai nela pelo de-para e o Contabil tem valor, uma linha X explica o vazio
  if(somenteDif != "S" || tem){
    recsDaNat = tribBrutoRec.findAll{ k, v -> k.take(nat.length() + 1) == nat + "|" }
    if(recsDaNat.size() == 0 && (cb != 0 || cm != 0 || cd != 0)){
      ordem = ordem + 1
      fonte.inserirLinha([
        tipoLinha: "X",
        ordem: ordem,
        naturezaNumero: "",
        naturezaDescricao: "",
        receitaTributos: "Nenhuma receita do Tributos cai nesta natureza pelo de-para atual - conferir o de-para ou a classificação no Contábil.",
        tribBruto: 0.0,
        contBruto: 0.0,
        difBruto: 0.0,
        contSemIntegracao: 0.0,
        tribDeducao: 0.0,
        contDeducao: 0.0,
        difDeducao: 0.0,
        temDiferenca: tem ? "S" : "N",
        periodo: periodo
      ])
    }
    recsDaNat.sort{ x, y -> x.key <=> y.key }.each{ kR, vR ->
      ordem = ordem + 1
      fonte.inserirLinha([
        tipoLinha: "R",
        ordem: ordem,
        naturezaNumero: "",
        naturezaDescricao: "",
        receitaTributos: rotuloDaChave[kR],
        tribBruto: Numeros.arredonda(vR, 2),
        contBruto: 0.0,
        difBruto: 0.0,
        contSemIntegracao: 0.0,
        tribDeducao: Numeros.arredonda(tribDedRec[kR] ?: 0.0, 2),
        contDeducao: 0.0,
        difDeducao: 0.0,
        temDiferenca: tem ? "S" : "N",
        periodo: periodo
      ])
    }
  }
}

ordem = ordem + 1;
fonte.inserirLinha([
  tipoLinha: "T",
  ordem: ordem,
  naturezaNumero: "",
  naturezaDescricao: "TOTAL GERAL (" + qtdDif + " de " + todas.size() + " naturezas com diferença)",
  receitaTributos: "",
  tribBruto: totTB,
  contBruto: totCB,
  difBruto: totTB - totCB,
  contSemIntegracao: totCM,
  tribDeducao: totTD,
  contDeducao: totCD,
  difDeducao: totTD - totCD,
  temDiferenca: (qtdDif > 0 ? "S" : "N"),
  periodo: periodo
]);
imprimir "TOTAL | " + totTB + " | " + totCB + " | " + (totTB - totCB) + " | sem integracao " + totCM + " | " + totTD + " | " + totCD + " | " + (totTD - totCD) + " | naturezas com diferenca " + qtdDif + " de " + todas.size();

if(semDePara.size() > 0){
  ordem = ordem + 1
  fonte.inserirLinha([
    tipoLinha: "H",
    ordem: ordem,
    naturezaNumero: "",
    naturezaDescricao: "RECEITAS DO TRIBUTOS SEM NATUREZA NO DE-PARA",
    receitaTributos: "",
    tribBruto: 0.0,
    contBruto: 0.0,
    difBruto: 0.0,
    contSemIntegracao: 0.0,
    tribDeducao: 0.0,
    contDeducao: 0.0,
    difDeducao: 0.0,
    temDiferenca: "S",
    periodo: periodo
  ])
  semDePara.sort{ x, y -> x.key <=> y.key }.each{ k, v ->
    ordem = ordem + 1
    fonte.inserirLinha([
      tipoLinha: "S",
      ordem: ordem,
      naturezaNumero: "",
      naturezaDescricao: "",
      receitaTributos: k,
      tribBruto: Numeros.arredonda(v, 2),
      contBruto: 0.0,
      difBruto: 0.0,
      contSemIntegracao: 0.0,
      tribDeducao: 0.0,
      contDeducao: 0.0,
      difDeducao: 0.0,
      temDiferenca: "S",
      periodo: periodo
    ])
    imprimir "SEM DE-PARA " + k + " = " + v
  }
}

retornar fonte;

// Conferência: roda o próprio componente do Anexo 08 - RJ e devolve só os totais usados no índice
anexo8 = importar "componente_rreo_anexo8_2026_rj";
periodos = [[ano: 2026, mes: 12], [ano: 2025, mes: 12], [ano: 2026, mes: 4]]; // 10/2026 conferido na versão 7
textoFinal = "";
ids = [];
percorrer (Dados.suite.licenciamento.v1.entidades.busca(campos: "id", criterio: "id > 0")) { e -> ids << e.id }

periodos.each { p ->
  dados = anexo8.dadosAnexo8MDE(exercicio: p.ano, consolidado: "S", listaEntidade: ids, emissao: "M", periodo: p.mes, ehPortalGestor: "N", ratearDespesas: "N",
    matriculasEducacaoInfantilCreche: 0, matriculasEducacaoInfantilPreEscola: 0, matriculasEnsinoFundamental: 0, matriculasEnsinoMedio: 0, matriculasEnsinoProfissional: 0, matriculasEnsinoSuperior: 0, matriculasEducacaoJovensAdultos: 0, matriculasEducacaoEspecial: 0,
    superavitResidual: nulo, complementacaoVaat: nulo, complementacaoIEI: nulo, superavitImpostosTransferencias: nulo, isSuperavitManual: false, superavitPermitidoImpostosTransferencias: nulo, isSuperavitPermitidoManual: false, disponibilidadeFinanceiraFundeb: nulo, disponibilidadeFinanceiraSalarioEducacao: nulo, codigoAssinatura: nulo);

  dados.each { k, b ->
    lim = b.listaLimiteMinimoConstitucional;
    d = b.listaDespesasMDE;
    r = b.listaReceitasImpostos;
    textoFinal += " ### ${p.mes}/${p.ano}: " + "L3 ${r.totalTotalReceitasImpostosRealizadasAteBimestre} ; L20d ${d.totalDespesasMDEEmpenhada} ; L20e ${d.totalDespesasMDELiquidada} ; L20f ${d.totalDespesasMDEPaga} ; L22 ${lim.linha22} ; L23 ${lim.linha23} ; L24 ${lim.linha24} ; L25 ${lim.linha25} ; L26 ${lim.linha26} ; L27 ${lim.linha27} ; L28 ${lim.linha28} ; L29 ${lim.linha29_perc_aplicado}";
  }
}
suspender("CONFERENCIA ${textoFinal}");

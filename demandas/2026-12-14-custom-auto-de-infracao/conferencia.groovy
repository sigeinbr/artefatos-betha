// [AGENTE] Conferência - gestao-fiscal (só leitura): confere a emissão do auto de infração por outro caminho
gf = Dados.gestaoFiscal.v1;
idEmissao = parametros.identificadorEmissao?.valor;

emissoes = gf.autoDeInfracao.emitir.busca(parametros: ["id": idEmissao]);
qtdEmissoes = 0;
idsEmissao = "";
percorrer (emissoes) {
  qtdEmissoes = qtdEmissoes + 1;
  idsEmissao = idsEmissao + " [" + item.id + " auto=" + item.idAuto + " ano=" + item.ano + "]";
}

auto10 = gf.autoInfracao.busca(criterio: "codigo = 10", primeiro: true);
infr10 = 0; pen10 = 0; leg10 = 0;
se (auto10 != nulo) {
  percorrer (gf.autoInfracao.infracoes.busca(parametros: [idAuto: auto10.id])) {
    infr10 = infr10 + 1;
    se ((item.infracao?.penalidade ?: "").trim() != "") { pen10 = pen10 + 1; }
    se ((item.infracao?.legislacao ?: "").trim() != "") { leg10 = leg10 + 1; }
  }
}

suspender("CONFERENCIA emissoes=" + qtdEmissoes + idsEmissao + " | auto10 id=" + auto10?.id + " sigla=" + auto10?.sigla + " codigo=" + auto10?.codigo + " ano=" + auto10?.ano + " descricaoTam=" + (auto10?.descricao ?: "").length() + " infracoes=" + infr10 + " comPenalidade=" + pen10 + " comLegislacao=" + leg10);
// 2026-12-14
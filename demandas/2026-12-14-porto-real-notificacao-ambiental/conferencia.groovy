// [AGENTE] Conferência - gestao-fiscal (só leitura)
// Lista notificações fiscais que têm auto e, para a de maior id, conta infrações e fiscais por outro caminho (autos da notificação).
gf = Dados.gestaoFiscal.v1;
idInformado = nulo;

qtd = 0;
qtdComAuto = 0;
ultimas = "";
alvo = nulo;
percorrer (gf.notificacaoFiscal.busca(campos: "id, nroNotificacao, ano, auto(id, codigo, ano)")) {
  qtd = qtd + 1;
  se (item.auto?.id != nulo) {
    qtdComAuto = qtdComAuto + 1;
    se (alvo == nulo || item.id > alvo.id) { alvo = item; }
    se (qtdComAuto <= 15) { ultimas = ultimas + " [nf=" + item.id + " n=" + item.nroNotificacao + "/" + item.ano + " auto=" + item.auto.id + "]"; }
  }
  se (idInformado != nulo && "${item.id}" == "${idInformado}") { alvo = item; }
}

resumo = "";
se (alvo != nulo) {
  a = gf.autoInfracao.busca(criterio: "id = " + alvo.auto.id, primeiro: true);
  qInf = 0;
  percorrer (gf.autoInfracao.infracoes.busca(parametros: [idAuto: alvo.auto.id])) { qInf = qInf + 1; }
  qFis = 0;
  percorrer (gf.autoInfracao.autoridadesFiscais.busca(parametros: [idAuto: alvo.auto.id])) { qFis = qFis + 1; }
  d = "${a?.descricao ?: ''}";
  resumo = " | alvo nf=" + alvo.id + " n=" + alvo.nroNotificacao + "/" + alvo.ano + " auto=" + a?.sigla + "-" + a?.codigo + "/" + a?.ano + " contribuinte_tem_doc=" + ("${a?.contribuinte?.cpfCnpj ?: ''}" != "") + " descricao_chars=" + d.length() + " infracoes=" + qInf + " fiscais=" + qFis;
}

suspender("CONFERENCIA notificacoes=" + qtd + " com_auto=" + qtdComAuto + resumo + " | " + ultimas);
// 2026-12-14
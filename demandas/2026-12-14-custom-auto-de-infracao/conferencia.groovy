// [AGENTE] Conferência - gestao-fiscal (só leitura): confere a emissão do auto de infração por outro caminho
gf = Dados.gestaoFiscal.v1;
idEmissao = parametros.identificadorEmissao?.valor;

emissoes = gf.autoDeInfracao.emitir.busca(parametros: ["id": idEmissao]);
qtdEmissoes = 0;
idsEmissao = "";
idAuto = nulo;
textoEmissao = "";
percorrer (emissoes) {
  qtdEmissoes = qtdEmissoes + 1;
  idAuto = item.idAuto;
  textoEmissao = item.texto ?: "";
  idsEmissao = idsEmissao + " [" + item.id + " auto=" + item.idAuto + " ano=" + item.ano + "]";
}

a = gf.autoInfracao.busca(criterio: "id = " + idAuto, primeiro: true);
mostra = { v -> _m = "${v ?: ''}"; retornar "(" + _m.length() + ")'" + (_m.length() > 60 ? _m.substring(0, 60) : _m) + "'" }

suspender("CONFERENCIA emissoes=" + qtdEmissoes + idsEmissao + " | auto sigla=" + a?.sigla + " codigo=" + a?.codigo + " ano=" + a?.ano + " descricao=" + mostra(a?.descricao) + " motivo=" + mostra(a?.motivoGeracaoAuto) + " identificacao=" + mostra(a?.identificacaoAuto) + " textoEmissao=" + mostra(textoEmissao));
// 2026-12-14
 
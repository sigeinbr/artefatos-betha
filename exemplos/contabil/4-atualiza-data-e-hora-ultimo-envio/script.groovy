entidade = "" + parametros.idEntidade;
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio;

fonteParametroTransparencia = Dados.contabilidade.v1.parametroTransparencia;
dados = fonteParametroTransparencia.busca(criterio: "entidade.id = " + entidade, campos: "id");
idParametro = 0;
percorrer(dados){item ->
  idParametro = item.id;
}
se (idParametro == 0) {
  suspender "Não foi encontrado o parâmetro do Transparência para a Entidade"
}

fonteParametroTransparencia.atualiza(parametros: [id: idParametro], conteudo: dhUltimoEnvio);
retornar ""
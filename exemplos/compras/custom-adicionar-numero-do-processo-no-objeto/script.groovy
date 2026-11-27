token = parametros.token.valor

fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
filtroProcessosAdministrativos = "entidade.id = 410 and usuarioCriacao = 'usuario'"
dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(
  criterio: filtroProcessosAdministrativos,
  campos: "id, numeroProtocolo, anoProtocolo, objeto, parametroExercicio(exercicio)"
)

percorrer (dadosProcessosAdministrativos) { ipa ->
  processo = "Processo " + ipa.numeroProtocolo + "/" + ipa.anoProtocolo + " - " + ipa.objeto
  
  conteudo = [
    objeto: processo
  ]
  imprimir conteudo
  
  url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${ipa.parametroExercicio.exercicio}/processos-administrativo/${ipa.id}"
  
  /*//requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', 'Bearer ' + token);
  requisicao = requisicao.PATCH(conteudo, Http.JSON);
  requisicao.conteudo()*/
}
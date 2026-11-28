transparenciaApi = "https://e-gov.betha.com.br/transparencia-importacao-rest/"

dadosExtratos = Dados.contabilidade.v1.transparencia.dadosExtratosBancarios
parametroTransparencia = Dados.contabilidade.v1.parametroTransparencia
dataHoraEnvio = parametros.dataHoraAtualFormatada
viewName = 'vw_tsp_extrato_bancario'

/***************************************************************/
imprimir ' -- Obtendo informações para geração dos dados'

hoje = Datas.hoje()
dataFinal = hoje.ano + '-12-31'
entidadeId = 0
parametroId = 0
dataInicial = "";

percorrer(dadosExtratos.busca(campos:"dataInicial,entidadeId")) {
  dataInicial = item.dataInicial
  entidadeId = item.entidadeId
}
se (!dataInicial) {
  dataInicial = dataFinal
}
chaveAcesso = "";
percorrer(parametroTransparencia.busca(criterio: "entidade.id = " + entidadeId, campos:"id,chaveAcesso,emailRetorno,entidade.cnpj")) {
  parametroId = item.id
  chaveAcesso = item.chaveAcesso
  emailRetorno = item.emailRetorno
  cnpj = item.entidade.cnpj
}
se (!chaveAcesso || !emailRetorno || !cnpj) {
  suspender ' -- Falha ao obter informações necessárias para o envio dos dados'
}

/***************************************************************/

arquivo = Arquivo.novo(viewName + '.zip', 'zip')
arquivo.adicionar(parametros.arquivo, viewName + '.tsp')

respostaEnviar = Http.servico(transparenciaApi + 'enviarViewsCompetencia')
.criarFormularioMultipart()
.parametro('chaveAcesso', chaveAcesso)
.parametro('cnpj', cnpj)
.parametro('grupoDesktop', 'contabil')
.parametro('viewName', viewName)
.parametro('dados', arquivo, Http.ARQUIVO)
.parametro('cargaInicial', 'N')
.parametro('arquivoInicial', 'S')
.parametro('versaoImport', '1.3')
.parametro('email', emailRetorno)
.parametro('competenciaInicial', dataInicial)
.parametro('competenciaFinal', dataFinal)
.POST()

se (respostaEnviar.sucesso() && respostaEnviar.conteudo() == 'sucesso') {
  imprimir ' -- Dados enviados com sucesso!'

  respostaFinalizar = Http.servico(transparenciaApi + 'finalizaEnvioViewCompetencia')
  .criarFormularioMultipart()
  .parametro('chaveAcesso', chaveAcesso)
  .parametro('grupoDesktop', 'contabil')
  .parametro('email', emailRetorno)
  .parametro('viewName', viewName)
  .parametro('competenciaInicial', dataInicial)
  .parametro('competenciaFinal', dataFinal)
  .POST();

  se (respostaFinalizar.sucesso() && respostaFinalizar.conteudo() == 'sucesso') {
    resultado = ' -- Envio finalizado com sucesso!';
    se (parametroId != 0) {
      imprimir parametroId
      imprimir dataHoraEnvio
      parametroTransparencia.atualiza(parametros: [id: parametroId], conteudo: "" + dataHoraEnvio);
    }
  } senao {
    imprimir ' -- Envio não finalizado: ';
    resultado = respostaFinalizar.conteudo();
  }
} senao {
  imprimir ' -- Dados não enviados: ';
  resultado = respostaEnviar.conteudo();
}
imprimir resultado
retornar resultado

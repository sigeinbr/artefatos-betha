transparenciaApi = "https://e-gov.betha.com.br/transparencia-importacao-rest/"
dataInicial =  "" + parametros.dataPrimeiroEnvio + ""
parametroTransparencia = Dados.contabilidade.v1.parametroTransparencia
dataHoraEnvio = parametros.dataHoraControleEnvio
idEntidade = "" + parametros.idEntidade + ""
viewName = 'vw_tsp_empenhos_a_pagar_ordem'

/***************************************************************/
imprimir ' -- Obtendo informações para geração dos dados'

hoje = Datas.hoje()
dataFinal = hoje.ano + '-12-31'
parametroId = 0

se (!dataInicial) {
  dataInicial = dataFinal
}

chaveAcesso = "";
percorrer(parametroTransparencia.busca(criterio: "entidade.id = " + idEntidade, campos:"id,chaveAcesso,emailRetorno,entidade.cnpj")) {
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

respostaEnviar = Http.servico(transparenciaApi + 'enviarviews')
.criarFormularioMultipart()
.parametro('chaveAcesso', chaveAcesso)
.parametro('cnpj', cnpj)
.parametro('grupoDesktop', 'contabil')
.parametro('viewName', viewName)
.parametro('dados', arquivo, Http.ARQUIVO)
.parametro('cargaInicial', 'S')
.parametro('arquivoInicial', 'S')
.parametro('versaoImport', '1.3')
.parametro('email', emailRetorno)
.POST()

se (respostaEnviar.sucesso() && respostaEnviar.conteudo() == 'sucesso') {
  imprimir ' -- Dados enviados com sucesso!'

  respostaFinalizar = Http.servico(transparenciaApi + 'finalizaenvioview')
  .criarFormularioMultipart()
  .parametro('chavesAcesso', chaveAcesso)
  .parametro('grupoDesktop', 'contabil')
  .parametro('email', emailRetorno)
  .parametro('viewName', viewName)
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

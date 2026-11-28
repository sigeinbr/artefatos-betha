imprimir 'Início da carga de dados de extratos bancários para o Transparência Fly'

transparenciaApi = "https://e-gov.betha.com.br/transparencia-importacao-rest/"
hoje = Datas.hoje()
dataHoraAtual = hoje.formatar('yyyy-MM-dd HH:mm:ss')
dataHoraAtualFormatada = hoje.formatar('yyyy-MM-dd') +"T"+hoje.formatar('HH:mm:ss')

/***************************************************************/
imprimir ' -- Obtendo informações para geração dos dados'
dadosExtratos = Dados.contabilidade.v1.transparencia.dadosExtratosBancarios
parametroTransparencia = Dados.contabilidade.v1.parametroTransparencia

dataFinal = hoje.ano + '-12-31'
dataInicial = "";
chaveAcesso = "";
emailRetorno = "";
cnpj = "";
entidadeContabilId = 0
parametroId = 0
entidadeTransparenciaId = 0
databaseTransparenciaId = 0

percorrer(dadosExtratos.busca(campos:"dataInicial,entidadeId")) {
  dataInicial = item.dataInicial
  entidadeContabilId = item.entidadeId
}
se (!dataInicial) {
  dataInicial = dataFinal
}

percorrer(parametroTransparencia.busca(criterio: "entidade.id = " + entidadeContabilId, campos:"id,chaveAcesso,emailRetorno,entidade.cnpj")) {
  parametroId = item.id
  chaveAcesso = item.chaveAcesso
  emailRetorno = item.emailRetorno
  cnpj = item.entidade.cnpj
}
se (!chaveAcesso || !emailRetorno || !cnpj) {
  suspender ' -- Falha ao obter informações necessárias para o envio dos dados'
}

imprimir ' -- Obtendo informações necessárias do transparência conforme chave de acesso: '+ chaveAcesso;
  
respostaTransparencia = Http.servico(transparenciaApi + 'getdatabaseentidade')
.parametro('chaveAcesso', chaveAcesso)
.parametro('cnpj', cnpj)
.parametro('grupoDesktop', 'contabil')
.parametro('entidadeDesktop', 0)
.GET();
 
se (respostaTransparencia.sucesso()) {
  se (respostaTransparencia.ehJson()){
	respostaTransparenciaJson = respostaTransparencia.json()
  	entidadeTransparenciaId = respostaTransparenciaJson.iEntidades
  	databaseTransparenciaId = respostaTransparenciaJson.iDatabases
  }
} 
se (entidadeTransparenciaId == 0 || !databaseTransparenciaId == 0) {
  suspender ' -- Falha ao obter informações necessárias do transparência para o envio dos dados'
}
/***************************************************************/

imprimir ' -- Gerando arquivo'
arquivo = Scripts.transparencia.tesouraria.extrato.geraarquivo.executar([dataHoraAtual: dataHoraAtual, databaseTransparenciaId: databaseTransparenciaId, entidadeTransparenciaId: entidadeTransparenciaId])
se (!arquivo) {
  suspender '*** Falha ao gerar o arquivo ***'
}

imprimir ' -- Enviando dados: ';

imprimir Scripts.transparencia.tesouraria.extrato.enviadados.executar([arquivo: arquivo.valor, dataHoraAtualFormatada: dataHoraAtualFormatada])

imprimir 'Finalizada a carga de dados de extratos bancários para o Transparência Fly'

Resultado.arquivo(arquivo.valor);
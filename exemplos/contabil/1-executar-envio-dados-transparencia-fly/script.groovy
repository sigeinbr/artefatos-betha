//
//Pega o identificador da entidade
idEntidade = "" + parametros.idEntidade + ""

se(!Numeros.ehNumero(idEntidade)) {
	suspender "Identificador da entidade invalido"
}

//------------------------------------------------
//Busca a configuração do transparência
//------------------------------------------------
ftConfiguracoesTransparencia = Dados.contabilidade.v1.parametroTransparencia
fieldsCfgTransparencia = "entidade.id, entidade.cnpj, entidade.nome, dataHoraUltimoEnvio, emailRetorno, chaveAcesso, cnpj, dataPrimeiroEnvioCloud"
filtroCfgTransparencia = "entidade.id = " + idEntidade + ""

nomeEntidade = ""
chaveAcesso = ""
emailRetorno = ""
dataHoraUltimoEnvio = ""
dataPrimeiroEnvio = ""
configuracoesTransparencia = ftConfiguracoesTransparencia.busca(criterio: filtroCfgTransparencia, campos: fieldsCfgTransparencia)
percorrer(configuracoesTransparencia){item ->
  nomeEntidade = item.entidade.nome
  chaveAcesso = item.chaveAcesso
  emailRetorno = item.emailRetorno
  dataHoraUltimoEnvio = item.dataHoraUltimoEnvio
  dataPrimeiroEnvioCloud = item.dataPrimeiroEnvioCloud
  cnpj = item.cnpj 
  se(cnpj == ""){
    cnpj = item.entidade.cnpj
  }
}

se(chaveAcesso == "") {
	suspender "Chave de acesso transparência fly não encontrada!"
}

identificacaoEntidade = idEntidade+"-"+nomeEntidade+"-"+chaveAcesso;
def intervalyear = (Datas.ano(dataHoraUltimoEnvio).toInteger() -1 )..Datas.ano(dataPrimeiroEnvioCloud).toInteger()
def strDtHoraUltimoEnvio = dataHoraUltimoEnvio.format('yyyy-MM-dd').concat("T").concat(dataHoraUltimoEnvio.format('HH:mm:ss'))

for(ano in intervalyear){
    def fonteHistoricoPeriodoFinanceiro = Dados.contabilidade.v1.historicoPeriodoFinanceiro.busca(
        campos: "entidade(id, nome), exercicio(ano), periodoFinanceiro(exercicio(ano), entidade(id), id, data, status), auditoria(dataHoraAlteracao, dataHoraCriacao), data, tipo, id, motivo",
        criterio : "entidade.id = $idEntidade and tipo = 'ENCERRAMENTO' and exercicio.ano = $ano and auditoria.dataHoraCriacao < '$strDtHoraUltimoEnvio'",
        // criterio : "entidade.id = $idEntidade and tipo = 'ENCERRAMENTO' and exercicio.ano = $ano",
        ordenacao : "auditoria.dataHoraCriacao desc").collect{it}
    if(fonteHistoricoPeriodoFinanceiro.size() == 0){
        continue;
    }else{
      	fonteHistoricoPeriodoFinanceiro = fonteHistoricoPeriodoFinanceiro.first()
        // atualiando a data de primeiro envio
        if(fonteHistoricoPeriodoFinanceiro.data.mes() == 12 && fonteHistoricoPeriodoFinanceiro.data.dia() == 31){ // eu preciso que para o ano consultado o encerramento do mes 12 esteja concluido 
            dataPrimeiroEnvio = "${ano+1}-01-01"
            dataPrimeiroEnvioCloud = Datas.data((ano+1),1,1)
            break;
        }else{
            continue;
        }
    }
}

//---------------------------------------------------------------------------------------------------------------------------------------
//-------Definição do ambiente-----------------------------------------------------------------------------------------------------------
//---------------------------------------------------------------------------------------------------------------------------------------
ambiente = 'PRODUCAO';
// OFICIAL
hostTransparencia = "https://e-gov.betha.com.br/transparencia-importacao-rest/";
// TESTES
//hostTransparencia = "https://test.betha.com.br/transparencia-importacao-rest/";

//---------------------------------------------------------------------------------------------------------------------------------------
se (hostTransparencia == "https://test.betha.com.br/transparencia-importacao-rest/") {
  ambiente = 'TESTES';
}
//---------------------------------------------------------------------------------------------------------------------------------------


// Identifica entidade do transparência fly
respostaTransparencia = Http.servico(hostTransparencia + 'getdatabaseentidade')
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

se (entidadeTransparenciaId == 0 || entidadeTransparenciaId == null || databaseTransparenciaId == 0 || databaseTransparenciaId == null) {
  suspender ' -- Falha ao obter informações necessárias do transparência para o envio dos dados'
}

//Verifica situação do ultimo envio
respostaVerificaUltimoEnvio = Http.servico(hostTransparencia + "verificarenviosanteriores").criarFormularioMultipart()
		.parametro('chaveAcesso', chaveAcesso)
  		.parametro('cnpj', cnpj)
		.parametro('email', emailRetorno)
		.parametro('dhUltimoEnvio', dataHoraUltimoEnvio.formatar('yyyy-MM-dd HH:mm:ss'))
  		.parametro("grupoDesktop", "contabil").POST();

se(respostaVerificaUltimoEnvio.conteudo() != 'Retorno não esperado / ERRO_CARGA_ANTERIOR') {
  //Scripts.ctb.transparencia.fly.infra.apagaregistroscontrole.executar()
}

se(dataHoraUltimoEnvio.formatar('yyyy-MM-dd') == '1800-01-01') {
  dataHoraFormatada = ""
} senao {
  dataHoraControleEnvio = Datas.hoje()
  dataHoraFormatada = dataHoraControleEnvio.formatar('yyyy-MM-dd') + "T" + dataHoraControleEnvio.formatar('HH:mm:ss') 
}  

//------------------------------------------------
//Gera arquivo para envio
//------------------------------------------------

se(dataPrimeiroEnvioCloud.formatar('yyyy-MM-dd') == '1800-01-01') {
  //dataFormatada = dataHoraControleEnvio.formatar('yyyy-MM-dd')
  suspender "A 'Data do primeiro envio' deve ser informada no Contábil em 'Configurando >> Portal da Transparência'.";
}
dataPrimeiroEnvio = dataPrimeiroEnvioCloud.formatar('yyyy-MM-dd');
imprimir "Nova Data de Primeiro Envio: " + dataPrimeiroEnvio

//dataHoraFormatada = "";

paramsGerarArquivo = [dataHoraControleEnvio: dataHoraFormatada, idEntidade: idEntidade, gerarArquivoView: 'N', dataPrimeiroEnvio: dataPrimeiroEnvio]
imprimir  paramsGerarArquivo
arquivoGerado = Scripts.ctb.transparencia.fly.infra.geraarquivo.executar(paramsGerarArquivo);

resultadoEnvio = Http.servico(hostTransparencia + "enviararquivos").criarFormularioMultipart()
		.parametro('dados', arquivoGerado.valor, Http.ARQUIVO)
		.parametro('chaveAcesso', chaveAcesso)
		.parametro('cnpj', cnpj)
		.parametro('grupoDesktop', 'contabil')
		.parametro('cargaInicial', 'N')
		.parametro('arquivoInicial', 'S')
		.parametro('versaoImport', '1.3')
		.parametro('email', emailRetorno)
		.parametro('userName', "contabil").POST();

se (!resultadoEnvio.sucesso()) {
	imprimir resultadoEnvio.conteudo();
    Scripts.ctb.transparencia.fly.envia.email.executar([assunto: ambiente+" - Erro - #1-Entidade: "+identificacaoEntidade,mensagem:resultadoEnvio.conteudo()]);
	suspender "Problema ao enviar o arquivo(1)"
}

//Finaliza envio
resultadoFinalizaEnvio =  Http.servico(hostTransparencia + "finalizaenvio").criarFormularioMultipart()
  		.parametro('chavesAcesso', chaveAcesso)
  		.parametro('email', emailRetorno)
  		.parametro("grupoDesktop", 'contabil').POST();

se (!resultadoFinalizaEnvio.sucesso()) {
	imprimir resultadoFinalizaEnvio.conteudo();
    Scripts.ctb.transparencia.fly.envia.email.executar([assunto: ambiente+" - Erro - #1-Entidade: "+identificacaoEntidade,mensagem:resultadoFinalizaEnvio.conteudo()]);
	suspender "Problema ao enviar a finalização do arquivo"
}

//------------------------------------------------
//--Geração e envio dados que enviam tudo sempre, 
//neste caso os dados são apagados e inseridos novamente
//------------------------------------------------
dataFinalParam = Datas.data(2030,1,1);
competenciaInicial = dataPrimeiroEnvioCloud.formatar('yyyy-MM-dd');
competenciaFinal = dataFinalParam.formatar('yyyy-MM-dd');
dataInicial = dataPrimeiroEnvioCloud.formatar('dd/MM/yyyy');
dataFinal = dataFinalParam.formatar('dd/MM/yyyy');

arquivoGeradoOutros = Scripts.ctb.transparencia.fly.infra.geraarquivo.outros.executar(paramsGerarArquivo);

// imprimir "dataInicial: "+dataInicial + " dataFinal: "+dataFinal+" host: "+hostTransparencia + "enviarArquivosPorPeriodo";

//Envia o arquivo
resultadoEnvioOutro = Http.servico(hostTransparencia + "enviarArquivosPorPeriodo").criarFormularioMultipart()
		.parametro('dados', arquivoGeradoOutros.valor, Http.ARQUIVO)
		.parametro('chaveAcesso', chaveAcesso)
		.parametro('cnpj', cnpj)
		.parametro('grupoDesktop', 'contabil')
        .parametro('tabelas', 'vw_diarias_documentos;vw_arrecadacoes_diarias_lanc;vw_lancamentos_retencao')
		.parametro('cargaInicial', "N")
		.parametro('arquivoInicial', 'S')
		.parametro('versaoImport', '1.3')
		.parametro('email', emailRetorno)
		.parametro('userName', "contabil")
		.parametro('competenciaInicial', competenciaInicial) // AAAA-MM-DD
		.parametro('competenciaFinal', competenciaFinal) // AAAA-MM-DD
		.parametro('dataInicial', dataInicial) // DD/MM/AAAA
		.parametro('dataFinal', dataFinal) // DD/MM/AAAA
		.POST();

se (!resultadoEnvioOutro.sucesso()) {
  imprimir resultadoEnvioOutro.conteudo();
  Scripts.ctb.transparencia.fly.envia.email.executar([assunto: ambiente+" - Erro - #1-Entidade: "+identificacaoEntidade,mensagem:resultadoEnvioOutro.conteudo()]);
  suspender "Problema ao enviar o arquivo"
}

//Finaliza envio
resultadoFinalizaEnvioOutro =  Http.servico(hostTransparencia + "finalizaEnvioPorPeriodo").criarFormularioMultipart()
  		.parametro('chaveAcesso', chaveAcesso)
  		.parametro('email', emailRetorno)
  		.parametro("grupoDesktop", 'contabil')
  		.parametro("separador", '')
  		.parametro("dataInicial", dataInicial) // DD/MM/AAAA
  		.parametro("dataFinal", dataFinal) // DD/MM/AAAA
		.POST();

se (!resultadoFinalizaEnvioOutro.sucesso()) {
  imprimir resultadoFinalizaEnvioOutro.conteudo();
  Scripts.ctb.transparencia.fly.envia.email.executar([assunto: ambiente+" - Erro - #1-Entidade: "+identificacaoEntidade,mensagem:resultadoFinalizaEnvioOutro.conteudo()]);
  suspender "Problema ao enviar o arquivo(2)"
}

//------------------------------------------------

se (/*resultadoFinalizaEnvio.sucesso() &&*/ resultadoFinalizaEnvioOutro.sucesso()) {
  se(dataHoraFormatada.tamanho == 0) {
    dataHoraControleEnvio = Datas.hoje()
    dataHoraFormatada = dataHoraControleEnvio.formatar('yyyy-MM-dd') + "T" + dataHoraControleEnvio.formatar('HH:mm:ss') 
  }
  params = [dataHoraControleEnvio: dataHoraFormatada, idEntidade: idEntidade]
  Scripts.ctb.transparencia.fly.infra.atualizadatahoraultimo.executar(params)
}

Scripts.ctb.transparencia.fly.envia.email.executar([assunto: ambiente+" - #1-Entidade: "+identificacaoEntidade,mensagem:"Geração finalizada"]);

//------------------------------------------------
//--Geração e envio dados ordem cronologica
//------------------------------------------------
dataFinalParam = Datas.data(2030,1,1);
competenciaInicial = dataPrimeiroEnvioCloud.formatar('yyyy-MM-dd');
competenciaFinal = dataFinalParam.formatar('yyyy-MM-dd');
dataInicial = dataPrimeiroEnvioCloud.formatar('dd/MM/yyyy');
dataFinal = dataFinalParam.formatar('dd/MM/yyyy');

paramsGerarArquivo = [dataHoraControleEnvio: dataHoraFormatada, idEntidade: idEntidade, dataPrimeiroEnvio: dataPrimeiroEnvio, databaseTransparenciaId: databaseTransparenciaId, entidadeTransparenciaId: entidadeTransparenciaId]

tentar{
  
  arquivo = Scripts.ctb.transparencia.fly.dados.ordem.gerararquivo.executar(paramsGerarArquivo);
  
  se (!arquivo) {
    suspender '*** Falha ao gerar o arquivo ***'
  }
  
  imprimir ' -- Enviando dados: ';
  imprimir Scripts.ctb.transparencia.fly.infra.enviaarquivo.ordem.executar([arquivo: arquivo.valor, dataHoraControleEnvio: dataHoraFormatada, idEntidade: idEntidade, dataPrimeiroEnvio: dataPrimeiroEnvio])
  imprimir 'Finalizada a carga de dados para o Transparência Fly'
  
}tratar{
  
  imprimir ' -- Envio de dados de ordem cronológica não realizado: ' + excecao;
  
}

//Resultado.arquivo(arquivo.valor);

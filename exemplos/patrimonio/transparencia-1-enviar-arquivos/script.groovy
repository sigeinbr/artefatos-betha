fonteConfiguracao = Dados.patrimonio.v1.transparencia.cloud.configuracao;

isCargaInicial = 'false';
if (parametros.isCargaInicial.selecionado != null) {
   isCargaInicial = parametros.isCargaInicial.selecionado.valor;
}
//endereço do ambiente oficial
hostTransparencia="https://e-gov.betha.com.br/transparencia-importacao-rest/";

//endereço do ambiente de teste
//hostTransparencia="https://test.betha.com.br/transparencia-importacao-rest/";

filtroConfiguracao = "integracaoTranspType = 'TRANSP_FLY' and entidade.id = $contextoExecucao.idEntidade"

configIntegracao = fonteConfiguracao.busca(criterio: filtroConfiguracao,campos: "chaveAcesso, cargaInicial, configuracaoPadraoTransp(emailRetorno, gerarValorSuperior, gerarValorBem, entidade(cnpj)), dhUltimoEnvio", primeiro:true);

params = [gerarValor: configIntegracao.configuracaoPadraoTransp.gerarValorBem,
	valorSuperior: configIntegracao.configuracaoPadraoTransp.gerarValorSuperior,
	tipoCarga: isCargaInicial == 'true' ? 'INICIAL' : 'INCREMENTAL',
	dhUltimoEnvio: configIntegracao.dhUltimoEnvio];

resultado = Scripts.benstransparencia.gerarArquivos.executar(params);

servico = Http.servico(hostTransparencia + "enviararquivos");

arquivo = Arquivo.novo('bens.zip', 'zip')
arquivo.adicionar(resultado.valor);

formulario = servico.criarFormularioMultipart()
	.parametro('dados', arquivo, Http.ARQUIVO)
	.parametro('chaveAcesso', configIntegracao.chaveAcesso)
	.parametro('cnpj', configIntegracao.configuracaoPadraoTransp.entidade.cnpj)
	.parametro('grupoDesktop', 'patrimonio')
	.parametro('cargaInicial', isCargaInicial == 'true' ? 'S' : 'N')
	.parametro('arquivoInicial', 'S')
	.parametro('versaoImport', '1.3')
	.parametro('email', configIntegracao.configuracaoPadraoTransp.emailRetorno)
	.parametro('userName', 'patrimonio');

respostaEnvio = formulario.POST();

respostaFinaliza = '';

se (respostaEnvio.sucesso()){
    respostaFinaliza = Http.servico(hostTransparencia + "finalizaenvio").criarFormularioMultipart()
  		.parametro('chavesAcesso', configIntegracao.chaveAcesso)
  		.parametro('email', configIntegracao.configuracaoPadraoTransp.emailRetorno)
  		.parametro("grupoDesktop", 'patrimonio').POST();
}

se(respostaFinaliza.sucesso()){
  	fonteConfiguracao.atualizaDhEnvio(parametros: ["idConfiguracao": configIntegracao.id], conteudo: ["situacao": "enviado"]);
}

Resultado.arquivo(resultado.valor);

/*************************************************************************************
	Configura parâmetros de execução para o Script
*************************************************************************************/
// Identifica se o envio será para base de teste ou de produção através da senha inserida
IDENTIFICAR_BASE_TESTE = true;

// Caso o parâmetro enterior for false, utiliza a preset abaixo para definir se o envio será
// feito para abase de teste ou a de produção. (S = Teste | N = Produção)
UTILIZAR_BASE_TESTE = "S";

/*************************************************************************************
  Faz a configuracao das variaveis iniciais
*************************************************************************************/
// Configura variáveis recebidas pelos parâmetros
user 		= parametros.user.valor;
pw 			= parametros.pw.valor;
exercicio 	= parametros.exercicio.valor;
bimestre 	= parametros.bimestre.selecionado.valor;
entidade 	= parametros.entidade.selecionado.valor;
assunto 	= parametros.assunto.selecionado.valor;

// Busca o código UG da entidade nos campos adicionais do cadastro de entidades
ug = "" + Dados.compras.v1.entidades.busca(criterio: "nome = '$entidade'", campos: "nome,camposAdicionais.padrao.carac_entidade_100000", primeiro: true).camposAdicionais?.padrao?.carac_entidade_100000?:nulo;

// Se não encontrou o código UG, suspende a execução e exibe mensagem.
se(!ug) { suspender "Cód. TCE (UG) da entidade não cadastrado."; } 

// Verifica se foi digita a senha padrão e define se o envio será realizado para a
// base de teste ou de produção. O parâmetro IDENTIFICAR_BASE_TESTE deve ser true;
se(IDENTIFICAR_BASE_TESTE) {
  se(pw == "123456") {
      UTILIZAR_BASE_TESTE = "S";
  } senao {
      UTILIZAR_BASE_TESTE = "N";  
  }
}

// Configura demais variáveis utilizadas plea lógica
IMPRIMIR_LOG 		= true;
LOG 				= "";
semErro 			= false;
arqContemDados 		= false;
parametrosGerarArq 	= [exercicio: exercicio, bimestre: bimestre, entidade: entidade];

enviarTodos 		= false;
se (assunto.equivalente("Todos")) { enviarTodos = true; }

/*************************************************************************************
	IMPRIME NO LOG AS CONFIGURAÇÕES DE EXECUÇÃO
**************************************************************************************/
imprimir "Entidade: ($ug) $entidade";
imprimir "Usuário: $user";
imprimir "Senha: $pw";
imprimir "Competência: $exercicio$bimestre";
imprimir "Base de teste: $UTILIZAR_BASE_TESTE";
imprimir "------------------------- \n";

/*************************************************************************************
	ENVIAR TEXTO JURIDICO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("01")) {
  	arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("tipoTextoJuridico, numeroTextoJuridico, naturezaTextoJuridico, descricaoEmenta, indicativoLeiOriginal, numeroLeiAutorizativa, dataLeiAutorizativa");
  	a = Scripts.gerar.textojuridico.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nTEXTO JURIDICO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "textoJuridicoWS", namespace: "http://textojuridico.ws.tce.sc.gov.br/", prefixo: "tex", baseTeste: UTILIZAR_BASE_TESTE, label: "textoJuridico", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("textojuridico_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "textojuridico_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}

/*************************************************************************************
	ENVIAR PUBLICIDADE
**************************************************************************************/
se (enviarTodos || assunto.equivalente("02")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("tipoTextoJuridico, numeroTextoJuridico, dataPublicacao, numeroSequencial, tipoMeioComunicacao, nomeVeiculoComunicacao, indicativoReaberturaPrazo");
  	a = Scripts.gerar.publicidade.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nPUBLICIDADE";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "publicidadeWS", namespace: "http://publicidade.ws.tce.sc.gov.br/", prefixo: "pub", baseTeste: UTILIZAR_BASE_TESTE, label: "publicidade", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("publicidade_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "publicidade_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}

/*************************************************************************************
	ENVIAR ARQUIVO TEXTO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("03")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("tipoTextoJuridico, numeroTextoJuridico, nomeArquivo, naturezaArquivoTexto");
  	a = Scripts.gerar.arqtexto.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nARQUIVO TEXTO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "arquivoTextoWS", namespace: "http://arquivotexto.ws.tce.sc.gov.br/", prefixo: "arq", baseTeste: UTILIZAR_BASE_TESTE, label: "arquivoTexto", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("arquivotexto_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "arquivotexto_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR CONTA BANCARIA
**************************************************************************************/
se (enviarTodos || assunto.equivalente("04")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("codigoBanco, codigoAgenciaBancaria, codigoContaBancaria, nomeConta");
  	a = Scripts.gerar.contabancaria.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nCONTA BANCARIA";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "contaBancariaWS", namespace: "http://contabancaria.ws.tce.sc.gov.br/", prefixo: "con", baseTeste: UTILIZAR_BASE_TESTE, label: "contaBancaria", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("contabancaria_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "contabancaria_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR LANCAMENTO CONTABIL PLANO UNICO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("05")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("numeroControle, numeroSequencial, dataLancamento, codigoContaContabil, contaCorrenteContabil, tipoLancamento, tipoMovimentoContabil, historicoLancamento, valorLancamento, indicativoEstornoLancamento, attrSuperavitFinanc");
  	a = Scripts.gerar.lanccontabplanounico.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nLANCAMENTO CONTABIL PLANO UNICO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "lancamentoContabilPUWS", namespace: "http://lanccontpu.ws.tce.sc.gov.br/", prefixo: "lan", baseTeste: UTILIZAR_BASE_TESTE, label: "lancamentoContabilPU", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("lanccontabplanounico_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "lanccontabplanounico_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR APLICACAO FINANCEIRA PLANO UNICO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("06")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("codigoConta, contaCorrente, anoMes, valorAplicado, valorResgatado, valorRendimento");
  	a = Scripts.gerar.aplicfinanceiraplanounico.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nAPLICACAO FINANCEIRA PLANO UNICO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "aplicacaoFinanceiraPUWS", namespace: "http://aplicacaofinanceirapu.ws.tce.sc.gov.br/", prefixo: "apl", baseTeste: UTILIZAR_BASE_TESTE, label: "aplicacaoFinanceiraPU", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("aplicfinanceiraplanounico_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "aplicfinanceiraplanounico_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR DIVIDA
**************************************************************************************/
se (enviarTodos || assunto.equivalente("07")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("numeroLeiAutorizadora, numeroCnpjContratado, tipoDivida, numeroContrato, dataContrato, valorAutorizado, valorContratado");
  	a = Scripts.gerar.divida.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nDIVIDA";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "dividaWS", namespace: "http://divida.ws.tce.sc.gov.br/", prefixo: "div", baseTeste: UTILIZAR_BASE_TESTE, label: "divida", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("divida_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "divida_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR SALDOS BANCARIOS
**************************************************************************************/
se (enviarTodos || assunto.equivalente("08")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("codigoBanco, codigoAgenciaBancaria, codigoContaBancaria, valorSaldo");
  	a = Scripts.gerar.saldosbancarios.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nSALDOS BANCARIOS";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "saldosBancariosWS", namespace: "http://saldosbancarios.ws.tce.sc.gov.br/", prefixo: "sal", baseTeste: UTILIZAR_BASE_TESTE, label: "saldosBancarios", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("saldosbancarios_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "saldosbancarios_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR CONCILIACAO BANCARIA
**************************************************************************************/
se (enviarTodos || assunto.equivalente("09")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("codigoBanco, codigoAgenciaBancaria, codigoContaBancaria, numeroOperacaoConciliacao, codigotipoOperacaoConciliacao, dataOperacao, dataRegularizacao, valorOperacao, tipoDocumentoComprobatorioConciliacaoBancaria, numeroDocumento, descricaoOperacao");
  	a = Scripts.gerar.conciliacaobancaria.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nCONCILIACAO BANCARIA";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "conciliacaoBancariaWS", namespace: "http://conciliacaobancaria.ws.tce.sc.gov.br/", prefixo: "con", baseTeste: UTILIZAR_BASE_TESTE, label: "conciliacaoBancaria", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("conciliacaobancaria_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "conciliacaobancaria_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR CONTA CONTABIL (Não é enviado pela esfera municipal)
**************************************************************************************/
se (false & enviarTodos || assunto.equivalente("10")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("dataAnoCriacao, codigoConta, tipoContaContabil, nomeConta, descricaoConta, indicativoContaAnalitica, numeroNivel, tipoNaturezaSaldo, codigoContaSintetica, codigoBanco, codigoAgenciaBancaria, codigoContaBancaria");
  	a = Scripts.gerar.contacontabil.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nCONTA CONTABIL";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "contaContabilWS", namespace: "http://contacontabil.ws.tce.sc.gov.br/", prefixo: "con", baseTeste: UTILIZAR_BASE_TESTE, label: "contaContabil", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("contacontabil_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "contacontabil_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR LANCAMENTO CONTABIL (Não é enviado pela esfera municipal)
**************************************************************************************/
se (false & enviarTodos || assunto.equivalente("11")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("numeroSlip, numeroSequencial, tipoLancamento, tipoMovimentoContabil, anoCriacaoConta, codigoContaContabil, dataLancamento, valorLancamento, historicoLancamento");
  	a = Scripts.gerar.lancamentocontabil.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nLANCAMENTO CONTABIL";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "lancamentoContabilWS", namespace: "http://lancamentocontabil.ws.tce.sc.gov.br/", prefixo: "lan", baseTeste: UTILIZAR_BASE_TESTE, label: "lancamentoContabil", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("lancamentocontabil_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "lancamentocontabil_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR EMPENHO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("12")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("codigoUnidadeOrcamentaria, numeroEmpenho, codigoCategoriaEconomica, codigoGrupoNatureza, codigoModalidadeAplicacao, codigoElemento, codigoDetalhamentoElemento, codigoIduso, grupoDestinacaoRecursos, especificacaoDestinacoesRecursos, tipoAcao, numeroProjetoAtividade, valorEmpenho, descricaoHistorico, tipoEmpenho, dataEmpenho, numeroProcessoLicitatorio, numeroContrato, numeroConvenio, tipoPessoaCredor, codigoCicCredor, nomeCredor, indicativoPrestacaoContas, numeroContratoSuperior, numeroConvenioSuperior");
  	a = Scripts.gerar.empenho.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nEMPENHO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "empenhoWS", namespace: "http://empenho.ws.tce.sc.gov.br/", prefixo: "emp", baseTeste: UTILIZAR_BASE_TESTE, label: "empenho", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("empenho_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "empenho_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR ESTORNO EMPENHO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("13")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("unidadeOrcamentaria, numeroEmpenho, numeroEstorno, dataEstorno, descricaoMotivoEstorno, valorEstorno");
  	a = Scripts.gerar.estornoempenho.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nESTORNO EMPENHO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "estornoEmpenhoWS", namespace: "http://estornoempenho.ws.tce.sc.gov.br/", prefixo: "est", baseTeste: UTILIZAR_BASE_TESTE, label: "estornoEmpenho", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("estornoempenho_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "estornoempenho_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR SUBEMPENHO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("14")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("unidadeOrcamentaria, numeroEmpenho, numeroSubEmpenho, valorSubEmpenho, descricaoHistorico, dataEmissao");
  	a = Scripts.gerar.subempenho.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nSUBEMPENHO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "subEmpenhoWS", namespace: "http://subempenho.ws.tce.sc.gov.br/", prefixo: "sub", baseTeste: UTILIZAR_BASE_TESTE, label: "subEmpenho", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("subempenho_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "subempenho_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR ESTORNO DO SUBEMPENHO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("15")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("unidadeOrcamentaria, numeroEmpenho, numeroSubEmpenho, numeroEstornoSubEmpenho, dataEstornoSubEmpenho, descricaoMotivoEstorno, valorEstornoSubEmpenho");
  	a = Scripts.gerar.estornosubempenho.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nESTORNO DO SUBEMPENHO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "estornoSubEmpenhoWS", namespace: "http://estornosubempenho.ws.tce.sc.gov.br/", prefixo: "est", baseTeste: UTILIZAR_BASE_TESTE, label: "estornoSubEmpenho", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("estornosubempenho_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "estornosubempenho_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR LIQUIDACAO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("16")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("unidadeOrcamentaria, numeroEmpenho, numeroSubempenho, dataLiquidacao, valorLiquidacao");
  	a = Scripts.gerar.liquidacao.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nLIQUIDACAO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "liquidacaoWS", namespace: "http://liquidacao.ws.tce.sc.gov.br/", prefixo: "liq", baseTeste: UTILIZAR_BASE_TESTE, label: "liquidacao", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("liquidacao_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "liquidacao_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR ESTORNO DA LIQUIDACAO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("17")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("unidadeOrcamentaria, numeroEmpenho, numeroSubEmpenho, dataLiquidacao, dataEstorno, descricaoMotivo, valorEstornoLiquidacao");
  	a = Scripts.gerar.estornoliquidacao.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nESTORNO DA LIQUIDACAO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "estornoLiquidacaoWS", namespace: "http://estornoliquidacao.ws.tce.sc.gov.br/", prefixo: "est", baseTeste: UTILIZAR_BASE_TESTE, label: "estornoLiquidacao", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("estornoliquidacao_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "estornoliquidacao_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR PAGAMENTO DO EMPENHO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("18")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("unidadeOrcamentaria, numeroEmpenho, dataPagamento, numeroSubEmpenho, tipoRecursoAntecipado, valorPagamento, dataExigibilidade, dataPublicacaoJustificativa, dataPrazoFinalPrestacaoContas");
  	a = Scripts.gerar.pagamentoempenho.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nPAGAMENTO DO EMPENHO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "pagamentoEmpenhoWS", namespace: "http://pagamentoempenho.ws.tce.sc.gov.br/", prefixo: "pag", baseTeste: UTILIZAR_BASE_TESTE, label: "pagamentoEmpenho", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("pagamentoempenho_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "pagamentoempenho_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR ESTORNO PAGAMENTO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("19")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("codigoUnidadeOrcamentaria, numeroEmpenho, dataPagamento, dataEstorno, numeroSubEmpenho, valorEstornoPagamento");
  	a = Scripts.gerar.estornopagamento.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nESTORNO PAGAMENTO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "estornoPagamentoWS", namespace: "http://estornopagamento.ws.tce.sc.gov.br/", prefixo: "est", baseTeste: UTILIZAR_BASE_TESTE, label: "estornoPagamento", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("estornopagamento_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "estornopagamento_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR DESEMBOLSO PLANO UNICO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("20")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("unidadeOrcamentaria, numeroEmpenho, numeroSubEmpenho, dataPagamento, codigoContaContabil, contaCorrenteContabil, valorDesembolso");
  	a = Scripts.gerar.desembolsoplanounico.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nDESEMBOLSO PLANO UNICO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "desembolsoPlanoUnicoWS", namespace: "http://desembolsoplanounico.ws.tce.sc.gov.br/", prefixo: "des", baseTeste: UTILIZAR_BASE_TESTE, label: "desembolsoPlanoUnico", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("desembolsoplanounico_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "desembolsoplanounico_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR PRECATORIO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("21")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("numeroPrecatorio, valorPrecatorio, valorOrcado, anoOrcamento, unidadeOrcamentaria, tipoAcao, numeroProjetoAtividade, categoriaEconomica, grupoNaturezaDespesa, modalidadeAplicacao, elemento");
  	a = Scripts.gerar.precatorio.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nPRECATORIO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "precatorioWS", namespace: "http://precatorio.ws.tce.sc.gov.br/", prefixo: "prec", baseTeste: UTILIZAR_BASE_TESTE, label: "precatorio", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("precatorio_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "precatorio_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR TOMADA DE CONTAS ESPECIAL
**************************************************************************************/
se (false & enviarTodos || assunto.equivalente("22")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("tipoProcesso, numeroProcesso, atoInstauracao, dataPublicacao, tipoMeioComunicacao, prazoConclusao, valorEstimadoDano, descricaoSucintaFatos");
  	a = Scripts.gerar.tomadacontasespecial.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nTOMADA DE CONTAS ESPECIAL";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "tomadaContasEspecialWS", namespace: "http://tomadacontasespecial.ws.tce.sc.gov.br/", prefixo: "tom", baseTeste: UTILIZAR_BASE_TESTE, label: "tomadaContasEspecial", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("tomadacontasespecial_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "tomadacontasespecial_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR DADOS COMPLEMENTARES PRESTACAO DE CONTAS OU DE TOMADA DE CONTAS ESPECIAL
**************************************************************************************/
se (false & enviarTodos || assunto.equivalente("23")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("tipoProcesso, numeroProcesso, rendimentosAplicacoesFinanceiras, tipoContrapartida, valorContrapartida, descricaoContrapartida");
  	a = Scripts.gerar.dadoscomplprestcontas.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nDADOS COMPLEMENTARES PRESTACAO DE CONTAS OU DE TOMADA DE CONTAS ESPECIAL";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "dadosComplementaresPrestacaoContasTCEWS", namespace: "http://dadoscomplementaresprestacaocontastce.ws.tce.sc.gov.br/", prefixo: "dad", baseTeste: UTILIZAR_BASE_TESTE, label: "dadosComplementaresPrestacaoContasTCE", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("dadoscomplprestacaocontas_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "dadoscomplprestacaocontas_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR DANOS E RESPONSAVEIS RELATIVO ? PRESTACAO DE CONTAS OU DE TOMADA DE CONTAS ESPECIAL
**************************************************************************************/
se (false & enviarTodos || assunto.equivalente("24")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("tipoProcesso, numeroProcesso, tipoPessoaResponsavel, codigoCicResponsavel, nomeResponsavel, valorDanoSolidario, valorDanoIndividual, dataValorDanoApurado");
  	a = Scripts.gerar.danosprestcontas.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nDANOS E RESPONSAVEIS RELATIVO ? PRESTACAO DE CONTAS OU DE TOMADA DE CONTAS ESPECIAL";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "danosResponsavelPrestacaoContasTCEWS", namespace: "http://danosresponsavelprestacaocontastce.ws.tce.sc.gov.br/", prefixo: "dan", baseTeste: UTILIZAR_BASE_TESTE, label: "danosResponsavelPrestacaoContasTCE", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("danosprestacaocontas_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "danosprestacaocontas_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR ARQUIVO TEXTO DE PRESTACAO DE CONTAS OU DE TOMADA DE CONTAS ESPECIAL
**************************************************************************************/
se (false & enviarTodos || assunto.equivalente("25")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("tipoProcesso, numeroProcesso, nomeArquivo, tipoArquivoTexto");
  	a = Scripts.gerar.arqtextoprestcontas.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nARQUIVO TEXTO DE PRESTACAO DE CONTAS OU DE TOMADA DE CONTAS ESPECIAL";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "arquivoTextoPrestacaoContasTCEWS", namespace: "http://arquivotextoprestacaocontastce.ws.tce.sc.gov.br/", prefixo: "arq", baseTeste: UTILIZAR_BASE_TESTE, label: "arquivoTextoPrestacaoContasTCE", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("arqtextoprestacaocontas_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "arqtextoprestacaocontas_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/*************************************************************************************
	ENVIAR DOCUMENTO COMPROBATORIO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("30")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("tipoProcesso, numeroProcesso, tipoDocumento, numeroDocumento, chaveAcessoCodigoVerificacao, dataDocumento, tipoPessoa, codigoCicEmitente, nomeEmitente, valorDocumento, descricaoDespesa");
  	a = Scripts.gerar.doccomprobatorio.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nDOCUMENTO COMPROBATORIO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "documentoComprobatorioWS", namespace: "http://documentocomprobatorio.ws.tce.sc.gov.br/", prefixo: "doc", baseTeste: UTILIZAR_BASE_TESTE, label: "documentoComprobatorio", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("documentocomprobatorio_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "documentocomprobatorio_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}

/*************************************************************************************
	ENVIAR DOCUMENTO COMPROBATORIO LIQUIDACAO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("26")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("unidadeOrcamentaria, numeroEmpenho, numeroSubempenho, dataLiquidacao, tipoDocumento, numeroDocumento, chaveAcesso, dataDocumento, valorDocumento");
  	a = Scripts.gerar.doccomprobatorioliquidacao.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nDOCUMENTO COMPROBATORIO LIQUIDAÇÃO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "documentoComprobatorioLiquidacaoWS", namespace: "http://documentocomprobatorioliquidacao.ws.tce.sc.gov.br/", prefixo: "doc", baseTeste: UTILIZAR_BASE_TESTE, label: "documentoComprobatorioLiquidacao", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("documentocomprobatorioliq_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "documentocomprobatorioliq_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}

/*************************************************************************************
	ENVIAR DOCUMENTO CONVÊNIO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("28")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("numeroConvenio, numeroConvenioSuperior, tipoConvenio, descricaoObjeto, nomeResponsavelJuridico, dataAssinatura, dataFimVigencia, valorConvenio, dataAutorizacaoExecutivo");
  	a = Scripts.gerar.convenio.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nCONVÊNIO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "convenioWS", namespace: "http://convenio.ws.tce.sc.gov.br/", prefixo: "con", baseTeste: UTILIZAR_BASE_TESTE, label: "convenio", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("convenio_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "convenio_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}

/*************************************************************************************
	ENVIAR DOCUMENTO PARTICIPANTES DO CONVÊNIO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("29")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("numeroConvenio, codigoCnpjParticipante, tipoParticipacao, nomeParticipante, valorParticipacao, valorPercentualParticipacao");
  	a = Scripts.gerar.participanteconvenio.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nPARTICIPANTES DO CONVÊNIO";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "participanteConvenioWS", namespace: "http://participanteconvenio.ws.tce.sc.gov.br/", prefixo: "par", baseTeste: UTILIZAR_BASE_TESTE, label: "participanteConvenio", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("ParticipanteConvenio_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "ParticipanteConvenio_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}

/*************************************************************************************
	ENVIAR PRESTACAO DE CONTAS RECURSO ANTECIPADO
**************************************************************************************/
se (enviarTodos || assunto.equivalente("27")) {
    arq = Arquivo.novo("dadosEnvio.txt",'txt');
    arqTags = Arquivo.novo("tagsEnvio.txt", 'txt');
    arqTags.escrever("unidadeOrcamentaria, numeroEmpenho, dataPagamento, numeroSubEmpenho, dataPrestacaoContas, anoEmpenho, tipoProcesso, numeroProcesso");
  	a = Scripts.gerar.prestacaocontasrecursoantecipado.executar(parametrosGerarArq);
  	arqConteudo = Arquivo.ler(a.variavel('arquivoTxt'),'txt');
    se (arqConteudo.contemProximaLinha()) { arqContemDados = true; }
  	percorrer(enquanto: { arqConteudo.contemProximaLinha() }) {
      arq.escrever(arqConteudo.lerLinha()); 
      arq.novaLinha();
  	} 
    imprimir "\nPRESTAÇÃO DE CONTAS RECURSOS ANTECIPADOS";
    se(arqContemDados) {
      Arquivo.ler(arq,'txt');
      Arquivo.ler(arqTags,'txt');
      parametrosEnvio = [entidade: entidade, exercicio: exercicio, bimestre: bimestre, user: user, pw: pw, ug: ug, wsdl: "prestacaoContasRecursoAntecipadoWS", namespace: "http://prestacaocontasrecursoantecipado.ws.tce.sc.gov.br/", prefixo: "pres", baseTeste: UTILIZAR_BASE_TESTE, label: "prestacaoContasRecursoAntecipado", tags: arqTags, arquivo: arq];   
     r = Scripts.esfinge.enviar.executar(parametrosEnvio);
     log = Arquivo.novo("PrestacaoContasRecursoAntecipado_log.txt", "txt");
     log.escrever(r.variavel("LOG"));
     Resultado.arquivo(log);
     Resultado.arquivo(arq, "PrestacaoContasRecursoAntecipado_dados.txt"); 
     se(r.variavel("semErro")) {
       imprimir "> Envio realizado com sucesso.";
       se (r.variavel("ocorreuFaultcode")) { imprimir "> Cod. de falha retornado.";}
       se (r.variavel("ocorreuAlerta")) { imprimir "> (!) Verificar Log.";}
     } senao { imprimir "> Erro no envio."; }
    } senao { imprimir "> Nenhum dado a ser enviado."; }
  arqContemDados = false;
}
/**************************************************************************
	Encerra o script.
/*************************************************************************/
imprimir "\nScript finalizado com sucesso. Verificar logs em anexo para mais detalhes.";
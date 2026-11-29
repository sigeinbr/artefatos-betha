/*************************************************************************************
*   Para executar o script, e necessario criar os seguintes parametros:
*   
*   nome        descricao     tipo        Obrigatorio
*   entidade    Entidade      lista       sim
*   exercicio   Exercicio     caracter    sim
*   bimestre    bimestre      lista       sim
*
*   O script devera possui o identificador: gerar.empenho
*
**************************************************************************************/

/*************************************************************************************
  Cria e configura os parametros necessarios para a logica
**************************************************************************************/
semErro 	= false;
separador 	= ";";
competencia = parametros.exercicio.valor + parametros.bimestre.valor;
exercicio 	= Numeros.numero(parametros.exercicio.valor);
bimestre 	= Numeros.numero(parametros.bimestre.valor);
entidade 	= parametros.entidade.valor;
arquivoTxt  = Arquivo.novo('arquivoempenho.txt');

// Gera a vigencia do filtro do bimestre
dataInicio = Datas.data(exercicio,(bimestre * 2 - 1),1).format("yyyy-MM-dd");;
se(parametros.bimestre.valor != "06") {
  dataFim =  Datas.data(exercicio,(bimestre * 2 + 1),1).format("yyyy-MM-dd");
} senao {
  dataFim = Datas.data((exercicio + 1),1,1).format("yyyy-MM-dd");
}
/*************************************************************************************
  Faz a busca dos dados relevantes e adiciona ao arquivo
**************************************************************************************/
idEntidade = Dados.contabilidade.v1.entidades.busca(criterio: "nome = '$entidade'", campos: "id", primeiro:true).id;

criteriosBusca = "data >= $dataInicio and data < $dataFim and entidade.id = $idEntidade and estadoCadastro.prontoOuEmConversao = true";
camposBusca = "especificacao, tipo, data, numero, valor, credor.tipo, credor.credorFisica.pessoaFisica.cpf, credor.credorJuridica.pessoaJuridica.cnpj, credor.credorFisica.credor.nome, credor.credorJuridica.responsavel.nome, processoAdministrativo(id, processoId, numeroProcesso, numeroContratacao, anoContratacao, modalidade), recursoVinculo.recurso.numero, despesa.organograma.numero, despesa.acao.numero, despesa.natureza.numero, natureza.numero, credor.nome, convenio.numeroConvenio, identificador, processoAdministrativo.contrato.numeroContratacao, processoAdministrativo.contrato.anoContratacao, processoAdministrativo.numeroProcesso,processoAdministrativo.anoProcesso";
ordenacaoBusca = "id asc";

r = Dados.contabilidade.v1.empenhos.busca(criterio: criteriosBusca, campos: camposBusca, ordenacao: ordenacaoBusca);

percorrer(r){ item ->
  imprimir "///despesa.natureza.numero = " + item.despesa.natureza.numero;
  
  //#Código da Unidade Orçamentária 
  codigoUnidadeOrcamentaria = item.despesa.organograma.numero;
  imprimir "codigoUnidadeOrcamentaria = $codigoUnidadeOrcamentaria";

  //#Número do Empenho
  numeroEmpenho = item.numero;
  imprimir "numeroEmpenho = $numeroEmpenho";

  //Código da Categoria Econômica
  codigoCategoriaEconomica = Caracteres.esquerda(item.despesa.natureza.numero, 1);
  imprimir "codigoCategoriaEconomica = $codigoCategoriaEconomica";

  //Código do Grupo Natureza
  codigoGrupoNatureza = Caracteres.subTexto(item.despesa.natureza.numero, 1, 1);
  imprimir "codigoGrupoNatureza = $codigoGrupoNatureza";

  //Código da Modalidade de Aplicação
  codigoModalidadeAplicacao = Caracteres.subTexto(item.despesa.natureza.numero, 2, 2);
  imprimir "codigoModalidadeAplicacao = $codigoModalidadeAplicacao";

  //Código do Elemento
  codigoElemento = Caracteres.subTexto(item.natureza.numero, 4, 2);
  imprimir "codigoElemento = $codigoElemento";
  
  //Código do Detalhamento do Elemento
  //Opcional quando codigoElemento = 11 (Pessoal Civil ) ou quando
  //codigoModalidadeAplicacao = 71 (Consórcios Públicos)  
  se(codigoElemento != "11" & codigoModalidadeAplicacao != "71" ) {
  	codigoDetalhamentoElemento = Caracteres.subTexto(item.natureza.numero, 6, 2);;
  } senao { codigoDetalhamentoElemento = " "; }
  imprimir "codigoDetalhamentoElemento = $codigoDetalhamentoElemento";
  imprimir item.natureza.numero
  
  //Iduso 
  codigoIduso = Caracteres.esquerda(item.recursoVinculo.recurso.numero, 1);
  imprimir "codigoIduso = $codigoIduso";

  //Grupo de Destinação de Recursos
  grupoDestinacaoRecursos = Caracteres.subTexto(item.recursoVinculo.recurso.numero, 1, 1);
  imprimir "grupoDestinacaoRecursos = $grupoDestinacaoRecursos";

  //Especificação das Destinações de Recursos 
  especificacaoDestinacoesRecursos = Caracteres.subTexto(item.recursoVinculo.recurso.numero, 2, 2);
  imprimir "especificacaoDestinacoesRecursos = $especificacaoDestinacoesRecursos";

  //Tipo da Ação
  tipoAcao = Caracteres.esquerda(item.despesa.acao.numero, 1);
  imprimir "tipoAcao = $tipoAcao";

  //Número do Projeto ou Atividade 
  numeroProjetoAtividade = Numeros.numero(Caracteres.subTexto(item.despesa.acao.numero,1,Caracteres.tamanho(item.despesa.acao.numero)));
  imprimir "numeroProjetoAtividade = $numeroProjetoAtividade";

  //Valor do Empenho 
  valorEmpenho = item.valor;
  imprimir "valorEmpenho = $valorEmpenho";

  //Descrição do Histórico 
  descricaoHistorico = Caracteres.esquerda(item.especificacao, 2048);
  descricaoHistorico = descricaoHistorico.substituir(";","").substituir("\n","").substituir("\r","");
  imprimir "descricaoHistorico = $descricaoHistorico";

  //Tipo do Empenho 
  descTipoEmpenho = item.tipo;
  tipoEmpenho = "n/a";
  se (descTipoEmpenho == "ORDINARIO") 	{ tipoEmpenho = "01"; }
  se (descTipoEmpenho == "ESTIMATIVO")  { tipoEmpenho = "02"; }
  se (descTipoEmpenho == "GLOBAL") 		{ tipoEmpenho = "03"; }
  imprimir "tipoEmpenho = $tipoEmpenho ($descTipoEmpenho)";

  //Data do Empenho 
  dataEmpenho = item.data.format("yyyy-MM-dd");
  imprimir "dataEmpenho = $dataEmpenho";

  //Número do Edital
  sigla = "";
  se(item.identificador == "PROCESSO") {
    numEdital = "";     
    //Define qual a sigla do processo administrativo
    mod = item.processoAdministrativo.modalidade;
    se(mod == "Outras Modalidades") 			{ sigla = "OU"}
    se(mod == "Convite") 						{ sigla = "CV"}
    se(mod == "Tomada de preço") 				{ sigla = "TP"}
    se(mod == "Concorrência") 					{ sigla = "PR"}  
    se(mod == "Pregão presencial") 				{ sigla = "PR"}
    se(mod == "Pregão eletrônico") 				{ sigla = "PE"}
    se(mod == "Dispensa de licitação") 			{ sigla = "DL"} 
    se(mod == "Leilão") 						{ sigla = "LE"}
    se(mod == "Concurso") 						{ sigla = "CP"}    
    se(mod == "Inexigibilidade de licitação") 	{ sigla = "IL"}
    se(mod == "Regime diferenciado de contratação") { sigla = "RDC"}
	//Monta o numero de edital no formato: {SiglaModalidade}{NumProcesso}/{AnoProcesso}   
    numeroProcessoLicitatorio = sigla;
    se (sigla != ""){
    	numeroProcessoLicitatorio += item.processoAdministrativo.numeroContratacao;
    	numeroProcessoLicitatorio += "/";
    	numeroProcessoLicitatorio += item.processoAdministrativo.anoContratacao;    
    } senao {
        numeroProcessoLicitatorio = "Sem Licitação";
    }  
  } senao { numeroProcessoLicitatorio = "Sem Licitação"; }
  se(numeroProcessoLicitatorio == "0/0") { numeroProcessoLicitatorio = "Sem Licitação"; }  
  imprimir "numeroProcessoLicitatorio = $numeroProcessoLicitatorio";

  //Número do Contrato 
  numeroContrato = item.processoAdministrativo.contrato.numeroContratacao?:"Sem Contrato";
  se (numeroContrato != "Sem Contrato"){
  	 numeroContrato = item.processoAdministrativo.contrato.numeroContratacao + "/" + item.processoAdministrativo.contrato.anoContratacao
  }
  imprimir "numeroContrato = $numeroContrato";
  
  // Identifica o processo multientidade
  //contratoTermo = item.processoAdministrativo.contrato.numeroContratacao
  //anoContratoTermo = item.processoAdministrativo.contrato.anoContratacao
  anoProcesso = item.processoAdministrativo.anoProcesso
  numeroProcesso =  item.processoAdministrativo.numeroProcesso    
  camposBusca  = "entidade.id,entidadePA.id,entidadePA.cnpj"
  //criteriosBusca = "numeroTermo = $contratoTermo and entidade.id = $idEntidade and ano = $anoContratoTermo";
  criteriosBusca = "numeroProcesso = $numeroProcesso and entidade.id = $idEntidade and anoProcesso = $anoProcesso";
  dadosContrato = Dados.contratos.v1.contratacoes.busca(criterio: criteriosBusca, campos: camposBusca);
  percorrer(dadosContrato){ contrato ->
    
    //imprimir "entidade id " + contrato.entidade.id
    //imprimir "entidade PA " + contrato.entidadePA.id
    
    se (contrato.entidade.id != contrato.entidadePA.id) {
      se (numeroProcessoLicitatorio != "Sem Licitação") {
        numeroProcessoLicitatorio = contrato.entidadePA.cnpj + "#" + numeroProcessoLicitatorio 
        parar ()          
      }  
     }    
  }   

  
  // Caso a modalidado do processo seja do tipo "DL", verifica se o mesmo está
  // enquadrado na lei 8666/93 Art. 24, incisos I ou II, e caso sim, seta a variavel
  // numeroProcesso com o valor 'Sem Licitação'
  se(sigla == "DL"){ 
    numeroLicitacao = item.processoAdministrativo.numeroContratacao; 
    anoLicitacao 	= item.processoAdministrativo.anoContratacao;
    numeroProcessoAdm = item.processoAdministrativo.numeroProcesso;    
    anoProcessoAdm =   item.processoAdministrativo.anoProcesso;
    camposBusca 	= "formaContratacao.fundamentacaoLegal(lei, artigo, inciso), parametroExercicio.exercicio, dataProcesso"
    criteriosBusca  = "formaContratacao.modalidade.descricao = '$mod' and entidade.id = $idEntidade and formaContratacao.numeroSequencial = $numeroLicitacao";
    dadosProcesso 	= Dados.compras.v1.processosAdministrativos.busca(criterio: criteriosBusca, campos: camposBusca);
    percorrer(dadosProcesso){ processo ->
       se (processo.parametroExercicio.exercicio == anoLicitacao){
          dataProcesso = Numeros.numero(processo.dataProcesso.format("yyyy"));
          lei = processo.formaContratacao.fundamentacaoLegal.lei;           
          artigo = processo.formaContratacao.fundamentacaoLegal.artigo;
          inciso = processo.formaContratacao.fundamentacaoLegal.inciso; 
          encontrouContrato = true;
         encontrouContrato_novo = ""
          se(sigla == "DL" 
             & lei == 8666  
             & artigo == 24 
             & (inciso == "I" || inciso =="II")) {
             //& (dataProcesso < 2018 ){            
             
             // Se a dispensa for do tipo DL e dos incisos 1 e 2, verifica se a mesma possui algum contrato
             // vinculado. Se sim, realiza o envio mesmo assim.
             criteriosContratacao = "tipoInstrumento.classificacao = 'CONTRATO' and entidade.nome = '$entidade' and anoProcesso = $anoProcessoAdm and numeroProcesso = $numeroProcessoAdm";
             encontrouContrato = Dados.contratos.v1.contratacoes.busca(criterio: criteriosContratacao, campos: "id", primeiro: true).id?:false;        
             se(!encontrouContrato || dataProcesso < 2018) {
                 numeroProcessoLicitatorio = "Sem Licitação"
                 numeroContrato = "Sem Contrato" 
             }             
          }                                  
        } 
     }
  imprimir ">>>> numeroProcessoLicitatorio = $numeroProcessoLicitatorio"; 
  }


  //Número do Convênio 
  numeroConvenio = item.convenio.numeroConvenio?:"Sem Convênio";
  imprimir "numeroConvenio = $numeroConvenio";

  //Tipo Pessoa do Credor 
  descPessoaCredor = item.credor.tipo;
  tipoPessoaCredor = "01"; // 01 - FÍSICA
  se(descPessoaCredor == "JURIDICA") { tipoPessoaCredor = "02"; }
  imprimir "tipoPessoaCredor = $tipoPessoaCredor ($descPessoaCredor)";

  //Código do Cic do Credor   
  codigoCicCredor = item.credor.credorFisica?.pessoaFisica?.cpf?: item.credor.credorJuridica.pessoaJuridica.cnpj;
  imprimir "codigoCicCredor = $codigoCicCredor";

  //Nome do Credor 
  nomeCredor = item.credor.nome;
  imprimir "nomeCredor = $nomeCredor";

  //Indicativo da Prestação de Contas 
  descIdentificacao = item.identificador;
  indicativoPrestacaoContas = "N";
  se(descIdentificacao == "ADIANTAMENTO" ||descIdentificacao == "CONVENIO" ) { indicativoPrestacaoContas = "S"; } 
  se(codigoElemento == "41" || codigoElemento == "42" || codigoElemento == "43"){ indicativoPrestacaoContas = "S"; }
  imprimir "indicativoPrestacaoContas = $indicativoPrestacaoContas ($descIdentificacao)";

  //Número do Contrato Superior 
  numeroContratoSuperior = item.empenhoPrincipal.processoAdministrativo.numeroContratacao?:" ";
  imprimir "numeroContratoSuperior = $numeroContratoSuperior";

  //Número do Convênio Superior
  numeroConvenioSuperior = item.empenhoPrincipal.convenio.numeroConvenio?:" ";
  imprimir "numeroConvenioSuperior = $numeroConvenioSuperior\n";

  // Escreve os dados gerados no arquivo txt.
  arquivoTxt.escrever(codigoUnidadeOrcamentaria + separador);
  arquivoTxt.escrever(numeroEmpenho + separador);
  arquivoTxt.escrever(codigoCategoriaEconomica + separador);
  arquivoTxt.escrever(codigoGrupoNatureza + separador);
  arquivoTxt.escrever(codigoModalidadeAplicacao + separador);
  arquivoTxt.escrever(codigoElemento + separador);
  arquivoTxt.escrever(codigoDetalhamentoElemento + separador);
  arquivoTxt.escrever(codigoIduso + separador);
  arquivoTxt.escrever(grupoDestinacaoRecursos + separador);
  arquivoTxt.escrever(especificacaoDestinacoesRecursos + separador);
  arquivoTxt.escrever(tipoAcao + separador);
  arquivoTxt.escrever(numeroProjetoAtividade + separador);
  arquivoTxt.escrever(valorEmpenho + separador);
  arquivoTxt.escrever(descricaoHistorico + separador);
  arquivoTxt.escrever(tipoEmpenho + separador);
  arquivoTxt.escrever(dataEmpenho + separador);
  arquivoTxt.escrever(numeroProcessoLicitatorio + separador);
  arquivoTxt.escrever(numeroContrato + separador);
  arquivoTxt.escrever(numeroConvenio + separador);
  arquivoTxt.escrever(tipoPessoaCredor + separador);
  arquivoTxt.escrever(codigoCicCredor + separador);
  arquivoTxt.escrever(nomeCredor + separador);
  arquivoTxt.escrever(indicativoPrestacaoContas + separador);
  arquivoTxt.escrever(numeroContratoSuperior + separador);
  arquivoTxt.escrever(numeroConvenioSuperior + separador);

  arquivoTxt.novaLinha();
}

/*************************************************************************************
  Finaliza o script
**************************************************************************************/
semErro = true;
Resultado.arquivo(arquivoTxt);

imprimir "Arquivo gerado com sucesso.";

//Definindo esquema
esquema = [
  id                     : Esquema.caracter,
  situacao				 : Esquema.caracter,
  nomeArquivo         	 : Esquema.caracter,
  codigoTce				 : Esquema.caracter,
  usuarioCriacao		 : Esquema.caracter,
  
  //Cargo
  nTextoJuridico		 : Esquema.caracter,
  tipoTextoJuridico		 : Esquema.caracter,
  totalCargosAtualizados : Esquema.caracter,
  totalCargosCriados 	 : Esquema.caracter,
  totalCargosExtintos	 : Esquema.caracter,
  totalRegistros		 : Esquema.inteiro,
  cargoLista 			 : Esquema.lista(
    Esquema.objeto([
      nomeCargo					: Esquema.caracter,
      codigoCargo				: Esquema.caracter,
      codigoTipoCargoAcumulacao	: Esquema.inteiro,
      dataFimVigenciaCargo		: Esquema.caracter,
      dataInicioVigenciaCargo	: Esquema.caracter,
      quantidadeCargaHoraria	: Esquema.inteiro,
      tipoAtualizacao			: Esquema.inteiro,
      tipoCargaHoraria			: Esquema.inteiro,
      tipoCargo					: Esquema.inteiro,
      tipoQuadro				: Esquema.inteiro   
    ])),
  
  //quadro de vagas
  anoMes						 : Esquema.caracter,
  totalVagasOcupadas   			 : Esquema.caracter,
  totalFixadaLei				 : Esquema.caracter,
  totalVagasDisponiveisVacancia  : Esquema.caracter,
  vagasLista			    	 : Esquema.lista(
    Esquema.objeto([
      codigoCargo				: Esquema.caracter,
      dataInicioVigenciaCargo	: Esquema.caracter,
      quantidadeFixadaLei		: Esquema.caracter,
      vagasDisponiveisVacancia	: Esquema.caracter,
      quantidadeVagasOcupadas	: Esquema.caracter,
      tipoQuadro				: Esquema.caracter,    
    ])),
  //Servidor
  servidorLista			    	 : Esquema.lista(
    Esquema.objeto([
      codigoNacionalidade			: Esquema.caracter,
      codigoSexo					: Esquema.caracter,
      dataNascimento				: Esquema.caracter,
      nomeMae						: Esquema.caracter,
      nomePai						: Esquema.caracter,
      nomeServidor					: Esquema.caracter,
      numeroCPF						: Esquema.caracter,
      numeroCertificadoReservista	: Esquema.caracter,
      numeroMatricula				: Esquema.caracter,
      numeroRegistroGeral			: Esquema.caracter,
      numeroTituloEleitoral			: Esquema.caracter,     
    ])),
  
  
  //ingressoEstatutario
  codigoCargo 						: Esquema.caracter,
  codigoEsferaCargoAcumulado 		: Esquema.caracter,
  dataAto 							: Esquema.caracter,
  dataDecisaoJudicial 				: Esquema.caracter,
  dataDeclaracaoBens				: Esquema.caracter,
  dataEfetivoExercicio 				: Esquema.caracter,
  dataInicioVigencia 				: Esquema.caracter,
  dataInicioVigenciaCargo 			: Esquema.caracter,
  dataLaudoSaude 					: Esquema.caracter,
  dataPosse 						: Esquema.caracter,
  dataPublicacao 					: Esquema.caracter,
  descricaoHabilitacao 				: Esquema.caracter,
  descricaoLotacao 					: Esquema.caracter,
  indicativoAcumulacaoCargo 		: Esquema.caracter,
  indicativoAptidao 				: Esquema.caracter,
  indicativoPenalidadeDisciplinar 	: Esquema.caracter,
  indicativoQuitacaoEleitoral 		: Esquema.caracter,
  nomeCargoAcumulado 				: Esquema.caracter,
  numero 							: Esquema.caracter,
  numeroDecisaoJudicial 			: Esquema.caracter,
  numeroEdital 						: Esquema.caracter,
  numeroInscricaoAprovado 			: Esquema.caracter,
  numeroMatricula 					: Esquema.caracter,
  qtdCargaHoraria 					: Esquema.caracter,
  tipoAto 							: Esquema.caracter,
  tipoCargaHoraria 					: Esquema.caracter,
  tipoEscolaridade 					: Esquema.caracter,
  tipoQuadro 						: Esquema.caracter,
  
  //ingressoContrato
  codigoCargoEmpregoFuncao 									: Esquema.caracter,
  dataFimContrato 											: Esquema.caracter,
  dataInicioVigenciaAto 									: Esquema.caracter,
  dataInicioVigenciaCargoEmprego 							: Esquema.caracter,
  dataPublicacaoAto 										: Esquema.caracter,
  descricaoFundamentoLegal 									: Esquema.caracter,
  escolaridade 											  	: Esquema.caracter,
  indicativoPenalidadeDisciplinaresExercicioFuncaoPublica 	: Esquema.caracter,
  numeroAto 												: Esquema.caracter,
  numeroCarteiraTrabalho 									: Esquema.caracter,
  quantidadeCargaHoraria									: Esquema.caracter,
  serieCarteiraTrabalho 									: Esquema.caracter,
  valorVencimento 											: Esquema.numero,
  
  //dadosFuncionaisAgentePublicoAtivo  
  dadosFuncionaisAgentePublicoLista : Esquema.lista(
    Esquema.objeto([
      numerodaMatricula 				: Esquema.caracter,
      numeroCPF							: Esquema.caracter, 
      dataInicioVigenciaVinculo			: Esquema.caracter,
      codigoTipoQuadroPessoal			: Esquema.caracter,
      codigoCargo						: Esquema.caracter,
      dataInicioVigenciaCargo			: Esquema.caracter, 
      descricaoLotacao					: Esquema.caracter,
      codigoTipoVinculo					: Esquema.caracter,
      codigoTipoMovimentacao			: Esquema.caracter,
      jornadaTrabalhoSemanal			: Esquema.caracter,
      codigoEnteDestinoOrigem			: Esquema.caracter,
      tipoUnidadeGestoraDestinoOrigem	: Esquema.caracter,
      codigoTipoOnus					: Esquema.caracter,
      
    ])),
  
  //dadosVinculoInativo
  vinculoInativoLista : Esquema.lista(
    Esquema.objeto([
      numeroMatricula 					: Esquema.caracter,
      numeroCpf 						: Esquema.caracter,
      dataInicioVigenciaSituacaoVinculo : Esquema.caracter,
      nomeCargoOrigem 					: Esquema.caracter,
      especificacaoVinculo 				: Esquema.caracter,
    ])),
  
  //dadosVinculoPensionista
  vinculoPensionistaLista : Esquema.lista(
    Esquema.objeto([
      numeroMatricula			: Esquema.caracter, 
      numeroCpf					: Esquema.caracter, 
      dataInicioVigenciaVinculo	: Esquema.caracter, 
      especificacaoVinculo		: Esquema.caracter, 
      cpfInstituidorPensao		: Esquema.caracter,
      nomeInstituidorPensao		: Esquema.caracter,
    ])),
  
  //componentesFolhaPagamento:
  totalComponenteFolha	: Esquema.caracter,
  componenteFolhaLista	: Esquema.lista(
    Esquema.objeto([
      anoMes						: Esquema.caracter,
      baseLegal						: Esquema.caracter,
      codigo						: Esquema.caracter,
      descricao						: Esquema.caracter,
      indicadorPermanenteEventual	: Esquema.caracter,
      natureza						: Esquema.caracter
    ])),
  
  //Folha de pagemento
  folhaPagamentoLista : Esquema.lista(Esquema.objeto([
    codigoAgencia				: Esquema.caracter,
    codigoBanco					: Esquema.caracter,
    codigoConta					: Esquema.caracter,
    codigoUnidadeOrcamentaria	: Esquema.caracter,
    indicativoContaBancaria		: Esquema.caracter,
    numeroCPF					: Esquema.caracter,
    numeroMatricula				: Esquema.caracter,
    totalValor					: Esquema.numero, 
    lancamentos					: Esquema.lista(Esquema.objeto([
      codigoComponente				: Esquema.caracter,
      indicativoProventoDesconto	: Esquema.caracter,
      valorComponente				: Esquema.numero,   
    ]))
  ])),
  
  //Concurso/Processo seletivo
  dataHomologacaoResultado 	: Esquema.caracter,
  dataValidadeConcurso 	   	: Esquema.caracter,
  especialidadesLista 		: Esquema.lista(Esquema.objeto([
    codigoCargo 					: Esquema.caracter,
    dataHomologacao					: Esquema.caracter,
    dataInicioVigenciaCargo			: Esquema.caracter,
    descricaoEspecialidade			: Esquema.caracter,
    descricaoHabilitacao 			: Esquema.caracter,
    idadeMaxima 					: Esquema.caracter,
    indicativoCadastroReserva 		: Esquema.caracter,
    localDistribuicaoVagas 			: Esquema.caracter,
    notaCorteAprovacao 				: Esquema.numero,
    numeroEspecialidade 			: Esquema.caracter,
    quantidadeVagasAfrodescendente 	: Esquema.caracter,
    quantidadeVagasDeficiente 		: Esquema.caracter,
    quantidadeVagasGeral 			: Esquema.caracter,
    quantidadeVagasIndios 			: Esquema.caracter,
    tipoDistribuicaoVagas 			: Esquema.caracter,
    tipoEscolaridade 				: Esquema.caracter,
    tipoQuadro 						: Esquema.caracter,
    resultadosConcurso : Esquema.lista(Esquema.objeto([
      cpfAprovado 				: Esquema.caracter,
      nomeAprovado 				: Esquema.caracter,
      notaFinalAprovado 		: Esquema.numero,
      numeroInscricao 			: Esquema.caracter,
      ordemClassificacaoGeral 	: Esquema.caracter,     
    ])),
    
  ])), 
  quantidadeAprovadosPorTipoReservaVagasPortadorDeficiencia 	: Esquema.caracter, 
  quantidadeAprovadosTipoReservaVagasAfrodescendente 			: Esquema.caracter, 
  quantidadeAprovadosTipoReservaVagasIndio 						: Esquema.caracter, 
  quantidadeGeralAprovados 										: Esquema.caracter, 
  quantidadeRegistrosEspecialidades 							: Esquema.caracter, 
  tipoEdital 													: Esquema.caracter, 
  
  //Prorrogação Concurso
  dataProrrogacao		: Esquema.caracter,
  dataValidade			: Esquema.caracter,
  numeroAtoProrrogacao	: Esquema.caracter,
  
  //Alteração da posse
  quantidadeRegistros	: Esquema.caracter,
  alteracoesLista 		: Esquema.lista(
    Esquema.objeto([
      codigoCargo 				: Esquema.caracter,
      dataInicioVigencia 		: Esquema.caracter,
      dataOcorrenciaAlteracao 	: Esquema.caracter,
      dataPosse 				: Esquema.caracter,
      numeroEspecialidade 		: Esquema.caracter,
      numeroInscricao 			: Esquema.caracter,
      tipoAlteracaoPosse		: Esquema.caracter,
      tipoQuadro 				: Esquema.caracter,  
    ])),
  
  //parecerControleInterno
  numeroAto 	: Esquema.caracter,
  tipoParecer 	: Esquema.caracter,
]

//Definindo a Fonte Dinamica
fonteDinamica = Dados.dinamico.v2.novo(esquema);

//Definindo Parametros
dInicial           = (parametros.dataInicial?.valor) ?: ""; 
dFinal             = (parametros.dataFinal?.valor) ?: "" 
lAssuntos          = (parametros.assuntos?.selecionados?.valor) ?: []
lCodigosTce        = (parametros.codigosTce?.selecionados?.valor) ?: []
sAmbienteTce       = (parametros.ambienteTce?.selecionado?.valor) ?: ""
sOperacao          = (parametros.operacao?.selecionado?.valor) ?: ""
sStatus            = (parametros.status?.selecionado?.valor) ?: ""
sRegistrosProprios = (parametros.registrosProprios?.selecionado?.valor) ?: ""
pSituacao          = (parametros.situacaoEnvio?.selecionado?.valor) ?: ""

//Definindo Critério
sCriterioControleTCE = "nomeTce elike 'e-Sfinge_TCE-SC'"
if (dInicial) {
  sCriterioControleTCE += " and dataHoraCriacao >= '${dInicial.formatar('yyyy-MM-dd')}T00:00:00'"
}
if (dFinal) {
  sCriterioControleTCE += " and dataHoraCriacao <= '${dFinal.formatar('yyyy-MM-dd')}T23:59:59'"
}
imprimir "1 - sCriterioControleTCE: $sCriterioControleTCE"

listaAssuntos = []

if (lAssuntos) {
  lAssuntos = ("" + lAssuntos).expressao(~/[\[\]]/).substituirPor(""); 
  (lAssuntos.tokenize(',')).each{p ->
    listaAssuntos << "'${p.trim()}'"
  }
  
  listaAssuntos = ("" + listaAssuntos).expressao(~/[\[\]]/).substituirPor(""); 
  
  sCriterioControleTCE += " and nomeArquivo in ($listaAssuntos)"  
  imprimir "2 - sCriterioControleTCE: $sCriterioControleTCE"
}

listaCodigosTce = []
if (lCodigosTce) {
  lCodigosTce = ("" + lCodigosTce).expressao(~/[\[\]]/).substituirPor(""); 
  (lCodigosTce.tokenize(',')).each{p ->
    listaCodigosTce << "'${p.trim()}'"
  }
  listaCodigosTce = ("" + listaCodigosTce).expressao(~/[\[\]]/).substituirPor(""); 
  sCriterioControleTCE += " and codigoTce in ($listaCodigosTce)"  
  imprimir "20 - sCriterioControleTCE: $sCriterioControleTCE"
}

if(sAmbienteTce){
  sCriterioControleTCE += " and ambienteTce = '$sAmbienteTce'"  
  imprimir "21 - sCriterioControleTCE: $sCriterioControleTCE"
}

sCriterioControleTCE += " and operacaoEnvio = 'INCLUIR'"  
imprimir "22 - sCriterioControleTCE: $sCriterioControleTCE"

sCriterioControleTCE += " and status = 'SUCESSO'"
imprimir "23 - sCriterioControleTCE: $sCriterioControleTCE"

filtroUsuario = [{true}]
if(sRegistrosProprios == 'SIM'){
  filtroUsuario = [{it.usuarioCriacao == "${contextoExecucao.usuario.id}"}]
}

sOrdenacaoControleTCE = "nomeArquivo, dataHoraCriacao asc"

//Buscando na fonte e Filtrando os ja cancelados
listaCancelados 		= []
listaGeralCodigosTce 	= []
listaCodigosTceAtivos 	= []
listaGeralCancelados	= []

Dados.'folha-integracao'.v1.envioEsfinge.busca(criterio: sCriterioControleTCE, campos: "operacaoEnvio, dadosEnvioJson, nomeArquivo, idDado, codigoTce, dataHoraCriacao, codigoCancelamentoTce", ordenacao: sOrdenacaoControleTCE).collect{ it }.findAll( filtroUsuario ).each{ itemControleTce -> 
  listaGeralCodigosTce << itemControleTce.codigoTce 
}

listaGeralCodigosTce.collate(149).each { itListaCod ->
  filtroCanceladosEsfinge = "nomeTce elike 'e-Sfinge_TCE-SC' and codigoTce in ('${itListaCod.join("','")}') and operacaoEnvio = 'CANCELAR' and status = 'SUCESSO'"
  Dados.'folha-integracao'.v1.envioEsfinge.busca(criterio: filtroCanceladosEsfinge, campos: "codigoTce",ordenacao: "dataHoraCriacao asc").each{
    listaGeralCancelados << it.codigoTce
  }
}

listaCodigosTceAtivos = listaGeralCodigosTce.minus(listaGeralCancelados)
listaCancelados = listaGeralCodigosTce.minus(listaCodigosTceAtivos)

if(pSituacao == "ATIVOS"){
  listaCoditoTce = listaCodigosTceAtivos
}
if(pSituacao == "CANCELADOS"){
  listaCoditoTce = listaCancelados
}
if(pSituacao == "TODOS"){
  listaCoditoTce = listaGeralCodigosTce
}

imprimir sCriterioControleTCE

//Buscando na fonte
listaCoditoTce.collate(149).each { itListaCod ->
  filtroEnvioEsfinge = "nomeTce elike 'e-Sfinge_TCE-SC' and codigoTce in ('${itListaCod.join("','")}') and operacaoEnvio = 'INCLUIR' and status = 'SUCESSO'"
  
  Dados.'folha-integracao'.v1.envioEsfinge.busca(criterio: filtroEnvioEsfinge, campos: "dadosEnvioJson, nomeArquivo, idDado, codigoTce, dataHoraCriacao, codigoCancelamentoTce", ordenacao: sOrdenacaoControleTCE).collect{ it }.findAll( filtroUsuario ).each{ itemControleTce ->
    
    //imprimir itemControleTce
    dadosEnvioJson = itemControleTce.dadosEnvioJson
    assunto = itemControleTce.nomeArquivo
    tamanho = dadosEnvioJson.size()
    
    if(itemControleTce.codigoTce in listaCodigosTceAtivos){
      situacao = "Ativo"
    }else{
      situacao = "Cancelado"
    }
    
    //imprimir "dados envio: " + dadosEnvioJson
    
    //Startando Listas
    cargoLista 							= []
    vagasLista 							= []
    componenteFolhaLista 				= []
    objeto 	 							= []
    folhaPagamentoLista 				= []
    especialidadesLista 				= []
    servidorLista 						= []
    dadosFuncionaisAgentePublicoLista 	= []
    vinculoInativoLista 				= []
    vinculoPensionistaLista 			= []
    alteracoesLista 					= []
    
    // Para os casos em que os dados são codificados antes de gravar na fonte, como a folha de pagamento
    if (dadosEnvioJson.substring(0, 6) == "BASE64") {
      arquivoCodificado = dadosEnvioJson.substring(6)
      
      arquivoDecodificado = BaseCodec.padrao64().decodifica(arquivoCodificado)
      
      zip = Arquivo.ler(arquivoDecodificado.arquivo(), 'zip')
      
      percorrer(zip) { item ->
        teste = Arquivo.ler(item.arquivo, 'txt')
        
        percorrer(enquanto: { teste.contemProximaLinha() }) {
          dadosEnvioJson = teste.lerLinha()
        }  
      }
      
      tamanho = dadosEnvioJson.size()
    }
    
    if(tamanho > 0){    
      if(dadosEnvioJson[tamanho - 1] == "]"){    
        //json = dadosEnvioJson.substring(1, (tamanho - 1)) 
        json = '{"' +assunto+ '":' + dadosEnvioJson + "}"
        
      }else{
        json = dadosEnvioJson
      }    
      objeto = JSON.ler(json)
      imprimir "objeto: " + objeto
      
      //Cargos
      if(assunto in ["atualizacaoCargo", "atualizacaoCargoComplemento"]){
        
        if(assunto == "atualizacaoCargo"){
          cargos = objeto.atualizacaoCargoDTO      
        }else{
          cargos = objeto.atualizacoes   
        }
        for(item in cargos){
          cargoLista << [    
            nomeCargo 					: item.nomeCargo,                     
            codigoCargo 				: item.codigoCargo,
            codigoTipoCargoAcumulacao 	: item.codigoTipoCargoAcumulacao ?: 0,
            dataFimVigenciaCargo 		: getDate(item.dataFimVigenciaCargo),
            dataInicioVigenciaCargo 	: getDate(item.dataInicioVigenciaCargo), 
            quantidadeCargaHoraria 		: item.quantidadeCargaHoraria ?: 0,
            tipoAtualizacao 			: item.tipoAtualizacao ?: 0,
            tipoCargaHoraria 			: item.tipoCargaHoraria ?: 0,
            tipoCargo 					: item.tipoCargo ?: 0,
            tipoQuadro 					: item.tipoQuadro ?: 0,
          ]
        }
      }
      
      if(assunto == "quadroVagasEnviar"){
        quadroVagas = objeto.quadroVagas
        for(vaga in quadroVagas){
          vagasLista << [
            codigoCargo					: vaga.codigoCargo,
            dataInicioVigenciaCargo		: getDate(vaga.dataInicioVigenciaCargo),
            quantidadeFixadaLei			: vaga.quantidadeFixadaLei,
            vagasDisponiveisVacancia	: vaga.quantidadeVagasDisponiveisVacancia,
            quantidadeVagasOcupadas		: vaga.quantidadeVagasOcupadas,
            tipoQuadro					: vaga.tipoQuadro,    
          ]
        }
      }
      
      if(assunto == "componenteFolhaPagamento"){
        componenteFolha = objeto.componentesFolhaPagamento
        for(folha in componenteFolha){
          componenteFolhaLista	<< [
            anoMes						: getDate(folha.anoMes),
            baseLegal					: folha.baseLegal,
            codigo						: folha.codigo,
            descricao					: folha.descricao,
            indicadorPermanenteEventual	: folha.indicadorPermanenteEventual,
            natureza					: folha.natureza
          ]
        }
      }
      
      if(assunto == "folhaPagamento"){     
        lancamentos = []
        for(folha in objeto.folhaPagamento){       
          totalValor = 0
          folha.lancamentos.valorComponente.findAll{ valor ->
            totalValor += valor
          }        
          folhaPagamentoLista	<< [
            codigoAgencia				: folha.codigoAgencia,
            codigoBanco					: folha.codigoBanco,
            codigoConta					: folha.codigoConta,
            codigoUnidadeOrcamentaria	: folha.codigoUnidadeOrcamentaria,
            indicativoContaBancaria		: folha.indicativoContaBancaria,
            numeroCPF					: getCPF(folha.numeroCPF),
            numeroMatricula				: folha.numeroMatricula,
            totalValor					: totalValor,
            lancamentos  				: folha.lancamentos         
          ]
        }
      }
      
      if(assunto == "concurso"){       
        for(folha in objeto.especialidades){        
          especialidadesLista << [
            codigoCargo 					: folha.codigoCargo,
            dataHomologacao					: getDate(folha.dataHomologacao),
            dataInicioVigenciaCargo			: getDate(folha.dataInicioVigenciaCargo),
            descricaoEspecialidade			: folha.descricaoEspecialidade,
            descricaoHabilitacao 			: folha.descricaoHabilitacao,
            idadeMaxima 					: folha.idadeMaxima,
            indicativoCadastroReserva 		: folha.indicativoCadastroReserva,
            localDistribuicaoVagas 			: folha.localDistribuicaoVagas,
            notaCorteAprovacao 				: folha.notaCorteAprovacao ?: null,
            numeroEspecialidade 			: folha.numeroEspecialidade,
            quantidadeVagasAfrodescendente 	: folha.quantidadeVagasAfrodescendente,
            quantidadeVagasDeficiente 		: folha.quantidadeVagasDeficiente,
            quantidadeVagasGeral 			: folha.quantidadeVagasGeral,
            quantidadeVagasIndios 			: folha.quantidadeVagasIndios,          
            tipoDistribuicaoVagas 			: folha.tipoDistribuicaoVagas,
            tipoEscolaridade 				: folha.cartipoEscolaridade,
            tipoQuadro 						: folha.tipoQuadro,
            resultadosConcurso 				: folha.resultadosConcurso,          
          ]
        }
      }
      
      if(assunto == "servidor"){
        for(servidor in objeto.servidor){
          servidorLista << [
            codigoNacionalidade			: servidor.codigoNacionalidade,
            codigoSexo					: servidor.codigoSexo,
            dataNascimento				: getDate(servidor.dataNascimento),
            nomeMae						: servidor.nomeMae,
            nomePai						: servidor.nomePai,
            nomeServidor				: servidor.nomeServidor,
            numeroCPF					: getCPF(servidor.numeroCPF),
            numeroCertificadoReservista	: servidor.numeroCertificadoReservista,
            numeroMatricula				: servidor.numeroMatricula,
            numeroRegistroGeral			: servidor.numeroRegistroGeral,
            numeroTituloEleitoral		: servidor.numeroTituloEleitoral,
          ]        
        }       
      }
      
      if(assunto == "dadosFuncionaisAgentePublicoAtivo"){
        for(item in objeto.dadosFuncionaisAgentePublicoAtivo){
          dadosFuncionaisAgentePublicoLista << [        
            numerodaMatricula 		   	 	: item.numerodaMatricula,
            numeroCPF						: getCPF(item.numeroCPF),
            dataInicioVigenciaVinculo		: getDate(item.dataInicioVigenciaVinculo), 
            codigoTipoQuadroPessoal			: item.codigoTipoQuadroPessoal,
            codigoCargo						: item.codigoCargo,
            dataInicioVigenciaCargo			: getDate(item.dataInicioVigenciaCargo), 
            descricaoLotacao				: item.descricaoLotacao,
            codigoTipoVinculo				: item.codigoTipoVinculo,
            codigoTipoMovimentacao			: item.codigoTipoMovimentacao,
            jornadaTrabalhoSemanal			: item.jornadaTrabalhoSemanal,
            codigoEnteDestinoOrigem			: item.codigoEnteDestinoOrigem,
            tipoUnidadeGestoraDestinoOrigem	: item.tipoUnidadeGestoraDestinoOrigem,
            codigoTipoOnus					: item.codigoTipoOnus,
          ]
        }
      }
      
      if(assunto == "dadosVinculoInativo"){
        for(item in objeto.dadosVinculoInativo){
          vinculoInativoLista << [
            numeroMatricula 					: item.numeroMatricula,
            numeroCpf 							: getCPF(item.numeroCpf),
            dataInicioVigenciaSituacaoVinculo 	: getDate(item.dataInicioVigenciaSituacaoVinculo),
            nomeCargoOrigem 				  	: item.nomeCargoOrigem,
            especificacaoVinculo 				: item.especificacaoVinculo,
          ]        
        }
      }
      
      if(assunto == "dadosVinculoPensionista"){
        for(item in objeto.dadosVinculoPensionista){
          vinculoPensionistaLista << [
            numeroMatricula				: item.numeroMatricula, 
            numeroCpf					: getCPF(item.numeroCpf), 
            dataInicioVigenciaVinculo	: getDate(item.dataInicioVigenciaVinculo), 
            especificacaoVinculo		: item.especificacaoVinculo,
            cpfInstituidorPensao		: getCPF(item.cpfInstituidorPensao),
            nomeInstituidorPensao		: item.nomeInstituidorPensao,
          ]
        }
      }
      
      if(assunto == "alteracaoPosse"){
        for(item in objeto.alteracoes){
          alteracoesLista << [
            codigoCargo 			: item.codigoCargo,
            dataInicioVigencia 		: getDate(item.dataInicioVigencia),
            dataOcorrenciaAlteracao : getDate(item.dataOcorrenciaAlteracao),
            dataPosse 				: getDate(item.dataPosse),
            numeroEspecialidade 	: item.numeroEspecialidade,
            numeroInscricao 		: item.numeroInscricao,
            tipoAlteracaoPosse		: item.tipoAlteracaoPosse,
            tipoQuadro 				: item.tipoQuadro, 
          ]
        }	
      }  
    }
    
    sNomeArquivo = "Não definido"
    iSeqArquivo = 99
    switch(itemControleTce.nomeArquivo){
      case "atualizacaoCargo" : 
      sNomeArquivo = "Atualização de cargo ou função"; 
      iSeqArquivo = 1;
      break;
      case "atualizacaoCargoComplemento" : 
      sNomeArquivo = "Atualização do Cargo ou Função - Complemento"; 
      iSeqArquivo = 2;
      break;
      case "quadroVagasEnviar" : 
      sNomeArquivo = "Quadro de Vagas"; 
      iSeqArquivo = 3;
      break;
      case "concurso" : 
      sNomeArquivo = "Concurso/Processo Seletivo"; 
      iSeqArquivo = 4;
      break;
      case "prorrogacaoConcurso" : 
      sNomeArquivo = "Prorrogação do Concurso"; 
      iSeqArquivo = 5;
      break;
      case "alteracaoPosse" : 
      sNomeArquivo = "Alteração da Posse"; 
      iSeqArquivo = 6;
      break;
      case "servidor" : 
      sNomeArquivo = "Identificação de Agente Público Ativo/Inativo e Pensionista"; 
      iSeqArquivo = 7;
      break;
      case "ingressoEstatutario" : 
      sNomeArquivo = "Ingresso Estatutário"; 
      iSeqArquivo = 8;
      break;
      case "ingressoContrato" : 
      sNomeArquivo = "Ingresso Emprego Público"; 
      iSeqArquivo = 9;
      break;
      case "parecerControleInterno" : 
      sNomeArquivo = "Parecer do Controle Interno"; 
      iSeqArquivo = 10;
      break;
      case "dadosFuncionaisAgentePublicoAtivo" : 
      sNomeArquivo = "Dados Funcionais do Agente Público Ativo"; 
      iSeqArquivo = 11;
      break;
      case "dadosVinculoInativo" : 
      sNomeArquivo = "Dados do Vínculo de Inativo"; 
      iSeqArquivo = 12;
      break;
      case "dadosVinculoPensionista" : 
      sNomeArquivo = "Dados do Vínculo de Pensionista"; 
      iSeqArquivo = 13;
      break;
      case "componenteFolhaPagamento" : 
      sNomeArquivo = "Componentes da Folha de Pagamento"; 
      iSeqArquivo = 14;
      break;
      case "folhaPagamento" : 
      sNomeArquivo = "Folha de Pagamento"; 
      iSeqArquivo = 15;
      break;
    }
    
    registro = [
      id	    			: itemControleTce.id,
      situacao			  	: situacao,
      nomeArquivo      	   	: sNomeArquivo,
      codigoTce			   	: itemControleTce.codigoTce,
      usuarioCriacao		: itemControleTce.usuarioCriacao,
      //Cargo
      cargoLista 			   	: cargoLista,
      nTextoJuridico		  	: objeto.numeroTextoJuridico,
      totalCargosAtualizados 	: objeto.quantidadeCargosAtualizados,
      totalCargosCriados 	   	: objeto.quantidadeCargosCriados,
      totalCargosExtintos	   	: objeto.quantidadeCargosExtintos,
      totalRegistros		   	: objeto.quantidadeRegistros,
      tipoTextoJuridico	   		: objeto.tipoTextoJuridico,
      
      //quadrovagas
      vagasLista			   	  	: vagasLista,
      anoMes					  	: getDate(objeto.anoMes),
      totalVagasOcupadas   	  	   	: objeto.quantidadeVagasOcupadas,
      totalFixadaLei		  		: objeto.quantidadeFixadaLei,
      totalVagasDisponiveisVacancia : objeto.quantidadeVagasDisponiveisVacancia,
      
      //Servidor
      servidorLista : servidorLista,
      
      //ingressoEstatutario
      codigoCargo 						: objeto.codigoCargo,
      codigoEsferaCargoAcumulado 		: objeto.codigoEsferaCargoAcumulado,
      dataAto 							: getDate(objeto.dataAto),
      dataDecisaoJudicial 				: getDate(objeto.dataDecisaoJudicial),
      dataDeclaracaoBens				: getDate(objeto.dataDeclaracaoBens),
      dataEfetivoExercicio 				: getDate(objeto.dataEfetivoExercicio),
      dataInicioVigencia 				: getDate(objeto.dataInicioVigencia),
      dataInicioVigenciaCargo 			: getDate(objeto.dataInicioVigenciaCargo),
      dataLaudoSaude 					: getDate(objeto.dataLaudoSaude),
      dataPosse 						: getDate(objeto.dataPosse),
      dataPublicacao 					: getDate(objeto.dataPublicacao),
      descricaoHabilitacao 				: objeto.descricaoHabilitacao,
      descricaoLotacao 					: objeto.descricaoLotacao,
      indicativoAcumulacaoCargo 		: objeto.indicativoAcumulacaoCargo,
      indicativoAptidao 				: objeto.indicativoAptidao,
      indicativoPenalidadeDisciplinar 	: objeto.indicativoPenalidadeDisciplinar,
      indicativoQuitacaoEleitoral 		: objeto.indicativoQuitacaoEleitoral,
      nomeCargoAcumulado 				: objeto.nomeCargoAcumulado,
      numero 							: objeto.numero,
      numeroDecisaoJudicial 			: objeto.numeroDecisaoJudicial,
      numeroEdital 						: objeto.numeroEdital,
      numeroInscricaoAprovado 			: objeto.numeroInscricaoAprovado,
      numeroMatricula 					: objeto.numeroMatricula,
      qtdCargaHoraria 					: objeto.qtdCargaHoraria,
      tipoAto 							: objeto.tipoAto,
      tipoCargaHoraria 					: objeto.tipoCargaHoraria,
      tipoEscolaridade 					: objeto.tipoEscolaridade,
      tipoQuadro 						: objeto.tipoQuadro,
      
      //ingressoContrato
      codigoCargoEmpregoFuncao : objeto.codigoCargoEmpregoFuncao, 
      
      dataFimContrato 											: getDate(objeto.dataFimContrato), 
      dataInicioVigenciaAto 									: getDate(objeto.dataInicioVigenciaAto),
      dataInicioVigenciaCargoEmprego 							: getDate(objeto.dataInicioVigenciaCargoEmprego),
      dataPublicacaoAto 										: getDate(objeto.dataPublicacaoAto),
      descricaoFundamentoLegal 									: objeto.descricaoFundamentoLegal,
      escolaridade 												: objeto.escolaridade, 
      indicativoPenalidadeDisciplinaresExercicioFuncaoPublica 	: objeto.indicativoPenalidadeDisciplinaresExercicioFuncaoPublica,
      numeroCarteiraTrabalho 									: objeto.numeroCarteiraTrabalho, 
      quantidadeCargaHoraria									: objeto.quantidadeCargaHoraria, 
      serieCarteiraTrabalho 									: objeto.serieCarteiraTrabalho, 
      valorVencimento 											: objeto.valorVencimento ?: null,
      
      //dadosFuncionaisAgentePublicoAtivo
      dadosFuncionaisAgentePublicoLista : dadosFuncionaisAgentePublicoLista,
      
      //dadosVinculoInativo
      vinculoInativoLista : vinculoInativoLista,
      
      //dadosVinculoPensionista
      vinculoPensionistaLista : vinculoPensionistaLista,
      
      //componentesFolhaPagamento
      componenteFolhaLista 	: componenteFolhaLista,
      totalComponenteFolha	: objeto.quantidadeComponenteFolha,
      
      //Folha pagamento
      folhaPagamentoLista	: folhaPagamentoLista,
      
      //concurso
      dataHomologacaoResultado 									: getDate(objeto.dataHomologacaoResultado),
      dataValidadeConcurso 										: getDate(objeto.dataValidadeConcurso),
      especialidadesLista 										: especialidadesLista,
      quantidadeAprovadosPorTipoReservaVagasPortadorDeficiencia : objeto.quantidadeAprovadosPorTipoReservaVagasPortadorDeficiencia, 
      quantidadeAprovadosTipoReservaVagasAfrodescendente 		: objeto.quantidadeAprovadosTipoReservaVagasAfrodescendente, 
      quantidadeAprovadosTipoReservaVagasIndio 					: objeto.quantidadeAprovadosTipoReservaVagasIndio, 
      quantidadeGeralAprovados 									: objeto.quantidadeGeralAprovados, 
      quantidadeRegistrosEspecialidades 						: objeto.quantidadeRegistrosEspecialidades, 
      tipoEdital 												: objeto.tipoEdital, 
      
      //Prorrogação Concurso
      dataProrrogacao		: getDate(objeto.dataProrrogacao),
      dataValidade			: getDate(objeto.dataValidade),
      numeroAtoProrrogacao	: objeto.numeroAtoProrrogacao,
      
      //parecerControleInterno
      numeroAto : objeto.numeroAto,
      tipoParecer : objeto.tipoParecer,
      
      //Alteração da posse
      quantidadeRegistros	: objeto.quantidadeRegistros,
      alteracoesLista 		: alteracoesLista    
    ]
    
    fonteDinamica.inserirLinha(registro);
  }
}

//Funções
//Formatar datas
def getDate(date){
  if(date){    
    //Formatação para datas completas
    if(date.size() == 10){
      def newDate = Date.parse("yyyy-MM-dd", date).format("dd/MM/yyyy")    
      return newDate
    }    
    //Formatação para Mes e Ano
    if(date.size() == 6){
      newDate = date.substring(4) + "/" + date.substring(0, 4)
      return newDate
    } 
  }
}

//Formatar CPF
def getCPF(campo){
  if(campo){
    campoFormatado 	= campo.subTexto(0,3) + ".";
    campoFormatado += campo.subTexto(3,3) + ".";
    campoFormatado += campo.subTexto(6,3) + "-";
    campoFormatado += campo.subTexto(9,2);
    
    return campoFormatado
  }
}

retornar fonteDinamica

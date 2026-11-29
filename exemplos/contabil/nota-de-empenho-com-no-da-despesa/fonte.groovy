utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();
utilRds =  Scripts."util.rds".importar();

// criando esquema
esquema = [
  tipoEmpenho : Esquema.caracter,
  numeroOrgao : Esquema.caracter,
  descricaoOrgao : Esquema.caracter,
  numeroUnidade : Esquema.caracter,
  descricaoUnidade : Esquema.caracter,
  numeroFuncional : Esquema.caracter,
  descricaoFuncional : Esquema.caracter,
  numeroProjAtiv : Esquema.caracter,
  descricaoProjAtiv : Esquema.caracter,
  numeroNaturezaDespesa : Esquema.caracter,
  descricaoNaturezaDespesa : Esquema.caracter,
  numeroDespesa : Esquema.caracter,
  numeroRecurso : Esquema.caracter,
  descricaoRecurso : Esquema.caracter,
  totalA : Esquema.numero,
  numeroEmpenho : Esquema.caracter,
  dataEmpenho : Esquema.caracter,
  valorEmpenho : Esquema.numero,
  valorAnulacaoEmpenho : Esquema.numero,
  valorEmpenhosAnteriores : Esquema.numero,
  totalB : Esquema.numero,
  totalAB : Esquema.numero,
  nomeCredor : Esquema.caracter,
  enderecoCredor : Esquema.caracter,
  cpfCnpjCredor : Esquema.caracter,
  cidadeCredor : Esquema.caracter,
  ufCredor : Esquema.caracter,
  banco : Esquema.caracter,
  agencia : Esquema.caracter,
  conta : Esquema.caracter,
  tipoConta : Esquema.caracter,
  telefone :  Esquema.caracter,
  inscricaoEstadualCredor : Esquema.caracter,
  especificacaoEmpenho : Esquema.caracter,
  fonteRecursoEmpenho : Esquema.caracter,
  valorGeral : Esquema.caracter,
  fundamentoLegal : Esquema.caracter,
  modalidadeLicitacao : Esquema.caracter,
  contrato : Esquema.caracter,
  numeroContrato : Esquema.caracter,
  numeroAnoContrato : Esquema.caracter,
  valorDotacao : Esquema.numero,
  valorDotacaoAtualizada : Esquema.numero,
  numeroAnoAta: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
              Esquema.objeto([
                nome: Esquema.caracter,
                cpf: Esquema.caracter,
                funcao: Esquema.caracter,
                complemento: Esquema.caracter
              ])),
  listaPagamentosEmpenhos : Esquema.lista(
              Esquema.objeto([
                  numeroPagamento : Esquema.caracter,
                  contaBanco : Esquema.caracter,
                  valorPago : Esquema.numero,
                  valorRetido : Esquema.numero,
                  valorLiquidoPago : Esquema.numero
              ])),
  valorTotalPago : Esquema.numero,
  valorTotalAPagar : Esquema.numero,
  existeOP : Esquema.caracter,
  totalGeralEmpenho : Esquema.numero,
  categoria: Esquema.caracter,
  motivo_anulacao: Esquema.caracter,
  valor_retencao_extraorcamentario: Esquema.numero,
  valor_retencao_orcamentaria: Esquema.numero,
  composicao_retencoes : Esquema.lista(
              Esquema.objeto([
                  tipo : Esquema.caracter,
                  descricao : Esquema.caracter,
                  valor : Esquema.numero
              ])),
  
  valor_subempenhos_anteriores: Esquema.numero,
  valor_subempenho: Esquema.numero,
  valor_anulado_subempenho:Esquema.numero, 
  especificacao_subempenho: Esquema.caracter,
  numero_solicitacao_fornecimento: Esquema.caracter,
  data_vencimento_estimativa: Esquema.caracter,
  data_processo_administrativo: Esquema.caracter, 
  data_contratacao: Esquema.caracter,
  numeroProcessoAdm: Esquema.caracter,
  dataHomologProcessoAdm: Esquema.caracter,
  seqContratacao: Esquema.caracter,
  seqLicitacao: Esquema.caracter,
  numAditivoSolFornec: Esquema.caracter,
  credorDevedorNome: Esquema.caracter,
  credorDevedorCpfCnpj: Esquema.caracter,
  anoContratacaoEmp: Esquema.caracter,
  numeroContratacaoEmp: Esquema.caracter
];

aux_data_processo_administrativo = "";
aux_data_vencimento_estimativa = "";
aux_data_contratacao = "";
numeroProcessoAdm = "";
seqContratacao = "";
seqLicitacao = "";
numeroAnoAta = "";

aux_motivo_anulacao = "";
aux_valor_retencao_extraorcamentario = 0.0;
aux_valor_retencao_orcamentaria = 0.0;
aux_numero_solicitacao_fornecimento = 0;

//variaveis auxiliares referente ao subempenho
aux_valor_subempenhos_anteriores = 0.0;
aux_valor_subempenho = 0.0;
aux_valor_subempenho_anulado = 0.0;
aux_especificacao_subempenho = "";

// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

// acessando os dados do parâmetro
listaIdsEmpenhos = parametros.id.selecionados.valor;
numerosEmpenhos = parametros.numerosEmpenhos?.selecionados?.valor?:nulo;
p_assinatura = parametros.assinatura?.valor?:nulo;
par_nrosubempenho = parametros?.nroSubEmpenho?.valor?:nulo;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

/*Parametros do Relatório*/
exercicio = parametros.p_exercicio?.valor?:nulo;
entidade  = parametros.p_entidade?.valor?:nulo; //parametros.entidade.valor?:nulo;
listaIdsDespesas= [];

ehValido = true;
ehAmbienteSistema = true;
// vamos criar o criterio com base nessa condição.
se(Integer.valueOf(listaIdsEmpenhos[0]) == 0){
  ehAmbienteSistema = false; // informo se a nota  é de ambiente do sistema ou não.
  // verifica se os parâmeros estão preenchidos.
  se(numerosEmpenhos == nulo || exercicio == nulo || entidade == nulo){
    ehValido = false;
  }senao{
    numerosEmpenhos = utilitarios.numeracaoDocumentosLotes(numerosEmpenhos);
    imprimir "numerosEmpenhos: $numerosEmpenhos"
    //numerosEmpenhos = numerosEmpenhos.unique();
    //numerosEmpenhos = numerosEmpenhos.join(",");
  }
}senao{
  listaIdsEmpenhos = listaIdsEmpenhos.join(",");
}

getDataAditivo = { in_idEmpenho ->
  dataAditivo = "";
  tentar {
    dadosEmpenhos = Dados.contabilidade.v1
    .empenhos.busca(criterio: "id = $in_idEmpenho", 
                    campos: "processoAdministrativo(contrato(contratacaoId, alteracaoContratual(sequencial, classificacaoTipoAditivo, descricaoTipoAditivo, tipoAlteracao, tipoAlteracaoApostilamento)))",
                    primeiro: true);  
    
    idContratacao = dadosEmpenhos.processoAdministrativo.contrato.contratacaoId;
    sequencialAditivo = dadosEmpenhos.processoAdministrativo.contrato.alteracaoContratual.sequencial;
    tipoAditivo = dadosEmpenhos.processoAdministrativo.contrato.alteracaoContratual.tipoAlteracao;     
    nomeFonte = (tipoAditivo == 'APOSTILAMENTO') ? "contratacoes.apostilamentos" : "contratacoes.aditivos";  
    dataAditivo =  Dados.contratos.v1."$nomeFonte".busca(criterio: "contratacao.id = $idContratacao and sequencial = $sequencialAditivo ", campos: "dataApostilamento", primeiro: true).dataApostilamento?:nulo;
    dataAditivo = dataAditivo.format("dd/MM/yyyy");
  } tratar {
    imprimir "Falha ao executar função 'getDataAditivo'. $excecao";
  }
  retornar dataAditivo;
}

/*
  Função para leitura de dados de contratação do empenho
*/
/* 
 * Descrição:
 *   Função para obter dados de contratação e proc. adm. a partir
 *   do id de um empenho
 *
 * Entradas:
 *  idEmpenho           Número
 *
 * Saídas:
 *   numeroSolFornec        Caracter
 *   fundamentoLegal        Caracter
 *   modalidadeLicitacao      Caracter
 *   numeroProcAdmFormatado     Caracter
 *   dataProcAdm          Caracter (dd/MM/yyyy)
 *   dataHomologProcAdm       Caracter (dd/MM/yyyy)
 *   sequencialContratacao      Caracter
 *   sequencialProcAdm        Caracter
 *   numeroContratFormatado     Caracter
 *   dataContrat          Caracter (dd/MM/yyyy)
 *   aditivoOrigemSolFornec     Caracter  
 *
 */
getDadosContratacaoEmpenho = { idEmpenho ->
  // *************** Instancia variáveis
  // ***************
  numeroSolFornec     = "";
  fundamentacaoLegal       = "";
  modalidadeLicitacao     = "";
  numeroProcAdmFormatado  = "";
  dataProcAdm         = "";
  dataHomologProcAdm    = "";
  sequencialProcAdm     = "";
  numeroContratFormatado  = "";
  sequencialContratacao     = "";
  dataContrat         = "";
  aditivoOrigemSolFornec  = "";
  
  encontrouIntegracao = false;
  
  // *************** Fonte Empenhos
  // ***************
  tentar{
    fonteEmpenho  = Dados.contabilidade.v1.empenhos;
    camposEmpenhos  = "processoAdministrativo.contrato(numeroContratacao, anoContratacao, alteracaoContratual.sequencial), numeroCadastro.numero, processoAdministrativo.contrato.numeroSolicitacaoFornecimento, entidade(id, nome), exercicio.ano, processoAdministrativo(numeroProcesso, anoProcesso, formaContratacao, numeroContratacao, numeroContratacaoConversao, modalidade, anoContratacao)";
    dadosEmpenho  = fonteEmpenho.busca(criterio: "id = $idEmpenho", campos: camposEmpenhos, primeiro: true);   
    se(dadosEmpenho){
      idEntidadeEmpenho = dadosEmpenho.entidade.id;
      aux_numeroEmpenho = dadosEmpenho.numeroCadastro.numero;
      exercicioEmpenho = dadosEmpenho.exercicio.ano;      
      numeroProcesso = dadosEmpenho.processoAdministrativo.numeroProcesso;
      anoProcesso = dadosEmpenho.processoAdministrativo.anoProcesso;
      numeroContratacao = dadosEmpenho.processoAdministrativo.contrato.numeroContratacao;
      anoContratacao = dadosEmpenho.processoAdministrativo.contrato.anoContratacao;  
      numeroSolFornec = dadosEmpenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento;
      anoSolFornec = dadosEmpenho.processoAdministrativo.contrato.anoSolicitacaoFornecimento;     
      modalidadeLicitacao = dadosEmpenho.processoAdministrativo.modalidade;
      aditivoOrigemSolFornec = dadosEmpenho.processoAdministrativo.contrato.alteracaoContratual.sequencial;
      se(aditivoOrigemSolFornec == 0){  aditivoOrigemSolFornec = ""; }
           
      numeroProcAdmFormatado = "$numeroProcesso/$anoProcesso";
      numeroContratFormatado = "$numeroContratacao/$anoContratacao";
      numeroSolFornecFormatado = "$numeroSolFornec/$anoSolFornec";
    }
  } tratar {
    imprimir "Problema ao realizar a busca de dados para o empenho de id $idEmpenho\nErro: [$excecao]";
  }
  
  // *************** Fonte Interações Contratos - Contabilidade
  // ***************
  numeroAnoAta = '';
  
  tentar {
    fonteInteracao = Dados.contratos.v1.interacoesContabilidade.desdobramentos;
    critInteracao = "numeroEmpenho = $aux_numeroEmpenho and despesa.parametroExercicio.exercicio = $exercicioEmpenho";
camposInteracao = "empenhoContabilidade(id, numeroEmpenho), entidade.id, interacaoContabilidade(contratacao(fundamentoLegal(id, ano, lei, artigo, inciso), origem)), interacaoContabilidade(contratacao(ataRegistroPreco(id, numeroAta, dataAta))), interacaoContabilidade.contratacao.processoAdministrativo.descricaoModalidade, interacaoContabilidade.solicitacaoFornecimento.aditivo.sequencial, interacaoContabilidade.solicitacaoFornecimento.aditivo.dataAditivo, interacaoContabilidade(contratacao(sequencial, numeroProcesso, anoProcesso, ano, numeroTermo, dataAssinatura, processoAdministrativo(id, dataProcesso, numeroSequencial), fundamentoLegal(id, ano, lei, artigo, inciso))), interacaoContabilidade(solicitacaoFornecimento(numero))";

    dadosInteracao = fonteInteracao.busca(criterio: critInteracao, campos: camposInteracao);
    percorrer(dadosInteracao){ dadosInteracao ->   
      se(dadosInteracao.entidade.id != idEntidadeEmpenho) { continuar(); }
      
      // Seta flag que informa se foi possível encontrar o vínculo do empenho com a integração
      encontrouIntegracao = true;
      
      // Origem Contratação
      origem = dadosInteracao.interacaoContabilidade.contratacao.origem;
      
      // Modalidade da licitação
      se(modalidadeLicitacao == ""){
      modalidadeLicitacao = (origem == "PROCESSO_ADMINISTRATIVO")
        ? dadosInteracao.interacaoContabilidade.contratacao.processoAdministrativo.descricaoModalidade
        : "Dispensa de licitação";  
      }

      // Número do processo administrativo
      se(numeroProcesso == 0 || anoProcesso == 0){      
        numeroProcesso = dadosInteracao.interacaoContabilidade.contratacao.numeroProcesso;
        anoProcesso = dadosInteracao.interacaoContabilidade.contratacao.anoProcesso;    
        numeroProcAdmFormatado  = numeroProcesso != 0
            ? "$numeroProcesso/$anoProcesso"
            : "";
        
      }
      
      // Sequencial do processo administradivo
      sequencialProcAdm = dadosInteracao.interacaoContabilidade.contratacao.processoAdministrativo.numeroSequencial;
      se(sequencialProcAdm = 0) { sequencialProcAdm = ""; }
      
      // Data do processo administrativo  
      dataProcAdm = dadosInteracao.interacaoContabilidade.contratacao.processoAdministrativo.dataProcesso.format("dd/MM/yyyy");
      se (dataProcAdm == "01/01/1800") { dataProcAdm = ""; }
      
      // Número da contratação
      se(numeroContratacao == 0 || anoContratacao == 0) {
        numeroContratacao = dadosInteracao.interacaoContabilidade.contratacao.numeroTermo;
        anoContratacao = dadosInteracao.interacaoContabilidade.contratacao.ano;
        numeroContratFormatado  = numeroContratacao != 0
            ? "$numeroContratacao/$anoContratacao"
            : "";
      }
      //Ata de Registro de Preço
   		numeroAta = dadosInteracao?.interacaoContabilidade?.contratacao?.ataRegistroPreco?.numeroAta?:nulo;
      	dataAta = dadosInteracao.interacaoContabilidade.contratacao.ataRegistroPreco.dataAta.formatar('yyyy').toString();    
      se(numeroAta){
      	numeroAnoAta = numeroAta +'/' +dataAta;
      }senao{
      	numeroAnoAta = '';
      }
     
      // Sequencial da contratação
      sequencialContratacao = dadosInteracao.interacaoContabilidade.contratacao.sequencial;
      se(sequencialContratacao == 0){ sequencialContratacao = ""; }
      
      // Data da contratação 
      dataContrat = dadosInteracao.interacaoContabilidade.contratacao.dataAssinatura.format("dd/MM/yyyy");  
      se (dataContrat == "01/01/1800") { dataContrat = ""; }  
      
      // Número da solicitação de fornecimento
      se(numeroSolFornec == 0){
        numeroSolFornec = dadosInteracao.interacaoContabilidade.solicitacaoFornecimento.numero;
        se(numeroSolFornec == 0) { numeroSolFornec = ""; }
      }
      
      // Número do aditivo da solicitação de fornecimento
      se(aditivoOrigemSolFornec == "" || aditivoOrigemSolFornec == 0 || aditivoOrigemSolFornec == "0"){
        aditivoOrigemSolFornec = dadosInteracao.interacaoContabilidade.solicitacaoFornecimento.aditivo.sequencial;
      }
      se(aditivoOrigemSolFornec == 0){  aditivoOrigemSolFornec = ""; }
      
      // Dados fundamentação legal da contratação (se houver)
      oFundLegal = dadosInteracao.interacaoContabilidade.contratacao.fundamentoLegal;
      anoLei = ("   " + oFundLegal.ano).direita(2);
      fundamentacaoLegal = oFundLegal.id != 0
          ? "$oFundLegal.lei/$anoLei Art.$oFundLegal.artigo $oFundLegal.inciso"
          : "";
    }
  } tratar {
    imprimir "Problema ao realizar busca na fonte de interações para o empenho de ID $idEmpenho\nErro: [$excecao]";    
  }
  
  // *************** Fonte Contratações
  // ***************   
  se(!encontrouIntegracao){
    tentar {
      fonteContratacoes = Dados.contratos.v1.contratacoes;
      critContratacoes = "numeroTermo = $numeroContratacao and ano = $anoContratacao and entidade.id = $idEntidadeEmpenho";
      camposContratacoes = "sequencial, dataAssinatura";
      dadosContratacoes = fonteContratacoes.busca(criterio: critContratacoes, campos: camposContratacoes, primeiro: true)?:nulo;        
      se(dadosContratacoes){
        sequencialContratacao = dadosContratacoes.sequencial;
        dataContrat = dadosContratacoes.dataAssinatura.format("dd/MM/yyyy")
      }   
    } tratar {
       imprimir "Problema ao realizar busca na fonte de contratações para o empenho de ID $idEmpenho\nErro: [$excecao]";      
    }
  }  
  
  // *************** Fonte aditivos contratações
  // ***************
  se(aditivoOrigemSolFornec != "" && aditivoOrigemSolFornec != 0){
    tentar {
      fonteAditivosContratacoes = Dados.contratos.v1.contratacoes.aditivos;
      critAditivosContratacoes = "contratacao.numeroTermo = $numeroContratacao and contratacao.ano = $anoContratacao and entidade.id = $idEntidadeEmpenho and sequencial = $aditivoOrigemSolFornec";
      camposAditivosContratacoes = "dataAditivo";
      dadosAditivosContratacoes = fonteAditivosContratacoes.busca(criterio: critAditivosContratacoes, campos: camposAditivosContratacoes, primeiro: true)?:nulo;        
      se(dadosAditivosContratacoes){
        dataContrat = dadosAditivosContratacoes.dataAditivo.format("dd/MM/yyyy")
      }   
    } tratar {
       imprimir "Problema ao realizar busca na fonte de aditivos contratações para o empenho de ID $idEmpenho\nErro: [$excecao]";      
    }    
  }

  // *************** Fonte Atos Finais de processos administrativos
  // ***************    
  tentar {
    fonteAtosFinais = Dados.compras.v1.processosAdministrativos.atosFinais;
    critAtosFinais = "processoAdministrativo.numeroProcesso = $numeroProcesso and processoAdministrativo.parametroExercicio.exercicio = $anoProcesso and entidade.id = $idEntidadeEmpenho";
    camposAtosFinais = "dhAto, tipoAto, processoAdministrativo.formaContratacao.fundamentacaoLegal.ano, processoAdministrativo.formaContratacao.fundamentacaoLegal.lei, processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo, processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso, processoAdministrativo.formaContratacao.fundamentacaoLegal.id, processoAdministrativo(numeroProtocolo, dataProcesso)";
    dadosAtosFinais = fonteAtosFinais.busca(criterio: critAtosFinais, campos: camposAtosFinais, primeiro: true)?:nulo;  
 
    se(dadosAtosFinais) {
      // Data homologação processo administrativo
      dataHomologProcAdm = dadosAtosFinais.dhAto.format("dd/MM/yyyy");
      se(dataHomologProcAdm == "01/01/2019") { dataHomologProcAdm = ""; }
      
      // Dados fundamentação legal processo
      oFundLegal = dadosAtosFinais.processoAdministrativo.formaContratacao.fundamentacaoLegal;
      anoLei = ("   " + oFundLegal.ano).direita(2);
      fundamentacaoLegal = oFundLegal.id != 0
          ? "$oFundLegal.lei/$anoLei Art.$oFundLegal.artigo $oFundLegal.inciso"
          : "";
      
      // Caso os dados não tenham sido obtidos, procura novamente na fonte atual
      se(dataProcAdm == "" || sequencialProcAdm == ""){
        dataProcAdm = dadosAtosFinais.processoAdministrativo.dataProcesso.format("dd/MM/yyyy");
        sequencialProcAdm = dadosAtosFinais.processoAdministrativo.numeroProtocolo;
      }      
    }
  } tratar {
    imprimir "Problema ao realizar busca na fonte de atos finais proc. adm para o empenho de ID $idEmpenho\nErro: [$excecao]";       
  }
  
  // Tratamentos de valores finais de variáveis
  se(numeroProcAdmFormatado == "999999/9999" || numeroProcAdmFormatado == "0/0") {
    numeroProcAdmFormatado = "";
  }
  
  se(numeroContratFormatado == "999999/9999" || numeroContratFormatado == "0/0") {
    numeroContratFormatado = "";
  }
   
  // *************** Finaliza a função retornando os dados gerados
  // ***************
  objRetorno = [
    numeroSolFornec: numeroSolFornec,
    fundamentoLegal: fundamentacaoLegal,
    modalidadeLicitacao: modalidadeLicitacao,
    numeroProcAdmFormatado: numeroProcAdmFormatado,
    sequencialProcAdm: sequencialProcAdm,
    dataProcAdm: dataProcAdm,
    dataHomologProcAdm: dataHomologProcAdm,
    sequencialContratacao: sequencialContratacao,
    numeroContratFormatado: numeroContratFormatado,
    dataContrat: dataContrat,
    aditivoOrigemSolFornec: aditivoOrigemSolFornec
  ];  
  // Fim da função "getDadosContratacaoEmpenho"
  retornar objRetorno;
}

/* 
 * Descrição:
 *   Função para obter dados da dotação da despesa 
 * de um empenho a partir de seu id
 *
 * Entradas:
 *  idEmpenho                 Número
 *
 * Saídas:
 *   valorDotacaoInicial        Número
 *   valorTotalSuplementacoes   Número
 *   valorTotalReducoes       Número
 *   valorDotacaoAtualizada     Número
 *
 */
getDadosValorDotacaoEmpenho = { idEmpenho -> 
  valorDotacaoInicial       = 0.0;
  valorTotalSuplementacoes    = 0.0;
  valorTotalReducoes      = 0.0;
  valorDotacaoAtualizada    = 0.0;
  
  // *************** Fonte Empenhos (Dados Iniciais)
  // ***************
  tentar{
    fonteEmpenho  = Dados.contabilidade.v1.empenhos;
    camposEmpenhos  = "recursoVinculo.recurso.id, data, despesa(id, numero), numeroCadastro.numero, processoAdministrativo.contrato.numeroSolicitacaoFornecimento, entidade(id, nome), exercicio.ano, processoAdministrativo(numeroProcesso, anoProcesso, formaContratacao, numeroContratacao, numeroContratacaoConversao, modalidade, anoContratacao)";
    dadosEmpenho  = fonteEmpenho.busca(criterio: "id = $idEmpenho", campos: camposEmpenhos, primeiro: true);   
    se(dadosEmpenho){
      idEntidadeEmpenho = dadosEmpenho.entidade.id;
      numeroEmpenho = dadosEmpenho.numeroCadastro.numero;
      exercicioEmpenho  = dadosEmpenho.exercicio.ano; 
      idDespesa = dadosEmpenho.despesa.id;
      numeroDespesa = dadosEmpenho.despesa.numero;
      idRecurso = dadosEmpenho.recursoVinculo.recurso.id;
      dataEmpenhoSemFormatar = dadosEmpenho.data;
      dataEmpenho = dadosEmpenho.data.format("yyyy-MM-dd");
      dataRegistro = dadosEmpenho.data;

    }
  } tratar {
    imprimir "Problema ao realizar a busca de dados para o empenho de id $idEmpenho\nErro: [$excecao]";
  }
  
  // *************** Fonte Recursos Despesas (Saldo Inicial)
  // ***************
  tentar {  
    fonteRecursosDespesas = Dados.contabilidade.v1.loa.recursosDespesas;
    criterioRecursosDespesas = "despesa.id = $idDespesa and detalhe.recurso.id = $idRecurso";
    camposRecursosDespesas = "detalhe.valor";
    dadosRecursosDespesas = fonteRecursosDespesas.busca(criterio: criterioRecursosDespesas, campos: camposRecursosDespesas, primeiro: true)?:nulo;
    
    se(dadosRecursosDespesas) {
      valorDotacaoInicial = dadosRecursosDespesas.detalhe.valor;
    }
  } tratar {
    imprimir "Problema ao realizar a busca de dados de saldo inicial para a despesa do empenho de id $idEmpenho\nErro: [$excecao]";    
  }
  
  // *************** Fonte Creditos Orçamentários (Suplementações)
  // ***************
  tentar {  
    fonteCreditosOrcamentarios = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
    filtroCreditosOrcamentarios = "creditoOrcamentario.despesa.id = $idDespesa and recursoVinculo.recurso.id = $idRecurso";
    camposCreditosOrcamentarios = "creditoOrcamentario.valor, creditoOrcamentario.dataSancao";
    dadosCreditosOrcamentarios = fonteCreditosOrcamentarios.busca(criterio: filtroCreditosOrcamentarios, campos: camposCreditosOrcamentarios);
    
    percorrer(dadosCreditosOrcamentarios){ c ->
      se(c.creditoOrcamentario.dataSancao > dataEmpenhoSemFormatar) {
        continuar();
      }
      valorTotalSuplementacoes += c.creditoOrcamentario.valor;      
    }
  } tratar {
    imprimir "Problema ao realizar a busca de dados de suplementações para a despesa do empenho de id $idEmpenho\nErro: [$excecao]";    
  }
  
  // *************** Fonte Recursos de Origens de Creditos Orçamentários (Reduções)
  // ***************
  tentar {
    fonteOrigensCreditosOrcamentarios = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;  
    criteriosOrigensCO = "origemCreditoOrcamentarioVinculo.despesa.id = $idDespesa and recursoVinculo.recurso.id = $idRecurso";
    camposOrigensCO = "origemCreditoOrcamentarioVinculo.valor, origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao";
    dadosOrigensCO = fonteOrigensCreditosOrcamentarios.busca(criterio: criteriosOrigensCO, campos: camposOrigensCO)?:nulo;    
    percorrer(dadosOrigensCO){ o ->
      se(o.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao > dataEmpenhoSemFormatar) {
        continuar();
      }      
      valorTotalReducoes += o.origemCreditoOrcamentarioVinculo.valor;
    }  
  } tratar {
    imprimir "Problema ao realizar a busca de dados de origens de créditos para a despesa do empenho de id $idEmpenho\nErro: [$excecao]";    
  }

  // *************** Organiza os dados de saída
  // ***************
  valorDotacaoAtualizada = valorDotacaoInicial + valorTotalSuplementacoes - valorTotalReducoes;

  objSaida = [
    valorDotacaoInicial: valorDotacaoInicial,
    valorTotalSuplementacoes: valorTotalSuplementacoes,
    valorTotalReducoes: valorTotalReducoes,
    valorDotacaoAtualizada: valorDotacaoAtualizada 
  ];  
   
  retornar objSaida; 
}


/*
CRIANDO A CHAMADA DE LIQUIDACOES
*/
se(ehValido){
  fonteEmpenhos = Dados.contabilidade.v1.empenhos  
  camposEmpenhos  = "entidade.id,entidade.nome,exercicio.ano,";
  camposEmpenhos += "exercicio.ano,";
  camposEmpenhos += "id,valor,data,tipo,identificador,especificacao,numero, ";
  camposEmpenhos += "numeroCadastro.numero,"
  camposEmpenhos += "natureza(numero,descricao),";
  camposEmpenhos += "despesa.id,"
  camposEmpenhos += "despesa.numero,"  
  camposEmpenhos += "despesa.programa(numero,descricao),"
  camposEmpenhos += "despesa.acao(numero,descricao),"
  camposEmpenhos += "despesa.organograma(numero,descricao),";
  camposEmpenhos += "despesa.organograma.organogramaPai(numero,descricao),"
  camposEmpenhos += "despesa.funcao(numero,descricao),"
  camposEmpenhos += "despesa.subfuncao(numero,descricao),";
  camposEmpenhos += "recursoVinculo.recurso(numero,descricao,tipo),";
  camposEmpenhos += "credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "credor.credorJuridica.pessoaJuridica.cnpj,";
  camposEmpenhos += "precatorio.credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "precatorio.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "precatorio.credor.credorJuridica.pessoaJuridica.cnpj,";
  camposEmpenhos += "divida.credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "divida.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "divida.credor.credorJuridica.pessoaJuridica.cnpj,"
  camposEmpenhos += "diaria.credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "diaria.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "diaria.credor.credorJuridica.pessoaJuridica.cnpj,";
  camposEmpenhos += "processoAdministrativo(id,processoId,numeroProcesso,anoProcesso,formaContratacao,numeroContratacao,numeroChamadaPublicaContratacao,anoContratacao,tipoContratacao,modalidade),";
  camposEmpenhos += "processoAdministrativo.contrato(id,numeroContratacao,anoContratacao),";
  camposEmpenhos += "contrato(id,contratacaoId,numeroContratacao,anoContratacao,codigoObra,descricaoObra,idTipoObjeto,tipoObjeto,descricaoTipoObjeto),";
  camposEmpenhos += "contaBancariaCredor.conta.banco.numeroBanco,";
  camposEmpenhos += "contaBancariaCredor.conta.agencia.numeroAgencia,";
  camposEmpenhos += "contaBancariaCredor.conta.banco.nome,";
  camposEmpenhos += "contaBancariaCredor.conta.agencia.digitoAgencia,";
  camposEmpenhos += "contaBancariaCredor.conta.numero,";
  camposEmpenhos += "contaBancariaCredor.conta.digito,";
  camposEmpenhos += "contaBancariaCredor.conta.tipo,";
  camposEmpenhos += "processoAdministrativo.entidade.id,despesa.loa.exercicio.ano";

  se(Integer.valueOf(listaIdsEmpenhos[0]) == 0){
    criterioEmpenhos = "$numerosEmpenhos and exercicio.ano = $exercicio and entidade.id in($entidade)";
  }senao{
    criterioEmpenhos = "id in ($listaIdsEmpenhos)";
  }

  listaIdsEmpenhosAux = [] ;
  listaIdsDespesasAux = [] ;
  exercicioAux = "";
  entidadeAux = "";
  aux_orgao_unidade = "";

  fonteEmpenhos = fonteEmpenhos.busca(campos: camposEmpenhos,
                      criterio: criterioEmpenhos);
  // pegando todos os ids de liquidações com base nos numeros informados no parâmetros numero da liquidação
  percorrer(fonteEmpenhos){   
    listaIdsEmpenhosAux   << item.id;
    listaIdsDespesasAux << item.despesa.id
    exercicioAux = item.exercicio.ano
    entidadeAux = item.entidade.id;
    aux_orgao_unidade = Caracteres.esquerda(item.despesa.organograma.numero, 2);
            
    //capturando valores referente aos subempenhos do empenho referente 
    percorrer(Dados.contabilidade.v1.subempenhos.busca(campos:"id,valor,data,especificacao,numero",criterio:"empenho.id="+item.id)){subemp->
    se(subemp.numero == par_nrosubempenho){
          aux_valor_subempenho = subemp.valor;
            aux_especificacao_subempenho = subemp.especificacao;
        }
      aux_valor_subempenhos_anteriores += subemp.valor;
      
      percorrer(Dados.contabilidade.v1.subempenhos.anulacoes.busca(campos:"id,anulacao.valor,anulacao.motivo",criterio:"subempenho.id="+subemp.id)){anusubemp->
        aux_valor_subempenho_anulado += anusubemp.anulacao.valor;      
      }   
    }
  }

  listaIdsEmpenhosAux = listaIdsEmpenhosAux.unique();
  listaIdsDespesasAux = listaIdsDespesasAux.unique(); 
  listaIdsEmpenhosAux = listaIdsEmpenhosAux.join(",");
  listaIdsDespesasAux = listaIdsDespesasAux.join(",");

  /*
    CAMPOS PARA O RELATÓRIO
  */
  // CAMPOS AUXILIARES 
  idCredor = "";

  // PRIMEIRO BLOCO DE INFORMAÇÕES
  tipoEmpenho = "";
  numeroOrgao = "";
  descricaoOrgao   = "";
  numeroUnidade    = "";
  descricaoUnidade = "";
  numeroFuncional  = "";
  descricaoFuncional = "";
  numeroProjAtiv     = "";
  descricaoProjAtiv  = "";
  numeroNaturezaDespesa    = "";
  descricaoNaturezaDespesa = "";
  numeroRecurso    = "";
  descricaoRecurso = "";

  // SEGUNDO BLOCO DE INFORMAÇÕES
  numeroEmpenho = "";
  valorEmpenho  = 0.0;
  valorAnulacaoEmpenho = 0.0;
  totalA = 0.0;

  numeroEmpenho = "";
  dataEmpenho   = "";
  valorEmpenho  = 0.0;
  valorAnulacaoEmpenho    = 0.0;
  valorEmpenhosAnteriores = 0.0;
  totalB = 0.0;

  totalAB = 0.0;

  // TERCEIRO BLOCO DE INFORMAÇÕES
  nomeCredor     = "";
  enderecoCredor = "";
  cpfCnpjCredor  = "";
  cidadeCredor   = "";
  ufCredor       = "";
  inscricaoEstadualCredor = "";
  banco     = "";
  agencia   = "";
  conta     = "";
  tipoConta = "";

  telefone  = "";

  // QUARTO BLOCO DE INFORMAÇÕES
  especificacaoEmpenho = "";
  fonteRecursoEmpenho     = "";
  valorGeral  = "";

  // QUINTO BLOCO DE INFORMAÇÕES
  fundamentoLegal     = "";
  modalidadeLicitacao = "";
  contrato          = "";
  numeroContrato    = "";
  numeroAnoContrato = "";
  totalAnulacao = 0.0;
  mapaAnulacaoEmpenho    = [:];

  aux_fundamentacao_legal = "";
  
  dataHomologProcessoAdm = nulo; 

  /*
  BUSCANDO DADOS DAS ANULAÇÕES
  */
  // ANULAÇÃO DE EMPENHO
  fonteAnulacaoEmpenho    = Dados.contabilidade.v1.anulacoes.empenhos;
  camposAnulacaoEmpenho   = "anulacao.valor,empenho.id,anulacao.motivo";
  criterioAnulacaoEmpenho = "empenho.id in ($listaIdsEmpenhosAux)"
  fonteAnulacaoEmpenho = fonteAnulacaoEmpenho.busca(campos:camposAnulacaoEmpenho,criterio:criterioAnulacaoEmpenho);
  // percorrendo a fonte de anulações
  percorrer(fonteAnulacaoEmpenho){ anulaEmpenhos -> 
    chave = [id: ""+anulaEmpenhos.empenho.id];

  //  imprimir "chave anulaEmpenhos: $chave"
  //  imprimir "valor anulaEmpenhos: $anulaEmpenhos.anulacao.valor"
    
    aux_motivo_anulacao = anulaEmpenhos.anulacao.motivo;

    se(mapaAnulacaoEmpenho[chave]){
      mapaAnulacaoEmpenho[chave] << [
        totalAnulacao : mapaAnulacaoEmpenho[chave].totalAnulacao + Numeros.arredonda(anulaEmpenhos.anulacao.valor,2)
      ]
    }senao{
      mapaAnulacaoEmpenho[chave] = [
        totalAnulacao : anulaEmpenhos.anulacao.valor
      ]
    }
  }

  // pegando os parametros orçamentários do exercicio
  configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);

  // pegando os ids das configurações do exercicio retornada pelo componente anterior
  idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
  idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

  // pegando as formatações das mascaras de configurações do sistema
  marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
  marcaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
  marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
  
  // DADOS DA SUPLEMENTAÇÃO 

  criterioDotacao = "despesa.id in ($listaIdsDespesasAux) and tipoRegistro = 'ORCAMENTO' ";
  camposDotacao = "valorPrevisto,valorAlteracao,despesa.id";
  fonteDotacao = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
  fonteDotacao = fonteDotacao.busca(campos:camposDotacao , criterio:criterioDotacao);
  mapaDotacao = [:]

  percorrer(fonteDotacao){ dotacao -> 
    chave = [id: ""+dotacao.despesa.id];
    se(mapaDotacao[chave]){
      mapaDotacao[chave] << [
        valorDotacao : mapaDotacao[chave].valorDotacao + dotacao.valorPrevisto,
        valorAtualizado : mapaDotacao[chave].valorDotacao + (dotacao.valorPrevisto + dotacao.valorAlteracao)
      ]
    }senao{
      mapaDotacao[chave] = [
        valorDotacao :  dotacao.valorPrevisto,
        valorAtualizado : (dotacao.valorPrevisto + dotacao.valorAlteracao)
      ] 
    }
  }

  // DADOS DO PAGAMENTO
  mapaPagamentos = [:]
  fontePagamento = Dados.contabilidade.v1.pagamentosEmpenhos
  camposPagamento ="numeroCadastro.numero,empenho.id,valorTotalPagamento,valorTotalRetencao,"
  camposPagamento +="baixa.contaBancariaCredor.id.contaId,baixa.contaBancariaCredor.conta(numero,digito),baixa.contaBancariaCredor.conta.banco(numeroBanco,nome),"
  camposPagamento +="baixa.contaBancariaEntidade.id,baixa.contaBancariaEntidade.conta(numero,digito),baixa.contaBancariaEntidade.conta.banco(numeroBanco,nome)"

  criterioPagamento = "empenho.id in ($listaIdsEmpenhosAux)";

  fontePagamento = fontePagamento.busca(campos: camposPagamento,criterio: criterioPagamento)

  percorrer(fontePagamento){ p -> 

    listaAux = [];
    
    numeroPagamento = p.numeroCadastro.numero;
    valorPago = p.valorTotalPagamento;
    valorRetido = p.valorTotalRetencao;
    valorLiquidoPago = (p.valorTotalPagamento  - p.valorTotalRetencao);
    contaBanco = "";
    
    se(p.baixa.contaBancariaCredor.id.contaId != 0){
      contaBanco =  p.baixa.contaBancariaCredor.conta.banco.numeroBanco;
      contaBanco +=  " - " + p.baixa.contaBancariaCredor.conta.banco.nome;
      contaBanco +=  " / " + p.baixa.contaBancariaCredor.conta.numero;
      contaBanco +=  " - " + p.baixa.contaBancariaCredor.conta.digito;
    }senao{
      contaBanco =  p.baixa.contaBancariaEntidade.conta.banco.numeroBanco;
      contaBanco +=  " - " + p.baixa.contaBancariaEntidade.conta.banco.nome;
      contaBanco +=  " / " + p.baixa.contaBancariaEntidade.conta.numero;
      contaBanco +=  " - " + p.baixa.contaBancariaEntidade.conta.digito;
    }
    
    chave = [ id : ""+p.empenho.id];
    se(mapaPagamentos[chave]){
      listaAux = mapaPagamentos[chave].listaDadosPagamentos;
      listaAux << [ 
        numeroPagamento : numeroPagamento,
        contaBanco : contaBanco,
        valorPago : valorPago, 
        valorRetido : valorRetido, 
        valorLiquidoPago : valorLiquidoPago
      ];
      mapaPagamentos[chave] = [
        listaDadosPagamentos : listaAux,
        valorTotalPago : mapaPagamentos[chave].valorTotalPago + valorLiquidoPago
      ]
    }senao{
      listaAux << [ 
        numeroPagamento : numeroPagamento,
        contaBanco : contaBanco,
        valorPago : valorPago, 
        valorRetido : valorRetido, 
        valorLiquidoPago : valorLiquidoPago
      ];
      mapaPagamentos[chave] = [
        listaDadosPagamentos : listaAux,
        valorTotalPago : valorLiquidoPago
      ] 
    }
  }
  
  // DADOS DAS RETENÇÕES
  aux_composicao_retencoes = [];
  fonteRetencoes = Dados.contabilidade.v1.retencoes.liquidacoes
  camposRetencoes = "retencaoVinculo.valor,liquidacao.empenho.id,retencaoVinculo.retencaoExercicio.retencao.descricao,retencaoVinculo.retencaoExercicio.retencao.tipo";
  criterioRetencoes = "liquidacao.empenho.id in ($listaIdsEmpenhosAux)";
  fonteRetencoes = fonteRetencoes.busca(campos: camposRetencoes, criterio: criterioRetencoes);
  mapaRetencoes = [:]
  percorrer(fonteRetencoes){ retencoes -> 
    
    se(retencoes.retencaoVinculo.retencaoExercicio.retencao.$tipo.valor == "EXTRAORCAMENTARIA"){
      aux_valor_retencao_extraorcamentario += retencoes.retencaoVinculo.valor;
    }
    
    se(retencoes.retencaoVinculo.retencaoExercicio.retencao.$tipo.valor == "ORCAMENTARIA"){
      aux_valor_retencao_orcamentaria += retencoes.retencaoVinculo.valor;
    }
    
    aux_objeto = [
      tipo:      retencoes.retencaoVinculo.retencaoExercicio.retencao.$tipo.valor,
        descricao: retencoes.retencaoVinculo.retencaoExercicio.retencao.descricao,
        valor:     retencoes.retencaoVinculo.valor
    ]
    
    aux_composicao_retencoes << aux_objeto;
    
    chave = [id : ""+retencoes.liquidacao.empenho.id];
    se(mapaRetencoes[chave]){
      mapaRetencoes[chave] << [
        valorTotalRetencoes : mapaRetencoes[chave].valorTotalRetencoes + retencoes.retencaoVinculo.valor
      ];  
    }senao{
      mapaRetencoes[chave] = [
        valorTotalRetencoes : retencoes.retencaoVinculo.valor
      ];  
    }
  } 
  
  // DADOS DO EMPENHO           
  percorrer(fonteEmpenhos){ empenhos -> 
    
    criterioRegex = ['EMP', 'NOTA DE EMP', 'NOTA']
    listaAssinaturas = []     
    listaAssinaturas = utilitarios.getAssinatura(p_assinatura,
                                                 ehAmbienteSistema, 
                                                 ordemAcertividadeAssinatura,
                                                 criterioRegex)     
    
    // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
    idCredor = "";
    se(empenhos.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
      idCredor   = empenhos.credor.id;
      nomeCredor = empenhos.credor.nome;
      se(empenhos.credor.tipo == "FISICA"){ cpfCnpjCredor = empenhos.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = empenhos.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}
    }senao{
      se(empenhos.identificador in ["DIARIA"]){
        idCredor   = empenhos.diaria.credor.id;
        nomeCredor = empenhos.diaria.credor.nome;
        se(empenhos.diaria.credor.tipo == "FISICA"){ cpfCnpjCredor = empenhos.diaria.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = empenhos.diaria.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}   
      }senao{
        se(empenhos.identificador in ["PRECATORIO"]){
          idCredor   = empenhos.precatorio.credor.id;
          nomeCredor = empenhos.precatorio.credor.nome;
          se(empenhos.precatorio.credor.tipo == "FISICA"){ cpfCnpjCredor = empenhos.precatorio.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = empenhos.precatorio.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}   
        }senao{
          se(empenhos.identificador in ["DIVIDA"]){
            idCredor   = empenhos.divida.credor.id;
            nomeCredor = empenhos.divida.credor.nome;
            se(empenhos.divida.credor.tipo == "FISICA"){ cpfCnpjCredor = empenhos.divida.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);}senao{ cpfCnpjCredor = empenhos.divida.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}          
          }
        }
      }
    }

    // PRIMEIRO BLOCO DE INFORMAÇÕES
    tipoEmpenho = empenhos.tipo;
    numeroOrgao = utilitarios.formatarCampo(marcaraOrganograma,empenhos.despesa.organograma.organogramaPai.numero);
    descricaoOrgao = empenhos.despesa.organograma.organogramaPai.descricao.maiusculo;
    numeroUnidade  = utilitarios.formatarCampo(marcaraOrganograma,empenhos.despesa.organograma.numero);
    descricaoUnidade = empenhos.despesa.organograma.descricao.maiusculo;
    numeroFuncional  =  empenhos.despesa.funcao.numero + "."  + empenhos.despesa.subfuncao.numero + "." + empenhos.despesa.programa.numero;
    descricaoFuncional = empenhos.despesa.programa.descricao;
    numeroProjAtiv     = empenhos.despesa.acao.numero;
    descricaoProjAtiv  = empenhos.despesa.acao.descricao.maiusculo;
    numeroNaturezaDespesa    = utilitarios.formatarCampo(marcaraNaturezaDespesa,empenhos.natureza.numero);
    descricaoNaturezaDespesa = empenhos.natureza.descricao.maiusculo;
    numeroDespesa = empenhos.despesa.numero?:"";
    numeroRecurso    = utilitarios.formatarCampo(marcaraRecurso,empenhos.recursoVinculo.recurso.numero);
    descricaoRecurso = empenhos.recursoVinculo.recurso.descricao.maiusculo;
    valorDotacao = 0.0; 
    valorDotacaoAtualizada = 0.0;
    numeroContratacaoEmp = empenhos.processoAdministrativo.numeroContratacao;
    anoContratacaoEmp = empenhos.processoAdministrativo.anoContratacao;  
    aux_numeroEmpenhos = "$empenhos.numeroCadastro.numero/$empenhos.exercicio.ano";
    aux_dataEmpenho   = empenhos.data.formatar("dd/MM/yyyy");
    
    // SEGUNDO BLOCO DE INFORMAÇÕES
    numeroEmpenho = (empenhos.numeroCadastro.numero + "/" + empenhos.exercicio.ano);
    valorEmpenho  = Numeros.arredonda(empenhos.valor,2);
    chave = [id: ""+empenhos.id]
    se(mapaAnulacaoEmpenho[chave]){
      valorAnulacaoEmpenho = mapaAnulacaoEmpenho[chave].totalAnulacao;  // acha os valores das anluações de empenho do mapa 
    }senao{
      valorAnulacaoEmpenho = 0.0;
    }

    //FLAG  

    se(empenhos.identificador == "PROCESSO") {
     dadosContratEmpenho = getDadosContratacaoEmpenho(empenhos.id);

       se(empenhos.identificador == "PROCESSO" && dadosContratEmpenho.numeroSolFornec == ""){
         tentar {
          utilRds.atualizarInteracaoContabil(empenhos.id);
          dadosContratEmpenho = getDadosContratacaoEmpenho(empenhos.id);
         } tratar {
           imprimir "Erro ao executar função 'atualizarInteracaoContabil'. [$excecao];"
         }
       }     
       aux_modalidadeLicitacao =  dadosContratEmpenho.modalidadeLicitacao;
       numeroProcessoAdm = dadosContratEmpenho.numeroProcAdmFormatado;
       numeroAnoContrato = dadosContratEmpenho.numeroContratFormatado;
       fundamentoLegal = dadosContratEmpenho.fundamentoLegal;
        se(aux_modalidadeLicitacao == ""){
          fundamentoLegal = "";
        }
       aux_numero_solicitacao_fornecimento = dadosContratEmpenho.numeroSolFornec;
       numeroSF = aux_numero_solicitacao_fornecimento;  
       
       se(dadosContratEmpenho.numeroProcAdmFormatado != ""){
          aux_data_processo_administrativo = dadosContratEmpenho.dataProcAdm;
          dataHomologProcessoAdm = dadosContratEmpenho.dataHomologProcAdm; 
          seqLicitacao = dadosContratEmpenho.sequencialProcAdm;
       } senao {
          aux_data_processo_administrativo = "";
          dataHomologProcessoAdm  = ""; 
          seqLicitacao = "";
       }   
        
       se(dadosContratEmpenho.numeroContratFormatado != ""){
         
         aux_data_contratacao = getDataAditivo(empenhos.id);
         
         se(aux_data_contratacao == ""){
           aux_data_contratacao = dadosContratEmpenho.dataContrat;
         }
         
          
          numAditivoSolFornec = dadosContratEmpenho.aditivoOrigemSolFornec;
          seqContratacao = dadosContratEmpenho.sequencialContrat;
         se(!seqContratacao){
           seqContratacao = "";
         }
       } senao {
          aux_data_contratacao = "";  
          numAditivoSolFornec = "";
          seqContratacao = "";
       }
    } senao {
      numeroSF = 0;
      aux_modalidadeLicitacao = "";
      fundamentoLegal = "";
      aux_data_processo_administrativo = "";
      dataHomologProcessoAdm  = ""; 
      seqLicitacao = "";
      aux_data_processo_administrativo = "";
      dataHomologProcessoAdm  = ""; 
      seqLicitacao = "";
      aux_data_contratacao = "";  
      numAditivoSolFornec = "";
      seqContratacao = "";
    }


    valorEmpenhosAnteriores = 0.0;
    // pegando os valores dos empenhos anteriores
    dataEmpAux = empenhos.data.formatar('yyyy-MM-dd');
    fonteMovEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho
    camposMovEmpenho = "empenho(id,data),empenho.despesa.id,valorEmpenhadoBruto,valorEmpenhadoAnulado"
    criterioMovEmpenho = "tipoRegistro = 'EMPENHO' and despesa.id = $empenhos.despesa.id and empenho.numero < $empenhos.numeroCadastro.numero and recurso.numero = '$empenhos.recursoVinculo.recurso.numero'"
    fonteMovEmpenho = fonteMovEmpenho.busca(campos: camposMovEmpenho, criterio: criterioMovEmpenho)
    // percorrendo para pegar os valores dos empenhos anteriores.
    percorrer(fonteMovEmpenho){ mov -> 
     valorEmpenhosAnteriores = valorEmpenhosAnteriores + (mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado)  ;
    }
    // fim dos valores dos empenhos anteriores 

    valorEmpenhos = Numeros.arredonda(empenhos.valor,2);
    chave = [id: ""+empenhos.despesa.id];
    // valor da dotacao
    se(mapaDotacao[chave]){
      valorDotacao = mapaDotacao[chave].valorDotacao;
      valorDotacaoAtualizada = mapaDotacao[chave].valorAtualizado;
    }
    
    dadosDotacao = getDadosValorDotacaoEmpenho(empenhos.id);
    valorDotacao = dadosDotacao.valorDotacaoInicial;
    valorDotacaoAtualizada = dadosDotacao.valorDotacaoAtualizada;
    
    totalA  = valorDotacaoAtualizada;
    totalB  = ((valorEmpenhosAnteriores + valorEmpenhos) - valorAnulacaoEmpenho);
    totalAB = (totalA - totalB);
    totalGeralEmpenho = 0.0;
    totalGeralEmpenho = (valorEmpenhos - valorAnulacaoEmpenho);
    
    // TERCEIRO BLOCO DE INFORMAÇÕES - ENDERECO DO CREDOR
    
    //reseta as informações, para não dar problema quando o credor não conter endereço
 	enderecoCredor = "";
    cidadeCredor   = "";
    ufCredor       = "";
    se((idCredor+"").tamanho > 0){
      fonteEndereco    = Dados.contabilidade.v1.enderecos;
      camposEndereco   = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf)"
      criterioEndereco = "credor.id = $idCredor"
      //imprimir camposEndereco;
      //imprimir criterioEndereco;

      fonteEndereco = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco);
      percorrer(fonteEndereco){ enderecos ->        
        se(enderecos.logradouro.nome != ""){
          enderecoCredor = (enderecos.logradouro.nome + " - " + enderecos.numero);
        }senao{
          enderecoCredor == "";
        }
        
        cidadeCredor   = enderecos.municipio.nome;
        ufCredor       = enderecos.municipio.estado.uf;
        //enderecos.logradouro.cep;
        //enderecos.municipio.estado.nome;
        parar();
      } 

      fonteContaCredor    = Dados.contabilidade.v1.contasBancariasCredores;
      camposContaCredor   = "padrao,conta(numero,digito,tipo),conta.banco(numeroBanco,nome),conta.agencia(numeroAgencia,digitoAgencia,nome)"
      criterioContaCredor = "credor.id = $idCredor and padrao = true"
      //imprimir camposContaCredor;
      //imprimir criterioContaCredor;

    //verifica se o tipo do empenho for credor e caso sim pega a conta que esta selecionada na tela caso contrario pega a conta principal do credor      
      se(empenhos.identificador == "CREDOR" || empenhos.contaBancariaCredor != "" || empenhos.contaBancariaCredor != null){
        aux_agencia_nome = "";
        se(empenhos.contaBancariaCredor.conta.agencia.nome != ""){
          aux_agencia_nome = " - " + empenhos.contaBancariaCredor.conta.agencia.nome;
        }
        
        banco = (empenhos.contaBancariaCredor.conta.banco.numeroBanco + " - " + empenhos.contaBancariaCredor.conta.banco.nome);;
        agencia = (empenhos.contaBancariaCredor.conta.agencia.numeroAgencia + "-" + empenhos.contaBancariaCredor.conta.agencia.digitoAgencia  + ""+aux_agencia_nome);
        conta = (empenhos.contaBancariaCredor.conta.numero + "-" + empenhos.contaBancariaCredor.conta.digito);      
      }senao{  
        fonteContaCredor = fonteContaCredor.busca(campos:camposContaCredor, criterio:criterioContaCredor);
        percorrer(fonteContaCredor){ contaCredor ->
          banco     = (contaCredor.conta.banco.numeroBanco + " - " + contaCredor.conta.banco.nome);
          agencia   = (contaCredor.conta.agencia.numeroAgencia + "-" + contaCredor.conta.agencia.digitoAgencia  + " - " + contaCredor.conta.agencia.nome);
          conta     = (contaCredor.conta.numero + "-" + contaCredor.conta.digito);
          tipoConta = contaCredor.conta.tipo;
  
          se(tipoConta == "CORRENTE") {
             tipoConta = "Corrente"
          } senao{
            se (tipoConta == "POUPANCA") {
              tipoConta = "Poupança"
            }senao{
              se (tipoConta == "SALARIO") {
                tipoConta = "Salário"
                }
            }
          }
          parar();
        } 
      }
      fonteTelefoneCredor    = Dados.contabilidade.v1.telefones;
      camposTelefoneCredor   = "tipo,numero,principal,credor.id"
      criterioTelefoneCredor = "credor.id = $idCredor and (principal = true or principal is null)"

      //imprimir "criterioTelefoneCredor: $criterioTelefoneCredor"

      fonteTelefoneCredor = fonteTelefoneCredor.busca(campos:camposTelefoneCredor, criterio:criterioTelefoneCredor);
      mapaTelefones       = [:];
      relacaoTelefones    = "";

      percorrer(fonteTelefoneCredor){ telefoneCredor ->
      chave = [id: ""+telefoneCredor.credor.id];
        
      relacaoTelefones = telefoneCredor.numero;

        se(mapaTelefones[chave]){
          mapaTelefones[chave] = [ telefone : relacaoTelefones ]
          }senao{
            mapaTelefones[chave] = [ telefone : relacaoTelefones ]
            parar()
          }
        relacaoTelefones = "";

      }

      chave = [id: ""+idCredor];
      se(mapaTelefones[chave]){
        telefone = mapaTelefones[chave].telefone;
      } senao{
        telefone ="";
      }

      se (telefone != ""){
        telefone = utilitarios.formatacoesUtilitarias("TELEFONE",telefone) 
      }

    } // FIM TERCEIRO BLOCO DE INFORMACOES

    // QUARTO BLOCO DE INFORMAÇÕES
    especificacaoEmpenho = empenhos.especificacao;
    se(empenhos.recursoVinculo.recurso.tipo == "ORDINARIO"){
      fonteRecursoEmpenho = "Ordinário"
    }senao{
      fonteRecursoEmpenho = "Vinculado"
    }
    

 // DADOS DO CONTRATOS
    se(empenhos.identificador != "CONTRATO"){
      contrato = empenhos.processoAdministrativo.numeroContratacao + "/" + empenhos.processoAdministrativo.anoContratacao;
      se(contrato == "0/0"){contrato = "";}
      modalidadeLicitacao = empenhos.processoAdministrativo.modalidade;
      numeroContrato      = empenhos.processoAdministrativo.numeroProcesso  + "/" + empenhos.processoAdministrativo.anoProcesso;
      se(numeroContrato == "0/0"){numeroContrato = "";}
      numeroAnoContrato = empenhos.processoAdministrativo.contrato.numeroContratacao  + "/" + empenhos.processoAdministrativo.contrato.anoContratacao;
      se(numeroAnoContrato == "0/0"){numeroAnoContrato = "";}
    }senao{
      contrato = "";
      se(contrato == "0/0"){contrato = "";}
      modalidadeLicitacao = "";
      numeroContrato      = "";
      numeroAnoContrato   = empenhos.contrato.numeroContratacao + "/" + empenhos.contrato.anoContratacao;    
    }
  valorTotalPago = 0.0;
  existeOP = "false"
  // DADOS DO PAGAMENTO 
    chave = [id: ""+empenhos.id]
    listaPagamentosEmpenhos = []
    se(mapaPagamentos[chave]){
      existeOP = "true"
      //imprimir mapaPagamentos[chave]
      listaPagamentosEmpenhos = mapaPagamentos[chave].listaDadosPagamentos;
      se(listaPagamentosEmpenhos.size() != 0){
        percorrer(listaPagamentosEmpenhos){ valor -> 
        valorTotalPago = valorTotalPago + valor.valorLiquidoPago
        }
      }
    }
    // DADOS DAS RETENÇÕES
    chave = [id: ""+empenhos.id];
    valorTotalRetencao = 0.0;
    se(mapaRetencoes[chave]){
      valorTotalRetencao  = mapaRetencoes[chave].valorTotalRetencoes
    }
    
    valorTotalAPagar = (valorEmpenho - (valorTotalPago + valorTotalRetencao));

      
   aux_empenho_categoria = empenhos.identificador;
    
   // Dados da data de vencimento do empenho   
   aux_data_vencimento = (Dados.contabilidade.v1.vencimentos.busca(campos:"vencimento.data",criterio:"liquidacao.empenho.id=$empenhos.id", primeiro:true))?.vencimento?.data?:nulo;
    
    se(aux_data_vencimento){
        aux_data_vencimento_estimativa = ""+aux_data_vencimento.format("dd/MM/yyyy");
        imprimir "Data de Vencimento: "+aux_data_vencimento_estimativa;        
    }senao{
      aux_data_vencimento_estimativa = (Dados.contabilidade.v1.empenhos.busca(campos:"camposAdicionais.padrao.dataVencEmpenho",criterio:"id=$empenhos.id",primeiro:true)).camposAdicionais.padrao.dataVencEmpenho?:nulo;
      se(aux_data_vencimento_estimativa){
        aux_data_vencimento_estimativa = aux_data_vencimento_estimativa.format("dd/MM/yyyy")
      }
    }
    
    // Dados credor devedor da liquidação
    credorDevedorNome = "";
    credorDevedorCpfCnpj = ""; 

    tentar {
      filtroLiqEmp = "empenho.id = $empenhos.id and credorDevedor.id is not null"
      dadosLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos.busca(criterio: filtroLiqEmp,campos: "credorDevedor(nome, tipo, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)))", primeiro: true)
 
      se(dadosLiquidacoesEmpenhos?.credorDevedor?.nome?:"" != ""){
        credorDevedorNome = dadosLiquidacoesEmpenhos?.credorDevedor?.nome?:"";
        credorDevedorCpfCnpj = dadosLiquidacoesEmpenhos.credorDevedor.tipo == "FISICA"
          ? utilitarios.formatacoesUtilitarias("CPF",dadosLiquidacoesEmpenhos.credorDevedor.credorFisica.pessoaFisica.cpf)
          : utilitarios.formatacoesUtilitarias("CNPJ",dadosLiquidacoesEmpenhos.credorDevedor.credorJuridica.pessoaJuridica.cnpj);      
      }
    } tratar {
      imprimir "Erro ao buscar credor devedor na fonte de liquidações. [$excecao]"     
    }
    //imprimir 'Ata:' +numeroAnoAta;
   //imprimir 'contrato:' +numeroContratFormatado;
    
    // inserindo linha dentro da fonte dinamica    
    dadosLinha = [
        tipoEmpenho : tipoEmpenho,
        numeroOrgao : numeroOrgao,
        descricaoOrgao : descricaoOrgao,
        numeroUnidade : numeroUnidade,
        descricaoUnidade : descricaoUnidade,
        numeroFuncional : numeroFuncional,
        descricaoFuncional : descricaoFuncional,
        numeroProjAtiv : numeroProjAtiv,
        descricaoProjAtiv : descricaoProjAtiv,
        numeroNaturezaDespesa : numeroNaturezaDespesa,
        descricaoNaturezaDespesa : descricaoNaturezaDespesa,
        numeroDespesa: numeroDespesa,
        numeroRecurso : numeroRecurso,
        descricaoRecurso : descricaoRecurso,
        valorEmpenho : valorEmpenho,
        valorAnulacaoEmpenho : valorAnulacaoEmpenho,
        totalA : totalA,
        numeroEmpenho : aux_numeroEmpenhos,
        dataEmpenho : aux_dataEmpenho,
        valorEmpenho : valorEmpenho,
        valorAnulacaoEmpenho : valorAnulacaoEmpenho,
        valorEmpenhosAnteriores : valorEmpenhosAnteriores,
        totalB : totalB,
        totalAB : totalAB,
        nomeCredor : nomeCredor,
        enderecoCredor : enderecoCredor,
        cpfCnpjCredor : cpfCnpjCredor,
        cidadeCredor : cidadeCredor,
        ufCredor : ufCredor,
        banco :banco,
        agencia : agencia,
        conta : conta,
        tipoConta : tipoConta,
        telefone : telefone,
        inscricaoEstadualCredor : inscricaoEstadualCredor,
        especificacaoEmpenho : especificacaoEmpenho,
        fonteRecursoEmpenho : fonteRecursoEmpenho,
        valorGeral : valorGeral,
        fundamentoLegal : fundamentoLegal,
        modalidadeLicitacao : aux_modalidadeLicitacao,
        contrato : contrato,
        numeroContrato : numeroContrato,
        numeroAnoContrato : numeroAnoContrato,
      	numeroAnoAta: numeroAnoAta,
        listaAssinaturas : listaAssinaturas,
        valorDotacao : valorDotacao,
        valorDotacaoAtualizada : valorDotacaoAtualizada,
        listaPagamentosEmpenhos : listaPagamentosEmpenhos,
        valorTotalPago : valorTotalPago,
        valorTotalAPagar : valorTotalAPagar,
        existeOP : existeOP,
        totalGeralEmpenho : totalGeralEmpenho,
        categoria: aux_empenho_categoria,
        motivo_anulacao: aux_motivo_anulacao,
        composicao_retencoes: aux_composicao_retencoes,
        valor_retencao_extraorcamentario : aux_valor_retencao_extraorcamentario, 
        valor_retencao_orcamentaria : aux_valor_retencao_orcamentaria, 
        valor_subempenhos_anteriores: aux_valor_subempenhos_anteriores,
        valor_subempenho: aux_valor_subempenho,
        valor_anulado_subempenho:aux_valor_subempenho_anulado,
        especificacao_subempenho:aux_especificacao_subempenho, 
        numero_solicitacao_fornecimento : (""+numeroSF),
        data_vencimento_estimativa: aux_data_vencimento_estimativa,
        data_processo_administrativo : aux_data_processo_administrativo,
        data_contratacao : aux_data_contratacao,
        numeroProcessoAdm: (""+numeroProcessoAdm),
        dataHomologProcessoAdm: dataHomologProcessoAdm,
        seqContratacao: (""+seqContratacao?:""),
        seqLicitacao: (""+seqLicitacao),
        numAditivoSolFornec: (""+numAditivoSolFornec),
        credorDevedorNome: (""+credorDevedorNome),
        credorDevedorCpfCnpj: credorDevedorCpfCnpj,
        anoContratacaoEmp: (""+anoContratacaoEmp),
        numeroContratacaoEmp:(""+ numeroContratacaoEmp),
        dataRegistro: dataRegistro
    
    ];
    
    if(ehAmbienteSistema || p_assinatura != nulo){
      utilitarios.defineAssinatura(dadosLinha, ordemAcertividadeAssinatura)
    }
       
    fonte.inserirLinha(dadosLinha);  
  }
}
// retornar fonte de dados
retornar fonte
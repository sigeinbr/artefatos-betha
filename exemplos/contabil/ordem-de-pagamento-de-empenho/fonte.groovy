// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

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
  numeroLicitacao = "";
  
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
  tentar {
    fonteInteracao = Dados.contratos.v1.interacoesContabilidade.desdobramentos;
    critInteracao = "numeroEmpenho = $aux_numeroEmpenho and despesa.parametroExercicio.exercicio = $exercicioEmpenho";
    camposInteracao = "entidade.id, interacaoContabilidade(contratacao(fundamentoLegal(id, ano, lei, artigo, inciso), origem)), interacaoContabilidade.contratacao.processoAdministrativo.descricaoModalidade, interacaoContabilidade.solicitacaoFornecimento.aditivo.sequencial, interacaoContabilidade.solicitacaoFornecimento.aditivo.dataAditivo, interacaoContabilidade(contratacao(sequencial, numeroProcesso, anoProcesso, ano, numeroTermo, dataAssinatura, processoAdministrativo(id, dataProcesso, numeroSequencial), fundamentoLegal(id, ano, lei, artigo, inciso))), interacaoContabilidade(solicitacaoFornecimento(numero))";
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
    aditivoOrigemSolFornec: aditivoOrigemSolFornec,
    numeroLicitacao: numeroLicitacao
  ];  
  // Fim da função "getDadosContratacaoEmpenho"
  retornar objRetorno;
}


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
  numeroRecurso : Esquema.caracter,
  descricaoRecurso : Esquema.caracter,
  numeroEmpenho : Esquema.caracter,
  valorEmpenho : Esquema.numero,
  valorAnulacaoEmpenho : Esquema.numero,
  totalA : Esquema.numero,
  numeroLiquidacao : Esquema.caracter,
  dataLiquidacao : Esquema.data,
  valorLiquidacao : Esquema.numero,
  valorAnulacaoLiquidacao : Esquema.numero,
  valorLiquidacoesAnteriores : Esquema.numero,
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
  especificacaoLiquidacao : Esquema.caracter,
  fonteRecursoEmpenho : Esquema.caracter,
  valorGeral : Esquema.numero,
  fundamentoLegal : Esquema.caracter,
  modalidadeLicitacao : Esquema.caracter,
  contrato : Esquema.caracter,
  numeroContrato : Esquema.caracter,
  numeroAnoContrato : Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  totalRetencao : Esquema.numero ,
  itensRetencao : Esquema.caracter,
  itensVencimentos : Esquema.data,
  liquidoPagar : Esquema.numero,
  /* Campos Customizador */
  numeroDespesa: Esquema.numero,
  numeroLicitacao: Esquema.caracter,
  modalidade: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  dataProcesso: Esquema.caracter,
  numeroContrato: Esquema.caracter,
  aditivoContrato: Esquema.caracter,
  valorTotalComprovantes: Esquema.numero,
  listaComprovantes: Esquema.lista(Esquema.objeto([
  	tipoDocumento: Esquema.caracter,
    numero: Esquema.caracter,
    serie: Esquema.caracter,
    emissao: Esquema.data,
    valor: Esquema.numero
  ]))
];


// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

// acessando os dados do parâmetro
idsParametro = parametros.id.selecionados.valor;
exercicio = parametros.p_exercicio?.valor?:nulo;
entidade  = parametros.p_entidade?.valor?:nulo; //parametros.entidade.valor?:nulo;
numerosLiquidacao = parametros.numerosLiquidacao?.selecionados?.valor?:nulo;
dataIni = parametros.dataIni?.valor?:nulo;
dataFim = parametros.dataFim?.valor?:nulo;
assinatura = parametros.assinatura?.valor?:nulo;

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = true;

ehCadastro = true;
if(Integer.valueOf(idsParametro[0]) == 0){
  ehCadastro = false; // identifica se a nota é emitida a partir do cadastro ou não.
}

if(mostraLog){
  imprimir "PARAMETROS:"
  imprimir "idsParametro: $idsParametro"
  imprimir "exercicio: $exercicio";
  imprimir "entidade: $entidade";
  imprimir "numerosLiquidacao: $numerosLiquidacao";
  imprimir "dataIni: $dataIni";
  imprimir "dataFim: $dataFim";
  imprimir "assinatura: $assinatura";
  imprimir "ehCadastro: $ehCadastro"
}


if(ehCadastro == false){
  if(entidade == nulo || exercicio == nulo){
    if(numerosLiquidacao == nulo && (dataIni == nulo || dataFim == nulo)){
      suspender("Para emissão deste relatório devem ser informados Entidade, Exercício, o número de um ou mais pagamentos ou um intervalo de datas!");
    }
  }else{
    if(numerosLiquidacao == nulo && (dataIni == nulo || dataFim == nulo)){
      suspender("Para emissão deste relatório devem ser informados Entidade, Exercício, o número de um ou mais pagamentos ou um intervalo de datas!");
    }
  }
}


listaIdsLiquidacao = [];
listaIdsEmpenhos   = []; 

/*Tratando os Parametros recebidos do Relatório*/
if(entidade != nulo){
  entidade = Caracteres.esquerda(""+entidade,500)
  entidade = Caracteres.substituir(entidade,"]", "");
  entidade = Caracteres.substituir(entidade,"[", "");
}

if(mostraLog){
  imprimir "exercicio: $exercicio";
  imprimir "entidade: $entidade";
}

/*
CRIANDO A CHAMADA DE LIQUIDACOES
*/

fonteLiquidacao = Dados.contabilidade.v1.liquidacoesEmpenhos 
camposLiquidacoes  = "id,entidade.id,entidade.nome,exercicio.ano,valor,data,especificacao,numeroCadastro.numero,";
camposLiquidacoes += "empenho(id,valor,data,tipo,identificador,especificacao),empenho.numeroCadastro.numero,empenho.natureza(numero,descricao), empenho.despesa.numero, ";
camposLiquidacoes += "empenho.despesa.programa(numero,descricao),empenho.despesa.acao(numero,descricao),empenho.despesa.organograma(numero,descricao),";
camposLiquidacoes += "empenho.despesa.organograma.organogramaPai(numero,descricao),empenho.despesa.funcao(numero,descricao),empenho.despesa.subfuncao(numero,descricao),";
camposLiquidacoes += "empenho.recursoVinculo.recurso(numero,descricao,tipo), empenho.exercicio.ano,";
camposLiquidacoes += "empenho.credor(id,nome,tipo,inscricaoEstadual),empenho.credor.credorFisica.pessoaFisica(rg,cpf),empenho.credor.credorJuridica.pessoaJuridica.cnpj,";
camposLiquidacoes += "empenho.precatorio.credor(id,nome,tipo,inscricaoEstadual),empenho.precatorio.credor.credorFisica.pessoaFisica(rg,cpf),empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj,";
camposLiquidacoes += "empenho.divida.credor(id,nome,tipo,inscricaoEstadual),empenho.divida.credor.credorFisica.pessoaFisica(rg,cpf),empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj,"
camposLiquidacoes += "empenho.diaria.credor(id,nome,tipo,inscricaoEstadual),empenho.diaria.credor.credorFisica.pessoaFisica(rg,cpf),empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj,";
camposLiquidacoes += "empenho.processoAdministrativo(id,processoId,numeroProcesso,anoProcesso,formaContratacao,numeroContratacao,numeroChamadaPublicaContratacao,anoContratacao,tipoContratacao,modalidade),";
camposLiquidacoes += "empenho.processoAdministrativo.contrato(numeroContratacao,anoContratacao),";
camposLiquidacoes += "empenho.contrato(id,contratacaoId,numeroContratacao,anoContratacao,codigoObra,descricaoObra,idTipoObjeto,tipoObjeto,descricaoTipoObjeto)";


if(ehCadastro){
  
  idsParametro = idsParametro.toString().replace("[","").replace("]","");
  criterioLiquidacoes = "id in ($idsParametro)"
  
}else{
  
  criterioLiquidacoes = "entidade.id in ($entidade)";
  if(numerosLiquidacao != nulo && exercicio != nulo){
    numerosLiquidacao = utilitarios.numeracaoDocumentosLotes(numerosLiquidacao);
    criterioLiquidacoes += " and exercicio.ano = $exercicio and $numerosLiquidacao"
  }else{
    dataIni = dataIni.formatar('yyyy-MM-dd');
    dataFim = dataFim.formatar('yyyy-MM-dd');
    criterioLiquidacoes += " and data >= $dataIni and data <= $dataFim"
  }
  
}

if(mostraLog){
  imprimir "criterioLiquidacoes: $criterioLiquidacoes"
}

fonteLiquidacao = fonteLiquidacao.busca(campos: camposLiquidacoes,
                                        criterio: criterioLiquidacoes);
// pegando todos os ids de liquidações com base nos numeros informados no parâmetros numero da liquidação
percorrer(fonteLiquidacao){
  
  listaIdsLiquidacao << item.id;
  listaIdsEmpenhos   << item.empenho.id;
  
  if(ehCadastro){
    entidade = item.entidade.id
    exercicio = item.exercicio.ano 
  }
  
}

/*if(!listaIdsLiquidacao.isEmpty()){
idsLiquidacaoGlobal = ("" + listaIdsLiquidacao).substituir("[","").substituir("]",""); // ids de liquidações que serão utilizados em nosso relatório;
}
if(!listaIdsEmpenhos.isEmpty()){
idsEmpenhosGlobal   = ("" + listaIdsEmpenhos.unique()).substituir("[","").substituir("]",""); // ids de empenhos que serão utilizados em nosso relatório;
}*/

/*
FIM DA CRIAÇÃO;
*/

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

numeroLiquidacao = "";
dataLiquidacao   = Datas.data(exercicio,1,1);
valorLiquidacao  = 0.0;
valorAnulacaoLiquidacao    = 0.0;
valorLiquidacoesAnteriores = 0.0;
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
especificacaoLiquidacao = "";
fonteRecursoEmpenho     = "";
valorGeral  = 0.0;

// QUINTO BLOCO DE INFORMAÇÕES
fundamentoLegal     = "";
modalidadeLicitacao = "";
contrato          = "";
numeroContrato    = "";
numeroAnoContrato = "";

/*
FIM
*/
totalAnulacao = 0.0;
mapaAnulacaoEmpenho    = [:];
mapaAnulacaoLiquidacao = [:];


/*
BUSCANDO DADOS DAS ANULAÇÕES
*/
if(!listaIdsEmpenhos.isEmpty()){
  idsEmpenhosGlobal   = ("" + listaIdsEmpenhos.unique()).substituir("[","").substituir("]",""); // ids de empenhos que serão utilizados em nosso relatório;
  // ANULAÇÃO DE EMPENHO
  fonteAnulacaoEmpenho    = Dados.contabilidade.v1.anulacoes.empenhos;
  camposAnulacaoEmpenho   = "anulacao.valor,empenho.id";
  criterioAnulacaoEmpenho = "empenho.id in ($idsEmpenhosGlobal)"
  fonteAnulacaoEmpenho = fonteAnulacaoEmpenho.busca(campos:camposAnulacaoEmpenho,criterio:criterioAnulacaoEmpenho);
  // percorrendo a fonte de anulações
  percorrer(fonteAnulacaoEmpenho){ anulaEmpenhos -> 
    chave = [id: ""+anulaEmpenhos.empenho.id];
    
    if(mostraLog){
      //  imprimir "chave anulaEmpenhos: $chave"
      //  imprimir "valor anulaEmpenhos: $anulaEmpenhos.anulacao.valor"
    }
    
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
}

if(mostraLog){ /* imprimir totalAnulacao */}

if(!listaIdsLiquidacao.isEmpty()){
  idsLiquidacaoGlobal = ("" + listaIdsLiquidacao).substituir("[","").substituir("]",""); // ids de liquidações que serão utilizados em nosso relatório;
  // ANULAÇÃO DE LIQUIDACAO
  fonteAnulacaoLiquidacao    = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos ;
  camposAnulacaoLiquidacao   = "anulacao.valor,liquidacao.id";
  criterioAnulacaoLiquidacao = "liquidacao.id in ($idsLiquidacaoGlobal)";
  
  fonteAnulacaoLiquidacao = fonteAnulacaoLiquidacao.busca(campos:camposAnulacaoLiquidacao,criterio:criterioAnulacaoLiquidacao);
  // percorrendo a fonte de anulações
  percorrer(fonteAnulacaoLiquidacao){ anulaLiquidacao -> 
    
    chave = [id: ""+anulaLiquidacao.liquidacao.id];
    
    se(mapaAnulacaoLiquidacao[chave]){
      mapaAnulacaoLiquidacao[chave] << [
        totalAnulacao : mapaAnulacaoLiquidacao[chave].totalAnulacao + Numeros.arredonda(anulaLiquidacao.anulacao.valor,2)
      ]
    }senao{
      mapaAnulacaoLiquidacao[chave] = [
        totalAnulacao : Numeros.arredonda(anulaLiquidacao.anulacao.valor,2)
      ]
    }
  }
}
/*
FIM DAS ANULAÇÕES
*/

/*
BUSCANDO RETENÇÕES
*/
if(!listaIdsLiquidacao.isEmpty()){
  idsLiquidacaoGlobal = ("" + listaIdsLiquidacao).substituir("[","").substituir("]",""); // ids de liquidações que serão utilizados em nosso relatório;
  
  fonteRetencao    = Dados.contabilidade.v1.retencoes.liquidacoes;
  camposRetencao   = "retencaoVinculo.retencaoExercicio.retencao.descricao,retencaoVinculo.valor,liquidacao.id";
  criterioRetencao = "liquidacao.id in ($idsLiquidacaoGlobal)";
  fonteRetencao    = fonteRetencao.busca(campos:camposRetencao, criterio:criterioRetencao);
  mapaRetencaoLiquidacao = [:];
  relacaoDescontos       = "";
  valorRetido            = "";
  
  percorrer(fonteRetencao){ retencoes -> 
    chave = [id: ""+retencoes.liquidacao.id];
    
    valorRetido = "" + Numeros.arredonda(retencoes.retencaoVinculo.valor, 2);
    
    relacaoDescontos = retencoes.retencaoVinculo.retencaoExercicio.retencao.descricao + " - R\$" + Caracteres.substituir(valorRetido, '.',',');
    
    se(mapaRetencaoLiquidacao[chave]){
      mapaRetencaoLiquidacao[chave] << [
        totalRetencao : mapaRetencaoLiquidacao[chave].totalRetencao + Numeros.arredonda(retencoes.retencaoVinculo.valor,2),
        itensRetencao : (mapaRetencaoLiquidacao[chave].itensRetencao + " , " + relacaoDescontos)
      ]
    }senao{
      mapaRetencaoLiquidacao[chave] = [
        totalRetencao : Numeros.arredonda(retencoes.retencaoVinculo.valor,2),
        itensRetencao : relacaoDescontos
      ]
    }
    relacaoDescontos = "";
  }
}

/*
FIM DA BUSCA DAS RETENÇÕES
*/
if(!listaIdsLiquidacao.isEmpty()){
  idsLiquidacaoGlobal = ("" + listaIdsLiquidacao).substituir("[","").substituir("]",""); // ids de liquidações que serão utilizados em nosso relatório;
  imprimir "é o que nois busca"+idsLiquidacaoGlobal;
  /* BUSCANDO VENCIMENTOS */
  fonteVencimentos     = Dados.contabilidade.v1.vencimentos;
  camposVencimentos    = "vencimento.data,liquidacao.id";
  criteriosVencimentos = "liquidacao.id in ($idsLiquidacaoGlobal)";
  
  if(mostraLog){ imprimir "criteriosVencimentos: $criteriosVencimentos" }
  
  fonteVencimentos   = fonteVencimentos.busca(campos:camposVencimentos, criterio:criteriosVencimentos);
  mapaVencimentos    = [:];
  relacaoVencimentos = "";
  
  percorrer(fonteVencimentos){ vencimentos -> 
    chave = [id: ""+vencimentos.liquidacao.id];
    
    relacaoVencimentos = vencimentos.vencimento.data
    
    se(mapaVencimentos[chave]){
      //      mapaVencimentos[chave] << [ itensVencimentos : (mapaVencimentos[chave].itensVencimentos + " , " + relacaoVencimentos) ]
      mapaVencimentos[chave] = [ itensVencimentos : relacaoVencimentos ]
    }senao{
      mapaVencimentos[chave] = [ itensVencimentos : relacaoVencimentos ]
      //parar()
    }
    relacaoVencimentos = "";
  }
}
/*
FIM DA BUSCA DOS VENCIMENTOS 
*/



/*
UTILIZANDO OS COMPONENTES PARA ACHAR A FORMATAÇÃO DOS CAMPOS
*/
exercicioAux = "";
// fazendo isso apenas para pegar o exercicio de uma liquidação, tento esse exercicio vamos conseguir utilizar os componentes de formatação;
percorrer(fonteLiquidacao){l -> 
  exercicioAux = l.exercicio.ano;
  parar();
}

se((""+exercicioAux).tamanho == 0){
  exercicioAux = Datas.ano(Datas.hoje());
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

/*
FIM DOS COMPONENTES
*/

/*
PEGANDO DADOS PARA ASSINTURA
*/

idGrupoAssinatura = "";
assinaturaAux = "";

se(assinatura == nulo && ehCadastro == true){
  fonteGrupoAssinaturas  = Dados.contabilidade.v1.assinatura;
  camposGrupoAssinaturas = "grupoConfiguracaoAssinatura.id,grupoConfiguracaoAssinatura.descricao";
  criterioAssinaturaAux  = "entidade.id = $contextoExecucao.idEntidade";
  imprimir "criterioAssinaturaAux : $criterioAssinaturaAux"
  idGrupoAssinatura      = "";
  
  percorrer(fonteGrupoAssinaturas.busca(campos:camposGrupoAssinaturas,criterio:criterioAssinaturaAux ,ordenacao:"id asc")){ a ->
    se(assinaturaAux == ""){assinaturaAux = a.grupoConfiguracaoAssinatura.id}
    se(a.grupoConfiguracaoAssinatura.descricao.expressao(~/Not/).encontrouPadrao() == true || 
       a.grupoConfiguracaoAssinatura.descricao.expressao(~/NOT/).encontrouPadrao() == true ||
       a.grupoConfiguracaoAssinatura.descricao.expressao(~/Liq/).encontrouPadrao() == true ||
       a.grupoConfiguracaoAssinatura.descricao.expressao(~/LIQ/).encontrouPadrao() == true ){
      idGrupoAssinatura = a.grupoConfiguracaoAssinatura.id
      parar();
    }
  } 
}

def listaAssinaturas = [] 

if((idGrupoAssinatura != "" && idGrupoAssinatura != null) || (assinatura != "" && assinatura != null)){

  fonteAssinaturas = Dados.contabilidade.v1.assinatura;
  camposAssinatura = "assinante(id,nome,cpfFormatado,funcao,complemento)"
  
  criterioAssinatura = "";
  se(assinatura == nulo){
    se(idGrupoAssinatura != ""){
      criterioAssinatura = "grupoConfiguracaoAssinatura.id = $idGrupoAssinatura";
    }senao{
      criterioAssinatura = "grupoConfiguracaoAssinatura.id = $assinaturaAux";
    }
  }senao{
    criterioAssinatura = "grupoConfiguracaoAssinatura.id = $assinatura";
  }
  criterioAssinatura += " and entidade.id = $contextoExecucao.idEntidade"
  imprimir "criterioAssinatura : $criterioAssinatura"
  ordenacaoAssinatura = "assinante.ordem asc"
  fonteAssinaturas = fonteAssinaturas.busca(campos:camposAssinatura,
                                            criterio: criterioAssinatura,
                                            ordenacao: ordenacaoAssinatura);
  
  percorrer(fonteAssinaturas){ assinatura -> 
    
    listaAssinaturas << [
      nome: assinatura.assinante.nome,
      cpf: assinatura.assinante.cpfFormatado,
      funcao: assinatura.assinante.funcao, 
      complemento: assinatura.assinante.complemento
    ]
    
  }
  
}
if(mostraLog){ imprimir listaAssinaturas }

/*
FIM DAS ASSINTURAS
*/
/*
PERCORRENDO A FONTE DE DADOS PARA FORMAR O RELATÓRIO
*/
/*
{"key": "ADIANTAMENTO", "value": "ADT", "description": "Adiantamento"},
{"key": "CONVENIO", "value": "CVN", "description": "Convênio"},
{"key": "CREDOR", "value": "CRE", "description": "Credor"},
{"key": "DIARIA", "value": "DIA", "description": "Diária"},
{"key": "DIVIDA", "value": "DIV", "description": "Dívida"},
{"key": "PRECATORIO", "value": "PRC", "description": "Precatório"},
{"key": "PROCESSO", "value": "PAD", "description": "Processo Administrativo"},
{"key": "CONTRATO", "value": "CON", "description": "Contrato"}
*/

percorrer(fonteLiquidacao){ liquidacao -> 
  
  nomeCredor = "";
  enderecoCredor = "";
  cpfCnpjCredor  = "";
  cidadeCredor  = "";
  ufCredor  = "";
  banco  = "";
  agencia  = "";
  conta  = "";
  tipoConta  = "";
  telefone  = "";
  inscricaoEstadualCredor  = "";
  
  
  
  // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
  idCredor = "";
  se(liquidacao.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
    idCredor   = liquidacao.empenho.credor.id;
    nomeCredor = liquidacao.empenho.credor.nome;
    se(liquidacao.empenho.credor.tipo == "FISICA"){ cpfCnpjCredor = liquidacao.empenho.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = liquidacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}
  }senao{
    se(liquidacao.empenho.identificador in ["DIARIA"]){
      idCredor   = liquidacao.empenho.diaria.credor.id;
      nomeCredor = liquidacao.empenho.diaria.credor.nome;
      se(liquidacao.empenho.diaria.credor.tipo == "FISICA"){ cpfCnpjCredor = liquidacao.empenho.diaria.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = liquidacao.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}   
    }senao{
      se(liquidacao.empenho.identificador in ["PRECATORIO"]){
        idCredor   = liquidacao.empenho.credor.id;
        nomeCredor = liquidacao.empenho.credor.nome;
        se(liquidacao.empenho.credor.tipo == "FISICA"){ cpfCnpjCredor = liquidacao.empenho.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = liquidacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}   
      }senao{
        se(liquidacao.empenho.identificador in ["DIVIDA"]){
          idCredor   = liquidacao.empenho.divida.credor.id;
          nomeCredor = liquidacao.empenho.divida.credor.nome;
          se(liquidacao.empenho.divida.credor.tipo == "FISICA"){ cpfCnpjCredor = liquidacao.empenho.divida.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);}senao{ cpfCnpjCredor = liquidacao.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}          
        }
      }
    }
  }
  
  if(mostraLog) {/* imprimir liquidacao */}
  // parar();
  
  // PRIMEIRO BLOCO DE INFORMAÇÕES
  tipoEmpenho = liquidacao.empenho.tipo;
  numeroOrgao = utilitarios.formatarCampo(marcaraOrganograma,liquidacao.empenho.despesa.organograma.organogramaPai.numero);
  descricaoOrgao = liquidacao.empenho.despesa.organograma.organogramaPai.descricao.maiusculo;
  numeroUnidade  = utilitarios.formatarCampo(marcaraOrganograma,liquidacao.empenho.despesa.organograma.numero);
  descricaoUnidade = liquidacao.empenho.despesa.organograma.descricao.maiusculo;
  numeroFuncional  =  liquidacao.empenho.despesa.funcao.numero + "."  + liquidacao.empenho.despesa.subfuncao.numero + "." + liquidacao.empenho.despesa.programa.numero;
  descricaoFuncional = liquidacao.empenho.despesa.programa.descricao;
  numeroProjAtiv     = liquidacao.empenho.despesa.acao.numero;
  descricaoProjAtiv  = liquidacao.empenho.despesa.acao.descricao.maiusculo;
  numeroNaturezaDespesa    = utilitarios.formatarCampo(marcaraNaturezaDespesa,liquidacao.empenho.natureza.numero);
  descricaoNaturezaDespesa = liquidacao.empenho.natureza.descricao.maiusculo;
  numeroRecurso    = utilitarios.formatarCampo(marcaraRecurso,liquidacao.empenho.recursoVinculo.recurso.numero);
  descricaoRecurso = liquidacao.empenho.recursoVinculo.recurso.descricao.maiusculo;
  
  especificacaoLiquidacao = "";
  especificacaoLiquidacao = liquidacao.especificacao;
  
  se (especificacaoLiquidacao == ""){
    especificacaoLiquidacao = liquidacao.empenho.especificacao;
  }
  
  // SEGUNDO BLOCO DE INFORMAÇÕES
  numeroEmpenho = (liquidacao.empenho.numeroCadastro.numero + "/" + liquidacao.empenho.exercicio.ano);
  valorEmpenho  = Numeros.arredonda(liquidacao.empenho.valor,2);
  chave = [id: ""+liquidacao.empenho.id]
  se(mapaAnulacaoEmpenho[chave]){
    valorAnulacaoEmpenho = mapaAnulacaoEmpenho[chave].totalAnulacao;  // acha os valores das anluações de empenho do mapa 
  }senao{
    valorAnulacaoEmpenho = 0.0;
  }
  
  
  numeroLiquidacao = (liquidacao.numeroCadastro.numero + "/" + liquidacao.exercicio.ano);
  dataLiquidacao   = liquidacao.data;
  valorLiquidacoesAnteriores = 0.0;
  valorLiquidacao = Numeros.arredonda(liquidacao.valor,2);
  chave = [id: ""+liquidacao.id];
  se(mapaAnulacaoLiquidacao[chave]){
    valorAnulacaoLiquidacao = mapaAnulacaoLiquidacao[chave].totalAnulacao;// acha os valores das anluações de liquidacao do mapa 
  }senao{
    valorAnulacaoLiquidacao = 0.0;
  }
  
  
  
  // BUSCANDO O VALOR DAS LIQUIDACOES ANTERIORES
  
  fonteMovEmp = Dados.contabilidade.v1.movimentacaoContabilEmpenho
  camposMovEmp = "tipoRegistro, dataMovimentacao, valorLiquidadoBruto, valorLiquidadoAnulado, empenho.numeroCadastro.numero, empenho.data, empenho.id"
  criterioMovEmp = "exercicio.ano = $exercicio and entidade.id in ($entidade) and empenho.id = $liquidacao.empenho.id and dataMovimentacao < ${dataLiquidacao.formatar('yyyy-MM-dd')}"
  
  if(mostraLog){
    imprimir "camposMovEmp: $camposMovEmp"
    imprimir "criterioMovEmp: $criterioMovEmp"
  }
  
  dadosMovEmp = fonteMovEmp.busca(campos: camposMovEmp,
                                  criterio: criterioMovEmp);
  // pegando todos os ids de liquidações com base nos numeros informados no parâmetros numero da liquidação
  percorrer(dadosMovEmp){ dadosMovimentacao ->
    
    valorLiquidacoesAnteriores = valorLiquidacoesAnteriores + (dadosMovimentacao.valorLiquidadoBruto - dadosMovimentacao.valorLiquidadoAnulado)
    
    if(mostraLog){
      // imprimir "dadosMovimentacao: $dadosMovimentacao"
      imprimir "valorLiquidacoesAnteriores: $valorLiquidacoesAnteriores"
    }
    
  }
  // FIM DA BUSCA DAS LIQUIDAÇÔES ANTERIORES
  
  
  
  totalA  = (valorEmpenho - valorAnulacaoEmpenho);
  totalB  = ((valorLiquidacoesAnteriores + valorLiquidacao) - valorAnulacaoLiquidacao);
  totalAB = (totalA - totalB);
  
  // TERCEIRO BLOCO DE INFORMAÇÕES - ENDERECO DO CREDOR
  se((idCredor+"").tamanho > 0){
    fonteEndereco    = Dados.contabilidade.v1.enderecos;
    camposEndereco   = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf)"
    criterioEndereco = "credor.id = $idCredor"
    
    if(mostraLog){
      //imprimir camposEndereco;
      //imprimir criterioEndereco;
    }
    
    fonteEndereco = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco);
    percorrer(fonteEndereco){ enderecos ->
      enderecoCredor = (enderecos.logradouro.nome + " - " + enderecos.numero);
      cidadeCredor   = enderecos.municipio.nome;
      ufCredor       = enderecos.municipio.estado.uf;
      //enderecos.logradouro.cep;
      //enderecos.municipio.estado.nome;
      parar();
    } 
    
    
    fonteContaCredor    = Dados.contabilidade.v1.contasBancariasCredores;
    camposContaCredor   = "padrao,conta(numero,digito,tipo),conta.banco(numeroBanco,nome),conta.agencia(numeroAgencia,digitoAgencia,nome)"
    criterioContaCredor = "credor.id = $idCredor and padrao = true"
    
    if(mostraLog){
      //imprimir camposContaCredor;
      //imprimir criterioContaCredor;
    }
    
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
    
    fonteTelefoneCredor    = Dados.contabilidade.v1.telefones;
    camposTelefoneCredor   = "tipo,numero,principal,credor.id"
    criterioTelefoneCredor = "credor.id = $idCredor and (principal = true or principal is null)"
    
    if(mostraLog){ imprimir "criterioTelefoneCredor: $criterioTelefoneCredor" }
    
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
  //especificacaoLiquidacao = liquidacao.especificacao;
  
  se(liquidacao.empenho.recursoVinculo.recurso.tipo == "ORDINARIO"){
    fonteRecursoEmpenho = "Ordinário"
  }senao{
    fonteRecursoEmpenho = "Vinculado"
  }
  
  // DADOS DA RETENÇÃO
  chave = [id: ""+liquidacao.id];
  se(mapaRetencaoLiquidacao[chave]){
    totalRetencao = mapaRetencaoLiquidacao[chave].totalRetencao;
    itensRetencao = mapaRetencaoLiquidacao[chave].itensRetencao;
  }senao{
    totalRetencao = 0.0;
    itensRetencao = "";
  }
  
  valorGeral = (valorLiquidacao - valorAnulacaoLiquidacao)
  liquidoPagar = (valorLiquidacao - (totalRetencao + valorAnulacaoLiquidacao))
  
  // DADOS DO VENCIMENTO
  itensVencimentos = dataLiquidacao;
  
  chave = [id: ""+liquidacao.id];
  se(mapaVencimentos[chave]){
    itensVencimentos = mapaVencimentos[chave].itensVencimentos;
  }
  
  // DADOS DO CONTRATOS
  se(liquidacao.empenho.identificador != "CONTRATO"){
    contrato = liquidacao.empenho.processoAdministrativo.numeroContratacao + "/" + liquidacao.empenho.processoAdministrativo.anoContratacao;
    se(contrato == "0/0"){contrato = "";}
    modalidadeLicitacao = liquidacao.empenho.processoAdministrativo.modalidade;
    numeroContrato      = liquidacao.empenho.processoAdministrativo.numeroProcesso  + "/" + liquidacao.empenho.processoAdministrativo.anoProcesso;
    se(numeroContrato == "0/0"){numeroContrato = "";}
    
    numeroAnoContrato = liquidacao.empenho.processoAdministrativo.contrato.numeroContratacao  + "/" + liquidacao.empenho.processoAdministrativo.contrato.anoContratacao;
    se(numeroAnoContrato == "0/0"){numeroAnoContrato = "";}
    
    fundamentoLegal = "";
  }senao{
    contrato = "";
    se(contrato == "0/0"){contrato = "";}
    modalidadeLicitacao = "";
    numeroContrato      = "";
    numeroAnoContrato   = liquidacao.empenho.contrato.numeroContratacao + "/" + liquidacao.empenho.contrato.anoContratacao;
    fundamentoLegal     = "";     
  }
  
  /* Gera dados customizados */
  numeroDespesa = 0;
  numeroLicitacao = "";
  modalidade = "";
  numeroProcesso = "";
  dataProcesso = "";
  numeroContrato = "";
  aditivoContrato = "";
  valorTotalComprovantes = 0.0;
  listaComprovantes = [];
  
 
  numeroDespesa = liquidacao.empenho.despesa.numero;
  
  se(liquidacao.empenho.identificador == "PROCESSO"){
  	dadosContratEmpenho = getDadosContratacaoEmpenho(liquidacao.empenho.id);
    numeroLicitacao = dadosContratEmpenho.numeroLicitacao;
    modalidade = dadosContratEmpenho.modalidadeLicitacao;
    numeroProcesso = dadosContratEmpenho.numeroProcAdmFormatado;
    dataProcesso = dadosContratEmpenho.dataHomologProcAdm;
    numeroContrato = dadosContratEmpenho.numeroContratFormatado;
    aditivoContrato = dadosContratEmpenho.aditivoOrigemSolFornec;
  }
  
  listaComprovantes = Dados.contabilidade.v1
  .comprovantesLiquidacoes
  .busca(criterio: "liquidacao.id = $liquidacao.id",
         campos: "comprovanteVinculo(valor, comprovante(tipo(descricao), numero, serie, data))")
  .collect{ it -> [
  	tipoDocumento: it.comprovanteVinculo.comprovante.tipo.descricao,
    numero: it.comprovanteVinculo.comprovante.numero,
    serie: it.comprovanteVinculo.comprovante.serie,
    emissao: it.comprovanteVinculo.comprovante.data,
    valor: it.comprovanteVinculo.valor
  ]}
  
  percorrer(listaComprovantes){ comp ->
    valorTotalComprovantes += comp.valor;
  }
  
  if(mostraLog){
    //imprimir "----------------------------"  
    //imprimir "tipoEmpenho: $tipoEmpenho"
    //imprimir "numeroOrgao: $numeroOrgao"
    //imprimir "descricaoOrgao: $descricaoOrgao"
    //imprimir "numeroUnidade: $numeroUnidade"
    //imprimir "descricaoUnidade: $descricaoUnidade"
    //imprimir "numeroFuncional: $numeroFuncional"
    //imprimir "descricaoFuncional: $descricaoFuncional"
    //imprimir "numeroProjAtiv: $numeroProjAtiv"
    //imprimir "descricaoProjAtiv: $descricaoProjAtiv"
    //imprimir "numeroNaturezaDespesa: $numeroNaturezaDespesa"
    //imprimir "descricaoNaturezaDespesa: $descricaoNaturezaDespesa"
    //imprimir "numeroRecurso: $numeroRecurso"
    //imprimir "descricaoRecurso: $descricaoRecurso"
    //imprimir "numeroEmpenho: $numeroEmpenho"
    //imprimir "valorEmpenho: $valorEmpenho"
    //imprimir "valorAnulacaoEmpenho: $valorAnulacaoEmpenho"
    //imprimir "totalA: $totalA"
    //imprimir "numeroLiquidacao: $numeroLiquidacao"
    //imprimir "dataLiquidacao: $dataLiquidacao"
    //imprimir "valorLiquidacao: $valorLiquidacao"
    //imprimir "valorAnulacaoLiquidacao: $valorAnulacaoLiquidacao"
    //imprimir "valorLiquidacoesAnteriores: $valorLiquidacoesAnteriores"
    //imprimir "totalB: $totalB"
    //imprimir "totalAB: $totalAB" 
    //imprimir "nomeCredor: $nomeCredor" 
    //imprimir "enderecoCredor: $enderecoCredor"
    //imprimir "cpfCnpjCredor: $cpfCnpjCredor" 
    //imprimir "cidadeCredor: $cidadeCredor" 
    //imprimir "ufCredor: $ufCredor" 
    
    //imprimir "banco: $banco"
    //imprimir "agencia: $agencia"
    //imprimir "conta: $conta"
    //imprimir "tipoConta: $tipoConta"
    //imprimir "telefone: $telefone"
    
    //imprimir "inscricaoEstadualCredor: $inscricaoEstadualCredor" 
    //imprimir "especificacaoLiquidacao: $especificacaoLiquidacao"
    //imprimir "fonteRecursoEmpenho: $fonteRecursoEmpenho"
    //imprimir "valorGeral: $valorGeral"
    //imprimir "fundamentoLegal: $fundamentoLegal"
    //imprimir "modalidadeLicitacao: $modalidadeLicitacao" 
    //imprimir "contrato: $contrato" 
    //imprimir "numeroContrato: $numeroContrato"
    //imprimir "numeroAnoContrato: $numeroAnoContrato"
    //imprimir "totalRetencao: $totalRetencao"
    //imprimir "itensRetencao : $itensRetencao" 
    imprimir "itensVencimentos: $itensVencimentos"
    //imprimir "liquidoPagar: $liquidoPagar"
    
    imprimir "numeroDespesa: $numeroDespesa (${numeroDespesa.getClass()})"
    imprimir "numeroLicitacao: $numeroLicitacao (${numeroLicitacao.getClass()})"
    imprimir "modalidade: $modalidade (${modalidade.getClass()})"
    imprimir "numeroProcesso: $numeroProcesso (${numeroProcesso.getClass()})"
    imprimir "dataProcesso: $dataProcesso (${dataProcesso.getClass()})"
    imprimir "numeroContrato: $numeroContrato (${numeroContrato.getClass()})"
    imprimir "aditivoContrato: $aditivoContrato (${aditivoContrato.getClass()})"
    imprimir "valorTotalComprovantes: $valorTotalComprovantes (${valorTotalComprovantes.getClass()})"
    imprimir "listaComprovantes: $listaComprovantes (${listaComprovantes.getClass()})"
    
    imprimir "----------------------------"
  }
  
  
  // inserindo linha dentro da fonte dinamica
  fonte.inserirLinha([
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
    numeroRecurso : numeroRecurso,
    descricaoRecurso : descricaoRecurso,
    numeroEmpenho : numeroEmpenho,
    valorEmpenho : valorEmpenho,
    valorAnulacaoEmpenho : valorAnulacaoEmpenho,
    totalA : totalA,
    numeroLiquidacao : numeroLiquidacao,
    dataLiquidacao : dataLiquidacao,
    valorLiquidacao : valorLiquidacao,
    valorAnulacaoLiquidacao : valorAnulacaoLiquidacao,
    valorLiquidacoesAnteriores : valorLiquidacoesAnteriores,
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
    especificacaoLiquidacao : especificacaoLiquidacao,
    fonteRecursoEmpenho : fonteRecursoEmpenho,
    valorGeral : valorGeral,
    fundamentoLegal : fundamentoLegal,
    modalidadeLicitacao : modalidadeLicitacao,
    contrato : contrato,
    numeroContrato : numeroContrato,
    numeroAnoContrato : numeroAnoContrato,
    listaAssinaturas : listaAssinaturas,
    totalRetencao : totalRetencao ,
    itensRetencao : itensRetencao,
    itensVencimentos : itensVencimentos,
    liquidoPagar : liquidoPagar,
    /* Campos Customizados */    
    numeroDespesa: numeroDespesa,
    numeroLicitacao: numeroLicitacao,
    modalidade: modalidade,
    numeroProcesso: numeroProcesso,
    dataProcesso: dataProcesso,
    numeroContrato: numeroContrato,
    aditivoContrato: aditivoContrato,
    valorTotalComprovantes: valorTotalComprovantes,
    listaComprovantes:listaComprovantes
  ]); 
}

// retornar fonte de dados
retornar fonte

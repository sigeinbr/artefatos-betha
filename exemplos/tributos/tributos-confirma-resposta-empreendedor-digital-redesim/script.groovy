//Variaveis
servicoApi = 'confirmaRespostaOrgao';
dataInicialRegistrado = Datas.formatar(parametros?.dataInicial?.valor, 'yyyy-MM-dd HH:mm:ss'); 
idServico = 900;
Fonte_Tributos = Dados.tributos.v2 ;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
controle = fdControle.busca(criterio:"servico = " + idServico, primeiro: true);
imprimir controle;
controleId = controle?.id?:0;
dhUltimoRegistro = Datas.formatar(controle?.dhUltimaIntegracao,'yyyy-MM-dd HH:mm:ss');
se(controleId == 0) {
  dhUltimoRegistro = dataInicialRegistrado ;
} 

//Tabelas auxiliares
fonteTabelasAuxiliares = Fonte_Tributos.tabelasAuxiliares;
filtroTabelasAuxiliares = "descricao = 'Configurações REDESIM (Empreendedor Digital)'"
dadosTabelasAuxiliares = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliares, primeiro:true )
fonteRegistros = Fonte_Tributos.tabelaAuxiliar.registros;
dadosRegistros = fonteRegistros.busca(parametros:["codigoTabelaAuxiliar":dadosTabelasAuxiliares.codigoTabelaAuxiliar], primeiro:true)
link =  dadosRegistros.campo6?:nulo;
urlApi =  dadosRegistros.campo1;
accessKeyIdApi =  dadosRegistros.campo2;
secretAccessKeyApi =  dadosRegistros.campo3;
emiteCidadaoWeb = dadosRegistros.campo7;


//Busca economicos alterados 
fdEconomicos = Dados.cidadaoweb.v1.economicosCw;
retorno = fdEconomicos.busca(criterio:"dhOperacao > '" + dhUltimoRegistro + "'", ordenacao: "dhOperacao,id");

percorrer (retorno) { itemEconomico ->
  idEconomicos = itemEconomico.id;
  cpfCnpjEconomico = itemEconomico.pessoa.cnpj?:itemEconomico.pessoa.cpf;
  identificador = nulo;

  //Busca dados gerenciador de econômicos  
  fonteGerenciador = Dados.empresas.v1.gerenciador;
  filtroGerenciador = "parecer = 'DEFERIDO' and cpfCnpj = '$cpfCnpjEconomico'"
  dadosGerenciador = fonteGerenciador.busca(criterio: filtroGerenciador)
  
  percorrer (dadosGerenciador) { itemGerenciador ->
    se (itemGerenciador.cnpjEconomico == cpfCnpjEconomico) {
      percorrer(itemGerenciador.camposAdicionais){ ecoCampos ->
        se(ecoCampos.campoAdicional.titulo == 'Identificador'){
          identificador = ecoCampos.vlCampo;
        }
      }
      
    }      
  }

  numeroAlvara  = nulo;
  observacao    = nulo;
  dataExpedicao = nulo;
  dataValidade  = nulo; 
  /*Utilizar somente quanto emissão for efetuada pelo Tributos Cloud */
  se(emiteCidadaoWeb != 'Sim'){
    fonteDocumentos = Dados.tributos.v2.documentos;
    filtroDocumentos = "cancelado = false and natureza = 'ALVARA' and idEconomico = $idEconomicos and tipoReferente = 'ECONOMICOS'"
    dadosDocumentos = fonteDocumentos.busca(criterio: filtroDocumentos, ordenacao: "dtEmissao desc", primeiro: true)
    numeroAlvara  = dadosDocumentos.nroDocumento != 0 ? dadosDocumentos.nroDocumento: nulo; 
    observacao 	  = dadosDocumentos.informacoesComplementares?:nulo;
    dataExpedicao = Datas.formatar(dadosDocumentos.dtEmissao, "yyyyMMdd") != "18000101" ? Datas.formatar(dadosDocumentos.dtEmissao, "yyyyMMdd"): nulo;
    dataValidade  = Datas.formatar(dadosDocumentos.dtValidade,"yyyyMMdd") != "18000101" ? Datas.formatar(dadosDocumentos.dtValidade,"yyyyMMdd"): nulo; 
          
  }
  
  conteudo = [
    accessKeyId : accessKeyIdApi,
    secretAccessKey : secretAccessKeyApi,
    identificador : identificador,
    cnpj : cpfCnpjEconomico,
    codSituacao : 'D',
    numeroInscricao : idEconomicos,
    numeroAlvara : numeroAlvara,
    numeroLicenca : null,
    observacao : observacao,
    link : link,
    arquivoPDF : null,
    dataExpedicao : dataExpedicao,
    dataValidade : dataValidade
  ];
  
  
  se(identificador) {
  imprimir conteudo;  
  listaArquivosResposta = Http.servico(urlApi + servicoApi)
    .cabecalho('Content-Type', 'application/json')
    .aceitarTipoMidia('application/json').POST(conteudo)
  registroRetorno = listaArquivosResposta.json();
  
  
  imprimir registroRetorno;
 
  se(registroRetorno.codigoRetornoWSEnum == 'OK'){
    dhUltimoRegistro = Datas.formatar(Datas.hoje(),'yyyy-MM-dd HH:mm:ss');
    controleAtualizado = [
      id: controleId,
      servico: idServico,
      dhUltimaIntegracao: dhUltimoRegistro
    ];
    controle = fdControle.atualiza(conteudo: controleAtualizado);
  }
  
  }senao{
    imprimir 'Sem dados para confirmar com a REDESIM'
  }
  
};
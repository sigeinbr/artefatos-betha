Fonte_Tributos = Dados.tributos.v2 ;
fonteLogradouros = Fonte_Tributos.logradouros
fonteBairros = Fonte_Tributos.bairros
fonteMunicipios = Fonte_Tributos.municipios;

BRASIL = 105;

idIdentificador  = parametros.identificador?.valor;
se(idIdentificador > 0){
  servicoApi = 'recuperaEstabelecimentoPorIdentificador';
  maximoRegistrosApi = 1;
  versaoApi = '2.8';
} senao{
  servicoApi = 'recuperaEstabelecimentos';
  maximoRegistrosApi = 3;
  versaoApi = '2.11';
  idIdentificador = nulo;
}
executaServico =  importar 'executa_servico';
retornoRedesim = executaServico.retornaRegistro(servicoApi,maximoRegistrosApi,versaoApi,idIdentificador);
imprimir retornoRedesim

if(retornoRedesim.registro.status == "NOK"){
  suspender retornoRedesim.registro.mensagem
}

dadosEmpresaRedesim = retornoRedesim.registro.registrosRedesim.registroRedesim ;

// Usuários a serem notificados
usuariosNotificacao = retornoRedesim.usuariosNotificar
notificacoes = []

/*---- Verifica se existe cadastro de campos adicionais para o gerenciador de econômicos --------*/
inconsistenciasGerais = [] ;
filtroAgrupamentos = "cadastro = 'GERENCIADOR_ECONOMICOS'"
dadosAgrupamentos = Fonte_Tributos.agrupamentos.busca(criterio: filtroAgrupamentos,primeiro:true)
se(!dadosAgrupamentos.id){
  inconsistenciasGerais << 'O REDESIM necessita de campos adicionais para dados complementares, por favor execute o script : [Tributos] Cria campos adicionais REDESIM(Empreendedor Digital) !';
}

/*------ Funções  ----*/

//Data
formatarData = { dataString ->
  return  dataString && !dataString.vazio() ? (dataString.subTexto(0, 4) + '-' + dataString.subTexto(4, 2) + '-' + dataString.subTexto(6, 2)) : nulo
}

notifica = { mensagem, usuarios ->
  if(!contextoExecucao.execucaoAgendada){
    usuarios = usuario.id
  }else{
    usuarios = usuarios.replaceAll("\\s","").split(',')
  }
  if(mensagem){
    Notificacao
      .nova(mensagem)
      .para(usuarios)
      .enviar();
  }
}

funcionalidade = "Gerenciador de Econômicos"

//Logradouro
validaLogradouro = {solicitacao, municipio, cadastro, tipo, descricao ->
  if(descricao == nulo || descricao == ""){
    return "[$funcionalidade] Não foi informado o logradouro para o $cadastro. Solicitação: $solicitacao"
  }else{
     String descricaoStr = descricao.toString()
    String tipoStr = tipo.toString()
    String municipioIdStr = municipio.id.toString()

// Use as strings convertidas no filtro
    filtroLogradouros = Criterio.onde('nome').igual(descricaoStr)
                        .e('tipoLogradouroDescricao').igual(tipoStr)
                        .e('municipioId').igual(municipioIdStr)
    dadosLogradouros = fonteLogradouros.busca(criterio: filtroLogradouros).size()

    if(dadosLogradouros == 0){
      return "[$funcionalidade] Não existe logradouro cadastrado para o $cadastro, com o nome \"$descricao\" do tipo \"$tipo\" no município \"$municipio.nome\". Solicitação: $solicitacao"
    }else{
      if(dadosLogradouros > 1){
        return "[$funcionalidade] Existe mais de um logradouro cadastrado para o $cadastro, com o nome \"$descricao\"  do tipo \"$tipo\" no município \"$municipio.nome\". Solicitação: $solicitacao"
      }else{
        return
      }
    }
  }
}

//Bairro
validaBairro = {solicitacao, municipio, cadastro, descricao ->
  if(descricao == nulo || descricao == ""){
    return "[$funcionalidade] Não foi informado o bairro para o $cadastro. Solicitação: $solicitacao"
  }else{
    filtroBairros = "nome = '$descricao' and municipioId = '$municipio.id'"
    dadosBairros = fonteBairros.busca(criterio: filtroBairros).size()

    if(dadosBairros == 0){
      return "[$funcionalidade] Não existe bairro cadastrado para o $cadastro, com o nome \"$descricao\" para o município \"$municipio.nome\". Solicitação: $solicitacao"
    }else{
      if(dadosBairros > 1){
        return "[$funcionalidade] Existe mais de um bairro cadastrado para o $cadastro, com o nome \"$descricao\" para o município \"$municipio.nome\". Solicitação: $solicitacao"
      }else{
        return
      }
    }
  }
}


//Municipio
buscaMunicipio = { siafiMunicipio ->
  imprimir 'siafiMunicipio' + siafiMunicipio ;

  se (siafiMunicipio == nulo) {
  	return "O econômico não possui código Siafi";
  } senao {
      siafi = '98' + Caracteres.repetir("0", 4 - siafiMunicipio.tamanho()) + siafiMunicipio;

      filtroMunicipios = "codigoSIAFI = $siafi"
      imprimir 'filtroMunicipios' + filtroMunicipios;
      dadosMunicipios = fonteMunicipios.busca(criterio: filtroMunicipios, primeiro : true);

      return [
        nome : dadosMunicipios.nome,
        uf : dadosMunicipios.estado.uf,
        id : dadosMunicipios.id
      ];
	}
}

//Tabelas auxiliares
buscaDadosTabelaAux= { nomeTabela,codigoCampo ->
  buscaTabAux = Fonte_Tributos.tabelasAuxiliares.busca(criterio: "descricao = 'Informações complementares REDESIM(Empreendedor Digital)'", primeiro: true);
  codTab = buscaTabAux.codigoTabelaAuxiliar;
  fonteRegistros = Fonte_Tributos.tabelaAuxiliar.registros;
  filtroRegistros = "campo1 = '$codigoCampo' and campo2 = '$nomeTabela' "
  dadosRegistros = fonteRegistros.busca(criterio: filtroRegistros,parametros:["codigoTabelaAuxiliar":codTab],primeiro:true)
  return [
    codTab: codTab,
    campo3: dadosRegistros.campo3,
    campo4: dadosRegistros.campo4
  ];

}

/*---------------------------------------- Dados REDESIM ------------------------------------------------*/

//Percorre os dados retornados da REDESIM
percorrer(dadosEmpresaRedesim) { redSim ->
  inconsistencias = [] ;
  imprimir redSim ;
  atividadesCnaes = [];
  socios = [];
  contador = [];
  tabelaAuxiliares = [];
  camposAdicionais = [];
  percSociedade = 0 ;
  numeroSocios = 0 ;
  numeroSocioComCapitalInformado = 0;
  camposAdicionaisSocios =[];

  codigoViabilidade = redSim.atoAprovado.numeroRedesim;
  identificador = redSim.identificador?:nulo;
  nroProcesso = identificador ;
  se(redSim.dadosRedesim.porte == 'ME'){
    porteEmpresa = 'MICROEMPRESA';
  }senao{
    se(redSim.dadosRedesim.porte == 'EEP') {
      porteEmpresa = 'MICROEMPRESA';
    }senao{
      porteEmpresa = 'NAO_CLASSIFICADA';
    }
  }
  nomeSocial = redSim.dadosRedesim.nomeFantasia;
  numeroLogradouro = redSim.dadosRedesim.endereco.numLogradouro;
  cep = redSim.dadosRedesim.endereco.cep;
  complemento = redSim.dadosRedesim.endereco.complemento;

  //Busca tipo de logradouro da REDESIM

  nomeTabela = 'Tipo de Logradouro';
  codigoCampo = redSim.dadosRedesim.endereco?.codTipoLogradouro?:nulo;
  se(codigoCampo){
    dadosTabAuxiliar = buscaDadosTabelaAux(nomeTabela,codigoCampo);
    tipoLogradouro = Caracteres.capitaliza(dadosTabAuxiliar.campo3);
  }


  nomeLogradouro = redSim.dadosRedesim.endereco.logradouro;
  nomeBairro = redSim.dadosRedesim.endereco.bairro

  se(redSim.dadosRedesim.cnpj){
    tipoPessoaEconomico= 'JURIDICA';
  }senao{
    tipoPessoaEconomico= 'FISICA';
  }

  nome = redSim.dadosRedesim.nomeEmpresarial;
  cpfCnpj = redSim.dadosRedesim.cnpj;
  inscricaoEstadual = redSim.dadosRedesim.nuInscricaoEstadual?:nulo ;

  //Busca municipio Tributos Cloud
  siafiMunicipio = redSim.dadosRedesim.endereco.codMunicipio
  dadosMunicipio = buscaMunicipio(siafiMunicipio);
  nomeMunicipio = dadosMunicipio.nome;
  estadoMunicipio = dadosMunicipio.uf;

  se (redSim.dadosRedesim.codPais == BRASIL) {
  	 //Faz validação do logradouro
 	 notificacoes << validaLogradouro(codigoViabilidade, dadosMunicipio, "Econômico", tipoLogradouro, nomeLogradouro)

 	 //Faz validação do bairro
     notificacoes << validaBairro(codigoViabilidade, dadosMunicipio, "Econômico", nomeBairro)
  }


  //Busca natureza juridica
  se(redSim.dadosRedesim.codNaturezaJuridica){
    codigoNaturezaJuridica = redSim.dadosRedesim.codNaturezaJuridica;
    fonteNaturezasJuridicas = Fonte_Tributos.naturezasJuridicas;
    filtroNaturezasJuridicas = "id = $codigoNaturezaJuridica"
    dadosNaturezasJuridicas = fonteNaturezasJuridicas.busca(criterio: filtroNaturezasJuridicas, primeiro:true)
    descricaoNaturezaJuridica = dadosNaturezasJuridicas.descricao;
  }
  dataAberturaEstabelecimento = formatarData(redSim.dadosRedesim.dataAberturaEstabelecimento);
  processoSituacao = identificador;
  numeroRedesim = redSim.atoAprovado?.numeroRedesim?:'Não informado';
  reciboRedesim = redSim.atoAprovado?.numeroRecibo?:'Não informado';
  tipoOrgao = redSim.tipoOrgaoRegistro?.descricao?:'Sem Informaçao';
  obsSituacao = 'Empresa inserida via integração com a Redesim - Código de solicitação (gerenciador) : ' + numeroRedesim + ' e ' + ' recibo Redesim : ' + reciboRedesim;
  observacoesGerenciador = obsSituacao + '  Orgão de registro: ' + tipoOrgao ;
  capitalSocial = redSim.dadosRedesim.capitalSocial?:'0';
  capitalSocial = Numeros.numero(capitalSocial);

  //Busca atividades
  principal = 'SIM';
  codigo = redSim.dadosRedesim.atividadesEconomica.cnaeFiscal.codigo;
  fonteCnaes = Fonte_Tributos.cnaes;
  filtroCnaes = "codigoCnae = '$codigo'"
  dadosCnaes = fonteCnaes.busca(criterio: filtroCnaes, primeiro:true)
  descricaoAtividades = dadosCnaes.descricao;

  atividadesCnaes << [
    cnae : [
      codigo : codigo,
      descricao: descricaoAtividades
    ],
    principal : principal
  ]

  cnaeSecundaria = redSim.dadosRedesim.atividadesEconomica.cnaesSecundarias?.cnaeSecundaria;

  se(cnaeSecundaria){
    percorrer(cnaeSecundaria){ ativSec ->
      codigo = ativSec.codigo;
      fonteCnaes = Fonte_Tributos.cnaes;
      filtroCnaes = "codigoCnae = '$codigo'"
      dadosCnaes = fonteCnaes.busca(criterio: filtroCnaes, primeiro:true)
      descricaoAtividades = dadosCnaes.descricao;

      atividadesCnaes << [
        cnae : [
          codigo : codigo,
          descricao: descricaoAtividades
        ],
        principal : 'NAO'
      ]
    }
  }

  //Busca sócios
  percorrer (redSim.dadosRedesim.socios.socio){contaSocios ->
    numeroSocios++;
    valorCapitalSocial = contaSocios.capitalSocialSocio?:nulo;
    se(valorCapitalSocial){
      numeroSocioComCapitalInformado++ ;
    }

  }

  //Busca sócios
  percorrer (redSim.dadosRedesim.socios.socio){listaSocios ->
    valorCapitalSocial = listaSocios.capitalSocialSocio?:nulo;
    dataNascimentoSocios = formatarData(listaSocios.dataNascimento?:nulo);

    camposAdicionaisSocios << [
                                nomeSocioCampoAdicional: listaSocios.nome,
                                dataNascimentoSocios:dataNascimentoSocios
                              ];

    se(valorCapitalSocial && (numeroSocios == numeroSocioComCapitalInformado) && capitalSocial > 0 ){
      percSociedade = (Numeros.numero(valorCapitalSocial)*100)/ capitalSocial;
    }senao{
      percSociedade = 100/numeroSocios;
    }

    se(listaSocios.identificadorTipoSocio == 'PF'){
      tipoPessoa  = 'FISICA';
    }senao{
      tipoPessoa  = 'JURIDICA';
    }

    //Busca muncipios sócios
    siafiMunicipio = listaSocios.enderecoSocio.codMunicipio;

    se (siafiMunicipio != nulo) {
        dadosMunicipioSocios = buscaMunicipio(siafiMunicipio);
		nomeMunicipioSocios = dadosMunicipioSocios.nome;
     	estadoMunicipioSocios = dadosMunicipioSocios.uf;
    } senao {
    	dadosMunicipioSocios  = nulo;
		nomeMunicipioSocios   = nulo;
     	estadoMunicipioSocios = nulo;

        listaSocios.enderecoSocio.numLogradouro = redSim.dadosRedesim.endereco.numLogradouro;
        listaSocios.enderecoSocio.cep = redSim.dadosRedesim.endereco.cep;
        tipoLogradouroSocios = tipoLogradouro;
        listaSocios.enderecoSocio.logradouro = nomeLogradouro;
        listaSocios.enderecoSocio.bairro = redSim.dadosRedesim.endereco.bairro;
        nomeMunicipioSocios = nomeMunicipio;
        estadoMunicipioSocios = estadoMunicipio;
    }

    //Busca tipo de logradouro
    nomeTabela = 'Tipo de Logradouro';
    codigoCampo = listaSocios.enderecoSocio?.codTipoLogradouro?:nulo;

    se(codigoCampo){
      dadosTabAuxiliar = buscaDadosTabelaAux(nomeTabela,codigoCampo);
      tipoLogradouroSocios = Caracteres.capitaliza(dadosTabAuxiliar.campo3);
    }senao{
      tipoLogradouroSocios = nulo;
    }

 	se (redSim.dadosRedesim.codPais == BRASIL) {
  	 //Faz validação do logradouro
   	 notificacoes << validaLogradouro(codigoViabilidade, dadosMunicipioSocios, "Sócio", tipoLogradouroSocios, listaSocios.enderecoSocio.logradouro)

 	 //Faz validação do bairro
     notificacoes << validaBairro(codigoViabilidade, dadosMunicipioSocios, "Sócio", listaSocios.enderecoSocio.bairro)
    }

    //Cria lista sócios
    socios <<   [
      pessoa : [
        tipoPessoa: tipoPessoa,
        nome      : listaSocios.nome,
        cpfCnpj   : listaSocios.cnpjCpfSocio,
        nroRg     : listaSocios.identidade,
        endereco  : [
          numero : listaSocios.enderecoSocio.numLogradouro,
          cep : listaSocios.enderecoSocio.cep ,
          complemento : listaSocios.enderecoSocio.complemento,
          logradouro : [
            tipoLogradouro : tipoLogradouroSocios,
            nome : listaSocios.enderecoSocio.logradouro
          ],
          bairro : [
            nome : listaSocios.enderecoSocio.bairro
          ],
          municipio : [
            nome: nomeMunicipioSocios,
            uf : estadoMunicipioSocios
          ]
        ]
      ],
      percSociedade : percSociedade,
      dtInclusao    : formatarData(listaSocios.dataInclusao)
    ]
  }


  //Busca contador
  se(redSim.dadosRedesim.contador) {
    nomeMunicipioContador = nulo;
    estadoMunicipioContador = nulo;
    enderecoContador = nulo;
    se(redSim?.dadosRedesim?.contador?.endereco?.codMunicipio){
      siafiMunicipio =  redSim.dadosRedesim.contador.endereco.codMunicipio ;
      dadosMunicipioContador = buscaMunicipio(siafiMunicipio);

      //Tipo de logradouro do contador
      nomeTabela = 'Tipo de Logradouro';
      codigoCampo = redSim.dadosRedesim.contador.endereco?.codTipoLogradouro?:nulo;
      se(codigoCampo){
        dadosTabAuxiliar = buscaDadosTabelaAux(nomeTabela,codigoCampo);
        tipoLogradouroContador = Caracteres.capitaliza(dadosTabAuxiliar.campo3);
      }senao{
        tipoLogradouroContador = nulo;
      }

      //Faz validação do logradouro
      notificacoes << validaLogradouro(codigoViabilidade, dadosMunicipioContador, "Contador", tipoLogradouroContador, redSim.dadosRedesim.contador.endereco.logradouro)

      //Faz validação do bairro
      notificacoes << validaBairro(codigoViabilidade, dadosMunicipioContador, "Contador", redSim.dadosRedesim.contador.endereco.bairro)


      enderecoContador = [
        numero : redSim.dadosRedesim.contador.endereco.numLogradouro,
        cep : redSim.dadosRedesim.contador.endereco.cep ,
        complemento : redSim.dadosRedesim.contador.endereco.complemento,
        logradouro : [
          tipoLogradouro : tipoLogradouroContador,
          nome : redSim.dadosRedesim.contador.endereco.logradouro
        ],
        bairro : [
          nome : redSim.dadosRedesim.contador.endereco.bairro
        ],
        municipio : [
          nome: dadosMunicipioContador.nome,
          uf : dadosMunicipioContador.uf
        ]
      ]
    }

    cpfCnpjContador = redSim.dadosRedesim.contador.cnpjCpf;
    VerificacpfCNPJ = Caracteres.tamanho(cpfCnpjContador);

    se( VerificacpfCNPJ <= 11) {
      tipoPessoaContador  = 'FISICA';
      nomeContador = redSim.dadosRedesim.contador.nome;
      rgContador = redSim.dadosRedesim.contador?.identidade?:nulo;
    }senao{
      tipoPessoaContador  = 'JURIDICA';
      nomeContador = redSim.dadosRedesim.contador.nomeEmpresaContabil;
      rgContador = nulo;
    }
    nomeContador =  redSim.dadosRedesim.contador?.nome?:'Não Informado';
    contador =
      [
        pessoa: [
          tipoPessoa: tipoPessoaContador,
          nome      : nomeContador,
          cpfCnpj   : cpfCnpjContador,
          nroRg     : rgContador ,
          endereco  : enderecoContador
        ],
        nroCrc: redSim.dadosRedesim.contador.crc
      ]
  }

  //Busca eventos
  percorrer (redSim.eventos.evento){ eventoRedesim ->
    nomeTabela = 'Evento';
    codigoCampo = eventoRedesim.codEvento?:nulo;
    se(codigoCampo) {
      dadosTabAuxiliar = buscaDadosTabelaAux(nomeTabela,codigoCampo);
      codTabAuxiliar = dadosTabAuxiliar.codTab;
      codigoCampo = dadosTabAuxiliar.campo4;
      tabelaAuxiliares << [
        idTabela: codTabAuxiliar,
        valores: [
          codigoCampo
        ]
      ]
    }
  }

  //Busca dados Simples Nacional
  opcaoSimplesNacional =  redSim.dadosRedesim.opcaoSimplesNacional?:nulo;
  opcaoMEI =  redSim.dadosRedesim.opcaoSimei?:nulo;
  verificaPeriodoSimples = redSim.dadosRedesim.periodosSimplesNacional?.periodo?:0;
  verificaPeriodoMei = redSim.dadosRedesim.periodosMei?.periodo?:0
  dataExclusaoMEI = '';
  dataInclusaoMEI = '';
  dataInclusaoSimplesNacional= '';
  dataExclusaoSimplesNacional = '';

  imprimir 'verificaPeriodoMei :  ' + verificaPeriodoMei;

  se(verificaPeriodoSimples != 0 )  {
    percorrer (redSim.dadosRedesim.periodosSimplesNacional.periodo){  dataInExSimples ->
      dataInclusaoSimplesNacional = dataInExSimples.dataInclusao?:nulo;
      dataExclusaoSimplesNacional = dataInExSimples.dataExclusao?:nulo;
    }
  }
  se(verificaPeriodoMei != 0){
    percorrer(redSim.dadosRedesim.periodosMei.periodo){  dataInExMEI ->
      dataInclusaoMEI = dataInExMEI.dataInclusao?:nulo;
      dataExclusaoMEI = dataInExMEI.dataExclusao?:nulo;
    }
  }

  se(opcaoSimplesNacional){
    se(opcaoSimplesNacional == 'S'){
      opcaoSimplesNacional = 'Sim' ;
      se(dataInclusaoSimplesNacional ){
        titulo = "Data Inclusão Simples Nacional";
        dhCampoSn = formatarData(dataInclusaoSimplesNacional);
      }
    } senao {
      opcaoSimplesNacional = 'Não' ;
      se(dataExclusaoSimplesNacional){
        titulo = "Data Exclusão Simples Nacional";
        dhCampoSn = formatarData(dataExclusaoSimplesNacional)
      }
    }

    //--Campo adicional Opção do Simples
    camposAdicionais << [
      campoAdicional:[
        titulo:'Optante Simples Nacional ?',
        tipo:'AREA_TEXTO'
      ],
      texto:opcaoSimplesNacional
    ];
    se(verificaPeriodoSimples != 0){
      camposAdicionais << [
        campoAdicional:[
          titulo: titulo,
          tipo:'DATA'
        ],
        dhCampo:dhCampoSn
      ];
    }
  }
  //--Campo adicional Opção do MEI

  se(opcaoMEI)   {
    se(opcaoMEI == 'S'){
      opcaoMEI = 'Sim' ;
      se(dataInclusaoMEI){
        titulo = "Data Inclusão MEI";
        dhCampoMEI = formatarData(dataInclusaoMEI);
      }
    } senao {
      opcaoMEI = 'Não' ;
      se(dataExclusaoMEI){
        titulo = "Data Exclusão MEI";
        dhCampoMEI = formatarData(dataExclusaoMEI);
      }
    }
    camposAdicionais << [
      campoAdicional:[
        titulo:'Opção MEI ?',
        tipo:'AREA_TEXTO'
      ],
      texto:opcaoMEI

    ];
    se(verificaPeriodoMei != 0){
      camposAdicionais << [
        campoAdicional:[
          titulo: titulo,
          tipo:'DATA'
        ],
        dhCampo:dhCampoMEI
      ];

    }
  }
  //--Campo adicional objeto social
  objetoSocial = redSim.dadosRedesim.atividadesEconomica.objetoSocial?:nulo;

  se(objetoSocial){
    camposAdicionais <<  [
      campoAdicional:[
        titulo:'Descrição do Objeto Social',
        tipo:'TEXTO'
      ],
      texto:objetoSocial
    ];
  }

  //--Campo adicional da área da edificação
  areaEdificacao =  redSim.dadosRedesim.areaTotalEdificacao?:nulo;

  se(areaEdificacao){
    camposAdicionais <<  [
      campoAdicional:[
        titulo:'Área total da edificação',
        tipo:'NUMERICO'
      ],
      vlCampo: areaEdificacao
    ];
  }

  //--Campo adicional da área utilizada
  areaUtilizada =  redSim.dadosRedesim.areaTotalUtilizada?:nulo;

  se(areaUtilizada){
    camposAdicionais <<  [
      campoAdicional:[
        titulo:'Área utilizada',
        tipo:'NUMERICO'
      ],
      vlCampo: areaUtilizada
    ]
  }

  //--Campos adicionais informações do responsável
  //Nome responsável
  nomeResponsavel = redSim.dadosRedesim.responsavelPeranteCnpj?.nomeResponsavel?:nulo;
  se(nomeResponsavel){
    camposAdicionais <<  [
      campoAdicional:[
        titulo:'Nome do responsável perante o CNPJ',
        tipo:'AREA_TEXTO'
      ],
      texto:nomeResponsavel
    ];
    //CPF responsável
    camposAdicionais <<  [
      campoAdicional:[
        titulo:'CPF do responsável',
        tipo:'CPF'
      ],
      texto:redSim.dadosRedesim.responsavelPeranteCnpj?.cpfResponsavel?:nulo
    ];


    //Qualificação responsável
    nomeTabela = 'Qualificação Responsável';
    codigoCampo = redSim.dadosRedesim.responsavelPeranteCnpj?.codQualificResponsavel?:nulo;
    se(codigoCampo){
      dadosTabAuxiliar = buscaDadosTabelaAux(nomeTabela,codigoCampo);
      qualificacaoResponsavel =   dadosTabAuxiliar.campo3;
      camposAdicionais <<  [
        campoAdicional:[
          titulo:'Qualificação Responsável',
          tipo:'AREA_TEXTO'
        ],
        texto:qualificacaoResponsavel
      ];

    }


    //Endereço responsável
    siafiMunicipio = redSim.dadosRedesim.responsavelPeranteCnpj?.enderecoResponsavel?.codMunicipio?:nulo;
    se(siafiMunicipio){
      dadosMunicipioResponsavel = buscaMunicipio(siafiMunicipio);
      nomeMunicipioResponsavel = ' ' + dadosMunicipioResponsavel.nome + ' - ' + dadosMunicipioResponsavel.uf + ', ' ;
      logradouroResponsavel = (redSim.dadosRedesim?.responsavelPeranteCnpj?.enderecoResponsavel?.codTipoLogradouro ?: ' ') + (redSim.dadosRedesim?.responsavelPeranteCnpj?.enderecoResponsavel?.logradouro ?: ' ') + ' - ';

      bairroResponsavel = ' ' + (redSim.dadosRedesim?.responsavelPeranteCnpj?.enderecoResponsavel?.bairro ?: '') + ',  ' ;

      cepResponsavel = (redSim.dadosRedesim?.responsavelPeranteCnpj?.enderecoResponsavel?.cep ?: '');
      se(cepResponsavel){
        cepResponsavel = (cepResponsavel.subTexto(0, 5) + '-' + cepResponsavel.subTexto(5, 3));
      }
      enderecoResponsavel = logradouroResponsavel + bairroResponsavel + nomeMunicipioResponsavel + cepResponsavel ;
      camposAdicionais <<  [
        campoAdicional:[
          titulo:'Endereço Responsável',
          tipo:'AREA_TEXTO'
        ],
        texto:enderecoResponsavel
      ];

    }
    //Contato responsável
    verificaContato = redSim.dadosRedesim?.responsavelPeranteCnpj?.contato?:nulo;

    telefone1Responsavel = redSim.dadosRedesim?.responsavelPeranteCnpj?.contato?.telefone1?:' ';
    dddTelefone1 = redSim.dadosRedesim?.responsavelPeranteCnpj?.contato?.dddTelefone1?:nulo;
    se(dddTelefone1){
      contatoResponsavelTel1 = ' Tel/Cel 1 : (' + dddTelefone1 + ') ' + telefone1Responsavel;
    }senao{
      contatoResponsavelTel1 = ' ' ;
    }

    telefone2Responsavel = redSim.dadosRedesim?.responsavelPeranteCnpj?.contato?.telefone2?:' ';
    dddTelefone2 = redSim.dadosRedesim?.responsavelPeranteCnpj?.contato?.dddTelefone2?:nulo;
    se(dddTelefone2){
      contatoResponsavelTel2 = ' Tel/Cel 2 : (' + dddTelefone2 + ') ' + telefone2Responsavel ;
    }senao{
      contatoResponsavelTel2 = ' ' ;
    }

    correioEletronicoResponsavel = redSim.dadosRedesim?.responsavelPeranteCnpj?.contato?.correioEletronico?:nulo;
    se(correioEletronicoResponsavel){
      contatoResponsavelEmail = ' Email : ' + correioEletronicoResponsavel ;
    }senao{
      contatoResponsavelEmail = ' ' ;
    }

    contatoResponsavel = contatoResponsavelTel1  +contatoResponsavelTel2 + contatoResponsavelEmail ;
    se(verificaContato){
      camposAdicionais <<  [
        campoAdicional:[
          titulo:'Contato',
          tipo:'AREA_TEXTO'
        ],
        texto:contatoResponsavel
      ];

    }

  }

  //Contato empresa
  verificaContatoEmpresa = redSim.dadosRedesim?.contato?:nulo;
  se(verificaContatoEmpresa){
    telefone1Empresa = redSim.dadosRedesim.contato?.telefone1?:' ';
    dddTelefone1 = redSim.dadosRedesim.contato?.dddTelefone1?:nulo;
    se(dddTelefone1){
      contatoEmpresaTel1 = ' Tel/Cel 1 : (' + dddTelefone1 + ') ' + telefone1Empresa;
    }senao{
      contatoEmpresaTel1 = ' ' ;
    }

    telefone2Empresa = redSim.dadosRedesim.contato?.telefone2?:' ';
    dddTelefone2 = redSim.dadosRedesim.contato?.dddTelefone2?:nulo;
    se(dddTelefone2){
      contatoEmpresaTel2 = ' Tel/Cel 2 : (' + dddTelefone2 + ') ' + telefone2Empresa ;
    }senao{
      contatoEmpresaTel2 = ' ' ;
    }

    correioEletronicoEmpresa = redSim.dadosRedesim.contato?.correioEletronico?:' ';

    se(correioEletronicoEmpresa != ' '){
      contatoEmpresaEmail = '  Email : ' + correioEletronicoEmpresa ;
    }senao{
      contatoEmpresaEmail = ' ' ;
    }

    contatoEmpresa = contatoEmpresaTel1  +contatoEmpresaTel2 + contatoEmpresaEmail ;
    camposAdicionais <<  [
      campoAdicional:[
        titulo:'Contato Empresa',
        tipo:'AREA_TEXTO'
      ],
      texto:contatoEmpresa
    ];

  }

  percorrer (camposAdicionaisSocios){ criaCampoSocio ->
  //Nome sócio
    camposAdicionais <<  [
      campoAdicional:[
        titulo:'Nome do sócio',
        tipo:'AREA_TEXTO'
      ],
      texto:criaCampoSocio.nomeSocioCampoAdicional
    ];


  //Data nascimento sócio
       camposAdicionais << [
        campoAdicional:[
          titulo: 'Data de nascimento do sócio',
          tipo:'DATA'
        ],
        dhCampo:criaCampoSocio.dataNascimentoSocios
      ];

  };

  //--Campo adicional do identificador
  se(nroProcesso){
    camposAdicionais <<  [
      campoAdicional:[
        titulo:'Identificador',
        tipo:'NUMERICO'
      ],
      vlCampo: nroProcesso
    ]
  }

  //Cria conteudo para fonte de dados
  registro = [
    codigoViabilidade: codigoViabilidade,
    nroProcesso :nroProcesso,
    situacao: "AGUARDANDO_ANALISE",
    observacoes : observacoesGerenciador,
    economico : [
      regimeCobrancaIss: 'HOMOLOGADO',
      porteEmpresa : porteEmpresa,
      inscricaoEstadual : inscricaoEstadual,
      nomeSocial : nomeSocial,
      numero : numeroLogradouro,
      cep : cep,
      complemento : complemento,
      logradouro : [
        tipoLogradouro : tipoLogradouro,
        nome :nomeLogradouro
      ],
      bairro : [
        nome : nomeBairro
      ],
      municipio : [
        nome: nomeMunicipio,
        uf : estadoMunicipio
      ],
      pessoa : [
        tipoPessoa: tipoPessoaEconomico,
        nome : nome,
        cpfCnpj : cpfCnpj ,
        endereco : [
          numero : numeroLogradouro,
          cep : cep ,
          complemento : complemento,
          logradouro : [
            tipoLogradouro : tipoLogradouro,
            nome :nomeLogradouro
          ],
          bairro : [
            nome : nomeBairro
          ],
          municipio : [
            nome: nomeMunicipio,
            uf : estadoMunicipio
          ]
        ]
      ],
      naturezaJuridica : [
        codigo : codigoNaturezaJuridica,
        descricao: descricaoNaturezaJuridica
      ],
      logradouro : [
        tipoLogradouro: tipoLogradouro,
        nome : nomeLogradouro
      ],
      bairro : [
        nome: nomeBairro
      ],
      municipio : [
        nome: nomeMunicipio,
        uf  : estadoMunicipio
      ],
      situacao : [
        situacao: "ATIVADO",
        data: dataAberturaEstabelecimento,
        nroProcesso: processoSituacao,
        observacoes: obsSituacao
      ],
      atividades : atividadesCnaes,
      socios : (socios && socios[0]) ? socios : nulo,
      contador : contador?:nulo
    ],
    averbacao : [
      nroProcesso: nroProcesso,
      averbacao: observacoesGerenciador
    ],

    tabelasAuxiliares: tabelaAuxiliares?:nulo,
    camposAdicionais: camposAdicionais?:nulo
  ]

  //Verifica se há inconsistências a serem exibidas
  if(inconsistencias){
    registro << [inconsistencias: inconsistencias.unique().join("\n")]
  }

  imprimir 'registro : ' + registro;
  // Insere os dados na fonte
  imprimir  retorno = Dados.empresas.v1.gerenciador.cria(conteudo : registro);
  servicoApi = 'informaRecebimento';
  maximoRegistrosApi = nulo ;
  versaoApi = nulo;
  imprimir servicoApi + '======' + identificador;
  se(retorno.processando == false && !retorno.inconsistencias ){
    retornoInformaRecebimento = executaServico.retornaRegistro(servicoApi,maximoRegistrosApi,versaoApi,identificador);
    imprimir 'retornoInformaRecebimento : ' + retornoInformaRecebimento;
  }

  notificacoes = notificacoes.unique() - null
  notificacoes.each{ mensagem ->
    notifica(mensagem, usuariosNotificacao)
    imprimir mensagem
  }
}

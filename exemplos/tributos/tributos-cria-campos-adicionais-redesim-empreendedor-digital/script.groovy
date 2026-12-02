Fonte_Tributos = Dados.tributos.v2 ;
fonteTabelasAuxiliares = Fonte_Tributos.tabelasAuxiliares;
filtroTabelasAuxiliares = "descricao = 'Configurações REDESIM (Empreendedor Digital)'";
dadosTabelasAuxiliares = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliares, primeiro:true );
buscaIdTabAux = Fonte_Tributos.tabelasAuxiliares.busca(criterio: "descricao = 'Informações complementares REDESIM(Empreendedor Digital)'", primeiro: true);
idTabAuxiliarGerenciador = buscaIdTabAux.id;
criaCamposAdicionais =  importar 'postsl';

/*Verifica se existe token informado */
se (!dadosTabelasAuxiliares.codigoTabelaAuxiliar ) {
  Scripts.configuracao_redesim_ed.executar();
  suspender("Informe as credenciais na tabela Configurações REDESIM (Empreendedor Digital) localizada em 'Cadastro Gerais'. ");
}


/*Busca credenciais api*/
fonteRegistros = Fonte_Tributos.tabelaAuxiliar.registros;
dadosRegistros = fonteRegistros.busca(parametros:["codigoTabelaAuxiliar":dadosTabelasAuxiliares.codigoTabelaAuxiliar], primeiro:true)
tokenAtualiza = "Bearer" + '  ' + dadosRegistros.campo5;


/*Cria campos adicionais para REDESIM*/


//Simples Nacional
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'AREA_TEXTO',
    maxDigitos: 3,
    itemPai: nulo,
    titulo: 'Optante Simples Nacional ?'
   
    ] 
  ]
];

servicoAtualiza = 'camposAdicionais';
retorno = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

percorrer (retorno ){ idCampoAdicionalPai ->
simplesCampoAdicionalPai = idCampoAdicionalPai.idGerado ;
}


//-- Data de inclusão do Simples Nacional 
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'DATA',
    formato:'dd/mm/yy',  
    itemPai: nulo,
    titulo: 'Data Inclusão Simples Nacional'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

percorrer (enviar ){ idCampoAdicionalInclusaoSn ->
idDataInclusaoCampoAdicional = idCampoAdicionalInclusaoSn.idGerado ;
}

//-- Data de exclusao do Simples Nacional 
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'DATA',
    formato:'dd/mm/yy',  
    itemPai: nulo,
    titulo: 'Data Exclusão Simples Nacional'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

percorrer (enviar ){ idCampoAdicionalExclusaoSn ->
idDataExclusaoCampoAdicional = idCampoAdicionalExclusaoSn.idGerado ;
}


//MEI
campoAdicionalPai = 0;
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'AREA_TEXTO',
    maxDigitos: 3,
    itemPai: nulo,
    titulo: 'Opção MEI ?'
   
    ] 
  ]
];

servicoAtualiza = 'camposAdicionais';
retornoMEI = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

percorrer (retornoMEI ){ idMeiCampoAdicionalPai ->
meiCampoAdicionalPai = idMeiCampoAdicionalPai.idGerado ;
}

//-- Data de inclusão do MEI
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'DATA',
    formato:'dd/mm/yy',  
    itemPai: nulo,
    titulo: 'Data Inclusão MEI'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

percorrer (enviar ){ idCampoAdicionalInclusaoMei ->
idDataInclusaoCampoAdicionalMei = idCampoAdicionalInclusaoMei.idGerado ;
}


//-- Data de exclusao do MEI
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'DATA',
    formato:'dd/mm/yy',  
    itemPai: nulo,
    titulo: 'Data Exclusão MEI'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

percorrer (enviar ){ idCampoAdicionalExclusaoMei ->
idDataExclusaoCampoAdicionalMei = idCampoAdicionalExclusaoMei.idGerado ;
}


//--Objeto social
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'TEXTO',
    maxDigitos: 3000,
    itemPai: nulo,
    titulo: 'Descrição do Objeto Social'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ objetoSocial ->
idObjetoSocial = objetoSocial.idGerado ;
}

//--Área Edificada
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    formato:'DECIMAL',  
    tipo: 'NUMERICO',
    maxCasasDecimais: 2,
    maxDigitos: 9,  
    itemPai: nulo,
    titulo: 'Área total da edificação'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ areaEdificacao ->
idAreaEdificacao = areaEdificacao.idGerado ;
}

//--Área Unificada
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    formato:'DECIMAL',  
    tipo: 'NUMERICO',
    maxCasasDecimais: 2,
    maxDigitos: 9,  
    itemPai: nulo,
    titulo: 'Área utilizada'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ areaUnificada ->
idAreaUnificada = areaUnificada.idGerado ;
}

//--Nome Responsavel 
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'AREA_TEXTO',
    maxDigitos: 150,
    itemPai: nulo,
    titulo: 'Nome do responsável perante o CNPJ'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ nomeResponsavel ->
idNomeResponsavel = nomeResponsavel.idGerado ;
}

//--CPF Responsável
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'CPF',
    itemPai: nulo,
    titulo: 'CPF do responsável'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ cpfResponsavel ->
idCpfResponsavel = cpfResponsavel.idGerado ;
}

//--Qualificação Responsavel 
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'AREA_TEXTO',
    maxDigitos: 200,
    itemPai: nulo,
    titulo: 'Qualificação Responsável'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ qualificacaoResponsavel ->
idQualificacaoResponsavel = qualificacaoResponsavel.idGerado ;
}

//--Endereço Responsavel 
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'AREA_TEXTO',
    maxDigitos: 300,
    itemPai: nulo,
    titulo: 'Endereço Responsável'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ enderecoResponsavel ->
idEnderecoResponsavel = enderecoResponsavel.idGerado ;
}

//--Contato Responsavel 
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'AREA_TEXTO',
    maxDigitos: 200,
    itemPai: nulo,
    titulo: 'Contato'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ contatoResponsavel ->
idContatoResponsavel = contatoResponsavel.idGerado ;
}

//--Contato Empresa 
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'AREA_TEXTO',
    maxDigitos: 200,
    itemPai: nulo,
    titulo: 'Contato Empresa'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ contatoEmpresa ->
idContatoEmpresa = contatoEmpresa.idGerado ;
}

//Indentificador
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
      ajudaCampo: "Exclusivo para utilização da REDESIM",
      desabilitado: 'NAO',
      anoInicial: 2022,
      cadastro: 'GERENCIADOR_ECONOMICOS',
      itemPai: nulo,
      formato:'INTEIRO',
      tipo: 'NUMERICO',
      titulo: 'Identificador'
   
    ]
  ]
];


enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ identificadorEmpresa ->
idIdentificadorEmpresa = identificadorEmpresa.idGerado ;
}

//-- Nome do sócio 
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'AREA_TEXTO',
    maxDigitos: 300,
    itemPai: nulo,
    titulo: 'Nome do sócio'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ nomeSocio ->
idNomeSocio = nomeSocio.idGerado ;
}

//-- Data de nascimento do sócio
json = [
  [
    idIntegracao: 'redesim',
    camposAdicionais: [
    anoInicial: 2022,
    desabilitado: 'NAO',  
    cadastro: 'GERENCIADOR_ECONOMICOS',
    tipo: 'DATA',
    formato:'dd/mm/yy',  
    itemPai: nulo,
    titulo: 'Data de nascimento do sócio'
   
    ] 
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ campoAdicionalDataNascimentoSocio ->
idCampoAdicionalDataNascimentoSocio = campoAdicionalDataNascimentoSocio.idGerado ;
}

//Agrupamento
servicoAtualiza = 'agrupamentos';
json = [
  [
    idIntegracao: 'redesimAgrupamento',
    agrupamentos: [
      cadastro: 'GERENCIADOR_ECONOMICOS',
      descricao: 'Gerenciador de Econômicos',
      desativado: "NAO"
   ]
 ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ idAgrupamento ->
AgrupamentoId = idAgrupamento.idGerado ;
}

//Campos adicionais  Simples Nacional -> Agrupamentos
servicoAtualiza = 'agrupamentosCamposAdicionais';

//--Opções Simples Nacional
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: simplesCampoAdicionalPai,
      ordemApresentacao: 1
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

//--Data inclusao Simples Nacional 
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idDataInclusaoCampoAdicional,
      ordemApresentacao: 2
      
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);


//--Data exclusão Simples Nacional 
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idDataExclusaoCampoAdicional,
      ordemApresentacao: 3
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);


//Campos adicionais  MEI -> Agrupamentos

//--Opções do MEI
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: meiCampoAdicionalPai,
      ordemApresentacao: 4
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

//-- Data inclusão MEI
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idDataInclusaoCampoAdicionalMei,
      ordemApresentacao: 5
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

//-- Data exclusão MEI
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idDataExclusaoCampoAdicionalMei,
      ordemApresentacao: 6
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

//--Objeto Social

json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idObjetoSocial,
      ordemApresentacao: 7
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

//--Area Edificada
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idAreaEdificacao,
      ordemApresentacao: 8
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

//--Area Utilizada
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idAreaUnificada,
      ordemApresentacao: 9
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

//--Nome Responsável 
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idNomeResponsavel ,
      ordemApresentacao: 10
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

//--CPF Responsável 
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idCpfResponsavel,
      ordemApresentacao: 11
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);




//--Qualificaçao Responsável 
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idQualificacaoResponsavel,
      ordemApresentacao: 13
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

//--Endereço Responsável 
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idEnderecoResponsavel,
      ordemApresentacao: 14
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

//--Contato Responsável
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idContatoResponsavel,
      ordemApresentacao: 15
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);

//--Contato Empresa
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idContatoEmpresa,
      ordemApresentacao: 16
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);


//--Nome sócio 
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idNomeSocio ,
      ordemApresentacao: 12
    ]
  ]
];

//--Data nascimento sócio 
json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idCampoAdicionalDataNascimentoSocio,
      ordemApresentacao: 17
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);



//-- Identificador Empresa

json = [
  [
    idIntegracao: 'camposAgrupamentos',
    agrupamentosCamposAdicionais: [
      idAgrupamentos: AgrupamentoId,
      idCamposAdicionais: idIdentificadorEmpresa,
      ordemApresentacao: 0
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);



//Configuração junta comercial 
servicoAtualiza = 'configJuntaComercial';
json =[
  [
    idIntegracao: 'configJunta',
    configJuntaComercial: [
      funcionalidadesJuntaComercial: 'GERENCIADOR_DADOS_EMPRESA',
      tipoInteracaoEnviar: 'WEBSERVICE',
      tipoInteracaoReceber: 'WEBSERVICE'
    ]
  ]
];

enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);
percorrer (enviar ){ idConfiguracaoTabela ->
configuracaoTabelaId = idConfiguracaoTabela.idGerado ;
}

// Configuração junta comercial -> Tabelas auxiliares 
servicoAtualiza = 'configJuntaComerTabela';
json = [
 [
    idIntegracao: 'configJuntaTabela',
    configJuntaComerTabela: [
      idConfigJuntaComercial: configuracaoTabelaId,
      idTabelaAuxiliar: idTabAuxiliarGerenciador
    ]
  ]
];
enviar  = criaCamposAdicionais.registrar(tokenAtualiza,json,servicoAtualiza);






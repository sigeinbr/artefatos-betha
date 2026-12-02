fonteTributos = Dados.tributos.v2;

fonteEconomicos              = fonteTributos.economicos;
fonteTelefones               = fonteTributos.contribuinte.telefones;
fonteContribuintes           = fonteTributos.contribuintes;
fonteContadores              = fonteTributos.contadores;
fonteAtividades              = fonteTributos.economico.atividades;
fonteServicos                = fonteTributos.economico.servicos;
fonteEnderecoCorrespondencia = fonteTributos.enderecoCorrespondencia;
fonteSocios                  = fonteTributos.contribuinte.socios;

enumerador = importar "enumerador";
util = importar "utilitarios_v2";

esquema = [
  // Campos adicionais do econômico
  campoAdicionais : Esquema.lista(
    Esquema.objeto([
      chave: Esquema.caracter
    ])
  ),
  porteEmpresa : Esquema.caracter,
  //--------------------------------------
  dtInicioAtivi: Esquema.data,
  cadastro : Esquema.caracter,
  nome   : Esquema.caracter,
  cpfCnpj : Esquema.caracter,
  rgInscri : Esquema.caracter,
  natJuridica : Esquema.caracter,
  tipo : Esquema.caracter,
  situacaoEco : Esquema.caracter,
  codProprie : Esquema.caracter,
  contNroCrc : Esquema.caracter,
  contNomeFantasia : Esquema.caracter,
  inscrMuniAnte : Esquema.caracter,
  telefone : Esquema.caracter,
  email : Esquema.caracter,
  codigoImovel : Esquema.caracter,
  // Endereço
  ecoRua : Esquema.caracter,
  ecoNum : Esquema.caracter,
  ecoBairro : Esquema.caracter,
  ecoCep : Esquema.caracter,
  ecoCidade : Esquema.caracter,
  // Endereço de correspondência
  coRua : Esquema.caracter,
  coNum : Esquema.caracter,
  coBairro : Esquema.caracter,
  coCep : Esquema.caracter,
  coCidade : Esquema.caracter,
  ativPrincDescr : Esquema.caracter,
  ativPrincCodi  : Esquema.caracter,
  atividades: Esquema.lista(Esquema.objeto([
    descricao: Esquema.caracter,
    codAtiv  : Esquema.caracter
  ])),
  servPrincDescr : Esquema.caracter,
  servPrincCodi  : Esquema.caracter,
  servicos: Esquema.lista(Esquema.objeto([
    descricao: Esquema.caracter,
    codAtiv  : Esquema.caracter
  ])),
  socios : Esquema.lista(Esquema.objeto([
    nome_socio: Esquema.caracter,
    situacao_socio  : Esquema.caracter
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

//-------------- Início da elaboração dos filtros --------------------

// Data base - Início
criterioEconomicosdtInicioAtividade = "";
se (parametros.dataBase?.valor) {
  paramDataBaseCampos = Datas.formatar(parametros.dataBase?.valor, "yyyy-MM-dd");
  paramDataBase = Datas.formatar(parametros.dataBase?.valor, "yyyy-MM-dd'T'HH:mm:ss");
} senao {
  paramDataBaseCampos = Datas.formatar(Datas.hoje(), "yyyy-MM-dd");
  paramDataBase = Datas.formatar(Datas.hoje(), "yyyy-MM-dd'T'HH:mm:ss");
}
criterioEconomicosdtInicioAtividade =  "economico.dtInicioAtividadeString <= '" + paramDataBase + "'";
// Data base - Fim

demaisCriterios = "";

// Contribuintes - Início
se (parametros?.contribuintes?.selecionados?.size() > 0) {
  demaisCriterios += " and contribuinte.id in ("+ parametros?.contribuintes?.selecionados.join(",").replace("'","") +")";
}
// Contribuintes - Fim

// Econômicos - Início
filtrosDeEconomico = [];
se (parametros?.economicos?.selecionados?.size() > 0) {
  economicos = parametros?.economicos?.selecionados;
  economicosUnicos = [];
  intervalosDeEconomicos = [];
  expressoes = [];
  percorrer (economicos) { i ->
    i = "" + i;
    se (Numeros.ehNumero(i)) {
      economicosUnicos.add(i);
    } senao {
      intervalo = i.split('-');
      intervalosDeEconomicos.add("(codigo >= " + intervalo[0] + " and codigo <= " + intervalo[1] + ")");
    }
  }
  se (economicosUnicos.size() > 0 ) {
    expressoes.add("id in (" + economicosUnicos.join(",") +")");
  }
  se (intervalosDeEconomicos.size() > 0) {
    expressoes.add("(" + intervalosDeEconomicos.join(" or ") +")");
  }
  
  filtrosDeEconomico.add( "(${expressoes.join(' or ')} )");
  se (filtrosDeEconomico.size() > 0) {
    demaisCriterios += " and ";
    demaisCriterios += filtrosDeEconomico.join(" and ");
  }
}
// Econômicos - Fim

// Situação do econômico - Início
parametroSituacao = nulo;
se (parametros.situacao?.valor) {
  parametroSituacao = parametros.situacao?.valor.split(',').collect { item -> "'$item'" }.join(',');
  demaisCriterios += " and situacao in ("+ parametroSituacao +")";
}
// Situação do econômico - Fim

// Porte da empresa - Início
parametroPorteEmpresa = nulo;
se (parametros.porteEmpresa?.valor) {
  parametroPorteEmpresa = parametros.porteEmpresa?.valor.split(',').collect { item -> "'$item'" }.join(',');
  demaisCriterios += " and porteEmpresa in ("+ parametroPorteEmpresa +")";
}
// Porte da empresa - Fim

// Opção do simples nacional - Início
se (parametros?.optanteSimples?.selecionado?.valor) {
  demaisCriterios += " and optanteSimples = '"+ parametros.optanteSimples.selecionado.valor + "' "
}
// Opção do simples nacional - Fim

// Classificação de atividades - Início
parametroClassificacao = "";
se (parametros.classificacoesAtividades?.selecionados?.size() > 0) {
  parametroClassificacao = parametros.classificacoesAtividades?.selecionados.collect { item -> "'$item'" }.join(',');
  demaisCriterios += " and classificacaoAtividade in ("+ parametroClassificacao +") "
}
// Classificação de atividades - Fim

// Bairros - Início
se (parametros.bairros?.selecionados?.size() > 0) {
  demaisCriterios += " and bairro.id in ("+ parametros.bairros.selecionados.join(",").replace("'","") +") ";
}
// Bairros - Fim

// Logradouros - Início
se (parametros.logradouros?.selecionados?.size() > 0) {
  demaisCriterios += " and logradouro.id in ("+ parametros.logradouros.selecionados.join(",").replace("'","") +") "
}
// Logradouros - Fim

// Atividades CNAE (Principal ou Secundária) - Início
criterioAtividades = '';
se (parametros?.atividadesCnaesPrincipais?.selecionados?.size() > 0) {
  criterioAtividades += " and cnaePrincipal in ("+ parametros.atividadesCnaesPrincipais.selecionados.join(",").replace("'","") +")";
}
se (parametros?.atividadesCnaesSecundarias?.selecionados?.size() > 0) {
  se (criterioAtividades != '') {
    criterioAtividades += " or cnaeSecundaria in ("+ parametros.atividadesCnaesSecundarias.selecionados.join(",").replace("'","") +")";
  } senao {
    criterioAtividades += " and cnaeSecundaria in ("+ parametros.atividadesCnaesSecundarias.selecionados.join(",").replace("'","") +")";
  }
}
demaisCriterios += criterioAtividades;
// Atividades CNAE (Principal ou Secundária) - Fim

// Lista de serviços (Principal ou Secundária) - Início
criterioServicos = '';
se (parametros?.atividadesListaServicosPrincipais?.selecionados?.size() > 0) {
  criterioServicos += " and listaServicoPrincipal in ("+ parametros.atividadesListaServicosPrincipais.selecionados.join(",").replace("'","") +")";
}
se (parametros?.atividadesListaServicosSecundarios?.selecionados?.size() > 0) {
  se (criterioServicos != '') {
    criterioServicos += " or listaServicoSecundaria in ("+ parametros.atividadesListaServicosSecundarios.selecionados.join(",").replace("'","") +")";
  } senao {
    criterioServicos += " and listaServicoSecundaria in ("+ parametros.atividadesListaServicosSecundarios.selecionados.join(",").replace("'","") +")";
  }
}
demaisCriterios += criterioServicos;
// Lista de serviços (Principal ou Secundária) - Fim

//-------------- Fim da elaboração dos filtros --------------------

criterioBuscaEconomicos = criterioEconomicosdtInicioAtividade + demaisCriterios;
dadosEconomicos = fonteEconomicos.busca(criterio: criterioBuscaEconomicos,ordenacao: "codigo asc");

idContribuinte = 0;
for (eco in dadosEconomicos) {
  idContribuinte = eco.contribuinte.id;
  dtInicioAtivi = eco.dhInicioAtividade;
  cadastro = eco.codigo;
  nome = eco.nome;
  cpfCnpj = eco.contribuinte.cpfCnpj;
  situacaoEco = eco.situacao.descricao;
  codProprie = eco.contribuinte.codigo;
  inscrMuniAnte = '';
  email = eco.contribuinte.email;
  codigoImovel = eco.imovel ? eco.imovel.codigo : '';
  ecoRua = eco.logradouro.nome;
  ecoNum = eco.numero;
  ecoBairro = eco.bairro.nome;
  ecoCep = eco.cep;
  ecoCidade = eco.municipio.nome;
  
  // Buscando as CNAEs(atividades) do econômico
  atividades = [];
  ativPrincDescr = '';
  ativPrincCodi  = '';
  dadosAtividadesEco = fonteAtividades.busca(parametros:["idEconomico":eco.id]);
  percorrer (dadosAtividadesEco) { itemAtividadesEco ->
    se (itemAtividadesEco.principal.valor == 'SIM') {
      ativPrincDescr = item.atividade.descricao;
      ativPrincCodi  = item.atividade.codigoCnae;
    } senao {
      atividades << [
        descricao :  item.atividade.descricao,
        codAtiv   :  item.atividade.codigoCnae 
      ]
    }
  }
    
  // Buscando os serviços do econômico
  servicos = [];
  servPrincDescr = '';
  servPrincCodi  = '';
  dadosServicos = fonteServicos.busca(parametros:["idEconomico":eco.id]);
  percorrer (dadosServicos) { item ->
    se (item.principal.valor == 'SIM') {
      servPrincDescr = item.servico.descricao;
      servPrincCodi  = item.servico.itemLista;
    } senao {
      servicos << [
        descricao :  item.servico.descricao,
        codAtiv   :  item.servico.itemLista
      ]
    }
  }
    
  // Buscando demais informações do contribuinte
  filtroContribuintes = "id = $eco.contribuinte.id";
  dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuintes,primeiro:true);
  porteEmpresa = '';
  natJuridica  = '';
  rgInscri     = '';
  tipoEmpresa  = dadosContribuintes.tipoPessoa.valor;
  se ((dadosContribuintes.tipoPessoa.valor == 'JURIDICA') && (dadosContribuintes.pessoaJuridica != null)) {
    se (enumerador.converter(dadosContribuintes.pessoaJuridica.porteEmpresa).valor != null) {
      porteEmpresa = dadosContribuintes.pessoaJuridica.porteEmpresa.valor;
    }
    natJuridica  = dadosContribuintes.pessoaJuridica.naturezaJuridica.descricao;
    rgInscri     = dadosContribuintes.pessoaJuridica.inscricaoEstadual;
  } senao {
    rgInscri     = dadosContribuintes.pessoaFisicaDocumentos.nroRg;
  }
    
  // Buscando informação do telefone
  dadosTelefones = fonteTelefones.busca(parametros:["idContribuinte":dadosContribuintes.id],primeiro:true);
  telefone = util.formatarTel(dadosTelefones.numero);
    
  // Buscando informação do contador
  filtroContadores = "id = $eco.idContador";
  dadosContadores = fonteContadores.busca(criterio: filtroContadores);
  contNroCrc = "";
  contNomeFantasia = "";
  for(conta in dadosContadores) {
    contNroCrc = conta.nroCrc;
    se (conta.contribuinte.nomeFantasia == '') {
      contNomeFantasia = conta.contribuinte.nome;
    } senao {
      contNomeFantasia = conta.contribuinte.nomeFantasia;
    }
  }
    
  // Buscando informações do endereço de correspondência
  filtroEnderecoCorrespondencia = "id = $eco.id";
  dadosEnderecoCorrespondencia = fonteEnderecoCorrespondencia.busca(criterio: filtroEnderecoCorrespondencia);
  coRua    = "";
  coNum    = "";
  coBairro = "";
  coCep    = "";
  coCidade = "";
  for (co in dadosEnderecoCorrespondencia) {
    coRua    = co.logradouro.nome;
    coNum    = co.numero;
    coBairro = co.bairro.nome;
    coCep    = co.cep;
    coCidade = co.logradouro.municipio.nome;
  }
     
  // Buscando informação dos sócios
  filtroSocios = "dataDesligamento is null";
  dadosSocios = fonteSocios.busca(criterio: filtroSocios, parametros:["idContribuinte":idContribuinte]);
  vet = [];
  socios = [];
  percorrer (dadosSocios) { so ->
    vet = [
      nome_socio : so.socio.nome,
      situacao_socio : so.socio.situacao.descricao
    ]
    socios << vet;
  }
  socios = socios;
  
  camposAdicionaisDoEconomico = util.camposAdicionaisEconomico(eco.id, paramDataBaseCampos);
    
  linha = [
    // Campos adicionais do econômico
    campoAdicionais :camposAdicionaisDoEconomico,
    // -------------------------------
    porteEmpresa  : porteEmpresa,
    dtInicioAtivi : dtInicioAtivi,
    cadastro      : cadastro,
    nome          : nome,
    cpfCnpj       : util.formatacaoCpfCnpj(cpfCnpj),
    rgInscri      : rgInscri,
    natJuridica   : natJuridica,
    tipo          : tipoEmpresa,
    situacaoEco   : situacaoEco,
    codProprie    : codProprie,
    contNroCrc    : contNroCrc,
    contNomeFantasia :contNomeFantasia,
    inscrMuniAnte : inscrMuniAnte,
    telefone      : telefone,
    email         : email,
    codigoImovel  : codigoImovel,
    ecoRua        : ecoRua,
    ecoNum        : ecoNum,
    ecoBairro     : ecoBairro,
    ecoCep        : ecoCep,
    ecoCidade     : ecoCidade,
    coRua         : coRua,
    coNum         : coNum,
    coBairro      : coBairro,
    coCep         : coCep,
    coCidade      : coCidade,
    ativPrincDescr: ativPrincDescr,
    ativPrincCodi : ativPrincCodi,
    atividades    : atividades,
    servPrincDescr: servPrincDescr,
    servPrincCodi : servPrincCodi,
    servicos    : servicos,
    socios : socios
  ];
  
  fonte.inserirLinha(linha);
}

retornar fonte;

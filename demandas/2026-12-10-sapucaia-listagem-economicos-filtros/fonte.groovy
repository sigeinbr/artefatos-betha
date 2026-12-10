fonteTributos = Dados.tributos.v2;
fonteEconomicos = Dados.tributos.v2.economicos;
fonteContribuintes = Dados.tributos.v2.contribuintes;
fonteContribuintesTelefones =  Dados.tributos.v2.contribuinte.telefones;
fonteAtividades = Dados.tributos.v2.economico.atividades;
fonteServicos = Dados.tributos.v2.economico.servicos;
fonteMovimentacoes = Dados.tributos.v2.economicos.movimentacoes;

enumerador = importar "enumerador";

esquema = [
  id: Esquema.numero,
  codigo: Esquema.inteiro,
  idContador : Esquema.caracter,
  nomeFantasia: Esquema.caracter,
  apartamento: Esquema.caracter,
  bloco: Esquema.caracter,
  cep: Esquema.caracter,
  complemento: Esquema.caracter,
  numero: Esquema.caracter,
  situacao : enumerador.esquema,
  regimeCobrancaIss : enumerador.esquema,
  enderecoFormatado : Esquema.caracter,
  numeroTelefone : Esquema.caracter,
  nfseAutorizado : Esquema.caracter,
  nomeContador : Esquema.caracter,
  listMovimentos : Esquema.objeto([
    situacaoMov : Esquema.caracter,
    data : Esquema.caracter,
    codigoProcesso : Esquema.caracter,
    observacao : Esquema.caracter
  ]),
  listAverbacoes : Esquema.objeto([
    codigoProcesso : Esquema.caracter,
    data : Esquema.caracter,
    averbacao : Esquema.caracter
  ]),
  atividade : Esquema.objeto([
    cnae : Esquema.caracter,
    descricaoAtividade : Esquema.caracter
  ]),
  atividadeSecundaria : Esquema.objeto([
    cnae : Esquema.caracter,
    descricaoAtividade : Esquema.caracter
  ]),
  servico : Esquema.objeto([
    itemLista : Esquema.caracter,
    descricaoServico : Esquema.caracter
  ]),
  servicoSecundario : Esquema.objeto([
    itemLista : Esquema.caracter,
    descricaoServico : Esquema.caracter
  ]),
  
  contribuinte : Esquema.objeto([
    idContribuinte: Esquema.numero,
    codigoContribuinte: Esquema.inteiro, 
    nomeContribuinte : Esquema.caracter,
    cpfCnpjContribuinte : Esquema.caracter,
    tipoPessoa : Esquema.caracter,
    situacaoContribuinte : Esquema.caracter
  ]),
  
  bairro: Esquema.objeto([
    nomeBairro: Esquema.caracter
  ]),
  
  condominio: Esquema.objeto([
    nomeCondominio: Esquema.caracter,
    tipoCondominio: Esquema.caracter
  ]), 
  
  distrito: Esquema.objeto([
    nomeDistrito: Esquema.caracter
  ]),  
  
  logradouro: Esquema.objeto([
    tipoLogradouroDescricao: Esquema.caracter,
    tipoLogradouroAbreviatura: Esquema.caracter,
    nomeLogradouro: Esquema.caracter
  ]),
  
  loteamento: Esquema.objeto([
    nomeLoteamento: Esquema.caracter
  ]),
  pessoaJuridica : Esquema.objeto([
    porteEmpresa : enumerador.esquema, 
    optanteSimplesNacional : enumerador.esquema
  ])
]

fonte = Dados.dinamico.v2.novo(esquema);
listDados = []

def mapaSituacao = [
  "ATIVADO":    "Em atividade",
  "INICIO":     "Em atividade",
  "REINICIO":   "Em atividade",
  "REGULAR":    "Em atividade",
  "BAIXADO":    "Baixa das atividades",
  "SUSPENSO":   "Suspensão das atividades",
  "CANCELADO":  "Cancelamento das atividades",
  "PROVISORIO": "Em aberto com alvará provisório",
  "IRREGULAR":  "Irregular"
]
mapaSituacao.default = "Status não definido"

/******************************************************************************************/ 
/*                                  MONTAGEM DOS FILTROS                                  */
/******************************************************************************************/ 
criterioEconomico = '';
criterioAtividades = 'principal = "SIM"';
criterioMovimentos = '';

pAtividadeSecundaria = parametros.atividadeSecundaria.selecionado;
pMovimento = parametros.movimento.selecionado;
pAverbacoes = parametros.averbacoes.selecionado;
dataMovimentacaoInicial = parametros.dataMovimentacaoInicial?.valor?.format("yyyy-MM-dd'T'00:00:00")
dataMovimentacaoFinal = parametros.dataMovimentacaoFinal?.valor?.format("yyyy-MM-dd'T'23:59:59")
periodo = parametros.periodo.selecionado

situacao =  parametros.situacao?.selecionado;

listPeriodo = []

if (situacao) {
  situacao = situacao.toString();
  
  if(dataMovimentacaoInicial && dataMovimentacaoFinal && periodo){
    
    if (situacao == 'INICIO') {
      listPeriodo = ['INICIO', 'REGULAR', 'REINICIO', 'ATIVADO']
    }else{
      listPeriodo = [situacao]
    }
    
  }else{
    
    if (criterioEconomico!='') {
      criterioEconomico += ' and ';
    }
    if (situacao == 'INICIO') {
      criterioEconomico += "situacao in ('INICIO', 'REGULAR', 'REINICIO', 'ATIVADO')";
    } else {
      criterioEconomico += "situacao = '" + parametros.situacao?.selecionado + "'";
    }
    
  }
}

// FUNÇÃO SUSPENDER COM MENSAGEM INFORMATIVA AO USUÁRIO, OBRIGANDO O PREENCHIMENTO DE ALGUNS PARÂMETROS
if((dataMovimentacaoInicial || dataMovimentacaoFinal) && (!periodo || !situacao)){
  suspender("\n[ERRO] - Para utilizar os parâmetros 'Data da Movimentação' é necessário preencher os parâmetros 'Período' e 'Situação'!")
}else if ((dataMovimentacaoInicial || dataMovimentacaoFinal && periodo) && !situacao){
  suspender("\n[ERRO] - Para utilizar os parâmetros 'Data da Movimentação' e 'Período' é necessário preencher o parâmetro 'Situação'!")
}else if (((dataMovimentacaoInicial || dataMovimentacaoFinal) && situacao) && !periodo){
  suspender("\n[ERRO] - Para utilizar os parâmetros 'Data da Movimentação' é necessário preencher os parâmetros 'Período' e 'Situação'!")
}else if (periodo && (!dataMovimentacaoInicial || !dataMovimentacaoFinal || !situacao)){
  suspender("\n[ERRO] - Para utilizar o parâmetro 'Período' é necessário preencher os parâmetros 'Data da Movimentação' e 'Situação'!")
}

// PARÂMETROS
se (pAtividadeSecundaria.toString() == 'SIM'){
  criterioAtividades = ""
}

se (parametros.contador?.selecionado) {
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico +=  "idContador = " + parametros.contador?.selecionado;
}

se (parametros.economicoDe?.valor) {
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico += "codigo >= " + parametros.economicoDe?.valor;
}

se (parametros.economicoAte?.valor) {
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico +=  "codigo <= " + parametros.economicoAte?.valor;
}

se (parametros.idEconomico?.valor) {
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico +=  "id in (" + parametros.idEconomico?.valor + ")";
}

se (parametros.bairro?.valor) {
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico +=  "bairro.id = " + parametros.bairro?.valor;
}

se (parametros.logradouro?.valor) {
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico +=  "logradouro.id = " + parametros.logradouro?.valor;
}

se (parametros.contribuinte?.valor) {
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico +=  "contribuinte.id = " + parametros.contribuinte?.valor;
}

se (parametros.optanteSimples?.selecionado) {
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico +=  "optanteSimples = '" + parametros.optanteSimples?.selecionado + "'";
}

se (parametros.porteEmpresa?.selecionado) {
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico +=  "porteEmpresa = '" + parametros.porteEmpresa?.selecionado + "'";
}

se (parametros.classificacao?.selecionado) {
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico +=  "classificacaoAtividade = '" + parametros.classificacao?.selecionado + "'";
}

se (parametros.cnae.selecionados.valor != [] && (pAtividadeSecundaria.toString() == 'SIM' || !pAtividadeSecundaria)) {
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico +=  "economico.cnae in (${parametros.cnae.selecionados.valor.join(', ')})";
  imprimir 'entrou 1.1'
} senao {
  se (parametros.cnae.selecionados.valor != [] && pAtividadeSecundaria.toString() == 'NAO'){
    se (criterioEconomico!='') {
      criterioEconomico += ' and ';
    }
    criterioEconomico +=  "cnaePrincipal in (${parametros.cnae.selecionados.valor.join(', ')})";
    imprimir 'entrou 2.1'
  }
}

se (parametros.listaServico.selecionados.valor != [] && (pAtividadeSecundaria.toString() == 'SIM' || !pAtividadeSecundaria)) {
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico +=  "economico.listaServico in (${parametros.listaServico.selecionados.valor.join(', ')})";
  imprimir 'entrou 1'
} senao {
  se (parametros.listaServico.selecionados.valor != [] && pAtividadeSecundaria.toString() == 'NAO'){
    se (criterioEconomico!='') {
      criterioEconomico += ' and ';
    }
    criterioEconomico +=  "listaServicoPrincipal in (${parametros.listaServico.selecionados.valor.join(', ')})";
    imprimir 'entrou 2'
  }
}

// [AGENTE] Autorizado a emitir NFS-e (SIM/NAO); sem marcação no cadastro não entra em nenhum dos dois
pNfseAutorizado = parametros.nfseAutorizado?.selecionado?.valor
se (pNfseAutorizado) {
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico += "nfseAutorizado = '${pNfseAutorizado}'"
}

// [AGENTE] Tipo de pessoa do contribuinte (FISICA/JURIDICA); não é filtrável no critério, filtra depois da busca
pTipoPessoa = parametros.tipoPessoa?.selecionado?.valor

regimeISSQN = parametros.regimeISSQN?.selecionado

se (regimeISSQN) {
  regimeISSQN.toString()
  se (criterioEconomico!='') {
    criterioEconomico += ' and ';
  }
  criterioEconomico +=  "regimeCobrancaIss = '$regimeISSQN'"
}


/******************************************************************************************/ 
/*                              Criação do vinculo com o relatório                        */
/******************************************************************************************/ 

//FONTE DE ECONOMICOS
dadosEconomicos = fonteEconomicos.busca(criterio : criterioEconomico, ordenacao: "codigo").collect{ it }

se (pTipoPessoa) {
  dadosEconomicos = dadosEconomicos.findAll{ "${it.contribuinte?.tipoPessoa?.valor}" == "${pTipoPessoa}" }
}

// [AGENTE] Autorizado a emitir NFS-e: a leitura do campo devolve SIM mesmo sem marcação; a marcação real vem pelo critério
mapNfse = [:]
['SIM', 'NAO'].each { valorNfse ->
  criterioNfse = (criterioEconomico != '' ? criterioEconomico + ' and ' : '') + "nfseAutorizado = '${valorNfse}'"
  fonteEconomicos.busca(criterio: criterioNfse, campos: "id").each { mapNfse[it.id.toString()] = valorNfse }
}

mapAverbacoes = [:]
mapMovimentos = [:]
mapSituacaoPeriodo = [:]
criterioMovimentos = ""

if (pMovimento.toString() == 'SIM' || pAverbacoes.toString() == 'SIM'){
  
  if (pMovimento.toString() == 'SIM' && pAverbacoes.toString() == 'SIM'){
    criterioMovimentos = "tipoMovimentacao in ('SITUACAO', 'AVERBACAO')"
  } else if (pMovimento.toString() == 'SIM'){
    criterioMovimentos = "tipoMovimentacao in ('SITUACAO')"
  } else if (pAverbacoes.toString() == 'SIM'){
    criterioMovimentos = "tipoMovimentacao in ('AVERBACAO')"
  }
}

dadosEconomicos.id.collate(100).each{ idEconomicos ->
  
  if(criterioMovimentos.equals("")){
    criterioMovimentacoesAux = "idEconomico in (${idEconomicos.join(', ')})"
  }else{
    criterioMovimentacoesAux = criterioMovimentos + " and idEconomico in (${idEconomicos.join(', ')})"
  }
  
  if (dataMovimentacaoInicial) {
    criterioMovimentacoesAux += " and dhMovimentacao >= '${dataMovimentacaoInicial}'"
  }
  if (dataMovimentacaoFinal) {
    criterioMovimentacoesAux += " and dhMovimentacao <= '${dataMovimentacaoFinal}'"
  }
  imprimir "criterioMovimentacoesAux: " + criterioMovimentacoesAux
  
  dadosMovimentacoes = fonteMovimentacoes.busca(ordenacao: "dhMovimentacao asc", criterio: criterioMovimentacoesAux, campos: "idEconomico, tipoMovimentacao, dhMovimentacao, nroProcesso, descricao, situacao").each { itemMovimentacoes ->
    
    listMovimentos = []
    listAverbacoes = []
    listSituacaoPeriodo = []
    
    dataMovimento = itemMovimentacoes.dhMovimentacao.format("yyyy-MM-dd'T'HH:mm:ss")
    chave = itemMovimentacoes.idEconomico
    
    if (itemMovimentacoes.tipoMovimentacao.valor == 'SITUACAO') {
      
      def codigoDaSituacao = null
      if (itemMovimentacoes.situacao != null) {
        def situacaoString = itemMovimentacoes.situacao.toString()
        def matcher = (situacaoString =~ /valor:([^,\]]+)/)
        if (matcher.find()) {                   
          codigoDaSituacao = matcher[0][1].trim() 
        }
      }
      def descricaoFinal = mapaSituacao[codigoDaSituacao]
      
      if (!mapSituacaoPeriodo[chave]) {
        mapSituacaoPeriodo[chave] = [codigoDaSituacao]
      } else {
        mapSituacaoPeriodo[chave] << [codigoDaSituacao]
      }
      
      if (pMovimento.toString() == 'SIM') {
        listMovimentos << [
          situacaoMov : descricaoFinal, 
          data : itemMovimentacoes.dhMovimentacao.formatar("dd/MM/yyyy"),
          codigoProcesso : itemMovimentacoes.nroProcesso,
          observacao :  itemMovimentacoes.descricao
        ]
        
        if (!mapMovimentos[chave]) {
          mapMovimentos[chave] = [listMovimentos: listMovimentos]
        } else {
          mapMovimentos[chave]['listMovimentos'] << listMovimentos
        }
      }
    }
    
    if (itemMovimentacoes.tipoMovimentacao.valor == 'AVERBACAO') {
      if (pAverbacoes.toString() == 'SIM') {
        listAverbacoes << [
          codigoProcesso : itemMovimentacoes.nroProcesso,
          data : itemMovimentacoes.dhMovimentacao.formatar("dd/MM/yyyy"),
          averbacao : itemMovimentacoes.descricao
        ]
        
        if(!mapAverbacoes[chave]){
          mapAverbacoes[chave] = [listAverbacoes: listAverbacoes]
        }else{
          mapAverbacoes[chave]['listAverbacoes'] << listAverbacoes
        }
      }
    }
  }
}


fonteCamposAdicionais = Dados.tributos.v2.economico.camposAdicionais;

dadosEconomicos.each{ economico ->
  
  chave = economico.id
  
  nomeContador = []
  atividadeSecundaria = []
  servico = []
  atividade = []
  servicoSecundario = []
  
  dadosCamposAdicionais = fonteCamposAdicionais.busca(campos: "opcoesIds, opcoes, vlCampo, dhCampo, texto, dtBase, areaTexto, idEconomico, id, campoAdicional(id, titulo)", parametros:["idEconomico": economico.id]).each{ itemCamposAdicionais ->
    
    //imprimir itemCamposAdicionais
    
  }
  
  if(dataMovimentacaoInicial && dataMovimentacaoFinal && periodo){
    periodo = periodo.toString();
    economicoValido = false
  }
  
  // CONDICIONAL CRIADA PARA VALIDAR SE A MOVIMENTAÇÃO ATENDE A NECESSIDADE DOS PARÂMETROS INFORMADOS
  if(mapSituacaoPeriodo[chave]){
    
    mapSituacaoPeriodo[chave] = mapSituacaoPeriodo[chave].flatten()
    
    ultimaSituacao = mapSituacaoPeriodo.get(chave)[-1]
    listSituacaoPeriodo = mapSituacaoPeriodo[chave]
    
    if(periodo == 'NOPERIODO'){
      listPeriodo.findAll{ item -> 
        if(item in listSituacaoPeriodo){
          economicoValido = true
        }     
      }
    }else{
      listPeriodo.findAll{ item -> 
        if(item in ultimaSituacao){
          economicoValido = true
        }     
      }
    }
  }
  
  if(dataMovimentacaoInicial && dataMovimentacaoFinal && periodo){
    if(!economicoValido){
      return
    }
  }
  
  // FONTE PARA LOCALIZAR TELEFONE
  listaContribuintesTelefones = fonteContribuintesTelefones.busca(criterio : 'principal = "SIM"' , parametros : [idContribuinte : economico.contribuinte.id], primeiro : true);
  numeroTelefone = listaContribuintesTelefones.numero;
  
  // FONTE DAS ATIVIDADES DO ECONOMICO
  atividadeFinded = fonteAtividades.busca(criterio: criterioAtividades, campos: "principal, atividade(codigoCnae, descricao)", parametros : [idEconomico  : economico.id]).each { itemAtividade ->
    
    if(itemAtividade.principal.valor == 'SIM'){
      atividade << [
        cnae : itemAtividade.atividade.codigoCnae,
        descricaoAtividade : itemAtividade?.atividade?.descricao
      ];
    }else{
      atividadeSecundaria << [
        cnae : itemAtividade.atividade.codigoCnae,
        descricaoAtividade : itemAtividade?.atividade?.descricao
      ];
    }
  }
  
  // FONTE DE SERVICOS DO ECONOMICO
  servicoFinded = fonteServicos.busca(criterio: criterioAtividades, campos: "principal, servico(itemLista, descricao)", parametros : [idEconomico  : economico.id]).each { itemServicos ->
    
    if(itemServicos.principal.valor == 'SIM'){
      servico << [
        itemLista : itemServicos?.servico?.itemLista,
        descricaoServico : itemServicos?.servico?.descricao
      ];
    }else{
      servicoSecundario << [
        itemLista : itemServicos?.servico?.itemLista,
        descricaoServico : itemServicos?.servico?.descricao
      ];
    }
    
  }
  
  // FONTE PARA LOCALIZAR CONTADOR PADRÃO DO ECONOMICO
  contador = fonteContribuintes.busca(criterio : 'id = ' + economico.idContador, campos: "nome", primeiro : true);
  nomeContador = [
    nomeContador : contador?.nome
  ]; 
  
  // FONTE DADOS OPTANTE SIMPLES
  pessoaCNPJ = fonteContribuintes.busca(criterio : 'id = ' + economico.contribuinte.id, primeiro : true);
  pessoaJuridica = [
    porteEmpresa : enumerador.converter(pessoaCNPJ?.pessoaJuridica?.porteEmpresa),
    optanteSimplesNacional : enumerador.converter(pessoaCNPJ?.pessoaJuridica?.optanteSimples)
  ];
  
  
  // ALIMENTAR FONTE
  linha = [
    id : economico.id,
    nomeFantasia : economico.nomeFantasia,
    codigo: economico.codigo,
    idContador : economico.idContador,
    apartamento: economico.apartamento,
    bloco: economico.bloco,
    situacao : enumerador.converter(economico.situacao),
    regimeCobrancaIss : enumerador.converter(economico.regimeCobrancaIss),
    cep: economico.cep,
    enderecoFormatado : economico.enderecoFormatado,
    complemento: economico.complemento,
    numero: economico.numero,
    contribuinte: [
      idContribuinte: economico.contribuinte.id,
      codigoContribuinte: economico.contribuinte.codigo, 
      nomeContribuinte : economico.contribuinte.nome,
      cpfCnpjContribuinte : economico.contribuinte.cpfCnpj,
      tipoPessoa : economico.contribuinte.tipoPessoa,
      situacaoContribuinte : economico.contribuinte.situacao
    ],
    bairro: [
      nomeBairro: economico.bairro.nome
    ],
    condominio: [
      nomeCondominio: economico.condominio.nome,
      tipoCondominio: economico.condominio.tipoCondominio
    ],
    distrito : [
      nomeDistrito: economico.distrito.nome
    ],
    logradouro : [
      tipoLogradouroDescricao: economico.logradouro.tipoLogradouroDescricao,
      tipoLogradouroAbreviatura: economico.logradouro.tipoLogradouroAbreviatura,
      nomeLogradouro: economico.logradouro.nome,
      nomeLoteamento: economico.loteamento.nome
    ],
    nomeContador : nomeContador,
    pessoaJuridica : pessoaJuridica,
    numeroTelefone : numeroTelefone,
    nfseAutorizado : mapNfse[economico.id.toString()] == 'SIM' ? 'Sim' : (mapNfse[economico.id.toString()] == 'NAO' ? 'Não' : ''),
    atividade : atividade,
    atividadeSecundaria : atividadeSecundaria,
    servico : servico,
    servicoSecundario : servicoSecundario,
    listMovimentos : mapMovimentos[chave]?.listMovimentos?.flatten(),
    listAverbacoes : mapAverbacoes[chave]?.listAverbacoes?.flatten()
  ]
  
  listDados << linha
  
}

// CONDICIONAL PARA ORDENAÇÃO DO RELATÓRIO
if(parametros.ordenacao?.selecionado){
  ordenacao = parametros.ordenacao.selecionado
  
  
  if(ordenacao.toString() == 'ECONOMICO'){
    listDados = listDados.sort{a, b -> a.codigo <=> b.codigo}
  }else if(ordenacao.toString() == 'CONTRIBUINTE'){
    listDados = listDados.sort{a, b -> a.contribuinte.nomeContribuinte <=> b.contribuinte.nomeContribuinte?:a.codigo <=> b.codigo}
  }else if(ordenacao.toString() == 'CONTADOR'){
    listDados = listDados.sort{a, b -> a.nomeContador.nomeContador <=> b.nomeContador.nomeContador?:a.codigo <=> b.codigo}
  }else if(ordenacao.toString() == 'LOGRADOURO'){
    listDados = listDados.sort{a, b -> a.logradouro.nomeLogradouro <=> b.logradouro.nomeLogradouro?:a.codigo <=> b.codigo}
  }else if(ordenacao.toString() == 'ATIVIDADE'){
    listDados = listDados.sort{a, b -> 
      def cnaePrimarioA = a.atividade ? (a.atividade[0]?.cnae ?: "") : ""
      def cnaePrimarioB = b.atividade ? (b.atividade[0]?.cnae ?: "") : ""
      cnaePrimarioA <=> cnaePrimarioB ?: a.codigo <=> b.codigo
    }
  }
}

listDados.each{ item -> 
  fonte.inserirLinha(item);
}

retornar fonte;
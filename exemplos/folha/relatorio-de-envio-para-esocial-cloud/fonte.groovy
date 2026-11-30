esquema = [
  tipoLayout: Esquema.numero,
  id: Esquema.caracter,
  artefatoESocial: Esquema.caracter,
  vigencia: Esquema.caracter,
  vigenciaEnvio: Esquema.caracter,
  idNegocio: Esquema.caracter,
  idGerado: Esquema.caracter,
  idOrigemHistorico: Esquema.numero,
  identificadorOrigem: Esquema.caracter,
  situacaoEnvio: Esquema.caracter,
  motivoIgnorado: Esquema.caracter,
  informacaoAdicional: Esquema.numero,
  tokenGoverno: Esquema.caracter,
  tokenEnviado: Esquema.caracter,
  pendenciaESocialId: Esquema.numero,
  itemId: Esquema.numero,
  tabela: Esquema.caracter,
  idOrigem: Esquema.numero,
  vigenciaItem: Esquema.caracter,
  
  evento: Esquema.caracter,
  //descricaoEvento: Esquema.caracter,
  nomePessoa: Esquema.caracter,
  numeroMatricula: Esquema.caracter,
  idMatricula: Esquema.caracter,
  tipoAfastamento: Esquema.caracter,
  
  listaItens: Esquema.objeto([
    pendenciaESocialId: Esquema.numero,
    itemId: Esquema.numero,
    tabela: Esquema.caracter,
    idOrigem: Esquema.numero,
    vigenciaItem:Esquema.caracter,
    nome: Esquema.caracter
  ])
]
fonte = Dados.dinamico.v2.novo(esquema)

pDataInicial = parametros.dataInicial.valor
pDataFinal = parametros.dataFinal.valor
pDominio = parametros.dominio.valor
pSituacao = parametros.situacao.valor

criterioPendencias = "vigencia >= '${pDataInicial.format("yyyy-MM-dd'T'HH:mm:ss")}'"

if (pDataFinal){
  criterioPendencias += " and vigencia <= '${pDataFinal.format("yyyy-MM-dd'T'HH:mm:ss")}'"
}
if (pDominio){
  criterioPendencias += " and artefatoESocial in (${pDominio.replace('[','').replace(']','')})"
}
/*
listaSituacao = []
if (pSituacao){
pSituacao.split(',').each{ it ->
imprimir it
if (it !='MATRICULAS_NAO_ENVIADAS'){
listaSituacao << it 
}
}

if (!listaSituacao.isEmpty()){
criterioPendencias += " and situacaoEnvio in ('${listaSituacao.join("', '")}')"
}
}*/
imprimir criterioPendencias
fontePendenciaESocial = Dados."folha-minhafolha".v2.pendenciaESocial;
fonteItemPendenciaESocial = Dados."folha-minhafolha".v2.itemPendenciaESocial;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

mapaPendencias =[:]

dadosPendenciaESocial = fontePendenciaESocial.busca(criterio: criterioPendencias,campos: "id, artefatoESocial, vigencia, vigenciaEnvio, idNegocio, idGerado, idOrigemHistorico, situacaoEnvio, motivoIgnorado, md5Conteudo, informacaoAdicional, tokenGoverno, tokenEnviado")

percorrer (dadosPendenciaESocial) { itemPendenciaESocial ->
  imprimir '1: ' + itemPendenciaESocial.idOrigemHistorico
  id = itemPendenciaESocial.id
  artefatoESocial = itemPendenciaESocial.artefatoESocial
  vigencia = itemPendenciaESocial.vigencia.format('dd/MM/yyyy')
  vigenciaEnvio = itemPendenciaESocial.vigenciaEnvio.format('dd/MM/yyyy')
  idNegocio = itemPendenciaESocial.idNegocio
  idGerado = itemPendenciaESocial.idGerado
  idOrigemHistorico = itemPendenciaESocial.idOrigemHistorico
  identificadorOrigem = getIdentificadorOrigem(itemPendenciaESocial.artefatoESocial)
  situacaoEnvio = itemPendenciaESocial.situacaoEnvio
  motivoIgnorado= itemPendenciaESocial.motivoIgnorado
  informacaoAdicional = itemPendenciaESocial.informacaoAdicional
  tokenGoverno = itemPendenciaESocial.tokenGoverno
  
  dadosEvento = itemPendenciaESocial.artefatoESocial.equals("RUBRICAS") ? getEvento(itemPendenciaESocial.idOrigemHistorico) : ''
  dadosPessoa = itemPendenciaESocial.artefatoESocial in (['PESSOAS','BENEFICIARIOS','FUNCIONARIOS','ADMISSAO_PRELIMINAR','TRABALHADOR_TSV','BENEFICIOS_PREVIDENCIARIOS','AFASTAMENTOS','CESSOES','REMUNERACOES','PAGAMENTOS']) ? getDadosPessoa(itemPendenciaESocial.idOrigemHistorico, artefatoESocial): ''
  imprimir '2: '+ dadosPessoa
  if (vigencia.equals('01/01/1800')){
    vigencia = "" 
  }
  if (vigenciaEnvio.equals('01/01/1800')){
    vigenciaEnvio = "" 
  }
  
  if (itemPendenciaESocial.tokenEnviado == true){
    tokenEnviado = "SIM"                                       
  }else{
    tokenEnviado = "NÃO" 
  }
  
  mapaPendencias[id] = [
    tipoLayout: 0,
    id: id,
    artefatoESocial: artefatoESocial,
    vigencia: vigencia,
    vigenciaEnvio: vigenciaEnvio,
    idNegocio: idNegocio,
    idGerado: idGerado,
    idOrigemHistorico: idOrigemHistorico,
    identificadorOrigem: identificadorOrigem,
    situacaoEnvio: situacaoEnvio,
    motivoIgnorado: motivoIgnorado,
    informacaoAdicional: informacaoAdicional,
    tokenGoverno: tokenGoverno,
    tokenEnviado: tokenEnviado,
    listaItens: [],
    
    evento: dadosEvento,//!dadosEvento.isEmpty() ? dadosEvento.codigo[0] : '',
    //descricaoEvento: !dadosEvento.isEmpty() ? dadosEvento.descricao[0] : '',
    nomePessoa: !dadosPessoa.isEmpty() ? dadosPessoa.nomePessoa[0] : '',
    numeroMatricula: !dadosPessoa.isEmpty() ? dadosPessoa.numeroMatricula[0] : '',
    idMatricula: !dadosPessoa.isEmpty() ? dadosPessoa.idMatricula[0] : '',
    tipoAfastamento: !dadosPessoa.isEmpty() ? dadosPessoa.tipoAfastamento[0] : '',
  ]
}

mapaItensPendencia =[:]
mapaPendencias.keySet().collate(500).each{ it ->	
  dadosItemPendenciaESocial = fonteItemPendenciaESocial.busca(criterio: "pendenciaESocial.id in (${it.join(', ')})",, campos: "pendenciaESocial(id), id, tabela, idOrigem, vigencia")
  percorrer (dadosItemPendenciaESocial){ itensPendencias ->
    pendenciaESocialId = itensPendencias.pendenciaESocial.id
    itemId = itensPendencias.id
    tabela = itensPendencias.tabela
    idOrigem = itensPendencias.idOrigem
    vigencia = itensPendencias.vigencia.format('dd/MM/yyyy')
    listaItens = [
      pendenciaESocialId: pendenciaESocialId,
      itemId: itemId,
      tabela: tabela,
      idOrigem: idOrigem,
      vigenciaItem:vigencia,
      nome: '',
    ] 
    mapaPendencias[pendenciaESocialId]['listaItens'] <<  listaItens
  }
  
}

if (!pSituacao || 'MATRICULAS_NAO_ENVIADAS' in pSituacao){
  listaIds = mapaPendencias.values().findAll{it.tabela == 'MATRICULAS'}.idOrigem //{if (it.tabela == 'MATRICULAS'){return it}}
  listaAux = []
  
  listaIds.collate(500).each{ it ->
    
    filtroMatriculas = "enviarEsocial = true  "
    dadosMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas,campos: "id,pessoa(nome), codigoMatricula(numero)")
    
    percorrer (dadosMatriculas) { itemMatriculas ->
      listaAux << [pendenciaESocialId: 0,                   
                   itemId: 0,
                   tabela: 'MATRICULAS',
                   idOrigem: itemMatriculas.codigoMatricula.numero,
                   vigenciaItem: '',
                   nome: itemMatriculas.pessoa.nome
                  ]
    }
    
  }
  if (listaAux){
    mapaPendencias["NÃO ENVIADO"] = [ 
      tipoLayout: 1,
      id: 'NÃO ENVIADO',
      artefatoESocial: 'FUNCIONARIOS',
      vigencia: '',
      vigenciaEnvio: '',
      idNegocio: '',
      idGerado: '',
      idOrigemHistorico: 0,
      identificadorOrigem: 'Matrícula',
      situacaoEnvio:  'MATRICULAS_NAO_ENVIADAS',
      motivoIgnorado: '',
      informacaoAdicional: 0,
      tokenGoverno: '',
      tokenEnviado: '',
      listaItens: listaAux,
      
      codigoEvento: '',
      descricaoEvento: '',
      nomePessoa: '',
      numeroMatricula: '',
      idMatricula: '',
      tipoAfastamento: ''
    ]
    
  }
}

if (!pSituacao || 'EVENTOS_NAO_ENVIADOS' in pSituacao){
  listaIds = mapaPendencias.values().findAll{it.tabela == 'CFG_EVENTOS'}.idOrigem 
  listaAux = []
  listaIds.collate(500).each{ it ->
    
    
    
    filtroConfiguracaoEvento = "enviaEsocial = null"
    
    dadosConfiguracaoEvento = fonteConfiguracaoEvento.busca(criterio: filtroConfiguracaoEvento,campos: "codigo, descricao")
    
    percorrer (dadosConfiguracaoEvento) { itemConfiguracaoEvento ->
      listaAux << [pendenciaESocialId: 0,                   
                   itemId: 0,
                   tabela: 'CFG_EVENTOS',
                   idOrigem: itemConfiguracaoEvento.codigo,
                   vigenciaItem: '',
                   nome: itemConfiguracaoEvento.descricao
                  ]
    }
    
    
  } 
  if (listaAux){
    mapaPendencias["NÃO ENVIADO"] = [ 
      tipoLayout: 2,
      id: 'NÃO ENVIADO',
      artefatoESocial: 'RUBRICAS',
      vigencia: '',
      vigenciaEnvio: '',
      idNegocio: '',
      idGerado: '',
      idOrigemHistorico: 0,
      identificadorOrigem: 'Config. Evento',
      situacaoEnvio:  'EVENTOS_NAO_ENVIADOS',
      motivoIgnorado: '',
      informacaoAdicional: 0,
      tokenGoverno: '',
      tokenEnviado: '',
      listaItens: listaAux,
      
      codigoEvento: '',
      descricaoEvento: '',
      nomePessoa: '',
      numeroMatricula: '',
      idMatricula: '',
      tipoAfastamento: ''
    ]
    
  }
}

def getEvento(idOrigemHistorico){
  fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;
  eventos = ''
  
  dadosConfiguracaoEvento = fonteConfiguracaoEvento.busca(criterio: "id = $idOrigemHistorico", campos: "codigo, descricao").each{ itemConfiguracaoEvento ->
    eventos = itemConfiguracaoEvento.codigo + (itemConfiguracaoEvento.descricao ? '-' + itemConfiguracaoEvento.descricao : '')
    /*eventos = codigo: itemConfiguracaoEvento.codigo,
      descricao: itemConfiguracaoEvento.descricao,
    ]*/
  }
  retornar eventos
}

def getDadosPessoa(idOrigemHistorico, artefatoESocial){
  
  pessoas = []
  
  if(artefatoESocial in (['PESSOAS','BENEFICIARIOS'])){

    fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

    dadosPessoaFisica = fontePessoaFisica.busca(criterio: "id = $idOrigemHistorico", campos: "id, nome").each{ itemPessoaFisica ->
      pessoas << [
        nomePessoa: itemPessoaFisica.nome,
        numeroMatricula: '',
        idMatricula: '',
        tipoAfastamento: '',
      ]
    }
  }else if(artefatoESocial in (['FUNCIONARIOS', 'ADMISSAO_PRELIMINAR', 'TRABALHADOR_TSV', 'BENEFICIOS_PREVIDENCIARIOS'])){
  
    fonteMatriculas = Dados.pessoal.v2.matriculas;

    dadosMatriculas = fonteMatriculas.busca(criterio: "id = $idOrigemHistorico", campos: "pessoa(id, nome), codigoMatricula(numero, contrato), id").each{ itemMatriculas ->
      imprimir itemMatriculas
      pessoas << [
        nomeSocial: getNomeSocial(itemMatriculas.pessoa.id),
        nomePessoa: nomeSocial ?: itemMatriculas.pessoa.nome,
        numeroMatricula: itemMatriculas.codigoMatricula.numero + (itemMatriculas.codigoMatricula.contrato != 0 ? "/" + itemMatriculas.codigoMatricula.contrato : ''),
        idMatricula: itemMatriculas.id,
        tipoAfastamento: '',
      ]
    }
  }else if(artefatoESocial in (['CESSOES', 'AFASTAMENTOS'])){
    
    fonteAfastamentos = Dados.pessoal.v2.afastamentos;

    dadosAfastamentos = fonteAfastamentos.busca(criterio: "id = $idOrigemHistorico", campos: "matricula(id, pessoa(id, nome), codigoMatricula(numero, contrato)), tipoAfastamento(descricao)").each{ itemAfastamentos ->
      pessoas << [
        nomeSocial: getNomeSocial(itemAfastamentos.matricula.pessoa.id),
        nomePessoa: nomeSocial ?: itemAfastamentos.matricula.pessoa.nome,
        numeroMatricula: itemAfastamentos.matricula.codigoMatricula.numero + (itemAfastamentos.matricula.codigoMatricula.contrato != 0 ? "/" + itemAfastamentos.matricula.codigoMatricula.contrato : ''),
        idMatricula: itemAfastamentos.matricula.id,
        tipoAfastamento: itemAfastamentos.tipoAfastamento.descricao,
      ]
    }  
  }else if(artefatoESocial in (['REMUNERACOES', 'PAGAMENTOS'])){
    
    fonteRemuneracoes = Dados.folha.v2.remuneracoes;

    dadosRemuneracoes = fonteRemuneracoes.busca(criterio: "id = $idOrigemHistorico", campos: "matricula(pessoa(id, nome), codigoMatricula(contrato, numero), id)").each{ itemRemuneracoes ->
      pessoas << [
        nomeSocial: getNomeSocial(itemRemuneracoes.matricula.pessoa.id),
        nomePessoa: itemRemuneracoes.matricula.pessoa.nome,
        numeroMatricula: itemRemuneracoes.matricula.codigoMatricula.numero + (itemRemuneracoes.matricula.codigoMatricula.contrato != 0 ? "/" + itemRemuneracoes.matricula.codigoMatricula.contrato : ''),
        idMatricula: itemRemuneracoes.matricula.id,
        tipoAfastamento: '',
      ]
    }
  }
  retornar pessoas
}


def getIdentificadorOrigem(dominio){
  
  switch(dominio){  
    case 'ENTIDADES': identificador = 'Entidade';break;
    case 'ESTABELECIMENTOS': identificador = 'Entidade';break;
    case 'LOTACOES_TRIBUTARIAS': identificador = 'Entidade';break;
    case 'RUBRICAS': identificador = 'Config. Evento';break;
    case 'PESSOAS': identificador = 'Pessoa física';break;
    case 'FUNCIONARIOS': identificador = 'Matrícula';break;
    case 'ADMISSAO_PRELIMINAR': identificador = 'Matrícula';break;
    case 'TRABALHADOR_TSV': identificador = 'Matrícula';break;
    case 'DESLIGAMENTOS': identificador = 'Rescisão';break;
    case 'CESSOES': identificador = 'Afastamentos/Férias';break;
    case 'AFASTAMENTOS': identificador = 'Afastamentos/Férias';break;
    case 'REINTEGRACOES': identificador = 'Rescisão';break;
    case 'BENEFICIARIOS': identificador = 'Pessoa física';break;
    case 'BENEFICIOS_PREVIDENCIARIOS': identificador = 'Matrícula';break;
    case 'PROCESSOS_TRABALHISTAS': identificador = 'Processo trabalhista';break;
    case 'CONTRIBUICOES_PROCESSOS_TRABALHISTAS': identificador = 'Bases de cálculo/Processo trabalhista';break;
    case 'REMUNERACOES': identificador = 'Folha';break;
    case 'PAGAMENTOS': identificador = 'Folha';break;
    case 'FECHAMENTO_ESOCIAL': identificador = 'Fechamento eSocial';break;
    case 'COMUNICACAO_ACIDENTE_TRABALHO': identificador = 'Acidente de trabalho';break;
    case 'MONITORAMENTO_SAUDE_TRABALHADOR': identificador = 'Asos';break;
    case'CONDICOES_AMBIENTAIS_TRABALHO': identificador = 'Lotações físicas';break;
    default: identificador = '';break;
  }
  
  return identificador
}

objDados = mapaPendencias.values()
imprimir objDados
objDados.each{ it ->
  if (!pSituacao || (it.situacaoEnvio in (pSituacao.split(',')))){
    fonte.inserirLinha(it) 
  }
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

retornar fonte
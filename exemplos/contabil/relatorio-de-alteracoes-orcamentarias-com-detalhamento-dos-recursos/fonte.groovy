utilitariosCloud = importar('utilitarios_contabil_cloud');

esquema = [
  id: Esquema.inteiro,
  idCredito: Esquema.inteiro,
  valorCredito: Esquema.numero,
  dataSancaoCredito: Esquema.caracter,
  dataSancaoCreditoSort: Esquema.data,
  nomeEntidade: Esquema.caracter,
  idEntidade: Esquema.inteiro,
  subtituloProposta: Esquema.caracter,
  numeroAtoAbertura: Esquema.caracter,
  dataSancaoAtoAbertura: Esquema.caracter,
  numeroAtoAutorizativo: Esquema.caracter,
  dataSancaoAtoAutorizativo: Esquema.caracter,
  valorRec: Esquema.numero,
  valorAnulacao: Esquema.numero,
  valorExcesso: Esquema.numero,
  valorSuperavit: Esquema.numero,
  valorOperacao: Esquema.numero,
  valorReserva: Esquema.numero,
  valorOutros: Esquema.numero,
  listaOrigens: Esquema.objeto([
    recursoNumero: Esquema.caracter,
    recursoDescricao: Esquema.caracter,
    valor: Esquema.numero,
  ]),
  listaCreditos: Esquema.objeto([
    recursoNumero: Esquema.caracter,
    recursoDescricao: Esquema.caracter,
    valor: Esquema.numero,
  ]),
  listaPercentual: Esquema.objeto([
    tipoCredito: Esquema.caracter,
    origem: Esquema.caracter,
    totalMetaFinanceira: Esquema.numero,
    valorSuplementado: Esquema.numero,
    percentualSuplementado: Esquema.numero,
    valorLimite: Esquema.numero,
    percentualLimite: Esquema.numero,
  ]),
  assinantes: Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter,
  ]),
  totalMetaFinanceira: Esquema.numero,
  totalValorSuplementado: Esquema.numero,
  totalPercentualSuplementado: Esquema.numero,
  totalValorLimite: Esquema.numero,
  totalPercentualLimite: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)

pDemonstrarAlteracoesLimites = parametros.pDemonstrarAlteracoesLimites.selecionado.valor == "true" ? true : false
pConsolidado = parametros.pConsolidado?.selecionado?.valor;
pEntidade = parametros.pEntidade.selecionados?.valor.collect{ it.toLong() };
pDataInicial = parametros.pDataInicial.valor;
pDataFinal = parametros.pDataFinal.valor;
pExercicio = pDataFinal.ano
pNumeroAtoAutorizativo = parametros.pNumeroAtoAutorizativo?.selecionados?.valor;
pNumeroAtoAbertura = parametros.pNumeroAtoAbertura?.selecionados?.valor;
pDespesa = parametros.pDespesa?.selecionados?.valor;
pOrganograma = parametros.pOrganograma?.selecionados?.valor;
pRecurso = parametros.pRecurso?.selecionados?.valor;
pAssinatura = parametros.pAssinatura?.valor;
pNivelOrganograma = (parametros.pNivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.pNivelOrganograma.valor) : null
pConteudoOrganograma = parametros?.pConteudoOrganograma?.selecionados?.valor?:[]
pNivelRecurso = (parametros.pNivelRecurso.valor != null) ? Integer.valueOf(parametros.pNivelRecurso.valor) : null
pConteudoRecurso = parametros.pConteudoRecurso?.selecionados?.valor;
pListarResumo = parametros?.pListarResumo?.selecionado?.valor
pOrigem = parametros.pOrigem.selecionados
pCredito = parametros.pCredito.selecionados?.valor
pCreditoFormatado = pCredito.collect { getTipoCredito(it) }


if (pConsolidado == "N" && !pEntidade) {
  pEntidade = contextoExecucao.idEntidade.toLong()
}

totalMetaFinanceira = 0

fonteDespesasLoa = Dados.contabilidade.v1.loa.despesas;
fonteLimitesOrigens = Dados.contabilidade.v1.limiteAlteracoesOrcamentariasOrigens; 


assinantes = [];
assinantes = utilitariosCloud.geraAssinaturaPorConfiguracao(pAssinatura)

mapaPercentual = [:]
listaTiposLimites = []
listaEntidadesLimites = []
//if (pListarResumo == "SIM") {
  
  if (pDataInicial.ano != pDataFinal.ano) {
    suspender("\n[ERRO] - Para listar o Resumo dos Limites é necessário que os filtros 'Data Inicial' e 'Data Final' sejam do mesmo exercício!")
  }  
  
  totalMetaFinanceira = fonteDespesasLoa.busca(criterio: "parametroOrcamentario.exercicio.ano = $pExercicio",campos: "metaFinanceira")?.collect {it.metaFinanceira}.sum()?:0
  
  criterioLimites = "origem.exercicio.ano = $pExercicio"
  
  if (pOrigem) {
    criterioLimites += " and origem.origemCreditoOrcamentario.id in (${pOrigem.join(',')})"
  }
	  
  if (pCredito) {
    criterioLimites += " and limiteAlteracaoOrcamentaria.tipoCreditoOrcamentario in ('${pCredito.join("','")}')"
  }

  fonteLimitesOrigens.busca(criterio: criterioLimites, campos: "limiteAlteracaoOrcamentaria(entidade(id), tipoCreditoOrcamentario, valor, tipoValor, classificacao), origem(origemCreditoOrcamentario(id, enquadramento, descricao))").each{ itemLimites ->   
    
    tipoCredito = getTipoCredito(itemLimites.limiteAlteracaoOrcamentaria.tipoCreditoOrcamentario)
    origem = itemLimites.origem.origemCreditoOrcamentario
    tipoValor = itemLimites.limiteAlteracaoOrcamentaria.tipoValor
    valor = itemLimites.limiteAlteracaoOrcamentaria.valor
    
    valorLimite = 0
    percentualLimite = 0
    
    if (tipoValor == "MONETARIO") {
      valorLimite = valor
      percentualLimite = (valor * 100) / totalMetaFinanceira
    } else if (tipoValor == "PERCENTUAL") {
      valorLimite = (totalMetaFinanceira / 100) * valor
      percentualLimite = valor
    }
    
    listaTiposLimites << itemLimites.limiteAlteracaoOrcamentaria.tipoCreditoOrcamentario
    
    if(itemLimites.limiteAlteracaoOrcamentaria.entidade.id != 0){
      listaEntidadesLimites << itemLimites.limiteAlteracaoOrcamentaria.entidade.id
    }
      
    chave = [tipoCredito: tipoCredito, origem: origem.id]
    
    mapaPercentual[chave] = [
      tipoCredito: tipoCredito,
      origem: origem.descricao ?: 'Todas',
      totalMetaFinanceira: totalMetaFinanceira,
      valorSuplementado: 0,
      percentualSuplementado: 0,
      valorLimite: valorLimite,
      percentualLimite: percentualLimite
    ]
  }
//}

// RECURSOS
if(pConteudoRecurso && !pNivelRecurso){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(pRecurso && pConteudoRecurso){ 
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}


filtroList = []
idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $pExercicio", primeiro : true)?.configRecurso?.id?:null
niveisRecurso = []
if(pConteudoRecurso){
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
  }
  niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(campos: "nivel, descricao, digitos", criterio : "configuracao.id = $idConfigRecurso").collect{it}.sort{it.nivel}
  for(it in pConteudoRecurso){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisRecurso.findAll{it.nivel < pNivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < pNivelRecurso}.digitos.sum() : 0
  def nvRecurso = niveisRecurso.find{it.nivel == pNivelRecurso}
  for(it in pConteudoRecurso){
    def aux = nvRecurso.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}

// ORGANOGRAMAS
if(pConteudoOrganograma.size() > 0 && pNivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(pOrganograma && pConteudoOrganograma.size() > 0){
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(pNivelOrganograma){
  filtroListOrg = [];
  def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configOrganograma(id)", criterio : "exercicio.ano in ($pExercicio)", primeiro : true)?.configOrganograma?.id?:null
  def niveisOrganogramas = []
  if(pConteudoOrganograma.size() > 0){
    if(idConfigOrganograma == null){
      suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de organograma valida!")
    }
    niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas.busca(
      campos: "nivel, descricao, digitos",
      criterio : "configuracao.id = $idConfigOrganograma"
    ).collect{it}.sort{it.nivel}
    for(it in pConteudoOrganograma){
      if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
        suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível organograma' aceita somente números! \nConteúdo com erro : ${it}")
      }
    }
    def qtdAnt = (niveisOrganogramas.findAll{it.nivel < pNivelOrganograma}.size() > 0) ? niveisOrganogramas.findAll{it.nivel < pNivelOrganograma}.digitos.sum() : 0
    def nvOrganograma = niveisOrganogramas.find{it.nivel == pNivelOrganograma}
    for(it in pConteudoOrganograma){
      def aux = nvOrganograma.digitos - "$it".tamanho()
      if(aux < 0){
        suspender("\n[ERRO] O conteúdo do nível do organograma informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvOrganograma.nivel}-${nvOrganograma.descricao}' aceita no máximo ${nvOrganograma.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      filtroListOrg.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
  }
}

fonteProposta = Dados.contabilidade.v1.creditoPropostaOrcamentaria;
fonteCreditosOrcamentarios = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
fonteVinculos = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
fonteOrigensCreditosOrcamentarios = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;

filtroProposta = "((propostaOrcamentaria.dataSancao >= ${pDataInicial.format('yyyy-MM-dd')} and propostaOrcamentaria.dataSancao <= ${pDataFinal.format('yyyy-MM-dd')}) or (propostaOrcamentaria.dataEnvioLegislativo >= ${pDataInicial.format('yyyy-MM-dd')} and propostaOrcamentaria.dataEnvioLegislativo <= ${pDataFinal.format('yyyy-MM-dd')}) or propostaOrcamentaria.dataSancao is null) and propostaOrcamentaria.exercicio.ano = $pExercicio"

/*if (pEntidade) {
filtroProposta += " and creditoOrcamentario.despesa.entidade.id in (${pEntidade.join(',')})"
}*/

if (pNumeroAtoAbertura) {
  filtroProposta += " and propostaOrcamentaria.atoAbertura.id in (${pNumeroAtoAbertura.join(',')})"
}
if (pNumeroAtoAutorizativo) {
  filtroProposta += " and propostaOrcamentaria.atoAutorizativo.id in (${pNumeroAtoAutorizativo.join(',')})"
}
if (pDespesa) {
  filtroProposta += " and creditoOrcamentario.despesa.numero in (${pDespesa.join(',')})"
}
if (pOrganograma) {
  filtroProposta += " and creditoOrcamentario.despesa.organograma.id in (${pOrganograma.join(',')})"
}
filtroRecurso = ""
if (pRecurso) {
  filtroRecurso = " and recursoVinculo.recurso.id in (${pRecurso.join(',')})"
}
if (pConteudoRecurso) {
  filtroRecurso += " and (${filtroList.collect{"recursoVinculo.recurso.${it}"}.join(' or ')})"
}

// Adiciona o filtros opcional pelo conteúdo do nível do organograma, caso inseridos pelo usuario
if(pConteudoOrganograma.size() > 0) {
  filtroProposta += " and (${filtroListOrg.collect{"creditoOrcamentario.despesa.organograma.${it}"}.join(' or ')})"
}

if(pCredito){
  filtroProposta += " and creditoOrcamentario.via in ('${pCredito.join(',')}')"
}

registro = []
mapaConfiguracao = [:]

dadosProposta = fonteProposta.busca(criterio: filtroProposta, ordenacao: "creditoOrcamentario.despesa.entidade.id asc", campos: "creditoOrcamentario(despesa(entidade(id, nome)), id, via, valor, dataSancao, desconsideraLimite), propostaOrcamentaria(subtitulo, atoAutorizativo(numero, dataSancao), atoAbertura(numero, dataSancao))")

if(listaTiposLimites.contains('TODOS')){
  
  if(listaEntidadesLimites.isEmpty()){
    mapPropostas = dadosProposta.findAll{ it.creditoOrcamentario.desconsideraLimite == false }.collectEntries{[(it.creditoOrcamentario.id): getTipoCredito(it.creditoOrcamentario.via)]}
  }else{
    mapPropostas = dadosProposta.findAll{ it.creditoOrcamentario.despesa.entidade.id in listaEntidadesLimites && it.creditoOrcamentario.desconsideraLimite == false }.collectEntries{[(it.creditoOrcamentario.id): getTipoCredito(it.creditoOrcamentario.via)]}
  }
  
}else{
  if(listaEntidadesLimites.isEmpty()){
    mapPropostas = dadosProposta.findAll{ it.creditoOrcamentario.desconsideraLimite == false }.collectEntries{[(it.creditoOrcamentario.id): getTipoCredito(it.creditoOrcamentario.via)]}
  }else{
    mapPropostas = dadosProposta.findAll{ it.creditoOrcamentario.despesa.entidade.id in listaEntidadesLimites && it.creditoOrcamentario.desconsideraLimite == false }.collectEntries{[(it.creditoOrcamentario.id): getTipoCredito(it.creditoOrcamentario.via)]}
  }
}

if(pEntidade){
  if(pDemonstrarAlteracoesLimites){
    if(listaTiposLimites.contains('TODOS')){
      dadosPropostaAux = dadosProposta.findAll{ it.creditoOrcamentario.despesa.entidade.id in listaEntidadesLimites && it.creditoOrcamentario.despesa.entidade.id in pEntidade && it.creditoOrcamentario.desconsideraLimite == false }
    }else{
      dadosPropostaAux = dadosProposta.findAll{ it.creditoOrcamentario.despesa.entidade.id in listaEntidadesLimites && it.creditoOrcamentario.despesa.entidade.id in pEntidade && it.creditoOrcamentario.desconsideraLimite == false && it.creditoOrcamentario.via in listaTiposLimites }
    }
  }else{
    dadosPropostaAux = dadosProposta.findAll{ it.creditoOrcamentario.despesa.entidade.id in pEntidade }
  }
}else{
  if(pDemonstrarAlteracoesLimites){
    if(listaTiposLimites.contains('TODOS')){
      if(listaEntidadesLimites.isEmpty()){
        dadosPropostaAux = dadosProposta.findAll{ it.creditoOrcamentario.desconsideraLimite == false }
      }else{
        dadosPropostaAux = dadosProposta.findAll{ it.creditoOrcamentario.despesa.entidade.id in listaEntidadesLimites && it.creditoOrcamentario.desconsideraLimite == false }
      }
    }else{
      if(listaEntidadesLimites.isEmpty()){
        dadosPropostaAux = dadosProposta.findAll{ it.creditoOrcamentario.desconsideraLimite == false && it.creditoOrcamentario.via in listaTiposLimites }
      }else{
        dadosPropostaAux = dadosProposta.findAll{ it.creditoOrcamentario.despesa.entidade.id in listaEntidadesLimites && it.creditoOrcamentario.desconsideraLimite == false && it.creditoOrcamentario.via in listaTiposLimites }
      }
    }
  }else{
    dadosPropostaAux = dadosProposta
  }
}

a = 0
dadosPropostaAux.each{ itemProposta->
  if(itemProposta.creditoOrcamentario.via != 'ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR'){
    a += itemProposta.creditoOrcamentario.valor
  }
  
  listaOrigens = []
  listaCreditos = []
  valorRec = 0
  valorAnulacao = 0
  valorExcesso = 0
  valorSuperavit = 0
  valorOperacao = 0
  valorReserva = 0
  valorOutros = 0
  
  subtituloProposta = itemProposta.propostaOrcamentaria.subtitulo
  
  fonteCreditosOrcamentarios.busca(criterio: "creditoOrcamentario.id = $itemProposta.creditoOrcamentario.id" + filtroRecurso, campos: "recursoVinculo(valor, tipoPositivoNegativo, recurso(numero, descricao, configuracao(id)))").each { itemCreditos ->
    
    mascaraRecurso = getMascaras(itemCreditos.recursoVinculo.recurso.configuracao.id, "RECURSO")
    
    listaCreditos << [
      recursoNumero: utilitariosCloud.formatarCampo(mascaraRecurso, itemCreditos.recursoVinculo.recurso.numero),
      recursoDescricao: itemCreditos.recursoVinculo.recurso.descricao,
      valor: itemCreditos.recursoVinculo.valor
    ]
  }
  
  
  criterioVinculo = "creditoOrcamentario.id = $itemProposta.creditoOrcamentario.id"
  if (pOrigem) {
    criterioVinculo += " and origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.id in (${pOrigem.join(',')})"
  }
  
  temOrigem = false
  fonteVinculos.busca(criterio: criterioVinculo, campos: "creditoOrcamentario(id), valor, tipo, origemCreditoOrcamentarioExercicio(origemCreditoOrcamentario(id, enquadramento))").each{ itemVinculos ->
    
    temOrigem = true
    temRecurso = false
    
    valorOrigemFiltrado = 0
    fonteOrigensCreditosOrcamentarios.busca(criterio: "origemCreditoOrcamentarioVinculo.id = $itemVinculos.id" + filtroRecurso,campos: "recursoVinculo(valor, tipoPositivoNegativo, recurso(numero, descricao, configuracao(id)))").each{ itemOrigens ->
      
      mascaraRecurso = getMascaras(itemOrigens.recursoVinculo.recurso.configuracao.id, "RECURSO")
      temRecurso = true
      valorOrigemFiltrado += itemOrigens.recursoVinculo.valor
      listaOrigens << [
        recursoNumero: utilitariosCloud.formatarCampo(mascaraRecurso, itemOrigens.recursoVinculo.recurso.numero),
        recursoDescricao: itemOrigens.recursoVinculo.recurso.descricao,
        valor: itemOrigens.recursoVinculo.valor
      ]
    }
    
    if (pRecurso && !temRecurso) {
      return
    }
    
    enquandramento = itemVinculos.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento
    valor = pRecurso ? valorOrigemFiltrado : itemVinculos.valor
    valorRec += enquandramento == "RECURSOS_ORIUNDOS_CREDITO" ? valor : 0
    valorAnulacao += enquandramento == "ANULACAO_DOTACAO" ? valor : 0
    valorExcesso += enquandramento == "EXCESSO_ARRECADACAO" ? valor : 0
    valorOperacao+= enquandramento == "OPERACAO_CREDITO" ? valor : 0
    valorSuperavit += enquandramento == "SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR" ? valor : 0
    valorReserva += enquandramento == "RESERVA_CONTINGENCIA" ? valor : 0
    valorOutros += enquandramento == null ? valor : 0
    
  }
  
  if (pRecurso && !listaOrigens && !listaCreditos) {
    return
  }
  
  
  if (pOrigem && !temOrigem) {
    return
  }
  
  valorCreditoFiltrado = pRecurso ? (listaCreditos.collect { it.valor }.sum() ?: 0) : itemProposta.creditoOrcamentario.valor
  
  registro << [
    id: itemProposta.id,
    idCredito: itemProposta.creditoOrcamentario.id,    
    valorCredito: valorCreditoFiltrado,
    dataSancaoCredito: itemProposta.creditoOrcamentario.dataSancao.format("dd/MM/yyyy"),
    dataSancaoCreditoSort: itemProposta.creditoOrcamentario.dataSancao,
    nomeEntidade: itemProposta.creditoOrcamentario.despesa.entidade.nome,
    idEntidade: itemProposta.creditoOrcamentario.despesa.entidade.id,
    subtituloProposta: subtituloProposta,
    numeroAtoAbertura: itemProposta.propostaOrcamentaria.atoAbertura.numero,
    dataSancaoAtoAbertura: itemProposta.propostaOrcamentaria.atoAbertura.dataSancao.format("dd/MM/yyyy"),
    numeroAtoAutorizativo: itemProposta.propostaOrcamentaria.atoAutorizativo.numero,
    dataSancaoAtoAutorizativo: itemProposta.propostaOrcamentaria.atoAutorizativo.dataSancao.format("dd/MM/yyyy"),
    valorRec: valorRec,
    valorAnulacao: valorAnulacao,
    valorExcesso: valorExcesso,
    valorSuperavit: valorSuperavit,
    valorOperacao: valorOperacao,
    valorReserva: valorReserva,
    valorOutros: valorOutros,
    listaOrigens: listaOrigens,
    listaCreditos: listaCreditos,
    assinantes: assinantes,
  ]
  
  //imprimir registro
  
}
//imprimir "374: "+a
if (pListarResumo == "SIM") {
  
  mapPropostas.keySet().collate(100).each{ itemProp ->
    fonteVinculos.busca(criterio: "creditoOrcamentario.id in (${itemProp.join(', ')})", campos: "creditoOrcamentario(id), valor, tipo, origemCreditoOrcamentarioExercicio(origemCreditoOrcamentario(id, enquadramento))").each{ itemVinculos ->
      
      
      idOrigem = itemVinculos.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.id
      tipoCredito = mapPropostas[itemVinculos.creditoOrcamentario.id]
      
      chave = [tipoCredito: tipoCredito, origem: idOrigem]

      if (mapaPercentual[chave]) {
        mapaPercentual[chave]['valorSuplementado'] += itemVinculos.valor
      }

      //Caso exista Limite definido com a Origem 'Todas' na LOA
      chaveAux = [tipoCredito: tipoCredito, origem: 0L]
      if (mapaPercentual[chaveAux]) {
        mapaPercentual[chaveAux]['valorSuplementado'] += itemVinculos.valor
      }

      //Caso tipo de credito 'Todos' com a Origem 'Todas' na LOA
      chaveAux = [tipoCredito: "Todos", origem: 0L]
      if (mapaPercentual[chaveAux]) {
        mapaPercentual[chaveAux]['valorSuplementado'] += itemVinculos.valor
      }

      //Caso tipo de credito 'Todos' com a Origem definida na LOA
      chaveAux = [tipoCredito: "Todos", origem: idOrigem]
      if (mapaPercentual[chaveAux]) {
        mapaPercentual[chaveAux]['valorSuplementado'] += itemVinculos.valor
      }
    }
  }
  
  fonteOrigensSolicitacoesDespesasVinculos = Dados.contabilidade.v1.origensSolicitacoesDespesasVinculos;
  
  criterioSolicitacao = "solicitacaoDespesa.via in ('ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR', 'ABERTURA_CREDITO_ADICIONAL_ESPECIAL', 'TRANSFERENCIAS_RECURSOS_ORCAMENTARIOS') and solicitacaoDespesa.exercicio.ano = $pExercicio"
  
  dadosOrigensSolicitacoesDespesasVinculos = fonteOrigensSolicitacoesDespesasVinculos.busca(criterio: criterioSolicitacao, campos: "solicitacaoDespesa(desconsideraLimite, situacao), origemCreditoOrcamentarioExercicio(origemCreditoOrcamentario(id)), valor").each{ itemOrigensSolicitacoesDespesasVinculos ->
    
    if(itemOrigensSolicitacoesDespesasVinculos.solicitacaoDespesa.situacao == 'FECHADO' && !itemOrigensSolicitacoesDespesasVinculos.solicitacaoDespesa.desconsideraLimite){
      
      idOrigem = itemOrigensSolicitacoesDespesasVinculos.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.id
      tipoCredito = getTipoCredito(itemOrigensSolicitacoesDespesasVinculos.solicitacaoDespesa.via)
      
      chave = [tipoCredito: tipoCredito, origem: idOrigem]
      
      if (mapaPercentual[chave]) {
        mapaPercentual[chave]['valorSuplementado'] += itemOrigensSolicitacoesDespesasVinculos.valor
      }
      
      //Caso exista Limite definido com a Origem 'Todas' na LOA
      chaveAux = [tipoCredito: tipoCredito, origem: 0L]
      if (mapaPercentual[chaveAux]) {
        mapaPercentual[chaveAux]['valorSuplementado'] += itemOrigensSolicitacoesDespesasVinculos.valor
      }
      
      //Caso tipo de credito 'Todos' com a Origem 'Todas' na LOA
      chaveAux = [tipoCredito: "Todos", origem: 0L]
      if (mapaPercentual[chaveAux]) {
        mapaPercentual[chaveAux]['valorSuplementado'] += itemOrigensSolicitacoesDespesasVinculos.valor
      }
      
      //Caso tipo de credito 'Todos' com a Origem definida na LOA
      chaveAux = [tipoCredito: "Todos", origem: idOrigem]
      if (mapaPercentual[chaveAux]) {
        mapaPercentual[chaveAux]['valorSuplementado'] += itemOrigensSolicitacoesDespesasVinculos.valor
      }
    }
  }
  
  mapaPercentual.each { chave, valor ->
    
    totalMeta = valor.totalMetaFinanceira
    valorSuplementado = valor.valorSuplementado
    
    if (valorSuplementado) {
      percentualSuplementado = (valorSuplementado * 100) / totalMeta
      mapaPercentual[chave]['percentualSuplementado'] = percentualSuplementado
    }
  }
}

listaPercentual = mapaPercentual.values()
totalMetaFinanceira = listaPercentual?.totalMetaFinanceira[0]?:0
totalValorSuplementado = listaPercentual?.valorSuplementado?.sum()?:0
totalPercentualSuplementado = listaPercentual?.percentualSuplementado?.sum()?:0
totalValorLimite = listaPercentual?.valorLimite?.sum()?:0
totalPercentualLimite = listaPercentual?.percentualLimite?.sum()?:0

registro = registro.sort{ a, b -> a.nomeEntidade <=> b.nomeEntidade ?: a.dataSancaoCreditoSort <=> b.dataSancaoCreditoSort ?: a.idCredito <=> b.idCredito }

registro.each { valor ->
  
  valor << [
    listaPercentual: listaPercentual,
    totalMetaFinanceira: totalMetaFinanceira,
    totalValorSuplementado: totalValorSuplementado,
    totalPercentualSuplementado: totalPercentualSuplementado,
    totalValorLimite: totalValorLimite,
    totalPercentualLimite: totalPercentualLimite
  ] 
  
  fonte.inserirLinha(valor)
}

retornar fonte

def getTipoCredito(pTipo) {
  
  
  switch (pTipo) {
    case "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR":
    return "Abertura de crédito adicional suplementar"
    case "ABERTURA_CREDITO_ADICIONAL_ESPECIAL":
    return "Abertura de crédito adicional especial"
    case "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO":
    return "Abertura de crédito adicional extraordinário"
    case "REABERTURA_CREDITO_ADICIONAL_ESPECIAL":
    return "Reabertura de crédito adicional especial"
    case "REABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO":
    return "Reabertura de crédito adicional extraordinário"
    case "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_ESPECIAL":
    return "Reabertura suplementar de crédito adicional especial"
    case "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_EXTRAORDINARIO":
    return "Reabertura suplementar de crédito adicional extraordinário"
    case "REMANEJAMENTO_RECURSOS_ORCAMENTARIOS":
    return "Remanejamento de recursos orçamentários"
    case "TRANSPOSICAO_RECURSOS_ORCAMENTARIOS":
    return "Transposição de recursos orçamentários"
    case "TRANSFERENCIAS_RECURSOS_ORCAMENTARIOS":
    return "Transferência de recursos orçamentários"
    case "ALTERACAO_CLASSIFICATORIA":
    return "Alteração classificatória"
    case "TODOS":
    return "Todos"
    default:
      return ""
  }  
}

def getMascaras(pId, pConfiguracao) {
  if (!mapaConfiguracao[pId, pConfiguracao]) {
    mapaConfiguracao[pId, pConfiguracao] = [
      mascara: utilitariosCloud.formatacaoMascara([configuracao: pConfiguracao, id: pId])
    ]
  }
  return mapaConfiguracao[pId, pConfiguracao].mascara
}
//Ajustado por pedro.correa em 20/06/2025 com base no ticket 52455 do movidesk da custom
//Ajustado por pedro.correa em 22/07/2025 com base no ticket 54276 do movidesk da custom - corrigir problema onde vinha no resumo de recursos recursos que não apareciam no relatório e fiz com que ao ocorrer um filtro por origem do crédito, viesse os créditos que possuem a origem filtrada, porém se esse crédito tiver mais origens, elas também viessem
//Ajustado por pedro.correa em 22/07/2025 com base no ticket 54269 do movidesk da custom - adicionar quadro de limites
//Ajustado por pedro.correa em 29/08/2025 com base no ticket 52772 do movidesk da custom - adicionar coluna de não incide no quadro de limites e fazer tipoOrigem ser descrição e não enquadramento
//Ajustado por pedro.correa em 27/07/2026 com base no ticket 67757 do movidesk da custom - na hora de preencher o listaTiposCreditoResumos estava somando o mesmo crédito orçamentário mais de uma vez
//Ajustado por pedro.correa em 18/08/2026 como paleativo para atender o ticket 68234 do movidesk da custom - existe um quadro que trás o quando foi gasto com base em diferentes limites, mas a fonte que alimentava este quadro foi alterada pela Betha, gerando erro ao fazer o quadro aparecer

/*
RESUMO DO SCRIPT (por pedro.correa)

- primeiro é feito um pedaço grande só de preenchimento de critério
- depois é feito um percorrer da fonte de créditos orçamentários e propostas dos créditos orçamentários para pegar apenas os ids de créditos orçamentários que atenderem aos parametros e jogarem esses ids no mapaAux e listaIdsAltOrcamentaria
- mapaAux é usado para alimentar mapa
- com esse listaIdsAltOrcamentaria é buscado mais informações do créditos e jogado em listaCreditos de mapa
- com esse listaIdsAltOrcamentaria também é buscado as demais origens desses créditos orçamentários filtrados e essas origens são jogadas no campo listaOrigens de mapa
- depois é feito algumas lógicas referentes ao inserirLinha
- por fim é inserido uma última linha que será usado dentro do Summary do relatório contendo os resumos
*/

utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao()

// Monta o objeto contendo a definição da fonte de dados
esquema = [
  nomeEntidade: Esquema.caracter,
  idAltOrcamentaria: Esquema.inteiro,
  dataPublicacao: Esquema.caracter,
  dataPublicacaoSort: Esquema.data,
  atoAbertura: Esquema.caracter,
  atoAutorizativo: Esquema.caracter,
  tipoCredito: Esquema.caracter,
  listaCreditos: Esquema.objeto([
    numero_desp_dotacao_credito: Esquema.caracter,
    recursoCredito: Esquema.caracter,
    recursoCreditoDescricao: Esquema.caracter,
    valorCredito: Esquema.numero
  ]),
  totalCredito: Esquema.numero,   
  listaOrigens: Esquema.objeto([tipoOrigem: Esquema.caracter,
                                recursoNumero: Esquema.caracter,
                                recursoOrigem_desc: Esquema.caracter,
                                valorOrigem: Esquema.numero,
                                nomeEntidadeOrigem: Esquema.caracter,
                                numero_desp_dotacao_origem: Esquema.caracter
                               ]),
  totalOrigens: Esquema.numero,
  listaTiposCreditoResumos: Esquema.lista(
    Esquema.objeto([
      tipoCredito: Esquema.caracter,
      valorTotal: Esquema.numero
    ])
  ),
  listaOrigensResumos: Esquema.lista(
    Esquema.objeto([
      origem: Esquema.caracter,
      valorTotal: Esquema.numero
    ])
  ),
  listaRecursosResumos: Esquema.lista(
    Esquema.objeto([
      recurso: Esquema.caracter,
      adicoes: Esquema.numero,
      subtracoes: Esquema.numero
    ])
  ),
  quadroLimites: Esquema.lista(
    Esquema.objeto([
      origem: Esquema.caracter,
      autorizado: Esquema.numero,
      utilizadoIncide: Esquema.numero,
      utilizadoNaoIncide: Esquema.numero,
      aUtilizar: Esquema.numero
    ])
  ),
  linhaResumo: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                    cpf: Esquema.caracter,
                                    funcao: Esquema.caracter,
                                    complemento: Esquema.caracter ]),
  siaficIdentificacao: Esquema.caracter
];

// Cria a fonte dinâmica propriamente dita
fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros inseridos pelo usuário
idAlt = parametros.id.selecionados.valor
isAmbiente = (Integer.valueOf(idAlt[0]) == 0) ? false : true
consolidado = parametros.consolidado?.selecionado?.valor?:nulo;
p_entidadeId = parametros.p_entidadeId?.valor?:nulo;
dataInicial = parametros.dataInicial.valor;
anoInicial = dataInicial?.ano
dataFinal = parametros.dataFinal.valor;
anoFinal = dataFinal?.ano
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_nivelAcao = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null
p_conteudo_acao = parametros?.p_conteudo_acao?.selecionados?.valor?:[]
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[]
p_demonstraLimite = parametros.p_demonstraLimite.selecionado.valor

numeroAtoAutorizativo = parametros.numeroAtoAutorizativo?.selecionados.valor?:nulo;
numeroAtoAbertura = parametros.numeroAtoAbertura?.selecionados.valor?:nulo;

p_tipoCredito = parametros.tipoCredito?.valor?:nulo;
p_recursoCredito = parametros.p_recursoCredito?.selecionados?.valor?:nulo;
origemCredito = parametros.origemCredito?.valor?:nulo;
p_recursoOrigem = parametros.p_recursoOrigem?.selecionados?.valor?:nulo;

p_numeroDespesa = parametros.p_numeroDespesa?.valor?:nulo;
p_natureza = parametros.p_natureza?.valor?:nulo;
p_organograma = parametros.p_organograma?.selecionados.valor?:nulo;
p_funcao = parametros.p_funcao?.selecionados?.valor?:nulo;
p_subfuncao = parametros.p_subFuncao?.selecionados?.valor?:nulo;
p_programa = parametros.p_programa?.selecionados?.valor?:nulo;
p_acao = parametros.p_acao?.selecionados?.valor?:nulo;
codigoAssinatura = parametros.codigoAssinatura?.valor?:nulo;
p_status = parametros.p_status.selecionado?:nulo;
p_status = p_status?.toString()

ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

if(isAmbiente == false && (dataInicial == null || dataFinal == null || consolidado == null || p_status == null)){
  suspender("\n[ERRO] - Para emissão a emissão do relatório, é necessário informar o Status da alteração, se a emissão será consolidada ou não, além das datas inicial e final!")
}

if(isAmbiente){
  for(e in Dados.contabilidade.v1.creditosOrcamentarios.busca(campos: "exercicio.ano", criterio: "id = ${idAlt[0]}")){
    exercicio = e.exercicio.ano
    dataInicial = Datas.data(exercicio,1,1)
    dataFinal = Datas.data(exercicio,12,31)
    anoInicial = exercicio
    anoFinal = exercicio
    consolidado = 'S'
    p_status = 'T'
    break;
  }
}else{
  exercicio = Numeros.numero(dataFinal.format("yyyy"));
}

// ORGANOGRAMAS
if(p_conteudo_organograma.size() > 0 && p_nivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(p_organograma != null && p_conteudo_organograma.size() > 0){ // quando tiver filtro por organograma e por nível deve 
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}


def filtroListOrg = [];
def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configOrganograma(id)",criterio : "exercicio.ano = $exercicio", primeiro : true)?.configOrganograma?.id?:null
def niveisOrganogramas = []
if(p_conteudo_organograma.size() > 0){
  if(idConfigOrganograma == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de organograma valida!")
  }
  niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigOrganograma"
  ).collect{it}.sort{it.nivel}
  for(it in p_conteudo_organograma){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível organograma' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisOrganogramas.findAll{it.nivel < p_nivelOrganograma}.size() > 0) ? niveisOrganogramas.findAll{it.nivel < p_nivelOrganograma}.digitos.sum() : 0
  def nvOrganograma = niveisOrganogramas.find{it.nivel == p_nivelOrganograma}
  for(it in p_conteudo_organograma){
    def aux = nvOrganograma.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do organograma informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvOrganograma.nivel}-${nvOrganograma.descricao}' aceita no máximo ${nvOrganograma.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroListOrg.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}

// AÇÕES
if(p_conteudo_acao.size() > 0 && p_nivelAcao == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do ação, é necessário selecionar um nível!")
}
if(p_acao != null && p_conteudo_acao.size() > 0){ // quando tiver filtro por acao e por nível deve 
  suspender("\n[ERRO] - Não podemos aplicar o filtro por ação e por conteúdo do nível de um ação ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}


def filtroListAcao = [];
def idConfigAcao = Dados.contabilidade.v1.acoes.busca(criterio: "ppa.quadrienio.inicio <= $exercicio and ppa.quadrienio.fim >= $exercicio", campos: "configuracaoAcao(id)", primeiro : true)?.configuracaoAcao?.id?:null
def niveisAcoes = []
if(p_conteudo_acao.size() > 0){
  if(idConfigAcao == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de ação valida!")
  }
  niveisAcoes = Dados.contabilidade.v1.niveisConfiguracoesAcoes.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracaoAcao.id = $idConfigAcao"
  ).collect{it}.sort{it.nivel}
  for(it in p_conteudo_acao){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível ação' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisAcoes.findAll{it.nivel < p_nivelAcao}.size() > 0) ? niveisAcoes.findAll{it.nivel < p_nivelAcao}.digitos.sum() : 0
  def nvAcao = niveisAcoes.find{it.nivel == p_nivelAcao}
  for(it in p_conteudo_acao){
    def aux = nvAcao.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do ação informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvAcao.nivel}-${nvAcao.descricao}' aceita no máximo ${nvAcao.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroListAcao.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}

//imprimir ">> 2 <<"
// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = true;

if(mostraLog){
  imprimir "PARAMETROS DE EMISSAO"
  imprimir"consolidado: $consolidado | p_entidadeId: $p_entidadeId | dataInicial: $dataInicial | dataFinal: $dataFinal | numeroAtoAutorizativo: $numeroAtoAutorizativo | numeroAtoAbertura: $numeroAtoAbertura | p_tipoCredito: $p_tipoCredito | p_recursoCredito: $p_recursoCredito | origemCredito: $origemCredito | p_recursoOrigem: $p_recursoOrigem | p_numeroDespesa: $p_numeroDespesa | p_natureza: $p_natureza | p_organograma: $p_organograma | p_funcao: $p_funcao | p_subfuncao: $p_subfuncao | p_programa: $p_programa | p_acao: $p_acao | codigoAssinatura: $codigoAssinatura | exercicio: $exercicio |"
  imprimir "FIM PARAMETROS DE EMISSAO"
}

//montando dados para executar o filtro do organograma corretamente
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
  idOrganograma = idOrganograma.id;

if(p_organograma){ p_organograma = p_organograma.sort{it} }


idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
  mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);


// Adiciona filtros obrigatórios
periodoIni = Datas.formatar(dataInicial,'dd/MM/yyyy')
periodoFim = Datas.formatar(dataFinal,'dd/MM/yyyy')
periodo = ("Período de " + (dataInicial) + " a " + (dataFinal));

if(mostraLog){ imprimir "periodo: $periodo" }

dataInicial = Datas.formatar(dataInicial,'yyyy-MM-dd')
dataFinal = Datas.formatar(dataFinal,'yyyy-MM-dd')

if(p_entidadeId){ p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("") }

if(numeroAtoAutorizativo){ numeroAtoAutorizativo = numeroAtoAutorizativo.join(",") }

if(numeroAtoAbertura){ numeroAtoAbertura = numeroAtoAbertura.join(",") }

if(p_tipoCredito){ p_tipoCredito = p_tipoCredito.replace(",","','") }

//if(origemCredito){ origemCredito = origemCredito.replace(",","','") }

if(p_numeroDespesa){ p_numeroDespesa = ("" + p_numeroDespesa).expressao(~/[\[\]]/).substituirPor("") }

if(p_natureza){ p_natureza = p_natureza.dividir(~/,/) }

if(p_organograma){ p_organograma = p_organograma.join(",") }

if(p_funcao){ p_funcao = p_funcao.join(",") }

if(p_subfuncao){ p_subfuncao = p_subfuncao.join(",") }

if(p_programa){ p_programa = p_programa.join(",") }

//if(p_acao){ p_acao = p_acao.join(",") }


fonteCreditoPropOrcam = Dados.contabilidade.v1.creditoPropostaOrcamentaria;
fonteCreditosOrcamentarios = Dados.contabilidade.v1.creditosOrcamentarios;

p_acao_aux = "";
mapa = [:]
mapaAux = [:]
listaOrigens = []
listaCreditos = []
listaOrigensNI = []
listaAssinaturas = []
listaOrigemCreditos = []
listaIdsAltOrcamentaria = []
listaIdsCredOrcament = [0]

criterioOrigensCredOrcamVinculo = ''
criterioCreditoOrc = "exercicio.ano >= $anoInicial and exercicio.ano <= $anoFinal"

criterioCreditoPropOrcam = "((propostaOrcamentaria.dataSancao >= $dataInicial and propostaOrcamentaria.dataSancao <= $dataFinal) or (propostaOrcamentaria.dataEnvioLegislativo >= $dataInicial and propostaOrcamentaria.dataEnvioLegislativo <= $dataFinal) or (propostaOrcamentaria.dataSancao is null))"
criterioCreditoPropOrcamaAux = criterioCreditoPropOrcam

//criterioOrigensCredOrcamVinculo  = "creditoOrcamentario.dataSancao >= $dataInicial and creditoOrcamentario.dataSancao <= $dataFinal"
//criterioOrigens = "(creditoOrcamentario.dataSancao >= $dataInicial and creditoOrcamentario.dataSancao <= $dataFinal)"
criterioOrigens = "creditoOrcamentario.exercicio.ano >= $anoInicial and creditoOrcamentario.exercicio.ano <= $anoFinal"

if(origemCredito){ 
  criterioOrigens += " and origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.id in ($origemCredito)"
  criterioOrigensCredOrcamVinculo += "origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.id in ($origemCredito)"
}

if(p_entidadeId){ 
  criterioCreditoPropOrcam += " and (creditoOrcamentario.despesa.entidade.id in ($p_entidadeId))"  
  criterioOrigens += " and despesa.entidade.id in ($p_entidadeId)" 
  criterioCreditoOrc += " and despesa.entidade.id in ($p_entidadeId)"
}

criterioAuxOrigens = ''

if(numeroAtoAutorizativo){ 
  criterioCreditoPropOrcam += " and propostaOrcamentaria.atoAutorizativo.id in ($numeroAtoAutorizativo)"   
  criterioAuxOrigens = "propostaOrcamentaria.atoAutorizativo.id in ($numeroAtoAutorizativo)"
}

if(numeroAtoAbertura){ 
  criterioCreditoPropOrcam += " and propostaOrcamentaria.atoAbertura.id in ($numeroAtoAbertura)"  
  if(criterioAuxOrigens != ''){
    criterioAuxOrigens += " and propostaOrcamentaria.atoAbertura.id in ($numeroAtoAbertura)"
  }else{
    criterioAuxOrigens = "propostaOrcamentaria.atoAbertura.id in ($numeroAtoAbertura)"
  }
  
}

if(p_tipoCredito){ 
  criterioCreditoPropOrcam += " and creditoOrcamentario.via in ('$p_tipoCredito')"  
  criterioOrigens += " and creditoOrcamentario.via in ('$p_tipoCredito')"
  criterioCreditoOrc += " and via in ($p_tipoCredito)"
  
  if(criterioOrigensCredOrcamVinculo == ''){
    criterioOrigensCredOrcamVinculo += "creditoOrcamentario.via in ('$p_tipoCredito')"
  }else{
    criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.via in ('$p_tipoCredito')" 
  }
}

if(p_numeroDespesa){ 
  criterioCreditoPropOrcam += " and creditoOrcamentario.despesa.numero in ($p_numeroDespesa)"  
  criterioOrigens += " and creditoOrcamentario.despesa.numero in ($p_numeroDespesa)"
  criterioCreditoOrc += " and despesa.numero in ($p_numeroDespesa)"
  
  if(criterioOrigensCredOrcamVinculo == ''){
    criterioOrigensCredOrcamVinculo += "creditoOrcamentario.despesa.numero in ($p_numeroDespesa)"
  }else{
    criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.despesa.numero in ($p_numeroDespesa)"
  }
}

if(p_organograma){ 
  criterioCreditoPropOrcam += " and (creditoOrcamentario.despesa.organograma.id in ($p_organograma))"
  if(!p_entidadeId){
    //criterioCreditoPropOrcam += ")"
  }
  criterioOrigens += " and creditoOrcamentario.despesa.organograma.id in ($p_organograma)"
  criterioCreditoOrc += " and despesa.organograma.id in ($p_organograma)"
  
  if(criterioOrigensCredOrcamVinculo == ''){
    criterioOrigensCredOrcamVinculo += "creditoOrcamentario.despesa.organograma.id in ($p_organograma)"
  }else{
    criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.despesa.organograma.id in ($p_organograma)"
  }
} else {
  if(p_entidadeId){
    // imprimir "criterioCreditoPropOrcam antess: " + criterioCreditoPropOrcam
    // criterioCreditoPropOrcam = criterioCreditoPropOrcam.substring(0, criterioCreditoPropOrcam.length() - 1)
  }
}

if(p_funcao){ 
  criterioCreditoPropOrcam += " and creditoOrcamentario.despesa.funcao.id in ($p_funcao)" 
  criterioOrigens += " and creditoOrcamentario.despesa.funcao.id in ($p_funcao)"
  criterioCreditoOrc += " and despesa.funcao.id in ($p_funcao)"
  
  if(criterioOrigensCredOrcamVinculo == ''){
    criterioOrigensCredOrcamVinculo += "creditoOrcamentario.despesa.funcao.id in ($p_funcao)"
  }else{
    criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.despesa.funcao.id in ($p_funcao)" 
  }
}

if(p_subfuncao){ 
  criterioCreditoPropOrcam += " and creditoOrcamentario.despesa.subfuncao.id in ($p_subfuncao)" 
  criterioOrigens += " and creditoOrcamentario.despesa.subfuncao.id in ($p_subfuncao)"
  criterioCreditoOrc += " and despesa.subfuncao.id in ($p_subfuncao)" 
  
  if(criterioOrigensCredOrcamVinculo == ''){
    criterioOrigensCredOrcamVinculo += "creditoOrcamentario.despesa.subfuncao.id in ($p_subfuncao)"
  }else{
    criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.despesa.subfuncao.id in ($p_subfuncao)"
  }
}

if(p_programa){ 
  criterioCreditoPropOrcam += " and creditoOrcamentario.despesa.programa.id in ($p_programa)"   
  criterioOrigens += " and creditoOrcamentario.despesa.programa.id in ($p_programa)"
  criterioCreditoOrc += " and despesa.programa.id in ($p_programa)"
  
  if(criterioOrigensCredOrcamVinculo == ''){
    criterioOrigensCredOrcamVinculo += "creditoOrcamentario.despesa.programa.id in ($p_programa)"
  }else{
    criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.despesa.programa.id in ($p_programa)"
  }
}

if(p_acao) {
  criterioCreditoOrc += " and (" 
  
  if(criterioOrigensCredOrcamVinculo == ''){
    criterioOrigensCredOrcamVinculo += "("
  }else{
    criterioOrigensCredOrcamVinculo += " and ("
  }
  
  criterioCreditoPropOrcam += " and ("
  criterioOrigens += " and ("
  
  for(item in p_acao){
    if(p_acao_aux != ""){p_acao_aux += ","}
    p_acao_aux += "'$item'"
  }
  
  fonteConfigAcao = Dados.contabilidade.v1.acoes;
  camposConfigAcao = "configuracaoAcao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigAcao = "configuracao.id = $idConfigAcao and numero in ($p_acao_aux)"
  
  //percorre a fonte de ações para identificar o numero formatado
  def index = 0
  for(configAcao in fonteConfigAcao.busca(campos:camposConfigAcao,criterio:criterioConfigAcao,ordenacao:"numero asc")){
    for(item in p_acao){
      if(configAcao.numero == item){
        numAcao = configAcao.numeroFormatadoReduzido;
        o =  Caracteres.substituir(numAcao,".", "");
        if(index == 0){
          criterioCreditoPropOrcam += "creditoOrcamentario.despesa.acao.numero like '$o%'"          
          criterioOrigens += "creditoOrcamentario.despesa.acao.numero like '$o%'"
          criterioCreditoOrc += "despesa.acao.numero like '$o%'"
          criterioOrigensCredOrcamVinculo += "creditoOrcamentario.despesa.acao.numero like '$o%'"
        } else {
          criterioCreditoPropOrcam +=" or creditoOrcamentario.despesa.acao.numero like '$o%'"
          criterioOrigens +=" or creditoOrcamentario.despesa.acao.numero like '$o%'"
          criterioCreditoOrc += " or despesa.acao.numero like '$o%'"
          criterioOrigensCredOrcamVinculo += " or creditoOrcamentario.despesa.acao.numero like '$o%'"
        }
        break;
      }
      index++
        }
  }
  
  criterioCreditoPropOrcam += ")"  
  criterioOrigens += ")"
  criterioCreditoOrc += ")"
  criterioOrigensCredOrcamVinculo += ")"
}

if(p_conteudo_organograma.size() > 0) {
  criterioCreditoPropOrcam += " and (${filtroListOrg.collect{"creditoOrcamentario.despesa.organograma.${it}"}.join(' or ')})"
  criterioOrigens += " and (${filtroListOrg.collect{"creditoOrcamentario.despesa.organograma.${it}"}.join(' or ')})"
  criterioCreditoOrc += " and (${filtroListOrg.collect{"despesa.organograma.${it}"}.join(' or ')})"
  
  
  if(criterioOrigensCredOrcamVinculo == ''){
    criterioOrigensCredOrcamVinculo += "(${filtroListOrg.collect{"creditoOrcamentario.despesa.organograma.${it}"}.join(' or ')})"
  }else{
    criterioOrigensCredOrcamVinculo += " and (${filtroListOrg.collect{"creditoOrcamentario.despesa.organograma.${it}"}.join(' or ')})"
  }
}

if(p_conteudo_acao.size() > 0) {
  criterioCreditoPropOrcam += " and (${filtroListAcao.collect{"creditoOrcamentario.despesa.acao.${it}"}.join(' or ')})"
  criterioOrigens += " and (${filtroListAcao.collect{"creditoOrcamentario.despesa.acao.${it}"}.join(' or ')})"
  criterioCreditoOrc += " and (${filtroListAcao.collect{"despesa.acao.${it}"}.join(' or ')})"
  
  if(criterioOrigensCredOrcamVinculo == ''){
    criterioOrigensCredOrcamVinculo += "(${filtroListAcao.collect{"creditoOrcamentario.despesa.acao.${it}"}.join(' or ')})"
  }else{
    criterioOrigensCredOrcamVinculo += " and (${filtroListAcao.collect{"creditoOrcamentario.despesa.acao.${it}"}.join(' or ')})"
  }
}

if(p_natureza){
  criterioCreditoOrc += " and (" 
  
  if(criterioOrigensCredOrcamVinculo == ''){
    criterioOrigensCredOrcamVinculo += "("
  }else{
    criterioOrigensCredOrcamVinculo += " and ("
  }
  
  criterioCreditoPropOrcam += " and ("
  criterioOrigens += " and ("
  percorrer(p_natureza){
    if(indice == 0){
      criterioCreditoPropOrcam += "creditoOrcamentario.despesa.natureza.numero like '$item%'"
      criterioOrigens += "creditoOrcamentario.despesa.natureza.numero like '$item%'"
      criterioCreditoOrc += "despesa.natureza.numero like '$item%'"
      criterioOrigensCredOrcamVinculo += "creditoOrcamentario.despesa.natureza.numero like '$item%'"
    }else{
      criterioCreditoPropOrcam += " or creditoOrcamentario.despesa.natureza.numero like '$item%'"
      criterioOrigens += " or creditoOrcamentario.despesa.natureza.numero like '$item%'"
      criterioCreditoOrc += " or despesa.natureza.numero like '$item%'"
      criterioOrigensCredOrcamVinculo += " or creditoOrcamentario.despesa.natureza.numero like '$item%'"
    }    
  }
  criterioCreditoPropOrcam += ")"
  criterioOrigens += ")"
  criterioCreditoOrc += ")"
  criterioOrigensCredOrcamVinculo += ")"
}

criterioCreditoPropOrcamAux = criterioCreditoPropOrcam
criterioOrigensAux = criterioOrigens

if(p_entidadeId){    
  if((numeroAtoAutorizativo || numeroAtoAbertura) && p_status != 'E'){
    //imprimir criterioAuxOrigens
    idsCreditos = fonteCreditoPropOrcam.busca(criterio: criterioAuxOrigens, campos: "creditoOrcamentario(id)").collect{it.creditoOrcamentario.id}
    
    if (idsCreditos) {
      idsCreditos.collate(100).each{ itemCollate1 ->
        criterioOrigensAux = criterioOrigens
        criterioOrigensAux += " and creditoOrcamentario.id in (${itemCollate1.join(', ')})"       
        fonteOrigensCreditosOrcamentariosVinculos = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
        idCreditosOrigens = fonteOrigensCreditosOrcamentariosVinculos.busca(criterio: criterioOrigensAux, campos: "creditoOrcamentario(id)").collect{it.creditoOrcamentario.id}
        //idCreditosOrigens = []
        if(idCreditosOrigens.size() == 0){
          //criterioCreditoPropOrcam += ")"
        }
        if(idCreditosOrigens.size() > 0){
          
          idCreditosOrigens.collate(100).each{ itemCollate2 ->
            criterioCreditoPropOrcamAux = criterioCreditoPropOrcam
            criterioCreditoOrcAux = criterioCreditoOrc
            criterioCreditoPropOrcamAux += " or (id in (${itemCollate2.unique().join(', ')}))"
            criterioCreditoOrcAux += " or (id in (${idCreditosOrigens.unique().join(', ')}))"
          }                   
        }
      }      
    } else {
      criterioOrigens += " and creditoOrcamentario.id = 0"
      fonteOrigensCreditosOrcamentariosVinculos = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
      idCreditosOrigens = fonteOrigensCreditosOrcamentariosVinculos.busca(criterio: criterioOrigens, campos: "creditoOrcamentario(id)").collect{it.creditoOrcamentario.id}
      //idCreditosOrigens = []
      if(idCreditosOrigens.size() == 0){
        //criterioCreditoPropOrcam += ")"
      }
      if(idCreditosOrigens.size() > 0){
        criterioCreditoPropOrcam += " or (id in (${idCreditosOrigens.unique().join(', ')}))"
        criterioCreditoOrc += " or (id in (${idCreditosOrigens.unique().join(', ')}))"
      }
    }
  }
}

if(isAmbiente){
  criterioCreditoPropOrcam = "id in (${idAlt.join(',')})"
  criterioCreditoOrc = "id in (${idAlt.join(',')})"
}


if(p_status == 'T' || p_status == 'E'){
  
  ordenacaoCreditoOrcam = "despesa.entidade.id, dataSancao"
  
  dadosCreditosOrcamentarios = fonteCreditosOrcamentarios.busca(criterio: criterioCreditoOrc, ordenacao: ordenacaoCreditoOrcam, campos: "dataSancao, id, exercicio(ano), valor, situacao, via, tipo, despesa(entidade(nome), organograma(numero, organogramaPai(numero)))").each{ itemCreditosOrcamentarios ->
    
    if(!itemCreditosOrcamentarios.situacao){
      return 
    }
    
    numeroOrgao = itemCreditosOrcamentarios.despesa.organograma.organogramaPai.numero
    numeroUnidade = itemCreditosOrcamentarios.despesa.organograma.numero
    dataRegistro = itemCreditosOrcamentarios.dataSancao
    
    if(itemCreditosOrcamentarios.situacao == 'PROPOSTA_CONCLUIDA'){
      return
    }
    
    listaIdsCredOrcament << itemCreditosOrcamentarios.id
    
    idAltOrcamentaria = itemCreditosOrcamentarios.id
    totalCredito = itemCreditosOrcamentarios.valor
    
    tipoCredito = ""
    switch(itemCreditosOrcamentarios.via){
      case "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR": tipoCredito = "Crédito suplementar"
      break
      case "ABERTURA_CREDITO_ADICIONAL_ESPECIAL": tipoCredito = "Crédito especial"
      break
      case "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO": tipoCredito = "Crédito extraordinário"
      break
      case "REABERTURA_CREDITO_ADICIONAL_ESPECIAL": tipoCredito = "Reabertura de crédito especial"
      break
      case "REABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO": tipoCredito = "Reabertura de crédito extraord."
      break
      case "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_ESPECIAL": tipoCredito = "Reab. suplem. de créd. especial"
      break
      case "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_EXTRAORDINARIO": tipoCredito = "Reab. suplem. de créd. extraord."
      break
      case "REMANEJAMENTO_RECURSOS_ORCAMENTARIOS": tipoCredito = "Remanejamento"
      break
      case "TRANSPOSICAO_RECURSOS_ORCAMENTARIOS": tipoCredito = "Transposição"
      break
      case "TRANSFERENCIAS_RECURSOS_ORCAMENTARIOS": tipoCredito = "Transferência"
      break
      case "ALTERACAO_CLASSIFICATORIA": tipoCredito = "Alteração classificatória"
      break
      default: tipoCredito = "Não identificado"
    }
    
    if(mapaAux[idAltOrcamentaria]){ //pedro.correa: este if parece inutil, já que é um percorrer de crédito orçam e a chave é o id do crédito
      mapaAux[idAltOrcamentaria] << [ nomeEntidade: mapaAux[idAltOrcamentaria].nomeEntidade,
                                     numeroOrgao: numeroOrgao,
                                     numeroUnidade: numeroUnidade,
                                     dataRegistro: dataRegistro,
                                     dataPublicacao: mapaAux[idAltOrcamentaria].dataPublicacao,
                                     dataPublicacaoSort: mapaAux[idAltOrcamentaria].dataPublicacao,
                                     atoAutorizativo: mapaAux[idAltOrcamentaria].atoAutorizativo,
                                     atoAbertura: mapaAux[idAltOrcamentaria].atoAbertura,
                                     tipoCredito: mapaAux[idAltOrcamentaria].tipoCredito,
                                     totalCredito: mapaAux[idAltOrcamentaria].totalCredito + totalCredito ]
    }else{
      mapaAux[idAltOrcamentaria] = [ nomeEntidade: itemCreditosOrcamentarios.despesa.entidade.nome,
                                    numeroOrgao: numeroOrgao,
                                    numeroUnidade: numeroUnidade,
                                    dataRegistro: dataRegistro,
                                    dataPublicacao: '',
                                    dataPublicacaoSort: null,
                                    atoAutorizativo: '',
                                    atoAbertura: '',
                                    tipoCredito: tipoCredito,
                                    totalCredito: totalCredito,
                                    nomeEntidadeOrigem: "" ]
    }
  }
}

if(p_status == 'T' || p_status == 'P' || p_status == 'L' || p_status == 'S'){
  
  ordenacaoCreditoPropOrcam = "creditoOrcamentario.despesa.entidade.id, propostaOrcamentaria.dataSancao"
  
  if(mostraLog){ imprimir "criterioCreditoPropOrcam: $criterioCreditoPropOrcam" }
  
  //imprimir ">> 3 <<"
  
  camposCreditoPropOrcam = "creditoOrcamentario.despesa.entidade(nome, id), creditoOrcamentario(id, valor, finalidade, dataSancao, situacao, via, tipo, motivo), propostaOrcamentaria.atoAutorizativo(numero, dataSancao, anoCriacao), propostaOrcamentaria.atoAbertura(numero, anoCriacao), propostaOrcamentaria(id, titulo, subtitulo, situacao, dataEnvioLegislativo, dataSancao, dataConclusao), creditoOrcamentario(despesa(organograma(numero, organogramaPai(numero))))"
  //imprimir criterioCreditoPropOrcam
  //criterioCreditoPropOrcam = "((propostaOrcamentaria.dataSancao >= $dataInicial and propostaOrcamentaria.dataSancao <= $dataFinal) or 
  //(propostaOrcamentaria.dataEnvioLegislativo >= $dataInicial and propostaOrcamentaria.dataEnvioLegislativo <= $dataFinal) or (
  //propostaOrcamentaria.dataSancao is null))"
  //imprimir "criterioCreditoPropOrcam FIM: " + criterioCreditoPropOrcam
  //criterioCreditoPropOrcam = "((propostaOrcamentaria.dataSancao >= 2024-01-01 and propostaOrcamentaria.dataSancao <= 2024-12-31) or (propostaOrcamentaria.dataEnvioLegislativo >= 2024-01-01 and propostaOrcamentaria.dataEnvioLegislativo <= 2024-12-31) or (propostaOrcamentaria.dataSancao is null)) and (creditoOrcamentario.despesa.entidade.id in (1635)) and (creditoOrcamentario.despesa.organograma.id in (144442,144443,144444,144445)) or (id in (1197354, 1203125, 1203138, 1274828, 1283099, 1283733, 1290385, 1290387, 1302338, 1307768, 1317124, 1321701, 1321744))"
  //imprimir criterioCreditoPropOrcamAux
  dadosCreditoPropOrcam = fonteCreditoPropOrcam.busca(campos: camposCreditoPropOrcam, criterio: criterioCreditoPropOrcam, ordenacao: ordenacaoCreditoPropOrcam)
  
  for(itemCreditoPropOrcam in dadosCreditoPropOrcam){
    numeroOrgao = itemCreditoPropOrcam.creditoOrcamentario.despesa.organograma.organogramaPai.numero
    numeroUnidade = itemCreditoPropOrcam.creditoOrcamentario.despesa.organograma.numero
    dataRegistro = itemCreditoPropOrcam.creditoOrcamentario.dataSancao
    
    dataPublicacao = ''
    atoAutorizativo = ''
    atoAbertura = ''
    
    if(p_status == 'P'){
      if(!itemCreditoPropOrcam.propostaOrcamentaria.situacao.equals('CONCLUIDA')){
        continue
      }
    }
    
    if(p_status == 'L'){
      if(itemCreditoPropOrcam.propostaOrcamentaria.situacao != 'NO_LEGISLATIVO'){
        continue
      }
    }
    
    if(p_status.toString() == 'S'){
      if(itemCreditoPropOrcam.propostaOrcamentaria.situacao != 'SANCIONADA'){
        continue
      }
    }
    
    listaIdsCredOrcament << itemCreditoPropOrcam.creditoOrcamentario.id
    
    idAltOrcamentaria = itemCreditoPropOrcam.id
    totalCredito = itemCreditoPropOrcam.creditoOrcamentario.valor
    
    tipoCredito = ""
    switch(itemCreditoPropOrcam.creditoOrcamentario.via){
      case "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR": tipoCredito = "Crédito suplementar"
      break
      case "ABERTURA_CREDITO_ADICIONAL_ESPECIAL": tipoCredito = "Crédito especial"
      break
      case "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO": tipoCredito = "Crédito extraordinário"
      break
      case "REABERTURA_CREDITO_ADICIONAL_ESPECIAL": tipoCredito = "Reabertura de crédito especial"
      break
      case "REABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO": tipoCredito = "Reabertura de crédito extraord."
      break
      case "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_ESPECIAL": tipoCredito = "Reab. suplem. de créd. especial"
      break
      case "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_EXTRAORDINARIO": tipoCredito = "Reab. suplem. de créd. extraord."
      break
      case "REMANEJAMENTO_RECURSOS_ORCAMENTARIOS": tipoCredito = "Remanejamento"
      break
      case "TRANSPOSICAO_RECURSOS_ORCAMENTARIOS": tipoCredito = "Transposição"
      break
      case "TRANSFERENCIAS_RECURSOS_ORCAMENTARIOS": tipoCredito = "Transferência"
      break
      case "ALTERACAO_CLASSIFICATORIA": tipoCredito = "Alteração classificatória"
      break
      default: tipoCredito = "Não identificado"
    }
    
    //? @CON-118564: Removida a dataPublicacaoSort da validação do ano, para que também seja populada com 1800/01/01, quando proposta ainda não estiver aprovada
    dataPublicacaoSort = itemCreditoPropOrcam.propostaOrcamentaria.dataSancao
    if(itemCreditoPropOrcam.propostaOrcamentaria.dataSancao.ano > 1800){
      dataPublicacao = itemCreditoPropOrcam.propostaOrcamentaria.dataSancao.formatar('dd/MM/yyyy')
      atoAutorizativo = itemCreditoPropOrcam.propostaOrcamentaria.atoAutorizativo.numero + "/" + itemCreditoPropOrcam.propostaOrcamentaria.atoAutorizativo.anoCriacao
      atoAbertura = itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.numero + "/" + itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.anoCriacao
    }
    
    if(mapaAux[idAltOrcamentaria]){
      mapaAux[idAltOrcamentaria] << [ nomeEntidade: mapaAux[idAltOrcamentaria].nomeEntidade,
                                     numeroOrgao: numeroOrgao,
                                     numeroUnidade: numeroUnidade,
                                     dataRegistro: dataRegistro,
                                     dataPublicacao: mapaAux[idAltOrcamentaria].dataPublicacao,
                                     dataPublicacaoSort: mapaAux[idAltOrcamentaria].dataPublicacao,
                                     atoAutorizativo: mapaAux[idAltOrcamentaria].atoAutorizativo,
                                     atoAbertura: mapaAux[idAltOrcamentaria].atoAbertura,
                                     tipoCredito: mapaAux[idAltOrcamentaria].tipoCredito,
                                     totalCredito: mapaAux[idAltOrcamentaria].totalCredito + totalCredito ]
    }else{
      mapaAux[idAltOrcamentaria] = [ nomeEntidade: itemCreditoPropOrcam.creditoOrcamentario.despesa.entidade.nome,
                                    numeroOrgao: numeroOrgao,
                                    numeroUnidade: numeroUnidade,
                                    dataRegistro: dataRegistro,
                                    dataPublicacao: dataPublicacao,
                                    dataPublicacaoSort: dataPublicacaoSort,
                                    atoAutorizativo: atoAutorizativo,
                                    atoAbertura: atoAbertura,
                                    tipoCredito: tipoCredito,
                                    totalCredito: totalCredito,
                                    nomeEntidadeOrigem: "" ]
    }     
  }  
}

mapaAux.keySet().collate(200).each{ ids ->	 
  if(origemCredito){
    fonteOrigensCredOrcamVinculo = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
    camposOrigensCredOrcamVinculo = "creditoOrcamentario.id, origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento"
    criterioOrigensCredOrcamVinculo = "origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.id in ($origemCredito)"
    criterioOrigensCredOrcamVinculoAux = criterioOrigensCredOrcamVinculo + " and creditoOrcamentario.id in (${ids.join(',')})"
    dadosOrigensCredOrcamVinculo = fonteOrigensCredOrcamVinculo.busca(campos: camposOrigensCredOrcamVinculo, criterio: criterioOrigensCredOrcamVinculoAux)
    
    for(itemOrigensCredOrcamVinculo in dadosOrigensCredOrcamVinculo){
      listaIdsAltOrcamentaria << itemOrigensCredOrcamVinculo.creditoOrcamentario.id
    }
  }else{
    listaIdsAltOrcamentaria += ids
  }
}

listaIdsAltOrcamentaria.each{ item ->
  chave = [ idAltOrcamentaria: item ]
  mapa[chave] = mapaAux[item]
}

listaIdsAltOrcamentaria = listaIdsAltOrcamentaria.unique();

if(mostraLog){ imprimir "listaIdsAltOrcamentaria: " + listaIdsAltOrcamentaria }


if(listaIdsAltOrcamentaria.size() > 0 ){
  
  for(ids in listaIdsAltOrcamentaria.collate(500)){
    
    idsAltOrcamentaria = ids.join(",");
    
    fonteRecCredOrcam = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
    camposRecCredOrcam = "creditoOrcamentario(id,dataSancao,situacao, despesa(numero, entidade(id,nome), organograma(numero), funcao(numero), subfuncao(numero), programa(numero), acao(descricao, numero), natureza(numero, descricao))), recursoVinculo(id,valor, recurso(id,numero,descricao,tipo,superavitFinanceiro))"
    criterioRecCredOrcam = "creditoOrcamentario.id in ($idsAltOrcamentaria)"
    
    if(p_recursoCredito){
      recursoCredito = ("" + p_recursoCredito).expressao(~/[\[\]]/).substituirPor("'").replaceAll(",","','").replaceAll(" ","");
      criterioRecCredOrcam += " and recursoVinculo.recurso.numero in ($recursoCredito)";
    }
    
    ordenacaoRecCredOrcam = "creditoOrcamentario.despesa.entidade.id, creditoOrcamentario.id, recursoVinculo.recurso.numero"
    
    if(mostraLog){ imprimir "criterioRecCredOrcam: $criterioRecCredOrcam" }
    
    dadosRecCredOrcam = fonteRecCredOrcam.busca(campos: camposRecCredOrcam, 
                                                criterio: criterioRecCredOrcam,
                                                ordenacao: ordenacaoRecCredOrcam)
    
    for(itemRecCredOrcam in dadosRecCredOrcam){
      
      listaCreditos = [];
      
      idAltOrcamentaria = itemRecCredOrcam.creditoOrcamentario.id
      //idRecursoCredito = itemRecCredOrcam.recursoVinculo.recurso.id
      orgaoCredito = itemRecCredOrcam.creditoOrcamentario.despesa.organograma.numero?.take(2)?:""
      unidadeCredito = itemRecCredOrcam.creditoOrcamentario.despesa.organograma.numero?.drop(2).take(3)?:""
      funcaoCredito = itemRecCredOrcam.creditoOrcamentario.despesa.funcao.numero?:""
      subfuncaoCredito = itemRecCredOrcam.creditoOrcamentario.despesa.subfuncao.numero?:""
      programaCredito = itemRecCredOrcam.creditoOrcamentario.despesa.programa.numero?:""
      acaoCredito = itemRecCredOrcam.creditoOrcamentario.despesa.acao.numero?:""
      naturezaCredito = itemRecCredOrcam.creditoOrcamentario.despesa.natureza.numero ? utilitarios.formatarCampo(mascaraNaturezaDespesa, itemRecCredOrcam.creditoOrcamentario.despesa.natureza.numero) : ""
      recursoCredito = utilitarios.formatarCampo(mascaraRecurso, itemRecCredOrcam.recursoVinculo.recurso.numero)
      valorCredito = itemRecCredOrcam.recursoVinculo.valor
      numeroDespesaCredito = itemRecCredOrcam.creditoOrcamentario?.despesa?.numero?:"-"
      
      //descricaoAcaoCredito = itemRecCredOrcam.creditoOrcamentario.despesa.acao.descricao
      //numeroAcaoCredito = itemRecCredOrcam.creditoOrcamentario.despesa.acao.numero ?: ""
      //numeroDespesaCredito = itemRecCredOrcam.creditoOrcamentario.despesa.natureza.numero ? utilitarios.formatarCampo(mascaraNaturezaDespesa, itemRecCredOrcam.creditoOrcamentario.despesa.natureza.numero) : ""
      //descricaoDespesaCredito =itemRecCredOrcam.creditoOrcamentario.despesa.natureza.descricao
      
      chave = [ idAltOrcamentaria: idAltOrcamentaria ]
      
      if(mapa[chave]){
        imprimir "A811"
        if(mapa[chave].listaCreditos){
          
          listaCreditos = mapa[chave].listaCreditos
          
          listaCreditos << [
            //idRecursoCredito: idRecursoCredito,
            numero_desp_dotacao_credito: "($numeroDespesaCredito)-${orgaoCredito}.${unidadeCredito}-${funcaoCredito}.${subfuncaoCredito}-${programaCredito}-${acaoCredito}-${naturezaCredito}-${recursoCredito}",
            recursoNumero: itemRecCredOrcam.recursoVinculo.recurso.numero,
            recursoCreditoDescricao: itemRecCredOrcam.recursoVinculo.recurso.descricao,
            recursoCredito: recursoCredito, 
            valorCredito: valorCredito,
            //descricaoAcaoCredito: descricaoAcaoCredito,
            //numeroAcaoCredito: numeroAcaoCredito,
            //numero_desp_dotacao_credito: numeroDespesaCredito,
            //descricaoDespesaCredito: descricaoDespesaCredito
          ]
          
          mapa[chave] += [ listaCreditos: listaCreditos ]
        }else{
          
          listaCreditos << [
            //idRecursoCredito: idRecursoCredito,
            numero_desp_dotacao_credito: "($numeroDespesaCredito)-${orgaoCredito}.${unidadeCredito}-${funcaoCredito}.${subfuncaoCredito}-${programaCredito}-${acaoCredito}-${naturezaCredito}-${recursoCredito}",
            recursoNumero: itemRecCredOrcam.recursoVinculo.recurso.numero,
            recursoCreditoDescricao: itemRecCredOrcam.recursoVinculo.recurso.descricao,
            recursoCredito: recursoCredito, 
            valorCredito: valorCredito,
            //descricaoAcaoCredito: descricaoAcaoCredito,
            //numeroAcaoCredito: numeroAcaoCredito,
            //numero_desp_dotacao_credito: numeroDespesaCredito,
            //descricaoDespesaCredito: descricaoDespesaCredito
          ]
          
          mapa[chave] += [ listaCreditos: listaCreditos ]
        }
        
      }
      
    } // FIM DA ITERAÇÃO NA FONTE DE RECURSOS CRÉDITOS
    
    
    // FAZENDO A BUSCAR DAS ORIGENS DOS CRÉDITOS DE FORMA DIFERENCIADA, QUANDO NÃO HÁ FILTRO POR ENTIDADE
    if(consolidado == "S" || (consolidado == "N" && p_entidadeId == null)){
      // Faz a busca das origens quando não existe recurso vinculado
      fonteOrigensCredOrcamVinculo = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
      camposOrigensCredOrcamVinculo = "valor, id, tipo, motivo, creditoOrcamentario(id,valor,finalidade,dataSancao,via), despesa.entidade(id,nome),"
      camposOrigensCredOrcamVinculo += " origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario(enquadramento, descricao, id), despesa(numero, acao(numero, descricao), natureza(numero, descricao), funcao.numero, subfuncao.numero, programa.numero, organograma(numero, organogramaPai.numero))"
      //criterioOrigensCredOrcamVinculo = "creditoOrcamentario.id in ($idsAltOrcamentaria) and origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ('OPERACAO_CREDITO', 'RECURSOS_ORIUNDOS_CREDITO')"
      criterioOrigensCredOrcamVinculo = "creditoOrcamentario.id in ($idsAltOrcamentaria)"
      
      
      /*if(origemCredito){  //PEDRO.CORREA: COMENTEI AQUI, JÁ QUE EM TEORIA A FILTRAGEM POR QUEM TEM ORIGEM JÁ É FEITA LÁ NO COMEÇO DAS LINHAS 800
criterioOrigensCredOrcamVinculo += " and origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.id in ($origemCredito)"
}*/
      
      if(mostraLog){ imprimir "criterioOrigensCredOrcamVinculo: $criterioOrigensCredOrcamVinculo" }
      
      ordenacaoOrigensCredOrcamVinculo = "creditoOrcamentario.despesa.entidade.id, creditoOrcamentario.id"
      
      dadosOrigensCredOrcamVinculo = fonteOrigensCredOrcamVinculo.busca(campos: camposOrigensCredOrcamVinculo, criterio: criterioOrigensCredOrcamVinculo, ordenacao: ordenacaoOrigensCredOrcamVinculo)
      
      for(itemOrigensCredOrcamVinculo in dadosOrigensCredOrcamVinculo){
        
        // pedro.correa: essa parte parece estranha, já que só vão cair no else justo os enquadramentos iguais a OPERACAO_CREDITO e RECURSOS_ORIUNDOS_CREDITO
        if(itemOrigensCredOrcamVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ["OPERACAO_CREDITO","RECURSOS_ORIUNDOS_CREDITO"] == false){
          
          listaOrigemCreditos << itemOrigensCredOrcamVinculo.id
          
        }else{
          
          listaOrigens = []
          
          idAltOrcamentaria = itemOrigensCredOrcamVinculo.creditoOrcamentario.id
          recursoOrigem = " - "
          recursoOrigemDescricao = " - "
          idRecursoOrigem = 0
          valorOrigem = itemOrigensCredOrcamVinculo.valor
          nomeEntidadeOrigem = itemOrigensCredOrcamVinculo.despesa?.entidade?.nome?:"Não identificada"
          numeroOrgaoOrigem = itemOrigensCredOrcamVinculo.despesa.organograma.organogramaPai.numero?.take(2)?:""
          numeroUnidadeOrigem = itemOrigensCredOrcamVinculo.despesa.organograma.numero?.drop(2).take(3)?:""
          numeroFuncaoOrigem = itemOrigensCredOrcamVinculo.despesa.funcao.numero?:""
          numeroSubfuncaoOrigem = itemOrigensCredOrcamVinculo.despesa.subfuncao.numero?:""
          numeroProgramaOrigem = itemOrigensCredOrcamVinculo.despesa.programa.numero?:""
          numeroAcaoOrigem = itemOrigensCredOrcamVinculo.despesa.acao.numero?:""
          numeroNaturezaOrigem = itemOrigensCredOrcamVinculo.despesa.natureza.numero?:""
          
          numeroDespesaOrigem = itemOrigensCredOrcamVinculo.despesa.numero?:"-"
          
          tipoOrigem = itemOrigensCredOrcamVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao
          /*switch(itemOrigensCredOrcamVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento){
            case "ANULACAO_DOTACAO": tipoOrigem = "Anulação de dotação"
            break
            case "EXCESSO_ARRECADACAO": tipoOrigem = "Excesso de arrecadação"
            break
            case "OPERACAO_CREDITO": tipoOrigem = "Operação de crédito"
            break
            case "RECURSOS_ORIUNDOS_CREDITO": tipoOrigem = "Veto, emenda ou rejeição"
            break
            case "SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR": tipoOrigem = "Superávit financeiro"
            break
            case "RESERVA_CONTINGENCIA": tipoOrigem = "Reserva de contingência"
            break
            default: tipoOrigem = "Não identificado"
          }*/
          
          chave = [ idAltOrcamentaria: idAltOrcamentaria ]
          
          if(mapa[chave]){
            imprimir "A920"
            if(mapa[chave].listaOrigens){
              
              listaOrigens = mapa[chave].listaOrigens
              
              listaOrigens << [ tipoOrigem: tipoOrigem,
                               recursoNumero: recursoOrigem,
                               recursoOrigem_desc: recursoOrigemDescricao,
                               numero_desp_dotacao_origem: "($numeroDespesaOrigem)-${numeroOrgaoOrigem}.${numeroUnidadeOrigem}-${numeroFuncaoOrigem}.${numeroSubfuncaoOrigem}-${numeroProgramaOrigem}-${numeroAcaoOrigem}-${numeroNaturezaOrigem}-${recursoOrigem}",
                               valorOrigem: valorOrigem,
                               nomeEntidadeOrigem: nomeEntidadeOrigem ]
              
              mapa[chave] += [ listaOrigens: listaOrigens ]
            }else{
              listaOrigens << [ tipoOrigem: tipoOrigem,
                               recursoNumero: recursoOrigem,
                               recursoOrigem_desc: recursoOrigemDescricao,
                               numero_desp_dotacao_origem: "($numeroDespesaOrigem)-${numeroOrgaoOrigem}.${numeroUnidadeOrigem}-${numeroFuncaoOrigem}.${numeroSubfuncaoOrigem}-${numeroProgramaOrigem}-${numeroAcaoOrigem}-${numeroNaturezaOrigem}-${recursoOrigem}",
                               valorOrigem: valorOrigem,
                               nomeEntidadeOrigem: nomeEntidadeOrigem ]
              
              mapa[chave] += [ listaOrigens: listaOrigens ]
            }
          }
        }
      } //FIM DO PERCORRER dadosOrigensCredOrcamVinculo
    } // FIM DA CONDICAO PARA CONSOLIDADO/ENTIDADE INFORMADAS NOS PARAMETROS
  } // Fim do for collate
} // Fecha a condição de listaIdsAltOrcamentaria

//imprimir ">> 5 <<"

// FAZENDO A BUSCAR DAS ORIGENS DOS CRÉDITOS DE FORMA DIFERENCIADA, QUANDO HÁ FILTRO POR ENTIDADE
if(p_entidadeId){
  // listaIdsCredOrcament = ("" + listaIdsCredOrcament).expressao(~/[\[\]]/).substituirPor("")
  // Faz a busca das origens quando não existe recurso vinculado
  fonteOrigensCredOrcamVinculo = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
  camposOrigensCredOrcamVinculo = "valor, id, tipo, motivo, creditoOrcamentario(id,valor,finalidade,dataSancao,via, despesa(numero, entidade(id,nome), organograma(numero, organogramaPai.numero))),"
  camposOrigensCredOrcamVinculo += " origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario(enquadramento, descricao, id), despesa(numero, acao(numero,descricao), natureza(numero,descricao), funcao.numero, subfuncao.numero, programa.numero, organograma(numero, organogramaPai.numero))"
  
  if(mostraLog){ 
    imprimir "camposOrigensCredOrcamVinculo: $camposOrigensCredOrcamVinculo"
    imprimir "criterioOrigensCredOrcamVinculo: $criterioOrigensCredOrcamVinculo" 
  }
  
  
  ordenacaoOrigensCredOrcamVinculo = "creditoOrcamentario.despesa.entidade.id, creditoOrcamentario.id"
  newCriterio = null
  
  try {
    
    for(filtroId in listaIdsCredOrcament.collate(30)){
      
      if(criterioOrigensCredOrcamVinculo != ''){
        newCriterio = criterioOrigensCredOrcamVinculo.concat(" and creditoOrcamentario.id in (${filtroId.join(',')})")
      }else{
        newCriterio = criterioOrigensCredOrcamVinculo.concat("creditoOrcamentario.id in (${filtroId.join(',')})")
      }
      if(!isAmbiente){
        newCriterio += " and creditoOrcamentario.dataSancao >= $dataInicial and creditoOrcamentario.dataSancao <= $dataFinal"
      }
      dadosOrigensCredOrcamVinculo = fonteOrigensCredOrcamVinculo.busca(campos: camposOrigensCredOrcamVinculo, criterio: newCriterio, ordenacao: ordenacaoOrigensCredOrcamVinculo)
      def fonte = dadosOrigensCredOrcamVinculo.collect{it}
      for(itemOrigensCredOrcamVinculo in dadosOrigensCredOrcamVinculo){
        
        dataRegistro = itemOrigensCredOrcamVinculo.creditoOrcamentario.dataSancao
        numeroOrgao = itemOrigensCredOrcamVinculo.creditoOrcamentario.despesa.organograma.organogramaPai.numero?:""
        numeroUnidade = itemOrigensCredOrcamVinculo.creditoOrcamentario.despesa.organograma.numero?:""
        numeroOrgaoOrigem = itemOrigensCredOrcamVinculo.despesa.organograma.organogramaPai.numero?.take(2)?:""
        numeroUnidadeOrigem = itemOrigensCredOrcamVinculo.despesa.organograma.numero?.drop(2)?.take(3)?:""
        numeroFuncaoOrigem = itemOrigensCredOrcamVinculo.despesa.funcao.numero?:""
        numeroSubfuncaoOrigem = itemOrigensCredOrcamVinculo.despesa.subfuncao.numero?:""
        numeroProgramaOrigem = itemOrigensCredOrcamVinculo.despesa.programa.numero?:""
        numeroAcaoOrigem = itemOrigensCredOrcamVinculo.despesa.acao.numero?:""
        numeroNaturezaOrigem = itemOrigensCredOrcamVinculo.despesa.natureza.numero ? utilitarios.formatarCampo(mascaraNaturezaDespesa, itemOrigensCredOrcamVinculo.despesa.natureza.numero) : ""
        
        numeroDespesaOrigem = itemOrigensCredOrcamVinculo.despesa?.numero?:"-"
        
        //descricaoAcaoOrigem = itemOrigensCredOrcamVinculo.despesa.acao.descricao
        //descricaoNaturezaOrigem = itemOrigensCredOrcamVinculo.despesa.natureza.descricao
        
        if(itemOrigensCredOrcamVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ["OPERACAO_CREDITO","RECURSOS_ORIUNDOS_CREDITO"] == false){
          
          listaOrigemCreditos << itemOrigensCredOrcamVinculo.id
          
        }else{
          
          listaOrigens = []
          
          idAltOrcamentaria = itemOrigensCredOrcamVinculo.creditoOrcamentario.id
          recursoOrigem = " - "
          recursoOrigemDescricao = " - "
          idRecursoOrigem = 0
          valorOrigem = itemOrigensCredOrcamVinculo.valor
          nomeEntidadeOrigem = itemOrigensCredOrcamVinculo.despesa?.entidade?.nome?:"Não identificada"
          
          tipoOrigem = itemOrigensCredOrcamVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao
          /*switch(itemOrigensCredOrcamVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento){
            case "ANULACAO_DOTACAO": tipoOrigem = "Anulação de dotação"
            break
            case "EXCESSO_ARRECADACAO": tipoOrigem = "Excesso de arrecadação"
            break
            case "OPERACAO_CREDITO": tipoOrigem = "Operação de crédito"
            break
            case "RECURSOS_ORIUNDOS_CREDITO": tipoOrigem = "Veto, emenda ou rejeição"
            break
            case "SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR": tipoOrigem = "Superávit financeiro"
            break
            case "RESERVA_CONTINGENCIA": tipoOrigem = "Reserva de contingência"
            break
            default: tipoOrigem = "Não identificado"
          }*/          
          
          chave = [ idAltOrcamentaria: idAltOrcamentaria ]
          
          if(mapa[chave]){
            imprimir "A1035"
            if(mapa[chave].listaOrigens){
              
              listaOrigens = mapa[chave].listaOrigens
              
              listaOrigens << [ tipoOrigem: tipoOrigem,
                               recursoNumero: recursoOrigem,
                               numero_desp_dotacao_origem:"($numeroDespesaOrigem)-${numeroOrgaoOrigem}.${numeroUnidadeOrigem}-${numeroFuncaoOrigem}.${numeroSubfuncaoOrigem}-${numeroProgramaOrigem}-${numeroAcaoOrigem}-${numeroNaturezaOrigem}-${recursoOrigem}",
                               recursoOrigem_desc: recursoOrigemDescricao,
                               valorOrigem: valorOrigem,
                               nomeEntidadeOrigem: nomeEntidadeOrigem]
              
              mapa[chave] += [ listaOrigens: listaOrigens]
            }else{
              listaOrigens << [ tipoOrigem: tipoOrigem,
                               recursoNumero: recursoOrigem,
                               numero_desp_dotacao_origem:"($numeroDespesaOrigem)-${numeroOrgaoOrigem}.${numeroUnidadeOrigem}-${numeroFuncaoOrigem}.${numeroSubfuncaoOrigem}-${numeroProgramaOrigem}-${numeroAcaoOrigem}-${numeroNaturezaOrigem}-${recursoOrigem}",
                               recursoOrigem_desc: recursoOrigemDescricao,
                               valorOrigem: valorOrigem,
                               nomeEntidadeOrigem: nomeEntidadeOrigem]
              mapa[chave] += [ listaOrigens: listaOrigens]
            }  
          }else{ // CRIA A ORIGEM SEM VINCULO COM O CRÉDITO ORCAMENTÁRIO
            listaOrigens << [ tipoOrigem: tipoOrigem,
                             recursoNumero: recursoOrigem,
                             recursoOrigem_desc: recursoOrigemDescricao,
                             numero_desp_dotacao_origem:"($numeroDespesaOrigem)-${numeroOrgaoOrigem}.${numeroUnidadeOrigem}-${numeroFuncaoOrigem}.${numeroSubfuncaoOrigem}-${numeroProgramaOrigem}-${numeroAcaoOrigem}-${numeroNaturezaOrigem}-${recursoOrigem}",
                             valorOrigem: valorOrigem,
                             nomeEntidadeOrigem: itemOrigensCredOrcamVinculo.despesa.entidade.nome?:"Não identificada"]
            
            mapa[chave] = [ nomeEntidade: "", //"Não identificada"
                           numeroOrgao: numeroOrgao,
                           numeroUnidade: numeroUnidade, 
                           dataRegistro: dataRegistro,
                           dataPublicacao: itemOrigensCredOrcamVinculo.creditoOrcamentario.dataSancao.formatar('dd/MM/yyyy'),
                           dataPublicacaoSort: itemOrigensCredOrcamVinculo.creditoOrcamentario.dataSancao,
                           atoAutorizativo: "",
                           atoAbertura: "",
                           tipoCredito: "",
                           totalCredito: 0.00,
                           listaOrigens: listaOrigens ]
          }         
        } // FIM DO ELSE PARA O ENQUADRAMENTO
      } //FIM DO PERCORRER NA FONTE dadosOrigensCredOrcamVinculo
    }
  }catch(e){
    imprimir "FATAL ERRROOOORRRR"
    imprimir camposOrigensCredOrcamVinculo
    imprimir newCriterio
    imprimir ordenacaoOrigensCredOrcamVinculo
    //imprimir e
  }
} // FIM DA CONDICAO DA ENTIDADE 
//imprimir ">> 6 <<"

// ELIMINANDO REGISTROS DUPLICADOS
listaOrigemCreditos = listaOrigemCreditos.unique();
if(mostraLog){ imprimir "listaOrigemCreditos: " + listaOrigemCreditos }

if(listaOrigemCreditos.size() > 0 ){
  
  for(ids in listaOrigemCreditos.collate(500)){
    
    idOrigensCreditos = ids.join(",");
    
    fonteOrigensCredOrcam = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
    camposOrigensCredOrcam = "origemCreditoOrcamentarioVinculo(despesa.numero, creditoOrcamentario(dataSancao, despesa(numero, organograma(numero, organogramaPai(numero))))),origemCreditoOrcamentarioVinculo(id,valor,tipo,motivo), origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario(descricao,enquadramento),"
    camposOrigensCredOrcam += "origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.nome, recursoVinculo.entidade.nome, recursoVinculo(valor), recursoVinculo.recurso(id,numero,descricao,tipo,id), origemCreditoOrcamentarioVinculo.creditoOrcamentario(id,dataSancao), origemCreditoOrcamentarioVinculo.despesa.entidade(id,nome), origemCreditoOrcamentarioVinculo.despesa.acao.numero,origemCreditoOrcamentarioVinculo.despesa.acao.descricao,origemCreditoOrcamentarioVinculo.despesa.natureza.numero,origemCreditoOrcamentarioVinculo.despesa.natureza.descricao,origemCreditoOrcamentarioVinculo.despesa.natureza.tipo,origemCreditoOrcamentarioVinculo.despesa.natureza.nivel, origemCreditoOrcamentarioVinculo.despesa.acao.numero,"
    camposOrigensCredOrcam += "origemCreditoOrcamentarioVinculo.despesa(funcao.numero, subfuncao.numero, programa.numero, organograma(numero, organogramaPai.numero))"
    //criterioOrigensCredOrcam = "origemCreditoOrcamentarioVinculo.creditoOrcamentario.id in ($idsAltOrcamentaria)"
    
    
    criterioOrigensCredOrcam = "origemCreditoOrcamentarioVinculo.id in ($idOrigensCreditos)"
    
    // COMENTEI AQUI POIS DEVEM VIR OS CRÉDITOS QUE TENHA TAL ORIGEM ENTRE AS ORIGENS DELE
    // PORÉM AS OUTRAS ORIGENS DESTES MESMOS CRÉDITOS TAMBÉM DEVEM VIR
    /*if(p_recursoOrigem){
      recursoOrigem = ("" + p_recursoOrigem).expressao(~/[\[\]]/).substituirPor("'").replaceAll(",","','").replaceAll(" ","");
      criterioOrigensCredOrcam += " and recursoVinculo.recurso.numero in ($recursoOrigem)";
    }*/
    
    /*if(origemCredito){ //PEDRO.CORREA: COMENTEI AQUI, JÁ QUE EM TEORIA A FILTRAGEM POR QUEM TEM ORIGEM JÁ É FEITA LÁ NO COMEÇO DAS LINHAS 800
criterioOrigensCredOrcam += " and origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.id in ($origemCredito)"
}*/
    
    //CON-42614
    /*if(p_entidadeId){
criterioOrigensCredOrcam += " and origemCreditoOrcamentarioVinculo.despesa.entidade.id in ($p_entidadeId)"
}*/
    
    ordenacaoOrigensCredOrcam = "origemCreditoOrcamentarioVinculo.despesa.entidade.id, origemCreditoOrcamentarioVinculo.creditoOrcamentario.id, recursoVinculo.recurso.numero"
    
    if(mostraLog){ imprimir "criterioOrigensCredOrcam: $criterioOrigensCredOrcam" }
    
    
    
    dadosOrigensCredOrcam = fonteOrigensCredOrcam.busca(campos: camposOrigensCredOrcam, criterio: criterioOrigensCredOrcam, ordenacao: ordenacaoOrigensCredOrcam)
    imprimir "testando 2: ${dadosOrigensCredOrcam.size()}"
    
    for(itemOrigensCredOrcam in dadosOrigensCredOrcam){
      dataRegistro = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao
      numeroOrgao = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.organograma.organogramaPai.numero?:""
      numeroUnidade = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.organograma.numero?:""
      numeroOrgaoOrigem = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.despesa.organograma.organogramaPai.numero?.take(2)?:""
      numeroUnidadeOrigem = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.despesa.organograma.numero?.drop(2)?.take(3)?:""
      numeroFuncaoOrigem = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.despesa.funcao.numero?:""
      numeroSubfuncaoOrigem = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.despesa.subfuncao.numero?:""
      numeroProgramaOrigem = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.despesa.programa.numero?:""
      numeroAcaoOrigem = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.despesa.acao.numero?:""
      numeroNaturezaOrigem = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.despesa.natureza.numero ? utilitarios.formatarCampo(mascaraNaturezaDespesa, itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.despesa.natureza.numero) : ""
      
      listaOrigens = []
      
      idAltOrcamentaria = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.creditoOrcamentario.id
      recursoOrigem = utilitarios.formatarCampo(mascaraRecurso, itemOrigensCredOrcam.recursoVinculo.recurso.numero)
      recursoOrigemDescricao = itemOrigensCredOrcam.recursoVinculo.recurso.descricao
      idRecursoOrigem = itemOrigensCredOrcam.recursoVinculo.recurso.id
      valorOrigem = itemOrigensCredOrcam.recursoVinculo.valor
      nomeEntidadeOrigem = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo?.despesa?.entidade?.nome?:itemOrigensCredOrcam.recursoVinculo?.entidade?.nome?:"Não identificada"
      
      numeroDespesaOrigem = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo?.despesa?.numero?:"-"
      
      tipoOrigem = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao
      /*switch(itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento) {
        case "ANULACAO_DOTACAO": tipoOrigem = "Anulação de dotação"
        break
        case "EXCESSO_ARRECADACAO": tipoOrigem = "Excesso de arrecadação"
        break
        case "OPERACAO_CREDITO": tipoOrigem = "Operação de crédito"
        break
        case "RECURSOS_ORIUNDOS_CREDITO": tipoOrigem = "Veto, emenda ou rejeição"
        break
        case "SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR": tipoOrigem = "Superávit financeiro"
        break
        case "RESERVA_CONTINGENCIA": tipoOrigem = "Reserva de contingência"
        break
        default: tipoOrigem = "Não identificado"
      }*/      
      
      chave = [idAltOrcamentaria: idAltOrcamentaria]
      
      if(mapa[chave]){
        imprimir "A1173"
        if(mapa[chave].listaOrigens){
          imprimir "A1173 - lista true"
          listaOrigens = mapa[chave].listaOrigens
          
          listaOrigens << [
            tipoOrigem: tipoOrigem,
            recursoNumero: recursoOrigem.replace(".",""),
            recursoOrigem_desc: "$recursoOrigem - $recursoOrigemDescricao",
            numero_desp_dotacao_origem: "($numeroDespesaOrigem)-${numeroOrgaoOrigem}.${numeroUnidadeOrigem}-${numeroFuncaoOrigem}.${numeroSubfuncaoOrigem}-${numeroProgramaOrigem}-${numeroAcaoOrigem}-${numeroNaturezaOrigem}-${recursoOrigem}",
            valorOrigem: valorOrigem,
            nomeEntidadeOrigem: nomeEntidadeOrigem
          ]
          
          
          mapa[chave] += [ listaOrigens: listaOrigens ]
          
          
        }else{
          imprimir "A1173 - lista false"
          listaOrigens << [
            tipoOrigem: tipoOrigem,
            recursoNumero: recursoOrigem.replace(".",""),
            recursoOrigem_desc: "$recursoOrigem - $recursoOrigemDescricao",
            numero_desp_dotacao_origem: "($numeroDespesaOrigem)-${numeroOrgaoOrigem}.${numeroUnidadeOrigem}-${numeroFuncaoOrigem}.${numeroSubfuncaoOrigem}-${numeroProgramaOrigem}-${numeroAcaoOrigem}-${numeroNaturezaOrigem}-${recursoOrigem}",
            valorOrigem: valorOrigem,
            nomeEntidadeOrigem: nomeEntidadeOrigem,
          ]
          
          
          mapa[chave] += [ listaOrigens: listaOrigens]
          
        }
        
      }else{ // CRIA A ORIGEM SEM VINCULO COM O CRÉDITO ORCAMENTÁRIO
        
        listaOrigens << [ tipoOrigem: tipoOrigem,
                         recursoNumero: recursoOrigem.replace(".",""),
                         recursoOrigem_desc: "$recursoOrigem - $recursoOrigemDescricao",
                         numero_desp_dotacao_origem: "($numeroDespesaOrigem)-${numeroOrgaoOrigem}.${numeroUnidadeOrigem}-${numeroFuncaoOrigem}.${numeroSubfuncaoOrigem}-${numeroProgramaOrigem}-${numeroAcaoOrigem}-${numeroNaturezaOrigem}-${recursoOrigem}",
                         valorOrigem: valorOrigem,
                         nomeEntidadeOrigem: itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo?.despesa?.entidade?.nome?:"Não identificada",
                        ]
        
        
        mapa[chave] = [ nomeEntidade: "", //"Não identificada"
                       numeroOrgao: numeroOrgao,
                       numeroUnidade: numeroUnidade,
                       dataRegistro: dataRegistro,
                       dataPublicacao: itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao.formatar('dd/MM/yyyy'),
                       dataPublicacaoSort: itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao,
                       atoAutorizativo: "",
                       atoAbertura: "",
                       tipoCredito: "",
                       totalCredito: 0.00,
                       listaOrigens: listaOrigens ]
        
      }
      
    } // FIM DA ITERAÇÃO NA FONTE DE DADOS
    
  } // Fim do for collate
  
} // Fecha a condição de listaOrigemCreditos

//imprimir ">> 7 <<"

/*LISTA ASSINATURAS*/
criterioRegex = ['ALTER','ORCAMENT','DESP','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             isAmbiente, 
                                             ordemAcertividadeAssinatura,
                                             criterioRegex) 

if(mostraLog){
  imprimir "===============INICIO - MAPA DO DADOS==============="
  imprimir "mapa: " + mapa
  imprimir "===============FIM - MAPA DO DADOS==============="
}

linhas = []
//imprimir "p_recursoOrigem: " + p_recursoOrigem
if((p_recursoCredito == null || p_recursoCredito == nulo) && (p_recursoOrigem == null || p_recursoOrigem == nulo)){
  imprimir ">> 8 <<"
  
  // INSERIR SEM FILTRO POR RECURSO
  mapa.each{ chave, valor ->
    // if(mostraLog){ imprimir "mapa: $chave - $valor"}
    
    listaOrigensNI = []
    
    listaOrigensAgrupada = valor.listaOrigens ? valor.listaOrigens.groupBy{it.nomeEntidadeOrigem} : [:]
    if(listaOrigensAgrupada == [:]){
      linha = [ nomeEntidade: (valor.nomeEntidade ? valor.nomeEntidade : "Não identificada"),
               numeroOrgao: valor.numeroOrgao,
               numeroUnidade: valor.numeroUnidade,
               dataRegistro: valor.dataRegistro,
               idAltOrcamentaria: chave.idAltOrcamentaria,
               dataPublicacao: valor.dataPublicacao,
               dataPublicacaoSort: valor.dataPublicacaoSort,
               atoAbertura: valor.atoAbertura,
               atoAutorizativo: valor.atoAutorizativo,
               tipoCredito: valor.tipoCredito,
               listaCreditos: valor.listaCreditos,
               totalCredito: valor.listaCreditos ? valor.listaCreditos.collect{it.valorCredito}.sum() : 0.0,
               listaOrigens: (listaOrigensNI << [tipoOrigem : "Não identificada", numero_desp_dotacao_origem: "", nomeEntidadeOrigem: "", valorOrigem: valor.listaCreditos.collect{it.valorCredito}.sum()]),
               totalOrigens: listaOrigensNI ? listaOrigensNI.valorOrigem.sum() : 0.0,
               listaAssinaturas: listaAssinaturas,
               linhaResumo: 0,
               siaficIdentificacao: siaficIdentificacao]
      if(isAmbiente){
        utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
      }
      
      linhas << linha
      fonte.inserirLinha(linha)
    }
    
    listaOrigensAgrupada.eachWithIndex{chaveEntidade,lista,index->
      linha = [ nomeEntidade: (valor.nomeEntidade ? valor.nomeEntidade : "Não identificada"),
               idAltOrcamentaria: chave.idAltOrcamentaria,
               numeroOrgao: valor.numeroOrgao,
               numeroUnidade: valor.numeroUnidade,
               dataRegistro: valor.dataRegistro,
               dataPublicacao: valor.dataPublicacao,
               dataPublicacaoSort: valor.dataPublicacaoSort,
               atoAbertura: valor.atoAbertura,
               atoAutorizativo: valor.atoAutorizativo,
               tipoCredito: valor.tipoCredito,
               listaCreditos: valor.listaCreditos,
               totalCredito: valor.listaCreditos ? valor.listaCreditos.collect{it.valorCredito}.sum() : valor.totalCredito,
               listaOrigens: lista,
               totalOrigens: lista.valorOrigem.sum(),
               listaAssinaturas: listaAssinaturas,
               linhaResumo: 0,
               siaficIdentificacao: siaficIdentificacao]
      if(isAmbiente){
        utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
      }
      // Retorna os resultados gerados na coleção
      
      linhas << linha
      fonte.inserirLinha(linha) 
    }
    
  } // FIM DO INSERIR SEM FILTRO POR RECURSO
  
}else{
  imprimir ">> 9 <<"
  imprimir "testando 3: ${JSON.escrever(mapa)}"
  
  mapa.each{ chave, valor ->
    // if(mostraLog){ imprimir "mapa: $chave - $valor"}
    
    listaOrigensNI = []
    
    if(p_recursoCredito){
      //percorrer(p_recursoCredito){ item ->
      
      lista = valor.listaCreditos
      if(lista == null){continuar();}
      recursoNumero = lista.recursoNumero
      
      if(p_recursoCredito.collect{"'$it'"}.intersect(recursoNumero.collect{"'$it'"}).size() > 0){
        //percorrer(recursoNumero){ num ->      
        // Retorna os resultados gerados na coleção
        listaOrigensAgrupada = valor.listaOrigens ? valor.listaOrigens.groupBy{it.nomeEntidadeOrigem} : [:]
        if(listaOrigensAgrupada == [:]){
          linha = [ nomeEntidade: valor.nomeEntidade,
                   idAltOrcamentaria: chave.idAltOrcamentaria,
                   numeroOrgao: valor.numeroOrgao,
                   numeroUnidade: valor.numeroUnidade,
                   dataRegistro: valor.dataRegistro,
                   dataPublicacao: valor.dataPublicacao,
                   dataPublicacaoSort: valor.dataPublicacaoSort,
                   atoAbertura: valor.atoAbertura,
                   atoAutorizativo: valor.atoAutorizativo,
                   tipoCredito: valor.tipoCredito,
                   listaCreditos: valor.listaCreditos,
                   totalCredito: valor.listaCreditos ? valor.listaCreditos.collect{it.valorCredito}.sum() : 0.0,
                   listaOrigens: (listaOrigensNI << [tipoOrigem : "Não identificada", numero_desp_dotacao_origem: "", nomeEntidadeOrigem: "", valorOrigem: valor.listaCreditos.collect{it.valorCredito}.sum()]), //(p_entidadeId ? listaOrigensNI : 
                   totalOrigens: listaOrigensNI ? listaOrigensNI.valorOrigem.sum() : 0.0,
                   listaAssinaturas: listaAssinaturas,
                   linhaResumo: 0,
                   siaficIdentificacao: siaficIdentificacao]
          if(isAmbiente){
            utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
          }
          
          linhas << linha
          fonte.inserirLinha(linha);
        }
        
        listaOrigensAgrupada.eachWithIndex{chaveEntidade,lista,index->
          linha = [ nomeEntidade: valor.nomeEntidade,
                   idAltOrcamentaria: chave.idAltOrcamentaria,
                   numeroOrgao: valor.numeroOrgao,
                   numeroUnidade: valor.numeroUnidade,
                   dataRegistro: valor.dataRegistro,
                   dataPublicacao: valor.dataPublicacao,
                   dataPublicacaoSort: valor.dataPublicacaoSort,
                   atoAbertura: valor.atoAbertura,
                   atoAutorizativo: valor.atoAutorizativo,
                   tipoCredito: valor.tipoCredito,
                   listaCreditos: valor.listaCreditos,
                   totalCredito: valor.listaCreditos ? valor.listaCreditos.collect{it.valorCredito}.sum() : 0.0,
                   listaOrigens: lista,
                   totalOrigens: lista.valorOrigem.sum(),
                   listaAssinaturas: listaAssinaturas,
                   linhaResumo: 0,
                   siaficIdentificacao: siaficIdentificacao]
          if(isAmbiente){
            utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
          }
          
          linhas << linha
          fonte.inserirLinha(linha);
        }
      }
      
      //} // FIM DO PERCORRER idCredito
      
      //} // FIM DO PERCORRER p_recursoCredito
      
    } //FIM DA CONDICAO p_recursoCredito
    
    imprimir "testando 4: $p_recursoOrigem -- $valor.listaOrigens"
    if(p_recursoOrigem && valor.listaOrigens){
      imprimir "testando 4.1"
      //percorrer(p_recursoOrigem){ item ->
      imprimir "testando 4.2"
      lista = valor.listaOrigens
      recursoNumero = lista.recursoNumero
      
      if(p_recursoOrigem.collect{"'$it'"}.intersect(recursoNumero.collect{"'$it'"}).size() > 0){
        //percorrer(recursoNumero){ num ->

        // Retorna os resultados gerados na coleção
        listaOrigensAgrupada = valor.listaOrigens ? valor.listaOrigens.groupBy{it.nomeEntidadeOrigem} : [:]
        if(listaOrigensAgrupada == [:]){
          linha = [ nomeEntidade: valor.nomeEntidade,
                   idAltOrcamentaria: chave.idAltOrcamentaria,
                   numeroOrgao: valor.numeroOrgao,
                   numeroUnidade: valor.numeroUnidade,
                   dataRegistro: valor.dataRegistro,
                   dataPublicacao: valor.dataPublicacao,
                   dataPublicacaoSort: valor.dataPublicacaoSort,
                   atoAbertura: valor.atoAbertura,
                   atoAutorizativo: valor.atoAutorizativo,
                   tipoCredito: valor.tipoCredito,
                   listaCreditos: valor.listaCreditos,
                   totalCredito: valor.listaCreditos.collect{it.valorCredito}.sum(),
                   listaOrigens: valor.listaOrigens,
                   totalOrigens: valor.totalCredito,
                   listaAssinaturas: listaAssinaturas,
                   linhaResumo: 0,
                   siaficIdentificacao: siaficIdentificacao]
          if(isAmbiente){
            utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
          }
          
          linhas << linha
          fonte.inserirLinha(linha);  
        }
        listaOrigensAgrupada.eachWithIndex{chaveEntidade,lista,index->
          linha = [ nomeEntidade: valor.nomeEntidade,
                   idAltOrcamentaria: chave.idAltOrcamentaria,
                   numeroOrgao: valor.numeroOrgao,
                   numeroUnidade: valor.numeroUnidade,
                   dataRegistro: valor.dataRegistro,
                   dataPublicacao: valor.dataPublicacao,
                   dataPublicacaoSort: valor.dataPublicacaoSort,
                   atoAbertura: valor.atoAbertura,
                   atoAutorizativo: valor.atoAutorizativo,
                   tipoCredito: valor.tipoCredito,
                   listaCreditos: valor.listaCreditos,
                   totalCredito: valor.listaCreditos ? valor.listaCreditos.collect{it.valorCredito}.sum() : 0.0,
                   listaOrigens: lista,
                   totalOrigens : valor.listaOrigens.valorOrigem.sum(),
                   listaAssinaturas: listaAssinaturas,
                   linhaResumo: 0,
                   siaficIdentificacao: siaficIdentificacao]
          if(isAmbiente){
            utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
          }
          
          linhas << linha
          fonte.inserirLinha(linha); 
        }
        
      }
      
    } // FIM DO PERCORRER idOrigem 
    //} // FIM DO PERCORRER p_recursoOrigem
    //} //FIM DA CONDICAO p_recursoOrigem
  } // FIM DA ITERACAO NO MAPA
}
//imprimir ">> 10 <<"

/* INSERINDO RESUMOS */
//resumo por tipos de crédito
listaTiposCreditoResumos = linhas.clone().unique{it.idAltOrcamentaria}.groupBy{it.tipoCredito}.collect{[
  tipoCredito: it.key,
  valorTotal: it.value.totalCredito.sum()
]}

//resumo por origens
listaOrigensResumos = linhas.listaOrigens.flatten().groupBy{it.tipoOrigem}.collect{[
  origem: it.key,
  valorTotal: it.value.sum{it.valorOrigem}
]}

//resumo por recursos
listaRecursosCreditos = linhas.collect{
  it.listaCreditos.collect{b -> [
    recurso: "$b.recursoCredito - $b.recursoCreditoDescricao",
    valorTotal: b.valorCredito
  ]}
}.flatten().groupBy{it.recurso.toString()}

listaRecursosOrigens = linhas.collect{
  it.listaOrigens.collect{a -> [
    recurso: a.recursoOrigem_desc,
    valorTotal: a.valorOrigem
  ]}
}.flatten().groupBy{it.recurso.toString()}

listaRecursos = (listaRecursosOrigens.keySet() + listaRecursosCreditos.keySet()).unique().sort()
listaRecursosResumos = listaRecursos.collect{[
  recurso: it,
  adicoes: listaRecursosCreditos[it]?.sum{a -> a.valorTotal}?:0,
  subtracoes: listaRecursosOrigens[it]?.sum{b -> b.valorTotal}?:0
]}

//QUADRO DE LIMITES
quadroLimites = []

//calculando total de despesa planejado para o exercício
se(p_demonstraLimite == "SIM"){
  fonteDespesas = Dados.contabilidade.v1.loa.despesas;
  dadosDespesas = fonteDespesas.busca(campos:"metaFinanceira", criterio:"loa.exercicio.ano = $anoFinal")
  metaDespesaTotal = dadosDespesas.sum{it.metaFinanceira}
  
  //buscando limites
  fonteLLAO = Dados.contabilidade.v1.loa.limitesAlteracoesOrcamentarias;
  camposLLAO = "limiteAlteracaoOrcamentaria(id, tipoValor, valor, classificacao)"
  criterioLLAO = "loa.exercicio.ano = $anoFinal"
  dadosLLAO = fonteLLAO.busca(campos:camposLLAO, criterio:criterioLLAO).findAll{it.limiteAlteracaoOrcamentaria.classificacao == 'LIMITE'}
  
  imprimir "analise de hoje: dadosLLAO.size() = ${dadosLLAO.size()}"
  
  se(dadosLLAO.size() > 0){
    percorrer(dadosLLAO){ illao ->
      fonteLAOO = Dados.contabilidade.v1.limiteAlteracoesOrcamentariasOrigens;
      criterioLAOO = "limiteAlteracaoOrcamentaria.id = $illao.limiteAlteracaoOrcamentaria.id"
      dadosLAOO = fonteLAOO.busca(campos: "origem(id, origemCreditoOrcamentario(id, descricao))", criterio:criterioLAOO)
      
      imprimir "analise de hoje: dadosLAOO.size() = ${dadosLAOO.size()}"
      
      percorrer (dadosLAOO) { ilaoo ->
        fonteOCO = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
        camposOCO = "valor, origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao, creditoOrcamentario(situacao, desconsideraLimite)"
        criterioOCO = "origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.id = $ilaoo.origem.origemCreditoOrcamentario.id"
        criterioOCO = "$criterioOCO and creditoOrcamentario.dataSancao >= ${anoFinal}-01-01 and creditoOrcamentario.dataSancao <= ${dataFinal}"
        dadosOCO = fonteOCO.busca(campos:camposOCO, criterio:criterioOCO)
        
        limiteAutorizado = 0
        valorUtilizadoIncide = dadosOCO.findAll{it.creditoOrcamentario.desconsideraLimite == false}.sum{it.valor}?:0
        valorUtilizadoNaoIncide = dadosOCO.findAll{it.creditoOrcamentario.desconsideraLimite == true}.sum{it.valor}?:0
        
        if(illao.limiteAlteracaoOrcamentaria.tipoValor == 'PERCENTUAL'){
          limiteAutorizado = metaDespesaTotal * (illao.limiteAlteracaoOrcamentaria.valor/100)
        }else if(illao.limiteAlteracaoOrcamentaria.tipoValor == 'MONETARIO'){
          limiteAutorizado = illao.limiteAlteracaoOrcamentaria.valor
        }
        
        quadroLimites << [
          origem: ilaoo.origem.origemCreditoOrcamentario.descricao,
          autorizado: limiteAutorizado,
          utilizadoIncide: valorUtilizadoIncide,
          utilizadoNaoIncide: valorUtilizadoNaoIncide,
          aUtilizar: limiteAutorizado - valorUtilizadoIncide
        ]
      }
    }
  }senao{ //teria que fazer um ajuste para caso uma origem que possuisse um limite possuisse também uma exclusão específico, porque esse específico teria que desconsiderado do autorizado
    fonteOCO = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
    camposOCO = "valor, origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao, creditoOrcamentario(situacao, desconsideraLimite)"
    criterioOCO = "creditoOrcamentario.dataSancao >= ${anoFinal}-01-01 and creditoOrcamentario.dataSancao <= ${dataFinal}"
    dadosOCO = fonteOCO.busca(campos:camposOCO, criterio:criterioOCO)
    
    valorUtilizadoIncide = dadosOCO.findAll{it.creditoOrcamentario.desconsideraLimite == false}.sum{it.valor}?:0
    valorUtilizadoNaoIncide = dadosOCO.findAll{it.creditoOrcamentario.desconsideraLimite == true}.sum{it.valor}?:0
    
    quadroLimites << [
      origem: "Alterações orçamentárias",
      autorizado: metaDespesaTotal,
      utilizadoIncide: valorUtilizadoIncide,
      utilizadoNaoIncide: valorUtilizadoNaoIncide,
      aUtilizar: metaDespesaTotal - valorUtilizadoIncide
    ]
  }
}

fonte.inserirLinha([
  listaTiposCreditoResumos:listaTiposCreditoResumos.sort{it.tipoCredito},
  listaOrigensResumos:listaOrigensResumos.sort{it.origem},
  listaRecursosResumos:listaRecursosResumos.sort{it.recurso},
  quadroLimites:quadroLimites.sort{it.origem},
  linhaResumo:1,
  siaficIdentificacao:siaficIdentificacao
])

retornar fonte;
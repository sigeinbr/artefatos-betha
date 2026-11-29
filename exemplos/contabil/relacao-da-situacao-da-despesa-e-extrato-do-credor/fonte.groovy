// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

/* DEFINIÇÃO DA FONTE DE DADOS DINÂMICA */
esquema = [
  tipoDado: Esquema.caracter,
  idEntidade: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  idEmpenho: Esquema.caracter,
  valorEmpenho: Esquema.numero,
  exercicioAno: Esquema.caracter,
  dataEmpenho: Esquema.data,
  numeroEmpenho: Esquema.caracter,
  especificacaoEmpenho: Esquema.caracter,
  idCredor: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  
  empenho: Esquema.objeto([ 
    numeroEmpenho: Esquema.caracter,
    dataEmpenho: Esquema.caracter,
    valorEmpenho: Esquema.numero,
    totalAnulacao: Esquema.numero,
    totalComplemento: Esquema.numero,
    valorEmpenhadoLiquido: Esquema.numero
  ]),
  
  totalEmpenho: Esquema.numero,
  
  liquidacoes: Esquema.objeto([ 
    numeroLiquidacao: Esquema.caracter,
    dataLiquidacao: Esquema.caracter,
    valorLiquidacao: Esquema.numero,
    totalAnulacao: Esquema.numero,
    valorLiquidadoLiquido: Esquema.numero,
    comprovantesDaLiquidacao: Esquema.caracter,
    valorRetido: Esquema.numero 
  ]),
  
  totalLiquidacoes: Esquema.numero,
  
  pagamentos: Esquema.objeto([
    numeroPagamento: Esquema.caracter,
    dataPagamento: Esquema.caracter,
    valorPagamento: Esquema.numero,
    totalAnulacaoPagamento: Esquema.numero,
    saldoAPagar: Esquema.numero,
    valorRetidoPag: Esquema.numero,
    listaLiquidacao: Esquema.objeto([
      codLiquida: Esquema.caracter,
      valorLiquida: Esquema.numero,
    ])
  ]),
  
  totalPagamentos: Esquema.numero,
  
  valorRetencaoNaoVinc: Esquema.numero,
  saldoFinalAPagar: Esquema.numero,
  totalRetido: Esquema.numero,
  totalRetidoPag: Esquema.numero,
  retencao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ 
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter 
  ]),
  siaficIdentificacao: Esquema.caracter,
  contrato: Esquema.caracter,
  processoAdministrativo: Esquema.caracter,
  dataBaixa: Esquema.caracter,
  vlrRetencao: Esquema.numero,
  vlrAnulacao: Esquema.numero,
  valorPago: Esquema.numero,
  saldoPagar: Esquema.numero,
  totalDespesa: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

/* PARAMETROS */
consolidado = parametros.consolidado?.selecionado?.valor?:nulo;
entidades = parametros.entidade?.selecionados?.valor?:nulo;
periodoInicial = parametros.dataInicial?.valor?:nulo;
periodoFinal = parametros.dataFinal?.valor?:nulo;
credor = parametros.credor.selecionado?.valor;
//credor = 133661
numeroEmpenho = parametros.numeroEmpenho?.selecionados?.valor?:nulo; 
isHistorico = ((parametros.especificacaoEmpenho.selecionado.valor == "SIM") ? true : false)
isEmpenhoAnulado = ((parametros.empenhoAnulado.selecionado.valor == "SIM") ? true : false)
isEmpenhoPago = ((parametros.empenhoPago.selecionado.valor == "SIM") ? true : false)
codigoAssinatura = parametros.assinatura?.valor?:null;
ordena = parametros.ordena?.selecionado?.valor?:null;  
p_contrato = parametros.p_contrato?.selecionados?.valor?:null; 
solicitacaoFornecimento = parametros.solicitacaoFornecimento.valor?:null;
numeroProcesso = parametros.numeroProcesso?.selecionados?.valor?:null;
tipoDocumento = parametros.tipoDocumento.valor;
tipoData = parametros.tipoDocumento.valor
pReferenciaLiquidacao = parametros.pReferenciaLiquidacao.selecionado?.valor
organograma = parametros.organograma?.selecionados.valor?:null
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[];

/* FIM PARAMETROS */
  
// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;
numerosEAnosEmpenhos = [];
exercicio = null; // Declaração explícita da variável exercicio

if(mostraLog){
  imprimir "entidades: $entidades"
  imprimir "periodoInicial: $periodoInicial"
  imprimir "periodoFinal: $periodoFinal"
}

/* INICIO ORGANIZANDO PARAMETROS */
if(entidades){
  entidades = (""+entidades).expressao(~/[\[\]]/).substituirPor("")
}

if(periodoInicial){
  anoInicial = periodoInicial.ano
  periodoInicial = periodoInicial.formatar('yyyy-MM-dd')
}

dataInicial = parametros.dataInicial.valor

if(periodoFinal){
  periodoFinal = periodoFinal.formatar('yyyy-MM-dd')
  exercicio = Caracteres.esquerda(periodoFinal,4)
}

// Garantir que exercicio está definido
if(!exercicio){
  if(parametros.dataFinal?.valor){
    exercicio = Caracteres.esquerda(parametros.dataFinal.valor.formatar('yyyy-MM-dd'),4)
  } else if(parametros.dataInicial?.valor){
    exercicio = Caracteres.esquerda(parametros.dataInicial.valor.formatar('yyyy-MM-dd'),4)
  } else {
    def dataAtual = Data.hoje()
    exercicio = "" + dataAtual.ano
  }
}

if(numeroEmpenho){
  listaEmpenhos = []
  listAux = []
  //numeroEmpenho = numeroEmpenho.split(',')
  percorrer (numeroEmpenho){ item ->
    (numEmpenho, ano) =  item.expressao(~/\//).dividir()
    if (ano == null){ano = exercicio}
    listaEmpenhos << "(numero = $numEmpenho and exercicio.ano = $ano)"   
    filtroEmpenhos = listaEmpenhos.join(' or ')
    
    numerosEAnosEmpenhos << [numero: numEmpenho, exercicio: ano]
    listAux << "(empenho.numero = $numEmpenho and empenho.exercicio = $ano)"
    filtroAux = listAux.join(' or ')
  }
}

// ORGANOGRAMAS

if(organograma != null && p_conteudo_organograma.size() > 0){
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_conteudo_organograma.size() > 0 && p_nivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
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

configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idOrganograma = idOrganograma.id;

/* FIM ORGANIZANDO PARAMETROS */

if(mostraLog){
  imprimir "INICIO PARAMETROS"
  imprimir "|consolidado: $consolidado | entidades: $entidades | periodoInicial: $periodoInicial | periodoFinal: $periodoFinal | credor: $credor | exercicio: $exercicio | isHistorico: $isHistorico | isEmpenhoAnulado: $isEmpenhoAnulado | isEmpenhoPago: $isEmpenhoPago | codigoAssinatura: $codigoAssinatura |"
  imprimir "FIM PARAMETROS"
}

/* INICIO DAS ASSINATURAS*/
// chama função utilitária que gera a assintura dos relatórios
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
if(mostraLog){ imprimir "listaAssinaturas: " + listaAssinaturas }
/* FIM DAS ASSINATURAS */

/* INICIO PARAMETROS ORCAMETARIOS*/
fonteParametros = Dados.contabilidade.v1.parametrosOrcamentarios;

//if(mostraLog){ imprimir "criterioParametros: $criterioParametros" }

dadosParametros = fonteParametros.busca(campos: "exercicio.ano,estagioEfetivacaoRetencao", criterio: "exercicio.ano = $exercicio" )

percorrer(dadosParametros){ parametroOrc ->
  if(parametroOrc.estagioEfetivacaoRetencao == 'LIQUIDACAO'){
    retencao = 'L'
  }else{
    retencao = 'P'
  }
}
if(mostraLog){ imprimir "retencao: $retencao" }
/* FIM PARAMETROS ORCAMETARIOS */


/* FONTE DE DADOS EMPENHO */
fonteEmpenho = Dados.contabilidade.v1.empenhos;
camposEmpenho = "id, valor, data, especificacao, exercicio.ano, numeroCadastro.numero, processoAdministrativo(numeroProcesso, anoProcesso, modalidade, contrato(numeroSolicitacaoFornecimento, numeroContratacao, anoContratacao)), contrato(numeroSolicitacaoFornecimento, numeroContratacao, anoContratacao), entidade(id,nome), credor(id,nome)"
camposEmpenho += ",despesa(organograma(organogramaPai(id, numero, descricao, nivel), numero, descricao))"
ordernacaoEmpenho = "numeroCadastro.numero, data asc"
criterioEmpenho = "credor.id = $credor and numeroCadastro.numero > 0 and estadoCadastro.prontoOuEmConversao = true";
filtroMovimentacaoContabilEmpenho = "credor.id = $credor and exercicio.ano < $anoInicial and (anoFinal is null or anoFinal >= $anoInicial)"

if(organograma){
  organograma = organograma.sort{it}
}
p_organograma_aux = ""

if(p_conteudo_organograma.size() > 0) {
  criterioEmpenho += " and (${filtroListOrg.collect{"despesa.organograma.${it}"}.join(' or ')})"
}

// =====================================================================
// FILTRO DE ORGANOGRAMA COM DE-PARA
// =====================================================================

if(organograma){

  // Garantir que exercicio está definido e converter para inteiro
  if(!exercicio){
    suspender("\n[ERRO] - Variável exercicio não está definida.\n" +
              "Não é possível aplicar filtro de organograma sem o exercício de referência.")
  }

  // Converter para inteiro uma única vez no início
  def exercicioInt = Integer.parseInt(exercicio.toString())

  // Lista para armazenar TODOS os organogramas equivalentes
  def listaOrganogramasEquivalentes = []
  def listaNumerosPadrao = []

  percorrer(organograma){
    if(p_organograma_aux != ""){p_organograma_aux += ","}
    p_organograma_aux += "'$item'"
  }

  if(mostraLog){
    imprimir "========================================="
    imprimir "FILTRO ORGANOGRAMA COM DE-PARA"
    imprimir "Exercício atual: $exercicioInt"
    imprimir "Organogramas filtrados: $p_organograma_aux"
  }

  // PASSO 1: Buscar organogramas do exercício atual
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"

  def organogramasExercicioAtual = fonteConfigOrganograma.busca(
    campos: camposConfigOrganograma,
    criterio: criterioConfigOrganograma,
    ordenacao: "numero asc"
  )

  percorrer(organogramasExercicioAtual){ configOrganograma ->
    numOrganograma = configOrganograma.numeroFormatadoReduzido;
    numLimpo = Caracteres.substituir(numOrganograma,".", "");
    listaOrganogramasEquivalentes << [
      exercicio: exercicioInt,
      numero: configOrganograma.numero,
      numeroFormatado: numOrganograma,
      numeroLimpo: numLimpo,
      descricao: configOrganograma.descricao
    ]
    listaNumerosPadrao << numLimpo
    if(mostraLog){ imprimir "Org Atual: ${configOrganograma.numero} - $numOrganograma - $numLimpo" }
  }

  // PASSO 2: Identificar exercícios com restos a pagar
  fonteExercicios = Dados.contabilidade.v1.empenhos;
  criterioExercicios = "credor.id = " + credor + " and exercicio.ano < " + exercicioInt + " and numeroCadastro.numero > 0 and estadoCadastro.prontoOuEmConversao = true"

  if(entidades){
    criterioExercicios += " and entidade.id in (" + entidades + ")"
  }

  if(mostraLog){ imprimir "Buscando empenhos de exercícios anteriores a $exercicioInt" }

  def resultadoBusca = fonteExercicios.busca(
    campos: "exercicio.ano",
    criterio: criterioExercicios
  )

  def exerciciosAnteriores = []
  if(resultadoBusca && resultadoBusca.size() > 0){
    exerciciosAnteriores = resultadoBusca.collect{ it.exercicio.ano }.unique().sort()
  }

  if(mostraLog){ imprimir "Exercícios anteriores encontrados: $exerciciosAnteriores" }

  // PASSO 3: Buscar DE-PARA usando relacionamentoOrganogramas
  percorrer(exerciciosAnteriores){ exercicioAnterior ->

    if(mostraLog){ imprimir "-----------------------------------------" }
    if(mostraLog){ imprimir "Processando DE-PARA para exercício: $exercicioAnterior" }

    def idOrganogramaAnterior = Dados.contabilidade.v1.parametrosOrcamentarios.busca(
      campos: "configOrganograma(id)",
      criterio: "exercicio.ano = $exercicioAnterior",
      primeiro: true
    )?.configOrganograma?.id

    if(idOrganogramaAnterior == null){
      if(mostraLog){ imprimir "AVISO: Não existe configuração de organograma para o exercício $exercicioAnterior" }
      continuar()
    }

    fonteRelacionamento = Dados.contabilidade.v1.relacionamentoOrganogramas;

    percorrer(organograma){ numeroOrgFiltrado ->

      criterioRelacionamento = "organogramaDestino.numero = $numeroOrgFiltrado " +
                               "and organogramaDestino.configuracao.id = $idOrganograma " +
                               "and organogramaOrigem.configuracao.id = $idOrganogramaAnterior"

      try {
        dadosRelacionamento = fonteRelacionamento.busca(
          campos: "organogramaOrigem(numero, numeroFormatado, numeroFormatadoReduzido, descricao, configuracao(id))",
          criterio: criterioRelacionamento
        )

        percorrer(dadosRelacionamento){ relacionamento ->
          if(relacionamento.organogramaOrigem != null){
            numOrganogramaAntigo = relacionamento.organogramaOrigem.numeroFormatadoReduzido
            numLimpoAntigo = Caracteres.substituir(numOrganogramaAntigo,".", "")
            if(!listaNumerosPadrao.contains(numLimpoAntigo)){
              listaOrganogramasEquivalentes << [
                exercicio: exercicioAnterior,
                numero: relacionamento.organogramaOrigem.numero,
                numeroFormatado: numOrganogramaAntigo,
                numeroLimpo: numLimpoAntigo,
                descricao: relacionamento.organogramaOrigem.descricao
              ]
              listaNumerosPadrao << numLimpoAntigo
              if(mostraLog){ imprimir "DE-PARA encontrado: ${relacionamento.organogramaOrigem.numero} ($exercicioAnterior) -> $numeroOrgFiltrado ($exercicioInt)" }
            }
          }
        }

        if(dadosRelacionamento.isEmpty()){
          if(mostraLog){ imprimir "AVISO: DE-PARA não encontrado para org $numeroOrgFiltrado entre $exercicioAnterior e $exercicioInt" }
        }

      } catch(Exception e) {
        if(mostraLog){ imprimir "ERRO ao buscar relacionamento: ${e.message}" }
      }
    }
  }

  // PASSO 4: Aplicar filtro com todos os organogramas equivalentes
  if(mostraLog){
    imprimir "========================================="
    imprimir "Total de organogramas equivalentes: ${listaOrganogramasEquivalentes.size()}"
    listaOrganogramasEquivalentes.each{ org ->
      imprimir "  Ex: ${org.exercicio} | Num: ${org.numero} | Limpo: ${org.numeroLimpo}"
    }
    imprimir "========================================="
  }

  if(listaOrganogramasEquivalentes.isEmpty()){
    suspender("\n[ERRO] - Não foi possível encontrar organogramas equivalentes.\n" +
              "Organogramas solicitados: $p_organograma_aux\n" +
              "Exercício: $exercicioInt")
  }

  criterioEmpenho += " and ("
  def contadorOrg = 0
  percorrer(listaOrganogramasEquivalentes){ orgEquivalente ->
    if(contadorOrg > 0){ criterioEmpenho += " or " }
    criterioEmpenho += "despesa.organograma.numero like '${orgEquivalente.numeroLimpo}%'"
    contadorOrg++
  }
  criterioEmpenho += ")"

  if(mostraLog){ imprimir "Critério aplicado: $criterioEmpenho" }
}



if(entidades){
  criterioEmpenho += " and entidade.id in ($entidades)"
  filtroMovimentacaoContabilEmpenho += " and entidade.id in ($entidades)"
}

// Salvar critério base ANTES do filtro de data — inclui organograma mas não inclui período
// Usado para aplicar corretamente o filtro nos restos a pagar (tipoDocumento == 'TODOS')
criterioEmpenhoBase = criterioEmpenho

if(periodoInicial != nulo && periodoFinal != nulo && tipoDocumento != 'RESTOS'){
  criterioEmpenho += " and (data >= $periodoInicial and data <= $periodoFinal)"
}

if(numeroEmpenho){
  //criterioEmpenho += " and numeroCadastro.numero in ($numeroEmpenho)"
  criterioEmpenho += " and ($filtroEmpenhos)"
  //filtroMovimentacaoContabilEmpenho += " and ($filtroAux)"
}

if(!numerosEAnosEmpenhos.isEmpty()) {
  filtrosBusca = [];
  numerosEAnosEmpenhos.each{it -> filtrosBusca << " (numero = ${it.numero} and exercicio.ano = ${it.exercicio}) "}
  filtroMovimentacaoContabilEmpenho += " and (${filtrosBusca.join(' or ')}) "
}

p_solicitacaoFornecimento = [];
se(solicitacaoFornecimento){
  solicitacaoFornecimento = solicitacaoFornecimento.dividir(~/,/)
  percorrer(solicitacaoFornecimento){
    p_solicitacaoFornecimento << Integer.valueOf(item)
  }
}


if(numeroProcesso) {
  //numeroProcesso = numeroProcesso.split(',')
  percorrer (numeroProcesso){ item ->
    (processo,ano) = item.expressao(~/\//).dividir()
    if (ano == null){ano = exercicio}
    if (indice == 0){
      criterioProcesso = "(processoAdministrativo.numeroProcesso = $processo and processoAdministrativo.anoProcesso = $ano)"
      filtroMovimentacaoContabilEmpenho += " and (processoAdministrativo.numeroProcesso = $processo and processoAdministrativo.anoProcesso = $ano)"
    }else {
      criterioProcesso += " or (processoAdministrativo.numeroProcesso = $processo and processoAdministrativo.anoProcesso = $ano)"
      filtroMovimentacaoContabilEmpenho += " or (processoAdministrativo.numeroProcesso = $processo and processoAdministrativo.anoProcesso = $ano)"
    }
  }
  criterioEmpenho += " and ${criterioProcesso}";    
}

if(p_contrato){
  //Buscando dados para o filtro de Contratos
  //p_contrato = p_contrato.split(',')
  percorrer (p_contrato){ item ->
    (contrato,ano) =  item.expressao(~/\//).dividir()
    if (ano == null){ ano = exercicio}
    if(indice == 0){
      filtroContratosCompras = "((contrato.numeroContratacao = $contrato and contrato.anoContratacao = $ano) or (processoAdministrativo.contrato.anoContratacao = $ano and processoAdministrativo.contrato.numeroContratacao = $contrato)) "; 
      //filtroMovimentacaoContabilEmpenho += " and ((contrato.numeroContratacao = $contrato and contrato.anoContratacao = $ano) or (processoAdministrativo.contrato.anoContratacao = $ano and processoAdministrativo.contrato.numeroContratacao = $contrato)) "; 
    } else {
      filtroContratosCompras += " or ((contrato.numeroContratacao = $contrato and contrato.anoContratacao = $ano)  or (processoAdministrativo.contrato.anoContratacao = $ano and processoAdministrativo.contrato.numeroContratacao = $contrato))"; 
      //filtroMovimentacaoContabilEmpenho += " or ((contrato.numeroContratacao = $contrato and contrato.anoContratacao = $ano)  or (processoAdministrativo.contrato.anoContratacao = $ano and processoAdministrativo.contrato.numeroContratacao = $contrato))"; 
    }
  }
  criterioEmpenho += " and (${filtroContratosCompras}) "
}

if(mostraLog){ imprimir "criterioEmpenho: $criterioEmpenho" }

listaIdsEmpenhos = []
//fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
fonteEmpenhos = Dados.contabilidade.v1.empenhos;

//imprimir filtroMovimentacaoContabilEmpenho

dadosMovimentacaoContabilEmpenho = fonteEmpenhos.busca(criterio: filtroMovimentacaoContabilEmpenho, campos: "id, contrato(numeroContratacao, anoContratacao)")

percorrer (dadosMovimentacaoContabilEmpenho) { itemMovimentacaoContabilEmpenho ->
  
  contratoAux = itemMovimentacaoContabilEmpenho.contrato.numeroContratacao
  anoAux = itemMovimentacaoContabilEmpenho.contrato.anoContratacao
  
  if(p_contrato){
    percorrer (p_contrato){ item ->
      (contrato,ano) =  item.expressao(~/\//).dividir()
      if (ano == null){ ano = exercicio}
      if(contratoAux == contrato && anoAux == ano){
        listaIdsEmpenhos << itemMovimentacaoContabilEmpenho.id
      }
    }
  }else{
    listaIdsEmpenhos << itemMovimentacaoContabilEmpenho.id
  }
}

if(tipoDocumento == 'RESTOS' && !listaIdsEmpenhos.isEmpty()){
  criterioEmpenho += " and id in (${listaIdsEmpenhos.unique().join(', ')})"
}else if(tipoDocumento in ('EMPENHOS') && !listaIdsEmpenhos.isEmpty()){
  criterioEmpenho += " and id not in (${listaIdsEmpenhos.unique().join(', ')})"
}else if(tipoDocumento in ('TODOS') && !listaIdsEmpenhos.isEmpty()){
  // criterioEmpenhoBase já contém o filtro de organograma (sem filtro de data)
  // O filtro de data é aplicado também nos restos a pagar para que empenhos de exercícios
  // anteriores não apareçam quando o usuário filtra por data de emissão do período atual
  def filtroDataRestos = (periodoInicial != nulo && periodoFinal != nulo) ? " and data >= $periodoInicial and data <= $periodoFinal" : ""
  criterioEmpenho = "(" + criterioEmpenho + ") or (" + criterioEmpenhoBase + filtroDataRestos + " and id in (${listaIdsEmpenhos.unique().join(', ')}) and estadoCadastro.prontoOuEmConversao = true)"
}

//imprimir "criterioEmpenho: "+criterioEmpenho

mapaVinculoPagamento = [:]
objDados = []
if (tipoDocumento != "DESPESAEXTRA"){
  dadosEmpenho = fonteEmpenho.busca(campos: camposEmpenho, criterio: criterioEmpenho, ordenacao: ordernacaoEmpenho )
  // PERCORRER EMPENHO
  percorrer(dadosEmpenho){ empenho ->
    
    empenhosResumido = [];
    // saldo a pagar dos pagamentos que faltam deste empenho
    saldoAPagar = 0.0;
    totalLiquidacoes = 0.0;
    totalPagamentos = 0.0;
    totalSaldoAPagar = 0.0;
    totalRetido = 0.0;
    totalRetidoPag = 0.0;
    existePagamento = "false";
    totalAnulaEmpenhos = 0.0;
    totalComplementoEmpenhos = 0.0;
    valorEmpenhadoLiquido = 0.0;
    valorRetencaoNaoVinc = 0.0;
    valorEmpenhadoLiquido = empenho.valor //Numeros.arredonda(empenho.valor,2);
    valorEmpenho = empenho.valor
    
    if(isHistorico){
      especificacaoEmpenho = "" + empenho.especificacao.removeEspacosEsquerda.removeEspacosDireita.expressao(~/\s/).substituirPor(" ")
    } else {
      especificacaoEmpenho = ""
    }
    
    //imprimir "Num Empenho: "+empenho.numeroCadastro.numero
    //imprimir "Proc Admin contrato: "+empenho.processoAdministrativo.contrato.numeroContratacao +"/"+ empenho.processoAdministrativo.contrato.anoContratacao
    //imprimir "Contrato: "+empenho.contrato.numeroContratacao+"/"+empenho.contrato.anoContratacao 
    
    contrato = ""
    if (empenho.processoAdministrativo.contrato.numeroContratacao){
      contrato = empenho.processoAdministrativo.contrato.numeroContratacao +"/"+ empenho.processoAdministrativo.contrato.anoContratacao
    }else{
      contrato = empenho.contrato.numeroContratacao+"/"+empenho.contrato.anoContratacao 
    }
    
    numeroPA = empenho.processoAdministrativo.numeroProcesso
    anoPA = empenho.processoAdministrativo.anoProcesso
    modalidadePA = empenho.processoAdministrativo.modalidade
    processoAdministrativo =""
    if (numeroPA && numeroPA != 0){
      processoAdministrativo = numeroPA +"/"+anoPA+" - "+modalidadePA 
    }

    /*INICIO ANULACAO DE EMPENHO*/
    fonteAnulaEmpenhos = Dados.contabilidade.v1.anulacoes.empenhos;
    
    dadosAnulaEmpenhos = fonteAnulaEmpenhos.busca(campos: "empenho.id, anulacao.valor", criterio: "empenho.id = $empenho.id and estadoCadastro.prontoOuEmConversao = true", ordenacao: "empenho.numeroCadastro.numero,empenho.data asc")
    
    // PERCORRER ANULAÇÃO DE EMPENHO
    percorrer(dadosAnulaEmpenhos){ anulaEmpenhos ->
      totalAnulaEmpenhos += anulaEmpenhos.anulacao.valor;
      valorEmpenho -= anulaEmpenhos.anulacao.valor;
    }
      
    /*INICIO COMPLEMENTO DE EMPENHO*/
    fonteComplementosEmpenhos = Dados.contabilidade.v1.complementosEmpenhos;

    dadosComplementosEmpenhos = fonteComplementosEmpenhos.busca(criterio: "empenho.id = $empenho.id",campos: "valor")
    
    // PERCORRER COMPLEMENTO DE EMPENHO

    percorrer(dadosComplementosEmpenhos){ itemComplementosEmpenhos ->
      totalComplementoEmpenhos += itemComplementosEmpenhos.valor
      valorEmpenho += itemComplementosEmpenhos.valor
    }
    
    /*FIM ANULACAO DE EMPENHO*/
    
    empenhosResumido << [
      numeroEmpenho: ""+empenho.numeroCadastro.numero,
      dataEmpenho: ""+empenho.data.formatar('dd/MM/yyyy'),
      valorEmpenho: Numeros.arredonda(empenho.valor,2),
      totalAnulacao: Numeros.arredonda(totalAnulaEmpenhos,2),
      totalComplemento: Numeros.arredonda(totalComplementoEmpenhos,2),
      valorEmpenhadoLiquido: Numeros.arredonda(valorEmpenhadoLiquido,2)
    ]
    
    totalEmpenho = Numeros.arredonda((valorEmpenhadoLiquido + totalComplementoEmpenhos - totalAnulaEmpenhos),2);
    
    /* INICIO LIQUIDACAO */
    listaLiquidacoes = [];
    liquidacoesEmpenhosResumido = [];
    fonteLiquidacoes = Dados.contabilidade.v1.liquidacoesEmpenhos;
    camposLiquidacoes = "id, valor, data, numeroCadastro.numero";
    criterioLiquidacoes = "empenho.id = $empenho.id and estadoCadastro.prontoOuEmConversao = true";
    
    
    dadosLiquidacoesEmpenhos = fonteLiquidacoes.busca(campos: camposLiquidacoes, criterio: criterioLiquidacoes, ordenacao: "data asc" )
    
    // PERCORRE A FONTE DE DADOS DE LIQUIDACAO PARA TRAZER AS LIQUIDAÇÕES DO EMPENHO EM QUESTÃO.
    percorrer(dadosLiquidacoesEmpenhos){ liquidacoes ->
      
      listaLiquidacoes << liquidacoes.id
      
      if(mostraLog){ imprimir "Liquidacao Nº:  $liquidacoes.numeroCadastro.numero -  Valor: $liquidacoes.valor" }
      
      valorLiquidadoLiquido = 0.0;
      
      /* ANULAÇÃO DE LIQUIDACAO */
      fonteAnulaLiquidacoes = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;

      totalAnulacao = 0.0; // totalizador de anulações de liquidacoes
      
      dadosAnulaLiquidacoes = fonteAnulaLiquidacoes.busca(campos: "liquidacao.id, anulacao.valor", criterio: "liquidacao.id = $liquidacoes.id" )
      
      percorrer(dadosAnulaLiquidacoes){ anulaLiquidacoes ->
        if(mostraLog){ imprimir "Anulação Liquidacao - Id - $anulaLiquidacoes.id -  Valor: $anulaLiquidacoes.anulacao.valor" }
        totalAnulacao = totalAnulacao + anulaLiquidacoes.anulacao.valor;
      }
      /* FIM ANULAÇÃO DE LIQUIDACAO */
      
      /* INICIO COMPROVANTES DA LIQUIDACAO */
      fonteComprovantes = Dados.contabilidade.v1.comprovantesLiquidacoes;

      comprovantesDaLiquidacao = "";
      
      
      dadosComprovantesLiquidacoes = fonteComprovantes.busca(campos: "liquidacao(id), comprovanteVinculo(comprovante(numero, serie, data, tipo(descricao, tipoPadrao)))", criterio: "liquidacao.id = $liquidacoes.id")
      
      percorrer(dadosComprovantesLiquidacoes){ comprovanteLiquidacoes ->
        
        if(comprovantesDaLiquidacao.size() > 0){
          comprovantesDaLiquidacao = comprovantesDaLiquidacao + ", ";
        }
        comprovantesDaLiquidacao = comprovantesDaLiquidacao +  comprovanteLiquidacoes.comprovanteVinculo.comprovante.numero;
        
        if(mostraLog){ imprimir " Comprovantes da Liquidacao: "  + comprovantesDaLiquidacao }
      }
      /* FIM COMPROVANTES DA LIQUIDACAO */
      
      /* INICIO RETENÇÕES DA LIQUIDACAO */
      fonteRetencoesLiq = Dados.contabilidade.v1.retencoes.liquidacoes;
      valorRetido = 0.0;
      
      dadosRetencoesLiq = fonteRetencoesLiq.busca(campos: "id, liquidacao.id, liquidacao.numeroCadastro.numero, retencaoVinculo.valor", criterio: "liquidacao.id = $liquidacoes.id")
      
      percorrer(dadosRetencoesLiq){ retencoes ->
        valorRetido = Numeros.arredonda((valorRetido + retencoes.retencaoVinculo.valor),2);
        totalRetido = Numeros.arredonda((totalRetido + retencoes.retencaoVinculo.valor),2);
      }
      /* FIM RETENÇÕES DA LIQUIDACAO */
      
      if(mostraLog){ 
        imprimir "valorRetido: $valorRetido"
        imprimir "totalRetido: $totalRetido"
      }
      
      //MONTANDO A LISTA DE LIQUIDAÇÕES
      valorLiquidadoLiquido = (liquidacoes.valor - (valorRetido))
      
      //Caso a liquidação tenha sido totalmente anulada, não vai aparecer no relatório
      if(valorLiquidadoLiquido <= 0){
        listaLiquidacoes.remove(listaLiquidacoes.indexOf(liquidacoes.id))
        totalRetido -= valorRetido;
        continuar();
      }
      // TOTAL DE LIQUIDACOES
      totalLiquidacoes = Numeros.arredonda((totalLiquidacoes + valorLiquidadoLiquido - totalAnulacao),2);

      /* INICIO PAGAMENTOS VINCULOS LIQUIDACOES */
      fontePagamentosVincLiquid = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
      
      dadosPagamentosVincLiquid = fontePagamentosVincLiquid.busca(campos: "pagamento.id, liquidacao.id, liquidacao.numeroCadastro.numero, liquidacao.valor", criterio: "liquidacao.id = $liquidacoes.id" )
      
      idPag = 0
      idLiquidacao = 0
      
      percorrer(dadosPagamentosVincLiquid){ vinculos ->
        chave = vinculos.pagamento.id
        listLiq = [
          codLiquida: vinculos.liquidacao.numeroCadastro.numero,
          valorLiquida: vinculos.liquidacao.valor - totalAnulacao
        ]
        if (!mapaVinculoPagamento[chave]) {
          idPag = vinculos.pagamento.id;
          idLiquidacao = vinculos.liquidacao.id
          
          mapaVinculoPagamento[chave] = [listLiq]
          
        } else {
          mapaVinculoPagamento[chave] << listLiq
        }

        //parar();
      }
      /* FIM PAGAMENTOS VINCULOS LIQUIDACOES */
      
      //if(valorLiquidadoLiquido != 0.0){
      liquidacoesEmpenhosResumido << [
        numeroLiquidacao: ""+liquidacoes.numeroCadastro.numero,
        dataLiquidacao: ""+liquidacoes.data.formatar('dd/MM/yyyy'),
        valorLiquidacao: Numeros.arredonda(liquidacoes.valor,2),
        totalAnulacao: Numeros.arredonda(totalAnulacao,2),
        valorLiquidadoLiquido: Numeros.arredonda(valorLiquidadoLiquido,2),
        comprovantesDaLiquidacao: comprovantesDaLiquidacao,
        valorRetido: valorRetido?:0.0,
        idPag: idPag,
        idLiquidacao: idLiquidacao
      ]
      //}
      //idPag = 0
    }
    /* FIM LIQUIDACAO E SUAS ANULAÇÕES */
    
    if(mostraLog){ imprimir "listaLiquidacoes: " + listaLiquidacoes }
    
    /* INICIO PAGAMENTOS */
    pagamentosEmpenhosResumido = [];
    fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
    camposPagamentos = "id, data, numeroCadastro.numero, empenho(id,valor), valorTotalPagamento, baixa(valor, numeroDocumento, contaBancariaCredor(conta(numero, digito, agencia(numeroAgencia,digitoAgencia))))";
    
    dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: camposPagamentos, criterio: "empenho.id = $empenho.id", ordenacao: "data asc" )
    
    totalAnulacaoPagamento = 0.0;
    restoPagoAnterior = false
    // PERCORRE A FONTE DE DADOS DE PAGAMENTOS PARA TRAZER OS PAGAMENTOS DO EMPENHO EM QUESTÃO.
    percorrer(dadosPagamentosEmpenhos){ pagamentos ->
      
      valorRetido = 0.0
      
      
      existePagamento = "true";
      
      
      /* INICIO ANULACAO PAGAMENTOS */
      fonteAnulaPagamentos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
      totalAnulacaoPagamento = 0.0;
      
      dadosAnulaPagamentos = fonteAnulaPagamentos.busca(campos: "pagamento.id, anulacao.valor", criterio: "pagamento.id = $pagamentos.id" )
      
      percorrer(dadosAnulaPagamentos){ anulaPagamentos ->
        totalAnulacaoPagamento = totalAnulacaoPagamento + anulaPagamentos.anulacao.valor;
        if(mostraLog){ imprimir "Anulacoes da Pagamentos $anulaPagamentos.pagamento.id " + totalAnulacaoPagamento }
      }
      /* FIM ANULACAO PAGAMENTOS */
      
      valorPagamentoLiquido = 0.0;
      valorPagamentoLiquido = (pagamentos.baixa.valor);
      
      // TOTAL DE PAGAMENTOS FEITOS PARA O EMPENHO EM QUESTÃO
      totalPagamentos = Numeros.arredonda((totalPagamentos + valorPagamentoLiquido - totalAnulacaoPagamento),2);
      
      //percorrer a lista de liquidacoesEmpenhosResumido
      liquidacoesEmpenhosResumido.each{ liq ->
        
        if(liq.idPag == pagamentos.id){
          valorRetido += (liq.valorRetido)?:0.0
          
          // Removendo os Ids de Liquidações que já tiveram pagamento
          if(listaLiquidacoes.findAll { it -> it == liq.idLiquidacao }){
            if(mostraLog){ imprimir "liq.idLiquidacao: $liq.idLiquidacao" }
            listaLiquidacoes.remove(listaLiquidacoes.indexOf(liq.idLiquidacao))
          }
        }
      }
      
      /* INICIO RETENÇÕES DO PAGAMENTO */
      fonteRetencoesPag = Dados.contabilidade.v1.retencoes.pagamentos;
      valorRetidoPag = 0.0;
      
      dadosRetencoesPag = fonteRetencoesPag.busca(campos: "id,pagamento.id, retencaoVinculo.valor", criterio: "pagamento.id = $pagamentos.id" )
      
      percorrer(dadosRetencoesPag){ retencoesPag ->
        valorRetidoPag = Numeros.arredonda((valorRetidoPag + retencoesPag.retencaoVinculo.valor),2);
        totalRetidoPag = Numeros.arredonda((totalRetidoPag + retencoesPag.retencaoVinculo.valor),2);
      }
      /* INICIO RETENÇÕES DO PAGAMENTO */
      
      if(mostraLog){ imprimir "saldoAPagar antes: $saldoAPagar" }

      if(saldoAPagar == 0.0){
        saldoAPagar = (valorEmpenho - (valorPagamentoLiquido + valorRetido + valorRetidoPag - totalAnulacaoPagamento));
      }else{
        saldoAPagar = (saldoAPagar - (valorPagamentoLiquido + valorRetido + valorRetidoPag - totalAnulacaoPagamento));
      }
      
      if (saldoAPagar == 0 && pagamentos.data < dataInicial) {
        restoPagoAnterior = true
      }

      // TOTAL DE SALDO A PAGAR PARA O EMPENHO EM QUESTÃO
      totalSaldoAPagar = Numeros.arredonda((totalSaldoAPagar + saldoAPagar),2);
      if(mostraLog){ imprimir "totalSaldoAPagar: $totalSaldoAPagar" }
      
      if (pReferenciaLiquidacao == "SIM") {
        listLiq = mapaVinculoPagamento[pagamentos.id]
      } else {
        listLiq = []
      }
      
      //if(valorPagamentoLiquido != 0.0){
      pagamentosEmpenhosResumido << [ 
        numeroPagamento: ""+pagamentos.numeroCadastro.numero,
        dataPagamento: ""+pagamentos.data.formatar('dd/MM/yyyy'),
        valorPagamento: Numeros.arredonda(valorPagamentoLiquido, 2),
        totalAnulacaoPagamento: Numeros.arredonda(totalAnulacaoPagamento, 2),
        saldoAPagar: Numeros.arredonda(saldoAPagar, 2),
        valorRetidoPag: Numeros.arredonda(valorRetidoPag, 2),
        listaLiquidacao: listLiq
      ]
      //}
    }
    
    if (restoPagoAnterior) {
      continuar()
    }
    /* FIM DOS PAGAMENTOS E SUAS ANULAÇÕES */
    
    if(mostraLog){
      imprimir "listaLiquidacoes.size(): " + listaLiquidacoes.size()
      imprimir "listaLiquidacoes Final: " + listaLiquidacoes
    }
    
    /* INICIO DAS RETENCOES DAS LIQUIDACOES NAO VINCULADAS A PAGAMENTOS */
    if(listaLiquidacoes.size() > 0){
      
      listaLiquidacoes = (""+listaLiquidacoes).expressao(~/[\[\]]/).substituirPor("")
      
      dadosRetencoesLiq = fonteRetencoesLiq.busca(campos: "id, liquidacao.id, liquidacao.numeroCadastro.numero, retencaoVinculo.valor", criterio: "liquidacao.id in ($listaLiquidacoes)" )
      
      percorrer(dadosRetencoesLiq){ retencoes ->
        valorRetencaoNaoVinc = valorRetencaoNaoVinc + retencoes.retencaoVinculo.valor
      }
      
    } //FIM CONDICAO PARA listaLiquidacoes > 0
    /* FIM DAS RETENCOES DAS LIQUIDACOES NAO VINCULADAS A PAGAMENTOS */
    
    if(mostraLog){
      imprimir "-----------------------------------------"
      imprimir "existePagamento: $existePagamento"
      imprimir "saldoAPagar: $saldoAPagar"
      imprimir "valorEmpenho: $valorEmpenho"
      imprimir "totalRetido: $totalRetido"
      imprimir "-----------------------------------------"
    }
    
    // SE NÃO EXISTIR PAGAMENTO O SALDO A PAGAR DEVE SER O VALOR DO EMPENHO
    if(existePagamento == "false"){
      saldoAPagar = Numeros.arredonda(((saldoAPagar + valorEmpenho) - totalRetido),2);
      valorRetencaoNaoVinc = 0;
    }
    
    // QUANDO O EMPENHO TEVE RETENCAO TOTAL
    if(saldoAPagar == 0 && valorEmpenho == totalRetido){
      valorRetencaoNaoVinc = 0;
    }
    
    if(mostraLog){ imprimir "saldoAPagar Final: $saldoAPagar" }
    
    listaDados = [
      tipoDado: "EMPENHO", 
      idEmpenho: ""+empenho.id,
      exercicioAno: ""+empenho.exercicio.ano,
      idEntidade: ""+empenho.entidade.id,
      entidadeNome: ""+empenho.entidade.nome,
      numeroEmpenho: ""+empenho.numeroCadastro.numero,
      dataEmpenho: empenho.data,
      valorEmpenho: valorEmpenho,
      empenho: empenhosResumido,
      totalEmpenho: totalEmpenho,
      especificacaoEmpenho: especificacaoEmpenho,
      idCredor: ""+empenho.credor.id,
      nomeCredor: ""+empenho.credor.nome,
      liquidacoes: liquidacoesEmpenhosResumido,
      totalLiquidacoes: totalLiquidacoes,
      pagamentos: pagamentosEmpenhosResumido,
      valorRetencaoNaoVinc: valorRetencaoNaoVinc,
      totalPagamentos: totalPagamentos,
      saldoFinalAPagar: saldoAPagar,
      totalRetido: totalRetido,
      totalRetidoPag: totalRetidoPag,
      retencao: retencao,
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao,
      contrato: contrato,
      processoAdministrativo: processoAdministrativo
    ];
    
    if(isEmpenhoAnulado == true && isEmpenhoPago == true){
      
      if(mostraLog){ imprimir "INSERINDO LINHA 1... numero: $empenho.numeroCadastro.numero | data: $empenho.data | valorEmpenho: $valorEmpenho | saldo: $saldoAPagar + $valorRetencaoNaoVinc | " }
      
      // ADICIONA A COLEÇÃO A NOVA LINHA QUANDO DEMONSTRAR EMPENHOS TOTALMENTE PAGOS E ANULADOS IGUAL A SIM
      objDados << listaDados
      
    } else if((isEmpenhoAnulado == false && valorEmpenho > 0) && (isEmpenhoPago == false && saldoAPagar > 0 ) ){
      
      if(mostraLog){ imprimir "INSERINDO LINHA 2... numero: $empenho.numeroCadastro.numero | data: $empenho.data | valorEmpenho: $valorEmpenho | saldo: $saldoAPagar + $valorRetencaoNaoVinc | " }
      
      // ADICIONA A COLEÇÃO A NOVA LINHA QUANDO DEMONSTRAR EMPENHOS TOTALMENTE PAGOS E ANULADOS IGUAL A NAO
      objDados << listaDados
      
    } else if(isEmpenhoAnulado == false && (isEmpenhoPago == true && saldoAPagar >= 0) ){
      
      if(mostraLog){ imprimir "INSERINDO LINHA 3... numero: $empenho.numeroCadastro.numero | data: $empenho.data | valorEmpenho: $valorEmpenho | saldo: $saldoAPagar + $valorRetencaoNaoVinc | " }
      
      // ADICIONA A COLEÇÃO A NOVA LINHA QUANDO DEMONSTRAR EMPENHOS ANULADOS IGUAL A NAO COM VALOR MAIOR QUE ZERO
      objDados << listaDados
      
    } else if( (isEmpenhoAnulado == true && valorEmpenho >= 0 ) && isEmpenhoPago == false ){
      
      if(mostraLog){ imprimir "INSERINDO LINHA 4... numero: $empenho.numeroCadastro.numero | data: $empenho.data | valorEmpenho: $valorEmpenho | saldo: $saldoAPagar + $valorRetencaoNaoVinc | " }
      
      // ADICIONA A COLEÇÃO A NOVA LINHA QUANDO DEMONSTRAR EMPENHOS PAGOS IGUAL A NAO COM SALDO A PAGAR MAIOR QUE ZERO
      objDados << listaDados
    } // FIM CONDICAO EMPENHOS PAGOS
    
  }
}

if (tipoDocumento == 'TODOS' || tipoDocumento == 'DESPESAEXTRA') {
  fonteDespesasExtras = Dados.contabilidade.v1.despesasExtras;
  
  filtroDespesasExtras = "credor.id = $credor and data >= $periodoInicial and data <= $periodoFinal"
  
  if(entidades){
    filtroDespesasExtras += " and entidade.id in ($entidades)"
  }
  
  dadosDespesasExtras = fonteDespesasExtras.busca(criterio: filtroDespesasExtras,campos: "valor, situacao, paga, baixa(numeroDocumento, data), numeroCadastro(numero), data, id, exercicio (ano), entidade(id,nome), credor (id,nome)")
  
  percorrer (dadosDespesasExtras) { itemDespesasExtras ->
    vlrRetencao = 0.00
    vlrAnulacao = 0.00
    
    //imprimir itemDespesasExtras
    
    fonteDespesasExtras = Dados.contabilidade.v1.retencoes.despesasExtras;
    
    filtroDespesasExtras = "despesaExtra.id = $itemDespesasExtras.id"
    
    dadosDespesasExtras = fonteDespesasExtras.busca(criterio: filtroDespesasExtras,campos: "retencaoVinculo(valor)")
    
    percorrer (dadosDespesasExtras) { itemRetencaoDespesa ->
      vlrRetencao += itemRetencaoDespesa.retencaoVinculo.valor
    }
    
    fonteDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras;
    
    filtroDespesasExtras = "despesaExtra.id = $itemDespesasExtras.id"
    
    dadosDespesasExtras = fonteDespesasExtras.busca(criterio: filtroDespesasExtras,campos: "anulacao(valor)")
    
    percorrer (dadosDespesasExtras) { itemAnulacaoDespesa ->
      vlrAnulacao += itemAnulacaoDespesa.anulacao.valor
    }
    
    
    
    objDados << [
      tipoDado: "DESPESAEXTRA",
      idEmpenho: itemDespesasExtras.id,
      valorEmpenho: itemDespesasExtras.valor,
      exercicioAno: itemDespesasExtras.exercicio.ano,
      dataEmpenho: itemDespesasExtras.data,
      idEntidade: itemDespesasExtras.entidade.id,
      entidadeNome: itemDespesasExtras.entidade.nome,
      numeroEmpenho: itemDespesasExtras.numeroCadastro.numero,
      idCredor: itemDespesasExtras.credor.id,
      nomeCredor: itemDespesasExtras.credor.nome,
      dataBaixa: itemDespesasExtras.baixa.data.format('dd/MM/yyyy'),
      vlrRetencao: vlrRetencao,
      vlrAnulacao: vlrAnulacao,
      valorPago: itemDespesasExtras.paga ? itemDespesasExtras.valor : 0.00,
      saldoPagar: itemDespesasExtras.paga ? 0.00 : itemDespesasExtras.valor - vlrRetencao - vlrAnulacao,
      totalDespesa: itemDespesasExtras.valor
    ]
  }
}

objDados.each{ it ->
  imprimir it
  fonte.inserirLinha(it)
}

// RETORNA A COLEÇÃO FEITA
retornar fonte;
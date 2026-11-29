utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

fonte = Dados.dinamico.v2.novo([
  descricaoliquida: Esquema.caracter,
  despesanumero: Esquema.caracter,
  iddespesanumero: Esquema.numero,
  docs: Esquema.caracter,
  idEntidade: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  idLiq: Esquema.caracter,
  numeroLiq: Esquema.caracter,
  dataLiq: Esquema.caracter,
  dataVencimentoLiquidacao: Esquema.caracter,
  valorLiq: Esquema.numero,
  valorAnlLiq: Esquema.numero,
  valorRetLiq: Esquema.numero,
  valorSaldo: Esquema.numero,
  numeroEmp: Esquema.caracter,
  numeroRec: Esquema.caracter,
  numeroFuncao: Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  numeroPrograma: Esquema.caracter,
  numeroAcao: Esquema.caracter,
  numeroDespesa: Esquema.caracter,
  numeroNaturezaDesp: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  idCredor: Esquema.caracter,
  numeroOrgao: Esquema.caracter,
  numeroUnidade: Esquema.caracter,
  anoEmp:  Esquema.inteiro,
  periodo: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                    cpf: Esquema.caracter,
                                    funcao: Esquema.caracter,
                                    complemento: Esquema.caracter ]),
  siaficIdentificacao: Esquema.caracter
]);

// ==== PARÂMETROS DO RELATÓRIO ====
especificacaoLiquida = parametros.especificacaoLiquida?.selecionado?.valor ?: nulo
dataIni = parametros.dataIni.valor
dataFim = parametros.dataFim.valor
exercicioEmp = parametros.exercicioEmp.valor.toInteger()
consolidado = parametros.consolidado.selecionado.valor
entidade = parametros.entidade?.valor ?: nulo
numerosLiq = parametros.numerosLiq?.selecionados?.valor ?: nulo
despesa = parametros.despesa?.valor ?: nulo
recurso = parametros.recurso?.selecionados?.valor ?: nulo
credor = parametros.credor?.valor ?: nulo
natureza = parametros.natureza?.valor ?: nulo
organograma = parametros.organograma?.selecionados.valor ?: nulo
funcao = parametros.funcao?.selecionados?.valor ?: nulo
subfuncao = parametros.subfuncao?.selecionados?.valor ?: nulo
programa = parametros.programa?.selecionados?.valor ?: nulo
acao = parametros.acao?.selecionados?.valor ?: nulo
marcador = parametros.marcador?.selecionados?.valor ?: nulo
codigoAssinatura = parametros.assinatura?.valor ?: null
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor ?: null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_nivelAcao = (parametros.p_nivelAcao.valor ?: null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null
p_conteudo_acao = parametros?.p_conteudo_acao?.selecionados?.valor ?: []
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor ?: []
pListasApenasPagos = parametros.pListasApenasPagos.selecionado.valor
ordenar = parametros.ordenar?.selecionado?.valor

exercicio = Numeros.numero(parametros.dataFim.valor.format("yyyy"))

// ==== FONTES DE DADOS ====
fonteOrganogramas = Dados.contabilidade.v1.organogramas
fonteAnulacaoLiquiEmp = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos
fonteRetencaoLiq = Dados.contabilidade.v1.retencoes.liquidacoes
fonteAnulacaoRetencaoLiquiEmp = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes
fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos

// ==== ASSINATURAS ====
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)

// ==== FUNÇÕES AUXILIARES ====

def validarConteudoNivel = { conteudo, nomeParametro ->
  for(item in conteudo){
    if("${item}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro '$nomeParametro' aceita somente números! \nConteúdo com erro : ${item}")
    }
  }
}

def construirFiltrosNivel = { conteudos, nivel, niveis ->
  def filtros = []
  def qtdAnt = (niveis.findAll{it.nivel < nivel}.size() > 0) ? niveis.findAll{it.nivel < nivel}.digitos.sum() : 0
  def nvConfig = niveis.find{it.nivel == nivel}
  
  for(item in conteudos){
    def aux = nvConfig.digitos - "$item".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível informado para busca é maior que a quantidade do nível selecionado. \nNível : '${nvConfig.nivel}-${nvConfig.descricao}' aceita no máximo ${nvConfig.digitos} caracteres, \nconteúdo informado ${item}!")
    }
    filtros.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${item}%'")
  }
  return filtros
}

def aplicarFiltrosComuns = { criterio, params ->
  def c = criterio
  
  if(params.entidade){
    c += " and empenho.entidade.id in (${params.entidade})"
  }
  if(params.credor){
    c += " and (empenho.credor.id in (${params.credor}) or empenho.precatorio.credor.id in (${params.credor}) or empenho.divida.credor.id in (${params.credor}))"
  }
  if(params.despesa){
    c += " and empenho.despesa.numero in (${params.despesa})"
  }
  if(params.natureza){
    def nat = params.natureza.replace("?", "_").dividir(~/,/)
    c += " and ("
    nat.eachWithIndex { item, idx ->
      if(idx == 0){
        c += "empenho.natureza.numero like '$item%'"
      } else {
        c += " or empenho.natureza.numero like '$item%'"
      }
    }
    c += ")"
  }
  if(params.organograma){
    def critOrg = []
    def orgQuotados = params.organograma.collect{"'$it'"}
    fonteOrganogramas.busca(
      campos: "configuracao(id), nivel, numero, descricao, numeroFormatado, numeroFormatadoReduzido", 
      criterio: "configuracao.id = ${params.configOrganograma} and numero in (${orgQuotados.join(', ')})", 
      ordenacao: "numero asc"
    ).each{ configOrg ->
      for(org in params.organograma.sort{it}){
        if(configOrg.numero == org){
          def o = Caracteres.substituir(configOrg.numeroFormatadoReduzido, ".", "")
          critOrg << "empenho.despesa.organograma.numero like '$o%'"
        }
      }
    }
    if(critOrg.size() > 0){
      c += " and (" + critOrg.join(' or ') + ")"
    }
  }
  if(params.funcao){
    c += " and empenho.despesa.funcao.id in (${params.funcao.join(',')})"
  }
  if(params.subfuncao){
    c += " and empenho.despesa.subfuncao.id in (${params.subfuncao.join(',')})"
  }
  if(params.programa){
    c += " and empenho.despesa.programa.id in (${params.programa.join(',')})"
  }
  if(params.acao){
    c += " and ("
    params.acao.eachWithIndex { item, idx ->
      def o = Caracteres.substituir(item, ".", "")
      if(idx == 0){
        c += " empenho.despesa.acao.numero like '$o%'"
      } else {
        c += " or empenho.despesa.acao.numero like '$o%'"
      }
    }
    c += ")"
  }
  if(params.filtroListOrg && params.filtroListOrg.size() > 0){
    c += " and (${params.filtroListOrg.collect{"empenho.despesa.organograma.${it}"}.join(' or ')})"
  }
  if(params.filtroListAcao && params.filtroListAcao.size() > 0){
    c += " and (${params.filtroListAcao.collect{"empenho.despesa.acao.${it}"}.join(' or ')})"
  }
  
  return c
}

def obterCredor = { liquidacao ->
  def idCredor = 0
  def nomeCredor = ""
  def identificador = liquidacao.empenho.identificador
  
  if(identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
    idCredor = liquidacao.empenho.credor.id
    nomeCredor = liquidacao.empenho.credor.nome
  }else if(identificador == "DIARIA"){
    idCredor = liquidacao?.empenho?.diaria?.credor?.id ?: liquidacao.empenho.credor.id
    nomeCredor = liquidacao?.empenho?.diaria?.credor?.nome ?: liquidacao.empenho.credor.nome
  }else if(identificador == "PRECATORIO"){
    idCredor = liquidacao.empenho.precatorio.credor.id
    nomeCredor = liquidacao.empenho.precatorio.credor.nome
  }else if(identificador == "DIVIDA"){
    idCredor = liquidacao.empenho.divida.credor.id
    nomeCredor = liquidacao.empenho.divida.credor.nome
  }
  
  return [id: idCredor, nome: nomeCredor]
}

// ==== VALIDAÇÕES E FILTROS DE ORGANOGRAMA ====
if(p_conteudo_organograma.size() > 0 && p_nivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(organograma != null && p_conteudo_organograma.size() > 0){ // quando tiver filtro por organograma e por nível deve 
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
  
  validarConteudoNivel(p_conteudo_organograma, "Conteúdo Nível organograma")
  filtroListOrg = construirFiltrosNivel(p_conteudo_organograma, p_nivelOrganograma, niveisOrganogramas)
}

// AÇÕES
if(p_conteudo_acao.size() > 0 && p_nivelAcao == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do ação, é necessário selecionar um nível!")
}
if(acao != null && p_conteudo_acao.size() > 0){ // quando tiver filtro por acao e por nível deve 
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
  
  validarConteudoNivel(p_conteudo_acao, "Conteúdo Nível ação")
  filtroListAcao = construirFiltrosNivel(p_conteudo_acao, p_nivelAcao, niveisAcoes)
}


fonteAcoes = Dados.contabilidade.v1.acoes
mapFormatacaoAcoes = [:]

// Buscar ações que cubram qualquer um dos exercícios permitidos (atual e anterior)
def exercicioAnterior = exercicioEmp - 1
def acoesExercicioAtual = fonteAcoes.busca(
  criterio: "ppa.quadrienio.inicio <= $exercicioEmp and ppa.quadrienio.fim >= $exercicioEmp", 
  campos: "numero, numeroFormatado"
)
def acoesExercicioAnterior = fonteAcoes.busca(
  criterio: "ppa.quadrienio.inicio <= $exercicioAnterior and ppa.quadrienio.fim >= $exercicioAnterior", 
  campos: "numero, numeroFormatado"
)

// Combinar ambas as buscas no mapa
for(acao in acoesExercicioAtual){
  mapFormatacaoAcoes[acao.numero] = acao.numeroFormatado
}
for(acao in acoesExercicioAnterior){
  mapFormatacaoAcoes[acao.numero] = acao.numeroFormatado
}

def getAcaoFormatada = { numeroAcao ->
  return mapFormatacaoAcoes[numeroAcao] ?: numeroAcao
}

// ==== CONFIGURAÇÕES ORÇAMENTÁRIAS E MÁSCARAS DE FORMATAÇÃO ====

// Verificar se houve mudança na configuração de recursos entre exercícios
configuracoesOrcamentarias = utilitarios.configuracoesCloudV2(Datas.ano(dataFim))
configuracoesOrcamentariasAux = utilitarios.configuracoesCloudV2(exercicioEmp)

hasTrocaConfiguracao = configuracoesOrcamentariasAux.recurso && 
                       configuracoesOrcamentarias.recurso != configuracoesOrcamentariasAux.recurso

// Configurar máscaras de formatação
mascaraNaturezaDespesa = utilitarios.formatacaoMascara([
  configuracao: "NATUREZA_DESPESA",
  id: configuracoesOrcamentarias.naturezaDespesa
])
mascaraOrganograma = utilitarios.formatacaoMascara([
  configuracao: "ORGANOGRAMA",
  id: configuracoesOrcamentarias.organograma
])
mascaraRecurso = utilitarios.formatacaoMascara([
  configuracao: "RECURSO",
  id: (hasTrocaConfiguracao ? configuracoesOrcamentariasAux.recurso : configuracoesOrcamentarias.recurso)
])
periodo = "Período de " + dataIni.format('dd/MM/yyyy') + " a " + dataFim.format('dd/MM/yyyy')

// Converter datas para formato SQL
dataIni = dataIni.format("yyyy-MM-dd")
dataFim = dataFim.format("yyyy-MM-dd")

// ==== CONSTRUÇÃO DE CRITÉRIOS DE BUSCA ====

def exerciciosPermitidos = [exercicioEmp, exercicioEmp - 1]
criterioLiquidacoes = "empenho.exercicio.ano in (${exerciciosPermitidos.join(',')})"

def anoDataFim = Numeros.numero(parametros.dataFim.valor.format("yyyy"))

// Processar recursos (lógica complexa de validação)
if(recurso){
  def recursosIds = []
  def primeiroValor = recurso[0].toString()
  
  if(primeiroValor.tamanho() > 10){
    // São números de recursos, buscar IDs
    def recursosNumeros = recurso.collect{ it.toString() }
    def configRecursoId = configuracoesOrcamentariasAux.recurso
    def fonteBuscaRecursos = Dados.contabilidade.v1.recursos.busca(
      campos: "id, numero",
      criterio: "configuracao.id = $configRecursoId and numero in (${recursosNumeros.collect{"'$it'"}.join(',')})"
    )
    
    for(rec in fonteBuscaRecursos){
      recursosIds << rec.id
    }
    
    if(recursosIds.size() == 0){
      suspender("\n[ERRO] Recursos não encontrados!\n\nNúmeros informados: ${recursosNumeros.join(', ')}\n\nVerifique se os números de recursos estão corretos e pertencem ao exercício $exercicioEmp.")
    }
    
    recurso = recursosIds
  } else {
    // São IDs, validar se existem
    recursosIds = recurso.collect{ Numeros.numero(it.toString()) }
    def fonteBuscaRecursos = Dados.contabilidade.v1.recursos.busca(
      campos: "id, numero, configuracao(id)",
      criterio: "id in (${recursosIds.join(',')})"
    )
    
    def idsEncontrados = []
    for(rec in fonteBuscaRecursos){
      idsEncontrados << rec.id
    }
    
    if(idsEncontrados.size() == 0){
      suspender("\n[ERRO] Recursos informados não encontrados!\n\nIDs informados: ${recursosIds.join(', ')}\n\nEsses recursos não existem no sistema.\nVerifique se os IDs estão corretos.")
    }
    
    recurso = idsEncontrados
  }
  
  if(recurso && recurso.size() > 0){
    criterioLiquidacoes += " and recurso.id in (${recurso.join(',')})"
  }
}

// Aplicar demais filtros usando função auxiliar
criterioLiquidacoes = aplicarFiltrosComuns(criterioLiquidacoes, [
  entidade: entidade,
  credor: credor,
  despesa: despesa,
  natureza: natureza,
  organograma: organograma,
  funcao: funcao,
  subfuncao: subfuncao,
  programa: programa,
  acao: acao,
  filtroListOrg: filtroListOrg,
  filtroListAcao: filtroListAcao,
  configOrganograma: configuracoesOrcamentarias.organograma
])

// ==== TRATAMENTO DE TROCA DE CONFIGURAÇÃO DE RECURSOS ====
// Quando há mudança na configuração de recursos entre exercícios,
// é necessário mapear os recursos por empenho para formatação correta

mapaRecursos = [:]
mascarasRecursos = [:]

if(hasTrocaConfiguracao){
  // Buscar recursos dos empenhos (critério base sem recurso.id)
  def criterioRecursos = criterioLiquidacoes
  
  // Remover filtro de recursos se existir (fonte recursosEmpenhosExercicios usa campo diferente)
  if(recurso && recurso.size() > 0){
    criterioRecursos = criterioRecursos.replaceAll(~/ and recurso\.id in \([^)]+\)/, "")
  }
  
  fonteRecursosEmpenhosExercicios = Dados.contabilidade.v1.recursosEmpenhosExercicios
  
  dadosRecursosEmpenhosExercicios = fonteRecursosEmpenhosExercicios.busca(
    criterio: criterioRecursos,
    campos: "exercicio.ano, empenho.id, recurso(id, numero)",
    ordenacao: "empenho.exercicio.ano asc"
  )
  
  // Mapear recursos por empenho (filtrando por recursos selecionados se necessário)
  for (itemRecursosEmpenhos in dadosRecursosEmpenhosExercicios) {
    // Se recursos foram especificados, filtrar apenas os solicitados
    def recursoAtual = itemRecursosEmpenhos.recurso.id
    if(!recurso || recurso.size() == 0 || recurso.contains(recursoAtual)){
      mapaRecursos[itemRecursosEmpenhos.empenho.id] = [
        exercicioAno: itemRecursosEmpenhos.exercicio.ano,
        numeroRecurso: itemRecursosEmpenhos.recurso.numero
      ]
    }
  }
  
  // Configurar máscaras de formatação por ano
  mapaRecursos.groupBy{it.value.exercicioAno}.collect{it.key}.each{ ano ->
    mascarasRecursos[ano] = utilitarios.formatacaoMascara(
      utilitarios.configuracoesCloud(ano).find{item -> item.configuracao == "RECURSO"}
    )
  }
}

// ==== ADICIONAR FILTRO DE NUMERAÇÕES APÓS RECONSTRUÇÃO DO CRITÉRIO ====
// IMPORTANTE: numerosLiq é aplicado POR ÚLTIMO para não interferir na busca de recursos
// EXCEÇÃO: Se numerosLiq está preenchido, NÃO reconstruir critério (pode excluir liquidações de outros empenhos)
def numerosLiqOriginal = numerosLiq
if(numerosLiq){
  numerosLiq = utilitarios.numeracaoDocumentosLotes(numerosLiq);
}

if(mapaRecursos.size() > 0 && !numerosLiqOriginal){
  listaIds = mapaRecursos.collect{it.key}
  
  // Reconstruir critério mantendo TODOS os filtros anteriores
  def criterioBase = "empenho.exercicio.ano in (${exerciciosPermitidos.join(',')})"
  //criterioBase += " and empenho.id in (${listaIds.join(',')})"
  
  // Reaplicar filtros comuns usando função auxiliar
  criterioBase = aplicarFiltrosComuns(criterioBase, [
    entidade: entidade,
    credor: credor,
    despesa: despesa,
    natureza: natureza,
    organograma: organograma,
    funcao: funcao,
    subfuncao: subfuncao,
    programa: programa,
    acao: acao,
    filtroListOrg: filtroListOrg,
    filtroListAcao: filtroListAcao,
    configOrganograma: configuracoesOrcamentarias.organograma
  ])
  
  criterioLiquidacoes = criterioBase
}else{
  if(recurso && recurso.size() > 0){ 
    criterioLiquidacoes = criterioLiquidacoes.replaceAll("recurso.id","empenho.recursoVinculo.recurso.id")
  }
}

// Aplicar filtro de numerações
if(numerosLiq){
  criterioLiquidacoes += " and $numerosLiq";
}

// ==== AJUSTE DE PERÍODO PARA COMPATIBILIDADE COM API ====
// IMPORTANTE: A API Betha rejeita consultas onde exercicio.ano = X e liquidacao.data está em ano diferente
// Solução: Quando o período solicitado ultrapassa o exercício, limitar a busca ao último dia do exercício

def dataFimAjustada = dataFim
if(anoDataFim > exercicioEmp){
  dataFimAjustada = "${exercicioEmp}-12-31"
}

// Adicionar filtros de data e estado
criterioLiquidacoes += " and data >= $dataIni and data <= $dataFimAjustada and estadoCadastro.estado in ('PRONTO','EM_CONVERSAO')"

// ==== BUSCA E PROCESSAMENTO DE LIQUIDAÇÕES ====

mapa = [:]

camposLiquidacoes = "especificacao, entidade(id, nome), empenho(id, exercicio(ano), numero, natureza(id, numero), despesa(natureza(numero), id, numero, funcao(id, numero), subfuncao(id, numero), organograma(id, numero), programa(id, numero), acao(id, numero)), recursoVinculo(recurso(id, numero)), identificador, id, credor(id, nome), diaria(credor(id, nome)), precatorio(credor(id, nome)), divida(credor(id, nome)), marcadores), numeroCadastro(numero), id, data, valor, estadoCadastro(estado, pronto, prontoOuEmConversao)"
ordenacaoliquidacoes = "entidade.id asc, data asc, numeroCadastro.numero asc"

def buscaLiquidacoes = fonteLiquidacoesEmpenhos.busca(
  campos: camposLiquidacoes,
  criterio: criterioLiquidacoes,
  ordenacao: ordenacaoliquidacoes
)

percorrer(buscaLiquidacoes){ liquidacao ->
    
    existeMarcador = false
    
    marcadoresRegistro = liquidacao.empenho.marcadores?:"";
    // se não tiver marcador
    if(marcadoresRegistro == "" && marcador != null){
      continuar();
    }else{
      if(marcadoresRegistro != "" && marcador != null){
        for(item2 in marcador){
          if(marcadoresRegistro.expressao(~/$item2$/).encontrouPadrao() == true){
            existeMarcador = true; break;
          }
        }
      }
      // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâemtro)
      if(marcador != null && !existeMarcador){continuar()}
    }
    
    def credor = obterCredor(liquidacao)
    
    if(mapaRecursos[liquidacao.empenho.id]){
      map = mapaRecursos[liquidacao.empenho.id];
      numeroRec = utilitarios.formatarCampo(mascarasRecursos[map.exercicioAno], map.numeroRecurso);
    }else{
      numeroRec =  utilitarios.formatarCampo(mascaraRecurso, liquidacao.empenho.recursoVinculo.recurso.numero)
    }
    
    mapa[liquidacao.id] = [
      descricaoliquida : null,
      iddespesanumero: liquidacao.empenho.natureza.id,
      despesanumero: liquidacao.empenho.natureza.numero,
      docs: "",
      idEntidade: liquidacao.entidade.id,
      dataVencimentoLiquidacao: "",
      nomeEntidade: liquidacao.entidade.nome,
      idLiq: liquidacao.id,
      numeroLiq: liquidacao.numeroCadastro.numero,
      dataLiqSort: liquidacao.data,
      dataLiq: liquidacao.data.format('dd/MM/yyyy'),
      valorLiq: liquidacao.valor, 
      valorAnlLiq: 0,
      valorRetLiq: 0,
      valorSaldo: liquidacao.valor,
      numeroEmp: liquidacao.empenho.numero,
      numeroRec: numeroRec,
      numeroFuncao: liquidacao.empenho.despesa.funcao.numero,
      numeroSubfuncao: liquidacao.empenho.despesa.subfuncao.numero,
      numeroPrograma: liquidacao.empenho.despesa.programa.numero,
      numeroAcao: getAcaoFormatada(liquidacao.empenho.despesa.acao.numero),
      numeroDespesa: liquidacao.empenho.despesa.numero,
      numeroNaturezaDesp: utilitarios.formatarCampo(mascaraNaturezaDespesa,liquidacao.empenho.despesa.natureza.numero),
      idCredor: credor.id,
      nomeCredor: credor.nome,
      numeroOrgao: utilitarios.formatarCampo(mascaraOrganograma,liquidacao.empenho.despesa.organograma.numero),
      anoEmp: liquidacao.empenho.exercicio.ano,
      periodo: periodo,
      descricaoliquida: especificacaoLiquida.equals("S") ? "<b>Especificação: </b>" + liquidacao.especificacao : "",
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ]
  }

// ==== CÁLCULO DE SALDOS (PAGAMENTOS, RETENÇÕES E ANULAÇÕES) ====
// Processar em lotes de 200 liquidações para otimizar performance

def lotes = mapa.keySet().collate(200)
for(lote in lotes){
  // Subtrair pagamentos
  def pagamentos = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes.busca(
    criterio: "liquidacao.id in (${lote.join(',')}) and pagamento.data >= $dataIni and pagamento.data <= $dataFimAjustada",
    campos: "liquidacao(id), valor"
  )
  for(ipagl in pagamentos){
    mapa[ipagl.liquidacao.id]['valorSaldo'] -= ipagl.valor
  }
  
  // Adicionar anulações de pagamentos
  def anulacoesLiq = Dados.contabilidade.v1.anulacoes.vinculosPagamentosLiquidacoes.busca(
    criterio: "pagamentoLiquidacao.liquidacao.id in (${lote.join(',')}) and pagamentoLiquidacao.pagamento.data >= $dataIni and pagamentoLiquidacao.pagamento.data <= $dataFimAjustada",
    campos: "valor, pagamentoLiquidacao.liquidacao.id"
  )
  for(ianpagl in anulacoesLiq){
    mapa[ianpagl.pagamentoLiquidacao.liquidacao.id]['valorSaldo'] += ianpagl.valor
  }
  
  // Subtrair retenções
  def retencoes = Dados.contabilidade.v1.retencoes.liquidacoes.busca(
    criterio: "liquidacao.id in (${lote.join(',')}) and liquidacao.data >= $dataIni and liquidacao.data <= $dataFimAjustada",
    campos: "retencaoVinculo.valor, liquidacao.id"
  )
  for(iliret in retencoes){
    mapa[iliret.liquidacao.id]['valorSaldo'] -= iliret.retencaoVinculo.valor
    mapa[iliret.liquidacao.id]['valorRetLiq'] += iliret.retencaoVinculo.valor
  }
  
  // Subtrair anulações de liquidações
  def anulacoesLiqEmp = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos.busca(
    criterio: "liquidacao.id in (${lote.join(',')}) and anulacao.data >= $dataIni and anulacao.data <= $dataFimAjustada",
    campos: "anulacao.valor, liquidacao.id"
  )
  for(ilian in anulacoesLiqEmp){
    mapa[ilian.liquidacao.id]['valorSaldo'] -= ilian.anulacao.valor
    mapa[ilian.liquidacao.id]['valorAnlLiq'] += ilian.anulacao.valor
  }
  
  // Adicionar anulações de retenções (devolve ao saldo e deduz da coluna Descontos)
  // Considera somente anulações dentro do período informado
  def anulacoesRet = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes.busca(
    criterio: "anulacao.liquidacao.id in (${lote.join(',')}) and anulacao.data >= $dataIni and anulacao.data <= $dataFimAjustada",
    campos: "retencaoVinculo.valor, anulacao.liquidacao.id"
  )
  for(ilianret in anulacoesRet){
    def idLiqAnl = ilianret.anulacao.liquidacao.id
    mapa[idLiqAnl]['valorSaldo'] += ilianret.retencaoVinculo.valor
    mapa[idLiqAnl]['valorRetLiq'] -= ilianret.retencaoVinculo.valor
  }
  
  // Buscar comprovantes
  def comprovantes = Dados.contabilidade.v1.comprovantesLiquidacoes.busca(
    campos: "liquidacao.id, comprovanteVinculo(comprovante(numero,data,valor))", 
    criterio: "liquidacao.id in (${lote.join(',')})"
  )
  for(item in comprovantes){
    docs = ""
    if(mapa[item.liquidacao.id]['docs'] != ""){
      docs += "<br>"
    }
    docs += " Comprovante: Nota fiscal eletrônica: $item.comprovanteVinculo.comprovante.numero "
    dataComprovante = Datas.formatar(item.comprovanteVinculo.comprovante.data,"dd/MM/yyyy")
    docs += " Data: $dataComprovante "
    docs += "  				Valor Comprovante: $item.comprovanteVinculo.comprovante.valor "  
    
    mapa[item.liquidacao.id]['docs'] += docs
  }
  
  // Buscar vencimentos
  def vencimentos = Dados.contabilidade.v1.vencimentos.busca(
    criterio: "liquidacao.id in (${lote.join(',')})",
    campos: "vencimento.data, liquidacao.id"
  )
  for(ivenc in vencimentos){
    mapa[ivenc.liquidacao.id]['dataVencimentoLiquidacao'] = Datas.formatar(ivenc.vencimento.data,'dd/MM/yyyy')
  }
}

// ==== FILTRO FINAL E ORDENAÇÃO ====

// Filtrar apenas liquidações com saldo a pagar (se solicitado)
if(pListasApenasPagos.equals("S")){
  mapa = mapa.findAll{ it.value.valorSaldo != 0 }
}

// Critério de ordenação: Entidade > (Data ou Número conforme parâmetro)
def criterioOrdenacao = { o1, o2 ->  
  return o1.idEntidade <=> o2.idEntidade ?: 
    (ordenar == 'dataLiq' ? o1.dataLiqSort <=> o2.dataLiqSort : o1.numeroLiq <=> o2.numeroLiq)
}

// ==== GERAÇÃO DA FONTE DE DADOS FINAL ====

sorted = mapa.values().sort(criterioOrdenacao)
imprimir sorted

for(dado in sorted){
  fonte.inserirLinha(dado)
}

retornar fonte
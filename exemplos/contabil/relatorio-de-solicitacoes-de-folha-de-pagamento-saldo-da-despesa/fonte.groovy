utilitarios = Scripts.utilitarios_contabil_cloud.importar()
siaficIdentificacao = utilitarios.siaficIdentificacao()

// Criando esquema
esquema = [
  idEntidade              : Esquema.caracter,
  nomeEntidade            : Esquema.caracter,
  numeroEmpenho           : Esquema.caracter,
  anoEmpenho              : Esquema.caracter,
  tipoEmpenho             : Esquema.caracter,
  especificacao           : Esquema.caracter,
  data                    : Esquema.data,
  numContaCredor          : Esquema.caracter,
  digContaCredor          : Esquema.caracter,
  ContaCredor             : Esquema.caracter,
  numFuncao               : Esquema.caracter,
  numSubfuncao            : Esquema.caracter,
  numPrograma             : Esquema.caracter,
  numFuncional            : Esquema.caracter,
  numRecurso              : Esquema.caracter,
  numAcao                 : Esquema.caracter,
  numDespesa              : Esquema.inteiro,
  numOrganograma          : Esquema.caracter,
  numNaturezaDesp         : Esquema.caracter,
  numNaturezaEmp          : Esquema.caracter,
  idCredor                : Esquema.caracter,
  idEmpenho               : Esquema.caracter,
  nomeCredor              : Esquema.caracter,
  valorEmpenhado          : Esquema.numero,
  valorTotalRetencao      : Esquema.numero,
  saldoAtualDesp          : Esquema.numero,
  identificador           : Esquema.caracter,
  listaRetencoes          : Esquema.objeto([
                              descricaoRetencao : Esquema.caracter,
                              valorRetencao     : Esquema.numero
                            ]),
  listaAssinaturas        : Esquema.lista(
                              Esquema.objeto([
                                nome        : Esquema.caracter,
                                cpf         : Esquema.caracter,
                                funcao      : Esquema.caracter,
                                complemento : Esquema.caracter
                              ])
                            ),
  siaficIdentificacao     : Esquema.caracter
]

// Criando fonte dinâmica
fonte = Dados.dinamico.v2.novo(esquema)

// Acessando os dados dos parâmetros
entidade              = parametros.entidade?.selecionado?.valor ?: nulo
dataIni               = parametros.dataIni?.valor ?: nulo
dataIni               = dataIni.format("yyyy-MM-dd")
dataFim               = parametros.dataFim?.valor ?: nulo
exercicio             = Datas.ano(dataFim)
dataFim               = dataFim.format("yyyy-MM-dd")
recurso               = parametros.recurso?.selecionados?.valor ?: nulo
numeroDespesa         = parametros.numeroDespesa?.valor ?: nulo
organograma           = parametros.organograma?.selecionados.valor ?: nulo
identificador         = parametros.identificador?.selecionados?.valor ?: nulo
ordena                = parametros.ordena?.selecionado?.valor ?: nulo
codigoAssinatura      = parametros.assinatura?.valor ?: nulo
p_nivelOrganograma    = (parametros.p_nivelOrganograma.valor ?: nulo != nulo) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : nulo
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor ?: []
p_exibirPorRecurso    = parametros.p_exibirPorRecurso?.selecionado?.valor ?: nulo
exercicio             = dataIni.esquerda(4)

// VALIDAÇÕES DE ORGANOGRAMA
if (p_conteudo_organograma.size() > 0 && p_nivelOrganograma == nulo) {
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if (organograma != nulo && p_conteudo_organograma.size() > 0) {
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}

def filtroListOrg = []
def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(
  campos   : "configOrganograma(id)",
  criterio : "exercicio.ano = $exercicio",
  primeiro : verdadeiro
)?.configOrganograma?.id ?: nulo

def niveisOrganogramas = []
if (p_conteudo_organograma.size() > 0) {
  if (idConfigOrganograma == nulo) {
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de organograma válida!")
  }
  niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas.busca(
    campos   : "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigOrganograma"
  ).collect { it }.sort { it.nivel }

  for (it in p_conteudo_organograma) {
    if ("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == verdadeiro) {
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível organograma' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }

  def qtdAnt      = (niveisOrganogramas.findAll { it.nivel < p_nivelOrganograma }.size() > 0) ? niveisOrganogramas.findAll { it.nivel < p_nivelOrganograma }.digitos.sum() : 0
  def nvOrganograma = niveisOrganogramas.find { it.nivel == p_nivelOrganograma }
  for (it in p_conteudo_organograma) {
    def aux = nvOrganograma.digitos - "$it".tamanho()
    if (aux < 0) {
      suspender("\n[ERRO] O conteúdo do nível do organograma informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvOrganograma.nivel}-${nvOrganograma.descricao}' aceita no máximo ${nvOrganograma.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroListOrg.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}

// Formatação de ações
fonteAcoes = Dados.contabilidade.v1.acoes
mapFormatacaoAcoes = fonteAcoes.busca(
  criterio : "ppa.quadrienio.inicio <= $exercicio and ppa.quadrienio.fim >= $exercicio",
  campos   : "numero, numeroFormatado"
).collectEntries { [it.numero, it.numeroFormatado] }

def getAcaoFormatada(numeroAcao) {
  retornar mapFormatacaoAcoes[numeroAcao]
}

// Assinaturas
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)

// Integrações descartadas
listaDescartes = []
filtroIntegracoesDados = "tipo in ('FOLHA_REMESSA_PROVENTOS_E_DESCONTOS','FOLHA_REMESSA_ENCARGOS') and exercicio.ano = $exercicio and status = 'DESCARTADO'"
if (entidade) {
  filtroIntegracoesDados += " and entidade.id = $entidade"
}
Dados.contabilidade.v1.integracoesDados.busca(
  criterio : filtroIntegracoesDados,
  campos   : "idIntegracao"
).each { item ->
  listaDescartes << item.idIntegracao
}

// Configurações orçamentárias e máscaras
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio)
idNaturezaDespesa          = configuracoesOrcamentarias.find { item -> item.configuracao == "NATUREZA_DESPESA" }
idOrganograma              = configuracoesOrcamentarias.find { item -> item.configuracao == "ORGANOGRAMA" }
idRecurso                  = configuracoesOrcamentarias.find { item -> item.configuracao == "RECURSO" }

mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa)
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma)
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso)

idOrganograma = idOrganograma.id
if (organograma) {
  organograma = organograma.sort { it }
}
p_organograma_aux = ""

// Consulta principal de empenhos de folha
fonteMovimentoEmpenho = Dados.contabilidade.v1.integracoesDadosEmpenhos

camposFonte  = "id, idIntegracao, idLote, entidade(id, nome), empenho(id, valor, data, tipo, identificador, especificacao), empenho.numeroCadastro.numero, "
camposFonte += "empenho.recursoVinculoDetalhamento.recurso(numero, descricao), empenho.recursoVinculo.recurso(numero, descricao), empenho.despesa.numero, empenho.exercicio.ano, empenho.credor(id, nome), "
camposFonte += "empenho.valor, empenho.credor.tipo, empenho.contaBancariaCredor.conta(numero, digito), empenho.despesa.organograma(numero, descricao), "
camposFonte += "empenho.contaBancariaCredor.credor.nome, empenho.despesa.programa.numero, empenho.despesa.acao.numero, empenho.estadoCadastro.pronto, "
camposFonte += "empenho.despesa.funcao.numero, empenho.despesa.subfuncao.numero, empenho.despesa.natureza.numero, empenho.natureza.numero, empenho.despesa.id"

criterioFonte = "tipoIntegracao in ('FOLHA_REMESSA_PROVENTOS_E_DESCONTOS','FOLHA_REMESSA_ENCARGOS') and empenho.data >= $dataIni and empenho.data <= $dataFim"

if (entidade) {
  criterioFonte += " and entidade.id = $entidade"
}

if (numeroDespesa) {
  numeroDespesa  = ("" + numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("")
  criterioFonte += " and empenho.despesa.numero in ($numeroDespesa)"
}

if (recurso) {
  recurso        = ("" + recurso).expressao(~/[\[\]]/).substituirPor("")
  criterioFonte += " and empenho.recursoVinculo.recurso.id in ($recurso)"
}

if (identificador) {
  identificador  = ("" + identificador).expressao(~/[\[\]]/).substituirPor("'").expressao(~/,/).substituirPor("','").replaceAll(" ", "")
  criterioFonte += " and idIntegracao in ($identificador)"
}

// Filtro de organograma por seleção direta
if (organograma) {
  criterioFonte += " and ("
  percorrer(organograma) {
    if (p_organograma_aux != "") { p_organograma_aux += "," }
    p_organograma_aux += "'$item'"
  }

  camposConfigOrganograma  = "configuracao.id, nivel, numero, descricao, numeroFormatado, numeroFormatadoReduzido"
  criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"

  percorrer(Dados.contabilidade.v1.organogramas.busca(campos: camposConfigOrganograma, criterio: criterioConfigOrganograma, ordenacao: "numero asc")) { configOrganograma ->
    percorrer(organograma) {
      if (configOrganograma.numero == item) {
        numOrganograma = configOrganograma.numeroFormatadoReduzido
        o = Caracteres.substituir(numOrganograma, ".", "")
        if (indice == 0) {
          criterioFonte += "empenho.despesa.organograma.numero like '$o%'"
        } else {
          criterioFonte += " or empenho.despesa.organograma.numero like '$o%'"
        }
        parar()
      }
    }
  }
  criterioFonte += ")"
}

// Filtro de organograma por nível/conteúdo
if (p_conteudo_organograma.size() > 0) {
  criterioFonte += " and (${filtroListOrg.collect { "empenho.despesa.organograma.${it}" }.join(' or ')})"
}

// Ordenação
switch (ordena) {
  case "EMPENHO": ordenacaoFonte = "entidade.id asc, empenho.numero asc"; break
  case "DESPESA": ordenacaoFonte = "entidade.id asc, empenho.despesa.numero asc"; break
}

// Coleta de empenhos de folha (sem numeroCadastro)
mapa              = [:]
lIdsDespesas      = []
lIdsDespesasCompleto = []

percorrer(fonteMovimentoEmpenho.busca(campos: camposFonte, criterio: criterioFonte, ordenacao: ordenacaoFonte)) { empAux ->
  numeroEmpenho = empAux.empenho.numeroCadastro.numero
  if (numeroEmpenho) { continuar() } // se já é empenho próprio, não processa

  lIdsDespesas       << empAux.empenho.despesa.id
  lIdsDespesasCompleto << empAux
}

// Cálculo do saldo atual de dotação por despesa/recurso
mapaDesp           = [:]
nSaldoAtualDotacao = 0
sCamposMovDesp     = "id, exercicio(ano), valorOrcado, valorCreditoAlteracaoOrcamentaria, valorOrigemAlteracaoOrcamentaria, valorBloqueado, valorDesbloqueado, valorEmpenhadoBruto, valorEmpenhadoAnulado, despesa.numero, despesa.id, recursoDespesa(numero), recursoEmpenho(numero), naturezaDespesa(numero), naturezaDespesaEmpenho(numero), despesa.natureza.numero"

lIdsDespesas.unique().collate(400).each { loteIds ->
  filtroMovimentacaoContabilDespesa = "exercicio.ano = $exercicio and dataMovimentacao <= $dataFim and despesa.id in (${loteIds.join(',')})"
  Dados.contabilidade.v1.movimentacaoContabilDespesa.busca(
    criterio  : filtroMovimentacaoContabilDespesa,
    campos    : sCamposMovDesp,
    ordenacao : "despesa.id, dataMovimentacao asc"
  ).each { itMovDesp ->

    nValorOrcado                      = itMovDesp?.valorOrcado ?: 0
    nValorCreditoAlteracaoOrcamentaria = itMovDesp?.valorCreditoAlteracaoOrcamentaria ?: 0
    nValorOrigemAlteracaoOrcamentaria  = itMovDesp?.valorOrigemAlteracaoOrcamentaria ?: 0
    nValorBloqueado                   = itMovDesp?.valorBloqueado ?: 0
    nValorDesbloqueado                = itMovDesp?.valorDesbloqueado ?: 0
    nValorEmpenhadoBruto              = itMovDesp?.valorEmpenhadoBruto ?: 0
    nValorEmpenhadoAnulado            = itMovDesp?.valorEmpenhadoAnulado ?: 0

    def temValor = nValorOrcado || nValorCreditoAlteracaoOrcamentaria || nValorOrigemAlteracaoOrcamentaria || nValorBloqueado || nValorDesbloqueado || nValorEmpenhadoBruto || nValorEmpenhadoAnulado
    if (itMovDesp.naturezaDespesa.numero.toString() == itMovDesp.despesa.natureza.numero.toString() && temValor) {

      grupoDesp = [
        idDespesa : itMovDesp.despesa.id,
        recurso   : itMovDesp.recursoDespesa.numero
      ]

      def deltaSaldo = nValorOrcado + nValorCreditoAlteracaoOrcamentaria - nValorOrigemAlteracaoOrcamentaria - nValorBloqueado + nValorDesbloqueado - nValorEmpenhadoBruto + nValorEmpenhadoAnulado

      if (mapaDesp[grupoDesp]) {
        mapaDesp[grupoDesp] << [saldoAtualDotacao: mapaDesp[grupoDesp].saldoAtualDotacao + deltaSaldo]
      } else {
        mapaDesp[grupoDesp] = [saldoAtualDotacao: deltaSaldo]
      }
      nSaldoAtualDotacao += deltaSaldo
    }
  }
}

// Consolidação dos empenhos no mapa principal
lIdsDespesasCompleto.unique().each { emp ->

  if (p_exibirPorRecurso == "DA_DESPESA") {
    sNumRecurso      = utilitarios.formatarCampo(mascaraRecurso, emp.empenho.recursoVinculo.recurso.numero) + " - " + emp.empenho.recursoVinculo.recurso.descricao
    sNumRecursoAgrupa = emp.empenho?.recursoVinculo?.recurso?.numero ?: ""
  } else {
    def temDetalhamento = emp?.empenho?.recursoVinculoDetalhamento?.recurso?.numero
    sNumRecurso      = temDetalhamento ?
                         (utilitarios.formatarCampo(mascaraRecurso, emp.empenho.recursoVinculoDetalhamento.recurso.numero) + " - " + emp.empenho.recursoVinculoDetalhamento.recurso.descricao) :
                         (utilitarios.formatarCampo(mascaraRecurso, emp.empenho.recursoVinculo.recurso.numero) + " - " + emp.empenho.recursoVinculo.recurso.descricao)
    sNumRecursoAgrupa = emp.empenho?.recursoVinculoDetalhamento?.recurso?.numero ?: emp.empenho?.recursoVinculo?.recurso?.numero ?: ""
  }

  idEntidade     = emp.entidade.id
  idEmpenho      = emp.empenho.id
  nomeEntidade   = emp.entidade.nome
  anoEmpenho     = emp.empenho.exercicio.ano
  tipoEmpenho    = emp.empenho.tipo
  especificacao  = emp.empenho.especificacao
  data           = emp.empenho.data
  numContaCredor = emp.empenho.contaBancariaCredor.conta.numero
  digContaCredor = emp.empenho.contaBancariaCredor.conta.digito
  numFuncao      = emp.empenho.despesa.funcao.numero
  numSubfuncao   = emp.empenho.despesa.subfuncao.numero
  numPrograma    = emp.empenho.despesa.programa.numero
  numFuncional   = numFuncao + "." + numSubfuncao + "." + numPrograma
  numRecurso     = sNumRecurso
  numAcao        = getAcaoFormatada(emp.empenho.despesa.acao.numero)
  numDespesa     = emp.empenho.despesa.numero
  numOrganograma = utilitarios.formatarCampo(mascaraOrganograma, emp.empenho.despesa.organograma.numero) + " - " + emp.empenho.despesa.organograma.descricao
  numNaturezaDesp = utilitarios.formatarCampo(mascaraNaturezaDespesa, emp.empenho.despesa.natureza.numero)
  numNaturezaEmp  = utilitarios.formatarCampo(mascaraNaturezaDespesa, emp.empenho.natureza.numero)
  idCredor        = emp.empenho.credor.id
  nomeCredor      = emp.empenho.credor.nome
  valorEmpenhado  = emp.empenho.valor
  identificadorEmp = emp.idIntegracao

  grupoDesp = [
    idDespesa : emp.empenho.despesa.id,
    recurso   : sNumRecursoAgrupa
  ]

  grupo = [
    idEntidade    : idEntidade,
    numeroEmpenho : numeroEmpenho,
    idEmpenho     : idEmpenho,
    anoEmpenho    : anoEmpenho,
    recEmpenho    : sNumRecursoAgrupa
  ]

  if (mapa[grupo]) {
    mapa[grupo] << [valorEmpenhado: mapa[grupo].valorEmpenhado + valorEmpenhado]
  } else {
    mapa[grupo] = [
      idEntidade         : idEntidade,
      nomeEntidade       : nomeEntidade,
      numeroEmpenho      : numeroEmpenho,
      anoEmpenho         : anoEmpenho,
      tipoEmpenho        : tipoEmpenho,
      especificacao      : especificacao,
      data               : data,
      numContaCredor     : numContaCredor,
      digContaCredor     : digContaCredor,
      numFuncao          : numFuncao,
      numSubfuncao       : numSubfuncao,
      numPrograma        : numPrograma,
      numFuncional       : numFuncional,
      numRecurso         : numRecurso,
      numAcao            : numAcao,
      numDespesa         : numDespesa,
      numOrganograma     : numOrganograma,
      numNaturezaDesp    : numNaturezaDesp,
      numNaturezaEmp     : numNaturezaEmp,
      idCredor           : idCredor,
      idEmpenho          : idEmpenho,
      nomeCredor         : nomeCredor,
      valorEmpenhado     : valorEmpenhado,
      identificador      : identificadorEmp,
      valorTotalRetencao : 0.0,
      saldoAtualDesp     : mapaDesp[grupoDesp]?.saldoAtualDotacao ?: 0
    ]
  }
}

// Remoção dos registros descartados e inserção na fonte dinâmica
if (listaDescartes) {
  newMap = mapa.findAll { it.value.identificador in listaDescartes == falso }
} else {
  newMap = mapa
}

newMap.each { k, v ->
  fonte.inserirLinha([
    idEntidade         : k.idEntidade,
    nomeEntidade       : v.nomeEntidade,
    numeroEmpenho      : k.numeroEmpenho,
    anoEmpenho         : k.anoEmpenho,
    tipoEmpenho        : v.tipoEmpenho,
    especificacao      : v.especificacao,
    data               : v.data,
    numContaCredor     : v.numContaCredor,
    digContaCredor     : v.digContaCredor,
    numFuncao          : v.numFuncao,
    numSubfuncao       : v.numSubfuncao,
    numPrograma        : v.numPrograma,
    numFuncional       : v.numFuncional,
    numRecurso         : v.numRecurso,
    numAcao            : v.numAcao,
    numDespesa         : v.numDespesa,
    numOrganograma     : v.numOrganograma,
    numNaturezaDesp    : v.numNaturezaDesp,
    numNaturezaEmp     : v.numNaturezaEmp,
    idCredor           : v.idCredor,
    idEmpenho          : k.idEmpenho,
    nomeCredor         : v.nomeCredor,
    valorEmpenhado     : v.valorEmpenhado,
    valorTotalRetencao : v.valorTotalRetencao,
    saldoAtualDesp     : v.saldoAtualDesp,
    identificador      : v.identificador,
    listaRetencoes     : v.listaRetencoes,
    listaAssinaturas   : listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
  ])
}

retornar fonte
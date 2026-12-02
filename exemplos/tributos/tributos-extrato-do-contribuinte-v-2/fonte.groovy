enumerador = importar "enumerador"
valores = importar "valores"
acrescimos = importar "acrescimos"

FONTE = Dados.tributos.v2

parametroContribuintes = parametros.contribuintes?.valor
parametroSituacao = parametros.situacao?.valor
parametroExercicio = parametros.exercicio?.valor
parametroNumeroBaixa = parametros.numeroBaixa?.valor
parametroEmExecucao = parametros.emExecucao?.valor
parametroAjuizada = parametros.ajuizada?.valor
parametroProtestada = parametros.protestada?.valor
parametroNotificacaoDivida = parametros.notificacaoDivida?.valor
parametroNotificacaoDebito = parametros.notificacaoDebito?.valor
parametroTipoImovel = parametros.tipoImovel?.valor
parametroTipoReferente = parametros.tipoReferente?.valor
parametroTipoParcela = parametros.tipoParcela?.valor

se (parametroContribuintes == nulo || Caracteres.vazio(parametroContribuintes)) {
  mensagem = "O código do contribuinte é obrigatório"
  Notificacao.nova(mensagem).para(usuario.id).enviar()
  suspender mensagem
}

ESQUEMA = [
  mensagemPendencias: Esquema.caracter,
  contribuinte: Esquema.objeto([
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
    nomeFantasia: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    endereco: Esquema.objeto([
      apartamento: Esquema.caracter,
      bloco: Esquema.caracter,
      complemento: Esquema.caracter,
      cep: Esquema.caracter,
      numero: Esquema.caracter,
      bairro: Esquema.objeto([ nome: Esquema.caracter ]),
      distrito: Esquema.objeto([ nome: Esquema.caracter ]),
      loteamento: Esquema.objeto([ nome: Esquema.caracter ]),
      logradouro: Esquema.objeto([
        nome: Esquema.caracter,
        tipoLogradouroDescricao: Esquema.caracter
      ]),
      municipio: Esquema.objeto([
        nome: Esquema.caracter,
        estado: Esquema.objeto([ uf: Esquema.caracter ])
      ])
    ])
  ]),
  lancamentos: Esquema.lista(Esquema.objeto([
    creditoTributario: Esquema.objeto([
      abreviatura: Esquema.caracter,
      descricao: Esquema.caracter
    ]),
    parcelamento: Esquema.caracter,
    tipoLancamento: enumerador.esquema,
    vencido: enumerador.esquema,
    referente: Esquema.caracter,
    ano: Esquema.inteiro,
    nroParcela: Esquema.inteiro,
    unica: enumerador.esquema,
    dtVencimento: Esquema.data,
    valorLancamento: Esquema.numero,
    valor: Esquema.numero,
    desconto: Esquema.numero,
    correcao: Esquema.numero,
    juros: Esquema.numero,
    multa: Esquema.numero,
    total: Esquema.numero,
    totalLancamento: Esquema.numero,
    situacao: Esquema.caracter,
    executadaProtestada: enumerador.esquema,
    status: enumerador.esquema,
    porDiferenca: enumerador.esquema,
    dtPagamento: Esquema.data,
    valorPago: Esquema.numero,
    valorPagoTributo: Esquema.numero,
    valorDiferenca: Esquema.numero,
    local: Esquema.caracter,
    referenteEndereco: Esquema.caracter,
    referenteInformacoes: Esquema.caracter
  ]))
]
ESQUEMA_FONTE = Dados.dinamico.v2.novo(ESQUEMA)

// Funções gerais, coisas usadas em mais de um lugar
// O.B.S: dentro do escopo das funções, não é possível acessar variáveis definidas com "def" no escopo acima
def buildFiltroExercicios(paramNomeCampo, paramExercicios) {
  if (!paramNomeCampo || !paramExercicios) {
    return nulo
  }
  def queryAnos = []
  def intervalosExercicio = paramExercicios.split(",")
  intervalosExercicio.each { intervalo ->
    periodos = intervalo.split("-")
    anoInicial = periodos[0]
    anoFinal = nulo
    se (periodos.length > 1) { anoFinal = periodos[1] }
    se (anoInicial && anoFinal) {
      queryAnos << "(${paramNomeCampo} >= ${anoInicial} and ${paramNomeCampo} <= ${anoFinal})"
    } senao {
      se (anoInicial) { queryAnos << "(${paramNomeCampo} = ${anoInicial})" }
    }
  }
  return "(${queryAnos.join(" or ")})"
}

def joinNullableCondicoes(paramCondicoes, paramOperador) {
  def resultadoCondicoes = paramCondicoes.findAll { nullableParamCondicoes -> nullableParamCondicoes }
  if (resultadoCondicoes.isEmpty()) {
    return nulo
  }
  if (resultadoCondicoes.size() == 1) {
    return resultadoCondicoes[0]
  }
  def resultadoJoin = resultadoCondicoes.join(" ${paramOperador} ")
  return "(${resultadoJoin})"
}

// Abstração geral dos diversos filtros do relatório
filtroDataBase = parametros.dataBase ? parametros.dataBase?.valor ? parametros.dataBase?.valor : Datas.hoje() : Datas.hoje()
filtroIdsImoveis = parametros.imoveis ? parametros.imoveis?.valor ? parametros.imoveis.valor.replace("'", "") : nulo : nulo
filtroIdsBairros = parametros.bairros ? parametros.bairros?.valor ? parametros.bairros.valor.replace("'", "") : nulo : nulo
filtroIdsLogradouros = parametros.logradouros ? parametros.logradouros?.valor ? parametros.logradouros.valor.replace("'", "") : nulo : nulo
filtroIdsLoteamentos = parametros.loteamentos ? parametros.loteamentos?.valor ? parametros.loteamentos.valor.replace("'", "") : nulo : nulo
filtroIdsEconomicos = parametros.economicos ? parametros.economicos?.valor ? parametros.economicos.valor.replace("'", "") : nulo : nulo
filtroIdsCreditosTributarios = parametros.creditosTributarios ? parametros.creditosTributarios?.valor ? parametros.creditosTributarios.valor.replace("'", "") : nulo : nulo
filtroIdsParcelamentos = parametros.parcelamentos ? parametros.parcelamentos?.valor ? parametros.parcelamentos.valor.replace("'", "") : nulo : nulo
filtroDtLancamentoDe = parametros.periodoLancamentoDe ? parametros.periodoLancamentoDe?.valor ? Datas.formatar(parametros.periodoLancamentoDe.valor, "yyyy-MM-dd") : nulo : nulo
filtroDtLancamentoAte = parametros.periodoLancamentoAte ? parametros.periodoLancamentoAte?.valor ? Datas.formatar(parametros.periodoLancamentoAte.valor, "yyyy-MM-dd") : nulo : nulo
filtroDtPagamentoDe = parametros.periodoPagamentoDe ? parametros.periodoPagamentoDe?.valor ? Datas.formatar(parametros.periodoPagamentoDe.valor, "yyyy-MM-dd") : nulo : nulo
filtroDtPagamentoAte = parametros.periodoPagamentoAte ? parametros.periodoPagamentoAte?.valor ? Datas.formatar(parametros.periodoPagamentoAte.valor, "yyyy-MM-dd") : nulo : nulo
filtroDtVencimentoDe = parametros.periodoVencimentoDe ? parametros.periodoVencimentoDe?.valor ? Datas.formatar(parametros.periodoVencimentoDe.valor, "yyyy-MM-dd") : nulo : nulo
filtroDtVencimentoAte = parametros.periodoVencimentoAte ? parametros.periodoVencimentoAte?.valor ? Datas.formatar(parametros.periodoVencimentoAte.valor, "yyyy-MM-dd") : nulo : nulo

listaTipoLancamento = parametros.tipoLancamento ? parametros.tipoLancamento?.valor ? parametros.tipoLancamento.valor.split(",").iterator().toList() : [] : []
listaIdContribuintes = parametroContribuintes.replace("'", "").split(",").iterator().toList()
listaFiltroSituacao = [
  (!parametroSituacao || (parametroSituacao?.posicao("ABERTO", 0) > -1)) ? "'ABERTO'" : nulo,
  (!parametroSituacao || (parametroSituacao?.posicao("PAGO", 0) > -1)) ? "'PAGA'" : nulo,
  (!parametroSituacao || (parametroSituacao?.posicao("CANCELADO", 0) > -1)) ? "'CANCELADA'" : nulo,
  (!parametroSituacao || (parametroSituacao?.posicao("PARCELADO", 0) > -1)) ? "'PARCELADA'" : nulo,
  (!parametroSituacao || (parametroSituacao?.posicao("SUSPENSO", 0) > -1)) ? "'SUSPENSA'" : nulo,
  (!parametroSituacao || (parametroSituacao?.posicao("PRESCRITO", 0) > -1)) ? "'PRESCRITA'" : nulo,
  (!parametroSituacao || (parametroSituacao?.posicao("ABAIXO_LIMITE", 0) > -1)) ? "'ABAIXO_LIMITE'" : nulo,
  (!parametroSituacao || (parametroSituacao?.posicao("ELIMINADO", 0) > -1)) ? "'ELIMINADA'" : nulo,
  (!parametroSituacao || (parametroSituacao?.posicao("ISENTO", 0) > -1)) ? "'ISENTA'" : nulo,
  (!parametroSituacao || (parametroSituacao?.posicao("REMIDO", 0) > -1)) ? "'REMIDA'" : nulo,
].findAll { nullableSituacao -> nullableSituacao }
listaFiltroAndamentoDivida = [
  (parametroEmExecucao == 1) ? "'PROCESSO_EXECUCAO'" : nulo,
  (parametroProtestada == 1) ? "'PROTESTO'" : nulo,
  (parametroAjuizada == 1) ? "'AJUIZADA'" : nulo,
  (parametroEmExecucao == 1 && parametroProtestada == 1) ? "'PROCESSO_EXECUCAO_PROTESTO'" : nulo,
  (parametroProtestada == 1 && parametroAjuizada == 1) ? "'AJUIZADA_PROTESTO'" : nulo,
].findAll { nullableAndamentoDivida -> nullableAndamentoDivida }

// Carrega alguns valores necessários
hasFiltroImoveis = (filtroIdsImoveis || parametroTipoImovel == "TERRITORIAL" || parametroTipoImovel == "PREDIAL") ? true : false
criterioImoveis = [
  "(responsavel.id in (${listaIdContribuintes.join(",")}))",
  filtroIdsImoveis ? "(id in (${filtroIdsImoveis}))" : nulo,
  (filtroIdsImoveis && parametroTipoReferente == "IMOVEL" && filtroIdsBairros) ? "(bairro.id in (${filtroIdsBairros}))" : nulo,
  (filtroIdsImoveis && parametroTipoReferente == "IMOVEL" && filtroIdsLogradouros) ? "(logradouro.id in (${filtroIdsLogradouros}))" : nulo,
  (filtroIdsImoveis && parametroTipoReferente == "IMOVEL" && filtroIdsLoteamentos) ? "(loteamento.id in (${filtroIdsLoteamentos}))" : nulo,
  parametroTipoImovel == "TERRITORIAL" ? "(unidade = 0)" : nulo,
  parametroTipoImovel == "PREDIAL" ? "(unidade > 0)" : nulo,
].findAll { nullableCriterioImovel -> nullableCriterioImovel }
listaIdImoveis = FONTE.imoveis.busca(criterio: criterioImoveis.join(" and ")).collect { imovel -> imovel.id }.unique()

hasFiltroEconomicos = filtroIdsEconomicos ? true : false
criterioEconomicos = [
  filtroIdsEconomicos ? "(id in (${filtroIdsEconomicos}))" : nulo,
  (filtroIdsEconomicos && parametroTipoReferente == "ECONOMICO" && filtroIdsBairros) ? "(bairro.id in (${filtroIdsBairros}))" : nulo,
  (filtroIdsEconomicos && parametroTipoReferente == "ECONOMICO" && filtroIdsLogradouros) ? "(logradouro.id in (${filtroIdsLogradouros}))" : nulo,
  (filtroIdsEconomicos && parametroTipoReferente == "ECONOMICO" && filtroIdsLoteamentos) ? "(loteamento.id in (${filtroIdsLoteamentos}))" : nulo,
].findAll { nullableCriterioEconomico -> nullableCriterioEconomico }
listaIdEconomicos = !criterioEconomicos.isEmpty()
? FONTE.economicos.busca(criterio: criterioEconomicos.join(" and ")).collect { economico -> economico.id }.unique()
: []

se ((parametroTipoReferente == "CONTRIBUINTE") && (filtroIdsBairros || filtroIdsLogradouros || filtroIdsLoteamentos)) {
  def criterioContribuintes = [
    "(idContribuinte in (${listaIdContribuintes.join(",")}))",
    "(principal = 'SIM')",
    filtroIdsBairros ? "(bairro.id in (${filtroIdsBairros}))" : nulo,
    filtroIdsLogradouros ? "(logradouro.id in (${filtroIdsLogradouros}))" : nulo,
    filtroIdsLoteamentos ? "(loteamento.id in (${filtroIdsLoteamentos}))" : nulo,
  ].findAll { nullableCriterioContribuinte -> nullableCriterioContribuinte }
  listaContribuintesEndereco = FONTE.contribuintes.enderecos.busca(criterio: criterioContribuintes.join(" and ")).collect { endereco -> endereco.idContribuinte }.unique()
  percorrer (listaContribuintesEndereco) { idContribuinteEndereco -> listaIdContribuintes << idContribuinteEndereco }
}

def listaIdDebitoNumeroBaixa = []
def listaIdDividaNumeroBaixa = []
def listaIdParcelamentoNumeroBaixa = []
se (parametroNumeroBaixa > 0) {
  def dadosNumeroBaixa = FONTE.numerosBaixa.busca(criterio: "id = ${parametroNumeroBaixa}", primeiro: true)
  se (dadosNumeroBaixa.guiaEmitida?.idDebito > 0) { listaIdDebitoNumeroBaixa << dadosNumeroBaixa.guiaEmitida.idDebito }
  se (dadosNumeroBaixa.debito?.id > 0)  { listaIdDebitoNumeroBaixa << dadosNumeroBaixa.debito.id }
  se (dadosNumeroBaixa.guiaEmitida?.idDivida > 0) { listaIdDividaNumeroBaixa << dadosNumeroBaixa.guiaEmitida.idDivida }
  se (dadosNumeroBaixa.guiaEmitida?.idParcela > 0) { listaIdParcelamentoNumeroBaixa << dadosNumeroBaixa.guiaEmitida.idParcela }
  se (dadosNumeroBaixa.guiaUnificada?.id > 0) {
    def dadosComposicaoGuiaUnificada = FONTE.guiaUnificada.composicao.busca(parametros: ["idGuiaUnificada": dadosNumeroBaixa.guiaUnificada.id])
    percorrer (dadosComposicaoGuiaUnificada) { itemComposicao ->
      se (itemComposicao.debito?.id > 0) { listaIdDebitoNumeroBaixa << itemComposicao.debito.id }
      se (itemComposicao.divida?.id > 0) { listaIdDividaNumeroBaixa << itemComposicao.divida.id }
      se (itemComposicao.parcelamentoParcela?.id > 0) { listaIdParcelamentoNumeroBaixa << itemComposicao.parcelamentoParcela.id }
    }
  }
  se (listaIdDebitoNumeroBaixa.isEmpty() && listaIdDividaNumeroBaixa.isEmpty() && listaIdParcelamentoNumeroBaixa.isEmpty()) {
    dadosGuiasEmitidas = FONTE.guiasEmitidas.busca(criterio: "numeroBaixa = ${parametroNumeroBaixa}", primeiro: true)
    se (dadosGuiasEmitidas?.idDebito > 0) { listaIdDebitoNumeroBaixa << dadosGuiasEmitidas.idDebito }
    se (dadosGuiasEmitidas?.idDivida > 0) { listaIdDividaNumeroBaixa << dadosGuiasEmitidas.idDivida }
    se (dadosGuiasEmitidas?.idParcela > 0) { listaIdParcelamentoNumeroBaixa << dadosGuiasEmitidas.idParcela }
  }
  se (listaIdDebitoNumeroBaixa.isEmpty() && listaIdDividaNumeroBaixa.isEmpty() && listaIdParcelamentoNumeroBaixa.isEmpty()) {
    dadosGuiaUnificada = FONTE.guiasUnificadas.busca(criterio: "nroBaixa = ${parametroNumeroBaixa}", primeiro: true)
    se (dadosGuiaUnificada?.id > 0) {
      def dadosComposicaoGuiaUnificada = Dados.tributos.v2.guiaUnificada.composicao.busca(parametros: ["idGuiaUnificada": dadosGuiaUnificada.id])
      percorrer (dadosComposicaoGuiaUnificada) { itemComposicao -> 
        se (itemComposicao.debito?.id > 0) { listaIdDebitoNumeroBaixa << itemComposicao.debito.id }
        se (itemComposicao.divida?.id > 0) { listaIdDividaNumeroBaixa << itemComposicao.divida.id }
        se (itemComposicao.parcelamentoParcela?.id > 0) { listaIdParcelamentoNumeroBaixa << itemComposicao.parcelamentoParcela.id }
      }
    }
  }
  listaIdDebitoNumeroBaixa = listaIdDebitoNumeroBaixa.unique()
  listaIdDividaNumeroBaixa = listaIdDividaNumeroBaixa.unique()
  listaIdParcelamentoNumeroBaixa = listaIdParcelamentoNumeroBaixa.unique()
}

// Regras dinâmicas, de acordo com os parâmetros selecionados
contribuinteTemReferentes = !listaIdImoveis.isEmpty() || !listaIdEconomicos.isEmpty() || !hasFiltroEconomicos

buscaTipoLancamentoDebitos = listaTipoLancamento.isEmpty() || listaTipoLancamento.contains("DEBITOS")
buscaTipoLancamentoDividas = listaTipoLancamento.isEmpty() || listaTipoLancamento.contains("DIVIDAS")
buscaTipoLancamentoParcelamentos = listaTipoLancamento.isEmpty() || listaTipoLancamento.contains("PARCELAMENTOS")
buscaComNumeroBaixaDebitos = !(parametroNumeroBaixa > 0) || !listaIdDebitoNumeroBaixa.isEmpty()
buscaComNumeroBaixaDividas = !(parametroNumeroBaixa > 0) || !listaIdDividaNumeroBaixa.isEmpty()
buscaComNumeroBaixaParcelamentos = !(parametroNumeroBaixa > 0) || !listaIdParcelamentoNumeroBaixa.isEmpty()
buscaDebitos = buscaTipoLancamentoDebitos && contribuinteTemReferentes && buscaComNumeroBaixaDebitos
buscaDividas = buscaTipoLancamentoDividas && contribuinteTemReferentes && buscaComNumeroBaixaDividas
buscaParcelamentos = buscaTipoLancamentoParcelamentos && contribuinteTemReferentes && buscaComNumeroBaixaParcelamentos

configAcrescimos = FONTE.configuracoes.acrescimos.busca(primeiro: true)
// Os dois ternários são propositais, pois configAcrescimos?.executarFormulaAcrescimos?.valor dá erro quando configAcrescimos é igual a {} 
calculaNaoVencida = configAcrescimos ? configAcrescimos.executarFormulaAcrescimos ? configAcrescimos.executarFormulaAcrescimos.valor == "SIM" : false : false

// Daqui pra baixo busca os registros do relatório
def listaLancamentos = []
listagemContribuintes = FONTE.contribuintes.busca(criterio: "(id in (${listaIdContribuintes.join(",")}))")
percorrer (listagemContribuintes) { contribuinte ->
  def listaReceitasDebitos = []
  def listaReceitasDividas = []
  def listaParcelamentosParcelas = []
  // Filtra os registros
  se (buscaDebitos) {
    criterioDebito = joinNullableCondicoes([
      "(contribuinte.id in (${contribuinte.id}))",
      buildFiltroExercicios("debito.ano", parametroExercicio),
      !listaFiltroSituacao.isEmpty() ? "(debito.situacao in (${listaFiltroSituacao.join(",")}))" : nulo,
      listaFiltroSituacao.isEmpty() ? "(debito.situacao not in ('INSCRITA_ENGLOBADA','INSCRITA'))" : nulo,
      filtroIdsCreditosTributarios ? "(debito.idCredito in (${filtroIdsCreditosTributarios}))" : nulo,
      parametroTipoParcela == "1" ? "(debito.unica = 'SIM')" : nulo,
      parametroTipoParcela == "2" ? "(debito.unica = 'NAO')" : nulo,
      filtroDtLancamentoDe ? "(dtLancamento >= '${filtroDtLancamentoDe}')" : nulo,
      filtroDtLancamentoAte ? "(dtLancamento <= '${filtroDtLancamentoAte}')" : nulo,
      filtroDtVencimentoDe ? "(debito.dtVencimento >= '${filtroDtVencimentoDe}')" : nulo,
      filtroDtVencimentoAte ? "(debito.dtVencimento <= '${filtroDtVencimentoAte}')" : nulo,
      filtroDtPagamentoDe ? "(debito.dtQuitacao >= '${filtroDtPagamentoDe}')" : nulo,
      filtroDtPagamentoAte ? "(debito.dtQuitacao <= '${filtroDtPagamentoAte}')" : nulo,
      !listaIdDebitoNumeroBaixa.isEmpty() ? "(debito.id in (${listaIdDebitoNumeroBaixa.join(",")}))" : nulo,
      joinNullableCondicoes([
        (!listaIdEconomicos.isEmpty() && hasFiltroEconomicos) ? "(debito.idEconomico in (${listaIdEconomicos.join(",")}))" : nulo,
        (!listaIdImoveis.isEmpty() && hasFiltroImoveis) ? "(debito.idImovel in (${listaIdImoveis.join(",")}))" : nulo,
      ], "or"),
    ], "and")
    listaReceitasDebitos = FONTE.debitos.receitas.busca(criterio: criterioDebito).collect { receitaDebito -> receitaDebito }
    // Filtra os débitos com notificações em lote
    buscaNotificacaoDebito = parametroNotificacaoDebito == 1
    se (!listaReceitasDebitos.isEmpty() && buscaNotificacaoDebito) {
      listaFinalReceitasDebitos = []
      idDebitos = listaReceitasDebitos.collect { receitaDebito -> receitaDebito.debito.id }.unique().collate(100)
      percorrer(idDebitos) { loteDebitos ->
        filtroNotificacoesDebitos = ["(cancelada = 'NAO')", "(idGuia in (${loteDebitos.join(",")}))"].join(" and ")
        debitosNotificados = FONTE.notificacoes.debitos.busca(criterio: filtroNotificacoesDebitos).collect { debitoNotificado -> debitoNotificado.idGuia }
        receitasDebitosComNotificacao = listaReceitasDebitos.findAll { receitaDebito -> debitosNotificados.contains(receitaDebito.debito.id) }
        percorrer(receitasDebitosComNotificacao) { receitaDebitoComNotificacao -> listaFinalReceitasDebitos << receitaDebitoComNotificacao }
      }
      listaReceitasDebitos = listaFinalReceitasDebitos
    }
    listaReceitasDebitos.sort { a, b -> a.debito?.ano <=> b.debito?.ano ?: a.debito?.dtVencimento <=> b.debito?.dtVencimento ?: a.debito?.nroParcela <=> b.debito?.nroParcela }
  }
  se (buscaDividas) {
    criterioDivida = joinNullableCondicoes([
      "(contribuinte.id in (${contribuinte.id}))",
      buildFiltroExercicios("ano", parametroExercicio),
      // Dívidas pagas como parcelamento devem ser exibidas na listagem de parcelamentos
      !listaFiltroSituacao.isEmpty() ? "(divida.situacao in (${listaFiltroSituacao.join(",")}))" : nulo,
      !listaFiltroAndamentoDivida.isEmpty() ? "(divida.statusDivida in (${listaFiltroAndamentoDivida.join(",")}))" : nulo,
      filtroIdsCreditosTributarios ? "(divida.creditoTributario.id in (${filtroIdsCreditosTributarios}))" : nulo,
      filtroDtVencimentoDe ? "(divida.dataVencimento >= '${filtroDtVencimentoDe}')" : nulo,
      filtroDtVencimentoAte ? "(divida.dataVencimento <= '${filtroDtVencimentoAte}')" : nulo,
      filtroDtPagamentoDe ? "(divida.dataQuitacao >= '${filtroDtPagamentoDe}')" : nulo,
      filtroDtPagamentoAte ? "(divida.dataQuitacao <= '${filtroDtPagamentoAte}')" : nulo,
      !listaIdDividaNumeroBaixa.isEmpty() ? "(divida.id in (${listaIdDividaNumeroBaixa.join(",")}))" : nulo,
      joinNullableCondicoes([
        (!listaIdEconomicos.isEmpty() && hasFiltroEconomicos) ? "(divida.idEconomico in (${listaIdEconomicos.join(",")}))" : nulo,
        (!listaIdImoveis.isEmpty() && hasFiltroImoveis) ? "(divida.idImovel in (${listaIdImoveis.join(",")}))" : nulo,
      ], "or"),
    ], "and")
    listaReceitasDividas = FONTE.dividas.receitas.busca(criterio: criterioDivida).collect { receitaDivida -> receitaDivida }
    // Filtra as dívidas com notificações em lote
    buscaNotificacaoDivida = parametroNotificacaoDivida == 1
    se (!listaReceitasDividas.isEmpty() && buscaNotificacaoDivida) {
      listaFinalReceitasDividas = []
      idDividas = listaReceitasDividas.collect { receitaDivida -> receitaDivida.divida.id }.unique().collate(100)
      percorrer(idDividas) { loteDividas -> 
        filtroNotificacoesDividas = ["(cancelada = 'NAO')", "(idDivida in (${loteDividas.join(",")}))"].join(" and ")
        dividasNotificadas = FONTE.notificacoes.dividas.busca(criterio: filtroNotificacoesDividas).collect { dividaNotificada -> dividaNotificada.idDivida }
        receitasDividasComNotificacao = listaReceitasDividas.findAll { receitaDivida -> dividasNotificadas.contains(receitaDivida.divida.id) }
        percorrer(receitasDividasComNotificacao) { receitaDividaComNotificao -> listaFinalReceitasDividas << receitaDividaComNotificao }
      }
      listaReceitasDividas = listaFinalReceitasDividas
    }
    listaReceitasDividas.sort { a, b -> a.divida?.ano <=> b.divida?.ano }
  }
  se (buscaParcelamentos) {
    criterioParcelamento = joinNullableCondicoes([
      "(parcelamento.contribuinte.id in (${contribuinte.id}))",
      !listaFiltroSituacao.isEmpty() ? "(situacao in (${listaFiltroSituacao.join(",")}))" : nulo,
      filtroIdsCreditosTributarios ? "(parcelamento.creditoTributario.id in (${filtroIdsCreditosTributarios}))" : nulo,
      filtroIdsParcelamentos ? "(parcelamento.id in (${filtroIdsParcelamentos}))" : nulo,
      filtroDtVencimentoDe ? "(dtVencimento >= '${filtroDtVencimentoDe}')" : nulo,
      filtroDtVencimentoAte ? "(dtVencimento <= '${filtroDtVencimentoAte}')" : nulo,
      filtroDtLancamentoDe ? "(parcelamento.dtParcelamento >= '${filtroDtLancamentoDe}')" : nulo,
      filtroDtLancamentoAte ? "(parcelamento.dtParcelamento <= '${filtroDtLancamentoAte}')" : nulo,
      filtroDtPagamentoDe ? "(dataPagamento >= '${filtroDtPagamentoDe}')" : nulo,
      filtroDtPagamentoAte ? "(dataPagamento <= '${filtroDtPagamentoAte}')" : nulo,
      !listaIdParcelamentoNumeroBaixa.isEmpty() ? "(id in (${listaIdParcelamentoNumeroBaixa.join(",")}))" : nulo,
      joinNullableCondicoes([
        buildFiltroExercicios("parcelamento.anoParcelamento", parametroExercicio),
        buildFiltroExercicios("parcelamento.anoLancamento", parametroExercicio),
      ], "or"),
      joinNullableCondicoes([
        (!listaIdEconomicos.isEmpty() && hasFiltroEconomicos) ? "(parcelamento.idEconomico in (${listaIdEconomicos.join(",")}))" : nulo,
        (!listaIdImoveis.isEmpty() && hasFiltroImoveis) ? "(parcelamento.idImovel in (${listaIdImoveis.join(",")}))" : nulo,
      ], "or"),
    ], "and")
    listaParcelamentosParcelas = FONTE.parcelamentos.parcelas.busca(criterio: criterioParcelamento).collect { parcelamentoParcela -> parcelamentoParcela }
    listaParcelamentosParcelas.sort { a, b -> a.parcelamento?.anoParcelamento <=> b.parcelamento?.anoParcelamento ?: a.parcelamento?.dtVencimento <=> b.parcelamento?.dtVencimento }
  }
  // Carrega referentes
  referentes = [
    IMOVEIS: [:],
    ECONOMICOS: [:],
    RECEITAS_DIVERSAS: [:],
    NOTA_FISCAL_AVULSA: [:]
  ]
  se (!listaReceitasDebitos.isEmpty() || !listaReceitasDividas.isEmpty()) {
    idsEconomicosReceitas = []
    .plus(listaReceitasDebitos.collect { receitaDebito -> receitaDebito.debito.idEconomico })
    .plus(listaReceitasDividas.collect { receitaDivida -> receitaDivida.divida.idEconomico })
    .unique()
    idsImoveisReceitas = []
    .plus(listaReceitasDebitos.collect { receitaDebito -> receitaDebito.debito.idImovel })
    .plus(listaReceitasDividas.collect { receitaDivida -> receitaDivida.divida.idImovel })
    .unique()
    idsReceitasDiversasReceitas = []
    .plus(listaReceitasDebitos.collect { receitaDebito -> receitaDebito.debito.idReceitaDiversa })
    .plus(listaReceitasDividas.collect { receitaDivida -> receitaDivida.divida.idReceitaDiversa })
    .unique()
    idsNotasAvulsasReceitas = []
    .plus(listaReceitasDebitos.collect { receitaDebito -> receitaDebito.debito.idNotaAvulsa })
    .plus(listaReceitasDividas.collect { receitaDivida -> receitaDivida.divida.idNotaAvulsa })
    .unique()
    idsImoveisReceitas.collate(30).each { loteIdImoveis ->
      referentesImoveis = FONTE.imoveis.busca(criterio: "id in (${loteIdImoveis.join(",")})")
      percorrer (referentesImoveis) { imovel ->
        referentes["IMOVEIS"]["${imovel.codigo}"] = [ endereco: imovel.enderecoFormatado, informacoes: imovel.inscricaoImobiliariaFormatada ]
      }
    }
    se (!idsEconomicosReceitas.isEmpty()) {
      atividades = FONTE.economicos.atividades.busca(criterio: "idEconomico in (${idsEconomicosReceitas.join(",")})").collect { atv -> atv }
      referentesEconomicos = FONTE.economicos.busca(criterio: "id in (${idsEconomicosReceitas.join(",")})")
      percorrer (referentesEconomicos) { economico ->
        informacoes = atividades
        .findAll { atividade -> atividade.idEconomico == economico.id }
        .collect { atividade -> atividade.descricaoPersonalizada ?: atividade.atividade.descricao }
        .unique()
        referentes["ECONOMICOS"]["${economico.codigo}"] = [ endereco: economico.enderecoFormatado, informacoes: informacoes.join(",") ]
      }
    }
    idsReceitasDiversasReceitas.collate(30).each { loteIdsReceitasDiversas ->
      referentesReceitasDiversas = FONTE.receitasDiversas.busca(criterio: "id in (${loteIdsReceitasDiversas.join(",")})")
      percorrer (referentesReceitasDiversas) { receitaDiversa ->
        referentes["RECEITAS_DIVERSAS"]["${receitaDiversa.codigo}"] = [ endereco: receitaDiversa.tipoServico?.descricao, informacoes: receitaDiversa?.comentarioServico ]
      }
    }
    se (!idsNotasAvulsasReceitas.isEmpty()) {
      referentesNotasAvulsas = FONTE.notasAvulsas.busca(criterio: "id in (${idsNotasAvulsasReceitas.join(",")})")
      percorrer (referentesNotasAvulsas) { notaAvulsa ->
        referentes["NOTA_FISCAL_AVULSA"]["${notaAvulsa.numeroNota}/${notaAvulsa.serie}"] = [ endereco: "${notaAvulsa.tomador.nome} / R\$ ${notaAvulsa.valorTotalServicos}", informacoes: "" ]
      }
    }
  }
  // Carrega lista de pagamentos
  criterioComumPagamento = [
    "(idPessoas in (${contribuinte.id}))",
    filtroDtPagamentoDe ? "(dataPagamento >= '${filtroDtPagamentoDe}')" : nulo,
    filtroDtPagamentoAte ? "(dataPagamento <= '${filtroDtPagamentoAte}')" : nulo,
    (!listaIdImoveis.isEmpty() && hasFiltroImoveis) ? "(idImovel in (${listaIdImoveis.join(",")}))" : nulo,
    (!listaIdEconomicos.isEmpty() && hasFiltroEconomicos) ? "(idEconomico in (${listaIdEconomicos.join(",")}))" : nulo,
  ]
  listaPagamentosDebitos = []
  listaPagamentosDividas = []
  listaPagamentosParcelamentos = []
  se (!listaReceitasDebitos.isEmpty()) {
    idDebitos = listaReceitasDebitos.collect { receitaDebito -> receitaDebito.debito.id }.unique().collate(100)
    percorrer (idDebitos) { loteDebitos -> 
      buscaPagamentosDetalhesDebitos = FONTE.pagamentos.detalhes.busca(criterio: "(debito.id in (${loteDebitos.join(",")}))")
      percorrer (buscaPagamentosDetalhesDebitos) { pagamentoDetalhadoDebitos -> listaPagamentosDebitos.add(pagamentoDetalhadoDebitos) }
    }
  }
  se (!listaReceitasDividas.isEmpty()) {
    idDividas = listaReceitasDividas.collect { receitaDivida -> receitaDivida.divida.id }.unique().collate(100)
    percorrer(idDividas) { loteDividas -> 
      buscaPagamentosDetalhesDividas = FONTE.pagamentos.detalhes.busca(criterio: "(divida.id in (${loteDividas.join(",")}))")
      percorrer (buscaPagamentosDetalhesDividas) { pagamentoDetalhadoDivida -> listaPagamentosDividas.add(pagamentoDetalhadoDivida) }
    }
  }
  se (!listaParcelamentosParcelas.isEmpty()) {
    criterioPagamentoDetalhesParcelamento = joinNullableCondicoes([
      !listaFiltroSituacao.isEmpty() ? "(parcela.situacao in (${listaFiltroSituacao.join(",")}))" : nulo,
    ].plus(criterioComumPagamento), "and")
    buscaPagamentoDetalhesParcelamentos = FONTE.pagamentos.detalhes.busca(criterio: criterioPagamentoDetalhesParcelamento)
    percorrer (buscaPagamentoDetalhesParcelamentos) { pagamentoDetalhadoParcelamento -> listaPagamentosParcelamentos.add(pagamentoDetalhadoParcelamento) }
  }
  // Insere os registros no relatório
  se (!listaReceitasDebitos.isEmpty()) {
    valoresDebitos = valores.receitas(listaReceitasDebitos, filtroDataBase)
    debitos = listaReceitasDebitos.groupBy { it.debito.id }

    def idsDebitosUnicosPorDiferenca = []
    def chavesPorLancamentoComParcela = debitos.values()
      .findAll { rs -> rs[0]?.debito?.unica?.valor == "NAO" }
      .collect { rs ->
        def d = rs[0].debito
        "${d.ano}_${d.abreviaturaCredito}_${d.tipoCadastro?.valor}_${d.referente?.identificador}"
      }.unique()
    se (!chavesPorLancamentoComParcela.isEmpty()) {
      debitos.values()
        .findAll { rs -> rs[0]?.debito?.unica?.valor == "SIM" }
        .each { rs ->
          def d = rs[0].debito
          def chave = "${d.ano}_${d.abreviaturaCredito}_${d.tipoCadastro?.valor}_${d.referente?.identificador}"
          se (chavesPorLancamentoComParcela.contains(chave)) {
            idsDebitosUnicosPorDiferenca << d.id
          }
        }
    }
    idsDebitosParcelas = debitos
    .findAll { idDebito, receitas -> receitas[0].debito.situacao?.valor == "PARCELADA" }
    .collect { idDebito, itens -> idDebito }
    parcelamentosReceitasDebitos = []
    se (!idsDebitosParcelas.isEmpty()) {
      idsDebitosParcelas.collate(50).each { loteDebitosParcelas ->
        percorrer (FONTE.parcelamentos.receitas.busca(criterio: "debito.id in (${loteDebitosParcelas.join(",")})")) { r -> parcelamentosReceitasDebitos << r }
      }
    }
    debitos.each { idDebito, receitas ->
      debito = receitas[0].debito
      debitoVencidoBool = Datas.diferencaDias(debito?.dtVencimento, filtroDataBase) > 0
      acrescimosDebito = debito?.situacao?.valor == "ABERTO" && (calculaNaoVencida || debitoVencidoBool)
      ? acrescimos.calcular("debitos", [debito.id], filtroDataBase)
      : []
      idsReceitas = receitas.collect { it.id }
      acrescimosEsteDebito = acrescimosDebito.findAll { it.id in idsReceitas }
      totalDebito = acrescimosEsteDebito.sum { it.total } ?: debito.vlLancado
      correcaoDebito = acrescimosEsteDebito.sum { it.correcao } ?: 0
      jurosDebito = acrescimosEsteDebito.sum { it.juro } ?: 0
      multaDebito = acrescimosEsteDebito.sum { it.multa } ?: 0
      descontoDebito = debito.vlBeneficio + (debitoVencidoBool ? 0 : debito.vlDesconto)
      valorPagoDebito = 0
      valorPagoTributoDebito = 0
      receitasEsseDebito = valoresDebitos.findAll { it.id in idsReceitas }
      valorLancamentoDebito = receitasEsseDebito.sum { it.vlLancado } ?: 0
      totalLancamentoDebito = 0
      receitasEsseDebito.each { valorEsteDebito ->
        acr = acrescimosEsteDebito.find { it.id == valorEsteDebito.id }
        totalLancamentoDebito += (acr?.total ?: valorEsteDebito.vlLancado) - (valorEsteDebito.vlBeneficio + (debitoVencidoBool ? 0 : valorEsteDebito.vlDesconto))
      }
      se (receitasEsseDebito.isEmpty()) {
        valorLancamentoDebito = debito?.vlLancado ?: 0
        totalLancamentoDebito = (acrescimosEsteDebito.sum { it.total } ?: debito?.vlLancado ?: 0) - descontoDebito
      }
      pagamentosEsteDebito = listaPagamentosDebitos.findAll { it.debito.id == debito.id }
      se (!pagamentosEsteDebito.empty) {
        descontoDebito = pagamentosEsteDebito.sum {
          it.valorDescontoConcedidoCorrecao +
            it.valorDescontoConcedidoJuros +
            it.valorDescontoConcedidoLancado +
            it.valorDescontoConcedidoMulta +
            it.valorRemidoLancado +
            it.valorRemidoMulta +
            it.valorRemidoJuros +
            it.valorRemidoCorrecao
        } ?: 0
        valorPagoDebito = pagamentosEsteDebito.sum {
          it.valorPagoLancado +
            it.valorPagoCorrecao +
            it.valorPagoJuros +
            it.valorPagoMulta +
            it.valorPagoCorrecaoParcelada +
            it.valorPagoMultaParcelada +
            it.valorPagoJurosParcelado
        } ?: 0
        valorPagoTributoDebito = pagamentosEsteDebito.sum { it.valorPagoLancado } ?: 0
        correcaoDebito = pagamentosEsteDebito.sum { it.valorDevidoCorrecao } ?: 0
        multaDebito = pagamentosEsteDebito.sum { it.valorDevidoMulta } ?: 0
        jurosDebito = pagamentosEsteDebito.sum { it.valorDevidoJuros } ?: 0
        totalDebito = pagamentosEsteDebito.sum { it.valorDevidoLancado + it.valorDevidoCorrecao + it.valorDevidoJuros + it.valorDevidoMulta } ?: 0
      }
      parcelamentosReceitasDebito = parcelamentosReceitasDebitos.findAll { it.idDebito == debito.id }
      se (parcelamentosReceitasDebito.size() > 0) {
        correcaoDebito = parcelamentosReceitasDebito.sum { it.valorCorrecao } ?: 0
        multaDebito = parcelamentosReceitasDebito.sum { it.valorMulta } ?: 0
        jurosDebito = parcelamentosReceitasDebito.sum { it.valorJuro } ?: 0
        totalDebito = (parcelamentosReceitasDebito.sum { it.valorTributo } ?: 0) + correcaoDebito + multaDebito + jurosDebito
      }
      totalLancamentoDebito = totalDebito - descontoDebito
      listaLancamentos.add([
        ano: debito?.ano,
        creditoTributario: [ abreviatura: debito?.abreviaturaCredito, descricao: debito?.descricaoCredito ],
        nroParcela: debito?.nroParcela,
        dtVencimento: debito?.dtVencimento,
        valorLancamento: valorLancamentoDebito ?: 0,
        valor: acrescimosEsteDebito.sum { it.valor } ?: debito?.vlLancado,
        desconto: descontoDebito ?: 0,
        correcao: correcaoDebito ?: 0,
        juros: jurosDebito ?: 0,
        multa: multaDebito ?: 0,
        total: totalDebito - descontoDebito ?: 0,
        totalLancamento: totalLancamentoDebito ?: 0,
        situacao: debito?.situacaoResumida ?: [:],
        porDiferenca: idsDebitosUnicosPorDiferenca.contains(debito.id)
          ? [valor: "SIM", descricao: "Sim"]
          : (debito?.porDiferenca ?: [:]),
        status: debito?.situacao ?: [:],
        unica: debito?.unica ?: [:],
        dtPagamento: debito?.dtQuitacao,
        valorPago: valorPagoDebito ?: 0,
        valorPagoTributo: valorPagoTributoDebito ?: 0.0,
        valorDiferenca: debito?.vlDiferencaPagamento ?: 0,
        local: debito?.siglaBancoPagamento,
        tipoLancamento: [valor: "DEBITO", descricao: "Débitos"],
        referente: "${enumerador.converter(debito.tipoCadastro).descricao} ${debito.referente?.identificador}",
        referenteEndereco: referentes?."${enumerador.converter(debito.tipoCadastro).valor}"?."${debito.referente?.identificador}"?.endereco,
        referenteInformacoes: referentes?."${enumerador.converter(debito.tipoCadastro).valor}"?."${debito.referente?.identificador}"?.informacoes,
        vencido: debitoVencidoBool ? [valor: "SIM", descricao: "Sim"] : [valor: "NAO", descricao: "Não"]
      ])
    }
  }
  se (!listaReceitasDividas.isEmpty()) {
    dividas = listaReceitasDividas.groupBy { it.divida.id }
    idsDividasParcelas = dividas
    .findAll { idDivida, receitas -> receitas[0].divida.situacaoDivida?.valor == "PARCELADA" }
    .collect { idDivida, itens -> idDivida }
    parcelamentosReceitasDividas = []
    se (!idsDividasParcelas.isEmpty()) {
      idsDividasParcelas.collate(50).each { loteDividasParcelas ->
        percorrer (FONTE.parcelamentos.receitas.busca(criterio: "divida.id in (${loteDividasParcelas.join(",")})", parametros: [incluirCancelados: false])) { r -> parcelamentosReceitasDividas << r }
      }
    }
    dividas.each { idDivida, receitas ->
      divida = receitas[0].divida
      dividaVencidoBool = Datas.diferencaDias(divida.dataVencimento, filtroDataBase) > 0
      acrescimosEstaDivida = divida.situacaoDivida?.valor == "ABERTO" && (calculaNaoVencida || dividaVencidoBool)
      ? acrescimos.calcular("dividas", [divida.id], filtroDataBase)
      : []
      idsReceitas = receitas.collect { it.id }
      acrescimosDivida = acrescimosEstaDivida.findAll { it.id in idsReceitas }
      pagamentosEstaDivida = listaPagamentosDividas.findAll { it.divida.id == divida.id }
      def somaInscritoDivida = receitas.sum { it.valorTributoInscrito } ?: 0
      def somaLancadoPago = pagamentosEstaDivida.sum { it.valorPagoLancado } ?: 0
      def temPagamentoDireto = pagamentosEstaDivida.any { it.valorPagoLancado > 0 }
      def somaMaiorQueAtual = somaInscritoDivida > (divida.valorTributoAtual ?: 0)
      def ehPagamentoParcialExato = temPagamentoDireto && somaMaiorQueAtual && somaInscritoDivida == (divida.valorTributoAtual ?: 0) + somaLancadoPago
      def ehDividaAbertaComPagamentoParcial = divida.situacaoDivida?.valor == "ABERTO" && temPagamentoDireto && somaMaiorQueAtual
      valorInscritoDivida = divida.valorTributoAtual
      totalDivida = acrescimosDivida.sum { it.total } ?: valorInscritoDivida
      correcaoDivida = acrescimosDivida.sum { it.correcao } ?: 0
      jurosDivida = acrescimosDivida.sum { it.juro } ?: 0
      multaDivida = acrescimosDivida.sum { it.multa } ?: 0
      valorDivida = !acrescimosDivida.isEmpty() ? (acrescimosDivida.sum { it.valor } ?: 0) : valorInscritoDivida
      descontoDivida = acrescimosDivida.sum { it.valorRemissao + it.valorAnistiaTributo + it.valorAnistiaCorrecao + it.valorAnistiaJuro + it.valorAnistiaMulta } ?: 0
      valorPagoDivida = 0
      valorPagoTributoDivida = 0
      valorDiferencaDivida = 0
      pagamentosEstaDivida.each { pagamentoDivida ->
        se (divida.situacaoDivida?.valor != "ABERTO") {
          descontoDivida += (
            pagamentoDivida.valorDescontoConcedidoCorrecao +
            pagamentoDivida.valorDescontoConcedidoJuros +
            pagamentoDivida.valorDescontoConcedidoLancado +
            pagamentoDivida.valorDescontoConcedidoMulta +
            pagamentoDivida.valorRemidoLancado +
            pagamentoDivida.valorRemidoMulta +
            pagamentoDivida.valorRemidoJuros +
            pagamentoDivida.valorRemidoCorrecao
          )
        }
        se (divida.situacaoDivida?.valor == "PAGA") {
          isParcelamentoDivida = pagamentoDivida.pagamento?.tipoLancamento?.valor == "PARCELAMENTO"
          valorDiferencaTributoDivida = isParcelamentoDivida ? 0 : pagamentoDivida.valorDiferencaTributo
          valorDiferencaCorrecaoDivida = isParcelamentoDivida ? 0 : pagamentoDivida.valorDiferencaCorrecao
          valorDiferencaJurosDivida = isParcelamentoDivida ? 0 : pagamentoDivida.valorDiferencaJuros
          valorDiferencaMultaDivida = isParcelamentoDivida ? 0 : pagamentoDivida.valorDiferencaMulta
          valorPagoCorrecaoDivida = isParcelamentoDivida ? pagamentoDivida.valorPagoCorrecaoParcelada : pagamentoDivida.valorPagoCorrecao
          valorPagoJurosDivida = isParcelamentoDivida ? pagamentoDivida.valorPagoJurosParcelado : pagamentoDivida.valorPagoJuros
          valorPagoMultaDivida = isParcelamentoDivida ? pagamentoDivida.valorPagoMultaParcelada : pagamentoDivida.valorPagoMulta
          valorDivida += pagamentoDivida.valorPagoLancado - valorDiferencaTributoDivida
          correcaoDivida += valorPagoCorrecaoDivida - valorDiferencaCorrecaoDivida
          jurosDivida += valorPagoJurosDivida - valorDiferencaJurosDivida
          multaDivida += valorPagoMultaDivida - valorDiferencaMultaDivida
          valorPagoDivida += (pagamentoDivida.valorPagoLancado + valorPagoCorrecaoDivida + valorPagoJurosDivida + valorPagoMultaDivida) ?: 0
          valorDiferencaDivida += (
            valorDiferencaTributoDivida +
            valorDiferencaCorrecaoDivida +
            valorDiferencaJurosDivida +
            valorDiferencaMultaDivida +
            (-pagamentoDivida.outrosDescCorrecao) +
            (-pagamentoDivida.outrosDescJuros) +
            (-pagamentoDivida.outrosDescMulta) +
            (-pagamentoDivida.outrosDescLancado)
          )
        } senao {
          isParcelamentoDivida = pagamentoDivida.pagamento?.tipoLancamento?.valor == "PARCELAMENTO"
          valorPagoCorrecaoDivida = isParcelamentoDivida ? pagamentoDivida.valorPagoCorrecaoParcelada : pagamentoDivida.valorPagoCorrecao
          valorPagoJurosDivida = isParcelamentoDivida ? pagamentoDivida.valorPagoJurosParcelado : pagamentoDivida.valorPagoJuros
          valorPagoMultaDivida = isParcelamentoDivida ? pagamentoDivida.valorPagoMultaParcelada : pagamentoDivida.valorPagoMulta
          se (pagamentoDivida.valorPagoLancado > 0 || (isParcelamentoDivida && (valorPagoCorrecaoDivida + valorPagoJurosDivida + valorPagoMultaDivida) > 0)) {
            valorPagoDivida += (pagamentoDivida.valorPagoLancado + valorPagoCorrecaoDivida + valorPagoJurosDivida + valorPagoMultaDivida) ?: 0
            valorPagoTributoDivida += pagamentoDivida.valorPagoLancado ?: 0
            valorDiferencaDivida += (
              (isParcelamentoDivida ? 0 : pagamentoDivida.valorDiferencaTributo) +
              (isParcelamentoDivida ? 0 : pagamentoDivida.valorDiferencaCorrecao) +
              (isParcelamentoDivida ? 0 : pagamentoDivida.valorDiferencaJuros) +
              (isParcelamentoDivida ? 0 : pagamentoDivida.valorDiferencaMulta) +
              (-pagamentoDivida.outrosDescCorrecao) +
              (-pagamentoDivida.outrosDescJuros) +
              (-pagamentoDivida.outrosDescMulta) +
              (-pagamentoDivida.outrosDescLancado)
            )
          }
        }
      }
      if (ehDividaAbertaComPagamentoParcial) valorPagoTributoDivida = 0
      parcelamentoDivida = nulo
      parcelamentosReceitasDivida = parcelamentosReceitasDividas.findAll { it.idDivida == divida.id }
      se (!parcelamentosReceitasDivida.empty) {
        descontoDivida = parcelamentosReceitasDivida.sum { it.valorDescontoTributo + it.valorDescontoCorrecao + it.valorDescontoJuro + it.valorDescontoMulta } ?: 0
        valorDivida = parcelamentosReceitasDivida.sum { it.valorTributo } ?: 0
        correcaoDivida = parcelamentosReceitasDivida.sum { it.valorCorrecao } ?: 0
        jurosDivida = parcelamentosReceitasDivida.sum { it.valorJuro } ?: 0
        multaDivida = parcelamentosReceitasDivida.sum { it.valorMulta } ?: 0
        parcelamentoDividaObj = FONTE.parcelamentos.busca(criterio: "id in (${parcelamentosReceitasDivida[0].idParcelamento})", primeiro: true)
        parcelamentoDivida = "Nº ${parcelamentoDividaObj.nroParcelamento}/${parcelamentoDividaObj.anoParcelamento} em ${Datas.formatar(parcelamentoDividaObj.dhParcelamento, "dd/MM/yyyy")}"
      }
      totalDivida = valorDivida + correcaoDivida + jurosDivida + multaDivida

      listaLancamentos.add([
        parcelamento: parcelamentoDivida,
        ano: divida.ano,
        creditoTributario: [ abreviatura: divida.creditoTributario.abreviatura, descricao: divida.creditoTributario.descricao ],
        nroParcela: divida.parcela,
        executadaProtestada: divida.executada.valor == "SIM" ? divida.executada : divida.protestada,
        dtVencimento: divida.dataVencimento,
        valorLancamento: (ehDividaAbertaComPagamentoParcial ? somaInscritoDivida : valorDivida) ?: 0,
        valor: (ehDividaAbertaComPagamentoParcial ? somaInscritoDivida : valorDivida) ?: 0,
        desconto: descontoDivida ?: 0,
        correcao: correcaoDivida ?: 0,
        juros: jurosDivida ?: 0,
        multa: multaDivida ?: 0,
        total: (ehDividaAbertaComPagamentoParcial ? somaInscritoDivida + totalDivida - descontoDivida - (divida.valorTributoAtual ?: 0) : totalDivida - descontoDivida) ?: 0,
        totalLancamento: totalDivida - descontoDivida ?: 0,
        situacao: divida.situacaoResumidaDivida ?: [:],
        status: divida.situacaoDivida ?: [:],
        dtPagamento: divida.situacaoDivida?.valor == "PAGA" ? divida.dataQuitacao : nulo,
        valorPago: valorPagoDivida ?: 0,
        valorPagoTributo: valorPagoTributoDivida ?: 0.0,
        valorDiferenca: valorDiferencaDivida ?: 0,
        local: divida.siglaBancoPagamento,
        tipoLancamento: [valor: "DIVIDA_ATIVA", descricao: "Dívidas Ativas"],
        referente: "${enumerador.converter(divida.referente.tipo).descricao} ${divida.referente?.codigo}",
        referenteEndereco: referentes?."${enumerador.converter(divida.referente.tipo).valor}"?."${divida.referente?.codigo}"?.endereco,
        referenteInformacoes: referentes?."${enumerador.converter(divida.referente.tipo).valor}"?."${divida.referente?.codigo}"?.informacoes,
        vencido: dividaVencidoBool ? [valor: "SIM", descricao: "Sim"] : [valor: "NAO", descricao: "Não"]
      ])
    }
  }
  se (!listaParcelamentosParcelas.isEmpty()) {
    composicoes = []
    listaParcelamentosParcelas
    .collect { parcela -> parcela.parcelamento.id }
    .unique()
    .collate(30)
    .each { loteFiltroComposicoes ->
      parcelamentosComposicoesResultado = FONTE.parcelamentos.composicoes.agrupadas.busca(criterio: "parcelamento.id in (${loteFiltroComposicoes.join(",")})")
      percorrer (parcelamentosComposicoesResultado) { composicao -> composicoes << composicao }
    }
    percorrer (listaParcelamentosParcelas) { parcela ->
      parcelamentoVencidoBool = Datas.diferencaDias(parcela.dtVencimento, filtroDataBase) > 0
      acrescimoEsteParcelamento = (calculaNaoVencida || parcelamentoVencidoBool)
      ? acrescimos.calcular("parcelamentos", [parcela.parcelamento.id], filtroDataBase).find { it.id == parcela.id }
      : nulo
      correcaoParcelamento = acrescimoEsteParcelamento?.correcao ?: 0
      jurosParcelamento = acrescimoEsteParcelamento?.juro ?: 0
      multaParcelamento = acrescimoEsteParcelamento?.multa ?: 0
      valorPagoParcelamento = 0
      valorPagoTributoParcelamento = 0
      valorParcelamento = acrescimoEsteParcelamento?.valor ?: parcela.vlParcela
      totalParcelamento = acrescimoEsteParcelamento?.total ?: parcela.vlParcela - parcela.vlDesconto
      totalParcelamento += parcela.vlTotalTaxa + parcela.vlJuroFinanciamento + parcela.vlCorrecaoPrefixada
      pagamentosEsteParcelamento = listaPagamentosParcelamentos.findAll { it.pagamento.parcela.id == parcela.id }
      se (!pagamentosEsteParcelamento.isEmpty()) {
        correcaoParcelamento = pagamentosEsteParcelamento.sum { it.valorDevidoCorrecao } ?: 0
        jurosParcelamento = pagamentosEsteParcelamento.sum { it.valorDevidoJuros } ?: 0
        multaParcelamento = pagamentosEsteParcelamento.sum { it.valorDevidoMulta } ?: 0
        valorPagoParcelamento = pagamentosEsteParcelamento.sum {
          it.valorPagoLancado +
            it.valorPagoCorrecao +
            it.valorPagoJuros +
            it.valorPagoMulta +
            it.valorPagoCorrecaoParcelada +
            it.valorPagoJurosParcelado +
            it.valorPagoMultaParcelada
        } ?: 0
        valorPagoTributoParcelamento = pagamentosEsteParcelamento.sum { it.valorPagoLancado } ?: 0
        totalParcelamento += correcaoParcelamento + multaParcelamento + jurosParcelamento
      }
      listaLancamentos.add([
        ano: parcela?.parcelamento?.anoParcelamento,
        creditoTributario: [ abreviatura: "N/A", descricao: "N/A" ],
        nroParcela: parcela?.nroParcela,
        dtVencimento: parcela?.dtVencimento,
        valorLancamento: valorParcelamento ?: 0,
        valor: valorParcelamento ?: 0,
        desconto: parcela?.vlDesconto ?: 0,
        correcao: correcaoParcelamento,
        juros: jurosParcelamento,
        multa: multaParcelamento,
        total: totalParcelamento ?: 0,
        totalLancamento: totalParcelamento ?: 0,
        situacao: parcela?.situacaoResumida ?: [:],
        status: parcela?.situacao ?: [:],
        dtPagamento: parcela?.dtQuitacao,
        valorPago: valorPagoParcelamento ?: 0,
        valorPagoTributo: valorPagoTributoParcelamento ?: 0.0,
        valorDiferenca: parcela?.vlDiferencaPagamento ?: 0,
        local: parcela?.siglaBancoPagamento,
        tipoLancamento: [valor: "PARCELAMENTO", descricao: "Parcelamentos"],
        referente: "Parcelamento ${parcela?.parcelamento?.nroParcelamento}",
        referenteEndereco: composicoes.findAll { c -> c.idParcelamento == parcela?.parcelamento?.id }.collect { c -> "${c.abreviatura}/${c.ano}" }.join(","),
        referenteInformacoes: "${parcela?.parcelamento?.configParcelamento?.descricao} (Lei ${parcela?.parcelamento?.configParcelamento?.ato?.nroOficial})",
        vencido: parcelamentoVencidoBool ? [valor: "SIM", descricao: "Sim"] : [valor: "NAO", descricao: "Não"]
      ])
    }
  }
  verificaDebitosAbertos = listaReceitasDebitos.any { receitaDebito -> receitaDebito.debito?.situacao?.valor == "ABERTO" || receitaDebito.debito?.situacao?.valor == "PARCELADA" }
  verificaDividasAbertas = listaReceitasDividas.any { receitaDivida -> receitaDivida.divida?.situacaoDivida?.valor == "ABERTO" || receitaDivida.divida?.situacaoDivida?.valor == "PARCELADA" }
  verificaParcelamentosAbertos = listaParcelamentosParcelas.any { parcela -> parcela.situacao?.valor == "ABERTO" }
  mensagemPendencias = (!verificaDebitosAbertos && !verificaDividasAbertas && !verificaParcelamentosAbertos && listaLancamentos.isEmpty()) ? "Sem pendências" : ""
  fonteEnderecos = Dados.tributos.v2.contribuinte.enderecos;
  
  retornoEndereco = FONTE.contribuinte.enderecos.busca(criterio: "principal = 'SIM'", parametros: [idContribuinte: contribuinte.id], primeiro: true)
  linha = [
    mensagemPendencias: mensagemPendencias,
    contribuinte: [
      codigo: contribuinte.codigo,
      nome: contribuinte.nome,
      nomeFantasia: contribuinte.nomeFantasia,
      cpfCnpj: contribuinte.cpfCnpj,
      endereco: retornoEndereco
    ],
    lancamentos: listaLancamentos
  ]
  ESQUEMA_FONTE.inserirLinha(linha)
  
  imprimir linha
}

retornar ESQUEMA_FONTE
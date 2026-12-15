// Componentes
utils = importar('dirf_utils')

// Data de desligamento retroativa do eSocial (ticket 67984).
// Fica no calculo da rescisao (buscaCalculoRescisao), que nao traz matricula nem folha:
// 1) calculos do mesmo motivo, com data retroativa valida e mesma data de rescisao da matricula;
// 2) para cada candidato, a folha de rescisao da matricula e achada pelo filtro calculoId das remuneracoes.
buscarDataRetroativa = { mat ->
  def resultado = ""
  def idMotivo = mat.rescisao?.motivoRescisao?.id
  if (idMotivo && mat.rescisao?.data) {
    def dataRescisaoMatricula = mat.rescisao.data.format("yyyy-MM-dd")
    def candidatos = []
    def calculos = Dados.folha.v2.calculoFolha.buscaCalculoRescisao(campos: "id, dataRescisao, dataDesligamentoRetroativo", criterio: "motivoRescisao.id = " + idMotivo) ?: []
    calculos.each { c ->
      if (c.dataDesligamentoRetroativo && c.dataDesligamentoRetroativo.format("yyyy").toInteger() > 1900
          && c.dataRescisao && c.dataRescisao.format("yyyy-MM-dd") == dataRescisaoMatricula) {
        candidatos << c
      }
    }
    candidatos.each { c ->
      if (resultado == "") {
        def folhas = Dados.folha.v2.remuneracoes.busca(campos: "id", criterio: "calculoId = " + c.id + " and matricula.id = " + mat.id + " and tipoProcessamento = 'RESCISAO'") ?: []
        if (folhas.size() > 0) {
          resultado = c.dataDesligamentoRetroativo.format("dd/MM/yyyy")
        }
      }
    }
  }
  return resultado
}

// Esquema da Fonte de Dados
esquema = [
  anoInicial     : Esquema.caracter,
  anoFinal       : Esquema.caracter,
  anoBase        : Esquema.caracter,
  nomePessoa     : Esquema.caracter,
  cpf			 : Esquema.caracter,
  pis			 : Esquema.caracter,
  cargaHoraria	 : Esquema.numero,
  codigoMatricula: Esquema.caracter,
  cargo          : Esquema.caracter,
  secretaria     : Esquema.caracter,
  dataAdmissao   : Esquema.caracter,
  dataDesligamento: Esquema.caracter,
  dataDesligamentoRetroativo: Esquema.caracter,
  impactoIrrfOutrasFolhas      : Esquema.caracter,
  exibeLegendaIrrf        : Esquema.caracter,
  eventos        : Esquema.lista(Esquema.objeto([
    eventoCodigo    : Esquema.caracter,
    eventoDescricao : Esquema.caracter,
    eventoTipo     	: Esquema.caracter,
    janeiro        	: Esquema.numero,
    janeiroRef    	: Esquema.numero,
    fevereiro     	: Esquema.numero,
    fevereiroRef    : Esquema.numero,
    marco          	: Esquema.numero,
    marcoRef     	: Esquema.numero,
    abril           : Esquema.numero,
    abrilRef     	: Esquema.numero,
    maio            : Esquema.numero,
    maioRef     	: Esquema.numero,
    junho          	: Esquema.numero,
    junhoRef     	: Esquema.numero,
    julho          	: Esquema.numero,
    julhoRef     	: Esquema.numero,
    agosto         	: Esquema.numero,
    agostoRef     	: Esquema.numero,
    setembro       	: Esquema.numero,
    setembroRef     : Esquema.numero,
    outubro        	: Esquema.numero,
    outubroRef     	: Esquema.numero,
    novembro       	: Esquema.numero,
    novembroRef     : Esquema.numero,
    dezembro       	: Esquema.numero,
    dezembroRef     : Esquema.numero,
    decimo	   	    : Esquema.numero,
    decimoRef     	: Esquema.numero,
    janeiroAsterisco   : Esquema.caracter,
    fevereiroAsterisco : Esquema.caracter,
    marcoAsterisco     : Esquema.caracter,
    abrilAsterisco     : Esquema.caracter,
    maioAsterisco      : Esquema.caracter,
    junhoAsterisco     : Esquema.caracter,
    julhoAsterisco     : Esquema.caracter,
    agostoAsterisco    : Esquema.caracter,
    setembroAsterisco  : Esquema.caracter,
    outubroAsterisco   : Esquema.caracter,
    novembroAsterisco  : Esquema.caracter,
    dezembroAsterisco  : Esquema.caracter,
    decimoAsterisco    : Esquema.caracter
  ])),
  totalizadores    : Esquema.lista(Esquema.objeto([
    nome   		   : Esquema.caracter,
    Janeiro        : Esquema.numero,
    Fevereiro      : Esquema.numero,
    Marco          : Esquema.numero,
    Abril          : Esquema.numero,
    Maio           : Esquema.numero,
    Junho          : Esquema.numero,
    Julho          : Esquema.numero,
    Agosto         : Esquema.numero,
    Setembro       : Esquema.numero,
    Outubro        : Esquema.numero,
    Novembro       : Esquema.numero,
    Dezembro       : Esquema.numero,
    JaneiroAsterisco   : Esquema.caracter,
    FevereiroAsterisco : Esquema.caracter,
    MarcoAsterisco     : Esquema.caracter,
    AbrilAsterisco     : Esquema.caracter,
    MaioAsterisco      : Esquema.caracter,
    JunhoAsterisco     : Esquema.caracter,
    JulhoAsterisco     : Esquema.caracter,
    AgostoAsterisco    : Esquema.caracter,
    SetembroAsterisco  : Esquema.caracter,
    OutubroAsterisco   : Esquema.caracter,
    NovembroAsterisco  : Esquema.caracter,
    DezembroAsterisco  : Esquema.caracter
  ])),
  totalEventos     : Esquema.lista(Esquema.objeto([
    eventoCodigo   	: Esquema.caracter,
    eventoDescricao	: Esquema.caracter,
    total		   	: Esquema.numero,
    totalRef		: Esquema.numero
  ]))
]

// Fontes Utilizadas
fonte = Dados.dinamico.v2.novo(esquema)
fonteMatriculas = Dados.pessoal.v2.matriculas
fonteRemuneracoes = Dados.folha.v2.remuneracoes

fonteConfiguracaoDirf = Dados.folha.v2.configuracaoDirf
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

// Parâmetros
anoInicial = parametros.anoInicial.valor
anoFinal = parametros.anoFinal.valor
pDecimo = parametros.pDecimo.selecionado.valor
pMatriculas = parametros.matricula.selecionados
selecoesAvancadas = parametros.selecoesAvancadas.selecionados

parmSomenteFolhasFechadas     = (parametros.somenteFolhasFechadas.selecionado.toString() == 'true') ? true : false
parmListarDemitidos           = (parametros.listarDemitidos.selecionado.toString() == 'true') ? true : false
parmMostrarEventosInformativos = (parametros.mostrarEventosInformativos.selecionado.toString() == 'true') ? true : false
parmSomenteEventosComprovante  = (parametros.somenteEventosComprovante.selecionado.toString() == 'true') ? true : false
parmEventosDeReplica          = (parametros.eventosDeReplica.selecionado.toString() == 'true') ? true : false

mostrarTotalEventos = parametros.mostrarTotalEventos.selecionado.valor

if (anoFinal == null) {
  anoFinal = anoInicial
}

// Regime Utilizado
def isRegimeCaixaNaCompetencia = getIsRegimeCaixaNaCompetencia()

eventosComprovante = []
if ( parmSomenteEventosComprovante ) {
  eventosComprovante = fonteConfiguracaoDirf.busca(campos: "eventos(id, configuracaoEvento(codigo)), campoDirf").collect{ it.eventos.configuracaoEvento.codigo }.flatten()
}

composicoesBaseFolhaCache = [:]
historicoMatriculaCache   = [:]

nomeSocialCache           = [:]
mesCompetenciaCache       = [:]

filtroMatriculas = "tipo in ('FUNCIONARIO', 'ESTAGIARIO', 'APOSENTADO', 'PENSIONISTA')"
if ( ! parmListarDemitidos ) filtroMatriculas += " and situacao not in ('DEMITIDO', 'CESSADO', 'INATIVO')"

if (pMatriculas) {
  filtroMatriculas += " and id in (${pMatriculas.join(',')})"
}

selecao = selecoesAvancadas ? "id in (${selecoesAvancadas.join()})" : ""

camposMatriculas = "tipo, rendimentoMensal, dataInicioContrato, situacao, tipo, id, organograma(descricao), pessoa(cpf, pis), jornadaTrabalho(cargaHorariaSemanal), funcionario(cargo(descricao)), estagiario(cargo(descricao)), rescisao(data, motivoRescisao(id))"
def dadosMatriculas = fonteMatriculas.busca(
  criterio: filtroMatriculas,
  campos: camposMatriculas,
  ordenacao : "pessoa.nome asc",
  parametros:["selecaoAvancada": selecao ])

dadosMatriculas.each { m ->
  composicoesBaseFolhaCache.clear()
  historicoMatriculaCache.clear()
  
  def cargo = getCargo(m)
  
  def remuneracoes = getRemuneracoes(m.id, cargo, m.organograma.descricao, m.dataInicioContrato.formatar('dd/MM/yyyy'), isRegimeCaixaNaCompetencia, (m.rescisao?.data != null ? m.rescisao.data.format('dd/MM/yyyy') : ''), (m.rescisao?.data != null ? buscarDataRetroativa(m) : ''))
  
  if (remuneracoes.size() > 0) {
    
    def totalEventos = null
    if (mostrarTotalEventos == "SIM") {
      totalEventos = getTotalEventos(remuneracoes.eventos.flatten())
    }
    
    remuneracoes.each { remuneracao ->
      
      if (mostrarTotalEventos == "SIM") {
        remuneracao = [remuneracao[0] + [totalEventos: totalEventos]]
      }
      //imprimir "remuneracao: " + remuneracao
      fonte.inserirLinha(remuneracao)
    }
  }
}

/// FUNÇÕES

def getIsRegimeCaixaNaCompetencia() {
  def camposManutencaoEstab = "id, inicioVigencia, encargosIrrf(id, calculoIrrf)"
  def dadosRegimes = Dados.pessoal.v2.manutencaoEstabelecimento.busca(campos: camposManutencaoEstab, ordenacao: "inicioVigencia desc")
  return { String compAnoMes ->
    def compNum = compAnoMes.toString().replace("-", "").toInteger()
    def configAtiva = dadosRegimes.find { reg ->
      def vigNum = reg.inicioVigencia.toString().replace("-", "").toInteger()
      return vigNum <= compNum
    }
    return configAtiva?.encargosIrrf?.calculoIrrf == 'REGIME_CAIXA'
  }
}

def getCargo(Object matricula) {
  if (matricula.tipo.equals("ESTAGIARIO")) return matricula.estagiario.cargo.descricao
  if (matricula.tipo.equals("APOSENTADO")) return "Aposentado"
  if (matricula.tipo.equals("PENSIONISTA")) return "Pensionista"
  if (matricula.tipo.equals("AUTONOMO")) return "Autonomo"
  
  return matricula.funcionario.cargo.descricao
}

def getRemuneracoes(Long idMatricula, String nomeCargo, String descricaoOrganograma, String dataAdmissao, isRegimeCaixaNaCompetencia, String dataDesligamentoMat, String dataRetroativaMat) {
  def anos = []
  for (def ano = anoInicial; ano <= anoFinal; ano++) {
    anos << ano
  }
  
  def listRemuneracoes = []
  
  for (def anoBase : anos) {
    def filtroRemuneracoes = "competencia >= '${anoBase}-01' and competencia <= '${anoBase}-12'"
    if ( parmSomenteFolhasFechadas ) filtroRemuneracoes += " and dataFechamento is not null"
    String filter = filtroRemuneracoes + " and matricula.id = ${idMatricula}"
    filter += " and tipoProcessamento in ('DECIMO_TERCEIRO_SALARIO', 'MENSAL', 'RESCISAO', 'FERIAS')"
    
    def camposRemuneracoes = "id, tipoProcessamento, dataPagamento, competencia, totalBruto, totalDesconto, totalAvosAdquiridos, saldoFgts, valorLiquido, isFolhasAnteriores, codigoMatricula(numero, contrato), matricula(id, organograma(descricao), pessoa(id, nome, dataNascimento, cpf, pis), funcionario(quantidadeHorasMes, cargo(descricao)), estagiario(quantidadeHorasMes))"
    def dadosRemuneracoes = fonteRemuneracoes.busca(valorPadrao: falso, criterio: filter, campos: camposRemuneracoes).collect{ it }
    
    def listaHorasFuncionario = dadosRemuneracoes.matricula.funcionario.quantidadeHorasMes
    def listaHorasEstagiario = dadosRemuneracoes.matricula.estagiario.quantidadeHorasMes
    def obterCargaHoraria = { lista -> (lista != null && !lista.isEmpty()) ? lista[0].intValue() : 0 }
    
    def cargaHoraria = 0
    if (listaHorasFuncionario != null) {
      cargaHoraria = obterCargaHoraria(listaHorasFuncionario)
    } else if (listaHorasEstagiario != null) {
      cargaHoraria = obterCargaHoraria(listaHorasEstagiario)
    }
    
    def remuneracao = dadosRemuneracoes.groupBy { el -> [ idMatricula : el.matricula.id, matriculas: el.matricula.pessoa.id, nomePessoa: el.matricula.pessoa.nome, pis: el.matricula.pessoa.pis, cpf: el.matricula.pessoa.cpf, codigoMatricula: formataCodigoMatricula(el.codigoMatricula)] }.collect { k, v ->
      
      
      def listEventos = getEventos(v.collect { [id: it.id, competencia: it.competencia, tipoProcessamento: it.tipoProcessamento, isFolhasAnteriores: it.isFolhasAnteriores, dataPagamento: it.dataPagamento] }, isRegimeCaixaNaCompetencia)
      
      def listTotalizadores = getTotalizadores(anoBase, k.idMatricula.toInteger(), isRegimeCaixaNaCompetencia)
      
      def flagImpacto = (
        listEventos.any { it.janeiroAsterisco == 'S' || it.fevereiroAsterisco == 'S' || it.marcoAsterisco == 'S' || it.abrilAsterisco == 'S' || it.maioAsterisco == 'S' || it.junhoAsterisco == 'S' || it.julhoAsterisco == 'S' || it.agostoAsterisco == 'S' || it.setembroAsterisco == 'S' || it.outubroAsterisco == 'S' || it.novembroAsterisco == 'S' || it.dezembroAsterisco == 'S' || it.decimoAsterisco == 'S' } ||
        listTotalizadores.any { it.JaneiroAsterisco == 'S' || it.FevereiroAsterisco == 'S' || it.MarcoAsterisco == 'S' || it.AbrilAsterisco == 'S' || it.MaioAsterisco == 'S' || it.JunhoAsterisco == 'S' || it.JulhoAsterisco == 'S' || it.AgostoAsterisco == 'S' || it.SetembroAsterisco == 'S' || it.OutubroAsterisco == 'S' || it.NovembroAsterisco == 'S' || it.DezembroAsterisco == 'S' }
      ) ? 'SIM' : 'NAO'
      
      def nomeSocial = getNomeSocial(k.matriculas)
      
      [
        anoBase        	: anoBase,
        anoInicial     	: anoInicial,
        anoFinal       	: anoFinal,
        nomeSocial      : nomeSocial,
        nomePessoa     	: nomeSocial ?: k.nomePessoa,
        codigoMatricula : k.codigoMatricula,
        cpf			 	: utils.formataCpf(k.cpf),
        pis			 	: formataPis(k.pis),
        cargaHoraria	: cargaHoraria,
        cargo          	: nomeCargo,
        secretaria     	: descricaoOrganograma,
        dataAdmissao   	: dataAdmissao,
        dataDesligamento: dataDesligamentoMat,
        dataDesligamentoRetroativo: dataRetroativaMat,
        impactoIrrfOutrasFolhas : flagImpacto,
        exibeLegendaIrrf        : flagImpacto,
        eventos        	: listEventos,
        totalizadores  	: listTotalizadores
      ]
      
    }
    if (!remuneracao.isEmpty()){
      listRemuneracoes.add(remuneracao)
    }
  }
  
  return listRemuneracoes
}

def getTotalEventos(pEventos) {
  
  def mesesTotal = ["janeiro", "fevereiro", "marco", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"] // DE-13891 Alterado
  def mesesTotalRef = ["janeiroRef", "fevereiroRef", "marcoRef", "abrilRef", "maioRef", "junhoRef", "julhoRef", "agostoRef", "setembroRef", "outubroRef", "novembroRef", "dezembroRef"] // DE-13891 Alterado
  
  def totalEventos = pEventos.collect { evento ->
    [
      eventoCodigo: evento.eventoCodigo,
      eventoDescricao: evento.eventoDescricao,
      total: mesesTotal.sum { evento[it] },
      totalRef: mesesTotalRef.sum { evento[it] }
    ]
  }
  return totalEventos
}


def getTotalizadores(anoBase, matriculaId, isRegimeCaixaNaCompetencia) {
  String filter = "competencia >= '${anoBase}-01' and competencia <= '${anoBase}-12' and matricula.id = ${matriculaId}"
  if ( parmSomenteFolhasFechadas ) filter += " and dataFechamento is not null"
  def remuneracoes = fonteRemuneracoes.buscaComEventos(criterio: filter, campos: "totalBruto, totalDesconto, valorLiquido, id, isFolhasAnteriores, dataPagamento, competencia, eventos(valorCalculado, tipo, codigoEvento, replicado),tipoProcessamento")
  .groupBy { el -> [competencia: el.competencia] }.collect { k, v -> [v] }.flatten()
  
  def totalizadores = []
  
  Object totalizadorSalario = [nome: 'Salário']
  Object totalizadorReajuste = [nome: 'Reajuste(%)']
  Object totalizadorProventos = [nome: 'Proventos']
  Object totalizadorDescontos = [nome: 'Descontos']
  Object totalizadorLiquido = [nome: 'Líquido']
  Object totalizadorBaseInss = [nome: 'Base INSS']
  Object totalizadorBaseInss13 = [nome: 'Base INSS 13º']
  Object totalizadorBaseFundoPrevidencia = [nome: 'Base Fundo Prev.']
  Object totalizadorBaseFundoPrevidencia13 = [nome: 'Base Fundo Prev. 13º']
  Object totalizadorBaseFundoFinanceiro = [nome: 'Base Fundo Financeiro']
  Object totalizadorBaseFundoFinanceiro13 = [nome: 'Base Fundo Financeiro 13º']
  Object totalizadorBasePrevidenciaEstadual = [nome: 'Base Prev. Estadual']
  Object totalizadorBasePrevidenciaEstadual13 = [nome: 'Base Prev. Estadual 13º']
  Object totalizadorBaseFundoAssis = [nome: 'Base Fundo Assis.']
  Object totalizadorBaseFundoAssis13 = [nome: 'Base Fundo Assis. 13º']
  Object totalizadorBaseIrrf = [nome: 'Base IRRF']
  Object totalizadorBaseIrrfFerias = [nome: 'Base IRRF Férias']
  Object totalizadorBaseIrrf13 = [nome: 'Base IRRF 13º']
  Object totalizadorBaseFgts = [nome: 'Base FGTS']
  Object totalizadorBaseFgts13 = [nome: 'Base FGTS 13º']
  
  def folhasPorMes = remuneracoes.groupBy { r -> mesCompetencia(r.competencia) }
  
  for (int mes = 1; mes <= 12; mes++) {
    
    // -------------------------- Regime de Caixa (Totalizadores) --------------------------
    def folhasMes = folhasPorMes[mes] ?: []
    def folhasMesSemFerias = folhasMes.findAll { r -> r.tipoProcessamento != 'FERIAS' }
    
    def teveAcumuloMensal = folhasMes.any { r ->
      r.tipoProcessamento in ['MENSAL', 'RESCISAO'] &&
        r.isFolhasAnteriores == true &&
        r.dataPagamento != null &&
        isRegimeCaixaNaCompetencia(r.dataPagamento.formatar('yyyy-MM'))
    }
    def teveAcumuloFerias = folhasMes.any { r ->
      r.tipoProcessamento == 'FERIAS' &&
        r.isFolhasAnteriores == true &&
        r.dataPagamento != null &&
        isRegimeCaixaNaCompetencia(r.dataPagamento.formatar('yyyy-MM'))
    }
    def teveAcumulo13 = folhasMes.any { r ->
      r.tipoProcessamento == 'DECIMO_TERCEIRO_SALARIO' &&
        r.isFolhasAnteriores == true &&
        r.dataPagamento != null &&
        isRegimeCaixaNaCompetencia(r.dataPagamento.formatar('yyyy-MM'))
    }
    
    def valorBaseIrrfMensal = getBases(folhasMes, 'IRRF')
    def valorBaseIrrfFerias = getBases(folhasMes, 'IRRFFER')
    def valorBaseIrrf13 = getBases(folhasMes, 'IRRF13')
    
    totalizadorBaseIrrf[getNomeMes(mes) + 'Asterisco'] = (valorBaseIrrfMensal > 0 && teveAcumuloMensal) ? 'S' : 'N'
    totalizadorBaseIrrfFerias[getNomeMes(mes) + 'Asterisco'] = (valorBaseIrrfFerias > 0 && teveAcumuloFerias) ? 'S' : 'N'
    totalizadorBaseIrrf13[getNomeMes(mes) + 'Asterisco'] = (valorBaseIrrf13 > 0 && teveAcumulo13) ? 'S' : 'N'
    
    totalizadorBaseIrrf[getNomeMes(mes)] = valorBaseIrrfMensal
    totalizadorBaseIrrfFerias[getNomeMes(mes)] = valorBaseIrrfFerias
    totalizadorBaseIrrf13[getNomeMes(mes)] = valorBaseIrrf13
    
    
    def totalizadoresMes = getTotalizadorMes(folhasMes)
    totalizadorSalario[getNomeMes(mes)] = getSalarioHistorico(matriculaId,anoBase, mes)
    totalizadorReajuste[getNomeMes(mes)] = getReajusteHistorico(matriculaId,anoBase, mes)
    totalizadorProventos[getNomeMes(mes)] = totalizadoresMes.totalBruto
    totalizadorDescontos[getNomeMes(mes)] = totalizadoresMes.totalDesconto
    totalizadorLiquido[getNomeMes(mes)] = totalizadoresMes.valorLiquido
    totalizadorBaseInss[getNomeMes(mes)] = getBases(folhasMesSemFerias, 'INSS') + getBases(folhasMesSemFerias, 'INSSFER')
    totalizadorBaseInss13[getNomeMes(mes)] = getBases(folhasMes, 'INSS13')
    totalizadorBaseFundoPrevidencia[getNomeMes(mes)] = getBases(folhasMes, 'FUNDOPREV')
    totalizadorBaseFundoPrevidencia13[getNomeMes(mes)] = getBases(folhasMes, 'FUNDPREV13')
    totalizadorBaseFundoFinanceiro[getNomeMes(mes)] = getBases(folhasMes, 'FUNDFIN')
    totalizadorBaseFundoFinanceiro13[getNomeMes(mes)] = getBases(folhasMes, 'FUNDFIN13')
    totalizadorBasePrevidenciaEstadual[getNomeMes(mes)] = getBases(folhasMes, 'PREVEST')
    totalizadorBasePrevidenciaEstadual13[getNomeMes(mes)] = getBases(folhasMes, 'PREVEST13')
    totalizadorBaseFundoAssis[getNomeMes(mes)] = getBases(folhasMes, 'FUNDASS')
    totalizadorBaseFundoAssis13[getNomeMes(mes)] = getBases(folhasMes, 'FUNDASS13')
    totalizadorBaseFgts[getNomeMes(mes)] = getBases(folhasMes, 'FGTS')
    totalizadorBaseFgts13[getNomeMes(mes)] = getBases(folhasMes, 'FGTS13')
  }
  
  totalizadores.push(totalizadorSalario)
  totalizadores.push(totalizadorReajuste)
  totalizadores.push(totalizadorProventos)
  totalizadores.push(totalizadorDescontos)
  totalizadores.push(totalizadorLiquido)
  totalizadores.push(totalizadorBaseInss)
  totalizadores.push(totalizadorBaseInss13)
  totalizadores.push(totalizadorBaseFundoPrevidencia)
  totalizadores.push(totalizadorBaseFundoPrevidencia13)
  totalizadores.push(totalizadorBaseFundoFinanceiro)
  totalizadores.push(totalizadorBaseFundoFinanceiro13)
  totalizadores.push(totalizadorBaseFundoPrevidencia)
  totalizadores.push(totalizadorBaseFundoPrevidencia13)
  totalizadores.push(totalizadorBasePrevidenciaEstadual)
  totalizadores.push(totalizadorBasePrevidenciaEstadual13)
  totalizadores.push(totalizadorBaseFundoAssis)
  totalizadores.push(totalizadorBaseFundoAssis13)
  totalizadores.push(totalizadorBaseIrrf)
  totalizadores.push(totalizadorBaseIrrfFerias)
  totalizadores.push(totalizadorBaseIrrf13)
  totalizadores.push(totalizadorBaseFgts)
  totalizadores.push(totalizadorBaseFgts13)
  return totalizadores
}


// folhasMes: folhas já filtradas pelo mês desejado
def getBases(folhasMes, String sigla ) {
  BigDecimal valorTotalBase = 0
  for ( folhaMes in folhasMes ){
    def folha = folhaMes.id
    if (!composicoesBaseFolhaCache.containsKey(folha)) {
      
      composicoesBaseFolhaCache[folha] = fonteRemuneracoes.buscaComposicoesBasesFolha(campos: "valor, siglaBase", parametros:["idFolha":folha])
      .collect { [siglaBase: it.siglaBase?.toString(), valor: it.valor] }
      .groupBy { it.siglaBase }
    }
    valorTotalBase = valorTotalBase + (composicoesBaseFolhaCache[folha][sigla] ?: []).sum(0, { it.valor })
  }
  return valorTotalBase
}


def buscarHistoricoMatriculaCache(matriculaId, ano, mes) {
  def chave = "${matriculaId}_${ano}_${mes}".toString()
  if (!historicoMatriculaCache.containsKey(chave)) {
    def filter = "id = ${matriculaId} or origem.id = ${matriculaId}"
    def params = [ "inicioVigencia": "${ano}-${mes.toString().padLeft(2,'0')}-${ultimoDiaDoMes(ano,mes)}T23:59:59" ]
    def historico = fonteHistoricoMatricula.buscaHistoricoMatricula(
      valorPadrao: false,
      primeiro: true,
      criterio: filter,
      campos: "rendimentoMensal, inicioVigencia, rescisao(data), funcionario(salarioAlterado, salarioComissionadoAlterado), conselheiroTutelar(salarioAlterado), estagiario(salarioAlterado), aposentado(salarioAlterado), pensionista(salarioAlterado)",
      parametros: params
    )
    
    historicoMatriculaCache[chave] = !historico ? null : [
      rendimentoMensal: historico.rendimentoMensal,
      dataRescisao    : historico.rescisao ? historico.rescisao.data : null,
      salarioAlterado : (
        historico.funcionario?.salarioAlterado == true ||
        historico.funcionario?.salarioComissionadoAlterado == true ||
        historico.conselheiroTutelar?.salarioAlterado == true ||
        historico.estagiario?.salarioAlterado == true ||
        historico.aposentado?.salarioAlterado == true ||
        historico.pensionista?.salarioAlterado == true
      )
    ]
  }
  return historicoMatriculaCache[chave]
}

def getSalarioHistorico(matriculaId, ano, mes ) {
  def matricula = buscarHistoricoMatriculaCache(matriculaId, ano, mes)
  if ( !matricula ) {
    return 0
  }
  
  mes = mes.toInteger()
  ano = ano.toInteger()
  def mesAno = Date.parse("MM/yyyy", "$mes/$ano")
  
  def dataRescisao = matricula.dataRescisao
  
  if (!dataRescisao || mesAno <= dataRescisao) {
    return matricula.rendimentoMensal;
  }
  return 0;
}

def getReajusteHistorico(matriculaId, ano, mes) {
  def matricula = buscarHistoricoMatriculaCache(matriculaId, ano, mes)
  
  if (!matricula) {
    return 0
  }
  
  def salarioAtual = matricula.rendimentoMensal ?: 0
  
  def salarioAlterado = matricula.salarioAlterado
  
  def dataRescisao = matricula.dataRescisao ?: null
  def mesAno = Date.parse("MM/yyyy", "$mes/$ano")
  
  if (dataRescisao && mesAno > dataRescisao) {
    return 0
  }
  
  if (!salarioAlterado) {
    return 0 // Sem alteração, sem reajuste
  }
  
  // Buscar o salário do mês anterior
  def mesAnterior = (mes == 1) ? 12 : mes - 1
  def anoAnterior = (mes == 1) ? ano - 1 : ano
  
  def matriculaAnterior = buscarHistoricoMatriculaCache(matriculaId, anoAnterior, mesAnterior)
  
  def salarioAnterior = matriculaAnterior?.rendimentoMensal ?: 0
  
  if (salarioAnterior == 0) {
    return 0 // Evita divisão por zero
  }
  
  // Cálculo do percentual de reajuste
  def percentualReajuste = ((salarioAtual - salarioAnterior) / salarioAnterior) * 100
  
  return percentualReajuste
}

def getTotalizadorMes(folhasMes) {
  def valor = folhasMes
  def eventosFiltrados = []
  
  for (folha in valor) {
    def eventos = folha.eventos
    if ( parmSomenteEventosComprovante ) eventos = eventos.findAll{ e -> eventosComprovante.contains(e.codigoEvento) }
    if ( !parmMostrarEventosInformativos ) eventos = eventos.findAll{ e -> ['VENCIMENTO','DESCONTO'].contains(e.tipo) }
    if ( !parmEventosDeReplica ) eventos = eventos.findAll{ e -> !e.replicado }
    eventosFiltrados << eventos.collect{e->[valorCalculado:e.valorCalculado,tipo:e.tipo,competencia:folha.competencia]}
  }
  eventosFiltrados = eventosFiltrados.flatten()
  //imprimir "eventosFiltrados:"+eventosFiltrados
  def desconto = eventosFiltrados.findAll{e->['DESCONTO','INFORMATIVO_MENOS'].contains(e.tipo)}.valorCalculado.sum()?:0
  def vencimento = eventosFiltrados.findAll{e->['VENCIMENTO','INFORMATIVO_MAIS'].contains(e.tipo)}.valorCalculado.sum()?:0
  def liquido = vencimento - desconto
  return [totalBruto:vencimento,totalDesconto:desconto,valorLiquido:liquido]
}


def formataCodigoMatricula(Object o) {
  String codigoFormatado = o.numero.toString()
  if (o.contrato != null) codigoFormatado = codigoFormatado + "/" + o.contrato.toString()
  return codigoFormatado
}

def getEventos(List<Object> folhas, isRegimeCaixaNaCompetencia) {
  def idsFolha = folhas.collect { it.id }
  def eventosPorFolha = idsFolha.collate(100).collectMany { lote ->
    fonteRemuneracoes.buscaEventosDeFolhas(
      campos: "valorCalculado, valorReferencia, codigoEvento, descricaoEvento, tipo, replicado, classificacaoEvento, folhaId",
      parametros: ["folhasIds": lote.join(',')]
    ).collect { it }
  }.groupBy { it.folhaId }
  
  def listaFolhas = []
  for (folha in folhas) {
    def eventos = eventosPorFolha[folha.id] ?: []
    
    if ( parmSomenteEventosComprovante ) eventos = eventos.findAll{ e -> eventosComprovante.contains(e.codigoEvento) }
    if ( !parmMostrarEventosInformativos ) eventos = eventos.findAll{ e -> ['VENCIMENTO','DESCONTO'].contains(e.tipo) }
    if ( !parmEventosDeReplica ) eventos = eventos.findAll{ e -> !e.replicado }
    eventos.each { e ->
      
      listaFolhas.push([
        competencia       : folha.competencia,
        eventoCodigo      : e.codigoEvento.toString(),
        eventoDescricao   : e.descricaoEvento,
        eventoTipo        : getTipoEvento(e.tipo),
        classificacaoEvento: e.classificacaoEvento,
        valorCalculado    : e.valorCalculado,
        replicado         : e.replicado,
        valorReferencia   : e.valorReferencia,
        tipoProcessamento : folha.tipoProcessamento,
        isFolhasAnteriores: folha.isFolhasAnteriores,
        dataPagamento     : folha.dataPagamento
      ])
    }
  }
  
  listaFolhas.sort { -it.eventoCodigo.toInteger() }
  
  listaFolhas.sort{ it.eventoTipo }.reverse().groupBy { el -> [eventoCodigo: el.eventoCodigo, eventoDescricao: el.eventoDescricao, eventoTipo: el.eventoTipo, classificacaoEvento: el.classificacaoEvento] }.collect { k, v ->
    def classificacoesIrrfValidas = ['IRRF', 'IRRF13SAL', 'IRRFFER', 'IRRFFERSAL', 'IRRFFERRESC']
    def isIrrf = k.classificacaoEvento in classificacoesIrrfValidas
    
    def valoresPorMes = somarPorMes(v, 'valorCalculado')
    def referenciasPorMes = somarPorMes(v, 'valorReferencia')
    def valorMes = { int mes -> valoresPorMes.containsKey(mes) ? valoresPorMes[mes] : 0 }
    def valorRef = { int mes -> referenciasPorMes.containsKey(mes) ? referenciasPorMes[mes] : 0 }
    
    def calcAsterisco = { int mes ->
      if (isIrrf) {
        def valorNoMes = (mes == 13) ? getValorDecimo(v) : valorMes(mes)
        if (valorNoMes != null && valorNoMes > 0) {
          def mesReal = (mes == 13) ? 12 : mes
          def teveAcumulo = v.any {
            def mesFolha = mesCompetencia(it.competencia)
            mesFolha == mesReal &&
              it.isFolhasAnteriores == true &&
              it.dataPagamento != null &&
              isRegimeCaixaNaCompetencia(it.dataPagamento.formatar('yyyy-MM'))
          }
          if (teveAcumulo) { return 'S' }
        }
      }
      return 'N'
    }
    
    [
      eventoCodigo   : k.eventoCodigo,
      eventoDescricao: k.eventoDescricao,
      eventoTipo     : k.eventoTipo,
      janeiro        : valorMes(1),
      janeiroRef     : valorRef(1),
      fevereiro      : valorMes(2),
      fevereiroRef   : valorRef(2),
      marco          : valorMes(3),
      marcoRef       : valorRef(3),
      abril          : valorMes(4),
      abrilRef       : valorRef(4),
      maio           : valorMes(5),
      maioRef        : valorRef(5),
      junho          : valorMes(6),
      junhoRef       : valorRef(6),
      julho          : valorMes(7),
      julhoRef       : valorRef(7),
      agosto         : valorMes(8),
      agostoRef      : valorRef(8),
      setembro       : valorMes(9),
      setembroRef    : valorRef(9),
      outubro        : valorMes(10),
      outubroRef     : valorRef(10),
      novembro       : valorMes(11),
      novembroRef    : valorRef(11),
      dezembro       : valorMes(12),
      dezembroRef    : valorRef(12),
      decimo	     : getValorDecimo(v),
      decimoRef      : getValorDecimoRef(v),
      janeiroAsterisco   : calcAsterisco(1),
      fevereiroAsterisco : calcAsterisco(2),
      marcoAsterisco     : calcAsterisco(3),
      abrilAsterisco     : calcAsterisco(4),
      maioAsterisco      : calcAsterisco(5),
      junhoAsterisco     : calcAsterisco(6),
      julhoAsterisco     : calcAsterisco(7),
      agostoAsterisco    : calcAsterisco(8),
      setembroAsterisco  : calcAsterisco(9),
      outubroAsterisco   : calcAsterisco(10),
      novembroAsterisco  : calcAsterisco(11),
      dezembroAsterisco  : calcAsterisco(12),
      decimoAsterisco    : calcAsterisco(13),
    ]
  }.flatten()
}


def getTipoEvento(String tipo){
  switch (tipo){
    case 'VENCIMENTO' :
    return 'V';
    break;
    case 'INFORMATIVO_MAIS' :
    return 'V';
    break;
    case 'DESCONTO' :
    return 'D';
    break;
    case 'INFORMATIVO_MENOS' :
    return 'D';
    break;
  }
}


def getValorDecimo(valores) {
  def decimo = 0.0
  for(valor in valores) {
    if(valor.tipoProcessamento == "DECIMO_TERCEIRO_SALARIO") {
      decimo += valor.valorCalculado
    }
  }
  return decimo
}

def getValorDecimoRef(valores) {
  def decimoRef = 0.0
  for(valor in valores) {
    if(valor.tipoProcessamento == "DECIMO_TERCEIRO_SALARIO") {
      decimoRef += valor.valorReferencia
    }
  }
  return decimoRef
}

def somarPorMes(c, String campo) {
  def porMes = [:]
  c.findAll { it.tipoProcessamento != "DECIMO_TERCEIRO_SALARIO" || pDecimo != 'SIM' }
  .groupBy { el -> el.competencia }
  .each { key, value ->
    def mes = mesCompetencia(key)
    if (!porMes.containsKey(mes)) {
      porMes[mes] = value.collect { it[campo] }.sum()
    }
  }
  return porMes
}


def mesCompetencia(competencia) {
  def chave = competencia.toString()
  if (!mesCompetenciaCache.containsKey(chave)) {
    mesCompetenciaCache[chave] = Datas.mes(competenciaParaData(competencia)).toInteger()
  }
  return mesCompetenciaCache[chave]
}



def getNomeMes(int mes) {
  def mesesDoAno = [
    1 : 'JANEIRO',
    2 : 'FEVEREIRO',
    3 : 'MARCO',
    4 : 'ABRIL',
    5 : 'MAIO',
    6 : 'JUNHO',
    7 : 'JULHO',
    8 : 'AGOSTO',
    9 : 'SETEMBRO',
    10: 'OUTUBRO',
    11: 'NOVEMBRO',
    12: 'DEZEMBRO'
  ]
  return toCamelCase(mesesDoAno[mes])
}


String toCamelCase(String text, boolean capitalized = true) {
  text = text.toLowerCase().replaceAll("(_)([A-Za-z0-9])", { Object[] it -> it[2].toUpperCase() })
  return capitalized ? text.capitalize() : text
}


def competenciaParaData(valor) {
  def dataString = valor.toString()
  def data
  dataString = dataString.replaceAll(/\W/, '').trim()
  if (dataString.length().equals(6)) dataString += '01'
  try {
    dataString.replaceAll(/(\d{4}).*(\d{2}).*(\d{2})/) { tudo, ano, mes, dia -> data = Datas.data(ano.toInteger(), mes.toInteger(), dia.toInteger()) }
    return data
  } catch (e) {
    suspender "O valor ${valor} não pode ser convertido para uma data válida ${e}"
  }
}


def ultimoDiaDoMes(ano, mes) {
  def data = Datas.data(ano.toInteger(), mes.toInteger(), 1)
  Calendar calendar = Calendar.getInstance()
  calendar.set(Datas.ano(data), (Datas.mes(data) -1 )  , 1 )
  return calendar.getActualMaximum(Calendar.DATE)
}

def getNomeSocial(idPessoa){
  if (!nomeSocialCache.containsKey(idPessoa)) {
    nomeSocialCache[idPessoa] = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial}.join(',')
  }
  return nomeSocialCache[idPessoa]
}


def formataPis(value) {
  try {
    return value.replaceAll(/(\d{3}).*(\d{5}).*(\d{2}).*(\d{1})/) { tudo, grupo1, grupo2, grupo3, grupo4 -> "$grupo1.$grupo2.$grupo3-$grupo4" }
  } catch (ignore) {
    return ''
  }
}

retornar fonte
// 2026-12-15

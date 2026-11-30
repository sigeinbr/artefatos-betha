// Componentes
utils = importar('dirf_utils')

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
  eventos        : Esquema.lista(Esquema.objeto([
    eventoCodigo   : Esquema.caracter,
    eventoDescricao: Esquema.caracter,
    eventoTipo     : Esquema.caracter,
    janeiro        : Esquema.numero,
    janeiroRef     : Esquema.numero,
    fevereiro      : Esquema.numero,
    fevereiroRef     : Esquema.numero,
    marco          : Esquema.numero,
    marcoRef     : Esquema.numero,
    abril          : Esquema.numero,
    abrilRef     : Esquema.numero,
    maio           : Esquema.numero,
    maioRef     : Esquema.numero,
    junho          : Esquema.numero,
    junhoRef     : Esquema.numero,
    julho          : Esquema.numero,
    julhoRef     : Esquema.numero,
    agosto         : Esquema.numero,
    agostoRef     : Esquema.numero,
    setembro       : Esquema.numero,
    setembroRef     : Esquema.numero,
    outubro        : Esquema.numero,
    outubroRef     : Esquema.numero,
    novembro       : Esquema.numero,
    novembroRef     : Esquema.numero,
    dezembro       : Esquema.numero,
    dezembroRef     : Esquema.numero,
    decimo	   	   : Esquema.numero,
    decimoRef     : Esquema.numero,
    totalEvento   :Esquema.numero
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
    Dezembro       : Esquema.numero
  ]))
]

// Parâmetros
sim = true
nao = false
anoInicial = parametros.anoInicial.valor
anoFinal = parametros.anoFinal.valor

if (anoFinal == null) {
  anoFinal = anoInicial
}

somenteFolhasFechadas = parametros.somenteFolhasFechadas.selecionado.toString()
if (somenteFolhasFechadas == 'true') {
  parmSomenteFolhasFechadas = sim
} else if (somenteFolhasFechadas == 'false') {
  parmSomenteFolhasFechadas = nao
}


listarDemitidos = parametros.listarDemitidos.selecionado.toString()
if (listarDemitidos == 'true') {
  parmListarDemitidos = sim
} else if (listarDemitidos == 'false') {
  parmListarDemitidos = nao
}

mostrarEventosInformativos = parametros.mostrarEventosInformativos.selecionado.toString()
if (mostrarEventosInformativos == 'true') {
  parmMostrarEventosInformativos = sim
} else if (mostrarEventosInformativos == 'false') {
  parmMostrarEventosInformativos = nao
}


somenteEventosComprovante = parametros.somenteEventosComprovante.selecionado.toString()
if (somenteEventosComprovante == 'true') {
  parmSomenteEventosComprovante = sim
} else if (somenteEventosComprovante == 'false') {
  parmSomenteEventosComprovante = nao
}

eventosDeReplica = parametros.eventosDeReplica.selecionado.toString()
if (eventosDeReplica == 'true') {
  parmEventosDeReplica = sim
} else if (eventosDeReplica == 'false') {
  parmEventosDeReplica = nao
}

// Fontes Utilizadas
fonte = Dados.dinamico.v2.novo(esquema)
fonteMatriculas = Dados.pessoal.v2.matriculas
fonteRemuneracoes = Dados.folha.v2.remuneracoes
fonteConfiguracaoDirf = Dados.folha.v2.configuracaoDirf
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula

eventosComprovante = []
if ( parmSomenteEventosComprovante ) {
  eventosComprovante = fonteConfiguracaoDirf.busca(campos: "eventos(id), campoDirf").collect{ it.eventos.configuracaoEvento.codigo }.flatten()
}

String filtroMatriculas = "tipo in ('FUNCIONARIO', 'ESTAGIARIO', 'APOSENTADO', 'PENSIONISTA')"
if ( ! parmListarDemitidos ) filtroMatriculas += " and situacao not in ('DEMITIDO', 'CESSADO', 'INATIVO')"


matriculaSelecionada = nulo
if (parametros.matricula.selecionados.size() > 0) {
  matriculaSelecionada = ("" + parametros.matricula.selecionados).substituir("[", "").substituir("]", "")
  filtroMatriculas += " and id in ($matriculaSelecionada)"
}

selecoesAvancadas = parametros.selecoesAvancadas.selecionados
if ( selecoesAvancadas.size() > 0 ) {
  selecao = "id in (${selecoesAvancadas.join()})"
} else {
  selecao = ""
}

camposMatriculas = "tipo, rendimentoMensal, dataInicioContrato, situacao, tipo, id, organograma(descricao), pessoa(cpf, pis), jornadaTrabalho(cargaHorariaSemanal), funcionario(cargo(descricao)), estagiario(cargo(descricao))"
def dadosMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas, campos: camposMatriculas, ordenacao : "pessoa.nome asc", parametros:["selecaoAvancada": selecao ])

dadosMatriculas.each { m ->
  def cargo = ""
  if (m.tipo.equals("FUNCIONARIO")) {
    cargo = m.funcionario.cargo.descricao
  } else if (m.tipo.equals("APOSENTADO")) {
    cargo = "Aposentado"
  } else if (m.tipo.equals("PENSIONISTA")) {
    cargo = "Pensionista"
  } else {
    cargo = m.estagiario.cargo.descricao
  }
  
  remuneracoes = getRemuneracoes(m.id, cargo, m.organograma.descricao, m.dataInicioContrato.formatar('dd/MM/yyyy'))
  
  if (remuneracoes.size() > 0) {
    remuneracoes.each { remuneracao ->
      fonte.inserirLinha(remuneracao)
    }
  }
}


def getRemuneracoes(Long idMatricula, String nomeCargo, String descricaoOrganograma, String dataAdmissao) {
  anos = []
  for (ano = anoInicial; ano <= anoFinal; ano++) {
    anos << ano
  }
  
  def listRemuneracoes = []
  
  for (def anoBase : anos) {
    filtroRemuneracoes = "competencia >= '${anoBase}-01' and competencia <= '${anoBase}-12'"
    if ( parmSomenteFolhasFechadas ) filtroRemuneracoes += " and dataFechamento is not null"
    String filter = filtroRemuneracoes + " and matricula.id = ${idMatricula}"
    filter += " and tipoProcessamento in ('DECIMO_TERCEIRO_SALARIO', 'MENSAL', 'RESCISAO', 'FERIAS')"
    
    camposRemunracoes = "id, tipoProcessamento, competencia, totalBruto, totalDesconto, totalAvosAdquiridos, saldoFgts, valorLiquido, codigoMatricula(numero, contrato), matricula(id, organograma(descricao), pessoa(nome, dataNascimento, cpf, pis), funcionario(quantidadeHorasMes, cargo(descricao)), estagiario(quantidadeHorasMes))"
    dadosRemuneracoes = fonteRemuneracoes.busca(valorPadrao: falso, criterio: filter, campos: camposRemunracoes).collect{ it }
    def cargaHoraria = 0
    if (dadosRemuneracoes.matricula.funcionario.quantidadeHorasMes != null) {
      if (dadosRemuneracoes.matricula.funcionario.quantidadeHorasMes.size() > 1) {
        cargaHoraria = dadosRemuneracoes.matricula.funcionario.quantidadeHorasMes[0].intValue()
      } else if (dadosRemuneracoes.matricula.funcionario.quantidadeHorasMes.isEmpty()) {
        cargaHoraria = 0
      } else {
        cargaHoraria = dadosRemuneracoes.matricula.funcionario.quantidadeHorasMes[0].intValue()
      } 
    } else if (dadosRemuneracoes.matricula.estagiario.quantidadeHorasMes != null) {
      if (dadosRemuneracoes.matricula.estagiario.quantidadeHorasMes.size() > 1) {
        cargaHoraria = dadosRemuneracoes.matricula.estagiario.quantidadeHorasMes[0].intValue()
      }  else if (dadosRemuneracoes.matricula.estagiario.quantidadeHorasMes.isEmpty()) {
        cargaHoraria = 0
      } else {
        imprimir dadosRemuneracoes.matricula.estagiario.quantidadeHorasMes
        cargaHoraria = dadosRemuneracoes.matricula.estagiario.quantidadeHorasMes[0].intValue()
      }
    }
    
    remuneracao = dadosRemuneracoes.groupBy { el -> [ idMatricula : el.matricula.id, nomePessoa: el.matricula.pessoa.nome, pis: el.matricula.pessoa.pis, cpf: el.matricula.pessoa.cpf, codigoMatricula: formataCodigoMatricula(el.codigoMatricula)] }.collect { k, v ->
      [
        anoBase        	: anoBase,
        anoInicial     	: anoInicial,
        anoFinal       	: anoFinal,
        nomePessoa     	: k.nomePessoa,
        codigoMatricula : k.codigoMatricula,
        cpf			 	: utils.formataCpf(k.cpf),
        pis			 	: formataPis(k.pis),
        cargaHoraria	: cargaHoraria,
        cargo          	: nomeCargo,
        secretaria     	: descricaoOrganograma,
        dataAdmissao   	: dataAdmissao,
        eventos        	: getEventos(v.collect { [id: it.id, competencia: it.competencia, tipoProcessamento: it.tipoProcessamento] }),
        /*totalEvento 	: getEventos(v.collect { [id: it.id, competencia: it.competencia, tipoProcessamento: it.tipoProcessamento] }).flatten().sum(0,{it.totalEvento}),*/
        totalizadores  	: getTotalizadores(anoBase, k.idMatricula.toInteger() )
      ]
    }
    if (!remuneracao.isEmpty()){
      imprimir "remuneracao: $remuneracao"
      listRemuneracoes.add(remuneracao)
    }
  }
  return listRemuneracoes
}


def getTotalizadores(anoBase, matriculaId) {
  String filter = "competencia >= '${anoBase}-01' and competencia <= '${anoBase}-12' and matricula.id = ${matriculaId}"
  if ( parmSomenteFolhasFechadas ) filter += " and dataFechamento is not null"
  def remuneracoes = fonteRemuneracoes.busca(criterio: filter, campos: "totalBruto, totalDesconto, valorLiquido, id, competencia")
  .groupBy { el -> [competencia: el.competencia] }.collect { k, v -> [v] }.flatten()
  
  def totalizadores = []
  
  Object totalizadorSalario = [nome: 'Salário']
  Object totalizadorProventos = [nome: 'Proventos']
  Object totalizadorDescontos = [nome: 'Descontos']
  Object totalizadorLiquido = [nome: 'Líquido']
  Object totalizadorBaseInss = [nome: 'Base INSS']
  Object totalizadorBaseInss13 = [nome: 'Base INSS 13º']
  Object totalizadorBaseFundoPrevidencia = [nome: 'Base Fundo Prev.']
  Object totalizadorBaseFundoPrevidencia13 = [nome: 'Base Fundo Prev. 13º']
  Object totalizadorBaseIrrf = [nome: 'Base IRRF']
  Object totalizadorBaseIrrfFerias = [nome: 'Base IRRF Férias']
  Object totalizadorBaseIrrf13 = [nome: 'Base IRRF 13º']
  Object totalizadorBaseFgts = [nome: 'Base FGTS']
  Object totalizadorBaseFgts13 = [nome: 'Base FGTS 13º']
  
  for (int mes = 1; mes <= 12; mes++) {
    totalizadorSalario[getNomeMes(mes)] = getSalarioHistorico(matriculaId,anoBase, mes)
    totalizadorProventos[getNomeMes(mes)] = getTotalizadorMes(remuneracoes, mes, 'totalBruto')
    totalizadorDescontos[getNomeMes(mes)] = getTotalizadorMes(remuneracoes, mes, 'totalDesconto')
    totalizadorLiquido[getNomeMes(mes)] = getTotalizadorMes(remuneracoes, mes, 'valorLiquido')
    totalizadorBaseInss[getNomeMes(mes)] = getBases(remuneracoes, mes, 'INSS')
    totalizadorBaseInss13[getNomeMes(mes)] = getBases(remuneracoes, mes, 'INSS13')
    totalizadorBaseFundoPrevidencia[getNomeMes(mes)] = getBases(remuneracoes, mes, 'FUNDOPREV')
    totalizadorBaseFundoPrevidencia13[getNomeMes(mes)] = getBases(remuneracoes, mes, 'FUNDPREV13')
    totalizadorBaseIrrf[getNomeMes(mes)] = getBases(remuneracoes, mes, 'IRRF')
    totalizadorBaseIrrfFerias[getNomeMes(mes)] = getBases(remuneracoes, mes, 'IRRFFER')
    totalizadorBaseIrrf13[getNomeMes(mes)] = getBases(remuneracoes, mes, 'IRRF13')
    totalizadorBaseFgts[getNomeMes(mes)] = getBases(remuneracoes, mes, 'FGTS')
    totalizadorBaseFgts13[getNomeMes(mes)] = getBases(remuneracoes, mes, 'FGTS13')
  }
  totalizadores.push(totalizadorSalario)
  totalizadores.push(totalizadorProventos)
  totalizadores.push(totalizadorDescontos)
  totalizadores.push(totalizadorLiquido)
  totalizadores.push(totalizadorBaseInss)
  totalizadores.push(totalizadorBaseInss13)
  totalizadores.push(totalizadorBaseFundoPrevidencia)
  totalizadores.push(totalizadorBaseFundoPrevidencia13)
  totalizadores.push(totalizadorBaseIrrf)
  totalizadores.push(totalizadorBaseIrrfFerias)
  totalizadores.push(totalizadorBaseIrrf13)
  totalizadores.push(totalizadorBaseFgts)
  totalizadores.push(totalizadorBaseFgts13)
  return totalizadores
}


def getBases(remuneracoes, mes, String sigla ) {
  def folhas = remuneracoes.findAll{ r -> Datas.mes(competenciaParaData(r.competencia)).toInteger() == mes.toInteger() }.collect{ it.id }
  BigDecimal valorTotalBase = 0
  for ( folha in folhas ){
    def filter = "base.sigla = '${sigla}'"    
    def base = fonteRemuneracoes.buscaComposicoesBasesFolha(criterio: filter, campos: "valor", parametros:["idFolha":folha]).sum(0, { it.valor } )
    valorTotalBase = valorTotalBase + base
  }
  return valorTotalBase
}


def getSalarioHistorico(matriculaId, ano, mes ) {
  def filter = "id = ${matriculaId} or origem.id = ${matriculaId}"
  def params = [ "inicioVigencia": "${ano}-${mes.toString().padLeft(2,'0')}-${ultimoDiaDoMes(ano,mes)}T23:59:59" ]
  def matricula = fonteHistoricoMatricula.buscaHistoricoMatricula(primeiro: true, criterio: filter ,campos: "rendimentoMensal, inicioVigencia, rescisao(data)", parametros: params )
  
  mesAno = mes.toString() + ano.toString()
  dataRescisao = matricula.rescisao.data.formatar("MMyyyy").toInteger() != 11800 ? matricula.rescisao.data.formatar("MMyyyy") : 122999
  
  imprimir "Mês e Ano: " + mesAno.toInteger()
  imprimir "Rescisão: " + dataRescisao.toInteger()
  
  if ( matricula ) {
    if (mesAno.toInteger() <= dataRescisao.toInteger()) {
      return matricula.rendimentoMensal
    }
  }
  return 0
}


def getTotalizadorMes(valores, int m, String tipo) {
  def valor = valores
  .findAll { v -> Datas.mes(competenciaParaData(v.competencia)).toInteger().equals(m) }
  .groupBy { el -> [competencia: el.competencia] }
  .collect { k, v -> v.collect { it."${tipo}" }.sum() }
  if (valor.size() > 0) {
    return valor.get(0)
  }
  return 0
}


def formataCodigoMatricula(Object o) {
  String codigoFormatado = o.numero.toString()
  if (o.contrato != null) codigoFormatado = codigoFormatado + "/" + o.contrato.toString()
  return codigoFormatado
}

def getEventos(List<Object> folhas) {
  def listaFolhas = []
  for (folha in folhas) {
    def eventos = fonteRemuneracoes.buscaEventosDaFolha(campos: "valorCalculado, valorReferencia, codigoEvento, descricaoEvento, tipo, replicado", ordenacao: "configuracao.codigo desc", parametros: ["idFolha": folha.id])
    if ( parmSomenteEventosComprovante ) eventos = eventos.findAll{ e -> eventosComprovante.contains(e.codigoEvento) }
    if ( !parmMostrarEventosInformativos ) eventos = eventos.findAll{ e -> ['VENCIMENTO','DESCONTO'].contains(e.tipo) }
    if ( !parmEventosDeReplica ) eventos = eventos.findAll{ e -> !e.replicado }
    eventos.each { e ->
      imprimir "----------"
      imprimir "Evento: " + e.codigoEvento
      imprimir "Valor: " + e.valorCalculado
      imprimir "Replicado? " + e.replicado
      listaFolhas.push([
        competencia    : folha.competencia,
        eventoCodigo   : e.codigoEvento.toString(),
        eventoDescricao: e.descricaoEvento,
        eventoTipo     : getTipoEvento(e.tipo),
        valorCalculado : e.valorCalculado,
        replicado      : e.replicado,
        valorReferencia: e.valorReferencia,
        tipoProcessamento: folha.tipoProcessamento
      ])
    }
  }
  
  listaFolhas.sort{ it.eventoTipo }.reverse().groupBy { el -> [eventoCodigo: el.eventoCodigo, eventoDescricao: el.eventoDescricao, eventoTipo: el.eventoTipo] }.collect { k, v ->
    [
      eventoCodigo   : k.eventoCodigo,
      eventoDescricao: k.eventoDescricao,
      eventoTipo     : k.eventoTipo,
      janeiro        : getValorMes(v, 1),
      janeiroRef     : getValorRef(v, 1),
      fevereiro      : getValorMes(v, 2),
      fevereiroRef   : getValorRef(v, 2),
      marco          : getValorMes(v, 3),
      marcoRef       : getValorRef(v, 3),
      abril          : getValorMes(v, 4),
      abrilRef       : getValorRef(v, 4),
      maio           : getValorMes(v, 5),
      maioRef        : getValorRef(v, 5),
      junho          : getValorMes(v, 6),
      junhoRef       : getValorRef(v, 6),
      julho          : getValorMes(v, 7),
      julhoRef       : getValorRef(v, 7),
      agosto         : getValorMes(v, 8),
      agostoRef      : getValorRef(v, 8),
      setembro       : getValorMes(v, 9),
      setembroRef    : getValorRef(v, 9),
      outubro        : getValorMes(v, 10),
      outubroRef     : getValorRef(v, 10),
      novembro       : getValorMes(v, 11),
      novembroRef    : getValorRef(v, 11),
      dezembro       : getValorMes(v, 12),
      dezembroRef    : getValorRef(v, 12),
      decimo	       : getValorDecimo(v),
      decimoRef      : getValorMes(v, 1) + getValorMes(v, 2) + getValorMes(v, 3) + getValorMes(v, 4) + getValorMes(v, 5) + getValorMes(v, 6) + getValorMes(v, 7) + getValorMes(v, 8) + getValorMes(v, 9) + getValorMes(v, 10) + getValorMes(v, 11) + getValorMes(v, 12), //getValorDecimoRef(v),
      totalEvento 	: 0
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
      def valoresDecimo = [
        mes    : Datas.mes(competenciaParaData(valores[0].competencia)),
        nomeMes: 'DECIMO',
        valor  : decimo
      ]
    }
  }
  return decimo
}


def getValorDecimoRef(valores) {
  def decimoRef = 0.0
  for(valor in valores) {
    if(valor.tipoProcessamento == "DECIMO_TERCEIRO_SALARIO") {
      decimoRef += valor.valorReferencia
      def valoresDecimo = [
        mes    : Datas.mes(competenciaParaData(valores[0].competencia)),
        nomeMes: 'DECIMO',
        valor  : decimoRef
      ]
    }
  }
  return decimoRef
}


def getValorMes(c, long mes) {
  def valores = c.collect { it }.groupBy { el -> [competencia: el.competencia] }. collect { key, value ->
    [
      mes    : Datas.mes(competenciaParaData(key.competencia)),
      nomeMes: getNomeMes(Datas.mes(competenciaParaData(key.competencia))),
      valor  : value.collect { it.valorCalculado }.sum()
    ]
  }
  def valorMes = valores.find { el -> el.mes.equals(mes.toInteger()) }
  if (valorMes) return valorMes.valor
  return 0
}


def getValorRef(c, long mes) {
  def valores = c.collect { it }.groupBy { el -> [competencia: el.competencia] }. collect { key, value ->
    [
      mes    : Datas.mes(competenciaParaData(key.competencia)),
      nomeMes: getNomeMes(Datas.mes(competenciaParaData(key.competencia))),
      valor  : value.collect { it.valorReferencia }.sum()
    ]
  }
  def valorMes = valores.find { el -> el.mes.equals(mes.toInteger()) }
  if (valorMes) return valorMes.valor
  return 0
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
  data = Datas.data(ano.toInteger(), mes.toInteger(), 1)
  Calendar calendar = Calendar.getInstance()
  calendar.set(Datas.ano(data), (Datas.mes(data) -1 )  , 1 )
  return calendar.getActualMaximum(Calendar.DATE)
}


def formataPis(value) {
  try {
    return value.replaceAll(/(\d{3}).*(\d{5}).*(\d{2}).*(\d{1})/) { tudo, grupo1, grupo2, grupo3, grupo4 -> "$grupo1.$grupo2.$grupo3-$grupo4" }
  } catch (ignore) {
    return ''
  }
}

retornar fonte
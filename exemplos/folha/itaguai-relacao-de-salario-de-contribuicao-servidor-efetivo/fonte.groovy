UtilParam = importar('utilitario_parametro')

def esquemaCompetencia = Esquema.objeto([
  dataRecolhimento : Esquema.caracter,
  valorRecolhido   : Esquema.numero
])

def esquemaAno = Esquema.objeto([
  ano       : Esquema.caracter,
  janeiro   : esquemaCompetencia,
  fevereiro : esquemaCompetencia,
  marco     : esquemaCompetencia,
  abril     : esquemaCompetencia,
  maio      : esquemaCompetencia,
  junho     : esquemaCompetencia,
  julho     : esquemaCompetencia,
  agosto    : esquemaCompetencia,
  setembro  : esquemaCompetencia,
  outubro   : esquemaCompetencia,
  novembro  : esquemaCompetencia,
  dezembro  : esquemaCompetencia,
  salario13	: esquemaCompetencia
])

esquema = [
  dataNascimento	  : Esquema.caracter,
  nomeMae			  : Esquema.caracter,
  nomePai			  : Esquema.caracter,
  cidadeEdata         : Esquema.caracter,
  anoBase             : Esquema.numero,
  competencia         : Esquema.caracter,
  nomePessoa          : Esquema.caracter,
  codigoMatricula     : Esquema.caracter,
  dataAdmissao        : Esquema.caracter,
  ctps                : Esquema.caracter,
  pis                 : Esquema.caracter,
  cpf                 : Esquema.caracter,
  dataDesligamento    : Esquema.caracter,
  codigoMatriculaInss : Esquema.caracter,
  nomeEntidade        : Esquema.caracter,
  enderecoEntidade    : Esquema.caracter,
  telefoneEntidade	  : Esquema.caracter,
  cnpj                : Esquema.caracter,
  grupo               : Esquema.caracter,
  ano1                : esquemaAno,
  ano2                : esquemaAno,
  ano3                : esquemaAno,
  ano4                : esquemaAno,
  ano5				  : esquemaAno,
  alteracoesSalariais : Esquema.lista(Esquema.objeto([
    salarioAnterior : Esquema.numero,
    salario         : Esquema.numero,
    dataAlteracao   : Esquema.caracter,
    motivo          : Esquema.caracter,
    percentual      : Esquema.numero
  ])),
  assinaturaResponsavel : Esquema.caracter,
  assinaturaDiretoriaRH	: Esquema.caracter,
  pageNum				: Esquema.caracter,
  pageTotal				: Esquema.caracter,
  certidaoTempoContr	: Esquema.caracter
]


fonte = Dados.dinamico.v2.novo(esquema)
fonteMatriculas = Dados.pessoal.v2.matriculas
fonteFolha = Dados.folha.v2.remuneracoes;
fonteEntidade = Dados.pessoal.v2.entidade
fonteManutencaoEstabelecimento = Dados.pessoal.v2.manutencaoEstabelecimento
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula
fonteTabelaAuxiliar = Dados.folha.v2.tabelaAuxiliar
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

//parametros
competencia = parametros.competencia.valor.toString()
def matriculaSelecao = parametros.matricula.selecionado
pResponsavelEmissao = parametros.pResponsavelEmissao.selecionado
pDiretoriaRH = parametros.pDiretoriaRH.selecionado
referenteCertidao = parametros.referenteCertidao_data.valor
referenteCertidao_data = parametros.referenteCertidao_data.valor

String identificadorTabelaAuxiliarRecolhimento = parametros.identificadorTabelaAuxiliarRecolhimento.selecionado

competenciaDate = localDateToDate(competencia)
competenciaLocalDate = UtilParam.retornaInicioFimMes(competencia).fim.format("yyyy-MM-dd'T'23:59:59")
competenciaFormat = UtilParam.retornaInicioFimMes(competencia).fim.format("yyyy-MM-dd")
matriculasPrevidenciaFederal = getPrevidenciaFederal(matriculaSelecao, competenciaLocalDate, competenciaFormat)

if (matriculasPrevidenciaFederal) {
  suspender("É necessário que tenha pelo menos um histórico para o Fundo de Previdência para que o relatório seja emitido para a(s) matrícula(s): " + matriculasPrevidenciaFederal.join(', '))
}

//Assinaturas
responsavelEmissao = fonteMatriculas.busca(criterio: "id = $pResponsavelEmissao", campos: "codigoMatricula(numero), pessoa(nome), funcionario(cargo(descricao))").collect{[matricula: it.codigoMatricula.numero, nome: it.pessoa.nome, cargo: it.funcionario.cargo.descricao]}[0]
diretorRH = fonteMatriculas.busca(criterio: "id = $pDiretoriaRH", campos: "codigoMatricula(numero), pessoa(nome), funcionario(cargo(descricao), cargoComissionado(id, descricao))").collect{[matricula: it.codigoMatricula.numero, nome: it.pessoa.nome, cargo: it.funcionario.cargo.descricao, nomeComissionado: it.funcionario.cargoComissionado.descricao, matriculaComissionado: it.funcionario.cargoComissionado.id]}[0]

//Dados da entidde
dadosEntidade = fonteEntidade.buscaEntidade(campos: "telefone(id, telefonePrincipal), email(id, emailPrincipal), endereco(logradouro(municipio(id, nome, codigoIbge, codigoSiafi, cep), tipoLogradouro(id, descricao, abreviatura), id, descricao, cep), bairro(municipio(id, nome, codigoIbge, codigoSiafi, cep), id, nome, zonaRural), id, cep, numero, complemento, descricao), id, sigla, nome, cnpj, nomeResponsavel").find()

dadosManutencaoEstabelecimento = fonteManutencaoEstabelecimento.busca(ordenacao: "inicioVigencia desc", campos: "inicioVigencia, encargosGeral(codigoMatriculaInss), encargosRgps").findAll()

def criterioTabelaAuxiliar = Criterio.onde('identificador').igual(identificadorTabelaAuxiliarRecolhimento)
tabelaRecolhimento = fonteTabelaAuxiliar.busca(campos: 'id, identificador, campos(valores, identificador)', criterio: criterioTabelaAuxiliar, primeiro: true)

imprimir 'tabelaRecolhimento: ' + JSON.escrever(tabelaRecolhimento)

String codigoMatriculaInss = ''
if (dadosManutencaoEstabelecimento.size() > 0) {
  codigoMatriculaInss = buscaTabelaVigenteNaCompetencia(competencia)?.encargosGeral?.codigoMatriculaInss
} else {
  suspender "Não foi localizado nenhum registro de manutenção de estabelecimento. Verifique em Configurando > Cálculo > Manutenções de estabelecimento"
}

String filtroMatriculas = "tipo = 'FUNCIONARIO'"
if (matriculaSelecao != null) {
  filtroMatriculas = filtroMatriculas + " and id = $matriculaSelecao"
}

imprimir "filtroMatriculas : $filtroMatriculas"

pageNum = 0;
matriculas = fonteMatriculas.busca(valorPadrao: false, criterio: filtroMatriculas, campos: "pessoa(nome, id, cpf, dataNascimento, sexo, pis, ctps, serieCtps, filiacao(nome, tipoFiliacao)), funcionario, dataInicioContrato, rendimentoMensal, rescisao(data), codigoMatricula(numero), id, situacao")

matriculas.each { matricula ->  
  def pessoa = matricula.pessoa
  
  if (matricula.rescisao?.data != null) {
    competenciaDate = localDateToDate(matricula.rescisao.data)
  }
  
  int anoInicioContrato = Datas.ano(matricula.dataInicioContrato)
  
  Double tempo = (Datas.ano(competenciaDate) - anoInicioContrato).plus(1) / 5
  
  int anosReduzir = ((((tempo - tempo.toInteger()) * 100) - 100) / 20).toInteger().abs()
  
  if (anosReduzir.equals(5)) anosReduzir = 0;
  
  int ano = anoInicioContrato - anosReduzir;
  
  int quantidadeGrupos = Math.ceil(Double.valueOf((Datas.ano(competenciaDate) - anoInicioContrato).plus(1) / 5)).toInteger()
  
  for (int grupo = 1; grupo <= quantidadeGrupos; grupo++) {
    pageNum++;
    
    /*
Incluir campo REFERENTE À CERTIDÃO DE TEMPO DE CONTRIBUIÇÃO Nº___________,DE ___/_/__
Incluir campo NOME DA MÃE;
Incluir campo DATA DE NASCIMENTO. Informação do cadastro de pessoa do funcionário;
*/
    
    Object registro = [
      cidadeEdata        : dadosEntidade?.endereco?.logradouro?.municipio.nome + ', ' + Datas.hoje().formatar('dd/MM/yyyy'),
      anoBase            : Datas.ano(competenciaDate),
      nomeSocial         : getNomeSocial(matricula.pessoa.id),
      nomePessoa         : nomeSocial ?: pessoa.nome,
      codigoMatricula    : matricula.codigoMatricula.numero,
      dataAdmissao       : Datas.formatar(matricula.dataInicioContrato, 'dd/MM/yyyy'),
      ctps               : getCtps(pessoa.ctps, pessoa.serieCtps),
      pis                : formataPis(pessoa.pis) == null ? '' : formataPis(pessoa.pis),
      cpf                : formataCpf(pessoa.cpf),
      dataDesligamento   : getDataDesligamento(matricula.situacao, matricula?.rescisao?.data),
      codigoMatriculaInss: codigoMatriculaInss == null ? '' : codigoMatriculaInss,
      nomeEntidade       : dadosEntidade.nome,
      enderecoEntidade   : getEndereco(dadosEntidade.endereco),
      cnpj               : formataCnpj(dadosEntidade.cnpj),
      telefoneEntidade	 : dadosEntidade.telefone.telefonePrincipal ? "TEL. ${formatarTelefone(dadosEntidade.telefone.telefonePrincipal)}" : "",
      grupo              : grupo.toString(),
      //grupos             : getAnos(matricula.id, Datas.ano(matricula.dataInicioContrato), Datas.ano(competenciaDate))
      ano1               : getMeses(ano, matricula.id),
      ano2               : getMeses(ano.plus(1), matricula.id),
      ano3               : getMeses(ano.plus(2), matricula.id),
      ano4               : getMeses(ano.plus(3), matricula.id),
      ano5               : getMeses(ano.plus(4), matricula.id),
      //alteracoesSalariais: getHistoricosSalariais(matricula.id, ano),
      dataNascimento	 : pessoa.dataNascimento.format("dd/MM/yyyy"),
      nomeMae			 : getFiliacao(pessoa.filiacao, "MAE"),
      nomePai			 : getFiliacao(pessoa.filiacao, "PAI"),
      pageNum			 : pageNum,
      pageTotal			 : quantidadeGrupos,
      assinaturaResponsavel	: [responsavelEmissao.nome, responsavelEmissao.cargo, responsavelEmissao.matricula].findAll{it?:false}.join(' / '),
      assinaturaDiretoriaRH : [diretorRH.nome, (diretorRH.nomeComissionado?:diretorRH.cargo), (diretorRH.matriculaComissionado?:diretorRH.matricula)].findAll{it?:false}.join('<br>'),
      certidaoTempoContr	: "${referenteCertidao}, DE ${referenteCertidao_data.formatar("dd/MM/yyyy")}",
    ]
    
    
    imprimir "registro à ser enviado: " + JSON.escrever(registro)
    
    fonte.inserirLinha(registro)
    
    ano = ano.plus(5).toInteger();
    
  }
}

def getPrevidenciaFederal(matriculaId, competenciaUltimoDia, competenciaFormat) { 
  
  setPrevidenciaFederal = [].toSet()
  setValidas = [].toSet()
  mapaPrevidencia = [:]
  armazenarProximo = true
  
  camposHist = "id, inicioVigencia, origem(id), codigoMatricula(numero, contrato), pessoa(nome), funcionario(previdenciaFederal, previdencias(tipo))" 
  def criterioHistorico = "inicioVigencia <= \"$competenciaUltimoDia\""
  
  if (matriculaId) {
    criterioHistorico += " and (origem.id in ($matriculaId) or id in ($matriculaId))"
  }
  
  //imprimir criterioHistorico
  
  fonteHistoricoMatricula.buscaHistoricoMatricula(ordenacao: "inicioVigencia asc, id asc, origem.id asc", campos: camposHist, criterio: criterioHistorico).each {
    
    if (it.funcionario.previdencias.tipo && it.funcionario.previdencias.tipo.intersect(["ESTADUAL", "FUNDO_PREVIDENCIA", "FUNDO_FINANCEIRO"])) {
      setValidas << it.codigoMatricula.numero
    } else if (it.funcionario.previdenciaFederal) {
      setPrevidenciaFederal << it.codigoMatricula.numero
    } 
    
    //imprimir it
    
    def chave = it.origem?.id?.toInteger() ?: it.id.toInteger()
    //imprimir 'chave: ' + chave
    
    if(mapaPrevidencia[chave] && it.funcionario.previdenciaFederal){
      //imprimir 'entrou'     
      mapaPrevidencia[chave].listaVigencias[-1].dataFim = (it.inicioVigencia - 1.dia).format("yyyy-MM-dd")
      armazenarProximo = true
    }
    
    if (it.funcionario.previdencias.tipo && it.funcionario.previdencias.tipo.intersect(["ESTADUAL", "FUNDO_PREVIDENCIA", "FUNDO_FINANCEIRO"]) && armazenarProximo) {
      def listMapa = [
        dataInicio: it.inicioVigencia.format("yyyy-MM-dd"),
        dataFim: competenciaFormat,
      ]
      
      if (!mapaPrevidencia[chave]) {
        mapaPrevidencia[chave] = [     
          listaVigencias: [listMapa]
        ]
      } else {
        mapaPrevidencia[chave].listaVigencias << listMapa
      }
      
      armazenarProximo = false
    }
    //imprimir mapaPrevidencia
  }
  return setPrevidenciaFederal.minus(setValidas)
}

def getAnos(long idMatricula, int primeiroAno, int ultimoano) {
  List dadosAnos = []
  for (int ano = primeiroAno; ano <= ultimoano; ano++) {
    dadosAnos.push(getMeses(ano, idMatricula))
  }
  return dadosAnos
}

def getDataDesligamento(s, d) {
  if (!['DEMITIDO', 'APOSENTADO'].contains(s)) return ''
  try {
    return Datas.formatar(d, 'dd/MM/yyyy')
  } catch (ignore) {
    return ""
  }
}

def getEndereco(e) {
  if (e == null || !e) return ''
  try {
    return "Rua $e.logradouro.descricao - $e.bairro.nome - $e.logradouro.municipio.nome - $e.numero - $e.cep"
  } catch (ignore) {
    return ""
  }
}

def formataPis(value) {
  try {
    return value.replaceAll(/(\d{3}).*(\d{5}).*(\d{2}).*(\d{1})/) { tudo, grupo1, grupo2, grupo3, grupo4 -> "$grupo1.$grupo2.$grupo3-$grupo4" }
  } catch (ignore) {
    return value
  }
}

def formataCpf(value) {
  try {
    return value.replaceAll(/(\d{3}).*(\d{3}).*(\d{3}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4 -> "$grupo1.$grupo2.$grupo3-$grupo4" }
  } catch (ignore) {
    return value
  }
}

def formataCnpj(value) {
  try {
    return value.replaceAll(
      /([A-Za-z0-9]{2}).*([A-Za-z0-9]{3}).*([A-Za-z0-9]{3}).*([A-Za-z0-9]{4}).*(\d{2})/
    ) { tudo, grupo1, grupo2, grupo3, grupo4, grupo5 ->
      "$grupo1.$grupo2.$grupo3/$grupo4-$grupo5"
    }
  } catch(ignore) {
    return value
  }
}

def getCtps(numero = '', serie = '') {
  if (numero == null) return ''
  return "$numero$serie"
}

def getMeses(ano, idMatricula) {
  valores = [ano: ano.toString(), janeiro: 0, fevereiro: 0, marco: 0, abril: 0, maio: 0, junho: 0, julho: 0, agosto: 0, setembro: 0, outubro: 0, novembro: 0, dezembro: 0, salario13:[:]]
  for (int mes = 1; mes <= 12; mes++) {
    //imprimir "Buscando dados de $mes/$ano"
    String cpt = Datas.data(ano, mes, 1).formatar('yyyy-MM-dd')
    String pCompetencia = Datas.data(ano, mes, 1).format('yyyy-MM')
    competenciaDataFinalAux = UtilParam.retornaInicioFimMes(pCompetencia).fim
    pCompetencia = competenciaDataFinalAux.format('yyyy-MM')
    
    valores[getNomeMes(mes)] = [
      "valorRecolhido": getValorMes(pCompetencia, idMatricula),
      "dataRecolhimento": getDataRecolhimento(cpt)
    ]
    
    valores["salario13"] = [
      "valorRecolhido": getValorMes_13Salario(pCompetencia, idMatricula) + (valores["salario13"]?.valorRecolhido?:0),
      "dataRecolhimento": Datas.data(ano,12,31)
    ]
  }

  return valores
}

def getValorMes(comp, idMatricula) {
  //BigDecimal tetoInss = buscaValorTetoInss(comp.take(7))
  parametrosFolha = ["vigenciaHistoricaSelecao": competenciaLocalDate]
  
  def dataAux = mapaPrevidencia[idMatricula.toInteger()]?.listaVigencias?.last()?.dataFim
  if (!dataAux) return 0 
  
  def ano = dataAux.substring(0, 4).toInteger()
  def mes = dataAux.substring(5, 7).toInteger()
  def dia = dataAux.substring(8, 10).toInteger()
  
  def dataFinalUltimaVigencia = Datas.data(ano, mes, dia).formatar('yyyy-MM-dd')
  
  
  String filtroFolha = "matricula.id = $idMatricula and competencia = '${comp.take(7)}'"
  
  if(mapaPrevidencia[idMatricula.toInteger()]){
    def listaFiltrosPagamento = []
    
    mapaPrevidencia[idMatricula.toInteger()].listaVigencias.each { lista ->
      def inicio = lista.dataInicio.toString()
      def fim = lista.dataFim.toString()
      
      if(fim != ''){
        listaFiltrosPagamento << "(dataPagamento >= ${inicio} and dataPagamento <= ${fim})"
      } else {
        listaFiltrosPagamento << "(dataPagamento >= ${inicio})"
      }
    }
    
    // Só adiciona o bloco AND se houver filtros de pagamento gerados
    if (listaFiltrosPagamento) {
      filtroFolha += " and (" + listaFiltrosPagamento.join(" or ") + ")"
    }
  }
  
  BigDecimal basePrevMensal = 0.0;
  BigDecimal basePrevFerias = 0.0;
  
  //PEGANDO BASES DE PREVIDÊNCIA MENSAL
  def folhasEncontradas = fonteFolha.busca(criterio: filtroFolha + " and tipoProcessamento in ('MENSAL','RESCISAO')", campos: "id", parametros:parametrosFolha)
  folhasEncontradas.each { folha ->
    def classificacoesDesejadas = [
      'PREV_ESTADUAL',
      'PREV_ESTADUAL_FERIAS',
      'FUNDO_PREVIDENCIA',
      'FUNDO_PREVIDENCIA_FERIAS'
    ]
    
    // Filtra apenas as bases de previdência
    def filtroBases = "base.classificacao in ('" + classificacoesDesejadas.join("','") + "')"
    
    // Busca os valores das bases para a folha específica
    def bases = fonteFolha.buscaComposicoesBasesFolha(parametros: [idFolha: folha.id], criterio: filtroBases, campos: "valor")
    
    bases.each{b ->
      if(b.classificacaoBaseCalculo in ["PREV_ESTADUAL_FERIAS","FUNDO_PREVIDENCIA_FERIAS"]){
        basePrevFerias += b.valor
      }else{
        basePrevMensal += b.valor
      }
    }
  }
  
  //PEGANDO BASES DE FÉRIAS
  if(basePrevFerias == 0){
    folhasEncontradas = fonteFolha.busca(criterio: filtroFolha + " and tipoProcessamento in ('FERIAS')", campos: "id", parametros:parametrosFolha)
    folhasEncontradas.each { folha ->
      def classificacoesDesejadas = [
        'PREV_ESTADUAL_FERIAS',
        'FUNDO_PREVIDENCIA_FERIAS'
      ]
      
      // Filtra apenas as bases de previdência
      def filtroBases = "base.classificacao in ('" + classificacoesDesejadas.join("','") + "')"
      
      // Busca os valores das bases para a folha específica
      def bases = fonteFolha.buscaComposicoesBasesFolha(parametros: [idFolha: folha.id], criterio: filtroBases, campos: "valor")
      
      basePrevFerias += (bases.collect{it.valor}.sum()?:0.0)
    }
  }

  basePrevMensal_usarEvento = (basePrevMensal == 0)
  basePrevFerias_usarEvento = (basePrevFerias == 0)
  
  //se não foi encontrado nada buscando pelas classificações tenho que pegar da fonte de remunerações usando os eventos que compoem base de previdência
  se(basePrevMensal_usarEvento || basePrevFerias_usarEvento){
    //BUSCANDO EVENTOS QUE COMPOEM BASE PARA "FUNDO PREVIDENCIA" OU "PREVIDENCIA ESTADUAL"
    configEventosQueCompoemBasePrev = Dados.folha.v1.configuracaoEvento.busca(campos: "id, compoemBases.descricao").findAll{
      ["FUNDO PREVIDENCIA",
       "PREVIDENCIA ESTADUAL"].intersect(it.compoemBases.collect{cp -> cp.descricao}).size() > 0
    }.collect{it.id}
    //BUSCANDO EVENTOS QUE COMPOEM BASE PARA "FUNDO PREVIDENCIA DE FERIAS" OU "PREVIDENCIA ESTADUAL DE FERIAS"
    configEventosQueCompoemBasePrev_ferias = Dados.folha.v1.configuracaoEvento.busca(campos: "id, compoemBases.descricao").findAll{
      ["FUNDO PREVIDENCIA DE FERIAS",
       "PREVIDENCIA ESTADUAL DE FERIAS"].intersect(it.compoemBases.collect{cp -> cp.descricao}).size() > 0
    }.collect{it.id}
    
    //BUSCANDO REMUNERAÇÕES DE MENSAL E RESCISÃO COM ESTES EVENTOS
    camposRCE = "eventos(valorCalculado, configuracaoEventoId)"
    criterioRCE = "matricula.id = $idMatricula and competencia = '${comp.take(7)}' and tipoProcessamento in ('MENSAL', 'RESCISAO')"
    dadosRCE = fonteFolha.buscaComEventos(campos:camposRCE, criterio:criterioRCE, parametros:parametrosFolha)
    
    dadosRCE.each{ irce ->
      irce.eventos.each{ev ->
        if(basePrevMensal_usarEvento && ev.configuracaoEventoId in configEventosQueCompoemBasePrev){
          basePrevMensal += ev.valorCalculado
        }
        if(basePrevFerias_usarEvento && ev.configuracaoEventoId in configEventosQueCompoemBasePrev_ferias){
          basePrevFerias += ev.valorCalculado
        }
      }
    }
    
    se(basePrevFerias_usarEvento && basePrevFerias == 0){
      //BUSCANDO REMUNERAÇÕES DE FÉRIAS COM ESTES EVENTOS
      camposRCE = "eventos(valorCalculado, configuracaoEventoId)"
      criterioRCE = "matricula.id = $idMatricula and competencia = '${comp.take(7)}' and tipoProcessamento in ('FERIAS')"
      dadosRCE = fonteFolha.buscaComEventos(campos:camposRCE, criterio:criterioRCE, parametros:parametrosFolha)
      
      dadosRCE.each{ irce ->
        irce.eventos.each{ev ->
          if(ev.configuracaoEventoId in configEventosQueCompoemBasePrev_ferias){
            basePrevFerias += ev.valorCalculado
          }
        }
      }
    }
  }
  
  baseTotal = basePrevMensal + basePrevFerias
  baseTotal = Numeros.arredonda(baseTotal, 2)
  
  return baseTotal// > tetoInss ? tetoInss : baseTotal
}

def getValorMes_13Salario(comp, idMatricula) {
  //BigDecimal tetoInss = buscaValorTetoInss(comp.take(7))
  parametrosFolha = ["vigenciaHistoricaSelecao": competenciaLocalDate]
  
  def dataAux = mapaPrevidencia[idMatricula.toInteger()]?.listaVigencias?.last()?.dataFim
  if (!dataAux) return 0 
  
  def ano = dataAux.substring(0, 4).toInteger()
  def mes = dataAux.substring(5, 7).toInteger()
  def dia = dataAux.substring(8, 10).toInteger()
  
  def dataFinalUltimaVigencia = Datas.data(ano, mes, dia).formatar('yyyy-MM-dd')
  
  
  String filtroFolha = "matricula.id = $idMatricula and competencia = '${comp.take(7)}'"
  
  if(mapaPrevidencia[idMatricula.toInteger()]){
    def listaFiltrosPagamento = []
    
    mapaPrevidencia[idMatricula.toInteger()].listaVigencias.each { lista ->
      def inicio = lista.dataInicio.toString()
      def fim = lista.dataFim.toString()
      
      if(fim != ''){
        listaFiltrosPagamento << "(dataPagamento >= ${inicio} and dataPagamento <= ${fim})"
      } else {
        listaFiltrosPagamento << "(dataPagamento >= ${inicio})"
      }
    }
    
    // Só adiciona o bloco AND se houver filtros de pagamento gerados
    if (listaFiltrosPagamento) {
      filtroFolha += " and (" + listaFiltrosPagamento.join(" or ") + ")"
    }
  }
  
  BigDecimal basePrev13Salario = 0.0;
  
  //PEGANDO BASES DE PREVIDÊNCIA DE 13º SALÁRIO
  filtroFolha += " and tipoProcessamento in ('MENSAL','RESCISAO','DECIMO_TERCEIRO_SALARIO') and subTipoProcessamento in ('INTEGRAL', 'COMPLEMENTAR')"
  def folhasEncontradas = fonteFolha.busca(campos: "id", criterio:filtroFolha, parametros:parametrosFolha)
  folhasEncontradas.each { folha ->
    def classificacoesDesejadas = [
      'PREV_ESTADUAL_13_SALARIO',
      'FUNDO_PREVIDENCIA_13_SALARIO',
    ]
    
    // Filtra apenas as bases de previdência
    def filtroBases = "base.classificacao in ('" + classificacoesDesejadas.join("','") + "')"
    
    // Busca os valores das bases para a folha específica
    def bases = fonteFolha.buscaComposicoesBasesFolha(parametros: [idFolha: folha.id], criterio: filtroBases, campos: "valor")
    
    basePrev13Salario += (bases.sum{it.valor}?:0);
  }
  
  //se não foi encontrado nada buscando pelas classificações tenho que pegar da fonte de remunerações usando os eventos que compoem base de previdência
  se(basePrev13Salario == 0){
    //BUSCANDO EVENTOS QUE COMPOEM BASE PARA "FUNDO PREVIDENCIA 13 SALARIO" OU "PREVIDENCIA ESTADUAL 13 SALARIO"
    configEventosQueCompoemBasePrev = Dados.folha.v1.configuracaoEvento.busca(campos: "id, compoemBases.descricao").findAll{
      ["FUNDO PREVIDENCIA 13 SALARIO",
       "PREVIDENCIA ESTADUAL 13 SALARIO"].intersect(it.compoemBases.collect{cp -> cp.descricao}).size() > 0
    }.collect{it.id}
    
    
    dadosRCE = fonteFolha.buscaComEventos(campos:"eventos(valorCalculado, configuracaoEventoId)", criterio:filtroFolha, parametros:parametrosFolha)
    
    dadosRCE.each{ irce ->
      irce.eventos.each{ev ->
        if(ev.configuracaoEventoId in configEventosQueCompoemBasePrev){
          basePrev13Salario += ev.valorCalculado
        }
      }
    }
  }
  
  baseTotal = Numeros.arredonda(basePrev13Salario, 2)
  
  return baseTotal// > tetoInss ? tetoInss : baseTotal
}

def getDataRecolhimento(competencia) {
  def identificadorCampoDataRecolhimento = parametros.identificadorCampoDataRecolhimento.selecionado.toString()
  def valoresDataRecolhimento = getValoresTabelaRecolhimento(identificadorCampoDataRecolhimento)
  def identificadorRegistro = getIdentificadorRegistroByCompetencia(competencia)
  
  for (valor in valoresDataRecolhimento) {
    if (valor.registro.identificador == identificadorRegistro) {
      def date = Date.parse("yyyy-MM-dd", valor.valor)
      return date.format("dd/MM/yyyy")
    }
  }
}

def getIdentificadorRegistroByCompetencia(competencia) {
  def identificadorCampoCompetenciaRecolhimento = parametros.identificadorCampoCompetenciaRecolhimento.selecionado.toString()
  def valoresCompetenciaRecolhimento = getValoresTabelaRecolhimento(identificadorCampoCompetenciaRecolhimento)
  
  for (valor in valoresCompetenciaRecolhimento) {
    if (valor.valor == competencia) {
      return valor.registro.identificador
    }
  }
}

def getValoresTabelaRecolhimento(identificadorCampo) {
  for (campo in tabelaRecolhimento.campos) {
    if (campo.identificador == identificadorCampo) {
      return campo.valores
    }
  }
}

def getNomeMes(int mes) {
  meses = [
    1 : 'janeiro',
    2 : 'fevereiro',
    3 : 'marco',
    4 : 'abril',
    5 : 'maio',
    6 : 'junho',
    7 : 'julho',
    8 : 'agosto',
    9 : 'setembro',
    10: 'outubro',
    11: 'novembro',
    12: 'dezembro'
  ]
  return meses[mes]
}

def localDateToDate(dataLocal) {
  
  if (dataLocal instanceof Date) return dataLocal
  
  def dataString = dataLocal.toString();
  //imprimir "Data local : $dataString"
  def data;
  dataString = dataString.replaceAll(/\W/, '')
  if (dataString.length() > 8) dataString = dataString.take(8)
  if (dataString.length().equals(6)) dataString += '01'
  try {
    dataString.replaceAll(/(\d{4}).*(\d{2}).*(\d{2})/) { tudo, ano, mes, dia -> data = Datas.data(ano.toInteger(), mes.toInteger(), dia.toInteger()) }
    return data
  } catch (ignore) {
    suspender 'O valor ${valor} não pode ser convertido para uma data válida'
  }
}

def getHistoricosSalariais(long matriculaId, int anoInicio) {
  int anoFinal = anoInicio.plus(3).toInteger()
  imprimir "Verificando alterações salariais de $anoInicio até $anoFinal"
  String filtroHistoricoMatricula = "id = $matriculaId or origem.id = $matriculaId"
  //imprimir "filtroHistoricoMatricula : $filtroHistoricoMatricula"
  dadosHistoricoMatricula = fonteHistoricoMatricula.buscaHistoricoMatricula(criterio: filtroHistoricoMatricula, campos: "motivoAlteracaoSalario.descricao, inicioVigencia, funcionario(salarioAlterado), rendimentoMensal")
  .collect { h ->
    [
      inicioVigencia : h.inicioVigencia,
      salarioAlterado: h.funcionario.salarioAlterado,
      motivo         : h?.motivoAlteracaoSalario?.descricao,
      salario        : h.rendimentoMensal
    ]
  }.sort { it.inicioVigencia }
  alteracoesSalariais = []
  
  dadosHistoricoMatricula.eachWithIndex { h, i ->
    if (i > 0) {
      if (h.salario != salarioAnterior) {
        alteracoesSalariais.push([
          inicioVigencia : h.inicioVigencia,
          salarioAnterior: salarioAnterior,
          salario        : h.salario,
          dataAlteracao  : Datas.formatar(localDateToDate(h.inicioVigencia), 'dd/MM/yyyy'),
          motivo         : isNull(h.motivo, 'Sem motivo informado'),
          percentual     : calculaPercentual(salarioAnterior, h.salario)
        ])
      }
    }
    salarioAnterior = h.salario
  }
  
  alteracoesSalariais = alteracoesSalariais.findAll { h -> localDateToDate(h.inicioVigencia) >= Datas.data(anoInicio, 1, 1) && localDateToDate(h.inicioVigencia) <= Datas.data(anoFinal, 12, 31) }
  
  if (alteracoesSalariais.size() < 6) {
    for (int i = alteracoesSalariais.size(); i <= 6; i++) {
      alteracoesSalariais.push([
        salarioAnterior: 0,
        salario        : 0,
        dataAlteracao  : '',
        motivo         : '',
        percentual     : 0
      ])
    }
  }
  return alteracoesSalariais
}

static def isNull(valorTeste, valorSenao) {
  if (!valorTeste) return valorSenao;
  if (valorTeste == null) return valorSenao;
  if (valorTeste == '') return valorSenao;
  return valorTeste
}

def calculaPercentual(anterior, novo) {
  try {
    def valor = Numeros.arredonda(((novo / anterior) * 100) - 100, 2)
    return valor
  } catch (ignore) {
    return 0
  }
}

def buscaTabelaVigenteNaCompetencia(String competencia) {
  return dadosManutencaoEstabelecimento.find { el -> localDateToDate(el.inicioVigencia) <= localDateToDate(competencia) }
}

def buscaValorTetoInss(String competencia) {
  def tabelaVigenteCompetencia = buscaTabelaVigenteNaCompetencia(competencia)
  
  if (tabelaVigenteCompetencia == null) return 0;
  
  if (tabelaVigenteCompetencia.encargosRgps == null) return 0;
  return tabelaVigenteCompetencia.encargosRgps.tabelaContribuicaoSegurado.collect { it.valorInicial }.max()
}

def getFiliacao(pListaFiliacoes, pTipoFiliacao) {
  if (pListaFiliacoes) {
    return pListaFiliacoes.findAll { it.tipoFiliacao.equals(pTipoFiliacao) }?.nome[0]
  }
  return ""
}
def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

def formatarTelefone(String telefone){
  telefone_retornado = telefone
  
  if(telefone.size() == 11){
    telefone_retornado = "(${telefone.take(2)}) ${telefone.drop(2).take(5)}-${telefone.drop(7).take(4)}"
  }
  if(telefone.size() == 10){
    telefone_retornado = "(${telefone.take(2)}) ${telefone.drop(2).take(4)}-${telefone.drop(6).take(4)}"
  }
  
  return telefone_retornado
}

retornar fonte
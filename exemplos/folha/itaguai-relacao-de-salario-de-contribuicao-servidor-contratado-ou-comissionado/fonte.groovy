utilParam = importar('utilitario_parametro')

esquemaCompetencia = Esquema.objeto([
  dataRecolhimento : Esquema.caracter,
  valorRecolhido   : Esquema.numero
])

esquemaAno = Esquema.objeto([
  ano      : Esquema.caracter,
  janeiro  : esquemaCompetencia,
  fevereiro: esquemaCompetencia,
  marco    : esquemaCompetencia,
  abril    : esquemaCompetencia,
  maio     : esquemaCompetencia,
  junho    : esquemaCompetencia,
  julho    : esquemaCompetencia,
  agosto   : esquemaCompetencia,
  setembro : esquemaCompetencia,
  outubro  : esquemaCompetencia,
  novembro : esquemaCompetencia,
  dezembro : esquemaCompetencia,
  salario13: esquemaCompetencia 
])

esquema = [
  cidadeEdata        : Esquema.caracter,
  anoBase            : Esquema.caracter,
  competencia        : Esquema.caracter,
  nomePessoa         : Esquema.caracter,
  dataNascimento	 : Esquema.caracter,
  codigoMatricula    : Esquema.caracter,
  dataAdmissao       : Esquema.caracter,
  ctps               : Esquema.caracter,
  pis                : Esquema.caracter,
  cpf                : Esquema.caracter,
  rg                 : Esquema.caracter,
  dataDesligamento   : Esquema.caracter,
  codigoMatriculaInss: Esquema.caracter,
  nomeEntidade       : Esquema.caracter,
  enderecoEntidade   : Esquema.caracter,
  cnpj               : Esquema.caracter,
  nomePai			 : Esquema.caracter,
  nomeMae			 : Esquema.caracter,
  grupo              : Esquema.caracter,
  ano1               : esquemaAno,
  ano2               : esquemaAno,
  ano3               : esquemaAno,
  ano4               : esquemaAno,
  ano5				 : esquemaAno,
  alteracoesSalariais: Esquema.lista(Esquema.objeto([
    salarioAnterior: Esquema.numero,
    salario        : Esquema.numero,
    dataAlteracao  : Esquema.caracter,
    motivo         : Esquema.caracter,
    percentual     : Esquema.numero
  ])),
  assinaturaResponsavel : Esquema.caracter,
  assinaturaDiretoriaRH	: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteMatriculas = Dados.pessoal.v2.matriculas
fonteFolha = Dados.'folha-integracao'.v1.folha
fonteEntidade = Dados.pessoal.v2.entidade
fonteManutencaoEstabelecimento = Dados.pessoal.v2.manutencaoEstabelecimento
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula
fonteTabelaAuxiliar = Dados.folha.v2.tabelaAuxiliar
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteEncargosInssFgts = Dados.folha.v2.encargosInssFgts;

//parametros
competencia = parametros.competencia.valor.toString()
matriculaSelecao = parametros.matricula.selecionado
pResponsavelEmissao = parametros.pResponsavelEmissao.selecionado
pDiretoriaRH = parametros.pDiretoriaRH.selecionado
pessoaFisica = parametros.pessoaFisica?.selecionado



String identificadorTabelaAuxiliarRecolhimento = parametros.identificadorTabelaAuxiliarRecolhimento.selecionado

competenciaDataFinal = utilParam.retornaInicioFimMes(parametros.competencia.valor).fim
competenciaLocalDate = competenciaDataFinal?.formatar("yyyy-MM-dd") + 'T00:00:00.000'
pCompetencia = competenciaDataFinal.format('yyyy-MM')


responsavelEmissao = fonteMatriculas.busca(criterio: "id = $pResponsavelEmissao", campos: "codigoMatricula(numero), pessoa(nome), funcionario(cargo(descricao))").collect{[matricula: it.codigoMatricula.numero, nome: it.pessoa.nome, cargo: it.funcionario.cargo.descricao]}[0]
diretorRH = fonteMatriculas.busca(criterio: "id = $pDiretoriaRH", campos: "codigoMatricula(numero), pessoa(nome), funcionario(cargo(descricao), cargoComissionado(id, descricao))").collect{[matricula: it.codigoMatricula.numero, nome: it.pessoa.nome, cargo: it.funcionario.cargo.descricao, nomeComissionado: it.funcionario.cargoComissionado.descricao, matriculaComissionado: it.funcionario.cargoComissionado.id]}[0]

//Dados da entidde
dadosEntidade = fonteEntidade.buscaEntidade(campos: "telefone(id, telefonePrincipal), email(id, emailPrincipal), endereco(logradouro(municipio(id, nome, codigoIbge, codigoSiafi, cep), tipoLogradouro(id, descricao, abreviatura), id, descricao, cep), bairro(municipio(id, nome, codigoIbge, codigoSiafi, cep), id, nome, zonaRural), id, cep, numero, complemento, descricao), id, sigla, nome, cnpj, nomeResponsavel").find()

dadosManutencaoEstabelecimento = fonteManutencaoEstabelecimento.busca(ordenacao: "inicioVigencia desc", campos: "inicioVigencia, encargosGeral(codigoMatriculaInss), encargosRgps").findAll()

criterioTabelaAuxiliar = Criterio.onde('identificador').igual(identificadorTabelaAuxiliarRecolhimento)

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

if (pessoaFisica != null) {
  filtroMatriculas += " and pessoa.cpf = '${pessoaFisica}'"
}

imprimir "filtroMatriculas : $filtroMatriculas"

matriculas = fonteMatriculas.busca(valorPadrao: false, criterio: filtroMatriculas, campos: "pessoa(nome, id, cpf, dataNascimento, sexo, pis, ctps, serieCtps, filiacao(nome, tipoFiliacao)), funcionario, dataInicioContrato, rendimentoMensal, rescisao(data), codigoMatricula(numero), id, situacao")

matriculas.each { matricula ->
  
  imprimir "Servidor : $matricula.pessoa.nome"
  
  pessoa = matricula.pessoa
  
  competenciaDate = matricula.rescisao?.data != null ? localDateToDate(matricula.rescisao.data) : localDateToDate(competencia)
  
  imprimir "Data limite: $competenciaDate"
  
  int anoInicioContrato = Datas.ano(matricula.dataInicioContrato)
  imprimir "Data inicio contrato: $anoInicioContrato"
  
  Double tempo = (Datas.ano(competenciaDate) - anoInicioContrato).plus(1) / 4
  imprimir "Tempo: $tempo"
  
  //int anosReduzir = ((((tempo - tempo.toInteger()) * 100) - 100) / 25).toInteger().abs()
  //if (anosReduzir.equals(5)) anosReduzir = 0;
  
  int ano = anoInicioContrato;
  imprimir "Ano: $ano"
  
  int quantidadeGrupos = Math.ceil(Double.valueOf((Datas.ano(competenciaDate) - anoInicioContrato).plus(1) / 4)).toInteger()
  imprimir "Quantidade de grupos: $quantidadeGrupos"
  
  for (int grupo = 1; grupo <= quantidadeGrupos; grupo++) {
    
    Object registro = [
      cidadeEdata        	: dadosEntidade?.endereco?.logradouro?.municipio.nome.maiusculo() + ', ' + Datas.hoje().formatar('dd \' DE \' MMMM \' DE \' yyyy').maiusculo(),
      anoBase            	: Datas.ano(competenciaDate),
      nomePessoa         	: pessoa.nome,
      dataNascimento	 	: pessoa.dataNascimento.format("dd/MM/yyyy"),
      codigoMatricula    	: matricula.codigoMatricula.numero,
      dataAdmissao       	: Datas.formatar(matricula.dataInicioContrato, 'dd/MM/yyyy'),
      ctps               	: getCtps(pessoa.ctps, pessoa.serieCtps),
      pis                	: formataPis(pessoa.pis) == null ? '' : formataPis(pessoa.pis),
      cpf                	: formataCpf(pessoa.cpf),
      rg				 	: getRg(pessoa.id),
      dataDesligamento   	: getDataDesligamento(matricula.situacao, matricula?.rescisao?.data),
      codigoMatriculaInss	: codigoMatriculaInss == null ? '' : codigoMatriculaInss,
      nomeEntidade       	: dadosEntidade.nome,
      enderecoEntidade   	: getEndereco(dadosEntidade.endereco),
      cnpj               	: formataCnpj(dadosEntidade.cnpj),
      nomePai			 	: getFiliacao(pessoa.id, "PAI"),
      nomeMae			 	: getFiliacao(pessoa.id, "MAE"),
      grupo              	: grupo.toString(),
      //grupos              : getAnos(matricula.id, Datas.ano(matricula.dataInicioContrato), Datas.ano(competenciaDate))
      ano1               	: getMeses(ano, matricula.id),
      ano2               	: getMeses(ano.plus(1), matricula.id),
      ano3               	: getMeses(ano.plus(2), matricula.id),
      ano4               	: getMeses(ano.plus(3), matricula.id),
      ano5               	: getMeses(ano.plus(4), matricula.id),
      alteracoesSalariais	: getHistoricosSalariais(matricula.id, ano),
      assinaturaResponsavel	: [responsavelEmissao.nome, responsavelEmissao.cargo, responsavelEmissao.matricula].findAll{it?:false}.join('<br>'),
      assinaturaDiretoriaRH : [diretorRH.nome, (diretorRH.nomeComissionado?:diretorRH.cargo), (diretorRH.matriculaComissionado?:diretorRH.matricula)].findAll{it?:false}.join('<br>')
    ]
    
    
    imprimir JSON.escrever(registro)
    
    fonte.inserirLinha(registro)
    
    ano = ano.plus(5).toInteger();
    
  }  
}

def getFiliacao(id, tipo){
  if(!id) return null
  
  filiacao = ""
  fontePessoaFisica.buscaFiliacao(campos: "nome, tipoFiliacao, naturezaFiliacao", parametros:["pessoaFisicaId": id]).each{item ->    
    if(item.tipoFiliacao == tipo && item.naturezaFiliacao == "BIOLOGICA" ){
      filiacao = item.nome     
    } 
  }
  
  return filiacao
}

def getRg(value) {
  
  fontePessoaFisica.busca(criterio: "id = $value", campos: "numeroRgIdentidade, orgaoEmissorRg, ufRg").collect {
    rg = it.numeroRgIdentidade
    emissor = it.orgaoEmissorRg
  }
  if(rg){
    if(emissor){
      newRg = rg + "/" + emissor
      return newRg
    }else{
      return rg
    }
  }else{
    return ""
  }    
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
    return value.replaceAll(/(\d{2}).*(\d{3}).*(\d{3}).*(\d{4}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4, grupo5 -> "$grupo1.$grupo2.$grupo3/$grupo4-$grupo5" }
  } catch (ignore) {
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
    competenciaDataFinalAux = utilParam.retornaInicioFimMes(pCompetencia).fim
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
  BigDecimal tetoInss = buscaValorTetoInss(comp.take(7))
  parametrosFolha = ["vigenciaHistoricaSelecao": competenciaLocalDate]
  
  baseInssMensal = 0
  baseInssFerias = 0
  
  camposEncargos = "competencia, tipoProcessamento, inssFerias, inss, inss13Salario"
  criterioEncargos = "matricula.id = $idMatricula and competencia = '$comp' and tipoProcessamento in ('MENSAL', 'RESCISAO')" 
  dadosEncargosInssFgts = fonteEncargosInssFgts.busca(criterio:criterioEncargos, campos:camposEncargos, parametros:parametrosFolha, ordenacao: "matricula.id asc")
  
  dadosEncargosInssFgts.each{ itemEncargos ->
    baseInssMensal += itemEncargos.inss
    baseInssFerias += itemEncargos.inssFerias
  }
  
  if(baseInssFerias == 0){ //Caso não gerar valor do inss férias, verifica se existe processamento do tipo FERIAS, uma vez que pode ter ocorrido migração e não gerado as réplicas  
    criterioEncargos = "matricula.id = $idMatricula and competencia = '$comp' and tipoProcessamento in ('FERIAS')" 
    dadosEncargosInssFgts = fonteEncargosInssFgts.busca(criterio:criterioEncargos, campos:camposEncargos, parametros:parametrosFolha, ordenacao: "matricula.id asc")
    dadosEncargosInssFgts.each{ itemEncargos ->
      baseInssFerias += itemEncargos.inss //Soma-se a composição de INSS normal do processamento de férias
    }
  }
  
  baseInssMensal_usarEvento = (baseInssMensal == 0)
  baseInssFerias_usarEvento = (baseInssFerias == 0)
  
  //se não foi encontrado nada na fonte de encargos tenho que pegar da fonte de remunerações usando os eventos que compoem base de INSS
  se(baseInssMensal_usarEvento || baseInssFerias_usarEvento){
    //BUSCANDO EVENTOS QUE COMPOE BASE PARA "INSS"
    configEventosQueCompoemBaseINSS = Dados.folha.v1.configuracaoEvento.busca(campos: "id, compoemBases.descricao").findAll{
      "INSS" in it.compoemBases.collect{cp -> cp.descricao}
    }.collect{it.id}
    configEventosQueCompoemBaseINSS_ferias = Dados.folha.v1.configuracaoEvento.busca(campos: "id, compoemBases.descricao").findAll{
      "INSS DE FERIAS" in it.compoemBases.collect{cp -> cp.descricao}
    }.collect{it.id}
    
    //BUSCANDO REMUNERAÇÕES DE MENSAL E RESCISÃO COM ESTES EVENTOS
    fonteRCE = Dados.folha.v1.remuneracoes;
    camposRCE = "eventos(valorCalculado, configuracaoEventoId)"
    criterioRCE = "matricula.id = $idMatricula and competencia = '$comp' and tipoProcessamento in ('MENSAL', 'RESCISAO')"
    
    dadosRCE = fonteRCE.buscaComEventos(campos:camposRCE, criterio:criterioRCE, parametros:parametrosFolha, ordenacao: "matricula.id asc")
    
    dadosRCE.each{ irce ->
      irce.eventos.each{ev ->
        if(baseInssMensal_usarEvento && ev.configuracaoEventoId in configEventosQueCompoemBaseINSS){
          baseInssMensal += ev.valorCalculado
        }
        if(baseInssFerias_usarEvento && ev.configuracaoEventoId in configEventosQueCompoemBaseINSS_ferias){
          baseInssFerias += ev.valorCalculado
        }
      }
    }
    
    se(baseInssFerias_usarEvento && baseInssFerias == 0){
      //BUSCANDO REMUNERAÇÕES DE FÉRIAS COM ESTES EVENTOS
      fonteRCE = Dados.folha.v1.remuneracoes;
      camposRCE = "eventos(valorCalculado, configuracaoEventoId)"
      criterioRCE = "matricula.id = $idMatricula and competencia = '$comp' and tipoProcessamento in ('FERIAS')"
      dadosRCE = fonteRCE.buscaComEventos(campos:camposRCE, criterio:criterioRCE, parametros:parametrosFolha, ordenacao: "matricula.id asc")
      
      dadosRCE.each{ irce ->
        irce.eventos.each{ev ->
          if(ev.configuracaoEventoId in configEventosQueCompoemBaseINSS_ferias){
            baseInssFerias += ev.valorCalculado
          }
        }
      }
    }
  }
  
  base = baseInssMensal + baseInssFerias
  base = Numeros.arredonda(base, 2)
  
  return base > tetoInss ? tetoInss : base
}

def getValorMes_13Salario(comp, idMatricula) {
  BigDecimal tetoInss = buscaValorTetoInss(comp.take(7))
  parametrosFolha = ["vigenciaHistoricaSelecao": competenciaLocalDate]
  baseInss13 = 0
  
  criterioEncargos = "matricula.id = $idMatricula and competencia = '$comp' and tipoProcessamento in ('MENSAL','RESCISAO','DECIMO_TERCEIRO_SALARIO')" 
  camposRCE = "competencia, tipoProcessamento, inssFerias, inss, inss13Salario"
  dadosEncargosInssFgts = fonteEncargosInssFgts.busca(criterio: criterioEncargos, campos:camposRCE, parametros:parametrosFolha, ordenacao: "matricula.id asc").each{ itemEncargos ->
    baseInss13 += itemEncargos.inss13Salario
  }
  
  se(baseInss13 == 0){
    //BUSCANDO EVENTOS QUE COMPOEM BASE PARA "INSS 13 SALARIO"
    configEventosQueCompoemBaseINSS = Dados.folha.v1.configuracaoEvento.busca(campos: "id, compoemBases.descricao").findAll{
      "INSS 13 SALARIO" in it.compoemBases.collect{cp -> cp.descricao}
    }.collect{it.id}
    
    //BUSCANDO REMUNERAÇÕES DE 13º SALÁRIO COM ESTES EVENTOS
    fonteRCE = Dados.folha.v1.remuneracoes;
    camposRCE = "eventos(codigoEvento, valorCalculado, configuracaoEventoId)"
    criterioRCE = "matricula.id = $idMatricula and competencia = '$comp' and tipoProcessamento in ('MENSAL','RESCISAO','DECIMO_TERCEIRO_SALARIO') and subTipoProcessamento in ('INTEGRAL', 'COMPLEMENTAR')"
    dadosRCE = fonteRCE.buscaComEventos(campos:camposRCE, criterio:criterioRCE, parametros:parametrosFolha, ordenacao: "matricula.id asc")
    
    dadosRCE.each{ irce ->
      irce.eventos.each{ev ->
        if(ev.configuracaoEventoId in configEventosQueCompoemBaseINSS){
          baseInss13 += ev.valorCalculado
        }
      }
    }
  }
  
  base = baseInss13
  base = Numeros.arredonda(base, 2)
  
  return base > tetoInss ? tetoInss : base
}

def getDataRecolhimento(competencia) {
  identificadorCampoDataRecolhimento = parametros.identificadorCampoDataRecolhimento.selecionado.toString()
  valoresDataRecolhimento = getValoresTabelaRecolhimento(identificadorCampoDataRecolhimento)
  identificadorRegistro = getIdentificadorRegistroByCompetencia(competencia)
  
  for (valor in valoresDataRecolhimento) {
    if (valor.registro.identificador == identificadorRegistro) {
      date = Date.parse("yyyy-MM-dd", valor.valor)
      return date.format("dd/MM/yyyy")
    }
  }
}

def getIdentificadorRegistroByCompetencia(competencia) {
  identificadorCampoCompetenciaRecolhimento = parametros.identificadorCampoCompetenciaRecolhimento.selecionado.toString()
  valoresCompetenciaRecolhimento = getValoresTabelaRecolhimento(identificadorCampoCompetenciaRecolhimento)
  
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

def getNomeMes( mes) {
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
  imprimir "filtroHistoricoMatricula : $filtroHistoricoMatricula"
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

def isNull(valorTeste, valorSenao) {
  if (!valorTeste) return valorSenao;
  if (valorTeste == null) return valorSenao;
  if (valorTeste == '') return valorSenao;
  return valorTeste
}

def calculaPercentual(anterior, novo) {
  try {
    valor = Numeros.arredonda(((novo / anterior) * 100) - 100, 2)
    return valor
  } catch (ignore) {
    return 0
  }
}

def buscaTabelaVigenteNaCompetencia(String competencia) {
  return dadosManutencaoEstabelecimento.find { el -> localDateToDate(el.inicioVigencia) <= localDateToDate(competencia) }
}

def buscaValorTetoInss(competencia) {
  tabelaVigenteCompetencia = buscaTabelaVigenteNaCompetencia(competencia)
  
  if (tabelaVigenteCompetencia == null) return 0;
  
  if (tabelaVigenteCompetencia.encargosRgps == null) return 0;
  return tabelaVigenteCompetencia.encargosRgps.tabelaContribuicaoSegurado.collect { it.valorInicial }.max()
}

retornar fonte
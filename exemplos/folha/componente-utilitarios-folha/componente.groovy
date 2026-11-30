// Fontes de dados utilizadas
afastamentos = Dados.pessoal.v2.afastamentos;


// Retorna o valor de um parâmetro dinâmico para um criterio
def getDinamicoCriterio = {param ->
  def criterioSelecao = nulo
  if(param.size() > 0){
    criterioSelecao = (""+param).substituir("[","").substituir("]","")
  }
  return criterioSelecao
}


// Retorna o valor de um parâmetro dinâmico para um parâmetro
def getDinamicoParametro = {param ->
  def paramSelecao = ''
  if(param.size() > 0){
    def selecao = (""+param).substituir("[","").substituir("]","")
    paramSelecao = "id in ($selecao)"
  }
  return paramSelecao
}


// Retorna a situação da matrícula na data informada por parâmetro
def getSituacao = { id, data -> 
  def inicioAfastamento = ''
  def mesPosterior = Datas.mes(data) + 1
  def dataInicioCompetencia = Datas.data(data.ano, data.mes, 1)
  def dataFimCompetencia = (Datas.data(Datas.ano(data), mesPosterior, 01) - 1)
  def criterio = Criterio.onde('matricula.id').contidoEm(id, [delimitador:''])
  .e('inicioAfastamento').menorOuIgualQue(dataFimCompetencia.formatar("yyyy-MM-dd"),[delimitador:''])
  .e(Criterio.grupo(Criterio.onde('fimAfastamento').maiorOuIgualQue(dataInicioCompetencia.formatar("yyyy-MM-dd"),[delimitador:'']).ou('fimAfastamento').ehNulo()))
  
  def situacao = afastamentos.busca(campo : "tipoClassificacao(classificacao)", criterio: criterio, ordenacao: "inicioAfastamento desc", primeiro: true)
  if(situacao.size() > 0){
    situacao = situacao.tipoAfastamento.classificacao
  }else{
    situacao = 'TRABALHANDO'
  }
  return situacao
}


// Retorna a data da situação da matrícula
def getDataSituacao = { id, data ->
  def inicioAfastamento = ''
  def mesPosterior = Datas.mes(data) + 1
  def dataInicioCompetencia = Datas.data(data.ano, data.mes, 1)
  def dataFimCompetencia = (Datas.data(Datas.ano(data), mesPosterior, 01) - 1)
  def criterio = Criterio.onde('matricula.id').contidoEm(id, [delimitador:''])
  .e('inicioAfastamento').menorOuIgualQue(dataFimCompetencia.formatar("yyyy-MM-dd"),[delimitador:''])
  .e(Criterio.grupo(Criterio.onde('fimAfastamento').maiorOuIgualQue(dataInicioCompetencia.formatar("yyyy-MM-dd"),[delimitador:'']).ou('fimAfastamento').ehNulo()))
  
  def dataSit = afastamentos.busca(campos : "inicioAfastamento", criterio: criterio, ordenacao: "inicioAfastamento desc", primeiro: true)
  if (dataSit.size() > 0){
    dataSit = dataSit.inicioAfastamento
  }else{
    dataSit = nulo
  }
  return dataSit
}


// Retorna a quantidade de dias trabalhados da matrícula na competência informada por parâmetro 
def getDiasTrab = { id, data, retornaTrinta ->
  def inicioAfastamento = ''
  def mesPosterior = Datas.mes(data) + 1
  def dataInicioCompetencia = Datas.data(data.ano, data.mes, 1)
  def dataFimCompetencia = (Datas.data(data.ano, mesPosterior, 1) - 1)
  def diasMes = 30
  def diasAfast = 0
  def criterio = Criterio.onde('matricula.id').contidoEm(id, [delimitador:''])
  .e('tipoAfastamento.classificacao').diferenteDe('DEMITIDO')
  .e('inicioAfastamento').menorOuIgualQue(dataFimCompetencia.formatar("yyyy-MM-dd"),[delimitador:''])
  .e(Criterio.grupo(Criterio.onde('fimAfastamento').maiorOuIgualQue(dataInicioCompetencia.formatar("yyyy-MM-dd"),[delimitador:'']).ou('fimAfastamento').ehNulo()))
  
  def afast = afastamentos.busca(campos : "inicioAfastamento, fimAfastamento", criterio: criterio, ordenacao: "inicioAfastamento desc", valorPadrao: false).each{ it -> 
    inicio = it.inicioAfastamento
    if(inicio < dataInicioCompetencia){
      inicio = dataInicioCompetencia
    }
    if(it.fimAfastamento == nulo){
      fim = dataFimCompetencia
    }else{
      if(it.fimAfastamento > dataFimCompetencia){
        fim = dataFimCompetencia
      }else{
        fim = it.fimAfastamento
      }
    }
    diasAfast += Datas.diferencaDias(inicio,fim) + 1
  }
  if(retornaTrinta){
    if(diasAfast > 30){
      diasAfast = 30
    }
  }else{
    diasMes = dataFimCompetencia.dia
  }
  diasTrab = diasMes - diasAfast
  return diasTrab
}


// Retorna a quantidade de dias afastados da matrícula, por tipo de afastamento na competência informada por parâmetro 
def getDiasAfastados = { id, data, tipoAfast ->
  def inicioAfastamento = ''
  def mesPosterior = Datas.mes(data) + 1
  def dataInicioCompetencia = Datas.data(data.ano, data.mes, 1)
  def dataFimCompetencia = (Datas.data(data.ano, mesPosterior, 1) - 1)
  def diasMes = 30
  def diasAfast = 0
  def criterio = Criterio.onde('matricula.id').contidoEm(id, [delimitador:''])
  .e('tipoAfastamento.classificacao').diferenteDe('DEMITIDO')
  .e('inicioAfastamento').menorOuIgualQue(dataFimCompetencia.formatar("yyyy-MM-dd"),[delimitador:''])
  .e('tipoAfastamento.classificacao').contidoEm(tipoAfast)
  .e(Criterio.grupo(Criterio.onde('fimAfastamento').maiorOuIgualQue(dataInicioCompetencia.formatar("yyyy-MM-dd"),[delimitador:'']).ou('fimAfastamento').ehNulo()))
  
  def afast = afastamentos.busca(campos : "inicioAfastamento, fimAfastamento", criterio: criterio, ordenacao: "inicioAfastamento desc", valorPadrao: false).each{ it -> 
    inicio = it.inicioAfastamento
    if(inicio < dataInicioCompetencia){
      inicio = dataInicioCompetencia
    }
    if(it.fimAfastamento == nulo){
      fim = dataFimCompetencia
    }else{
      if(it.fimAfastamento > dataFimCompetencia){
        fim = dataFimCompetencia
      }else{
        fim = it.fimAfastamento
      }
    }
    diasAfast += Datas.diferencaDias(inicio,fim) + 1
  }
  if(diasAfast > 30){
    diasAfast = 30
  }
  return diasAfast
}


// Retorna a quebra e ordenação do relatório
def getOrdenacaoQuebra = { paramOrdem, ParamQuebra = 'nenhuma' ->
  def ordenacao = ''
  def ordem = ''
  
  se (paramOrdem == 'codigo') {
    ordenacao = "matricula.codigoMatricula.numero"
  } senao {
    ordenacao = "matricula.pessoa.nome"
  }
  
  if (ParamQuebra == 'grupoFuncional') {
    ordem = "matricula.grupoFuncional.descricao," + ordenacao
  } else if (ParamQuebra == 'organogramaNivel3') {
    ordem = "matricula.organograma.descricao," + ordenacao
  } else if (ParamQuebra == 'secretaria') {
    ordem = "matricula.organograma.descricao," + ordenacao
  } else {
    ordem = ordenacao
  }
  
  return ordem
}


// Retorna a descrição do Enum por dafault caso o valor seja vazio ou nulo
def getDescricaoEnum = { item ->
  return item != "" ? item.get("descricao") : ""
}


// Retorna uma descrição por tipo e subtipo de processamento que veio por parâmetro
def getProcessamento = { tipoProc, subTipoProc ->
  def tipoProcessamento = false
  def mensalAdiantamento = false
  def mensalIntegral = false
  def mensalComplementar = false
  def feriasAdiantamento = false
  def feriasIntegral = false
  def feriasComplementar = false
  def decimoTerceiroAdiantamento = false
  def decimoTerceiroIntegral = false
  def decimoTerceiroComplementar = false
  def rescisaoAdiantamento = false
  def rescisaoIntegral = false
  def rescisaoComplementar = false
  
  // Processamentos de Mensal
  if(tipoProc == 'MENSAL' && subTipoProc == 'ADIANTAMENTO'){
    mensalAdiantamento = true
    tipoProcessamento = mensalAdiantamento
  }else{
    if(tipoProc == 'MENSAL' && subTipoProc == 'INTEGRAL'){
      mensalIntegral = true
      tipoProcessamento = mensalIntegral
    }else{
      if(tipoProc == 'MENSAL' && subTipoProc == 'COMPLEMENTAR'){
        mensalComplementar = true
        tipoProcessamento = mensalComplementar
      }else{
        if(tipoProc == 'FERIAS' && subTipoProc == 'ADIANTAMENTO'){
          feriasAdiantamento = true
          tipoProcessamento = feriasAdiantamento
        }else{
          if(tipoProc == 'FERIAS' && subTipoProc == 'INTEGRAL'){
            feriasIntegral = true
            tipoProcessamento = feriasIntegral
          }else{
            if(tipoProc == 'FERIAS' && subTipoProc == 'COMPLEMENTAR'){
              feriasComplementar = true
              tipoProcessamento = feriasComplementar
            }else{
              if(tipoProc == 'DECIMO_TERCEIRO_SALARIO' && subTipoProc == 'ADIANTAMENTO'){
                decimoTerceiroAdiantamento = true
                tipoProcessamento = decimoTerceiroAdiantamento
              }else{
                if(tipoProc == 'DECIMO_TERCEIRO_SALARIO' && subTipoProc == 'INTEGRAL'){
                  decimoTerceiroIntegral = true
                  tipoProcessamento = decimoTerceiroIntegral
                }else{
                  if(tipoProc == 'DECIMO_TERCEIRO_SALARIO' && subTipoProc == 'COMPLEMENTAR'){
                    decimoTerceiroComplementar = true
                    tipoProcessamento = decimoTerceiroComplementar
                  }else{
                    if(tipoProc == 'RESCISAO' && subTipoProc == 'ADIANTAMENTO'){
                      rescisaoAdiantamento = true
                      tipoProcessamento = rescisaoAdiantamento
                    }else{
                      if(tipoProc == 'RESCISAO' && subTipoProc == 'INTEGRAL'){
                        rescisaoIntegral = true
                        tipoProcessamento = rescisaoIntegral
                      }else{
                        if(tipoProc == 'RESCISAO' && subTipoProc == 'COMPLEMENTAR'){
                          rescisaoComplementar = true
                          tipoProcessamento = rescisaoComplementar
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
  
  return tipoProcessamento
}

def ultimoDiaDoMes = { data ->
  Calendar calendar = Calendar.getInstance();
  calendar.set(Datas.ano(data), (Datas.mes(data) - 1), 1);
  int dia = calendar.getActualMaximum(Calendar.DATE);
  return Datas.data(Datas.ano(data), Datas.mes(data), dia)
}

def isSituacaoParametro = { long matriculaId, List situacoes, Date dataReferencia ->
  /**
* Este método verifica em uma data específica a situação da matrícula considerando os seus afastamentos
*/
  boolean isAfastado = false;
  String vigencia = Datas.formatar(ultimoDiaDoMes(dataReferencia), 'yyyy-MM-dd')
  String filtroAfastamentos = "matricula.id = $matriculaId and inicioAfastamento <= $vigencia and ( fimAfastamento >= $vigencia or fimAfastamento is null ) "
  
  def afastamento = afastamentos.busca(valorPadrao : false, primeiro: true, criterio: filtroAfastamentos, campos: "id, inicioAfastamento, fimAfastamento, decorrente")
  if (afastamento == null) return situacoes.collect{ it.toString() }.contains("TRABALHANDO");
  
  switch (afastamento.decorrente.toString()) {
    case ['LICENCA', 'ACIDENTE_DOENCA']:
    return situacoes.collect{ it.toString() }.contains("AFASTADO");
    break;
    case ['FALTAS']:
    return situacoes.collect{ it.toString() }.contains("FALTA");
    break;
    case ['OCORRENCIA_DISCIPLINAR', 'REINTEGRACAO']:
    return situacoes.collect{ it.toString() }.contains("TRABALHANDO");
    break;
    case ['CEDENCIA']:
    return situacoes.collect{ it.toString() }.contains("CEDIDO");
    break;
    case ['FERIAS']:
    return situacoes.collect{ it.toString() }.contains("FERIAS");
    break;
    case ['RESCISAO']:
    return situacoes.collect{ it.toString() }.contains("RESCISAO");
    break;
    default: return situacoes.collect{ it.toString() }.contains("TRABALHANDO");
  }
}

def competenciaParaData = { dataLocal ->  
  def dataString = dataLocal.toString();
  def data;
  dataString = dataString.replaceAll(/\W/,'')
  if (dataString.length().equals(6)) dataString += '01'
  try {
    dataString.replaceAll(/(\d{4}).*(\d{2}).*(\d{2})/) { tudo, ano, mes, dia -> data = Datas.data(ano.toInteger(), mes.toInteger(), dia.toInteger()) }
    return data
  } catch (e) {
    suspender "O valor $dataLocal não pode ser convertido para uma data válida. motivo : $e"
  }
}

def tipoProcessamento = { tipoProcessamento  ->
  return [
    isMensal        : tipoProcessamento == "MENSAL",
    isDecimoTerceiro: tipoProcessamento == "DECIMO_TERCEIRO_SALARIO",
    isFerias        : tipoProcessamento == "FERIAS",
    isRescisao      : tipoProcessamento == "RESCISAO"
    
  ]
}

def subTipoProcessamento = { subTipoProcessamento ->
  return [
    isAdiantamento: subTipoProcessamento == "ADIANTAMENTO",
    isIntegral    : subTipoProcessamento == "INTEGRAL",
    isComplementar: subTipoProcessamento == "COMPLEMENTAR"
  ]
}

def processamento = { tipoProc, subTipoProc ->
  def TIPO_PROCESSAMENTO = [
    MENSAL                 : tipoProcessamento(tipoProc).isMensal,
    DECIMO_TERCEIRO_SALARIO: tipoProcessamento(tipoProc).isDecimoTerceiro,
    FERIAS                 : tipoProcessamento(tipoProc).isFerias,
    RESCISAO               : tipoProcessamento(tipoProc).isRescisao,
  ]
  
  def SUBTIPO_PROCESSAMENTO = [
    INTEGRAL    : subTipoProcessamento(subTipoProc).isIntegral,
    ADIANTAMENTO: subTipoProcessamento(subTipoProc).isAdiantamento,
    COMPLEMENTAR: subTipoProcessamento(subTipoProc).isComplementar,
  ]
  
  return [
    isMensal                    : TIPO_PROCESSAMENTO["MENSAL"],
    isDecimoTerceiro            : TIPO_PROCESSAMENTO["DECIMO_TERCEIRO_SALARIO"],
    isFerias                    : TIPO_PROCESSAMENTO["FERIAS"],
    isRescisao                  : TIPO_PROCESSAMENTO["RESCISAO"],
    isAdiantamento              : SUBTIPO_PROCESSAMENTO["ADIANTAMENTO"],
    isIntegral                  : SUBTIPO_PROCESSAMENTO["INTEGRAL"],
    isComplementar              : SUBTIPO_PROCESSAMENTO["COMPLEMENTAR"],
    isMensalIntegral            : TIPO_PROCESSAMENTO["MENSAL"] && SUBTIPO_PROCESSAMENTO["INTEGRAL"],
    isDecimoTerceiroIntegral    : TIPO_PROCESSAMENTO["DECIMO_TERCEIRO_SALARIO"] && SUBTIPO_PROCESSAMENTO["INTEGRAL"],
    isFeriasIntegral            : TIPO_PROCESSAMENTO["FERIAS"] && SUBTIPO_PROCESSAMENTO["INTEGRAL"],
    isRescisaoIntegral          : TIPO_PROCESSAMENTO["RESCISAO"] && SUBTIPO_PROCESSAMENTO["INTEGRAL"],
    isMensalAdiantamento        : TIPO_PROCESSAMENTO["MENSAL"] && SUBTIPO_PROCESSAMENTO["ADIANTAMENTO"],
    isDecimoTerceiroAdiantamento: TIPO_PROCESSAMENTO["DECIMO_TERCEIRO_SALARIO"] && SUBTIPO_PROCESSAMENTO["ADIANTAMENTO"],
    isFeriasAdiantamento        : TIPO_PROCESSAMENTO["FERIAS"] && SUBTIPO_PROCESSAMENTO["ADIANTAMENTO"],
    isRescisaoAdiantamento      : TIPO_PROCESSAMENTO["RESCISAO"] && SUBTIPO_PROCESSAMENTO["ADIANTAMENTO"],
    isMensalComplementar        : TIPO_PROCESSAMENTO["MENSAL"] && SUBTIPO_PROCESSAMENTO["COMPLEMENTAR"],
    isDecimoTerceiroComplementar: TIPO_PROCESSAMENTO["DECIMO_TERCEIRO_SALARIO"] && SUBTIPO_PROCESSAMENTO["COMPLEMENTAR"],
    isFeriasComplementar        : TIPO_PROCESSAMENTO["FERIAS"] && SUBTIPO_PROCESSAMENTO["COMPLEMENTAR"],
    isRescisaoComplementar      : TIPO_PROCESSAMENTO["RESCISAO"] && SUBTIPO_PROCESSAMENTO["COMPLEMENTAR"],
  ]
  
}

def competenciaUtil = { competencia ->
  def primeiroDiaCompetencia = Datas.data(competencia.ano, competencia.mes, 1)
  def competenciaUltimoDia = (Datas.data(Datas.ano(competencia), Datas.mes(competencia) + 1, 1) - 1)
  if (Datas.mes(competencia) == 12) {
    competenciaUltimoDia = Datas.data(Datas.ano(competencia), Datas.mes(competencia), 31)
  }
  
  return [
    primeiroDia         : primeiroDiaCompetencia,
    ultimoDia           : competenciaUltimoDia,
    primeiroDiaFormatado: primeiroDiaCompetencia.formatar('yyyy-MM-dd'),
    ultimoDiaFormatado  : competenciaUltimoDia.formatar('yyyy-MM-dd'),
    yearMonth           : competencia.formatar('yyyy-MM'),
    ano					: competencia.ano
  ]
}



// Exporta as funções para o script
exportar(
  getDinamicoCriterio: getDinamicoCriterio,
  getDinamicoParametro: getDinamicoParametro,
  getSituacao : getSituacao,
  getDiasTrab: getDiasTrab,
  getDataSituacao: getDataSituacao,
  getDiasAfastados: getDiasAfastados,
  getOrdenacaoQuebra: getOrdenacaoQuebra,
  getDescricaoEnum: getDescricaoEnum,
  getProcessamento: getProcessamento,
  isSituacaoParametro : isSituacaoParametro,
  competenciaParaData : competenciaParaData,
  processamento : processamento,
  competenciaUtil: competenciaUtil,
  ultimoDiaDoMes: ultimoDiaDoMes
)
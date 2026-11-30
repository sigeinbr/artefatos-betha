/**
* Utilitários do transparência
**/

// Enviar ao transparência Fly
def enviarAoTransparenciaFly = { data ->
  return data ? 'S' : 'N'
}

// Converte boolean
def converterBoolean = { data ->
  return data ? 'S' : 'N'
}

def obterSeparador = { separador ->
  [
    'PONTO': '.',
    'HIFEN': '-',
    'BARRA': '/'
  ][separador] ?: ''
}

def converterYearmonthParaLocalDate = { competencia ->
  def mesAno = competencia.toString().split('-')
  return Datas.data(mesAno[0].toInteger(), mesAno[1].toInteger(), 1)
}

// Estágio obrigatório
def isEstagioObrigatorio = { data ->
  return data ? 'Obrigatório' : 'Não-Obrigatório'
}

//Tratativa para um problema na fonte de dados, que cria a data 1800-01-01 para valores nulos, esse método faz a validação desse problema
def dataValida = { data ->
  if (data == null) {
    return false
  }
  def dataEhValida =  data.formatar('yyyy-MM-dd') != "1800-01-01"
  return dataEhValida
}

def primeiroDiaCompetenciaFormatoAnoMesDia = { data ->
  return Datas.data(data.ano, data.mes, 1)
}

def ultimoDiaCompetenciaFormatoAnoMesDia = { data ->
  return ((Datas.data(data.ano, data.mes, 1) + 1.meses) - 1.dias)
}

//Apara a string caso ela seja maior que a quantidade de caracteres
def apararString = { String valor, int qntCaracteres ->
  return valor.length() > qntCaracteres ? valor.substring(0, qntCaracteres) : valor
}

//Máscara 2000-01-01
def formatarData = { data ->
  return dataValida(data) ? data.formatar('yyyy-MM-dd') : ""
}

//Máscara 2000-01-01 00:00:00.0
def formatarDataHora = { data ->
  return dataValida(data) ? data.formatar('yyyy-MM-dd HH:mm:ss.S') : ""
}

def adicionarHoras = { data, horaMinuto ->
  horas = horaMinuto.substring(0, 2).toInteger()
  minutos = horaMinuto.substring(3, 5).toInteger()
  return formatarDataHora(Datas.dataHora(data.ano, data.mes, data.dia, horas, minutos))
}

//Formata valoes em BigDecimal com 2 números depois da virgula
def formatarValor = { value ->
  return value.setScale(2, BigDecimal.ROUND_DOWN)
}

def obterPrimeiraLetra = { value ->
  operacao = value.charAt(0)
  if (operacao == "A") {
    operacao = "I"
  }
  if (operacao == "R") {
    operacao = "E"
  }
  return operacao
}

def obterPrimeiraLetraTransferencia = { value ->
  operacao = value.charAt(0)
  return operacao
}

/**
Tipo do cargo por classificação.

Se o tipo de cargo for igual a “1”, então gerar “Cargo Efetivo”.
Se o tipo de cargo for igual a “2”, então gerar “Cargo Comissionado”.
Se o tipo de cargo for igual a “3”, então gerar “Emprego Público”.
Se o tipo de cargo for igual a “6”, então gerar “Cargo Político”.
*/
def getTipoMatriculaPorClassificacao = { classificacao ->
  valores = [
    [classificacao: "CARGO_EFETIVO", codigo: 1, descricao: "Cargo Efetivo"],
    [classificacao: "CARGO_COMISSIONADO", codigo: 2, descricao: "Cargo Comissionado"],
    [classificacao: "EMPREGO_PUBLICO", codigo: 3, descricao: "Emprego Público"],
    [classificacao: "CARGO_POLITICO", codigo: 6, descricao: "Cargo Político"]
  ]
  
  valores.each { destino ->
    if (destino.codigo == classificacao) {
      classificacao = destino.descricao
    }
  }
  
  return classificacao
}


//Função retorna TODAS as matrículas, é necessário passar qual a fonte de dados e um filtro
def buscarTodasMatriculas = { fonteDados, filter ->
  matriculas = []
  
  fontes = [
    [ativo: Dados[fonteDados].v1.aposentado, tipo: "APOSENTADO"],
    [ativo: Dados[fonteDados].v1.autonomo, tipo: "AUTONOMO"],
    [ativo: Dados[fonteDados].v1.estagiario, tipo: "ESTAGIARIO"],
    [ativo: Dados[fonteDados].v1.funcionario, tipo: "FUNCIONARIO"],
    [ativo: Dados[fonteDados].v1.pensionista, tipo: "PENSIONISTA"]
  ]
  
  fontes.each { fonte ->
    fonte.ativo.buscarTodos(criterio: filter).each { matricula ->
      matriculas << [dado: matricula, tipo: fonte.tipo]
    }
  }
  
  return matriculas
}

//Função retorna TODAS as matrículas, é necessário passar qual a fonte de dados e um filtro
def buscarIncrementalMatriculas = { fonteDados, filter ->
  matriculas = []
  
  fontes = [
    [ativo: Dados[fonteDados].v1.aposentado, tipo: "APOSENTADO"],
    [ativo: Dados[fonteDados].v1.autonomo, tipo: "AUTONOMO"],
    [ativo: Dados[fonteDados].v1.estagiario, tipo: "ESTAGIARIO"],
    [ativo: Dados[fonteDados].v1.funcionario, tipo: "FUNCIONARIO"],
    [ativo: Dados[fonteDados].v1.pensionista, tipo: "PENSIONISTA"]
  ]
  
  fontes.each { fonte ->
    fonte.ativo.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: filter).each { matricula ->
      matriculas << [dado: matricula, tipo: fonte.tipo]
    }
  }
  
  return matriculas
}

//Função retorna TODAS as matrículas, é necessário passar qual a fonte de dados e um filtro
def buscarTodosHistoricosMatricula = { fonteDados, filter ->
  matriculas = []
  
  fontes = [
    [ativo: Dados[fonteDados].v1.historicoAposentado, tipo: "APOSENTADO"],
    [ativo: Dados[fonteDados].v1.historicoAutonomo, tipo: "AUTONOMO"],
    [ativo: Dados[fonteDados].v1.historicoEstagiario, tipo: "ESTAGIARIO"],
    [ativo: Dados[fonteDados].v1.historicoFuncionario, tipo: "FUNCIONARIO"],
    [ativo: Dados[fonteDados].v1.historicoPensionista, tipo: "PENSIONISTA"],
    [ativo: Dados[fonteDados].v1.aposentado, tipo: "APOSENTADO"],
    [ativo: Dados[fonteDados].v1.autonomo, tipo: "AUTONOMO"],
    [ativo: Dados[fonteDados].v1.estagiario, tipo: "ESTAGIARIO"],
    [ativo: Dados[fonteDados].v1.funcionario, tipo: "FUNCIONARIO"],
    [ativo: Dados[fonteDados].v1.pensionista, tipo: "PENSIONISTA"],
  ]
  
  fontes.each { fonte ->
    fonte.ativo.buscarTodos(criterio: filter).each { matricula ->
      matriculas << [dado: matricula, tipo: fonte.tipo]
    }
  }
  
  return matriculas
}

//Função retorna TODAS as matrículas, é necessário passar qual a fonte de dados e um filtro
def buscarIncrementalHistoricosMatricula = { fonteDados, filter ->
  matriculas = []
  
  fontes = [
    [ativo: Dados[fonteDados].v1.historicoAposentado, tipo: "APOSENTADO"],
    [ativo: Dados[fonteDados].v1.historicoAutonomo, tipo: "AUTONOMO"],
    [ativo: Dados[fonteDados].v1.historicoEstagiario, tipo: "ESTAGIARIO"],
    [ativo: Dados[fonteDados].v1.historicoFuncionario, tipo: "FUNCIONARIO"],
    [ativo: Dados[fonteDados].v1.historicoPensionista, tipo: "PENSIONISTA"],
    [ativo: Dados[fonteDados].v1.aposentado, tipo: "APOSENTADO"],
    [ativo: Dados[fonteDados].v1.autonomo, tipo: "AUTONOMO"],
    [ativo: Dados[fonteDados].v1.estagiario, tipo: "ESTAGIARIO"],
    [ativo: Dados[fonteDados].v1.funcionario, tipo: "FUNCIONARIO"],
    [ativo: Dados[fonteDados].v1.pensionista, tipo: "PENSIONISTA"],
  ]
  
  fontes.each { fonte ->
    fonte.ativo.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: filter).each { matricula ->
      matriculas << [dado: matricula, tipo: fonte.tipo]
    }
  }
  
  return matriculas
}

def concatenarFuncionarioId = { matricula ->
  return matricula.substituir(' - ', '')
}

/*
Identificador do tipo de afastamento(ID)
Descrição
Classificação(ID e Descrição)
Fazer o DE X PARA nesse campo para a codificação que o Transparência Fly espera.
Gerar "2" quando o tipo de afastamento for igual a "LICENCA_COM_VENCIMENTOS"
Gerar "3" quando o tipo de afastamento for igual a "ACIDENTE_DE_TRABALHO_PREVIDENCIA"
Gerar "4" quando o tipo de afastamento for igual a "SERVICO_MILITAR"
Gerar "5" quando o tipo de afastamento for igual a "LICENCA_MATERNIDADE"
Gerar "6" quando o tipo de afastamento for igual a "AUXILIO_DOENCA_PREVIDENCIA"
Gerar "7" quando o tipo de afastamento for igual a "LICENCA_SEM_VENCIMENTOS"
Gerar "8" quando o tipo de afastamento for igual a "DEMITIDO"
Gerar "9" quando o tipo de afastamento for igual a "APOSENTADORIA_POR_INVALIDEZ"
Gerar "10" quando o tipo de afastamento for igual a "ACIDENTE_DE_TRABALHO_EMPREGADOR"
Gerar "11" quando o tipo de afastamento for igual a "ACIDENTE_DE_TRAJETO_PREVIDENCIA"
Gerar "12" quando o tipo de afastamento for igual a "DOENCA_DO_TRABALHO_PREVIDENCIA"
Gerar "13" quando o tipo de afastamento for igual a "ACIDENTE_DE_TRAJETO_EMPREGADOR"
Gerar "14" quando o tipo de afastamento for igual a "AUXILIO_DOENCA_EMPREGADOR"
Gerar "15" quando o tipo de afastamento for igual a "DOENCA_DO_TRABALHO_EMPREGADOR"
Gerar "16" quando o tipo de afastamento for igual a "PRORROGACAO_DA_LICENCA_MATERNIDADE"
Gerar "17" quando o tipo de afastamento for igual a "ABORTO_NAO_CRIMINOSO"
*/

def getTipoAfastamento = { classificacao ->
  retornar = '1'
  valores = [
    [classificacao: "LICENCA_COM_VENCIMENTOS", codigo: 2],
    [classificacao: "ACIDENTE_DE_TRABALHO_PREVIDENCIA", codigo: 3],
    [classificacao: "SERVICO_MILITAR", codigo: 4],
    [classificacao: "LICENCA_MATERNIDADE", codigo: 5],
    [classificacao: "AUXILIO_DOENCA_PREVIDENCIA", codigo: 6],
    [classificacao: "LICENCA_SEM_VENCIMENTOS", codigo: 7],
    [classificacao: "DEMITIDO", codigo: 8],
    [classificacao: "APOSENTADORIA_POR_INVALIDEZ", codigo: 9],
    [classificacao: "ACIDENTE_DE_TRABALHO_EMPREGADOR", codigo: 10],
    [classificacao: "ACIDENTE_DE_TRAJETO_PREVIDENCIA", codigo: 11],
    [classificacao: "DOENCA_DO_TRABALHO_PREVIDENCIA", codigo: 12],
    [classificacao: "ACIDENTE_DE_TRAJETO_EMPREGADOR", codigo: 13],
    [classificacao: "AUXILIO_DOENCA_EMPREGADOR", codigo: 14],
    [classificacao: "DOENCA_DO_TRABALHO_EMPREGADOR", codigo: 15],
    [classificacao: "PRORROGACAO_DA_LICENCA_MATERNIDADE", codigo: 16],
    [classificacao: "ABORTO_NAO_CRIMINOSO", codigo: 17]
  ]
  
  valores.each { destino ->
    if (destino.classificacao == classificacao) {
      retornar = destino.codigo
    }
  }
  return retornar
    }

def getNivelCurso = { classificacao ->
  
  valores = [
    [classificacao: "Ensino Fundamental", codigo: 1],
    [classificacao: "Ensino Médio", codigo: 2],
    [classificacao: "Ensino Profissionalizante", codigo: 3],
    [classificacao: "Graduação", codigo: 4],
    [classificacao: "Especialização", codigo: 5],
    [classificacao: "MBA", codigo: 6],
    [classificacao: "Mestrado", codigo: 7],
    [classificacao: "Doutorado", codigo: 8],
    [classificacao: "Pós Doutorado", codigo: 9],
    [classificacao: "Mãe social (Lei 7.644/1987)", codigo: 1]
  ]
  
  valores.each { destino ->
    if (destino.classificacao == classificacao) {
      classificacao = destino.codigo
    } 
  }
  return classificacao
}

/*
Descrição Tipo Matricula
Se o tipo de cargo for igual a “1”, então gerar “Servidor Efetivo”.
Se o tipo de cargo for igual a “2”, se o campo “cargoEfetivoComissionado” for igual a “1” então gerar “Efetivo em Cargo Comissionado” senão gerar “Servidor Comissionado”.
Se o tipo de cargo for igual a “3”, então gerar “Emprego Público”.
Se o tipo de cargo for igual a “6”, então gerar “Agente Político”.
*/

def getDescricaoTipoMatricula = { tipoCargo, efetivoCargoComissionado ->
  
  valores = [
    [classificacao: "Servidor Efetivo", tipoCargo: 1],
    [classificacao: "Servidor Comissionado", tipoCargo: 2],
    [classificacao: "Emprego Público", tipoCargo: 3],
    [classificacao: "Agente Político", tipoCargo: 6]
  ]
  
  valores.each { destino ->
    if (destino.tipoCargo == tipoCargo) {
      if (tipoCargo == 2 && efetivoCargoComissionado == 1) {
        tipoCargo = "Efetivo em Cargo Comissionado"
      } else {
        tipoCargo = destino.classificacao
      }
    }
  }
  
  return tipoCargo
}

def removerCaracteresEspeciais = { texto ->
  return texto.expressao(~/[à|á|ã|â]/).substituirPor("a")
  .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|É]/).substituirPor("E")
  .expressao(~/[É|É]/).substituirPor("")
  .expressao(~/[í]/).substituirPor("i")
  .expressao(~/[Í]/).substituirPor("I")
  .expressao(~/[õ|ó|ô]/).substituirPor("o")
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú]/).substituirPor("u")
  .expressao(~/[Ú|Ü]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  .expressao(~/["]/).substituirPor("")
  .expressao(~/  /).substituirPor(" ")
  .expressao(~/[”]/).substituirPor("")
  .expressao(~/[“]/).substituirPor("")
  .expressao(~/[”]/).substituirPor("")
  .expressao(~/[,|~\\~\|~\/~\|-|–|_|•|*|.|!|'|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("")
}

exportar(
  formatarData: formatarData,
  formatarDataHora: formatarDataHora,
  converterYearmonthParaLocalDate: converterYearmonthParaLocalDate,
  primeiroDiaCompetenciaFormatoAnoMesDia: primeiroDiaCompetenciaFormatoAnoMesDia,
  ultimoDiaCompetenciaFormatoAnoMesDia: ultimoDiaCompetenciaFormatoAnoMesDia,
  formatarValor: formatarValor,
  dataValida: dataValida,
  adicionarHoras: adicionarHoras,
  
  obterPrimeiraLetra: obterPrimeiraLetra,
  obterPrimeiraLetraTransferencia: obterPrimeiraLetraTransferencia,
  obterSeparador: obterSeparador,
  apararString: apararString,
  removerCaracteresEspeciais: removerCaracteresEspeciais,
  
  buscarTodasMatriculas: buscarTodasMatriculas,
  buscarIncrementalMatriculas: buscarIncrementalMatriculas,
  
  buscarTodosHistoricosMatricula: buscarTodosHistoricosMatricula,
  buscarIncrementalHistoricosMatricula: buscarIncrementalHistoricosMatricula,
  
  getTipoAfastamento: getTipoAfastamento,
  getDescricaoTipoMatricula: getDescricaoTipoMatricula,
  getTipoMatriculaPorClassificacao: getTipoMatriculaPorClassificacao,
  getNivelCurso: getNivelCurso,
  
  enviarAoTransparenciaFly: enviarAoTransparenciaFly,
  isEstagioObrigatorio: isEstagioObrigatorio,
  converterBoolean: converterBoolean,
  concatenarFuncionarioId: concatenarFuncionarioId
)
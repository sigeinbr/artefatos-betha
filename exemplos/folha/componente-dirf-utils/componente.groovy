//Alterado em 17/01/2025 por André Brunelli #FOL-69498

//Fontes
fonteMatriculas = Dados.pessoal.v2.matriculas
fonteRemuneracoes = Dados.folha.v2.remuneracoes


def getIdMatricula = { numero, contrato ->
  def idMatricula
  def filtro
  if (contrato == null || contrato == 0 || contrato == '0') {
    idMatricula = fonteMatriculas.busca(primeiro: true, criterio: "codigoMatricula.numero = '${numero.toString().trim()}' and codigoMatricula.contrato is null", campos: "id")?.id
    return idMatricula
  }
  idMatricula = fonteMatriculas.busca(primeiro: true, criterio: "codigoMatricula.numero = '${numero.toString().trim()}' and codigoMatricula.contrato = '${contrato.toString().trim()}'", campos: "id")?.id
  return idMatricula
}


def deNaturezaParaTipoMatricula = { natureza ->
  switch (natureza) {
    case '0561':
    return "'FUNCIONARIO','ESTAGIARIO'";
    break;
    case '3533':
    return "'APOSENTADO','PENSIONISTA'";
    break;
    case '0588':
    return "'AUTONOMO'";
    case '1889':
    return "'FUNCIONARIO','ESTAGIARIO','APOSENTADO','PENSIONISTA','AUTONOMO'";
    break;
  }
}


def getDescricaoNatureza = { natureza ->
  switch (natureza) {
    case '0561':
    return 'Rendimento do Trabalho Assalariado';
    break;
    case '3533':
    return 'Aposentadoria, Reserva, Reforma ou Pensão Pagos por Previdência Pública';
    break;
    case '0588':
    return 'Rendimento do Trabalho sem Vínculo Empregatício';
    break;
  }
}


def getGrauParentesco = { value ->
    def grau = "10"
    switch(value) {
      case "FILHO":
      grau = "04";
      break
      case "CONJUGE":
      grau = "03";
      break
      case "ENTEADO":
      grau = "06";
      break
      case "PAI_MAE":
      grau = "08";
      break
    }
  return grau
}


def addLinha = { value, file = null, create = false ->
  if (create) {
    def nomeArquivo = "DIRF.txt"
    file = Arquivo.novo(nomeArquivo, 'txt', [encoding: 'iso-8859-1'])
  }
  file.escrever(value)
  file.novaLinha()
  
  return file
}

def removeAcentosMethod(String value) {
  if (value == null) return value
  String stringValue = value
  
  replaced = ['À': 'A', 'Á': 'A', 'Â': 'A', 'Ã': 'A', 'Ä': 'A', 'È': 'E', 'É': 'E', 'Ê': 'E', 'Ë': 'E', 'Í': 'I', 'Ì': 'I', 'Î': 'I', 'Ï': 'I', 'Ù': 'U', 'Ú': 'U', 'Û': 'U', 'Ü': 'U', 'Ò': 'O', 'Ó': 'O', 'Ô': 'O', 'Õ': 'O', 'Ö': 'O', 'Ñ': 'N', 'Ç': 'C', 'ª': 'A', 'º': 'O', '§': 'S', '³': '3', '²': '2', '¹': '1', 'à': 'a', 'á': 'a', 'â': 'a', 'ã': 'a', 'ä': 'a', 'è': 'e', 'é': 'e', 'ê': 'e', 'ë': 'e', 'í': 'i', 'ì': 'i', 'î': 'i', 'ï': 'i', 'ù': 'u', 'ú': 'u', 'û': 'u', 'ü': 'u', 'ò': 'o', 'ó': 'o', 'ô': 'o', 'õ': 'o', 'ö': 'o', 'ñ': 'n', 'ç': 'c']
  
  replaced.each { el ->
    stringValue = stringValue.replaceAll(el.key, el.value)
  }
  return stringValue
}

def parseDouble = { value ->
  if (!value.isNumber()) return 0
  return Double.parseDouble(value)
}


def parseBigDecimal = { value ->
    if (value.toString().trim() == '') return 0.00
    int divisor = countLeftZeros(value.toString().trim())
    def valor = value.toString().toBigDecimal()
    if (divisor > 0 ) valor = valor / 100;

    def valorString = valor.toString()
    if (valorString.length() < 3) return valor
    if (valorString.indexOf('.') < 0 && valorString.indexOf(',')) {
        valor = valorString.substring(0, valorString.length() - 2) + '.' + valorString.substring(valorString.length() - 2, valorString.length())
    }
    return valor.toBigDecimal()
}

def countLeftZeros(String str) {
    if (str == null || str.isEmpty()) {
        return 0
    }

    int count = 0
    for (String c : str.toCharArray()) {
        if (c == '0') {
            count++
        } else {
            break // Para de contar ao encontrar o primeiro caractere diferente de '0'
        }
    }
    return count
}



def valorString = { valorNumerico ->
  if (!valorNumerico.toString().isNumber()) return ''
  
  def decimalValorNumerico = valorNumerico.toDouble().round(2).abs()
  
  def retorno = decimalValorNumerico.toString().replaceAll(/(\d*).(\d*)/, { valor, inteiros, digitos -> "${inteiros}${digitos.padRight(2, '0')}" })
  
  return retorno
}


def removeAcentos = { String value -> removeAcentosMethod(value) }


def buscaPaginadaMetodo(List objectList, Map params) {
  //Verifica os parâmetros
  try {
    params.max = params.max.toInteger()
    params.offset = params.offset.toInteger()
  } catch (Exception exceptionInstance) {
    params.max = 100
    params.offset = 0
  }
  //Verifica os parâmetros, se não estiverem informados define um padrão...
  if (params.max <= 0) {
    params.max = 100
  }
  //Verifica o total de itens da lista
  def objectInstanceTotal = objectList.size()
  
  if (objectInstanceTotal < params.offset.toInteger()) return []
  
  //verify offset.
  if (params.offset < 0 || params.offset > objectInstanceTotal) {
    params.offset = 0
  }
  //Verifica o total de itens a busca a partir do offset.
  Integer bordeInteger = params.max + params.offset
  if (bordeInteger > objectInstanceTotal) {
    bordeInteger = objectInstanceTotal
  }
  
  //Extrai uma sublista dos itens conforme parametros (max, offset)
  def objectSubList = objectList.subList(params.offset, bordeInteger)
  
  return objectSubList
}


def buscaPaginada = { List objectList, Map params ->
  return buscaPaginadaMetodo(objectList, params)
}


def buscaEventos = { folha, configuracaoEventos ->
  def eventos = fonteRemuneracoes.buscaEventosDaFolha(parametros: ["idFolha": folha])
  .groupBy { el -> [id: configuracaoEventos.find { it.codigo == el.codigoEvento }?.id, tipo: el.tipo, classificacaoEvento: el.classificacaoEvento, valorReferencia: el.valorReferencia, valorCalculado: el.valorCalculado, replicado: el.replicado, descricaoEvento: el.descricaoEvento] }
  .collect { k, v ->
    [
      id                 : k.id,
      tipo               : k.tipo,
      classificacaoEvento: k.classificacaoEvento,
      valorReferencia    : k.valorReferencia,
      valorCalculado     : k.valorCalculado,
      replicado          : k.replicado,
      descricaoEvento    : k.descricaoEvento
    ]
  }
  
  return eventos
}


def formataCpf = { value ->
  try {
    return value.replaceAll(/(\d{3}).*(\d{3}).*(\d{3}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4 -> "$grupo1.$grupo2.$grupo3-$grupo4" }
  } catch (ignore) {
    return value
  }  
  
}


def formataNome = { value ->
  return removeAcentos(value).toUpperCase().substring(0, Math.min(value.length(), 60))
  
}

def formataCnpj = { value ->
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


def getCodigoConfiguracaoQuadro = { campo ->
  def configuracaoItems = [
    ["campoDirf": "TOTAL_REND_INC_FERIAS", "quadro": "0301"],
    ["campoDirf": "CONTRIB_PREV_OFICIAL", "quadro": "0302"],
    
    ["campoDirf": "CONTRIB_PREV_PRIVADA", "quadro": "030301"],
    ["campoDirf": "CONTRIB_FAPI", "quadro": "030302"],
    ["campoDirf": "CONTRIB_FUND_PREV_SERVIDOR_PUBLICO", "quadro": "030303"],
    ["campoDirf": "CONTRIB_ENTE_PUBLICO_PATROCINADOR", "quadro": "030304"],
    
    ["campoDirf": "PENSAO_ALIMENTICIA", "quadro": "030401"],
    ["campoDirf": "PENSAO_ALIMENTICIA_13_SALARIO", "quadro": "030402"],
    
    ["campoDirf": "IRRF", "quadro": "0305"],
    
    ["campoDirf": "REND_ISENTOS", "quadro": ""],
    ["campoDirf": "PARC_ISENTA_APOSENT", "quadro": "040101"],
    
    ["campoDirf": "PARC_ISENTA_APOSENT_13_SALARIO", "quadro": "0402"],
    
    ["campoDirf": "DIARIAS_AJUDAS_CUSTO", "quadro": "0403"],
    
    ["campoDirf": "PROV_APOSENT_MOLESTIA_GRAVE", "quadro": "040401"],
    ["campoDirf": "PROV_APOSENT_MOLESTIA_GRAVE_13_SALARIO", "quadro": "040402"],
    
    ["campoDirf": "LUCROS_DIVIDENDOS", "quadro": "0405"],
    
    ["campoDirf": "VALORES_PAGOS_TITULAR_SOCIO_EMPRESA", "quadro": "0406"],
    
    ["campoDirf": "INDENIZ_RESC_CONTRATO_TRABALHO", "quadro": "040701"],
    ["campoDirf": "INDENIZ_RESC_CONTRATO_TRABALHO_13_SALARIO", "quadro": "040702"],
    
    //["campoDirf": "REND_ISENTOS_OUTROS_JUROS_MORA_RECEBIDOS", "quadro": "0408"],  JUROS DE MORA
    
    ["campoDirf": "REND_ISENTOS_OUTROS", "quadro": "040901"],
    ["campoDirf": "REND_ISENTOS_OUTROS_MEDICO_RESIDENTE", "quadro": "040902"],
    
    ["campoDirf": "TOTAL_REND_13_SALARIO", "quadro": "050101"],
    ["campoDirf": "IRRF_13_SALARIO", "quadro": "0502"],
    ["campoDirf": "CONTRIB_PREV_OFICIAL_13_SALARIO", "quadro": "05010201"],
    ["campoDirf": "CONTRIB_PREV_PRIVADA_13_SALARIO", "quadro": "0501020201"],
    ["campoDirf": "CONTRIB_FAPI_13_SALARIO", "quadro": "0501020202"],
    ["campoDirf": "CONTRIB_FUND_PREV_SERVIDOR_PUBLICO_13_SALARIO", "quadro": "0501020203"],
    ["campoDirf": "CONTRIB_ENTE_PUBLICO_PATROCINADOR_13_SALARIO", "quadro": "0501020204"],
    
    ["campoDirf": "REND_SUJ_TRIB_EXCLUSIVA_OUTROS_13_SALARIO", "quadro": "050301"],
    ["campoDirf": "REND_SUJ_TRIB_EXCLUSIVA_OUTROS_13_SALARIO_MEDICO_RESIDENTE", "quadro": "050302"],
    
    ["campoDirf": "RRA_TOTAL_RENDIMENTOS_TRIBUTAVEIS", "quadro": "0601"],
    ["campoDirf": "RRA_EXCLUSAO_DESP_ACAO_JUDICIAL", "quadro": "0602"],
    ["campoDirf": "RRA_DEDUCAO_CONTRIB_PREV_OFICIAL", "quadro": "0603"],
    ["campoDirf": "RRA_DEDUCAO_PENSAO_ALIMENTICIA", "quadro": "0604"],
    ["campoDirf": "RRA_IRRF", "quadro": "0605"],
    ["campoDirf": "RRA_RENDIMENTOS_ISENTOS", "quadro": "0606"],
    ["campoDirf": "INFORMACOES_COMPLEMENTARES", "quadro": "0700"],
    ["campoDirf": "ABONO_PECUNIARIO", "quadro": "ABOPEC"]
  ]
  return configuracaoItems.find { el -> el.campoDirf == campo }?.quadro
}


def setConfiguracoesVazias = {
  def configuracoes = ['0301', '0302', '030301', '030302', '030303', '030304', '030401', '030402', '0305', '040101', '0402', '0403', '040401', '040402', '0405', '0406', '040701', '040702', '0408', '040901', '040902', '050101', '05010201', '0501020201', '0501020202', '0501020203', '0501020204', '0502', '050301', '050302', '0601', '0602', '0603', '0604', '0605', '0606', '0700', 'ABOPEC']
  
  def configuracoesVazias = [:]
  
  for (configuracao in configuracoes) {
    configuracoesVazias[configuracao] = []
  }
  
  return configuracoesVazias
}

def montaRegistroDirf = { anoBase ->
  String identificador = ''
  if (anoBase == 2018) identificador = 'T17BS45'
  if (anoBase == 2019) identificador = 'AT65HD8'
  if (anoBase == 2020) identificador = 'VR4QLM8'
  if (anoBase == 2021) identificador = 'XJFSFHB'
  if (anoBase == 2022) identificador = 'ARNZRXP'
  if (anoBase == 2023) identificador = 'B3VH8RQ'
  if (anoBase == 2024) identificador = 'R6GP3ZA'
  if (anoBase == 2025) identificador = 'F4Q51M4'
  
  return "Dirf|${anoBase.plus(1)}|${anoBase}|N||${identificador}|"
}


exportar(getIdMatricula: getIdMatricula,
         deNaturezaParaTipoMatricula: deNaturezaParaTipoMatricula,
         addLinha: addLinha,
         removeAcentos: removeAcentos,
         parseDouble: parseDouble,
         parseBigDecimal: parseBigDecimal,
         valorString: valorString,
         buscaPaginada: buscaPaginada,
         buscaEventos: buscaEventos,
         formataCpf: formataCpf,
         formataCnpj: formataCnpj,
         getDescricaoNatureza: getDescricaoNatureza,
         getCodigoConfiguracaoQuadro: getCodigoConfiguracaoQuadro,
         setConfiguracoesVazias: setConfiguracoesVazias,
         montaRegistroDirf: montaRegistroDirf,
         formataNome: formataNome,
         getGrauParentesco: getGrauParentesco
        )
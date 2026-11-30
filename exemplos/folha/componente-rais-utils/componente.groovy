//Criado por André Brunelli em 28/01/2020

//Fontes
def fonteMatriculas = Dados.pessoal.v2.matriculas
def fonteRemuneracoes = Dados.folha.v2.remuneracoes
def fonteMotivosRescisao = Dados.folha.v2.motivosRescisao
def fontePaises = Dados.pessoal.v2.paises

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


def addLinha = { value, file = null, create = false, anoBase = 0 ->
  if (create) {
    def nomeArquivo = "RAIS${anoBase}.txt"
    file = Arquivo.novo(nomeArquivo, 'txt', [encoding: 'iso-8859-1']);
  }
  file.escrever(value)
  file.novaLinha()
  
  return file
  
};
  
  def iniciaArquivo = { anoBase ->
    def nomeArquivo = "RAIS${anoBase}.txt"
    def file = Arquivo.novo(nomeArquivo, 'txt', [encoding: 'iso-8859-1']);
    
    return file
  };
    
    
    String removeAcentosMethod(String value) {
      if (value == null) return value;
      String stringValue = value
      
      LinkedHashMap replaced = ['À': 'A', 'Á': 'A', 'Â': 'A', 'Ã': 'A', 'Ä': 'A', 'È': 'E', 'É': 'E', 'Ê': 'E', 'Ë': 'E', 'Í': 'I', 'Ì': 'I', 'Î': 'I', 'Ï': 'I', 'Ù': 'U', 'Ú': 'U', 'Û': 'U', 'Ü': 'U', 'Ò': 'O', 'Ó': 'O', 'Ô': 'O', 'Õ': 'O', 'Ö': 'O', 'Ñ': 'N', 'Ç': 'C', 'ª': 'A', 'º': 'O', '§': 'S', '³': '3', '²': '2', '¹': '1', 'à': 'a', 'á': 'a', 'â': 'a', 'ã': 'a', 'ä': 'a', 'è': 'e', 'é': 'e', 'ê': 'e', 'ë': 'e', 'í': 'i', 'ì': 'i', 'î': 'i', 'ï': 'i', 'ù': 'u', 'ú': 'u', 'û': 'u', 'ü': 'u', 'ò': 'o', 'ó': 'o', 'ô': 'o', 'õ': 'o', 'ö': 'o', 'ñ': 'n', 'ç': 'c']
      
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
  def valor = value.toString().toBigDecimal()
  def valorString = valor.toString()
  if (valorString.length() < 3) return valor
  if (valorString.indexOf('.') < 0 && valorString.indexOf(',')) {
    valor = valorString.substring(0, valorString.length() - 2) + '.' + valorString.substring(valorString.length() - 2, valorString.length())
  }
  return valor.toBigDecimal()
}


def valorString = { valorNumerico ->
  if (!valorNumerico.toString().isNumber()) return ''
  
  BigDecimal decimalValorNumerico = Numeros.arredonda(valorNumerico.toBigDecimal(), 2)
  
  return decimalValorNumerico.toString().replaceAll(/(\d*).(\d*)/, { valor, inteiros, digitos -> "${inteiros}${digitos.padRight(2, '0')}" })
}

def removeAcentos = { String value -> removeAcentosMethod(value) }

static buscaPaginadaMetodo(List objectList, Map params) {
  //Verifica os parâmetros
  try {
    params.max = params.max.toInteger()
    params.offset = params.offset.toInteger()
  } catch (ignore) {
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
  def eventos = fonteRemuneracoes.buscaEventosDaFolha(campos: "id, tipo, classificacaoEvento, valorReferencia, valorCalculado, replicado, descricaoEvento", parametros: ["idFolha": folha])
  .groupBy { el ->
    [id        : configuracaoEventos.find {
      it.codigo == el.codigoEvento
    }?.id, tipo: el.tipo, classificacaoEvento: el.classificacaoEvento, valorReferencia: el.valorReferencia, valorCalculado: el.valorCalculado, replicado: el.replicado, descricaoEvento: el.descricaoEvento]
  }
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

def formataCnpj = { value ->
  try {
    return value.replaceAll(/(\d{2}).*(\d{3}).*(\d{3}).*(\d{4}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4, grupo5 -> "$grupo1.$grupo2.$grupo3/$grupo4-$grupo5" }
  } catch (ignore) {
    return value
  }
}

def preenche = { valor, int quantidade, String completar = ' ', String lado = 'D', boolean seVazioGerarBrancos = false ->
  if (seVazioGerarBrancos && (valor == null || valor.length() == 0)) return ' '.multiply(quantidade)
  
  def str = !valor || valor == null ? '' : valor
  
  str = str.toString()
  
  if (str.length() >= quantidade) return str
  
  if (lado.startsWith('E')) {
    return str.padLeft(quantidade, completar)
  }
  
  return str.padRight(quantidade, completar)
  
}

def formataData = { data, formato ->
  try {
    return Datas.formatar(data, formato)
  } catch (e) {
    return preenche('', formato.length(), '0')
  }
}

def buscaCodigoPaisRAIS = { nome, naturalizado = false ->
  
  def filter = "nome = '${nome}'"
  
  def pais = fontePaises.busca(primeiro: true, criterio: filter, campos: "sigla3C")
  
  def sigla3c = pais?.sigla3C ? pais?.sigla3C : 'BRA'
  
  if (naturalizado) return 20
  def codigoPaisRAIS = [
    'BRA': 10, 'ARG': 21, 'BOL': 22, 'CHL': 23, 'PRY': 24, 'URY': 25, 'VEN': 26, 'COL': 27, 'PER': 28, 'ECU': 29, 'DEU': 30, 'BEL': 31, 'BMU': 32, 'CYM': 32, 'GBR': 32, 'BRB': 32, 'CAN': 34, 'ESP': 35, 'USA': 36, 'ASM': 36, 'MCO': 37, 'FRA': 37, 'CHE': 38, 'SMR': 39, 'VAT': 39, 'ITA': 39, 'HTI': 40, 'JPN': 41, 'MAC': 42, 'CHN': 42, 'KOR': 43, 'PRK': 43, 'RUS': 44, 'PRT': 45, 'PAK': 46, 'IND': 47, 'GUY': 48, 'CRI': 48, 'SUR': 48, 'NPL': 49, 'TWN': 49, 'LBN': 49, 'EGY': 49, 'MDV': 49, 'KGZ': 49, 'SYR': 49, 'MNG': 49, 'LKA': 49, 'AFG': 49, 'MYS': 49, 'BRN': 49, 'THA': 49, 'BGD': 49, 'TJK': 49, 'TUR': 49, 'VNM': 49, 'MMR': 49, 'TCD': 49, 'KHM': 49, 'SGP': 49, 'TLS': 49, 'ISL': 51, 'MDA': 51, 'IRL': 51, 'LVA': 51, 'AUT': 51, 'UKR': 51, 'ALB': 51, 'MLT': 51, 'NOR': 51, 'HUN': 51, 'LIE': 51, 'LTU': 51, 'LUX': 51, 'NLD': 51, 'HRV': 51, 'AND': 51, 'DNK': 51, 'GRC': 51, 'SVN': 51, 'CZE': 51, 'SWE': 51, 'FIN': 51, 'POL': 51, 'SVK': 51, 'ROM': 51, 'CYP': 51, 'EST': 51, 'AGO': 60, 'COG': 61, 'COD': 61, 'ZAF': 62, 'TZA': 70, 'SEN': 70, 'MWI': 70, 'SLE': 70, 'MLI': 70, 'SWZ': 70, 'SOM': 70, 'MAR': 70, 'MRT': 70, 'ZMB': 70, 'SDN': 70, 'NAM': 70, 'UGA': 70, 'NER': 70, 'NGA': 70, 'ZWE': 70, 'CAF': 70, 'KEN': 70, 'TGO': 70, 'MOZ': 70, 'TUN': 70, 'GNQ': 70, 'LBY': 70, 'LBR': 70, 'LSO': 70, 'GIN': 70, 'ERI': 70, 'DZA': 70, 'ETH': 70, 'MDG': 70, 'BWA': 70, 'DJI': 70, 'GAB': 70, 'GMB': 70, 'GNB': 70, 'GHA': 70, 'CIV': 70, 'CMR': 70, 'ESH': 70, 'COM': 70, 'BEN': 70, 'BDI': 70, 'CUB': 80, 'CPV': 80, 'DMA': 80, 'SYC': 80, 'BTN': 80, 'MKD': 80, 'BIH': 80, 'BGR': 80, 'TON': 80, 'TTO': 80, 'BLZ': 80, 'TKM': 80, 'BHR': 80, 'TUV': 80, 'BHS': 80, 'AZE': 80, 'ARE': 80, 'AUS': 80, 'UZB': 80, 'VUT': 80, 'ARM': 80, 'SAU': 80, 'ATG': 80, 'BFA': 80, 'SLV': 80, 'FJI': 80, 'STP': 80, 'MHL': 80, 'MUS': 80, 'LAO': 80, 'MEX': 80, 'FSM': 80, 'KIR': 80, 'JOR': 80, 'ISR': 80, 'IRQ': 80, 'IRN': 80, 'NRU': 80, 'IDN': 80, 'NIC': 80, 'SLB': 80, 'YEM': 80, 'NZL': 80, 'OMN': 80, 'PLW': 80, 'PAN': 80, 'PNG': 80, 'HND': 80, 'PRI': 80, 'GTM': 80, 'QAT': 80, 'GRD': 80, 'GEO': 80, 'DOM': 80, 'PHL': 80, 'RWA': 80, 'LCA': 80, 'KNA': 80, 'VCT': 80, 'JAM': 80
  ]
  return codigoPaisRAIS[sigla3c] ? codigoPaisRAIS[sigla3c] : 80
}

def buscaGrauInstrucaoRAIS = { grau, situacao ->
  if (grau == null || situacao == null) return '01';
  
  switch (grau) {
    case "NAO_ALFABETIZADO":
    return "01";
    break;
    case "ALFABETIZADO":
    return "01";
    break;
    case "ENSINO_FUNDAMENTAL_ANOS_INICIAIS":
    if (situacao == "INCOMPLETO") return "02";
    return "03";
    break;
    case "ENSINO_FUNDAMENTAL_ANOS_FINAIS":
    if (situacao == "INCOMPLETO") return "04";
    return "05";
    break;
    case "ENSINO_MEDIO":
    if (situacao == "INCOMPLETO") return "06";
    return "07";
    break;
    case "ENSINO_PROFISSIONALIZANTE":
    if (situacao == "INCOMPLETO") return "06";
    return "07";
    break;
    case "ENSINO_SUPERIOR_SEQUENCIAL":
    if (situacao == "INCOMPLETO") return "08";
    return "09";
    break;
    case "GRADUACAO_BACHARELADO":
    if (situacao == "INCOMPLETO") return "08";
    return "09";
    break;
    case "GRADUACAO_LICENCIATURA":
    if (situacao == "INCOMPLETO") return "08";
    return "09";
    break;
    case "GRADUACAO_TECNOLOGIA":
    if (situacao == "INCOMPLETO") return "08";
    return "09";
    break;
    case "POS_GRADUACAO_ESPECIALIZACAO":
    return "09";
    break;
    case "POS_GRADUACAO_MBA":
    return "09";
    break;
    case "POS_GRADUACAO_HONORIS_CAUSA":
    return "09";
    break;
    case "POS_GRADUACAO_MESTRADO":
    if (situacao == "INCOMPLETO") return "09";
    return "10";
    break;
    case "POS_GRADUACAO_DOUTORADO":
    if (situacao == "INCOMPLETO") return "10";
    return "11";
    break;
    case "POS_DOUTORADO_HABILITACAO":
    if (situacao == "INCOMPLETO") return "10";
    return "11";
    break;
    case "POS_DOUTORADO_LIVRE_DOCENCIA":
    if (situacao == "INCOMPLETO") return "10";
    return "11";
    break;
    case "POS_DOUTORADO_NOTORIO_SABER":
    if (situacao == "INCOMPLETO") return "10";
    return "11";
    break;
  }
  
}

def tipoSalarioContratual = { unidadePagamento ->
  switch (unidadePagamento) {
    case 'MENSALISTA':
    return 1
    break;
    case 'QUINZENALISTA':
    return 2
    break;
    case 'SEMANALISTA':
    return 3
    break;
    case 'DIARISTA':
    return 4
    break;
    case 'HORISTA':
    return 5
    break;
    case 'TAREFEIRO':
    return 6
    default: 7
  }
}

def quantidadeHorasSemana = { horasSemana ->
  if (!horasSemana.toString().isNumber()) return '00'
  
  return horasSemana.toInteger().toString().padLeft(2, '0')
  
}

def buscaCodigoDesligamentoRAIS = { motivoRescisaoId, dataRescisao, anoBase ->
  
  if (motivoRescisaoId == null) return '00'
  
  if (dataRescisao == null) return '00'
  
  if (Datas.ano(dataRescisao) > anoBase) return '00'
  
  def classificacaoRais = fonteMotivosRescisao.busca(primeiro: true, criterio: "id = ${motivoRescisaoId}", campos: "classificacaoRais")?.classificacaoRais
  
  if (classificacaoRais == null) return '00'
  
  def classificacoesRais = [
    'RESCISAO_COM_JUSTA_CAUSA_INICIATIVA_EMPREGADOR_OU_DEMISSAO_SERVIDOR'        : '10',
    'RESCISAO_SEM_JUSTA_CAUSA_INICIATIVA_EMPREGADOR_OU_EXONERACAO'               : '11',
    'TERMINO_CONTRATO'                                                           : '12',
    'RESCISAO_COM_JUSTA_CAUSA_INICIATIVA_EMPREGADO_INDIRETA'                     : '20',
    'RESCISAO_SEM_JUSTA_CAUSA_INICIATIVA_EMPREGADO_OU_EXONERACAO_PEDIDO_SERVIDOR': '21',
    'POSSE_OUTRO_CARGO_INACUMULAVEL'                                             : '22',
    'TRANSFERENCIA_MESMA_OU_OUTRA_EMPRESA_COM_ONUS'                              : '30',
    'TRANSFERENCIA_MESMA_OU_OUTRA_EMPRESA_SEM_ONUS'                              : '31',
    'READAPTACAO'                                                                : '32',
    'CESSAO'                                                                     : '33',
    'REDISTRIBUICAO'                                                             : '34',
    'MUDANCA_REGIME_TRABALHISTA'                                                 : '40',
    'REFORMA_MILITAR'                                                            : '50',
    'FALECIMENTO'                                                                : '60',
    'FALECIMENTO_ACIDENTE_TRABALHO'                                              : '62',
    'FALECIMENTO_ACIDENTE_TRAJETO'                                               : '63',
    'FALECIMENTO_DOENCA_PROFISSIONAL'                                            : '64',
    'APOSENTADORIA_TEMPO_CONTRIBUICAO_COM_RESCISAO'                              : '70',
    'APOSENTADORIA_TEMPO_CONTRIBUICAO_SEM_RESCISAO'                              : '71',
    'APOSENTADORIA_IDADE_COM_RESCISAO'                                           : '72',
    'APOSENTADORIA_INVALIDEZ_ACIDENTE_TRABALHO'                                  : '73',
    'APOSENTADORIA_INVALIDEZ_DOENCA_PROFISSIONAL'                                : '74',
    'APOSENTADORIA_COMPULSORIA'                                                  : '75',
    'APOSENTADORIA_INVALIDEZ_EXCETO_DOENCA_ACIDENTE_TRABALHO'                    : '76',
    'APOSENTADORIA_IDADE_SEM_RESCISAO'                                           : '78',
    'APOSENTADORIA_ESPECIAL_COM_RESCISAO'                                        : '79',
    'APOSENTADORIA_ESPECIAL_SEM_RESCISAO'                                        : '80'
  ]
  
  return classificacoesRais[classificacaoRais]
}

def buscaCodigoRacaRais = { raca ->
  def racas = ['INDIGENA': 1,
               'BRANCA'  : 2,
               'PRETA'   : 4,
               'AMARELA' : 6,
               'PARDA'   : 8]
  
  return racas[raca] ? racas[raca] : 9
}

def buscaCodigoDeficienciaRais = { deficiencia ->
  def deficiencias = [
    'FISICA'     : 1,
    'MOTORA'     : 1,
    'OUTRA'      : 1,
    'AUDITIVA'   : 2,
    'VISUAL'     : 3,
    'AUTISMO'    : 4,
    'MENTAL'     : 4,
    'INTELECTUAL': 4,
    'MULTIPLA'   : 5,
    'REABILITADO': 6]
  
  return deficiencias[deficiencia] ? deficiencias[deficiencia] : 0
}


def buscaCodigoSexoRais = { sexo ->
  if (sexo.equals('MASCULINO')) return 1
  if (sexo.equals('FEMININO')) return 2
  
  return 0
}

def buscaCodigoTipoAdmissaoRais = { tipoAdmissao, primeiroEmprego = false, responsabilidadePagamento = null ->
  
  boolean ehPrimeiroEmprego = primeiroEmprego ? primeiroEmprego : false
  
  
  def tiposAdmissao = [
    'ADMISSAO'     : 1,
    'TRANSFERENCIA': 4,
    'SUBSTITUICAO' : 1
  ]
  
  def codigoTipo = tiposAdmissao[tipoAdmissao]
  
  if (codigoTipo == 1 && primeiroEmprego) return 1
  if (codigoTipo == 1 && !primeiroEmprego) return 2
  
  return tiposAdmissao[tipoAdmissao] ? tiposAdmissao[tipoAdmissao] : 1
  
}

def buscaCamposEventosRais = { configuracaoRais ->
  def eventos = []
  eventos = (configuracaoRais.FERIAS_INDENIZADAS_RECISAO +
             configuracaoRais.DISSIDIO +
             configuracaoRais.GRATIFICACOES +
             configuracaoRais.VALOR_CONTRIBUICAO_ASSOCIATIVA_PRIMEIRA_OCORRENCIA +
             configuracaoRais.VALOR_CONTRIBUICAO_ASSOCIATIVA_SEGUNDA_OCORRENCIA +
             configuracaoRais.VALOR_CONTRIBUICAO_SINDICAL +
             configuracaoRais.VALOR_CONTRIBUICAO_ASSISTENCIAL +
             configuracaoRais.VALOR_CONTRIBUICAO_CONFEDERATIVA
            )
  
  return eventos.flatten()
  
  
}

def buscaNumeroMesAno = { String mesExtenso ->
  if (!mesExtenso) return ''
  def mesesDoAno = [
    'JANEIRO'  : 1,
    'FEVEREIRO': 2,
    'MARCO'    : 3,
    'ABRIL'    : 4,
    'MAIO'     : 5,
    'JUNHO'    : 6,
    'JULHO'    : 7,
    'AGOSTO'   : 8,
    'SETEMBRO' : 9,
    'OUTUBRO'  : 10,
    'NOVEMBRO' : 11,
    'DEZEMBRO' : 12
  ]
  
  return mesesDoAno[mesExtenso]
}

def buscaCodigoTipoSistemaControlePonto = { String tipoSistemaControlePonto ->
  if (!tipoSistemaControlePonto) return ''
  def tiposSistemaControlePonto = [
    'ESTABELECIMENTO_NAO_ADOTOU_SISTEMA_NENHUM_MES_DEZ_CELETISTAS'          : 1,
    'ESTABELECIMENTO_ADOTOU_SISTEMA_MANUAL'                                 : 2,
    'ESTABELECIMENTO_ADOTOU_SISTEMA_MECANICO'                               : 3,
    'ESTABELECIMENTO_ADOTOU_SREP_PORTARIA_1510'                             : 4,
    'ESTABELECIMENTO_ADOTOU_SISTEMA_NAO_ELETRONICO_ALTERNATIVO_PORTARIA_373': 5,
    'ESTABELECIMENTO_ADOTOU_SISTEMA_ELETRONICO_ALTERNATIVO_PORTARIA_373'    : 6
  ]
  
  return tiposSistemaControlePonto[tipoSistemaControlePonto]
}

def buscaCodigoNaturezaJuridica = { String natureza ->
  def naturezas = ['ORGAO_EXECUTIVO_FEDERAL'                                         : 1015,
                   'ORGAO_EXECUTIVO_ESTADUAL'                                        : 1023,
                   'ORGAO_EXECUTIVO_MUNICIPAL'                                       : 1031,
                   'ORGAO_LEGISLATIVO_FEDERAL'                                       : 1040,
                   'ORGAO_LEGISLATIVO_ESTADUAL'                                      : 1058,
                   'ORGAO_LEGISLATIVO_MUNICIPAL'                                     : 1066,
                   'ORGAO_JUDICIARIO_FEDERAL'                                        : 1074,
                   'ORGAO_JUDICIARIO_ESTADUAL'                                       : 1082,
                   'AUTARQUIA_FEDERAL'                                               : 1104,
                   'AUTARQUIA_ESTADUAL'                                              : 1112,
                   'AUTARQUIA_MUNICIPAL'                                             : 1120,
                   'FUNDACAO_FEDERAL'                                                : 1139,
                   'FUNDACAL_ESTADUAL'                                               : 1147,
                   'FUNDACAL_MUNICIPAL'                                              : 1155,
                   'ORGAO_AUTONOMO_FEDERAL'                                          : 1163,
                   'ORGAO_AUTONOMO_ESTADUAL'                                         : 1171,
                   'ORGAO_AUTONOMO_MUNICIPAL'                                        : 1180,
                   'COMISSAO_POLINACIONAL'                                           : 1198,
                   'FUNDO_PUBLICO'                                                   : 1201,
                   'ASSOCIACAO_PUBLICA'                                              : 1210,
                   'CONSORCIO_PUBLICO_DIREITO_PRIVADO'                               : 1228,
                   'ESTADO_OU_DISTRITO_FEDERAL'                                      : 1236,
                   'MUNICIPIO'                                                       : 1244,
                   'FUNDACAO_PUBLICA_DIREITO_PRIVADO_FEDERAL'                        : 1252,
                   'FUNDACAO_PUBLICA_DIREITO_PRIVADO_ESTADUAL_OU_DISTRITO_FEDERAL'   : 1260,
                   'FUNDACAO_PUBLICA_DIREITO_PRIVADO_MUNICIPAL'                      : 1279,
                   'EMPRESA_PUBLICA'                                                 : 2011,
                   'SOCIEDADE_ECONOMIA_MISTA'                                        : 2038,
                   'SOCIEDADE_ANONIMA_ABERTA'                                        : 2046,
                   'SOCIEDADE_ANONIMA_FECHADA'                                       : 2054,
                   'SOCIEDADE_EMPRESARIA_LIMITADA'                                   : 2062,
                   'SOCIEDADE_EMPRESARIA_NOME_COLETIVO'                              : 2070,
                   'SOCIEDADE_EMPRESARIA_COMANDITA_SIMPLES'                          : 2089,
                   'SOCIEDADE_EMPRESARIA_COMANDITA_ACOES'                            : 2097,
                   'SOCIEDADE_CONTA_PARTICIPACAO'                                    : 2127,
                   'SOCIEDADE_EMPRESARIO_INDIVIDUAL'                                 : 2135,
                   'COOPERATIVA'                                                     : 2143,
                   'CONSORCIO_SOCIEDADES'                                            : 2151,
                   'GRUPO_SOCIEDADES'                                                : 2160,
                   'ESTABELECIMENTO_SOCIEDADE_ESTRANGEIRA'                           : 2178,
                   'ESTABELECIMENTO_EMPRESA_BINACIONAL_ARGENTINO_BRASILEIRA'         : 2194,
                   'EMPRESA_DOMICILIADA_ESTRANGEIRO'                                 : 2216,
                   'CLUBE_FUNDO_INVESTIMENTO'                                        : 2224,
                   'SOCIEDADE_SIMPLES_PURA'                                          : 2232,
                   'SOCIEDADE_SIMPLES_LIMITADA'                                      : 2240,
                   'SOCIEDADE_SIMPLES_NOME_COLETIVO'                                 : 2259,
                   'SOCIEDADE_SIMPLES_COMANDITA_SIMPLES'                             : 2267,
                   'EMPRESA_BINACIONAL'                                              : 2275,
                   'CONSORCIO_EMPREGADORES'                                          : 2283,
                   'CONSORCIO_SIMPLES'                                               : 2291,
                   'EMPRESA_INDIVIDUAL_RESPONSABILIDADE_LIMITADA_NATUREZA_EMPRESARIA': 2305,
                   'EMPRESA_INDIVIDUAL_RESPONSABILIDADE_LIMITADA_NATUREZA_SIMPLES'   : 2313,
                   'SOCIEDADE_UNIPESSOAL_ADVOGADOS'                                  : 2321,
                   'COOPERATIVAS_CONSUMO'                                            : 2330,
                   'SERVICO_NOTARIAL_REGISTRAL'                                      : 3034,
                   'FUNDACAO_PRIVADA'                                                : 3069,
                   'SERVICO_SOCIAL_AUTONOMO'                                         : 3077,
                   'CONDOMINIO_EDILICIO'                                             : 3085,
                   'COMISSAO_CONCILIACAO_PREVIA'                                     : 3107,
                   'ENTIDADE_MEDIACAO_ARBITRAGEM'                                    : 3115,
                   'ENTIDADE_SINDICAL'                                               : 3131,
                   'ESTABELECIMENTO_FUNDACAO_ASSOCIACAO_ESTRANGEIRA'                 : 3204,
                   'FUNDACAO_ASSOCIACAO_DOMICILIADA_EXTERIOR'                        : 3212,
                   'ORGANIZACAO_RELIGIOSA'                                           : 3220,
                   'COMUNIDADE_INDIGENA'                                             : 3239,
                   'FUNDO_PRIVADO'                                                   : 3247,
                   'ORGAO_DIRECAO_NACIONAL_PARTIDO_POLITICO'                         : 3255,
                   'ORGAO_DIRECAO_REGIONAL_PARTIDO_POLITICO'                         : 3263,
                   'ORGAO_DIRECAO_LOCAL_PARTIDO_POLITICO'                            : 3271,
                   'COMITE_FINANCEIRO_PARTIDO_POLITICO'                              : 3280,
                   'FRENTE_PLEBISCITARIA_REFERENDARIA'                               : 3298,
                   'ORGANIZACAO_SOCIAL'                                              : 3301,
                   'DEMAIS_CONDOMINIOS'                                              : 3310,
                   'ASSOCIACAO_PRIVADA'                                              : 3999,
                   'EMPRESA_INDIVIDUAL_IMOBILIARIA'                                  : 4014,
                   'SEGURADO_ESPECIAL'                                               : 4022,
                   'CONTRIBUINTE_INDIVIDUAL'                                         : 4081,
                   'CANDIDATO_CARGO_POLITICO_ELETIVO'                                : 4090,
                   'LEILOEIRO'                                                       : 4111,
                   'PRODUTOR_RURAL'                                                  : 4120,
                   'ORGANIZACAO_INTERNACIONAL'                                       : 5010,
                   'REPRESENTACAO_DIPLOMATICA_ESTRANGEIRA'                           : 5029,
                   'OUTRAS_INSTITUICOES_EXTRATERRITORIAIS'                           : 5037]
  
  return naturezas[natureza]
}


exportar(
  iniciaArquivo : iniciaArquivo,
  addLinha : addLinha,
  removeAcentos : removeAcentos,
  parseDouble : parseDouble,
  parseBigDecimal : parseBigDecimal,
  valorString : valorString,
  buscaPaginada : buscaPaginada,
  buscaEventos  : buscaEventos,
  formataCpf : formataCpf,
  formataCnpj : formataCnpj,
  formataData : formataData,
  preenche : preenche,
  buscaCodigoPaisRAIS : buscaCodigoPaisRAIS,
  buscaGrauInstrucaoRAIS : buscaGrauInstrucaoRAIS,
  tipoSalarioContratual : tipoSalarioContratual,
  quantidadeHorasSemana : quantidadeHorasSemana,
  buscaCodigoDesligamentoRAIS : buscaCodigoDesligamentoRAIS,
  buscaCodigoRacaRais : buscaCodigoRacaRais,
  buscaCodigoDeficienciaRais : buscaCodigoDeficienciaRais,
  buscaCodigoSexoRais : buscaCodigoSexoRais,
  buscaCodigoTipoAdmissaoRais : buscaCodigoTipoAdmissaoRais,
  buscaCamposEventosRais : buscaCamposEventosRais,
  buscaCodigoTipoSistemaControlePonto : buscaCodigoTipoSistemaControlePonto,
  buscaNumeroMesAno : buscaNumeroMesAno,
  buscaCodigoNaturezaJuridica : buscaCodigoNaturezaJuridica
)



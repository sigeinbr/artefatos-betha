/**
*
* Arquivo commons conterá todos os campos que fazem formatações de valores, maps communs no arquivo, etc.
* Ex: preencherComZeroEsquerda, etc.
*
**/

// Datas

def getParseData = { data ->
  if (data instanceof String || data == null) {
    if (data == "" || data == null) {
      return Date.parse("yyyy-MM-dd", "1800-01-01");
    }
    data = Date.parse("yyyy-MM-dd", data);
  }
  return data
}

def isDataValida = { data ->
  if (data == null) {
    return false;
  }
  data = getParseData(data)
  return data.formatar('yyyy-MM-dd') != "1800-01-01"
}

def primeiroUltimoDiaCompetencia = { competencia ->
  
  def ano = Datas.ano(competencia)
  def mes = Datas.mes(competencia)
  def mesPosterior = Datas.mes(Datas.adicionaMeses(competencia, 1))
  
  def primeiroDiaCompetencia = Datas.data(ano, mes, 1)
  def competenciaUltimoDia = Datas.removeDias(Datas.data(ano, mesPosterior, 1), 1)
  if (mes == 12) {
    competenciaUltimoDia = Datas.data(ano, mes, 31)
  }
  
  return [
    primeiroDia         : primeiroDiaCompetencia,
    ultimoDia           : competenciaUltimoDia,
    primeiroDiaFormatado: primeiroDiaCompetencia.formatar('yyyy-MM-dd'),
    ultimoDiaFormatado  : competenciaUltimoDia.formatar('yyyy-MM-dd'),
    yearMonth           : competencia.formatar('yyyy-MM')
  ]
}

def converterYearmonthParaLocalDate = { competencia ->
  def mesAno = competencia.toString().split('-')
  return Datas.data(mesAno[0].toInteger(), mesAno[1].toInteger(), 1)
}

// Mapas
def getTipoProcessamento = { tipoProcessamento ->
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
    MENSAL                 : getTipoProcessamento(tipoProc).isMensal,
    DECIMO_TERCEIRO_SALARIO: getTipoProcessamento(tipoProc).isDecimoTerceiro,
    FERIAS                 : getTipoProcessamento(tipoProc).isFerias,
    RESCISAO               : getTipoProcessamento(tipoProc).isRescisao,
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
  
  //    return TIPO_PROCESSAMENTO[tipoProc] ? TIPO_PROCESSAMENTO[tipoProc] && SUBTIPO_PROCESSAMENTO[subTipoProc] ?: false : false
}

def getTipoInscricao = { tipoInscricao ->
  def TIPOS_INSCRICAO = [
    CNPJ: "1",
    CEI : "2",
    CPF : "3"
  ]
  return TIPOS_INSCRICAO[tipoInscricao]
}

def getTipoRecolhimento = { tipoRecolhimento ->
  def TIPOS_RECOLHIMENTO = [
    RECOLHIMENTO_FGTS_INFORMACOES_PREVIDENCIA           : "115",
    RECOLHIMENTO_PARCELAMENTO_FGTS                      : "307",
    RECOLHIMENTO_PARCELAMENTO_FGTS_CONTRATADO_CCFGTS    : "327",
    RECOLHIMENTO_DECLARACAO_FGTS_INFORMACOES_PREVIDENCIA: "650"
  ]
  return TIPOS_RECOLHIMENTO[tipoRecolhimento]
}

def getIndicadorRecolhimentoFgts = { indicadorRecolhimentoFgts ->
  def INDICADORES_RECOLHIMENTO_FGTS = [
    NO_PRAZO                    : "1",
    EM_ATRASO                   : "2",
    EM_ATRASO_ACAO_FISCAL       : "3",
    INDIVIDUALIZACAO            : "5",
    INDIVIDUALIZACAO_ACAO_FISCAL: "6"
  ]
  return INDICADORES_RECOLHIMENTO_FGTS[indicadorRecolhimentoFgts]
}

def getModalidade = { modalidade ->
  def MODALIDADES = [
    BRANCO                                        : "",
    DECLARACAO_FGTS_PREVIDENCIA                   : "1",
    CONFIRMACAO_RETIFICACAO_INFORMACOES_ANTERIORES: "9"
  ]
  return MODALIDADES[modalidade]
}

def getIndicadorRecolhimentoPrevidencia = { indicadorRecolhimento ->
  def INDICADORES_RECOLHIMENTO_PREVIDENCIA = [
    NO_PRAZO     : "1",
    EM_ATRASO    : "2",
    NAO_GERAR_GPS: "3"
  ]
  return INDICADORES_RECOLHIMENTO_PREVIDENCIA[indicadorRecolhimento]
}

def getVinculoEmpregaticioSefip = { vinculoEmpregaticio ->
  def VINCULOS_EMPREGATICIOS_SEFIP = [
    EMPREGADO                              : "01",
    TRABALHADOR_NAO_VINCULADO_RGPS_COM_FGTS: "03",
    CONTRATO_PRAZO_DETERMINADO             : "04",
    MENOR_APRENDIZ                         : "07",
    AGENTE_PUBLICO                         : "12",
    AGENTE_POLITICO                        : "19",
    SERVIDOR_PUBLICO_COMISSAO              : "20",
    SERVIDOR_PUBLICO_EFETIVO               : "21"
  ]
  return VINCULOS_EMPREGATICIOS_SEFIP[vinculoEmpregaticio]
}

def getOcorrenciaSefip = { ocorrencia ->
  return [
    EXPOSTO_APOSENTADORIA_15_ANOS: "02",
    EXPOSTO_APOSENTADORIA_20_ANOS: "03",
    EXPOSTO_APOSENTADORIA_25_ANOS: "04"
  ][ocorrencia] ?: '01'
}

def ocorrenciaSefipOutrasEmpresas = { ocorrencia ->
  return [
    EXPOSTO_APOSENTADORIA_15_ANOS: "06",
    EXPOSTO_APOSENTADORIA_20_ANOS: "07",
    EXPOSTO_APOSENTADORIA_25_ANOS: "08"
  ][ocorrencia] ?: "05"
}

def ocorrenciaAfastamentoAntecedentePrevidencia = { ocorrencia ->
  return [
    "00": "05",
    "01": "05",
    "02": "06",
    "03": "07",
    "04": "08",
  ][ocorrencia]
}

def getClassificacaoSefip = { classificacao ->
  def CLASSIFICACOES_SEFIP = [
    //AFASTAMENTO_DEFINITIVO
    RESCISAO_COM_JUSTA_CAUSA_INICIATIVA_EMPREGADOR                              : "H",
    RESCISAO_SEM_JUSTA_CAUSA_EMPREGADOR_INCLUSIVE_ANTECIPADA                    : "I1",
    RESCISAO_CULPA_RECIPROCA_OU_FORCA_MAIOR                                     : "I2",
    RESCISAO_TERMINO_CONTRATO                                                   : "I3",
    RESCISAO_SEM_JUSTA_CAUSA_EMPREGADO_DOMESTICO_INICIATIVA_EMPREGADOR          : "I4",
    RESCISAO_CONTRATO_INICIATIVA_EMPREGADO                                      : "J",
    RESCISAO_PEDIDO_EMPREGADO_OU_EMPREGADOR_COM_JUSTA_CAUSA_MENOS_UM_ANO_SERVICO: "K",
    OUTROS_MOTIVOS_RESCISAO                                                     : "L",
    MUDANCA_REGIME_ESTATUTARIO                                                  : "M",
    TRANSFERENCIA_MESMA_EMPRESA                                                 : "N1",
    TRANSFERENCIA_OUTRA_EMPRESA                                                 : "N2",
    PROVENIENTE_TRANSFERENCIA_MESMA_OU_OUTRA_EMPRESA                            : "N3",
    FALECIMENTO                                                                 : "S2",
    FALECIMENTO_ACIDENTE_TRABALHO                                               : "S3",
    APOSENTADO                                                                  : "U1",
    APOSENTADORIA                                                               : "U1",
    APOSENTADORIA_POR_INVALIDEZ                                                 : "U3",
    APOSENTADORIA_INVALIDEZ                                                     : "U3",
    CEDENCIA                                                                    : "N2",
    
    //AFASTAMENTO_TEMPORARIO
    LICENCA_MATERNIDADE                                                         : "Q1",
    PRORROGACAO_DA_LICENCA_MATERNIDADE                                          : "Q2",
    ABORTO_NAO_CRIMINOSO                                                        : "Q3",
    ADOCAO_GUARDA_JUDICIAL_DE_CRIANCA                                           : "Q4",
    SERVICO_MILITAR                                                             : "R",
    MANDATO_SINDICAL                                                            : "W",
    LICENCA_SEM_VENCIMENTOS                                                     : "X",
    LICENCA_NAO_REMUNERADA                                                      : "X",
    MANDATO_ELEITORAL_SEM_REMUNERACAO                                           : "X",
    SUSPENSAO_DE_PAGAMENTO_DE_SERVIDOR_PUBLICO_POR_NAO_RECADASTRAMENTO          : "X",	
    QUALIFICACAO_AFASTAMENTO_POR_SUSPENSAO_DO_CONTRATO_DE_ACORDO_COM_ARTIGO_17  : "X",
    QUALIFICACAO_AFASTAMENTO_POR_SUSPENSAO_DO_CONTRATO_DE_ACORDO_COM_ARTIGO_19  : "X",
    PRORROGACAO_DA_LICENCA_MATERNIDADE_11_770                                   : "Y",
    LICENCA_COM_VENCIMENTOS                                                     : "Y",
    ACOMPANHAR_MEMBRO_DA_FAMILIA_ENFERMO                                        : "Y",
    AUSENCIA_LEGAL                                                              : "Y",
    CANDIDATO_A_CARGO_ELETIVO                                                   : "Y",
    CARCERE                                                                     : "Y",
    MANDATO_ELEITORAL_COM_REMUNERACAO                                           : "Y",
    MULHER_VITIMA_DE_VIOLENCIA_LEI_MARIA_DA_PENHA                               : "Y",
    SERVIDOR_PUBLICO_EM_DISPONIBILIDADE                                         : "Y",
    CANDIDATO_A_CARGO_ELETIVO_CELETISTA                                         : "Y",
    LICENCA_COM_VENCIMENTOS_LIBERDADE_DA_EMPRESA_ACT                            : "Y",
    MANDATO_ELETIVO_PARA_CARGO_EM_COMISSAO                                      : "Y",
    PARTICIPACAO_CONSELHO_CNPS_LEI_8_213_1991                                   : "Y",
    REPRESENTANTE_SINDICAL                                                      : "Y",
    SUSPENSAO_DO_CONTRATO_LEI_14_020_2020_CORONAVIRUS                           : "Y",
    TRABALHADOR_AVULSO_IMPEDIMENTO_DE_CONCORRENCIA_A_ESCALA                     : "Y",
    TRABALHADOR_AVULSO_INATIVIDADE_DE_TRABALHO_MAIOR_QUE_90_DIAS                : "Y",
    EXERCICIO_EM_OUTRO_ORGAO_DE_SERVIDOR_OU_EMPREGADO_PUBLICO_CEDIDO            : "Y",	
    AUXILIO_DOENCA_PREVIDENCIA                                                  : "P1",
    AUXILIO_DOENCA_EMPREGADOR                                                   : "P3",
    DOENCA_DO_TRABALHO_EMPREGADOR                                               : "O3",
    ACIDENTE_DE_TRAJETO_EMPREGADOR                                              : "O3",
    ACIDENTE_DE_TRABALHO_EMPREGADOR                                             : "O3",
    DOENCA_DO_TRABALHO_PREVIDENCIA                                              : "O1",
    ACIDENTE_DE_TRAJETO_PREVIDENCIA                                             : "O1",
    ACIDENTE_DE_TRABALHO_PREVIDENCIA                                            : "O1",
    
    //SEFIP_RETORNO
    Q1                                                                          : "Z1",
    Q2                                                                          : "Z1",
    Q3                                                                          : "Z1",
    Q4                                                                          : "Z1",
    Q5                                                                          : "Z1",
    Q6                                                                          : "Z1",
    O1                                                                          : "Z2",
    O2                                                                          : "Z3",
    R                                                                           : "Z4",
    P1                                                                          : "Z5",
    P2                                                                          : "Z5",
    P3                                                                          : "Z5",
    U3                                                                          : "Z5",
    W                                                                           : "Z5",
    X                                                                           : "Z5",
    Y                                                                           : "Z5",
    O3                                                                          : "Z6",
    
    //NÃO DEVE GERAR GFIP
    FERIAS                                                                      : "NAO_GERAR_MOVIMENTACAO",
    FALTA                                                                       : "NAO_GERAR_MOVIMENTACAO",
    SUSPENSAO_DISCIPLINAR_ART474_CLT                                            : "NAO_GERAR_MOVIMENTACAO",
    SUSPENSAO_DO_CONTRATO_ART476_CLT                                            : "NAO_GERAR_MOVIMENTACAO",
    REINTEGRACAO_SEM_PERDAS_DIREITO                                             : "NAO_GERAR_MOVIMENTACAO"
  ]
  return CLASSIFICACOES_SEFIP[classificacao]
}

// Funções para formatações
def conversorNullForString = { texto ->
  return texto == null || texto == "null" ? "" : texto
}

def getPreencherComEspacosEsquerda = { texto, tamanho ->
  texto = conversorNullForString(texto)
  return Caracteres.repetir(" ", tamanho - texto.size()) + texto
}

def getPreencherComEspacoDireita = { texto, tamanho ->
  texto = texto.toString()
  texto = conversorNullForString(texto)
  return texto + Caracteres.repetir(" ", tamanho - texto.size())
}

def getPreencherZerosEsquerda = { numero, tamanho ->
  return Caracteres.repetir('0', tamanho - numero.size()) + numero
}

def getPreencherZerosDireita = { numero, tamanho ->
  return numero + Caracteres.repetir('0', tamanho - numero.size())
}

def getApenasNumeros = { texto ->
  return texto.expressao(~/[0-9]+/).concatenarValoresEncontrados()
}

def apenasCaracteres = { texto ->
  return texto.expressao(~/^[a-zA-Z]+$/).substituirPor("")
}

def apenasCaracteresENumeros = { texto ->
  return texto.expressao(~/[a-zA-Z0-9 ]/).concatenarValoresEncontrados()
}

def contemTresCaracteresSequencial = { texto ->
  def array = texto.split("")
  
  def before = null
  def after = null
  def validate = false
  
  for (int i = 0; i < array.size(); i++) {
    def first = i == 0
    def last = i == (array.size() - 1)
    
    if (!first && !last) {
      before = array[i - 1]
      def current = array[i]
      after = array[i + 1]
      
      validate = before == current && current == after
    }
    
    if (validate) {
      break
    }
  }
  return validate
}

def removerExcessoEspacoBranco = { texto ->
  return texto.expressao(~/^\s+|\s+$|\s+(?=\s)/).substituirPor("")
}

def getRemoverCaracterEspeciais = { texto ->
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
  .expressao(~/  /).substituirPor(" ")
  .expressao(~/[,|~\\~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("")
}

def validarCnpj = { texto ->
  def cnpj = texto.expressao(~/[0-9]+/).concatenarValoresEncontrados()
  if (cnpj.size() != 14) {
    imprimir "CNPJ inválido ou não informado: '" + cnpj + "'"
    return ""
  }
  return cnpj
}

def validaCpf = { texto ->
  def cpf = texto.expressao(~/[0-9]+/).concatenarValoresEncontrados()
  if (cpf.size() != 11) {
    imprimir "CPF inválido ou não informado: '" + cpf + "'"
    return ""
  }
  return cpf
}


def getValidarInscricaoCpfOuCnpj = { inscricao, texto ->
  if (inscricao == "CPF") {
    return validaCpf(texto)
  }
  if (inscricao == "CNPJ") {
    return validarCnpj(texto)
  }
  return ""
}


def getEnumValue = { item ->
  return item != null && item != "" ? item.get("descricao") : ""
}

def getValidarCep = { texto ->
  def cep = texto.expressao(~/[0-9]+/).concatenarValoresEncontrados()
  
  def listCep = ["20000000", "30000000", "70000000", "80000000"]
  if (listCep.contains(cep) || cep.size() != 8) {
    imprimir "CEP inválido ou não informado: '" + cep + "'"
    return ""
  }
  
  return cep
}

def getValidarTelefone = { texto ->
  if (texto.vazio()) {
    return ""
  }
  
  def telefone = texto.expressao(~/[0-9]+/).concatenarValoresEncontrados()
  
  def listDdd = (11..99).toArray()
  
  def ddd = telefone.take(2)
  def numeroTelefone = telefone.drop(2)
  
  if (!listDdd.contains(ddd.toInteger())) {
    imprimir "DDD do telefone inválido ou não informado: '" + ddd + "'"
    return ""
  }
  
  if (numeroTelefone.size() < 7) {
    imprimir "Telefone deve mais do que 7 números"
    return ""
  }
  
  return telefone
}

def getFormatarCompetencia = { competencia ->
  return competencia != null ? competencia.formatar("yyyyMM") : ""
}

def getFormatarData = { data ->
  return data != null ? Datas.formatar(data, "ddMMyyyy") : null
}

def getFormatarCnpj = { nrCnpj ->
  return nrCnpj != null ? (nrCnpj.substring(0, 2) + "." + nrCnpj.substring(2, 5) + "." + nrCnpj.substring(5, 8) + "/" + nrCnpj.substring(8, 12) + "-" + nrCnpj.substring(12, 14)) : null
}

// Fontes de dados commons
def getFonteDados = { fonte ->
  def versao = "v2"
  def MAP_FONTE_DADOS = [
    fonteDadosEntidade         : Dados["pessoal"][versao].entidade,
    configuracaoEncargosSociais: Dados["pessoal"][versao].manutencaoEstabelecimento,
    fonteEncargosInssFgts      : Dados["folha"][versao].encargosInssFgts,
    fonteAfastamentos          : Dados["pessoal"][versao].afastamentos,
    fonteGfipMatricula         : Dados["folha"][versao].gfipMatricula,
    fonteRemuneracoes          : Dados["folha"][versao].remuneracoes,
    fonteMotivosRescisao       : Dados["folha"][versao].motivosRescisao,
    fonteHistoricoMatricula    : Dados["pessoal"][versao].historicoMatricula,
    fonteServicoAutonomo       : Dados["folha"][versao].servicoAutonomo,
    fonteParametrosGerais      : Dados["folha"][versao].parametrosGerais
  ]
  return MAP_FONTE_DADOS[fonte]
}

def getValidarPis = { pis ->
  pis = getApenasNumeros(pis)
  if (pis.size() != 11) {
    imprimir "PIS/PASEP inválido ou não informado: '" + pis + "'"
    return ""
  }
  return pis
}

def getValidarNome = { nome, campo ->
  nome = getRemoverCaracterEspeciais(nome)
  nome = removerExcessoEspacoBranco(nome)
  nome = apenasCaracteresENumeros(nome)
  
  if (contemTresCaracteresSequencial(nome)) {
    imprimir "Não é permitido três ou mais caracteres iguais consecutivos no nome do(a) $campo"
    return ""
  }
  
  return nome
}

def getValidarMunicipio = { municipio ->
  municipio = getRemoverCaracterEspeciais(municipio)
  municipio = removerExcessoEspacoBranco(municipio)
  municipio = apenasCaracteresENumeros(municipio)
  
  if (contemTresCaracteresSequencial(municipio)) {
    imprimir "Não é permitido três ou mais caracteres iguais consecutivos no município"
    return ""
  }
  
  return municipio
}

def getValidarBairro = { bairro ->
  bairro = getRemoverCaracterEspeciais(bairro)
  bairro = removerExcessoEspacoBranco(bairro)
  //    bairro = commonsSefip.getApenasCaracteresENumeros(bairro)
  
  if (contemTresCaracteresSequencial(bairro)) {
    imprimir "Não é permitido três ou mais caracteres iguais consecutivos no bairro"
    return ""
  }
  
  return bairro
}

def getValidarSiglaEstado = { uf ->
  def listaUfsEstados = ["AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", "RR", "RO", "RJ", "RN", "RS", "SC", "SP", "SE", "TO"]
  
  if (!listaUfsEstados.contains(uf)) {
    imprimir "Sigla " + uf + " incorreta"
    return ""
  }
  
  return uf
}

def getValidarLogradouro = { logradouro ->
  logradouro = getRemoverCaracterEspeciais(logradouro)
  logradouro = removerExcessoEspacoBranco(logradouro)
  logradouro = apenasCaracteresENumeros(logradouro)
  
  if (contemTresCaracteresSequencial(logradouro)) {
    imprimir "Não é permitido três ou mais caracteres iguais consecutivos no logradouro"
    return ""
  }
  
  return logradouro
}

// Validação geral para afastamentos
def getCriarFiltroBuscarAfastamentos = { competencia, idMatricula, isRecisao=false ->
  
  if (isRecisao) {
    primeiroDiaCompetencia = Datas.data(competencia.ano, 1, 1).format("yyyy-dd-MM")
  } else {
    primeiroDiaCompetencia = primeiroUltimoDiaCompetencia(competencia).primeiroDiaFormatado
  }
  
  def dataFimCompetencia = primeiroUltimoDiaCompetencia(competencia).ultimoDiaFormatado
 
  def contemAfastamentosCompetencia = "(inicioAfastamento >= $primeiroDiaCompetencia and inicioAfastamento <= $dataFimCompetencia)"
  def contemRetornosCompetencia = "(fimAfastamento >= $primeiroDiaCompetencia and fimAfastamento <= $dataFimCompetencia)"
  def contemAfastamentosPeriodo = "(inicioAfastamento <= $primeiroDiaCompetencia and (fimAfastamento >= $dataFimCompetencia or fimAfastamento is null))"
  
  return "decorrente not in ('FERIAS') and matricula.id = $idMatricula and (($contemAfastamentosCompetencia or $contemRetornosCompetencia) or $contemAfastamentosPeriodo)"
}

def getAfastamentos = { camposAfastamento, filtroAfastamentos ->
  return getFonteDados('fonteAfastamentos').busca(campos: camposAfastamento, criterio: filtroAfastamentos).collect { it }
}

//Função para buscar informação do parâmetro de isenção patronal
def getIsencaoInssPatronalAfastamento = {
  def parametroGeral = getFonteDados('fonteParametrosGerais').buscaParametroCalculo(campos: "isencaoInssPatronalAfastamento", primeiro: true, parametros: [limit: 1])
  if (parametroGeral) {
    return parametroGeral.isencaoInssPatronalAfastamento
  }
  return null
}

def getSelecaoFolhasFolhasSegundoParametros = { tipo, subTipo, isConselheiro ->
  def proc = processamento(tipo, subTipo)
  def combinacao = [
    "MENSAL"                 : [
      "INTEGRAL"    : [
        [tipoProcessamento: "MENSAL", subTipoProcessamento: "INTEGRAL"],
        [tipoProcessamento: "RESCISAO", subTipoProcessamento: "INTEGRAL"],
        [tipoProcessamento: "DECIMO_TERCEIRO_SALARIO", subTipoProcessamento: "ADIANTAMENTO"],
      ],
      "COMPLEMENTAR": [
        [tipoProcessamento: "MENSAL", subTipoProcessamento: "INTEGRAL"],
        [tipoProcessamento: "MENSAL", subTipoProcessamento: "COMPLEMENTAR"],
        [tipoProcessamento: "RESCISAO", subTipoProcessamento: "INTEGRAL"],
        [tipoProcessamento: "RESCISAO", subTipoProcessamento: "COMPLEMENTAR"],
        [tipoProcessamento: "DECIMO_TERCEIRO_SALARIO", subTipoProcessamento: "ADIANTAMENTO"],
      ]
    ],
    "DECIMO_TERCEIRO_SALARIO": [
      "INTEGRAL": [[tipoProcessamento: "DECIMO_TERCEIRO_SALARIO", subTipoProcessamento: "INTEGRAL"]]
    ]
  ]
  
  List resultado = combinacao[tipo] ? combinacao[tipo][subTipo] ?: [] : []
  if (!resultado.isEmpty() && isConselheiro && !proc.isDecimoTerceiro) {
    resultado << [tipoProcessamento: "DECIMO_TERCEIRO_SALARIO", subTipoProcessamento: "INTEGRAL"]
  }
  
  return resultado
}

Scripts.exportar(
  isDataValida: isDataValida,
  getTipoProcessamento: getTipoProcessamento,
  subTipoProcessamento: subTipoProcessamento,
  getTipoInscricao: getTipoInscricao,
  getTipoRecolhimento: getTipoRecolhimento,
  getIndicadorRecolhimentoFgts: getIndicadorRecolhimentoFgts,
  getModalidade: getModalidade,
  getIndicadorRecolhimentoPrevidencia: getIndicadorRecolhimentoPrevidencia,
  getVinculoEmpregaticioSefip: getVinculoEmpregaticioSefip,
  getOcorrenciaSefip: getOcorrenciaSefip,
  getOcorrenciaSefipOutrasEmpresas: ocorrenciaSefipOutrasEmpresas,
  getClassificacaoSefip: getClassificacaoSefip,
  getPreencherComEspacosEsquerda: getPreencherComEspacosEsquerda,
  getPreencherComEspacoDireita: getPreencherComEspacoDireita,
  getPreencherZerosEsquerda: getPreencherZerosEsquerda,
  getPreencherZerosDireita: getPreencherZerosDireita,
  getApenasNumeros: getApenasNumeros,
  getApenasCaracteres: apenasCaracteres,
  getApenasCaracteresENumeros: apenasCaracteresENumeros,
  getContemTresCaracteresSequencial: contemTresCaracteresSequencial,
  getRemoverExcessoEspacoBranco: removerExcessoEspacoBranco,
  getRemoverCaracterEspeciais: getRemoverCaracterEspeciais,
  getValidarInscricaoCpfOuCnpj: getValidarInscricaoCpfOuCnpj,
  getEnumValue: getEnumValue,
  getValidarCep: getValidarCep,
  getValidarTelefone: getValidarTelefone,
  getFormatarCompetencia: getFormatarCompetencia,
  getFormatarData: getFormatarData,
  getFormatarCnpj: getFormatarCnpj,
  getFonteDados: getFonteDados,
  getValidarNome: getValidarNome,
  getValidarMunicipio: getValidarMunicipio,
  getValidarBairro: getValidarBairro,
  getValidarSiglaEstado: getValidarSiglaEstado,
  getValidarLogradouro: getValidarLogradouro,
  getValidarPis: getValidarPis,
  getCriarFiltroBuscarAfastamentos: getCriarFiltroBuscarAfastamentos,
  getAfastamentos: getAfastamentos,
  getIsencaoInssPatronalAfastamento: getIsencaoInssPatronalAfastamento,
  converterYearmonthParaLocalDate: converterYearmonthParaLocalDate,
  primeiroUltimoDiaCompetencia: primeiroUltimoDiaCompetencia,
  getSelecaoFolhasFolhasSegundoParametros: getSelecaoFolhasFolhasSegundoParametros,
  processamento: processamento,
  ocorrenciaAfastamentoAntecedentePrevidencia: ocorrenciaAfastamentoAntecedentePrevidencia,
  getParseData: getParseData
)
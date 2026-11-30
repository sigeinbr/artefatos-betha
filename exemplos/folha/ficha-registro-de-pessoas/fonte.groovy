// --- COMPONENTES E FONTES ---
def UtilParam = importar('utilitario_parametro')

def esquema = [  
  nome              : Esquema.caracter,
  dataNascimento    : Esquema.caracter,
  cidade            : Esquema.caracter,
  nacionalidade     : Esquema.caracter,
  pai               : Esquema.caracter,
  mae               : Esquema.caracter,
  estadoCivil       : Esquema.caracter,
  sexo              : Esquema.caracter,
  tipoSanguineo     : Esquema.caracter,
  raca              : Esquema.caracter,
  deficiencia       : Esquema.caracter,
  cpf               : Esquema.caracter,
  pisPasep          : Esquema.caracter,
  identidadeNro     : Esquema.caracter,
  orgaoEmissor      : Esquema.caracter,
  ufEmissor         : Esquema.caracter,
  dataExpedicao     : Esquema.caracter,
  ctps              : Esquema.caracter,
  serieCtps         : Esquema.caracter,
  siglaCtps         : Esquema.caracter,
  dataExpedicaoCtps : Esquema.caracter,
  tituloEleitor     : Esquema.caracter,
  zona              : Esquema.caracter,
  secao             : Esquema.caracter,
  reservista        : Esquema.caracter,
  habilitacao       : Esquema.caracter,
  vencimentoCnh     : Esquema.caracter,
  endereco          : Esquema.caracter,
  numero            : Esquema.caracter,
  cidadeEndereco    : Esquema.caracter,
  bairro            : Esquema.caracter,
  cep               : Esquema.caracter,
  complemento       : Esquema.caracter,
  telefone          : Esquema.caracter,
  email             : Esquema.caracter,
  grauEscolaridade  : Esquema.caracter,
]

def fonte = Dados.dinamico.v2.novo(esquema)
def fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
def pessoaSelecao = parametros.pessoaSelecao?.selecionado

def camposPessoa = "id, nome, cpf, dataNascimento, estadoNaturalidade, nacionalidade, estadoCivil, sexo, tipoSanguineo, raca, numeroPisPasep, numeroRgIdentidade, orgaoEmissorRg, ufRg, dataEmissaoRg, numeroCarteiraTrabalho, serieCarteiraTrabalho, ufCarteiraTrabalho, dataEmissaoCarteiraTrabalho, numeroTituloEleitor, zonaTituloEleitor, secaoTituloEleitor, numeroCertificadoReservista, numeroCnh, dataVencimentoCnh, grauEscolaridade, situacaoGrauEscolaridade"

fontePessoaFisica.busca(criterio: "id = ${pessoaSelecao}", campos: camposPessoa).each { pessoa ->
  
  def filiacao    = getFiliacao(pessoa.id, fontePessoaFisica) ?: nulo
  def endereco    = getEndereco(pessoa.id, fontePessoaFisica) ?: nulo
  
  def dados = [
    nome              : pessoa.nome,
    dataNascimento    : formatarDataValida(pessoa.dataNascimento),
    cidade            : formatarEndereco(endereco) ?: "",
    nacionalidade     : pessoa.nacionalidade,
    pai               : filiacao.pai,
    mae               : filiacao.mae,
    estadoCivil       : pessoa.estadoCivil ? pessoa.$estadoCivil?.descricao : "",
    sexo              : pessoa.sexo ? pessoa.$sexo?.descricao : "",
    tipoSanguineo     : pessoa.tipoSanguineo,
    raca              : pessoa.raca ? pessoa.$raca?.descricao : "",
    deficiencia       : getDeficiencia(pessoa.id, fontePessoaFisica) ?: "",
    cpf               : pessoa.cpf,
    pisPasep          : pessoa.numeroPisPasep,
    identidadeNro     : pessoa.numeroRgIdentidade,
    orgaoEmissor      : pessoa.orgaoEmissorRg,
    ufEmissor         : pessoa.ufRg,
    dataExpedicao     : formatarDataValida(pessoa.dataEmissaoRg),
    ctps              : pessoa.numeroCarteiraTrabalho,
    serieCtps         : pessoa.serieCarteiraTrabalho,
    siglaCtps         : pessoa.ufCarteiraTrabalho,
    dataExpedicaoCtps : formatarDataValida(pessoa.dataEmissaoCarteiraTrabalho),
    tituloEleitor     : pessoa.numeroTituloEleitor,
    zona              : pessoa.zonaTituloEleitor,
    secao             : pessoa.secaoTituloEleitor,
    reservista        : pessoa.numeroCertificadoReservista,
    habilitacao       : pessoa.numeroCnh,
    vencimentoCnh     : formatarDataValida(pessoa.dataVencimentoCnh),
    endereco          : endereco ? "${endereco.logradouro?.tipoLogradouro?.descricao ?: ''} ${endereco.logradouro?.descricao ?: ''}".trim() : "",
    numero            : endereco?.numero ?: "0",
    cidadeEndereco    : endereco?.bairro?.municipio?.nome ?: "",
    bairro            : endereco?.bairro?.nome ?: "",
    cep               : endereco?.cep ?: "",
    complemento       : endereco?.complemento ?: "",
    telefone          : getTelefone(pessoa.id, fontePessoaFisica) ?: "",
    email             : getEmail(pessoa.id, fontePessoaFisica) ?: "",
    grauEscolaridade  : "${tratarGrauEscolaridade(pessoa.grauEscolaridade)} ${tratarSituacaoGrauEscolaridade(pessoa.situacaoGrauEscolaridade)}".trim()
  ]
  
  fonte.inserirLinha(dados)
}

retornar fonte

// ==========================================
// --- FUNÇÕES ---
// ==========================================

def formatarDataValida(data) {
  if (!data) return ""
  def dataFormatada = data.formatar('dd/MM/yyyy')
  return dataFormatada == "01/01/1800" ? "" : dataFormatada
}

def getDeficiencia(idPessoa, fonte) {
  return fonte.buscaDeficiencia(campos: "tipo", parametros: [pessoaFisicaId: idPessoa], primeiro: true)?.tipo ?: ""
}

def getFiliacao(idPessoa, fonte) {
  def mapFiliacao = [pai: "", mae: ""]
  fonte.buscaFiliacao(parametros: [pessoaFisicaId: idPessoa]).each { fil ->
    if (fil.tipoFiliacao == "PAI") {
      mapFiliacao.pai = fil.nome
    } else if (fil.tipoFiliacao == "MAE") {
      mapFiliacao.mae = fil.nome
    }
  }
  return mapFiliacao
}

def getEndereco(idPessoa, fonte) {
  def camposEndereco = "logradouro(tipoLogradouro(id, descricao, abreviatura), id, descricao), bairro(municipio(estado(id, uf, nome, pais), id, nome), id, nome), id, cep, numero, complemento, descricao"
  return fonte.buscaEndereco(campos: camposEndereco, parametros: [pessoaFisicaId: idPessoa], primeiro: true)
}

def formatarEndereco(endereco) {
  return endereco ? "${endereco.bairro?.municipio?.nome} - ${endereco.bairro?.municipio?.estado?.nome}" : ""
}

def getTelefone(idPessoa, fonte) {
  return fonte.buscaTelefone(parametros: [pessoaFisicaId: idPessoa], primeiro: true)?.numero ?: ""
}

def getEmail(idPessoa, fonte) {
  return fonte.buscaEmail(parametros: [pessoaFisicaId: idPessoa], primeiro: true)?.endereco ?: ""
}

def tratarGrauEscolaridade(grau) {
  def grauMap = [
    'NAO_ALFABETIZADO'                 : 'Não alfabetizado',
    'ALFABETIZADO'                     : 'Alfabetizado',
    'ENSINO_FUNDAMENTAL_ANOS_INICIAIS' : 'Ensino fundamental - Anos iniciais',
    'ENSINO_FUNDAMENTAL_ANOS_FINAIS'   : 'Ensino fundamental - Anos finais',
    'ENSINO_MEDIO'                     : 'Ensino médio',
    'ENSINO_PROFISSIONALIZANTE'        : 'Ensino profissionalizante',
    'ENSINO_SUPERIOR_SEQUENCIAL'       : 'Ensino superior - Sequencial',
    'GRADUACAO_BACHARELADO'            : 'Graduação - Bacharelado',
    'GRADUACAO_LICENCIATURA'           : 'Graduação - Licenciatura',
    'GRADUACAO_TECNOLOGIA'             : 'Graduação - Tecnologia',
    'POS_GRADUACAO_ESPECIALIZACAO'     : 'Pós-graduação - Especialização',
    'POS_GRADUACAO_MBA'                : 'Pós-graduação - MBA',
    'POS_GRADUACAO_MESTRADO'           : 'Pós-graduação - Mestrado',
    'POS_GRADUACAO_DOUTORADO'          : 'Pós-graduação - Doutorado',
    'POS_GRADUACAO_HONORIS_CAUSA'      : 'Pós-graduação - Honoris causa',
    'POS_DOUTORADO_HABILITACAO'        : 'Pós-doutorado - Habilitação',
    'POS_DOUTORADO_LIVRE_DOCENCIA'     : 'Pós-doutorado - Livre-docência',
    'POS_DOUTORADO_NOTORIO_SABER'      : 'Pós-doutorado - Notório saber'
  ]
  return grauMap[grau] ?: ""
}

def tratarSituacaoGrauEscolaridade(situacao) {
  def situacaoGrauMap = [
    'COMPLETO'   : 'Completo',
    'INCOMPLETO' : 'Incompleto',
  ]
  return situacaoGrauMap[situacao] ?: ""
}
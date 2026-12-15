// Importação de componentes
UtilParam = importar('utilitario_parametro')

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
          def resultado = c.dataDesligamentoRetroativo.format("dd/MM/yyyy")
        }
      }
    }
  }
  return resultado
}


// Esquema da fonte nova
esquema = [
  fotoPessoa								: Esquema.caracter,
  idPessoaFisica                         	: Esquema.inteiro,
  nomePessoaFisica                       	: Esquema.caracter,
  dataNascimentoPessoaFisica             	: Esquema.caracter,
  nacionalidadePessoaFisica              	: Esquema.caracter,
  estadoCivilPessoaFisica                	: Esquema.caracter,
  numeroRgIdentidadePessoaFisica         	: Esquema.caracter,
  dataEmissaoRgPessoaFisica              	: Esquema.caracter,
  orgaoEmissorRgPessoaFisica             	: Esquema.caracter,
  ufRg                                   	: Esquema.caracter,
  numeroTituloEleitorPessoaFisica        	: Esquema.caracter,
  zonaTituloEleitorPessoaFisica          	: Esquema.caracter,
  secaoTituloEleitorPessoaFisica         	: Esquema.caracter,
  numeroCarteiraTrabalhoPessoaFisica     	: Esquema.caracter,
  serieCarteiraTrabalhoPessoaFisica      	: Esquema.caracter,
  cpfPessoaFisica                        	: Esquema.caracter,
  numeroCnhPessoaFisica                  	: Esquema.caracter,
  categoriaCnhPessoaFisica               	: Esquema.caracter,
  numeroCertificadoReservistaPessoaFisica	: Esquema.caracter,
  estaturaPessoaFisica                   	: Esquema.caracter,
  sexoPessoa								: Esquema.caracter,
  pesoPessoaFisica                       	: Esquema.caracter,
  racaPessoaFisica                       	: Esquema.caracter,
  corOlhosPessoaFisica                   	: Esquema.caracter,
  naturalidadePessoaFisica               	: Esquema.caracter,
  estadoNaturalidadePessoaFisica         	: Esquema.caracter,
  paisNascimentoPessoaFisica             	: Esquema.caracter,
  numeroMatriculaFuncionario             	: Esquema.caracter,
  dataInicioContrato                     	: Esquema.caracter,
  descricaoFuncao                        	: Esquema.caracter,
  nivelSalarial                          	: Esquema.numero,
  unidadePagamentoFuncionario            	: Esquema.caracter,
  dataVigorarAto                         	: Esquema.caracter,
  dataPublicacaoAto                      	: Esquema.caracter,
  ementaAto                              	: Esquema.caracter,
  contaFgts                              	: Esquema.caracter,
  dataOpcaoFgts                          	: Esquema.caracter,
  pai                                    	: Esquema.caracter,
  mae                                    	: Esquema.caracter,
  tipoLogradouro                         	: Esquema.caracter,
  descricaoLogradouro                    	: Esquema.caracter,
  numeroLogradouro                       	: Esquema.caracter,
  descricaoBairro                        	: Esquema.caracter,
  descricaoCidade                        	: Esquema.caracter,
  descricaoUfEstado                      	: Esquema.caracter,
  descricaoCep                           	: Esquema.caracter,
  dataEmissaoPisPasep                    	: Esquema.caracter,
  numeroPisPasep                         	: Esquema.caracter,
  dataRecisaoContrato                    	: Esquema.caracter,
  dataRetroativaRecisaoContrato           : Esquema.caracter,
  motivoRecisaoContrato                  	: Esquema.caracter,
  nomeEntidade                           	: Esquema.caracter,
  cnpjEntidade                           	: Esquema.caracter,
  logradouroEntidade                     	: Esquema.caracter,
  numeroEntidade                         	: Esquema.caracter,
  bairroEntidade                         	: Esquema.caracter,
  municipioEntidade                      	: Esquema.caracter,
  ufEntidade                             	: Esquema.caracter,
  cepEntidade                            	: Esquema.caracter,
  tipoLogradouroEntidade                 	: Esquema.caracter,
  concurso									: Esquema.caracter,
  
  periodosAquisitivosLista               	: Esquema.lista(Esquema.objeto([
    dataInicialPeriodoAquisitivo	: Esquema.caracter,
    dataFinalPeriodoAquisitivo  	: Esquema.caracter
  ])),
  
  periodoFeriasAquisitivosLista          	: Esquema.lista(Esquema.objeto([
    dataInicioPeriodoFerias	: Esquema.caracter,
    dataFinalPeriodoFerias 	: Esquema.caracter
  ])),
  
  acidenteDoencaTrabalhoLista            	: Esquema.lista(Esquema.objeto([
    dataInicialAfastamento	: Esquema.caracter,
    dataFinalAfastamento  	: Esquema.caracter
  ])),
  
  acidenteDoencaTrabalhoListaAux         	: Esquema.lista(Esquema.objeto([
    dataInicialAfastamentoAux	: Esquema.caracter,
    dataFinalAfastamentoAux  	: Esquema.caracter
  ])),
  
  dependentePessoaFisicaLista   	         : Esquema.lista(Esquema.objeto([
    idDependente            	: Esquema.caracter,
    nomeDependente         		: Esquema.caracter,
    parentescoDependente    	: Esquema.caracter,
    dataNascimentoDependente	: Esquema.caracter
  ])),
  
  salarioAlteradoLista          	         : Esquema.lista(Esquema.objeto([
    dataVigencia    	: Esquema.caracter,
    valorSalarial   	: Esquema.numero,
    unidadePagamento	: Esquema.caracter
  ])),
  
  funcaoAlteradoLista   	                 : Esquema.lista(Esquema.objeto([
    dataVigencia   	: Esquema.caracter,
    idFuncao       	: Esquema.caracter,
    funcaoDescricao	: Esquema.caracter,
    finalVigencia  	: Esquema.caracter
  ])),
  
  ocorrenciasDisciplinarLista	 	 	 	 : Esquema.lista(Esquema.objeto([
    tipoOcorrencia   : Esquema.caracter,
    dataOcorrencia   : Esquema.caracter,
    motivoOcorrencia : Esquema.caracter,
  ]))
]

//Fonte de dados
fonte = Dados.dinamico.v2.novo(esquema)
dadosMatricula = Dados.pessoal.v2.matriculas
dadosEntidade = Dados.pessoal.v2.entidade
pessoaFisica = Dados.pessoal.v2.pessoaFisica
dadosAtos = Dados.pessoal.v2.atos
periodoAquisitivo = Dados.folha.v2.periodoAquisitivo
remuneracoes = Dados.folha.v2.remuneracoes
afastamentos = Dados.pessoal.v2.afastamentos
historicoMatricula = Dados.pessoal.v2.historicoMatricula
fonteOcorrenciasDisciplinar = Dados.pessoal.v2.ocorrenciasDisciplinar

fonteAto = Dados.'folha-integracao'.v1.ato;

//Parâmetro de foto
pFoto = parametros.pFoto.selecionado
fotoPessoa = ''

//Parâmetro de matricula
filtroSelecaoMatricula = ''
if (parametros.matriculas.selecionados.size() > 0) {
  selecaoId = ("" + parametros.matriculas.selecionados).substituir("[", "").substituir("]", "")
  filtroSelecaoMatricula = selecaoId
}

// Parâmetro Seleção Avançada
filtroSelecaoAvancada = ''
if (parametros.selecaoAvancadaMatricula.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancadaMatricula.selecionados).substituir("[", "").substituir("]", "")
  filtroSelecaoAvancada = "id in ($selecaoId)"
}

// Parâmetro Seleção Mes Ano Admissao
dataInicioContratoMatricula = parametros.mesAnoAdmissao.valor

//Ordenações
ordenacaoMatricula = "${parametros.ordem.selecionado} asc "

def formatarCnpj(nrCnpj) {
  nrCnpj = nrCnpj != "" ? (nrCnpj.substring(0, 2) + "." + nrCnpj.substring(2, 5) + "." + nrCnpj.substring(5, 8) + "/" + nrCnpj.substring(8, 12) + "-" + nrCnpj.substring(12, 14)) : ""
  return nrCnpj
}


def formatarPisPasep(nrPisPasep) {
  nrPisPasep = nrPisPasep != "" ? (nrPisPasep.substring(0, 3) + "." + nrPisPasep.substring(3, 8) + "." + nrPisPasep.substring(8, 10) + "-" + nrPisPasep.substring(10, 11)) : ""
  return nrPisPasep
}


def formatarCpf(nrCpf) {
  nrCpf = nrCpf != "" ? ((nrCpf.substring(0, 3) + "." + nrCpf.substring(3, 6) + "." + nrCpf.substring(6, 9) + "-" + nrCpf.substring(9, 11))) : ""
  return nrCpf
}


def tratarDatasComAnoIncorreto(data) {
  if (data.equals("01/01/1800")) return null
  return data
}

def getFoto (idPessoaFisica){
  
  url = ''
  
  try{
    dadosPessoaFisicaFoto = pessoaFisica.buscaFoto(campos: "url", parametros:["pessoaFisicaId":idPessoaFisica]).each { itemPessoaFisicaFoto ->
      url = itemPessoaFisicaFoto.url
    }
    
    retornar url
    
  }catch(ignore){
    retornar url
  }
}

def tratarUnidadePagamento(descricao) {
  if (descricao == "MENSALISTA") {
    return "Mês"
  } else if (descricao == "QUINZENALISTA") {
    return "Quinzena"
  } else if (descricao == "SEMANALISTA") {
    return "Semana"
  } else if (descricao == "DIARISTA") {
    return "Dia"
  } else if (descricao == "HORISTA") {
    return "Hora"
  } else if (descricao == "TAREFEIRO") {
    return "Tarefa"
  } else if (descricao == "OUTROS") {
    return "Outro"
  }
  return ""
}


def retornarPaiMaePessoaFisica(idPessoaFisicaFiliacao) {
  filiacaoPai = ""
  filiacaoMae = ""
  camposFiliacao = "id, nome, tipoFiliacao"
  pessoaFisica.buscaFiliacao(campos: camposFiliacao, parametros: [pessoaFisicaId: idPessoaFisicaFiliacao]).each() { filiacao ->
    if (filiacao.tipoFiliacao.toString() == "PAI") {
      filiacaoPai = filiacao.nome
    } else {
      filiacaoMae = filiacao.nome
    }
  }
}

def ocorrenciasDisciplinar(idOcorrenciasDisciplinar){
  ocorrenciasDisciplinarList = []
  criterioOcorrencia = Criterio.onde('funcionario.numero').igual(idOcorrenciasDisciplinar)
  campoOcorrencia = "id, dataOcorrencia, tipoOcorrenciaDisciplinar(descricao), motivo(descricao)"
  dadosOcorrenciasDisciplinar = fonteOcorrenciasDisciplinar.busca(campos: campoOcorrencia, criterio: criterioOcorrencia).each() { itemOcorrenciasDisciplinar ->
    switch(itemOcorrenciasDisciplinar.tipoOcorrenciaDisciplinar.descricao){
      case "ADVERTENCIA":
      tipoOcorrencia = "Advertência"
      break
      case "ELOGIO":
      tipoOcorrencia = "Elogio"
      break
      case "SUSPENSAO":
      tipoOcorrencia = "Suspensão"
      break
      case "ORIENTACAO":
      tipoOcorrencia = "Orientação"
      break
    }
    
    ocorrenciasDisciplinarList << [
      tipoOcorrencia   : tipoOcorrencia,
      dataOcorrencia   : itemOcorrenciasDisciplinar.dataOcorrencia.formatar("dd/MM/yyyy"),
      motivoOcorrencia : itemOcorrenciasDisciplinar.motivo.descricao,
    ]
  }
}

def buscaDependente(parametroFuncionarioId) {
  dependentePessoaFisicaList = []
  criterioDependente = Criterio.onde('grau').contidoEm(['FILHO', 'CONJUGE', 'MENOR_TUTELADO'])
  contadorDependente = 0
  camposDependentes = "pessoaDependente.id, pessoaDependente.nome,grau, pessoaDependente.dataNascimento, dataTermino"
  pessoaFisica.buscaDependente(campos: camposDependentes, parametros: [pessoaFisicaId: parametroFuncionarioId]).each() { dependente ->
    dataNascimentoParentesco = tratarDatasComAnoIncorreto(dependente.pessoaDependente.dataNascimento.formatar("dd/MM/yyyy"))
    if (contadorDependente < 5 && dependente.dataTermino.format("yyyy-MM-dd") == '1800-01-01') {
      dependentePessoaFisicaList << [
        idDependente            : dependente.pessoaDependente.id.toString(),
        nomeDependente          : dependente.pessoaDependente.nome,
        parentescoDependente    : dependente.$grau.get("descricao"),
        dataNascimentoDependente: dataNascimentoParentesco
      ]
      contadorDependente++;
    }
  }
}


def entidade(idFuncEntidade) {
  criterioEntidade = Criterio.onde('responsavel.id').igual(idFuncEntidade)
  camposEntidade = "endereco.logradouro.tipoLogradouro.descricao, endereco.logradouro.descricao, endereco.bairro.nome, endereco.numero , endereco.bairro.municipio.nome, endereco.bairro.municipio.estado.sigla, endereco.logradouro.cep, cnpj, nome"
  dadosEntidade.buscaEntidade(campos: camposEntidade, criterio: criterioEntidade).each() { dadosEntidade ->
    nomeDaEntidade = dadosEntidade.nome
    cnpjDaEntidade = formatarCnpj(dadosEntidade.cnpj)
    logradouroDaEntidade = dadosEntidade.endereco.logradouro.descricao
    numeroDaEntidade = dadosEntidade.endereco.numero
    bairroDaEntidade = dadosEntidade.endereco.bairro.nome
    municipioDaEntidade = dadosEntidade.endereco.bairro.municipio.nome
    ufDaEntidade = dadosEntidade.endereco.bairro.municipio.estado.sigla
    cepDaEntidade = dadosEntidade.endereco.logradouro.cep
    tipoLogradouroDaEntidade = dadosEntidade.endereco.logradouro.tipoLogradouro.descricao
  }
}


def pessoaFisica(matIdFuncPessoaFisica) {
  criterioFiltroFuncionario = Criterio.onde('id').igual(matIdFuncPessoaFisica)
  camposPessoaFisica = "numeroPisPasep, id, nome, nomeSocial, dataNascimento, nacionalidade, estadoCivil, sexo, numeroRgIdentidade, dataEmissaoRg, orgaoEmissorRg, numeroTituloEleitor, zonaTituloEleitor, secaoTituloEleitor, numeroCarteiraTrabalho, serieCarteiraTrabalho, cpf, numeroCnh, categoriaCnh, numeroCertificadoReservista, estatura, peso, naturalidade, estadoNaturalidade,ufNaturalidade, paisNascimento,nacionalidade, raca, corOlhos, dataEmissaoPisPasep, ufRg"
  pessoaFisica.busca(campos: camposPessoaFisica, criterio: criterioFiltroFuncionario).each() { pessoaFisica ->
    
    retornarPaiMaePessoaFisica(pessoaFisica.id)
    buscaDependente(pessoaFisica.id)
    idPessoa = pessoaFisica.id
    nomePessoa = pessoaFisica.nome
    nomeSocial = pessoaFisica.nomeSocial
    dataNascimentoPessoa = tratarDatasComAnoIncorreto(pessoaFisica.dataNascimento.formatar("dd/MM/yyyy"))
    nacionalidadePessoa = pessoaFisica.nacionalidade
    estadoCivilPessoa = pessoaFisica.$estadoCivil != "" ? pessoaFisica.$estadoCivil.get("descricao") : ''
    numeroRgIdentidadePessoa = pessoaFisica.numeroRgIdentidade
    dataEmissaoRgPessoa = tratarDatasComAnoIncorreto(pessoaFisica.dataEmissaoRg.formatar("dd/MM/yyyy"))
    orgaoEmissorRgPessoa = pessoaFisica.orgaoEmissorRg
    ufRg = pessoaFisica.ufRg
    numeroTituloEleitorPessoa = pessoaFisica.numeroTituloEleitor
    zonaTituloEleitorPessoa = pessoaFisica.zonaTituloEleitor
    secaoTituloEleitorPessoa = pessoaFisica.secaoTituloEleitor
    numeroCarteiraTrabalhoPessoa = pessoaFisica.numeroCarteiraTrabalho
    serieCarteiraTrabalhoPessoa = pessoaFisica.serieCarteiraTrabalho
    cpfPessoa = formatarCpf(pessoaFisica.cpf)
    numeroCnhPessoa = pessoaFisica.numeroCnh
    categoriaCnhPessoa = pessoaFisica.categoriaCnh
    numeroCertificadoReservistaPessoa = pessoaFisica.numeroCertificadoReservista
    sexoPessoa = pessoaFisica.sexo
    estaturaPessoa = pessoaFisica.estatura == 0.0 ? "" : pessoaFisica.estatura.toString()
    pesoPessoa = pessoaFisica.peso == 0.0 ? "" : pessoaFisica.peso.toString()
    naturalidadePessoa = pessoaFisica.naturalidade
    estadoNaturalidadePessoa = pessoaFisica.ufNaturalidade
    paisNascimentoPessoa = pessoaFisica.paisNascimento
    racaPessoa = pessoaFisica.$raca != "" ? pessoaFisica.$raca.get("descricao") : ''
    corOlhosPessoa = pessoaFisica.$corOlhos != "" ? pessoaFisica.$corOlhos.get("descricao") : ''
    dataEmissaoPisPasepPessoa = tratarDatasComAnoIncorreto(pessoaFisica.dataEmissaoPisPasep.formatar("dd/MM/yyyy"))
    numeroPisPasespPessoa = formatarPisPasep(pessoaFisica.numeroPisPasep)
    if(pFoto in ('SIM')){
      fotoPessoa = getFoto(idPessoa)
    }
  }
}


def atoContrato(matIdAtoContrato) {
  criterioAtoContrato = Criterio.onde('id').igual(matIdAtoContrato)
  atoDataVigorar = ""
  atoDataPublicacao = ""
  atoEmenta = ""
  camposAtos = "dataVigorar, dataPublicacao, ementa"
  dadosAtos.buscaAtos(campos: camposAtos, criterio: criterioAtoContrato).each() { ato ->
    atoDataVigorar = tratarDatasComAnoIncorreto(ato.dataVigorar.formatar("dd/MM/yyyy"))
    atoDataPublicacao = tratarDatasComAnoIncorreto(ato.dataPublicacao.formatar("dd/MM/yyyy"))
    atoEmenta = ato.ementa
  }
}

def afastamentos(parametrosMatriculaId) {
  criterioAfastamento = Criterio.onde('matricula.id').igual(parametrosMatriculaId).e('decorrente').igual('ACIDENTE_DOENCA')
  listaDataInicialFinalAfastamento = []
  listaDataInicialFinalAfastamentoAux = []
  contadorAfastamento = 0
  camposAfastamentos = "inicioAfastamento, fimAfastamento"
  afastamentos.busca(campos: camposAfastamentos, criterio: criterioAfastamento, ordenacao: "inicioAfastamento desc ").each() { afastamento ->
    inicioAfastamento = tratarDatasComAnoIncorreto(afastamento.inicioAfastamento.formatar("dd/MM/yyyy"))
    fimAfastamento = tratarDatasComAnoIncorreto(afastamento.fimAfastamento.formatar("dd/MM/yyyy"))
    if (contadorAfastamento < 4) {
      listaDataInicialFinalAfastamento << [
        dataInicialAfastamento	: inicioAfastamento,
        dataFinalAfastamento  	: fimAfastamento
      ]
      contadorAfastamento++;
    } else if (contadorAfastamento < 8) {
      listaDataInicialFinalAfastamentoAux << [
        dataInicialAfastamentoAux	: inicioAfastamento,
        dataFinalAfastamentoAux  	: fimAfastamento
      ]
      contadorAfastamento++;
    }
  }
}


def remuneracoes(parametrosMatriculasId) {
  motivoDaRecisao = ""
  dataDaRecisao = ""
  periodoFeriasInicial = ""
  periodoFeriasFinal = ""
  periodosAquisitivos = []
  contadorFerias = 0
  dataFinalInicialPeriodoFeriasList = []
  dataFinalInicalPeriodoList = []
  criterioRemuneracoes = Criterio.onde('matricula.id').igual(parametroMatriculaId)
  camposRemuneracoes = "parametrosCalculoFerias.dataFinalPeriodoAquisitivoFerias, parametrosCalculoFerias.dataInicioPeriodoAquisitivoFerias, matricula.id, matricula.situacao, tipoProcessamento, parametrosCalculoFerias.dataInicioGozo, parametrosCalculoFerias.dataFimGozo, parametrosCalculoRescisao.motivoRescisao, parametrosCalculoRescisao.dataDesligamento, matricula(rescisao(id,data))"
  remuneracoes.busca(campos: camposRemuneracoes, criterio: criterioRemuneracoes, ordenacao: "competencia desc").each() { remuneracao ->    
    imprimir "situacao aqui: $remuneracao.matricula.situacao -- ${remuneracao.parametrosCalculoRescisao.dataDesligamento}"
    
    if(remuneracao.matricula.situacao == 'DEMITIDO'){
      if (remuneracao.tipoProcessamento == 'RESCISAO') {
        motivoDaRecisao = remuneracao.parametrosCalculoRescisao.motivoRescisao
        dataDaRecisao = tratarDatasComAnoIncorreto(remuneracao.parametrosCalculoRescisao.dataDesligamento.formatar("dd/MM/yyyy"))
      }
    }
    if(remuneracao.matricula.rescisao.data && !dataDaRecisao){
      dataDaRescisao = tratarDatasComAnoIncorreto(remuneracao.matricula?.rescisao?.data?.formatar("dd/MM/yyyy"))
    }
    
    if (remuneracao.tipoProcessamento == 'FERIAS') {
      periodoDataInicial = tratarDatasComAnoIncorreto(remuneracao.parametrosCalculoFerias.dataInicioPeriodoAquisitivoFerias.formatar("dd/MM/yyyy"))
      periodoDataFinal = tratarDatasComAnoIncorreto(remuneracao.parametrosCalculoFerias.dataFinalPeriodoAquisitivoFerias.formatar("dd/MM/yyyy"))
      
      periodoFeriasInicial = tratarDatasComAnoIncorreto(remuneracao.parametrosCalculoFerias.dataInicioGozo.formatar("dd/MM/yyyy"))
      periodoFeriasFinal = tratarDatasComAnoIncorreto(remuneracao.parametrosCalculoFerias.dataFimGozo.formatar("dd/MM/yyyy"))
      
      dataInicialOrdenacao = tratarDatasComAnoIncorreto(remuneracao.parametrosCalculoFerias.dataInicioPeriodoAquisitivoFerias.formatar("yyyyMMdd"))
      periodosAquisitivos << [
        dataInicialPeriodoAquisitivo	: periodoDataInicial,
        dataFinalPeriodoAquisitivo  	: periodoDataFinal,
        dataInicioPeriodoFerias     	: periodoFeriasInicial,
        dataFinalPeriodoFerias      	: periodoFeriasFinal,
        dataInicialOrdenacaoPeriodo		: dataInicialOrdenacao
      ]
    }
  }
  if (periodosAquisitivos.size() > 0) {
    ordenaPeriodosAquisitivos()
  }
}

def ordenaPeriodosAquisitivos() {
  periodosAquisitivos.sort { a, b -> b.dataInicialOrdenacaoPeriodo <=> a.dataInicialOrdenacaoPeriodo }
  periodosAquisitivos.take(6).each {
    if(it.dataInicialPeriodoAquisitivo){
      dataFinalInicalPeriodoList << [
        dataInicialPeriodoAquisitivo : it.dataInicialPeriodoAquisitivo,
        dataFinalPeriodoAquisitivo   : it.dataFinalPeriodoAquisitivo
      ]
    }
    
    if(it.dataInicioPeriodoFerias){
      dataFinalInicialPeriodoFeriasList << [
        dataInicioPeriodoFerias : it.dataInicioPeriodoFerias,
        dataFinalPeriodoFerias  : it.dataFinalPeriodoFerias,
      ]
    }   
  }
}

def historicoMatricula(matricula, inicioVigenciaPrincipal) {
  salarioAlteradoList = []
  funcaoAlteradoList = []
  contadorSalario = 0
  contadorFuncao = 0
  concurso = ""
  criterioHistorico = Criterio.onde('origem.id').igual(matricula.id)
  finalVigencia = tratarDatasComAnoIncorreto(matricula.rescisao?.data?.formatar("dd/MM/yyyy")?:null)
  
  //Salario Atual da matrícula
  dataInicioVigenciaMatriculaAtual = tratarDatasComAnoIncorreto(matricula.inicioVigencia.formatar("dd/MM/yyyy"))
  salarioAlteradoList << [
    dataVigencia    	: dataInicioVigenciaMatriculaAtual,
    valorSalarial   	: matricula.rendimentoMensal.toString(),
    unidadePagamento	: tratarUnidadePagamento(matricula.funcionario.$unidadePagamento != "" ? matricula.funcionario.$unidadePagamento.get("valor") : "")
  ]
  //Alteração de cargo Atual
  funcaoAlteradoList << [
    dataVigencia   	: matricula.inicioVigencia,
    idFuncao       	: matricula.funcionario.cargo.id,
    funcaoDescricao	: matricula.funcionario.cargo.descricao,
    finalVigencia  	: finalVigencia
  ]
  
  camposHistoricoMatricula = "motivoAlteracaoSalario(id, descricao), funcionario.cargo.descricao, funcionario.nivelSalarial.valor, funcionario.salarioAlterado, inicioVigencia, funcionario.cargoComissionado.descricao, funcionario.unidadePagamento, funcionario.ocupaVagaComissionado, funcionario.cargoAlterado, funcionario.cargo.id, rendimentoMensal, concurso.numeroEdital"
  historicoMatricula.buscaHistoricoMatricula(campos: camposHistoricoMatricula, ordenacao: "inicioVigencia desc", criterio: criterioHistorico).each() { historico ->   
    historicoInicioVigencia = tratarDatasComAnoIncorreto(historico.inicioVigencia.formatar("dd/MM/yyyy"))
    historicoSalarioAlterado = historico.motivoAlteracaoSalario
    historicoValorSalarial = historico.rendimentoMensal
    historicoUnidadePagamento = tratarUnidadePagamento(historico.funcionario.$unidadePagamento != "" ? historico.funcionario.$unidadePagamento.get("valor") : "")
    historicoCargoId = historico.funcionario.cargo.id.toString()
    historicoCargoAlterado = historico.funcionario.cargoAlterado
    historicoCargoDescricao = historico.funcionario.cargo.descricao
    historicoCargoComissionadoDescricao = historico.funcionario.cargoComissionado.descricao
    historicoOcupaVagaComissionada = historico.funcionario.ocupaVagaComissionado
    historicoFinalVigencia = null
    concurso = historico.concurso.numeroEdital
    
    if (historicoSalarioAlterado) {
      if (contadorSalario < 6) {
        salarioAlteradoList << [
          dataVigencia    : historicoInicioVigencia,
          valorSalarial   : historicoValorSalarial.toString(),
          unidadePagamento: historicoUnidadePagamento
        ]
        contadorSalario++;
      }
    }
    if (historicoCargoAlterado) {
      if (contadorFuncao < 6) {
        funcaoAlteradoList << [
          dataVigencia   : historico.inicioVigencia,
          idFuncao       : historicoCargoId,
          funcaoDescricao: historicoCargoDescricao,
          finalVigencia  : historicoFinalVigencia
        ]
        contadorFuncao++;
      }
    }
  }
  
  for (int i = 0; i < funcaoAlteradoList.size(); i++) {
    if (i != 0) {
      funcaoAlteradoList.get(i).finalVigencia = Datas.removeDias(funcaoAlteradoList.get(i - 1).dataVigencia, 1)
    } else {
      //funcaoAlteradoList.get(i).finalVigencia = Datas.removeDias(inicioVigenciaPrincipal,1)
    }
  }
  
  funcaoAlteradoList.eachWithIndex { it, i ->
    it.dataVigencia = tratarDatasComAnoIncorreto(it.dataVigencia.formatar("dd/MM/yyyy"))
    if (it.finalVigencia != null) {
      it.finalVigencia = tratarDatasComAnoIncorreto(it.finalVigencia/*.formatar("dd/MM/yyyy")*/)
    }
  }
}

criterioMatricula = ""
if (dataInicioContratoMatricula != null) {
  def competencia = UtilParam.retornaInicioFimMes(dataInicioContratoMatricula)
  
  if (filtroSelecaoMatricula != "") {
    criterioMatricula = Criterio.onde('id').contidoEm(filtroSelecaoMatricula, [delimitador: ''])
    .e('dataInicioContrato').maiorOuIgualQue(competencia.inicio, [formatacao: 'yyyy-MM-dd'])
    .e('dataInicioContrato').menorOuIgualQue(competencia.fim, [formatacao: 'yyyy-MM-dd'])
  } else {
    criterioMatricula = Criterio.onde('dataInicioContrato').maiorOuIgualQue(competencia.inicio, [formatacao: 'yyyy-MM-dd'])
    .e('dataInicioContrato').menorOuIgualQue(competencia.fim, [formatacao: 'yyyy-MM-dd'])
  }
} else {
  if (filtroSelecaoMatricula != "") {
    criterioMatricula = Criterio.onde('id').contidoEm(filtroSelecaoMatricula, [delimitador: ''])
  }
}


camposMatricula = "id, concurso.numeroEdital, pessoa.endereco.cep, pessoa.endereco.bairro.municipio.uf, pessoa.endereco.numero, pessoa.id, codigoMatricula.numero, codigoMatricula.contrato, dataInicioContrato, funcionario.cargo.id, funcionario.cargo.descricao, funcionario.nivelSalarial.valor, funcionario.unidadePagamento, atoContrato.id, funcionario.dataOpcao, funcionario.contaFgts, pessoa.filiacao.nome, pessoa.endereco.logradouro.tipoLogradouro.descricao, pessoa.endereco.logradouro.descricao, pessoa.endereco.bairro.nome,pessoa.endereco.bairro.municipio.nome, funcionario.vinculoEmpregaticio.id, inicioVigencia, rendimentoMensal, rescisao(id,data,motivoRescisao(id))"
dadosMatricula.busca(campos: camposMatricula, ordenacao: ordenacaoMatricula, parametros: [selecaoAvancada: filtroSelecaoAvancada], criterio: criterioMatricula).each() { matricula ->  
  matriculaTipoLogradouro = matricula.pessoa.endereco.logradouro.tipoLogradouro.descricao
  matriculaDescriacaoLogradouro = matricula.pessoa.endereco.logradouro.descricao
  matriculaNumeroLogradouro = matricula.pessoa.endereco.numero
  matriculaBairro = matricula.pessoa.endereco.bairro.nome
  matriculaCidade = matricula.pessoa.endereco.bairro.municipio.nome
  matriculaUfEstado = matricula.pessoa.endereco.bairro.municipio.uf
  matriculaCep = matricula.pessoa.endereco.cep  
  matriculaNumeroCodigo = (matricula.codigoMatricula.numero + "/" + matricula.codigoMatricula.contrato)
  matriculaDataInicioContrato = tratarDatasComAnoIncorreto(matricula.dataInicioContrato.formatar("dd/MM/yyyy"))
  matriculaDescricaoCargo = matricula.funcionario.cargo.descricao
  matriculaValorSalario = matricula.rendimentoMensal
  matriculaInicioVigenciaPrincipal = matricula.inicioVigencia
  matriculaFormaPagamento = tratarUnidadePagamento(matricula.funcionario.$unidadePagamento != "" ? matricula.funcionario.$unidadePagamento.get("valor") : "")
  matriculaContaFgts = matricula.funcionario.contaFgts
  matriculaDataOpcaoFgts = tratarDatasComAnoIncorreto(matricula.funcionario.dataOpcao.formatar("dd/MM/yyyy"))  
  parametroMatriculaId = matricula.id
  entidade(matricula.pessoa.id)
  pessoaFisica(matricula.pessoa.id)
  atoContrato(matricula.atoContrato.id)
  afastamentos(parametroMatriculaId)
  remuneracoes(parametroMatriculaId)
  historicoMatricula(matricula, matriculaInicioVigenciaPrincipal)
  ocorrenciasDisciplinar(matricula.codigoMatricula.numero)
  
  //Preenchendo a data do fim da vigência no funcaoAlteradoList se estiver nulo e o campo dataDaRecisao estiver preenchido, eu uso dataDaRecisao como data do fim da vigência
  se(dataDaRecisao?:false){
    funcaoAlteradoList = funcaoAlteradoList.collect{[
      dataVigencia   	: it.dataVigencia,
      idFuncao       	: it.idFuncao,
      funcaoDescricao	: it.funcaoDescricao,
      finalVigencia  	: it.finalVigencia?:dataDaRecisao
    ]}
  }
  
  fonte.inserirLinha(
    idPessoaFisica							: idPessoa,
    nomePessoaFisica						: nomeSocial ?: nomePessoa,
    dataNascimentoPessoaFisica				: dataNascimentoPessoa,
    nacionalidadePessoaFisica				: nacionalidadePessoa,
    estadoCivilPessoaFisica					: estadoCivilPessoa.toString(),
    numeroRgIdentidadePessoaFisica			: numeroRgIdentidadePessoa,
    dataEmissaoRgPessoaFisica				: dataEmissaoRgPessoa,
    orgaoEmissorRgPessoaFisica				: orgaoEmissorRgPessoa,
    ufRg									: ufRg,
    numeroTituloEleitorPessoaFisica			: numeroTituloEleitorPessoa,
    zonaTituloEleitorPessoaFisica			: zonaTituloEleitorPessoa,
    secaoTituloEleitorPessoaFisica			: secaoTituloEleitorPessoa,
    numeroCarteiraTrabalhoPessoaFisica		: numeroCarteiraTrabalhoPessoa,
    serieCarteiraTrabalhoPessoaFisica		: serieCarteiraTrabalhoPessoa,
    cpfPessoaFisica							: cpfPessoa,
    numeroCnhPessoaFisica					: numeroCnhPessoa,
    categoriaCnhPessoaFisica				: categoriaCnhPessoa,
    numeroCertificadoReservistaPessoaFisica	: numeroCertificadoReservistaPessoa,
    estaturaPessoaFisica					: estaturaPessoa.toString(),
    sexoPessoa								: sexoPessoa.capitaliza,
    pesoPessoaFisica						: pesoPessoa,
    naturalidadePessoaFisica				: naturalidadePessoa,
    estadoNaturalidadePessoaFisica			: estadoNaturalidadePessoa,
    paisNascimentoPessoaFisica				: paisNascimentoPessoa,
    racaPessoaFisica						: racaPessoa,
    corOlhosPessoaFisica					: corOlhosPessoa,
    numeroMatriculaFuncionario				: matriculaNumeroCodigo,
    dataInicioContrato						: matriculaDataInicioContrato,
    descricaoFuncao							: matriculaDescricaoCargo,
    nivelSalarial							: matriculaValorSalario,
    unidadePagamentoFuncionario				: matriculaFormaPagamento,
    dataVigorarAto							: atoDataVigorar,
    dataPublicacaoAto						: atoDataPublicacao,
    ementaAto								: atoEmenta,
    contaFgts								: matriculaContaFgts,
    dataOpcaoFgts							: matriculaDataOpcaoFgts,
    pai										: filiacaoPai,
    mae										: filiacaoMae,
    tipoLogradouro							: matriculaTipoLogradouro,
    descricaoLogradouro						: matriculaDescriacaoLogradouro,
    numeroLogradouro						: matriculaNumeroLogradouro,
    descricaoBairro							: matriculaBairro,
    descricaoCidade							: matriculaCidade,
    descricaoUfEstado						: matriculaUfEstado,
    descricaoCep							: matriculaCep,
    dataEmissaoPisPasep						: dataEmissaoPisPasepPessoa,
    numeroPisPasep							: numeroPisPasespPessoa,
    fotoPessoa								: fotoPessoa,
    dataRecisaoContrato						: dataDaRecisao,
    dataRetroativaRecisaoContrato				: buscarDataRetroativa(matricula),
    motivoRecisaoContrato					: motivoDaRecisao,
    nomeEntidade							: nomeDaEntidade,
    cnpjEntidade							: cnpjDaEntidade,
    logradouroEntidade						: logradouroDaEntidade,
    numeroEntidade							: numeroDaEntidade,
    bairroEntidade							: bairroDaEntidade,
    municipioEntidade						: municipioDaEntidade,
    ufEntidade								: ufDaEntidade,
    cepEntidade								: cepDaEntidade,
    tipoLogradouroEntidade					: tipoLogradouroDaEntidade,
    periodosAquisitivosLista				: dataFinalInicalPeriodoList,
    periodoFeriasAquisitivosLista			: dataFinalInicialPeriodoFeriasList,
    acidenteDoencaTrabalhoLista				: listaDataInicialFinalAfastamento,
    dependentePessoaFisicaLista				: dependentePessoaFisicaList,
    acidenteDoencaTrabalhoListaAux			: listaDataInicialFinalAfastamentoAux,
    salarioAlteradoLista					: salarioAlteradoList,
    funcaoAlteradoLista						: funcaoAlteradoList,
    ocorrenciasDisciplinarLista 			: ocorrenciasDisciplinarList,
    concurso								: matricula.concurso.numeroEdital
  )
}


retornar fonte
// 2026-12-15

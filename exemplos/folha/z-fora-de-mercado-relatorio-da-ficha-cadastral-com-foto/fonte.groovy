UtilParam = importar('utilitario_parametro')


fonteAto = Dados.'folha-integracao'.v1.ato;

esquema = [
  //DadosPessoaFisica
  imagem 								 : Esquema.caracter,												
  idPessoaFisica                         : Esquema.inteiro,
  nomePessoaFisica                       : Esquema.caracter,
  dataNascimentoPessoaFisica             : Esquema.caracter,
  nacionalidadePessoaFisica              : Esquema.caracter,
  estadoCivilPessoaFisica                : Esquema.caracter,
  numeroRgIdentidadePessoaFisica         : Esquema.caracter,
  dataEmissaoRgPessoaFisica              : Esquema.caracter,
  orgaoEmissorRgPessoaFisica             : Esquema.caracter,
  ufRg                                   : Esquema.caracter,
  numeroTituloEleitorPessoaFisica        : Esquema.caracter,
  zonaTituloEleitorPessoaFisica          : Esquema.caracter,
  secaoTituloEleitorPessoaFisica         : Esquema.caracter,
  numeroCarteiraTrabalhoPessoaFisica     : Esquema.caracter,
  serieCarteiraTrabalhoPessoaFisica      : Esquema.caracter,
  cpfPessoaFisica                        : Esquema.caracter,
  numeroCnhPessoaFisica                  : Esquema.caracter,
  categoriaCnhPessoaFisica               : Esquema.caracter,
  numeroCertificadoReservistaPessoaFisica: Esquema.caracter,
  estaturaPessoaFisica                   : Esquema.caracter,
  pesoPessoaFisica                       : Esquema.caracter,
  racaPessoaFisica                       : Esquema.caracter,
  corOlhosPessoaFisica                   : Esquema.caracter,
  naturalidadePessoaFisica               : Esquema.caracter,
  estadoNaturalidadePessoaFisica         : Esquema.caracter,
  paisNascimentoPessoaFisica             : Esquema.caracter,
  numeroMatriculaFuncionario             : Esquema.caracter,
  dataInicioContrato                     : Esquema.caracter,
  descricaoFuncao                        : Esquema.caracter,
  nivelSalarial                          : Esquema.numero,
  unidadePagamentoFuncionario            : Esquema.caracter,
  dataVigorarAto                         : Esquema.caracter,
  dataPublicacaoAto                      : Esquema.caracter,
  ementaAto                              : Esquema.caracter,
  contaFgts                              : Esquema.caracter,
  dataOpcaoFgts                          : Esquema.caracter,
  pai                                    : Esquema.caracter,
  mae                                    : Esquema.caracter,
  tipoLogradouro                         : Esquema.caracter,
  descricaoLogradouro                    : Esquema.caracter,
  numeroLogradouro                       : Esquema.caracter,
  descricaoBairro                        : Esquema.caracter,
  descricaoCidade                        : Esquema.caracter,
  descricaoUfEstado                      : Esquema.caracter,
  descricaoCep                           : Esquema.caracter,
  dataEmissaoPisPasep                    : Esquema.caracter,
  numeroPisPasep                         : Esquema.caracter,
  dataRecisaoContrato                    : Esquema.caracter,
  motivoRecisaoContrato                  : Esquema.caracter,
  nomeEntidade                           : Esquema.caracter,
  cnpjEntidade                           : Esquema.caracter,
  logradouroEntidade                     : Esquema.caracter,
  numeroEntidade                         : Esquema.caracter,
  bairroEntidade                         : Esquema.caracter,
  municipioEntidade                      : Esquema.caracter,
  ufEntidade                             : Esquema.caracter,
  cepEntidade                            : Esquema.caracter,
  tipoLogradouroEntidade                 : Esquema.caracter,
  
  periodosAquisitivosLista               : Esquema.lista(Esquema.objeto([
    dataInicialPeriodoAquisitivo: Esquema.caracter,
    dataFinalPeriodoAquisitivo  : Esquema.caracter
  ])),
  
  periodoFeriasAquisitivosLista          : Esquema.lista(Esquema.objeto([
    dataInicioPeriodoFerias: Esquema.caracter,
    dataFinalPeriodoFerias : Esquema.caracter
  ])),
  
  acidenteDoencaTrabalhoLista            : Esquema.lista(Esquema.objeto([
    dataInicialAfastamento: Esquema.caracter,
    dataFinalAfastamento  : Esquema.caracter
  ])),
  
  acidenteDoencaTrabalhoListaAux         : Esquema.lista(Esquema.objeto([
    dataInicialAfastamentoAux: Esquema.caracter,
    dataFinalAfastamentoAux  : Esquema.caracter
  ])),
  
  dependentePessoaFisicaLista            : Esquema.lista(Esquema.objeto([
    idDependente            : Esquema.caracter,
    nomeDependente          : Esquema.caracter,
    parentescoDependente    : Esquema.caracter,
    dataNascimentoDependente: Esquema.caracter
  ])),
  
  salarioAlteradoLista                   : Esquema.lista(Esquema.objeto([
    dataVigencia    : Esquema.caracter,
    valorSalarial   : Esquema.numero,
    unidadePagamento: Esquema.caracter
  ])),
  
  funcaoAlteradoLista                    : Esquema.lista(Esquema.objeto([
    dataVigencia   : Esquema.caracter,
    idFuncao       : Esquema.caracter,
    funcaoDescricao: Esquema.caracter,
    finalVigencia  : Esquema.caracter
  ]))
  
]

//Fonte de dados
fonte = Dados.dinamico.v2.novo(esquema)

dadosMatricula = Dados.pessoal.v1.matriculas
dadosEntidade = Dados.pessoal.v1.entidade
pessoaFisica = Dados.pessoal.v1.pessoaFisica
dadosAtos = Dados.pessoal.v1.atos
periodoAquisitivo = Dados.folha.v1.periodoAquisitivo
remuneracoes = Dados.folha.v1.remuneracoes
afastamentos = Dados.pessoal.v1.afastamentos
historicoMatricula = Dados.pessoal.v1.historicoMatricula

//Parâmetro de matricula
contador = 0
percorrer(parametros.matriculas.selecionados) {
  contador++
    }
se(contador > 0) {
  selecaoId = ("" + parametros.matriculas.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoMatricula = selecaoId
} senao {
  filtroSelecaoMatricula = ''
}

// Parâmetro Seleção Avançada
contador = 0
percorrer(parametros.selecaoAvancadaMatricula.selecionados) {
  contador++
    }
se(contador > 0) {
  selecaoId = ("" + parametros.selecaoAvancadaMatricula.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
} senao {
  filtroSelecaoAvancada = ''
}

// Parâmetro Seleção Mes Ano Admissao

dataInicioContratoMatricula = parametros.mesAnoAdmissao.valor

imprimir dataInicioContratoMatricula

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
  if (data.equals("01/01/1800")) {
    return ""
  }
  return data
  
}




def getFoto = { numeroMatricula ->
  //Aqui deve ser alterado futuramente para uma fonte de fotos de pessoas físicas
  dadosFotos = fonteAto.buscaDocumentos(campos: "idAto, key, url, conteudo, nome",parametros:["id":218174])
  
  foto = dadosFotos.find{ foto ->  foto.nome.replaceAll(/\D/, '').toInteger().equals(numeroMatricula.toInteger()) } 
  
  try{
    return foto.conteudo
  }catch(ignore){
    return ''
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
  
  percorrer(pessoaFisica.buscaFiliacao(campos: "id,nome, tipoFiliacao", parametros: [pessoaFisicaId: idPessoaFisicaFiliacao])) { filiacao ->
    if (filiacao.tipoFiliacao.toString() == "PAI") {
      filiacaoPai = filiacao.nome;
    } else {
      filiacaoMae = filiacao.nome;
    }
  }
}

def buscaDependente(parametroFuncionarioId) {
  dependentePessoaFisicaList = []
  
  criterioDependente = Criterio.onde('grau').contidoEm(['FILHO', 'CONJUGE', 'MENOR_TUTELADO'])
  contadorDependente = 0
  
  percorrer(pessoaFisica.buscaDependente(campos: "pessoaDependente.id, pessoaDependente.nome,grau, pessoaDependente.dataNascimento", parametros: [pessoaFisicaId: parametroFuncionarioId])) { dependente ->
    dataNascimentoParentesco = tratarDatasComAnoIncorreto(dependente.pessoaDependente.dataNascimento.formatar("dd/MM/yyyy"))
    
    if (contadorDependente < 5) {
      dependentePessoaFisicaList << [
        idDependente            : dependente.pessoaDependente.id.toString(),
        nomeDependente          : dependente.pessoaDependente.nome,
        parentescoDependente    : dependente.$grau.get("descricao"),
        dataNascimentoDependente: dataNascimentoParentesco
      ]
      contadorDependente++
        }
    
  }
  
}

def entidade(idFuncEntidade) {
  imprimir 'Percorrendo ENTIDADE'
  criterioEntidade = Criterio.onde('responsavel.id').igual(idFuncEntidade)
  percorrer(dadosEntidade.buscaEntidade(campos: "endereco.logradouro.tipoLogradouro.descricao, endereco.logradouro.descricao, endereco.bairro.nome, endereco.numero , endereco.bairro.municipio.nome, endereco.bairro.municipio.estado.sigla, endereco.logradouro.cep, cnpj, nome", criterio: criterioEntidade)) { dadosEntidade ->
    imprimir 'Entrei ENTIDADE'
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
  criterioFiltroFuncionario = Criterio.onde('id').igual(matIdFuncPessoaFisica);
  percorrer(pessoaFisica.busca(campos: "id, nome, dataNascimento, nacionalidade, estadoCivil, numeroRgIdentidade, dataEmissaoRg, orgaoEmissorRg, numeroTituloEleitor, zonaTituloEleitor, secaoTituloEleitor, numeroCarteiraTrabalho, serieCarteiraTrabalho, cpf, numeroCnh, categoriaCnh, numeroCertificadoReservista, estatura, peso, naturalidade, estadoNaturalidade,ufNaturalidade, paisNascimento,nacionalidade, raca, corOlhos, dataEmissaoPisPasep, ufRg", criterio: criterioFiltroFuncionario)) { pessoaFisica ->
    retornarPaiMaePessoaFisica(pessoaFisica.id)
    buscaDependente(pessoaFisica.id)
    idPessoa = pessoaFisica.id
    nomePessoa = pessoaFisica.nome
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
    estaturaPessoa = pessoaFisica.estatura == 0.0 ? "" : pessoaFisica.estatura.toString()
    pesoPessoa = pessoaFisica.peso == 0.0 ? "" : pessoaFisica.peso.toString()
    naturalidadePessoa = pessoaFisica.naturalidade
    estadoNaturalidadePessoa = pessoaFisica.ufNaturalidade
    paisNascimentoPessoa = pessoaFisica.paisNascimento
    racaPessoa = pessoaFisica.$raca != "" ? pessoaFisica.$raca.get("descricao") : ''
    corOlhosPessoa = pessoaFisica.$corOlhos != "" ? pessoaFisica.$corOlhos.get("descricao") : ''
    dataEmissaoPisPasepPessoa = tratarDatasComAnoIncorreto(pessoaFisica.dataEmissaoPisPasep.formatar("dd/MM/yyyy"))
    numeroPisPasespPessoa = formatarPisPasep(pessoaFisica.numeroPisPasep)
    
    imprimir 'ufRg:' + ufRg
    
    imprimir(pessoaFisica.estatura == 0.0)
    imprimir(pessoaFisica.peso == 0.0)
  }
}

def atoContrato(matIdAtoContrato) {
  criterioAtoContrato = Criterio.onde('id').igual(matIdAtoContrato);
  atoDataVigorar = ""
  atoDataPublicacao = ""
  atoEmenta = ""
  
  percorrer(dadosAtos.buscaAtos(campos: "dataVigorar, dataPublicacao, ementa", criterio: criterioAtoContrato)) { ato ->
    atoDataVigorar = tratarDatasComAnoIncorreto(ato.dataVigorar.formatar("dd/MM/yyyy"))
    atoDataPublicacao = tratarDatasComAnoIncorreto(ato.dataPublicacao.formatar("dd/MM/yyyy"))
    atoEmenta = ato.ementa
  }
}

def afastamentos(parametrosMatriculaId) {
  criterioAfastamento = Criterio.onde('matricula.id').igual(parametrosMatriculaId)
  .e('decorrente').igual('ACIDENTE_DOENCA')
  
  listaDataInicialFinalAfastamento = []
  listaDataInicialFinalAfastamentoAux = []
  contadorAfastamento = 0
  
  percorrer(afastamentos.busca(campos: "inicioAfastamento, fimAfastamento", criterio: criterioAfastamento, ordenacao: "inicioAfastamento desc ")) { afastamento ->
    inicioAfastamento = tratarDatasComAnoIncorreto(afastamento.inicioAfastamento.formatar("dd/MM/yyyy"))
    fimAfastamento = tratarDatasComAnoIncorreto(afastamento.fimAfastamento.formatar("dd/MM/yyyy"))
    
    if (contadorAfastamento < 4) {
      listaDataInicialFinalAfastamento << [
        dataInicialAfastamento: inicioAfastamento,
        dataFinalAfastamento  : fimAfastamento
      ]
      contadorAfastamento++
        } else if (contadorAfastamento < 8) {
      listaDataInicialFinalAfastamentoAux << [
        dataInicialAfastamentoAux: inicioAfastamento,
        dataFinalAfastamentoAux  : fimAfastamento
      ]
      contadorAfastamento++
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
  
  percorrer(remuneracoes.busca(campos: "matricula.id, tipoProcessamento, parametrosCalculoFerias.dataInicioGozo, parametrosCalculoFerias.dataFimGozo, parametrosCalculoRescisao.motivoRescisao, parametrosCalculoRescisao.dataDesligamento ", criterio: criterioRemuneracoes, ordenacao: "competencia desc")) { remuneracao ->
    
    if (remuneracao.tipoProcessamento == 'RESCISAO') {
      motivoDaRecisao = remuneracao.parametrosCalculoRescisao.motivoRescisao
      dataDaRecisao = tratarDatasComAnoIncorreto(remuneracao.parametrosCalculoRescisao.dataDesligamento.formatar("dd/MM/yyyy"))
    } else if (remuneracao.tipoProcessamento == 'FERIAS') {
      periodoFeriasInicial = tratarDatasComAnoIncorreto(remuneracao.parametrosCalculoFerias.dataInicioGozo.formatar("dd/MM/yyyy"))
      periodoFeriasFinal = tratarDatasComAnoIncorreto(remuneracao.parametrosCalculoFerias.dataFimGozo.formatar("dd/MM/yyyy"))
      
      periodoDataInicial = tratarDatasComAnoIncorreto(remuneracao.parametrosCalculoFerias.dataInicioPeriodoAquisitivoFerias.formatar("dd/MM/yyyy"))
      periodoDataFinal = tratarDatasComAnoIncorreto(remuneracao.parametrosCalculoFerias.dataFinalPeriodoAquisitivoFerias.formatar("dd/MM/yyyy"))
      
      periodosAquisitivos << [
        dataInicioPeriodoFerias     : periodoFeriasInicial,
        dataFinalPeriodoFerias      : periodoFeriasFinal,
        dataInicialPeriodoAquisitivo: periodoDataInicial,
        dataFinalPeriodoAquisitivo  : periodoDataFinal
      ]
    }
  }
  
  if (periodosAquisitivos.size() > 0) {
    ordenaPeriodosAquisitivos()
  }
}

def ordenaPeriodosAquisitivos() {
  periodosAquisitivos.sort { a, b -> b.dataInicialPeriodoAquisitivo <=> a.dataInicialPeriodoAquisitivo }
  
  periodosAquisitivos.take(6).each {
    dataFinalInicialPeriodoFeriasList << [
      dataInicioPeriodoFerias: it.dataInicioPeriodoFerias,
      dataFinalPeriodoFerias : it.dataFinalPeriodoFerias,
    ]
    dataFinalInicalPeriodoList << [
      dataInicialPeriodoAquisitivo: it.dataInicialPeriodoAquisitivo,
      dataFinalPeriodoAquisitivo  : it.dataFinalPeriodoAquisitivo
    ]
  }
}

def historicoMatricula(matricula, inicioVigenciaPrincipal) {
  salarioAlteradoList = []
  funcaoAlteradoList = []
  contadorSalario = 0
  contadorFuncao = 0
  criterioHistorico = Criterio.onde('origem.id').igual(matricula.id)
  
  //Salario Atual da matrícula
  dataInicioVigenciaMatriculaAtual = tratarDatasComAnoIncorreto(matricula.inicioVigencia.formatar("dd/MM/yyyy"))
  salarioAlteradoList << [
    dataVigencia    : dataInicioVigenciaMatriculaAtual,
    valorSalarial   : matricula.rendimentoMensal.toString(),
    unidadePagamento: tratarUnidadePagamento(matricula.funcionario.$unidadePagamento != "" ? matricula.funcionario.$unidadePagamento.get("valor") : "")
  ]
  //Alteração de cargo Atual
  funcaoAlteradoList << [
    dataVigencia   : matricula.inicioVigencia,
    idFuncao       : matricula.funcionario.cargo.id,
    funcaoDescricao: matricula.funcionario.cargo.descricao,
    finalVigencia  : null
  ]
  
  percorrer(historicoMatricula.buscaHistoricoMatricula(campos: "funcionario.cargo.descricao, funcionario.nivelSalarial.valor, funcionario.salarioAlterado, inicioVigencia, funcionario.cargoComissionado.descricao, funcionario.unidadePagamento, funcionario.ocupaVagaComissionado, funcionario.cargoAlterado, funcionario.cargo.id, rendimentoMensal", ordenacao: "inicioVigencia desc", criterio: criterioHistorico)) { historico ->
    
    historicoInicioVigencia = tratarDatasComAnoIncorreto(historico.inicioVigencia.formatar("dd/MM/yyyy"))
    historicoSalarioAlterado = historico.funcionario.salarioAlterado
    historicoValorSalarial = historico.rendimentoMensal
    historicoUnidadePagamento = tratarUnidadePagamento(historico.funcionario.$unidadePagamento != "" ? historico.funcionario.$unidadePagamento.get("valor") : "")
    
    historicoCargoId = historico.funcionario.cargo.id.toString()
    historicoCargoAlterado = historico.funcionario.cargoAlterado
    historicoCargoDescricao = historico.funcionario.cargo.descricao
    
    historicoCargoComissionadoDescricao = historico.funcionario.cargoComissionado.descricao
    historicoOcupaVagaComissionada = historico.funcionario.ocupaVagaComissionado
    historicoFinalVigencia = null
    
    if (historicoSalarioAlterado) {
      if (contadorSalario < 6) {
        salarioAlteradoList << [
          dataVigencia    : historicoInicioVigencia,
          valorSalarial   : historicoValorSalarial.toString(),
          unidadePagamento: historicoUnidadePagamento
        ]
        contadorSalario++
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
        contadorFuncao++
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
      it.finalVigencia = tratarDatasComAnoIncorreto(it.finalVigencia.formatar("dd/MM/yyyy"))
    }
  }
}

if (dataInicioContratoMatricula != null) {
  def competencia = UtilParam.retornaInicioFimMes(dataInicioContratoMatricula)
  
  imprimir competencia
  
  if (filtroSelecaoMatricula != "") {
    criterioMatricula = Criterio
    .onde('id').contidoEm(filtroSelecaoMatricula, [delimitador: ''])
    .e('dataInicioContrato').maiorOuIgualQue(competencia.inicio, [formatacao: 'yyyy-MM-dd'])
    .e('dataInicioContrato').menorOuIgualQue(competencia.fim, [formatacao: 'yyyy-MM-dd'])
  } else {
    criterioMatricula = Criterio
    .onde('dataInicioContrato').maiorOuIgualQue(competencia.inicio, [formatacao: 'yyyy-MM-dd'])
    .e('dataInicioContrato').menorOuIgualQue(competencia.fim, [formatacao: 'yyyy-MM-dd'])
  }
} else {
  if (filtroSelecaoMatricula != "") {
    criterioMatricula = Criterio.onde('id').contidoEm(filtroSelecaoMatricula, [delimitador: ''])
  } else {
    criterioMatricula = ""
  }
}

percorrer(dadosMatricula.busca(campos: "pessoa.id, codigoMatricula.numero, codigoMatricula.contrato, dataInicioContrato, funcionario.cargo.descricao, funcionario.nivelSalarial.valor, funcionario.unidadePagamento, atoContrato.id, funcionario.dataOpcao, funcionario.contaFgts, pessoa.filiacao.nome, pessoa.endereco.logradouro.tipoLogradouro.descricao, pessoa.endereco.logradouro.descricao, pessoa.endereco.bairro.nome,pessoa.endereco.bairro.municipio.nome, funcionario.vinculoEmpregaticio.id, inicioVigencia, rendimentoMensal", ordenacao: ordenacaoMatricula, parametros: [selecaoAvancada: filtroSelecaoAvancada], criterio: criterioMatricula)) { matricula ->
  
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
  
  
  def foto = getFoto(matricula.codigoMatricula.numero)
  imprimir ' FOTO ' + foto
  
  fonte.inserirLinha(
    imagem : foto,
    idPessoaFisica: idPessoa,
    nomePessoaFisica: nomePessoa,
    dataNascimentoPessoaFisica: dataNascimentoPessoa,
    nacionalidadePessoaFisica: nacionalidadePessoa,
    estadoCivilPessoaFisica: estadoCivilPessoa.toString(),
    numeroRgIdentidadePessoaFisica: numeroRgIdentidadePessoa,
    dataEmissaoRgPessoaFisica: dataEmissaoRgPessoa,
    orgaoEmissorRgPessoaFisica: orgaoEmissorRgPessoa,
    ufRg: ufRg,
    numeroTituloEleitorPessoaFisica: numeroTituloEleitorPessoa,
    zonaTituloEleitorPessoaFisica: zonaTituloEleitorPessoa,
    secaoTituloEleitorPessoaFisica: secaoTituloEleitorPessoa,
    numeroCarteiraTrabalhoPessoaFisica: numeroCarteiraTrabalhoPessoa,
    serieCarteiraTrabalhoPessoaFisica: serieCarteiraTrabalhoPessoa,
    cpfPessoaFisica: cpfPessoa,
    numeroCnhPessoaFisica: numeroCnhPessoa,
    categoriaCnhPessoaFisica: categoriaCnhPessoa,
    numeroCertificadoReservistaPessoaFisica: numeroCertificadoReservistaPessoa,
    estaturaPessoaFisica: estaturaPessoa.toString(),
    pesoPessoaFisica: pesoPessoa,
    naturalidadePessoaFisica: naturalidadePessoa,
    estadoNaturalidadePessoaFisica: estadoNaturalidadePessoa,
    paisNascimentoPessoaFisica: paisNascimentoPessoa,
    racaPessoaFisica: racaPessoa,
    corOlhosPessoaFisica: corOlhosPessoa,
    
    numeroMatriculaFuncionario: matriculaNumeroCodigo,
    dataInicioContrato: matriculaDataInicioContrato,
    descricaoFuncao: matriculaDescricaoCargo,
    nivelSalarial: matriculaValorSalario,
    unidadePagamentoFuncionario: matriculaFormaPagamento,
    dataVigorarAto: atoDataVigorar,
    dataPublicacaoAto: atoDataPublicacao,
    ementaAto: atoEmenta,
    
    contaFgts: matriculaContaFgts,
    dataOpcaoFgts: matriculaDataOpcaoFgts,
    
    pai: filiacaoPai,
    mae: filiacaoMae,
    
    tipoLogradouro: matriculaTipoLogradouro,
    descricaoLogradouro: matriculaDescriacaoLogradouro,
    numeroLogradouro: matriculaNumeroLogradouro,
    descricaoBairro: matriculaBairro,
    descricaoCidade: matriculaCidade,
    descricaoUfEstado: matriculaUfEstado,
    descricaoCep: matriculaCep,
    
    dataEmissaoPisPasep: dataEmissaoPisPasepPessoa,
    numeroPisPasep: numeroPisPasespPessoa,
    dataRecisaoContrato: dataDaRecisao,
    motivoRecisaoContrato: motivoDaRecisao,
    
    nomeEntidade: nomeDaEntidade,
    cnpjEntidade: cnpjDaEntidade,
    logradouroEntidade: logradouroDaEntidade,
    numeroEntidade: numeroDaEntidade,
    bairroEntidade: bairroDaEntidade,
    municipioEntidade: municipioDaEntidade,
    ufEntidade: ufDaEntidade,
    cepEntidade: cepDaEntidade,
    tipoLogradouroEntidade: tipoLogradouroDaEntidade,
    
    periodosAquisitivosLista: dataFinalInicalPeriodoList,
    periodoFeriasAquisitivosLista: dataFinalInicialPeriodoFeriasList,
    acidenteDoencaTrabalhoLista: listaDataInicialFinalAfastamento,
    dependentePessoaFisicaLista: dependentePessoaFisicaList,
    acidenteDoencaTrabalhoListaAux: listaDataInicialFinalAfastamentoAux,
    salarioAlteradoLista: salarioAlteradoList,
    funcaoAlteradoLista: funcaoAlteradoList
  )
}


retornar fonte
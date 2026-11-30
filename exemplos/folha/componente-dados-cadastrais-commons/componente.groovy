def criarArquivo = { nomeArquivo->
  
  def criarNomeArquivoTxt = { nome ->
    def tipoOperacao = "INSERIR"
    return nome + "_" + tipoOperacao + "_flytransparenciaPessoal_${Datas.formatar(Datas.hoje(), 'dd-MM-yyyy')}.txt"
  }
  return Arquivo.novo(criarNomeArquivoTxt(nomeArquivo), 'txt', [encoding: 'iso-8859-1'])
}

def criarArquivoLote = { nomeArquivo, competenciaEnvio ->
  
  def criarNomeArquivoTxtLote = { nome, competencia ->
    def tipoOperacao = "INSERIR"
    return nome + "_" + tipoOperacao+ "_" + competencia + "_flytransparenciaPessoal_${Datas.formatar(Datas.hoje(), 'dd-MM-yyyy')}.txt"
  }
  return Arquivo.novo(criarNomeArquivoTxtLote(nomeArquivo, competenciaEnvio), 'txt', [encoding: 'iso-8859-1'])
}

def fonteArquivoTxt = { params ->
  def MAP_FONTE = [:]
  String fieldsFolha = "id, dataFechamentoFolha, tipoProcessamento, subTipoProcessamento, competencia, matricula, matriculaId, dataPagamento, sequencial, operacao, entidade, situacao, listaEventos(id, configuracaoEventoId, matriculaId, tipo, classificacao, valor, referencia, enviarAoTransparenciaFly, replicado)"
  if (params.ENVIA_DEMAIS_DADOS_PESSOAL_CARGA_INICIAL) {
    MAP_FONTE = [
      'entidade'                             : Dados[params.FONTE_INTEGRACAO].v1.entidade.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'id, cnpj asc'),
      'vinculoEmpregaticio'                  : Dados[params.FONTE_INTEGRACAO].v1.vinculoEmpregaticio.buscarTodos(criterio: params.FILTRO, ordenacao: 'id, descricao asc'),
      'tipoAto'                              : Dados[params.FONTE_INTEGRACAO].v1.tipoAto.buscarTodos(criterio: params.FILTRO, ordenacao: 'id, nome asc'),
      'ato'                                  : Dados[params.FONTE_INTEGRACAO].v1.ato.buscarTodos(criterio: params.FILTRO, ordenacao: 'id, tipoId asc'),
      'horarioPonto'                         : Dados[params.FONTE_INTEGRACAO].v1.horarioPonto.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'entidade, id asc'),
      'configuracaoOrganograma'              : Dados[params.FONTE_INTEGRACAO].v1.configuracaoOrganograma.buscarTodos(criterio: params.FILTRO, ordenacao: 'id asc'),
      'nivelOrganograma'                     : Dados[params.FONTE_INTEGRACAO].v1.nivelOrganograma.buscarTodos(criterio: params.FILTRO, ordenacao: "id, nivel asc"),
      'organograma'                          : Dados[params.FONTE_INTEGRACAO].v1.organograma.buscarTodos(criterio: params.FILTRO, ordenacao: 'configuracaoOrganogramaId, id asc'),
      'tipoAfastamento'                      : Dados[params.FONTE_INTEGRACAO].v1.tipoAfastamento.buscarTodos(criterio: params.FILTRO, ordenacao: 'id, descricao asc'),
      'tipoCargo'                            : Dados[params.FONTE_INTEGRACAO].v1.tipoCargo.buscarTodos(criterio: params.FILTRO, ordenacao: 'id asc', campos: 'camposAdicionais(padrao(tipo_de_cargo))'),
      'concurso'                             : Dados[params.FONTE_INTEGRACAO].v1.concurso.buscarTodos(criterio: params.FILTRO, ordenacao: 'id asc'),
      'pensionista'                          : Dados[params.FONTE_INTEGRACAO].v1.pensionista.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'matricula asc'),
      'estagiario'                           : Dados[params.FONTE_INTEGRACAO].v1.estagiario.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'matricula asc'),
      'matriculaLotacaoFisica'               : Dados[params.FONTE_INTEGRACAO].v1.matriculaLotacaoFisica.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'matriculaId asc'),
      'historicoVinculoTemporarioFuncionario': Dados[params.FONTE_INTEGRACAO].v1.historicoVinculoTemporarioFuncionario.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'funcionarioId asc'),
      'afastamento'                          : Dados[params.FONTE_INTEGRACAO].v1.afastamento.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'matriculaIdentificador asc'),
      'transferencia'                        : Dados[params.FONTE_INTEGRACAO].v1.transferencia.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'funcionarioId asc'),
      'historicoSalarialMatricula'           : Dados[params.FONTE_INTEGRACAO].v1.historicoSalarialMatricula.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'matricula asc'),
      'historicoCargoMatricula'              : Dados[params.FONTE_INTEGRACAO].v1.historicoCargoMatricula.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: "vigencia desc"),
      'nivelSalarial'                        : Dados[params.FONTE_INTEGRACAO].v1.nivelSalarial.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'id asc'),
      'historicoNivelSalarial'               : Dados[params.FONTE_INTEGRACAO].v1.historicoNivelSalarial.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'id asc'),
      'classeReferencia'                     : Dados[params.FONTE_INTEGRACAO].v1.classeReferencia.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS),
      'historicoClasseReferencia'            : Dados[params.FONTE_INTEGRACAO].v1.historicoClasseReferencia.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS),
      'localTrabalho'                        : Dados[params.FONTE_INTEGRACAO].v1.localTrabalho.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'id asc'),
      'cargo'                                : Dados[params.FONTE_INTEGRACAO].v1.cargo.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'id asc'),
      'historicoCargo'                       : Dados[params.FONTE_INTEGRACAO].v1.historicoCargo.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'cargoId asc'),
      'folha'                                : Dados[params.FONTE_INTEGRACAO].v1.folha.buscarTodos(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_MOVIMENTOS, campos: fieldsFolha),
      'eventoAgrupador'                      : Dados[params.FONTE_INTEGRACAO].v1.eventoAgrupador.buscarTodos(criterio: params.FILTRO, ordenacao: 'id asc'),
      'evento'                               : Dados[params.FONTE_INTEGRACAO].v1.evento.buscarTodos(criterio: params.FILTRO + ' and enviarAoTransparenciaFly = true and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'id, descricao asc'),
      'pessoa'                               : Dados[params.FONTE_INTEGRACAO].v1.pessoa.buscarTodos(criterio: params.FILTRO, ordenacao: 'id, nome asc'),
      'pessoaJuridica'                       : Dados.pessoal.v2.pessoaJuridica.busca(campos: "id, tipo, razaoSocial, cnpj", ordenacao: 'id, razaoSocial asc'),
    ]
  } else {
    MAP_FONTE = [
      'entidade'                             : Dados[params.FONTE_INTEGRACAO].v1.entidade.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'id, cnpj asc'),
      'vinculoEmpregaticio'                  : Dados[params.FONTE_INTEGRACAO].v1.vinculoEmpregaticio.buscarIncremental(parametros: ["integracao": "transparencia"], ordenacao: 'id, descricao asc'),
      'tipoAto'                              : Dados[params.FONTE_INTEGRACAO].v1.tipoAto.buscarIncremental(parametros: ["integracao": "transparencia"], ordenacao: 'id, nome asc'),
      'ato'                                  : Dados[params.FONTE_INTEGRACAO].v1.ato.buscarIncremental(parametros: ["integracao": "transparencia"], ordenacao: 'id, tipoAto asc'),
      'horarioPonto'                         : Dados[params.FONTE_INTEGRACAO].v1.horarioPonto.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'idEntidade, idHorarioPonto asc'),
      'configuracaoOrganograma'              : Dados[params.FONTE_INTEGRACAO].v1.configuracaoOrganograma.buscarIncremental(parametros: ["integracao": "transparencia"], ordenacao: 'id asc'),
      'nivelOrganograma'                     : Dados[params.FONTE_INTEGRACAO].v1.nivelOrganograma.buscarIncremental(parametros: ["integracao": "transparencia"], ordenacao: "nivel, id, idNiveisOrganograma asc"),
      'organograma'                          : Dados[params.FONTE_INTEGRACAO].v1.organograma.buscarIncremental(parametros: ["integracao": "transparencia"], ordenacao: 'configuracaoOrganogramaId, id asc'),
      'tipoAfastamento'                      : Dados[params.FONTE_INTEGRACAO].v1.tipoAfastamento.buscarIncremental(parametros: ["integracao": "transparencia"], ordenacao: 'id, descricao asc'),
      'tipoCargo'                            : Dados[params.FONTE_INTEGRACAO].v1.tipoCargo.buscarIncremental(parametros: ["integracao": "transparencia"], ordenacao: 'id, descricao asc'),
      'concurso'                             : Dados[params.FONTE_INTEGRACAO].v1.concurso.buscarIncremental(parametros: ["integracao": "transparencia"], ordenacao: 'id, tipoConcurso asc'),
      'pensionista'                          : Dados[params.FONTE_INTEGRACAO].v1.pensionista.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'matricula asc'),
      'estagiario'                           : Dados[params.FONTE_INTEGRACAO].v1.estagiario.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'matricula asc'),
      'matriculaLotacaoFisica'               : Dados[params.FONTE_INTEGRACAO].v1.matriculaLotacaoFisica.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'matriculaId asc'),
      'historicoVinculoTemporarioFuncionario': Dados[params.FONTE_INTEGRACAO].v1.historicoVinculoTemporarioFuncionario.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'funcionarioId asc'),
      'afastamento'                          : Dados[params.FONTE_INTEGRACAO].v1.afastamento.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'matriculaIdentificador asc'),
      'transferencia'                        : Dados[params.FONTE_INTEGRACAO].v1.transferencia.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'funcionarioId asc'),
      'historicoSalarialMatricula'           : Dados[params.FONTE_INTEGRACAO].v1.historicoSalarialMatricula.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'matricula asc'),
      'historicoCargoMatricula'              : Dados[params.FONTE_INTEGRACAO].v1.historicoCargoMatricula.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: "vigencia desc"),
      'nivelSalarial'                        : Dados[params.FONTE_INTEGRACAO].v1.nivelSalarial.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'id asc'),
      'historicoNivelSalarial'               : Dados[params.FONTE_INTEGRACAO].v1.historicoNivelSalarial.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'id asc'),
      'classeReferencia'                     : Dados[params.FONTE_INTEGRACAO].v1.classeReferencia.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'nivelId asc'),
      'historicoClasseReferencia'            : Dados[params.FONTE_INTEGRACAO].v1.historicoClasseReferencia.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'nivelId asc'),
      'localTrabalho'                        : Dados[params.FONTE_INTEGRACAO].v1.localTrabalho.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'id asc'),
      'cargo'                                : Dados[params.FONTE_INTEGRACAO].v1.cargo.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'id asc'),
      'historicoCargo'                       : Dados[params.FONTE_INTEGRACAO].v1.historicoCargo.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_INICIAL_DADOS, ordenacao: 'cargoId asc'),
      'folha'                                : Dados[params.FONTE_INTEGRACAO].v1.folha.buscarIncremental(criterio: params.FILTRO + ' and ' + params.FILTRO_COMPETENCIA_MOVIMENTOS, parametros: ["integracao": "transparencia"], campos: fieldsFolha),
      'eventoAgrupador'                      : Dados[params.FONTE_INTEGRACAO].v1.eventoAgrupador.buscarIncremental(parametros: ["integracao": "transparencia"], ordenacao: 'id, tipoAgrupador asc'),
      'evento'                               : Dados[params.FONTE_INTEGRACAO].v1.evento.buscarIncremental(parametros: ["integracao": "transparencia"], criterio: params.FILTRO, ordenacao: 'id, descricao asc'),
      'pessoa'                               : Dados[params.FONTE_INTEGRACAO].v1.pessoa.buscarIncremental(parametros: ["integracao": "transparencia"], ordenacao: 'id, nome asc'),
      'pessoaJuridica'                       : Dados.pessoal.v2.pessoaJuridica.busca(campos: "id, tipo, razaoSocial, cnpj", ordenacao: 'id, razaoSocial asc'),
    ]
  }
  
  return MAP_FONTE
}

def empacotarArquivoParaEnvio = { sequenciaArquivo, arquivo ->
  def arquivoZip = null
  if (sequenciaArquivo < 10) {
    arquivoZip = Arquivo.novo("pessoal_0" + sequenciaArquivo + ".zip", 'zip')
  } else {
    arquivoZip = Arquivo.novo("pessoal_" + sequenciaArquivo + ".zip", 'zip')
  }
  
  if (arquivo != null) {
    arquivoZip.adicionar(arquivo)
    arquivo.fechar()
  }
  
  return arquivoZip
}

def emiteMensagemInicioEscrita = { message ->
  imprimir "Iniciando a escrita das informações de ${message}..."
  return Datas.hoje()
}

def emiteMensagemFinalizadoEscrita = { dataInicio ->
  imprimir "Finalizada a escrita das informações com um tempo total de ${Datas.diferencaSegundos(dataInicio, Datas.hoje())} segundos."
}

def emiteMensagemInicioProcesso = { nomeArquivo ->
  imprimir "Iniciando o processo de geração do arquivo ${nomeArquivo}..."
  return Datas.hoje()
}

def emiteMensagemFinalizaProcesso = { dataInicio, nomeArquivo ->
  imprimir "Finalizado o arquivo ${nomeArquivo} com um tempo total de ${Datas.diferencaSegundos(dataInicio, Datas.hoje())} segundos."
}

exportar(
  criarArquivo: criarArquivo,
  criarArquivoLote: criarArquivoLote,
  fonteArquivoTxt: fonteArquivoTxt,
  empacotarArquivoParaEnvio: empacotarArquivoParaEnvio,
  emiteMensagemInicioEscrita: emiteMensagemInicioEscrita,
  emiteMensagemFinalizadoEscrita: emiteMensagemFinalizadoEscrita,
  emiteMensagemInicioProcesso: emiteMensagemInicioProcesso,
  emiteMensagemFinalizaProcesso: emiteMensagemFinalizaProcesso,
  
)


//-- Alterado para a DE
dadosHist = importar('dados_historico_matricula')
UtilParam = importar('utilitario_parametro')

esquema = [
  cnpjEmpregador                  : Esquema.caracter,
  razaoSocialEmpregador           : Esquema.caracter,
  enderecoEmpregador              : Esquema.caracter,
  bairroEmpregador                : Esquema.caracter,
  municipioEmpregador             : Esquema.caracter,
  ufEmpregador                    : Esquema.caracter,
  cepEmpregador                   : Esquema.caracter,
  cnaeEmpregador                  : Esquema.caracter,
  pisPasepTrabalhador             : Esquema.caracter,
  nomeTrabalhador                 : Esquema.caracter,
  enderecoTrabalhador             : Esquema.caracter,
  bairroTrabalhador               : Esquema.caracter,
  municipioTrabalhador            : Esquema.caracter,
  ufTrabalhador                   : Esquema.caracter,
  cepTrabalhador                  : Esquema.caracter,
  carteiraTrabalhoTrabalhador     : Esquema.caracter,
  cpfTrabalhador                  : Esquema.caracter,
  dataNascimentoTrabalhador       : Esquema.caracter,
  nomeMaeTrabalhador              : Esquema.caracter,
  remuneracaoFinsRecisorioContrato: Esquema.numero,
  dataAdmissaoContrato            : Esquema.caracter,
  dataAvisoPrevioContrato         : Esquema.caracter,
  dataAfastamentoContrato         : Esquema.caracter,
  causaAfastamentoContrato        : Esquema.caracter,
  codAfastamentoContrato          : Esquema.caracter,
  pensaoAlimenticiaContrato       : Esquema.caracter,
  categoriaTrabalhadorContrato    : Esquema.caracter,
  proventosRecisorias             : Esquema.lista(Esquema.objeto([
    codigoProventos    : Esquema.caracter,
    eventoProventos    : Esquema.caracter,
    referenciaProventos: Esquema.numero,
    valorProventos     : Esquema.numero
  ])),
  descontoRescisorias             : Esquema.lista(Esquema.objeto([
    codigoDesconto    : Esquema.caracter,
    eventoDesconto    : Esquema.caracter,
    referenciaDesconto: Esquema.numero,
    valorDesconto     : Esquema.numero
  ])),
  totalBruto                      : Esquema.numero,
  totalDeducao                    : Esquema.numero,
  valorLiquido                    : Esquema.numero
]

// Lista de fonte de dados utilizado para relatório.
fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidade = Dados.pessoal.v2.entidade
fonteManutencaoEstabelecimento = Dados.folha.v2.manutencaoEstabelecimento
fonteMatriculas = Dados.pessoal.v2.matriculas
fonteRemuneracoes = Dados.folha.v2.remuneracoes
fonteMotivosRescisao = Dados.folha.v2.motivosRescisao
fonteAfastamentos = Dados.pessoal.v2.afastamentos
pessoaFisica = Dados.pessoal.v2.pessoaFisica

// Variaveis auxiliares
empregador = [:]
trabalhador = [:]
contrato = [:]
//proventos = []
//descontos = []
valorTotal = 0.00
valorDescontos = 0.00
valorLiquido = 0.00

// Parâmetro Seleção Avançada
filtroSelecaoAvancada = ''
if (parametros.selecaoAvancadaMatricula.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancadaMatricula.selecionados).substituir("[", "").substituir("]", "")
  filtroSelecaoAvancada = "id in ($selecaoId)"
}

// Parâmetro Matriculas
filtroSelecaoMatricula = ''
if (parametros.matriculas.selecionados.size() > 0) {
  selecaoId = ("" + parametros.matriculas.selecionados).substituir("[", "").substituir("]", "")
  filtroSelecaoMatricula = selecaoId
}

// Parâmetro das datas
dataInicio = parametros.dataInicial.valor
dataFinal = parametros.dataFinal.valor
competenciaInicial = dataInicio?.format("yyyy-MM")
competenciaFinal = dataFinal?.format("yyyy-MM")

competencia = UtilParam.retornaInicioFimMes(dataFinal.formatar("yyyy-MM-dd")).fim
competenciaUltimoDia = competencia.formatar("yyyy-MM-dd")
competenciaUltimoDia = competenciaUltimoDia.toString() + "T00:00:00.000"

exibeEventoFerias = parametros.exibeEventoFerias.selecionado

// Parâmetro subProcessamento
subProcessamento = parametros.subProcessamento.selecionado

// Parametro Limites
limiteMinimo = parametros.limiteMinimo.valor
limiteMaximo = parametros.limiteMaximo.valor

// Parâmetro ordem
ordem = (parametros.ordem.selecionado).toString() + " asc"

def init() {
  getDadosEntidade()
  dadosMatriculas = []
  criterioMatricula = retornaCriterioMatricula()
  camposMatricula = "rescisao(motivoRescisao(id, classificacaoSaqueFgts)), id, rendimentoMensal, dataInicioContrato, pessoa(id, nome, pis, endereco(bairro(nome, municipio(nome, uf)), logradouro(descricao, tipoLogradouro(descricao)), numero, complemento, cep), ctps, serieCtps, ufEmissaoCtps, cpf, dataNascimento), funcionario(vinculoEmpregaticio(sefip)), conselheiroTutelar(vinculoEmpregaticio(sefip))"
  fonteMatriculas.busca(campos: camposMatricula, criterio: criterioMatricula, parametros: [selecaoAvancada: filtroSelecaoAvancada], ordenacao: ordem).each { itemMatriculas ->
    dadosMatriculas << itemMatriculas
  }
  
  dadosMatriculas.forEach({ matricula ->
    initOrResetListAuxiliar()
    dadoRemuneracoes(matricula)
    totalBrutoTotalLiquido()
    
    if (valorLiquido >= limiteMinimo && valorLiquido <= limiteMaximo) {
      dadosDaMatricula(matricula)
      dadosAfastamento(matricula)
      dadoMotivoRecisao(matricula)
      dadoDependentePessoaFisica(matricula)
      inserirLinhaRelatorio()
    }
    initOrResetListAuxiliar()
  })
}

def dadosDaMatricula(matricula) {
  dadosHistMat = dadosHist.getHistorico(matricula.id, competenciaUltimoDia)
  logradouro = matricula.pessoa.endereco.logradouro.descricao
  nrLogradouro = matricula.pessoa.endereco.numero
  complemento = matricula.pessoa.endereco.complemento
  tipoLogradouro = matricula.pessoa.endereco.logradouro.tipoLogradouro.descricao
  enderecoTrabalhador = tipoLogradouro + ' ' + logradouro + ' ' + nrLogradouro + ' ' + complemento
  ctpsTrabalhador = matricula.pessoa.ctps + ' / ' + matricula.pessoa.serieCtps + ' / ' + matricula.pessoa.ufEmissaoCtps
  trabalhador.pisPasepTrabalhador = matricula.pessoa.pis
  nomeSocial = getNomeSocial(matricula.pessoa.id)
  trabalhador.nomeTrabalhador = matricula.pessoa.nome
  trabalhador.enderecoTrabalhador = enderecoTrabalhador
  trabalhador.bairroTrabalhador = matricula.pessoa.endereco.bairro.nome
  trabalhador.municipioTrabalhador = matricula.pessoa.endereco.bairro.municipio.nome
  trabalhador.ufTrabalhador = matricula.pessoa.endereco.bairro.municipio.uf
  trabalhador.cepTrabalhador = matricula.pessoa.endereco.cep
  trabalhador.carteiraTrabalhoTrabalhador = ctpsTrabalhador
  trabalhador.cpfTrabalhador = matricula.pessoa.cpf
  trabalhador.dataNascimentoTrabalhador = matricula.pessoa.dataNascimento.formatar('dd/MM/yyyy')
  trabalhador.nomeMaeTrabalhador = retornaMae(matricula)
  
  if (matricula.funcionario.vinculoEmpregaticio.$sefip != '') {
    contrato.categoriaTrabalhadorContrato = (matricula.funcionario.vinculoEmpregaticio.$sefip.get('descricao')).substring(0, 2)
  } else if (matricula.conselheiroTutelar.vinculoEmpregaticio.$sefip != '') {
    contrato.categoriaTrabalhadorContrato = (matricula.conselheiroTutelar.vinculoEmpregaticio.$sefip.get('descricao')).substring(0, 2)
  }
  
  contrato.remuneracaoFinsRecisorioContrato = dadosHistMat.rendimentoMensal
  contrato.dataAdmissaoContrato = matricula.dataInicioContrato
}

def getDadosEntidade() {
  camposEntidade = "id, cnpj, nome, endereco(numero, logradouro(cep, tipoLogradouro(descricao), descricao, municipio(nome, estado(sigla))), complemento, bairro(nome))"
  fonteEntidade.buscaEntidade(campos: camposEntidade).each { entidade ->
    empregador = [
      cnpjEmpregador       : '',
      razaoSocialEmpregador: '',
      enderecoEmpregador   : '',
      bairroEmpregador     : '',
      municipioEmpregador  : '',
      ufEmpregador         : '',
      cepEmpregador        : '',
      cnaeEmpregador       : ''
    ]
    
    cnaeEmpregador = ''
    filtroManutencaoEstabelecimento = "entidade = " + entidade.id
    fonteManutencaoEstabelecimento.busca(campos: "encargosGeral(cnaePreponderante)", criterio: filtroManutencaoEstabelecimento).each { itemManutencao ->
      cnaeEmpregador = itemManutencao.encargosGeral.cnaePreponderante
    }
    
    logradouro = entidade.endereco.logradouro.descricao
    nrLogradouro = entidade.endereco.numero
    tipoLogradouro = entidade.endereco.logradouro.tipoLogradouro.descricao
    complemento = entidade.endereco.complemento
    enderecoEntidadeAux = tipoLogradouro + ' ' + logradouro + ', ' + nrLogradouro + ', ' + complemento
    empregador.cnpjEmpregador = entidade.cnpj
    empregador.razaoSocialEmpregador = entidade.nome
    empregador.enderecoEmpregador = enderecoEntidadeAux
    empregador.bairroEmpregador = entidade.endereco.bairro.nome
    empregador.municipioEmpregador = entidade.endereco.logradouro.municipio.nome
    empregador.ufEmpregador = entidade.endereco.logradouro.municipio.estado.sigla
    empregador.cepEmpregador = formatarCep(entidade.endereco.logradouro.cep)
    empregador.cnaeEmpregador = cnaeEmpregador
  }
}

def retornaMae(matricula) {
  filiacaoMae = ""
  idPessoaFisicaFiliacao = matricula.pessoa.id
  pessoaFisica.buscaFiliacao(campos: "id, nome, tipoFiliacao", parametros: [pessoaFisicaId: idPessoaFisicaFiliacao]).each() { filiacao ->
    if (filiacao.tipoFiliacao.toString() == "MAE") {
      filiacaoMae = filiacao.nome
    }
  }
  return filiacaoMae
}

def dadoRemuneracoes(matricula) {
  criterioFolha = Criterio.onde('matricula.id').igual(matricula.id)
  .e('tipoProcessamento').igual('RESCISAO')
  .e('subTipoProcessamento').igual(subProcessamento.toString())
  .e('competencia').maiorOuIgualQue(competenciaInicial)
  .e('competencia').menorOuIgualQue(competenciaFinal)
  
  imprimir 'criterioFolha: ' + criterioFolha
  
  dadosRemuneracoes = fonteRemuneracoes.busca(criterio: criterioFolha, campos: "id, parametrosCalculoRescisao(dataAvisoPrevio), valorLiquido, competencia, dataPagamento", ordenacao: "competencia desc").collect{ it }
  
  imprimir 'dadosRemuneracoes: ' + dadosRemuneracoes
  
  if (dadosRemuneracoes.size() > 0){
    dadosRemuneracoes.each{ item ->
      contrato.dataAvisoPrevioContrato = tratarDatasComAnoIncorreto(item.parametrosCalculoRescisao.dataAvisoPrevio.formatar('dd/MM/yyyy'))
      percorrerEventosFolhas(item)
    }
  }
}

def dadosAfastamento(matricula) {
  criterioAfastamento = Criterio.onde('matricula.id').igual(matricula.id).e('decorrente').igual('RESCISAO')
  fonteAfastamentos.busca(campos: "id, inicioAfastamento", criterio: criterioAfastamento).each { itemAfastamento ->
    contrato.dataAfastamentoContrato = itemAfastamento.inicioAfastamento.formatar('dd/MM/yyyy')
  }
}

def dadoMotivoRecisao(matricula) {
  criterioMotivo = Criterio.onde('id').igual(matricula.rescisao.motivoRescisao.id)
  camposMotivoRescisao = "id, descricao, classificacaoSaqueFgts"
  fonteMotivosRescisao.busca(campos: camposMotivoRescisao, criterio: criterioMotivo).each { motivo ->
    saqueFgts = motivo.$classificacaoSaqueFgts != '' ? motivo.$classificacaoSaqueFgts.get('descricao') : ''
    contrato.causaAfastamentoContrato = motivo.descricao
    contrato.codAfastamentoContrato = saqueFgts != '' ? saqueFgts.substring(0, 3) : ''
  }
}

def dadoDependentePessoaFisica(matricula) {
  camposPessoaFisicaDependente = "id, valorDesconto, pensao, percentualPensaoFgts, percentualDesconto"
  pessoaFisica.buscaDependente(campos: camposPessoaFisicaDependente, parametros: ["pessoaFisicaId": matricula.pessoa.id]).each { dependente ->
    if (dependente.pensao) {
      if (dependente.aplicacaoDesconto == 'VALOR_PERCENTUAL') {
        if (dependente.percentualDesconto != null && dependente.percentualDesconto > 0) {
          contrato.pensaoAlimenticiaContrato = dependente.percentualDesconto
        }
        if (dependente.percentualPensaoFgts != null && dependente.percentualPensaoFgts > 0) {
          contrato.pensaoAlimenticiaContrato = dependente.percentualPensaoFgts
        }
      }
    }
  }
}

def initOrResetListAuxiliar() {
  trabalhador = [
    pisPasepTrabalhador        : '',
    nomeTrabalhador            : '',
    enderecoTrabalhador        : '',
    bairroTrabalhador          : '',
    municipioTrabalhador       : '',
    ufTrabalhador              : '',
    cepTrabalhador             : '',
    carteiraTrabalhoTrabalhador: '',
    cpfTrabalhador             : '',
    dataNascimentoTrabalhador  : '',
    nomeMaeTrabalhador         : '',
  ]
  
  contrato = [
    remuneracaoFinsRecisorioContrato: '',
    dataAdmissaoContrato            : '',
    dataAvisoPrevioContrato         : '',
    dataAfastamentoContrato         : '',
    causaAfastamentoContrato        : '',
    codAfastamentoContrato          : '',
    pensaoAlimenticiaContrato       : '',
    categoriaTrabalhadorContrato    : '',
  ]
  
  proventos = [:]
  descontos = [:]
  valorTotal = 0.00
  valorDescontos = 0.00
  valorLiquido = 0.00
}

def totalBrutoTotalLiquido() {
  
  if(proventos){
    valorTotal = proventos.collect{ it.value.valorProventos }.sum()
  }
  
  if(descontos){
    valorDescontos = descontos.collect{ it.value.valorDesconto }.sum()
  }
  
  valorLiquido = valorTotal - valorDescontos
}

def percorrerEventosFolhas(folha) {
  criterioEvento = Criterio.onde('id').igual(folha.id)
  camposEventos = "id, tipo, codigoEvento, descricaoEvento, valorReferencia, valorCalculado, replicado"
  fonteRemuneracoes.buscaEventosDaFolha(campos: camposEventos, criterioEvento: criterioEvento, parametros: ["idFolha": folha.id]).each { eventoFolha ->
    
    if (exibeEventoFerias.toString() == "NAO" && eventoFolha.replicado) {
      return
    }
    
    if (eventoFolha.tipo == 'DESCONTO') {
      
      chave = eventoFolha.codigoEvento
      
      if(!descontos[chave]){
        descontos[chave] = [
          codigoDesconto    : eventoFolha.codigoEvento.toString(),
          eventoDesconto    : eventoFolha.descricaoEvento,
          referenciaDesconto: eventoFolha.valorReferencia,
          valorDesconto     : eventoFolha.valorCalculado
        ]
      }else{
        descontos[chave]['referenciaDesconto'] += eventoFolha.valorReferencia
        descontos[chave]['valorDesconto'] += eventoFolha.valorCalculado
      }
      
    } else if (eventoFolha.tipo == 'VENCIMENTO') {
      
      chave = eventoFolha.codigoEvento
      
      if(!proventos[chave]){
        proventos[chave] = [
          codigoProventos    : eventoFolha.codigoEvento.toString(),
          eventoProventos    : eventoFolha.descricaoEvento,
          referenciaProventos: eventoFolha.valorReferencia,
          valorProventos     : eventoFolha.valorCalculado
        ]
      }else{
        proventos[chave]['referenciaProventos'] += eventoFolha.valorReferencia
        proventos[chave]['valorProventos'] += eventoFolha.valorCalculado
      }
    }
  }
}

def tratarCategoriaSefip(categoria) {
  mapaCategoriaDescricao = [
    '04': 'Empregado sob contrato trabalho por prazo determinado (Lei nº 9.601/98)',
    '07': 'Menor aprendiz (Lei 10.097/2000)',
    '01': 'Empregado',
    '12': 'Empregado',
    '19': 'Empregado',
    '20': 'Empregado',
    '21': 'Empregado',
    '03': 'Trabalhador não vinculado ao RGPS, mas com direito ao FGTS'
  ]
  return mapaCategoriaDescricao[categoria] ? mapaCategoriaDescricao[categoria] : ''
}

def inserirLinhaRelatorio() {
  fonte.inserirLinha(
    //DadosPessoaFisica
    cnpjEmpregador: formatarCnpj(empregador.cnpjEmpregador),
    razaoSocialEmpregador: empregador.razaoSocialEmpregador,
    enderecoEmpregador: empregador.enderecoEmpregador,
    bairroEmpregador: empregador.bairroEmpregador,
    municipioEmpregador: empregador.municipioEmpregador,
    ufEmpregador: empregador.ufEmpregador,
    cepEmpregador: empregador.cepEmpregador,
    cnaeEmpregador: formatarCnaePreponderante(empregador.cnaeEmpregador),
    
    //Trabalhador
    pisPasepTrabalhador: formatarPisPasep(trabalhador.pisPasepTrabalhador),
    nomeTrabalhador: nomeSocial ?: trabalhador.nomeTrabalhador,
    enderecoTrabalhador: trabalhador.enderecoTrabalhador,
    bairroTrabalhador: trabalhador.bairroTrabalhador,
    municipioTrabalhador: trabalhador.municipioTrabalhador,
    ufTrabalhador: trabalhador.ufTrabalhador,
    cepTrabalhador: trabalhador.cepTrabalhador,
    carteiraTrabalhoTrabalhador: trabalhador.carteiraTrabalhoTrabalhador,
    cpfTrabalhador: formatarCpf(trabalhador.cpfTrabalhador),
    dataNascimentoTrabalhador: trabalhador.dataNascimentoTrabalhador,
    nomeMaeTrabalhador: trabalhador.nomeMaeTrabalhador,
    
    //Dados do contrato
    remuneracaoFinsRecisorioContrato: contrato.remuneracaoFinsRecisorioContrato,
    dataAdmissaoContrato: contrato.dataAdmissaoContrato.formatar('dd/MM/yyyy'),
    dataAvisoPrevioContrato: contrato.dataAvisoPrevioContrato,
    dataAfastamentoContrato: contrato.dataAfastamentoContrato,
    causaAfastamentoContrato: contrato.causaAfastamentoContrato,
    codAfastamentoContrato: contrato.codAfastamentoContrato,
    pensaoAlimenticiaContrato: contrato.pensaoAlimenticiaContrato,
    categoriaTrabalhadorContrato: contrato.categoriaTrabalhadorContrato,
    
    proventosRecisorias: proventos.values(),
    descontoRescisorias: descontos.values(),
    totalBruto: valorTotal,
    totalDeducao: valorDescontos,
    valorLiquido: valorLiquido
  )
}



def retornaCriterioMatricula() {
  if (dataInicio != null) {
    if (filtroSelecaoMatricula != "") {
      criterioMatricula = Criterio.onde('id').contidoEm(filtroSelecaoMatricula, [delimitador: ''])
      .e('tipo').igual('FUNCIONARIO')
      .e('rescisao.data').maiorOuIgualQue(dataInicio, [formatacao: 'yyyy-MM-dd'])
      .e('rescisao.data').menorOuIgualQue(dataFinal, [formatacao: 'yyyy-MM-dd'])
    } else {
      criterioMatricula = Criterio.onde('rescisao.data').maiorOuIgualQue(dataInicio, [formatacao: 'yyyy-MM-dd'])
      .e('tipo').igual('FUNCIONARIO')
      .e('rescisao.data').menorOuIgualQue(dataFinal, [formatacao: 'yyyy-MM-dd'])
    }
  }
  return criterioMatricula
}

def tratarDatasComAnoIncorreto(data) {
  if (data.equals("01/01/1800")) {
    return ""
  }
  return data
}

def formatarCpf(nrCpf) {
  nrCpf = nrCpf != "" ? ((nrCpf.substring(0, 3) + "." + nrCpf.substring(3, 6) + "." + nrCpf.substring(6, 9) + "-" + nrCpf.substring(9, 11))) : ""
  return nrCpf
}

def formatarPisPasep(nrPisPasep) {
  nrPisPasep = nrPisPasep != "" ? (nrPisPasep.substring(0, 3) + "." + nrPisPasep.substring(3, 8) + "." + nrPisPasep.substring(8, 10) + "-" + nrPisPasep.substring(10, 11)) : ""
  return nrPisPasep
}

def formatarCnpj(nrCnpj) {
  nrCnpj = nrCnpj != "" ? (nrCnpj.substring(0, 2) + "." + nrCnpj.substring(2, 5) + "." + nrCnpj.substring(5, 8) + "/" + nrCnpj.substring(8, 12) + "-" + nrCnpj.substring(12, 14)) : ""
  return nrCnpj
}

def formatarCnaePreponderante(cnae) {
  cnae = cnae.length() >= 7 ? (cnae.substring(0, 2) + "." + cnae.substring(2, 4) + "-" + cnae.substring(4, 5) + "/" + cnae.substring(5, 7)) : cnae
  return cnae
}

def formatarCep(cep) {
  cep = cep.length() == 8 ? cep.substring(0, 5) + "-" + cep.substring(5, 8) : cep
  return cep
}

def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = pessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

init()

retornar fonte
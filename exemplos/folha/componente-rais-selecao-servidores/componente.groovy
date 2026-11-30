//Desenvolvido por André Brunelli em 28/01/2020

//Importações
def utils		= importar('rais_utils')

//Fontes
def fonteVinculoEmpregaticio = Dados.pessoal.v2.vinculoEmpregaticio
def fonteMatriculas = Dados.pessoal.v2.matriculas
def fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula
def fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
def fonteLotacaoFisica = Dados.pessoal.v2.lotacaoFisica
def fonteMunicipios = Dados.pessoal.v2.municipios

def vinculosRais = fonteVinculoEmpregaticio.busca(campos: "codigoRais, descricaoRais, geraRais, id").findAll{ v -> v.geraRais}
def vinculosRaisId = vinculosRais.collect{ el -> el.id }

def getAno = { data, valorPadrao = 2999 ->
  if ( data == null ) return valorPadrao
  return Datas.ano(data)
}

def buscaPessoa = { idPessoa ->
  def filter = "id = ${idPessoa}"
  camposPessoasFisicas = "id, nome, cpf, dataNascimento, idade, sexo, estadoCivil, grauEscolaridade, situacaoGrauEscolaridade, raca, corOlhos, estatura, peso, tipoSanguineo, doador, naturalidade, estadoNaturalidade, ufNaturalidade, nacionalidade, paisNascimento, naturalizado, numeroRgIdentidade, orgaoEmissorRg, ufRg, dataEmissaoRg, numeroTituloEleitor, zonaTituloEleitor, secaoTituloEleitor, numeroCns, dataEmissaoCns, ric, orgaoEmissorRic, ufRic, dataEmissaoRic, numeroCertificadoReservista, numeroCarteiraTrabalho, serieCarteiraTrabalho, ufCarteiraTrabalho, dataEmissaoCarteiraTrabalho, numeroPisPasep, dataEmissaoPisPasep, numeroIncricaoMunicipal, numeroCnh, ufCnh, categoriaCnh, dataEmissaoCnh, dataPrimeiraHabilitacaoCnh, dataVencimentoCnh, observacoesCnh"
  def pessoaFisica = fontePessoaFisica.busca(valorPadrao: false, primeiro: true, criterio: filter, campos: camposPessoasFisicas)
  return pessoaFisica
}

def buscaMatriculas = { anoBase, selecoesAvancadas = [] ->
  def fields = "dataInicioContrato, id, origem(id), funcionario, rendimentoMensal, isConselheiroTutelar, rescisao(motivoRescisao(id, classificacaoCaged), id, data), pessoa"
  def inicioAnoBase = anoBase + '-01-01'
  def filters = [ 'tipo = "FUNCIONARIO" and situacao not in ("DEMITIDO", "INATIVO")', 'tipo = "FUNCIONARIO" and rescisao.data >= ' + inicioAnoBase ]
  def matriculas = []
  def consultaComFiltro = []
  def params = [ "inicioVigencia": "${anoBase}-12-31T23:59:59" ]
  
  for( filter in filters ){
    camposMatriculas = "rescisao(data, motivoRescisao(id)), rendimentoMensal, funcionario(sindicato(id), cargo(cbo(codigoClassificacao)), cargoComissionado(cbo(codigoClassificacao)), unidadePagamento, quantidadeHorasSemana, tipoAdmissao, primeiroEmprego), origem(id), pessoa(cpf, ctps, serieCtps, dataNascimento, id, nome, pis), dataInicioContrato, id, codigoMatricula(numero, contrato)"
    def matriculasIds = fonteMatriculas.busca(criterio: filter, campos: camposMatriculas).collect{ it.id }
    
    //Pega o último histórico da matrícula no ano base
    for (matriculaId in matriculasIds){
      fonteHistoricoMatricula.buscaHistoricoMatricula(criterio : "origem.id = ${matriculaId} or id = ${matriculaId}", valorPadrao : false, campos: fields,  parametros: params )
      .findAll{ el -> vinculosRaisId.contains(el?.funcionario?.vinculoEmpregaticio?.id) }
      .each{ el -> consultaComFiltro.push( el ) }
    }
  }
  //para testes ( remover essa linha )
  //consultaComFiltro = consultaComFiltro.findAll{ el -> el.pessoa.cpf == '02093681951' }
  
  return consultaComFiltro.sort{ a,b -> a.pessoa.pis <=> b.pessoa.pis ?: a.dataInicioContrato <=> b.dataInicioContrato }
}

def buscaDeficiencia = { pessoaId, retornaIndicativo = false ->
  def pessoaDeficiencias = fontePessoaFisica.buscaDeficiencia(campos: "id, tipo, grau",parametros:["pessoaFisicaId":pessoaId])
  if ( retornaIndicativo ){
    if ( pessoaDeficiencias.size() == 0 ) return 2
    return 1
  }else{
    if ( pessoaDeficiencias.size() == 0 ) return 0
    pessoaDeficiencia = pessoaDeficiencias.find()
    return utils.buscaCodigoDeficienciaRais(pessoaDeficiencia.tipo)
  }
}

def temDeficiencia = { pessoaId ->
  return buscaDeficiencia(pessoaId, true)
}

def getDadosMunicipio = { nome, sigla ->
  try {
    def municipio = fonteMunicipios.busca(primeiro : true, criterio: "nome = '${nome}' and municipio.estado.siglaEstado = '${sigla}'", campos: "codigoIbge, estado(sigla)")
    return [ codigoIbge : municipio?.codigoIbge, estado : municipio?.estado?.sigla ]
  }catch(ignore){
    return [ codigoIbge : null , estado : null ]
  }
}

def lotacaoFisica = { anoBase, matriculaId, enderecoEntidade ->
  def lotacoes = fonteMatriculas.buscaMatriculaLotacaoFisica(valorPadrao : false,campos: "id, dataInicio, dataFim, lotacaoFisica(id)",parametros:["matriculaId":matriculaId])
  if ( lotacoes.size().equals(0)) return '0'
  
  lotacoes = lotacoes.findAll{ l -> l.dataInicio >= Datas.data(anoBase, 12 , 31) && getAno(l.dataFim) > anoBase }
  
  if ( lotacoes.size().equals(0)) return '0'
  
  def lotacaoId = lotacoes.sort{ it.dataInicio }.reverse().take(1).lotacaoFisica.id.getAt(0)
  
  camposLotacaoFisica = "enderecos(logradouro(id, descricao), bairro(municipio(id, nome), id, nome), id, cep, descricao, complemento)"
  def dadosLotacaoFisica = fonteLotacaoFisica.busca(primeiro : true, criterio: "id = ${lotacaoId}", campos: camposLotacaoFisica)
  
  def endereco = dadosLotacaoFisica.enderecos.take(1)
  
  if ( enderecoEntidade?.bairro?.municipio?.id == endereco?.bairro?.municipio?.id ) return '0'
  
  return getDadosMunicipio(endereco?.bairro?.municipio?.nome, endereco?.bairro?.municipio?.estado?.uf)?.codigoIbge
}

exportar(buscaMatriculas : buscaMatriculas, 
         buscaPessoa : buscaPessoa, 
         vinculosRais : vinculosRais, 
         buscaDeficiencia : buscaDeficiencia, 
         temDeficiencia : temDeficiencia,
         lotacaoFisica : lotacaoFisica)
esquema = [
  //Entidade
  cnpjEntidade : Esquema.caracter,
  nomeEntidade : Esquema.caracter,
  //Trabalhador
  pisPasepTrabalhador : Esquema.caracter,
  nomeTrabalhador : Esquema.caracter,
  ctpsCompletaTrabalhador : Esquema.caracter,
  cpfTrabalhador : Esquema.caracter,
  dataNascimentoTrabalhador : Esquema.caracter,
  nomeMaeTrabalhador : Esquema.caracter,
  //Dados do contrato
  valorLiquidoContrato : Esquema.numero,
  dataPagamentoRecisaoContrato : Esquema.caracter,
  causaAfastamentoContrato : Esquema.caracter,
  dataAdmissaoContrato : Esquema.caracter,
  dataAvisoPrevisoContrato : Esquema.caracter,
  dataAfastamentoContrato : Esquema.caracter,
  codigoAfastamentoContrato : Esquema.caracter,
  pensaoAlimenticiaFgtsContrato : Esquema.numero,
  categoriaTrabalhadorContrato : Esquema.caracter
]

//Lista de fonte de dados utilizado para relatório.
fonte = Dados.dinamico.v2.novo(esquema)

pessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteEntidade = Dados.pessoal.v2.entidade;
fonteMotivosRescisao = Dados.folha.v2.motivosRescisao;
fonteRemuneracoes = Dados.folha.v2.remuneracoes;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;



//Variaveis Auxiliares
dadosTrabalhador = [:]
dadosContrato = [:]
dadosEmpregador = [:]

// Parâmetro Seleção Avançada
contador = 0
percorrer(parametros.selecaoAvancadaMatricula.selecionados) {
  contador++
    }
se(contador > 0){
  selecaoId = (""+parametros.selecaoAvancadaMatricula.selecionados).substituir("[","").substituir("]","");
  filtroSelecaoAvancada = "id in ($selecaoId)"
}senao{
  filtroSelecaoAvancada = ''
}


contador = 0
percorrer(parametros.matriculas.selecionados) {
  contador++
    }
se(contador > 0){
  selecaoId = (""+parametros.matriculas.selecionados).substituir("[","").substituir("]","");
  filtroSelecaoMatricula = selecaoId
}senao{
  filtroSelecaoMatricula = ''
}


dataInicio = parametros.dataInicial .valor
dataFinal = parametros.dataFinal.valor

processamento = parametros.processamento.selecionado


//Fim parâmetro

//Início


def init() {
  
  fonteEntidade.buscaEntidade(campos: "cnpj, nome,endereco(numero, logradouro(cep,tipoLogradouro(descricao), descricao, municipio(nome, estado(sigla))), complemento, bairro(nome))").each { entidade ->
    dadosEmpregador.cnpj = formatarCnpj(entidade.cnpj)
    dadosEmpregador.nome = entidade.nome
  }
  
  criterioMatricula = retornaCriterioMatricula()
  
  fonteMatriculas.busca(criterio: criterioMatricula, parametros:[selecaoAvancada: filtroSelecaoAvancada], campos: "rescisao.motivoRescisao.id, id, rendimentoMensal, rescisao(data), dataInicioContrato, pessoa(nome, id, pis, filiacao(nome, tipoFiliacao), ctps, serieCtps, ufEmissaoCtps, cpf, dataNascimento), funcionario(vinculoEmpregaticio(sefip)), conselheiroTutelar(vinculoEmpregaticio(sefip))").each { matricula ->
    resetListas() 
    
    ctpsTrabalhador = ((matricula.pessoa.ctps != '' ?matricula.pessoa.ctps + ', ' : '')
                       + (matricula.pessoa.serieCtps != '' ? matricula.pessoa.serieCtps+ ', ' : '')
                       + matricula.pessoa.ufEmissaoCtps)
    
    nomeMae = retornaMae(matricula)
    
    dadosTrabalhador.pis = matricula.pessoa.pis
    nomeSocial = getNomeSocial(matricula.pessoa.id)
    dadosTrabalhador.nome = matricula.pessoa.nome
    dadosTrabalhador.ctps = ctpsTrabalhador
    dadosTrabalhador.cpf = formatarCpf(matricula.pessoa.cpf)
    dadosTrabalhador.dataNascimento = tratarDatasComAnoIncorreto(matricula.pessoa.dataNascimento.formatar('dd/MM/yyyy'))
    dadosTrabalhador.mae = nomeMae
    
    categoriaTrabalhadorContrato = ""
    if (matricula.funcionario.vinculoEmpregaticio?.sefip?.size() > 0) { //$sefip
      imprimir matricula.funcionario.vinculoEmpregaticio?.sefip
      categoriaTrabalhadorContrato = matricula.funcionario.vinculoEmpregaticio?.sefip//?.get('descricao')
    } else if(matricula.conselheiroTutelar.vinculoEmpregaticio?.sefip?.size() > 0) {
      categoriaTrabalhadorContrato = matricula.conselheiroTutelar.vinculoEmpregaticio?.sefip//?.get('descricao')
    }
    
    /*if(matricula.funcionario.vinculoEmpregaticio.$sefip != ''){
      categoriaTrabalhadorContrato = matricula.funcionario.vinculoEmpregaticio.$sefip.get('descricao')
    }else {
      categoriaTrabalhadorContrato = matricula.conselheiroTutelar.vinculoEmpregaticio.$sefip.get('descricao')
    }*/
    
    dadosContrato.dataAdmissaoContrato = tratarDatasComAnoIncorreto(matricula.dataInicioContrato.formatar('dd/MM/yyyy'))
    dadosContrato.dataAfastamentoContrato = tratarDatasComAnoIncorreto(matricula.rescisao.data.formatar('dd/MM/yyyy'))
    dadosContrato.remuneracaoMesAnteriorContrato = matricula.rendimentoMensal
    dadosContrato.categoriaTrabalhadorContrato = categoriaTrabalhadorContrato ? tratarCategoriaSefip(categoriaTrabalhadorContrato) : categoriaTrabalhadorContrato
    
    /*Busca: dataAvisoPrevisoContratoContrato */
    dadoRemuneracoes(matricula)
    /*Busca: classificacaoHomolognet, codigoAfastamentoContrato, causaAfastamentoContrato */
    dadoMotivoRecisao(matricula)
    /*Busca: pensaoAlimenticiaFgtsContrato */
    dadoDependentePessoaFisica(matricula)
    
    fonte.inserirLinha(
      cnpjEntidade : dadosEmpregador.cnpj,
      nomeEntidade : dadosEmpregador.nome,
      pisPasepTrabalhador : formatarPisPasep(dadosTrabalhador.pis),
      nomeTrabalhador : nomeSocial ?: dadosTrabalhador.nome,
      ctpsCompletaTrabalhador : dadosTrabalhador.ctps,
      cpfTrabalhador : dadosTrabalhador.cpf,
      dataNascimentoTrabalhador : dadosTrabalhador.dataNascimento,
      nomeMaeTrabalhador : dadosTrabalhador.mae,
      //Dados do contrato
      valorLiquidoContrato : dadosContrato.valorLiquidoContrato,
      dataPagamentoRecisaoContrato : dadosContrato.dataPagamentoRecisaoContrato,
      causaAfastamentoContrato : dadosContrato.causaAfastamentoContrato,
      dataAdmissaoContrato : dadosContrato.dataAdmissaoContrato,
      dataAvisoPrevisoContrato : dadosContrato.dataAvisoPrevisoContrato,
      dataAfastamentoContrato : dadosContrato.dataAfastamentoContrato,
      codigoAfastamentoContrato : dadosContrato.codigoAfastamentoContrato,
      pensaoAlimenticiaFgtsContrato : dadosContrato.pensaoAlimenticiaFgtsContrato,
      categoriaTrabalhadorContrato : dadosContrato.categoriaTrabalhadorContrato
    )
    resetListas()
  }
}

def resetListas(){
  dadosTrabalhador = [
    pis : '',
    nome : '',
    ctps : '',
    cpf : '',
    dataNascimento : '',
    mae : ''
  ]
  
  dadosContrato = [
    valorLiquidoContrato : 00.00,
    dataPagamentoRecisaoContrato : '',
    causaAfastamentoContrato : '',
    dataAdmissaoContrato : '',
    dataAvisoPrevisoContrato : '',
    dataAfastamentoContrato : '',
    codigoAfastamentoContrato : '',
    pensaoAlimenticiaFgtsContrato : 00.00,
    categoriaTrabalhadorContrato : ''
  ]
  
  
}


def retornaCriterioMatricula(){
  if(dataInicio != null){
    if (filtroSelecaoMatricula != ""){
      criterioMatricula = Criterio.onde('id').contidoEm(filtroSelecaoMatricula,[delimitador:''])
      .e('rescisao.data').maiorOuIgualQue(dataInicio, [formatacao: 'yyyy-MM-dd'])
      .e('rescisao.data').menorOuIgualQue(dataFinal, [formatacao: 'yyyy-MM-dd'])
    }else {
      criterioMatricula = Criterio.onde('rescisao.data').maiorOuIgualQue(dataInicio, [formatacao: 'yyyy-MM-dd'])
      .e('rescisao.data').menorOuIgualQue(dataFinal, [formatacao: 'yyyy-MM-dd'])
    }
  }
  return criterioMatricula;
}

def dadoRemuneracoes(matricula){
  
  criterioFolha = Criterio.onde('matricula.id').igual(matricula.id)
  .e('tipoProcessamento').igual('RESCISAO')
  .e('subTipoProcessamento').igual(processamento.toString())
  
  contador = 0
  fonteRemuneracoes.busca(criterio: criterioFolha, campos: "dataPagamento, valorLiquido, tipoProcessamento, parametrosCalculoRescisao(dataAvisoPrevio, dataDesligamento)").each { dadosRemuneracoes ->
    
    if(dadosRemuneracoes.valorLiquido > 0){
      dadosContrato.valorLiquidoContrato = dadosRemuneracoes.valorLiquido
    }else {
      dadosContrato.valorLiquidoContrato = 0.00
    }
    
    dadosContrato.dataPagamentoRecisaoContrato = tratarDatasComAnoIncorreto(dadosRemuneracoes.dataPagamento.formatar('dd/MM/yyyy'))
    dadosContrato.dataAvisoPrevisoContrato = tratarDatasComAnoIncorreto(dadosRemuneracoes.parametrosCalculoRescisao.dataAvisoPrevio.formatar('dd/MM/yyyy'))
    
  }
}

def dadoMotivoRecisao(matricula){
  criterioMotivo = Criterio.onde('id').igual(matricula.rescisao.motivoRescisao.id)
  fonteMotivosRescisao.busca(criterio: criterioMotivo, campos: "classificacaoHomolognet").each {motivo ->
    homolognet = motivo.$classificacaoHomolognet != '' ? motivo.$classificacaoHomolognet.get('descricao') : ''
    dadosContrato.codigoAfastamentoContrato = homolognet != '' ? homolognet.substring(0,3) : ''
    dadosContrato.causaAfastamentoContrato = homolognet != '' ? homolognet.substring(6,homolognet.length()) : ''
  }
}

def dadoDependentePessoaFisica(matricula){
  
  
  
  pessoaFisica.buscaDependente(campos: "valorDesconto,pensao, percentualPensaoFgts,percentualDesconto",parametros:["pessoaFisicaId":matricula.pessoa.id]).each {dependente ->
    if(dependente.pensao){
      if(dependente.aplicacaoDesconto == 'VALOR_PERCENTUAL'){
        dadosContrato.pensaoAlimenticiaFgtsContrato = dependente.percentualPensaoFgts > 0 ? dependente.percentualPensaoFgts : 00.00
      }
    }
  }
}

def retornaMae(matricula){
  filiacaoMae = ""
  idPessoaFisicaFiliacao = matricula.pessoa.id
  percorrer(pessoaFisica.buscaFiliacao( campos: "id,nome, tipoFiliacao", parametros:[pessoaFisicaId:idPessoaFisicaFiliacao])){ filiacao ->
    if(filiacao.tipoFiliacao.toString() == "MAE"){
      filiacaoMae = filiacao.nome;
    }
  }
  return filiacaoMae;
}



def tratarCategoriaSefip(catgoria){
  switch (catgoria){
    case 'CONTRATO_PRAZO_DETERMINADO': return 'Empregado sob contrato trabalho por prazo determinado (Lei nº 9.601/98)'; //04
    case 'MENOR_APRENDIZ': return 'Menor aprendiz (Lei 10.097/2000)'; //'07
    case 'EMPREGADO': return 'Empregado'; //01
    case 'AGENTE_PUBLICO': return 'Empregado'; //12
    case 'AGENTE_POLITICO': return 'Empregado'; //19
    case 'SERVIDOR_PUBLICO_COMISSAO': return 'Empregado'; //20
    case 'SERVIDOR_PUBLICO_EFETIVO': return 'Empregado'; //21
    case 'TRABALHADOR_NAO_VINCULADO_RGPS_COM_FGTS': return 'Trabalhador não vinculado ao RGPS, mas com direito ao FGTS'; //03
    default  : return '';
  }
}



//Funções de formatação de campos.


def tratarDatasComAnoIncorreto(data){
  if (data.equals("01/01/1800")) {
    return ""
  }
  return data
}

def formatarCpf(nrCpf){
  
  nrCpf = nrCpf != "" ?((nrCpf.substring(0, 3) + "." + nrCpf.substring(3, 6) + "." + nrCpf.substring(6, 9) + "-" + nrCpf.substring(9, 11)) ) : ""
  
  return nrCpf
}

def formatarPisPasep(nrPisPasep){
  
  nrPisPasep = nrPisPasep != "" ? (nrPisPasep.substring(0, 3) + "." + nrPisPasep.substring(3, 8) + "." + nrPisPasep.substring(8, 10) +"-" + nrPisPasep.substring(10,11)) : ""
  
  return nrPisPasep
}

def formatarCnpj(nrCnpj){
  
  nrCnpj = nrCnpj != "" ? (nrCnpj.substring(0, 2) + "." + nrCnpj.substring(2, 5) + "." + nrCnpj.substring(5, 8) + "/" + nrCnpj.substring(8, 12) + "-" + nrCnpj.substring(12, 14)) : ""
  
  return nrCnpj
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}


init()
retornar fonte
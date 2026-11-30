UtilParam = importar('utilitario_parametro')

esquema = [
  entidade_nome       	   : Esquema.caracter,
  entidade_cnpj       	   : Esquema.caracter,
  entidade_municipio       : Esquema.caracter,
  emissao_ano		  	   : Esquema.caracter,
  emissao_numero	  	   : Esquema.caracter,
  emissao_data			   : Esquema.caracter,
  emissao_responsavelNome  : Esquema.caracter,
  emissao_responsavelMat   : Esquema.caracter,
  emissao_responsavelCargo : Esquema.caracter,
  emissao_dirigenteNome    : Esquema.caracter,
  emissao_dirigenteMat     : Esquema.caracter,
  emissao_dirigenteCargo   : Esquema.caracter,
  
  servidor_nome		  	  : Esquema.caracter,
  servidor_matricula  	  : Esquema.caracter,
  servidor_rg  		  	  : Esquema.caracter,
  servidor_cpf		      : Esquema.caracter,
  servidor_pispasep	  	  : Esquema.caracter,
  servidor_pai		  	  : Esquema.caracter,
  servidor_mae		  	  : Esquema.caracter,
  servidor_dataNascimento : Esquema.caracter,
  
  servidor_dataAdmissao     	: Esquema.caracter,
  servidor_portariaNomeacao 	: Esquema.caracter,
  data_publicacaoNomeacao   	: Esquema.caracter,
  servidor_dataDesligamento    	: Esquema.caracter,
  servidor_portariaDesligamento : Esquema.caracter,
  data_publicacaoDesligamento  	: Esquema.caracter,
  
  listaOcorrencia      : Esquema.objeto([
    inicioAfastamento  : Esquema.caracter,
    finalAfastamento   : Esquema.caracter,
    descAfastamento	   : Esquema.caracter
  ]),
  
  periodo_tempoContribucao  : Esquema.objeto([
    dataInicio			: Esquema.caracter,
    dataFim				: Esquema.caracter,
    cargoFuncao			: Esquema.caracter,
    categoriaFuncional  : Esquema.caracter,
  ]),
  
  periodo_licencas		: Esquema.caracter,
  periodo_documentos	: Esquema.caracter,
  periodo_observacoes	: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteTipoAfastamento = Dados.pessoal.v2.tipoAfastamento;
fonteEntidade = Dados.pessoal.v2.entidade;

pMatricula = parametros.pMatricula.selecionados.valor ?: ""
pData = parametros.pData.valor.format("dd/MM/yyyy")
pResponsavel = parametros.pResponsavel.selecionado.valor
//pCodigoSequencial = parametros.pCodigoSequencial.valor
pDirigente = parametros.pDirigente.selecionado?.valor ?: ""


if(pResponsavel){
  dadosMatriculas = fonteMatriculas.busca(criterio: "id = $pResponsavel", campos: "id, atoContrato(id), codigoMatricula(contrato, numero), funcionario(cargo(descricao), cargoComissionado(descricao)), pessoa(id, nome, cpf, pis, dataNascimento)").each{ itemMatriculas ->
    
    emissao_responsavelNome = itemMatriculas.pessoa.nome
    emissao_responsavelMat = itemMatriculas.codigoMatricula.numero + (itemMatriculas.codigoMatricula.contrato != 0 ? '-' + itemMatriculas.codigoMatricula.contrato : "")
    emissao_responsavelCargo = itemMatriculas.funcionario.cargoComissionado.descricao ?: itemMatriculas.funcionario.cargo.descricao
  }
}
else{
  emissao_responsavelNome = ""
  emissao_responsavelMat = ""
  emissao_responsavelCargo = ""
}

if(pDirigente){
  dadosMatriculas = fonteMatriculas.busca(criterio: "id = $pDirigente", campos: "id, atoContrato(id), codigoMatricula(contrato, numero), funcionario(cargo(descricao), cargoComissionado(descricao)), pessoa(id, nome, cpf, pis, dataNascimento)").each{ itemMatriculas ->
    
    emissao_dirigenteNome = itemMatriculas.pessoa.nome
    emissao_dirigenteMat = itemMatriculas.codigoMatricula.numero + (itemMatriculas.codigoMatricula.contrato != 0 ? '-' + itemMatriculas.codigoMatricula.contrato : "")
    emissao_dirigenteCargo = itemMatriculas.funcionario.cargoComissionado.descricao ?: itemMatriculas.funcionario.cargo.descricao
  }
}
else{
  emissao_dirigenteNome = ""
  emissao_dirigenteMat = ""
  emissao_dirigenteCargo = ""
}
/*
if (pResponsavel == null && pDirigente == null) {
emissao_responsavelNome = "";
emissao_responsavelMat = "";
emissao_responsavelCargo = "";

emissao_dirigenteNome = "";
emissao_dirigenteMat = "";
emissao_dirigenteCargo = "";
}*/
fonteEntidade.buscaEntidade(criterio: "id = $contextoExecucao.idEntidade",campos: "cnpj, nome, endereco(logradouro(municipio(estado(sigla), nome)))").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_nome = itemEntidades?.nome ?: "";
  entidade_municipio = itemEntidades?.endereco.logradouro.municipio.nome + "/" + itemEntidades?.endereco.logradouro.municipio.estado.sigla ?: ""
}

mapContribuicao = [:]
idsAfastamentos = []


dadosTipoAfastamento = fonteTipoAfastamento.busca(campos: "camposAdicionais(betha_certidaoContribuicao(suspensaoContrato)), id, descricao")

dadosTipoAfastamento.each { itemAfastamento ->
  if (itemAfastamento?.camposAdicionais?.betha_certidaoContribuicao?.suspensaoContrato?.valor == 'sim') {
    idsAfastamentos << itemAfastamento.id
  }
}

listaOcorrencia = []

dadosMatriculas = fonteMatriculas.busca(criterio: "id in (${pMatricula.join(', ')})", campos: "id, atoContrato(id), pessoa(id, nome, cpf, dataNascimento, pis, filiacao(id, nome, tipoFiliacao)), codigoMatricula(contrato, numero), dataInicioContrato, funcionario(dataNomeacao, leiContrato(id, numeroOficial)), rescisao(id, data), rescisao(id, data)").each{ itemMatriculas ->
  
  //PEGAR OS AFASTAMENTOS
  fonteAfastamentos = Dados.pessoal.v2.afastamentos;
  filtroAfastamentos = "matricula.id in (${pMatricula.join(', ')}) and tipoAfastamento.classificacao in ('AUXILIO_DOENCA_EMPREGADOR', 'ACIDENTE_DE_TRABALHO_PREVIDENCIA')"
  dadosAfastamentos = fonteAfastamentos.busca(criterio: filtroAfastamentos,campos: "inicioAfastamento, fimAfastamento, tipoAfastamento(descricao)",ordenacao: "inicioAfastamento asc")
  
  percorrer (dadosAfastamentos) { itemAfastamentos ->
    
    inicioAfastamento = itemAfastamentos.inicioAfastamento.formatar("dd/MM/yyyy")
    finalAfastamento = itemAfastamentos.fimAfastamento + 1.dia
    finalAfastamento = finalAfastamento.formatar("dd/MM/yyyy")
    descAfastamento = itemAfastamentos.tipoAfastamento.descricao
    
    listaOcorrencia << [
      inicioAfastamento: inicioAfastamento,
      finalAfastamento: finalAfastamento,
      descAfastamento: descAfastamento
    ]
  }

  def chave = itemMatriculas.id
  
  //imprimir itemMatriculas
  nomeSocial = getNomeSocial(itemMatriculas.pessoa.id)
  dataDesligamento = getAtoRescisao(itemMatriculas.id).dataPagamento
  atoRescisao = getAtoRescisao(itemMatriculas.id).idAto
  atoNomeacao = getAtos(itemMatriculas.atoContrato.id)
  atoDesligamento = !getAtoRescisao(itemMatriculas.id).isEmpty() ? getAtos(atoRescisao) : ''
  
  mapContribuicao[chave] = [
    emissao_ano: Datas.hoje().ano,
    //emissao_numero: pCodigoSequencial,
    emissao_data: pData,
    emissao_responsavelNome: emissao_responsavelNome,
    emissao_responsavelMat: emissao_responsavelMat,
    emissao_responsavelCargo: emissao_responsavelCargo,
    entidade_nome: entidade_nome,
    entidade_cnpj: formataCnpj(entidade_cnpj),
    entidade_municipio: entidade_municipio,
    emissao_dirigenteNome: emissao_dirigenteNome,
    emissao_dirigenteMat: emissao_dirigenteMat,
    emissao_dirigenteCargo: emissao_dirigenteCargo,
    
    servidor_nome: nomeSocial ?: itemMatriculas.pessoa.nome,
    //servidor_idMatricula: itemMatriculas.id,
    servidor_matricula: itemMatriculas.codigoMatricula.numero + (itemMatriculas.codigoMatricula.contrato != 0 ? '-' + itemMatriculas.codigoMatricula.contrato : ""),
    servidor_matricula_tempo_servico: itemMatriculas.codigoMatricula.numero + '-' + itemMatriculas.codigoMatricula.contrato,
    servidor_rg: getRG(itemMatriculas.pessoa.id),
    servidor_cpf: formataCpf(itemMatriculas.pessoa.cpf),
    servidor_pispasep: itemMatriculas.pessoa.pis,
    servidor_pai: getFiliacao(itemMatriculas.pessoa.id, "PAI"),
    servidor_mae: getFiliacao(itemMatriculas.pessoa.id, "MAE"),
    servidor_dataNascimento: itemMatriculas.pessoa.dataNascimento.format("dd/MM/yyyy"),
    
    servidor_dataAdmissao: itemMatriculas.dataInicioContrato.format("dd/MM/yyyy"),
    servidor_portariaNomeacao: !atoNomeacao.isEmpty() ? atoNomeacao.numeroOficial : '',
    data_publicacaoNomeacao: !atoNomeacao.isEmpty() ? atoNomeacao.dataPublicacao : '',
    servidor_dataDesligamento: itemMatriculas.rescisao.id ? itemMatriculas.rescisao.data.format("dd/MM/yyyy") : !atoDesligamento.isEmpty() ? dataDesligamento : '',
    servidor_portariaDesligamento: !atoDesligamento.isEmpty() ? atoDesligamento.numeroOficial : '', 
    data_publicacaoDesligamento: !atoDesligamento.isEmpty() ? atoDesligamento.dataPublicacao : '',
    
    //periodo_tempoContribucao: getTempoContribuicao(itemMatriculas.pessoa.id, itemMatriculas.id),//[],
    periodo_tempoContribucao: getTempoContribuicao2(itemMatriculas.pessoa.id, itemMatriculas.id),
    periodo_licencas: getAfastamento(itemMatriculas.id),
    listaOcorrencia: listaOcorrencia
  ]
}

//mapContribuicao.keySet().collate(100).each{ idPessoa ->
/*def getTempoContribuicao(idPessoa, idMatricula){
  
  dados = []
  fonteTempoServico = Dados.rh.v1.tempoServico;
  dadosTempoServico = fonteTempoServico.busca(parametros:["idFuncionarios":idMatricula,"idPessoaFisica":idPessoa], campos: "pessoaFisica(id), cargoOcupados(numeroMatricula, dataInicio, dataFinal, cargo)").each{ itemTempoServico -> 
    
    chave = itemTempoServico.pessoaFisica.id
    itemTempoServico.cargoOcupados.each{ cargos ->
      
      //imprimir cargos
      
      //if(cargos.numeroMatricula.equals(mapContribuicao[chave].servidor_matricula_tempo_servico)){
      //mapContribuicao[chave]['periodo_tempoContribucao'] << [
      dados << [
        dataInicio: cargos.dataInicio.format("dd/MM/yyyy"),
        dataFim: cargos.dataFinal.ano != 1800 ? cargos.dataFinal.format("dd/MM/yyyy") : !atoDesligamento.isEmpty() ? dataDesligamento : "ATÉ A PRESENTE DATA",
        cargoFuncao: cargos.cargo,
        categoriaFuncional: getCategoriaFuncional(cargos.cargo),
      ]
      //}
    }
  }
  
  return dados
}*/

def getTempoContribuicao2(idPessoa, idMatricula){
dados = []
  fonteMatriculas = Dados.pessoal.v2.matriculas;
  filtroMatriculas = "id = $idMatricula"
  dadosMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas,campos: "funcionario(cargo(tipo(classificacao), descricao), vinculoEmpregaticio(sefip)), dataInicioContrato")
  
  percorrer(dadosMatriculas) { matricula ->
    cargoFuncao = matricula.funcionario.cargo.descricao
    dataInicio = matricula.dataInicioContrato.formatar("dd/MM/yyyy")
    categoriaFuncional = matricula.funcionario.vinculoEmpregaticio.sefip
    
    //valor = itemTipoCargo.camposAdicionais.betha_certidaoContribuicao.categoriaFuncional.valor ?: itemTipoCargo.camposAdicionais.padrao.categoria_funcional.valor
    switch(categoriaFuncional){
      case 'SERVIDOR_PUBLICO_EFETIVO': categoria = 'Efetivo/Estável';break; 
      case 'SERVIDOR_PUBLICO_COMISSAO': categoria = 'Comissionado/Mandato';break;
      case 'EMPREGADO': categoria = 'Contratado';break;
      case 'CONTRATO_PRAZO_DETERMINADO': categoria = 'Contratado';break;
      default: categoria = 'Efetivo/Estável';
    }
    
    fonteAfastamentos = Dados.pessoal.v2.afastamentos;
    filtroAfastamentos = "matricula.id = $idMatricula and tipoAfastamento.classificacao = 'DEMITIDO'"
    dadosAfastamentos = fonteAfastamentos.busca(criterio: filtroAfastamentos,campos: "inicioAfastamento", primeiro:true)
    
    dataFim = dadosAfastamentos.inicioAfastamento != Datas.data(1800,1,1) ? dadosAfastamentos.inicioAfastamento.formatar("dd/MM/yyyy") : "ATÉ A PRESENTE DATA"
    
    dados << [
      dataInicio: dataInicio,
      dataFim: dataFim,
      cargoFuncao: cargoFuncao,
      categoriaFuncional: categoria
    ]
  }
  return dados
}

def getAfastamento(idMatricula){
  
  fonteAfastamentos = Dados.pessoal.v2.afastamentos;
  afastamentos = ''
  
  dadosAfastamentos = fonteAfastamentos.busca(criterio: "matricula.id = $idMatricula", campos: "inicioAfastamento, fimAfastamento, tipoAfastamento(id, descricao)").each{ itemAfastamentos ->
    
    if(itemAfastamentos.tipoAfastamento.id in (idsAfastamentos)){
      if(afastamentos == ''){
        afastamentos = itemAfastamentos.inicioAfastamento.format("dd/MM/yyyy") + " a " + getDataFimAfastamento(itemAfastamentos.fimAfastamento) + " (" + itemAfastamentos.tipoAfastamento.descricao + ")"
      }else{
        afastamentos += "; de " + itemAfastamentos.inicioAfastamento.format("dd/MM/yyyy") + " a " + getDataFimAfastamento(itemAfastamentos.fimAfastamento) +  " (" + itemAfastamentos.tipoAfastamento.descricao + ")"
      }  
    }
  }
  
  return afastamentos
}

def getDataFimAfastamento(dataFim){
  dataFimFormatada = dataFim.format("dd/MM/yyyy")
  
  if (dataFimFormatada == "01/01/1800") {
    return Datas.hoje().format("dd/MM/yyyy")
  }
  return dataFimFormatada
}


//FUNÇÕES
def formataCpf(value) {
  try {
    return value.replaceAll(/(\d{3}).*(\d{3}).*(\d{3}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4 -> "$grupo1.$grupo2.$grupo3-$grupo4" }
  } catch(ignore) {
    return value
  }
}

def formataCnpj(value) {
  try {
    return value.replaceAll(/(\d{2}).*(\d{3}).*(\d{3}).*(\d{4}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4, grupo5 -> "$grupo1.$grupo2.$grupo3/$grupo4-$grupo5" }
  } catch(ignore) {
    return value
  }
}

/*def getCategoriaFuncional(cargo){
  categoria = ''
  
  fonteCargo = Dados.pessoal.v2.cargo;
  fonteTipoCargo = Dados.pessoal.v2.tipoCargo;
  
  idTipoCargo = fonteCargo.busca(ordenacao: "inicioVigencia asc", criterio: "descricao = '$cargo'", campos: "tipo(id)", parametros: [limit:1]).collect{it.tipo.id}[0]
  
  dadosTipoCargo = fonteTipoCargo.busca(criterio: "id = $idTipoCargo", campos: "id, descricao, classificacao, camposAdicionais(padrao(categoria_funcional), betha_certidaoContribuicao(categoriaFuncional))").each{ itemTipoCargo ->
    
    valor = itemTipoCargo.camposAdicionais.betha_certidaoContribuicao.categoriaFuncional.valor ?: itemTipoCargo.camposAdicionais.padrao.categoria_funcional.valor
    switch(valor){
      case 'efetivo': categoria = 'Efetivo/Estável';break; 
      case 'estavel': categoria = 'Estável/Estável';break;
      case 'comissionado': categoria = 'Comissionado/Mandato';break;
      case 'eletivo': categoria = 'Comissionado/Mandato';break;
      case 'contratado': categoria = 'Contratado';break;
      case '1': categoria = 'Efetivo/Estável';break;
      case '2': categoria = 'Efetivo/Estável';break;
      case '3': categoria = 'Comissionado/Mandato';break;
      case '4': categoria = 'Comissionado/Mandato';break;
      case '5': categoria = 'Contratado';break;
    }
  }
  return categoria
}*/


def getAtos(idAto){
  dadosAt = []
  fonteAtos = Dados.pessoal.v2.atos;
  dadosAtos = fonteAtos.buscaAtos(criterio: "id = $idAto", campos: "numeroOficial, dataPublicacao").each{ itemAtos ->
    dadosAt = [
      numeroOficial: itemAtos.numeroOficial,
      dataPublicacao: itemAtos.dataPublicacao.ano != 1800 ? itemAtos.dataPublicacao?.format("dd/MM/yyyy") : "",
    ]
  }
  return dadosAt
}

def getAtoRescisao(idMatricula){
  dadosResc = []
  fonteCadastroRescisao = Dados.'folha-minhafolha'.v2.cadastroRescisao;
  dadosRescisao = fonteCadastroRescisao.busca(criterio: "matricula.id = $idMatricula", campos: "atoId, dataPagamento").each{ itemRescisao ->
    imprimir itemRescisao
    dadosResc = [
      idAto: itemRescisao.atoId,
      dataPagamento: itemRescisao.dataPagamento.format("dd/MM/yyyy")
    ]
  }
  
  return dadosResc
}

def getFiliacao(idPessoa, tipo) {
  filiacoes = fontePessoaFisica.buscaFiliacao(campos: "tipoFiliacao, nome", parametros:["pessoaFisicaId": idPessoa]).findAll()
  filiacao = ''
  if (filiacoes.size() > 0) {
    filiacao = filiacoes.find{ it.tipoFiliacao.equals(tipo) }?.nome
  }
  return filiacao
}

def getRG(idPessoa){
  rg = ''
  dadosPessoaFisica = fontePessoaFisica.busca(criterio: "id = $idPessoa",campos: "numeroRgIdentidade, orgaoEmissorRg, ufRg").each{ itemPessoaFisica ->
    rg = itemPessoaFisica.numeroRgIdentidade + (itemPessoaFisica.orgaoEmissorRg != "" ? '/' + itemPessoaFisica.orgaoEmissorRg + itemPessoaFisica.ufRg : "")
  }
  return rg
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

mapContribuicao.each{ chave, valor ->
  //imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte
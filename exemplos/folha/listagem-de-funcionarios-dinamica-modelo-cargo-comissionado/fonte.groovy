//Componentes utilizados
dadosHist = importar('dados_historico_matricula')
UtilParam = importar('utilitario_parametro')

esquema = [
  codigoMatricula: Esquema.caracter,
  pessoaNome: Esquema.caracter,
  quebraDescricao: Esquema.caracter,
  assinanteNome: Esquema.caracter,
  assinanteCargo: Esquema.caracter,
  listaCampos: Esquema.objeto([
    descricaoCampo: Esquema.caracter,
    valorCampo: Esquema.caracter,
  ])
];

fonte = Dados.dinamico.v2.novo(esquema);
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteMatriculas = Dados.pessoal.v2.matriculas;

/*Parâmetros*/
competenciaParam = parametros.competencia.valor
competenciaInicio = UtilParam.retornaInicioFimMes(competenciaParam).inicio
competenciaFim = UtilParam.retornaInicioFimMes(competenciaParam).fim

competenciaParamInicio = competenciaInicio.format("yyyy-MM-dd")
competenciaParamFim = competenciaFim.format("yyyy-MM-dd")
competenciaFim = competenciaFim.formatar("yyyy-MM-dd'T'HH:mm:ss")


situacao = parametros.situacao.selecionados
matriculaSelecao = parametros.matriculaSelecao.selecionados
organogramaSelecao = parametros.organograma.selecionados
grupoFuncional = parametros.grupoFuncional.selecionados
cargosSelecao = parametros.cargo.selecionados.collect{it.toString()}
selecaoAvancada = parametros.selecaoAvancada.selecionados
selecaoCampos = parametros.campos.valor?.split(',')
quebra = parametros.quebra?.selecionado?.toString()
ordem = parametros.ordem?.selecionado?.toString()
pOrdemQuebra = parametros.pOrdemQuebra?.selecionado?.toString()
pAssinatura = parametros.pAssinatura.selecionado

/*Critérios*/
filtroMatriculas = "dataInicioContrato <= $competenciaParamFim"

if (matriculaSelecao) {
  filtroMatriculas += " and id in (${matriculaSelecao.join(', ')})";
} else {
  filtroMatriculas += " and (rescisao.data >= $competenciaParamInicio or rescisao.data is null)"
}

imprimir "selecaoAvancada: " + selecaoAvancada

if (selecaoAvancada) {
  filtroSelecaoAvancada = "id in (${selecaoAvancada.join(',')})"
} else {
  filtroSelecaoAvancada = ''
}

imprimir "filtroSelecaoAvancada: " + filtroSelecaoAvancada

mapCampos = [:]



assinante = []
if(pAssinatura){
  assinante = fonteMatriculas.busca(criterio: "id = $pAssinatura",campos: "pessoa(nome), funcionario(cargo(descricao))").collectEntries{[nome: it.pessoa.nome, cargo: it.funcionario.cargo.descricao]}
}

/*Listagem matriculas*/
listaMat = []
dadosRelatorio = []

dadosPessoaFisica = fontePessoaFisica.busca(campos: "id, cpf, nomeSocial, numeroRgIdentidade, numeroPisPasep, estadoCivil, numeroCnh, grauEscolaridade, situacaoGrauEscolaridade")// inserir o campo que busca

/*Faz a busca em todas as matrículas da competência*/

camposMatricula = "eSocial, pessoa(sexo, id, nome), id, codigoMatricula(numero, contrato, digitoVerificador), situacao, funcionario.cargoComissionado.id, funcionario.cargo.tipo.classificacao, funcionario.cargoComissionado.tipo.classificacao"
//imprimir "filtroMatriculas ${filtroMatriculas}"
dadosMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas.toString().replace("\"", ""),campos: camposMatricula, parametros: [selecaoAvancada: filtroSelecaoAvancada])
dadosMatriculas = dadosMatriculas.findAll{s -> s.funcionario.cargo.tipo.classificacao in ['COMISSIONADO', 'FUNCAO_PUBLICA', 'EMPREGO_PUBLICO'] ||
  											   s.funcionario.cargoComissionado.tipo.classificacao in ['COMISSIONADO', 'FUNCAO_PUBLICA', 'EMPREGO_PUBLICO']}

// Armazena ids da fonte de matrículas
dadosMatriculas.findAll { item->
  
  //imprimir item
  
  listaMat << [
    pessoaId    : item.pessoa.id,
    matriculaId : item.id,
    codigoMatricula : item.codigoMatricula.numero + "/" + item.codigoMatricula.contrato,
    codigoMatriculaSort : item.codigoMatricula.numero,
    nomeSocial  : getNomeSocial(item.pessoa.id),
    pessoaNome  : nomeSocial ?: item.pessoa.nome,
    situacao    : item.situacao,
    sexo        : item.pessoa.sexo,
    eSocial     : item.eSocial
  ]
}

dadosEnvio = []
mapDados = [:]

for(itemlistaMat in listaMat) { 
  
  //Parâmetro de matricula
  matriculaId = itemlistaMat.matriculaId
  pessoaIdBusca = itemlistaMat.pessoaId
  
  //Chamada do componente
  dadosHistMat = dadosHist.getHistorico(matriculaId, competenciaFim)
  if(!dadosHistMat){continue}
  
  // Com esta variável é possível percorrer pela fonte de histórico das matrículas e buscar os dados que o componente não contém 
  histMatId = dadosHistMat.id
  
  //filtroHistoricoMatricula = "(id = $histMatId or origem.id = $histMatId)"
  filtroHistoricoMatricula = "id = $histMatId"
  
  if (situacao) {
    filtroHistoricoMatricula += " and situacao in ('${situacao.join("', '")}')"
  }
  if (organogramaSelecao) {
    filtroHistoricoMatricula += " and organograma.id in (${organogramaSelecao.join(', ')})" 
  }
  if (grupoFuncional) {
    filtroHistoricoMatricula += " and grupoFuncional.descricao in ('${grupoFuncional.join("', '")}')"
  }
  
  //imprimir "************** HISTORICO *********************"
  
  
  camposHistMat = "id, tipo, geraRegistroPreliminar, dataInicioContrato, eSocial, formaPagamento, origemConcurso, situacao, inicioVigencia, rendimentoMensal, dataAlteracaoSalarioEsocial, enviarEsocial, isConselheiroTutelar, regimeClt, dataAdmissaoRetificadaProcTrab, codigoMatricula(numero, contrato, digitoVerificador), grupoFuncional(id, descricao), contaBancariaPagamento(numero, digito, tipo), concurso(id, descricao, numeroEdital), concursoProcessoSeletivo(id, descricao, numeroEdital), atoContrato(numeroOficial, ementa, tipo(descricao, classificacao, id), id), atoAlteracaoSalario(tipo(id, descricao, classificacao), id, numeroOficial, ementa), motivoAlteracaoSalario(id, descricao), pessoa(nome, cpf, dataNascimento, sexo, quantidadeDependentesIrrf, quantidadeDependentesSalarioFamilia, endereco(logradouro(tipoLogradouro(id, descricao), id, descricao), bairro(municipio(id, nome, uf)), id, cep, numero, complemento)), pensionista(nivelSalarial(descricao), classeReferencia(classe, referencia)), aposentado(classeReferencia(classe, referencia), nivelSalarial(descricao)), conselheiroTutelar(vinculoEmpregaticio(descricao), quantidadeHorasMes, cargoComissionado(descricao, tipo(descricao), cbo(id, codigoClassificacao, descricao, nivel))),  estagiario(cargo(descricao, cbo(id, codigoClassificacao, descricao, nivel)), quantidadeHorasMes), funcionario(dataBase, quantidadeHorasMes, cargoComissionado(descricao, tipo(descricao, classificacao), cbo(id, codigoClassificacao, descricao, nivel)), vinculoEmpregaticio(descricao), cargo(descricao, cbo(id, codigoClassificacao, descricao, nivel)), nivelSalarial(descricao), classeReferencia(classe, referencia)), organograma(id, numero, nivel, descricao, configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso)), rescisao(motivoRescisao(id, tipo, classificacaoCaged, classificacaoSefip, classificacaoSaqueFgts, codigoSaqueFgts, classificacao), id, data)"
  //imprimir 'filtroHistoricoMatricula: ' + filtroHistoricoMatricula
  
  dadosHistoricoMatricula = fonteHistoricoMatricula.buscaHistoricoMatricula(campos: camposHistMat, criterio: filtroHistoricoMatricula)
  descSecretaria = []
  
  if(!dadosHistoricoMatricula){continue}
  
  for (itemHistoricoMatricula in dadosHistoricoMatricula) {
    
    //imprimir itemHistoricoMatricula
    
    cboComissionado = ""
    cbo = ""
    cboCodigo = ""  
    codigoCboComissionado = ""
    //CBO - Específicos para CBO de funcionários sem cargo comissionado
    
    if (itemHistoricoMatricula?.funcionario?.cargo?.cbo?.descricao?:null) {
      cbo = itemHistoricoMatricula.funcionario.cargo.cbo.descricao
    }
    if (itemHistoricoMatricula?.conselheiroTutelar?.cargo?.cbo?.descricao?:null) {
      cbo = itemHistoricoMatricula.conselheiroTutelar.cargo.cbo.descricao
    } 
    if (itemHistoricoMatricula?.estagiario?.cargo?.cbo?.descricao?:null) {
      cbo = itemHistoricoMatricula.estagiario.cargo.cbo.descricao
    }
    
    //Código do CBO
    
    if (itemHistoricoMatricula?.funcionario?.cargo?.cbo?.codigoClassificacao!=null) {
      cboCodigo = itemHistoricoMatricula.funcionario.cargo.cbo.codigoClassificacao
    }
    
    if (itemHistoricoMatricula?.conselheiroTutelar?.cargo?.cbo?.codigoClassificacao!=null){
      cboCodigo = itemHistoricoMatricula.conselheiroTutelar.cargo.cbo.codigoClassificacao
    }
    
    if (itemHistoricoMatricula?.estagiario?.cargo?.cbo?.codigoClassificacao!=null){
      cboCodigo = itemHistoricoMatricula.estagiario.cargo.cbo.codigoClassificacao
    }
    
    //CBO - Específicos para CBO de funcionários com cargo comissionado
    if (itemHistoricoMatricula?.funcionario?.cargoComissionado?.cbo?.descricao?:null) {
      cboComissionado = itemHistoricoMatricula.funcionario.cargoComissionado.cbo.descricao
    }else {
      cboComissionado = "Não informado"
    }
    if (itemHistoricoMatricula?.conselheiroTutelar?.cargoComissionado?.cbo?.descricao?:null) {
      cboComissionado = itemHistoricoMatricula.conselheiroTutelar.cargoComissionado.cbo.descricao
    }else {
      cboComissionado = "Não informado"
    }
    
    //Código do CBO Comissionado
    if (itemHistoricoMatricula?.funcionario?.cargoComissionado?.cbo?.descricao != null) {
      codigoCboComissionado = itemHistoricoMatricula.funcionario.cargoComissionado.cbo.descricao
    } else {
      codigoCboComissionado = "Não informado"
    }
    
    if (itemHistoricoMatricula?.conselheiroTutelar?.cargoComissionado?.cbo?.descricao != null) {
      codigoCboComissionado = itemHistoricoMatricula.conselheiroTutelar.cargoComissionado.cbo.descricao
    } else {
      codigoCboComissionado = "Não informado"
    }
    
    
    //busca dados quando solicitada quebra
    fonteNivelSalarial = Dados.pessoal.v2.nivelSalarial;
    
    numeroNivel = fonteNivelSalarial.busca(criterio: "id = ${itemHistoricoMatricula.funcionario.nivelSalarial.id}",campos: "camposAdicionais(padrao(i_niveis))").find()?.camposAdicionais?.padrao?.i_niveis?:''
    
    //quebraNivelSalarial = itemHistoricoMatricula.funcionario.nivelSalarial.descricao ? (numeroNivel + " " + itemHistoricoMatricula.funcionario.nivelSalarial.descricao) : 'Não informado'
    organogramaNome = itemHistoricoMatricula.organograma.descricao
    organogramaId = itemHistoricoMatricula.organograma.id
    
    funcionalDescricao = itemHistoricoMatricula.grupoFuncional?.descricao ?: 'Não informado'
    funcionalId = itemHistoricoMatricula.grupoFuncional?.id ?: ''
    
    objOrganograma = itemHistoricoMatricula.organograma
    
    cargoDescricao = itemHistoricoMatricula.funcionario.cargo.descricao
    cargoId = itemHistoricoMatricula.funcionario.cargo.id
    
    vinculoEmpregaticio = itemHistoricoMatricula.funcionario.vinculoEmpregaticio.descricao
    vinculoEmpregaticioId = itemHistoricoMatricula.funcionario.vinculoEmpregaticio.id
    
    lotacaoFisica = (fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", campos: "lotacaoFisica(descricao), principal", parametros:["matriculaId":matriculaId]).collect {it.lotacaoFisica.descricao}[0]) ?: 'Sem lotação principal'
    lotacaoFisicaId = (fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", campos: "lotacaoFisica(descricao), principal", parametros:["matriculaId":matriculaId]).collect {it.lotacaoFisica.id}[0]) ?: 'Sem lotação principal'
    
    
    if (itemHistoricoMatricula.isConselheiroTutelar) {
      cargoDescricao = itemHistoricoMatricula.conselheiroTutelar.cargo.descricao
    }
    if (itemHistoricoMatricula.tipo == 'ESTAGIARIO') {
      cargoDescricao = itemHistoricoMatricula.estagiario.cargo.descricao
    }
    
    if (parametros.cargo.selecionados.size() > 0) {
      if (!cargosSelecao.contains(String.valueOf(cargoDescricao))) {
        continue
      }
    }
    
    quebraDescricao = ""
    quebraCodigo = ""
    
    if (quebra == 'organogramaNivel3') {
      quebraDescricao = 'Organograma: ' + organogramaNome
      quebraCodigo = organogramaId
    } else if(quebra == 'grupoFuncional') {
      quebraDescricao = 'Grupo funcional: ' + funcionalDescricao
      quebraCodigo = funcionalId
    } else if(quebra == 'secretaria') {
      quebraDescricao = 'Secretaria: ' + UtilParam.retornaDescricaoQuebraSecretaria(objOrganograma)
      quebraCodigo = ''
    } else if(quebra == 'cargo') {
      quebraDescricao = 'Cargo: ' + cargoDescricao
      quebraCodigo = cargoId
    } else if(quebra == 'vinculoEmpregaticio') {
      quebraDescricao = 'Vínculo empregatício: ' + vinculoEmpregaticio
      quebraCodigo = vinculoEmpregaticioId
    } else if(quebra == 'lotacaoFisica') {
      quebraDescricao = 'Lotação física principal: ' + lotacaoFisica
      quebraCodigo = lotacaoFisicaId
    }
    
    ordenacao = ""
    if (ordem == 'codigo') {
      ordenacao = itemlistaMat.codigoMatriculaSort
    } else if (ordem == 'nome') {
      ordenacao = itemlistaMat.pessoaNome
    }
    
    cargoComissionadoFuncionario = "Não definido"
    cargoEfetivoFuncionario = "Não definido"
    
    if(itemHistoricoMatricula.funcionario.cargo.descricao){
      if(itemHistoricoMatricula.funcionario.cargo.tipo.classificacao == 'COMISSIONADO'){
        cargoEfetivoFuncionario = "Não informado"
        cargoComissionadoFuncionario = itemHistoricoMatricula.funcionario.cargo.descricao
      } else {
        if(itemHistoricoMatricula.funcionario.cargoComissionado.tipo.classificacao == 'COMISSIONADO'){
          cargoComissionadoFuncionario = itemHistoricoMatricula.funcionario.cargoComissionado.descricao
          cargoEfetivoFuncionario = itemHistoricoMatricula.funcionario.cargo.descricao
        }
        cargoEfetivoFuncionario = itemHistoricoMatricula.funcionario.cargo.descricao
      }
    }
    
    dadosEnvio = [ 
      situacao: dadosHistMat.situacao ?: itemlistaMat.situacao,
      eSocial: dadosHistMat?.eSocial ?: itemlistaMat.eSocial,
      cpf: formataCpfCnpj(dadosPessoaFisica.find { numCpf -> (numCpf.id == pessoaIdBusca)}?.cpf ?: "Não informado"),
      cargoEfetivoFuncionario: cargoEfetivoFuncionario,
      cargoComissionadoFuncionario: cargoComissionadoFuncionario,
      vinculoEmpregaticio: itemHistoricoMatricula.funcionario.vinculoEmpregaticio.descricao,
      dtAdmissao: itemHistoricoMatricula.dataInicioContrato?.format("dd/MM/yyyy"),
      dtPosse: itemHistoricoMatricula.funcionario.dataPosse?.format("dd/MM/yyyy"),
      nivelSalarial: itemHistoricoMatricula.funcionario.nivelSalarial.descricao,
      salario: formataSalario(itemHistoricoMatricula.rendimentoMensal),
      dtNascimento: itemHistoricoMatricula.pessoa.dataNascimento?.format("dd/MM/yyyy"),
      dataBase: itemHistoricoMatricula.funcionario.dataBase?.format("dd/MM/yyyy"),
      classeReferencia: itemHistoricoMatricula.funcionario.classeReferencia.classe + " - " + itemHistoricoMatricula.funcionario.classeReferencia.referencia,
      numeroRgIdentidade: dadosPessoaFisica.find{numRg -> (numRg.id == pessoaIdBusca)}?.numeroRgIdentidade?:"Não informado",
      pis: dadosPessoaFisica.find{numPis -> (numPis.id == pessoaIdBusca)}?.numeroPisPasep?:"Não informado",
      dataRescisao: (itemHistoricoMatricula.rescisao.data.format("dd/MM/yyyy") == "01/01/1800") ? "-" : itemHistoricoMatricula.rescisao.data.format("dd/MM/yyyy"),
      sexo: Caracteres.capitaliza(itemlistaMat.sexo),
      cbo: (cboCodigo + " - " + Caracteres.capitaliza(cbo)),
      cboComissionado: (codigoCboComissionado + " - " + Caracteres.capitaliza(cboComissionado)),
      dependenteIrrf: quantidadeFilhoMatricula(pessoaIdBusca),
      endereco: getEndereco(itemHistoricoMatricula.pessoa.endereco),
      formaPagamento: getDescricao(itemHistoricoMatricula.$formaPagamento),
      contaBancaria: 'Banco: ' + itemHistoricoMatricula.contaBancariaPagamento.agencia.banco.numeroBanco + ' - Agência: ' + itemHistoricoMatricula.contaBancariaPagamento.agencia.numero + (itemHistoricoMatricula.contaBancariaPagamento.agencia.digito ? itemHistoricoMatricula.contaBancariaPagamento.agencia.digito : '') + ' - Conta: ' + itemHistoricoMatricula.contaBancariaPagamento.numero + (itemHistoricoMatricula.contaBancariaPagamento.digito ? itemHistoricoMatricula.contaBancariaPagamento.digito : ''),
      nomeSocial: dadosPessoaFisica.find{nomeSocial -> (nomeSocial.id == pessoaIdBusca)}?.nomeSocial?:"",
      deficiencia: getDescricao(itemHistoricoMatricula.pessoa.deficiencias.$tipo).join(', '),
      estadoCivil: getDescricao(dadosPessoaFisica.find{estadoCivil -> (estadoCivil.id == pessoaIdBusca)}?.$estadoCivil),
      cnh: dadosPessoaFisica.find{cnh -> (cnh.id == pessoaIdBusca)}?.numeroCnh?:"Não informado",
      organograma: "$itemHistoricoMatricula.organograma.numero - $itemHistoricoMatricula.organograma.descricao",
      escolaridade: getDescricao(dadosPessoaFisica.find{grauEscolaridade -> (grauEscolaridade.id == pessoaIdBusca)}?.$grauEscolaridade) + ' ' + getDescricao(dadosPessoaFisica.find{
        situacaoGrauEscolaridade -> (situacaoGrauEscolaridade.id == pessoaIdBusca)}?.$situacaoGrauEscolaridade)
    ]
    
    chave = itemlistaMat.matriculaId
    
    listaCampos = selecaoCampos.collect {
      [
        descricaoCampo:  formataTitulo(it),
        valorCampo: dadosEnvio."${it}"
      ]
    }    
    
    mapDados[chave] = [
      codigoMatricula: itemlistaMat.codigoMatricula,
      pessoaNome: nomeSocial ?: itemlistaMat.pessoaNome,
      listaCampos: listaCampos,
      ordenacao: ordenacao,
      quebraDescricao: quebraDescricao,
      quebraCodigo: quebraCodigo,
      assinanteNome: assinante?.nome?: "",
      assinanteCargo: assinante?.cargo?: "",
    ]
  }
}

imprimir mapDados

if (quebra) {
  if (pOrdemQuebra) {
    if (pOrdemQuebra == 'codigo') {
      if (ordem) {
        mapDados = mapDados.sort{a,b -> a.value.get('quebraCodigo') <=> b.value.get('quebraCodigo') ?: a.value.get('ordenacao') <=> b.value.get('ordenacao')}
      } else {
        mapDados = mapDados.sort{a,b -> a.value.get('quebraCodigo') <=> b.value.get('quebraCodigo')}
      }
    } else {
      if (ordem) {
        mapDados = mapDados.sort{a,b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao') ?: a.value.get('ordenacao') <=> b.value.get('ordenacao')}
      } else {
        mapDados = mapDados.sort{a,b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao')}
      }
    }
  } else {
    if (ordem) {
      mapDados = mapDados.sort{a,b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao') ?: a.value.get('ordenacao') <=> b.value.get('ordenacao')}
    } else {
      mapDados = mapDados.sort{a,b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao')}
    }
  }
} else {
  if (ordem) {
    mapDados = mapDados.sort{a,b -> a.value.get('ordenacao') <=> b.value.get('ordenacao')}
  }
}

mapDados.each { chave, valor ->
  imprimir valor
  fonte.inserirLinha(valor)  
}

//Funções reservadas
def getEndereco(endereco){
  enderecoFormatado = ""
  
  if (endereco?.logradouro?.tipoLogradouro?.descricao) {
    enderecoFormatado += endereco.logradouro.tipoLogradouro.descricao + " "
  }
  if (endereco?.logradouro?.descricao) {
    enderecoFormatado += endereco.logradouro.descricao + ", "
  }
  if (endereco?.numero) {
    enderecoFormatado += endereco.numero + " - "
  }
  if (endereco?.bairro?.nome) {
    enderecoFormatado += endereco.bairro.nome + " - CEP: "
  }
  if (endereco?.cep) {
    enderecoFormatado += endereco.cep + " - "
  }
  if (endereco?.bairro?.municipio?.nome && endereco?.bairro?.municipio?.uf) {
    enderecoFormatado += endereco.bairro.municipio.nome + "/" + endereco.bairro.municipio.uf
  }
  
  
  
  return enderecoFormatado
}

def getDescricao(dados){
  if(dados){
    return dados.descricao
  }else{
    return ''
  }
}

def quantidadeFilhoMatricula(idPessoa) {
  cont = 0
  contadorDependenteIrrf = 0
  
  itemPessoaFisica = fontePessoaFisica.buscaDependente(campos: "grau, irrf", parametros: ["pessoaFisicaId": idPessoa]).collect()
  
  cont = itemPessoaFisica.findAll{it.grau == "FILHO"}.size()
  contadorDependenteIrrf = itemPessoaFisica.findAll{it.irrf}.size()  
  return cont
}

def formataSalario(salario) {
  simboloMoeda = 'R$'
  valorFormatado = String.format("%s %.2f", simboloMoeda, salario).replace('.', ',')
  return valorFormatado
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj != "Não informado") {
    if (pCpfCnpj.length() == 11) {
      return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}"
    } else if (pCpfCnpj.length() == 14) {
      return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}"
    }
  }
  return "Não informado"
}


def formataTitulo(item) {
  titulo = ''
  
  switch(item){
    case 'cpf': titulo = 'CPF';break;
    case 'cargoEfetivoFuncionario': titulo = 'Cargo Efetivo';break;
    case 'situacao': titulo = 'Situação';break;
    case 'cargoComissionadoFuncionario': titulo = 'Cargo Comissionado';break;
    case 'dtAdmissao': titulo = 'Data Admissão';break;
    case 'dtPosse': titulo = 'Data Posse';break;
    case 'nivelSalarial': titulo = 'Nível Salarial';break;
    case 'salario': titulo = 'Salário';break;
    case 'dtNascimento': titulo = 'Data Nascimento';break;
    case 'dataBase': titulo = 'Data Base';break;
    case 'classeReferencia': titulo = 'Classe/Referência';break;
    case 'numeroRgIdentidade': titulo = 'RG';break;
    case 'pis': titulo = 'PIS';break;
    case 'cargoTemporario': titulo = 'Cargo Temporário';break;
    case 'dataRescisao': titulo = 'Data Rescisão';break;
    case 'sexo': titulo = 'Sexo';break;
    case 'cbo': titulo = 'CBO';break;
    case 'cboCodigo': titulo = 'Cód. CBO';break;
    case 'cboComissionado': titulo = 'CBO Comissionado';break;
    case 'codigoCboComissionado': titulo = 'Cód. CBO Comissionado';break;
    case 'eSocial': titulo = 'eSocial';break;
    case 'vinculoEmpregaticio': titulo = 'Vínculo Empregatício';break;
    case 'dependenteIrrf': titulo = 'Dependentes';break;
    case 'endereco': titulo = 'Endereço';break;
    case 'formaPagamento': titulo = 'Forma de pagamento';break;
    case 'contaBancaria': titulo = 'Conta Bancária Principal';break;
    case 'nomeSocial': titulo = 'Nome social';break;
    case 'deficiencia': titulo = 'Deficiência';break;
    case 'estadoCivil': titulo = 'Estado civil';break;
    case 'cnh': titulo = 'Nº da CNH';break;
    case 'escolaridade': titulo = 'Grau de escolaridade';break;
    case 'organograma': titulo = "Organograma"; break;
  }
  return titulo
}


retornar fonte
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
tipoCargo = parametros.tipoCargo.selecionado?.valor?:""


/*Critérios*/
filtroMatriculas = "dataInicioContrato <= $competenciaParamFim"

if (matriculaSelecao) {
  filtroMatriculas += " and id in (${matriculaSelecao.join(', ')})";
} else {
  filtroMatriculas += "" // and (rescisao.data >= $competenciaParamInicio or rescisao.data is null)"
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

/*Faz a busca em todas as matrículas da competência*/

camposMatricula = "eSocial, pessoa(sexo, id, nome), id, codigoMatricula(numero, contrato, digitoVerificador), situacao"
//imprimir "filtroMatriculas ${filtroMatriculas}"
dadosMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas.toString().replace("\"", ""),campos: camposMatricula, parametros: [selecaoAvancada: filtroSelecaoAvancada])

// Armazena ids da fonte de matrículas
dadosMatriculas.findAll { item->
  
  imprimir item
  
  listaMat << [
    pessoaId    : item.pessoa.id,
    matriculaId : item.id,
    codigoMatricula : item.codigoMatricula.numero + "/" + item.codigoMatricula.contrato,
    codigoMatriculaSort : item.codigoMatricula.numero,
    pessoaNome  : item.pessoa.nome,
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
  
  imprimir "************** HISTORICO *********************"
  
  imprimir 'filtroHistoricoMatricula: ' + filtroHistoricoMatricula
  dadosHistoricoMatricula = fonteHistoricoMatricula.buscaHistoricoMatricula(criterio: filtroHistoricoMatricula)
  descSecretaria = []
  
  if(!dadosHistoricoMatricula){continue}
  
  for (itemHistoricoMatricula in dadosHistoricoMatricula) {
    
    imprimir itemHistoricoMatricula
    
    cboComissionado = ""
    cbo = ""
    //CBO - Específicos para CBO de funcionários sem cargo comissionado
    
    if (itemHistoricoMatricula?.funcionario?.cargo?.cbo?.descricao?:null) {
      cbo = "$itemHistoricoMatricula.funcionario.cargo.cbo.codigoClassificacao - $itemHistoricoMatricula.funcionario.cargo.cbo.descricao"
    }
    if (itemHistoricoMatricula?.conselheiroTutelar?.cargo?.cbo?.descricao?:null) {
      cbo = "$itemHistoricoMatricula.conselheiroTutelar.cargo.cbo.codigoClassificacao - $itemHistoricoMatricula.conselheiroTutelar.cargo.cbo.descricao"
    } 
    if (itemHistoricoMatricula?.estagiario?.cargo?.cbo?.descricao?:null) {
      cbo = "$itemHistoricoMatricula.estagiario.cargo.cbo.codigoClassificacao - $itemHistoricoMatricula.estagiario.cargo.cbo.descricao"
    }
    
    //CBO - Específicos para CBO de funcionários com cargo comissionado
    if (itemHistoricoMatricula?.funcionario?.cargoComissionado?.cbo?.descricao?:null) {
      cboComissionado = itemHistoricoMatricula.funcionario.cargoComissionado.cbo.codigoClassificacao + " - " +itemHistoricoMatricula.funcionario.cargoComissionado.cbo.descricao
    }
    if (itemHistoricoMatricula?.conselheiroTutelar?.cargoComissionado?.cbo?.descricao?:null) {
      cboComissionado = itemHistoricoMatricula.conselheiroTutelar.cargoComissionado.cbo.codigoClassificacao + " - " +itemHistoricoMatricula.conselheiroTutelar.cargoComissionado.cbo.descricao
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
    cargoComissionadoId = itemHistoricoMatricula.funcionario?.cargoComissionado?.id?:0
    
    
    fonteCargo = Dados.pessoal.v2.cargo;
    dadosCargoEfetivo = fonteCargo.buscaTodos(criterio:  "id = $cargoId",campos: "atividadesDesempenhadas, id",ordenacao: "inicioVigencia desc", primeiro:true)
    
    dadosCargoComissionado = fonteCargo.buscaTodos(criterio:  "id = $cargoComissionadoId",campos: "atividadesDesempenhadas, id",ordenacao: "inicioVigencia desc", primeiro:true)
    
    descricaoAtividadeCargoEfetivo = dadosCargoEfetivo?.atividadesDesempenhadas?:""
    descricaoAtividadeCargoComissionado = dadosCargoComissionado?.atividadesDesempenhadas?:""
    
    vinculoEmpregaticio = itemHistoricoMatricula.funcionario.vinculoEmpregaticio.descricao
    vinculoEmpregaticioId = itemHistoricoMatricula.funcionario.vinculoEmpregaticio.id
    
    lotacaoFisica = (fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", campos: "lotacaoFisica(descricao), principal", parametros:["matriculaId":matriculaId]).collect {it.lotacaoFisica.descricao}[0]) ?: 'Sem lotação principal'
    lotacaoFisicaId = (fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", campos: "lotacaoFisica(descricao), principal", parametros:["matriculaId":matriculaId]).collect {it.lotacaoFisica.id}[0]) ?: 'Sem lotação principal'
    
    dataAdmissao = itemHistoricoMatricula.dataInicioContrato.formatar("dd/MM/yyyy")
    dataAdmissaoQuebra = itemHistoricoMatricula.dataInicioContrato
    
    tipoCargoMatricula = ""
    switch(itemHistoricoMatricula.funcionario.vinculoEmpregaticio.sefip){
      case {it in ["SERVIDOR_PUBLICO_EFETIVO", "AGENTE_PUBLICO"]} : 
      tipoCargoMatricula = "EFETIVO"; 
      se(cargoComissionadoId > 0){
        tipoCargoMatricula = "FUNCAO_GRATIFICADA"
      }
      break;
      case "SERVIDOR_PUBLICO_COMISSAO": tipoCargoMatricula = "COMISSIONADO"; break;
    }
    
    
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
    }else if(quebra == 'dataAdmissao') {
      quebraDescricao = 'Data de admissão: ' + dataAdmissao
      quebraCodigo = dataAdmissaoQuebra
    }
    
    ordenacao = ""
    if (ordem == 'codigo') {
      ordenacao = itemlistaMat.codigoMatriculaSort
    } else if (ordem == 'nome') {
      ordenacao = itemlistaMat.pessoaNome
    }else if(ordem == "dataAdmissao"){
      ordenacao = dataAdmissaoQuebra
    }
    dadosPessoaFisica = fontePessoaFisica.busca(campos: "id, cpf, numeroRgIdentidade, numeroPisPasep,grauEscolaridade,situacaoGrauEscolaridade", criteiro: "id = $pessoaIdBusca", primeiro:true)// inserir o campo que busca
    imprimir "id: $pessoaIdBusca , dadosPessoaFisica: $dadosPessoaFisica"
    cpf = itemHistoricoMatricula.pessoa.cpf ?: "Não informado"
    cpf =formataCpfCnpj(cpf)
    pis = dadosPessoaFisica?.numeroPisPasep?:"Não informado"
    numeroRgIdentidade = dadosPessoaFisica.numeroRgIdentidade?:"Não informado"
    grauEscolaridade = dadosPessoaFisica.grauEscolaridade?:"Não informado"
    situacaoGrauEscolaridade = dadosPessoaFisica.situacaoGrauEscolaridade?:"Não informado"
    
    
    dadosEnvio = [ 
      lotacao: lotacaoFisica,
      situacao: dadosHistMat.situacao ?: itemlistaMat.situacao,
      cpf: cpf ,
      cargoEfetivoFuncionario: dadosHistMat.funcionario.cargo.descricao?:dadosMatriculas.find { cargo -> (cargo.id == matriculaId && cargo.funcionario.cargo.tipo.classificacao == 'EFETIVO')}?.funcionario?.cargo?.descricao?:"Não informado",
      cargoComissionadoFuncionario: dadosHistoricoMatricula.find { cargoComissionado -> (cargoComissionado.id == histMatId && cargoComissionado.funcionario.cargoComissionado.tipo.classificacao == 'COMISSIONADO')}?.funcionario?.cargoComissionado?.descricao?:"Não informado",
      endereco: itemHistoricoMatricula.pessoa.endereco.logradouro.descricao + ", " + itemHistoricoMatricula.pessoa.endereco.numero + " - " + itemHistoricoMatricula.pessoa.endereco.bairro.nome + " - " + itemHistoricoMatricula.pessoa.endereco.bairro.municipio.nome + ", Brasil",
      vinculoEmpregaticio: itemHistoricoMatricula.funcionario.vinculoEmpregaticio.descricao,
      dtAdmissao: itemHistoricoMatricula.dataInicioContrato?.format("dd/MM/yyyy"),
      dtPosse: itemHistoricoMatricula.funcionario.dataPosse?.format("dd/MM/yyyy"),
      nivelSalarial: itemHistoricoMatricula.funcionario.nivelSalarial.descricao,
      salario: formataSalario(itemHistoricoMatricula.rendimentoMensal),
      dtNascimento: itemHistoricoMatricula.pessoa.dataNascimento?.format("dd/MM/yyyy"),
      dataBase: itemHistoricoMatricula.funcionario.dataBase.format("dd/MM/yyyy"),
      classeReferencia: itemHistoricoMatricula.funcionario.classeReferencia.classe + " - " + itemHistoricoMatricula.funcionario.classeReferencia.referencia,
      numeroRgIdentidade: numeroRgIdentidade,
      pis: pis,
      dataRescisao: (itemHistoricoMatricula.rescisao.data.format("dd/MM/yyyy") == "01/01/1800") ? "-" : itemHistoricoMatricula.rescisao.data.format("dd/MM/yyyy"),
      sexo: Caracteres.capitaliza(itemlistaMat.sexo),
      cbo: Caracteres.capitaliza(cbo),
      cboComissionado: Caracteres.capitaliza(cboComissionado),
      dependenteIrrf: quantidadeFilhoMatricula(pessoaIdBusca),
      nomeFiliacao: nomeFiliacao(pessoaIdBusca)?:"Não informado",
      telefone: telefoneNumero(pessoaIdBusca)?:"Não informado",
      id: itemHistoricoMatricula.id?:"Não informado",
      eSocial: itemHistoricoMatricula.eSocial?:"",
      descricaoAtividadeCargoEfetivo: descricaoAtividadeCargoEfetivo,
      descricaoAtividadeCargoComissionado: descricaoAtividadeCargoComissionado,
      tipoCargoMatricula: tipoCargoMatricula,
      grauEscolaridade: grauEscolaridade,
      situacaoGrauEscolaridade: situacaoGrauEscolaridade
    ]
    
    imprimir "dadosEnvio -- $dadosEnvio"
    
    chave = itemlistaMat.matriculaId
    
    listaCampos = selecaoCampos.collect {
      [
        descricaoCampo:  formataTitulo(it),
        valorCampo: dadosEnvio."${it}"
      ]
    }    
    
    registro = [
      codigoMatricula: itemlistaMat.codigoMatricula,
      pessoaNome: itemlistaMat.pessoaNome,
      listaCampos: listaCampos,
      ordenacao: ordenacao,
      quebraDescricao: quebraDescricao,
      quebraCodigo: quebraCodigo,
      assinanteNome: assinante?.nome?: "",
      assinanteCargo: assinante?.cargo?: "",
    ]
    
    imprimir "tipoCargoMatricula: $tipoCargoMatricula; tipoCargoParametro: $tipoCargo"
    se(tipoCargo == ""){
      mapDados[chave] = registro
      imprimir "Não foi informado o tipo do cargo no filtro."
    }senao{
      se(tipoCargoMatricula == tipoCargo){
        mapDados[chave] = registro
        imprimir "Tipo do cargo ($tipoCargoMatricula) é igual ao selecionado no filtro ($tipoCargo)."
      }
    }
    
    
  }
}

//imprimir mapDados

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
    fonte.inserirLinha(valor)  
}

//Funções reservadas
def quantidadeFilhoMatricula(idPessoa) {
  cont = 0
  contadorDependenteIrrf = 0
  
  itemPessoaFisica = fontePessoaFisica.buscaDependente(campos: "grau, irrf, pessoaDependente(nome)", parametros: ["pessoaFisicaId": idPessoa]).collect()
  
  se(itemPessoaFisica.pessoaDependente.nome.size() > 0){
    nomeDependentes = " - " + itemPessoaFisica.pessoaDependente.collect{it.nome.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
  }senao{
    nomeDependentes = ""
  }
  cont = itemPessoaFisica.findAll{it.grau == "FILHO"}.size() + nomeDependentes
  contadorDependenteIrrf = itemPessoaFisica.findAll{it.irrf}.size()  
  return cont
}

def nomeFiliacao(idPessoa) {
  
  nomeFiliacao = ""
  
  fontePessoaFisica = Dados.pessoal.v1.pessoaFisica;
  dadosPessoaFisica = fontePessoaFisica.buscaFiliacao(campos: "nome", parametros: ["pessoaFisicaId": idPessoa]).collect()
  
  /*maeFiliacao = dadosPessoaFisica.findAll{it.tipoFiliacao == "PAI"}
  paiFiliacao = dadosPessoaFisica.findAll{it.tipoFiliacao == "MAE"}*/
  
  nomeFiliacao = dadosPessoaFisica.collect{it.nome.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
  
  return nomeFiliacao
}

def telefoneNumero(idPessoa) {
  
  telefoneNumero = ""
  
  fontePessoaFisica = Dados.pessoal.v1.pessoaFisica;
  dadosPessoaFisica = fontePessoaFisica.buscaTelefone(campos: "numero", parametros: ["pessoaFisicaId": idPessoa]).collect()
 
  se(dadosPessoaFisica.findAll{it.tipo == "FIXO"} != 0){
    telefoneNumero = dadosPessoaFisica.numero
  }
	
  se(dadosPessoaFisica.findAll{it.tipo == "CELULAR" != 0}){
    telefoneNumero = dadosPessoaFisica.numero
  }
  
  telefoneNumero = telefoneNumero.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
  
  return telefoneNumero
}

def formataSalario(salario) {
  simboloMoeda = 'R$'
  valorFormatado = String.format("%s %.2f", simboloMoeda, salario).replace('.', ',')
  return valorFormatado
}

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj != "Não informado") {
    return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}"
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
    case 'cboComissionado': titulo = 'CBO Comissionado';break;
    case 'eSocial': titulo = 'eSocial';break;
    case 'vinculoEmpregaticio': titulo = 'Vínculo Empregatício';break;
    case 'dependenteIrrf': titulo = 'Dependentes';break;
    case 'endereco': titulo = 'Endereço';break;
    case 'nomeFiliacao': titulo = 'Filiação';break;
    case 'telefone': titulo = 'Telefone';break;
    case 'id': titulo = 'ID';break;
    case 'descricaoAtividadeCargoEfetivo': titulo = 'Atividade cargo efetivo';break;
    case 'descricaoAtividadeCargoComissionado': titulo = 'Atividade cargo comissionado';break;
    case 'tipoCargoMatricula': titulo = 'tipoCargoMatricula';break;
    case 'grauEscolaridade': titulo = 'Grau de Escolaridade';break;
    case 'situacaoGrauEscolaridade': titulo = 'Situação do Grau de Escolaridade';break;
    case 'lotacao': titulo = 'Lotação';break;
  }
  return titulo
}


retornar fonte
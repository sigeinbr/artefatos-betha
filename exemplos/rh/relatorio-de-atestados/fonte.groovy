esquema = [
  tituloRelatorio    : Esquema.caracter,
  idAtestado         : Esquema.inteiro,
  idPessoa           : Esquema.inteiro,
  nomePessoa         : Esquema.caracter,
  codigoMatricula    : Esquema.caracter,
  quebraTitulo       : Esquema.caracter,
  quebraDescricao    : Esquema.caracter,
  numeroAtestado     : Esquema.caracter,
  tipoAtestado       : Esquema.caracter,
  dataInicial        : Esquema.data,
  dataFinal          : Esquema.data,
  duracao            : Esquema.numero,
  horasAfastamento   : Esquema.numero,
  unidade            : Esquema.caracter,
  retorno            : Esquema.data,
  medico             : Esquema.caracter,
  cids               : Esquema.caracter,
  localAtendimento   : Esquema.caracter,
  deferido           : Esquema.caracter,
  nomePessoaTerceiro : Esquema.caracter,
  nomeEstabelecimento: Esquema.caracter,
]


/*
* Fontes de dados
*/
fonte = Dados.dinamico.v2.novo(esquema)

fonteAtestados = Dados.rh.v1.atestados;
fonteMatriculas = Dados.pessoal.v2.matriculas;

//fonteAtestados = Dados.rh.release.v1.atestados;
//fonteMatriculas = Dados.pessoal.release.v1.matriculas;



// Componentes externos
organogramaService = importar("organograma_commons")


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

//MAPAS
TITULO_QUEBRA = [
  grupo_funcional: "Grupo funcional",
  estrutura_organizacional: "Estrutura organizacional",
  secretaria: "Secretaria",
  cargo: "Cargo"
]


//Montagem do Esquema da Fonte Dinâmica de Dados
def getDescricaoQuebra(itemAtestados, matricula) {
  
  if (parametros.quebra.selecionado.toString() == "grupo_funcional") {
    return matricula.grupoFuncional
    ? matricula.grupoFuncional.descricao
    : "Não informado"
  }
  
  if (parametros.quebra.selecionado.toString() == "estrutura_organizacional") {
    def organogramaMatricula = matricula.organograma
    def numeroMascarado = organogramaService.criarMascara(organogramaMatricula.numero, organogramaMatricula.configuracao.id)
    return numeroMascarado + " - " + matricula.organograma.descricao
  }
  
  if (parametros.quebra.selecionado.toString() == "secretaria") {
    return organogramaService.retornaDescricaoQuebraSecretaria(matricula.organograma)
  }
  
  if (parametros.quebra.selecionado.toString() == "cargo") {
    return itemAtestados.descricaoCargo
  }
  
  return ""
}

def getCidsDoAtestado(idAtestado) {
  cidsDoAtestado = []
  
  fonteAtestados.buscaCidsAtestado(campos:"codigo",parametros: ["idAtestado": idAtestado]).each { cid ->
    cidsDoAtestado.push(cid.codigo)
  }
  
  return cidsDoAtestado
}

def getCidsIdDoAtestado(idAtestado) {
  cidsDoAtestado = []
  
  fonteAtestados.buscaCidsAtestado(campos:"id",parametros: ["idAtestado": idAtestado]).each { cid ->
    cidsDoAtestado.push(cid.id)
  }
  
  return cidsDoAtestado
}

def getDinamicoCriterio(param) {
  def criterioSelecao = nulo
  
  if (param.size() > 0) {
    criterioSelecao = ("" + param).substituir("[", "").substituir("]", "")
  }
  
  return criterioSelecao
}

def getOrdenacaoQuebra = { paramOrdem, paramQuebra = 'nenhuma' ->
  def ordenacao = ''
  def ordem = ''
  
  if (paramOrdem.toString() == 'codigo') {
    ordenacao = "matricula.codigoMatricula.numero"
  } else {
    ordenacao = "matricula.pessoa.nome"
  }
  
  if (paramQuebra.toString() == 'grupo_funcional') {
    ordem = "matricula.grupoFuncional.id," + ordenacao
  } else {
    if (paramQuebra.toString() == 'estrutura_organizacional') {
      ordem = "matricula.organograma.id," + ordenacao
    } else {
      ordem = ordenacao
    }
  }
  
  if (paramQuebra.toString() == 'secrearia') {
    ordem = "matricula.organograma.nivel, matricula.organograma.descricao, " + ordenacao
  }
  
  if (paramQuebra.toString() == 'cargo') {
    ordem = "descricaoCargo, " + ordenacao
  }
  
  return ordem
}


// -------------------------- Filtros --------------------------

dataInicial = parametros.dataInicial.valor
dataFinal = parametros.dataFinal.valor
matriculasSelecionadas = getDinamicoCriterio(parametros.matriculas.selecionados)
medicosSelecionadas = getDinamicoCriterio(parametros.medico.selecionados)
estabelecimentosSelecionados = getDinamicoCriterio(parametros.estabelecimentos.selecionados)
motivosConsultaSelecionados = getDinamicoCriterio(parametros.motivosConsulta.selecionados)
cidsSelecionados = getDinamicoCriterio(parametros.cids.selecionados)
ordenacao = getOrdenacaoQuebra(parametros.ordem.selecionado, parametros.quebra.selecionado)
qtdDias = parametros.qtdDias.valor
condicaoQtd = "$parametros.condicaoQtd.selecionado"
semRetorno = "$parametros.semRetorno.selecionado"

def filtroGrupo
if (condicaoQtd == "menorOuIgualQue") {
    filtroGrupo = Criterio.onde('duracao').menorOuIgualQue(qtdDias, [delimitador: '']);
} else if (condicaoQtd == "maiorOuIgualQue") {
    filtroGrupo = Criterio.onde('duracao').maiorOuIgualQue(qtdDias, [delimitador: '']);
} else if (condicaoQtd == "igual") {
    filtroGrupo = Criterio.onde('duracao').igual(qtdDias, [delimitador: '']);
} else if (condicaoQtd == "maiorQue") {
    filtroGrupo = Criterio.onde('duracao').maiorQue(qtdDias, [delimitador: '']);
} else (condicaoQtd == "menorQue") {
    filtroGrupo = Criterio.onde('duracao').menorQue(qtdDias, [delimitador: '']);
}
if (semRetorno == 'sim') {
    filtroGrupo.ou('duracao').ehNulo()
}

filtro = Criterio.onde('inicioAtestado').maiorOuIgualQue(dataInicial, [formatacao: 'yyyy-MM-dd'])
        .e('inicioAtestado').menorOuIgualQue(dataFinal, [formatacao: 'yyyy-MM-dd'])
        .e('matricula.id').contidoEm(matriculasSelecionadas, [delimitador: ''])
        .e('estabelecimento.id').contidoEm(estabelecimentosSelecionados, [delimitador: ''])
        .e('profissional.id').contidoEm(medicosSelecionadas, [delimitador: ''])
        .e('motivoConsultaMedica.id').contidoEm(motivosConsultaSelecionados, [delimitador: ''])
        .e(Criterio.grupo(filtroGrupo))
  

// -------------------------- Dados --------------------------

dadosRelatorio = []
fonteAtestados.busca(campos: "id, matricula(id), numeroAtestado, tipo(descricao), inicioAtestado, retornoTrabalho, profissional(nome), localAtendimento, deferido, pessoaTerceiro(nome), estabelecimento(razaoSocial), unidade, duracao",criterio: filtro, ordenacao: ordenacao, parametros: [selecaoAvancada: filtroSelecaoAvancada]).each { itemAtestados ->
  
  def matricula = null
  fonteMatriculas.busca(campos: "pessoa(id, nome), codigoMatricula(contrato, numero), organograma(configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso), id, numero, nivel, descricao)",criterio: 'id = ' + itemAtestados.matricula.id).each { item -> 
    matricula = item
  }
  
  cidsIdDoAtestado = getCidsIdDoAtestado(itemAtestados.id)
  tituloQuebra = TITULO_QUEBRA[parametros.quebra.selecionado.toString()] ?: ""
  
  result = cidsIdDoAtestado.findAll { e ->
    [cidsSelecionados].contains(e.toString())
  }
  
  def codigoMatricula = matricula.codigoMatricula;
  
  if (!result.isEmpty() || cidsSelecionados == null) {
    dadosRelatorio << [
      tituloRelatorio: "Relação de atestados" + (tituloQuebra.trim() != "" ? " por " + tituloQuebra : ""),
      idAtestado: itemAtestados.id,
      idPessoa: matricula.pessoa.id,
      nomePessoa: matricula.pessoa.nome.toUpperCase(),
      codigoMatricula: "$codigoMatricula.numero / $codigoMatricula.contrato",
      quebraTitulo: tituloQuebra,
      quebraDescricao: getDescricaoQuebra(itemAtestados, matricula),
      numeroAtestado: itemAtestados.numeroAtestado,
      tipoAtestado: itemAtestados.tipo.descricao,
      dataInicial: itemAtestados.inicioAtestado,
      dataFinal: itemAtestados.retornoTrabalho,
      duracao: itemAtestados.duracao,
      unidade: itemAtestados.$unidade ? itemAtestados.$unidade.get("descricao") : "",
      retorno: itemAtestados.retornoTrabalho,
      medico: itemAtestados.profissional.nome,
      cids: getCidsDoAtestado(itemAtestados.id).join(','),
      localAtendimento: itemAtestados.$localAtendimento.get("descricao"),
      deferido: itemAtestados.deferido ? "Sim" : "Não",
      nomePessoaTerceiro: itemAtestados.pessoaTerceiro.nome,
      nomeEstabelecimento: itemAtestados.estabelecimento.razaoSocial
    ]
  }
}

if (parametros.quebra.selecionado.toString() == "secretaria") {
  dadosRelatorio = dadosRelatorio.sort{a, b ->  
    a.quebraDescricao <=> b.quebraDescricao 
    ?: a.nomePessoa <=> b.nomePessoa
    ?: a.dataInicial <=> b.dataInicial
  }
}

dadosRelatorio.each{ item ->
  fonte.inserirLinha(
    tituloRelatorio: item.tituloRelatorio,
    idAtestado: item.idAtestado,
    idPessoa: item.idPessoa,
    nomePessoa: item.nomePessoa,
    codigoMatricula: item.codigoMatricula,
    quebraTitulo: item.quebraTitulo,
    quebraDescricao: item.quebraDescricao,
    numeroAtestado: item.numeroAtestado,
    tipoAtestado: item.tipoAtestado,
    dataInicial: item.dataInicial,
    dataFinal: item.dataFinal,
    duracao: item.duracao,
    unidade: item.unidade,
    retorno: item.retorno,
    medico: item.medico,
    cids: item.cids,
    localAtendimento: item.localAtendimento,
    deferido: item.deferido,
    nomePessoaTerceiro: item.nomePessoaTerceiro,
    nomeEstabelecimento: item.nomeEstabelecimento
  )
}

retornar fonte
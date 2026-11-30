//Componentes utilizados
dadosHist = importar('dados_historico_matricula')
UtilParam = importar('utilitario_parametro')

esquema = [
  pessoaId: Esquema.caracter,
  cpfPessoa: Esquema.caracter,
  pessoaNome: Esquema.caracter,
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

// Parâmetros //
pessoaSelecao = parametros.pessoaSelecao.selecionados
selecaoCampos = parametros.campos.valor?.split(',')
pAssinatura = parametros.pAssinatura.selecionado
selecaoAvancada = parametros.selecaoAvancada.selecionados

def filtroPessoas = "id > 0"
def listaIds = []
mapCampos = [:]
assinante = [:]

// Coleta de dados para o assinante (se necessário)
if (pAssinatura) {
  assinante = fonteMatriculas
  .busca(criterio: "id = $pAssinatura", campos: "pessoa(nome), funcionario(cargo(descricao))")
  .collectEntries { [nome: it.pessoa.nome, cargo: it.funcionario.cargo.descricao] }
}

// Critérios iniciais de filtro
if (selecaoAvancada) {
  def filtroSelecaoAvancada = "id in (${selecaoAvancada.join(',')})"
  listaIds += fonteMatriculas
  .busca(campos: "pessoa(id)", parametros: ["selecaoAvancada": filtroSelecaoAvancada])
  .collect { it.pessoa.id }
}
if (pessoaSelecao) {
  listaIds += pessoaSelecao
}

// Seleção avançada sem matrículas deve gerar relatório vazio, não a listagem de todas as pessoas
def selecaoAvancadaSemResultado = selecaoAvancada && !listaIds

dadosPessoaFisica = selecaoAvancadaSemResultado ? [] :
  listaIds ?
  buscarPessoasPorLotes(fontePessoaFisica, listaIds, "id, nome, sexo, raca, cpf, nomeSocial, dataNascimento, numeroRgIdentidade, numeroPisPasep, estadoCivil, numeroCnh, categoriaCnh, grauEscolaridade, situacaoGrauEscolaridade, numeroTituloEleitor, zonaTituloEleitor, secaoTituloEleitor")
  :
  fontePessoaFisica.busca(criterio: filtroPessoas, campos: "id, nome, sexo, raca, cpf, nomeSocial, dataNascimento, numeroRgIdentidade, numeroPisPasep, estadoCivil, numeroCnh, categoriaCnh, grauEscolaridade, situacaoGrauEscolaridade, numeroTituloEleitor, zonaTituloEleitor, secaoTituloEleitor")

// Processamento dos dados e criação da lista de pessoas
listaPessoa = dadosPessoaFisica.collect { itemPessoaFisica ->
  [
    pessoaId    : itemPessoaFisica.id,
    pessoaNome  : itemPessoaFisica.nome,
    nomeSocial  : itemPessoaFisica?.nomeSocial ?: "",
    cpf         : formataCpfCnpj(itemPessoaFisica?.cpf ?: "Não informado"),
    dtNascimento : itemPessoaFisica.dataNascimento.format("dd/MM/yyyy"),
    numeroRgIdentidade : itemPessoaFisica?.numeroRgIdentidade ?: "Não informado",
    pis         : itemPessoaFisica.numeroPisPasep ?: "Não informado",
    sexo        : Caracteres.capitaliza(itemPessoaFisica.sexo) ?: "Não informado",
    dependenteIrrf : quantidadeFilhoMatricula(itemPessoaFisica.id, 'dependenteIrrf'),
    endereco    : buscarDadosOpcionais(itemPessoaFisica.id, 'endereco'),
    telefone    : buscarDadosOpcionais(itemPessoaFisica.id, 'telefone'),
    email       : buscarDadosOpcionais(itemPessoaFisica.id, 'email'),
    deficiencia : buscarDadosOpcionais(itemPessoaFisica.id, 'deficiencia'),
    estadoCivil : itemPessoaFisica?.$estadoCivil ? (itemPessoaFisica?.$estadoCivil?.descricao):"Não informado",
    cnh : itemPessoaFisica.numeroCnh ? (itemPessoaFisica.categoriaCnh ? (itemPessoaFisica.numeroCnh + ' - ' + itemPessoaFisica.categoriaCnh) : itemPessoaFisica.numeroCnh) : "Não informado",
    escolaridade : ((itemPessoaFisica?.$grauEscolaridade ? itemPessoaFisica?.$grauEscolaridade?.descricao : "Não informado") + ' ' + (itemPessoaFisica?.$situacaoGrauEscolaridade ? itemPessoaFisica?.$situacaoGrauEscolaridade?.descricao : "")),
    tituloEleitoral : "${itemPessoaFisica.numeroTituloEleitor} - ${itemPessoaFisica.zonaTituloEleitor} - ${itemPessoaFisica.secaoTituloEleitor}",
    raca : Caracteres.capitaliza(itemPessoaFisica.raca)?:"Não informado"
  ]
}

// Construção do mapa de dados finais
mapDados = listaPessoa.collectEntries { itemPessoa ->
  def listaCampos = selecaoCampos.collect {
    [descricaoCampo: formataTitulo(it), valorCampo: itemPessoa."${it}"]
  }
  [
    (itemPessoa.pessoaId): [
      cpfPessoa: itemPessoa.cpf,
      pessoaId: itemPessoa.pessoaId,
      pessoaNome: itemPessoa.pessoaNome,
      listaCampos: listaCampos,
      ordenacao: itemPessoa.pessoaNome,
      assinanteNome: assinante?.nome?: "",
      assinanteCargo: assinante?.cargo?: "",
    ]
  ]
}

mapDados.sort { a, b -> a.value.get('ordenacao') <=> b.value.get('ordenacao') }
.each { chave, valor -> fonte.inserirLinha(valor) }

retornar fonte


// --- Funções reservadas --- //
// Função para dividir a lista em lotes de até 200 IDs e realizar buscas em cada lote
def buscarPessoasPorLotes(fonte, listaIds, campos) {
  def dados = []
  listaIds.collate(200).each { lote ->
    def filtroLote = "id in (${lote.join(', ')})"
    dados += fonte.busca(criterio: filtroLote, campos: campos)
  }
  return dados
}

def buscarDadosOpcionais(id, tipo) {
  if (!selecaoCampos.contains(tipo)) return "Não informado"

  switch (tipo) {
    case 'endereco': return getEndereco(id)
    case 'telefone': return getTelefone(id)
    case 'email': return getEmail(id)
    case 'deficiencia': return getDeficiencia(id)
    default: return "Não informado"
  }
}

def getEndereco(idPessoa){
  def enderecos = fontePessoaFisica.buscaEndereco(
    campos: "logradouro(tipoLogradouro(descricao), descricao), bairro(municipio(estado(uf)), nome), cep, numero",
    parametros: ["pessoaFisicaId": idPessoa]
  ).collect { endereco ->
    "${endereco.logradouro.tipoLogradouro?.descricao ?: ''} ${endereco.logradouro.descricao ?: ''}, ${endereco.numero ?: ''} - ${endereco.bairro.nome ?: ''} - CEP: ${endereco.cep ?: ''} - ${endereco.bairro.municipio.nome}/${endereco.bairro.municipio.estado.uf}"
  }
  return enderecos ? enderecos.join(' ') : "Não informado"
}

def getTelefone(idPessoa){
  def telefones = fontePessoaFisica.buscaTelefone(
    campos: "tipo, numero",
    parametros: ["pessoaFisicaId": idPessoa]
  ).findAll { telefone ->
    telefone.tipo == "CELULAR" || !telefone.tipo // Prioriza celular
  }.collect { it.numero }

  return telefones ? telefones.first() : "Não informado"
}

def getDeficiencia(idPessoa){
  def deficiencias = fontePessoaFisica.buscaDeficiencia(
    campos: "tipo",
    parametros: ["pessoaFisicaId": idPessoa]
  ).collect { Caracteres.capitaliza(it.tipo) }

  return deficiencias ? deficiencias.join(', ') : "Não informado"
}

def getEmail(idPessoa){
  def emails = fontePessoaFisica.buscaEmail(
    campos: "endereco",
    parametros: ["pessoaFisicaId": idPessoa]
  ).collect { it.endereco }

  return emails ? emails.first() : "Não informado"
}


def quantidadeFilhoMatricula(idPessoa, tipo) {
  if (!selecaoCampos.contains(tipo)) return "Não informado"
  cont = 0
  contadorDependenteIrrf = 0
  
  itemPessoaFisica = fontePessoaFisica.buscaDependente(campos: "grau, irrf", parametros: ["pessoaFisicaId": idPessoa]).collect()
  
  cont = itemPessoaFisica.findAll{it.grau == "FILHO"}.size()
  contadorDependenteIrrf = itemPessoaFisica.findAll{it.irrf}.size()  
  return cont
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
    case 'nomeSocial': titulo = 'Nome social';break;
    case 'cpf': titulo = 'CPF';break;
    case 'situacao': titulo = 'Situação';break;
    case 'dtNascimento': titulo = 'Data Nascimento';break;
    case 'numeroRgIdentidade': titulo = 'RG';break;
    case 'pis': titulo = 'PIS';break;
    case 'sexo': titulo = 'Sexo';break;
    case 'dependenteIrrf': titulo = 'Dependentes';break;
    case 'endereco': titulo = 'Endereço';break;
    case 'deficiencia': titulo = 'Deficiência';break;
    case 'estadoCivil': titulo = 'Estado civil';break;
    case 'cnh': titulo = 'Nº da CNH';break;
    case 'escolaridade': titulo = 'Grau de escolaridade';break;
    case 'tituloEleitoral': titulo = 'Título de Eleitor';break;
    case 'telefone': titulo = 'Nº de Telefone';break;
    case 'email': titulo = 'E-mail';break;
    case 'raca': titulo = 'Raça';break;
  }
  return titulo
}
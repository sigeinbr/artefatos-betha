// Listagem de pensionistas - dinâmica (modelo 3 adaptado para pensionista)
// Componentes utilizados
UtilParam = importar('utilitario_parametro')

esquema = [
  codigoMatricula: Esquema.caracter,
  pessoaNome: Esquema.caracter,
  quebraDescricao: Esquema.caracter,
  assinanteNome: Esquema.caracter,
  assinanteCargo: Esquema.caracter,
  jornadaTrabalhoDesc: Esquema.caracter,
  jornadaTrabalhoCod: Esquema.caracter,
  listaCampos: Esquema.objeto([
    tipo: Esquema.caracter,
    descricaoCampo: Esquema.caracter,
    valorCampo: Esquema.caracter,
  ]),
  listaEsquerda: Esquema.objeto([
    tipo: Esquema.caracter,
    descricaoCampo: Esquema.caracter,
    valorCampo: Esquema.caracter,
  ]),
  listaDireita: Esquema.objeto([
    tipo: Esquema.caracter,
    descricaoCampo: Esquema.caracter,
    valorCampo: Esquema.caracter,
  ])
];

fonte = Dados.dinamico.v2.novo(esquema);
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteMatriculas = Dados.pessoal.v2.matriculas;

competenciaParam = parametros.competencia?.valor
def datasCompetencia = UtilParam.retornaInicioFimMes(competenciaParam)
def dataCompetenciaFim = datasCompetencia.fim.format("yyyy-MM-dd")
def inicioVigenciaFormatado = dataCompetenciaFim + "T00:00:00"

def matriculaSafelist = parametros.matriculaSelecao?.selecionados ?: []
def temMatriculaEspecifica = !matriculaSafelist.isEmpty()

def situacaoSafelist = parametros.situacao?.selecionados ?: []
def organogramaSafelist = parametros.organograma?.selecionados ?: []
def grupoFuncionalSafelist = parametros.grupoFuncional?.selecionados ?: []
def selecaoAvancadaSafelist = parametros.selecaoAvancada?.selecionados ?: []

selecaoCampos = parametros.campos?.valor ?: []
if (selecaoCampos && selecaoCampos instanceof String) {
  selecaoCampos = selecaoCampos.split(',').toList()
}

quebra = parametros.quebra?.selecionado?.toString()
ordem = parametros.ordem?.selecionado?.toString()
pOrdemQuebra = parametros.pOrdemQuebra?.selecionado?.toString()
pAssinatura = parametros.pAssinatura?.selecionado

assinante = [:]
if (pAssinatura) {
  assinante = fonteMatriculas.busca(criterio: "id = $pAssinatura", campos: "pessoa(nome), funcionario(cargo(descricao))").collectEntries{[nome: it.pessoa.nome, cargo: it.funcionario.cargo.descricao]}
}

def filtroSelecaoAvancada = ""
if (!temMatriculaEspecifica && !selecaoAvancadaSafelist.isEmpty()) {
  filtroSelecaoAvancada = "id in (${selecaoAvancadaSafelist.join(',')})"
}

// Somente pensionistas
def condicoesCriterio = ["tipo = 'PENSIONISTA'"]

if (temMatriculaEspecifica) {
  condicoesCriterio << "id in (${matriculaSafelist.join(', ')})"
}

if (!temMatriculaEspecifica) {
  if (!situacaoSafelist.isEmpty()) {
    def partesSituacao = situacaoSafelist.collect { sStr -> "situacao = '${sStr}'" }
    condicoesCriterio << "(" + partesSituacao.join(" or ") + ")"
  }
  if (!organogramaSafelist.isEmpty()) {
    condicoesCriterio << "organograma.id in (${organogramaSafelist.join(', ')})"
  }
  if (!grupoFuncionalSafelist.isEmpty()) {
    condicoesCriterio << "grupoFuncional.descricao in ('${grupoFuncionalSafelist.join("', '")}')"
  }
}

def criterioHistorico = condicoesCriterio.join(" and ")

def camposHistMat = "id, tipo, situacao, dataInicioContrato, inicioVigencia, rendimentoMensal, formaPagamento, codigoMatricula(numero, contrato, digitoVerificador), grupoFuncional(id, descricao), contaBancariaPagamento(agencia(numero, digito, banco(numeroBanco)), numero, digito, tipo), pessoa(id, nome, cpf, dataNascimento, sexo, deficiencias(tipo, grau)), organograma(id, numero, nivel, descricao, configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso)), pensionista(numeroBeneficio, tipoDeBeneficio, situacaoBeneficio, duracaoBeneficio, motivoInicioBeneficio, dependenciaInstituidor, dataObito, dataCessacaoBeneficio, matriculaOrigemId, nomeMatriculaOrigem, cpfMatriculaOrigem, matriculaEmpresaOrigem, entidadeOrigemDescricao, camposAdicionais(padrao(cota_rateio)), responsavel(id, nome, cpf, dataNascimento, sexo, endereco(logradouro(tipoLogradouro(descricao), id, descricao), bairro(id, nome, municipio(nome, uf)), id, cep, numero, complemento), telefone(numero), email(endereco)))"

def paramsBusca = [ vigenciaHistoricaSelecao: inicioVigenciaFormatado, inicioVigencia: inicioVigenciaFormatado]
if (filtroSelecaoAvancada) {
  paramsBusca.selecaoAvancada = filtroSelecaoAvancada
}

def dadosHistoricoMatricula = fonteHistoricoMatricula.buscaHistoricoMatricula(
  campos: camposHistMat,
  criterio: criterioHistorico,
  ordenacao: "inicioVigencia asc",
  parametros: paramsBusca
)

if (!dadosHistoricoMatricula) {
  retornar fonte
}

// Pessoa física: idade (pensionista) e RG (responsável)
def mapPessoaFisica = [:]
def pessoasIds = []
dadosHistoricoMatricula.each { h ->
  if (h.pessoa?.id) pessoasIds << h.pessoa.id
  if (h.pensionista?.responsavel?.id) pessoasIds << h.pensionista.responsavel.id
}
pessoasIds = pessoasIds.unique()
pessoasIds.collate(100).each { loteIds ->
  fontePessoaFisica.busca(
    criterio: "id in (${loteIds.join(',')})",
    campos: "id, idade, numeroRgIdentidade, orgaoEmissorRg, ufRg"
  ).each { pf ->
    mapPessoaFisica[pf.id] = pf
  }
}

// Instituidor: matrícula apontada por pensionista.matriculaOrigemId
def mapInstituidor = [:]
def instituidoresIds = dadosHistoricoMatricula.collect { it.pensionista?.matriculaOrigemId }.findAll { it }.unique()
instituidoresIds.collate(100).each { lote ->
  fonteMatriculas.busca(
    criterio: "id in (${lote.join(',')})",
    campos: "id, codigoMatricula(numero, contrato), pessoa(nome, cpf), organograma(numero, descricao), funcionario(cargo(descricao))"
  ).each { mi ->
    mapInstituidor[mi.id] = mi
  }
}

def mapDados = [:]

for (itemHistorico in dadosHistoricoMatricula) {
  def matriculaId = itemHistorico.id
  def pessoaId = itemHistorico.pessoa?.id
  def pens = itemHistorico.pensionista
  def resp = pens?.responsavel
  def instituidor = mapInstituidor[pens?.matriculaOrigemId]

  def organogramaNome = itemHistorico.organograma?.descricao ?: ""
  def organogramaId = itemHistorico.organograma?.id
  def funcionalDescricao = itemHistorico.grupoFuncional?.descricao ?: 'Não informado'
  def funcionalId = itemHistorico.grupoFuncional?.id ?: ''

  def quebraDescricao = ""
  def quebraCodigo = ""
  switch (quebra) {
    case 'organogramaNivel3': quebraDescricao = 'Organograma: ' + organogramaNome; quebraCodigo = organogramaId; break;
    case 'grupoFuncional': quebraDescricao = 'Grupo funcional: ' + funcionalDescricao; quebraCodigo = funcionalId; break;
    case 'secretaria': quebraDescricao = UtilParam.retornaDescricaoQuebraSecretaria(itemHistorico.organograma); quebraCodigo = ''; break;
  }

  def codigoMatriculaCompleto = formataMatricula(itemHistorico.codigoMatricula)
  def pessoaNome = itemHistorico.pessoa?.nome ?: "Não informado"
  def ordenacao = ordem == 'codigo' ? itemHistorico.codigoMatricula?.numero : pessoaNome

  // Condição: inválido quando há deficiência com grau PARCIAL ou TOTAL
  def graus = itemHistorico.pessoa?.deficiencias?.collect { it.grau?.toString() }?.findAll { it } ?: []
  def grauInvalidez = graus.find { it == 'TOTAL' } ?: graus.find { it == 'PARCIAL' }
  // Motivo da invalidez = tipo da deficiência (autismo, física, mental...) das deficiências com grau TOTAL ou PARCIAL
  def motivosInvalidez = itemHistorico.pessoa?.deficiencias?.findAll { it.grau?.toString() in ['TOTAL', 'PARCIAL'] }?.collect { it.$tipo?.descricao ?: it.tipo?.toString() }?.findAll { it }?.unique() ?: []
  def condicao = grauInvalidez ? "Inválido (${grauInvalidez == 'TOTAL' ? 'Total' : 'Parcial'})" + (motivosInvalidez ? " - " + motivosInvalidez.join(", ") : "") : "Válido"

  // Cota (campo adicional do pensionista)
  def cotaBruta = pens?.camposAdicionais?.padrao?.cota_rateio
  def cota = "-"
  if (cotaBruta != null && cotaBruta.toString().trim() != "") {
    cota = (cotaBruta instanceof Map) ? (cotaBruta.descricao ?: cotaBruta.valor ?: "-").toString() : cotaBruta.toString()
  }

  def pfResp = mapPessoaFisica[resp?.id]
  def rgResp = "-"
  if (pfResp?.numeroRgIdentidade) {
    rgResp = pfResp.numeroRgIdentidade.toString()
    if (pfResp.orgaoEmissorRg) rgResp += " " + pfResp.orgaoEmissorRg
    if (pfResp.ufRg) rgResp += "/" + pfResp.ufRg
  }

  def instMatricula = instituidor ? formataMatricula(instituidor.codigoMatricula) : "-"
  def instNome = instituidor?.pessoa?.nome ?: (pens?.nomeMatriculaOrigem ?: "-")
  def instCpf = instituidor?.pessoa?.cpf ?: pens?.cpfMatriculaOrigem

  def dadosEnvio = [
    codigoMatricula: codigoMatriculaCompleto,
    pessoaNome: pessoaNome,
    cpf: formataCpfCnpj(itemHistorico.pessoa?.cpf),
    dtNascimento: formataData(itemHistorico.pessoa?.dataNascimento),
    idade: mapPessoaFisica[pessoaId]?.idade ?: "-",
    sexo: itemHistorico.pessoa?.sexo ? Caracteres.capitaliza(itemHistorico.pessoa.sexo) : "-",
    situacao: itemHistorico.situacao ?: "-",
    parentesco: pens?.dependenciaInstituidor ? (pens.$dependenciaInstituidor?.descricao ?: pens.dependenciaInstituidor.toString()) : "-",
    tipoBeneficio: pens?.tipoDeBeneficio ? (pens.$tipoDeBeneficio?.descricao ?: pens.tipoDeBeneficio.toString()) : "-",
    numeroBeneficio: pens?.numeroBeneficio ?: "-",
    situacaoBeneficio: pens?.situacaoBeneficio ? formataSituacaoBeneficio(pens) : "-",
    condicao: condicao,
    duracao: pens?.duracaoBeneficio ? (pens.$duracaoBeneficio?.descricao ?: pens.duracaoBeneficio.toString()) : "-",
    motivoInicio: pens?.motivoInicioBeneficio ? (pens.$motivoInicioBeneficio?.descricao ?: pens.motivoInicioBeneficio.toString()) : "-",
    dtInicio: formataData(itemHistorico.dataInicioContrato),
    dtObito: formataData(pens?.dataObito),
    dtCessacao: formataData(pens?.dataCessacaoBeneficio),
    cota: cota,
    salario: formataSalario(itemHistorico.rendimentoMensal ?: 0),
    formaPagamento: itemHistorico.formaPagamento?.toString()?.replaceAll("_", " ") ?: "-",
    contaBancaria: getContaBancaria(itemHistorico, pessoaNome),
    organograma: formataOrganograma(itemHistorico.organograma),
    instMatricula: instMatricula,
    instNome: instNome,
    instCpf: formataCpfCnpj(instCpf),
    instMatriculaOrigem: pens?.matriculaEmpresaOrigem ?: "-",
    instOrgaoOrigem: pens?.entidadeOrigemDescricao ?: "-",
    instCargo: instituidor?.funcionario?.cargo?.descricao ?: "-",
    instOrganograma: formataOrganograma(instituidor?.organograma),
    respNome: resp?.nome ?: "-",
    respCpf: formataCpfCnpj(resp?.cpf),
    respRg: rgResp,
    respNascimento: formataData(resp?.dataNascimento),
    respSexo: resp?.sexo ? Caracteres.capitaliza(resp.sexo) : "-",
    respTelefone: getTelefone(resp?.telefone),
    respEmail: getEmail(resp?.email),
    respEndereco: getEndereco(resp?.endereco)
  ]

  // Campos agrupados por seção, na ordem fixa. O título da seção só aparece se algum campo dela foi marcado.
  // tipo: T = título da seção, C = campo, E = linha em branco entre seções.
  // Seções de pessoa/matrícula vão na coluna da esquerda; instituidor e responsável, na da direita.
  def listaCampos = []
  def listaEsquerda = []
  def listaDireita = []
  gruposCampos().each { grupo ->
    def marcados = grupo.campos.findAll { selecaoCampos.contains(it) || it in ['codigoMatricula', 'pessoaNome'] }
    if (marcados) {
      def destino = grupo.lado == 'D' ? listaDireita : listaEsquerda
      if (destino) { destino << [tipo: "E", descricaoCampo: " ", valorCampo: " "] }
      destino << [tipo: "T", descricaoCampo: grupo.titulo.toUpperCase(), valorCampo: " "]
      marcados.each { campo ->
        destino << [
          tipo: "C",
          descricaoCampo: formataTitulo(campo),
          valorCampo: dadosEnvio."${campo}"?.toString() ?: "-"
        ]
      }
    }
  }
  listaCampos.addAll(listaEsquerda)
  listaCampos.addAll(listaDireita)

  mapDados[matriculaId] = [
    codigoMatricula: dadosEnvio.codigoMatricula,
    pessoaNome: pessoaNome,
    jornadaTrabalhoDesc: "-",
    jornadaTrabalhoCod: "-",
    listaCampos: listaCampos,
    listaEsquerda: listaEsquerda,
    listaDireita: listaDireita,
    ordenacao: ordenacao,
    quebraDescricao: quebraDescricao,
    quebraCodigo: quebraCodigo,
    assinanteNome: assinante?.nome ?: "",
    assinanteCargo: assinante?.cargo ?: ""
  ]
}

def valoresOrdenados = mapDados.values().toList()

valoresOrdenados.sort { a, b ->
  def comparacao = 0
  if (quebra) {
    def campoQuebra = (pOrdemQuebra == 'codigo') ? 'quebraCodigo' : 'quebraDescricao'
    comparacao = (a[campoQuebra]?.toString() ?: '') <=> (b[campoQuebra]?.toString() ?: '')
  }
  if (comparacao == 0 && ordem) {
    comparacao = (a['ordenacao']?.toString() ?: '') <=> (b['ordenacao']?.toString() ?: '')
  }
  return comparacao
}

valoresOrdenados.each { valor ->
  fonte.inserirLinha(valor)
}

def formataOrganograma(org) {
  if (!org) { return "-" }
  def numero = org.numero?.toString()
  def descricao = org.descricao ?: ""
  return numero ? (descricao ? "${numero} - ${descricao}" : numero) : (descricao ?: "-")
}

// Situação do benefício com o código do enum (1 = concedido pelo próprio órgão declarante, 2 = transferido de outro órgão)
def formataSituacaoBeneficio(pens) {
  def descricao = pens.$situacaoBeneficio?.descricao ?: pens.situacaoBeneficio.toString()
  def codigos = ['BENEFICIO_CONCEDIDO_PELO_PROPRIO_ORGAO_DECLARANTE': 1, 'BENEFICIO_TRANSFERIDO_DE_OUTRO_ORGAO': 2]
  def codigo = codigos[pens.situacaoBeneficio.toString()]
  return codigo ? "${codigo} - ${descricao}" : descricao
}

def formataMatricula(cod) {
  def numero = cod?.numero ?: ""
  def contrato = cod?.contrato
  return contrato ? "${numero}/${contrato}" : "${numero}"
}

def formataData(data) {
  def texto = data?.format("dd/MM/yyyy")
  return (!texto || texto == "01/01/1800") ? "-" : texto
}

def formataSalario(salario) {
  if (!salario) return 'R$ 0,00'
  return String.format('R$ %.2f', salario).replace('.', ',')
}

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    def limpo = pCpfCnpj.toString().replaceAll("[^0-9]", "")
    if (limpo.length() == 11) {
      return "${limpo[0..2]}.${limpo[3..5]}.${limpo[6..8]}-${limpo[9..10]}"
    } else if (limpo.length() == 14) {
      return "${limpo[0..1]}.${limpo[2..4]}.${limpo[5..7]}/${limpo[8..11]}-${limpo[12..13]}"
    }
  }
  return "-"
}

def getEndereco(endereco) {
  def enderecoFormatado = ""
  if (endereco?.logradouro?.tipoLogradouro?.descricao) enderecoFormatado += endereco.logradouro.tipoLogradouro.descricao + " "
  if (endereco?.logradouro?.descricao) enderecoFormatado += endereco.logradouro.descricao + ", "
  if (endereco?.numero) enderecoFormatado += endereco.numero + " - "
  if (endereco?.complemento) enderecoFormatado += endereco.complemento + " - "
  if (endereco?.bairro?.nome) enderecoFormatado += endereco.bairro.nome + " - CEP: "
  if (endereco?.cep) enderecoFormatado += endereco.cep + " - "
  if (endereco?.bairro?.municipio?.nome && endereco?.bairro?.municipio?.uf) enderecoFormatado += endereco.bairro.municipio.nome + "/" + endereco.bairro.municipio.uf
  return enderecoFormatado ?: "-"
}

def getTelefone(listaTelefone) {
  if (!(listaTelefone instanceof List)) listaTelefone = listaTelefone ? [listaTelefone] : []
  def telefones = listaTelefone.collect { it.get("numero") }.findAll { it }
  return telefones ? telefones.join(' / ') : "-"
}

def getEmail(listaEmail) {
  if (!(listaEmail instanceof List)) listaEmail = listaEmail ? [listaEmail] : []
  def emails = listaEmail.collect { it.get("endereco") }.findAll { it }
  return emails ? emails.join(' / ') : "-"
}

def getContaBancaria(item, titular) {
  def agNum = item.contaBancariaPagamento?.agencia?.numero ?: ''
  def agDig = item.contaBancariaPagamento?.agencia?.digito ?: ''
  def cNum = item.contaBancariaPagamento?.numero ?: ''
  def cDig = item.contaBancariaPagamento?.digito ?: ''
  def bancoNum = item.contaBancariaPagamento?.agencia?.banco?.numeroBanco ?: ''
  if (cNum) return "Banco: ${bancoNum} - Agência: ${agNum}${agDig} - Conta: ${cNum}${cDig} - Titular: ${titular}"
  return "-"
}

def gruposCampos() {
  return [
    [titulo: 'Dados cadastrais', lado: 'E', campos: ['codigoMatricula', 'pessoaNome', 'cpf', 'dtNascimento', 'idade', 'sexo', 'condicao']],
    [titulo: 'Dados da matrícula', lado: 'E', campos: ['situacao', 'parentesco', 'tipoBeneficio', 'numeroBeneficio', 'situacaoBeneficio', 'duracao', 'motivoInicio', 'dtInicio', 'dtCessacao', 'cota', 'salario', 'formaPagamento', 'contaBancaria', 'organograma']],
    [titulo: 'Informações do instituidor', lado: 'D', campos: ['instMatricula', 'instNome', 'instCpf', 'instMatriculaOrigem', 'instOrgaoOrigem', 'instCargo', 'instOrganograma', 'dtObito']],
    [titulo: 'Informações do responsável', lado: 'D', campos: ['respNome', 'respCpf', 'respRg', 'respNascimento', 'respSexo', 'respTelefone', 'respEmail', 'respEndereco']]
  ]
}

def formataTitulo(item) {
  def titulos = [
    'codigoMatricula': 'Matrícula',
    'pessoaNome': 'Nome',
    'cpf': 'CPF',
    'dtNascimento': 'Data de nascimento',
    'idade': 'Idade',
    'sexo': 'Sexo',
    'situacao': 'Situação da matrícula',
    'parentesco': 'Parentesco com o instituidor',
    'tipoBeneficio': 'Tipo de benefício',
    'numeroBeneficio': 'Nº do benefício',
    'situacaoBeneficio': 'Situação do benefício',
    'condicao': 'Condição (válido/inválido)',
    'duracao': 'Duração do benefício',
    'motivoInicio': 'Motivo de início',
    'dtInicio': 'Data de início',
    'dtObito': 'Data do óbito',
    'dtCessacao': 'Data de cessação',
    'cota': 'Cota / rateio',
    'salario': 'Valor do benefício',
    'formaPagamento': 'Forma de pagamento',
    'contaBancaria': 'Dados bancários',
    'organograma': 'Organograma',
    'instMatricula': 'Matrícula',
    'instNome': 'Nome do instituidor',
    'instCpf': 'CPF do instituidor',
    'instMatriculaOrigem': 'Matrícula de origem',
    'instOrgaoOrigem': 'Ente/órgão de origem',
    'instCargo': 'Cargo de origem',
    'instOrganograma': 'Organograma',
    'respNome': 'Nome do responsável',
    'respCpf': 'CPF do responsável',
    'respRg': 'RG',
    'respNascimento': 'Data de nascimento',
    'respSexo': 'Sexo',
    'respTelefone': 'Telefone',
    'respEmail': 'E-mail',
    'respEndereco': 'Endereço'
  ]
  return titulos[item] ?: item
}

retornar fonte

UtilParam = importar('utilitario_parametro')
assinaturas = importar('assinaturas_tabelas_auxiliares')

// Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  pessoaNome              : Esquema.caracter,
  pessoaCpf               : Esquema.caracter,
  valorLiquido            : Esquema.numero,
  numeroConta             : Esquema.caracter,
  digitoConta             : Esquema.caracter,
  competencia             : Esquema.caracter,
  formaPagamento          : Esquema.caracter,
  numMatricula            : Esquema.inteiro,
  contratoMatricula       : Esquema.inteiro,
  tipoConta               : Esquema.caracter,
  banco                   : Esquema.caracter,
  agencia                 : Esquema.caracter,
  tipoProcessamento       : Esquema.caracter,
  grupoFuncional          : Esquema.caracter,
  matriculaOrganogramaNome: Esquema.caracter,
  secretaria              : Esquema.caracter,
  dataPagamento			  : Esquema.caracter,
  
  exibeAssinaturas 		  : Esquema.caracter,
  listaAssinaturas        : Esquema.lista(
    Esquema.objeto([
      nomeFuncionario : Esquema.caracter,
      funcao : Esquema.caracter,
      ordem: Esquema.numero,
    ]))
]

// Parâmetros competencia
competenciaParam = parametros.competencia.valor
competencia = competenciaParam.toString()
//competencia = UtilParam.retornaInicioFimMes(competenciaParam).inicio

// Parâmetro de Tipo de Processamentos
tipoProcessamentoSelecao = []
parametros.tipoProcessamento.selecionados.each() { item ->
  tipoProcessamentoSelecao << item.valor
}

// Parâmetro de Sub Tipo de Processamentos
subTipoProcessamentoSelecao = []
parametros.subTipoProcessamento.selecionados.each() { item ->
  subTipoProcessamentoSelecao << item.valor
}

// Parâmetro Seleção Avançada
filtroSelecaoAvancada = ''
if (parametros.selecaoAvancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
}

// Parâmetro de Matrículas
matriculaSelecao = parametros.matriculaSelecao.selecionados.collect{ it.toString().toInteger() }
contadorMatricula = parametros.matriculaSelecao.selecionados.size()

// Parâmetro de Tipo de pagamento
formaPagamento2 = []
contadorTipoPagamento = 0
parametros.formaPagamento.selecionados.each() { item ->
  contadorTipoPagamento++
    formaPagamento2 << item.valor
}

//Parametro de data pagamento
dataPagamento = parametros.dataPagamento.valor

// Parâmetros de valor de líquidos
liquidoInicial = parametros.liquidoInicial.valor > 0 ? parametros.liquidoInicial.valor : 0.01
liquidoFinal = parametros.liquidoFinal.valor > 0 ? parametros.liquidoFinal.valor : 999999999.99

imprimir "liquidoInicial : " + liquidoInicial
imprimir "liquidoFinal : " + liquidoFinal

// Criando String para exibir os tipos de processamento
tiposProcessamento = [
  MENSAL                 : 'Mensal',
  DECIMO_TERCEIRO_SALARIO: '13° Salário',
  RESCISAO               : 'Rescisão',
  FERIAS                 : 'Férias'
]

ListTipoProcessamento = []
tipoProcessamentoSelecao.each() { item ->
  ListTipoProcessamento << tiposProcessamento[item]
  tipoProcessamentoString = ListTipoProcessamento.join(", ")
}

// ----------------- Ordenações e Quebras -----------------
String ordenar = "${parametros.ordem.selecionado}"
ordem = "matricula.pessoa.nome"
if (ordenar == 'codigo') {
  ordem = "matricula.codigoMatricula.numero"
}

String quebra = "${parametros.quebra.selecionado}"
if (quebra == 'grupoFuncional') {
  ordem = "matricula.grupoFuncional.descricao," + ordem
} else if (quebra == 'organogramaNivel3') {
  ordem = "matricula.organograma.descricao," + ordem
} else if (quebra == 'secretaria') {
  ordem = "matricula.organograma.descricao," + ordem
}

//Assinaturas
exibeAssinaturas = parametros.exibeAssinaturas.selecionado.valor

listaAssinaturas = assinaturas.getAssinaturas()

//fim assinaturas

// Define as fontes que serão acessadas.
fonte = Dados.dinamico.v2.novo(esquema)
DadosRemuneracoes = Dados.folha.v2.remuneracoes
listMatriculas = []

criterioFolha = Criterio.onde('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
.e('competencia').igual(competencia)
.e('tipoProcessamento').contidoEm(tipoProcessamentoSelecao)
.e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)
.e('dataPagamento').igual(dataPagamento, [formatacao: 'yyyy-MM-dd'])

if (parametros.formaPagamento.selecionados.size() > 0) {
  criterioFolha.e('matricula.formaPagamento').contidoEm(formaPagamento2)
}

if ( contadorMatricula > 0 ){
  criterioFolha.e('matricula.id').contidoEm(matriculaSelecao)
}
imprimir "criterioFolha: " + criterioFolha

def listaFolhas
camposRemuneracao = "id, valorLiquido, tipoProcessamento, subTipoProcessamento, matricula(id, pessoa(nome, cpf), grupoFuncional(descricao), organograma(numero, descricao, configuracao(id, niveis)), contaBancariaPagamento(numero, digito, tipo, agencia(digito, numero, banco(nome), nome)), formaPagamento, codigoMatricula(numero, contrato))"
if ( filtroSelecaoAvancada == '' ){
  listaFolhas = DadosRemuneracoes.busca(campos: camposRemuneracao, criterio: criterioFolha, ordenacao : ordem).findAll()
}else{
  listaFolhas = DadosRemuneracoes.busca(campos: camposRemuneracao, criterio: criterioFolha, ordenacao : ordem, parametros : ["selecaoAvancada":filtroSelecaoAvancada] ).findAll()
}

list_Matriculas = listaFolhas.collect{ it.matricula.id }.unique()

for (m in list_Matriculas) {
  imprimir "list_Matriculas: " + m
  def folhasMatricula = listaFolhas.findAll{ f -> f.matricula.id == m }
  imprimir "folhasMatricula: " + folhasMatricula
  def matricula = folhasMatricula.find().matricula
  grupoFuncional = matricula.grupoFuncional.descricao
  matriculaOrganogramaNome = matricula.organograma.descricao
  secretaria = ''
  if (quebra == "secretaria") {
    imprimir "Erro é aqui"
    secretaria = UtilParam.retornaDescricaoQuebraSecretaria(matricula.organograma)
    if (!secretaria) { continue }
    grupoFuncional = ''
    matriculaOrganogramaNome = ''
  }
  
  pessoaNome = matricula.pessoa.nome
  pessoaCpf = matricula.pessoa.cpf
  numeroConta = matricula.contaBancariaPagamento.numero
  digitoConta = matricula.contaBancariaPagamento.digito
  formaPagamento = matricula.formaPagamento
  tipoConta = matricula.contaBancariaPagamento.tipo
  banco = matricula.contaBancariaPagamento.agencia.banco.nome
  agencia = "$matricula.contaBancariaPagamento.agencia.numero - $matricula.contaBancariaPagamento.agencia.digito / $matricula.contaBancariaPagamento.agencia.nome"
  numMatricula = matricula.codigoMatricula.numero
  contratoMatricula = matricula.codigoMatricula.contrato
  formaPagamento = formaPagamento
  if (formaPagamento == "CREDITO_EM_CONTA") {
    formaPagamento = "CRÉDITO EM CONTA"
  }
  
  folhasMatricula.each { remu ->
    imprimir "remu: " + remu
    folhaid = remu.id
    Matriculaid = matricula.id
    def proventos = 0
    def descontos = 0
    def valorLiquido = 0
    valorLiquido += buscaEventosDaFolha(folhaid)
    
    Object registro = [
      numMatricula: numMatricula,
      contratoMatricula: contratoMatricula,
      tipoProcessamento: setNuloParaVazio(tipoProcessamentoString),
      competencia: competencia.direita(2) + '/' + competencia.esquerda(4),
      dataPagamento: dataPagamento?.formatar('dd/MM/yyyy')?:"",
      pessoaNome: pessoaNome,
      pessoaCpf: setNuloParaVazio(pessoaCpf),
      valorLiquido: valorLiquido,
      numeroConta: setNuloParaVazio(numeroConta),
      digitoConta: setNuloParaVazio(digitoConta),
      formaPagamento: setNuloParaVazio(formaPagamento),
      tipoConta: setNuloParaVazio(tipoConta),
      banco: setNuloParaVazio(banco),
      agencia: setNuloParaVazio(agencia),
      grupoFuncional: setNuloParaVazio(grupoFuncional),
      matriculaOrganogramaNome: setNuloParaVazio(matriculaOrganogramaNome),
      secretaria: setNuloParaVazio(secretaria),
      exibeAssinaturas: exibeAssinaturas,
      listaAssinaturas: listaAssinaturas
    ]
    imprimir JSON.escrever(registro)
    
    fonte.inserirLinha(registro)
  }
}

def buscaEventosDaFolha(long folhaid) {
  imprimir "folhaid: " + folhaid
  def proventos = 0
  def descontos = 0
  def liquido = 0
  camposRemuneracoesEventos = "replicado, valorCalculado, tipo"
  DadosRemuneracoes.buscaEventosDaFolha(campos: camposRemuneracoesEventos, parametros:[ "idFolha": folhaid ]).each() { eve ->
    imprimir "eve: " + eve
    if (!eve.replicado) {
      if (eve.tipo == 'VENCIMENTO') {
        proventos += eve.valorCalculado
      }
      if (eve.tipo == 'DESCONTO') {
        descontos += eve.valorCalculado
      }
    }
  }
  liquido = proventos - descontos
  return liquido
}

def setNuloParaVazio(value) {
  if ( value == null ) return ''
  return value
}

retornar fonte
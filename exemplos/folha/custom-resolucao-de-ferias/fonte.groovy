// Funções auxiliares

def getNomeDiaSemana(data) {
  def diasSemana = [
    1 : 'Domingo',
    2 : 'Segunda-feira',
    3 : 'Terça-feira',
    4 : 'Quarta-feira',
    5 : 'Quinta-feira',
    6 : 'Sexta-feira',
    7 : 'Sábado'
  ]
  def dia = Datas.diaSemana(data)
  return diasSemana[dia]
}

def dataReferenciaExtenso(data, tipo) {
  if(data.toString().tamanho() == 10){data = Date.parse('yyyy-MM-dd', data)}
  if(tipo == 2){
    return "${getNomeDiaSemana(data)}, ${Datas.dia(data)} de ${getNomeMes(Datas.mes(data).toInteger())} de ${Datas.ano(data)}"
  }else{
    return "${Datas.dia(data)} de ${getNomeMes(Datas.mes(data).toInteger())} de ${Datas.ano(data)}"
    
  }
}

def getNomeMes(int mes) {
  def meses = [
    1 : 'Janeiro',
    2 : 'Fevereiro',
    3 : 'Março',
    4 : 'Abril',
    5 : 'Maio',
    6 : 'Junho',
    7 : 'Julho',
    8 : 'Agosto',
    9 : 'Setembro',
    10: 'Outubro',
    11: 'Novembro',
    12: 'Dezembro'
  ]
  return meses[mes]
}

// Fontes de dados
def fontePeriodoAquisitivo = Dados.folha.v2.periodoAquisitivo
def fonteMatriculas = Dados.pessoal.v2.matriculas

// Recebimento dos parâmetros
def pFuncionario      = parametros.funcionario.selecionado
def pNumeroResolucao  = parametros.numeroResolucao.selecionado.descricao
def pDataResolucao    = parametros.numeroResolucao.selecionado.valor
def pNumeroProcesso   = parametros.numeroProcesso.valor
def pAquisicaoInicial = parametros.aquisicaoInicial.valor
def pAquisicaoFinal   = parametros.aquisicaoFinal.valor
def pGozoInicial      = parametros.gozoInicial.valor
def pGozoFinal        = parametros.gozoFinal.valor
def pRetroativas      = parametros.retroativas.selecionado.valor


// Esquema
esquema = [
  numeroResolucao      : Esquema.caracter,
  dataResolucao        : Esquema.caracter,
  nomePessoa           : Esquema.caracter,
  lotacaoTrabalho      : Esquema.caracter,
  aquisicaoInicial     : Esquema.caracter,
  aquisicaoFinal       : Esquema.caracter,
  gozoInicial          : Esquema.caracter,
  gozoFinal            : Esquema.caracter,
  numeroProcesso       : Esquema.caracter,
  nomeResponsavel      : Esquema.caracter,
  cargoResponsavel     : Esquema.caracter,
  matriculaResponsavel : Esquema.caracter,
  textoTipoFerias      : Esquema.caracter,

]

fonte = Dados.dinamico.v2.novo(esquema)

//Busca dados do Responsável
fonteEntidade = Dados.pessoal.v2.entidade;
dadosEntidade = fonteEntidade.buscaEntidade(
  primeiro: true, 
  campos: "nomeResponsavel, cpfResponsavel")

nomeResponsavel = dadosEntidade.nomeResponsavel

cargoResponsavel = ""
matriculaResponsavel = ""


filtroMatriculas = "pessoa.cpf = '" + dadosEntidade.cpfResponsavel + "' and situacao = 'TRABALHANDO'"

dadosMatriculas = fonteMatriculas.busca(
  criterio: filtroMatriculas,
  campos: "funcionario(cargo(descricao)), codigoMatricula.numero, funcionario.cargoComissionado.descricao")

percorrer (dadosMatriculas) { itemMatriculas ->
  imprimir itemMatriculas
   cargoResponsavel = itemMatriculas.funcionario.cargo.descricao
   matriculaResponsavel =  itemMatriculas.codigoMatricula.numero
}

// Busca dados da matrícula
String filtroMatriculas = "id = ${pFuncionario}"
def dadosMatriculas = fonteMatriculas.busca(
  primeiro: true,
  criterio: filtroMatriculas,
  campos: "id, codigoMatricula(numero), pessoa(nome, ctps, serieCtps)"
)
pessoaNome = dadosMatriculas.pessoa.nome


// Busca lotação vigente na data de início do gozo
def dataGozo = pGozoInicial.formatar('yyyy-MM-dd')
def dadosLotacao = fonteMatriculas.buscaMatriculaLotacaoFisica(
  campos: "lotacaoFisica(descricao), dataInicio, dataFim",
  parametros: ["matriculaId": dadosMatriculas.id]
)

def lotacaoTrabalho = ""
percorrer(dadosLotacao) { itemMatriculas ->
  def inicio = itemMatriculas.dataInicio.formatar("yyyy-MM-dd")
  def fim = itemMatriculas.dataFim.formatar("yyyy-MM-dd")
  
  if (inicio <= dataGozo && (fim == "1800-01-01" || fim >= dataGozo)) {
    lotacaoTrabalho = itemMatriculas.lotacaoFisica.descricao
  }
}
if (pRetroativas == "SIM"){
  textoTipoFerias = "retroativas a"
}else{
  textoTipoFerias = "a partir de"
}


def diasGozo = Datas.diferencaDias(pGozoInicial, pGozoFinal) + 1

// Mapa de dados para o relatório
def dadosRelatorio = [
  numeroResolucao      : pNumeroResolucao,
  dataResolucao        : dataReferenciaExtenso(pDataResolucao,1),
  nomePessoa           : pessoaNome, 
  lotacaoTrabalho      : lotacaoTrabalho,
  aquisicaoInicial     : pAquisicaoInicial.formatar('dd/MM/yyyy'),
  aquisicaoFinal       : pAquisicaoFinal.formatar('dd/MM/yyyy'),
  gozoInicial          : dataReferenciaExtenso(pGozoInicial,1),
  gozoFinal            : dataReferenciaExtenso(pGozoFinal,1),
  numeroProcesso       : pNumeroProcesso,
  nomeResponsavel      : nomeResponsavel,
  cargoResponsavel     : cargoResponsavel,
  matriculaResponsavel : matriculaResponsavel,
  textoTipoFerias      : textoTipoFerias
  
]

imprimir  dadosRelatorio

fonte.inserirLinha(dadosRelatorio)

retornar fonte
_ = importar("utilitarios_folha")
UtilParam = importar('utilitario_parametro')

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
  tituloQuebra            : Esquema.caracter,
  descricaoQuebra         : Esquema.caracter,
]

// Parâmetros de Data de pagamento
pDataPagamentoInicial = parametros.pDataPagamentoInicial.valor?.formatar("yyyy-MM-dd")
pDataPagamentoFinal = parametros.pDataPagamentoFinal.valor?.formatar("yyyy-MM-dd")


// Parâmetros competencia
competenciaParam = parametros.competencia.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam).fim

// FOL-85845: data de referência do histórico da matrícula = último instante da competência
// (mesmo critério do "Relatório de Líquidos da Folha - Dados Histórico": último histórico <= último dia da competência)
vigenciaHistorica = competencia.formatar("yyyy-MM-dd") + "T23:59:59"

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

// Parâmetri de Organogarma
organogramaLista =[]
parametros.organograma.selecionados.each(){ item ->
  organogramaLista << Numeros.numero(item.valor)
}
// Parâmetros de valor de líquidos
liquidoInicial = parametros.liquidoInicial.valor != null ? parametros.liquidoInicial.valor : 0.01
liquidoFinal = parametros.liquidoFinal.valor != null ? parametros.liquidoFinal.valor : 999999999.99

imprimir ""

// Criando String para exibir os tipos de processamento
tiposProcessamento = [
  MENSAL                  : 'Mensal',
  DECIMO_TERCEIRO_SALARIO : '13° Salário',
  RESCISAO                : 'Rescisão',
  FERIAS                  : 'Férias'
]

ListTipoProcessamento = []
tipoProcessamentoSelecao.each() { item ->
  ListTipoProcessamento << tiposProcessamento[item]
  tipoProcessamentoString = ListTipoProcessamento.join(", ")
}
/*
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
} else if (quebra == 'lotacaoFisica') {
ordem = "matricula.lotacoesFisicas.descricao "
} else if (quebra == 'vinculoEmpregaticio') {
ordem = "funcionario.vinculoEmpregaticio.descricao "
}*/ 

// Define as fontes que serão acessadas.
fonte = Dados.dinamico.v2.novo(esquema)
DadosRemuneracoes = Dados.folha.v2.remuneracoes
fonteMatricula = Dados.pessoal.v2.matriculas
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula 
listMatriculas = []

/*
criterioFolha = Criterio.onde('competencia').igual(competencia.formatar("yyyy-MM"))
.e('tipoProcessamento').contidoEm(tipoProcessamentoSelecao)
.e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)
*/
criterioFolha = Criterio.onde('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
.e('competencia').igual(competencia.formatar("yyyy-MM"))
.e('tipoProcessamento').contidoEm(tipoProcessamentoSelecao)
.e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)

// FOL-85845: o filtro de organograma deixa de ser aplicado sobre 'matricula.organograma.id' da remuneração
// (que é sempre o organograma do histórico mais recente da matrícula) e passa a ser aplicado
// sobre o organograma do histórico vigente na competência, após a busca dos históricos (ver laço abaixo).

imprimir "criterioFolha: " + criterioFolha

if (pDataPagamentoInicial) {
  criterioFolha.e('dataPagamento').maiorOuIgualQue(pDataPagamentoInicial, [delimitador: ''])
}

if (pDataPagamentoFinal) {
  criterioFolha.e('dataPagamento').menorOuIgualQue(pDataPagamentoFinal,  [delimitador: ''])
}

/*
if ( contadorMatricula > 0 ){
criterioFolha.e('matricula.id').contidoEm(matriculaSelecao)
}*/
imprimir "criterioFolha 2: " + criterioFolha

def listaFolhas
camposRemuneracao = "competencia, id, valorLiquido, tipoProcessamento, subTipoProcessamento, matricula(id, pessoa(nome, cpf), grupoFuncional(descricao), organograma(id, numero, descricao, configuracao(id, niveis)), contaBancariaPagamento(numero, digito, tipo, agencia(banco(nome), nome)), formaPagamento, codigoMatricula(numero, contrato), funcionario(vinculoEmpregaticio(descricao), recebido(descricaoLotacaoFisicaOrigem), cargo(descricao)))"
//if ( filtroSelecaoAvancada == '' ){
listaFolhas = DadosRemuneracoes.busca(campos: camposRemuneracao, criterio: criterioFolha).findAll() //, ordenacao : ordem
//}else{
//  listaFolhas = DadosRemuneracoes.busca(campos: camposRemuneracao, criterio: criterioFolha, ordenacao : ordem, parametros : ["selecaoAvancada":filtroSelecaoAvancada] ).findAll()
//}


list_Matriculas = listaFolhas.collect{ it.matricula.id }.unique()

// FOL-85845: organograma vigente na competência, por id da matrícula principal
organogramaHistoricoPorMatricula = buscaOrganogramaHistorico(list_Matriculas, vigenciaHistorica)

for (m in list_Matriculas) {
  def folhasMatricula = listaFolhas.findAll{ f -> f.matricula.id == m }
  def matricula = folhasMatricula.find().matricula  

  // FOL-85845: usa o organograma do histórico vigente na competência; sem histórico vigente, mantém o atual
  def organogramaVigente = organogramaHistoricoPorMatricula[matricula.id] ?: matricula.organograma

  if (organogramaLista.size() > 0 && !organogramaLista.any { it == organogramaVigente?.id }) {
    continue
  }

  matriculaOrganogramaid = organogramaVigente?.id
  matriculaId = matricula.id
  vinculoEmpregaticio = matricula.funcionario.vinculoEmpregaticio.descricao
  cargo = matricula.funcionario.cargo.descricao
  grupoFuncionalDescricao = matricula.grupoFuncional.descricao
  matriculaOrganogramaNome = organogramaVigente?.descricao
  matriculaOrganogramaId = organogramaVigente?.id
  objOrganograma = organogramaVigente
  pessoaNome = matricula.pessoa.nome
  pessoaCpf = matricula.pessoa.cpf
  numeroConta = matricula.contaBancariaPagamento.numero
  digitoConta = matricula.contaBancariaPagamento.digito
  formaPagamento = matricula.formaPagamento
  tipoConta = matricula.contaBancariaPagamento.tipo
  banco = matricula.contaBancariaPagamento.agencia.banco.nome
  agencia = matricula.contaBancariaPagamento.agencia.nome
  numMatricula = matricula.codigoMatricula.numero
  contratoMatricula = matricula.codigoMatricula.contrato
  formaPagamento = formaPagamento
  if (formaPagamento == "CREDITO_EM_CONTA") {
    formaPagamento = "CRÉDITO EM CONTA"
  }
  
  
  
  
  folhasMatricula.each { remu ->
    //imprimir "remu: " + remu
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
      competencia: competencia.formatar("MM/yyyy"),
      pessoaNome: pessoaNome,
      pessoaCpf: setNuloParaVazio(pessoaCpf),
      valorLiquido: valorLiquido,
      numeroConta: setNuloParaVazio(numeroConta),
      digitoConta: setNuloParaVazio(digitoConta),
      formaPagamento: setNuloParaVazio(formaPagamento),
      tipoConta: setNuloParaVazio(tipoConta),
      banco: setNuloParaVazio(banco),
      agencia: setNuloParaVazio(agencia),
      grupoFuncional: setNuloParaVazio(grupoFuncionalDescricao),
      matriculaOrganogramaNome: setNuloParaVazio(matriculaOrganogramaNome)
    ]
    fonte.inserirLinha(registro)
  }
}

// FOL-85845: busca, para cada matrícula principal, o organograma do histórico vigente na data informada.
// A fonte historicoMatricula com 'inicioVigencia' devolve a linha (principal ou histórico) cuja vigência
// [inicioVigencia, fimVigencia] contém a data. Quando a linha vigente é um histórico, o 'id' retornado é o do
// histórico e a matrícula principal vem em 'origem.id'; quando é a própria principal, 'origem' é nulo.
// Por isso são feitas duas consultas (principal e históricos), em lotes, sem usar operador OU no critério.
def buscaOrganogramaHistorico(List idsMatriculas, String vigencia) {
  def resultado = [:]
  def camposHistorico = "id, origem(id), organograma(id, numero, descricao)"

  idsMatriculas.collate(500).each { lote ->
    // Linhas principais vigentes na data
    fonteHistoricoMatricula.buscaHistoricoMatricula(campos: camposHistorico,
                                  criterio: Criterio.onde('id').contidoEm(lote),
                                  parametros: ["inicioVigencia": vigencia]).each { h ->
      if (h.origem?.id == null) {
        resultado[h.id] = h.organograma
      }
    }

    // Linhas de histórico vigentes na data
    fonteHistoricoMatricula.buscaHistoricoMatricula(campos: camposHistorico,
                                  criterio: Criterio.onde('origem.id').contidoEm(lote),
                                  parametros: ["inicioVigencia": vigencia]).each { h ->
      if (h.origem?.id != null) {
        resultado[h.origem.id] = h.organograma
      }
    }
  }

  return resultado
}

def buscaEventosDaFolha(long folhaid) {
  def proventos = 0
  def descontos = 0
  def liquido = 0
  camposRemuneracoesEventos = "replicado, valorCalculado, tipo"
  DadosRemuneracoes.buscaEventosDaFolha(campos: camposRemuneracoesEventos, parametros:[ "idFolha": folhaid ]).each() { eve ->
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
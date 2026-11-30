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
  descricaoQuebra		  : Esquema.caracter,
]

// Parâmetro Histórico
pHistorico = parametros.pHistorico.selecionado.valor

// Parâmetros competencia
competenciaParam = parametros.competencia.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam).fim

competenciaInicioHistorico = competencia.formatar("yyyy-MM-dd")
competenciaInicioHistorico = competenciaInicioHistorico.toString() + "T00:00:00.000"

imprimir "competenciaInicioHistorico: " + competenciaInicioHistorico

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

// Parâmetro de Organograma
organogramaSelecao = []
parametros.organograma.selecionados.each() { item ->
  organogramaSelecao << item.valor
}

// Parâmetro de Grupo Funcional
grupoFuncionalSelecao = []
parametros.grupoFuncional.selecionados.each() { item ->
  imprimir item.valor
  grupoFuncionalSelecao << item.valor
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

// Parâmetros de valor de líquidos
liquidoInicial = parametros.liquidoInicial.valor ? parametros.liquidoInicial.valor : 0.01
liquidoFinal = parametros.liquidoFinal.valor ? parametros.liquidoFinal.valor : 999999999.99

//Parâmetro de situações de matrículas para gerar no relatório
def situacoesMatricula = parametros.situacoesMatricula.selecionados
boolean possuiFiltroSituacoes = situacoesMatricula.size() > 0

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
} /*else if (quebra == 'lotacaoFisica') {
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

criterioFolha = Criterio.onde('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
.e('competencia').igual(competencia.formatar("yyyy-MM"))
.e('tipoProcessamento').contidoEm(tipoProcessamentoSelecao)
.e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)

if (parametros.formaPagamento.selecionados.size() > 0) {
  criterioFolha.e('matricula.formaPagamento').contidoEm(formaPagamento2)
}

if ( contadorMatricula > 0 ){
  criterioFolha.e('matricula.id').contidoEm(matriculaSelecao)
}
imprimir "criterioFolha: " + criterioFolha

def listaFolhas
camposRemuneracao = "competencia, id, valorLiquido, tipoProcessamento, subTipoProcessamento, matricula(id, pessoa(nome, cpf), grupoFuncional(descricao), organograma(id, numero, descricao, configuracao(id, niveis)), contaBancariaPagamento(numero, digito, tipo, agencia(banco(nome), nome)), formaPagamento, codigoMatricula(numero, contrato), funcionario(vinculoEmpregaticio(descricao), recebido(descricaoLotacaoFisicaOrigem), cargo(descricao)))"
if ( filtroSelecaoAvancada == '' ){
  listaFolhas = DadosRemuneracoes.busca(campos: camposRemuneracao, criterio: criterioFolha, ordenacao : ordem).findAll()
}else{
  listaFolhas = DadosRemuneracoes.busca(campos: camposRemuneracao, criterio: criterioFolha, ordenacao : ordem, parametros : ["selecaoAvancada":filtroSelecaoAvancada] ).findAll()
}


list_Matriculas = listaFolhas.collect{ it.matricula.id }.unique()

for (m in list_Matriculas) {
  def folhasMatricula = listaFolhas.findAll{ f -> f.matricula.id == m }
  def matricula = folhasMatricula.find().matricula 
  vinculoEmpregaticio = matricula.funcionario.vinculoEmpregaticio.descricao
  cargo = matricula.funcionario.cargo.descricao
  matriculaOrganogramaid = matricula.organograma.id
  matriculaId = matricula.id
  grupoFuncionalDescricao = matricula.grupoFuncional.descricao
  matriculaOrganogramaNome = matricula.organograma.descricao
  objOrganograma = matricula.organograma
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
  
  // -------------------------- Dados históricos da matricula --------------------------
  if (pHistorico == "SIM"){
    camposHist = "situacao, id, funcionario(classeReferencia(classe, referencia), nivelSalarial(descricao), cargo(descricao), vinculoEmpregaticio(descricao)), grupoFuncional(descricao), organograma(id, numero, descricao, configuracao(id, niveis))" 
    def criterioHistorico = "(origem.id in ($matriculaId) or id in ($matriculaId)) and inicioVigencia <= \"$competenciaInicioHistorico\""
    def objeto = fonteHistoricoMatricula.buscaHistoricoMatricula(campos: camposHist, criterio: criterioHistorico, ordenacao: "inicioVigencia desc" ,primeiro: true, parametros: [limit: 1])
    
    if (objeto.size() > 0) {
      matriculaId = objeto.id
      matriculaOrganogramaNome = objeto.organograma.numero + ' - ' + objeto.organograma.descricao
      matriculaOrganogramaid = objeto.organograma.id
      objOrganograma = objeto.organograma
      grupoFuncionalDescricao = objeto.grupoFuncional.descricao
      vinculoEmpregaticio = objeto.funcionario.vinculoEmpregaticio.descricao
      cargo = objeto.funcionario.cargo.descricao
    }
    imprimir objeto
  }
  
  quebraCampo = ""
  descricaoQuebra = ""
  if(quebra == 'grupoFuncional') {
    quebraCampo = grupoFuncionalDescricao
    descricaoQuebra = "Grupo funcional"
  } else if(quebra == 'organogramaNivel3') {
    quebraCampo = matriculaOrganogramaNome
    descricaoQuebra = "Estrutura organizacional"
  } else if (quebra == 'vinculoEmpregaticio') {
    quebraCampo = vinculoEmpregaticio
    descricaoQuebra = "Vinculo Empregatício"    
  } else if (quebra == 'lotacaoFisica') {
    fonteMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros:["matriculaId":matriculaId]).each{ itemLotacao ->      	
      quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
    }  
    descricaoQuebra = "Lotação Física Principal"    
  } else if (quebra == 'cargo') {
    quebraCampo = cargo
    descricaoQuebra = "Cargo"
    
  } else if(quebra == 'secretaria') {
    secretaria = UtilParam.retornaDescricaoQuebraSecretaria(objOrganograma)
    if(secretaria){
      quebraCampo = secretaria.substring(11)
    }
    quebraCampo
    descricaoQuebra = "Secretaria"
  }
  //imprimir quebraCampo
  
  if ( possuiFiltroSituacoes ){
    if ( ! _.isSituacaoParametro(matriculaId, situacoesMatricula, _.competenciaParaData(folhasMatricula.competencia) ) ) continue;
  }
  
  
  if(parametros.organograma.selecionados.size() > 0) {
    if(!organogramaSelecao.contains(matriculaOrganogramaid.toString())) {
      continue
    }
  }
  
  if(parametros.grupoFuncional.selecionados.size() > 0) {
    if(!grupoFuncionalSelecao.contains(grupoFuncionalDescricao)) {
      imprimir grupoFuncionalDescricao
      continue
    }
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
      matriculaOrganogramaNome: setNuloParaVazio(matriculaOrganogramaNome),
      tituloQuebra: setNuloParaVazio(quebraCampo),
      descricaoQuebra: descricaoQuebra
    ]
    fonte.inserirLinha(registro)
  }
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
_ = importar("utilitarios_folha")
UtilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula')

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

// Parâmetros competencia
competenciaParam = parametros.competencia.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam).fim
competenciaLocalDate = competencia.formatar("yyyy-MM-dd") + 'T00:00:00.000'

// Parâmetros de Data de pagamento
pDataPagamentoInicial = parametros.pDataPagamentoInicial.valor?.formatar("yyyy-MM-dd")
pDataPagamentoFinal = parametros.pDataPagamentoFinal.valor?.formatar("yyyy-MM-dd")

// Parâmetro de eventos de réplica
exibeEventoFerias = parametros.exibeEventoFerias.selecionado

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

param = [selecaoAvancada: filtroSelecaoAvancada]

if (filtroSelecaoAvancada) { 
  param << [vigenciaHistoricaSelecao: competenciaLocalDate]
}

// Parâmetro de Matrículas
matriculaSelecao = parametros.matriculaSelecao.selecionados.collect{ it.toString().toInteger() }
contadorMatricula = parametros.matriculaSelecao.selecionados.size()
pHistorico = parametros.pHistorico.selecionado?.valor

// Parâmetro de Tipo de pagamento
formaPagamento2 = []
contadorTipoPagamento = 0
parametros.formaPagamento.selecionados.each() { item ->
  contadorTipoPagamento++
    formaPagamento2 << item.valor
}


pBanco = parametros.pBanco.selecionados?.valor.collect { it.toLong() }





// Parâmetros de valor de líquidos
liquidoInicial = parametros.liquidoInicial.valor != null ? parametros.liquidoInicial.valor : 0.01
liquidoFinal = parametros.liquidoFinal.valor != null ? parametros.liquidoFinal.valor : 999999999.99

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

// ----------------- Ordenações e Quebras -----------------
ordenar = parametros.ordem.selecionado?.valor
quebra = parametros.quebra.selecionado?.valor

// Define as fontes que serão acessadas.
fonte = Dados.dinamico.v2.novo(esquema)
DadosRemuneracoes = Dados.folha.v2.remuneracoes
fonteMatricula = Dados.pessoal.v2.matriculas
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula 
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
registro = []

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

if (pDataPagamentoInicial) {
  criterioFolha.e('dataPagamento').maiorOuIgualQue(pDataPagamentoInicial, [delimitador: ''])
}

if (pDataPagamentoFinal) {
  criterioFolha.e('dataPagamento').menorOuIgualQue(pDataPagamentoFinal,  [delimitador: ''])
}

imprimir "criterioFolha: " + criterioFolha

//def listaFolhas
camposRemuneracao = "competencia, id, valorLiquido, tipoProcessamento, subTipoProcessamento, matricula(id, pessoa(id, nome, cpf), grupoFuncional(descricao), organograma(id, numero, descricao, configuracao(id, niveis)), contaBancariaPagamento(numero, digito, tipo, agencia(banco(id,numeroBanco, nome), numero, nome)), formaPagamento, codigoMatricula(numero, contrato), funcionario(vinculoEmpregaticio(descricao), cargo(descricao)))"
listaFolhas = DadosRemuneracoes.busca(campos: camposRemuneracao, criterio: criterioFolha, parametros: param ).groupBy{ it.matricula.id }

if (pHistorico == "SIM") {
  listIdsMatriculas = listaFolhas.keySet()
  camposMatricula = "id, origem(id), pessoa(id, nome, cpf), grupoFuncional(descricao), organograma(id, numero, descricao, configuracao(id, niveis)), contaBancariaPagamento(numero, digito, tipo, agencia(banco(id,numeroBanco, nome), numero, nome)), formaPagamento, codigoMatricula(numero, contrato), funcionario(vinculoEmpregaticio(descricao), cargo(descricao))"
  mapMatriculasHistoricas = histMatricula.getMapHistoricos(listIdsMatriculas, competenciaLocalDate, camposMatricula)
}
listIdsFolhas = listaFolhas.values().id.flatten().unique()


mapaEventosDaFolha = [:]

listIdsFolhas.collate(50).each { listIds -> 
  buscaEventosDaFolha(listIds)
}

listaFolhas.each { matriculaId, folhasMatricula ->
  
  if (pHistorico == "SIM" && mapMatriculasHistoricas && mapMatriculasHistoricas[matriculaId]) {
    matricula = mapMatriculasHistoricas[matriculaId]
  } else {
    matricula = folhasMatricula[0].matricula  
  }

  
  //imprimir matricula
  
  matriculaOrganogramaid = matricula.organograma.id

  vinculoEmpregaticio = matricula.funcionario.vinculoEmpregaticio.descricao
  cargo = matricula.funcionario.cargo.descricao
  grupoFuncionalDescricao = matricula.grupoFuncional.descricao
  matriculaOrganogramaNome = matricula.organograma.descricao
  matriculaOrganogramaNumero = matricula.organograma.numero
  objOrganograma = matricula.organograma
  nomeSocial = getNomeSocial(matricula.pessoa.id)
  pessoaNome = matricula.pessoa.nome
  pessoaCpf = matricula.pessoa.cpf
  numeroConta = matricula.contaBancariaPagamento.numero
  digitoConta = matricula.contaBancariaPagamento.digito
  formaPagamento = matricula.formaPagamento
  tipoConta = matricula.contaBancariaPagamento.tipo
  banco = "$matricula.contaBancariaPagamento.agencia.banco.numeroBanco / $matricula.contaBancariaPagamento.agencia.banco.nome"
  bancoId = matricula.contaBancariaPagamento.agencia.banco.id
  agencia = "$matricula.contaBancariaPagamento.agencia.numero / $matricula.contaBancariaPagamento.agencia.nome"
  numMatricula = matricula.codigoMatricula.numero
  contratoMatricula = matricula.codigoMatricula.contrato
  formaPagamento = formaPagamento
  if (formaPagamento == "CREDITO_EM_CONTA") {
    formaPagamento = "CRÉDITO EM CONTA"
  }
  
  
  if (pBanco && !(pBanco.contains(bancoId))) {
    return
  }
  
  
  quebraCampo = ""
  descricaoQuebra = ""
  if (quebra == 'grupoFuncional') {
    quebraCampo = grupoFuncionalDescricao
    descricaoQuebra = "Grupo funcional"
  } else if(quebra == 'organogramaNivel3') {
    quebraCampo = matriculaOrganogramaNumero + " - " + matriculaOrganogramaNome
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
    
  } else if (quebra == 'secretaria') {
    secretaria = UtilParam.retornaDescricaoQuebraSecretaria(objOrganograma)
    if (secretaria) {
      quebraCampo = secretaria.substring(11)
    }
    quebraCampo
    descricaoQuebra = "Secretaria"
  } else if (quebra == 'banco') {
    quebraCampo = banco
    descricaoQuebra = "Banco"
  } else if (quebra == 'agencia') {
    if (agencia && banco) {
      quebraCampo = agencia + " - " + banco
    } else {
      quebraCampo = agencia
    }
    
    descricaoQuebra = "Agência"
  }
  
  
  folhasMatricula.each { remu ->
    //imprimir "remu: " + remu
    folhaid = remu.id
    Matriculaid = matricula.id
    def proventos = 0
    def descontos = 0
    def valorLiquido = 0
    valorLiquido += mapaEventosDaFolha[folhaid]?.valor?:0 
    
    registro << [
      numMatricula: numMatricula,
      contratoMatricula: contratoMatricula,
      tipoProcessamento: setNuloParaVazio(tipoProcessamentoString),
      competencia: competencia.formatar("MM/yyyy"),
      pessoaNome: nomeSocial.toUpperCase() ?: pessoaNome.toUpperCase(),
      pessoaCpf: formataCpfCnpj(pessoaCpf),
      valorLiquido: valorLiquido,
      numeroConta: setNuloParaVazio(numeroConta),
      digitoConta: setNuloParaVazio(digitoConta),
      formaPagamento: setNuloParaVazio(formaPagamento),
      tipoConta: setNuloParaVazio(tipoConta),
      banco: setNuloParaVazio(banco),
      agencia: setNuloParaVazio(agencia),
      grupoFuncional: setNuloParaVazio(grupoFuncionalDescricao),
      matriculaOrganogramaNome: setNuloParaVazio(matriculaOrganogramaNome),
      matriculaOrganogramaNumero: setNuloParaVazio(matriculaOrganogramaNumero),
      tituloQuebra: setNuloParaVazio(quebraCampo),
      descricaoQuebra: descricaoQuebra
    ]
    //fonte.inserirLinha(registro)
  }
}

if (ordenar == "codigo") {
  registro = registro.sort { a, b -> a.tituloQuebra <=> b.tituloQuebra ?: a.numMatricula <=> b.numMatricula}
} else {
  registro = registro.sort { a, b -> a.tituloQuebra <=> b.tituloQuebra ?: a.pessoaNome <=> b.pessoaNome}
}

registro.each { 
  fonte.inserirLinha(it)
}

def buscaEventosDaFolha(folhasIds) {
  DadosRemuneracoes.buscaEventosDeFolhas(campos: "folhaId, replicado, valorCalculado, tipo", parametros:[folhasIds: folhasIds.join(',') ]).each { eve ->
    def proventos = 0
    def descontos = 0
   
    if (exibeEventoFerias.toString() == "NAO" && eve.replicado) {
      return
    }
      if (eve.tipo == 'VENCIMENTO') {
        proventos += eve.valorCalculado
      }
      if (eve.tipo == 'DESCONTO') {
        descontos += eve.valorCalculado
      }
    liquido = proventos - descontos
    if (!mapaEventosDaFolha[eve.folhaId]) {
      mapaEventosDaFolha[eve.folhaId] = [
        valor: liquido
      ]
    } else {
      mapaEventosDaFolha[eve.folhaId].valor += liquido
    }
  }
}

def formataCpfCnpj(pCpfCnpj){
  if (pCpfCnpj.length() == 11) {
    return pCpfCnpj.substring(0, 3) + '.' + pCpfCnpj.substring(3, 6) + '.' + pCpfCnpj.substring(6, 9) + '-' + pCpfCnpj.substring(9, 11)
  } else if (pCpfCnpj.length() == 14) {
    return pCpfCnpj.substring(0, 2) + '.' + pCpfCnpj.substring(2, 5) + '.' + pCpfCnpj.substring(5, 8) + '/' + pCpfCnpj.substring(8, 12) + '-' + pCpfCnpj.substring(12, 14)
  }
  return ""
}

def setNuloParaVazio(value) {
  if ( value == null ) return ''
  return value
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

retornar fonte
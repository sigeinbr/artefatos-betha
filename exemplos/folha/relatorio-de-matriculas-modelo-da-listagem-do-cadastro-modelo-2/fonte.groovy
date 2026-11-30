UtilParam = importar('utilitario_parametro')

esquema = [
  idBancoMatricula			: Esquema.inteiro,
  codigoMatricula			: Esquema.caracter,
  contratoMatricula			: Esquema.caracter,
  nomeMatricula				: Esquema.caracter,
  cargoMatricula			: Esquema.caracter,
  unidadePagamento			: Esquema.caracter,
  salarioContratual			: Esquema.numero,
  horasMes					: Esquema.numero,
  numeroFilhoMatricula		: Esquema.inteiro,
  situacaoMatricula			: Esquema.caracter,
  dataAdmissao				: Esquema.caracter,
  ultimoSalarioLiquido		: Esquema.numero,
  imprimirRendimentoMensal	: Esquema.caracter,
  dependenteIrrf			: Esquema.caracter,
  vinculoEmpregaticio		: Esquema.caracter
]

// -------------------------- Fontes de Dados -----------------------
fonte = Dados.dinamico.v2.novo(esquema)
fonteRemuneracoes = Dados.folha.v2.remuneracoes
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula

// -------------------------- Parâmetro de Vigência -----------------------
def formatarFimVigencia() {
  competencia = Datas.hoje()  
  DATA = competencia.formatar('yyyy-MM-dd')
  T = "T"
  HORA = "00:00:00"
  return DATA + T + HORA
}

// -------------------------- Parâmetro Seleção Avançada ----------------------
filtroSelecaoAvancada = ''
if (parametros.selecaoAvancada.valor != null) {
  selecaoAvancada = ("" + parametros.selecaoAvancada.valor).substituir("[", "").substituir("]", "").split(",")
  imprimir "selecaoAvancada: " + selecaoAvancada
  selecaoId = ("" + selecaoAvancada).substituir("[", "").substituir("]", "")
  filtroSelecaoAvancada = "id in ($selecaoId)"
  imprimir "filtroSelecaoAvancada: "+filtroSelecaoAvancada
} else {
  suspender "É obrigatório informar uma seleção avançada para gerar o relatório de listagem das matrículas"
}

// -------------------------- Validando a Seleção Avançada --------------------------
fonteSelecaoAvancada = Dados.pessoal.v2.selecaoAvancada
dadosSelecaoAvancada = fonteSelecaoAvancada.buscaSelecaoAvancada(criterio: filtroSelecaoAvancada,campos: "id")
if (dadosSelecaoAvancada.size() <= 0) {
  suspender "A seleção avançada não existe ou já foi removida do sistema. Caso a seleção tenha origem na listagem das matrículas, trata-se de uma seleção temporária, que é removida após a execução do relatório. Verifique o parâmetro informado e tente novamente"
}

// -------------------------- Inicio do percorrer  -----------------------
contadorDependenteIrrf = 0
listaHistoricoMatricula = []
camposHistoricoMatricula = "id, situacao, tipo, rendimentoMensal, dataInicioContrato, isConselheiroTutelar, origem(id), grupoFuncional(descricao), pessoa(nome, id), codigoMatricula(numero, contrato), organograma(configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso), id, numero, nivel, descricao), conselheiroTutelar(vinculoEmpregaticio(descricao), cargo(descricao), unidadePagamento, quantidadeHorasMes), funcionario(vinculoEmpregaticio(descricao), cargo(descricao), unidadePagamento, quantidadeHorasMes)"
fonteHistoricoMatricula.buscaHistoricoMatricula(campos: camposHistoricoMatricula, parametros: ["selecaoAvancada": filtroSelecaoAvancada, "inicioVigencia": formatarFimVigencia()], ordenacao: "pessoa.nome asc, codigoMatricula.numero asc, codigoMatricula.contrato asc").each { historico ->
  listaHistoricoMatricula << historico
}

listaHistoricoMatricula.unique { a, b -> a.codigoMatricula.numero <=> b.codigoMatricula.numero ?: a.codigoMatricula.contrato <=> b.codigoMatricula.contrato }
for (historicoMatricula in listaHistoricoMatricula) {
  def vinculoEmpregaticioMatricula = ""
  if (historicoMatricula.tipo == "FUNCIONARIO") {
    if (!historicoMatricula.isConselheiroTutelar) {
      vinculoEmpregaticioMatricula = historicoMatricula?.funcionario?.vinculoEmpregaticio?.descricao
    } else {
      vinculoEmpregaticioMatricula = historicoMatricula?.conselheiroTutelar?.vinculoEmpregaticio?.descricao
    }
  } else if (historicoMatricula.tipo == "APOSENTADO") {
    vinculoEmpregaticioMatricula = "Aposentado"
  } else if (historicoMatricula.tipo == "PENSIONISTA") {
    vinculoEmpregaticioMatricula = "Pensionista"
  } else if (historicoMatricula.tipo == "ESTAGIARIO") {
    vinculoEmpregaticioMatricula = "Estagiário"
  } else if (historicoMatricula.tipo == "AUTONOMO") {
    vinculoEmpregaticioMatricula = "Autônomo"
  }
  
  fonte.inserirLinha(
    idBancoMatricula			: historicoMatricula.id,
    codigoMatricula				: historicoMatricula.codigoMatricula.numero.toString(),
    contratoMatricula			: historicoMatricula.codigoMatricula.contrato.toString(),
    nomeMatricula				: historicoMatricula.pessoa.nome,
    cargoMatricula				: descricaoCargoMatricula(historicoMatricula),
    unidadePagamento			: tratarUnidadePagamento(historicoMatricula),
    salarioContratual			: historicoMatricula.rendimentoMensal,
    horasMes					: quantidadeHorasMes(historicoMatricula),
    numeroFilhoMatricula		: quantidadeFilhoMatricula(historicoMatricula),
    situacaoMatricula			: tratarSituacaoFuncionario(historicoMatricula),
    dataAdmissao				: historicoMatricula.dataInicioContrato.formatar('dd/MM/yyyy'),
    ultimoSalarioLiquido		: buscaUltimoSalarioLiquido(historicoMatricula),
    imprimirRendimentoMensal	: "SIM",
    dependenteIrrf				: (contadorDependenteIrrf).toString(),
    vinculoEmpregaticio			: vinculoEmpregaticioMatricula
  )
}

def descricaoCargoMatricula(historicoMatricula) {
  if (historicoMatricula.tipo != "FUNCIONARIO" && historicoMatricula.tipo != "ESTAGIARIO") { return "" }
  
  if (historicoMatricula.tipo.equals("ESTAGIARIO")) {
    return historicoMatricula.estagiario.cargo.descricao
  }
  
  if (historicoMatricula.isConselheiroTutelar) { 
    return historicoMatricula.conselheiroTutelar.cargo.descricao
  } else {
    return historicoMatricula.funcionario.cargo.descricao
  }
}

def quantidadeHorasMes(historicoMatricula) {
  if (historicoMatricula.tipo != "FUNCIONARIO" && historicoMatricula.tipo != "ESTAGIARIO") { return 0 }
  
  if (historicoMatricula.tipo.equals("ESTAGIARIO")) {
    return historicoMatricula.estagiario.quantidadeHorasMes
  }
  
  if (historicoMatricula.isConselheiroTutelar) { 
    return historicoMatricula.conselheiroTutelar.quantidadeHorasMes
  } else {
    return historicoMatricula.funcionario.quantidadeHorasMes
  }
}

def quantidadeFilhoMatricula(matricula) {
  cont = 0
  contadorDependenteIrrf = 0
  fontePessoaFisica.buscaDependente(campos: "grau, irrf", parametros: ["pessoaFisicaId": matricula.pessoa.id]).each { itemPessoaFisica ->
    if (itemPessoaFisica.grau == "FILHO") {
      cont++;
    }
    if (itemPessoaFisica.irrf) {
      contadorDependenteIrrf++;
    }
  }
  return cont
}

def buscaUltimoSalarioLiquido(hisMatricula) {
  ultimoSalario = 0.00
  filtroRemuneracoes = Criterio.onde('competencia').menorOuIgualQue(competencia.formatar('yyyy-MM'))
  if (hisMatricula.origem.id > 0) {
    filtroRemuneracoes.e('matricula.id').igual(hisMatricula.origem.id)
  } else {
    filtroRemuneracoes.e('matricula.id').igual(hisMatricula.id)
  }
  filtroRemuneracoes.e('tipoProcessamento').igual('MENSAL').e('subTipoProcessamento').igual("INTEGRAL")
  fonteRemuneracoes.busca(ordenacao: 'competencia asc', criterio: filtroRemuneracoes, campos: "competencia, valorLiquido").each { itemRemuneracoes ->
    ultimoSalario = itemRemuneracoes.valorLiquido
  }
  return ultimoSalario
}

def tratarUnidadePagamento(historicoMatricula) {
  if (historicoMatricula.tipo.equals("APOSENTADO") || historicoMatricula.tipo.equals("PENSIONISTA")) { return "" }
  
  def unidadePgtoHistMat
  if (historicoMatricula.tipo.equals("ESTAGIARIO")) {
    return historicoMatricula.estagiario.unidadePagamento
  }
  if (historicoMatricula.tipo.equals("AUTONOMO")) {
    return historicoMatricula.autonomo.unidadePagamento
  }
  if (historicoMatricula.isConselheiroTutelar) {
    unidadePgtoHistMat = historicoMatricula.conselheiroTutelar.unidadePagamento
  } else {
    unidadePgtoHistMat = historicoMatricula.funcionario.unidadePagamento
  }
  
  unidadePagamento = [
    'MENSALISTA'   : 'Mensalista',
    'QUINZENALISTA': 'Quinzenalista',
    'SEMANALISTA'  : 'Semanalista',
    'DIARISTA'     : 'Diarista',
    'HORISTA'      : 'Horista',
    'TAREFEIRO'    : 'Tarefeiro',
    'OUTROS'       : 'Outros',
  ]
  return unidadePagamento[unidadePgtoHistMat] ? unidadePagamento[unidadePgtoHistMat] : ''
}

def tratarSituacaoFuncionario(historicoMatricula) {
  def situacao = historicoMatricula.situacao

  situacaoMap = [
    'AFASTADO'   		 : 'Afastado',
    'APOSENTADO' 		 : 'Aposentado',
    'BENEFICIO_SUSPENSO' : 'Ben. suspenso',
    'CEDIDO'     		 : 'Cedido',
    'CESSADO'     		 : 'Cessado',
    'DEMITIDO'   		 : 'Demitido',
    'INATIVO'   		 : 'Inativo',
    'FALTA'      		 : 'Falta',
    'FERIAS'      		 : 'Em férias',
    'PENSIONISTA'		 : 'Pensionista',
    'SEM_VINCULO'		 : 'Trab. sem vínculo',
    'SUSPENSO'   		 : 'Suspenso',
    'EM_SERVICO'		 : 'Em serviço',
    'TRABALHANDO'		 : 'Trabalhando',
  ]
  return situacaoMap[situacao] ? situacaoMap[situacao] : ''
}

retornar fonte
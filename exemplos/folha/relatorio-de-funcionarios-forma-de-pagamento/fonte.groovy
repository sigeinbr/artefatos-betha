UtilParam = importar('utilitario_parametro')
utils = importar('dirf_utils')

esquema = [
  
  idBancoFuncionario      : Esquema.inteiro,
  formaPagamento          : Esquema.caracter,
  codigoFuncionario       : Esquema.caracter,
  contratoFuncionario     : Esquema.caracter,
  nomeFuncionario         : Esquema.caracter,
  cpf                     : Esquema.caracter,
  cargoFuncionario        : Esquema.caracter,
  unidadePagamento        : Esquema.caracter,
  salarioContratual       : Esquema.numero,
  horasMes                : Esquema.numero,
  numeroFilhoMatricula    : Esquema.inteiro,
  situacaoMatricula       : Esquema.caracter,
  dataAdmissao            : Esquema.caracter,
  ultimoSalarioLiquido    : Esquema.numero,
  imprimirRendimentoMensal: Esquema.caracter,
  imprimirLiquido         : Esquema.caracter,
  quebra                  : Esquema.caracter,
  dependenteIrrf          : Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula
dadosMatricula = Dados.pessoal.v2.matriculas
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteRemuneracoes = Dados.folha.v2.remuneracoes

pHistorico = parametros.pHistorico.selecionado
competenciaParam = parametros.dataEmissao.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam)
competenciaFim = UtilParam.retornaInicioFimMes(competenciaParam).fim

ordem = parametros.ordem.selecionado != null ? (parametros.ordem.selecionado).toString() : 'id'

// -------------------------- Parâmetro de Formas de Pagamento -----------------------
contadorformaPagSelecao = 0
formaPagSelecao = []
percorrer(parametros.formaPagSelecao.selecionados) {
  formaPagSelecao << item.valor
  contadorformaPagSelecao++
    }
if (contadorformaPagSelecao == 0) {
  formaPagSelecao = nulo
}

// -------------------------- Parâmetro de Formas de Pagamento -----------------------
contadorSituacao = 0
situacaoMatricula = []
percorrer(parametros.situacao.selecionados) {
  situacaoMatricula << item.valor
  contadorSituacao++
    }
if (contadorSituacao == 0) {
  situacaoMatricula = nulo
}

// -------------------------- Parâmetro de Matrículas -----------------------
contadormatriculaSelecao = 0
matriculaSelecao = []
percorrer(parametros.matriculaSelecao.selecionados) {
  matriculaSelecao << item.valor
  contadormatriculaSelecao++
    }
if (contadormatriculaSelecao == 0) {
  matriculaSelecao = nulo
}

// -------------------------- Parâmetro de Seleção Avançada -----------------------
contador = 0
filtroSelecaoAvancada = ''
percorrer(parametros.selecaoAvancada.selecionados) {
  contador++
    }
if (contador > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
} else {
  filtroSelecaoAvancada = ''
}

tipoCargo = parametros.tipoCargo.selecionado
classificacaoCargo = (parametros.classificacaoCargo.selecionado)
imprimirRendimentoMensal = parametros.imprimirRendimentoMensal.selecionado
imprimirLiquido = parametros.imprimirLiquido.selecionado
quebraParam = (parametros.quebra.selecionado)
ordemQuebra = (parametros.ordemQuebra.selecionado)
contadorDependenteIrrf = 0
quebraDescricao = ""

if (ordemQuebra != null && quebraParam != null) {
  ordem = ordemQuebra.toString() + ", " + ordem
}

if ("ESTRUTURA_ORGANIZACIONAL" == quebraParam.toString()) {
  ordem = 'organograma.descricao, ' + ordem
} else if ("GRUPO_FUNCIONAL" == quebraParam.toString()) {
  ordem = 'grupoFuncional.descricao, ' + ordem
} else if ('SECRETARIA' == quebraParam.toString()) {
  ordem = "organograma.nivel, organograma.descricao, " + ordem
}

ordenacaoHistoricoMatricula = ordem + " asc"
listaHistoricoMatricula = []
listaDadosMatricula = []

diaParaConsiderar = parametros.diaParaConsiderar.selecionado.toString()
if (diaParaConsiderar.equals("primeiroDia")) {
  inicioVigencia = formatarInicioVigencia()
} else {
  inicioVigencia = formatarFimVigencia()
}

def criterioBase = Criterio.onde('formaPagamento').contidoEm(formaPagSelecao)
.e('tipo').igual('FUNCIONARIO')
.e(Criterio.grupo(Criterio.onde('id').contidoEm(matriculaSelecao, [delimitador: ''])
                  .ou('origem.id').contidoEm(matriculaSelecao, [delimitador: ''])))

def criterioSituacao = null
if (situacaoMatricula) {
  def subCriterios = []
  def situacoesLimpa = situacaoMatricula.collect { it.toString().trim() }
  
  situacoesLimpa.each { s ->
    if (s == 'TRABALHANDO') {
      subCriterios << Criterio.grupo(Criterio.onde('situacao').igual('TRABALHANDO').ou('rescisao.data').maiorQue(competenciaFim, [formatacao: 'data']))
    } else if (s == 'DEMITIDO') {
      subCriterios << Criterio.grupo(Criterio.onde('situacao').igual('DEMITIDO').ou('rescisao.data').menorOuIgualQue(competenciaFim, [formatacao: 'data']))
    } else {
      subCriterios << Criterio.onde('situacao').igual(s)
    }
  }
  
  if (!subCriterios.isEmpty()) {
    criterioSituacao = subCriterios.inject(null) { acc, c ->
      if (acc == null) {
        return c
      } else {
        return acc.ou(c)
      }
    }
  }
}

if(criterioSituacao != null){
  criterioFiltro = criterioBase.e(criterioSituacao)
} else {
  criterioFiltro = criterioBase
}


camposHistoricoMatricula = "grupoFuncional(descricao), id, formaPagamento, inicioVigencia, codigoMatricula(numero, contrato), pessoa(nome, cpf, id, quantidadeDependentesIrrf), funcionario(cargo(tipo(id, descricao), descricao), quantidadeHorasMes, unidadePagamento), conselheiroTutelar(cargo(descricao), quantidadeHorasMes, unidadePagamento), rendimentoMensal, estagiario(quantidadeHorasMes), situacao, dataInicioContrato, organograma(configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos,separador), id, descricao, emUso), numero, id, nivel, descricao), origem(id)"

camposMatricula = "grupoFuncional(descricao), organograma(configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos,separador), id, descricao, emUso), numero, id, nivel, descricao), id, codigoMatricula(numero, contrato), pessoa(nome, cpf, id, quantidadeDependentesIrrf), dataInicioContrato, funcionario(vinculoEmpregaticio(descricao), cargo(tipo(id, descricao), descricao), unidadePagamento, quantidadeHorasMes), formaPagamento, inicioVigencia, conselheiroTutelar(cargo(descricao), quantidadeHorasMes, unidadePagamento), rendimentoMensal, estagiario(quantidadeHorasMes), situacao, id, origem(id)"


if(pHistorico.toString() == "SIM"){
  
  fonteHistoricoMatricula.buscaHistoricoMatricula(
    criterio: criterioFiltro, 
    parametros: ["selecaoAvancada": filtroSelecaoAvancada, "inicioVigencia": inicioVigencia], 
    ordenacao: ordenacaoHistoricoMatricula, 
    campos: camposHistoricoMatricula).each { historico ->
    
    //listaHistoricoMatricula << historico
    listaDadosMatricula << historico
  }
  
}else{
  imprimir "criterioFiltro" + criterioFiltro
  dadosMatricula.busca(criterio: criterioFiltro, 
                       parametros: ["selecaoAvancada": filtroSelecaoAvancada, "inicioVigencia": inicioVigencia], 
                       ordenacao: ordenacaoHistoricoMatricula, 
                       campos: camposMatricula).each{ matricula ->
    
    listaDadosMatricula << matricula
  }
}


//terminar aqui


if (ordem == 'codigoMatricula.numero') {
  listaDadosMatricula = listaDadosMatricula.sort { o1, o2 -> o1.codigoMatricula.numero <=> o2.codigoMatricula.numero }
}

resultado = []
for (historicoMatricula in listaDadosMatricula) {
  criterioLotacaoFisica = Criterio.onde('dataInicio').menorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd'])
  .e(Criterio.grupo(Criterio.onde('dataFim').maiorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd'])
                    .ou('dataFim').ehNulo()))
  
  matriculaLotacaoFisica = ''
  dadosMatricula.buscaMatriculaLotacaoFisica(
    campos: "lotacaoFisica.descricao",
    criterio: criterioLotacaoFisica,
    parametros: [matriculaId: historicoMatricula.id],
    ordenacao: "dataInicio desc").each { lotacao ->
    matriculaLotacaoFisica = lotacao?.lotacaoFisica?.descricao
  }
  
  if (tipoCargo != null && (historicoMatricula.funcionario.cargo.tipo.id).toString() != tipoCargo.toString()) {
    return
  }
  
  if (classificacaoCargo != null && (historicoMatricula.funcionario.cargo.tipo.classificacao).toString() != classificacaoCargo.toString()) {
    return
  }
  
  def cargoFunc = historicoMatricula.funcionario.cargo.descricao
  
  if(historicoMatricula.isConselheiroTutelar){
    if('Conselheiro' == historicoMatricula.conselheiroTutelar.cargo.descricao){
      cargoFunc = 'Administração'  
    } else {
      cargoFunc = historicoMatricula.conselheiroTutelar.cargo.descricao
    }
  }
  
  if ("ESTRUTURA_ORGANIZACIONAL" == quebraParam.toString()) {
    quebraDescricao = "Estrutura organizacional: " + historicoMatricula.organograma.descricao
  } else if ("GRUPO_FUNCIONAL" == quebraParam.toString()) {
    quebraDescricao = "Grupo funcional: " + historicoMatricula.grupoFuncional.descricao
  } else if ("SECRETARIA" == quebraParam.toString()) {
    quebraDescricao = UtilParam.retornaDescricaoQuebraSecretaria(historicoMatricula.organograma)
  } else if ("LOTACAO_FISICA" == quebraParam.toString()) {
    quebraDescricao = "Lotação física: " + matriculaLotacaoFisica
    if (!quebraDescricao) {
      continue
    }
  } else if ("CARGO" == quebraParam.toString()) {
    quebraDescricao = "Cargo: " + cargoFunc
  }
  
  imprimir 'historicoMatricula: ' + historicoMatricula.id
  
  def criterioBuscaSituacao = Criterio.onde('id').igual(historicoMatricula.id)
  
  if(pHistorico.toString() == "SIM"){
    buscaSituacao = fonteHistoricoMatricula.buscaHistoricoMatricula(campos: "situacao", criterio: criterioBuscaSituacao, primeiro: true)
  } else{
    buscaSituacao = dadosMatricula.busca(campos: "situacao", criterio: criterioBuscaSituacao, primeiro: true)
  }
  
  imprimir buscaSituacao
  
  resultado << [
    idBancoFuncionario      : historicoMatricula.id,
    formaPagamento          : tratarFormaPagamento(historicoMatricula.formaPagamento),
    codigoFuncionario       : historicoMatricula.codigoMatricula.numero.toString(),
    contratoFuncionario     : historicoMatricula.codigoMatricula.contrato.toString(),
    nomeSocial              : getNomeSocial(historicoMatricula.pessoa.id),
    nomeFuncionario         : nomeSocial ?: historicoMatricula.pessoa.nome,
    cpf                     : utils.formataCpf(historicoMatricula.pessoa.cpf),
    cargoFuncionario        : cargoFunc,
    unidadePagamento        : tratarUnidadePagamento(historicoMatricula.funcionario.unidadePagamento),
    salarioContratual       : historicoMatricula.rendimentoMensal,
    horasMes                : historicoMatricula.funcionario.quantidadeHorasMes,
    numeroFilhoMatricula    : quantidadeFilhoMatricula(historicoMatricula.pessoa.id),
    situacaoMatricula       : tratarSituacaoFuncionario(buscaSituacao.situacao),
    dataAdmissao            : historicoMatricula.dataInicioContrato.formatar('dd/MM/yyyy'),
    ultimoSalarioLiquido    : buscaUltimoSalarioLiquido(historicoMatricula.origem.id, historicoMatricula.id),
    imprimirRendimentoMensal: imprimirRendimentoMensal != null ? imprimirRendimentoMensal.toString() : '',
    imprimirLiquido         : imprimirLiquido != null ? imprimirLiquido.toString() : '',
    quebra                  : quebraDescricao,
    dependenteIrrf          : (contadorDependenteIrrf).toString(),
    matriculaLotacaoFisica  : matriculaLotacaoFisica.toString()
  ]
}

imprimir "resultado: " + resultado

if ('LOTACAO_FISICA' == quebraParam.toString()) {
  resultado = resultado.sort { o1, o2 -> o2.matriculaLotacaoFisica <=> o1.matriculaLotacaoFisica }
}

if ('CARGO' == quebraParam.toString()) {
  if ('codigoMatricula.numero' == ordemQuebra.toString()) {
    resultado = resultado.sort { o1, o2 -> o1.cargoFuncionario <=> o2.cargoFuncionario ?: o1.codigoFuncionario <=> o2.codigoFuncionario }
  } else if ('pessoa.nome' == ordemQuebra.toString()) {
    resultado = resultado.sort { o1, o2 -> o1.cargoFuncionario <=> o2.cargoFuncionario ?: o1.nomeFuncionario <=> o2.nomeFuncionario }
  } else {
    resultado = resultado.sort { o1, o2 -> o1.cargoFuncionario <=> o2.cargoFuncionario }
  }
}

if ('SECRETARIA' == quebraParam.toString()) {
  if ('codigoMatricula.numero' == ordemQuebra.toString()) {
    resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra ?: o1.codigoFuncionario <=> o2.codigoFuncionario }
  } else if ('pessoa.nome' == ordemQuebra.toString()) {
    resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra ?: o1.nomeFuncionario <=> o2.nomeFuncionario }
  } else {
    resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra }
  }
}



resultado.each() { resultado ->
  fonte.inserirLinha(resultado)
}

def quantidadeFilhoMatricula(matriculaId) {
  cont = 0;
  contadorDependenteIrrf = 0;
  fontePessoaFisica.buscaDependente(campos: "irrf, grau", parametros: ["pessoaFisicaId": matriculaId]).each { itemPessoaFisica ->
    if (itemPessoaFisica.grau == "FILHO") {
      cont++
        }
    if (itemPessoaFisica.irrf) {
      contadorDependenteIrrf++;
    }
  }
  return cont
}

def retornaNivelSecretaria(listaNiveisConfiguracaoOrganograma) {
  return listaNiveisConfiguracaoOrganograma.stream()
  .filter({ nivel -> nivel.nivelSecretaria })
  .findFirst().get().nivel;
}

def buscaUltimoSalarioLiquido(hisMatriculaOrigemId, hisMatriculaId ) {
  ultimoSalario = 0.00;
  filtroRemuneracoes = Criterio
  .onde('competencia').menorOuIgualQue(competencia.inicio.formatar('yyyy-MM'))
  if (hisMatriculaOrigemId > 0) {
    filtroRemuneracoes.e('matricula.id').igual(hisMatriculaOrigemId)
  } else {
    filtroRemuneracoes.e('matricula.id').igual(hisMatriculaId)
  }
  
  filtroRemuneracoes
  .e('tipoProcessamento').igual('MENSAL')
  .e('subTipoProcessamento').igual("INTEGRAL")
  
  fonteRemuneracoes.busca(ordenacao: 'competencia asc', criterio: filtroRemuneracoes, campos: "competencia, valorLiquido").each { itemRemuneracoes ->
    ultimoSalario = itemRemuneracoes.valorLiquido
  }
  return ultimoSalario
}

def formatarInicioVigencia() {
  DATA = competencia.inicio.formatar('yyyy-MM-dd')
  T = "T"
  HORA = "00:00:00"
  
  return DATA + T + HORA
}

def formatarFimVigencia() {
  DATA = competencia.fim.formatar('yyyy-MM-dd')
  T = "T"
  HORA = "00:00:00"
  
  return DATA + T + HORA
}

def tratarUnidadePagamento(unidade) {
  unidadePagamento = [
    'MENSALISTA'   : 'Mensalista',
    'QUINZENALISTA': 'Quinzenalista',
    'SEMANALISTA'  : 'Semanalista',
    'DIARISTA'     : 'Diarista',
    'HORISTA'      : 'Horista',
    'TAREFEIRO'    : 'Tarefeiro',
    'OUTROS'       : 'Outros',
  ]
  return unidadePagamento[unidade] ? unidadePagamento[unidade] : ''
}

def tratarSituacaoFuncionario(situacao) {
  situacaoMap = [
    'AFASTADO'				: 'Afastado',
    'APOSENTADO'			: 'Aposentado',
    'BENEFICIO_SUSPENSO'	: 'Ben. suspenso',
    'CEDIDO'				: 'Cedido',
    'CESSADO'				: 'Cessado',
    'DEMITIDO'				: 'Demitido',
    'INATIVO'				: 'Inativo',
    'FALTA'					: 'Falta',
    'FERIAS'				: 'Em férias',
    'PENSIONISTA'			: 'Pensionista',
    'SEM_VINCULO'			: 'Trab. sem vínculo',
    'SUSPENSO'				: 'Suspenso',
    'EM_SERVICO'			: 'Em serviço',
    'TRABALHANDO'			: 'Trabalhando',
  ]
  return situacaoMap[situacao] ? situacaoMap[situacao] : ''
}

def tratarFormaPagamento(formaPagamento) {
  formaPagMap = [
    'CREDITO_EM_CONTA': 'CRÉDITO EM CONTA',
    'CHEQUE'          : 'CHEQUE',
    'DINHEIRO'        : 'DINHEIRO'
  ]
  return formaPagMap[formaPagamento] ? formaPagMap[formaPagamento] : ''
}

def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

retornar fonte
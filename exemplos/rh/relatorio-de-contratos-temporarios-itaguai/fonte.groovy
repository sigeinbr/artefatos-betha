UtilParam = importar('utilitario_parametro')

esquema = [
  organogramaNum		  	: Esquema.caracter,
  organogramaNivel			: Esquema.caracter,
  idBancoFuncionario      	: Esquema.inteiro,
  codigoFuncionario       	: Esquema.inteiro,
  contratoFuncionario     	: Esquema.inteiro,
  nomeFuncionario         	: Esquema.caracter,
  cargoFuncionario        	: Esquema.caracter,
  vinculoEmpregaticio		: Esquema.caracter,
  lotacaoPrincipal			: Esquema.caracter,
  nivel						: Esquema.caracter,
  classeReferencia			: Esquema.caracter,
  unidadePagamento        	: Esquema.caracter,
  salarioContratual       	: Esquema.numero,
  imprimirSalarioContratual	: Esquema.caracter,
  horasMes                	: Esquema.numero,
  numeroFilhoMatricula    	: Esquema.inteiro,
  situacaoMatricula       	: Esquema.caracter,
  dataAdmissao            	: Esquema.caracter,
  ultimoSalarioLiquido    	: Esquema.numero,
  imprimirRendimentoMensal	: Esquema.caracter,
  quebra                  	: Esquema.caracter,
  dependenteIrrf          	: Esquema.caracter,
  rescisao        	  		: Esquema.caracter,
  vencido					: Esquema.caracter,
  dataTerminoContratoTemporario        	  : Esquema.caracter,
  motivoContratoTemporario             	  : Esquema.caracter,
  hipoteseLegalContratoTemporario         : Esquema.caracter,
  prazoDeterminadoContratoTemporario   	  : Esquema.caracter,
  clausulaAssecuratoriaContratoTemporario : Esquema.caracter,
  dataAgendamentoRescisao              	  : Esquema.caracter,
]

// -------------------------- Fontes de dados -------------------------- //
fonte = Dados.dinamico.v2.novo(esquema)
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteRemuneracoes = Dados.folha.v2.remuneracoes
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
dadosPessoaFisica = fontePessoaFisica.busca

// -------------------------- Parâmetros ----------------------- //

competenciaParam = parametros.dataEmissao.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam)
ordem = parametros?.ordem?.selecionado?.toString() ?: nulo
tipoCargo = parametros?.tipoCargo?.selecionado ?: nulo
classificacaoCargo = parametros?.classificacaoCargo?.selecionado ?: nulo
imprimirSalarioContratual = parametros?.imprimirSalarioContratual?.selecionado ?: false
quebra = parametros?.quebra?.selecionado ?: ''
ordemQuebra = parametros?.ordemQuebra?.selecionado ?: ''
diaParaConsiderar = parametros?.diaParaConsiderar?.selecionado?.toString()
filtrarPor = parametros?.filtrarPor?.selecionado ?: nulo
p_vencido = parametros?.vencido?.selecionado ?: nulo

// -------------------------- Parâmetro Seleção Avançada ----------------------
filtroSelecaoAvancada = (parametros.selecaoAvancada.selecionados?.size() > 0) ?
  "id in (${parametros.selecaoAvancada.selecionados.join(', ')})" : ''

// -------------------------- Parâmetro de Matrículas -----------------------
matriculaSelecao = (parametros.matriculaSelecao.selecionados?.size() > 0) ?
  "and (origem.id in (${parametros.matriculaSelecao.selecionados.join(', ')}) or id in (${parametros.matriculaSelecao.selecionados.join(', ')}))" : ''

// Váriaveis //
contadorDependenteIrrf = 0
quebraDescricao = ""
listaHistoricoMatricula = []
inicioVigencia = diaParaConsiderar.equals("primeiroDia") ? formatarInicioVigencia() : formatarFimVigencia()
resultado = []


// -------------------------- Critério -----------------------
def criterio = "tipo = 'FUNCIONARIO' ${matriculaSelecao}"

// -------------------------- Inicio do percorrer  -----------------------
imprimir criterio
camposHistoricoMatricula = "rescisao(data),situacao, funcionario(dataTerminoContratoTemporario, motivoContratoTemporario, hipoteseLegalContratoTemporario, prazoDeterminadoContratoTemporario, clausulaAssecuratoriaContratoTemporario, dataAgendamentoRescisao,nivelSalarial(descricao), classeReferencia(classe, referencia), quantidadeHorasMes, cargo(tipo(classificacao, descricao, id), descricao), unidadePagamento, vinculoEmpregaticio(descricao, vinculoTemporario)), grupoFuncional(descricao), organograma(configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso), id, numero, nivel, descricao), id, codigoMatricula(numero, contrato), pessoa(nome, id, dataNascimento), rendimentoMensal, dataInicioContrato, origem(id), conselheiroTutelar(dataTerminoContratoTemporario)"
listaHistoricoMatricula = fonteMatriculas.busca(campos: camposHistoricoMatricula, criterio: criterio, parametros: ["selecaoAvancada": filtroSelecaoAvancada]/*, ordenacao: ordenacaoHistoricoMatricula*/)
listaHistoricoMatricula.each{ historicoMatricula ->
  imprimir "historicoMatricula: " + historicoMatricula
  
  // -------------------------- Filtros que não são possíveis através de critério -------------------------- //
  
  // Valida se o funcionário é temporário //
  if (!historicoMatricula.funcionario.vinculoEmpregaticio.vinculoTemporario){
    return
  }
  
  // Valida se a data de termino ou agendamento de rescisão está na competência informada //
  if(filtrarPor.toString() == 'dataTermino'){
    dataValidacao = (historicoMatricula?.funcionario?.dataTerminoContratoTemporario?.formatar('yyyy-MM-dd') != '01/01/1800') ? historicoMatricula?.funcionario?.dataTerminoContratoTemporario : nulo
    if (historicoMatricula?.funcionario?.dataTerminoContratoTemporario?.formatar('yyyy-MM-dd') > inicioVigencia || (historicoMatricula.situacao == 'DEMITIDO' && historicoMatricula.funcionario.dataTerminoContratoTemporario.formatar('yyyy-MM-dd') == '1800-01-01')){
      return
    }
  } else {
    dataValidacao = (historicoMatricula?.funcionario?.dataAgendamentoRescisao?.formatar('yyyy-MM-dd') != '01/01/1800') ? historicoMatricula?.funcionario?.dataAgendamentoRescisao : nulo
    if (historicoMatricula?.funcionario?.dataAgendamentoRescisao?.formatar('yyyy-MM-dd') > inicioVigencia || (historicoMatricula.situacao == 'DEMITIDO' && historicoMatricula.funcionario.dataAgendamentoRescisao.formatar('yyyy-MM-dd') == '1800-01-01')){
      return
    }
  }
  
  if (tipoCargo != null && ((historicoMatricula.funcionario.cargo.tipo.id).toString() != tipoCargo.toString())) {
    return
  }
  if (classificacaoCargo != null && (historicoMatricula.funcionario.cargo.tipo.classificacao).toString() != classificacaoCargo.toString()) {
    return
  }
  
  
  // Validando se período do contrato temporário venceu
  vencido = (dataValidacao <= Datas.hoje()) ? 'true' : 'false'

  
  // Definindo Quebras //
  if ("ESTRUTURA_ORGANIZACIONAL" == quebra.toString()) {
    quebraDescricao = "Estrutura organizacional: " + historicoMatricula.organograma.numero + " - " + historicoMatricula.organograma.descricao
  } else if ("GRUPO_FUNCIONAL" == quebra.toString()) {
    quebraDescricao = "Grupo funcional: " + historicoMatricula.grupoFuncional.descricao
  } else if ("SECRETARIA" == quebra.toString()) {
    quebraDescricao = UtilParam.retornaDescricaoQuebraSecretaria(historicoMatricula.organograma)
  } else if('VINCULO_EMPREGATICIO' == quebra.toString()){
    quebraDescricao = "Vínculo Empregatício: " + historicoMatricula.funcionario.vinculoEmpregaticio.descricao
  } else if('LOTACAO_FISICA_PRINCIPAL' == quebra.toString()){
    quebraDescricao = "Lotação Física Principal: " + retornaLotacaoPrincipal(historicoMatricula.id)
  } else if('NIVEL_CLASSE_REFERENCIA' == quebra.toString()){
    quebraDescricao = "Nível salarial: " + historicoMatricula.funcionario.nivelSalarial.descricao
  } else if ("CARGO" == quebra.toString()) {
    quebraDescricao = "Cargo: " + historicoMatricula.funcionario.cargo.descricao
    if (!quebraDescricao) {
      return
    }
  } else if ("VENCIDOS" == quebra.toString()) {
    quebraDescricao = "Situação do Contrato: " + getSituacaoContrato(vencido)
  }
  
  
  resultado << [
    vencido: vencido,
    grupoFuncional: historicoMatricula?.grupoFuncional?.descricao ?: "Não informado",
    organogramaNum: historicoMatricula?.organograma?.numero,
    organogramaNivel: historicoMatricula?.organograma?.nivel,
    idBancoFuncionario: historicoMatricula?.id,
    codigoFuncionario: historicoMatricula?.codigoMatricula?.numero,
    contratoFuncionario: historicoMatricula?.codigoMatricula?.contrato,
    nomeFuncionario: getNomeSocial(historicoMatricula?.pessoa?.id) ?: historicoMatricula?.pessoa?.nome ?: "Não informado",
    nomeFuncionarioSorted: removerAcentos(historicoMatricula?.pessoa?.nome?.toLowerCase()),
    dataNascimento: historicoMatricula?.pessoa?.dataNascimento?.formatar('dd/MM/yyyy') ?: "Não informado",
    dataNascimentoSorted: historicoMatricula?.pessoa?.dataNascimento ?: "Não informado",
    cargoFuncionario: historicoMatricula?.funcionario?.cargo?.descricao ?: "Não informado",
    dataTerminoContratoTemporario: ((historicoMatricula?.funcionario?.dataTerminoContratoTemporario?.formatar('dd/MM/yyyy') ?: historicoMatricula?.conselheiroTutelar?.dataTerminoContratoTemporario?.formatar('dd/MM/yyyy')) != '01/01/1800') 
    ? (historicoMatricula?.funcionario?.dataTerminoContratoTemporario?.formatar('dd/MM/yyyy') ?: historicoMatricula?.conselheiroTutelar?.dataTerminoContratoTemporario?.formatar('dd/MM/yyyy'))
    : "",
    motivoContratoTemporario: historicoMatricula?.funcionario?.motivoContratoTemporario ?: "Não informado",
    hipoteseLegalContratoTemporario: historicoMatricula?.funcionario?.hipoteseLegalContratoTemporario ?: "Não informado",
    prazoDeterminadoContratoTemporario: historicoMatricula?.funcionario?.prazoDeterminadoContratoTemporario ?: "Não informado",
    clausulaAssecuratoriaContratoTemporario: historicoMatricula?.funcionario?.clausulaAssecuratoriaContratoTemporario ?: "Não informado",
    dataAgendamentoRescisao: (historicoMatricula?.funcionario?.dataAgendamentoRescisao?.formatar('dd/MM/yyyy') && historicoMatricula?.funcionario?.dataAgendamentoRescisao?.formatar('dd/MM/yyyy') != '01/01/1800')
    ? historicoMatricula?.funcionario?.dataAgendamentoRescisao?.formatar('dd/MM/yyyy') 
    : "",
    vinculoEmpregaticio: historicoMatricula?.funcionario?.vinculoEmpregaticio?.descricao ?: "Não informado",
    nivel: historicoMatricula?.funcionario?.nivelSalarial?.descricao ?: "Não informado",
    classeReferencia: historicoMatricula?.funcionario?.classeReferencia?.classe + " - " + historicoMatricula?.funcionario?.classeReferencia?.referencia ?: "Não informado",
    unidadePagamento: tratarUnidadePagamento(historicoMatricula.funcionario.unidadePagamento),
    salarioContratual: historicoMatricula.rendimentoMensal,
    imprimirSalarioContratual: imprimirSalarioContratual != null ? imprimirSalarioContratual.toString() : '',
    horasMes: historicoMatricula.funcionario.quantidadeHorasMes,
    situacaoMatricula: tratarSituacaoFuncionario(historicoMatricula.situacao),
    dataAdmissao: historicoMatricula.dataInicioContrato.formatar('dd/MM/yyyy'),
    dataAdmissaoSorted: historicoMatricula.dataInicioContrato,
    rescisao: (historicoMatricula?.rescisao?.data?.formatar('dd/MM/yyyy') != '01/01/1800') ? historicoMatricula?.rescisao?.data?.formatar('dd/MM/yyyy') : '',
    imprimirRendimentoMensal: false,
    quebra: quebraDescricao
  ]
  
  // Filtra contratos vencidos ou a vencer (conforme filtragem) //
  if (p_vencido.toString() == 'vencidos') {
    resultado = resultado.findAll { it.rescisao == '' && it.vencido == 'true' }
  } else if (p_vencido.toString() == 'aVencer') {
    resultado = resultado.findAll { it.vencido == 'false' }
  }
  
}
debugQuebra = ''
//ORDENAÇÃO E QUEBRAS
if (quebra != '') {
  debugQuebra += '1'
  if('NIVEL_CLASSE_REFERENCIA' == quebra.toString()){
    debugQuebra += '2'
    if('codigoMatricula.numero' == ordemQuebra.toString()){
      debugQuebra += '3'
      resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra ?: o1.classeReferencia <=> o2.classeReferencia ?: o1.codigoFuncionario <=> o2.codigoFuncionario}
    } else if('pessoa.nome' == ordemQuebra.toString()){
      debugQuebra += '4'
      resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra ?: o1.classeReferencia <=> o2.classeReferencia ?: o1.nomeFuncionarioSorted <=> o2.nomeFuncionarioSorted}
    } else if('dataAdmissaoSorted' == ordemQuebra.toString()){
      debugQuebra += '4.'
      resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra ?: o1.classeReferencia <=> o2.classeReferencia ?: o1.dataAdmissaoSorted <=> o2.dataAdmissaoSorted}
    } else {
      debugQuebra += '5'
      resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra ?: o1.classeReferencia <=> o2.classeReferencia}
    }
  }else{
    debugQuebra += '6'
    if('codigoMatricula.numero' == ordemQuebra.toString()){
      debugQuebra += '7'
      resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra ?: o1.codigoFuncionario <=> o2.codigoFuncionario}
    } else if('pessoa.nome' == ordemQuebra.toString()){
      debugQuebra += '8'
      resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra ?: o1.nomeFuncionarioSorted <=> o2.nomeFuncionarioSorted}
    } else if('dataAdmissaoSorted' == ordemQuebra.toString()){
      debugQuebra += '8.'
      resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra ?: o1.dataAdmissaoSorted <=> o2.dataAdmissaoSorted}
    } else {
      debugQuebra += '9'
      resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra}
    }
  }
}else{
  if(ordem != ''){
    debugQuebra += '10'
    resultado = resultado.sort { o1, o2 -> o1."${ordem}" <=> o2."${ordem}" }
  }
}
imprimir "debug $debugQuebra"

imprimir "quebra: $quebra - ordem $ordem - ordemQuebra $ordemQuebra" 
//Inserir linha
resultado.each() { resultado ->
  
  imprimir "resultado " + resultado
  fonte.inserirLinha(resultado)
}

//Funções Reservadas
def quantidadeFilhoMatricula(matricula) {
  cont = 0
  contadorDependenteIrrf = 0
  itemPessoaFisica = fontePessoaFisica.buscaDependente(campos: "grau, irrf,", parametros: ["pessoaFisicaId": matricula.pessoa.id]).collect()
  cont = itemPessoaFisica.findAll{it.grau == "FILHO"}.size()
  contadorDependenteIrrf = itemPessoaFisica.findAll{it.irrf}.size()  
  return cont
}

def retornaNivelSecretaria(listaNiveisConfiguracaoOrganograma) {
  return listaNiveisConfiguracaoOrganograma.stream()
  .filter({ nivel -> nivel.nivelSecretaria })
  .findFirst().get().nivel
}

def buscaUltimoSalarioLiquido(hisMatricula) {
  filtroRemuneracoes = Criterio.onde('competencia').menorOuIgualQue(competencia.inicio.formatar('yyyy-MM'))
  if (hisMatricula.origem.id > 0) {
    filtroRemuneracoes.e('matricula.id').igual(hisMatricula.origem.id)
  } else {
    filtroRemuneracoes.e('matricula.id').igual(hisMatricula.id)
  }
  filtroRemuneracoes.e('tipoProcessamento').igual('MENSAL').e('subTipoProcessamento').igual("INTEGRAL")  
  ultimoSalario = fonteRemuneracoes.busca(ordenacao: 'competencia desc', criterio: filtroRemuneracoes.e('competencia').maiorOuIgualQue(competencia.inicio.formatar('yyyy').toString() + "-01"), campos: "competencia, valorLiquido", primeiro:true)?.valorLiquido ?: 0.00
  if(ultimoSalario <= 0.00){
    ultimoSalario = fonteRemuneracoes.busca(ordenacao: 'competencia desc', criterio: filtroRemuneracoes, campos: "competencia, valorLiquido", primeiro:true)?.valorLiquido ?: 0.00    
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

def getSituacaoContrato(vencido) {
  situacao = [
    'false'   : 'Contrato irá vencer',
    'true': 'Contrato vencido',
  ]
  return situacao[vencido] ? situacao[vencido] : ''
}

def tratarSituacaoFuncionario(situacao) {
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

def removerAcentos(nome){
  nome = nome.replaceAll(/[áàãâä]/, 'a')
  .replaceAll(/[éèêë]/, 'e')
  .replaceAll(/[íìîï]/, 'i')
  .replaceAll(/[óòõôö]/, 'o')
  .replaceAll(/[úùûü]/, 'u')
  .replaceAll(/[ç]/, 'c')
  
  retornar nome
}

def retornaLotacaoPrincipal(idMatricula){
  lotacao = ''
  lotacao = fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", campos: "lotacaoFisica(descricao), principal", parametros:["matriculaId":idMatricula]).collect {it.lotacaoFisica.descricao}
  
  if(lotacao == []){
    lotacao = 'Sem lotação principal'
  }else{
    lotacao = lotacao[0]
  }
  
  retornar lotacao
}

retornar fonte
def getNomeSocial(idPessoa){
    nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}
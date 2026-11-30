UtilParam = importar('utilitario_parametro')

esquema = [
  organogramaNum		  	: Esquema.caracter,
  idBancoFuncionario      	: Esquema.inteiro,
  codigoFuncionario       	: Esquema.caracter,
  contratoFuncionario     	: Esquema.caracter,
  nomeFuncionario         	: Esquema.caracter,
  cpf 						: Esquema.caracter,
  cargoFuncionario        	: Esquema.caracter,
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
  atoAdmissao				: Esquema.caracter,
  atoAlteracaoCargo			: Esquema.caracter,
  atoAlteracaoSalario    	: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteRemuneracoes = Dados.folha.v2.remuneracoes
competenciaParam = parametros.dataEmissao.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam)
ordem = parametros?.ordem?.selecionado?.valor?:'codigoMatricula.numero'

// -------------------------- Parâmetro Seleção Avançada ----------------------
filtroSelecaoAvancada = ''
if (parametros.selecaoAvancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "")
  filtroSelecaoAvancada = "id in ($selecaoId)"
}

// -------------------------- Parâmetro de Matrículas -----------------------
matriculaSelecao = ''
if (parametros.matriculaSelecao.selecionados.size() > 0) {
  selecaoId = ("" + parametros.matriculaSelecao.selecionados).substituir("[", "").substituir("]", "")
  matriculaSelecao = "and (origem.id in ($selecaoId) or id in ($selecaoId))"
}

// -------------------------- Parâmetros -----------------------
tipoCargo = parametros.tipoCargo.selecionado
classificacaoCargo = (parametros.classificacaoCargo.selecionado)
imprimirSalarioContratual = parametros.imprimirSalarioContratual.selecionado
imprimirRendimentoMensal = parametros.imprimirRendimentoMensal.selecionado
quebra = parametros.quebra?.selecionado?.valor?:nulo
ordemQuebra = parametros.ordemQuebra?.selecionado?.valor?:nulo
contadorDependenteIrrf = 0
quebraDescricao = ""

// -------------------------- Ordenação -----------------------

if (ordemQuebra != nulo && quebra != nulo) {
  ordem = "$ordemQuebra, $ordem"
}

if ("ESTRUTURA_ORGANIZACIONAL" == quebra.toString()) {
  ordem = "organograma.descricao, $ordem"
} else if ("GRUPO_FUNCIONAL" == quebra.toString()) {
  ordem = "grupoFuncional.descricao, $ordem"
} else if ('SECRETARIA' == quebra.toString()) {
  ordem = "organograma.nivel, organograma.descricao, $ordem"
}

ordenacaoHistoricoMatricula = "$ordem asc"
imprimir "ordenacaoHistoricoMatricula: $ordenacaoHistoricoMatricula"
listaHistoricoMatricula = []

diaParaConsiderar = parametros.diaParaConsiderar.selecionado.toString()
if (diaParaConsiderar.equals("primeiroDia")) {
  imprimir "primeiroDia: " + formatarInicioVigencia()
  inicioVigencia = formatarInicioVigencia()
} else {
  imprimir "ultimoDia: " + formatarFimVigencia()
  inicioVigencia = formatarFimVigencia()
}

// -------------------------- Critério -----------------------
def criterio = "tipo in ('FUNCIONARIO','ESTAGIARIO') and dataInicioContrato<=" + inicioVigencia.split("T")[0] + " $matriculaSelecao"

// -------------------------- Inicio do percorrer  -----------------------
imprimir criterio
resultado = []
camposHistoricoMatricula = "situacao, funcionario(quantidadeHorasMes, cargo(tipo(classificacao, descricao, id), descricao), unidadePagamento), grupoFuncional(descricao), organograma(configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso), id, numero, nivel, descricao), id, codigoMatricula(numero, contrato), pessoa(cpf, nome, id), rendimentoMensal, dataInicioContrato, origem(id),estagiario(cargo(descricao), quantidadeHorasMes), atoContrato(numeroOficial), funcionario(atoAlteracaoCargo(numeroOficial)), atoAlteracaoSalario(numeroOficial)"
listaHistoricoMatricula = fonteMatriculas.busca(campos: camposHistoricoMatricula, criterio: criterio, parametros: ["selecaoAvancada": filtroSelecaoAvancada], ordenacao: ordenacaoHistoricoMatricula)
listaHistoricoMatricula.each{ historicoMatricula ->
  //imprimir "historicoMatricula: " + historicoMatricula
  if (tipoCargo != null && ((historicoMatricula.funcionario.cargo.tipo.id).toString() != tipoCargo.toString())) {
    return
  }
  if (classificacaoCargo != null && (historicoMatricula.funcionario.cargo.tipo.classificacao).toString() != classificacaoCargo.toString()) {
    return
  }
  if ("ESTRUTURA_ORGANIZACIONAL" == quebra.toString()) {
    quebraDescricao = "Estrutura organizacional: " + historicoMatricula.organograma.numero + " - " + historicoMatricula.organograma.descricao
  } else if ("GRUPO_FUNCIONAL" == quebra.toString()) {
    quebraDescricao = "Grupo funcional: " + historicoMatricula.grupoFuncional.descricao
  } else if ("SECRETARIA" == quebra.toString()) {
    quebraDescricao = UtilParam.retornaDescricaoQuebraSecretaria(historicoMatricula.organograma)
  } else if ("CARGO" == quebra.toString()) {
    quebraDescricao = "Cargo: " + historicoMatricula.funcionario.cargo.descricao
    if (!quebraDescricao) {
      return
    }
  }
  
  imprimir "quebraDescricao: " + quebraDescricao
  cpf = historicoMatricula.pessoa.cpf
  imprimir "cpf: $cpf"
  cpf = cpf.esquerda(3) +'.'+ cpf.subTexto(3,3) +'.'+ cpf.subTexto(6,3) +'-'+ cpf.direita(2)
  
  resultado << [
    grupoFuncional: historicoMatricula.grupoFuncional.descricao,
    organogramaNum: historicoMatricula.organograma.numero,
    idBancoFuncionario: historicoMatricula.id,
    codigoFuncionario: historicoMatricula.codigoMatricula.numero,
    contratoFuncionario: historicoMatricula.codigoMatricula.contrato,
    nomeFuncionario: historicoMatricula.pessoa.nome,
    cpf : cpf,
    cargoFuncionario: historicoMatricula.funcionario.cargo.descricao?:historicoMatricula.estagiario.cargo.descricao?:"",
    unidadePagamento: tratarUnidadePagamento(historicoMatricula.funcionario.unidadePagamento),
    salarioContratual: historicoMatricula.rendimentoMensal,
    imprimirSalarioContratual: imprimirSalarioContratual != null ? imprimirSalarioContratual.toString() : '',
    horasMes: historicoMatricula.funcionario.quantidadeHorasMes?:historicoMatricula.estagiario.quantidadeHorasMes,
    numeroFilhoMatricula: quantidadeFilhoMatricula(historicoMatricula),
    situacaoMatricula: tratarSituacaoFuncionario(historicoMatricula.situacao),
    dataAdmissao: historicoMatricula.dataInicioContrato.formatar('dd/MM/yyyy'),
    ultimoSalarioLiquido: buscaUltimoSalarioLiquido(historicoMatricula),
    imprimirRendimentoMensal: imprimirRendimentoMensal != null ? imprimirRendimentoMensal.toString() : '',
    quebra: quebraDescricao,
    dependenteIrrf: (contadorDependenteIrrf).toString(),
    atoAdmissao: historicoMatricula.atoContrato?.numeroOficial?:"",
    atoAlteracaoCargo: historicoMatricula.funcionario?.atoAlteracaoCargo?.numeroOficial?:"",
    atoAlteracaoSalario: historicoMatricula.atoAlteracaoSalario?.numeroOficial?:""
  ]
}

//ordenação para quebra
if ('codigoMatricula.numero' == ordemQuebra.toString()) {
  resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra ?: o1.codigoFuncionario <=> o2.codigoFuncionario}
}else if ('pessoa.nome' == ordemQuebra.toString()) {
  resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra ?: o1.nomeFuncionario <=> o2.nomeFuncionario}
}else {
  resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra}
}

//Inserir linha
resultado.each() { resultado ->
  fonte.inserirLinha(resultado)
}


//Funções Reservadas
def quantidadeFilhoMatricula(matricula) {
  cont = 0
  contadorDependenteIrrf = 0
  itemPessoaFisica = fontePessoaFisica.buscaDependente(campos: "grau, irrf", parametros: ["pessoaFisicaId": matricula.pessoa.id]).collect()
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

retornar fonte
UtilParam = importar('utilitario_parametro')

esquema = [
  organogramaNum		  	: Esquema.caracter,
  idBancoFuncionario      	: Esquema.inteiro,
  codigoFuncionario       	: Esquema.caracter,
  contratoFuncionario     	: Esquema.caracter,
  nomeFuncionario         	: Esquema.caracter,
  cargoFuncionario        	: Esquema.caracter,
  salarioContratual       	: Esquema.numero,
  imprimirSalarioContratual	: Esquema.caracter,
  horasMes                	: Esquema.numero,
  numeroFilhoMatricula    	: Esquema.inteiro,
  situacaoMatricula       	: Esquema.caracter,
  dataAdmissao            	: Esquema.caracter,
  ultimoSalarioLiquido    	: Esquema.numero,
  imprimirUltimoLiquido  	: Esquema.caracter,
  quebra                  	: Esquema.caracter,
  dependenteIrrf          	: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteRemuneracoes = Dados.folha.v2.remuneracoes
competenciaParam = parametros.dataEmissao.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam)
ordem = parametros.ordem.selecionado != null ? (parametros.ordem.selecionado).toString() : 'id'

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
  matriculaSelecao = "(origem.id in ($selecaoId) or id in ($selecaoId))"
}

// -------------------------- Parâmetros -----------------------
tipoCargo = parametros.tipoCargo.selecionado
classificacaoCargo = (parametros.classificacaoCargo.selecionado)
imprimirSalarioContratual = parametros.imprimirSalarioContratual.selecionado
imprimirUltimoLiquido = parametros.imprimirUltimoLiquido.selecionado
quebra = (parametros.quebra.selecionado)
ordemQuebra = (parametros.ordemQuebra.selecionado)
contadorDependenteIrrf = 0
quebraDescricao = ""
tipoMatricula = parametros.tipoMatricula.selecionados
gerarDemitidos = parametros?.gerarDemitidos?.selecionado?: "NAO"

// -------------------------- Ordenação -----------------------
if (ordemQuebra != null && quebra != null) {
  ordem = ordemQuebra.toString() + ", " + ordem
}

if ("ESTRUTURA_ORGANIZACIONAL" == quebra.toString()) {
  ordem = 'organograma.descricao, ' + ordem
} else if ("GRUPO_FUNCIONAL" == quebra.toString()) {
  ordem = 'grupoFuncional.descricao, ' + ordem
} else if ('SECRETARIA' == quebra.toString()) {
  ordem = "organograma.nivel, organograma.descricao, " + ordem
}

ordenacaoMatricula = ordem + " asc"

// -------------------------- Critério -----------------------
def criterio = "$matriculaSelecao"
if(tipoMatricula){
  if(!!criterio){
    criterio += " and "
  }
  criterio += "tipo in ('${tipoMatricula.join("', '")}')"
}
if(gerarDemitidos.toString() == "NAO"){
  if(!!criterio){
    criterio += " and "
  }
  criterio += "situacao != 'DEMITIDO'"
}

imprimir "criterio: " + criterio
imprimir "filtroSelecaoAvancada: " + filtroSelecaoAvancada
imprimir "ordenacaoMatricula: " + ordenacaoMatricula
// -------------------------- Inicio do percorrer  -----------------------
resultado = []
camposMatricula = "situacao, funcionario(quantidadeHorasMes, cargo(tipo(classificacao, descricao, id), descricao), unidadePagamento), grupoFuncional(descricao), organograma(configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso), id, numero, nivel, descricao), id, codigoMatricula(numero, contrato), pessoa(nome, id), rendimentoMensal, dataInicioContrato, origem(id)"

fonteMatriculas.busca(campos: camposMatricula, criterio: criterio, parametros: ["selecaoAvancada": filtroSelecaoAvancada], ordenacao: ordenacaoMatricula).each{ itemMatricula ->
  
  
  if (tipoCargo != null && ((itemMatricula.funcionario.cargo.tipo.id).toString() != tipoCargo.toString())) {
    return
  }
  if (classificacaoCargo != null && (itemMatricula.funcionario.cargo.tipo.classificacao).toString() != classificacaoCargo.toString()) {
    return
  }
  
  if ("ESTRUTURA_ORGANIZACIONAL" == quebra.toString()) {
    quebraDescricao = "Estrutura organizacional: " + itemMatricula.organograma.numero + " - " + itemMatricula.organograma.descricao
  } else if ("GRUPO_FUNCIONAL" == quebra.toString()) {
    quebraDescricao = "Grupo funcional: " + (itemMatricula?.grupoFuncional?.descricao?.capitaliza?:"Não informado")
  } else if ("SECRETARIA" == quebra.toString()) {
    quebraDescricao = UtilParam.retornaDescricaoQuebraSecretaria(itemMatricula.organograma)
  } else if ("CARGO" == quebra.toString()) {
    quebraDescricao = "Cargo: " + (itemMatricula?.funcionario?.cargo?.descricao?:"Não informado")
    if (!quebraDescricao) {
      return
    }
  }
  
  resultado << [
    grupoFuncional: itemMatricula.grupoFuncional.descricao,
    organogramaNum: itemMatricula.organograma.numero,
    idBancoFuncionario: itemMatricula.id,
    codigoFuncionario: itemMatricula.codigoMatricula.numero.toString(),
    codigoFuncionarioSort: itemMatricula.codigoMatricula.numero,
    contratoFuncionario: itemMatricula.codigoMatricula.contrato.toString(),
    nomeSocial: getNomeSocial(itemMatricula.pessoa.id),
    nomeFuncionario: nomeSocial ?: itemMatricula.pessoa.nome,
    cargoFuncionario: itemMatricula.funcionario.cargo.descricao,
    salarioContratual: itemMatricula.rendimentoMensal,
    imprimirSalarioContratual: imprimirSalarioContratual != null ? imprimirSalarioContratual.toString() : '',
    horasMes: itemMatricula.funcionario.quantidadeHorasMes,
    numeroFilhoMatricula: quantidadeFilhoMatricula(itemMatricula),
    situacaoMatricula: tratarSituacaoFuncionario(itemMatricula.situacao),
    dataAdmissao: itemMatricula.dataInicioContrato.formatar('dd/MM/yyyy'),
    ultimoSalarioLiquido: buscaUltimoSalarioLiquido(itemMatricula),
    imprimirUltimoLiquido: imprimirUltimoLiquido != null ? imprimirUltimoLiquido.toString() : '',
    quebra: quebraDescricao,
    dependenteIrrf: (contadorDependenteIrrf).toString(),
  ]
}

//ordenação para quebra
if ('codigoMatricula.numero' == ordemQuebra.toString()) {
  resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra ?: o1.codigoFuncionarioSort <=> o2.codigoFuncionarioSort}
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

def buscaUltimoSalarioLiquido(matricula) {
  filtroRemuneracoes = Criterio.onde('competencia').menorOuIgualQue(competencia.inicio.formatar('yyyy-MM'))
  if (matricula.origem.id > 0) {
    filtroRemuneracoes.e('matricula.id').igual(matricula.origem.id)
  } else {
    filtroRemuneracoes.e('matricula.id').igual(matricula.id)
  }
  filtroRemuneracoes.e('tipoProcessamento').igual('MENSAL').e('subTipoProcessamento').igual("INTEGRAL")  
  ultimoSalario = fonteRemuneracoes.busca(ordenacao: 'competencia desc', criterio: filtroRemuneracoes.e('competencia').maiorOuIgualQue(competencia.inicio.formatar('yyyy').toString() + "-01"), campos: "competencia, valorLiquido", primeiro:true)?.valorLiquido ?: 0.00
  if(ultimoSalario <= 0.00){
    ultimoSalario = fonteRemuneracoes.busca(ordenacao: 'competencia desc', criterio: filtroRemuneracoes, campos: "competencia, valorLiquido", primeiro:true)?.valorLiquido ?: 0.00    
  }  
  return ultimoSalario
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

def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

retornar fonte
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
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteRemuneracoes = Dados.folha.v2.remuneracoes
//_______
competenciaParam = parametros.dataEmissao.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam)
ordem = parametros.ordem.selecionado != null ? (parametros.ordem.selecionado).toString() : ''
dataEmissao = parametros.dataEmissao.valor


// -------------------------- Parâmetro Seleção Avançada ----------------------
filtroSelecaoAvancada = ''
if (parametros.selecaoAvancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "")
  filtroSelecaoAvancada = "id in ($selecaoId)"
}


// -------------------------- Parâmetros -----------------------
tipoCargo = parametros.tipoCargo?.selecionado?:null
classificacaoCargo = (parametros.classificacaoCargo.selecionado)
imprimirSalarioContratual = parametros.imprimirSalarioContratual.selecionado
imprimirRendimentoMensal = parametros.imprimirRendimentoMensal.selecionado
quebra = (parametros.quebra.selecionado)
contadorDependenteIrrf = 0
quebraDescricao = ""

listaHistoricoMatricula = []


diaParaConsiderar = parametros.diaParaConsiderar.selecionado.toString()

if (diaParaConsiderar.equals("primeiroDia")) {
  //imprimir "primeiroDia: " + formatarInicioVigencia()
  inicioVigencia = formatarData(competencia.inicio)
} else {
  //imprimir "ultimoDia: " + formatarFimVigencia()
  inicioVigencia = formatarData(competencia.fim)
}

// -------------------------- Critério -----------------------

resultado = []

//def criterio = "tipo = 'FUNCIONARIO' and dataInicioContrato<=" + inicioVigencia.split("T")[0] + " $matriculaSelecao"
criterioHistorico = "id > 0 and tipo = 'FUNCIONARIO'"


if(parametros.matriculaSelecao.selecionados.size() > 0){
  selecaoId = ("" + parametros.matriculaSelecao.selecionados).substituir("[", "").substituir("]", "")
  matriculaSelecao = " and (origem.id in ($selecaoId) or id in ($selecaoId))"
  criterioHistorico += matriculaSelecao
}

imprimir "criterioHistorico: " + criterioHistorico
imprimir "selecaoAvancada: " + filtroSelecaoAvancada
imprimir "vigenciaHistoricaSelecao: " + inicioVigencia

// -------------------------- Inicio do percorrer  -----------------------


camposHist = "id, tipo, geraRegistroPreliminar, dataInicioContrato, eSocial, formaPagamento, origemConcurso, situacao, inicioVigencia, rendimentoMensal, dataAlteracaoSalarioEsocial, enviarEsocial, isConselheiroTutelar, regimeClt, dataAdmissaoRetificadaProcTrab, codigoMatricula(numero, contrato, digitoVerificador), grupoFuncional(id, descricao), contaBancariaPagamento(numero, digito, tipo), concurso(id, descricao, numeroEdital), concursoProcessoSeletivo(id, descricao, numeroEdital), atoContrato(numeroOficial, ementa, tipo(descricao, classificacao, id), id), atoAlteracaoSalario(tipo(id, descricao, classificacao), id, numeroOficial, ementa), motivoAlteracaoSalario(id, descricao), pessoa(nome, cpf, dataNascimento, sexo, quantidadeDependentesIrrf, quantidadeDependentesSalarioFamilia, endereco(logradouro(tipoLogradouro(id, descricao), id, descricao), bairro(municipio(id, nome, uf)), id, cep, numero, complemento), telefone(id, descricao, tipo, numero)), pensionista(nivelSalarial(descricao), classeReferencia(classe, referencia)), aposentado(classeReferencia(classe, referencia), nivelSalarial(descricao)), conselheiroTutelar(vinculoEmpregaticio(descricao), quantidadeHorasMes, cargoComissionado(descricao, tipo(descricao), cbo(id, codigoClassificacao, descricao, nivel))),  estagiario(cargo(descricao, cbo(id, codigoClassificacao, descricao, nivel)), quantidadeHorasMes), funcionario(quantidadeHorasMes, cargoComissionado(descricao, tipo(descricao, classificacao), cbo(id, codigoClassificacao, descricao, nivel)), vinculoEmpregaticio(descricao), cargo(tipo(id,descricao), descricao, cbo(id, codigoClassificacao, descricao, nivel)), nivelSalarial(descricao), classeReferencia(classe, referencia)), organograma(id, numero, nivel, descricao, configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso)), rescisao(motivoRescisao(id, tipo, classificacaoCaged, classificacaoSefip, classificacaoSaqueFgts, codigoSaqueFgts, classificacao), id, data), origem.id"
objeto = fonteHistoricoMatricula.buscaHistoricoMatricula(campos: camposHist, criterio: criterioHistorico, ordenacao: "inicioVigencia asc", parametros:["selecaoAvancada":filtroSelecaoAvancada, vigenciaHistoricaSelecao: inicioVigencia, inicioVigencia: inicioVigencia])

fonteMatriculas = Dados.pessoal.v2.matriculas;
imprimir "objeto antes: " + objeto.size()

//dadosMatriculas = fonteMatriculas.busca(parametros:["selecaoAvancada":filtroSelecaoAvancada, vigenciaHistoricaSelecao: inicioVigencia, inicioVigencia: inicioVigencia])
dadosMatriculas = fonteMatriculas.busca(parametros:["selecaoAvancada":filtroSelecaoAvancada, vigenciaHistoricaSelecao: inicioVigencia, inicioVigencia: inicioVigencia]).collect{ it.id }

//Verifica se id do objeto esta na lista de ids da selecao avançada - Remove demitidos
objeto = objeto.findAll{ dadosMatriculas.contains(it.id) || dadosMatriculas.contains(it.origem.id)}
imprimir "objeto depois: " + objeto.size()

for ( historicoMatricula in objeto) {
  //imprimir criterio
  //resultado = []
  //imprimir "historicoMatricula: " + historicoMatricula
  
  
  cargoComissionadoFuncionario = nulo
  cargoEfetivoFuncionario = nulo
  if(historicoMatricula.funcionario.cargo.descricao){
    if(historicoMatricula.funcionario.cargo.tipo.classificacao == 'COMISSIONADO'){
      cargoComissionadoFuncionario = historicoMatricula.funcionario.cargo.descricao
    } else {
      if(historicoMatricula.funcionario.cargoComissionado.tipo.classificacao == 'COMISSIONADO'){
        cargoComissionadoFuncionario = historicoMatricula.funcionario.cargoComissionado.descricao
        cargoEfetivoFuncionario = historicoMatricula.funcionario.cargo.descricao
      }
      cargoEfetivoFuncionario = historicoMatricula?.funcionario?.cargo?.descricao ?: 
      historicoMatricula?.conselheiroTutelar?.cargo?.descricao ?: 
      historicoMatricula?.estagiario?.cargo?.descricao
    }
  } else{
    cargoEfetivoFuncionario = historicoMatricula?.funcionario?.cargo?.descricao ?: 
    historicoMatricula?.conselheiroTutelar?.cargo?.descricao ?: 
    historicoMatricula?.estagiario?.cargo?.descricao ?: "Não informado"
  }
  
  if (tipoCargo != null && ((historicoMatricula.funcionario.cargo.tipo.id).toString() != tipoCargo.toString())) {
    continue
  }
  if (classificacaoCargo != null && (historicoMatricula.funcionario.cargo.tipo.classificacao).toString() != classificacaoCargo.toString()) {
    continue
  }
  
  if ("ESTRUTURA_ORGANIZACIONAL" == quebra.toString()) {
    quebraDescricao = "Estrutura organizacional: " + historicoMatricula.organograma.numero + " - " + historicoMatricula.organograma.descricao
  } else if ("GRUPO_FUNCIONAL" == quebra.toString()) {
    quebraDescricao = "Grupo funcional: " + historicoMatricula.grupoFuncional.descricao
  } else if ("SECRETARIA" == quebra.toString()) {
    quebraDescricao = UtilParam.retornaDescricaoQuebraSecretariaGabarito(historicoMatricula.organograma)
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
  }
  
  //imprimir "quebraDescricao: " + quebraDescricao
  
  
  resultado << [
    grupoFuncional: historicoMatricula.grupoFuncional.descricao,
    organogramaNum: historicoMatricula.organograma.numero,
    organogramaNivel: historicoMatricula.organograma.nivel,
    idBancoFuncionario: historicoMatricula.id,
    codigoFuncionario: historicoMatricula.codigoMatricula.numero,
    contratoFuncionario: historicoMatricula.codigoMatricula.contrato,
    nomeSocial: getNomeSocial(historicoMatricula.pessoa.id),
    nomeFuncionario: nomeSocial ?: historicoMatricula.pessoa.nome,
    nomeFuncionarioSorted: removerAcentos(historicoMatricula.pessoa.nome.toLowerCase()),
    dataNascimento: historicoMatricula.pessoa.dataNascimento.formatar('dd/MM/yyyy'),
    dataNascimentoSorted: historicoMatricula.pessoa.dataNascimento,
    cargoFuncionario: cargoEfetivoFuncionario ?: cargoComissionadoFuncionario ?:"Não definido",
    vinculoEmpregaticio: historicoMatricula.funcionario.vinculoEmpregaticio.descricao,
    lotacaoPrincipal: retornaLotacaoPrincipal(historicoMatricula.id),
    nivel: historicoMatricula.funcionario.nivelSalarial.descricao,
    classeReferencia: historicoMatricula.funcionario.classeReferencia.classe + " - " + historicoMatricula.funcionario.classeReferencia.referencia,
    unidadePagamento: tratarUnidadePagamento(historicoMatricula.funcionario.unidadePagamento),
    salarioContratual: historicoMatricula.rendimentoMensal,
    imprimirSalarioContratual: imprimirSalarioContratual != null ? imprimirSalarioContratual.toString() : '',
    horasMes: historicoMatricula.funcionario.quantidadeHorasMes,
    numeroFilhoMatricula: quantidadeFilhoMatricula(historicoMatricula),
    situacaoMatricula: tratarSituacaoFuncionario(historicoMatricula.situacao),
    dataAdmissao: historicoMatricula.dataInicioContrato.formatar('dd/MM/yyyy'),
    dataAdmissaoSorted: historicoMatricula.dataInicioContrato,
    ultimoSalarioLiquido: buscaUltimoSalarioLiquido(historicoMatricula),
    imprimirRendimentoMensal: imprimirRendimentoMensal != null ? imprimirRendimentoMensal.toString() : '',
    quebra: quebraDescricao,
    dependenteIrrf: (contadorDependenteIrrf).toString(),
  ]
}

//ORDENAÇÃO E QUEBRAS
if (quebra != null) {
  if(ordem != '' || ordem == ''){
    resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra ?: o1."${ordem}" <=> o2."${ordem}"}
  } else {
    resultado = resultado.sort { o1, o2 -> o1.quebra <=> o2.quebra }
  }
  
}else{
  if(ordem != '' || ordem == ''){
    resultado = resultado.sort { o1, o2 -> o1."${ordem}" <=> o2."${ordem}" }
  }
}
//Inserir linha
resultado.each() { resultado ->
  //imprimir "resultado: " + resultado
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


def formatarData(dataEmissao) {
  DATA = dataEmissao.formatar('yyyy-MM-dd')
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

def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

retornar fonte
dadosRelatorio = []

esquema = [
  matricula      		: Esquema.caracter,
  nome		     		: Esquema.caracter,
  unidadePagamento      : Esquema.caracter,
  tipoPagamento		    : Esquema.caracter,
  agencia	     		: Esquema.caracter,
  conta		     		: Esquema.caracter,
  situacao	     		: Esquema.caracter,
  admissao	     		: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteMatriculas = Dados.pessoal.v2.matriculas;


// Parâmetro situação matricula
contador = 0
situacaoSelecao = []
percorrer (parametros.situacaoSelecao.selecionados) {
  situacaoSelecao << item.valor
  contador++
    }

se(contador == 0){
  situacaoSelecao = nulo
}

// Parâmetro tipos matricula
contador = 0
tipoMatriculaSelecao = []
percorrer (parametros.tipoMatriculaSelecao.selecionados) {
  tipoMatriculaSelecao << item.valor
  contador++
    }

se(contador == 0){
  tipoMatriculaSelecao = nulo
}

// Parâmetro organograma
contador = 0
organogramaSelecao = []
percorrer (parametros.organogramaSelecao.selecionados) {
  organogramaSelecao << item.valor
  contador++
    }

se(contador == 0){
  organogramaSelecao = nulo
}

//Parâmetro de matricula
contador = 0
matriculaSelecao = []
percorrer(parametros.matriculaSelecao.selecionados) {
  matriculaSelecao << item.valor
  contador++
    }

se (contador == 0) {
  matriculaSelecao = nulo
}

// Parâmetro Seleção Avançada
contador = 0
selecoesSelecao = []
percorrer (parametros.selecaoAvancada.selecionados) {
  selecoesSelecao << item.valor
  contador++
    }

se(contador == 0){
  selecoesSelecao = nulo
}


criterioFolha = Criterio.onde('id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('situacao').contidoEm(situacaoSelecao)
.e('tipo').contidoEm(tipoMatriculaSelecao)
.e('organograma.id').contidoEm(organogramaSelecao, [delimitador: ''])
//.e('competencia').igual(competencia.formatar("yyyy-MM"));

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])


dadosMatriculas = fonteMatriculas.busca(criterio: criterioFolha,campos: "contaBancariaPagamento(agencia(numero), numero, digito), codigoMatricula(numero, contrato, digitoVerificador), pessoa(nome), situacao, dataInicioContrato, funcionario(unidadePagamento, quantidadeHorasMes), formaPagamento", parametros:[selecaoAvancada: criterioSelecaoAvancada])

percorrer (dadosMatriculas) { item ->
  dadosRelatorio << [
    matricula      		: item.codigoMatricula.numero+'/'+item.codigoMatricula.contrato,
    nome		     	: item.pessoa.nome,
    unidadePagamento    : tratarUnidadePagamento(item.funcionario.unidadePagamento),
    tipoPagamento		: tratarFormaPagamento(item.formaPagamento),
    agencia	     		: item.contaBancariaPagamento.agencia.numero,
    conta		     	: item.contaBancariaPagamento.numero+'-'+item.contaBancariaPagamento.digito,
    situacao	     	: tratarSituacaoFuncionario(item.situacao),
    admissao	     	: item.dataInicioContrato.formatar('dd/MM/yyyy')
  ]
}

percorrer (dadosRelatorio){
  imprimir item
  fonte.inserirLinha(item)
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
    'AFASTADO'   		 	: 'Afastado',
    'APOSENTADO' 		 	: 'Aposentado',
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
    'CREDITO_EM_CONTA': 'Créd. Conta',
    'CHEQUE'          : 'Cheque',
    'DINHEIRO'        : 'Dinheiro'
  ]
  return formaPagMap[formaPagamento] ? formaPagMap[formaPagamento] : ''
}

retornar fonte
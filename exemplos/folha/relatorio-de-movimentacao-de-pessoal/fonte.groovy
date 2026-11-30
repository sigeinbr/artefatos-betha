UtilParam = importar("utilitario_parametro")

esquema = [
  quebra			: Esquema.caracter,
  quebraDescricao	: Esquema.caracter,
  totalFunc		: Esquema.caracter,
  idMovimento		: Esquema.caracter,
  idFuncionario	: Esquema.caracter,
  nomeFuncionario	: Esquema.caracter,
  sequencial		: Esquema.caracter,
  dataMovimento	: Esquema.caracter,
  tipoMovimento	: Esquema.caracter,
  numeroAto		: Esquema.caracter,
  classificacao	: Esquema.caracter,
  dataCriacao		: Esquema.caracter,
  dataVigorar		: Esquema.caracter
]

//------------------ Inicialização de variaveis e parametros -----------------------------------
fonte = Dados.dinamico.v2.novo(esquema)
fonteMovimentacao = Dados.pessoal.v2.movimentacao
dataInicial = (parametros.dataInicial.valor)
dataFinal = (parametros.dataFinal.valor)
quebra = "FUNCIONARIO"
classificacaoAtoMatricula = parametros.classificacaoAtoMatricula.selecionado ? parametros.classificacaoAtoMatricula.selecionado : false
tipoMovimentacao = parametros.tipoMovimentacao.selecionado ? parametros.tipoMovimentacao.selecionado : false

//---------------------------------------------------------------------------------

// -------------------------- Parâmetro de Matrículas -----------------------
contadormatriculaSelecao = 0
matriculaSelecao = []
percorrer(parametros.matriculaSelecao.selecionados) { matricula ->
  matriculaSelecao << matricula.valor
  contadormatriculaSelecao++
    }
if (contadormatriculaSelecao == 0) {
  matriculaSelecao = false
}
//---------------------------------------------------------------------------------

//------------------ Carrega dados da movimentação de matriculas ------------------
camposBusca = "id, tipoMovimentacaoPessoal(id, descricao, classificacao), tipoMovimentacao, dataMovimentacao, ato(tipo(id, descricao, classificacao), id, dataCriacao, dataVigorar,  dataResolucao, numeroOficial), matricula(id, codigoMatricula(numero, contrato, digitoVerificador), pessoa(nome))"
criterioBusca = Criterio.onde('dataMovimentacao').maiorOuIgualQue(dataInicial, [formatacao: 'yyyy-MM-dd']).e('dataMovimentacao').menorOuIgualQue(dataFinal, [formatacao: 'yyyy-MM-dd'])

//Adicionar criterio de classificação do ato na busca
if(classificacaoAtoMatricula){
  criterioBusca = criterioBusca.e('ato.tipo.classificacao').igual(classificacaoAtoMatricula.toString())
}
//Adicionar criterio de tipo de movimento
if(tipoMovimentacao){
  criterioBusca = criterioBusca.e('tipoMovimentacao').igual(tipoMovimentacao.toString())
}
//Adicionar criterio de matriculas
if(matriculaSelecao){
  criterioBusca = criterioBusca.e('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
}

selecaoAvancada = parametros.selecaoAvancada.selecionados.join(', ')
filtroParametros = ["selecaoAvancada": ""]

//Adicionar parâmetro de seleção avançada
if (selecaoAvancada) {
  filtroSelecaoAvancada = Criterio.onde('id').contidoEm(selecaoAvancada, [delimitador: ''])
  filtroParametros = ["selecaoAvancada": filtroSelecaoAvancada]
}

//imprimir criterioBusca
dadosMovimentacao = fonteMovimentacao.busca(campos: camposBusca, criterio: criterioBusca, parametros:filtroParametros)

//---------------------------------------------------------------------------------
def normalizar(nome) {
  return nome.toUpperCase().replaceAll("[ÁÀÃÂ]", "A")
  .replaceAll("[ÉÈÊ]", "E")
  .replaceAll("[ÍÌÎ]", "I")
  .replaceAll("[ÓÒÕÔ]", "O")
  .replaceAll("[ÚÙÛ]", "U")
  .replaceAll("[Ç]", "C")
}

//------------------ Ordenação do relatorio ---------------------------------------
ordem = parametros.ordem.selecionado ? parametros.ordem.selecionado.toString() : "Código"
if("Código" == ordem) {
  dadosMovimentacaoSorted =  dadosMovimentacao.sort{o1, o2 -> o1.matricula.codigoMatricula.numero <=> o2.matricula.codigoMatricula.numero}  
} else {
  dadosMovimentacaoSorted =  dadosMovimentacao.sort{o1, o2 -> normalizar(o1.matricula.pessoa.nome) <=> normalizar(o2.matricula.pessoa.nome)}  
}

//---------------------------------------------------------------------------------


contador = 0
funcionario = 0
percorrer (dadosMovimentacaoSorted) { itemMovimentacao2 -> 
  funcionarioAtual = itemMovimentacao2.matricula.id
  
  if(funcionario != funcionarioAtual) {
    contador = contador + 1
    funcionario = funcionarioAtual
  }
}

percorrer (dadosMovimentacaoSorted) { itemMovimentacao ->
  if(itemMovimentacao.tipoMovimentacaoPessoal){
    fonte.inserirLinha(
      quebra			: itemMovimentacao.matricula.id,
      quebraDescricao	: (itemMovimentacao.matricula.codigoMatricula.numero + (itemMovimentacao.matricula.codigoMatricula.contrato ? "/" + itemMovimentacao.matricula.codigoMatricula.contrato : " ")).toString(),
      totalFunc		: contador,
      idMovimento		: itemMovimentacao.id,
      idFuncionario	: itemMovimentacao.matricula.id.toString(),
      nomeFuncionario	: itemMovimentacao.matricula.pessoa.nome,
      sequencial		: itemMovimentacao.matricula.id.toString(),
      dataMovimento	: itemMovimentacao.dataMovimentacao.formatar('dd/MM/yyyy'),
      tipoMovimento	: tratarTipoMovimentacao(itemMovimentacao.tipoMovimentacao),
      numeroAto		: itemMovimentacao.ato.numeroOficial ? itemMovimentacao.ato.numeroOficial.toString(): " ",
      classificacao	: itemMovimentacao.ato.tipo.classificacao ? itemMovimentacao.ato.tipo.classificacao : " ",
      dataCriacao		: itemMovimentacao.ato ? itemMovimentacao.ato.dataCriacao.formatar('dd/MM/yyyy') : " ",
      dataVigorar		: itemMovimentacao.ato ? itemMovimentacao.ato.dataVigorar.formatar('dd/MM/yyyy')  : " "
    )	
  }   
}

def tratarTipoMovimentacao(movimentacao) {
  movimentacaoMap = [
    'PRORROGACAO':					'Prorrogação',
    'AFASTAMENTO': 					'Afastamento',
    'RESCISAO': 					'Rescisão',
    'ADMISSAO_ESTAGIARIO': 			'Admissão de estagiário',
    'OCORRENCIA_DISCIPLINAR': 		'Ocorrência disciplinar',
    'APOSENTADORIA_PENSAO': 		'Aposentadoria e pensão',
    'ADMISSAO_PENSIONISTA': 		'Admissão de pensionista',
    'ADMISSAO_FUNCIONARIO': 		'Admissão de funcionário',
    'FUNCAO_GRATIFICADA': 			'Função gratificada',
    'ADMISSAO_APOSENTADO': 			'Admissão de aposentado',
    'CONCESSAO_LICENCA': 			'Concessão de licença-prêmio',
    'AVERBACAO_LICENCA_PREMIO': 	'Averbação de licença prêmio',
    'AVERBACAO_ADICIONAL': 			'Averbação de adicional',
    'NENHUMA': 						'Nenhuma',
    'ADICIONAIS': 					'Adicionais',
    'ADMISSAO': 					'Admissão',
    'ADVERTENCIA': 					'Advertência',
    'ALTERACAO_SALARIAIS': 			'Alterações salariais',
    'ALTERACAO_CARGO': 				'Alterações de cargo',
    'AVERBACAO_TEMPO_SERVICO': 		'Averbação de tempo de serviço',
    'RESCISAO_CONTRATO_TEMPORARIO':	'Rescisão (Contrato Temporário)',
    'ELOGIO': 						'Elogio',
    'FELECIMENTO': 					'Falecimento',
    'FERIAS': 						'Férias',
    'REINTEGRACAO': 				'Reintegração',
    'REVISAO_APOSENTADORIA': 		'Reversão de aposentadoria',
    'SAIDA_CARGO': 					'Saída do cargo',
    'SUSPENSAO': 					'Suspensão',
    'TRANSFERENCIA_RECEBIDO': 		'Transferência (recebido)',
    'TRANSFERENCIA_CEDIDO': 		'Transferência (cedido)',
    'USUFRUTO_LICENCA_PREMIO': 		'Usufruto licença-prêmium',
    'ALTERACAO_CARGO_COMISSIONADO': 'Alterações de cargo comissionado'
  ]
  return movimentacaoMap[movimentacao] ? movimentacaoMap[movimentacao] : ''
}

retornar fonte

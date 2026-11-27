esquema = [
  anoSolicitacaoFornecimento: Esquema.inteiro,
  numeroSolicitacaoFornecimento: Esquema.inteiro,
  dataSolicitacaoFornecimento: Esquema.data,
  valorTotalSolicitacaoFornecimento: Esquema.numero,
  numeroRecebimento: Esquema.inteiro,
  dataRecebimentoProvisoria: Esquema.data,
  dataRecebimentoDefinitiva: Esquema.data,
  valorTotalRecebimento: Esquema.numero,
  observacao: Esquema.caracter,
  organograma: Esquema.caracter,
  numeroItem: Esquema.inteiro,
  descricaoItem: Esquema.caracter,
  qtdeItem: Esquema.numero,
  valorUnitarioItem: Esquema.numero,
  valorTotalItem: Esquema.numero,
  fornecedorNome: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

p_entidade = parametros.p_entidade.valor
p_numeroSolicitacao = parametros.p_numeroSolicitacao.selecionados?.valor?:['']
p_ano = parametros.p_ano.valor

def numerosSolicitacoesFornecimento = [] 

imprimir p_numeroSolicitacao
p_numeroSolicitacao.each{ numeroSolicitacaoFornecimento ->
numerosSolicitacoesFornecimento << numeroSolicitacaoFornecimento.toInteger()
}

fonteContratos = Dados.contratos.v1

camposItens = "quantidade, valorTotal, entidade(id), solicitacaoFornecimentoRecebimento(numero, dataProvisoria, dataDefinitiva, observacao, solicitacaoFornecimento(parametroExercicio(exercicio), numero, dataSolicitacao, vlTotalSolFornec, organograma(descricao))), solicitacaoFornecimentoItem(numero, quantidade, valorUnitario, valorTotal, material(descricaoCompleta), solicitacaoFornecimento(fornecedor(pessoa(nome))))"
criterioItens = "entidade.id =${p_entidade}"
dadosItens = fonteContratos.solicitacoesFornecimento.recebimentos.itens.busca(criterio: criterioItens, campos: camposItens)

def linha = []
imprimir numerosSolicitacoesFornecimento

dados = dadosItens.findAll{it -> 
  	imprimir "Primeiro " + it
  (  
  it.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.parametroExercicio.exercicio == p_ano 
    && 
  numerosSolicitacoesFornecimento.contains(it.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.numero)
)}

somatorios = dados.groupBy({it -> [
  it.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.parametroExercicio.exercicio,
  it.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.numero,
  it.solicitacaoFornecimentoRecebimento.numero
]}).collect{ k, v -> [
  exercicioSolicitacaoFornecimento: v.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.parametroExercicio.exercicio[0],
  numeroSolicitacaoFornecimento: v.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.numero[0],
  numeroRecebimento: v.solicitacaoFornecimentoRecebimento.numero[0],
  valorTotalRecebimento: v.valorTotal.sum()
]}

dados.sort{it.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.numero}.each{ itens -> 
  def dataProvisoria = null
  def dataDefinitiva = null
  def valorTotalRecebimento = 0.0 
  if(itens.solicitacaoFornecimentoRecebimento.dataProvisoria.ano != 1800) {
    dataProvisoria = itens.solicitacaoFornecimentoRecebimento.dataProvisoria
  }
  if(itens.solicitacaoFornecimentoRecebimento.dataDefinitiva.ano != 1800) {
    dataDefinitiva = itens.solicitacaoFornecimentoRecebimento.dataDefinitiva
  }  
  somatorios.findAll{it -> (
    it.exercicioSolicitacaoFornecimento == itens.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.parametroExercicio.exercicio && 
    it.numeroSolicitacaoFornecimento == itens.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.numero && 
    it.numeroRecebimento == itens.solicitacaoFornecimentoRecebimento.numero
  )}.any{ valor ->
    valorTotalRecebimento = valor.valorTotalRecebimento?:0.0
  } 
  linha = [
    anoSolicitacaoFornecimento: itens.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.parametroExercicio.exercicio,
    numeroSolicitacaoFornecimento: itens.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.numero,
    dataSolicitacaoFornecimento: itens.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.dataSolicitacao,
    valorTotalSolicitacaoFornecimento: itens.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.vlTotalSolFornec,
    numeroRecebimento: itens.solicitacaoFornecimentoRecebimento.numero,
    dataRecebimentoProvisoria: dataProvisoria,
    dataRecebimentoDefinitiva: dataDefinitiva,
    valorTotalRecebimento: valorTotalRecebimento,
    observacao: itens.solicitacaoFornecimentoRecebimento.observacao?:"",
    organograma: itens.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento?.organograma?.descricao?:"",
    numeroItem: itens.solicitacaoFornecimentoItem.numero,
    descricaoItem: itens.solicitacaoFornecimentoItem.material.descricaoCompleta,
    qtdeItem: itens.quantidade,
    valorUnitarioItem: itens.solicitacaoFornecimentoItem.valorUnitario,
    valorTotalItem: itens.valorTotal,
    fornecedorNome: itens.solicitacaoFornecimentoItem.solicitacaoFornecimento.fornecedor.pessoa.nome
  ] 
  imprimir linha  
  fonte.inserirLinha(linha)  
}

retornar fonte
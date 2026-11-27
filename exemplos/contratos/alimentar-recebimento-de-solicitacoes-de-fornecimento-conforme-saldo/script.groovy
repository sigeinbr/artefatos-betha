// Parâmetros
p_entidade = parametros.p_entidade.selecionado.valor
p_dataInicial = parametros.p_dataInicial.valor
p_dataFinal = parametros.p_dataFinal.valor
p_fornecedor = parametros.p_fornecedor?.selecionado?.valor?:nulo
p_processo = parametros.p_processo?.selecionado?.valor?:nulo
p_contratacao = parametros.p_contratacao?.selecionado?.valor?:nulo
p_organograma = parametros.p_organograma?.selecionado?.valor?:nulo
dataHoje = Datas.hoje()

se(p_dataFinal > dataHoje){
  suspender("A data final informada é maior que a data de execução.")
}
p_dataInicial = parametros.p_dataInicial.valor.formatar("yyyy-MM-dd")
p_dataFinal = parametros.p_dataFinal.valor.formatar("yyyy-MM-dd")

//Campos nulos
totalRecebimentos = 0;
totalItens = 0;
totalErros = 0;

//Critério
criterio = "entidade.id = $p_entidade and dataSolicitacao >= $p_dataInicial and dataSolicitacao <= $p_dataFinal and vlTotalSolFornec != 0 and situacao not in ('CONCLUIDO')"

se(p_fornecedor){
  criterio += " and fornecedor.id = $p_fornecedor"
}
se(p_processo){
  filtroProc = "entidade.id = $p_entidade and id = $p_processo"
  dadosProc = Dados.compras.v1.processosAdministrativos.busca(campos: "numeroProcesso, parametroExercicio(exercicio)", criterio: filtroProc, primeiro:true)
  
  criterio += " and contratacao.numeroProcesso = $dadosProc.numeroProcesso and contratacao.anoProcesso = $dadosProc.parametroExercicio.exercicio" 
}
se(p_contratacao){
  criterio += " and contratacao.id = $p_contratacao"
}
se(p_organograma){
 criterio += " and organograma.id = $p_organograma" 
}
imprimir "Filtro --> $criterio"

// Criar o recebimento
imprimir "---"
tentar {
  dadosSolicitacoesFornecimento = Dados.contratos.v1.solicitacoesFornecimento.busca(criterio: criterio,campos: "parametroExercicio(exercicio), contratacao(id), id, numero, dataSolicitacao, vlTotalSolFornec", ordenacao: "dataSolicitacao asc,numero asc")//.collect{it}.count{it.numero}
  
  percorrer(dadosSolicitacoesFornecimento) { dadosRec ->
    imprimir "Buscando a solicitação de fornecimento até a data final informada e que possui saldo"
    imprimir "Solicitação de fornecimento --> $dadosRec.numero/$dadosRec.parametroExercicio.exercicio"
    conteudoRecebimento = [
      solicitacao: [
        id: dadosRec.id
      ],
      numero: 1,
      nomeResponsavel: "Rotina de recebimento automático",
      houveDesconto: false,
      houveRetencaoTributaria: false,
      dataProvisoria: "",
      dataDefinitiva: dadosRec.dataSolicitacao.formatar("yyyy-MM-dd"),
      observacao: ""
    ]
    
    url = "https://services.contratos.betha.cloud/contratacao-services/api/exercicios/${dadosRec.parametroExercicio.exercicio}/contratacoes/${dadosRec.contratacao.id}/solicitacoes/${dadosRec.id}/recebimentos"
    
    imprimir "Inserindo recebimento com os dados $conteudoRecebimento";
    requisicao = Http.servico(url).chaveIntegracao(Variavel.token)
    requisicao = requisicao.POST(conteudoRecebimento, Http.JSON)
    totalRecebimentos++
      
      // Criar o item com o valor total da solicitação de fornecimento
      
      imprimir "---"    
    imprimir "Buscando o id do recebimento criado"
    filtroRecebimentos = "entidade.id = $p_entidade and solicitacaoFornecimento.id = $dadosRec.id"
    dadosRecebimentos = Dados.contratos.v1.solicitacoesFornecimento.recebimentos.busca(campos: "id", criterio: filtroRecebimentos, primeiro: true)
    imprimir "id do Recebimento --> $dadosRecebimentos.id"
    
    imprimir "Buscando os dados do item da solicitação de fornecimento"
    filtroItens = "entidade.id = $p_entidade and solicitacaoFornecimento.id = $dadosRec.id"
    dadosItens = Dados.contratos.v1.solicitacoesFornecimento.itens.busca(criterio: filtroItens,campos: "solicitacaoFornecimento(parametroExercicio(exercicio), contratacao(id), id), quantidade, valorTotal, id, numero")
    
    percorrer (dadosItens) { itemItens ->
      //imprimir itemItens
      
      conteudoItem = [
        solicitacaoRecebimento: [
          id: itemItens.solicitacaoFornecimento.id
        ],
        solicitacaoFornecimentoItem: [
          id: itemItens.id
        ],
        quantidade: itemItens.quantidade,
        desconto: 0,
        valorTotal: itemItens.valorTotal
      ]
      
      url = "https://services.contratos.betha.cloud/contratacao-services/api/exercicios/${itemItens.solicitacaoFornecimento.parametroExercicio.exercicio}/contratacoes/${itemItens.solicitacaoFornecimento.contratacao.id}/solicitacoes/${itemItens.solicitacaoFornecimento.id}/recebimentos/${dadosRecebimentos.id}/itens"
      
      imprimir "Inserindo item com os dados $conteudoItem";
      requisicao = Http.servico(url).chaveIntegracao(Variavel.token)
      requisicao = requisicao.POST(conteudoItem, Http.JSON)
      //requisicao.imprimir()
      totalItens++
        }
    imprimir "---"
  }
} tratar {
  totalErros++
    suspender("Erro ao cadastrar o recebimento ou item [$excecao]");     
} finalizar {
  imprimir "---"
  imprimir "Finalizado!"
  imprimir "Recebimentos cadastrados: $totalRecebimentos"
  imprimir "Itens cadastrados: $totalItens"
  imprimir "Erros na execução: $totalErros"
}
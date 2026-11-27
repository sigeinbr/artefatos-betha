/*Parâmetros:
Nome: idIntegracao
Descrição: idIntegracao
Tipo do dado: inteiro
Obrigatório: Sim
*/

// Criar o parâmetro com nome "idIntegracao" do tipo inteiro e obrigatório.

id = parametros.idIntegracao.valor;
fonteIntegracoesPatrimonioDados = Dados.contratos.v1.integracoesPatrimonioDados;
fonteDesdobramentos = Dados.contratos.v1.interacoesContabilidade.desdobramentos;
fonteIntegracoesPatrimonioDadosItens = Dados.contratos.v1.integracoesPatrimonioDados.itens;
fonteInteracoesContabilidade = Dados.contratos.v1.interacoesContabilidade;
fieldsDadosIntegracaoPatrimonio = "id,idIntegracao,contratacao(id,origem,anoProcesso, numeroProcesso, fornecedor(id),entidadePA(id)),recebimento(id,numero,dataProvisoria,dataDefinitiva,solicitacaoFornecimento(fornecedor(id), ano, numero, id,numero ,organograma(id)),entidade(id),entidadeDestinoPatrimonio(id)),entidade(id)";
resultDadosIntegracaoPatrimonio = fonteIntegracoesPatrimonioDados.busca(criterio: "id = " + id, campos: fieldsDadosIntegracaoPatrimonio);
dados = [];

percorrer(resultDadosIntegracaoPatrimonio) { dadoIntegracaoPatrimonio ->
  anoRecebimento = '';
  dataAquisAuxiliar = nulo;
  se (!dadoIntegracaoPatrimonio.recebimento.dataDefinitiva || Datas.formatar(dadoIntegracaoPatrimonio.recebimento.dataDefinitiva,'yyyy-MM-dd') != '1800-01-01') {
    dataAquisAuxiliar = Datas.formatar(dadoIntegracaoPatrimonio.recebimento.dataDefinitiva,'yyyy-MM-dd');
  } senao {
    anoRecebimento = '/' + Datas.ano(dadoIntegracaoPatrimonio.recebimento.dataProvisoria);
    dataAquisAuxiliar = Datas.formatar(dadoIntegracaoPatrimonio.recebimento.dataProvisoria,'yyyy-MM-dd');
  }
  
  numeroAnoProcesso = nulo;
  idEntidadeProcAdm = nulo;
  numeroAnoSolicitacao  = dadoIntegracaoPatrimonio.recebimento.solicitacaoFornecimento.numero + '/' + dadoIntegracaoPatrimonio.recebimento.solicitacaoFornecimento.ano;
	imprimir numeroAnoSolicitacao
  
  se(dadoIntegracaoPatrimonio.contratacao.origem != null && dadoIntegracaoPatrimonio.contratacao.origem != "SEM_PROCESSO") {
    idEntidadeProcAdm = dadoIntegracaoPatrimonio.contratacao.entidadePA.id;
    numeroAnoProcesso = dadoIntegracaoPatrimonio.contratacao.numeroProcesso + '/' + dadoIntegracaoPatrimonio.contratacao.anoProcesso;
  }
  
  idRecebimento = dadoIntegracaoPatrimonio.recebimento.id;
  idSolicitacaoFornecimento = dadoIntegracaoPatrimonio.recebimento.solicitacaoFornecimento.id;
  idContratacao = dadoIntegracaoPatrimonio.contratacao.id;

  nroAnoEmpenho = ' ';
  
  dadosInteracoesContabilidade = fonteInteracoesContabilidade.busca(criterio: "solicitacaoFornecimento.id = $idSolicitacaoFornecimento",campos: "id", primeiro: true);
 
  idInteracao = dadosInteracoesContabilidade.id;
  
  if(idInteracao != nulo) {
    dadosDesdobramentosEmpenhos = fonteDesdobramentos.busca(criterio:"interacaoContabilidade.id = $idInteracao", campos: "empenhoContabilidade(numeroEmpenho,anoEmpenho), recebimento(solicitacaoFornecimento(id))", primeiro:true);
    
    numEmpenhoContabilidade = dadosDesdobramentosEmpenhos.empenhoContabilidade.numeroEmpenho?:0;
    
    if(dadosDesdobramentosEmpenhos != nulo && dadosDesdobramentosEmpenhos.empenhoContabilidade != nulo && numEmpenhoContabilidade > 0) {
          nroAnoEmpenho = dadosDesdobramentosEmpenhos.empenhoContabilidade.numeroEmpenho + '/' + dadosDesdobramentosEmpenhos.empenhoContabilidade.anoEmpenho;
    }
  }
  
  dadosIntegracao = [ 
    codIntegracao: dadoIntegracaoPatrimonio.idIntegracao,
    dataAquisicao: dataAquisAuxiliar,
    idFornecedor: dadoIntegracaoPatrimonio.recebimento.solicitacaoFornecimento.fornecedor.id,
    numeroAnoProcesso: numeroAnoProcesso,
    numeroAnoSolicitacao: numeroAnoSolicitacao,
    idOrganograma: dadoIntegracaoPatrimonio.recebimento.solicitacaoFornecimento.organograma.id,
    numeroAnoRecebimento: dadoIntegracaoPatrimonio.recebimento.numero + anoRecebimento,
    idEntidadeOrigem: dadoIntegracaoPatrimonio.recebimento.entidade.id,
    idEntidadeDestino: dadoIntegracaoPatrimonio.recebimento.entidadeDestinoPatrimonio.id,
    numeroAnoEmpenho: nroAnoEmpenho
  ];
    
  resultIntegracoesPatrimonioDadosItens = fonteIntegracoesPatrimonioDadosItens.busca(criterio: "integracaoPatrimonioDados.id = " + id, campos: "id,itemSolicitacao(valorUnitario,especificacao(material(grupo(descricao), classe(id, descricao)), descricao)),itemRecebimento(quantidade)");
  itensRecebimento = [];
  percorrer(resultIntegracoesPatrimonioDadosItens) { integracaoPatrimonioDadosItem ->
    itensRecebimento << [
      descricao: integracaoPatrimonioDadosItem.itemSolicitacao.especificacao.descricao.esquerda(1000),
      codClasse: integracaoPatrimonioDadosItem.itemSolicitacao.especificacao.material.classe.id,
      descricaoGrupo: integracaoPatrimonioDadosItem.itemSolicitacao.especificacao.material.grupo.descricao,
      descricaoClasse: integracaoPatrimonioDadosItem.itemSolicitacao.especificacao.material.classe.descricao,
      quantidade: integracaoPatrimonioDadosItem.itemRecebimento.quantidade,
      valorUnitario: integracaoPatrimonioDadosItem.itemSolicitacao.valorUnitario
    ];
  }
  
  resultComprovantesRecebimento = Dados.contratos.v1.solicitacoesFornecimento.recebimentos.comprovantes.busca(criterio: "solicitacaoFornecimentoRecebimento.id = " + idRecebimento, campos: "comprovante(numeroComprovante,tipoComprovante(id))");
  idsComprovantes = [];
  idsTipoComprovantes = [];
  percorrer(resultComprovantesRecebimento) { comprovanteRecebimento ->
    idsComprovantes << [
      id: comprovanteRecebimento.comprovante.numeroComprovante
    ];
    
    idsTipoComprovantes << [
      idTipo: comprovanteRecebimento.comprovante.tipoComprovante.id
    ];
  }
  
  dadosIntegracao << [itens: itensRecebimento];
  dadosIntegracao << [numeroComprovante: idsComprovantes];
  dadosIntegracao << [tipoComprovante: idsTipoComprovantes];
  dados << dadosIntegracao;
  
  imprimir 'dados: ' + dados
  se(dados != []) {
    fonteIntegracoesPatrimonioDados.cria(parametros: [idIntegracao: id], conteudo: dados);
  }
}

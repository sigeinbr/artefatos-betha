/*
SCRIPT PARA DELETAR DADOS DA MIGRACAO.
*/

entidade = parametros.entidade.selecionado.valor;
exercicio = parametros.exercicio.valor;
authorization = parametros.authorization.valor;
atualizar = parametros.atualizar.selecionados.valor;
almoxarifado = parametros.almoxarifado.selecionado.valor;

se("SAIDAS" in atualizar){  
  fonteSaidaMaterial = Dados.almoxarifado.v1.saidaMaterial; 
  criterio = "almoxarifado.id = $almoxarifado and situacaoSaida = 'EDICAO'"
  campos = "numeroSaida, entidade.id, almoxarifado(id), id, naturezaMovimentacao(id), responsavel(id), responsavelRetirada(id), dataSaida, observacao, situacaoSaida, organograma.id"
  dadosSaidaMaterial = fonteSaidaMaterial.busca(campos: campos, criterio: criterio);
  
  percorrer (dadosSaidaMaterial) { sm ->
    ano = Datas.ano(sm.dataSaida);
    se(Numeros.numero(""+sm.entidade.id) != Numeros.numero(""+entidade) && 
       Numeros.numero(""+exercicio) != Numeros.numero(""+ano) ){
      continuar();
    }
    data = Datas.adicionaSegundos(sm.dataSaida, 1)
    conteudo = [
      id: sm.id,
      almoxarifado: [ id: sm.almoxarifado.id],
      organograma: [id: sm.organograma.id],
      naturezaMovimentacao: [id: sm.naturezaMovimentacao.id],
      responsavel: [id: sm.responsavel.id],
      responsavelRetirada: [id: sm.responsavelRetirada.id],
      dataSaida: data.formatar("yyyy-MM-dd HH:mm:ss"),
      observacao: sm.observacao
    ]
    
    url = "https://almoxarifado.betha.cloud/estoque-services/api/exercicios/$exercicio/almoxarifados/$almoxarifado/saidas/$sm.id"
    requisicao = Http.servico(url);
    requisicao.cabecalho('Authorization', authorization);
    
    imprimir "Numero da saida -> $sm.numeroSaida"
    resposta = requisicao.PUT(conteudo, Http.JSON);
    resposta.imprimir();
    
  }
}
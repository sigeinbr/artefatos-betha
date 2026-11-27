/*
SCRIPT PARA DELETAR DADOS DA MIGRACAO.
*/

entidade = parametros.entidade.valor;
exercicio = parametros.exercicio.valor;
authorization = parametros.authorization.valor;
deletar = parametros.deletar.selecionados.valor;
almoxarifado = parametros.almoxarifado.valor;

se("SAIDAS" in deletar){
  fonteSaidaMaterial = Dados.almoxarifado.v1.saidaMaterial; 
  criterio = "almoxarifado.id = $almoxarifado"
  dadosSaidaMaterial = fonteSaidaMaterial.busca(campos: "entidade.id, id, dataSaida", criterio: criterio, ordenacao: "dataSaida desc");
  percorrer (dadosSaidaMaterial) { sm ->
    ano = Datas.ano(sm.dataSaida);
    se(Numeros.numero(""+sm.entidade.id) != Numeros.numero(""+entidade) && 
       Numeros.numero(""+exercicio) != Numeros.numero(""+ano) ){
      continuar();
    }
    url = "https://almoxarifado.betha.cloud/estoque-services/api/exercicios/$exercicio/almoxarifados/$almoxarifado/saidas/$sm.id"
    requisicao = Http.servico(url);
    requisicao = requisicao.cabecalho('Authorization', authorization);
    resposta = requisicao.DELETE();
    resposta.imprimir();
  }
}

se("ENTRADAS" in deletar){
  fonteEntradaMaterial = Dados.almoxarifado.v1.entradaMaterial; 
  criterio = "almoxarifado.id = $almoxarifado"
  dadosEntradaMaterial = fonteEntradaMaterial.busca(campos: "entidade.id, id, dataEntrada", criterio: criterio, ordenacao: "dataEntrada desc")
  percorrer (dadosEntradaMaterial) { em ->
    data = Datas.ano(em.dataEntrada);
    se(Numeros.numero(""+em.entidade.id) != Numeros.numero(""+entidade) &&
       Numeros.numero(""+exercicio) != Numeros.numero(""+ano) ){
      continuar();
    }
    url = "https://almoxarifado.betha.cloud/estoque-services/api/exercicios/$exercicio/almoxarifados/$almoxarifado/entradas/$em.id"
    requisicao = Http.servico(url);
    requisicao = requisicao.cabecalho('Authorization', authorization);
    resposta = requisicao.DELETE();
    resposta.imprimir();
  }
}
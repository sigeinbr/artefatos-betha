//Importar Componente
componente = importar("util_sigfis_arquivos");

//Definição dos Parametros
loa = parametros.exercicio.selecionado.valor;
exercicio = Dados.contabilidade.v1.loa.busca(criterio: "id = $loa", campos: "exercicio.ano", primeiro:true).exercicio?.ano?:0;
entidade = parametros.entidade.selecionado.valor;
arquivos = parametros.arquivos.selecionados.valor;
mes = parametros.mes.selecionado.valor;
mes = Numeros.numero(mes);

dados = [:]
percorrer(arquivos){
  dados[[id:item]] = [nome: item]
}
validacao = 0;
se(dados[[id:"LICITACA"]]){
  validacao += componente.getArqLicitaca(exercicio, entidade, mes);
}
se(dados[[id:"CONVLIC"]]){
  validacao += componente.getArqConvLict(exercicio, entidade, mes);
}
se(dados[[id:"PUBLIC"]]){
  validacao += componente.getArqPubLic(exercicio, entidade, mes);
}
se(dados[[id:"ITEMLIC"]]){
  validacao += componente.getArqItemLic(exercicio, entidade, mes);
}
se(dados[[id:"PARTLIC"]]){
  validacao += componente.getArqPartLic(exercicio, entidade, mes);
}
se(dados[[id:"CPARTLIC"]]){
  validacao += componente.getArqCPartLic(exercicio, entidade, mes);
}
se(dados[[id:"COTACAO"]]){
  validacao += componente.getArqCotacao(exercicio, entidade, mes);
}
se(dados[[id:"CONTRATO"]]){
  validacao += componente.getArqContrato(exercicio, entidade, mes);
}
se(dados[[id:"ADCONT"]]){
  validacao += componente.getArqAdCont(exercicio, entidade, mes);
}
se(dados[[id:"DISPENSA"]]){
  validacao += componente.getArqDispensa(exercicio, entidade, mes);
}

se(validacao == 1){
  suspender validacao + " Arquivo apresentou erro, favor verificar o log de execução";
}
se(validacao > 1 ){
  suspender validacao + " Arquivos apresentaram erros, favor verificar o log de execução";
}
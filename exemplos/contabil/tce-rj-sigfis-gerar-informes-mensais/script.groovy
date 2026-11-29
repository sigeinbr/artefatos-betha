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
se(dados[[id:"CONTACONT"]]){
  contaCont = componente.getArqContaCont(exercicio, entidade, mes);
  validacao += contaCont;
}
se(dados[[id:"DISPENSA"]]){
  dispensa = componente.getArqDispensa(exercicio, entidade, mes);
  validacao += dispensa;
}
se(dados[[id:"ALTORC"]]){
  altOrc = componente.getArqAltOrc(exercicio, entidade, mes);
  validacao += altOrc;
}
se(dados[[id:"RECLANC"]]){
  recLanc = componente.getArqRecLanc(exercicio, entidade, mes);
  validacao += recLanc;
}
se(dados[[id:"APREVREC"]]){
  aPrevRec = componente.getArqAPrevRec(exercicio, entidade, mes);
  validacao += aPrevRec;
}
se(dados[[id:"MOVCONTA"]]){
  movConta = componente.getArqMovConta(exercicio, entidade, mes);
  validacao += movConta;
}
se(dados[[id:"CONCILIA"]]){
  concilia = componente.getArqConcilia(exercicio, entidade, mes);
  validacao += concilia;
}
se(dados[[id:"EMPENHO"]]){
  empenho = componente.getArqEmpenho(exercicio, entidade, mes);
  validacao += empenho;
}
se(dados[[id:"ESTOREMP"]]){
  estorEmpenho = componente.getArqEstorEmp(exercicio, entidade, mes);
  validacao += estorEmpenho;
}
se(dados[[id:"LIQEMP"]]){
  liqEmpenho = componente.getArqLiqEmp(exercicio, entidade, mes);
  validacao += liqEmpenho;
}
se(dados[[id:"PAGEMP"]]){
  pagEmp = componente.getArqPagEmp(exercicio, entidade, mes);
  validacao += pagEmp;
}
se(dados[[id:"RETENCAO"]]){
  retencoes = componente.getArqRetencao(exercicio, entidade, mes);
  validacao += retencoes;
}
se(dados[[id:"NOTAFISC"]]){
  notaFiscal = componente.getArqNotaFisc(exercicio, entidade, mes);
  validacao += notaFiscal;
}
se(dados[[id:"FOLHAPGT"]]){
  folhaPag = componente.getArqFolhaPgt(exercicio, entidade, mes);
  validacao += folhaPag;
}
se(dados[[id:"DIARIA"]]){
  diarias = componente.getArqDiaria(exercicio, entidade, mes);
  validacao += diarias;
}
se(dados[[id:"DOCDIVER"]]){
  docDiver = componente.getArqDocDiver(exercicio, entidade, mes);
  validacao += docDiver;
}
se(dados[[id:"REGULARIZA"]]){
  regulariza = componente.getArqRegulariza(exercicio, entidade, mes);
  validacao += regulariza;
}
se(dados[[id:"RESTOSAP"]]){
  restosap = componente.getArqRestosPagar(exercicio, entidade, mes);
  validacao += restosap;
}
se(validacao == 1){
  suspender validacao + " Arquivo apresentou erro, favor verificar o log de execução";
}
se(validacao > 1 ){
  suspender validacao + " Arquivos apresentaram erros, favor verificar o log de execução";
}
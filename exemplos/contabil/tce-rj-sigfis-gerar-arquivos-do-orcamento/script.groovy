//Importar Componente
arquivosSIGFIS = importar("util_sigfis_arquivos");

//Definição dos Parametros
loa = parametros.exercicio.selecionado.valor;
exercicio = Dados.contabilidade.v1.loa.busca(criterio: "id = $loa", campos: "exercicio.ano", primeiro:true).exercicio?.ano?:0;
entidade = parametros.entidade.selecionado.valor;
arquivos = parametros.arquivos.selecionados.valor;

dados = [:]
percorrer(arquivos){
  dados[[id:item]] = [nome: item]
}
validacao = 0;
se(dados[[id:"ORGAO"]]){
  Orgao = arquivosSIGFIS.getArqOrgao(exercicio, entidade);
  validacao += Orgao;
}
se(dados[[id:"UNIDORCA"]]){
  UnidOrca = arquivosSIGFIS.getArqUnidOrca(exercicio, entidade);
  validacao += UnidOrca;
}
se(dados[[id:"PROGRAMA"]]){
  Programas = arquivosSIGFIS.getArqPrograma(exercicio, entidade);
  validacao += Programas;
}
se(dados[[id:"PROJATV"]]){
  ProjAtv = arquivosSIGFIS.getArqProjAtv(exercicio, entidade);
  validacao += ProjAtv;
}
se(dados[[id:"ESPREC"]]){
  EspRec = arquivosSIGFIS.getArqEspRec(exercicio, entidade);
  validacao += EspRec;
}
se(dados[[id:"ESPDESP"]]){
  EspDesp = arquivosSIGFIS.getArqEspDesp(exercicio, entidade);
  validacao += EspDesp;
}
se(dados[[id:"FONTE"]]){
  Fonte = arquivosSIGFIS.getArqFonte(exercicio, entidade);
  validacao += Fonte;
}
se(dados[[id:"PREVREC"]]){
  PrevRec = arquivosSIGFIS.getArqPrevRec(exercicio, entidade);
  validacao += PrevRec;
}
se(dados[[id:"DOTACAO"]]){
  Dotacao = arquivosSIGFIS.getArqDotacao(exercicio, entidade);
  validacao += Dotacao;
}
se(validacao == 0){
  //Mensagens.info("Arquivos gerados com sucesso!");
}
se(validacao == 1){
  suspender validacao + " Arquivo apresentou erro, favor verificar o log de execução";
}
se(validacao > 1 ){
  suspender validacao + " Arquivos apresentaram erros, favor verificar o log de execução";
}
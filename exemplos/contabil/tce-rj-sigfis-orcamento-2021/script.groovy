//Importar Componente
arquivosSIGFIS = importar("util_sigfis_arquivos_2021");
funcoesSIGFIS = importar("util_sigfis_funcoes_2021");

//Definição dos Parametros
loa = parametros.exercicio.selecionado.valor;
exercicio = Numeros.numero(parametros.exercicio.selecionado.descricao);
entidade = parametros.entidade.selecionado.valor;
nomeEntidade = parametros.entidade.selecionado.descricao;
arquivos = parametros.arquivos.selecionados.valor;
imprimir "Execução Iniciada"
imprimir "Exercício: $exercicio"
imprimir "Entidade: $entidade $nomeEntidade"
imprimir "Arquivos: $arquivos"

//Mapas e Variáveis
listaValidacoes = [];
unidade_tce = funcoesSIGFIS.getUnidadeTCE(entidade);
se(unidade_tce == "    "){
  listaValidacoes << [
    tipoMsg: 'E',
    msg: "Unidade TCE não preenchido para a entidade: $nomeEntidade.",
    sistema: entidade,
    link: "",
    solucao: "Acessar o cadastro de entidade (Administrando >> Entidades) e preencher o campo adicional 'Unidade TCE'"
  ]
}

se(arquivos.contains("ORGAO")){
  log = arquivosSIGFIS.getArqOrgao(exercicio, entidade);
  percorrer(log){listaValidacoes << item}
}

se(arquivos.contains("UNIDORCA")){
  log = arquivosSIGFIS.getArqUnidOrca(exercicio, entidade);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("PROGRAMA")){
  log = arquivosSIGFIS.getArqPrograma(exercicio, entidade);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("PROJATV")){
  log = arquivosSIGFIS.getArqProjAtv(exercicio, entidade);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("ESPREC")){
  log = arquivosSIGFIS.getArqEspRec(exercicio, entidade);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("ESPDESP")){
  log = arquivosSIGFIS.getArqEspDesp(exercicio, entidade);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("FONTE")){
  log = arquivosSIGFIS.getArqFonte(exercicio, entidade);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("PREVREC")){
  log = arquivosSIGFIS.getArqPrevRec(exercicio, entidade);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("DOTACAO")){
  log = arquivosSIGFIS.getArqDotacao(exercicio, entidade);
  percorrer(log){listaValidacoes << item}
}

nomeArquivo = "SIGFIS_OrcamentoAnual_"+unidade_tce;
if(listaValidacoes.size() > 0){
  logHtml = importar "util.log";
  parametrosHTML = [
    Entidade:   [nome: 'Entidade', valor: entidade],
    Ano:      [nome: 'Exercício', valor: exercicio],
 //   Mes:      [nome: 'Mês', valor: mes],
    Assunto:      [nome: 'Assunto', valor: "SIGFIS - Orçamento Anual"]
  ]
  
  logHtml.insereLogHtml(entidade, 'SIGFIS - Orçamento Anual', listaValidacoes);
  logHtml.montaLogHtml('SIGFIS - Orçamento Anual',parametrosHTML)
  logHtml.salvarHtml(nomeArquivo)
}
Resultado.nome(nomeArquivo);
imprimir "Execução Finalizada"
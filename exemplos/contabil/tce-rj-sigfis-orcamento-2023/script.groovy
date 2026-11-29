// Atualizado por Gabriel Teixeira - SIGEIN - DEV-355 - 13/07/2022

//Importar Componente
arquivosSIGFIS = importar("util_sigfis_arquivos_2023");
funcoesSIGFIS = importar("util_sigfis_funcoes_2023");

//Definição dos Parametros
loa = parametros.exercicio.selecionado.valor;
exercicio = Numeros.numero(parametros.exercicio.selecionado.descricao);
entidade = parametros.entidade.selecionado.valor;
nomeEntidade = parametros.entidade.selecionado.descricao;
arquivos = parametros.arquivos.selecionados.valor;
naturezaDespesa = parametros.naturezaDespesa?.selecionados?.valor?:nulo;
naturezaReceita = parametros.naturezaReceita?.selecionados?.valor?:nulo;

imprimir "despesa: $naturezaDespesa"
imprimir "receita: $naturezaReceita"
imprimir "Execução Iniciada"
imprimir "loa: $loa"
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
  log = arquivosSIGFIS.getArqEspRec(exercicio, entidade, naturezaReceita);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("ESPDESP")){
  log = arquivosSIGFIS.getArqEspDesp(exercicio, entidade, naturezaDespesa);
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

nomeArquivo = "SIGFIS_OrcamentoAnual_"+unidade_tce+'.zip';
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
//Importar Componente
arquivosSIGFIS = importar("util_sigfis_arquivos_2022");
funcoesSIGFIS = importar("util_sigfis_funcoes_2022");

//Definição dos Parametros
loa = parametros.exercicio.selecionado.valor;
exercicio = Dados.contabilidade.v1.loa.busca(criterio: "id = $loa", campos: "exercicio.ano", primeiro:true).exercicio?.ano?:0;
entidade = parametros.entidade.selecionado.valor;
entidade = Numeros.numero(entidade);
arquivos = parametros.arquivos.selecionados.valor;
mes = parametros.mes.selecionado.valor;
mes = Numeros.numero(mes);
vincular_dispensas = parametros.vincular_dispensas.selecionado.valor;
vincular_licitacoes = parametros.vincular_licitacoes.selecionado.valor;
vincular_contratos = parametros.vincular_contratos.selecionado.valor;
unidade_tce = funcoesSIGFIS.getUnidadeTCE(entidade);

//Mapas e Variáveis
listaValidacoes = [];
unidade_tce = funcoesSIGFIS.getUnidadeTCE(entidade);
se(unidade_tce == "    "){
  listaValidacoes << [
    tipoMsg: 'E',
    msg: "Unidade TCE não preenchido para a entidade: $parametros.entidade.selecionado.descricao.",
    sistema: entidade,
    link: "",
    solucao: "Acessar o cadastro de entidade (Administrando >> Entidades) e preencher o campo adicional 'Unidade TCE'"
  ]
}

se(arquivos.contains("CONTACONT")){
  log = arquivosSIGFIS.getArqContaCont(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("DISPENSA")){
  log = arquivosSIGFIS.getArqDispensa(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("ALTORC")){
  log = arquivosSIGFIS.getArqAltOrc(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("RECLANC")){
  log = arquivosSIGFIS.getArqRecLanc(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("APREVREC")){
  log = arquivosSIGFIS.getArqAPrevRec(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("MOVCONTA")){
  log = arquivosSIGFIS.getArqMovConta(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("CONCILIA")){
  log = arquivosSIGFIS.getArqConcilia(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("EMPENHO")){
  log = arquivosSIGFIS.getArqEmpenho(exercicio, entidade, mes, vincular_dispensas, vincular_licitacoes, vincular_contratos);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("ESTOREMP")){
  log = arquivosSIGFIS.getArqEstorEmp(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("LIQEMP")){
  log = arquivosSIGFIS.getArqLiqEmp(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("PAGEMP")){
  log = arquivosSIGFIS.getArqPagEmp(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("RETENCAO")){
  log = arquivosSIGFIS.getArqRetencao(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("NOTAFISC")){
  log = arquivosSIGFIS.getArqNotaFisc(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("FOLHAPGT")){
  log = arquivosSIGFIS.getArqFolhaPgt(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("DIARIA")){
  log = arquivosSIGFIS.getArqDiaria(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("DOCDIVER")){
  log = arquivosSIGFIS.getArqDocDiver(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("REGULARIZA")){
  log = arquivosSIGFIS.getArqRegulariza(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}
se(arquivos.contains("RESTOSAP")){
  log = arquivosSIGFIS.getArqRestosPagar(exercicio, entidade, mes);
  percorrer(log){listaValidacoes << item}
}

nomeArquivo = 'SIGFIS_INFORMES_'+unidade_tce.substituir(" ","_")+'_'+exercicio+Caracteres.direita('00'+mes,2)+'.zip'
if(listaValidacoes.size() > 0){
  logHtml = importar "util.log";
  parametrosHTML = [
    Entidade: [nome: 'Entidade', valor: entidade],
    Ano:      [nome: 'Exercício', valor: exercicio],
    Mes:      [nome: 'Mês', valor: mes],
    Assunto:  [nome: 'Assunto', valor: "SIGFIS - Informes Mensais"]
  ]
  
  logHtml.insereLogHtml(entidade, 'SIGFIS - Informes Mensais', listaValidacoes);
  logHtml.montaLogHtml('SIGFIS - Informes Mensais',parametrosHTML)
  logHtml.salvarHtml(nomeArquivo)
}
Resultado.nome(nomeArquivo);
imprimir "Execução Finalizada"
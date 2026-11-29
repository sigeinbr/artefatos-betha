//Importar Componentes
arquivosSIGFIS = importar("util_sigfis_arquivos_2025")
funcoesSIGFIS = importar("util_sigfis_funcoes_2025")

//Definição dos Parametros
loa = parametros.exercicio.selecionado.valor
exercicio = Numeros.numero(parametros.exercicio.selecionado.descricao)
entidadeId = Numeros.numero(parametros.entidade.selecionado.valor)
arquivos = parametros.arquivos.selecionados.valor
mes = Numeros.numero(parametros.mes.selecionado.valor)

//Mapas e Variáveis
listaValidacoes = []
fonteEntidades = funcoesSIGFIS.getEntidadesById()[[id: entidadeId]]
codigoUnidadeGestora = fonteEntidades?.unidade_tce?:""
entidadeNome = fonteEntidades?.nome?:""
se(codigoUnidadeGestora == ""){
  listaValidacoes << [
    tipoMsg: 'E',
    msg: "Unidade TCE não preenchido para a entidade: $entidadeNome.",
    sistema: entidadeId,
    link: "",
    solucao: "Acessar o cadastro de entidade (Administrando >> Entidades) e preencher o campo adicional 'Unidade TCE'"
  ]
}

imprimir "---- PARÂMETROS -----"
imprimir "loa: $loa"
imprimir "exercicio: $exercicio"
imprimir "entidade: $entidadeId"
imprimir "codigoUnidadeGestora: $codigoUnidadeGestora"
imprimir "arquivos: $arquivos"
/*
se(arquivos.contains("RemessaOrgao")){
  log = arquivosSIGFIS.getRemessaOrgao(exercicio, entidadeId, codigoUnidadeGestora);
  percorrer(log){listaValidacoes << item}
}

se(arquivos.contains("RemessaUnidadeOrcamentaria")){
  log = arquivosSIGFIS.getRemessaUnidadeOrcamentaria(exercicio, entidadeId, codigoUnidadeGestora);
  percorrer(log){listaValidacoes << item}
}

se(arquivos.contains("RemessaPrograma")){
  log = arquivosSIGFIS.getRemessaPrograma(exercicio, entidadeId, codigoUnidadeGestora);
  percorrer(log){listaValidacoes << item}
}
*/
se(arquivos.contains("getRemessaAcaoOrcamentariaComp")){
  log = arquivosSIGFIS.getRemessaAcaoOrcamentariaComp(exercicio, entidadeId, mes, codigoUnidadeGestora);
  percorrer(log){listaValidacoes << item}
}

se(arquivos.contains("getRemessaProgramaComp")){
  log = arquivosSIGFIS.getRemessaProgramaComp(exercicio, entidadeId, mes, codigoUnidadeGestora);
  percorrer(log){listaValidacoes << item}
}
/*
se(arquivos.contains("RemessaAcaoOrcamentaria")){
  log = arquivosSIGFIS.getRemessaAcaoOrcamentaria(exercicio, entidadeId, codigoUnidadeGestora);
  percorrer(log){listaValidacoes << item}
}

se(arquivos.contains("RemessaDotacao")){
  log = arquivosSIGFIS.getRemessaDotacao(exercicio, entidadeId, codigoUnidadeGestora);
  percorrer(log){listaValidacoes << item}
}

se(arquivos.contains("RemessaPrevisaoDeReceita")){
  log = arquivosSIGFIS.getRemessaPrevisaoDeReceita(exercicio, entidadeId, codigoUnidadeGestora);
  percorrer(log){listaValidacoes << item}
}
*/
nomeArquivo = "SIGFIS_ORCAMENTO_ANUAL_" + codigoUnidadeGestora + "_" + exercicio + ".zip";
if(listaValidacoes.size() > 0){
  logHtml = importar "util.log";
  assunto = "SIGFIS - Orçamento Anual"
  parametrosHTML = [
    Entidade: [nome: 'Entidade', valor: entidadeId],
    Ano:      [nome: 'Exercício', valor: exercicio],
    Assunto:  [nome: 'Assunto', valor: assunto]
  ]

  logHtml.insereLogHtml(entidadeId, assunto, listaValidacoes);
  logHtml.montaLogHtml(assunto, parametrosHTML)
  logHtml.salvarHtml(nomeArquivo)
}
Resultado.nome(nomeArquivo);
imprimir "-------------------------------------------";
imprimir "Execução Finalizada"
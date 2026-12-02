//importação dos componentes que geram os arquivos XML
montaDsm = importar "montaxmldsm";
montaAlvara = importar "montaxmlalvara";
montaHabitese = importar "montaxmlhabitese";
montaAlteracao = importar "montaxmlalteracao"; 

FonteTributos = Dados.tributos.v2;

obras = parametros?.obras?.selecionados;
emailUsuario = parametros?.email?.valor;
user = parametros?.userSignature?.valor;
mes = parametros?.mes?.valor;
ano = parametros?.ano?.valor;

se(obras.size < 1){
  se(!ano || !mes){
  	suspender "Quando a obra não estiver informada os parâmetros mês e ano são obrigatórios."
  }
}

se(!obras){
  competenciaAtual = Datas.data(ano, mes, 01);
  ultimoDiaMes = competenciaAtual != 2 ? 31 : 28;
  
  inicioCompetencia = Datas.data(Datas.ano(competenciaAtual), Datas.mes(competenciaAtual), 1).formatar('yyyy-MM-dd');
  finalCompetencia = Datas.data(Datas.ano(competenciaAtual), Datas.mes(competenciaAtual), ultimoDiaMes).formatar('yyyy-MM-dd');
  sisobra = FonteTributos.obras.sisobras.busca(parametros:[dtInicial: inicioCompetencia, dtFinal: finalCompetencia]); 
}senao{
  competenciaAtual = Datas.hoje();
  inicioCompetencia = Datas.data(2000,1 ,1 ).formatar('yyyy-MM-dd');
  finalCompetencia = Datas.data(2050,1 ,1 ).formatar('yyyy-MM-dd');
  filtroCodigo = obras.join(", ");
  sisobra = FonteTributos.obras.sisobras.busca(parametros:[dtInicial: inicioCompetencia, dtFinal: finalCompetencia], criterio : "codigo in (${filtroCodigo})"); 
}

hoje = Datas.hoje().formatar('yyyy-MM-dd');

//Verifica se a competencia informada ja esta encerrada
se(hoje < finalCompetencia && !obras){
  msg = "Somente competências que já estejam encerradas podem ser enviadas.";
  Notificacao.nova(msg).para(usuario.id).enviar();
  suspender msg;
}

imprimir "Período a ser enviado : De " + inicioCompetencia +" a " +finalCompetencia;

filterDocsAlterados = "documento.natureza in ('ALVARA_OBRA', 'HABITE_SE') and dtCriacao >= ${inicioCompetencia} and dtCriacao <= ${finalCompetencia}";
docsAlterados = FonteTributos.documentos.cancelados.busca(criterio: filterDocsAlterados);

//Verifica se existem documentos alterados no período
existsDocsAlterado = [];
percorrer(docsAlterados) { it ->
  existsDocsAlterado << it
}

//Verifica se existem alvaras ou habiteses emitidos no periodo
existsAlvaraHabitese = [];
existsAlvara = [];
existsHabitese = [];
percorrer (sisobra) { it ->
  existsAlvaraHabitese << it
  percorrer(existsAlvaraHabitese) { alv ->
    existsAlvara << alv
  }
  percorrer(existsAlvaraHabitese) { hab ->
    existsHabitese << hab
  }
}

//Executa os scripts que montam os XMLs de acordo com a necessidade
se (existsAlvaraHabitese.size == 0 && existsDocsAlterado.size == 0){
  montaDsm.montarXmlDsm(competenciaAtual, user);
}

se (existsAlvara.size > 0 && parametros.tipoArquivo?.selecionado?.valor == 'ALVARA'){
  montaAlvara.montarXmlAlvara(competenciaAtual, emailUsuario, obras, user);
}

se (existsHabitese.size > 0 && parametros.tipoArquivo?.selecionado?.valor == 'HABITESE'){
  montaHabitese.montarXmlHabitese(competenciaAtual, emailUsuario, obras, user);
}

se (existsDocsAlterado.size > 0 && parametros.tipoArquivo?.selecionado?.valor == 'ALTERACAO'){
  montaAlteracao.montarXmlAlteracaoSituacao(competenciaAtual, emailUsuario, obras, user);
}
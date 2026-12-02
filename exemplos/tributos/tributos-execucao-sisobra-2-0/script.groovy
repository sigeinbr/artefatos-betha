//importação dos componentes que geram os arquivos XML
montaDsm = importar "montaxmldsm2";
montaAlvara = importar "montaxmlalvara2";
montaHabitese = importar "montaxmlhabitese2";
montaAlteracao = importar "montaxmlalteracao2"; 

documentosIds = parametros?.documentosIds?.selecionados;
tipos = parametros?.tipos?.selecionados;
alterados = parametros?.alterados?.selecionados;
emailUsuario = parametros?.email?.valor;
user = parametros?.userSignature?.valor;
mes = parametros?.mes?.valor;
ano = parametros?.ano?.valor;

if (documentosIds.size != tipos.size || documentosIds.size != alterados.size) {
  suspender "Os parâmetros devem possuir o mesmo comprimento";
}

se(documentosIds.size < 1){
  se(!ano || !mes){
  	suspender "Quando nenhum documento for informado, os parâmetros mês e ano são obrigatórios."
  }
}

se(!documentosIds){
  competenciaAtual = Datas.data(ano, mes, 01);
  ultimoDiaMes = competenciaAtual != 2 ? 31 : 28;
  
  inicioCompetencia = Datas.data(Datas.ano(competenciaAtual), Datas.mes(competenciaAtual), 1).formatar('yyyy-MM-dd');
  finalCompetencia = Datas.data(Datas.ano(competenciaAtual), Datas.mes(competenciaAtual), ultimoDiaMes).formatar('yyyy-MM-dd');
}senao{
  competenciaAtual = Datas.hoje();
  inicioCompetencia = Datas.data(2000,1 ,1 ).formatar('yyyy-MM-dd');
  finalCompetencia = Datas.data(2050,1 ,1 ).formatar('yyyy-MM-dd');
}

hoje = Datas.hoje().formatar('yyyy-MM-dd');

//Verifica se a competencia informada ja esta encerrada
se(hoje < finalCompetencia && !documentosIds){
  msg = "Somente competências que já estejam encerradas podem ser enviadas.";
  Notificacao.nova(msg).para(usuario.id).enviar();
  suspender msg;
}

imprimir "Período a ser enviado : De " + inicioCompetencia +" a " +finalCompetencia;

docsAlterados = [];
alvaras = [];
habiteses = [];

if (documentosIds.size > 0) {
  for (i in 0..documentosIds.size - 1) {
    if (alterados[i].toString().equalsIgnoreCase("true")) {
      docsAlterados << documentosIds[i];
    }
  }
}

if (documentosIds.size > 0) {
  for (i in 0..documentosIds.size - 1) {
    if (alterados[i].toString().equalsIgnoreCase("true")) {
      continue;
    }
    
    if (tipos[i].toString().equals("ALVARA_OBRA")) {
      alvaras << documentosIds[i];
    } else {
      habiteses << documentosIds[i];
    }
  }
}

//Executa os scripts que montam os XMLs de acordo com a necessidade
se (documentosIds.size == 0) {
  montaDsm.montarXmlDsm(competenciaAtual, user);
}

se (alvaras.size > 0) {
  montaAlvara.montarXmlAlvara(emailUsuario, alvaras, user);
}

se (habiteses.size > 0) {
  montaHabitese.montarXmlHabitese(emailUsuario, habiteses, user);
}

se (docsAlterados.size > 0) {
  montaAlteracao.montarXmlAlteracaoSituacao(emailUsuario, docsAlterados, user);
}

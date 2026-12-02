
montarXmlDsm = { dataBase, user -> 
  
  assinador = importar "assinar_xml";
  
  FonteTributos = Dados.tributos.v2;
  hashZip = Datas.hoje().formatar('yyyyMMdd').toString() + Datas.hoje().formatar('HHmmss').toString();
  xmlDsm = Arquivo.novo('[SISOBRA] Declaração sem movimento-'+ hashZip +'.xml', 'xml', [indentar: 'N', encoding: 'UTF-8']);
  
  ultimoDiaMes = dataBase != 2 ? 31 : 28;
  hoje = Datas.hoje().formatar('yyyy-MM-dd');
  inicioCompetencia = Datas.data(Datas.ano(dataBase), Datas.mes(dataBase), 1).formatar('yyyy-MM-dd');
  finalCompetencia = Datas.data(Datas.ano(dataBase), Datas.mes(dataBase), ultimoDiaMes).formatar('yyyy-MM-dd');
  //imprimir "inicioCompetencia " +  inicioCompetencia
  //imprimir "finalCompetencia " +  finalCompetencia
  //Verifica se a ja existe um arquivo DSM enviado com sucesso na competencia
  //filtro = "movimentos.step = 'SUCESSO' and tipo = 'DSM' and movimentos.dataHora >= ${inicioCompetencia} and movimentos.dataHora <= ${finalCompetencia}";
  //existsDsmPeriodo = FonteTributos.loteEnvioSisobra.busca(criterio: filtro, primeiro: true);
  //se(existsDsmPeriodo.id){
  //	suspender "Já existe uma declaração sem movimento enviada para a competencia.";
  //}
  
  version = "1.03";
  ano = Datas.ano(dataBase);
  mes = Datas.mes(dataBase);
  
  meses = [1,2,3,4,5,6,7,8,9]
  se(mes in (meses)) {
    mes = '0'+ mes;
  }
  
  xmlDsm.escreverInicioDocumento('UTF-8', '1.0');
  xmlDsm.escrever("<sisobraPref versao='${version}'>" +
                  "<dsm>" +
                  "<infDsm Id='id${ano}${mes}'>" +
                  "<ano>${ano}</ano>" +
                  "<mes>${mes}</mes>" +
                  "</infDsm>" +
                  "</dsm>" +
                  "</sisobraPref>");
  
  xmlDsm.fechar();
  
  Resultado.arquivo(xmlDsm);
  
  assinador.montarAssinatura('[SISOBRA] Declaração sem movimento.xml', 'dsm', 'infDsm', xmlDsm, 'DSM', false, user);
  
}

Scripts.exportar(montarXmlDsm: montarXmlDsm);
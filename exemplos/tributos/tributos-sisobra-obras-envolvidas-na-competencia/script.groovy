//VERIFICAR QUAIS OBRAS ESTÃO ENVOLVIDAS PARA SEREM ENVIADOS AO SISOBRA

mes = parametros?.mes?.valor;
ano = parametros?.ano?.valor;

fileName = 'SisObra-'+mes+ano+ '.txt' ;
arquivo = Arquivo.novo(fileName, 'txt', [encoding: 'iso-8859-1']);

FonteTributos = Dados.tributos.v2;
//PREENCHER O ANO E  MÊS DA VARIÁVEL ABAIXO, PARA INDICAR A COMPETÊNCIA A SER ENVIADA
competenciaAtual = Datas.data(ano, mes, 01);
ultimoDiaMes = competenciaAtual != 2 ? 31 : 28;
 
inicioCompetencia = Datas.data(Datas.ano(competenciaAtual), Datas.mes(competenciaAtual), 1).formatar('yyyy-MM-dd');
finalCompetencia = Datas.data(Datas.ano(competenciaAtual), Datas.mes(competenciaAtual), ultimoDiaMes).formatar('yyyy-MM-dd');
sisobra = FonteTributos.obras.sisobras.busca(parametros:[dtInicial: inicioCompetencia, dtFinal: finalCompetencia]);

//Verifica se existem alvaras ou habiteses emitidos no periodo
imprimir 'idObra;codigoObra;dataEntrada;situacao;Alvará;unidadeMedida';
arquivo.escrever('idObra;codigoObra;dataEntrada;situacao;Alvará;unidadeMedida');
arquivo.novaLinha() ;

percorrer (sisobra) { it ->
  filtroAlvara = "idObra = ${it.id} and cancelado = false and natureza = 'ALVARA_OBRA'";
  alvara = FonteTributos.documentos.busca(criterio: filtroAlvara,primeiro:true);
  temOuNao = (alvara.size() > 0 ? "SIM": "NÃO");
  imprimir it.id + ';'+ it.codigo +';'+ it.dataEntrada.formatar('dd-MM-yyyy') + ';'+ it.situacao + ';'+temOuNao +';'+ it.unidadeMedida.descricao;
  arquivo.escrever(it.id + ';'+ it.codigo +';'+ it.dataEntrada.formatar('dd-MM-yyyy') + ';'+ it.situacao + ';'+temOuNao +';'+ it.unidadeMedida.descricao);
  arquivo.novaLinha() ;
}
Resultado.arquivo(arquivo);


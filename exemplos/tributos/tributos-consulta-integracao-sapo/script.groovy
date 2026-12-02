FONTE = Dados.tributos.v2;

idIntegracao = parametros?.integracaoContabilId?.valor;
identificacaoIntegracao = parametros?.identificacaoIntegracao?.valor;
   
    buscaTabAux = FONTE.tabelasAuxiliares.busca(criterio: "descricao = 'Retorno Arrecadações SAPO'", primeiro: true);
      
    codTab = buscaTabAux.codigoTabelaAuxiliar ;
    criterios =  ["campo2= '$idIntegracao'"];
    criterios <<  "campo6 = '$identificacaoIntegracao'" ;
               
	filter = criterios.join(' and ');
	imprimir filter;
	
	buscaArrecSapo = FONTE.tabelaAuxiliar.registros.busca(parametros: [ codigoTabelaAuxiliar: codTab ], criterio: filter, primeiro: true);

	imprimir buscaArrecSapo;

 historico = [
    comentario: 'Integração contábil contabilizada com sucesso.',
    situacaoIntegracao: 'CONTABILIZADA'
  ];
  FONTE.integracoescontabeis.historico.cria(
    parametros: [idIntegracaoContabil: idIntegracao], 
    conteudo: historico
  );
Fonte_Tributos = Dados.tributos.v2 ;
fonteTabelasAuxiliares = Fonte_Tributos.tabelasAuxiliares;
filtroTabelasAuxiliares = "descricao = 'Configurações Nexxera'"
dadosTabelasAuxiliares = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliares, primeiro:true )

se (!dadosTabelasAuxiliares.codigoTabelaAuxiliar ) {
  
  NOME_TABELA = "Configurações Nexxera";
  tabelaIntegracao = [
    descricao: NOME_TABELA,
    campos   : [
                  [
                    descricao: "Chave API",
                    index    :  0,
                    exibe    :  true,
                    tamanho  :  100,
                    tipo     :  "TEXTO"
                 ]
              ]
    ]
    
    retorno = Fonte_Tributos.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
 } 
    
    
    
    
    
    
    
    
    
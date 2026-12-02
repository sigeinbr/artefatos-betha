Fonte_Tributos = Dados.tributos.v2 ;
fonteTabelasAuxiliares = Fonte_Tributos.tabelasAuxiliares;
filtroTabelasAuxiliares = "descricao = 'Configuração Pix - Banco do Brasil (2.0)'"
dadosTabelasAuxiliares = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliares, primeiro:true )

protocolo = parametros.protocolo.valor; 

imprimir protocolo ;

se (!dadosTabelasAuxiliares.codigoTabelaAuxiliar ) {
   
  NOME_TABELA = "Configuração Pix - Banco do Brasil (2.0)";
    tabelaIntegracao = [
            descricao: NOME_TABELA,
            campos   : [
                    [
                            descricao: "Chave DICT",
                            index    : 0,
                            exibe    : true,
                            tamanho  : 255,
                            tipo     : "TEXTO"
                    ],
                    [
                            descricao: "Client ID PIX",
                            index    : 1,
                            exibe    : true,
                            tamanho  : 500,
                            tipo     : "TEXTO"
                    ],

                    [
                            descricao: "AppKey",
                            index    : 2,
                            exibe    : true,
                            tamanho  : 255,
                            tipo     : "TEXTO"
                    ],
              
                    [
                            descricao: "Client Secret PIX",
                            index    : 3,
                            exibe    : true,
                            tamanho  : 500,
                            tipo     : "TEXTO"
                    ],
              
                   
                
            ]
    ];

    retorno = Fonte_Tributos.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
} 




se (protocolo != '' || protocolo != null ) { 

autorizar = { 
  buscaDadosConfiguracao = Fonte_Tributos.tabelaAuxiliar.registros.busca(parametros:["codigoTabelaAuxiliar":dadosTabelasAuxiliares.codigoTabelaAuxiliar],primeiro:true);
  se (!buscaDadosConfiguracao.campo1){
           Notificacao
                .nova('O Pix não está configurado para utilização acesse: Configurando >> Tabelas >> Cadastros gerais >> "Configuração Pix - Banco do Brasil (2.0)"  e preeencha os dados requiridos.' )
                .para(usuario.id)
                .enviar();
        suspender 'O Pix não está configurado para utilização acesse: Configurando >> Tabelas >> Cadastros gerais >> "Configuração Pix - Banco do Brasil (2.0)"  e preeencha os dados requiridos.' ;
 }   
      chaveDict =  buscaDadosConfiguracao.campo1 ;
      clientId = buscaDadosConfiguracao.campo2 ;
      gwAppKey = buscaDadosConfiguracao.campo3 ;
      clientSecret = buscaDadosConfiguracao.campo4;
  
  imprimir "DADOS DA CONFIGURAÇÃO->" + buscaDadosConfiguracao;
  
  return [
            codigoSolicitacaoBancoCentralBrasil  : chaveDict,
            clientId                             : clientId,
            gwAppKey                             : gwAppKey,
            clientSecret                         : clientSecret
        ]
  
    }  

};

Scripts.exportar(autorizar: autorizar);






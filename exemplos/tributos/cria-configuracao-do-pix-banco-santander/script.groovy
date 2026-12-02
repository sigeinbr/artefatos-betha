Fonte_Tributos = Dados.tributos.v2 ;
fonteTabelasAuxiliares = Fonte_Tributos.tabelasAuxiliares;
filtroTabelasAuxiliares = "descricao = 'Configuração Pix - Santander'"
dadosTabelasAuxiliares = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliares, primeiro:true )

protocolo = parametros.protocolo.valor; 

imprimir protocolo ;

se (!dadosTabelasAuxiliares.codigoTabelaAuxiliar ) {
   
  NOME_TABELA = "Configuração Pix - Santander";
    tabelaIntegracao = [
            descricao: NOME_TABELA,
            campos   : [
                    [
                            descricao: "Client Id",
                            index    : 0,
                            exibe    : true,
                            tamanho  : 255,
                            tipo     : "TEXTO"
                    ],
                    [
                            descricao: "Client Secret",
                            index    : 1,
                            exibe    : true,
                            tamanho  : 500,
                            tipo     : "TEXTO"
                    ],

                    [
                            descricao: "Point of Initiation Method",
                            index    : 2,
                            exibe    : true,
                            tamanho  : 255,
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
                .nova('O Pix não está configurado para utilização acesse: Configurando >> Tabelas >> Cadastros gerais >> "Configuração Pix - Santander"  e preeencha os dados requiridos.' )
                .para(usuario.id)
                .enviar();
        suspender 'O Pix não está configurado para utilização acesse: Configurando >> Tabelas >> Cadastros gerais >> "Configuração Pix - Santander"  e preeencha os dados requiridos.' ;
 }   
      clientId =  buscaDadosConfiguracao.campo1 ;
      clientSecret = buscaDadosConfiguracao.campo2 ;
      iniationMethod = buscaDadosConfiguracao.campo3 ;
  
  imprimir "DADOS DA CONFIGURAÇÃO->" + buscaDadosConfiguracao;
  
  return [
            clientId       : clientId,
            clientSecret   : clientSecret,
            iniationMethod : iniationMethod
        ]
  
    }  

};

Scripts.exportar(autorizar: autorizar);






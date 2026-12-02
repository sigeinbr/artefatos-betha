registrar = { Fonte_Tributos ->
    NOME_TABELA = "Configuração Integração sistemas Fly";


    tabelaIntegracao = [
            descricao: NOME_TABELA,
            campos   : [
                    [
                            descricao: "Database",
                            index    : 0,
                            exibe    : true,
                            tipo     : "NUMERO"
                    ],
                    [
                            descricao: "Código Entidade",
                            index    : 1,
                            exibe    : true,
                            tipo     : "NUMERO"
                    ],

                    [
                            descricao: "Token de Integração",
                            index    : 2,
                            exibe    : true,
                            tamanho  : 200,
                            tipo     : "TEXTO"
                    ],


                    [
                            descricao: "Considera Econômico Suspenso Irregular?(Sim/Não)",
                            index    : 3,
                            exibe    : true,
                            tamanho  : 3,
                            tipo     : "TEXTO"
                    ],
              
                    [
                            descricao: "Possui integração com Livro Eletrônico?(Sim/Não)",
                            index    : 4,
                            exibe    : true,
                            tamanho  : 3,
                            tipo     : "TEXTO"
                    ],

            ]
    ];

    retorno = Fonte_Tributos.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);

};

Scripts.exportar(registrar: registrar);






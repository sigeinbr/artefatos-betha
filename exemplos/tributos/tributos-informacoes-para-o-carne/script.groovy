FONTE = Dados.tributos.v2;
NOME_TABELA = "Mensagens carnê - V 2.2";


buscarTabela = {
    retornoBusca = FONTE.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA'", primeiro: true);


    if (retornoBusca) {
        if (!retornoBusca?.campos) {
            suspender "A tabela auxiliar '$NOME_TABELA' está inválida! Nenhum campo encontrado.";
        }

        return retornoBusca;
    } else {
        tabelaIntegracao = [
                descricao: NOME_TABELA,
                campos: [
                        [
                                descricao: "Campo",
                                index: 0,
                                exibe: true,
                                tamanho:255,
                                tipo: "TEXTO"
                        ],
                        [
                                descricao: "Dados do campo",
                                index: 1,
                                exibe: true,
                                tamanho:500,
                                tipo: "TEXTO"
                        ],

                ]
        ];
        retorno = FONTE.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
        return retorno;
    }
}

buscarTabela();


buscaTabAux = FONTE.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA'", primeiro: true);

codTab =  buscaTabAux.codigoTabelaAuxiliar ;

retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
        campo1:'Informe o agrupamento dos campos adicionais a serem demonstrados',

]);



i = 1 ;

for (i = 12; i > 0 ; i--) {
    retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
            campo1: 'Imagem predial' + i,

    ]);

};
for (i = 12; i > 0 ; i--) {
    retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
            campo1: 'Imagem territorial' + i,

    ]);
};

for (i = 24; i > 0 ; i--) {
    retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
            campo1: 'Instrução' + i,
    ]);
};

for (i = 5; i > 0; i--) {
    retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
            campo1: 'Imagem Cadastral' + i,

    ]);
};


for (i = 5; i > 0 ; i--) {
    retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
            campo1: 'Notificação' +i,

    ]);
};


for (i = 6; i > 0 ; i--) {
    retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
            campo1: 'Parcela' + i,
    ]);
};


for (i = 6; i > 0 ; i--) {
    retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
            campo1: 'Cota única' + i,
    ]);

}

for (i = 20; i > 0 ; i--) {
    retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
            campo1: 'Contra capa' + i,
    ]);
};


for (i = 3 ; i > 0 ; i--) {
    retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
            campo1: 'Capa'+ i,

    ]);
};

retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
        campo1:'Nome do arquivo',
        campo2:'TC_IPTU',

]);

retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
        campo1:'Defina o endereço do carnê (Contribuinte ou Correspondência)',
        campo2:'Contribuinte',

]);

retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
        campo1:'Defina se o nome do arquivo conterá o sequencial demonstrado (Sim ou Não)',
        campo2:'Sim',

]);

retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
        campo1:'Defina se será demonstrado no arquivo o código de barras ou a representação numérica (Código de barras ou Representação numérica)',
        campo2:'Representação Numérica',

]);


retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
        campo1:'Defina a ordem que será inserido os dados no arquivo (Nome do contribuinte ou Código do contribuinte)',
        campo2:'Nome do contribuinte',

]);

retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
        campo1:'Defina se o titulo do campos adicional será inserido no arquivo  (Sim ou Não)',
        campo2:'Não',

]);


retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
        campo1:'Defina o limite de linhas do arquivo',
        campo2:'3000',

]);


NOME_TABELA2 = "Sequencial envio arquivos gráficas - V 2.0";

buscarTabela2 = {
    retornoBusca = FONTE.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA2'", primeiro: true);


    if (retornoBusca) {
        if (!retornoBusca?.campos) {
            suspender "A tabela auxiliar '$NOME_TABELA' está inválida! Nenhum campo encontrado.";
        }

        return retornoBusca;
    } else {
        tabelaIntegracao = [
                descricao: NOME_TABELA2,
                campos: [
                        [
                                descricao: "nomeArquivo",
                                index: 0,
                                exibe: true,
                                tamanho:255,
                                tipo: "TEXTO"
                        ],
                        [
                                descricao: "sequencial",
                                index: 1,
                                exibe: true,
                                tipo: "NUMERO"
                        ],

                        [
                                descricao: "Data e hora do arquivo",
                                index: 1,
                                exibe: true,
                                tipo: "DATAHORA"
                        ],

                ]
        ];
        retorno = FONTE.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
        return retorno;
    }
}

buscarTabela2();



buscaTabAux2 = FONTE.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA2'", primeiro: true);

codTab2 =  buscaTabAux2.codigoTabelaAuxiliar ;

retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab2], conteudo: [
        campo1:'TC_IPTU',
        campo2:0,
        campo3: Datas.formatar(Datas.hoje(),'yyyy-MM-dd HH:mm:ss'),

]);

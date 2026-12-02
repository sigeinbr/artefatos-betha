situacaoDeclaracao = { sistemId, database, entidade, token, cpfCnpj ->

    conteudo = [
            [cpfCnpj: cpfCnpj]
    ]

    situacao = null;

    basic = BaseCodec.padrao64().codifica('' + sistemId + ':' + database + ':' + entidade + ':' + token).texto()
    result = Http.servico('http://e-gov.betha.com.br/livroeletronico2-services-unversioned/rest/cnd/emissao')
            .cabecalho('Authorization', 'Basic ' + basic)
            .POST(conteudo, Http.JSON);

    se(result.codigo() == 200) {
        situacao = result.json().data.situacao;
    }

    switch (situacao) {
        case 0:
            situacao = 'SEM_PENDENCIAS_DECLARACOES';
            break;
        case 1:
            situacao = 'COM_PENDENCIAS_DECLARACOES';
            break;
        case 2:
            situacao = 'ECONÔMICO_SUSPENSO';
            break;
        default:
            Notificacao
                    .nova('Não possivel efetuar a comunicação com os sistemas Flys, aguarde alguns minutos e tente novamente !')
                    .para(usuario.id)
                    .enviar();
            suspender "Não possivel efetuar a comunicação com os sistemas Flys, aguarde alguns minutos e tente novamente !";
    }


    return [situacao: situacao]

}

Scripts.exportar(situacaoDeclaracao: situacaoDeclaracao); 

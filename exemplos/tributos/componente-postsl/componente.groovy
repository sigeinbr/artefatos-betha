registrar = { tokenAtualiza,json,servicoAtualiza ->
    urlBase = "https://tributos.betha.cloud/service-layer-tributos/api";
    token = tokenAtualiza;
    dataHora = Datas.hoje();
    dhUltimaIntegracao = dataHora.formatar('yyyy-MM-dd HH:mm:ss');

    enviar = { servico, conteudo ->
        urlServico = urlBase + "/" + servico
        ret =  Http.servico(urlServico)
                .cabecalho("Authorization",  token)
                .cabecalho("Content-Type", "application/json")
                .aceitarTipoMidia('application/json').POST(conteudo);
        return ret.json();
    }

    consultar = { servico, idLote ->
        esperar 5.segundo;
        statusLote = 'NAO_PROCESSADO';
        jsonResposta = [];
        percorrer(enquanto: {statusLote != 'PROCESSADO'}) {
            imprimir "Consultando lote $idLote";
            respostaGet = Http.servico( urlBase + "/${servico}/${idLote}")
                    .cabecalho("Authorization", token)
                    .cabecalho("Content-Type", "application/json")
                    .aceitarTipoMidia('application/json')
                    .GET();
            imprimir "conteudo ${respostaGet.conteudo()}"
            resp = respostaGet.json();
            statusLote = resp.statusLote;
            esperar 5.segundo;
            if (statusLote == 'PROCESSADO') {
                resp.retorno.each{ j ->
                    if(j?.status != 'ERRO'){
                        jsonResposta << [
                                idIntegracao: j.idIntegracao,
                                idGerado: j.idGerado.id
                        ];

                    } else {
                        jsonResposta << [
                                erro: j.status,
                                mensagem: j.mensagem
                        ];
                    }
                }
            }
        }
        return jsonResposta;
    }

    resposta = enviar(servicoAtualiza,json)
    imprimir  resposta ;
    return consultar(servicoAtualiza,resposta.idLote)
}

Scripts.exportar(registrar: registrar);

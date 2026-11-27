/*
PARÂMETROS

Nome: idEntidade | Descrição: Identificador da Entidade | Tipo de dado: Caracter | Obrigatório: Sim

*/

idEntidade = parametros.idEntidade.valor;

exercicio = 0;

exercicio = Datas.hoje().ano;

//endereço do ambiente oficial
hostPortalGestor="https://portaldogestor.betha.cloud/service-layer-portal-gestor/api/contratos/";

//endereço do ambiente de teste
//hostPortalGestor="https://portaldogestor.test.betha.cloud/service-layer-portal-gestor/api/contratos/";

configuracaoEnvio = {};
dadosEnvio = {};
totalAlmoxarifado = '0';

idEntidadeExec = contextoExecucao.idEntidade;

se (idEntidadeExec != nulo && idEntidadeExec != Numeros.inteiro(idEntidade)) {
    suspender("A entidade informada é diferente da entidade de execução do script");
}

configuracaoEnvioPortalGestor = Dados.almoxarifado.v1.configuracaoPortalGestor.busca(criterio: "entidade.id = ${idEntidade}", primeiro: true);

se (configuracaoEnvioPortalGestor == [:]) {
    suspender("Sem configuração de envio para o Portal do Gestor");
}

filters = 'entidade.id = ' + idEntidade + ' and exercicio = ' + exercicio;
enviosPortalGestor = Dados.almoxarifado.v1.portalGestor.busca(criterio: filters, ordenacao: 'tipoDado asc');

se(enviosPortalGestor.size() < 1) {
    Dados.almoxarifado.v1.portalGestor.criarPorExercicio(conteudo: exercicio);
    enviosPortalGestor = Dados.almoxarifado.v1.portalGestor.busca(criterio: filters, ordenacao: 'tipoDado asc');
}

for(configuracaoEnvio in enviosPortalGestor){
    tipoEnvioTemp = configuracaoEnvio.tipoEnvio;
    exercicio = configuracaoEnvio.exercicio;
    exercicioUltimoEnvio = Datas.ano(configuracaoEnvio.dataHoraEnvio);

    respostaServico = Http.servico(hostPortalGestor + "totalestoque")
            .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
            .cabecalho('Content-Type', 'application/json').GET();

    if(respostaServico.codigo() == 401) {
        suspender 'Token inválido, verifique sua configuração';
    }

    dadosEnvioPortalGestor = Dados.almoxarifado.v1.portalGestorDados.busca(criterio: filters, ordenacao: 'saldoGrupo desc');
    idIntegracaoGrupo = configuracaoEnvio.idIntegracao;

    idLoteGeradoGrupo = '';
    situacaoLoteGrupo = '';
    idGeradoGrupo = '';

    nome1=" "; nome2=" "; nome3=" "; nome4=" "; nome5=" "; nome6=" "; nome7=" "; nome8=" "; nome9=" "; nome10=" ";
    valor1='0'; valor2='0'; valor3='0'; valor4='0'; valor5='0'; valor6='0'; valor7='0'; valor8='0'; valor9='0'; valor10='0';
    percentual1='0'; percentual2='0'; percentual3='0'; percentual4='0'; percentual5='0'; percentual6='0'; percentual7='0';
    percentual8='0'; percentual9='0'; percentual10='0';

    i = 0;
    for(dadosEnvio in dadosEnvioPortalGestor){
        imprimir "dadosEnvio: " + dadosEnvio;
        totalAlmoxarifado = dadosEnvio.totalAmoxarifado;

        switch(i) {
            case 0: nome1 = dadosEnvio.descricaoGrupo; valor1 = dadosEnvio.saldoGrupo; percentual1 = dadosEnvio.percentual;
                break;
            case 1: nome2 = dadosEnvio.descricaoGrupo; valor2 = dadosEnvio.saldoGrupo; percentual2 = dadosEnvio.percentual;
                break;
            case 2: nome3 = dadosEnvio.descricaoGrupo; valor3 = dadosEnvio.saldoGrupo; percentual3 = dadosEnvio.percentual;
                break;
            case 3: nome4 = dadosEnvio.descricaoGrupo; valor4 = dadosEnvio.saldoGrupo; percentual4 = dadosEnvio.percentual;
                break;
            case 4: nome5 = dadosEnvio.descricaoGrupo; valor5 = dadosEnvio.saldoGrupo; percentual5 = dadosEnvio.percentual;
                break;
            case 5: nome6 = dadosEnvio.descricaoGrupo; valor6 = dadosEnvio.saldoGrupo; percentual6 = dadosEnvio.percentual;
                break;
            case 6: nome7 = dadosEnvio.descricaoGrupo; valor7 = dadosEnvio.saldoGrupo; percentual7 = dadosEnvio.percentual;
                break;
            case 7: nome8 = dadosEnvio.descricaoGrupo; valor8 = dadosEnvio.saldoGrupo; percentual8 = dadosEnvio.percentual;
                break;
            case 8: nome9 = dadosEnvio.descricaoGrupo; valor9 = dadosEnvio.saldoGrupo; percentual9 = dadosEnvio.percentual;
                break;
            case 9: nome10 = dadosEnvio.descricaoGrupo; valor10 = dadosEnvio.saldoGrupo; percentual10 = dadosEnvio.percentual;
                break;
        };
        i++;
    }

    //-------------- Envia os dados do total por grupo -----------------------------
    if (configuracaoEnvio.tipoDado == 'TOTAL_GRUPO') {
        if (configuracaoEnvio.tipoEnvio == 'INSERCAO' || configuracaoEnvio.tipoEnvio == nulo || configuracaoEnvio.tipoEnvio == '') {

            jsonInsertGrupo = [
                    '{"idIntegracao"' + ':"' + idIntegracaoGrupo + '",' +
                            '"valorEstoqueGrupo"' +  ': {' +
                            '"exercicio"' + ':' + exercicio + ',' +
                            '"nome1"' + ':"' + nome1 + '",' + '"nome2"' + ':"' + nome2 + '",' + '"nome3"' + ':"' + nome3 + '",' +
                            '"nome4"' + ':"' + nome4 + '",' + '"nome5"' + ':"' + nome5 + '",' + '"nome6"' + ':"' + nome6 + '",' +
                            '"nome7"' + ':"' + nome7 + '",' + '"nome8"' + ':"' + nome8 + '",' + '"nome9"' + ':"' + nome9 + '",' +
                            '"nome10"' + ':"' + nome10 + '",' + '"valor1"' + ':"' + valor1 + '",' + '"valor2"' + ':"' + valor2 + '",' +
                            '"valor3"' + ':"' + valor3 + '",' + '"valor4"' + ':"' + valor4 + '",' + '"valor5"' + ':"' + valor5 + '",' +
                            '"valor6"' + ':"' + valor6 + '",' + '"valor7"' + ':"' + valor7 + '",' + '"valor8"' + ':"' + valor8 + '",' +
                            '"valor9"' + ':"' + valor9 + '",' + '"valor10"' + ':"' + valor10 + '",' +
                            '"percentual1"' + ':"' + percentual1 + '",' + '"percentual2"' + ':"' + percentual2 + '",' +
                            '"percentual3"' + ':"' + percentual3 + '",' + '"percentual4"' + ':"' + percentual4 + '",' +
                            '"percentual5"' + ':"' + percentual5 + '",' + '"percentual6"' + ':"' + percentual6 + '",' +
                            '"percentual7"' + ':"' + percentual7 + '",' + '"percentual8"' + ':"' + percentual8 + '",' +
                            '"percentual9"' + ':"' + percentual9 + '",' + '"percentual10"' + ':"' + percentual10 + '",' +
                            '"total"' + ':"' + totalAlmoxarifado + '"}}'
            ]

            respostaInsertGrupo = Http.servico(hostPortalGestor + "valorestoquegrupo")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json')
                    .POST(jsonInsertGrupo, Http.JSON);

            jsonInsertGrupo = respostaInsertGrupo.json();
            idLoteGeradoGrupo = jsonInsertGrupo.idLote;

            esperar 20000;

            //Busca as informações do lote gerado
            respostaLoteEnvio = Http.servico(hostPortalGestor + "valorestoquegrupo/{idLote}")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json').GET([idLote: idLoteGeradoGrupo]);

            jsonResposta = respostaLoteEnvio.json();
            situacaoLoteGrupo = jsonResposta.statusLote;

            idRetorno = jsonResposta.retorno.idGerado.id?:jsonResposta.retorno.idExistente.id;

            idGeradoString = "'"+ idRetorno +"'";
            idGeradoGrupo = idGeradoString.expressao(~/[0-9]+/).concatenarValoresEncontrados();

            if (situacaoLoteGrupo == 'P' || situacaoLoteGrupo == 'R') {
                tipoEnvioTemp = 'ATUALIZACAO';
            }

            //Atualizar a configuração com o idLote de envio
            dados = [exercicio: exercicio, situacaoEnvio: situacaoLoteGrupo, idLoteEnvio: idLoteGeradoGrupo, idGeradoPortal: idGeradoGrupo, tipoDado: 'TOTAL_GRUPO', tipoEnvio: tipoEnvioTemp];
            Dados.almoxarifado.v1.portalGestor.atualiza(parametros:[idPortalGestor : configuracaoEnvio.id],conteudo : dados);
        } else if (configuracaoEnvio.tipoEnvio == 'ATUALIZACAO'){
            idGeradoGrupo = configuracaoEnvio.idGeradoPortal;
            idIntegracaoGrupo = configuracaoEnvio.idIntegracao;

            jsonUpdateGrupo = [
                    '{"idIntegracao"' + ':"' + idIntegracaoGrupo + '",' +
                            '"valorEstoqueGrupo"' +  ': {' +
                            '"idGerado"' + ': {' +
                            '"id"' + ':' + idGeradoGrupo +
                            '},' +
                            '"nome1"' + ':"' + nome1 + '",' + '"nome2"' + ':"' + nome2 + '",' + '"nome3"' + ':"' + nome3 + '",' +
                            '"nome4"' + ':"' + nome4 + '",' + '"nome5"' + ':"' + nome5 + '",' + '"nome6"' + ':"' + nome6 + '",' +
                            '"nome7"' + ':"' + nome7 + '",' + '"nome8"' + ':"' + nome8 + '",' + '"nome9"' + ':"' + nome9 + '",' +
                            '"nome10"' + ':"' + nome10 + '",' + '"valor1"' + ':"' + valor1 + '",' + '"valor2"' + ':"' + valor2 + '",' +
                            '"valor3"' + ':"' + valor3 + '",' + '"valor4"' + ':"' + valor4 + '",' + '"valor5"' + ':"' + valor5 + '",' +
                            '"valor6"' + ':"' + valor6 + '",' + '"valor7"' + ':"' + valor7 + '",' + '"valor8"' + ':"' + valor8 + '",' +
                            '"valor9"' + ':"' + valor9 + '",' + '"valor10"' + ':"' + valor10 + '",' +
                            '"percentual1"' + ':"' + percentual1 + '",' + '"percentual2"' + ':"' + percentual2 + '",' +
                            '"percentual3"' + ':"' + percentual3 + '",' + '"percentual4"' + ':"' + percentual4 + '",' +
                            '"percentual5"' + ':"' + percentual5 + '",' + '"percentual6"' + ':"' + percentual6 + '",' +
                            '"percentual7"' + ':"' + percentual7 + '",' + '"percentual8"' + ':"' + percentual8 + '",' +
                            '"percentual9"' + ':"' + percentual9 + '",' + '"percentual10"' + ':"' + percentual10 + '",' +
                            '"total"' + ':"' + totalAlmoxarifado + '"}}'
            ]

            respostaUpdateGrupo = Http.servico(hostPortalGestor + "valorestoquegrupo")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json')
                    .PATCH(jsonUpdateGrupo, Http.JSON);

            jsonUpdateGrupo = respostaUpdateGrupo.json();
            idLoteGeradoGrupo = jsonUpdateGrupo.idLote;

            //Aguardar 20s para execução da fila e retornar informações do lote
            esperar 15000;

            //Busca as informações do lote gerado
            respostaLoteEnvio = Http.servico(hostPortalGestor + "valorestoquegrupo/{idLote}")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json').GET([idLote: idLoteGeradoGrupo]);

            jsonResposta = respostaLoteEnvio.json();
            situacaoLoteGrupo = jsonResposta.statusLote;

            //Atualizar a configuração com o idLote de envio
            dados = [situacaoEnvio: situacaoLoteGrupo, idLoteEnvio: idLoteGeradoGrupo, idGeradoPortal: idGeradoGrupo, tipoDado: 'TOTAL_GRUPO', tipoEnvio: 'ATUALIZACAO'];
            Dados.almoxarifado.v1.portalGestor.atualiza(parametros:[idPortalGestor : configuracaoEnvio.id],conteudo : dados);
        }

    }

    //-------------- Envia os dados do total geral -----------------------------
    if (configuracaoEnvio.tipoDado == 'TOTAL_ALMOXARIFADO') {

        idIntegracaoTotalEstoque = configuracaoEnvio.idIntegracao;
        idLoteGeradoTotalEstoque = '';
        situacaoLoteTotalEstoque = '';
        idGeradoTotalEstoque = '';

        if (configuracaoEnvio.tipoEnvio == 'INSERCAO' || configuracaoEnvio.tipoEnvio == nulo || configuracaoEnvio.tipoEnvio == '') {

            tipoEnvioTemp = 'INSERCAO';

            jsonInsert = [
                    '{"idIntegracao"' + ':"' + idIntegracaoTotalEstoque + '",' +
                            '"totalEstoque"' +  ': {' +
                            '"exercicio"' + ':' + exercicio + ',' +
                            '"total"' + ':"' + totalAlmoxarifado + '"}}'
            ]

            respostaInsert = Http.servico(hostPortalGestor + "totalestoque")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json')
                    .POST(jsonInsert, Http.JSON);

            jsonInsert = respostaInsert.json();

            idLoteGeradoTotalEstoque = jsonInsert.idLote;

            esperar 15000;

            //Busca as informações do lote gerado
            respostaLoteEnvio = Http.servico(hostPortalGestor + "totalestoque/{idLote}")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json').GET([idLote: idLoteGeradoTotalEstoque]);

            jsonResposta = respostaLoteEnvio.json();
            situacaoLoteTotalEstoque = jsonResposta.statusLote;

            idRetorno = jsonResposta.retorno.idGerado.id?:jsonResposta.retorno.idExistente.id;

            idGeradoString = "'"+ idRetorno +"'";
            idGeradoTotalEstoque = idGeradoString.expressao(~/[0-9]+/).concatenarValoresEncontrados();

            if (situacaoLoteTotalEstoque == 'P' || situacaoLoteTotalEstoque == 'R') {
                tipoEnvioTemp = 'ATUALIZACAO';
            }

            //Atualizar a configuração com o idLote de envio
            dados = [exercicio: exercicio, situacaoEnvio: situacaoLoteTotalEstoque, idLoteEnvio: idLoteGeradoTotalEstoque, idGeradoPortal: idGeradoTotalEstoque, tipoDado: 'TOTAL_ALMOXARIFADO', tipoEnvio: tipoEnvioTemp];
            Dados.almoxarifado.v1.portalGestor.atualiza(parametros:[idPortalGestor : configuracaoEnvio.id],conteudo : dados);
        } else if (configuracaoEnvio.tipoEnvio == 'ATUALIZACAO') {
            idGeradoTotalEstoque = configuracaoEnvio.idGeradoPortal;
            idIntegracaoTotalEstoque = configuracaoEnvio.idIntegracao;

            jsonUpdate = [
                    '{"idIntegracao"' + ':"' + idIntegracaoTotalEstoque + '",' +
                            '"totalEstoque"' +  ': {' +
                            '"idGerado"' + ': {' +
                            '"id"' + ':' + idGeradoTotalEstoque +
                            '},' +
                            '"total"' + ':' + totalAlmoxarifado +
                            '}' +
                            '}'
            ]

            respostaUpdate = Http.servico(hostPortalGestor + "totalestoque")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json')
                    .PATCH(jsonUpdate, Http.JSON);

            jsonUpdate = respostaUpdate.json();
            idLoteGeradoTotalEstoque = jsonUpdate.idLote;

            esperar 15000;

            //Busca as informações do lote gerado
            respostaLoteEnvio = Http.servico(hostPortalGestor + "totalestoque/{idLote}")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json').GET([idLote: idLoteGeradoTotalEstoque]);

            jsonResposta = respostaLoteEnvio.json();
            situacaoLoteTotalEstoque = jsonResposta.statusLote;

            //Atualizar a configuração com o idLote de envio
            dados = [situacaoEnvio: situacaoLoteTotalEstoque, idLoteEnvio: idLoteGeradoTotalEstoque, idGeradoPortal: idGeradoTotalEstoque, tipoDado: 'TOTAL_ALMOXARIFADO', tipoEnvio: 'ATUALIZACAO'];
            Dados.almoxarifado.v1.portalGestor.atualiza(parametros:[idPortalGestor : configuracaoEnvio.id],conteudo : dados);
        }
    }

    entidadeNome = configuracaoEnvioPortalGestor.entidade.nome;
    dataHoraEnvio = configuracaoEnvio.dataHoraEnvio.formatar('dd-MM-yyyy HH:mm:ss');
    tipoEnvioDados = '';

    if(configuracaoEnvio.tipoEnvio == 'INSERCAO' || configuracaoEnvio.tipoEnvio == nulo || configuracaoEnvio.tipoEnvio == '') {
        tipoEnvioDados = 'Inserção';
    } else {
        tipoEnvioDados = 'Atualização';
    }
}

//------------------------ Geração do LOG --------------------------------

mensagemTotal = '';
mensagemGrupo = '';

switch(situacaoLoteTotalEstoque) {
    case 'P': mensagemTotal = 'Lote processado com sucesso';
        break;
    case 'N': mensagemTotal = 'Lote ainda não processado';
        break;
    case 'M': mensagemTotal = 'Lote em processamento';
        break;
    case 'R': mensagemTotal = 'Já existe dados para este ano nesta entidade';
        break;
};

switch(situacaoLoteGrupo) {
    case 'P': mensagemGrupo = 'Lote processado com sucesso';
        break;
    case 'N': mensagemGrupo = 'Lote ainda não processado';
        break;
    case 'M': mensagemGrupo = 'Lote em processamento';
        break;
    case 'R': mensagemGrupo = 'Já existe dados para este ano nesta entidade';
        break;
};


imprimir '-- Envio Portal Gestor --';
imprimir 'Entidade: ' + entidadeNome;
imprimir 'Exercício: ' + exercicio;
imprimir 'Data/hora do envio: ' + dataHoraEnvio;
imprimir 'Total enviado: ' + totalAlmoxarifado;
imprimir '';

imprimir '-- Total estoque --';
imprimir 'ID da integração: ' + idIntegracaoTotalEstoque;
imprimir 'ID do lote de envio: ' + idLoteGeradoTotalEstoque;
imprimir 'ID no portal do gestor: ' + idGeradoTotalEstoque;

imprimir '-- Total por grupo --';
imprimir 'ID da integração: ' + idIntegracaoGrupo;
imprimir 'ID do lote de envio: ' + idLoteGeradoGrupo;
imprimir 'ID no portal do gestor: ' + idGeradoGrupo;
imprimir '';
imprimir '';

imprimir '================= Log de Envio - Portal Gestor ===================';
imprimir 'Entidade: ' + entidadeNome;
imprimir 'Exercício: ' + exercicio;
imprimir 'Data/hora do envio: ' + dataHoraEnvio;
imprimir '--------- Portal do Gestor (Total estoque)-------';
imprimir 'Total estoque: ' + totalAlmoxarifado;
imprimir 'Tipo envio: ' + tipoEnvioDados;
imprimir 'Mensagem: ' + mensagemTotal;
imprimir 'ID da integração: ' + idIntegracaoTotalEstoque;
imprimir 'ID do lote de envio: ' + idLoteGeradoTotalEstoque;
imprimir 'ID no portal do gestor: ' + idGeradoTotalEstoque;
imprimir '--------- Portal do Gestor (Valor por grupo)-------';
imprimir 'Tipo envio: ' + tipoEnvioDados;
imprimir 'Mensagem: ' + mensagemGrupo;
imprimir 'Nome grupo 1: ' + nome1;
imprimir 'Nome grupo 2: ' + nome2;
imprimir 'Nome grupo 3: ' + nome3;
imprimir 'Nome grupo 4: ' + nome4;
imprimir 'Nome grupo 5: ' + nome5;
imprimir 'Nome grupo 6: ' + nome6;
imprimir 'Nome grupo 7: ' + nome7;
imprimir 'Nome grupo 8: ' + nome8;
imprimir 'Nome grupo 9: ' + nome9;
imprimir 'Nome grupo 10: ' + nome10;
imprimir 'Valor grupo 1: ' + valor1;
imprimir 'Valor grupo 2: ' + valor2;
imprimir 'Valor grupo 3: ' + valor3;
imprimir 'Valor grupo 4: ' + valor4;
imprimir 'Valor grupo 5: ' + valor5;
imprimir 'Valor grupo 6: ' + valor6;
imprimir 'Valor grupo 7: ' + valor7;
imprimir 'Valor grupo 8: ' + valor8;
imprimir 'Valor grupo 9: ' + valor9;
imprimir 'Valor grupo 10: ' + valor10;
imprimir 'Percentual grupo 1: ' + percentual1;
imprimir 'Percentual grupo 2: ' + percentual2;
imprimir 'Percentual grupo 3: ' + percentual3;
imprimir 'Percentual grupo 4: ' + percentual4;
imprimir 'Percentual grupo 5: ' + percentual5;
imprimir 'Percentual grupo 6: ' + percentual6;
imprimir 'Percentual grupo 7: ' + percentual7;
imprimir 'Percentual grupo 8: ' + percentual8;
imprimir 'Percentual grupo 9: ' + percentual9;
imprimir 'Percentual grupo 10: ' + percentual10;
imprimir 'ID da integração: ' + idIntegracaoGrupo;
imprimir 'ID do lote de envio: ' + idLoteGeradoGrupo;
imprimir 'ID no portal do gestor: ' + idGeradoGrupo;
imprimir '==================================================================';

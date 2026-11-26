/*Parâmetros:
Nome: exercicio
Descrição: Exercicio
Tipo do dado: inteiro
Obrigatório: Sim
*/

exercicio = parametros.exercicio.valor;


//endereco do ambiente oficial
hostPortalGestor="https://portaldogestor.betha.cloud/service-layer-portal-gestor/api/contratos/";

//endereco do ambiente de teste
//hostPortalGestor="https://portaldogestor.test.betha.cloud/service-layer-portal-gestor/api/contratos/";

configuracaoEnvio = {};
detalhamentoPatrimonioEnvio = {};
powerNumbers = '0';

configuracaoEnvioPortalGestor = Dados.patrimonio.v1.configuracaoPortalGestor.busca(criterio: "entidade.id = ${contextoExecucao.idEntidade}", primeiro: true);

se (configuracaoEnvioPortalGestor == [:]) {
    suspender("Sem configuração de envio para o Portal do Gestor");
}

filters = "exercicio = $exercicio";
enviosPortalGestor = Dados.patrimonio.v1.portalGestor.busca(criterio: filters, ordenacao: 'tipoDado asc');

se(enviosPortalGestor.size() < 1) {
    Dados.patrimonio.v1.portalGestor.criarPorExercicio(conteudo: exercicio);
    enviosPortalGestor = Dados.patrimonio.v1.portalGestor.busca(criterio: filters, ordenacao: 'tipoDado asc');
}

percorrer(enviosPortalGestor){
    configuracaoEnvio = item;
    respostaServico = Http.servico(hostPortalGestor + "powernumberspatrimonio")
            .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
            .cabecalho('Content-Type', 'application/json').GET();

    se(respostaServico.codigo() == 401) {
        suspender 'Token inválido, verifique sua configuração';
    }

    //-------------- Envia os dados do detalhamento patrimonio  -------------------------
    se (configuracaoEnvio.tipoDado == 'DETALHAMENTO_PATRIMONIO') {
        dadosEnvioPortalGestor = Dados.patrimonio.v1.portalGestorDados.busca(criterio: filters);
        dadosPowerNumber = Dados.patrimonio.v1.portalGestorPowerNumber.busca();

        percorrer(dadosPowerNumber){
            powerNumbers = item.valor1;
        }


        idIntegracaoDetalhamento = configuracaoEnvio.idIntegracao;
        imprimir 'IdIntegração: ' + idIntegracaoDetalhamento;

        idLoteGeradoDetalhamento = '';
        situacaoLoteDetalhamento = '';
        idGeradoDetalhamento = '';

        nome1=" "; nome2=" "; nome3=" "; nome4=" "; nome5=" "; nome6=" "; nome7=" "; nome8=" "; nome9=" "; nome10=" ";
        valor1='0'; valor2='0'; valor3='0'; valor4='0'; valor5='0'; valor6='0'; valor7='0'; valor8='0'; valor9='0'; valor10='0'; valorOutros='0';

        total = 0;

        percorrer(dadosEnvioPortalGestor){
            imprimir 'Indice: ' + indice;
            imprimir 'valores: ' + item;
            dadosEnvio = item;
            imprimir 'Item nome: ' + dadosEnvio.nome1;
            imprimir 'Item valor: ' + dadosEnvio.valor1;
            se(indice == 0) {
                se(dadosEnvio.id == 1) {
                    nome1 = dadosEnvio.nome1.expressao(~/"/).substituirPor("'"); valor1 = dadosEnvio.valor1;
                    total = total + dadosEnvio.valor1;
                }
            };
            se(indice == 1) {
                se(dadosEnvio.id == 1) {
                    nome2 = dadosEnvio.nome1.expressao(~/"/).substituirPor("'"); valor2 = dadosEnvio.valor1;
                    total = total + dadosEnvio.valor1;
                }
            };
            se(indice == 2) {
                se(dadosEnvio.id == 1) {
                    nome3 = dadosEnvio.nome1.expressao(~/"/).substituirPor("'"); valor3 = dadosEnvio.valor1;
                    total = total + dadosEnvio.valor1;
                }
            };
            se(indice == 3) {
                se(dadosEnvio.id == 1) {
                    nome4 = dadosEnvio.nome1.expressao(~/"/).substituirPor("'"); valor4 = dadosEnvio.valor1;
                    total = total + dadosEnvio.valor1;
                }
            };
            se(indice == 4) {
                se(dadosEnvio.id == 1) {
                    nome5 = dadosEnvio.nome1.expressao(~/"/).substituirPor("'"); valor5 = dadosEnvio.valor1;
                    total = total + dadosEnvio.valor1;
                }
            };
            se(indice == 5) {
                se(dadosEnvio.id == 1) {
                    nome6 = dadosEnvio.nome1.expressao(~/"/).substituirPor("'"); valor6 = dadosEnvio.valor1;
                    total = total + dadosEnvio.valor1;
                }
            };
            se(indice == 6) {
                se(dadosEnvio.id == 1) {
                    nome7 = dadosEnvio.nome1.expressao(~/"/).substituirPor("'"); valor7 = dadosEnvio.valor1;
                    total = total + dadosEnvio.valor1;
                }
            };
            se(indice == 7) {
                se(dadosEnvio.id == 1) {
                    nome8 = dadosEnvio.nome1.expressao(~/"/).substituirPor("'"); valor8 = dadosEnvio.valor1;
                    total = total + dadosEnvio.valor1;
                }
            };
            se(indice == 8) {
                se(dadosEnvio.id == 1) {
                    nome9 = dadosEnvio.nome1.expressao(~/"/).substituirPor("'"); valor9 = dadosEnvio.valor1;
                    total = total + dadosEnvio.valor1;
                }
            };
            se(indice == 9) {
                se(dadosEnvio.id == 1) {
                    nome10 = dadosEnvio.nome1.expressao(~/"/).substituirPor("'"); valor10 = dadosEnvio.valor1;
                    total = total + dadosEnvio.valor1;
                }
            };
        }

        valorOutros = powerNumbers - total;

        if (configuracaoEnvio.tipoEnvio == 'INSERCAO') {
            jsonInsertDetalhamento = [
                    '{"idIntegracao"' + ':"' + idIntegracaoDetalhamento + '",' +
                            '"detalhamentoPatrimonio"' + ': {' +
                            '"exercicio"' + ':' + configuracaoEnvio.exercicio + ',' +
                            '"nome1"' + ':"' + nome1 + '",' + '"nome2"' + ':"' + nome2 + '",' + '"nome3"' + ':"' + nome3 + '",' +
                            '"nome4"' + ':"' + nome4 + '",' + '"nome5"' + ':"' + nome5 + '",' + '"nome6"' + ':"' + nome6 + '",' +
                            '"nome7"' + ':"' + nome7 + '",' + '"nome8"' + ':"' + nome8 + '",' + '"nome9"' + ':"' + nome9 + '",' +
                            '"nome10"' + ':"' + nome10 + '",' + '"valor1"' + ':"' + valor1 + '",' + '"valor2"' + ':"' + valor2 + '",' +
                            '"valor3"' + ':"' + valor3 + '",' + '"valor4"' + ':"' + valor4 + '",' + '"valor5"' + ':"' + valor5 + '",' +
                            '"valor6"' + ':"' + valor6 + '",' + '"valor7"' + ':"' + valor7 + '",' + '"valor8"' + ':"' + valor8 + '",' +
                            '"valor9"' + ':"' + valor9 + '",' + '"valor10"' + ':"' + valor10 + '",' +
                            '"valorOutros"' + ':"' + valorOutros + '"}}'
            ]

            imprimir 'JsonDetalhamento: ' + jsonInsertDetalhamento;
            respostaInsertDetalhamento = Http.servico(hostPortalGestor + "detalhamentopatrimonio")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json')
                    .POST(jsonInsertDetalhamento, Http.JSON);

            imprimir 'resposta jsonDetalhamento: ' + respostaInsertDetalhamento;

            jsonInsertDetalhamento = respostaInsertDetalhamento.json();
            imprimir 'Json resposta Detalhamento' + jsonInsertDetalhamento;
            idLoteGeradoDetalhamento = jsonInsertDetalhamento.idLote;

            esperar 10000;

            //Busca as informações do lote gerado
            respostaLoteEnvio = Http.servico(hostPortalGestor + "detalhamentopatrimonio/{idLote}")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json').GET([idLote: idLoteGeradoDetalhamento]);

            jsonResposta = respostaLoteEnvio.json();
            situacaoLoteDetalhamento = jsonResposta.statusLote;

            idRetorno = jsonResposta.retorno.idGerado.id;
            idGeradoString = "'"+ idRetorno +"'";
            idGeradoDetalhamento = idGeradoString.expressao(~/[0-9]+/).concatenarValoresEncontrados();

            //Atualizar a configurao com o idLote de envio
            dados = [situacao: situacaoLoteDetalhamento, idLoteEnvio: idLoteGeradoDetalhamento, idGeradoPortal: idGeradoDetalhamento, tipoDado: 'DETALHAMENTO_PATRIMONIO', tipoEnvio: 'ATUALIZACAO'];
            Dados.patrimonio.v1.portalGestor.atualiza(parametros:[idPortalGestor : configuracaoEnvio.id],conteudo : dados);

        } else if (configuracaoEnvio.tipoEnvio == 'ATUALIZACAO' /*&& configuracaoEnvio.idLoteEnvio*/) {
            imprimir 'entrou - atualizacao';
            idGeradoDetalhamento = configuracaoEnvio.idGeradoPortal;
            idIntegracaoDetalhamento = configuracaoEnvio.idIntegracao;

            jsonUpdateDetalhamento = [
                    '{"idIntegracao"' + ':"' + idIntegracaoDetalhamento + '",' +
                            '"detalhamentoPatrimonio"' +  ': {' +
                            '"idGerado"' + ': {' +
                            '"id"' + ':' + idGeradoDetalhamento +
                            '},' +
                            '"nome1"' + ':"' + nome1 + '",' + '"nome2"' + ':"' + nome2 + '",' + '"nome3"' + ':"' + nome3 + '",' +
                            '"nome4"' + ':"' + nome4 + '",' + '"nome5"' + ':"' + nome5 + '",' + '"nome6"' + ':"' + nome6 + '",' +
                            '"nome7"' + ':"' + nome7 + '",' + '"nome8"' + ':"' + nome8 + '",' + '"nome9"' + ':"' + nome9 + '",' +
                            '"nome10"' + ':"' + nome10 + '",' + '"valor1"' + ':"' + valor1 + '",' + '"valor2"' + ':"' + valor2 + '",' +
                            '"valor3"' + ':"' + valor3 + '",' + '"valor4"' + ':"' + valor4 + '",' + '"valor5"' + ':"' + valor5 + '",' +
                            '"valor6"' + ':"' + valor6 + '",' + '"valor7"' + ':"' + valor7 + '",' + '"valor8"' + ':"' + valor8 + '",' +
                            '"valor9"' + ':"' + valor9 + '",' + '"valor10"' + ':"' + valor10 + '",' +
                            '"valorOutros"' + ':"' + valorOutros + '"}}'
            ]
            imprimir 'JsonDetalhamento: ' + jsonUpdateDetalhamento;
            respostaUpdateDetalhamento = Http.servico(hostPortalGestor + "detalhamentopatrimonio")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json')
                    .PATCH(jsonUpdateDetalhamento, Http.JSON);

            jsonUpdateDetalhamento = respostaUpdateDetalhamento.json();
            idLoteGeradoDetalhamento = jsonUpdateDetalhamento.idLote;
            //Aguardar 40s para execução da fila e retornar informações do lote
            esperar 10000;

            //Busca as informaes do lote gerado
            respostaLoteEnvio = Http.servico(hostPortalGestor + "detalhamentopatrimonio/{idLote}")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json').GET([idLote: idLoteGeradoDetalhamento]);

            jsonResposta = respostaLoteEnvio.json();
            situacaoLoteDetalhamento = jsonResposta.statusLote;

            //Atualizar a configurao com o idLote de envio
            dados = [situacao: situacaoLoteDetalhamento, idLoteEnvio: idLoteGeradoDetalhamento, idGeradoPortal: idGeradoDetalhamento, tipoDado: 'DETALHAMENTO_PATRIMONIO', tipoEnvio: 'ATUALIZACAO'];
            Dados.patrimonio.v1.portalGestor.atualiza(parametros:[idPortalGestor : configuracaoEnvio.id],conteudo : dados);
        }
    }

    //-------------- Envia os dados do power numbers -----------------------------
    se (configuracaoEnvio.tipoDado == 'POWER_NUMBERS') {
        idIntegracaoPowerNumbers = configuracaoEnvio.idIntegracao;
        idLoteGeradoPowerNumbers = '';
        situacaoLotePowerNumbers = '';
        idGeradoPowerNumbers = '';


        if (configuracaoEnvio.tipoEnvio == 'INSERCAO') {
            jsonInsert = [
                    '{"idIntegracao"' + ':"' + idIntegracaoPowerNumbers + '",' +
                            '"powerNumbersPatrimonio"' +  ': {' +
                            '"exercicio"' + ':' + configuracaoEnvio.exercicio + ',' +
                            '"patrimonio"' + ':"' + powerNumbers + '"}}'
            ]
            //Mensagens.sucesso("jsonInsert: "+jsonInsert);

            respostaInsert = Http.servico(hostPortalGestor + "powernumberspatrimonio")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json')
                    .POST(jsonInsert, Http.JSON);
            //Mensagens.sucesso("respostaInsert: "+respostaInsert);
            jsonInsert = respostaInsert.json();
            //Mensagens.sucesso("jsonInsert Lote: "+jsonInsert);
            idLoteGeradoPowerNumbers = jsonInsert.idLote;

            esperar 10000;

            //Busca as informaes do lote gerado
            respostaLoteEnvio = Http.servico(hostPortalGestor + "powernumberspatrimonio/{idLote}")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json').GET([idLote: idLoteGeradoPowerNumbers]);

            jsonResposta = respostaLoteEnvio.json();
            //Mensagens.sucesso("jsonResposta: "+jsonResposta);
            situacaoLotePowerNumbers = jsonResposta.statusLote;

            idRetorno = jsonResposta.retorno.idGerado.id;
            idGeradoString = "'"+ idRetorno +"'";
            idGeradoPowerNumbers = idGeradoString.expressao(~/[0-9]+/).concatenarValoresEncontrados();

            //Atualizar a configurao com o idLote de envio
            dados = [situacao: situacaoLotePowerNumbers, idLoteEnvio: idLoteGeradoPowerNumbers, idGeradoPortal: idGeradoPowerNumbers, tipoDado: 'POWER_NUMBERS', tipoEnvio: 'ATUALIZACAO'];
            Dados.patrimonio.v1.portalGestor.atualiza(parametros:[idPortalGestor : configuracaoEnvio.id],conteudo : dados);

        } else if (configuracaoEnvio.tipoEnvio == 'ATUALIZACAO' && configuracaoEnvio.idLoteEnvio) {
            idGeradoPowerNumbers = configuracaoEnvio.idGeradoPortal;
            idIntegracaoPowerNumbers = configuracaoEnvio.idIntegracao;

            jsonUpdate = [
                    '{"idIntegracao"' + ':"' + idIntegracaoPowerNumbers + '",' +
                            '"powerNumbersPatrimonio"' +  ': {' +
                            '"idGerado"' + ': {' +
                            '"id"' + ':' + idGeradoPowerNumbers +
                            '},' +
                            '"patrimonio"' + ':"' + powerNumbers + '"}}'
            ]

            respostaUpdate = Http.servico(hostPortalGestor + "powernumberspatrimonio")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json')
                    .PATCH(jsonUpdate, Http.JSON);

            jsonUpdate = respostaUpdate.json();
            idLoteGeradoPowerNumbers = jsonUpdate.idLote;

            esperar 10000;

            //Busca as informaes do lote gerado
            respostaLoteEnvio = Http.servico(hostPortalGestor + "powernumberspatrimonio/{idLote}")
                    .cabecalho('Authorization', 'Bearer ' + configuracaoEnvioPortalGestor.chaveAcesso.removeEspacos)
                    .cabecalho('Content-Type', 'application/json').GET([idLote: idLoteGeradoPowerNumbers]);

            jsonResposta = respostaLoteEnvio.json();
            situacaoLotePowerNumbers = jsonResposta.statusLote;

            //Atualizar a configurao com o idLote de envio
            dados = [situacao: situacaoLotePowerNumbers, idLoteEnvio: idLoteGeradoPowerNumbers, idGeradoPortal: idGeradoPowerNumbers, tipoDado: 'POWER_NUMBERS', tipoEnvio: 'ATUALIZACAO'];
            Dados.patrimonio.v1.portalGestor.atualiza(parametros:[idPortalGestor : configuracaoEnvio.id],conteudo : dados);
        }
    }
}

//------------------------ Gerao do LOG --------------------------------
tipoEnvioDados = '';
mensagemPowerNumbers = '';
mensagemDetalhamento = '';

se(configuracaoEnvio.tipoEnvio == 'INSERCAO') {
    tipoEnvioDados = 'Insere';
} senao {
    tipoEnvioDados = 'Atualiza';
}

situacaoLoteDetalhamento

se (situacaoLotePowerNumbers == 'P') {
    mensagemPowerNumbers = 'Lote processado com sucesso';
}
se (situacaoLotePowerNumbers == 'N') {
    mensagemPowerNumbers = 'Lote ainda no processado';
}
se (situacaoLotePowerNumbers == 'M') {
    mensagemPowerNumbers = 'Lote em processamento';
}
se (situacaoLotePowerNumbers == 'R') {
    mensagemPowerNumbers = 'Já existe dados para este ano nesta entidade';
}
se (situacaoLoteDetalhamento == 'P') {
    mensagemDetalhamento = 'Lote processado com sucesso';
}
se (situacaoLoteDetalhamento == 'N') {
    mensagemDetalhamento = 'Lote ainda no processado';
}
se (situacaoLoteDetalhamento == 'M') {
    mensagemDetalhamento = 'Lote em processamento';
}
se (situacaoLoteDetalhamento == 'R') {
    mensagemDetalhamento = 'Já existe dados para este ano nesta entidade';
}

imprimir '-- Envio Portal Gestor --';
imprimir 'Entidade: ' + configuracaoEnvio.entidade.nome;
imprimir 'Exercicio: ' + exercicio;
imprimir 'Data/hora do envio: ' + configuracaoEnvio.dataHoraEnvio.formatar('dd-MM-yyyy HH:mm:ss');
imprimir 'Total PowerNumbersPatrimonio enviado: ' + powerNumbers;
imprimir '';

imprimir '-- Total PowerNumbers --';
imprimir 'ID da integrao: ' + idIntegracaoPowerNumbers;
imprimir 'ID do lote de envio: ' + idLoteGeradoPowerNumbers;
imprimir 'ID no portal do gestor: ' + idGeradoPowerNumbers;

imprimir '-- Total por detalhamento --';
imprimir 'ID da integrao: ' + idIntegracaoDetalhamento;
imprimir 'ID do lote de envio: ' + idLoteGeradoDetalhamento;
imprimir 'ID no portal do gestor: ' + idGeradoDetalhamento;
imprimir '';
imprimir 'Log completo disponvel para download no resultado da execução do script.'

arquivo = Arquivo.novo('log_envio.txt','txt', [ encoding: 'iso-8859-1' ]);
arquivo.escrever('================= Log de Envio - Portal Gestor ===================');
arquivo.novaLinha();
arquivo.escrever('Entidade: ' + configuracaoEnvio.entidade.nome);
arquivo.novaLinha();
arquivo.escrever('Exercicio: ' + configuracaoEnvio.exercicio);
arquivo.novaLinha();
arquivo.escrever('Data/hora do envio: ' + configuracaoEnvio.dataHoraEnvio.formatar('dd-MM-yyyy HH:mm:ss'));
arquivo.novaLinha();
arquivo.novaLinha();
arquivo.escrever('--------- Portal do Gestor (Total powernumbers)-------');
arquivo.novaLinha();
arquivo.escrever('PowerNumbersPatrimonio: ' + powerNumbers);
arquivo.novaLinha();
arquivo.escrever('Tipo envio: ' + tipoEnvioDados);
arquivo.novaLinha();
arquivo.escrever('Mensagem: ' + mensagemPowerNumbers);
arquivo.novaLinha();
arquivo.novaLinha();
arquivo.escrever('ID da integrao: ' + idIntegracaoPowerNumbers);
arquivo.novaLinha();
arquivo.escrever('ID do lote de envio: ' + idLoteGeradoPowerNumbers);
arquivo.novaLinha();
arquivo.escrever('ID no portal do gestor: ' + idGeradoPowerNumbers);
arquivo.novaLinha();
arquivo.novaLinha();

arquivo.escrever('--------- Portal do Gestor (Detalhamento patrimonio)-------');
arquivo.novaLinha();
arquivo.escrever('Tipo envio: ' + tipoEnvioDados);
arquivo.novaLinha();
arquivo.escrever('Mensagem: ' + mensagemDetalhamento);
arquivo.novaLinha();
arquivo.escrever('Nome 1: ' + nome1);
arquivo.novaLinha();
arquivo.escrever('Nome 2: ' + nome2);
arquivo.novaLinha();
arquivo.escrever('Nome  3: ' + nome3);
arquivo.novaLinha();
arquivo.escrever('Nome  4: ' + nome4);
arquivo.novaLinha();
arquivo.escrever('Nome  5: ' + nome5);
arquivo.novaLinha();
arquivo.escrever('Nome  6: ' + nome6);
arquivo.novaLinha();
arquivo.escrever('Nome  7: ' + nome7);
arquivo.novaLinha();
arquivo.escrever('Nome  8: ' + nome8);
arquivo.novaLinha();
arquivo.escrever('Nome  9: ' + nome9);
arquivo.novaLinha();
arquivo.escrever('Nome  10: ' + nome10);
arquivo.novaLinha();
arquivo.escrever('Valor  1: ' + valor1);
arquivo.novaLinha();
arquivo.escrever('Valor  2: ' + valor2);
arquivo.novaLinha();
arquivo.escrever('Valor  3: ' + valor3);
arquivo.novaLinha();
arquivo.escrever('Valor  4: ' + valor4);
arquivo.novaLinha();
arquivo.escrever('Valor  5: ' + valor5);
arquivo.novaLinha();
arquivo.escrever('Valor  6: ' + valor6);
arquivo.novaLinha();
arquivo.escrever('Valor  7: ' + valor7);
arquivo.novaLinha();
arquivo.escrever('Valor  8: ' + valor8);
arquivo.novaLinha();
arquivo.escrever('Valor  9: ' + valor9);
arquivo.novaLinha();
arquivo.escrever('Valor  10: ' + valor10);
arquivo.novaLinha();
arquivo.escrever('Valor  Outros: ' + valorOutros);
arquivo.novaLinha();
arquivo.novaLinha();
arquivo.escrever('ID da integrao: ' + idIntegracaoDetalhamento);
arquivo.novaLinha();
arquivo.escrever('ID do lote de envio: ' + idLoteGeradoDetalhamento);
arquivo.novaLinha();
arquivo.escrever('ID no portal do gestor: ' + idGeradoDetalhamento);
arquivo.novaLinha();

arquivo.escrever('==================================================================');

Resultado.arquivo(arquivo, 'log_envio.txt', 'Portal do gestor');
retornar arquivo;
registrar = { arquivoParam, Fonte_Tributos, buscaTabAnexo, codigoTabAnexo, buscaAnexo, encodingArquivo ->
    arquivoXml = Arquivo.ler(arquivoParam, 'xml', [ encoding: encodingArquivo ]);

    atividadesContribuinte = [];
    qualificacaoAtividade = 'NÃO';
    codigoCnae = '';
    protocoloInscricaoAtividade = '';
    percentualAtividade = '';
    dataAtualizacaolAtividade = '';
    usuarioAtualizacaolAtividade = '';
    descricaoCnaes = '';

    percorrer(enquanto: { arquivoXml.contemProximo() }) {
        arquivoXml.proximo()
        se(!arquivoXml.ehTipoFimElemento() && arquivoXml.contemValor()) {
            se(arquivoXml.nome() == 'RAE_CALIF_ACTV') {
                qualificacaoAtividade = arquivoXml.valor();
                se(qualificacaoAtividade == '1') {
                    qualificacaoAtividade = 'SIM';
                } senao {
                    qualificacaoAtividade = 'NAO';
                }
                imprimir 'qualificacaoAtividade: ' + arquivoXml.valor() + '-' + qualificacaoAtividade;
            }
            se(arquivoXml.nome() == 'RAE_TAE_COD_ACTVD') {
                codigoCnae = arquivoXml.valor();
                filtroCnaes = "codigoCnae = '$codigoCnae'"
                descricaoCnaes = Fonte_Tributos.cnaes.busca(criterio: filtroCnaes,primeiro: true);
                descricaoCnaes = descricaoCnaes.descricao ;
                imprimir 'codigoCnae: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RAE_RGE_PRA_PROTOCOLO') {
                protocoloInscricaoAtividade = arquivoXml.valor();
                imprimir 'protocoloInscricaoAtividade: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RAE_PORCENT') {
                percentualAtividade = arquivoXml.valor();
                imprimir 'percentualAtividade: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RAE_FEC_ACTL') {
                dataAtualizacaolAtividade = arquivoXml.valor();
                imprimir 'dataAtualizacaolAtividade: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RAE_TUS_COD_USR') {
                usuarioAtualizacaolAtividade = arquivoXml.valor();
                imprimir 'usuarioAtualizacaolAtividade: ' + arquivoXml.valor();
            }
        }

        se(arquivoXml.nome() == 'RUC_ACTV_ECON' && arquivoXml.ehTipoFimElemento() && codigoCnae != '') {
            atividadesContribuinte << [protocolo                   : protocoloInscricaoAtividade,
                                       codigoCnae                  : codigoCnae,
                                       descricaoCnaes              : descricaoCnaes,
                                       qualificacaoAtividade       : qualificacaoAtividade,


                                       percentualAtividade         : percentualAtividade,
                                       dataAtualizacaolAtividade   : dataAtualizacaolAtividade,
                                       usuarioAtualizacaolAtividade: usuarioAtualizacaolAtividade];
        }

    }

    return atividadesContribuinte;
}

Scripts.exportar(registrar: registrar);

/*
percentualAtividade
dataAtualizacaolAtividade
usuarioAtualizacaolAtividade

* */
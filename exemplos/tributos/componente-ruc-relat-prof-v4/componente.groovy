registrar = { arquivoParam, Fonte_Tributos, buscaTabAnexo, codigoTabAnexo, buscaAnexo, encodingArquivo ->
    arquivoXml = Arquivo.ler(arquivoParam, 'xml', [ encoding: encodingArquivo ]);

    profissionais = [];
    protocoloProfissional = '';
    tipoRelacaoProfissional = '';
    percentualParticipacaoProfissional = '';
    ufProfissional = '';
    crcProfissional = '';
    datainicioParticipalProfissional = '';
    cpfCNPJProfissional = '';
    qualificacaoProfissional = '';
    datafimParticipalProfissional = '';
    sitEmpreendimentoProfissional = '';
    dataAtualizacaoProfissional = '';
    percentualCapitalVotanteProfissional = '';

    percorrer(enquanto: { arquivoXml.contemProximo() }) {
        arquivoXml.proximo()

        se(!arquivoXml.ehTipoFimElemento() && arquivoXml.contemValor()) {
            se(arquivoXml.nome() == 'RRP_RGE_PRA_PROTOCOLO') {
                protocoloProfissional = arquivoXml.valor();
                imprimir 'protocolo: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RRP_CGC_CPF_SECD') {
                cpfCNPJProfissional = arquivoXml.valor();
                imprimir 'cpfCNPJ: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RRP_TGE_VTIP_RELAC') {
                tipoRelacaoProfissional = arquivoXml.valor();
                tipoRelacaoProfissional = buscaAnexo(tipoRelacaoProfissional, '24');
                imprimir 'tipoRelacao: ' + arquivoXml.valor() + '-' + tipoRelacaoProfissional;
            }
            se(arquivoXml.nome() == 'RRP_PORC_PART') {
                percentualParticipacaoProfissional = arquivoXml.valor();
                percentualParticipacaoProfissional =  Numeros.numero(percentualParticipacaoProfissional) / 100 ;
                imprimir 'percentualParticipacao: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RRP_UF_CRC_CTDR' && tipoRelacaoProfissional == 'Contabilista') {
                ufProfissional = arquivoXml.valor();
                imprimir 'dataAutenticacao: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RRP_CRC_CTDR' && tipoRelacaoProfissional == 'Contabilista') {
                crcProfissional = arquivoXml.valor();
                imprimir 'crcProfissional: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RRP_TGE_VSIT_EMPL') {
                sitEmpreendimentoProfissional = arquivoXml.valor();
                se(sitEmpreendimentoProfissional == '1') {
                    sitEmpreendimentoProfissional = 'Ativo';
                } senao {
                    sitEmpreendimentoProfissional = 'Inativo';
                }
                imprimir 'sitEmpreendimentoProfissional: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RRP_FEC_INIC_PART') {
                datainicioParticipalProfissional = arquivoXml.valor();
                imprimir 'datainicioParticipalProfissional: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RRP_FEC_FIN_PART') {
                datafimParticipalProfissional = arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RRP_TGE_VCOD_QUAL') {
                qualificacaoProfissional = arquivoXml.valor();
               //qualificacaoProfissional = buscaAnexo(qualificacaoProfissional, '2005');
                imprimir 'qualificacaoProfissional: ' + arquivoXml.valor() + '-' + qualificacaoProfissional;
            }
            se(arquivoXml.nome() == 'RRP_FEC_ACTL') {
                dataAtualizacaoProfissional = arquivoXml.valor();
                imprimir 'dataAtualizacaoProfissional: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RRP_PORC_CAP_VOTA') {
                percentualCapitalVotanteProfissional = arquivoXml.valor();
                imprimir 'percentualCapitalVotanteProfissional: ' + arquivoXml.valor();
            }
        }
        se(arquivoXml.nome() == 'RUC_RELAT_PROF' && arquivoXml.ehTipoFimElemento()) {
            profissionais << [
                    protocoloProfissional               : protocoloProfissional,
                    tipoRelacaoProfissional             : tipoRelacaoProfissional,
                    percentualParticipacaoProfissional  : percentualParticipacaoProfissional,
                    ufProfissional                      : ufProfissional,
                    crcProfissional                     : crcProfissional,
                    datainicioParticipalProfissional    : datainicioParticipalProfissional,
                    cpfCNPJProfissional                 : cpfCNPJProfissional,
                    qualificacaoProfissional            : qualificacaoProfissional,
                    datafimParticipalProfissional       : datafimParticipalProfissional,
                    sitEmpreendimentoProfissional       : sitEmpreendimentoProfissional,
                    dataAtualizacaoProfissional         : dataAtualizacaoProfissional,
                    percentualCapitalVotanteProfissional: percentualCapitalVotanteProfissional
            ];
        }

    }

     return profissionais;

}
Scripts.exportar(registrar: registrar);
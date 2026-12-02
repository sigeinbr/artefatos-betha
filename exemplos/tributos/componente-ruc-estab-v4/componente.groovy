registrar = { arquivoParam, Fonte_Tributos, buscaTabAnexo, codigoTabAnexo, buscaAnexo, encodingArquivo ->
    arquivoXml = Arquivo.ler(arquivoParam, 'xml', [ encoding: encodingArquivo ]);


    informacaoLocalizacaoEstabelecimento = [];
    protocoloEstabelecimento = 0;
    nomeFantasiaEstabelecimento = '';
    numeroEnderecoEstabelecimento = '';
    numeroRegistroPropriedadeEstabelecimento = '';
    complementoEstabelecimento = '';
    referenciaEstabelecimento = '';
    tipoLogradouroEstabelecimento = '';
    nomeLogradouroEstabelecimento = '';
    bairroEstabelecimento = '';
    ufEstabelecimento = '';
    cepEstabelecimento = '';
    codigoMunicipioEstabelecimento = '';
    sequencialEstabelecimento = '';
    tipoEstabelecimento = 'Matriz';
    tipoRegistroEstabelecimento = '';
    condicaoUsoEstabelecimento = '';
    areaEstabelecimento = '';
    unidadeAreaEstabelecimento = '';
    usuarioTransacaoEstabelecimento = '';
    nireFilialEstabelecimento = '';
    cpfCNPJFilialEstabelecimento = '';

    percorrer(enquanto: { arquivoXml.contemProximo() }) {

        arquivoXml.proximo()
        se(!arquivoXml.ehTipoFimElemento() && arquivoXml.contemValor()) {
            se(arquivoXml.nome() == 'RES_RGE_PRA_PROTOCOLO') {
                protocoloEstabelecimento = arquivoXml.valor();
                imprimir 'protocoloEstabelecimento: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RES_IDE_ESTAB') {
                sequencialEstabelecimento = arquivoXml.valor();
                imprimir 'sequencialEstabelecimento: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RES_TIP_ESTAB') {
                tipoEstabelecimento = arquivoXml.valor();
                se(tipoEstabelecimento == '2') {
                    tipoEstabelecimento = 'Filial';
                }
                imprimir 'tipoEstabelecimento: ' + arquivoXml.valor() + '-' + tipoEstabelecimento;
            }

            se(arquivoXml.nome() == 'RES_TGE_VTIP_REG') {
                tipoRegistroEstabelecimento = arquivoXml.valor();
                tipoRegistroEstabelecimento = buscaAnexo(tipoRegistroEstabelecimento, '155');
                imprimir 'tipoRegistroEstabelecimento: ' + arquivoXml.valor() + '-' + tipoRegistroEstabelecimento;
            }

            se(arquivoXml.nome() == 'RES_TGE_VCOND_USO') {
                condicaoUsoEstabelecimento = arquivoXml.valor();
                condicaoUsoEstabelecimento = buscaAnexo(condicaoUsoEstabelecimento, '152');
                imprimir 'condicaoUsoEstabelecimento: ' + arquivoXml.valor() + '-' + condicaoUsoEstabelecimento;
            }

            se(arquivoXml.nome() == 'RES_AREA') {
                areaEstabelecimento = arquivoXml.valor();
                imprimir 'areaEstabelecimento: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RES_TGE_VUNI_MEDID') {
                unidadeAreaEstabelecimento = arquivoXml.valor();
                unidadeAreaEstabelecimento = buscaAnexo(unidadeAreaEstabelecimento, '156');
                imprimir 'unidadeAreaEstabelecimento: ' + arquivoXml.valor() + '-' + unidadeAreaEstabelecimento;
            }

            se(arquivoXml.nome() == 'RES_TUS_COD_USR') {
                usuarioTransacaoEstabelecimento = arquivoXml.valor();
                imprimir ' usuarioTransacaoEstabelecimento: ' + arquivoXml.valor();
            }


            se(arquivoXml.nome() == 'RES_NOM_ESTAB') {
                nomeFantasiaEstabelecimento = arquivoXml.valor();
                imprimir 'nomeFantasiaEstabelecimento: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RES_NUME') {
                numeroEnderecoEstabelecimento = arquivoXml.valor();
                imprimir 'numeroEnderecoEstabelecimento: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RES_IDENT_COMP') {
                complementoEstabelecimento = arquivoXml.valor();
                imprimir 'complementoEstabelecimento: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RES_REFER') {
                referenciaEstabelecimento = arquivoXml.valor();
                imprimir 'referenciaEstabelecimento: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RES_TTL_TIP_LOGRADORO') {
                tipoLogradouroEstabelecimento = arquivoXml.valor();
                imprimir 'tipoLogradouroEstabelecimento: ' + arquivoXml.valor();
            }


            se(arquivoXml.nome() == 'RES_DIRECCION') {
                nomeLogradouroEstabelecimento = arquivoXml.valor();
                imprimir 'nomeLogradouroEstabelecimento: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RES_URBANIZACION') {
                bairroEstabelecimento = arquivoXml.valor();
                imprimir 'bairroEstabelecimento: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RES_TES_COD_ESTADO') {
                se(arquivoXml.contemValor()) {
                    ufEstabelecimento = arquivoXml.valor();
                    imprimir 'ufEstabelecimento: ' + arquivoXml.valor();
                }
            }
            se(arquivoXml.nome() == 'RES_ZONA_POSTAL') {
                cepEstabelecimento = arquivoXml.valor();
                imprimir 'cepEstabelecimento: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RES_NIRE_SEDE') {
                nireFilialEstabelecimento = arquivoXml.valor();
                imprimir 'nireFilialEstabelecimento: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RES_CNPJ_SEDE') {
                cpfCNPJFilialEstabelecimento = arquivoXml.valor();
                imprimir 'cpfCNPJFilialEstabelecimento: ' + arquivoXml.valor();
            }


            se(arquivoXml.nome() == 'RES_TMU_COD_MUN') {
                codigoMunicipioEstabelecimento = '98' + Caracteres.esquerda(arquivoXml.valor(), 4);
                filtroMunicipios = "codigoSIAFI = $codigoMunicipioEstabelecimento";
                dadosMunicipios = Fonte_Tributos.municipios.busca(criterio: filtroMunicipios, primeiro: true);
                codigoMunicipioEstabelecimento = dadosMunicipios.nome;
                imprimir 'codigoMunicipioEstabelecimento: ' + arquivoXml.valor() + '-' + codigoMunicipioEstabelecimento;


            }


            se(arquivoXml.nome() == 'RCO_NUME') {
                numeroCasa = arquivoXml.valor();
                imprimir 'numeroCasa: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RCO_CAJA_PO') {
                numeroCxPostal = arquivoXml.valor();
                imprimir 'numeroCxPostal: ' + arquivoXml.valor();

            }

        }

        se(arquivoXml.nome() == 'RUC_ESTAB' && protocoloEstabelecimento != '' && protocoloEstabelecimento != 0 && arquivoXml.ehTipoFimElemento()) {
            informacaoLocalizacaoEstabelecimento << [protocoloEstabelecimento                : protocoloEstabelecimento,
                                                     nomeFantasiaEstabelecimento             : nomeFantasiaEstabelecimento,
                                                     numeroEnderecoEstabelecimento           : numeroEnderecoEstabelecimento,
                                                     numeroRegistroPropriedadeEstabelecimento: numeroRegistroPropriedadeEstabelecimento,
                                                     complementoEstabelecimento              : complementoEstabelecimento,
                                                     referenciaEstabelecimento               : referenciaEstabelecimento,
                                                     tipoLogradouroEstabelecimento           : tipoLogradouroEstabelecimento,
                                                     nomeLogradouroEstabelecimento           : nomeLogradouroEstabelecimento,
                                                     bairroEstabelecimento                   : bairroEstabelecimento,
                                                     ufEstabelecimento                       : ufEstabelecimento,
                                                     cepEstabelecimento                      : cepEstabelecimento,
                                                     codigoMunicipioEstabelecimento          : codigoMunicipioEstabelecimento,
                                                     sequencialEstabelecimento               : sequencialEstabelecimento,
                                                     tipoEstabelecimento                     : tipoEstabelecimento,
                                                     tipoRegistroEstabelecimento             : tipoRegistroEstabelecimento,
                                                     condicaoUsoEstabelecimento              : condicaoUsoEstabelecimento,
                                                     areaEstabelecimento                     : areaEstabelecimento,
                                                     unidadeAreaEstabelecimento              : unidadeAreaEstabelecimento,
                                                     usuarioTransacaoEstabelecimento         : usuarioTransacaoEstabelecimento,
                                                     nireFilialEstabelecimento               : nireFilialEstabelecimento,
                                                     cpfCNPJFilialEstabelecimento            : cpfCNPJFilialEstabelecimento];
        }


    }

    return informacaoLocalizacaoEstabelecimento;

}
Scripts.exportar(registrar: registrar);  
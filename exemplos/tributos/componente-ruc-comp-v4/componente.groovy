registrar = { arquivoParam, Fonte_Tributos, buscaTabAnexo, codigoTabAnexo, buscaAnexo, encodingArquivo ->
    arquivoXml = Arquivo.ler(arquivoParam, 'xml', [ encoding: encodingArquivo ]);

    InformacaoComplementarContribuinte = [];
    protocoloComplemento = 0;
    nascimento = '';
    registroMercantil = '';
    codNaturezaJurica = '';
    descNaturezaJuridica = '';
    domicilioPais = '';
    dataIncorporacao = '';
    capitalSocial = '';
    dataRegistroCapitalSocial = '';
    sexo = '';
    numeroCasa = '';
    vPais = '';
    ufExt = '';
    usuarioJucesc = '';
    complementoApEsc = '';
    referencia = '';
    tipoLogradouro = '';
    nomeLogradouro = '';
    bairro = '';
    codigoEstado = '';
    cep = '';
    codigoMunicipio = '';
    dataRegistroMercantil = '';
    valorTipoDocumento = '';

    percorrer(enquanto: { arquivoXml.contemProximo() }) {

        arquivoXml.proximo()

        se(!arquivoXml.ehTipoFimElemento() && arquivoXml.contemValor()) {
            se(arquivoXml.nome() == 'RCO_RGE_PRA_PROTOCOLO') {
                protocoloComplemento = arquivoXml.valor();
                imprimir 'protocoloComplemento: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RCO_FEC_CONST_NASC') {
                nascimento = arquivoXml.valor();
                imprimir 'nascimento: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RCO_NUM_REG_MERC') {
                registroMercantil = arquivoXml.valor();
                imprimir 'registroMercantil: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RCO_FEC_REG_MERC') {
                dataRegistroMercantil = arquivoXml.valor();
                imprimir 'dataRegistroMercantil: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RCO_TGE_VTIP_DOC') {
                valorTipoDocumento = arquivoXml.valor();
                valorTipoDocumento = buscaAnexo(valorTipoDocumento, '151');
                imprimir 'ValorTipoDocumento: ' + arquivoXml.valor() + '-' + valorTipoDocumento;
            }
            se(arquivoXml.nome() == 'RCO_TNC_COD_NATUR') {
                codNaturezaJurica = arquivoXml.valor();
                filtroNaturezasJuridicas = "id = $codNaturezaJurica" ;
                dadosNaturezasJuridicas = Fonte_Tributos.naturezasJuridicas.busca(criterio: filtroNaturezasJuridicas, primeiro: true);
                descNaturezaJuridica = dadosNaturezasJuridicas.descricao ;
                imprimir 'codNaturezaJurica: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RCO_DOMIC_PAIS') {
                se(arquivoXml.contemValor()) {
                    domicilioPais = arquivoXml.valor();
                    se(domicilioPais == 2) {
                        domicilioPais = 'Não';
                    } senao {
                        domicilioPais = 'Sim';
                    }
                    imprimir 'domicilioPais: ' + arquivoXml.valor() + '-' + domicilioPais;
                }
            }

            se(arquivoXml.nome() == 'RCO_FEC_INCORP') {
                se(arquivoXml.contemValor()) {
                    dataIncorporacao = arquivoXml.valor();
                    imprimir 'dataIncorporacao: ' + arquivoXml.valor();
                }
            }


            se(arquivoXml.nome() == 'RCO_VAL_CAP_SOC') {
                se(arquivoXml.contemValor()) {
                    capitalSocial = arquivoXml.valor();
                    imprimir 'capitalSocial: ' + arquivoXml.valor();
                }
            }
            se(arquivoXml.nome() == 'RCO_NUME') {
                se(arquivoXml.contemValor()) {
                    numeroCasa = arquivoXml.valor();
                    imprimir 'numeroCasa: ' + arquivoXml.valor();
                }
            }

            se(arquivoXml.nome() == 'RCO_TGE_VPAIS') {
                se(arquivoXml.contemValor()) {
                    vPais = arquivoXml.valor();
                    filtroPaises = "codigoBacen like '$vPais%' "
                    dadosPaises = Fonte_Tributos.paises.busca(criterio: filtroPaises, primeiro: true);
                    vPais = dadosPaises.nome;
                    imprimir 'vPais: ' + arquivoXml.valor() + '-' + vPais;
                }
            }

            se(arquivoXml.nome() == 'RCO_RUC_EXT_UF') {
                se(arquivoXml.contemValor()) {
                    ufExt = arquivoXml.valor();
                    imprimir 'ufExt: ' + arquivoXml.valor();
                }
            }

            se(arquivoXml.nome() == 'RCO_TUS_COD_USR') {
                se(arquivoXml.contemValor()) {
                    usuausuarioJucesc = arquivoXml.valor();
                    imprimir 'usuarioJucesc: ' + arquivoXml.valor();
                }
            }

            se(arquivoXml.nome() == 'RCO_IDENT_COMP') {
                se(arquivoXml.contemValor()) {
                    complementoApEsc = arquivoXml.valor();
                    imprimir 'complementoApEsc: ' + arquivoXml.valor();
                }
            }

            se(arquivoXml.nome() == 'RCO_REFER') {
                se(arquivoXml.contemValor()) {
                    referencia = arquivoXml.valor();
                    imprimir 'referencia: ' + arquivoXml.valor();
                }
            }

            se(arquivoXml.nome() == 'RCO_TTL_TIP_LOGRADORO') {
                se(arquivoXml.contemValor()) {
                    tipoLogradouro = arquivoXml.valor();
                    imprimir 'tipoLogradouro: ' + arquivoXml.valor();
                }
            }

            se(arquivoXml.nome() == 'RCO_DIRECCION') {
                se(arquivoXml.contemValor()) {
                    nomeLogradouro = arquivoXml.valor();
                    imprimir 'nomeLogradouro: ' + arquivoXml.valor();
                }
            }

            se(arquivoXml.nome() == 'RCO_URBANIZACION') {
                se(arquivoXml.contemValor()) {
                    bairro = arquivoXml.valor();
                    imprimir 'bairro: ' + arquivoXml.valor();
                }
            }

            se(arquivoXml.nome() == 'RCO_TES_COD_ESTADO') {
                se(arquivoXml.contemValor()) {
                    codigoEstado = arquivoXml.valor();
                    imprimir 'codigoEstado: ' + arquivoXml.valor();
                }
            }

            se(arquivoXml.nome() == 'RCO_ZONA_POSTAL') {
                se(arquivoXml.contemValor()) {
                    cep = arquivoXml.valor();
                    imprimir 'cep: ' + arquivoXml.valor();
                }
            }

            se(arquivoXml.nome() == 'RCO_TMU_COD_MUN') {
                se(arquivoXml.contemValor()) {
                    codigoMunicipio = '98' + Caracteres.esquerda(arquivoXml.valor(), 4);
                    filtroMunicipios = "codigoSIAFI = $codigoMunicipio";
                    dadosMunicipios = Fonte_Tributos.municipios.busca(criterio: filtroMunicipios, primeiro: true);
                    codigoMunicipio = dadosMunicipios.nome;
                    imprimir 'codigoMunicipio: ' + arquivoXml.valor() + '-' + codigoMunicipio;
                }
            }

        }
        se(arquivoXml.nome() == 'RUC_COMP' && protocoloComplemento != '' && protocoloComplemento != 0 && arquivoXml.ehTipoFimElemento()) {
            InformacaoComplementarContribuinte << [protocoloComplemento     : protocoloComplemento,
                                                   nascimento               : nascimento,
                                                   registroMercantil        : registroMercantil,
                                                   dataRegistroMercantil    : dataRegistroMercantil,
                                                   valorTipoDocumento       : valorTipoDocumento,
                                                   codNaturezaJurica        : codNaturezaJurica,
                                                   descNaturezaJuridica     : descNaturezaJuridica ,
                                                   domicilioPais            : domicilioPais,
                                                   dataIncorporacao         : dataIncorporacao,
                                                   capitalSocial            : capitalSocial,
                                                   dataRegistroCapitalSocial: dataRegistroCapitalSocial,
                                                   sexo                     : sexo,
                                                   numeroCasa               : numeroCasa,
                                                   vPais                    : vPais,
                                                   ufExt                    : ufExt,
                                                   usuarioJucesc            : usuarioJucesc,
                                                   complementoApEsc         : complementoApEsc,
                                                   referencia               : referencia,
                                                   tipoLogradouro           : tipoLogradouro,
                                                   nomeLogradouro           : nomeLogradouro,
                                                   bairro                   : bairro,
                                                   codigoEstado             : codigoEstado,
                                                   cep                      : cep,
                                                   codigoMunicipio          : codigoMunicipio];
        }
    }

    return InformacaoComplementarContribuinte;
}
Scripts.exportar(registrar: registrar);
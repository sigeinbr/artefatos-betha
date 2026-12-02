registrar = { arquivoParam, Fonte_Tributos, buscaTabAnexo, codigoTabAnexo, buscaAnexo, encodingArquivo ->
    arquivoXml = Arquivo.ler(arquivoParam, 'xml', [ encoding: encodingArquivo ]);

    informacoesGerais = [];
    protocoloGeral = '';
    inscricaoEstadualGeral = '';
    tipoEmpresaGeral = '';
    tipoPessoaGeral = '';
    dataAutenticacaoGeral = '';
    dataInicioAtividadeGeral = '';
    cpfCNPJGeral = '';
    tipoInscricaoGeral = '';
    razaoSocialGeral = '';
    municipiosGeral = '';
    porteEmpresaGeral = '';
    optanteSimplesGeral = '';
    origemAtualizacaoGeral = '';
    usuarioEnvioGeral = '';
    motivoBaixaEmpresaContribGeral = '';

    percorrer(enquanto: { arquivoXml.contemProximo() }) {
        arquivoXml.proximo()
        se(!arquivoXml.ehTipoFimElemento() && arquivoXml.contemValor()) {
            se(arquivoXml.nome() == 'RGE_PRA_PROTOCOLO') {
                protocoloGeral = arquivoXml.valor();
                imprimir 'protocoloGeral: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RGE_RUC') {
                inscricaoEstadualGeral = arquivoXml.valor();
                imprimir 'inscricaoEstadualGeral: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RGE_TGE_VTIP_REG') {
                tipoEmpresaGeral = arquivoXml.valor();
                tipoEmpresaGeral = buscaAnexo(tipoEmpresaGeral, '257');
                imprimir 'tipoEmpresaGeral: ' + arquivoXml.valor() + '-' + tipoEmpresaGeral;
            }
            se(arquivoXml.nome() == 'RGE_TGE_VTIP_CTRIB') {
                tipoEmpresaContribGeral = arquivoXml.valor();
                tipoEmpresaContribGeral = buscaAnexo(tipoEmpresaContribGeral, '153');
                imprimir 'tipoEmpresaContribGeral: ' + arquivoXml.valor() + '-' + tipoEmpresaContribGeral;
            }
            se(arquivoXml.nome() == 'RGE_TGE_VTIP_PERS') {
                tipoPessoaGeral = arquivoXml.valor();
              //  tipoPessoaGeral = buscaAnexo(tipoPessoaGeral, '233');
           
            //  se(tipoPessoaGeral == 'Pessoa Física' || tipoPessoaGeral == 'Pessoa Física No Exterior') {
               se(tipoPessoaGeral == '1' || tipoPessoaGeral == '3') {
                    tipoPessoaGeral = 'FISICA';
                } senao {
                    tipoPessoaGeral = 'JURIDICA';
                }
              
                imprimir 'tipoPessoaGeral: ' + arquivoXml.valor() + '-' + tipoPessoaGeral;
            }
            se(arquivoXml.nome() == 'RGE_FEC_SIT_CAD') {
                dataAutenticacaoGeral = arquivoXml.valor();
                imprimir 'dataAutenticacaoGeral: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RGE_FEC_INI_ACT_EC') {
                dataInicioAtividadeGeral = arquivoXml.valor();
                imprimir 'dataInicioAtividadeGeral: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RGE_CGC_CPF') {
                cpfCNPJGeral = arquivoXml.valor();
                imprimir 'cpfCNPJGeral: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RGE_OPT_SIMP') {
                optanteSimplesGeral = arquivoXml.valor();
                se(optanteSimplesGeral == 'S') {
                    optanteSimplesGeral = 'Sim';
                } senao {
                    optanteSimplesGeral = 'Não'
                }
                imprimir 'optanteSimplesGeral: ' + arquivoXml.valor() + '-' + optanteSimplesGeral;
            }
            se(arquivoXml.nome() == 'RGE_TGE_VORIG_ACTU') {
                origemAtualizacaoGeral = arquivoXml.valor();
                se(origemAtualizacaoGeral == '91') {
                    origemAtualizacaoGeral = 'Junta Comercial';
                }
                imprimir 'origemAtualizacaoGeral: ' + arquivoXml.valor() + '-' + origemAtualizacaoGeral;
            }
            se(arquivoXml.nome() == 'RGE_TGE_VTIP_INSC') {
                tipoInscricaoGeral = arquivoXml.valor();
                se(tipoInscricaoGeral == '1') {
                    tipoInscricaoGeral = 'Primeira empresa'
                }
                imprimir 'tipoInscricaoGeral: ' + arquivoXml.valor() + '-' + tipoInscricaoGeral;
            }

            se(arquivoXml.nome() == 'RGE_NOMB') {
                razaoSocialGeral = arquivoXml.valor();
                imprimir 'razaoSocialGeral: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RGE_TUS_COD_USR') {
                usuarioEnvioGeral = arquivoXml.valor();
                imprimir 'usuarioEnvioGeral: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RGE_CODG_MUN') {
                municipiosGeral = '98' + Caracteres.esquerda(arquivoXml.valor(), 4);
                filtroMunicipios = "codigoSIAFI = $municipiosGeral";
                dadosMunicipios = Fonte_Tributos.municipios.busca(criterio: filtroMunicipios, primeiro: true);
                municipiosGeral = dadosMunicipios.nome;
                imprimir 'municipiosGeral: ' + arquivoXml.valor() + '-' + municipiosGeral;
            }
            se(arquivoXml.nome() == 'RGE_TUF_COD_UF') {
                siglaUFGeral = arquivoXml.valor();
                imprimir 'siglaUFGeral: ' + arquivoXml.valor();
            }
             se(arquivoXml.nome() == 'RGE_TGE_VTAMANHO') {
                porteEmpresaGeral = arquivoXml.valor();

                se(porteEmpresaGeral == '1' && tipoEmpresaGeral == 'MEI') {
                    porteEmpresaGeral = 'MICROEMPREENDEDOR_INDIVIDUAL';
                }
              
                se(porteEmpresaGeral == '1' && tipoEmpresaGeral != 'MEI'){
                    porteEmpresaGeral = 'MICROEMPRESA';
                }  
              
                se(porteEmpresaGeral == '7' && tipoEmpresaGeral == 'MEI') {
                    porteEmpresaGeral = 'MICROEMPREENDEDOR_INDIVIDUAL';
                }
              
                se(porteEmpresaGeral == '7' && tipoEmpresaGeral != 'MEI'){
                    porteEmpresaGeral = 'NAO_CLASSIFICADA';
                }

                se(porteEmpresaGeral == '2' || porteEmpresaGeral == '4' || porteEmpresaGeral == '5' || porteEmpresaGeral == '6' && tipoEmpresaGeral != 'EIRELI') {
                    porteEmpresaGeral = 'EMPRESA_PEQUENO_PORTE';
                }
              
                se(porteEmpresaGeral == '2' || porteEmpresaGeral == '4' || porteEmpresaGeral == '5' || porteEmpresaGeral == '6' && tipoEmpresaGeral == 'EIRELI' ) {
                    porteEmpresaGeral = 'EIRELI';
                }

                se(porteEmpresaGeral == '3'|| porteEmpresaGeral == '9999') {
                    porteEmpresaGeral = 'NAO_CLASSIFICADA';
                }
            }
            se(arquivoXml.nome() == 'RGE_MOT_BAIXA_RFB') {
                motivoBaixaEmpresaContribGeral = Numeros.inteiro(arquivoXml.valor());
                motivoBaixaEmpresaContribGeral = buscaAnexo(motivoBaixaEmpresaContribGeral, '2000');
                imprimir 'motivoBaixaEmpresaContribGeral: ' + arquivoXml.valor() + '-' + motivoBaixaEmpresaContribGeral;
            }

        }
        se(arquivoXml.nome() == 'RUC_GENERAL' && protocoloGeral != '' && protocoloGeral != 0 && arquivoXml.ehTipoFimElemento()) {
            informacoesGerais << [protocoloGeral                : protocoloGeral,
                                  inscricaoEstadualGeral        : inscricaoEstadualGeral,
                                  tipoEmpresaGeral              : tipoEmpresaGeral,
                                  tipoPessoaGeral			    : tipoPessoaGeral,
                                  dataAutenticacaoGeral         : dataAutenticacaoGeral,
                                  dataInicioAtividadeGeral      : dataInicioAtividadeGeral,
                                  cpfCNPJGeral                  : cpfCNPJGeral,
                                  tipoInscricaoGeral            : tipoInscricaoGeral,
                                  razaoSocialGeral              : razaoSocialGeral,
                                  municipiosGeral               : municipiosGeral,
                                  porteEmpresaGeral             : porteEmpresaGeral,
                                  optanteSimplesGeral           : optanteSimplesGeral,
                                  origemAtualizacaoGeral        : origemAtualizacaoGeral,
                                  usuarioEnvioGeral             : usuarioEnvioGeral,
                                  motivoBaixaEmpresaContribGeral: motivoBaixaEmpresaContribGeral];
        }

    }

    return informacoesGerais;


}
Scripts.exportar(registrar: registrar);


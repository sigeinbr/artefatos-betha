registrar = { arquivoParam, Fonte_Tributos, buscaTabAnexo, codigoTabAnexo, buscaAnexo, encodingArquivo ->
    arquivoXml = Arquivo.ler(arquivoParam, 'xml', [ encoding: encodingArquivo ]);

    complementoProfissionais = [];
    protocoloViabilidadeProfissionais = 0;
    tipoPessoaProfissionais = '';
    nomeProfissionais = '';
    orgaaoEmissosDocumentoProfissionais = '';
    numeroEnderecoProfissionais = '';
    complementoEnderecoProfissionais = '';
    referenciaEnderecoProfissionais = '';
    tipoLorgradouroProfissionais = '';
    nomeLorgradouroProfissionais = '';
    bairroProfissionais = '';
    ufProfissionais = '';
    municipioProfissionais = '';
    paisProfissionais = '';
    tipoDocumentoProfissionais = '';
    cpfCNPJQSAProfissionais = '';

    percorrer(enquanto: { arquivoXml.contemProximo() }) {

        arquivoXml.proximo()

        se(!arquivoXml.ehTipoFimElemento() ) {
            se(arquivoXml.nome() == 'RPR_RGE_PRA_PROTOCOLO') {
                protocoloViabilidadeProfissionais = arquivoXml.valor();
                imprimir 'protocoloViabilidadeProfissionais: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RPR_TGE_TTIP_DOC') {
                tipoDocumentoProfissionais = arquivoXml.valor();
                tipoDocumentoProfissionais = buscaAnexo(tipoDocumentoProfissionais, '151');
                imprimir 'tipoDocumentoProfissionais: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RPR_TGE_VTIP_PERS') {
                tipoPessoaProfissionais = arquivoXml.valor();
               // tipoPessoaProfissionais = buscaAnexo(tipoPessoaProfissionais, '233');

               // se(tipoPessoaProfissionais == 'Pessoa Física' || tipoPessoaProfissionais == 'Pessoa Física No Exterior') {
                se(tipoPessoaProfissionais == '1' || tipoPessoaProfissionais == '3') {  
                    tipoPessoaProfissionais = 'FISICA';
                } senao {
                    tipoPessoaProfissionais = 'JURIDICA';
                }
                imprimir 'tipoPessoaProfissionais: ' + arquivoXml.valor() + '-' + tipoPessoaProfissionais;
            }
            se(arquivoXml.nome() == 'RPR_NOMB') {
                nomeProfissionais = arquivoXml.valor();
                imprimir 'nomeProfissionais: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RPR_EMIS_DOC_IDENT') {
                orgaaoEmissosDocumentoProfissionais = arquivoXml.valor();
                imprimir 'orgaaoEmissosDocumentoProfissionais: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RPR_NUME') {
                numeroEnderecoProfissionais = arquivoXml.valor();
                imprimir 'numeroEnderecoProfissionais: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RPR_IDENT_COMP') {
                complementoEnderecoProfissionais = arquivoXml.valor();
                imprimir 'complementoEnderecoProfissionais: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RPR_REFER') {
                referenciaEnderecoProfissionais = arquivoXml.valor();
                imprimir 'referenciaEnderecoProfissional: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RPR_TTL_TIP_LOGRADORO') {
                tipoLorgradouroProfissionais = arquivoXml.valor();
                imprimir 'tipoLorgradouroProfissionais: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RPR_DIRECCION') {
                nomeLorgradouroProfissionais = arquivoXml.valor();
                imprimir 'nomeLorgradouroProfissionais: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RPR_URBANIZACION') {
                bairroProfissionais = arquivoXml.valor();
                imprimir 'bairroProfissionais: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RPR_TMU_COD_MUN') {
                se(arquivoXml.valor() == "" || arquivoXml.valor() == nulo) {
                    imprimir "Municipio do profissional não encontrado, verifique o arquivo importado"
                    municipioProfissionais = '' ;
                    ufProfissionais = '';

                } senao {
                    municipioProfissionais = '98' + Caracteres.esquerda(arquivoXml.valor(), 4);
                    filtroMunicipios = "codigoSIAFI = $municipioProfissionais";
                    dadosMunicipios = Fonte_Tributos.municipios.busca(criterio: filtroMunicipios, primeiro: true);
                    municipioProfissionais = dadosMunicipios.nome;
                    ufProfissionais= dadosMunicipios?.estado?.uf;
                }
                imprimir 'municipioProfissionais: ' + arquivoXml.valor() + '-' + municipioProfissionais;
                imprimir 'ufProfissionais: ' + arquivoXml.valor() + '-' + ufProfissionais;
            }
            se(arquivoXml.nome() == 'RPR_CGC_CPF_SECD') {
                cpfCNPJQSAProfissionais = arquivoXml.valor();
                imprimir 'cpfCNPJQSAProfissionais: ' + arquivoXml.valor();
            }
            se(arquivoXml.nome() == 'RPR_TGE_VPAIS') {
                paisProfissionais = arquivoXml.valor();
                filtroPaises = "codigoBacen like '$paisProfissionais%' "
                dadosPaises = Fonte_Tributos.paises.busca(criterio: filtroPaises, primeiro: true);
                paisProfissionais = dadosPaises.nome;
                imprimir 'paisProfissionais: ' + arquivoXml.valor() + '-' + paisProfissionais;
            }

            se(arquivoXml.nome() == 'RPR_ZONA_POSTAL') {
                cepProfissionais = arquivoXml.valor();
                imprimir 'cepProfissionais: ' + arquivoXml.valor();
            }

            se(arquivoXml.nome() == 'RPR_NUM_DOC_IDENT') {
                docProfissionais = arquivoXml.valor();
                imprimir 'docProfissionais: ' + arquivoXml.valor();
            }


        }
        se(arquivoXml.nome() == 'RUC_PROF' && cpfCNPJQSAProfissionais != '' && cpfCNPJQSAProfissionais != 0 && arquivoXml.ehTipoFimElemento()) {
            complementoProfissionais << [protocoloViabilidadeProfissionais  : protocoloViabilidadeProfissionais,
                                         tipoPessoaProfissionais            : tipoPessoaProfissionais,
                                         nomeProfissionais                  : nomeProfissionais,
                                         orgaaoEmissosDocumentoProfissionais: orgaaoEmissosDocumentoProfissionais,
                                         numeroEnderecoProfissionais        : numeroEnderecoProfissionais,
                                         ufProfissionais                    : ufProfissionais,
                                         complementoEnderecoProfissionais   : complementoEnderecoProfissionais,
                                         municipioProfissionais             : municipioProfissionais,
                                         paisProfissionais                  : paisProfissionais,
                                         referenciaEnderecoProfissionais    : referenciaEnderecoProfissionais,
                                         tipoLorgradouroProfissionais       : tipoLorgradouroProfissionais,
                                         nomeLorgradouroProfissionais       : nomeLorgradouroProfissionais,
                                         bairroProfissionais                : bairroProfissionais,
                                         tipoDocumentoProfissionais         : tipoDocumentoProfissionais,
                                         cpfCNPJQSAProfissionais            : cpfCNPJQSAProfissionais,
                                         cepProfissionais                   : cepProfissionais,
                                         docProfissionais                   : docProfissionais];
        }
    }

  

  
    return complementoProfissionais;

}
Scripts.exportar(registrar: registrar);

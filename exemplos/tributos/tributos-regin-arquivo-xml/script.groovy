arquivoParam = parametros.arquivo.valor;
Fonte_Tributos = Dados.tributos.v2;

leitorDeteccao = Arquivo.ler(arquivoParam, 'txt', [encoding: 'ISO-8859-1']);
primeiraLinha = leitorDeteccao.lerLinha();
encodingArquivo = (primeiraLinha != null && primeiraLinha.contains('UTF-8')) ? 'UTF-8' : 'ISO-8859-1';

qualificacoesSocios = ['5', '10', '20', '22', '23', '24', '25', '26', '27', '28', '29', '31', '37', '38', '44', '45', '46', '47', '48', '49', '52', '53', '55', '56', '57', '58'];
formatarData = { dataString ->
    dataString && !dataString.vazio() ? (dataString.subTexto(0, 4) + '-' + dataString.subTexto(4, 2) + '-' + dataString.subTexto(6, 2)) : nulo
}


buscarTabela = {
    buscaTabAnexo = Fonte_Tributos.tabelasAuxiliares.busca(criterio: "descricao = 'Tabela de anexos - Regin'", primeiro: true);
    se(!buscaTabAnexo || !buscaTabAnexo?.campos) {
        criaTabela = importar 'anexos_regin_v4';
        buscaTabAnexo = criaTabela.registrar(Fonte_Tributos);
    }
    codigoTabAnexo = buscaTabAnexo.codigoTabelaAuxiliar;
    buscaAnexo = { codigoItemTabelaAnexo, codigoAnexo ->
        itemTabela = Fonte_Tributos.tabelaAuxiliar.registros.busca(
                parametros: [codigoTabelaAuxiliar: codigoTabAnexo],
                criterio: "campo1 = '$codigoItemTabelaAnexo' and campo3 = '$codigoAnexo' ",
                primeiro: true
        );
        return itemTabela.campo2;
    };


    arquivoRucGeneral = importar 'ruc_general_v4';
    retornoInformacoesGerais = arquivoRucGeneral.registrar(arquivoParam, Fonte_Tributos, buscaTabAnexo, codigoTabAnexo, buscaAnexo, encodingArquivo);

    arquivoRucActvEcon = importar 'ruc_actv_econ_v4';
    retornoAtividadesContribuinte = arquivoRucActvEcon.registrar(arquivoParam, Fonte_Tributos, buscaTabAnexo, codigoTabAnexo, buscaAnexo, encodingArquivo);

    arquivoRucComp = importar 'ruc_comp_v4';
    informacaoComplementarContribuinte = arquivoRucComp.registrar(arquivoParam, Fonte_Tributos, buscaTabAnexo, codigoTabAnexo, buscaAnexo, encodingArquivo);

    arquivoRucEstab = importar 'ruc_estab_v4';
    informacaoLocalizacaoEstabelecimento = arquivoRucEstab.registrar(arquivoParam, Fonte_Tributos, buscaTabAnexo, codigoTabAnexo, buscaAnexo, encodingArquivo);

    arquivoRucRelatProf = importar 'ruc_relat_prof_v4';
    profissionais = arquivoRucRelatProf.registrar(arquivoParam, Fonte_Tributos, buscaTabAnexo, codigoTabAnexo, buscaAnexo, encodingArquivo);

    arquivoRucProf = importar 'ruc_prof_v4';
    complementoProfissionais = arquivoRucProf.registrar(arquivoParam, Fonte_Tributos, buscaTabAnexo, codigoTabAnexo, buscaAnexo, encodingArquivo);

    return buscaTabAnexo;
}


buscarTabela();

percorrer(retornoInformacoesGerais) { gerais ->
    codigoViabilidade = gerais.protocoloGeral;
    porteEmpresa = gerais.porteEmpresaGeral;
    inscricaoEstadual = gerais.inscricaoEstadualGeral.trim();
    nomeSocial = gerais.razaoSocialGeral;
    tipoPessoa = gerais.tipoPessoaGeral;
    nomeMunicipioPessoa = gerais.municipiosGeral;
    ufMunicipioPessoa = gerais.siglaUFGeral;
    cpfCnpjPessoa = gerais.cpfCNPJGeral;
    dataInicioAtividade = gerais.dataInicioAtividadeGeral;
    motivoBaixa = gerais.motivoBaixaEmpresaContribGeral;
};

atividades = [];

percorrer(retornoAtividadesContribuinte) { atividadesEconomicas ->
    atividades <<
            [
                    cnae     : [
                            codigo   : atividadesEconomicas.codigoCnae,
                            descricao: atividadesEconomicas.descricaoCnaes
                    ],
                    principal: atividadesEconomicas.qualificacaoAtividade
            ]

};

percorrer(informacaoComplementarContribuinte) { informacaoComplementar ->
    codigoNaturezaJuridica = informacaoComplementar.codNaturezaJurica;
    naturezaJuridica = informacaoComplementar.descNaturezaJuridica;
};

percorrer(informacaoLocalizacaoEstabelecimento) { estabelecimento ->
    nomeMunicipioEconomico = estabelecimento.codigoMunicipioEstabelecimento;
    ufMunicipioEconomico = estabelecimento.ufEstabelecimento;
    numeroenderecoEonomico = estabelecimento.numeroEnderecoEstabelecimento;
    cepEconomico = estabelecimento.cepEstabelecimento;
    complementoEconomico = estabelecimento.complementoEstabelecimento;
    tipoLogradouroEconomico = estabelecimento.tipoLogradouroEstabelecimento;
    nomeLogradouroEconomico = estabelecimento.nomeLogradouroEstabelecimento;
    bairroEconomico = estabelecimento.bairroEstabelecimento;
    nomeFantasiaEstabelecimento = estabelecimento.nomeFantasiaEstabelecimento;


};



socios = [];
contador = [];

percorrer(profissionais) { profissional ->

    complementar = complementoProfissionais.find { it.cpfCNPJQSAProfissionais == profissional.cpfCNPJProfissional };

    endereco = [:];

    se(complementar != null) {
        se(qualificacoesSocios.contains(profissional.qualificacaoProfissional)) {
          
           se (complementar.numeroEnderecoProfissionais != null) {
            endereco["numero"] = complementar.numeroEnderecoProfissionais;
           }
           se (complementar.cepProfissionais != null) {
            endereco["cep"] = complementar.cepProfissionais;
           }
           se (complementar.complementoEnderecoProfissionais != null) {
            endereco["complemento"] = complementar.complementoEnderecoProfissionais;
           }
           se (complementar.tipoLorgradouroProfissionais  != null|| complementar.nomeLorgradouroProfissionais != null) {
            endereco["logradouro"] = [tipoLogradouro: complementar.tipoLorgradouroProfissionais,
                                   nome: complementar.nomeLorgradouroProfissionais
                                  ]
           }
           se (complementar.bairroProfissionais != null) {
            endereco["bairro"] = [nome: complementar.bairroProfissionais]
           }
           se (complementar.municipioProfissionais  != null|| complementar.ufProfissionais != null) {
            endereco["municipio"] = [nome: complementar.municipioProfissionais,
                                   uf  : complementar.ufProfissionais]
           }
           
           socios <<
                    [
                            pessoa        : [
                                    tipoPessoa: complementar.tipoPessoaProfissionais,
                                    nome      : complementar.nomeProfissionais,
                                    cpfCnpj   : complementar.cpfCNPJQSAProfissionais,
                                    nroRg     : complementar.docProfissionais,
                                    endereco  : endereco
                            ],
                            percSociedade : (profissional.percentualParticipacaoProfissional),
                            dtInclusao    : formatarData(profissional.datainicioParticipalProfissional),
                            dtDesligamento: formatarData(profissional.datafimParticipalProfissional)

                    ]

        }


        se(profissional.tipoRelacaoProfissional == 'Contabilista') {
            contador <<
                    [
                            pessoa: [
                                    tipoPessoa: complementar.tipoPessoaProfissionais,
                                    nome      : complementar.nomeProfissionais,
                                    cpfCnpj   : complementar.cpfCNPJQSAProfissionais,
                                    nroRg     : complementar.docProfissionais,
                                    endereco  : endereco
                            ],
                            nroCrc: profissional.crcProfissional
                    ]

        }

    };

};

imprimir 'socios ------------> ' + socios;
imprimir 'contador ------------> ' + contador;


post = [
        codigoViabilidade: codigoViabilidade,
        economico        : [
                regimeCobrancaIss: "HOMOLOGADO",
                porteEmpresa     : porteEmpresa,
                inscricaoEstadual: (inscricaoEstadual) ? inscricaoEstadual : nulo,
                nomeSocial       : nomeSocial,
                numero           : (numeroenderecoEonomico) ? numeroenderecoEonomico : nulo,
                cep              : cepEconomico,
                complemento      : (complementoEconomico) ? complementoEconomico : nulo,
                nomeSocial       : nomeFantasiaEstabelecimento,
                pessoa           : [
                        tipoPessoa: tipoPessoa,
                        nome      : nomeSocial,
                        cpfCnpj   : cpfCnpjPessoa,
                        endereco  : [
                                numero     : (numeroenderecoEonomico) ? numeroenderecoEonomico : nulo,
                                cep        : cepEconomico,
                                complemento: (complementoEconomico) ? complementoEconomico : nulo, ,
                                logradouro : [
                                        tipoLogradouro: tipoLogradouroEconomico,
                                        nome          : nomeLogradouroEconomico
                                ],
                                bairro     : [
                                        nome: bairroEconomico
                                ],
                                municipio  : [
                                        nome: nomeMunicipioEconomico,
                                        uf  : ufMunicipioEconomico
                                ]
                        ]
                ],
                naturezaJuridica : [
                        codigo   : codigoNaturezaJuridica,
                        descricao: naturezaJuridica
                ],
                logradouro       : [
                        tipoLogradouro: tipoLogradouroEconomico,
                        nome          : nomeLogradouroEconomico
                ],
                bairro           : [
                        nome: bairroEconomico
                ],
                municipio        : [
                        nome: nomeMunicipioEconomico,
                        uf  : ufMunicipioEconomico
                ],

                situacao         : [
                        situacao   : 'ATIVADO',
                        data       : formatarData(dataInicioAtividade),
                        nroProcesso: nulo,
                        observacoes: (motivoBaixa) ? motivoBaixa : nulo
                ],



                atividades       : atividades,
                socios           : (socios && socios[0]) ? socios : [],
                contador         : (contador && contador[0]) ? contador[0] : nulo

        ],

];

imprimir '  ';
imprimir 'Enviado:';
imprimir post;

imprimir '  ';
imprimir 'Recebido:';
imprimir Dados.empresas.v1.gerenciador.cria(conteudo: post);

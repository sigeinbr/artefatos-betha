enumerador = importar "enumerador";

fonteBase = Dados.tributos.v2;
fonte = fonteBase.emissaoGuias;
fonteEndereco = fonteBase.enderecoCorrespondencia;
fonteImoveis = fonteBase.imoveis;

fields = [
        idTransferenciaImoveis    : Esquema.inteiro,
		idProjetos                : Esquema.inteiro,
        nossoNumero               : Esquema.caracter,
        representacaoNumerica     : Esquema.caracter,
        codigoBarras              : Esquema.caracter,
        nroBaixa                  : Esquema.inteiro,
        agencia                   : Esquema.caracter,
        aceite                    : Esquema.caracter,
        carteira                  : Esquema.caracter,
        moeda                     : Esquema.caracter,
        configParcela_descricao   : Esquema.caracter,
        idReceitaDiversa          : Esquema.inteiro,
        nroParcela                : Esquema.inteiro,
        classificacaoGuia         : Esquema.caracter, //DIVIDA ATIVA, DEBITO OU PARCELAMENTO
        idImovel                  : Esquema.inteiro,
        parcelaUnica              : Esquema.caracter,
        idContribuinte            : Esquema.inteiro,
        nomeContribuinte          : Esquema.caracter,
        ano                       : Esquema.inteiro,
        valorDocumento            : Esquema.numero,
        cpfCnpj                   : Esquema.caracter,
        receitas                  : Esquema.lista(
                Esquema.objeto([
                        descricao  : Esquema.caracter,
                        abreviatura: Esquema.caracter,
                        valor      : Esquema.numero
                ])
        ),
        valorTributo              : Esquema.numero,
        valorMulta                : Esquema.numero,
        valorJuro                 : Esquema.numero,
        valorCorrecao             : Esquema.numero,
        valorTaxas                : Esquema.numero,
        valorDevido               : Esquema.numero,
        valorDesconto             : Esquema.numero,
        valorBeneficios           : Esquema.numero,
        idContribuicoes           : Esquema.inteiro,
        idEconomico               : Esquema.inteiro,
        dataVencimento            : Esquema.data,
        totalAcrescimos           : Esquema.numero,
        endereco                  : Esquema.caracter,
        quantidadeParcelas        : Esquema.inteiro,
        tipoCadastro              : Esquema.caracter,
        descricaoServico          : Esquema.caracter,
        observacao                : Esquema.caracter,
        descricaoCreditoTributario: Esquema.caracter,
        dataVencimentoOriginal    : Esquema.data,
        nroParcelamento           : Esquema.inteiro,
        referente                 : Esquema.caracter,
        inscricaoImobiliaria      : Esquema.caracter,
        quadra                    : Esquema.caracter,
        lote                      : Esquema.caracter,
        loteamento                : Esquema.caracter,
        formasPagamento           : Esquema.lista(
                Esquema.objeto([
                        parcelaUnica  : Esquema.caracter,
                        descricao     : Esquema.caracter,
                        nroParcela    : Esquema.inteiro,
                        qtdParcelas   : Esquema.inteiro,
                        dataVencimento: Esquema.data
                ])
        )
];


listaAuxiliar = [lista: Esquema.lista(Esquema.objeto(fields))];

esquema = fields + listaAuxiliar;

relatorio = Dados.dinamico.v2.novo(esquema);

emitir = fonte.busca(parametros: [protocoloEmissao: parametros.protocolo.valor]);

guias = emitir.collect { item -> item };

lista = [];
linha = [];

percorrer(guias) { guia ->

    idEconomico = null;
	idProjeto = null; 
    idTransferenciaImoveis = null;
    idReceitaDiversa = null;
    nroParcela = null;
    idImovel = null;
    parcelaUnica = 'NAO';
    idContribuinte = null;
    nomeContribuinte = null;
    ano = null;
    idContribuicoes = null;
    tipoCadastro = null;
    receitas = [];
    valorTaxas = 0;
    valorDesconto = 0;
    valorBeneficio = 0;
    quantidadeParcelas = 0;
    descricaoServico = null;
    observacao = null;
    descricaoCredito = null;
    nroParcelamento = null;
    codigoContribuinte = null;
    valorMulta = 0;
    valorJuro = 0;
    valorCorrecao = 0;
    valorTributo = 0;
    inscricaoImobiliaria = "";
    quadra = "";
    lote = "";
    loteamento = "";
    cpfCnpj = "";

    criterioEndereco = "";
    referente = null;

    se(enumerador.converter(guia.classificacao).valor == "DEBITO") {
        idTransferenciaImoveis = guia.debito.idTransferenciaImoveis;
		idProjeto = guia.debito.idObra;
        idReceitaDiversa = guia.debito.idReceitaDiversa;
        nroParcela = guia.debito.nroParcela;
        idImovel = guia.debito.idImovel;
        parcelaUnica = enumerador.converter(guia.debito.unica).valor;
        idContribuinte = guia.debito.contribuinte.id;
        codigoContribuinte = guia.debito.contribuinte.codigo;
        nomeContribuinte = guia.debito.contribuinte.nome;
        idContribuicoes = guia.debito.idContribuicao;
        idEconomico = guia.debito.idEconomico;
        ano = guia.debito.ano;
        tipoCadastro = enumerador.converter(guia.debito.tipoCadastro).valor;
        descricaoServico = guia.debito.descricaoTipoServico;
        observacao = guia.debito.comentarioReceitaDiversa;
        descricaoCredito = guia.debito.descricaoCredito;
        dataVencimentoOriginal = guia.debito.dtVencimento;
        quantidadeParcelas = guia.debito.qtdParcelas;
        referente = guia.debito.referente.descricao;
        cpfCnpj = guia.debito.contribuinte.cpfCnpj;
        inscricaoImobiliaria = inscricaoImobiliaria;
        lote = lote;
        quadra = quadra;
        loteamento = loteamento;
    } senao {
        se(enumerador.converter(guia.classificacao).valor == "DIVIDA_ATIVA") {
            idTransferenciaImoveis = guia.divida.idTransferenciaImoveis
			idProjeto = guia.divida.idObra;
            idReceitaDiversa = guia.divida.idReceitaDiversa;
            idContribuicoes = guia.divida.idContribuicaoMelhoria;
            nroParcela = guia.divida.parcela;
            idImovel = guia.divida.idImovel;
            idEconomico = guia.divida.idEconomico;
            codigoContribuinte = guia.divida.contribuinte.codigo;
            idContribuinte = guia.divida.contribuinte.id;
            nomeContribuinte = guia.divida.contribuinte.nome;
            ano = guia.divida.ano;
            tipoCadastro = enumerador.converter(guia.divida.referente.tipo).valor;
            descricaoServico = guia.divida.descricaoTipoServico;
            observacao = guia.divida.comentarioReceitaDiversa;
            descricaoCredito = guia.divida.creditoTributario.descricao;
            dataVencimentoOriginal = guia.divida.dataVencimento;
            referente = guia.divida.referente.descricao;
        } senao {
            nroParcela = guia.parcela.nroParcela;
            idContribuinte = guia.parcela.parcelamento.contribuinte.id;
            codigoContribuinte = guia.parcela.parcelamento.contribuinte.codigo;
            nomeContribuinte = guia.parcela.parcelamento.contribuinte.nome;
            ano = guia.parcela.parcelamento.anoParcelamento;
            tipoCadastro = "PARCELAMENTO";
            dataVencimentoOriginal = guia.parcela.dtVencimento;
            nroParcelamento = guia.parcela.parcelamento.nroParcelamento;
            quantidadeParcelas = guia.parcela.parcelamento.qtdParcela;
            descricaoCredito = "Parcelamento";
            descricaoServico = "";
        }
    }

    criterioEndereco = "classificacao = 'CONTRIBUINTE' and id = $idContribuinte";

    se(tipoCadastro == 'IMOVEIS') {

        fonteImoveis = fonteBase.imoveis.busca(criterio: "id = $idImovel");

        inscricaoImobiliaria = "";
        percorrer(fonteImoveis) {
            inscricaoImobiliaria = item.inscricaoImobiliariaFormatada;
            quadra = item.quadra;
            lote = item.lote;
            loteamento = item.loteamento.nome
        }

        criterioEndereco = "classificacao = 'IMOVEIS' and id = $idImovel";

    } senao {
        se(tipoCadastro == 'ECONOMICOS') {
            criterioEndereco = "classificacao = 'ECONOMICOS' and id = $idEconomico";
        }
    }

    enderecoCarne = fonteEndereco.busca(criterio: criterioEndereco, primeiro: true);
    enderecoDescritivo = '';

    se(enderecoCarne?.logradouro != null) {
        enderecoDescritivo = enderecoCarne.logradouro?.tipoLogradouroDescricao + ' ' + enderecoCarne.logradouro?.nome + ', Nº ' + enderecoCarne.numero + ' - ' + enderecoCarne.bairro?.nome + '  - ' + enderecoCarne.logradouro?.municipio?.nome + "(" + enderecoCarne.logradouro?.municipio?.estado?.uf + ")" + "(" + enderecoCarne.cep + ")";
    }

    percorrer(guia.receitas) {
        r -> receitas << [descricao: r.receita.descricao, abreviatura: r.receita.abreviatura, valor: r.valorTotal];
    }

    guiasDoLancamento = guias.findAll { item ->
        item.debito != null &&
                item.debito.contribuinte.id == guia.debito.contribuinte.id &&
                item.debito.referente.descricao == guia.debito.referente.descricao &&
                item.debito.idCredito == guia.debito.idCredito &&
                item.debito.ano == guia.debito.ano
    }

    formasPagamento = guiasDoLancamento.collect { item ->
        count = guiasDoLancamento.findAll {
            it.debito?.idConfigParcelamento == item.debito?.idConfigParcelamento
        }.size();
        return [
                parcelaUnica  : enumerador.converter(item.debito?.unica).valor,
                descricao     : item.debito?.descricaoParcelamento,
                nroParcela    : item.debito?.nroParcela,
                qtdParcelas   : count,
                dataVencimento: item.debito?.dtVencimento
        ]
    }

    dtVencimento = Datas.dataHora(guia.dataVcto?.ano, guia.dataVcto?.mes, guia.dataVcto?.dia, 12, 00); //resolve datas no horário de verão

    linha = [
            idTransferenciaImoveis    : idTransferenciaImoveis,
			idProjeto                 : idProjeto,
            nossoNumero               : guia.nossoNumero,
            representacaoNumerica     : guia.represNumerica,
            codigoBarras              : guia.codigoBarras,
            nroBaixa                  : guia.numeroBaixa,
            configParcela_descricao   : guia.debito?.descricaoParcelamento,
            idReceitaDiversa          : idReceitaDiversa,
            nroParcela                : nroParcela,
            classificacaoGuia         : enumerador.converter(guia.classificacao).valor,
            idImovel                  : idImovel,
            parcelaUnica              : parcelaUnica,
            idContribuinte            : codigoContribuinte,
            nomeContribuinte          : nomeContribuinte,
            ano                       : ano,
            valorDocumento            : guia.valorTotal,
            receitas                  : receitas,
            valorTaxas                : valorTaxas,
            valorDevido               : guia.valorDevido,
            valorJuro                 : guia.valorJuro,
            valorMulta                : guia.valorMulta,
            valorCorrecao             : guia.valorCorrecao,
            valorTributo              : guia.valorDevido,
            valorDesconto             : guia.valorDesconto,
            valorBeneficios           : valorBeneficio,
            idContribuicoes           : idContribuicoes,
            idEconomico               : idEconomico,
            dataVencimento            : dtVencimento,
            totalAcrescimos           : guia.valorCorrecao + guia.valorJuro + guia.valorMulta,
            endereco                  : enderecoDescritivo,
            quantidadeParcelas        : quantidadeParcelas,
            tipoCadastro              : tipoCadastro,
            descricaoServico          : descricaoServico,
            observacao                : observacao,
            descricaoCreditoTributario: descricaoCredito,
            dataVencimentoOriginal    : dataVencimentoOriginal,
            nroParcelamento           : nroParcelamento,
            agencia                   : guia.convenio.agenciaBancaria.nroAgencia + '-' + guia.convenio.agenciaBancaria.digAgencia,
            aceite                    : 'SIM',
            carteira                  : guia.convenio.carteira,
            moeda                     : 'R$',
            referente                 : referente,
            inscricaoImobiliaria      : inscricaoImobiliaria,
            quadra                    : quadra,
            lote                      : lote,
            loteamento                : loteamento,
            cpfCnpj                   : cpfCnpj,
            formasPagamento           : formasPagamento
    ];

    lista << linha;

}


grouped = lista.groupBy { it ->
    [idContribuinte        : it.idContribuinte,
     idCredito             : it.idCredito,
     ano                   : it.ano,
     idImovel              : it.idImovel,
     idEconomico           : it.idEconomico,
     idTransferenciaImoveis: it.idTransferenciaImoveis,
     idContribuicoes       : it.idContribuicoes,
     idReceitaDiversa      : it.idReceitaDiversa,
	 idProjeto             : it.idProjeto,
     formasPagamento       : it.formasPagamento]
}
.each { group, itens ->
    imprimir group;
    imprimir '----------------------------';
    imprimir itens;

    relatorio.inserirLinha([
            formasPagamento: group.formasPagamento,
            lista          : itens
    ])
}


retornar relatorio;
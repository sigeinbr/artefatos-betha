/* ------ Nome a ser dado a este script  =  Integração Arrecadação Contabil Desktop (Receitas e Deduções)  */

imprimir 'Executando Integração Arrecadação Contabil Desktop ...';

idIntegracaoContabil = parametros.integracaoContabilId.valor; // Retorna o código da integração

FONTE_TRIBUTOS = Dados.tributos.v2;

enumerador = importar "enumerador";
desktopUtils = importar "integracaocontabil.desktop.utils";
cloudUtils = importar "integracaocontabil.utils";

/* Informações do cabeçalho da integração */
integracaoContabil = FONTE_TRIBUTOS.integracoesContabeis.busca(criterio: "id = $idIntegracaoContabil", primeiro: true);

descConvenio = integracaoContabil.convenio.descricao ;

buscaTabConfig = FONTE_TRIBUTOS.tabelasAuxiliares.busca(criterio: "descricao = 'Configuração contábil desktop'", primeiro: true);
se(!buscaTabConfig?.campos) {
    suspender " O cadastro da configuração da integração contábil não está criado, favor criar-lo a partir da funcionalidade 'Cadastros Gerais' ou executar novamente o script '[Tributos] Rubricas (Integração Desktop)' responsável pela sua criação  !" ;
} ;

/* Informações da configuração da integração contábil */
dadosConfiguracao = FONTE_TRIBUTOS.configuracoes.integracoescontabeis.busca(primeiro: true);

se (dadosConfiguracao == nulo) {
    suspender('Não foi possível obter as Informações da configuração de integração contábil: Central de configurações >> Integrações contábeis');
}

/* Dados da entidade */

fonteEntidades = Dados.suite.licenciamento.v1.entidades;
dadosEntidades = fonteEntidades.busca(campos: "municipio(codigoIBGE, id), id, nome")

percorrer (dadosEntidades) { itemEntidades ->
municipioIBGEEntidade =  itemEntidades.municipio.codigoIBGE
nomeEntidade = itemEntidades.nome;
cnpjEntidade =itemEntidades.cnpj ;  
}

enviarContribuintes = enumerador.converter(dadosConfiguracao.enviarContribuintes).valor;
tipoIntegracao = enumerador.converter(integracaoContabil.tipoIntegracao).valor;
dataMovimentacao = Datas.formatar(integracaoContabil.dataMovimentacao, 'ddMMyyyy');
exercicio = Datas.ano(integracaoContabil.dataMovimentacao);

imprimir 'enviarContribuintes--------------> ' + enviarContribuintes;
nomeArquivo = 'arrecadacao.txt';
arquivo = Arquivo.novo(nomeArquivo, 'txt', [ encoding: 'iso-8859-1' ]);

idFormatado12 = desktopUtils.completarComZero(idIntegracaoContabil, 12);
idIntegracao19 = desktopUtils.completarComZero(idIntegracaoContabil, 19);
descricaoBase =  'Arrecadacao ' + Datas.formatar(Datas.hoje(), 'dd/MM/yyyy') + ' ' + idFormatado12;
descricaoFormatada = descricaoBase + Caracteres.repetir(' ', 50-(descricaoBase.tamanho()));


/* Busca dados da tabela auxiliar para creditos */
tabelaAuxiliarCreditos = FONTE_TRIBUTOS.tabelasAuxiliares.busca(criterio: "descricao = 'Conta Contabil'", primeiro: true);
codigoTabelaCreditos = tabelaAuxiliarCreditos.codigoTabelaAuxiliar;

/* Busca dados da tabela auxiliar para receitas */
tabelaAuxiliarReceitas = FONTE_TRIBUTOS.tabelasAuxiliares.busca(criterio: "descricao = 'Rubricas'", primeiro: true);
codigoTabelaReceitas = tabelaAuxiliarReceitas.codigoTabelaAuxiliar;

cpfCnpjContrib = '' ;
segmentoG = [] ;
controlaCpfCnpj = 0 ;

dadosDetalhamento = FONTE_TRIBUTOS.integracoesContabeisDetalhamentos.busca(criterio: "integracoesContabeis.id = $idIntegracaoContabil");

percorrer(dadosDetalhamento) { detalhamento ->
//  imprimir 'detalhamento-------------->'+ detalhamento ;
    nomeContrib = detalhamento.pagamento.contribuinte.nome + Caracteres.repetir(' ', 50-(detalhamento.pagamento.contribuinte.nome .tamanho())) ;
    nomeContrib = nomeContrib.subTexto(0,50);
    cpfCnpjContrib = Caracteres.repetir(' ', 14 -(detalhamento.pagamento.contribuinte.cpfCnpj.tamanho()))+ detalhamento.pagamento.contribuinte.cpfCnpj ;
    se (cpfCnpjContrib == '' ) {
        cpfCnpjContrib =  Caracteres.repetir(' ', 14 -(detalhamento.pagamento.contribuinte.codigo.tamanho()))+ detalhamento.pagamento.contribuinte.codigo ;
    }
    tipoContrib = enumerador.converter(detalhamento.pagamento.contribuinte.tipoPessoa).valor ;
    se (tipoContrib == 'JURIDICA') {
        tipoContrib = 'J' ;
    } senao {
        tipoContrib = 'F' ;
    }

    municipioContribIBGE = detalhamento.pagamento.contribuinte.endereco.municipio.codigoIBGE;
    
  se (municipioContribIBGE == 0 || municipioContribIBGE == '' || municipioContribIBGE == null ) {
   municipioContribIBGE =  municipioIBGEEntidade ;
  }
  
    se (controlaCpfCnpj != cpfCnpjContrib ) {
        segmentoG << "G${tipoContrib}${cpfCnpjContrib}${nomeContrib}${municipioContribIBGE}";
    }

    controlaCpfCnpj = cpfCnpjContrib  ;

    hashOrigem = detalhamento.identificacaoIntegracaoOrigem;
    hashOriginal =  hashOrigem ;

    se (hashOrigem && !hashOrigem.vazio()) {
        imprimir 'hashOrigem: ' + hashOrigem;
    }
}

entidades = [];

dadosReceitas = FONTE_TRIBUTOS.integracoesContabeisReceitas
        .busca(criterio: "integracoesContabeis.id = $idIntegracaoContabil")
        .collect { it };

percorrer(dadosReceitas) { receita ->
    tipoReceitaPagamento =  enumerador.converter(receita.tipoReceitaPagamento).valor;
    se (tipoReceitaPagamento == 'JURO_FINANCIAMENTO') {
        recDescricao = 'Juros de Financiamento';
    }

    se (tipoReceitaPagamento == 'CORRECAO_PREFIXADA') {
        recDescricao = 'Correção Prefixada';
    }

    se (tipoReceitaPagamento == 'TAXA_PARCELAMENTO') {
        recDescricao = 'Taxa de parcelamento';
    }

    se (tipoReceitaPagamento == 'TAXA_EMISSAO_GUIA') {
        recDescricao = 'Taxa de emissão de guia';
    }

    se (tipoReceitaPagamento != "TAXA_EMISSAO_GUIA" && tipoReceitaPagamento != "TAXA_PARCELAMENTO" && tipoReceitaPagamento != "CORRECAO_PREFIXADA" && tipoReceitaPagamento != "JURO_FINANCIAMENTO") {
        recDescricao = receita.receitas.descricao;
    }

    criterios = ["campo2 is not null", "campo8 = '$recDescricao'", "campo1 = '$exercicio'"];

    buscaValorTabRec = FONTE_TRIBUTOS.tabelaAuxiliar.registros.busca(
            parametros: [ codigoTabelaAuxiliar: codigoTabelaReceitas ],
            criterio: criterios.join(' and '),
            primeiro: true
    );

    se (!buscaValorTabRec) {
        suspender "A receita  '"+recDescricao+"' não possui dados ou está com falta de algum dado na tabela auxiliar 'Rubricas' utizando critérios de exercicio '"+exercicio+"' e campo da rubrica com valores " ;
    } ;

    codigoEntidade = buscaValorTabRec.campo10; // buscar tabela auxiliar

    entidade = entidades.find { r -> r.codigo == codigoEntidade };

    se (entidade?.codigo) {
        entidade.receitas << receita
    } senao {
        entidade = [
                codigo: codigoEntidade,
                receitas: [ receita ]
        ];
        entidades << entidade;
    }
} // Fecha receita

valorLote = 0;
receitas = [];
percorrer(entidades) { entidade ->

    dadosPorEntidade = desktopUtils.montarDadosArrecadacaoEstorno(
            descConvenio,
            enviarContribuintes,
            idIntegracaoContabil,
            entidade,
            exercicio,
            dataMovimentacao,
            codigoTabelaCreditos,
            codigoTabelaReceitas,
            tipoIntegracao == 'ARRECADACOES_ESTORNADAS',
            hashOriginal

    );

    idEntidade = desktopUtils.completarComZero(entidade.codigo, 3);

    /* Cria nome do arquivo */
    nomeArquivo = "arrecadacao${idEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.txt";
    arquivo = Arquivo.novo(nomeArquivo, 'txt', [ encoding: 'iso-8859-1' ]);

    /* Segmento A */
    hash = Execucao.atual.protocolo.substituir('-', '').sobrepor(29, 3, idEntidade);
    arquivo.escrever("A${exercicio}${idEntidade}${idIntegracao19}${hash}");
    arquivo.novaLinha();

    /* Segmento B */
    arquivo.escrever("B000000ID:${idFormatado12}${descricaoFormatada}${dataMovimentacao}");
    arquivo.novaLinha();

    /* Segmento C */
    arquivo.escrever(dadosPorEntidade.segmentoC);
    arquivo.novaLinha();

    se (enviarContribuintes == 'SIM') {
        /*Segmento G*/
        percorrer(segmentoG) { segG ->
            arquivo.escrever(segG);
            arquivo.novaLinha();
        }
    }

    /* Segmento D */
    percorrer(dadosPorEntidade.segmentoD) { segmentoD ->
        arquivo.escrever(segmentoD);
        arquivo.novaLinha();
    }
    valorLote += dadosPorEntidade.valorLote;
    receitas << dadosPorEntidade.receitas;

    Resultado.arquivo(arquivo);
    Resultado.nome("arrecadacao${idEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");
}
tributacaoArrecadacao = [
        idIntegracao: Execucao.atual.protocolo.substituir('-', ''),
        entidade: [
                nome: nomeEntidade,
                cnpj: cnpjEntidade,
        ],
        data: integracaoContabil.dataMovimentacao,
        exercicio: exercicio,
        formaRecebimento: 'CREDITO_BANCARIO',
        contaBancaria: [
                banco: '00000',
                agencia: '00000',
                digitoAgencia: '0',
                numeroConta: '00000',
                digitoConta: '0',
        ],
        valorLote: valorLote,
        receitas: receitas
];

// imprimir tributacaoArrecadacao;

cloudUtils.salvarDadosIntegrados(idIntegracaoContabil, tributacaoArrecadacao);

/**/

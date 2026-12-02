enviar = { id, motivo ->

    FONTE_INTEG_CRIAR_DADOS = Dados.arrecadacao.v1.integrarDados;
    FONTE_INTEG_CONTAB = Dados.tributos.v2.integracoesContabeis;
    FONTE_INTEG_CONTAB_RECEITAS = Dados.tributos.v2.integracoesContabeisReceitas;

    identificacaoIntegracaoOrigem = '';

    integracao = FONTE_INTEG_CONTAB.busca(criterio: 'id = ' + id, primeiro: true);

    dataIntegracao = Datas.formatar(integracao.dataMovimentacao, 'yyyy-MM-dd');

    if (integracao?.identificacaoIntegracaoOrigem != nulo) {
        identificacaoIntegracaoOrigem = integracao?.identificacaoIntegracaoOrigem
    }

    receitasIntegrar = FONTE_INTEG_CONTAB_RECEITAS.busca(criterio: 'integracoesContabeis.id = ' + id);

    percorrer (receitasIntegrar) { item ->
        dadosIntegracao = [
                idIntegracaoOrigem : identificacaoIntegracaoOrigem,
                data               : dataIntegracao,
                valor              : item.valorTributo,
                motivo             : motivo
        ];

        imprimir dadosIntegracao;

        FONTE_INTEG_CRIAR_DADOS.cria(parametros: [idIntegracao: id], conteudo: dadosIntegracao);
    }
}

Scripts.exportar(enviar: enviar);
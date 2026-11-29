fonteEntidadesDetalhamento = Dados.contabilidade.v1.entidadesDetalhamento;

dadosEntidadesDetalhamento = fonteEntidadesDetalhamento.busca(campos: "entidade(id, nome, cnpj, uf, descricaoNatureza)")

percorrer (dadosEntidadesDetalhamento) { itemEntidadesDetalhamento ->
imprimir itemEntidadesDetalhamento
}
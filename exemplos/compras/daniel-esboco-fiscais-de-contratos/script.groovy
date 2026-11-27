fonteResponsaveis = Dados.contratos.v1.contratacoes.responsaveis;

filtroResponsaveis = "entidade.id = 195"

dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, entidade(id, nome, cnpj), responsavel(id, matricula, ativo, dtInativacao, funcao, complementoFuncao, naturezaCargo, funcionarioMunicipio, pessoa(cpfCnpj, nome))")

percorrer (dadosResponsaveis) { itemResponsaveis ->
imprimir itemResponsaveis
}
arquivo = Arquivo.novo('ProcessosAdmCloud.csv', 'csv')
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;

dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(campos: "entidade(nome, cnpj, id), id, numeroProcesso, dataProcesso, numeroProtocolo, anoProtocolo, situacao, parametroExercicio(exercicio), formaJulgamento(descricao), formaContratacao(modalidade(descricao, modalidadeLegal), numeroSequencial, anoSequencial)")

percorrer (dadosProcessosAdministrativos) { itemProcessosAdministrativos ->
imprimir itemProcessosAdministrativos
  arquivo.escrever(itemProcessosAdministrativos)
  arquivo.novaLinha()
}
Resultado.arquivo(arquivo)
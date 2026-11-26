entidade = p_entidade.valor
arquivoCsv = Arquivo.novo('bensTeresopolis.csv', 'csv',[ delimitador: ';', entreAspas: 'N', lineSeparator: 'Windows', encoding: 'iso-8859-1' ])
fonteBens = Dados.patrimonio.v1.bens;
filtroBens = "entidade.id = $entidade"

dadosBens = fonteBens.busca(ordenacao: "id asc", criterios: filtroBens, campos: "numeroPlaca, dhTombamento, id, numeroRegistro, situacaoBem, entidade(id), organograma(configuracao(id), id, numero, descricao), localizacaoFisica(id, descricao), bemValores(moeda(id), vlLiquidoContabil)")
                            
percorrer (dadosBens) { itemBens ->
imprimir itemBens
arquivoCsv.escrever(itemBens.id)  
arquivoCsv.escrever(itemBens.numeroRegistro)
arquivoCsv.escrever(itemBens.numeroPlaca)
arquivoCsv.escrever(itemBens.dhTombamento)
arquivoCsv.escrever(itemBens.situacaoBem)
arquivoCsv.escrever(itemBens.entidade.id)
arquivoCsv.escrever(itemBens.organograma.configuracao.id)
arquivoCsv.escrever(itemBens.organograma.id)
arquivoCsv.escrever(itemBens.organograma.numero)
arquivoCsv.escrever(itemBens.organograma.descricao)
arquivoCsv.escrever(itemBens.localizacaoFisica.id)
arquivoCsv.escrever(itemBens.localizacaoFisica.descricao)
arquivoCsv.escrever(itemBens.bemValores.moeda.id)
arquivoCsv.escrever(itemBens.bemValores.vlLiquidoContabil)
arquivoCsv.novaLinha()
}
Resultado.arquivo(arquivoCsv)
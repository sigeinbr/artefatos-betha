p_ano = parametros.ano.valor;
p_numero = parametros.numero.valor;
p_entidade = parametros.entidade.selecionado.valor;
arquivo = Arquivo.novo('Itens do Processo.csv', 'csv', [ encoding:  'iso-8859-1', delimitador: '|' ]);

arquivo.escrever("lote")
arquivo.escrever("item")
arquivo.escrever("quantidade")
arquivo.escrever("unidade")
arquivo.escrever("descrição")
arquivo.escrever("marca") 
arquivo.escrever("registoAnvisa")
arquivo.escrever("PreçoUnitario")
arquivo.escrever("PreçoTotal")
arquivo.novaLinha()

processos = Dados.compras.v1.processosAdministrativos.busca(criterio:"numeroProcesso = $p_numero and parametroExercicio.exercicio = $p_ano and entidade.id = $p_entidade",campos: "id, entidade(nome, cnpj, cep, endereco, bairro, numero, complemento, telefone), localEntrega(descricao), tipoObjeto(descricao, tipoObjeto), formaJulgamento(descricao), prazoEntrega(descricao), formaPagamento(descricao), regimeExecucao(descricao), numeroProcesso, dataProcesso, numeroProtocolo, anoProtocolo, valorTotalItens, situacao")

percorrer (processos) { p ->
  
  itens = Dados.compras.v1.processosAdministrativos.itens.busca(criterio:"configuracao.processoAdministrativo.id = $p.id",campos:"loteItem(id(processoAdministrativoLote(numeroLote))), numero, id, quantidade, total, configuracao(valorUnitario, valorTotal, quantidade), materialEspecificacao(descricaoCompleta), material(descricaoCompleta, unidadeMedida(simbolo))")
  
  percorrer (itens) { i ->
    
    valorTotal = i.configuracao.quantidade * i.configuracao.valorUnitario
    
    arquivo.escrever(i.loteItem.id.processoAdministrativoLote.numeroLote)
    arquivo.escrever(i.numero)
    arquivo.escrever(i.configuracao.quantidade)
    arquivo.escrever(i.material.unidadeMedida.simbolo)
    arquivo.escrever(i.materialEspecificacao.descricaoCompleta)
    arquivo.escrever("") 
    arquivo.escrever("")
    arquivo.escrever(Numeros.arredonda(i.configuracao.valorUnitario, 2).toString().replace('.', ','))
    arquivo.escrever(Numeros.arredonda(valorTotal, 2).toString().replace('.', ','))
    arquivo.novaLinha()
    imprimir i
    
  }
  imprimir p
}
imprimir arquivo
Resultado.arquivo(arquivo);
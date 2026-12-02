
arquivo = Arquivo.novo('CancelamentosCréditos.csv', 'csv', [ encoding: 'iso-8859-1', delimitador: ';' ]);

arquivo.escrever("Nº da Dívida")
arquivo.escrever("Nº do processo administrativo")
arquivo.escrever("Tipo de receita")
arquivo.escrever("Ano da dívida")
arquivo.escrever("Nº cadastro contribuinte")
arquivo.escrever("Nome/Razão Social Contribuinte") 
arquivo.escrever("Nº da inscrição da dívida ativa")
arquivo.escrever("Data da inscrição")
arquivo.escrever("Valor Original da dívida cancelada")
arquivo.escrever("Valor Total da dívida cancelada")
arquivo.escrever("Data do cancelamento")
arquivo.escrever("Motivo do cancelamento")
arquivo.escrever("Justificativa/Observações")
arquivo.escrever("Usuário")
arquivo.novaLinha()

p_ano = parametros.ano.valor;

dadosDividas = Dados.tributos.v2.dividas.busca(criterio: "situacao = 'CANCELADA' and dataCancelamento >= '$p_ano-01-01' and dataCancelamento <= '$p_ano-12-31'",campos: "codigo, creditoTributario(descricao), ano, contribuinte(codigo, nome), numeroInscricao, dataInscricao, valorTributoInscrito, valorTributoAtual, dataCancelamento")

percorrer (dadosDividas) { itemDividas ->
  
  criterio = Criterio.onde("idDivida").igual(itemDividas.id).e("nroProcessoManutancao").diferenteDe(nulo)
  dividaAtual = Dados.tributos.v2.acrescimos.dividas.calcula(campos: "total, multa, juro, valor, correcao",parametros:["dividas":itemDividas.id],primeiro:true).total
  itemDividasMovtos =  Dados.arrecadacao2.v1.dividasMovtos.busca(criterio:criterio,primeiro:true)
    
    arquivo.escrever(itemDividas.codigo)
    arquivo.escrever(itemDividasMovtos.nroProcessoManutencao?:"") 
    tipoReceita = itemDividas.creditoTributario.descricao+Caracteres.repetir(' ',80-itemDividas.creditoTributario.descricao.tamanho())
    arquivo.escrever(tipoReceita)
    arquivo.escrever(itemDividas.ano)
    arquivo.escrever(itemDividas.contribuinte.codigo)
    arquivo.escrever(itemDividas.contribuinte.nome)
    arquivo.escrever(itemDividas.numeroInscricao)
    arquivo.escrever(itemDividas.dataInscricao.format("dd-MM-yyyy"))
    arquivo.escrever(itemDividas.valorTributoInscrito)
    arquivo.escrever(dividaAtual)
    arquivo.escrever(itemDividas.dataCancelamento.format("dd-MM-yyyy"))
    arquivo.escrever(itemDividasMovtos.descricaoMotivo?:"")
    arquivo.escrever(itemDividasMovtos.observacaoManutencao?:"") 
    arquivo.escrever(itemDividasMovtos.usuarioCriacao?:"") 
    arquivo.novaLinha()
  
  imprimir itemDividas
  }


Resultado.arquivo(arquivo);

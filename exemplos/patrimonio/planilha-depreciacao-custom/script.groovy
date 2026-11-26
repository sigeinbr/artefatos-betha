//Parametros
idEntidade = parametros.entidade.selecionado.valor

//Cabeçalho do arquivo
arquivoDepreciacao = Arquivo.novo("fonteDepreciacaoBens_"+idEntidade+".csv", 'csv', [entreAspas: 'N'])
arquivoDepreciacao.escrever('Movimento')
arquivoDepreciacao.escrever('IdMovimento')
arquivoDepreciacao.escrever('DataMovimento')
arquivoDepreciacao.escrever('BemId')
arquivoDepreciacao.escrever('BemPlaca')
arquivoDepreciacao.escrever('vlAquisicao')
arquivoDepreciacao.escrever('vlMovimento')
arquivoDepreciacao.escrever('vlAtualizado')
arquivoDepreciacao.escrever('vlAtualizadoCerto')
arquivoDepreciacao.novaLinha()

//Busca na fonte de depreciações
mapaDepreciacoes = [:]
fonteDepreciacaoBens = Dados.patrimonio.v1.bens.movimentos;
dadosDepreciacaoBens = fonteDepreciacaoBens.busca(campos: "origem,dhMovimento, vlMovimento, vlLiquidoAnterior, depreciacao(id), reavaliacao.id, bem(id, numeroPlaca, bemValores.vlAquisicao)", 
                                                  ordenacao: "bem.numeroPlaca, dhMovimento", criterio: "bem.entidade.id = $idEntidade and (origem = 'DEPRECIACAO' or origem = 'REAVALIACAO')")
percorrer (dadosDepreciacaoBens) { deprBem ->
  //Guarda as movimentações do bem
  vlMov = deprBem.origem=='DEPRECIACAO'? deprBem.vlMovimento*-1 : deprBem.vlMovimento
  chaveBem = [
    bemId: deprBem.bem.id
  ]
  se(mapaDepreciacoes[chaveBem]){
    mapaDepreciacoes[chaveBem].saldoMovimento += vlMov
  }senao{
    mapaDepreciacoes[chaveBem] = [saldoMovimento: vlMov]
  }
  idMov = deprBem.origem=='DEPRECIACAO'? deprBem.depreciacao.id:deprBem.reavaliacao.id
  vlCerto = deprBem.bem.bemValores.vlAquisicao + mapaDepreciacoes[chaveBem].saldoMovimento
  vlAtual = deprBem.vlLiquidoAnterior + vlMov
  dataDepre = deprBem.dhMovimento.formatar("dd/MM/yyyy")
  
  se(vlAtual!=vlCerto){
    arquivoDepreciacao.escrever("$deprBem.origem")
    arquivoDepreciacao.escrever("$idMov")
    arquivoDepreciacao.escrever("$dataDepre")
    arquivoDepreciacao.escrever("$deprBem.bem.id")
    arquivoDepreciacao.escrever("$deprBem.bem.numeroPlaca")
    arquivoDepreciacao.escrever("$deprBem.bem.bemValores.vlAquisicao")
    arquivoDepreciacao.escrever("$vlMov")
    arquivoDepreciacao.escrever("$vlAtual")
    arquivoDepreciacao.escrever("$vlCerto")
    arquivoDepreciacao.novaLinha()
  }
}

Resultado.arquivo(arquivoDepreciacao)


/*
//Busca na fonte de depreciações - TAMBÉM APRESENTA OS MESMOS VALORES
mapaDepreciacoes = [:]
fonteDepreciacaoBens = Dados.patrimonio.v1.depreciacaoBens;
dadosDepreciacaoBens = fonteDepreciacaoBens.busca(campos: "depreciacao(entidade(id, nome), dhDepreciacao), bem(id, numeroRegistro, numeroPlaca, bemValores.vlAquisicao), vlDepreciado, vlAtualizado", 
                                                  ordenacao: "bem.entidade.nome, bem.numeroPlaca, depreciacao.dhDepreciacao" )
percorrer (dadosDepreciacaoBens) { deprBem ->
  //Guarda as depreciações do bem
  chaveBem = [
    entidadeId: deprBem.depreciacao.entidade.id,
    bemId: deprBem.bem.id
  ]
  se(mapaDepreciacoes[chaveBem]){
    mapaDepreciacoes[chaveBem].valorDepreciado += deprBem.vlDepreciado
  }senao{
    mapaDepreciacoes[chaveBem] = [valorDepreciado: deprBem.vlDepreciado]
  }
  vlCerto = deprBem.bem.bemValores.vlAquisicao - mapaDepreciacoes[chaveBem].valorDepreciado
  dataDepre = deprBem.depreciacao.dhDepreciacao.formatar("dd/MM/yyyy")
  
  arquivoDepreciacao.escrever("$deprBem.depreciacao.entidade.nome")
  arquivoDepreciacao.escrever("$dataDepre")
  arquivoDepreciacao.escrever("$deprBem.bem.numeroRegistro")
  arquivoDepreciacao.escrever("$deprBem.bem.numeroPlaca")
  arquivoDepreciacao.escrever("$deprBem.bem.bemValores.vlAquisicao")
  arquivoDepreciacao.escrever("$deprBem.vlDepreciado")
  arquivoDepreciacao.escrever("$deprBem.vlAtualizado")
  arquivoDepreciacao.escrever("$vlCerto")
  arquivoDepreciacao.novaLinha()
}

Resultado.arquivo(arquivoDepreciacao)

*/
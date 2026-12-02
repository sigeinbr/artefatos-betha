arquivo = Arquivo.novo('Movimentacao_divida.txt');


cod_divida = parametros.cod_divida.valor;

fonteDividasTrib = Dados.tributos.v2.dividas;

filtroDividasTrib = "codigoLong = ${parametros.cod_divida.valor} "

dadosDividasTrib = fonteDividasTrib.busca(criterio: filtroDividasTrib)

idDivi = 0;

percorrer (dadosDividasTrib) { dadosDividas ->
  
  idDivi = dadosDividas.id
}


fonteMovimentacoes = Dados.tributos.v2.dividas.movimentacoes;
filtroMovimentacoes = "idDivida = ${idDivi} and situacaoAtual in ('CANCELADA','SUSPENSA','PRESCRITA','REMIDA')"

dadosMovimentacoes = fonteMovimentacoes.busca(criterio: filtroMovimentacoes)

percorrer (dadosMovimentacoes) { dadosMovimentacoes ->
  
  //imprimir "Data Movimentação: " + dadosMovimentacoes.dhMovimentacao.formatar("yyyy-MM-dd") + " Tipo Mov. : " + dadosMovimentacoes.situacaoAtual.valor + " Nro Processo: " + dadosMovimentacoes.nroProcesso + " Comentario: " + dadosMovimentacoes.comentario + " Observação: " + dadosMovimentacoes.observacao
  
  //imprimir dadosMovimentacoes
  
 arquivo.escrever('Código Divida: ' + cod_divida)
 arquivo.novaLinha() 
 arquivo.escrever('Data Movimentação: ' + dadosMovimentacoes.dhMovimentacao.formatar("yyyy-MM-dd"))
 arquivo.novaLinha()
 arquivo.escrever('Situação Atual: ' + dadosMovimentacoes.situacaoAtual.valor)
 arquivo.novaLinha()
 arquivo.escrever('Nro Processo: ' + dadosMovimentacoes.nroProcesso)
 arquivo.novaLinha()
 arquivo.escrever('Comentário: ' + dadosMovimentacoes.comentario)
 arquivo.novaLinha()
 arquivo.escrever('Observação: ' + dadosMovimentacoes.observacao)
 arquivo.novaLinha()
 arquivo.escrever('Usuário: ' + dadosMovimentacoes.usuario)
  
 Notificacao.nova('Divida:' + cod_divida + ' Sit. Atual: ' + dadosMovimentacoes.situacaoAtual.valor + ' Nro. Processo: ' + dadosMovimentacoes.nroProcesso).para(usuario.id).enviar()
                  
 }
                  
Resultado.arquivo(arquivo);
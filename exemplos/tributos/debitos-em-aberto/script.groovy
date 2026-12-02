arquivo = Arquivo.novo('DebitosAbertos.csv', 'csv', [ encoding: 'iso-8859-1', delimitador: ';' ]);

arquivo.escrever("Cod.Referente")
arquivo.escrever("TipoReferente")
arquivo.escrever("Desc.Referente")
arquivo.escrever("Ano")
arquivo.escrever("ValorLançado") 
arquivo.escrever("DataLançamento") 
arquivo.escrever("Situacao")
arquivo.escrever("DataInscricao")
arquivo.escrever("SituacaoDivida")
arquivo.escrever("Notificado")
arquivo.novaLinha()

p_ano = parametros.ano.valor;

debitos = Dados.tributos.v2.debitos.receitas.busca(criterio:"debito.situacao in ('ABERTO','INSCRITA') and debito.ano = $p_ano")

percorrer (debitos) { deb ->
  
  notificacao = "SEM DIVIDA"
  
  dividas = Dados.tributos.v2.dividas.busca(criterio: "idDebito = $deb.debito.id and situacao in ('ABERTO','PARCELADA','INSCRITA')",primeiro:true)?:'NULO'
  
  se(dividas != 'NULO'){
    notificacao = Dados.tributos.v2.notificacao.divida.busca(criterio: "cancelada = 'NAO' and idDivida = $dividas.id",primeiro:true)? "SIM":"NAO"
  }
  
  se((deb.debito.situacao.valor == 'INSCRITA' && dividas != 'NULO')||(deb.debito.situacao.valor == 'ABERTO' && dividas == 'NULO')){
    arquivo.escrever("$deb.debito.referente.codigo")
    arquivo.escrever("$deb.debito.referente.tipo.valor")
    arquivo.escrever("$deb.debito.referente.descricao")
    arquivo.escrever("$deb.debito.ano")
    arquivo.escrever(deb.debito.vlLancado+0.0) 
    arquivo.escrever(deb.debito.dhLancamento.formatar("dd-MM-yyyy")) 
    arquivo.escrever("$deb.debito.situacao.valor")
    se(dividas!= 'NULO'){
      arquivo.escrever(dividas.dataInscricao.formatar("dd-MM-yyyy"))
      arquivo.escrever("$dividas.situacaoDivida")
    }
    arquivo.escrever(notificacao)
    arquivo.novaLinha()
    imprimir deb
    imprimir dividas
    imprimir notificacao
  }   
}

Resultado.arquivo(arquivo);
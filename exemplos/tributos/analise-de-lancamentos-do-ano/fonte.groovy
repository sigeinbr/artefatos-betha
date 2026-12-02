esquema = [
  credito: Esquema.caracter,
  vlLancado: Esquema.numero,
  vlPago: Esquema.numero,
  vlCancelado: Esquema.numero,
  vlIsento: Esquema.numero,
  vlAberto: Esquema.numero,
  vlSuspensa: Esquema.numero,
  vlInscrita: Esquema.numero,
  vlParcelado: Esquema.numero,
  vlRemido: Esquema.numero,
  percentualPago: Esquema.numero,
  percentualCancelado: Esquema.numero,
  percentualInscrito: Esquema.numero,
  percentualAberto: Esquema.numero,
  percentualIsento: Esquema.numero,
  percentualSuspenso: Esquema.numero,
  percentualParcelado: Esquema.numero,
  percentualRemido: Esquema.numero,
  ano: Esquema.caracter,
  competencia: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

creditos = parametros.creditos.valor
imprimir creditos

listaCreditos = creditos.split(",")
imprimir listaCreditos

percorrer(1..12){competencia -> 
  imprimir competencia
  
  percorrer(listaCreditos){ cred -> 
    imprimir cred
    
    creditoDesc = ""
    dataMes = ""
    vlPago = 0
    vlLancado = 0
    vlCancelado = 0
    vlIsento = 0
    vlAberto = 0
    vlSuspensa = 0
    vlInscrita = 0
    vlParcelado = 0
    vlRemido = 0
    
    lancamentos = Dados.tributos.v2.debitos.busca(criterio: "((unica = 'NAO' and situacao != 'ELIMINADA') or (unica = 'SIM' and situacao = 'PAGA')) and idCredito = ${cred} and ano = $parametros.ano.valor and dhLancamento like '%${Datas.data(parametros.ano.valor,competencia,01).formatar("yyyy-MM")}%'")
    percorrer(lancamentos){ l ->
      vlPago += Dados.tributos.v2.pagamentos.busca(criterio: "debito.id = $l.id").collect{it.valorPago}?.sum()?:0
      vlLancado += l.vlLancado
      se(l.situacao.valor == 'CANCELADA'){ vlCancelado += l.vlLancado}
      se(l.situacao.valor == 'INSCRITA' || l.situacao.valor == 'INSCRITA_ENGLOBADA'){ vlInscrita += l.vlLancado}
      se(l.situacao.valor == 'ABERTO' && l.dtVencimento <= Datas.hoje()){ 
        vlAberto += fonteDebitos = Dados.tributos.v2.acrescimos.debitos.calcula(parametros:["debitos":l.id,"dataBase":Datas.hoje()])?.collect{it.total}?.sum()?:0
      }
      se(l.situacao.valor == 'ISENTA'){ vlIsento += l.vlLancado}
      se(l.situacao.valor == 'SUSPENSA'){ vlSuspensa += l.vlLancado}
      se(l.situacao.valor == 'PARCELADA'){ vlParcelado += l.vlLancado}
      se(l.situacao.valor == 'REMIDA'){ vlRemido += l.vlLancado}
      creditoDesc = l.descricaoCredito
      dataMes = l.dhLancamento.formatar("MM/yyyy")
    }
    
    se(vlLancado > 0){   
      
      percentualPago = (vlPago * 100) / (vlLancado)  
      percentualCancelado = (vlCancelado * 100) / (vlLancado)  
      percentualInscrito = (vlInscrita * 100) / (vlLancado) 
      percentualAberto = (vlAberto * 100) / (vlLancado) 
      percentualIsento = (vlIsento * 100) / (vlLancado) 
      percentualSuspenso = (vlSuspensa * 100) / (vlLancado) 
      percentualParcelado = (vlParcelado * 100) / (vlLancado) 
      percentualRemido = (vlRemido * 100) / (vlLancado) 
      
      linha = [
        credito: creditoDesc,
        vlLancado:  Numeros.arredonda(vlLancado,2),
        vlPago: Numeros.arredonda(vlPago,2),
        vlCancelado: Numeros.arredonda(vlCancelado,2),
        vlIsento: Numeros.arredonda(vlIsento,2),
        vlAberto: Numeros.arredonda(vlAberto,2),
        vlSuspensa: Numeros.arredonda(vlSuspensa,2),
        vlInscrita: Numeros.arredonda(vlInscrita,2),
        vlParcelado: Numeros.arredonda(vlParcelado,2),
        vlRemido: Numeros.arredonda(vlRemido,2),
        percentualPago:  Numeros.arredonda(percentualPago,2),
        percentualCancelado:  Numeros.arredonda(percentualCancelado,2),
        percentualInscrito:  Numeros.arredonda(percentualInscrito,2),
        percentualAberto:  Numeros.arredonda(percentualAberto,2),
        percentualIsento:  Numeros.arredonda(percentualIsento,2),
        percentualSuspenso:  Numeros.arredonda(percentualSuspenso,2),
        percentualParcelado:  Numeros.arredonda(percentualParcelado,2),
        percentualRemido:  Numeros.arredonda(percentualRemido,2),
        ano: parametros.ano.valor,
        competencia: Datas.data(parametros.ano.valor,competencia,01).formatar("MM/yyyy") // dataMes
      ];
      imprimir linha
      fonte.inserirLinha(linha)
    }  
  }
}  

retornar fonte;
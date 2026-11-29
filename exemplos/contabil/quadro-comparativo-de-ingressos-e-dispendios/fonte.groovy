
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
util = importar("utilitarios_contabil_cloud")
sigein = importar("sigein_util_contabil")

// Parâmentros//

entidade = parametros.entidade?.selecionados?:"";
p_recurso = parametros.p_recurso.valor?:null;
mesInicio = parametros.mesInicio?.selecionado?.valor?:null;
mesFinal = parametros.mesFinal?.selecionado?.valor?:null;
p_exercicio = parametros.p_exercicio.valor;

//imprimir p_recurso


// montagem
dataInicial = Datas.data(Numeros.numero(p_exercicio), Numeros.numero(mesInicio), 1).formatar("yyyy-MM-dd")
dataFinal   = (Datas.data(Numeros.numero(p_exercicio), Numeros.numero(mesFinal), 1) +1.mes - 1.dia).formatar("yyyy-MM-dd")

/*MONTAR ESQUEMA*/
esquema = [
  
  listaIngressoOrcamentario:  Esquema.lista(Esquema.objeto([ recurso : Esquema.numero,
                                                            descricao : Esquema.caracter,
                                                            valorArrecadadoOrc :  Esquema.numero
                                                           ])),
  
  listaIngressoExtraOrcamentario: Esquema.lista(Esquema.objeto([ recurso : Esquema.numero,
                                                                descricao : Esquema.caracter,
                                                                valorArrecadadoExt : Esquema.numero
                                                               ])),
  listaDispendioOrcamentario: Esquema.lista(Esquema.objeto([ recurso : Esquema.numero,
                                                            descricao : Esquema.caracter,
                                                            valorPagoEmp : Esquema.numero
                                                           ])),
  listaDispendioExtraOrcamentario: Esquema.lista(Esquema.objeto([ recurso : Esquema.numero,
                                                                 descricao : Esquema.caracter,
                                                                 valorPagoDespExt : Esquema.numero
                                                                ])),
  listaSaldosAnteriores:Esquema.lista(Esquema.objeto([ recurso : Esquema.numero,
                                                      descricao : Esquema.caracter,
                                                      saldoAntApli : Esquema.numero,
                                                      saldoAntCorr :  Esquema.numero
                                                     ])),
  listaSaldosAtuais: Esquema.lista(Esquema.objeto([ recurso : Esquema.numero,
                                                   descricao : Esquema.caracter,
                                                   saldoAtualApl :  Esquema.numero,
                                                   saldoAtualCorr : Esquema.numero
                                                  ])),
  listaDispendioRet: Esquema.lista(Esquema.objeto([ recurso : Esquema.numero,
                                                   descricao : Esquema.caracter,
                                                   valorRet: Esquema.numero
                                                  ])),
  listaDispendiosRestos: Esquema.lista(Esquema.objeto([ recurso : Esquema.numero,
                                                       descricao : Esquema.caracter,
                                                       valorPagoResto: Esquema.numero
                                                      ])),
  listaIngressosRestos: Esquema.lista(Esquema.objeto([ recurso : Esquema.numero,
                                                      descricao : Esquema.caracter,
                                                      restoaPagar: Esquema.numero
                                                     ])),

  valorAjusteRecursoPositivo :  Esquema.numero,
  valorAjusteRecursoNegativo :  Esquema.numero,
  valorArrecadadoOrcTot: Esquema.numero,
  valorArrecadadoExtraTot:  Esquema.numero,
  valorPagoDespExtTot: Esquema.numero,
  valorPagoOrc: Esquema.numero,
  saldoAntApliTOT: Esquema.numero,
  saldoAntCorrTOT:Esquema.numero,
  saldoAtualAplTOT:Esquema.numero,
  saldoAtualCorrTOT: Esquema.numero,
  valorTotAnt: Esquema.numero,
  valorTotAtual:Esquema.numero,
  valorTotIngresso: Esquema.numero,
  valorTotDispendio: Esquema.numero,
   valorRetTOT: Esquema.numero
]


entidade = (""+entidade).expressao(~/[\[\]]/).substituirPor("")
fonte = Dados.dinamico.v2.novo(esquema);


if(p_recurso){
  p_recurso = p_recurso.toString().expressao(~/[\[\]]/).substituirPor("").replaceAll(",","','");
}

// FONTES
fonteMovimentacaoBalanceteMensalDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
fonteBalanceteMensalRecurso = Dados.contabilidade.v1.balanceteMensalRecurso;
fonteDadosRecurso = Dados.contabilidade.v1.saldosDisponibilidadeRecursos
fonteSaldosDisponibilidadeRecursos = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;


//Mapas

mapaPagamentoEmp = [:]
mapaDemais = [:]
mapaDisponibilidadeC = [:]
mapaDisponibilidadeA = [:]
mapaRestos = [:]

//Listas


//Consulta Pagamento de Despesa Orçamentaria
filtroMovimentacaoBalanceteMensalDespesa = " tipoRegistro = 'EXECUCAO' and entidade.id in ($entidade) and exercicio.ano = $p_exercicio and mes >= $mesInicio and mes <= $mesFinal"

if(p_recurso){
  filtroMovimentacaoBalanceteMensalDespesa += " and (recurso.numero in ('$p_recurso'))";
}

dadosMovimentacaoBalanceteMensalDespesa = fonteMovimentacaoBalanceteMensalDespesa.busca(criterio: filtroMovimentacaoBalanceteMensalDespesa,campos: "recurso.descricao,recurso.numero,valorPago, despesa(natureza(numero)), entidade(nome, id), exercicio(ano), mes, tipoRegistro, empenho(numero)")
dadosMovimentacaoBalanceteMensalDespesa = dadosMovimentacaoBalanceteMensalDespesa.findAll{s -> s.valorPago != 0} 

valorPagoOrc = 0
percorrer (dadosMovimentacaoBalanceteMensalDespesa) { itemDespesa ->
 valorPagoOrc += itemDespesa.valorPago
  chave = [recurso: itemDespesa.recurso.numero]
  
  se(!mapaPagamentoEmp[chave]){
    mapaPagamentoEmp[chave] = [
      recurso: itemDespesa.recurso.numero,
      descricao:itemDespesa.recurso.descricao,
      valorPagoEmp: itemDespesa.valorPago
    ]
  }senao{
    mapaPagamentoEmp[chave].valorPagoEmp += itemDespesa.valorPago
    
  }
  
}

restoPago = 0
restoaPagar = 0
valorPagoRestosPagarProcessados = 0
valorPagoRestosPagarNaoProcessados = 0
valorPagoAnuladoRestosPagarProcessados = 0
valorPagoAnuladoRestosPagarNaoProcessados = 0
valorInscritoRestosPagarNaoProcessados = 0
valorInscritoRestosPagarNaoProcessadosEmLiquidacao = 0
valorInscritoRestosPagarProcessados = 0
valorCanceladoRestosPagarNaoProcessados = 0
valorCanceladoRestosPagarNaoProcessadosEmLiquidacao = 0
valorCanceladoRestosPagarProcessados = 0

 //RESTOS A PAGAR
fonteBalanceteRestosMensal = Dados.contabilidade.v1.balanceteRestosMensal;

filtroBalanceteRestosMensal = "entidade.id in ($entidade) and (mes >= $mesInicio and mes <= $mesFinal)  and exercicio.ano = $p_exercicio "

if(p_recurso){
  filtroBalanceteRestosMensal += " and (recurso.numero in ('$p_recurso'))";
}

dadosBalanceteRestosMensal = fonteBalanceteRestosMensal.busca(criterio: filtroBalanceteRestosMensal,campos: "valorCanceladoRestosPagarProcessados,valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,valorCanceladoRestosPagarNaoProcessados,valorInscritoRestosPagarProcessados,valorInscritoRestosPagarNaoProcessadosEmLiquidacao,valorInscritoRestosPagarNaoProcessados,valorPagoAnuladoRestosPagarProcessados,valorPagoAnuladoRestosPagarNaoProcessados,valorPagoRestosPagarProcessados,valorPagoRestosPagarNaoProcessados,recurso.descricao,exercicio.ano,entidade(id, nome), valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorInscritoRestosPagarProcessados, recurso(numero), mes")

percorrer (dadosBalanceteRestosMensal) { itemRestos ->
  
  valorPagoRestosPagarProcessados += itemRestos.valorPagoRestosPagarProcessados
  valorPagoRestosPagarNaoProcessados +=  itemRestos.valorPagoRestosPagarNaoProcessados
  valorPagoAnuladoRestosPagarProcessados +=  itemRestos.valorPagoAnuladoRestosPagarProcessados
  valorPagoAnuladoRestosPagarNaoProcessados += itemRestos.valorPagoAnuladoRestosPagarNaoProcessados
  valorInscritoRestosPagarNaoProcessados += itemRestos.valorInscritoRestosPagarNaoProcessados
  valorInscritoRestosPagarNaoProcessadosEmLiquidacao += itemRestos.valorInscritoRestosPagarNaoProcessadosEmLiquidacao
  valorInscritoRestosPagarProcessados += itemRestos.valorInscritoRestosPagarProcessados
  valorCanceladoRestosPagarNaoProcessados += itemRestos.valorCanceladoRestosPagarNaoProcessados
  valorCanceladoRestosPagarNaoProcessadosEmLiquidacao += itemRestos.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao
  valorCanceladoRestosPagarProcessados += itemRestos.valorCanceladoRestosPagarProcessados
  
    chave = [recurso: itemRestos.recurso.numero]
  
  se(!mapaRestos[chave]){
    mapaRestos[chave] = [
      recurso: itemRestos.recurso.numero,
      descricao: itemRestos.recurso.descricao,
      valorPagoRestosPagarProcessados:itemRestos?.valorPagoRestosPagarProcessados?:0,
      valorPagoRestosPagarNaoProcessados: itemRestos?.valorPagoRestosPagarNaoProcessados?:0,
      valorPagoAnuladoRestosPagarProcessados: itemRestos?.valorPagoAnuladoRestosPagarProcessados?:0,
      valorPagoAnuladoRestosPagarNaoProcessados:itemRestos?.valorPagoAnuladoRestosPagarNaoProcessados?:0,
      valorInscritoRestosPagarNaoProcessados:itemRestos?.valorInscritoRestosPagarNaoProcessados?:0,
      valorInscritoRestosPagarNaoProcessadosEmLiquidacao:itemRestos?.valorInscritoRestosPagarNaoProcessadosEmLiquidacao?:0,
      valorInscritoRestosPagarProcessados:itemRestos?.valorInscritoRestosPagarProcessados?:0,
      valorCanceladoRestosPagarNaoProcessados:itemRestos?.valorCanceladoRestosPagarNaoProcessados?:0,
      valorCanceladoRestosPagarNaoProcessadosEmLiquidacao:itemRestos?.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao?:0,
      valorCanceladoRestosPagarProcessados:itemRestos?.valorCanceladoRestosPagarProcessados?:0,
    ]
  }senao{
    mapaRestos[chave].valorPagoRestosPagarProcessados += itemRestos.valorPagoRestosPagarProcessados
    mapaRestos[chave].valorPagoRestosPagarNaoProcessados += itemRestos.valorPagoRestosPagarNaoProcessados
    mapaRestos[chave].valorPagoAnuladoRestosPagarProcessados += itemRestos.valorPagoAnuladoRestosPagarProcessados
    mapaRestos[chave].valorPagoAnuladoRestosPagarNaoProcessados += itemRestos.valorPagoAnuladoRestosPagarNaoProcessados
    mapaRestos[chave].valorInscritoRestosPagarNaoProcessados += itemRestos.valorInscritoRestosPagarNaoProcessados
    mapaRestos[chave].valorInscritoRestosPagarNaoProcessadosEmLiquidacao += itemRestos.valorInscritoRestosPagarNaoProcessadosEmLiquidacao
    mapaRestos[chave].valorInscritoRestosPagarProcessados += itemRestos.valorInscritoRestosPagarProcessados
    mapaRestos[chave].valorCanceladoRestosPagarNaoProcessados += itemRestos.valorCanceladoRestosPagarNaoProcessados
    mapaRestos[chave].valorCanceladoRestosPagarNaoProcessadosEmLiquidacao += itemRestos.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao
    mapaRestos[chave].valorCanceladoRestosPagarProcessados += itemRestos.valorCanceladoRestosPagarProcessados
  } 
  
}


//CALCULO RESTOS A PAGAR

 restoPago = (valorPagoRestosPagarProcessados + valorPagoRestosPagarNaoProcessados) - (valorPagoAnuladoRestosPagarProcessados - valorPagoAnuladoRestosPagarNaoProcessados)
 restoaPagar = (valorInscritoRestosPagarNaoProcessados + valorInscritoRestosPagarNaoProcessadosEmLiquidacao + valorInscritoRestosPagarProcessados) - 
   (valorCanceladoRestosPagarNaoProcessados - valorCanceladoRestosPagarNaoProcessadosEmLiquidacao - valorCanceladoRestosPagarProcessados )





//Consulta Receitas Extras, Despesas Extras e Receita Orçamentaria
valorArrecadadoExt = 0
valorPagoDespExt = 0 
valorArrecadadoOrc = 0
valorArrecadadoOrcTot = 0
valorArrecadadoExtraTot = 0
valorPagoDespExtTot = 0
 valorRetTOT = 0
valorRetTOT += 0
valorAjusteRecursoPositivo = 0 
valorAjusteRecursoNegativo = 0

mapaAjusteRecurso = [:]

filtroBalanceteMensalRecurso = "entidade.id in ($entidade) and (mes >= $mesInicio and mes <= $mesFinal) and exercicio.ano = $p_exercicio"

if(p_recurso){
  filtroBalanceteMensalRecurso += " and (recurso.numero in ('$p_recurso'))";
}

dadosBalanceteMensalRecurso = fonteBalanceteMensalRecurso.busca(criterio: filtroBalanceteMensalRecurso,campos: "valorAjusteRecurso,valorRetidoEmpenho,recurso.descricao,recurso.numero,receitaExtraExercicio.receitaExtra.tipo,valorArrecadacaoOrcamentaria,valorBaixadoEmpenho,valorBaixadoDespesaExtra,valorArrecadacaoExtraorcamentaria, recurso(numero), entidade(nome), mes, enquadramento")
//dadosBalanceteMensalRecurso = dadosBalanceteMensalRecurso.findAll{s -> s.valorArrecadacaoExtraorcamentaria != 0} 
percorrer (dadosBalanceteMensalRecurso) { itemB ->
  valorArrecadadoOrcTot += itemB.valorArrecadacaoOrcamentaria
  valorArrecadadoExtraTot += itemB.valorArrecadacaoExtraorcamentaria
  valorPagoDespExtTot += itemB.valorBaixadoDespesaExtra
    valorRetTOT += itemB.valorRetidoEmpenho
  
  chave = [recurso: itemB.recurso.numero]
  
  se(!mapaDemais[chave]){
    mapaDemais[chave] = [
      recurso: itemB.recurso.numero,
      descricao:itemB.recurso.descricao,
      valorArrecadadoExt : itemB.valorArrecadacaoExtraorcamentaria,
      valorPagoDespExt : itemB.valorBaixadoDespesaExtra, 
      valorArrecadadoOrc: itemB.valorArrecadacaoOrcamentaria,
      valorRet: itemB.valorRetidoEmpenho
    ]
  }senao{
    mapaDemais[chave].valorArrecadadoExt += itemB.valorArrecadacaoExtraorcamentaria
    mapaDemais[chave].valorPagoDespExt +=  itemB.valorBaixadoDespesaExtra
    mapaDemais[chave].valorArrecadadoOrc +=  itemB.valorArrecadacaoOrcamentaria
    mapaDemais[chave].valorRet +=  itemB.valorRetidoEmpenho
    
  }
  
  se(itemB.valorAjusteRecurso > 0){ 
    valorAjusteRecursoPositivo += itemB?.valorAjusteRecurso?:0
    se(!mapaAjusteRecurso[chave]){
      mapaAjusteRecurso[chave] = [
        recurso: itemB.recurso.numero,
        descricao:itemB.recurso.descricao,
        valorAjusteRecursoPositivo: itemB.valorAjusteRecurso
        
      ]
      
    }/*senao{
      mapaAjusteRecurso[chave].valorAjusteRecursoPositivo += itemB.valorAjusteRecursoPositivo
    }*/
  }senao{
    valorAjusteRecursoNegativo += itemB.valorAjusteRecurso
    se(!mapaAjusteRecurso[chave]){
      mapaAjusteRecurso[chave] = [
        recurso: itemB.recurso.numero,
        descricao:itemB.recurso.descricao,
        valorAjusteRecursoNegativo: itemB?.valorAjusteRecurso?:0  
      ]
      
    }
  }
}
imprimir "restoPago: $valorAjusteRecursoPositivo -- restoaPagar: $valorAjusteRecursoNegativo"


mapaAjusteRecurso.each{k, v ->
  imprimir "$k -- $v"

}


valorPagoDespExtTot = valorPagoDespExtTot * - 1

//Consulta saldos bancários

filtroSaldosDisponibilidadeRecursos = "entidade.id in ($entidade) and enquadramento = 'DISPONIVEL'"

if(p_recurso){
  filtroSaldosDisponibilidadeRecursos += " and (recurso.numero in ('$p_recurso'))";
}


dadosSaldosDisponibilidadeRecursos = fonteSaldosDisponibilidadeRecursos.busca(criterio: filtroSaldosDisponibilidadeRecursos,campos: "recurso.descricao,recurso.numero,entidade(nome, id), recurso(numero), saldoAnterior, saldoAtual, saldoEntrada, saldoSaida, tipoConta, enquadramento",parametros:["dataInicial":dataInicial,"dataFinal":dataFinal])


saldoAntApli = 0
saldoAntCorr = 0
saldoAtualApl = 0
saldoAtualCorr = 0

saldoAntApliTOT = 0
saldoAntCorrTOT = 0
saldoAtualAplTOT = 0
saldoAtualCorrTOT = 0

percorrer (dadosSaldosDisponibilidadeRecursos) { itemDisp ->
  se(itemDisp.tipoConta != 'CORRENTE'){
    saldoAntApliTOT += itemDisp.saldoAnterior
    saldoAtualAplTOT += itemDisp.saldoAtual
    
  }

  
  chave = [recurso: itemDisp.recurso.numero]
  se(itemDisp.tipoConta == 'CORRENTE'){
    
    saldoAntCorrTOT += itemDisp.saldoAnterior
    saldoAtualCorrTOT += itemDisp.saldoAtual
    
    se(!mapaDisponibilidadeC[chave]){
      mapaDisponibilidadeC[chave] = [
        recurso: itemDisp.recurso.numero,
        descricao:itemDisp.recurso.descricao,
        saldoAntCorr : itemDisp.saldoAnterior,
        saldoAtualCorr : itemDisp.saldoAtual
      ]
    }senao{
    mapaDisponibilidadeC[chave].saldoAntCorr +=  itemDisp?.saldoAnterior?:0
    mapaDisponibilidadeC[chave].saldoAtualCorr += itemDisp?.saldoAtual?:0
      
    }
  }senao{
    

    se(!mapaDisponibilidadeA[chave]){
      mapaDisponibilidadeA[chave] = [
        recurso: itemDisp.recurso.numero,
        descricao:itemDisp.recurso.descricao,
        saldoAntApli : itemDisp?.saldoAnterior?:0,
        saldoAtualApl : itemDisp?.saldoAtual?:0
      ]
    }senao{
      mapaDisponibilidadeA[chave].saldoAntApli +=  itemDisp?.saldoAnterior?:0
      mapaDisponibilidadeA[chave].saldoAtualApl += itemDisp?.saldoAtual?:0
      
    }
    
  }
}
valorPagoDespExtTot += restoPago
valorTotAnt = saldoAntApliTOT + saldoAntCorrTOT 
valorTotAtual = saldoAtualAplTOT  + saldoAtualCorrTOT
valorAjusteRecursoNegativo = valorAjusteRecursoNegativo * -1
valorTotIngresso = valorArrecadadoOrcTot + valorArrecadadoExtraTot + valorTotAnt +  valorRetTOT + valorAjusteRecursoPositivo
valorTotDispendio = valorPagoDespExtTot + valorPagoOrc + valorTotAtual + valorAjusteRecursoNegativo


//Criando lista de Recursos 
listaRecursos = mapaAjusteRecurso.collect{[
  numero: it.value.recurso,
  descricao: it.value.descricao
]}

listaRecursos = mapaPagamentoEmp.collect{[
  numero: it.value.recurso,
  descricao: it.value.descricao
]}

listaRecursos += mapaDemais.collect{[
  numero: it.value.recurso,
  descricao: it.value.descricao
]}

listaRecursos += mapaDisponibilidadeC.collect{[
  numero: it.value.recurso,
  descricao: it.value.descricao
]}

listaRecursos += mapaDisponibilidadeA.collect{[
  numero: it.value.recurso,
  descricao: it.value.descricao
]}

listaRecursos += mapaRestos.collect{[
  numero: it.value.recurso,
  descricao: it.value.descricao
]}


listaRecursos = listaRecursos.unique()

listaIngressoOrcamentario = []
listaIngressoExtraOrcamentario = []
listaDispendioOrcamentario = []
listaDispendioExtraOrcamentario = []
listaSaldosAnteriores = []
listaSaldosAtuais = []
linha = []
listaDispendioRet = []
listaIngressosRestos = []
listaDispendiosRestos = []
listaAjusteRecurso = []


percorrer(listaRecursos){ rec ->
  chave = [recurso: rec.numero]
  
  listaIngressoOrcamentario << [
    recurso: rec.numero,
    descricao: rec.descricao,
    valorArrecadadoOrc :  mapaDemais[chave]?.valorArrecadadoOrc?:0
  ]
  
    listaAjusteRecurso << [
    recurso: rec.numero,
    descricao: rec.descricao,
    valorAjusteRecursoPositivo: mapaAjusteRecurso[chave]?.valorAjusteRecursoPositivo?:0,
    valorAjusteRecursoNegativo: mapaAjusteRecurso[chave]?.valorAjusteRecursoNegativo?:0
  ]
  
  listaIngressoExtraOrcamentario << [
    recurso: rec.numero,
    descricao: rec.descricao,
    valorArrecadadoExt : mapaDemais[chave]?.valorArrecadadoExt?:0
  ]
  listaDispendioOrcamentario << [
    recurso: rec.numero,
    descricao: rec.descricao,
    valorPagoEmp:  mapaPagamentoEmp[chave]?.valorPagoEmp?:0
  ]
  
  listaDispendioExtraOrcamentario << [
    recurso: rec.numero,
    descricao: rec.descricao,
    valorPagoDespExt : (mapaDemais[chave]?.valorPagoDespExt?:0) * -1
  ]
  
    listaDispendioRet << [
    recurso: rec.numero,
    descricao: rec.descricao,
    valorRet : (mapaDemais[chave]?.valorRet?:0) 
  ]
  
  listaSaldosAnteriores << [
    recurso: rec.numero,
    descricao: rec.descricao,
    saldoAntApli :  mapaDisponibilidadeA[chave]?.saldoAntApli?:0,
    saldoAntCorr :  mapaDisponibilidadeC[chave]?.saldoAntCorr?:0
  ]
  
  listaSaldosAtuais << [
    recurso: rec.numero,
    descricao: rec.descricao,
    saldoAtualApl : mapaDisponibilidadeA[chave]?.saldoAtualApl?:0,
    saldoAtualCorr :  mapaDisponibilidadeC[chave]?.saldoAtualCorr?:0
    
  ]
  
  listaIngressosRestos << [
    recurso: rec.numero,
    descricao: rec.descricao,
    restoaPagar:  ((mapaRestos[chave]?.valorInscritoRestosPagarNaoProcessados?:0) +  (mapaRestos[chave]?.valorInscritoRestosPagarNaoProcessadosEmLiquidacao?:0) +  (mapaRestos[chave]?.valorInscritoRestosPagarProcessados?:0 )) - ( (mapaRestos[chave]?.valorCanceladoRestosPagarNaoProcessados?:0) -  (mapaRestos[chave]?.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao?:0) -  (mapaRestos[chave]?.valorCanceladoRestosPagarProcessados?:0))
  ]
 
  
  listaDispendiosRestos << [
    recurso: rec.numero,
    descricao: rec.descricao,
    valorPagoResto: ((mapaRestos[chave]?.valorPagoRestosPagarProcessados?:0) + (mapaRestos[chave]?.valorPagoRestosPagarNaoProcessados?:0)) - ( (mapaRestos[chave]?.valorPagoAnuladoRestosPagarProcessados?:0) -  (mapaRestos[chave]?.valorPagoAnuladoRestosPagarNaoProcessados?:0))
  ]
  
}

linha += [    
  listaIngressoOrcamentario: listaIngressoOrcamentario.findAll{it.valorArrecadadoOrc != 0},
  listaIngressoExtraOrcamentario:listaIngressoExtraOrcamentario.findAll{it.valorArrecadadoExt != 0}, 
  listaDispendioOrcamentario: listaDispendioOrcamentario.findAll{it.valorPagoEmp != 0},
  listaDispendioExtraOrcamentario: listaDispendioExtraOrcamentario.findAll{it.valorPagoDespExt != 0},
  listaDispendioRet: listaDispendioRet.findAll{it.valorRet != 0},
  listaSaldosAnteriores: listaSaldosAnteriores,
  listaSaldosAtuais:listaSaldosAtuais,
  valorArrecadadoOrcTot: valorArrecadadoOrcTot,
  valorArrecadadoExtraTot: valorArrecadadoExtraTot,
  valorPagoDespExtTot: valorPagoDespExtTot,
  valorPagoOrc: valorPagoOrc,
  saldoAntApliTOT: saldoAntApliTOT,
  saldoAntCorrTOT: saldoAntCorrTOT,
  saldoAtualAplTOT: saldoAtualAplTOT,
  saldoAtualCorrTOT: saldoAtualCorrTOT,
  valorTotAnt: valorTotAnt,
  valorTotAtual: valorTotAtual,
  valorTotIngresso: valorTotIngresso,
  valorTotDispendio: valorTotDispendio,
  valorRetTOT:  valorRetTOT,
  listaDispendiosRestos:listaDispendiosRestos.findAll{it.valorPagoResto != 0}, 
  listaIngressosRestos:listaIngressosRestos.findAll{it.restoaPagar != 0},
  valorAjusteRecursoPositivo:  valorAjusteRecursoPositivo,
  valorAjusteRecursoNegativo: valorAjusteRecursoNegativo
  
]




//Inserindo dados
percorrer(linha){ i ->
  fonte.inserirLinha(i);

}


retornar fonte;
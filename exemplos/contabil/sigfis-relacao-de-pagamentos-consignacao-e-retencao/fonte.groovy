dadosSIGFIS = importar("util_sigfis_dados_2026");

// Parâmetros//
p_entidade = parametros.p_entidade.selecionado.valor;
p_tipo =  parametros.p_tipo.selecionado.valor;
p_tipo2 =  parametros.p_tipo.selecionado.descricao;
p_exercicio = parametros.p_exercicio.valor.toInteger();
p_mes = parametros.p_mes.selecionado.valor.toInteger();

/*MONTAR ESQUEMA*/
esquema = [
  NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao: Esquema.caracter,
  NomeCredor: Esquema.caracter,
  CpfCnpjCredor: Esquema.caracter,
  anoDE: Esquema.caracter,
  DataAnulacao: Esquema.caracter,
  DataPagamento: Esquema.caracter,
  NumeroLiquidacaoEmpenho: Esquema.caracter,
  AnoLiquidacaoEmpenho: Esquema.caracter,
  classificacao: Esquema.caracter,
  ValorConsignadoRetidoLiquidacao: Esquema.numero,
  ValorContaPagadora: Esquema.numero,
  ValorPago: Esquema.numero,
  ValorAnulado: Esquema.numero,
  Banco: Esquema.caracter,
  Agencia: Esquema.caracter,
  ContaBancaria: Esquema.caracter,
  empenho: Esquema.caracter,
  EmpenhoAno:  Esquema.caracter,
  tipo2 :  Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)
listaDados = []

//chegando se o relatório será emitido com base nos arquivos tradicionais ou nos arquivos _v2
fonteEnt = Dados.contabilidade.v1.entidades;
camposEnt = "camposAdicionais(padrao(dataEnvio_PagEmpConsigRet))"
dadosEnt = fonteEnt.busca(campos:camposEnt, criterio:"id = $p_entidade", primeiro:true)

se(p_tipo in ["1","3"]){
  dados = []
  
  if(p_tipo == "1" && dadosEnt.camposAdicionais.padrao.dataEnvio_PagEmpConsigRet.valor == "retenção"){
    dados = dadosSIGFIS.getRemessaPagamentoDeEmpenhoConsignacaoRetencao_v2(p_exercicio,p_entidade,p_mes,0)
  }else if(p_tipo == "1" && dadosEnt.camposAdicionais.padrao.dataEnvio_PagEmpConsigRet.valor != "retenção"){
    dados = dadosSIGFIS.getRemessaPagamentoDeEmpenhoConsignacaoRetencao(p_exercicio,p_entidade,p_mes,0)
  }else if(p_tipo == "3" && dadosEnt.camposAdicionais.padrao.dataEnvio_PagEmpConsigRet.valor == "retenção"){
    dados = dadosSIGFIS.getRemessaPagamentoRestosPagarConsignacaoRetencao_v2(p_exercicio,p_entidade,p_mes,0)
  }else if(p_tipo == "3" && dadosEnt.camposAdicionais.padrao.dataEnvio_PagEmpConsigRet.valor != "retenção"){
    dados = dadosSIGFIS.getRemessaPagamentoRestosPagarConsignacaoRetencao(p_exercicio,p_entidade,p_mes,0)
  }
  
  dados.each{ chave, dado ->    
    dado.LiquidacoesDePagamento.each{ liq ->
      liq.ContasPagadoras.each{ conta ->
        listaDados << [
          NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao: dado?.NumeroNotaPagamentoRestosPagarConsignacaoRetencao?:dado?.NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao,
          NomeCredor: dado.NomeCredor,
          CpfCnpjCredor: dado.CpfCnpjCredor,
          anoDE: Date.parse("yyyy-MM-dd", dado.DataPagamento).ano,
          DataPagamento: Date.parse("yyyy-MM-dd", dado.DataPagamento).formatar("dd/MM/yyyy"),
          DataAnulacao: "",
          NumeroLiquidacaoEmpenho: liq.NumeroLiquidacaoRestosPagar?:liq.NumeroLiquidacaoEmpenho,
          AnoLiquidacaoEmpenho: liq.AnoLiquidacaoRestosPagar?:liq.AnoLiquidacaoEmpenho,
          classificacao: dado.NomeRetencao,
          ValorConsignadoRetidoLiquidacao: liq.ValorConsignadoRetidoLiquidacao,
          ValorContaPagadora: conta.ValorContaPagadora,
          ValorPago: dado.ValorPago,
          ValorAnulado: 0,
          Banco: conta.Banco,
          Agencia: conta.Agencia,
          ContaBancaria: conta.ContaBancaria,
          empenho: dado?.NumeroRestosPagarEmpenho?:dado.NumeroEmpenho,
          EmpenhoAno: dado?.AnoRestosPagarEmpenho?:dado.AnoEmpenho,
          tipo2 :  p_tipo2
        ]
      }
    }
  }
}senao{
  dados = []
  
  if(p_tipo == "2" && dadosEnt.camposAdicionais.padrao.dataEnvio_PagEmpConsigRet.valor == "retenção"){
    dados = dadosSIGFIS.getRemessaAnulacaoPagamentoDeEmpenhoConsignacaoRetencao_v2(p_exercicio,p_entidade,p_mes,0)
  }else if(p_tipo == "2" && dadosEnt.camposAdicionais.padrao.dataEnvio_PagEmpConsigRet.valor != "retenção"){
    dados = dadosSIGFIS.getRemessaAnulacaoPagamentoDeEmpenhoConsignacaoRetencao(p_exercicio,p_entidade,p_mes,0)
  }else if(p_tipo == "4" && dadosEnt.camposAdicionais.padrao.dataEnvio_PagEmpConsigRet.valor == "retenção"){
    dados = dadosSIGFIS.getRemessaAnulacaoPagamentoRestosPagarConsignacaoRetencao_v2(p_exercicio,p_entidade,p_mes,0)
  }else if(p_tipo == "4" && dadosEnt.camposAdicionais.padrao.dataEnvio_PagEmpConsigRet.valor != "retenção"){
    dados = dadosSIGFIS.getRemessaAnulacaoPagamentoRestosPagarConsignacaoRetencao(p_exercicio,p_entidade,p_mes,0)
  }
  
  dados.each{ chave, dado ->
    dado.AnulacaoLiquidacoesDePagamentoDeEmpenho.each{ liq ->
      liq.ContasPagadoras.each{ conta ->
        listaDados << [
          NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao: dado?.NumeroNotaPagamentoRestosPagarConsignacaoRetencao?:dado?.NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao,
          NomeCredor: dado.NomeCredor,
          CpfCnpjCredor: dado.CpfCnpjCredor,
          anoDE: Date.parse("yyyy-MM-dd", dado.DataAnulacao).ano,
          DataPagamento: "",
          DataAnulacao: Date.parse("yyyy-MM-dd", dado.DataAnulacao).formatar("dd/MM/yyyy"),
          NumeroLiquidacaoEmpenho: liq.NumeroLiquidacaoRestosPagar?:liq.NumeroLiquidacaoEmpenho,
          AnoLiquidacaoEmpenho: liq.AnoLiquidacaoRestosPagar?:liq.AnoLiquidacaoEmpenho,
          classificacao: dado.NomeRetencao,
          ValorConsignadoRetidoLiquidacao: liq.ValorConsignadoRetidoLiquidacao,
          ValorContaPagadora: conta.ValorContaPagadora,
          ValorPago: 0,
          ValorAnulado: dado.Valor,
          Banco: conta.Banco,
          Agencia: conta.Agencia,
          ContaBancaria: conta.ContaBancaria,
          empenho: dado?.NumeroRestosPagarEmpenho?:dado.NumeroEmpenho,
          EmpenhoAno: dado?.AnoRestosPagarEmpenho?:dado.AnoEmpenho,
          tipo2 :  p_tipo2
        ]
      }
    }
  }
}

listaDados.each{fonte.inserirLinha(it)}

retornar fonte
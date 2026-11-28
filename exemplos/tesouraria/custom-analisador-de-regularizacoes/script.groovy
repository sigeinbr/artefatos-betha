entidade = parametros.p_entidade.selecionado.valor
dataInicial = parametros.p_dataInicial.valor.formatar("yyyy-MM-dd")
dataFinal = parametros.p_dataFinal.valor.formatar("yyyy-MM-dd")

fonteDados = Dados.contabilidade.v1.conciliacoesBancariasPendencias
camposDados = "entidade(nome),conciliacaoBancaria(tipoConta,contaBancariaEntidade.conta(numero,agencia.numeroAgencia,banco.numeroBanco)), data, dataRegularizacao, motivo, tipoMovimentacao.tipoMovimentacaoConciliacaoBancaria.tipo"
criterioDados = "entidade.id = $entidade and dataRegularizacao >= $dataInicial and dataRegularizacao <= $dataFinal"
dadosBusca = fonteDados.busca(campos: camposDados, criterio: criterioDados)
dados = []

percorrer (dadosBusca) { v ->  
  dados << [
    entidade: v.entidade.nome,
    exercicio: v.dataRegularizacao.ano,
    competencia: v.dataRegularizacao.mes,
    contaBancaria: v.conciliacaoBancaria.contaBancariaEntidade.conta.numero,
    agencia: v.conciliacaoBancaria.contaBancariaEntidade.conta.agencia.numeroAgencia,
    banco: v.conciliacaoBancaria.contaBancariaEntidade.conta.banco.numeroBanco,
    tipoConta: v.conciliacaoBancaria.$tipoConta.descricao,
    motivo: v.motivo,
    tipoMovimentacao: v.tipoMovimentacao.tipoMovimentacaoConciliacaoBancaria.$tipo.descricao,
    dataPendencia: v.data,
    dataRegularizacao: v.dataRegularizacao
  ]
}

dados.groupBy{[
  entidade: it.entidade,
  exercicio: it.exercicio,
  competencia: it.competencia
]}.groupBy{[
  entidade: it.key.entidade,
  exercicio: it.key.exercicio,
]}.groupBy{[
  entidade: it.key.entidade
]}.sort{it.key}.each{ k1, v1 ->
  imprimir "========================================="
  imprimir "ENTIDADE: ${k1.entidade}"
  
  v1.sort{a -> a.key.exercicio}.each{ k2, v2 ->
    imprimir "ㅤ"
    imprimir "	ANO: ${k2.exercicio}"
    
    v2.sort{b -> b.key.competencia}.each{k3, v3 ->
      imprimir "ㅤ"
      imprimir "	MÊS: ${k3.competencia}"
      
      v3.groupBy{c -> [
        contaBancaria: c.contaBancaria,
        agencia: c.agencia,
        banco: c.banco,
        tipoConta: c.tipoConta,
      ]}.sort{d -> d.contaBancaria}.each{ k4, v4 ->
        imprimir "-----------------------------------------"
        imprimir "CONTA BANCÁRIA: $k4.contaBancaria"
        imprimir "AGÊNCIA: $k4.agencia"
        imprimir "BANCO: $k4.banco"
        imprimir "TIPO DA CONTA: $k4.tipoConta"
        imprimir "ㅤ"
        
        v4.sort{e -> e.dataPendencia}.each{ v5 ->
          imprimir "data da pendência: ${v5.dataPendencia.formatar('dd/MM/yyyy')}"
          imprimir "data da regularização: ${v5.dataRegularizacao.formatar('dd/MM/yyyy')}"
          imprimir "motivo: $v5.motivo"
          imprimir "tipoMovimentacao: $v5.tipoMovimentacao"
          imprimir "ㅤ"
        }
      }
    }
  }
}
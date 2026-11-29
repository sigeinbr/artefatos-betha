p_entidade = parametros.p_entidade.selecionado.valor

fonteLE = Dados.contabilidade.v1.liquidacoesEmpenhos;
camposLE = "valor, data, entidade(nome, id), empenho(id, numeroCadastro.numero, exercicio.ano), numeroCadastro(numero), exercicio.ano"
criterioLE = "entidade.id = $p_entidade"
dadosLE = fonteLE.busca(campos:camposLE, criterio:criterioLE)
grupoLiquidacoes = dadosLE.groupBy{[
  empenho: it.empenho.id,
  valor: it.valor,
  data: it.data
]}.findAll{
  it.value.size() > 1
}

grupoLiquidacoes.sort{it.key.data}.each{ k,v ->
  ind = 0
  v.each{ b ->
    ind++;
    
    imprimir "Empenho: $b.empenho.numeroCadastro.numero/$b.empenho.exercicio.ano"
    imprimir "Liquidação: $b.numeroCadastro.numero/$b.exercicio.ano"
    imprimir "Data: ${b.data.formatar('dd/MM/yyyy HH:mm:ss')}"
    imprimir "Valor: ${b.valor}"
    
    if(ind != v.size()){
      imprimir "--------------------------------------------------------------------"
    }
  }
  imprimir "===================================================================="
}
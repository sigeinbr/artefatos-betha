dataLimite = parametros.dataLimite.valor?:Datas.hoje()

fonteMA = Dados.almoxarifado.v1.movimentoAlmoxarifado;
criterioMA = "dataHoraMovimento <= '${dataLimite.formatar('yyyy-MM-dd HH:mm:ss')}'"
imprimir "criterioMA: $criterioMA"
camposMA = "id,material(id, codigoMaterial), saldoFisico, saldoFinanceiro, valorTotalMovimento, quantidadeMovimento, tipoMovimento, dataHoraMovimento"
dadosMA = fonteMA.busca(campos:camposMA,criterio:criterioMA)
dadosMA = dadosMA.collect{it}.groupBy{[id:it.material.id,codigo:it.material.codigoMaterial]}
imprimir "dadosMA: ${dadosMA.collect{it}}"

listaMaterial = []
dadosMA = dadosMA.collect{k,v ->
  ultimoMovimento = v.findAll{it.dataHoraMovimento.formatar('yyyy-MM-dd hh:mm:ss') == v.max{a->a.dataHoraMovimento}.dataHoraMovimento.formatar('yyyy-MM-dd hh:mm:ss')}.max{it.id}
  return [
    material:k.id,
    codigo: k.codigo,
    qtdEntr: v.findAll{it.tipoMovimento == 'ENTRADA'}.sum{it.quantidadeMovimento},
    qtdSaid: v.findAll{it.tipoMovimento == 'SAIDA'}.sum{it.quantidadeMovimento},
    salFis: ultimoMovimento.saldoFisico,
    vlrEntr: v.findAll{it.tipoMovimento == 'ENTRADA'}.sum{it.valorTotalMovimento},
    vlrSaid: v.findAll{it.tipoMovimento == 'SAIDA'}.sum{it.valorTotalMovimento},
    salFin: ultimoMovimento.saldoFinanceiro
  ]
}

arquivoCSV = Arquivo.novo("FMSSapuc_t_cloud.csv",'csv')

percorrer(dadosMA){ i ->
  arquivoCSV.escrever("$i.material;$i.codigo;$i.qtdEntr;$i.qtdSaid;$i.salFis;$i.vlrEntr;$i.vlrSaid;$i.salFin")
  arquivoCSV.novaLinha()
}

Resultado.arquivo(arquivoCSV)
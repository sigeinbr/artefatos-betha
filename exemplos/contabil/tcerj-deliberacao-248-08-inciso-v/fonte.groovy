esquema = [
  exercicio: Esquema.caracter,
  fonteRecurso: Esquema.caracter,
  totalProcessado: Esquema.numero,
  totalNaoProcessado: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)

entidade = parametros.entidade.selecionado.valor
exercicio = parametros.exercicio.valor
exercicio = Numeros.numero(exercicio)
exercicioFuturo = exercicio+1
dataCriterioInicial = Datas.data(exercicio-3,1,1)
dataCriterioFinal = Datas.data(exercicio,12,31)

dataCriterioInicial = dataCriterioInicial.formatar("yyyy-MM-dd")
dataCriterioFinal = dataCriterioFinal.formatar("yyyy-MM-dd")

mapaMovEmpenhos = [:]

/*__________FONTE DE MOVIMENTAÇÃO DE EMPENHOS_____________*/
camposEmpenho  = "exercicio.ano,entidade.id,entidade.nome,tipoRegistro,dataMovimentacao,empenho.recursoVinculo.recurso.marcadores,empenho.recursoVinculo.recurso.tipo,empenho.recursoVinculo.recurso.numero,";
camposEmpenho += "empenho.despesa.natureza.numero,empenho.numeroCadastro.numero,empenho.natureza.numero,empenho.id,entidade.codigoNatureza,";
camposEmpenho += "empenho.exercicio.ano, anoOrigemRestosPagar,valorInscritoRestosPagarNaoProcessados,valorInscritoRestosPagarNaoProcessadosEmLiquidacao,valorInscritoRestosPagarProcessados,";
camposEmpenho += "valorCanceladoRestosPagarNaoProcessados,valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,valorCanceladoRestosPagarProcessados,valorPagoRestosPagarNaoProcessados,";
camposEmpenho += "valorPagoAnuladoRestosPagarNaoProcessados,valorPagoRestosPagarProcessados,valorPagoAnuladoRestosPagarProcessados,valorLiquidadoBruto,valorLiquidadoAnulado, recursoEmpenho.numero";

criterioEmpenho = "entidade.id in ($entidade) and tipoRegistro = 'RESTO' and exercicio.ano = $exercicioFuturo and (valorInscritoRestosPagarNaoProcessados > 0 or valorInscritoRestosPagarProcessados > 0) and empenho.exercicio < $exercicio"
imprimir criterioEmpenho

fonteEmpenhosRestos = Dados.contabilidade.v1.movimentacaoContabilEmpenho.busca(campos: camposEmpenho, criterio: criterioEmpenho)

percorrer(fonteEmpenhosRestos){ restoPagar ->
  
  idEmpenho = restoPagar.empenho.id;
  exercicio = restoPagar.exercicio.ano;
  empenhoAno = restoPagar.anoOrigemRestosPagar;
  fonteRecurso = restoPagar.recursoEmpenho.numero.esquerda(4)?:restoPagar.empenho.recursoVinculo.recurso.numero.esquerda(4)
  
  chave = [
    exercicio: empenhoAno,
    fonteRecurso: fonteRecurso
  ];
  
  if(mapaMovEmpenhos[chave]){
    mapaMovEmpenhos[chave].totalPagoRestosPagarProcessados += restoPagar.valorInscritoRestosPagarProcessados
    mapaMovEmpenhos[chave].totalPagoRestosPagarNaoProcessados += restoPagar.valorInscritoRestosPagarNaoProcessados
  }else{
    mapaMovEmpenhos[chave] = [
      exercicio: restoPagar.empenho.exercicio.ano,
      fonteRecurso: fonteRecurso,
      totalPagoRestosPagarProcessados: restoPagar.valorInscritoRestosPagarProcessados,
      totalPagoRestosPagarNaoProcessados: restoPagar.valorInscritoRestosPagarNaoProcessados,
    ]
  }
}

totalPagoRestosPagarProcessadosSoma = 0
totalPagoRestosPagarNaoProcessadosSoma = 0
mapaMovEmpenhos.each{ chave, valor ->
  exercicio = ""
  fonteRecurso = ""
  totalPagoRestosPagarProcessados_a = 0.0;
  totalPagoRestosPagarNaoProcessados_a = 0.0;
  
  exercicio = valor.exercicio;
  fonteRecurso = valor.fonteRecurso;
  /*totalPagoRestosPagarProcessados_a = valor.totalPagoRestosPagarProcessados;
  totalPagoRestosPagarNaoProcessados_a = valor.totalPagoRestosPagarNaoProcessados;
  
  totalPagoRestosPagarProcessadosSoma += totalPagoRestosPagarProcessados_a
  totalPagoRestosPagarNaoProcessadosSoma += totalPagoRestosPagarNaoProcessados_a*/
  dado = [
    exercicio: exercicio,
    fonteRecurso: fonteRecurso,
    totalProcessado: valor.totalPagoRestosPagarProcessados,
    totalNaoProcessado: valor.totalPagoRestosPagarNaoProcessados
  ]
  fonte.inserirLinha(dado)
  imprimir dado
  
}
imprimir "totalPagoRestosPagarProcessadosSoma = $totalPagoRestosPagarProcessadosSoma"
imprimir "totalPagoRestosPagarNaoProcessadosSoma = $totalPagoRestosPagarNaoProcessadosSoma"

retornar fonte
idMatricula = parametros.matricula.selecionado.valor
dataInicial = parametros.dataInicial.valor.formatar("yyyy-MM-dd")
dataFinal = parametros.dataFinal.valor.formatar("yyyy-MM-dd")
situacao = parametros.situacao.selecionado.valor
auth = parametros.auth.valor

se(!auth.minusculo.expressao(~/bearer/).encontrouPadrao()){
  auth = "Bearer $auth"
}
configFerias = parametros.configFerias.valor

fontePeriodoAquisitivo = Dados.folha.v2.periodoAquisitivo;
filtroPeriodoAquisitivo = "dataInicial >= $dataInicial and dataFinal<= $dataFinal"
imprimir "filtro: $filtroPeriodoAquisitivo, matricula: $idMatricula"
dadosPeriodoAquisitivo = fontePeriodoAquisitivo.buscaPeriodoAquisitivo(criterio: filtroPeriodoAquisitivo,campos: "id,situacao, dataInicial, dataFinal",parametros:["matriculaId":idMatricula])

se(dadosPeriodoAquisitivo.size() == 0){
  imprimir "Não encontrado o periodo aquisitivo. Adicionando."
  
  conteudo = [[idIntegracao: "1", 
               conteudo: [
                 configuracaoFerias: [id: configFerias],
                 matricula: [id: Numeros.numero(""+idMatricula)],
                 situacao: "CANCELADO",
                 dataInicial: dataInicial,
                 dataFinal: dataFinal,
                 faltas:0,
                 diasAdquiridos: 30,
                 cancelados: 30,
                 suspensos: 0, 
                 saldo: 0,
                 pagou1TercoIntegral: false,
                 diasAnuladosRescisao: 0,
                 movimentacoes: [[
                   tipo: "CANCELAMENTO",
                   dataMovimento: "$dataFinal 00:00:00",
                   quantidade: 0,
                   motivo: "Período faltante.",
                   dataCancelamento: dataFinal,
                   controleManual: true
                 ]]
               ]
              ]
             ]
  
  conteudo = JSON.escrever(conteudo)
  
  imprimir "conteudo enviado: $conteudo"
  
  resultado = Http.servico("https://pessoal.betha.cloud/service-layer/v1/api/periodo-aquisitivo-ferias/")
  .cabecalho("authorization", auth)
  .POST(conteudo, Http.JSON).json().id
  imprimir "id: $resultado"
  
  sleep(5000)
  
  resultadoRetorno = Http.servico("https://pessoal.betha.cloud/service-layer/v1/api/periodo-aquisitivo-ferias/lotes/$resultado")
  .cabecalho("authorization", auth)
  .GET().json()
  
  percorrer(resultadoRetorno.retorno){ r ->
    se(r.situacao != "EXECUTADO"){
      suspender "id: $resultado; mensagem: $r.mensagem"
    }
  }
}


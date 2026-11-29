empenhosNaoPrecisamEncerrar = [
  "444/2022",
  "1339/2021",
  "1434/2022",
  "1435/2022",
  "1678/2022",
  "1801/2018",
  "1882/2022",
  "1954/2022",
  "1963/2022",
  "2027/2022",
  "2344/2021",
  "2393/2022",
  "2394/2022",
  "2426/2022",
  "2429/2022",
  "2551/2022",
  "2694/2021",
  "2928/2022",
  "2929/2022",
  "2984/2022",
  "3043/2022",
  "3072/2022",
  "3073/2022",
  "3106/2022",
  "3107/2022",
  "3108/2022",
  "3109/2022",
  "3110/2022",
  "3147/2022",
  "3154/2022",
  "3156/2022",
  "3157/2022",
  "3158/2022",
  "3159/2022",
  "3171/2022",
  "3172/2022",
  "3318/2022"
]

fonteAD = Dados.contabilidade.v1.adiantamentoDiaria
camposAD = "id, tipo, dataUtilizacaoAte, pagamento(valorTotalPagamento, empenho(numero, exercicio.ano, credor.id, camposAdicionais.padrao(processo_desp, ano_processo_desp))), numeroCadastro.numero"
criterioAD = "tipo = 'ADIANTAMENTO' and entidade.id = 195 and pagamento.data <= 2022-12-31"
dadosAD = fonteAD.lista(campos:camposAD, criterio:criterioAD)

percorrer(dadosAD){ it ->
  se("$it.pagamento.empenho.numero/$it.pagamento.empenho.exercicio.ano" in empenhosNaoPrecisamEncerrar){
    // CRIAÇÃO DO COMPROVANTE
    comprovanteJSON = [
      idIntegracao: "1",
      content:[
        exercicio:it.adiantamentoDiaria.dataUtilizacaoAte.ano,
        credor: [id: it.pagamento.empenho.credor.id],
        tipo: 15340,
        numero: "$it.pagamento.empenho.camposAdicionais.padrao.ano_processo_desp/$it.pagamento.empenho.camposAdicionais.padrao.processo_desp",
        data: it.pagamento.data.formatar("yyyy-MM-dd"),
        finalidade: "Prestar contas do adiantamento $it.numeroCadastro.numero",
        valor: it.pagamento.valorTotalPagamento,
        classificacao: "COMPROVANTE_PRESTACOES"
      ]
    ]
    
    url1 = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/comprovantes"
    
    requisicao1 = Http.servico(url1).cabecalho("Authorization","Bearer $parametros.token.valor")
    requisicao1 = requisicao1.POST(JSON.escrever(comprovanteJSON), Http.JSON)
    
    se(!(requisicao1.codigo() in 200..209)){
      suspender("Erro ao criar o comprovante do adiantamento $it.numeroCadastro.numero : ${requisicao1.conteudo()}")
    }senao{
      
      //CRIAÇÃO DA PRESTAÇÃO
      comprovanteId = requisicao.conteudo()
      prestacaoJSON = [
        idIntegracao: "1",
        content: [
          exercicio: it.adiantamentoDiaria.dataUtilizacaoAte.ano,
          adiantamento: [
            id: it.id
          ],
          dataPrestacao: "2022-12-31",
          valor: 4,
          comprovantes: [
            [
              comprovante: [
                id: comprovanteId
              ],
              valor: it.pagamento.valorTotalPagamento
            ]
          ]
        ]
      ]	
      
      url2 = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/prestacoes-contas"
      requisicao2 = Http.servico(url2).cabecalho("Authorization","Bearer $parametros.token.valor")
      requisicao2 = requisicao2.POST(JSON.escrever(prestacaoJSON), Http.JSON)
      
      se(!(requisicao2.codigo() in 200..209)){
        suspender("Erro ao criar a prestação do adiantamento X : ${requisicao2.conteudo()}")
      }
    }
  }
}
//------------------------------fontes
fonteEntidade = Dados.suite.licenciamento.v1.entidades

//------------------------------component

compFuncoes = importar("bombeiros_funcoes")

//------------------------------vars

p_cadastrarContribuinte = parametros.p_cadastrarContribuinte?.selecionado?.valor?: null


if (!p_cadastrarContribuinte) {
  suspender "O Parâmetro 'O Script Deve Cadastrar Contribuintes?' não pode ser Nulo."
}

p_cadastrarContribuinte = (p_cadastrarContribuinte == "SIM")


user = parametros.user.valor.replace(" ", "")
pass = parametros.pass.valor

if (user.size() != 18) { suspender "O usuário não está no formato correto." }

if (!Variavel.CHAVE_INTEGRACAO) {
  Notificacao.nova('Deve ser criado a variável de ambiente com o nome "CHAVE_INTEGRACAO", contendo a chave de integração. Acesse a central de ajuda para saber como criar: https://arrecadacao.ajuda.betha.cloud/tributos/novidades/2025/julho#comunicado-realizado-em-09072025')
          .para(usuario.id)
          .enviar()
  suspender 'Deve ser criado a variável de ambiente com o nome "CHAVE_INTEGRACAO", contendo a chave de integração. Acesse a central de ajuda para saber como criar: https://arrecadacao.ajuda.betha.cloud/tributos/novidades/2025/julho#comunicado-realizado-em-09072025'
}


// Valida se o usuário CBM pertence à entidade em execução
entidadeId    = contextoExecucao.idEntidade
userValidacao = user.replaceAll(/[\.\-\/]/, "")
dadosEntidade = fonteEntidade.busca(criterio: "id = $entidadeId", primeiro: true)

if (dadosEntidade.cnpj != userValidacao) {
  //suspender "A execução somente é permitida para o usuário da entidade atual!"
}


//------------------------------config CBM API

urlBaseBombeiros = "https://esci.cbm.sc.gov.br/Safe/WebService/ControllerWebServicePrefeitruras"
urlAuth         = 'auth/'
urlBoletosPagos = 'consultarBoletosPagosPorPeriodo/'

bodyAuth = [
        "user": user,
        "pass": pass
]

fonteCbm = Dados.tributosServices.v1.cbm;

//------------------------------validação do crédito tributário

retornoCreditoTributario = compFuncoes.getCreditoTributario()

idCreditoTributarioBombeiros = retornoCreditoTributario.idCreditoTributarioBombeiros
idReceitaBombeiros           = retornoCreditoTributario.idReceitaBombeiros
idCreditoReceitaBombeiros    = retornoCreditoTributario.idCreditoReceitaBombeiros

if (!idCreditoTributarioBombeiros || !idCreditoReceitaBombeiros) {
  if (!idCreditoTributarioBombeiros && !idCreditoReceitaBombeiros) {
    suspender "Erro. O Crédito Tributário 'Integracao Bombeiros TCE' e a Receita 'Integracao Bombeiros TCE' não foram encontrados."
  } else if (!idCreditoTributarioBombeiros) {
    suspender "Erro. O Crédito Tributário 'Integracao Bombeiros TCE' não foi encontrado."
  } else {
    suspender "Erro. A Receita 'Integracao Bombeiros TCE' não foi encontrada."
  }
}

println "Crédito Tributário: ${idCreditoTributarioBombeiros} | Receita: ${idReceitaBombeiros} | CréditoReceita: ${idCreditoReceitaBombeiros}"


//------------------------------período de consulta

def periodoSeparadoSemanalmente = []

p_data     = parametros.p_data?.valor     ?: null
p_data_dia = parametros.p_data_dia?.valor ?: null

if (p_data_dia) {
  periodoSeparadoSemanalmente << [p_data_dia.format("yyyy-MM-dd"), p_data_dia.format("yyyy-MM-dd")]
} else if (p_data) {
  mes = p_data.toString().split("-")[1].toInteger()
  ano = p_data.toString().split("-")[0].toInteger()

  resultadoPeriodoSelecionado = compFuncoes.getFirstAndLastDayOfMonth(ano, mes)
  dataInicialPeriodo          = resultadoPeriodoSelecionado[0]
  dataFinalPeriodo            = resultadoPeriodoSelecionado[1]

  periodoSeparadoSemanalmente = compFuncoes.atualizarPeriodo(dataInicialPeriodo, dataFinalPeriodo)
} else {
  hoje  = Datas.hoje().format("yyyy-MM-dd")
  ontem = Datas.removeDias(Datas.hoje(), 4).format("yyyy-MM-dd")
  periodoSeparadoSemanalmente << [ontem, hoje]
}


//------------------------------execução por período

periodoSeparadoSemanalmente.each { periodo ->

  bodyPeriodo = [
          "dataInicio": periodo[0],
          "dataFim"   : periodo[1]
  ]

  println "Processando período -> " + bodyPeriodo

  // Autenticar na CBM
  tokenBombeiros = compFuncoes.getToken(urlBaseBombeiros, urlAuth, bodyAuth)

  if (!tokenBombeiros) {
    suspender "Token inválido. Verifique os parâmetros de autenticação: ${bodyAuth}"
  }

  // Buscar boletos pagos no período
  listaBoletos = compFuncoes.buscarBoletos(urlBaseBombeiros, urlBoletosPagos, bodyPeriodo, tokenBombeiros)

  println "Total de boletos encontrados no período: ${listaBoletos?.size() ?: 0}"

  if (!listaBoletos || listaBoletos.isEmpty()) {
    println "Nenhum boleto encontrado no período ${bodyPeriodo}. Pulando..."
    return
  }


  // Mapear boletos para o formato esperado pelo endpoint
  boletosFormatados = listaBoletos.collect { boleto ->
    [
            idBoleto          : boleto.idBoleto,
            dataPagamento     : boleto.dataPagamento.subTexto(0, 10).replace("]", ""),
            dataCredito       : boleto.dataCredito.subTexto(0, 10).replace("]", ""),
            valorPago         : Numeros.numero(boleto.valorPago),
            cidadeBeneficiario: boleto.beneficiario?.cidade,
            pagador           : [
                    cpfCnpj          : boleto.pagador?.cpfCnpj,
                    nomeOuRazaoSocial: boleto.pagador?.nomeOuRazaoSocial,
                    endereco         : [
                            logradouro : boleto.pagador?.endereco?.logradouro,
                            numero     : boleto.pagador?.endereco?.numero,
                            complemento: boleto.pagador?.endereco?.complemento,
                            cep        : boleto.pagador?.endereco?.cep,
                            bairro     : boleto.pagador?.endereco?.bairro,
                            cidade     : boleto.pagador?.endereco?.cidade,
                            uf         : boleto.pagador?.endereco?.uf
                    ]
            ]
    ]
  }

  teste = []
  boletosFormatados.each{ item ->
    teste << item
  }

  // Montar body do request
  bodyRequest = [
          cadastrarContribuinte: p_cadastrarContribuinte,
          idCreditoTributario  : idCreditoTributarioBombeiros,
          idReceita            : idReceitaBombeiros,
          idCreditoReceita     : idCreditoReceitaBombeiros,
          boletos              : boletosFormatados
  ]

  println "Enviando ${boletosFormatados.size()} boleto(s) ao endpoint de integração CBM..."

  // Enviar ao endpoint api-tributos-dados
  retornoEndpoint = fonteCbm.processa(conteudo: bodyRequest)

  if (!retornoEndpoint) {
    println "Erro ao processar boletos no período ${bodyPeriodo}"
  } else {
    println "Período ${bodyPeriodo} processado com sucesso!"
    println "  Total recebidos   : ${retornoEndpoint?.totalRecebidos}"
    println "  Total processados : ${retornoEndpoint?.totalProcessados}"
    println "  Total ignorados   : ${retornoEndpoint?.totalIgnorados}"
    println "  Total falhas      : ${retornoEndpoint?.totalFalhas}"

    retornoEndpoint?.resultadosPorBoleto?.each { resultado ->
      r = JSON.ler(resultado.toString())
      if (r.status != "PROCESSADO") {
        println "  Boleto ${r.idBoleto} [${r.status}]: ${r.mensagem}"
      }
    }
  }
}

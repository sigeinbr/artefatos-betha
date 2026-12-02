
/*

- Este componente visa Centralizar todas as funções utilizadas pelo Script de Integração CBM V2.

*/

//------------------------------fontes

fonteReceitas = Dados.tributos.v2.creditosTributarios.receitas;

//------------------------------funcoes

enviarBombeiros = { urlBase, destino, conteudo, metodo, p_token ->
  /*
#  Função padrão para realizar requisições à API do CBM.
#  Retorna um mapa.
*/
  urlServico = urlBase + "/" + destino;
  servico = Http.servico(urlServico)
          .cabecalho('Content-Type','application/json')

  if (p_token) {
    servico = Http.servico(urlServico)
            .cabecalho('Content-Type','application/json')
            .cabecalho('Authorization', "Bearer ${p_token}")
  }

  if (conteudo) {
    servico.aceitarTipoMidia(Http.JSON)
    resposta = servico.METODO(metodo, conteudo, Http.JSON);
  } else {
    resposta = servico.METODO(metodo, Http.JSON);
  }

  if(resposta.codigo() != 200){
    suspender 'Erro no envio do Bombeiro! Motivo: ' + resposta.conteudo()
  }

  sucesso = false;
  idLote = '';

  json = resposta.json();
  sucesso = resposta.sucesso();
  idLote = json.idLote;

  servico.close();
  return [
          json    : json,
          sucesso : sucesso,
          idLote  : idLote
  ];
}


getToken = { urlBaseBombeiros, urlAuth, bodyAuth ->
  /*
#  Essa função efetua uma requisição para coletar o Token.
#  Retorna o access_token como String, ou null em caso de falha.
*/
  responseToken = enviarBombeiros(urlBaseBombeiros, urlAuth, bodyAuth, 'POST', null)
  generatedToken = null
  if (responseToken.sucesso) {
    responseToken.json.each { k, v ->
      if (k == 'access_token') {
        generatedToken = v
      }
    }
  } else {
    println "Erro ao buscar Token. Verifique os parâmetros de autenticação: ${bodyAuth}"
  }
  return generatedToken
}


getCreditoTributario = {
  /*
# Função que retorna o ID do Crédito Tributário, da Receita e do Crédito Receita.
# Só vai funcionar se o Crédito Tributário criado seguir a Descrição Padrão: 'Integracao Bombeiros TCE'
*/
  filtroReceitas = "creditoTributario.descricao = 'Integracao Bombeiros TCE'"
  dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas, campos: "id, creditoTributario(id), idReceita, receita(id)", primeiro: true)
  return [
          idCreditoTributarioBombeiros : dadosReceitas.creditoTributario.id,
          idReceitaBombeiros           : dadosReceitas.receita.id,
          idCreditoReceitaBombeiros    : dadosReceitas.id
  ]
}


buscarBoletos = { urlBaseBombeiros, urlBoletosPagos, bodyPeriodo, tokenBombeiros ->
  /*
#  A função busca os boletos pagos no período e reformata em forma de mapa.
#  Retorna uma lista de mapas com todas as informações de cada boleto.
*/
  responseBoletos = enviarBombeiros(urlBaseBombeiros, urlBoletosPagos, bodyPeriodo, 'POST', tokenBombeiros)

  if (responseBoletos.sucesso) {
    return responseBoletos.json.flatten().collect { boleto ->
      [
              idBoleto           : boleto.id,
              dataCriacao        : boleto.data_criacao,
              dataVencimento     : boleto.data_vencimento,
              dataPagamento      : boleto.data_pagamento,
              dataCredito        : boleto.data_credito,
              numeroBoleto       : boleto.numero_boleto,
              valorCobrado       : boleto.valor_cobrado,
              valorDesconto      : boleto.valor_desconto,
              valorDocumento     : boleto.valor_documento,
              valorPago          : boleto.valor_pago,
              valorRecebido      : boleto.valor_recebido,
              cidade             : boleto.cidade,
              beneficiario       : [
                      cnpj      : boleto.beneficiario.cnpj,
                      nome      : boleto.beneficiario.nome,
                      cidade    : boleto.beneficiario.cidade,
                      banco     : boleto.beneficiario.banco,
                      agencia   : boleto.beneficiario.agencia,
                      conta     : boleto.beneficiario.conta,
                      convenio  : boleto.beneficiario.convenio,
                      endereco  : boleto.beneficiario.endereco
              ],
              pagador : [
                      cpfCnpj           : boleto.pagador?.cpf  ?: boleto.pagador?.cnpj,
                      nomeOuRazaoSocial : boleto.pagador?.nome ?: boleto.pagador?.razao_social,
                      endereco : [
                              logradouro  : boleto.pagador.endereco.logradouro,
                              numero      : boleto.pagador.endereco.numero,
                              complemento : boleto.pagador.endereco.complemento,
                              cep         : boleto.pagador.endereco.cep,
                              bairro      : boleto.pagador.endereco.bairro,
                              cidade      : boleto.pagador.endereco.cidade,
                              uf          : boleto.pagador.endereco.uf
                      ]
              ]
      ]
    }
  } else {
    println "responseBoletos -> " + responseBoletos
    println "Erro ao buscar Boletos no período especificado. ${bodyPeriodo}"
  }
}


atualizarPeriodo = { p_dataInicial, p_dataFinal ->
  /*
# Função retorna períodos com base no parâmetro.
# O intervalo entre os períodos é de 7 dias.
*/
  diaLimite = p_dataFinal.split("-")[2].toInteger()
  mesLimite = p_dataFinal.split("-")[1].toInteger()
  anoLimite = p_dataFinal.split("-")[0].toInteger()

  inicial = p_dataInicial.split("-").collect { it.toInteger() }
  limite  = [anoLimite, mesLimite, diaLimite]

  def adicionarDias = { ano, mes, dia, diasParaAdicionar ->
    diasNoMes = [31, (ano % 4 == 0 && (ano % 100 != 0 || ano % 400 == 0)) ? 29 : 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31]
    dia += diasParaAdicionar
    while (dia > diasNoMes[mes - 1]) {
      dia -= diasNoMes[mes - 1]
      mes += 1
      if (mes > 12) {
        mes = 1
        ano += 1
      }
    }
    return [ano, mes, dia]
  }

  def compararDatas = { data1, data2 ->
    if (data1[0] != data2[0]) return data1[0] <=> data2[0]
    if (data1[1] != data2[1]) return data1[1] <=> data2[1]
    return data1[2] <=> data2[2]
  }

  def periodos = []

  while (compararDatas(inicial, limite) <= 0) {
    potencialFinal = adicionarDias(inicial[0], inicial[1], inicial[2], 6)
    final_         = compararDatas(potencialFinal, limite) > 0 ? limite : potencialFinal

    atualInicial = inicial.collect { it.toString().padLeft(2, '0') }.join("-")
    atualFinal   = final_.collect { it.toString().padLeft(2, '0') }.join("-")
    periodos << [atualInicial, atualFinal]

    inicial = adicionarDias(inicial[0], inicial[1], inicial[2], 7)
  }

  return periodos
}


getFirstAndLastDayOfMonth = { int year, int month ->
  /*
# Função para calcular o Primeiro e Último dia do mês, com base no parâmetro de Data.
*/
  firstDay  = String.format("%04d-%02d-01", year, month)
  daysInMonth = [31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31]

  if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) {
    daysInMonth[1] = 29
  }

  lastDay = String.format("%04d-%02d-%02d", year, month, daysInMonth[month - 1])
  return [firstDay, lastDay]
}


Scripts.exportar(
        getToken                : getToken,
        getCreditoTributario    : getCreditoTributario,
        buscarBoletos           : buscarBoletos,
        getFirstAndLastDayOfMonth : getFirstAndLastDayOfMonth,
        atualizarPeriodo        : atualizarPeriodo
);

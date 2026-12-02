/*************************************************************************************************/
/*                 Script para enviar os dados para o portal do Gestor                           */ 
/*                   Componentes necessários para execução do script                             */
/*************************************************************************************************/
/* portalgestor.tabela                                                                           */
/* acrescimos                                                                                    */
/* enumerador                                                                                    */
/*************************************************************************************************/
/* Para executar este script, é necessário criar pelo menos um agendamento e informar            */
/* todos os parâmetros.                                                                          */
/*************************************************************************************************/
/* CONFIGURAÇÃO DA CHAVE DE INTEGRAÇÃO:                                                          */
/* > Acesse o sistema do tributos                                                                */
/* > Depois acesse: Utilitarios -> Gerenciador de Acessos -> Integrações -> +Integração          */
/* > Preencha corretamente:          															 */
/*    - Natureza: Integração através da ferramenta de scripts									 */
/*    - Sistema Origem: Tributos										                         */
/*    - Entidade Origem: Entidade que está usando						                         */
/* > Copie o IDENTIFICADOR que foi gerado												         */
/* > Depois acesse: Gerenciador de script -> Configurando > Variáveis de ambiente -> +ADICIONAR  */
/* > Preencha corretamente:          															 */
/*    - CHAVE: INTEGRACAO_PORTAL									 							 */
/*    - VALOR: Cole o IDENTIFICADOR que foi gerado na rotina anterior	                         */
/* > Basta salvar e usar o script normalmente agora											     */
/*************************************************************************************************/
/*                                    Parâmetros necessários                                     */
/*************************************************************************************************/
/* Nome: idsCreditosIptu               Tipo: Lista múltipla (Dinâmica)          Obrigatório: Sim */
/* Categoria da fonte: Lançamentos     Fonte: Listagem de créditos tributários                   */
/* Valor: id        Descrição: [abreviatura, descrição]         Filtro: [abreviatura, descrição] */
/*                                                                                               */
/* Nome: idsCreditosIss                Tipo: Lista múltipla (Dinâmica)          Obrigatório: Sim */
/* Categoria da fonte: Lançamentos     Fonte: Listagem de créditos tributários                   */
/* Valor: id        Descrição: [abreviatura, descrição]         Filtro: [abreviatura, descrição] */
/*                                                                                               */
/* Nome: idsCreditosAlvara             Tipo: Lista múltipla (Dinâmica)          Obrigatório: Sim */
/* Categoria da fonte: Lançamentos     Fonte: Listagem de créditos tributários                   */
/* Valor: id        Descrição: [abreviatura, descrição]         Filtro: [abreviatura, descrição] */
/*************************************************************************************************/


FONTE = Dados.tributos.v2;

URL_PROD = 'https://portaldogestor.betha.cloud/service-layer-portal-gestor/api/arrecadacao/'
URL_TEST = 'https://portaldogestor.test.betha.cloud/service-layer-portal-gestor/api/'
urlBaseSelecionada = URL_PROD

if(!Variavel.INTEGRACAO_PORTAL){
  Notificacao.nova('Deve ser criado a variável de ambiente com o nome "INTEGRACAO_PORTAL", contendo a chave de integração. Dentro do próprio script tem o passo-a-passo de como criar.')
  .para(usuario.id)
  .enviar()
  suspender 'Deve ser criado a variável de ambiente com o nome "INTEGRACAO_PORTAL", contendo a chave de integração. Dentro do próprio script tem o passo-a-passo de como criar.'
}

/*************************************************************************************************/
/*                                    Import dos componentes                                     */
/*************************************************************************************************/
componenteTabela = importar "portalgestor.tabela";
acrescimos = importar "acrescimos";
enumerador = importar "enumerador";

/*************************************************************************************************/
/*                                Variáveis e parâmetros globais                                 */
/*************************************************************************************************/
dataBase = Datas.hoje();
idsCreditosAlvara = parametros.idsCreditosAlvara?.selecionados?.join(',');
idsCreditosIss = parametros.idsCreditosIss?.selecionados?.join(',');
idsCreditosIptu = parametros.idsCreditosIptu?.selecionados?.join(',');
exercicio = parametros.exercicio?.valor ?: Datas.ano(dataBase);

imprimir 'Parâmetros:';
imprimir 'idsCreditosAlvara = ' + idsCreditosAlvara;
imprimir 'idsCreditosIss = ' + idsCreditosIss;
imprimir 'idsCreditosIptu = ' + idsCreditosIptu;
imprimir 'exercicio = ' + exercicio;

tabela = componenteTabela.buscarTabela();

/*************************************************************************************************/
/*                                        Funções globais                                        */
/*************************************************************************************************/
getServico = { url ->
  servico = Http.servico(urlBaseSelecionada + url)
  .chaveIntegracao(Variavel.INTEGRACAO_PORTAL)
  
  return servico
}

realizarPostOrPatch = { uriServico, content, idGerado = 0 ->
  servico = getServico(uriServico)
  resposta = ''
  idGerado = Numeros.numero(idGerado.toString())
  if (idGerado > 0) {
    content[content.keySet().last()]['idGerado'] = [ id: idGerado ]
    imprimir "PATCH " + uriServico + " " + idGerado;
    resposta = servico.PATCH(content, Http.JSON)
  } else {
    imprimir "POST " + uriServico;
    resposta = servico.POST(content, Http.JSON)
  }
  message = ''
  retorno = 0
  
  tentar {
    if (resposta.ehJson()) {
      responseJson = resposta.json()
      imprimir "Lote: $uriServico: " + responseJson
      message = responseJson?.message
      retorno = responseJson?.idLote
    } else {
      imprimir "Resposta $uriServico: " + resposta.conteudo()
      message = resposta.conteudo()
    }
  } tratar {
    imprimir 'Resposta $uriServico: ' + resposta.conteudo()
    message = resposta.conteudo()
  }
  if (!resposta.sucesso()) {
    suspender 'Erro no envio das informações para o portal do gestor!' + (message ? "\n$message" : '')
  }
  return retorno
}

processarRetorno = { uriServico, idLote, idGerado = 0 ->
  statusLote = 'N'
  retorno = idGerado

  percorrer(enquanto: {statusLote == 'N' || statusLote == 'M'}) {
    respostaGet = getServico("$uriServico/$idLote").GET()
    
    if (respostaGet.json()?.statusLote == 'N' || respostaGet.json()?.statusLote == 'M'){
      // AINDA NÃO FOI PROCESSADO
      imprimir "└───── lote ainda não processado..."
      esperar 15.segundo;
    } else {
      if (respostaGet.json()?.retorno?.status[0] != 'SUCESSO') {
        mensagem = respostaGet.json().retorno?.mensagem

        if (mensagem[0] == "Não existe um registro com esse ID neste database.") {
          imprimir "- Retorno: ${respostaGet.json()}"
          imprimir 'Não encontrou o registro para atualizar com o idGerado passado. Irá realizar um POST'
          retorno = -1
          statusLote = 'P'
        } else {
          imprimir "Erro: ${mensagem}"
          suspender "Erro: ${mensagem}"
        }
      } else {
        statusLote = 'P'
        imprimir "└───── lote processado [OK]"
        imprimir "- Retorno: ${respostaGet.json()}"
        if (idGerado == 0) {
          retorno = respostaGet.json()?.retorno?.idGerado[0].id
        }
      }
    }
  }
  
  return retorno;
}

enviarPortalGestor = { uriServico, content ->
  registroTabela = componenteTabela.buscarRegistro(tabela.codigoTabelaAuxiliar, uriServico, exercicio);
  idGerado = registroTabela?.campo6 ?: nulo
  idLote = '';
  
  // SE ENCONTRAR O REGISTRO, PEGA O IDGERADO E REALIZA UM PATCH
  if (idGerado) {
    idLote = realizarPostOrPatch(uriServico, content, idGerado)
    
    imprimir "PATCH -> Enviando lote ${idLote} / servico ${uriServico}"
    imprimir "ContentEnviado: ${content}"
    idGerado = processarRetorno(uriServico, idLote, idGerado)

    if (idGerado == -1) {
    	// REMOVENDO IDGERADO PARA ENVIAR UM POST QUANDO O RETORNO FOR DE REGISTRO NÃO ENCONTRADO PARA O DATABASE
      	content[content.keySet().last()].remove('idGerado')
      	idLote = realizarPostOrPatch(uriServico, content)
      	imprimir "POST -> Enviando lote ${idLote} / servico ${uriServico}"
      	imprimir "ContentEnviado: ${content}"
      	idGerado = processarRetorno(uriServico, idLote)
    }
    
    // MONTA O LAYOUT COM AS INFORMAÇÕES NOVAS PARA SALVAR NA TABELA AUXILIAR
    updated = [
      id: registroTabela.id,
      codigoTabelaAuxiliar: registroTabela.codigoTabelaAuxiliar,
      campo1: uriServico,
      campo2: exercicio,
      campo3: idLote,
      campo4: contextoExecucao.idProtocolo,
      campo5: Datas.hoje(),
      campo6: idGerado
    ];
    imprimir "└───── registros adicionados na tabela [OK]"
    return componenteTabela.atualizarRegistro(updated, idGerado)
    
  } else {
    
    // FAZ O ENVIO(POST) DA INFORMAÇÃO
    idLote = realizarPostOrPatch(uriServico, content)

    imprimir "POST -> Enviando lote ${idLote} / servico ${uriServico}"
    imprimir "ContentEnviado: ${content}"
    // PEGA O IDLOTE E CONSULTA PARA RETORNAR O ID GERADO
    idGerado = processarRetorno(uriServico, idLote)
    
    imprimir "└───── registros adicionados na tabela [OK]"
    return componenteTabela.criarRegistro(tabela.codigoTabelaAuxiliar, uriServico, exercicio, idLote, contextoExecucao.idProtocolo ,idGerado)
  }
}

debitoRealizado = { idsCreditos, notIn = false ->

  totalAberto = 0;
  totalDevidoQuitado = 0;
  totalQuitado = 0;

  valoresPorMes = [
    exercicio: exercicio
  ];

  idsCreditosFilter = notIn ? "idCredito not in ($idsCreditos)" : "idCredito in ($idsCreditos)";

  percorrer(de:1, ate:12) {
    anoMes = "$exercicio${indice < 10 ? '0' : ''}$indice";
    filtro = "ano = $exercicio and anoMesVencimento = '$anoMes' and $idsCreditosFilter";

    imprimir 'filtro ' + anoMes + ' ------------ ' + filtro;
    
    debitosAbertos = FONTE.debitos.busca(criterio: "$filtro and situacao in ('ABERTO', 'PARCELADA') and apenasUmaForma = true");
    debitosQuitados = FONTE.debitos.busca(criterio: "$filtro and situacao in ('PAGA', 'PAGA_PARCELAMENTO')");

    valorAberto = debitosAbertos.findAll { d -> enumerador.converter(d.porDiferenca).valor != 'SIM' }.sum { d -> d.vlLancado } ?: 0;
    valorDevidoQuitado = debitosQuitados.findAll { d -> enumerador.converter(d.porDiferenca).valor != 'SIM' }.sum { d -> d.vlLancado } ?: 0;
    valorQuitado = debitosQuitados.sum { d -> d.vlPagoTributo } ?: 0;

    valorPrevisto = valorAberto + valorDevidoQuitado;
    valoresPorMes["previsto$indice"] = valorPrevisto;
    valoresPorMes["realizado$indice"] = valorQuitado;
    valoresPorMes["percentual$indice"] = valorPrevisto == 0 ? 100 : Numeros.arredonda(valorQuitado / valorPrevisto * 100, 2);

    totalAberto += valorAberto;
    totalDevidoQuitado += valorDevidoQuitado;
    totalQuitado += valorQuitado;
  }

  filtro = "ano = $exercicio and (dtVencimento < '$exercicio-01-01' or dtVencimento > '$exercicio-12-31') and $idsCreditosFilter and apenasUmaForma = true"
  
  debitosAbertos = FONTE.debitos.busca(criterio: "$filtro and situacao in ('ABERTO')");
  debitosQuitados = FONTE.debitos.busca(criterio: "$filtro and situacao in ('PAGA')");

  totalAberto += debitosAbertos.findAll { d -> enumerador.converter(d.porDiferenca).valor != 'SIM' }.sum { d -> d.vlLancado } ?: 0;
  totalDevidoQuitado += debitosQuitados.findAll { d -> enumerador.converter(d.porDiferenca).valor != 'SIM' }.sum { d -> d.vlLancado } ?: 0;
  totalQuitado += debitosQuitados.sum { d -> d.vlPagoTributo } ?: 0;

  totalPrevisto = totalAberto + totalDevidoQuitado;

  percRealizado = totalPrevisto == 0 ? 100 : Numeros.arredonda(totalQuitado / totalPrevisto * 100, 2);

  valoresPorExercicio = [
    exercicio: exercicio,
    valorPrevisto: totalPrevisto,
    valorRealizado: totalQuitado,
    percPrevisto: 100,
    percRealizado: percRealizado
  ];

  return [
    mensal: valoresPorMes,
    exercicio: valoresPorExercicio
  ];

}

calculaAcrescimos = { tipo, calcParceladas, dados ->
  output = [];
  percorrer (dados) { dado ->
    valor = 0;
    
    se (tipo == "DEBITO" && dado.idsDebitos != nulo && !Caracteres.vazio(dado.idsDebitos)) {
      idsDebitos = calcParceladas ? dado.idsDebitosAbertos : dado.idsDebitos;
      se (idsDebitos != nulo && !Caracteres.vazio(idsDebitos)) {
        idsDebitos = idsDebitos.split(",").collect{idsDebitosAbertos -> idsDebitosAbertos}
        acrescimosDebitos = acrescimos.calcular('debitos', idsDebitos, dataBase);
        valor = acrescimosDebitos.sum {
          debito -> debito.valor - debito.desconto - debito.valorBeneficio + debito.correcao + debito.juro + debito.multa - 
            debito.valorBeneficioCorrecao - debito.valorBeneficioJuro - debito.valorBeneficioMulta
        };
      }
    }

    se (tipo == "DIVIDA" && dado.idsDividas != nulo && !Caracteres.vazio(dado.idsDividas)) {
      idsDividas = calcParceladas ? dado.idsDividasAbertos : dado.idsDividas;
      se (idsDividas != nulo && !Caracteres.vazio(idsDividas)) {
        idsDividas = idsDividas.split(",").collect{idsDividasAbertos -> idsDividasAbertos}
        acrescimosDividas = acrescimos.calcular('dividas', idsDividas, dataBase);
        valor = acrescimosDividas.sum { 
          divida -> divida.valor + divida.correcao + divida.juro + divida.multa - divida.valorRemissao - 
            divida.valorAnistiaTributo - divida.valorAnistiaCorrecao - divida.valorAnistiaJuro - divida.valorAnistiaMulta
        };
      }
    }

    se (calcParceladas) {
      idsDebitosDividas = tipo == "DEBITO" ? dado.idsDebitosParcelados : dado.idsDividasParcelados;
      if (idsDebitosDividas != nulo && !Caracteres.vazio(idsDebitosDividas)) {
        idsDebitosDividas = idsDebitosDividas.split(",").collect{idsDebitosDividas -> idsDebitosDividas}
        idsDebitosDividas.collate(25).each { lote ->
          valorProtestadas = 0;
          filtro = tipo == "DEBITO" ? "debito.id in (${lote.join(',')}) and debito.situacao = 'PARCELADA'" : "divida.id in (${lote.join(',')}) and divida.situacao = 'PARCELADA'";
          parcReceitasProtestadas = FONTE.parcelamentos.receitas.busca(criterio: filtro);
          parcReceitasProtestadas.each { p -> 
          valorProtestadas += (p.valorSaldoTributo + p.valorSaldoCorrecao + p.valorSaldoJuro + p.valorSaldoMulta) -
            (p.valorSaldoDescontoTributo + p.valorSaldoDescontoCorrecao + p.valorSaldoDescontoJuro + p.valorSaldoDescontoMulta)
          }
          se(valor != nulo){
            valor += valorProtestadas;
          }
        }
      }
    }

    se (valor == nulo) {
      valor = 0;
    }
    
    linha = [
        idContribuinte: dado.contribuinte.codigo,
        nomeContribuinte: dado.contribuinte.nome,
        valor: valor,
    ];

    output << linha;  
  }

  return output.sort{it -> it.valor}.reverse();
}

nomeValorJson = { nomeObjeto, dados ->
  mapaDebitos = [:]
  percorrer(dados) { d ->
    chave = d.idPessoa;
    
    if(!mapaDebitos[chave]){
      mapaDebitos[chave] = ["nome":d.nomeContribuinte, "valor":d.valorDebitos]
    } else {
      mapaDebitos[chave].valor += d.valorDebitos
    }
  }
  
  content = [
    exercicio: exercicio
  ]
  
  indexInicio = 0;
  mapaDebitos.sort { a, b -> b.value.valor <=> a.value.valor }  
  mapaDebitos.take(10).each{ k ,v ->
    
    indexInicio++;
    content['nome' + indexInicio.toString()] = v['nome'] ?: ''
    content['valor' + indexInicio.toString()] = v['valor'] ?: 0
  }
  
  // Adicionar nomes "SEM CONTRIBUINTE" e valores zero para completar 10 registros
  while (indexInicio < 10) {
    indexInicio++;
    content['nome' + indexInicio.toString()] = 'SEM CONTRIBUINTE'
    content['valor' + indexInicio.toString()] = 0
  }
  
  json = [
    idIntegracao: contextoExecucao.idProtocolo,
  ]
  
  json[nomeObjeto] = content
  
  imprimir 'reqContent' + json
  return json
}

nomeValorJsonDivida = { nomeObjeto, dados ->
  mapaDividas = [:]
  percorrer(dados) { d ->
    chave = d.contribuinte.id;
    
    if(!mapaDividas[chave]){
      mapaDividas[chave] = ["nome":d.contribuinte.nome, "valor":d.valorDividas]
    } else {
      mapaDividas[chave].valor += d.valorDividas
    }
  }
  
  content = [
    exercicio: exercicio
  ]
  
  indexInicio = 0;
  mapaDividas.sort { a, b -> b.value.valor <=> a.value.valor }  
  mapaDividas.take(10).each{ k ,v ->
    
    indexInicio++;
    content['nome' + indexInicio.toString()] = v['nome'] ?: ''
    content['valor' + indexInicio.toString()] = v['valor'] ?: 0
  }
  
  // Adicionar nomes "SEM CONTRIBUINTE" e valores zero para completar 10 registros
  while (indexInicio < 10) {
    indexInicio++;
    content['nome' + indexInicio.toString()] = 'SEM CONTRIBUINTE'
    content['valor' + indexInicio.toString()] = 0
  }
  
  json = [
    idIntegracao: contextoExecucao.idProtocolo,
  ]
  
  json[nomeObjeto] = content
  
  imprimir 'reqContent' + json
  return json
}

/*************************************************************************************************/
/*                                     Validação de Dados                                        */
/*************************************************************************************************/
validar_dados_errados = {
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        0 - Validando dados                                                     ¦";
  imprimir "+--------------------------------------------------------------------------------+";
  
  componenteTabela.validarDados(exercicio, tabela.codigoTabelaAuxiliar);
}

/*************************************************************************************************/
/*                                     Funções específicas                                       */
/*************************************************************************************************/

powerNumbers1 = {
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        1 - Power Numbers                                                       ¦";
  imprimir "+--------------------------------------------------------------------------------+";

  qtdImoveis = FONTE.imoveis.metadados(criterio: 'situacao = "ATIVADO"', primeiro: true);
  qtdEconomicos = FONTE.economicos.metadados(
    criterio: 'situacao not in ("BAIXADO","SUSPENSO","CANCELADO")', primeiro: true);
  
  contentPowerNumbers = [
    idIntegracao: contextoExecucao.idProtocolo,
    powerNumbersArrecadacao: [
      exercicio: exercicio,
      imoveis: qtdImoveis?.quantidade ?: 0,
      empresas: qtdEconomicos.quantidade ?: 0
    ]
  ];

  imprimir "powernumbers=" + contentPowerNumbers;

  enviarPortalGestor("powernumbers", contentPowerNumbers);
}

alvaraRealizado2_alvaraRealizadoPeriodo3 = {
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        2 - Alvara Realizado                                                    ¦";
  imprimir "¦        3 - Alvara Realizado Periodo                                            ¦";
  imprimir "¦        Serão enviados pelo Contábil                                            ¦";
  imprimir "+--------------------------------------------------------------------------------+";
}

iptuRealizado4_iptuRealizadoPeriodo5 = {
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        4 - Iptu Realizado                                                      ¦";
  imprimir "¦        5 - Iptu Realizado Periodo                                              ¦";
  imprimir "¦        Serão enviados pelo Contábil                                            ¦";
  imprimir "+--------------------------------------------------------------------------------+";
}

issRealizado6_issRealizadoPeriodo7 = {
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        6 - Iss Realizado                                                       ¦";
  imprimir "¦        7 - Iss Realizado Periodo                                               ¦";
  imprimir "¦        Serão enviados pelo Contábil                                            ¦";
  imprimir "+--------------------------------------------------------------------------------+";
}

outrosRealizado8_outrosRealizadoPeriodo9 = {
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        8 - Outros Realizado                                                    ¦";
  imprimir "¦        9 - Outros Realizado Periodo                                            ¦";
  imprimir "¦        Serão enviados pelo Contábil                                            ¦";
  imprimir "+--------------------------------------------------------------------------------+";
}

empresasAlvara10 = {
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        10 - Empresas Alvará                                                    ¦";
  imprimir "+--------------------------------------------------------------------------------+";

  filtro = "ano = ${exercicio} and tipoPessoa = 'JURIDICA' and creditoTributario.id in ($idsCreditosAlvara)"
  dados = FONTE.portalgestor.debitos.busca(criterio: filtro).collect { item -> item }
  //dadosCalculados = calculaAcrescimos("DEBITO", true, dados)
  content = nomeValorJson("empresasAlvara", dados)
  enviarPortalGestor("empresasalvara", content);
  imprimir "empresasAlvará=" + content;
}

empresasIptu11 = {
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        11 - Empresas Iptu                                                      ¦";
  imprimir "+--------------------------------------------------------------------------------+";

  filtro = "ano = ${exercicio} and tipoPessoa = 'JURIDICA' and creditoTributario.id in ($idsCreditosIptu)"
  dados = FONTE.portalgestor.debitos.busca(criterio: filtro).collect { item -> item }
  //dadosCalculados = calculaAcrescimos("DEBITO", true, dados)
  content = nomeValorJson("empresasIptu", dados)
  enviarPortalGestor("empresasiptu", content);
  imprimir "empresasIptu=" + content;
}

empresasIss12 = {
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        12 - Empresas ISS                                                       ¦";
  imprimir "+--------------------------------------------------------------------------------+";

  filtro = "ano = ${exercicio} and tipoPessoa = 'JURIDICA' and creditoTributario.id in ($idsCreditosIss)"
  dados = FONTE.portalgestor.debitos.busca(criterio: filtro).collect { item -> item }
  //dadosCalculados = calculaAcrescimos("DEBITO", true, dados)
  content = nomeValorJson("empresasIss", dados)
  enviarPortalGestor("empresasiss", content);
  imprimir "empresasIss=" + content;
}

empresasOutros13 = {
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        13 - Empresas Outros                                                    ¦";
  imprimir "+--------------------------------------------------------------------------------+";

  idsCreditosFilter = [idsCreditosAlvara, idsCreditosIss, idsCreditosIptu].findAll { it && !it.vazio() }.join(',') ?: '0';

  filtro = "ano = ${exercicio} and tipoPessoa = 'JURIDICA' and creditoTributario.id not in ($idsCreditosFilter)"
  dados = FONTE.portalgestor.debitos.busca(criterio: filtro).collect { item -> item }
  //dadosCalculados = calculaAcrescimos("DEBITO", true, dados)
  content = nomeValorJson("empresasOutros", dados)
  enviarPortalGestor("empresasoutros", content);
  imprimir "empresasoutros=" + content;
}

dividaProtestadaNaoProtestada14_dividaValorAcumulado15 = {
  imprimir '                                                                                  '
  imprimir '+--------------------------------------------------------------------------------+'
  imprimir '¦        14 - Divida Protestada Nao Protestada                                   ¦'
  imprimir '+--------------------------------------------------------------------------------+'
  
  totalProtestadas = 0
  totalNaoProtestadas = 0
  totalAcumulado = [ exercicio: exercicio ]
  totalPorCredito = [:]
  
  percorrer(de:1, ate:12) { indice ->
    anoMes = "$exercicio${indice < 10 ? '0' : ''}$indice"
    anoMesFilter = "anoMesVencimento = '$anoMes'"
    if (indice == 1) {
      anoMesFilter += " or dataVencimento < '$exercicio-01-01'"
    }
    
    dividasProtestadas = FONTE.dividas.saldoDividasAgrupadas.busca(criterio: "protestada = 'SIM' and situacao = 'ABERTO' and ($anoMesFilter)")
    .groupBy { it.creditoTributario.abreviatura};

    dividasProtestadas.each { key, values ->
      values.each {r->
        totalProtestadas = totalProtestadas + (r.valorSaldo);
        totalPorCredito[key] = (totalPorCredito[key] ?: 0) + (r.valorSaldo);
      }
    };
    dividasProtestadas = [];

    dividasNaoProtestadas = FONTE.dividas.saldoDividasAgrupadas.busca(criterio: "protestada = 'NAO' and situacao = 'ABERTO' and ($anoMesFilter)")
    .groupBy { it.creditoTributario.abreviatura};

    dividasNaoProtestadas.each { key, values ->
      values.each {r->
        totalNaoProtestadas = totalNaoProtestadas + (r.valorSaldo);
        totalPorCredito[key] = (totalPorCredito[key] ?: 0) + (r.valorSaldo);
      }
    };
    dividasNaoProtestadas = []
    
    anoMes = "$exercicio${indice < 10 ? '0' : ''}$indice"
    anoMesFilter = "anoMesVencimento = '$anoMes'"
    if (indice == 1) {
      anoMesFilter += " or dataVencimento < '$exercicio-01-01'"
    }
    
    dividasParcProtestadas = FONTE.dividas.busca(
      criterio: "protestada = 'SIM' and situacao = 'PARCELADA' and ($anoMesFilter)",
      campos: 'id, creditoTributario(id, abreviatura)'
    ).groupBy { it.creditoTributario.abreviatura };
      
      dividasParcProtestadas.each { key, values ->
        values.collate(25).each { lote ->
          valorLote = 0
          parcReceitas = FONTE.parcelamentos.receitas.busca(criterio: "divida.id in (${lote.id.join(',')})")
          parcReceitas.each { p ->
            valorLote += ((p.valorSaldoTributo ?: 0) + (p.valorSaldoCorrecao ?: 0) + (p.valorSaldoJuro ?: 0) + (p.valorSaldoMulta ?: 0)) -
              ((p.valorSaldoDescontoTributo ?: 0) + (p.valorSaldoDescontoCorrecao ?: 0) + (p.valorSaldoDescontoJuro ?: 0) + (p.valorSaldoDescontoMulta ?: 0))
          };
            totalProtestadas += valorLote
          totalPorCredito[key] = (totalPorCredito[key] ?: 0) + valorLote
        };
    }

    dividasParcNaoProtestadas = FONTE.dividas.busca(
      criterio: "protestada = 'NAO' and situacao = 'PARCELADA' and ($anoMesFilter)",
      campos: 'id, creditoTributario(id, abreviatura)'
    ).groupBy { it.creditoTributario.abreviatura };
      
      dividasParcNaoProtestadas.each { key, values ->
        values.collate(25).each { lote ->
          valorLote = 0
          parcReceitas = FONTE.parcelamentos.receitas.busca(criterio: "divida.id in (${lote.id.join(',')})")
          parcReceitas.each { p ->
            valorLote += ((p.valorSaldoTributo ?: 0) + (p.valorSaldoCorrecao ?: 0) + (p.valorSaldoJuro ?: 0) + (p.valorSaldoMulta ?: 0)) -
              ((p.valorSaldoDescontoTributo ?: 0) + (p.valorSaldoDescontoCorrecao ?: 0) + (p.valorSaldoDescontoJuro ?: 0) + (p.valorSaldoDescontoMulta ?: 0))
          };
            totalNaoProtestadas += valorLote
          totalPorCredito[key] = (totalPorCredito[key] ?: 0) + valorLote
        };
          }
    
    totalAcumulado["valor$indice"] = (totalProtestadas + totalNaoProtestadas)
  }
  
  contentDividaProtestadaNaoProtestada = [
    idIntegracao: contextoExecucao.idProtocolo,
    dividaProtestadaNaoProtestada: [
      exercicio: exercicio,
      protestada: Numeros.arredonda(totalProtestadas, 2),
      naoProtestada: Numeros.arredonda(totalNaoProtestadas, 2),
      total: Numeros.arredonda(totalProtestadas + totalNaoProtestadas, 2)
    ]
  ]
  
  imprimir 'dividaprotestadanaoprotestada=' + contentDividaProtestadaNaoProtestada
  
  enviarPortalGestor('dividaprotestadanaoprotestada', contentDividaProtestadaNaoProtestada)
  
  imprimir '                                                                                  '
  imprimir '+--------------------------------------------------------------------------------+'
  imprimir '¦        15 - Divida Valor Acumulado                                             ¦'
  imprimir '+--------------------------------------------------------------------------------+'
  
  contentDividaValorAcumulado = [
    idIntegracao: contextoExecucao.idProtocolo,
    dividaValorAcumulado: totalAcumulado
  ]
  
  imprimir 'dividavaloracumulado=' + contentDividaValorAcumulado
  
  enviarPortalGestor('dividavaloracumulado', contentDividaValorAcumulado)
  
  return totalPorCredito
}

tributosPendentesPagamentos18 = { totalArg ->
  imprimir '                                                                                  '
  imprimir '+--------------------------------------------------------------------------------+'
  imprimir '¦        18 - Tributos Pendentes Pagamentos                                      ¦'
  imprimir '+--------------------------------------------------------------------------------+'

  totalPorCredito = totalArg ?: [:]
  
  filtro = "ano = $exercicio"

  debitosAbertosNaoVencidos = FONTE.portalgestor.debitosAgrupados.busca(criterio: "$filtro")
  debitosAbertosNaoVencidos.groupBy { it.creditoTributario.abreviatura }.each { key, values ->
    valorDebitos = values.sum { d -> (d.valorDebitos ?: 0)};
      totalPorCredito[key] = (totalPorCredito[key] ?: 0) + valorDebitos
  }

  devidoPorCreditoOrdenado = totalPorCredito.sort { a, b -> b.value <=> a.value }
  
  tributosPendentesPagamentos = [:]
  
  tributosPendentesPagamentos['exercicio'] = exercicio
  
  totalGeral = 0
  
  devidoPorCreditoOrdenado.eachWithIndex { entry, i ->
    if (i < 10) {
      tributosPendentesPagamentos['nome' + (i + 1)] = entry.key
      tributosPendentesPagamentos['valor' + (i + 1)] = entry.value
      totalGeral += entry.value
    } else {
      tributosPendentesPagamentos['valorOutros'] = (tributosPendentesPagamentos['valorOutros'] ?: 0) + entry.value
      totalGeral += entry.value
    }
  }
  
  tributosPendentesPagamentos['valorOutros'] = tributosPendentesPagamentos.get('valorOutros', 0)
  
  while (tributosPendentesPagamentos.size() < 22) {
    int currentSize = (tributosPendentesPagamentos.size() - 1) / 2
    tributosPendentesPagamentos['nome' + (currentSize + 1)] = 'SEM INFORMAÇÃO'
    tributosPendentesPagamentos['valor' + (currentSize + 1)] = 0
  }
  
  tributosPendentesPagamentos['total'] = totalGeral
  
  contentTributosPendentesPagamentos = [
    idIntegracao: contextoExecucao.idProtocolo,
    tributosPendentesPagamento: tributosPendentesPagamentos
  ]
  
  imprimir contentTributosPendentesPagamentos
  
  enviarPortalGestor('tributospendentespagamento', contentTributosPendentesPagamentos)
}

maioresValoresDividas16 = {
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        16 - Maiores Valores Dívidas                                            ¦";
  imprimir "+--------------------------------------------------------------------------------+";

  filtro = "contribuinte.tipoPessoa = 'JURIDICA' and dataVencimento < ${Datas.formatar(dataBase, 'yyyy-MM-dd')} and situacao in ('ABERTO', 'PARCELADA')"
  dados = FONTE.maioresdevedores.dividas.busca(criterio: filtro).collect { item -> item }
  //dadosCalculados = calculaAcrescimos("DIVIDA", true, dados)
  content = nomeValorJsonDivida("maioresValoresDivida", dados)
  enviarPortalGestor("maioresvaloresdivida", content);
  imprimir "maioresValoresDívidas=" + content;
}

maioresValoresProtestados17 = {
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        17 - Maiores Valores Protestados                                        ¦";
  imprimir "+--------------------------------------------------------------------------------+";

  filtro = "contribuinte.tipoPessoa = 'JURIDICA' and dataVencimento < ${Datas.formatar(dataBase, 'yyyy-MM-dd')} and situacao in ('ABERTO', 'PARCELADA') and protestado = 'SIM'"
  dados = FONTE.maioresdevedores.dividas.busca(criterio: filtro).collect { item -> item }
  //dadosCalculados = calculaAcrescimos("DIVIDA", true, dados)
  content = nomeValorJsonDivida("maioresValoresProtestados", dados)
  enviarPortalGestor("maioresvaloresprotestados", content);

  imprimir "maioresValoresProtestados=" + content;
}

/*************************************************************************************************/
/*                                    CHAMADA DOS SCRIPTS                                        */
/*************************************************************************************************/
validar_dados_errados()

powerNumbers1();
alvaraRealizado2_alvaraRealizadoPeriodo3();
iptuRealizado4_iptuRealizadoPeriodo5();
issRealizado6_issRealizadoPeriodo7();
outrosRealizado8_outrosRealizadoPeriodo9();
totalDividaPorCredito = dividaProtestadaNaoProtestada14_dividaValorAcumulado15();
tributosPendentesPagamentos18(totalDividaPorCredito);
empresasAlvara10();
maioresValoresDividas16();
maioresValoresProtestados17();
empresasIptu11();
empresasIss12();
empresasOutros13();

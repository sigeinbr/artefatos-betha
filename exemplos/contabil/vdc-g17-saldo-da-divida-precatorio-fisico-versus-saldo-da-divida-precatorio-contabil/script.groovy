try{
  def utils = importar("utilitarios_contabil_cloud");
  def script = importar "vdc.script";
  def numeros = importar "vdc.numeros";
  def params = script.resolver(parametros);

  def inconsistencias = [];
  def mapDados = [:];
  
  def mDivPrecat = [:]

  def div_precatorio = '2019015901BADESC'

  //!@CON-145338 - Tipos de registro da movimentação diária cujo valor reconhecido (acréscimo) deve compor o saldo físico
  //! também para dívidas do tipo EMPRESTIMO / DIVIDA_MOBILIARIA / ARO. Antes considerava apenas juros ("JUR"),
  //! ignorando o acréscimo de encargos, enquanto o cancelamento de encargos era subtraído, gerando saldo físico negativo.
  def tiposRegistroReconhecidoAcrescimo = ["JUR","ENC"]

  def config = [
    "exercicio": params.exercicio,
    "entidadeId": params.entidadeId,
    "configuracaoPlanoContasId": params.planoContasId,
    "dataInicial": params.dataInicial,
    "dataFinal": params.dataFinal
  ];
  
  def getTipoDocumento = { tipo ->
    switch(tipo){
      case ["PRECATORIO","DIVIDA","RECONHECIMENTO_PRINCIPAL"]: tipo = "Reconhecimento de principal"; break;
      case ["RECONHECIMENTO_JUROS","INCORPORACAO_JUROS","INCORPORACAO_JUROS_DIVIDA"]: tipo = "Reconhecimento de juros"; break;
      case ["RECONHECIMENTO_ENCARGOS","INCORPORACAO_ENCARGOS","INCORPORACAO_ENCARGOS_DIVIDA"]: tipo = "Reconhecimento de encargos"; break;
      case ["ACRESCIMO","ACRESCIMO_DIVIDA","ACRESCIMO_PRECATORIO"]: tipo = "Acréscimo"; break;
      case "ACRESCIMO_PRINCIPAL": tipo = "Acréscimo do principal"; break;
      case ["CANCELAMENTO_DIVIDA","CANCELAMENTO_PRECATORIO","CANCELAMENTO_PRINCIPAL","CANCELAMENTO_PRINCIPAL_DIVIDA"]: tipo = "Cancelamento de principal"; break;
      case ["CANCELAMENTO_JUROS","CANCELAMENTO_JUROS_DIVIDA"]: tipo = "Cancelamento de juros"; break;
      case ["CANCELAMENTO_ENCARGOS","CANCELAMENTO_ENCARGOS_DIVIDA"]: tipo = "Cancelamento de encargos"; break;
      case "LIQUIDACAO": tipo = "Liquidação"; break;
      case "ANULACAO_LIQUIDACAO": tipo = "Anulação de liquidação"; break;
      case "RETENCAO_LIQUIDACAO": tipo = "Retenção de liquidação"; break;
      case "ANULACAO_RETENCAO_LIQUIDACAO": tipo = "Anulação de retenção de liquidação"; break;
      case "PAGAMENTO": tipo = "Pagamento"; break;
      case "ANULACAO_PAGAMENTO": tipo = "Anulação de pagamento"; break;
      case "ARRECADACAO": tipo = "Arrecadação"; break;
      case "ARRECADACAO_ORCAMENTARIA": tipo = "Arrecadação orçamentária"; break;
      case "ARRECADACAO_EXTRA": tipo = "Arrecadação extra"; break;
      case "ANULACAO_ARRECADACAO": tipo = "Anulação de arrecadação"; break;
      case "ANULACAO_ARRECADACAO_ORCAMENTARIA": tipo = "Anulação de arrecadação orçamentária"; break;
      case "ANULACAO_ARRECADACAO_EXTRA": tipo = "Anulação de arrecadação extra"; break;
      case "DEVOLUCAO_RECEITA": tipo = "Devolução da Receita"; break;
      case "LANCAMENTO_CONTABIL": tipo = "Lançamento Contábil"; break;
      case "SALDO_INICIAL": tipo = "Saldo Inicial"; break;
      case ["EMPENHO","EMPENHO_PRINCIPAL","EMPENHO_JUROS","EMPENHO_ENCARGOS"]: tipo = "Empenho"; break;
      case "ANULACAO_EMPENHO": tipo = "Anulação de Empenho"; break;
    }

    return tipo;
  }

  def getCancelamentosDividas = { isMicro ->
    //!@CON-121468 - retirado a pedido do allan, vamos pegar pela movimentação da dívida o cancelamento e não mais pelo cadastral, 
    //! isso porque dentro do cancelamento da movimentação também é considerado anulação de liquidações    
  }
  
  def getCancelamentosPrecatorios = { isMicro ->
    //!@CON-121468 - retirado a pedido do allan, vamos pegar pela movimentação da dívida o cancelamento e não mais pelo cadastral, 
    //! isso porque dentro do cancelamento da movimentação também é considerado anulação de liquidações   
  }
  
  //-----------------------
  
  //* saldos contabeis
  def camposBalanceteDinamicoContaCorrente = "saldoAtual, contasCorrentes(saldoAtual, contaCorrente(lote, descricao, componentes(propriedade, valor))), conta.tipo";
  def fonteBalanceteDinamicoContaCorrente = Dados.contabilidade.v1.balanceteDinamicoContaCorrente.busca(campos: camposBalanceteDinamicoContaCorrente,
                                                                                                        criterio: "conta.mascara like '2*'",
                                                                                                        parametros: config);
  for(items in fonteBalanceteDinamicoContaCorrente) { 
    for(cc in items.contasCorrentes.findAll{it.contaCorrente.lote in ["SIM-AM","Gerencial"]}){
      if(cc.contaCorrente.componentes.find{it.propriedade in ["Dívida/Precatório","Núm. contrato/precatório"]}){
        chave = [numero: cc.contaCorrente.componentes.find{it.propriedade in ["Dívida/Precatório","Núm. contrato/precatório"]}.valor];
        // if(chave.numero != div_precatorio){
        //   continue
        // }
        // println "Conta Corrente (macro): ${JSON.escrever(cc)}"
        if(!mapDados[chave]){
          mapDados[chave] = [
            vlSaldoContabil: (items.conta.tipo == "C" ? cc.saldoAtual : (cc.saldoAtual *-1)),
            vlSaldoFisico: 0.0,
            vlSaldoFisicoAnt: 0.0
          ]
        }else{
          mapDados[chave] << [
            vlSaldoContabil: (items.conta.tipo == "C" ? mapDados[chave].vlSaldoContabil + cc.saldoAtual : mapDados[chave].vlSaldoContabil - cc.saldoAtual)
          ]
        }
      }
    }
  }
  
  //!@CORREÇÃO CON-134799 - Calcular saldo físico em 31/12 do exercício anterior
  //* Primeiro passo: calcular o saldo acumulado até 31/12 do exercício anterior
  def mapSaldoFisico31Dez = [:]
  
  //* saldo fisico
  def fonteMovimentacaoDivida = Dados.contabilidade.v1.movimentacaoDividaDiaria;
  def camposMovimentacaoDivida = "exercicio.ano, tipoRegistro, divida(id,numero), precatorio(id,numero), valorArrecadadoOrc, valorArrecadadoExt, valorReconhecido, valorIncorporado, valorPago, valorCancelado, divida.tipo.tipo";
  def filtroMovimentacaoDivida = "((exercicio.ano = $params.exercicio and dataMovimentacao <= $params.dataFinal) or (exercicio.ano < $params.exercicio)) and entidade.id = $params.entidadeId";
  
  dadosMovimentacaoDivida = fonteMovimentacaoDivida.busca(criterio: filtroMovimentacaoDivida,
                                                          campos: camposMovimentacaoDivida);
  
  for(item in dadosMovimentacaoDivida) { 
    valorArrecadadoOrc = item.divida.tipo.tipo in ["EMPRESTIMO","DIVIDA_MOBILIARIA","ARO"] ? item.valorArrecadadoOrc : 0.0;
    valorArrecadadoExt = item.divida.tipo.tipo in ["EMPRESTIMO","DIVIDA_MOBILIARIA","ARO"] ? item.valorArrecadadoExt : 0.0;
    //valorReconhecido = item.divida.tipo.tipo in ["EMPRESTIMO","DIVIDA_MOBILIARIA","ARO"] == false ? item.valorReconhecido : 0.0;
    //!@CON-145338 - considerar também o reconhecimento/acréscimo de encargos (antes somente juros - "JUR")
    if(item.tipoRegistro in tiposRegistroReconhecidoAcrescimo){
        valorReconhecido = item.valorReconhecido
    }else{
        valorReconhecido = item.divida.tipo.tipo in ["EMPRESTIMO","DIVIDA_MOBILIARIA","ARO"] == false ? item.valorReconhecido : 0.0;
    }
    
    
    valor = valorArrecadadoOrc + valorArrecadadoExt + valorReconhecido + item.valorIncorporado - item.valorPago - item.valorCancelado;
    
    chave = [numero: (item.divida?.numero?:item.precatorio.numero).trim()];
    
    def valores = [
        tipoRegistro : item.tipoRegistro ,
        valorArrecadadoOrc : valorArrecadadoOrc ,
        valorArrecadadoExt : valorArrecadadoExt ,
        valorReconhecido : valorReconhecido ,
        valorIncorporado : item.valorIncorporado ,
        valorPago : item.valorPago ,
        valorCancelado: item.valorCancelado
    ]

    // if(chave.numero != div_precatorio){
    //   continue
    // }
    // println "Mov dívida (macro): ${JSON.escrever(item+[dados: valores])}"

    if(!mapDados[chave]){
      mapDados[chave] = [
        vlSaldoContabil: 0.0,
        vlSaldoFisico: valor,
        vlSaldoFisicoAnt: item.exercicio.ano < params.exercicio ? valor : 0.0
      ]
    }else{
      mapDados[chave] << [
        vlSaldoFisico: mapDados[chave].vlSaldoFisico + valor,
        vlSaldoFisicoAnt: mapDados[chave].vlSaldoFisicoAnt + (item.exercicio.ano < params.exercicio ? valor : 0.0) 
      ]
    }
    
    //!@CORREÇÃO CON-134799 - Acumular saldo até 31/12 do exercício anterior
    if(item.exercicio.ano < params.exercicio){
      def numero = (item.divida?.numero?:item.precatorio.numero).trim()
      if(!mapSaldoFisico31Dez[numero]){
        mapSaldoFisico31Dez[numero] = valor
      }else{
        mapSaldoFisico31Dez[numero] += valor
      }
    }
  }
  
  isMicro = false;
  getCancelamentosDividas(isMicro);
  getCancelamentosPrecatorios(isMicro);
  
  //!@CON-145338 - corrigida a inversão dos nomes (físico recebia a soma contábil e vice-versa)
  vlSaldoFisico = mapDados?.collect{it.value.vlSaldoFisico}?.sum()?:0;
  vlSaldoContabil = mapDados?.collect{it.value.vlSaldoContabil}?.sum()?:0;
  
  println "vlSaldoFisico : $vlSaldoFisico"
  println "vlSaldoContabil: $vlSaldoContabil"

  if(vlSaldoFisico.abs() != vlSaldoContabil.abs()){
    println "### Entrei nas diferenças ###"
    def configContaCorrenteRegistroContabil = [exercicio: params.exercicio,
                                               entidadeId: params.entidadeId,
                                               configuracaoPlanoContasId: params.planoContasId];
    
    def filtroContaCorrenteRegistroContabil = "conta.mascara like '2*' and data >= $params.dataInicial and data <= $params.dataFinal and lote in ('SIM-AM','Gerencial') and componentes.propriedade in ('Dívida/Precatório','Núm. contrato/precatório')";
    
    def dadosContaCorrenteRegistroContabil = Dados.contabilidade.v1.contaCorrenteRegistroContabil.busca(criterio: filtroContaCorrenteRegistroContabil,
                                                                                                        campos: "tipo, documento(tipo,documentoOrigemId), valor, data, componentes(propriedade,valor)",
                                                                                                        parametros: configContaCorrenteRegistroContabil);
    
    for(rg in dadosContaCorrenteRegistroContabil){
      
      isSaldoInicial = rg.documento.tipo == "SALDO_INICIAL";
      numero = rg.componentes.find{it.propriedade in ["Dívida/Precatório","Núm. contrato/precatório"]}.valor.trim();
      
      chave = [numero: numero, 
               tipoRegistro: getTipoDocumento(rg.documento.tipo),
               data: isSaldoInicial ? "01/01/$params.exercicio" : rg.data.format('dd/MM/yyyy')];

      // if(chave.numero != div_precatorio){
      //   continue
      // }
      // println "Registro contábil (micro): ${JSON.escrever(rg)}"
      
      //!@CORREÇÃO CON-134799 - Usar o saldo calculado em 31/12 do exercício anterior
      def saldoFisico31Dez = isSaldoInicial ? (mapSaldoFisico31Dez[numero] ?: 0.0) : 0.0
      
      if(!mapDados[chave]){
        mapDados[chave] = [
          movtoFisica: saldoFisico31Dez,
          movtoContabil: (rg.tipo == "C" ? rg.valor : (rg.valor * -1))
        ]
      }else{
        mapDados[chave] << [
          movtoFisica: saldoFisico31Dez,
          movtoContabil: mapDados[chave].movtoContabil + (rg.tipo == "C" ? rg.valor : (rg.valor * -1))
        ]
      }
    }
    
    def camposMovimentacaoDividaPrecatorio = "exercicio.ano, id, tipo, data, valor, dividaReconhecida, divida(id, numero, tipo(tipo)), precatorio(id, numero), acrescimento";
    def filtroMovimentacaoDividaPrecatorio = "exercicio.ano = $params.exercicio and data <= $params.dataFinal and entidade.id = $params.entidadeId";
    //!@CORREÇÃO CON-134799 - Buscar APENAS movimentações do exercício atual (não anteriores)
    //!@CON-XXX alinhado com o allan, retirei do not in este tipo 'RECONHECIMENTO'
    filtroMovimentacaoDividaPrecatorio += " and tipo not in ('EMPENHO','EMPENHO_PRINCIPAL','EMPENHO_JUROS','EMPENHO_ENCARGOS','COMPLEMENTO_EMPENHO','COMPLEMENTO_EMPENHO_PRINCIPAL','COMPLEMENTO_EMPENHO_JUROS','COMPLEMENTO_EMPENHO_ENCARGOS','ANULACAO_EMPENHO','ANULACAO_EMPENHO_PRINCIPAL','ANULACAO_EMPENHO_JUROS','ANULACAO_EMPENHO_ENCARGOS','EM_LIQUIDACAO','ANULACAO_EM_LIQUIDACAO','CANCELAMENTO','CANCELAMENTO_PRINCIPAL','CANCELAMENTO_JUROS','CANCELAMENTO_ENCARGOS','ARRECADACAO','ANULACAO_ARRECADACAO')";
    def dadosMovimentacaoDividaPrecatorio = Dados.contabilidade.v1.movimentacaoDividaPrecatorio.busca(criterio: filtroMovimentacaoDividaPrecatorio,
                                                                                                      campos: camposMovimentacaoDividaPrecatorio);
    
    //!@CORREÇÃO CON-134799 - Processar apenas movimentações do exercício atual
    for(mov in dadosMovimentacaoDividaPrecatorio) { 

      if((mov.tipo in ["RECONHECIMENTO_PRINCIPAL"] && mov.divida.tipo.tipo in ["EMPRESTIMO","DIVIDA_MOBILIARIA","ARO"]) || 
         (mov.divida.id > 0 && mov.tipo in ["LIQUIDACAO","ANULACAO_LIQUIDACAO"] && mov.acrescimento == false)) { continue; }

      chave = [numero: (mov.divida?.numero?:mov.precatorio.numero).trim(),
               tipoRegistro: getTipoDocumento(mov.tipo),
               data: mov.data.format('dd/MM/yyyy')];
      
      // if(chave.numero != div_precatorio){
      //   continue
      // }
      // println "Mov dívida (micro): ${JSON.escrever(mov)}"

      if(!mapDados[chave]){
        mapDados[chave] = [
          movtoFisica: mov.valor,
          movtoContabil: 0.00
        ]
      }else{
        mapDados[chave] << [
          movtoFisica: mapDados[chave].movtoFisica + mov.valor
        ]
      }
    }
    
    isMicro = true;
    getCancelamentosDividas(isMicro);
    getCancelamentosPrecatorios(isMicro);
  }


  def listaValidacao = []
  def lNumerosMacro = [].toSet()
  for (map in mapDados) {
      def vlFisico = map?.value?.vlSaldoFisico ?: 0.0
      def vlContabil = map?.value?.vlSaldoContabil ?: 0.0
      def diferenca = (vlFisico - vlContabil).abs()

      linha = "$map.key.numero|";
      linha += "|";
      linha += "${numeros.formata(vlFisico)}|";
      linha += "${numeros.formata(vlContabil)}|";
      linha += "${numeros.formata(diferenca)}";

      if (Numeros.arredonda(diferenca, 2) != 0.00) {
          lNumerosMacro.add(map.key.numero.toString())
          listaValidacao.add(linha)
      }
  }
  // println "### Registros da validação macro ###"
  // println "### Número de divida/precatório na validação macro: $lNumerosMacro"
  // println "### Registros da validação micro ###"
  mapDados.each { 
    if (lNumerosMacro.contains(it.key.numero.toString())) {
      def vlContabil = (it?.value?.movtoContabil ?: 0.0).abs()
      def vlFisico   = (it?.value?.movtoFisica   ?: 0.0).abs()
      def diferenca  = (vlFisico - vlContabil).abs()

      if (diferenca != 0.00) {
        inconsistencias << [
          descricao: it.key.tipoRegistro,
          valor    : it.key.data,
          detalhes : [
            "Nº dívida/precatório"   : it.key.numero.toString(),
            "Movimentação física"    : numeros.formata(BigDecimal.valueOf(vlFisico)),
            "Movimentação contábil"  : numeros.formata(BigDecimal.valueOf(vlContabil)),
            "Dif."                   : numeros.formata(BigDecimal.valueOf(diferenca))
          ]
        ]
      }
    }
  }

  if(inconsistencias.size() == 0 && listaValidacao.size() > 0){
    inconsistencias << [
      descricao: "Problemas nos saldos da dívida/precatório macro",
      valor    : "01/01/$params.exercicio"
    ]
  }

  def validacao = "Foram encontrados saldos da dívida/precatório desequilibrados entre físico versus contábil (grupo '2' + conta corrente 'Dívida Fundada') na presente data da validação ${parametros.dataFinal.valor.format('dd/MM/yyyy')}:[G17]";
  validacao += listaValidacao.join('[G17]');

  script.anexar([titulo: "Saldo da dívida/precatório físico versus saldo da dívida/precatório contábil",
                 validacao: validacao,
                 correcao: "Emita os relatórios 'Anexo 16 - Demonstração da Dívida Fundada Interna/Externa' e 'Balancete de Verificação' no Contábil (Cloud) e analise as diferenças apresentadas. Ou, entre em contato com seu suporte técnico. Complementarmente, abaixo listamos possíveis causas origens da diferença supracitada.",
                 nomeCampoDescricao: "Documento",
                 nomeCampoValor: "Data",
                 inconsistencias: inconsistencias.collate(1000)[0]])


}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}
try{
  
  fonteDados = importar "vdc.fonte.dados"
  script = importar "vdc.script"
  numeros = importar "vdc.numeros"
  criterios = importar "vdc.criterios"
  def utilitarios = importar "utilitarios_contabil_cloud";
  
  def params = script.resolver(parametros)
  def mesFinal = params.dataFinal.substring(5,7).toInteger();
  
  def mapRecursos = [:];
  def inconsistencias = [];
  
  configuracoesOrcamentarias = utilitarios.configuracoesCloud(params.exercicio);
  idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
    mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);
  
  
  def ultimoDiaMes = { mes, ano ->
    mes = mes.toInteger();
    ano = ano.toInteger();
    ultimoDia = (mes == 12 ? Datas.data(ano,mes,31) : (Datas.data(ano,(mes+1),1) - 1.dia) );
    return ultimoDia
  }
  
  
  def saldoFisico = {
    
    fonteSaldosDispRecursos = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;
    camposSaldosDispRecursos = "saldoAnterior, saldoEntrada, saldoSaida, saldoAtual, enquadramento, recurso(id,numero,descricao,superavitFinanceiro), entidade.id";
    
    parametroData = [ dataInicial: ultimoDiaMes(mesFinal,params.exercicio).format('yyyy-MM-dd'),
                     dataFinal: ultimoDiaMes(mesFinal,params.exercicio).format('yyyy-MM-dd') ]
    
    filtroSaldosDispRecursos = "enquadramento in ('DISPONIVEL','COMPROMETIDO') and entidade.id = $params.entidadeId"
    
    dadosSaldosDispRecursos = fonteSaldosDispRecursos.busca(campos: camposSaldosDispRecursos,
                                                            criterio: filtroSaldosDispRecursos,
                                                            parametros: parametroData,
                                                            ordenacao: "recurso.numero asc");
    
    for(itemSDR in dadosSaldosDispRecursos) {
      
      chaveRecurso = [ numeroRecurso: itemSDR.recurso.numero ];
      
      valorDisponivel = (itemSDR.enquadramento == 'DISPONIVEL' ? itemSDR.saldoAtual : 0.0 );
      valorComprometido = (itemSDR.enquadramento == 'COMPROMETIDO' ? itemSDR.saldoAtual : 0.0);
      
      if(mapRecursos[chaveRecurso]) {
        mapRecursos[chaveRecurso] << [ disponivelFisico: mapRecursos[chaveRecurso].disponivelFisico + valorDisponivel,
                                      comprometidoFisico: mapRecursos[chaveRecurso].comprometidoFisico + valorComprometido ]
      }else{
        mapRecursos[chaveRecurso] = [ origem: "FISICO",
                                     descricaoRecurso: itemSDR.recurso.descricao,
                                     numeroRecursoFormatado: "",
                                     disponivelFisico: valorDisponivel,
                                     comprometidoFisico: valorComprometido,
                                     superavitFisico: 0.00,
                                     disponivelAtivo: 0.00,
                                     comprometidoPassivo: 0.00,
                                     superavitAtivoPassivo: 0.00,
                                     disponivelControle: 0.00,
                                     comprometidoControle: 0.00,
                                     superavitControle: 0.00 ]
      }
      
    }
    
  }
  
  
  def saldoContabil = {
    
    fonteBalDinCC = Dados.contabilidade.v1.balanceteDinamicoContaCorrente;
    camposBalDinCC = "conta(mascara, mascaraReduzida, descricao), contasCorrentes.contaCorrente.lote, contasCorrentes.contaCorrente.componentes(propriedade,valor), contasCorrentes.saldoAtual";
    
    parametrosBalDinCC = [ "exercicio": params.exercicio, "dataInicial": params.dataInicial, "dataFinal": params.dataFinal, "entidadeId":params.entidadeId, "configuracaoPlanoContasId": params.planoContasId ]
    
    filtroBalDinCC = "lote in ('Gerencial','SIM-AM') and componentes.propriedade in ('Núm. recurso') and "
    filtroBalDinCC += "(conta.mascara like '1*' or conta.mascara like '2*' or conta.mascara like '6221301*' or conta.mascara like '6221305*' or conta.mascara like '6311*' or conta.mascara like '63171*' or conta.mascara like '7211*' or conta.mascara like '82111*' or conta.mascara like '82112*' or conta.mascara like '82113*' or conta.mascara like '82114*')"
    
    dadosBalDinCC = fonteBalDinCC.busca(campos: camposBalDinCC,
                                        criterio: filtroBalDinCC,
                                        parametros: parametrosBalDinCC,
                                        ordenacao: "conta.mascara asc")
    
    for(itemBalDin in dadosBalDinCC) {
      
      for(itemBalDinCC in itemBalDin.contasCorrentes) {
        
        for(itCC in itemBalDinCC.contaCorrente.componentes) {
          
          mascara1D = itemBalDin.conta.mascara.take(1);
          mascara5D = itemBalDin.conta.mascara.take(5);
          
          valorAtivo = (mascara1D == "1" ? itemBalDinCC.saldoAtual : 0.00 );
          valorPassivo = (mascara1D in ["2","6"] ? itemBalDinCC.saldoAtual : 0.00 );
          valorDisponivelControle = ((mascara1D == "7" || mascara5D in ["82114"]) ? itemBalDinCC.saldoAtual : 0.00 );
          valorComprometidoControle = (mascara5D in ["82112","82113"] ? itemBalDinCC.saldoAtual : 0.00 );
          valorSuperavitControle = (mascara5D in ["82111"] ? itemBalDinCC.saldoAtual : 0.00 );
          
          chaveRecurso = [ numeroRecurso: itCC.valor ]
          
          if(mapRecursos[chaveRecurso]) {
            mapRecursos[chaveRecurso] << [ disponivelAtivo: mapRecursos[chaveRecurso].disponivelAtivo + valorAtivo,
                                          comprometidoPassivo: mapRecursos[chaveRecurso].comprometidoPassivo + valorPassivo,
                                          disponivelControle: mapRecursos[chaveRecurso].disponivelControle + valorDisponivelControle,
                                          comprometidoControle: mapRecursos[chaveRecurso].comprometidoControle + valorComprometidoControle,
                                          superavitControle: mapRecursos[chaveRecurso].superavitControle + valorSuperavitControle ]
          }else{
            mapRecursos[chaveRecurso] = [ origem: "ESCRITURACAO",
                                         descricaoRecurso: itCC.valor,
                                         numeroRecursoFormatado: "",
                                         disponivelFisico: 0.00,
                                         comprometidoFisico: 0.00,
                                         superavitFisico: 0.00,
                                         disponivelAtivo: valorAtivo,
                                         comprometidoPassivo: valorPassivo,
                                         superavitAtivoPassivo: 0.00,
                                         disponivelControle: valorDisponivelControle,
                                         comprometidoControle: valorComprometidoControle,
                                         superavitControle: valorSuperavitControle ]
          }
          
        }
        
      }
      
    }
    
  }
  
  
  def getDescricaoRecurso = { numeroRecurso ->
    
    return Dados.contabilidade.v1.recursos.busca(campos: "descricao", criterio: "configuracao.exercicios = $params.exercicio and numero = '$numeroRecurso'", primeiro: true)?.descricao?:"";
    
  }
  
  
  def atualizaDadosRecurso = {
    
    for(map in mapRecursos) {
      mapRecursos[map.key] << [
        numeroRecursoFormatado: utilitarios.formatarCampo(mascaraRecurso, map.key.numeroRecurso),
        descricaoRecurso: (map.value.descricaoRecurso != "" ? map.value.descricaoRecurso : getDescricaoRecurso(map.key.numeroRecurso)),
        superavitFisico: (map.value.comprometidoFisico > 0 ? (map.value.disponivelFisico - map.value.comprometidoFisico) : (map.value.disponivelFisico + map.value.comprometidoFisico)),
        superavitAtivoPassivo: (map.value.comprometidoPassivo > 0 ? (map.value.disponivelAtivo - map.value.comprometidoPassivo) : (map.value.disponivelAtivo + map.value.comprometidoPassivo))
      ]
    }
    
  }
  
  
  
  saldoFisico();
  saldoContabil();
  atualizaDadosRecurso();
  
  
  
  for(map in mapRecursos.sort{ a, b -> a.key.numeroRecurso <=> b.key.numeroRecurso}) {
    
    if(map.value.disponivelFisico.abs() != map.value.disponivelAtivo.abs() || map.value.disponivelFisico.abs() != map.value.disponivelControle.abs() || map.value.disponivelAtivo.abs() != map.value.disponivelControle.abs()) {
      
      inconsistencias << [ descricao: "Disponível",
                          valor: "[Movtos. Disponibilidades/Pagtos. antecipados] x [1F] x [7211, 82114]",
                          detalhes: ["Recurso": map.value.numeroRecursoFormatado.concat(" - $map.value.descricaoRecurso"),
                                     "Saldo físico": numeros.formata(map.value.disponivelFisico),
                                     "Saldo contábil financeiro": numeros.formata(map.value.disponivelAtivo),
                                     "Saldo contábil controle": numeros.formata(map.value.disponivelControle)] ]
      
    }
    
    
    if(map.value.comprometidoFisico.abs() != map.value.comprometidoPassivo.abs() || map.value.comprometidoFisico.abs() != map.value.comprometidoControle.abs() || map.value.comprometidoPassivo.abs() != map.value.comprometidoControle.abs()) {
      
      inconsistencias << [ descricao: "Comprometido",
                          valor: "[Movtos. Obrigações] x [2F, 6221301, 6221305, 6311 e 63171] x [82112, 82113]",
                          detalhes: ["Recurso": map.value.numeroRecursoFormatado.concat(" - $map.value.descricaoRecurso"),
                                     "Saldo físico": numeros.formata(map.value.comprometidoFisico),
                                     "Saldo contábil financeiro": numeros.formata(map.value.comprometidoPassivo),
                                     "Saldo contábil controle": numeros.formata(map.value.comprometidoControle)] ]
      
    }
    
    
    if(map.value.superavitFisico.abs() != map.value.superavitAtivoPassivo.abs() || map.value.superavitFisico.abs() != map.value.superavitControle.abs() || map.value.superavitAtivoPassivo.abs() != map.value.superavitControle.abs()) {
      
      inconsistencias << [ descricao: "Superávit/Déficit Financeiro",
                          valor: "[Movtos. Disponibilidades/Pagtos. antecipados (-) Movtos. Obrigações] x [saldo 1F - 2F, 6221301, 6221305, 6311 e 63171] x [82111]",
                          detalhes: ["Recurso": map.value.numeroRecursoFormatado.concat(" - $map.value.descricaoRecurso"),
                                     "Saldo físico": numeros.formata(map.value.superavitFisico),
                                     "Saldo contábil financeiro": numeros.formata(map.value.superavitAtivoPassivo),
                                     "Saldo contábil controle": numeros.formata(map.value.superavitControle)] ]
      
    }
    
  }
  
  
  for(it in inconsistencias){
    //imprimir "inconsistencias: " + it
  }
  
  
  script.anexar([titulo: "Integridade DFR: saldo físico versus saldo contábil (financeiro e controle)",
                 validacao: "Foram encontradas Disponibilidades de Fontes de Recursos (DFRs) desequilibradas na presente data da validação ${ultimoDiaMes(mesFinal.toInteger(),params.exercicio).formatar('dd/MM/yyyy')}.",
                 correcao: "Emita os relatórios \"Disponibilidades de Fontes de Recursos (DFRs)\" e/ou \"Integridade da escrituração das Disponibilidades de Fontes de Recursos (DFRs)\" e analise as diferenças apresentadas. Ou, entre em contato com seu suporte técnico.",
                 nomeCampoDescricao: "Tipo Conciliação",
                 nomeCampoValor: "Verificação",
                 inconsistencias: inconsistencias])
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}

utilitarios = importar "utilitarios_contabil_cloud";

isPlanoPrevidenciario = { param ->
  return (param.expressao(~/RPPS: Plano Previdenciário/).encontrouPadrao())
}

isPlanoFinanceiro = { param ->
  return (param.expressao(~/RPPS: Plano Financeiro/).encontrouPadrao())
}

isTaxaAdministracao = { param ->
  return (param.expressao(~/RPPS: Taxa de Administração/).encontrouPadrao())
}

isPessoalNaoComputado = { param ->
  return (param.expressao(~/Pessoal \(Não computado\): Recursos vinculados ao RPPS/).encontrouPadrao())
}

isASPSTransferenciasSUS = { param ->
  return (param.expressao(~/ASPS: Transferências do SUS \(União\)/).encontrouPadrao())
}

isRegexVencVantOutDespesas = { param ->
  return (param.expressao(~/inat|aposent|pens|patron/).encontrouPadrao())
}

isRegexObgPatronais = { param ->
  return (param.expressao(~/patron/).encontrouPadrao())
}

isRegexInativoAposentadoria = { param ->
  return (param.expressao(~/inat|aposent/).encontrouPadrao())
}

isRegexPensao = { param ->
  return (param.expressao(~/pens/).encontrouPadrao())
}

isProfissionaisEnfermagem = { param ->
  return (param.expressao(~/Remuneração: Profissionais Enfermagem/).encontrouPadrao())
}

isRemuneracaoACSACE = { param ->
  return (param.expressao(~/Remuneração: ACS e ACE/).encontrouPadrao())
}

isRemuneracaoAgentesComunitarios = { param ->
  return (param.expressao(~/Remuneração: Agentes Comunitários/).encontrouPadrao())
}

isDemaisRecursosPrevidenciarios = { param ->
  return (param.expressao(~/RPPS: Demais Recursos Previdenciários/).encontrouPadrao())
}

isAtivoVencimentosVantagens = { param ->
  return (param.expressao(~/Pessoal (Ativo): Vencimentos, Vantagens e Outras Despesas Variáveis/).encontrouPadrao())
}

isInativoAposentadoriasReserva = { param ->
  return (param.expressao(~/Pessoal (Inativo): Aposentadorias, Reserva e Reformas/).encontrouPadrao())
}

criaMapaPessoal = { chave ->
  mapaGastoPessoal[chave] = [
    exercicioAno: chave.exercicioAnt,
    mes: chave.idAnt,
    despesaBrutaPessoal: 0.0,
    pessoalAtivo: 0.0,
    pessoalAtivoVencimentos: 0.0,
    pessoalAtivoObrigacoes: 0.0,
    pessoalInativo: 0.0,
    pessoalInativoAposentadorias: 0.0,
    pessoalInativoPensoes: 0.0,
    outrasDespesasPessoalTerceirizacao: 0.0,
    outrasDespesasPessoalTerceirizacaoExceto34: 0.0,
    despesaPessoalNaoExecutadaOrcamentariamente: 0.0,
    despesaNaoComputadas: 0.0,
    indenizacoesDemissaoVoluntaria: 0.0,
    decorrentesDecisaoJudicial: 0.0,
    despesasExerciciosAnteriores: 0.0,
    inativosPensionistasRecursoVinculado: 0.0,
    despesasVantagensAgentes: 0.0,
    despesasPisoEnfermagem: 0.0,
    pensionistas: 0.0,
    despesaLiquidaComPessoal: 0.0,
    despesaComPessoalRecursosProprios: 0.0,
    despesaTotalComPessoal: 0.0,
    outrasDeducoes: 0.0
  ]
}

criaMapaConsorcio = { chave ->
  mapConsorcios[chave] = [
    pessoalAtivoTransferidoConsorcio: 0.0,
    pessoalAtivoLiqConsorcio: 0.0,
    pessoalAtivoRNPConsorcio: 0.0,
    pessoalAtivoTotalConsorcio: 0.0,
    outrasDespesasTransferidoConsorcio: 0.0,
    outrasDespesasLiqConsorcio: 0.0,
    outrasDespesasRNPConsorcio: 0.0,
    outrasDespesasTotalConsorcio: 0.0,
    despesaNaoExecutadaTransferidoConsorcio: 0.0,
    despesaNaoExecutadaLiqConsorcio: 0.0,
    despesaNaoExecutadaRNPConsorcio: 0.0,
    despesaNaoExecutadaTotalConsorcio: 0.0,
    indenizacoesTransferidoConsorcio: 0.0,
    indenizacoesLiqConsorcio: 0.0,
    indenizacoesRNPConsorcio: 0.0,
    indenizacoesTotalConsorcio: 0.0,
    decisaoJudicialTransferidoConsorcio: 0.0,
    decisaoJudicialLiqConsorcio: 0.0,
    decisaoJudicialRNPConsorcio: 0.0,
    decisaoJudicialTotalConsorcio: 0.0,
    exerciciosAnterioresTransferidoConsorcio: 0.0,
    exerciciosAnterioresLiqConsorcio: 0.0,
    exerciciosAnterioresRNPConsorcio: 0.0,
    exerciciosAnterioresTotalConsorcio: 0.0
  ];
}

getListaMeses = { exerc ->
  newMes = [];
  if(exerc == exercicioAnt){
    newMes = mesParametroRCLTotal;
  }else{
    for(item in (mesInicioRel == null ? mesParametro.split(',') : mesInicioRel..mes)){ newMes << Integer.valueOf(String.valueOf(item)); }
  }
  return newMes;
}

def anexoRGF1 = { params ->
  
  exercicio = Integer.valueOf(String.valueOf(params.exercicio));
  poder = params.poder;
  mesInicioRel = params?.mesInicio?Integer.valueOf(params.mesInicio):null;
  mes = Integer.valueOf(params.mes);
  listaEntidade = params.listaEntidade;
  valorRCLManual = params.valorRCLManual;
  valorEmendasIndividuaisRel = params.valorEmendasIndividuais;
  valorEmendasBancadaRel = params.valorEmendasBancada;
  transfConsorcio = params.transfConsorcio; //SIM descarta a modalidade 71 do quadro DESPESA COM PESSOAL
  assinatura = params.assinatura;
  
  //* @CON-143640: TCE-SC: com a variável = 'E', as linhas seguem o mapeamento do e-Sfinge (planilhas PESSOAL - EXECUTIVO 54%, LEGISLATIVO 6% e CONSOLIDADO 60% do TCE-SC)
  def modeloEF = (Variavel?.BTH_GERAR_SICONFI_ESTADUAL_FEDERAL?:"F");
  def isEstadualEF = (modeloEF == "E");
  //* @CON-143640: TCE-SC (6360): o e-Sfinge conta todo o grupo 1 da entidade, inclusive o rateio de consórcio (3.1.71.70), e não conta a prestação de contas do consórcio
  if(isEstadualEF){ transfConsorcio = "SIM" }
  
  
  //? @CON-133046: Criação de regra, para considerar rpps, no poder individual (PM/CM)
  def isIndividualRPPS = false;
  def isIndividualLegislativo = false;
  if(poder in ["INDIVIDUAL"]) {
    def fonteEntidades = Dados.suite.licenciamento.v1.entidades;
    percorrer(fonteEntidades.busca(campos: "id, nome, rpps, natureza.id", criterio: "id > 0 ")){ e ->
      if(e.rpps == true && listaEntidade.size() == 1) {
        isIndividualRPPS = true;
      }
      if(e.id in listaEntidade && e.natureza.id == 1066) {
        isIndividualLegislativo = true;
      }
    }
  }
  
  
  exercicioAnt = (exercicio - 1);
  entidade = listaEntidade.join(",");
  
  mapConfigSTN = utilitarios.configRecursosSTN(exercicio);
  usaConfigSTN = mapConfigSTN.size() > 0 ? true : false;
  
  mapConfigSTNAnt = utilitarios.configRecursosSTN(exercicioAnt);
  for(map in mapConfigSTNAnt){
    if(!mapConfigSTN[map.key]){
      mapConfigSTN << map
    }
  }
  def isApenasExercicioCorrente = (mes == 12) ;
  //? @CON-130387: Ajustada regra para a correta emissão em ultimo período NO/ATE
  def isRestoNPCMes12 = (params.emissao in ["ATE","NO"] && mes == 12) ? true : false;
  
  def mapEntidades = [:];
  def dadosEntidade = Dados.suite.licenciamento.v1.entidades.busca(criterio: "id > 0", campos: "id, natureza(id), rpps");
  for(ent in dadosEntidade){
    if(!mapEntidades[ent.id]){
      mapEntidades[ent.id] = [natureza: ent.natureza.id, rpps: ent.rpps]
    }
  }
  
  listaAssinaturas = [];
  listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: assinatura, entidade: (poder in ["CONSOLIDADO"] || (poder == "INDIVIDUAL" && entidade == "")) ? contextoExecucao.idEntidade : entidade);
  
  // cabeçalho
  mesano1 = ""; mesano2 = ""; mesano3 = ""; mesano4 = ""; mesano5 = ""; mesano6 = ""; mesano7 = ""; mesano8 = ""; mesano9 = ""; mesano10 = ""; mesano11 = ""; mesano12 = "";
  
  //VARIÁVEIS DETALHAMENTO MENSAL
  wDespesaBrutaPessoal = 0.0;
  wPessoalAtivo = 0.0;
  wPessoalAtivoVencimentos = 0.0;
  wPessoalAtivoObrigacoes = 0.0;
  wPessoalInativo = 0.0;
  wPessoalInativoAposentadorias = 0.0;
  wPessoalInativoPensoes = 0.0;
  wOutrasDespesasPessoalTerceirizacao = 0.0;
  wOutrasDespesasPessoalTerceirizacaoExceto34 = 0.0;
  wDespesaPessoalNaoExecutadaOrc = 0.0;
  wDespesaNaoComputadas = 0.0;
  wIndenizacoesDemissaoVoluntaria = 0.0;
  wDecorrentesDecisaoJudicial = 0.0;
  wDespesasExerciciosAnteriores = 0.0;
  wInativosPensionistasRecursoVinculado = 0.0;
  wDespesaLiquidaComPessoal = 0.0;
  wDespesasVantagensAgentes = 0.0;
  wDespesasPisoEnfermagem = 0.0;
  wPensionistas = 0.0;
  
  //VARIÁVEIS RESTOS A PAGAR
  wTotalPessoalAtivoVencimentosRNP = 0.0;
  wTotalPessoalAtivoObrigacoesRNP = 0.0;
  wTotalPessoalAtivoRNP = 0.0;
  wTotalPessoalInativoAposentadoriasRNP = 0.0;
  wTotalPessoalInativoPensoesRNP = 0.0;
  wTotalPessoalInativoRNP = 0.0;
  wTotalPensionistasRNP = 0.0;
  wTotalOutrasDespesasPessoalTerceirizacaoRNP = 0.0;
  wTotalOutrasDespesasPessoalTerceirizacaoExceto34RNP = 0.0;
  wTotalDespesaPessoalNaoExecutadaOrcRNP = 0.0;
  wTotalDespesaBrutaPessoalRNP = 0.0;
  wTotalIndenizacoesDemissaoVoluntariaRNP = 0.0;
  wTotalDecorrentesDecisaoJudicialRNP = 0.0;
  wTotalDespesasExerciciosAnterioresRNP = 0.0;
  wTotalInativosPensionistasRecursoVinculadoRNP = 0.0;
  wTotalDespesasVantagensAgentesRNP = 0.0;
  wTotalDespesasPisoEnfermagemRNP = 0.0;
  wTotalDespesaNaoComputadasRNP = 0.0;
  wTotalDespesaLiquidaComPessoal = 0.0;
  wTotalDespesaLiquidaComPessoalRNP = 0.0;
  
  //VARIÁVEIS QUADRO DESPESA BRUTA COM PESSOAL POR ENTE CONSORCIADO
  valorTotalTransferido = 0.0;
  valorTotalExecutado = 0.0;
  
  //VARIÁVEIS QUADRO RCL
  valorRCLTotal = 0.0;
  valorRCLTotalAjustada = 0.0;
  totalRCL = 0.0;
  totalLimiteMaximo = 0.0;
  totalLimiteAlerta = 0.0;
  totalLimitePrudencial = 0.0;
  percentualDespesaTotalPessoal = 0.0;
  totalTransfObrigatoriaIndividuais = 0.0;
  totalTransfObrigatoriaBancada = 0.0;
  totalRecursosAgentesComunitarios = 0.0;
  percentualMaximo = 0.0;
  percentualAlerta = 0.0;
  percentualPrudencial = 0.0;
  percentualPrudencialImpresso = "";
  percentualAlertaImpresso = "";
  percentualMaximoImpresso = "";
  
  mapConsorcios = [:];
  mapaGastoPessoal = [:];
  listaMesAno = [];
  listaRelatorio = [];
  listaEntesConsorciados = [];
  listaConsorcios = [];
  listaRCL = [];
  
  
  // MONTAGEM DO MAPA DE MODO DINAMICO, CONFORME O EXERCICIO E ANO DO PARAMETRO ELE CALCULA AUTOMATICAMENTE OS MESES E ANOS.
  mesParametroRCLTotal = [];
  percorrer(de:(mes+1),ate:12){ idAnt ->
    if(mes >= 12){ continuar(); }
    listaMesAno << [ mes: idAnt, ano: exercicioAnt ];
    mesParametroRCLTotal << idAnt;
    chave = [ exercicioAnoMes: "" + exercicioAnt + idAnt ];
    if(!mapaGastoPessoal[chave]){ criaMapaPessoal(chave) }
  }
  
  mesParametroAnterior = (""+mesParametroRCLTotal).substituir("[","").substituir("]","");
  if(mesParametroAnterior == ""){
    mesParametroAnterior = 0;
  }
  
  mesParametro = "";
  percorrer(de:1, ate:mes){ idAno ->
    listaMesAno << [ mes: idAno, ano: exercicio ];
    if(mesParametro.tamanho > 0){ mesParametro += ","; }
    mesParametro += idAno;
    chave = [ exercicioAnoMes: "" + exercicio + idAno ];
    if(!mapaGastoPessoal[chave]){ criaMapaPessoal(chave) }
  }
  
  descricaoCabecalho = "";
  descricaoCabecalho = { mes,ano ->
    descricao = ""
    switch(mes){
      case "1": descricao = "Janeiro/" + ano; break;
      case "2": descricao = "Fevereiro/" + ano; break;
      case "3": descricao = "Março/" + ano; break;
      case "4": descricao = "Abril/" + ano; break;
      case "5": descricao = "Maio/" + ano; break;
      case "6": descricao = "Junho/" + ano; break;
      case "7": descricao = "Julho/" + ano; break;
      case "8": descricao = "Agosto/" + ano; break;
      case "9": descricao = "Setembro/" + ano; break;
      case "10": descricao = "Outubro/" + ano; break;
      case "11": descricao = "Novembro/" + ano; break;
      case "12": descricao = "Dezembro/" + ano; break;
    }
    retornar descricao;
  }
  
  aux = 0;
  percorrer(listaMesAno){ mesAno ->
    aux++;
    switch(aux){
      case 1: mesano1 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 2: mesano2 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 3: mesano3 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 4: mesano4 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 5: mesano5 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 6: mesano6 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 7: mesano7 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 8: mesano8 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 9: mesano9 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 10: mesano10 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 11: mesano11 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 12: mesano12 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
    }
  }
  
  def ehCSV = false;
  def existsSTN = false;
  if(poder in ["C-STN","L-STN","E-STN"] && mesInicioRel == null){
    def componente = importar "componente_rgf_anexo1_stn_2026";
    existsSTN = componente.STNAnexo1(poder: poder, exercicioAnt: exercicioAnt, mes: mes, map: mapaGastoPessoal)
  }
  switch(poder) {
    case "C-STN": poder = "CONSOLIDADO"; break;
    case "L-STN": poder = "LEGISLATIVO"; break;
    case "E-STN": poder = "EXECUTIVO"; break;
  }
  
  if(!existsSTN && mesInicioRel == null){
    
    fonteCSV = Dados.contabilidade.v1.fonteLrfRgfAnexoPessoalAnteriores;
    camposFonteCSV = "entidade,exercicio,mes,linha,chave,valor";
    ordenacaoFonteCSV = "exercicio.ano,mes asc";
    
    // CONSULTA FONTE DE DADOS DOS EXERCICIOS ANTERIORES
    entidadeConsolidado = "";
    achouEntidade = "false";
    percorrer(Dados.contabilidade.v1.entidades.busca(campos: "nome,id")){ entidadeFonte ->
      idCorrente = entidadeFonte.id;
      if(achouEntidade == "true"){
        continuar();
      }else{
        percorrer(fonteCSV.busca(parametros: [entidadeId: idCorrente,exercicio: exercicioAnt], campos: camposFonteCSV)){ entidadeCSV->
          if(achouEntidade == "true"){
            continuar();
          }else{
            entidadeConsolidado = idCorrente;
            achouEntidade = "true";
          }
        }
      }
    }
    
    if(entidadeConsolidado == ""){entidadeConsolidado = idCorrente} // se realmente não existir nenhuma entidade no CSV, o ultimo idCorrente será o utilizado para acessar a fonte do CSV;
    
    percorrer(fonteCSV.busca(parametros:[entidadeId: entidadeConsolidado, exercicio: exercicioAnt], campos: camposFonteCSV, ordenacao: ordenacaoFonteCSV)){ bEmpenhosCSV ->
      
      if(bEmpenhosCSV.mes == ""){ suspender("\n[ERRO]: A coluna mês da fonte fonteLrfRgfAnexoPessoalAnteriores encontra-se vazia.\n${JSON.escrever(bEmpenhosCSV)}") }
      
      if(Integer.valueOf(bEmpenhosCSV.mes) in mesParametroRCLTotal &&
         Integer.valueOf(bEmpenhosCSV.entidade) == listaEntidade.find{ item -> item == Integer.valueOf(bEmpenhosCSV.entidade)}){
        
        ehCSV = true;
        chavePessoal = [ exercicioAnoMes: "" + bEmpenhosCSV.exercicio + bEmpenhosCSV.mes ];
        
        wPessoalAtivoVencimentos = 0
        wPessoalAtivoObrigacoes = 0
        wPessoalInativoAposentadorias = 0
        wPessoalInativoPensoes = 0
        wOutrasDespesasPessoalTerceirizacao = 0
        wOutrasDespesasPessoalTerceirizacaoExceto34 = 0
        wIndenizacoesDemissaoVoluntaria = 0
        wDecorrentesDecisaoJudicial = 0
        wDespesasExerciciosAnteriores = 0
        wInativosPensionistasRecursoVinculado = 0
        wDespesasVantagensAgentes = 0
        wDespesasPisoEnfermagem = 0
        
        switch(bEmpenhosCSV.chave){
          case "DESP_PESSOAL_ATIVO_VENCIMENTOS": wPessoalAtivoVencimentos = Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2); break; //Vencimentos, Vantagens e Outras Despesas Variáveis
          case "DESP_PESSOAL_ATIVO_OBRIG_PATRONAIS": wPessoalAtivoObrigacoes = Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2); break; //Obrigações Patronais
          case "DESP_PESSOAL_INATIVO_APOSENTADORIAS": wPessoalInativoAposentadorias = Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2); break; //Aposentadorias, Reserva e Reformas
          case "DESP_PESSOAL_INATIVO_PENSOES": wPessoalInativoPensoes = Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2); break; //Pensões
          case "DESP_PESSOAL_CONTRATOS_TERCEIRIZACAO": wOutrasDespesasPessoalTerceirizacao = Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2); break; //Outras despesas de pessoal decorrentes de contratos de terceirização (§ 1º do art. 18 da LRF)
          case "DESP_PESSOAL_CONTRATOS_TERCEIRIZACAO_EXC34": wOutrasDespesasPessoalTerceirizacaoExceto34 = Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2); break; //Outras Despesas de Pessoal decorrentes de Contratos de Terceirização(exceto elemento 34) - PR
          case "DESP_PESSOAL_NAO_COMPUT_DEMISSAO": wIndenizacoesDemissaoVoluntaria = Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2); break; //Indenizações por Demissão e Incentiv os à Demissão Voluntária
          case "DESP_PESSOAL_NAO_COMPUT_DECISAO_JUDICIAL": wDecorrentesDecisaoJudicial = Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2); break; //Decorrentes de Decisão Judicial de período anterior ao da apuração
          case "DESP_PESSOAL_NAO_COMPUT_EXERC_ANTERIORES": wDespesasExerciciosAnteriores = Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2); break; //Despesas de Exercícios Anteriores de período anterior ao da apuração
          case "DESP_PESSOAL_NAO_COMPUT_INATIV_REC_VINCULADOS": wInativosPensionistasRecursoVinculado = Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2); break; //Inativos e Pensionistas com Recursos Vinculados
          case "DESP_PESSOAL_NAO_COMPUT_INATIV_AGENTES_COMUNITARIOS": wDespesasVantagensAgentes = Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2); break; //Agentes Comunitários de Saúde e de Combate às Endemias com Recursos Vinculados (CF, art. 198, §11)
          case "DESP_PESSOAL_NAO_COMPUT_INATIV_AGENTES_ENFERMAGEM": wDespesasPisoEnfermagem = Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2); break; //Parcela dedutível referente ao piso salarial do Enfermeiro, Técnico de Enfermagem, Auxiliar de Enfermagem e Parteira (ADCT, art. 38, §2º)
          case "REC_TRANSF_EMENDAS_INDIVIDUAIS": if(valorRCLManual != nulo){ totalTransfObrigatoriaIndividuais += Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2) }; break; //(-) Transferências obrigatórias da União relativas às emendas individuais (art. 166-A, § 1º, da CF)
          case "REC_TRANSF_EMENDAS_BANCADAS": if(valorRCLManual != nulo){ totalTransfObrigatoriaBancada += Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2) }; break; //(-) Transferências obrigatórias da União relativas às emendas de bancada (art. 166, § 16 da CF)
          case "REC_TRANSF_AGENTES_COMUNITARIOS": if(valorRCLManual != nulo){ totalRecursosAgentesComunitarios += Numeros.arredonda(Numeros.numero(bEmpenhosCSV.valor),2) }; break; //(-) Transferências da União relativas à remuneração dos agentes comunitários de saúde e de combate às endemias (CF, art. 198, §11)
        }
        
        wPessoalAtivo = wPessoalAtivoObrigacoes + wPessoalAtivoVencimentos;
        wPessoalInativo = wPessoalInativoAposentadorias + wPessoalInativoPensoes;
        wDespesaBrutaPessoal = wPessoalAtivo + wPessoalInativo + wOutrasDespesasPessoalTerceirizacao + wOutrasDespesasPessoalTerceirizacaoExceto34;
        wDespesaNaoComputadas = wIndenizacoesDemissaoVoluntaria + wDecorrentesDecisaoJudicial + wDespesasExerciciosAnteriores + wInativosPensionistasRecursoVinculado + wDespesasVantagensAgentes + wDespesasPisoEnfermagem;
        wDespesaLiquidaComPessoal = wDespesaBrutaPessoal - wDespesaNaoComputadas;
        wTotalDespesaLiquidaComPessoal = wTotalDespesaLiquidaComPessoal + wDespesaLiquidaComPessoal;
        
        mapaGastoPessoal[chavePessoal] = [
          exercicioAno: bEmpenhosCSV.exercicio,
          mes: bEmpenhosCSV.mes,
          despesaBrutaPessoal: mapaGastoPessoal[chavePessoal].despesaBrutaPessoal + wDespesaBrutaPessoal,
          pessoalAtivo: mapaGastoPessoal[chavePessoal].pessoalAtivo + wPessoalAtivo,
          pessoalAtivoVencimentos: mapaGastoPessoal[chavePessoal].pessoalAtivoVencimentos + wPessoalAtivoVencimentos,
          pessoalAtivoObrigacoes: mapaGastoPessoal[chavePessoal].pessoalAtivoObrigacoes + wPessoalAtivoObrigacoes,
          pessoalInativo: mapaGastoPessoal[chavePessoal].pessoalInativo + wPessoalInativo,
          pessoalInativoAposentadorias: mapaGastoPessoal[chavePessoal].pessoalInativoAposentadorias + wPessoalInativoAposentadorias,
          pessoalInativoPensoes: mapaGastoPessoal[chavePessoal].pessoalInativoPensoes + wPessoalInativoPensoes,
          outrasDespesasPessoalTerceirizacao: mapaGastoPessoal[chavePessoal].outrasDespesasPessoalTerceirizacao + wOutrasDespesasPessoalTerceirizacao,
          outrasDespesasPessoalTerceirizacaoExceto34: mapaGastoPessoal[chavePessoal].outrasDespesasPessoalTerceirizacaoExceto34 + wOutrasDespesasPessoalTerceirizacaoExceto34,
          despesaPessoalNaoExecutadaOrcamentariamente: mapaGastoPessoal[chavePessoal].despesaPessoalNaoExecutadaOrcamentariamente + 0.0,
          despesaNaoComputadas: mapaGastoPessoal[chavePessoal].despesaNaoComputadas + wDespesaNaoComputadas,
          indenizacoesDemissaoVoluntaria: mapaGastoPessoal[chavePessoal].indenizacoesDemissaoVoluntaria + wIndenizacoesDemissaoVoluntaria,
          decorrentesDecisaoJudicial: mapaGastoPessoal[chavePessoal].decorrentesDecisaoJudicial + wDecorrentesDecisaoJudicial,
          despesasExerciciosAnteriores: mapaGastoPessoal[chavePessoal].despesasExerciciosAnteriores + wDespesasExerciciosAnteriores,
          inativosPensionistasRecursoVinculado: mapaGastoPessoal[chavePessoal].inativosPensionistasRecursoVinculado + wInativosPensionistasRecursoVinculado,
          despesasVantagensAgentes: mapaGastoPessoal[chavePessoal].despesasVantagensAgentes + wDespesasVantagensAgentes,
          despesasPisoEnfermagem: mapaGastoPessoal[chavePessoal].despesasPisoEnfermagem + wDespesasPisoEnfermagem,
          pensionistas: mapaGastoPessoal[chavePessoal].pensionistas + 0.0,
          despesaLiquidaComPessoal: mapaGastoPessoal[chavePessoal].despesaLiquidaComPessoal + wDespesaLiquidaComPessoal,
          despesaComPessoalRecursosProprios: mapaGastoPessoal[chavePessoal].despesaComPessoalRecursosProprios + 0.0,
          despesaTotalComPessoal: mapaGastoPessoal[chavePessoal].despesaTotalComPessoal + 0.0,
          outrasDeducoes: mapaGastoPessoal[chavePessoal].outrasDeducoes + 0.0
        ];
        
        wPessoalAtivoVencimentos = 0.0;
        wPessoalAtivoObrigacoes = 0.0;
        wPessoalInativoAposentadorias = 0.0;
        wPessoalInativoPensoes = 0.0;
        wOutrasDespesasPessoalTerceirizacao = 0.0;
        wOutrasDespesasPessoalTerceirizacaoExceto34 = 0.0;
        wIndenizacoesDemissaoVoluntaria = 0.0;
        wDecorrentesDecisaoJudicial = 0.0;
        wDespesasExerciciosAnteriores = 0.0;
        wInativosPensionistasRecursoVinculado = 0.0;
        
      }
    }
  } // Fim CSV
  
  listExercicio = [];
  if(ehCSV == true || existsSTN == true || mesInicioRel != null){
    listExercicio << exercicio;
  }else{
    listExercicio << exercicioAnt;
    listExercicio << exercicio;
  }
  
  
  //! -------------------------DADOS DE RESTOS A PAGAR -------------------------
  fonteBalanceteMensalEmpenhos = Dados.contabilidade.v1.balanceteMensalEmpenhos;
  camposBalanceteMensalEmpenhos = "valorEmpenhado, valorLiquidado, valorPago, mes, exercicio(ano), entidade(id, nome), recursoValidoExercicio(numero, marcadores), empenho(natureza(numero, descricao), contratoRateio(id), "
  camposBalanceteMensalEmpenhos += "recursoVinculo(recurso(numero, marcadores)), recursoVinculoDetalhamento(recurso(numero, marcadores)), exercicio(ano)), empenho.numeroCadastro.numero"
  ordenacaoBalanceteMensalEmpenhos = "exercicio.ano asc"
  
  criterioBalanceteMensalEmpenhos = "(empenho.natureza.numero like '31%' or empenho.natureza.numero like '33%') and resto = false"
  
  for(entidade in listaEntidade){
    
    for(exerc in listExercicio){
      listMeses = getListaMeses(exerc);
      
      for(mesLoop in 1..12){
        if(mesLoop in listMeses == false) continue;
        
        newCriterioBalanceteMensalEmpenhos = criterioBalanceteMensalEmpenhos.concat(" and entidade.id = $entidade and exercicio.ano = $exerc and mes = $mesLoop");
        
        dadosBalanceteMensalEmpenhos = fonteBalanceteMensalEmpenhos.busca(campos: camposBalanceteMensalEmpenhos,
                                                                          criterio: newCriterioBalanceteMensalEmpenhos,
                                                                          ordenacao: ordenacaoBalanceteMensalEmpenhos)
        
        for(bEmpenhos in dadosBalanceteMensalEmpenhos) {
          
          isLegislativo = mapEntidades[bEmpenhos.entidade.id].natureza == 1066 ? true : false;
          isRPPS = mapEntidades[bEmpenhos.entidade.id].rpps?:false;
          
          chavePessoal = [ exercicioAnoMes: "" + bEmpenhos.exercicio.ano + mesLoop ];
          
          isExercAtual = bEmpenhos.exercicio.ano == exercicio ? true : false;
          
          marcadorRecurso = bEmpenhos?.empenho?.recursoVinculoDetalhamento?.recurso?.marcadores?:(bEmpenhos?.empenho?.recursoVinculo?.recurso?.marcadores?:bEmpenhos.recursoValidoExercicio.marcadores);
            isMarcadoresRPPS = (isPlanoPrevidenciario(marcadorRecurso) || isPlanoFinanceiro(marcadorRecurso) || isDemaisRecursosPrevidenciarios(marcadorRecurso) || isPessoalNaoComputado(marcadorRecurso))
          isMarcadoresRemuneracao = (isRemuneracaoACSACE(marcadorRecurso) || isRemuneracaoAgentesComunitarios(marcadorRecurso))
          
          recurso = bEmpenhos?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?:(bEmpenhos?.empenho?.recursoVinculo?.recurso?.numero?:bEmpenhos.recursoValidoExercicio.numero);
            fonteDestinacao = (usaConfigSTN && mapConfigSTN[recurso] ? mapConfigSTN[recurso].fonteDestinacao.subTexto(1,3) : "");
          codExecucao = (usaConfigSTN && mapConfigSTN[recurso] ? mapConfigSTN[recurso].codExecucao : "");
          //* @CON-143640: TCE-SC: fonte e CO lidos do número do recurso (idExercicio + FR + CO), como o e-Sfinge recebe
          recursoTceSC = (recurso ?: "").toString().replaceAll(/\D/, "");
          fonteTceSC = (recursoTceSC.length() >= 8 ? recursoTceSC.substring(1,4) : fonteDestinacao);
          coTceSC = (recursoTceSC.length() >= 8 ? recursoTceSC.substring(4,8) : codExecucao);
          //* @CON-143640: TCE-SC: despesa do Poder Legislativo (Câmara, ou RPPS com CO 1121/2121) segue a planilha PESSOAL - LEGISLATIVO 6%
          legTceSC = (isLegislativo || (isRPPS && coTceSC in ["1121","2121"]));
          
          naturezaEmpenho = bEmpenhos.empenho.natureza.numero;
          naturezaEmpenho2D = naturezaEmpenho.subTexto(0,2);
          naturezaEmpenho4D = naturezaEmpenho.subTexto(0,4);
          naturezaEmpenho6D = naturezaEmpenho.subTexto(0,6);
          naturezaEmpenho8D = naturezaEmpenho.subTexto(0,8);
          cdElemento = naturezaEmpenho.subTexto(4,2);
          cdElemento4D = naturezaEmpenho.subTexto(4,4);
          cdModalidade = naturezaEmpenho.subTexto(2,2);
          //* @CON-143640: TCE-SC: o e-Sfinge não considera 08.01, 08.05, 08.09, 08.56, 11.07 nem o 3.3.90.04 na Despesa Bruta
          excluiBrutaTceSC = isEstadualEF && ((naturezaEmpenho2D == "31" && cdElemento4D in ["0801","0805","0809","0856","1107"]) || naturezaEmpenho6D == "339004");
          naturezaDescricao = bEmpenhos.empenho.natureza.descricao.minusculo;
          
          naoEncaixeLinha = "false";
          
          
          //* @CON-133046: Alterada regra de identificação dos recursos (COs) válidos de acordo com a entidade e poder
          condicaoRPPS = ((poder in ["CONSOLIDADO"]) ||
                          (poder in ["EXECUTIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"] == false) ) ) ||
                          (poder in ["LEGISLATIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"]) ) ) ||
                          (poder in ["INDIVIDUAL"] && isIndividualRPPS && (codExecucao in ["1111","2111","1121","2121"] == false) ) ||
                          (poder in ["INDIVIDUAL"] && !isIndividualRPPS && isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"]) ) ) ||
                          (poder in ["INDIVIDUAL"] && !isIndividualRPPS && !isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1111","2111"]) ) ) )
          
          //* @CON-140191: Adicionada regra de identificação do poder de acordo com a entidade e marcadores
          condicaoRPPSAux = ((poder in ["CONSOLIDADO"]) ||
                             (poder in ["EXECUTIVO"] && !isLegislativo) ||
                             (poder in ["LEGISLATIVO"] && isLegislativo) ||
                             (poder in ["INDIVIDUAL"] && isIndividualRPPS && isRPPS) ||
                             (poder in ["INDIVIDUAL"] && !isIndividualRPPS) )
          
          //* @CON-140698: Criada regra de identificação dos recursos (COs) e marcadores válidos para o calculo 2, de acordo com a entidade e poder
          condicaoRPPS2Ativo = ((poder in ["CONSOLIDADO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ) ||
                                (poder in ["EXECUTIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ) ||
                                (poder in ["LEGISLATIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ) ||
                                (poder in ["INDIVIDUAL"] && isIndividualRPPS && (codExecucao in ["1111","2111","1121","2121"] == false) ) ||
                                (poder in ["INDIVIDUAL"] && isIndividualLegislativo && (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ||
                                (poder in ["INDIVIDUAL"] && !isIndividualRPPS && !isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ) )
          
          condicaoRPPS2Inativo = ((poder in ["CONSOLIDADO"] && (isRPPS && codExecucao in ["1111","2111","1121","2121"]) ) ||
                                  (poder in ["EXECUTIVO"] && (isRPPS && codExecucao in ["1111","2111"]) ) ||
                                  (poder in ["LEGISLATIVO"] && (isRPPS && codExecucao in ["1121","2121"]) ) ||
                                  (poder in ["INDIVIDUAL"] && isIndividualLegislativo && (isRPPS && codExecucao in ["1121","2121"]) ) ||
                                  (poder in ["INDIVIDUAL"] && !isIndividualLegislativo && (isRPPS && codExecucao in ["1111","2111"]) ) )
          
          if(transfConsorcio == "SIM" || (cdModalidade in ["71","73","74"] == false) ) {
            
            valorRNP = (isRestoNPCMes12) ? (bEmpenhos.valorEmpenhado - bEmpenhos.valorLiquidado) : 0.00;
            
            //? PESSOAL ATIVO
            //? Vencimentos, Vantagens e Outras Despesas Variáveis
            //* @CON-133046: Alterada regra de identificação das naturezas que devem ser consideradas.
            if(!excluiBrutaTceSC && (//? Regra do calculo 1
              ((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : condicaoRPPSAux) &&
               (((naturezaEmpenho =~ /^31..(04|08|11|12|16|17|41|46|49|67|96).*/) && naturezaEmpenho8D in ["31900415"] == false) ||
                (naturezaEmpenho4D in ["3120","3122","3131","3132","3135","3136","3140","3141","3142","3145","3146","3150","3160","3167","3171","3172","3173","3174","3175","3176","3192","3193","3194","3199"]) ||
                (naturezaEmpenho6D in ["319691","339004"]) ||
                (naturezaEmpenho8D in ["31909101","31909102","31909108","31909111","31909114","31909117","31909125","31909126","31909127","31909204","31909211","31909212","31909216","31909217","31909296","31909298","31909401","31909402","31909414","31909415","31909498","31919204","31919296","31919298","31919498"]) ) ) ||
              //? Regra do calculo 2
              ((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS2Ativo) : (condicaoRPPSAux && isAtivoVencimentosVantagens(marcadorRecurso))) &&
               ((naturezaEmpenho =~ /^31..(99).*/) ||
                (naturezaEmpenho6D in ["319591","319592","319594","319692","319694"]) ||
                (naturezaEmpenho8D in ["31909120","31909197","31909199","31909291","31909294","31909299","31909499","31919199","31919291","31919299","31919499"]) ) ) ) ) {
              
              wPessoalAtivoVencimentos += Numeros.arredonda(bEmpenhos.valorLiquidado,2);
              wTotalPessoalAtivoVencimentosRNP += valorRNP;
              naoEncaixeLinha = "true";
              
            }
            
            //? Obrigações Patronais
            //* @CON-133046: Alterada regra de identificação das naturezas que devem ser consideradas.
            if((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : condicaoRPPSAux) &&
               ((naturezaEmpenho =~ /^31..(07|13).*/) ||
                (naturezaEmpenho8D in ["31909207","31909213","31900415","31919151","31919152","31919153","31919154","31919205","31919206","31919207","31919208","31919209","31919210","31919211","31919212","31919213","31919251","31919451"]) ) ) {
              
              wPessoalAtivoObrigacoes += Numeros.arredonda(bEmpenhos.valorLiquidado,2);
              wTotalPessoalAtivoObrigacoesRNP += valorRNP;
              naoEncaixeLinha = "true";
              
            }
            
            
            //? PESSOAL INATIVO
            //? Aposentadorias, Reserva e Reformas
            //* @CON-133046: Alterada regra de identificação das naturezas que devem ser consideradas.
            if(//? Regra do calculo 1
              ((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : condicaoRPPSAux) &&
               ((naturezaEmpenho6D in ["319001","319086","319186"]) ||
                (naturezaEmpenho8D in ["31909109","31909112","31909115","31909118","31909123","31909124","31909128","31909129","31909201","31909286","31909403","31909404"]) ) ) ||
              //? Regra do calculo 2
              ((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS2Inativo) : (condicaoRPPSAux && isAtivoVencimentosVantagens(marcadorRecurso))) &&
               ((naturezaEmpenho =~ /^31..(99).*/) ||
                (naturezaEmpenho6D in ["319591","319592","319594","319692","319694"]) ||
                (naturezaEmpenho8D in ["31909120","31909197","31909199","31909291","31909294","31909299","31909499","31919199","31919291","31919299","31919499"]) ) ) ) {
              
              wPessoalInativoAposentadorias += Numeros.arredonda(bEmpenhos.valorLiquidado,2);
              wTotalPessoalInativoAposentadoriasRNP += valorRNP;
              naoEncaixeLinha = "true";
              
            }
            
            //? Pensões
            //* @CON-133046: Alterada regra de identificação das naturezas que devem ser consideradas.
            if((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : condicaoRPPSAux) &&
               ((naturezaEmpenho6D in ["319003"]) ||
                (naturezaEmpenho8D in ["31909110","31909113","31909116","31909119","31909130","31909131","31909136","31909137","31909203","31909406","31909413"]) ) ) {
              
              wPessoalInativoPensoes += Numeros.arredonda(bEmpenhos.valorLiquidado,2);
              wTotalPessoalInativoPensoesRNP += valorRNP;
              naoEncaixeLinha = "true";
              
            }
            
            //* @CON-143640: TCE-SC (6360): no e-Sfinge todo o grupo 1 é Despesa Bruta. O que não caiu em nenhuma linha acima vai para Vencimentos
            if(isEstadualEF && naoEncaixeLinha == "false" && naturezaEmpenho2D == "31" && !excluiBrutaTceSC &&
               (usaConfigSTN ? condicaoRPPS : condicaoRPPSAux) ) {
              
              wPessoalAtivoVencimentos += Numeros.arredonda(bEmpenhos.valorLiquidado,2);
              wTotalPessoalAtivoVencimentosRNP += valorRNP;
              naoEncaixeLinha = "true";
              
            }
            
            //? Outras despesas de pessoal decorrentes de contratos de terceirização (§ 1º do art. 18 da LRF)
            //* @CON-111009: Alterada regra das naturezas que devem ser consideradas.
            if((naturezaEmpenho =~ /^33..(34).*/) ||
               (!isEstadualEF && naturezaEmpenho8D in ["33909134","33909234"]) ) {
              
              wOutrasDespesasPessoalTerceirizacao += Numeros.arredonda(bEmpenhos.valorLiquidado,2);
              wTotalOutrasDespesasPessoalTerceirizacaoRNP += valorRNP;
              naoEncaixeLinha = "true";
              
            }
            
            
            listaFontes = (poder in ["LEGISLATIVO"] ? ["800","801","804"] : ["800","801","803","804"]);
            if(poder in ["CONSOLIDADO"] || !isRPPS) {
              listaFontes << "604"
              listaFontes << "605"
            }
            
            //? Indenizações por Demissão e Incentivos à Demissão Voluntária
            //* @CON-128430: Criada regra para os marcadores referente a remuneração
            if((naturezaEmpenho =~ /^31..(94).*/) &&
               (isEstadualEF ? (usaConfigSTN ? condicaoRPPS : condicaoRPPSAux) : //* @CON-143640: TCE-SC (6367): todo o elemento 94, sem filtro de fonte
                (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes == false) : (condicaoRPPSAux && !isMarcadoresRPPS && !isMarcadoresRemuneracao))) ) {
              
              wIndenizacoesDemissaoVoluntaria += Numeros.arredonda(bEmpenhos.valorLiquidado,2);
              wTotalIndenizacoesDemissaoVoluntariaRNP += valorRNP;
              if(!(naturezaEmpenho2D == "31" && cdElemento == "94")) { naoEncaixeLinha = "true"; }
              
            }
            
            //? Decorrentes de Decisão Judicial de período anterior ao da apuração
            if(((naturezaEmpenho =~ /^31..(91).*/) &&
                (isEstadualEF ? (usaConfigSTN ? condicaoRPPS : condicaoRPPSAux) : //* @CON-143640: TCE-SC (6368): todo o elemento 91, sem filtro de fonte
                 (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes == false) : (condicaoRPPSAux && !isMarcadoresRPPS && !isMarcadoresRemuneracao))) ) ||
               (!isEstadualEF && naturezaEmpenho8D in ["33909134"] &&
                (usaConfigSTN ? (condicaoRPPS && fonteDestinacao.subTexto(1,3) in ["604","605"] == false) : (condicaoRPPSAux && !isMarcadoresRPPS && !isMarcadoresRemuneracao)) ) ) {
              
              wDecorrentesDecisaoJudicial += Numeros.arredonda(bEmpenhos.valorLiquidado,2);
              wTotalDecorrentesDecisaoJudicialRNP += valorRNP;
              naoEncaixeLinha = "true";
              
            }
            
            //? Despesas de Exercícios Anteriores de período anterior ao da apuração
            if((isEstadualEF ? (naturezaEmpenho2D == "31" && (isRestoNPCMes12 ? cdElemento == "92" : cdElemento4D == "9297") && (usaConfigSTN ? condicaoRPPS : condicaoRPPSAux) && !(fonteTceSC in ["800","801","802"] && coTceSC in (legTceSC ? ["1121","2121"] : ["1111","2111"]))) : //* @CON-143640: TCE-SC (6369): 92.97 (no 3º quadrimestre, todo o 92), exceto FR 800, 801 e 802 com CO 1111 e 2111 (Legislativo: 1121 e 2121)
                (isRestoNPCMes12 &&
                 (((naturezaEmpenho =~ /^31..(92).*/) &&
                   (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes == false) : (condicaoRPPSAux && !isMarcadoresRPPS && !isMarcadoresRemuneracao)) ) ||
                  (naturezaEmpenho8D in ["33909234"] &&
                   (usaConfigSTN ? (condicaoRPPS && fonteDestinacao.subTexto(1,3) in ["604","605"] == false) : (condicaoRPPSAux && !isMarcadoresRPPS && !isMarcadoresRemuneracao))) ))) ) {
              
              wDespesasExerciciosAnteriores += Numeros.arredonda(bEmpenhos.valorLiquidado,2);
              wTotalDespesasExerciciosAnterioresRNP += (isEstadualEF && !legTceSC && cdElemento4D != "9297") ? 0.0 : valorRNP; //* @CON-143640: TCE-SC (914131): no RPNP o Executivo deduz só o 92.97 e o Legislativo todo o 92
              naoEncaixeLinha = "true";
              
            }
            
            //? Agentes Comunitários de Saúde e de Combate às Endemias com Recursos Vinculados (CF, art. 198, §11)
            //* @CON-143640: TCE-SC: liquidado (922006) = grupo 1, exceto 08.01, 08.05, 08.09, 08.56, 11.07, 91, 92.97 e 94; RPNP (914131) = grupo 1, exceto 08.01, 08.05, 08.09, 08.56, 11.07
            acsLiqTceSC = (naturezaEmpenho2D in ["31"] && !excluiBrutaTceSC && (cdElemento in ["91","94"]) == false && cdElemento4D != "9297");
            if((isEstadualEF ? //* (o Legislativo não tem essa dedução)
                (naturezaEmpenho2D in ["31"] && !excluiBrutaTceSC && !legTceSC) :
                ((naturezaEmpenho2D in ["31"]) ||
                 (naturezaEmpenho =~ /^33..34.*/) ||
                 (naturezaEmpenho8D in ["33909134","33909234"]))) &&
               (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in ["604"]) : (condicaoRPPSAux && isRemuneracaoACSACE(marcadorRecurso))) ) {
              
              wDespesasVantagensAgentes += (isEstadualEF && !acsLiqTceSC) ? 0.0 : Numeros.arredonda(bEmpenhos.valorLiquidado,2);
              wTotalDespesasVantagensAgentesRNP += valorRNP;
              naoEncaixeLinha = "true";
              
            }
            
            //? Parcela dedutível referente ao piso salarial do Enfermeiro, Técnico de Enfermagem, Auxiliar de Enfermagem e Parteira (ADCT, art. 38, §2º)
            //* @CON-143640: TCE-SC: liquidado (923380) = grupo 1, exceto 08.01, 08.03, 08.09, 08.56, 11.07, 91, 92.97 e 94; RPNP (914131) = grupo 1, exceto 08.01, 08.05, 08.09, 08.56, 11.07
            pisoLiqTceSC = (naturezaEmpenho2D in ["31"] && (cdElemento4D in ["0801","0803","0809","0856","1107"]) == false && (cdElemento in ["91","94"]) == false && cdElemento4D != "9297");
            pisoRNPTceSC = (naturezaEmpenho2D in ["31"] && !excluiBrutaTceSC);
            if((isEstadualEF ? //* (o Legislativo não tem essa dedução)
                (!legTceSC && (pisoLiqTceSC || pisoRNPTceSC)) :
                ((naturezaEmpenho2D in ["31"]) ||
                 (naturezaEmpenho =~ /^33..34.*/) ||
                 (naturezaEmpenho8D in ["33909134","33909234"]))) &&
               (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in ["605"]) : (condicaoRPPSAux && isProfissionaisEnfermagem(marcadorRecurso))) ) {
              
              percentual = (isEstadualEF ? 1.0 : (isExercAtual ? 0.72 : 0.81)); //* @CON-143640: TCE-SC: valor cheio; o limite de XX% da receita da FR 605 é aplicado depois
              wDespesasPisoEnfermagem += (isEstadualEF && !pisoLiqTceSC) ? 0.0 : Numeros.arredonda(bEmpenhos.valorLiquidado * percentual,2);
              wTotalDespesasPisoEnfermagemRNP += (isEstadualEF && !pisoRNPTceSC) ? 0.0 : valorRNP;
              naoEncaixeLinha = "true";
              
            }
            
            
            //* @CON-138946: Alterada regra da linha, para identificação dos recursos (COs) válidos de acordo com a entidade e poder
            listaFontes = (!isLegislativo ? ["800","801","802","803","804"] : ["800","801","802","804"]);
            if(naturezaEmpenho =~ /^31..(86|91|92|94).*/) { listaFontes.remove("802") }
            if(isRPPS && poder in ["LEGISLATIVO"]){ listaFontes.remove("804") }
            if(poder in ["CONSOLIDADO","EXECUTIVO"] || isIndividualRPPS){ listaFontes.remove("804") }
            
            condicaoRPPS = ((poder in ["CONSOLIDADO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"]) ) ) ||
                            (poder in ["EXECUTIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111"]) ) ) ||
                            (poder in ["LEGISLATIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"]) ) ) ||
                            (poder in ["INDIVIDUAL"] && isIndividualRPPS && (codExecucao in ["1111","2111","1121","2121"]) ) ||
                            (poder in ["INDIVIDUAL"] && !isIndividualRPPS && isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"]) ) ) ||
                            (poder in ["INDIVIDUAL"] && !isIndividualRPPS && !isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1111","2111"]) ) ) )
            
            //? Inativos e Pensionistas com Recursos Vinculados
            if(isEstadualEF ? //* @CON-143640: TCE-SC (6370): elementos 01, 03 e 92, FR 800, 801 e 802; Executivo: CO 1111 e 2111, sem o 92.97; Legislativo: CO 1121 e 2121, com o 92.97
               (naturezaEmpenho2D == "31" && (cdElemento in ["01","03"] || (cdElemento == "92" && (legTceSC || cdElemento4D != "9297"))) && (usaConfigSTN ? condicaoRPPS : condicaoRPPSAux) && fonteTceSC in ["800","801","802"] && coTceSC in (legTceSC ? ["1121","2121"] : ["1111","2111"])) :
               ((naturezaEmpenho =~ /^31..(01|03|86|91|92|94).*/) &&
                (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes) : (condicaoRPPSAux && isMarcadoresRPPS))) ) {
              
              wInativosPensionistasRecursoVinculado += Numeros.arredonda(bEmpenhos.valorLiquidado,2);
              wTotalInativosPensionistasRecursoVinculadoRNP += valorRNP;
              naoEncaixeLinha = "true";
              
            }
            
            //? @CON-133046: Removida regra do "naoEncaixeLinha" para 2026, a fim de considerar as naturezas com recursos específicos da linha
            //CONDIÇÃO ADICIONADA PELO ALLAN, PARA CONSIDERAR TUDO QUE COMEÇA COM 31 E NÃO FOI CONSIDERADO EM OUTRAS LINHAS
            // if(naoEncaixeLinha == "false" && naturezaEmpenho2D == "31" && mapConfigSTN[recurso] && condicaoRPPS){
            
            //   if(cdElemento in ["04"] && bEmpenhos.empenho.exercicio.ano < exercicio) continue;
            
            //   wPessoalAtivoVencimentos += Numeros.arredonda(bEmpenhos.valorLiquidado,2)
            //   wTotalPessoalAtivoVencimentosRNP += valorRNP;
            //   naoEncaixeLinha = "true";
            // }
            
            wPessoalAtivo = wPessoalAtivoObrigacoes + wPessoalAtivoVencimentos;
            wPessoalInativo = wPessoalInativoAposentadorias + wPessoalInativoPensoes;
            wDespesaBrutaPessoal = wPessoalAtivo + wPessoalInativo + wOutrasDespesasPessoalTerceirizacao + wDespesaPessoalNaoExecutadaOrc;
            wDespesaNaoComputadas = wIndenizacoesDemissaoVoluntaria + wDecorrentesDecisaoJudicial + wDespesasExerciciosAnteriores + wInativosPensionistasRecursoVinculado + wDespesasVantagensAgentes + wDespesasPisoEnfermagem + wPensionistas;
            wDespesaLiquidaComPessoal = wDespesaBrutaPessoal - wDespesaNaoComputadas;
            
            mapaGastoPessoal[chavePessoal] = [
              exercicioAno: bEmpenhos.exercicio.ano,
              mes: bEmpenhos.mes,
              despesaBrutaPessoal: mapaGastoPessoal[chavePessoal].despesaBrutaPessoal + wDespesaBrutaPessoal,
              pessoalAtivo: mapaGastoPessoal[chavePessoal].pessoalAtivo + wPessoalAtivo,
              pessoalAtivoVencimentos: mapaGastoPessoal[chavePessoal].pessoalAtivoVencimentos + wPessoalAtivoVencimentos,
              pessoalAtivoObrigacoes: mapaGastoPessoal[chavePessoal].pessoalAtivoObrigacoes + wPessoalAtivoObrigacoes,
              pessoalInativo: mapaGastoPessoal[chavePessoal].pessoalInativo + wPessoalInativo,
              pessoalInativoAposentadorias: mapaGastoPessoal[chavePessoal].pessoalInativoAposentadorias + wPessoalInativoAposentadorias,
              pessoalInativoPensoes: mapaGastoPessoal[chavePessoal].pessoalInativoPensoes + wPessoalInativoPensoes,
              outrasDespesasPessoalTerceirizacao: mapaGastoPessoal[chavePessoal].outrasDespesasPessoalTerceirizacao + wOutrasDespesasPessoalTerceirizacao,
              outrasDespesasPessoalTerceirizacaoExceto34: mapaGastoPessoal[chavePessoal].outrasDespesasPessoalTerceirizacaoExceto34 + 0.0,
              despesaPessoalNaoExecutadaOrcamentariamente: mapaGastoPessoal[chavePessoal].despesaPessoalNaoExecutadaOrcamentariamente + wDespesaPessoalNaoExecutadaOrc,
              despesaNaoComputadas: mapaGastoPessoal[chavePessoal].despesaNaoComputadas + wDespesaNaoComputadas,
              indenizacoesDemissaoVoluntaria: mapaGastoPessoal[chavePessoal].indenizacoesDemissaoVoluntaria + wIndenizacoesDemissaoVoluntaria,
              decorrentesDecisaoJudicial: mapaGastoPessoal[chavePessoal].decorrentesDecisaoJudicial + wDecorrentesDecisaoJudicial,
              despesasExerciciosAnteriores: mapaGastoPessoal[chavePessoal].despesasExerciciosAnteriores + wDespesasExerciciosAnteriores,
              inativosPensionistasRecursoVinculado: mapaGastoPessoal[chavePessoal].inativosPensionistasRecursoVinculado + wInativosPensionistasRecursoVinculado,
              despesasVantagensAgentes: mapaGastoPessoal[chavePessoal].despesasVantagensAgentes + wDespesasVantagensAgentes,
              despesasPisoEnfermagem: mapaGastoPessoal[chavePessoal].despesasPisoEnfermagem + wDespesasPisoEnfermagem,
              pensionistas: mapaGastoPessoal[chavePessoal].pensionistas + wPensionistas,
              despesaLiquidaComPessoal: mapaGastoPessoal[chavePessoal].despesaLiquidaComPessoal + wDespesaLiquidaComPessoal,
              despesaComPessoalRecursosProprios: mapaGastoPessoal[chavePessoal].despesaComPessoalRecursosProprios + 0.0,
              despesaTotalComPessoal: mapaGastoPessoal[chavePessoal].despesaTotalComPessoal + 0.0,
              outrasDeducoes: mapaGastoPessoal[chavePessoal].outrasDeducoes + 0.0
            ]
            
            wPessoalAtivoVencimentos = 0.0;
            wPessoalAtivoObrigacoes = 0.0;
            wPessoalInativoAposentadorias = 0.0;
            wPessoalInativoPensoes = 0.0;
            wOutrasDespesasPessoalTerceirizacao = 0.0;
            wDespesaPessoalNaoExecutadaOrc = 0.0;
            wIndenizacoesDemissaoVoluntaria = 0.0;
            wDecorrentesDecisaoJudicial = 0.0;
            wDespesasExerciciosAnteriores = 0.0;
            wInativosPensionistasRecursoVinculado = 0.0;
            wDespesasVantagensAgentes = 0.0;
            wDespesasPisoEnfermagem = 0.0;
            wPensionistas = 0.0;
            
          } // Fim condição 71
          
          //? DESPESA COM PESSOAL EXECUTADA EM CONSÓRCIOS PÚBLICOS
          if(bEmpenhos.valorPago != 0 && naturezaEmpenho.subTexto(0,4) == "3171") {
            
            chaveConsorcio = [nome: bEmpenhos.empenho.credor.nome];
            if(!mapConsorcios[chaveConsorcio]){ criaMapaConsorcio(chaveConsorcio) }
            
            //? PESSOAL ATIVO
            //? Vencimentos, Vantagens e Outras Despesas Variáveis
            if((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : true) &&
               ((naturezaEmpenho =~ /^31..(04|08|11|12|16|17|41|46|49|67|96|99).*/) ||
                (naturezaEmpenho4D in ["3120","3122","3131","3132","3135","3136","3140","3141","3142","3145","3146","3150","3160","3167","3171","3172","3173","3174","3175","3176","3192","3193","3194","3199"]) ||
                (naturezaEmpenho6D in ["319591","319592","319594","319691","319692","319694","339004"] && naturezaEmpenho8D in ["31900415"] == false) ||
                (naturezaEmpenho8D in ["31909101","31909102","31909108","31909111","31909114","31909117","31909120","31909125","31909126","31909127","31909197","31909199","31909204","31909211","31909212","31909216","31909217","31909291","31909294","31909296","31909298","31909299","31909401","31909402","31909414","31909415","31909498","31909499","31919199","31919204","31919291","31919296","31919298","31919299","31919498","31919499"]) ) ) {
              
              naoEncaixeLinha = "true";
              mapConsorcios[chaveConsorcio] << [ pessoalAtivoTransferidoConsorcio: mapConsorcios[chaveConsorcio].pessoalAtivoTransferidoConsorcio + Numeros.arredonda(bEmpenhos.valorPago,2) ]
              
            }
            
            //? Obrigações Patronais
            if((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : true) &&
               ((naturezaEmpenho =~ /^31..(07|13).*/) ||
                (naturezaEmpenho8D in ["31909207","31909213","31900415","31919151","31919152","31919153","31919154","31919205","31919206","31919207","31919208","31919209","31919210","31919211","31919212","31919213","31919251","31919451"]) ) ) {
              
              naoEncaixeLinha = "true";
              mapConsorcios[chaveConsorcio] << [ pessoalAtivoTransferidoConsorcio: mapConsorcios[chaveConsorcio].pessoalAtivoTransferidoConsorcio + Numeros.arredonda(bEmpenhos.valorPago,2) ]
              
            }
            
            //? Outras despesas de pessoal decorrentes de contratos de terceirização (§ 1º do art. 18 da LRF)
            if(((naturezaEmpenho =~ /^33..(34).*/) ||
                (naturezaEmpenho8D in ["33909134","33909234"]) ) ) {
              
              naoEncaixeLinha = "true";
              mapConsorcios[chaveConsorcio] << [ outrasDespesasTransferidoConsorcio: mapConsorcios[chaveConsorcio].outrasDespesasTransferidoConsorcio + Numeros.arredonda(bEmpenhos.valorPago,2) ]
              
            }
            
            
            listaFontes = (poder in ["LEGISLATIVO"] ? ["800","801","804"] : ["800","801","803","804"]);
            if(poder in ["CONSOLIDADO"] || !isRPPS) {
              listaFontes << "604"
              listaFontes << "605"
            }
            
            //? Indenizações por Demissão e Incentivos à Demissão Voluntária
            if((naturezaEmpenho =~ /^33..(94).*/) &&
               (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes == false) : (!isMarcadoresRPPS && !isMarcadoresRemuneracao)) ) {
              
              if(!(naturezaEmpenho2D == "31" && cdElemento == "94")) { naoEncaixeLinha = "true"; }
              mapConsorcios[chaveConsorcio] << [ indenizacoesTransferidoConsorcio: mapConsorcios[chaveConsorcio].indenizacoesTransferidoConsorcio + Numeros.arredonda(bEmpenhos.valorPago,2) ]
              
            }
            
            //? Decorrentes de Decisão Judicial de período anterior ao da apuração
            if((((naturezaEmpenho =~ /^31..(91).*/) &&
                 (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes == false) : (!isMarcadoresRPPS && !isMarcadoresRemuneracao))) ||
                (naturezaEmpenho8D in ["33909134"] &&
                 (usaConfigSTN ? (condicaoRPPS && fonteDestinacao.subTexto(1,3) in ["604","605"] == false) : (!isMarcadoresRPPS && !isMarcadoresRemuneracao))) ) ) {
              
              naoEncaixeLinha = "true";
              mapConsorcios[chaveConsorcio] << [ decisaoJudicialTransferidoConsorcio: mapConsorcios[chaveConsorcio].decisaoJudicialTransferidoConsorcio + Numeros.arredonda(bEmpenhos.valorPago,2) ]
              
            }
            
            //? Despesas de Exercícios Anteriores de período anterior ao da apuração
            if(isRestoNPCMes12 &&
               (((naturezaEmpenho =~ /^31..(92).*/) &&
                 (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes == false) : (!isMarcadoresRPPS && !isMarcadoresRemuneracao))) ||
                (naturezaEmpenho8D in ["33909234"] &&
                 (usaConfigSTN ? (condicaoRPPS && fonteDestinacao.subTexto(1,3) in ["604","605"] == false) : (!isMarcadoresRPPS && !isMarcadoresRemuneracao))) ) ) {
              
              naoEncaixeLinha = "true";
              mapConsorcios[chaveConsorcio] << [ despesaNaoExecutadaTransferidoConsorcio: mapConsorcios[chaveConsorcio].despesaNaoExecutadaTransferidoConsorcio + Numeros.arredonda(bEmpenhos.valorPago,2) ]
              
            }
            
            //? @CON-133046: Removida regra do "naoEncaixeLinha" para 2026, a fim de considerar as naturezas com recursos específicos da linha
            // CONDIÇÃO ADICIONADA PELO ALLAN, PARA CONSIDERAR TUDO QUE COMEÇA COM 31 E NÃO FOI CONSIDERADO EM OUTRAS LINHAS
            // if(naoEncaixeLinha == "false" && naturezaEmpenho2D == "31"){
            //   if(cdElemento in ["04"] && bEmpenhos.empenho.exercicio.ano < exercicio) continue;
            //   mapConsorcios[chaveConsorcio] << [ pessoalAtivoTransferidoConsorcio: mapConsorcios[chaveConsorcio].pessoalAtivoTransferidoConsorcio + Numeros.arredonda(bEmpenhos.valorPago,2) ]
            // }
            
          } // FIM Consórcio
          
        } // FIM DADOS DE EMPENHOS
        
        
        //! -------------------------DADOS DE REGISTRO CONTÁBIL -------------------------
        valorOutrasDespesasTerceirizacao = 0.0;
        valorDespesaPessoalNaoExecutadaOrc = 0.0;
        valorInativosPensionistas = 0.0;
        
        configPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id = $entidade and exercicio.ano = $exerc", campos: "configuracao.id", primeiro: true).configuracao?.id?:0;
        parametrosRegContabil = [exercicio: exerc, entidadeId: entidade, configuracaoPlanoContasId: configPlanoContas]
        
        fonteRegistroContabil = Dados.contabilidade.v1.registroContabil;
        camposRegistroContabil = "tipo, data, valor, conta(mascara, tipo), identificacao";
        filtroRegistroContabil = "exercicio.ano = $exerc and identificacao.tipo = 'D' and data >= $exerc-${String.format("%02d",mesLoop)}-01 and data <= ${utilitarios.ultimoDiaMes(mesLoop,exerc).formatar('yyyy-MM-dd')}"
        filtroRegistroContabil += " and (conta.mascara like '86332%' or conta.mascara like '86331%')";
        
        
        dadosRegistroContabil = fonteRegistroContabil.busca(campos: camposRegistroContabil,
                                                            criterio: filtroRegistroContabil,
                                                            parametros: parametrosRegContabil)
        
        for(itemRegistroContabil in dadosRegistroContabil) {
          
          //? Outras Despesas de Pessoal Decorrentes de Contratos de Terceirização ou de Contratação de Forma Indireta
          if(itemRegistroContabil.conta.mascara.take(5) == "86332"){
            valorOutrasDespesasTerceirizacao += (itemRegistroContabil.tipo == "C" ? itemRegistroContabil.valor : itemRegistroContabil.valor * -1);
          }
          
          //? Despesa com Pessoal não Executada Orçamentariamente
          //? @CON-141275: considerando na emissão Executivo, Consolidado ou Individual e que não seja legislativo
          if(poder in ["CONSOLIDADO","EXECUTIVO"] ||
             (poder in ["INDIVIDUAL"] && !isIndividualLegislativo)){
            if(itemRegistroContabil.conta.mascara.take(5) == "86331" && (isEstadualEF || itemRegistroContabil.tipo == "C") && itemRegistroContabil.identificacao == "D"){
              valorDespesaPessoalNaoExecutadaOrc += (itemRegistroContabil.tipo == "C" ? itemRegistroContabil.valor : itemRegistroContabil.valor * -1); //* @CON-143640: TCE-SC (821004): crédito menos débito da 8.6.3.3.1
            }
          }
        }
        
        chave = [ exercicioAnoMes: "" + exerc + mesLoop ];
        if(mapaGastoPessoal[chave]){
          mapaGastoPessoal[chave] << [
            outrasDespesasPessoalTerceirizacao: mapaGastoPessoal[chave].outrasDespesasPessoalTerceirizacao + valorOutrasDespesasTerceirizacao,
            despesaPessoalNaoExecutadaOrcamentariamente: mapaGastoPessoal[chave].despesaPessoalNaoExecutadaOrcamentariamente + valorDespesaPessoalNaoExecutadaOrc,
            despesaBrutaPessoal: mapaGastoPessoal[chave].despesaBrutaPessoal + valorOutrasDespesasTerceirizacao + valorDespesaPessoalNaoExecutadaOrc,
            inativosPensionistasRecursoVinculado: mapaGastoPessoal[chave].inativosPensionistasRecursoVinculado - valorInativosPensionistas,
            despesaNaoComputadas: mapaGastoPessoal[chave].despesaNaoComputadas - valorInativosPensionistas,
            despesaLiquidaComPessoal: mapaGastoPessoal[chave].despesaLiquidaComPessoal + valorOutrasDespesasTerceirizacao + valorDespesaPessoalNaoExecutadaOrc - valorInativosPensionistas,
            despesaTotalComPessoal: mapaGastoPessoal[chave].despesaTotalComPessoal + valorOutrasDespesasTerceirizacao + valorDespesaPessoalNaoExecutadaOrc - valorInativosPensionistas
          ];
        }
      } // mesLoop
    } // exerc
  } // entidade
  
  
  //! -------------------------DADOS DE RESTOS A PAGAR -------------------------
  if(params.emissao == "ATE" && mes != 12) {
    
    fonteBalanceteRestosMensal = Dados.contabilidade.v1.balanceteRestosMensal;
    camposBalanceteRestosMensal  = "exercicio.ano,entidade.id,mes,empenho.contratoRateio.id,empenho.exercicio.ano,exercicioOrigem,";
    camposBalanceteRestosMensal += "empenho.despesa.natureza.numero,empenho.natureza.numero,empenho.recursoVinculo.recurso(marcadores,numero),";
    camposBalanceteRestosMensal += "valorInscritoRestosPagarNaoProcessados,valorInscritoRestosPagarNaoProcessadosEmLiquidacao,valorCanceladoRestosPagarNaoProcessados,valorCanceladoRestosPagarNaoProcessadosEmLiquidacao";
    ordenacaoBalanceteRestosMensal = "exercicio.ano asc, mes asc";
    
    criterioBalanceteRestosMensal = "exercicio.ano = $exercicio and (empenho.naturezaDespesa.numero like '31%' or empenho.naturezaDespesa.numero like '33%')"
    
    if(transfConsorcio == "NAO"){ criterioBalanceteRestosMensal += " and empenho.naturezaDespesa.numero not like '__71%' and empenho.naturezaDespesa.numero not like '__73%' and empenho.naturezaDespesa.numero not like '__74%'" }
    
    for(entidade in listaEntidade){
      listMeses = getListaMeses(exercicio);
      
      for(mesLoop in 1..mes){
        if(mesLoop in listMeses == false) continue;
        
        newCriterioBalanceteRestosMensal = criterioBalanceteRestosMensal.concat(" and entidade.id = $entidade and mes = $mesLoop")
        
        dadosBalanceteRestosMensal = fonteBalanceteRestosMensal.busca(campos: camposBalanceteRestosMensal,
                                                                      criterio: newCriterioBalanceteRestosMensal,
                                                                      ordenacao: ordenacaoBalanceteRestosMensal);
        
        percorrer(dadosBalanceteRestosMensal){ restoPagar ->
          
          if(restoPagar.exercicioOrigem < exercicioAnt){continuar();}
          
          marcadorRecurso = restoPagar.empenho.recursoVinculo.recurso.marcadores;
          isMarcadoresRPPS = (isPlanoPrevidenciario(marcadorRecurso) || isPlanoFinanceiro(marcadorRecurso) || isDemaisRecursosPrevidenciarios(marcadorRecurso) || isPessoalNaoComputado(marcadorRecurso))
          isMarcadoresRemuneracao = (isRemuneracaoACSACE(marcadorRecurso) || isRemuneracaoAgentesComunitarios(marcadorRecurso))
          
          recurso = restoPagar.empenho.recursoVinculo.recurso.numero;
          fonteDestinacao = usaConfigSTN && mapConfigSTN[recurso] ? mapConfigSTN[recurso].fonteDestinacao.subTexto(1,3) : "";
          codExecucao = (usaConfigSTN && mapConfigSTN[recurso] ? mapConfigSTN[recurso].codExecucao : "");
          //* @CON-143640: TCE-SC: fonte e CO lidos do número do recurso (idExercicio + FR + CO), como o e-Sfinge recebe
          recursoTceSC = (recurso ?: "").toString().replaceAll(/\D/, "");
          fonteTceSC = (recursoTceSC.length() >= 8 ? recursoTceSC.substring(1,4) : fonteDestinacao);
          coTceSC = (recursoTceSC.length() >= 8 ? recursoTceSC.substring(4,8) : codExecucao);
          
          isLegislativo = mapEntidades[restoPagar.entidade.id].natureza == 1066 ? true : false;
          isRPPS = mapEntidades[restoPagar.entidade.id].rpps?:false;
          //* @CON-143640: TCE-SC: despesa do Poder Legislativo (Câmara, ou RPPS com CO 1121/2121) segue a planilha PESSOAL - LEGISLATIVO 6%
          legTceSC = (isLegislativo || (isRPPS && coTceSC in ["1121","2121"]));
          
          isExercAtual = restoPagar.exercicio.ano == exercicio ? true : false;
          
          naturezaEmpenho = restoPagar.empenho.natureza.numero;
          naturezaEmpenho2D = naturezaEmpenho.subTexto(0,2);
          naturezaEmpenho4D = naturezaEmpenho.subTexto(0,4);
          naturezaEmpenho6D = naturezaEmpenho.subTexto(0,6);
          naturezaEmpenho8D = naturezaEmpenho.subTexto(0,8);
          cdElemento = naturezaEmpenho.subTexto(4,2);
          cdElemento4D = naturezaEmpenho.subTexto(4,4);
          //* @CON-143640: TCE-SC: o e-Sfinge não considera 08.01, 08.05, 08.09, 08.56, 11.07 nem o 3.3.90.04 na Despesa Bruta
          excluiBrutaTceSC = isEstadualEF && ((naturezaEmpenho2D == "31" && cdElemento4D in ["0801","0805","0809","0856","1107"]) || naturezaEmpenho6D == "339004");
          naturezaDescricao = restoPagar.empenho.natureza.descricao.minusculo;
          
          naoEncaixeLinha = "false";
          
          
          //* @CON-133046: Alterada regra de identificação dos recursos (COs) válidos de acordo com a entidade e poder
          condicaoRPPS = ((poder in ["CONSOLIDADO"]) ||
                          (poder in ["EXECUTIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"] == false) ) ) ||
                          (poder in ["LEGISLATIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"]) ) ) ||
                          (poder in ["INDIVIDUAL"] && isIndividualRPPS && (codExecucao in ["1111","2111","1121","2121"] == false) ) ||
                          (poder in ["INDIVIDUAL"] && !isIndividualRPPS && isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"]) ) ) ||
                          (poder in ["INDIVIDUAL"] && !isIndividualRPPS && !isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1111","2111"]) ) ) )
          
          //* @CON-140191: Adicionada regra de identificação do poder de acordo com a entidade e marcadores
          condicaoRPPSAux = ((poder in ["CONSOLIDADO"]) ||
                             (poder in ["EXECUTIVO"] && !isLegislativo) ||
                             (poder in ["LEGISLATIVO"] && isLegislativo) ||
                             (poder in ["INDIVIDUAL"] && isIndividualRPPS && isRPPS) ||
                             (poder in ["INDIVIDUAL"] && !isIndividualRPPS) )
          
          //* @CON-140698: Criada regra de identificação dos recursos (COs) e marcadores válidos para o calculo 2, de acordo com a entidade e poder
          condicaoRPPS2Ativo = ((poder in ["CONSOLIDADO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ) ||
                                (poder in ["EXECUTIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ) ||
                                (poder in ["LEGISLATIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ) ||
                                (poder in ["INDIVIDUAL"] && isIndividualRPPS && (codExecucao in ["1111","2111","1121","2121"] == false) ) ||
                                (poder in ["INDIVIDUAL"] && isIndividualLegislativo && (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ||
                                (poder in ["INDIVIDUAL"] && !isIndividualRPPS && !isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ) )
          
          condicaoRPPS2Inativo = ((poder in ["CONSOLIDADO"] && (isRPPS && codExecucao in ["1111","2111","1121","2121"]) ) ||
                                  (poder in ["EXECUTIVO"] && (isRPPS && codExecucao in ["1111","2111"]) ) ||
                                  (poder in ["LEGISLATIVO"] && (isRPPS && codExecucao in ["1121","2121"]) ) ||
                                  (poder in ["INDIVIDUAL"] && isIndividualLegislativo && (isRPPS && codExecucao in ["1121","2121"]) ) ||
                                  (poder in ["INDIVIDUAL"] && !isIndividualLegislativo && (isRPPS && codExecucao in ["1111","2111"]) ) )
          
          //? PESSOAL ATIVO
          //? Vencimentos, Vantagens e Outras Despesas Variáveis
          //* @CON-133046: Alterada regra de identificação das naturezas que devem ser consideradas.
          if(!excluiBrutaTceSC && (//? Regra do calculo 1
            ((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : condicaoRPPSAux) &&
             (((naturezaEmpenho =~ /^31..(04|08|11|12|16|17|41|46|49|67|96).*/) && naturezaEmpenho8D in ["31900415"] == false) ||
              (naturezaEmpenho4D in ["3120","3122","3131","3132","3135","3136","3140","3141","3142","3145","3146","3150","3160","3167","3171","3172","3173","3174","3175","3176","3192","3193","3194","3199"]) ||
              (naturezaEmpenho6D in ["319691","339004"]) ||
              (naturezaEmpenho8D in ["31909101","31909102","31909108","31909111","31909114","31909117","31909125","31909126","31909127","31909204","31909211","31909212","31909216","31909217","31909296","31909298","31909401","31909402","31909414","31909415","31909498","31919204","31919296","31919298","31919498"]) ) ) ||
            //? Regra do calculo 2
            ((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS2Ativo) : (condicaoRPPSAux && isAtivoVencimentosVantagens(marcadorRecurso))) &&
             ((naturezaEmpenho =~ /^31..(99).*/) ||
              (naturezaEmpenho6D in ["319591","319592","319594","319692","319694"]) ||
              (naturezaEmpenho8D in ["31909120","31909197","31909199","31909291","31909294","31909299","31909499","31919199","31919291","31919299","31919499"]) ) ) ) ) {
            
            naoEncaixeLinha = "true";
            wPessoalAtivoVencimentosRNPCancelado = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2);
            wTotalPessoalAtivoVencimentosRNP += Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2) - wPessoalAtivoVencimentosRNPCancelado;
            
          }
          
          //? Obrigações Patronais
          //* @CON-133046: Alterada regra de identificação das naturezas que devem ser consideradas.
          if((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : condicaoRPPSAux) &&
             ((naturezaEmpenho =~ /^31..(07|13).*/) ||
              (naturezaEmpenho8D in ["31909207","31909213","31900415","31919151","31919152","31919153","31919154","31919205","31919206","31919207","31919208","31919209","31919210","31919211","31919212","31919213","31919251","31919451"]) ) ) {
            
            naoEncaixeLinha = "true";
            wPessoalAtivoObrigacoesRNPCancelado = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2);
            wTotalPessoalAtivoObrigacoesRNP += Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2) - wPessoalAtivoObrigacoesRNPCancelado;
            
          }
          
          //? PESSOAL INATIVO
          //? Aposentadorias, Reserva e Reformas
          //* @CON-133046: Alterada regra de identificação das naturezas que devem ser consideradas.
          if(//? Regra do calculo 1
            ((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : condicaoRPPSAux) &&
             ((naturezaEmpenho6D in ["319001","319086","319186"]) ||
              (naturezaEmpenho8D in ["31909109","31909112","31909115","31909118","31909123","31909124","31909128","31909129","31909201","31909286","31909403","31909404"]) ) ) ||
            //? Regra do calculo 2
            ((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS2Inativo) : (condicaoRPPSAux && isInativoAposentadoriasReserva(marcadorRecurso))) &&
             ((naturezaEmpenho =~ /^31..(99).*/) ||
              (naturezaEmpenho6D in ["319591","319592","319594","319692","319694"]) ||
              (naturezaEmpenho8D in ["31909120","31909197","31909199","31909291","31909294","31909299","31909499","31919199","31919291","31919299","31919499"]) ) ) ) {
            
            naoEncaixeLinha = "true";
            wPessoalInativoAposentadoriasRNPCancelado = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2);
            wTotalPessoalInativoAposentadoriasRNP += Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2) - wPessoalInativoAposentadoriasRNPCancelado;
            
          }
          
          //? Pensões
          if((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : condicaoRPPSAux) &&
             ((naturezaEmpenho6D in ["319003"]) ||
              (naturezaEmpenho8D in ["31909110","31909113","31909116","31909119","31909130","31909131","31909136","31909137","31909203","31909406","31909413"]) ) ) {
            
            naoEncaixeLinha = "true";
            wPessoalInativoPensoesRNPCancelado = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2);
            wTotalPessoalInativoPensoesRNP += Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2) - wPessoalInativoPensoesRNPCancelado;
            
          }
          
          //* @CON-143640: TCE-SC (914131): no e-Sfinge todo o grupo 1 inscrito em RPNP entra. O que não caiu em nenhuma linha acima vai para Vencimentos
          if(isEstadualEF && naoEncaixeLinha == "false" && naturezaEmpenho2D == "31" && !excluiBrutaTceSC &&
             (usaConfigSTN ? condicaoRPPS : condicaoRPPSAux) ) {
            
            naoEncaixeLinha = "true";
            wPessoalAtivoVencimentosRNPCancelado = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2);
            wTotalPessoalAtivoVencimentosRNP += Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2) - wPessoalAtivoVencimentosRNPCancelado;
            
          }
          
          //? Outras despesas de pessoal decorrentes de contratos de terceirização (§ 1º do art. 18 da LRF)
          //* @CON-111009: Alterada regra das naturezas que devem ser consideradas.
          if((naturezaEmpenho =~ /^33..(34).*/) ||
             (!isEstadualEF && naturezaEmpenho8D in ["33909134","33909234"]) ) {
            
            naoEncaixeLinha = "true";
            wOutrasDespesasPessoalTerceirizacaoRNPCancelado = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2);
            wTotalOutrasDespesasPessoalTerceirizacaoRNP += Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2) - wOutrasDespesasPessoalTerceirizacaoRNPCancelado;
            
          }
          
          
          listaFontes = (poder in ["LEGISLATIVO"] ? ["800","801","804"] : ["800","801","803","804"]);
          if(poder in ["CONSOLIDADO"] || !isRPPS) {
            listaFontes << "604"
            listaFontes << "605"
          }
          
          //? Indenizações por Demissão e Incentivos à Demissão Voluntária
          //* @CON-128430: Criada regra para os marcadores referente a remuneração
          if((naturezaEmpenho =~ /^31..(94).*/) &&
             (isEstadualEF ? (usaConfigSTN ? condicaoRPPS : condicaoRPPSAux) : //* @CON-143640: TCE-SC (6367): todo o elemento 94, sem filtro de fonte
              (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes == false) : (condicaoRPPSAux && !isMarcadoresRPPS && !isMarcadoresRemuneracao))) ) {
            
            wIndenizacoesDemissaoVoluntariaRNPCancelado = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2);
            wTotalIndenizacoesDemissaoVoluntariaRNP += Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2) - wIndenizacoesDemissaoVoluntariaRNPCancelado;
            if(!(naturezaEmpenho2D == "31" && cdElemento == "94")) { naoEncaixeLinha = "true"; }
            
          }
          
          //? Decorrentes de Decisão Judicial de período anterior ao da apuração
          if((((naturezaEmpenho =~ /^31..(91).*/) &&
               (isEstadualEF ? (usaConfigSTN ? condicaoRPPS : condicaoRPPSAux) : //* @CON-143640: TCE-SC (6368): todo o elemento 91, sem filtro de fonte
                (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes == false) : (condicaoRPPSAux && !isMarcadoresRPPS && !isMarcadoresRemuneracao)))) ||
              (!isEstadualEF && naturezaEmpenho8D in ["33909134"] &&
               (usaConfigSTN ? (condicaoRPPS && fonteDestinacao.subTexto(1,3) in ["604","605"] == false) : (condicaoRPPSAux && !isMarcadoresRPPS && !isMarcadoresRemuneracao))) ) ) {
            
            wDecorrentesDecisaoJudicialRNPCancelado = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2);
            wTotalDecorrentesDecisaoJudicialRNP += Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2) - wDecorrentesDecisaoJudicialRNPCancelado;
            naoEncaixeLinha = "true";
            
          }
          
          //? Despesas de Exercícios Anteriores de período anterior ao da apuração
          if((isEstadualEF ? (naturezaEmpenho2D == "31" && (legTceSC ? cdElemento == "92" : (cdElemento4D == "9297" && !(fonteTceSC in ["800","801","802"] && coTceSC in ["1111","2111"]))) && (usaConfigSTN ? condicaoRPPS : condicaoRPPSAux)) : //* @CON-143640: TCE-SC (914131): Executivo = 92.97, exceto FR 800, 801 e 802 com CO 1111 e 2111; Legislativo = todo o 92
              (isRestoNPCMes12 &&
               (((naturezaEmpenho =~ /^31..(92).*/) &&
                 (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes == false) : (condicaoRPPSAux && !isMarcadoresRPPS && !isMarcadoresRemuneracao))) ||
                (naturezaEmpenho8D in ["33909234"] &&
                 (usaConfigSTN ? (condicaoRPPS && fonteDestinacao.subTexto(1,3) in ["604","605"] == false) : (condicaoRPPSAux && !isMarcadoresRPPS && !isMarcadoresRemuneracao))) ))) ) {
            
            wDespesasExerciciosAnterioresRNPCancelado = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2);
            wTotalDespesasExerciciosAnterioresRNP += Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2) - wDespesasExerciciosAnterioresRNPCancelado;
            naoEncaixeLinha = "true";
            
          }
          
          //? Agentes Comunitários de Saúde e de Combate às Endemias com Recursos Vinculados (CF, art. 198, §11)
          if((isEstadualEF ? //* @CON-143640: TCE-SC (914131): RPNP do grupo 1 com FR 604, exceto 08.01, 08.05, 08.09, 08.56, 11.07 (o Legislativo não tem essa dedução)
              (naturezaEmpenho2D in ["31"] && !excluiBrutaTceSC && !legTceSC) :
              ((naturezaEmpenho2D in ["31"]) ||
               (naturezaEmpenho =~ /^33..34.*/) ||
               (naturezaEmpenho8D in ["33909134","33909234"]))) &&
             (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in ["604"]) : (condicaoRPPSAux && isRemuneracaoACSACE(marcadorRecurso)) ) ) {
            
            wDespesasVantagensAgentesRNPCancelado = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2);
            wTotalDespesasVantagensAgentesRNP += Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2) - wDespesasVantagensAgentesRNPCancelado;
            naoEncaixeLinha = "true";
            
          }
          
          //? Parcela dedutível referente ao piso salarial do Enfermeiro, Técnico de Enfermagem, Auxiliar de Enfermagem e Parteira (ADCT, art. 38, §2º)
          if((isEstadualEF ? //* @CON-143640: TCE-SC (914131): RPNP do grupo 1 com FR 605, exceto 08.01, 08.05, 08.09, 08.56, 11.07 (o Legislativo não tem essa dedução)
              (naturezaEmpenho2D in ["31"] && !excluiBrutaTceSC && !legTceSC) :
              ((naturezaEmpenho2D in ["31"]) ||
               (naturezaEmpenho =~ /^33..34.*/) ||
               (naturezaEmpenho8D in ["33909134","33909234"]))) &&
             (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in ["605"]) : (condicaoRPPSAux && isProfissionaisEnfermagem(marcadorRecurso) ) ) ) {
            
            wDespesasPisoEnfermagemRNPCancelado = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2);
            wTotalDespesasPisoEnfermagemRNP += Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2) - wDespesasPisoEnfermagemRNPCancelado;
            naoEncaixeLinha = "true";
            
          }
          
          
          //* @CON-138946: Alterada regra da linha, para identificação dos recursos (COs) válidos de acordo com a entidade e poder
          listaFontes = (!isLegislativo ? ["800","801","802","803","804"] : ["800","801","802","804"]);
          if(naturezaEmpenho =~ /^31..(86|91|92|94).*/) { listaFontes.remove("802") }
          if(isRPPS && poder in ["LEGISLATIVO"]){ listaFontes.remove("804") }
          if(poder in ["CONSOLIDADO","EXECUTIVO"] || isIndividualRPPS){ listaFontes.remove("804") }
          
          condicaoRPPS = ((poder in ["CONSOLIDADO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"]) ) ) ||
                          (poder in ["EXECUTIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111"]) ) ) ||
                          (poder in ["LEGISLATIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"]) ) ) ||
                          (poder in ["INDIVIDUAL"] && isIndividualRPPS && (codExecucao in ["1111","2111","1121","2121"]) ) ||
                          (poder in ["INDIVIDUAL"] && !isIndividualRPPS && isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"]) ) ) ||
                          (poder in ["INDIVIDUAL"] && !isIndividualRPPS && !isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1111","2111"]) ) ) )
          
          //? Inativos e Pensionistas com Recursos Vinculados
          if(isEstadualEF ? //* @CON-143640: TCE-SC (914131): elementos 01, 03 e 92 (exceto 92.97), FR 800, 801 e 802 com CO 1111 e 2111 (Legislativo: 1121 e 2121)
             (naturezaEmpenho2D == "31" && (cdElemento in ["01","03"] || (cdElemento == "92" && cdElemento4D != "9297")) && (usaConfigSTN ? condicaoRPPS : condicaoRPPSAux) && fonteTceSC in ["800","801","802"] && coTceSC in (legTceSC ? ["1121","2121"] : ["1111","2111"])) :
             ((naturezaEmpenho =~ /^31..(01|03|86|91|92|94).*/) &&
              (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes) : (condicaoRPPSAux && isMarcadoresRPPS) )) ) {
            
            wInativosPensionistasRecursoVinculadoCancelado = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2);
            wTotalInativosPensionistasRecursoVinculadoRNP += Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2) - wInativosPensionistasRecursoVinculadoCancelado;
            naoEncaixeLinha = "true";
            
          }
          
          //? @CON-133046: Removida regra do "naoEncaixeLinha" para 2026, a fim de considerar as naturezas com recursos específicos da linha
          //CONDIÇÃO ADICIONADA PELO ALLAN, PARA CONSIDERAR TUDO QUE COMEÇA COM 31 E NÃO FOI CONSIDERADO EM OUTRAS LINHAS
          // if(naoEncaixeLinha == "false" && naturezaEmpenho2D == "31" && mapConfigSTN[recurso] && condicaoRPPS){
          
          //   if(cdElemento in ["04"] && restoPagar.empenho.exercicio.ano < exercicio) continuar();
          
          //     wPessoalAtivoVencimentosRNPCancelado = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2);
          //     wTotalPessoalAtivoVencimentosRNP += Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2);
          // }
          
        } // FIM PERCORRER
      } // fim mesLoop
    } // fim entidade
  } // Fim restos a pagar
  
  mapPrestacao = [:];
  primeiraPrestacao = false;
  
  if(transfConsorcio == "NAO"){
    
    for(exerc in listExercicio){
      listMeses = getListaMeses(exerc);
      if(listMeses.isEmpty()) continue;
      
      //* Dados da prestação anterior
      filtroDespesaConsorcioPrestacaoContas = "despesaConsorcio.contrato.entidade.id in (${listaEntidade.join(',')}) and despesaConsorcio.natureza.numero not like '__71%' and despesaConsorcio.natureza.numero not like '__73%' and despesaConsorcio.natureza.numero not like '__74%'"
      camposDespesaConsorcioPrestacaoContas = "valorEmpenhado, valorLiquidado, valorPago, despesaConsorcio(contrato.entidade.id, credor(nome), numeroCadastro.numero, recurso(numero, marcadores), natureza(numero, descricao, marcadores))"
      
      if(!primeiraPrestacao){
        
        if(listMeses[0] == 1){
          mesAnterior = 12;
          exercicioAnterior = exerc - 1;
        }else{
          mesAnterior = listMeses[0] - 1;
          exercicioAnterior = exerc;
        }
        
        fontePrestAnterior = Dados.contabilidade.v1.despesaConsorcioPrestacaoContas;
        
        filtroPrestAnterior = filtroDespesaConsorcioPrestacaoContas.concat(" and data >= $exercicioAnterior-${String.format("%02d",mesAnterior)}-01 and data <= ${utilitarios.ultimoDiaMes(exercicioAnterior,mesAnterior).formatar('yyyy-MM-dd')}")
        
        dadosDespesaPrestAnterior = fontePrestAnterior.busca(criterio: filtroPrestAnterior,
                                                             campos: camposDespesaConsorcioPrestacaoContas)
        
        percorrer(dadosDespesaPrestAnterior) { itemPrestAnterior ->
          
          chaveAnterior = [ numero: itemPrestAnterior.despesaConsorcio.numeroCadastro.numero,
                           nome: itemPrestAnterior.despesaConsorcio.credor.nome,
                           mes: mesAnterior,
                           exercicio: exercicioAnterior ]
          
          mapPrestacao[chaveAnterior] = [ valorEmpenhado: itemPrestAnterior.valorEmpenhado?:0.0,
                                         valorLiquidado: itemPrestAnterior.valorLiquidado?:0.0 ];
          
        }
        
        primeiraPrestacao = true;
      }
      
      for(mesLoop in 1..12){
        if(mesLoop in listMeses == false) continue;
        newCriterioDespesaConsorcioPrestacaoContas = filtroDespesaConsorcioPrestacaoContas.concat(" and data >= $exerc-${String.format("%02d",mesLoop)}-01 and data <= ${utilitarios.ultimoDiaMes(exerc,mesLoop).formatar('yyyy-MM-dd')}")
        
        dadosDespesaConsorcioPrestacaoContas = Dados.contabilidade.v1.despesaConsorcioPrestacaoContas.busca(criterio: newCriterioDespesaConsorcioPrestacaoContas, campos: camposDespesaConsorcioPrestacaoContas)
        
        //* pega a prestação atual e diminui da prestação anterior p/ mostrar só o valor emp/liq do mês
        percorrer(dadosDespesaConsorcioPrestacaoContas) { itemPrestacaoConsorcio ->
          
          chave = [ numero: itemPrestacaoConsorcio.despesaConsorcio.numeroCadastro.numero,
                   nome: itemPrestacaoConsorcio.despesaConsorcio.credor.nome,
                   mes: mesLoop,
                   exercicio: exerc ]
          
          chaveAnterior = [ numero: itemPrestacaoConsorcio.despesaConsorcio.numeroCadastro.numero,
                           nome: itemPrestacaoConsorcio.despesaConsorcio.credor.nome,
                           mes: (mesLoop == 1 ? 12 : mesLoop - 1),
                           exercicio: (mesLoop == 1 ? exerc - 1 : exerc) ]
          
          if(mapPrestacao[chaveAnterior]){
            
            valorEmp = mapPrestacao.findAll{it.key.numero == chave.numero && it.key.nome == chave.nome}.collect{it.value.valorEmpenhado}.sum()?:0.0;
            valorLiq = mapPrestacao.findAll{it.key.numero == chave.numero && it.key.nome == chave.nome}.collect{it.value.valorLiquidado}.sum()?:0.0;
            
            if(isRestoNPCMes12){ //"Mês Fim" = "12"
              valorEmpRNP = mapPrestacao.findAll{it.key.numero == chave.numero && it.key.nome == chave.nome && it.key.exercicio == exercicio}.collect{it.value.valorEmpenhado}.sum()?:0.0;
              valorLiqRNP = mapPrestacao.findAll{it.key.numero == chave.numero && it.key.nome == chave.nome && it.key.exercicio == exercicio}.collect{it.value.valorLiquidado}.sum()?:0.0;
            }else{ //"Mês Fim" <> "12"
              valorEmpRNP = mapPrestacao.findAll{it.key.numero == chave.numero && it.key.nome == chave.nome && it.key.exercicio == chave.exercicioAnterior}.collect{it.value.valorEmpenhado}.sum()?:0.0;
              valorLiqRNP = mapPrestacao.findAll{it.key.numero == chave.numero && it.key.nome == chave.nome && it.key.exercicio == chave.exercicioAnterior}.collect{it.value.valorLiquidado}.sum()?:0.0;
            }
            
            mapPrestacao[chave] = [
              entidade: itemPrestacaoConsorcio.despesaConsorcio.contrato.entidade.id,
              valorEmpenhado: (itemPrestacaoConsorcio.valorEmpenhado - valorEmp),
              valorLiquidado: (itemPrestacaoConsorcio.valorLiquidado - valorLiq),
              inscritoRestos: (itemPrestacaoConsorcio.valorEmpenhado - itemPrestacaoConsorcio.valorLiquidado) - (valorEmpRNP - valorLiqRNP),
              naturezaNumero: itemPrestacaoConsorcio.despesaConsorcio.natureza.numero,
              naturezaDescricao: itemPrestacaoConsorcio.despesaConsorcio.natureza.descricao,
              marcadoresNatureza: itemPrestacaoConsorcio.despesaConsorcio.natureza.marcadores,
              recursoNumero: itemPrestacaoConsorcio.despesaConsorcio.recurso.numero,
              marcadoresRecurso: itemPrestacaoConsorcio.despesaConsorcio.recurso.marcadores
            ];
            
          }else{
            
            mapPrestacao[chave] = [
              entidade: itemPrestacaoConsorcio.despesaConsorcio.contrato.entidade.id,
              valorEmpenhado: itemPrestacaoConsorcio.valorEmpenhado,
              valorLiquidado: itemPrestacaoConsorcio.valorLiquidado,
              inscritoRestos: (itemPrestacaoConsorcio.valorEmpenhado - itemPrestacaoConsorcio.valorLiquidado),
              naturezaNumero: itemPrestacaoConsorcio.despesaConsorcio.natureza.numero,
              naturezaDescricao: itemPrestacaoConsorcio.despesaConsorcio.natureza.descricao,
              marcadoresNatureza: itemPrestacaoConsorcio.despesaConsorcio.natureza.marcadores,
              recursoNumero: itemPrestacaoConsorcio.despesaConsorcio.recurso.numero,
              marcadoresRecurso: itemPrestacaoConsorcio.despesaConsorcio.recurso.marcadores
            ];
          }
        }
      }
    } // fim listExercicio
    
    //* Remove as prestações anteriores
    newMap = mapPrestacao.findAll{ it.value.naturezaNumero == null };
      for(map in newMap){ mapPrestacao.remove(map.key) };
        
        // QUADRO DESPESA COM PESSOAL
        mapPrestacao.each{ a, b ->
          chavePessoal = [ exercicioAnoMes: "" + a.exercicio + a.mes ];
          
          marcadorRecurso = b.marcadoresRecurso?:"";
          isMarcadoresRPPS = (isPlanoPrevidenciario(marcadorRecurso) || isPlanoFinanceiro(marcadorRecurso) || isDemaisRecursosPrevidenciarios(marcadorRecurso) || isPessoalNaoComputado(marcadorRecurso))
          isMarcadoresRemuneracao = (isRemuneracaoACSACE(marcadorRecurso) || isRemuneracaoAgentesComunitarios(marcadorRecurso))
          
          recurso = b.recursoNumero;
          fonteDestinacao = (usaConfigSTN && mapConfigSTN[recurso] ? mapConfigSTN[recurso].fonteDestinacao.subTexto(1,3) : "");
          codExecucao = (usaConfigSTN && mapConfigSTN[recurso] ? mapConfigSTN[recurso].codExecucao : "");
          
          naturezaEmpenho = b.naturezaNumero;
          naturezaEmpenho2D = b.naturezaNumero.subTexto(0,2);
          naturezaEmpenho4D = b.naturezaNumero.subTexto(0,4);
          naturezaEmpenho6D = b.naturezaNumero.subTexto(0,6);
          naturezaEmpenho8D = b.naturezaNumero.subTexto(0,8);
          cdElemento = b.naturezaNumero.subTexto(4,2);
          naturezaDescricao = b.naturezaDescricao.minusculo;
          
          isLegislativo = mapEntidades[b.entidade].natureza == 1066 ? true : false;
          isRPPS = mapEntidades[b.entidade].rpps?:false;
          
          isExercAtual = a.exercicio == exercicio;
          
          naoEncaixeLinha = "false";
          
          // DESPESA COM PESSOAL EXECUTADA EM CONSÓRCIOS PÚBLICOS
          chaveConsorcio = [ nome: a.nome ]
          if(!mapConsorcios[chaveConsorcio]){ criaMapaConsorcio(chaveConsorcio) }
          
          
          //* @CON-133046: Alterada regra de identificação dos recursos (COs) válidos de acordo com a entidade e poder
          condicaoRPPS = ((poder in ["CONSOLIDADO"]) ||
                          (poder in ["EXECUTIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"] == false) ) ) ||
                          (poder in ["LEGISLATIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"]) ) ) ||
                          (poder in ["INDIVIDUAL"] && isIndividualRPPS && (codExecucao in ["1111","2111","1121","2121"] == false) ) ||
                          (poder in ["INDIVIDUAL"] && !isIndividualRPPS && isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"]) ) ) ||
                          (poder in ["INDIVIDUAL"] && !isIndividualRPPS && !isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1111","2111"]) ) ) )
          
          //* @CON-140191: Adicionada regra de identificação do poder de acordo com a entidade e marcadores
          condicaoRPPSAux = ((poder in ["CONSOLIDADO"]) ||
                             (poder in ["EXECUTIVO"] && !isLegislativo) ||
                             (poder in ["LEGISLATIVO"] && isLegislativo) ||
                             (poder in ["INDIVIDUAL"] && isIndividualRPPS && isRPPS) ||
                             (poder in ["INDIVIDUAL"] && !isIndividualRPPS) )
          
          //* @CON-140698: Criada regra de identificação dos recursos (COs) e marcadores válidos para o calculo 2, de acordo com a entidade e poder
          condicaoRPPS2Ativo = ((poder in ["CONSOLIDADO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ) ||
                                (poder in ["EXECUTIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ) ||
                                (poder in ["LEGISLATIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ) ||
                                (poder in ["INDIVIDUAL"] && isIndividualRPPS && (codExecucao in ["1111","2111","1121","2121"] == false) ) ||
                                (poder in ["INDIVIDUAL"] && isIndividualLegislativo && (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ||
                                (poder in ["INDIVIDUAL"] && !isIndividualRPPS && !isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"] == false) ) ) )
          
          condicaoRPPS2Inativo = ((poder in ["CONSOLIDADO"] && (isRPPS && codExecucao in ["1111","2111","1121","2121"]) ) ||
                                  (poder in ["EXECUTIVO"] && (isRPPS && codExecucao in ["1111","2111"]) ) ||
                                  (poder in ["LEGISLATIVO"] && (isRPPS && codExecucao in ["1121","2121"]) ) ||
                                  (poder in ["INDIVIDUAL"] && isIndividualLegislativo && (isRPPS && codExecucao in ["1121","2121"]) ) ||
                                  (poder in ["INDIVIDUAL"] && !isIndividualLegislativo && (isRPPS && codExecucao in ["1111","2111"]) ) )
          
          //? PESSOAL ATIVO
          //? Vencimentos, Vantagens e Outras Despesas Variáveis
          //* @CON-133046: Alterada regra de identificação das naturezas que devem ser consideradas.
          if(//? Regra do calculo 1
            ((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : condicaoRPPSAux) &&
             (((naturezaEmpenho =~ /^31..(04|08|11|12|16|17|41|46|49|67|96).*/) && naturezaEmpenho8D in ["31900415"] == false) ||
              (naturezaEmpenho4D in ["3120","3122","3131","3132","3135","3136","3140","3141","3142","3145","3146","3150","3160","3167","3171","3172","3173","3174","3175","3176","3192","3193","3194","3199"]) ||
              (naturezaEmpenho6D in ["319691","339004"]) ||
              (naturezaEmpenho8D in ["31909101","31909102","31909108","31909111","31909114","31909117","31909125","31909126","31909127","31909204","31909211","31909212","31909216","31909217","31909296","31909298","31909401","31909402","31909414","31909415","31909498","31919204","31919296","31919298","31919498"]) ) ) ||
            //? Regra do calculo 2
            ((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS2Ativo) : (condicaoRPPSAux && isAtivoVencimentosVantagens(marcadorRecurso))) &&
             ((naturezaEmpenho =~ /^31..(99).*/) ||
              (naturezaEmpenho6D in ["319591","319592","319594","319692","319694"]) ||
              (naturezaEmpenho8D in ["31909120","31909197","31909199","31909291","31909294","31909299","31909499","31919199","31919291","31919299","31919499"]) ) ) ) {
            
            wPessoalAtivoVencimentos += Numeros.arredonda(b.valorLiquidado,2);
            wTotalPessoalAtivoVencimentosRNP += (isRestoNPCMes12) ? (b.valorEmpenhado - b.valorLiquidado) : 0.00;
            naoEncaixeLinha = "true";
            
            mapConsorcios[chaveConsorcio] << [
              pessoalAtivoLiqConsorcio: mapConsorcios[chaveConsorcio].pessoalAtivoLiqConsorcio + Numeros.arredonda(b.valorLiquidado,2),
              pessoalAtivoRNPConsorcio: mapConsorcios[chaveConsorcio].pessoalAtivoRNPConsorcio + (isRestoNPCMes12 ? (b.inscritoRestos) : 0.00)
            ]
            
          }
          
          //? Obrigações Patronais
          //* @CON-133046: Alterada regra de identificação das naturezas que devem ser consideradas.
          if((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : condicaoRPPSAux) &&
             ((naturezaEmpenho =~ /^31..(07|13).*/) ||
              (naturezaEmpenho8D in ["31909207","31909213","31900415","31919151","31919152","31919153","31919154","31919205","31919206","31919207","31919208","31919209","31919210","31919211","31919212","31919213","31919251","31919451"]) ) ) {
            
            wPessoalAtivoObrigacoes += Numeros.arredonda(b.valorLiquidado,2);
            wTotalPessoalAtivoObrigacoesRNP += (isRestoNPCMes12) ? (b.valorEmpenhado - b.valorLiquidado) : 0.00;
            naoEncaixeLinha = "true";
            
            mapConsorcios[chaveConsorcio] << [
              pessoalAtivoLiqConsorcio: mapConsorcios[chaveConsorcio].pessoalAtivoLiqConsorcio + Numeros.arredonda(b.valorLiquidado,2),
              pessoalAtivoRNPConsorcio: mapConsorcios[chaveConsorcio].pessoalAtivoRNPConsorcio + (isRestoNPCMes12 ? (b.inscritoRestos) : 0.00)
            ]
            
          }
          
          //? PESSOAL INATIVO
          //? Aposentadorias, Reserva e Reformas
          //* @CON-133046: Alterada regra de identificação das naturezas que devem ser consideradas.
          if(//? Regra do calculo 2
            ((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : condicaoRPPSAux) &&
             ((naturezaEmpenho6D in ["319001","319086","319186"]) ||
              (naturezaEmpenho8D in ["31909109","31909112","31909115","31909118","31909123","31909124","31909128","31909129","31909201","31909286","31909403","31909404"]) ) ) ||
            //? Regra do calculo 2
            ((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS2Inativo) : (condicaoRPPSAux && isInativoAposentadoriasReserva(marcadorRecurso))) &&
             ((naturezaEmpenho =~ /^31..(99).*/) ||
              (naturezaEmpenho6D in ["319591","319592","319594","319692","319694"]) ||
              (naturezaEmpenho8D in ["31909120","31909197","31909199","31909291","31909294","31909299","31909499","31919199","31919291","31919299","31919499"]) ) ) ) {
            
            wPessoalInativoAposentadorias += Numeros.arredonda(b.valorLiquidado,2);
            wTotalPessoalInativoAposentadoriasRNP += (isRestoNPCMes12) ? (b.valorEmpenhado - b.valorLiquidado) : 0.00;
            naoEncaixeLinha = "true";
            
          }
          
          //? Pensões
          if((usaConfigSTN ? (mapConfigSTN[recurso] && condicaoRPPS) : condicaoRPPSAux) &&
             ((naturezaEmpenho6D in ["319003"]) ||
              (naturezaEmpenho8D in ["31909110","31909113","31909116","31909119","31909130","31909131","31909136","31909137","31909203","31909406","31909413"]) ) ) {
            
            wPessoalInativoPensoes += Numeros.arredonda(b.valorLiquidado,2);
            wTotalPessoalInativoPensoesRNP += (isRestoNPCMes12) ? (b.valorEmpenhado - b.valorLiquidado) : 0.00;
            naoEncaixeLinha = "true";
            
          }
          
          //? Outras despesas de pessoal decorrentes de contratos de terceirização (§ 1º do art. 18 da LRF)
          //* @CON-111009: Alterada regra das naturezas que devem ser consideradas.
          if((naturezaEmpenho =~ /^33..(34).*/) ||
             (naturezaEmpenho8D in ["33909134","33909234"]) ) {
            
            wOutrasDespesasPessoalTerceirizacao += Numeros.arredonda(b.valorLiquidado,2);
            wTotalOutrasDespesasPessoalTerceirizacaoRNP += (isRestoNPCMes12) ? (b.valorEmpenhado - b.valorLiquidado) : 0.00;
            naoEncaixeLinha = "true";
            
            mapConsorcios[chaveConsorcio] << [
              outrasDespesasLiqConsorcio: mapConsorcios[chaveConsorcio].outrasDespesasLiqConsorcio + Numeros.arredonda(b.valorLiquidado,2),
              outrasDespesasRNPConsorcio: mapConsorcios[chaveConsorcio].outrasDespesasRNPConsorcio + (isRestoNPCMes12 ? (b.inscritoRestos) : 0.00)
            ]
            
          }
          
          
          listaFontes = (poder in ["LEGISLATIVO"] ? ["800","801","804"] : ["800","801","803","804"]);
          if(poder in ["CONSOLIDADO"] || !isRPPS) {
            listaFontes << "604"
            listaFontes << "605"
          }
          
          //? Indenizações por Demissão e Incentivos à Demissão Voluntária
          //* @CON-128430: Criada regra para os marcadores referente a remuneração
          if((naturezaEmpenho =~ /^31..(94).*/) &&
             (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes == false) : (condicaoRPPSAux && !isMarcadoresRPPS && !isMarcadoresRemuneracao)) ) {
            
            wIndenizacoesDemissaoVoluntaria += Numeros.arredonda(b.valorLiquidado,2);
            wTotalIndenizacoesDemissaoVoluntariaRNP += (isRestoNPCMes12) ? (b.valorEmpenhado - b.valorLiquidado) : 0.00;
            if(!(naturezaEmpenho2D == "31" && cdElemento == "94")) { naoEncaixeLinha = "true"; }
            
            mapConsorcios[chaveConsorcio] << [
              indenizacoesLiqConsorcio: mapConsorcios[chaveConsorcio].indenizacoesLiqConsorcio + Numeros.arredonda(b.valorLiquidado,2),
              indenizacoesRNPConsorcio: mapConsorcios[chaveConsorcio].indenizacoesRNPConsorcio + (isRestoNPCMes12 ? (b.inscritoRestos) : 0.00)
            ]
            
          }
          
          //? Decorrentes de Decisão Judicial de período anterior ao da apuração
          if((((naturezaEmpenho =~ /^31..(91).*/) &&
               (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes == false) : (condicaoRPPSAux && !isMarcadoresRPPS && !isMarcadoresRemuneracao))) ||
              (naturezaEmpenho8D in ["33909134"] &&
               (usaConfigSTN ? (condicaoRPPS && fonteDestinacao.subTexto(1,3) in ["604","605"] == false) : (!isMarcadoresRPPS && !isMarcadoresRemuneracao))) ) ) {
            
            wDecorrentesDecisaoJudicial += Numeros.arredonda(b.valorLiquidado,2);
            wTotalDecorrentesDecisaoJudicialRNP += (isRestoNPCMes12) ? (b.valorEmpenhado - b.valorLiquidado) : 0.00;
            naoEncaixeLinha = "true";
            
            mapConsorcios[chaveConsorcio] << [
              decisaoJudicialLiqConsorcio: mapConsorcios[chaveConsorcio].decisaoJudicialLiqConsorcio + Numeros.arredonda(b.valorLiquidado,2),
              decisaoJudicialRNPConsorcio: mapConsorcios[chaveConsorcio].decisaoJudicialRNPConsorcio + (isRestoNPCMes12 ? (b.inscritoRestos) : 0.00)
            ]
            
          }
          
          //? Despesas de Exercícios Anteriores de período anterior ao da apuração
          if(isRestoNPCMes12 &&
             (((naturezaEmpenho =~ /^31..(92).*/) &&
               (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes == false) : (condicaoRPPSAux && !isMarcadoresRPPS && !isMarcadoresRemuneracao))) ||
              (naturezaEmpenho8D in ["33909234"] &&
               (usaConfigSTN ? (condicaoRPPS && fonteDestinacao.subTexto(1,3) in ["604","605"] == false) : (!isMarcadoresRPPS && !isMarcadoresRemuneracao))) ) ) {
            
            wDespesasExerciciosAnteriores += Numeros.arredonda(b.valorLiquidado,2);
            wTotalDespesasExerciciosAnterioresRNP += (b.valorEmpenhado - b.valorLiquidado)?: 0.00;
            naoEncaixeLinha = "true";
            
            mapConsorcios[chaveConsorcio] << [
              exerciciosAnterioresLiqConsorcio: mapConsorcios[chaveConsorcio].exerciciosAnterioresLiqConsorcio + Numeros.arredonda(b.valorLiquidado,2),
              exerciciosAnterioresRNPConsorcio: mapConsorcios[chaveConsorcio].exerciciosAnterioresRNPConsorcio + (isRestoNPCMes12 ? (b.inscritoRestos) : 0.00)
            ]
            
          }
          
          //? Agentes Comunitários de Saúde e de Combate às Endemias com Recursos Vinculados (CF, art. 198, §11)
          if(((naturezaEmpenho2D in ["31"]) ||
              (naturezaEmpenho =~ /^33..34.*/) ||
              (naturezaEmpenho8D in ["33909134","33909234"])) &&
             (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in ["604"]) : (condicaoRPPSAux && isRemuneracaoACSACE(marcadorRecurso)) ) ) {
            
            wDespesasVantagensAgentes += Numeros.arredonda(b.valorLiquidado,2);
            wTotalDespesasVantagensAgentesRNP += valorRNP;
            naoEncaixeLinha = "true";
            
          }
          
          //Parcela dedutível referente ao piso salarial do Enfermeiro, Técnico de Enfermagem, Auxiliar de Enfermagem e Parteira (ADCT, art. 38, §2º)
          if(((naturezaEmpenho2D in ["31"]) ||
              (naturezaEmpenho =~ /^33..34.*/) ||
              (naturezaEmpenho8D in ["33909134","33909234"])) &&
             (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in ["605"]) : (condicaoRPPSAux && isProfissionaisEnfermagem(marcadorRecurso)) ) ) {
            
            percentual = (isExercAtual ? 0.72 : 0.81);
            wDespesasPisoEnfermagem += Numeros.arredonda(b.valorLiquidado * percentual,2);
            wTotalDespesasPisoEnfermagemRNP += valorRNP;
            naoEncaixeLinha = "true";
            
          }
          
          
          //* @CON-138946: Alterada regra da linha, para identificação dos recursos (COs) válidos de acordo com a entidade e poder
          listaFontes = (!isLegislativo ? ["800","801","802","803","804"] : ["800","801","802","804"]);
          if(naturezaEmpenho =~ /^31..(86|91|92|94).*/) { listaFontes.remove("802") }
          if(isRPPS && poder in ["LEGISLATIVO"]){ listaFontes.remove("804") }
          if(poder in ["CONSOLIDADO","EXECUTIVO"] || isIndividualRPPS){ listaFontes.remove("804") }
          
          condicaoRPPS = ((poder in ["CONSOLIDADO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111","1121","2121"]) ) ) ||
                          (poder in ["EXECUTIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1111","2111"]) ) ) ||
                          (poder in ["LEGISLATIVO"] && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"]) ) ) ||
                          (poder in ["INDIVIDUAL"] && isIndividualRPPS && (codExecucao in ["1111","2111","1121","2121"]) ) ||
                          (poder in ["INDIVIDUAL"] && !isIndividualRPPS && isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1121","2121"]) ) ) ||
                          (poder in ["INDIVIDUAL"] && !isIndividualRPPS && !isIndividualLegislativo && (!isRPPS || (isRPPS && codExecucao in ["1111","2111"]) ) ) )
          
          //? Inativos e Pensionistas com Recursos Vinculados
          if((naturezaEmpenho =~ /^31..(01|03|86|91|92|94).*/) &&
             (usaConfigSTN ? (condicaoRPPS && fonteDestinacao in listaFontes) : (condicaoRPPSAux && isMarcadoresRPPS)) ) {
            
            wInativosPensionistasRecursoVinculado += Numeros.arredonda(b.valorLiquidado,2);
            wTotalInativosPensionistasRecursoVinculadoRNP += (isRestoNPCMes12) ? (b.valorEmpenhado - b.valorLiquidado) : 0.00;
            naoEncaixeLinha = "true";
            
          }
          
          //? @CON-133046: Removida regra do "naoEncaixeLinha" para 2026, a fim de considerar as naturezas com recursos específicos da linha
          //CONDIÇÃO ADICIONADA PELO ALLAN, PARA CONSIDERAR TUDO QUE COMEÇA COM 31 E NÃO FOI CONSIDERADO EM OUTRAS LINHAS
          // if(naoEncaixeLinha == "false" && naturezaEmpenho2D == "31" && mapConfigSTN[recurso] && condicaoRPPS){
          
          //   if(naturezaElemento in ["04"] && b.exercicio < exercicio) continuar();
          
          //   wPessoalAtivoVencimentos += Numeros.arredonda(b.valorLiquidado,2);
          //   wTotalPessoalAtivoVencimentosRNP += (isRestoNPCMes12) ? (b.valorEmpenhado - b.valorLiquidado) : 0.00;
          
          //   mapConsorcios[chaveConsorcio] << [
          //     pessoalAtivoLiqConsorcio: mapConsorcios[chaveConsorcio].pessoalAtivoLiqConsorcio + Numeros.arredonda(b.valorLiquidado,2),
          //     pessoalAtivoRNPConsorcio: mapConsorcios[chaveConsorcio].pessoalAtivoRNPConsorcio + (isRestoNPCMes12 ? (b.inscritoRestos) : 0.00)
          //   ]
          // }
          
          wPessoalAtivo = wPessoalAtivoObrigacoes + wPessoalAtivoVencimentos;
          wPessoalInativo = wPessoalInativoAposentadorias + wPessoalInativoPensoes
          wDespesaBrutaPessoal = wPessoalAtivo + wPessoalInativo + wOutrasDespesasPessoalTerceirizacao + wDespesaPessoalNaoExecutadaOrc;
          wDespesaNaoComputadas = wIndenizacoesDemissaoVoluntaria + wDecorrentesDecisaoJudicial + wDespesasExerciciosAnteriores + wInativosPensionistasRecursoVinculado;
          wDespesaLiquidaComPessoal = wDespesaBrutaPessoal - wDespesaNaoComputadas;
          
          mapaGastoPessoal[chavePessoal] << [
            despesaBrutaPessoal: mapaGastoPessoal[chavePessoal].despesaBrutaPessoal + wDespesaBrutaPessoal,
            pessoalAtivo: mapaGastoPessoal[chavePessoal].pessoalAtivo + wPessoalAtivo,
            pessoalAtivoVencimentos: mapaGastoPessoal[chavePessoal].pessoalAtivoVencimentos + wPessoalAtivoVencimentos,
            pessoalAtivoObrigacoes: mapaGastoPessoal[chavePessoal].pessoalAtivoObrigacoes + wPessoalAtivoObrigacoes,
            pessoalInativo: mapaGastoPessoal[chavePessoal].pessoalInativo + wPessoalInativo,
            pessoalInativoAposentadorias: mapaGastoPessoal[chavePessoal].pessoalInativoAposentadorias + wPessoalInativoAposentadorias,
            pessoalInativoPensoes: mapaGastoPessoal[chavePessoal].pessoalInativoPensoes + wPessoalInativoPensoes,
            outrasDespesasPessoalTerceirizacao: mapaGastoPessoal[chavePessoal].outrasDespesasPessoalTerceirizacao + wOutrasDespesasPessoalTerceirizacao,
            despesaPessoalNaoExecutadaOrcamentariamente: mapaGastoPessoal[chavePessoal].despesaPessoalNaoExecutadaOrcamentariamente + wDespesaPessoalNaoExecutadaOrc,
            despesaNaoComputadas: mapaGastoPessoal[chavePessoal].despesaNaoComputadas + wDespesaNaoComputadas,
            indenizacoesDemissaoVoluntaria: mapaGastoPessoal[chavePessoal].indenizacoesDemissaoVoluntaria + wIndenizacoesDemissaoVoluntaria,
            decorrentesDecisaoJudicial: mapaGastoPessoal[chavePessoal].decorrentesDecisaoJudicial + wDecorrentesDecisaoJudicial,
            despesasExerciciosAnteriores: mapaGastoPessoal[chavePessoal].despesasExerciciosAnteriores + wDespesasExerciciosAnteriores,
            inativosPensionistasRecursoVinculado: mapaGastoPessoal[chavePessoal].inativosPensionistasRecursoVinculado + wInativosPensionistasRecursoVinculado,
            despesasVantagensAgentes: mapaGastoPessoal[chavePessoal].despesasVantagensAgentes + wDespesasVantagensAgentes,
            despesasPisoEnfermagem: mapaGastoPessoal[chavePessoal].despesasPisoEnfermagem + wDespesasPisoEnfermagem,
            pensionistas: mapaGastoPessoal[chavePessoal].inativosPensionistasRecursoVinculado + wPensionistas,
            despesaLiquidaComPessoal: mapaGastoPessoal[chavePessoal].despesaLiquidaComPessoal + wDespesaLiquidaComPessoal,
            despesaComPessoalRecursosProprios: mapaGastoPessoal[chavePessoal].despesaComPessoalRecursosProprios + 0.0,
            despesaTotalComPessoal: mapaGastoPessoal[chavePessoal].despesaTotalComPessoal + 0.0
          ];
          
          wPessoalAtivoVencimentos = 0.0;
          wPessoalAtivoObrigacoes = 0.0;
          wPessoalInativoAposentadorias = 0.0;
          wPessoalInativoPensoes = 0.0;
          wOutrasDespesasPessoalTerceirizacao = 0.0;
          wIndenizacoesDemissaoVoluntaria = 0.0;
          wDecorrentesDecisaoJudicial = 0.0;
          wDespesasExerciciosAnteriores = 0.0;
          wInativosPensionistasRecursoVinculado = 0.0;
          wDespesasVantagensAgentes = 0.0;
          wDespesasPisoEnfermagem = 0.0;
          wPensionistas = 0.0;
        }
    
  } //Fim transfConsorcio == "NAO"
  
  mapConsorcios.each{ a,b ->
    
    pessoalAtivoTotalConsorcio = b.pessoalAtivoLiqConsorcio + b.pessoalAtivoRNPConsorcio;
    outrasDespesasTotalConsorcio = b.outrasDespesasLiqConsorcio + b.outrasDespesasRNPConsorcio;
    despesaNaoExecutadaTotalConsorcio = b.despesaNaoExecutadaLiqConsorcio + b.despesaNaoExecutadaRNPConsorcio;
    indenizacoesTotalConsorcio = b.indenizacoesLiqConsorcio + b.indenizacoesRNPConsorcio;
    decisaoJudicialTotalConsorcio = b.decisaoJudicialLiqConsorcio + b.decisaoJudicialRNPConsorcio;
    exerciciosAnterioresTotalConsorcio = b.exerciciosAnterioresLiqConsorcio + b.exerciciosAnterioresRNPConsorcio;
    
    totalDespesaBrutaTransferidoConsorcio = b.pessoalAtivoTransferidoConsorcio + b.outrasDespesasTransferidoConsorcio + b.despesaNaoExecutadaTransferidoConsorcio;
    totalDespesaBrutaLiqConsorcio = b.pessoalAtivoLiqConsorcio + b.outrasDespesasLiqConsorcio + b.despesaNaoExecutadaLiqConsorcio;
    totalDespesaBrutaRNPConsorcio = b.pessoalAtivoRNPConsorcio + b.outrasDespesasRNPConsorcio + b.despesaNaoExecutadaRNPConsorcio;
    totalGeralDespesaBrutaConsorcio = totalDespesaBrutaLiqConsorcio + totalDespesaBrutaRNPConsorcio;
    
    totalDespesaNaoCompTransferidoConsorcio = b.indenizacoesTransferidoConsorcio + b.decisaoJudicialTransferidoConsorcio + b.exerciciosAnterioresTransferidoConsorcio;
    totalDespesaNaoCompLiqConsorcio = b.indenizacoesLiqConsorcio + b.decisaoJudicialLiqConsorcio + b.exerciciosAnterioresLiqConsorcio;
    totalDespesaNaoCompRNPConsorcio = b.indenizacoesRNPConsorcio + b.decisaoJudicialRNPConsorcio + b.exerciciosAnterioresRNPConsorcio;
    totalGeralDespesaNaoCompConsorcio = totalDespesaNaoCompLiqConsorcio + totalDespesaNaoCompRNPConsorcio;
    
    despesaTotalComPessoalTransferidoConsorcio = totalDespesaBrutaTransferidoConsorcio - totalDespesaNaoCompTransferidoConsorcio;
    despesaTotalComPessoalLiqConsorcio = totalDespesaBrutaLiqConsorcio - totalDespesaNaoCompLiqConsorcio;
    despesaTotalComPessoalRNPConsorcio = totalDespesaBrutaRNPConsorcio - totalDespesaNaoCompRNPConsorcio;
    despesaTotalGeralComPessoalConsorcio = totalGeralDespesaBrutaConsorcio - totalGeralDespesaNaoCompConsorcio;
    
    listaConsorcios << [
      nomeCredor: a.nome,
      pessoalAtivoTransferidoConsorcio: b.pessoalAtivoTransferidoConsorcio,
      pessoalAtivoLiqConsorcio: b.pessoalAtivoLiqConsorcio,
      pessoalAtivoRNPConsorcio: b.pessoalAtivoRNPConsorcio,
      pessoalAtivoTotalConsorcio: pessoalAtivoTotalConsorcio,
      outrasDespesasTransferidoConsorcio: b.outrasDespesasTransferidoConsorcio,
      outrasDespesasLiqConsorcio: b.outrasDespesasLiqConsorcio,
      outrasDespesasRNPConsorcio: b.outrasDespesasRNPConsorcio,
      outrasDespesasTotalConsorcio: outrasDespesasTotalConsorcio,
      despesaNaoExecutadaTransferidoConsorcio: b.despesaNaoExecutadaTransferidoConsorcio,
      despesaNaoExecutadaLiqConsorcio: b.despesaNaoExecutadaLiqConsorcio,
      despesaNaoExecutadaRNPConsorcio: b.despesaNaoExecutadaRNPConsorcio,
      despesaNaoExecutadaTotalConsorcio: despesaNaoExecutadaTotalConsorcio,
      indenizacoesTransferidoConsorcio: b.indenizacoesTransferidoConsorcio,
      indenizacoesLiqConsorcio: b.indenizacoesLiqConsorcio,
      indenizacoesRNPConsorcio: b.indenizacoesRNPConsorcio,
      indenizacoesTotalConsorcio: indenizacoesTotalConsorcio,
      decisaoJudicialTransferidoConsorcio: b.decisaoJudicialTransferidoConsorcio,
      decisaoJudicialLiqConsorcio: b.decisaoJudicialLiqConsorcio,
      decisaoJudicialRNPConsorcio: b.decisaoJudicialRNPConsorcio,
      decisaoJudicialTotalConsorcio: decisaoJudicialTotalConsorcio,
      exerciciosAnterioresTransferidoConsorcio: b.exerciciosAnterioresTransferidoConsorcio,
      exerciciosAnterioresLiqConsorcio: b.exerciciosAnterioresLiqConsorcio,
      exerciciosAnterioresRNPConsorcio: b.exerciciosAnterioresRNPConsorcio,
      exerciciosAnterioresTotalConsorcio: exerciciosAnterioresTotalConsorcio,
      totalDespesaBrutaTransferidoConsorcio: totalDespesaBrutaTransferidoConsorcio,
      totalDespesaBrutaLiqConsorcio: totalDespesaBrutaLiqConsorcio,
      totalDespesaBrutaRNPConsorcio: totalDespesaBrutaRNPConsorcio,
      totalGeralDespesaBrutaConsorcio: totalGeralDespesaBrutaConsorcio,
      totalDespesaNaoCompTransferidoConsorcio: totalDespesaNaoCompTransferidoConsorcio,
      totalDespesaNaoCompLiqConsorcio: totalDespesaNaoCompLiqConsorcio,
      totalDespesaNaoCompRNPConsorcio: totalDespesaNaoCompRNPConsorcio,
      totalGeralDespesaNaoCompConsorcio: totalGeralDespesaNaoCompConsorcio,
      despesaTotalComPessoalTransferidoConsorcio: despesaTotalComPessoalTransferidoConsorcio,
      despesaTotalComPessoalLiqConsorcio: despesaTotalComPessoalLiqConsorcio,
      despesaTotalComPessoalRNPConsorcio: despesaTotalComPessoalRNPConsorcio,
      despesaTotalGeralComPessoalConsorcio: despesaTotalGeralComPessoalConsorcio,
      listaSize: mapConsorcios.size()
    ]
  }
  
  
  def newMes = [];
  if(mesInicioRel != null){
    for(it in mesInicioRel..mes) { newMes << Integer.valueOf(String.valueOf(it)); }
  }
  
  // CALCULA O VALOR DA RCL
  valorRCLTotal = valorRCLManual;
  
  componente = importar "componente_rreo_anexo3_2026";
  Dadoscomponente = componente.listaQuadroRelCompleto(exercicio: exercicio,
                                                      consolidado: (params.poder in ["C-STN","E-STN","L-STN"]) ? "S-STN" : (params.poder in ["INDIVIDUAL"] ? "N" : "S"),
                                                      listaEntidade: listaEntidade,
                                                      mes: mes,
                                                      assinatura: assinatura);
  if(params.emissao == "NO"){
    Dadoscomponente = Dadoscomponente[0].listaQuadroAnterior.findAll{ Integer.valueOf("${it.mesAnterior}") in newMes }
    valorRCLTotal = (valorRCLManual == nulo ? Dadoscomponente.valorReceitaCorrenteLiquida.sum() : valorRCLManual);
    totalTransfObrigatoriaIndividuais = (valorEmendasIndividuaisRel == nulo) ? Dadoscomponente.valorTransfObrigatoriaIndividuais.sum() : valorEmendasIndividuaisRel;
    totalTransfObrigatoriaBancada = (valorEmendasBancadaRel == nulo) ? Dadoscomponente.valorTransfObrigatoriaBancada.sum() : valorEmendasBancadaRel;
    totalRecursosAgentesComunitarios = Dadoscomponente.valorRecursosAgentesComunitarios.sum();
  }else{
    percorrer(Dadoscomponente){ Dadoscomponente ->
      listaRCL = Dadoscomponente.listaQuadroAnterior;
      valorRCLTotal = (valorRCLManual == nulo ? Dadoscomponente.Receita_Corrente_Liquida_soma : valorRCLManual);
      totalTransfObrigatoriaIndividuais = (valorEmendasIndividuaisRel == nulo) ? Dadoscomponente.TransfObrigatoriaIndividuais_soma : valorEmendasIndividuaisRel;
      totalTransfObrigatoriaBancada = (valorEmendasBancadaRel == nulo) ? Dadoscomponente.TransfObrigatoriaBancada_soma : valorEmendasBancadaRel;
      totalRecursosAgentesComunitarios = Dadoscomponente.RecursosAgentesComunitarios_soma;
    }
  }
  
  valorRCLTotalAjustada = valorRCLTotal - (totalTransfObrigatoriaIndividuais + totalTransfObrigatoriaBancada + totalRecursosAgentesComunitarios);
  
  //VALOR DAS LINHAS ABAIXO DA RCL
  if(poder == "CONSOLIDADO"){
    percentualMaximo = Numeros.arredonda(0.60,2);
    percentualMaximoImpresso = "60%";
    percentualAlerta = Numeros.arredonda(0.54,2);
    percentualAlertaImpresso = "54%";
    percentualPrudencial = Numeros.arredonda(0.57,2);
    percentualPrudencialImpresso = "57%";
  }
  if(poder == "LEGISLATIVO"){
    percentualMaximo = Numeros.arredonda(0.06,2);
    percentualMaximoImpresso = "6%";
    percentualAlerta = Numeros.arredonda(0.054,3);
    percentualAlertaImpresso = "5,4%";
    percentualPrudencial = Numeros.arredonda(0.057,3);
    percentualPrudencialImpresso = "5,7%";
  }
  if(poder in ["EXECUTIVO","INDIVIDUAL"]){
    percentualMaximo = Numeros.arredonda(0.54,2);
    percentualMaximoImpresso = "54%";
    percentualAlerta = Numeros.arredonda(0.486,3);
    percentualAlertaImpresso = "48,6%";
    percentualPrudencial = Numeros.arredonda(0.513,3);
    percentualPrudencialImpresso = "51,3%";
  }
  
  if(valorRCLTotalAjustada > 0){
    totalLimiteMaximo = Numeros.arredonda(BigDecimal.valueOf(valorRCLTotalAjustada * percentualMaximo),2);
    totalLimitePrudencial = Numeros.arredonda(BigDecimal.valueOf(totalLimiteMaximo * 0.95),2);
    totalLimiteAlerta = Numeros.arredonda(BigDecimal.valueOf(totalLimiteMaximo * 0.9),2);
  }
  
  
  //! CON-122177 - depois dos dados pré carregados vamos fazer os ajustes necessários para atender o chamado em questão
  if(!isApenasExercicioCorrente){
    def mAnoAnterior = mapaGastoPessoal.findAll {
      def cod = it.key.exercicioAnoMes
      def ano = (cod.length() == 6) ? cod[0..3] : cod[0..3]
      def mes = (cod.length() == 6) ? cod[4..5] : cod[4]
      mes.toInteger() >= 1 && mes.toInteger() <= 11 && ano.toInteger() != exercicio
    }
    def mAnoAtual = mapaGastoPessoal.findAll {
      def cod = it.key.exercicioAnoMes
      def ano = (cod.length() == 6) ? cod[0..3] : cod[0..3]
      def mes = (cod.length() == 6) ? cod[4..5] : cod[4]
      mes.toInteger() >= 1 && mes.toInteger() <= 11 && ano.toInteger() == exercicio
    }.keySet()
    
    // println "Valor que deve aparecer: ${mAnoAnterior.values().despesasExerciciosAnteriores.sum()}"
    //* @CON-143899: Foi retirada a regra abaixo para demonstrar corretamento os valores do ano anterior na linha 'Despesas de Exercícios Anteriores de período anterior ao da apuração'
    //mAnoAnterior.eachWithIndex{ it,index ->
    //  def kk = "${it.key.exercicioAnoMes[0..3]}12".toString()
      
      //* ajusta no mes 12, somando os dados a coluna e aos totalizadores
      //mapaGastoPessoal[[exercicioAnoMes: kk]].despesasExerciciosAnteriores += it?.value?.despesasExerciciosAnteriores?:0 //* ajusta coluna
      //mapaGastoPessoal[[exercicioAnoMes: kk]].despesaNaoComputadas += it?.value?.despesasExerciciosAnteriores?:0 //* ajusta totalizador
      //mapaGastoPessoal[[exercicioAnoMes: kk]].despesaLiquidaComPessoal -= it?.value?.despesasExerciciosAnteriores?:0 //* ajusta totalizador
      //mapaGastoPessoal[it.key].despesaNaoComputadas -= it?.value?.despesasExerciciosAnteriores?:0
      //mapaGastoPessoal[it.key].despesasExerciciosAnteriores = 0
    //}
    if(!isEstadualEF){ mAnoAtual.each{ mapaGastoPessoal[it].despesasExerciciosAnteriores = 0 } } //* atualizando como zero os meses do ano corrente! (TCE-SC: com a variável = 'E', o 92.97 fica no mês da liquidação)
  }else{
    def mAnoAtual = mapaGastoPessoal.keySet()
    
    // println "Valor que deve aparecer: ${mapaGastoPessoal.values().despesasExerciciosAnteriores.sum()}"
    mAnoAtual.eachWithIndex{ it,index ->
      def kk = "${it.exercicioAnoMes[0..3]}12".toString()
      if(kk != it.exercicioAnoMes){
        //* @CON-131213: Ajustada a regra da linha 'Despesas de Exercícios Anteriores de período anterior ao da apuração' para que efetue corretamente os somatórios
        mapaGastoPessoal[[exercicioAnoMes: kk]].despesasExerciciosAnteriores += mapaGastoPessoal[it]?.despesasExerciciosAnteriores?:0 //* ajusta coluna
        mapaGastoPessoal[[exercicioAnoMes: kk]].despesaNaoComputadas += mapaGastoPessoal[it]?.despesasExerciciosAnteriores?:0 //* ajusta totalizador
        mapaGastoPessoal[[exercicioAnoMes: kk]].despesaLiquidaComPessoal -= mapaGastoPessoal[it]?.despesasExerciciosAnteriores?:0 //* ajusta totalizador
        mapaGastoPessoal[it]?.despesaNaoComputadas -= mapaGastoPessoal[it]?.despesasExerciciosAnteriores?:0
        mapaGastoPessoal[it]?.despesaLiquidaComPessoal += mapaGastoPessoal[it]?.despesasExerciciosAnteriores?:0
        mapaGastoPessoal[it]?.despesasExerciciosAnteriores = 0
      }
    }
  }
  
  //* @CON-143640: TCE-SC: estornos feitos dentro do período de liquidações anteriores ao início do período não são considerados (nota 2 do mapeamento do TCE, que só está na Despesa Bruta 6360 e na terceirização 914130)
  if(isEstadualEF){
    def iniTceSC = (mesInicioRel != null) ? "${exercicio}-${String.format('%02d', mesInicioRel)}-01".toString() : "${listaMesAno[0].ano}-${String.format('%02d', listaMesAno[0].mes)}-01".toString();
    def fimTceSC = (mes == 12) ? "${exercicio + 1}-01-01".toString() : "${exercicio}-${String.format('%02d', mes + 1)}-01".toString();
    Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos.busca(
      criterio: "liquidacao.entidade.id in (${listaEntidade.join(',')}) and anulacao.data >= ${iniTceSC} and anulacao.data < ${fimTceSC}",
      campos: "anulacao(valor, data), liquidacao(data, entidade(id), empenho(natureza(numero), recursoVinculo(recurso(numero)), recursoVinculoDetalhamento(recurso(numero)))), restoPagar, cancelamentoResto"
    ).each{ anuTceSC ->
      if(anuTceSC.restoPagar || anuTceSC.cancelamentoResto) return;
      def dtLiqTceSC = anuTceSC?.liquidacao?.data?.formatar('yyyy-MM-dd');
      if(!dtLiqTceSC || dtLiqTceSC >= iniTceSC) return;
      
      def natTceSC = anuTceSC?.liquidacao?.empenho?.natureza?.numero ?: "";
      if(natTceSC.length() < 8) return;
      def gndTceSC = natTceSC.subTexto(0,2); def modTceSC = natTceSC.subTexto(2,2); def elTceSC = natTceSC.subTexto(4,2); def el4TceSC = natTceSC.subTexto(4,4);
      if(!(gndTceSC == "31" || (gndTceSC == "33" && elTceSC == "34"))) return;
      if(transfConsorcio != "SIM" && modTceSC in ["71","73","74"]) return;
      if(gndTceSC == "31" && el4TceSC in ["0801","0805","0809","0856","1107"]) return;
      def entAnuTceSC = mapEntidades[anuTceSC?.liquidacao?.entidade?.id];
      def recAnuTceSC = (anuTceSC?.liquidacao?.empenho?.recursoVinculoDetalhamento?.recurso?.numero ?: (anuTceSC?.liquidacao?.empenho?.recursoVinculo?.recurso?.numero ?: "")).toString().replaceAll(/\D/, "");
      def legAnuTceSC = (entAnuTceSC?.natureza == 1066) || ((entAnuTceSC?.rpps ?: false) && recAnuTceSC.length() >= 8 && recAnuTceSC.substring(4,8) in ["1121","2121"]);
      if((poder in ["EXECUTIVO"] && legAnuTceSC) || (poder in ["LEGISLATIVO"] && !legAnuTceSC)) return;
      
      def dtAnuTceSC = anuTceSC.anulacao.data.formatar('yyyy-MM-dd');
      def mesTceSC = mapaGastoPessoal[[ exercicioAnoMes: "" + Integer.valueOf(dtAnuTceSC.substring(0,4)) + Integer.valueOf(dtAnuTceSC.substring(5,7)) ]];
      if(!mesTceSC) return;
      def vTceSC = anuTceSC?.anulacao?.valor ?: 0.0;
      
      //* devolve o estorno na mesma linha da despesa bruta
      if(gndTceSC == "33"){ mesTceSC.outrasDespesasPessoalTerceirizacao = (mesTceSC.outrasDespesasPessoalTerceirizacao ?: 0.0) + vTceSC }
      else if(elTceSC in ["07","13"] || natTceSC.subTexto(0,8) == "31900415"){ mesTceSC.pessoalAtivoObrigacoes = (mesTceSC.pessoalAtivoObrigacoes ?: 0.0) + vTceSC; mesTceSC.pessoalAtivo = (mesTceSC.pessoalAtivo ?: 0.0) + vTceSC }
      else if(elTceSC in ["01","86"]){ mesTceSC.pessoalInativoAposentadorias = (mesTceSC.pessoalInativoAposentadorias ?: 0.0) + vTceSC; mesTceSC.pessoalInativo = (mesTceSC.pessoalInativo ?: 0.0) + vTceSC }
      else if(elTceSC == "03"){ mesTceSC.pessoalInativoPensoes = (mesTceSC.pessoalInativoPensoes ?: 0.0) + vTceSC; mesTceSC.pessoalInativo = (mesTceSC.pessoalInativo ?: 0.0) + vTceSC }
      else { mesTceSC.pessoalAtivoVencimentos = (mesTceSC.pessoalAtivoVencimentos ?: 0.0) + vTceSC; mesTceSC.pessoalAtivo = (mesTceSC.pessoalAtivo ?: 0.0) + vTceSC }
      mesTceSC.despesaBrutaPessoal = (mesTceSC.despesaBrutaPessoal ?: 0.0) + vTceSC;
      mesTceSC.despesaLiquidaComPessoal = (mesTceSC.despesaLiquidaComPessoal ?: 0.0) + vTceSC;
    }
  }
  
  //* @CON-143640: TCE-SC (922006): a dedução de ACS/ACE fica limitada à receita da FR 604 do período (a mesma deduzida da RCL). Valor final = menor entre o liquidado e o arrecadado
  if(isEstadualEF){
    def totalACSTceSC = mapaGastoPessoal.values().collect{ it.despesasVantagensAgentes ?: 0.0 }.sum() ?: 0.0;
    def receitaACSTceSC = totalRecursosAgentesComunitarios ?: 0.0;
    if(totalACSTceSC > 0 && totalACSTceSC > receitaACSTceSC){
      def fatorACSTceSC = receitaACSTceSC / totalACSTceSC;
      def chavesACSTceSC = mapaGastoPessoal.findAll{ (it.value.despesasVantagensAgentes ?: 0.0) != 0 }.keySet().toList();
      def acumuladoACSTceSC = 0.0;
      chavesACSTceSC.eachWithIndex{ chaveACSTceSC, idx ->
        def valorAtualACS = mapaGastoPessoal[chaveACSTceSC].despesasVantagensAgentes;
        def valorNovoACS = (idx == chavesACSTceSC.size() - 1) ? Numeros.arredonda(receitaACSTceSC - acumuladoACSTceSC,2) : Numeros.arredonda(valorAtualACS * fatorACSTceSC,2);
        acumuladoACSTceSC += valorNovoACS;
        mapaGastoPessoal[chaveACSTceSC].despesasVantagensAgentes = valorNovoACS;
        mapaGastoPessoal[chaveACSTceSC].despesaNaoComputadas -= (valorAtualACS - valorNovoACS);
        mapaGastoPessoal[chaveACSTceSC].despesaLiquidaComPessoal += (valorAtualACS - valorNovoACS);
      }
    }
  }
  
  //* @CON-143640: TCE-SC (923380): a dedução do Piso da Enfermagem fica limitada a XX% da receita da FR 605 do período (tabela do ADCT, art. 38). Valor final = menor entre o liquidado e esse limite
  if(isEstadualEF){
    def totalPisoTceSC = mapaGastoPessoal.values().collect{ it.despesasPisoEnfermagem ?: 0.0 }.sum() ?: 0.0;
    if(totalPisoTceSC > 0){
      def pctPisoTceSC = [2023: 1.0, 2024: 0.90, 2025: 0.81, 2026: 0.72, 2027: 0.63, 2028: 0.54, 2029: 0.45, 2030: 0.36, 2031: 0.27, 2032: 0.18, 2033: 0.09][exercicio] ?: 0.0;
      def mesesRecTceSC = (mesInicioRel != null) ? (mesInicioRel..mes).join(",") : mesParametro;
      def criterioRecTceSC = (mesInicioRel != null || mes == 12) ? "exercicio.ano = $exercicio and mes in ($mesesRecTceSC)" : "((exercicio.ano = $exercicio and mes in ($mesesRecTceSC)) or (exercicio.ano = $exercicioAnt and mes in ($mesParametroAnterior)))";
      def receita605TceSC = 0.0;
      Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita.busca(campos: "valorRealizado, recurso(numero)", criterio: criterioRecTceSC).each{ recTceSC ->
        def cfgRecTceSC = mapConfigSTN[recTceSC?.recurso?.numero];
        if(cfgRecTceSC && ((cfgRecTceSC.fonteDestinacao ?: "") =~ /^.605/)){ receita605TceSC += (recTceSC.valorRealizado ?: 0.0) }
      }
      def limitePisoTceSC = Numeros.arredonda(receita605TceSC * pctPisoTceSC, 2);
      if(totalPisoTceSC > limitePisoTceSC){
        def fatorPisoTceSC = (limitePisoTceSC > 0 ? limitePisoTceSC / totalPisoTceSC : 0.0);
        def chavesPisoTceSC = mapaGastoPessoal.findAll{ (it.value.despesasPisoEnfermagem ?: 0.0) != 0 }.keySet().toList();
        def acumuladoPisoTceSC = 0.0;
        chavesPisoTceSC.eachWithIndex{ chavePisoTceSC, idx ->
          def valorAtualPiso = mapaGastoPessoal[chavePisoTceSC].despesasPisoEnfermagem;
          def valorNovoPiso = (idx == chavesPisoTceSC.size() - 1) ? Numeros.arredonda(limitePisoTceSC - acumuladoPisoTceSC,2) : Numeros.arredonda(valorAtualPiso * fatorPisoTceSC,2);
          acumuladoPisoTceSC += valorNovoPiso;
          mapaGastoPessoal[chavePisoTceSC].despesasPisoEnfermagem = valorNovoPiso;
          mapaGastoPessoal[chavePisoTceSC].despesaNaoComputadas -= (valorAtualPiso - valorNovoPiso);
          mapaGastoPessoal[chavePisoTceSC].despesaLiquidaComPessoal += (valorAtualPiso - valorNovoPiso);
        }
      }
    }
  }
  
  iRCL = 0;
  mapaGastoPessoal.each{ chave,totais ->
    valorReceitaCorrenteLiquida = 0
    valorRCLAjustada = 0
    if(listaRCL.size > iRCL) {
      valorReceitaCorrenteLiquida = listaRCL[iRCL].valorReceitaCorrenteLiquida;
      valorRCLAjustada = listaRCL[iRCL].valorReceitaCorrenteLiquidaAjustada_2;
      iRCL++;
    }
    
    listaRelatorio << [
      despesaBrutaPessoal: totais.despesaBrutaPessoal,
      pessoalAtivo: totais.pessoalAtivo,
      pessoalAtivoVencimentos: totais.pessoalAtivoVencimentos,
      pessoalAtivoObrigacoes: totais.pessoalAtivoObrigacoes,
      pessoalInativo: totais.pessoalInativo,
      pessoalInativoAposentadorias: totais.pessoalInativoAposentadorias,
      pessoalInativoPensoes: totais.pessoalInativoPensoes,
      outrasDespesasPessoalTerceirizacao: totais.outrasDespesasPessoalTerceirizacao,
      outrasDespesasPessoalTerceirizacaoExceto34: totais.outrasDespesasPessoalTerceirizacaoExceto34,
      despesaPessoalNaoExecutadaOrcamentariamente: totais.despesaPessoalNaoExecutadaOrcamentariamente,
      despesaNaoComputadas: totais.despesaNaoComputadas,
      indenizacoesDemissaoVoluntaria: totais.indenizacoesDemissaoVoluntaria,
      decorrentesDecisaoJudicial: totais.decorrentesDecisaoJudicial,
      despesasExerciciosAnteriores: totais.despesasExerciciosAnteriores,
      outrasDeducoes: totais.outrasDeducoes,
      inativosPensionistasRecursoVinculado: totais.inativosPensionistasRecursoVinculado,
      despesasVantagensAgentes: totais.despesasVantagensAgentes,
      despesasPisoEnfermagem: totais.despesasPisoEnfermagem,
      pensionistas: totais.pensionistas,
      despesaLiquidaComPessoal: totais.despesaLiquidaComPessoal,
      valorRCLTotalAjustada: valorRCLAjustada,
      valorReceitaCorrenteLiquida: valorReceitaCorrenteLiquida,
      despesaComPessoalRecursosProprios: totais.despesaComPessoalRecursosProprios,
      despesaTotalComPessoal: totais.despesaTotalComPessoal
    ]
  }
  
  // Totalizadores RNP
  wTotalPessoalAtivoRNP = (wTotalPessoalAtivoVencimentosRNP + wTotalPessoalAtivoObrigacoesRNP);
  wTotalPessoalInativoRNP = (wTotalPessoalInativoAposentadoriasRNP + wTotalPessoalInativoPensoesRNP);
  wTotalDespesaBrutaPessoalRNP = (wTotalPessoalAtivoRNP + wTotalPessoalInativoRNP + wTotalOutrasDespesasPessoalTerceirizacaoRNP + wTotalDespesaPessoalNaoExecutadaOrcRNP);
  wTotalDespesaNaoComputadasRNP = (wTotalIndenizacoesDemissaoVoluntariaRNP + wTotalDecorrentesDecisaoJudicialRNP + wTotalDespesasExerciciosAnterioresRNP + wTotalInativosPensionistasRecursoVinculadoRNP + wTotalDespesasVantagensAgentesRNP + wTotalDespesasPisoEnfermagemRNP + wTotalPensionistasRNP);
  wTotalDespesaLiquidaComPessoalRNP = (wTotalDespesaBrutaPessoalRNP - wTotalDespesaNaoComputadasRNP);
  
  // Totalizadores
  totais = mapaGastoPessoal.values()
  wTotalDespesaBrutaPessoal = totais.despesaBrutaPessoal.sum()
  wTotalPessoalAtivo = totais.pessoalAtivo.sum()
  wTotalPessoalAtivoVencimentos = totais.pessoalAtivoVencimentos.sum()
  wTotalPessoalAtivoObrigacoes = totais.pessoalAtivoObrigacoes.sum()
  wTotalPessoalInativo = totais.pessoalInativo.sum()
  wTotalPessoalInativoAposentadorias = totais.pessoalInativoAposentadorias.sum()
  wTotalPessoalInativoPensoes = totais.pessoalInativoPensoes.sum()
  wTotalOutrasDespesasPessoalTerceirizacao = totais.outrasDespesasPessoalTerceirizacao.sum()
  wTotalOutrasDespesasPessoalTerceirizacaoExceto34 = totais.outrasDespesasPessoalTerceirizacaoExceto34.sum()
  wTotalDespesaPessoalNaoExecutadaOrc = totais.despesaPessoalNaoExecutadaOrcamentariamente.sum()
  wTotalDespesaNaoComputadas = totais.despesaNaoComputadas.sum()
  wTotalIndenizacoesDemissaoVoluntaria = totais.indenizacoesDemissaoVoluntaria.sum()
  wTotalDecorrentesDecisaoJudicial = totais.decorrentesDecisaoJudicial.sum()
  wTotalDespesasExerciciosAnteriores = totais.despesasExerciciosAnteriores.sum()
  wTotaloutrasDeducoes = totais.outrasDeducoes.sum()
  wTotalInativosPensionistasRecursoVinculado = totais.inativosPensionistasRecursoVinculado.sum()
  wTotalDespesasVantagensAgentes = totais.despesasVantagensAgentes.sum()
  wTotalDespesasPisoEnfermagem = totais.despesasPisoEnfermagem.sum()
  wTotalPensionistas = totais.pensionistas.sum()
  wTotalDespesaLiquidaComPessoal = totais.despesaLiquidaComPessoal.sum()
  totalRecursosPropriosConsorcio = totais.despesaComPessoalRecursosProprios.sum()
  totalGeralConsorcio = totais.despesaTotalComPessoal.sum()
  
  wTotalDespesaDTP = (wTotalDespesaLiquidaComPessoal + wTotalDespesaLiquidaComPessoalRNP)
  if(wTotalDespesaDTP > 0 && valorRCLTotalAjustada > 0){
    percentualDespesaTotalPessoal = Numeros.arredonda(((wTotalDespesaDTP / valorRCLTotalAjustada) * 100),2);
  }
  
  somaDespesaBruta = wTotalDespesaBrutaPessoal + wTotalDespesaBrutaPessoalRNP;
  somaPessoalAtivo = wTotalPessoalAtivo + wTotalPessoalAtivoRNP;
  somaVencimentos = wTotalPessoalAtivoVencimentos + wTotalPessoalAtivoVencimentosRNP;
  somaObrigacoes = wTotalPessoalAtivoObrigacoes + wTotalPessoalAtivoObrigacoesRNP;
  somaPessoalInativo = wTotalPessoalInativo + wTotalPessoalInativoRNP;
  somaAposentadorias = wTotalPessoalInativoAposentadorias + wTotalPessoalInativoAposentadoriasRNP;
  somaPensoes = wTotalPessoalInativoPensoes + wTotalPessoalInativoPensoesRNP;
  somaOutrasDespesas = wTotalOutrasDespesasPessoalTerceirizacao + wTotalOutrasDespesasPessoalTerceirizacaoRNP;
  somaOutrasDespesasExceto34 = wTotalOutrasDespesasPessoalTerceirizacaoExceto34 + wTotalOutrasDespesasPessoalTerceirizacaoExceto34RNP;
  somaDespesasNaoExecutadas = wTotalDespesaPessoalNaoExecutadaOrc + wTotalDespesaPessoalNaoExecutadaOrcRNP;
  somaDespesasNaoComputadas = wTotalDespesaNaoComputadas + wTotalDespesaNaoComputadasRNP;
  somaIndenizacoes = wTotalIndenizacoesDemissaoVoluntaria + wTotalIndenizacoesDemissaoVoluntariaRNP;
  somaDecisaoJudicial = wTotalDecorrentesDecisaoJudicial + wTotalDecorrentesDecisaoJudicialRNP;
  somaExerciciosAnteriores = wTotalDespesasExerciciosAnteriores + wTotalDespesasExerciciosAnterioresRNP;
  somaInativosEPensionistas = wTotalInativosPensionistasRecursoVinculado + wTotalInativosPensionistasRecursoVinculadoRNP;
  somaDespesasVantagensAgentes = wTotalDespesasVantagensAgentes + wTotalDespesasVantagensAgentesRNP;
  somaDespesasPisoEnfermagem = wTotalDespesasPisoEnfermagem + wTotalDespesasPisoEnfermagemRNP;
  somaPensionistas = wTotalPensionistas + wTotalPensionistasRNP;
  somaDespesaLiquida = wTotalDespesaLiquidaComPessoal + wTotalDespesaLiquidaComPessoalRNP;
  somaRecursosPropriosConsorcio = totalRecursosPropriosConsorcio;
  somaTotalGeral = totalGeralConsorcio;
  
  listaDadosRelatorio = [];
  listaDadosRelatorio << [
    mesano1: mesano1,
    mesano2: mesano2,
    mesano3: mesano3,
    mesano4: mesano4,
    mesano5: mesano5,
    mesano6: mesano6,
    mesano7: mesano7,
    mesano8: mesano8,
    mesano9: mesano9,
    mesano10: mesano10,
    mesano11: mesano11,
    mesano12: mesano12,
    listaRelatorio:listaRelatorio,
    totalDespesaBrutaPessoal: Numeros.arredonda(wTotalDespesaBrutaPessoal,2),
    totalPessoalAtivo: Numeros.arredonda(wTotalPessoalAtivo,2),
    totalPessoalAtivoVencimentos: Numeros.arredonda(wTotalPessoalAtivoVencimentos,2),
    totalPessoalAtivoObrigacoes: Numeros.arredonda(wTotalPessoalAtivoObrigacoes,2),
    totalPessoalInativo: Numeros.arredonda(wTotalPessoalInativo,2),
    totalPessoalInativoAposentadorias: Numeros.arredonda(wTotalPessoalInativoAposentadorias,2),
    totalPessoalInativoPensoes: Numeros.arredonda(wTotalPessoalInativoPensoes,2),
    totalOutrasDespesasPessoalTerceirizacao: Numeros.arredonda(wTotalOutrasDespesasPessoalTerceirizacao,2),
    totalOutrasDespesasPessoalTerceirizacaoExceto34: Numeros.arredonda(wTotalOutrasDespesasPessoalTerceirizacaoExceto34,2),
    totalDespesaNaoComputadas: Numeros.arredonda(wTotalDespesaNaoComputadas,2),
    totalDespesaPessoalNaoExecutadaOrcamentariamente: Numeros.arredonda(wTotalDespesaPessoalNaoExecutadaOrc,2),
    totalIndenizacoesDemissaoVoluntaria: Numeros.arredonda(wTotalIndenizacoesDemissaoVoluntaria,2),
    totalDecorrentesDecisaoJudicial: Numeros.arredonda(wTotalDecorrentesDecisaoJudicial,2),
    totalDespesasExerciciosAnteriores: Numeros.arredonda(wTotalDespesasExerciciosAnteriores,2),
    totaloutrasDeducoes: Numeros.arredonda(wTotaloutrasDeducoes,2),
    totalInativosPensionistasRecursoVinculado: Numeros.arredonda(wTotalInativosPensionistasRecursoVinculado,2),
    totalDespesasVantagensAgentes: Numeros.arredonda(wTotalDespesasVantagensAgentes,2),
    totalDespesasPisoEnfermagem: Numeros.arredonda(wTotalDespesasPisoEnfermagem,2),
    totalPensionistas: Numeros.arredonda(wTotalPensionistas,2),
    totalDespesaLiquidaComPessoal: Numeros.arredonda(wTotalDespesaLiquidaComPessoal,2),
    totalRecursosPropriosConsorcio: Numeros.arredonda(totalRecursosPropriosConsorcio,2),
    totalGeralConsorcio: Numeros.arredonda(totalGeralConsorcio,2),
    totalRecursosPropriosConsorcioRNP: Numeros.arredonda(0,2),
    totalGeralConsorcioRNP: Numeros.arredonda(0,2),
    totalRCL: Numeros.arredonda(valorRCLTotal,2),
    totalRCLAjustada: Numeros.arredonda(valorRCLTotalAjustada,2),
    totalLimiteMaximo: Numeros.arredonda(totalLimiteMaximo,2),
    totalLimiteAlerta: Numeros.arredonda(totalLimiteAlerta,2),
    totalLimitePrudencial: Numeros.arredonda(totalLimitePrudencial,2),
    percentualPrudencialImpresso: percentualPrudencialImpresso,
    percentualAlertaImpresso: percentualAlertaImpresso,
    percentualMaximoImpresso: percentualMaximoImpresso,
    totalTransfObrigatoriaIndividuais: Numeros.arredonda(totalTransfObrigatoriaIndividuais,2),
    totalTransfObrigatoriaBancada: Numeros.arredonda(totalTransfObrigatoriaBancada,2),
    totalRecursosAgentesComunitarios: Numeros.arredonda(totalRecursosAgentesComunitarios,2),
    totalDespesaTotalPessoal: Numeros.arredonda(wTotalDespesaDTP,2),
    percentualDespesaTotalPessoal: percentualDespesaTotalPessoal+"%",
    percentualDespesaTotalPessoalSiconfi: percentualDespesaTotalPessoal,
    listaAssinaturas: listaAssinaturas,
    percentualMaximo: percentualMaximo*100,
    percentualAlerta: percentualAlerta*100,
    percentualPrudencial: percentualPrudencial*100,
    totalPessoalAtivoVencimentosRNP: Numeros.arredonda(wTotalPessoalAtivoVencimentosRNP,2),
    totalPessoalAtivoObrigacoesRNP: Numeros.arredonda(wTotalPessoalAtivoObrigacoesRNP,2),
    totalPessoalInativoAposentadoriasRNP: Numeros.arredonda(wTotalPessoalInativoAposentadoriasRNP,2),
    totalPessoalInativoPensoesRNP: Numeros.arredonda(wTotalPessoalInativoPensoesRNP,2),
    totalOutrasDespesasPessoalTerceirizacaoRNP: Numeros.arredonda(wTotalOutrasDespesasPessoalTerceirizacaoRNP,2),
    totalOutrasDespesasPessoalTerceirizacaoExceto34RNP: Numeros.arredonda(wTotalOutrasDespesasPessoalTerceirizacaoExceto34RNP,2),
    totalIndenizacoesDemissaoVoluntariaRNP: Numeros.arredonda(wTotalIndenizacoesDemissaoVoluntariaRNP,2),
    totalDecorrentesDecisaoJudicialRNP: Numeros.arredonda(wTotalDecorrentesDecisaoJudicialRNP,2),
    despesasExerciciosAnterioresRNP: Numeros.arredonda(wTotalDespesasExerciciosAnterioresRNP,2),
    totalInativosPensionistasRecursoVinculadoRNP: Numeros.arredonda(wTotalInativosPensionistasRecursoVinculadoRNP,2),
    totalDespesasVantagensAgentesRNP: Numeros.arredonda(wTotalDespesasVantagensAgentesRNP,2),
    totalDespesasPisoEnfermagemRNP: Numeros.arredonda(wTotalDespesasPisoEnfermagemRNP,2),
    totalPensionistasRNP: Numeros.arredonda(wTotalPensionistasRNP,2),
    totalPessoalAtivoRNP: Numeros.arredonda(wTotalPessoalAtivoRNP,2),
    totalPessoalInativoRNP: Numeros.arredonda(wTotalPessoalInativoRNP,2),
    totalDespesaBrutaPessoalRNP: Numeros.arredonda(wTotalDespesaBrutaPessoalRNP,2),
    totalDespesaNaoComputadasRNP: Numeros.arredonda(wTotalDespesaNaoComputadasRNP,2),
    totalDespesaPessoalNaoExecutadaOrcamentariamenteRNP: Numeros.arredonda(wTotalDespesaPessoalNaoExecutadaOrcRNP,2),
    totalDespesaLiquidaComPessoalRNP: Numeros.arredonda(wTotalDespesaLiquidaComPessoalRNP,2),
    somaDespesaBruta: Numeros.arredonda(somaDespesaBruta,2),
    somaPessoalAtivo: Numeros.arredonda(somaPessoalAtivo,2),
    somaVencimentos: Numeros.arredonda(somaVencimentos,2),
    somaObrigacoes: Numeros.arredonda(somaObrigacoes,2),
    somaPessoalInativo: Numeros.arredonda(somaPessoalInativo,2),
    somaAposentadorias: Numeros.arredonda(somaAposentadorias,2),
    somaPensoes: Numeros.arredonda(somaPensoes,2),
    somaOutrasDespesas: Numeros.arredonda(somaOutrasDespesas,2),
    somaOutrasDespesasExceto34: Numeros.arredonda(somaOutrasDespesasExceto34,2),
    somaDespesasNaoExecutadas: Numeros.arredonda(somaDespesasNaoExecutadas,2),
    somaDespesasNaoComputadas: Numeros.arredonda(somaDespesasNaoComputadas,2),
    somaIndenizacoes: Numeros.arredonda(somaIndenizacoes,2),
    somaDecisaoJudicial: Numeros.arredonda(somaDecisaoJudicial,2),
    somaExerciciosAnteriores: Numeros.arredonda(somaExerciciosAnteriores,2),
    somaInativosEPensionistas: Numeros.arredonda(somaInativosEPensionistas,2),
    somaDespesasVantagensAgentes: Numeros.arredonda(somaDespesasVantagensAgentes,2),
    somaDespesasPisoEnfermagem: Numeros.arredonda(somaDespesasPisoEnfermagem,2),
    somaPensionistas: Numeros.arredonda(somaPensionistas,2),
    somaDespesaLiquida: Numeros.arredonda(somaDespesaLiquida,2),
    somaRecursosPropriosConsorcio: Numeros.arredonda(somaRecursosPropriosConsorcio,2),
    somaTotalGeral: Numeros.arredonda(somaTotalGeral,2),
    valorTotalTransferido: Numeros.arredonda(valorTotalTransferido,2),
    valorTotalExecutado: Numeros.arredonda(valorTotalExecutado,2),
    listaEntesConsorciados: listaEntesConsorciados,
    listaConsorcios: listaConsorcios
  ];
  
  retornar listaDadosRelatorio;
}

Scripts.exportar(
  listaDadosRelatorio:anexoRGF1
)
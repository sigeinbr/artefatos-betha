saldosExercicioAnterior = importar "anexo13_saldos_exercicio_anterior_2024";
utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

def getMapasRecursos = { p_exercicio ->
  dadosParametros = Dados.contabilidade.v1.parametrosOrcamentarios.busca(criterio: "exercicio.ano = $p_exercicio", campos: "configRecurso(id,emUso)");
  if(dadosParametros.size() > 0){
    percorrer(dadosParametros){ config ->
      
      camposRecursos = "id,numero,descricao,tipo,marcadores";
      criterioRecursos = "configuracao.id = $config.configRecurso.id";
      ordenacaoRecursos = "numero asc";
      recursos = Dados.contabilidade.v1.recursos;
      
      dadosRecursos = recursos.busca(campos: camposRecursos, criterio: criterioRecursos, ordenacao: ordenacaoRecursos);
      if(dadosRecursos.size() > 0){
        percorrer(dadosRecursos){ recursos ->
          
          mascaraLimpa = recursos.numero.substituir(".","");
          descricaoRecurso = recursos.descricao;
          tipoRecurso = recursos.tipo;
          marcadores = recursos.marcadores;
          
          for(tipo in ["I","D"]){
            chaveRecurso = [ numeroRecurso: mascaraLimpa, 
                            quadroRecurso: tipo ];
            
            se(!mapaRecursos[chaveRecurso]){
              mapaRecursos[chaveRecurso] = [
                tipoRecurso: tipoRecurso,
                numeroRecurso: mascaraLimpa,
                descricaoRecurso: descricaoRecurso,
                marcadoresRecurso: marcadores,
                valorReceitaRecurso: 0.0,
                valorReceitaRecursoAnt: 0.0,
                valorDespesasRecurso: 0.0,
                valorDespesasRecursoAnt: 0.0
              ];      
            }
          } 
        }
      }
    }
  }
}

def findCSV = { listaEntidades ->
  def lEntidades = listaEntidades.collect{it.toString()}
  /*ACHA UMA ENTIDADE QUE EXISTA DENTRO DO CSV PARA UTILIZAR DE PARÂMETRO PARA A FONTE DE CSV*/
  entidadeConsolidado = "";
  achouEntidade = "false";
  fonteCSV = Dados.contabilidade.v1.fonteDadosBalancoFinanceiroAnoAnterior;
  camposFonteCSV = "entidade,exercicio,valor";
  
  percorrer(listaEntidades) { e ->
    idCorrente = e;
    se(achouEntidade=="true"){
      parar(); 
    }senao{
      try{
        dadosFonteCSV = fonteCSV.busca(parametros: [entidadeId: idCorrente,exercicio: p_exercicioAnt],campos:camposFonteCSV);
        if(dadosFonteCSV.size() > 0){
          percorrer(dadosFonteCSV){ entidadeCSV->
            if(entidadeCSV.valor != "0.0"){
              entidadeConsolidado = idCorrente;
              achouEntidade = "true";    
              parar()
            }
          }
        }
      }catch(Exception ex){
        // Erro ao buscar CSV, continua para próxima entidade
      }    
    }
  }
  
  if(achouEntidade == "false") {
    dadosEntidadesFonte = Dados.contabilidade.v1.entidades.busca(campos: "nome,id");
    if(dadosEntidadesFonte.size() > 0){
      percorrer(dadosEntidadesFonte){ entidadeFonte ->
        idCorrente = entidadeFonte.id
        se(achouEntidade=="true"){
          parar(); 
        }senao{
          dadosFonteCSV2 = fonteCSV.busca(parametros: [entidadeId: idCorrente,exercicio: p_exercicioAnt],campos:camposFonteCSV);
          if(dadosFonteCSV2.size() > 0){
            percorrer(dadosFonteCSV2){ entidadeCSV ->
              if(entidadeCSV.valor != "0.0"){
                if(lEntidades.contains(entidadeCSV.entidade)){
                  entidadeConsolidado = idCorrente;
                  achouEntidade = "true";    
                  parar()
                }
              }
            }
          }
        }
      }
    }
  }
  
  return achouEntidade;
}

def verificaEquivalencias = { p_exercicio, entidades, mascaras, equivalencias ->
  listaEquivalencias = [];
  fonteItensEquivalenciasInformados = Dados.contabilidade.v1.itensEquivalenciasInformados;
  camposItensEquivalenciasInformados = "valor, item(descricao), equivalencia(mascara, exercicio(ano), entidade(id), configuracaoEquivalencia.descricao)";
  
  filtroItensEquivalenciasInformados = "equivalencia.exercicio.ano = $p_exercicio and equivalencia.entidade.id = $entidades";
  
  if(mascaras.size() > 0){
    filtroItensEquivalenciasInformados += " and (";
    index = 0;
    for(masc in mascaras){
      filtroItensEquivalenciasInformados += (index == 0 ? "equivalencia.mascara like '$masc%'" : " or equivalencia.mascara like '$masc%'");
      index++;
    }
    filtroItensEquivalenciasInformados += ")";
  }
  
  if(equivalencias){
    filtroItensEquivalenciasInformados += " and equivalencia.configuracaoEquivalencia.descricao in ('${equivalencias.join("','")}')";
  }
  
  dadosItensEquivalenciasInformados = fonteItensEquivalenciasInformados.busca(criterio: filtroItensEquivalenciasInformados, campos: camposItensEquivalenciasInformados)
  
  for(itemEquiv in dadosItensEquivalenciasInformados) { 
    if((itemEquiv.equivalencia.mascara.take(4) == "4513" && itemEquiv.equivalencia.configuracaoEquivalencia.descricao in ['Transferências financeiras recebidas'] == false) || 
       (itemEquiv.equivalencia.mascara.take(4) == "3513" && itemEquiv.equivalencia.configuracaoEquivalencia.descricao in ['Transferências financeiras concedidas'] == false)) {
      continue;
    }
    
    listaEquivalencias << [entidade: itemEquiv.equivalencia.entidade.id, descricao: itemEquiv.valor, mascara: itemEquiv.equivalencia.mascara, configuracao: itemEquiv.equivalencia.configuracaoEquivalencia.descricao]
  }
  
  return listaEquivalencias;
}

def getFonteMarcador = { marcadores ->
  fonteRecurso = "";
  switch(marcadores) {
    case { it -> it.expressao(~/Recursos Livres: Não Vinculados/).encontrouPadrao() }: fonteRecurso = "500"; break;
    case { it -> it.expressao(~/MDE/).encontrouPadrao() && it.expressao(~/MDE: Impostos e transferências destinados MDE/).encontrouPadrao() == false }: fonteRecurso = "540"; break;
    case { it -> it.expressao(~/ASPS/).encontrouPadrao() && it.expressao(~/ASPS (Não computadas)/).encontrouPadrao() == false }: fonteRecurso =  "600"; break;
    case { it -> it.expressao(~/(Assistência Social: Transferências do SUAS|Assistência Social: Convênios)/).encontrouPadrao() }: fonteRecurso = "660"; break;
    case { it -> it.expressao(~/RPPS: Plano Previdenciário/).encontrouPadrao() }: fonteRecurso = "800"; break;
    case { it -> it.expressao(~/RPPS: Plano Financeiro/).encontrouPadrao() }: fonteRecurso = "801"; break;
    case { it -> it.expressao(~/RPPS: Taxa de Administração/).encontrouPadrao() }: fonteRecurso = "802"; break;
    case { it -> it.expressao(~/Outros Recursos Previdenciários/).encontrouPadrao() }: fonteRecurso = "803"; break;
    case { it -> it.expressao(~/(Outras Transferências de Convênios|Outras Vinculações de Transferências)/).encontrouPadrao() }: fonteRecurso = "700"; break;
    case { it -> it.expressao(~/(Operações de crédito: Exceto destinadas a MDE e ASPS|Alienação: De Bens e Ativos|Recursos Vinculados a Fundos|Outras Vinculações Legais)/).encontrouPadrao() }: fonteRecurso = "754"; break;
    default: fonteRecurso = "898"
  }
  return fonteRecurso;
}

esquema = [
  mesInicio: Esquema.caracter,
  mesFim: Esquema.caracter,
  totalGeralReceitas: Esquema.numero,
  totalGeralReceitasAnt: Esquema.numero,
  valorTotalOrdinaria: Esquema.numero,
  valorTotalOrdinariaAnt: Esquema.numero,
  valorTotalVinculada: Esquema.numero,
  valorTotalVinculadaAnt: Esquema.numero,
  valorTotalIngressosVinculadaRPPS: Esquema.numero,
  valorTotalIngressosVinculadaRPPSAnt: Esquema.numero,
  valorReceitaCorrente: Esquema.numero,
  valorReceitaCorrenteAnt: Esquema.numero,
  valorReceitaCapital: Esquema.numero,
  valorReceitaCapitalAnt: Esquema.numero,
  listaIngressosRecursosOrdinarios: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  listaIngressosRecursosVinculados: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  listaReceitasCorrentes: Esquema.lista(Esquema.objeto([
    valorReceitaImpostosTaxasContribMelhoria: Esquema.numero,
    valorReceitaImpostosTaxasContribMelhoriaAnt: Esquema.numero,
    valorReceitaContribuicoes: Esquema.numero,
    valorReceitaContribuicoesAnt: Esquema.numero,
    valorReceitaPatrimonial: Esquema.numero,
    valorReceitaPatrimonialAnt: Esquema.numero,
    valorReceitaAgropecuaria: Esquema.numero,
    valorReceitaAgropecuariaAnt: Esquema.numero,
    valorIndustrial: Esquema.numero,
    valorIndustrialAnt: Esquema.numero,
    valorReceitaServicos: Esquema.numero,
    valorReceitaServicosAnt: Esquema.numero,
    valorReceitaTransferenciasCorrentes: Esquema.numero,
    valorReceitaTransferenciasCorrentesAnt: Esquema.numero,
    valorOutrasReceitas: Esquema.numero,
    valorOutrasReceitasAnt: Esquema.numero
  ])),  
  listaReceitasCapital: Esquema.lista(Esquema.objeto([
    valorOperacoesDeCreditos: Esquema.numero,
    valorOperacoesDeCreditosAnt: Esquema.numero,
    valorAlienacaoDeBens: Esquema.numero,
    valorAlienacaoDeBensAnt: Esquema.numero,
    valorAmortizacaoDeemprestimos: Esquema.numero,
    valorAmortizacaoDeemprestimosAnt:Esquema.numero,
    valorTransferenciasDeCapital: Esquema.numero,
    valorTransferenciasDeCapitalAnt: Esquema.numero,
    valorOutrasReceitasDeCapital: Esquema.numero,
    valorOutrasReceitasDeCapitalAnt: Esquema.numero
  ])),
  
  totalGeralDespesaOrcamentaria: Esquema.numero,
  totalGeralDespesaOrcamentariaAnt: Esquema.numero,
  valorTotalDespesaOrdinaria: Esquema.numero,
  valorTotalDespesaOrdinariaAnt: Esquema.numero,
  valorTotalDespesaVinculada: Esquema.numero,
  valorTotalDespesaVinculadaAnt: Esquema.numero,
  valorTotalDispendiosVinculadaRPPS: Esquema.numero,
  valorTotalDispendiosVinculadaRPPSAnt: Esquema.numero,
  valorDespesasCorrentes: Esquema.numero,
  valorDespesasCorrentesAnt: Esquema.numero,
  valorDespesasCapital: Esquema.numero,
  valorDespesasCapitalAnt: Esquema.numero,
  listaDispendiosRecursosOrdinarios: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),
  listaDispendiosRecursosVinculados: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),  
  listaDespesasCorrente: Esquema.lista(Esquema.objeto([
    valorPessoalEncargos: Esquema.numero,
    valorPessoalEncargosAnt: Esquema.numero,
    valorJurosEncargos: Esquema.numero,
    valorOutrasDespesasCorrentes: Esquema.numero,
    valorInvestimentos: Esquema.numero,
    valorInversoes: Esquema.numero,
    valorAmortizacao: Esquema.numero,  
    valorPessoalEncargosAnt:Esquema.numero,
    valorJurosEncargosAnt: Esquema.numero,
    valorOutrasDespesasCorrentesAnt: Esquema.numero,
    valorInvestimentosAnt: Esquema.numero,
    valorInversoesAnt: Esquema.numero,
    valorAmortizacaoAnt: Esquema.numero
  ])),   
  listaDespesasCapital: Esquema.lista(Esquema.objeto([
    valorPessoalEncargosCapital: Esquema.numero,
    valorJurosEncargosCapital: Esquema.numero,
    valorOutrasDespesasCorrentesCapital: Esquema.numero,
    valorInvestimentosCapital: Esquema.numero,
    valorInversoesCapital: Esquema.numero,
    valorAmortizacaoCapital: Esquema.numero,  
    valorPessoalEncargosCapitalAnt: Esquema.numero,  
    valorJurosEncargosCapitalAnt: Esquema.numero,
    valorOutrasDespesasCorrentesCapitalAnt: Esquema.numero,
    valorInvestimentosCapitalAnt: Esquema.numero,
    valorInversoesCapitalAnt: Esquema.numero,
    valorAmortizacaoCapitalAnt: Esquema.numero
  ])),
  
  valorTotalTransfRecebida: Esquema.numero,
  valorTotalTransfRecebidaAnt: Esquema.numero,
  valorTotalTransfConcedida: Esquema.numero,
  valorTotalTransfConcedidaAnt: Esquema.numero,
  valorTransfRecebida: Esquema.numero,
  valorTransfRecebidaAnt: Esquema.numero,
  valorTransfRecebidaIndependente: Esquema.numero,
  valorTransfRecebidaIndependenteAnt: Esquema.numero,
  valorTransfRecebidaRPPS: Esquema.numero,
  valorTransfRecebidaRPPSAnt: Esquema.numero,
  valorTransfRecebidaRGPS: Esquema.numero,
  valorTransfRecebidaRGPSAnt: Esquema.numero,
  valorTransfConcedida: Esquema.numero,
  valorTransfConcedidaAnt: Esquema.numero,
  valorTransfConcedidaIndependente: Esquema.numero,
  valorTransfConcedidaIndependenteAnt: Esquema.numero,
  valorTransfConcedidaRPPS: Esquema.numero,
  valorTransfConcedidaRPPSAnt: Esquema.numero,
  valorTransfConcedidaRGPS: Esquema.numero,
  valorTransfConcedidaRGPSAnt: Esquema.numero,
  listaTransRecebida: Esquema.lista(Esquema.objeto([
    nomeTransRecebidaLista: Esquema.caracter,
    valorTransfRecebidaLista: Esquema.numero,
    valorTransfRecebidaListaAnt: Esquema.numero
  ])),
  listaTransConcedida: Esquema.lista(Esquema.objeto([
    nomeTransConcedidaLista: Esquema.caracter,
    valorTransfConcedidaLista: Esquema.numero,
    valorTransfConcedidaListaAnt: Esquema.numero
  ])), 
  
  valorIngressosResgatesInvestAplicacoes: Esquema.numero,
  valorIngressosResgatesInvestAplicacoesAnt: Esquema.numero,
  valorDispendiosResgatesInvestAplicacoes: Esquema.numero,
  valorDispendiosResgatesInvestAplicacoesAnt: Esquema.numero,
  
  totalExtraIngressos: Esquema.numero,
  totalExtraIngressosAnt: Esquema.numero,
  restosNãoProcessados: Esquema.numero,
  restosNãoProcessadosAnt: Esquema.numero,
  restosProcessados: Esquema.numero,
  restosProcessadosAnt: Esquema.numero,
  valorDepositos: Esquema.numero,
  valorDepositosAnt: Esquema.numero,
  valorIngressosOutrosRecebimentosExtra: Esquema.numero,
  valorIngressosOutrosRecebimentosExtraAnt: Esquema.numero,
  listaReceitaExtra: Esquema.lista(Esquema.objeto([
    nomeReceitaExtra: Esquema.caracter,
    valorReceitaExtra: Esquema.numero,
    valorReceitaExtraAnt: Esquema.numero
  ])),  
  listaRetencoesReceita:  Esquema.lista(Esquema.objeto([
    nomeRetencoes: Esquema.caracter,
    valorRetencoes: Esquema.numero,
    valorRetencoesAnt: Esquema.numero
  ])), 
  totalExtraDispendios: Esquema.numero,
  totalExtraDispendiosAnt: Esquema.numero,
  pagosNaoProcessados: Esquema.numero,
  pagosNaoProcessadosAnt: Esquema.numero,
  pagosProcessados: Esquema.numero,
  pagosProcessadosAnt: Esquema.numero,
  valorDepositosDespesa: Esquema.numero,
  valorDepositosDespesaAnt: Esquema.numero,
  valorDispendiosOutrosRecebimentosExtra: Esquema.numero,
  valorDispendiosOutrosRecebimentosExtraAnt: Esquema.numero, 
  listaDespesaExtra: Esquema.lista(Esquema.objeto([
    nomeDespesaExtra: Esquema.caracter,
    valorDespesaExtra: Esquema.numero,
    valorDespesaExtraAnt: Esquema.numero
  ])),    
  listaRetencoesDespesa: Esquema.lista(Esquema.objeto([
    nomeRetencoes: Esquema.caracter,
    valorRetencoes: Esquema.numero,
    valorRetencoesAnt: Esquema.numero
  ])), 
  
  totalSaldosAnteriores: Esquema.numero,
  totalSaldosAnterioresAnt: Esquema.numero,
  saldoAnteriorCaixa: Esquema.numero,
  saldoAnteriorCaixaAnt: Esquema.numero,
  saldoAnteriorCaixaRPPS: Esquema.numero,
  saldoAnteriorCaixaRPPSAnt: Esquema.numero,
  saldoAnteriorDepositosRestituiveis: Esquema.numero,
  saldoAnteriorDepositosRestituiveisAnt: Esquema.numero,
  totalSaldosAtuais: Esquema.numero,
  totalSaldosAtuaisAnt: Esquema.numero,
  saldoAtualCaixa: Esquema.numero,
  saldoAtualCaixaAnt: Esquema.numero,
  saldoAtualCaixaRPPS: Esquema.numero,
  saldoAtualCaixaRPPSAnt: Esquema.numero,
  saldoAtualDepositosRestituiveis: Esquema.numero,
  saldoAtualDepositosRestituiveisAnt: Esquema.numero,
  totalIngressos: Esquema.numero,
  totalIngressosAnt: Esquema.numero,
  totalDispendios: Esquema.numero,
  totalDispendiosAnt: Esquema.numero,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([ nome: Esquema.caracter,
                                                  cpf: Esquema.caracter,
                                                  funcao: Esquema.caracter,
                                                  complemento: Esquema.caracter ])),
  valorIngressosEducacao: Esquema.numero,
  valorIngressosEducacaoAnt: Esquema.numero,
  listaIngressosRecursosEducacao: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  valorIngressosSaude: Esquema.numero,
  valorIngressosSaudeAnt: Esquema.numero,
  listaIngressosRecursosSaude: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  valorIngressosAssistSocial: Esquema.numero,
  valorIngressosAssistSocialAnt: Esquema.numero,
  listaIngressosRecursosAssistSocial: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  valorIngressosPrevExcetoRPPS: Esquema.numero,
  valorIngressosPrevExcetoRPPSAnt: Esquema.numero,
  listaIngressosRecursosPrevExcetoRPPS: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  valorIngressosDemaisVincTransf: Esquema.numero,
  valorIngressosDemaisVincTransfAnt: Esquema.numero,
  listaIngressosRecursosDemaisVincTransf: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  valorIngressosDemaisVinculacoes: Esquema.numero,
  valorIngressosDemaisVinculacoesAnt: Esquema.numero,
  listaIngressosRecursosDemaisVincLegais: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  valorIngressosOutrasVinculacoes: Esquema.numero,
  valorIngressosOutrasVinculacoesAnt: Esquema.numero,
  listaIngressosRecursosOutrasVinculacoes: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  valorIngressosFundoCapitalizacao: Esquema.numero,
  valorIngressosFundoCapitalizacaoAnt: Esquema.numero,
  listaIngressosRecursosFundoCapitalizacao: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  valorIngressosFundoReparticao: Esquema.numero,
  valorIngressosFundoReparticaoAnt: Esquema.numero,
  listaIngressosRecursosFundoReparticao: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  valorIngressosTaxaAdm: Esquema.numero,
  valorIngressosTaxaAdmAnt: Esquema.numero,
  listaIngressosRecursosTaxaAdm: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  valorDispendiosEducacao: Esquema.numero,
  valorDispendiosEducacaoAnt: Esquema.numero,
  listaDispendiosRecursosEducacao: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),
  valorDispendiosSaude: Esquema.numero,
  valorDispendiosSaudeAnt: Esquema.numero,
  listaDispendiosRecursosSaude: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),
  valorDispendiosAssistSocial: Esquema.numero,
  valorDispendiosAssistSocialAnt: Esquema.numero,
  listaDispendiosRecursosAssistSocial: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),
  valorDispendiosPrevExcetoRPPS: Esquema.numero,
  valorDispendiosPrevExcetoRPPSAnt: Esquema.numero,
  listaDispendiosRecursosPrevExcetoRPPS: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),
  valorDispendiosDemaisVincTransf: Esquema.numero,
  valorDispendiosDemaisVincTransfAnt: Esquema.numero,
  listaDispendiosRecursosDemaisVincTransf: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),
  valorDispendiosDemaisVinculacoes: Esquema.numero,
  valorDispendiosDemaisVinculacoesAnt: Esquema.numero,
  listaDispendiosRecursosDemaisVincLegais: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),
  valorDispendiosOutrasVinculacoes: Esquema.numero,
  valorDispendiosOutrasVinculacoesAnt: Esquema.numero,
  listaDispendiosRecursosOutrasVinculacoes: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),
  valorDispendiosFundoCapitalizacao: Esquema.numero,
  valorDispendiosFundoCapitalizacaoAnt: Esquema.numero,
  listaDispendiosRecursosFundoCapitalizacao: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),
  valorDispendiosFundoReparticao: Esquema.numero,
  valorDispendiosFundoReparticaoAnt: Esquema.numero,
  listaDispendiosRecursosFundoReparticao: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),
  valorDispendiosTaxaAdm: Esquema.numero,
  valorDispendiosTaxaAdmAnt: Esquema.numero,
  listaDispendiosRecursosTaxaAdm: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ]))
]  

fonte = Dados.dinamico.v2.novo(esquema);

p_exercicio = parametros.p_exercicio?.valor?:nulo;
p_periodo_inicial = parametros.p_periodo_inicial?.valor?:nulo;
p_periodo_final = parametros.p_periodo_final?.valor?:nulo;
p_liquidada = parametros.p_liquidada.selecionado.valor;
p_entidadeId = parametros.p_entidadeId?.selecionados?.valor?:nulo;
p_assinantes = parametros.p_assinantes?.selecionado?.valor?:nulo;
p_consolidado = parametros.p_consolidado?.selecionado.valor;
p_tipoPeriodo = parametros.p_tipoPeriodo?.selecionado.valor;
p_tipoModelo = parametros.p_tipoModelo?.selecionado.valor;
emitirAnoAnt = parametros.p_emitirAnoAnt?.selecionado?.valor ?: "N";
p_listaClassif = parametros.p_listaClassif?.selecionado?.valor?:nulo;
pAjusteExtraCadastral = ((parametros.p_ajuste_extra_fisico?.selecionado?.valor?:"N") == "S");
p_aportesRPPS = ((parametros.p_aportesRPPS?.selecionado?.valor?:"N") == "S");

println "pAjusteExtraCadastral : ${pAjusteExtraCadastral} "
p_exercicioAnt = (p_exercicio - 1);

ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

def mapConfigSTN = utilitarios.configRecursosSTN(p_exercicio);
def usaConfigSTN = mapConfigSTN.size() > 0 ? true : false; 

mapConfigSTNAnt = [:];

se(p_tipoPeriodo == "A") {
  p_periodo_inicial = 01;
  p_periodo_final = 12;
}senao {
  se(!p_periodo_inicial) { p_periodo_inicial = 01; }
  se(!p_periodo_final) { p_periodo_final = 12; }
}

if(p_periodo_inicial > 12 || p_periodo_final > 12){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' e 'Mês Fim', deve ser compreendido entre 1 e 12!")
}

if(p_periodo_inicial > p_periodo_final){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' não pode ser maior que o argumento 'Mês Fim'!")
}

dataInicial = Datas.data(p_exercicio,p_periodo_inicial,1).formatar('yyyy-MM-dd')
dataFinal = utilitarios.ultimoDiaMes(p_periodo_final,p_exercicio).formatar('yyyy-MM-dd')

listaEntidades = [];
criterioEntidades = (p_consolidado == 'S' || (p_consolidado == 'N' && p_entidadeId == nulo)) ? "id > 0" : "id in (${p_entidadeId.join(',')})";
dadosEntidades = Dados.contabilidade.v1.entidades.busca(campos:"id", criterio: criterioEntidades);
if(dadosEntidades.size() > 0){
  percorrer(dadosEntidades){ e ->
    listaEntidades << e.id
  }
}

param  = [
  p_exercicio: p_exercicioAnt,  	
  p_periodo_inicial: p_periodo_inicial,
  p_periodo_final: p_periodo_final,
  p_liquidada: p_liquidada,
  p_entidadeId: listaEntidades,    
  p_consolidado: p_consolidado,
  p_tipoPeriodo: p_tipoPeriodo,
  p_tipoModelo: p_tipoModelo,
  emitirAnoAnt: 'N',
  p_listaClassif: p_listaClassif,
  usaConfigSTN: usaConfigSTN,
  p_aportesRPPS: p_aportesRPPS
]

dadosCSV = false;
achouEntidade = "false";

mapaRecursos = [:];
mapaTransRecebida = [:];
mapaTransConcedida = [:];
mapaExtraOrcamentarias = [:];

listaIngressosRecursosOrdinarios = [];
listaIngressosRecursosVinculados = [];
listaDispendiosRecursosOrdinarios = [];
listaDispendiosRecursosVinculados = [];
listaDespesasCorrente = [];
listaDespesasCapital = [];
listaReceitasCorrentes = [];
listaReceitasCapital = [];
listaTransRecebida = [];
listaTransConcedida = [];
listaReceitaExtra = [];
listaReceitaExtraAnt = [];
listaRetencoesReceita = [];
listaRetencoesReceitaAnt = [];
listaDespesaExtra = [];
listaDespesaExtraAnt = [];
listaRetencoesDespesa = [];
listaRetencoesDespesaAnt = [];
listaIngressosRecursosEducacao = [];
listaIngressosRecursosSaude = [];
listaIngressosRecursosAssistSocial = [];
listaIngressosRecursosPrevExcetoRPPS = [];
listaIngressosRecursosDemaisVincTransf = [];
listaIngressosRecursosDemaisVincLegais = [];
listaIngressosRecursosOutrasVinculacoes = [];
listaIngressosRecursosFundoCapitalizacao = [];
listaIngressosRecursosFundoReparticao = [];
listaIngressosRecursosTaxaAdm = [];
listaDispendiosRecursosEducacao = [];
listaDispendiosRecursosSaude = [];
listaDispendiosRecursosAssistSocial = [];
listaDispendiosRecursosPrevExcetoRPPS = [];
listaDispendiosRecursosDemaisVincTransf = [];
listaDispendiosRecursosDemaisVincLegais = [];
listaDispendiosRecursosOutrasVinculacoes = [];
listaDispendiosRecursosFundoCapitalizacao = [];
listaDispendiosRecursosFundoReparticao = [];
listaDispendiosRecursosTaxaAdm = [];

valorTotalOrdinaria = 0.0;
valorTotalOrdinariaAnt = 0.0;
valorTotalVinculada = 0.0;
valorTotalVinculadaAnt = 0.0;
totalGeralReceitas = 0.0;
totalGeralReceitasAnt = 0.0;
valorTotalDespesaOrdinaria = 0.0;
valorTotalDespesaOrdinariaAnt = 0.0;
valorTotalDespesaVinculada = 0.0;
valorTotalDespesaVinculadaAnt = 0.0;
totalGeralDespesaOrcamentaria = 0.0;
totalGeralDespesaOrcamentariaAnt = 0.0;
valorTotalIngressosVinculadaRPPS = 0.0;
valorTotalIngressosVinculadaRPPSAnt = 0.0;
valorTotalDispendiosVinculadaRPPS = 0.0;
valorTotalDispendiosVinculadaRPPSAnt = 0.0;

valorReceitaCorrente = 0.0;
valorReceitaCorrenteAnt = 0.0;
valorReceitaCapital = 0.0;
valorReceitaCapitalAnt = 0.0;
valorReceitaImpostosTaxasContribMelhoria = 0.0;
valorReceitaImpostosTaxasContribMelhoriaAnt = 0.0;
valorReceitaContribuicoes = 0.0;
valorReceitaContribuicoesAnt = 0.0;
valorReceitaPatrimonial = 0.0;
valorReceitaPatrimonialAnt = 0.0;
valorReceitaAgropecuaria = 0.0;
valorReceitaAgropecuariaAnt = 0.0;
valorIndustrial = 0.0;
valorIndustrialAnt = 0.0;
valorReceitaServicos = 0.0;
valorReceitaServicosAnt = 0.0;
valorReceitaTransferenciasCorrentes = 0.0;
valorReceitaTransferenciasCorrentesAnt = 0.0;
valorOutrasReceitas = 0.0;
valorOutrasReceitasAnt = 0.0;
valorOperacoesDeCreditos = 0.0;
valorOperacoesDeCreditosAnt = 0.0;
valorAlienacaoDeBens = 0.0;
valorAlienacaoDeBensAnt = 0.0;
valorAmortizacaoDeemprestimos = 0.0;
valorAmortizacaoDeemprestimosAnt = 0.0;
valorTransferenciasDeCapital = 0.0;
valorTransferenciasDeCapitalAnt = 0.0;
valorOutrasReceitasDeCapital = 0.0;
valorOutrasReceitasDeCapitalAnt = 0.0;

valorIngressosEducacao = 0.0;
valorIngressosEducacaoAnt = 0.0;
valorIngressosSaude = 0.0;
valorIngressosSaudeAnt = 0.0;
valorIngressosAssistSocial = 0.0;
valorIngressosAssistSocialAnt = 0.0;
valorIngressosPrevExcetoRPPS = 0.0;
valorIngressosPrevExcetoRPPSAnt = 0.0;
valorIngressosDemaisVincTransf = 0.0;
valorIngressosDemaisVincTransfAnt = 0.0;
valorIngressosDemaisVinculacoes = 0.0;
valorIngressosDemaisVinculacoesAnt = 0.0;
valorIngressosOutrasVinculacoes = 0.0;
valorIngressosOutrasVinculacoesAnt = 0.0;
valorIngressosFundoCapitalizacao = 0.0;
valorIngressosFundoCapitalizacaoAnt = 0.0;
valorIngressosFundoReparticao = 0.0;
valorIngressosFundoReparticaoAnt = 0.0;
valorIngressosTaxaAdm = 0.0;
valorIngressosTaxaAdmAnt = 0.0;

valorDespesasCorrentes = 0.0;
valorDespesasCorrentesAnt = 0.0;
valorDespesasCapital = 0.0;
valorDespesasCapitalAnt = 0.0;
valorPessoalEncargos = 0.0;
valorPessoalEncargosAnt = 0.0;
valorJurosEncargos = 0.0;
valorJurosEncargosAnt = 0.0;
valorOutrasDespesasCorrentes = 0.0;
valorOutrasDespesasCorrentesAnt = 0.0;
valorInvestimentos = 0.0;
valorInvestimentosAnt = 0.0;
valorInversoes = 0.0;
valorInversoesAnt = 0.0;
valorAmortizacao = 0.0;
valorAmortizacaoAnt = 0.0;
valorPessoalEncargosCapital = 0.0;
valorPessoalEncargosCapitalAnt = 0.0;
valorJurosEncargosCapital = 0.0;
valorJurosEncargosCapitalAnt = 0.0;
valorOutrasDespesasCorrentesCapital = 0.0;
valorOutrasDespesasCorrentesCapitalAnt = 0.0;
valorInvestimentosCapital = 0.0;
valorInvestimentosCapitalAnt = 0.0;
valorInversoesCapital = 0.0;
valorInversoesCapitalAnt = 0.0;
valorAmortizacaoCapital = 0.0;
valorAmortizacaoCapitalAnt = 0.0;

valorDispendiosEducacao = 0.0;
valorDispendiosEducacaoAnt = 0.0;
valorDispendiosSaude = 0.0;
valorDispendiosSaudeAnt = 0.0;
valorDispendiosAssistSocial = 0.0;
valorDispendiosAssistSocialAnt = 0.0;
valorDispendiosPrevExcetoRPPS = 0.0;
valorDispendiosPrevExcetoRPPSAnt = 0.0;
valorDispendiosDemaisVincTransf = 0.0;
valorDispendiosDemaisVincTransfAnt = 0.0;
valorDispendiosDemaisVinculacoes = 0.0;
valorDispendiosDemaisVinculacoesAnt = 0.0;
valorDispendiosOutrasVinculacoes = 0.0;
valorDispendiosOutrasVinculacoesAnt = 0.0;
valorDispendiosFundoCapitalizacao = 0.0;
valorDispendiosFundoCapitalizacaoAnt = 0.0;
valorDispendiosFundoReparticao = 0.0;
valorDispendiosFundoReparticaoAnt = 0.0;
valorDispendiosTaxaAdm = 0.0;
valorDispendiosTaxaAdmAnt = 0.0;

valorTransfRecebida = 0.0;
valorTransfRecebidaAnt = 0.0;
valorTransfRecebidaIndependente = 0.0;
valorTransfRecebidaIndependenteAnt = 0.0;
valorTransfRecebidaRPPS = 0.0;
valorTransfRecebidaRPPSAnt = 0.0;
valorTransfRecebidaRGPS = 0.0;
valorTransfRecebidaRGPSAnt = 0.0;
valorTransfConcedida = 0.0;
valorTransfConcedidaAnt = 0.0;
valorTransfConcedidaIndependente = 0.0;
valorTransfConcedidaIndependenteAnt = 0.0;
valorTransfConcedidaRPPS = 0.0;
valorTransfConcedidaRPPSAnt = 0.0;
valorTransfConcedidaRGPS = 0.0;
valorTransfConcedidaRGPSAnt = 0.0;

valorIngressosResgatesInvestAplicacoes = 0.0;
valorDispendiosResgatesInvestAplicacoes = 0.0;
valorIngressosResgatesInvestAplicacoesAnt = 0.0;
valorDispendiosResgatesInvestAplicacoesAnt = 0.0;

valorDespesasEmpenhadas = 0.0;
valorDespesasLiquidadas = 0.0;
valorDespesasPagas = 0.0;

restosNãoProcessados = 0.0;
restosNãoProcessadosAnt = 0.0;
restosProcessados = 0.0;
restosProcessadosAnt = 0.0;
pagosNaoProcessados = 0.0;
pagosNaoProcessadosAnt = 0.0;
pagosProcessados = 0.0;
pagosProcessadosAnt = 0.0;
valorDepositos = 0.0;
valorDepositosAnt = 0.0;
valorDepositosDespesa = 0.0;
valorDepositosDespesaAnt = 0.0;
valorIngressosOutrosRecebimentosExtra = 0.0;
valorIngressosOutrosRecebimentosExtraAnt = 0.0;
valorDispendiosOutrosRecebimentosExtra = 0.0;
valorDispendiosOutrosRecebimentosExtraAnt = 0.0;

saldoAnteriorCaixa = 0.0;
saldoAnteriorCaixaAnt = 0.0;
saldoAtualCaixa = 0.0;
saldoAtualCaixaAnt = 0.0;
saldoAnteriorCaixaRPPS = 0.0;
saldoAnteriorCaixaRPPSAnt = 0.0;
saldoAtualCaixaRPPS = 0.0;
saldoAtualCaixaRPPSAnt = 0.0;
saldoAnteriorDepositosRestituiveis = 0.0;
saldoAnteriorDepositosRestituiveisAnt = 0.0;
saldoAtualDepositosRestituiveis = 0.0;
saldoAtualDepositosRestituiveisAnt = 0.0;

valorOutrosRecebimentosExtra = 0.0;
complementoAjustesFinanceiros = 0.0;

//Configurações Cloud
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}.id;

getMapasRecursos(p_exercicio);

se(emitirAnoAnt == "S"){
  
  mapConfigSTNAnt = utilitarios.configRecursosSTN(p_exercicioAnt);
  
  try{
    achouEntidade = findCSV(listaEntidades);
  }catch(Exception ex){
    achouEntidade = "false";
  }
  
  
  // Inicializar listas do ano anterior
  listaReceitaExtraAnt = [];
  listaDespesaExtraAnt = [];
  listaRetencoesReceitaAnt = [];
  listaRetencoesDespesaAnt = [];
  
  
  // Flag para indicar se precisa calcular valores diretamente
  calcularDiretamente = false;
  
  se(achouEntidade == "true"){
    BFAnoAnt = Dados.contabilidade.v1.fonteDadosBalancoFinanceiroAnoAnterior;
    camposBFAnoAnt = "entidade,tipoRecurso,quadro,chave,valor,linha,mes,exercicio"
    p_BFAnoAnt =  [
      exercicio: p_exercicioAnt,
      entidadeId: entidadeConsolidado
    ];
    
    //Percorre a fonte de Anos Anteriores
    dadosBFAnoAnt = BFAnoAnt.busca(campos: camposBFAnoAnt,parametros: p_BFAnoAnt);
    if(dadosBFAnoAnt.size() > 0){
      percorrer(dadosBFAnoAnt){ anoAnt ->
      
      se((Integer.valueOf(anoAnt.exercicio) != p_exercicioAnt)){ continuar(); }
      se((Integer.valueOf(anoAnt.entidade) != listaEntidades.find{item -> item == Integer.valueOf(anoAnt.entidade)})){ continuar(); }
      
      dadosCSV = true;
      mascaraAnoAnt = anoAnt.chave;
      linhaAnoAnt = anoAnt.linha;
      valorAnoAnt = Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
      quadroRecurso = anoAnt.quadro;    
      
      se(anoAnt.tipoRecurso != ""){
        se(anoAnt.tipoRecurso == "O"){
          tipoRecurso = "ORDINARIO"
        }senao{
          tipoRecurso = "VINCULADO"
        }
      }
          
      switch(mascaraAnoAnt){
        case "REC_ORCAM_IMPOSTOS_TAXAS_CONTRIB_MELHORIA": valorReceitaImpostosTaxasContribMelhoriaAnt += valorAnoAnt; break;
        case "REC_ORCAM_CONTRIBUICOES": valorReceitaContribuicoesAnt += valorAnoAnt; break;
        case "REC_ORCAM_AGROPECUARIA": valorReceitaAgropecuariaAnt += valorAnoAnt; break;
        case "REC_ORCAM_PATRIMONIAL": valorReceitaPatrimonialAnt += valorAnoAnt; break;
        case "REC_ORCAM_SERVICOS": valorReceitaServicosAnt += valorAnoAnt; break;
        case "REC_ORCAM_INDUSTRIAL": valorIndustrialAnt += valorAnoAnt; break;
        case "REC_ORCAM_TRANSFERENCIAS_CORRENTES": valorReceitaTransferenciasCorrentesAnt += valorAnoAnt; break;
        case "REC_ORCAM_OUTRAS_RECEITAS_CORRENTES": valorOutrasReceitasAnt += valorAnoAnt; break;
        case "REC_ORCAM_OPERACOES_CREDITO": valorOperacoesDeCreditosAnt += valorAnoAnt; break;
        case "REC_ORCAM_ALIENACAO_BENS": valorAlienacaoDeBensAnt += valorAnoAnt; break;
        case "REC_ORCAM_AMORTIZACAO_EMPRESTIMOS": valorAmortizacaoDeemprestimosAnt += valorAnoAnt; break;
        case "REC_ORCAM_TRANSFERENCIAS_CAPITAL": valorTransferenciasDeCapitalAnt += valorAnoAnt; break;
        case "REC_ORCAM_OUTRAS_RECEITAS_CAPITAL": valorOutrasReceitasDeCapitalAnt += valorAnoAnt; break;
        case "DESP_ORCAM_CORRENTE_PESSOAL_ENCARGOS": valorPessoalEncargosAnt += valorAnoAnt; break;
        case "DESP_ORCAM_CORRENTE_JUROS_ENCARGOS": valorJurosEncargosAnt += valorAnoAnt; break;
        case "DESP_ORCAM_CORRENTE_OUTRAS_DESP_CORRENTES": valorOutrasDespesasCorrentesAnt += valorAnoAnt; break;
        case "DESP_ORCAM_CORRENTE_INVESTIMENTOS": valorInvestimentosAnt += valorAnoAnt; break;
        case "DESP_ORCAM_CORRENTE_INVERSOES_FINANCEIRAS": valorInversoesAnt += valorAnoAnt; break;
        case "DESP_ORCAM_CORRENTE_AMORTIZACAO_DIVIDA": valorAmortizacaoAnt += valorAnoAnt; break;
        case "DESP_ORCAM_CAPITAL_PESSOAL_ENCARGOS": valorPessoalEncargosCapitalAnt += valorAnoAnt; break;
        case "DESP_ORCAM_CAPITAL_JUROS_ENCARGOS": valorJurosEncargosCapitalAnt += valorAnoAnt; break;
        case "DESP_ORCAM_CAPITAL_OUTRAS_DESP_CAPITALS": valorOutrasDespesasCorrentesCapitalAnt += valorAnoAnt; break;
        case "DESP_ORCAM_CAPITAL_INVESTIMENTOS": valorInvestimentosCapitalAnt += valorAnoAnt; break;
        case "DESP_ORCAM_CAPITAL_INVERSOES_FINANCEIRAS": valorInversoesCapitalAnt += valorAnoAnt; break;
        case "DESP_ORCAM_CAPITAL_AMORTIZACAO_DIVIDA": valorAmortizacaoCapitalAnt += valorAnoAnt; break;
        case "TRANSF_FINANC_RECEBIDAS_EXEC": valorTransfRecebidaAnt += valorAnoAnt; break;
        case "TRANSF_FINANC_CONCEDIDAS_EXEC": valorTransfConcedidaAnt += valorAnoAnt; break;
        case "INSCRICAO_RESTOS_PAGAR_NAO_PROCESSADOS": restosNãoProcessadosAnt += valorAnoAnt; break;
        case "PAGAMENTO_RESTOS_PAGAR_NAO_PROCESSADOS": pagosNaoProcessadosAnt += valorAnoAnt; break;
        case "INSCRICAO_RESTOS_PAGAR_PROCESSADOS": restosProcessadosAnt += valorAnoAnt; break;
        case "PAGAMENTO_RESTOS_PAGAR_PROCESSADOS": pagosProcessadosAnt += valorAnoAnt; break;
        case "INGRESSOS_DEPOSITOS_RESTITUIVEIS_VALORES_VINC": valorDepositosAnt += valorAnoAnt; break;
        case "DISPENDIOS_DEPOSITOS_RESTITUIVEIS_VALORES_VINC": valorDepositosDespesaAnt += valorAnoAnt; break;
        case "SALDO_ANTERIOR_CAIXA": saldoAnteriorCaixaAnt += valorAnoAnt; break;
        case "SALDO_ATUAL_CAIXA": saldoAtualCaixaAnt += valorAnoAnt; break;
		case "SALDO_ANTERIOR_CAIXA_RPPS": saldoAnteriorCaixaRPPS += valorAnoAnt; break;
		case "SALDO_ATUAL_CAIXA_RPPS": saldoAtualCaixaRPPS += valorAnoAnt; break;		
        case "INGRESSOS_DEPOSITOS_RESTITUIVEIS_VALORES_VINC_PAGTOS_ANTEC": saldoAnteriorDepositosRestituiveisAnt += valorAnoAnt; break;
        case "OUTROS_RECEBIMENTOS_EXTRA": 
          valorIngressosOutrosRecebimentosExtraAnt += valorAnoAnt; 
          break;
        case "OUTROS_PAGAMENTOS_EXTRA": 
          valorDispendiosOutrosRecebimentosExtraAnt += valorAnoAnt; 
          break;
        case "TRANSF_FINANC_RECEBIDAS_INDEPENDENTES": valorTransfRecebidaIndependenteAnt += valorAnoAnt; break;
        case "TRANSF_FINANC_CONCEDIDAS_INDEPENDENTES": valorTransfConcedidaIndependenteAnt += valorAnoAnt; break;
        case "TRANSF_FINANC_RECEBIDAS_RPPS": valorTransfRecebidaRPPSAnt += valorAnoAnt; break;
        case "TRANSF_FINANC_CONCEDIDAS_RPPS": valorTransfConcedidaRPPSAnt += valorAnoAnt; break;
        case "TRANSF_FINANC_RECEBIDAS_RGPS": valorTransfRecebidaRGPSAnt += valorAnoAnt; break;
        case "TRANSF_FINANC_CONCEDIDAS_RGPS": valorTransfConcedidaRGPSAnt += valorAnoAnt; break;
        case "INGRESSOS_RESGATES_INVEST_APLICACOES": valorIngressosResgatesInvestAplicacoesAnt += valorAnoAnt; break;
        case "DISPENDIOS_RESGATES_INVEST_APLICACOES": valorDispendiosResgatesInvestAplicacoesAnt += valorAnoAnt; break;
      }
  
      // MAPA PARA OS RECURSOS
      se(anoAnt.tipoRecurso != "" && anoAnt.quadro == "I"){ 
        chaveRecurso = [ numeroRecurso: mascaraAnoAnt,
                         quadroRecurso: "I" ];    
  
        se(mapaRecursos[chaveRecurso]){
          mapaRecursos[chaveRecurso] << [
            valorReceitaRecursoAnt: mapaRecursos[chaveRecurso].valorReceitaRecursoAnt + valorAnoAnt
          ];    
        }senao{
          mapaRecursos[chaveRecurso] = [
            tipoRecurso: tipoRecurso,
            numeroRecurso: mascaraAnoAnt,
            descricaoRecurso: linhaAnoAnt,
            marcadoresRecurso: "",
            valorReceitaRecurso: 0.0,
            valorReceitaRecursoAnt: valorAnoAnt
          ];    
        }
      }
      
      se(anoAnt.tipoRecurso != "" && anoAnt.quadro == "D"){
        chaveRecurso = [ numeroRecurso: mascaraAnoAnt,
                         quadroRecurso: "D" ];    
  
        se(mapaRecursos[chaveRecurso]){
          mapaRecursos[chaveRecurso] << [
            valorDespesasRecursoAnt: mapaRecursos[chaveRecurso].valorDespesasRecursoAnt + valorAnoAnt
          ];    
        }senao{
          mapaRecursos[chaveRecurso] = [
            tipoRecurso: tipoRecurso,
            numeroRecurso: mascaraAnoAnt,
            descricaoRecurso: linhaAnoAnt,
            marcadoresRecurso: "",
            valorDespesasRecurso: 0.0,
            valorDespesasRecursoAnt: valorAnoAnt,
          ];    
        }
      }
    }

    valorReceitaCorrenteAnt = valorReceitaImpostosTaxasContribMelhoriaAnt + valorReceitaContribuicoesAnt + valorReceitaAgropecuariaAnt + valorReceitaPatrimonialAnt + valorReceitaServicosAnt + valorIndustrialAnt + valorReceitaTransferenciasCorrentesAnt + valorOutrasReceitasAnt;
    valorReceitaCapitalAnt =  valorOperacoesDeCreditosAnt + valorAlienacaoDeBensAnt + valorAmortizacaoDeemprestimosAnt + valorTransferenciasDeCapitalAnt + valorOutrasReceitasDeCapitalAnt;

    valorDespesasCorrentesAnt = valorPessoalEncargosAnt + valorJurosEncargosAnt + valorOutrasDespesasCorrentesAnt + valorInvestimentosAnt + valorInversoesAnt + valorAmortizacaoAnt;
    valorDespesasCapitalAnt = valorPessoalEncargosCapitalAnt + valorJurosEncargosCapitalAnt + valorOutrasDespesasCorrentesCapitalAnt + valorInvestimentosCapitalAnt + valorInversoesCapitalAnt + valorAmortizacaoCapitalAnt;

    
    // BUSCAR TRANSFERÊNCIAS DETALHADAS DO ANO ANTERIOR (mesmo usando CSV)
    se(p_listaClassif == "S"){
      
      for(entidadeAnt in listaEntidades){
        
        /* [CON-143231] Mesmo tratamento do exercicio atual: identificar os aportes RPPS
           do exercicio anterior para nao duplicar na coluna "Exercicio Anterior". */
        mascarasAnt = ['3513','4513'];
        equivalenciasAnt = ['Transferências financeiras recebidas','Transferências financeiras concedidas'];
        listaEquivalenciasAnt = verificaEquivalencias(p_exercicioAnt, entidadeAnt, mascarasAnt, equivalenciasAnt);
        
        for(mesAnt in p_periodo_inicial..p_periodo_final){
          
          DisponibilidadeAnt = Dados.contabilidade.v1.balanceteMensalDisponibilidade;
          
          camposDispAnt = "valorArrecadacaoExtraorcamentaria,valorDespesaExtra,mes,entidade.id,";
          camposDispAnt += "receitaExtraExercicio.receitaExtra(tipo,descricao)";
          criterioDispAnt = "entidade.id = $entidadeAnt and mes = $mesAnt and exercicio.ano = $p_exercicioAnt and receitaExtraExercicio.id > 0 and receitaExtra.tipo in ('TRANSFERENCIA_FINANCEIRA','TRANSFERENCIA_DUODECIMO')"
          
          dadosDispAnt = DisponibilidadeAnt.busca(campos: camposDispAnt, criterio: criterioDispAnt);
          if(dadosDispAnt && dadosDispAnt.size() > 0){
            for(dispAnt in dadosDispAnt){
            
            chaveTransf = [chave: dispAnt.receitaExtraExercicio.receitaExtra.descricao];
            
            equivRecebidaRPPSAnt = listaEquivalenciasAnt.find{it.entidade == dispAnt.entidade.id && it.mascara.take(4) == "4513" && it.descricao == dispAnt.receitaExtraExercicio.receitaExtra.descricao}
            equivConcedidaRPPSAnt = listaEquivalenciasAnt.find{it.entidade == dispAnt.entidade.id && it.mascara.take(4) == "3513" && it.descricao == dispAnt.receitaExtraExercicio.receitaExtra.descricao}
            
            // Transferências Recebidas
            se(equivRecebidaRPPSAnt == null){
              se(mapaTransRecebida[chaveTransf]){
                mapaTransRecebida[chaveTransf] << [
                  valorTransfRecebidaListaAnt: (mapaTransRecebida[chaveTransf].valorTransfRecebidaListaAnt ?: 0.0) + Numeros.arredonda(dispAnt.valorArrecadacaoExtraorcamentaria,2)
                ];
              }senao{
                mapaTransRecebida[chaveTransf] = [
                  nomeTransRecebidaLista: dispAnt.receitaExtraExercicio.receitaExtra.descricao,
                  valorTransfRecebidaLista: 0.0,
                  valorTransfRecebidaListaAnt: Numeros.arredonda(dispAnt.valorArrecadacaoExtraorcamentaria,2)
                ];
              }
            }
            
            // Transferências Concedidas
            se(equivConcedidaRPPSAnt == null){
              se(mapaTransConcedida[chaveTransf]){
                mapaTransConcedida[chaveTransf] << [
                  valorTransfConcedidaListaAnt: (mapaTransConcedida[chaveTransf].valorTransfConcedidaListaAnt ?: 0.0) + Numeros.arredonda(dispAnt.valorDespesaExtra,2)
                ];
              }senao{
                mapaTransConcedida[chaveTransf] = [
                  nomeTransConcedidaLista: dispAnt.receitaExtraExercicio.receitaExtra.descricao,
                  valorTransfConcedidaLista: 0.0,
                  valorTransfConcedidaListaAnt: Numeros.arredonda(dispAnt.valorDespesaExtra,2)
                ];
              }
            }
            
          }
        }
      }
      }
      
    }
    }

  }senao{
    
    //Componente Exercício Anterior
    try {
      dadosExercAnt = saldosExercicioAnterior.exercicioAnterior(param);
    } catch (Exception e) {
      // Se houver erro ao buscar dados do exercício anterior, inicializa com valores vazios
      dadosExercAnt = [
        mapaRecursos: [:],
        mapaTransRecebida: [:],
        mapaTransConcedida: [:],
        valorReceitaCorrente: 0.0,
        valorReceitaCapital: 0.0,
        valorDespesasCorrentes: 0.0,
        valorDespesasCapital: 0.0,
        valorTransfRecebida: 0.0,
        valorTransfRecebidaIndependente: 0.0,
        valorTransfRecebidaRPPS: 0.0,
        valorTransfRecebidaRGPS: 0.0,
        valorTransfConcedida: 0.0,
        valorTransfConcedidaIndependente: 0.0,
        valorTransfConcedidaRPPS: 0.0,
        valorTransfConcedidaRGPS: 0.0,
        listaReceitaExtra: [],
        listaDespesaExtra: [],
        listaRetencoesReceita: [],
        listaRetencoesDespesa: [],
        valorDepositos: 0.0,
        valorDepositosDespesa: 0.0,
        valorIngressosResgatesInvestAplicacoes: 0.0,
        valorDispendiosResgatesInvestAplicacoes: 0.0
      ];
    }
    mapaRecursos += dadosExercAnt.mapaRecursos;
    
    // IMPORTANTE: Mesclar os mapas de transferências do componente com os mapas atuais
    se(dadosExercAnt.mapaTransRecebida){
      
      dadosExercAnt.mapaTransRecebida.each{ chave, valorAnt ->
        // Mapeamento de descrições antigas (2024) para novas (2025)
        def descricaoOriginal = valorAnt.nomeTransRecebidaLista;
        def descricaoAtual = valorAnt.nomeTransRecebidaLista;
        
        
        if(descricaoAtual == "Transferências Recebidas para a Execução Orçamentária"){
          descricaoAtual = "Transferências Financeiras Recebidas para a Execução Orçamentária";
        }else if(descricaoAtual == "Transferências Recebidas Independentes de Execução"){
          descricaoAtual = "Transferências Financeiras Recebidas Independentes de Execução";
        }else if(descricaoAtual == "Transferências Recebidas para Aportes de recursos para o RPPS"){
          descricaoAtual = "Transferências Financeiras Recebidas para Aportes de recursos para o RPPS";
        }else if(descricaoAtual == "Transferências Recebidas para Aportes de recursos para o RGPS"){
          descricaoAtual = "Transferências Financeiras Recebidas para Aportes de recursos para o RGPS";
        }else{
        }
        
        /* [CON-143231] Os aportes RPPS/RGPS do exercicio anterior ja vem em
           valorTransfRecebidaRPPSAnt / valorTransfRecebidaRGPSAnt (dadosExercAnt).
           Mescla-los tambem na lista duplicava o totalizador (II) do ano anterior. */
        if(descricaoAtual in ["Transferências Financeiras Recebidas para Aportes de recursos para o RPPS",
                              "Transferências Financeiras Recebidas para Aportes de recursos para o RGPS"]){
          return;
        }
        
        def chaveAtual = [chave: descricaoAtual];
        
        
        se(mapaTransRecebida[chaveAtual]){
          // Já existe no mapa atual - adicionar campo Ant
          mapaTransRecebida[chaveAtual] << [
            valorTransfRecebidaListaAnt: valorAnt.valorTransfRecebidaLista ?: 0.0
          ];
        }senao{
          // Não existe no mapa atual - criar com valor atual = 0
          mapaTransRecebida[chaveAtual] = [
            nomeTransRecebidaLista: descricaoAtual,
            valorTransfRecebidaLista: 0.0,
            valorTransfRecebidaListaAnt: valorAnt.valorTransfRecebidaLista ?: 0.0
          ];
        }
      }
    }
    
    se(dadosExercAnt.mapaTransConcedida){
      
      dadosExercAnt.mapaTransConcedida.each{ chave, valorAnt ->
        // Mapeamento de descrições antigas (2024) para novas (2025)
        def descricaoAtual = valorAnt.nomeTransConcedidaLista;
        if(descricaoAtual == "Transferências Concedidas para a Execução Orçamentária"){
          descricaoAtual = "Transferências Financeiras Concedidas para a Execução Orçamentária";
        }else if(descricaoAtual == "Transferências Concedidas Independentes de Execução"){
          descricaoAtual = "Transferências Financeiras Concedidas Independentes de Execução";
        }else if(descricaoAtual == "Transferências Concedidas para Aportes de recursos para o RPPS"){
          descricaoAtual = "Transferências Financeiras Concedidas para Aportes de recursos para o RPPS";
        }else if(descricaoAtual == "Transferências Concedidas para Aportes de recursos para o RGPS"){
          descricaoAtual = "Transferências Financeiras Concedidas para Aportes de recursos para o RGPS";
        }
        
        /* [CON-143231] Idem para o lado concedido: valorTransfConcedidaRPPSAnt /
           valorTransfConcedidaRGPSAnt ja possuem linha propria no anexo. */
        if(descricaoAtual in ["Transferências Financeiras Concedidas para Aportes de recursos para o RPPS",
                              "Transferências Financeiras Concedidas para Aportes de recursos para o RGPS"]){
          return;
        }
        
        def chaveAtual = [chave: descricaoAtual];
        
        se(mapaTransConcedida[chaveAtual]){
          // Já existe no mapa atual - adicionar campo Ant
          mapaTransConcedida[chaveAtual] << [
            valorTransfConcedidaListaAnt: valorAnt.valorTransfConcedidaLista ?: 0.0
          ];
        }senao{
          // Não existe no mapa atual - criar com valor atual = 0
          mapaTransConcedida[chaveAtual] = [
            nomeTransConcedidaLista: descricaoAtual,
            valorTransfConcedidaLista: 0.0,
            valorTransfConcedidaListaAnt: valorAnt.valorTransfConcedidaLista ?: 0.0
          ];
        }
      }
    }

    valorReceitaCorrenteAnt = dadosExercAnt.valorReceitaCorrente
    valorReceitaCapitalAnt = dadosExercAnt.valorReceitaCapital  
    valorDespesasCorrentesAnt = dadosExercAnt.valorDespesasCorrentes
    valorDespesasCapitalAnt = dadosExercAnt.valorDespesasCapital 
    valorTransfRecebidaAnt = dadosExercAnt.valorTransfRecebida
    valorTransfRecebidaIndependenteAnt = dadosExercAnt.valorTransfRecebidaIndependente
    valorTransfRecebidaRPPSAnt = dadosExercAnt.valorTransfRecebidaRPPS
    valorTransfRecebidaRGPSAnt = dadosExercAnt.valorTransfRecebidaRGPS
    valorTransfConcedidaAnt = dadosExercAnt.valorTransfConcedida
    valorTransfConcedidaIndependenteAnt = dadosExercAnt.valorTransfConcedidaIndependente
    valorTransfConcedidaRPPSAnt = dadosExercAnt.valorTransfConcedidaRPPS
    valorTransfConcedidaRGPSAnt = dadosExercAnt.valorTransfConcedidaRGPS
    restosNãoProcessadosAnt = dadosExercAnt.restosNãoProcessados ?: 0.0
    restosProcessadosAnt = dadosExercAnt.restosProcessados ?: 0.0
    pagosNaoProcessadosAnt = dadosExercAnt.pagosNaoProcessados ?: 0.0
    pagosProcessadosAnt = dadosExercAnt.pagosProcessados ?: 0.0
    valorDepositosAnt = dadosExercAnt.valorDepositos ?: 0.0
    valorDepositosDespesaAnt = dadosExercAnt.valorDepositosDespesa ?: 0.0
    valorIngressosOutrosRecebimentosExtraAnt = dadosExercAnt.valorIngressosOutrosRecebimentosExtra ?: 0.0
    valorDispendiosOutrosRecebimentosExtraAnt = dadosExercAnt.valorDispendiosOutrosRecebimentosExtra ?: 0.0
    saldoAnteriorCaixaAnt = dadosExercAnt.saldoAnteriorCaixa ?: 0.0
    saldoAtualCaixaAnt = dadosExercAnt.saldoAtualCaixa ?: 0.0
    saldoAnteriorCaixaRPPSAnt = dadosExercAnt.saldoAnteriorCaixaRPPS ?: 0.0
    saldoAtualCaixaRPPSAnt = dadosExercAnt.saldoAtualCaixaRPPS ?: 0.0
    saldoAnteriorDepositosRestituiveisAnt = dadosExercAnt.saldoAnteriorDepositosRestituiveis ?: 0.0
    saldoAtualDepositosRestituiveisAnt = dadosExercAnt.saldoAtualDepositosRestituiveis ?: 0.0

    valorReceitaImpostosTaxasContribMelhoriaAnt = dadosExercAnt.valorReceitaImpostosTaxasContribMelhoria
    valorReceitaContribuicoesAnt = dadosExercAnt.valorReceitaContribuicoes
    valorReceitaPatrimonialAnt = dadosExercAnt.valorReceitaPatrimonial
    valorReceitaAgropecuariaAnt = dadosExercAnt.valorReceitaAgropecuaria
    valorIndustrialAnt = dadosExercAnt.valorIndustrial
    valorReceitaServicosAnt = dadosExercAnt.valorReceitaServicos
    valorReceitaTransferenciasCorrentesAnt = dadosExercAnt.valorReceitaTransferenciasCorrentes
    valorOutrasReceitasAnt = dadosExercAnt.valorOutrasReceitas
    valorOperacoesDeCreditosAnt = dadosExercAnt.valorOperacoesDeCreditos
    valorAlienacaoDeBensAnt = dadosExercAnt.valorAlienacaoDeBens
    valorAmortizacaoDeemprestimosAnt = dadosExercAnt.valorAmortizacaoDeemprestimos
    valorTransferenciasDeCapitalAnt = dadosExercAnt.valorTransferenciasDeCapital
    valorOutrasReceitasDeCapitalAnt = dadosExercAnt.valorOutrasReceitasDeCapital

    valorPessoalEncargosAnt = dadosExercAnt.valorPessoalEncargos              
    valorJurosEncargosAnt = dadosExercAnt.valorJurosEncargos
    valorOutrasDespesasCorrentesAnt = dadosExercAnt.valorOutrasDespesasCorrentes
    valorInvestimentosAnt = dadosExercAnt.valorInvestimentos
    valorInversoesAnt = dadosExercAnt.valorInversoes
    valorAmortizacaoAnt = dadosExercAnt.valorAmortizacao
    valorPessoalEncargosCapitalAnt = dadosExercAnt.valorPessoalEncargosCapital
    valorJurosEncargosCapitalAnt = dadosExercAnt.valorJurosEncargosCapital
    valorOutrasDespesasCorrentesCapitalAnt = dadosExercAnt.valorOutrasDespesasCorrentesCapital
    valorInvestimentosCapitalAnt = dadosExercAnt.valorInvestimentosCapital
    valorInversoesCapitalAnt = dadosExercAnt.valorInversoesCapital
    valorAmortizacaoCapitalAnt = dadosExercAnt.valorAmortizacaoCapital

    valorIngressosResgatesInvestAplicacoesAnt = dadosExercAnt.valorIngressosResgatesInvestAplicacoes
    valorDispendiosResgatesInvestAplicacoesAnt = dadosExercAnt.valorDispendiosResgatesInvestAplicacoes
    
    // Buscar listas detalhadas e valores calculados do módulo
    listaReceitaExtraAnt = dadosExercAnt.listaReceitaExtra ?: [];
    listaDespesaExtraAnt = dadosExercAnt.listaDespesaExtra ?: [];
    listaRetencoesReceitaAnt = dadosExercAnt.listaRetencoesReceita ?: [];
    listaRetencoesDespesaAnt = dadosExercAnt.listaRetencoesDespesa ?: [];
    
    // O módulo corrigido agora calcula corretamente valorDepositos e valorDepositosDespesa
    valorDepositosAnt = dadosExercAnt.valorDepositos ?: 0.0;
    valorDepositosDespesaAnt = dadosExercAnt.valorDepositosDespesa ?: 0.0;
    
    // IMPORTANTE: Mesclar listas de receitas/despesas/retenções do ano anterior no mapaExtraOrcamentarias
    // Para que os campos *Ant fiquem disponíveis nas listas finais
    
    
    // Mesclar Receitas Extra do ano anterior
    listaReceitaExtraAnt.each{ itemAnt ->
      def chaveAnt = [chave: itemAnt.nomeReceitaExtra, isReceitaExtra: true];
      if(mapaExtraOrcamentarias[chaveAnt]){
        // Já existe - adicionar campo Ant
        mapaExtraOrcamentarias[chaveAnt] << [valorReceitaExtraAnt: itemAnt.valorReceitaExtra ?: 0.0];
      }else{
        // Não existe - criar com valor atual = 0
        mapaExtraOrcamentarias[chaveAnt] = [
          nomeReceitaExtra: itemAnt.nomeReceitaExtra,
          valorReceitaExtraEntrada: 0.0,
          valorReceitaExtraSaida: 0.0,
          valorReceitaExtraAnt: itemAnt.valorReceitaExtra ?: 0.0,
          valorDespesaExtraAnt: 0.0,
          nomeRetencoes: "",
          valorRetencoesEntrada: 0.0,
          valorRetencoesSaida: 0.0,
          valorRetencoesAnt: 0.0
        ];
      }
    }
    
    // Mesclar Despesas Extra do ano anterior
    listaDespesaExtraAnt.each{ itemAnt ->
      def chaveAnt = [chave: itemAnt.nomeDespesaExtra, isReceitaExtra: true]; // Usar mesma estrutura
      if(mapaExtraOrcamentarias[chaveAnt]){
        mapaExtraOrcamentarias[chaveAnt] << [valorDespesaExtraAnt: itemAnt.valorDespesaExtra ?: 0.0];
      }else{
        mapaExtraOrcamentarias[chaveAnt] = [
          nomeReceitaExtra: itemAnt.nomeDespesaExtra,
          valorReceitaExtraEntrada: 0.0,
          valorReceitaExtraSaida: 0.0,
          valorReceitaExtraAnt: 0.0,
          valorDespesaExtraAnt: itemAnt.valorDespesaExtra ?: 0.0,
          nomeRetencoes: "",
          valorRetencoesEntrada: 0.0,
          valorRetencoesSaida: 0.0,
          valorRetencoesAnt: 0.0
        ];
      }
    }
    
    // Mesclar Retenções Receita do ano anterior
    listaRetencoesReceitaAnt.each{ itemAnt ->
      def chaveAnt = [chave: itemAnt.nomeRetencoes, isReceitaExtra: false];
      if(mapaExtraOrcamentarias[chaveAnt]){
        mapaExtraOrcamentarias[chaveAnt] << [valorRetencoesAnt: itemAnt.valorRetencoes ?: 0.0];
      }else{
        mapaExtraOrcamentarias[chaveAnt] = [
          nomeReceitaExtra: "",
          valorReceitaExtraEntrada: 0.0,
          valorReceitaExtraSaida: 0.0,
          valorReceitaExtraAnt: 0.0,
          valorDespesaExtraAnt: 0.0,
          nomeRetencoes: itemAnt.nomeRetencoes,
          valorRetencoesEntrada: 0.0,
          valorRetencoesSaida: 0.0,
          valorRetencoesAnt: itemAnt.valorRetencoes ?: 0.0
        ];
      }
    }
    
    // Mesclar Retenções Despesa do ano anterior
    listaRetencoesDespesaAnt.each{ itemAnt ->
      def chaveAnt = [chave: itemAnt.nomeRetencoes, isReceitaExtra: false];
      if(mapaExtraOrcamentarias[chaveAnt]){
        // Se já tem valorRetencoesAnt de receita, não sobrescrever
        if(!mapaExtraOrcamentarias[chaveAnt].valorRetencoesAnt){
          mapaExtraOrcamentarias[chaveAnt] << [valorRetencoesAnt: itemAnt.valorRetencoes ?: 0.0];
        }else{
        }
      }else{
        mapaExtraOrcamentarias[chaveAnt] = [
          nomeReceitaExtra: "",
          valorReceitaExtraEntrada: 0.0,
          valorReceitaExtraSaida: 0.0,
          valorReceitaExtraAnt: 0.0,
          valorDespesaExtraAnt: 0.0,
          nomeRetencoes: itemAnt.nomeRetencoes,
          valorRetencoesEntrada: 0.0,
          valorRetencoesSaida: 0.0,
          valorRetencoesAnt: itemAnt.valorRetencoes ?: 0.0
        ];
      }
    }
    
    

  }
  
  // FALLBACK: Se valores ainda zerados, tentar módulo novamente
  se(valorIngressosOutrosRecebimentosExtraAnt == 0.0 || valorDispendiosOutrosRecebimentosExtraAnt == 0.0){
    
    try {
      dadosExercAntFallback = saldosExercicioAnterior.exercicioAnterior(param);
    } catch (Exception e) {
      // Se houver erro, inicializa com valores vazios
      dadosExercAntFallback = [
        valorIngressosOutrosRecebimentosExtra: 0.0,
        valorDispendiosOutrosRecebimentosExtra: 0.0
      ];
    }
    
    se(valorIngressosOutrosRecebimentosExtraAnt == 0.0){
      valorIngressosOutrosRecebimentosExtraAnt = dadosExercAntFallback.valorIngressosOutrosRecebimentosExtra ?: 0.0;
    }
    
    se(valorDispendiosOutrosRecebimentosExtraAnt == 0.0){
      valorDispendiosOutrosRecebimentosExtraAnt = dadosExercAntFallback.valorDispendiosOutrosRecebimentosExtra ?: 0.0;
    }
    
  }
  
  // FALLBACK FINAL: Se listas vazias mas módulo tem valores, usar os totais consolidados
  se((listaReceitaExtraAnt.size() == 0 && listaRetencoesReceitaAnt.size() == 0) && 
     (valorIngressosOutrosRecebimentosExtraAnt > 0.0 || valorDepositosAnt > 0.0)){
    
    // ========================================
    // CORREÇÃO: Linhas comentadas para evitar duplicação de valores
    // quando se trata de ajustes bancários.
    // Os ajustes bancários devem aparecer APENAS em "Outros Recebimentos Extraorçamentários"
    // e NÃO em "Depósitos Restituíveis e Valores Vinculados"
    // ========================================
    
    // Se valorDepositosAnt ainda estiver zerado, usar os valores do módulo
    // COMENTADO PARA CORRIGIR DUPLICAÇÃO:
    // se(valorDepositosAnt == 0.0 && valorIngressosOutrosRecebimentosExtraAnt > 0.0){
    //   valorDepositosAnt = valorIngressosOutrosRecebimentosExtraAnt;
    // }
    
    se(valorDepositosDespesaAnt == 0.0 && valorDispendiosOutrosRecebimentosExtraAnt > 0.0){
      valorDepositosDespesaAnt = valorDispendiosOutrosRecebimentosExtraAnt;  
    }
  }senao{
  }
}

// RECEITAS ORÇAMENTÁRIAS
bReceitas = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita;
campoFonte = "valorRealizado,receita.natureza(numero),recurso(numero,descricao,tipo,marcadores)";
criterioFonte = "exercicio.ano = $p_exercicio";

for(e in listaEntidades){
  for(newMes in p_periodo_inicial..p_periodo_final){
    
    newCriterio = criterioFonte.concat(" and entidade.id = $e and mes = $newMes")
    dadosBReceitas = bReceitas.busca(campos:campoFonte, criterio:newCriterio);
    if(dadosBReceitas.size() > 0){
      percorrer(dadosBReceitas){ bReceitas -> 
  
      se(bReceitas.valorRealizado == 0) { continuar(); }
      
      natureza1D = bReceitas.receita.natureza.numero.subTexto(0,1);
      natureza2D = bReceitas.receita.natureza.numero.subTexto(0,2);
      natureza6D = bReceitas.receita.natureza.numero.subTexto(0,6);
      
      se(natureza6D == "799901") {
        se (p_aportesRPPS){
          totalGeralReceitas += Numeros.arredonda(bReceitas.valorRealizado,2);
          continuar();
        }senao{
          valorTransfRecebidaRPPS += Numeros.arredonda(bReceitas.valorRealizado,2);
          continuar();    	
        }
      }
        
      // Correntes
      se(natureza1D in ["1","7"]){
        valorReceitaCorrente += Numeros.arredonda(bReceitas.valorRealizado,2);
      }    
  
      // Capital
      se(natureza1D in ["2","8"]){
        valorReceitaCapital += Numeros.arredonda(bReceitas.valorRealizado,2);
      }
  
      se(p_tipoModelo == "N"){
        switch(natureza2D){
          case ["11","71"]: valorReceitaImpostosTaxasContribMelhoria += Numeros.arredonda(bReceitas.valorRealizado,2); break;
          case ["12","72"]: valorReceitaContribuicoes += Numeros.arredonda(bReceitas.valorRealizado,2); break;
          case ["13","73"]: valorReceitaPatrimonial += Numeros.arredonda(bReceitas.valorRealizado,2); break;
          case ["14","74"]: valorReceitaAgropecuaria += Numeros.arredonda(bReceitas.valorRealizado,2); break;
          case ["15","75"]: valorIndustrial += Numeros.arredonda(bReceitas.valorRealizado,2); break;
          case ["16","76"]: valorReceitaServicos += Numeros.arredonda(bReceitas.valorRealizado,2); break;
          case ["17","77"]: valorReceitaTransferenciasCorrentes += Numeros.arredonda(bReceitas.valorRealizado,2); break;
          case ["19","79"]: valorOutrasReceitas += Numeros.arredonda(bReceitas.valorRealizado,2); break;
          case ["21","81"]: valorOperacoesDeCreditos += Numeros.arredonda(bReceitas.valorRealizado,2); break;
          case ["22","82"]: valorAlienacaoDeBens += Numeros.arredonda(bReceitas.valorRealizado,2); break;
          case ["23","83"]: valorAmortizacaoDeemprestimos += Numeros.arredonda(bReceitas.valorRealizado,2); break;
          case ["24","84"]: valorTransferenciasDeCapital += Numeros.arredonda(bReceitas.valorRealizado,2); break;
          case ["29","89"]: valorOutrasReceitasDeCapital += Numeros.arredonda(bReceitas.valorRealizado,2); break;
        } 
      }
      
      se(natureza1D in ["1","2","7","8"] && p_tipoModelo == "R"){
        chaveRecurso = [
          numeroRecurso: bReceitas.recurso.numero,
          quadroRecurso: "I"
        ]
        
        se(mapaRecursos[chaveRecurso]){
          mapaRecursos[chaveRecurso] << [
            valorReceitaRecurso: mapaRecursos[chaveRecurso].valorReceitaRecurso + Numeros.arredonda(bReceitas.valorRealizado,2) 
          ]
        }senao{
          mapaRecursos[chaveRecurso] = [
            tipoRecurso: bReceitas.recurso.tipo,
            numeroRecurso: bReceitas.recurso.numero,
            descricaoRecurso: bReceitas.recurso.descricao,
            marcadoresRecurso: bReceitas.recurso.marcadores,
            valorReceitaRecursoAnt: 0.0,      
            valorReceitaRecurso: Numeros.arredonda(bReceitas.valorRealizado,2),
          ]
        }  
      }
    }
    }
  }
}

// DESPESAS ORÇAMENTÁRIAS
fonteMovimentacao = Dados.contabilidade.v1.balanceteMensalEmpenhos;
camposBalDesp = "empenho.natureza.numero, valorEmpenhado, valorLiquidado, valorPago, recursoValidoExercicio(numero,id,descricao,tipo,marcadores)";

for(ent in listaEntidades){
  
  criterioBalDesp = "resto = false and entidade.id = $ent and exercicio.ano = $p_exercicio"

  for(newMes in p_periodo_inicial..p_periodo_final){
    
    newCriterio = criterioBalDesp.concat(" and mes = $newMes")
    
    dadosBalDespesa = fonteMovimentacao.busca(campos: camposBalDesp, criterio: newCriterio);
    if(dadosBalDespesa.size() > 0){
      percorrer(dadosBalDespesa) { balanceteDespesa ->
      
      numNatureza = balanceteDespesa.empenho.natureza.numero;
      
      //Restos
      valorDespesasEmpenhadas += balanceteDespesa.valorEmpenhado;
      valorDespesasLiquidadas += balanceteDespesa.valorLiquidado;
      valorDespesasPagas += balanceteDespesa.valorPago;
      
      valor = 0;   
      switch(p_liquidada){
        case "E": valor = balanceteDespesa.valorEmpenhado; break;
        case "L": valor = balanceteDespesa.valorLiquidado; break;
        case "P": valor = balanceteDespesa.valorPago; break;
      }

      se(valor == 0) { continuar(); }
      
      se(numNatureza.subTexto(4,2) == "97"){
        se (p_aportesRPPS){          
          totalGeralDespesaOrcamentaria  += valor;
          continuar();          	
        }senao{
          valorTransfConcedidaRPPS += valor;
          continuar();    	
        }
      }
      
      se(p_tipoModelo == "R"){   
        
        chaveRecurso = [ numeroRecurso: balanceteDespesa.recursoValidoExercicio.numero, 
                         quadroRecurso: "D" ];    
        
        se(mapaRecursos[chaveRecurso]){
          mapaRecursos[chaveRecurso] << [
            valorDespesasRecurso: mapaRecursos[chaveRecurso].valorDespesasRecurso + valor 
          ]
        }senao{
          mapaRecursos[chaveRecurso] = [
            tipoRecurso: balanceteDespesa.recursoValidoExercicio.tipo,
            numeroRecurso: balanceteDespesa.recursoValidoExercicio.numero,
            descricaoRecurso: balanceteDespesa.recursoValidoExercicio.descricao,
            marcadoresRecurso: balanceteDespesa.recursoValidoExercicio.marcadores,
            valorDespesasRecurso: valor, 
            valorDespesasRecursoAnt: 0.0,           
          ]
        }
        
      }senao{ 
        
        se(numNatureza.subTexto(0,1) in ["3"]){ valorDespesasCorrentes += valor};
        se(numNatureza.subTexto(0,1) in ["4"]){ valorDespesasCapital += valor};

        switch(numNatureza.subTexto(0,2)){        
          case "31": valorPessoalEncargos += valor; break;
          case "32": valorJurosEncargos += valor; break;
          case "33": valorOutrasDespesasCorrentes += valor; break;
          case "34": valorInvestimentos += valor; break;
          case "35": valorInversoes += valor; break;
          case "36": valorAmortizacao += valor; break; 
          case "41": valorPessoalEncargosCapital += valor; break;
          case "42": valorJurosEncargosCapital += valor; break;
          case "43": valorOutrasDespesasCorrentesCapital += valor; break;
          case "44": valorInvestimentosCapital += valor; break;
          case "45": valorInversoesCapital += valor; break;
          case "46": valorAmortizacaoCapital += valor; break;
        }
        
      }   
    }
    }
  }
}

if(p_tipoModelo == "R"){

  newMap = mapaRecursos.findAll{(it.key.quadroRecurso == "I" && (it.value.valorReceitaRecurso != 0 || it.value.valorReceitaRecursoAnt != 0)) || 
                                (it.key.quadroRecurso == "D" && (it.value.valorDespesasRecurso != 0 || it.value.valorDespesasRecursoAnt != 0))}
  newMap.each{ a, b ->

    isIngressos = a.quadroRecurso == "I" ? true : false;

    recurso = a.numeroRecurso;
    fonteRecurso = "";

    if(usaConfigSTN) {
      //!@CON-122678 - para o estado do amazonas ou qualque outro estado que no ano anterior utiliza marcador, entra aqui dai.
      isExercAnterior = b.valorReceitaRecursoAnt != 0 || b.valorDespesasRecursoAnt != 0;
      if(isExercAnterior){
        fonteRecurso = mapConfigSTNAnt.size() != 0 ? mapConfigSTNAnt[recurso]?.fonteDestinacao?.subTexto(1,3)?:"" : mapConfigSTN[recurso]?.fonteDestinacao?.subTexto(1,3)?:"";
      }else{
        fonteRecurso = mapConfigSTN[recurso]?.fonteDestinacao?.subTexto(1,3)?:"";
      }
    }else{ 
      fonteRecurso = getFonteMarcador(b.marcadoresRecurso);     
      if(b.tipoRecurso == "O"){
        fonteRecurso = "500";
      }
    }

    listaIngressos = [ tipoRecurso: b.tipoRecurso,
                       numeroRecurso: a.numeroRecurso,
                       descricaoRecurso: b.descricaoRecurso,
                       valorReceitaRecurso: b.valorReceitaRecurso,
                       valorReceitaRecursoAnt: b.valorReceitaRecursoAnt ]   

    listaDispendios = [ tipoRecurso: b.tipoRecurso,
                        numeroRecurso: a.numeroRecurso,
                        descricaoRecurso: b.descricaoRecurso,
                        valorDespesasRecurso: b.valorDespesasRecurso,
                        valorDespesasRecursoAnt: b.valorDespesasRecursoAnt ] 

    switch(fonteRecurso){
      case ["500","501","502","503"]: //Recursos Não Vinculados
        if(isIngressos){
          valorTotalOrdinaria += b.valorReceitaRecurso;
          valorTotalOrdinariaAnt += b.valorReceitaRecursoAnt;
          listaIngressosRecursosOrdinarios << listaIngressos;
        }else{
          valorTotalDespesaOrdinaria += b.valorDespesasRecurso;
          valorTotalDespesaOrdinariaAnt += b.valorDespesasRecursoAnt;
          listaDispendiosRecursosOrdinarios << listaDispendios;
        }
        break;
      case ["540","541","542","543","544","546","550","551","552","553","569","570","571","572","573","574","575","576","599"]: //Recursos Vinculados à Educação
        if(isIngressos){
          valorIngressosEducacao += b.valorReceitaRecurso;
          valorIngressosEducacaoAnt += b.valorReceitaRecursoAnt;
          listaIngressosRecursosEducacao << listaIngressos;
        }else{
          valorDispendiosEducacao += b.valorDespesasRecurso;
          valorDispendiosEducacaoAnt += b.valorDespesasRecursoAnt;
          listaDispendiosRecursosEducacao << listaDispendios;
        }
        break;
      case ["600","601","602","603","604","605","621","622","631","632","633","634","635","636","659"]: //Recursos Vinculados à Saúde
        if(isIngressos){
          valorIngressosSaude += b.valorReceitaRecurso;
          valorIngressosSaudeAnt += b.valorReceitaRecursoAnt;
          listaIngressosRecursosSaude << listaIngressos;
        }else{
          valorDispendiosSaude += b.valorDespesasRecurso;
          valorDispendiosSaudeAnt += b.valorDespesasRecursoAnt;
          listaDispendiosRecursosSaude << listaDispendios;
        }   
        break;
      case ["660","661","662","665","669"]: //Recursos Vinculados à Assistência Social
        if(isIngressos){
          valorIngressosAssistSocial += b.valorReceitaRecurso;
          valorIngressosAssistSocialAnt += b.valorReceitaRecursoAnt;
          listaIngressosRecursosAssistSocial << listaIngressos;
        }else{
          valorDispendiosAssistSocial += b.valorDespesasRecurso;
          valorDispendiosAssistSocialAnt += b.valorDespesasRecursoAnt;
          listaDispendiosRecursosAssistSocial << listaDispendios;
        } 
        break;  
      case ["803"]: //Recursos Vinculados à Previdência Social (Exceto ao RPPS)
        if(isIngressos){
          valorIngressosPrevExcetoRPPS += b.valorReceitaRecurso;
          valorIngressosPrevExcetoRPPSAnt += b.valorReceitaRecursoAnt;
          listaIngressosRecursosPrevExcetoRPPS << listaIngressos;
        }else{
          valorDispendiosPrevExcetoRPPS += b.valorDespesasRecurso;
          valorDispendiosPrevExcetoRPPSAnt += b.valorDespesasRecursoAnt;
          listaDispendiosRecursosPrevExcetoRPPS << listaDispendios;
        } 
        break; 
      case ["700","701","702","703","704","705","706","707","708","709","710","711","712","713","714","715","716","717","718","719","720","721","747","748","749"]: //Demais Vinculações Decorrentes de Transferências
        if(isIngressos){
          valorIngressosDemaisVincTransf += b.valorReceitaRecurso;
          valorIngressosDemaisVincTransfAnt += b.valorReceitaRecursoAnt;
          listaIngressosRecursosDemaisVincTransf << listaIngressos;
        }else{
          valorDispendiosDemaisVincTransf += b.valorDespesasRecurso;
          valorDispendiosDemaisVincTransfAnt += b.valorDespesasRecursoAnt;
          listaDispendiosRecursosDemaisVincTransf << listaDispendios;
        }
        break;
      case ["754","755","756","759","750","751","752","753","757","758","760","761","799"]: //Demais Vinculações Legais
        if(isIngressos){
          valorIngressosDemaisVinculacoes += b.valorReceitaRecurso;
          valorIngressosDemaisVinculacoesAnt += b.valorReceitaRecursoAnt;
          listaIngressosRecursosDemaisVincLegais << listaIngressos;
        }else{
          valorDispendiosDemaisVinculacoes += b.valorDespesasRecurso;
          valorDispendiosDemaisVinculacoesAnt += b.valorDespesasRecursoAnt;
          listaDispendiosRecursosDemaisVincLegais << listaDispendios;
        }   
        break;
      case ["880","898","899"]: //Outras Vinculações
        if(isIngressos){
          valorIngressosOutrasVinculacoes += b.valorReceitaRecurso;
          valorIngressosOutrasVinculacoesAnt += b.valorReceitaRecursoAnt;
          listaIngressosRecursosOutrasVinculacoes << listaIngressos;
        }else{
          valorDispendiosOutrasVinculacoes += b.valorDespesasRecurso;
          valorDispendiosOutrasVinculacoesAnt += b.valorDespesasRecursoAnt;
          listaDispendiosRecursosOutrasVinculacoes << listaDispendios;
        }
        break;
      case ["800"]: //Recursos Vinculados ao RPPS - Fundo em Capitalização (Plano Previdenciário)
        if(isIngressos){
          valorIngressosFundoCapitalizacao += b.valorReceitaRecurso;
          valorIngressosFundoCapitalizacaoAnt += b.valorReceitaRecursoAnt;
          listaIngressosRecursosFundoCapitalizacao << listaIngressos;
        }else{
          valorDispendiosFundoCapitalizacao += b.valorDespesasRecurso;
          valorDispendiosFundoCapitalizacaoAnt += b.valorDespesasRecursoAnt;
          listaDispendiosRecursosFundoCapitalizacao << listaDispendios;
        } 
        break;
      case ["801"]: //Recursos Vinculados ao RPPS - Fundo em Repartição (Plano Financeiro)
        if(isIngressos){
          valorIngressosFundoReparticao += b.valorReceitaRecurso;
          valorIngressosFundoReparticaoAnt += b.valorReceitaRecursoAnt;
          listaIngressosRecursosFundoReparticao << listaIngressos;
        }else{
          valorDispendiosFundoReparticao += b.valorDespesasRecurso;
          valorDispendiosFundoReparticaoAnt += b.valorDespesasRecursoAnt;
          listaDispendiosRecursosFundoReparticao << listaDispendios;
        } 
        break;
      case ["802"]: //Recursos Vinculados ao RPPS - Taxa de Administração
        if(isIngressos){
          valorIngressosTaxaAdm += b.valorReceitaRecurso;
          valorIngressosTaxaAdmAnt += b.valorReceitaRecursoAnt;
          listaIngressosRecursosTaxaAdm << listaIngressos;
        }else{
          valorDispendiosTaxaAdm += b.valorDespesasRecurso;
          valorDispendiosTaxaAdmAnt += b.valorDespesasRecursoAnt;
          listaDispendiosRecursosTaxaAdm << listaDispendios;
        } 
        break;
    }

    //Total Receitas Orçamentárias 
    totalGeralReceitas += b.valorReceitaRecurso?:0.0;
    totalGeralReceitasAnt += b.valorReceitaRecursoAnt?:0.0;  

    //Total Despesas Orçamentárias
    totalGeralDespesaOrcamentaria += b.valorDespesasRecurso?:0.0;
    totalGeralDespesaOrcamentariaAnt += b.valorDespesasRecursoAnt?:0.0;
  }

  //Recursos Vinculados (EXCETO AO RPPS)
  valorTotalVinculada = valorIngressosEducacao + valorIngressosSaude + valorIngressosAssistSocial + valorIngressosPrevExcetoRPPS + valorIngressosDemaisVincTransf + valorIngressosDemaisVinculacoes + valorIngressosOutrasVinculacoes;
  valorTotalVinculadaAnt = valorIngressosEducacaoAnt + valorIngressosSaudeAnt + valorIngressosAssistSocialAnt + valorIngressosPrevExcetoRPPSAnt + valorIngressosDemaisVincTransfAnt + valorIngressosDemaisVinculacoesAnt + valorIngressosOutrasVinculacoesAnt;

  valorTotalDespesaVinculada = valorDispendiosEducacao + valorDispendiosSaude + valorDispendiosAssistSocial + valorDispendiosPrevExcetoRPPS + valorDispendiosDemaisVincTransf + valorDispendiosDemaisVinculacoes + valorDispendiosOutrasVinculacoes;
  valorTotalDespesaVinculadaAnt = valorDispendiosEducacaoAnt + valorDispendiosSaudeAnt + valorDispendiosAssistSocialAnt + valorDispendiosPrevExcetoRPPSAnt + valorDispendiosDemaisVincTransfAnt + valorDispendiosDemaisVinculacoesAnt + valorDispendiosOutrasVinculacoesAnt;

  //Recursos Vinculados ao RPPS
  valorTotalIngressosVinculadaRPPS = valorIngressosFundoCapitalizacao + valorIngressosFundoReparticao + valorIngressosTaxaAdm;
  valorTotalIngressosVinculadaRPPSAnt = valorIngressosFundoCapitalizacaoAnt + valorIngressosFundoReparticaoAnt + valorIngressosTaxaAdmAnt;

  //Recursos Vinculados ao RPPS
  valorTotalDispendiosVinculadaRPPS = valorDispendiosFundoCapitalizacao + valorDispendiosFundoReparticao + valorDispendiosTaxaAdm;
  valorTotalDispendiosVinculadaRPPSAnt = valorDispendiosFundoCapitalizacaoAnt + valorDispendiosFundoReparticaoAnt + valorDispendiosTaxaAdmAnt;

}else{

  listaReceitasCorrentes << [ 
    valorReceitaImpostosTaxasContribMelhoria: valorReceitaImpostosTaxasContribMelhoria,
    valorReceitaImpostosTaxasContribMelhoriaAnt: valorReceitaImpostosTaxasContribMelhoriaAnt,
    valorReceitaContribuicoes: valorReceitaContribuicoes,
    valorReceitaContribuicoesAnt: valorReceitaContribuicoesAnt,
    valorReceitaPatrimonial: valorReceitaPatrimonial,
    valorReceitaPatrimonialAnt: valorReceitaPatrimonialAnt,
    valorReceitaAgropecuaria: valorReceitaAgropecuaria,
    valorReceitaAgropecuariaAnt: valorReceitaAgropecuariaAnt,
    valorIndustrial: valorIndustrial,
    valorIndustrialAnt: valorIndustrialAnt,
    valorReceitaServicos: valorReceitaServicos,
    valorReceitaServicosAnt: valorReceitaServicosAnt,
    valorReceitaTransferenciasCorrentes:valorReceitaTransferenciasCorrentes,
    valorReceitaTransferenciasCorrentesAnt: valorReceitaTransferenciasCorrentesAnt,
    valorOutrasReceitas: valorOutrasReceitas,
    valorOutrasReceitasAnt: valorOutrasReceitasAnt
  ];
  
  listaReceitasCapital << [
    valorOperacoesDeCreditos: valorOperacoesDeCreditos,
    valorOperacoesDeCreditosAnt: valorOperacoesDeCreditosAnt,
    valorAlienacaoDeBens: valorAlienacaoDeBens,
    valorAlienacaoDeBensAnt: valorAlienacaoDeBens,
    valorAmortizacaoDeemprestimos:valorAmortizacaoDeemprestimos,
    valorAmortizacaoDeemprestimosAnt: valorAmortizacaoDeemprestimosAnt,
    valorTransferenciasDeCapital: valorTransferenciasDeCapital,
    valorTransferenciasDeCapitalAnt: valorTransferenciasDeCapitalAnt,
    valorOutrasReceitasDeCapital: valorOutrasReceitasDeCapital,
    valorOutrasReceitasDeCapitalAnt: valorOutrasReceitasDeCapitalAnt
  ];  

  listaDespesasCorrente << [
    valorPessoalEncargos: valorPessoalEncargos,
    valorPessoalEncargosAnt: valorPessoalEncargosAnt,
    valorJurosEncargos: valorJurosEncargos,
    valorJurosEncargosAnt: valorJurosEncargosAnt,
    valorOutrasDespesasCorrentes: valorOutrasDespesasCorrentes,
    valorOutrasDespesasCorrentesAnt: valorOutrasDespesasCorrentesAnt,
    valorInvestimentos: valorInvestimentos,
    valorInvestimentosAnt: valorInvestimentosAnt,
    valorInversoes: valorInversoes,
    valorInversoesAnt: valorInversoesAnt,
    valorAmortizacao: valorAmortizacao,
    valorAmortizacaoAnt: valorAmortizacaoAnt
  ];  
  
  listaDespesasCapital << [
    valorPessoalEncargosCapital: valorPessoalEncargosCapital,
    valorPessoalEncargosCapitalAnt: valorPessoalEncargosCapitalAnt,
    valorJurosEncargosCapital: valorJurosEncargosCapital,
    valorJurosEncargosCapitalAnt: valorJurosEncargosCapitalAnt,
    valorOutrasDespesasCorrentesCapital: valorOutrasDespesasCorrentesCapital,
    valorOutrasDespesasCorrentesCapitalAnt: valorOutrasDespesasCorrentesCapitalAnt,
    valorInvestimentosCapital: valorInvestimentosCapital,
    valorInvestimentosCapitalAnt: valorInvestimentosCapitalAnt,
    valorInversoesCapital: valorInversoesCapital,
    valorInversoesCapitalAnt: valorInversoesCapitalAnt,
    valorAmortizacaoCapital: valorAmortizacaoCapital,
    valorAmortizacaoCapitalAnt: valorAmortizacaoCapitalAnt 
  ];

  //Total Receitas Orçamentárias 
  totalGeralReceitas = valorReceitaCorrente + valorReceitaCapital;
  totalGeralReceitasAnt = valorReceitaCorrenteAnt + valorReceitaCapitalAnt;

  //Total Despesas Orçamentárias
  totalGeralDespesaOrcamentaria = valorDespesasCorrentes + valorDespesasCapital;
  totalGeralDespesaOrcamentariaAnt = valorDespesasCorrentesAnt + valorDespesasCapitalAnt;
}

//Recebimentos Extraorçamentários (IV)
restosNãoProcessados = valorDespesasEmpenhadas - valorDespesasLiquidadas;
restosProcessados = valorDespesasLiquidadas - valorDespesasPagas;

for(e in listaEntidades) {
  
  //Pagamentos Extraorçamentários (X)
  fonteEmpenhosRestos = Dados.contabilidade.v1.balanceteRestosMensal;
  camposEmpenhoRestos = "exercicio.ano,entidade.id,valorPagoRestosPagarNaoProcessados,valorPagoAnuladoRestosPagarNaoProcessados,valorPagoRestosPagarProcessados,valorPagoAnuladoRestosPagarProcessados";
  criterioEmpenhoRestos = "exercicio.ano = $p_exercicio and entidade.id = $e";
  
  for(mes in p_periodo_inicial..p_periodo_final){
    newCriterioEmpenhoRestos = criterioEmpenhoRestos.concat(" and mes = $mes")
    dadosEmpenhosRestos = fonteEmpenhosRestos.busca(campos: camposEmpenhoRestos,
                                                    criterio: newCriterioEmpenhoRestos);
    
    if(dadosEmpenhosRestos.size() > 0){
      percorrer(dadosEmpenhosRestos){ restoPagar ->
      pagosNaoProcessados += (Numeros.arredonda(restoPagar.valorPagoRestosPagarNaoProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarNaoProcessados,2));
      pagosProcessados += (Numeros.arredonda(restoPagar.valorPagoRestosPagarProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarProcessados,2));
      }
    }
  }
  
  //Depósitos Restituíveis e Valores Vinculados - Extraorçamentário
  fonteSaldosDispRecursos = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;
  camposSaldosDispRecursos = "saldoEntrada,saldoSaida,enquadramento,receitaExtraExercicio(id,receitaExtra(id,descricao,tipo)),retencaoExercicio(id,retencao(id,descricao,tipo,pagamentoAntecipado))";
  filtroSaldosDispRecursos = "enquadramento = 'COMPROMETIDO' and (receitaExtraExercicio.id > 0 or retencaoExercicio.id > 0)"
  
  parametroData = [ dataInicial: dataInicial,
                    dataFinal: dataFinal ]
  
  filtroSaldosDispRecursosEntidade = filtroSaldosDispRecursos.concat(" and entidade.id = $e");
  
  dadosSaldosDispRecursos = fonteSaldosDispRecursos.busca(campos: camposSaldosDispRecursos,
                                                          criterio: filtroSaldosDispRecursosEntidade,
                                                          parametros: parametroData,
                                                          ordenacao: "receitaExtraExercicio.id, retencaoExercicio.id asc");
  
  if(dadosSaldosDispRecursos && dadosSaldosDispRecursos.size() > 0){
    for(itemSDR in dadosSaldosDispRecursos) {
    
    isPagamentoAntecipado = ((itemSDR.retencaoExercicio.retencao.pagamentoAntecipado == true || itemSDR.receitaExtraExercicio.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO") ? true : false);
    isTransferencia = (itemSDR.receitaExtraExercicio.receitaExtra.tipo in ["TRANSFERENCIA_FINANCEIRA","TRANSFERENCIA_DUODECIMO"] ? true : false);
    
	if(!isPagamentoAntecipado && !isTransferencia) {
      
      isReceitaExtra = itemSDR.receitaExtraExercicio.receitaExtra.id > 0 ? true : false;
      
      chave = [ chave: isReceitaExtra ? itemSDR.receitaExtraExercicio.receitaExtra.descricao : itemSDR.retencaoExercicio.retencao.descricao,
                isReceitaExtra: isReceitaExtra ]
      
      if(mapaExtraOrcamentarias[chave]) {
        mapaExtraOrcamentarias[chave] << [ valorReceitaExtraEntrada: mapaExtraOrcamentarias[chave].valorReceitaExtraEntrada + (isReceitaExtra ? Numeros.arredonda(itemSDR.saldoEntrada, 2) : 0),
                                           valorReceitaExtraSaida: mapaExtraOrcamentarias[chave].valorReceitaExtraSaida + (isReceitaExtra ? Numeros.arredonda(itemSDR.saldoSaida, 2) : 0),
                                           valorRetencoesEntrada: mapaExtraOrcamentarias[chave].valorRetencoesEntrada + (!isReceitaExtra ? Numeros.arredonda(itemSDR.saldoEntrada, 2) : 0),
                                           valorRetencoesSaida: mapaExtraOrcamentarias[chave].valorRetencoesSaida + (!isReceitaExtra ? Numeros.arredonda(itemSDR.saldoSaida, 2) : 0) ]
      }else{
        mapaExtraOrcamentarias[chave] = [ nomeReceitaExtra: (isReceitaExtra ? itemSDR.receitaExtraExercicio.receitaExtra.descricao : ""),
                                          valorReceitaExtraEntrada: (isReceitaExtra ? Numeros.arredonda(itemSDR.saldoEntrada, 2) : 0),
                                          valorReceitaExtraSaida: (isReceitaExtra ? Numeros.arredonda(itemSDR.saldoSaida, 2) : 0),
                                          valorReceitaExtraAnt: 0.0,
                                          valorDespesaExtraAnt: 0.0,
                                          nomeRetencoes: (!isReceitaExtra ? itemSDR.retencaoExercicio.retencao.descricao : ""),
                                          valorRetencoesEntrada: (!isReceitaExtra ? Numeros.arredonda(itemSDR.saldoEntrada, 2) : 0),
                                          valorRetencoesSaida: (!isReceitaExtra ? Numeros.arredonda(itemSDR.saldoSaida, 2) : 0),
                                          valorRetencoesAnt: 0.0 ]
      }
    }
  }

  //Anulações de retenção de liquidações de restos 
  filtroLiquidacoes = "anulacao.entidade.id = $e and anulacao.exercicio.ano = $p_exercicio and restoPagar = true and anulacao.data >= $dataInicial and anulacao.data <= $dataFinal"
  dadosLiquidacoes = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes.busca(criterio: filtroLiquidacoes,campos: "anulacao.liquidacao.exercicio.ano, retencaoVinculo(retencaoExercicio(retencao(descricao,pagamentoAntecipado)), valor), anulacao.liquidacao.empenho(numeroCadastro.numero,exercicio.ano)")

  for(ret in dadosLiquidacoes) {
    if(ret.anulacao.liquidacao.exercicio.ano != p_exercicio){
      if(!ret.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado){
        chave = [chave: ret.retencaoVinculo.retencaoExercicio.retencao.descricao,
                isReceitaExtra: false]
        if(mapaExtraOrcamentarias[chave]){
          mapaExtraOrcamentarias[chave] << [ valorRetencoesSaida: mapaExtraOrcamentarias[chave].valorRetencoesSaida -= ret.retencaoVinculo.valor ]
        }
      }else{
        valorDispendiosOutrosRecebimentosExtra -= ret.retencaoVinculo.valor;
      }
    }
  }
  }

  mascaras = ['3513','4513'];
  equivalencias = ['Transferências financeiras recebidas','Transferências financeiras concedidas'];
  listaEquivalencias = verificaEquivalencias(p_exercicio,e,mascaras,equivalencias);

  for(mes in p_periodo_inicial..p_periodo_final){
    
    Disponibilidade = Dados.contabilidade.v1.balanceteMensalDisponibilidade;

    camposDisponibilidade = "valorArrecadacaoExtraorcamentaria,valorDespesaExtra,mes,entidade.id,";
    camposDisponibilidade += "receitaExtraExercicio.receitaExtra(tipo,descricao),retencaoExercicio.retencao(pagamentoAntecipado,descricao)";
    criterioFonteDisp = "entidade.id = $e and mes = $mes and exercicio.ano = $p_exercicio and receitaExtraExercicio.id > 0 and receitaExtra.tipo in ('TRANSFERENCIA_FINANCEIRA','TRANSFERENCIA_DUODECIMO')"
  
    dadosDisponibilidade = Disponibilidade.busca(campos: camposDisponibilidade, criterio: criterioFonteDisp);
    if(dadosDisponibilidade && dadosDisponibilidade.size() > 0){
      for(fonteDisp in dadosDisponibilidade){
      
      /* [CON-143231] A identificacao do aporte RPPS foi retirada de dentro do "se (!p_aportesRPPS)"
         porque o flag tambem e usado para nao repetir o registro na lista de classificacoes.
         Quando p_aportesRPPS = "S" o valor do aporte vem do balancete (mascara 4513/3513),
         mas o mesmo lancamento continua existindo aqui como receita extra. */
      equivRecebidaRPPS = listaEquivalencias.find{it.entidade == fonteDisp.entidade.id && it.mascara.take(4) == "4513" && it.descricao == fonteDisp.receitaExtraExercicio.receitaExtra.descricao}
      equivConcedidaRPPS = listaEquivalencias.find{it.entidade == fonteDisp.entidade.id && it.mascara.take(4) == "3513" && it.descricao == fonteDisp.receitaExtraExercicio.receitaExtra.descricao}

      se (!p_aportesRPPS){  
        valorTransfRecebidaRPPS += equivRecebidaRPPS != null ? fonteDisp.valorArrecadacaoExtraorcamentaria : 0.0;
        valorTransfConcedidaRPPS += equivConcedidaRPPS != null ? fonteDisp.valorDespesaExtra : 0.0;
      }
        
      if(p_listaClassif == "S"){
        //LISTA TRANSFERÊNCIAS FINANCEIRAS          
        chave = [chave: fonteDisp.receitaExtraExercicio.receitaExtra.descricao]  
        
        /* [CON-143231] Aportes RPPS ja sao totalizados em valorTransfRecebidaRPPS /
           valorTransfConcedidaRPPS, que tem linha propria no anexo. Incluir na lista
           duplicava o valor no totalizador (II) e (VIII). */
        if(equivRecebidaRPPS == null){
          if(mapaTransRecebida[chave]){
            mapaTransRecebida[chave] << [
              valorTransfRecebidaLista: mapaTransRecebida[chave].valorTransfRecebidaLista + Numeros.arredonda(fonteDisp.valorArrecadacaoExtraorcamentaria,2),
            ];
          }else{
            mapaTransRecebida[chave] = [
              nomeTransRecebidaLista: fonteDisp.receitaExtraExercicio.receitaExtra.descricao,
              valorTransfRecebidaLista: Numeros.arredonda(fonteDisp.valorArrecadacaoExtraorcamentaria,2),
              valorTransfRecebidaListaAnt: 0.0
            ]
          }  
        }
          
        if(equivConcedidaRPPS == null){
          if(mapaTransConcedida[chave]){
            mapaTransConcedida[chave] << [
              valorTransfConcedidaLista: mapaTransConcedida[chave].valorTransfConcedidaLista + Numeros.arredonda(fonteDisp.valorDespesaExtra,2),
            ];
          }else{
            mapaTransConcedida[chave] = [
              nomeTransConcedidaLista: fonteDisp.receitaExtraExercicio.receitaExtra.descricao,
              valorTransfConcedidaLista: Numeros.arredonda(fonteDisp.valorDespesaExtra,2),
              valorTransfConcedidaListaAnt: 0.0
            ]
          }
        }
      }
    }
    }

    camposDisponibilidade = "dinheiro,valorArrecadacaoExtraorcamentaria,contaBancariaEntidade.conta(id),mes,valorAjusteBancario";
    criterioFonteDisp = "entidade.id = $e and mes = $mes and exercicio.ano = $p_exercicio"

    dadosDisponibilidade2 = Disponibilidade.busca(campos: camposDisponibilidade, criterio: criterioFonteDisp);
    if(dadosDisponibilidade2 && dadosDisponibilidade2.size() > 0){
      for(fonteDisp in dadosDisponibilidade2){

      if(fonteDisp.contaBancariaEntidade.conta.id == 0 && fonteDisp.dinheiro == false && fonteDisp.valorArrecadacaoExtraorcamentaria != 0){
        complementoAjustesFinanceiros += fonteDisp.valorArrecadacaoExtraorcamentaria;
      }
  
      valorOutrosRecebimentosExtra += fonteDisp.valorAjusteBancario;
    }
    }
  }
}

mapaExtraOrcamentarias.sort{ x, y -> x.value.nomeReceitaExtra <=> y.value.nomeReceitaExtra ?:
                                     x.value.nomeRetencoes <=> y.value.nomeRetencoes }
                      .each{ a, b ->
  
  se(b.valorReceitaExtraEntrada != 0 || (b.valorReceitaExtraAnt != null && b.valorReceitaExtraAnt != 0)){
    if(b.valorReceitaExtraEntrada != 0){
      valorDepositos += b.valorReceitaExtraEntrada;
    }
    if(p_listaClassif == "S"){
      listaReceitaExtra << [
        nomeReceitaExtra: b.nomeReceitaExtra,
        valorReceitaExtra: b.valorReceitaExtraEntrada,
        valorReceitaExtraAnt: b.valorReceitaExtraAnt ?: 0.0
      ]
    }
  }
  se(b.valorRetencoesEntrada != 0 || (b.valorRetencoesAnt != null && b.valorRetencoesAnt != 0)){
    if(b.valorRetencoesEntrada != 0){
      valorDepositos += b.valorRetencoesEntrada;
    }
    if(p_listaClassif == "S"){
      listaRetencoesReceita << [
        nomeRetencoes: b.nomeRetencoes,
        valorRetencoes: b.valorRetencoesEntrada,
        valorRetencoesAnt: b.valorRetencoesAnt ?: 0.0
      ]
    }
  }
  se(b.valorReceitaExtraSaida != 0 || (b.valorDespesaExtraAnt != null && b.valorDespesaExtraAnt != 0)) {
    if(b.valorReceitaExtraSaida != 0){
      valorDepositosDespesa += b.valorReceitaExtraSaida;
    }
    if(p_listaClassif == "S"){
      listaDespesaExtra << [
        idDespesa: a.chave,
        nomeDespesaExtra: b.nomeReceitaExtra,
        valorDespesaExtra: b.valorReceitaExtraSaida,
        valorDespesaExtraAnt: b.valorDespesaExtraAnt ?: 0.0
      ]
    }
  }
  se(b.valorRetencoesSaida != 0 || (b.valorRetencoesAnt != null && b.valorRetencoesAnt != 0)) {
    if(b.valorRetencoesSaida != 0){
      valorDepositosDespesa += b.valorRetencoesSaida;
    }
    if(p_listaClassif == "S"){
      listaRetencoesDespesa << [
        idRetencao: a.chave,
        nomeRetencoes: b.nomeRetencoes,
        valorRetencoes: b.valorRetencoesSaida,
        valorRetencoesAnt: b.valorRetencoesAnt ?: 0.0
      ]
    }
  }
}

// Merge: injetar valorReceitaExtraAnt em cada item de listaReceitaExtra (após listas montadas)
se(emitirAnoAnt == "S"){
  // Receitas Extra
  mapaReceitaExtraAnt = [:];
  listaReceitaExtraAnt.each{ item -> mapaReceitaExtraAnt[item.nomeReceitaExtra] = item.valorReceitaExtra ?: 0.0 };

  // Se lista atual vazia, criar itens a partir do ano anterior com valorReceitaExtra = 0
  se(listaReceitaExtra.size() == 0 && listaReceitaExtraAnt.size() > 0){
    listaReceitaExtraAnt.each{ item ->
      // Ignorar itens genéricos/vazios criados pelo FALLBACK do módulo
      se(item.nomeReceitaExtra && item.nomeReceitaExtra.trim() != "" 
         && item.nomeReceitaExtra != "Outras receitas extraorçamentárias" 
         && item.nomeReceitaExtra != "Ingresso Extraorçamentário"
         && item.nomeReceitaExtra != "Outros Recebimentos Extraorçamentários"){
        listaReceitaExtra << [
          nomeReceitaExtra: item.nomeReceitaExtra,
          valorReceitaExtra: 0.0,
          valorReceitaExtraAnt: item.valorReceitaExtra ?: 0.0
        ]
      }senao{
      }
    };
  }senao{
    listaReceitaExtra = listaReceitaExtra.collect{ item -> 
      item + [valorReceitaExtraAnt: mapaReceitaExtraAnt[item.nomeReceitaExtra] ?: 0.0]
    };
  }

  // Retenções Receita
  mapaRetencoesReceitaAnt = [:];
  listaRetencoesReceitaAnt.each{ item -> mapaRetencoesReceitaAnt[item.nomeRetencoes] = item.valorRetencoes ?: 0.0 };

  // Se lista atual vazia, criar itens a partir do ano anterior com valorRetencoes = 0
  se(listaRetencoesReceita.size() == 0 && listaRetencoesReceitaAnt.size() > 0){
    listaRetencoesReceitaAnt.each{ item ->
      listaRetencoesReceita << [
        nomeRetencoes: item.nomeRetencoes,
        valorRetencoes: 0.0,
        valorRetencoesAnt: item.valorRetencoes ?: 0.0
      ]
    };
  }senao{
    listaRetencoesReceita = listaRetencoesReceita.collect{ item -> 
      item + [valorRetencoesAnt: mapaRetencoesReceitaAnt[item.nomeRetencoes] ?: 0.0]
    };
  }

  // Despesas Extra
  mapaDespesaExtraAnt = [:];
  listaDespesaExtraAnt.each{ item -> mapaDespesaExtraAnt[item.nomeDespesaExtra] = item.valorDespesaExtra ?: 0.0 };

  se(listaDespesaExtra.size() == 0 && listaDespesaExtraAnt.size() > 0){
    listaDespesaExtraAnt.each{ item ->
      // Ignorar itens genéricos/vazios criados pelo FALLBACK do módulo
      se(item.nomeDespesaExtra && item.nomeDespesaExtra.trim() != ""
         && item.nomeDespesaExtra != "Outras despesas extraorçamentárias"
         && item.nomeDespesaExtra != "Dispêndio Extraorçamentário"
         && item.nomeDespesaExtra != "Outros Pagamentos Extraorçamentários"
         && item.nomeDespesaExtra != "Outros pagamentos extraorçamentários"){
        listaDespesaExtra << [
          nomeDespesaExtra: item.nomeDespesaExtra,
          valorDespesaExtra: 0.0,
          valorDespesaExtraAnt: item.valorDespesaExtra ?: 0.0
        ]
      }senao{
      }
    };
  }senao{
    listaDespesaExtra = listaDespesaExtra.collect{ item -> 
      item + [valorDespesaExtraAnt: mapaDespesaExtraAnt[item.nomeDespesaExtra] ?: 0.0]
    };
  }

  // Retenções Despesa
  mapaRetencoesDespesaAnt = [:];
  listaRetencoesDespesaAnt.each{ item -> mapaRetencoesDespesaAnt[item.nomeRetencoes] = item.valorRetencoes ?: 0.0 };

  se(listaRetencoesDespesa.size() == 0 && listaRetencoesDespesaAnt.size() > 0){
    listaRetencoesDespesaAnt.each{ item ->
      listaRetencoesDespesa << [
        nomeRetencoes: item.nomeRetencoes,
        valorRetencoes: 0.0,
        valorRetencoesAnt: item.valorRetencoes ?: 0.0
      ]
    };
  }senao{
    listaRetencoesDespesa = listaRetencoesDespesa.collect{ item -> 
      item + [valorRetencoesAnt: mapaRetencoesDespesaAnt[item.nomeRetencoes] ?: 0.0]
    };
  }
}

for(entidade in listaEntidades) {

  p_configPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id = $entidade and exercicio.ano = $p_exercicio", 
                                                                           campos: "configuracao.id", 
                                                                           primeiro: true).configuracao?.id?:0;
  p_balancete =  [ exercicio: p_exercicio,
                   entidadeId: entidade,
                   configuracaoPlanoContasId: p_configPlanoContas,
                   dataInicial: dataInicial,
                   dataFinal: dataFinal ]

  criterioBalanceteDinamico = "exercicio.ano = $p_exercicio and conta.tipo = 'A' and identificacao.tipo != 'E' and (conta.mascara like '111*' or conta.mascara like '351*' or conta.mascara like '451*')"

  dadosBalanceteDinamico = Dados.contabilidade.v1.balanceteDinamico.busca(criterio: criterioBalanceteDinamico,
                                                                          campos: "saldoAnterior, saldoAtual, conta(mascara), totalCredito, totalDebito",
                                                                          parametros: p_balancete)
  
  for (itemBalDin in dadosBalanceteDinamico) {

    mascara1D = itemBalDin.conta.mascara.take(1);
    mascara3D = itemBalDin.conta.mascara.take(3);
    mascara4D = itemBalDin.conta.mascara.take(4);
    mascara7D = itemBalDin.conta.mascara.take(7);

    saldoAtual = mascara1D in ["4"] && itemBalDin.saldoAtual < 0 ? itemBalDin.saldoAtual * -1 : itemBalDin.saldoAtual;

    // SALDO ANTERIOR / SALDO ATUAL
    if(mascara3D in ["111"]){
      if(itemBalDin.conta.mascara.take(7) == "1111106"){
        saldoAnteriorCaixaRPPS += itemBalDin.saldoAnterior;
        saldoAtualCaixaRPPS += itemBalDin.saldoAtual;
      }else if(itemBalDin.conta.mascara.take(4) == "1113"){
        saldoAnteriorDepositosRestituiveis += itemBalDin.saldoAnterior;
        saldoAtualDepositosRestituiveis += itemBalDin.saldoAtual;
      }else{
        saldoAnteriorCaixa += itemBalDin.saldoAnterior;
        saldoAtualCaixa += itemBalDin.saldoAtual;
      }
    }

    // TRANSFERÊNCIAS
    if(mascara4D == "3511"){
      valorTransfConcedida += (itemBalDin.totalDebito - itemBalDin.totalCredito);
    }

    if(mascara7D == "3512201"){
      valorTransfConcedidaIndependente += (itemBalDin.totalDebito - itemBalDin.totalCredito);
    }

    if(mascara4D == "3514"){
      valorTransfConcedidaRGPS += (itemBalDin.totalDebito - itemBalDin.totalCredito);
    }

    if(mascara4D == "4511"){
      valorTransfRecebida += (itemBalDin.totalCredito - itemBalDin.totalDebito);
    }

    if(mascara7D == "4512201"){
      valorTransfRecebidaIndependente += (itemBalDin.totalCredito - itemBalDin.totalDebito);
    }

    if(mascara4D == "4514"){
      valorTransfRecebidaRGPS += (itemBalDin.totalCredito - itemBalDin.totalDebito);
    }
    
    se (p_aportesRPPS){
      if(mascara4D == "4513"){
        valorTransfRecebidaRPPS += (itemBalDin.totalCredito - itemBalDin.totalDebito);
      }
      
      if(mascara4D == "3513"){
        valorTransfConcedidaRPPS += (itemBalDin.totalDebito - itemBalDin.totalCredito);
      }
    }    
  }

  criterioBalanceteDinamicoCC = "exercicio.ano = $p_exercicio and conta.tipo = 'A' and identificacao.tipo != 'E' and (conta.mascara like '113%' or conta.mascara like '114%' or conta.mascara like '1213%')"
  criterioBalanceteDinamicoCC += " and lote = 'PCASP' and componentes.valor = 'F'"
  if(pAjusteExtraCadastral){
    criterioBalanceteDinamicoCC += " and documento.tipo not in ('AJUSTE_EXTRA_ORCAMENTARIO')";
  }
  dadosBalanceteDinamicoCC = Dados.contabilidade.v1.balanceteDinamicoContaCorrente.busca(criterio: criterioBalanceteDinamicoCC,
                                                                                        campos: "contasCorrentes(contaCorrente(lote, descricao, componentes(valor))), totalCredito, totalDebito, conta(mascara)",
                                                                                        parametros: p_balancete)
    
  for (itemBalDin in dadosBalanceteDinamicoCC) {

    mascara3D = itemBalDin.conta.mascara.take(3);
    mascara4D = itemBalDin.conta.mascara.take(4);

    // OUTRAS MOVIMENTAÇÕES FINANCEIRAS
    if(mascara3D == "114" || mascara4D == "1213"){
      valorIngressosResgatesInvestAplicacoes += itemBalDin.totalCredito;
      valorDispendiosResgatesInvestAplicacoes += itemBalDin.totalDebito;
    }

    // EXTRAORÇAMENTÁRIO
    if(mascara3D in ["113"]){
      valorIngressosOutrosRecebimentosExtra += itemBalDin.totalCredito;
      valorDispendiosOutrosRecebimentosExtra += itemBalDin.totalDebito;
      println "(v1) - ${itemBalDin.totalCredito} -- valor: ${valorIngressosOutrosRecebimentosExtra}"
    }

  }

    //Outros Recebimentos Extraorçamentários
  //Baixas de DE do tipo OBRIGACAO
  filtroExtratoRecursos = "entidade.id = $entidade and exercicio.ano = $p_exercicio and tipoRegistroDetalhamento in ('DESPESA_EXTRA_BAIXA','ANULACAO_DESPESA_EXTRA_BAIXA','AJUSTE_EXTRA_CLASSIFICACAO')"

  for(mes in p_periodo_inicial..p_periodo_final){

    dataInicio = Datas.data(p_exercicio,mes,1).formatar('yyyy-MM-dd')
    dataFim = utilitarios.ultimoDiaMes(mes,p_exercicio).formatar('yyyy-MM-dd')

    filtroExtratoRecursosData = filtroExtratoRecursos.concat(" and data >= $dataInicio and data <= $dataFim")
    
    dadosExtratoRecursos = Dados.contabilidade.v1.extratoRecursos.busca(criterio: filtroExtratoRecursosData, campos: "idRegistro, valor,tipoRegistroDetalhamento,tipoTransacaoFinanceira,enquadramento")
    	
	for(ext in dadosExtratoRecursos) {       
      if (ext.tipoTransacaoFinanceira == 'OBRIGACAO') {
      	valorIngressosOutrosRecebimentosExtra += ext.tipoRegistroDetalhamento.key == 'DESPESA_EXTRA_BAIXA' ? ext.valor : ext.valor * -1;
        println "(v2) - ${ext.tipoRegistroDetalhamento.key == 'DESPESA_EXTRA_BAIXA' ? ext.valor : ext.valor * -1}  -- valor: ${valorIngressosOutrosRecebimentosExtra}"
      }  
      
      if (ext.tipoRegistroDetalhamento.key == 'AJUSTE_EXTRA_CLASSIFICACAO') {                
        tipoAjusteExtra = Dados.contabilidade.v1.ajusteExtra.busca(criterio: "id in (${ext.idRegistro})",campos: "tipoAjusteExtra" ).collect{[tipo: it.tipoAjusteExtra]}
 	
        if (ext.enquadramento == 'COMPROMETIDO'){    
          valorIngressosOutrosRecebimentosExtra += tipoAjusteExtra[0].tipo.key in ['SAIDA'] ? ext.valor : 0.0;
          valorDispendiosOutrosRecebimentosExtra += tipoAjusteExtra[0].tipo.key in ['ENTRADA'] ? ext.valor : 0.0;
          println "(v3) - ${tipoAjusteExtra[0].tipo.key in ['SAIDA'] ? ext.valor : 0.0}  -- valor: ${valorIngressosOutrosRecebimentosExtra}"      
        }else{
          valorIngressosOutrosRecebimentosExtra += tipoAjusteExtra[0].tipo.key in ['ENTRADA'] ? ext.valor : 0.0;
          valorDispendiosOutrosRecebimentosExtra += tipoAjusteExtra[0].tipo.key in ['SAIDA'] ? ext.valor : 0.0;
          println "(v4) - ${tipoAjusteExtra[0].tipo.key in ['ENTRADA'] ? ext.valor : 0.0}  -- valor: ${valorIngressosOutrosRecebimentosExtra}"      
          //! vai pegar do fisico @CON-VERIFICAR
          if(pAjusteExtraCadastral){
            valorDispendiosOutrosRecebimentosExtra += tipoAjusteExtra[0].tipo.key in ['ENTRADA'] ? ext.valor : 0.0;
            valorIngressosOutrosRecebimentosExtra += tipoAjusteExtra[0].tipo.key in ['SAIDA'] ? ext.valor : 0.0;
            println "(v5) - ${tipoAjusteExtra[0].tipo.key in ['SAIDA'] ? ext.valor : 0.0}  -- valor: ${valorIngressosOutrosRecebimentosExtra}"      
          }
        }
      }
    }
  }
}


se(valorOutrosRecebimentosExtra > 0){
  println "(v6) - ${valorOutrosRecebimentosExtra}"
  valorIngressosOutrosRecebimentosExtra += valorOutrosRecebimentosExtra;
  valorDispendiosOutrosRecebimentosExtra += complementoAjustesFinanceiros;
}senao{
  valorDispendiosOutrosRecebimentosExtra += (valorOutrosRecebimentosExtra*-1 + complementoAjustesFinanceiros);
}

if(p_listaClassif == "S"){
  valorTransfRecebida = 0.0;
  valorTransfRecebidaIndependente = 0.0;
  valorTransfConcedida = 0.0;
  valorTransfConcedidaIndependente = 0.0;

  // CONSOLIDAR mapas removendo duplicatas (agrupar por descrição sem "Financeiras")
  def consolidarMapa = { mapa ->
    def mapaConsolidado = [:];
    mapa.each{ chave, valor ->
      // Normalizar descrição removendo "Financeiras" para agrupar
      def descNormalizada = valor.nomeTransConcedidaLista ?: valor.nomeTransRecebidaLista;
      descNormalizada = descNormalizada.replaceAll("Transferências Financeiras ", "Transferências ");
      def chaveNorm = [chave: descNormalizada];
      
      se(mapaConsolidado[chaveNorm]){
        // Já existe - somar valores
        mapaConsolidado[chaveNorm].valorTransfConcedidaLista = (mapaConsolidado[chaveNorm].valorTransfConcedidaLista ?: 0.0) + (valor.valorTransfConcedidaLista ?: 0.0);
        mapaConsolidado[chaveNorm].valorTransfConcedidaListaAnt = (mapaConsolidado[chaveNorm].valorTransfConcedidaListaAnt ?: 0.0) + (valor.valorTransfConcedidaListaAnt ?: 0.0);
        mapaConsolidado[chaveNorm].valorTransfRecebidaLista = (mapaConsolidado[chaveNorm].valorTransfRecebidaLista ?: 0.0) + (valor.valorTransfRecebidaLista ?: 0.0);
        mapaConsolidado[chaveNorm].valorTransfRecebidaListaAnt = (mapaConsolidado[chaveNorm].valorTransfRecebidaListaAnt ?: 0.0) + (valor.valorTransfRecebidaListaAnt ?: 0.0);
      }senao{
        // Primeira vez - criar entrada
        mapaConsolidado[chaveNorm] = [
          nomeTransConcedidaLista: valor.nomeTransConcedidaLista,
          nomeTransRecebidaLista: valor.nomeTransRecebidaLista,
          valorTransfConcedidaLista: valor.valorTransfConcedidaLista ?: 0.0,
          valorTransfConcedidaListaAnt: valor.valorTransfConcedidaListaAnt ?: 0.0,
          valorTransfRecebidaLista: valor.valorTransfRecebidaLista ?: 0.0,
          valorTransfRecebidaListaAnt: valor.valorTransfRecebidaListaAnt ?: 0.0
        ];
      }
    }
    return mapaConsolidado;
  };
  
  mapaTransConcedida = consolidarMapa(mapaTransConcedida);
  mapaTransRecebida = consolidarMapa(mapaTransRecebida);

  mapaTransConcedida.each{ a, b ->
    se(b.valorTransfConcedidaLista != 0 || (b.valorTransfConcedidaListaAnt ?: 0.0) != 0){
      valorTransfConcedida += b.valorTransfConcedidaLista;
      listaTransConcedida << [
        nomeTransConcedidaLista: b.nomeTransConcedidaLista,
        valorTransfConcedidaLista: b.valorTransfConcedidaLista,
        valorTransfConcedidaListaAnt: b.valorTransfConcedidaListaAnt ?: 0.0
      ]
    }senao{
    }
  }
  
    
  mapaTransRecebida.each{ a, b ->
    valorTransfRecebida += b.valorTransfRecebidaLista
    se(b.valorTransfRecebidaLista != 0 || (b.valorTransfRecebidaListaAnt ?: 0.0) != 0){
      listaTransRecebida << [
        nomeTransRecebidaLista: b.nomeTransRecebidaLista,
        valorTransfRecebidaLista: b.valorTransfRecebidaLista,
        valorTransfRecebidaListaAnt: b.valorTransfRecebidaListaAnt ?: 0.0
      ]
    }senao{
    }
  }
  
}

//--------------------

// Totalizadores
valorTotalTransfRecebida = valorTransfRecebida + valorTransfRecebidaIndependente + valorTransfRecebidaRPPS + valorTransfRecebidaRGPS; 
valorTotalTransfRecebidaAnt = valorTransfRecebidaAnt + valorTransfRecebidaIndependenteAnt + valorTransfRecebidaRPPSAnt + valorTransfRecebidaRGPSAnt; 
valorTotalTransfConcedida = valorTransfConcedida + valorTransfConcedidaIndependente + valorTransfConcedidaRPPS + valorTransfConcedidaRGPS; 
valorTotalTransfConcedidaAnt = valorTransfConcedidaAnt + valorTransfConcedidaIndependenteAnt + valorTransfConcedidaRPPSAnt + valorTransfConcedidaRGPSAnt; 

switch(p_liquidada){
  case "E": 
    totalExtraIngressos = restosNãoProcessados + restosProcessados + valorDepositos + valorIngressosOutrosRecebimentosExtra
    totalExtraIngressosAnt = restosNãoProcessadosAnt + restosProcessadosAnt + valorDepositosAnt + valorIngressosOutrosRecebimentosExtraAnt
    totalExtraDispendios = pagosNaoProcessados + pagosProcessados + valorDepositosDespesa + valorDispendiosOutrosRecebimentosExtra
    totalExtraDispendiosAnt = pagosNaoProcessadosAnt + pagosProcessadosAnt + valorDepositosDespesaAnt + valorDispendiosOutrosRecebimentosExtraAnt
    break;
  case "L": 
    totalExtraIngressos = restosProcessados + valorDepositos + valorIngressosOutrosRecebimentosExtra
    totalExtraIngressosAnt = restosProcessadosAnt + valorDepositosAnt + valorIngressosOutrosRecebimentosExtraAnt
    totalExtraDispendios = pagosNaoProcessados + pagosProcessados + valorDepositosDespesa + valorDispendiosOutrosRecebimentosExtra
    totalExtraDispendiosAnt = pagosNaoProcessadosAnt + pagosProcessadosAnt + valorDepositosDespesaAnt + valorDispendiosOutrosRecebimentosExtraAnt
    break;
  case "P": 
    totalExtraIngressos =  valorDepositos + valorIngressosOutrosRecebimentosExtra
    totalExtraIngressosAnt = valorDepositosAnt + valorIngressosOutrosRecebimentosExtraAnt
    totalExtraDispendios = pagosNaoProcessados + pagosProcessados + valorDepositosDespesa + valorDispendiosOutrosRecebimentosExtra
    totalExtraDispendiosAnt = pagosNaoProcessadosAnt + pagosProcessadosAnt + valorDepositosDespesaAnt + valorDispendiosOutrosRecebimentosExtraAnt  
    break;
}  

totalSaldosAnteriores = saldoAnteriorCaixa + saldoAnteriorCaixaRPPS + saldoAnteriorDepositosRestituiveis;
totalSaldosAnterioresAnt = saldoAnteriorCaixaAnt + saldoAnteriorCaixaRPPSAnt + saldoAnteriorDepositosRestituiveisAnt;
totalSaldosAtuais = saldoAtualCaixa + saldoAtualCaixaRPPS + saldoAtualDepositosRestituiveis;
totalSaldosAtuaisAnt = saldoAtualCaixaAnt + saldoAtualCaixaRPPSAnt + saldoAtualDepositosRestituiveisAnt;

totalIngressos = totalGeralReceitas + valorTotalTransfRecebida + valorIngressosResgatesInvestAplicacoes + totalExtraIngressos + totalSaldosAnteriores;
totalIngressosAnt = totalGeralReceitasAnt + valorTotalTransfRecebidaAnt + valorIngressosResgatesInvestAplicacoesAnt + totalExtraIngressosAnt + totalSaldosAnterioresAnt;
totalDispendios = totalGeralDespesaOrcamentaria + valorTotalTransfConcedida + valorDispendiosResgatesInvestAplicacoes + totalExtraDispendios + totalSaldosAtuais;
totalDispendiosAnt = totalGeralDespesaOrcamentariaAnt + valorTotalTransfConcedidaAnt + valorDispendiosResgatesInvestAplicacoesAnt + totalExtraDispendiosAnt + totalSaldosAtuaisAnt;

//ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                                             false, 
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)	

//INSERINDO DADOS NO RELATÓRIO
def report = [
  mesInicio: String.format("%02d",p_periodo_inicial),
  mesFim: String.format("%02d",p_periodo_final),
  totalGeralReceitas: totalGeralReceitas,
  totalGeralReceitasAnt: totalGeralReceitasAnt,
  valorTotalOrdinaria: valorTotalOrdinaria,
  valorTotalOrdinariaAnt: valorTotalOrdinariaAnt,
  valorTotalVinculada: valorTotalVinculada,
  valorTotalVinculadaAnt: valorTotalVinculadaAnt,
  valorTotalIngressosVinculadaRPPS: valorTotalIngressosVinculadaRPPS,
  valorTotalIngressosVinculadaRPPSAnt: valorTotalIngressosVinculadaRPPSAnt,
  valorReceitaCorrente: valorReceitaCorrente,
  valorReceitaCorrenteAnt: valorReceitaCorrenteAnt,
  valorReceitaCapital: valorReceitaCapital,
  valorReceitaCapitalAnt: valorReceitaCapitalAnt,
  listaIngressosRecursosOrdinarios: listaIngressosRecursosOrdinarios,
  listaIngressosRecursosVinculados: listaIngressosRecursosVinculados,
  listaReceitasCorrentes: listaReceitasCorrentes,  
  listaReceitasCapital: listaReceitasCapital,

  totalGeralDespesaOrcamentaria: totalGeralDespesaOrcamentaria,
  totalGeralDespesaOrcamentariaAnt: totalGeralDespesaOrcamentariaAnt,
  valorTotalDespesaOrdinaria: valorTotalDespesaOrdinaria,
  valorTotalDespesaOrdinariaAnt: valorTotalDespesaOrdinariaAnt,
  valorTotalDespesaVinculada: valorTotalDespesaVinculada,
  valorTotalDespesaVinculadaAnt: valorTotalDespesaVinculadaAnt,
  valorTotalDispendiosVinculadaRPPS: valorTotalDispendiosVinculadaRPPS,
  valorTotalDispendiosVinculadaRPPSAnt: valorTotalDispendiosVinculadaRPPSAnt,
  valorDespesasCorrentes: valorDespesasCorrentes,
  valorDespesasCorrentesAnt: valorDespesasCorrentesAnt,
  valorDespesasCapital: valorDespesasCapital,
  valorDespesasCapitalAnt: valorDespesasCapitalAnt,
  listaDispendiosRecursosOrdinarios: listaDispendiosRecursosOrdinarios,
  listaDispendiosRecursosVinculados: listaDispendiosRecursosVinculados,  
  listaDespesasCorrente: listaDespesasCorrente,   
  listaDespesasCapital: listaDespesasCapital,

  valorTotalTransfRecebida: valorTotalTransfRecebida,
  valorTotalTransfRecebidaAnt: valorTotalTransfRecebidaAnt,
  valorTotalTransfConcedida: valorTotalTransfConcedida,
  valorTotalTransfConcedidaAnt: valorTotalTransfConcedidaAnt,
  valorTransfRecebida: valorTransfRecebida,
  valorTransfRecebidaAnt: valorTransfRecebidaAnt,
  valorTransfRecebidaIndependente: valorTransfRecebidaIndependente,
  valorTransfRecebidaIndependenteAnt: valorTransfRecebidaIndependenteAnt,
  valorTransfRecebidaRPPS: valorTransfRecebidaRPPS,
  valorTransfRecebidaRPPSAnt: valorTransfRecebidaRPPSAnt,
  valorTransfRecebidaRGPS: valorTransfRecebidaRGPS,
  valorTransfRecebidaRGPSAnt: valorTransfRecebidaRGPSAnt,
  valorTransfConcedida: valorTransfConcedida,
  valorTransfConcedidaAnt: valorTransfConcedidaAnt,
  valorTransfConcedidaIndependente: valorTransfConcedidaIndependente,
  valorTransfConcedidaIndependenteAnt: valorTransfConcedidaIndependenteAnt,
  valorTransfConcedidaRPPS: valorTransfConcedidaRPPS,
  valorTransfConcedidaRPPSAnt: valorTransfConcedidaRPPSAnt,
  valorTransfConcedidaRGPS: valorTransfConcedidaRGPS,
  valorTransfConcedidaRGPSAnt: valorTransfConcedidaRGPSAnt,
  listaTransRecebida: listaTransRecebida,
  listaTransConcedida: listaTransConcedida, 

  valorIngressosResgatesInvestAplicacoes: valorIngressosResgatesInvestAplicacoes,
  valorIngressosResgatesInvestAplicacoesAnt: valorIngressosResgatesInvestAplicacoesAnt,
  valorDispendiosResgatesInvestAplicacoes: valorDispendiosResgatesInvestAplicacoes,
  valorDispendiosResgatesInvestAplicacoesAnt: valorDispendiosResgatesInvestAplicacoesAnt,

  totalExtraIngressos: totalExtraIngressos,
  totalExtraIngressosAnt: totalExtraIngressosAnt,
  restosNãoProcessados: restosNãoProcessados,
  restosNãoProcessadosAnt: restosNãoProcessadosAnt,
  restosProcessados: restosProcessados,
  restosProcessadosAnt: restosProcessadosAnt,
  valorDepositos: valorDepositos,
  valorDepositosAnt: valorDepositosAnt,
  valorIngressosOutrosRecebimentosExtra: valorIngressosOutrosRecebimentosExtra,
  valorIngressosOutrosRecebimentosExtraAnt: valorIngressosOutrosRecebimentosExtraAnt,  
  listaRetencoesReceita:  listaRetencoesReceita,
  listaRetencoesReceitaAnt: listaRetencoesReceitaAnt ?: [],
  listaReceitaExtra: listaReceitaExtra,
  listaReceitaExtraAnt: listaReceitaExtraAnt ?: [],
  totalExtraDispendios: totalExtraDispendios,
  totalExtraDispendiosAnt: totalExtraDispendiosAnt,
  pagosNaoProcessados: pagosNaoProcessados,
  pagosNaoProcessadosAnt: pagosNaoProcessadosAnt,
  pagosProcessados: pagosProcessados,
  pagosProcessadosAnt: pagosProcessadosAnt,
  valorDepositosDespesa: valorDepositosDespesa,
  valorDepositosDespesaAnt: valorDepositosDespesaAnt,
  valorDispendiosOutrosRecebimentosExtra: valorDispendiosOutrosRecebimentosExtra,
  valorDispendiosOutrosRecebimentosExtraAnt: valorDispendiosOutrosRecebimentosExtraAnt,    
  listaRetencoesDespesa: listaRetencoesDespesa,
  listaRetencoesDespesaAnt: listaRetencoesDespesaAnt ?: [],
  listaDespesaExtra: listaDespesaExtra,
  listaDespesaExtraAnt: listaDespesaExtraAnt ?: [],

  totalSaldosAnteriores: totalSaldosAnteriores,
  totalSaldosAnterioresAnt: totalSaldosAnterioresAnt,
  saldoAnteriorCaixa: saldoAnteriorCaixa,
  saldoAnteriorCaixaAnt: saldoAnteriorCaixaAnt,
  saldoAnteriorCaixaRPPS: saldoAnteriorCaixaRPPS,
  saldoAnteriorCaixaRPPSAnt: saldoAnteriorCaixaRPPSAnt,
  saldoAnteriorDepositosRestituiveis: saldoAnteriorDepositosRestituiveis,
  saldoAnteriorDepositosRestituiveisAnt: saldoAnteriorDepositosRestituiveisAnt,
  totalSaldosAtuais: totalSaldosAtuais,
  totalSaldosAtuaisAnt: totalSaldosAtuaisAnt,
  saldoAtualCaixa: saldoAtualCaixa,
  saldoAtualCaixaAnt: saldoAtualCaixaAnt,
  saldoAtualCaixaRPPS: saldoAtualCaixaRPPS,
  saldoAtualCaixaRPPSAnt: saldoAtualCaixaRPPSAnt,
  saldoAtualDepositosRestituiveis: saldoAtualDepositosRestituiveis,
  saldoAtualDepositosRestituiveisAnt: saldoAtualDepositosRestituiveisAnt,
  totalIngressos: totalIngressos,
  totalIngressosAnt: totalIngressosAnt,
  totalDispendios: totalDispendios,
  totalDispendiosAnt: totalDispendiosAnt,
  siaficIdentificacao: siaficIdentificacao,
  listaAssinaturas: listaAssinaturas,

  valorIngressosEducacao: valorIngressosEducacao,
  valorIngressosEducacaoAnt: valorIngressosEducacaoAnt,
  listaIngressosRecursosEducacao: listaIngressosRecursosEducacao,
  valorIngressosSaude: valorIngressosSaude,
  valorIngressosSaudeAnt: valorIngressosSaudeAnt,
  listaIngressosRecursosSaude: listaIngressosRecursosSaude,
  valorIngressosAssistSocial: valorIngressosAssistSocial,
  valorIngressosAssistSocialAnt: valorIngressosAssistSocialAnt,
  listaIngressosRecursosAssistSocial: listaIngressosRecursosAssistSocial,
  valorIngressosPrevExcetoRPPS: valorIngressosPrevExcetoRPPS,
  valorIngressosPrevExcetoRPPSAnt: valorIngressosPrevExcetoRPPSAnt,
  listaIngressosRecursosPrevExcetoRPPS: listaIngressosRecursosPrevExcetoRPPS,
  valorIngressosDemaisVincTransf: valorIngressosDemaisVincTransf,
  valorIngressosDemaisVincTransfAnt: valorIngressosDemaisVincTransfAnt,
  listaIngressosRecursosDemaisVincTransf: listaIngressosRecursosDemaisVincTransf,
  valorIngressosDemaisVinculacoes: valorIngressosDemaisVinculacoes,
  valorIngressosDemaisVinculacoesAnt: valorIngressosDemaisVinculacoesAnt,
  listaIngressosRecursosDemaisVincLegais: listaIngressosRecursosDemaisVincLegais,
  valorIngressosOutrasVinculacoes: valorIngressosOutrasVinculacoes,
  valorIngressosOutrasVinculacoesAnt: valorIngressosOutrasVinculacoesAnt,
  listaIngressosRecursosOutrasVinculacoes: listaIngressosRecursosOutrasVinculacoes,
  valorIngressosFundoCapitalizacao: valorIngressosFundoCapitalizacao,
  valorIngressosFundoCapitalizacaoAnt: valorIngressosFundoCapitalizacaoAnt,
  listaIngressosRecursosFundoCapitalizacao: listaIngressosRecursosFundoCapitalizacao,
  valorIngressosFundoReparticao: valorIngressosFundoReparticao,
  valorIngressosFundoReparticaoAnt: valorIngressosFundoReparticaoAnt,
  listaIngressosRecursosFundoReparticao: listaIngressosRecursosFundoReparticao,
  valorIngressosTaxaAdm: valorIngressosTaxaAdm,
  valorIngressosTaxaAdmAnt: valorIngressosTaxaAdmAnt,
  listaIngressosRecursosTaxaAdm: listaIngressosRecursosTaxaAdm,

  valorDispendiosEducacao: valorDispendiosEducacao,
  valorDispendiosEducacaoAnt: valorDispendiosEducacaoAnt,
  listaDispendiosRecursosEducacao: listaDispendiosRecursosEducacao,
  valorDispendiosSaude: valorDispendiosSaude,
  valorDispendiosSaudeAnt: valorDispendiosSaudeAnt,
  listaDispendiosRecursosSaude: listaDispendiosRecursosSaude,
  valorDispendiosAssistSocial: valorDispendiosAssistSocial,
  valorDispendiosAssistSocialAnt: valorDispendiosAssistSocialAnt,
  listaDispendiosRecursosAssistSocial: listaDispendiosRecursosAssistSocial,
  valorDispendiosPrevExcetoRPPS: valorDispendiosPrevExcetoRPPS,
  valorDispendiosPrevExcetoRPPSAnt: valorDispendiosPrevExcetoRPPSAnt,
  listaDispendiosRecursosPrevExcetoRPPS: listaDispendiosRecursosPrevExcetoRPPS,
  valorDispendiosDemaisVincTransf: valorDispendiosDemaisVincTransf,
  valorDispendiosDemaisVincTransfAnt: valorDispendiosDemaisVincTransfAnt,
  listaDispendiosRecursosDemaisVincTransf: listaDispendiosRecursosDemaisVincTransf,
  valorDispendiosDemaisVinculacoes: valorDispendiosDemaisVinculacoes,
  valorDispendiosDemaisVinculacoesAnt: valorDispendiosDemaisVinculacoesAnt,
  listaDispendiosRecursosDemaisVincLegais: listaDispendiosRecursosDemaisVincLegais,
  valorDispendiosOutrasVinculacoes: valorDispendiosOutrasVinculacoes,
  valorDispendiosOutrasVinculacoesAnt: valorDispendiosOutrasVinculacoesAnt,
  listaDispendiosRecursosOutrasVinculacoes: listaDispendiosRecursosOutrasVinculacoes,
  valorDispendiosFundoCapitalizacao: valorDispendiosFundoCapitalizacao,
  valorDispendiosFundoCapitalizacaoAnt: valorDispendiosFundoCapitalizacaoAnt,
  listaDispendiosRecursosFundoCapitalizacao: listaDispendiosRecursosFundoCapitalizacao,
  valorDispendiosFundoReparticao: valorDispendiosFundoReparticao,
  valorDispendiosFundoReparticaoAnt: valorDispendiosFundoReparticaoAnt,
  listaDispendiosRecursosFundoReparticao: listaDispendiosRecursosFundoReparticao,
  valorDispendiosTaxaAdm: valorDispendiosTaxaAdm,
  valorDispendiosTaxaAdmAnt: valorDispendiosTaxaAdmAnt,
  listaDispendiosRecursosTaxaAdm: listaDispendiosRecursosTaxaAdm,
]

println JSON.escrever(report)
fonte.inserirLinha(report);
retornar fonte;
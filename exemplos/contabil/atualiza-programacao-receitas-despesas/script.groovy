/****************************************************************************************************************************************************************************
PARÂMETROS E CONSTANTES
/***************************************************************************************************************************************************************************/
p_entidade 			= parametros.p_entidade.selecionado.valor;
p_exercicio 		= parametros.p_exercicio.valor;
p_tipo 				= parametros.p_tipo.selecionado.valor;
p_modo				= parametros.p_modo.selecionado.valor;
p_filtro_numero		= parametros.p_filtro_numero?.selecionados?.valor?:nulo;
p_token_tela		= parametros.p_token?.valor;
p_user_access		= parametros.p_user_access?.valor;
p_app_context		= parametros.p_app_context?.valor;
p_config_1 			= parametros.p_config_1.selecionado.valor;
p_dry_run			= parametros.p_dry_run.selecionado.valor == 'NAO';
p_execucao_despesa	= parametros.p_execucao_despesa.selecionado.valor;
arquivo 			= Arquivo.novo('log.csv', 'txt');
ID_LOA 				= 0;
CASAS_DECIMAIS 		= 10;
MONTHS 				= ['JANUARY': 1, 'FEBRUARY': 2, 'MARCH': 3, 'APRIL': 4, 'MAY': 5, 'JUNE': 6, 'JULY': 7, 'AUGUST': 8, 'SEPTEMBER': 9, 'OCTOBER': 10, 'NOVEMBER': 11, 'DECEMBER': 12];
BASE_VALUE 			= [valor_mes_1: 0.0, valor_mes_2: 0.0, valor_mes_3: 0.0, valor_mes_4: 0.0, valor_mes_5: 0.0, valor_mes_6: 0.0, valor_mes_7: 0.0, valor_mes_8: 0.0, valor_mes_9: 0.0, valor_mes_10: 0.0, valor_mes_11: 0.0, valor_mes_12: 0.0, perce_mes_1: 0.0, perce_mes_2: 0.0, perce_mes_3: 0.0, perce_mes_4: 0.0, perce_mes_5: 0.0, perce_mes_6: 0.0, perce_mes_7: 0.0, perce_mes_8: 0.0, perce_mes_9: 0.0, perce_mes_10: 0.0, perce_mes_11: 0.0, perce_mes_12: 0.0, valor_total: 0.0];
SVC_PROG_REC 		= Http.servico('https://con-api-rest.betha.cloud/contabilidade/api/loas/{loa_id}/programacao-financeira/{id}').cabecalho('authorization', 'bearer '.concat(p_token_tela)).cabecalho('user-access', p_user_access).cabecalho('app-context', p_app_context);
SVC_PROG_REC_LIST 	= Http.servico('https://con-api-rest.betha.cloud/contabilidade/api/loas/{loa_id}/programacao-financeira?limit={limit}&offset={offset}').cabecalho('authorization', 'bearer '.concat(p_token_tela)).cabecalho('user-access', p_user_access).cabecalho('app-context', p_app_context);//.parametro('filter', 'isProgramado=false');
SVC_PROG_DESP 		= Http.servico('https://con-api-rest.betha.cloud/contabilidade/api/loas/{loa_id}/cronograma-desembolso/{id}').cabecalho('authorization', 'bearer '.concat(p_token_tela)).cabecalho('user-access', p_user_access).cabecalho('app-context', p_app_context);
SVC_PROG_DESP_LIST 	= Http.servico('https://con-api-rest.betha.cloud/contabilidade/api/loas/{loa_id}/cronograma-desembolso?limit={limit}&offset={offset}').cabecalho('authorization', 'bearer '.concat(p_token_tela)).cabecalho('user-access', p_user_access).cabecalho('app-context', p_app_context);
total_registros		= 0;
total_erros			= 0;
/****************************************************************************************************************************************************************************
FUNÇÕES AUXILIARES
/***************************************************************************************************************************************************************************/
escreverArquivo = { in_dados ->
  percorrer(in_dados){ content ->
    arquivo.escrever('' + content + ';');
  }
  arquivo.novaLinha();
} 


getIdLoa = {
  se(ID_LOA == 0){
    ID_LOA = Dados.contabilidade.v1.loa.busca(criterio: "exercicio.ano = $p_exercicio", primeiro: true).id;
  }
  retornar ID_LOA;	
}


getUltimoMesComExecucao = { in_execucaoAnterior ->
  ultimoMesComExecucao = 'DECEMBER';  
  se(in_execucaoAnterior != nulo){
    MONTHS.each{ k, v ->        
      se(in_execucaoAnterior."valor_mes_${v}" > 0){
        ultimoMesComExecucao = k;
      }
    }
  }
  retornar ultimoMesComExecucao;
}


getValorProgramacaoMes = { in_cronogramaRecurso, in_valorRecursoAcumulado, in_execucaoAnterior, in_metaFinanceiraRecurso, in_ultimoMesComExecucao ->
  out_valorCalculado = 0;
  tentar {
    // Calcula valor da previsão mensal
    se(p_modo == 'ANO_ANTERIOR' && in_execucaoAnterior != nulo){
      percentualEquivalenteMes = in_execucaoAnterior."perce_mes_${MONTHS[in_cronogramaRecurso.mes]}" / 100; 
      out_valorCalculado = Numeros.arredonda(in_metaFinanceiraRecurso * percentualEquivalenteMes, 2);
    } senao {
      out_valorCalculado = Numeros.arredonda(in_metaFinanceiraRecurso / 12, 2);
    }
    
    // Se for último mes da execução, compensa o valor da diferença
    se(in_cronogramaRecurso.mes == in_ultimoMesComExecucao){
      out_valorCalculado = Numeros.arredonda(in_metaFinanceiraRecurso - in_valorRecursoAcumulado, 2);
      diff = in_metaFinanceiraRecurso - (in_valorRecursoAcumulado + out_valorCalculado);   
      se(Numeros.arredonda(diff, 2) != 0.00){
        se(diff > 0.00){        
          out_valorCalculado = out_valorCalculado - Numeros.arredonda(diff, 2);
        } senao {
          out_valorCalculado = out_valorCalculado + Numeros.arredonda(diff, 2);
        }   
      }
    } 
  } tratar {
    total_erros++;
    imprimir "Falha na execução da função 'getValorProgramacaoMes'. $excecao";    
  }
  retornar out_valorCalculado;
}

/****************************************************************************************************************************************************************************
PROGRAMAÇÃO RECEITA
/***************************************************************************************************************************************************************************/
gerarCabecalhoLogReceita = {
  escreverArquivo([
    'receita_id', 'receita_numero', 'recurso', 'natureza', 'organograma', 'meta_receita', 'meta_recurso', 'deducao',
    'mes_ultima_exec', 'exec_mes_1_%', 'exec_mes_2_%', 'exec_mes_3_%', 'exec_mes_4_%', 'exec_mes_5_%', 'exec_mes_6_%', 
    'exec_mes_7_%', 'exec_mes_8_%', 'exec_mes_9_%', 'exec_mes_10_%', 'exec_mes_11_%', 'exec_mes_12_%', 'valor_calc_mes_1', 
    'valor_calc_mes_2', 'valor_calc_mes_3', 'valor_calc_mes_4', 'valor_calc_mes_5', 'valor_calc_mes_6', 'valor_calc_mes_7', 
    'valor_calc_mes_8', 'valor_calc_mes_9', 'valor_calc_mes_10', 'valor_calc_mes_11', 'valor_calc_mes_12', 'diff_meta_calculado' 
  ]);
}


getChaveReceita = { in_entidadeId, in_naturezaNumero, in_organogramaNumero, in_recursoNumero ->
  return [
    entidadeId: in_entidadeId,
    naturezaNumero: in_naturezaNumero,
    organogramaNumero: in_organogramaNumero,
    recursoNumero: in_recursoNumero
  ];
}


gerarMapaReceitaExecutada = {
  out_mapaReceita = [:]
  tentar {
    dadosBalRec = Dados.contabilidade.v1
    .movimentacaoBalanceteMensalReceita
    .busca(criterio: "entidade.id = $p_entidade and exercicio.ano = ${p_exercicio - 1}",
           campos: "exercicio(ano), entidade(nome, id), receita(organograma(numero), natureza(numero), metaFinanceira), mes, valorPrevisto, valorRealizado, recurso(numero)",
           ordenacao: "entidade.id, receita.natureza.numero, receita.organograma.numero, recurso.numero, mes asc")  
    percorrer (dadosBalRec) { itemBalRec ->
      se(itemBalRec.valorRealizado <= 0){
        continuar();
      }  
      chaveReceita = [
        entidadeId: itemBalRec.entidade.id,
        naturezaNumero: itemBalRec.receita.natureza.numero,
        recursoNumero: itemBalRec.recurso.numero
      ];
      se(!out_mapaReceita[chaveReceita]){
        out_mapaReceita[chaveReceita] = BASE_VALUE.clone();
      }       
      out_mapaReceita[chaveReceita]."valor_mes_${itemBalRec.mes}" += itemBalRec.valorRealizado;
      out_mapaReceita[chaveReceita].valor_total += itemBalRec.valorRealizado;
    }  
    out_mapaReceita.each{ k, v ->
      se(out_mapaReceita[k].valor_total > 0){
        percorrer(1..12){ mes ->
          out_mapaReceita[k]."perce_mes_${mes}" = Numeros.arredonda((out_mapaReceita[k]."valor_mes_${mes}" * 100 / out_mapaReceita[k].valor_total), CASAS_DECIMAIS);
        }
      }
    }
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'gerarMapaReceitaExecutada'. $excecao";  
  }
  retornar out_mapaReceita;
}


buscarProgramacaoReceitaAnoAnterior = { in_mapaReceita, in_dadosProcurar ->
  out_receitaEncontrada = [];
  tentar {
    in_mapaReceita.each{ k, v ->
      ehEquivalente = (k.entidadeId == in_dadosProcurar.entidadeId && k.naturezaNumero == in_dadosProcurar.naturezaNumero && k.organogramaNumero == in_dadosProcurar.organogramaNumero);       
      se(ehEquivalente){
        out_receitaEncontrada << (k << v);    
      }  
    }
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'buscarProgramacaoReceitaAnoAnterior'. $excecao";  
  }
  return out_receitaEncontrada;
}


updateProgReceita = { in_idProg, in_payload ->
  tentar {
    resultado = SVC_PROG_REC.PUT(in_payload, Http.JSON, [loa_id: getIdLoa(), id: in_idProg]);
    se(resultado.sucesso()){
      out_resultado = resultado.json();
    } senao {
      imprimir resultado.conteudo()  
    }
  } tratar {
    total_erros++;
    imprimir "Falha na execução da função 'updateProgReceita'. $excecao";
  }
}


atualizarValoresProgramacaoReceita = { in_dadosProgramacao, in_listaExecucaoAnterior ->
  out_dadosProgramacao = in_dadosProgramacao;
  tentar {
    // Execução
    execucaoAnterior = nulo;  
    out_dadosProgramacao.recursos.each { recursoProgramacao ->
      execucaoAnterior = (p_modo == 'RATEAR_12') ? nulo : (in_listaExecucaoAnterior.find{ ant -> ant.recursoNumero == recursoProgramacao.recurso.numero});
        se(p_modo == 'RATEAR_12' || p_config_1 == 'RATEAR' || execucaoAnterior != nulo){
          ultimoMesComExecucao = getUltimoMesComExecucao(execucaoAnterior);
          valorRecursoAcumulado = 0.00;    
          recursoProgramacao.cronogramasMensaisDesembolso
          .sort{ rec -> MONTHS[rec.mes]}
          .each{ cronogramaRecurso ->
            valorPrevisaoMes = getValorProgramacaoMes(cronogramaRecurso, valorRecursoAcumulado, execucaoAnterior, recursoProgramacao.recurso.metaFinanceira, ultimoMesComExecucao);
            cronogramaRecurso.valorMensal = valorPrevisaoMes;      
            valorRecursoAcumulado += valorPrevisaoMes;
          }    
        }
    }
    // Dedução
    out_dadosProgramacao.deducoes.each { deducoesProgramacao ->
      deducoesProgramacao.recursos.each { recursoProgramacao ->
        execucaoAnterior = (p_modo == 'RATEAR_12') ? nulo : (in_listaExecucaoAnterior.find{ ant -> ant.recursoNumero == recursoProgramacao.recurso.numero});
          se(p_modo == 'RATEAR_12' || p_config_1 == 'RATEAR' || execucaoAnterior != nulo){
            ultimoMesComExecucao = getUltimoMesComExecucao(execucaoAnterior);
            valorRecursoAcumulado = 0.00;    
            recursoProgramacao.cronogramasMensaisDesembolso
            .sort{ rec -> MONTHS[rec.mes]}
            .each{ cronogramaRecurso ->
              valorPrevisaoMes = getValorProgramacaoMes(cronogramaRecurso, valorRecursoAcumulado, execucaoAnterior, recursoProgramacao.recurso.metaFinanceira, ultimoMesComExecucao);   
              cronogramaRecurso.valorMensal = valorPrevisaoMes;      
              valorRecursoAcumulado += valorPrevisaoMes;
            }    
          }
      }
    }
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'atualizarValoresComBaseExecucaoAnterior'. $excecao";  
  }
  retornar out_dadosProgramacao;
}


getListagemReceitasLoa = {
  out_listaReceitas = [];
  tentar {
    dadosReceitas = Dados.contabilidade.v1
    .loa.receitas
    .busca(criterio: "loa.exercicio.ano = $p_exercicio and entidade.id = $p_entidade",
           campos: "numero, entidade(nome, id), organograma(numero), natureza(numero), metaFinanceira")
    percorrer (dadosReceitas) { itemReceitas ->
      out_listaReceitas << [
        id: itemReceitas.id, 
        entidade: itemReceitas.entidade.id,
        numero: itemReceitas.numero,
        naturezaNumero: itemReceitas.natureza.numero, 
        metaFinanceira: itemReceitas.metaFinanceira
      ];
    }
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'getListagemReceitasLoa'. $excecao";  
  }
  retornar out_listaReceitas;
}


getListagemProgramacaoReceitas = {
  out_listaProgramacoes = []
  tentar {
    hasNext = true;
    limit = 20;
    offset = 0;  
    percorrer(enquanto: {hasNext}){
      resultado = SVC_PROG_REC_LIST.GET([loa_id: getIdLoa(), limit: limit, offset: offset]);
      se(resultado.sucesso()){      
        resultadoJson = resultado.json();
        percorrer(resultadoJson.content){ itemProgramacaoReceita -> 
          out_listaProgramacoes << itemProgramacaoReceita;  
        }
        offset += limit;
        hasNext = resultadoJson.hasNext;
      } senao {
        hasNext = false;
      }
    }
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'getListagemProgramacaoReceitas'. $excecao";  
  }
  retornar out_listaProgramacoes;
}


gerarLogArquivoReceita = { in_registroAtualizado, in_dadosReceita, in_listaExecucaoAnterior ->  
  tentar {
    // Loga execuçao
    percorrer(in_registroAtualizado.recursos){ recurso ->
      execucaoAnterior = (p_modo == 'RATEAR_12') ? nulo : (in_listaExecucaoAnterior.find{ ant -> ant.recursoNumero == recurso.recurso.numero});
        ultimoMesComExecucao = getUltimoMesComExecucao(execucaoAnterior);
      totalExecutado = 0;
      percorrer(recurso.cronogramasMensaisDesembolso){ cmd ->
        totalExecutado += cmd.valorMensal;
      }    
      escreverArquivo([
        in_registroAtualizado.receita.id,
        in_dadosReceita.numero,
        recurso.recurso.numero,
        in_dadosReceita.naturezaNumero,
        in_dadosReceita.organogramaNumero,
        in_dadosReceita.metaFinanceira,      
        recurso.recurso.metaFinanceira,
        '-',
        MONTHS[ultimoMesComExecucao],
        execucaoAnterior?.perce_mes_1?:0.00,
        execucaoAnterior?.perce_mes_2?:0.00,
        execucaoAnterior?.perce_mes_3?:0.00,
        execucaoAnterior?.perce_mes_4?:0.00,
        execucaoAnterior?.perce_mes_5?:0.00,
        execucaoAnterior?.perce_mes_6?:0.00,
        execucaoAnterior?.perce_mes_7?:0.00,
        execucaoAnterior?.perce_mes_8?:0.00,
        execucaoAnterior?.perce_mes_9?:0.00,
        execucaoAnterior?.perce_mes_10?:0.00,
        execucaoAnterior?.perce_mes_11?:0.00,
        execucaoAnterior?.perce_mes_12?:0.00,
        recurso.cronogramasMensaisDesembolso.valorMensal.join(';'),
        Numeros.arredonda((recurso.recurso.metaFinanceira - totalExecutado), 2)
      ]);    
    }
    // Loga Deduções
    se(in_registroAtualizado.deducoes && in_registroAtualizado.deducoes.size() > 0){
      percorrer(in_registroAtualizado.deducoes){ deducao ->
        percorrer(deducao.recursos){ recurso ->
          execucaoAnterior = (p_modo == 'RATEAR_12') ? nulo : (in_listaExecucaoAnterior.find{ ant -> ant.recursoNumero == recurso.recurso.numero});
            ultimoMesComExecucao = getUltimoMesComExecucao(execucaoAnterior);          
          totalExecutado = 0;
          percorrer(recurso.cronogramasMensaisDesembolso){ cmd ->
            totalExecutado += cmd.valorMensal;
          }    
          escreverArquivo([
            in_registroAtualizado.receita.id,
            in_dadosReceita.numero,
            recurso.recurso.numero,
            in_dadosReceita.naturezaNumero,
            in_dadosReceita.organogramaNumero,
            deducao.deducao.metaFinanceira,      
            recurso.recurso.metaFinanceira,
            deducao.deducao.descricao,
            MONTHS[ultimoMesComExecucao],
            execucaoAnterior?.perce_mes_1?:0.00,
            execucaoAnterior?.perce_mes_2?:0.00,
            execucaoAnterior?.perce_mes_3?:0.00,
            execucaoAnterior?.perce_mes_4?:0.00,
            execucaoAnterior?.perce_mes_5?:0.00,
            execucaoAnterior?.perce_mes_6?:0.00,
            execucaoAnterior?.perce_mes_7?:0.00,
            execucaoAnterior?.perce_mes_8?:0.00,
            execucaoAnterior?.perce_mes_9?:0.00,
            execucaoAnterior?.perce_mes_10?:0.00,
            execucaoAnterior?.perce_mes_11?:0.00,
            execucaoAnterior?.perce_mes_12?:0.00,
            recurso.cronogramasMensaisDesembolso.valorMensal.join(';'),
            (recurso.recurso.metaFinanceira - Numeros.arredonda(totalExecutado, 2))
          ]); 
        }  
      }
    }
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'gerarLogArquivoReceita'. $excecao";  
  }
}


gerarDadosAtualizacaoProgramacaoReceita = {
  tentar {
    // Inicia valores que serão trabalhados
    mapaExecucaoAnoAnterior = [:];
    se(p_modo.equals('ANO_ANTERIOR')){
      mapaExecucaoAnoAnterior = gerarMapaReceitaExecutada();
    }
    
    gerarCabecalhoLogReceita();
    listaDetalhamentoReceitas = getListagemReceitasLoa();      
    listaReceitasParaProgramar = getListagemProgramacaoReceitas();
    
    percorrer(listaReceitasParaProgramar){ progRec ->
      // Filtra número da receita
      se(p_filtro_numero && !p_filtro_numero.contains(progRec.receita.numero.toString())){
        continuar();
      }
      
      // Adquire dados do detalhamento da receita
      dadosReceita = listaDetalhamentoReceitas.find{rec -> rec.id == progRec.receita.id && rec.numero == progRec.receita.numero}
      se(!dadosReceita){
        continuar();
      }
            
      // Procura dados de execução do ano anterior
      listaExecucaoAnterior = buscarProgramacaoReceitaAnoAnterior(mapaExecucaoAnoAnterior, [entidadeId: Long.valueOf(p_entidade), naturezaNumero: dadosReceita.naturezaNumero]) 
      
      // Atualiza os valores do registro com base na parametrização
      dadosProgAtualizado = atualizarValoresProgramacaoReceita(progRec, listaExecucaoAnterior);   
      total_registros++;
      
      // Gera o log no arquivo csv   
      gerarLogArquivoReceita(dadosProgAtualizado, dadosReceita, listaExecucaoAnterior);
      
      // Dispara request de atualização
      se(!p_dry_run){
        updateProgReceita(dadosProgAtualizado.id, dadosProgAtualizado); 
      }
    } 
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'gerarDadosAtualizacaoProgramacaoReceita'. $excecao";  
  }
}

/****************************************************************************************************************************************************************************
PROGRAMAÇÃO DESPESA
/***************************************************************************************************************************************************************************/
gerarMapaDespesaExecutada = {
  out_mapaDespesa = [:]
  tentar {    
    criterioBalDesp = "entidade.id = $p_entidade and exercicio.ano = ${p_exercicio - 1} and tipoRegistro = 'EXECUCAO'"; 
    dadosBalDesp = Dados.contabilidade.v1
    .movimentacaoBalanceteMensalDespesa
    .busca(criterio: criterioBalDesp,
           campos: "mes, valorLiquidado, valorPago, despesa(programa(numero), acao(numero), organograma(numero), funcao(numero), subfuncao(numero), natureza(numero), numero), entidade(id), recurso(numero), valorEmpenhado")  
    percorrer (dadosBalDesp) { itemBalDesp ->
      deveDesconsiderRegistro = ((p_execucao_despesa == 'EMPENHADO' && itemBalDesp.valorEmpenhado <= 0)
      	|| (p_execucao_despesa == 'LIQUIDADO' && itemBalDesp.valorLiquidado <= 0)
        || (p_execucao_despesa == 'PAGO' && itemBalDesp.valorPago <= 0));            
      se(deveDesconsiderRegistro){
        continuar();
      }
      
      chaveDespesa = [
        entidadeId: itemBalDesp.entidade.id,
        naturezaNumero: itemBalDesp.despesa.natureza.numero,
        organogramaNumero: itemBalDesp.despesa.organograma.numero,
        programaNumero: itemBalDesp.despesa.programa.numero,
        acaoNumero: itemBalDesp.despesa.acao.numero,
        funcaoNumero: itemBalDesp.despesa.funcao.numero,
        subfuncaoNumero: itemBalDesp.despesa.subfuncao.numero,
        recursoNumero: itemBalDesp.recurso.numero 	
      ];
      se(!out_mapaDespesa[chaveDespesa]){
        out_mapaDespesa[chaveDespesa] = BASE_VALUE.clone();
      }      
      
      valorExecucao = 0;
      switch(p_execucao_despesa){
        case 'EMPENHADO': valorExecucao = itemBalDesp.valorEmpenhado; break;
        case 'LIQUIDADO': valorExecucao = itemBalDesp.valorLiquidado; break;
        case 'PAGO': valorExecucao = itemBalDesp.valorPago; break;
      }      
      
      out_mapaDespesa[chaveDespesa]."valor_mes_${itemBalDesp.mes}" += valorExecucao;
      out_mapaDespesa[chaveDespesa].valor_total += valorExecucao;
    }  
    out_mapaDespesa.each{ k, v ->
      se(out_mapaDespesa[k].valor_total > 0){
        percorrer(1..12){ mes ->
          out_mapaDespesa[k]."perce_mes_${mes}" = Numeros.arredonda((out_mapaDespesa[k]."valor_mes_${mes}" * 100 / out_mapaDespesa[k].valor_total), CASAS_DECIMAIS);
        }        
      }
    }
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'gerarMapaDespesaExecutada'. $excecao";  
  }
  retornar out_mapaDespesa;
}


getListagemDespesasLoa = {
  out_listaDespesas = [];
  tentar {
    dadosDespesas = Dados.contabilidade.v1
    .loa.despesas
    .busca(criterio: "loa.exercicio.ano = $p_exercicio and entidade.id = $p_entidade",
           campos: "programa(numero), numero, metaFinanceira, acao(numero), organograma(numero), funcao(numero), subfuncao(numero), natureza(numero)")
    percorrer (dadosDespesas) { itemDespesa ->
      out_listaDespesas << [
        id: itemDespesa.id, 
        numero: itemDespesa.numero,
        naturezaNumero: itemDespesa.natureza.numero, 
        organogramaNumero: itemDespesa.organograma.numero, 
        programaNumero: itemDespesa.programa.numero, 
        acaoNumero: itemDespesa.acao.numero, 
        funcaoNumero: itemDespesa.funcao.numero, 
        subfuncaoNumero: itemDespesa.subfuncao.numero, 
        metaFinanceira: itemDespesa.metaFinanceira
      ];
    }
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'getListagemDespesasLoa'. $excecao";  
  }
  retornar out_listaDespesas;
}


getListagemProgramacaoDespesas = {
  out_listaProgramacoes = []
  tentar {
    hasNext = true;
    limit = 20;
    offset = 0;  
    percorrer(enquanto: {hasNext}){
      resultado = SVC_PROG_DESP_LIST.GET([loa_id: getIdLoa(), limit: limit, offset: offset]);
      se(resultado.sucesso()){      
        resultadoJson = resultado.json();
        percorrer(resultadoJson.content){ itemProgramacaoReceita -> 
          out_listaProgramacoes << itemProgramacaoReceita;  
        }
        offset += limit;
        hasNext = resultadoJson.hasNext;
        //parar()
      } senao {
        hasNext = false;
      }
    }
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'getListagemProgramacaoDespesas'. $excecao";  
  }
  retornar out_listaProgramacoes;
}


buscarProgramacaoDespesaAnoAnterior = { in_mapaDespesa, in_dadosProcurar ->
  out_despesasEncontradas = [];
  tentar {
    in_mapaDespesa.each{ k, v ->
      ehEquivalente = (
        k.naturezaNumero == in_dadosProcurar.naturezaNumero
        && k.organogramaNumero == in_dadosProcurar.organogramaNumero
        && k.programaNumero == in_dadosProcurar.programaNumero
        && k.acaoNumero == in_dadosProcurar.acaoNumero
        && k.funcaoNumero == in_dadosProcurar.funcaoNumero
        && k.subfuncaoNumero == in_dadosProcurar.subfuncaoNumero);       
      se(ehEquivalente){
        out_despesasEncontradas << (k << v);    
      }  
    }
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'buscarProgramacaoDespesaAnoAnterior'. $excecao";  
  }
  return out_despesasEncontradas;
}


atualizarValoresProgramacaoDespesa = { in_dadosProgramacao, in_listaExecucaoAnterior ->
  out_dadosProgramacao = in_dadosProgramacao;
  tentar {
    // Execução
    execucaoAnterior = nulo;  
    out_dadosProgramacao.recursos.each { recursoProgramacao ->
      execucaoAnterior = (p_modo == 'RATEAR_12') ? nulo : (in_listaExecucaoAnterior.find{ ant -> ant.recursoNumero == recursoProgramacao.numero});
        se(p_modo == 'RATEAR_12' || p_config_1 == 'RATEAR' || execucaoAnterior != nulo){
          ultimoMesComExecucao = getUltimoMesComExecucao(execucaoAnterior);
          valorRecursoAcumulado = 0.00;    
          recursoProgramacao.cronogramasMensaisDesembolso
          .sort{ rec -> MONTHS[rec.mes]}
          .each{ cronogramaRecurso ->
            valorPrevisaoMes = getValorProgramacaoMes(cronogramaRecurso, valorRecursoAcumulado, execucaoAnterior, recursoProgramacao.metaFinanceira, ultimoMesComExecucao);
            cronogramaRecurso.valorMensal = valorPrevisaoMes;      
            valorRecursoAcumulado += valorPrevisaoMes;
          }    
        }
    }
    // Dedução
    out_dadosProgramacao.deducoes.each { deducoesProgramacao ->
      imprimir "deducoesProgramacao: $deducoesProgramacao"
    }
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'atualizarValoresProgramacaoDespesa'. $excecao";  
  }
  retornar out_dadosProgramacao;
}


gerarCabecalhoLogDespesa = {
  escreverArquivo([
    'despesa_id', 'despesa_numero', 'recurso', 'natureza', 'organograma', 'programa', 'acao', 'funcao', 'subfuncao', 'meta_despesa', 'meta_recurso', 'deducao',
    'mes_ultima_exec', 'exec_mes_1_%', 'exec_mes_2_%', 'exec_mes_3_%', 'exec_mes_4_%', 'exec_mes_5_%', 'exec_mes_6_%', 
    'exec_mes_7_%', 'exec_mes_8_%', 'exec_mes_9_%', 'exec_mes_10_%', 'exec_mes_11_%', 'exec_mes_12_%', 'valor_calc_mes_1', 
    'valor_calc_mes_2', 'valor_calc_mes_3', 'valor_calc_mes_4', 'valor_calc_mes_5', 'valor_calc_mes_6', 'valor_calc_mes_7', 
    'valor_calc_mes_8', 'valor_calc_mes_9', 'valor_calc_mes_10', 'valor_calc_mes_11', 'valor_calc_mes_12', 'diff_meta_calculado' 
  ]);
}


gerarLogArquivoDespesa = { in_registroAtualizado, in_dadosDespesa, in_listaExecucaoAnterior ->  
  tentar {
    // Loga execuçao
    percorrer(in_registroAtualizado.recursos){ recurso ->
      execucaoAnterior = (p_modo == 'RATEAR_12') ? nulo : (in_listaExecucaoAnterior.find{ ant -> ant.recursoNumero == recurso.numero});
      ultimoMesComExecucao = getUltimoMesComExecucao(execucaoAnterior);
      totalExecutado = 0;
      percorrer(recurso.cronogramasMensaisDesembolso){ cmd ->
        totalExecutado += cmd.valorMensal;
      }    
      escreverArquivo([
        in_registroAtualizado.id,
        in_registroAtualizado.numero,
        recurso.numero,
        in_dadosDespesa.naturezaNumero,
        in_dadosDespesa.organogramaNumero,
        in_dadosDespesa.programaNumero,
        in_dadosDespesa.acaoNumero,
        in_dadosDespesa.funcaoNumero,
        in_dadosDespesa.subfuncaoNumero,        
        in_dadosDespesa.metaFinanceira,      
        recurso.metaFinanceira,
        '-',
        MONTHS[ultimoMesComExecucao],
        execucaoAnterior?.perce_mes_1?:0.00,
        execucaoAnterior?.perce_mes_2?:0.00,
        execucaoAnterior?.perce_mes_3?:0.00,
        execucaoAnterior?.perce_mes_4?:0.00,
        execucaoAnterior?.perce_mes_5?:0.00,
        execucaoAnterior?.perce_mes_6?:0.00,
        execucaoAnterior?.perce_mes_7?:0.00,
        execucaoAnterior?.perce_mes_8?:0.00,
        execucaoAnterior?.perce_mes_9?:0.00,
        execucaoAnterior?.perce_mes_10?:0.00,
        execucaoAnterior?.perce_mes_11?:0.00,
        execucaoAnterior?.perce_mes_12?:0.00,
        recurso.cronogramasMensaisDesembolso.valorMensal.join(';'),
        Numeros.arredonda((recurso.metaFinanceira - totalExecutado), 2)
      ]);    
    }
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'gerarLogArquivoDespesa'. $excecao";  
  }
}


updateProgDespesa = { in_idProg, in_payload ->
  tentar {
    resultado = SVC_PROG_DESP.PUT(in_payload, Http.JSON, [loa_id: getIdLoa(), id: in_idProg]);
    se(resultado.sucesso()){
      out_resultado = resultado.json();
    } senao {
      imprimir resultado.conteudo()  
    }
  } tratar {
    total_erros++;
    imprimir "Falha na execução da função 'updateProgReceita'. $excecao";
  }
}


gerarDadosAtualizacaoProgramacaoDespesa = {
  tentar {
    // Inicia valores que serão trabalhados
    mapaExecucaoAnoAnterior = [:];
    se(p_modo.equals('ANO_ANTERIOR')){
      mapaExecucaoAnoAnterior = gerarMapaDespesaExecutada();
    }
    gerarCabecalhoLogDespesa(); // TODO: Fazer após gerar os valores
    listaDetalhamentoDespesas = getListagemDespesasLoa();     
    listaDespesasParaProgramar = getListagemProgramacaoDespesas();
    
    percorrer(listaDespesasParaProgramar){ progDesp ->
      // Filtra número da receita
      se(p_filtro_numero && !p_filtro_numero.contains(progDesp.numero.toString())){
        continuar();
      }   
      
      // Adquire dados do detalhamento da receita, se não encontrar, é porque a programação da despesa é de outra entidade
      dadosDespesa = listaDetalhamentoDespesas.find{desp -> desp.id == progDesp.id && desp.numero == progDesp.numero}
      se(!dadosDespesa){
        continuar()
      }
      
      // Procura dados de execução do ano anterior
      configuracaoDespesa = [
        naturezaNumero: dadosDespesa.naturezaNumero, 
        organogramaNumero: dadosDespesa.organogramaNumero, 
        programaNumero: dadosDespesa.programaNumero, 
        acaoNumero: dadosDespesa.acaoNumero, 
        funcaoNumero: dadosDespesa.funcaoNumero, 
        subfuncaoNumero: dadosDespesa.subfuncaoNumero
      ];
      listaExecucaoAnterior = buscarProgramacaoDespesaAnoAnterior(mapaExecucaoAnoAnterior, configuracaoDespesa);

      // Atualiza os valores do registro com base na parametrização
      dadosProgAtualizado = atualizarValoresProgramacaoDespesa(progDesp, listaExecucaoAnterior);

      // Gera o log no arquivo csv   
      gerarLogArquivoDespesa(dadosProgAtualizado, dadosDespesa, listaExecucaoAnterior);
      
      // Dispara request de atualização
      se(!p_dry_run){
        updateProgDespesa(dadosProgAtualizado.id, dadosProgAtualizado); 
      }      
      total_registros++;
    }     
  } tratar {
    total_erros++;
    imprimir "Falha ao executar função 'gerarDadosAtualizacaoProgramacaoDespesa'. $excecao";  
  }
}

/****************************************************************************************************************************************************************************
FLUXO EXECUÇÃO
/***************************************************************************************************************************************************************************/
iniciar = {
  se(p_tipo.equals('RECEITA')){
    gerarDadosAtualizacaoProgramacaoReceita();
  }
  
  se(p_tipo.equals('DESPESA')){
    gerarDadosAtualizacaoProgramacaoDespesa();
  }
  
  Resultado.arquivo(arquivo);
  imprimir "Execução finalizada com sucesso. [Programações geradas: $total_registros, Erros: $total_erros]"  
}

iniciar();
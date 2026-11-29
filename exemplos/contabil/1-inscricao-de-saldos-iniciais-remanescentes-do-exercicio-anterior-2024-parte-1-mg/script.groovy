try{

  // importação dos componentes que serão utilizados para geração das fases e arquivos..
  JSONutil = importar 'bth.contabil.utilitarios.escrever.json'
  ArquivoUtil = importar 'bth.contabil.encerramentoinicio.gerar.arquivo'
  EncerramentoUtil = importar 'bth.contabil.utilitarios.encerramento.inicio'
  def configuracoesUtil = importar 'bth.contabil.utilitarios.config.contabeis2024'

  def entidade = parametros.entidade.valor;
  def naturezaJuridica = Dados.suite.licenciamento.v1.entidades.busca(campos: "natureza(id)", criterio: "id = $entidade", primeiro: true)?.natureza?.id?:"";
  def isRPPS = Dados.suite.licenciamento.v1.entidades.busca(criterio: "id = $entidade", campos: "rpps", primeiro: true)?.rpps?:false;
  def exercicio = parametros.exercicio.valor;
  def exercicioAnt = (exercicio - 1);
  def dataInicial = Datas.data(exercicioAnt,1,1).formatar('yyyy-MM-dd');
  def dataFinal = Datas.data(exercicioAnt,12,31).formatar('yyyy-MM-dd');
  def protocolo = contextoExecucao.idProtocolo;
  def idFase = parametros.idFase.valor;
  def codigoLancamento = 1;

  def idPlanoContas = EncerramentoUtil.getPlanoContas(entidade,exercicio);
  def idPlanoContasAnt = EncerramentoUtil.getPlanoContas(entidade,exercicioAnt);
  def mapRelacRecursos = EncerramentoUtil.getRelacRecursos([exercicio: exercicio]);
  def mapaRelacionamentoContas = EncerramentoUtil.getRelacConta(exercicio,entidade,idPlanoContas);
  def newMapRelacContaCorrente = EncerramentoUtil.getContasRelacContaCorrente([idPlanoContas: idPlanoContas, entidade: entidade, exercicio: exercicio]);
  def gbContaCorrenteComponente = EncerramentoUtil.contasCorrentesComponentes([idPlanoContas: idPlanoContas, entidade: entidade, exercicio: exercicio]);

  def contasCorrentesLotes = configuracoesUtil.getConfiguracoesContabeis();
  def relacionamentosContasCorrentesSICONFI = configuracoesUtil.getRelacionamentosContasCorrentesSICONFI;
  def relacionamentosContasCorrentesESFINGE = configuracoesUtil.getRelacionamentosContasCorrentesESFINGE;
  def relacionamentosContasCorrentesGERENCIAL = configuracoesUtil.getRelacionamentosContasCorrentesGERENCIAL;
  def relacionamentosContasCorrentesSICOM = configuracoesUtil.getRelacionamentosContasCorrentesSICOM;
  def contaAddContaCorrente = configuracoesUtil.contaAddContaCorrente;

  def isRelacionamentoRecursoSICONFI = relacionamentosContasCorrentesSICONFI().getRelacionamentoRecursoSICONFI(mapRelacRecursos,0,4);

  def listContasDescartadas = [];
  def contasSemRelacionamento = [];

  def getFilterContas = { param ->
    criterioContas = ""
    for(i in param){
      criterioContas += (criterioContas == "") ? "(" : " or "
      criterioContas += " conta.mascara like '$i*'"
    }
    criterioContas += (criterioContas == "") ? criterioContas : ")"
    return criterioContas
  }

  // aqui teremos as mascaras que serão exceção na rotina de saldo incial, por exemplo, vamos levar todas as contas do grupo 8 exceto as que estiverem dentro dessa função.
  def desconsideraContasContabeisSaldosIniciais = { param ->
    switch(param) {
      case {it =~ /^8525.*|^8526.*/}: return true; break;
      case {it =~ /^82114.*|^83221.*|^83222.*/}: return true; break;
      case {it =~ /^8312101.*|^8313101.*|^8312102.*|^8313102.*|^8312103.*|^8313103.*|^8312201.*|^8313201.*|^8324101.*|^8324102.*/}: return true; break;
      case {it =~ /^8325101.*|^8325102.*|^8324201.*|^8324202.*|^8325201.*|^8325202.*|^8912103.*|^8912106.*|^8912202.*/}: return true; break;
      case {it =~ /^811110102.*|^811110104.*|^811110106.*|^811110108.*|^811110110.*|^811110112.*|^811110114.*|^811110116.*|^811110199.*|^811110202.*/}: return true; break;
      case {it =~ /^811110204.*|^811110206.*|^811110208.*|^811110210.*|^811110212.*|^811110214.*|^811110216.*|^811110299.*|^811110302.*|^811110304.*/}: return true; break;
      case {it =~ /^811110306.*|^811110399.*|^811110402.*|^811110404.*|^811110406.*|^811110499.*|^811120102.*|^811120104.*|^811120106.*|^811120108.*/}: return true; break;
      case {it =~ /^811120110.*|^811120112.*|^811120114.*|^811120116.*|^811120199.*|^811120202.*|^811120204.*|^811120206.*|^811120208.*|^811120210.*/}: return true; break;
      case {it =~ /^811120212.*|^811120214.*|^811120216.*|^811120299.*|^811120302.*|^811120304.*|^811120306.*|^811120399.*|^811120402.*|^811120404.*/}: return true; break;
      case {it =~ /^811120406.*|^811120499.*|^811130102.*|^811130104.*|^811130106.*|^811130108.*|^811130110.*|^811130112.*|^811130114.*|^811130116.*/}: return true; break;
      case {it =~ /^811130199.*|^811130202.*|^811130204.*|^811130206.*|^811130208.*|^811130210.*|^811130212.*|^811130214.*|^811130216.*|^811130299.*/}: return true; break;
      case {it =~ /^811130302.*|^811130304.*|^811130306.*|^811130399.*|^811130402.*|^811130404.*|^811130406.*|^811130499.*|^811140102.*|^811140104.*/}: return true; break;
      case {it =~ /^811140106.*|^811140108.*|^811140110.*|^811140112.*|^811140114.*|^811140116.*|^811140199.*|^811140202.*|^811140204.*|^811140206.*/}: return true; break;
      case {it =~ /^811140208.*|^811140210.*|^811140212.*|^811140214.*|^811140216.*|^811140299.*|^811140302.*|^811140304.*|^811140306.*|^811140399.*/}: return true; break;
      case {it =~ /^811140402.*|^811140404.*|^811140406.*|^811140499.*|^811150102.*|^811150104.*|^811150106.*|^811150108.*|^811150110.*|^811150112.*/}: return true; break;
      case {it =~ /^811150114.*|^811150116.*|^811150199.*|^811150202.*|^811150204.*|^811150206.*|^811150208.*|^811150210.*|^811150212.*|^811150214.*/}: return true; break;
      case {it =~ /^811150216.*|^811150299.*|^811150302.*|^811150304.*|^811150306.*|^811150399.*|^811150402.*|^811150404.*|^811150406.*|^811150499.*/}: return true; break;
      case {it =~ /^811210104.*|^811210108.*|^811210109.*|^811210110.*|^811210112.*|^811210204.*|^811210208.*|^811210209.*|^811210210.*|^811219904.*/}: return true; break;
      case {it =~ /^811219908.*|^811219909.*|^811219910.*|^811310102.*|^811310202.*|^811310302.*|^811310402.*|^811310502.*|^811310803.*|^811319903.*/}: return true; break;
      case {it =~ /^812110103.*|^812110106.*|^812110109.*|^812110112.*|^812110115.*|^812110118.*|^812110123.*|^812110121.*|^812110203.*|^812110206.*/}: return true; break;
      case {it =~ /^812110209.*|^812110212.*|^812110215.*|^812110218.*|^812110221.*|^812110303.*|^812110306.*|^812110309.*|^812110312.*|^812110403.*/}: return true; break;
      case {it =~ /^812110406.*|^812110409.*|^812110412.*|^812120103.*|^812120106.*|^812120109.*|^812120112.*|^812120115.*|^812120118.*|^812120123.*/}: return true; break;
      case {it =~ /^812120121.*|^812120203.*|^812120206.*|^812120209.*|^812120212.*|^812120215.*|^812120218.*|^812120221.*|^812120303.*|^812120306.*/}: return true; break;
      case {it =~ /^812120309.*|^812120312.*|^812120403.*|^812120406.*|^812120409.*|^812120412.*|^812130103.*|^812130106.*|^812130109.*|^812130112.*/}: return true; break;
      case {it =~ /^812130115.*|^812130118.*|^812130123.*|^812130121.*|^812130203.*|^812130206.*|^812130209.*|^812130212.*|^812130215.*|^812130218.*/}: return true; break;
      case {it =~ /^812130221.*|^812130303.*|^812130306.*|^812130309.*|^812130312.*|^812130403.*|^812130406.*|^812130409.*|^812130412.*|^812140103.*/}: return true; break;
      case {it =~ /^812140106.*|^812140109.*|^812140112.*|^812140115.*|^812140118.*|^812140123.*|^812140121.*|^812140203.*|^812140206.*|^812140209.*/}: return true; break;
      case {it =~ /^812140212.*|^812140215.*|^812140218.*|^812140221.*|^812140303.*|^812140306.*|^812140309.*|^812140312.*|^812140403.*|^812140406.*/}: return true; break;
      case {it =~ /^812140409.*|^812140412.*|^812150103.*|^812150106.*|^812150109.*|^812150112.*|^812150115.*|^812150118.*|^812150123.*|^812150121.*/}: return true; break;
      case {it =~ /^812150203.*|^812150206.*|^812150209.*|^812150212.*|^812150215.*|^812150218.*|^812150221.*|^812150303.*|^812150306.*|^812150309.*/}: return true; break;
      case {it =~ /^812150312.*|^812150403.*|^812150406.*|^812150409.*|^812150412.*|^812210104.*|^812210108.*|^812210109.*|^812210110.*|^812210112.*/}: return true; break;
      case {it =~ /^812210204.*|^812210208.*|^812210209.*|^812210210.*|^812219904.*|^812219908.*|^812219909.*|^812219910.*|^812310102.*|^812310202.*/}: return true; break;
      case {it =~ /^812310302.*|^812310402.*|^812310502.*|^812310602.*|^812310702.*|^812310802.*|^812310804.*|^812310806.*|^812310903.*|^812319903.*/}: return true; break;
      default: return false; break;
    }
  }

  def ajustesContasCorrentesSaldoInicial = { param, mascara = null, addCC = false, relac = null ->
    //TODO: comando addAll faz tudo isso automatico sem precisar de todos essas funções criadas aqui embaixo.
    reordenacaoComponentes = { params ->
      reordena = { p ->
        params.put('novoContaCorrente', [])
        if(p.posicao == params.contaCorrente.posicao.min()){
          params.novoContaCorrente.add(p)
          params.contaCorrente.eachWithIndex{ el, idx ->
            list = el.clone()
            list['posicao'] += 1
            params.novoContaCorrente.add(list)
          }
          params.put('contaCorrente', params.novoContaCorrente)
          // objContaCorrente = params.novoContaCorrente
        }else if(params.contaCorrente.posicao.max() < p.posicao){
          params.contaCorrente.add(p)
          // objContaCorrente = params.contaCorrente
        }else{
          params.contaCorrente.findAll{it.posicao < p.posicao}.each{params.novoContaCorrente.add(it)}
          params.novoContaCorrente.add(p)
          params.contaCorrente.findAll{it.posicao >= p.posicao}.eachWithIndex{ el, idx ->
            list = el.clone()
            list['posicao'] += 1
            params.novoContaCorrente.add(list)
          }
          params.put('contaCorrente', params.novoContaCorrente)
        }
      }

      for(alt in params.alteracoes.sort{it.posicao}){
        reordena(alt)
      }

      return params.contaCorrente
    }

    atualizaComponentes = { params ->
      for(it in params.atualizacoes){
        if(it.index == -1) {
          continue; // ? sem indice correto agente passar para a próxima atualização
        }
        params.contaCorrente[it.index].put('propriedade',it.propriedade)
        params.contaCorrente[it.index].put('valor',it.valor)
      }
    }

    def objContaCorrente = param.componentes.sort{it.posicao}
                                            .collect{["posicao": it.posicao,
                                                      "propriedade": it.propriedade,
                                                      "valor": it.valor]}

    //* Sequencia da rotina de ajustes de contas correntes
    //* 1 - verifica as contas que devem ser desconsideradas a geração de contas correntes do siconfi
    //* 2 - verifica as contas que tiveram troca de conta corrente e reajusta o conta corrente
    //* 3 - verifica os ajustes que os contas correntes tiveram e ajusta a reodenação e adição de componentes, além de ajustes no conteudo dos componentes com base em de x para de negócio.

    if(param.lote == contasCorrentesLotes["SICONFI"].lote){ // SICONFI
      if(relacionamentosContasCorrentesSICONFI().contasDescarteContaCorrente(mascara)){
        return [abort: true]
      }else if(param.descricao in [contasCorrentesLotes[param.lote].contasCorrentes['4-Financeiro por fonte'],
                                   contasCorrentesLotes[param.lote].contasCorrentes['5-Fonte de recursos'],
                                   contasCorrentesLotes[param.lote].contasCorrentes['8-Financeiro por fonte mais dívida consolidada'],
                                   contasCorrentesLotes[param.lote].contasCorrentes['9-Restos a Pagar']]) {
        index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes["Fonte/Destinação"] }
        if(index == -1){ return objContaCorrente } //? se ele não achar o componente que está sendo pedido ele simplesmente retorna o conta corrente atual, sem alteração nenhuma.
        if(addCC){
          atualizaComponentes("contaCorrente": objContaCorrente,
                              "atualizacoes": [
                                ["index": index,
                                 "propriedade": objContaCorrente[index].propriedade,
                                 "valor": relacionamentosContasCorrentesSICONFI().getRecursoRelacionadoSICONFI(mapRelacRecursos,relac,0,4) ] ] )
        }else{
          atualizaComponentes("contaCorrente": objContaCorrente,
                              "atualizacoes": [
                                ["index": index,
                                 "propriedade": objContaCorrente[index].propriedade,
                                 "valor": relacionamentosContasCorrentesSICONFI().getRecursoRelacionadoSICONFI(mapRelacRecursos,objContaCorrente[index].valor,0,4)]])
        }
        return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente]
      }
      return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
    }else if(param.lote == contasCorrentesLotes["Gerencial"].lote){ // Gerencial
      if(param.descricao == contasCorrentesLotes[param.lote].contasCorrentes["Destinação de recurso"]){
        index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes["Núm. recurso"] }
        if(index == -1 ){ return objContaCorrente }
        atualizaComponentes("contaCorrente": objContaCorrente,
                            "atualizacoes": [
                              ["index": index,
                               "propriedade": contasCorrentesLotes[param.lote].componentes["Núm. recurso"],
                               "valor": relacionamentosContasCorrentesGERENCIAL().getRecursoRelacionado(mapRelacRecursos,objContaCorrente[index].valor)]])
      }
      return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
    }else{
      return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
    }

    //* @CON-90161, Req 1.2: Removidas as regras de transformação de CC para 2024.
    //* OBS: A fim de facilitar manutenções futuras, as regras de transformação criadas para 2023 por meio da CON-73576 e CON-77917, foram apenas comentadas.
    //   if(param.lote == contasCorrentesLotes["SICONFI"].lote){ // SICONFI
    //     if(relacionamentosContasCorrentesSICONFI().contasDescarteContaCorrente(mascara)){
    //       return [abort: true]
    //     }else if(mascara =~ /^113620101.*/){
    //       if(param.descricao == contasCorrentesLotes[param.lote].contasCorrentes["4-Financeiro por fonte"]){
    //         index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes['Atributo'] }
    //         if(index == -1){ return objContaCorrente} //? se ele não achar o componente que está sendo pedido ele simplesmente retorna o conta corrente atual, sem alteração nenhuma.
    //         atualizaComponentes("contaCorrente": objContaCorrente,
    //                             "atualizacoes": [
    //                               ["index": index,
    //                                "propriedade": contasCorrentesLotes[param.lote].componentes["Atributo"],
    //                                "valor": objContaCorrente[index].valor ]])
    //         return ["lote": param.lote, "descricao": contasCorrentesLotes['SICONFI'].contasCorrentes["2-Atributos do Superávit Financeiro"], "componentes": objContaCorrente.findAll{ it.propriedade == contasCorrentesLotes[param.lote].componentes['Atributo'] }]
    //       }
    //     }else if(param.descricao == contasCorrentesLotes[param.lote].contasCorrentes['9-Restos a Pagar']){
    //       index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes["ND-Natureza de despesa"]}
    //       if(index == -1){ return objContaCorrente } //? se ele não achar o componente que está sendo pedido ele simplesmente retorna o conta corrente atual, sem alteração nenhuma.
    //       atualizaComponentes("contaCorrente": objContaCorrente,
    //                           "atualizacoes": [
    //                             ["index": index,
    //                              "propriedade": objContaCorrente[index].propriedade,
    //                              "valor": relacionamentosContasCorrentesSICONFI().getNaturezaDespesa(objContaCorrente[index].valor) ]])
    //       return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente]
    //     }else if(param.descricao in [contasCorrentesLotes[param.lote].contasCorrentes["4-Financeiro por fonte"],
    //                                  contasCorrentesLotes[param.lote].contasCorrentes["6-Célula da Receita"],
    //                                  contasCorrentesLotes[param.lote].contasCorrentes["7-Célula da Despesa"],
    //                                  contasCorrentesLotes[param.lote].contasCorrentes["9-Restos a Pagar"]]){
    //       index = objContaCorrente.findIndexOf{ it.propriedade == "CO-Código Exec. Orçamentária" }
    //       if(index == -1){ return objContaCorrente }
    //       atualizaComponentes("contaCorrente": objContaCorrente,
    //                           "atualizacoes": [
    //                             ["index": index,
    //                              "propriedade": objContaCorrente[index].propriedade,
    //                              "valor": relacionamentosContasCorrentesSICONFI().codigoExecucaoOrcamentaria(objContaCorrente[index].valor,isRPPS) ]])
    //       return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
    //     }else if(param.descricao == contasCorrentesLotes[param.lote].contasCorrentes["5-Fonte de recursos"]){
    //       index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes['Fonte/Destinação'] }
    //       indexCO = objContaCorrente.findIndexOf{ it.propriedade in [contasCorrentesLotes[param.lote].componentes['CO-Código Exec. Orçamentária'],
    //                                                                  contasCorrentesLotes[param.lote].componentes['CO-Codigo Exec. Orcamentaria']] }
    //       if(!addCC){
    //         atualizaComponentes("contaCorrente": objContaCorrente,
    //                             "atualizacoes": [
    //                               ["index": indexCO,
    //                                "propriedade": objContaCorrente[indexCO].propriedade,
    //                                "valor": relacionamentosContasCorrentesSICONFI().codigoExecucaoOrcamentaria(objContaCorrente[indexCO].valor,isRPPS) ]])
    //         return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
    //       }else{
    //         if(index == -1){ return objContaCorrente} //? se ele não achar o componente que está sendo pedido ele simplesmente retorna o conta corrente atual, sem alteração nenhuma.
    //         atualizaComponentes("contaCorrente": objContaCorrente,
    //                             "atualizacoes": [
    //                               ["index": index,
    //                                "propriedade": objContaCorrente[index].propriedade,
    //                                "valor": relacionamentosContasCorrentesSICONFI().getRecursoRelacionado(mapRelacRecursos, objContaCorrente[index].valor, 0, 4) ],
    //                               ["index": indexCO,
    //                                "propriedade": objContaCorrente[indexCO].propriedade,
    //                                "valor": relacionamentosContasCorrentesSICONFI().codigoExecucaoOrcamentariaByRecurso(relacionamentosContasCorrentesSICONFI().getRecursoRelacionado(mapRelacRecursos, objContaCorrente[index].valor, 7, 11)) ]])
    //         return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente]
    //       }
    //     }else{
    //       return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
    //     }
    //   }else if(param.lote == contasCorrentesLotes["e-Sfinge"].lote){ // e-Sfinge
    //     if(param.descricao in [contasCorrentesLotes[param.lote].contasCorrentes["2-Destinação de Recursos"],
    //                            contasCorrentesLotes[param.lote].contasCorrentes["3-Célula da Despesa"],
    //                            contasCorrentesLotes[param.lote].contasCorrentes["5-Conta Bancária+FR"],
    //                            contasCorrentesLotes[param.lote].contasCorrentes["13-Consórcios"],
    //                            contasCorrentesLotes[param.lote].contasCorrentes["18-Credor+FR"],
    //                            contasCorrentesLotes[param.lote].contasCorrentes["19-Despesas Executadas sem Prévio Empenho"]]){
    //       index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes["Destinação de recurso"] }
    //       if(index == -1 ){ return objContaCorrente }
    //       atualizaComponentes("contaCorrente": objContaCorrente,
    //                           "atualizacoes": [
    //                             ["index": index,
    //                              "propriedade": contasCorrentesLotes[param.lote].componentes["Destinação de recurso"],
    //                              "valor": relacionamentosContasCorrentesESFINGE().fonteRecurso(objContaCorrente[index].valor,naturezaJuridica) ]])
    //       return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente]
    //     }else if(param.descricao in [contasCorrentesLotes[param.lote].contasCorrentes["1-Célula da Receita"],
    //                                  contasCorrentesLotes[param.lote].contasCorrentes["9-Especificação da Unidade Gestora"]]){
    //       index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes["Fonte de recurso"] }
    //       if(index == -1 ){ return objContaCorrente }
    //       atualizaComponentes("contaCorrente": objContaCorrente,
    //                           "atualizacoes": [
    //                             ["index": index,
    //                              "propriedade": contasCorrentesLotes[param.lote].componentes["Fonte de recurso"],
    //                              "valor": relacionamentosContasCorrentesESFINGE().fonteRecurso(objContaCorrente[index].valor,naturezaJuridica) ]])
    //       return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente]
    //     }else{
    //       return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente]
    //     }
    //   }else if(param.lote == contasCorrentesLotes["Gerencial"].lote){ // Gerencial
    //     if(param.descricao == contasCorrentesLotes[param.lote].contasCorrentes["Destinação de recurso"]){
    //       index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes["Núm. recurso"] }
    //       if(index == -1 ){ return objContaCorrente }
    //       atualizaComponentes("contaCorrente": objContaCorrente,
    //                           "atualizacoes": [
    //                             ["index": index,
    //                              "propriedade": contasCorrentesLotes[param.lote].componentes["Núm. recurso"],
    //                              "valor": relacionamentosContasCorrentesGERENCIAL().getRecursoRelacionado(mapRelacRecursos,objContaCorrente[index].valor) ]])
    //     }
    //     return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
    //   }else if(param.lote == contasCorrentesLotes["SICOM"].lote){ // SICOM
    //      if(param.descricao in ['11 - Célula da Depesa','11-Célula da Despesa - Fixação','11 - Célula da Receita - Execução',
    //                             '12 - Célula da Receita','12 - Célula da Receita - Previsão','12-Célula da Receita - Previsão',
    //                             '14 - Restos a Pagar','14-Restos a Pagar',
    //                             '16 - Controle por Fonte de Recursos e Atributo SF','16-Controle por Fonte de Recursos e Atributo SF',
    //                             '17 - Cont Fonte Rec. Atributo SF e Cta Bancaria','17-Controle por FR, Atributo SF e Conta Bancária',
    //                             '18 - Controle por Fonte de Recursos','18-Controle por Fonte de Recursos',
    //                             '20 - Cont Cons Clas Funcao, Nat. Despesa e Fonte','20-Controle por Consórcio',
    //                             '21 - Ident Consorcio e Fonte de Recursos','21-Identificação do Consórcio e Fonte de Recurso',
    //                             '27 - Orgao, Unidade, Cont Fonte e Atrib. SF','27-Órgão, Unidade, Controle por Fonte de Recursos',
    //                             '28-Conta Bancária e Controle por Fonte de Recursos','28 - Cta Bancaria e Cont Fonte de Recursos',
    //                             '29-Controle FR Atributo SF e Dívida Consolidada','29-Ctrle Fonte Atrib SF e Div Consol',
    //                             '30-Celula da Despesa - Execução','30-Célula da Despesa - Execução',
    //                             '31 - Célula da Receita - Execução','31 - Célula da Receita (Execução)','31-Célula da Receita - Execução',
    //                             '94-Restos a pagar','14 - Restos a pagar (SICOM)','20 - Cont Cons Clas Funcao, Nat. Despesa e Fonte (SICOM)',
    //                             '16 - Controle por Fonte de Recursos e Atributo SF (SICOM)','17 - Cont Fonte Rec. Atributo SF e Cta Bancaria (SICOM)']){
    //        idxFonteDestinacao = objContaCorrente.findIndexOf{ it.propriedade in ["Fonte/Destinacao (SICOM)","Fonte/Destinação"] }
    //        idxNumRecurso = objContaCorrente.findIndexOf{ it.propriedade in ["Núm. recurso"] }
    //        def existsCO = (gbContaCorrenteComponente[param.lote][param.descricao]?:[]).find{ it.descricao == "CO-Código Exec.Orc (SICOM)" }
    //  
    //        //! revenda solução
    //        if(existsCO){
    //          if(param.descricao =~ /^14 - Restos a [Pp]agar|^20 - Cont Cons Clas Funcao, Nat. Despesa e Fonte/){
    //             newRecurso = "0${objContaCorrente[idxFonteDestinacao].valor}00000"
    //             coSICOM = (mapRelacRecursos[newRecurso]?.numero) ? mapRelacRecursos[newRecurso]?.numero.subTexto(7,4) : "0000"
    //             objContaCorrente = reordenacaoComponentes("contaCorrente": objContaCorrente,
    //                                                       "alteracoes": [
    //                                                          ["posicao": existsCO.posicao,
    //                                                           "propriedade": existsCO.descricao,
    //                                                           "valor": coSICOM ]])
    //          }else if(param.descricao =~ /^16 - Controle por Fonte de Recursos e Atributo SF|^17 - Cont Fonte Rec. Atributo SF e Cta Bancaria/){
    //            newRecurso = "0${objContaCorrente[idxFonteDestinacao].valor}00000"
    //            coSICOM = (mapRelacRecursos[newRecurso]?.numero) ? mapRelacRecursos[newRecurso]?.numero.subTexto(7,4) : "0000"
    //            coSICOM = coSICOM in ['3110','3120','3210','3220','7000','7001'] ? coSICOM : '0000'
    //            objContaCorrente = reordenacaoComponentes("contaCorrente": objContaCorrente,
    //                                                      "alteracoes": [
    //                                                         ["posicao": existsCO.posicao,
    //                                                          "propriedade": existsCO.descricao,
    //                                                          "valor": coSICOM ]])
    //          }else{}
    //        }
    //
    //        idxFonteDestinacao = objContaCorrente.findIndexOf{ it.propriedade in ["Fonte/Destinacao (SICOM)","Fonte/Destinação"] }
    //        idxNumRecurso = objContaCorrente.findIndexOf{ it.propriedade in ["Núm. recurso"] }
    //        if(idxFonteDestinacao > -1){
    //          atualizaComponentes("contaCorrente": objContaCorrente,
    //                              "atualizacoes": [
    //                                ["index": idxFonteDestinacao,
    //                                 "propriedade": objContaCorrente[idxFonteDestinacao].propriedade,
    //                                 "valor": relacionamentosContasCorrentesSICOM().getRecursoRelacionado(mapRelacRecursos,objContaCorrente[idxFonteDestinacao].valor) ]])
    //        }
    //        if(idxNumRecurso > -1){
    //          atualizaComponentes("contaCorrente": objContaCorrente,
    //                              "atualizacoes": [
    //                                ["index": idxNumRecurso,
    //                                 "propriedade": objContaCorrente[idxNumRecurso].propriedade,
    //                                 "valor": relacionamentosContasCorrentesGERENCIAL().getRecursoRelacionado(mapRelacRecursos,objContaCorrente[idxNumRecurso].valor) ]])
    //        }
    //      return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
    //    }else{
    //      return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
    //    }
    //  }else{
    //    return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
    //  }
  }


  def newMapLancto = [:] // mapa que irá armazenar os lancamentos de saldo inicial
  def newMapItens = [:] // map dos itens do lancamento
  def final mascaras = ['1','2','51','5312','5313','5316','5317','5322','5326','5327','61','6311','6312','6315','6316','6317','6321','6326','6327','7','8'] // inicio das mascara analiticas que transferem saldo
  def final historicoLancamento = "Início de exercício: inscrição de saldos iniciais remanescentes do exercício anterior."

  newMapLancto[codigoLancamento] = [
    codigoLancamento: codigoLancamento,
    historico: historicoLancamento
  ]

  def criterioFonte = "conta.tipo = 'A' and "
  criterioFonte += getFilterContas(mascaras)
  // criterioFonte += getFilterContas(["1111119000100000001"])

  def mapPlanoContas = EncerramentoUtil.getContasContabeis([exercicio: exercicio, entidade: entidade ]) // busca o plano de contas para o exercicio novo..

  def param = [ exercicio: (exercicio-1),
                entidadeId: entidade,
                configuracaoPlanoContasId: idPlanoContasAnt,
                dataInicial: "$exercicioAnt-01-01",
                dataFinal: "$exercicioAnt-12-31" ]

  def fonteBalancete = Dados.contabilidade.v1.balanceteDinamico.busca(
    campos: "conta(id,mascara,mascaraFormatada,mascaraReduzida,mascaraReduzidaFormatada,descricao,tipo,nivel), saldoAtual",
    criterio: criterioFonte,
    parametros: param,
    ordenacao: "conta.mascara asc");

  countItemLancto = 0
  for(fonte in fonteBalancete) {

    if(desconsideraContasContabeisSaldosIniciais(fonte.conta.mascara)){
      continue; // as contas que começam com as mascaras de exceção não serão levadas
    }
    if(fonte.saldoAtual == 0.00){
      continue;
    }

    //* Passagem pela tela de "Relacionamento de contas contábeis - DExPARA", para aquelas que tiverem saldo porem foram excluidas para o novo exercicio.

    finalMascara = (mapaRelacionamentoContas[fonte.conta.mascara]?.mascara?: fonte.conta.mascara);

    if(mapPlanoContas[finalMascara]){

      if(mapPlanoContas[finalMascara].tipo == "SINTETICO"){ //* Se a conta existir e for sintetica não efetua lançamento, isso vai deixar o lançamento inconsistende na etapa de efetivação
        imprimir "[ERRO] - A conta ${finalMascara} possui tipo Sintetico para o novo plano de contas."
        continue;
      }
      countItemLancto++
      idConta = mapPlanoContas[finalMascara].id;

      newMapItens[idConta] = [
        codigoItem: countItemLancto,
        codigoLancto: codigoLancamento,
        codigoConta: idConta,
        tipo: (fonte.saldoAtual > 0) ? "D" : "C",
        valor: BigDecimal.valueOf(fonte.saldoAtual),
        mascaraFormatada: mapPlanoContas[finalMascara].mascaraFormatada,
        mascaraReduzida: fonte.conta.mascaraReduzida,
        idContaAnt: fonte.conta.id,
        lanctoItemContaCorrente: [:]
      ]
    }else{
      imprimir ">> Conta deve possuir De x Para -> ".concat(finalMascara) // TODO: Fazer um componente com de x para das contas
      contasSemRelacionamento.add(idEntidade: contextoExecucao.idEntidade,
                                  idConta: fonte.conta.id,
                                  mascara: finalMascara,
                                  descricao: fonte.conta.descricao) // TODO: Fazer enviar um email para o desenvolvimento.
    }
  }


  // alimentando o map com os itens
  newMapLancto[codigoLancamento] << [
    saldoInicial: newMapItens
  ]

  mascaraTemp = "";

  // buscando as configurações dos contas correntes
  def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio)
  def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio)

  criterioFonte = "conta.tipo = 'A' and "
  criterioFonte += "conta.id in (${newMapLancto[codigoLancamento].saldoInicial.values().idContaAnt.join(',')})"

  fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteComSaldo.busca(
    campos: "conta(id,mascara,mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao,propriedade,valor), lote), saldoAtual)",
    criterio: criterioFonte,
    parametros: param,
    ordenacao: "conta.mascara asc");

  def countContaCorrente = 0
  for(fonte in fonteBalancete){

    //* Passagem pela tela de "Relacionamento de contas contábeis - DExPARA", para aquelas que tiverem saldo porem foram excluidas para o novo exercicio.

    finalMascara = (mapaRelacionamentoContas[fonte.conta.mascara]?.mascara?: fonte.conta.mascara);

    if(desconsideraContasContabeisSaldosIniciais(finalMascara)){ //? contas que não terão seus saldos levados
      continue;
    }
    if(mapPlanoContas[finalMascara]){//? verifica se a conta existe no novo plano de contas
      if(mapPlanoContas[finalMascara].tipo == "SINTETICO"){ //* se a conta existir e for sinteica não efetua lançamento, isso vai deixar o lançamento inconsistende na etapa de efetivação.
        imprimir "[ERRO] - A conta ${finalMascara} possui tipo Sintetico para o novo plano de contas." 
        continue;
      }
      def idContaSaldoInicial = mapPlanoContas[finalMascara].id;

      def query = fonte.contasCorrentes.findAll{ it.saldoAtual.abs() != 0.00 }
                                      .findAll{ it.contaCorrente.lote == contasCorrentesLotes["PCASP"].lote && 
                                                it.contaCorrente.descricao == contasCorrentesLotes["PCASP"].contasCorrentes["Indicador de superávit financeiro"] }
      def isSaldoAtributoPF = (query.contaCorrente.size() >= 2) //? pode não atender se na base tiver 'P' e também 'p' (maiusculo e minusculo)      
      if(isSaldoAtributoPF){ //? essas contas vão entrar na etapa 3 e 4 do saldo inicial
        listContasDescartadas.add(idContaSaldoInicial)
        continue;
      }
      if(finalMascara.take(1) in ["1","2"] && query.size() > 0){
        listContasDescartadas.add(idContaSaldoInicial)
        continue;
      }

      isRegraByRecursoGerencial = false;

      for(cc in fonte.contasCorrentes.findAll{it.saldoAtual.abs() != 0.00}) { //? retira do filtro todos os contas correntes com saldo ZERO

        if(newMapLancto[codigoLancamento]?.saldoInicial[idContaSaldoInicial].mascaraReduzida){

          parameterContaCorrente = ["abort": false]

          for(i = newMapLancto[codigoLancamento]?.saldoInicial[idContaSaldoInicial].mascaraReduzida.length(); i >= 1; i--) {
            def key = newMapLancto[codigoLancamento]?.saldoInicial[idContaSaldoInicial].mascaraReduzida.take(i)
            if(newMapRelacContaCorrente[key] && 
              newMapRelacContaCorrente[key].findAll{
                it.lote == cc.contaCorrente.lote &&
                it.descricao == cc.contaCorrente.descricao
              }.size() > 0){
              parameterContaCorrente = ["abort": false]
              break;
            }else{
              parameterContaCorrente = ["abort": true]
            }
          }

          if((parameterContaCorrente?.abort?:null) == true){
            imprimir "[AVISO] A conta ${finalMascara} não possui vínculo com o conta correntes ${cc.contaCorrente.descricao}(${cc.contaCorrente.lote}). O conteúdo dos componentes, não será transportado: ${cc.contaCorrente.componentes.valor.join("|")}";
            continue;
          }

        }

        setContasCorrentes = { configCC, saldoAtual = null ->
          def componentes = configCC.componentes.collect{[
            codigo: newMapConfigComponente[[lote: configCC.lote, descricao: configCC.descricao, componente: it.propriedade]]?.idComponente ?: null,
            valor : it.valor
          ]}

          def idConfiguracao = newMapConfig[[lote: configCC.lote, descricao: configCC.descricao]]?.idConfiguracao ?: null //? buscando a configuração do conta corrente
          if(componentes.findAll{!it.codigo}.size() > 0){ //? gerando log de componentes com problemas
            imprimir "[ERRO] A conta ${finalMascara} possui o conta correntes ${configCC.descricao}(${configCC.lote}) com problemas. Conteúdo : ${componentes.valor.join("|")}"
          }

          valorLancto = (saldoAtual?:cc.saldoAtual);
          tipoLancto = ((valorLancto > 0) ? "D" : "C");
          if(newMapLancto[codigoLancamento]?.saldoInicial[idContaSaldoInicial].lanctoItemContaCorrente[idConfiguracao]){
            countContaCorrente++
            list = newMapLancto[codigoLancamento]?.saldoInicial[idContaSaldoInicial].lanctoItemContaCorrente[idConfiguracao].contaCorrente
            list.add("codigo"        : countContaCorrente,
                     "idConfiguracao": idConfiguracao,
                     "tipo"          : tipoLancto,
                     "valor"         : BigDecimal.valueOf(valorLancto.abs()),
                     "componentes"   : componentes)
            newMapLancto[codigoLancamento]?.saldoInicial[idContaSaldoInicial].lanctoItemContaCorrente[idConfiguracao] << [contaCorrente: list]
          }else{
            countContaCorrente++
            list = []
            list.add("codigo"        : countContaCorrente,
                     "idConfiguracao": idConfiguracao,
                     "tipo"          : tipoLancto,
                     "valor"         : BigDecimal.valueOf(valorLancto.abs()),
                     "componentes"   : componentes)
            newMapLancto[codigoLancamento]?.saldoInicial[idContaSaldoInicial].lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
          }
        }

        try{

          //* @CON-95388: Criação do deXpara de recurso no conta corrente "4-Financeiro por fonte", "5-Fonte de recursos", "8-Financeiro por fonte mais dívida consolidada" e "9-Restos a Pagar" do lote "SICONFI". Valido apenas para 2024.

          isCCRecursoSICONFI = (cc.contaCorrente.lote == contasCorrentesLotes["SICONFI"].lote &&
                                cc.contaCorrente.descricao in [contasCorrentesLotes["SICONFI"].contasCorrentes['4-Financeiro por fonte'],
                                                               contasCorrentesLotes["SICONFI"].contasCorrentes['5-Fonte de recursos'],
                                                               contasCorrentesLotes["SICONFI"].contasCorrentes['8-Financeiro por fonte mais dívida consolidada'],
                                                               contasCorrentesLotes["SICONFI"].contasCorrentes['9-Restos a Pagar']]);

          queryCCRecursoGerencial = fonte.contasCorrentes.findAll{ it.saldoAtual.abs() != 0.00 }
                                                         .findAll{ it.contaCorrente.lote == contasCorrentesLotes["Gerencial"].lote &&
                                                                   it.contaCorrente.descricao == contasCorrentesLotes["Gerencial"].contasCorrentes["Destinação de recurso"] }
          isCCRecursoGerencial = (queryCCRecursoGerencial.contaCorrente.size() > 0);

          if(isRelacionamentoRecursoSICONFI && isCCRecursoSICONFI && isCCRecursoGerencial) {

            if(finalMascara == mascaraTemp && isRegraByRecursoGerencial) { continue };

            queryCCRecursoGerencial.each{ rec ->

              recursoFind = rec.contaCorrente.componentes.find{ it.propriedade == contasCorrentesLotes["Gerencial"].componentes["Núm. recurso"] }?.valor?:"";

              if(recursoFind.substring(0,4) in ["1704","2704"]) {

                isRegraByRecursoGerencial = true;

                def cloneCC = JSON.ler(JSON.escrever(cc));
                cloneCC.put('saldoAtual',rec.saldoAtual);

                configuracoesContaCorrente = ajustesContasCorrentesSaldoInicial(cloneCC.contaCorrente,finalMascara,true,recursoFind);
                if(configuracoesContaCorrente?.abort?:false){
                  continuar(); //? validação de contas que não devem ter seu saldo de determinado conta correntes remanejado para o novo exercício.
                }
                setContasCorrentes(configuracoesContaCorrente,cloneCC.saldoAtual);

              }

            }

            mascaraTemp = finalMascara;

            if(!isRegraByRecursoGerencial){

              configuracoesContaCorrente = ajustesContasCorrentesSaldoInicial(cc.contaCorrente,finalMascara)
              if(configuracoesContaCorrente?.abort?:false){
                continuar(); //? validação de contas que não devem ter seu saldo de determinado conta correntes remanejado para o novo exercício.
              }
              setContasCorrentes(configuracoesContaCorrente)

            }

          }else{

            configuracoesContaCorrente = ajustesContasCorrentesSaldoInicial(cc.contaCorrente,finalMascara)
            if(configuracoesContaCorrente?.abort?:false){
              continue; //? validação de contas que não devem ter seu saldo de determinado conta correntes remanejado para o novo exercício.
            }
            setContasCorrentes(configuracoesContaCorrente)

            def result = contaAddContaCorrente(contasCorrentes: cc.contaCorrente, mascara: finalMascara, contasCorrentesLotes: contasCorrentesLotes)

            if(result){
              configuracoesContaCorrente = ajustesContasCorrentesSaldoInicial(result,finalMascara,true)
              setContasCorrentes(configuracoesContaCorrente)
            }

          }

        }catch(e){
          imprimir "#ERRO - ${finalMascara} - ${cc.contaCorrente.descricao} - ${cc.contaCorrente.lote}"
        }
      }
    }else { // TODO: fazer o de x para de contas aqui
      imprimir ">> Conta deve possuir De x Para -> ".concat(finalMascara)
    }
  }


  metadados = []
  def arrLancamentoItens = [] // variavel que irá armazenar os registros todos de itens para lancamento a serem gerados.
  for(lancamento in newMapLancto) {
    for(lanctoItem in lancamento.value.saldoInicial) {
      if(listContasDescartadas.contains(lanctoItem.value.codigoConta)){
        continue; //? contas que não devem entrar nesta fase do saldo inicial, elas entraram na etapa 3 e 4 
      }
      arrLancamentoItens << [
        codigoItem : lanctoItem.value.codigoItem,
        tipo       : lanctoItem.value.tipo,
        valor      : Numeros.arredonda(lanctoItem.value.valor.abs(), 2),
        codigoConta: lanctoItem.value.codigoConta,
        historico  : historicoLancamento
      ]
    }
  }

  def countArqItens = arrLancamentoItens.collate(1000).size()
  def countRegArqItens = arrLancamentoItens.size()
  count = 0 
  for(itensArq in arrLancamentoItens.collate(1000)){
    count++
    arqItem = ArquivoUtil.arquivoItem(ArquivoUtil.itensArquivoNome(),count) 
    ArquivoUtil.cabecalhoItensSaldoInicial(arqItem.arquivo)
    metadados << [ arquivo: arqItem.nome, tipo: "ITENS"]
    for(item in itensArq) {
      ArquivoUtil.escreverArquivo([
        elementos: item,
        arquivo: arqItem.arquivo
      ])
    }
    Resultado.arquivo(arqItem.arquivo)
  }

  arrContaCorrente = []
  for(lancamento in newMapLancto) {
    for(lanctoItem in lancamento.value.saldoInicial) {
      for(lanctoCC in lanctoItem.value.lanctoItemContaCorrente) {
        for(contaCorrente in lanctoCC.value.contaCorrente) {
          arrContaCorrente << [
            codigo        : contaCorrente.codigo,
            codigoItem    : lanctoItem.value.codigoItem,
            idConfiguracao: contaCorrente.idConfiguracao,
            tipo          : contaCorrente.tipo,
            valor         : contaCorrente.valor.abs(),
            componentes   : contaCorrente.componentes
          ]
        }
      }
    }
  }

  def countArqContaCorrente = arrContaCorrente.collate(1000).size()
  def countRegArqContaCorrente = arrContaCorrente.size()
  count = 0
  for(contaCorrente in arrContaCorrente.sort{it.codigo}.collate(1000)){
    count++
    arqContaCorrente = ArquivoUtil.arquivoContaCorrente(ArquivoUtil.contasCorrentesArquivoNome(),count)
    ArquivoUtil.cabecalhoContasCorrentesSaldoInicial(arqContaCorrente.arquivo)
    metadados << [ arquivo: arqContaCorrente.nome, tipo: "CONTAS_CORRENTES"]
    for(item in contaCorrente) {
      ArquivoUtil.escreverArquivo([
        elementos: item,
        arquivo: arqContaCorrente.arquivo
      ])
    }
    Resultado.arquivo(arqContaCorrente.arquivo)
  }

  def ARRAY_ARQUIVOS = []
  for(i in metadados) ARRAY_ARQUIVOS.add(["arquivo": i.arquivo, "tipo": i.tipo]);
  def ARRAY_JSON = [
    "versao": 1,
    "arquivos": ARRAY_ARQUIVOS,
    "quantidadeArquivos": (countArqContaCorrente + countArqItens),
    "quantidadeArquivosItens": countArqItens,
    "quantidadeArquivosContasCorrentes": countArqContaCorrente,
    "exercicio": exercicio,
    "configuracaoPlanoContas": idPlanoContas,
    "fase": idFase,
    "protocolo": protocolo
  ]

  arqJSON = Arquivo.novo('Metadados.json','txt')
  arqJSON.escrever(JSON.escrever(ARRAY_JSON))
  Resultado.arquivo(arqJSON)

}catch(msgError){

  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'

  notificacoesUtil.setMsgError(tipo: "INICIO", isMsgApp: true, exercicio: parametros.exercicio.valor);
  suspender("${msgError.toString()}");

}

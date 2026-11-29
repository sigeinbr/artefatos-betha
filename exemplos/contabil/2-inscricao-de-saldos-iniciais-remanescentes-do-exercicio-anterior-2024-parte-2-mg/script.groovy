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

def isRelacionamentoRecursoSICONFI = relacionamentosContasCorrentesSICONFI().getRelacionamentoRecursoSICONFI(mapRelacRecursos,0,4);

def listContasSaldoZero = [];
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
    case {it =~ /^8322.*|^8324.*|^8325.*|^8512.*|^8524.*|^8526.*|^8531.*|^8535.*|^8932.*/}: return true; break;
    case {it =~ /^82114.*|^85321.*|^85322.*|^85323.*|^85324.*|^85334.*|^85336.*|^85338.*|^85342.*|^85343.*/}: return true; break;
    case {it =~ /^85345.*/}: return true; break;
    case {it =~ /^8119102.*|^8129102.*|^8912103.*|^8912106.*|^8912202.*/}: return true; break;
    case {it =~ /^811110102.*|^811110104.*|^811110106.*|^811110108.*|^811110110.*|^811110112.*|^811110114.*|^811110116.*|^811110199.*|^811110202.*/}: return true; break;
    case {it =~ /^811110204.*|^811110206.*|^811110208.*|^811110210.*|^811110212.*|^811110214.*|^811110216.*|^811110299.*|^811110302.*|^811110304.*/}: return true; break;
    case {it =~ /^811110306.*|^811110399.*|^811110402.*|^811110404.*|^811110406.*|^811110499.*|^811210104.*|^811210108.*|^811210109.*|^811210110.*/}: return true; break;
    case {it =~ /^811210112.*|^811210204.*|^811210208.*|^811210209.*|^811210210.*|^811219904.*|^811219908.*|^811219909.*|^811219910.*|^811310102.*/}: return true; break;
    case {it =~ /^811310202.*|^811310302.*|^811310402.*|^811310502.*|^811310803.*|^811319902.*|^812110103.*|^812110106.*|^812110109.*|^812110112.*/}: return true; break;
    case {it =~ /^812110115.*|^812110118.*|^812110121.*|^812110203.*|^812110206.*|^812110209.*|^812110212.*|^812110215.*|^812110218.*|^812110221.*/}: return true; break;
    case {it =~ /^812110303.*|^812110306.*|^812110309.*|^812110312.*|^812110403.*|^812110406.*|^812110409.*|^812110412.*|^812210104.*|^812210108.*/}: return true; break;
    case {it =~ /^812210109.*|^812210110.*|^812210112.*|^812210204.*|^812210208.*|^812210209.*|^812210210.*|^812219904.*|^812219908.*|^812219909.*/}: return true; break;
    case {it =~ /^812219910.*|^812310102.*|^812310202.*|^812310302.*|^812310402.*|^812310502.*|^812310602.*|^812310702.*|^812310802.*|^812310804.*/}: return true; break;
    case {it =~ /^812310806.*|^812310903.*|^812319902.*/}: return true; break;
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
def final historicoLancamento = "Início de exercício: inscrição de saldos iniciais remanescentes do exercício anterior (etapa 2)."

// DADOS DO LANCAMENTO
newMapLancto[codigoLancamento] = [
  codigoLancamento: codigoLancamento,
  historico: historicoLancamento
]


def criterioFonte = "conta.tipo = 'A' and "
criterioFonte += getFilterContas(mascaras)
// criterioFonte += getFilterContas("1231101210000000000")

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
    listContasSaldoZero.add("id": fonte.conta.id, "mascara": fonte.conta.mascara) //? cria um lista de contas que possuem saldo ZERO
  }else{
    continue;
  }
}

def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio);
def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio);
def countContaCorrente = 0;

for(pagina in listContasSaldoZero.id.collate(150)){
  criterioFonte = "conta.tipo = 'A' and "
  criterioFonte += "conta.id in (${pagina.join(',')})"

  fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrente.busca(
    campos: "conta(id,mascara,mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao,propriedade,valor), lote), saldoAtual)",
    criterio: criterioFonte,
    parametros: param,
    ordenacao: "conta.mascara asc")

  for(fonte in fonteBalancete){

    //* Passagem pela tela de "Relacionamento de contas contábeis - DExPARA", para aquelas que tiverem saldo porem foram excluidas para o novo exercicio.

    finalMascara = (mapaRelacionamentoContas[fonte.conta.mascara]?.mascara?: fonte.conta.mascara);

    if(!mapPlanoContas[finalMascara]?.id){ //? verifica se a conta existe no novo plano de contas
      imprimir ">> Conta deve possuir De x Para -> ".concat(finalMascara)
      continue;
    }

    for(group in fonte.contasCorrentes.findAll{ it.saldoAtual != 0.00 }.groupBy{ (it.saldoAtual > 0.00 ? "D" : "C") }){
      if(mapPlanoContas[finalMascara]){
        if(mapPlanoContas[finalMascara].tipo == "SINTETICO"){ //* se a conta existir e for sinteica não efetua lançamento, isso vai deixar o lançamento inconsistende na etapa de efetivação.
          imprimir "[ERRO] - A conta ${finalMascara} possui tipo Sintetico para o novo plano de contas." 
          continue;
        }
        def agrupamento2 = group.value.groupBy{ ["lote": it.contaCorrente.lote, "descricao": it.contaCorrente.descricao] }

        def vlLancamento = agrupamento2.values().first().saldoAtual.sum().abs() //? segundo requisito é a soma de todos os itens do primeiro lote de conta corrente cinvulado
        countItemLancto++
        idConta = mapPlanoContas[finalMascara].id;
        key = [
          "idConta": idConta,
          "tipo": group.key
        ]

        newMapItens[key] = [
          codigoItem: countItemLancto,
          codigoLancto: codigoLancamento,
          codigoConta: idConta,
          tipo: group.key,
          valor: BigDecimal.valueOf(vlLancamento),
          mascaraFormatada: mapPlanoContas[finalMascara].mascaraFormatada,
          idContaAnt: fonte.conta.id,
          lanctoItemContaCorrente: [:]
        ]

        for(group2 in agrupamento2){
          for(cc in group2.value){
            def configuracoesContaCorrente = ajustesContasCorrentesSaldoInicial(cc.contaCorrente,finalMascara)
            if(configuracoesContaCorrente?.abort?:false){
              continue; //? validação de contas que não devem ter seu saldo de determinado conta correntes remanejado para o novo exercício.
            }
            // try{
              def componentes = configuracoesContaCorrente.componentes.collect{[
                codigo: newMapConfigComponente[[
                  lote: configuracoesContaCorrente.lote,
                  descricao: configuracoesContaCorrente.descricao,
                  componente: it.propriedade]]?.idComponente ?: null,
                valor: it.valor
              ]}

              def idConfiguracao = newMapConfig[[
                lote: configuracoesContaCorrente.lote,
                descricao: configuracoesContaCorrente.descricao]]?.idConfiguracao ?: null //? buscando a configuração do conta corrente
              if(componentes.findAll{!it.codigo}.size() > 0){ //? gerando log de componentes com problemas
                imprimir "[ERRO] A conta ${finalMascara} possui o conta correntes ${configuracoesContaCorrente.descricao}(${configuracoesContaCorrente.lote}) com problemas. Conteúdo: ${componentes.valor.join("|")}"
              }
              if(newMapItens[key].lanctoItemContaCorrente[idConfiguracao]){
                countContaCorrente++
                list = newMapItens[key].lanctoItemContaCorrente[idConfiguracao].contaCorrente
                list.add("codigo"        : countContaCorrente,
                         "idConfiguracao": idConfiguracao,
                         "tipo"          : group.key,
                         "valor"         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                         "componentes"   : componentes)
                newMapItens[key].lanctoItemContaCorrente[idConfiguracao] << [contaCorrente: list]
              }else{
                countContaCorrente++
                list = []
                list.add("codigo"        : countContaCorrente,
                         "idConfiguracao": idConfiguracao,
                         "tipo"          : group.key,
                         "valor"         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                         "componentes"   : componentes)
                newMapItens[key].lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
              }
            //}catch(e){
            //    imprimir "#ERRO - ${finalMascara} - ${configuracoesContaCorrente.contaCorrente.descricao} - ${configuracoesContaCorrente.contaCorrente.lote}"
            //}
          }
        }
      }else{
        imprimir ">> Conta deve possuir De x Para -> ".concat(finalMascara) // TODO: Fazer um componente com de x para das contas
        contasSemRelacionamento.add(idEntidade: contextoExecucao.idEntidade,
                                    idConta: fonte.conta.id,
                                    mascara: finalMascara,
                                    descricao: fonte.conta.descricao) // TODO: Fazer enviar um email para o desenvolvimento.
      }
    }
  }
}

newMapLancto[codigoLancamento] << [
  saldoInicial: newMapItens
]

metadados = []
def arrLancamentoItens = [] // variavel que irá armazenar os registros todos de itens para lancamento a serem gerados.
for(lancamento in newMapLancto) {
  for(lanctoItem in lancamento.value.saldoInicial) {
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

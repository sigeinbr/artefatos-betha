esquema = [
  placa: Esquema.caracter,
  registro: Esquema.caracter,
  dtAquisicao: Esquema.data,
  descricao: Esquema.caracter,
  valorDemonstrado: Esquema.numero,
  situacao: Esquema.caracter,
  tipoBem: Esquema.caracter,
  grupo: Esquema.caracter,
  especie: Esquema.caracter,
  organograma: Esquema.caracter,
  localizacao: Esquema.caracter,
  responsavel: Esquema.caracter,
  conservacao: Esquema.caracter,
  comprovante: Esquema.caracter,
  fornecedor: Esquema.caracter,
  empenhos: Esquema.caracter,
  processo: Esquema.caracter,
  dtReavaliacao: Esquema.data,
  dtAquisReav: Esquema.data,
  residual: Esquema.numero,
  depreciavel: Esquema.numero,
  percDepre: Esquema.numero,
  iniDepre: Esquema.data,
  depreciado: Esquema.numero,
  saldoDepre: Esquema.numero,
  liqCont: Esquema.numero,
  observacao: Esquema.caracter,
  
  agrupador1Nome: Esquema.caracter,
  agrupador2Nome: Esquema.caracter,
  agrupador3Nome: Esquema.caracter,
  agrupador1: Esquema.caracter,
  agrupador2: Esquema.caracter,
  agrupador3: Esquema.caracter,
  
  ordenacao1: Esquema.caracter,
  ordenacao2: Esquema.caracter
];
fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
entidade = parametros.entidade.selecionado.valor;
dataAquiIni = parametros.dataAquiIni.valor;
dataAquiFim = parametros.dataAquiFim.valor?:Datas.hoje();
dataReferencia = parametros.dataReferencia.valor?:Datas.hoje();
tipoBem = parametros.tipoBem.selecionados.valor?:"";
situacao = parametros.situacao.selecionados.valor?:"";
grupo = parametros.grupo.selecionados.valor?:"";
especie = parametros.especie.selecionados.valor?:"";
organograma = parametros.organograma.selecionados.valor?parametros.organograma.selecionados.valor.collect{it}:"";
organograma = organograma.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
localizacao = parametros.localizacao.selecionados.valor?:"";
responsavel = parametros.responsavel.selecionados.valor?:"";
comprovante = parametros.comprovante.selecionados.valor?:"";
empenho = parametros.empenho.selecionados.valor?:"";
processo = parametros.processo.selecionados.valor?:"";
fornecedor = parametros.fornecedor.selecionados.valor?:"";
valorDemonstrado = parametros.valorDemonstrado.selecionado.valor;
p_ordenacao = parametros.p_ordenacao.valor?:"AR"

//Tratamento das datas
dataAquiIni = dataAquiIni.formatar("yyyy-MM-dd")
dataAquiFim = dataAquiFim.formatar("yyyy-MM-dd")
dataReferencia = dataReferencia?dataReferencia.formatar('yyyy-MM-dd 23:59:59'):nulo

//Tratamento dos agrupadores
se(parametros.p_agrupador.valor == nulo){
  agrupador = ['TIP'];
}senao{
  agrupador = (""+parametros.p_agrupador.valor?:"").dividir(~/\,/);
}

agrupador1Nome = agrupador[0]
agrupador2Nome = agrupador[1]?:nulo
agrupador3Nome = agrupador[2]?:nulo

imprimir "Agrupadores: $agrupador1Nome - $agrupador2Nome - $agrupador3Nome"

//Tratamentos dos parâmetros opcionais
se(tipoBem){
  tipoBem= ("" + tipoBem).expressao(~/[\[\]]/).substituirPor(""); 
}
se(situacao){
  situacao= ("" + situacao).expressao(~/[\[\]]/).substituirPor(""); 
}
se(grupo){
  grupo= ("" + grupo).expressao(~/[\[\]]/).substituirPor(""); 
}
se(especie){
  especie= ("" + especie).expressao(~/[\[\]]/).substituirPor(""); 
}
se(localizacao){
  localizacao= ("" + localizacao).expressao(~/[\[\]]/).substituirPor(""); 
}
se(responsavel){
  responsavel= ("" + responsavel).expressao(~/[\[\]]/).substituirPor(""); 
}
se(comprovante){
  comprovante= ("" + comprovante).expressao(~/[\[\]]/).substituirPor("'"); 
  comprovante = comprovante.substituir(",", "','")
}
se(processo){
  processo= ("" + processo).expressao(~/[\[\]]/).substituirPor("'");
  processo = processo.substituir(",", "','")
}
se(fornecedor){
  fornecedor= ("" + fornecedor).expressao(~/[\[\]]/).substituirPor(""); 
}

//Variáveis
mapaHistoricoBem = [:]

//Caso seja valor líquido, buscar da fonte de movimentação, para utilizar a data de referência
se(valorDemonstrado!='AQ'){
  se(!dataReferencia){
  	suspender("Para o tipo de exibição do valor líquido contábil, é necessário a data de referência")
  }
  filtroMovimentos = "bem.entidade.id = $entidade and dhMovimento <= '$dataReferencia'"
  fonteMovimentos = Dados.patrimonio.v1.bens.movimentos;
  dadosMovimentos = fonteMovimentos.busca(criterio: filtroMovimentos,campos: "origem, vlMovimento, vlLiquidoAnterior, bem(id), reavaliacao.dhReavaliacao", ordenacao: "bem.id,dhMovimento asc")
  
  percorrer (dadosMovimentos) { mov ->
    //Reset de variáveis
    valorAquisicao = 0.0
    valorDepreciacao = 0.0
    valorBaixa = 0.0
    valorReavaliacao = 0.0
    valorTransfSaida = 0.0
    valorTransfEntrada = 0.0
    valorEstorno = 0.0
    dhReavaliacao = nulo
    
    //Prencher as variáveis
    se(mov.origem == 'AQUISICAO'){
      valorAquisicao = mov.vlMovimento
    }senao{
      se(mov.origem == 'DEPRECIACAO'){
        valorDepreciacao = mov.vlMovimento
      }senao{
        se(mov.origem == 'BAIXA'){
          valorBaixa = mov.vlMovimento
        }senao{
          se(mov.origem == 'REAVALIACAO'){
            valorReavaliacao = mov.vlMovimento
            dhReavaliacao = mov.reavaliacao.dhReavaliacao
          }senao{
            se(mov.origem == 'TRANSFERENCIA_SAIDA'){
             valorTransfSaida = mov.vlMovimento 
            }senao{
              se(mov.origem == 'TRANSFERENCIA_ENTRADA'){
                valorTransfEntrada = mov.vlMovimento
              }senao{
                se(mov.origem == 'ESTORNO'){
                  valorEstorno = mov.vlMovimento
                }
              }
            }
          }
        }
      }
    }
    se(mapaHistoricoBem[[bemId: mov.bem.id ]]){
      //mapaHistoricoBem[[bemId: mov.bem.id]].saldoInicial += mov.vlMovimento
      mapaHistoricoBem[[bemId: mov.bem.id]].valorAquisicao += valorAquisicao
      mapaHistoricoBem[[bemId: mov.bem.id]].valorDepreciacao += valorDepreciacao
      mapaHistoricoBem[[bemId: mov.bem.id]].valorBaixa += valorBaixa
      mapaHistoricoBem[[bemId: mov.bem.id]].valorReavaliacao += valorReavaliacao
      mapaHistoricoBem[[bemId: mov.bem.id]].valorTransfSaida += valorTransfSaida
      mapaHistoricoBem[[bemId: mov.bem.id]].valorTransfEntrada += valorTransfEntrada
      mapaHistoricoBem[[bemId: mov.bem.id]].valorEstorno += valorEstorno
      mapaHistoricoBem[[bemId: mov.bem.id]] << [ dhReavaliacao: dhReavaliacao ]
    }senao{
      mapaHistoricoBem[[bemId: mov.bem.id]] = [
        //saldoInicial: mov.vlLiquidoAnterior,
        valorAquisicao : valorAquisicao,
        valorDepreciacao : valorDepreciacao,
        valorBaixa : valorBaixa,
        valorReavaliacao : valorReavaliacao,
        valorTransfSaida : valorTransfSaida,
        valorTransfEntrada : valorTransfEntrada,
        valorEstorno : valorEstorno,
        dhReavaliacao: dhReavaliacao
      ]
    }
  }
}

//Busca dos bens//

//Critérios dos bens
criterioBens = "entidade.id = $entidade and dataAquisicao >= $dataAquiIni and dataAquisicao <= $dataAquiFim"
criterioBens += (tipoBem!=""?" and tipoBem.id in ($tipoBem)":"")
criterioBens += (situacao!=""?" and situacaoBem in ($situacao)":"")
criterioBens += (grupo!=""?" and grupoBem.id in ($grupo)":"")
criterioBens += (especie!=""?" and especieBem.id in ($especie)":"")
criterioBens += (localizacao!=""?" and localizacaoFisica.id in ($localizacao)":"")
criterioBens += (responsavel!=""?" and responsavel.id in ($responsavel)":"")
criterioBens += (comprovante!=""?" and numeroComprovante in ($comprovante)":"")
//criterioBens += (empenho!=""?" and numeroAnoEmpenho in ($empenho)":"")
criterioBens += (processo!=""?" and numeroAnoProcesso in ($processo)":"")
criterioBens += (fornecedor!=""?" and fornecedor.id in ($fornecedor)":"")
//criterioBens += (organograma!=""?" and organograma.numero in ($organograma))":"")//TODO: fazer um loop para cada organograma aqui com like
criterioBens += (organograma!=""?" and organograma.id in ($organograma)":"")
// Configura o parâmetro opcional de organograma com like
/*if(organograma) {
  criterioBens += " and (";
  count = 0
  for(item in organograma) {
    if(count == 0){
      criterioBens += "organograma.id in ($item)"
    } else {
      criterioBens +=" or organograma.id in ($item)"
    }
    count++
      }
  criterioBens += ")";
}*/

camposBens = "numeroRegistro, numeroPlaca, dataAquisicao, descricao, bemValores(vlAquisicao, vlLiquidoContabil, dtUltimaReavaliacao, vlUltimaReavaliacao, vlResidual, vlDepreciavel, taxaDepreciacaoAnual, dtInicioDepreciacao, vlDepreciado, saldoDepreciar), situacaoBem, tipoBem(descricao), grupoBem(descricao), especieBem(descricao), organograma(numero, descricao), localizacaoFisica(descricao), responsavel(pessoa(nome)), estadoConservacao(descricao), numeroComprovante, fornecedor(pessoa(nome, cpfCnpj)), numeroAnoEmpenho, numeroAnoProcesso, observacao"
imprimir "criterioBens -> $criterioBens"
fonteBens = Dados.patrimonio.v1.bens;
dadosBens = fonteBens.busca(campos: camposBens, criterio: criterioBens)

percorrer (dadosBens) { bens ->
  se(empenho && !(bens.numeroAnoEmpenho in (empenho))){
  	continuar()
  }
  //Agrupadores dinâmicos
  agrupador1 = nulo
  agrupador2 = nulo
  agrupador3 = nulo
  
  //primeiro agrupador obrigatório
  se(agrupador1Nome=='TIP'){
    agrupador1 = bens.tipoBem.descricao
  }senao{
    se(agrupador1Nome=='GRU'){
      agrupador1 = bens.grupoBem.descricao
    }senao{
      se(agrupador1Nome=='ESP'){
        agrupador1 = bens.especieBem.descricao
      }senao{
        se(agrupador1Nome=='ORG'){
          agrupador1 = bens.organograma.numero
        }senao{
          se(agrupador1Nome=='LOC'){
            agrupador1 = bens.localizacaoFisica.descricao
          }senao{
            se(agrupador1Nome=='RES'){
              agrupador1 = bens.responsavel.pessoa.nome
            }senao{
              se(agrupador1Nome=='CMP'){
                agrupador1 = bens.numeroComprovante
              }senao{
                agrupador1 = bens.fornecedor.pessoa.cpfCnpj+"-"+bens.fornecedor.pessoa.nome
              } 
            }
          }
        }
      }
    }
  }
  se(agrupador2Nome){
    se(agrupador2Nome=='TIP'){
      agrupador2 = bens.tipoBem.descricao
    }senao{
      se(agrupador2Nome=='GRU'){
        agrupador2 = bens.grupoBem.descricao
      }senao{
        se(agrupador2Nome=='ESP'){
          agrupador2 = bens.especieBem.descricao
        }senao{
          se(agrupador2Nome=='ORG'){
            agrupador2 = bens.organograma.numero
          }senao{
            se(agrupador2Nome=='LOC'){
              agrupador2 = bens.localizacaoFisica.descricao
            }senao{
              se(agrupador2Nome=='RES'){
                agrupador2 = bens.responsavel.pessoa.nome
              }senao{
                se(agrupador2Nome=='CMP'){
                  agrupador2 = bens.numeroComprovante
                }senao{
                  agrupador2 = bens.fornecedor.pessoa.cpfCnpj+"-"+bens.fornecedor.pessoa.nome
                } 
              }
            }
          }
        }
      }
    }
  }
  se(agrupador3Nome){
    se(agrupador3Nome=='TIP'){
      agrupador3 = bens.tipoBem.descricao
    }senao{
      se(agrupador3Nome=='GRU'){
        agrupador3 = bens.grupoBem.descricao
      }senao{
        se(agrupador3Nome=='ESP'){
          agrupador3 = bens.especieBem.descricao
        }senao{
          se(agrupador3Nome=='ORG'){
            agrupador3 = bens.organograma.numero
          }senao{
            se(agrupador3Nome=='LOC'){
              agrupador3 = bens.localizacaoFisica.descricao
            }senao{
              se(agrupador3Nome=='RES'){
                agrupador3 = bens.responsavel.pessoa.nome
              }senao{
                se(agrupador3Nome=='CMP'){
                  agrupador3 = bens.numeroComprovante
                }senao{
                  agrupador3 = bens.fornecedor.pessoa.cpfCnpj+"-"+bens.fornecedor.pessoa.nome
                } 
              }
            }
          }
        }
      }
    }
  }
  //Situação do bem
  se(bens.situacaoBem=='EM_USO'){
    situacaoBem = 'Em uso'
  }senao{
    se(bens.situacaoBem=='AGUARDANDO_TOMBAMENTO'){
      situacaoBem = 'Aguardando tombamento'
    }senao{
      se(bens.situacaoBem=='BAIXADO'){
        situacaoBem = 'Baixado'
      }senao{
        se(bens.situacaoBem=='CEDIDO_EMPRESTADO'){
          situacaoBem = 'Cedido ou Emprestado'
        }senao{
          se(bens.situacaoBem=='EM_DESUSO'){
            situacaoBem = 'Em desuso'
          }senao{
            se(bens.situacaoBem=='EM_EDICAO'){
              situacaoBem = 'Em edição'
            }senao{
              se(bens.situacaoBem=='EM_MANUTENCAO'){
                situacaoBem = 'Em manutenção'
              }
            }
          }
        }
      }
    }
  }
  //Ordenação dinâmica
  se(p_ordenacao=='AR'){
    ordenacao1 = bens.dataAquisicao.formatar("yyyy-MM-dd")
    ordenacao2 = bens.numeroRegistro
  }senao{
    se(p_ordenacao=='AP'){
      ordenacao1 = bens.dataAquisicao.formatar("yyyy-MM-dd")
      ordenacao2 = bens.numeroPlaca
    }senao{//PR
      ordenacao1 = bens.numeroPlaca
      ordenacao2 = bens.numeroRegistro
    }
  }
  
  
  se(valorDemonstrado=='LQ' && mapaHistoricoBem[[bemId: bens.id]]){
    dtReavaliacao = mapaHistoricoBem[[bemId: bens.id]]?.dtReavaliacao?:Datas.data(1800,1,1)
    depreciado =  mapaHistoricoBem[[bemId: bens.id]].valorDepreciacao
    saldoDepre = bens.bemValores.vlAquisicao - depreciado - bens.bemValores.vlResidual 
    liqCont = bens.bemValores.vlAquisicao - depreciado
  }senao{
    dtReavaliacao = bens.bemValores.dtUltimaReavaliacao
    depreciado = bens.bemValores.vlDepreciado
    saldoDepre = bens.bemValores.saldoDepreciar
    liqCont = bens.bemValores.vlLiquidoContabil
  }
  registro = [
    placa: bens.numeroPlaca,
    registro: bens.numeroRegistro,
    dtAquisicao: bens.dataAquisicao,
    descricao: bens.descricao,
    valorDemonstrado: valorDemonstrado=='AQ'? bens.bemValores.vlAquisicao: liqCont,
    situacao: situacaoBem,
    tipoBem: bens.tipoBem.descricao,
    grupo: bens.grupoBem.descricao,
    especie: bens.especieBem.descricao,
    organograma: bens.organograma.numero+"-"+bens.organograma.descricao,
    localizacao: bens.localizacaoFisica.descricao,
    responsavel: bens.responsavel.pessoa.nome,
    conservacao: bens.estadoConservacao.descricao,
    comprovante: bens.numeroComprovante,
    fornecedor: bens.fornecedor.pessoa.cpfCnpj+"-"+bens.fornecedor.pessoa.nome,
    empenhos: bens.numeroAnoEmpenho,
    processo: bens.numeroAnoProcesso,
    dtReavaliacao: dtReavaliacao,
    dtAquisReav: dtReavaliacao!=Datas.data(1800,1,1)?dtReavaliacao:bens.dataAquisicao,
    residual: bens.bemValores.vlResidual,
    depreciavel: bens.bemValores.vlDepreciavel,
    percDepre: bens.bemValores.taxaDepreciacaoAnual,
    iniDepre: bens.bemValores.dtInicioDepreciacao!=Datas.data(1800,1,1)?bens.bemValores.dtInicioDepreciacao:nulo,
    depreciado: depreciado,
    saldoDepre: saldoDepre,
    liqCont: liqCont,
    observacao: bens.observacao,
    
    agrupador1: agrupador1,
    agrupador2: agrupador2,
    agrupador3: agrupador3,
    agrupador1Nome: agrupador1Nome,
    agrupador2Nome: agrupador2Nome,
    agrupador3Nome: agrupador3Nome,
    ordenacao1: ordenacao1,
    ordenacao2: ordenacao2
  ]
  imprimir registro
  fonte.inserirLinha(registro);
}

retornar fonte;
utilitarios = Scripts.utilitarios_contabil_cloud.importar()
siaficIdentificacao = utilitarios.siaficIdentificacao()

def ultimoDiaMes = { mes, ano ->
  mes = mes.toInteger();
  ano = ano.toInteger();

  ultimoDia = (mes == 12 ? (Datas.data(ano,mes,31)) : (Datas.data(ano,(mes+1),1) - 1.dia) );

  return ultimoDia

}

esquema = [ naturezaNumero: Esquema.caracter,
            naturezaDescricao: Esquema.caracter, 
            
            valorDespesaDia: Esquema.numero,
            valorDespesaMes: Esquema.numero,
            valorDespesaAno: Esquema.numero,

            tipoRegistro: Esquema.caracter,
            siaficIdentificacao: Esquema.caracter,

            listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                               cpf: Esquema.caracter,
                                               funcao: Esquema.caracter,
                                               complemento: Esquema.caracter ])
 ]

fonte = Dados.dinamico.v2.novo(esquema);


// Organiza os parâmetros inseridos pelo usuário
p_entidade = parametros.p_entidade?.selecionado?.valor?:null;
tipoSoma = parametros.tipoSoma?.selecionado?.valor?:null;
p_data = parametros.p_data?.valor?:null;
p_numBoletim = parametros.num_boletim?.valor?:null;
//p_demonstrarDespesas = parametros.p_demonstrarDespesas.selecionado.valor?:"O";
codigoAssinatura = parametros.codigoAssinatura?.valor?:null;

// imprimir "p_entidade: $p_entidade"
// imprimir "tipoSoma: $tipoSoma"
// imprimir "p_data: $p_data"
// imprimir "p_numBoletim: $p_numBoletim"
// imprimir "p_demonstrarDespesas: $p_demonstrarDespesas"
// imprimir "codigoAssinatura: $codigoAssinatura"


// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
//imprimir "listaAssinaturas: $listaAssinaturas"

mesFinal = p_data.format("MM").toInteger();
exercicio = p_data.format("yyyy").toInteger();

configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio)
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);

mapDespesas = [:];
valor = 0.0;
valorDia = 0.0;
valorMes = 0.0;


fonteMovDespesa = Dados.contabilidade.v1.movimentacaoContabilDespesa

camposMovDespesa = "dataMovimentacao, marcadorEmpenho,naturezaDespesaEmpenho.nivel,naturezaDespesa.nivel,naturezaDespesa.numero,entidade(id, nome),despesa.natureza(numero,descricao),naturezaDespesaEmpenho(numero, descricao),despesa.acao(numero,descricao),"
camposMovDespesa += "despesa(marcadores,numero),despesa.organograma(numero, descricao), despesa.organograma.organogramaPai(numero, descricao), despesa.funcao(numero, descricao), despesa.subfuncao(numero, descricao),tipoRegistro, mes,despesa.programa(numero,descricao),"
camposMovDespesa += "recursoDespesa.marcadores,recursoDespesa(numero, descricao), recursoEmpenho(numero, descricao), valorEmpenhadoAnulado, valorLiquidadoAnulado, valorBaixadoAnulado, valorRetidoAnulado, naturezaDespesaEmpenho.tipo,naturezaDespesa.tipo,"
camposMovDespesa += "valorEmpenhadoBruto, valorEmpenhadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado,tipoRegistro"

criterioMovDespesa = "exercicio.ano = $exercicio and entidade.id in ($p_entidade)"


fonteClassifDespesasExtra = Dados.contabilidade.v1.classificacoesDespesasExtras;

camposClassifDespesasExtra = "id, entidade.id, despesaExtra.id, retencao(id,descricao,tipo,pagamentoAntecipado), receitaExtra(id,descricao,tipo),"
camposClassifDespesasExtra += "despesaExtra.baixa.data, valor"

filtroClassifDespesasExtra = "despesaExtra.exercicio.ano = $exercicio and despesaExtra.entidade.id in ($p_entidade)"


  for(mes in 1..mesFinal) {

    dtInicial = "$exercicio-${String.format("%02d",mes)}-01"
    dtFinal = (mes == mesFinal ? "${p_data.format("yyyy-MM-dd")}" : ultimoDiaMes(mes,exercicio).formatar('yyyy-MM-dd') )
    
    criterioMovDespesaMes = criterioMovDespesa.concat(" and dataMovimentacao >= $dtInicial and dataMovimentacao <= $dtFinal" )


    // PERCORRE DADOS DA MOVIMENTACAO CONTABIL DA DESPESA
    dadosMovDespesas = fonteMovDespesa.busca(campos: camposMovDespesa,
                                             criterio: criterioMovDespesaMes );

      for(movDespesa in dadosMovDespesas) {

        if(movDespesa.naturezaDespesaEmpenho.numero == movDespesa.naturezaDespesa.numero) {

          valor = ( tipoSoma == "E" ? (movDespesa.valorEmpenhadoBruto - movDespesa.valorEmpenhadoAnulado) : 
                    ( tipoSoma == "L" ? (movDespesa.valorLiquidadoBruto - movDespesa.valorLiquidadoAnulado) : 
                      ( tipoSoma == "P" ? (movDespesa.valorBaixadoBruto - movDespesa.valorBaixadoAnulado) : 0.0 )
                    )
                  )

          valorDia = (movDespesa.dataMovimentacao == p_data ? valor : 0.0 );

          valorMes = (movDespesa.dataMovimentacao.format('MM') == p_data.format('MM') ? valor : 0.0 );

          chaveDespesa = [ entidade: movDespesa.entidade.id,
                           naturezaNumero: movDespesa.naturezaDespesaEmpenho.numero,
                           tipoRegistro: "ORCAMENTARIA" ]

          if(mapDespesas[chaveDespesa]) {

              mapDespesas[chaveDespesa] << [ valorDespesaDia: mapDespesas[chaveDespesa].valorDespesaDia + valorDia,
                                             valorDespesaMes: mapDespesas[chaveDespesa].valorDespesaMes + valorMes,
                                             valorDespesaAno: mapDespesas[chaveDespesa].valorDespesaAno + valor ]

          } else {

              mapDespesas[chaveDespesa] = [ naturezaDescricao: movDespesa.naturezaDespesaEmpenho.descricao,
                                            valorDespesaDia: valorDia,
                                            valorDespesaMes: valorMes,
                                            valorDespesaAno: valor ]
          }

        }

      } // FIM DO FOR NA movimentacaoContabilDespesa



    filtroClassifDespesasExtrasMes = filtroClassifDespesasExtra.concat(" and despesaExtra.baixa.data >= $dtInicial and despesaExtra.baixa.data <= $dtFinal" )
    
    dadosClassifDespesasExtra = fonteClassifDespesasExtra.busca(campos: camposClassifDespesasExtra,
                                                                criterio: filtroClassifDespesasExtrasMes )

    for(itemClassifDespesaExtra in dadosClassifDespesasExtra) {

      tipoExtra = "";
      if(itemClassifDespesaExtra.receitaExtra.id > 0) {
		tipoExtra = itemClassifDespesaExtra.receitaExtra.descricao
      }else if(itemClassifDespesaExtra.retencao.id > 0) {
        tipoExtra = itemClassifDespesaExtra.retencao.descricao
      }

      valorDia = (itemClassifDespesaExtra.despesaExtra.baixa.data == p_data ? itemClassifDespesaExtra.valor : 0.0 );

      valorMes = (itemClassifDespesaExtra.despesaExtra.baixa.data.format('MM') == p_data.format('MM') ? itemClassifDespesaExtra.valor : 0.0 );

      chaveDespesa = [ entidade: itemClassifDespesaExtra.entidade.id,
                       naturezaNumero: tipoExtra,
                       tipoRegistro: "EXTRAORCAMENTARIA" ]

      if(mapDespesas[chaveDespesa]) {

          mapDespesas[chaveDespesa] << [ valorDespesaDia: mapDespesas[chaveDespesa].valorDespesaDia + valorDia,
                                         valorDespesaMes: mapDespesas[chaveDespesa].valorDespesaMes + valorMes,
                                         valorDespesaAno: mapDespesas[chaveDespesa].valorDespesaAno + itemClassifDespesaExtra.valor ]

      } else {

          mapDespesas[chaveDespesa] = [ naturezaDescricao: tipoExtra,
                                        valorDespesaDia: valorDia,
                                        valorDespesaMes: valorMes,
                                        valorDespesaAno: itemClassifDespesaExtra.valor ]
      }

    }

  } // FIM DO FOR NOS MESES



for(map in mapDespesas.sort{a, b -> b.key.tipoRegistro <=> a.key.tipoRegistro ?: 
                                    a.key.naturezaNumero <=> b.key.naturezaNumero}) {

  fonte.inserirLinha([

    naturezaNumero: ( map.key.tipoRegistro == "ORCAMENTARIA" ? utilitarios.formatarCampo(mascaraNaturezaDespesa, map.key.naturezaNumero) : "" ),
    naturezaDescricao: map.value.naturezaDescricao,
    valorDespesaDia: Numeros.arredonda(map.value.valorDespesaDia,2),
    valorDespesaMes: Numeros.arredonda(map.value.valorDespesaMes,2),
    valorDespesaAno: Numeros.arredonda(map.value.valorDespesaAno,2),
    tipoRegistro: ( map.key.tipoRegistro == "ORCAMENTARIA" ? "1" : "2" ),
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao

  ])

}

retornar fonte
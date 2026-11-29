dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio;
entidade = "" + parametros.idEntidade;
dadosTransparencia = Dados.contabilidade.v1.dadoTransparencia;

mapaExclusao = [:]; 
mapaInclusao = [:]; 
filtroDados = [:];

/*
se(dhUltimoEnvio.tamanho > 0) {
  fields = "entidade.id, operacao, idDocumento, mapChaveExclusao, dataHoraAlteracao,tipoDocumento";
  filtro = "entidade.id = " + entidade + " and tipoDocumento in ('RETENCAO_LIQUIDACAO','ANULACAO_RETENCAO_LIQUIDACAO','RETENCAO_PAGAMENTO',"+
					"'ANULACAO_RETENCAO_PAGAMENTO','RECEITA_DEVOLUCAO_RECEITA','RETENCAO_DESPESA_EXTRA')";
  filtro = filtro + " and dataHoraAlteracao <= '$dhUltimoEnvio'";
  dados = dadosTransparencia.busca(criterio: filtro, campos: fields);
  percorrer(dados){item ->
    se(item.mapChaveExclusao.exercicio != "" && item.mapChaveExclusao.natureza != "" && item.mapChaveExclusao.data >= dataPrimeiroEnvio){
      chaveInclusao = [
        exercicio: item.mapChaveExclusao.exercicio,
        numeroNatureza: item.mapChaveExclusao.natureza
      ];
      mapaInclusao[chaveInclusao] = "";
      chave = [
        exercicioExclusao: item.mapChaveExclusao.exercicio,
        numeroNatureza: item.mapChaveExclusao.natureza,
        dataExclusao: item.mapChaveExclusao.data
      ];
      mapaExclusao[chave] = "";
    }
  }
  
  totalLotes = 0;
  quantidadePorLote = 20;
  contadorIncluir = 0;
  itensInserir = "";
  varAno = "";
  mapaInclusao.each{ k, v ->
    contadorIncluir++;
    se (itensInserir.tamanho > 0) {
      itensInserir = itensInserir + ' or '
    }
    itensInserir += "(varAno="+k.exercicio+" and varNumero='" + k.numeroNatureza+"')";
    se (contadorIncluir == quantidadePorLote) {
      contadorIncluir = 0;
      totalLotes++;
      filtroDados[totalLotes] = "varEntidade = " + entidade + " and ("+itensInserir+")";
      itensInserir = "";
    }
  }
  se (itensInserir.tamanho > 0) {
    totalLotes++;
    filtroDados[totalLotes] = "varEntidade = " + entidade + " and ("+itensInserir+")";
  }
} senao {
  filtroDados[1] = "varEntidade = " + entidade + " and varNumero is not null";
}
*/

filtroDados[1] = "varEntidade = " + entidade + " and varNumero is not null";
mapaDados = [:];

/********************************************************************************************************/
/* RETENÇÕES DE LIQUIDAÇÕES*/ 
/********************************************************************************************************/
retencoesLiquidacoes = Dados.contabilidade.v1.retencoes.liquidacoes;
campos = "liquidacao.exercicio.ano,retencaoVinculo.retencaoExercicio.receita.natureza.numero,liquidacao.data,retencaoVinculo.valor";
filtroDados.each{ id, filtro -> 
  criterio = "liquidacao.data >= $dataPrimeiroEnvio and "+filtro.substituir("varEntidade","retencaoVinculo.entidade.id")
  .substituir("varAno","liquidacao.exercicio.ano")
  .substituir("varNumero","retencaoVinculo.retencaoExercicio.receita.natureza.numero");
  //imprimir criterio;
  percorrer(retencoesLiquidacoes.busca(campos:campos,criterio:criterio)){ item -> 
    chave = [
      ano: item.liquidacao.exercicio.ano,
      natureza: item.retencaoVinculo.retencaoExercicio.receita.natureza.numero,
      data: item.liquidacao.data.formatar('yyyy-MM-dd')
    ];
    //imprimir "ret liq: " + chave;
    se(!mapaDados[chave]) {
      mapaDados[chave] = [
        valor: 0
      ]
    }
    wValor = mapaDados[chave].valor + Numeros.arredonda(item.retencaoVinculo.valor ,2);
    mapaDados[chave] = [
      valor: wValor
    ]
    //imprimir "1-"+item +" --- "+ mapaDados[chave];
  }
}
/********************************************************************************************************/
/* RETENÇÕES DE ANULAÇÕES DE LIQUIDAÇÕES*/ 
/********************************************************************************************************/
/*anulaRetencoesLiquidacoes = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;
campos = "anulacao.anulacao.exercicio.ano,anulacao.anulacao.data,anulacao.anulacao.valor,retencaoVinculo.retencaoExercicio.receita.natureza.numero,retencaoVinculo.valor";
filtroDados.each{ id, filtro -> 
  criterio = "anulacao.data >= $dataPrimeiroEnvio and "+filtro.substituir("varEntidade","anulacao.entidade.id")
  .substituir("varAno","anulacao.exercicio.ano")
  .substituir("varNumero","retencaoVinculo.retencaoExercicio.receita.natureza.numero");
  //imprimir criterio;
  percorrer(anulaRetencoesLiquidacoes.busca(campos:campos,criterio:criterio)){ item -> 
    chave = [
      ano: item.anulacao.anulacao.exercicio.ano,
      natureza: item.retencaoVinculo.retencaoExercicio.receita.natureza.numero,
      data: item.anulacao.anulacao.data.formatar('yyyy-MM-dd')
    ];
    //imprimir "ret anl liq: " + chave;
    se(!mapaDados[chave]) {
      mapaDados[chave] = [
        valor: 0
      ]
    }
    wValor = mapaDados[chave].valor - Numeros.arredonda(item.retencaoVinculo.valor ,2);
    mapaDados[chave] = [
      valor: wValor
    ]
    //imprimir "2-"+item +" --- "+ mapaDados[chave];
  }
}*/
/********************************************************************************************************/
/* RECEITAS DAS DEVOLUÇÕES*/ 
/********************************************************************************************************/
receitasDevolucoes = Dados.contabilidade.v1.receitasDevolucoes;
campos = "exercicio.ano,receita.natureza.numero,devolucao.baixa.data,valor";
filtroDados.each{ id, filtro -> 
  criterio = "devolucao.baixa.data >= $dataPrimeiroEnvio and "+filtro.substituir("varEntidade","entidade.id")
  .substituir("varAno","exercicio.ano")
  .substituir("varNumero","receita.natureza.numero");
  //imprimir criterio;
  percorrer(receitasDevolucoes.busca(campos:campos,criterio:criterio)){ item -> 
    chave = [
      ano: item.exercicio.ano,
      natureza: item.receita.natureza.numero,
      data: item.devolucao.baixa.data.formatar('yyyy-MM-dd')
    ];
    //imprimir "rec dev: " + chave;
    se(!mapaDados[chave]) {
      mapaDados[chave] = [
        valor: 0
      ]
    }
    wValor = mapaDados[chave].valor - Numeros.arredonda(item.valor ,2);
    mapaDados[chave] = [
      valor: wValor
    ]
    //imprimir "3-"+item +" --- "+ mapaDados[chave];
  }
}
/********************************************************************************************************/
/* RETENÇÕES DE PAGAMENTOS*/ 
/********************************************************************************************************/
retencoesPagamentos = Dados.contabilidade.v1.retencoes.pagamentos;
campos = "pagamento.exercicio.ano,retencaoVinculo.retencaoExercicio.receita.natureza.numero,pagamento.data,retencaoVinculo.valor";
filtroDados.each{ id, filtro -> 
  criterio = "pagamento.data >= $dataPrimeiroEnvio and "+filtro.substituir("varEntidade","retencaoVinculo.entidade.id")
  .substituir("varAno","pagamento.exercicio.ano")
  .substituir("varNumero","retencaoVinculo.retencaoExercicio.receita.natureza.numero");
  //imprimir criterio;
  percorrer(retencoesPagamentos.busca(campos:campos,criterio:criterio)){ item -> 
    chave = [
      ano: item.pagamento.exercicio.ano,
      natureza: item.retencaoVinculo.retencaoExercicio.receita.natureza.numero,
      data: item.pagamento.data.formatar('yyyy-MM-dd')
    ];
    //imprimir "ret pag: " + chave;
    se(!mapaDados[chave]) {
      mapaDados[chave] = [
        valor: 0
      ]
    }
    wValor = mapaDados[chave].valor + Numeros.arredonda(item.retencaoVinculo.valor ,2);
    mapaDados[chave] = [
      valor: wValor
    ]
    //imprimir "4-"+item +" --- "+ mapaDados[chave];
  }
}

/********************************************************************************************************/
/* RETENÇÕES DE ANULAÇÕES DE PAGAMENTOS e LIQUIDAÇÕES*/ 
/********************************************************************************************************/
retencoesAnulacaoPagamentos = Dados.contabilidade.v1.retencoes.anulacoes;
campos = "anulacao.exercicio.ano,anulacao.data,retencaoVinculo.retencaoExercicio.receita.natureza.numero,retencaoVinculo.valor";

filtroDados.each{ id, filtro -> 
  criterio = "anulacao.data >= $dataPrimeiroEnvio and "+filtro.substituir("varEntidade","anulacao.entidade.id")
  .substituir("varAno","anulacao.exercicio.ano")
  .substituir("varNumero","retencaoVinculo.retencaoExercicio.receita.natureza.numero");
  //imprimir criterio;
  percorrer(retencoesAnulacaoPagamentos.busca(campos:campos,criterio:criterio)){ item -> 
    chave = [
      ano: item.anulacao.exercicio.ano,
      natureza: item.retencaoVinculo.retencaoExercicio.receita.natureza.numero,
      data: item.anulacao.data.formatar('yyyy-MM-dd')
    ];
    //imprimir "ret anl pag: " + chave;
    se(!mapaDados[chave]) {
      mapaDados[chave] = [
        valor: 0
      ]
    }
    wValor = mapaDados[chave].valor - Numeros.arredonda(item.retencaoVinculo.valor ,2);
    mapaDados[chave] = [
      valor: wValor
    ]
    //imprimir "5-"+item +" --- "+ mapaDados[chave];
  }
}

/********************************************************************************************************/
/* RETENÇÕES DE DESPESAS EXTRAS*/ 
/********************************************************************************************************/
retencoesDespesaExtra = Dados.contabilidade.v1.retencoes.despesasExtras;
campos = "despesaExtra.exercicio.ano,retencaoVinculo.retencaoExercicio.receita.natureza.numero,despesaExtra.baixa.data,retencaoVinculo.valor";
filtroDados.each{ id, filtro -> 
  criterio = "despesaExtra.baixa.data >= $dataPrimeiroEnvio and "+filtro.substituir("varEntidade","retencaoVinculo.entidade.id")
  .substituir("varAno","despesaExtra.exercicio.ano")
  .substituir("varNumero","retencaoVinculo.retencaoExercicio.receita.natureza.numero");
  imprimir criterio;
  percorrer(retencoesDespesaExtra.busca(campos:campos,criterio:criterio)){ item -> 
    chave = [
      ano: item.despesaExtra.exercicio.ano,
      natureza: item.retencaoVinculo.retencaoExercicio.receita.natureza.numero,
      data: item.despesaExtra.baixa.data.formatar('yyyy-MM-dd')
    ];
    //imprimir "ret pag: " + chave;
    se(!mapaDados[chave]) {
      mapaDados[chave] = [
        valor: 0
      ]
    }
    wValor = mapaDados[chave].valor + Numeros.arredonda(item.retencaoVinculo.valor ,2);
    mapaDados[chave] = [
      valor: wValor
    ]
    //imprimir "5-"+item +" --- "+ mapaDados[chave];
  }
}

//imprimir '----';
/********************************************************************************************************/
// GERA OS DADOS NO ARQUIVO
/********************************************************************************************************/
escreveArquivo = Arquivo.novo("receita_diario_lanc.txt", 'txt', [encoding: 'iso-8859-1']);
escreveArquivo.escrever("/");
escreveArquivo.novaLinha();
escreveArquivo.escrever("Dados_Arrecadacoes_Lanc");
escreveArquivo.novaLinha();
escreveArquivo.escrever("Ano;Rubrica;DataLanc;Arrecadado;DataControle;Operacao");
escreveArquivo.novaLinha();

/*
mapaExclusao.each{ k, v ->
  escreveArquivo.escrever("$k.exercicioExclusao;4$k.numeroNatureza;$k.dataExclusao;;D");
  escreveArquivo.novaLinha();
}
*/
mapaDados.each{ k,j ->
  escreveArquivo.escrever("$k.ano;4$k.natureza;$k.data;$j.valor;$dataPrimeiroEnvio;I");
  escreveArquivo.novaLinha();
}

Resultado.arquivo(escreveArquivo);
retornar escreveArquivo;

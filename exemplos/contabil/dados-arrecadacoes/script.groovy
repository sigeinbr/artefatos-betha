dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
entidade = "" + parametros.idEntidade;
anoEnvio = Numeros.numero(Caracteres.esquerda(dataPrimeiroEnvio, 4));
mesGeracao = Caracteres.subTexto(dataPrimeiroEnvio, 5, 2);
dtInicioExercicio = Datas.data(anoEnvio, 01, 01).formatar('yyyy-MM-dd');


/***********************
Criação do Arquivo
************************/
escreveMovimentoArrecadacao = Arquivo.novo("dados_arrecadacoes.txt", 'txt', [encoding: 'iso-8859-1' ]);
escreveMovimentoArrecadacao.escrever("/");
escreveMovimentoArrecadacao.novaLinha();
escreveMovimentoArrecadacao.escrever("Dados_Arrecadacoes");
escreveMovimentoArrecadacao.novaLinha();
escreveMovimentoArrecadacao.escrever("Ano;Mes;Rubrica;Orcado;OrcadoAtualizado;ArrecadadoMes;ArrecadadoAteMes;Recurso;DescricaoRecurso;Operacao");
escreveMovimentoArrecadacao.novaLinha();

/****************************************************
Geração dos dados operação de exclusão
*****************************************************/
dadoTransparencia = Dados.contabilidade.v1.dadoTransparencia;

fields = "entidade.id, operacao, idDocumento, mapChaveExclusao, dataHoraAlteracao";
//filtro = "entidade.id = $entidade and tipoDocumento in ('RECEITA','ALTERACAO_ORCAMENTARIA_RECEITA')";
filtro = "entidade.id = $entidade and tipoDocumento in ('RECEITA','ALTERACAO_ORCAMENTARIA_RECEITA') and dataHoraAlteracao >= '${dataPrimeiroEnvio.concat("T00:00:00")}'";
// imprimir filtro

dados = dadoTransparencia.busca(criterio: filtro, campos: fields);
mapaArrecadacoesExcluir = [:];

percorrer(dados){item ->
  if(Numeros.numero(Caracteres.esquerda(item.mapChaveExclusao.data, 4)) < anoEnvio){
    continuar();
  }
  se (item.mapChaveExclusao.natureza != ''){
    chave = [
      exercicioAno: item.mapChaveExclusao.exercicio,
      rubrica: "4"+item.mapChaveExclusao.natureza
    ];
    mapaArrecadacoesExcluir[chave] = "";
  }
}

mapaArrecadacoesExcluir.each{ k, v ->
  percorrer(1..12){mes ->
    escreveMovimentoArrecadacao.escrever("$k.exercicioAno;$mes;$k.rubrica;;;;;;;D");
    escreveMovimentoArrecadacao.novaLinha();
  }
}

/****************************************************
Geração dos dados operação de inclusão
*****************************************************/

// declarando um mapa
mapaArrecadacoes = [:];

movimentacaoContabilReceitaNatureza = Dados.contabilidade.v1.movimentacaoContabilReceitaNatureza;
camposReceitaNatureza  = "id,exercicio.ano,entidade.id,mes,receita.id,"
camposReceitaNatureza += "naturezaReceita.id,naturezaReceita.numero,naturezaReceita.descricao,receita.natureza.id,"
camposReceitaNatureza += "recurso.numero,recurso.descricao,"
camposReceitaNatureza += "valorOrcado,valorOrcadoAtualizado,valorArrecadado,valorArrecadadoAteMes";
criterioReceitaNatureza = "exercicio.ano >= $anoEnvio and entidade.id = $entidade"; //  and naturezaReceita.tipo = 'ANALITICO'";
//imprimir camposReceitaNatureza;
//imprimir criterioReceitaNatureza;
// ordem = "exercicio.ano asc, mes, despesa.organograma.numero asc asc";

percorrer(movimentacaoContabilReceitaNatureza.busca(campos:camposReceitaNatureza,criterio:criterioReceitaNatureza,odernacao:"exercicio.ano,item.mes,naturezaReceita.numero asc")){ item -> 

  se (item.naturezaReceita.tipo == 'ANALITICO' || item.naturezaReceita.id == item.receita.natureza.id){
    chave = [
      entidade: item.entidade.id,
      exercicioAno: item.exercicio.ano,
      mesGeracao: item.mes,
      rubrica: "4"+item.naturezaReceita.numero,
      recurso: '',
      recursoDescricao: ''
    ];
    
    se(!mapaArrecadacoes[chave]) {
      mapaArrecadacoes[chave] = [
        valorOrcado: 0,
        valorOrcadoAtualizado: 0,
        valorArrecadado: 0,
        valorArrecadadoAteMes: 0
      ]
    }
    
    wValorOrcado = mapaArrecadacoes[chave].valorOrcado + Numeros.arredonda(item.valorOrcado ,2);
    wvalorOrcadoAtualizado = mapaArrecadacoes[chave].valorOrcadoAtualizado + Numeros.arredonda(item.valorOrcadoAtualizado,2);
    wvalorArrecadado = mapaArrecadacoes[chave].valorArrecadado + Numeros.arredonda(item.valorArrecadado ,2);
    wvalorArrecadadoAteMes = mapaArrecadacoes[chave].valorArrecadadoAteMes + Numeros.arredonda(item.valorArrecadadoAteMes ,2);
    
    mapaArrecadacoes[chave] = [
      valorOrcado: wValorOrcado,
      valorOrcadoAtualizado: wvalorOrcadoAtualizado,
      valorArrecadado: wvalorArrecadado,
      valorArrecadadoAteMes: wvalorArrecadadoAteMes
    ]
  }
}

//imprimir mapaArrecadacoes;
mapaArrecadacoes.each{ k, v ->
// imprimir "Ano;Mes;Rubrica;Orcado;OrcadoAtualizado;ArrecadadoMes;ArrecadadoAteMes;Recurso;DescricaoRecurso"
  escreveMovimentoArrecadacao.escrever("$k.exercicioAno;$k.mesGeracao;$k.rubrica;$v.valorOrcado;$v.valorOrcadoAtualizado;$v.valorArrecadado;$v.valorArrecadadoAteMes;${k.recurso.take(19)};$k.recursoDescricao;I");
  escreveMovimentoArrecadacao.novaLinha();
}

Resultado.arquivo(escreveMovimentoArrecadacao);
retornar escreveMovimentoArrecadacao;

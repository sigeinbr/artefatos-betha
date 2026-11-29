dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
entidade = "" + parametros.idEntidade;
anoEnvio = Numeros.numero(Caracteres.esquerda(dataPrimeiroEnvio, 4));
mesGeracao = Caracteres.subTexto(dataPrimeiroEnvio, 5, 2);
dtInicioExercicio = Datas.data(anoEnvio, 01, 01).formatar('yyyy-MM-dd');

/***********************
Criação do Arquivo
************************/
escreveMovimentoOrgao = Arquivo.novo("orgaos.txt");
escreveMovimentoOrgao.escrever("/");
escreveMovimentoOrgao.novaLinha();
escreveMovimentoOrgao.escrever("Dados_Orgao");
escreveMovimentoOrgao.novaLinha();
escreveMovimentoOrgao.escrever("Ano;Mes;Orgao;Orcado;Suplementado;Anulado;EmpenhadoMes;EmpenhadoAteMes");
escreveMovimentoOrgao.novaLinha();

/***********************
Construção do Arquivo
************************/

// Atribui os dados da fonte de dados a uma variavel
movimentacaoContabilDespesaNatureza = Dados.contabilidade.v1.movimentacaoContabilDespesaNatureza;
campos = "id,exercicio.ano,entidade.id,mes,despesa.id,naturezaDespesa,despesa.organograma.numero,"+
  "valorOrcado,valorCreditoAlteracaoOrcamentaria,valorOrigemAlteracaoOrcamentaria,valorEmpenhado,valorEmpenhadoAteMes";
criterio = "exercicio.ano >= $anoEnvio and entidade.id = $entidade and naturezaDespesaEmpenho.id is null";

// ordem = "exercicio.ano asc, mes, despesa.organograma.numero asc asc";

// declarando um mapa
mapaOrganogramas = [:];

percorrer(movimentacaoContabilDespesaNatureza.busca(campos:campos,criterio:criterio/*,odernacao:ordem*/)){ item -> 
  
  chave = [
    entidade: item.entidade.id,
    exercicioAno: item.exercicio.ano,
    mesGeracao: item.mes,
    numOrgao: Caracteres.esquerda(item.despesa.organograma.numero,2)
  ];
  
  se(!mapaOrganogramas[chave]) {
    mapaOrganogramas[chave] = [
      valorOrcado: 0,
      valorSuplementado: 0,
      valorAnulado: 0,
      valorEmpenhadoMes: 0,
      valorEmpenhadoAteMes: 0
    ]
  }
  
  wValorOrcado = mapaOrganogramas[chave].valorOrcado + Numeros.arredonda(item.valorOrcado ,2);
  wValorSuplementado = mapaOrganogramas[chave].valorSuplementado + Numeros.arredonda(item.valorCreditoAlteracaoOrcamentaria ,2);
  wValorAnulado = mapaOrganogramas[chave].valorAnulado + Numeros.arredonda(item.valorOrigemAlteracaoOrcamentaria ,2);
  wValorEmpenhadoMes = mapaOrganogramas[chave].valorEmpenhadoMes + Numeros.arredonda(item.valorEmpenhado ,2);
  wValorEmpenhadoAteMes = mapaOrganogramas[chave].valorEmpenhadoAteMes + Numeros.arredonda(item.valorEmpenhadoAteMes ,2);
  
  mapaOrganogramas[chave] = [
    valorOrcado: wValorOrcado,
    valorSuplementado: wValorSuplementado,
    valorAnulado: wValorAnulado,
    valorEmpenhadoMes: wValorEmpenhadoMes,
    valorEmpenhadoAteMes: wValorEmpenhadoAteMes
  ]
  
}

//imprimir mapaOrganogramas;
mapaOrganogramas.each{ k, v ->
//  imprimir "$k.exercicioAno;$k.mesGeracao;$k.numOrgao;$v.valorOrcado;$v.valorSuplementado;$v.valorAnulado;$v.valorEmpenhadoMes;$v.valorEmpenhadoAteMes";
  escreveMovimentoOrgao.escrever("$k.exercicioAno;$k.mesGeracao;$k.numOrgao;$v.valorOrcado;$v.valorSuplementado;$v.valorAnulado;$v.valorEmpenhadoMes;$v.valorEmpenhadoAteMes");
  escreveMovimentoOrgao.novaLinha();
}

Resultado.arquivo(escreveMovimentoOrgao);
retornar escreveMovimentoOrgao;


dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
entidade = "" + parametros.idEntidade;
anoEnvio = Numeros.numero(Caracteres.esquerda(dataPrimeiroEnvio, 4));
mesGeracao = Caracteres.subTexto(dataPrimeiroEnvio, 5, 2);
dtInicioExercicio = Datas.data(anoEnvio, 01, 01).formatar('yyyy-MM-dd');

/***********************
Criação do Arquivo
************************/
escreveUnidades = Arquivo.novo("dados_proj_atv.txt", 'txt', [encoding: 'iso-8859-1' ]);
escreveUnidades.escrever("/");
escreveUnidades.novaLinha();
escreveUnidades.escrever("Dados_Proj_Atv");
escreveUnidades.novaLinha();
escreveUnidades.escrever("Ano;Mes;Orgao;Unidade;Funcao;Programa;Proj_Atv;Desc_Proj_Atv;Orcado;Suplementado;Anulado;EmpenhadoMes;EmpenhadoAteMes");
escreveUnidades.novaLinha();

/***********************
Construção do Arquivo
************************/

// Atribui os dados da fonte de dados a uma variavel
movimentacaoContabilDespesaNatureza = Dados.contabilidade.v1.movimentacaoContabilDespesaNatureza;
campos = "id,exercicio.ano,entidade.id,mes,despesa.id,naturezaDespesa,despesa.organograma.numero,despesa.funcao.numero,despesa.programa.numero,"+
  "despesa.acao.numero,despesa.acao.descricao,"+
  "valorOrcado,valorCreditoAlteracaoOrcamentaria,valorOrigemAlteracaoOrcamentaria,valorEmpenhado,valorEmpenhadoAteMes";
criterio = "exercicio.ano >= $anoEnvio and entidade.id = $entidade and naturezaDespesaEmpenho.id is null";

// declarando um mapa
mapaDados = [:];

percorrer(movimentacaoContabilDespesaNatureza.busca(campos:campos,criterio:criterio)){ item -> 
  
  chave = [
    entidade: item.entidade.id,
    exercicioAno: item.exercicio.ano,
    mesGeracao: item.mes,
    numOrgao: Caracteres.esquerda(item.despesa.organograma.numero,2),
    numUnidade: Caracteres.subTexto(item.despesa.organograma.numero, 2, 3),    
    numFuncao: item.despesa.funcao.numero,
    numPrograma: item.despesa.programa.numero,
    numProjAtv: item.despesa.acao.numero,
    numDescrProjAtv: item.despesa.acao.descricao.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","").substituir("’","'").substituir("...",".").substituir("..",".")
  ];
  
  se(!mapaDados[chave]) {
    mapaDados[chave] = [
      valorOrcado: 0,
      valorSuplementado: 0,
      valorAnulado: 0,
      valorEmpenhadoMes: 0,
      valorEmpenhadoAteMes: 0
    ]
  }
  
  wValorOrcado = mapaDados[chave].valorOrcado + Numeros.arredonda(item.valorOrcado ,2);
  wValorSuplementado = mapaDados[chave].valorSuplementado + Numeros.arredonda(item.valorCreditoAlteracaoOrcamentaria ,2);
  wValorAnulado = mapaDados[chave].valorAnulado + Numeros.arredonda(item.valorOrigemAlteracaoOrcamentaria ,2);
  wValorEmpenhadoMes = mapaDados[chave].valorEmpenhadoMes + Numeros.arredonda(item.valorEmpenhado ,2);
  wValorEmpenhadoAteMes = mapaDados[chave].valorEmpenhadoAteMes + Numeros.arredonda(item.valorEmpenhadoAteMes ,2);
  
  mapaDados[chave] = [
    valorOrcado: wValorOrcado,
    valorSuplementado: wValorSuplementado,
    valorAnulado: wValorAnulado,
    valorEmpenhadoMes: wValorEmpenhadoMes,
    valorEmpenhadoAteMes: wValorEmpenhadoAteMes
  ]
}

//imprimir mapaDados;
mapaDados.each{ k, v ->
  dados = "$k.exercicioAno;$k.mesGeracao;$k.numOrgao;$k.numUnidade;$k.numFuncao;$k.numPrograma;$k.numProjAtv;$k.numDescrProjAtv;"+
    "$v.valorOrcado;$v.valorSuplementado;$v.valorAnulado;$v.valorEmpenhadoMes;$v.valorEmpenhadoAteMes";
  //imprimir dados;
  escreveUnidades.escrever(dados);
  escreveUnidades.novaLinha();
}

Resultado.arquivo(escreveUnidades);
retornar escreveUnidades;


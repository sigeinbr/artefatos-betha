dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
entidade = "" + parametros.idEntidade;
anoEnvio = Numeros.numero(Caracteres.esquerda(dataPrimeiroEnvio, 4));
mesGeracao = Caracteres.subTexto(dataPrimeiroEnvio, 5, 2);
dtInicioExercicio = Datas.data(anoEnvio, 01, 01).formatar('yyyy-MM-dd');

/***********************
Criação do Arquivo
************************/
escreveUnidades = Arquivo.novo("dados_unidades.txt", 'txt', [encoding: 'iso-8859-1' ]);
escreveUnidades.escrever("/");
escreveUnidades.novaLinha();
escreveUnidades.escrever("Dados_Unidades");
escreveUnidades.novaLinha();
escreveUnidades.escrever("Ano;Mes;Orgao;Unidade;Orcado;Suplementado;Anulado;EmpenhadoMes;EmpenhadoAteMes");
escreveUnidades.novaLinha();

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
mapaUnidades = [:];

percorrer(movimentacaoContabilDespesaNatureza.busca(campos:campos,criterio:criterio)){ item -> 
  
  chave = [
    entidade: item.entidade.id,
    exercicioAno: item.exercicio.ano,
    mesGeracao: item.mes,
    numOrgao: Caracteres.esquerda(item.despesa.organograma.numero,2),
    numUnidade: Caracteres.subTexto(item.despesa.organograma.numero, 2, 3)    
  ];
  
  se(!mapaUnidades[chave]) {
    mapaUnidades[chave] = [
      valorOrcado: 0,
      valorSuplementado: 0,
      valorAnulado: 0,
      valorEmpenhadoMes: 0,
      valorEmpenhadoAteMes: 0
    ]
  }
  
  wValorOrcado = mapaUnidades[chave].valorOrcado + Numeros.arredonda(item.valorOrcado ,2);
  wValorSuplementado = mapaUnidades[chave].valorSuplementado + Numeros.arredonda(item.valorCreditoAlteracaoOrcamentaria ,2);
  wValorAnulado = mapaUnidades[chave].valorAnulado + Numeros.arredonda(item.valorOrigemAlteracaoOrcamentaria ,2);
  wValorEmpenhadoMes = mapaUnidades[chave].valorEmpenhadoMes + Numeros.arredonda(item.valorEmpenhado ,2);
  wValorEmpenhadoAteMes = mapaUnidades[chave].valorEmpenhadoAteMes + Numeros.arredonda(item.valorEmpenhadoAteMes ,2);
  
  mapaUnidades[chave] = [
    valorOrcado: wValorOrcado,
    valorSuplementado: wValorSuplementado,
    valorAnulado: wValorAnulado,
    valorEmpenhadoMes: wValorEmpenhadoMes,
    valorEmpenhadoAteMes: wValorEmpenhadoAteMes
  ]
}

//imprimir mapaUnidades;
mapaUnidades.each{ k, v ->
//  imprimir "$k.exercicioAno;$k.mesGeracao;$k.numOrgao;$k.numUnidade;$v.valorOrcado;$v.valorSuplementado;$v.valorAnulado;$v.valorEmpenhadoMes;$v.valorEmpenhadoAteMes";
  escreveUnidades.escrever("$k.exercicioAno;$k.mesGeracao;$k.numOrgao;$k.numUnidade;$v.valorOrcado;$v.valorSuplementado;$v.valorAnulado;$v.valorEmpenhadoMes;$v.valorEmpenhadoAteMes");
  escreveUnidades.novaLinha();
}

Resultado.arquivo(escreveUnidades);
retornar escreveUnidades;


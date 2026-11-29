/*******************************************************************************************************************************
	VARIÁVEIS E PARÂMETROS
*******************************************************************************************************************************/
p_consolidado		= parametros.p_consolidado.selecionado.valor;
p_entidades 		= parametros.p_entidades?.selecionados?.valor?:nulo;
p_despesas	 		= parametros.p_despesas?.selecionados?.valor?:nulo;
p_naturezas	 		= parametros.p_naturezas?.selecionados?.valor?:nulo;
p_tipoRecurso		= parametros.p_tipoRecurso.selecionado.valor;
p_recursos			= parametros.p_recursos?.selecionados?.valor?:nulo;
p_organogramas		= parametros.p_organogramas?.selecionados?.valor?:nulo;
p_programas 		= parametros.p_programas?.selecionados?.valor?:nulo;
p_acoes 			= parametros.p_acoes?.selecionados?.valor?:nulo;
p_funcoes 			= parametros.p_funcoes?.selecionados?.valor?:nulo;
p_subfuncoes 		= parametros.p_subfuncoes?.selecionados?.valor?:nulo;
p_credores 			= parametros.p_credores?.selecionados?.valor?:nulo;
p_especTCE			= parametros.p_especTCE?.selecionados?.valor?:nulo;
p_naturezasIgnorar 	= parametros.p_naturezasIgnorar?.selecionados?.valor?:nulo;
p_recursosIgnorar 	= parametros.p_recursosIgnorar?.selecionados?.valor?:nulo;
p_dataInicio		= parametros.p_dataInicio.valor;
p_dataFim			= parametros.p_dataFim.valor;
p_retencao			= parametros.p_retencao?.selecionados?.valor?:nulo;
p_retencoesIgnorar  = parametros.p_retencoesIgnorar?.selecionados?.valor?:nulo;
p_situacao			= parametros.p_situacao?.selecionados?.valor?:nulo;
listaDados 			= [];

// pegando os parametros orçamentários do exercicio
utilitarios 				= Scripts.utilitarios_contabil_cloud.importar();
configuracoesOrcamentarias 	= utilitarios.configuracoesCloud(p_dataInicio.ano());

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

// pegando as formatações das mascaras de configurações do sistema
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

esquema = [ 
  entidade: Esquema.caracter,
  empenhoNumero: Esquema.caracter,
  empenhoData: Esquema.data,
  empenhoValor: Esquema.numero,
  empenhoCredor: Esquema.caracter,
  liquidacaoNumero: Esquema.caracter,
  liquidacaoData: Esquema.data,
  liquidacaoValor: Esquema.numero,
  despesaNumero: Esquema.caracter,
  naturezaNumero: Esquema.caracter,
  recursoNumero: Esquema.caracter,
  recursoDescricao: Esquema.caracter,
  programaNumero: Esquema.caracter,
  organogramaNumero: Esquema.caracter,
  funcaoNumero: Esquema.caracter,
  subFuncaoNumero: Esquema.caracter,
  acaoNumero: Esquema.caracter,
  retencaoDescricao: Esquema.caracter,
  retencaoValor: Esquema.numero,
  retencaoStatus: Esquema.caracter,
  despesaExtraNumero: Esquema.caracter,
  despesaExtraData: Esquema.data
];

fonte = Dados.dinamico.v2.novo(esquema);
critRetencoes = "liquidacao.data >= ${p_dataInicio.format("yyyy-MM-dd")} and liquidacao.data <= ${p_dataFim.format("yyyy-MM-dd")}";

/*******************************************************************************************************************************
	DEFINIÇÃO DE FILTROS
*******************************************************************************************************************************/
se(p_entidades && p_consolidado == "N"){
  p_entidades = p_entidades.join(", ");
  critRetencoes += " and liquidacao.entidade.id in ($p_entidades)"
}

se(p_despesas){
  p_despesas = p_despesas.join(", ");
  critRetencoes += " and liquidacao.despesa.numero in ($p_despesas)"
}

se(p_naturezas){
 critRetencoes += " and (";
 percorrer(p_naturezas){ item ->  
   nE = (""+item).expressao(~/0+$/).substituirPor("");
   nO = item.esquerda(4);
   se(indice == 0){
 	critRetencoes += "((liquidacao.empenho.natureza.numero like '$nE%')";
    critRetencoes += " or (liquidacao.empenho.despesa.natureza.numero like '$nO%'))"; 
   } senao {
 	critRetencoes += " or ((liquidacao.empenho.natureza.numero like '$nE%')";
    critRetencoes += " or (liquidacao.empenho.despesa.natureza.numero like '$nO%'))";         
   }
 }
 critRetencoes += ")";
}

se(p_naturezasIgnorar){
 critRetencoes += " and (";
 percorrer(p_naturezasIgnorar){ item ->  
   nE = (""+item).expressao(~/0+$/).substituirPor("");
   nO = item.esquerda(4);
   se(indice == 0){
 	critRetencoes += "((liquidacao.empenho.natureza.numero like '$nE%')";
    critRetencoes += " or (liquidacao.empenho.despesa.natureza.numero like '$nO%'))"; 
   } senao {
 	critRetencoes += " or ((liquidacao.empenho.natureza.numero like '$nE%')";
    critRetencoes += " or (liquidacao.empenho.despesa.natureza.numero like '$nO%'))";         
   }
 }
 critRetencoes += ")";
}

se(p_recursos){
  p_recursos = p_recursos.join(", ");
  critRetencoes += " and liquidacao.empenho.recursoVinculo.recurso.id in ($p_recursos)";
}

se(p_recursosIgnorar){
  p_recursosIgnorar = p_recursosIgnorar.join(", ");
  critRetencoes += " and liquidacao.empenho.recursoVinculo.recurso.id not in ($p_recursosIgnorar)";
}

se(p_organogramas){
  p_organogramas = p_organogramas.join(", ");
  critRetencoes += " and liquidacao.empenho.despesa.organograma.id in ($p_organogramas)";
}

se(p_programas){
  p_programas = p_programas.join(", ");
  critRetencoes += " and liquidacao.empenho.despesa.programa.id in ($p_programas)";
}

se(p_acoes){
  p_acoes = p_acoes.join(", ");
  critRetencoes += " and liquidacao.empenho.despesa.acao.id in ($p_acoes)";
}

se(p_funcoes){
  p_funcoes = p_funcoes.join(", ");
  critRetencoes += " and liquidacao.empenho.despesa.funcao.id in ($p_funcoes)";
}

se(p_subfuncoes){
  p_subfuncoes = p_subfuncoes.join(", ");
  critRetencoes += " and liquidacao.empenho.despesa.subfuncao.id in ($p_subfuncoes)";
}

se(p_credores){
  p_credores = p_credores.join(", ");
  critRetencoes += " and liquidacao.empenho.credor.id in ($p_credores)";
}

se(p_especTCE){
 critRetencoes += " and (";
 percorrer(p_especTCE){ item ->  
   n = item;
   se(indice == 0){
 	critRetencoes += "liquidacao.empenho.recursoVinculo.recurso.numero like '__$n%'";          
   } senao {
 	critRetencoes += " or liquidacao.empenho.recursoVinculo.recurso.numero like '__$n%'";          
   }
 }
 critRetencoes += ")";  
}

se(p_retencao){
  critRetencoes += " and retencaoVinculo.retencaoExercicio.id in (${p_retencao.join(", ")})"; 
}

se(p_retencoesIgnorar){
  critRetencoes += " and retencaoVinculo.retencaoExercicio.id not in (${p_retencoesIgnorar.join(", ")})"; 
}

imprimir "critRetencoes: $critRetencoes"

/*******************************************************************************************************************************
	BUSCA DE DADOS
*******************************************************************************************************************************/
dadosRetencoes = Dados.contabilidade.v1
.retencoes.liquidacoes
.busca(criterio: critRetencoes,
  	   campos: "liquidacao.empenho.recursoVinculo.recurso(numero, descricao), liquidacao.empenho.natureza.numero, liquidacao.empenho.despesa(numero, acao.numero, organograma.numero, programa.numero, funcao.numero, subfuncao.numero), liquidacao(id, valor), liquidacao.empenho.credor.nome, liquidacao.numeroCadastro.numero , liquidacao.empenho.valor, liquidacao(entidade(nome), exercicio(ano), data, valor, especificacao, restoPagar, empenho(data, numeroCadastro(numero), exercicio(ano))), retencaoVinculo(valor, retencaoExercicio(id, retencao(id, descricao)))")

percorrer (dadosRetencoes) { retencao ->
  buscaOrigensDE = Dados.contabilidade.v1
    .origensClassificacoesDespesasExtras
    .busca(criterio: "liquidacaoOrigem.id = $retencao.liquidacao.id",
           campos: "classificacaoDespesaExtra(retencao(id, descricao), despesaExtra(exercicio(ano), numeroCadastro(numero), data, baixa(data)))");
  
  dadosOrigensDE = [:];
  percorrer(buscaOrigensDE){ origens ->
    se(origens.classificacaoDespesaExtra.retencao.id == retencao.retencaoVinculo.retencaoExercicio.retencao.id){
      dadosOrigensDE = origens;
    }
  }
 
  retencaoStatus = "Não vinculado";
  despesaExtraNumero = "";
  despesaExtraData = nulo;
  
  se(dadosOrigensDE != [:]){  
    despesaExtraNumero = "$dadosOrigensDE.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero/$dadosOrigensDE.classificacaoDespesaExtra.despesaExtra.exercicio.ano";
    despesaExtraData = dadosOrigensDE.classificacaoDespesaExtra.despesaExtra.data;    
    se(despesaExtraNumero != "0/0"){
      se(dadosOrigensDE.classificacaoDespesaExtra.despesaExtra.baixa.data.format("dd/MM/yyyy") == "01/01/1800" || dadosOrigensDE.classificacaoDespesaExtra.despesaExtra.baixa.data >= p_dataFim){
        retencaoStatus = "A pagar";
      } senao {
        retencaoStatus = "Pago"; 
      }
    }
  }
  
  listaDados << [
    entidade: retencao.liquidacao.entidade.nome,
    empenhoNumero: "$retencao.liquidacao.empenho.numeroCadastro.numero/$retencao.liquidacao.empenho.exercicio.ano", 
    empenhoData: retencao.liquidacao.empenho.data,
    empenhoValor: retencao.liquidacao.empenho.valor,
    empenhoCredor: retencao.liquidacao.empenho.credor.nome,
    liquidacaoNumero: "$retencao.liquidacao.numeroCadastro.numero",
    liquidacaoData: retencao.liquidacao.data,
    liquidacaoValor: retencao.liquidacao.valor,
    despesaNumero: retencao.liquidacao.empenho.despesa.numero,
    naturezaNumero: retencao.liquidacao.empenho.natureza.numero,
    recursoNumero: utilitarios.formatarCampo(mascaraRecurso, retencao.liquidacao.empenho.recursoVinculo.recurso.numero),
    recursoDescricao: retencao.liquidacao.empenho.recursoVinculo.recurso.descricao,
    programaNumero: retencao.liquidacao.empenho.despesa.programa.numero,
    organogramaNumero: utilitarios.formatarCampo(mascaraOrganograma, retencao.liquidacao.empenho.despesa.organograma.numero),
    funcaoNumero: retencao.liquidacao.empenho.despesa.funcao.numero,
    subFuncaoNumero: retencao.liquidacao.empenho.despesa.subfuncao.numero,
    acaoNumero: retencao.liquidacao.empenho.despesa.acao.numero,
    retencaoDescricao: retencao.retencaoVinculo.retencaoExercicio.retencao.descricao,
    retencaoValor: retencao.retencaoVinculo.valor,
    retencaoStatus: retencaoStatus,
    despesaExtraNumero: despesaExtraNumero, 
    despesaExtraData: despesaExtraData
  ];
}

/*******************************************************************************************************************************
	INSERE OS DADOS NA FONTE
*******************************************************************************************************************************/
percorrer(listaDados){ item -> 
  // Filtro do tipo de recurso
  se(p_tipoRecurso != "TODOS"){
    se(item.recursoTipo != p_tipoRecurso) { continuar(); }
  }
  
  // Filtros de situação da DE
  se(!p_situacao.contains("Não vinculado") && item.retencaoStatus == "Não vinculado"){ continuar(); }
  se(!p_situacao.contains("Pago") && item.retencaoStatus == "Pago"){ continuar(); }
  se(!p_situacao.contains("A pagar") && item.retencaoStatus == "A pagar"){ continuar(); }
 
  imprimir item
  // Insere os dados na fonte
  fonte.inserirLinha(item);  
}

retornar fonte;
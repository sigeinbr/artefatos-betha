utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [
  exercicio: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  idReceitaTributacao: Esquema.caracter,
  descricaoReceitaTributacao: Esquema.caracter,
  tipoReceitaTributacao: Esquema.caracter,
  idReceitaOrcamentaria: Esquema.inteiro,
  descricaoReceitaOrcamentaria: Esquema.caracter,
  tipoReceitaOrcamentaria: Esquema.caracter,
  numeroReceitaOrcamentaria: Esquema.caracter,
  numRedReceitaOrcamentaria: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

p_exercicio = parametros.p_exercicio.valor;
p_classificacao = parametros.p_classificacao.selecionado.valor;


configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idNaturezaReceita = configuracoesOrcamentarias.find{ item -> item.configuracao == "NATUREZA_RECEITA" };
mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);


fonteReceitasTributacaoExercicio = Dados.contabilidade.v1.receitasTributacaoExercicio;
camposReceitasTributacaoExercicio = "exercicio.ano,receitaTributacao.id,receitaTributacao.descricao,receitaTributacao.tipo,receitaOrcamentaria.id,receitaOrcamentaria.natureza.numero,receitaOrcamentaria.natureza.descricao,receitaOrcamentaria.natureza.tipo,receitaOrcamentaria.natureza.id,receitaOrcamentaria.numero, receitaTributacao.configuracao.entidade.nome"
criterioReceitasTributacaoExercicio = "exercicio.ano = ${p_exercicio}"

dadosReceitasTributacaoExercicio = fonteReceitasTributacaoExercicio.busca(campos: camposReceitasTributacaoExercicio,
                                                                          criterio: criterioReceitasTributacaoExercicio)

percorrer(dadosReceitasTributacaoExercicio) { itemReceitasTributacaoExercicio ->

  switch(itemReceitasTributacaoExercicio.receitaTributacao.tipo){
    case "TRIBUTO":
      tipoReceitaTributacao = "Tributo";
    break;
    case "CORRECAO":
      tipoReceitaTributacao = "Correção";
    break;
    case "MULTA":
      tipoReceitaTributacao = "Multa";
    break;
    case "JUROS":
      tipoReceitaTributacao = "Juros";
    break;
    case "DIVIDA_ATIVA_TRIBUTARIA":
      tipoReceitaTributacao = "Dívida ativa tributária";
    break;
    case "CORRECAO_DIVIDA_ATIVA_TRIBUTARIA":
      tipoReceitaTributacao = "Correção de dívida ativa tributária";
    break;
    case "JUROS_DIVIDA_ATIVA_TRIBUTARIA":
      tipoReceitaTributacao = "Juros de dívida ativa tributária";
    break;
    case "MULTA_DIVIDA_ATIVA_TRIBUTARIA":
      tipoReceitaTributacao = "Multa de dívida ativa tributária";
    break;
    case "DIVIDA_ATIVA_NAO_TRIBUTARIA":
      tipoReceitaTributacao = "Dívida ativa não tributária";
    break;
    case "CORRECAO_DIVIDA_ATIVA_NAO_TRIBUTARIA":
      tipoReceitaTributacao = "Correção de dívida ativa não tributária";
    break;
    case "JUROS_DIVIDA_ATIVA_NAO_TRIBUTARIA":
      tipoReceitaTributacao = "Juros de dívida ativa não tributária";
    break;
    case "MULTA_DIVIDA_ATIVA_NAO_TRIBUTARIA":
      tipoReceitaTributacao = "Multa de dívida ativa não tributária";
    break;
    default:
      tipoReceitaTributacao = " ";
    break;
  }

  if(itemReceitasTributacaoExercicio.receitaOrcamentaria.numero > 0 ) {
    if((p_classificacao == "Classificadas") || (p_classificacao == "Todas")) {
      linha = [ exercicio: itemReceitasTributacaoExercicio.exercicio.ano,
                nomeEntidade: itemReceitasTributacaoExercicio.receitaTributacao.configuracao.entidade.nome,
                idReceitaTributacao: itemReceitasTributacaoExercicio.receitaTributacao.id,
                descricaoReceitaTributacao: itemReceitasTributacaoExercicio.receitaTributacao.descricao,
                tipoReceitaTributacao: tipoReceitaTributacao,
                idReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.id,
                descricaoReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.descricao,
                tipoReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.tipo,
                numeroReceitaOrcamentaria: utilitarios.formatarCampo(mascaraNaturezaReceita, itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.numero),
                numRedReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.numero,
                siaficIdentificacao: siaficIdentificacao ]
       fonte.inserirLinha(linha);
    }
  }else{
    if((p_classificacao == "Sem Classificação") || (p_classificacao == "Todas")) {
      linha = [ exercicio: itemReceitasTributacaoExercicio.exercicio.ano,
                nomeEntidade: itemReceitasTributacaoExercicio.receitaTributacao.configuracao.entidade.nome,
                idReceitaTributacao: itemReceitasTributacaoExercicio.receitaTributacao.id,
                descricaoReceitaTributacao: itemReceitasTributacaoExercicio.receitaTributacao.descricao,
                tipoReceitaTributacao: tipoReceitaTributacao,
                idReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.id,
                descricaoReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.descricao,
                tipoReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.tipo,
                numeroReceitaOrcamentaria: utilitarios.formatarCampo(mascaraNaturezaReceita, itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.numero),
                numRedReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.numero,
                siaficIdentificacao: siaficIdentificacao ]
      fonte.inserirLinha(linha);
    }
  }
 
}
retornar fonte
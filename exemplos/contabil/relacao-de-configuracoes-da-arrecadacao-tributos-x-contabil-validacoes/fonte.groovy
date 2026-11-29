utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [
  exercicio: Esquema.caracter,
  idReceitaTributacao: Esquema.caracter,
  descricaoReceitaTributacao: Esquema.caracter,
  tipoReceitaTributacao: Esquema.caracter,
  idReceitaOrcamentaria: Esquema.inteiro,
  descricaoReceitaOrcamentaria: Esquema.caracter,
  tipoReceitaOrcamentaria: Esquema.caracter,
  numeroReceitaOrcamentaria: Esquema.caracter,
  numRedReceitaOrcamentaria: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  codigoTCE: Esquema.caracter,
  situacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

fonteReceitas = Dados.tributos.v2.receitas;
fonteReceitasTributacaoExercicio = Dados.contabilidade.v1.receitasTributacaoExercicio;

p_exercicio = parametros.p_exercicio.valor;
p_classificacao = parametros.p_classificacao.selecionado.valor;
p_situacao = parametros.p_situacao.selecionado.valor;


configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idNaturezaReceita = configuracoesOrcamentarias.find{ item -> item.configuracao == "NATUREZA_RECEITA" };
mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);

mapaReceita = [:]


camposReceitasTributacaoExercicio = "exercicio.ano,receitaTributacao.id,receitaTributacao.descricao,receitaTributacao.tipo,receitaOrcamentaria.id,receitaOrcamentaria.natureza.numero,receitaOrcamentaria.natureza.descricao,receitaOrcamentaria.natureza.tipo,receitaOrcamentaria.natureza.id,receitaOrcamentaria.numero"
criterioReceitasTributacaoExercicio = "exercicio.ano = ${p_exercicio}"

dadosReceitasTributacaoExercicio = fonteReceitasTributacaoExercicio.busca(campos: camposReceitasTributacaoExercicio, criterio: criterioReceitasTributacaoExercicio)

percorrer(dadosReceitasTributacaoExercicio) { itemReceitasTributacaoExercicio ->
  
  descricaoReceita = itemReceitasTributacaoExercicio.receitaTributacao.descricao
  numeroReceitaOrcamentaria = itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.numero
  
  tipoReceitaTributacao = getTipoReceitaTributacao(itemReceitasTributacaoExercicio.receitaTributacao.tipo)
   
  if (itemReceitasTributacaoExercicio.receitaTributacao.descricao == 'CALCAMENTO EM PARALELEPIPEDOS') {
  imprimir itemReceitasTributacaoExercicio
  }
  if (!mapaReceita[descricaoReceita]) {
    fonteReceitas.busca(criterio: "descricao = '$descricaoReceita'").each { itemReceitas ->
   /*   
      if (mapaReceita[descricaoReceita] && mapaReceita[descricaoReceita] != itemReceitas.codigoTCE) {
        suspender ("Existem duas ou mais receitas no sistema tributos com a descrição $descricaoReceita e com código TCE diferentes. Verificar o cadastro antes da execução do relatório.")
      }
     */ 
      //mapaReceita[descricaoReceita] = itemReceitas.codigoTCE
      mapaReceita[descricaoReceita] = itemReceitas.classificacao
    }
  }
  //imprimir itemReceitasTributacaoExercicio
  codigoTCE = mapaReceita[descricaoReceita]
    

    
     consistente = getCorrespondenciaTCE(codigoTCE, numeroReceitaOrcamentaria, tipoReceitaTributacao.codigo)
    
 /*   
    if (p_situacao == "INCONSISTENTE" && consistente) {
      continuar()
    } else if (p_situacao == "CONSISTENTE" && !consistente) {
      continuar()
    }
*/

  
  
  linha = [ 
    exercicio: itemReceitasTributacaoExercicio.exercicio.ano,
    idReceitaTributacao: itemReceitasTributacaoExercicio.receitaTributacao.id,
    descricaoReceitaTributacao: itemReceitasTributacaoExercicio.receitaTributacao.descricao,
    tipoReceitaTributacao: tipoReceitaTributacao.descricao,
    idReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.id,
    descricaoReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.descricao,
    tipoReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.tipo,
    numeroReceitaOrcamentaria: utilitarios.formatarCampo(mascaraNaturezaReceita, itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.numero),
    numRedReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.numero,
    siaficIdentificacao: siaficIdentificacao,
    //codigoTCE: formataCodigoTCE(codigoTCE),
    codigoTCE: codigoTCE,
    situacao: consistente ? "C" : "I"
  ]

  if(itemReceitasTributacaoExercicio.receitaOrcamentaria.numero > 0 ) {
    if((p_classificacao == "Classificadas") || (p_classificacao == "Todas")) {
      fonte.inserirLinha(linha);
    }
  }else{
    if((p_classificacao == "Sem Classificação") || (p_classificacao == "Todas")) {
      fonte.inserirLinha(linha);
    }
  }
 
}
retornar fonte

def getCorrespondenciaTCE(pCodigoTCE, pNumero, pCodigoTipo) {
  
  if (!pNumero) {
    if (pCodigoTipo) {
      return true
    } else {
      return false
    }
  
  } else if (pNumero[7].toInteger() in pCodigoTipo) {
    
    if (pCodigoTCE) {
/*
      if (pCodigoTCE.toInteger() == 1 && pNumero.esquerda(7) == "1112500") {
        return true
      } else if (pCodigoTCE.toInteger()== 2 && pNumero.esquerda(7) == "1112530") {
        return true
      } else if (pCodigoTCE.toInteger() == 3 && pNumero.esquerda(7) == "1114511") {
        return true
      } else if (pCodigoTCE.toInteger() == 4 && pNumero.esquerda(3) == "113") {
        return true
      } else if (pCodigoTCE.toInteger() == 5 && pNumero.esquerda(3) == "112") {
        return true
      } else if (pCodigoTCE.toInteger() == 7 && pNumero.esquerda(3) == "124") {
        return true
      }
*/
    } else if ( !(["1112500", "1112530", "1114511"].contains(pNumero.esquerda(7)))  && !(["113", "112", "124"].contains(pNumero.esquerda(3))) ) {
      return true
    }
  }
  return false
}

def preencherZerosEsquerda ( numero, tamanho ){
  return Caracteres.repetir('0', tamanho - numero.size()) + numero
}

def formataCodigoTCE(pCodigo) {
  
  
  if (pCodigo) {
    
    if (pCodigo.size() > 3) {
      return pCodigo.esquerda(3)
    } else if (pCodigo.size() < 3) {
      return preencherZerosEsquerda(pCodigo, 3)
    } else {
      return pCodigo
    }
  }
  return ""
}

def getTipoReceitaTributacao(pTipo) {
  
  switch(pTipo){
    case "TRIBUTO":
      //return [descricao: "Tributo", codigo: [1, 2, 5, 6]];
      return [descricao: "Tributo", codigo: [1]];
    break;
    case "CORRECAO":
      return [descricao: "Correção", codigo: [1, 2, 5, 6]];
    break;
    case "MULTA":
      return [descricao: "Multa", codigo: [1, 2, 5, 6]];
    break;
    case "JUROS":
      return [descricao: "Juros", codigo: [1, 2, 5, 6]];
    break;
    case "DIVIDA_ATIVA_TRIBUTARIA":
      return [descricao: "Dívida ativa tributária", codigo: [3, 4, 7, 8]];
    break;
    case "CORRECAO_DIVIDA_ATIVA_TRIBUTARIA":
      return [descricao: "Correção de dívida ativa tributária", codigo: [3, 4, 7, 8]];
    break;
    case "JUROS_DIVIDA_ATIVA_TRIBUTARIA":
      return [descricao: "Juros de dívida ativa tributária", codigo: [3, 4, 7, 8]];
    break;
    case "MULTA_DIVIDA_ATIVA_TRIBUTARIA":
      return [descricao: "Multa de dívida ativa tributária", codigo: [3, 4, 7, 8]];
    break;
    case "DIVIDA_ATIVA_NAO_TRIBUTARIA":
      return [descricao: "Dívida ativa não tributária", codigo: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]];
    break;
    case "CORRECAO_DIVIDA_ATIVA_NAO_TRIBUTARIA":
      return [descricao: "Correção de dívida ativa não tributária", codigo: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]];
    break;
    case "JUROS_DIVIDA_ATIVA_NAO_TRIBUTARIA":
      return [descricao: "Juros de dívida ativa não tributária", codigo: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]];
    break;
    case "MULTA_DIVIDA_ATIVA_NAO_TRIBUTARIA":
      return [descricao: "Multa de dívida ativa não tributária", codigo: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]];
    break;
    default:
      return [];
    break;
  }
}
/*
Descrição	Valor
Tributo	TRIBUTO
Correção	CORRECAO
Multa	MULTA
Juros	JUROS
Dívida ativa tributária	DIVIDA_ATIVA_TRIBUTARIA
Correção de dívida ativa tributária	CORRECAO_DIVIDA_ATIVA_TRIBUTARIA
Juros de dívida ativa tributária	JUROS_DIVIDA_ATIVA_TRIBUTARIA
Multa de dívida ativa tributária	MULTA_DIVIDA_ATIVA_TRIBUTARIA
Dívida ativa não tributária	DIVIDA_ATIVA_NAO_TRIBUTARIA
Correção de dívida ativa não tributária	CORRECAO_DIVIDA_ATIVA_NAO_TRIBUTARIA
Juros de dívida ativa não tributária	JUROS_DIVIDA_ATIVA_NAO_TRIBUTARIA
Multa de dívida ativa não tributária	MULTA_DIVIDA_ATIVA_NAO_TRIBUTARIA
*/

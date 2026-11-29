//Ajustado por pedro.correa em 01/07/2025 com base no ticket 52200 - ajustando o script da betha feito para o Paraná para se adequar ao Rio de Janeiro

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


camposReceitasTributacaoExercicio = "exercicio.ano,receitaTributacao.id,receitaTributacao.descricao,receitaTributacao.tipo,receitaOrcamentaria.id,receitaOrcamentaria.natureza.numero,receitaOrcamentaria.natureza.descricao,receitaOrcamentaria.natureza.tipo,receitaOrcamentaria.natureza.id,receitaOrcamentaria.numero, receitaTributacao.configuracao.entidade.nome"
criterioReceitasTributacaoExercicio = "exercicio.ano = ${p_exercicio}"

dadosReceitasTributacaoExercicio = fonteReceitasTributacaoExercicio.busca(campos: camposReceitasTributacaoExercicio, criterio: criterioReceitasTributacaoExercicio)

percorrer(dadosReceitasTributacaoExercicio) { itemReceitasTributacaoExercicio ->
  
  descricaoReceita = itemReceitasTributacaoExercicio.receitaTributacao?.descricao?:""
  numeroReceitaOrcamentaria = itemReceitasTributacaoExercicio.receitaOrcamentaria?.natureza?.numero?:"00000000"
  
  tipoReceitaTributacao = getTipoReceitaTributacao(itemReceitasTributacaoExercicio.receitaTributacao.tipo)
   
  if (itemReceitasTributacaoExercicio.receitaTributacao.descricao == 'CALCAMENTO EM PARALELEPIPEDOS') {
  imprimir itemReceitasTributacaoExercicio
  }
  if (!mapaReceita[descricaoReceita]) {
    fonteReceitas.busca(criterio: "descricao = '$descricaoReceita'").each { itemReceitas ->
      
      /*if (mapaReceita[descricaoReceita] && mapaReceita[descricaoReceita] != itemReceitas.codigoTCE) {
        suspender ("Existem duas ou mais receitas no sistema tributos com a descrição $descricaoReceita e com código TCE diferentes. Verificar o cadastro antes da execução do relatório.")
      }*/
      
      mapaReceita[descricaoReceita] = itemReceitas.codigoTCE
    }
  }
  //imprimir itemReceitasTributacaoExercicio
  codigoTCE = mapaReceita[descricaoReceita]
  inconsistencia = getConsistencia(
                      numeroReceitaOrcamentaria,
                      tipoReceitaTributacao.codigo,
                      descricaoReceita
                   )
    
    
    if (p_situacao == "INCONSISTENTE" && inconsistencia == "") {
      continuar()
    } else if (p_situacao == "CONSISTENTE" && inconsistencia != "") {
      continuar()
    }


  
  
  linha = [ 
    exercicio: itemReceitasTributacaoExercicio.exercicio.ano,
    nomeEntidade: itemReceitasTributacaoExercicio.receitaTributacao.configuracao.entidade.nome,
    idReceitaTributacao: itemReceitasTributacaoExercicio.receitaTributacao.id,
    descricaoReceitaTributacao: itemReceitasTributacaoExercicio.receitaTributacao.descricao,
    tipoReceitaTributacao: tipoReceitaTributacao.descricao,
    idReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.id,
    descricaoReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.descricao,
    tipoReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.tipo,
    numeroReceitaOrcamentaria: utilitarios.formatarCampo(mascaraNaturezaReceita, itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.numero),
    numRedReceitaOrcamentaria: itemReceitasTributacaoExercicio.receitaOrcamentaria.numero,
    siaficIdentificacao: siaficIdentificacao,
    codigoTCE: formataCodigoTCE(codigoTCE),
    situacao: inconsistencia ? "I - $inconsistencia" : ""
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

def getConsistencia(pNumero, pCodigoTipo, descricaoReceitaTrib) {
  retorno = ""
  descricaoReceitaTrib_limpa = " " + descricaoReceitaTrib.minusculo().replace(".","") + " "

  /*if (!pNumero) {
    if (!pCodigoTipo) {
      retorno = "com número e sem classificação"
    }
  }*/
  
  if (!(pNumero[7].toInteger() in pCodigoTipo)) {
    retorno = "T8"
  }
  if(pNumero.take(3) != "112" && (descricaoReceitaTrib_limpa.minusculo() =~ ' taxa ' || descricaoReceitaTrib_limpa.minusculo() =~ ' tx ')){
    retorno += (retorno ? " / NR" : "NR")
  }
  if(pNumero.take(6) != "111250" && (descricaoReceitaTrib_limpa.minusculo() =~ ' predial ' || descricaoReceitaTrib_limpa.minusculo() =~ ' territorial ' || descricaoReceitaTrib_limpa.minusculo() =~ ' iptu ')){
    retorno += (retorno ? " / NR" : "NR")
  }
  if(pNumero.take(6) != "111253" && (descricaoReceitaTrib_limpa.minusculo() =~ ' transmissao ' || descricaoReceitaTrib_limpa.minusculo() =~ ' inter vivos ' || descricaoReceitaTrib_limpa.minusculo() =~ ' inter-vivos ' || descricaoReceitaTrib.minusculo() =~ ' intervivos ' || descricaoReceitaTrib.minusculo() =~ ' itbi ')){
    retorno += (retorno ? " / NR" : "NR")
  }
  if(pNumero.take(6) != "111303" && (descricaoReceitaTrib_limpa.minusculo() =~ ' renda ' || descricaoReceitaTrib_limpa.minusculo() =~ ' irrf ' || descricaoReceitaTrib_limpa.minusculo() =~ ' irpj ' || descricaoReceitaTrib_limpa.minusculo() =~ ' irpf ')){
    retorno += (retorno ? " / NR" : "NR")
  }
  if(pNumero.take(6) != "111451" && (descricaoReceitaTrib_limpa.minusculo() =~ ' issqn ' || descricaoReceitaTrib_limpa.minusculo() =~ ' de iss ' || descricaoReceitaTrib_limpa.minusculo() =~ ' sobre serviço ' || descricaoReceitaTrib_limpa.minusculo() =~ ' issrt ')){
    retorno += (retorno ? " / NR" : "NR")
  }

  return retorno.replace("NR / NR","NR")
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

  /*
    Tributo 	1
    Correção 	1
    Multa 	 2 ou 5
    Juros 	 2 ou 6
    Dívida ativa tributária 	3
    Correção de dívida ativa tributária 	3
    Juros de dívida ativa tributária 	4
    Multa de dívida ativa tributária 	4
    Dívida ativa não tributária 	3
    Correção de dívida ativa não tributária 	3
    Juros de dívida ativa não tributária 	 4 ou 7
    Multa de dívida ativa não tributária 	 5 ou 8
  */

def getTipoReceitaTributacao(pTipo) {
  
  switch(pTipo){
    case "TRIBUTO":
      return [descricao: "Tributo", codigo: [1]];
    break;
    case "CORRECAO":
      return [descricao: "Correção", codigo: [1]];
    break;
    case "MULTA":
      return [descricao: "Multa", codigo: [2, 5]];
    break;
    case "JUROS":
      return [descricao: "Juros", codigo: [2, 6]];
    break;
    case "DIVIDA_ATIVA_TRIBUTARIA":
      return [descricao: "Dívida ativa tributária", codigo: [3]];
    break;
    case "CORRECAO_DIVIDA_ATIVA_TRIBUTARIA":
      return [descricao: "Correção de dívida ativa tributária", codigo: [3]];
    break;
    case "MULTA_DIVIDA_ATIVA_TRIBUTARIA":
      return [descricao: "Multa de dívida ativa tributária", codigo: [4, 7]];
    break;
    case "JUROS_DIVIDA_ATIVA_TRIBUTARIA":
      return [descricao: "Juros de dívida ativa tributária", codigo: [4, 8]];
    break;
    case "DIVIDA_ATIVA_NAO_TRIBUTARIA":
      return [descricao: "Dívida ativa não tributária", codigo: [3]];
    break;
    case "CORRECAO_DIVIDA_ATIVA_NAO_TRIBUTARIA":
      return [descricao: "Correção de dívida ativa não tributária", codigo: [3]];
    break;
    case "MULTA_DIVIDA_ATIVA_NAO_TRIBUTARIA":
      return [descricao: "Multa de dívida ativa não tributária", codigo: [4, 7]];
    break;
    case "JUROS_DIVIDA_ATIVA_NAO_TRIBUTARIA":
      return [descricao: "Juros de dívida ativa não tributária", codigo: [4, 8]];
    break;
    default:
      return [];
    break;
  }
}
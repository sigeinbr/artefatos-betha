/*
OBS:

*/
esquema = [
  respPatriNome: Esquema.caracter,
  respPatriMatricula: Esquema.caracter,
  respContNome: Esquema.caracter,
  respContMatricula: Esquema.caracter,
  respContCRC: Esquema.caracter,
  dataLimite: Esquema.caracter,
  numeroInv: Esquema.caracter,
  descriBem: Esquema.caracter,
  dataAqui: Esquema.caracter,
  valorEnt: Esquema.numero,
  obsBem: Esquema.caracter,
  linhas: Esquema.numero
];
fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros

dataInicial = parametros.dataInicial.valor;
dataFinal = parametros.dataFinal.valor;
dataLimite = parametros.dataFinal.valor;
exercicio = dataLimite.ano;
entidade = parametros.entidade.selecionado.valor;
responsavelPatrimonio = parametros.responsavelPatrimonio.selecionado.valor;
responsavelContabilidade = parametros.responsavelContabilidade.selecionado.valor;

//Variáveis
dataInicial = dataInicial.formatar('yyyy-MM-dd');
dataFinal = dataFinal.formatar('yyyy-MM-dd');
respPatriNome = "";
respPatriMatricula = "";
respNovoNome = "";
respNovoMatricula = "";
respContNome = "";
respContMatricula = "";
respContCRC = "";
valorBensMoveis = 0;
valorBensImoveis = 0;
linhas = 0;
mapRelatorio = [:]

//Busca dos responsáveis
fonteResponsaveis = Dados.patrimonio.v1.pessoas.responsaveis;
dadosResponsaveis = fonteResponsaveis.busca(criterio: "id in ($responsavelPatrimonio, $responsavelContabilidade)",
                                            campos: "id, matricula, complementoFuncao, pessoa(nome)");
percorrer (dadosResponsaveis) { resp ->
  se(""+resp.id==""+responsavelPatrimonio){
    imprimir "Resp Patrimonio -> $resp";
    respPatriNome = resp.pessoa.nome;
    respPatriMatricula = resp.matricula;
  }
  se(""+resp.id==""+responsavelContabilidade){
    imprimir "Contador -> $resp";
    respContNome = resp.pessoa.nome;
    respContMatricula = resp.matricula;
    respContCRC = resp.complementoFuncao;
  }
}

fields = "id, dhMovimento, vlMovimento,  bem.bemValores.vlAquisicao, baixa.dhBaixa, vlLiquidoAnterior, origem, tipoReavaliacao(variacao), estorno(id), grupoBem(id, tipoBem(classificacao), descricao), bem(id, dataAquisicao, numeroPlaca, observacao, descricao)";
filter = "bem.entidade.id = $entidade and bem.dataAquisicao >= $dataInicial and bem.dataAquisicao <= $dataFinal";
fonteMovimentos = Dados.patrimonio.v1.bens.movimentos;
dadosMovimentos = fonteMovimentos.busca(campos: fields, criterio: filter, ordenacao: "bem.dataAquisicao, bem.numeroPlaca");

percorrer (dadosMovimentos) { itemMovimentos ->  
  chave = [
    idGrupoBem : itemMovimentos.bem.id
  ]
  descricaoTipoBem = "";
  switch(itemMovimentos.grupoBem.tipoBem.classificacao){
    case "IMOVEIS":
    descricaoTipoBem = "Imóveis";
    break;
    case "MOVEIS":
    return;
    break;
    case "INTANGIVEIS":
    descricaoTipoBem = "Intangíveis";
    break;
    case "RECURSOS_NATURAIS":
    descricaoTipoBem = "Recursos Naturais";
    break;
    default:
      descricaoTipoBem = "";
  }
  //if(itemMovimentos.origem in ["AQUISICAO", "TRANSFERENCIA_ENTRADA"]){
  if(itemMovimentos.origem == "AQUISICAO"){
    mapRelatorio[chave] = [
      vl_total_liquido: itemMovimentos.bem.bemValores.vlAquisicao,
      dataAquisicao: itemMovimentos.bem.dataAquisicao,
      numeroPlaca: itemMovimentos.bem.numeroPlaca,
      observacao: itemMovimentos.bem.observacao,
      descricao: itemMovimentos.bem.descricao
    ]
    linhas++;
  }
  /*if(itemMovimentos.origem == "BAIXA" && itemMovimentos.baixa.dhBaixa < dataLimite){
    mapRelatorio.remove(chave);
    linhas--;
  }*/
}

se(linhas==0){
  registro = [
    respPatriNome: respPatriNome,
    respPatriMatricula: respPatriMatricula,
    respContNome: respContNome,
    respContMatricula: respContMatricula,
    respContCRC: respContCRC,
    dataLimite: dataLimite.formatar("dd/MM/yyyy"),
    numeroInv: "",
    descriBem: "",
    dataAqui: "",
    valorEnt: nulo,
    obsBem: "",
    linhas: linhas
  ]
  //imprimir registro
  fonte.inserirLinha(registro);
}senao{
  mapRelatorio.each{ key,value ->
    registro = [
      respPatriNome: respPatriNome,
      respPatriMatricula: respPatriMatricula,
      respContNome: respContNome,
      respContMatricula: respContMatricula,
      respContCRC: respContCRC,
      dataLimite: dataLimite.formatar("dd/MM/yyyy"),
      numeroInv: value.numeroPlaca,
      descriBem: value.descricao,
      dataAqui: value.dataAquisicao.formatar("dd/MM/yyyy"),
      valorEnt: value.vl_total_liquido,
      obsBem: value.observacao,
      linhas: linhas
    ]
    //imprimir registro
    fonte.inserirLinha(registro);
  }
}

retornar fonte;
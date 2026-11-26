//ajustado em 03/06/2026 a pedido do Daniel, pois no modelo de 2026 parece que não precisa mais dos bens intangíveis, mas para não sumir com eles, criei um parâmetro para o usuário escolher o que deve vir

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
  procedencia: Esquema.caracter,
  dataAquisicao: Esquema.caracter,
  descricao: Esquema.caracter,
  nProcesso: Esquema.caracter,
  valorTotal: Esquema.numero,
  justificativa: Esquema.caracter,
  linhas: Esquema.numero
];
fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
dataLimite = parametros.dataLimite.valor?:Datas.hoje();
entidade = parametros.entidade.selecionado.valor;
responsavelPatrimonio = parametros.responsavelPatrimonio.selecionado.valor;
responsavelContabilidade = parametros.responsavelContabilidade.selecionado.valor;
dadosTrazer = parametros.dadosTrazer.selecionado.valor

//Variáveis
dataParametro = dataLimite.formatar('yyyy-MM-dd');
respPatriNome = "";
respPatriMatricula = "";
respNovoNome = "";
respNovoMatricula = "";
respContNome = "";
respContMatricula = "";
respContCRC = "";
valorBensMoveis = 0;
valorBensImoveis = 0;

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

//Busca dos bens
linhas = 0;
criterioBens = "entidade.id = $entidade and dataAquisicao <= $dataParametro and (situacaoBem = 'EM_EDICAO' or situacaoBem = 'AGUARDANDO_TOMBAMENTO')";
imprimir criterioBens
fonteBens = Dados.patrimonio.v1.bens;
dadosBens = fonteBens.busca(criterio: criterioBens,ordenacao: "dataAquisicao asc",
                            campos: "numeroPlaca,observacao,dataAquisicao,descricao,tipoBem(classificacao), bemValores(vlAquisicao)");
percorrer (dadosBens) { b ->
  trazer = false
  
  se(dadosTrazer == "IMOVEIS_INTANGIVEIS" && b.tipoBem.classificacao in ["IMOVEIS","INTANGIVEIS"]){
    trazer = true
  }
  se(dadosTrazer == "IMOVEIS" && b.tipoBem.classificacao == "IMOVEIS"){
    trazer = true
  }
  se(dadosTrazer == "INTANGIVEIS" && b.tipoBem.classificacao == "INTANGIVEIS"){
    trazer = true
  }
  
  se(trazer){
    linhas++;
    fonte.inserirLinha([
      respPatriNome: respPatriNome,
      respPatriMatricula: respPatriMatricula,
      respContNome: respContNome,
      respContMatricula: respContMatricula,
      respContCRC: respContCRC,
      dataLimite: dataLimite.formatar("dd/MM/yyyy"),
      procedencia: b.tipoAquisicao.classificacao,
      dataAquisicao: b.dataAquisicao.formatar("dd/MM/yyyy"),
      descricao: b.descricao,
      nProcesso: b.numeroAnoProcesso,
      valorTotal: b.bemValores.vlAquisicao,
      justificativa: "",
      linhas: linhas
    ]);
  }
}
se(linhas==0){
  fonte.inserirLinha([
    respPatriNome: respPatriNome,
    respPatriMatricula: respPatriMatricula,
    respContNome: respContNome,
    respContMatricula: respContMatricula,
    respContCRC: respContCRC,
    dataLimite: dataLimite.formatar("dd/MM/yyyy"),
    procedencia: "",
    dataAquisicao: "",
    descricao: "",
    nProcesso: "",
    valorTotal: nulo,
    justificativa: "",
    linhas:linhas
  ]);
}

retornar fonte;
esquema = [
  dtAquisicao: Esquema.data,
  descricao: Esquema.caracter,
  comprovante: Esquema.caracter,
  fornecedor: Esquema.caracter,
  empenhos: Esquema.caracter,
  processo: Esquema.caracter,
  liqContValor: Esquema.numero,
];
fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
entidade = parametros.entidade.selecionado.valor;
dataAquiIni = parametros.dataAquiIni.valor;
dataAquiFim = parametros.dataAquiFim.valor?:Datas.hoje();
dataReferencia = parametros.dataReferencia.valor?:Datas.hoje();
comprovante = parametros.comprovante.selecionados.valor?:"";
empenho = parametros.empenho.selecionados.valor?:"";
processo = parametros.processo.selecionados.valor?:"";
fornecedor = parametros.fornecedor.selecionados.valor?:"";

//Tratamento das datas
dataAquiIni = dataAquiIni.formatar("yyyy-MM-dd")
dataAquiFim = dataAquiFim.formatar("yyyy-MM-dd")
dataReferencia = dataReferencia?dataReferencia.formatar('yyyy-MM-dd 23:59:59'):nulo

//Tratamentos dos parâmetros opcionais
se(comprovante){
  comprovante= ("" + comprovante).expressao(~/[\[\]]/).substituirPor("'"); 
  comprovante = comprovante.substituir(",", "','")
}
se(processo){
  processo= ("" + processo).expressao(~/[\[\]]/).substituirPor("'");
  processo = processo.substituir(",", "','")
}
se(fornecedor){
  fornecedor= ("" + fornecedor).expressao(~/[\[\]]/).substituirPor(""); 
}

//Busca dos bens//

//Critérios dos bens
criterioBens = "entidade.id = $entidade and dataAquisicao >= $dataAquiIni and dataAquisicao <= $dataAquiFim"
criterioBens += (comprovante!=""?" and numeroComprovante in ($comprovante)":"")
//criterioBens += (empenho!=""?" and numeroAnoEmpenho in ($empenho)":"")
criterioBens += (processo!=""?" and numeroAnoProcesso in ($processo)":"")
criterioBens += (fornecedor!=""?" and fornecedor.id in ($fornecedor)":"")

camposBens = "dataAquisicao, descricao, bemValores(vlLiquidoContabil), responsavel(pessoa(nome)), numeroComprovante, fornecedor(id, pessoa(nome, cpfCnpj)), numeroAnoEmpenho, numeroAnoProcesso"
imprimir "criterioBens -> $criterioBens"
fonteBens = Dados.patrimonio.v1.bens;
dadosBens = fonteBens.busca(campos: camposBens, criterio: criterioBens)

imprimir dadosBens.collect{it.numeroComprovante}
registroBens = dadosBens.groupBy{"$it.numeroComprovante-$it.fornecedor.id"}
imprimir registroBens.collect{it.key}

registroBens.each { chave,valor ->
  se(empenho && !(valor.numeroAnoEmpenho in (empenho))){
    continuar()
  }
  
  imprimir chave
  
  liqContValor = valor.bemValores.vlLiquidoContabil.sort()
  somado = liqContValor.sum()
  
  registro = [
    dtAquisicao: valor[0].dataAquisicao,
    descricao: valor[0].descricao,
    comprovante: valor[0].numeroComprovante,
    fornecedor: valor[0].fornecedor.pessoa.cpfCnpj+"-"+valor[0].fornecedor.pessoa.nome,
    empenhos: valor[0].numeroAnoEmpenho,
    processo: valor[0].numeroAnoProcesso,
    liqContValor: somado
  ]
  //imprimir "registro -- $registro"
  
  fonte.inserirLinha(registro)
}

retornar fonte;
esquema = [
  modalidade: Esquema.caracter,
  numLic: Esquema.caracter,
  numProcessoAdm: Esquema.caracter,
  dataProcessoAdm: Esquema.data,
  dataProcessoLic: Esquema.data,
  dataJulgamento: Esquema.caracter,
  horaJulgamento: Esquema.caracter,
  numItem: Esquema.caracter,
  unidItem: Esquema.caracter,
  especificacaoItem: Esquema.caracter,
  qtdItem: Esquema.numero
];
fonte = Dados.dinamico.v2.novo(esquema);

/*PARÂMETROS*/
p_numeroProcesso = parametros.numeroProcesso.valor?:nulo;
p_anoProcesso = parametros.anoProcesso.valor?:nulo;

//Encontra o id do processo para filtro pq n existe na formasContratacao
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
criterioProcessosAdministrativos = "numeroProcesso = $p_numeroProcesso and parametroExercicio.exercicio = $p_anoProcesso"
dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: criterioProcessosAdministrativos,campos: "id", primeiro: true)
processoId = dadosProcessosAdministrativos.id;

//Encontrar os dados da forma de contratação
fonteFormasContratacao = Dados.compras.v1.processosAdministrativos.formasContratacao;
dadosFormasContratacao = fonteFormasContratacao.busca(criterio: "id = $processoId", campos: "modalidade(descricao), processoAdministrativo(dataProcesso), numeroSequencial, anoSequencial, dataAberturaEnvelope", primeiro: true)

modalidade = dadosFormasContratacao.modalidade.descricao?:nulo;
numLic = dadosFormasContratacao.numeroSequencial?:nulo;
numLic += "/" + dadosFormasContratacao.anoSequencial?:nulo;
dataJulgamento = dadosFormasContratacao.dataAberturaEnvelope.formatar("dd/MM/yyyy");
horaJulgamento = dadosFormasContratacao.dataAberturaEnvelope.formatar("hh:mm");
dataProcessoAdm = dadosFormasContratacao.processoAdministrativo.dataProcesso?:nulo;

//Busca os itens do processo
criterioItens = "configuracao.processoAdministrativo.id = $processoId";
fonteItens = Dados.compras.v1.processosAdministrativos.itens;
dadosItens = fonteItens.busca(ordenacao: "numero",criterio: criterioItens,campos: "numero, quantidade, material(codigoMaterial, unidadeMedida(simbolo)), materialEspecificacao(descricao)")

percorrer (dadosItens) { i ->
  fonte.inserirLinha([
    modalidade: modalidade,
    numLic: numLic,
    dataProcessoAdm: dataProcessoAdm,
    dataJulgamento: dataJulgamento,
    horaJulgamento: horaJulgamento,
    numItem: i.numero,
    unidItem: i.material.unidadeMedida.simbolo,
    especificacaoItem: i.materialEspecificacao.descricao,
    qtdItem: i.quantidade
  ]);
}

retornar fonte;
esquema = [
  entidade_nome: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  anoProcesso: Esquema.caracter,
  item_numero: Esquema.numero,
  item_descricao: Esquema.caracter,
  item_qtd: Esquema.numero,
  item_und: Esquema.caracter,
  item_vlrUni: Esquema.numero,
  item_vlrTotal: Esquema.numero
];
fonte = Dados.dinamico.v2.novo(esquema);

/* PARÂMETROS */
p_exibirEspecificacao = parametros.p_exibirEspecificacao.selecionado.valor?:'N';
p_entidade = parametros.p_entidade.selecionados.valor?:nulo;
p_processo = parametros.p_processo.valor?:nulo;
p_anoProcesso = parametros.p_anoProcesso.valor?:nulo;
dataIni = parametros.dataIni.valor?:nulo;
dataFim = parametros.dataFim.valor?:nulo;
p_material = parametros.p_material.selecionados.valor?:nulo;
p_status = parametros.p_status.selecionados.valor?:nulo;

se(p_entidade) { 
  p_entidade = ("" + p_entidade).expressao(~/[\[\]]/).substituirPor(""); 
}
se(p_material) { 
  p_material = ("" + p_material).expressao(~/[\[\]]/).substituirPor(""); 
}
se(p_status) { 
  p_status = ("" + p_status).expressao(~/[\[\]]/).substituirPor(""); 
}
se(dataIni) {
  dataIni = dataIni.formatar('yyyy-MM-dd 00:00:00'); 
}
se(dataFim) { 
  dataFim = dataFim.formatar('yyyy-MM-dd 23:59:59'); 
}

/* VARIÁVEIS */
entidade_nome = "";
numeroProcesso = "";
anoProcesso = "";
item_numero = "";
item_descricao = "";
item_qtd = "";
item_und = "";
item_vlrUni = "";
item_vlrTotal = "";
mapaItens = [:];
processosAtos = "0";

/* Busca na fonte de atos dos processos*/
criterioAtos = "(tipoAto = 'HOMOLOGACAO_RATIFICACAO' or tipoAto = 'HOMOLOGACAO_E_ADJUDICACAO')";
se(dataIni!= nulo){
  criterioAtos += " and dhAto >= '$dataIni'";
}
se(dataFim!= nulo){
  criterioAtos += " and dhAto <= '$dataFim'";
}
se(p_entidade!=nulo){
  criterioAtos+=" and entidade.id in ($p_entidade)";
}
se(p_processo!=nulo){
  criterioAtos+= " and processoAdministrativo.numeroProcesso = $p_processo";
}
se(p_anoProcesso!=nulo){
  criterioAtos+=" and processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso";
}
imprimir "Critério dos atos -> "+criterioAtos
fonteAtosFinais = Dados.compras.v1.processosAdministrativos.atosFinais;
dadosAtosFinais = fonteAtosFinais.busca(criterio: criterioAtos,campos: "processoAdministrativo(id)")

percorrer (dadosAtosFinais) { itemAtosFinais ->
  processosAtos += ", "+itemAtosFinais.processoAdministrativo.id;
}
imprimir "Processos selecionados -> "+ processosAtos;
// Busca na fonte de itens dos participantes do processo
criteriosItens = "configuracao.processoAdministrativo.id in ($processosAtos)";
se(p_status!=nulo){
  criteriosItens += " and status in ($p_status)";
}
se(p_material!=nulo){
  criteriosItens += " and material.id in ($p_material)";
}
imprimir "Critério dos itens ->"+ criteriosItens;
fonteItens = Dados.compras.v1.processosAdministrativos.itens;
dadosItens = fonteItens.busca(criterio: criteriosItens,campos: "entidade(nome), configuracao(processoAdministrativo(numeroProcesso, dataProcesso)), numero, material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao, unidadeMedida(simbolo)), quantidade, total, percentual");

percorrer (dadosItens) { itens ->
  imprimir "Item -> "+itens
  fonte.inserirLinha([
    entidade_nome: itens.entidade.nome,
    numeroProcesso: itens.configuracao.processoAdministrativo.numeroProcesso,
    anoProcesso: itens.configuracao.processoAdministrativo.dataProcesso.ano,
    item_numero: itens.numero,
    item_descricao: p_exibirEspecificacao=='S'?itens.materialEspecificacao.descricao:itens.material.descricao,
    item_qtd: itens.quantidade,
    item_und: p_exibirEspecificacao=='S'?itens.materialEspecificacao.unidadeMedida.simbolo:itens.material.unidadeMedida.simbolo,
    item_vlrUni: itens.total/itens.quantidade,
    item_vlrTotal: itens.total
  ]);
}

retornar fonte;
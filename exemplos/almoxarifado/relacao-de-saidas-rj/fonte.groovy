esquema = [
  numSaida: Esquema.caracter,
  dataSaida: Esquema.caracter,
  natureza: Esquema.caracter,
  organograma: Esquema.caracter,
  valorTotal: Esquema.numero,
  almoxarifado: Esquema.caracter,
  localEntrega: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

pAlmoxarifado = parametros.almoxarifado.selecionado.valor;
dataInicial = parametros.dataInicial?.valor?.formatar("yyyy-MM-dd'T'00:00:00")?:nulo;
dataFinal = parametros.dataFinal?.valor?.formatar("yyyy-MM-dd'T'23:59:59")?:nulo;
organograma = parametros.organograma?.selecionados?.valor?:nulo;
natureza = parametros.natureza?.selecionados?.valor?:nulo;
p_tipoMaterial = parametros.p_tipoMaterial?.selecionado?.valor?:nulo;

criterio = " almoxarifado.id = $pAlmoxarifado and situacaoSaida = 'FINALIZADA'"

se(dataInicial!=nulo && dataFinal!=nulo){
  criterio+=" and dataSaida >= $dataInicial and dataSaida <= $dataFinal"
}
se(dataInicial!=nulo && dataFinal==nulo){
  criterio+=" and dataSaida >= $dataInicial"
}
se(dataFinal!=nulo && dataInicial==nulo){
  criterio+=" and dataSaida <= $dataFinal"
}
se(organograma != nulo){
  criterio+=" and organograma.id in (${organograma.join(", ")})";
}
se(natureza != nulo){
  criterio+=" and natureza.id in (${natureza.join(", ")})"; 
}

imprimir criterio

idProcesso = 0
tipoMaterial = ""

saidas = Dados.almoxarifado.v1.saidaMaterial.busca(criterio: criterio,campos: "almoxarifado(descricao, id), entidade(id), numeroSaida, dataSaida, valorTotalItens, organograma(numero, descricao), naturezaMovimentacao(descricao)", ordenacao: "dataSaida asc")

percorrer (saidas) { e ->
  
  localEntrega = ""
  
  fonteLocal = Dados.almoxarifado.v1.saidaMaterial
  filtroLocal = "numeroSaida = $e.numeroSaida and almoxarifado.id = $pAlmoxarifado"
  
  dadosLocal = fonteLocal.busca(
    criterio: filtroLocal,
    campos: "localEntrega(descricao)",
    primeiro: true
  )
  
    localEntregaDesc = dadosLocal?.localEntrega?.descricao ?: ""
  
  se(p_tipoMaterial != nulo){
    
    fonteSaidaMaterialItem = Dados.almoxarifado.v1.saidaMaterialItem;
    filtroSaidaMaterialItem = "saida.numeroSaida = $e.numeroSaida and saida.almoxarifado.id = $pAlmoxarifado"
    dadosSaidaMaterialItem = fonteSaidaMaterialItem.busca(criterio: filtroSaidaMaterialItem,campos: "material(tipoMaterial)", primeiro: true)
    
    tipoMaterial = dadosSaidaMaterialItem.material.tipoMaterial
    
    se(tipoMaterial != p_tipoMaterial){
      continuar() 
    }
  }
  
  linha = [
    numSaida: e.numeroSaida,
    dataSaida: e.dataSaida.formatar("dd/MM/yyyy"),
    natureza: e.naturezaMovimentacao?.descricao?:"",
    organograma: e.organograma.descricao,
    valorTotal: e.valorTotalItens,
    almoxarifado: e.almoxarifado.descricao,
    localEntrega: localEntregaDesc
  ];
  
  fonte.inserirLinha(linha)
  imprimir e
  imprimir linha
}
retornar fonte;
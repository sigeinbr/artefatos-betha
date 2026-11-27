esquema = [
  fornecedor: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  numEntrada: Esquema.caracter,
  dataEntrada: Esquema.caracter,
  notaFiscal: Esquema.caracter,
  solicitacao: Esquema.caracter,
  processo: Esquema.caracter,
  contrato: Esquema.caracter,
  natureza: Esquema.caracter,
  organograma: Esquema.caracter,
  valorNota: Esquema.numero,  
  valorTotal: Esquema.numero,
  numeroEmpenho: Esquema.caracter,
  agrupador: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

pAlmoxarifado = parametros.almoxarifado.selecionado.valor;
dataInicial = parametros.dataInicial?.valor?.formatar("yyyy-MM-dd'T'00:00:00")?:nulo;
dataFinal = parametros.dataFinal?.valor?.formatar("yyyy-MM-dd'T'23:59:59")?:nulo;
fornecedor = parametros.fornecedor?.selecionado?.valor?:nulo;
comprovante = parametros.comprovante?.valor?:nulo;
organograma = parametros.organograma?.selecionados?.valor?:nulo;
agrupador = parametros.agrupador?.selecionado?.valor?:nulo;
divergencia = parametros.divergencia.selecionado.valor;
natureza = parametros.natureza?.selecionados?.valor?:nulo;
p_tipoMaterial = parametros.p_tipoMaterial?.selecionado?.valor?:nulo;
p_ordenarPor = parametros.p_ordenarPor.selecionado.valor

criterio = " almoxarifado.id = $pAlmoxarifado and situacaoEntrada = 'FINALIZADA'"

se(dataInicial!=nulo && dataFinal!=nulo){
  criterio+=" and dataEntrada >= $dataInicial and dataEntrada <= $dataFinal"
}
se(dataInicial!=nulo && dataFinal==nulo){
  criterio+=" and dataEntrada >= $dataInicial"
}
se(dataFinal!=nulo && dataInicial==nulo){
  criterio+=" and dataEntrada <= $dataFinal"
}
se(fornecedor!=nulo){
  criterio+=" and fornecedor.id = $fornecedor"
}
se(comprovante != nulo){
  criterio+=" and numeroComprovante = $comprovante"
}
se(organograma != nulo){
  criterio+=" and organograma.id in (${organograma.join(", ")})";
}
se(natureza != nulo){
  criterio+=" and natureza.id in (${natureza.join(", ")})"; 
}

imprimir criterio

idProcesso = 0
numeroEmpenho = ""
tipoMaterial = ""
campoFormatado = ""

//definindo ordenação
ordenacaoEntrada = ""
switch(p_ordenarPor){
  case "DATA_ENTRADA" : ordenacaoEntrada = "dataEntrada"; break;
  case "NUM_ENTRADA" : ordenacaoEntrada = "numeroEntrada"; break;
}

entradas = Dados.almoxarifado.v1.entradaMaterial.busca(criterio: criterio,campos: "almoxarifado(descricao, id), entidade(id), numeroEntrada, dataEntrada, numeroAnoProcesso, numeroAnoSolicitacao, numeroAnoContrato, valorEntrada, numeroComprovante, fornecedor(id, pessoa(id,cpfCnpj, nome)), organograma(numero, descricao), naturezaMovimentacao(descricao), valorTotalItens",ordenacao:ordenacaoEntrada)

percorrer (entradas) { e ->
  
  numeroEmpenho = ""
  
  se(divergencia == "NAO"){
    se(e.valorEntrada == e.valorTotalItens){
      continuar()
    }
  }
  
  se(p_tipoMaterial != nulo){
    
    fonteEntradaMaterialItem = Dados.almoxarifado.v1.entradaMaterialItem;
    filtroEntradaMaterialItem = "entrada.numeroEntrada = $e.numeroEntrada and entrada.almoxarifado.id = $pAlmoxarifado"
    dadosEntradaMaterialItem = fonteEntradaMaterialItem.busca(criterio: filtroEntradaMaterialItem,campos: "material(tipoMaterial)", primeiro: true)
    
    tipoMaterial = dadosEntradaMaterialItem.material.tipoMaterial
    
    se(tipoMaterial != p_tipoMaterial){
      continuar() 
    }
  }
  imprimir "tipoMaterial --> $tipoMaterial"
  
  //Buscar o número do empenho pela fonte de contratos
  numeroFormatado = "" 
  numeroProcesso = e.numeroAnoProcesso?:""
  imprimir "numeroEntrada -- $e.numeroEntrada"
  imprimir "numeroProcesso -- $numeroProcesso"
  
  se(numeroProcesso != ""){
    se(numeroProcesso.expressao(~/\//).encontrouPadrao()){
      numeroFormatado = numeroProcesso.split("/")
      numeroFormatado = numeroFormatado[0]
    }
    //imprimir "numeroFormatado -- $numeroFormatado"
    
    //Buscar o ID do processo administrativo//
    
    se(numeroFormatado != ""){
      filtroProcessosAdministrativos = "entidade.id = $e.entidade.id and numeroProcessoFiltro = '$numeroFormatado'"
      dadosProcessosAdministrativos = Dados.compras.v1.processosAdministrativos.busca(campos: "id, numeroProcesso, numeroProcessoFiltro", criterio: filtroProcessosAdministrativos)
      
      percorrer (dadosProcessosAdministrativos) { p ->
        idProcesso = p.id
      }
    }
    //imprimir "idProcesso -- $idProcesso"
    
    //Buscando o número do empenho pela fonte de empenho do contratos//
    
    se(e.numeroAnoSolicitacao != ""){
      
      numeroEmpenho = ""
      numeroSolicitacao = "$e.numeroAnoSolicitacao"
      numeroSolicitacao = numeroSolicitacao.split('/')
      //imprimir "numeroSolicitacao -- $numeroSolicitacao"
      se(numeroSolicitacao.size() > 1){
        
        numeroSolicitacaoFormat = Numeros.numero(numeroSolicitacao[0])
        anoSolicitacaoFormat = Numeros.numero(numeroSolicitacao[1])
        
        filtroEmpenhos = "processoAdministrativo.idProcessoAdministrativo = $idProcesso"
        dadosEmpenhos = Dados.contratos.v1.empenhos.busca(criterio: filtroEmpenhos,campos: "numeroEmpenho, integracaoContabilDados.interacaoContratoContabil.numeroEmpenho, integracaoContabilDados.id, integracaoContabilDados.interacaoContabilidade.solicitacaoFornecimento.numero, integracaoContabilDados.interacaoContabilidade.solicitacaoFornecimento.ano, integracaoContabilDados.interacaoContabilidade.dataReferencia").collect{it}.findAll{it.integracaoContabilDados.interacaoContabilidade.solicitacaoFornecimento.numero == numeroSolicitacaoFormat && it.integracaoContabilDados.interacaoContabilidade.solicitacaoFornecimento.ano == anoSolicitacaoFormat}
        
        percorrer (dadosEmpenhos) { itemEmpenhos ->
          numeroEmpenho = itemEmpenhos.integracaoContabilDados.interacaoContratoContabil.numeroEmpenho + "/" + itemEmpenhos.integracaoContabilDados.interacaoContabilidade.dataReferencia.formatar('yyyy')
          imprimir "numeroEmpenho é: ${numeroEmpenho}"
        }
      }
    }
  }
  
  if(agrupador){
    if(agrupador == "fornecedor"){
      agrupador = e.fornecedor.pessoa.id
    }else{
      agrupador = e.organograma.descricao
    }
  }
  
  cpfCnpj = e.fornecedor.pessoa.cpfCnpj
  tamanho = cpfCnpj.tamanho
  
  se(tamanho == 14){ //CNPJ
    campoFormatado = cpfCnpj.subTexto(0,2) + ".";
    campoFormatado += cpfCnpj.subTexto(2,3) + ".";
    campoFormatado += cpfCnpj.subTexto(5,3) + "/";
    campoFormatado += cpfCnpj.subTexto(8,4) + "-";
    campoFormatado += cpfCnpj.subTexto(12,2);
  }
  se(tamanho == 11){ // CPF
    campoFormatado = cpfCnpj.subTexto(0,3) + ".";
    campoFormatado += cpfCnpj.subTexto(3,3) + ".";
    campoFormatado += cpfCnpj.subTexto(6,3) + "-";
    campoFormatado += cpfCnpj.subTexto(9,2);
  }
  
  linha = [
    fornecedor: e.fornecedor.pessoa.nome,
    cpfCnpj: campoFormatado,
    numEntrada: e.numeroEntrada,
    dataEntrada: e.dataEntrada.formatar("dd/MM/yyyy"),
    notaFiscal: e.numeroComprovante?:"",
    solicitacao: e.numeroAnoSolicitacao?:"",
    processo: e.numeroAnoProcesso?:"",
    contrato: e.numeroAnoContrato?:"",
    natureza: e.naturezaMovimentacao?.descricao?:"",
    organograma: e.organograma.descricao,
    valorNota: e.valorEntrada,
    valorTotal: e.valorTotalItens,
    numeroEmpenho: numeroEmpenho,
    agrupador: agrupador
  ];
  
  fonte.inserirLinha(linha)
  //imprimir e
  //imprimir linha
}
retornar fonte;
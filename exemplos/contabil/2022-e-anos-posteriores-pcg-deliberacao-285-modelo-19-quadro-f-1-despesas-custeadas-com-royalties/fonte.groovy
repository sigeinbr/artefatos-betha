//Fonte Dinâmica - PCG (Deliberação 285) Modelo 19 - Quadro F.1 - Despesas Custeadas com Royalties por Grupo de Natureza de Despesa
esquema = [
  exercicio: Esquema.caracter,
  municipio: Esquema.caracter,
  descricao: Esquema.caracter,
  valorEmpenhado: Esquema.numero,
  valorLiquidado: Esquema.numero,
  valorPago: Esquema.numero,
  responsavelElaboracaoNome: Esquema.caracter,
  responsavelElaboracaoMatricula: Esquema.caracter,
  responsavelElaboracaoCargo: Esquema.caracter,
  responsavelContabilNome: Esquema.caracter,
  responsavelContabilMatricula: Esquema.caracter,
  responsavelContabilCrc: Esquema.caracter,
  prefeitoNome: Esquema.caracter
]
fonte = Dados.dinamico.v2.novo(esquema);

// Parametros
exercicio = parametros.exercicio.valor;
responsavelElaboracao = parametros.responsavelElaboracao?.valor?:0;
responsavelContabil = parametros.responsavelContabil?.valor?:0;
prefeito = parametros.prefeito?.valor?:0;
listaRecursosTCE = parametros.recursoTCE_royalties.selecionados.valor
imprimir "Parametros: exercicio = $exercicio, responsavelElaboracao = $responsavelElaboracao, responsavelContabil = $responsavelContabil, prefeito = $prefeito"

//Municipio
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
dadosEntidades = fonteEntidades.busca(campos: "municipio(nome)", primeiro:true)
municipio = dadosEntidades.municipio.nome;

//Assinaturas
responsavelElaboracaoNome = "";
responsavelElaboracaoMatricula = "";
responsavelElaboracaoCargo = "";
responsavelContabilNome = "";
responsavelContabilMatricula = "";
responsavelContabilCrc = "";
prefeitoNome = "";
se (responsavelElaboracao!=0){
  fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
  filtroResponsaveis = "id = $responsavelElaboracao"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, nome, camposAdicionais(padrao(matricula)), descricaoCargo")
  percorrer (dadosResponsaveis) { itemResponsaveis ->
    responsavelElaboracaoNome = itemResponsaveis.nome
    responsavelElaboracaoMatricula = itemResponsaveis.camposAdicionais?.padrao?.matricula?:""
    responsavelElaboracaoCargo = itemResponsaveis.descricaoCargo
  }
}
se (responsavelContabil!=0){
  fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
  filtroResponsaveis = "id = $responsavelContabil"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, nome, camposAdicionais(padrao(matricula)), registro")
  percorrer (dadosResponsaveis) { itemResponsaveis ->
    responsavelContabilNome = itemResponsaveis.nome
    responsavelContabilMatricula = itemResponsaveis.camposAdicionais?.padrao?.matricula?:""
    responsavelContabilCrc = itemResponsaveis.registro
  }
}
se (prefeito!=0){
  fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
  filtroResponsaveis = "id = $prefeito"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, nome")
  percorrer (dadosResponsaveis) { itemResponsaveis ->
    prefeitoNome = itemResponsaveis.nome
  }
}

//Criação do mapa de retorno
mapaRelatorio = [:];
mapaRelatorio['31'] = [descricao: 'Pessoal e Encargos', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]
mapaRelatorio['32'] = [descricao: 'Juros e encargos da Dívida', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]
mapaRelatorio['33'] = [descricao: 'Outras despesas correntes', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]
mapaRelatorio['44'] = [descricao: 'Investimentos', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]
mapaRelatorio['45'] = [descricao: 'Amortização de dívida', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]
mapaRelatorio['46'] = [descricao: 'Outras despesas de capital', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]
  
//Busca na Fonte
fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
filtroMovimentacaoContabilEmpenho = "exercicio.ano = $exercicio and empenho.exercicio = $exercicio"
camposMovimentacaoContabilEmpenho = "recursoEmpenho.numero, empenho.recursoVinculo.recurso.numero, naturezaDespesaEmpenho.numero, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado"
dadosMovimentacaoContabilEmpenho = fonteMovimentacaoContabilEmpenho.busca(criterio: filtroMovimentacaoContabilEmpenho,campos: camposMovimentacaoContabilEmpenho)
percorrer (dadosMovimentacaoContabilEmpenho) { mov ->
//  recursoTCE = mov.empenho.recursoVinculo.recurso?.camposAdicionais?.padrao?.recursos_tce?:recursoEmpenho?.camposAdicionais?.padrao?.recursos_tce:"";
  recursoTCE = mov.empenho?.recursoVinculo?.recurso?.numero?:mov.recursoEmpenho?.numero?:""
    /*mov.empenho.recursoVinculo.recurso?.camposAdicionais?.padrao?.recursos_tce
?: mov.recursoEmpenho?.camposAdicionais?.padrao?.recursos_tce
?: "";*/

  se(listaRecursosTCE.contains(recursoTCE)){
   // imprimir recursoTCE
    
    grupo = mov.naturezaDespesaEmpenho.numero.esquerda(2);
    empenhado = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    liquidado = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
    pago = mov.valorBaixadoBruto - mov.valorBaixadoAnulado + mov.valorRetidoBruto - mov.valorRetidoAnulado;
    mapaRelatorio[grupo].valorEmpenhado += empenhado;
    mapaRelatorio[grupo].valorLiquidado += liquidado;
    mapaRelatorio[grupo].valorPago += pago;
  }
}

//Inserir valores do mapa na fonte dinamica
mapaRelatorio.each{ k, v ->
  imprimir "$k -- $v"
  linha = [
    exercicio: exercicio,
    municipio: municipio,
    descricao: v.descricao,
    valorEmpenhado: v.valorEmpenhado,
    valorLiquidado: v.valorLiquidado, 
    valorPago: v.valorPago, 
    responsavelElaboracaoNome: responsavelElaboracaoNome,
    responsavelElaboracaoMatricula: responsavelElaboracaoMatricula,
    responsavelElaboracaoCargo: responsavelElaboracaoCargo,
    responsavelContabilNome: responsavelContabilNome,
    responsavelContabilMatricula: responsavelContabilMatricula,
    responsavelContabilCrc: responsavelContabilCrc,
    prefeitoNome: prefeitoNome
  ]
  
  fonte.inserirLinha(linha);
  imprimir linha  
}

//Retorno
retornar fonte;
//Fonte Dinâmica - PCG (Deliberação 285) Modelo 15 - Quadro E.1 - Despesas Realizadas em Ações e Serviços Públicos de Saúde - ASPS por Grupo de Natureza de Despesa
esquema = [
  municipio: Esquema.caracter,
  exercicio: Esquema.caracter,
  descricao: Esquema.caracter,
  valorEmpenhado: Esquema.numero,
  valorLiquidado: Esquema.numero,
  valorPago: Esquema.numero,
  
  //Assinaturas
  //Resp Elaboração
  responsavelElaboracaoNome: Esquema.caracter,
  responsavelElaboracaoMatricula: Esquema.caracter, 
  responsavelElaboracaoCargo: Esquema.caracter,
  
  //Resp Setor Contábil
  responsavelContabilNome: Esquema.caracter,
  responsavelContabilMatricula: Esquema.caracter,
  responsavelContabilCrc: Esquema.caracter,
  
  //Pref municipal
  prefeitoNome: Esquema.caracter,
]
fonte = Dados.dinamico.v2.novo(esquema);

// Parametros
exercicio = parametros.exercicio.valor;
responsavelElaboracao = parametros.responsavelElaboracao?.valor?:0;
responsavelContabil = parametros.responsavelContabil?.valor?:0;
prefeito = parametros.prefeito?.valor?:0;

// Municipio 
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
dadosEntidades = fonteEntidades.busca(campos: "municipio(nome)", primeiro:true)
municipio = dadosEntidades.municipio.nome;

// Assinatura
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
mapaRelatorio['45'] = [descricao: 'Inversões financeiras', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]
mapaRelatorio['46'] = [descricao: 'Amortização da dívida', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]

//listaRecursosTCE = ['15307000','15303000','15306000','15400000','15304000','11400000','12400000']

//Busca na Fonte
fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
filtroMovimentacaoContabilEmpenho = "exercicio.ano = $exercicio and empenho.exercicio = $exercicio and funcao.numero = 10"
camposMovimentacaoContabilEmpenho = "empenho.recursoVinculo.recurso.camposAdicionais.padrao.recursos_tce, naturezaDespesaEmpenho.numero, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado"
dadosMovimentacaoContabilEmpenho = fonteMovimentacaoContabilEmpenho.busca(criterio: filtroMovimentacaoContabilEmpenho,campos: camposMovimentacaoContabilEmpenho)
percorrer (dadosMovimentacaoContabilEmpenho) { mov ->
  recursoTCE = mov.empenho.recursoVinculo.recurso?.camposAdicionais?.padrao?.recursos_tce?:"";
    grupo = mov.naturezaDespesaEmpenho.numero.esquerda(2);
    empenhado = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    liquidado = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
    pago = mov.valorBaixadoBruto - mov.valorBaixadoAnulado + mov.valorRetidoBruto - mov.valorRetidoAnulado;
    mapaRelatorio[grupo].valorEmpenhado += empenhado;
    mapaRelatorio[grupo].valorLiquidado += liquidado;
    mapaRelatorio[grupo].valorPago += pago;
}

//Inserir valores do mapa na fonte dinamica
mapaRelatorio.each{ k, v ->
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

fonte.inserirLinha(linha);

retornar fonte;
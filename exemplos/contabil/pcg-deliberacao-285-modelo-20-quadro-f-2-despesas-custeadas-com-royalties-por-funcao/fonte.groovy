//Fonte Dinâmica - PCG (Deliberação 285) Modelo 20 - Quadro F.2 - Despesas Custeadas com Royalties por Função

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

mapaFuncao = [:];
listaRecursosTCE = ['11400000','12400000','15306000','15307000','15303000','15304000','15400000'];

//Busca na Fonte
fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
filtroMovimentacaoContabilEmpenho = "exercicio.ano = $exercicio and empenho.exercicio = $exercicio"
camposMovimentacaoContabilEmpenho = "empenho.recursoVinculo.recurso.camposAdicionais.padrao.recursos_tce, despesa.funcao.numero, despesa.funcao.descricao, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado"
ordenacaoMovimentacaoContabilEmpenho = "funcao.numero"
dadosMovimentacaoContabilEmpenho = fonteMovimentacaoContabilEmpenho.busca(criterio: filtroMovimentacaoContabilEmpenho,campos: camposMovimentacaoContabilEmpenho, ordenacao: ordenacaoMovimentacaoContabilEmpenho)
percorrer (dadosMovimentacaoContabilEmpenho) { mov ->
  recursoTCE = mov.empenho.recursoVinculo.recurso?.camposAdicionais?.padrao?.recursos_tce?:"";
  se(listaRecursosTCE.contains(recursoTCE)){
    chaveMapa = [numero: mov.despesa.funcao.numero]
    se(!mapaFuncao[chaveMapa]){
      mapaFuncao[chaveMapa] = [
        descricao: mov.despesa.funcao.descricao, 
        valorEmpenhado: mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado,
        valorLiquidado: mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado,
        valorPago: mov.valorBaixadoBruto - mov.valorBaixadoAnulado + mov.valorRetidoBruto - mov.valorRetidoAnulado
      ]
    } senao{
      mapaFuncao[chaveMapa].valorEmpenhado += mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado
      mapaFuncao[chaveMapa].valorLiquidado += mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado
      mapaFuncao[chaveMapa].valorPago += mov.valorBaixadoBruto - mov.valorBaixadoAnulado + mov.valorRetidoBruto - mov.valorRetidoAnulado
    }
  }
}


mapaFuncao.each{ k, v ->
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
retornar fonte;
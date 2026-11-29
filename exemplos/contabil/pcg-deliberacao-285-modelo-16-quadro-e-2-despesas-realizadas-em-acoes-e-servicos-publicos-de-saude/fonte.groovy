//Fonte Dinâmica - PCG (Deliberação 285) Modelo 16 - Quadro E.2 - Despesas Realizadas em Ações e Serviços Públicos de Saúde - ASPS por Fonte de Recurso
esquema = [
  municipio: Esquema.caracter,
  exercicio: Esquema.caracter,
  descricao: Esquema.caracter,
  outrasFontesDescricao: Esquema.caracter,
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

//Parametros
exercicio = parametros.exercicio.valor;
responsavelElaboracao = parametros.responsavelElaboracao?.valor?:0;
responsavelContabil = parametros.responsavelContabil?.valor?:0;
prefeito = parametros.prefeito?.valor?:0;

//Teste Parametros
imprimir "Parametros: exercicio = $exercicio, responsavelElaboracao = $responsavelElaboracao, responsavelContabil = $responsavelContabil, prefeito = $prefeito"

//Municipio
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
dadosEntidades = fonteEntidades.busca(campos: "municipio(nome)", primeiro:true)
municipio = dadosEntidades.municipio.nome;

//Assinaturas
//Inicializa em branco, para quando não houver, não trazer "null"
responsavelElaboracaoNome = "";
responsavelElaboracaoMatricula = "";
responsavelElaboracaoCargo = "";
responsavelContabilNome = "";
responsavelContabilMatricula = "";
responsavelContabilCrc = "";
prefeitoNome = "";
if (responsavelElaboracao!=0){
  fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
  filtroResponsaveis = "id = $responsavelElaboracao"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, nome, camposAdicionais(padrao(matricula)), descricaoCargo")
  percorrer (dadosResponsaveis) { itemResponsaveis ->
    responsavelElaboracaoNome = itemResponsaveis.nome
    responsavelElaboracaoMatricula = itemResponsaveis.camposAdicionais?.padrao?.matricula?:""
    responsavelElaboracaoCargo = itemResponsaveis.descricaoCargo
  }
}
if (responsavelContabil!=0){
  fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
  filtroResponsaveis = "id = $responsavelContabil"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, nome, camposAdicionais(padrao(matricula)), registro")
  percorrer (dadosResponsaveis) { itemResponsaveis ->
    responsavelContabilNome = itemResponsaveis.nome
    responsavelContabilMatricula = itemResponsaveis.camposAdicionais?.padrao?.matricula?:""
    responsavelContabilCrc = itemResponsaveis.registro
  }
}
if (prefeito!=0){
  fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
  filtroResponsaveis = "id = $prefeito"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, nome")
  percorrer (dadosResponsaveis) { itemResponsaveis ->
    prefeitoNome = itemResponsaveis.nome
  }
}

//Criação do mapa de retorno
mapaRelatorio = [:];
mapaRelatorio[0] = [descricao: 'IMPOSTOS E TRANSFERÊNCIAS DE IMPOSTOS', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]
mapaRelatorio[1] = [descricao: 'SISTEMA ÚNICO DE SAÚDE - SUS (União e Estado)', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]
mapaRelatorio[2] = [descricao: 'ROYALTIES', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]
mapaRelatorio[3] = [descricao: 'CONVÊNIOS', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]
mapaRelatorio[4] = [descricao: 'OPERAÇÕES DE CRÉDITOS', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]
mapaRelatorio[5] = [descricao: 'OUTRAS FONTES: (ESPECIFICAR)', valorEmpenhado: 0, valorLiquidado: 0, valorPago: 0]

listaRecursosImpostos = ['10010000','11110000','12110000','11500000','12500000']
listaRecursosSus = ['12150000','12130000','12120000']
listaRecursosRoyalties = ['15307000','15303000','15306000','15400000','15304000' ,'11400000','12400000']
listaRecursosConvenios = ['15100000','15200000', '15103110' ,'13123110','13120000','11250000','11253110','12200000','12203110']
listaRecursosOperacoes = ['19200017','19200041','19200011','11300000','12300000']
listaRecursosDescricao = []

//Busca na Fonte
fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
filtroMovimentacaoContabilEmpenho = "exercicio.ano = $exercicio and empenho.exercicio = $exercicio and funcao.numero = 10"
camposMovimentacaoContabilEmpenho = "empenho.recursoVinculo.recurso.camposAdicionais.padrao.recursos_tce, empenho.recursoVinculo.recurso.descricao, naturezaDespesaEmpenho.numero, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado"
dadosMovimentacaoContabilEmpenho = fonteMovimentacaoContabilEmpenho.busca(criterio: filtroMovimentacaoContabilEmpenho,campos: camposMovimentacaoContabilEmpenho)

percorrer (dadosMovimentacaoContabilEmpenho) { mov ->
  recursoTCE = mov.empenho.recursoVinculo.recurso?.camposAdicionais?.padrao?.recursos_tce?:"";

  //IMPOSTOS E TRANSFERÊNCIAS DE IMPOSTOS
  if(listaRecursosImpostos.contains(recursoTCE)){
    empenhado = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    liquidado = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
    pago = mov.valorBaixadoBruto - mov.valorBaixadoAnulado + mov.valorRetidoBruto - mov.valorRetidoAnulado;
    mapaRelatorio[0].valorEmpenhado += empenhado;
    mapaRelatorio[0].valorLiquidado += liquidado;
    mapaRelatorio[0].valorPago += pago;
  }
  
    //SISTEMA ÚNICO DE SAÚDE - SUS (União e Estado)
  else if(listaRecursosSus.contains(recursoTCE)){
    empenhado = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    liquidado = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
    pago = mov.valorBaixadoBruto - mov.valorBaixadoAnulado + mov.valorRetidoBruto - mov.valorRetidoAnulado;
    mapaRelatorio[1].valorEmpenhado += empenhado;
    mapaRelatorio[1].valorLiquidado += liquidado;
    mapaRelatorio[1].valorPago += pago;
  }
  
    //ROYALTIES
  else if(listaRecursosRoyalties.contains(recursoTCE)){
    empenhado = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    liquidado = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
    pago = mov.valorBaixadoBruto - mov.valorBaixadoAnulado + mov.valorRetidoBruto - mov.valorRetidoAnulado;
    mapaRelatorio[2].valorEmpenhado += empenhado;
    mapaRelatorio[2].valorLiquidado += liquidado;
    mapaRelatorio[2].valorPago += pago;
  }
  
    //CONVÊNIOS
  else if(listaRecursosConvenios.contains(recursoTCE)){
    empenhado = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    liquidado = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
    pago = mov.valorBaixadoBruto - mov.valorBaixadoAnulado + mov.valorRetidoBruto - mov.valorRetidoAnulado;
    mapaRelatorio[3].valorEmpenhado += empenhado;
    mapaRelatorio[3].valorLiquidado += liquidado;
    mapaRelatorio[3].valorPago += pago;
  }
  
    //OPERAÇÕES DE CRÉDITOS
  else if(listaRecursosOperacoes.contains(recursoTCE)){
    empenhado = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    liquidado = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
    pago = mov.valorBaixadoBruto - mov.valorBaixadoAnulado + mov.valorRetidoBruto - mov.valorRetidoAnulado;
    mapaRelatorio[4].valorEmpenhado += empenhado;
    mapaRelatorio[4].valorLiquidado += liquidado;
    mapaRelatorio[4].valorPago += pago;
    
  }
  
  //SE NENHUM DOS RECURSOS ACIMA, ENTÃO: "OUTRAS FONTES: (ESPECIFICAR)"
  else{
    empenhado = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    liquidado = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
    pago = mov.valorBaixadoBruto - mov.valorBaixadoAnulado + mov.valorRetidoBruto - mov.valorRetidoAnulado;
    mapaRelatorio[5].valorEmpenhado += empenhado;
    mapaRelatorio[5].valorLiquidado += liquidado;
    mapaRelatorio[5].valorPago += pago;
    listaRecursosImpostos.contains(recursoTCE)
    if (!listaRecursosDescricao.contains(mov.empenho.recursoVinculo.recurso.descricao)){
    	listaRecursosDescricao << mov.empenho.recursoVinculo.recurso.descricao
    }
  }
  
}

//Define o campo outrasFontesDescricao
listaRecursosDescricao.sort()
outrasFontesDescricao = ""
percorrer(listaRecursosDescricao){
  outrasFontesDescricao += item
  if(indice < listaRecursosDescricao.size()-1){
  	outrasFontesDescricao += ", "
  }  	
}

//Inserir valores do mapa na fonte dinamica
mapaRelatorio.each{ k, v ->
linha = [
   municipio: municipio,
   exercicio: exercicio,
   descricao: v.descricao,
   outrasFontesDescricao: outrasFontesDescricao,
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
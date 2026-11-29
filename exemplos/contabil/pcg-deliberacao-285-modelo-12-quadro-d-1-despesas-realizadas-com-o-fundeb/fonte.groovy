//Fonte Dinâmica - PCG (Deliberação 285) Modelo 12 - Quadro D.1 - Despesas Realizadas com o FUNDEB
esquema = [
  exercicio: Esquema.caracter,
  municipio: Esquema.caracter,
  subFuncao: Esquema.caracter,
  valorMagisterioEmpenhado: Esquema.numero,
  valorMagisterioEmpenhadoOutras: Esquema.numero,
  valorMagisterioLiquidado: Esquema.numero,
  valorMagisterioLiquidadoOutras: Esquema.numero,
  valorMagisterioPago: Esquema.numero,
  valorMagisterioPagoOutras: Esquema.numero,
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
mapaRelatorio[122] = [descricao: 'Administração Geral', valorMagisterioEmpenhado: 0, valorMagisterioEmpenhadoOutras: 0,valorMagisterioLiquidado: 0, valorMagisterioLiquidadoOutras: 0, valorMagisterioPago: 0, valorMagisterioPagoOutras: 0]
mapaRelatorio[306] = [descricao: 'Alimentação', valorMagisterioEmpenhado: 0, valorMagisterioEmpenhadoOutras: 0,valorMagisterioLiquidado: 0, valorMagisterioLiquidadoOutras: 0, valorMagisterioPago: 0, valorMagisterioPagoOutras: 0]
mapaRelatorio[361] = [descricao: 'Ensino Fundamental',valorMagisterioEmpenhado: 0, valorMagisterioEmpenhadoOutras: 0,valorMagisterioLiquidado: 0, valorMagisterioLiquidadoOutras: 0, valorMagisterioPago: 0, valorMagisterioPagoOutras: 0]
mapaRelatorio[365] = [descricao: 'Educação Infantil', valorMagisterioEmpenhado: 0, valorMagisterioEmpenhadoOutras: 0,valorMagisterioLiquidado: 0, valorMagisterioLiquidadoOutras: 0, valorMagisterioPago: 0, valorMagisterioPagoOutras: 0]
mapaRelatorio[366] = [descricao: 'Educação Jovens e Adultos', valorMagisterioEmpenhado: 0, valorMagisterioEmpenhadoOutras: 0,valorMagisterioLiquidado: 0, valorMagisterioLiquidadoOutras: 0, valorMagisterioPago: 0, valorMagisterioPagoOutras: 0]
mapaRelatorio[367] = [descricao: 'Educação Especial', valorMagisterioEmpenhado: 0, valorMagisterioEmpenhadoOutras: 0,valorMagisterioLiquidado: 0, valorMagisterioLiquidadoOutras: 0, valorMagisterioPago: 0, valorMagisterioPagoOutras: 0]
mapaRelatorio[999] = [descricao: 'Outras Subfunções', valorMagisterioEmpenhado: 0, valorMagisterioEmpenhadoOutras: 0,valorMagisterioLiquidado: 0, valorMagisterioLiquidadoOutras: 0, valorMagisterioPago: 0, valorMagisterioPagoOutras: 0]

se (exercicio == 2025) {
listaRecursosTCE60 = ['15401070','15411070','15421070','15461070']
listaRecursosTCE40 = ['15400000','15410000','15420000','15430000']
}  senao {
listaRecursosTCE60 = ['11120000','11510000']
listaRecursosTCE40 = ['11130000']
}

empenhado = 0;
liquidado = 0;
pago = 0;
empenhadoOutras = 0;
liquidadoOutras = 0;
pagoOutras = 0;

//Busca na Fonte
fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
filtroMovimentacaoContabilEmpenho = "exercicio.ano = $exercicio and empenho.exercicio = $exercicio and funcao.numero = 12"
camposMovimentacaoContabilEmpenho = "empenho.despesa.subfuncao.numero, empenho.recursoVinculo.recurso.camposAdicionais.padrao.recursos_tce, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado"
dadosMovimentacaoContabilEmpenho = fonteMovimentacaoContabilEmpenho.busca(criterio: filtroMovimentacaoContabilEmpenho,campos: camposMovimentacaoContabilEmpenho)

percorrer (dadosMovimentacaoContabilEmpenho) {  mov ->
  recursoTCE = mov.empenho.recursoVinculo.recurso?.camposAdicionais?.padrao?.recursos_tce?:"";
  subFuncao = mov.empenho.despesa.subfuncao.numero;
  se(listaRecursosTCE60.contains(recursoTCE)){
    empenhado = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    liquidado = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
    pago = (mov.valorBaixadoBruto - mov.valorBaixadoAnulado) + (mov.valorRetidoBruto - mov.valorRetidoAnulado);
    mapaRelatorio[subFuncao].valorMagisterioEmpenhado += empenhado;
    mapaRelatorio[subFuncao].valorMagisterioLiquidado += liquidado;
    mapaRelatorio[subFuncao].valorMagisterioPago += pago;
    continuar();
  }
  se(listaRecursosTCE40.contains(recursoTCE)){
    empenhadoOutras = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    liquidadoOutras = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
    pagoOutras = (mov.valorBaixadoBruto - mov.valorBaixadoAnulado) + (mov.valorRetidoBruto - mov.valorRetidoAnulado);
    mapaRelatorio[subFuncao].valorMagisterioEmpenhadoOutras += empenhadoOutras;
    mapaRelatorio[subFuncao].valorMagisterioLiquidadoOutras += liquidadoOutras;
    mapaRelatorio[subFuncao].valorMagisterioPagoOutras += pagoOutras;
    continuar();
  }
  se((listaRecursosTCE60.contains(recursoTCE) || listaRecursosTCE40.contains(recursoTCE)) && subFuncao.naoContidoEm(122,306,361,365,366,367)){
  //FUNDEB 60
  empenhado = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
  liquidado = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
  pago = (mov.valorBaixadoBruto - mov.valorBaixadoAnulado) + (mov.valorRetidoBruto - mov.valorRetidoAnulado);
  mapaRelatorio[999].valorMagisterioEmpenhado += empenhado;
  mapaRelatorio[999].valorMagisterioLiquidado += liquidado;
  mapaRelatorio[999].valorMagisterioPago += pago;
  //FUNDEB 40
  empenhadoOutras = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
  liquidadoOutras = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
  pagoOutras = (mov.valorBaixadoBruto - mov.valorBaixadoAnulado) + (mov.valorRetidoBruto - mov.valorRetidoAnulado);
  mapaRelatorio[999].valorMagisterioEmpenhadoOutras += empenhadoOutras;
  mapaRelatorio[999].valorMagisterioLiquidadoOutras += liquidadoOutras;
  mapaRelatorio[999].valorMagisterioPagoOutras += pagoOutras;
  }
  
}


//Inserir valores do mapa na fonte dinamica
mapaRelatorio.each{ k, v ->
  linha = [
    exercicio: exercicio,
    municipio: municipio,
    subFuncao: v.descricao,
    valorMagisterioEmpenhado: v.valorMagisterioEmpenhado,
    valorMagisterioEmpenhadoOutras:  v.valorMagisterioEmpenhadoOutras,
    valorMagisterioLiquidado: v.valorMagisterioLiquidado,
    valorMagisterioLiquidadoOutras: v.valorMagisterioLiquidadoOutras,
    valorMagisterioPago: v.valorMagisterioPago,
    valorMagisterioPagoOutras: v.valorMagisterioPagoOutras,
    responsavelElaboracaoNome: responsavelElaboracaoNome,
    responsavelElaboracaoMatricula: responsavelElaboracaoMatricula,
    responsavelElaboracaoCargo: responsavelElaboracaoCargo,
    responsavelContabilNome: responsavelContabilNome,
    responsavelContabilMatricula: responsavelContabilMatricula,
    responsavelContabilCrc: responsavelContabilCrc,
    prefeitoNome: prefeitoNome
  ]
  
  fonte.inserirLinha(linha); 
  imprimir linha;
}

//Retorno
retornar fonte;
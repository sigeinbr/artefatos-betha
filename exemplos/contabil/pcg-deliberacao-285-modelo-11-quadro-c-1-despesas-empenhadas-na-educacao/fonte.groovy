//PCG (Deliberação 285) Modelo 11 - Quadro C.1 - Despesas Empenhadas na Educação

esquema = [ 
  municipio: Esquema.caracter,
  exercicio: Esquema.caracter,
  subfuncao: Esquema.caracter,
  valorImpostosTransferencias: Esquema.numero,
  valorFundeb: Esquema.numero, 
  valorRoyalties: Esquema.numero,
  valorFnde: Esquema.numero,
  valorDemaisFontes: Esquema.numero,
  totalSubfuncao: Esquema.numero,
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
responsavelElaboracao = parametros.responsavelElaboracao?.selecionado?.valor?:0;
responsavelContabil = parametros.responsavelContabil?.selecionado?.valor?:0;
prefeito = parametros.prefeito?.selecionado?.valor?:0;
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

//Mapas para sub-funções
mapaRelatorio = [:];
mapaRelatorio[122] = [descricao: 'Administração Geral', valorImpostosTransferencias: 0, valorFundeb: 0, valorRoyalties: 0, valorFnde: 0, valorDemaisFontes: 0, totalSubfuncao: 0]
mapaRelatorio[306] = [descricao: 'Alimentação', valorImpostosTransferencias: 0, valorFundeb: 0, valorRoyalties: 0, valorFnde: 0, valorDemaisFontes: 0, totalSubfuncao: 0]
mapaRelatorio[361] = [descricao: 'Ensino Fundamental', valorImpostosTransferencias: 0, valorFundeb: 0, valorRoyalties: 0, valorFnde: 0, valorDemaisFontes: 0, totalSubfuncao: 0]
mapaRelatorio[362] = [descricao: 'Ensino Médio', valorImpostosTransferencias: 0, valorFundeb: 0, valorRoyalties: 0, valorFnde: 0, valorDemaisFontes: 0, totalSubfuncao: 0]
mapaRelatorio[363] = [descricao: 'Ensino Profissional', valorImpostosTransferencias: 0, valorFundeb: 0, valorRoyalties: 0, valorFnde: 0, valorDemaisFontes: 0, totalSubfuncao: 0]
mapaRelatorio[364] = [descricao: 'Ensino Superior', valorImpostosTransferencias: 0, valorFundeb: 0, valorRoyalties: 0, valorFnde: 0, valorDemaisFontes: 0, totalSubfuncao: 0]
mapaRelatorio[365] = [descricao: 'Educação Infantil', valorImpostosTransferencias: 0, valorFundeb: 0, valorRoyalties: 0, valorFnde: 0, valorDemaisFontes: 0, totalSubfuncao: 0]
mapaRelatorio[366] = [descricao: 'Educação Jovens e Adultos', valorImpostosTransferencias: 0, valorFundeb: 0, valorRoyalties: 0, valorFnde: 0, valorDemaisFontes: 0, totalSubfuncao: 0]
mapaRelatorio[367] = [descricao: 'Educação Especial', valorImpostosTransferencias: 0, valorFundeb: 0, valorRoyalties: 0, valorFnde: 0, valorDemaisFontes: 0, totalSubfuncao: 0]

listaTCEImpostosTransferencias = ['10010000','11110000','12110000','11500000','12500000']
listaTCEFundeb = ['11510000','11130000','11120000']
listaTCERoyalties = ['15307000','15303000','15306000','15400000','15304000','11400000','12400000']
listaTCEFNDE = ['11240000','11210000','11220000','11230000','11200000']

impostosTransferencias = 0;
fundeb = 0;
royalties = 0;
fnde = 0;
demaisFontes = 0;

//Busca dos Dados na Fonte
fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
filtroMovimentacaoContabilEmpenho = "exercicio.ano = $exercicio and empenho.exercicio = $exercicio and funcao.numero = 12"
camposMovimentacaoContabilEmpenho = "empenho.despesa.subfuncao.numero, empenho.despesa.funcao.numero, empenho.recursoVinculo.recurso(numero, camposAdicionais.padrao.recursos_tce), naturezaDespesaEmpenho.numero, valorEmpenhadoBruto, valorEmpenhadoAnulado"
dadosMovimentacaoContabilEmpenho = fonteMovimentacaoContabilEmpenho.busca(criterio: filtroMovimentacaoContabilEmpenho,campos: camposMovimentacaoContabilEmpenho)
percorrer (dadosMovimentacaoContabilEmpenho) { mov ->
  recursoTCE = mov.empenho.recursoVinculo.recurso?.camposAdicionais?.padrao?.recursos_tce?:"";
  subFuncao = mov.empenho.despesa.subfuncao.numero;
  
  //Adicionando Subfunções não previstas para que o cliente perceba que provalmente usou uma sub-função indevida
  se(!(subFuncao in mapaRelatorio.keySet())){
    mapaRelatorio[subFuncao] = [descricao: "Subfunção $subFuncao", valorImpostosTransferencias: 0, valorFundeb: 0, valorRoyalties: 0, valorFnde: 0, valorDemaisFontes: 0, totalSubfuncao: 0]
  }
  
  se(listaTCEImpostosTransferencias.contains(recursoTCE)){
    impostosTransferencias = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    mapaRelatorio[subFuncao].valorImpostosTransferencias += impostosTransferencias;
    mapaRelatorio[subFuncao].totalSubfuncao += impostosTransferencias;
    continuar();
  } 
  se(listaTCEFundeb.contains(recursoTCE)){
    fundeb = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    mapaRelatorio[subFuncao].valorFundeb += fundeb;
    mapaRelatorio[subFuncao].totalSubfuncao += fundeb;
    continuar();
  }
  se(listaTCERoyalties.contains(recursoTCE)){
    royalties = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    mapaRelatorio[subFuncao].valorRoyalties += royalties;
    mapaRelatorio[subFuncao].totalSubfuncao += royalties;
    continuar();
  }
  se(listaTCEFNDE.contains(recursoTCE)){
    fnde = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    mapaRelatorio[subFuncao].valorFnde += fnde;
    mapaRelatorio[subFuncao].totalSubfuncao += fnde;
    continuar();
  }
  
  demaisFontes = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
  mapaRelatorio[subFuncao].valorDemaisFontes += demaisFontes;
  mapaRelatorio[subFuncao].totalSubfuncao += demaisFontes
  
}

mapaRelatorio.each{ k, v ->
  linha = [
    municipio: municipio,
    exercicio: exercicio,
    subfuncao: v.descricao,
    valorImpostosTransferencias: v.valorImpostosTransferencias,
    valorFundeb: v.valorFundeb,
    valorRoyalties: v.valorRoyalties,
    valorFnde: v.valorFnde,
    valorDemaisFontes: v.valorDemaisFontes,
    totalSubfuncao: v.totalSubfuncao,
    responsavelElaboracaoNome: responsavelElaboracaoNome,
    responsavelElaboracaoMatricula: responsavelElaboracaoMatricula,
    responsavelElaboracaoCargo: responsavelElaboracaoCargo,
    responsavelContabilNome: responsavelContabilNome,
    responsavelContabilMatricula: responsavelContabilCrc,
    responsavelContabilCrc: responsavelContabilCrc,
    prefeitoNome: prefeitoNome
  ]
  
  fonte.inserirLinha(linha);
  imprimir linha
}

retornar fonte
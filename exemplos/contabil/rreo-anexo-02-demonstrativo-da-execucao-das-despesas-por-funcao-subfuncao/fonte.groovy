componenteAnexo2 = Scripts.componente_rreo_anexo2_2019.importar();

//CRIA ESQUEMA
camposDinamicos = [ 
  numeroFuncao: Esquema.caracter,
  descricaoFuncao: Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  descricaoSubFuncao: Esquema.caracter,
  totalPrevisto: Esquema.numero,
  totalAtualizacao: Esquema.numero,
  totalEmpenhadoNoPeriodo: Esquema.numero,
  totalEmpenhadoAtePeriodo: Esquema.numero,
  totalLiquidadoNoPeriodo: Esquema.numero,
  totalLiquidadoAtePeriodo: Esquema.numero,
  totalEmpenho: Esquema.numero,
  totalLiquidado: Esquema.numero,
  percentualEmpenhado: Esquema.numero,
  percentualLiquidado: Esquema.numero,
  ehIntra: Esquema.caracter,
  nomeAssinante1: Esquema.caracter,
  funcaoAssinante1: Esquema.caracter,
  nomeAssinante2: Esquema.caracter,
  funcaoAssinante2: Esquema.caracter,
  nomeAssinante3:Esquema.caracter,
  funcaoAssinante3: Esquema.caracter,
  nomeAssinante4: Esquema.caracter,
  funcaoAssinante4: Esquema.caracter,
  nomeAssinante5: Esquema.caracter,
  funcaoAssinante5: Esquema.caracter,
  dataAtual: Esquema.caracter
];  

fonte = Dados.dinamico.v2.novo(camposDinamicos);  

//PARAMETROS
exercicio       = parametros.exercicio.valor;
exercicio       = parametros.exercicio.valor;
consolidado     = parametros.consolidado?.selecionado?.valor;
entidadesLista  = parametros.entidade?.valor?:nulo;
emissao         = parametros.emissao?.selecionado?.valor?:nulo;
periodo         = parametros.periodo.valor;
assinatura      = parametros.assinatura?.valor?:nulo;

if(periodo > 12){
  suspender("\n[ERRO] - O argumento 'Período', deve ser compreendido entre 1 e 12!")
}



// pré defininndo as entidades conforme os parâmetros
//Data atual a ser gerada no Relatório
dataAtual = Datas.hoje();
dataAtual = dataAtual.formatar('dd/MM/yyyy');

fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "";

se(consolidado == "N"){
  criterioEntidades = "id in ($entidadesLista)"
}senao{
  criterioEntidades = "id > 0 ";
  
}
listaEntidade = [];
percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
}

DadoscomponenteAnexo2 = componenteAnexo2.listaQuadroCompletoRelatorio(exercicio,consolidado,listaEntidade,emissao,periodo,assinatura);

percorrer(DadoscomponenteAnexo2){DadoscomponenteAnexo2 ->
  
  numeroFuncao= DadoscomponenteAnexo2.numeroFuncao;
  descricaoFuncao= DadoscomponenteAnexo2.descricaoFuncao;
  numeroSubfuncao= DadoscomponenteAnexo2.numeroSubfuncao;
  descricaoSubFuncao= DadoscomponenteAnexo2.descricaoSubFuncao;
  totalPrevisto= DadoscomponenteAnexo2.totalPrevisto;
  totalAtualizacao= DadoscomponenteAnexo2.totalAtualizacao;
  totalEmpenhadoNoPeriodo= DadoscomponenteAnexo2.totalEmpenhadoNoPeriodo;
  totalEmpenhadoAtePeriodo= DadoscomponenteAnexo2.totalEmpenhadoAtePeriodo;
  totalLiquidadoNoPeriodo= DadoscomponenteAnexo2.totalLiquidadoNoPeriodo;
  totalLiquidadoAtePeriodo= DadoscomponenteAnexo2.totalLiquidadoAtePeriodo;
  totalEmpenho= DadoscomponenteAnexo2.totalEmpenho;
  totalLiquidado= DadoscomponenteAnexo2.totalLiquidado;
  percentualEmpenhado= DadoscomponenteAnexo2.percentualEmpenhado;
  percentualLiquidado= DadoscomponenteAnexo2.percentualLiquidado;
  ehIntra= DadoscomponenteAnexo2.ehIntra;
  nomeAssinante1= DadoscomponenteAnexo2.nomeAssinante1;
  funcaoAssinante1= DadoscomponenteAnexo2.funcaoAssinante1;
  nomeAssinante2= DadoscomponenteAnexo2.nomeAssinante2;
  funcaoAssinante2= DadoscomponenteAnexo2.funcaoAssinante2;
  nomeAssinante3= DadoscomponenteAnexo2.nomeAssinante3;
  funcaoAssinante3= DadoscomponenteAnexo2.funcaoAssinante3;
  nomeAssinante4= DadoscomponenteAnexo2.nomeAssinante4;
  funcaoAssinante4= DadoscomponenteAnexo2.funcaoAssinante4;
  nomeAssinante5= DadoscomponenteAnexo2.nomeAssinante5;
  funcaoAssinante5= DadoscomponenteAnexo2.funcaoAssinante5;
  
  fonte.inserirLinha([
    numeroFuncao: numeroFuncao,
    descricaoFuncao: descricaoFuncao,
    numeroSubfuncao: numeroSubfuncao,
    descricaoSubFuncao: descricaoSubFuncao,
    totalPrevisto: Numeros.arredonda(totalPrevisto,2),
    totalAtualizacao: Numeros.arredonda(totalAtualizacao,2),
    totalEmpenhadoNoPeriodo: Numeros.arredonda(totalEmpenhadoNoPeriodo,2),
    totalEmpenhadoAtePeriodo: Numeros.arredonda(totalEmpenhadoAtePeriodo,2),
    totalLiquidadoNoPeriodo: Numeros.arredonda(totalLiquidadoNoPeriodo,2),
    totalLiquidadoAtePeriodo: Numeros.arredonda(totalLiquidadoAtePeriodo,2),
    totalEmpenho: Numeros.arredonda(totalEmpenho,2),
    totalLiquidado: Numeros.arredonda(totalLiquidado,2),
    percentualEmpenhado: Numeros.arredonda(percentualEmpenhado,2),
    percentualLiquidado: Numeros.arredonda(percentualLiquidado,2),
    ehIntra: ehIntra,
    nomeAssinante1: nomeAssinante1,
    funcaoAssinante1: funcaoAssinante1,
    nomeAssinante2: nomeAssinante2,
    funcaoAssinante2: funcaoAssinante2,
    nomeAssinante3: nomeAssinante3,
    funcaoAssinante3: funcaoAssinante3,
    nomeAssinante4: nomeAssinante4,
    funcaoAssinante4: funcaoAssinante4,
    nomeAssinante5: nomeAssinante5,
    funcaoAssinante5: funcaoAssinante5,
    dataAtual: dataAtual
  ]);
  
}

retornar fonte;
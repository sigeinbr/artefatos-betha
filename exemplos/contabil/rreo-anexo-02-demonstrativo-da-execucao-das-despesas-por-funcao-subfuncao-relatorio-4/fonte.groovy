
// importando um componente
componenteAnexo2 = importar "componente_rreo_anexo2_2026";
utilitarios = importar "utilitarios_contabil_cloud";

//CRIA ESQUEMA
camposDinamicos = [
  numeroFuncao: Esquema.caracter,
  numeroFuncaoInt: Esquema.inteiro,
  descricaoFuncao: Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  descricaoSubFuncao: Esquema.caracter,
  descricaoSubFuncaoAux: Esquema.caracter,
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
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ]),
  dataAtual: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(camposDinamicos);

//PARAMETROS
exercicio      = parametros.exercicio.valor;
exercicio      = parametros.exercicio.valor;
consolidado    = parametros.consolidado?.selecionado?.valor;
entidadesLista = parametros.entidade?.valor?:nulo;
emissao        = parametros.emissao?.selecionado?.valor?:nulo;
periodo        = parametros.periodo.valor;
assinatura     = parametros.assinatura?.valor?:nulo;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = []
def p_assinatura_fonte = null

if(periodo > 12){
  suspender("\n[ERRO] - O argumento 'Período', deve ser compreendido entre 1 e 12!")
}

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

// pré defininndo as entidades conforme os parâmetros
//Data atual a ser gerada no Relatório
dataAtual = Datas.hoje();
dataAtual = dataAtual.formatar('dd/MM/yyyy');

listaEntidade = [];

//ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = []
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

fonteEntidades = Dados.suite.licenciamento.v1.entidades;
camposEntidades = "id";
criterioEntidades = "";

if(consolidado == "S" || entidadesLista == nulo){
  criterioEntidades = "id > 0 ";
}else{
  criterioEntidades = "id in ($entidadesLista)";
}

percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
}


DadoscomponenteAnexo2 = componenteAnexo2.listaQuadroCompletoRelatorio(exercicio:exercicio, consolidado:consolidado, listaEntidade:listaEntidade, emissao:emissao, periodo:periodo, assinatura:assinatura, mostraLog:mostraLog);

percorrer(DadoscomponenteAnexo2){ DadoscomponenteAnexo2 ->

  numeroFuncao = DadoscomponenteAnexo2.numeroFuncao;
  descricaoFuncao = DadoscomponenteAnexo2.descricaoFuncao;
  numeroSubfuncao = DadoscomponenteAnexo2.numeroSubfuncao;
  descricaoSubFuncao = DadoscomponenteAnexo2.descricaoSubFuncao;
  descricaoSubFuncaoAux = DadoscomponenteAnexo2.descricaoSubFuncaoAux;
  totalPrevisto = DadoscomponenteAnexo2.totalPrevisto;
  totalAtualizacao = DadoscomponenteAnexo2.totalAtualizacao;
  totalEmpenhadoNoPeriodo = DadoscomponenteAnexo2.totalEmpenhadoNoPeriodo;
  totalEmpenhadoAtePeriodo = DadoscomponenteAnexo2.totalEmpenhadoAtePeriodo;
  totalLiquidadoNoPeriodo = DadoscomponenteAnexo2.totalLiquidadoNoPeriodo;
  totalLiquidadoAtePeriodo = DadoscomponenteAnexo2.totalLiquidadoAtePeriodo;
  totalEmpenho = DadoscomponenteAnexo2.totalEmpenho;
  totalLiquidado = DadoscomponenteAnexo2.totalLiquidado;
  percentualEmpenhado = DadoscomponenteAnexo2.percentualEmpenhado;
  percentualLiquidado = DadoscomponenteAnexo2.percentualLiquidado;
  ehIntra = DadoscomponenteAnexo2.ehIntra;  

  fonte.inserirLinha([
    numeroFuncao: numeroFuncao,
    numeroFuncaoInt: Integer.valueOf(numeroFuncao),
    descricaoFuncao: descricaoFuncao,
    numeroSubfuncao: numeroSubfuncao,
    descricaoSubFuncao: descricaoSubFuncao,
    descricaoSubFuncaoAux: descricaoSubFuncaoAux,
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
    listaAssinaturas: listaAssinaturas,
    dataAtual: dataAtual
  ]);

}

retornar fonte;
/**
* @cleber.santos
* @Em 10/04/2019
* Script principal, que ficará responsável por gerar os dados para interação
*/

// importando componentes
auxiliares = importar "betha.contabil.sl.auxiliares" 
log = importar "betha.contabil.sl.logs"
controlaDados = importar "betha.contabil.sl.enviodados"
controlePortal = importar "betha.contabil.sl.controleportal"

/*
TODO: Temos que voltar aqui para ver o agumento que o Dirlei desejaria colocar, o argumento todas as entidades exceto XXX 
*/
// ARGUMENTOS PARA EXECUÇÃO DO SCRIPT
habilitaLog = true // contante para habilitar o log em todas as execuções dos scripts
log.cabecalho(); // imprindo o cabeçalho dos logs
exercicio = parametros.exercicio.valor; // TODO : ter esse valor fixo para que tenhamos um componente para cada exercicio, ou vamos deixar o argumento flexivel ? o que pode causa problemas..
envio = parametros.tipo_envio.selecionado.valor;

def exercicioDefault = parametros?.exercicioDefault?.valor?:2024;
if(exercicio != exercicioDefault){
  suspender("\n[ERRO] - Este script possui regras de negócio para referentes ao \nexercício $exercicioDefault,porém o parâmetro exercício está sendo informado $exercicio.\nAjuste o parâmetro para execução da integração!")
}

if(Variavel.BTH_CONTABIL_CHAVE == null){
  suspender("\n[ERRO] - A variável de ambiente não está configurada para essa entidade. Entre em contato com seu Canal de Atendimento.")
}

// validando o token
entidadeToken = String.valueOf(contextoExecucao.idEntidade);
log.detalhe([conteudo : "Entidade vinculada ao token : ".concat(entidadeToken)])
poder = controlePortal.poder([entidadeToken: entidadeToken, log : habilitaLog]);
log.divisao()
//TODO: voltar aqui e colocar o parametro de exercicio
mapIndicadores = controlePortal.indicadoresPortal([exercicio : exercicio ,entidadeToken : entidadeToken ,log : habilitaLog]); //carrega os indicadores com os seus respectivos id's

//TODO: nesses parametros gerais vamos precisar da lista de entidades para depois começar a enviar cargas mais flexiveis 
param  = [
  token : Variavel.BTH_CONTABIL_CHAVE,
  indicadores : mapIndicadores,
  usuarioLogado : usuario.id,
  exercicio  : exercicio,
  poder : poder,
  consolidado : "N",
  entidades : auxiliares.entidades([poder : poder, log : habilitaLog, envio : envio]),
  url : "https://portaldogestor.betha.cloud/service-layer-portal-gestor/api",
  entidadeToken : entidadeToken,
  log : habilitaLog,
  tokenContabil : Variavel.BTH_CONTABIL_CHAVE, // esse token será responsavel por criar os dados na fonte CSV 
  //tokenContabil : "Bearer <REDIGIDO>", // TODO : Retirar o token fixo e substituir pelo token da entidade.. esse token é para testes em produção caso necessário.
  periodo : ( exercicio < Datas.ano(Datas.hoje()) ? 12 : Datas.mes(Datas.hoje()) ),
  envio : envio
  //dias : dias // TODO : implementar a regra de dias, isso quando tivermos o argumento
]

// chamada dos componente que alimentarão os dados referentes aos indicadores do portal do gestor. 
componente = importar "betha.contabil.pg.educacao.periodo_2024"; 
componente.indicadorEducacaoPeriodo(param);
//componente = importar "betha.contabil.pg.educacao.ponteiro_2024"; //Removido pela melhoria CON-98339, fui incluido no componente acima
//componente.indicadorEducacaoPonteiro(param);
componente = importar "betha.contabil.pg.saude.periodo_2024";
componente.indicadorSaudePeriodo(param);
//componente = importar "betha.contabil.pg.saude.ponteiro_2024"; //Removido pela melhoria CON-98339, fui incluido no componente acima
//componente.indicadorSaudePonteiro(param);
componente = importar "betha.contabil.pg.receita.realizada.acumulada";
componente.indicadorReceitaRealizadaAcumulada(param);
componente = importar "betha.contabil.pg.powernumber.orcamento";
componente.powerNumberContabilOrcamento(param);
componente = importar "betha.contabil.pg.despesa.realizada.acumulada";
componente.indicadorDespesaRealizadaAcumulada(param);
componente = importar "betha.contabil.pg.situacaodespesa.orcamento";
componente.indicadorSituacaoDespesaOrcamento(param);
componente = importar "betha.contabil.pg.situacao.receita";
componente.indicadorSituacaoReceita(param);
componente = importar "betha.contabil.pg.outros.realizada.periodo";
componente.outrosRealizadoPeriodo(param);
componente = importar "betha.contabil.pg.iptu.realizada.periodo";
componente.iptuRealizadoPeriodo(param);
componente = importar "betha.contabil.pg.iss.realizada.periodo";
componente.issRealizadoPeriodo(param);
componente = importar "betha.contabil.pg.alvara.realizada.periodo";
componente.alvaraRealizadoPeriodo(param);
componente = importar "betha.contabil.pg.iptu.realizado";
componente.iptuRealizado(param);
componente = importar "betha.contabil.pg.iss.realizado";
componente.issRealizado(param);
componente = importar "betha.contabil.pg.alvara.realizado";
componente.alvaraRealizado(param);
componente = importar "betha.contabil.pg.outros.realizado";
componente.outrosRealizado(param);
componente = importar "betha.contabil.pg.despesa.livreVinculada";
componente.indicadorDespesaLivreVinculada(param);
componente = importar "betha.contabil.pg.gastos.prev.realiz.mensal_2024";
componente.indicadorGastosPrevistoRealizadoMensal(param);
componente = importar "betha.contabil.pg.gastos.prev.realiz.lrf_2024";
componente.indicadorGastosPrevistoRealizadoLRF(param);
componente = importar "betha.contabil.pg.situacao.financeira";
componente.indicadorSituacaoFinanceira(param);


//Componentes que possuem manutenção/melhorias destinados a central de extensões
tentar{
  componente = importar "betha.contabil.pg.receitas.sinteticas"; 
  componente.indicadorReceitasSinteticas(param);
}tratar{
  imprimir "[ERRO] - betha.contabil.pg.receitas.sinteticas";
}
tentar{
  componente = importar "betha.contabil.pg.receitas"; 
  componente.indicadorReceitas(param);
}tratar{
  imprimir "[ERRO] - betha.contabil.pg.receitas";
}
tentar{
  componente = importar "betha.contabil.pg.total.bloqueios"; 
  componente.indicadorTotalBloqueioDotacao(param);
}tratar{
  imprimir "[ERRO] - betha.contabil.pg.total.bloqueios";
}
tentar{
  componente = importar "betha.contabil.pg.maiores.dotacoes.bloqueios"; 
  componente.indicadorMaioresDotacoesBloqueios(param);
}tratar{
  imprimir "[ERRO] - betha.contabil.pg.maiores.dotacoes.bloqueios";
}
tentar{
  componente = importar "betha.contabil.pg.menores.dotacoes.bloqueios"; 
  componente.indicadorMenoresDotacoesBloqueios(param);
}tratar{
  imprimir "[ERRO] - betha.contabil.pg.menores.dotacoes.bloqueios";
}
/**
 * @cleber.santos
 * @Em 10/04/2019
 * Script principal, que ficará responsável por gerar os dados para interação
*/

suspender("\n[ERRO] - Este script possui regras de negócio do exercício 2019, cadastre um agendamento com o script do Portal do Gestor para o exercício correto.")

// importando componentes
auxiliares = importar "betha.contabil.sl.auxiliares" 
log = importar "betha.contabil.sl.logs"
controlaDados = importar "betha.contabil.sl.enviodados"
controlePortal = importar "betha.contabil.sl.controleportal"
educacaoPeriodo = importar "betha.contabil.pg.educacao.periodo_2023"
educacaoPonteiro = importar "betha.contabil.pg.educacao.ponteiro_2023"
saudePeriodo = importar "betha.contabil.pg.saude.periodo_2023"
saudePonteiro = importar "betha.contabil.pg.saude.ponteiro_2023"
receitaRealizadaAcumulada = importar "betha.contabil.pg.receita.realizada.acumulada";
powerNumber = importar "betha.contabil.pg.powernumber.orcamento";
despesaRealizadaAcumulada = importar "betha.contabil.pg.despesa.realizada.acumulada";
situacaoDespesa = importar "betha.contabil.pg.situacaoDespesa.orcamento";
situacaoReceita = importar "betha.contabil.pg.situacao.receita"
arrecadacaoOutrosPeriodo = importar "betha.contabil.pg.outros.realizada.periodo"
arrecadacaoIptuPeriodo = importar "betha.contabil.pg.iptu.realizada.periodo"
arrecadacaoIssPeriodo = importar "betha.contabil.pg.iss.realizada.periodo"
arrecadacaoAlvaraPeriodo = importar "betha.contabil.pg.alvara.realizada.periodo"
arrecadacaoIptu = importar "betha.contabil.pg.iptu.realizado"
arrecadacaoIss = importar "betha.contabil.pg.iss.realizado"
arrecadacaoAlvara = importar "betha.contabil.pg.alvara.realizado"
arrecadacaoOutros = importar "betha.contabil.pg.outros.realizado" 
despesaLivreVinculada = importar "betha.contabil.pg.despesa.livreVinculada";
gastosPrevistoRealizadoMensal = importar "betha.contabil.pg.gastos.prev.realiz.mensal_2023"
gastosPrevistoRealizadoLRF = importar "betha.contabil.pg.gastos.prev.realiz.lrf_2023"
situacaoFinanceira = importar "betha.contabil.pg.situacao.financeira"

/*
TODO: Temos que voltar aqui para ver o agumento que o Dirlei desejaria colocar, o argumento todas as entidades exceto XXX 
*/
// ARGUMENTOS PARA EXECUÇÃO DO SCRIPT
habilitaLog = true // contante para habilitar o log em todas as execuções dos scripts
log.cabecalho(); // imprindo o cabeçalho dos logs
exercicio = parametros.exercicio.valor; // TODO : ter esse valor fixo para que tenhamos um componente para cada exercicio, ou vamos deixar o argumento flexivel ? o que pode causa problemas..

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
	consolidado : "S",
	entidades : auxiliares.entidades([poder : "", log : habilitaLog]),
	url : "https://portaldogestor.betha.cloud/service-layer-portal-gestor/api",
	entidadeToken : entidadeToken,
	log : habilitaLog,
    tokenContabil : Variavel.BTH_CONTABIL_CHAVE, // esse token será responsavel por criar os dados na fonte CSV 
	//tokenContabil : "Bearer <REDIGIDO>", // TODO : Retirar o token fixo e substituir pelo token da entidade.. esse token é para testes em produção caso necessário.
	periodo : ( exercicio < Datas.ano(Datas.hoje()) ? 12 : Datas.mes(Datas.hoje()) ),
	//dias : dias // TODO : implementar a regra de dias, isso quando tivermos o argumento
]

// chamada dos componente que alimentarão os dados referentes aos indicadores do portal do gestor. 

educacaoPeriodo.indicadorEducacaoPeriodo(param);
educacaoPonteiro.indicadorEducacaoPonteiro(param);
saudePeriodo.indicadorSaudePeriodo(param);
saudePonteiro.indicadorSaudePonteiro(param);
receitaRealizadaAcumulada.indicadorReceitaRealizadaAcumulada(param);
powerNumber.powerNumberContabilOrcamento(param);
despesaRealizadaAcumulada.indicadorDespesaRealizadaAcumulada(param);
situacaoDespesa.indicadorSituacaoDespesaOrcamento(param);
situacaoReceita.indicadorSituacaoReceita(param);
arrecadacaoOutrosPeriodo.outrosRealizadoPeriodo(param)
arrecadacaoIptuPeriodo.iptuRealizadoPeriodo(param)
arrecadacaoIssPeriodo.issRealizadoPeriodo(param)
arrecadacaoAlvaraPeriodo.alvaraRealizadoPeriodo(param)
arrecadacaoIptu.iptuRealizado(param);
arrecadacaoIss.issRealizado(param);
arrecadacaoAlvara.alvaraRealizado(param);
arrecadacaoOutros.outrosRealizado(param);
despesaLivreVinculada.indicadorDespesaLivreVinculada(param);
gastosPrevistoRealizadoMensal.indicadorGastosPrevistoRealizadoMensal(param);
gastosPrevistoRealizadoLRF.indicadorGastosPrevistoRealizadoLRF(param);
situacaoFinanceira.indicadorSituacaoFinanceira(param);

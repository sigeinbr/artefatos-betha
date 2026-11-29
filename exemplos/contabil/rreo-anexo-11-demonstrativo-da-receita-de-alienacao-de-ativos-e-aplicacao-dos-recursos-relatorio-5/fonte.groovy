componenteAnexo11 = importar "componente_rreo_anexo11_2024";
utilitarios = importar "utilitarios_contabil_cloud";

camposDinamicos = [
    totalReceitasAlienacaAtivosAtualiza: Esquema.numero,
    receitasAlienacaBensMoveisAtualizada: Esquema.numero,
    receitasAlienacaBensIMoveisAtualizada: Esquema.numero,
    receitasAlienacaBensIntangiveisAtualizada: Esquema.numero,
    receitasRendimentosAplicFinanAtualizada: Esquema.numero,
    totalReceitasAlienacaAtivosRealizada: Esquema.numero,
    receitasAlienacaBensMoveisRealizada: Esquema.numero,
    receitasAlienacaBensIMoveisRealizada: Esquema.numero,
    receitasAlienacaBensIntangiveisRealizada: Esquema.numero,
    receitasRendimentosAplicFinanRealizada: Esquema.numero,  
    saldoTotalReceitasAlienacaAtivos: Esquema.numero, 
    saldoTotalreceitasAlienacaBensMoveis: Esquema.numero, 
    saldoTotareceitasAlienacaBensIMoveis: Esquema.numero, 
    saldoTotareceitasRendimentosAplicFinan: Esquema.numero,
    saldoTotareceitasAlienacaBensIntangiveis: Esquema.numero,
    totalAplicaRecAlienacAtivosAtualizada: Esquema.numero,
    totalDespesasCapitalAtualizada: Esquema.numero,
    despesasInvestimentosAtualizada: Esquema.numero,
    despesasInversoesFinancAtualizada: Esquema.numero,
    desespesasAmortizacaoDividaAtualizada: Esquema.numero,
    totalDespesasCorrentesRegimePreviAtualizada: Esquema.numero,
    despesasRegimeProprioServidoresAtualizada: Esquema.numero,
    totalAplicaRecAlienacAtivosEmpenhada: Esquema.numero,
    totalDespesasCapitalEmpenhada: Esquema.numero,
    despesasInvestimentosEmpenhada: Esquema.numero,
    despesasInversoesFinancEmpenhada: Esquema.numero,
    desespesasAmortizacaoDividaEmpenhada: Esquema.numero,
    totalDespesasCorrentesRegimePreviEmpenhada: Esquema.numero,
    despesasRegimeProprioServidoresEmpenhada: Esquema.numero,
    totalAplicaRecAlienacAtivosLiquidada: Esquema.numero,
    totalDespesasCapitalLiquidada: Esquema.numero,
    despesasInvestimentosLiquidada: Esquema.numero,
    despesasInversoesFinancLiquidada: Esquema.numero,
    desespesasAmortizacaoDividaLiquidada: Esquema.numero,
    totalDespesasCorrentesRegimePreviLiquidada: Esquema.numero,
    despesasRegimeProprioServidoresLiquidada: Esquema.numero,
    totalAplicaRecAlienacAtivosPagas: Esquema.numero,
    totalDespesasCapitalPagas: Esquema.numero,
    despesasInvestimentosPagas: Esquema.numero,
    despesasInversoesFinancPagas: Esquema.numero,
    desespesasAmortizacaoDividaPagas: Esquema.numero,
    totalDespesasCorrentesRegimePreviPagas: Esquema.numero,
    despesasRegimeProprioServidoresPagas: Esquema.numero,
    totalAplicaRecAlienacAtivosInscRestos: Esquema.numero,
    totalDespesasCapitalInscRestos: Esquema.numero,
    despesasInvestimentosInscRestos: Esquema.numero,
    despesasInversoesFinancInscRestos: Esquema.numero,
    desespesasAmortizacaoDividaInscRestos: Esquema.numero,
    totalDespesasCorrentesRegimePreviInscRestos: Esquema.numero,
    despesasRegimeProprioServidoresInscRestos: Esquema.numero,
    totalAplicaRecAlienacAtivosPagRestos: Esquema.numero,
    totalDespesasCapitalPagRestos: Esquema.numero,
    despesasInvestimentosPagRestos: Esquema.numero,
    despesasInversoesFinancPagRestos: Esquema.numero,
    desespesasAmortizacaoDividaPagRestos: Esquema.numero,
    totalDespesasCorrentesRegimePreviPagRestos: Esquema.numero,
    despesasRegimeProprioServidoresPagRestos: Esquema.numero,
    saldoFinanceiroAplicarValorManual: Esquema.numero,
    saldoFinanceiroAplicarExercicio: Esquema.numero,
    saldoFinanceiroAplicarSaldoAtual: Esquema.numero,     
    valorRCLManual: Esquema.numero,
    saldoTotalAplicaRecAlienacAtivos: Esquema.numero, 
    saldoTotaldespesasCapital: Esquema.numero, 
    saldoTotaldespesasInvestimentos: Esquema.numero,
    saldoTotaldespesasInversoesFinanc: Esquema.numero, 
    saldoTotaldesespesasAmortizacaoDivida: Esquema.numero, 
    saldoTotalDespesasCorrentesRegimePrevi: Esquema.numero, 
    saldoTotalDespesasRegimeProprioServidores: Esquema.numero,
    exercicioAnt: Esquema.caracter,
    uf: Esquema.caracter,
    listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                       cpf: Esquema.caracter,
                                       funcao: Esquema.caracter,
                                       complemento: Esquema.caracter ])

];

fonte = Dados.dinamico.v2.novo(camposDinamicos); 

consolidado = parametros.consolidado?.selecionado?.valor;
auxConsolidado = consolidado;
entidades = parametros.entidade?.valor?:nulo;
exercicio = parametros.exercicio.valor;
exercicioAnt = (exercicio - 1);
codigoAssinatura = parametros.assinatura?.valor?:nulo;
valorRCLManual = parametros.valorRCLManual.valor;
tipoPeriodo = parametros.tipoPeriodo.selecionado?.valor?:nulo;
periodo = parametros.periodo?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

mostraLog = false;

fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "";

if(consolidado == "N" && entidades != nulo){
  criterioEntidades = "id in ($entidades)"
}else{
  criterioEntidades = "id > 0 ";  
}

listaEntidade = [];
listaAssinaturas = [];

percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
}

entidade = "";
entidade = listaEntidade;
entidade = Caracteres.esquerda(""+entidade,500)
entidade = Caracteres.substituir(entidade,"]", "");
entidade = Caracteres.substituir(entidade,"[", "");

/*ASSINATURAS*/
if(codigoAssinatura != nulo){
  codigoAssinatura = codigoAssinatura;
}else{
  codigoAssinatura = "0";
}

listaEntidade = [];
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                      						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	

dadosAnexo11 = componenteAnexo11.dadosAnexo11(exercicio: exercicio, 
                                              consolidado: consolidado, 
                                              entidade: entidade, 
                                              tipoPeriodo: tipoPeriodo, 
                                              periodo: periodo, 
                                              valorRCLManual: valorRCLManual, 
                                              codigoAssinatura: codigoAssinatura,
                                              mostraLog: mostraLog);

percorrer(dadosAnexo11){ dadosAnexo11 ->

    descricao_tipo_periodo = dadosAnexo11.descricao_tipo_periodo;
    totalReceitasAlienacaAtivosAtualiza = dadosAnexo11.totalReceitasAlienacaAtivosAtualiza;
    receitasAlienacaBensMoveisAtualizada = dadosAnexo11.receitasAlienacaBensMoveisAtualizada;
    receitasAlienacaBensIMoveisAtualizada = dadosAnexo11.receitasAlienacaBensIMoveisAtualizada;
    receitasAlienacaBensIntangiveisAtualizada = dadosAnexo11.receitasAlienacaBensIntangiveisAtualizada;
    receitasRendimentosAplicFinanAtualizada = dadosAnexo11.receitasRendimentosAplicFinanAtualizada;
    totalReceitasAlienacaAtivosRealizada = dadosAnexo11.totalReceitasAlienacaAtivosRealizada;
    receitasAlienacaBensMoveisRealizada = dadosAnexo11.receitasAlienacaBensMoveisRealizada;
    receitasAlienacaBensIMoveisRealizada = dadosAnexo11.receitasAlienacaBensIMoveisRealizada;
    receitasAlienacaBensIntangiveisRealizada = dadosAnexo11.receitasAlienacaBensIntangiveisRealizada;
    receitasRendimentosAplicFinanRealizada = dadosAnexo11.receitasRendimentosAplicFinanRealizada;
    saldoTotalReceitasAlienacaAtivos = dadosAnexo11.saldoTotalReceitasAlienacaAtivos; 
    saldoTotalreceitasAlienacaBensMoveis = dadosAnexo11.saldoTotalreceitasAlienacaBensMoveis; 
    saldoTotareceitasAlienacaBensIMoveis = dadosAnexo11.saldoTotareceitasAlienacaBensIMoveis; 
    saldoTotareceitasRendimentosAplicFinan = dadosAnexo11.saldoTotareceitasRendimentosAplicFinan; 
    saldoTotareceitasAlienacaBensIntangiveis = dadosAnexo11.saldoTotareceitasAlienacaBensIntangiveis;
    totalAplicaRecAlienacAtivosAtualizada = dadosAnexo11.totalAplicaRecAlienacAtivosAtualizada;
    totalDespesasCapitalAtualizada = dadosAnexo11.totalDespesasCapitalAtualizada;
    despesasInvestimentosAtualizada = dadosAnexo11.despesasInvestimentosAtualizada;
    despesasInversoesFinancAtualizada = dadosAnexo11.despesasInversoesFinancAtualizada;
    desespesasAmortizacaoDividaAtualizada = dadosAnexo11.desespesasAmortizacaoDividaAtualizada;
    totalDespesasCorrentesRegimePreviAtualizada = dadosAnexo11.totalDespesasCorrentesRegimePreviAtualizada;
    despesasRegimeProprioServidoresAtualizada = dadosAnexo11.despesasRegimeProprioServidoresAtualizada;
    totalAplicaRecAlienacAtivosEmpenhada = dadosAnexo11.totalAplicaRecAlienacAtivosEmpenhada;
    totalDespesasCapitalEmpenhada = dadosAnexo11.totalDespesasCapitalEmpenhada;
    despesasInvestimentosEmpenhada = dadosAnexo11.despesasInvestimentosEmpenhada;
    despesasInversoesFinancEmpenhada = dadosAnexo11.despesasInversoesFinancEmpenhada;
    desespesasAmortizacaoDividaEmpenhada = dadosAnexo11.desespesasAmortizacaoDividaEmpenhada;
    totalDespesasCorrentesRegimePreviEmpenhada = dadosAnexo11.totalDespesasCorrentesRegimePreviEmpenhada;
    despesasRegimeProprioServidoresEmpenhada = dadosAnexo11.despesasRegimeProprioServidoresEmpenhada;
    totalAplicaRecAlienacAtivosLiquidada = dadosAnexo11.totalAplicaRecAlienacAtivosLiquidada;
    totalDespesasCapitalLiquidada = dadosAnexo11.totalDespesasCapitalLiquidada;
    despesasInvestimentosLiquidada = dadosAnexo11.despesasInvestimentosLiquidada;
    despesasInversoesFinancLiquidada = dadosAnexo11.despesasInversoesFinancLiquidada;
    desespesasAmortizacaoDividaLiquidada = dadosAnexo11.desespesasAmortizacaoDividaLiquidada;
    totalDespesasCorrentesRegimePreviLiquidada = dadosAnexo11.totalDespesasCorrentesRegimePreviLiquidada;
    despesasRegimeProprioServidoresLiquidada = dadosAnexo11.despesasRegimeProprioServidoresLiquidada;
    totalAplicaRecAlienacAtivosPagas = dadosAnexo11.totalAplicaRecAlienacAtivosPagas;
    totalDespesasCapitalPagas = dadosAnexo11.totalDespesasCapitalPagas;
    despesasInvestimentosPagas = dadosAnexo11.despesasInvestimentosPagas;
    despesasInversoesFinancPagas = dadosAnexo11.despesasInversoesFinancPagas;
    desespesasAmortizacaoDividaPagas = dadosAnexo11.desespesasAmortizacaoDividaPagas;
    totalDespesasCorrentesRegimePreviPagas = dadosAnexo11.totalDespesasCorrentesRegimePreviPagas;
    despesasRegimeProprioServidoresPagas = dadosAnexo11.despesasRegimeProprioServidoresPagas;
    totalAplicaRecAlienacAtivosInscRestos = dadosAnexo11.totalAplicaRecAlienacAtivosInscRestos;
    totalDespesasCapitalInscRestos = dadosAnexo11.totalDespesasCapitalInscRestos;
    despesasInvestimentosInscRestos = dadosAnexo11.despesasInvestimentosInscRestos;
    despesasInversoesFinancInscRestos = dadosAnexo11.despesasInversoesFinancInscRestos;
    desespesasAmortizacaoDividaInscRestos = dadosAnexo11.desespesasAmortizacaoDividaInscRestos;
    totalDespesasCorrentesRegimePreviInscRestos = dadosAnexo11.	totalDespesasCorrentesRegimePreviInscRestos;
    despesasRegimeProprioServidoresInscRestos = dadosAnexo11.despesasRegimeProprioServidoresInscRestos;
    totalAplicaRecAlienacAtivosPagRestos = dadosAnexo11.totalAplicaRecAlienacAtivosPagRestos;
    totalDespesasCapitalPagRestos = dadosAnexo11.totalDespesasCapitalPagRestos;
    despesasInvestimentosPagRestos = dadosAnexo11.despesasInvestimentosPagRestos;
    despesasInversoesFinancPagRestos = dadosAnexo11.despesasInversoesFinancPagRestos;
    desespesasAmortizacaoDividaPagRestos = dadosAnexo11.desespesasAmortizacaoDividaPagRestos;
    totalDespesasCorrentesRegimePreviPagRestos = dadosAnexo11.totalDespesasCorrentesRegimePreviPagRestos;
    despesasRegimeProprioServidoresPagRestos = dadosAnexo11.despesasRegimeProprioServidoresPagRestos;
    saldoFinanceiroAplicarValorManual = dadosAnexo11.saldoFinanceiroAplicarValorManual;
    saldoFinanceiroAplicarExercicio= dadosAnexo11.saldoFinanceiroAplicarExercicio;
    saldoFinanceiroAplicarSaldoAtual = dadosAnexo11.saldoFinanceiroAplicarSaldoAtual;        
    valorRCLManual = dadosAnexo11.alorRCLManual;
    saldoTotalAplicaRecAlienacAtivos = dadosAnexo11.saldoTotalAplicaRecAlienacAtivos; 
    saldoTotaldespesasCapital = dadosAnexo11.saldoTotaldespesasCapital; 
    saldoTotaldespesasInvestimentos = dadosAnexo11.saldoTotaldespesasInvestimentos;
    saldoTotaldespesasInversoesFinanc = dadosAnexo11.saldoTotaldespesasInversoesFinanc; 
    saldoTotaldesespesasAmortizacaoDivida = dadosAnexo11.saldoTotaldesespesasAmortizacaoDivida; 
    saldoTotalDespesasCorrentesRegimePrevi = dadosAnexo11.saldoTotalDespesasCorrentesRegimePrevi; 
    saldoTotalDespesasRegimeProprioServidores = dadosAnexo11.saldoTotalDespesasRegimeProprioServidores; 
    uf = dadosAnexo11.uf;
    listaAssinaturas = listaAssinaturas;
}

fonte.inserirLinha([
    descricao_tipo_periodo: descricao_tipo_periodo,
    totalReceitasAlienacaAtivosAtualiza: totalReceitasAlienacaAtivosAtualiza,
    receitasAlienacaBensMoveisAtualizada: receitasAlienacaBensMoveisAtualizada,
    receitasAlienacaBensIMoveisAtualizada: receitasAlienacaBensIMoveisAtualizada,
    receitasAlienacaBensIntangiveisAtualizada: receitasAlienacaBensIntangiveisAtualizada,
    receitasRendimentosAplicFinanAtualizada: receitasRendimentosAplicFinanAtualizada,
    totalReceitasAlienacaAtivosRealizada: totalReceitasAlienacaAtivosRealizada,
    receitasAlienacaBensMoveisRealizada: receitasAlienacaBensMoveisRealizada,
    receitasAlienacaBensIMoveisRealizada: receitasAlienacaBensIMoveisRealizada,
    receitasAlienacaBensIntangiveisRealizada: receitasAlienacaBensIntangiveisRealizada,
    receitasRendimentosAplicFinanRealizada: receitasRendimentosAplicFinanRealizada,
    saldoTotalReceitasAlienacaAtivos: saldoTotalReceitasAlienacaAtivos, 
    saldoTotalreceitasAlienacaBensMoveis: saldoTotalreceitasAlienacaBensMoveis, 
    saldoTotareceitasAlienacaBensIMoveis: saldoTotareceitasAlienacaBensIMoveis, 
    saldoTotareceitasRendimentosAplicFinan: saldoTotareceitasRendimentosAplicFinan,
    saldoTotareceitasAlienacaBensIntangiveis: saldoTotareceitasAlienacaBensIntangiveis,
    totalAplicaRecAlienacAtivosAtualizada: totalAplicaRecAlienacAtivosAtualizada,
    totalDespesasCapitalAtualizada: totalDespesasCapitalAtualizada,
    despesasInvestimentosAtualizada: despesasInvestimentosAtualizada,
    despesasInversoesFinancAtualizada: despesasInversoesFinancAtualizada,
    desespesasAmortizacaoDividaAtualizada: desespesasAmortizacaoDividaAtualizada,
    totalDespesasCorrentesRegimePreviAtualizada: totalDespesasCorrentesRegimePreviAtualizada,
    despesasRegimeProprioServidoresAtualizada: despesasRegimeProprioServidoresAtualizada,
    totalAplicaRecAlienacAtivosEmpenhada: totalAplicaRecAlienacAtivosEmpenhada,
    totalDespesasCapitalEmpenhada: totalDespesasCapitalEmpenhada,
    despesasInvestimentosEmpenhada: despesasInvestimentosEmpenhada,
    despesasInversoesFinancEmpenhada: despesasInversoesFinancEmpenhada,
    desespesasAmortizacaoDividaEmpenhada: desespesasAmortizacaoDividaEmpenhada,
    totalDespesasCorrentesRegimePreviEmpenhada: totalDespesasCorrentesRegimePreviEmpenhada,
    despesasRegimeProprioServidoresEmpenhada: despesasRegimeProprioServidoresEmpenhada,
    totalAplicaRecAlienacAtivosLiquidada: totalAplicaRecAlienacAtivosLiquidada,
    totalDespesasCapitalLiquidada: totalDespesasCapitalLiquidada,
    despesasInvestimentosLiquidada: despesasInvestimentosLiquidada,
    despesasInversoesFinancLiquidada: despesasInversoesFinancLiquidada,
    desespesasAmortizacaoDividaLiquidada: desespesasAmortizacaoDividaLiquidada,
    totalDespesasCorrentesRegimePreviLiquidada: totalDespesasCorrentesRegimePreviLiquidada,
    despesasRegimeProprioServidoresLiquidada: despesasRegimeProprioServidoresLiquidada,
    totalAplicaRecAlienacAtivosPagas: totalAplicaRecAlienacAtivosPagas,
    totalDespesasCapitalPagas: totalDespesasCapitalPagas,
    despesasInvestimentosPagas: despesasInvestimentosPagas,
    despesasInversoesFinancPagas: despesasInversoesFinancPagas,
    desespesasAmortizacaoDividaPagas: desespesasAmortizacaoDividaPagas,
    totalDespesasCorrentesRegimePreviPagas: totalDespesasCorrentesRegimePreviPagas,
    despesasRegimeProprioServidoresPagas: despesasRegimeProprioServidoresPagas,
    totalAplicaRecAlienacAtivosInscRestos: totalAplicaRecAlienacAtivosInscRestos,
    totalDespesasCapitalInscRestos: totalDespesasCapitalInscRestos,
    despesasInvestimentosInscRestos: despesasInvestimentosInscRestos,
    despesasInversoesFinancInscRestos: despesasInversoesFinancInscRestos,
    desespesasAmortizacaoDividaInscRestos: desespesasAmortizacaoDividaInscRestos,
    totalDespesasCorrentesRegimePreviInscRestos: totalDespesasCorrentesRegimePreviInscRestos,
    despesasRegimeProprioServidoresInscRestos: despesasRegimeProprioServidoresInscRestos,
    totalAplicaRecAlienacAtivosPagRestos: totalAplicaRecAlienacAtivosPagRestos,
    totalDespesasCapitalPagRestos: totalDespesasCapitalPagRestos,
    despesasInvestimentosPagRestos: despesasInvestimentosPagRestos,
    despesasInversoesFinancPagRestos: despesasInversoesFinancPagRestos,
    desespesasAmortizacaoDividaPagRestos: desespesasAmortizacaoDividaPagRestos,
    totalDespesasCorrentesRegimePreviPagRestos: totalDespesasCorrentesRegimePreviPagRestos,
    despesasRegimeProprioServidoresPagRestos: despesasRegimeProprioServidoresPagRestos,
    saldoFinanceiroAplicarValorManual: saldoFinanceiroAplicarValorManual,
    saldoFinanceiroAplicarExercicio: saldoFinanceiroAplicarExercicio,
    saldoFinanceiroAplicarSaldoAtual: saldoFinanceiroAplicarSaldoAtual,        
    valorRCLManual:valorRCLManual,
    saldoTotalAplicaRecAlienacAtivos: saldoTotalAplicaRecAlienacAtivos, 
    saldoTotaldespesasCapital: saldoTotaldespesasCapital, 
    saldoTotaldespesasInvestimentos: saldoTotaldespesasInvestimentos,
    saldoTotaldespesasInversoesFinanc: saldoTotaldespesasInversoesFinanc, 
    saldoTotaldesespesasAmortizacaoDivida: saldoTotaldesespesasAmortizacaoDivida, 
    saldoTotalDespesasCorrentesRegimePrevi: saldoTotalDespesasCorrentesRegimePrevi, 
    saldoTotalDespesasRegimeProprioServidores: saldoTotalDespesasRegimeProprioServidores, 
    listaAssinaturas: listaAssinaturas,
    uf: uf,
    exercicioAnt: exercicioAnt		
]);

retornar fonte;
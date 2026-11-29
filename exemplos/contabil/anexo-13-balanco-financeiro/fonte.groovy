def arrayDebug = []

utilitarios = importar "utilitarios_contabil_cloud";
def siaficIdentificacao = utilitarios.siaficIdentificacao();
saldosExercicioAnterior = importar "anexo13_saldos_exercicio_anterior";

esquema = [
  totalGeralReceitas: Esquema.numero,
  valorTotalOrdinaria: Esquema.numero,
  valorTotalVinculada: Esquema.numero,
  valorReceitaCorrente: Esquema.numero,
  valorTitulosReceitas: Esquema.numero,
  valorTitulosDespesas: Esquema.numero,
  mesInicio: Esquema.caracter,
  mesFim: Esquema.caracter,
  valorDespesasCorrentes: Esquema.numero,
  valorDespesasCapital: Esquema.numero,
  listaIngressosRecursosOrdinarios: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  listaIngressosRecursosVinculados: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  valorTotalDespesaOrdinaria: Esquema.numero,
  valorTotalDespesaVinculada: Esquema.numero,
  totalGeralDespesaOrcamentaria: Esquema.numero,
  listaDispendiosRecursosOrdinarios: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),
  listaDispendiosRecursosVinculados: Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),  
  listaReceitasCorrentes: Esquema.lista(Esquema.objeto([
    valorReceitaImpostosTaxasContribMelhoria: Esquema.numero,
    valorReceitaImpostosTaxasContribMelhoriaAnt: Esquema.numero,
    valorReceitaContribuicoes: Esquema.numero,
    valorReceitaContribuicoesAnt: Esquema.numero,
    valorReceitaPatrimonial: Esquema.numero,
    valorReceitaPatrimonialAnt: Esquema.numero,
    valorReceitaAgropecuaria: Esquema.numero,
    valorReceitaAgropecuariaAnt: Esquema.numero,
    valorIndustrial: Esquema.numero,
    valorIndustrialAnt: Esquema.numero,
    valorReceitaServicos: Esquema.numero,
    valorReceitaServicosAnt: Esquema.numero,
    valorReceitaTransferenciasCorrentes: Esquema.numero,
    valorReceitaTransferenciasCorrentesAnt: Esquema.numero,
    valorOutrasReceitas: Esquema.numero,
    valorOutrasReceitasAnt: Esquema.numero
  ])),  
  listaReceitasCapital: Esquema.lista(Esquema.objeto([
    valorOperacoesDeCreditos: Esquema.numero,
    valorOperacoesDeCreditosAnt: Esquema.numero,
    valorAlienacaoDeBens: Esquema.numero,
    valorAlienacaoDeBensAnt: Esquema.numero,
    valorAmortizacaoDeemprestimos: Esquema.numero,
    valorAmortizacaoDeemprestimosAnt:Esquema.numero,
    valorTransferenciasDeCapital: Esquema.numero,
    valorTransferenciasDeCapitalAnt: Esquema.numero,
    valorOutrasReceitasDeCapital: Esquema.numero,
    valorOutrasReceitasDeCapitalAnt: Esquema.numero
  ])),
  listaDespesasCorrente: Esquema.lista(Esquema.objeto([
    valorPessoalEncargos: Esquema.numero,
    valorPessoalEncargosAnt: Esquema.numero,
    valorJurosEncargos: Esquema.numero,
    valorOutrasDespesasCorrentes: Esquema.numero,
    valorInvestimentos: Esquema.numero,
    valorInversoes: Esquema.numero,
    valorAmortizacao: Esquema.numero,  
    valorPessoalEncargosAnt:Esquema.numero,
    valorJurosEncargosAnt: Esquema.numero,
    valorOutrasDespesasCorrentesAnt: Esquema.numero,
    valorInvestimentosAnt: Esquema.numero,
    valorInversoesAnt: Esquema.numero,
    valorAmortizacaoAnt: Esquema.numero
  ])),   
  listaDespesasCapital: Esquema.lista(Esquema.objeto([
    valorPessoalEncargosCapital: Esquema.numero,
    valorJurosEncargosCapital: Esquema.numero,
    valorOutrasDespesasCorrentesCapital: Esquema.numero,
    valorInvestimentosCapital: Esquema.numero,
    valorInversoesCapital: Esquema.numero,
    valorAmortizacaoCapital: Esquema.numero,  
    valorPessoalEncargosCapitalAnt: Esquema.numero,  
    valorJurosEncargosCapitalAnt: Esquema.numero,
    valorOutrasDespesasCorrentesCapitalAnt: Esquema.numero,
    valorInvestimentosCapitalAnt: Esquema.numero,
    valorInversoesCapitalAnt: Esquema.numero,
    valorAmortizacaoCapitalAnt: Esquema.numero
  ])),
  listaReceitaExtra: Esquema.lista(Esquema.objeto([
    nomeReceitaExtra: Esquema.caracter,
    valorReceitaExtra: Esquema.numero
  ])),  
  listaRetencoesReceita:  Esquema.lista(Esquema.objeto([
    nomeRetencoes: Esquema.caracter,
    valorRetencoes: Esquema.numero
  ])),  
  listaDespesaExtra: Esquema.lista(Esquema.objeto([
    nomeDespesaExtra: Esquema.caracter,
    valorDespesaExtra: Esquema.numero
  ])),    
  listaRetencoesDespesa: Esquema.lista(Esquema.objeto([
    nomeRetencoes: Esquema.caracter,
    valorRetencoes: Esquema.numero
  ])), 
  listaTransConcedida: Esquema.lista(Esquema.objeto([
    nomeTransConcedidaLista: Esquema.caracter,
    valorTransfConcedidaLista: Esquema.numero
  ])), 
  listaTransRecebida: Esquema.lista(Esquema.objeto([
    nomeTransRecebidaLista: Esquema.caracter,
    valorTransfRecebidaLista: Esquema.numero
  ])),
  restosNãoProcessados: Esquema.numero,
  restosProcessados: Esquema.numero,
  pagosNaoProcessados: Esquema.numero,
  pagosProcessados: Esquema.numero,
  valorTransfRecebida: Esquema.numero,
  valorTransfConcedida: Esquema.numero,
  valorAjustesBancariosReceita: Esquema.numero,
  valorAjustesBancariosDespesa: Esquema.numero,
  valorDepositos: Esquema.numero,
  valorDepositosDespesa: Esquema.numero,
  totalvalorDespesasOrcamentarias: Esquema.numero,
  valorTransfRecebidaAnt: Esquema.numero,
  valorTransfConcedidaAnt: Esquema.numero,
  restosNãoProcessadosAnt: Esquema.numero,
  pagosNaoProcessadosAnt: Esquema.numero,
  restosProcessadosAnt: Esquema.numero,
  pagosProcessadosAnt: Esquema.numero,
  valorDepositosIngressosAnt: Esquema.numero,
  valorDepositosDispendiosAnt: Esquema.numero,
  valorAjustesBancariosIngressosAnt: Esquema.numero,
  valorAjustesBancariosDispendiosAnt: Esquema.numero,
  saldoAnteriorCaixaAnt: Esquema.numero,
  saldoAtualCaixaAnt: Esquema.numero,
  saldoAnteriorContaCorrenteAnt: Esquema.numero,
  saldoAtualContaCorrenteAnt: Esquema.numero,
  saldoAnterioPoupancasAnt: Esquema.numero,
  saldoAtualPoupancasAnt: Esquema.numero,
  totalGeralDespesaOrcamentariaAnt: Esquema.numero,
  totalGeralReceitasAnt: Esquema.numero,
  valorTotalDespesaOrdinariaAnt: Esquema.numero,
  valorTotalDespesaVinculadaAnt: Esquema.numero,
  valorTotalOrdinariaAnt: Esquema.numero,
  valorTotalVinculadaAnt: Esquema.numero,
  valorReceitaCorrenteAnt: Esquema.numero,
  valorReceitaCapitalAnt: Esquema.numero,
  valorDespesasCorrentesAnt: Esquema.numero,
  valorDespesasCapitalAnt: Esquema.numero,
  totalvalorDespesasOrcamentariasAnt: Esquema.numero,
  totalvalorReceitasOrcamentariasAnt: Esquema.numero,
  saldoAtualContaCorrente: Esquema.numero,
  saldoAtualPoupanca: Esquema.numero,
  saldoAtualCaixa: Esquema.numero,
  totalReceitasOrcamentarias: Esquema.numero,
  totalExtraIngressos: Esquema.numero,
  totalExtraIngressosAnt: Esquema.numero,
  totalExtraDispendios: Esquema.numero,
  totalExtraDispendiosAnt: Esquema.numero,
  totalSaldosAnteriores: Esquema.numero,
  totalSaldosAnterioresAnt: Esquema.numero,
  totalSaldosAtuais: Esquema.numero,
  totalSaldosAtuaisAnt: Esquema.numero,
  totalIngressos: Esquema.numero,
  totalIngressosAnt: Esquema.numero,
  totalDispendios: Esquema.numero,
  totalDispendiosAnt: Esquema.numero,
  listaAssinaturas: Esquema.lista(Esquema.objeto([ nome: Esquema.caracter,
                                                  cpf: Esquema.caracter,
                                                  funcao: Esquema.caracter,
                                                  complemento: Esquema.caracter ])),
  valorReceitaCapital: Esquema.numero,
  saldoAnteriorCaixa: Esquema.numero,
  saldoAnteriorContaCorrente: Esquema.numero,
  saldoAnteriorPoupanca: Esquema.numero,
  saldoAnteriorDepositosRestituiveis: Esquema.numero,
  saldoAnteriorDepositosRestituiveisAnt: Esquema.numero,
  saldoAtualCaixa: Esquema.numero,
  saldoAtualContaCorrente: Esquema.numero,
  saldoAtualPoupanca: Esquema.numero,
  saldoAtualDepositosRestituiveis: Esquema.numero,
  saldoAtualDepositosRestituiveisAnt: Esquema.numero,
  siaficIdentificacao: Esquema.caracter
]  

fonte = Dados.dinamico.v2.novo(esquema);

p_exercicio = parametros.p_exercicio?.valor?:nulo;
p_periodo_inicial = parametros.p_periodo_inicial?.valor?:nulo;
p_periodo_final = parametros.p_periodo_final?.valor?:nulo;
p_liquidada = parametros.p_liquidada.selecionado.valor;
p_entidadeId = parametros.p_entidadeId?.selecionados?.valor?:nulo;
p_assinantes = parametros.p_assinantes?.selecionado?.valor?:nulo;
p_consolidado = parametros.p_consolidado?.selecionado.valor;
p_tipoPeriodo = parametros.p_tipoPeriodo?.selecionado.valor;
p_tipoModelo = parametros.p_tipoModelo?.selecionado.valor;
emitirAnoAnt = parametros.p_emitirAnoAnt?.selecionado?.valor?:nulo;
p_listaClassif = parametros.p_listaClassif?.selecionado?.valor?:nulo;

p_exercicioAnt = (p_exercicio - 1);

se(p_tipoPeriodo == "A") {
  p_periodo_inicial = 01;
  p_periodo_final = 12;
}senao {
  se(!p_periodo_inicial) {
    p_periodo_inicial = 01;
  }
  se(!p_periodo_final){
    p_periodo_final = 12; 
  }
}

if(p_periodo_inicial > 12 || p_periodo_final > 12){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' e 'Mês Fim', deve ser compreendido entre 1 e 12!")
}

if(p_periodo_inicial > p_periodo_final){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' não pode ser maior que o argumento 'Mês Fim'!")
}

listaEntidades = [];

se ((p_consolidado =='S') || ((p_consolidado =='N') && (p_entidadeId == nulo))) {
  percorrer(Dados.contabilidade.v1.entidades.busca(campos:"id")){ e->
    listaEntidades << e.id
  }
}senao{
  percorrer(Dados.contabilidade.v1.entidades.busca(campos:"id",criterio: "id in (${p_entidadeId.join(',')})")){ e->
    listaEntidades << e.id
  }
}

mapaRelacionamentoRecursos = [:]

configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}.id;

fonteRelacionamentoRecurso = Dados.contabilidade.v1.relacionamentoRecurso;
filtroRelacionamentoRecurso = "recursoDestino.configuracao.id = $idRecurso"

dadosRelacionamentoRecurso = fonteRelacionamentoRecurso.busca(criterio: filtroRelacionamentoRecurso,campos: "recursoOrigem(numero), recursoDestino(numero)")

percorrer (dadosRelacionamentoRecurso) { itemRec ->
  if(!mapaRelacionamentoRecursos[itemRec.recursoDestino.numero]){
    mapaRelacionamentoRecursos[itemRec.recursoDestino.numero] = [recursoOrigem: itemRec.recursoOrigem.numero]
  }
}


param  = [
  p_exercicio : p_exercicioAnt,  	
  p_periodo_inicial : p_periodo_inicial,
  p_periodo_final : p_periodo_final,
  p_liquidada : p_liquidada,
  p_entidadeId : p_entidadeId,    
  p_consolidado : p_consolidado,
  p_tipoPeriodo : p_tipoPeriodo,
  p_tipoModelo : p_tipoModelo,
  emitirAnoAnt : 'N',
  p_listaClassif : p_listaClassif  
]

// chamada do componente que alimentara os dados referente ao exercicio anterior. 
dadosExercAnt = saldosExercicioAnterior.exercicioAnterior(param);

/*VARIAVEIS*/
dadosCSV = false;

//Receita Corrente
valorReceitaCorrente = 0.0;
//Impostos, Taxas e Contribuições de Melhoria
valorReceitaImpostosTaxasContribMelhoria = 0.0;
//Contribuições
valorReceitaContribuicoes = 0.0;
//Receita Patrimonial
valorReceitaPatrimonial = 0.0;
//Receita Agropecuaria
valorReceitaAgropecuaria = 0.0;
//Receita Industrial
valorIndustrial = 0.0;
//Receita de Serviços
valorReceitaServicos = 0.0;
//Transferências Correntes
valorReceitaTransferenciasCorrentes = 0.0;
//Outras Receitas Correntes
valorOutrasReceitas = 0.0;
//Receita de Capital
valorReceitaCapital = 0.0;
//Operações de Crédito
valorOperacoesDeCreditos = 0.0;
//Alienação de Bens
valorAlienacaoDeBens = 0.0;
//Amortização de Empréstimos
valorAmortizacaoDeemprestimos = 0.0;
//Transferências de Capital
valorTransferenciasDeCapital = 0.0;
//Outras Receitas Correntes
valorOutrasReceitasDeCapital = 0.0;
valorDepositos = 0.0;

// SALDOS CON-30416
saldoAnteriorDepositosRestituiveis = 0.00
saldoAnteriorDepositosRestituiveisAnt = 0.00
saldoAtualDepositosRestituiveis = 0.00
saldoAtualDepositosRestituiveisAnt = 0.00

complementoAjustesFinanceiros = 0.00 //CON-45998

//VARIAVEIS
mapaRecursos = [:];
mapaRecursosDispendios = [:];
mapaDespesasOrcamentarias = [:];
mapaNaturezaDespesas = [:];
mapaTransRecebida = [:];
mapaTransConcedida = [:];
listaIngressosRecursosOrdinarios = [];
listaIngressosRecursosVinculados = [];
listaDispendiosRecursosOrdinarios = [];
listaDispendiosRecursosVinculados = [];
listaDespesasCorrente = [];
listaDespesasCapital = [];
listaReceitasCorrentes= [];
listaReceitasCapital= [];
listaTransRecebida = [];
listaTransConcedida = [];
quadroRecurso = "";
valorTotalOrdinaria= 0.0;
valorTotalVinculada= 0.0;
totalGeralReceitas= 0.0;
valorReceitaRecurso=0.0;
valorDespesasOrcamentarias=0.0;
valorTotalDespesaOrdinaria=0.0;
valorTotalDespesaVinculada=0.0;
totalGeralDespesaOrcamentaria=0.0;
wDespesas = 0.0;
valorDespesas = 0.0; 

valorTitulosReceitas = 0.0;
valorTitulosDespesas = 0.0;

valorReceitaExtra = 0.0;
valorTransfRecebidaCredito = 0.0;

valorDespesaExtra = 0.0;
valorTransfConcedidaDebito = 0.0;

valorDespesasEmpenhadas=0.0;
valorDespesasLiquidadas=0.0;
valorDespesasPagas=0.0;

pagosNaoProcessados= 0.0;
pagosProcessados= 0.0;

valorPessoalEncargos = 0.0;
valorJurosEncargos = 0.0;
valorOutrasDespesasCorrentes = 0.0;
valorInvestimentos = 0.0;
valorInversoes = 0.0;
valorAmortizacao = 0.0;
valorPessoalEncargosCapital = 0.0;
valorJurosEncargosCapital = 0.0;
valorOutrasDespesasCorrentesCapital = 0.0;
valorInvestimentosCapital = 0.0;
valorInversoesCapital = 0.0;
valorAmortizacaoCapital = 0.0;

valorAjustesBancarios = 0.0;
valorNatureza = 0.0;

valorDespesasCorrentes = 0.0;
valorDespesasCapital = 0.0;
valorDepositosDespesa = 0.0;
valorTransfRecebida = 0.0;
valorTransfConcedida = 0.0;
valorAjustesBancariosReceita = 0.0;
valorDespesasRecurso = 0.0;
valorReceitaRecursoAnt = 0.0;
valorDespesasRecursoAnt = 0.0;
valorReceitaImpostosTaxasContribMelhoriaAnt= 0.0;
valorReceitaContribuicoesAnt= 0.0;
valorReceitaAgropecuariaAnt= 0.0;
valorReceitaPatrimonialAnt= 0.0;
valorReceitaServicosAnt= 0.0;
valorIndustrialAnt= 0.0;
valorReceitaTransferenciasCorrentesAnt= 0.0;
valorOutrasReceitasAnt= 0.0;
valorOperacoesDeCreditosAnt= 0.0;
valorAlienacaoDeBensAnt= 0.0;
valorAmortizacaoDeemprestimosAnt= 0.0;
valorTransferenciasDeCapitalAnt= 0.0;
valorOutrasReceitasDeCapitalAnt= 0.0;
valorPessoalEncargosAnt= 0.0;
valorJurosEncargosAnt= 0.0;
valorOutrasDespesasCorrentesAnt= 0.0;
valorInvestimentosAnt= 0.0;
valorInversoesAnt= 0.0;
valorAmortizacaoAnt= 0.0;
valorPessoalEncargosCapitalAnt= 0.0;
valorJurosEncargosCapitalAnt= 0.0;
valorOutrasDespesasCorrentesCapitalAnt= 0.0;
valorInvestimentosCapitalAnt= 0.0;
valorInversoesCapitalAnt= 0.0;
valorAmortizacaoCapitalAnt= 0.0;
valorTransfRecebidaAnt= 0.0;
valorTransfConcedidaAnt= 0.0;
restosNãoProcessadosAnt = 0.0;
pagosNaoProcessadosAnt= 0.0;
restosProcessadosAnt= 0.0;
pagosProcessadosAnt= 0.0;
valorDepositosIngressosAnt= 0.0;
valorDepositosDispendiosAnt= 0.0;
valorAjustesBancariosIngressosAnt= 0.0;
valorAjustesBancariosDispendiosAnt= 0.0;
saldoAnteriorCaixaAnt= 0.0;
saldoAtualCaixaAnt= 0.0;
saldoAnteriorContaCorrenteAnt= 0.0;
saldoAtualContaCorrenteAnt= 0.0;
saldoAnterioPoupancasAnt= 0.0;
saldoAtualPoupancasAnt= 0.0;
totalGeralDespesaOrcamentariaAnt= 0.0;
totalGeralReceitasAnt = 0.0;
valorTotalDespesaOrdinariaAnt= 0.0;
valorTotalDespesaVinculadaAnt= 0.0;
valorTotalOrdinariaAnt= 0.0;
valorTotalVinculadaAnt= 0.0;
valorTotalOrdinariaAnt= 0.0;
valorTotalVinculadaAnt= 0.0;
valorReceitaCorrenteAnt= 0.0;
valorReceitaCapitalAnt= 0.0;
valorDespesasCorrentesAnt= 0.0;
valorDespesasCapitalAnt= 0.0;
totalvalorDespesasOrcamentariasAnt= 0.0;
totalvalorReceitasOrcamentariasAnt= 0.0;

saldoAnteriorCaixa= 0.0;
saldoAnteriorContaCorrente= 0.0;
saldoAnteriorPoupanca= 0.0;
saldoAtualCaixa= 0.0;
saldoAtualContaCorrente= 0.0;
saldoAtualPoupanca= 0.0;

saldoAtualContaCorrente = 0.0;
saldoAtualPoupanca = 0.0;

totalReceitasOrcamentarias= 0.0;
totalExtraIngressos= 0.0;
totalExtraIngressosAnt= 0.0;
totalExtraDispendios= 0.0;
totalExtraDispendiosAnt= 0.0;
totalSaldosAnteriores= 0.0;
totalSaldosAnterioresAnt= 0.0;
totalSaldosAtuais= 0.0;
totalSaldosAtuaisAnt= 0.0;
totalIngressos= 0.0;
totalIngressosAnt= 0.0;
totalDispendios= 0.0;
totalDispendiosAnt= 0.0;
valorAjustesBancariosDespesa = 0.0;
saldoAnteriorContaCorrenteMesAnterior = 0.0;
saldoAnteriorPoupancaMesAnterior = 0.0;
saldoAnteriorCorrenteExercAtual = 0.0;
saldoAtualCorrenteExercAtual = 0.0;
saldoAnteriorAplicacaoExercAtual = 0.0;
saldoAtualAplicacaoExercAtual = 0.0;

dataInicial = ("0"+String.valueOf(p_periodo_inicial)).direita(2)
dataInicial = p_exercicio +"-"+ dataInicial +"-01"
dataFinal = utilitarios.ultimoDiaMes(p_periodo_final,p_exercicio).formatar('yyyy-MM-dd')

//Saldos anteriores e atuais bancarios (Corrente e Aplicação)
fonteSaldoBancario = Dados.contabilidade.v1.saldoBancario;
filtroSaldoBancario = "entidadeId in (${listaEntidades.join(',')})";
dadosSaldoBancario = fonteSaldoBancario.busca(criterio: filtroSaldoBancario,campos: "entidade(id), saldoAnteriorCorrente, saldoAnteriorAplicacao, saldoAtualCorrente, saldoAtualAplicacao",parametros:[dataInicial:dataInicial,dataFinal:dataFinal])

percorrer (dadosSaldoBancario) { itemSaldoBancario ->
  saldoAnteriorCorrenteExercAtual += itemSaldoBancario.saldoAnteriorCorrente
  saldoAtualCorrenteExercAtual += itemSaldoBancario.saldoAtualCorrente
  saldoAnteriorAplicacaoExercAtual += itemSaldoBancario.saldoAnteriorAplicacao
  saldoAtualAplicacaoExercAtual += itemSaldoBancario.saldoAtualAplicacao
}

/****Identifica ano da implantação******/
mapImplantacao = [:]
anosImplantacao = []
fonteDados = Dados.contabilidade.v1.entidades.busca(campos : "id");
for(entidades in fonteDados) {
  fonteParametroImplantacao = Dados.tesouraria.v1.parametroImplantacaoTesouraria;
  dadosParametroImplantacao = fonteParametroImplantacao.busca(criterio: "entidade.id = $entidades.id",campos: "dataImplantacao, entidade.id", primeiro : true)
  if(dadosParametroImplantacao.isEmpty()){continue;}
  mapImplantacao[dadosParametroImplantacao.entidade.id] = [
    anoImpantacao : Integer.valueOf(dadosParametroImplantacao.dataImplantacao.format('yyyy'))
  ]
  anosImplantacao << Integer.valueOf(dadosParametroImplantacao.dataImplantacao.format('yyyy'))
  anosImplantacao = anosImplantacao.unique();
}

anosImplantacao = anosImplantacao.join(',')

/****SALDOS INICIAIS EXTRAS *********/
for(e in listaEntidades){
  
  exercicioImplantacao = mapImplantacao[e]?.anoImpantacao?:p_exercicio; // se não tiver exercicio de implantação pega o exercicio do parametro
  camposSIextra = "retencao(entidade(databaseId, id, nome, cnpj, fusoHorario, uf, descricaoNatureza, codigoNatureza), id, descricao, tipo, pagamentoAntecipado), receitaExtra(entidade(databaseId, id, nome, cnpj, fusoHorario, uf, descricaoNatureza, codigoNatureza), id, descricao, tipo), id, data, tipoClassificacao, finalidade, valor, tipoPositivoNegativo"
  filtrosSIextra = "exercicio.ano = $exercicioImplantacao  and entidade.id = $e"
  fonteSIextra = Dados.contabilidade.v1.saldosIniciaisExtras
  
  for(fonte in fonteSIextra.busca(campos : camposSIextra , criterio : filtrosSIextra)){
    
    if(fonte.tipoPositivoNegativo == "POSITIVO"){
      saldoAnteriorDepositosRestituiveis += (fonte.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO" ) ? fonte.valor : 0.00 ;
      saldoAnteriorDepositosRestituiveis += (fonte.retencao.pagamentoAntecipado == true) ? fonte.valor : 0.00 ;
      saldoAtualDepositosRestituiveis += (fonte.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO" ) ? fonte.valor : 0.00 ;
      saldoAtualDepositosRestituiveis += (fonte.retencao.pagamentoAntecipado == true) ? fonte.valor : 0.00 ;
    }else{
      saldoAnteriorDepositosRestituiveis -= (fonte.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO" ) ? fonte.valor : 0.00 ;
      saldoAnteriorDepositosRestituiveis -= (fonte.retencao.pagamentoAntecipado == true) ? fonte.valor : 0.00 ;
      saldoAtualDepositosRestituiveis -= (fonte.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO" ) ? fonte.valor : 0.00 ;
      saldoAtualDepositosRestituiveis -= (fonte.retencao.pagamentoAntecipado == true) ? fonte.valor : 0.00 ;
    }
  }
  
  // buscando os dados dos SALDOS ATUAIS - Nova Linha ( Depósitos Restituíveis e Valores Vinculados (Créditos) )
  intervalor_anos_balancete_disponibilidade = (exercicioImplantacao > p_exercicio) ? p_exercicio..p_exercicio : exercicioImplantacao..p_exercicio
  for(ano in intervalor_anos_balancete_disponibilidade){
    if(ano != p_exercicio){
      meses = 1..12
    }else{
      ini = 1 //Integer.valueOf(String.valueOf(p_periodo_inicial))
      fim = Integer.valueOf(String.valueOf(p_periodo_final))
      meses = ini..fim
    }
    for(m in meses){
      Disponibilidade = Dados.contabilidade.v1.balanceteMensalDisponibilidade;
      camposDisponibilidade = "dinheiro,tipoConta,valorArrecadacaoOrcamentaria,valorArrecadacaoExtraorcamentaria,valorDevolucaoReceita,valorDespesaExtra,";
      camposDisponibilidade += "valorRetido,valorBaixado,valorTransferenciaBancaria,valorAplicacaoBancaria,valorResgateAplicacaoBancaria,valorDepositoBancario,";
      camposDisponibilidade += "valorSaqueBancario,valorAjusteBancario,contaBancariaEntidade.conta(id,numero,digito),mes,receitaExtraExercicio.receitaExtra.tipo,";
      camposDisponibilidade += "retencaoExercicio.retencao.pagamentoAntecipado,retencaoExercicio.retencao.pagamentoAntecipado"
      // os campos abaixo são para melhor o debug
      camposDisponibilidade += ",entidade(id, nome), exercicio(ano), tipoAplicacaoExercicio(tipoAplicacao(id, descricao)), retencaoExercicio(idReceita, id, receita(numero, id, tipo), retencao(descricao, id)), receitaExtraExercicio(id, receitaExtra(tipo, descricao)), receita(id, numero), deducaoExercicio(deducaoReceita(descricao, id, tipo))"
      criterioFonteDisp = "entidade.id = $e and mes = $m and exercicio.ano = $ano"
      for(fonteDisp in Disponibilidade.busca(campos : camposDisponibilidade , criterio : criterioFonteDisp)){
        if(fonteDisp.receitaExtraExercicio.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO" || fonteDisp.retencaoExercicio.retencao.pagamentoAntecipado == true){             
          //arrayDebug.add(tipo: 'valorDespesaExtra',valor : fonteDisp.valorDespesaExtra,json_linha : JSON.escrever(fonteDisp))
          saldoAtualDepositosRestituiveis += fonteDisp.valorDespesaExtra          
        }          
        if(fonteDisp.receitaExtraExercicio.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO"){
          //arrayDebug.add(tipo: 'valorArrecadacaoExtraorcamentaria',valor : fonteDisp.valorArrecadacaoExtraorcamentaria*-1,json_linha : JSON.escrever(fonteDisp))
          saldoAtualDepositosRestituiveis -= fonteDisp.valorArrecadacaoExtraorcamentaria              
        }
        if(fonteDisp.retencaoExercicio.retencao.pagamentoAntecipado == true){         
          //arrayDebug.add(tipo: 'valorRetido',valor : fonteDisp.valorRetido*-1,json_linha : JSON.escrever(fonteDisp))
          saldoAtualDepositosRestituiveis -= fonteDisp.valorRetido            
        }
        
        if((Integer.valueOf(String.valueOf(p_exercicio)) != Integer.valueOf(String.valueOf(ano))) || 
           (Integer.valueOf(String.valueOf(p_exercicio)) == Integer.valueOf(String.valueOf(ano)) && m < p_periodo_inicial)){
          
          if(fonteDisp.receitaExtraExercicio.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO" || fonteDisp.retencaoExercicio.retencao.pagamentoAntecipado == true){  
            // arrayDebug.add(tipo: 'valorDespesaExtra',valor : fonteDisp.valorDespesaExtra,json_linha : JSON.escrever(fonteDisp))
            saldoAnteriorDepositosRestituiveis += fonteDisp.valorDespesaExtra
          }          
          if(fonteDisp.receitaExtraExercicio.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO"){
            // arrayDebug.add(tipo: 'valorArrecadacaoExtraorcamentaria',valor : fonteDisp.valorArrecadacaoExtraorcamentaria,json_linha : JSON.escrever(fonteDisp))
            saldoAnteriorDepositosRestituiveis -= fonteDisp.valorArrecadacaoExtraorcamentaria
          }
          if(fonteDisp.retencaoExercicio.retencao.pagamentoAntecipado == true){              
            // arrayDebug.add(tipo: 'valorRetido',valor : fonteDisp.valorRetido,json_linha : JSON.escrever(fonteDisp))
            saldoAnteriorDepositosRestituiveis -= fonteDisp.valorRetido
          }
        }
        if(Integer.valueOf(String.valueOf(p_exercicio)) == Integer.valueOf(String.valueOf(ano)) &&
           fonteDisp.contaBancariaEntidade.conta.id == 0 && fonteDisp.dinheiro == false){
          if(fonteDisp.valorArrecadacaoExtraorcamentaria != 0 ){
            complementoAjustesFinanceiros += fonteDisp.valorArrecadacaoExtraorcamentaria
          }
        }
      }
    }
  }
}

/***** RECURSOS *****/

/*FONTE CONFIGURACAO Recurso*/
configParametros = Dados.contabilidade.v1.parametrosOrcamentarios;
criterioParametros = "exercicio.ano = $p_exercicio";
camposParametros = "configRecurso(id,emUso)";

percorrer(configParametros.busca(criterio: criterioParametros, campos: camposParametros)){config ->
  //identifica o plano de conta de cada Entidade para inserir as contas no MAPA  
  configRecurso = config.configRecurso.id;
  
  /*FONTE CONTAS CONTABEIS / CRIA O MAPA COM TODAS OS RECURSOS*/
  camposRecursos = "id,numero,numeroFormatado, numeroFormatadoReduzido, descricao, nivel,tipo";
  criterioRecursos = "configuracao.id = $configRecurso";
  
  ordenacaoRecursos = "numero asc";
  recursos = Dados.contabilidade.v1.recursos;
  
  percorrer(recursos.busca(campos: camposRecursos, criterio: criterioRecursos, ordenacao: ordenacaoRecursos)){ recursos ->
    
    mascaraLimpa = recursos.numero.substituir(".","");
    mascaraTeste = recursos.numero;
    descricaoRecurso = recursos.descricao;
    tipoRecurso = recursos.tipo;
    
    chaveRecurso = [
      numeroRecurso: mascaraLimpa
    ];
    
    se(!mapaRecursos[chaveRecurso]){
      mapaRecursos[chaveRecurso] = [
        tipoRecurso: tipoRecurso,
        numeroRecurso : mascaraLimpa,
        descricaoRecurso : descricaoRecurso,
        valorReceitaRecurso: 0.0,
        valorReceitaRecursoAnt: 0.0,
        quadroRecurso : "I"
      ];      
    }
    
    chaveRecursoDispendios = [
      numeroRecurso: mascaraLimpa
    ];
    
    se(!mapaRecursosDispendios[chaveRecursoDispendios]){
      mapaRecursosDispendios[chaveRecursoDispendios] = [
        tipoRecurso: tipoRecurso,
        numeroRecurso : mascaraLimpa,
        descricaoRecurso : descricaoRecurso,
        valorDespesasRecurso: 0.0,
        valorDespesasRecursoAnt: 0.0,
        quadroRecurso: "D"
      ];      
    }    
  }
}

//CSV
/*ACHA UMA ENTIDADE QUE EXISTA DENTRO DO CSV PARA UTILIZAR DE PARÂMETRO PARA A FONTE DE CSV*/
entidadeConsolidado = "";
entidades = Dados.contabilidade.v1.entidades;
camposEntidade = "nome,id"
achouEntidade = "false";

percorrer(listaEntidades) { e ->
  idCorrente = e;
  se(achouEntidade=="true"){
    parar(); 
  }senao{
    fonteCSV = Dados.contabilidade.v1.fonteDadosBalancoFinanceiroAnoAnterior;
    camposFonteCSV = "entidade,exercicio,valor";
    percorrer(fonteCSV.busca(parametros: [entidadeId: idCorrente,exercicio: p_exercicioAnt],campos:camposFonteCSV)){ entidadeCSV->
      if(entidadeCSV.valor != "0.00"){
        entidadeConsolidado = idCorrente;
        achouEntidade = "true";    
        parar()
      }
    }    
  }
}

if(achouEntidade == "false") {
  percorrer(entidades.busca(campos: camposEntidade)){ entidadeFonte ->
    idCorrente = entidadeFonte.id
    se(achouEntidade=="true"){
      parar(); 
    }senao{
      fonteCSV = Dados.contabilidade.v1.fonteDadosBalancoFinanceiroAnoAnterior;
      camposFonteCSV = "entidade,exercicio,valor";
      percorrer(fonteCSV.busca(parametros: [entidadeId: idCorrente,exercicio: p_exercicioAnt],campos:camposFonteCSV)){ entidadeCSV->
        if(entidadeCSV.valor != "0.00"){
          entidadeConsolidado = idCorrente;
          achouEntidade = "true";    
          parar()
        }
      }
    }
  }
}


BFAnoAnt = Dados.contabilidade.v1.fonteDadosBalancoFinanceiroAnoAnterior;
camposBFAnoAnt = "entidade,tipoRecurso,quadro,chave,valor,linha,mes,exercicio"
p_BFAnoAnt =  [
  exercicio: p_exercicioAnt,
  entidadeId: entidadeConsolidado
];

se (emitirAnoAnt == 'S' && achouEntidade == "true"){
  BFAnoAnt = BFAnoAnt.busca(campos: camposBFAnoAnt,
                            parametros: p_BFAnoAnt);
  
  //Percorre a fonte de Anos Anteriores
  percorrer(BFAnoAnt){ anoAnt ->
    
    //Variaveis   
    dadosCSV = true;
    mesAnt = Numeros.numero(anoAnt.mes);
    mascaraAnoAnt = anoAnt.chave;
    linhaAnoAnt = anoAnt.linha;
    valorAnoAnt = Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    entidadeAnoAnt = Integer.valueOf(anoAnt.entidade);
    quadroRecurso = anoAnt.quadro;    
    
    se (anoAnt.tipoRecurso !=""){
      se (anoAnt.tipoRecurso == "O"){
        tipoRecurso = "ORDINARIO"
      }senao{
        tipoRecurso = "VINCULADO"
      }
    }
    
    se((Integer.valueOf(anoAnt.exercicio) != p_exercicioAnt)){
      continuar();       
    }
    
    se((Integer.valueOf(anoAnt.entidade) != listaEntidades.find{item -> item == Integer.valueOf(anoAnt.entidade)})){
      continuar();
    }
    
    se (mascaraAnoAnt == "REC_ORCAM_IMPOSTOS_TAXAS_CONTRIB_MELHORIA"){
      valorReceitaImpostosTaxasContribMelhoriaAnt = valorReceitaImpostosTaxasContribMelhoriaAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }    
    se (mascaraAnoAnt == "REC_ORCAM_CONTRIBUICOES"){
      valorReceitaContribuicoesAnt = valorReceitaContribuicoesAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    se (mascaraAnoAnt == "REC_ORCAM_AGROPECUARIA"){
      valorReceitaAgropecuariaAnt = valorReceitaAgropecuariaAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }    
    se (mascaraAnoAnt == "REC_ORCAM_PATRIMONIAL"){
      valorReceitaPatrimonialAnt = valorReceitaPatrimonialAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    se (mascaraAnoAnt == "REC_ORCAM_SERVICOS"){
      valorReceitaServicosAnt = valorReceitaServicosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }    
    se (mascaraAnoAnt == "REC_ORCAM_INDUSTRIAL"){
      valorIndustrialAnt = valorIndustrialAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }    
    se (mascaraAnoAnt == "REC_ORCAM_TRANSFERENCIAS_CORRENTES"){
      valorReceitaTransferenciasCorrentesAnt = valorReceitaTransferenciasCorrentesAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }    
    se (mascaraAnoAnt == "REC_ORCAM_OUTRAS_RECEITAS_CORRENTES"){
      valorOutrasReceitasAnt = valorOutrasReceitasAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }    
    se (mascaraAnoAnt == "REC_ORCAM_OPERACOES_CREDITO"){
      valorOperacoesDeCreditosAnt = valorOperacoesDeCreditosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }    
    se (mascaraAnoAnt == "REC_ORCAM_ALIENACAO_BENS"){
      valorAlienacaoDeBensAnt = valorAlienacaoDeBensAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }    
    se (mascaraAnoAnt == "REC_ORCAM_AMORTIZACAO_EMPRESTIMOS"){
      valorAmortizacaoDeemprestimosAnt = valorAmortizacaoDeemprestimosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }    
    se (mascaraAnoAnt == "REC_ORCAM_TRANSFERENCIAS_CAPITAL"){
      valorTransferenciasDeCapitalAnt = valorTransferenciasDeCapitalAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }    
    se (mascaraAnoAnt == "REC_ORCAM_OUTRAS_RECEITAS_CAPITAL"){
      valorOutrasReceitasDeCapitalAnt = valorOutrasReceitasDeCapitalAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }  
    se (mascaraAnoAnt == "DESP_ORCAM_CORRENTE_PESSOAL_ENCARGOS"){
      valorPessoalEncargosAnt = valorPessoalEncargosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }  
    se (mascaraAnoAnt == "DESP_ORCAM_CORRENTE_JUROS_ENCARGOS"){
      valorJurosEncargosAnt = valorJurosEncargosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }  
    se (mascaraAnoAnt == "DESP_ORCAM_CORRENTE_OUTRAS_DESP_CORRENTES"){
      valorOutrasDespesasCorrentesAnt = valorOutrasDespesasCorrentesAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }  
    se (mascaraAnoAnt == "DESP_ORCAM_CORRENTE_INVESTIMENTOS"){
      valorInvestimentosAnt = valorInvestimentosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }  
    se (mascaraAnoAnt == "DESP_ORCAM_CORRENTE_INVERSOES_FINANCEIRAS"){
      valorInversoesAnt = valorInversoesAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }  
    se (mascaraAnoAnt == "DESP_ORCAM_CORRENTE_AMORTIZACAO_DIVIDA"){
      valorAmortizacaoAnt = valorAmortizacaoAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }  
    se (mascaraAnoAnt == "DESP_ORCAM_CAPITAL_PESSOAL_ENCARGOS"){
      valorPessoalEncargosCapitalAnt = valorPessoalEncargosCapitalAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }  
    se (mascaraAnoAnt == "DESP_ORCAM_CAPITAL_JUROS_ENCARGOS"){
      valorJurosEncargosCapitalAnt = valorJurosEncargosCapitalAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "DESP_ORCAM_CAPITAL_OUTRAS_DESP_CAPITALS"){
      valorOutrasDespesasCorrentesCapitalAnt = valorOutrasDespesasCorrentesCapitalAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "DESP_ORCAM_CAPITAL_INVESTIMENTOS"){
      valorInvestimentosCapitalAnt = valorInvestimentosCapitalAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }  
    se (mascaraAnoAnt == "DESP_ORCAM_CAPITAL_INVERSOES_FINANCEIRAS"){
      valorInversoesCapitalAnt = valorInversoesCapitalAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "DESP_ORCAM_CAPITAL_AMORTIZACAO_DIVIDA"){
      valorAmortizacaoCapitalAnt = valorAmortizacaoCapitalAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "TRANSF_FINANC_RECEBIDAS"){
      valorTransfRecebidaAnt = valorTransfRecebidaAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }     
    se (mascaraAnoAnt == "TRANSF_FINANC_CONCEDIDAS"){
      valorTransfConcedidaAnt = valorTransfConcedidaAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }     
    se (mascaraAnoAnt == "INSCRICAO_RESTOS_PAGAR_NAO_PROCESSADOS"){
      restosNãoProcessadosAnt = restosNãoProcessadosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }     
    se (mascaraAnoAnt == "PAGAMENTO_RESTOS_PAGAR_NAO_PROCESSADOS"){
      pagosNaoProcessadosAnt = pagosNaoProcessadosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }     
    se (mascaraAnoAnt == "INSCRICAO_RESTOS_PAGAR_PROCESSADOS"){
      restosProcessadosAnt = restosProcessadosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }     
    se (mascaraAnoAnt == "PAGAMENTO_RESTOS_PAGAR_PROCESSADOS"){
      pagosProcessadosAnt = pagosProcessadosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }  
    se (mascaraAnoAnt == "INGRESSOS_DEPOSITOS_RESTITUIVEIS_VALORES_VINC"){
      valorDepositosIngressosAnt = valorDepositosIngressosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "DISPENDIOS_DEPOSITOS_RESTITUIVEIS_VALORES_VINC"){
      valorDepositosDispendiosAnt = valorDepositosDispendiosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "INGRESSOS_AJUSTES_BANCARIOS"){
      valorAjustesBancariosIngressosAnt = valorAjustesBancariosIngressosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "DISPENDIOS_AJUSTES_BANCARIOS"){
      valorAjustesBancariosDispendiosAnt = valorAjustesBancariosDispendiosAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "SALDO_ANTERIOR_CAIXA"){
      saldoAnteriorCaixaAnt = saldoAnteriorCaixaAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "SALDO_ATUAL_CAIXA"){
      saldoAtualCaixaAnt = saldoAtualCaixaAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }  
    se (mascaraAnoAnt == "SALDO_ANTERIOR_CONTAS_CORRENTES"){
      saldoAnteriorContaCorrenteAnt = saldoAnteriorContaCorrenteAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "SALDO_ATUAL_CONTAS_CORRENTES"){
      saldoAtualContaCorrenteAnt = saldoAtualContaCorrenteAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "SALDO_ANTERIOR_POUPANCAS"){
      saldoAnterioPoupancasAnt = saldoAnterioPoupancasAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "SALDO_ATUAL_POUPANCAS"){
      saldoAtualPoupancasAnt = saldoAtualPoupancasAnt + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }  
    se (mascaraAnoAnt == "INGRESSOS_DEPOSITOS_RESTITUIVEIS_VALORES_VINC_PAGTOS_ANTEC"){
      saldoAnteriorDepositosRestituiveisAnt += Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    
    // MAPA PARA OS RECURSOS
    //  @CON-53647: Identificado que não há necessidade de regra específicando recurso, pois o que é importado via CSV deve ser gerado para o relatório.
    //  se ((anoAnt.tipoRecurso != "" || mascaraAnoAnt.subTexto(0,2) in ["01","02","03","06"] || mascaraAnoAnt in ["10100","61200","31500","31600","19200","41300","42000"]) && quadroRecurso == "I"){
    se (anoAnt.tipoRecurso != "" && quadroRecurso == "I"){
      chaveRecurso = [
        numeroRecurso: mascaraAnoAnt
      ];
      
      se(mapaRecursos[chaveRecurso]){
        mapaRecursos[chaveRecurso] << [
          valorReceitaRecursoAnt: mapaRecursos[chaveRecurso].valorReceitaRecursoAnt + valorAnoAnt
        ];    
      }senao{
        mapaRecursos[chaveRecurso] = [
          tipoRecurso: tipoRecurso,
          numeroRecurso: mascaraAnoAnt,
          descricaoRecurso: linhaAnoAnt,
          valorReceitaRecurso: 0.0,
          valorReceitaRecursoAnt: valorAnoAnt,
          quadroRecurso: "I"
        ];    
      }
    }
    
    //  @CON-53647: Identificado que não há necessidade de regra específicando recurso, pois o que é importado via CSV deve ser gerado para o relatório.
    //  se ((anoAnt.tipoRecurso != "" || mascaraAnoAnt.subTexto(0,2) in ["01","02","03","06"] || mascaraAnoAnt in ["10100","61200","31500","31600","19200","41300","42000"]) && quadroRecurso  == "D"){
    se (anoAnt.tipoRecurso != "" && quadroRecurso  == "D"){
      chaveRecursoDispendios = [
        numeroRecurso: mascaraAnoAnt
      ];      
      se(mapaRecursosDispendios[chaveRecursoDispendios]){
        mapaRecursosDispendios[chaveRecursoDispendios] << [
          valorDespesasRecursoAnt: mapaRecursosDispendios[chaveRecursoDispendios].valorDespesasRecursoAnt + valorAnoAnt
        ];    
      }senao{
        mapaRecursosDispendios[chaveRecursoDispendios] = [
          tipoRecurso: tipoRecurso,
          numeroRecurso: mascaraAnoAnt,
          descricaoRecurso: linhaAnoAnt,
          valorDespesasRecurso: 0.0,
          valorDespesasRecursoAnt: valorAnoAnt,
          quadroRecurso: "D"
        ];    
      }
    }
  }
}

valorReceitaCorrenteAnt = valorReceitaImpostosTaxasContribMelhoriaAnt + 
  valorReceitaContribuicoesAnt+
  valorReceitaAgropecuariaAnt+
  valorReceitaPatrimonialAnt+
  valorReceitaServicosAnt+
  valorIndustrialAnt+
  valorReceitaTransferenciasCorrentesAnt+
  valorOutrasReceitasAnt;

valorReceitaCapitalAnt =  valorOperacoesDeCreditosAnt+
  valorAlienacaoDeBensAnt+
  valorAmortizacaoDeemprestimosAnt+
  valorTransferenciasDeCapitalAnt+
  valorOutrasReceitasDeCapitalAnt;

valorDespesasCorrentesAnt = valorPessoalEncargosAnt+
  valorJurosEncargosAnt+
  valorOutrasDespesasCorrentesAnt+
  valorInvestimentosAnt+
  valorInversoesAnt+
  valorAmortizacaoAnt;

valorDespesasCapitalAnt = valorPessoalEncargosCapitalAnt+
  valorJurosEncargosCapitalAnt+
  valorOutrasDespesasCorrentesCapitalAnt+
  valorInvestimentosCapitalAnt+
  valorInversoesCapitalAnt+
  valorAmortizacaoCapitalAnt;

totalvalorDespesasOrcamentariasAnt = valorDespesasCorrentesAnt + valorDespesasCapitalAnt;
totalvalorReceitasOrcamentariasAnt = valorReceitaCorrenteAnt + valorReceitaCapitalAnt;

/*RECEITA POR RECURSO*/

bReceitas = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita;
campoFonte = "id,exercicio.ano,mes,entidade(nome,id),valorPrevisto,valorAlteracao,valorRealizado,deducaoExercicio.deducaoReceita.tipo,";
campoFonte += "receita.id,receita.numero,receita.natureza(numero,descricao,tipo,nivel),";
campoFonte += "recurso.numero,recurso(id,descricao,tipo),deducaoExercicio.id,deducaoExercicio.deducaoReceita(id,descricao),naturezaNivel2.descricao,naturezaNivel1.descricao";
ordenacaoFonte = "receita.natureza.numero asc, recurso.numero asc";
criterioFonte = "exercicio.ano = $p_exercicio and entidade.id in (${listaEntidades.join(',')})";
ordenabReceita = "mes asc, receita.natureza.numero asc"

for(newMes in Integer.valueOf(String.valueOf((p_periodo_inicial == nulo) ? 1 : p_periodo_inicial ))..Integer.valueOf(String.valueOf(p_periodo_final))){
  newCriterio = criterioFonte.concat(" and mes = $newMes")
  percorrer(bReceitas.busca(campos:campoFonte,criterio:newCriterio,ordenacao:ordenacaoFonte)){bReceitas ->  
    //Correntes
    se(bReceitas.receita.natureza.numero.subTexto(0,1) in ["1","7"]){
      valorReceitaCorrente += Numeros.arredonda(bReceitas.valorRealizado,2);
    }        
    
    //Impostos, Taxas e Contribuições de Melhoria
    se(bReceitas.receita.natureza.numero.subTexto(0,2) in ["11","71"]){
      valorReceitaImpostosTaxasContribMelhoria += Numeros.arredonda(bReceitas.valorRealizado,2);
    }
    
    //Contribuições
    se(bReceitas.receita.natureza.numero.subTexto(0,2) in ["12","72"]){
      valorReceitaContribuicoes += Numeros.arredonda(bReceitas.valorRealizado,2);
    }      
    //Receita Patrimonial
    se(bReceitas.receita.natureza.numero.subTexto(0,2) in ["13","73"]){
      valorReceitaPatrimonial += Numeros.arredonda(bReceitas.valorRealizado,2);
    }
    
    //Receita Agropecuária
    se(bReceitas.receita.natureza.numero.subTexto(0,2) in ["14","74"]){
      valorReceitaAgropecuaria += Numeros.arredonda(bReceitas.valorRealizado,2);
    }      
    //Receita Industrial
    se(bReceitas.receita.natureza.numero.subTexto(0,2) in ["15","75"]){
      valorIndustrial += Numeros.arredonda(bReceitas.valorRealizado,2);
    }      
    
    //Receita de Serviços
    se(bReceitas.receita.natureza.numero.subTexto(0,2) in ["16","76"]){
      valorReceitaServicos += Numeros.arredonda(bReceitas.valorRealizado,2);
    }
    
    //Transferências Correntes
    se(bReceitas.receita.natureza.numero.subTexto(0,2) in ["17","77"]){
      valorReceitaTransferenciasCorrentes += Numeros.arredonda(bReceitas.valorRealizado,2);
    }
    
    //Outras Receitas Correntes
    se(bReceitas.receita.natureza.numero.subTexto(0,2) in ["19","79"]){
      valorOutrasReceitas += Numeros.arredonda(bReceitas.valorRealizado,2);
    }    
    
    //Capital
    se(bReceitas.receita.natureza.numero.subTexto(0,1) in ["2","8"]){
      valorReceitaCapital += Numeros.arredonda(bReceitas.valorRealizado,2);
    }
    //Operações de Crédito
    se(bReceitas.receita.natureza.numero.subTexto(0,2) in ["21","81"]){
      valorOperacoesDeCreditos += Numeros.arredonda(bReceitas.valorRealizado,2);
    }      
    
    //Alienação de Bens
    se(bReceitas.receita.natureza.numero.subTexto(0,2) in ["22","82"]){
      valorAlienacaoDeBens += Numeros.arredonda(bReceitas.valorRealizado,2);
    }  
    
    //Amortização de Empréstimos  
    se(bReceitas.receita.natureza.numero.subTexto(0,2) in ["23","83"]){
      valorAmortizacaoDeemprestimos += Numeros.arredonda(bReceitas.valorRealizado,2);
    }
    
    //Transferências de Capital
    se(bReceitas.receita.natureza.numero.subTexto(0,2) in ["24","84"]){
      valorTransferenciasDeCapital += Numeros.arredonda(bReceitas.valorRealizado,2);
    }
    //Outras Receitas de Capital
    se(bReceitas.receita.natureza.numero.subTexto(0,2) in ["29","89"]){
      valorOutrasReceitasDeCapital += Numeros.arredonda(bReceitas.valorRealizado,2);
    }
    se(bReceitas.receita.natureza.numero.subTexto(0,1) in ["1","2","7","8"]){
      chaveRecurso = [
        numeroRecurso: bReceitas.recurso.numero,
      ]
      
      se(mapaRecursos[chaveRecurso]){
        mapaRecursos[chaveRecurso] << [
          valorReceitaRecurso: mapaRecursos[chaveRecurso].valorReceitaRecurso + Numeros.arredonda(bReceitas.valorRealizado,2) 
        ]
      }senao{
        mapaRecursos[chaveRecurso] = [
          tipoRecurso: bReceitas.recurso.tipo,
          numeroRecurso: bReceitas.recurso.numero,
          descricaoRecurso: bReceitas.recurso.descricao,
          valorReceitaRecursoAnt: 0.0,      
          valorReceitaRecurso: Numeros.arredonda(bReceitas.valorRealizado,2),
          quadroRecurso: "I"
        ]
      }  
    }
  }
}
valorReceitaImpostosTaxasContribMelhoriaAnt = dadosExercAnt.listaReceitasCorrentes[0].valorReceitaImpostosTaxasContribMelhoria
valorReceitaContribuicoesAnt = dadosExercAnt.listaReceitasCorrentes[0].valorReceitaContribuicoes
valorReceitaPatrimonialAnt = dadosExercAnt.listaReceitasCorrentes[0].valorReceitaPatrimonial
valorReceitaAgropecuariaAnt = dadosExercAnt.listaReceitasCorrentes[0].valorReceitaAgropecuaria
valorIndustrialAnt = dadosExercAnt.listaReceitasCorrentes[0].valorIndustrial
valorReceitaServicosAnt = dadosExercAnt.listaReceitasCorrentes[0].valorReceitaServicos
valorReceitaTransferenciasCorrentesAnt = dadosExercAnt.listaReceitasCorrentes[0].valorReceitaTransferenciasCorrentes
valorOutrasReceitasAnt = dadosExercAnt.listaReceitasCorrentes[0].valorOutrasReceitas

//Lista Receitas
listaReceitasCorrentes << [ 
  valorReceitaImpostosTaxasContribMelhoria:valorReceitaImpostosTaxasContribMelhoria,
  valorReceitaImpostosTaxasContribMelhoriaAnt: valorReceitaImpostosTaxasContribMelhoriaAnt,
  valorReceitaContribuicoes:valorReceitaContribuicoes,
  valorReceitaContribuicoesAnt: valorReceitaContribuicoesAnt,
  valorReceitaPatrimonial:valorReceitaPatrimonial,
  valorReceitaPatrimonialAnt: valorReceitaPatrimonialAnt,
  valorReceitaAgropecuaria:valorReceitaAgropecuaria,
  valorReceitaAgropecuariaAnt: valorReceitaAgropecuariaAnt,
  valorIndustrial:valorIndustrial,
  valorIndustrialAnt: valorIndustrialAnt,
  valorReceitaServicos:valorReceitaServicos,
  valorReceitaServicosAnt: valorReceitaServicosAnt,
  valorReceitaTransferenciasCorrentes:valorReceitaTransferenciasCorrentes,
  valorReceitaTransferenciasCorrentesAnt: valorReceitaTransferenciasCorrentesAnt,
  valorOutrasReceitas:valorOutrasReceitas,
  valorOutrasReceitasAnt: valorOutrasReceitasAnt
];

valorOperacoesDeCreditosAnt = dadosExercAnt.listaReceitasCapital[0].valorOperacoesDeCreditos
valorAlienacaoDeBensAnt = dadosExercAnt.listaReceitasCapital[0].valorAlienacaoDeBens
valorAmortizacaoDeemprestimosAnt = dadosExercAnt.listaReceitasCapital[0].valorAmortizacaoDeemprestimos
valorTransferenciasDeCapitalAnt = dadosExercAnt.listaReceitasCapital[0].valorTransferenciasDeCapital
valorOutrasReceitasDeCapitalAnt = dadosExercAnt.listaReceitasCapital[0].valorOutrasReceitasDeCapital

listaReceitasCapital << [
  valorOperacoesDeCreditos:valorOperacoesDeCreditos,
  valorOperacoesDeCreditosAnt: valorOperacoesDeCreditosAnt,
  valorAlienacaoDeBens:valorAlienacaoDeBens,
  valorAlienacaoDeBensAnt: valorAlienacaoDeBens,
  valorAmortizacaoDeemprestimos:valorAmortizacaoDeemprestimos,
  valorAmortizacaoDeemprestimosAnt: valorAmortizacaoDeemprestimosAnt,
  valorTransferenciasDeCapital:valorTransferenciasDeCapital,
  valorTransferenciasDeCapitalAnt: valorTransferenciasDeCapitalAnt,
  valorOutrasReceitasDeCapital:valorOutrasReceitasDeCapital,
  valorOutrasReceitasDeCapitalAnt: valorOutrasReceitasDeCapitalAnt
];  

/*SOMATÓRIO TOTAL*/
valorTitulosReceitas = valorReceitaCorrente + valorReceitaCapital + valorReceitaExtra + valorTransfRecebidaCredito;
valorTitulosDespesas = valorDespesas + valorDespesaExtra + valorTransfConcedidaDebito;

/*calcular saldo anterior e atual*/
saldoAnteriorCaixa = (p_exercicioAnt >= exercicioImplantacao) ? dadosExercAnt.saldoAtualCaixa : 0.0;

Disponibilidade = Dados.contabilidade.v1.balanceteMensalDisponibilidade;
camposDisponibilidade = "exercicio.ano, entidade.id, dinheiro,tipoConta,valorArrecadacaoOrcamentaria,valorArrecadacaoExtraorcamentaria,valorDevolucaoReceita,valorDespesaExtra,valorRetido,valorBaixado,valorTransferenciaBancaria,valorAplicacaoBancaria,valorResgateAplicacaoBancaria,valorDepositoBancario,valorSaqueBancario,valorAjusteBancario,contaBancariaEntidade.conta(id,numero,digito),mes";
criterioDisponibilidade =  "exercicio.ano = $p_exercicio and entidade.id in (${listaEntidades.join(',')})";

if(p_periodo_inicial != 01){
  
  for(mes in 1..p_periodo_inicial-1){
    
    novoCriterio = criterioDisponibilidade.concat(" and mes = $mes")
    
    percorrer(Disponibilidade.busca(campos:camposDisponibilidade,criterio:novoCriterio)){ disp ->
      
      if (disp.dinheiro == true){
        saldoAtualCaixa = saldoAtualCaixa+
          disp.valorArrecadacaoOrcamentaria+
          disp.valorArrecadacaoExtraorcamentaria+ 
          disp.valorDevolucaoReceita+
          disp.valorDespesaExtra+
          disp.valorRetido+
          disp.valorBaixado+
          disp.valorTransferenciaBancaria+
          disp.valorAplicacaoBancaria+
          disp.valorResgateAplicacaoBancaria+
          disp.valorDepositoBancario+
          disp.valorSaqueBancario+
          disp.valorAjusteBancario
      } 
    }
  }
}
saldoAtualCaixa = saldoAnteriorCaixa + saldoAtualCaixa
saldoAnteriorCaixa = (saldoAnteriorCaixa == 0 ? saldoAtualCaixa : saldoAnteriorCaixa)


//RECEITAS EXTRAS

Disponibilidade = Dados.contabilidade.v1.balanceteMensalDisponibilidade;
camposDisponibilidade = "dinheiro,tipoConta,valorArrecadacaoOrcamentaria,valorArrecadacaoExtraorcamentaria,valorDevolucaoReceita,valorDespesaExtra,valorRetido,valorBaixado,valorTransferenciaBancaria,valorAplicacaoBancaria,valorResgateAplicacaoBancaria,valorDepositoBancario,valorSaqueBancario,valorAjusteBancario,contaBancariaEntidade.conta(id,numero,digito),mes,";
camposDisponibilidade += "receitaExtraExercicio.receitaExtra(id,descricao,tipo),retencaoExercicio.retencao(id,descricao,tipo,pagamentoAntecipado),receita.id"

criterioDisponibilidade =  "exercicio.ano = $p_exercicio and entidade.id in (${listaEntidades.join(',')})";

for(newMes in Integer.valueOf(String.valueOf(p_periodo_inicial == nulo ? 1 : p_periodo_inicial))..Integer.valueOf(String.valueOf(p_periodo_final))){
  
  newCriterio = criterioDisponibilidade.concat(" and mes = $newMes")
  
  percorrer(Disponibilidade.busca(campos: camposDisponibilidade, criterio: newCriterio)){ disp ->
    
    if(disp.mes >= p_periodo_inicial && disp.mes <= p_periodo_final){
      if(disp.dinheiro == true){
        saldoAtualCaixa = saldoAtualCaixa+
          disp.valorArrecadacaoOrcamentaria+
          disp.valorArrecadacaoExtraorcamentaria+
          disp.valorDevolucaoReceita+
          disp.valorDespesaExtra+
          disp.valorRetido+
          disp.valorBaixado+
          disp.valorTransferenciaBancaria+
          disp.valorAplicacaoBancaria+
          disp.valorResgateAplicacaoBancaria+
          disp.valorDepositoBancario+
          disp.valorSaqueBancario+
          disp.valorAjusteBancario
      }
    }
    
    if (disp.receitaExtraExercicio.receitaExtra.tipo == "TRANSFERENCIA_FINANCEIRA" ||
        disp.receitaExtraExercicio.receitaExtra.tipo == "TRANSFERENCIA_DUODECIMO"){
      
      valorTransfRecebida = valorTransfRecebida + disp.valorArrecadacaoExtraorcamentaria;
      valorTransfConcedida = valorTransfConcedida + disp.valorDespesaExtra;
      
      if (p_listaClassif == "S"){
        /*Receita Extra*/
        chaveTransRecebida = [chave: disp.receitaExtraExercicio.receitaExtra.descricao]
        
        if(mapaTransRecebida[chaveTransRecebida]){
          mapaTransRecebida[chaveTransRecebida] << [
            valorTransfRecebidaLista: mapaTransRecebida[chaveTransRecebida].valorTransfRecebidaLista + Numeros.arredonda(disp.valorArrecadacaoExtraorcamentaria,2),
          ];
        }else{
          mapaTransRecebida[chaveTransRecebida] = [
            nomeTransRecebidaLista: disp.receitaExtraExercicio.receitaExtra.descricao,
            valorTransfRecebidaLista: Numeros.arredonda(disp.valorArrecadacaoExtraorcamentaria,2)
          ]
        }
        
        chaveTransConcedida = [chave: disp.receitaExtraExercicio.receitaExtra.descricao]
        
        if(mapaTransConcedida[chaveTransConcedida]){
          mapaTransConcedida[chaveTransConcedida] << [
            valorTransfConcedidaLista: mapaTransConcedida[chaveTransConcedida].valorTransfConcedidaLista + Numeros.arredonda(disp.valorDespesaExtra,2),
          ];
        }else{
          mapaTransConcedida[chaveTransConcedida] = [
            nomeTransConcedidaLista: disp.receitaExtraExercicio.receitaExtra.descricao,
            valorTransfConcedidaLista: Numeros.arredonda(disp.valorDespesaExtra,2)
          ]
        }
      }
    }
    
    valorAjustesBancarios = valorAjustesBancarios + disp.valorAjusteBancario;
  }
  
}

mapaExtraOrcamentarias = [:];

fonteSaldosDispRecursos = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;
camposSaldosDispRecursos = "saldoAnterior, saldoEntrada, saldoSaida, saldoAtual, enquadramento, recurso(id,numero,descricao,superavitFinanceiro), entidade.id, ";
camposSaldosDispRecursos += "contaBancariaEntidade.id, dinheiro, retencaoExercicio.id, retencaoExercicio.retencao(id,descricao,tipo,pagamentoAntecipado), ";
camposSaldosDispRecursos += "receitaExtraExercicio.id, receitaExtraExercicio.receitaExtra(id,descricao,tipo)";

parametroData = [ dataInicial: "$p_exercicio-${String.format("%02d",p_periodo_inicial)}-01",
                 dataFinal: utilitarios.ultimoDiaMes(p_periodo_final,p_exercicio).format('yyyy-MM-dd') ]

filtroSaldosDispRecursos = "enquadramento in ('COMPROMETIDO') and (receitaExtraExercicio.id > 0 or retencaoExercicio.id > 0)"

for(itemEntidade in listaEntidades) {
  
  filtroSaldosDispRecursosEntidade = filtroSaldosDispRecursos.concat(" and entidade.id = $itemEntidade");
  
  dadosSaldosDispRecursos = fonteSaldosDispRecursos.busca(campos: camposSaldosDispRecursos,
                                                          criterio: filtroSaldosDispRecursosEntidade,
                                                          parametros: parametroData,
                                                          ordenacao: "receitaExtraExercicio.id, retencaoExercicio.id asc");
  
  for(itemSDR in dadosSaldosDispRecursos) {
    
    isPagamentoAntecipado = ((itemSDR.retencaoExercicio.retencao.pagamentoAntecipado == true || itemSDR.receitaExtraExercicio.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO") ? true : false);
    isTransferencia = (itemSDR.receitaExtraExercicio.receitaExtra.tipo in ["TRANSFERENCIA_FINANCEIRA","TRANSFERENCIA_DUODECIMO"] ? true : false);
    
    if(!isPagamentoAntecipado && !isTransferencia) {
      
      isReceitaExtra = itemSDR?.receitaExtraExercicio?.receitaExtra?.id?true:false;
      
      chave = [ chave: itemSDR?.receitaExtraExercicio?.receitaExtra?.id?: itemSDR?.retencaoExercicio?.retencao?.id ]
      
      if(mapaExtraOrcamentarias[chave]) {
        mapaExtraOrcamentarias[chave] << [ valorReceitaExtraEntrada: mapaExtraOrcamentarias[chave].valorReceitaExtraEntrada + (isReceitaExtra ? Numeros.arredonda(itemSDR.saldoEntrada, 2) : 0),
                                          valorReceitaExtraSaida: mapaExtraOrcamentarias[chave].valorReceitaExtraSaida + (isReceitaExtra ? Numeros.arredonda(itemSDR.saldoSaida, 2) : 0),
                                          valorRetencoesEntrada: mapaExtraOrcamentarias[chave].valorRetencoesEntrada + (!isReceitaExtra ? Numeros.arredonda(itemSDR.saldoEntrada, 2) : 0),
                                          valorRetencoesSaida: mapaExtraOrcamentarias[chave].valorRetencoesSaida + (!isReceitaExtra ? Numeros.arredonda(itemSDR.saldoSaida, 2) : 0) ]
      }else{
        mapaExtraOrcamentarias[chave] = [ nomeReceitaExtra: (isReceitaExtra ? itemSDR.receitaExtraExercicio.receitaExtra.descricao : ""),
                                         valorReceitaExtraEntrada: (isReceitaExtra ? Numeros.arredonda(itemSDR.saldoEntrada, 2) : 0),
                                         valorReceitaExtraSaida: (isReceitaExtra ? Numeros.arredonda(itemSDR.saldoSaida, 2) : 0),
                                         nomeRetencoes: (!isReceitaExtra ? itemSDR.retencaoExercicio.retencao.descricao : ""),
                                         valorRetencoesEntrada: (!isReceitaExtra ? Numeros.arredonda(itemSDR.saldoEntrada, 2) : 0),
                                         valorRetencoesSaida: (!isReceitaExtra ? Numeros.arredonda(itemSDR.saldoSaida, 2) : 0) ]
      }
      
    }
    
  } // FIM do FOR dadosSaldosDispRecursos
  
} // FIM do FOR listaEntidade


listaReceitaExtra = [];
listaRetencoesReceita = [];
listaDespesaExtra = [];
listaRetencoesDespesa = [];

mapaExtraOrcamentarias.sort{ x, y -> x.value.nomeReceitaExtra <=> y.value.nomeReceitaExtra ?:
  x.value.nomeRetencoes <=> y.value.nomeRetencoes }
.each{ a, b ->
  
  se(b.valorReceitaExtraEntrada != 0){
    valorDepositos += b.valorReceitaExtraEntrada;
    if(p_listaClassif == "S"){
      listaReceitaExtra << [
        nomeReceitaExtra: b.nomeReceitaExtra,
        valorReceitaExtra: b.valorReceitaExtraEntrada
      ]
    }
  }
  se(b.valorRetencoesEntrada != 0){
    valorDepositos += b.valorRetencoesEntrada;
    if(p_listaClassif == "S"){
      listaRetencoesReceita << [
        nomeRetencoes: b.nomeRetencoes,
        valorRetencoes: b.valorRetencoesEntrada
      ]
    }
  }
  se(b.valorReceitaExtraSaida != 0) {
    valorDepositosDespesa += b.valorReceitaExtraSaida;
    if(p_listaClassif == "S"){
      listaDespesaExtra << [
        nomeDespesaExtra: b.nomeReceitaExtra,
        valorDespesaExtra: b.valorReceitaExtraSaida
      ]
    }
  }
  se(b.valorRetencoesSaida != 0) {
    valorDepositosDespesa += b.valorRetencoesSaida;
    if(p_listaClassif == "S"){
      listaRetencoesDespesa << [
        nomeRetencoes: b.nomeRetencoes,
        valorRetencoes: b.valorRetencoesSaida
      ]
    }
  }
  
}


mapaTransConcedida.each{ a, b ->  
  se(b.valorTransfConcedidaLista != 0){
    listaTransConcedida << [
      nomeTransConcedidaLista : b.nomeTransConcedidaLista,
      valorTransfConcedidaLista : b.valorTransfConcedidaLista      
    ] 
  }
}  

mapaTransRecebida.each{ a, b ->  
  se(b.valorTransfRecebidaLista != 0){
    listaTransRecebida << [
      nomeTransRecebidaLista : b.nomeTransRecebidaLista,
      valorTransfRecebidaLista : b.valorTransfRecebidaLista
    ] 
  }
}


se(valorAjustesBancarios > 0){
  valorAjustesBancariosReceita = valorAjustesBancarios;
}senao{
  valorAjustesBancariosDespesa = (valorAjustesBancarios*-1 + complementoAjustesFinanceiros);
}

/*DESPESAS*/
mapaBalanceteDespesa = [:];
listaDespesas = [];

fonteMovimentacao = Dados.contabilidade.v1.balanceteMensalEmpenhos;
camposBalDesp = "entidade.id,exercicio.ano,mes,empenho.natureza.numero,empenho.despesa.subfuncao,valorEmpenhado,valorLiquidado,valorPago,";
camposBalDesp += "despesa.natureza.numero,despesa(funcao(numero,descricao)),recursoValidoExercicio(numero,id,descricao,tipo),recursoValidoExercicio.configuracao.emUso"

for(ent in listaEntidades){
  
  criterioBalDesp = "resto = false and entidade.id = $ent and exercicio.ano = $p_exercicio and (despesa.natureza.numero like '3%' or despesa.natureza.numero like '4%' or despesa.natureza.numero like '9%')"
  
  for(newMes in Integer.valueOf(String.valueOf(p_periodo_inicial))..Integer.valueOf(String.valueOf(p_periodo_final))){
    
    newCriterio = criterioBalDesp.concat(" and mes = $newMes")

    percorrer(fonteMovimentacao.busca(campos:camposBalDesp,criterio:newCriterio)){ balanceteDespesa ->
      
      entidadeDespesa = balanceteDespesa.entidade.id;
      numNatureza3 = balanceteDespesa.empenho.natureza.numero;
      mes           = balanceteDespesa.mes;    
      nivelDespesa  = balanceteDespesa.despesa.natureza.nivel;
      valorEmpenhado  = balanceteDespesa.valorEmpenhado;
      valorLiquidado  = balanceteDespesa.valorLiquidado;
      valorPago       = balanceteDespesa.valorPago;
      recursoEmUso = balanceteDespesa.recursoValidoExercicio.configuracao.emUso;
      
      valorDespesasEmpenhadas = valorDespesasEmpenhadas + valorEmpenhado;
      valorDespesasLiquidadas = valorDespesasLiquidadas + valorLiquidado;
      valorDespesasPagas = valorDespesasPagas + valorPago;
      
      valorPessoalEncargos = 0.0;
      valorJurosEncargos = 0.0;
      valorOutrasDespesasCorrentes = 0.0;
      valorInvestimentos = 0.0;
      valorInversoes = 0.0;
      valorAmortizacao = 0.0;
      valorPessoalEncargosCapital = 0.0;
      valorJurosEncargosCapital = 0.0;
      valorOutrasDespesasCorrentesCapital = 0.0;
      valorInvestimentosCapital = 0.0;
      valorInversoesCapital = 0.0;
      valorAmortizacaoCapital = 0.0;    
      
      se (p_tipoModelo == "R"){   
        se(p_liquidada == "E"){
          wDespesas = valorEmpenhado;
          valorDespesasOrcamentarias = valorDespesasOrcamentarias + valorEmpenhado;
        }
        se(p_liquidada == "L"){
          wDespesas = valorLiquidado;
          valorDespesasOrcamentarias = valorDespesasOrcamentarias + valorLiquidado;
        }
        se(p_liquidada == "P"){
          wDespesas = valorPago;
          valorDespesasOrcamentarias = valorDespesasOrcamentarias + valorPago;
        }    
        
        chaveRecursoDispendios = [      
          numeroRecurso: balanceteDespesa.recursoValidoExercicio.numero
        ];    
        
        se(mapaRecursosDispendios[chaveRecursoDispendios]){
          mapaRecursosDispendios[chaveRecursoDispendios] << [
            valorDespesasRecurso: mapaRecursosDispendios[chaveRecursoDispendios].valorDespesasRecurso + wDespesas 
          ]
        }senao{
          mapaRecursosDispendios[chaveRecursoDispendios] = [
            tipoRecurso: balanceteDespesa.recursoValidoExercicio.tipo,
            numeroRecurso: balanceteDespesa.recursoValidoExercicio.numero,
            descricaoRecurso: balanceteDespesa.recursoValidoExercicio.descricao,
            valorDespesasRecurso: wDespesas, 
            valorDespesasRecursoAnt: 0.0,           
            quadroRecurso: "D"
          ]
        }
        valorDespesasOrcamentarias = 0.0; 
      }senao{ 
        
        //TOTAL DESPESAS
        se(p_liquidada == 'E'){
          valorDespesas = valorDespesas + valorEmpenhado;
        }
        se(p_liquidada == 'L'){
          valorDespesas = valorDespesas + valorLiquidado;
        }
        se(p_liquidada == 'P'){
          valorDespesas = valorDespesas + valorPago;
        }
        
        se (numNatureza3.subTexto(0,1) in ["3"]){ valorDespesasCorrentes = valorDespesasCorrentes + valorDespesas};
          se (numNatureza3.subTexto(0,1) in ["4"]){ valorDespesasCapital = valorDespesasCapital + valorDespesas};
            
            chaveDespesas = [numNatureza3: numNatureza3]
        
        se(mapaNaturezaDespesas[chaveDespesas]){
          mapaNaturezaDespesas[chaveDespesas] = [
            valorNatureza: mapaNaturezaDespesas[chaveDespesas].valorNatureza + valorDespesas 
          ]
        }senao{
          mapaNaturezaDespesas[chaveDespesas] = [
            valorNatureza: valorDespesas
          ]
        }
        valorDespesas = 0.0;    
      }   
    } // FIM DO BALANCETE MENSAL DA DESPESA
    
  }
  
}

totalvalorDespesasOrcamentarias = valorDespesasCorrentes + valorDespesasCapital;
restosNãoProcessados = valorDespesasEmpenhadas - valorDespesasLiquidadas;
restosProcessados = valorDespesasLiquidadas - valorDespesasPagas;

mapaRecursosDispendios.each{a , b ->
  
  se ((b.valorDespesasRecurso != 0 || b.valorDespesasRecursoAnt != 0) && b.quadroRecurso == "D"){
    recurso = mapaRelacionamentoRecursos[a.numeroRecurso] != null ? mapaRelacionamentoRecursos[a.numeroRecurso].recursoOrigem : a.numeroRecurso
    
    se(b.tipoRecurso == "ORDINARIO"){        
      valorTotalDespesaOrdinaria = valorTotalDespesaOrdinaria + b.valorDespesasRecurso;        
      valorTotalDespesaOrdinariaAnt = valorTotalDespesaOrdinariaAnt + b.valorDespesasRecursoAnt;
      if(emitirAnoAnt == 'S' && dadosCSV == false && dadosExercAnt.listaDispendiosRecursosOrdinarios.numeroRecurso.indexOf(recurso) >= 0){
        valorDespesasRecursoAnt = dadosExercAnt.listaDispendiosRecursosOrdinarios[dadosExercAnt.listaDispendiosRecursosOrdinarios.numeroRecurso.indexOf(recurso)].valorDespesasRecurso              
      }else{
        valorDespesasRecursoAnt = b.valorDespesasRecursoAnt
      }
      listaDispendiosRecursosOrdinarios << [
        tipoRecurso: b.tipoRecurso,
        numeroRecurso: a.numeroRecurso,
        descricaoRecurso: b.descricaoRecurso,
        valorDespesasRecurso: b.valorDespesasRecurso, 
        valorDespesasRecursoAnt: valorDespesasRecursoAnt
      ]        
    }      
    se(b.tipoRecurso == "VINCULADO"){        
      valorTotalDespesaVinculada = valorTotalDespesaVinculada + b.valorDespesasRecurso;        
      valorTotalDespesaVinculadaAnt = valorTotalDespesaVinculadaAnt + b.valorDespesasRecursoAnt; 
      if(emitirAnoAnt == 'S' && dadosCSV == false && dadosExercAnt.listaDispendiosRecursosVinculados.numeroRecurso.indexOf(recurso) >= 0){
        valorDespesasRecursoAnt = dadosExercAnt.listaDispendiosRecursosVinculados[dadosExercAnt.listaDispendiosRecursosVinculados.numeroRecurso.indexOf(recurso)].valorDespesasRecurso              
      }else{
        valorDespesasRecursoAnt = b.valorDespesasRecursoAnt
      }
      listaDispendiosRecursosVinculados << [
        tipoRecurso: b.tipoRecurso,
        numeroRecurso: a.numeroRecurso,
        descricaoRecurso: b.descricaoRecurso,
        valorDespesasRecurso: b.valorDespesasRecurso, 
        valorDespesasRecursoAnt: valorDespesasRecursoAnt
      ]
    }
  }
  totalGeralDespesaOrcamentaria = totalGeralDespesaOrcamentaria + b.valorDespesasRecurso;
  totalGeralDespesaOrcamentariaAnt = totalGeralDespesaOrcamentariaAnt + b.valorDespesasRecursoAnt;
}

mapaRecursos.each{a , b ->
  
  se ((b.valorReceitaRecurso != 0 || b.valorReceitaRecursoAnt != 0) && b.quadroRecurso == "I"){
    recurso = mapaRelacionamentoRecursos[a.numeroRecurso] != null ? mapaRelacionamentoRecursos[a.numeroRecurso].recursoOrigem : a.numeroRecurso
    
    se(b.tipoRecurso == "ORDINARIO"){    
      valorTotalOrdinaria = valorTotalOrdinaria + b.valorReceitaRecurso;
      valorTotalOrdinariaAnt = valorTotalOrdinariaAnt + b.valorReceitaRecursoAnt;  
      if(emitirAnoAnt == 'S' && dadosCSV == false && dadosExercAnt.listaIngressosRecursosOrdinarios.numeroRecurso.indexOf(recurso) >= 0){
        valorReceitaRecursoAnt = dadosExercAnt.listaIngressosRecursosOrdinarios[dadosExercAnt.listaIngressosRecursosOrdinarios.numeroRecurso.indexOf(recurso)].valorReceitaRecurso              
      }else{
        valorReceitaRecursoAnt = b.valorReceitaRecursoAnt
      }
      listaIngressosRecursosOrdinarios << [
        tipoRecurso: b.tipoRecurso,
        numeroRecurso: a.numeroRecurso,
        descricaoRecurso: b.descricaoRecurso,
        valorReceitaRecurso: b.valorReceitaRecurso,
        valorReceitaRecursoAnt: valorReceitaRecursoAnt
      ]    
    }  
    se(b.tipoRecurso == "VINCULADO"){
      valorTotalVinculada = valorTotalVinculada + b.valorReceitaRecurso;
      valorTotalVinculadaAnt = valorTotalVinculadaAnt + b.valorReceitaRecursoAnt;
      
      if(emitirAnoAnt == 'S' && dadosCSV == false && dadosExercAnt.listaIngressosRecursosVinculados.numeroRecurso.indexOf(recurso) >= 0){
        valorReceitaRecursoAnt = dadosExercAnt.listaIngressosRecursosVinculados[dadosExercAnt.listaIngressosRecursosVinculados.numeroRecurso.indexOf(recurso)].valorReceitaRecurso              
      }else{
        valorReceitaRecursoAnt = b.valorReceitaRecursoAnt
      }
      listaIngressosRecursosVinculados << [
        tipoRecurso: b.tipoRecurso,
        numeroRecurso: a.numeroRecurso,
        descricaoRecurso: b.descricaoRecurso,
        valorReceitaRecurso: b.valorReceitaRecurso,
        valorReceitaRecursoAnt: valorReceitaRecursoAnt
      ]
    }    
  }
  totalGeralReceitas = totalGeralReceitas + b.valorReceitaRecurso;
  totalGeralReceitasAnt = totalGeralReceitasAnt + b.valorReceitaRecursoAnt;
}

if(emitirAnoAnt == 'S' && dadosCSV == false){
  //Dispêndios
  if(dadosExercAnt.listaDispendiosRecursosOrdinarios.size() > 0){
    for(l in dadosExercAnt.listaDispendiosRecursosOrdinarios){
      recurso = mapaRelacionamentoRecursos?.find{it.value.recursoOrigem == l.numeroRecurso}?.key?:"";
      if(!listaDispendiosRecursosOrdinarios.find{it.numeroRecurso == recurso}){
        listaDispendiosRecursosOrdinarios << [
          tipoRecurso: l.tipoRecurso,
          numeroRecurso: l.numeroRecurso,
          descricaoRecurso: l.descricaoRecurso,
          valorDespesasRecurso: 0.0, 
          valorDespesasRecursoAnt: l.valorDespesasRecurso
        ]
      }
    }
  }
  if(dadosExercAnt.listaDispendiosRecursosVinculados.size() > 0){
    for(l in dadosExercAnt.listaDispendiosRecursosVinculados){
      recurso = mapaRelacionamentoRecursos?.find{it.value.recursoOrigem == l.numeroRecurso}?.key?:"";
      if(!listaDispendiosRecursosVinculados.find{it.numeroRecurso == recurso}){
        listaDispendiosRecursosVinculados << [
          tipoRecurso: l.tipoRecurso,
          numeroRecurso: l.numeroRecurso,
          descricaoRecurso: l.descricaoRecurso,
          valorDespesasRecurso: 0.0, 
          valorDespesasRecursoAnt: l.valorDespesasRecurso
        ]
      }
    }
  }
  //Ingressos
  if(dadosExercAnt.listaIngressosRecursosOrdinarios.size() > 0){
    for(l in dadosExercAnt.listaIngressosRecursosOrdinarios){
      recurso = mapaRelacionamentoRecursos?.find{it.value.recursoOrigem == l.numeroRecurso}?.key?:"";
      if(!listaIngressosRecursosOrdinarios.find{it.numeroRecurso == recurso}){
        listaIngressosRecursosOrdinarios << [
          tipoRecurso: l.tipoRecurso,
          numeroRecurso: l.numeroRecurso,
          descricaoRecurso: l.descricaoRecurso,
          valorReceitaRecurso: 0.0,
          valorReceitaRecursoAnt: l.valorReceitaRecurso
        ]
      }
    }
  }
  if(dadosExercAnt.listaIngressosRecursosVinculados.size() > 0){
    for(l in dadosExercAnt.listaIngressosRecursosVinculados){
      recurso = mapaRelacionamentoRecursos?.find{it.value.recursoOrigem == l.numeroRecurso}?.key?:"";
      if(!listaIngressosRecursosVinculados.find{it.numeroRecurso == recurso}){
        listaIngressosRecursosVinculados << [
          tipoRecurso: l.tipoRecurso,
          numeroRecurso: l.numeroRecurso,
          descricaoRecurso: l.descricaoRecurso,
          valorReceitaRecurso: 0.0,
          valorReceitaRecursoAnt: l.valorReceitaRecurso
        ]
      }
    }
  }
}

mapaNaturezaDespesas.each{k,v ->   
  switch(k.numNatureza3.subTexto(0,1) in ["3","4"]){        
    case (k.numNatureza3.subTexto(0,2) in ["31"]) : valorPessoalEncargos = valorPessoalEncargos + v.valorNatureza ; 
    break
    case (k.numNatureza3.subTexto(0,2) in ["32"]) : valorJurosEncargos = valorJurosEncargos + v.valorNatureza ;  
    break
    case (k.numNatureza3.subTexto(0,2) in ["33"]) : valorOutrasDespesasCorrentes = valorOutrasDespesasCorrentes + v.valorNatureza   
    break
    case (k.numNatureza3.subTexto(0,2) in ["34"]) : valorInvestimentos = valorInvestimentos + v.valorNatureza ;
    break
    case (k.numNatureza3.subTexto(0,2) in ["35"]) : valorInversoes = valorInversoes + v.valorNatureza ; 
    break
    case (k.numNatureza3.subTexto(0,2) in ["36"]) : valorAmortizacao = valorAmortizacao + v.valorNatureza ;   
    break
    case (k.numNatureza3.subTexto(0,2) in ["41"]) : valorPessoalEncargosCapital = valorPessoalEncargosCapital + v.valorNatureza
    break
    case (k.numNatureza3.subTexto(0,2) in ["42"]) : valorJurosEncargosCapital = valorJurosEncargosCapital + v.valorNatureza
    break
    case (k.numNatureza3.subTexto(0,2) in ["43"]) : valorOutrasDespesasCorrentesCapital = valorOutrasDespesasCorrentesCapital + v.valorNatureza
    break
    case (k.numNatureza3.subTexto(0,2) in ["44"]) : valorInvestimentosCapital = valorInvestimentosCapital + v.valorNatureza
    break
    case (k.numNatureza3.subTexto(0,2) in ["45"]) : valorInversoesCapital = valorInversoesCapital + v.valorNatureza
    break
    case (k.numNatureza3.subTexto(0,2) in ["46"]) : valorAmortizacaoCapital = valorAmortizacaoCapital + v.valorNatureza 
    break
    default: ""
  }
}

if(emitirAnoAnt == 'S' && dadosCSV == false){
  valorPessoalEncargosAnt = dadosExercAnt.listaDespesasCorrente[0].valorPessoalEncargos              
  valorJurosEncargosAnt = dadosExercAnt.listaDespesasCorrente[0].valorJurosEncargos
  valorOutrasDespesasCorrentesAnt = dadosExercAnt.listaDespesasCorrente[0].valorOutrasDespesasCorrentes
  valorInvestimentosAnt = dadosExercAnt.listaDespesasCorrente[0].valorInvestimentos
  valorInversoesAnt = dadosExercAnt.listaDespesasCorrente[0].valorInversoes
  valorAmortizacaoAnt = dadosExercAnt.listaDespesasCorrente[0].valorAmortizacao
  
  valorPessoalEncargosCapitalAnt = dadosExercAnt.listaDespesasCapital[0].valorPessoalEncargosCapital
  valorJurosEncargosCapitalAnt = dadosExercAnt.listaDespesasCapital[0].valorJurosEncargosCapital
  valorOutrasDespesasCorrentesCapitalAnt = dadosExercAnt.listaDespesasCapital[0].valorOutrasDespesasCorrentesCapital
  valorInvestimentosCapitalAnt = dadosExercAnt.listaDespesasCapital[0].valorInvestimentosCapital
  valorInversoesCapitalAnt = dadosExercAnt.listaDespesasCapital[0].valorInversoesCapital
  valorAmortizacaoCapitalAnt = dadosExercAnt.listaDespesasCapital[0].valorAmortizacaoCapital
}

listaDespesasCorrente << [
  valorPessoalEncargos: valorPessoalEncargos,
  valorPessoalEncargosAnt: valorPessoalEncargosAnt,
  valorJurosEncargos: valorJurosEncargos,
  valorJurosEncargosAnt: valorJurosEncargosAnt,
  valorOutrasDespesasCorrentes: valorOutrasDespesasCorrentes,
  valorOutrasDespesasCorrentesAnt: valorOutrasDespesasCorrentesAnt,
  valorInvestimentos: valorInvestimentos,
  valorInvestimentosAnt: valorInvestimentosAnt,
  valorInversoes: valorInversoes,
  valorInversoesAnt: valorInversoesAnt,
  valorAmortizacao: valorAmortizacao,
  valorAmortizacaoAnt: valorAmortizacaoAnt
];  

listaDespesasCapital << [
  valorPessoalEncargosCapital: valorPessoalEncargosCapital,
  valorPessoalEncargosCapitalAnt: valorPessoalEncargosCapitalAnt,
  valorJurosEncargosCapital: valorJurosEncargosCapital,
  valorJurosEncargosCapitalAnt: valorJurosEncargosCapitalAnt,
  valorOutrasDespesasCorrentesCapital: valorOutrasDespesasCorrentesCapital,
  valorOutrasDespesasCorrentesCapitalAnt: valorOutrasDespesasCorrentesCapitalAnt,
  valorInvestimentosCapital: valorInvestimentosCapital,
  valorInvestimentosCapitalAnt: valorInvestimentosCapitalAnt,
  valorInversoesCapital: valorInversoesCapital,
  valorInversoesCapitalAnt: valorInversoesCapitalAnt,
  valorAmortizacaoCapital: valorAmortizacaoCapital,
  valorAmortizacaoCapitalAnt: valorAmortizacaoCapitalAnt 
];


saldoCorrenteInicial = 0.0;
saldoPoupancaInicial = 0.0;

/*MOVIMENTAÇAO DO EMPENHO*/
// PERCORRER FONTE DE DADOS DE EMPENHOS PARA BUSCAR OS RESTOS A PAGAR DO EXERCICIO
camposEmpenho  = "exercicio.ano,entidade.id,";
camposEmpenho += "valorPagoRestosPagarNaoProcessados,valorPagoAnuladoRestosPagarNaoProcessados,";
camposEmpenho += "valorPagoRestosPagarProcessados,valorPagoAnuladoRestosPagarProcessados";

for(ent in listaEntidades){
  
  for(mes in p_periodo_inicial..p_periodo_final){
    
    criterioEmpenho = "entidade.id = $ent and exercicio.ano = $p_exercicio and mes = $mes";
    
    empenhosRestos = Dados.contabilidade.v1.balanceteRestosMensal.busca(campos: camposEmpenho , criterio: criterioEmpenho);
    
    percorrer(empenhosRestos){ restoPagar -> 
      
      // Restos NÃO Processados Pagos
      pagosNaoProcessados = pagosNaoProcessados + (Numeros.arredonda(restoPagar.valorPagoRestosPagarNaoProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarNaoProcessados,2));  
      
      // Restos Processados Pagos  
      pagosProcessados = pagosProcessados + (Numeros.arredonda(restoPagar.valorPagoRestosPagarProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarProcessados,2));
    }
    
  }
  
  
  //SALDOS INICIAIS BANCARIOS (CADASTRO)
  
  criterioSaldos = "operacaoBancaria.exercicio.ano = $p_exercicio and operacaoBancaria.entidade.id = $ent";
  camposSaldos = "operacaoBancaria(data,tipo,valor,finalidade,tipoPositivoNegativo,tipoConta)"
  
  saldos = Dados.contabilidade.v1.operacoesBancarias.saldosIniciaisBancarios.busca(campos: camposSaldos, criterio: criterioSaldos);
  
  percorrer(saldos){ saldo ->  
    if(saldo.operacaoBancaria.tipoConta != "POUPANCA"){
      saldoCorrenteInicial = saldoCorrenteInicial + saldo.operacaoBancaria.valor;
    }else{
      saldoPoupancaInicial=  saldoPoupancaInicial + saldo.operacaoBancaria.valor;
    }
  }
  
  
  //no componente do exercício anterior já é somado o valor em $
  if(p_exercicio == exercicioImplantacao){
    
    exercicioImplantacao = mapImplantacao[ent]?.anoImpantacao?:p_exercicio; // se não tiver exercicio de implantação pega o exercicio do parametro
    
    exercAnt = p_exercicio-1;
    dataInicialSaldo = "$exercicioImplantacao-$p_periodo_inicial-01";
    
    camposSaldoDinheiro = "id,data,valor,finalidade,tipoPositivoNegativo";
    criterioSaldoDinheiro = "exercicio.ano = $exercicioImplantacao and entidade.id = $ent"
    
    saldoBancarioDinheiro = Dados.contabilidade.v1.saldoInicialEmDinheiro.busca(campos:camposSaldoDinheiro, criterio: criterioSaldoDinheiro);
    percorrer(saldoBancarioDinheiro){ saldo ->   
      saldoAnteriorCaixa = saldoAnteriorCaixa + saldo.valor; 
      saldoAtualCaixa = saldoAtualCaixa + saldo.valor;  
    }

  }

}

//SALDOS ANTERIORES
if ("$p_periodo_inicial" == "01" && exercicioImplantacao == p_exercicio){
  saldoAnteriorCaixa = saldoAnteriorCaixa;
  saldoAnteriorContaCorrente = saldoAnteriorCorrenteExercAtual; // @CON-33561 - Solicitado pelo Allan, que levasse a movimentação da fonte de saldosbancarios
  saldoAnteriorPoupanca = saldoAnteriorAplicacaoExercAtual;
}else{  
  saldoAnteriorCaixa = saldoAnteriorCaixa;
  saldoAnteriorContaCorrente = saldoAnteriorCorrenteExercAtual; // @CON-33561 - Solicitado pelo Allan, que levasse a movimentação da fonte de saldosbancarios
  saldoAnteriorPoupanca = saldoAnteriorAplicacaoExercAtual /*+ saldoPoupancaInicial*/;
}

//SALDOS ATUAIS
saldoAtualContaCorrente = saldoAtualCorrenteExercAtual; 
saldoAtualPoupanca = saldoAtualAplicacaoExercAtual;

//SOMATORIO DO RELATÓRIO
totalReceitasOrcamentarias = valorReceitaCorrente+valorReceitaCapital;

if(p_liquidada == "E"){
  totalExtraIngressos = restosNãoProcessados + restosProcessados + valorDepositos + valorAjustesBancariosReceita;
  totalExtraIngressosAnt = restosNãoProcessadosAnt + restosProcessadosAnt + valorDepositosIngressosAnt + valorAjustesBancariosIngressosAnt;
  totalExtraDispendios = pagosNaoProcessados + pagosProcessados + valorDepositosDespesa + valorAjustesBancariosDespesa;
  totalExtraDispendiosAnt = pagosNaoProcessadosAnt + pagosProcessadosAnt + valorDepositosDispendiosAnt + valorAjustesBancariosDispendiosAnt;
}else{
  if (p_liquidada == "L"){
    totalExtraIngressos = restosNãoProcessados + restosProcessados + valorDepositos + valorAjustesBancariosReceita;
    totalExtraIngressosAnt = restosNãoProcessadosAnt + restosProcessadosAnt + valorDepositosIngressosAnt + valorAjustesBancariosIngressosAnt;
    totalExtraDispendios = pagosNaoProcessados + pagosProcessados + valorDepositosDespesa + valorAjustesBancariosDespesa;
    totalExtraDispendiosAnt = pagosNaoProcessadosAnt + + pagosProcessadosAnt + valorDepositosDispendiosAnt + valorAjustesBancariosDispendiosAnt;
  }else{
    if (p_liquidada == "P"){
      totalExtraIngressos = restosNãoProcessados + restosProcessados + valorDepositos + valorAjustesBancariosReceita;
      totalExtraIngressosAnt = restosNãoProcessadosAnt + restosProcessadosAnt + valorDepositosIngressosAnt + valorAjustesBancariosIngressosAnt;
      totalExtraDispendios = pagosNaoProcessados + pagosProcessados + valorDepositosDespesa + valorAjustesBancariosDespesa;
      totalExtraDispendiosAnt = pagosNaoProcessadosAnt + pagosProcessadosAnt + valorDepositosDispendiosAnt + valorAjustesBancariosDispendiosAnt;    
    }
  }
}  

totalSaldosAnteriores = saldoAnteriorCaixa + saldoAnteriorContaCorrente + saldoAnteriorPoupanca + saldoAnteriorDepositosRestituiveis;
totalSaldosAnterioresAnt = saldoAnteriorCaixaAnt + saldoAnteriorContaCorrenteAnt + saldoAnterioPoupancasAnt + saldoAnteriorDepositosRestituiveisAnt;
totalSaldosAtuais = saldoAtualCaixa + saldoAtualContaCorrente + saldoAtualPoupanca + saldoAtualDepositosRestituiveis;
totalSaldosAtuaisAnt =  saldoAtualCaixaAnt + saldoAtualContaCorrenteAnt + saldoAtualPoupancasAnt + saldoAtualDepositosRestituiveisAnt;

se (p_tipoModelo == "R"){
  totalIngressos = totalGeralReceitas+valorTransfRecebida+totalExtraIngressos+totalSaldosAnteriores;
  totalIngressosAnt = totalGeralReceitasAnt+valorTransfRecebidaAnt+totalExtraIngressosAnt+totalSaldosAnterioresAnt;
  totalDispendios = totalGeralDespesaOrcamentaria+ valorTransfConcedida+ totalExtraDispendios+totalSaldosAtuais;
  totalDispendiosAnt = totalGeralDespesaOrcamentariaAnt + valorTransfConcedidaAnt + totalExtraDispendiosAnt +totalSaldosAtuaisAnt;
}senao{
  totalIngressos = totalReceitasOrcamentarias+valorTransfRecebida+totalExtraIngressos+totalSaldosAnteriores;
  totalIngressosAnt = totalvalorReceitasOrcamentariasAnt+valorTransfRecebidaAnt+totalExtraIngressosAnt+totalSaldosAnterioresAnt;
  totalDispendios = totalvalorDespesasOrcamentarias+ valorTransfConcedida+ totalExtraDispendios+totalSaldosAtuais;
  totalDispendiosAnt = totalvalorDespesasOrcamentariasAnt + valorTransfConcedidaAnt + totalExtraDispendiosAnt +totalSaldosAtuaisAnt;
} 

//FIM SOMATÓRIO

if(emitirAnoAnt == 'S' && dadosCSV == false){
  
  if(valorTotalOrdinaria > 0.00){
    valorTotalOrdinariaAnt = dadosExercAnt.valorTotalOrdinaria
  }else{
    valorTotalOrdinariaAnt = 0.00
  }
  if(totalGeralReceitas > 0.00){
    totalGeralReceitasAnt = dadosExercAnt.totalGeralReceitas
  }else{
    totalGeralReceitasAnt = 0.00
  }
  valorReceitaCorrenteAnt = dadosExercAnt.valorReceitaCorrente
  valorReceitaCapitalAnt = dadosExercAnt.valorReceitaCapital  
  valorDespesasCorrentesAnt = dadosExercAnt.valorDespesasCorrentes
  valorDespesasCapitalAnt = dadosExercAnt.valorDespesasCapital 
  totalvalorDespesasOrcamentariasAnt = dadosExercAnt.totalvalorDespesasOrcamentarias
  totalvalorReceitasOrcamentariasAnt = dadosExercAnt.totalvalorReceitasOrcamentarias
  valorTransfRecebidaAnt = dadosExercAnt.valorTransfRecebida
  valorTransfConcedidaAnt = dadosExercAnt.valorTransfConcedida
  restosNãoProcessadosAnt = dadosExercAnt.restosNãoProcessados
  pagosNaoProcessadosAnt = dadosExercAnt.pagosNaoProcessados
  restosProcessadosAnt = dadosExercAnt.restosProcessados
  pagosProcessadosAnt = dadosExercAnt.pagosProcessados
  valorDepositosIngressosAnt = dadosExercAnt.valorDepositos
  valorDepositosDispendiosAnt = dadosExercAnt.valorDepositosDespesa
  valorAjustesBancariosIngressosAnt = dadosExercAnt.valorAjustesBancariosIngressos
  valorAjustesBancariosDispendiosAnt = dadosExercAnt.valorAjustesBancariosDispendios
  saldoAnteriorCaixaAnt = dadosExercAnt.saldoAnteriorCaixa
  saldoAtualCaixaAnt = dadosExercAnt.saldoAtualCaixa
  saldoAnteriorContaCorrenteAnt = dadosExercAnt.saldoAnteriorContaCorrente
  saldoAtualContaCorrenteAnt = dadosExercAnt.saldoAtualContaCorrente
  saldoAnterioPoupancasAnt = dadosExercAnt.saldoAnteriorPoupanca
  saldoAtualPoupancasAnt = dadosExercAnt.saldoAtualPoupanca
  totalGeralDespesaOrcamentariaAnt = dadosExercAnt.totalGeralDespesaOrcamentaria
  valorTotalDespesaOrdinariaAnt = dadosExercAnt.valorTotalDespesaOrdinaria
  valorTotalDespesaVinculadaAnt = dadosExercAnt.valorTotalDespesaVinculada
  valorTotalVinculadaAnt = dadosExercAnt.valorTotalVinculada
  totalExtraIngressosAnt = dadosExercAnt.totalExtraIngressos 
  totalExtraDispendiosAnt = dadosExercAnt.totalExtraDispendios
  totalSaldosAnterioresAnt = dadosExercAnt.totalSaldosAnteriores
  totalSaldosAtuaisAnt = dadosExercAnt.totalSaldosAtuais 
  totalIngressosAnt = dadosExercAnt.totalIngressos
  totalDispendiosAnt = dadosExercAnt.totalDispendios  
  saldoAnteriorDepositosRestituiveisAnt = dadosExercAnt.saldoAnteriorDepositosRestituiveis  
  saldoAtualDepositosRestituiveisAnt = dadosExercAnt.saldoAtualDepositosRestituiveis
}

/*ASSINATURAS*/
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: p_assinantes, entidade: (p_consolidado == "S" || (p_consolidado == "N" && p_entidadeId == "")) ? contextoExecucao.idEntidade : p_entidadeId)
/* FIM DAS ASSINATURAS */

//INSERINDO DADOS NO RELATÓRIO
def report = [
  listaIngressosRecursosVinculados : listaIngressosRecursosVinculados,
  listaIngressosRecursosOrdinarios : listaIngressosRecursosOrdinarios,
  listaDispendiosRecursosOrdinarios: listaDispendiosRecursosOrdinarios,
  listaDispendiosRecursosVinculados: listaDispendiosRecursosVinculados,
  listaDespesasCorrente: listaDespesasCorrente,
  listaDespesasCapital: listaDespesasCapital,
  listaReceitaExtra: listaReceitaExtra,
  listaRetencoesReceita: listaRetencoesReceita,
  listaReceitasCorrentes: listaReceitasCorrentes,
  listaReceitasCapital :listaReceitasCapital,
  listaDespesaExtra: listaDespesaExtra,
  listaRetencoesDespesa: listaRetencoesDespesa,
  listaTransConcedida:listaTransConcedida,
  listaTransRecebida:listaTransRecebida,
  totalGeralReceitas: totalGeralReceitas,
  totalGeralReceitasAnt: totalGeralReceitasAnt,
  valorTotalOrdinaria: valorTotalOrdinaria,
  valorTotalVinculada: valorTotalVinculada,  
  valorReceitaCorrente :valorReceitaCorrente,
  valorReceitaCorrenteAnt:valorReceitaCorrenteAnt,
  valorReceitaCapital : valorReceitaCapital, 
  valorReceitaCapitalAnt:valorReceitaCapitalAnt,
  valorTitulosReceitas: valorTitulosReceitas,
  valorTitulosDespesas: valorTitulosDespesas,
  valorDepositos: valorDepositos,
  valorDespesasCorrentes : valorDespesasCorrentes,
  valorDespesasCapital: valorDespesasCapital,
  valorDespesasCorrentesAnt:valorDespesasCorrentesAnt,
  valorDespesasCapitalAnt:valorDespesasCapitalAnt,
  totalvalorDespesasOrcamentarias: totalvalorDespesasOrcamentarias,
  totalvalorDespesasOrcamentariasAnt:totalvalorDespesasOrcamentariasAnt,
  totalvalorReceitasOrcamentariasAnt:totalvalorReceitasOrcamentariasAnt,
  mesInicio: String.format("%02d",p_periodo_inicial),
  mesFim: String.format("%02d",p_periodo_final),
  valorTransfRecebida : valorTransfRecebida,
  valorTransfConcedida : valorTransfConcedida,
  valorAjustesBancariosReceita: valorAjustesBancariosReceita, 
  valorAjustesBancariosDespesa: valorAjustesBancariosDespesa,
  valorDepositosDespesa: valorDepositosDespesa,  
  valorReceitaRecursoAnt :valorReceitaRecursoAnt,
  valorTransfRecebidaAnt:valorTransfRecebidaAnt,
  valorTransfConcedidaAnt:valorTransfConcedidaAnt,
  restosNãoProcessadosAnt:restosNãoProcessadosAnt,
  pagosNaoProcessadosAnt:pagosNaoProcessadosAnt,
  restosProcessadosAnt:restosProcessadosAnt,
  pagosProcessadosAnt:pagosProcessadosAnt,
  valorDepositosIngressosAnt:valorDepositosIngressosAnt,
  valorDepositosDispendiosAnt:valorDepositosDispendiosAnt,
  valorAjustesBancariosIngressosAnt:valorAjustesBancariosIngressosAnt,
  valorAjustesBancariosDispendiosAnt:valorAjustesBancariosDispendiosAnt,
  saldoAnteriorCaixaAnt:saldoAnteriorCaixaAnt,
  saldoAtualCaixaAnt:saldoAtualCaixaAnt,
  saldoAnteriorContaCorrenteAnt:saldoAnteriorContaCorrenteAnt,
  saldoAtualContaCorrenteAnt:saldoAtualContaCorrenteAnt,
  saldoAnterioPoupancasAnt:saldoAnterioPoupancasAnt,
  saldoAtualPoupancasAnt: saldoAtualPoupancasAnt,
  totalGeralDespesaOrcamentaria: totalGeralDespesaOrcamentaria,
  totalGeralDespesaOrcamentariaAnt:totalGeralDespesaOrcamentariaAnt,
  valorTotalDespesaOrdinariaAnt:valorTotalDespesaOrdinariaAnt,
  valorTotalDespesaVinculadaAnt:valorTotalDespesaVinculadaAnt,
  valorTotalOrdinariaAnt:valorTotalOrdinariaAnt,
  valorTotalVinculadaAnt:valorTotalVinculadaAnt,
  valorTotalDespesaOrdinaria: valorTotalDespesaOrdinaria,
  valorTotalDespesaVinculada: valorTotalDespesaVinculada,
  saldoAnteriorCaixa:saldoAnteriorCaixa,
  saldoAnteriorContaCorrente:saldoAnteriorContaCorrente,
  saldoAnteriorPoupanca:saldoAnteriorPoupanca,
  saldoAtualCaixa:saldoAtualCaixa,
  saldoAtualContaCorrente:saldoAtualContaCorrente,
  saldoAtualPoupanca:saldoAtualPoupanca,
  restosNãoProcessados: restosNãoProcessados,
  restosProcessados: restosProcessados,
  pagosNaoProcessados: pagosNaoProcessados,
  pagosProcessados: pagosProcessados,
  saldoAtualContaCorrente: saldoAtualContaCorrente,
  saldoAtualPoupanca: saldoAtualPoupanca,
  totalExtraIngressos: totalExtraIngressos,
  totalExtraIngressosAnt: totalExtraIngressosAnt,
  totalExtraDispendios: totalExtraDispendios,
  totalExtraDispendiosAnt: totalExtraDispendiosAnt,
  totalSaldosAnteriores: totalSaldosAnteriores,
  totalSaldosAnterioresAnt: totalSaldosAnterioresAnt,
  totalSaldosAtuais: totalSaldosAtuais,
  totalSaldosAtuaisAnt: totalSaldosAtuaisAnt,
  totalIngressos: totalIngressos,
  totalIngressosAnt: totalIngressosAnt,
  totalDispendios: totalDispendios,
  totalDispendiosAnt: totalDispendiosAnt,
  totalReceitasOrcamentarias: totalReceitasOrcamentarias,
  listaAssinaturas: listaAssinaturas,
  saldoAnteriorDepositosRestituiveis : saldoAnteriorDepositosRestituiveis,
  saldoAnteriorDepositosRestituiveisAnt : saldoAnteriorDepositosRestituiveisAnt,
  saldoAtualDepositosRestituiveis : saldoAtualDepositosRestituiveis,
  saldoAtualDepositosRestituiveisAnt : saldoAtualDepositosRestituiveisAnt,
  siaficIdentificacao: siaficIdentificacao
]
fonte.inserirLinha(report) 

retornar fonte;
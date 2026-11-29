esquema = [
  totalGeralReceitas: Esquema.numero,
  valorTotalOrdinaria: Esquema.numero,
  valorTotalVinculada: Esquema.numero,
  valorReceitaCorrente : Esquema.numero,
  valorTitulosReceitas: Esquema.numero,
  valorTitulosDespesas: Esquema.numero,
  mesInicio : Esquema.caracter,
  mesFim : Esquema.caracter,
  valorDespesasCorrentes : Esquema.numero,
  valorDespesasCapital: Esquema.numero,
  listaIngressosRecursosOrdinarios : Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  listaIngressosRecursosVinculados : Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorReceitaRecurso: Esquema.numero,
    valorReceitaRecursoAnt: Esquema.numero
  ])),
  valorTotalDespesaOrdinaria: Esquema.numero,
  valorTotalDespesaVinculada: Esquema.numero,
  totalGeralDespesaOrcamentaria: Esquema.numero,
  listaDispendiosRecursosOrdinarios : Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),
  listaDispendiosRecursosVinculados : Esquema.lista(Esquema.objeto([
    tipoRecurso: Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorDespesasRecurso: Esquema.numero,
    valorDespesasRecursoAnt: Esquema.numero
  ])),  
  listaReceitasCorrentes  : Esquema.lista(Esquema.objeto([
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
  listaReceitasCapital  : Esquema.lista(Esquema.objeto([
    valorOperacoesDeCreditos:Esquema.numero,
    valorOperacoesDeCreditosAnt:Esquema.numero,
    valorAlienacaoDeBens:Esquema.numero,
    valorAlienacaoDeBensAnt:Esquema.numero,
    valorAmortizacaoDeemprestimos:Esquema.numero,
    valorAmortizacaoDeemprestimosAnt:Esquema.numero,
    valorTransferenciasDeCapital:Esquema.numero,
    valorTransferenciasDeCapitalAnt:Esquema.numero,
    valorOutrasReceitasDeCapital:Esquema.numero,
    valorOutrasReceitasDeCapitalAnt:Esquema.numero
  ])),
  listaDespesasCorrente : Esquema.lista(Esquema.objeto([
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
  listaDespesasCapital : Esquema.lista(Esquema.objeto([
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
  listaReceitaExtra : Esquema.lista(Esquema.objeto([
    nomeReceitaExtra : Esquema.caracter,
    valorReceitaExtra : Esquema.numero
  ])),  
  listaRetencoesReceita :  Esquema.lista(Esquema.objeto([
    nomeRetencoes: Esquema.caracter,
    valorRetencoes: Esquema.numero
  ])),  
  listaDespesaExtra : Esquema.lista(Esquema.objeto([
    nomeDespesaExtra : Esquema.caracter,
    valorDespesaExtra : Esquema.numero
  ])),    
  listaRetencoesDespesa: Esquema.lista(Esquema.objeto([
    nomeRetencoes: Esquema.caracter,
    valorRetencoes: Esquema.numero
  ])), 
  listaTransConcedida : Esquema.lista(Esquema.objeto([
    nomeTransConcedidaLista : Esquema.caracter,
    valorTransfConcedidaLista : Esquema.numero
  ])), 
  listaTransRecebida : Esquema.lista(Esquema.objeto([
    nomeTransRecebidaLista : Esquema.caracter,
    valorTransfRecebidaLista : Esquema.numero
  ])),
  restosNãoProcessados: Esquema.numero,
  restosProcessados: Esquema.numero,
  pagosNaoProcessados: Esquema.numero,
  pagosProcessados: Esquema.numero,
  valorTransfRecebida : Esquema.numero,
  valorTransfConcedida : Esquema.numero,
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
  totalGeralReceitasAnt : Esquema.numero,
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
  nomeAssinante1 : Esquema.caracter,
  funcaoAssinante1 : Esquema.caracter,
  nomeAssinante2 : Esquema.caracter,
  funcaoAssinante2 : Esquema.caracter,
  nomeAssinante3 : Esquema.caracter,
  funcaoAssinante3 : Esquema.caracter,
  nomeAssinante4 : Esquema.caracter,
  funcaoAssinante4 : Esquema.caracter,
  valorReceitaCapital : Esquema.numero,
  saldoAnteriorCaixa: Esquema.numero,
  saldoAnteriorContaCorrente: Esquema.numero,
  saldoAnteriorPoupanca: Esquema.numero,
  saldoAtualCaixa: Esquema.numero,
  saldoAtualContaCorrente: Esquema.numero,
  saldoAtualPoupanca: Esquema.numero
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
//p_organograma = parametros.p_organograma?.selecionados?.valor?:nulo;
//p_recurso = parametros.p_recurso?.selecionados?.valor?:nulo;

p_exercicioAnt = (p_exercicio - 1);

se(p_tipoPeriodo == "A") {
  p_periodo_inicial = 01;
  p_periodo_final    = 12;
}senao {
  se(!p_periodo_inicial) {
    p_periodo_inicial = 01;
  }
  se(!p_periodo_final){
    p_periodo_final    = 12; 
  }
}

listaEntidades =[];

se(p_entidadeId){
  p_entidadeId = (""+p_entidadeId).expressao(~/[\[\]]/).substituirPor("");  
}

se ((p_consolidado =='S') || ((p_consolidado =='N') && (p_entidadeId == nulo))) {
  retirarIntra = 'S'
  percorrer(Dados.contabilidade.v1.entidades.busca(campos:"id")){ e->
    listaEntidades << e.id
  }
}senao{
  imprimir "ENTIDADE ANTES >> " + p_entidadeId;
  percorrer(Dados.contabilidade.v1.entidades.busca(campos:"id",criterio: "id in ($p_entidadeId)")){ e->
    listaEntidades << e.id
    imprimir "LISTA ENTIDADES ANTES >> " + listaEntidades;
  }
}
listaEntidadesLimpa = "";
listaEntidadesLimpa = listaEntidades;
listaEntidadesLimpa = Caracteres.esquerda(""+listaEntidadesLimpa,500)
listaEntidadesLimpa = Caracteres.substituir(listaEntidadesLimpa,"]", "");
listaEntidadesLimpa = Caracteres.substituir(listaEntidadesLimpa,"[", "");

imprimir "LISTA ENTIDADES LIMPA " + listaEntidadesLimpa;

/*VARIAVEIS*/
//Receita Corrente
wReceitaCcorrente = 0.0;
valorReceitaCorrente = 0.0;

//Impostos, Taxas e Contribuições de Melhoria
wReceitaImpostosTaxasContribMelhoria = 0.0;
valorReceitaImpostosTaxasContribMelhoria = 0.0;

//Contribuições
wReceitaContribuicoes = 0.0;
valorReceitaContribuicoes = 0.0;

//Receita Patrimonial
wReceitaPatrimonial = 0.0;
valorReceitaPatrimonial = 0.0;

//Receita Agropecuaria
wReceitaAgropecuaria = 0.0;
valorReceitaAgropecuaria = 0.0;

//Receita Industrial
wReceitaIndustrial = 0.0;
valorIndustrial = 0.0;

//Receita de Serviços
wReceitaServicos = 0.0;
valorReceitaServicos = 0.0;

//Transferências Correntes
wReceitaTransferenciasCorrentes = 0.0;
valorReceitaTransferenciasCorrentes = 0.0;

//Outras Receitas Correntes
wOutrasReceitas = 0.0;
valorOutrasReceitas = 0.0;

//Receita de Capital
wReceitaCapital = 0.0;
valorReceitaCapital = 0.0;

//Operações de Crédito
wOperacoesDeCreditos = 0.0;
valorOperacoesDeCreditos = 0.0;

//Alienação de Bens
wAlienacaoDeBens = 0.0;
valorAlienacaoDeBens = 0.0;

//Amortização de Empréstimos
wAmortizacaoDeemprestimos = 0.0;
valorAmortizacaoDeemprestimos = 0.0;

//Transferências de Capital
wTransferenciasDeCapital = 0.0;
valorTransferenciasDeCapital = 0.0;

//Outras Receitas Correntes
wOutrasReceitasDeCapital = 0.0;
valorOutrasReceitasDeCapital = 0.0;
valorDepositos = 0.0;

//VARIAVEIS
mapaRecursos = [:];
mapaRecursosDispendios = [:];
mapaDespesasOrcamentarias = [:];
mapaNaturezaDespesas = [:];
mapaReceitaExtra = [:];
mapaDespesaExtra = [:];  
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

valorArrecExtra = 0.0;
valorRetido = 0.0;
valorAjustesBancarios = 0.0;
valorDepositos = 0.0;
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
valorAjustesBancariosDespesa= 0.0;
saldoAnteriorContaCorrenteMesAnterior = 0.0;
saldoAnteriorPoupancaMesAnterior = 0.0;

/****Identifica ano da implantação******/
mapImplantacao = [:]
anosImplantacao = []
fonteDados = Dados.contabilidade.v1.entidades.busca(campos : "id");
for(entidades in fonteDados) {
  fonteSaldo = Dados.contabilidade.v1.operacoesBancarias.saldosIniciaisBancarios;
  fonteSaldo = fonteSaldo.busca(campos: "id, operacaoBancaria(exercicio(ano), entidade(id, nome))", criterio : "operacaoBancaria.entidade.id = $entidades.id",ordenacao: "operacaoBancaria.exercicio.ano asc",primeiro : true)
  if(fonteSaldo.isEmpty()){continue;}
  mapImplantacao[fonteSaldo.operacaoBancaria.entidade.id] = [
    anoImpantacao : fonteSaldo.operacaoBancaria.exercicio.ano
  ]
  anosImplantacao << fonteSaldo.operacaoBancaria.exercicio.ano
  anosImplantacao = anosImplantacao.unique();
}

anosImplantacao = anosImplantacao.join(',')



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
  
  // Adiciona o filtros opcional de recurso, caso inseridos pelo usuario
  /*se(p_recurso) { 
p_recurso = ("" + p_recurso).expressao(~/[\[\]]/).substituirPor("");
criterioRecursos += " and numero in ($p_recurso)"; 
}
imprimir criterioRecursos;*/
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
percorrer(entidades.busca(campos: camposEntidade)){ entidadeFonte ->
  idCorrente = entidadeFonte.id
  
  se(achouEntidade=="true"){
    parar(); 
  }senao{
    fonteCSV = Dados.contabilidade.v1.fonteDadosBalancoPatrimonialAnoAnterior;
    camposFonteCSV = "entidade,exercicio";
    percorrer(fonteCSV.busca(parametros: [entidadeId: idCorrente,exercicio: p_exercicioAnt],campos:camposFonteCSV)){ entidadeCSV->
      entidadeConsolidado = idCorrente;
      achouEntidade = "true";    
      parar()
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
    
    
    // MAPA PARA OS RECURSOS
    se (mascaraAnoAnt.subTexto(0,2) in ["01","02","03","06"] && quadroRecurso == "I"){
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
    se (mascaraAnoAnt.subTexto(0,2) in ["01","02","03","06"] && quadroRecurso  == "D"){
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
criterioFonte = "exercicio.ano = $p_exercicio and mes >= $p_periodo_inicial and mes <= $p_periodo_final";
ordenabReceita = "mes asc, receita.natureza.numero asc"

se(p_entidadeId){
  p_entidadeId = (""+p_entidadeId).expressao(~/[\[\]]/).substituirPor("");  
  criterioFonte += " and entidade.id in ($p_entidadeId)";
}

percorrer(bReceitas.busca(campos:campoFonte,criterio:criterioFonte,ordenacao:ordenacaoFonte)){bReceitas ->  
  
  //Correntes
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["1","7"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["1"] )){
    wReceitaCcorrente = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorReceitaCorrente = valorReceitaCorrente + wReceitaCcorrente;
  }        
  
  //Impostos, Taxas e Contribuições de Melhoria
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["11","71"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["11"] )){
    wReceitaImpostosTaxasContribMelhoria = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorReceitaImpostosTaxasContribMelhoria = valorReceitaImpostosTaxasContribMelhoria + wReceitaImpostosTaxasContribMelhoria;
  }
  
  //Contribuições
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["12","72"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["12"] )){
    wReceitaContribuicoes = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorReceitaContribuicoes = valorReceitaContribuicoes + wReceitaContribuicoes;
  }      
  //Receita Patrimonial
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["13","73"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["13"] )){
    wReceitaPatrimonial = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorReceitaPatrimonial = valorReceitaPatrimonial + wReceitaPatrimonial;
  }
  
  //Receita Agropecuária
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["14","74"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["14"] )){
    wReceitaAgropecuaria = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorReceitaAgropecuaria = valorReceitaAgropecuaria + wReceitaAgropecuaria;
  }      
  //Receita Industrial
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["15","75"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["15"] )){
    wReceitaIndustrial = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorIndustrial = valorIndustrial + wReceitaIndustrial;
  }      
  
  //Receita de Serviços
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["16","76"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["16"] )){
    wReceitaServicos = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorReceitaServicos = valorReceitaServicos + wReceitaServicos;
  }
  
  //Transferências Correntes
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["17","77"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["17"] )){
    wReceitaTransferenciasCorrentes = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorReceitaTransferenciasCorrentes = valorReceitaTransferenciasCorrentes + wReceitaTransferenciasCorrentes;
  }
  
  //Outras Receitas Correntes
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["19","79"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["19"] )){
    wOutrasReceitas = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorOutrasReceitas = valorOutrasReceitas + wOutrasReceitas;
  }    
  
  //Capital
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["2","8"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["2"] )){
    wReceitaCapital = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorReceitaCapital = valorReceitaCapital + wReceitaCapital;
  }
  //Operações de Crédito
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["21","81"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["21"] )){
    wOperacoesDeCreditos = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorOperacoesDeCreditos = valorOperacoesDeCreditos + wOperacoesDeCreditos;
  }      
  
  //Alienação de Bens
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["22","82"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["22"] )){
    wAlienacaoDeBens = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorAlienacaoDeBens = valorAlienacaoDeBens + wAlienacaoDeBens;
  }  
  
  //Amortização de Empréstimos  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["23","83"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["23"] )){
    wAmortizacaoDeemprestimos = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorAmortizacaoDeemprestimos = valorAmortizacaoDeemprestimos + wAmortizacaoDeemprestimos;
  }
  
  //Transferências de Capital
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["24","84"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["24"] )){
    wTransferenciasDeCapital = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorTransferenciasDeCapital = valorTransferenciasDeCapital + wTransferenciasDeCapital;
  }
  //Outras Receitas de Capital
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["29","89"] ) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["29"] )){
    wOutrasReceitasDeCapital = Numeros.arredonda(bReceitas.valorRealizado,2);
    valorOutrasReceitasDeCapital = valorOutrasReceitasDeCapital + wOutrasReceitasDeCapital;
  }
  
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

//imprimir "RECEITAS CORRENTE>> " + listaReceitasCorrentes;
//imprimir "RECEITAS CAPITAL>> " + listaReceitasCapital;

/*SOMATÓRIO TOTAL*/
valorTitulosReceitas = valorReceitaCorrente + valorReceitaCapital + valorReceitaExtra + valorTransfRecebidaCredito;
valorTitulosDespesas = valorDespesas + valorDespesaExtra + valorTransfConcedidaDebito;

/*calcular saldo anterior*/
Disponibilidade = Dados.contabilidade.v1.balanceteMensalDisponibilidade;
camposDisponibilidade = "dinheiro,tipoConta,valorArrecadacaoOrcamentaria,valorArrecadacaoExtraorcamentaria,valorDevolucaoReceita,valorDespesaExtra,valorRetido,valorBaixado,valorTransferenciaBancaria,valorAplicacaoBancaria,valorResgateAplicacaoBancaria,valorDepositoBancario,valorSaqueBancario,valorAjusteBancario,contaBancariaEntidade.conta(id,numero,digito),mes";
criterioDisponibilidade =  "exercicio.ano = $p_exercicio and mes < $p_periodo_inicial";

se(p_entidadeId){
  p_entidadeId = (""+p_entidadeId).expressao(~/[\[\]]/).substituirPor("");  
  criterioDisponibilidade += " and entidade.id in ($p_entidadeId)";
}

//imprimir "CRITERIO DISPONIBILIDADE >> " + criterioDisponibilidade;

percorrer(Disponibilidade.busca(campos:camposDisponibilidade,criterio:criterioDisponibilidade)){  disp ->  
  if (disp.dinheiro == false && disp.contaBancariaEntidade.conta.id > 0){
    if (disp.tipoConta != "POUPANCA"){
      saldoAnteriorContaCorrenteMesAnterior = saldoAnteriorContaCorrenteMesAnterior+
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
    }else{
      if (disp.tipoConta == "POUPANCA"){
        saldoAnteriorPoupancaMesAnterior = saldoAnteriorPoupancaMesAnterior+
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
  }else{      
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

/*RECEITAS EXTRAS */
camposDisponibilidade = "dinheiro,tipoConta,valorArrecadacaoOrcamentaria,valorArrecadacaoExtraorcamentaria,valorDevolucaoReceita,valorDespesaExtra,valorRetido,valorBaixado,valorTransferenciaBancaria,valorAplicacaoBancaria,valorResgateAplicacaoBancaria,valorDepositoBancario,valorSaqueBancario,valorAjusteBancario,contaBancariaEntidade.conta(id,numero,digito),mes,";
camposDisponibilidade += "receitaExtraExercicio.receitaExtra(id,descricao,tipo),retencaoExercicio.retencao(id,descricao,tipo),receita.id"
//criterioDisponibilidade =  "exercicio.ano = $p_exercicio and mes >= $p_periodo_inicial and mes <= $p_periodo_final";
criterioDisponibilidade =  "exercicio.ano = $p_exercicio";
se(p_entidadeId){
  p_entidadeId = (""+p_entidadeId).expressao(~/[\[\]]/).substituirPor("");  
  criterioDisponibilidade += " and entidade.id in ($p_entidadeId)";
}

//imprimir "CRITERIO DISPONIBILIDADE >> " + criterioDisponibilidade;
for(newMes in Integer.valueOf(String.valueOf(p_periodo_inicial))..Integer.valueOf(String.valueOf(p_periodo_final))){
  newCriterio = criterioDisponibilidade.concat(" and mes = $newMes")
  Disponibilidade = Dados.contabilidade.v1.balanceteMensalDisponibilidade;
  percorrer(Disponibilidade.busca(campos:camposDisponibilidade,criterio:newCriterio)){  disp ->  
    //SALDOS DAS MOVIMENTAÇÔES NO PERÍODO
    if (disp.dinheiro == false && disp.contaBancariaEntidade.conta.id > 0){
      if (disp.tipoConta != "POUPANCA"){
        saldoAtualContaCorrente = saldoAtualContaCorrente+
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
      }else{
        if (disp.tipoConta == "POUPANCA"){
          saldoAtualPoupanca = saldoAtualPoupanca+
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
    }else{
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
    
    
    if (disp.receitaExtraExercicio.receitaExtra.tipo != "TRANSFERENCIA_FINANCEIRA" &&
        disp.receitaExtraExercicio.receitaExtra.tipo != "TRANSFERENCIA_DUODECIMO"){
      valorArrecExtra = valorArrecExtra + disp.valorArrecadacaoExtraorcamentaria;
      valorDepositosDespesa = valorDepositosDespesa + disp.valorDespesaExtra;    
      
      if (p_listaClassif == "S"){
        /*Receita Extra*/    
        chaveReceitaExtra = [chave: disp.receitaExtraExercicio.receitaExtra.id]
        
        if(disp.receitaExtraExercicio.receitaExtra.id > 0){  
          if(mapaReceitaExtra[chaveReceitaExtra]){
            mapaReceitaExtra[chaveReceitaExtra] << [
              valorReceitaExtra : mapaReceitaExtra[chaveReceitaExtra].valorReceitaExtra + Numeros.arredonda(disp.valorArrecadacaoExtraorcamentaria,2),
            ];          
          }else{
            mapaReceitaExtra[chaveReceitaExtra] =[
              nomeReceitaExtra : disp.receitaExtraExercicio.receitaExtra.descricao,
              valorReceitaExtra : Numeros.arredonda(disp.valorArrecadacaoExtraorcamentaria,2),
              nomeRetencoes: "",
              valorRetencoes: 0
            ]
          }
        }     
        
        /*Lista de Retenções*/    
        chaveReceitaExtra = [chave: disp.retencaoExercicio.retencao.id]
        
        if(disp.retencaoExercicio.retencao.id > 0 && !disp.receita.id){  
          if(mapaReceitaExtra[chaveReceitaExtra]){
            mapaReceitaExtra[chaveReceitaExtra] << [
              valorRetencoes : mapaReceitaExtra[chaveReceitaExtra].valorRetencoes + Numeros.arredonda(disp.valorRetido,2),
            ];
            
          }else{
            mapaReceitaExtra[chaveReceitaExtra] =[
              nomeRetencoes : disp.retencaoExercicio.retencao.descricao,
              valorRetencoes : Numeros.arredonda(disp.valorRetido,2),
              nomeReceitaExtra : "",
              valorReceitaExtra: 0
            ]
          }
        }  
        
        /*Despesa Extra*/    
        chaveDespesaExtra = [chave: disp.receitaExtraExercicio.receitaExtra.id]
        
        if(disp.receitaExtraExercicio.receitaExtra.id > 0){  
          if(mapaDespesaExtra[chaveDespesaExtra]){
            mapaDespesaExtra[chaveDespesaExtra] << [
              valorDespesaExtra : mapaDespesaExtra[chaveDespesaExtra].valorDespesaExtra + Numeros.arredonda(disp.valorDespesaExtra,2),
            ];
            
          }else{
            mapaDespesaExtra[chaveDespesaExtra] =[
              nomeDespesaExtra : disp.receitaExtraExercicio.receitaExtra.descricao,
              valorDespesaExtra : Numeros.arredonda(disp.valorDespesaExtra,2),
              nomeRetencoes: "",
              valorRetencoes: 0
            ]
          }
        }     
        
        /*Lista de Retenções*/    
        chaveDespesaExtra = [chave: disp.retencaoExercicio.retencao.id]
        
        if(disp.retencaoExercicio.retencao.id > 0){  
          if(mapaDespesaExtra[chaveDespesaExtra]){
            mapaDespesaExtra[chaveDespesaExtra] << [
              valorRetencoes : mapaDespesaExtra[chaveDespesaExtra].valorRetencoes + Numeros.arredonda(disp.valorDespesaExtra,2),
            ];
            
          }else{
            mapaDespesaExtra[chaveDespesaExtra] =[
              nomeRetencoes : disp.retencaoExercicio.retencao.descricao,
              valorRetencoes : Numeros.arredonda(disp.valorDespesaExtra,2),
              nomeDespesaExtra : "",
              valorDespesaExtra: 0
            ]
          }
        } 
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
            valorTransfRecebidaLista : mapaTransRecebida[chaveTransRecebida].valorTransfRecebidaLista + Numeros.arredonda(disp.valorArrecadacaoExtraorcamentaria,2),
          ];          
        }else{
          mapaTransRecebida[chaveTransRecebida] =[
            nomeTransRecebidaLista : disp.receitaExtraExercicio.receitaExtra.descricao,
            valorTransfRecebidaLista : Numeros.arredonda(disp.valorArrecadacaoExtraorcamentaria,2)
          ]
        }
        
        chaveTransConcedida = [chave: disp.receitaExtraExercicio.receitaExtra.descricao]
        
        if(mapaTransConcedida[chaveTransConcedida]){
          mapaTransConcedida[chaveTransConcedida] << [
            valorTransfConcedidaLista : mapaTransConcedida[chaveTransConcedida].valorTransfConcedidaLista + Numeros.arredonda(disp.valorDespesaExtra,2),
          ];          
        }else{
          mapaTransConcedida[chaveTransConcedida] =[
            nomeTransConcedidaLista : disp.receitaExtraExercicio.receitaExtra.descricao,
            valorTransfConcedidaLista : Numeros.arredonda(disp.valorDespesaExtra,2)
          ]
        }
      }
    }
    
    if (!disp.receita.id){
      valorRetido = valorRetido + disp.valorRetido;
    }
    valorAjustesBancarios = valorAjustesBancarios + disp.valorAjusteBancario;   
  }
}
listaReceitaExtra = [];
listaRetencoesReceita = [];

mapaReceitaExtra.each{ a, b ->  
  se(b.valorReceitaExtra != 0){
    listaReceitaExtra << [
      nomeReceitaExtra : b.nomeReceitaExtra,
      valorReceitaExtra : b.valorReceitaExtra      
    ] 
  }
  se(b.valorRetencoes !=0){
    listaRetencoesReceita << [
      nomeRetencoes: b.nomeRetencoes,
      valorRetencoes: b.valorRetencoes
    ]
  }  
}  

listaDespesaExtra = [];
listaRetencoesDespesa = [];

mapaDespesaExtra.each{ a, b ->  
  //imprimir "$a >> $b"
  se(b.valorDespesaExtra != 0){
    listaDespesaExtra << [
      nomeDespesaExtra : b.nomeDespesaExtra,
      valorDespesaExtra : b.valorDespesaExtra
    ] 
  }
  se(b.valorRetencoes !=0){
    listaRetencoesDespesa << [
      nomeRetencoes: b.nomeRetencoes,
      valorRetencoes: b.valorRetencoes      
    ];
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

valorDepositos = valorArrecExtra + valorRetido; 

se (valorAjustesBancarios > 0){
  valorAjustesBancariosReceita = valorAjustesBancarios;
}senao{
  valorAjustesBancariosDespesa = valorAjustesBancarios*-1;
}

/*DESPESAS*/

camposBalDesp = "entidade.id,exercicio.ano,tipoRegistro,mes,empenho.natureza.numero,empenho.despesa.subfuncao,valorPrevisto,valorAlteracao,valorEmpenhado,valorLiquidado,valorPago,";
camposBalDesp += "despesa.natureza.numero,despesa(funcao(numero,descricao)),recurso(numero,id,descricao,tipo),naturezaNivel2(numero,nivel,descricao),"
camposBalDesp += "naturezaNivel1(numero,nivel,descricao),naturezaNivel3(numero,nivel,descricao),recurso.configuracao.emUso";
ordenacaoBalDesp = "despesa.natureza.numero asc";

//criterioBalDesp = "tipoRegistro = 'EXECUCAO' and exercicio.ano = $p_exercicio and mes >= $p_periodo_inicial and mes <= $p_periodo_final and (despesa.natureza.numero like '3%' or despesa.natureza.numero like '4%' or despesa.natureza.numero like '9%')";
criterioBalDesp = "tipoRegistro = 'EXECUCAO' and exercicio.ano = $p_exercicio and (despesa.natureza.numero like '3%' or despesa.natureza.numero like '4%' or despesa.natureza.numero like '9%')"
se(p_entidadeId){
  p_entidadeId = (""+p_entidadeId).expressao(~/[\[\]]/).substituirPor("");  
  criterioBalDesp += " and entidade.id in ($p_entidadeId)";
}

// @CON-25348 - Retirada condição para descartar as receitas INTRA
/*se ((p_consolidado =='S') || ((p_consolidado =='N') && (p_entidadeId == nulo))) {
 criterioBalDesp += " and despesa.natureza.numero not like '__91%'"
}*/    

/*se(p_consolidado == "N"){
  criterioBalDesp += " and despesa.natureza.numero not like '__91%'"
} */   

mapaBalanceteDespesa = [:];
listaDespesas = [];
for(newMes in Integer.valueOf(String.valueOf(p_periodo_inicial))..Integer.valueOf(String.valueOf(p_periodo_final))){
  newCriterio = criterioBalDesp.concat(" and mes = $newMes")
  movimentacaoValDesp = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
  percorrer(movimentacaoValDesp.busca(campos:camposBalDesp,criterio:newCriterio,ordenacao:ordenacaoBalDesp)){  balanceteDespesa ->    
    
    entidadeDespesa = balanceteDespesa.entidade.id;
    numNatureza3 = balanceteDespesa.naturezaNivel3.numero;
    mes           = balanceteDespesa.mes;    
    nivelDespesa  = balanceteDespesa.despesa.natureza.nivel;
    valorEmpenhado  = balanceteDespesa.valorEmpenhado;
    valorLiquidado  = balanceteDespesa.valorLiquidado;
    valorPago       = balanceteDespesa.valorPago;
    recursoEmUso = balanceteDespesa.recurso.configuracao.emUso;
    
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
        numeroRecurso: balanceteDespesa.recurso.numero
      ];    
      
      se(mapaRecursosDispendios[chaveRecursoDispendios]){
        mapaRecursosDispendios[chaveRecursoDispendios] << [
          valorDespesasRecurso: mapaRecursosDispendios[chaveRecursoDispendios].valorDespesasRecurso + wDespesas 
        ]
      }senao{
        mapaRecursosDispendios[chaveRecursoDispendios] = [
          tipoRecurso: balanceteDespesa.recurso.tipo,
          numeroRecurso: balanceteDespesa.recurso.numero,
          descricaoRecurso: balanceteDespesa.recurso.descricao,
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

totalvalorDespesasOrcamentarias = valorDespesasCorrentes + valorDespesasCapital;
restosNãoProcessados = valorDespesasEmpenhadas - valorDespesasLiquidadas;
restosProcessados = valorDespesasLiquidadas - valorDespesasPagas;

mapaRecursosDispendios.each{a , b ->
  se ((b.valorDespesasRecurso != 0 || b.valorDespesasRecursoAnt != 0) && b.quadroRecurso == "D"){
    se(b.tipoRecurso == "ORDINARIO"){        
      valorTotalDespesaOrdinaria = valorTotalDespesaOrdinaria + b.valorDespesasRecurso;        
      valorTotalDespesaOrdinariaAnt = valorTotalDespesaOrdinariaAnt + b.valorDespesasRecursoAnt;
      listaDispendiosRecursosOrdinarios << [
        tipoRecurso: b.tipoRecurso,
        numeroRecurso: a.numeroRecurso,
        descricaoRecurso: b.descricaoRecurso,
        valorDespesasRecurso: b.valorDespesasRecurso, 
        valorDespesasRecursoAnt: b.valorDespesasRecursoAnt
      ]        
    }      
    se(b.tipoRecurso == "VINCULADO"){        
      valorTotalDespesaVinculada = valorTotalDespesaVinculada + b.valorDespesasRecurso;        
      valorTotalDespesaVinculadaAnt = valorTotalDespesaVinculadaAnt + b.valorDespesasRecursoAnt; 
      listaDispendiosRecursosVinculados << [
        tipoRecurso: b.tipoRecurso,
        numeroRecurso: a.numeroRecurso,
        descricaoRecurso: b.descricaoRecurso,
        valorDespesasRecurso: b.valorDespesasRecurso, 
        valorDespesasRecursoAnt: b.valorDespesasRecursoAnt
      ]
    }
  }
  totalGeralDespesaOrcamentaria = totalGeralDespesaOrcamentaria + b.valorDespesasRecurso;
  totalGeralDespesaOrcamentariaAnt = totalGeralDespesaOrcamentariaAnt + b.valorDespesasRecursoAnt;
}
mapaRecursos.each{a , b ->
  
  se ((b.valorReceitaRecurso != 0 || b.valorReceitaRecursoAnt != 0) && b.quadroRecurso == "I"){
    se(b.tipoRecurso == "ORDINARIO"){    
      valorTotalOrdinaria = valorTotalOrdinaria + b.valorReceitaRecurso;
      valorTotalOrdinariaAnt = valorTotalOrdinariaAnt + b.valorReceitaRecursoAnt;      
      listaIngressosRecursosOrdinarios << [
        tipoRecurso: b.tipoRecurso,
        numeroRecurso: a.numeroRecurso,
        descricaoRecurso: b.descricaoRecurso,
        valorReceitaRecurso: b.valorReceitaRecurso,
        valorReceitaRecursoAnt: b.valorReceitaRecursoAnt
      ]    
    }  
    se(b.tipoRecurso == "VINCULADO"){
      valorTotalVinculada = valorTotalVinculada + b.valorReceitaRecurso;
      valorTotalVinculadaAnt = valorTotalVinculadaAnt + b.valorReceitaRecursoAnt;      
      listaIngressosRecursosVinculados << [
        tipoRecurso: b.tipoRecurso,
        numeroRecurso: a.numeroRecurso,
        descricaoRecurso: b.descricaoRecurso,
        valorReceitaRecurso: b.valorReceitaRecurso,
        valorReceitaRecursoAnt: b.valorReceitaRecursoAnt
      ]
    }    
  }
  totalGeralReceitas = totalGeralReceitas + b.valorReceitaRecurso;
  totalGeralReceitasAnt = totalGeralReceitasAnt + b.valorReceitaRecursoAnt;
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

/*MOVIMENTAÇAO DO EMPENHO*/
// PERCORRER FONTE DE DADOS DE EMPENHOS PARA BUSCAR OS RESTOS A PAGAR DO EXERCICIO
camposEmpenho  = "exercicio.ano,entidade.id,entidade.nome,tipoRegistro,dataMovimentacao,";
camposEmpenho += "valorPagoRestosPagarNaoProcessados,valorPagoAnuladoRestosPagarNaoProcessados,";
camposEmpenho += "valorPagoRestosPagarProcessados,valorPagoAnuladoRestosPagarProcessados";

se (p_periodo_final == 1 || p_periodo_final == 3 || p_periodo_final == 5 || p_periodo_final == 7 || p_periodo_final == 8 || 
    p_periodo_final == 10 ||   p_periodo_final == 12){
  dia = 31;
  
}
se(p_periodo_final == 4 || p_periodo_final == 6 || p_periodo_final == 9 || p_periodo_final == 11){
  dia = 30;
  
}
se(p_periodo_final == 2){
  data = Datas.data(p_exercicio,3,1);
  data = data.removeDias(1);
  dia = Datas.dia(data);
}

se(p_periodo_final < 10){
  p_periodo_final = "0$p_periodo_final"
}

se(p_periodo_inicial < 10){
  p_periodo_inicial = "0$p_periodo_inicial"
}

dataCriterioInicial = "$p_exercicio-$p_periodo_inicial-01";
dataCriterioFinal = "$p_exercicio-$p_periodo_final-$dia";

criterioEmpenho = "tipoRegistro = 'RESTO' and exercicio.ano = $p_exercicio and dataMovimentacao >= $dataCriterioInicial and dataMovimentacao <= $dataCriterioFinal";

se(p_entidadeId){
  p_entidadeId = (""+p_entidadeId).expressao(~/[\[\]]/).substituirPor("");  
  criterioEmpenho += " and entidade.id in ($p_entidadeId)";
}

empenhosRestos = Dados.contabilidade.v1.movimentacaoContabilEmpenho.busca(campos: camposEmpenho , criterio: criterioEmpenho);

percorrer(empenhosRestos){restoPagar -> 
  
  // Restos NÃO Processados Pagos
  pagosNaoProcessados = pagosNaoProcessados + (Numeros.arredonda(restoPagar.valorPagoRestosPagarNaoProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarNaoProcessados,2));  
  
  // Restos Processados Pagos  
  pagosProcessados = pagosProcessados + (Numeros.arredonda(restoPagar.valorPagoRestosPagarProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarProcessados,2));
}

//SALDOS INICIAIS BANCARIOS (CADASTRO)

saldoCorrenteInicial = 0.0;
saldoPoupancaInicial = 0.0;

criterioSaldos = "operacaoBancaria.exercicio.ano = $p_exercicio";
imprimir "CRITERIO SALDOS CADASTRO >> " + criterioSaldos;

se(p_entidadeId){
  p_entidadeId = (""+p_entidadeId).expressao(~/[\[\]]/).substituirPor("");  
  criterioSaldos += " and operacaoBancaria.entidade.id in ($p_entidadeId)";
}

camposSaldos = "operacaoBancaria(data,tipo,valor,finalidade,tipoPositivoNegativo,tipoConta)"

saldos = Dados.contabilidade.v1.operacoesBancarias.saldosIniciaisBancarios.busca(campos: camposSaldos, criterio: criterioSaldos );

percorrer(saldos){ saldo ->    
  if (saldo.operacaoBancaria.tipoConta != "POUPANCA"){
    saldoCorrenteInicial = saldoCorrenteInicial + saldo.operacaoBancaria.valor;
  }else{
    saldoPoupancaInicial=  saldoPoupancaInicial + saldo.operacaoBancaria.valor;
  }
}

//SALDOS BANCARIOS DINHEIRO
se (p_periodo_final == 1 || p_periodo_final == 3 || p_periodo_final == 5 || p_periodo_final == 7 || p_periodo_final == 8 || 
    p_periodo_final == 10 ||   p_periodo_final == 12){
  dia = 31;
  
}
se(p_periodo_final == 4 || p_periodo_final == 6 || p_periodo_final == 9 || p_periodo_final == 11){
  dia = 30;  
}
se(p_periodo_final == 2){
  data = Datas.data(p_exercicio,3,1);
  data = data.removeDias(1);
  dia = Datas.dia(data);
}

se(p_periodo_final < 10){
  p_periodo_final = "$p_periodo_final"
}

se(p_periodo_inicial < 10){
  p_periodo_inicial = "$p_periodo_inicial"
}

saldoAnteriorCaixa = 0.0;
percorrer(listaEntidades){itemEntidade ->

exercicioImplantacao = mapImplantacao[itemEntidade]?.anoImpantacao?:p_exercicio; // se não tiver exercicio de implantação pega o exercicio do parametro

exercAnt = p_exercicio-1;
dataInicialSaldo = "$exercicioImplantacao-$p_periodo_inicial-01";

camposSaldoDinheiro = "id,data,valor,finalidade,tipoPositivoNegativo";
criterioSaldoDinheiro = "exercicio.ano = $exercicioImplantacao and entidade.id in ($itemEntidade)"

/*se(p_entidadeId){
  p_entidadeId = (""+p_entidadeId).expressao(~/[\[\]]/).substituirPor("");  
  criterioSaldoDinheiro += " and entidade.id in ($p_entidadeId)";
}*/

saldoBancarioDinheiro = Dados.contabilidade.v1.saldoInicialEmDinheiro.busca(campos:camposSaldoDinheiro, criterio: criterioSaldoDinheiro);

percorrer(saldoBancarioDinheiro){ saldo ->   
    saldoAnteriorCaixa = saldoAnteriorCaixa + saldo.valor;     
 }
}

//SALDOS ANTERIORES
if ("$p_periodo_inicial" == "01" && exercicioImplantacao == p_exercicio){
  saldoAnteriorCaixa = saldoAnteriorCaixa;
  saldoAnteriorContaCorrente = saldoCorrenteInicial;
  saldoAnteriorPoupanca = saldoPoupancaInicial;
}else{
  saldoAnteriorCaixa = saldoAtualCaixa + saldoAnteriorCaixa;
  saldoAnteriorContaCorrente =  saldoAnteriorContaCorrenteMesAnterior + saldoCorrenteInicial;
  saldoAnteriorPoupanca = saldoAnteriorPoupancaMesAnterior + saldoPoupancaInicial;
}

//SALDOS ATUAIS
saldoAtualCaixa = saldoAtualCaixa + saldoAnteriorCaixa;
saldoAtualContaCorrente = saldoAtualContaCorrente + saldoAnteriorContaCorrente;
saldoAtualPoupanca = saldoAtualPoupanca + saldoAnteriorPoupanca;  

//SOMATORIO DO RELATÓRIO
totalReceitasOrcamentarias = valorReceitaCorrente+valorReceitaCapital;

if(p_liquidada == "E"){
  totalExtraIngressos = restosNãoProcessados + restosProcessados + valorDepositos + valorAjustesBancariosReceita;
  totalExtraIngressosAnt = restosNãoProcessadosAnt + restosProcessadosAnt + valorDepositosIngressosAnt + valorAjustesBancariosIngressosAnt;
  totalExtraDispendios = pagosNaoProcessados + pagosProcessados + valorDepositosDespesa + valorAjustesBancariosDespesa;
  totalExtraDispendiosAnt = pagosNaoProcessadosAnt + pagosProcessadosAnt + valorDepositosDispendiosAnt + valorAjustesBancariosDispendiosAnt;
}else{
  if (p_liquidada == "L"){
    totalExtraIngressos = restosProcessados + valorDepositos + valorAjustesBancariosReceita;
    totalExtraIngressosAnt = restosProcessadosAnt + valorDepositosIngressosAnt + valorAjustesBancariosIngressosAnt;
    totalExtraDispendios = pagosNaoProcessados + pagosProcessados + valorDepositosDespesa + valorAjustesBancariosDespesa;
    totalExtraDispendiosAnt = pagosNaoProcessadosAnt + + pagosProcessadosAnt + valorDepositosDispendiosAnt + valorAjustesBancariosDispendiosAnt;
  }else{
    if (p_liquidada == "P"){
      totalExtraIngressos =  valorDepositos + valorAjustesBancariosReceita;
      totalExtraIngressosAnt = valorDepositosIngressosAnt + valorAjustesBancariosIngressosAnt;
      totalExtraDispendios = pagosNaoProcessados + pagosProcessados + valorDepositosDespesa + valorAjustesBancariosDespesa;
      totalExtraDispendiosAnt = pagosNaoProcessadosAnt + pagosProcessadosAnt + valorDepositosDispendiosAnt + valorAjustesBancariosDispendiosAnt;    
    }
  }
}  
  
totalSaldosAnteriores = saldoAnteriorCaixa + saldoAnteriorContaCorrente + saldoAnteriorPoupanca;
totalSaldosAnterioresAnt = saldoAnteriorCaixaAnt + saldoAnteriorContaCorrenteAnt + saldoAnterioPoupancasAnt;
totalSaldosAtuais = saldoAtualCaixa + saldoAtualContaCorrente + saldoAtualPoupanca;
totalSaldosAtuaisAnt =  saldoAtualCaixaAnt + saldoAtualContaCorrenteAnt + saldoAtualPoupancasAnt;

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

/*FONTE DOS ASSINANTES*/
assinantes = Dados.contabilidade.v1.assinatura ;
camposAssinantes = "assinante.nome,assinante.cpfFormatado,assinante.funcao,assinante.complemento,ordem";

se (p_assinantes != nulo){
  criterioAssinantes = "grupoConfiguracaoAssinatura.id = $p_assinantes";
}senao{
  criterioAssinantes = "grupoConfiguracaoAssinatura.id = 0";
}

nomeAssinante1 = "";
funcaoAssinante1 = "";
nomeAssinante2 = "";
funcaoAssinante2 = "";
nomeAssinante3 = "";
funcaoAssinante3 = "";
nomeAssinante4 = "";
funcaoAssinante4 = "";
nomeAssinante5 = "";
funcaoAssinante5 = "";

percorrer(assinantes.busca(campos: camposAssinantes,criterio:criterioAssinantes,ordenacao:"assinante.ordem asc")){ assinatura -> 
  
  se(assinatura.ordem == 1){
    nomeAssinante1 = assinatura.assinante.nome;
    funcaoAssinante1 = assinatura.assinante.funcao;
    continuar();
  }
  se(assinatura.ordem == 2){
    nomeAssinante2 = assinatura.assinante?.nome;
    funcaoAssinante2 = assinatura.assinante?.funcao;
    continuar();
  }
  se(assinatura.ordem == 3){
    nomeAssinante3 = assinatura.assinante?.nome;
    funcaoAssinante3 = assinatura.assinante?.funcao;
    continuar();
  }
  se(assinatura.ordem == 4){
    nomeAssinante4 = assinatura.assinante?.nome;
    funcaoAssinante4 = assinatura.assinante?.funcao;
    continuar();
  }
}

//INSERINDO DADOS NO RELATÓRIO
fonte.inserirLinha([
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
  totalGeralReceitasAnt:totalGeralReceitasAnt,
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
  mesInicio: "" + p_periodo_inicial,
  mesFim: "" + p_periodo_final,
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
  nomeAssinante1 : nomeAssinante1,
  funcaoAssinante1 :funcaoAssinante1,
  nomeAssinante2 :nomeAssinante2,
  funcaoAssinante2 :funcaoAssinante2,
  nomeAssinante3 :nomeAssinante3,
  funcaoAssinante3 :funcaoAssinante3,
  nomeAssinante4 : nomeAssinante4,
  funcaoAssinante4 : funcaoAssinante4
]); 

retornar fonte;
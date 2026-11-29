componenteAnexo14 = importar ("util_balanco_orcamentario_financeiro");
def utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  numeroLei : Esquema.caracter,
  dataLei   : Esquema.data,
  dataLeiMesExtenso : Esquema.caracter,
  
  creditosAdicionais : Esquema.objeto([
    despesaFixada      : Esquema.numero,
    creditoSuplementar : Esquema.numero,
    creditoSuplementarQtd : Esquema.numero,
    creditosEspeciais  : Esquema.numero,
    creditosEspeciaisQtd  : Esquema.numero,
    totalCreditos      : Esquema.numero,
    despesaReducoes    : Esquema.numero,
    despesaAutorizada  : Esquema.numero,
    reducoes           : Esquema.numero,
    despesaAMaior      : Esquema.numero,
    total              : Esquema.numero
  ]),
  
  analiseReceita : Esquema.objeto([
    descricao       : Esquema.caracter,
    valorOrcado     : Esquema.numero,
    valorArrecadado : Esquema.numero
  ]),
  
  receitaValorTotalOrcado     : Esquema.numero,
  receitaValorTotalArrecadado : Esquema.numero,
  
  receitasUltimos3Exercicios : Esquema.objeto([
    propriasAtual : Esquema.numero,
    propriasAnt1  : Esquema.numero,
    propriasAnt2  : Esquema.numero,
    propriasAnt3  : Esquema.numero,
    transferenciasAtual : Esquema.numero,
    transferenciasAnt1  : Esquema.numero,
    transferenciasAnt2  : Esquema.numero,
    transferenciasAnt3  : Esquema.numero,
    deCapitalAtual : Esquema.numero,
    deCapitalAnt1  : Esquema.numero,
    deCapitalAnt2  : Esquema.numero,
    deCapitalAnt3  : Esquema.numero,
    totalAtual : Esquema.numero,
    totalAnt1  : Esquema.numero,
    totalAnt2  : Esquema.numero,
    totalAnt3  : Esquema.numero
  ]),
  
  percentualTransferenciasAtual : Esquema.numero,
  
  analiseDespesa : Esquema.objeto([
    descricao       : Esquema.caracter,
    valorAutorizada : Esquema.numero,
    valorRealizada  : Esquema.numero
  ]),
  
  despesaValorTotalAutorizada : Esquema.numero,
  despesaValorTotalRealizada  : Esquema.numero,
  
  despesaValorOutrasDespesasCorrentes : Esquema.numero,
  despesaPercentualOutrasDespesasCorrentes : Esquema.numero,
  
  despesasRealizadas : Esquema.objeto([
    desesasCorrentesAtual : Esquema.numero,
    desesasCorrentesAnt1  : Esquema.numero,
    desesasCorrentesAnt2  : Esquema.numero,
    desesasCorrentesAnt3  : Esquema.numero,
    desesasCapitalAtual : Esquema.numero,
    desesasCapitalAnt1  : Esquema.numero,
    desesasCapitalAnt2  : Esquema.numero,
    desesasCapitalAnt3  : Esquema.numero,
    totalAtual : Esquema.numero,
    totalAnt1  : Esquema.numero,
    totalAnt2  : Esquema.numero,
    totalAnt3  : Esquema.numero
  ]),
  
  despesaAutorizada : Esquema.objeto([
    creditosOrcamentarios : Esquema.numero,
    creditosSuplementares : Esquema.numero,
    creditosEspeciais     : Esquema.numero,
    reducoes              : Esquema.numero,
    total                 : Esquema.numero
  ]),
  
  despesaRealizada : Esquema.objeto([
    orcamentaria  : Esquema.numero,
    despesaAMenor : Esquema.numero
  ]),
  
  receitaArrecadada : Esquema.objeto([
    receitaPrevista : Esquema.numero,
    receitaAMenor   : Esquema.numero
  ]),
  
  saldosInicioExercicio : Esquema.numero,
  
  receitaOrcamentaria : Esquema.objeto([
    receita        : Esquema.numero,
    transferencias : Esquema.numero
  ]),
  
  receitaExtraOrcamentaria : Esquema.objeto([
    depositosRestituiveis         : Esquema.numero,
    inscricaoRestosNaoProcessados : Esquema.numero,
    inscricaoRestosProcessados    : Esquema.numero,
    ajustesFinanceiros            : Esquema.numero
  ]),
  
  totalReceitas : Esquema.numero,
  
  despesaOrcamentaria : Esquema.objeto([
    despesa        : Esquema.numero,
    transferencias : Esquema.numero
  ]),
  
  despesaExtraOrcamentaria : Esquema.objeto([
    depositosRestituiveis     : Esquema.numero,
    restosNaoProcessadosPagos : Esquema.numero,
    restosProcessadosPagos    : Esquema.numero,
    ajustesFinanceiros        : Esquema.numero
  ]),
  
  saldoFinalAno : Esquema.numero,
  
  totalDespesas : Esquema.numero,
  
  balanPatrimAtivoCirculante : Esquema.objeto([
    mascara : Esquema.caracter,
    descricao  : Esquema.caracter,
    saldoAnoAnt : Esquema.numero,
    saldoAtual : Esquema.numero
  ]),
  balanPatrimAtivoNaoCirculante : Esquema.objeto([
    mascara : Esquema.caracter,
    descricao  : Esquema.caracter,
    saldoAnoAnt : Esquema.numero,
    saldoAtual : Esquema.numero
  ]),
  balanPatrimPassivoCirculante : Esquema.objeto([
    mascara : Esquema.caracter,
    descricao  : Esquema.caracter,
    saldoAnoAnt : Esquema.numero,
    saldoAtual : Esquema.numero
  ]),
  balanPatrimPassivoNaoCirculante : Esquema.objeto([
    mascara : Esquema.caracter,
    descricao  : Esquema.caracter,
    saldoAnoAnt : Esquema.numero,
    saldoAtual : Esquema.numero
  ]),
  balanPatrimTotalAtivo        : Esquema.numero,
  balanPatrimTotalPassivo      : Esquema.numero,
  balanPatrimLiquido           : Esquema.numero,
  balanPatrimTotal             : Esquema.numero,
  balanPatrimAtivoFinanceiro   : Esquema.numero,
  balanPatrimAtivoPermanente   : Esquema.numero,
  balanPatrimPassivoFinanceiro : Esquema.numero,
  balanPatrimPassivoPermanente : Esquema.numero,
  balanPatrimSaldoPatrimonial  : Esquema.numero,
  
  dividaFundada : Esquema.objeto([
    saldoExercicioAnterior : Esquema.numero,
    novaFormacaoDivida     : Esquema.numero,
    amorticazaoVerificadaExercicio : Esquema.numero,
    saldoExercicioSeguinte : Esquema.numero
  ]),
  
  dividaFlutuante : Esquema.objeto([
    restosAPagar         : Esquema.numero,
    servicosDividaAPagar : Esquema.numero,
    deposito             : Esquema.numero,
    debitosTesouraria    : Esquema.numero,
    total                : Esquema.numero,
    
    saldoExercicioAnterior : Esquema.numero,
    novaFormacaoDivida     : Esquema.numero,
    amortizacaoExercicio   : Esquema.numero,
    saldoExercicioAtual    : Esquema.numero
  ]),
  
  variacoesPatrimoniaisAumentativas : Esquema.objeto([
    descricao  : Esquema.caracter,
    saldoAtual : Esquema.numero
  ]),
  
  variacoesPatrimoniaisDiminutivas : Esquema.objeto([
    descricao  : Esquema.caracter,
    saldoAtual : Esquema.numero
  ]),
  
  totalVariacoesAumentativas : Esquema.numero,
  totalVariacoesDiminutivas : Esquema.numero,
  resultadoPatrimonial : Esquema.numero,
  
  notaExplicativa : Esquema.caracter,
  siaficIdentificacao : Esquema.caracter,
  
  listaAssinaturas : Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
];

fonte = Dados.dinamico.v2.novo(esquema);
fonteCreditosOrcamentarios = Dados.contabilidade.v1.creditosOrcamentarios;
fonteOrigensCreditosOrcamentariosVinculos = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
fonteBalanceteReceita = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita;
fonteBalanceteDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
balanceteDisponibilidade = Dados.contabilidade.v1.balanceteMensalDisponibilidade;
fonteSaldosDispRecursos = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;
fonteMovimentacaoDivida = Dados.contabilidade.v1.movimentacaoDivida;
fonteBalanceteRestosMensal = Dados.contabilidade.v1.balanceteRestosMensal;
fonteBalanceteMensalEmpenhos = Dados.contabilidade.v1.balanceteMensalEmpenhos;
fonteHistoricos = Dados.contabilidade.v1.loa.historicos;
//fonteBalanceteDinamicoContaCorrenteResumido = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteResumido;
fonteBalanceteDinamico = Dados.contabilidade.v1.balanceteDinamico;

//PARAMETROS
exercicio        = parametros.pExercicio.valor
consolidado      = parametros.pConsolidado.selecionado.valor
entidade  		 = parametros.pEntidade?.valor?:nulo
mes              = parametros.pMes.valor
notaExplicativa  = parametros.pNotaExplicativa?.valor?:""
numeroLei        = parametros.pNumeroLei?.valor
dataLei          = parametros.pDataLei?.valor
codigoAssinatura = parametros.assinatura?.valor?:null;

if(!numeroLei){
  dadosHistoricos = fonteHistoricos.busca(criterio: "loa.exercicio.ano = $exercicio", campos: "ato(numero, dataSancao)",ordenacao: "data desc", parametros: [primeiro: true]).each{ itemHistoricos ->
    numeroLei = itemHistoricos.ato.numero
    dataLei = itemHistoricos.ato.dataSancao
  } 
}

if (!entidade) {
  criterioEntidade = "id > 0"
} else {
  criterioEntidade = "id in ($entidade)"
}

dadosEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id", criterio: criterioEntidade);
listEntidades = [];
for (ent in dadosEntidades) {
  listEntidades << ent.id
}

exercicioAnt1  = exercicio - 1
exercicioAnt2  = exercicio - 2
exercicioAnt3  = exercicio - 3

//CREDITOS ADICIONAIS
ultimoDiaMes = getDataUltimoDiaMes(mes, exercicio).format('yyyy-MM-dd')

criterioCreditosOrcamentarios = "exercicio.ano = $exercicio and despesa.entidade.id in (${listEntidades.join(', ')}) and dataSancao <= $ultimoDiaMes and (via = 'ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR' or via = 'ABERTURA_CREDITO_ADICIONAL_ESPECIAL')"

valorCreditosSuplementares = 0.0
valorCreditosEspeciais = 0.0
valorCreditosOrcamentariosReducoes = 0.0
qtdCreditosSuplementares = 0
qtdCreditosEspeciais = 0

dadosCreditosOrcamentarios = fonteCreditosOrcamentarios.busca(criterio: criterioCreditosOrcamentarios, campos: "via, situacao, valor, dataSancao").each{ itemCreditosOrcamentarios ->
  if (itemCreditosOrcamentarios.situacao == "PROPOSTA_CONCLUIDA") {
    if (itemCreditosOrcamentarios.via == "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR") {
      valorCreditosSuplementares   += itemCreditosOrcamentarios.valor;
      qtdCreditosSuplementares++;
    }
    if (itemCreditosOrcamentarios.via == "ABERTURA_CREDITO_ADICIONAL_ESPECIAL") {
      valorCreditosEspeciais   += itemCreditosOrcamentarios.valor;
      qtdCreditosEspeciais++;
    }
  }
}

criterioOrigensCreditos = "creditoOrcamentario.exercicio.ano = $exercicio and despesa.entidade.id in (${listEntidades.join(', ')}) and origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento = 'ANULACAO_DOTACAO' and creditoOrcamentario.dataSancao <= $ultimoDiaMes"

dadosOrigensCreditosOrcamentariosVinculos = fonteOrigensCreditosOrcamentariosVinculos.busca(criterio: criterioOrigensCreditos, campos: "creditoOrcamentario(dataSancao,situacao), valor").each{ itemOrigensCreditosOrcamentarios ->
  if (itemOrigensCreditosOrcamentarios.creditoOrcamentario.situacao == "PROPOSTA_CONCLUIDA") {
    //imprimir itemOrigensCreditosOrcamentarios
    valorCreditosOrcamentariosReducoes += itemOrigensCreditosOrcamentarios.valor;
  }
}
//FIM CREDITOS ESPECIAIS

// assinatura
 //imprimir "codigoAssinatura : $codigoAssinatura"
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
  // chama função que gera a assintura dos relatórios
// imprimir "Assinaturas : " + listaAssinaturas

//RECEITAS
mapReceitas = [:]
valorReceitasOrcamentarias = 0.0

//criterioReceita = "entidade.id in (${listEntidades.join(', ')})"

for(entAux in listEntidades){
  
  for(exercicioAux in exercicioAnt3 .. exercicio){
    
    mesAux = exercicioAux == exercicio ? mes : 12
    criterioReceita = "entidade.id = $entAux and exercicio.ano = $exercicioAux and mes <= $mesAux"
    
    dadosBalanceteReceita = fonteBalanceteReceita.busca(campos: "id, exercicio(ano), mes, entidade(id), valorPrevisto, valorRealizado, receita(natureza(descricao, numero, nivel))", criterio: criterioReceita).each{ balanceteReceita ->
      
      naturezaReceita = ''
      
      for(i=1;i<=6;i++){
        naturezaReceita = balanceteReceita.receita.natureza.numero.take(i)
        
        chave = [
          exercicio: exercicioAux,
          natureza: naturezaReceita
        ]
        
        if(!mapReceitas[chave]){
          mapReceitas[chave] = [
            exercicio       : exercicioAux,
            natureza        : naturezaReceita,
            descricao       : balanceteReceita.receita.natureza.descricao,
            valorOrcado     : balanceteReceita.valorPrevisto,
            valorArrecadado : balanceteReceita.valorRealizado
          ]
        }else{
          mapReceitas[chave]['valorOrcado'] += balanceteReceita.valorPrevisto
          mapReceitas[chave]['valorArrecadado'] += balanceteReceita.valorRealizado
        }
        
        if (naturezaReceita.take(1) in ["1","7","2","8"]){ // 1, 7 - Correntes | 2, 8 - Capital
          valorReceitasOrcamentarias += balanceteReceita.valorRealizado
        }
      }
    }
  }
}

//imprimir 'mapReceitas; ' + mapReceitas

listReceitas = []
valorReceitasUlt3ExercPropAtual = 0.0
valorReceitasUlt3ExercPropAnt1 = 0.0
valorReceitasUlt3ExercPropAnt2 = 0.0
valorReceitasUlt3ExercPropAnt3 = 0.0
valorReceitasUlt3ExercTransfAtual = 0.0
valorReceitasUlt3ExercTransfAnt1 = 0.0
valorReceitasUlt3ExercTransfAnt2 = 0.0
valorReceitasUlt3ExercTransfAnt3 = 0.0
valorReceitasUlt3ExercCapAtual = 0.0
valorReceitasUlt3ExercCapAnt1 = 0.0
valorReceitasUlt3ExercCapAnt2 = 0.0
valorReceitasUlt3ExercCapAnt3 = 0.0
valorReceitaValorTotalOrcado = 0.0
valorReceitaValorTotalArrecadado = 0.0
valorReceitasOrcamentarias = 0.0

mapReceitas.each{ key, value ->
  if (value.natureza.size() == 2 && value.natureza.take(2) != "17" && value.natureza.take(1) != "2"){ // 1.7 - Transferências Correntes / 2 - Receitas de Capital
    if(exercicio == value.exercicio){
      valorReceitasUlt3ExercPropAtual += value.valorArrecadado;
    }
    if(exercicioAnt1 == value.exercicio){
      valorReceitasUlt3ExercPropAnt1 += value.valorArrecadado;
    }
    if(exercicioAnt2 == value.exercicio){
      valorReceitasUlt3ExercPropAnt2 += value.valorArrecadado;
    }
    if(exercicioAnt3 == value.exercicio){
      valorReceitasUlt3ExercPropAnt3 += value.valorArrecadado;
    }
  }
  
  if(value.natureza == "17"){ // 1.7 - Transferências Correntes
    if(exercicio == value.exercicio){
      valorReceitasUlt3ExercTransfAtual += value.valorArrecadado;
    }
    if(exercicioAnt1 == value.exercicio){
      valorReceitasUlt3ExercTransfAnt1 += value.valorArrecadado;
    }
    if(exercicioAnt2 == value.exercicio){
      valorReceitasUlt3ExercTransfAnt2 += value.valorArrecadado;
    }
    if(exercicioAnt3 == value.exercicio){
      valorReceitasUlt3ExercTransfAnt3 += value.valorArrecadado;
    }
  }
  
  if(value.natureza == "2"){ // 2 - Receitas de Capital
    if (exercicio == value.exercicio) {
      valorReceitasUlt3ExercCapAtual += value.valorArrecadado;
    }
    if (exercicioAnt1 == value.exercicio) {
      valorReceitasUlt3ExercCapAnt1 += value.valorArrecadado;
    }
    if (exercicioAnt2 == value.exercicio) {
      valorReceitasUlt3ExercCapAnt2 += value.valorArrecadado;
    }
    if (exercicioAnt3 == value.exercicio) {
      valorReceitasUlt3ExercCapAnt3 += value.valorArrecadado;
    }
  }
  
  if (exercicio == value.exercicio) {
    listReceitas << [
      descricao       : value.descricao,
      natureza        : value.natureza,
      valorOrcado     : value.valorOrcado,
      valorArrecadado : value.valorArrecadado
    ]
  }
}

listReceitas.each { item ->
  if (item.natureza.tamanho() < 2) {
    valorReceitaValorTotalOrcado += item.valorOrcado;
    valorReceitaValorTotalArrecadado += item.valorArrecadado;
    valorReceitasOrcamentarias += item.valorArrecadado;
  }
}
//FIM RECEITAS

//imprimir 'listReceitas: ' + listReceitas

//DESPESAS

mapDespesas = [:]
valorDespesasEmpenhadas = 0.0
valorDespesasLiquidadas = 0.0
valorDespesasPagas = 0.0
valorRestosNãoProcessados = 0.0
valorRestosProcessados = 0.0

fonteNaturezasDespesas = Dados.contabilidade.v1.naturezasDespesas;
mapNaturezasDespesas = fonteNaturezasDespesas.busca(campos: "numero, descricao").collectEntries{
  [
    (it.id): [
      numero: it.numero, 
      descricao: it.descricao
    ]
  ]
}

for(entAux in listEntidades){
  
  for(exercicioAux in exercicioAnt3 .. exercicio){ //CORRETO
  //for(exercicioAux in exercicio .. exercicio){
    dadosBalanceteDespesa = []
    
    if(exercicioAux == exercicio){
      mesFinal = mes
    }else{
      mesFinal = 12
    }
    
    for(mesAux in 1 .. mesFinal){
      criterioDespesa = "entidade.id = $entAux and exercicio.ano = $exercicioAux and mes = $mesAux"
      dadosBalanceteDespesa << fonteBalanceteDespesa.busca(campos: "valorPrevisto, valorEmpenhado, valorLiquidado, valorPago, despesa(natureza(id))", criterio: criterioDespesa).collect{ it }
    }
    
    dadosBalanceteDespesa.flatten().each{ balanceteDespesa ->
      
      naturezaDespesa = ''
      
      for(i=1;i<=2;i++){
        naturezaDespesa = mapNaturezasDespesas[balanceteDespesa.despesa.natureza.id].numero.take(i)
        
        chave = [
          exercicio: exercicioAux,
          natureza: naturezaDespesa
        ]
        
        if(!mapDespesas[chave]){
          mapDespesas[chave] = [
            exercicio       : exercicioAux,
            natureza        : naturezaDespesa,
            descricao       : mapNaturezasDespesas[balanceteDespesa.despesa.natureza.id].descricao,
            valorAutorizada : balanceteDespesa.valorPrevisto,
            valorRealizada  : balanceteDespesa.valorEmpenhado
          ]
        }else{
          mapDespesas[chave]['valorAutorizada'] += balanceteDespesa.valorPrevisto
          mapDespesas[chave]['valorRealizada'] += balanceteDespesa.valorEmpenhado
        }
      }
      
      valorDespesasEmpenhadas += balanceteDespesa.valorEmpenhado;
      valorDespesasLiquidadas += balanceteDespesa.valorLiquidado;
      valorDespesasPagas      += balanceteDespesa.valorPago;
    }
  }
}
//}

listDespesas = []
valorDespesasReal3ExercCorrentesAtual = 0.0
valorDespesasReal3ExercCorrentesAnt1 = 0.0
valorDespesasReal3ExercCorrentesAnt2 = 0.0
valorDespesasReal3ExercCorrentesAnt3 = 0.0
valorDespesasReal3ExercCapitalAtual = 0.0
valorDespesasReal3ExercCapitalAnt1 = 0.0
valorDespesasReal3ExercCapitalAnt2 = 0.0
valorDespesasReal3ExercCapitalAnt3 = 0.0
valorOutrasDespesasCorrentes = 0.0
valorDespesaFixada = 0.0
valorDespesasOrcamentarias = 0.0

mapDespesas.each{ key, value ->
  if (value.natureza == "3") { // 3 - Despesas correntes
    if(exercicio == value.exercicio){
      valorDespesasReal3ExercCorrentesAtual += value.valorRealizada;
    }
    if(exercicioAnt1 == value.exercicio){
      valorDespesasReal3ExercCorrentesAnt1 += value.valorRealizada;
    }
    if(exercicioAnt2 == value.exercicio){
      valorDespesasReal3ExercCorrentesAnt2 += value.valorRealizada;
    }
    if(exercicioAnt3 == value.exercicio){
      valorDespesasReal3ExercCorrentesAnt3 += value.valorRealizada;
    }
  }
  
  if (value.natureza == "4") { // 4 - Despesas de Capital
    if(exercicio == value.exercicio){
      valorDespesasReal3ExercCapitalAtual += value.valorRealizada;
    }
    if(exercicioAnt1 == value.exercicio){
      valorDespesasReal3ExercCapitalAnt1 += value.valorRealizada;
    }
    if(exercicioAnt2 == value.exercicio){
      valorDespesasReal3ExercCapitalAnt2 += value.valorRealizada;
    }
    if(exercicioAnt3 == value.exercicio){
      valorDespesasReal3ExercCapitalAnt3 += value.valorRealizada;
    }
  }
  
  if (exercicio == value.exercicio) {
    if (value.natureza == "33") { // 3 - Outras Despesas correntes
      valorOutrasDespesasCorrentes += value.valorRealizada;
    }
    
    listDespesas << [
      descricao       : value.descricao,
      natureza        : value.natureza,
      valorAutorizada : value.valorAutorizada,
      valorRealizada  : value.valorRealizada
    ]
  }
}

listDespesas.each { item ->
  if (item.natureza.size() < 2) {
    valorDespesaFixada += item.valorAutorizada;
    valorDespesasOrcamentarias += item.valorRealizada;
  }
}
//FIM DESPESAS

//imprimir 'listDespesas: ' + listDespesas

//TRANSFERÊNCIAS FINANCEIRAS
valorReceitasOrcamentariasTransf = 0.0
valorDespesasOrcamentariasTransf = 0.0
valorAjustesBancarios = 0.0
valorComplementoAjustesFinanceiros = 0.0
valorReceitasExtraAjustesFinanceiros = 0.0
valorDespesasExtraAjustesFinanceiros = 0.0

for(mesAux in 1 .. mes){
  criterioDisponibilidade = "exercicio.ano = $exercicio and entidade.id in (${listEntidades.join(', ')}) and mes = $mesAux"
  
  percorrer(balanceteDisponibilidade.busca(campos: "valorArrecadacaoExtraorcamentaria, valorDespesaExtra, valorAjusteBancario, receitaExtraExercicio.receitaExtra(id, descricao, tipo)", criterio: criterioDisponibilidade)){ disp ->
    
    if(disp.receitaExtraExercicio.receitaExtra.tipo == "TRANSFERENCIA_FINANCEIRA" || disp.receitaExtraExercicio.receitaExtra.tipo == "TRANSFERENCIA_DUODECIMO"){
      valorReceitasOrcamentariasTransf += disp.valorArrecadacaoExtraorcamentaria;
      valorDespesasOrcamentariasTransf += disp.valorDespesaExtra;
    }
    
    valorAjustesBancarios += disp.valorAjusteBancario;
    valorComplementoAjustesFinanceiros += disp.valorArrecadacaoExtraorcamentaria;
  }
}
//FIM TRANSFERÊNCIAS FINANCEIRAS

//imprimir 'Passou TRANSFERÊNCIAS FINANCEIRAS'

if(valorAjustesBancarios > 0){
  valorReceitasExtraAjustesFinanceiros = valorAjustesBancarios;
}else{
  valorDespesasExtraAjustesFinanceiros = (valorAjustesBancarios*-1 + valorComplementoAjustesFinanceiros);
}

//fonteBalanceteRestosDiario = Dados.contabilidade.v1.balanceteRestosDiario;
fonteBalanceteRestosMensal = Dados.contabilidade.v1.balanceteRestosMensal;

//RESTOS PAGOS
valorDespesasExtraRestosNPP = 0.0
valorDespesasExtraRestosPP = 0.0

//dataCriterioInicialAux = Date.parse("yyyy-MM-dd", "$exercicio-01-01")
//dataCriterioFinalAux = Date.parse("yyyy-MM-dd", getDataUltimoDiaMes(mes, exercicio).format("yyyy-MM-dd"))

saldoTesteProcessado = 0.0
saldoTesteNaoProcessado = 0.0

//intervaloDatas = utilitarios.rangeDate(dataCriterioInicialAux,dataCriterioFinalAux,5)
for(entAux in listEntidades){
  
  for(mesAux in 1 .. mes) {
    
    criterioRestosPagos = "entidade.id = $entAux and exercicio.ano = $exercicio and mes = $mesAux"
    
    //imprimir 'criterioRestosPagos: ' + criterioRestosPagos
    dadosBalanceteRestosMensal = fonteBalanceteRestosMensal.busca(criterio: criterioRestosPagos, campos: "valorInscritoRestosPagarProcessados, valorInscritoRestosPagarNaoProcessados, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados").each{ itemBalanceteRestosMensal ->
      
      // Restos NÃO Processados Pagos
      valorDespesasExtraRestosNPP += itemBalanceteRestosMensal.valorPagoRestosPagarNaoProcessados - itemBalanceteRestosMensal.valorPagoAnuladoRestosPagarNaoProcessados
      // Restos Processados Pagos  
      valorDespesasExtraRestosPP += itemBalanceteRestosMensal.valorPagoRestosPagarProcessados - itemBalanceteRestosMensal.valorPagoAnuladoRestosPagarProcessados
      
      valorRestosProcessados += itemBalanceteRestosMensal.valorInscritoRestosPagarProcessados
      valorRestosNãoProcessados += itemBalanceteRestosMensal.valorInscritoRestosPagarNaoProcessados
    }
    
    /*for(intervalo in intervaloDatas){
criterioRestosPagos = "entidade.id = $entAux and exercicio.ano = $exercicio and data >= ${intervalo[0]} and data <= ${intervalo[1]}"

dadosBalanceteRestosDiario = fonteBalanceteRestosDiario.busca(criterio: criterioRestosPagos, campos: "valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados").each{ itemBalanceteRestosDiario ->

// Restos NÃO Processados Pagos
valorDespesasExtraRestosNPP += itemBalanceteRestosDiario.valorPagoRestosPagarNaoProcessados - itemBalanceteRestosDiario.valorPagoAnuladoRestosPagarNaoProcessados
// Restos Processados Pagos  
valorDespesasExtraRestosPP += itemBalanceteRestosDiario.valorPagoRestosPagarProcessados - itemBalanceteRestosDiario.valorPagoAnuladoRestosPagarProcessados
}
}*/
  }
}

//imprimir 'saldoTesteProcessado: ' + saldoTesteProcessado
//imprimir 'saldoTesteNaoProcessado' + saldoTesteNaoProcessado

//FIM RESTOS PAGOS

//imprimir 'Passou RESTOS PAGOS'

//DEPÓSITOS
valorReceitasExtraValorDepositos = 0.0
valorDespesasExtraValorDepositos = 0.0
mapDepositos = [:]

dataCriterioInicial = "$exercicio-01-01"
dataCriterioFinal = getDataUltimoDiaMes(mes, exercicio).format('yyyy-MM-dd')

filtroSaldosDispRecursos = "enquadramento in ('COMPROMETIDO') and (receitaExtraExercicio.id > 0 or retencaoExercicio.id > 0) and entidade.id in (${listEntidades.join(', ')})"
parametroData = [dataInicial: dataCriterioInicial, dataFinal: dataCriterioFinal]

dadosSaldosDispRecursos = fonteSaldosDispRecursos.busca(campos:  "saldoEntrada, saldoSaida, saldoAtual, enquadramento, recurso(id,numero,descricao,superavitFinanceiro), entidade.id, contaBancariaEntidade.id, dinheiro, retencaoExercicio.id, retencaoExercicio.retencao(id,descricao,tipo,pagamentoAntecipado),receitaExtraExercicio.id, receitaExtraExercicio.receitaExtra(id,descricao,tipo)", criterio: filtroSaldosDispRecursos, parametros: parametroData, ordenacao: "receitaExtraExercicio.id, retencaoExercicio.id asc").each{ itemSDR ->
  
  isPagamentoAntecipado = (itemSDR.retencaoExercicio.retencao.pagamentoAntecipado == true || itemSDR.receitaExtraExercicio.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO") ? true : false
  isTransferencia = (itemSDR.receitaExtraExercicio.receitaExtra.tipo in ["TRANSFERENCIA_FINANCEIRA","TRANSFERENCIA_DUODECIMO"] ? true : false);
  
  if(!isPagamentoAntecipado && !isTransferencia){
    valorReceitasExtraValorDepositos += itemSDR.saldoEntrada ?: 0.0
    valorDespesasExtraValorDepositos += itemSDR.saldoSaida ?: 0.0
    
    chaveDepositos = [
      titulo: itemSDR?.receitaExtraExercicio?.receitaExtra?.descricao?: itemSDR?.retencaoExercicio?.retencao?.descricao?:"" 
    ]
    
    if(!mapDepositos[chaveDepositos]){
      mapDepositos[chaveDepositos] = [ 
        depositosAnterior: itemSDR.saldoAnterior,
        depositosQ1: itemSDR.saldoEntrada,
        depositosQ2: itemSDR.saldoSaida,
        depositosQ3: itemSDR.saldoAtual
      ]
    }else{
      mapDepositos[chaveDepositos]['depositosAnterior'] += itemSDR.saldoAnterior
      mapDepositos[chaveDepositos]['depositosQ1'] += itemSDR.saldoEntrada
      mapDepositos[chaveDepositos]['depositosQ2'] += itemSDR.saldoSaida
      mapDepositos[chaveDepositos]['depositosQ3'] += itemSDR.saldoAtual 
    }
  }
}
//FIM DEPÓSITOS

//imprimir 'mapDepositos: ' + mapDepositos

//DIVIDA PUBLICA

mapDivida = [:]
mapaMovimentoDivida = [:]

camposDivida = "exercicio.ano, entidade.id, mes, tipoDivida, tipoRegistro, divida.id, divida.marcadores,divida.numero, divida.data,divida.tipo.tipo, divida.tipo.complemento, divida.valor, divida.ato.id, divida.ato.numero, divida.ato.dataSancao, precatorio.marcadores, precatorio.id, precatorio.data, precatorio.tipo.tipo, precatorio.valor, precatorio.numero, precatorio.valor, precatorio.ato.dataSancao, precatorio.ato.id, precatorio.ato.numero, valorReconhecido, valorIncorporado, valorCancelado, valorArrecadadoOrc, valorArrecadadoExt, valorEmpenhado, valorEmLiquidado, valorLiquidado, valorPago"

criterioDivida = "";

if(consolidado == "S"){
  criterioDivida = "((exercicio.ano <= $exercicio and mes <= $mes) or (exercicio.ano < $exercicio))"
}else{
  criterioDivida = "((exercicio.ano <= $exercicio and mes <= $mes) or (exercicio.ano < $exercicio)) and entidade.id in (${listEntidades.join(', ')})"
}

dadosMovimentacaoDivida = fonteMovimentacaoDivida.busca(campos: camposDivida, criterio: criterioDivida).each{ div -> 
  
  auxSaldoAnterior = 0.0
  auxEmissao = 0.0
  auxResgate = 0.0
  auxSaldo = 0.0
  idDocumento = ""
  numeroDocumento = ""
  dataDocumento = ""
  valorDocumento = ""
  numeroLeiDocumento = ""
  dataLeiDocumento = ""
  quebra = 0
  
  if (div.divida.id != 0) {
    idDocumento = div.divida.id
    numeroDocumento = div.divida.numero
    dataDocumento = div.divida.data
    valorDocumento = Numeros.arredonda(div.divida.valor,2)
    numeroLeiDocumento = div.divida.ato.numero
    dataLeiDocumento = div.divida.ato.dataSancao
    quebra = 1
  } else {
    idDocumento = div.precatorio.id
    numeroDocumento = div.precatorio.numero
    dataDocumento = div.precatorio.data
    valorDocumento = Numeros.arredonda(div.precatorio.valor,2)
    numeroLeiDocumento = div.precatorio.ato.numero
    dataLeiDocumento = div.precatorio.ato.dataSancao
    quebra = 2
  }
  
  chaveDivida = [
    tipoDivida: div.tipoDivida,
    idDocumento: idDocumento,
    numeroDocumento: numeroDocumento,
    dataDocumento: dataDocumento
  ];
  
  if(div.tipoDivida == "DIV"){
    if(div.exercicio.ano < exercicio){
      if (div.divida.tipo.tipo != "EMPRESTIMO" && div.divida.tipo.tipo != "DIVIDA_MOBILIARIA" &&  div.divida.tipo.tipo != "ARO"){
        auxSaldoAnterior = ((div.valorReconhecido  + div.valorIncorporado) - (div.valorCancelado + div.valorPago))
      }
      
      if(div.divida.tipo.tipo == "EMPRESTIMO" || div.divida.tipo.tipo == "DIVIDA_MOBILIARIA"){
        vlJuros = ((div.tipoRegistro in ["JUR","ENC"]) ? div.valorReconhecido : 0.00);
        auxSaldoAnterior = ((div.valorArrecadadoOrc + div.valorIncorporado + vlJuros) - (div.valorCancelado + div.valorPago))  
      }
      
      if(div.divida.tipo.tipo == "ARO"){
        auxSaldoAnterior = ((div.valorArrecadadoExt + div.valorIncorporado ) - (div.valorCancelado))
      }
      
      auxSaldo = auxSaldoAnterior;
    }else{
      if (div.exercicio.ano == exercicio) {
        // VALOR EMISSAO DA DIVIDA
        if(div.divida.tipo.tipo != "EMPRESTIMO" && div.divida.tipo.tipo != "DIVIDA_MOBILIARIA" &&  div.divida.tipo.tipo != "ARO"){
          auxEmissao = (div.valorReconhecido + div.valorIncorporado)
        }
        
        if(div.divida.tipo.tipo == "EMPRESTIMO" || div.divida.tipo.tipo == "DIVIDA_MOBILIARIA"){
          vlJuros = ((div.tipoRegistro in ["JUR","ENC"]) ? div.valorReconhecido : 0.00)
          auxEmissao =  (div.valorArrecadadoOrc + div.valorIncorporado + vlJuros)
        }
        
        if(div.tipoDivida == "DIV" && div.divida.tipo.tipo == "ARO"){
          auxEmissao =  (div.valorArrecadadoExt + div.valorIncorporado)
        }
        
        // VALOR DO RESGATE 
        auxResgate = (div.valorCancelado + div.valorPago)
        
        // VALOR DO SALDO
        auxSaldo = ((auxSaldoAnterior + auxEmissao) - (auxResgate))
      }
    }
  }else{
    if(div.exercicio.ano < exercicio){
      // VALOR DO SALDO ANTERIOR
      auxSaldoAnterior = ((div.valorReconhecido + div.valorIncorporado) - (div.valorCancelado + div.valorPago))
      
      auxEmissao = 0.0
      auxResgate = 0.0
      
      //VALOR DO SALDO
      auxSaldo = auxSaldoAnterior
    }else{
      if (div.exercicio.ano == exercicio) {
        // VALOR DO SALDO ANTERIOR
        auxSaldoAnterior = 0.0;
        
        // VALO DE EMISSÃO DO PRECATÓRIO
        auxEmissao = (div.valorReconhecido + div.valorIncorporado)
        
        // VALOR DO RESGATE 
        auxResgate = (div.valorCancelado + div.valorPago)
        
        //VALOR DO SALDO
        auxSaldo = ((auxSaldoAnterior + auxEmissao) - (auxResgate))
      }
    }
  }
  
  // MONTA O AGRUPAMENTO DOS DADOS DO RELATÓRIO;
  if(!mapaMovimentoDivida[chaveDivida]){
    mapaMovimentoDivida[chaveDivida] = [
      numeroDocumento: numeroDocumento,
      dataDocumento: dataDocumento,
      valorDocumento: valorDocumento,
      numeroLeiDocumento: numeroLeiDocumento,
      dataLeiDocumento: dataLeiDocumento,
      saldoAnterior: auxSaldoAnterior ?: 0,
      emissao: auxEmissao ?: 0,
      resgate: auxResgate ?: 0, 
      saldo: auxSaldo ?: 0,
      quebra: quebra
    ]
  }else{
    mapaMovimentoDivida[chaveDivida]['saldoAnterior'] = (mapaMovimentoDivida[chaveDivida]['saldoAnterior'] ?: 0) + (auxSaldoAnterior ?: 0)
    mapaMovimentoDivida[chaveDivida]['emissao'] = (mapaMovimentoDivida[chaveDivida]['emissao'] ?: 0) + (auxEmissao ?: 0)
    mapaMovimentoDivida[chaveDivida]['resgate'] = (mapaMovimentoDivida[chaveDivida]['resgate'] ?: 0) + (auxResgate ?: 0)
    mapaMovimentoDivida[chaveDivida]['saldo'] = (mapaMovimentoDivida[chaveDivida]['saldo'] ?: 0) + (auxSaldo ?: 0)
  }
}

listDividasPublicas = []

mapaMovimentoDivida.each{ key, value ->
  listDividasPublicas << [
    saldoAnterior : value.saldoAnterior ?: 0,
    emissao       : value.emissao ?: 0,
    resgate       : value.resgate ?: 0,
    saldo         : value.saldo ?: 0
  ]
}
//FIM DIVIDA PUBLICA

//imprimir 'mapDivida: ' + mapDivida

//DIVIDA FLUTUANTE
mapRestos = [:]

for(ent in listEntidades){
  //BUSCANDO A FONTE DE DADOS DE RESTOS
  camposBalanceteRestosMensal = "valorPagoAnuladoRestosPagarProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarNaoProcessados, valorCanceladoRestosPagarProcessados, valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarNaoProcessados, valorInscritoRestosPagarProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorInscritoRestosPagarNaoProcessados, valorRetidoAnulado, valorRetidoBruto, valorLiquidadoAnulado, valorLiquidadoBruto, valorEmLiquidadoAnulado, valorEmLiquidadoBruto, mes, exercicioOrigem, empenho(identificador, divida(numero, credor(nome)), precatorio(numero, credor(nome))), entidade(id, nome), exercicio(ano)"
  
  for(mesAux in 1 .. mes) {
    criterioRestosPagarPeriodo = "exercicio.ano = $exercicio and entidade.id = $ent and mes = $mesAux"
    
    dadosEmpenhosRestos = fonteBalanceteRestosMensal.busca(campos: camposBalanceteRestosMensal, criterio: criterioRestosPagarPeriodo).each{ restoPagar ->
      
      valorRestosNaoProcessadosAnterior = 0.0
      valorRestosNaoProcessadosQ1 = 0.0
      valorRestosNaoProcessadosQ2 = 0.0
      valorRestosProcessadosAnterior = 0.0
      valorRestosProcessadosQ1 = 0.0
      valorRestosProcessadosQ2 = 0.0
      valorServicosDividaAnterior = 0.0
      valorServicosDividaQ2 = 0.0
      valorServicosDividaQ1 = 0.0
      
      chaveRestos = [
        titulo: restoPagar.exercicioOrigem
      ]
      
      if(restoPagar.empenho.identificador == "DIVIDA"){
        chaveDivida = [ 
          titulo: restoPagar.empenho.divida.numero + " - " + restoPagar.empenho.divida.credor.nome 
        ]
      }else if(restoPagar.empenho.identificador == "PRECATORIO"){
        chaveDivida = [ 
          titulo: restoPagar.empenho.precatorio.numero + " - " + restoPagar.empenho.precatorio.credor.nome 
        ]
      }
      
      if(restoPagar.empenho.identificador == "DIVIDA" || restoPagar.empenho.identificador == "PRECATORIO"){
        valorServicosDividaQ2 = ((restoPagar.valorPagoRestosPagarNaoProcessados + restoPagar.valorPagoRestosPagarProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao + restoPagar.valorCanceladoRestosPagarProcessados) - (restoPagar.valorPagoAnuladoRestosPagarNaoProcessados + restoPagar.valorPagoAnuladoRestosPagarProcessados))
        valorServicosDividaAnterior = (restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao + restoPagar.valorInscritoRestosPagarProcessados)
        
        if(!mapDivida[chaveDivida]) {
          mapDivida[chaveDivida] = [
            servicosDividaAnterior: valorServicosDividaAnterior,
            servicosDividaQ1: valorServicosDividaQ1,
            servicosDividaQ2: valorServicosDividaQ2
          ]
        }else{
          mapDivida[chaveDivida]['servicosDividaAnterior'] += valorServicosDividaAnterior
          mapDivida[chaveDivida]['servicosDividaQ1'] += valorServicosDividaQ1
          mapDivida[chaveDivida]['servicosDividaQ2'] += valorServicosDividaQ2
        }
      }else{
        
        valorRestosNaoProcessadosQ2 = ((restoPagar.valorPagoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao) - restoPagar.valorPagoAnuladoRestosPagarNaoProcessados)
        valorRestosProcessadosQ2 = ((restoPagar.valorPagoRestosPagarProcessados + restoPagar.valorCanceladoRestosPagarProcessados) - restoPagar.valorPagoAnuladoRestosPagarProcessados)
        valorRestosNaoProcessadosAnterior = (restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao)
        valorRestosProcessadosAnterior = restoPagar.valorInscritoRestosPagarProcessados
        
        valorPassagemResto = 0
        if(mes == 12){
          valorPassagemResto = (restoPagar.valorLiquidadoBruto + restoPagar.valorPagoAnuladoRestosPagarNaoProcessados) - (restoPagar.valorLiquidadoAnulado + restoPagar.valorPagoRestosPagarNaoProcessados)
          valorRestosProcessadosQ1 = (valorRestosProcessadosQ1 + valorPassagemResto);
          valorRestosNaoProcessadosQ2 = (valorRestosNaoProcessadosQ2 + valorPassagemResto);
        }
        
        if(!mapRestos[chaveRestos]){
          mapRestos[chaveRestos] = [ 
            restosNaoProcessadosAnterior: valorRestosNaoProcessadosAnterior,
            restosNaoProcessadosQ1: valorRestosNaoProcessadosQ1,
            restosNaoProcessadosQ2: valorRestosNaoProcessadosQ2,
            restosProcessadosAnterior: valorRestosProcessadosAnterior,
            restosProcessadosQ1: valorRestosProcessadosQ1,
            restosProcessadosQ2: valorRestosProcessadosQ2
          ]
        }else{
          mapRestos[chaveRestos]['restosNaoProcessadosAnterior'] += valorRestosNaoProcessadosAnterior
          mapRestos[chaveRestos]['restosNaoProcessadosQ1'] += valorRestosNaoProcessadosQ1
          mapRestos[chaveRestos]['restosNaoProcessadosQ2'] += valorRestosNaoProcessadosQ2
          mapRestos[chaveRestos]['restosProcessadosAnterior'] += valorRestosProcessadosAnterior
          mapRestos[chaveRestos]['restosProcessadosQ1'] += valorRestosProcessadosQ1
          mapRestos[chaveRestos]['restosProcessadosQ2'] += valorRestosProcessadosQ2
        }
      }
    } //FIM DA BUSCA NA FONTE DA RESTOS A PAGAR
    
    //BUSCANDO A FONTE DE DADOS DE EMPENHOS
    dadosBalanceteDespesa = fonteBalanceteMensalEmpenhos.busca(campos: "valorEmpenhado, valorLiquidado, valorPago, empenho(exercicio(ano), identificador, divida(numero, credor(nome)), precatorio(numero, credor(nome)))", criterio: "exercicio.ano = $exercicio and entidade.id = $ent and resto = false and mes = $mesAux").each{ balanceteDespesa ->
      
      valorRestosNaoProcessadosAnterior = 0.0
      valorRestosNaoProcessadosQ1 = 0.0
      valorRestosNaoProcessadosQ2 = 0.0
      valorRestosProcessadosAnterior = 0.0
      valorRestosProcessadosQ1 = 0.0
      valorRestosProcessadosQ2 = 0.0
      valorServicosDividaAnterior = 0.0
      valorServicosDividaQ1 = 0.0
      valorServicosDividaQ2 = 0.0
      
      chaveRestos = [
        titulo: balanceteDespesa.empenho.exercicio.ano
      ]
      
      if(balanceteDespesa.empenho.identificador == "DIVIDA"){
        chaveDivida = [
          titulo: balanceteDespesa.empenho.divida.numero + " - " + balanceteDespesa.empenho.divida.credor.nome
        ]
      }else if(balanceteDespesa.empenho.identificador == "PRECATORIO"){
        chaveDivida = [
          titulo: balanceteDespesa.empenho.precatorio.numero + " - " + balanceteDespesa.empenho.precatorio.credor.nome
        ]
      }
      
      if(balanceteDespesa.empenho.identificador == "DIVIDA" || balanceteDespesa.empenho.identificador == "PRECATORIO"){
        
        valorServicosDividaQ1 = balanceteDespesa.valorEmpenhado
        valorServicosDividaQ2 = balanceteDespesa.valorPago
        
        if(!mapDivida[chaveDivida]) {
          mapDivida[chaveDivida] = [
            servicosDividaAnterior: valorServicosDividaAnterior,
            servicosDividaQ1: valorServicosDividaQ1,
            servicosDividaQ2: valorServicosDividaQ2
          ]
        }else{
          mapDivida[chaveDivida]['servicosDividaAnterior'] += valorServicosDividaAnterior
          mapDivida[chaveDivida]['servicosDividaQ1'] += valorServicosDividaQ1
          mapDivida[chaveDivida]['servicosDividaQ2'] += valorServicosDividaQ2
        }
        
      }else{ //IDENTIFICADOR DIFERENTE DE DÍVIDA E PRECATÓRIO
        
        //valorRestosNaoProcessadosQ1 = balanceteDespesa.valorEmpenhado - balanceteDespesa.valorLiquidado
        //valorRestosProcessadosQ1 = balanceteDespesa.valorLiquidado - balanceteDespesa.valorPago
        
        if(!mapRestos[chaveRestos]) {
          mapRestos[chaveRestos] = [
            restosNaoProcessadosAnterior: valorRestosNaoProcessadosAnterior,
            restosProcessadosAnterior: valorRestosProcessadosAnterior,
            restosNaoProcessadosQ1: valorRestosNaoProcessadosQ1,
            restosProcessadosQ1: valorRestosProcessadosQ1,
            restosNaoProcessadosQ2: valorRestosNaoProcessadosQ2,
            restosProcessadosQ2: valorRestosProcessadosQ2 
          ]
        }else{
          mapRestos[chaveRestos]['restosNaoProcessadosAnterior'] += valorRestosNaoProcessadosAnterior
          mapRestos[chaveRestos]['restosProcessadosAnterior'] += valorRestosProcessadosAnterior
          mapRestos[chaveRestos]['restosNaoProcessadosQ1'] += valorRestosNaoProcessadosQ1
          mapRestos[chaveRestos]['restosProcessadosQ1'] += valorRestosProcessadosQ1
          mapRestos[chaveRestos]['restosNaoProcessadosQ2'] += valorRestosNaoProcessadosQ2
          mapRestos[chaveRestos]['restosProcessadosQ2'] += valorRestosProcessadosQ2
        }
      }
    } // FIM DA BUSCA NO BALANCETE DA DESPESA
  } // FIM DO FOR MESES 
} //FIM DO FOR ENTIDADES

valorTotalRestosNaoProcessadosAnterior = 0.0
valorTotalRestosNaoProcessadosQ1 = 0.0
valorTotalRestosNaoProcessadosQ2 = 0.0
valorTotalRestosNaoProcessadosQ3 = 0.0
valorTotalRestosProcessadosAnterior = 0.0
valorTotalRestosProcessadosQ1 = 0.0
valorTotalRestosProcessadosQ2 = 0.0
valorTotalRestosProcessadosQ3 = 0.0

mapRestos.each{ chaveRestos, valor ->
  if (valor.restosNaoProcessadosAnterior != 0 || valor.restosNaoProcessadosQ1 != 0 || valor.restosNaoProcessadosQ2 != 0) {
    valorTotalRestosNaoProcessadosAnterior += valor.restosNaoProcessadosAnterior
    valorTotalRestosNaoProcessadosQ1 += valor.restosNaoProcessadosQ1
    valorTotalRestosNaoProcessadosQ2 += valor.restosNaoProcessadosQ2
    valorTotalRestosNaoProcessadosQ3 += (valor.restosNaoProcessadosAnterior + valor.restosNaoProcessadosQ1) - valor.restosNaoProcessadosQ2
  }
  
  if (valor.restosProcessadosAnterior != 0 || valor.restosProcessadosQ1 != 0 || valor.restosProcessadosQ2 != 0) {
    valorTotalRestosProcessadosAnterior += valor.restosProcessadosAnterior
    valorTotalRestosProcessadosQ1 += valor.restosProcessadosQ1
    valorTotalRestosProcessadosQ2 += valor.restosProcessadosQ2
    valorTotalRestosProcessadosQ3 += (valor.restosProcessadosAnterior + valor.restosProcessadosQ1) - valor.restosProcessadosQ2
  }
}

valorTotalServicosDividaAnterior = 0.0
valorTotalServicosDividaQ1 = 0.0
valorTotalServicosDividaQ2 = 0.0
valorTotalServicosDividaQ3 = 0.0

mapDivida.each{ chaveDivida, valor ->
  if(valor.servicosDividaAnterior != 0 || valor.servicosDividaQ1 != 0 || valor.servicosDividaQ2 != 0){
    valorTotalServicosDividaAnterior += valor.servicosDividaAnterior
    valorTotalServicosDividaQ1 += valor.servicosDividaQ1
    valorTotalServicosDividaQ2 += valor.servicosDividaQ2
    valorTotalServicosDividaQ3 += valor.servicosDividaAnterior + valor.servicosDividaQ1 - valor.servicosDividaQ2
  }
}

valorTotalDepositosAnterior = 0.0
valorTotalDepositosQ1 = 0.0
valorTotalDepositosQ2 = 0.0
valorTotalDepositosQ3 = 0.0

mapDepositos.each{ chaveDepositos, valor ->
  if(valor.depositosAnterior != 0 || valor.depositosQ1 != 0 || valor.depositosQ2 != 0 || valor.depositosQ3 != 0){
    valorTotalDepositosAnterior += valor.depositosAnterior
    valorTotalDepositosQ1 += valor.depositosQ1
    valorTotalDepositosQ2 += valor.depositosQ2
    valorTotalDepositosQ3 += valor.depositosQ3
  }
}

valorDebitoTesouraria = 0.0

/* TOTALIZADORES */
valorRestosPagarAnterior = valorTotalRestosNaoProcessadosAnterior + valorTotalRestosProcessadosAnterior
valorRestosPagarQ1 = valorTotalRestosNaoProcessadosQ1 + valorTotalRestosProcessadosQ1
valorRestosPagarQ2 = valorTotalRestosNaoProcessadosQ2 + valorTotalRestosProcessadosQ2

valorRestosPagarQ3 = valorTotalRestosNaoProcessadosQ3 + valorTotalRestosProcessadosQ3

valorTotalGeralAnterior = valorRestosPagarAnterior + valorTotalServicosDividaAnterior + valorTotalDepositosAnterior
valorTotalGeralQ1 = valorRestosPagarQ1 + valorTotalServicosDividaQ1 + valorTotalDepositosQ1
valorTotalGeralQ2 = valorRestosPagarQ2 + valorTotalServicosDividaQ2 + valorTotalDepositosQ2
valorTotalGeralQ3 = valorRestosPagarQ3 + valorTotalServicosDividaQ3 + valorTotalDepositosQ3
/* TOTALIZADORES */


fonteItensEquivalenciasInformados = Dados.contabilidade.v1.itensEquivalenciasInformados;
fonteReceitasExtras = Dados.contabilidade.v1.receitasExtras;

filtroItensEquivInf = "equivalencia.configuracaoEquivalencia.descricao = 'Depósitos'"

listaContasValidas = []

dadosItensEquivalenciasInformados = fonteItensEquivalenciasInformados.busca(criterio: filtroItensEquivInf, campos: "valor, equivalencia(entidade(id), configuracaoEquivalencia(descricao), mascara)").each{ itemItensEquivalenciasInformados ->
  
  tipo = getTipoEquivalencia(itemItensEquivalenciasInformados.equivalencia.configuracaoEquivalencia.descricao, itemItensEquivalenciasInformados.valor, itemItensEquivalenciasInformados.equivalencia.entidade.id)
  
  if(tipo.equals("ARO")){
    listaContasValidas << itemItensEquivalenciasInformados.equivalencia.mascara
  }
}

//imprimir 'listaContasValidas: ' + listaContasValidas

def getTipoEquivalencia(configuracao, valor, entidade){
  tipo = ''
  
    
    dadosReceitasExtras = fonteReceitasExtras.busca(criterio: "entidade.id = $entidade", campos: "descricao, tipo").each{ itemReceitasExtras ->
      
      if(itemReceitasExtras.descricao.equals(valor)){
        tipo = itemReceitasExtras.tipo
      } 
    }
  
  return tipo
}



//FIM DIVIDA FLUTUANTE


//VARIAÇÕES PATRIMONIAIS
listVPA = []
listVPD = []
mapDVP = [:]

nivel = 3
emitirAnoAnt = "N"
retirarIntra = "N"

//TODO: ANO CORRENTE 
for(entidades in listEntidades){
  
  pConfigPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id = $entidades and exercicio.ano = $exercicio", campos: "configuracao.id", primeiro: true).configuracao?.id?:0
  
  criterioDVP = "(conta.mascara like '212130205*' or ((conta.mascara like '3*' or conta.mascara like '4*') and conta.nivel >= 2 and conta.nivel <= $nivel)) and identificacao.tipo != 'E'"
  
  //Monta o critério para não retornar as contas intra OFSS quando for consolidado (ignora as contas com 5º dígito igual a "2")
  if(retirarIntra == 'S'){
    criterioDVP = "(conta.mascara like '3*' or conta.mascara like '4*') and conta.nivel >=2 and conta.nivel <= $nivel and contaAnalitica.mascara not like '????2*' and identificacao.tipo != 'E'"
  }
  
  parametrosDVP =  [
    exercicio: exercicio, 
    entidadeId: entidades, 
    configuracaoPlanoContasId: pConfigPlanoContas, 
    dataInicial: "$exercicio-01-01", 
    dataFinal: ultimoDiaMes,
    tipoLancamento: 'NORMAL'  // Exclui lançamentos de encerramento
  ]
  
  balanceteDVP = fonteBalanceteDinamico.busca(ordenacao: "conta.nivel asc", criterio: criterioDVP, campos: "conta(nivel, mascara, mascaraReduzidaFormatada, descricao, tipo, id), saldoAnterior, totalDebito, totalCredito, saldoAtual", parametros: parametrosDVP)
  
  balanceteDVP.each{ itemDVP ->
  
    idConta = itemDVP.conta.id
    mascara = itemDVP.conta.mascaraReduzidaFormatada
    mascaraLimpa = Caracteres.substituir(itemDVP.conta.mascaraReduzidaFormatada, ".", "")
    
    if(Caracteres.tamanho(mascaraLimpa) == 2){
      descricaoConta = itemDVP.conta.descricao
    }else{
      descricaoConta = Caracteres.repetir("  ", Caracteres.tamanho(mascaraLimpa)) + itemDVP.conta.descricao
    }
    
    // Objeto contendo os campos que agruparão os resultados
    chaveDVP = [
      chaveUnica: mascaraLimpa
    ]
    
    // Calcula saldo baseado em débito e crédito para contas de resultado
    saldoConta = 0
    if(itemDVP.conta.mascara.take(1) == '4'){
      // Classe 4 (VPA): saldo = crédito - débito
      saldoConta = (itemDVP.totalCredito ?: 0) - (itemDVP.totalDebito ?: 0)
    }else if(itemDVP.conta.mascara.take(1) == '3'){
      // Classe 3 (VPD): saldo = débito - crédito
      saldoConta = (itemDVP.totalDebito ?: 0) - (itemDVP.totalCredito ?: 0)
    }
    
    // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
    if(!mapDVP[chaveDVP]){
      mapDVP[chaveDVP] = [
        mascara: mascara,
        descricaoConta: descricaoConta,
        saldoAtual: saldoConta,
        saldoAnoAnt: 0.0
      ]
    }else{
      mapDVP[chaveDVP]['saldoAtual'] += saldoConta
    }
    
    if (itemDVP.conta.mascara in listaContasValidas) {
      valorDebitoTesouraria += itemDVP.saldoAtual
    }
  }
}

mapDVP.each{ key, value ->
  isNivel2 = false
  mascaraLimpa = Caracteres.substituir(value.mascara, ".", "")
  
  if(mascaraLimpa.length() == 2){
    isNivel2 = true
  }
  
  if(value.mascara.take(1)=="4"){
    listVPA << [
      tamanho    : Caracteres.tamanho(mascaraLimpa),
      descricao  : value.descricaoConta,
      saldoAtual : value.saldoAtual.abs()
    ]
  }
  
  if(value.mascara.take(1)=="3"){
    listVPD << [
      tamanho	 : Caracteres.tamanho(mascaraLimpa),
      descricao  : value.descricaoConta,
      saldoAtual : value.saldoAtual.abs()
    ]
  }
}

saldoAtualVPA = listVPA.findAll{ itList -> itList.tamanho == 2 }.saldoAtual.sum() ?: 0
saldoAtualVPD = listVPD.findAll{ itList -> itList.tamanho == 2 }.saldoAtual.sum() ?: 0

//FIM VARIAÇÕES PATRIMONIAIS

//imprimir 'Antes do Balanço Patrimonial'

//BALANÇO PATRIMONIAL
for(ent in listEntidades){
  
  dadosBalancoPatrimonial = []
  def paramsBalancoPatrimonial = [
    "exercicio": exercicio,
    "consolidado": consolidado,
    "entidade": ent,
    "mes": mes.toString(),
    "nivel": 3,
    "emitirAnoAnt": "N",
    "emitirSuperavit": "N",
    "descIntra": "N"
  ]
   
  dadosBalancoPatrimonial << componenteAnexo14.dados_AN14(paramsBalancoPatrimonial)
}
//FIM BALANÇO PATRIMONIAL

//imprimir 'dadosBalancoPatrimonial: ' + dadosBalancoPatrimonial

creditosAdicionais = [
  despesaFixada      	: valorDespesaFixada,
  creditoSuplementar 	: valorCreditosSuplementares,
  creditoSuplementarQtd : qtdCreditosSuplementares,
  creditosEspeciais  	: valorCreditosEspeciais,
  creditosEspeciaisQtd 	: qtdCreditosEspeciais,
  totalCreditos      	: valorCreditosSuplementares + valorCreditosEspeciais,
  despesaReducoes    	: valorCreditosOrcamentariosReducoes,
  despesaAutorizada  	: (valorDespesaFixada + valorCreditosSuplementares + valorCreditosEspeciais) - valorCreditosOrcamentariosReducoes,
  reducoes           	: valorCreditosOrcamentariosReducoes,
  despesaAMaior      	: valorCreditosSuplementares - valorCreditosOrcamentariosReducoes,
  total              	: valorCreditosSuplementares
]

receitasUltimos3Exercicios = [
  propriasAtual	 	  : valorReceitasUlt3ExercPropAtual,
  propriasAnt1  	  : valorReceitasUlt3ExercPropAnt1,
  propriasAnt2  	  : valorReceitasUlt3ExercPropAnt2,
  propriasAnt3  	  : valorReceitasUlt3ExercPropAnt3,
  transferenciasAtual : valorReceitasUlt3ExercTransfAtual,
  transferenciasAnt1  : valorReceitasUlt3ExercTransfAnt1,
  transferenciasAnt2  : valorReceitasUlt3ExercTransfAnt2,
  transferenciasAnt3  : valorReceitasUlt3ExercTransfAnt3,
  deCapitalAtual 	  : valorReceitasUlt3ExercCapAtual,
  deCapitalAnt1  	  : valorReceitasUlt3ExercCapAnt1,
  deCapitalAnt2  	  : valorReceitasUlt3ExercCapAnt2,
  deCapitalAnt3  	  : valorReceitasUlt3ExercCapAnt3,
  totalAtual 		  : valorReceitasUlt3ExercPropAtual + valorReceitasUlt3ExercTransfAtual + valorReceitasUlt3ExercCapAtual,
  totalAnt1  		  : valorReceitasUlt3ExercPropAnt1 + valorReceitasUlt3ExercTransfAnt1 + valorReceitasUlt3ExercCapAnt1,
  totalAnt2  	  	  : valorReceitasUlt3ExercPropAnt2 + valorReceitasUlt3ExercTransfAnt2 + valorReceitasUlt3ExercCapAnt2,
  totalAnt3  	 	  : valorReceitasUlt3ExercPropAnt3 + valorReceitasUlt3ExercTransfAnt3 + valorReceitasUlt3ExercCapAnt3,
]

despesasRealizadas = [
  desesasCorrentesAtual : valorDespesasReal3ExercCorrentesAtual,
  desesasCorrentesAnt1  : valorDespesasReal3ExercCorrentesAnt1,
  desesasCorrentesAnt2  : valorDespesasReal3ExercCorrentesAnt2,
  desesasCorrentesAnt3  : valorDespesasReal3ExercCorrentesAnt3,
  desesasCapitalAtual 	: valorDespesasReal3ExercCapitalAtual,
  desesasCapitalAnt1  	: valorDespesasReal3ExercCapitalAnt1,
  desesasCapitalAnt2  	: valorDespesasReal3ExercCapitalAnt2,
  desesasCapitalAnt3  	: valorDespesasReal3ExercCapitalAnt3,
  totalAtual 			: valorDespesasReal3ExercCorrentesAtual + valorDespesasReal3ExercCapitalAtual,
  totalAnt1  			: valorDespesasReal3ExercCorrentesAnt1 + valorDespesasReal3ExercCapitalAnt1,
  totalAnt2  			: valorDespesasReal3ExercCorrentesAnt2 + valorDespesasReal3ExercCapitalAnt2,
  totalAnt3  			: valorDespesasReal3ExercCorrentesAnt3 + valorDespesasReal3ExercCapitalAnt3
]

despesaAutorizada = [
  creditosOrcamentarios : valorDespesaFixada,
  creditosSuplementares : valorCreditosSuplementares,
  creditosEspeciais     : valorCreditosEspeciais,
  reducoes              : valorCreditosOrcamentariosReducoes,
  total                 : (valorDespesaFixada + valorCreditosSuplementares + valorCreditosEspeciais) - valorCreditosOrcamentariosReducoes
]

despesaRealizada = [
  orcamentaria  : valorDespesasReal3ExercCorrentesAtual + valorDespesasReal3ExercCapitalAtual,
  despesaAMenor : ((valorDespesaFixada + valorCreditosSuplementares + valorCreditosEspeciais) - valorCreditosOrcamentariosReducoes) - (valorDespesasReal3ExercCorrentesAtual + valorDespesasReal3ExercCapitalAtual)
]

receitaArrecadada = [
  receitaPrevista : valorReceitaValorTotalOrcado,
  receitaAMenor   : valorReceitaValorTotalArrecadado - valorReceitaValorTotalOrcado
]

receitaOrcamentaria = [
  receita        : valorReceitasOrcamentarias,
  transferencias : valorReceitasOrcamentariasTransf
]

receitaExtraOrcamentaria = [
  depositosRestituiveis         : valorReceitasExtraValorDepositos,
  inscricaoRestosNaoProcessados : valorRestosNãoProcessados,
  inscricaoRestosProcessados    : valorRestosProcessados,
  ajustesFinanceiros            : valorReceitasExtraAjustesFinanceiros
]

despesaOrcamentaria = [
  despesa        : valorDespesasOrcamentarias,
  transferencias : valorDespesasOrcamentariasTransf
]

despesaExtraOrcamentaria = [
  depositosRestituiveis     : valorDespesasExtraValorDepositos,
  restosNaoProcessadosPagos : valorDespesasExtraRestosNPP,
  restosProcessadosPagos    : valorDespesasExtraRestosPP,
  ajustesFinanceiros        : valorDespesasExtraAjustesFinanceiros
]

dividaFundada = [
  saldoExercicioAnterior : listDividasPublicas.saldoAnterior.sum() ?: 0,
  novaFormacaoDivida     : listDividasPublicas.emissao.sum() ?: 0,
  amorticazaoVerificadaExercicio : listDividasPublicas.resgate.sum() ?: 0,
  saldoExercicioSeguinte : listDividasPublicas.saldo.sum() ?: 0
]

dividaFlutuante = [
  restosAPagar         : valorRestosPagarQ3, 
  servicosDividaAPagar : valorTotalServicosDividaQ3, 
  deposito             : valorTotalDepositosQ3, 
  debitosTesouraria    : valorDebitoTesouraria, 
  total                : valorRestosPagarQ3 + valorTotalServicosDividaQ3 + valorTotalDepositosQ3, 
  
  saldoExercicioAnterior : valorTotalGeralAnterior, 
  novaFormacaoDivida     : valorTotalGeralQ1, 
  amortizacaoExercicio   : valorTotalGeralQ2, 
  saldoExercicioAtual    : valorTotalGeralQ3 
]

//imprimir 'passou'

registro = [
  numeroLei: numeroLei,
  dataLei: dataLei,
  dataLeiMesExtenso: dataLei?.nomeMes,
  
  creditosAdicionais: creditosAdicionais,
  
  receitas: listReceitas,
  receitaValorTotalOrcado: valorReceitaValorTotalOrcado,
  receitaValorTotalArrecadado: valorReceitaValorTotalArrecadado,
  receitasUltimos3Exercicios: receitasUltimos3Exercicios,
  percentualTransferenciasAtual: valorReceitaValorTotalArrecadado > 0 ? (receitasUltimos3Exercicios.transferenciasAtual * 100) / valorReceitaValorTotalArrecadado : 0,
  
  despesas: listDespesas,
  despesaValorTotalAutorizada: valorDespesaFixada,
  despesaValorTotalRealizada: valorDespesasOrcamentarias,
  despesaValorOutrasDespesasCorrentes: valorOutrasDespesasCorrentes,
  despesaPercentualOutrasDespesasCorrentes: valorDespesasOrcamentarias > 0 ? (valorOutrasDespesasCorrentes * 100) / valorDespesasOrcamentarias : 0,
  despesasRealizadas: despesasRealizadas,
  despesaAutorizada: despesaAutorizada,
  despesaRealizada: despesaRealizada,
  
  receitaArrecadada: receitaArrecadada,
  saldosInicioExercicio: 0.0,
  receitaOrcamentaria: receitaOrcamentaria,
  receitaExtraOrcamentaria: receitaExtraOrcamentaria,
  totalReceitas: valorReceitasOrcamentarias + valorReceitasOrcamentariasTransf + valorReceitasExtraValorDepositos + valorRestosNãoProcessados + valorRestosProcessados + valorReceitasExtraAjustesFinanceiros,
  
  despesaOrcamentaria: despesaOrcamentaria,
  despesaExtraOrcamentaria: despesaExtraOrcamentaria,
  saldoFinalAno: 0.0,
  totalDespesas: valorDespesasOrcamentarias + valorDespesasOrcamentarias + valorDespesasExtraValorDepositos + valorDespesasExtraRestosNPP + valorDespesasExtraRestosPP + valorDespesasExtraAjustesFinanceiros,
  
  dividaFundada: dividaFundada,
  dividaFlutuante: dividaFlutuante,
  
  variacoesPatrimoniaisAumentativas: listVPA,
  variacoesPatrimoniaisDiminutivas: listVPD,
  totalVariacoesAumentativas: saldoAtualVPA,
  totalVariacoesDiminutivas: saldoAtualVPD,
  resultadoPatrimonial: saldoAtualVPA - saldoAtualVPD,
  
  balanPatrimAtivoCirculante: dadosBalancoPatrimonial.listaAtivoCirculante.flatten(),
  balanPatrimAtivoNaoCirculante: dadosBalancoPatrimonial.listaAtivoNaoCirculante.flatten(),
  balanPatrimTotalAtivo: dadosBalancoPatrimonial.somavalorAtivo[0],
  balanPatrimPassivoCirculante: dadosBalancoPatrimonial.listaPassivoCirculante.flatten(),
  balanPatrimPassivoNaoCirculante: dadosBalancoPatrimonial.listaPassivoNaoCirculante.flatten(),
  balanPatrimTotalPassivo: dadosBalancoPatrimonial.somavalorPassivo[0],
  balanPatrimLiquido: dadosBalancoPatrimonial.somavalorAtivo[0] - dadosBalancoPatrimonial.somavalorPassivo[0],
  
  balanPatrimTotal: dadosBalancoPatrimonial.somavalorAtivo[0] + dadosBalancoPatrimonial.somavalorPassivo[0],
  balanPatrimAtivoFinanceiro: dadosBalancoPatrimonial.valorAtivoFinanceiro[0],
  balanPatrimAtivoPermanente: dadosBalancoPatrimonial.valorAtivoPermanente[0],
  balanPatrimPassivoFinanceiro: dadosBalancoPatrimonial.valorPassivoFinanceiro[0],
  balanPatrimPassivoPermanente: dadosBalancoPatrimonial.valorPassivoPermanente[0],
  balanPatrimSaldoPatrimonial: dadosBalancoPatrimonial.saldoPatrimonial[0],
  
  notaExplicativa: notaExplicativa,
  listaAssinaturas: listaAssinaturas,
  siaficIdentificacao: siaficIdentificacao,
]

//imprimir 'registro: ' + registro

fonte.inserirLinha(registro);

//FUNÇÕES RESERVADAS
def getDataUltimoDiaMes(mes, ano){ 
  mes = Integer.valueOf(String.valueOf(mes))
  ano = Integer.valueOf(String.valueOf(ano))
  if(mes == 12){
    ultimoDia = Datas.data(ano,mes,31)
  }else{
    ultimoDia = (Datas.data(ano,(mes+1),1) - 1.dia)
  }
  return ultimoDia
}

retornar fonte;
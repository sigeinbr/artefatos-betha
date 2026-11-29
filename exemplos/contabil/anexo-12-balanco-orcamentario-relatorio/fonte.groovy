utilitarios = Scripts.utilitarios_contabil_cloud.importar()
def siaficIdentificacao = utilitarios.siaficIdentificacao()

def isReceita = true;
def isDespesa = true;
def isRestos = true;

positivoNegativo = { tipo, valor -> 
  if(tipo == "NEGATIVO") {
    valor = (valor*-1)
  }
  return valor
}

def ajustaDescricao = { desc ->
  switch(desc){
    case "  JUROS E ENCARGOS DA DIVIDA": desc = "  JUROS E ENCARGOS DA DÍVIDA"; break;
    case "  INVERSOES FINANCEIRAS": desc = "  INVERSÕES FINANCEIRAS"; break;
    case "  AMORTIZACAO DA DIVIDA": desc = "  AMORTIZAÇÃO DA DÍVIDA"; break;
  }
  return desc 
}

p_exercicio = parametros.exercicio.valor;
p_mesFim = parametros.mes.valor;
p_mesFim = Integer.valueOf(p_mesFim);
demonstracaoNivel = 2;
consolidado = parametros.consolidado.valor;
entidade = parametros.entidade?.valor?:"";
p_tipoRecurso = parametros.p_tipoRecurso?.selecionado?.valor?:"TODOS";
p_recurso = parametros.p_recurso.valor?:null;
assinatura = parametros.assinatura?.valor?:"";
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

if(p_recurso) { p_recurso = ("" + p_recurso).expressao(~/[\[\]]/).substituirPor(""); }

listaEntidades = [];
entidadesNomes = "";
if(consolidado == "N" && entidade != ""){
  entid = Dados.contabilidade.v1.entidades
  percorrer(entid.busca(campos:"nome",criterio:"id in ($entidade)")){ e ->
    if(entidadesNomes.tamanho > 0){entidadesNomes +=" / "}else{ entidadesNomes += "Entidades: "}
    entidadesNomes+= e.nome.maiusculo;
    listaEntidades.add(e.id)
  }
}else{
  entidadesNomes = "Consolidado"
  listaEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id", criterio: "id > 0").collect{ it.id };
}

def uf = Dados.contabilidade.v1.entidades.busca(criterio: "id in ($contextoExecucao.idEntidade)", campos: "uf", primeiro : true).uf;

esquema = [
  balancoOrcamentarioReceitas: Esquema.lista(Esquema.objeto([
    numeroNatureza: Esquema.caracter,
    descricaoNatureza: Esquema.caracter,
    valorPrevisao: Esquema.numero,
    valorPrevisaoAtualizada: Esquema.numero,
    valorRealizado: Esquema.numero,
    saldoTotalReceita: Esquema.numero
  ])),
  subTotalReceitaPrevisao: Esquema.numero,
  subTotalReceitaPrevisaoAtualizada: Esquema.numero,
  subTotalReceitaRealizada: Esquema.numero,
  subTotalReceitaSaldo: Esquema.numero,
  operacaoCreditoRefinanciamentoReceitas: Esquema.lista(Esquema.objeto([
    posicao: Esquema.inteiro,
    descricao: Esquema.caracter,
    valorPrevisao: Esquema.numero,
    valorPrevisaoAtualizada: Esquema.numero,
    valorRealizado: Esquema.numero,
    saldoTotal: Esquema.numero
  ])),
  balancoOrcamentarioDespesas: Esquema.lista(Esquema.objeto([
    numeroNatureza: Esquema.caracter,
    descricaoNatureza: Esquema.caracter,
    dotacaoInicial: Esquema.numero,
    dotacaoAtualizada: Esquema.numero,
    valorEmpenhado: Esquema.numero,
    valorLiquidado: Esquema.numero,
    valorPago: Esquema.numero,
    saldoTotalDespesa: Esquema.numero
  ])),
  amortizacaoDivida: Esquema.lista(Esquema.objeto([
    posicao: Esquema.inteiro,
    descricao: Esquema.caracter,
    valorDotacaoInicial: Esquema.numero,
    valorDotacaoAtualizada: Esquema.numero,
    valorEmpenhado: Esquema.numero,
    valorLiquidado: Esquema.numero,
    valorPago: Esquema.numero,
    valorSaldoDotacao: Esquema.numero
  ])),
  subTotalRefinanciamentoPrevisao: Esquema.numero,
  subTotalRefinanciamentoPrevisaoAtualizada: Esquema.numero,
  subTotalRefinanciamentoRealizada: Esquema.numero,
  subTotalRefinanciamentoSaldo: Esquema.numero,
  listaQuadroRestosNaoProcessados: Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    descricao: Esquema.caracter,
    inscritosEmExerciciosAnterioresF: Esquema.numero,
    inscritosEm31DezembroG: Esquema.numero,
    liquidadosH: Esquema.numero,
    pagosI: Esquema.numero,
    canceladosJ: Esquema.numero,
    saldoRestoNaoProcessadosK: Esquema.numero
  ])),
  listaQuadroRestosNaoProcessadosLiquidados: Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    descricao: Esquema.caracter,
    inscritosEmExerciciosAnterioresA: Esquema.numero,
    inscritosEm31DezembroB: Esquema.numero,
    pagosC: Esquema.numero,
    canceladosD: Esquema.numero,
    saldoRPProcessadosE: Esquema.numero
  ])),
  totalRestosPagarNaoProcessadosEmExerciciosAnteriores: Esquema.numero,
  totalRestosPagarNaoProcessadosInscritosEm31Dezembro: Esquema.numero,
  totalRestosPagarNaoProcessadosLiquidados: Esquema.numero,
  totalRestosPagarNaoProcessadosPagos: Esquema.numero,
  totalRestosPagarNaoProcessadosCancelados: Esquema.numero,
  totalRestosPagarNaoProcessadosSaldoRestoNaoProcessado: Esquema.numero,
  totalRestosPagarNaoProcessadosLiquidadosInscritosEmExerciciosAnteriores: Esquema.numero,
  totalRestosPagarNaoProcessadosLiquidadosInscritosEm31Dezembro: Esquema.numero,
  totalRestosPagarNaoProcessadosLiquidadosPagos: Esquema.numero,
  totalRestosPagarNaoProcessadosLiquidadosCancelados: Esquema.numero,
  totalRestosPagarNaoProcessadosLiquidadosSaldoRPProcessados: Esquema.numero,
  defitDotacaoInicial: Esquema.numero,
  defitDotacaoAtualizada: Esquema.numero,
  defitDotacaoEmpenhada: Esquema.numero,
  defitSaldo: Esquema.numero,
  totalVIIPrevisao: Esquema.numero,
  totalVIIPrevisaoAtualizada: Esquema.numero,
  totalVIIRealizada: Esquema.numero,
  totalVIISaldo: Esquema.numero,
  subTotalDespesaDotacaoInicial: Esquema.numero,
  subTotalDespesaDotacaoAtualizada: Esquema.numero,
  subTotalDespesaEmpenhada: Esquema.numero,
  subTotalDespesaLiquidada: Esquema.numero,
  subTotalDespesaPaga: Esquema.numero,
  subTotalDespesaSaldoDotacao: Esquema.numero,
  subTotalRefinanciamentoXVPrevisaoInicial: Esquema.numero,
  subTotalRefinanciamentoXVPrevisaoAtualizada: Esquema.numero,
  subTotalRefinanciamentoXVEmpenhada: Esquema.numero,
  subTotalRefinanciamentoXVLiquidada: Esquema.numero,
  subTotalRefinanciamentoXVPaga: Esquema.numero,
  subTotalRefinanciamentoXVSaldo: Esquema.numero,
  superavitDotacaoInicial: Esquema.numero,
  superavitDotacaoAtualizada: Esquema.numero,
  superavitDotacaoEmpenhada: Esquema.numero,
  superavitDotacaoLiquidada: Esquema.numero,
  superavitDotacaoPaga: Esquema.numero,
  superavitSaldo: Esquema.numero,
  totalXVIIDotacaoInicial: Esquema.numero,
  totalXVIIdotacaoAtualizada: Esquema.numero,
  totalXVIIDotacaoEmpenhada: Esquema.numero,
  totalXVIIDotacaoLiquidada: Esquema.numero,
  totalXVIIDotacaoPaga: Esquema.numero,
  totalXVIISaldo: Esquema.numero,
  entidadesNomes: Esquema.caracter,
  superavitCreditoOrcamentario: Esquema.numero,
  reaberturaCreditoOrcamentario: Esquema.numero,
  totalExercicioAnterioresAtualizada: Esquema.numero,
  totalExercicioAnterioresAte: Esquema.numero,
  totalRecArrecAtuExercAnt: Esquema.numero,
  totalRecArrecRealExercAnt: Esquema.numero,
  reservaRPPSValorDotacaoInicial: Esquema.numero,
  reservaRPPSValorDotacaoAtualizada: Esquema.numero,
  reservaRPPSValorEmpenhado: Esquema.numero,
  reservaRPPSValorLiquidado: Esquema.numero,
  reservaRPPSValorPago: Esquema.numero,
  saldoRevervaRPPS: Esquema.numero,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ])
];

fonte = Dados.dinamico.v2.novo(esquema);

// LISTA ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

/*
VARIAVEIS DO QUADRO DO REFINANCIAMENTO
*/
descricaoOperacaoCredito = "OPERAÇÕES DE CRÉDITO / REFINANCIAMENTO  (IV)";
valorOperacaoCreditoPrevisao = 0.0;
valorOperacaoCreditoPrevisaoAtualizada = 0.0;
valorOperacaoCreditoRealizado = 0.0;

descricaoOperacaoCreditoMercadoInterno = " OPERAÇÕES DE CRÉDITO INTERNAS";
valorOperacaoCreditoMercadoInternoPrevisao = 0.0;
valorOperacaoCreditoMercadoInternoPrevisaoAtualizada = 0.0;
valorOperacaoCreditoMercadoInternoRealizado = 0.0;

descricaoMobiliaria = "  MOBILIÁRIA";
valorMobiliariaPrevisao = 0.0;
valorMobiliariaPrevisaoAtualizada = 0.0;
valorMobiliariaRealizado = 0.0;

descricaoContratual = "  CONTRATUAL";
valorContratualPrevisao = 0.0;
valorContratualPrevisaoAtualizada = 0.0;
valorContratualRealizado = 0.0;

descricaoOperacaoCreditoMercadoExterno = " OPERAÇÕES DE CRÉDITO EXTERNAS";
valorOperacaoCreditoMercadoExternoPrevisao = 0.0;
valorOperacaoCreditoMercadoExternoPrevisaoAtualizada = 0.0;
valorOperacaoCreditoMercadoExternoRealizado = 0.0;

descricaoMobiliariaExterno = "  MOBILIÁRIA";
valorMobiliariaExternoPrevisao = 0.0;
valorMobiliariaExternoPrevisaoAtualizada = 0.0;
valorMobiliariaExternoRealizado = 0.0;		

descricaoContratualExterno = "  CONTRATUAL";
valorContratualExternoPrevisao = 0.0;
valorContratualExternoPrevisaoAtualizada = 0.0;
valorContratualExternoRealizado = 0.0;	

/*QUADRO DA AMORTIZAÇÃO DA DIVIDA*/
// AMORTIZAÇÃO DA DÍVIDA / REFINANCIAMENTO (XIV)
descricaoAmortizacaoDividaInternaDividaMobiliaria = "  DÍVIDA MOBILIÁRIA";
amortizacaoDividaInternaDividaMobiliariaDotacaoInicial = 0.0;
amortizacaoDividaInternaDividaMobiliariaDotacaoAtualizada = 0.0;
amortizacaoDividaInternaDividaMobiliariaEmpenhada = 0.0;
amortizacaoDividaInternaDividaMobiliariaLiquidada = 0.0;
amortizacaoDividaInternaDividaMobiliariaPaga = 0.0;
amortizacaoDividaInternaDividaMobiliariaSaldoDotacao = 0.0;

descricaoAmortizacaoDividaInternaOutrasDividas = "  OUTRAS DÍVIDAS";
amortizacaoDividaInternaOutrasDividasDotacaoInicial = 0.0;
amortizacaoDividaInternaOutrasDividasDotacaoAtualizada = 0.0;
amortizacaoDividaInternaOutrasDividasEmpenhada = 0.0;
amortizacaoDividaInternaOutrasDividasLiquidada = 0.0;
amortizacaoDividaInternaOutrasDividasPaga = 0.0;
amortizacaoDividaInternaOutrasDividasSaldoDotacao = 0.0;

descricaoAmortizacaoDividaExternaDividaMobiliaria = "  DÍVIDA MOBILIÁRIA";
amortizacaoDividaExternaDividaMobiliariaDotacaoInicial = 0.0;
amortizacaoDividaExternaDividaMobiliariaDotacaoAtualizada = 0.0;
amortizacaoDividaExternaDividaMobiliariaEmpenhada = 0.0;
amortizacaoDividaExternaDividaMobiliariaLiquidada = 0.0;
amortizacaoDividaExternaDividaMobiliariaPaga = 0.0;
amortizacaoDividaExternaDividaMobiliariaSaldoDotacao = 0.0;

descricaoAmortizacaoDividaExternaOutrasDividas = "  OUTRAS DÍVIDAS"
amortizacaoDividaExternaOutrasDividasDotacaoInicial = 0.0;
amortizacaoDividaExternaOutrasDividasDotacaoAtualizada = 0.0;
amortizacaoDividaExternaOutrasDividasEmpenhada = 0.0;
amortizacaoDividaExternaOutrasDividasLiquidada = 0.0;
amortizacaoDividaExternaOutrasDividasPaga = 0.0;
amortizacaoDividaExternaOutrasDividasSaldoDotacao = 0.0;

descricaoAmortizacaoDividaInterna = " AMORTIZAÇÃO DA DÍVIDA INTERNA";
amortizacaoDividaInternaDotacaoInicial = 0.0;
amortizacaoDividaInternaDotacaoAtualizada = 0.0;
amortizacaoDividaInternaEmpenhada = 0.0;
amortizacaoDividaInternaLiquidada = 0.0;
amortizacaoDividaInternaPaga = 0.0;
amortizacaoDividaInternaSaldoDotacao = 0.0;

descricaoAmortizacaoDividaExterna = " AMORTIZAÇÃO DA DÍVIDA EXTERNA";
amortizacaoDividaExternaDotacaoInicial = 0.0;
amortizacaoDividaExternaDotacaoAtualizada = 0.0;
amortizacaoDividaExternaEmpenhada = 0.0;
amortizacaoDividaExternaLiquidada = 0.0;
amortizacaoDividaExternaPaga = 0.0;
amortizacaoDividaExternaSaldoDotacao = 0.0;

descricaoAmortizacaoDivida = "AMORTIZAÇÃO DA DÍVIDA / REFINANCIAMENTO (XII)";
amortizacaoDividaDotacaoInicial = 0.0;
amortizacaoDividaDotacaoAtualizada = 0.0;
amortizacaoDividaEmpenhada = 0.0;
amortizacaoDividaLiquidada = 0.0;
amortizacaoDividaPaga = 0.0;
amortizacaoDividaSaldoDotacao = 0.0;

/*
VARIAVEIS SUBTOTAL RECEITA
*/
subTotalReceitaPrevisao = 0.0;
subTotalReceitaPrevisaoAtualizada = 0.0;
subTotalReceitaRealizada = 0.0;
subTotalReceitaSaldo = 0.0;

// total quadro listaQuadroRestosNaoProcessados
totalRestosPagarNaoProcessadosEmExerciciosAnteriores = 0.0;
totalRestosPagarNaoProcessadosInscritosEm31Dezembro = 0.0;
totalRestosPagarNaoProcessadosLiquidados = 0.0;
totalRestosPagarNaoProcessadosPagos = 0.0;
totalRestosPagarNaoProcessadosCancelados = 0.0;
totalRestosPagarNaoProcessadosSaldoRestoNaoProcessado = 0.0;

//
totalRestosPagarNaoProcessadosLiquidadosInscritosEmExerciciosAnteriores = 0.0;
totalRestosPagarNaoProcessadosLiquidadosInscritosEm31Dezembro = 0.0;
totalRestosPagarNaoProcessadosLiquidadosPagos = 0.0;
totalRestosPagarNaoProcessadosLiquidadosCancelados = 0.0;
totalRestosPagarNaoProcessadosLiquidadosSaldoRPProcessados = 0.0;

/*
DEFIT (VII)
*/
defitDotacaoInicial = 0.0;
defitDotacaoAtualizada = 0.0;
defitDotacaoEmpenhada = 0.0;
defitSaldo = 0.0;

totalVIIPrevisao = 0.0;
totalVIIPrevisaoAtualizada = 0.0;
totalVIIRealizada = 0.0;
totalVIISaldo = 0.0;

/*
SUPERAVIT (XVI)
*/
superavitPrevisaoInicial = 0.0;
superavitPrevisaoAtualizada = 0.0;
superavitReceitasArealizadas = 0.0;
superavitSaldo = 0.0;

totalXVIIDotacaoInicial = 0.0;
totalXVIIdotacaoAtualizada = 0.0;
totalXVIIDotacaoEmpenhada = 0.0;
totalXVIIDotacaoLiquidada = 0.0;
totalXVIIDotacaoPaga = 0.0;
totalXVIISaldo = 0.0;

/*
RESERVA DE CONTIGENCIA E RESERVA DO RPPS
*/
descricaoReservaContigencia = "RESERVA DE CONTINGÊNCIA (X)";
reservaContingenciaValorDotacaoInicial = 0.0;
reservaContingenciaValorDotacaoAtualizada = 0.0;
reservaContingenciaValorEmpenhado = 0.0;
reservaContingenciaValorLiquidado = 0.0;
reservaContingenciaValorPago = 0.0;

descricaoReservaRPPS = "RESERVA DO RPPS";
reservaRPPSValorDotacaoInicial = 0.0;
reservaRPPSValorDotacaoAtualizada = 0.0;
reservaRPPSValorEmpenhado = 0.0;
reservaRPPSValorLiquidado = 0.0;
reservaRPPSValorPago = 0.0;

/*
TOTALIZADOR RECURSOS ARRECADADOS EM EXERCICIOS ANTERIORES
*/
totalRecArrecAtuExercAnt = 0.00
totalRecArrecRealExercAnt = 0.00


/* QUADRO RECEITA ORÇAMENTÁRIA */
mapaReceitas = [:];

//* @CON-125152: Alterado para que a chave da receita seja efetuada com base no numero da natureza
listReceitas = [];
listReceitas << [ numeroNatureza: "10", descricao: "Receitas Correntes (I)" ]
listReceitas << [ numeroNatureza: "11", descricao: "  Impostos, Taxas e Contribuições de Melhoria" ]
listReceitas << [ numeroNatureza: "12", descricao: "  Receita de Contribuições" ]
listReceitas << [ numeroNatureza: "13", descricao: "  Receita Patrimonial" ]
listReceitas << [ numeroNatureza: "14", descricao: "  Receita Agropecuária" ]
listReceitas << [ numeroNatureza: "15", descricao: "  Receita Industrial" ]
listReceitas << [ numeroNatureza: "16", descricao: "  Receita de Serviços" ]
listReceitas << [ numeroNatureza: "17", descricao: "  Transferências Correntes" ]
listReceitas << [ numeroNatureza: "19", descricao: "  Outras Receitas Correntes" ]
listReceitas << [ numeroNatureza: "20", descricao: "Receitas de Capital (II)" ]
listReceitas << [ numeroNatureza: "21", descricao: "  Operações de Crédito" ]
listReceitas << [ numeroNatureza: "22", descricao: "  Alienação de Bens" ]
listReceitas << [ numeroNatureza: "23", descricao: "  Amortizações de Empréstimos" ]
listReceitas << [ numeroNatureza: "24", descricao: "  Transferências de Capital" ]
listReceitas << [ numeroNatureza: "29", descricao: "  Outras Receitas de Capital" ]


for(desc in listReceitas){
  chave = [ numeroNatureza: desc.numeroNatureza ];
  mapaReceitas[chave] = [
    descNatureza: desc.descricao.toUpperCase(),
    numeroNatureza: desc.numeroNatureza,
    valorPrevisao: 0.0,
    valorPrevisaoAtualizada: 0.0,
    valorRealizado: 0.0 
  ]
}


if(isReceita) {

  if(consolidado == "S" || (consolidado == "N" && entidade == "")){
    criteriosReceitas = "exercicio.ano = $p_exercicio" 
  }else{
    criteriosReceitas = "exercicio.ano = $p_exercicio and entidade.id in ($entidade)" 
  }

  if(p_tipoRecurso == "ORDINARIO") {
    criteriosReceitas += " and recurso.tipo = 'ORDINARIO'";
  }else if(p_tipoRecurso == "VINCULADO") {
    criteriosReceitas += " and recurso.tipo = 'VINCULADO'";
  }

  if(p_recurso) {
    criteriosReceitas += " and recurso.id in ($p_recurso)";
  }

  camposReceitas = "receita.natureza(numero, descricao, tipo, nivel), valorPrevisto, valorAlteracao, valorRealizado, recurso(numero, descricao), mes, entidade(id, nome), naturezaNivel1(id,numero, descricao, tipo), naturezaNivel2(id,numero, descricao, tipo), naturezaNivel3(id,numero, descricao, tipo),";
  camposReceitas += "naturezaNivel4(id,numero, descricao, tipo),naturezaNivel5(id,numero, descricao, tipo),naturezaNivel6(id,numero, descricao, tipo),naturezaNivel7(id,numero, descricao, tipo),naturezaNivel8(id,numero, descricao, tipo),naturezaNivel9(id,numero, descricao, tipo),naturezaNivel10(id,numero, descricao, tipo)"

  ordenacaoReceitas = "receita.natureza.numero asc, deducaoExercicio.id desc, recurso.id asc";

  for(newMes in 1..p_mesFim){

    newCriterio = criteriosReceitas.concat(" and mes = $newMes")

    bReceitas = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita.busca(criterio: newCriterio, campos: camposReceitas, ordenacao: ordenacaoReceitas);

    for(bR in bReceitas){

      geraOperacaoCredito = "true";
      // regra para não gerar dentro do quadro de receitas valor para as mascaras de natureza da receita 211101,211406,212201,212307
      if(bR.receita.natureza.numero.subTexto(0,6) in ["211101","211406","212201","212307"]){ geraOperacaoCredito = "false" }

      // RECURSOS ARRECADADOS EM EXERCICIOS ANTEREIORES
      if(bR.receita.natureza.numero =~/^999.*/){
        totalRecArrecAtuExercAnt += (bR.valorPrevisto + bR.valorAlteracao)
        totalRecArrecRealExercAnt += bR.valorRealizado
        continue
      }

      // Percorre cada nível da linha do balancete da receita
      //percorrer(de: 1, ate: 3) { i -> // alterado para funcionar no segundo nível conforme conversar com allan
      for(i in 1..demonstracaoNivel) {
        // verifica se o registro em questão vai gerar valor para a linha Operação de Crédito
        if(geraOperacaoCredito == "false"){break;}
        // continuar a geração das linhas
        if(i == 1) {
          if(bR.naturezaNivel1.id == 0){
            continue;
          }else{
            switch(bR.naturezaNivel1.numero != null){
              case{bR.naturezaNivel1.numero.subTexto(0,1) =~/^1.*/}:
                descNatureza = "RECEITAS CORRENTES (I)"
                numeroNatureza = bR.naturezaNivel1.numero.take(2)
              break;
              case{bR.naturezaNivel1.numero.subTexto(0,1) =~/^2.*/}:
                descNatureza = "RECEITAS DE CAPITAL (II)"
                numeroNatureza = bR.naturezaNivel1.numero.take(2)
              break;
              case{bR.naturezaNivel1.numero.subTexto(0,1) =~/^7.*/}:
                descNatureza = "RECEITAS CORRENTES (I)"
                numeroNatureza = bR.naturezaNivel1.numero.take(2).replaceFirst("^7", "1")
              break;
              case{bR.naturezaNivel1.numero.subTexto(0,1) =~/^8.*/}:
                descNatureza = "RECEITAS DE CAPITAL (II)"
                numeroNatureza = bR.naturezaNivel1.numero.take(2).replaceFirst("^8", "2")
              break;
            }
          }

          subTotalReceitaPrevisao = subTotalReceitaPrevisao + bR.valorPrevisto;
          subTotalReceitaPrevisaoAtualizada = subTotalReceitaPrevisaoAtualizada + (bR.valorAlteracao + bR.valorPrevisto);
          subTotalReceitaRealizada = subTotalReceitaRealizada + bR.valorRealizado;
          subTotalReceitaSaldo = subTotalReceitaSaldo + (bR.valorRealizado - (bR.valorAlteracao + bR.valorPrevisto));
        }
        if(i == 2) {
          if(bR.naturezaNivel2.id == 0){
            continue;
          }else{
            numeroNatureza = bR.naturezaNivel2.numero; 
            descNatureza = Caracteres.repetir(" ", 2) + bR.naturezaNivel2.descricao.toUpperCase().replaceAll(/CONTRIBUI[CÇ][OÕ]ES/,"CONTRIBUIÇÕES").replace("TRANSFERENCIAS","TRANSFERÊNCIAS");
            switch(bR.naturezaNivel2.numero.subTexto(0,1) =~/^[78].*/){
              case{bR.naturezaNivel2.numero.subTexto(0,1) =~/^7.*/}:
                numeroNatureza = bR.naturezaNivel2.numero.take(2).replaceFirst("^7", "1")
                descNatureza = "  ".concat(bR.naturezaNivel2.descricao.toUpperCase())
              break;
              case{bR.naturezaNivel2.numero.subTexto(0,1) =~/^8.*/}:
                numeroNatureza = bR.naturezaNivel2.numero.take(2).replaceFirst("^8", "2")
                descNatureza = "  ".concat(bR.naturezaNivel2.descricao.toUpperCase())
              break;
            }
          }
        }

        valorPrevisao = bR.valorPrevisto;
        valorAlteracao = bR.valorAlteracao;
        valorReceitas = bR.valorRealizado;
        valorPrevisaoAtualizada = 0.0;
        valorPrevisaoAtualizada = (valorPrevisao + valorAlteracao);

        grupo = [ numeroNatureza: numeroNatureza.take(2) ];

        if(mapaReceitas[grupo]) {
          mapaReceitas[grupo] << [
            valorPrevisao: mapaReceitas[grupo].valorPrevisao + valorPrevisao,
            valorPrevisaoAtualizada: mapaReceitas[grupo].valorPrevisaoAtualizada + valorPrevisaoAtualizada,
            valorRealizado: mapaReceitas[grupo].valorRealizado + valorReceitas
          ];
        }else{
          mapaReceitas[grupo] = [
            descNatureza: descNatureza,
            numeroNatureza: numeroNatureza,
            valorPrevisao: valorPrevisao,
            valorPrevisaoAtualizada: valorPrevisaoAtualizada,
            valorRealizado: valorReceitas
          ];
        }
      }

      /* QUADRO DO REFINANCIAMENTO */
      // Operações de Crédito - Mercado Interno
      // Mobiliária
      if(bR.receita.natureza.numero.subTexto(0,8) == "21110021"){
        valorMobiliariaPrevisao = valorMobiliariaPrevisao + bR.valorPrevisto;
        valorMobiliariaPrevisaoAtualizada = valorMobiliariaPrevisaoAtualizada + (bR.valorAlteracao + bR.valorPrevisto);
        valorMobiliariaRealizado = valorMobiliariaRealizado + bR.valorRealizado;
      }
      // Contratual
      if(bR.receita.natureza.numero.subTexto(0,8) == "21180161"){
        valorContratualPrevisao = valorContratualPrevisao + bR.valorPrevisto;
        valorContratualPrevisaoAtualizada = valorContratualPrevisaoAtualizada + (bR.valorAlteracao + bR.valorPrevisto);
        valorContratualRealizado = valorContratualRealizado + bR.valorRealizado ;
      }
      // Operações de Crédito - Mercado Externo
      // Mobiliária
      if(bR.receita.natureza.numero.subTexto(0,8) == "21210021"){
        valorOperacaoCreditoMercadoExternoPrevisao = valorOperacaoCreditoMercadoExternoPrevisao + bR.valorPrevisto;
        valorOperacaoCreditoMercadoExternoPrevisaoAtualizada = valorOperacaoCreditoMercadoExternoPrevisaoAtualizada + (bR.valorAlteracao + bR.valorPrevisto);
        valorOperacaoCreditoMercadoExternoRealizado = valorOperacaoCreditoMercadoExternoRealizado + bR.valorRealizado;
      }
      // Contratual
      if(bR.receita.natureza.numero.subTexto(0,8) == "21280161"){
        valorMobiliariaExternoPrevisao = valorMobiliariaExternoPrevisao + bR.valorPrevisto;
        valorMobiliariaExternoPrevisaoAtualizada = valorMobiliariaExternoPrevisaoAtualizada + (bR.valorAlteracao + bR.valorPrevisto);
        valorMobiliariaExternoRealizado = valorMobiliariaExternoRealizado + bR.valorRealizado;
      }

    }

  }

}


// TOTALIZADORES DO QUADRO DE REFINANCIAMENTO
valorOperacaoCreditoMercadoInternoPrevisao = (valorMobiliariaPrevisao + valorContratualPrevisao );
valorOperacaoCreditoMercadoInternoPrevisaoAtualizada = (valorMobiliariaPrevisaoAtualizada + valorContratualPrevisaoAtualizada);
valorOperacaoCreditoMercadoInternoRealizado = (valorMobiliariaRealizado + valorContratualRealizado);
valorContratualExternoPrevisao = (valorOperacaoCreditoMercadoExternoPrevisao + valorMobiliariaExternoPrevisao);
valorContratualExternoPrevisaoAtualizada = (valorOperacaoCreditoMercadoExternoPrevisaoAtualizada + valorMobiliariaExternoPrevisaoAtualizada);
valorContratualExternoRealizado = (valorOperacaoCreditoMercadoExternoRealizado + valorMobiliariaExternoRealizado);
valorOperacaoCreditoPrevisao = (valorOperacaoCreditoMercadoInternoPrevisao + valorContratualExternoPrevisao);
valorOperacaoCreditoPrevisaoAtualizada = (valorOperacaoCreditoMercadoInternoPrevisaoAtualizada +valorContratualExternoPrevisaoAtualizada );
valorOperacaoCreditoRealizado = (valorOperacaoCreditoMercadoInternoRealizado + valorContratualExternoRealizado);


// LISTA DO QUADRO DE RECEITAS ORÇAMENTÁRIAS
listaBalancoOrcamentarioReceitas = [];
// Escreve os valores deduzidos no .csv
mapaReceitas.each{ k, v ->
  listaBalancoOrcamentarioReceitas << [
    numeroNatureza: v.numeroNatureza,
    descricaoNatureza: v.descNatureza,
    valorPrevisao: v.valorPrevisao,
    valorPrevisaoAtualizada: v.valorPrevisaoAtualizada,
    valorRealizado: v.valorRealizado,
    saldoTotalReceita: (v.valorRealizado - v.valorPrevisaoAtualizada)
  ];
}


// LISTA DO QUADRO OPERAÇÃO DE CREDITO / REFINANCIAMENTO (IV)
listaOperacaoCreditoRefinanciamento = [];
listaOperacaoCreditoRefinanciamento << [posicao:1, descricao: descricaoOperacaoCredito, valorPrevisao: valorOperacaoCreditoPrevisao,	valorPrevisaoAtualizada: valorOperacaoCreditoPrevisaoAtualizada, valorRealizado: valorOperacaoCreditoRealizado,saldoTotal: (valorOperacaoCreditoRealizado - valorOperacaoCreditoPrevisaoAtualizada) ];
listaOperacaoCreditoRefinanciamento << [posicao:2, descricao: descricaoOperacaoCreditoMercadoInterno, valorPrevisao: valorOperacaoCreditoMercadoInternoPrevisao, valorPrevisaoAtualizada: valorOperacaoCreditoMercadoInternoPrevisaoAtualizada, valorRealizado: valorOperacaoCreditoMercadoInternoRealizado, saldoTotal: (valorOperacaoCreditoMercadoInternoRealizado - valorOperacaoCreditoMercadoInternoPrevisaoAtualizada) ];
listaOperacaoCreditoRefinanciamento << [posicao:3, descricao: descricaoMobiliaria, valorPrevisao: valorMobiliariaPrevisao, valorPrevisaoAtualizada: valorMobiliariaPrevisaoAtualizada, valorRealizado: valorMobiliariaRealizado, saldoTotal: (valorMobiliariaRealizado - valorMobiliariaPrevisaoAtualizada) ];
listaOperacaoCreditoRefinanciamento << [posicao:4, descricao: descricaoContratual, valorPrevisao: valorContratualPrevisao, valorPrevisaoAtualizada: valorContratualPrevisaoAtualizada, valorRealizado: valorContratualRealizado, saldoTotal: (valorContratualRealizado - valorContratualPrevisaoAtualizada) ];
listaOperacaoCreditoRefinanciamento << [posicao:5, descricao: descricaoOperacaoCreditoMercadoExterno, valorPrevisao: valorOperacaoCreditoMercadoExternoPrevisao, valorPrevisaoAtualizada: valorOperacaoCreditoMercadoExternoPrevisaoAtualizada, valorRealizado: valorOperacaoCreditoMercadoExternoRealizado, saldoTotal: (valorOperacaoCreditoMercadoExternoRealizado - valorOperacaoCreditoMercadoExternoPrevisaoAtualizada) ];
listaOperacaoCreditoRefinanciamento << [posicao:6, descricao: descricaoMobiliariaExterno, valorPrevisao: valorMobiliariaExternoPrevisao, valorPrevisaoAtualizada: valorMobiliariaExternoPrevisaoAtualizada, valorRealizado: valorMobiliariaExternoRealizado, saldoTotal: (valorMobiliariaExternoRealizado - valorMobiliariaExternoPrevisaoAtualizada) ];
listaOperacaoCreditoRefinanciamento << [posicao:7, descricao: descricaoContratualExterno, valorPrevisao: valorContratualExternoPrevisao, valorPrevisaoAtualizada: valorContratualExternoPrevisaoAtualizada, valorRealizado: valorContratualExternoRealizado, saldoTotal: (valorContratualExternoRealizado - valorContratualExternoPrevisaoAtualizada) ];

/*
FIM DO QUADRO DE RECEITAS ORÇAMENTÁRIAS
*/


/*SUB TOTAL COM REFINANCIAMENTO*/
subTotalRefinanciamentoPrevisao = subTotalReceitaPrevisao + valorOperacaoCreditoPrevisao;
subTotalRefinanciamentoPrevisaoAtualizada = subTotalReceitaPrevisaoAtualizada + valorOperacaoCreditoPrevisaoAtualizada ;
subTotalRefinanciamentoRealizada = subTotalReceitaRealizada + valorOperacaoCreditoRealizado;
subTotalRefinanciamentoSaldo = subTotalReceitaSaldo + (valorOperacaoCreditoRealizado - valorOperacaoCreditoPrevisaoAtualizada);


/*
QUADRO DAS DESPESAS ORCAMENTARIAS
*/
mapaDespesas = [:];

listDespesas = [];
listDespesas << [descricao: "DESPESAS CORRENTES (VIII)"]
listDespesas << [descricao: "  PESSOAL E ENCARGOS SOCIAIS"]
listDespesas << [descricao: "  JUROS E ENCARGOS DA DIVIDA"]
listDespesas << [descricao: "  OUTRAS DESPESAS CORRENTES"]
listDespesas << [descricao: "DESPESAS DE CAPITAL (IX)"]
listDespesas << [descricao: "  INVESTIMENTOS"]
listDespesas << [descricao: "  INVERSOES FINANCEIRAS"]
listDespesas << [descricao: "  AMORTIZACAO DA DIVIDA"]

for (desc in listDespesas){
  chave = [descricaoNatureza: desc.descricao];
  mapaDespesas[chave] = [
    numeroNatureza: "",
    dotacaoInicial: 0.0,
    dotacaoAtualizada: 0.0,
    despesasEmpenhadas: 0.0,
    despesasLiquidadas: 0.0,
    despesasPagas: 0.0
  ]
}


subTotalDespesaDotacaoInicial = 0.0;
subTotalDespesaDotacaoAtualizada = 0.0;
subTotalDespesaEmpenhada = 0.0;
subTotalDespesaLiquidada = 0.0;
subTotalDespesaPaga = 0.0;
subTotalDespesaSaldoDotacao = 0.0;


if(isDespesa) {

  fonteDespesas = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
  camposBalDespesa = "despesa.funcao(numero), despesa.subfuncao(numero), despesa.natureza(numero), "
  camposBalDespesa += "valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago, "
  camposBalDespesa += "naturezaNivel1(id,numero,nivel,descricao), naturezaNivel2(id,numero,nivel,descricao)";

  criteriosDespesas = "exercicio.ano = $p_exercicio"

  if(p_tipoRecurso == "ORDINARIO") {
    criteriosDespesas += " and recurso.tipo = 'ORDINARIO'";
  }else if(p_tipoRecurso == "VINCULADO") {
    criteriosDespesas += " and recurso.tipo = 'VINCULADO'";
  }

  if(p_recurso) {
    criteriosDespesas += " and recurso.id in ($p_recurso)"; 
  }

  for(ent in listaEntidades){

    for(newMes in 1..p_mesFim){

      newCriterioDespesas = criteriosDespesas.concat(" and entidade.id = $ent and mes = $newMes")

      dadosMovimentacaoDespesa = fonteDespesas.busca(campos: camposBalDespesa,
                                                    criterio: newCriterioDespesas);

      for(mD in dadosMovimentacaoDespesa){

        numeroSubfuncao = mD.despesa.subfuncao.numero;
        valorDotacaoInicial = mD.valorPrevisto?:0.0;
        valorDotacaoAtualizada = (mD.valorPrevisto + mD.valorAlteracao)?:0.0; 
        valorEmpenhado = mD.valorEmpenhado?:0.0;
        valorLiquidado = mD.valorLiquidado?:0.0;
        valorPago = mD.valorPago?:0.0;
        despesaFuncao = mD.despesa.funcao.numero; 
        despesaSubFuncao = mD.despesa.subfuncao.numero; 

        geraAmortizacaoDivida = "true";
        // regra para não gerar dentro do quadro de despesas 
        if(mD.despesa.natureza.numero.subTexto(0,2) == "46" &&
          (mD.despesa.natureza.numero.subTexto(4,2) == "76" || mD.despesa.natureza.numero.subTexto(4,2) == "77" ) && 
          despesaFuncao == 28 && 
          (despesaSubFuncao == 841 || despesaSubFuncao == 842 || despesaSubFuncao == 843 || despesaSubFuncao == 844)){
          geraAmortizacaoDivida = "false"
        }

        // GERA DADOS PARA O RESERVA DE CONTIGENCIA OU RESERVA DO RPPS
        if(mD.naturezaNivel2.numero.subTexto(0,2) == "99"){
          if(despesaSubFuncao != 997){
            reservaContingenciaValorDotacaoInicial = reservaContingenciaValorDotacaoInicial + valorDotacaoInicial;
            reservaContingenciaValorDotacaoAtualizada = reservaContingenciaValorDotacaoAtualizada + valorDotacaoAtualizada;
            reservaContingenciaValorEmpenhado = reservaContingenciaValorEmpenhado + valorEmpenhado;
            reservaContingenciaValorLiquidado = reservaContingenciaValorLiquidado + valorLiquidado;
            reservaContingenciaValorPago = reservaContingenciaValorPago + valorPago;
          }else{
            if(despesaSubFuncao == 997){
              reservaRPPSValorDotacaoInicial = reservaRPPSValorDotacaoInicial + valorDotacaoInicial;
              reservaRPPSValorDotacaoAtualizada = reservaRPPSValorDotacaoAtualizada + valorDotacaoAtualizada;
              reservaRPPSValorEmpenhado = reservaRPPSValorEmpenhado + valorEmpenhado;
              reservaRPPSValorLiquidado = reservaRPPSValorLiquidado + valorLiquidado;
              reservaRPPSValorPago = reservaRPPSValorPago + valorPago;
            }
          }
        }

        // Feito dessa maneira para possibilitar gerar os níveis sintéticos para analise.
        for(i in 1..2){
          // verifica se o registro em questão vai gerar valor para a linha Operação de Crédito
          if(geraAmortizacaoDivida == "false" || mD.naturezaNivel1.numero.subTexto(0,1) == "9"){break;}

          if(i == 1) {
            if(mD.naturezaNivel1.id == 0){
              continue;
            }else{
              switch(mD.naturezaNivel1.numero != null){
                case(mD.naturezaNivel1.numero.subTexto(0,1) == "3"):
                  descNatureza = "DESPESAS CORRENTES (VIII)"
                break;
                case(mD.naturezaNivel1.numero.subTexto(0,1) == "4"):
                  descNatureza = "DESPESAS DE CAPITAL (IX)"
                break;
                default:
                  descNatureza = mD.naturezaNivel1.descricao.maiusculo()
              }
            }
            numeroNatureza = mD.naturezaNivel1.numero;
            subTotalDespesaDotacaoInicial = subTotalDespesaDotacaoInicial + valorDotacaoInicial;
            subTotalDespesaDotacaoAtualizada = subTotalDespesaDotacaoAtualizada + valorDotacaoAtualizada;
            subTotalDespesaEmpenhada = subTotalDespesaEmpenhada + valorEmpenhado;
            subTotalDespesaLiquidada = subTotalDespesaLiquidada + valorLiquidado;
            subTotalDespesaPaga = subTotalDespesaPaga + valorPago;
            subTotalDespesaSaldoDotacao = subTotalDespesaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);
          }
          if(i == 2) {
            if(mD.naturezaNivel2.id == 0){continue;}else{numeroNatureza = mD.naturezaNivel2.numero; descNatureza = Caracteres.repetir(" ", 2) + mD.naturezaNivel2.descricao;}
          }

          descNatureza = descNatureza.toUpperCase().substituir("Ã","A").substituir("Á","A").substituir("º","").substituir("Í","I").substituir("Ç","C");

          grupo = [ descricaoNatureza: descNatureza ];

          // Atribui o valor e incremenda os dados do grupo
          if(mapaDespesas[grupo]){
            mapaDespesas[grupo] = [
              numeroNatureza: numeroNatureza,
              dotacaoInicial: mapaDespesas[grupo].dotacaoInicial + valorDotacaoInicial,
              dotacaoAtualizada: mapaDespesas[grupo].dotacaoAtualizada + valorDotacaoAtualizada,
              despesasEmpenhadas: mapaDespesas[grupo].despesasEmpenhadas + valorEmpenhado,
              despesasLiquidadas: mapaDespesas[grupo].despesasLiquidadas + valorLiquidado,
              despesasPagas: mapaDespesas[grupo].despesasPagas + valorPago
            ];
          }else{
            mapaDespesas[grupo] = [
              numeroNatureza: numeroNatureza,
              dotacaoInicial: valorDotacaoInicial,
              dotacaoAtualizada: valorDotacaoAtualizada,
              despesasEmpenhadas: valorEmpenhado,
              despesasLiquidadas: valorLiquidado,
              despesasPagas: valorPago
            ];
          }
        }

        //Amortização da Dívida / Refinanciamento (XIV)
        //Dívida Mobiliária 
        if(mD.despesa.natureza.numero.subTexto(0,2) == "46" && mD.despesa.natureza.numero.subTexto(4,2) == "76" && despesaFuncao == 28 && despesaSubFuncao in [841,843]){
          amortizacaoDividaInternaDividaMobiliariaDotacaoInicial = amortizacaoDividaInternaDividaMobiliariaDotacaoInicial + valorDotacaoInicial;
          amortizacaoDividaInternaDividaMobiliariaDotacaoAtualizada = amortizacaoDividaInternaDividaMobiliariaDotacaoAtualizada + valorDotacaoAtualizada;
          amortizacaoDividaInternaDividaMobiliariaEmpenhada = amortizacaoDividaInternaDividaMobiliariaEmpenhada + valorEmpenhado;
          amortizacaoDividaInternaDividaMobiliariaLiquidada = amortizacaoDividaInternaDividaMobiliariaLiquidada + valorLiquidado;
          amortizacaoDividaInternaDividaMobiliariaPaga = amortizacaoDividaInternaDividaMobiliariaPaga + valorPago;
          amortizacaoDividaInternaDividaMobiliariaSaldoDotacao = amortizacaoDividaInternaDividaMobiliariaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);

          //Amortização da Dívida Interna
          amortizacaoDividaInternaDotacaoInicial = amortizacaoDividaInternaDotacaoInicial + valorDotacaoInicial;
          amortizacaoDividaInternaDotacaoAtualizada = amortizacaoDividaInternaDotacaoAtualizada + valorDotacaoAtualizada;
          amortizacaoDividaInternaEmpenhada = amortizacaoDividaInternaEmpenhada + valorEmpenhado;
          amortizacaoDividaInternaLiquidada = amortizacaoDividaInternaLiquidada + valorLiquidado;
          amortizacaoDividaInternaPaga = amortizacaoDividaInternaPaga + valorPago;
          amortizacaoDividaInternaSaldoDotacao = amortizacaoDividaInternaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);
        }
        //Outras Dívidas 
        if(mD.despesa.natureza.numero.subTexto(0,2) == "46" && mD.despesa.natureza.numero.subTexto(4,2) == "77" && despesaFuncao == 28 && despesaSubFuncao in [841,843]){
          amortizacaoDividaInternaOutrasDividasDotacaoInicial = amortizacaoDividaInternaOutrasDividasDotacaoInicial + valorDotacaoInicial;
          amortizacaoDividaInternaOutrasDividasDotacaoAtualizada = amortizacaoDividaInternaOutrasDividasDotacaoAtualizada + valorDotacaoAtualizada;
          amortizacaoDividaInternaOutrasDividasEmpenhada = amortizacaoDividaInternaOutrasDividasEmpenhada + valorEmpenhado;
          amortizacaoDividaInternaOutrasDividasLiquidada = amortizacaoDividaInternaOutrasDividasLiquidada + valorLiquidado;
          amortizacaoDividaInternaOutrasDividasPaga = amortizacaoDividaInternaOutrasDividasPaga + valorPago;
          amortizacaoDividaInternaOutrasDividasSaldoDotacao = amortizacaoDividaInternaOutrasDividasSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);

          //Amortização da Dívida Interna 
          amortizacaoDividaInternaDotacaoInicial = amortizacaoDividaInternaDotacaoInicial + valorDotacaoInicial;
          amortizacaoDividaInternaDotacaoAtualizada = amortizacaoDividaInternaDotacaoAtualizada + valorDotacaoAtualizada;
          amortizacaoDividaInternaEmpenhada = amortizacaoDividaInternaEmpenhada + valorEmpenhado;
          amortizacaoDividaInternaLiquidada = amortizacaoDividaInternaLiquidada + valorLiquidado;
          amortizacaoDividaInternaPaga = amortizacaoDividaInternaPaga + valorPago;
          amortizacaoDividaInternaSaldoDotacao = amortizacaoDividaInternaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);
        }

        //Dívida Mobiliária
        if(mD.despesa.natureza.numero.subTexto(0,2) == "46" && mD.despesa.natureza.numero.subTexto(4,2) == "76" && despesaFuncao == 28 && despesaSubFuncao in [842,844]){
          amortizacaoDividaExternaDividaMobiliariaDotacaoInicial = amortizacaoDividaInternaDividaMobiliariaDotacaoInicial + valorDotacaoInicial;
          amortizacaoDividaExternaDividaMobiliariaDotacaoAtualizada = amortizacaoDividaInternaDividaMobiliariaDotacaoAtualizada + valorDotacaoAtualizada;
          amortizacaoDividaExternaDividaMobiliariaEmpenhada = amortizacaoDividaInternaDividaMobiliariaEmpenhada + valorEmpenhado;
          amortizacaoDividaExternaDividaMobiliariaLiquidada = amortizacaoDividaInternaDividaMobiliariaLiquidada + valorLiquidado;
          amortizacaoDividaExternaDividaMobiliariaPaga = amortizacaoDividaInternaDividaMobiliariaPaga + valorPago;
          amortizacaoDividaExternaDividaMobiliariaSaldoDotacao = amortizacaoDividaExternaDividaMobiliariaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);

          //Amortização da Dívida Externa
          amortizacaoDividaExternaDotacaoInicial = amortizacaoDividaExternaDotacaoInicial + valorDotacaoInicial;
          amortizacaoDividaExternaDotacaoAtualizada = amortizacaoDividaExternaDotacaoAtualizada + valorDotacaoAtualizada;
          amortizacaoDividaExternaEmpenhada = amortizacaoDividaExternaEmpenhada + valorEmpenhado;
          amortizacaoDividaExternaLiquidada = amortizacaoDividaExternaLiquidada + valorLiquidado;
          amortizacaoDividaExternaPaga = amortizacaoDividaExternaPaga + valorPago;
          amortizacaoDividaExternaSaldoDotacao = amortizacaoDividaExternaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);
        }
        //Outras Dívidas
        if(mD.despesa.natureza.numero.subTexto(0,2) == "46" && mD.despesa.natureza.numero.subTexto(4,2) == "77" && despesaFuncao == 28 && despesaSubFuncao in [842,844]){
          amortizacaoDividaExternaOutrasDividasDotacaoInicial = amortizacaoDividaExternaOutrasDividasDotacaoInicial + valorDotacaoInicial;
          amortizacaoDividaExternaOutrasDividasDotacaoAtualizada = amortizacaoDividaExternaOutrasDividasDotacaoAtualizada + valorDotacaoAtualizada;
          amortizacaoDividaExternaOutrasDividasEmpenhada = amortizacaoDividaExternaOutrasDividasEmpenhada + valorEmpenhado;
          amortizacaoDividaExternaOutrasDividasLiquidada = amortizacaoDividaExternaOutrasDividasLiquidada + valorLiquidado;
          amortizacaoDividaExternaOutrasDividasPaga = amortizacaoDividaExternaOutrasDividasPaga + valorPago;
          amortizacaoDividaExternaOutrasDividasSaldoDotacao = amortizacaoDividaExternaOutrasDividasSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);

          //Amortização da Dívida Externa
          amortizacaoDividaExternaDotacaoInicial = amortizacaoDividaExternaDotacaoInicial + valorDotacaoInicial;
          amortizacaoDividaExternaDotacaoAtualizada = amortizacaoDividaExternaDotacaoAtualizada + valorDotacaoAtualizada;
          amortizacaoDividaExternaEmpenhada = amortizacaoDividaExternaEmpenhada + valorEmpenhado;
          amortizacaoDividaExternaLiquidada = amortizacaoDividaExternaLiquidada + valorLiquidado;
          amortizacaoDividaExternaPaga = amortizacaoDividaExternaPaga + valorPago;
          amortizacaoDividaExternaSaldoDotacao = amortizacaoDividaExternaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);
        }

        valorDotacaoInicial = 0.0;
        valorDotacaoAtualizada = 0.0;
        valorEmpenhado = 0.0;
        valorLiquidado = 0.0;
        valorPago = 0.0;
      }

    }

  }

}

// TOTAL DO QUADRO AMORTIZAÇÃO DA DIVIDA
amortizacaoDividaDotacaoInicial = amortizacaoDividaExternaDotacaoInicial + amortizacaoDividaInternaDotacaoInicial
amortizacaoDividaDotacaoAtualizada = amortizacaoDividaExternaDotacaoAtualizada + amortizacaoDividaInternaDotacaoAtualizada 
amortizacaoDividaEmpenhada = amortizacaoDividaExternaEmpenhada + amortizacaoDividaInternaEmpenhada 
amortizacaoDividaLiquidada = amortizacaoDividaExternaLiquidada + amortizacaoDividaInternaLiquidada 
amortizacaoDividaPaga = amortizacaoDividaExternaPaga + amortizacaoDividaInternaPaga 
amortizacaoDividaSaldoDotacao = amortizacaoDividaExternaSaldoDotacao + amortizacaoDividaInternaSaldoDotacao 

// SUBTOTAL DA DESPESA E SUB TOTAL DA AMORTIZAÇÃO DA DIVIDA

// LISTA DO QUADRO AMORTIZAÇÃO DA DÍVIDA / REFINANCIAMENTO (XIV)
listaAmortizacaoDivida = [];
listaAmortizacaoDivida << [posicao:1, descricao: descricaoAmortizacaoDivida, valorDotacaoInicial: amortizacaoDividaDotacaoInicial, valorDotacaoAtualizada: amortizacaoDividaDotacaoAtualizada, valorEmpenhado: amortizacaoDividaEmpenhada, valorLiquidado: amortizacaoDividaLiquidada, valorPago: amortizacaoDividaPaga, valorSaldoDotacao: amortizacaoDividaSaldoDotacao ];
listaAmortizacaoDivida << [posicao:2, descricao: descricaoAmortizacaoDividaInterna, valorDotacaoInicial: amortizacaoDividaInternaDotacaoInicial, valorDotacaoAtualizada: amortizacaoDividaInternaDotacaoAtualizada, valorEmpenhado: amortizacaoDividaInternaEmpenhada, valorLiquidado: amortizacaoDividaInternaLiquidada, valorPago: amortizacaoDividaInternaPaga, valorSaldoDotacao: amortizacaoDividaInternaSaldoDotacao ];
listaAmortizacaoDivida << [posicao:3, descricao: descricaoAmortizacaoDividaInternaDividaMobiliaria, valorDotacaoInicial: amortizacaoDividaInternaDividaMobiliariaDotacaoInicial,	valorDotacaoAtualizada: amortizacaoDividaInternaDividaMobiliariaDotacaoAtualizada, valorEmpenhado: amortizacaoDividaInternaDividaMobiliariaEmpenhada, valorLiquidado: amortizacaoDividaInternaDividaMobiliariaLiquidada, valorPago: amortizacaoDividaInternaDividaMobiliariaPaga, valorSaldoDotacao: amortizacaoDividaInternaDividaMobiliariaSaldoDotacao ];
listaAmortizacaoDivida << [posicao:4, descricao: descricaoAmortizacaoDividaInternaOutrasDividas, valorDotacaoInicial: amortizacaoDividaInternaOutrasDividasDotacaoInicial, valorDotacaoAtualizada: amortizacaoDividaInternaOutrasDividasDotacaoAtualizada, valorEmpenhado: amortizacaoDividaInternaOutrasDividasEmpenhada, valorLiquidado: amortizacaoDividaInternaOutrasDividasLiquidada, valorPago: amortizacaoDividaInternaOutrasDividasPaga, valorSaldoDotacao: amortizacaoDividaInternaOutrasDividasSaldoDotacao ];
listaAmortizacaoDivida << [posicao:5, descricao: descricaoAmortizacaoDividaExterna, valorDotacaoInicial: amortizacaoDividaExternaDotacaoInicial, valorDotacaoAtualizada: amortizacaoDividaExternaDotacaoAtualizada, valorEmpenhado: amortizacaoDividaExternaEmpenhada, valorLiquidado: amortizacaoDividaExternaLiquidada, valorPago: amortizacaoDividaExternaPaga, valorSaldoDotacao: amortizacaoDividaExternaSaldoDotacao ];
listaAmortizacaoDivida << [posicao:6, descricao: descricaoAmortizacaoDividaExternaDividaMobiliaria, valorDotacaoInicial: amortizacaoDividaExternaDividaMobiliariaDotacaoInicial, valorDotacaoAtualizada: amortizacaoDividaExternaDividaMobiliariaDotacaoAtualizada, valorEmpenhado: amortizacaoDividaExternaDividaMobiliariaEmpenhada, valorLiquidado: amortizacaoDividaExternaDividaMobiliariaLiquidada, valorPago: amortizacaoDividaExternaDividaMobiliariaPaga, valorSaldoDotacao: amortizacaoDividaExternaDividaMobiliariaSaldoDotacao ];
listaAmortizacaoDivida << [posicao:7, descricao: descricaoAmortizacaoDividaExternaOutrasDividas, valorDotacaoInicial: amortizacaoDividaExternaOutrasDividasDotacaoInicial, valorDotacaoAtualizada: amortizacaoDividaExternaOutrasDividasDotacaoAtualizada, valorEmpenhado: amortizacaoDividaExternaOutrasDividasEmpenhada, valorLiquidado: amortizacaoDividaExternaOutrasDividasLiquidada, valorPago: amortizacaoDividaExternaOutrasDividasPaga, valorSaldoDotacao: amortizacaoDividaExternaOutrasDividasSaldoDotacao ];
// listaAmortizacaoDivida << [posicao:8, descricao:, valorDotacaoInicial:, valorDotacaoAtualizada, valorEmpenhado:, valorLiquidado:, valorPago:, valorSaldoDotacao:  ];


/*
CRIANDO O MAPA PARA O QUADRO DE RESTOS
*/
quadroRestos = []; 
quadroRestos << [mascara: "3", descricao: "DESPESAS CORRENTES"];
quadroRestos << [mascara: "31", descricao: "  PESSOAL E ENCARGOS SOCIAIS"];
quadroRestos << [mascara: "32", descricao: "  JUROS E ENCARGOS DA DÍVIDA"];
quadroRestos << [mascara: "33", descricao: "  OUTRAS DESPESAS CORRENTES"];
quadroRestos << [mascara: "4", descricao: "DESPESAS DE CAPITAL"];
quadroRestos << [mascara: "44", descricao: "  INVESTIMENTOS"];
quadroRestos << [mascara: "45", descricao: "  INVERSÕES FINANCEIRAS"];
quadroRestos << [mascara: "46", descricao: "  AMORTIZAÇÃO DA DÍVIDA"];

mapaRestosPagarNaoProcessados = [:];
mapaRestosPagarNaoProcessadosLiquidados = [:];

for(item in quadroRestos.sort{it.mascara}){
  chaveRestos = [chave: item.mascara];
  if(!mapaRestosPagarNaoProcessados[chaveRestos]){
    mapaRestosPagarNaoProcessados[chaveRestos] = [
      mascara: item.mascara,
      descricao: item.descricao,
      inscritosEmExerciciosAnterioresF: 0.0,
      inscritosEm31DezembroG: 0.0,
      liquidadosH: 0.0,
      pagosI: 0.0,
      canceladosJ: 0.0,
      saldoRestoNaoProcessadosK: 0.0
    ];
    mapaRestosPagarNaoProcessadosLiquidados[chaveRestos] = [
      mascara: item.mascara,
      descricao: item.descricao,
      inscritosEmExerciciosAnterioresA: 0.0,
      inscritosEm31DezembroB: 0.0,
      pagosC: 0.0,
      canceladosD: 0.0,
      saldoRPProcessadosE: 0.0
    ]
  }
}


if(isRestos) {

  // QUADROS DO RESTO A PAGAR
  // PERCORRER FONTE DE DADOS DE EMPENHOS PARA BUSCAR OS RESTOS A PAGAR DO EXERCICIO
  fonteEmpenhoRestos = Dados.contabilidade.v1.balanceteRestosMensal;
  camposEmpenhoRestos = "exercicio.ano, entidade(id,nome), empenho.id, empenho.anoFinal, exercicioOrigem,";
  camposEmpenhoRestos += "empenho.natureza.numero, empenho.despesa.organograma(id,numero,descricao), empenho.despesa.natureza.numero, ";
  camposEmpenhoRestos += "valorLiquidadoBruto, valorLiquidadoAnulado, valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorInscritoRestosPagarProcessados,";
  camposEmpenhoRestos += "valorCanceladoRestosPagarNaoProcessados, valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarProcessados, valorPagoRestosPagarNaoProcessados,";
  camposEmpenhoRestos += "valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados";

  criterioEmpenhoRestos = "exercicio.ano = $p_exercicio";

  if(p_tipoRecurso == "ORDINARIO") {
    criterioEmpenhoRestos += " and recurso.tipo = 'ORDINARIO'";
  }else if(p_tipoRecurso == "VINCULADO") {
    criterioEmpenhoRestos += " and recurso.tipo = 'VINCULADO'";
  }

  if(p_recurso) {
    criterioEmpenhoRestos += " and recurso.id in ($p_recurso)"; 
  }


  for(ent in listaEntidades) {

    for(newMes in 1..p_mesFim){

      newCriterioEmpenhoRestos = criterioEmpenhoRestos.concat(" and entidade.id = $ent and mes = $newMes");

      dadosEmpenhosRestos = fonteEmpenhoRestos.busca(campos: camposEmpenhoRestos,
                                                    criterio: newCriterioEmpenhoRestos);

      for(restoPagar in dadosEmpenhosRestos){

        inscritosEmExerciciosAnterioresA = 0.0;
        inscritosEm31DezembroB = 0.0;
        pagosC = 0.0;
        canceladosD = 0.0;
        saldoRPProcessadosE = 0.0;
        inscritosEmExerciciosAnterioresF = 0.0;
        inscritosEm31DezembroG = 0.0;
        liquidadosH = 0.0;
        pagosI = 0.0;
        canceladosJ = 0.0;
        saldoRestoNaoProcessadosK = 0.0;
        saltoTotalL = 0.0;

        chaveRestos = [ chave: restoPagar.empenho.natureza.numero.esquerda(2) ];

        // RESTOS PRROCESSADOS E NÃO PROCESSADOS LIQUIDADOS EM EXERCICIO ANTERIORES >> INSCRITOS >> EM EXERCICIOS ANTERIORES (A)
        if(restoPagar.exercicioOrigem < (restoPagar.exercicio.ano - 1)){
          inscritosEmExerciciosAnterioresA = Numeros.arredonda(restoPagar.valorInscritoRestosPagarProcessados,2);
        }
        // RESTOS PRROCESSADOS E NÃO PROCESSADOS LIQUIDADOS EM EXERCICIO ANTERIORES >> INSCRITOS >> EM 31 DEZEMBRO DE XXXX	(B)
        if(restoPagar.exercicioOrigem == (restoPagar.exercicio.ano - 1)){
          inscritosEm31DezembroB = Numeros.arredonda(restoPagar.valorInscritoRestosPagarProcessados,2);
        }
        // RESTOS PRROCESSADOS E NÃO PROCESSADOS LIQUIDADOS EM EXERCICIO ANTERIORES >> PAGOS (C)
        pagosC = (Numeros.arredonda(restoPagar.valorPagoRestosPagarProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarProcessados,2));
        // RESTOS PRROCESSADOS E NÃO PROCESSADOS LIQUIDADOS EM EXERCICIO ANTERIORES >> CANCELADOS (D)
        canceladosD = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarProcessados,2);
        // RESTOS PRROCESSADOS E NÃO PROCESSADOS LIQUIDADOS EM EXERCICIO ANTERIORES >> SALDO ((A+B) - (C+D))
        saldoRPProcessadosE = ((inscritosEmExerciciosAnterioresA + inscritosEm31DezembroB) - (pagosC + canceladosD));

        // RP NÃO PROCESSADOS >> INSCRITOS >> EM EXERCICIOS ANTERIORES (F)
        if(restoPagar.exercicioOrigem < (restoPagar.exercicio.ano - 1)){
          inscritosEmExerciciosAnterioresF = Numeros.arredonda((restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao),2);	
        }
        // RP NÃO PROCESSADOS >> INSCRITOS >> EM 31 DEZEMBRO DE XXXX (G)
        if(restoPagar.exercicioOrigem == (restoPagar.exercicio.ano - 1)){
          inscritosEm31DezembroG = Numeros.arredonda((restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao),2);	
        }
        // RP NÃO PROCESSADOS >> LIQUIDADOS (H)
        liquidadosH = (Numeros.arredonda(restoPagar.valorLiquidadoBruto,2) - Numeros.arredonda(restoPagar.valorLiquidadoAnulado,2));
        // RP NÃO PROCESSADOS >> PAGOS (I)
        pagosI = (Numeros.arredonda(restoPagar.valorPagoRestosPagarNaoProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarNaoProcessados,2));
        // RP NÃO PROCESSADOS >> CANCELADOS (J)
        canceladosJ = Numeros.arredonda((restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao),2);
        // RP NÃO PROCESSADOS >> SALDO (K)
        saldoRestoNaoProcessadosK = ((inscritosEmExerciciosAnterioresF + inscritosEm31DezembroG) - (pagosI + canceladosJ ));
        // RP NÃO PROCESSADOS >> SALDO TOTAL (L)
        saltoTotalL = (saldoRPProcessadosE + saldoRestoNaoProcessadosK);

        // ALIMENTA OS DADOS DENTRO DO MAPA PARA O NIVEL 2 DE NATUREZAS
        if(mapaRestosPagarNaoProcessados[chaveRestos]){
          // mapa dos restos nao processados
          mapaRestosPagarNaoProcessados[chaveRestos] << [
            inscritosEmExerciciosAnterioresF: mapaRestosPagarNaoProcessados[chaveRestos].inscritosEmExerciciosAnterioresF + inscritosEmExerciciosAnterioresF,
            inscritosEm31DezembroG: mapaRestosPagarNaoProcessados[chaveRestos].inscritosEm31DezembroG + inscritosEm31DezembroG,
            liquidadosH: mapaRestosPagarNaoProcessados[chaveRestos].liquidadosH + liquidadosH,
            pagosI: mapaRestosPagarNaoProcessados[chaveRestos].pagosI + pagosI,
            canceladosJ: mapaRestosPagarNaoProcessados[chaveRestos].canceladosJ + canceladosJ,
            saldoRestoNaoProcessadosK: mapaRestosPagarNaoProcessados[chaveRestos].saldoRestoNaoProcessadosK + saldoRestoNaoProcessadosK
          ];
          // ALIMENTANDO PARA O PRIMEIRO NIVEL 3,4 
          chaveRestos = [ 
            chave: restoPagar.empenho.natureza.numero.esquerda(1)
          ];
          // mapa dos restos nao processados
          mapaRestosPagarNaoProcessados[chaveRestos] << [
            inscritosEmExerciciosAnterioresF: mapaRestosPagarNaoProcessados[chaveRestos].inscritosEmExerciciosAnterioresF + inscritosEmExerciciosAnterioresF,
            inscritosEm31DezembroG: mapaRestosPagarNaoProcessados[chaveRestos].inscritosEm31DezembroG + inscritosEm31DezembroG,
            liquidadosH: mapaRestosPagarNaoProcessados[chaveRestos].liquidadosH + liquidadosH,
            pagosI: mapaRestosPagarNaoProcessados[chaveRestos].pagosI + pagosI,
            canceladosJ: mapaRestosPagarNaoProcessados[chaveRestos].canceladosJ + canceladosJ,
            saldoRestoNaoProcessadosK: mapaRestosPagarNaoProcessados[chaveRestos].saldoRestoNaoProcessadosK + saldoRestoNaoProcessadosK
          ];
        }
        // CRIANDO O MAPA PARA OS PROCESSADOS LIQUIDADOS
        chaveRestos = [ 
          chave: restoPagar.empenho.natureza.numero.esquerda(2)
        ];
        if(mapaRestosPagarNaoProcessadosLiquidados[chaveRestos]){
          // mapa dos restos nao processados liquidados
          mapaRestosPagarNaoProcessadosLiquidados[chaveRestos] << [
            inscritosEmExerciciosAnterioresA: mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].inscritosEmExerciciosAnterioresA + inscritosEmExerciciosAnterioresA,
            inscritosEm31DezembroB: mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].inscritosEm31DezembroB + inscritosEm31DezembroB,
            pagosC: mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].pagosC + pagosC,
            canceladosD: mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].canceladosD + canceladosD,
            saldoRPProcessadosE: mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].saldoRPProcessadosE + saldoRPProcessadosE
          ];
          // ALIMENTANDO PARA O PRIMEIRO NIVEL 3,4 
          chaveRestos = [ 
            chave: restoPagar.empenho.natureza.numero.esquerda(1)
          ];
          // mapa dos restos nao processados liquidados
          mapaRestosPagarNaoProcessadosLiquidados[chaveRestos] << [
            inscritosEmExerciciosAnterioresA: mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].inscritosEmExerciciosAnterioresA + inscritosEmExerciciosAnterioresA,
            inscritosEm31DezembroB: mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].inscritosEm31DezembroB + inscritosEm31DezembroB,
            pagosC: mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].pagosC + pagosC,
            canceladosD: mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].canceladosD + canceladosD,
            saldoRPProcessadosE: mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].saldoRPProcessadosE + saldoRPProcessadosE
          ];
        }

      }

    }

  }

}

// LISTAS DO QUADRO DE RESTOS 
listaQuadroRestosNaoProcessados = [];
listaQuadroRestosNaoProcessadosLiquidados = [];

mapaRestosPagarNaoProcessados.each{ chave, valor ->

  listaQuadroRestosNaoProcessados << [
    mascara: valor.mascara,
    descricao: valor.descricao,
    inscritosEmExerciciosAnterioresF: valor.inscritosEmExerciciosAnterioresF,
    inscritosEm31DezembroG: valor.inscritosEm31DezembroG,
    liquidadosH: valor.liquidadosH,
    pagosI: valor.pagosI,
    canceladosJ: valor.canceladosJ,
    saldoRestoNaoProcessadosK: valor.saldoRestoNaoProcessadosK
  ];
}
mapaRestosPagarNaoProcessadosLiquidados.each{ chave, valor ->
  listaQuadroRestosNaoProcessadosLiquidados << [
    mascara: valor.mascara,
    descricao: valor.descricao,
    inscritosEmExerciciosAnterioresA: valor.inscritosEmExerciciosAnterioresA,
    inscritosEm31DezembroB: valor.inscritosEm31DezembroB,
    pagosC: valor.pagosC,
    canceladosD: valor.canceladosD,
    saldoRPProcessadosE: valor.saldoRPProcessadosE
  ];
}

valorAux1 = 0.0;
valorAux2 = 0.0;

// total quadro listaQuadroRestosNaoProcessados
valorAux1 = listaQuadroRestosNaoProcessados[0].inscritosEmExerciciosAnterioresF;
valorAux2 = listaQuadroRestosNaoProcessados[4].inscritosEmExerciciosAnterioresF;
totalRestosPagarNaoProcessadosEmExerciciosAnteriores = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessados[0].inscritosEm31DezembroG;
valorAux2 = listaQuadroRestosNaoProcessados[4].inscritosEm31DezembroG;
totalRestosPagarNaoProcessadosInscritosEm31Dezembro = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessados[0].liquidadosH;
valorAux2 = listaQuadroRestosNaoProcessados[4].liquidadosH;
totalRestosPagarNaoProcessadosLiquidados = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessados[0].pagosI;
valorAux2 = listaQuadroRestosNaoProcessados[4].pagosI;
totalRestosPagarNaoProcessadosPagos = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessados[0].canceladosJ;
valorAux2 = listaQuadroRestosNaoProcessados[4].canceladosJ;
totalRestosPagarNaoProcessadosCancelados = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessados[0].saldoRestoNaoProcessadosK;
valorAux2 = listaQuadroRestosNaoProcessados[4].saldoRestoNaoProcessadosK;
totalRestosPagarNaoProcessadosSaldoRestoNaoProcessado = ( valorAux1 + valorAux2 );


// total quadro listaQuadroRestosNaoProcessadosLiquidados
valorAux1 = listaQuadroRestosNaoProcessadosLiquidados[0].inscritosEmExerciciosAnterioresA;
valorAux2 = listaQuadroRestosNaoProcessadosLiquidados[4].inscritosEmExerciciosAnterioresA;
totalRestosPagarNaoProcessadosLiquidadosInscritosEmExerciciosAnteriores = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessadosLiquidados[0].inscritosEm31DezembroB;
valorAux2 = listaQuadroRestosNaoProcessadosLiquidados[4].inscritosEm31DezembroB;
totalRestosPagarNaoProcessadosLiquidadosInscritosEm31Dezembro = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessadosLiquidados[0].pagosC;
valorAux2 = listaQuadroRestosNaoProcessadosLiquidados[4].pagosC;
totalRestosPagarNaoProcessadosLiquidadosPagos = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessadosLiquidados[0].canceladosD;
valorAux2 = listaQuadroRestosNaoProcessadosLiquidados[4].canceladosD;
totalRestosPagarNaoProcessadosLiquidadosCancelados = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessadosLiquidados[0].saldoRPProcessadosE;
valorAux2 = listaQuadroRestosNaoProcessadosLiquidados[4].saldoRPProcessadosE;
totalRestosPagarNaoProcessadosLiquidadosSaldoRPProcessados = ( valorAux1 + valorAux2 );

// FIM DO QUADRO DE RESTOS

listaDespesasOrcamentarias = [];
mapaDespesas.each{ k,v -> 
  listaDespesasOrcamentarias << [
    numeroNatureza: v.numeroNatureza,
    descricaoNatureza: ajustaDescricao(k.descricaoNatureza),
    dotacaoInicial: v.dotacaoInicial,
    dotacaoAtualizada: v.dotacaoAtualizada,
    valorEmpenhado: v.despesasEmpenhadas,
    valorLiquidado: v.despesasLiquidadas,
    valorPago: v.despesasPagas,
    saldoTotalDespesa: (v.dotacaoAtualizada - v.despesasEmpenhadas)
  ];
}

// ADICIONANDO AS RESERVAS DE CONTIGENCIA E DE RPPS A LISTA DE DESPESAS 

listaDespesasOrcamentarias << [
  numeroNatureza: "",
  descricaoNatureza: descricaoReservaContigencia,
  dotacaoInicial: reservaContingenciaValorDotacaoInicial,
  dotacaoAtualizada: reservaContingenciaValorDotacaoAtualizada,
  valorEmpenhado: reservaContingenciaValorEmpenhado,
  valorLiquidado: reservaContingenciaValorLiquidado,
  valorPago: reservaContingenciaValorPago,
  saldoTotalDespesa: (reservaContingenciaValorDotacaoAtualizada - reservaContingenciaValorEmpenhado)
];

// ATUALIZANDO O SUBTOTAL DA DESPESA

subTotalDespesaDotacaoInicial = subTotalDespesaDotacaoInicial + reservaContingenciaValorDotacaoInicial
subTotalDespesaDotacaoAtualizada = subTotalDespesaDotacaoAtualizada + reservaContingenciaValorDotacaoAtualizada
subTotalDespesaEmpenhada = subTotalDespesaEmpenhada + reservaContingenciaValorEmpenhado
subTotalDespesaLiquidada = subTotalDespesaLiquidada + reservaContingenciaValorLiquidado
subTotalDespesaPaga = subTotalDespesaPaga + reservaContingenciaValorPago
subTotalDespesaSaldoDotacao = subTotalDespesaSaldoDotacao + (reservaContingenciaValorDotacaoAtualizada - reservaContingenciaValorEmpenhado)

subTotalDespesaDotacaoInicial = subTotalDespesaDotacaoInicial
subTotalDespesaDotacaoAtualizada = subTotalDespesaDotacaoAtualizada
subTotalDespesaEmpenhada = subTotalDespesaEmpenhada
subTotalDespesaLiquidada = subTotalDespesaLiquidada
subTotalDespesaPaga = subTotalDespesaPaga
subTotalDespesaSaldoDotacao = subTotalDespesaSaldoDotacao

subTotalRefinanciamentoXVPrevisaoInicial = 0.0;
subTotalRefinanciamentoXVPrevisaoAtualizada = 0.0;
subTotalRefinanciamentoXVEmpenhada = 0.0;
subTotalRefinanciamentoXVLiquidada = 0.0;
subTotalRefinanciamentoXVPaga = 0.0;
subTotalRefinanciamentoXVSaldo = 0.0;

subTotalRefinanciamentoXVPrevisaoInicial = subTotalRefinanciamentoXVPrevisaoInicial + (amortizacaoDividaDotacaoInicial + subTotalDespesaDotacaoInicial);
subTotalRefinanciamentoXVPrevisaoAtualizada = subTotalRefinanciamentoXVPrevisaoAtualizada + ( amortizacaoDividaDotacaoAtualizada + subTotalDespesaDotacaoAtualizada);
subTotalRefinanciamentoXVEmpenhada = subTotalRefinanciamentoXVEmpenhada + (amortizacaoDividaEmpenhada + subTotalDespesaEmpenhada);
subTotalRefinanciamentoXVLiquidada = subTotalRefinanciamentoXVLiquidada + (amortizacaoDividaLiquidada + subTotalDespesaLiquidada);
subTotalRefinanciamentoXVPaga = subTotalRefinanciamentoXVPaga + (amortizacaoDividaPaga + subTotalDespesaPaga);
subTotalRefinanciamentoXVSaldo = subTotalRefinanciamentoXVSaldo + (amortizacaoDividaSaldoDotacao + subTotalDespesaSaldoDotacao);


// DEFIT VII
defitDotacaoInicial = uf != "PR" ? 0 : (subTotalReceitaPrevisao == 0 ? subTotalDespesaDotacaoInicial : 0);
defitDotacaoAtualizada = uf != "PR" ? 0 : (subTotalReceitaPrevisaoAtualizada == 0 ? subTotalDespesaDotacaoAtualizada : 0);
defitDotacaoEmpenhada = (subTotalRefinanciamentoXVEmpenhada > subTotalRefinanciamentoRealizada) ? (subTotalRefinanciamentoXVEmpenhada - subTotalRefinanciamentoRealizada ) : 0;

if(subTotalRefinanciamentoSaldo < 0){ defitSaldo = (subTotalRefinanciamentoXVSaldo - (subTotalRefinanciamentoSaldo*-1)) }else{ defitSaldo = (subTotalRefinanciamentoXVSaldo - subTotalRefinanciamentoSaldo)}

// SUPERAVIT 
superavitDotacaoInicial = 0
superavitDotacaoAtualizada = 0
superavitDotacaoEmpenhada = (subTotalRefinanciamentoRealizada - subTotalRefinanciamentoXVEmpenhada)
superavitDotacaoLiquidada = (subTotalRefinanciamentoRealizada - subTotalRefinanciamentoXVLiquidada)
superavitDotacaoPaga = (subTotalRefinanciamentoRealizada - subTotalRefinanciamentoXVPaga)

// SALDO DEFIT E SUPERAVIT
if(subTotalRefinanciamentoRealizada < subTotalRefinanciamentoXVEmpenhada){
  superavitSaldo = 0.0;
  defitSaldo = (subTotalRefinanciamentoRealizada - subTotalRefinanciamentoXVEmpenhada);
}else{
  superavitSaldo = (subTotalRefinanciamentoRealizada - subTotalRefinanciamentoXVEmpenhada);
  defitSaldo = 0.0;
}

if(defitSaldo < 0 ) {
  defitSaldo = 0;
}

defitSaldo = uf != "PR" ? 0 : ((subTotalReceitaPrevisaoAtualizada == 0 && subTotalReceitaPrevisao == 0) ? defitDotacaoEmpenhada - defitDotacaoAtualizada : defitSaldo);

// TOTAL VIII
totalVIIPrevisao = subTotalRefinanciamentoPrevisao + defitDotacaoInicial;
totalVIIPrevisaoAtualizada = subTotalRefinanciamentoPrevisaoAtualizada + defitDotacaoAtualizada;
totalVIIRealizada = subTotalRefinanciamentoRealizada + defitDotacaoEmpenhada;
totalVIISaldo = totalVIIRealizada - totalVIIPrevisaoAtualizada;


// TOTAL XVII

if(superavitDotacaoInicial <= 0){ totalXVIIDotacaoInicial = subTotalRefinanciamentoXVPrevisaoInicial; }else{ totalXVIIDotacaoInicial = (subTotalRefinanciamentoXVPrevisaoInicial + superavitDotacaoInicial);}
if(superavitDotacaoAtualizada <= 0){ totalXVIIdotacaoAtualizada = subTotalRefinanciamentoXVPrevisaoAtualizada; }else{totalXVIIdotacaoAtualizada = (subTotalRefinanciamentoXVPrevisaoAtualizada + superavitDotacaoAtualizada);}
if(superavitDotacaoEmpenhada <= 0){ totalXVIIDotacaoEmpenhada = subTotalRefinanciamentoXVEmpenhada; }else{totalXVIIDotacaoEmpenhada = (subTotalRefinanciamentoXVEmpenhada + superavitDotacaoEmpenhada);}
// @CON-42181: Ajustado para que na linha TOTAL (XV) - colunas Liquidado e Pago, seja apresentado o valor da linha superior
totalXVIIDotacaoLiquidada = subTotalRefinanciamentoXVLiquidada;
totalXVIIDotacaoPaga = subTotalRefinanciamentoXVPaga;
if(superavitSaldo <= 0){ totalXVIISaldo = subTotalRefinanciamentoXVSaldo; }else{totalXVIISaldo = (subTotalRefinanciamentoXVSaldo + superavitSaldo);}

/*
FIM DO QUADRO DAS DESPESAS
*/


// SALDO DE EXERCICIOS ANTERIORES 
mesAux = p_mesFim + 1;
dataIni = Datas.data(p_exercicio, 1, 1);
if(p_mesFim !=12){
  dataFin = (Datas.data(p_exercicio, mesAux, 1) - 1.dia);
}else{
  dataFin = (Datas.data(p_exercicio, p_mesFim, 31));
}

//CREDITO ORCAMENTARIO
superavitCreditoOrcamentario = 0.0;
reaberturaCreditoOrcamentario = 0.0;
totalExercicioAnterioresAtualizada = 0.0;
totalExercicioAnterioresAte = 0.0;


fonteCreditos = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
camposCreditos = "id, creditoOrcamentario.dataSancao, recursoVinculo(id,valor,tipoPositivoNegativo), creditoOrcamentario(via,tipo)"
filtroCreditos = "creditoOrcamentario.exercicio.ano = $p_exercicio and creditoOrcamentario.via in ('REABERTURA_CREDITO_ADICIONAL_ESPECIAL','REABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO','REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_ESPECIAL','REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_EXTRAORDINARIO')";

if(entidade){
  filtroCreditos += " and creditoOrcamentario.despesa.entidade.id in ($entidade)"
}

if(p_tipoRecurso == "ORDINARIO") {
  filtroCreditos += " and recursoVinculo.recurso.tipo = 'ORDINARIO'";
}else if(p_tipoRecurso == "VINCULADO") {
  filtroCreditos += " and recursoVinculo.recurso.tipo = 'VINCULADO'";
}

if(p_recurso) {
  filtroCreditos += " and recursoVinculo.recurso.id in ($p_recurso)";
}

dadosCreditos = fonteCreditos.busca(campos: camposCreditos, criterio: filtroCreditos)

for(itemCreditos in dadosCreditos) {

  if(itemCreditos.creditoOrcamentario.dataSancao >= dataIni && itemCreditos.creditoOrcamentario.dataSancao <= dataFin){
    reaberturaCreditoOrcamentario += Numeros.arredonda(positivoNegativo(itemCreditos.recursoVinculo.tipoPositivoNegativo,itemCreditos.recursoVinculo.valor),2)
  }

}


fonteOrigens = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
camposOrigens = "recursoVinculo(id,valor,tipoPositivoNegativo), origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao "
filtroOrigens = "origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.exercicio.ano = $p_exercicio and origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento = 'SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR'";

if(entidade){
  filtroOrigens += " and origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.id in ($entidade)"
}

if(p_tipoRecurso == "ORDINARIO") {
  filtroOrigens += " and recursoVinculo.recurso.tipo = 'ORDINARIO'";
}else if(p_tipoRecurso == "VINCULADO") {
  filtroOrigens += " and recursoVinculo.recurso.tipo = 'VINCULADO'";
}

if(p_recurso) {
  filtroOrigens += " and recursoVinculo.recurso.id in ($p_recurso)";
}

dadosOrigens = fonteOrigens.busca(campos: camposOrigens, criterio: filtroOrigens)

for(itemOrigens in dadosOrigens) {

  if(itemOrigens.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao >= dataIni && itemOrigens.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao <= dataFin){
    superavitCreditoOrcamentario += Numeros.arredonda(positivoNegativo(itemOrigens.recursoVinculo.tipoPositivoNegativo,itemOrigens.recursoVinculo.valor),2)
  }

}

superavitCreditoOrcamentario = superavitCreditoOrcamentario - reaberturaCreditoOrcamentario
totalExercicioAnterioresAtualizada = (totalRecArrecAtuExercAnt + superavitCreditoOrcamentario + reaberturaCreditoOrcamentario);
totalExercicioAnterioresAte = (totalRecArrecRealExercAnt + superavitCreditoOrcamentario + reaberturaCreditoOrcamentario);

fonte.inserirLinha([
  balancoOrcamentarioReceitas: listaBalancoOrcamentarioReceitas,
  subTotalReceitaPrevisao: subTotalReceitaPrevisao,
  subTotalReceitaPrevisaoAtualizada: subTotalReceitaPrevisaoAtualizada,
  subTotalReceitaRealizada: subTotalReceitaRealizada,
  subTotalReceitaSaldo: subTotalReceitaSaldo,
  operacaoCreditoRefinanciamentoReceitas: listaOperacaoCreditoRefinanciamento.sort{it.posicao},
  balancoOrcamentarioDespesas: listaDespesasOrcamentarias,
  amortizacaoDivida: listaAmortizacaoDivida.sort{it.posicao},
  subTotalRefinanciamentoPrevisao: subTotalRefinanciamentoPrevisao,
  subTotalRefinanciamentoPrevisaoAtualizada: subTotalRefinanciamentoPrevisaoAtualizada,
  subTotalRefinanciamentoRealizada: subTotalRefinanciamentoRealizada,
  subTotalRefinanciamentoSaldo: subTotalRefinanciamentoSaldo,
  listaQuadroRestosNaoProcessados: listaQuadroRestosNaoProcessados,
  listaQuadroRestosNaoProcessadosLiquidados: listaQuadroRestosNaoProcessadosLiquidados,
  totalRestosPagarNaoProcessadosEmExerciciosAnteriores: totalRestosPagarNaoProcessadosEmExerciciosAnteriores,
  totalRestosPagarNaoProcessadosInscritosEm31Dezembro: totalRestosPagarNaoProcessadosInscritosEm31Dezembro,
  totalRestosPagarNaoProcessadosLiquidados: totalRestosPagarNaoProcessadosLiquidados,
  totalRestosPagarNaoProcessadosPagos: totalRestosPagarNaoProcessadosPagos,
  totalRestosPagarNaoProcessadosCancelados: totalRestosPagarNaoProcessadosCancelados,
  totalRestosPagarNaoProcessadosSaldoRestoNaoProcessado: totalRestosPagarNaoProcessadosSaldoRestoNaoProcessado,
  totalRestosPagarNaoProcessadosLiquidadosInscritosEmExerciciosAnteriores: totalRestosPagarNaoProcessadosLiquidadosInscritosEmExerciciosAnteriores,
  totalRestosPagarNaoProcessadosLiquidadosInscritosEm31Dezembro: totalRestosPagarNaoProcessadosLiquidadosInscritosEm31Dezembro,
  totalRestosPagarNaoProcessadosLiquidadosPagos: totalRestosPagarNaoProcessadosLiquidadosPagos,
  totalRestosPagarNaoProcessadosLiquidadosCancelados: totalRestosPagarNaoProcessadosLiquidadosCancelados,
  totalRestosPagarNaoProcessadosLiquidadosSaldoRPProcessados: totalRestosPagarNaoProcessadosLiquidadosSaldoRPProcessados,
  defitDotacaoInicial: defitDotacaoInicial,
  defitDotacaoAtualizada: defitDotacaoAtualizada,
  defitDotacaoEmpenhada: defitDotacaoEmpenhada,
  defitSaldo: defitSaldo,
  totalVIIPrevisao: totalVIIPrevisao,
  totalVIIPrevisaoAtualizada: totalVIIPrevisaoAtualizada,
  totalVIIRealizada: totalVIIRealizada,
  totalVIISaldo: totalVIISaldo,
  subTotalDespesaDotacaoInicial: subTotalDespesaDotacaoInicial,
  subTotalDespesaDotacaoAtualizada: subTotalDespesaDotacaoAtualizada,
  subTotalDespesaEmpenhada: subTotalDespesaEmpenhada,
  subTotalDespesaLiquidada: subTotalDespesaLiquidada,
  subTotalDespesaPaga: subTotalDespesaPaga, 
  subTotalDespesaSaldoDotacao: subTotalDespesaSaldoDotacao,
  subTotalRefinanciamentoXVPrevisaoInicial: subTotalRefinanciamentoXVPrevisaoInicial,
  subTotalRefinanciamentoXVPrevisaoAtualizada:subTotalRefinanciamentoXVPrevisaoAtualizada,
  subTotalRefinanciamentoXVEmpenhada: subTotalRefinanciamentoXVEmpenhada,
  subTotalRefinanciamentoXVLiquidada: subTotalRefinanciamentoXVLiquidada,
  subTotalRefinanciamentoXVPaga: subTotalRefinanciamentoXVPaga,
  subTotalRefinanciamentoXVSaldo: subTotalRefinanciamentoXVSaldo,
  superavitDotacaoInicial: superavitDotacaoInicial,
  superavitDotacaoAtualizada: superavitDotacaoAtualizada,
  superavitDotacaoEmpenhada: superavitDotacaoEmpenhada,
  superavitDotacaoLiquidada: superavitDotacaoLiquidada,
  superavitDotacaoPaga: superavitDotacaoPaga,
  superavitSaldo: superavitSaldo,
  totalXVIIDotacaoInicial: totalXVIIDotacaoInicial,
  totalXVIIdotacaoAtualizada: totalXVIIdotacaoAtualizada,
  totalXVIIDotacaoEmpenhada: totalXVIIDotacaoEmpenhada,
  totalXVIIDotacaoLiquidada: totalXVIIDotacaoLiquidada,
  totalXVIIDotacaoPaga: totalXVIIDotacaoPaga,
  totalXVIISaldo: totalXVIISaldo,
  entidadesNomes: entidadesNomes,
  superavitCreditoOrcamentario: superavitCreditoOrcamentario,
  reaberturaCreditoOrcamentario: reaberturaCreditoOrcamentario,
  totalExercicioAnterioresAtualizada: totalExercicioAnterioresAtualizada,
  totalExercicioAnterioresAte: totalExercicioAnterioresAte,
  totalRecArrecAtuExercAnt: totalRecArrecAtuExercAnt,
  totalRecArrecRealExercAnt: totalRecArrecRealExercAnt,
  reservaRPPSValorDotacaoInicial: reservaRPPSValorDotacaoInicial,
  reservaRPPSValorDotacaoAtualizada: reservaRPPSValorDotacaoAtualizada,
  reservaRPPSValorEmpenhado: reservaRPPSValorEmpenhado,
  reservaRPPSValorLiquidado: reservaRPPSValorLiquidado,
  reservaRPPSValorPago: reservaRPPSValorPago,
  saldoRevervaRPPS: (reservaRPPSValorDotacaoAtualizada - reservaRPPSValorEmpenhado),
  listaAssinaturas: listaAssinaturas,
  siaficIdentificacao: siaficIdentificacao
]);

retornar fonte

utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  wTotalReceitaCorrente: Esquema.numero,
  wTotalReceitaCorrenteRed: Esquema.numero,
  wTotalReceitaCorrenteBruta: Esquema.numero,
  wTotalReceitaCapital: Esquema.numero,
  wTotalReceitaCapitalRed: Esquema.numero,
  wTotalReceitaCapitalBruta: Esquema.numero,
  wTotalReceitaCorrenteIntra: Esquema.numero,
  wTotalReceitaCorrenteIntraRed: Esquema.numero,
  wTotalReceitaCorrenteIntraBruta: Esquema.numero,
  wTotalReceitaCapitalIntra: Esquema.numero,
  wTotalReceitaCapitalIntraRed: Esquema.numero,
  wTotalReceitaCapitalIntraBruta: Esquema.numero,
  wTotalDespesasCorrente: Esquema.numero,
  wTotalDespesasCapital: Esquema.numero,
  wTotalDespesasCorrenteIntra: Esquema.numero,
  wTotalDespesasCapitalIntra: Esquema.numero,
  wTotalReservaContingencia: Esquema.numero,
  wSuperavitReceitaCorrente: Esquema.numero,
  wDeficitReceitaCorrente: Esquema.numero,
  wSuperavitTotal: Esquema.numero,
  wDeficitTotal: Esquema.numero,
  wnomeNaturezaDespesa30: Esquema.caracter,
  wnomeNaturezaDespesa40: Esquema.caracter,
  wnomeNaturezaDespesa90: Esquema.caracter,
  wnomeNaturezaDespesaIntra30: Esquema.caracter,
  wnomeNaturezaDespesaIntra40: Esquema.caracter,
  mesInicio: Esquema.caracter,
  mesFim: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaDeducoesCorrentes: Esquema.lista(
    Esquema.objeto([
      nomeDeducao: Esquema.caracter,
      valorDeducao: Esquema.numero])),
  listaDeducoesCorrentesIntra: Esquema.lista(
    Esquema.objeto([
      nomeDeducao: Esquema.caracter,
      valorDeducao: Esquema.numero])),
  listaDeducoesCapital: Esquema.lista(
    Esquema.objeto([
      nomeDeducao: Esquema.caracter,
      valorDeducao: Esquema.numero])),
  listaDeducoesCapitalIntra: Esquema.lista(
    Esquema.objeto([
      nomeDeducao: Esquema.caracter,
      valorDeducao: Esquema.numero])),
  listaDespesaCorrentes: Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter,
      valor: Esquema.numero])),
  listaDespesaCorrentesIntra: Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter,
      valor: Esquema.numero])),
  listaDespesaCapital: Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter,
      valor: Esquema.numero])),
  listaDespesaCapitalIntra: Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter,
      valor: Esquema.numero])),
  listaDespesaReservaContigencia: Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter,
      valor: Esquema.numero])),
  listaReceitasCorrentes: Esquema.lista(
    Esquema.objeto([
      wTotalReceitaCorrente: Esquema.numero,
      wTotalReceitaImpostosTaxasContribMelhoria: Esquema.numero,
      wTotalReceitaContribuicoes: Esquema.numero,
      wTotalReceitaPatrimonial: Esquema.numero,
      wTotalReceitaAgropecuaria: Esquema.numero,
      wTotalIndustrial: Esquema.numero,
      wTotalReceitaServicos: Esquema.numero,
      wTotalReceitaTransferenciasCorrentes: Esquema.numero,
      wTotalOutrasReceitas: Esquema.numero,
      wTotalReceitaCapital: Esquema.numero
    ])),
  listaReceitasCorrentesIntra: Esquema.lista(
    Esquema.objeto([
      wTotalReceitaCorrenteIntra: Esquema.numero,
      wTotalReceitaImpostosTaxasContribMelhoriaIntra: Esquema.numero,
      wTotalReceitaContribuicoesIntra: Esquema.numero,
      wTotalReceitaPatrimonialIntra: Esquema.numero,
      wTotalReceitaAgropecuariaIntra: Esquema.numero,
      wTotalIndustrialIntra: Esquema.numero,
      wTotalReceitaServicosIntra: Esquema.numero,
      wTotalReceitaTransferenciasCorrentesIntra: Esquema.numero,
      wTotalOutrasReceitasIntra: Esquema.numero,
      wTotalReceitaCapitalIntra: Esquema.numero
    ])),
  listaReceitasCapital: Esquema.lista(
    Esquema.objeto([
      wTotalOperacoesDeCreditos: Esquema.numero,
      wTotalAlienacaoDeBens: Esquema.numero,
      wTotalAmortizacaoDeemprestimos: Esquema.numero,
      wTotalTransferenciasDeCapital: Esquema.numero,
      wTotalOutrasReceitasDeCapital: Esquema.numero,
    ])),
  listaReceitasCapitalIntra: Esquema.lista(
    Esquema.objeto([
      wTotalOperacoesDeCreditosIntra: Esquema.numero,
      wTotalAlienacaoDeBensIntra: Esquema.numero,
      wTotalAmortizacaoDeemprestimosIntra: Esquema.numero,
      wTotalTransferenciasDeCapitalIntra: Esquema.numero,
      wTotalOutrasReceitasDeCapitalIntra: Esquema.numero,
    ])),
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
            						             cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ])
];

fonte = Dados.dinamico.v2.novo(esquema);

/*VARIAVEIS*/
wTotalReceitaCorrente = 0.0;
wTotalReceitaCorrenteRed = 0.0;
wTotalReceitaImpostosTaxasContribMelhoria = 0.0;
wTotalReceitaImpostosTaxasContribMelhoriaRed = 0.0;
wTotalReceitaContribuicoes = 0.0;
wTotalReceitaContribuicoesRed = 0.0;
wTotalReceitaPatrimonial = 0.0;
wTotalReceitaPatrimonialRed = 0.0;
wTotalReceitaAgropecuaria = 0.0;
wTotalReceitaAgropecuariaRed = 0.0;
wTotalIndustrial = 0.0;
wTotalIndustrialRed = 0.0;
wTotalReceitaServicos = 0.0;
wTotalReceitaServicosRed = 0.0;
wTotalReceitaTransferenciasCorrentes = 0.0;
wTotalReceitaTransferenciasCorrentesRed = 0.0;
wTotalOutrasReceitas = 0.0;
wTotalOutrasReceitasRed = 0.0;
wTotalReceitaCapital = 0.0;
wTotalReceitaCapitalRed = 0.0;
wTotalOperacoesDeCreditos = 0.0;
wTotalOperacoesDeCreditosRed = 0.0;
wTotalAlienacaoDeBens = 0.0;
wTotalAlienacaoDeBensRed = 0.0;
wTotalAmortizacaoDeemprestimos = 0.0;
wTotalAmortizacaoDeemprestimosRed = 0.0;
wTotalTransferenciasDeCapital = 0.0;
wTotalTransferenciasDeCapitalRed = 0.0;
wTotalOutrasReceitasDeCapital = 0.0;
wTotalOutrasReceitasDeCapitalRed = 0.0;
wSuperavitReceitaCorrente = 0.0;
wDeficitReceitaCorrente = 0.0;
wTotalReceitaCapitalBruta = 0.0;
wTotalReceitaCorrenteBruta = 0.0;
wSuperavitTotal = 0.0;
wDeficitTotal = 0.0;

wTotalReceitaCorrenteIntra = 0.0;
wTotalReceitaCorrenteIntraRed = 0.0;
wTotalReceitaImpostosTaxasContribMelhoriaIntra = 0.0;
wTotalReceitaImpostosTaxasContribMelhoriaIntraRed = 0.0;
wTotalReceitaContribuicoesIntra = 0.0;
wTotalReceitaContribuicoesIntraRed = 0.0;
wTotalReceitaPatrimonialIntra = 0.0;
wTotalReceitaPatrimonialIntraRed = 0.0;
wTotalReceitaAgropecuariaIntra = 0.0;
wTotalReceitaAgropecuariaIntraRed = 0.0;
wTotalIndustrialIntra = 0.0;
wTotalIndustrialIntraRed = 0.0;
wTotalReceitaServicosIntra = 0.0;
wTotalReceitaServicosIntraRed = 0.0;
wTotalReceitaTransferenciasCorrentesIntra = 0.0;
wTotalReceitaTransferenciasCorrentesIntraRed = 0.0;
wTotalOutrasReceitasIntra = 0.0;
wTotalOutrasReceitasIntraRed = 0.0;
wTotalReceitaCapitalIntra = 0.0;
wTotalReceitaCapitalIntraRed = 0.0;
wTotalOperacoesDeCreditosIntra = 0.0;
wTotalOperacoesDeCreditosIntraRed = 0.0;
wTotalAlienacaoDeBensIntra = 0.0;
wTotalAlienacaoDeBensIntraRed = 0.0;
wTotalAmortizacaoDeemprestimosIntra = 0.0;
wTotalAmortizacaoDeemprestimosIntraRed = 0.0;
wTotalTransferenciasDeCapitalIntra = 0.0;
wTotalTransferenciasDeCapitalIntraRed = 0.0;
wTotalOutrasReceitasDeCapitalIntra = 0.0;
wTotalOutrasReceitasDeCapitalIntraRed = 0.0;
wSuperavitReceitaCorrenteIntra = 0.0;
wDeficitReceitaCorrenteIntra = 0.0;
wTotalReceitaCapitalIntraBruta = 0.0;
wTotalReceitaCorrenteIntraBruta = 0.0;
wSuperavitTotalIntra = 0.0;
wDeficitTotalIntra = 0.0;

mapDeducoes = [:];

/*Parametros*/
p_exercicio = parametros.p_exercicio.valor;
p_periodo_inicial = parametros.p_periodo_inicial?.valor?:nulo;
p_periodo_final = parametros.p_periodo_final?.valor?:nulo;
p_liquidada = parametros.p_liquidada.selecionado.valor;
p_deducao = parametros.p_deducao.selecionado.valor;
p_entidadeId = parametros.p_entidadeId.valor?:null;
p_assinantes = parametros.p_assinantes.valor?:null;
p_consolidado = parametros.p_consolidado?.selecionado.valor;
p_tipoPeriodo = parametros.p_tipoPeriodo?.selecionado.valor;
p_desconsideraIntra = parametros.p_desconsideraIntra?.selecionado.valor;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

/*ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)		
/* FIM DAS ASSINATURAS */

se(p_tipoPeriodo == "A") {
  p_periodo_inicial = 1;
  p_periodo_final = 12;
} senao {
  se(!p_periodo_inicial || p_periodo_inicial > 12) { p_periodo_inicial = 1; }
  se(!p_periodo_final || p_periodo_final > 12) { p_periodo_final = 12; }
}

listaEntidade = [];

if(p_entidadeId){
  criterioEntidades = "id in ($p_entidadeId)"
}else{
  criterioEntidades = "id > 0"
}

percorrer(Dados.contabilidade.v1.entidades.busca(campos: "id", criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
}

mapReceitas = [:];

/*FONTE DE DADOS RECEITAS*/ 
camposbReceita = "exercicio.ano, receita.natureza(numero, descricao), valorRealizado, mes, entidade(id),deducaoExercicio.id, deducaoExercicio.deducaoReceita.descricao, deducaoExercicio.deducaoReceita.id"
criteriobReceita = "exercicio.ano = $p_exercicio and entidade.id in (${listaEntidade.join(',')})"
ordernabReceita = "mes asc, receita.natureza.numero asc"

if(p_desconsideraIntra in ["S"]){
  criteriobReceita += " and (receita.natureza.numero like '1%' or receita.natureza.numero like '2%')"
}else{
  criteriobReceita += " and (receita.natureza.numero like '1%' or receita.natureza.numero like '2%' or receita.natureza.numero like '7%' or receita.natureza.numero like '8%')"
}

for(newMes in p_periodo_inicial..p_periodo_final){

  newCriterio = criteriobReceita.concat(" and mes = $newMes");

  percorrer(Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita.busca(criterio:newCriterio, campos: camposbReceita, ordenacao:ordernabReceita)){ bReceitas ->

    naturezaReceita1D = bReceitas.receita.natureza.numero.subTexto(0,1);
    naturezaReceita2D = bReceitas.receita.natureza.numero.subTexto(0,2);

    isDeducao = bReceitas.deducaoExercicio.id > 0;
    isIntra = naturezaReceita1D in ["7","8"];

    grupo = [natureza: naturezaReceita2D, 
             isIntra: isIntra, 
             isDeducao: isDeducao]

    se(mapReceitas[grupo]){
      mapReceitas[grupo] = [
        valorRealizado: mapReceitas[grupo].valorRealizado + bReceitas.valorRealizado
      ]
    }senao{
      mapReceitas[grupo] = [
        valorRealizado: bReceitas.valorRealizado
      ]
    }
 
    // Lista de Deduçoes
    se(bReceitas.deducaoExercicio.deducaoReceita.id > 0){  
      chaveDeducao = [chave: bReceitas.deducaoExercicio.deducaoReceita.id, natureza: bReceitas.receita.natureza.numero.take(1)]
      se(mapDeducoes[chaveDeducao]){
        mapDeducoes[chaveDeducao] << [
          valorDeducao: mapDeducoes[chaveDeducao].valorDeducao + Numeros.arredonda(bReceitas.valorRealizado,2),
        ];
      }senao{
        mapDeducoes[chaveDeducao] = [
          nomeDeducao: bReceitas.deducaoExercicio.deducaoReceita.descricao,
          valorDeducao: Numeros.arredonda(bReceitas.valorRealizado,2)
        ]   
      }
    }
  }
}

mapReceitas.each{ k, v ->

  naturezaReceita1D = k.natureza.subTexto(0,1);

  se(k.isDeducao){

    switch(naturezaReceita1D){
      case "1": wTotalReceitaCorrenteRed += v.valorRealizado; wTotalReceitaCorrenteBruta += v.valorRealizado; break;
      case "2": wTotalReceitaCapitalRed += v.valorRealizado; wTotalReceitaCapitalBruta += v.valorRealizado; break;
      case "7": wTotalReceitaCorrenteIntraRed += v.valorRealizado; wTotalReceitaCorrenteIntraBruta += v.valorRealizado; break;
      case "8": wTotalReceitaCapitalIntraRed += v.valorRealizado; wTotalReceitaCapitalIntraBruta += v.valorRealizado; break;
    }

    switch(k.natureza){
      case "11": wTotalReceitaImpostosTaxasContribMelhoriaRed += v.valorRealizado; break;
      case "12": wTotalReceitaContribuicoesRed += v.valorRealizado; break;
      case "13": wTotalReceitaPatrimonialRed += v.valorRealizado; break;
      case "14": wTotalReceitaAgropecuariaRed += v.valorRealizado; break;
      case "15": wTotalIndustrialRed += v.valorRealizado; break;
      case "16": wTotalReceitaServicosRed += v.valorRealizado; break;
      case "17": wTotalReceitaTransferenciasCorrentesRed += v.valorRealizado; break;
      case "19": wTotalOutrasReceitasRed += v.valorRealizado; break;
      case "21": wTotalOperacoesDeCreditosRed += v.valorRealizado; break;
      case "22": wTotalAlienacaoDeBensRed += v.valorRealizado; break;
      case "23": wTotalAmortizacaoDeemprestimosRed += v.valorRealizado; break;
      case "24": wTotalTransferenciasDeCapitalRed += v.valorRealizado; break;
      case "29": wTotalOutrasReceitasDeCapitalRed += v.valorRealizado; break;
      case "71": wTotalReceitaImpostosTaxasContribMelhoriaIntraRed += v.valorRealizado; break;
      case "72": wTotalReceitaContribuicoesIntraRed += v.valorRealizado; break;
      case "73": wTotalReceitaPatrimonialIntraRed += v.valorRealizado; break;
      case "74": wTotalReceitaAgropecuariaIntraRed += v.valorRealizado; break;
      case "75": wTotalIndustrialIntraRed += v.valorRealizado; break;
      case "76": wTotalReceitaServicosIntraRed += v.valorRealizado; break;
      case "77": wTotalReceitaTransferenciasCorrentesIntraRed += v.valorRealizado; break;
      case "79": wTotalOutrasReceitasIntraRed += v.valorRealizado; break;
      case "81": wTotalOperacoesDeCreditosIntraRed += v.valorRealizado; break;
      case "82": wTotalAlienacaoDeBensIntraRed += v.valorRealizado; break;
      case "83": wTotalAmortizacaoDeemprestimosIntraRed += v.valorRealizado; break;
      case "84": wTotalTransferenciasDeCapitalIntraRed += v.valorRealizado; break;
      case "89": wTotalOutrasReceitasDeCapitalIntraRed += v.valorRealizado; break;
    }

  }senao{

    switch(naturezaReceita1D){
      case "1": wTotalReceitaCorrente += v.valorRealizado; wTotalReceitaCorrenteBruta += v.valorRealizado; break;
      case "2": wTotalReceitaCapital += v.valorRealizado; wTotalReceitaCapitalBruta += v.valorRealizado; break;
      case "7": wTotalReceitaCorrenteIntra += v.valorRealizado; wTotalReceitaCorrenteIntraBruta += v.valorRealizado; break;
      case "8": wTotalReceitaCapitalIntra += v.valorRealizado; wTotalReceitaCapitalIntraBruta += v.valorRealizado; break;
    }

    switch(k.natureza){
      case "11": wTotalReceitaImpostosTaxasContribMelhoria += v.valorRealizado; break;
      case "12": wTotalReceitaContribuicoes += v.valorRealizado; break;
      case "13": wTotalReceitaPatrimonial += v.valorRealizado; break;
      case "14": wTotalReceitaAgropecuaria += v.valorRealizado; break;
      case "15": wTotalIndustrial += v.valorRealizado; break;
      case "16": wTotalReceitaServicos += v.valorRealizado; break;
      case "17": wTotalReceitaTransferenciasCorrentes += v.valorRealizado; break;
      case "19": wTotalOutrasReceitas += v.valorRealizado; break;
      case "21": wTotalOperacoesDeCreditos += v.valorRealizado; break;
      case "22": wTotalAlienacaoDeBens += v.valorRealizado; break;
      case "23": wTotalAmortizacaoDeemprestimos += v.valorRealizado; break;
      case "24": wTotalTransferenciasDeCapital += v.valorRealizado; break;
      case "29": wTotalOutrasReceitasDeCapital += v.valorRealizado; break;
      case "71": wTotalReceitaImpostosTaxasContribMelhoriaIntra += v.valorRealizado; break;
      case "72": wTotalReceitaContribuicoesIntra += v.valorRealizado; break;
      case "73": wTotalReceitaPatrimonialIntra += v.valorRealizado; break;
      case "74": wTotalReceitaAgropecuariaIntra += v.valorRealizado; break;
      case "75": wTotalIndustrialIntra += v.valorRealizado; break;
      case "76": wTotalReceitaServicosIntra += v.valorRealizado; break;
      case "77": wTotalReceitaTransferenciasCorrentesIntra += v.valorRealizado; break;
      case "79": wTotalOutrasReceitasIntra += v.valorRealizado; break;
      case "81": wTotalOperacoesDeCreditosIntra += v.valorRealizado; break;
      case "82": wTotalAlienacaoDeBensIntra += v.valorRealizado; break;
      case "83": wTotalAmortizacaoDeemprestimosIntra += v.valorRealizado; break;
      case "84": wTotalTransferenciasDeCapitalIntra += v.valorRealizado; break;
      case "89": wTotalOutrasReceitasDeCapitalIntra += v.valorRealizado; break;
    }
  }
}

se(p_deducao == 'N'){
  wTotalReceitaCorrente += wTotalReceitaCorrenteRed;
  wTotalReceitaImpostosTaxasContribMelhoria += wTotalReceitaImpostosTaxasContribMelhoriaRed;
  wTotalReceitaContribuicoes += wTotalReceitaContribuicoesRed;
  wTotalReceitaPatrimonial += wTotalReceitaPatrimonialRed;
  wTotalReceitaAgropecuaria += wTotalReceitaAgropecuariaRed;
  wTotalIndustrial += wTotalIndustrialRed;
  wTotalReceitaServicos += wTotalReceitaServicosRed;
  wTotalReceitaTransferenciasCorrentes += wTotalReceitaTransferenciasCorrentesRed;
  wTotalOutrasReceitas += wTotalOutrasReceitasRed;
  wTotalReceitaCapital += wTotalReceitaCapitalRed;
  wTotalOperacoesDeCreditos += wTotalOperacoesDeCreditosRed;
  wTotalAlienacaoDeBens += wTotalAlienacaoDeBensRed;
  wTotalAmortizacaoDeemprestimos += wTotalAmortizacaoDeemprestimosRed;
  wTotalTransferenciasDeCapital += wTotalTransferenciasDeCapitalRed;
  wTotalOutrasReceitasDeCapital += wTotalOutrasReceitasDeCapitalRed;
  wTotalReceitaCorrenteIntra += wTotalReceitaCorrenteIntraRed;
  wTotalReceitaImpostosTaxasContribMelhoriaIntra += wTotalReceitaImpostosTaxasContribMelhoriaIntraRed;
  wTotalReceitaContribuicoesIntra += wTotalReceitaContribuicoesIntraRed;
  wTotalReceitaPatrimonialIntra += wTotalReceitaPatrimonialIntraRed;
  wTotalReceitaAgropecuariaIntra += wTotalReceitaAgropecuariaIntraRed;
  wTotalIndustrialIntra += wTotalIndustrialIntraRed;
  wTotalReceitaServicosIntra += wTotalReceitaServicosIntraRed;
  wTotalReceitaTransferenciasCorrentesIntra += wTotalReceitaTransferenciasCorrentesIntraRed;
  wTotalOutrasReceitasIntra += wTotalOutrasReceitasIntraRed;
  wTotalReceitaCapitalIntra += wTotalReceitaCapitalIntraRed;
  wTotalOperacoesDeCreditosIntra += wTotalOperacoesDeCreditosIntraRed;
  wTotalAlienacaoDeBensIntra += wTotalAlienacaoDeBensIntraRed;
  wTotalAmortizacaoDeemprestimosIntra += wTotalAmortizacaoDeemprestimosIntraRed;
  wTotalTransferenciasDeCapitalIntra += wTotalTransferenciasDeCapitalIntraRed;
  wTotalOutrasReceitasDeCapitalIntra += wTotalOutrasReceitasDeCapitalIntraRed;
    
  wTotalReceitaCorrenteRed = 0.0;
  wTotalReceitaImpostosTaxasContribMelhoriaRed = 0.0;
  wTotalReceitaContribuicoesRed = 0.0;
  wTotalReceitaPatrimonialRed = 0.0;
  wTotalReceitaAgropecuariaRed = 0.0;
  wTotalIndustrialRed = 0.0;
  wTotalReceitaServicosRed = 0.0;
  wTotalReceitaTransferenciasCorrentesRed = 0.0;
  wTotalOutrasReceitasRed = 0.0;
  wTotalReceitaCapitalRed = 0.0;
  wTotalOperacoesDeCreditosRed = 0.0;
  wTotalAlienacaoDeBensRed = 0.0;
  wTotalAmortizacaoDeemprestimosRed = 0.0;
  wTotalTransferenciasDeCapitalRed = 0.0;
  wTotalOutrasReceitasDeCapitalRed = 0.0;
  wTotalReceitaCorrenteIntraRed = 0.0;
  wTotalReceitaImpostosTaxasContribMelhoriaIntraRed = 0.0;
  wTotalReceitaContribuicoesIntraRed = 0.0;
  wTotalReceitaPatrimonialIntraRed = 0.0;
  wTotalReceitaAgropecuariaIntraRed = 0.0;
  wTotalIndustrialIntraRed = 0.0;
  wTotalReceitaServicosIntraRed = 0.0;
  wTotalReceitaTransferenciasCorrentesIntraRed = 0.0;
  wTotalOutrasReceitasIntraRed = 0.0;
  wTotalReceitaCapitalIntraRed = 0.0;
  wTotalOperacoesDeCreditosIntraRed = 0.0;
  wTotalAlienacaoDeBensIntraRed = 0.0;
  wTotalAmortizacaoDeemprestimosIntraRed = 0.0;
  wTotalTransferenciasDeCapitalIntraRed = 0.0;
  wTotalOutrasReceitasDeCapitalIntraRed = 0.0;
}

se(p_desconsideraIntra == "N"){
  wTotalReceitaCorrente += wTotalReceitaCorrenteIntra;
  wTotalReceitaImpostosTaxasContribMelhoria += wTotalReceitaImpostosTaxasContribMelhoriaIntra;
  wTotalReceitaContribuicoes += wTotalReceitaContribuicoesIntra;
  wTotalReceitaPatrimonial += wTotalReceitaPatrimonialIntra;
  wTotalReceitaAgropecuaria += wTotalReceitaAgropecuariaIntra;
  wTotalIndustrial += wTotalIndustrialIntra;
  wTotalReceitaServicos += wTotalReceitaServicosIntra;
  wTotalReceitaTransferenciasCorrentes += wTotalReceitaTransferenciasCorrentesIntra;
  wTotalOutrasReceitas += wTotalOutrasReceitasIntra;
  wTotalReceitaCapital += wTotalReceitaCapitalIntra;
  wTotalOperacoesDeCreditos += wTotalOperacoesDeCreditosIntra;
  wTotalAlienacaoDeBens += wTotalAlienacaoDeBensIntra;
  wTotalAmortizacaoDeemprestimos += wTotalAmortizacaoDeemprestimosIntra;
  wTotalTransferenciasDeCapital += wTotalTransferenciasDeCapitalIntra;
  wTotalOutrasReceitasDeCapital += wTotalOutrasReceitasDeCapitalIntra;

  wTotalReceitaCorrenteBruta += wTotalReceitaCorrenteIntraBruta;
  wTotalReceitaCapitalBruta += wTotalReceitaCapitalIntraBruta;
}

listaReceitasCorrentes = [];
listaReceitasCapital = [];
listaReceitasCorrentesIntra = [];
listaReceitasCapitalIntra = [];

listaReceitasCorrentes << [
  wTotalReceitaCorrente: wTotalReceitaCorrente,
  wTotalReceitaImpostosTaxasContribMelhoria: wTotalReceitaImpostosTaxasContribMelhoria,
  wTotalReceitaContribuicoes: wTotalReceitaContribuicoes,
  wTotalReceitaPatrimonial: wTotalReceitaPatrimonial,
  wTotalReceitaAgropecuaria: wTotalReceitaAgropecuaria,
  wTotalIndustrial: wTotalIndustrial,
  wTotalReceitaServicos: wTotalReceitaServicos,
  wTotalReceitaTransferenciasCorrentes: wTotalReceitaTransferenciasCorrentes,
  wTotalOutrasReceitas: wTotalOutrasReceitas,
  wTotalReceitaCapital: wTotalReceitaCapital
];

listaReceitasCapital << [
  wTotalOperacoesDeCreditos: wTotalOperacoesDeCreditos,
  wTotalAlienacaoDeBens: wTotalAlienacaoDeBens,
  wTotalAmortizacaoDeemprestimos: wTotalAmortizacaoDeemprestimos,
  wTotalTransferenciasDeCapital: wTotalTransferenciasDeCapital,
  wTotalOutrasReceitasDeCapital: wTotalOutrasReceitasDeCapital,
];

listaReceitasCorrentesIntra << [
  wTotalReceitaCorrenteIntra: wTotalReceitaCorrenteIntra,
  wTotalReceitaImpostosTaxasContribMelhoriaIntra: wTotalReceitaImpostosTaxasContribMelhoriaIntra,
  wTotalReceitaContribuicoesIntra: wTotalReceitaContribuicoesIntra,
  wTotalReceitaPatrimonialIntra: wTotalReceitaPatrimonialIntra,
  wTotalReceitaAgropecuariaIntra: wTotalReceitaAgropecuariaIntra,
  wTotalIndustrialIntra: wTotalIndustrialIntra,
  wTotalReceitaServicosIntra: wTotalReceitaServicosIntra,
  wTotalReceitaTransferenciasCorrentesIntra: wTotalReceitaTransferenciasCorrentesIntra,
  wTotalOutrasReceitasIntra: wTotalOutrasReceitasIntra,
  wTotalReceitaCapitalIntra: wTotalReceitaCapitalIntra
];

listaReceitasCapitalIntra << [
  wTotalOperacoesDeCreditosIntra: wTotalOperacoesDeCreditosIntra,
  wTotalAlienacaoDeBensIntra: wTotalAlienacaoDeBensIntra,
  wTotalAmortizacaoDeemprestimosIntra: wTotalAmortizacaoDeemprestimosIntra,
  wTotalTransferenciasDeCapitalIntra: wTotalTransferenciasDeCapitalIntra,
  wTotalOutrasReceitasDeCapitalIntra: wTotalOutrasReceitasDeCapitalIntra,
];

listaDeducoesCorrentes = [];
listaDeducoesCapital = [];
listaDeducoesCorrentesIntra = [];
listaDeducoesCapitalIntra = [];

mapDeducoes.each{ a, b ->
  
  se(b.valorDeducao != 0){
    se(a.natureza in ["1","7"]){
      se(p_desconsideraIntra == "SEPARAR" && a.natureza == "7"){
        listaDeducoesCorrentesIntra << [ nomeDeducao: b.nomeDeducao,
                                         valorDeducao: b.valorDeducao ] 
      }senao{
        listaDeducoesCorrentes << [ nomeDeducao: b.nomeDeducao,
                                    valorDeducao: b.valorDeducao ] 
      }
    }senao{
      se(p_desconsideraIntra == "SEPARAR" && a.natureza == "8"){
        listaDeducoesCapitalIntra << [ nomeDeducao: b.nomeDeducao,
                                       valorDeducao: b.valorDeducao ] 
      }senao{
        listaDeducoesCapital << [ nomeDeducao: b.nomeDeducao,
                                    valorDeducao: b.valorDeducao ] 
      }
    }
  }
}

/*------------------------------------------------------------------*/

//Despesas Correntes
wnomeNaturezaDespesa30 = "";
wTotalDespesasCorrente = 0.0; 
//Despesas Correntes Intra
wnomeNaturezaDespesaIntra30 = "";
wTotalDespesasCorrenteIntra = 0.0; 
//Despesas Capital
wnomeNaturezaDespesa40 = "";
wTotalDespesasCapital = 0.0; 
//Despesas Capital Intra
wnomeNaturezaDespesaIntra40 = "";
wTotalDespesasCapitalIntra = 0.0; 
wnomeNaturezaDespesa90 = 0.0;
wTotalReservaContingencia = 0.0;

mapDespesas = [:];

/*-------------FONTE DE DADOS DESPESAS--------------*/ 
camposbDespesa = "exercicio.ano,entidade.id,mes,despesa.natureza.numero,valorEmpenhado,valorLiquidado,valorPago,naturezaNivel2.numero,naturezaNivel2.nivel,naturezaNivel2.descricao,naturezaNivel1.descricao"
criteriosBalDespesa = "exercicio.ano = $p_exercicio"
ordernabdespesa = "mes asc, despesa.natureza.numero asc"

for(ent in listaEntidade){

  for(newMes in p_periodo_inicial..p_periodo_final){

    newCriterio = criteriosBalDespesa.concat(" and entidade.id = $ent and mes = $newMes")

    percorrer(Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa.busca(criterio:newCriterio, campos: camposbDespesa, ordenacao:ordernabdespesa)){ bDespesas ->

      naturezaDespesa1D = bDespesas.despesa.natureza.numero.subTexto(0,1);
      isIntra = bDespesas.despesa.natureza.numero.subTexto(2,2) == '91';

      if(p_desconsideraIntra == "S" && isIntra) { continuar(); }

      valorEmpenhado  = bDespesas.valorEmpenhado?:0.0;
      valorLiquidado  = bDespesas.valorLiquidado?:0.0;
      valorPago       = bDespesas.valorPago?:0.0;

      valorRealizado = 0.0;
      switch(p_liquidada){
        case "E": valorRealizado = valorEmpenhado; break;
        case "L": valorRealizado = valorLiquidado; break;
        case "P": valorRealizado = valorPago; break;
      }

      //TOTAL DESPESAS CORRENTES
      se(naturezaDespesa1D == '3'){
        se(p_desconsideraIntra == "SEPARAR" && isIntra){
          wnomeNaturezaDespesaIntra30 = bDespesas.naturezaNivel1.descricao;
          wTotalDespesasCorrenteIntra += Numeros.arredonda(valorRealizado,2);
        }senao{
          wnomeNaturezaDespesa30 = bDespesas.naturezaNivel1.descricao;
          wTotalDespesasCorrente += Numeros.arredonda(valorRealizado,2);
        }
      }
      
      //TOTAL DESPESAS CAPITAL
      se(naturezaDespesa1D == '4'){
        se(p_desconsideraIntra == "SEPARAR" && isIntra){
          wnomeNaturezaDespesaIntra40 = bDespesas.naturezaNivel1.descricao;
          wTotalDespesasCapitalIntra += Numeros.arredonda(valorRealizado,2);
        }senao{
          wnomeNaturezaDespesa40 = bDespesas.naturezaNivel1.descricao;
          wTotalDespesasCapital += Numeros.arredonda(valorRealizado,2);
        }
      }

      //TOTAL RESERVA DE CONTIGENCIA
      se(naturezaDespesa1D == '9'){
        wnomeNaturezaDespesa90 = bDespesas.naturezaNivel1.descricao;
        wTotalReservaContingencia += Numeros.arredonda(valorRealizado,2);
      }

      grupo = [ descNatureza2: bDespesas.naturezaNivel2.descricao,
                numNatureza2: bDespesas.naturezaNivel2.numero,
                nivel2: bDespesas.naturezaNivel2.nivel,
                nivelDespesa: bDespesas.despesa.natureza.nivel ];  

      if(p_desconsideraIntra == "SEPARAR"){
        grupo = [ descNatureza2: bDespesas.naturezaNivel2.descricao,
                  numNatureza2: bDespesas.naturezaNivel2.numero,
                  nivel2: bDespesas.naturezaNivel2.nivel,
                  nivelDespesa: bDespesas.despesa.natureza.nivel,
                  isIntra: isIntra ]; 
      }

      se(mapDespesas[grupo]){
        mapDespesas[grupo] = [
          valorRealizado: mapDespesas[grupo].valorRealizado + valorRealizado
        ]
      }senao{
        mapDespesas[grupo] = [
          valorRealizado: valorRealizado
        ]
      }
    }
  }
}

listaDespesaCapital = [];
listaDespesaCorrentes = [];
listaDespesaReservaContigencia = [];
listaDespesaCorrentesIntra = [];
listaDespesaCapitalIntra = [];

mapDespesas.each{ k, v ->

  se(k.numNatureza2.subTexto(0,1) == "3" && v.valorRealizado > 0){
    se(p_desconsideraIntra == "SEPARAR" && k.isIntra){
      listaDespesaCorrentesIntra << [
        descricao: k.descNatureza2,
        valor: v.valorRealizado
      ];
    }senao{
      listaDespesaCorrentes << [
        descricao: k.descNatureza2,
        valor: v.valorRealizado
      ];
    }
  }

  se(k.numNatureza2.subTexto(0,1) == "4" && v.valorRealizado > 0){
    se(p_desconsideraIntra == "SEPARAR" && k.isIntra){
      listaDespesaCapitalIntra << [
        descricao: k.descNatureza2,
        valor: v.valorRealizado
      ];
    }senao{
      listaDespesaCapital << [
        descricao: k.descNatureza2,
        valor: v.valorRealizado
      ];
    }
  }

  se(k.numNatureza2.subTexto(0,1) == "9" && k.isIntra == false && v.valorRealizado > 0){
    listaDespesaReservaContigencia << [
      descricao: k.descNatureza2,
      valor: v.valorRealizado
    ];
  }

}

//Calcula Superavir/Deficit TOTAL
se(p_desconsideraIntra == "SEPARAR"){

  se((wTotalReceitaCorrenteBruta + wTotalReceitaCapitalBruta + wTotalReceitaCorrenteIntraBruta + wTotalReceitaCapitalIntraBruta) > (wTotalDespesasCorrente + wTotalDespesasCapital + wTotalDespesasCorrenteIntra + wTotalDespesasCapitalIntra + wTotalReservaContingencia)){
    wSuperavitTotal = (wTotalReceitaCorrenteBruta + wTotalReceitaCapitalBruta + wTotalReceitaCorrenteIntraBruta + wTotalReceitaCapitalIntraBruta) - (wTotalDespesasCorrente + wTotalDespesasCapital + wTotalDespesasCorrenteIntra + wTotalDespesasCapitalIntra + wTotalReservaContingencia);
  }senao{
    wDeficitTotal = (wTotalDespesasCorrente + wTotalDespesasCapital + wTotalDespesasCorrenteIntra + wTotalDespesasCapitalIntra + wTotalReservaContingencia) - (wTotalReceitaCorrenteBruta + wTotalReceitaCapitalBruta + wTotalReceitaCorrenteIntraBruta + wTotalReceitaCapitalIntraBruta);
  }

}senao{

  se((wTotalReceitaCorrenteBruta + wTotalReceitaCapitalBruta) > (wTotalDespesasCorrente + wTotalDespesasCapital + wTotalReservaContingencia)){
    wSuperavitTotal = (wTotalReceitaCorrenteBruta + wTotalReceitaCapitalBruta) - (wTotalDespesasCorrente + wTotalDespesasCapital + wTotalReservaContingencia);
  }senao{
    wDeficitTotal = (wTotalDespesasCorrente + wTotalDespesasCapital + wTotalReservaContingencia) - (wTotalReceitaCorrenteBruta + wTotalReceitaCapitalBruta);
  }

}

fonte.inserirLinha([
  listaDespesaCorrentes: listaDespesaCorrentes,
  listaDespesaCapital: listaDespesaCapital,
  listaDespesaCorrentesIntra: listaDespesaCorrentesIntra,
  listaDespesaCapitalIntra: listaDespesaCapitalIntra,
  listaDeducoesCorrentes: listaDeducoesCorrentes,
  listaDeducoesCapital: listaDeducoesCapital,
  listaDeducoesCorrentesIntra: listaDeducoesCorrentesIntra,
  listaDeducoesCapitalIntra: listaDeducoesCapitalIntra,
  listaReceitasCorrentes: listaReceitasCorrentes,
  listaReceitasCapital: listaReceitasCapital,
  listaReceitasCorrentesIntra: listaReceitasCorrentesIntra,
  listaReceitasCapitalIntra: listaReceitasCapitalIntra,
  listaDespesaReservaContigencia: listaDespesaReservaContigencia,
  wTotalReceitaCorrente: wTotalReceitaCorrente,
  wTotalReceitaCorrenteRed: wTotalReceitaCorrenteRed,
  wTotalReceitaCorrenteBruta: wTotalReceitaCorrenteBruta,
  wTotalReceitaCorrenteIntra: wTotalReceitaCorrenteIntra,
  wTotalReceitaCorrenteIntraRed: wTotalReceitaCorrenteIntraRed,
  wTotalReceitaCorrenteIntraBruta: wTotalReceitaCorrenteIntraBruta,
  wTotalReceitaCapital: wTotalReceitaCapital,
  wTotalReceitaCapitalRed: wTotalReceitaCapitalRed,
  wTotalReceitaCapitalBruta: wTotalReceitaCapitalBruta,
  wTotalReceitaCapitalIntra: wTotalReceitaCapitalIntra,
  wTotalReceitaCapitalIntraRed: wTotalReceitaCapitalIntraRed,
  wTotalReceitaCapitalIntraBruta: wTotalReceitaCapitalIntraBruta,
  wTotalDespesasCorrente: wTotalDespesasCorrente,
  wTotalDespesasCapital: wTotalDespesasCapital,
  wTotalDespesasCorrenteIntra: wTotalDespesasCorrenteIntra,
  wTotalDespesasCapitalIntra: wTotalDespesasCapitalIntra,
  wTotalReservaContingencia: wTotalReservaContingencia,
  wSuperavitReceitaCorrente: wSuperavitReceitaCorrente,
  wDeficitReceitaCorrente: wDeficitReceitaCorrente,
  wnomeNaturezaDespesa30: wnomeNaturezaDespesa30,
  wnomeNaturezaDespesa40: wnomeNaturezaDespesa40,
  wnomeNaturezaDespesa90: wnomeNaturezaDespesa90,
  wnomeNaturezaDespesaIntra30: wnomeNaturezaDespesaIntra30,
  wnomeNaturezaDespesaIntra40: wnomeNaturezaDespesaIntra40,
  wSuperavitTotal: wSuperavitTotal,
  wDeficitTotal: wDeficitTotal,
  listaAssinaturas: listaAssinaturas,
  siaficIdentificacao: siaficIdentificacao,
  mesInicio: "" + p_periodo_inicial,
  mesFim: "" + p_periodo_final
]);

retornar fonte;
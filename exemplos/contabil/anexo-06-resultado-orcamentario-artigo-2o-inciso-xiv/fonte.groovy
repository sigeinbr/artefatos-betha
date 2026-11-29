utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

/*DEFINIÇÃO DA FONTE DE DADOS DINÂMICA*/
esquema = [
  wTotalReceitaCorrente : Esquema.numero,
  wTotalReceitaImpostosTaxasContribMelhoria : Esquema.numero,
  wTotalReceitaContribuicoes : Esquema.numero,
  wTotalReceitaPatrimonial : Esquema.numero,
  wTotalReceitaAgropecuaria : Esquema.numero,
  wTotalIndustrial : Esquema.numero,
  wTotalReceitaServicos : Esquema.numero,
  wTotalReceitaTransferenciasCorrentes : Esquema.numero,
  wTotalOutrasReceitas : Esquema.numero,
  wTotalReceitaCapital : Esquema.numero,
  wTotalOperacoesDeCreditos : Esquema.numero,
  wTotalAlienacaoDeBens : Esquema.numero,
  wTotalAmortizacaoDeemprestimos : Esquema.numero,
  wTotalTransferenciasDeCapital : Esquema.numero,
  wTotalOutrasReceitasDeCapital : Esquema.numero,
  wSuperavitPrevisto : Esquema.numero,
  wDeficitPrevisto : Esquema.numero,
  wTotalReceitaCorrenteCalc : Esquema.numero,
  wTotalReceitaCapitalCalc : Esquema.numero,
  wSuperavitTotal : Esquema.numero,
  wDeficitTotal : Esquema.numero,  
  wTotalReceitaCorrentePrevisto : Esquema.numero,
  wTotalReceitaImpostosTaxasContribMelhoriaPrevisto : Esquema.numero,
  wTotalReceitaContribuicoesPrevisto : Esquema.numero,
  wTotalReceitaPatrimonialPrevisto : Esquema.numero,
  wTotalReceitaAgropecuariaPrevisto : Esquema.numero,
  wTotalIndustrialPrevisto : Esquema.numero,
  wTotalReceitaServicosPrevisto : Esquema.numero,
  wTotalReceitaTransferenciasCorrentesPrevisto : Esquema.numero,
  wTotalOutrasReceitasPrevisto : Esquema.numero,
  wTotalReceitaCapitalPrevisto : Esquema.numero,
  wTotalOperacoesDeCreditosPrevisto : Esquema.numero,
  wTotalAlienacaoDeBensPrevisto : Esquema.numero,
  wTotalAmortizacaoDeemprestimosPrevisto : Esquema.numero,
  wTotalTransferenciasDeCapitalPrevisto : Esquema.numero,
  wTotalOutrasReceitasDeCapitalPrevisto : Esquema.numero,
  wTotalReceitaCorrenteRedPrevisto : Esquema.numero,
  wTotalReceitaCorrenteRed : Esquema.numero,
  wTotalReceitaCapitalRed : Esquema.numero,
  wTotalReceitaCapitalRedPrevisto : Esquema.numero, 
  difReceitaCorrenteCalc : Esquema.numero,
  difReceitaCapitalCalc : Esquema.numero,
  difTotalReceitaCorrente : Esquema.numero,
  difReceitaImpostosTaxasContribMelhoria : Esquema.numero,
  difTotalReceitaContribuicoes: Esquema.numero,
  difTotalReceitaPatrimonial : Esquema.numero,
  difTotalReceitaAgropecuaria: Esquema.numero,
  difTotalIndustrial : Esquema.numero,
  difTotalReceitaServicos: Esquema.numero,
  difTotalReceitaTransferenciasCorrentes : Esquema.numero,
  difTotalOutrasReceitas : Esquema.numero,
  difTotalReceitaCapital : Esquema.numero,
  difTotalOperacoesDeCreditos : Esquema.numero,
  difTotalAlienacaoDeBens : Esquema.numero,
  difTotalAmortizacaoDeemprestimos : Esquema.numero,
  difTotalTransferenciasDeCapital : Esquema.numero,
  difTotalOutrasReceitasDeCapital : Esquema.numero, 
  difTotalReceitaCorrenteRed: Esquema.numero,
  difTotalReceitaCapitalRed: Esquema.numero,
  wSomaPrevisto : Esquema.numero,
  wSomaExecucao : Esquema.numero,
  wdifSoma : Esquema.numero,
  wSomaDespesa : Esquema.numero,
  wSomaTotal : Esquema.numero,
  wSomaDespesaExecucao: Esquema.numero,
  wSuperavitExecucao: Esquema.numero,
  wDeficitExecucao: Esquema.numero,
  wSomaTotalExecucao: Esquema.numero,
  wCorrenteDotacao: Esquema.numero,
  wCorrenteExecucao: Esquema.numero,
  wPessoalDotacao: Esquema.numero,
  wPessoalExecucao: Esquema.numero,
  wJurosDotacao: Esquema.numero,
  wJurosExecucao: Esquema.numero,
  wOutrasDespesasDotacao: Esquema.numero,
  wOutrasDespesasExecucao: Esquema.numero,
  wCapitalDotacao: Esquema.numero,
  wCapitalExecucao: Esquema.numero,
  wInvestimentosDotacao: Esquema.numero,
  wInvestimentosExecucao: Esquema.numero,
  wInversoesDotacao: Esquema.numero,
  wInversoesExecucao: Esquema.numero,
  wAmortizacaoDotacao: Esquema.numero,
  wAmortizacaoExecucao: Esquema.numero,
  wContingenciaDotacao: Esquema.numero,
  wContingenciaExecucao: Esquema.numero,
  wRPPSDotacao: Esquema.numero,
  wRPPSExecucao: Esquema.numero,
  difCorrentes: Esquema.numero,
  difPessoal: Esquema.numero,
  difJuros: Esquema.numero,
  difOutrasDespesas: Esquema.numero,
  difCapital: Esquema.numero,
  difInvestimentos: Esquema.numero,
  difInversoes: Esquema.numero,
  difAmortizacao: Esquema.numero,
  difContigencia: Esquema.numero,
  difRPPS  : Esquema.numero,
  difDeficit : Esquema.numero,
  difSuperavit : Esquema.numero,
  difSomaTotal : Esquema.numero,
  difSomaDespesa : Esquema.numero,
  exercicio : Esquema.caracter,
  mesInicio : Esquema.caracter,
  listaDeducoesRelaorio : Esquema.lista(
    Esquema.objeto([
      nomeDeducao : Esquema.caracter,
      valorDeducao :  Esquema.numero,
      valorDeducaoPrevisto:  Esquema.numero,
      difvalorDeducao:  Esquema.numero
    ])),
  listaDeducoesCapital: Esquema.lista(
    Esquema.objeto([
      nomeDeducao : Esquema.caracter,
      valorDeducao :  Esquema.numero,
      valorDeducaoPrevisto:  Esquema.numero,
      difvalorDeducao:  Esquema.numero
    ])),
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                               cpf: Esquema.caracter,
                                               funcao: Esquema.caracter,
                                               complemento: Esquema.caracter ]),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

/*VARIAVEIS*/
//Receita Corrente
wReceitaCcorrente = 0.0;
wTotalReceitaCorrente = 0.0;
wReceitaCcorrenteRed = 0.0;
wTotalReceitaCorrenteRed = 0.0;
wReceitaCcorrentePrevisto = 0.0;
wTotalReceitaCorrentePrevisto = 0.0;
wReceitaCcorrenteRedPrevisto = 0.0;
wTotalReceitaCorrenteRedPrevisto = 0.0;
wTotalReceitaCorrenteCalcPrevisto = 0.0;
wTotalReceitaCapitalCalcPrevisto = 0.0;
//Impostos, Taxas e Contribuições de Melhoria
wReceitaImpostosTaxasContribMelhoria = 0.0;
wTotalReceitaImpostosTaxasContribMelhoria = 0.0;
wReceitaImpostosTaxasContribMelhoriaPrevisto = 0.0;
wTotalReceitaImpostosTaxasContribMelhoriaPrevisto = 0.0;
wReceitaImpostosTaxasContribMelhoriaRedPrevisto = 0.0;
wTotalReceitaImpostosTaxasContribMelhoriaRedPrevisto = 0.0;
//Contribuições
wReceitaContribuicoes = 0.0;
wTotalReceitaContribuicoes = 0.0;
wReceitaContribuicoesPrevisto = 0.0;
wTotalReceitaContribuicoesPrevisto = 0.0;
//Receita Patrimonial
wReceitaPatrimonial = 0.0;
wTotalReceitaPatrimonial = 0.0;
wReceitaPatrimonialPrevisto = 0.0;
wTotalReceitaPatrimonialPrevisto = 0.0;
//Receita Agropecuaria
wReceitaAgropecuaria = 0.0;
wTotalReceitaAgropecuaria = 0.0;
wReceitaAgropecuariaPrevisto = 0.0;
wTotalReceitaAgropecuariaPrevisto = 0.0;
//Receita Industrial
wReceitaIndustrial = 0.0;
wTotalIndustrial = 0.0;
wReceitaIndustrialPrevisto = 0.0;
wTotalIndustrialPrevisto = 0.0;
//Receita de Serviços
wReceitaServicos = 0.0;
wTotalReceitaServicos = 0.0;
wReceitaServicosPrevisto = 0.0;
wTotalReceitaServicosPrevisto = 0.0;
//Transferências Correntes
wReceitaTransferenciasCorrentes = 0.0;
wTotalReceitaTransferenciasCorrentes = 0.0;
wReceitaTransferenciasCorrentesPrevisto = 0.0;
wTotalReceitaTransferenciasCorrentesPrevisto = 0.0;
//Outras Receitas Correntes
wOutrasReceitas = 0.0;
wTotalOutrasReceitas = 0.0;
wOutrasReceitasPrevisto = 0.0;
wTotalOutrasReceitasPrevisto = 0.0;
//Receita de Capital
wReceitaCapital = 0.0;
wTotalReceitaCapital = 0.0;
wReceitaCapitalPrevisto = 0.0;
wTotalReceitaCapitalPrevisto = 0.0;
wTotalReceitaCapitalRed = 0.0;
wTotalReceitaCapitalRedPrevisto = 0.0;
//Operações de Crédito
wOperacoesDeCreditos = 0.0;
wTotalOperacoesDeCreditos = 0.0;
wOperacoesDeCreditosPrevisto = 0.0;
wTotalOperacoesDeCreditosPrevisto = 0.0;
//Alienação de Bens
wAlienacaoDeBens = 0.0;
wTotalAlienacaoDeBens = 0.0;
wAlienacaoDeBensPrevisto = 0.0;
wTotalAlienacaoDeBensPrevisto = 0.0;
//Amortização de Empréstimos
wAmortizacaoDeemprestimos = 0.0;
wTotalAmortizacaoDeemprestimos = 0.0;
wAmortizacaoDeemprestimosPrevisto = 0.0;
wTotalAmortizacaoDeemprestimosPrevisto = 0.0;
//Transferências de Capital
wTransferenciasDeCapital = 0.0;
wTotalTransferenciasDeCapital = 0.0;
wTransferenciasDeCapitalPrevisto = 0.0;
wTotalTransferenciasDeCapitalPrevisto = 0.0;
//Outras Receitas Correntes
wOutrasReceitasDeCapital = 0.0;
wTotalOutrasReceitasDeCapital = 0.0;
wOutrasReceitasDeCapitalPrevisto = 0.0;
wTotalOutrasReceitasDeCapitalPrevisto = 0.0;
//Superavit e Deficit
wSuperavitPrevisto = 0.0;
wDeficitPrevisto = 0.0;
wTotalReceitaCapitalCalc = 0.0;
wTotalReceitaCorrenteCalc = 0.0;
wSuperavitTotal = 0.0;
wDeficitTotal = 0.0;
//Diferenças
difReceitaCorrenteCalc = 0.0;
difReceitaCapitalCalc = 0.0;
difTotalReceitaCorrente = 0.0;
difReceitaImpostosTaxasContribMelhoria = 0.0;
difTotalReceitaContribuicoes = 0.0;
difTotalReceitaPatrimonial = 0.0;
difTotalReceitaAgropecuaria = 0.0;
difTotalIndustrial = 0.0;
difTotalReceitaServicos = 0.0;
difTotalReceitaTransferenciasCorrentes = 0.0;
difTotalOutrasReceitas = 0.0;
difTotalReceitaCapital = 0.0;
difTotalOperacoesDeCreditos = 0.0;
difTotalAlienacaoDeBens = 0.0;
difTotalAmortizacaoDeemprestimos = 0.0;
difTotalTransferenciasDeCapital = 0.0;
difTotalOutrasReceitasDeCapital = 0.0;
wSomaPrevisto = 0.0;
wSomaExecucao = 0.0;
wdifSoma = 0.0;
wValorPrevisto = 0.0;
wValorEmpenhado = 0.0;
wSomaDespesa = 0.0;
wSomaTotal = 0.0;
wSomaDespesaExecucao = 0.0;
wSuperavitExecucao = 0.0;
wDeficitExecucao = 0.0;
wSomaTotalExecucao = 0.0;
wCorrenteDotacao = 0.0;
wCorrenteExecucao = 0.0;
wPessoalDotacao = 0.0;
wPessoalExecucao = 0.0;
wJurosDotacao = 0.0;
wJurosExecucao = 0.0;
wOutrasDespesasDotacao = 0.0;
wOutrasDespesasExecucao = 0.0;
wCapitalDotacao = 0.0;
wCapitalExecucao = 0.0;
wInvestimentosDotacao = 0.0;
wInvestimentosExecucao = 0.0;
wInversoesDotacao = 0.0;
wInversoesExecucao = 0.0;
wAmortizacaoDotacao = 0.0;
wAmortizacaoExecucao = 0.0;
wContingenciaDotacao = 0.0;
wContingenciaExecucao = 0.0;
wRPPSDotacao = 0.0;
wRPPSExecucao = 0.0;
difCorrentes = 0.0;
difPessoal = 0.0;
difJuros = 0.0;
difOutrasDespesas = 0.0;
difCapital = 0.0;
difInvestimentos = 0.0;
difInversoes = 0.0;
difAmortizacao = 0.0;
difContigencia = 0.0;
difRPPS = 0.0;
difDeficit = 0.0;
difSuperavit = 0.0;
difSomaTotal = 0.0;
difSomaDespesa = 0.0;

valorDeducao = 0.0;
nomeDeducao = "";
listaDeducoes = [:];
mapaDespesa = [:];

/*Parametros*/
p_exercicio = parametros.p_exercicio.valor;
p_periodo_inicial = parametros.p_periodo_inicial?.valor?:nulo;
p_entidadeId = parametros.p_entidadeId?.selecionados?.valor?:nulo;
p_assinantes = parametros.p_assinantes?.selecionado?.valor?:nulo;
p_consolidado = parametros.p_consolidado?.selecionado.valor;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

/*LISTA ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)		

/*FONTE DE DADOS RECEITAS*/ 
bReceita = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita;
camposbReceita = "exercicio.ano,receita.natureza(numero, descricao, tipo, nivel), valorRealizado,valorPrevisto,valorAlteracao, mes, entidade(id),"
camposbReceita += "deducaoExercicio.id,deducaoExercicio.deducaoReceita.descricao, deducaoExercicio.deducaoReceita.id,naturezaNivel2.descricao,naturezaNivel1.descricao"
criteriobReceita = "exercicio.ano = $p_exercicio and mes <= $p_periodo_inicial"
ordernabReceita = "mes asc, receita.natureza.numero asc"

se(p_entidadeId){
  p_entidadeId = (""+p_entidadeId).expressao(~/[\[\]]/).substituirPor("");  
  criteriobReceita += " and entidade.id in ($p_entidadeId)";
}

//Percorrer o Balancete da Receita
percorrer(bReceita.busca(criterio:criteriobReceita, campos: camposbReceita,ordenacao:ordernabReceita)){bReceitas ->
  
  entidadeId = bReceitas.entidade.id;
  mes = bReceitas.mes;  
  valorPrevisto = bReceitas.valorPrevisto?:0.0;
  valorAlteracao = bReceitas.valorAlteracao?:0.0;
  valorAtualizado = (valorPrevisto + valorAlteracao)
  
  /*UTILIZA NO CALCULO DO DEFICIT/SUPERAVIT*/
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["1","7"]) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["1"])){
    wTotalReceitaCorrenteCalc = wTotalReceitaCorrenteCalc + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalReceitaCorrenteCalcPrevisto = wTotalReceitaCorrenteCalcPrevisto + Numeros.arredonda(valorAtualizado,2);
  }
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["2","8"]) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["2"])){
    wTotalReceitaCapitalCalc = wTotalReceitaCapitalCalc + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalReceitaCapitalCalcPrevisto = wTotalReceitaCapitalCalcPrevisto + Numeros.arredonda(valorAtualizado,2); 
  }    
  
  /*FIM*/  
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["1","7"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["1"] && bReceitas.deducaoExercicio.id == 0)){
    wnomeNaturezaReceita1 = bReceitas.naturezaNivel1.descricao;
    wTotalReceitaCorrente = wTotalReceitaCorrente + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalReceitaCorrentePrevisto = wTotalReceitaCorrentePrevisto + Numeros.arredonda(valorAtualizado,2);    
  }        
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["11","71"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["11"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalReceitaImpostosTaxasContribMelhoria = wTotalReceitaImpostosTaxasContribMelhoria + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalReceitaImpostosTaxasContribMelhoriaPrevisto = wTotalReceitaImpostosTaxasContribMelhoriaPrevisto + Numeros.arredonda(valorAtualizado,2);    
  }  
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["12","72"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["12"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalReceitaContribuicoes = wTotalReceitaContribuicoes + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalReceitaContribuicoesPrevisto = wTotalReceitaContribuicoesPrevisto + Numeros.arredonda(valorAtualizado,2);     
  }      
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["13","73"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["13"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalReceitaPatrimonial = wTotalReceitaPatrimonial + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalReceitaPatrimonialPrevisto = wTotalReceitaPatrimonialPrevisto + Numeros.arredonda(valorAtualizado,2);   
  }  
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["14","74"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["14"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalReceitaAgropecuaria = wTotalReceitaAgropecuaria + Numeros.arredonda(bReceitas.valorRealizado,2)
    wTotalReceitaAgropecuariaPrevisto = wTotalReceitaAgropecuariaPrevisto +  Numeros.arredonda(valorAtualizado,2);    
  }      
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["15","75"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["15"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalIndustrial = wTotalIndustrial + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalIndustrialPrevisto = wTotalIndustrialPrevisto + Numeros.arredonda(valorAtualizado,2);    
  }      
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["16","76"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["16"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalReceitaServicos = wTotalReceitaServicos + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalReceitaServicosPrevisto = wTotalReceitaServicosPrevisto + Numeros.arredonda(valorAtualizado,2);    
  }
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["17","77"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["17"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalReceitaTransferenciasCorrentes = wTotalReceitaTransferenciasCorrentes + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalReceitaTransferenciasCorrentesPrevisto = wTotalReceitaTransferenciasCorrentesPrevisto + Numeros.arredonda(valorAtualizado,2);    
  }
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["19","79"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["19"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalOutrasReceitas = wTotalOutrasReceitas + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalOutrasReceitasPrevisto = wTotalOutrasReceitasPrevisto + Numeros.arredonda(valorAtualizado,2);    
  }    
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["2","8"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["2"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalReceitaCapital = wTotalReceitaCapital + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalReceitaCapitalPrevisto = wTotalReceitaCapitalPrevisto + Numeros.arredonda(valorAtualizado,2);   
  }
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["21","81"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["21"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalOperacoesDeCreditos = wTotalOperacoesDeCreditos + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalOperacoesDeCreditosPrevisto = wTotalOperacoesDeCreditosPrevisto + Numeros.arredonda(valorAtualizado,2);
    
  }      
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["22","82"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["22"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalAlienacaoDeBens = wTotalAlienacaoDeBens + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalAlienacaoDeBensPrevisto = wTotalAlienacaoDeBensPrevisto + Numeros.arredonda(valorAtualizado,2);   
  }  
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["23","83"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["23"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalAmortizacaoDeemprestimos = wTotalAmortizacaoDeemprestimos + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalAmortizacaoDeemprestimosPrevisto = wTotalAmortizacaoDeemprestimosPrevisto + Numeros.arredonda(valorAtualizado,2);    
  }
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["24","84"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["24"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalTransferenciasDeCapital = wTotalTransferenciasDeCapital + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalTransferenciasDeCapitalPrevisto = wTotalTransferenciasDeCapitalPrevisto + Numeros.arredonda(valorAtualizado,2);    
  }
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["29","89"] && bReceitas.deducaoExercicio.id == 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["29"] && bReceitas.deducaoExercicio.id == 0)){
    wTotalOutrasReceitasDeCapital = wTotalOutrasReceitasDeCapital + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalOutrasReceitasDeCapitalPrevisto = wTotalOutrasReceitasDeCapitalPrevisto + Numeros.arredonda(valorAtualizado,2);    
  }  
  
  ehCorrente = ""; 
  /*UTILIZA NO CALCULO DO DEFICIT/SUPERAVIT*/
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["1","7"] && bReceitas.deducaoExercicio.id > 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["1"] && bReceitas.deducaoExercicio.id > 0)){
    wTotalReceitaCorrenteRed = wTotalReceitaCorrenteRed + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalReceitaCorrenteRedPrevisto = wTotalReceitaCorrenteRedPrevisto + Numeros.arredonda(valorAtualizado,2);
    
    chaveDeducao = [chave: bReceitas.deducaoExercicio.deducaoReceita.id]
    
    se(listaDeducoes[chaveDeducao]){
      listaDeducoes[chaveDeducao] << [
        valorDeducao : listaDeducoes[chaveDeducao].valorDeducao + Numeros.arredonda(bReceitas.valorRealizado,2),
        valorDeducaoPrevisto : listaDeducoes[chaveDeducao].valorDeducao + Numeros.arredonda(valorAtualizado,2),
        ehCorrente : "S"
      ];
      
    }senao{
      listaDeducoes[chaveDeducao] =[
        nomeDeducao : bReceitas.deducaoExercicio.deducaoReceita.descricao,
        valorDeducao : Numeros.arredonda(bReceitas.valorRealizado,2),
        valorDeducaoPrevisto : Numeros.arredonda(valorAtualizado,2),
        ehCorrente : "S"
      ]
    }
  }    
  
  se((p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["2","8"] && bReceitas.deducaoExercicio.id > 0) ||
     (p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,1) in ["2"] && bReceitas.deducaoExercicio.id > 0)){
    wTotalReceitaCapitalRed = wTotalReceitaCapitalRed + Numeros.arredonda(bReceitas.valorRealizado,2);
    wTotalReceitaCapitalRedPrevisto = wTotalReceitaCapitalRedPrevisto + Numeros.arredonda(valorAtualizado,2); 
    
    chaveDeducao = [chave: bReceitas.deducaoExercicio.deducaoReceita.id]
    
    se(listaDeducoes[chaveDeducao]){
      listaDeducoes[chaveDeducao] << [
        valorDeducao : listaDeducoes[chaveDeducao].valorDeducao + Numeros.arredonda(bReceitas.valorRealizado,2),
        valorDeducaoPrevisto : listaDeducoes[chaveDeducao].valorDeducao + Numeros.arredonda(valorAtualizado,2),
        ehCorrente : "N"
      ];
      
    }senao{
      listaDeducoes[chaveDeducao] =[
        nomeDeducao : bReceitas.deducaoExercicio.deducaoReceita.descricao,
        valorDeducao : Numeros.arredonda(bReceitas.valorRealizado,2),
        valorDeducaoPrevisto : Numeros.arredonda(valorAtualizado,2),
        ehCorrente : "N"
      ]
    }
  }    
}  

listaDeducoesRelaorio = [];
listaDeducoesCapital = [];

listaDeducoes.each{a, b ->
  se (b.ehCorrente == "S"){
    se (b.valorDeducao != 0.0 || b.valorDeducaoPrevisto != 0.0){
      listaDeducoesRelaorio << [
        nomeDeducao : b.nomeDeducao,
        valorDeducao : b.valorDeducao,
        valorDeducaoPrevisto: b.valorDeducaoPrevisto,
        difvalorDeducao: b.valorDeducao - b.valorDeducaoPrevisto
      ]; 
    }
  }
  se (b.ehCorrente == "N") {
    se (b.valorDeducao != 0.0 || b.valorDeducaoPrevisto != 0.0){
      listaDeducoesCapital << [
        nomeDeducao : b.nomeDeducao,
        valorDeducao : b.valorDeducao,
        valorDeducaoPrevisto: b.valorDeducaoPrevisto,
        difvalorDeducao: b.valorDeducao - b.valorDeducaoPrevisto
      ]; 
    }
  }
}

/**COLUNA DIFERENÇAS**/

difReceitaCorrenteCalc = wTotalReceitaCorrenteCalc - wTotalReceitaCorrenteCalcPrevisto;
difReceitaCapitalCalc = wTotalReceitaCapitalCalc - wTotalReceitaCapitalCalcPrevisto;
difTotalReceitaCorrente = wTotalReceitaCorrente - wTotalReceitaCorrentePrevisto;
difReceitaImpostosTaxasContribMelhoria = wTotalReceitaImpostosTaxasContribMelhoria - wTotalReceitaImpostosTaxasContribMelhoriaPrevisto;
difTotalReceitaContribuicoes = wTotalReceitaContribuicoes - wTotalReceitaContribuicoesPrevisto;
difTotalReceitaPatrimonial = wTotalReceitaPatrimonial - wTotalReceitaPatrimonialPrevisto;
difTotalReceitaAgropecuaria = wTotalReceitaAgropecuaria - wTotalReceitaAgropecuariaPrevisto;
difTotalIndustrial = wTotalIndustrial - wTotalIndustrialPrevisto;
difTotalReceitaServicos = wTotalReceitaServicos - wTotalReceitaServicosPrevisto;
difTotalReceitaTransferenciasCorrentes = wTotalReceitaTransferenciasCorrentes - wTotalReceitaTransferenciasCorrentesPrevisto;
difTotalOutrasReceitas = wTotalOutrasReceitas - wTotalOutrasReceitasPrevisto;
difTotalReceitaCapital = wTotalReceitaCapital - wTotalReceitaCapitalPrevisto;
difTotalOperacoesDeCreditos = wTotalOperacoesDeCreditos - wTotalOperacoesDeCreditosPrevisto;
difTotalAlienacaoDeBens = wTotalAlienacaoDeBens - wTotalAlienacaoDeBensPrevisto;
difTotalAmortizacaoDeemprestimos = wTotalAmortizacaoDeemprestimos - wTotalAmortizacaoDeemprestimosPrevisto;
difTotalTransferenciasDeCapital = wTotalTransferenciasDeCapital - wTotalTransferenciasDeCapitalPrevisto;
difTotalOutrasReceitasDeCapital = wTotalOutrasReceitasDeCapital - wTotalOutrasReceitasDeCapitalPrevisto;
difTotalReceitaCorrenteRed =  wTotalReceitaCorrenteRed - wTotalReceitaCorrenteRedPrevisto;
difTotalReceitaCapitalRed =  wTotalReceitaCapitalRed - wTotalReceitaCapitalRedPrevisto;

/**FIM**/

wSomaPrevisto = wTotalReceitaCapitalPrevisto + wTotalReceitaCorrentePrevisto + wTotalReceitaCorrenteRedPrevisto + wTotalReceitaCapitalRedPrevisto;
wSomaExecucao = wTotalReceitaCorrente + wTotalReceitaCapital + wTotalReceitaCorrenteRed + wTotalReceitaCapitalRed;
wdifSoma = wSomaExecucao - wSomaPrevisto;

/*-------------FONTE DE DADOS DESPESAS--------------*/ 
bDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
camposbDespesa = "despesa.funcao.numero,despesa.subfuncao.numero,despesa.tipo,exercicio.ano,entidade.id,mes,despesa.id,despesa.natureza.numero,valorEmpenhado,valorPrevisto,valorAlteracao, naturezaNivel2.numero, naturezaNivel2.nivel, naturezaNivel2.descricao,naturezaNivel1.numero, naturezaNivel1.nivel, naturezaNivel1.descricao"
criteriosBalDespesa = "exercicio.ano = $p_exercicio and mes <= $p_periodo_inicial"
ordernabdespesa = "mes asc, despesa.natureza.numero asc"

// Se o tipo de período for 'Anual', seta o valor dos meses de acordo
// Se for mensal e o usuário deixar mesInicio em branco, seta valor 1
// Se for mensal e o usuário deixar mesFim em branco, seta como o mês atual

se(p_entidadeId){
  p_entidadeId = (""+p_entidadeId).expressao(~/[\[\]]/).substituirPor("");  
  criteriosBalDespesa += " and entidade.id in ($p_entidadeId)";
}

se(p_consolidado == "S"){
  criteriosBalDespesa += " and despesa.natureza.numero not like '__91%'"
}  

//Percorrer o Balancete da Despesa
percorrer(bDespesa.busca(criterio:criteriosBalDespesa, campos: camposbDespesa,ordenacao:ordernabdespesa)){ bDespesas ->
  despesaId = bDespesas.despesa.id;
  entidadeDespesa = bDespesas.entidade.id;
  nivel2     = bDespesas.naturezaNivel2.nivel;
  numNatureza2 = bDespesas.naturezaNivel2.numero;
  descNatureza2  = bDespesas.naturezaNivel2.descricao;
  mes           = bDespesas.mes;    
  nivelDespesa  = bDespesas.despesa.natureza.nivel;  
  wValorPrevisto = bDespesas.valorPrevisto; 
  wValorAlteracao = bDespesas.valorAlteracao;
  wValorEmpenhado = bDespesas.valorEmpenhado;
  despesaFuncao =  bDespesas.despesa.funcao.numero; 
  despesaSubFuncao = bDespesas.despesa.subfuncao.numero; 
  
  
  se (bDespesas.naturezaNivel1.numero.subTexto(0,1) == "3"){
    wCorrenteDotacao = wCorrenteDotacao + wValorPrevisto + wValorAlteracao;
    wCorrenteExecucao = wCorrenteExecucao + wValorEmpenhado
  }
  
  se (bDespesas.naturezaNivel2.numero.subTexto(0,2) == "31"){
    wPessoalDotacao = wPessoalDotacao + wValorPrevisto + wValorAlteracao;
    wPessoalExecucao = wPessoalExecucao + wValorEmpenhado
  }
  
  se (bDespesas.naturezaNivel2.numero.subTexto(0,2) == "32"){
    wJurosDotacao = wJurosDotacao + wValorPrevisto + wValorAlteracao;
    wJurosExecucao = wJurosExecucao + wValorEmpenhado
  }
  
  se (bDespesas.naturezaNivel2.numero.subTexto(0,2) == "33"){
    wOutrasDespesasDotacao = wOutrasDespesasDotacao + wValorPrevisto + wValorAlteracao;
    wOutrasDespesasExecucao = wOutrasDespesasExecucao + wValorEmpenhado
  }
  
  se (bDespesas.naturezaNivel1.numero.subTexto(0,1) == "4"){
    wCapitalDotacao = wCapitalDotacao + wValorPrevisto + wValorAlteracao;
    wCapitalExecucao = wCapitalExecucao + wValorEmpenhado
  }
  
  se (bDespesas.naturezaNivel2.numero.subTexto(0,2) == "44"){
    wInvestimentosDotacao = wInvestimentosDotacao + wValorPrevisto + wValorAlteracao;
    wInvestimentosExecucao = wInvestimentosExecucao + wValorEmpenhado
  }
  
  se (bDespesas.naturezaNivel2.numero.subTexto(0,2) == "45"){
    wInversoesDotacao = wInversoesDotacao + wValorPrevisto + wValorAlteracao;
    wInversoesExecucao = wInversoesExecucao + wValorEmpenhado
  }  
  
  se (bDespesas.naturezaNivel2.numero.subTexto(0,2) == "46"){
    wAmortizacaoDotacao = wAmortizacaoDotacao + wValorPrevisto + wValorAlteracao;
    wAmortizacaoExecucao = wAmortizacaoExecucao + wValorEmpenhado
  }  
  
  se(bDespesas.naturezaNivel2.numero.subTexto(0,2) == "99"){
    se(despesaFuncao == 99 && despesaSubFuncao == 999){
      wContingenciaDotacao = wContingenciaDotacao + wValorPrevisto + wValorAlteracao;
      wContingenciaExecucao = wContingenciaExecucao + wValorEmpenhado
    }senao{
      se(despesaFuncao == 99 && despesaSubFuncao == 997){
        wRPPSDotacao = wRPPSDotacao + wValorPrevisto + wValorAlteracao;
        wRPPSExecucao = wRPPSExecucao + wValorEmpenhado
      }
    }
  }    
}

wSomaDespesa = wRPPSDotacao + wContingenciaDotacao + wCapitalDotacao + wCorrenteDotacao;
wSomaDespesaExecucao = wRPPSExecucao + wContingenciaExecucao + wCapitalExecucao + wCorrenteExecucao;
difSomaDespesa = wSomaDespesaExecucao - wSomaDespesa;
difCorrentes = wCorrenteExecucao - wCorrenteDotacao;
difPessoal = wPessoalExecucao - wPessoalDotacao;
difJuros = wJurosExecucao - wJurosDotacao;
difOutrasDespesas = wOutrasDespesasExecucao - wOutrasDespesasDotacao;
difCapital = wCapitalExecucao - wCapitalDotacao;
difInvestimentos = wInvestimentosExecucao - wInvestimentosDotacao;
difInversoes = wInversoesExecucao - wInversoesDotacao;
difAmortizacao = wAmortizacaoExecucao - wAmortizacaoDotacao;
difContigencia = wContingenciaExecucao - wContingenciaDotacao;
difRPPS = wRPPSExecucao - wRPPSDotacao;

//Calcula Superavit/Deficit Receita 
se(wSomaPrevisto > wSomaDespesa){
  wSuperavitPrevisto =  wSomaPrevisto - wSomaDespesa;
}senao{
  wDeficitPrevisto = wSomaDespesa - wSomaPrevisto;
}

se (wSuperavitPrevisto > 0){
  wSomaTotal = wSomaPrevisto    
}senao{
  wSomaTotal = wSomaDespesa
}

imprimir "SUPERAVIT/DEFICIT >> $wSuperavitPrevisto >> $wDeficitPrevisto >> $wSomaDespesa >> $wSomaTotal"


//Calcula Superavit/Deficit Receita 
se(wSomaExecucao > wSomaDespesaExecucao){
  wSuperavitExecucao =  wSomaExecucao - wSomaDespesaExecucao;
}senao{
  wDeficitExecucao = wSomaDespesaExecucao - wSomaExecucao;
}

se (wSuperavitExecucao > 0){
  wSomaTotalExecucao = wSomaExecucao    
}senao{
  wSomaTotalExecucao = wSomaDespesaExecucao
}

difDeficit = wDeficitExecucao - wDeficitPrevisto;
difSuperavit = wSuperavitExecucao - wSuperavitPrevisto;
difSomaTotal = wSomaTotalExecucao - wSomaTotal;

/*FONTE DOS ASSINANTES*/
assinantes = Dados.contabilidade.v1.assinatura ;
camposAssinantes = "assinante.nome,assinante.cpfFormatado,assinante.funcao,assinante.complemento,ordem";

se (p_assinantes != nulo){
  criterioAssinantes = "grupoConfiguracaoAssinatura.id = $p_assinantes";
}senao{
  criterioAssinantes = "grupoConfiguracaoAssinatura.id = 0";
}


fonte.inserirLinha([  
  listaDeducoesRelaorio : listaDeducoesRelaorio,
  listaDeducoesCapital: listaDeducoesCapital,
  wTotalReceitaCorrente :wTotalReceitaCorrente,
  wTotalReceitaImpostosTaxasContribMelhoria : wTotalReceitaImpostosTaxasContribMelhoria,
  wTotalReceitaContribuicoes : wTotalReceitaContribuicoes,
  wTotalReceitaPatrimonial : wTotalReceitaPatrimonial,
  wTotalReceitaAgropecuaria : wTotalReceitaAgropecuaria,
  wTotalIndustrial : wTotalIndustrial,
  wTotalReceitaServicos : wTotalReceitaServicos,
  wTotalReceitaTransferenciasCorrentes : wTotalReceitaTransferenciasCorrentes,
  wTotalOutrasReceitas : wTotalOutrasReceitas,
  wTotalReceitaCapital : wTotalReceitaCapital,
  wTotalOperacoesDeCreditos : wTotalOperacoesDeCreditos,
  wTotalAlienacaoDeBens : wTotalAlienacaoDeBens,
  wTotalAmortizacaoDeemprestimos : wTotalAmortizacaoDeemprestimos,
  wTotalTransferenciasDeCapital : wTotalTransferenciasDeCapital,
  wTotalOutrasReceitasDeCapital : wTotalOutrasReceitasDeCapital,
  wSuperavitPrevisto : wSuperavitPrevisto,
  wDeficitPrevisto : wDeficitPrevisto,
  wTotalReceitaCorrenteCalc : wTotalReceitaCorrenteCalc,
  wTotalReceitaCapitalCalc : wTotalReceitaCapitalCalc,
  wSuperavitTotal : wSuperavitTotal,
  wDeficitTotal : wDeficitTotal,  
  wTotalReceitaCorrentePrevisto :wTotalReceitaCorrentePrevisto,
  wTotalReceitaImpostosTaxasContribMelhoriaPrevisto : wTotalReceitaImpostosTaxasContribMelhoriaPrevisto,
  wTotalReceitaContribuicoesPrevisto : wTotalReceitaContribuicoesPrevisto,
  wTotalReceitaPatrimonialPrevisto : wTotalReceitaPatrimonialPrevisto,
  wTotalReceitaAgropecuariaPrevisto : wTotalReceitaAgropecuariaPrevisto,
  wTotalIndustrialPrevisto : wTotalIndustrialPrevisto,
  wTotalReceitaServicosPrevisto : wTotalReceitaServicosPrevisto,
  wTotalReceitaTransferenciasCorrentesPrevisto : wTotalReceitaTransferenciasCorrentesPrevisto,
  wTotalOutrasReceitasPrevisto : wTotalOutrasReceitasPrevisto,
  wTotalReceitaCapitalPrevisto : wTotalReceitaCapitalPrevisto,
  wTotalOperacoesDeCreditosPrevisto : wTotalOperacoesDeCreditosPrevisto,
  wTotalAlienacaoDeBensPrevisto : wTotalAlienacaoDeBensPrevisto,
  wTotalAmortizacaoDeemprestimosPrevisto : wTotalAmortizacaoDeemprestimosPrevisto,
  wTotalTransferenciasDeCapitalPrevisto : wTotalTransferenciasDeCapitalPrevisto,
  wTotalOutrasReceitasDeCapitalPrevisto : wTotalOutrasReceitasDeCapitalPrevisto,
  wTotalReceitaCorrenteRedPrevisto: wTotalReceitaCorrenteRedPrevisto,
  wTotalReceitaCorrenteRed: wTotalReceitaCorrenteRed,
  wTotalReceitaCapitalRed: wTotalReceitaCapitalRed,
  wTotalReceitaCapitalRedPrevisto: wTotalReceitaCapitalRedPrevisto,
  difReceitaCorrenteCalc : difReceitaCorrenteCalc,
  difReceitaCapitalCalc : difReceitaCapitalCalc,
  difTotalReceitaCorrente : difTotalReceitaCorrente,
  difReceitaImpostosTaxasContribMelhoria : difReceitaImpostosTaxasContribMelhoria,
  difTotalReceitaContribuicoes: difTotalReceitaContribuicoes,
  difTotalReceitaPatrimonial : difTotalReceitaPatrimonial,
  difTotalReceitaAgropecuaria: difTotalReceitaAgropecuaria,
  difTotalIndustrial : difTotalIndustrial,
  difTotalReceitaServicos: difTotalReceitaServicos,
  difTotalReceitaTransferenciasCorrentes : difTotalReceitaTransferenciasCorrentes,
  difTotalOutrasReceitas : difTotalOutrasReceitas,
  difTotalReceitaCapital : difTotalReceitaCapital,
  difTotalOperacoesDeCreditos : difTotalOperacoesDeCreditos,
  difTotalAlienacaoDeBens : difTotalAlienacaoDeBens,
  difTotalAmortizacaoDeemprestimos : difTotalAmortizacaoDeemprestimos,
  difTotalTransferenciasDeCapital : difTotalTransferenciasDeCapital,
  difTotalOutrasReceitasDeCapital : difTotalOutrasReceitasDeCapital,
  difTotalReceitaCorrenteRed : difTotalReceitaCorrenteRed,
  difTotalReceitaCapitalRed : difTotalReceitaCapitalRed,
  wSomaPrevisto : wSomaPrevisto,
  wSomaExecucao : wSomaExecucao,
  wdifSoma : wdifSoma,
  wSomaDespesa : wSomaDespesa,
  wSomaTotal : wSomaTotal,
  wSomaDespesaExecucao : wSomaDespesaExecucao,
  wSuperavitExecucao : wSuperavitExecucao,
  wDeficitExecucao : wDeficitExecucao,
  wSomaTotalExecucao : wSomaTotalExecucao,
  wCorrenteDotacao : wCorrenteDotacao,
  wCorrenteExecucao : wCorrenteExecucao,
  wPessoalDotacao : wPessoalDotacao,
  wPessoalExecucao : wPessoalExecucao,
  wJurosDotacao : wJurosDotacao,
  wJurosExecucao : wJurosExecucao,
  wOutrasDespesasDotacao : wOutrasDespesasDotacao,
  wOutrasDespesasExecucao : wOutrasDespesasExecucao,
  wCapitalDotacao : wCapitalDotacao,
  wCapitalExecucao : wCapitalExecucao,
  wInvestimentosDotacao : wInvestimentosDotacao,
  wInvestimentosExecucao : wInvestimentosExecucao,
  wInversoesDotacao : wInversoesDotacao,
  wInversoesExecucao : wInversoesExecucao,
  wAmortizacaoDotacao : wAmortizacaoDotacao,
  wAmortizacaoExecucao : wAmortizacaoExecucao,
  wContingenciaDotacao : wContingenciaDotacao,
  wContingenciaExecucao : wContingenciaExecucao,
  wRPPSDotacao : wRPPSDotacao,
  wRPPSExecucao : wRPPSExecucao,
  difCorrentes : difCorrentes,
  difPessoal : difPessoal,
  difJuros : difJuros,
  difOutrasDespesas : difOutrasDespesas,
  difCapital : difCapital,
  difInvestimentos : difInvestimentos,
  difInversoes : difInversoes,
  difAmortizacao : difAmortizacao,
  difContigencia : difContigencia,
  difRPPS : difRPPS,  
  difDeficit : difDeficit, 
  difSuperavit : difSuperavit,
  difSomaTotal : difSomaTotal, 
  difSomaDespesa: difSomaDespesa,
  mesInicio: "" + p_periodo_inicial,
  listaAssinaturas: listaAssinaturas,
  siaficIdentificacao: siaficIdentificacao
]);

retornar fonte;
/* ------------------ 
ESCRITO POR: JOSÉ VITOR -- DATA:07/05/2019
*/

// INICIO DEFINIÇÃO DO ESQUEMA 
esquema = [
  conta : Esquema.caracter,
  descDespesa : Esquema.caracter,
  valorPrevisto : Esquema.numero,
  valorAlteracao : Esquema.numero,
  valorEmpenhado : Esquema.numero,
  valorLiquidado : Esquema.numero,
  listaMemoriaCalculo: Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter,
      recurso: Esquema.caracter,
      subfuncao: Esquema.caracter
    ]))
];

// FONTE DINAMICA
fonte = Dados.dinamico.v2.novo(esquema);

// PARÂMETROS
entidade = parametros.entidade.valor;
exercicio = parametros.exercicio.valor;
mes = Caracteres.direita("00" + parametros.mes.valor, 2);

mapaGastosEducacao = [:];
mapaRecursos = [:];
mapaMemoriaCalculo = [:];
mapaValidaRecursos = [:];
mapaValidaSubFuncao = [:];
listaMemoriaCalculo = [];

mapaGastosEducacao[[conta:"0"]] = [conta:"0", descDespesa:"TOTAL DE DESPESAS EDUCAÇÃO", recursos:[""], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00"]] = [conta:"0.00", descDespesa:"  APLICAÇÃO DE RECURSOS ORDINÁRIOS (Impostos + Transferências Constitucionais)", recursos:["10010000", "11110000", "11500000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];                           
mapaGastosEducacao[[conta:"0.00.1"]] = [conta:"0.00.1", descDespesa:"    NO ENSINO FUNDAMENTAL(inclui EJA e Educação Especial relacionadas ao Ensino Fundamentalse oferecidas segundo art. 32 da Lei 9394/96)", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.1.3"]] = [conta:"0.00.1.3", descDespesa:"      DESPESAS CORRENTES", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["3"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.1.3.1"]] = [conta:"0.00.1.3.1", descDespesa:"        Despesas de Pessoal e Encargos", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["31"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.1.3.1.x"]] = [conta:"0.00.1.3.1.x", descDespesa:"          Inativos e Pensionistas", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["319001", "319003"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
/*
mapaGastosEducacao[[conta:"0.00.1.3.1.xx"]] = [conta:"0.00.1.3.1.xx", descDespesa:"          Inativos e Pensionistas Pagos com Recursos do RPPS", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.1.3.1.xy"]] = [conta:"0.00.1.3.1.xy", descDespesa:"          Inativos e Pensionistas Pagos com Recursos do Tesouro", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
*/
mapaGastosEducacao[[conta:"0.00.1.3.2"]] = [conta:"0.00.1.3.2", descDespesa:"        Juros e Encargos da Dívida", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["32"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.1.3.3"]] = [conta:"0.00.1.3.3", descDespesa:"        Outras Despesas Correntes", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["33"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.1.4"]] = [conta:"0.00.1.4", descDespesa:"      DESPESAS DE CAPITAL", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["4"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.1.4.4"]] = [conta:"0.00.1.4.4", descDespesa:"        Investimentos", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["44"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.1.4.5"]] = [conta:"0.00.1.4.5", descDespesa:"        Inversões", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["45"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.1.4.6"]] = [conta:"0.00.1.4.6", descDespesa:"        Amortização da Dívida", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["46"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.2"]] = [conta:"0.00.2", descDespesa:"    NA EDUCAÇÃO INFANTIL (Creches e Pré-Escolas e Educação Especial relacionada à Educação Infantil)", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.2.3"]] = [conta:"0.00.2.3", descDespesa:"      DESPESAS CORRENTES", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["3"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.2.3.1"]] = [conta:"0.00.2.3.1", descDespesa:"        Despesas de Pessoal e Encargos", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["31"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.2.3.1.x"]] = [conta:"0.00.2.3.1.x", descDespesa:"          Inativos e Pensionistas", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["319001", "319003"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
/*
mapaGastosEducacao[[conta:"0.00.2.3.1.xx"]] = [conta:"0.00.2.3.1.xx", descDespesa:"        Inativos e Pensionistas Pagos com Recursos do RPPS", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.2.3.1.xy"]] = [conta:"0.00.2.3.1.xy", descDespesa:"        Inativos e Pensionistas Pagos com Recursos do Tesouro", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
*/
mapaGastosEducacao[[conta:"0.00.2.3.2"]] = [conta:"0.00.2.3.2", descDespesa:"        Juros e Encargos da Dívida", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["32"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.2.3.3"]] = [conta:"0.00.2.3.3", descDespesa:"        Outras Despesas Correntes", recursos:["10010000", "11110000"], recursosNao:["X"], elementosDespesas:["33"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.2.4"]] = [conta:"0.00.2.4", descDespesa:"      DESPESAS DE CAPITAL", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["4"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.2.4.4"]] = [conta:"0.00.2.4.4", descDespesa:"        Investimentos", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["44"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.2.4.5"]] = [conta:"0.00.2.4.5", descDespesa:"        Inversões", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["45"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.2.4.6"]] = [conta:"0.00.2.4.6", descDespesa:"        Amortização da Dívida", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["46"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.2.x"]] = [conta:"0.00.2.x", descDespesa:"      Despesa Total de Recursos Ordinários Aplicados em Creches", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:["365"], subFuncaoNao:["X"], acao: ["Creche"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.9"]] = [conta:"0.00.9", descDespesa:"    EM OUTRAS MODALIDADES DE ENSINO", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:[""], subFuncaoNao:["361", "365"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.9.1"]] = [conta:"0.00.9.1", descDespesa:"      ENSINO MÉDIO", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:["362"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.9.2"]] = [conta:"0.00.9.2", descDespesa:"      ENSINO SUPERIOR", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:["364"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.9.3"]] = [conta:"0.00.9.3", descDespesa:"      ENSINO PROFISSIONALIZANTE (NÃO INTEGRADO AO ENSINO REGULAR)", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:["363"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.9.4"]] = [conta:"0.00.9.4", descDespesa:"      OUTRAS", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:[""], subFuncaoNao:["361","362","363", "364", "365", "366", "367"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.x"]] = [conta:"0.00.x", descDespesa:"    Despesas Custeadas com a Aplicação Financeira de Outros Recursos de Impostos Vinculados ao Ensino", recursos:["11500000"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.00.y"]] = [conta:"0.00.y", descDespesa:"    Despesas Custeadas com Superávit Financeiro de Outros Recursos de Impostos Vinculados ao Ensino do Exercício Anterior", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.05"]] = [conta:"0.05", descDespesa:"  APLICAÇÃO DE RECURSOS DO SALÁRIO-EDUCAÇÃO", recursos:["11200000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];                           
mapaGastosEducacao[[conta:"0.05.3"]] = [conta:"0.05.3", descDespesa:"    DESPESAS CORRENTES", recursos:["11200000"], recursosNao:["X"], elementosDespesas:["3"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.05.3.3"]] = [conta:"0.05.3.3", descDespesa:"      Outras Despesas Correntes", recursos:["11200000"], recursosNao:["X"], elementosDespesas:["33"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.05.4"]] = [conta:"0.05.4", descDespesa:"    DESPESAS DE CAPITAL", recursos:["11200000"], recursosNao:["X"], elementosDespesas:["4"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.05.4.4"]] = [conta:"0.05.4.4", descDespesa:"      Investimentos", recursos:["11200000"], recursosNao:["X"], elementosDespesas:["44"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.05.4.5"]] = [conta:"0.05.4.5", descDespesa:"      Inversões", recursos:["11200000"], recursosNao:["X"], elementosDespesas:["45"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.05.4.6"]] = [conta:"0.05.4.6", descDespesa:"      Amortização da Dívida", recursos:["11200000"], recursosNao:["X"], elementosDespesas:["46"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.11"]] = [conta:"0.11", descDespesa:"  OPERAÇÃO DE CRÉDITO INTERNAS", recursos:["11300000", "19200011", "19200041"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];                           
mapaGastosEducacao[[conta:"0.11.3"]] = [conta:"0.11.3", descDespesa:"    DESPESAS CORRENTES", recursos:["11300000", "19200011", "19200041"], recursosNao:["X"], elementosDespesas:["3"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.11.3.3"]] = [conta:"0.11.3.3", descDespesa:"      Outras Despesas Correntes", recursos:["11300000", "19200011", "19200041"], recursosNao:["X"], elementosDespesas:["33"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.11.4"]] = [conta:"0.11.4", descDespesa:"    DESPESAS DE CAPITAL", recursos:["11300000", "19200011", "19200041"], recursosNao:["X"], elementosDespesas:["4"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.11.4.4"]] = [conta:"0.11.4.4", descDespesa:"      Investimentos", recursos:["11300000", "19200011", "19200041"], recursosNao:["X"], elementosDespesas:["44"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.11.4.5"]] = [conta:"0.11.4.5", descDespesa:"      Inversões", recursos:["11300000", "19200011", "19200041"], recursosNao:["X"], elementosDespesas:["45"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.12"]] = [conta:"0.12", descDespesa:"  APLICAÇÃO DE RECURSOS DE CONVÊNIOS", recursos:["11250000", "15100000", "15200000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];                           
mapaGastosEducacao[[conta:"0.12.3"]] = [conta:"0.12.3", descDespesa:"    DESPESAS CORRENTES", recursos:["11250000", "15100000", "15200000"], recursosNao:["X"], elementosDespesas:["3"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.12.3.1"]] = [conta:"0.12.3.1", descDespesa:"      Despesas de Pessoal e Encargos - Servidores Ativos", recursos:["11250000", "15100000", "15200000"], recursosNao:["X"], elementosDespesas:["31"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.12.3.2"]] = [conta:"0.12.3.2", descDespesa:"      Juros e Encargos da Dívida", recursos:["11250000", "15100000", "15200000"], recursosNao:["X"], elementosDespesas:["32"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.12.3.3"]] = [conta:"0.12.3.3", descDespesa:"      Outras Despesas Correntes", recursos:["11250000", "15100000", "15200000"], recursosNao:["X"], elementosDespesas:["33"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.12.4"]] = [conta:"0.12.4", descDespesa:"    DESPESAS DE CAPITAL", recursos:["11250000", "15100000", "15200000"], recursosNao:["X"], elementosDespesas:["4"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.12.4.4"]] = [conta:"0.12.4.4", descDespesa:"      Investimentos", recursos:["11250000", "15100000", "15200000"], recursosNao:["X"], elementosDespesas:["44"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.12.4.5"]] = [conta:"0.12.4.5", descDespesa:"      Inversões", recursos:["11250000", "15100000", "15200000"], recursosNao:["X"], elementosDespesas:["45"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.12.4.6"]] = [conta:"0.12.4.5", descDespesa:"      Amortização da Dívida", recursos:["11250000", "15100000", "15200000"], recursosNao:["X"], elementosDespesas:["46"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13"]] = [conta:"0.13", descDespesa:"  APLICAÇÃO DE RECURSOS DO FUNDEB", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];                           
mapaGastosEducacao[[conta:"0.13.1"]] = [conta:"0.13.1", descDespesa:"    ENSINO FUNDAMENTAL ", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.1.3"]] = [conta:"0.13.1.3", descDespesa:"      DESPESAS CORRENTES", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["3"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.1.3.1"]] = [conta:"0.13.1.3.1", descDespesa:"        Despesas de Pessoal e Encargos - Servidores Ativos", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["31"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.1.3.1.11.xx"]] = [conta:"0.13.1.3.1.11.xx", descDespesa:"          Remuneração de profissionais do magistério - ensino fundamental", recursos:["11120000"], recursosNao:["X"], elementosDespesas:["31"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.1.3.2"]] = [conta:"0.13.1.3.2", descDespesa:"        Juros e Encargos da Dívida", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["32"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.1.3.3"]] = [conta:"0.13.1.3.3", descDespesa:"        Outras Despesas Correntes", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["33"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.1.4"]] = [conta:"0.13.1.4", descDespesa:"      DESPESAS DE CAPITAL", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["4"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.1.4.4"]] = [conta:"0.13.1.4.4", descDespesa:"        Investimentos", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["44"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.1.4.5"]] = [conta:"0.13.1.4.5", descDespesa:"        Inversões", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["45"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.1.4.6"]] = [conta:"0.13.1.4.6", descDespesa:"        Amortização da Dívida", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["46"], subFuncaoSim:["361","366", "367"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.2"]] = [conta:"0.13.2", descDespesa:"    ENSINO INFANTIL", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.2.3"]] = [conta:"0.13.2.3", descDespesa:"      DESPESAS CORRENTES", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["3"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.2.3.1"]] = [conta:"0.13.2.3.1", descDespesa:"        Despesas de Pessoal e Encargos - Servidores Ativos", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["31"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.2.3.1.11.xx"]] = [conta:"0.13.2.3.1.11.xx", descDespesa:"          Remuneração de profissionais do magistério - ensino infantil", recursos:["11120000"], recursosNao:["X"], elementosDespesas:["31"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.2.3.2"]] = [conta:"0.13.2.3.2", descDespesa:"        Juros e Encargos da Dívida", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["32"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.2.3.3"]] = [conta:"0.13.2.3.3", descDespesa:"        Outras Despesas Correntes", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["33"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.2.4"]] = [conta:"0.13.2.4", descDespesa:"      DESPESAS DE CAPITAL", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["4"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.2.4.4"]] = [conta:"0.13.2.4.4", descDespesa:"        Investimentos", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["44"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.2.4.5"]] = [conta:"0.13.2.4.5", descDespesa:"        Inversões", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["45"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.2.4.6"]] = [conta:"0.13.2.4.6", descDespesa:"        Amortização da Dívida", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["46"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.2.x"]] = [conta:"0.13.2.x", descDespesa:"      Despesa Total de Recursos do FUNDEB Aplicados em Creches", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.xx"]] = [conta:"0.13.xx", descDespesa:"    Parcela da Complementação do FUNDEB APLICADA NO EXERCÍCIO", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.xy"]] = [conta:"0.13.xy", descDespesa:"    Despesas Custeadas Superávit Financeiro do Ganho/Complementação do FUNDEB do Exercício Anterior", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.xy.1"]] = [conta:"0.13.xy.1", descDespesa:"      Despesas Custeadas Superávit Financeiro do Ganho/Complementação do FUNDEB do Exercício Anterior - Pgto. do Magistério", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.xy.3"]] = [conta:"0.13.xy.3", descDespesa:"      Despesas Custeadas Superávit Financeiro do Ganho/Complementação do FUNDEB do Exercício Anterior - Outras Despesas", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.13.xz"]] = [conta:"0.13.xz", descDespesa:"    Despesas custeadas com saldo dos recursos do FUNDEB DO EXERCÍCIO ANTERIOR (art. 21, § 4o ,  Lei 11494) ", recursos:["11120000", "11130000", "11510000"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                
mapaGastosEducacao[[conta:"0.15"]] = [conta:"0.15", descDespesa:"  APLICAÇÃO DE RECURSOS DO FUNDEF", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];                           
mapaGastosEducacao[[conta:"0.15.3"]] = [conta:"0.15.3", descDespesa:"    DESPESAS CORRENTES", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.15.3.1"]] = [conta:"0.15.3.1", descDespesa:"      Despesas de Pessoal e Encargos - Servidores Ativos", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.15.3.1.11.xx"]] = [conta:"0.15.3.1.11.xx", descDespesa:"          Remuneração de Professores Ativos na Função de Magistério", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.15.3.2"]] = [conta:"0.15.3.2", descDespesa:"      Juros e Encargos da Dívida", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.15.3.3"]] = [conta:"0.15.3.3", descDespesa:"      Outras Despesas Correntes", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.15.4"]] = [conta:"0.15.4", descDespesa:"    DESPESAS DE CAPITAL", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.15.4.4"]] = [conta:"0.15.4.4", descDespesa:"      Investimentos", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.15.4.5"]] = [conta:"0.15.4.5", descDespesa:"      Inversões", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.15.4.6"]] = [conta:"0.15.4.6", descDespesa:"      Amortização da Dívida", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.15.xx"]] = [conta:"0.15.xx", descDespesa:"    Parcela do Ganho/Complementação do FUNDEF APLICADA NO EXERCÍCIO", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.15.xy"]] = [conta:"0.15.xy", descDespesa:"    Despesas Vinculadas Superávit Financeiro do Ganho/Complementação do FUNDEF DO EXERCÍCIO ANTERIOR", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.16"]] = [conta:"0.16", descDespesa:"  APLICAÇÃO DE DEMAIS RECURSOS VINCULADOS À EDUCAÇÃO", recursos:[""], recursosNao:["10010000", "11110000", "11200000", "11300000", "19200011", "19200041", "11250000", "15100000", "15200000", "11120000", "11130000", "19200017", "11510000", "11500000"], elementosDespesas:[""], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];                           
mapaGastosEducacao[[conta:"0.16.3"]] = [conta:"0.16.3", descDespesa:"    DESPESAS CORRENTES", recursos:[""], recursosNao:["10010000", "11110000", "11200000", "11300000", "19200011", "19200041", "11250000", "15100000", "15200000", "11120000", "11130000", "19200017", "11510000", "11500000"], elementosDespesas:["3"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.16.3.1"]] = [conta:"0.16.3.1", descDespesa:"      Despesas de Pessoal e Encargos - Servidores Ativos", recursos:[""], recursosNao:["10010000", "11110000", "11200000", "11300000", "19200011", "19200041", "11250000", "15100000", "15200000", "11120000", "11130000", "19200017", "11510000", "11500000"], elementosDespesas:["31"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.16.3.2"]] = [conta:"0.16.3.2", descDespesa:"      Juros e Encargos da Dívida", recursos:[""], recursosNao:["10010000", "11110000", "11200000", "11300000", "19200011", "19200041", "11250000", "15100000", "15200000", "11120000", "11130000", "19200017", "11510000", "11500000"], elementosDespesas:["32"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.16.3.3"]] = [conta:"0.16.3.3", descDespesa:"      Outras Despesas Correntes", recursos:[""], recursosNao:["10010000", "11110000", "11200000", "11300000", "19200011", "19200041", "11250000", "15100000", "15200000", "11120000", "11130000", "19200017", "11510000", "11500000"], elementosDespesas:["33"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.16.4"]] = [conta:"0.16.4", descDespesa:"    DESPESAS DE CAPITAL", recursos:[""], recursosNao:["10010000", "11110000", "11200000", "11300000", "19200011", "19200041", "11250000", "15100000", "15200000", "11120000", "11130000", "19200017", "11510000", "11500000"], elementosDespesas:["4"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.16.4.4"]] = [conta:"0.16.4.4", descDespesa:"      Investimentos", recursos:[""], recursosNao:["10010000", "11110000", "11200000", "11300000", "19200011", "19200041", "11250000", "15100000", "15200000", "11120000", "11130000", "19200017", "11510000", "11500000"], elementosDespesas:["44"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.16.4.5"]] = [conta:"0.16.4.5", descDespesa:"      Inversões", recursos:[""], recursosNao:["10010000", "11110000", "11200000", "11300000", "19200011", "19200041", "11250000", "15100000", "15200000", "11120000", "11130000", "19200017", "11510000", "11500000"], elementosDespesas:["45"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.16.4.6"]] = [conta:"0.16.4.6", descDespesa:"      Amortização da Dívida", recursos:[""], recursosNao:["10010000", "11110000", "11200000", "11300000", "19200011", "19200041", "11250000", "15100000", "15200000", "11120000", "11130000", "19200017", "11510000", "11500000"], elementosDespesas:["46"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.17"]] = [conta:"0.17", descDespesa:"  OPERAÇÕES DE CRÉDITO EXTERNAS", recursos:["19200017"], recursosNao:["X"], elementosDespesas:[""], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];                           
mapaGastosEducacao[[conta:"0.17.3"]] = [conta:"0.17.3", descDespesa:"    DESPESAS CORRENTES", recursos:["19200017"], recursosNao:["X"], elementosDespesas:["3"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.17.3.3"]] = [conta:"0.17.3.3", descDespesa:"      Outras Despesas Correntes", recursos:["19200017"], recursosNao:["X"], elementosDespesas:["33"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.17.4"]] = [conta:"0.17.4", descDespesa:"    DESPESAS DE CAPITAL", recursos:["19200017"], recursosNao:["X"], elementosDespesas:["4"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.17.4.4"]] = [conta:"0.17.4.4", descDespesa:"      Investimentos", recursos:["19200017"], recursosNao:["X"], elementosDespesas:["44"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosEducacao[[conta:"0.17.4.5"]] = [conta:"0.17.4.5", descDespesa:"      Inversões", recursos:["19200017"], recursosNao:["X"], elementosDespesas:["45"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];

recursosTCE = Dados.contabilidade.v1.recursos;

recursosTCE = recursosTCE.busca(campos: "numero, camposAdicionais(padrao(recursos_tce))", criterio:"superavitFinanceiro = false")

percorrer (recursosTCE) { itemRecursosTCE ->
  mapaRecursos[[numRecurso: itemRecursosTCE.numero]] = [numRecursoTCE: itemRecursosTCE.camposAdicionais.padrao.recursos_tce]
}

blcDespesaAnt = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;

camposBlcMensalAnt = "recurso(numero), despesa(natureza(numero), subfuncao(numero), acao(descricao)), valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago";
criterioBlcMensalAnt = "entidade.id = $entidade and exercicio.ano = $exercicio and mes < $mes and despesa.funcao.numero = 12";

blcDespesaAnt = blcDespesaAnt.busca(campos: camposBlcMensalAnt, criterio: criterioBlcMensalAnt)

percorrer (blcDespesaAnt) { itemBlcDespesaAnt ->
  mapaGastosEducacao.each{k, v ->
    percorrer(v.elementosDespesas) { itemElementosDespesas ->
      auxElemento = Caracteres.esquerda(itemBlcDespesaAnt.despesa.natureza.numero,itemElementosDespesas.tamanho);
      se(auxElemento == itemElementosDespesas){
        percorrer(v.recursos) { itemRecursos ->
          se(mapaRecursos[[numRecurso:itemBlcDespesaAnt.recurso.numero]]){
            auxRecurso = Caracteres.esquerda(mapaRecursos[[numRecurso:itemBlcDespesaAnt.recurso.numero]].numRecursoTCE,itemRecursos.tamanho);
          }senao{
            auxRecurso = Caracteres.esquerda(itemBlcDespesaAnt.recurso.numero,itemRecursos.tamanho);
          }
          se(auxRecurso == itemRecursos){
            ehValido = true;
            percorrer(v.recursosNao) { itemRecursosNao ->
              se(mapaRecursos[[numRecurso:itemBlcDespesaAnt.recurso.numero]]){
                auxRecursoNao = Caracteres.esquerda(mapaRecursos[[numRecurso:itemBlcDespesaAnt.recurso.numero]].numRecursoTCE,itemRecursosNao.tamanho);
              }senao{
                auxRecursoNao = Caracteres.esquerda(itemBlcDespesaAnt.recurso.numero,itemRecursosNao.tamanho);
              }
              se(auxRecursoNao == itemRecursosNao){
                ehValido = false;
              }
            }
            percorrer(v.subFuncaoSim) {itemSubFuncao ->
              auxSubFuncao = Caracteres.esquerda(itemBlcDespesaAnt.despesa.subfuncao.numero+"", itemSubFuncao.tamanho);
              se(auxSubFuncao == itemSubFuncao){
                percorrer(v.subFuncaoNao) { itemSubFuncaoNao ->
                  auxSubFuncaoNao = Caracteres.esquerda(itemBlcDespesaAnt.despesa.subfuncao.numero+"", itemSubFuncaoNao.tamanho);
                  se(auxSubFuncaoNao == itemSubFuncaoNao){
                    ehValido = false;
                  }
                }
                percorrer(v.acao) { itemAcao ->
                  auxAcao = itemBlcDespesaAnt.despesa.acao.descricao;
                  se(itemAcao != ""){
                    se(auxAcao.expressao(~/$itemAcao+/).encontrouPadrao()){
                      ehValido = true;
                    }
                  }
                  se(ehValido){
                    mapaGastosEducacao[k].valorPrevisto += itemBlcDespesaAnt.valorPrevisto + itemBlcDespesaAnt.valorAlteracao;
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

blcDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;

camposBlcMensal = "recurso(numero), despesa(natureza(numero), subfuncao(numero), acao(descricao)), valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago";
criterioBlcMensal = "entidade.id = $entidade and exercicio.ano = $exercicio and mes = $mes and despesa.funcao.numero = 12";

blcDespesa = blcDespesa.busca(campos: camposBlcMensal, criterio: criterioBlcMensal)

percorrer (blcDespesa) { itemBlcDespesa ->
  mapaGastosEducacao.each{ k, v ->
    percorrer(v.elementosDespesas) { itemElementosDespesas ->
      auxElemento = Caracteres.esquerda(itemBlcDespesa.despesa.natureza.numero, itemElementosDespesas.tamanho);
      se(auxElemento == itemElementosDespesas){
        percorrer(v.recursos) { itemRecursos ->
          se(mapaRecursos[[numRecurso:itemBlcDespesa.recurso.numero]]){
            auxRecurso = Caracteres.esquerda(mapaRecursos[[numRecurso:itemBlcDespesa.recurso.numero]].numRecursoTCE,itemRecursos.tamanho);
          }senao{
            auxRecurso = Caracteres.esquerda(itemBlcDespesa.recurso.numero,itemRecursos.tamanho);
          }
          se(auxRecurso == itemRecursos){
            ehValido = true;
            percorrer(v.recursosNao) { itemRecursosNao ->
              se(mapaRecursos[[numRecurso:itemBlcDespesa.recurso.numero]]){
                auxRecursoNao = Caracteres.esquerda(mapaRecursos[[numRecurso:itemBlcDespesa.recurso.numero]].numRecursoTCE,itemRecursosNao.tamanho);
              }senao{
                auxRecursoNao = Caracteres.esquerda(itemBlcDespesa.recurso.numero,itemRecursosNao.tamanho);
              }
              se(auxRecursoNao == itemRecursosNao){
                ehValido = false;
              }
            }
            percorrer(v.subFuncaoSim) { itemSubFuncao ->
              auxSubFuncao = Caracteres.esquerda(itemBlcDespesa.despesa.subfuncao.numero+"", itemSubFuncao.tamanho);
              se(auxSubFuncao == itemSubFuncao){
                percorrer(v.subFuncaoNao) { itemSubFuncaoNao ->
                  auxSubFuncaoNao = Caracteres.esquerda(itemBlcDespesa.despesa.subfuncao.numero+"", itemSubFuncaoNao.tamanho);
                  se(auxSubFuncaoNao == itemSubFuncaoNao){
                    ehValido = false;
                  }
                }
                percorrer(v.acao) { itemAcao ->
                  auxAcao = itemBlcDespesa.despesa.acao.descricao;
                  se(itemAcao != ""){
                    se(auxAcao.expressao(~/$itemAcao+/).encontrouPadrao()){
                      ehValido = true;
                    }
                  }
                  se(ehValido){
                    se(mapaGastosEducacao[k].conta.tamanho == 4){
                      se(mapaMemoriaCalculo[[conta: mapaGastosEducacao[k].conta]]){
                        se(!mapaValidaRecursos[[conta: mapaGastosEducacao[k].conta, recurso: itemBlcDespesa.recurso.numero]]){
                          mapaMemoriaCalculo[[conta: mapaGastosEducacao[k].conta]].recurso += ", $itemBlcDespesa.recurso.numero";
                          mapaValidaRecursos[[conta: mapaGastosEducacao[k].conta, recurso: itemBlcDespesa.recurso.numero]] = [recurso: itemBlcDespesa.recurso.numero];
                        }
                        se(!mapaValidaSubFuncao[[conta: mapaGastosEducacao[k].conta, subfuncao: itemBlcDespesa.despesa.subfuncao.numero]]){
                          mapaMemoriaCalculo[[conta: mapaGastosEducacao[k].conta]].subfuncao += ", $itemBlcDespesa.despesa.subfuncao.numero";
                          mapaValidaSubFuncao[[conta: mapaGastosEducacao[k].conta, subfuncao: itemBlcDespesa.despesa.subfuncao.numero]] = [subfuncao: itemBlcDespesa.despesa.subfuncao.numero];
                        }
                      }senao{
                        mapaMemoriaCalculo[[conta: mapaGastosEducacao[k].conta]] = [
                          descricao: mapaGastosEducacao[k].descDespesa.removeEspacos, 
                          recurso: itemBlcDespesa.recurso.numero,
                          subfuncao: itemBlcDespesa.despesa.subfuncao.numero
                        ];
                        mapaValidaRecursos[[conta: mapaGastosEducacao[k].conta, recurso: itemBlcDespesa.recurso.numero]] = [recurso: itemBlcDespesa.recurso.numero];
                        mapaValidaSubFuncao[[conta: mapaGastosEducacao[k].conta, subfuncao: itemBlcDespesa.despesa.subfuncao.numero]] = [subfuncao: itemBlcDespesa.despesa.subfuncao.numero]
                      }
                    }
                    mapaGastosEducacao[k].valorPrevisto += itemBlcDespesa.valorPrevisto;
                    mapaGastosEducacao[k].valorAlteracao += itemBlcDespesa.valorAlteracao;
                    mapaGastosEducacao[k].valorEmpenhado += itemBlcDespesa.valorEmpenhado;
                    mapaGastosEducacao[k].valorLiquidado += itemBlcDespesa.valorLiquidado;
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

mapaMemoriaCalculo.each{ k, v ->
  listaMemoriaCalculo << [
    descricao : v.descricao,
    recurso : v.recurso,
    subfuncao: v.subfuncao
  ]
}
mapaGastosEducacao.each{ k, v ->
  imprimir "Conta: $k.conta | Previsto: $v.valorPrevisto | Alteração: $v.valorAlteracao | Empenhado: $v.valorEmpenhado | $v.valorLiquidado";
  fonte.inserirLinha([
    conta : k.conta,
    descDespesa : v.descDespesa,
    valorPrevisto : v.valorPrevisto,
    valorAlteracao : v.valorAlteracao,
    valorEmpenhado : v.valorEmpenhado,
    valorLiquidado : v.valorLiquidado,
    listaMemoriaCalculo: listaMemoriaCalculo
  ]);
}
retornar fonte
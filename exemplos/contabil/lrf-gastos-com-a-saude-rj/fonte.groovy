/* ------------------ 
ESCRITO POR: JOSÉ VITOR -- DATA:03/05/2019
EDITADO POR: JOSÉ VITOR -- DATA:06/05/2019 - ADIÇÃO DA MEMÓRIA DE CÁLCULO
*/

// INICIO DEFINIÇÃO DO ESQUEMA 
esquema = [
  conta : Esquema.caracter,
  descDespesa : Esquema.caracter,
  valorPrevisto : Esquema.numero,
  valorAlteracao : Esquema.numero,
  valorEmpenhado : Esquema.numero,
  valorLiquidado : Esquema.numero,
  listaRecursos: Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter,
      recurso: Esquema.caracter
    ]))
];

// FONTE DINAMICA
fonte = Dados.dinamico.v2.novo(esquema);

// PARÂMETROS
entidade = parametros.entidade.valor;
exercicio = parametros.exercicio.valor;
mes = Caracteres.direita("00" + parametros.mes.valor, 2);

mapaGastosSaude = [:];
mapaRecursos = [:];
mapaRecursosUsados = [:];
mapaValidaRecursos = [:];
listaRecursos = [];

mapaGastosSaude[[conta:"0"]] = [conta:"0", descDespesa:"DESPESAS DA SAÚDE - FONTES/ELEMENTOS DE DESPESA", recursos:[""], recursosNao:["X"], elementosDespesas:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.00"]] = [conta:"0.00", descDespesa:"  ORDINÁRIOS (Impostos + Transferências Constitucionais)", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];                           
mapaGastosSaude[[conta:"0.00.3"]] = [conta:"0.00.3", descDespesa:"    DESPESAS CORRENTES", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["3"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.00.3.1"]] = [conta:"0.00.3.1", descDespesa:"      Despesas de Pessoal e Encargos", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["31"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.00.3.1.x"]] = [conta:"0.00.3.1.x", descDespesa:"        Inativos e Pensionistas", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["319001", "319003"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
/*
mapaGastosSaude[[conta:"0.00.3.1.xx"]] = [conta:"0.00.3.1.xx", descDespesa:"          Inativos e Pensionistas Pagos com Recursos do RPPS", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["319001", "319003"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.00.3.1.xy"]] = [conta:"0.00.3.1.xy", descDespesa:"          Inativos e Pensionistas Pagos com Recursos do Tesouro", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["319001", "319003"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
*/
mapaGastosSaude[[conta:"0.00.3.2"]] = [conta:"0.00.3.2", descDespesa:"      Juros e Encargos da Dívida", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["32"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.00.3.3"]] = [conta:"0.00.3.3", descDespesa:"      Outras Despesas Correntes", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["33"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.00.4"]] = [conta:"0.00.4", descDespesa:"    DESPESAS DE CAPITAL", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["4"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.00.4.4"]] = [conta:"0.00.4.4", descDespesa:"      Investimentos", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["44"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.00.4.5"]] = [conta:"0.00.4.5", descDespesa:"      Inversões", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["45"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.00.4.6"]] = [conta:"0.00.4.6", descDespesa:"      Amortização da Dívida", recursos:["10010000", "12110000"], recursosNao:["X"], elementosDespesas:["46"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.00.9"]] = [conta:"0.00.9", descDespesa:"    Despesas não utilizáveis para fins de apuração do % mínimo", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.00.9.1"]] = [conta:"0.00.9.1", descDespesa:"      Despesas que não atendem ao princípio do acesso universal", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.00.9.2"]] = [conta:"0.00.9.2", descDespesa:"      Outras Despesas não consideradas como ações e serviços de saúde (art. 4o da LC 141/12)", recursos:["X"], recursosNao:["X"], elementosDespesas:["X"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.11"]] = [conta:"0.11", descDespesa:"  OPERAÇÕES DE CRÉDITO INTERNAS/EXTERNAS", recursos:["12300000", "19200011", "19200017", "19200041"], recursosNao:["X"], elementosDespesas:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.11.3"]] = [conta:"0.11.3", descDespesa:"    DESPESAS CORRENTES", recursos:["12300000", "19200011", "19200017", "19200041"], recursosNao:["X"], elementosDespesas:["3"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.11.3.3"]] = [conta:"0.11.3.3", descDespesa:"      Outras Despesas Correntes", recursos:["12300000", "19200011", "19200017", "19200041"], recursosNao:["X"], elementosDespesas:["33"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.11.4"]] = [conta:"0.11.4", descDespesa:"    DESPESAS DE CAPITAL", recursos:["12300000", "19200011", "19200017", "19200041"], recursosNao:["X"], elementosDespesas:["4"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.11.4.4"]] = [conta:"0.11.4.4", descDespesa:"      Investimentos", recursos:["12300000", "19200011", "19200017", "19200041"], recursosNao:["X"], elementosDespesas:["44"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.11.4.5"]] = [conta:"0.11.4.5", descDespesa:"      Inversões", recursos:["12300000", "19200011", "19200017", "19200041"], recursosNao:["X"], elementosDespesas:["45"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.20"]] = [conta:"0.20", descDespesa:"  TRANSFERÊNCIAS DA UNIÃO", recursos:["12140000", "12150000"], recursosNao:["X"], elementosDespesas:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.20.3"]] = [conta:"0.20.3", descDespesa:"    DESPESAS CORRENTES", recursos:["12140000", "12150000"], recursosNao:["X"], elementosDespesas:["3"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.20.3.1"]] = [conta:"0.20.3.1", descDespesa:"      Despesas de Pessoal e Encargos", recursos:["12140000", "12150000"], recursosNao:["X"], elementosDespesas:["31"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.20.3.1.xx"]] = [conta:"0.20.3.1.xx", descDespesa:"        Inativos e Pensionistas", recursos:["12140000", "12150000"], recursosNao:["X"], elementosDespesas:["319001", "319003"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.20.3.3"]] = [conta:"0.20.3.3", descDespesa:"      Outras Despesas Correntes", recursos:["12140000", "12150000"], recursosNao:["X"], elementosDespesas:["33"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.20.4"]] = [conta:"0.20.4", descDespesa:"    DESPESAS DE CAPITAL", recursos:["12140000", "12150000"], recursosNao:["X"], elementosDespesas:["4"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.20.4.4"]] = [conta:"0.20.4.4", descDespesa:"      Investimentos", recursos:["12140000", "12150000"], recursosNao:["X"], elementosDespesas:["44"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.20.4.5"]] = [conta:"0.20.4.5", descDespesa:"      Inversões", recursos:["12140000", "12150000"], recursosNao:["X"], elementosDespesas:["45"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.21"]] = [conta:"0.21", descDespesa:"  TRANSFERÊNCIAS DOS ESTADOS", recursos:["12130000"], recursosNao:["X"], elementosDespesas:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.21.3"]] = [conta:"0.21.3", descDespesa:"    DESPESAS CORRENTES", recursos:["12130000"], recursosNao:["X"], elementosDespesas:["3"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.21.3.1"]] = [conta:"0.21.3.1", descDespesa:"      Despesas de Pessoal e Encargos", recursos:["12130000"], recursosNao:["X"], elementosDespesas:["31"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.21.3.1.xx"]] = [conta:"0.21.3.1.xx", descDespesa:"        Inativos e Pensionistas", recursos:["12130000"], recursosNao:["X"], elementosDespesas:["319001", "319003"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.21.3.3"]] = [conta:"0.21.3.3", descDespesa:"      Outras Despesas Correntes", recursos:["12130000"], recursosNao:["X"], elementosDespesas:["33"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.21.4"]] = [conta:"0.21.4", descDespesa:"    DESPESAS DE CAPITAL", recursos:["12130000"], recursosNao:["X"], elementosDespesas:["4"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.21.4.4"]] = [conta:"0.21.4.4", descDespesa:"      Investimentos", recursos:["12130000"], recursosNao:["X"], elementosDespesas:["44"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.21.4.5"]] = [conta:"0.21.4.5", descDespesa:"      Inversões", recursos:["12130000"], recursosNao:["X"], elementosDespesas:["45"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.22"]] = [conta:"0.22", descDespesa:"  TRANSFERÊNCIAS DE OUTROS MUNICÍPIOS", recursos:["12120000"], recursosNao:["X"], elementosDespesas:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.22.3"]] = [conta:"0.22.3", descDespesa:"    DESPESAS CORRENTES", recursos:["12120000"], recursosNao:["X"], elementosDespesas:["3"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.22.3.1"]] = [conta:"0.22.3.1", descDespesa:"      Despesas de Pessoal e Encargos", recursos:["12120000"], recursosNao:["X"], elementosDespesas:["31"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.22.3.1.xx"]] = [conta:"0.22.3.1.xx", descDespesa:"        Inativos e Pensionistas", recursos:["12120000"], recursosNao:["X"], elementosDespesas:["319001", "319003"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.22.3.3"]] = [conta:"0.22.3.3", descDespesa:"      Outras Despesas Correntes", recursos:["12120000"], recursosNao:["X"], elementosDespesas:["33"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.22.4"]] = [conta:"0.22.4", descDespesa:"    DESPESAS DE CAPITAL", recursos:["12120000"], recursosNao:["X"], elementosDespesas:["4"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.22.4.4"]] = [conta:"0.22.4.4", descDespesa:"      Investimentos", recursos:["12120000"], recursosNao:["X"], elementosDespesas:["44"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.22.4.5"]] = [conta:"0.22.4.5", descDespesa:"      Inversões", recursos:["12120000"], recursosNao:["X"], elementosDespesas:["45"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.23"]] = [conta:"0.23", descDespesa:"  OUTRAS RECEITAS DO SUS", recursos:["X"], recursosNao:["X"], elementosDespesas:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.23.3"]] = [conta:"0.23.3", descDespesa:"    DESPESAS CORRENTES", recursos:["X"], recursosNao:["X"], elementosDespesas:["3"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.23.3.3"]] = [conta:"0.23.3.3", descDespesa:"      Outras Despesas Correntes", recursos:["X"], recursosNao:["X"], elementosDespesas:["33"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.33"]] = [conta:"0.33", descDespesa:"  DEMAIS TRANSFERÊNCIAS", recursos:["12900022","12200000"], recursosNao:["12140000", "12150000", "12130000", "12120000"], elementosDespesas:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.33.3"]] = [conta:"0.33.3", descDespesa:"    DESPESAS CORRENTES", recursos:["12900022","12200000"], recursosNao:["12140000", "12150000", "12130000", "12120000"], elementosDespesas:["3"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.33.3.1"]] = [conta:"0.33.3.1", descDespesa:"      Despesas de Pessoal e Encargos", recursos:["12900022","12200000"], recursosNao:["12140000", "12150000", "12130000", "12120000"], elementosDespesas:["31"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.33.3.1.xx"]] = [conta:"0.33.3.1.xx", descDespesa:"        Inativos e Pensionistas", recursos:["12900022","12200000"], recursosNao:["12140000", "12150000", "12130000", "12120000"], elementosDespesas:["319001", "319003"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.33.3.3"]] = [conta:"0.33.3.3", descDespesa:"      Outras Despesas Correntes", recursos:["12900022","12200000"], recursosNao:["12140000", "12150000", "12130000", "12120000"], elementosDespesas:["33"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.33.4"]] = [conta:"0.33.4", descDespesa:"    DESPESAS DE CAPITAL", recursos:["12900022","12200000"], recursosNao:["12140000", "12150000", "12130000", "12120000"], elementosDespesas:["4"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.33.4.4"]] = [conta:"0.33.4.4", descDespesa:"      Investimentos", recursos:["12900022","12200000"], recursosNao:["12140000", "12150000", "12130000", "12120000"], elementosDespesas:["44"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.33.4.5"]] = [conta:"0.33.4.5", descDespesa:"      Inversões", recursos:["12900022","12200000"], recursosNao:["12140000", "12150000", "12130000", "12120000"], elementosDespesas:["45"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.99"]] = [conta:"0.99", descDespesa:"  DESPESAS CUSTEADAS COM OUTROS RECURSOS (Royalties, CIDE, etc) ", recursos:[""], recursosNao:["10010000", "12110000", "12140000", "12150000", "12130000", "12120000", "12900022", "12200000", "12300000", "19200011", "19200017", "19200041"], elementosDespesas:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.99.3"]] = [conta:"0.99.3", descDespesa:"    DESPESAS CORRENTES", recursos:[""], recursosNao:["10010000", "12110000", "12140000", "12150000", "12130000", "12120000", "12900022", "12200000", "12300000", "19200011", "19200017", "19200041"], elementosDespesas:["3"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.99.3.1"]] = [conta:"0.99.3.1", descDespesa:"      Despesas de Pessoal e Encargos", recursos:[""], recursosNao:["10010000", "12110000", "12140000", "12150000", "12130000", "12120000", "12900022", "12200000", "12300000", "19200011", "19200017", "19200041"], elementosDespesas:["31"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.99.3.1.xx"]] = [conta:"0.99.3.1.xx", descDespesa:"        Inativos e Pensionistas", recursos:[""], recursosNao:["10010000", "12110000", "12140000", "12150000", "12130000", "12120000", "12900022", "12200000", "12300000", "19200011", "19200017", "19200041"], elementosDespesas:["319001", "319003"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.99.3.3"]] = [conta:"0.99.3.3", descDespesa:"      Outras Despesas Correntes", recursos:[""], recursosNao:["10010000", "12110000", "12140000", "12150000", "12130000", "12120000", "12900022", "12200000", "12300000", "19200011", "19200017", "19200041"], elementosDespesas:["33"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.99.4"]] = [conta:"0.99.4", descDespesa:"    DESPESAS DE CAPITAL", recursos:[""], recursosNao:["10010000", "12110000", "12140000", "12150000", "12130000", "12120000", "12900022", "12200000", "12300000", "19200011", "19200017", "19200041"], elementosDespesas:["4"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.99.4.4"]] = [conta:"0.99.4.4", descDespesa:"      Investimentos", recursos:[""], recursosNao:["10010000", "12110000", "12140000", "12150000", "12130000", "12120000", "12900022", "12200000", "12300000", "19200011", "19200017", "19200041"], elementosDespesas:["44"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];
mapaGastosSaude[[conta:"0.99.4.5"]] = [conta:"0.99.4.5", descDespesa:"      Inversões", recursos:[""], recursosNao:["10010000", "12110000", "12140000", "12150000", "12130000", "12120000", "12900022", "12200000", "12300000", "19200011", "19200017", "19200041"], elementosDespesas:["45"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0];


recursosTCE = Dados.contabilidade.v1.recursos;

recursosTCE = recursosTCE.busca(campos: "numero, camposAdicionais(padrao(recursos_tce))", criterio:"superavitFinanceiro = false")

percorrer (recursosTCE) { itemRecursosTCE ->
  mapaRecursos[[numRecurso: itemRecursosTCE.numero]] = [numRecursoTCE: itemRecursosTCE.camposAdicionais.padrao.recursos_tce]
}

blcDespesaAnt = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;

camposBlcMensalAnt = "recurso(numero), despesa(natureza(numero)), valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago";
criterioBlcMensalAnt = "entidade.id = $entidade and exercicio.ano = $exercicio and mes < $mes and despesa.funcao.numero = 10";

blcDespesaAnt = blcDespesaAnt.busca(campos: camposBlcMensalAnt, criterio: criterioBlcMensalAnt)

percorrer (blcDespesaAnt) { itemBlcDespesaAnt ->
  mapaGastosSaude.each{k, v ->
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
                auxRecursoNao = Caracteres.esquerda(itemBlcDespesaAnt.recurso.numero,auxRecursoNao.tamanho);
              }
              se(auxRecursoNao == itemRecursosNao){
                ehValido = false;
              }
            }
            se(ehValido){
              mapaGastosSaude[k].valorPrevisto += itemBlcDespesaAnt.valorPrevisto + itemBlcDespesaAnt.valorAlteracao;
            }
          }
        }
      }
    }
  }
}

blcDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;

camposBlcMensal = "recurso(numero), despesa(natureza(numero)), valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago";
criterioBlcMensal = "entidade.id = $entidade and exercicio.ano = $exercicio and mes = $mes and despesa.funcao.numero = 10";

blcDespesa = blcDespesa.busca(campos: camposBlcMensal, criterio: criterioBlcMensal)

percorrer (blcDespesa) { itemBlcDespesa ->
  mapaGastosSaude.each{k, v ->
    percorrer(v.elementosDespesas) { itemElementosDespesas ->
      auxElemento = Caracteres.esquerda(itemBlcDespesa.despesa.natureza.numero,itemElementosDespesas.tamanho);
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
                auxRecursoNao = Caracteres.esquerda(itemBlcDespesa.recurso.numero,auxRecursoNao.tamanho);
              }
              se(auxRecursoNao == itemRecursosNao){
                ehValido = false;
              }
            }
            se(ehValido){
              se(mapaGastosSaude[k].conta.tamanho == 4){
                se(mapaRecursosUsados[[conta: mapaGastosSaude[k].conta]]){
                  se(!mapaValidaRecursos[[conta: mapaGastosSaude[k].conta, recurso: itemBlcDespesa.recurso.numero]]){
                    mapaRecursosUsados[[conta: mapaGastosSaude[k].conta]].recurso += ", $itemBlcDespesa.recurso.numero"
                    mapaValidaRecursos[[conta: mapaGastosSaude[k].conta, recurso: itemBlcDespesa.recurso.numero]] = [recurso: itemBlcDespesa.recurso.numero];
                  }
                }senao{
                  se(!mapaValidaRecursos[[conta: mapaGastosSaude[k].conta, recurso: itemBlcDespesa.recurso.numero]]){
                    mapaRecursosUsados[[conta: mapaGastosSaude[k].conta]] = [
                      descricao: mapaGastosSaude[k].descDespesa.removeEspacos, 
                      recurso: itemBlcDespesa.recurso.numero
                    ];
                    mapaValidaRecursos[[conta: mapaGastosSaude[k].conta, recurso: itemBlcDespesa.recurso.numero]] = [recurso: itemBlcDespesa.recurso.numero];
                  }
                }
              }
              mapaGastosSaude[k].valorPrevisto += itemBlcDespesa.valorPrevisto;
              mapaGastosSaude[k].valorAlteracao += itemBlcDespesa.valorAlteracao;
              mapaGastosSaude[k].valorEmpenhado += itemBlcDespesa.valorEmpenhado;
              mapaGastosSaude[k].valorLiquidado += itemBlcDespesa.valorLiquidado;
            }
          }
        }
      }
    }
  }
}
mapaRecursosUsados.each{ k, v ->
  listaRecursos << [
    descricao : v.descricao,
    recurso : v.recurso
  ]
}
mapaGastosSaude.each{ k, v ->
  fonte.inserirLinha([
    conta : k.conta,
    descDespesa : v.descDespesa,
    valorPrevisto : v.valorPrevisto,
    valorAlteracao : v.valorAlteracao,
    valorEmpenhado : v.valorEmpenhado,
    valorLiquidado : v.valorLiquidado,
    listaRecursos: listaRecursos
  ]);
}
retornar fonte
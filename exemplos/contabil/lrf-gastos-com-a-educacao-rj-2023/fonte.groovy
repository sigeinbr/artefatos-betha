
// INICIO DEFINIÇÃO DO ESQUEMA 
esquema = [
  conta : Esquema.caracter,
  descDespesa : Esquema.caracter,
  valorPrevisto : Esquema.numero,
  valorAlteracao : Esquema.numero,
  valorEmpenhado : Esquema.numero,
  valorLiquidado : Esquema.numero,
  valorPago : Esquema.numero,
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

//Quadro 1
/* Totalizadores */
mapaGastosEducacao[[conta:"1"]] = [conta:"1", descDespesa:"DESPESAS COM RECURSOS DO FUNDEB", recursos:["15401070", "15400000", "15411070", "15410000", "15421070", "15420000","25401070", "25400000", "25411070", "25410000", "25421070", "25420000","15430000","15431070","25430000","25431070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""],  valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1"]] = [conta:"1.1", descDespesa:"  DESPESAS POR ÁREA DE ATUAÇÃO", recursos:["15401070", "15400000", "15411070", "15410000", "15421070", "15420000","25401070", "25400000", "25411070", "25410000", "25421070", "25420000","15430000","15431070","25430000","25431070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.10"]] = [conta:"1.1.10", descDespesa:"    Profissionais da Educação Básica", recursos:["15401070","15411070",  "15421070","25401070","25411070", "25421070","15431070","25431070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
/* */
mapaGastosEducacao[[conta:"1.1.10.1"]] =  [conta:"1.1.10.1", descDespesa:"      Educação Infantil", recursos:["15401070","15411070",  "15421070","25401070","25411070",  "25421070","15431070","25431070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.10.1.1"]] = [conta:"1.1.10.1.1", descDespesa:"        Creche", recursos:["15401070","15411070",  "15421070","25401070","25411070",  "25421070","15431070","25431070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao: ["Creche","CRECHE"], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.10.1.2"]] = [conta:"1.1.10.1.2", descDespesa:"        Pré-escola", recursos:["15401070","15411070",  "15421070","25401070","25411070",  "25421070","15431070","25431070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao: [""], acaoNao:["Creche","CRECHE"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.10.2"]] = [conta:"1.1.10.2", descDespesa:"      Ensino Fundamental", recursos:["15401070","15411070",  "15421070","25401070","25411070",  "25421070","15431070","25431070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["365","366","367","122"], acao: [""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.10.3"]] = [conta:"1.1.10.3", descDespesa:"      Educação de Jovens e Adultos", recursos:["15401070","15411070",  "15421070","25401070","25411070",  "25421070","15431070","25431070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["366"], subFuncaoNao:["X"], acao: [""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.10.4"]] = [conta:"1.1.10.4", descDespesa:"      Educação Especial", recursos:["15401070","15411070",  "15421070","25401070","25411070",  "25421070","15431070","25431070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["367"], subFuncaoNao:["X"], acao: [""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.10.5"]] = [conta:"1.1.10.5", descDespesa:"      Administração Geral", recursos:["15401070","15411070",  "15421070","25401070","25411070",  "25421070","15431070","25431070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["122"], subFuncaoNao:["X"], acao: [""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];



/* Totalizador */
mapaGastosEducacao[[conta:"1.1.11"]] = [conta:"1.1.11", descDespesa:"    Outras Despesas", recursos:["15400000", "15410000", "15420000","25400000", "25410000", "25420000","15430000","25430000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.11.1"]] =  [conta:"1.1.11.1", descDespesa:"      Educação Infantil", recursos:["15400000", "15410000", "15420000","25400000", "25410000", "25420000","15430000","25430000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
/* */
mapaGastosEducacao[[conta:"1.1.11.1.1"]] =  [conta:"1.1.11.1.1", descDespesa:"        Creche", recursos:["15400000", "15410000", "15420000","25400000", "25410000", "25420000","15430000","25430000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:["Creche","CRECHE"], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.11.1.2"]] =  [conta:"1.1.11.1.2", descDespesa:"        Pré-escola", recursos:["15400000", "15410000", "15420000","25400000", "25410000", "25420000","15430000","25430000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], acaoNao:["Creche","CRECHE"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.11.2"]] =  [conta:"1.1.11.2", descDespesa:"      Ensino Fundamental", recursos:["15400000", "15410000", "15420000","25400000", "25410000", "25420000","15430000","25430000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["365","366","367","122"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.11.3"]] =  [conta:"1.1.11.3", descDespesa:"      Educação de Jovens e Adultos", recursos:["15400000", "15410000", "15420000","25400000", "25410000", "25420000","15430000","25430000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["366"], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.11.4"]] =  [conta:"1.1.11.4", descDespesa:"      Educação Especial", recursos:["15400000", "15410000", "15420000","25400000", "25410000", "25420000","15430000","25430000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["367"], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.11.5"]] =  [conta:"1.1.11.5", descDespesa:"      Administração Geral", recursos:["15400000", "15410000", "15420000","25400000", "25410000", "25420000","15430000","25430000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["122"], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.11.6"]] =  [conta:"1.1.11.6", descDespesa:"      Transporte Escolar", recursos:["15400000", "15410000", "15420000","25400000", "25410000", "25420000","15430000","25430000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["781","782","783","784","785"], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"1.1.11.7"]] =  [conta:"1.1.11.7", descDespesa:"      Outras", recursos:["15400000", "15410000", "15420000","25400000", "25410000", "25420000","15430000","25430000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["X"], subFuncaoNao:[""], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];

//Fim do Quadro 1


//Quadro 2
/* Totalizadores */
//superavit = false
mapaGastosEducacao[[conta:"2"]] = [conta:"2", descDespesa:"DESPESAS COM RECURSOS DO FUNDEB RECEBIDOS NO EXERCÍCIO", recursos:["15401070", "15400000", "15411070", "15410000","15421070", "15420000","15430000","15431070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
/* */
mapaGastosEducacao[[conta:"2.13"]] = [conta:"2.13", descDespesa:"  Total de Despesas com Profissionais da Educação Básica com Recursos do Exercício", recursos:["15401070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"2.14"]] = [conta:"2.14", descDespesa:"  Total de Despesas com Recursos do Exercício originadas de Impostos e Transf. De Impostos ", recursos:["15400000","15401070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"2.15"]] = [conta:"2.15", descDespesa:"  Total de Despesas com Recursos do VAAF Recebidas no Exercício", recursos:["15411070", "15410000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"2.16"]] = [conta:"2.16", descDespesa:"  Total de Despesas com Recursos do VAAT Recebidas no Exercício", recursos:["15421070", "15420000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"2.16"]] = [conta:"2.16a", descDespesa:"  Total de Despesas com Recursos do VAAR Recebidas no Exercício", recursos:["15431070", "15430000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"2.17"]] = [conta:"2.17", descDespesa:"  Valor das Despesas com Recursos do VAAT Recebidas no Exercício aplicadas em Educação Infantil", recursos:["15421070", "15420000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao: [""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"2.18"]] = [conta:"2.18", descDespesa:"  Valor das Despesas com Recursos do VAAT Recebidas no Exercício aplicadas em Despesas de Capital", recursos:["15421070", "15420000"], recursosNao:["X"], elementosDespesas:["4"], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao: [""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
//Fim do Quadro 2

//Quadro 3
/* Totalizadores */
//superavit = true
mapaGastosEducacao[[conta:"3"]] = [conta:"3", descDespesa:"APLICAÇÃO DO SUPERAVIT DO FUNDEB NO EXERCÍCIO ANTERIOR ", recursos:["25401070", "25400000","25411070","25410000","25421070","25420000","25430000","25431070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"3.23"]] = [conta:"3.23", descDespesa:"  Total das Despesas custeadas com Superávit do FUNDEB", recursos:["25401070", "25400000","25411070","25410000","25421070","25420000","25430000","25431070"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
/* */
mapaGastosEducacao[[conta:"3.23.1"]] = [conta:"3.23.1", descDespesa:"    Total das Despesas custeadas com FUNDEB - Impostos e Transferências de Impostos ", recursos:["25401070", "25400000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"3.23.2"]] = [conta:"3.23.2", descDespesa:"    Total das Despesas custeadas com FUNDEB - Complementação da União (VAAF + VAAT)", recursos:["25411070","25410000","25421070","25420000"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
//Fim do Quadro 3

//Quadro 4
/* Totalizadores */

/* *** VERIFICAR AÇÕES TIPICAS DE MDE *** */
//
//subfuncao todas 36%
mapaGastosEducacao[[conta:"4"]] = [conta:"4", descDespesa:"DESPESAS COM AÇÕES TÍPICAS DE MDE - RECEITAS DE IMPOSTOS - EXCETO FUNDEB (Por área de atuação)", recursos:["15000000", "15001001"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"4.24"]] = [conta:"4.24", descDespesa:"  Educação Infantil", recursos:["15000000", "15001001"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
/* */
mapaGastosEducacao[[conta:"4.24.1"]] = [conta:"4.24.1", descDespesa:"    Creche", recursos:["15000000", "15001001"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:["Creche","CRECHE"], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"4.24.2"]] = [conta:"4.24.2", descDespesa:"    Pré-escola", recursos:["15000000", "15001001"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], acaoNao:["Creche","CRECHE"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"4.25"]] = [conta:"4.25", descDespesa:"  Ensino Fundamental", recursos:["15000000", "15001001"], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["365"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
//Fim do Quadro 4

//Quadro 5
/* Totalizadores */
mapaGastosEducacao[[conta:"5"]] = [conta:"5", descDespesa:"DESPESAS CUSTEADAS COM RECEITAS ADICIONAIS PARA FINANCIAMENTO DO ENSINO (Por área de atuação)", recursos:[""], recursosNao:["15401070", "15400000", "15411070", "15410000", "15421070", "15420000","15000000", "15001001","25401070", "25400000", "25411070", "25410000", "25421070","15430000","15431070","25430000","25431070"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"5.41"]] = [conta:"5.41", descDespesa:"  EDUCAÇÃO INFANTIL", recursos:[""], recursosNao:["15401070", "15400000", "15411070", "15410000", "15421070", "15420000","15000000", "15001001","25401070", "25400000", "25411070", "25410000", "25421070","15430000","15431070","25430000","25431070"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
/* */
mapaGastosEducacao[[conta:"5.41.1"]] = [conta:"5.41.1", descDespesa:"    Creche", recursos:[""], recursosNao:["15401070", "15400000", "15411070", "15410000", "15421070", "15420000","15000000", "15001001","25401070", "25400000", "25411070", "25410000", "25421070","15430000","15431070","25430000","25431070"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:["Creche","CRECHE"], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"5.41.2"]] = [conta:"5.41.2", descDespesa:"    Pré-escola", recursos:[""], recursosNao:["15401070", "15400000", "15411070", "15410000", "15421070", "15420000","15000000", "15001001","25401070", "25400000", "25411070", "25410000", "25421070","15430000","15431070","25430000","25431070"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["365"], subFuncaoNao:["X"], acao:[""], acaoNao:["Creche","CRECHE"], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"5.42"]] =  [conta:"5.42", descDespesa:"  ENSINO FUNDAMENTAL", recursos:[""], recursosNao:["15401070", "15400000", "15411070", "15410000", "15421070", "15420000","15000000", "15001001","25401070", "25400000", "25411070", "25410000", "25421070","15430000","15431070","25430000","25431070"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["362","363","364","365"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"5.43"]] = [conta:"5.43", descDespesa:"  ENSINO MÉDIO", recursos:[""], recursosNao:["15401070", "15400000", "15411070", "15410000", "15421070", "15420000","15000000", "15001001","25401070", "25400000", "25411070", "25410000", "25421070","15430000","15431070","25430000","25431070"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["362"], subFuncaoNao:["X"], acao: [""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"5.44"]] = [conta:"5.44", descDespesa:"  ENSINO SUPERIOR", recursos:[""], recursosNao:["15401070", "15400000", "15411070", "15410000", "15421070", "15420000","15000000", "15001001","25401070", "25400000", "25411070", "25410000", "25421070","15430000","15431070","25430000","25431070"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["364"], subFuncaoNao:["X"], acao: [""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"5.45"]] = [conta:"5.45", descDespesa:"  ENSINO PROFISSIONAL NÃO INTEGRADO AO ENSINO REGULAR", recursos:[""], recursosNao:["15401070", "15400000", "15411070", "15410000", "15421070", "15420000","15000000", "15001001","25401070", "25400000", "25411070", "25410000", "25421070","15430000","15431070","25430000","25431070"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:["363"], subFuncaoNao:["X"], acao: [""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
//Fim do Quadro 5

//Quadro 6
/* Totalizadores */

/* *** VERIFICAR RECURSOS *** */ 

mapaGastosEducacao[[conta:"6"]] = [conta:"6", descDespesa:"TOTAL GERAL DAS DESPESAS COM EDUCAÇÃO", recursos:[""], recursosNao:["X"], elementosDespesas:[""], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"6.47.1"]] = [conta:"6.47.1", descDespesa:"    Despesas Correntes", recursos:[""], recursosNao:["X"], elementosDespesas:["3"], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
/* */
mapaGastosEducacao[[conta:"6.47.1.1"]] = [conta:"6.47.1.1", descDespesa:"      Pessoal Ativo", recursos:[""], recursosNao:["X"], elementosDespesas:["31"], elementosDespesasNao:["3150","319001","319003","31909109","31909110","31909123","31909136","31909201","31909202","31909403","31909413","31919206","31919208"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"6.47.1.2"]] = [conta:"6.47.1.2", descDespesa:"      Pessoal Inativo", recursos:[""], recursosNao:["X"], elementosDespesas:["319001","319003","31909109","31909110","31909123","31909136","31909201","31909202","31909403","31909413","31919206","31919208"], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"6.47.1.3"]] = [conta:"6.47.1.3", descDespesa:"      Transferências às instituições comunitárias, confessionais ou filantrópicas sem fins lucrativos", recursos:[""], recursosNao:["X"], elementosDespesas:["3150","3250","3350"], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"6.47.1.4"]] = [conta:"6.47.1.4", descDespesa:"      Outras Despesas Correntes", recursos:[""], recursosNao:["X"], elementosDespesas:["32","33"], elementosDespesasNao:["3250","3350"], subFuncaoSim:[""], subFuncaoNao:["X"], acao: [""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
/* Totalizador */
mapaGastosEducacao[[conta:"6.47.2"]] = [conta:"6.47.2", descDespesa:"    Despesas de Capital", recursos:[""], recursosNao:["X"], elementosDespesas:["4"], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
/* */
mapaGastosEducacao[[conta:"6.47.2.1"]] =  [conta:"6.47.2.1", descDespesa:"      Transferências às instituições comunitárias, confessionais ou filantrópicas sem fins lucrativos", recursos:[""], recursosNao:["X"], elementosDespesas:["4450","4550","4650"], elementosDespesasNao:["X"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];
mapaGastosEducacao[[conta:"6.47.2.2"]] =  [conta:"6.47.2.2", descDespesa:"      Outras Despesas de Capital", recursos:[""], recursosNao:["X"], elementosDespesas:["4"], elementosDespesasNao:["4450","4550","4650"], subFuncaoSim:[""], subFuncaoNao:["X"], acao:[""], acaoNao:[""], valorPrevisto: 0.0, valorAlteracao: 0.0, valorEmpenhado: 0.0, valorLiquidado: 0.0, valorPago: 0.0];

//Fim do Quadro 6


recursosTCE = Dados.contabilidade.v1.recursos;

recursosTCE = recursosTCE.busca(campos: "numero, camposAdicionais(padrao(recursos_tce))", criterio:"superavitFinanceiro = false and configuracao.exercicios = $exercicio")

percorrer (recursosTCE) { itemRecursosTCE ->
  mapaRecursos[[numRecurso: itemRecursosTCE.numero]] = [numRecursoTCE: itemRecursosTCE.camposAdicionais?.padrao?.recursos_tce?:itemRecursosTCE.numero]
}

blcDespesaAnt = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;

camposBlcMensalAnt = "recurso(numero, superavitFinanceiro), despesa(natureza(numero), subfuncao(numero), acao(descricao)), valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago";
criterioBlcMensalAnt = "entidade.id = $entidade and exercicio.ano = $exercicio and mes < $mes and despesa.funcao.numero = 12";

blcDespesaAnt = blcDespesaAnt.busca(campos: camposBlcMensalAnt, criterio: criterioBlcMensalAnt)

percorrer (blcDespesaAnt) { itemBlcDespesaAnt ->
  
  mapaGastosEducacao.each{k, v ->
    depesasValidar = true;
	recursosValidar = true;
	subfuncaoValidar = true;
	acaoValidar = true;
	superavitValidar = true;
    percorrer(v.elementosDespesas) { itemElementosDespesas ->
      auxElemento = Caracteres.esquerda(itemBlcDespesaAnt.despesa.natureza.numero,itemElementosDespesas.tamanho);
      se(auxElemento == itemElementosDespesas){
        depesasValidar  = true;
        percorrer(v.elementosDespesasNao) { itemElementosDespesasNao ->
          auxElementoNao = Caracteres.esquerda(itemBlcDespesaAnt.despesa.natureza.numero,itemElementosDespesasNao.tamanho);
          se(auxElementoNao == itemElementosDespesasNao){
            depesasValidar  = false;
          }
        }
       
        percorrer(v.recursos) { itemRecursos ->
          se(mapaRecursos[[numRecurso:itemBlcDespesaAnt.recurso.numero]]){
            auxRecurso = Caracteres.esquerda(mapaRecursos[[numRecurso:itemBlcDespesaAnt.recurso.numero]].numRecursoTCE?:itemBlcDespesaAnt.recurso.numero,itemRecursos.tamanho);
          }senao{
            auxRecurso = Caracteres.esquerda(itemBlcDespesaAnt.recurso.numero,itemRecursos.tamanho);
          }
          se(auxRecurso == itemRecursos){
            recursosValidar  = true;
            percorrer(v.recursosNao) { itemRecursosNao ->
              se(mapaRecursos[[numRecurso:itemBlcDespesaAnt.recurso.numero]]){
                auxRecursoNao = Caracteres.esquerda(mapaRecursos[[numRecurso:itemBlcDespesaAnt.recurso.numero]].numRecursoTCE?:itemBlcDespesaAnt.recurso.numero,itemRecursosNao.tamanho);
              }senao{
                auxRecursoNao = Caracteres.esquerda(itemBlcDespesaAnt.recurso.numero,itemRecursosNao.tamanho);
              }
              se(auxRecursoNao == itemRecursosNao){
                recursosValidar  = false;
              }
            }
            percorrer(v.subFuncaoSim) {itemSubFuncao ->
              auxSubFuncao = Caracteres.esquerda(itemBlcDespesaAnt.despesa.subfuncao.numero+"", itemSubFuncao.tamanho);
              se(auxSubFuncao == itemSubFuncao){
                subfuncaoValidar = true;
                percorrer(v.subFuncaoNao) { itemSubFuncaoNao ->
                  auxSubFuncaoNao = Caracteres.esquerda(itemBlcDespesaAnt.despesa.subfuncao.numero+"", itemSubFuncaoNao.tamanho);
                  se(auxSubFuncaoNao == itemSubFuncaoNao){
                    subfuncaoValidar  = false;
                  }
                }
                percorrer(v.acao) { itemAcao ->
                  auxAcao = itemBlcDespesaAnt.despesa.acao.descricao;
                  se(itemAcao != ""){
                    se(auxAcao.expressao(~/$itemAcao+/).encontrouPadrao()){
                      acaoValidar  = true;
                    }senao{
                    	acaoValidar = false;
                    }
                  }
                  percorrer(v.acaoNao){ itemAcaoNao ->
                    auxAcaoNao = itemBlcDespesaAnt.despesa.acao.descricao;
                    se(itemAcaoNao != ""){
                      se(auxAcaoNao.expressao(~/$itemAcaoNao+/).encontrouPadrao()){
                        acaoValidar  = false;
                      }
                    }
                  }
				  //Todas as contas do Quadro 2 filtram superavitFinanceiro = FALSE
				  se(Caracteres.esquerda(k.conta, 1) == "2"){
					superavitValidar = itemBlcDespesaAnt.recurso.superavitFinanceiro == false ? true:false;
				  }
                  //Todas as contas do Quadro 3 filtram superavitFinanceiro = TRUE
				  se(Caracteres.esquerda(k.conta, 1) == "3"){
					superavitValidar = itemBlcDespesaAnt.recurso.superavitFinanceiro == true ? true:false;
				  }
                  se(depesasValidar && recursosValidar  && subfuncaoValidar  && acaoValidar && superavitValidar){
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

camposBlcMensal = "recurso(numero, superavitFinanceiro), despesa(natureza(numero), subfuncao(numero), acao(descricao)), valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago";
criterioBlcMensal = "entidade.id = $entidade and exercicio.ano = $exercicio and mes = $mes and despesa.funcao.numero = 12";

blcDespesa = blcDespesa.busca(campos: camposBlcMensal, criterio: criterioBlcMensal)

percorrer (blcDespesa) { itemBlcDespesa ->
  
  mapaGastosEducacao.each{ k, v ->
    depesasValidar = true;
	recursosValidar = true;
	subfuncaoValidar = true;
	acaoValidar = true;
	superavitValidar = true;
    percorrer(v.elementosDespesas) { itemElementosDespesas ->
      
      auxElemento = Caracteres.esquerda(itemBlcDespesa.despesa.natureza.numero, itemElementosDespesas.tamanho);
      se(auxElemento == itemElementosDespesas){
        depesasValidar  = true;
        percorrer(v.elementosDespesasNao) { itemElementosDespesasNao ->
          auxElementoNao = Caracteres.esquerda(itemBlcDespesa.despesa.natureza.numero, itemElementosDespesasNao.tamanho);
          se(auxElementoNao == itemElementosDespesasNao){
            depesasValidar  = false;
          }
        }
        percorrer(v.recursos) { itemRecursos ->
          se(mapaRecursos[[numRecurso:itemBlcDespesa.recurso.numero]]){
            auxRecurso = Caracteres.esquerda(mapaRecursos[[numRecurso:itemBlcDespesa.recurso.numero]].numRecursoTCE?:itemBlcDespesa.recurso.numero,itemRecursos.tamanho);
          } senao{
            auxRecurso = Caracteres.esquerda(itemBlcDespesa.recurso.numero,itemRecursos.tamanho);
          }
          se(auxRecurso == itemRecursos){
            recursosValidar  = true;
            percorrer(v.recursosNao) { itemRecursosNao ->
              se(mapaRecursos[[numRecurso:itemBlcDespesa.recurso.numero]]){
                auxRecursoNao = Caracteres.esquerda(mapaRecursos[[numRecurso:itemBlcDespesa.recurso.numero]].numRecursoTCE?:itemBlcDespesa.recurso.numero,itemRecursosNao.tamanho);
              }senao{
                auxRecursoNao = Caracteres.esquerda(itemBlcDespesa.recurso.numero,itemRecursosNao.tamanho);
              }
              se(auxRecursoNao == itemRecursosNao){
                recursosValidar  = false;
              }
            }
            percorrer(v.subFuncaoSim) { itemSubFuncao ->
              auxSubFuncao = Caracteres.esquerda(itemBlcDespesa.despesa.subfuncao.numero+"", itemSubFuncao.tamanho);
              se(auxSubFuncao == itemSubFuncao){
                subfuncaoValidar = true;
                percorrer(v.subFuncaoNao) { itemSubFuncaoNao ->
                  auxSubFuncaoNao = Caracteres.esquerda(itemBlcDespesa.despesa.subfuncao.numero+"", itemSubFuncaoNao.tamanho);
                  se(auxSubFuncaoNao == itemSubFuncaoNao){
                    subfuncaoValidar  = false;
                  }
                }
                percorrer(v.acao) { itemAcao ->
                  auxAcao = itemBlcDespesa.despesa.acao.descricao;
                  se(itemAcao != ""){
                    se(auxAcao.expressao(~/$itemAcao+/).encontrouPadrao()){
                    	acaoValidar  = true;
                    }senao{
                    	acaoValidar = false;
                    }
                  }
                  percorrer(v.acaoNao){ itemAcaoNao ->
                    auxAcaoNao = itemBlcDespesa.despesa.acao.descricao;
                    se(itemAcaoNao != ""){
                      se(auxAcaoNao.expressao(~/$itemAcaoNao+/).encontrouPadrao()){
                        acaoValidar  = false;
                      }
                    }
                  }

                  //Todas as contas do Quadro 2 filtram superavitFinanceiro = FALSE
                  se(Caracteres.esquerda(k.conta, 1) == "2"){
					superavitValidar = itemBlcDespesa.recurso.superavitFinanceiro == false ? true:false;
				  }
                  //Todas as contas do Quadro 3 filtram superavitFinanceiro = TRUE
				  se(Caracteres.esquerda(k.conta, 1) == "3"){
					superavitValidar = itemBlcDespesa.recurso.superavitFinanceiro == true ? true:false;
				  }
                  
                  se(depesasValidar && recursosValidar && subfuncaoValidar && acaoValidar && superavitValidar){
                    
                    se(mapaGastosEducacao[k].conta.tamanho >= 4){
                      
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
					mapaGastosEducacao[k].valorPago += itemBlcDespesa.valorPago;
                    
                  }/*senao{
                  	imprimir "Senao"
                    imprimir " -> $depesasValidar && $recursosValidar  && $subfuncaoValidar  && $acaoValidar"
                  }*/
                  
                }
              }
            }
          }
        }
      }
    }
  }
}

mapaMemoriaCalculo = mapaMemoriaCalculo.sort{it.key.conta}
mapaMemoriaCalculo.each{ k, v ->
  listaMemoriaCalculo << [
    descricao : k.conta + ' - ' + v.descricao,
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
	valorPago: v.valorPago,
    listaMemoriaCalculo: listaMemoriaCalculo
  ]);
}
retornar fonte
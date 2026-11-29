utilitarios = Scripts.utilitarios_contabil_cloud.importar()
def siaficIdentificacao = utilitarios.siaficIdentificacao()

// Monta o objeto contendo a definição da fonte de dados
 esquema = [
  entidadeId: Esquema.caracter,
  inscritosEmExerciciosAnterioresNP: Esquema.numero,
  inscritosEm31DezembroNP: Esquema.numero,
  liquidadosNP: Esquema.numero,
  pagosNP: Esquema.numero,
  canceladosNP: Esquema.numero,
  inscritosEmExerciciosAnterioresP: Esquema.numero,
  inscritosEm31DezembroP: Esquema.numero,
  pagosP: Esquema.numero,
  canceladosP: Esquema.numero,
  numeroElemento: Esquema.caracter,
  descricaoElemento: Esquema.caracter,
  nivelElemento: Esquema.caracter,
  quebra: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                               cpf: Esquema.caracter,
                                               funcao: Esquema.caracter,
                                               complemento: Esquema.caracter ])
  ];

// Cria a fonte dinâmica propriamente dita
fonte = Dados.dinamico.v2.novo(esquema);


p_exercicio =  parametros.p_exercicio.valor;
p_consolidado = parametros.p_consolidado.selecionado.valor;
p_entidadeId = parametros.p_entidadeId.selecionados.valor?:nulo;
// assinatura
codigoAssinatura = parametros.assinatura?.selecionado?.valor?:nulo;

// LISTA ASSINATURAS
    listaAssinaturas = [];
    listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: p_entidadeId)
//imprimir "listaAssinaturas: $listaAssinaturas"


nivelNaturezaDespesaAtual = "";
numlNaturezaDespesaAtual = "";
inscritosEmExerciciosAnterioresNP = 0.0;
inscritosEm31DezembroNP = 0.0;
liquidadosNP = 0.0;
pagosNP = 0.0;
canceladosNP = 0.0;
inscritosEmExerciciosAnterioresP = 0.0;
inscritosEm31DezembroP = 0.0;
pagosP = 0.0;
canceladosP = 0.0;
numeroElemento = "";
descricaoElemento = "";
//Cria Lista com as Funções e Subfunções conforme SICONFI(DCA)
listaElementos = [];

listaElementos << [nivelElemento:"1",elemento:"30000000000000",descricaoElemento:"Despesas Correntes"];
listaElementos << [nivelElemento:"2",elemento:"31000000000000",descricaoElemento:"Pessoal e Encargos Sociais"];
listaElementos << [nivelElemento:"3",elemento:"31200000000000",descricaoElemento:"Transferências à União"];
listaElementos << [nivelElemento:"3",elemento:"31300000000000",descricaoElemento:"Transferências a Estados e ao Distrito Federal"];
listaElementos << [nivelElemento:"3",elemento:"31400000000000",descricaoElemento:"Transferências a Municípios"];
listaElementos << [nivelElemento:"3",elemento:"31500000000000",descricaoElemento:"Transferências a Instituições Sem Fins Lucrativos"];
listaElementos << [nivelElemento:"3",elemento:"31710000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio"];
listaElementos << [nivelElemento:"3",elemento:"31730000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"31740000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"]
listaElementos << [nivelElemento:"3",elemento:"31800000000000",descricaoElemento:"Transferências ao Exterior"];
listaElementos << [nivelElemento:"3",elemento:"31900000000000",descricaoElemento:"Aplicações Diretas"];
listaElementos << [nivelElemento:"4",elemento:"31900100000000",descricaoElemento:"Aposentadorias do RPPS, Reserva Remunerada e Reformas dos Militares"];
listaElementos << [nivelElemento:"4",elemento:"31900300000000",descricaoElemento:"Pensões do RPPS e do Militar"];
listaElementos << [nivelElemento:"4",elemento:"31900400000000",descricaoElemento:"Contratação por Tempo Determinado"];
listaElementos << [nivelElemento:"4",elemento:"31900500000000",descricaoElemento:"Outros Benefícios Previdenciários do Servidor ou do Militar"];
listaElementos << [nivelElemento:"4",elemento:"31900700000000",descricaoElemento:"Contribuição a Entidades Fechadas de Previdência"];
listaElementos << [nivelElemento:"4",elemento:"31900800000000",descricaoElemento:"Outros Benefícios Assistenciais do Servidor ou do Militar"];
listaElementos << [nivelElemento:"4",elemento:"31901100000000",descricaoElemento:"Vencimentos e Vantagens Fixas - Pessoal Civil"];
listaElementos << [nivelElemento:"4",elemento:"31901200000000",descricaoElemento:"Vencimentos e Vantagens Fixas - Pessoal Militar"];
listaElementos << [nivelElemento:"4",elemento:"31901300000000",descricaoElemento:"Obrigações Patronais"];
listaElementos << [nivelElemento:"5",elemento:"31901301000000",descricaoElemento:"FGTS"];
listaElementos << [nivelElemento:"5",elemento:"31901302000000",descricaoElemento:"Contribuições Previdenciárias - INSS"];
listaElementos << [nivelElemento:"5",elemento:"31901308000000",descricaoElemento:"Plano de Seg. Soc. do Servidor - Pessoal Ativo"];
listaElementos << [nivelElemento:"5",elemento:"31901399000000",descricaoElemento:"Outras Obrigações Patronais"];
listaElementos << [nivelElemento:"4",elemento:"31901600000000",descricaoElemento:"Outras Despesas Variáveis - Pessoal Civil"];
listaElementos << [nivelElemento:"4",elemento:"31901700000000",descricaoElemento:"Outras Despesas Variáveis - Pessoal Militar"];
listaElementos << [nivelElemento:"4",elemento:"31906700000000",descricaoElemento:"Depósitos Compulsórios"];
listaElementos << [nivelElemento:"4",elemento:"31909100000000",descricaoElemento:"Sentenças Judiciais"];
listaElementos << [nivelElemento:"4",elemento:"31909200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
listaElementos << [nivelElemento:"4",elemento:"31909400000000",descricaoElemento:"Indenizações e Restituições Trabalhistas"];
listaElementos << [nivelElemento:"4",elemento:"31909600000000",descricaoElemento:"Ressarcimento de Despesas de Pessoal Requisitado"];
listaElementos << [nivelElemento:"4",elemento:"31909900000000",descricaoElemento:"A Classificar"];
listaElementos << [nivelElemento:"3",elemento:"31910000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação entre Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social"];
listaElementos << [nivelElemento:"4",elemento:"31910400000000",descricaoElemento:"Contratação por Tempo Determinado"];
listaElementos << [nivelElemento:"4",elemento:"31911300000000",descricaoElemento:"Contribuições Patronais"];
listaElementos << [nivelElemento:"5",elemento:"31911303000000",descricaoElemento:"Contribuição Patronal para o RPPS - Intraorçamentária"];
listaElementos << [nivelElemento:"5",elemento:"31911399000000",descricaoElemento:"Outras Obrigações Patronais - Intraorçamentária"];
listaElementos << [nivelElemento:"4",elemento:"31919100000000",descricaoElemento:"Sentenças Judiciais"];
listaElementos << [nivelElemento:"4",elemento:"31919200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
listaElementos << [nivelElemento:"4",elemento:"31919400000000",descricaoElemento:"Indenizações e Restituições Trabalhistas"];
listaElementos << [nivelElemento:"4",elemento:"31919600000000",descricaoElemento:"Ressarcimento de Despesas de Pessoal Requisitado"];
listaElementos << [nivelElemento:"4",elemento:"31919900000000",descricaoElemento:"A Classificar"];
listaElementos << [nivelElemento:"3",elemento:"31950000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"31960000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"31990000000000",descricaoElemento:"A Definir"];
listaElementos << [nivelElemento:"4",elemento:"31999900000000",descricaoElemento:"A Classificar"];
listaElementos << [nivelElemento:"2",elemento:"32000000000000",descricaoElemento:"Juros e Encargos da Dívida"];
listaElementos << [nivelElemento:"3",elemento:"32710000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio"];
listaElementos << [nivelElemento:"3",elemento:"32730000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar nº 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"32740000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que trata o art. 25 da Lei Complementar nº 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"32900000000000",descricaoElemento:"Aplicações Diretas"];
listaElementos << [nivelElemento:"4",elemento:"32902100000000",descricaoElemento:"Juros sobre a Dívida por Contrato"];
listaElementos << [nivelElemento:"4",elemento:"32902200000000",descricaoElemento:"Outros Encargos sobre a Dívida por Contrato"];
listaElementos << [nivelElemento:"4",elemento:"32902300000000",descricaoElemento:"Juros, Deságios e Descontos da Dívida Mobiliária"];
listaElementos << [nivelElemento:"4",elemento:"32902400000000",descricaoElemento:"Outros Encargos sobre a Dívida Mobiliária"];
listaElementos << [nivelElemento:"4",elemento:"32902500000000",descricaoElemento:"Encargos sobre Operações de Crédito por Antecipação da Receita"];
listaElementos << [nivelElemento:"4",elemento:"32909100000000",descricaoElemento:"Sentenças Judiciais"];
listaElementos << [nivelElemento:"4",elemento:"32909200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
listaElementos << [nivelElemento:"4",elemento:"32909300000000",descricaoElemento:"Indenizações e Restituições"];
listaElementos << [nivelElemento:"4",elemento:"32909900000000",descricaoElemento:"A Classificar"];
listaElementos << [nivelElemento:"3",elemento:"32950000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"32960000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"32990000000000",descricaoElemento:"A Definir"];
listaElementos << [nivelElemento:"2",elemento:"33000000000000",descricaoElemento:"Outras Despesas Correntes"];
listaElementos << [nivelElemento:"3",elemento:"33200000000000",descricaoElemento:"Transferências à União"];
listaElementos << [nivelElemento:"3",elemento:"33220000000000",descricaoElemento:"Execução Orçamentária Delegada à União"];
listaElementos << [nivelElemento:"3",elemento:"33300000000000",descricaoElemento:"Transferências a Estados e ao Distrito Federal"];
listaElementos << [nivelElemento:"4",elemento:"33304100000000",descricaoElemento:"Contribuições"];
listaElementos << [nivelElemento:"4",elemento:"33308100000000",descricaoElemento:"Distribuição Constitucional ou Legal de Receitas"];
listaElementos << [nivelElemento:"4",elemento:"33309900000000",descricaoElemento:"A Classificar"];
listaElementos << [nivelElemento:"3",elemento:"33310000000000",descricaoElemento:"Transferências a Estados e ao Distrito Federal - Fundo a Fundo"];
listaElementos << [nivelElemento:"3",elemento:"33320000000000",descricaoElemento:"Execução Orçamentária Delegada a Estados e ao Distrito Federal"];
listaElementos << [nivelElemento:"3",elemento:"33350000000000",descricaoElemento:"Transferências Fundo a Fundo aos Estados e ao Distrito Federal à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"33360000000000",descricaoElemento:"Transferências Fundo a Fundo aos Estados e ao Distrito Federal à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"33400000000000",descricaoElemento:"Transferências a Municípios"];
listaElementos << [nivelElemento:"4",elemento:"33404100000000",descricaoElemento:"Contribuições"];
listaElementos << [nivelElemento:"4",elemento:"33408100000000",descricaoElemento:"Distribuição Constitucional ou Legal de Receitas"];
listaElementos << [nivelElemento:"4",elemento:"33409900000000",descricaoElemento:"A Classificar"];
listaElementos << [nivelElemento:"3",elemento:"33410000000000",descricaoElemento:"Transferências a Municípios - Fundo a Fundo"];
listaElementos << [nivelElemento:"3",elemento:"33420000000000",descricaoElemento:"Execução Orçamentária Delegada a Municípios"];
listaElementos << [nivelElemento:"3",elemento:"33450000000000",descricaoElemento:"Transferências Fundo a Fundo aos Municípios à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"33460000000000",descricaoElemento:"Transferências Fundo a Fundo aos Municípios à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"33500000000000",descricaoElemento:"Transferências a Instituições Privadas sem Fins Lucrativos"];
listaElementos << [nivelElemento:"3",elemento:"33600000000000",descricaoElemento:"Transferências a Instituições Privadas com Fins Lucrativos"];
listaElementos << [nivelElemento:"3",elemento:"33670000000000",descricaoElemento:"Execução de Contrato de Parceria Público-Privada - PPP"];
listaElementos << [nivelElemento:"3",elemento:"33700000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais"];
listaElementos << [nivelElemento:"3",elemento:"33710000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio"];
listaElementos << [nivelElemento:"3",elemento:"33720000000000",descricaoElemento:"Execução Orçamentária Delegada a Consórcios Públicos"];
listaElementos << [nivelElemento:"3",elemento:"33730000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"33740000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"33750000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"33760000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"33800000000000",descricaoElemento:"Transferências ao Exterior"];
listaElementos << [nivelElemento:"3",elemento:"33900000000000",descricaoElemento:"Aplicações Diretas"];
listaElementos << [nivelElemento:"4",elemento:"33900400000000",descricaoElemento:"Contratação por Tempo Determinado"];
listaElementos << [nivelElemento:"4",elemento:"33900600000000",descricaoElemento:"Benefício Mensal ao Deficiente e ao Idoso"];
listaElementos << [nivelElemento:"4",elemento:"33900800000000",descricaoElemento:"Outros Benefícios Assistenciais do servidor e do militar"];
listaElementos << [nivelElemento:"4",elemento:"33901000000000",descricaoElemento:"Seguro Desemprego e Abono Salarial"];
listaElementos << [nivelElemento:"4",elemento:"33901400000000",descricaoElemento:"Diárias - Civil"];
listaElementos << [nivelElemento:"4",elemento:"33901500000000",descricaoElemento:"Diárias - Militar"];
listaElementos << [nivelElemento:"4",elemento:"33901800000000",descricaoElemento:"Auxílio Financeiro a Estudantes"];
listaElementos << [nivelElemento:"4",elemento:"33901900000000",descricaoElemento:"Auxílio-Fardamento"];
listaElementos << [nivelElemento:"4",elemento:"33902000000000",descricaoElemento:"Auxílio Financeiro a Pesquisadores"];
listaElementos << [nivelElemento:"4",elemento:"33902600000000",descricaoElemento:"Obrigações Decorrentes de Política Monetária"];
listaElementos << [nivelElemento:"4",elemento:"33902700000000",descricaoElemento:"Encargos pela Honra de Avais, Garantias, Seguros e Similares"];
listaElementos << [nivelElemento:"4",elemento:"33902800000000",descricaoElemento:"Remuneração de Cotas de Fundos Autárquicos"];
listaElementos << [nivelElemento:"4",elemento:"33902900000000",descricaoElemento:"Distribuição de Resultado de Empresas Estatais Dependentes"];
listaElementos << [nivelElemento:"4",elemento:"33903000000000",descricaoElemento:"Material de Consumo"];
listaElementos << [nivelElemento:"4",elemento:"33903100000000",descricaoElemento:"Premiações Culturais, Artísticas, Científicas, Desportivas e Outras"];
listaElementos << [nivelElemento:"4",elemento:"33903200000000",descricaoElemento:"Material, Bem ou Serviço para Distribuição Gratuita"];
listaElementos << [nivelElemento:"4",elemento:"33903300000000",descricaoElemento:"Passagens e Despesas com Locomoção"];
listaElementos << [nivelElemento:"4",elemento:"33903400000000",descricaoElemento:"Outras Despesas de Pessoal decorrentes de Contratos de Terceirização"];
listaElementos << [nivelElemento:"4",elemento:"33903500000000",descricaoElemento:"Serviços de Consultoria"];
listaElementos << [nivelElemento:"4",elemento:"33903600000000",descricaoElemento:"Outros Serviços de Terceiros - Pessoa Física"];
listaElementos << [nivelElemento:"4",elemento:"33903700000000",descricaoElemento:"Locação de Mão-de-Obra"];
listaElementos << [nivelElemento:"4",elemento:"33903800000000",descricaoElemento:"Arrendamento Mercantil"];
listaElementos << [nivelElemento:"4",elemento:"33903900000000",descricaoElemento:"Outros Serviços de Terceiros - Pessoa Jurídica"];
listaElementos << [nivelElemento:"4",elemento:"33904000000000",descricaoElemento:"Serviços de Tecnologia da Informação e Comunicação (TIC) - Pessoa Jurídica"];
listaElementos << [nivelElemento:"4",elemento:"33904100000000",descricaoElemento:"Contribuições"];
listaElementos << [nivelElemento:"4",elemento:"33904300000000",descricaoElemento:"Subvenções Sociais"];
listaElementos << [nivelElemento:"4",elemento:"33904500000000",descricaoElemento:"Subvenções Econômicas"];
listaElementos << [nivelElemento:"4",elemento:"33904600000000",descricaoElemento:"Auxílio-Alimentação"];
listaElementos << [nivelElemento:"4",elemento:"33904700000000",descricaoElemento:"Obrigações Tributárias e Contributivas"];
listaElementos << [nivelElemento:"4",elemento:"33904800000000",descricaoElemento:"Outros Auxílios Financeiros a Pessoas Físicas"];
listaElementos << [nivelElemento:"4",elemento:"33904900000000",descricaoElemento:"Auxílio-Transporte"];
listaElementos << [nivelElemento:"4",elemento:"33905300000000",descricaoElemento:"Aposentadorias do RGPS - Área Rural"];
listaElementos << [nivelElemento:"4",elemento:"33905400000000",descricaoElemento:"Aposentadorias do RGPS - Área Urbana"];
listaElementos << [nivelElemento:"4",elemento:"33905500000000",descricaoElemento:"Pensões do RGPS - Área Rural"];
listaElementos << [nivelElemento:"4",elemento:"33905600000000",descricaoElemento:"Pensões do RGPS - Área Urbana"];
listaElementos << [nivelElemento:"4",elemento:"33905700000000",descricaoElemento:"Outros Benefícios do RGPS - Área Rural"];
listaElementos << [nivelElemento:"4",elemento:"33905800000000",descricaoElemento:"Outros Benefícios do RGPS - Área Urbana"];
listaElementos << [nivelElemento:"4",elemento:"33905900000000",descricaoElemento:"Pensões Especiais"];
listaElementos << [nivelElemento:"4",elemento:"33906700000000",descricaoElemento:"Depósitos Compulsórios"];
listaElementos << [nivelElemento:"4",elemento:"33908100000000",descricaoElemento:"Distribuição Constitucional ou Legal de Receitas"];
listaElementos << [nivelElemento:"4",elemento:"33908300000000",descricaoElemento:"Despesas Decorrentes de Contrato de PPP, Exceto Subvenções Econômicas e Aporte"];
listaElementos << [nivelElemento:"4",elemento:"33909100000000",descricaoElemento:"Sentenças Judiciais"];
listaElementos << [nivelElemento:"4",elemento:"33909200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
listaElementos << [nivelElemento:"4",elemento:"33909300000000",descricaoElemento:"Indenizações e Restituições"];
listaElementos << [nivelElemento:"4",elemento:"33909500000000",descricaoElemento:"Indenização pela Execução de Trabalhos de Campo"];
listaElementos << [nivelElemento:"4",elemento:"33909600000000",descricaoElemento:"Ressarcimento de Despesas de Pessoal Requisitado"];
listaElementos << [nivelElemento:"4",elemento:"33909800000000",descricaoElemento:"Compensações ao RGPS"];
listaElementos << [nivelElemento:"4",elemento:"33909900000000",descricaoElemento:"A Classificar"];
listaElementos << [nivelElemento:"3",elemento:"33910000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação entre Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social"];
listaElementos << [nivelElemento:"3",elemento:"33920000000000",descricaoElemento:"Aplicação Direta de Recursos Recebidos de Outros Entes da Federação Decorrentes de Delegação ou Descentralização"];
listaElementos << [nivelElemento:"3",elemento:"33930000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação de Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social com Consórcio Público do qual o Ente Participe"];
listaElementos << [nivelElemento:"3",elemento:"33940000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação de Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social com Consórcio Público do qual o Ente Não Participe"];
listaElementos << [nivelElemento:"3",elemento:"33950000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"33960000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"33990000000000",descricaoElemento:"A Definir"];
listaElementos << [nivelElemento:"1",elemento:"40000000000000",descricaoElemento:"Despesas de Capital"];
listaElementos << [nivelElemento:"2",elemento:"44000000000000",descricaoElemento:"Investimentos"];
listaElementos << [nivelElemento:"3",elemento:"44200000000000",descricaoElemento:"Transferências à União"];
listaElementos << [nivelElemento:"3",elemento:"44220000000000",descricaoElemento:"Execução Orçamentária Delegada à União"];
listaElementos << [nivelElemento:"3",elemento:"44300000000000",descricaoElemento:"Transferências a Estados e ao Distrito Federal"];
listaElementos << [nivelElemento:"3",elemento:"44310000000000",descricaoElemento:"Transferências a Estados e ao Distrito Federal - Fundo a Fundo"];
listaElementos << [nivelElemento:"3",elemento:"44320000000000",descricaoElemento:"Execução Orçamentária Delegada a Estados e ao Distrito Federal"];
listaElementos << [nivelElemento:"3",elemento:"44350000000000",descricaoElemento:"Transferências Fundo a Fundo aos Estados e ao Distrito Federal à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"44360000000000",descricaoElemento:"Transferências Fundo a Fundo aos Estados e ao Distrito Federal à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"44400000000000",descricaoElemento:"Transferências a Municípios"];
listaElementos << [nivelElemento:"3",elemento:"44410000000000",descricaoElemento:"Transferências a Municípios - Fundo a Fundo"];
listaElementos << [nivelElemento:"3",elemento:"44420000000000",descricaoElemento:"Execução Orçamentária Delegada a Municípios"];
listaElementos << [nivelElemento:"3",elemento:"44450000000000",descricaoElemento:"Transferências Fundo a Fundo aos Municípios à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"44460000000000",descricaoElemento:"Transferências Fundo a Fundo aos Municípios à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"44500000000000",descricaoElemento:"Transferências a Instituições Privadas sem Fins Lucrativos"];
listaElementos << [nivelElemento:"3",elemento:"44600000000000",descricaoElemento:"Transferências a Instituições Privadas com Fins Lucrativos"];
listaElementos << [nivelElemento:"3",elemento:"44700000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais"];
listaElementos << [nivelElemento:"3",elemento:"44710000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio"];
listaElementos << [nivelElemento:"3",elemento:"44720000000000",descricaoElemento:"Execução Orçamentária Delegada a Consórcios Públicos"];
listaElementos << [nivelElemento:"3",elemento:"44730000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"44740000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"44750000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"44760000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"44800000000000",descricaoElemento:"Transferências ao Exterior"];
listaElementos << [nivelElemento:"3",elemento:"44900000000000",descricaoElemento:"Aplicações Diretas"];
listaElementos << [nivelElemento:"4",elemento:"44904000000000",descricaoElemento:"Serviços de Tecnologia da Informação e Comunicação (TIC) - Pessoa Jurídica"];
listaElementos << [nivelElemento:"4",elemento:"44900400000000",descricaoElemento:"Contratação por Tempo Determinado"];
listaElementos << [nivelElemento:"4",elemento:"44901400000000",descricaoElemento:"Diárias - Civil"];
listaElementos << [nivelElemento:"4",elemento:"44901500000000",descricaoElemento:"Diárias - Militar"];
listaElementos << [nivelElemento:"4",elemento:"44901700000000",descricaoElemento:"Outras Despesas Variáveis - Pessoal Militar"];
listaElementos << [nivelElemento:"4",elemento:"44901800000000",descricaoElemento:"Auxílio Financeiro a Estudantes"];
listaElementos << [nivelElemento:"4",elemento:"44902000000000",descricaoElemento:"Auxílio Financeiro a Pesquisadores"];
listaElementos << [nivelElemento:"4",elemento:"44903000000000",descricaoElemento:"Material de Consumo"];
listaElementos << [nivelElemento:"4",elemento:"44903300000000",descricaoElemento:"Passagens e Despesas com Locomoção"];
listaElementos << [nivelElemento:"4",elemento:"44903500000000",descricaoElemento:"Serviços de Consultoria"];
listaElementos << [nivelElemento:"4",elemento:"44903600000000",descricaoElemento:"Outros Serviços de Terceiros - Pessoa Física"];
listaElementos << [nivelElemento:"4",elemento:"44903700000000",descricaoElemento:"Locação de Mão-de-Obra"];
listaElementos << [nivelElemento:"4",elemento:"44903900000000",descricaoElemento:"Outros Serviços de Terceiros - Pessoa Jurídica"];
listaElementos << [nivelElemento:"4",elemento:"44904700000000",descricaoElemento:"Obrigações Tributárias e Contributivas"];
listaElementos << [nivelElemento:"4",elemento:"44905100000000",descricaoElemento:"Obras e Instalações"];
listaElementos << [nivelElemento:"5",elemento:"44905191000000",descricaoElemento:"Obras em Andamento"];
listaElementos << [nivelElemento:"5",elemento:"44905199000000",descricaoElemento:"Demais Obras e Instalações"];
listaElementos << [nivelElemento:"4",elemento:"44905200000000",descricaoElemento:"Equipamentos e Material Permanente"];
listaElementos << [nivelElemento:"4",elemento:"44906100000000",descricaoElemento:"Aquisição de Imóveis"];
listaElementos << [nivelElemento:"4",elemento:"44909100000000",descricaoElemento:"Sentenças Judiciais"];
listaElementos << [nivelElemento:"4",elemento:"44909200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
listaElementos << [nivelElemento:"4",elemento:"44909300000000",descricaoElemento:"Indenizações e Restituições"];
listaElementos << [nivelElemento:"4",elemento:"44909500000000",descricaoElemento:"Indenização pela Execução de Trabalhos de Campo"];
listaElementos << [nivelElemento:"4",elemento:"44909900000000",descricaoElemento:"A Classificar"];
listaElementos << [nivelElemento:"3",elemento:"44910000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação entre Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social"];
listaElementos << [nivelElemento:"3",elemento:"44930000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação de Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social com Consórcio Público do qual o Ente Participe"];
listaElementos << [nivelElemento:"3",elemento:"44920000000000",descricaoElemento:"Aplicação Direta de Recursos de Outros Entes da Federação Decorrentes de Delegação ou Descentralização"];
listaElementos << [nivelElemento:"3",elemento:"44940000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação de Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social com Consórcio Público do qual o Ente Não Participe"];
listaElementos << [nivelElemento:"3",elemento:"44950000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"44960000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"44990000000000",descricaoElemento:"A Definir"];
listaElementos << [nivelElemento:"3",elemento:"45000000000000",descricaoElemento:"Inversões Financeiras"];
listaElementos << [nivelElemento:"3",elemento:"45200000000000",descricaoElemento:"Transferências à União"];
listaElementos << [nivelElemento:"3",elemento:"45300000000000",descricaoElemento:"Transferências a Estados e ao Distrito Federal"];
listaElementos << [nivelElemento:"3",elemento:"45310000000000",descricaoElemento:"Transferências a Estados e DF - Fundo a Fundo"];
listaElementos << [nivelElemento:"3",elemento:"45320000000000",descricaoElemento:"Execução Orçamentária Delegada a Estados e ao Distrito Federal"];
listaElementos << [nivelElemento:"3",elemento:"45400000000000",descricaoElemento:"Transferências a Municípios"];
listaElementos << [nivelElemento:"3",elemento:"45420000000000",descricaoElemento:"Execução Orçamentária Delegada a Municípios"];
listaElementos << [nivelElemento:"3",elemento:"45500000000000",descricaoElemento:"Transferências a Instituições Privadas sem Fins Lucrativos"];
listaElementos << [nivelElemento:"3",elemento:"45600000000000",descricaoElemento:"Transferências a Instituições Privadas com Fins Lucrativos"];
listaElementos << [nivelElemento:"3",elemento:"45670000000000",descricaoElemento:"Execução de Contrato de Parceria Público-Privada - PPP"];
listaElementos << [nivelElemento:"3",elemento:"45700000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais"];
listaElementos << [nivelElemento:"3",elemento:"45710000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio"];
listaElementos << [nivelElemento:"3",elemento:"45720000000000",descricaoElemento:"Execução Orçamentária Delegada a Consórcios Públicos"];
listaElementos << [nivelElemento:"3",elemento:"45730000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"45740000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"45800000000000",descricaoElemento:"Transferências ao Exterior"];
listaElementos << [nivelElemento:"3",elemento:"45900000000000",descricaoElemento:"Aplicações Diretas"];
listaElementos << [nivelElemento:"4",elemento:"45902700000000",descricaoElemento:"Encargos pela Honra de Avais, Garantias, Seguros e Similares"];
listaElementos << [nivelElemento:"4",elemento:"45906100000000",descricaoElemento:"Aquisição de Imóveis"];
listaElementos << [nivelElemento:"4",elemento:"45906200000000",descricaoElemento:"Aquisição de Produtos para Revenda"];
listaElementos << [nivelElemento:"4",elemento:"45906300000000",descricaoElemento:"Aquisição de Títulos de Crédito"];
listaElementos << [nivelElemento:"4",elemento:"45906400000000",descricaoElemento:"Aquisição de Títulos Representativos de Capital já Integralizado"];
listaElementos << [nivelElemento:"4",elemento:"45906500000000",descricaoElemento:"Constituição ou Aumento de Capital de Empresas"];
listaElementos << [nivelElemento:"4",elemento:"45906600000000",descricaoElemento:"Concessão de Empréstimos e Financiamentos"];
listaElementos << [nivelElemento:"4",elemento:"45906700000000",descricaoElemento:"Depósitos Compulsórios"];
listaElementos << [nivelElemento:"4",elemento:"45908200000000",descricaoElemento:"Aporte de Recursos pelo Parceiro Público em Favor do Parceiro Privado Decorrente de Contrato de PPP"];
listaElementos << [nivelElemento:"4",elemento:"45908300000000",descricaoElemento:"Despesas Decorrentes de Contrato de PPP, exceto Subvenções Econômicas e Aporte"];
listaElementos << [nivelElemento:"4",elemento:"45908400000000",descricaoElemento:"Despesas Decorrentes da Participação em Fundos, Organismos ou Entidades Assemelhadas, Nacionais e Internacionais"];
listaElementos << [nivelElemento:"4",elemento:"45909100000000",descricaoElemento:"Sentenças Judiciais"];
listaElementos << [nivelElemento:"4",elemento:"45909200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
listaElementos << [nivelElemento:"4",elemento:"45909300000000",descricaoElemento:"Indenizações e Restituições"];
listaElementos << [nivelElemento:"4",elemento:"45909900000000",descricaoElemento:"A Classificar"];
listaElementos << [nivelElemento:"3",elemento:"45910000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação entre Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social"];
listaElementos << [nivelElemento:"3",elemento:"45950000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"45960000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"45990000000000",descricaoElemento:"A Definir"];
listaElementos << [nivelElemento:"3",elemento:"46000000000000",descricaoElemento:"Amortização da Dívida"];
listaElementos << [nivelElemento:"3",elemento:"46710000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio"];
listaElementos << [nivelElemento:"3",elemento:"46730000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar nº 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"46740000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que trata o art. 25 da Lei Complementar nº 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"46900000000000",descricaoElemento:"Aplicações Diretas"];
listaElementos << [nivelElemento:"4",elemento:"46902600000000",descricaoElemento:"Obrigações Decorrentes de Política Monetária"];
listaElementos << [nivelElemento:"4",elemento:"46907100000000",descricaoElemento:"Principal da Dívida Contratual Resgatado"];
listaElementos << [nivelElemento:"4",elemento:"46907200000000",descricaoElemento:"Principal da Dívida Mobiliária Resgatado"];
listaElementos << [nivelElemento:"4",elemento:"46907300000000",descricaoElemento:"Correção Monetária ou Cambial da Dívida Contratual Resgatada"];
listaElementos << [nivelElemento:"4",elemento:"46907400000000",descricaoElemento:"Correção Monetária ou Cambial da Dívida Mobiliária Resgatada"];
listaElementos << [nivelElemento:"4",elemento:"46907500000000",descricaoElemento:"Correção Monetária da Dívida de Operações de Crédito por Antecipação da Receita"];
listaElementos << [nivelElemento:"4",elemento:"46907600000000",descricaoElemento:"Principal Corrigido da Dívida Mobiliária Refinanciado"];
listaElementos << [nivelElemento:"4",elemento:"46907700000000",descricaoElemento:"Principal Corrigido da Dívida Contratual Refinanciado"];
listaElementos << [nivelElemento:"4",elemento:"46909100000000",descricaoElemento:"Sentenças Judiciais"];
listaElementos << [nivelElemento:"4",elemento:"46909200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
listaElementos << [nivelElemento:"4",elemento:"46909300000000",descricaoElemento:"Indenizações e Restituições"];
listaElementos << [nivelElemento:"4",elemento:"46909900000000",descricaoElemento:"A Classificar"];
listaElementos << [nivelElemento:"3",elemento:"46960000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que trata oart. 25 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"46950000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
listaElementos << [nivelElemento:"3",elemento:"46990000000000",descricaoElemento:"A Definir"];
listaElementos << [nivelElemento:"1",elemento:"99900000000000",descricaoElemento:"   Reserva de Contigência"];
listaElementos << [nivelElemento:"1",elemento:"77900000000000",descricaoElemento:"   Reserva do RPPS"];

mapaRestosPagar = [:]
listaElementosHistoricos = []; 
//Percorre a lista de Elementos setando valor 0,00
percorrer(listaElementos){ listaelementos ->
  
  chaveMapa = [
    chave: "$listaelementos.elemento"
  ];
  

  se(!mapaRestosPagar[chaveMapa]){
    mapaRestosPagar[chaveMapa] = [
      numeroElemento: listaelementos.elemento,
      descricaoElemento: listaelementos.descricaoElemento,
      nivelElemento: listaelementos.nivelElemento,
      inscritosEmExerciciosAnterioresNP: 0.0,
      inscritosEm31DezembroNP: 0.0,
      liquidadosNP: 0.0,
      pagosNP: 0.0,
      canceladosNP: 0.0,
      inscritosEmExerciciosAnterioresP: 0.0,
      inscritosEm31DezembroP: 0.0,
      pagosP: 0.0,
      canceladosP: 0.0, 
     ];  
  }
    }

  /* mapaRestosPagar.each{ a, b ->
   imprimir a;
   imprimir b;

   }                */

                   
// PERCORRER FONTE DE DADOS DE EMPENHOS PARA BUSCAR OS RESTOS A PAGAR DO EXERCICIO
camposEmpenho  = "exercicio.ano,entidade.id,entidade.nome,tipoRegistro,dataMovimentacao,";
camposEmpenho += "empenho.despesa.natureza.numero,empenho.numeroCadastro.numero,"
camposEmpenho += "empenho.exercicio.ano, anoOrigemRestosPagar,valorInscritoRestosPagarNaoProcessados,valorInscritoRestosPagarNaoProcessadosEmLiquidacao,valorInscritoRestosPagarProcessados,";
camposEmpenho += "valorCanceladoRestosPagarNaoProcessados,valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,valorCanceladoRestosPagarProcessados,valorPagoRestosPagarNaoProcessados,";
camposEmpenho += "valorPagoAnuladoRestosPagarNaoProcessados,valorPagoRestosPagarProcessados,valorPagoAnuladoRestosPagarProcessados,";
camposEmpenho +="empenho.natureza(descricao,numero,nivel), empenho.natureza.naturezaDespesaPai(descricao,numero,nivel), empenho.natureza.naturezaDespesaPai.naturezaDespesaPai(descricao,numero,nivel),";
camposEmpenho +="empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai(descricao,numero,nivel),";
camposEmpenho += "empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai(descricao,numero,nivel),";
camposEmpenho += "empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai(descricao,numero,nivel),";
camposEmpenho += "empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai(descricao,numero,nivel),empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai(descricao,numero,nivel),";
camposEmpenho += "empenho.natureza.naturezaDespesaPai.naturezaDespesaPai(descricao,numero,nivel),empenho.natureza.naturezaDespesaPai(descricao,numero,nivel),empenho.natureza(descricao,numero,nivel)";

dataCriterioInicial = "$p_exercicio-01-01"; //Datas.data("$p_exercicio",1,1).formatar("yyyy-MM-dd");
dataCriterioFinal = "$p_exercicio-12-31";//Datas.data("$p_exercicio",12,31).formatar("yyyy-MM-dd");

criterioEmpenho = "tipoRegistro = 'RESTO' and exercicio.ano = $p_exercicio and dataMovimentacao >= $dataCriterioInicial and dataMovimentacao <= $dataCriterioFinal";

se(p_entidadeId){
 p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 
 criterioEmpenho += " and entidade.id in ($p_entidadeId)";
}

ordenacaoEmpenho ="naturezaDespesa.numero asc";


empenhosRestos = Dados
.contabilidade
.v1
.movimentacaoContabilEmpenho
.busca(campos: camposEmpenho ,
       criterio: criterioEmpenho,
       ordenacao: ordenacaoEmpenho);

percorrer(empenhosRestos){restoPagar -> 
   inscritosEmExerciciosAnterioresNP= 0.0;
   inscritosEm31DezembroNP= 0.0;
   liquidadosNP= 0.0;
   pagosNP= 0.0;
   canceladosNP= 0.0;
   inscritosEmExerciciosAnterioresP= 0.0;
   inscritosEm31DezembroP= 0.0;
   pagosP= 0.0;
   canceladosP= 0.0;
   totalinscritosEm31DezembroNP=0.0;


  //imprimir restoPagar;
  entidadeId = restoPagar.entidade.id;
  numeroEmpenho = restoPagar.empenho.numeroCadastro.numero;
  nivelAnalitico = restoPagar.empenho.natureza.nivel;
  numeroNaturezaAnalitica = restoPagar.empenho.natureza.numero;
  
// Restos NÃO Processados Inscritos em Exercício Anterior
se(restoPagar.anoOrigemRestosPagar < (restoPagar.exercicio.ano - 1)){
inscritosEmExerciciosAnterioresNP = (Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados,2) + Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2));
}
  
// Restos NÃO Processados Inscritos em 31 Dezembro
se(restoPagar.anoOrigemRestosPagar == (restoPagar.exercicio.ano - 1)){
inscritosEm31DezembroNP = (Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados,2) + Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2));
}
  
// Restos NÃO Processados Liquidados
liquidadosNP = (Numeros.arredonda(restoPagar.valorLiquidadoBruto,2) - Numeros.arredonda(restoPagar.valorLiquidadoAnulado,2));
  
// Restos NÃO Processados Pagos
pagosNP = (Numeros.arredonda(restoPagar.valorPagoRestosPagarNaoProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarNaoProcessados,2));  

// Restos NÃO Processados Cancelados  
canceladosNP = (Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados,2) + Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2));  
  
// Restos PROCESSADOS Inscritos em Exercício Anterior
se(restoPagar.anoOrigemRestosPagar < (restoPagar.exercicio.ano - 1)){
inscritosEmExerciciosAnterioresP = Numeros.arredonda(restoPagar.valorInscritoRestosPagarProcessados,2);
} 

// Restos PROCESSADOS Inscritos em 31 Dezembro  
se(restoPagar.anoOrigemRestosPagar == (restoPagar.exercicio.ano - 1)){
inscritosEm31DezembroP =  Numeros.arredonda(restoPagar.valorInscritoRestosPagarProcessados,2);
}
 
// Restos CANCELADO Inscritos em 31 Dezembro    
canceladosP = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarProcessados,2);

// Restos NÃO Processados Pagos  
pagosP = (Numeros.arredonda(restoPagar.valorPagoRestosPagarProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarProcessados,2));
 
percorrer(de: 1, ate: (nivelAnalitico)) { i ->

  se(nivelAnalitico == 8){
    se(i == 1) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }    
    se(i == 2) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }    
    se(i == 3) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual =  restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }    
    se(i == 4) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual =  restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   
    se(i == 5) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   
    se(i == 6) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   
    se(i == 7) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }
    se(i == 8) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }
  }

  se(nivelAnalitico == 7){
    se(i == 1) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }    
    se(i == 2) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }    
    se(i == 3) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   
    se(i == 4) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   
    se(i == 5) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   
    se(i == 6) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }
    se(i == 7) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }
  }

  se(nivelAnalitico == 6){
    se(i == 1) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
       numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
       descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
       listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }    
    se(i == 2) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   
    se(i == 3) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   
    se(i == 4) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   
    se(i == 5) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }
    se(i == 6) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }
  }

  se(nivelAnalitico == 5){
    se(i == 1) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }  
    se(i == 2) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   
    se(i == 3) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   

    se(i == 4) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }

    se(i == 5) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }
  }

  se(nivelAnalitico == 4){
    se(i == 1) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   
    se(i == 2) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   

    se(i == 3) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }

    se(i == 4) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }
  }

  se(nivelAnalitico == 3){
    se(i == 1) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }   
    se(i == 2) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }
    se(i == 3) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }
  }
  
  se(nivelAnalitico == 2){
    se(i == 1) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.naturezaDespesaPai.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }
    se(i == 2) {
      nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.nivel;
      numlNaturezaDespesaAtual = restoPagar.empenho.natureza.numero;
      descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.descricao;
      listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
    }
  }
  
  se(nivelAnalitico == 1){
    nivelNaturezaDespesaAtual = restoPagar.empenho.natureza.nivel;
    numlNaturezaDespesaAtual = restoPagar.empenho.natureza.numero;
    descricaolNaturezaDespesaAtual = restoPagar.empenho.natureza.descricao;
    listaElementosHistoricos << [natureza:numlNaturezaDespesaAtual,nivel: nivelNaturezaDespesaAtual ];
  }


/*ALIMENTANDO O MAPA*/ 
  chaveRestos = [
  chave: "$numlNaturezaDespesaAtual"]
  
    se(mapaRestosPagar[chaveRestos]){
   mapaRestosPagar[chaveRestos] << [
    inscritosEmExerciciosAnterioresNP: mapaRestosPagar[chaveRestos].inscritosEmExerciciosAnterioresNP + inscritosEmExerciciosAnterioresNP,
    inscritosEm31DezembroNP: mapaRestosPagar[chaveRestos].inscritosEm31DezembroNP + inscritosEm31DezembroNP,
    liquidadosNP: mapaRestosPagar[chaveRestos].liquidadosNP + liquidadosNP,
    pagosNP: mapaRestosPagar[chaveRestos].pagosNP + pagosNP,
    canceladosNP: mapaRestosPagar[chaveRestos].canceladosNP + canceladosNP,
    inscritosEmExerciciosAnterioresP: mapaRestosPagar[chaveRestos].inscritosEmExerciciosAnterioresP + inscritosEmExerciciosAnterioresP,
    inscritosEm31DezembroP: mapaRestosPagar[chaveRestos].inscritosEm31DezembroP + inscritosEm31DezembroP,
    pagosP: mapaRestosPagar[chaveRestos].pagosP + pagosP,
    canceladosP: mapaRestosPagar[chaveRestos].canceladosP + canceladosP
      ]
    }senao{
        se(nivelNaturezaDespesaAtual == 8 ){ naturezaAux = numlNaturezaDespesaAtual.subTexto(0,12) + "99" }
        se(nivelNaturezaDespesaAtual == 7 ){ naturezaAux = numlNaturezaDespesaAtual.subTexto(0,10) + "9900" }
        se(nivelNaturezaDespesaAtual == 6 ){ naturezaAux = numlNaturezaDespesaAtual.subTexto(0,8)  + "990000" }
        se(nivelNaturezaDespesaAtual == 5 ){ naturezaAux = numlNaturezaDespesaAtual.subTexto(0,6)  + "99000000" }
        se(nivelNaturezaDespesaAtual == 4 ){ naturezaAux = numlNaturezaDespesaAtual.subTexto(0,4)  + "9900000000" }
        se(nivelNaturezaDespesaAtual == 3 ){ naturezaAux = numlNaturezaDespesaAtual.subTexto(0,2)  + "990000000000" }
        se(nivelNaturezaDespesaAtual == 2 ){ naturezaAux = numlNaturezaDespesaAtual.subTexto(0,12) + "99000000000000" }
                
        chaveRestos = [chave: "$naturezaAux"];        
        // ALIMENTA O MAPA PARA AS NATUREZAS A CLASSIFICAR NO SICONFI
        se(mapaRestosPagar[chaveRestos]){
          mapaRestosPagar[chaveRestos] << [
            inscritosEmExerciciosAnterioresNP: mapaRestosPagar[chaveRestos].inscritosEmExerciciosAnterioresNP + inscritosEmExerciciosAnterioresNP,
            inscritosEm31DezembroNP: mapaRestosPagar[chaveRestos].inscritosEm31DezembroNP + inscritosEm31DezembroNP,
            liquidadosNP: mapaRestosPagar[chaveRestos].liquidadosNP + liquidadosNP,
            pagosNP: mapaRestosPagar[chaveRestos].pagosNP + pagosNP,
            canceladosNP: mapaRestosPagar[chaveRestos].canceladosNP + canceladosNP,
            inscritosEmExerciciosAnterioresP: mapaRestosPagar[chaveRestos].inscritosEmExerciciosAnterioresP + inscritosEmExerciciosAnterioresP,
            inscritosEm31DezembroP: mapaRestosPagar[chaveRestos].inscritosEm31DezembroP + inscritosEm31DezembroP,
            pagosP: mapaRestosPagar[chaveRestos].pagosP + pagosP,
            canceladosP: mapaRestosPagar[chaveRestos].canceladosP + canceladosP
          ]
        }
                
      }/*senao{
          // caso precise de outro tipo de condição quando nivel da natureza atual diferente do nivel do empenho
          imprimir "existem existem situações diferentes para $numlNaturezaDespesaAtual"
      } */  
    }
 }
   
  mapaRestosPagar.each{a, b ->
   
  fonte.inserirLinha([
    entidadeId: b.entidadeId,
    numeroElemento: b.numeroElemento,
    descricaoElemento: b.descricaoElemento,
    nivelElemento: b.nivelElemento,
    inscritosEmExerciciosAnterioresNP: b.inscritosEmExerciciosAnterioresNP,
    inscritosEm31DezembroNP: b.inscritosEm31DezembroNP,
    liquidadosNP: b.liquidadosNP,
    pagosNP: b.pagosNP,
    canceladosNP: b.canceladosNP,
    inscritosEmExerciciosAnterioresP: b.inscritosEmExerciciosAnterioresP,
    inscritosEm31DezembroP: b.inscritosEm31DezembroP,
    pagosP: b.pagosP,
    canceladosP: b.canceladosP,
    quebra: "1",
    siaficIdentificacao: siaficIdentificacao,
	listaAssinaturas: listaAssinaturas 
   ]);
}

retornar fonte;
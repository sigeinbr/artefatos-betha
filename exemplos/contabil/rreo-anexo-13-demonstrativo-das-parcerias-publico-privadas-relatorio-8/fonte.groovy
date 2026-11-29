utilitarios = importar "utilitarios_contabil_cloud";
componenteAN13 = importar "componente_rreo_anexo13_2026";


esquema = [
  exercicio: Esquema.caracter,
  periodo: Esquema.caracter,
  numeroperiodo: Esquema.caracter,
  emissao: Esquema.caracter,
  periodoEmissao: Esquema.caracter,
  periodoEmissaoAux: Esquema.caracter,

  //? DO ENTE FEDERADO, EXCETO ESTATAIS NÃO DEPENDENTES (I)
  totalEnteFederadoDespesaAnoAnt: Esquema.numero,
  totalEnteFederadoDespesaAno: Esquema.numero,
  totalEnteFederadoDespesaAno1: Esquema.numero,
  totalEnteFederadoDespesaAno2: Esquema.numero,
  totalEnteFederadoDespesaAno3: Esquema.numero,
  totalEnteFederadoDespesaAno4: Esquema.numero,
  totalEnteFederadoDespesaAno5: Esquema.numero,
  totalEnteFederadoDespesaAno6: Esquema.numero,
  totalEnteFederadoDespesaAno7: Esquema.numero,
  totalEnteFederadoDespesaAno8: Esquema.numero,
  totalEnteFederadoDespesaAno9: Esquema.numero,

  //* Contratadas (I.1)
  somaContratadasEnteDespesaAnoAnt: Esquema.numero,
  somaContratadasEnteDespesaAno: Esquema.numero,
  somaContratadasEnteDespesaAno1: Esquema.numero,
  somaContratadasEnteDespesaAno2: Esquema.numero,
  somaContratadasEnteDespesaAno3: Esquema.numero,
  somaContratadasEnteDespesaAno4: Esquema.numero,
  somaContratadasEnteDespesaAno5: Esquema.numero,
  somaContratadasEnteDespesaAno6: Esquema.numero,
  somaContratadasEnteDespesaAno7: Esquema.numero,
  somaContratadasEnteDespesaAno8: Esquema.numero,
  somaContratadasEnteDespesaAno9: Esquema.numero,

  //* A contratar (I.2)
  somaAContratarEnteDespesaAnoAnt: Esquema.numero,
  somaAContratarEnteDespesaAno: Esquema.numero,
  somaAContratarEnteDespesaAno1: Esquema.numero,
  somaAContratarEnteDespesaAno2: Esquema.numero,
  somaAContratarEnteDespesaAno3: Esquema.numero,
  somaAContratarEnteDespesaAno4: Esquema.numero,
  somaAContratarEnteDespesaAno5: Esquema.numero,
  somaAContratarEnteDespesaAno6: Esquema.numero,
  somaAContratarEnteDespesaAno7: Esquema.numero,
  somaAContratarEnteDespesaAno8: Esquema.numero,
  somaAContratarEnteDespesaAno9: Esquema.numero,

  //? DAS ESTATAIS NÃO-DEPENDENTES (II)
  totalEstataisDespesaAnoAnt: Esquema.numero,
  totalEstataisDespesaAno: Esquema.numero,
  totalEstataisDespesaAno1: Esquema.numero,
  totalEstataisDespesaAno2: Esquema.numero,
  totalEstataisDespesaAno3: Esquema.numero,
  totalEstataisDespesaAno4: Esquema.numero,
  totalEstataisDespesaAno5: Esquema.numero,
  totalEstataisDespesaAno6: Esquema.numero,
  totalEstataisDespesaAno7: Esquema.numero,
  totalEstataisDespesaAno8: Esquema.numero,
  totalEstataisDespesaAno9: Esquema.numero,

  //* Contratadas (I.1)
  somaContratadasEstataisDespesaAnoAnt: Esquema.numero,
  somaContratadasEstataisDespesaAno: Esquema.numero,
  somaContratadasEstataisDespesaAno1: Esquema.numero,
  somaContratadasEstataisDespesaAno2: Esquema.numero,
  somaContratadasEstataisDespesaAno3: Esquema.numero,
  somaContratadasEstataisDespesaAno4: Esquema.numero,
  somaContratadasEstataisDespesaAno5: Esquema.numero,
  somaContratadasEstataisDespesaAno6: Esquema.numero,
  somaContratadasEstataisDespesaAno7: Esquema.numero,
  somaContratadasEstataisDespesaAno8: Esquema.numero,
  somaContratadasEstataisDespesaAno9: Esquema.numero,

  //* A contratar (I.2)
  somaAContratarEstataisDespesaAnoAnt: Esquema.numero,
  somaAContratarEstataisDespesaAno: Esquema.numero,
  somaAContratarEstataisDespesaAno1: Esquema.numero,
  somaAContratarEstataisDespesaAno2: Esquema.numero,
  somaAContratarEstataisDespesaAno3: Esquema.numero,
  somaAContratarEstataisDespesaAno4: Esquema.numero,
  somaAContratarEstataisDespesaAno5: Esquema.numero,
  somaAContratarEstataisDespesaAno6: Esquema.numero,
  somaAContratarEstataisDespesaAno7: Esquema.numero,
  somaAContratarEstataisDespesaAno8: Esquema.numero,
  somaAContratarEstataisDespesaAno9: Esquema.numero,

  listImpactoContratacoes: Esquema.objeto([ totalAtivos: Esquema.numero,
                                            totalAtivosAnt: Esquema.numero,
                                            ativosConstituidosSPE: Esquema.numero,
                                            ativosConstituidosSPEAnt: Esquema.numero,

                                            totalPassivos: Esquema.numero,
                                            totalPassivosAnt: Esquema.numero,
                                            obrigacoesConstituidosSPE: Esquema.numero,
                                            obrigacoesConstituidosSPEAnt: Esquema.numero,
                                            provisoesPPP: Esquema.numero,
                                            provisoesPPPAnt: Esquema.numero,
                                            outrosPassivos: Esquema.numero,
                                            outrosPassivosAnt: Esquema.numero,

                                            totalAtosPotenciaisPassivos: Esquema.numero,
                                            totalAtosPotenciaisPassivosAnt: Esquema.numero,
                                            obrigacoesContratuais: Esquema.numero,
                                            obrigacoesContratuaisAnt: Esquema.numero,
                                            riscosNaoProvisionados: Esquema.numero,
                                            riscosNaoProvisionadosAnt: Esquema.numero,
                                            garantiasConcedidas: Esquema.numero,
                                            garantiasConcedidasAnt: Esquema.numero,
                                            outrosPassivosContingentes: Esquema.numero,
                                            outrosPassivosContingentesAnt: Esquema.numero ]),

listDadosReceitaDespesa: Esquema.objeto([ totalDespesasPPPAnoAnt: Esquema.numero,
                                          totalDespesasPPPAno: Esquema.numero,
                                          totalDespesasPPPAno1: Esquema.numero,
                                          totalDespesasPPPAno2: Esquema.numero,
                                          totalDespesasPPPAno3: Esquema.numero,
                                          totalDespesasPPPAno4: Esquema.numero,
                                          totalDespesasPPPAno5: Esquema.numero,
                                          totalDespesasPPPAno6: Esquema.numero,
                                          totalDespesasPPPAno7: Esquema.numero,
                                          totalDespesasPPPAno8: Esquema.numero, 
                                          totalDespesasPPPAno9: Esquema.numero, 

                                          receitaCorrenteLiquidaAnoAnt: Esquema.numero,
                                          receitaCorrenteLiquidaAno: Esquema.numero,
                                          receitaCorrenteLiquidaAno1: Esquema.numero,
                                          receitaCorrenteLiquidaAno2: Esquema.numero,
                                          receitaCorrenteLiquidaAno3: Esquema.numero,
                                          receitaCorrenteLiquidaAno4: Esquema.numero,
                                          receitaCorrenteLiquidaAno5: Esquema.numero,
                                          receitaCorrenteLiquidaAno6: Esquema.numero,
                                          receitaCorrenteLiquidaAno7: Esquema.numero,
                                          receitaCorrenteLiquidaAno8: Esquema.numero,
                                          receitaCorrenteLiquidaAno9: Esquema.numero,

                                          despesasConsideradaLimiteAnt: Esquema.numero,
                                          despesasConsideradaLimiteAno: Esquema.numero,
                                          despesasConsideradaLimiteAno1: Esquema.numero,
                                          despesasConsideradaLimiteAno2: Esquema.numero,
                                          despesasConsideradaLimiteAno3: Esquema.numero,
                                          despesasConsideradaLimiteAno4: Esquema.numero,
                                          despesasConsideradaLimiteAno5: Esquema.numero,
                                          despesasConsideradaLimiteAno6: Esquema.numero,
                                          despesasConsideradaLimiteAno7: Esquema.numero,
                                          despesasConsideradaLimiteAno8: Esquema.numero,
                                          despesasConsideradaLimiteAno9: Esquema.numero,

                                          totalDespesasConsideradaLimiteAnt: Esquema.numero,
                                          totalDespesasConsideradaLimiteAno: Esquema.numero,
                                          totalDespesasConsideradaLimiteAno1: Esquema.numero,
                                          totalDespesasConsideradaLimiteAno2: Esquema.numero,
                                          totalDespesasConsideradaLimiteAno3: Esquema.numero,
                                          totalDespesasConsideradaLimiteAno4: Esquema.numero,
                                          totalDespesasConsideradaLimiteAno5: Esquema.numero,
                                          totalDespesasConsideradaLimiteAno6: Esquema.numero,
                                          totalDespesasConsideradaLimiteAno7: Esquema.numero,
                                          totalDespesasConsideradaLimiteAno8: Esquema.numero,
                                          totalDespesasConsideradaLimiteAno9: Esquema.numero ]),

  listEnteFederadoContratadas: Esquema.objeto([ identificador: Esquema.caracter,
                                                identificadorDescricao: Esquema.caracter,
                                                valorDespesaAno: Esquema.numero,
                                                valorDespesaAnoAnt: Esquema.numero,
                                                valorDespesaAno1: Esquema.numero,
                                                valorDespesaAno2: Esquema.numero,
                                                valorDespesaAno3: Esquema.numero,
                                                valorDespesaAno4: Esquema.numero,
                                                valorDespesaAno5: Esquema.numero,
                                                valorDespesaAno6: Esquema.numero,
                                                valorDespesaAno7: Esquema.numero,
                                                valorDespesaAno8: Esquema.numero,
                                                valorDespesaAno9: Esquema.numero ]),

  listEnteFederadoAContratar: Esquema.objeto([ identificador: Esquema.caracter,
                                               identificadorDescricao: Esquema.caracter,
                                               valorDespesaAno: Esquema.numero,
                                               valorDespesaAnoAnt: Esquema.numero,
                                               valorDespesaAno1: Esquema.numero,
                                               valorDespesaAno2: Esquema.numero,
                                               valorDespesaAno3: Esquema.numero,
                                               valorDespesaAno4: Esquema.numero,
                                               valorDespesaAno5: Esquema.numero,
                                               valorDespesaAno6: Esquema.numero,
                                               valorDespesaAno7: Esquema.numero,
                                               valorDespesaAno8: Esquema.numero,
                                               valorDespesaAno9: Esquema.numero ]),

  listEstataisContratadas: Esquema.objeto([ identificador: Esquema.caracter,
                                            identificadorDescricao: Esquema.caracter,
                                            valorDespesaAno: Esquema.numero,
                                            valorDespesaAnoAnt: Esquema.numero,
                                            valorDespesaAno1: Esquema.numero,
                                            valorDespesaAno2: Esquema.numero,
                                            valorDespesaAno3: Esquema.numero,
                                            valorDespesaAno4: Esquema.numero,
                                            valorDespesaAno5: Esquema.numero,
                                            valorDespesaAno6: Esquema.numero,
                                            valorDespesaAno7: Esquema.numero,
                                            valorDespesaAno8: Esquema.numero,
                                            valorDespesaAno9: Esquema.numero ]),

  listEstataisAContratar: Esquema.objeto([ identificador: Esquema.caracter,
                                           identificadorDescricao: Esquema.caracter,
                                           valorDespesaAno: Esquema.numero,
                                           valorDespesaAnoAnt: Esquema.numero,
                                           valorDespesaAno1: Esquema.numero,
                                           valorDespesaAno2: Esquema.numero,
                                           valorDespesaAno3: Esquema.numero,
                                           valorDespesaAno4: Esquema.numero,
                                           valorDespesaAno5: Esquema.numero,
                                           valorDespesaAno6: Esquema.numero,
                                           valorDespesaAno7: Esquema.numero,
                                           valorDespesaAno8: Esquema.numero,
                                           valorDespesaAno9: Esquema.numero ]),

  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ])
];

fonte = Dados.dinamico.v2.novo(esquema);

/*PARAMETROS*/
consolidado = parametros.consolidado?.selecionado?.valor?:nulo;
entidade = parametros.entidade?.valor?:nulo;
exercicio = parametros.exercicio.valor;
periodo = parametros.periodo.selecionado.valor;
numeroperiodo = parametros.numeroperiodo.valor;
fator_projecao = parametros.fator_projecao?.valor?:"1";
codigoAssinatura = parametros.assinatura.selecionado?.valor?:"";


dadosAnexo13 = componenteAN13.geraDadosAnexo13(consolidado: consolidado,
                                               entidade: entidade,
                                               exercicio: exercicio,
                                               periodo: periodo,
                                               numeroperiodo: numeroperiodo,
                                               fator_projecao: fator_projecao)


ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null;

/*ASSINATURAS*/
criterioRegex = ['NOTA','TODAS'];
listaAssinaturas = [];
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

dadosAnexo13.each { a,b ->

  fonte.inserirLinha([
    exercicio: exercicio,
    periodo: periodo,
    numeroperiodo: numeroperiodo,
    emissao: b.emissao,
    periodoEmissao: b.periodoEmissao,
    periodoEmissaoAux: b.periodoEmissaoAux,

    //? DO ENTE FEDERADO, EXCETO ESTATAIS NÃO DEPENDENTES (I)
    totalEnteFederadoDespesaAnoAnt: b.listTotalizadores.totalEnteFederadoDespesaAnoAnt,
    totalEnteFederadoDespesaAno: b.listTotalizadores.totalEnteFederadoDespesaAno,
    totalEnteFederadoDespesaAno1: b.listTotalizadores.totalEnteFederadoDespesaAno1,
    totalEnteFederadoDespesaAno2: b.listTotalizadores.totalEnteFederadoDespesaAno2,
    totalEnteFederadoDespesaAno3: b.listTotalizadores.totalEnteFederadoDespesaAno3,
    totalEnteFederadoDespesaAno4: b.listTotalizadores.totalEnteFederadoDespesaAno4,
    totalEnteFederadoDespesaAno5: b.listTotalizadores.totalEnteFederadoDespesaAno5,
    totalEnteFederadoDespesaAno6: b.listTotalizadores.totalEnteFederadoDespesaAno6,
    totalEnteFederadoDespesaAno7: b.listTotalizadores.totalEnteFederadoDespesaAno7,
    totalEnteFederadoDespesaAno8: b.listTotalizadores.totalEnteFederadoDespesaAno8,
    totalEnteFederadoDespesaAno9: b.listTotalizadores.totalEnteFederadoDespesaAno9,

    //* Contratadas (I.1)
    somaContratadasEnteDespesaAnoAnt: b.listTotalizadores.somaContratadasEnteDespesaAnoAnt,
    somaContratadasEnteDespesaAno: b.listTotalizadores.somaContratadasEnteDespesaAno,
    somaContratadasEnteDespesaAno1: b.listTotalizadores.somaContratadasEnteDespesaAno1,
    somaContratadasEnteDespesaAno2: b.listTotalizadores.somaContratadasEnteDespesaAno2,
    somaContratadasEnteDespesaAno3: b.listTotalizadores.somaContratadasEnteDespesaAno3,
    somaContratadasEnteDespesaAno4: b.listTotalizadores.somaContratadasEnteDespesaAno4,
    somaContratadasEnteDespesaAno5: b.listTotalizadores.somaContratadasEnteDespesaAno5,
    somaContratadasEnteDespesaAno6: b.listTotalizadores.somaContratadasEnteDespesaAno6,
    somaContratadasEnteDespesaAno7: b.listTotalizadores.somaContratadasEnteDespesaAno7,
    somaContratadasEnteDespesaAno8: b.listTotalizadores.somaContratadasEnteDespesaAno8,
    somaContratadasEnteDespesaAno9: b.listTotalizadores.somaContratadasEnteDespesaAno9,

    //* A contratar (I.2)
    somaAContratarEnteDespesaAnoAnt: b.listTotalizadores.somaAContratarEnteDespesaAnoAnt,
    somaAContratarEnteDespesaAno: b.listTotalizadores.somaAContratarEnteDespesaAno,
    somaAContratarEnteDespesaAno1: b.listTotalizadores.somaAContratarEnteDespesaAno1,
    somaAContratarEnteDespesaAno2: b.listTotalizadores.somaAContratarEnteDespesaAno2,
    somaAContratarEnteDespesaAno3: b.listTotalizadores.somaAContratarEnteDespesaAno3,
    somaAContratarEnteDespesaAno4: b.listTotalizadores.somaAContratarEnteDespesaAno4,
    somaAContratarEnteDespesaAno5: b.listTotalizadores.somaAContratarEnteDespesaAno5,
    somaAContratarEnteDespesaAno6: b.listTotalizadores.somaAContratarEnteDespesaAno6,
    somaAContratarEnteDespesaAno7: b.listTotalizadores.somaAContratarEnteDespesaAno7,
    somaAContratarEnteDespesaAno8: b.listTotalizadores.somaAContratarEnteDespesaAno8,
    somaAContratarEnteDespesaAno9: b.listTotalizadores.somaAContratarEnteDespesaAno9,

    //? DAS ESTATAIS NÃO-DEPENDENTES (II)
    totalEstataisDespesaAnoAnt: b.listTotalizadores.totalEstataisDespesaAnoAnt,
    totalEstataisDespesaAno: b.listTotalizadores.totalEstataisDespesaAno,
    totalEstataisDespesaAno1: b.listTotalizadores.totalEstataisDespesaAno1,
    totalEstataisDespesaAno2: b.listTotalizadores.totalEstataisDespesaAno2,
    totalEstataisDespesaAno3: b.listTotalizadores.totalEstataisDespesaAno3,
    totalEstataisDespesaAno4: b.listTotalizadores.totalEstataisDespesaAno4,
    totalEstataisDespesaAno5: b.listTotalizadores.totalEstataisDespesaAno5,
    totalEstataisDespesaAno6: b.listTotalizadores.totalEstataisDespesaAno6,
    totalEstataisDespesaAno7: b.listTotalizadores.totalEstataisDespesaAno7,
    totalEstataisDespesaAno8: b.listTotalizadores.totalEstataisDespesaAno8,
    totalEstataisDespesaAno9: b.listTotalizadores.totalEstataisDespesaAno9,

    //* Contratadas (I.1)
    somaContratadasEstataisDespesaAnoAnt: b.listTotalizadores.somaContratadasEstataisDespesaAnoAnt,
    somaContratadasEstataisDespesaAno: b.listTotalizadores.somaContratadasEstataisDespesaAno,
    somaContratadasEstataisDespesaAno1: b.listTotalizadores.somaContratadasEstataisDespesaAno1,
    somaContratadasEstataisDespesaAno2: b.listTotalizadores.somaContratadasEstataisDespesaAno2,
    somaContratadasEstataisDespesaAno3: b.listTotalizadores.somaContratadasEstataisDespesaAno3,
    somaContratadasEstataisDespesaAno4: b.listTotalizadores.somaContratadasEstataisDespesaAno4,
    somaContratadasEstataisDespesaAno5: b.listTotalizadores.somaContratadasEstataisDespesaAno5,
    somaContratadasEstataisDespesaAno6: b.listTotalizadores.somaContratadasEstataisDespesaAno6,
    somaContratadasEstataisDespesaAno7: b.listTotalizadores.somaContratadasEstataisDespesaAno7,
    somaContratadasEstataisDespesaAno8: b.listTotalizadores.somaContratadasEstataisDespesaAno8,
    somaContratadasEstataisDespesaAno9: b.listTotalizadores.somaContratadasEstataisDespesaAno9,

    //* A contratar (I.2)
    somaAContratarEstataisDespesaAnoAnt: b.listTotalizadores.somaAContratarEstataisDespesaAnoAnt,
    somaAContratarEstataisDespesaAno: b.listTotalizadores.somaAContratarEstataisDespesaAno,
    somaAContratarEstataisDespesaAno1: b.listTotalizadores.somaAContratarEstataisDespesaAno1,
    somaAContratarEstataisDespesaAno2: b.listTotalizadores.somaAContratarEstataisDespesaAno2,
    somaAContratarEstataisDespesaAno3: b.listTotalizadores.somaAContratarEstataisDespesaAno3,
    somaAContratarEstataisDespesaAno4: b.listTotalizadores.somaAContratarEstataisDespesaAno4,
    somaAContratarEstataisDespesaAno5: b.listTotalizadores.somaAContratarEstataisDespesaAno5,
    somaAContratarEstataisDespesaAno6: b.listTotalizadores.somaAContratarEstataisDespesaAno6,
    somaAContratarEstataisDespesaAno7: b.listTotalizadores.somaAContratarEstataisDespesaAno7,
    somaAContratarEstataisDespesaAno8: b.listTotalizadores.somaAContratarEstataisDespesaAno8,
    somaAContratarEstataisDespesaAno9: b.listTotalizadores.somaAContratarEstataisDespesaAno9,

    listImpactoContratacoes: b.listImpactoContratacoes,
    listDadosReceitaDespesa: b.listDadosReceitaDespesa,
    listEnteFederadoContratadas: b.listEnteFederadoContratadas,
    listEnteFederadoAContratar: b.listEnteFederadoAContratar,
    listEstataisContratadas: b.listEstataisContratadas,
    listEstataisAContratar: b.listEstataisAContratar,

    listaAssinaturas: listaAssinaturas
  ]);

}

retornar fonte;
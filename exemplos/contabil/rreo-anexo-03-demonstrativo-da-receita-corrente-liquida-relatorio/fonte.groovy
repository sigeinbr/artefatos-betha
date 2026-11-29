/*Parametros do Relatório*/
exercicio = parametros.exercicio.valor;
consolidado = parametros.consolidado?.selecionado?.valor?:nulo;
entidadesLista = parametros.entidade?.valor?:nulo;
mes = parametros.mes?.valor?:nulo;
assinatura = parametros.assinatura?.valor?:nulo;

listaEntidade = [];
// pré defininndo as entidades conforme os parâmetros
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "";

se(consolidado == "N"){
  criterioEntidades = "id in ($entidadesLista)"
}senao{
  criterioEntidades = "id > 0"
}

percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
}

/*IMPORTAÇÃO DE COMPONENTES*/
componente = Scripts.componente_rreo_anexo3_2019.importar();
Dadoscomponente = componente.listaQuadroRelCompleto(exercicio,consolidado,listaEntidade,mes,assinatura);

percorrer(Dadoscomponente){ Dadoscomponente ->
  mesano1 = Dadoscomponente.mesano1;
  mesano2  = Dadoscomponente.mesano2;
  mesano3  = Dadoscomponente.mesano3;
  mesano4  = Dadoscomponente.mesano4;
  mesano5  = Dadoscomponente.mesano5;
  mesano6  = Dadoscomponente.mesano6;
  mesano7  = Dadoscomponente.mesano7;
  mesano8  = Dadoscomponente.mesano8;
  mesano9  = Dadoscomponente.mesano9;
  mesano10 = Dadoscomponente.mesano10;
  mesano11 = Dadoscomponente.mesano11;
  mesano12 = Dadoscomponente.mesano12;
  listaQuadroAnterior = Dadoscomponente.listaQuadroAnterior;
  valorReceitas_Correntes_prev = Dadoscomponente.valorReceitas_Correntes_prev;
  valorImpostosTaxas_prev = Dadoscomponente.valorImpostosTaxas_prev;
  valorIPTU_prev = Dadoscomponente.valorIPTU_prev;
  valorISS_prev = Dadoscomponente.valorISS_prev;
  valorITBI_prev = Dadoscomponente.valorITBI_prev;
  valorIRRF_prev = Dadoscomponente.valorIRRF_prev;
  valorOutr_impostos_prev = Dadoscomponente.valorOutr_impostos_prev;
  valorContribuicoes_prev = Dadoscomponente.valorContribuicoes_prev;
  valorRec_patrimonial_prev = Dadoscomponente.valorRec_patrimonial_prev;
  valorRend_aplic_financeira_prev= Dadoscomponente.valorRend_aplic_financeira_prev;
  valorOutr_rec_patrim_prev = Dadoscomponente.valorOutr_rec_patrim_prev;
  valorRec_agropecuaria_prev = Dadoscomponente.valorRec_agropecuaria_prev;
  valorRec_industrial_prev = Dadoscomponente.valorRec_industrial_prev;
  valorRec_servicos_prev = Dadoscomponente.valorRec_servicos_prev;
  valorTrans_Correntes_prev = Dadoscomponente.valorTrans_Correntes_prev;
  valorCota_parte_fpm_prev = Dadoscomponente.valorCota_parte_fpm_prev;
  valorCota_parte_icms_prev = Dadoscomponente.valorCota_parte_icms_prev;
  valorCota_parte_ipva_prev = Dadoscomponente.valorCota_parte_ipva_prev;
  valorCota_parte_itr_prev = Dadoscomponente.valorCota_parte_itr_prev;
  valorOutr_trans_correntes_prev = Dadoscomponente.valorOutr_trans_correntes_prev;
  valorTrans_lc61_1989_prev = Dadoscomponente.valorTrans_lc61_1989_prev;
  valorTrans_lc87_1996_prev = Dadoscomponente.valorTrans_lc87_1996_prev;
  valorTrans_FUNDEB_prev = Dadoscomponente.valorTrans_FUNDEB_prev;
  valorOutr_rec_correntes_prev = Dadoscomponente.valorOutr_rec_correntes_prev;
  valorDeducoes_prev = Dadoscomponente.valorDeducoes_prev;
  valorCompens_Financ_Reg_Prev_prev = Dadoscomponente.valorCompens_Financ_Reg_Prev_prev;
  valorContr_Plano_Prev_Serv_prev = Dadoscomponente.valorContr_Plano_Prev_Serv_prev;
  valorDed_rec_form_fundeb_prev = Dadoscomponente.valorDed_rec_form_fundeb_prev;
  valorDed_outr_receitas_prev = Dadoscomponente.valorDed_outr_receitas_prev;
  valorReceita_Corrente_Liquida_prev = Dadoscomponente.valorReceita_Corrente_Liquida_prev;
  Receitas_Correntes_soma = Dadoscomponente.Receitas_Correntes_soma;
  ImpostosTaxas_soma = Dadoscomponente.ImpostosTaxas_soma;
  IPTU_soma = Dadoscomponente.IPTU_soma;
  ISS_soma = Dadoscomponente.ISS_soma;
  ITBI_soma = Dadoscomponente.ITBI_soma;
  IRRF_soma = Dadoscomponente.IRRF_soma;
  OutrosImpostosTaxas_soma = Dadoscomponente.OutrosImpostosTaxas_soma;
  Contribuicoes_soma = Dadoscomponente.Contribuicoes_soma;
  Rec_patrimonial_soma= Dadoscomponente.Rec_patrimonial_soma;
  Rend_aplic_financeira_soma = Dadoscomponente.Rend_aplic_financeira_soma;
  Outr_rec_patrim_soma = Dadoscomponente.Outr_rec_patrim_soma;
  Rec_agropecuaria_soma = Dadoscomponente.Rec_agropecuaria_soma;
  Rec_industrial_soma = Dadoscomponente.Rec_industrial_soma;
  Rec_servicos_soma = Dadoscomponente.Rec_servicos_soma;
  Trans_Correntes_soma = Dadoscomponente.Trans_Correntes_soma;
  Cota_parte_fpm_soma = Dadoscomponente.Cota_parte_fpm_soma;
  Cota_parte_icms_soma = Dadoscomponente.Cota_parte_icms_soma;
  Cota_parte_ipva_soma = Dadoscomponente.Cota_parte_ipva_soma;
  Cota_parte_itr_soma = Dadoscomponente.Cota_parte_itr_soma;
  Outr_trans_correntes_soma = Dadoscomponente.Outr_trans_correntes_soma;
  Trans_lc61_1989_soma = Dadoscomponente.Trans_lc61_1989_soma;
  Trans_lc87_1996_soma = Dadoscomponente.Trans_lc87_1996_soma;
  Trans_FUNDEB_soma = Dadoscomponente.Trans_FUNDEB_soma;
  Outr_rec_correntes_soma = Dadoscomponente.Outr_rec_correntes_soma;
  Deducoes_soma = Dadoscomponente.Deducoes_soma;
  Compens_Financ_Reg_Prev_soma = Dadoscomponente.Compens_Financ_Reg_Prev_soma;
  Contr_Plano_Prev_Serv_soma = Dadoscomponente.Contr_Plano_Prev_Serv_soma;
  Ded_rec_form_fundeb_soma = Dadoscomponente.Ded_rec_form_fundeb_soma;
  Ded_outr_receitas_soma = Dadoscomponente.Ded_outr_receitas_soma;
  Receita_Corrente_Liquida_soma= Dadoscomponente.Receita_Corrente_Liquida_soma;
  nomeAssinante1 = Dadoscomponente.nomeAssinante1;
  cpfAssinante1 = Dadoscomponente.cpfAssinante1;
  funcaoAssinante1 = Dadoscomponente.funcaoAssinante1;
  complementoAssinante1 = Dadoscomponente.complementoAssinante1;
  nomeAssinante2 = Dadoscomponente.nomeAssinante2;
  cpfAssinante2 = Dadoscomponente.cpfAssinante2;
  funcaoAssinante2 = Dadoscomponente.funcaoAssinante2;
  complementoAssinante2 = Dadoscomponente.complementoAssinante2;
  nomeAssinante3 = Dadoscomponente.nomeAssinante3;
  cpfAssinante3 = Dadoscomponente.cpfAssinante3;
  funcaoAssinante3 = Dadoscomponente.funcaoAssinante3;
  complementoAssinante3 = Dadoscomponente.complementoAssinante3;
  nomeAssinante4 = Dadoscomponente.nomeAssinante4;
  cpfAssinante4 = Dadoscomponente.cpfAssinante4;
  funcaoAssinante4 = Dadoscomponente.funcaoAssinante4;
  complementoAssinante4 = Dadoscomponente.complementoAssinante4;
  nomeAssinante5 = Dadoscomponente.nomeAssinante5;
  cpfAssinante5 = Dadoscomponente.cpfAssinante5;
  funcaoAssinante5 = Dadoscomponente.funcaoAssinante5;
  complementoAssinante5 = Dadoscomponente.complementoAssinante5;
}

// MONTANDO O ESQUEMA DA FONTE DINAMICA
camposDinamicos = [ 
  mesano1  : Esquema.caracter,
  mesano2  : Esquema.caracter,
  mesano3  : Esquema.caracter,
  mesano4  : Esquema.caracter,
  mesano5  : Esquema.caracter,
  mesano6  : Esquema.caracter,
  mesano7  : Esquema.caracter,
  mesano8  : Esquema.caracter,
  mesano9  : Esquema.caracter,
  mesano10 : Esquema.caracter,
  mesano11 : Esquema.caracter,
  mesano12 : Esquema.caracter,
  listaQuadroAnterior : Esquema.lista(Esquema.objeto([
    anoAnterior: Esquema.caracter,
    mesAnterior: Esquema.caracter,
    valorReceitasCorrentes: Esquema.numero,
    valorImpostosTaxas: Esquema.numero,
    valorIPTU: Esquema.numero,
    valorISS: Esquema.numero,
    valorITBI: Esquema.numero,
    valorIRRF: Esquema.numero,
    valorOutrosImpostos: Esquema.numero,
    valorContribuicoes: Esquema.numero,
    valorPatrimonial: Esquema.numero,
    valorRendimentos: Esquema.numero,
    valorOutrasReceitasPatrimoniais: Esquema.numero,
    valorAgropecuaria: Esquema.numero,
    valorIndustrial: Esquema.numero,
    valorServicos: Esquema.numero,
    valorTransfCorrentes: Esquema.numero,
    valorCotaParteFPM: Esquema.numero,
    valorCotaParteICMS: Esquema.numero,
    valorCotaParteIPVA: Esquema.numero,
    valorCotaParteITR: Esquema.numero,
    valorOutrasTransfCorrentes: Esquema.numero,
    valorTransfLC61: Esquema.numero,
    valorTransfLC87: Esquema.numero,
    valorTransFUNDEB: Esquema.numero,
    valorOutrasReceitasCorrentes: Esquema.numero,
    valorDeducoes: Esquema.numero,
    valorContribServidor: Esquema.numero,
    valorCompensFinancRegPrev: Esquema.numero,
    valorDeducaoFundeb: Esquema.numero,
    valorReceitaCorrenteLiquida: Esquema.numero
  ])),
  valorReceitas_Correntes_prev:  Esquema.numero,
  valorImpostosTaxas_prev:  Esquema.numero,
  valorIPTU_prev:  Esquema.numero,
  valorISS_prev:  Esquema.numero,
  valorITBI_prev:  Esquema.numero,
  valorIRRF_prev:  Esquema.numero,
  valorOutr_impostos_prev :  Esquema.numero,
  valorContribuicoes_prev :  Esquema.numero,
  valorRec_patrimonial_prev:  Esquema.numero,
  valorRend_aplic_financeira_prev:  Esquema.numero,
  valorOutr_rec_patrim_prev :  Esquema.numero,
  valorRec_agropecuaria_prev :  Esquema.numero,
  valorRec_industrial_prev :  Esquema.numero,
  valorRec_servicos_prev :  Esquema.numero,
  valorTrans_Correntes_prev :  Esquema.numero,
  valorCota_parte_fpm_prev :  Esquema.numero,
  valorCota_parte_icms_prev :  Esquema.numero,
  valorCota_parte_ipva_prev :  Esquema.numero,
  valorCota_parte_itr_prev :  Esquema.numero,
  valorOutr_trans_correntes_prev :  Esquema.numero,
  valorTrans_lc61_1989_prev :  Esquema.numero,
  valorTrans_lc87_1996_prev :  Esquema.numero,
  valorTrans_FUNDEB_prev :  Esquema.numero,
  valorOutr_rec_correntes_prev :  Esquema.numero,
  valorDeducoes_prev :  Esquema.numero,
  valorCompens_Financ_Reg_Prev_prev :  Esquema.numero,
  valorContr_Plano_Prev_Serv_prev :  Esquema.numero,
  valorDed_rec_form_fundeb_prev :  Esquema.numero,
  valorDed_outr_receitas_prev :  Esquema.numero,
  valorReceita_Corrente_Liquida_prev:  Esquema.numero,
  Receitas_Correntes_soma:  Esquema.numero,
  ImpostosTaxas_soma:  Esquema.numero,
  IPTU_soma:  Esquema.numero,
  ISS_soma:  Esquema.numero,
  ITBI_soma:  Esquema.numero,
  IRRF_soma:  Esquema.numero,
  OutrosImpostosTaxas_soma :  Esquema.numero,
  Contribuicoes_soma :  Esquema.numero,
  Rec_patrimonial_soma:  Esquema.numero, 
  Rend_aplic_financeira_soma:  Esquema.numero,
  Outr_rec_patrim_soma :  Esquema.numero,
  Rec_agropecuaria_soma :  Esquema.numero,
  Rec_industrial_soma :  Esquema.numero,
  Rec_servicos_soma :  Esquema.numero,
  Trans_Correntes_soma :  Esquema.numero,
  Cota_parte_fpm_soma :  Esquema.numero,
  Cota_parte_icms_soma :  Esquema.numero,
  Cota_parte_ipva_soma :  Esquema.numero,
  Cota_parte_itr_soma :  Esquema.numero,
  Outr_trans_correntes_soma :  Esquema.numero,
  Trans_lc61_1989_soma :  Esquema.numero,
  Trans_lc87_1996_soma :  Esquema.numero,
  Trans_FUNDEB_soma :  Esquema.numero,
  Outr_rec_correntes_soma :  Esquema.numero,
  Deducoes_soma :  Esquema.numero,
  Compens_Financ_Reg_Prev_soma :  Esquema.numero,
  Contr_Plano_Prev_Serv_soma :  Esquema.numero,
  Ded_rec_form_fundeb_soma :  Esquema.numero,
  Ded_outr_receitas_soma :  Esquema.numero,
  Receita_Corrente_Liquida_soma:  Esquema.numero,
  nomeAssinante1 : Esquema.caracter,
  cpfAssinante1 : Esquema.caracter,
  funcaoAssinante1 :Esquema.caracter,
  complementoAssinante1 :Esquema.caracter,
  nomeAssinante2 :Esquema.caracter,
  cpfAssinante2 :Esquema.caracter,
  funcaoAssinante2 :Esquema.caracter,
  complementoAssinante2 :Esquema.caracter,
  nomeAssinante3 :Esquema.caracter,
  cpfAssinante3 :Esquema.caracter,
  funcaoAssinante3 :Esquema.caracter,
  complementoAssinante3 :Esquema.caracter,
  nomeAssinante4 : Esquema.caracter,
  cpfAssinante4 : Esquema.caracter,
  funcaoAssinante4 : Esquema.caracter,
  complementoAssinante4 : Esquema.caracter,
  nomeAssinante5 : Esquema.caracter,
  cpfAssinante5 : Esquema.caracter,
  funcaoAssinante5 : Esquema.caracter,
  complementoAssinante5 : Esquema.caracter,
];

fonte = Dados.dinamico.v2.novo(camposDinamicos);  

fonte.inserirLinha([
  mesano1  : mesano1,
  mesano2  : mesano2,
  mesano3  : mesano3,
  mesano4  : mesano4,
  mesano5  : mesano5,
  mesano6  : mesano6,
  mesano7  : mesano7,
  mesano8  : mesano8,
  mesano9  : mesano9,
  mesano10 : mesano10,
  mesano11 : mesano11,
  mesano12 : mesano12,
  listaQuadroAnterior: listaQuadroAnterior,
  valorReceitas_Correntes_prev: valorReceitas_Correntes_prev,
  valorImpostosTaxas_prev: valorImpostosTaxas_prev,
  valorIPTU_prev: valorIPTU_prev,
  valorISS_prev: valorISS_prev,
  valorITBI_prev: valorITBI_prev,
  valorIRRF_prev: valorIRRF_prev,
  valorOutr_impostos_prev : valorOutr_impostos_prev,
  valorContribuicoes_prev : valorContribuicoes_prev,
  valorRec_patrimonial_prev: valorRec_patrimonial_prev,
  valorRend_aplic_financeira_prev: valorRend_aplic_financeira_prev,
  valorOutr_rec_patrim_prev : valorOutr_rec_patrim_prev,
  valorRec_agropecuaria_prev : valorRec_agropecuaria_prev,
  valorRec_industrial_prev : valorRec_industrial_prev,
  valorRec_servicos_prev : valorRec_servicos_prev,
  valorTrans_Correntes_prev : valorTrans_Correntes_prev,
  valorCota_parte_fpm_prev : valorCota_parte_fpm_prev,
  valorCota_parte_icms_prev : valorCota_parte_icms_prev,
  valorCota_parte_ipva_prev : valorCota_parte_ipva_prev,
  valorCota_parte_itr_prev : valorCota_parte_itr_prev,
  valorOutr_trans_correntes_prev : valorOutr_trans_correntes_prev,
  valorTrans_lc61_1989_prev : valorTrans_lc61_1989_prev,
  valorTrans_lc87_1996_prev : valorTrans_lc87_1996_prev,
  valorTrans_FUNDEB_prev : valorTrans_FUNDEB_prev,
  valorOutr_rec_correntes_prev : valorOutr_rec_correntes_prev,
  valorDeducoes_prev : valorDeducoes_prev,
  valorCompens_Financ_Reg_Prev_prev : valorCompens_Financ_Reg_Prev_prev,
  valorContr_Plano_Prev_Serv_prev : valorContr_Plano_Prev_Serv_prev,
  valorDed_rec_form_fundeb_prev : valorDed_rec_form_fundeb_prev,
  valorDed_outr_receitas_prev : valorDed_outr_receitas_prev,
  valorReceita_Corrente_Liquida_prev: valorReceita_Corrente_Liquida_prev,
  Receitas_Correntes_soma: Receitas_Correntes_soma,
  ImpostosTaxas_soma: ImpostosTaxas_soma,
  IPTU_soma: IPTU_soma,
  ISS_soma: ISS_soma,
  ITBI_soma: ITBI_soma,
  IRRF_soma: IRRF_soma,
  OutrosImpostosTaxas_soma : OutrosImpostosTaxas_soma,
  Contribuicoes_soma : Contribuicoes_soma,
  Rec_patrimonial_soma: Rec_patrimonial_soma,
  Rend_aplic_financeira_soma: Rend_aplic_financeira_soma,
  Outr_rec_patrim_soma : Outr_rec_patrim_soma,
  Rec_agropecuaria_soma : Rec_agropecuaria_soma,
  Rec_industrial_soma : Rec_industrial_soma,
  Rec_servicos_soma : Rec_servicos_soma,
  Trans_Correntes_soma : Trans_Correntes_soma,
  Cota_parte_fpm_soma : Cota_parte_fpm_soma,
  Cota_parte_icms_soma : Cota_parte_icms_soma,
  Cota_parte_ipva_soma : Cota_parte_ipva_soma,
  Cota_parte_itr_soma : Cota_parte_itr_soma,
  Outr_trans_correntes_soma : Outr_trans_correntes_soma,
  Trans_lc61_1989_soma : Trans_lc61_1989_soma,
  Trans_lc87_1996_soma : Trans_lc87_1996_soma,
  Trans_FUNDEB_soma : Trans_FUNDEB_soma,
  Outr_rec_correntes_soma : Outr_rec_correntes_soma,
  Deducoes_soma : Deducoes_soma,
  Compens_Financ_Reg_Prev_soma : Compens_Financ_Reg_Prev_soma,
  Contr_Plano_Prev_Serv_soma : Contr_Plano_Prev_Serv_soma,
  Ded_rec_form_fundeb_soma : Ded_rec_form_fundeb_soma,
  Ded_outr_receitas_soma : Ded_outr_receitas_soma,
  Receita_Corrente_Liquida_soma: Receita_Corrente_Liquida_soma,
  nomeAssinante1 : nomeAssinante1,
  cpfAssinante1 : cpfAssinante1,
  funcaoAssinante1 :funcaoAssinante1,
  complementoAssinante1 :complementoAssinante1,
  nomeAssinante2 :nomeAssinante2,
  cpfAssinante2 :cpfAssinante2,
  funcaoAssinante2 :funcaoAssinante2,
  complementoAssinante2 :complementoAssinante2,
  nomeAssinante3 :nomeAssinante3,
  cpfAssinante3 :cpfAssinante3,
  funcaoAssinante3 :funcaoAssinante3,
  complementoAssinante3 :complementoAssinante3,
  nomeAssinante4 :nomeAssinante4,
  cpfAssinante4 :cpfAssinante4,
  funcaoAssinante4 :funcaoAssinante4,
  complementoAssinante4 :complementoAssinante4,
  nomeAssinante5 :nomeAssinante5,
  cpfAssinante5 :cpfAssinante5,
  funcaoAssinante5 :funcaoAssinante5,
  complementoAssinante5 :complementoAssinante5
  
]);

retornar fonte;
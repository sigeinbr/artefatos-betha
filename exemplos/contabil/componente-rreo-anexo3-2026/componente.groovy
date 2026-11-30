// importando um componente
utilitarios = importar "utilitarios_contabil_cloud";

def objMapRCL = { param ->
  return [
    exercicioAno: param.ano,
    mes: param.mes,
    valorReceitasCorrentes: 0.00,
    valorImpostosTaxas: 0.0,
    valorIPTU: 0.0,
    valorISS: 0.0,
    valorITBI: 0.0,
    valorIRRF: 0.0,
    valorOutrosImpostos: 0.0,
    valorContribuicoes: 0.0,
    valorPatrimonial: 0.0,
    valorRendimentos: 0.0,
    valorOutrasReceitasPatrimoniais: 0.0,
    valorAgropecuaria: 0.0,
    valorIndustrial: 0.0,
    valorServicos: 0.0,
    valorTransfCorrentes: 0.0,
    valorCotaParteFPM: 0.0,
    valorCotaParteICMS: 0.0,
    valorCotaParteIPVA: 0.0,
    valorCotaParteITR: 0.0,
    valorOutrasTransfCorrentes: 0.0,
    valorDeducoes: 0.0,
    valorTransfLC61: 0.0,
    valorTransfLC87: 0.0,
    valorTransFUNDEB: 0.0,
    valorOutrasReceitasCorrentes: 0.0,
    valorContribServidor: 0.0,
    valorRendimentosPrevidenciarios: 0.0,
    valorCompensFinancRegPrev: 0.0,
    valorDeducaoFundeb: 0.0,
    valorReceitaCorrenteLiquida: 0.0,
    valorTransfObrigatoriaIndividuais: 0.0,
    valorTransfObrigatoriaBancada: 0.0,
    valorRecursosAgentesComunitarios: 0.0,
    valorReceitaCorrenteLiquidaAjustada_1: 0.0,
    valorReceitaCorrenteLiquidaAjustada_2: 0.0
  ]
}

def descricaoCabecalho(mes, ano) {
  return "${Datas.nomeMes(Datas.data(ano.toInteger(), mes.toInteger(), 1))}/$ano"
}

isEmendaIndividual = { param ->
  return (param.expressao(~/Emenda Parlamentar Individual/).encontrouPadrao())
}

isEmendaBancada = { param ->
  return (param.expressao(~/Emenda Parlamentar de Bancada/).encontrouPadrao())
}

isRemuneracaoACSACE = { param ->
  return (param.expressao(~/Remuneração: ACS e ACE/).encontrouPadrao())
}

anexo3RCL = { params ->
  
  /* PARAMETROS */
  adm = params.consolidado;
  isSTN = (params.consolidado in ["N","S"]) ? false : ((params.mes == 12 ) ? false : null)
  entidadesLista = params.listaEntidade;
  listaEntidadesAux = [];
  if(params.consolidado == "N"){
    percorrer(entidadesLista){ lista ->
      listaEntidadesAux << lista;
    }
  }
  entidade = entidadesLista.join(',')
  exercicio = params.exercicio;
  exercicioAnt = (exercicio - 1);
  mes = params.mes > 12 ? 12 : params.mes;
  assinatura = params.assinatura;
  modelo = params?.modelo?:"F"; //* Regra para o modelo do PR
  isEstadual = modelo == "E";
  
  //* CON-126390: Regra com adequação do TCE-SC, referente as linhas de 'Transferências da União'
  def modeloEF = (Variavel?.BTH_GERAR_SICONFI_ESTADUAL_FEDERAL?:"F");
  def isEstadualEF = (modeloEF == "E");
  
  def mapConfigSTN = utilitarios.configRecursosSTN(exercicio);
  def usaConfigSTN = mapConfigSTN.size() > 0 ? true : false;
  
  mapConfigSTNAnt = utilitarios.configRecursosSTN(exercicioAnt);
  for(map in mapConfigSTNAnt){
    if(!mapConfigSTN[map.key]){
      mapConfigSTN << map
    }
  }
  
  mapaRCL = [:];
  listaMesAno = [];
  mesParametro = "";
  mesParametroRCL = [] ;
  
  // ASSINATURAS
  listaAssinaturas = [];
  listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: assinatura, entidade: (params.consolidado in ["S","S-STN"] || (params.consolidado == "N" && entidade == "")) ? contextoExecucao.idEntidade : entidade)
  
  /*MONTAGEM DO MAPA DE FORMA DINAMICA ASSIM COMO TINHA NO PESSOAL*/
  
  // MESES DOS ANOS ANTERIORES
  percorrer(de:(mes+1), ate:12){ idAnt ->
    if(mes >= 12){continuar()}
    listaMesAno << [mes: idAnt, ano: exercicioAnt]
    mesParametroRCL << Integer.valueOf(idAnt) // alimentando uma lista de meses anteriores para utilizar no CSV
    chave = [exercicioAnoMes: ""+exercicioAnt+idAnt]
    if(!mapaRCL[chave]) mapaRCL[chave] = objMapRCL(ano: exercicioAnt, mes: idAnt);
  }
  
  ehCSV = false;
  mesParametroAnterior = (""+mesParametroRCL).substituir("[","").substituir("]","");
  if(mesParametroAnterior == ""){
    mesParametroAnterior = 0;
  }
  
  // MESES DO ANO CORRENTE
  percorrer(de:1, ate:mes){ idAno ->
    listaMesAno << [mes: idAno, ano: exercicio]
    if(mesParametro.tamanho > 0){
      mesParametro += ",";
    }
    mesParametro += idAno;
    chave = [exercicioAnoMes: "" + exercicio + idAno];
    if(!mapaRCL[chave]){
      mapaRCL[chave] = objMapRCL(ano: exercicio, mes: idAno)
    }
  }
  
  // cabeçalho
  mesano1 = ""; mesano2 = ""; mesano3 = ""; mesano4 = ""; mesano5 = ""; mesano6 = "";  mesano7 = ""; mesano8 = ""; mesano9 = ""; mesano10 = ""; mesano11 = ""; mesano12 = "";
  
  aux = 0;
  percorrer(listaMesAno){ mesAno ->
    aux = Integer.valueOf(aux + 1);
    switch(aux) {
      case 1: mesano1 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 2: mesano2 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 3: mesano3 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 4: mesano4 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 5: mesano5 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 6: mesano6 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 7: mesano7 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 8: mesano8 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 9: mesano9 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 10: mesano10 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 11: mesano11 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
      case 12: mesano12 = descricaoCabecalho("$mesAno.mes","$mesAno.ano"); break;
    }
  }
  
  /* INÍCIO - VARIÁVEIS */
  OutrosImpostosTaxas_soma = 0.0;
  Receitas_Correntes = 0.0;
  ImpostosTaxas = 0.0;
  IPTU = 0.0;
  ISS = 0.0;
  ITBI = 0.0;
  IRRF = 0.0;
  OutrosImpostosTaxas = 0.0;
  Contribuicoes = 0.0;
  Rec_patrimonial = 0.0;
  Rend_aplic_financeira = 0.0;
  Outr_rec_patrim = 0.0;
  Rec_agropecuaria = 0.0;
  Rec_industrial = 0.0;
  Rec_servicos = 0.0;
  Trans_Correntes = 0.0;
  Cota_parte_fpm = 0.0;
  Cota_parte_icms = 0.0;
  Cota_parte_ipva = 0.0;
  Cota_parte_itr = 0.0;
  Outr_trans_correntes = 0.0;
  Trans_lc61_1989 = 0.0;
  Trans_lc87_1996 = 0.0;
  Trans_FUNDEB = 0.0;
  Outr_rec_correntes = 0.0;
  Deducoes = 0.0;
  Compens_Financ_Reg_Prev = 0.0;
  Contr_Plano_Prev_Serv = 0.0;
  RendimentosPrevidenciarios = 0.0;
  Ded_rec_form_fundeb = 0.0;
  Ded_outr_receitas = 0.0;
  Receita_Corrente_Liquida = 0.0;
  TransfObrigatoriaIndividuais = 0.0;
  TransfObrigatoriaBancada = 0.0;
  RecursosAgentesComunitarios = 0.0;
  
  /* VARIÁVEIS EXERCICIO PREVISTO */
  valorReceitas_Correntes_prev = 0.0;
  valorImpostosTaxas_prev = 0.0;
  valorIPTU_prev = 0.0;
  valorISS_prev = 0.0;
  valorITBI_prev = 0.0;
  valorIRRF_prev = 0.0;
  valorOutr_impostos_prev = 0.0;
  valorContribuicoes_prev = 0.0;
  valorRec_patrimonial_prev = 0.0;
  valorRend_aplic_financeira_prev = 0.0;
  valorOutr_rec_patrim_prev = 0.0;
  valorRec_agropecuaria_prev = 0.0;
  valorRec_industrial_prev = 0.0;
  valorRec_servicos_prev = 0.0;
  valorTrans_Correntes_prev = 0.0;
  valorCota_parte_fpm_prev = 0.0;
  valorCota_parte_icms_prev = 0.0;
  valorCota_parte_ipva_prev = 0.0;
  valorCota_parte_itr_prev = 0.0;
  valorOutr_trans_correntes_prev = 0.0;
  valorTrans_lc61_1989_prev = 0.0;
  valorTrans_lc87_1996_prev = 0.0;
  valorTrans_FUNDEB_prev = 0.0;
  valorOutr_rec_correntes_prev = 0.0;
  valorDeducoes_prev = 0.0;
  valorCompens_Financ_Reg_Prev_prev = 0.0;
  valorContr_Plano_Prev_Serv_prev = 0.0;
  valorRendimentosAplicacoesPrevidenciarios_prev = 0.0;
  valorDed_rec_form_fundeb_prev = 0.0;
  valorDed_outr_receitas_prev = 0.0;
  valorReceita_Corrente_Liquida_prev = 0.0;
  valorTransfObrigatoriaIndividuais_prev = 0.0;
  valorTransfObrigatoriaBancada_prev = 0.0;
  valorRecursosAgentesComunitarios_prev = 0.0;
  
  /* VARIAVEIS SOMA */
  Receitas_Correntes_soma = 0.0;
  ImpostosTaxas_soma = 0.0;
  IPTU_soma = 0.0;
  ISS_soma = 0.0;
  ITBI_soma = 0.0;
  IRRF_soma = 0.0;
  Outr_impostos_soma = 0.0;
  Contribuicoes_soma = 0.0;
  Rec_patrimonial_soma = 0.0;
  Rend_aplic_financeira_soma = 0.0;
  Outr_rec_patrim_soma = 0.0;
  Rec_agropecuaria_soma = 0.0;
  Rec_industrial_soma = 0.0;
  Rec_servicos_soma = 0.0;
  Trans_Correntes_soma = 0.0;
  Cota_parte_fpm_soma = 0.0;
  Cota_parte_icms_soma = 0.0;
  Cota_parte_ipva_soma = 0.0;
  Cota_parte_itr_soma = 0.0;
  Outr_trans_correntes_soma = 0.0;
  Trans_lc61_1989_soma = 0.0;
  Trans_lc87_1996_soma = 0.0;
  Trans_FUNDEB_soma = 0.0;
  Outr_rec_correntes_soma = 0.0;
  Deducoes_soma = 0.0;
  Compens_Financ_Reg_Prev_soma = 0.0;
  Contr_Plano_Prev_Serv_soma = 0.0;
  RendimentosPrevidenciarios_soma = 0.0;
  Ded_rec_form_fundeb_soma = 0.0;
  Ded_outr_receitas_soma = 0.0;
  Receita_Corrente_Liquida_soma = 0.0;
  TransfObrigatoriaIndividuais_soma = 0.0;
  TransfObrigatoriaBancada_soma = 0.0;
  RecursosAgentesComunitarios_soma = 0.0;
  ReceitaCorrenteLiquidaAjustada_1_soma = 0.0;
  ReceitaCorrenteLiquidaAjustada_2_soma = 0.0;
  
  /* ROTINA DA FONTE DE DADOS DA STN */
  
  if(isSTN == null){
    STN = importar('componente_rreo_anexo3_stn_2026')
    isSTN = STN.STNAnexo3(exercicio: exercicioAnt,
                          mes: ((mesParametroRCL.min() == 1) ? mesParametroRCL.min() : mesParametroRCL.min() - 1),
                          map: mapaRCL).retorno
    
    Receitas_Correntes_soma += mapaRCL.values().valorReceitasCorrentes.sum()
    ImpostosTaxas_soma += mapaRCL.values().valorImpostosTaxas.sum()
    IPTU_soma += mapaRCL.values().valorIPTU.sum()
    ISS_soma += mapaRCL.values().valorISS.sum()
    ITBI_soma += mapaRCL.values().valorITBI.sum()
    IRRF_soma += mapaRCL.values().valorIRRF.sum()
    OutrosImpostosTaxas_soma += mapaRCL.values().valorOutrosImpostos.sum()
    Contribuicoes_soma += mapaRCL.values().valorContribuicoes.sum()
    Rec_patrimonial_soma += mapaRCL.values().valorPatrimonial.sum()
    Rend_aplic_financeira_soma += mapaRCL.values().valorRendimentos.sum()
    Outr_rec_patrim_soma += mapaRCL.values().valorOutrasReceitasPatrimoniais.sum()
    Rec_agropecuaria_soma += mapaRCL.values().valorAgropecuaria.sum()
    Rec_industrial_soma += mapaRCL.values().valorIndustrial.sum()
    Rec_servicos_soma += mapaRCL.values().valorServicos.sum()
    Trans_Correntes_soma += mapaRCL.values().valorTransfCorrentes.sum()
    Cota_parte_fpm_soma += mapaRCL.values().valorCotaParteFPM.sum()
    Cota_parte_icms_soma += mapaRCL.values().valorCotaParteICMS.sum()
    Cota_parte_ipva_soma += mapaRCL.values().valorCotaParteIPVA.sum()
    Cota_parte_itr_soma += mapaRCL.values().valorCotaParteITR.sum()
    Outr_trans_correntes_soma += mapaRCL.values().valorOutrasTransfCorrentes.sum()
    Trans_lc61_1989_soma += mapaRCL.values().valorTransfLC61.sum()
    Trans_lc87_1996_soma += isEstadual ? mapaRCL.values().valorTransfLC87.sum() : 0.0
    Trans_FUNDEB_soma += mapaRCL.values().valorTransFUNDEB.sum()
    Outr_rec_correntes_soma += mapaRCL.values().valorOutrasReceitasCorrentes.sum()
    Deducoes_soma += mapaRCL.values().valorDeducoes.sum()
    Compens_Financ_Reg_Prev_soma += mapaRCL.values().valorCompensFinancRegPrev.sum()
    Contr_Plano_Prev_Serv_soma += mapaRCL.values().valorContribServidor.sum()
    RendimentosPrevidenciarios_soma += mapaRCL.values().valorRendimentosPrevidenciarios.sum()
    Ded_rec_form_fundeb_soma += mapaRCL.values().valorDeducaoFundeb.sum()
    Ded_outr_receitas_soma += 0.00
    Receita_Corrente_Liquida_soma += mapaRCL.values().valorReceitaCorrenteLiquida.sum()
    TransfObrigatoriaIndividuais_soma += mapaRCL.values().valorTransfObrigatoriaIndividuais.sum()
    TransfObrigatoriaBancada_soma += mapaRCL.values().valorTransfObrigatoriaBancada.sum()
    RecursosAgentesComunitarios_soma += mapaRCL.values().valorRecursosAgentesComunitarios.sum()
    ReceitaCorrenteLiquidaAjustada_1_soma += mapaRCL.values().valorReceitaCorrenteLiquidaAjustada_1.sum()
    ReceitaCorrenteLiquidaAjustada_2_soma += mapaRCL.values().valorReceitaCorrenteLiquidaAjustada_2.sum()
  }
  
  /* ROTINA DO CSV */
  
  if(isSTN in [false,null]){ // entra na rotina do CSV apenas se não tiver dados na api da STN ou se a emissão for individual
    getFonteAdicional = { param ->
      
      def content = false
      def entidadeId = false
      def entidades = Dados.contabilidade.v1.entidades.busca(campos: "id").collect{it -> it.id}
      
      for(i in entidades) {
        param.parametros["entidadeId"] = i
        fonte = param.fonte.busca(parametros: param.parametros).collect{it -> it}
        if(fonte.size() == 0) continue;
        vl = fonte.collect{it -> BigDecimal.valueOf(Double.valueOf(it.valor))}.sum() // verifique se os valores que existem na fonte estão todos zeros ou não
        content = (vl == 0.00) ? false : true ;
        entidadeId = i
        break;
      }
      
      return [ entidade: entidadeId, isContent: content ]
    }
    
    def CSV = getFonteAdicional(
      fonte: Dados.contabilidade.v1.fonteLrfRreoAnexoRclAnterioresAtualizada,
      parametros: [ "exercicio": exercicioAnt,
                   "entidadeId": contextoExecucao.idEntidade ]
    )
    
    fonteCSV = Dados.contabilidade.v1.fonteLrfRreoAnexoRclAnterioresAtualizada;
    camposFonteCSV = "entidade,exercicio,mes,linha,chave,valor";
    
    entidadeConsolidado = "";
    if(CSV.isContent == true){
      entidades = Dados.contabilidade.v1.entidades;
      achouEntidade = "false";
      percorrer(entidades.busca(campos: "nome,id")){ entidadeFonte ->
        idCorrente = entidadeFonte.id
        if(achouEntidade == "true"){
          continuar();
        }else{
          percorrer(fonteCSV.busca(parametros: [entidadeId: idCorrente,exercicio: exercicioAnt],campos:camposFonteCSV)){ entidadeCSV->
            if(achouEntidade == "true"){
              continuar();
            }else{
              entidadeConsolidado = idCorrente;
              achouEntidade = "true";
            }
          }
        }
      }
      if(entidadeConsolidado == ""){entidadeConsolidado = idCorrente} // se realmente não existir nenhuma entidade no CSV, o ultimo idCorrente será o utilizado para acessar a fonte do CSV;
      
      /************** RECEITAS ANTERIORES ******************/
      count = 0;
      dadosBalanceteReceitaAnterior = fonteCSV.busca(campos:camposFonteCSV,
                                                     parametros: [entidadeId: entidadeConsolidado, exercicio: exercicioAnt],
                                                     ordenacao:"exercicio,mes asc")
      
      percorrer(dadosBalanceteReceitaAnterior) { balanceteReceitaAnterior ->
        
        ehCSV = true;
        
        if((Integer.valueOf(balanceteReceitaAnterior.mes) in mesParametroRCL) == false) { continuar(); }
        
        if(adm == "N" && (Integer.valueOf(balanceteReceitaAnterior.entidade) == listaEntidadesAux.find{item -> item == Integer.valueOf(balanceteReceitaAnterior.entidade)}) == false){ continuar(); }
        
        chaveRCL = [ exercicioAnoMes: "" + balanceteReceitaAnterior.exercicio + balanceteReceitaAnterior.mes ];
        count++;
        
        // (Impostos e Taxas - IPTU)
        if(balanceteReceitaAnterior.chave == "REC_TRIBUTARIA_IPTU"){
          IPTU = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          IPTU_soma += IPTU;
        }
        
        // (Impostos e Taxas - ISS)
        if(balanceteReceitaAnterior.chave == "REC_TRIBUTARIA_ISS"){
          ISS = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          ISS_soma += ISS;
        }
        
        // (Impostos e Taxas - ITBI)
        if(balanceteReceitaAnterior.chave == "REC_TRIBUTARIA_ITBI"){
          ITBI = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          ITBI_soma += ITBI;
        }
        
        // (Impostos e Taxas - IRRF)
        if(balanceteReceitaAnterior.chave == "REC_TRIBUTARIA_IRRF"){
          IRRF = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          IRRF_soma += IRRF;
        }
        
        // (Impostos e Taxas - Outros Impostos)
        if(balanceteReceitaAnterior.chave == "REC_TRIBUTARIA_OUTROS"){
          OutrosImpostosTaxas = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          OutrosImpostosTaxas_soma += OutrosImpostosTaxas;
        }
        
        // (Impostos e Taxas - Contribuicoes)
        if(balanceteReceitaAnterior.chave == "REC_CONTRIBUICOES"){
          Contribuicoes = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Contribuicoes_soma += Contribuicoes;
        }
        
        // SOMATÓRIO DE IMPOSTOS E TAXAS
        ImpostosTaxas = (IPTU + ISS + ITBI + IRRF + OutrosImpostosTaxas);
        ImpostosTaxas_soma += ImpostosTaxas;
        
        // (Patrimonial - Rendimentos Aplicacacao Financeira)
        if(balanceteReceitaAnterior.chave == "REC_PATRIMONIAL_RENDIMENTOS_APLICACAO"){
          Rend_aplic_financeira = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Rend_aplic_financeira_soma += Rend_aplic_financeira;
        }
        
        // (Patrimonial - Outras Receitas Patrimoniais)
        if(balanceteReceitaAnterior.chave == "REC_PATRIMONIAL_OUTRAS"){
          Outr_rec_patrim = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Outr_rec_patrim_soma += Outr_rec_patrim;
        }
        
        // (PATRIMONIAL)
        Rec_patrimonial = (Rend_aplic_financeira + Outr_rec_patrim);
        Rec_patrimonial_soma += Rec_patrimonial;
        
        // (Receita Agropecuaria)
        if(balanceteReceitaAnterior.chave == "REC_AGROPECUARIA"){
          Rec_agropecuaria = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Rec_agropecuaria_soma += Rec_agropecuaria;
        }
        
        // (Receita Industrial)
        if(balanceteReceitaAnterior.chave == "REC_INDUSTRIAL"){
          Rec_industrial = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Rec_industrial_soma += Rec_industrial;
        }
        
        // (Receita Servicos)
        if(balanceteReceitaAnterior.chave == "REC_SERVICOS"){
          Rec_servicos = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Rec_servicos_soma += Rec_servicos;
        }
        
        // (Cota Parte FPM)
        if(balanceteReceitaAnterior.chave == "REC_TRANSFERENCIAS_FPM"){
          Cota_parte_fpm = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Cota_parte_fpm_soma += Cota_parte_fpm;
        }
        
        // (Cota Parte ICMS)
        if(balanceteReceitaAnterior.chave == "REC_TRANSFERENCIAS_ICMS"){
          Cota_parte_icms = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Cota_parte_icms_soma += Cota_parte_icms;
        }
        
        // (Cota Parte IPVA)
        if(balanceteReceitaAnterior.chave == "REC_TRANSFERENCIAS_IPVA"){
          Cota_parte_ipva = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Cota_parte_ipva_soma += Cota_parte_ipva;
        }
        
        // (Cota Parte ITR)
        if(balanceteReceitaAnterior.chave == "REC_TRANSFERENCIAS_ITR"){
          Cota_parte_itr = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Cota_parte_itr_soma += Cota_parte_itr;
        }
        
        // (Transferencias da LC61/1989)
        if(balanceteReceitaAnterior.chave == "REC_TRANSFERENCIAS_LC_61_1989"){
          Trans_lc61_1989 = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Trans_lc61_1989_soma += Trans_lc61_1989;
        }
        
        // (Transferencias da LC87/1996)
        if(isEstadual && balanceteReceitaAnterior.chave == "REC_TRANSFERENCIAS_LC_87_1996"){
          Trans_lc87_1996 = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Trans_lc87_1996_soma += Trans_lc87_1996;
        }
        
        // (Transferencias do FUNDEB)
        if(balanceteReceitaAnterior.chave == "REC_TRANSFERENCIAS_FUNDEB"){
          Trans_FUNDEB = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Trans_FUNDEB_soma += Trans_FUNDEB;
        }
        
        //(Outras Transferencias Correntes)
        if(balanceteReceitaAnterior.chave == "REC_TRANSFERENCIAS_OUTRAS"){
          Outr_trans_correntes = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Outr_trans_correntes_soma += Outr_trans_correntes;
        }
        
        // (Outras Receitas Correntes)
        if(balanceteReceitaAnterior.chave == "REC_OUTRAS_REC_CORRENTES"){
          Outr_rec_correntes = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Outr_rec_correntes_soma += Outr_rec_correntes;
        }
        
        // SOMATÓRIO
        // (Transferencias Correntes)
        Trans_Correntes = (Cota_parte_fpm + Cota_parte_icms + Cota_parte_ipva + Cota_parte_itr + Outr_trans_correntes + Trans_lc61_1989 + Trans_lc87_1996 + Trans_FUNDEB);
        Trans_Correntes_soma += Trans_Correntes;
        
        // totalizador
        Receitas_Correntes = Numeros.arredonda((ImpostosTaxas + Contribuicoes + Rec_patrimonial + Rec_agropecuaria + Rec_industrial + Rec_servicos + Trans_Correntes + Outr_rec_correntes),2);
        Receitas_Correntes_soma += Receitas_Correntes;
        
        // (Compensações Financ. entre Regime Previdência)
        if(balanceteReceitaAnterior.chave == "DED_REC_COMPENS_REGIMES_PREVIDENCIA"){
          Compens_Financ_Reg_Prev = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Compens_Financ_Reg_Prev_soma += Compens_Financ_Reg_Prev;
        }
        
        // (Contribuicao para Plano de Previdencia do Servidor)
        if(balanceteReceitaAnterior.chave == "DED_REC_CONTRIB_SERVIDOR"){
          Contr_Plano_Prev_Serv = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Contr_Plano_Prev_Serv_soma += Contr_Plano_Prev_Serv;
        }
        
        // (Rendimentos de Aplicações de Recursos Previdenciários)
        if(balanceteReceitaAnterior.chave == "DED_REC_RENDIMENTO_APLICACOES_PREVIDENCIARIOS"){
          RendimentosPrevidenciarios = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          RendimentosPrevidenciarios_soma += RendimentosPrevidenciarios;
        }
        
        // (Deducao de Receita para Formacao do Fundeb)
        if(balanceteReceitaAnterior.chave == "DED_REC_FUNDEB"){
          Ded_rec_form_fundeb = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          Ded_rec_form_fundeb_soma += Ded_rec_form_fundeb;
        }
        
        // Transferências obrigatórias da União relativas às emendas individuais
        if(balanceteReceitaAnterior.chave == "REC_TRANSF_EMENDAS_INDIVIDUAIS"){
          TransfObrigatoriaIndividuais = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          TransfObrigatoriaIndividuais_soma += TransfObrigatoriaIndividuais;
        }
        
        // Transferências obrigatórias da União relativas às emendas de bancada
        if(balanceteReceitaAnterior.chave == "REC_TRANSF_EMENDAS_BANCADA"){
          TransfObrigatoriaBancada = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          TransfObrigatoriaBancada_soma += TransfObrigatoriaBancada;
        }
        
        // Transferências da União relativas à remuneração dos agentes comunitários de saúde e de combate às endemias
        if(balanceteReceitaAnterior.chave == "REC_TRANSF_AGENTES_COMUNITARIOS"){
          RecursosAgentesComunitarios = Numeros.arredonda(Numeros.numero(balanceteReceitaAnterior.valor),2);
          RecursosAgentesComunitarios_soma += RecursosAgentesComunitarios;
        }
        
        // (Deducao de Outras Receitas)
        Ded_outr_receitas = 0.0;
        Ded_outr_receitas_soma += Ded_outr_receitas;
        
        // (Deducoes)
        Deducoes = (Compens_Financ_Reg_Prev + Contr_Plano_Prev_Serv + RendimentosPrevidenciarios + Ded_rec_form_fundeb + Ded_outr_receitas);
        Deducoes_soma += Deducoes;
        
        // (Receita Corrente Liquida)
        Receita_Corrente_Liquida = (Receitas_Correntes - Deducoes);
        Receita_Corrente_Liquida_soma += Receita_Corrente_Liquida;
        
        mapaRCL[chaveRCL] = [
          anoAnterior: balanceteReceitaAnterior.exercicio,
          mesAnterior: balanceteReceitaAnterior.mes,
          valorReceitasCorrentes: mapaRCL[chaveRCL].valorReceitasCorrentes + Receitas_Correntes,
          valorImpostosTaxas: mapaRCL[chaveRCL].valorImpostosTaxas + ImpostosTaxas,
          valorIPTU: mapaRCL[chaveRCL].valorIPTU + IPTU,
          valorISS: mapaRCL[chaveRCL].valorISS + ISS,
          valorITBI: mapaRCL[chaveRCL].valorITBI + ITBI,
          valorIRRF: mapaRCL[chaveRCL].valorIRRF + IRRF,
          valorOutrosImpostos: mapaRCL[chaveRCL].valorOutrosImpostos + OutrosImpostosTaxas,
          valorContribuicoes: mapaRCL[chaveRCL].valorContribuicoes + Contribuicoes,
          valorPatrimonial: mapaRCL[chaveRCL].valorPatrimonial + Rec_patrimonial,
          valorRendimentos: mapaRCL[chaveRCL].valorRendimentos + Rend_aplic_financeira,
          valorOutrasReceitasPatrimoniais: mapaRCL[chaveRCL].valorOutrasReceitasPatrimoniais + Outr_rec_patrim,
          valorAgropecuaria: mapaRCL[chaveRCL].valorAgropecuaria + Rec_agropecuaria,
          valorIndustrial: mapaRCL[chaveRCL].valorIndustrial + Rec_industrial,
          valorServicos: mapaRCL[chaveRCL].valorServicos + Rec_servicos,
          valorTransfCorrentes: mapaRCL[chaveRCL].valorTransfCorrentes + Trans_Correntes,
          valorCotaParteFPM: mapaRCL[chaveRCL].valorCotaParteFPM + Cota_parte_fpm,
          valorCotaParteICMS: mapaRCL[chaveRCL].valorCotaParteICMS + Cota_parte_icms,
          valorCotaParteIPVA: mapaRCL[chaveRCL].valorCotaParteIPVA + Cota_parte_ipva,
          valorCotaParteITR: mapaRCL[chaveRCL].valorCotaParteITR + Cota_parte_itr,
          valorOutrasTransfCorrentes: mapaRCL[chaveRCL].valorOutrasTransfCorrentes + Outr_trans_correntes,
          valorTransfLC61: mapaRCL[chaveRCL].valorTransfLC61 + Trans_lc61_1989,
          valorTransfLC87: mapaRCL[chaveRCL].valorTransfLC87 + Trans_lc87_1996,
          valorTransFUNDEB: mapaRCL[chaveRCL].valorTransFUNDEB + Trans_FUNDEB,
          valorOutrasReceitasCorrentes: mapaRCL[chaveRCL].valorOutrasReceitasCorrentes + Outr_rec_correntes,
          valorDeducoes: mapaRCL[chaveRCL].valorDeducoes + Deducoes,
          valorContribServidor: mapaRCL[chaveRCL].valorContribServidor + Contr_Plano_Prev_Serv,
          valorRendimentosPrevidenciarios: mapaRCL[chaveRCL].valorRendimentosPrevidenciarios + RendimentosPrevidenciarios,
          valorCompensFinancRegPrev: mapaRCL[chaveRCL].valorCompensFinancRegPrev + Compens_Financ_Reg_Prev,
          valorDeducaoFundeb: mapaRCL[chaveRCL].valorDeducaoFundeb + Ded_rec_form_fundeb,
          valorReceitaCorrenteLiquida: mapaRCL[chaveRCL].valorReceitaCorrenteLiquida + Receita_Corrente_Liquida,
          valorTransfObrigatoriaIndividuais: mapaRCL[chaveRCL].valorTransfObrigatoriaIndividuais + TransfObrigatoriaIndividuais,
          valorTransfObrigatoriaBancada: mapaRCL[chaveRCL].valorTransfObrigatoriaBancada + TransfObrigatoriaBancada,
          valorRecursosAgentesComunitarios: mapaRCL[chaveRCL].valorRecursosAgentesComunitarios + RecursosAgentesComunitarios,
          valorReceitaCorrenteLiquidaAjustada_1: mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_1 + (Receita_Corrente_Liquida - TransfObrigatoriaIndividuais),
          valorReceitaCorrenteLiquidaAjustada_2: mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_2 + (Receita_Corrente_Liquida - (TransfObrigatoriaIndividuais + TransfObrigatoriaBancada + RecursosAgentesComunitarios)),
        ]
        
        Receitas_Correntes = 0.0;
        ImpostosTaxas = 0.0;
        IPTU = 0.0;
        ISS = 0.0;
        ITBI = 0.0;
        IRRF = 0.0;
        OutrosImpostosTaxas = 0.0;
        Contribuicoes = 0.0;
        Rec_patrimonial = 0.0;
        Rend_aplic_financeira = 0.0;
        Rec_agropecuaria = 0.0;
        Rec_industrial = 0.0;
        Rec_servicos = 0.0;
        Trans_Correntes = 0.0;
        Cota_parte_fpm = 0.0;
        Cota_parte_icms = 0.0;
        Cota_parte_ipva = 0.0;
        Cota_parte_itr = 0.0;
        Outr_trans_correntes = 0.0;
        Trans_lc61_1989 = 0.0;
        Trans_lc87_1996 = 0.0;
        Trans_FUNDEB = 0.0;
        Outr_rec_correntes = 0.0;
        Deducoes = 0.0;
        Contr_Plano_Prev_Serv = 0.0;
        RendimentosPrevidenciarios = 0.0;
        Compens_Financ_Reg_Prev = 0.0;
        Ded_rec_form_fundeb = 0.0;
        Receita_Corrente_Liquida = 0.0;
        Outr_rec_patrim = 0.0;
        TransfObrigatoriaIndividuais = 0.0;
        TransfObrigatoriaBancada = 0.0;
        RecursosAgentesComunitarios = 0.0;
      }
    } // FIM DO CSV.isContent
  }
  
  /* INTERAÇÃO COM AS MOVIMENTAÇÕES DO EXERCICIO ATUAL */
  
  isSTNCSV = (ehCSV || isSTN) ? true : false
  
  if(isSTNCSV || params.mes == 12){
    criterioFonte = "exercicio.ano = $exercicio and mes in ($mesParametro)"
  }else{
    criterioFonte = "((exercicio.ano = $exercicio and mes in ($mesParametro)) or (exercicio.ano = $exercicioAnt and mes in ($mesParametroAnterior)))"
  }
  
  if(adm == "N"){
    criterioFonte += " and entidade.id in ($entidade)";
  }
  
  balanceteReceitaFonte = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita;
  
  camposFonte = "id,exercicio.ano,mes,valorPrevisto,valorAlteracao,valorRealizado,deducaoExercicio.deducaoReceita.tipo,deducaoExercicio.deducaoReceita.id,";
  camposFonte += "receita.natureza(marcadores,numero),recurso(id,numero), entidade.id";
  ordenacaoFonte = "exercicio.ano,mes asc";
  
  dadosBalanceteReceitaFonte = balanceteReceitaFonte.busca(campos: camposFonte,
                                                           criterio: criterioFonte,
                                                           ordenacao: ordenacaoFonte)
  
  percorrer(dadosBalanceteReceitaFonte) { balanceteReceita ->
    
    isDeducaoFundeb = (balanceteReceita.deducaoExercicio.deducaoReceita.tipo != "FUNDEB" ? false : true);
    
    naturezaReceita1D = Caracteres.subTexto(balanceteReceita.receita.natureza.numero,0,1);
    naturezaReceita2D = Caracteres.subTexto(balanceteReceita.receita.natureza.numero,0,2);
    naturezaReceita3D = Caracteres.subTexto(balanceteReceita.receita.natureza.numero,0,3);
    naturezaReceita4D = Caracteres.subTexto(balanceteReceita.receita.natureza.numero,0,4);
    naturezaReceita6D = Caracteres.subTexto(balanceteReceita.receita.natureza.numero,0,6);
    naturezaReceita7D = Caracteres.subTexto(balanceteReceita.receita.natureza.numero,0,7);
    
    chaveRCL = [ exercicioAnoMes: "" + balanceteReceita.exercicio.ano + balanceteReceita.mes ]
    
    parametrosLRFEstadual = [ recurso: balanceteReceita.recurso.numero ]
    recurso = balanceteReceita.recurso.numero;
    
    fontePadrao = balanceteReceita.recurso.numero.subTexto(6,4);
    origemRecurso = balanceteReceita.recurso.numero.subTexto(10,2);
    
    marcadores = balanceteReceita.receita.natureza.marcadores;
    
    //* @CON-120936: Criada regra para validar o exercício no cômputo do valor previsto, pois estava considerando alterações orçamentárias de períodos anteriores
    valorPrevistoExercicio = (balanceteReceita.exercicio.ano == exercicio ? (Numeros.arredonda(balanceteReceita.valorPrevisto,2) + Numeros.arredonda(balanceteReceita.valorAlteracao,2)) : 0.0);
    
    if(!isDeducaoFundeb){
      
      // Impostos, Taxas e Contribuições de Melhorias
      if(naturezaReceita2D in ["11"]) {
        ImpostosTaxas = Numeros.arredonda(balanceteReceita.valorRealizado,2);
        ImpostosTaxas_soma += ImpostosTaxas;
        valorImpostosTaxas_prev += valorPrevistoExercicio;
      }
      
      // IPTU
      if(naturezaReceita6D in ["111250"]) {
        IPTU = Numeros.arredonda(balanceteReceita.valorRealizado,2);
        IPTU_soma += IPTU;
        valorIPTU_prev += valorPrevistoExercicio;
      }
      
      // ISS
      if(naturezaReceita7D in ["1114511","1114512"]) {
        ISS =  Numeros.arredonda(balanceteReceita.valorRealizado,2);
        ISS_soma += ISS;
        valorISS_prev += valorPrevistoExercicio;
      }
      
      // (ITBI)
      if(naturezaReceita6D in ["111253"]) {
        ITBI = Numeros.arredonda(balanceteReceita.valorRealizado,2);
        ITBI_soma += ITBI;
        valorITBI_prev += valorPrevistoExercicio;
      }
      
      // (IRRF)
      if(naturezaReceita6D in ["111303"]) {
        IRRF = Numeros.arredonda(balanceteReceita.valorRealizado,2);
        IRRF_soma += IRRF;
        valorIRRF_prev += valorPrevistoExercicio;
      }
      
      //Outros Impostos, Taxas e Contribuições de Melhoria
      OutrosImpostosTaxas = (ImpostosTaxas - (IPTU + ISS + ITBI + IRRF));
      OutrosImpostosTaxas_soma += OutrosImpostosTaxas;
      
      // (Contribuicoes)
      if(naturezaReceita2D in ["12"]) {
        Contribuicoes = Numeros.arredonda(balanceteReceita.valorRealizado,2);
        Contribuicoes_soma += Contribuicoes;
        valorContribuicoes_prev += valorPrevistoExercicio;
      }
      
      // (Patrimonial)
      if(naturezaReceita2D in ["13"]) {
        Rec_patrimonial = Numeros.arredonda(balanceteReceita.valorRealizado,2);
        Rec_patrimonial_soma += Rec_patrimonial;
        valorRec_patrimonial_prev += valorPrevistoExercicio;
      }
      
      // (Rendimentos Aplicacacao Financeira)
      if(naturezaReceita6D in ["132101","132102","132103","132104","132105","132999"]) {
        Rend_aplic_financeira = Numeros.arredonda(balanceteReceita.valorRealizado,2);
        Rend_aplic_financeira_soma += Rend_aplic_financeira;
        valorRend_aplic_financeira_prev += valorPrevistoExercicio;
      }
      
      // (Receita Agropecuaria)
      if(naturezaReceita2D in ["14"]) {
        Rec_agropecuaria = Numeros.arredonda(balanceteReceita.valorRealizado,2);
        Rec_agropecuaria_soma += Rec_agropecuaria;
        valorRec_agropecuaria_prev += valorPrevistoExercicio;
      }
      
      // (Receita Industrial)
      if(naturezaReceita2D in ["15"]) {
        Rec_industrial = Numeros.arredonda(balanceteReceita.valorRealizado,2);
        Rec_industrial_soma += Rec_industrial;
        valorRec_industrial_prev += valorPrevistoExercicio;
      }
      
      // (Receita Servicos) 
      if(naturezaReceita2D in ["16"]) {
        Rec_servicos = Numeros.arredonda(balanceteReceita.valorRealizado,2);
        Rec_servicos_soma += Rec_servicos;
        valorRec_servicos_prev += valorPrevistoExercicio;
      }
      
      //? @CON-141847: Alterada regra para desconsiderar deduções do tipo FUNDEB
      if(isEstadual ? !isDeducaoFundeb : (balanceteReceita.deducaoExercicio.deducaoReceita.id != nulo)) {
        
        // (Transferencias Correntes)
        if(naturezaReceita2D in ["17"]) {
          Trans_Correntes = Numeros.arredonda(balanceteReceita.valorRealizado,2);
          Trans_Correntes_soma += Trans_Correntes;
          valorTrans_Correntes_prev += valorPrevistoExercicio;
        }
        
        // (Cota Parte FPM)
        if(naturezaReceita7D in ["1711511","1711512"]) {
          Cota_parte_fpm = Numeros.arredonda(balanceteReceita.valorRealizado,2);
          Cota_parte_fpm_soma += Cota_parte_fpm;
          valorCota_parte_fpm_prev += valorPrevistoExercicio;
        }
        
        // (Cota Parte ICMS)
        if(naturezaReceita6D in ["172150"]) {
          Cota_parte_icms = Numeros.arredonda(balanceteReceita.valorRealizado,2);
          Cota_parte_icms_soma += Cota_parte_icms;
          valorCota_parte_icms_prev += valorPrevistoExercicio;
        }
        
        // (Cota Parte IPVA)
        if(naturezaReceita6D in ["172151"]) {
          Cota_parte_ipva = Numeros.arredonda(balanceteReceita.valorRealizado,2);
          Cota_parte_ipva_soma += Cota_parte_ipva;
          valorCota_parte_ipva_prev += valorPrevistoExercicio;
        }
        
        // (Cota Parte ITR)
        if(naturezaReceita6D in ["171152"]) {
          Cota_parte_itr = Numeros.arredonda(balanceteReceita.valorRealizado,2);
          Cota_parte_itr_soma += Cota_parte_itr;
          valorCota_parte_itr_prev += valorPrevistoExercicio;
        }
        
        // (Transferencias da LC61/1989)
        if(naturezaReceita6D in ["172152"]) {
          Trans_lc61_1989 = Numeros.arredonda(balanceteReceita.valorRealizado,2);
          Trans_lc61_1989_soma += Trans_lc61_1989;
          valorTrans_lc61_1989_prev += valorPrevistoExercicio;
        }
        
        // (Transferencias da LC87/1996)
        if(isEstadual && naturezaReceita6D in ["171951"]) { 
          Trans_lc87_1996 = Numeros.arredonda(balanceteReceita.valorRealizado,2);
          Trans_lc87_1996_soma += Trans_lc87_1996;
          valorTrans_lc87_1996_prev += valorPrevistoExercicio;
        }
        
      } //Fim balanceteReceita.deducaoExercicio.deducaoReceita.id != nulo
      
      // (Outras Receitas Correntes)
      if(naturezaReceita2D in ["19"]) {
        Outr_rec_correntes = Numeros.arredonda(balanceteReceita.valorRealizado,2);
        Outr_rec_correntes_soma += Outr_rec_correntes;
        valorOutr_rec_correntes_prev += valorPrevistoExercicio;
      }
      
    } //Fim !isDeducaoFundeb
    
    if(balanceteReceita.deducaoExercicio.deducaoReceita.id != nulo) {
      
      // (Transferencias do FUNDEB)
      if(naturezaReceita4D in ["1715"] || naturezaReceita6D in ["175150"]) {
        Trans_FUNDEB = Numeros.arredonda(balanceteReceita.valorRealizado,2);
        Trans_FUNDEB_soma += Trans_FUNDEB;
        valorTrans_FUNDEB_prev += valorPrevistoExercicio;
      }
      
    } //Fim balanceteReceita.deducaoExercicio.deducaoReceita.id != nulo
    
    // (Compensações Financ. entre Regime Previdência)
    if(isEstadual ? naturezaReceita6D in ["199901","199903"] : naturezaReceita6D in ["199903"]) {
      Compens_Financ_Reg_Prev = Numeros.arredonda(balanceteReceita.valorRealizado,2);
      Compens_Financ_Reg_Prev_soma += Compens_Financ_Reg_Prev;
      valorCompens_Financ_Reg_Prev_prev += valorPrevistoExercicio;
    }
    
    // (Contribuicao para Plano de Previdencia do Servidor)
    //? @CON-143640: TCE-SC (10001): com a variável = 'E', deduz também os aportes para cobertura do déficit atuarial do RPPS (1.9.9.9.01)
    if(isEstadual ? naturezaReceita6D in ["121501","121502","121503","121550","121551"] : naturezaReceita6D in (isEstadualEF ? ["121501","121502","121503","121550","121551","199901"] : ["121501","121502","121503","121550","121551"])) {
      Contr_Plano_Prev_Serv = Numeros.arredonda(balanceteReceita.valorRealizado,2);
      Contr_Plano_Prev_Serv_soma += Contr_Plano_Prev_Serv;
      valorContr_Plano_Prev_Serv_prev += valorPrevistoExercicio;
    }
    
    // (Rendimentos de Aplicações de Recursos Previdenciários)
    if(isEstadual ? ((naturezaReceita3D == "132" && origemRecurso == "08") || (naturezaReceita6D == "132104" && origemRecurso != "08")) : naturezaReceita6D in ["132104"]) {
      RendimentosPrevidenciarios = Numeros.arredonda(balanceteReceita.valorRealizado,2);
      RendimentosPrevidenciarios_soma += RendimentosPrevidenciarios;
      valorRendimentosAplicacoesPrevidenciarios_prev += valorPrevistoExercicio;
    }
    
    // (Deducao de Receita para Formacao do Fundeb)
    if(isDeducaoFundeb && (isEstadual ? naturezaReceita2D in ["17"] : naturezaReceita1D in ["1"])) {
      Ded_rec_form_fundeb = Numeros.arredonda(balanceteReceita.valorRealizado*-1,2);
      Ded_rec_form_fundeb_soma += Ded_rec_form_fundeb;
      valorDed_rec_form_fundeb_prev += (valorPrevistoExercicio*-1);
    }
    
    //* CON-126390: Regra com adequação do TCE-SC, referente as linhas de 'Transferências da União'
    //? @CON-141847: Alterada regra para desconsiderar novas fontes de recurso
    // Transferências obrigatórias da União relativas às emendas individuais
    //? @CON-143640: TCE-SC (918110 e 920109): com a variável = 'E', natureza 1 com CO 3110 e 3210
    if(isEstadual ? (naturezaReceita2D in ["17"] && origemRecurso == "12" && fontePadrao in ["1017","1083","1084","1085","1086","1087","1088","1089"] == false) : //? Regra para o modelo do PR
       (isEstadualEF ? (naturezaReceita1D in ["1"] && (usaConfigSTN ? (mapConfigSTN[recurso] && mapConfigSTN[recurso].codExecucao in ["3110","3210"]) : isEmendaIndividual(marcadores))) : //? @CON-126390: Regra para quando possuir a variável para configurada o modelo estadual
        (balanceteReceita.exercicio.ano == exercicioAnt ? (naturezaReceita3D in ["171"] && (usaConfigSTN ? (mapConfigSTN[recurso] && mapConfigSTN[recurso].codExecucao == "3110") : isEmendaIndividual(marcadores))) :
         (naturezaReceita3D in ["171"] && (usaConfigSTN ? (mapConfigSTN[recurso] && mapConfigSTN[recurso].codExecucao in ["3110","3111"]) : isEmendaIndividual(marcadores)))) ) ) {
      TransfObrigatoriaIndividuais = Numeros.arredonda(balanceteReceita.valorRealizado,2);
      valorTransfObrigatoriaIndividuais_prev += valorPrevistoExercicio;
      TransfObrigatoriaIndividuais_soma += TransfObrigatoriaIndividuais;
    }
    
    // Transferências obrigatórias da União relativas às emendas de bancada
    //? @CON-143640: TCE-SC (920001): com a variável = 'E', natureza 1 com CO 3120, qualquer fonte
    if(isEstadual ? (naturezaReceita2D in ["17"] && origemRecurso == "12" && fontePadrao == "1017") : //? Regra para o modelo do PR
       (isEstadualEF ? (naturezaReceita1D in ["1"] && (usaConfigSTN ? (mapConfigSTN[recurso] && mapConfigSTN[recurso].codExecucao == "3120") : isEmendaBancada(marcadores) ) ) : //? @CON-126390: Regra para quando possuir a variável para configurada o modelo estadual
        (balanceteReceita.exercicio.ano == exercicioAnt ? (naturezaReceita3D in ["171"] && (usaConfigSTN ? (mapConfigSTN[recurso] && !(mapConfigSTN[recurso].fonteDestinacao =~ /^.604/) && mapConfigSTN[recurso].codExecucao == "3120") : isEmendaBancada(marcadores))) : 
         (naturezaReceita3D in ["171"] && (usaConfigSTN ? (mapConfigSTN[recurso] && !(mapConfigSTN[recurso].fonteDestinacao =~ /^.604/) && mapConfigSTN[recurso].codExecucao in ["3120","3121"]) : isEmendaBancada(marcadores)))) ) ) {
      TransfObrigatoriaBancada = Numeros.arredonda(balanceteReceita.valorRealizado,2);
      valorTransfObrigatoriaBancada_prev += valorPrevistoExercicio;
      TransfObrigatoriaBancada_soma += TransfObrigatoriaBancada;
    }
    
    //Federal - Transferências da União relativas à remuneração dos agentes comunitários de saúde e de combate às endemias (CF, art. 198, §11)(VII)
    //PR - Recursos destinadas ao pagamento dos agentes comunitários de saúde e dos agentes de combate às endemias (§ 11 do art. 198, da CF - EC 120/22) (VII)
    //? @CON-143640: TCE-SC (622000): com a variável = 'E', natureza 1 com FR 604, qualquer CO
    if(isEstadual ? (naturezaReceita1D == "1" && fontePadrao == "1051") : //? Regra para o modelo do PR
       (isEstadualEF ? (naturezaReceita1D in ["1"] && (usaConfigSTN ? (mapConfigSTN[recurso] && mapConfigSTN[recurso].fonteDestinacao =~ /^.604/) : isRemuneracaoACSACE(marcadores))) : //? @CON-126390: Regra para quando possuir a variável para configurada o modelo estadual
        (naturezaReceita3D in ["171"] && (usaConfigSTN ? (mapConfigSTN[recurso] && mapConfigSTN[recurso].fonteDestinacao =~ /^.604/ && mapConfigSTN[recurso].codExecucao != "3120") : isRemuneracaoACSACE(marcadores))) ) ) {
      RecursosAgentesComunitarios = Numeros.arredonda(balanceteReceita.valorRealizado,2);
      valorRecursosAgentesComunitarios_prev += valorPrevistoExercicio;
      RecursosAgentesComunitarios_soma += RecursosAgentesComunitarios;
    }
    
    /* Somatórios */
    
    // (Outras Receitas Patrimoniais) 
    Outr_rec_patrim = (Rec_patrimonial - Rend_aplic_financeira);
    Outr_rec_patrim_soma += Outr_rec_patrim;
    
    //(Outras Transferencias Correntes)
    Outr_trans_correntes = (Trans_Correntes - (Cota_parte_fpm + Cota_parte_icms + Cota_parte_ipva + Cota_parte_itr + Trans_lc61_1989 + Trans_lc87_1996 + Trans_FUNDEB));
    Outr_trans_correntes_soma += Outr_trans_correntes;
    
    // (Receitas Correntes)
    Receitas_Correntes = (ImpostosTaxas + Contribuicoes + Rec_patrimonial + Rec_agropecuaria + Rec_industrial + Rec_servicos + Trans_Correntes + Outr_rec_correntes);
    Receitas_Correntes_soma += Receitas_Correntes;
    
    // (Deducao de Outras Receitas)
    Ded_outr_receitas = 0.0;
    Ded_outr_receitas_soma += Ded_outr_receitas;
    
    // somatório da previsao atualizada
    valorDed_outr_receitas_prev += Ded_outr_receitas;
    
    // (Deducoes)
    Deducoes = (Compens_Financ_Reg_Prev + Contr_Plano_Prev_Serv + RendimentosPrevidenciarios + Ded_rec_form_fundeb + Ded_outr_receitas);
    Deducoes_soma += Deducoes;
    
    // (Receita Corrente Liquida)
    Receita_Corrente_Liquida = (Receitas_Correntes - Deducoes);
    Receita_Corrente_Liquida_soma += Receita_Corrente_Liquida;
    
    mapaRCL[chaveRCL] << [
      anoAnterior: balanceteReceita.exercicio.ano,
      mesAnterior: balanceteReceita.mes,
      valorReceitasCorrentes: mapaRCL[chaveRCL].valorReceitasCorrentes + Receitas_Correntes,
      valorImpostosTaxas: mapaRCL[chaveRCL].valorImpostosTaxas + ImpostosTaxas,
      valorIPTU: mapaRCL[chaveRCL].valorIPTU + IPTU,
      valorISS: mapaRCL[chaveRCL].valorISS + ISS,
      valorITBI: mapaRCL[chaveRCL].valorITBI + ITBI,
      valorIRRF: mapaRCL[chaveRCL].valorIRRF + IRRF,
      valorOutrosImpostos: mapaRCL[chaveRCL].valorOutrosImpostos + OutrosImpostosTaxas,
      valorContribuicoes: mapaRCL[chaveRCL].valorContribuicoes + Contribuicoes,
      valorPatrimonial: mapaRCL[chaveRCL].valorPatrimonial + Rec_patrimonial,
      valorRendimentos: mapaRCL[chaveRCL].valorRendimentos + Rend_aplic_financeira,
      valorOutrasReceitasPatrimoniais: mapaRCL[chaveRCL].valorOutrasReceitasPatrimoniais + Outr_rec_patrim,
      valorAgropecuaria: mapaRCL[chaveRCL].valorAgropecuaria + Rec_agropecuaria,
      valorIndustrial: mapaRCL[chaveRCL].valorIndustrial + Rec_industrial,
      valorServicos: mapaRCL[chaveRCL].valorServicos + Rec_servicos,
      valorTransfCorrentes: mapaRCL[chaveRCL].valorTransfCorrentes + Trans_Correntes,
      valorCotaParteFPM: mapaRCL[chaveRCL].valorCotaParteFPM + Cota_parte_fpm,
      valorCotaParteICMS: mapaRCL[chaveRCL].valorCotaParteICMS + Cota_parte_icms,
      valorCotaParteIPVA: mapaRCL[chaveRCL].valorCotaParteIPVA + Cota_parte_ipva,
      valorCotaParteITR: mapaRCL[chaveRCL].valorCotaParteITR + Cota_parte_itr,
      valorOutrasTransfCorrentes: mapaRCL[chaveRCL].valorOutrasTransfCorrentes + Outr_trans_correntes,
      valorTransfLC61: mapaRCL[chaveRCL].valorTransfLC61 + Trans_lc61_1989,
      valorTransfLC87: mapaRCL[chaveRCL].valorTransfLC87 + Trans_lc87_1996,
      valorTransFUNDEB: mapaRCL[chaveRCL].valorTransFUNDEB + Trans_FUNDEB,
      valorOutrasReceitasCorrentes: mapaRCL[chaveRCL].valorOutrasReceitasCorrentes + Outr_rec_correntes,
      valorDeducoes: mapaRCL[chaveRCL].valorDeducoes + Deducoes,
      valorContribServidor: mapaRCL[chaveRCL].valorContribServidor + Contr_Plano_Prev_Serv,
      valorRendimentosPrevidenciarios: mapaRCL[chaveRCL].valorRendimentosPrevidenciarios + RendimentosPrevidenciarios,
      valorCompensFinancRegPrev: mapaRCL[chaveRCL].valorCompensFinancRegPrev + Compens_Financ_Reg_Prev,
      valorDeducaoFundeb: mapaRCL[chaveRCL].valorDeducaoFundeb + Ded_rec_form_fundeb,
      valorReceitaCorrenteLiquida: mapaRCL[chaveRCL].valorReceitaCorrenteLiquida + Receita_Corrente_Liquida,
      valorTransfObrigatoriaIndividuais: mapaRCL[chaveRCL].valorTransfObrigatoriaIndividuais + TransfObrigatoriaIndividuais,
      valorTransfObrigatoriaBancada: mapaRCL[chaveRCL].valorTransfObrigatoriaBancada + TransfObrigatoriaBancada,
      valorRecursosAgentesComunitarios: mapaRCL[chaveRCL].valorRecursosAgentesComunitarios + RecursosAgentesComunitarios,
      valorReceitaCorrenteLiquidaAjustada_1: mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_1 + (Receita_Corrente_Liquida - TransfObrigatoriaIndividuais),
      valorReceitaCorrenteLiquidaAjustada_2: mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_2 + (Receita_Corrente_Liquida - (TransfObrigatoriaIndividuais + TransfObrigatoriaBancada + RecursosAgentesComunitarios))
    ]
    
    ImpostosTaxas = 0.0;
    IPTU = 0.0;
    ISS = 0.0;
    ITBI = 0.0;
    IRRF = 0.0;
    OutrosImpostosTaxas = 0.0;
    Contribuicoes = 0.0;
    Rec_patrimonial = 0.0;
    Rend_aplic_financeira = 0.0;
    Rec_agropecuaria = 0.0;
    Rec_industrial = 0.0;
    Rec_servicos = 0.0;
    Trans_Correntes = 0.0;
    Cota_parte_fpm = 0.0;
    Cota_parte_icms = 0.0;
    Cota_parte_ipva = 0.0;
    Cota_parte_itr = 0.0;
    Trans_lc61_1989 = 0.0;
    Trans_lc87_1996 = 0.0;
    Outr_rec_correntes = 0.0;
    Trans_FUNDEB = 0.0;
    Compens_Financ_Reg_Prev = 0.0;
    Contr_Plano_Prev_Serv = 0.0;
    RendimentosPrevidenciarios = 0.0;
    Ded_rec_form_fundeb = 0.0;
    TransfObrigatoriaIndividuais = 0.0;
    TransfObrigatoriaBancada = 0.0;
    RecursosAgentesComunitarios = 0.0;
    
  }//Fim balanceteReceita
  
  
  //? @CON-138079: Adicionada regra para as entidades de Administração Indireta
  if(isEstadual && params.listaEntidadeIndireta) {
    for(ent in params.listaEntidadeIndireta) {
      for(exerc in exercicioAnt..exercicio) {
        
        for(mes in (exerc == exercicioAnt ? mesParametroRCL : (mesParametro.split(",").collect{ Integer.valueOf(it) }) )) {
          
          dataIni = Datas.data(exerc, mes, 1).format("yyyy-MM-dd");
          dataFin = utilitarios.ultimoDiaMes(mes, exerc).format("yyyy-MM-dd");
          idPlanoContas = utilitarios.getPlanoContas(ent, exerc);
          
          p_Balancete =  [ exercicio: exerc,
                          entidadeId: ent,
                          configuracaoPlanoContasId: idPlanoContas,
                          dataInicial: dataIni,
                          dataFinal: dataFin ]
          
          fonteBalancete = Dados.contabilidade.v1.balanceteDinamico;
          camposBalancete = "conta(id,tipo,nivel,descricao,mascara,mascaraFormatada,mascaraReduzida,mascaraReduzidaFormatada), saldoAnterior, totalDebito, totalCredito, saldoAtual";
          
          criterioBalancete = "conta.mascara like '41*' or conta.mascara like '42*' or conta.mascara like '43*' or conta.mascara like '44*' or conta.mascara like '49*'"
          
          chaveRCL = [ exercicioAnoMes: ("" + exerc + mes) ]
          
          dadosBalancete = fonteBalancete.busca(campos: camposBalancete,
                                                criterio: criterioBalancete,
                                                parametros: p_Balancete);
          
          percorrer(dadosBalancete) { itBD ->
            
            mascara2D = itBD.conta.mascaraReduzida.take(2);
            mascara3D = itBD.conta.mascaraReduzida.take(3);
            mascara4D = itBD.conta.mascaraReduzida.take(4);
            
            saldoAtual = (mes == 1 ? Numeros.arredonda(itBD.saldoAtual, 2) : Numeros.arredonda((itBD.saldoAtual - itBD.saldoAnterior), 2) );
            saldoAtual = (saldoAtual < 0 ? saldoAtual.abs() : saldoAtual);
            
            switch([mascara2D: mascara2D, mascara3D: mascara3D, mascara4D: mascara4D, nivel: itBD.conta.nivel]) {
              case { it -> it.mascara2D in ["41"] && it.nivel == 2 }:
                //? Outros Impostos, Taxas e Contribuições de Melhoria
                mapaRCL[chaveRCL].put("valorOutrosImpostos", (mapaRCL[chaveRCL].valorOutrosImpostos + saldoAtual));
              OutrosImpostosTaxas_soma += saldoAtual;
              
              //? Impostos, Taxas e Contribuições de Melhoria
              mapaRCL[chaveRCL].put("valorImpostosTaxas", (mapaRCL[chaveRCL].valorImpostosTaxas + saldoAtual));
              ImpostosTaxas_soma += saldoAtual;
              //? RECEITAS CORRENTES (I)
              mapaRCL[chaveRCL].put("valorReceitasCorrentes", (mapaRCL[chaveRCL].valorReceitasCorrentes + saldoAtual));
              Receitas_Correntes_soma += saldoAtual;
              
              //? RECEITA CORRENTE LÍQUIDA (III) = (I - II)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquida", mapaRCL[chaveRCL].valorReceitaCorrenteLiquida + saldoAtual);
              Receita_Corrente_Liquida_soma += saldoAtual;
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DE ENDIVIDAMENTO (V) = (III - IV)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_1", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_1 + saldoAtual);
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DA DESPESA COM PESSOAL (IX) = (V - VI - VII - VIII)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_2", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_2 + saldoAtual);
              break;
              case { it -> it.mascara2D in ["42"] && it.nivel == 2 }:
                //? Contribuições
                mapaRCL[chaveRCL].put("valorContribuicoes", (mapaRCL[chaveRCL].valorContribuicoes + saldoAtual));
              Contribuicoes_soma += saldoAtual;
              
              //? RECEITAS CORRENTES (I)
              mapaRCL[chaveRCL].put("valorReceitasCorrentes", (mapaRCL[chaveRCL].valorReceitasCorrentes + saldoAtual));
              Receitas_Correntes_soma += saldoAtual;
              
              //? RECEITA CORRENTE LÍQUIDA (III) = (I - II)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquida", mapaRCL[chaveRCL].valorReceitaCorrenteLiquida + saldoAtual);
              Receita_Corrente_Liquida_soma += saldoAtual;
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DE ENDIVIDAMENTO (V) = (III - IV)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_1", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_1 + saldoAtual);
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DA DESPESA COM PESSOAL (IX) = (V - VI - VII - VIII)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_2", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_2 + saldoAtual);
              break;
              case { it -> it.mascara2D in ["44"] && it.nivel == 2 }:
                //? Rendimentos de Aplicação Financeira
                mapaRCL[chaveRCL].put("valorRendimentos", (mapaRCL[chaveRCL].valorRendimentos + saldoAtual));
              Rend_aplic_financeira_soma += saldoAtual;
              
              //? Receita Patrimonial
              mapaRCL[chaveRCL].put("valorPatrimonial", (mapaRCL[chaveRCL].valorPatrimonial + saldoAtual));
              Rec_patrimonial_soma += saldoAtual;
              
              //? RECEITAS CORRENTES (I)
              mapaRCL[chaveRCL].put("valorReceitasCorrentes", (mapaRCL[chaveRCL].valorReceitasCorrentes + saldoAtual));
              Receitas_Correntes_soma += saldoAtual;
              
              //? RECEITA CORRENTE LÍQUIDA (III) = (I - II)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquida", mapaRCL[chaveRCL].valorReceitaCorrenteLiquida + saldoAtual);
              Receita_Corrente_Liquida_soma += saldoAtual;
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DE ENDIVIDAMENTO (V) = (III - IV)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_1", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_1 + saldoAtual);
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DA DESPESA COM PESSOAL (IX) = (V - VI - VII - VIII)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_2", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_2 + saldoAtual);
              break;
              case { it -> it.mascara3D in ["431","432"] && it.nivel == 3 }:
                //? Receita Industrial
                mapaRCL[chaveRCL].put("valorIndustrial", (mapaRCL[chaveRCL].valorIndustrial + saldoAtual));
              Rec_industrial_soma += saldoAtual;
              
              //? RECEITAS CORRENTES (I)
              mapaRCL[chaveRCL].put("valorReceitasCorrentes", (mapaRCL[chaveRCL].valorReceitasCorrentes + saldoAtual));
              Receitas_Correntes_soma += saldoAtual;
              
              //? RECEITA CORRENTE LÍQUIDA (III) = (I - II)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquida", mapaRCL[chaveRCL].valorReceitaCorrenteLiquida + saldoAtual);
              Receita_Corrente_Liquida_soma += saldoAtual;
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DE ENDIVIDAMENTO (V) = (III - IV)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_1", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_1 + saldoAtual);
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DA DESPESA COM PESSOAL (IX) = (V - VI - VII - VIII)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_2", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_2 + saldoAtual);
              break;
              case { it -> it.mascara3D in ["433"] && it.nivel == 3 }:
                // ? Receita de Serviços
                mapaRCL[chaveRCL].put("valorServicos", (mapaRCL[chaveRCL].valorServicos + saldoAtual));
              Rec_servicos_soma += saldoAtual;
              
              //? RECEITAS CORRENTES (I)
              mapaRCL[chaveRCL].put("valorReceitasCorrentes", (mapaRCL[chaveRCL].valorReceitasCorrentes + saldoAtual));
              Receitas_Correntes_soma += saldoAtual;
              
              //? RECEITA CORRENTE LÍQUIDA (III) = (I - II)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquida", mapaRCL[chaveRCL].valorReceitaCorrenteLiquida + saldoAtual);
              Receita_Corrente_Liquida_soma += saldoAtual;
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DE ENDIVIDAMENTO (V) = (III - IV)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_1", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_1 + saldoAtual);
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DA DESPESA COM PESSOAL (IX) = (V - VI - VII - VIII)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_2", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_2 + saldoAtual);
              break;
              case { it -> it.mascara4D in ["4991","4992"] && it.nivel == 4 }:
                //? Outras Receitas Correntes
                mapaRCL[chaveRCL].put("valorOutrasReceitasCorrentes", (mapaRCL[chaveRCL].valorOutrasReceitasCorrentes + saldoAtual));
              Outr_rec_correntes_soma += saldoAtual;
              
              //? Compensação Financ. entre Regimes de Previdência 4 e 5
              mapaRCL[chaveRCL].put("valorCompensFinancRegPrev", (mapaRCL[chaveRCL].valorCompensFinancRegPrev + saldoAtual));
              Compens_Financ_Reg_Prev_soma += saldoAtual;
              
              //? RECEITAS CORRENTES (I)
              mapaRCL[chaveRCL].put("valorReceitasCorrentes", (mapaRCL[chaveRCL].valorReceitasCorrentes + saldoAtual));
              Receitas_Correntes_soma += saldoAtual;
              
              //? RECEITA CORRENTE LÍQUIDA (III) = (I - II)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquida", mapaRCL[chaveRCL].valorReceitaCorrenteLiquida + saldoAtual);
              Receita_Corrente_Liquida_soma += saldoAtual;
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DE ENDIVIDAMENTO (V) = (III - IV)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_1", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_1 + saldoAtual);
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DA DESPESA COM PESSOAL (IX) = (V - VI - VII - VIII)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_2", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_2 + saldoAtual);
              break;
              case { it -> it.mascara4D in ["4995"] && it.nivel == 4 }:
                //? Outras Receitas Correntes
                mapaRCL[chaveRCL].put("valorOutrasReceitasCorrentes", (mapaRCL[chaveRCL].valorOutrasReceitasCorrentes + saldoAtual));
              Outr_rec_correntes_soma += saldoAtual;
              
              //? RECEITAS CORRENTES (I)
              mapaRCL[chaveRCL].put("valorReceitasCorrentes", (mapaRCL[chaveRCL].valorReceitasCorrentes + saldoAtual));
              Receitas_Correntes_soma += saldoAtual;
              
              //? RECEITA CORRENTE LÍQUIDA (III) = (I - II)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquida", mapaRCL[chaveRCL].valorReceitaCorrenteLiquida + saldoAtual);
              Receita_Corrente_Liquida_soma += saldoAtual;
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DE ENDIVIDAMENTO (V) = (III - IV)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_1", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_1 + saldoAtual);
              //? RECEITA CORRENTE LÍQUIDA AJUSTADA PARA CÁLCULO DOS LIMITES DA DESPESA COM PESSOAL (IX) = (V - VI - VII - VIII)
              mapaRCL[chaveRCL].put("valorReceitaCorrenteLiquidaAjustada_2", mapaRCL[chaveRCL].valorReceitaCorrenteLiquidaAjustada_2 + saldoAtual);
              break;
            }
            
          }
          
        }
        
      }
    }
    
  }
  
  
  listaQuadroAnterior = [];
  mapaRCL.each{ chaveAnterior, valores ->
    newLine = [
      anoAnterior: valores?.anoAnterior?:valores.exercicioAno,
      mesAnterior: valores?.mesAnterior?:valores.mes,
      valorReceitasCorrentes: valores.valorReceitasCorrentes,
      valorImpostosTaxas: valores.valorImpostosTaxas,
      valorIPTU: valores.valorIPTU,
      valorISS: valores.valorISS,
      valorITBI: valores.valorITBI,
      valorIRRF: valores.valorIRRF,
      valorOutrosImpostos: valores.valorOutrosImpostos,
      valorContribuicoes: valores.valorContribuicoes,
      valorPatrimonial: valores.valorPatrimonial,
      valorRendimentos: valores.valorRendimentos,
      valorOutrasReceitasPatrimoniais: valores.valorOutrasReceitasPatrimoniais,
      valorAgropecuaria: valores.valorAgropecuaria,
      valorIndustrial: valores.valorIndustrial,
      valorServicos: valores.valorServicos,
      valorTransfCorrentes: valores.valorTransfCorrentes,
      valorCotaParteFPM: valores.valorCotaParteFPM,
      valorCotaParteICMS: valores.valorCotaParteICMS,
      valorCotaParteIPVA: valores.valorCotaParteIPVA,
      valorCotaParteITR: valores.valorCotaParteITR,
      valorOutrasTransfCorrentes: valores.valorOutrasTransfCorrentes,
      valorTransfLC61: valores.valorTransfLC61,
      valorTransfLC87: valores.valorTransfLC87,
      valorTransFUNDEB: valores.valorTransFUNDEB,
      valorOutrasReceitasCorrentes: valores.valorOutrasReceitasCorrentes,
      valorDeducoes: valores.valorDeducoes,
      valorContribServidor: valores.valorContribServidor,
      valorRendimentosPrevidenciarios: valores.valorRendimentosPrevidenciarios,
      valorCompensFinancRegPrev: valores.valorCompensFinancRegPrev,
      valorDeducaoFundeb: valores.valorDeducaoFundeb,
      valorReceitaCorrenteLiquida: valores.valorReceitaCorrenteLiquida,
      valorTransfObrigatoriaIndividuais: valores.valorTransfObrigatoriaIndividuais,
      valorTransfObrigatoriaBancada: valores.valorTransfObrigatoriaBancada,
      valorRecursosAgentesComunitarios: valores.valorRecursosAgentesComunitarios,
      valorReceitaCorrenteLiquidaAjustada_1: valores.valorReceitaCorrenteLiquidaAjustada_1,
      valorReceitaCorrenteLiquidaAjustada_2: valores.valorReceitaCorrenteLiquidaAjustada_2
    ]
    listaQuadroAnterior << newLine;
  }
  
  /*TOTAIS DE VALORES DE PREVISÃO ATUALIZADA*/
  
  // Somatório (Valor Previsão Atualizada)
  // Outros Impostos, Taxas e Contribuições de Melhoria
  valorOutr_impostos_prev += (valorImpostosTaxas_prev - ( valorIPTU_prev + valorISS_prev + valorITBI_prev + valorIRRF_prev));
  
  // Outras Receitas Patrimoniais
  valorOutr_rec_patrim_prev += (valorRec_patrimonial_prev - valorRend_aplic_financeira_prev);
  
  // Outras Transferencias Correntes
  valorOutr_trans_correntes_prev += (valorTrans_Correntes_prev - (valorCota_parte_fpm_prev + valorCota_parte_icms_prev + valorCota_parte_ipva_prev + valorCota_parte_itr_prev + valorTrans_lc87_1996_prev + valorTrans_lc61_1989_prev + valorTrans_FUNDEB_prev ));
  
  // Previsto das receitas correntes
  valorReceitas_Correntes_prev = (valorImpostosTaxas_prev + valorContribuicoes_prev + valorRec_patrimonial_prev + valorRec_agropecuaria_prev + valorRec_industrial_prev + valorRec_servicos_prev + valorTrans_Correntes_prev + valorOutr_rec_correntes_prev);
  
  // Deduções
  valorDeducoes_prev += ((valorCompens_Financ_Reg_Prev_prev + valorContr_Plano_Prev_Serv_prev + valorRendimentosAplicacoesPrevidenciarios_prev + valorDed_rec_form_fundeb_prev + valorDed_outr_receitas_prev));
  
  // Total geral
  valorReceita_Corrente_Liquida_prev += (valorReceitas_Correntes_prev - valorDeducoes_prev);
  
  listaQuadroRelCompleto = []
  listaQuadroRelCompleto << [
    mesano1: mesano1,
    mesano2: mesano2,
    mesano3: mesano3,
    mesano4: mesano4,
    mesano5: mesano5,
    mesano6: mesano6,
    mesano7: mesano7,
    mesano8: mesano8,
    mesano9: mesano9,
    mesano10: mesano10,
    mesano11: mesano11,
    mesano12: mesano12,
    listaQuadroAnterior: listaQuadroAnterior,
    valorReceitas_Correntes_prev: valorReceitas_Correntes_prev,
    valorImpostosTaxas_prev: valorImpostosTaxas_prev,
    valorIPTU_prev: valorIPTU_prev,
    valorISS_prev: valorISS_prev,
    valorITBI_prev: valorITBI_prev,
    valorIRRF_prev: valorIRRF_prev,
    valorOutr_impostos_prev: valorOutr_impostos_prev,
    valorContribuicoes_prev: valorContribuicoes_prev,
    valorRec_patrimonial_prev: valorRec_patrimonial_prev,
    valorRend_aplic_financeira_prev: valorRend_aplic_financeira_prev,
    valorOutr_rec_patrim_prev: valorOutr_rec_patrim_prev,
    valorRec_agropecuaria_prev: valorRec_agropecuaria_prev,
    valorRec_industrial_prev: valorRec_industrial_prev,
    valorRec_servicos_prev: valorRec_servicos_prev,
    valorTrans_Correntes_prev: valorTrans_Correntes_prev,
    valorCota_parte_fpm_prev: valorCota_parte_fpm_prev,
    valorCota_parte_icms_prev: valorCota_parte_icms_prev,
    valorCota_parte_ipva_prev: valorCota_parte_ipva_prev,
    valorCota_parte_itr_prev: valorCota_parte_itr_prev,
    valorOutr_trans_correntes_prev: valorOutr_trans_correntes_prev,
    valorTrans_lc61_1989_prev: valorTrans_lc61_1989_prev,
    valorTrans_lc87_1996_prev: valorTrans_lc87_1996_prev,
    valorTrans_FUNDEB_prev: valorTrans_FUNDEB_prev,
    valorOutr_rec_correntes_prev: valorOutr_rec_correntes_prev,
    valorDeducoes_prev: valorDeducoes_prev,
    valorCompens_Financ_Reg_Prev_prev: valorCompens_Financ_Reg_Prev_prev,
    valorContr_Plano_Prev_Serv_prev: valorContr_Plano_Prev_Serv_prev,
    valorRendimentosAplicacoesPrevidenciarios_prev: valorRendimentosAplicacoesPrevidenciarios_prev,
    valorDed_rec_form_fundeb_prev: valorDed_rec_form_fundeb_prev,
    valorDed_outr_receitas_prev: valorDed_outr_receitas_prev,
    valorReceita_Corrente_Liquida_prev: valorReceita_Corrente_Liquida_prev,
    valorReceita_Corrente_LiquidaAjustada_1_prev: (valorReceita_Corrente_Liquida_prev - valorTransfObrigatoriaIndividuais_prev),
    valorReceita_Corrente_LiquidaAjustada_2_prev: (valorReceita_Corrente_Liquida_prev - (valorTransfObrigatoriaIndividuais_prev + valorTransfObrigatoriaBancada_prev + valorRecursosAgentesComunitarios_prev)),
    valorTransfObrigatoriaIndividuais_prev: valorTransfObrigatoriaIndividuais_prev,
    valorTransfObrigatoriaBancada_prev: valorTransfObrigatoriaBancada_prev,
    valorRecursosAgentesComunitarios_prev: valorRecursosAgentesComunitarios_prev,
    Receitas_Correntes_soma: Receitas_Correntes_soma,
    ImpostosTaxas_soma: ImpostosTaxas_soma,
    IPTU_soma: IPTU_soma,
    ISS_soma: ISS_soma,
    ITBI_soma: ITBI_soma,
    IRRF_soma: IRRF_soma,
    OutrosImpostosTaxas_soma: OutrosImpostosTaxas_soma,
    Contribuicoes_soma: Contribuicoes_soma,
    Rec_patrimonial_soma: Rec_patrimonial_soma,
    Rend_aplic_financeira_soma: Rend_aplic_financeira_soma,
    Outr_rec_patrim_soma: Outr_rec_patrim_soma,
    Rec_agropecuaria_soma: Rec_agropecuaria_soma,
    Rec_industrial_soma: Rec_industrial_soma,
    Rec_servicos_soma: Rec_servicos_soma,
    Trans_Correntes_soma: Trans_Correntes_soma,
    Cota_parte_fpm_soma: Cota_parte_fpm_soma,
    Cota_parte_icms_soma: Cota_parte_icms_soma,
    Cota_parte_ipva_soma: Cota_parte_ipva_soma,
    Cota_parte_itr_soma: Cota_parte_itr_soma,
    Outr_trans_correntes_soma: Outr_trans_correntes_soma,
    Trans_lc61_1989_soma: Trans_lc61_1989_soma,
    Trans_lc87_1996_soma: Trans_lc87_1996_soma,
    Trans_FUNDEB_soma: Trans_FUNDEB_soma,
    Outr_rec_correntes_soma: Outr_rec_correntes_soma,
    Deducoes_soma: Deducoes_soma,
    Compens_Financ_Reg_Prev_soma: Compens_Financ_Reg_Prev_soma,
    Contr_Plano_Prev_Serv_soma: Contr_Plano_Prev_Serv_soma,
    RendimentosPrevidenciarios_soma: RendimentosPrevidenciarios_soma,
    Ded_rec_form_fundeb_soma: Ded_rec_form_fundeb_soma,
    Ded_outr_receitas_soma: Ded_outr_receitas_soma,
    Receita_Corrente_Liquida_soma: Receita_Corrente_Liquida_soma,
    TransfObrigatoriaIndividuais_soma: TransfObrigatoriaIndividuais_soma,
    TransfObrigatoriaBancada_soma: TransfObrigatoriaBancada_soma,
    RecursosAgentesComunitarios_soma: RecursosAgentesComunitarios_soma,
    ReceitaCorrenteLiquidaAjustada_1_soma: (Receita_Corrente_Liquida_soma - TransfObrigatoriaIndividuais_soma),
    ReceitaCorrenteLiquidaAjustada_2_soma: (Receita_Corrente_Liquida_soma - ( TransfObrigatoriaIndividuais_soma + TransfObrigatoriaBancada_soma + RecursosAgentesComunitarios_soma)),
    listaAssinaturas: listaAssinaturas
  ];
  
  retornar listaQuadroRelCompleto
}

Scripts.exportar(listaQuadroRelCompleto: anexo3RCL)
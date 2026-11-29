utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// Editado em 06/10/2025 por pedro.correa - ticket 56721 - adição dos parametros de tipo de vencimento e dias do vencimento e adição do campo de situação para pagamento

//MONTANDO O ESQUEMA DA FONTE DINAMICA
esquema = [
  dataliquidacao:Esquema.caracter, 
  empenho: Esquema.caracter,
  liquidacao: Esquema.caracter,
  despesa: Esquema.caracter,
  recurso:Esquema.caracter,
  processo: Esquema.caracter,
  credor: Esquema.caracter,
  valorAPagar: Esquema.numero,
  datavencimento: Esquema.caracter,
  categoria: Esquema.caracter,
  justificativa: Esquema.caracter,
  situacaoParaPagamento: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);
/*Parametros do Relatório*/

entidade = parametros.entidadeId?.selecionados?.valor?:"";
dataInicial = parametros.dataInicial.valor;
dataFinal = parametros.dataFinal.valor;
categoria = parametros.categoria?.selecionados?.valor?:"";
recurso = parametros.recurso.selecionados?.valor?:"";
tipoVencimento = parametros.tipoVencimento.selecionado.valor
diasVencimento = parametros.diasVencimento.valor?:0

se(entidade){
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor('');
}
se(recurso){
  recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor('');
}

//montando mapa de vencimentos
fonteVencimentos = Dados.contabilidade.v1.vencimentos;
filtroVencimentos = "vencimento.entidade.id = $entidade and liquidacao.data >= ${dataInicial.formatar('yyyy-MM-dd')} and liquidacao.data <= ${dataFinal.formatar('yyyy-MM-dd')}"

dadosVencimentos = fonteVencimentos.busca(criterio: filtroVencimentos,campos: "liquidacao.numeroCadastro.numero,vencimento(data)",ordenacao:"vencimento.data asc")
mapaLiqV = [:]
percorrer(dadosVencimentos){iv ->
  chave = iv.liquidacao.numeroCadastro.numero
  
  se (!mapaLiqV[chave]){
    mapaLiqV[chave] = iv.vencimento.data.formatar('dd/MM/yyyy')
  }
}

// CONSULTA PRINCIPAL 
fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;
filtroLiquidacoesEmpenhos = "entidade.id in ($entidade) and data >= ${dataInicial.formatar('yyyy-MM-dd')} and data <= ${dataFinal.formatar('yyyy-MM-dd')}"
se(recurso != ""){
  filtroLiquidacoesEmpenhos += " and empenho.recursoVinculo.recurso.id in ($recurso)"
}

camposLiqEmp = "entidade(id),empenho(credor(nome)),empenho(numero),exercicio.ano,empenho(recursoVinculo(recurso(numero))),camposAdicionais(padrao(processo_desp, ano_processo_desp, just_Ordem,status_pg, categoria, processo_pgto_SEI)),data, valor, numeroCadastro(numero),empenho(despesa(natureza(numero))),empenho.camposAdicionais.padrao(cat_Ordem, ano_processo_desp, processo_desp, processo_desp_SEI)"
dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(campos:camposLiqEmp, criterio: filtroLiquidacoesEmpenhos)
dadosLiquidacoesEmpenhos = dadosLiquidacoesEmpenhos.findAll{s -> s.numeroCadastro.numero != 0}

mapaLiq = [:]
percorrer (dadosLiquidacoesEmpenhos) {ile -> 
  chave = ile.numeroCadastro.numero
  
  se(ile.empenho.camposAdicionais.padrao.cat_Ordem.valor in categoria || !(categoria?:false)){    
    //BUSCANDO ANULAÇÕES DE LIQUIDAÇÃO
    fonteALE = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
    anulacaoLiq = fonteALE.busca(campos: "anulacao(valor)", criterio:"liquidacao.id = $ile.id").collect{it.anulacao.valor}.sum()?:0
    
    //BUSCANDO RETENÇÃO
    fonteRL = Dados.contabilidade.v1.retencoes.liquidacoes;
    retencao = 0
    retencaoAnul = 0
    
    fonteRL.busca(campos: "retencaoVinculo(retencaoExercicio.retencao.id, valor), id", criterio:"liquidacao.id = $ile.id").each{ irl ->
      //BUSCANDO ANULAÇÃO DE RETENÇÃO
      fonteRAL = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;  
      retencao += irl.retencaoVinculo.valor 
      
      criterioRAL = "retencaoVinculo.retencaoExercicio.retencao.id = $irl.retencaoVinculo.retencaoExercicio.retencao.id and anulacao.liquidacao.id = $ile.id"
      retencaoAnul += (fonteRAL.busca(campos: "retencaoVinculo(valor)", criterio:criterioRAL)?.collect{it.retencaoVinculo.valor}.sum()?:0)
    }
    
    //BUSCANDO PAGAMENTOS
    fontePVL = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes; 
    pago = 0
    pagoAnul = 0
    
    dadosPVL = fontePVL.busca(campos: "pagamento.id, valor", criterio:"liquidacao.id = $ile.id").each{ ipvl ->
      //BUSCANDO ANULAÇÃO DE PAGAMENTOS
      fonteAPE = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
      pago += ipvl.valor
      pagoAnul += (fonteAPE.busca(campos: "anulacao.valor", criterio:"pagamento.id = $ipvl.pagamento.id").collect{it.anulacao.valor}.sum()?:0)
    }
    
    valorAPagar = ile.valor - anulacaoLiq - (pago - pagoAnul) - (retencao - retencaoAnul)
    
    imprimir "$ile.numeroCadastro.numero => $ile.valor - $anulacaoLiq - ($pago - $pagoAnul) - ($retencao - $retencaoAnul)"
    
    se(valorAPagar != 0){
      se (!mapaLiq[chave]){
        //número do processo
        processoSEILiq = ile?.camposAdicionais.padrao?.processo_pgto_SEI?:""
        processoLiq = "${(ile?.camposAdicionais?.padrao?.processo_desp?:"")}/${ile?.camposAdicionais?.padrao?.ano_processo_desp?:""}"
        processoLiq = processoLiq == "/" ? "" : processoLiq
        processoSEIEmp = ile?.empenho?.camposAdicionais.padrao?.processo_desp_SEI?:""
        processoEmp = "${(ile?.empenho?.camposAdicionais?.padrao?.processo_desp?:"")}/${ile?.empenho?.camposAdicionais?.padrao?.ano_processo_desp?:""}"
        processoEmp = processoEmp == "/" ? "" : processoEmp
        
        //formatando número do recurso
        configuracoesOrcamentarias = utilitarios.configuracoesCloud(ile.exercicio.ano)
        idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}
        mascaraRecurso = utilitarios.formatacaoMascara(idRecurso)
        recurso = ile.empenho.recursoVinculo.recurso.numero ? utilitarios.formatarCampo(mascaraRecurso, ile.empenho.recursoVinculo.recurso.numero) : ""
        
        mapaLiq[chave] = [
          dataliquidacao: ile.data?.formatar('dd/MM/yyyy')?:'', 
          empenho: ile.empenho.numero,
          liquidacao: ile.numeroCadastro.numero,
          despesa: ile.empenho.despesa.natureza.numero.esquerda(8),
          recurso: recurso,
          processo: processoSEILiq?:processoLiq?:processoSEIEmp?:processoEmp,
          credor: ile.empenho.credor.nome,
          valorAPagar: valorAPagar,
          datavencimento: tipoVencimento == "CAMPO_DATA_VENC" ? mapaLiqV[chave] : (ile.data ? Datas.adicionaDias(ile.data, diasVencimento).formatar('dd/MM/yyyy') : ""),
          categoria: ile.empenho.camposAdicionais?.padrao?.cat_Ordem?.descricao?:'',
          justificativa: ile.camposAdicionais?.padrao?.just_Ordem?:'',
          situacaoParaPagamento: ile.camposAdicionais.padrao.$status_pg?.descricao?:"Habilitado"
        ]
      }
    }
  }
}

mapaLiq.each{k,v ->
  fonte.inserirLinha([
    dataliquidacao: v.dataliquidacao, 
    empenho: v.empenho,
    liquidacao: v.liquidacao,
    despesa: v.despesa,
    recurso:v.recurso,
    processo: v.processo,
    credor: v.credor,
    valorAPagar: v.valorAPagar,
    datavencimento: v.datavencimento,
    categoria: v.categoria,
    justificativa: v.justificativa,
    situacaoParaPagamento: v.situacaoParaPagamento
  ]);
}

retornar fonte;



//fazer novos testes, eu arrumei alguns problemas envolvendo anulação de retenção

//depois disso toda alteração deve ser replicada na tesouraria


/*por fazer: (todos se baseando na entidade, no período e em filtro de recurso e categoria, se houver)
-criar mapa de pagamentos
-criar mapa de anulações de pagamento
-criar mapa de retenções
-criar mapa de anulações de retenção
-criar mapa de anulações
*/
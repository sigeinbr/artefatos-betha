utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// Criado em 08/10/2025 por pedro.correa a partir do relatório "Relatório de Ordem Cronológica De Empenhos - A pagar" com base no ticket 56721

//MONTANDO O ESQUEMA DA FONTE DINAMICA
esquema = [
  dataliquidacao:Esquema.caracter, 
  empenho: Esquema.caracter,
  liquidacao: Esquema.caracter,
  pagamento: Esquema.caracter,
  despesa: Esquema.caracter,
  recurso:Esquema.caracter,
  processo: Esquema.caracter,
  credor: Esquema.caracter,
  valorPgto: Esquema.numero,
  datapagamento: Esquema.caracter,
  datavencimento: Esquema.caracter,
  categoria: Esquema.caracter,
  justificativaPgto: Esquema.caracter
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
    //BUSCANDO PAGAMENTOS
    fontePVL = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes; 
    listaPagto = []
    
    dadosPVL = fontePVL.busca(campos: "pagamento(id, data, camposAdicionais.padrao.just_Ordem_pgto, numeroCadastro.numero), valor", criterio:"liquidacao.id = $ile.id").each{ ipvl ->
      //BUSCANDO ANULAÇÃO DE PAGAMENTOS
      fonteAPE = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
      valorPgto = ipvl.valor - (fonteAPE.busca(campos: "anulacao.valor", criterio:"pagamento.id = $ipvl.pagamento.id").collect{it.anulacao.valor}.sum()?:0)
      
      se(valorPgto != 0){
        listaPagto << [
          pagamento: ipvl.pagamento.numeroCadastro.numero,
          dataPagamento: ipvl.pagamento.data.formatar('dd/MM/yyyy'),
          valorPgto: valorPgto,
          justificativaPgto: ipvl.pagamento.camposAdicionais.padrao.just_Ordem_pgto?:""
        ]
      }
    }
    
    se(listaPagto.size() > 0){
      se (!mapaLiq[chave]){
        listaPagto.each{ pgto ->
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
            pagamento: pgto.pagamento,
            despesa: ile.empenho.despesa.natureza.numero.esquerda(8),
            recurso: recurso,
            processo: processoSEILiq?:processoLiq?:processoSEIEmp?:processoEmp,
            credor: ile.empenho.credor.nome,
            datavencimento: tipoVencimento == "CAMPO_DATA_VENC" ? (mapaLiqV[chave]?:"") : (ile.data ? Datas.adicionaDias(ile.data, diasVencimento).formatar('dd/MM/yyyy') : ""),
            categoria: ile.empenho.camposAdicionais?.padrao?.cat_Ordem?.descricao?:'',
            valorPgto: pgto.valorPgto,
            datapagamento: pgto.dataPagamento,
            justificativaPgto: pgto.justificativaPgto
          ]
        }
      }
    }
  }
}

mapaLiq.each{k,v ->
  fonte.inserirLinha([
    dataliquidacao: v.dataliquidacao, 
    empenho: v.empenho,
    liquidacao: v.liquidacao,
    pagamento: v.pagamento,
    despesa: v.despesa,
    recurso:v.recurso,
    processo: v.processo,
    credor: v.credor,
    valorPgto: v.valorPgto,
    datapagamento: v.datapagamento,
    datavencimento: v.datavencimento,
    categoria: v.categoria,
    justificativaPgto: v.justificativaPgto
  ]);
}

retornar fonte;
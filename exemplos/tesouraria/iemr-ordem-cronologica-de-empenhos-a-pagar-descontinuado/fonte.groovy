esquema = [
  categoria: Esquema.lista(Esquema.objeto([
    categoriaDescricao: Esquema.caracter,
    dados: Esquema.lista(Esquema.objeto([
      recursoDescricao: Esquema.caracter,
      recursoLista: Esquema.lista(Esquema.objeto([
        dataliquidacao:Esquema.caracter, 
        empenho: Esquema.caracter,
        liquidacao: Esquema.caracter,
        despesa: Esquema.caracter,
        recurso:Esquema.caracter,
        processo: Esquema.caracter,
        credor: Esquema.caracter,
        valor: Esquema.caracter,
        datapagamento: Esquema.caracter,
        datavencimento: Esquema.caracter,
        justificativa: Esquema.caracter,
        situacaoParaPagamento: Esquema.caracter
      ])),
    ]))
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);
entidade = parametros.entidadeId?.selecionados?.valor?:"";
dataInicial = parametros.dataInicial.valor;
dataFinal = parametros.dataFinal.valor;
tipoVencimento = parametros.tipoVencimento.selecionado.valor
diasVencimento = parametros.diasVencimento?.valor?:0

liquidacoes = [:]
mapaLiqp = [:]
mapaLiqV = [:]
mapaLiq = [:]


se(entidade){
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor('');
}

dadosPagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes.busca(criterio: "liquidacao.empenho.entidade.id in ($entidade) and liquidacao.data >= ${dataInicial.formatar('yyyy-MM-dd')} and liquidacao.data <= ${dataFinal.formatar('yyyy-MM-dd')}",campos: "liquidacao(entidade(id)),pagamento(data), valor, liquidacao(numeroCadastro(numero), entidade(id))")

percorrer (dadosPagamentosVinculosLiquidacoes) { itemPagamentosVinculosLiquidacoes ->
  chave = itemPagamentosVinculosLiquidacoes.liquidacao.numeroCadastro.numero
  se (!mapaLiqp[chave]){
    mapaLiqp[chave] = [
      datapagamento: itemPagamentosVinculosLiquidacoes.pagamento.data]
  }
}

dadosVencimentos = Dados.contabilidade.v1.vencimentos.busca(criterio: "vencimento.entidade.id = $entidade and liquidacao.data >= ${dataInicial.formatar('yyyy-MM-dd')} and liquidacao.data <= ${dataFinal.formatar('yyyy-MM-dd')}",campos: "liquidacao.numeroCadastro.numero,vencimento(data)")
percorrer(dadosVencimentos){itemPagamentosVinculosLiquidacoes ->
  chave = itemPagamentosVinculosLiquidacoes.liquidacao.numeroCadastro.numero
  se (!mapaLiqV[chave]){
    mapaLiqV[chave] = itemPagamentosVinculosLiquidacoes.vencimento.data
  }
}

camposLiquidacoesEmpenhos = "empenho.id,camposAdicionais.padrao.categoria,entidade(id),empenho(credor(nome)),empenho(numero),exercicio.ano,empenho(recursoVinculo(recurso(numero,descricao))),camposAdicionais(padrao(processo_desp)),data, valor, numeroCadastro(numero),empenho(despesa(natureza(numero))),empenho.camposAdicionais.padrao.cat_Ordem,camposAdicionais.padrao(just_Ordem, status_pg)"
criterioLiquidacoesEmpenhos = "entidade.id in ($entidade) and data >= ${dataInicial.formatar('yyyy-MM-dd')} and data <= ${dataFinal.formatar('yyyy-MM-dd')}"
dadosLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos.busca(campos:camposLiquidacoesEmpenhos, criterio:criterioLiquidacoesEmpenhos)
dadosLiquidacoesEmpenhos = dadosLiquidacoesEmpenhos.findAll{s -> s.numeroCadastro.numero != 0}
percorrer (dadosLiquidacoesEmpenhos) {itemLiquidacoesEmpenhos ->  
  
  verificaRetencao = Dados.contabilidade.v1.retencoes.liquidacoes.busca(criterio: "liquidacao.id = $itemLiquidacoesEmpenhos.id",campos: "retencaoVinculo(valor), liquidacao(valor)").collect{it.retencaoVinculo.valor}
  
  retencaoValor = verificaRetencao.sum();
  
  se(retencaoValor < itemLiquidacoesEmpenhos.valor) {
    
    hasAnulacao = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos.busca(criterio:  "liquidacao.empenho.id = " + itemLiquidacoesEmpenhos.empenho.id, primeiro: true)
    
    if((mapaLiqp[itemLiquidacoesEmpenhos.numeroCadastro.numero]?.datapagamento?.formatar('dd/MM/yyyy')?:'') != '' || hasAnulacao){continuar()}
    
    categoriaLiquidacao = itemLiquidacoesEmpenhos.empenho.camposAdicionais?.padrao?.cat_Ordem?.descricao?:'Não Identificado'
    recursoDescricao = itemLiquidacoesEmpenhos.empenho.recursoVinculo.recurso.numero + " - " + itemLiquidacoesEmpenhos.empenho.recursoVinculo.recurso.descricao
    
    if (liquidacoes[categoriaLiquidacao]){
      
      if(liquidacoes[categoriaLiquidacao]?.find{it.recursoDescricao == recursoDescricao}){
        liquidacoes[categoriaLiquidacao]?.find{it.recursoDescricao == recursoDescricao}?.recursoLista << [
          dataliquidacao:itemLiquidacoesEmpenhos.data?.formatar('dd/MM/yyyy')?:'', 
          empenho: itemLiquidacoesEmpenhos.empenho.numero,
          liquidacao: itemLiquidacoesEmpenhos.numeroCadastro.numero,
          despesa: itemLiquidacoesEmpenhos.empenho.despesa.natureza.numero.esquerda(8),
          recurso: itemLiquidacoesEmpenhos.empenho.recursoVinculo.recurso.numero,
          processo: itemLiquidacoesEmpenhos?.camposAdicionais?.padrao?.processo_desp?:'',
          credor: itemLiquidacoesEmpenhos.empenho.credor.nome,
          valor: itemLiquidacoesEmpenhos.valor,
          datapagamento: mapaLiqp[itemLiquidacoesEmpenhos.numeroCadastro.numero]?.datapagamento?.formatar('dd/MM/yyyy')?:'',
          datavencimento: tipoVencimento == "CAMPO_DATA_VENC" ? (mapaLiqV[itemLiquidacoesEmpenhos.numeroCadastro.numero]?.formatar('dd/MM/yyyy')?:'') : Datas.adicionaDias(itemLiquidacoesEmpenhos.data,diasVencimento).formatar('dd/MM/yyyy'),
          justificativa: itemLiquidacoesEmpenhos.camposAdicionais?.padrao?.just_Ordem?:'',
          situacaoParaPagamento: itemLiquidacoesEmpenhos.camposAdicionais?.padrao?.$status_pg?.descricao?:"Habilitado"
        ]
      } else {
        
        liquidacoes[categoriaLiquidacao] << [
          recursoDescricao: recursoDescricao,
          recursoLista: [
            [
              dataliquidacao:itemLiquidacoesEmpenhos.data?.formatar('dd/MM/yyyy')?:'', 
              empenho: itemLiquidacoesEmpenhos.empenho.numero,
              liquidacao: itemLiquidacoesEmpenhos.numeroCadastro.numero,
              despesa: itemLiquidacoesEmpenhos.empenho.despesa.natureza.numero.esquerda(8),
              recurso: itemLiquidacoesEmpenhos.empenho.recursoVinculo.recurso.numero,
              processo: itemLiquidacoesEmpenhos?.camposAdicionais?.padrao?.processo_desp?:'',
              credor: itemLiquidacoesEmpenhos.empenho.credor.nome,
              valor: itemLiquidacoesEmpenhos.valor,
              datapagamento: mapaLiqp[itemLiquidacoesEmpenhos.numeroCadastro.numero]?.datapagamento?.formatar('dd/MM/yyyy')?:'',
              datavencimento: tipoVencimento == "CAMPO_DATA_VENC" ? (mapaLiqV[itemLiquidacoesEmpenhos.numeroCadastro.numero]?.formatar('dd/MM/yyyy')?:'') : Datas.adicionaDias(itemLiquidacoesEmpenhos.data,diasVencimento).formatar('dd/MM/yyyy'),
              justificativa: itemLiquidacoesEmpenhos.camposAdicionais?.padrao?.just_Ordem?:'',
              situacaoParaPagamento: itemLiquidacoesEmpenhos.camposAdicionais?.padrao?.$status_pg?.descricao?:"Habilitado"
            ]
          ]
        ]
      }
    } else {
      liquidacoes[itemLiquidacoesEmpenhos.empenho.camposAdicionais?.padrao?.cat_Ordem?.descricao?:'Não Identificado'] = [
        [
          recursoDescricao: recursoDescricao,
          recursoLista: [
            [
              dataliquidacao:itemLiquidacoesEmpenhos.data?.formatar('dd/MM/yyyy')?:'', 
              empenho: itemLiquidacoesEmpenhos.empenho.numero,
              liquidacao: itemLiquidacoesEmpenhos.numeroCadastro.numero,
              despesa: itemLiquidacoesEmpenhos.empenho.despesa.natureza.numero.esquerda(8),
              recurso: itemLiquidacoesEmpenhos.empenho.recursoVinculo.recurso.numero,
              processo: itemLiquidacoesEmpenhos?.camposAdicionais?.padrao?.processo_desp?:'',
              credor: itemLiquidacoesEmpenhos.empenho.credor.nome,
              valor: itemLiquidacoesEmpenhos.valor,
              datapagamento: mapaLiqp[itemLiquidacoesEmpenhos.numeroCadastro.numero]?.datapagamento?.formatar('dd/MM/yyyy')?:'',
              datavencimento: tipoVencimento == "CAMPO_DATA_VENC" ? (mapaLiqV[itemLiquidacoesEmpenhos.numeroCadastro.numero]?.formatar('dd/MM/yyyy')?:'') : Datas.adicionaDias(itemLiquidacoesEmpenhos.data,diasVencimento).formatar('dd/MM/yyyy'),
              justificativa: itemLiquidacoesEmpenhos.camposAdicionais?.padrao?.just_Ordem?:'',
              situacaoParaPagamento: itemLiquidacoesEmpenhos.camposAdicionais?.padrao?.$status_pg?.descricao?:"Habilitado"
            ]
          ]
        ]
      ]
    }
  }
}

liquidacoes.forEach{k,v ->
  linha = [
    categoria: [
      [
        categoriaDescricao: k,
        dados: v
      ]
    ]
  ]
  fonte.inserirLinha(linha);
}


retornar fonte;

utilitarios = Scripts.utilitarios_contabil_cloud.importar();


// Parâmentros//

entidade = parametros.entidade?.selecionados?:"";
data_ini = parametros.data_ini.valor;
data_fim = parametros.data_fim.valor;
tipo =  parametros.tipo?.selecionado.valor?:"";
tipo2 =  parametros.tipo?.selecionado.descricao?:"";
exercicio = parametros.exercicio.valor;


/*MONTAR ESQUEMA*/
esquema = [
  NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao: Esquema.numero,
  NomeCredor: Esquema.caracter,
  CpfCnpjCredor: Esquema.caracter,
  anoDE: Esquema.caracter,
  DataPagamento: Esquema.caracter,
  NumeroLiquidacaoEmpenho: Esquema.numero,
  AnoLiquidacaoEmpenho: Esquema.caracter,
  classificacao: Esquema.caracter,
  ValorConsignadoRetidoLiquidacao: Esquema.numero,
  ValorContaPagadora: Esquema.numero,
  ValorPago: Esquema.numero,
  Banco: Esquema.caracter,
  Agencia: Esquema.caracter,
  ContaBancaria: Esquema.caracter,
  empenho: Esquema.numero,
  EmpenhoAno:  Esquema.numero,
  tipo2 :  Esquema.caracter
]


entidade = (""+entidade).expressao(~/[\[\]]/).substituirPor("")
fonte = Dados.dinamico.v2.novo(esquema);


//mapas 
mapaClasDespesasExtras = [:]
mapaOrigens = [:]

// FONTES
fonteOriClasDespesasExtras = Dados.contabilidade.v1.origensClassificacoesDespesasExtras;
fonteClasDespesasExtras = Dados.contabilidade.v1.classificacoesDespesasExtras

//montagem
data_ini = data_ini.formatar("yyyy-MM-dd")
data_fim = data_fim.formatar("yyyy-MM-dd")

/// MOTAGEM DE RELATÓRIO DO ARQUIVO DE PAGAMENTOS DE RETENÇÕES DE EMPENHOS DO EXERCICIO E DE RESTOS A PAGAR.
camposClasDespesasExtras = "id,despesaExtra.paga, despesaExtra(numeroCadastro(numero), credor(nome, tipo, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)))"
camposClasDespesasExtras += ", baixa(data, contaBancariaEntidade(conta(banco(numeroBanco), agencia(numeroAgencia), numero))), exercicio(ano), camposAdicionais(padrao(cpfResponsavel))), retencao(descricao)"
criterioClasDespesasExtras = "despesaExtra.entidade.id = $entidade and despesaExtra.baixa.data >= $data_ini and despesaExtra.baixa.data <= $data_fim"
// Buscando em memória para melhorar performance
dadosClasDespesasExtras = fonteClasDespesasExtras.busca(campos: camposClasDespesasExtras, criterio: criterioClasDespesasExtras)
percorrer (dadosClasDespesasExtras) { v ->
  chave = v.id
  
  se(!mapaClasDespesasExtras[chave]){
    
    TipoConsignacaoRetencaoPaga = 8 // TODO -> Veriricar pela mascara da conta contábil
    
    mapaClasDespesasExtras[chave] = [
      NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao: v.despesaExtra.numeroCadastro.numero,
      anoDE: v.despesaExtra.exercicio.ano,
      NomeCredor: v.despesaExtra.credor.nome,
      CpfCnpjCredor: v.despesaExtra.credor.tipo == 'JURIDICA' ? v.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj : v.despesaExtra.credor.credorFisica.pessoaFisica.cpf,
      NaturezaCredor: v.despesaExtra.credor.tipo == 'JURIDICA' ? 1 : 2,
      DataPagamento: v.despesaExtra.baixa.data.formatar("dd/MM/yyyy")?:"",
      TipoConsignacaoRetencaoPaga: TipoConsignacaoRetencaoPaga,
      Banco: v.despesaExtra.baixa.contaBancariaEntidade.conta.banco.numeroBanco,
      Agencia: v.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia,
      ContaBancaria: v.despesaExtra.baixa.contaBancariaEntidade.conta.numero,
      CPF: v.despesaExtra.camposAdicionais.padrao.cpfResponsavel?:""
    ]
  }
  //  imprimir v 
  
}
    

camposOriClasDespesasExtras = "classificacaoDespesaExtra(id)"
camposOriClasDespesasExtras += ",classificacaoDespesaExtra.retencao.descricao,liquidacaoOrigem.empenho.numeroCadastro.numero,liquidacaoOrigem(exercicio(ano), empenho(exercicio(ano), numeroCadastro(numero), despesa(organograma(numero))), numeroCadastro(numero)), recursoVinculo(valor)"
criterioOriClasDespesasExtras = "tipoOrigem in ('RETENCAO_LIQUIDACAO','RETENCAO_ANULACAO_LIQUIDACAO')"
for(despesasExtrasId in mapaClasDespesasExtras.collect{ it.key }.collate(50)) {
 criterioOriClasDespesasExtrasById = criterioOriClasDespesasExtras.concat(" and classificacaoDespesaExtra.id in (${despesasExtrasId.join(",")})")
  dadosOriClasDespesasExtras = fonteOriClasDespesasExtras.busca(campos: camposOriClasDespesasExtras,criterio: criterioOriClasDespesasExtrasById)
  // Arquivo pagamentos  de consignações e retenções de empenhos e liquidações do exercício.
  if(tipo == "1"){
    dadosOriClasDespesasExtras = dadosOriClasDespesasExtras.findAll{ it -> it.liquidacaoOrigem.exercicio.ano == exercicio && it.liquidacaoOrigem.empenho.exercicio.ano == exercicio}
  }
  // Arquivo pagamentos  de consignações e retenções de restos a pagar. (OBS: ESSA REGRA ESTÁ EXCLUINDO AS RETENÇÕES DE OUTROS EXERCICIOS, DEVE SER ATUALLIZADO 2025).
  if(tipo == "3"){ 
    dadosOriClasDespesasExtras = dadosOriClasDespesasExtras.findAll{ it -> it.liquidacaoOrigem.exercicio.ano == exercicio && it.liquidacaoOrigem.empenho.exercicio.ano < exercicio}
  }
  
  
  percorrer (dadosOriClasDespesasExtras) { v ->

   clasDespesaExtra = mapaClasDespesasExtras[v.classificacaoDespesaExtra.id]
    chave = v.classificacaoDespesaExtra.id
    
    se (!mapaOrigens[chave]){
      mapaOrigens[chave] = [
        NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao: mapaClasDespesasExtras[chave].NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao,
        NomeCredor: mapaClasDespesasExtras[chave].NomeCredor,
        anoDE: mapaClasDespesasExtras[chave].anoDE,
        classificacao: v.classificacaoDespesaExtra.retencao.descricao,
        CpfCnpjCredor:mapaClasDespesasExtras[chave].CpfCnpjCredor,
        DataPagamento: mapaClasDespesasExtras[chave].DataPagamento,
        NumeroLiquidacaoEmpenho: v.liquidacaoOrigem.numeroCadastro.numero,
        AnoLiquidacaoEmpenho: v.liquidacaoOrigem.exercicio.ano,
        ValorConsignadoRetidoLiquidacao: v.recursoVinculo.valor,
        ValorContaPagadora: v.recursoVinculo.valor,
        ValorPago: v.recursoVinculo.valor,
        Banco: clasDespesaExtra.Banco,
        Agencia: clasDespesaExtra.Agencia,
        ContaBancaria: clasDespesaExtra.ContaBancaria,
        empenho: v.liquidacaoOrigem.empenho.numeroCadastro.numero,
        EmpenhoAno: v.liquidacaoOrigem.empenho.exercicio.ano
      ]
    } senao {
      mapaOrigens[chave].ValorPago += v.recursoVinculo.valor
    }
  }
}  
///FINALIZAÇÃO DE RELATÓRIO DO ARQUIVO DE PAGAMENTOS DE RETENÇÕES DE EMPENHOS DO EXERCICIO E DE RESTOS A PAGAR.
mapaOrigens.each{k,v ->
imprimir "$k -- $v"
    fonte.inserirLinha([
        NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao: v.NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao,
        NomeCredor: v.NomeCredor,
       classificacao: v.classificacao,
        anoDE: v.anoDE,
        CpfCnpjCredor: v.CpfCnpjCredor,
        DataPagamento: v.DataPagamento,
        NumeroLiquidacaoEmpenho: v.NumeroLiquidacaoEmpenho,
        AnoLiquidacaoEmpenho: v.AnoLiquidacaoEmpenho,
        ValorConsignadoRetidoLiquidacao: v.ValorConsignadoRetidoLiquidacao,
        ValorContaPagadora: v.ValorContaPagadora,
        ValorPago: v.ValorPago,
        Banco: v.Banco,
        Agencia: v.Agencia,
        ContaBancaria: v.ContaBancaria,
        empenho: v.empenho,
        EmpenhoAno: v.EmpenhoAno,
        tipo2: tipo2
  
    ]);
  
 
}



retornar fonte;
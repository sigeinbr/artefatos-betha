//Buscar nas fontes de anulações os campos adicionais através das fontes cadastrais
esquema = [
  tipoRegistro: Esquema.caracter,
  empNumero: Esquema.caracter,
  empAno: Esquema.caracter,
  data: Esquema.data,
  credor:  Esquema.caracter,
  especificacao: Esquema.caracter,
  valor: Esquema.numero,
  liqNumero: Esquema.caracter,
  liqAno: Esquema.caracter,
  pagNumero: Esquema.caracter,
  pagAno: Esquema.caracter,
  despExNumero: Esquema.caracter,
  despExAno: Esquema.caracter
];

//Criar a fonte
fonte = Dados.dinamico.v2.novo(esquema);

//Criar os parâmetros
p_entidade = parametros.p_entidade.selecionado.valor;
p_exercicio   = parametros.p_exercicio.valor;
p_numeroProcesso  = parametros.p_numeroProcesso.valor;
p_anoProcesso = parametros.p_anoProcesso.valor;

listaEmpenhos = "";
listaLiquidacoes = "";
listaDespesas = "";
mapaEmpenhos = [:];

//Fonte dos empenhos 
fonteEmpenhos = Dados.contabilidade.v1.empenhos;
dadosEmpenhos = fonteEmpenhos.busca(campos: "id, data, exercicio(ano), numeroCadastro(numero), credor(nome), especificacao, valor, camposAdicionais(padrao(ano_processo_desp, processo_desp))", criterio: "exercicio.ano = $p_exercicio and entidade.id = $p_entidade");
percorrer (dadosEmpenhos) { emp ->
  se(p_numeroProcesso==emp.camposAdicionais.padrao.processo_desp && p_anoProcesso==emp.camposAdicionais.padrao.ano_processo_desp){
    idEmp = emp.id;
    empNumero = emp.numeroCadastro.numero;
    empAno = emp.exercicio.ano;
    data = emp.data;
    credor = emp.credor.nome;
    especificacao = emp.especificacao;
    valor = emp.valor;
    
    listaEmpenhos +=  ""+idEmp + ", ";
    chaveEmp = [idEmp: idEmp];
    mapaEmpenhos[chaveEmp] = [idEmp: idEmp];
    
    fonte.inserirLinha([
      tipoRegistro: "Empenho",
      empNumero: empNumero,
      empAno: empAno,
      data: data,
      credor:  credor,
      especificacao: especificacao,
      valor: valor
    ]);
  }
}
se(listaEmpenhos!=""){
  listaEmpenhos = listaEmpenhos.esquerda(listaEmpenhos.tamanho-2);
  //Anulações dos Empenhos
  fonteAnlEmpenhos = Dados.contabilidade.v1.anulacoes.empenhos;
  dadosAnlEmpenhos = fonteAnlEmpenhos.busca(campos: "empenho(exercicio(ano), numeroCadastro(numero)), anulacao(data, valor, motivo)" , criterio: "empenho.id in ($listaEmpenhos)");
  percorrer (dadosAnlEmpenhos) { ane ->
    empNumero = ane.empenho.numeroCadastro.numero;
    empAno = ane.empenho.exercicio.ano;
    data = ane.anulacao.data;
    credor = ane.empenho.credor.nome;
    especificacao = ane.anulacao.motivo;
    valor = ane.anulacao.valor;
    
    fonte.inserirLinha([
      tipoRegistro: "Anulação de Empenho",
      empNumero: empNumero,
      empAno: empAno,
      data: data,
      credor:  credor,
      especificacao: especificacao,
      valor: valor
    ]);
  }
}
//Fonte das liquidações
fonteLiq = Dados.contabilidade.v1.liquidacoesEmpenhos;
dadosLiq = fonteLiq.busca(campos: "id, data, valor, especificacao, exercicio(ano), numeroCadastro(numero), empenho(id, credor(nome), exercicio(ano), numeroCadastro(numero)), camposAdicionais(padrao(ano_processo_desp, processo_desp))", criterio: "exercicio.ano = $p_exercicio and entidade.id = $p_entidade");
percorrer (dadosLiq) { liq ->
  imprimir "campos adicionais" + liq.camposAdicionais.padrao.processo_desp
  chave = [idEmp: liq.empenho.id];
  se(p_numeroProcesso==liq.camposAdicionais.padrao.processo_desp && p_anoProcesso==liq.camposAdicionais.padrao.ano_processo_desp || liq.camposAdicionais.padrao.processo_desp == [:] && liq.camposAdicionais.padrao.ano_processo_desp == [:] && mapaEmpenhos[chave]){
    liqId = liq.id;
    empNumero = liq.empenho.numeroCadastro.numero;
    empAno = liq.empenho.exercicio.ano;
    data = liq.data;
    credor = liq.empenho.credor.nome;
    especificacao = liq.especificacao;
    valor = liq.valor;
    liqNumero = liq.numeroCadastro.numero;
    liqAno = liq.exercicio.ano;
    
    listaLiquidacoes += ""+liqId + ", ";
    fonte.inserirLinha([
      tipoRegistro: "Liquidação",
      empNumero: empNumero,
      empAno: empAno,
      data: data,
      credor:  credor,
      especificacao: especificacao,
      valor: valor,
      liqNumero: liqNumero,
      liqAno: liqAno
    ]);
  }
}
se(listaLiquidacoes!=""){
  listaLiquidacoes = listaLiquidacoes.esquerda(listaLiquidacoes.tamanho-2);
  
  //Fonte dos comprovantes por liquidação
  fonteComprovantes = Dados.contabilidade.v1.comprovantesLiquidacoes;
  dadosComprovantes = fonteComprovantes.busca(campos: "liquidacao(especificacao, numeroCadastro(numero), exercicio(ano), empenho(numeroCadastro(numero), exercicio(ano), especificacao)), comprovanteVinculo(valor, comprovante(numero, serie, data,tipo(descricao)))", criterio: "liquidacao.id in ($listaLiquidacoes)")
  
  percorrer (dadosComprovantes) { cp ->
    empNumero = cp.liquidacao.empenho.numeroCadastro.numero;
    empAno = cp.liquidacao.empenho.exercicio.ano;
    especificacao = cp.liquidacao.empenho.especificacao;
    liqNumero = cp.liquidacao.numeroCadastro.numero;
    liqAno = cp.liquidacao.exercicio.ano;
    data = cp.comprovanteVinculo.comprovante.data;
    valor = cp.comprovanteVinculo.valor;
    credor = cp.comprovanteVinculo.comprovante.tipo.descricao + " - " + cp.comprovanteVinculo.comprovante.numero;
    fonte.inserirLinha([
      tipoRegistro: "Comprovante",
      empNumero: empNumero,
      empAno: empAno,
      data: data,
      credor:  credor,
      especificacao: especificacao,
      valor: valor,
      liqNumero: liqNumero,
      liqAno: liqAno
    ]);
  }
  
  //Pagamentos
  fontePagamentos = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
  dadosPagamentos = fontePagamentos.busca(campos: "liquidacao(exercicio(ano), numeroCadastro(numero),empenho(numeroCadastro(numero), exercicio(ano), especificacao)),pagamento(data, baixa(numeroDocumento, valor), exercicio(ano), numeroCadastro(numero))", criterio: "liquidacao.id in ($listaLiquidacoes)");
  percorrer (dadosPagamentos) { pag ->
    empNumero = pag.liquidacao.empenho.numeroCadastro.numero;
    empAno = pag.liquidacao.empenho.exercicio.ano;
    especificacao = pag.liquidacao.empenho.especificacao;
    liqNumero = pag.liquidacao.numeroCadastro.numero;
    liqAno = pag.liquidacao.exercicio.ano;
    
    pagNumero = pag.pagamento.numeroCadastro.numero;
    pagAno = pag.pagamento.exercicio.ano;
    data = pag.pagamento.data;
    valor = pag.pagamento.baixa.valor;
    fonte.inserirLinha([
      tipoRegistro: "Pagamento",
      empNumero: empNumero,
      empAno: empAno,
      data: data,
      credor:  credor,
      especificacao: especificacao,
      valor: valor,
      liqNumero: liqNumero,
      liqAno: liqAno,
      pagNumero: pagNumero,
      pagAno: pagAno
    ]);
  }
  
  //Anulação de pagamentos
  fonteAnulacaoPagamentos = Dados.contabilidade.v1.anulacoes.vinculosPagamentosLiquidacoes;
  dadosAnulacaoPagamentos = fonteAnulacaoPagamentos.busca(campos: "pagamentoLiquidacao(liquidacao(numeroCadastro(numero), exercicio(ano), empenho(exercicio(ano), numeroCadastro(numero), especificacao)),pagamento(baixa(numeroDocumento), exercicio(ano))), anulacaoPagamento(anulacao(data, valor))", criterio: "pagamentoLiquidacao.liquidacao.id in ($listaLiquidacoes)");
  
  percorrer (dadosAnulacaoPagamentos) { anp ->
    empNumero = anp.pagamentoLiquidacao.liquidacao.empenho.numeroCadastro.numero;
    empAno = anp.pagamentoLiquidacao.liquidacao.empenho.exercicio.ano;
    especificacao = anp.pagamentoLiquidacao.liquidacao.empenho.especificacao;
    liqNumero = anp.pagamentoLiquidacao.liquidacao.numeroCadastro.numero;
    liqAno = anp.pagamentoLiquidacao.liquidacao.exercicio.ano;
    
    pagNumero = anp.pagamentoLiquidacao.pagamento.baixa.numeroDocumento;
    pagAno = anp.pagamentoLiquidacao.pagamento.exercicio.ano;
    data = anp.anulacaoPagamento.anulacao.data;
    valor = anp.anulacaoPagamento.anulacao.valor;
    fonte.inserirLinha([
      tipoRegistro: "Anulação de Pagamento",
      empNumero: empNumero,
      empAno: empAno,
      data: data,
      credor:  credor,
      especificacao: especificacao,
      valor: valor,
      liqNumero: liqNumero,
      liqAno: liqAno,
      pagNumero: pagNumero,
      pagAno: pagAno
    ]);
  }
  
  //Anulação das Liquidações
  fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(campos: "liquidacao(id,numeroCadastro(numero), exercicio(ano), empenho(numeroCadastro(numero), exercicio(ano), credor(nome)), camposAdicionais(padrao(ano_processo_desp, processo_desp))), anulacao(data, valor, motivo)", criterio: "liquidacao.id in ($listaLiquidacoes)");
  
  percorrer (dadosLiquidacoesEmpenhos) { anl ->
    empNumero = anl.liquidacao.empenho.numeroCadastro.numero;
    empAno = anl.liquidacao.empenho.exercicio.ano;
    data = anl.anulacao.data;
    credor = anl.empenho.credor.nome;
    especificacao = anulacao.motivo;
    valor = anl.anulacao.valor;
    liqNumero = anl.liquidacao.numeroCadastro.numero;
    liqAno = anl.liquidacao.exercicio.ano;
    
    fonte.inserirLinha([
      tipoRegistro: "Anulação de Liquidação",
      empNumero: empNumero,
      empAno: empAno,
      data: data,
      credor:  credor,
      especificacao: especificacao,
      valor: valor,
      liqNumero: liqNumero,
      liqAno: liqAno
    ]);
  }
}

//Fonte das despesas Extras
fonteDespesasExtras = Dados.contabilidade.v1.despesasExtras;
dadosDespesasExtras = fonteDespesasExtras.busca(campos: "id, camposAdicionais(padrao(ano_processo_desp, processo_desp)), numeroCadastro(numero), exercicio(ano), credor(nome), baixa(data, numeroDocumento, transacaoFinanceiraExercicio(exercicio(ano))), data, valor, especificacao,paga", criterio: "exercicio.ano = $p_exercicio and entidade.id = $p_entidade");

percorrer (dadosDespesasExtras) { dEx ->
  se(p_numeroProcesso==dEx.camposAdicionais.padrao.processo_desp && p_anoProcesso==dEx.camposAdicionais.padrao.ano_processo_desp){
    despesaId = dEx.id;
    credor= dEx.credor.nome;
    especificacao= dEx.especificacao;
    valor= dEx.valor;
    tipoRegistro = "D.E. Emitida";
    data= dEx.data;				
    despExNumero= dEx.numeroCadastro.numero;
    despExAno= dEx.exercicio.ano;
    
    listaDespesas += ""+despesaId + ", ";
    //Insere a emissão da despesa extra
    fonte.inserirLinha([
      tipoRegistro: tipoRegistro,
      data: data,
      credor:  credor,
      especificacao: especificacao,
      valor: valor,
      despExNumero: despExNumero,
      despExAno: despExAno
    ]);
    se(dEx.paga==true){
      tipoRegistro = "D.E. Paga";
      data= dEx.baixa.data;
      //Caso ela tenha sido paga, insere seus dados de pagamento
      fonte.inserirLinha([
        tipoRegistro: tipoRegistro,
        data: data,
        credor:  credor,
        especificacao: especificacao,
        valor: valor,
        despExNumero: despExNumero,
        despExAno: despExAno
      ]);
    }
  }
}
se(listaDespesas!=""){
  listaDespesas = listaDespesas.esquerda(listaDespesas.tamanho-2);
  //Anulações das Despesas Extras
  fonteAnulacaoDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras;
  dadosAnulacaoDespesasExtras = fonteAnulacaoDespesasExtras.busca(campos: "anulacao(data, valor, motivo), despesaExtra(id,camposAdicionais(padrao(ano_processo_desp, processo_desp)), numeroCadastro(numero), exercicio(ano), credor(nome))", criterio: "despesaExtra.id in ($listaDespesas)");
  
  percorrer (dadosAnulacaoDespesasExtras) { adx ->
    despId = adx.despesaExtra.id;
    
    credor= adx.despesaExtra.credor.nome;
    especificacao= adx.anulacao.motivo;
    valor= adx.anulacao.valor;
    tipoRegistro = "Anulação de Despesa Extra";
    data= adx.anulacao.data;
    despExNumero= adx.despesaExtra.numeroCadastro.numero;
    despExAno= adx.despesaExtra.exercicio.ano;
    fonte.inserirLinha([
      tipoRegistro: tipoRegistro,
      data: data,
      credor:  credor,
      especificacao: especificacao,
      valor: valor,
      despExNumero: despExNumero,
      despExAno: despExAno
    ]);
  }
}
retornar fonte;
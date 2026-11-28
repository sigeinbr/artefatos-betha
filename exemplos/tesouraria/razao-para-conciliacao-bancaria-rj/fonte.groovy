/* ALTERAÇÕES
14/06/19 - Gabriel José - Corrigido os saldos anteriores - CI-65559
29/08/19 - Gabriel José - Correção da busca dos saldos/Otimização do código - CI-68635 */
utilitarios = Scripts.util_tesouraria_cloud_custom.importar();

esquema = [
  contaId: Esquema.caracter,
  contaBanco: Esquema.caracter,
  contaAgencia: Esquema.caracter,
  contaNumero: Esquema.caracter,
  contaDescricao: Esquema.caracter,
  saldoAnterior: Esquema.numero,
  dataSaldo: Esquema.data,
  dataMovimentacao: Esquema.data,
  historico: Esquema.caracter,
  contrapartida: Esquema.caracter,
  tipoMovimento: Esquema.caracter,
  entrada: Esquema.numero,
  saida: Esquema.numero
];
fonte = Dados.dinamico.v2.novo(esquema);

entidade = parametros.entidade.selecionado.valor;
data_ini = parametros.data.valor;
data_fin = parametros.data_fin.valor.format("yyyy-MM-dd");
p_contas = parametros.p_contas?.selecionados?.valor?:nulo;
p_detalharReceitas = parametros.p_detalharReceitas.selecionado.valor;
p_agruparContrapartida = parametros.p_agruparContrapartida.selecionado.valor;
p_exibirEspecificacao = parametros.p_exibirEspecificacao.selecionado.valor;

se (p_contas){
  contas=[];
  contas = p_contas;
  p_contas = (""+p_contas).substituir("[","").substituir("]","");
}
imprimir "CONTA >> $p_contas"

dia = Numeros.numero(data_ini.formatar('dd'));
mesAux = Numeros.numero(data_ini.formatar('MM'));
exercicio = Numeros.numero(data_ini.formatar('yyyy'));
dataComeco = Datas.data(exercicio,1,1).formatar("yyyy-MM-dd");
dataSaldoAnterior = (Datas.data(exercicio, mesAux, dia) - 1.dia);
data_ini = parametros.data.valor.format("yyyy-MM-dd");
imprimir "$dataSaldoAnterior $data_ini"
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
idNatureza     = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
  mascaraNatureza     = utilitarios.formatacaoMascara(idNatureza);

//Criar as variáveis
mapaDespEx = [:];
mapaArrecadacoes = [:];
mapaAnlArrecadacoes = [:];
listaMovimentos = [];

/*ENCONTRAR OS SALDOS INICIAIS DAS CONTAS*/
mapaAnterior = [:];
camposAnterior   = "entidade.id,saldoAnterior,contaBancariaEntidade(id,descricao,conta(numero,digito,banco(nome),agencia(numeroAgencia,digitoAgencia))),data(day,month,year)"
criterioAnterior = "entidadeId = $entidade and contaBancariaEntidade.id > 0"

ordenacaoSaldo = "data asc";

SaldoAnterior = Dados.contabilidade.
  v1.
  saldoBancario
.busca(criterio: criterioAnterior, campos:camposAnterior,ordenacao: ordenacaoSaldo, parametros:[dataInicial:dataComeco,dataFinal:dataComeco]);  

percorrer(SaldoAnterior){ ant ->
  contaNumero = ant.contaBancariaEntidade.conta.numero!=""?ant.contaBancariaEntidade.conta.numero+ "-" + ant.contaBancariaEntidade.conta.digito:"";
  chaveSaldo = [
    contaAnterior: ant.contaBancariaEntidade.id
  ];
  se(!mapaAnterior[chaveSaldo]){
    mapaAnterior[chaveSaldo] = [
      valorSaldoAnterior: ant.saldoAnterior?:0.0,
      contaBanco: ant.contaBancariaEntidade.conta.banco.nome,
      contaAgencia: ant.contaBancariaEntidade.conta.agencia.numeroAgencia + "-" + ant.contaBancariaEntidade.conta.agencia.digitoAgencia,
      contaNumero: contaNumero,
      contaDescricao: ant.contaBancariaEntidade.descricao
    ]
  }
}
//EMPENHO    
criterioLiquidacoes = "entidade.id = $entidade and pagamento.data>=$dataComeco and pagamento.data <= $data_fin";
criterioLiquidacoes+=" and pagamento.baixa.contaBancariaEntidade.id > 0";

fontePagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
dadosPagamentosVinculosLiquidacoes = fontePagamentosVinculosLiquidacoes.busca(campos: "valor,pagamento(numeroCadastro.numero,baixa(contaBancariaEntidade(id,descricao,conta(numero,digito,banco(nome),agencia(numeroAgencia,digitoAgencia)))), data), liquidacao(especificacao, numeroCadastro(numero), empenho(numeroCadastro(numero), especificacao, credor(nome)))", criterio: criterioLiquidacoes);

percorrer (dadosPagamentosVinculosLiquidacoes) { liq ->
  contaAgencia= liq.pagamento.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia + "-" + liq.pagamento.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia;
  contaNumero = liq.pagamento.baixa.contaBancariaEntidade.conta.numero!=""?liq.pagamento.baixa.contaBancariaEntidade.conta.numero+ "-" + liq.pagamento.baixa.contaBancariaEntidade.conta.digito:""
  dataMovimentacao= liq.pagamento.data;
  historico= "Pagamento Nº$liq.pagamento.numeroCadastro.numero do empenho Nº$liq.liquidacao.empenho.numeroCadastro.numero, liquidação Nº$liq.liquidacao.numeroCadastro.numero";
  se(p_exibirEspecificacao =="S"){
    historico+=" ref: ";
    se(liq.liquidacao.especificacao!=""){historico +=liq.liquidacao.especificacao}senao{historico +=liq.liquidacao.empenho.especificacao}
  }
  se(dataMovimentacao.formatar("yyyy-MM-dd") >= data_ini){
    
    listaMovimentos << [
      contaId: liq.pagamento.baixa.contaBancariaEntidade.id,
      contaBanco: liq.pagamento.baixa.contaBancariaEntidade.conta.banco.nome,
      contaAgencia: contaAgencia,
      contaNumero: contaNumero,
      contaDescricao: liq.pagamento.baixa.contaBancariaEntidade.descricao,
      dataMovimentacao: dataMovimentacao,
      historico: historico,
      contrapartida: liq.liquidacao.empenho.credor.nome,
      entrada: 0.0,
      saida: liq.valor,
      tipoMovimento: "S"
    ]
  }senao{
    //Atualiza o saldo atual com base nos valores
    chaveSaldo = [
      contaAnterior: liq.pagamento.baixa.contaBancariaEntidade.id
    ];
    se (mapaAnterior[chaveSaldo]){
      mapaAnterior[chaveSaldo].valorSaldoAnterior -= liq.valor;
    }senao{      
      mapaAnterior[chaveSaldo] = [
        valorSaldoAnterior: 0 - liq.valor,
        contaBanco: liq.pagamento.baixa.contaBancariaEntidade.conta.banco.nome,
        contaAgencia: contaAgencia,
        contaNumero: contaNumero,
        contaDescricao: liq.pagamento.baixa.contaBancariaEntidade.descricao
      ]
    }
  }
}       
imprimir "EMPENHO OK"
//ANULACOES DE EMPENHOS
fonteAnlLiquidacoes = Dados.contabilidade.v1.anulacoes.vinculosPagamentosLiquidacoes;
criteriosAnlLiquidacoes = "entidade.id = $entidade and anulacaoPagamento.anulacao.data >= $dataComeco and anulacaoPagamento.anulacao.data <= $data_fin";
criteriosAnlLiquidacoes+=" and anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.id > 0";
dadosAnlLiquidacoes = fonteAnlLiquidacoes.busca(criterio: criteriosAnlLiquidacoes,campos: "anulacaoPagamento(anulacao(data, valor), numeroCadastro(numero), pagamento(baixa(numeroDocumento, contaBancariaEntidade(id,descricao, conta(banco(nome),agencia(numeroAgencia,digitoAgencia), numero, digito))))), pagamentoLiquidacao(liquidacao(numeroCadastro(numero), empenho(credor(nome),numeroCadastro(numero), especificacao), especificacao))")

percorrer (dadosAnlLiquidacoes) { ali ->
  contaAgencia= ali.anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia + "-" + ali.anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia;
  contaNumero= ali.anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.conta.numero;
  se(contaNumero!=""){contaNumero+="-" + ali.anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.conta.digito}
  dataMovimentacao= ali.anulacaoPagamento.anulacao.data;
  historico= "Anulação Nº$ali.anulacaoPagamento.numeroCadastro.numero do pagamento Nº$ali.anulacaoPagamento.pagamento.baixa.numeroDocumento do empenho Nº$ali.pagamentoLiquidacao.liquidacao.empenho.numeroCadastro.numero, liquidação Nº$ali.pagamentoLiquidacao.liquidacao.numeroCadastro.numero";
  se(p_exibirEspecificacao =="S"){
    historico += " ref: ";
    historico += ali.pagamentoLiquidacao.liquidacao.especificacao!=""?ali.pagamentoLiquidacao.liquidacao.especificacao:ali.pagamentoLiquidacao.liquidacao.empenho.especificacao
  }
  se(dataMovimentacao.formatar("yyyy-MM-dd") >= data_ini){
    listaMovimentos << [
      contaId: ali.anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.id,
      contaBanco: ali.anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.conta.banco.nome,
      contaAgencia: contaAgencia,
      contaNumero: contaNumero,
      contaDescricao: ali.anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.descricao,
      dataMovimentacao: dataMovimentacao,
      historico: historico,
      contrapartida: ali.pagamentoLiquidacao.liquidacao.empenho.credor.nome,
      entrada: ali.anulacaoPagamento.anulacao.valor,
      saida: 0.0,
      tipoMovimento: "E"
    ]
  }senao{
    //Atualiza o saldo atual com base nos valores
    chaveSaldo = [
      contaAnterior: ali.anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.id
    ];
    se (mapaAnterior[chaveSaldo]){
      mapaAnterior[chaveSaldo].valorSaldoAnterior += ali.anulacaoPagamento.anulacao.valor;
    }senao{
      mapaAnterior[chaveSaldo] = [
        valorSaldoAnterior: ali.anulacaoPagamento.anulacao.valor,
        contaBanco: ali.anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.conta.banco.nome,
        contaAgencia: contaAgencia,
        contaNumero: contaNumero,
        contaDescricao: ali.anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.descricao,
      ]
    }
  }
}   
imprimir "ANULACOES DE EMPENHOS OK"
//DESPESAS EXTRAS
fonteDespesasExtras = Dados.contabilidade.v1.classificacoesDespesasExtras;
criterioDespesasExtras = "entidade.id = $entidade and despesaExtra.baixa.data >= $dataComeco and despesaExtra.baixa.data <= $data_fin";
criterioDespesasExtras+=" and despesaExtra.baixa.contaBancariaEntidade.id > 0";
dadosDespesasExtras = fonteDespesasExtras.busca(criterio: criterioDespesasExtras,campos: "tipo,despesaExtra(id, valor,numeroCadastro(numero), baixa(data, contaBancariaEntidade(id,descricao, conta(numero, digito, banco(nome),agencia(numeroAgencia,digitoAgencia)))), especificacao, paga, credor(nome)), retencao(descricao), receitaExtra(descricao)")

percorrer (dadosDespesasExtras) { dex ->
  se(dex.despesaExtra.paga==true){
    //Guarda as classificações para utilizar no mapa de anulações
    chaveDespEx = [
      despId: dex.despesaExtra.id
    ];
    mapaDespEx[chaveDespEx] = [
      receita: dex.receitaExtra.descricao,
      retencao: dex.retencao.descricao
    ];
    contaAgencia= dex.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia + "-" + dex.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia;
    contaNumero= dex.despesaExtra.baixa.contaBancariaEntidade.conta.numero;
    se(contaNumero!=""){contaNumero+="-" + dex.despesaExtra.baixa.contaBancariaEntidade.conta.digito;}
    dataMovimentacao= dex.despesaExtra.baixa.data;
    historico= "Pagamento da despesa extra Nº$dex.despesaExtra.numeroCadastro.numero, classificação: ";
    se(dex.tipo=="RECEITA_EXTRA"){historico+=dex.receitaExtra.descricao;}
    se(dex.tipo=="RETENCAO_EXTRA"){historico+=dex.retencao.descricao;}
    se(p_exibirEspecificacao =="S"){
      historico+=" ref: $dex.despesaExtra.especificacao";
    }
    se(dataMovimentacao.formatar("yyyy-MM-dd") >= data_ini){
      listaMovimentos << [
        contaId: dex.despesaExtra.baixa.contaBancariaEntidade.id,
        contaBanco: dex.despesaExtra.baixa.contaBancariaEntidade.conta.banco.nome,
        contaAgencia: contaAgencia,
        contaNumero: contaNumero,
        contaDescricao: dex.despesaExtra.baixa.contaBancariaEntidade.descricao,
        dataMovimentacao: dataMovimentacao,
        historico: historico,
        contrapartida: dex.despesaExtra.credor.nome,
        entrada: 0.0,
        saida: dex.despesaExtra.valor,
        tipoMovimento: "S"
      ];
    }senao{
      //Atualiza o saldo atual com base nos valores
      chaveSaldo = [
        contaAnterior: dex.despesaExtra.baixa.contaBancariaEntidade.id
      ];
      se (mapaAnterior[chaveSaldo]){
        mapaAnterior[chaveSaldo].valorSaldoAnterior -= dex.despesaExtra.valor;
      }senao{
        mapaAnterior[chaveSaldo] = [
          valorSaldoAnterior: 0 - dex.despesaExtra.valor,
          contaBanco: contaBanco,
          contaAgencia: contaAgencia,
          contaNumero: contaNumero,
          contaDescricao: contaDescricao
        ]
      }
    }
  }
}
imprimir "DESPESAS EXTRAS OK"
//ANULACAO DESPESAS EXTRAS
fonteDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras;
criterioAnlDespesasExtras = "anulacao.entidade.id = $entidade and anulacao.data >= $dataComeco and anulacao.data <= $data_fin";
criterioAnlDespesasExtras+=" and despesaExtra.baixa.contaBancariaEntidade.id > 0";
dadosDespesasExtras = fonteDespesasExtras.busca(campos: "anulacao(data, valor), despesaExtra(id,especificacao, paga, baixa(contaBancariaEntidade(descricao, conta(banco(nome),agencia(numeroAgencia,digitoAgencia), numero, digito), id)), credor(nome))")

percorrer (dadosDespesasExtras) { adx ->
  despId = adx.despesaExtra.id;
  
  se(adx.despesaExtra.paga==true){
    contaAgencia= adx.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia + "-"  + adx.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia;
    contaNumero = adx.despesaExtra.baixa.contaBancariaEntidade.conta.numero;
    se(contaNumero!=""){contaNumero+="-" + adx.despesaExtra.baixa.contaBancariaEntidade.conta.digito;}
    dataMovimentacao= adx.anulacao.data;
    
    //Busca das receitas e retenções na fonte de classificações de despesa extra
    chaveDespesaExtra = [
      despId: despId
    ];
    receita = mapaDespEx[chaveDespesaExtra]?.receita?:""
    retencao = mapaDespEx[chaveDespesaExtra]?.retencao?:""
    
    historico= "Anulação do Pagamento da despesa extra Nº$adx.despesaExtra.numeroCadastro.numero, classificação: ";
    se(receita=="RECEITA_EXTRA"){historico+=receita}
    se(retencao=="RETENCAO_EXTRA"){historico+= retencao}
    se(p_exibirEspecificacao =="S"){
      historico+=" ref: $adx.despesaExtra.especificacao";
    }
    
    se(dataMovimentacao.formatar("yyyy-MM-dd") >= data_ini){
      listaMovimentos << [
        contaId: adx.despesaExtra.baixa.contaBancariaEntidade.id,
        contaBanco: adx.despesaExtra.baixa.contaBancariaEntidade.conta.banco.nome,
        contaAgencia: contaAgencia,
        contaNumero: contaNumero,
        contaDescricao: adx.despesaExtra.baixa.contaBancariaEntidade.descricao,
        dataMovimentacao: dataMovimentacao,
        historico: historico,
        contrapartida: adx.despesaExtra.credor.nome,
        entrada: adx.anulacao.valor,
        saida: 0.0,
        tipoMovimento: "E"
      ]
    }senao{
      //Atualiza o saldo atual com base nos valores
      chaveSaldo = [
        contaAnterior: adx.despesaExtra.baixa.contaBancariaEntidade.id
      ];
      valor = adx.anulacao.valor;
      se (mapaAnterior[chaveSaldo]){
        mapaAnterior[chaveSaldo].valorSaldoAnterior += valor;
      }senao{
        mapaAnterior[chaveSaldo] = [
          valorSaldoAnterior: valor,
          contaId: adx.despesaExtra.baixa.contaBancariaEntidade.id,
          contaBanco: adx.despesaExtra.baixa.contaBancariaEntidade.conta.banco.nome,
          contaAgencia: contaAgencia,
          contaNumero: contaNumero,
          contaDescricao: adx.despesaExtra.baixa.contaBancariaEntidade.descricao
        ];
      }
    }
  }
}

imprimir "ANULACAO DESPESAS EXTRAS OK"
//Arrecadacoes Orcamentarias
fonteArrecadacoesOrcamentarias = Dados.contabilidade.v1.receitas.arrecadacoesOrcamentarias;
criterioArrecadacoesOrcamentarias = "arrecadacao.situacao != 'EM_ELABORACAO' and entidade.id = $entidade and arrecadacao.data >= $dataComeco and arrecadacao.data <= $data_fin";
criterioArrecadacoesOrcamentarias+=" and arrecadacao.contaBancariaEntidade.id > 0";
dadosArrecadacoesOrcamentarias = fonteArrecadacoesOrcamentarias.busca(criterio: criterioArrecadacoesOrcamentarias,campos: "id, valor, totalDeducoes,receitaOrcamentaria(natureza(numero, descricao)), arrecadacao(id, situacao,numeroDocumento, especificacao, contaBancariaEntidade(id,descricao, conta(banco(nome),agencia(numeroAgencia,digitoAgencia), numero, digito)), data, valor)")

percorrer (dadosArrecadacoesOrcamentarias) { aro ->
  contaAgencia = aro.arrecadacao.contaBancariaEntidade.conta.agencia.numeroAgencia + "-" + aro.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia;
  contaNumero = aro.arrecadacao.contaBancariaEntidade.conta.numero;
  se(contaNumero!=""){contaNumero+="-" + aro.arrecadacao.contaBancariaEntidade.conta.digito;}
  dataMovimentacao = aro.arrecadacao.data;
  historico = "Arrecadação Orçamentária Nº$aro.arrecadacao.numeroDocumento";
  historico += p_exibirEspecificacao =="S"?" ref: $aro.arrecadacao.especificacao":""
  contrapartida = "";
  se(p_detalharReceitas=="S"){
    contrapartida= utilitarios.formatarCampo(mascaraNatureza, (""+aro.receitaOrcamentaria.natureza.numero ))+" - "+ aro.receitaOrcamentaria.natureza.descricao;
    se(dataMovimentacao.formatar("yyyy-MM-dd") >= data_ini){
      listaMovimentos << [
        contaId: aro.arrecadacao.contaBancariaEntidade.id,
        contaBanco: aro.arrecadacao.contaBancariaEntidade.conta.banco.nome,
        contaAgencia: contaAgencia,
        contaNumero: contaNumero,
        contaDescricao: aro.arrecadacao.contaBancariaEntidade.descricao,
        dataMovimentacao: dataMovimentacao,
        historico: historico,
        contrapartida: contrapartida,
        entrada: aro.valor - aro.totalDeducoes?:0,
        saida: 0.0,
        tipoMovimento: "E"
      ]
    }senao{
      //Atualiza o saldo atual com base nos valores
      chaveSaldo = [
        contaAnterior: aro.arrecadacao.contaBancariaEntidade.id
      ];
      se (mapaAnterior[chaveSaldo]){
        mapaAnterior[chaveSaldo].valorSaldoAnterior += aro.valor - aro.totalDeducoes?:0;
      }senao{
        mapaAnterior[chaveSaldo] = [
          valorSaldoAnterior: aro.valor - aro.totalDeducoes?:0,
          contaBanco: aro.arrecadacao.contaBancariaEntidade.conta.banco.nome,
          contaAgencia: contaAgencia,
          contaNumero: contaNumero,
          contaDescricao: aro.arrecadacao.contaBancariaEntidade.descricao,
        ]
      }
    }
  }senao{
    chaveArrecadacao = [
      idArrecadacao: aro.arrecadacao.id,
      dataMovimentacao: dataMovimentacao
    ];
    se(mapaArrecadacoes[chaveArrecadacao]){
      mapaArrecadacoes[chaveArrecadacao].entrada += aro.valor - aro.totalDeducoes?:0;
    }senao{    
      mapaArrecadacoes[chaveArrecadacao] = [
        contaId: aro.arrecadacao.contaBancariaEntidade.id,
        contaBanco: aro.arrecadacao.contaBancariaEntidade.conta.banco.nome,
        contaAgencia: contaAgencia,
        contaNumero: contaNumero,
        contaDescricao: aro.arrecadacao.contaBancariaEntidade.descricao,
        dataMovimentacao: dataMovimentacao,
        historico: historico,
        contrapartida: contrapartida?:"",
        entrada: aro.valor - aro.totalDeducoes?:0,
        saida: 0.0,
        tipoMovimento: "E"
      ];
    }
  }
}
se(p_detalharReceitas=="N"){
  mapaArrecadacoes.each(){ k , v -> 
    se(v.dataMovimentacao.formatar("yyyy-MM-dd") >= data_ini){
      listaMovimentos << [
        contaId: v.contaId,
        contaBanco: v.contaBanco,
        contaAgencia: v.contaAgencia,
        contaNumero: v.contaNumero,
        contaDescricao: v.contaDescricao,
        dataMovimentacao: v.dataMovimentacao,
        historico: v.historico,
        contrapartida: v.contrapartida,
        entrada: v.entrada,
        saida: 0.0,
        tipoMovimento: v.tipoMovimento
      ]
    }senao{
      //Atualiza o saldo atual com base nos valores
      chaveSaldo = [
        contaAnterior: v.contaId
      ];
      se (mapaAnterior[chaveSaldo]){
        mapaAnterior[chaveSaldo].valorSaldoAnterior += v.entrada;
      }senao{
        mapaAnterior[chaveSaldo] = [
          valorSaldoAnterior: v.entrada,
          contaId: v.contaId,
          contaBanco: v.contaBanco,
          contaAgencia: v.contaAgencia,
          contaNumero: v.contaNumero,
          contaDescricao: v.contaDescricao
        ]
      }
    }
  }
}

imprimir "ARRECADACOES ORCAMENTARIAS OK"
//Anulacao Arrecadacoes Orcamentarias
criterioAnlArrecadacoesOrcamentarias = "anulacaoArrecadacao.arrecadacao.situacao != 'EM_ELABORACAO' and entidade.id = $entidade and anulacaoArrecadacao.anulacao.data >= $dataComeco and anulacaoArrecadacao.anulacao.data <= $data_fin";
criterioAnlArrecadacoesOrcamentarias+=" and anulacaoArrecadacao.arrecadacao.contaBancariaEntidade.id > 0";
camposAnlArr = "valor, anulacaoArrecadacao(anulacao(data, valor)), receitaArrecadacao(arrecadacao(id,numeroDocumento, especificacao, contaBancariaEntidade(id, descricao, conta(banco(nome),agencia(numeroAgencia,digitoAgencia), numero, digito)))), receitaOrcamentaria(natureza(numero, descricao))";
fonteAnlArrecadacoesOrcamentarias = Dados.contabilidade.v1.receitas.anulacoes.ArrecadacoesOrcamentarias;
dadosAnlArrecadacoesOrcamentarias = fonteAnlArrecadacoesOrcamentarias.busca(campos: camposAnlArr, criterio: criterioAnlArrecadacoesOrcamentarias);

percorrer (dadosAnlArrecadacoesOrcamentarias) { aao ->
  contaAgencia= aao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.numeroAgencia + "-" + aao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia;
  contaNumero= aao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero;
  se(contaNumero!=""){contaNumero+="-" + aao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito;}
  dataMovimentacao= aao.anulacaoArrecadacao.anulacao.data;
  historico = "Anulação da Arrecadação Orçamentária Nº$aao.receitaArrecadacao.arrecadacao.numeroDocumento";
  historico += p_exibirEspecificacao =="S"?" ref: $aao.receitaArrecadacao.arrecadacao.especificacao":"";
  contrapartida = "";
  se(p_detalharReceitas=="S"){
    contrapartida= utilitarios.formatarCampo(mascaraNatureza, (""+aao.receitaOrcamentaria.natureza.numero ))+" - "+ aao.receitaOrcamentaria.natureza.descricao;
    se(dataMovimentacao.formatar("yyyy-MM-dd") >= data_ini){
      listaMovimentos << [
        contaId: aao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.id,
        contaBanco: aao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.nome,
        contaAgencia: contaAgencia,
        contaNumero: contaNumero,
        contaDescricao: aao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.descricao,
        dataMovimentacao: dataMovimentacao,
        historico: historico,
        contrapartida: contrapartida,
        entrada: 0.0,
        saida: aao.valor,
        tipoMovimento: "S"
      ]
    }senao{
      //Atualiza o saldo atual com base nos valores
      chaveSaldo = [
        contaAnterior: aao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.id
      ];
      se(mapaAnterior[chaveSaldo]){
        mapaAnterior[chaveSaldo].valorSaldoAnterior -= aao.valor;
      }senao{
        mapaAnterior[chaveSaldo] = [
          valorSaldoAnterior: 0 - aao.valor,
          contaBanco: aao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.nome,
          contaAgencia: contaAgencia,
          contaNumero: contaNumero,
          contaDescricao: aao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.descricao,
        ];
      }
    }
  }senao{
    chaveArrecadacao = [
      idArrecadacao: aao.receitaArrecadacao.arrecadacao.id,
      dataMovimentacao: dataMovimentacao
    ];
    se(mapaAnlArrecadacoes[chaveArrecadacao]){
      mapaAnlArrecadacoes[chaveArrecadacao].saida -= aao.valor;
    }senao{
      mapaAnlArrecadacoes[chaveArrecadacao] = [
        contaId: aao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.id,
        contaBanco: aao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.nome,
        contaAgencia: contaAgencia,
        contaNumero: contaNumero,
        contaDescricao: aao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.descricao,
        dataMovimentacao: dataMovimentacao,
        historico: historico,
        contrapartida: contrapartida?:"",
        entrada: 0.0,
        saida: aao.valor,
        tipoMovimento: "S"
      ];
    }
  }
}
se(p_detalharReceitas=="N"){
  mapaAnlArrecadacoes.each(){ k , v ->
    se(v.dataMovimentacao.formatar("yyyy-MM-dd") >= data_ini){
      
      listaMovimentos << [
        contaId: v.contaId,
        contaBanco: v.contaBanco,
        contaAgencia: v.contaAgencia,
        contaNumero: v.contaNumero,
        contaDescricao: v.contaDescricao,
        dataMovimentacao: v.dataMovimentacao,
        historico: v.historico,
        contrapartida: v.contrapartida,
        entrada: 0.0,
        saida: v.saida,
        tipoMovimento: v.tipoMovimento
      ]
    }senao{
      //Atualiza o saldo atual com base nos valores
      chaveSaldo = [
        contaAnterior: v.contaId
      ];
      se (mapaAnterior[chaveSaldo]){
        mapaAnterior[chaveSaldo].valorSaldoAnterior -= v.saida;
      }senao{
        mapaAnterior[chaveSaldo] = [
          valorSaldoAnterior: 0 - v.saida,
          contaId: v.contaId,
          contaBanco: v.contaBanco,
          contaAgencia: v.contaAgencia,
          contaNumero: v.contaNumero,
          contaDescricao: v.contaDescricao
        ]
      }
    }
  }
}

imprimir "ANULACOES ARRECADACOES ORCAMENTARIAS OK"
//Arrecadacoes Extraorcamentarias
criterioArrecadacoesExtraorcamentarias = "arrecadacao.situacao != 'EM_ELABORACAO' and entidade.id = $entidade and arrecadacao.data >= $dataComeco and arrecadacao.data <= $data_fin";
criterioArrecadacoesExtraorcamentarias+=" and arrecadacao.contaBancariaEntidade.id > 0";
fonteArrecadacoesExtraorcamentarias = Dados.contabilidade.v1.receitas.arrecadacoesExtraorcamentarias;
dadosArrecadacoesExtraorcamentarias = fonteArrecadacoesExtraorcamentarias.busca(campos: "arrecadacao(numeroDocumento, especificacao, data, contaBancariaEntidade(descricao, id, conta(numero, digito, banco(nome), agencia(numeroAgencia, digitoAgencia)))), receitaExtraExercicio(receitaExtra(descricao)), valor",criterio: criterioArrecadacoesExtraorcamentarias)

percorrer (dadosArrecadacoesExtraorcamentarias) { aex ->
  contaAgencia= aex.arrecadacao.contaBancariaEntidade.conta.agencia.numeroAgencia + "-" + aex.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia;
  contaNumero= aex.arrecadacao.contaBancariaEntidade.conta.numero;
  se(contaNumero!=""){contaNumero+="-" + aex.arrecadacao.contaBancariaEntidade.conta.digito;}
  dataMovimentacao= aex.arrecadacao.data;
  historico= "Arrecadação Extraorçamentária Nº$aex.arrecadacao.numeroDocumento";
  historico += p_exibirEspecificacao =="S"?" ref: $aex.arrecadacao.especificacao":"";
  
  se(dataMovimentacao.formatar("yyyy-MM-dd") >= data_ini){
    listaMovimentos << [
      contaId: aex.arrecadacao.contaBancariaEntidade.id,
      contaBanco: aex.arrecadacao.contaBancariaEntidade.conta.banco.nome,
      contaAgencia: contaAgencia,
      contaNumero: contaNumero,
      contaDescricao: aex.arrecadacao.contaBancariaEntidade.descricao,
      dataMovimentacao: dataMovimentacao,
      historico: historico,
      contrapartida: aex.receitaExtraExercicio.receitaExtra.descricao,
      entrada: aex.valor,
      saida: 0.0,
      tipoMovimento: "E"
    ];
  }senao{
    //Atualiza o saldo atual com base nos valores
    chaveSaldo = [
      contaAnterior: aex.arrecadacao.contaBancariaEntidade.id
    ];
    se (mapaAnterior[chaveSaldo]){
      mapaAnterior[chaveSaldo].valorSaldoAnterior += aex.valor;
    }senao{
      mapaAnterior[chaveSaldo] = [
        valorSaldoAnterior: aex.valor,
        contaBanco: aex.arrecadacao.contaBancariaEntidade.conta.banco.nome,
        contaAgencia: contaAgencia,
        contaNumero: contaNumero,
        contaDescricao: aex.arrecadacao.contaBancariaEntidade.descricao,
      ];
    }
  }
}

imprimir "ARRECADACOES EXTRAORCAMENTARIAS OK"
//Anulacoes Arrecadacoes Extraorcamentarias
criterioAnlArrecadacoesExtraorcamentarias = "arrecadacao.situacao != 'EM_ELABORACAO' and arrecadacao.entidade.id = $entidade and anulacao.data >= $dataComeco and anulacao.data <= $data_fin";
criterioAnlArrecadacoesExtraorcamentarias+=" and arrecadacao.contaBancariaEntidade.id > 0";
fonteArrecadacoesExtraorcamentarias = Dados.contabilidade.v1.anulacoes.arrecadacoesExtraorcamentarias;
dadosArrecadacoesExtraorcamentarias = fonteArrecadacoesExtraorcamentarias.busca(campos: "anulacao(data, valor), arrecadacao(contaBancariaEntidade(descricao, conta(banco(nome),agencia(numeroAgencia,digitoAgencia), numero, digito)), retencao(descricao), receitaExtra(descricao), tipoClassificacao, especificacao, numeroDocumento)",criterio: criterioAnlArrecadacoesExtraorcamentarias)

percorrer (dadosArrecadacoesExtraorcamentarias) { aex ->
  contaAgencia= aex.arrecadacao.contaBancariaEntidade.conta.agencia.numeroAgencia + "-" + aex.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia;
  contaNumero= aex.arrecadacao.contaBancariaEntidade.conta.numero;
  se(contaNumero!=""){contaNumero+="-" + aex.arrecadacao.contaBancariaEntidade.conta.digito;}
  dataMovimentacao= aex.anulacao.data;
  historico= "Anulação da Arrecadação Extraorçamentária Nº$aex.arrecadacao.numeroDocumento"
  historico+= p_exibirEspecificacao =="S"?" ref: $aex.arrecadacao.especificacao":"";
  
 se(aex.arrecadacao.tipoClassificacao=="RECEITA_EXTRA"){contrapartida=aex.arrecadacao.receitaExtra.descricao;}
 se(aex.arrecadacao.tipoClassificacao=="RETENCAO_EXTRA"){contrapartida=aex.arrecadacao.retencao.descricao;}
  
  se(dataMovimentacao.formatar("yyyy-MM-dd") >= data_ini){
    listaMovimentos << [
      contaId: aex.arrecadacao.contaBancariaEntidade.id,
      contaBanco: aex.arrecadacao.contaBancariaEntidade.conta.banco.nome,
      contaAgencia: contaAgencia,
      contaNumero: contaNumero,
      contaDescricao: aex.arrecadacao.contaBancariaEntidade.descricao,
      dataMovimentacao: dataMovimentacao,
      historico: historico,
      contrapartida: contrapartida,
      entrada: 0.0,
      saida: aex.anulacao.valor,
      tipoMovimento: "S"
    ];
  }senao{
    //Atualiza o saldo atual com base nos valores
    chaveSaldo = [
      contaAnterior: aex.arrecadacao.contaBancariaEntidade.id
    ];
    se (mapaAnterior[chaveSaldo]){
      mapaAnterior[chaveSaldo].valorSaldoAnterior -= aex.anulacao.valor;
    }senao{
      mapaAnterior[chaveSaldo] = [
        valorSaldoAnterior: 0 - aex.anulacao.valor,
        contaBanco: aex.arrecadacao.contaBancariaEntidade.conta.banco.nome,
        contaAgencia: contaAgencia,
        contaNumero: contaNumero,
        contaDescricao: aex.arrecadacao.contaBancariaEntidade.descricao,
      ];
    }
  }
}
imprimir "ANULACOES ARRECADACOES EXTRAORCAMENTARIAS OK"
//Transferencias Origem
criterioTransferencias = "entidade.id = $entidade and baixa.data >= $dataComeco and baixa.data <= $data_fin";
criterioTransferencias+=" and contaBancariaOrigem.id > 0 and contaBancariaDestino.id > 0";
fonteTransferencias = Dados.contabilidade.v1.transferencias;
dadosTransferencias = fonteTransferencias.busca(campos: "finalidade, data, valor, baixa(data), contaBancariaOrigem(conta(numero, digito, banco(nome),agencia(numeroAgencia,digitoAgencia)), descricao, id), contaBancariaDestino(conta(numero, digito, banco(nome),agencia(numeroAgencia,digitoAgencia)), descricao, id)",criterio: criterioTransferencias);

percorrer (dadosTransferencias) { tra ->
  contaId="";
  contaBanco="";
  contaNumero="";
  contaDescricao="";
  dataMovimentacao="";
  historico="";
  contrapartida="";
  valor=0.0;
  saldoAnterior=0.0;
  dataSaldo = dataSaldoAnterior;
  tipoMovimento="";
  contaBanco= tra.contaBancariaOrigem.conta.banco.nome;
  contaAgencia= tra.contaBancariaOrigem.conta.agencia.numeroAgencia + "-" + tra.contaBancariaOrigem.conta.agencia.digitoAgencia;
  contaNumero= tra.contaBancariaOrigem.conta.numero;
  se(contaNumero!=""){contaNumero+="-" + tra.contaBancariaOrigem.conta.digito;}
  contaDescricao= tra.contaBancariaOrigem.descricao;
  contaId= tra.contaBancariaOrigem.id;
  dataMovimentacao= tra.baixa.data;
  destinoId = tra.contaBancariaDestino.id;
  destinoBanco = tra.contaBancariaDestino.conta.banco.nome;
  destinoAgencia = tra.contaBancariaDestino.conta.agencia.numeroAgencia +"-"+tra.contaBancariaDestino.conta.agencia.digitoAgencia;
  destinoConta = tra.contaBancariaDestino.conta.numero +"-"+tra.contaBancariaDestino.conta.digito;
  historico= "Transferencia da conta $contaBanco $contaAgencia $contaNumero para $destinoBanco $destinoAgencia $destinoConta";
  se(p_exibirEspecificacao =="S"){
    historico+=" ref: $tra.finalidade";
  }
  valor= tra.valor;
  tipoMovimento = "S";
  
  //Conta origem
  contrapartida = "$destinoBanco $destinoAgencia $destinoConta";
  tipoMovimento = "S";
  
  se(dataMovimentacao.formatar("yyyy-MM-dd") >= data_ini){
    listaMovimentos << [
      contaId: contaId,
      contaBanco: contaBanco,
      contaAgencia: contaAgencia,
      contaNumero: contaNumero,
      contaDescricao: contaDescricao,
      dataMovimentacao: dataMovimentacao,
      historico: historico,
      contrapartida: contrapartida,
      entrada: 0.0,
      saida: valor,
      tipoMovimento: tipoMovimento
    ];
  }senao{
    //Atualiza o saldo atual com base nos valores
    chaveSaldo = [
      contaAnterior: contaId
    ];
    se (mapaAnterior[chaveSaldo]){
      mapaAnterior[chaveSaldo].valorSaldoAnterior -= valor;
    }senao{
      mapaAnterior[chaveSaldo] = [
        valorSaldoAnterior: 0 - valor,
        contaId: contaId,
        contaBanco: contaBanco,
        contaAgencia: contaAgencia,
        contaNumero: contaNumero,
        contaDescricao: contaDescricao
      ]
    }
  }
  
  //Conta destino
  contrapartida = "$contaBanco $contaAgencia $contaNumero";
  tipoMovimento = "E";
  contaDescricao= tra.contaBancariaDestino.descricao;
  contaId= tra.contaBancariaDestino.id;
  chaveSaldo = [
    contaAnterior: contaId
  ];
  se(dataMovimentacao.formatar("yyyy-MM-dd") >= data_ini){
    se(contaId in (p_contas) && mapaAnterior[chaveSaldo]){
      //Caso as contas que foram escolihdas no parametro tenham sido movimentadas, é exibida no relatório
      mapaAnterior[chaveSaldo] << [
        visivel: true
      ];
    }
    listaMovimentos << [
      contaId: destinoId,
      contaBanco: destinoBanco,
      contaAgencia: destinoAgencia,
      contaNumero: destinoConta,
      contaDescricao: contaDescricao,
      dataMovimentacao: dataMovimentacao,
      historico: historico,
      contrapartida: contrapartida,
      entrada: valor,
      saida: 0.0,
      tipoMovimento: tipoMovimento
    ];
  }senao{
    //Atualiza o saldo atual com base nos valores
    se (mapaAnterior[chaveSaldo]){
      mapaAnterior[chaveSaldo].valorSaldoAnterior += valor;
    }senao{
      mapaAnterior[chaveSaldo] = [
        valorSaldoAnterior: valor,
        contaId: contaId,
        contaBanco: contaBanco,
        contaAgencia: contaAgencia,
        contaNumero: contaNumero,
        contaDescricao: contaDescricao
      ];
    }
  }
}
imprimir "TRANSFERENCIAS OK"

//Inserir os saldos das contas
mapaAnterior.each{ k , v ->
  contaId = k.contaAnterior;
  se(p_contas == nulo || (p_contas != nulo && ""+contaId in contas)){//Caso a conta não esteja no parâmetro, não a insere na fonte
    historico = "SALDO ANTERIOR";
    
    fonte.inserirLinha([
      contaId: contaId,
      contaBanco: v.contaBanco,
      contaAgencia: v.contaAgencia,
      contaNumero: v.contaNumero,
      contaDescricao: v.contaDescricao,
      dataMovimentacao: dataSaldoAnterior,
      historico: historico,
      contrapartida: "",
      entrada: v.valorSaldoAnterior,
      saida: 0.0,
      saldoAnterior: v.valorSaldoAnterior,
      dataSaldo: dataSaldoAnterior,
      tipoMovimento: "+"
    ]); 
  }
}
percorrer(listaMovimentos){ mov ->
  contaId = mov.contaId;
  se(p_contas != nulo && !(""+contaId in contas)){//Caso a conta não esteja no parâmetro, não a insere na fonte
    continuar();
  }
  //Identifica o saldo anterior
  chaveSaldo = [
    contaAnterior: contaId
  ];
  saldoAnterior = mapaAnterior[chaveSaldo]?.valorSaldoAnterior?:0.0;
  
  //Insere os dados na fonte
  fonte.inserirLinha([
    contaId: contaId,
    contaBanco: mov.contaBanco,
    contaAgencia: mov.contaAgencia,
    contaNumero: mov.contaNumero,
    contaDescricao: mov.contaDescricao,
    dataMovimentacao: mov.dataMovimentacao,
    historico: mov.historico,
    contrapartida: mov.contrapartida,
    entrada: mov.entrada,
    saida: mov.saida,
    saldoAnterior: saldoAnterior,
    dataSaldo: dataSaldoAnterior,
    tipoMovimento: mov.tipoMovimento
  ]); 
}

retornar fonte;
/*** Atualizado por Gabriel Teixeira - SIGEIN - 09/06/2022 ***/

//Importar Componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();


//MONTANDO O ESQUEMA DA FONTE DINAMICA
esquema = [
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  credorNome: Esquema.caracter,
  credorCpfCnpj: Esquema.caracter,
  classificacao: Esquema.caracter,
  recursoNumero: Esquema.caracter,
  recursoDescricao: Esquema.caracter,
  inicial: Esquema.numero,
  dataDocumento: Esquema.data,
  tipoDocumento: Esquema.caracter,
  tipoMovimento: Esquema.caracter,
  numeroDocumento: Esquema.caracter,
  valorMovimento: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema); 

/*Parametros do Relatório*/
entidade = parametros.entidade?.selecionado?.valor?:nulo;
dataIni = (parametros.dataIni.valor);
dataFim = (parametros.dataFim.valor);
dataFimFormatado = (parametros.dataFim.valor).formatar("yyyy-MM-dd");
assinatura = parametros.assinatura?.valor?:nulo;
retencoes = parametros.retencoes?.selecionados?.valor?:nulo;
dataIniAux = dataIni.formatar("yyyy-MM-dd");
demonstrarOrcamentarias = parametros.demonstrarOrcamentarias?.selecionado?.valor?:nulo;

exercicioIni = parametros.dataIni.valor.ano;
dataPrimeiroDiaAno = Datas.data(exercicioIni, 1, 1).formatar('yyyy-MM-dd');

mostraLog = parametros.mostraLog?.valor?:nulo; // @mostraLog: Passar true mostrar os logs para debug.

/* Carrega o componente de formatação */
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioIni);
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
  mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

//Variáveis
se(retencoes){
  retencoes = ("" + retencoes).expressao(~/[\[\]]/).substituirPor("");
}
mapaLiquidacao = [:];
mapaAnlLiquidacao = [:];
mapaAnlDespesaExtra = [:];
mapaSaldos = [:];
listaRecursos = [];

se(mostraLog=='S'){
  imprimir "Parametros de emissao:"
  imprimir "exercicio: $exercicioIni | periodo: $dataIni até $dataFimFormatado | entidade: $entidade | assinatura: $assinatura"
}

//Saldos iniciais
criterioSaldosIniciais = "saldoInicialExtra.data >= $dataPrimeiroDiaAno and saldoInicialExtra.data <= $dataIniAux and saldoInicialExtra.retencao.tipo = 'EXTRAORCAMENTARIA'"
se(entidade){
  criterioSaldosIniciais += " and recursoVinculo.entidade.id = $entidade"
}
se(retencoes){
  criterioSaldosIniciais += " and saldoInicialExtra.retencao.id in ($retencoes)"
}
se(mostraLog=='S'){
  imprimir "criterioSaldosIniciais -> $criterioSaldosIniciais";
}
fonteSaldosIniciais = Dados.contabilidade.v1.recursosSaldosIniciaisExtras;
dadosSaldosIniciais = fonteSaldosIniciais.busca(criterio: criterioSaldosIniciais, campos: "recursoVinculo(tipoPositivoNegativo, entidade(id,nome), valor, recurso(numero, descricao)), saldoInicialExtra(retencao(pagamentoAntecipado, descricao), tipoClassificacao)")

percorrer (dadosSaldosIniciais) { inicial ->
  se(inicial.saldoInicialExtra.retencao.pagamentoAntecipado==true){
    continuar();
  }
  se(inicial.saldoInicialExtra.tipoClassificacao=='RETENCAO_EXTRA'){
    chaveInicial = [
      entidadeId: inicial.recursoVinculo.entidade.id,
      classificacao: inicial.saldoInicialExtra.retencao.descricao,
      recursoNumero: inicial.recursoVinculo.recurso.numero
    ];
    
    tipoSaldo = inicial.recursoVinculo.tipoPositivoNegativo;
    se(tipoSaldo=='POSITIVO'){
      saldo = inicial.recursoVinculo.valor
    }senao{
      saldo = inicial.recursoVinculo.valor*-1;
    }
    
    se(mapaSaldos[chaveInicial]){
      mapaSaldos[chaveInicial].saldo += saldo
    }senao{
      mapaSaldos[chaveInicial] = [
        saldo: saldo,
        recursoDescricao: inicial.recursoVinculo.recurso.descricao,
        entidadeNome: inicial.recursoVinculo.entidade.nome
      ];
    }
  }
}

//Retencao da liquidacao/inscricao
criteriosLiquidacoes = "liquidacao.data >= $dataPrimeiroDiaAno and liquidacao.data <= $dataFimFormatado";
se(entidade){
  criteriosLiquidacoes += " and liquidacao.entidade.id = $entidade";
}
se(demonstrarOrcamentarias=="N"){
  criteriosLiquidacoes += " and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA'";
}
se(retencoes){
  criteriosLiquidacoes += " and retencaoVinculo.retencaoExercicio.retencao.id in ($retencoes)";
}
se(mostraLog=='S'){
  imprimir "criteriosLiquidacoes -> $criteriosLiquidacoes";
}
fonteLiquidacoes = Dados.contabilidade.v1.retencoes.liquidacoes;
dadosLiquidacoes = fonteLiquidacoes.busca(criterio: criteriosLiquidacoes, campos: "retencaoVinculo.credor.tipo, id, liquidacao(numeroCadastro(numero), empenho(credor(tipo, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)), nome)), exercicio(ano), data, id, entidade(id, nome)), retencaoVinculo(credor(tipo,credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)), nome), id, valor, retencaoExercicio(retencao(descricao, pagamentoAntecipado)))")

percorrer (dadosLiquidacoes) { emp ->  
  se(emp.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado==true){
    continuar()
  }
  chaveLiquidacao = [
    idRetencao: emp.retencaoVinculo.id
  ];
  cpfCNPJ = "";
  tipo = emp.liquidacao?.empenho?.credor?.tipo?:emp.retencaoVinculo?.credor?.tipo?:"OUTROS"
  imprimir "Tipo credor liquidacao: $tipo"
  se(tipo == "FISICA"){
    cpfCNPJ = emp.liquidacao?.empenho?.credor?.credorFisica?.pessoaFisica?.cpf?:emp.retencaoVinculo?.credor?.credorFisica?.pessoaFisica?.cpf?:"";
    tipo = "CPF";
  }
  se(tipo == "JURIDICA"){
    cpfCNPJ = emp.liquidacao.empenho.credor?.credorJuridica?.pessoaJuridica?.cnpj?:emp.retencaoVinculo?.credor?.credorJuridica?.pessoaJuridica?.cnpj?:"";
    tipo = "CNPJ";
  }
  imprimir "CPF CNPJ: $cpfCNPJ; $emp.liquidacao.empenho.credor.credorFisica.pessoaFisica.cpf; $emp.retencaoVinculo.credor.credorFisica.pessoaFisica.cpf"
  cpfCNPJ = utilitarios.formatacoesUtilitarias(tipo,cpfCNPJ)
  mapaLiquidacao[chaveLiquidacao] = [
    data: emp.liquidacao.data,
    numero: emp.liquidacao.numeroCadastro.numero+"/"+emp.liquidacao.exercicio.ano,
    credorNome: emp.retencaoVinculo?.credor?.nome?:emp.liquidacao.empenho.credor.nome,
    cpfCNPJ: cpfCNPJ
  ];
}
//Anulações de liquidações
criterioAnlLiqui = "anulacao.data >= $dataPrimeiroDiaAno and anulacao.data <= $dataFimFormatado"
se(entidade){
  criterioAnlLiqui += " and anulacao.entidade.id = $entidade"
}
se(demonstrarOrcamentarias=="N"){
  criterioAnlLiqui += " and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA'";
}
se(retencoes){
  criterioAnlLiqui += " and retencaoVinculo.retencaoExercicio.retencao.id in ($retencoes)"
}
se(mostraLog=='S'){
  imprimir "criterioAnlLiqui -> $criterioAnlLiqui";
}

fonteAnlLiqui = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;
dadosAnlLiqui = fonteAnlLiqui.busca(criterio: criterioAnlLiqui,campos: "retencaoVinculo(id,retencaoExercicio.retencao.pagamentoAntecipado, credor(nome), vinculoOrigem(credor(nome))), anulacao(anulacao(data, exercicio(ano)), numeroCadastro(numero))")

percorrer (dadosAnlLiqui) { anlLiqui ->
  se(anlLiqui.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado==true){
    continuar();
  }
  chaveLiquidacao = [
    idRetencao: anlLiqui.retencaoVinculo.id
  ];
  mapaAnlLiquidacao[chaveLiquidacao] = [
    data: anlLiqui.anulacao.anulacao.data,
    numero: anlLiqui.anulacao.numeroCadastro.numero+"/"+anlLiqui.anulacao.anulacao.exercicio.ano
  ];
}

// Recursos
criterioRecursos = "retencaoVinculo.retencaoExercicio.exercicio.ano = $exercicioIni";
se(entidade){
  criterioRecursos += " and retencaoVinculo.entidade.id = $entidade";
}
se(demonstrarOrcamentarias=="N"){
  criterioRecursos += " and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA'";
}
se(mostraLog=='S'){
  imprimir "criterioRecursos -> $criterioRecursos";
}


fonteRecursos = Dados.contabilidade.v1.recursos.retencoesVinculos;
dadosRecursos = fonteRecursos.busca(criterio: criterioRecursos, campos: "recursoVinculo(id, valor, recurso(numero, descricao)), retencaoVinculo(entidade(id,nome), id,credor(tipo, nome, nomeFantasia, id, credorFisica(pessoaFisica(cpf)),  credorJuridica(pessoaJuridica(cnpj))), retencaoExercicio(retencao(tipo, descricao, pagamentoAntecipado)))")

percorrer (dadosRecursos) { retRec ->
  
  tipoRetencao = retRec.retencaoVinculo.retencaoExercicio.retencao.tipo;
  
  se(retRec.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado==true){
    continuar()
  }
  chaveRetencao = [//Chave para comparar com a liquidacao
    idRetencao: retRec.retencaoVinculo.id
  ];
  chaveSaldo = [
    entidadeId: retRec.retencaoVinculo.entidade.id,
    classificacao: retRec.retencaoVinculo.retencaoExercicio.retencao.descricao,
    recursoNumero: retRec.recursoVinculo.recurso.numero
  ];
  se(mapaLiquidacao[chaveRetencao]){//Verifica se a liquidacao existe
    se(mapaLiquidacao[chaveRetencao].data<dataIni && tipoRetencao=='EXTRAORCAMENTARIA'){//Soma ao saldo se anterior ao parametro(e extraorcamentaria)
      se(mapaSaldos[chaveSaldo]){
        mapaSaldos[chaveSaldo].saldo += retRec.recursoVinculo.valor
      }senao{
        mapaSaldos[chaveSaldo] = [
          saldo: retRec.recursoVinculo.valor,
          recursoDescricao: retRec.recursoVinculo.recurso.descricao,
          entidadeNome: retRec.retencaoVinculo.entidade.nome
        ];
      }
    }senao{
      tipo = "OUTROS";
      campo = "";
      switch(retRec.retencaoVinculo.credor.tipo){
        case "FISICA": 		tipo = "CPF"; campo = retRec.retencaoVinculo.credor.credorFisica.pessoaFisica.cpf; break;
        case "JURIDICA": 	tipo = "CNPJ"; campo = retRec.retencaoVinculo.credor.credorJuridica.pessoaJuridica.cnpj; break;
      }
      imprimir "Retencao extra: $tipo, campo: $campo"
      credorCpfCNPJ =utilitarios.formatacoesUtilitarias(tipo,campo)
      
      listaRecursos << [
        entidadeId: retRec.retencaoVinculo.entidade.id,
        entidadeNome: retRec.retencaoVinculo.entidade.nome,
        credorNome: mapaLiquidacao[chaveRetencao]?.credorNome?:retRec.retencaoVinculo.credor.nome,
        credorCpfCnpj: mapaLiquidacao[chaveRetencao]?.cpfCNPJ?:credorCpfCNPJ,
        classificacao: retRec.retencaoVinculo.retencaoExercicio.retencao.descricao,
        recursoNumero: retRec.recursoVinculo.recurso.numero,
        recursoDescricao: retRec.recursoVinculo.recurso.descricao,
        dataDocumento: mapaLiquidacao[chaveRetencao].data,
        tipoDocumento: 'Retenção ' + tipoRetencao.capitaliza,
        tipoMovimento: tipoRetencao=='EXTRAORCAMENTARIA'?'+':'O',
        numeroDocumento: mapaLiquidacao[chaveRetencao].numero,
        valorMovimento: retRec.recursoVinculo.valor
      ];
    }
  }
  se(mapaAnlLiquidacao[chaveRetencao]){//Verifica se a liquidacao existe
    se(mapaAnlLiquidacao[chaveRetencao].data<dataIni && tipoRetencao=='EXTRAORCAMENTARIA'){//Soma ao saldo se anterior ao parametro(e extraorcamentaria)
      se(mapaSaldos[chaveSaldo]){
        mapaSaldos[chaveSaldo].saldo -= retRec.recursoVinculo.valor
      }senao{
        mapaSaldos[chaveSaldo] = [
          saldo: retRec.recursoVinculo.valor * -1,
          recursoDescricao: retRec.recursoVinculo.recurso.descricao,
          entidadeNome: retRec.retencaoVinculo.entidade.nome
        ];
      }
    }senao{
      tipo = "OUTROS";
      campo = "";
      switch(retRec.retencaoVinculo.credor.tipo){
        case "FISICA": 		tipo = "CPF"; campo = retRec.retencaoVinculo.credor.credorFisica.pessoaFisica.cpf; break;
        case "JURIDICA": 	tipo = "CNPJ"; campo = retRec.retencaoVinculo.credor.credorJuridica.pessoaJuridica.cnpj; break;
      }
      
      credorCpfCNPJ =utilitarios.formatacoesUtilitarias(tipo,campo)
      
      listaRecursos << [
        entidadeId: retRec.retencaoVinculo.entidade.id,
        entidadeNome: retRec.retencaoVinculo.entidade.nome,
        credorNome: retRec.retencaoVinculo.credor.nome,
        credorCpfCnpj: credorCpfCNPJ,
        classificacao: retRec.retencaoVinculo.retencaoExercicio.retencao.descricao,
        recursoNumero: retRec.recursoVinculo.recurso.numero,
        recursoDescricao: retRec.recursoVinculo.recurso.descricao,
        dataDocumento: mapaAnlLiquidacao[chaveRetencao].data,
        tipoDocumento: 'Anulação de Retenção ' + tipoRetencao.capitaliza,
        tipoMovimento: tipoRetencao=='EXTRAORCAMENTARIA'?'-':'O',
        numeroDocumento: mapaAnlLiquidacao[chaveRetencao].numero,
        valorMovimento: retRec.recursoVinculo.valor
      ];
    }
  }
}

//Anulação da Despesa Extra
criterioAnlDespEx = "anulacao.entidade.id = $entidade and anulacao.data >= $dataPrimeiroDiaAno and anulacao.data <= $dataFimFormatado"
se(mostraLog=='S'){
  imprimir "criterioAnlDespEx -> $criterioAnlDespEx";
}
fonteAnlDespEx = Dados.contabilidade.v1.anulacoes.despesasExtras;
dadosAnlDespEx = fonteAnlDespEx.busca(criterio: criterioAnlDespEx, campos: "numeroCadastro.numero, anulacao(exercicio.ano, data), despesaExtra(id,credor(nome, nomeFantasia, id))")

percorrer (dadosAnlDespEx) { anlDespExt ->
  chaveAnlDespesaExtra = [
    idDespesaExtra: anlDespExt.despesaExtra.id
  ];
  mapaAnlDespesaExtra[chaveAnlDespesaExtra] = [
    data: anlDespExt.anulacao.data,
    numero: anlDespExt.numeroCadastro.numero+"/"+anlDespExt.anulacao.exercicio.ano
  ];
}
//Despesa extra/baixa
criterioDespesasExtras = "classificacaoDespesaExtra.despesaExtra.baixa.data >= $dataPrimeiroDiaAno and classificacaoDespesaExtra.despesaExtra.baixa.data <= $dataFimFormatado"
se(entidade){
  criterioDespesasExtras += " and recursoVinculo.entidade.id = $entidade"
}
se(mostraLog=='S'){
  imprimir "criterioDespesasExtras -> $criterioDespesasExtras";
}


fonteDespesasExtras = Dados.contabilidade.v1.recursos.classificacoesDespesasExtras;
dadosDespesasExtras = fonteDespesasExtras.busca(criterio: criterioDespesasExtras,campos: "recursoVinculo(entidade(id,nome), valor, recurso(numero, descricao)), classificacaoDespesaExtra(tipo, despesaExtra(id, data, exercicio.ano, numeroCadastro.numero, baixa(data),credor(tipo, nome, nomeFantasia, id, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)))), retencao(tipo, id, descricao, pagamentoAntecipado))")

percorrer (dadosDespesasExtras) { desp ->
 
  se(desp.classificacaoDespesaExtra.retencao.tipo!='EXTRAORCAMENTARIA'){
    continuar();
  }
  se(desp.classificacaoDespesaExtra.retencao.pagamentoAntecipado==true){
    continuar()
  }
  se(desp.classificacaoDespesaExtra.tipo!='RETENCAO_EXTRA'){
    continuar();
  }
  se(retencoes){
    se(!(desp.classificacaoDespesaExtra.retencao.id in retencoes)){
      continuar();
    }
  }
  chaveSaldo = [
    entidadeId: desp.recursoVinculo.entidade.id,
    classificacao: desp.classificacaoDespesaExtra.retencao.descricao,
    recursoNumero: desp.recursoVinculo.recurso.numero
  ];
  se(desp.classificacaoDespesaExtra.despesaExtra.baixa.data<dataIni){//Caso seja anterior à data inicial, adiciona apenas ao saldo inicial
    se(mapaSaldos[chaveSaldo]){
      mapaSaldos[chaveSaldo].saldo -= desp.recursoVinculo.valor
    }senao{
      mapaSaldos[chaveSaldo] = [
        saldo: desp.recursoVinculo.valor * -1,
        entidadeNome: desp.recursoVinculo.entidade.nome,
        recursoDescricao: desp.recursoVinculo.recurso.descricao
      ];
    }
  }senao{
    tipo = "OUTROS";
    campo = "";
    switch(desp.classificacaoDespesaExtra.despesaExtra.credor.tipo){
      case "FISICA": 		tipo = "CPF"; campo = desp.classificacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf; break;
      case "JURIDICA": 		tipo = "CNPJ"; campo = desp.classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj; break;
    }
    
    credorCpfCNPJ =utilitarios.formatacoesUtilitarias(tipo,campo)
    
    listaRecursos << [
      entidadeId: desp.recursoVinculo.entidade.id,
      entidadeNome: desp.recursoVinculo.entidade.nome,
      credorNome: desp.classificacaoDespesaExtra.despesaExtra.credor.nome,
      credorCpfCnpj: credorCpfCNPJ,
      classificacao: desp.classificacaoDespesaExtra.retencao.descricao,
      recursoNumero: desp.recursoVinculo.recurso.numero,
      recursoDescricao: desp.recursoVinculo.recurso.descricao,
      dataDocumento: desp.classificacaoDespesaExtra.despesaExtra.baixa.data,
      tipoDocumento: 'Despesa Extra',
      tipoMovimento: '-',
      numeroDocumento: desp.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero+'/'+desp.classificacaoDespesaExtra.despesaExtra.exercicio.ano,
      valorMovimento: desp.recursoVinculo.valor
    ];
  }
  //Anulação da Despesa Extra
  chaveAnulacaoDesp = [idDespesaExtra: desp.classificacaoDespesaExtra.despesaExtra.id];
  se(mapaAnlDespesaExtra[chaveAnulacaoDesp]){
    se(mapaAnlDespesaExtra[chaveAnulacaoDesp].data<dataIni){//Caso seja anterior à data inicial, adiciona apenas ao saldo inicial
      se(mapaSaldos[chaveSaldo]){
        mapaSaldos[chaveSaldo].saldo += desp.recursoVinculo.valor
      }senao{
        mapaSaldos[chaveSaldo] = [
          saldo: desp.recursoVinculo.valor,
          entidadeNome: desp.recursoVinculo.entidade.nome,
          recursoDescricao: desp.recursoVinculo.recurso.descricao
        ];
      }
    }senao{
      
      tipo = "OUTROS";
      campo = "";
      switch(desp.classificacaoDespesaExtra.despesaExtra.credor.tipo){
        case "FISICA": 			tipo = "CPF"; campo = desp.classificacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf; break;
        case "JURIDICA": 		tipo = "CNPJ"; campo = desp.classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj; break;
      }
      
      credorCpfCNPJ =utilitarios.formatacoesUtilitarias(tipo,campo)
      
      listaRecursos << [
        entidadeId: desp.recursoVinculo.entidade.id,
        entidadeNome: desp.recursoVinculo.entidade.nome,
        credorNome: desp.classificacaoDespesaExtra.despesaExtra.credor.nome,
		credorCpfCnpj: credorCpfCNPJ,
        classificacao: desp.classificacaoDespesaExtra.retencao.descricao,
        recursoNumero: desp.recursoVinculo.recurso.numero,
        recursoDescricao: desp.recursoVinculo.recurso.descricao,
        dataDocumento: mapaAnlDespesaExtra[chaveAnulacaoDesp].data,
        tipoDocumento: 'Anulação de Despesa Extra',
        tipoMovimento: '+',
        numeroDocumento: mapaAnlDespesaExtra[chaveAnulacaoDesp].numero,
        valorMovimento: desp.recursoVinculo.valor
      ];
    }
  }
}
//Ajustes de recursos
criterioAjustesRecursos = "data >= $dataPrimeiroDiaAno and data <= $dataFimFormatado and categoria = 'RETENCAO'";
se(entidade){
  criterioAjustesRecursos += " and entidade.id = $entidade"
}
se(retencoes){
  criterioAjustesRecursos += " and retencaoExercicio.retencao.id in ($retencoes)"
}
se(mostraLog=='S'){
  imprimir "criterioAjustesRecursos -> $criterioAjustesRecursos";
}
fonteAjustesRecursos = Dados.contabilidade.v1.ajustesRecursos;
dadosAjustesRecursos = fonteAjustesRecursos.busca(criterio: criterioAjustesRecursos,campos: "entidade(id, nome), recursoOrigem(numero, descricao), recursoDestino(numero, descricao), retencaoExercicio(retencao(tipo, pagamentoAntecipado, descricao)), data, valor")

percorrer (dadosAjustesRecursos) { ajust ->
  se(ajust.retencaoExercicio.retencao.tipo!='EXTRAORCAMENTARIA'){
    continuar();
  }
  se(ajust.retencaoExercicio.retencao.pagamentoAntecipado==true){
    continuar();
  }
  //Recurso de Origem
  chaveSaldo = [
    entidadeId: ajust.entidade.id,
    classificacao: ajust.retencaoExercicio.retencao.descricao,
    recursoNumero: ajust.recursoOrigem.numero
  ];
  se(ajust.data<dataIni){//Caso seja anterior à data inicial, adiciona apenas ao saldo inicial
    se(mapaSaldos[chaveSaldo]){
      mapaSaldos[chaveSaldo].saldo -= ajust.valor
    }senao{
      mapaSaldos[chaveSaldo] = [
        saldo: ajust.valor * -1,
        entidadeNome: ajust.entidade.nome,
        recursoDescricao: ajust.recursoOrigem.descricao
      ];
    }
  }senao{
    listaRecursos << [
      entidadeId: ajust.entidade.id,
      entidadeNome: ajust.entidade.nome,
      classificacao: ajust.retencaoExercicio.retencao.descricao,
      recursoNumero: ajust.recursoOrigem.numero,
      recursoDescricao: ajust.recursoOrigem.descricao,
      dataDocumento: ajust.data,
      tipoDocumento: 'Ajuste de Recurso',
      tipoMovimento: '-',
      numeroDocumento: '',
      valorMovimento: ajust.valor
    ];
  }
  //Recurso de Destino
  chaveSaldo = [
    entidadeId: ajust.entidade.id,
    classificacao: ajust.retencaoExercicio.retencao.descricao,
    recursoNumero: ajust.recursoDestino.numero
  ];
  se(ajust.data<dataIni){//Caso seja anterior à data inicial, adiciona apenas ao saldo inicial
    se(mapaSaldos[chaveSaldo]){
      mapaSaldos[chaveSaldo].saldo += ajust.valor
    }senao{
      mapaSaldos[chaveSaldo] = [
        saldo: ajust.valor,
        entidadeNome: ajust.entidade.nome,
        recursoDescricao: ajust.recursoOrigem.descricao
      ];
    }
  }senao{
    listaRecursos << [
      entidadeId: ajust.entidade.id,
      entidadeNome: ajust.entidade.nome,
      classificacao: ajust.retencaoExercicio.retencao.descricao,
      recursoNumero: ajust.recursoDestino.numero,
      recursoDescricao: ajust.recursoDestino.descricao,
      dataDocumento: ajust.data,
      tipoDocumento: 'Ajuste de Recurso',
      tipoMovimento: '+',
      numeroDocumento: '',
      valorMovimento: ajust.valor
    ];
  }
}

se(mostraLog=='S'){
  imprimir "mapaSaldos -> $mapaSaldos";
  imprimir "listaRecursos -> $listaRecursos";
}

mapaSaldos.each{ k,v ->//Insere uma linha vazia com os saldos para garantir que ao menos o saldo apareça no mes
  fonte.inserirLinha([
    entidadeId: k.entidadeId,
    entidadeNome: v.entidadeNome,
    classificacao: k.classificacao,
    recursoNumero: utilitarios.formatarCampo(mascaraRecurso,(""+k.recursoNumero)),
    recursoDescricao: v.recursoDescricao,
    inicial: v.saldo,
    valorMovimento: v.saldo,
    tipoMovimento: 'S'
  ]);
}

//Insere na fonte
percorrer(listaRecursos){ list ->
  
  chaveSaldo = [
    entidadeId: list.entidadeId,
    classificacao: list.classificacao,
    recursoNumero: list.recursoNumero
  ];
  fonte.inserirLinha([
    entidadeId: list.entidadeId,
    entidadeNome: list.entidadeNome,
    credorNome:  list.credorNome,
    credorCpfCnpj: list.credorCpfCnpj,
    classificacao: list.classificacao,
    recursoNumero: utilitarios.formatarCampo(mascaraRecurso,(""+list.recursoNumero)),
    recursoDescricao: list.recursoDescricao,
    inicial: mapaSaldos[chaveSaldo]?.saldo?:0,
    dataDocumento: list.dataDocumento,
    tipoDocumento: list.tipoDocumento,
    tipoMovimento: list.tipoMovimento,
    numeroDocumento: list.numeroDocumento,
    valorMovimento: list.valorMovimento
  ]);
}
retornar fonte;
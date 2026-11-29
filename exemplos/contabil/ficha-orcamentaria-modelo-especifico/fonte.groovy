//desenvolvido por @wesleypereira
//compartilhado em 25/11/2020

utilitarios = Scripts.utilitarios_contabil_cloud.importar();
esquema = [
  despesaRecurso: Esquema.caracter,
  idDespesa: Esquema.caracter,
  numeroOrgao: Esquema.caracter,
  descricaoOrgao: Esquema.caracter,
  numeroUnidade: Esquema.caracter,
  descricaoUnidade: Esquema.caracter,
  numeroFuncao: Esquema.caracter,
  descricaoFuncao: Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  descricaoSubfuncao: Esquema.caracter,
  numeroPrograma: Esquema.caracter,
  descricaoPrograma: Esquema.caracter,
  numeroNatureza: Esquema.caracter,
  descricaoNatureza: Esquema.caracter,
  numeroRecurso: Esquema.caracter,
  descricaoRecurso: Esquema.caracter,
  numeroAcao: Esquema.caracter,
  descricaoAcao: Esquema.caracter,
  numeroDespesa: Esquema.numero,
  dotacaoInicial: Esquema.numero,
  idRecurso: Esquema.caracter,
  data: Esquema.data,
  tipoDocumento: Esquema.caracter,
  numeroDoc: Esquema.caracter,
  valor: Esquema.numero,
  credor: Esquema.caracter,
  valorDesbloqueio: Esquema.numero,
  valorBloqueio: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema);

/*PARAMETROS*/
p_entidade = parametros.p_entidade.selecionado.valor;
dataIni  = parametros.dataIni.valor;
dataFim = parametros.dataFim.valor;
p_despesa = parametros.p_despesa.valor?:nulo;
p_funcao = parametros.p_funcao.selecionados?.valor?:nulo;
p_subfuncao = parametros.p_subfuncao.selecionados?.valor?:nulo;
p_natureza = parametros.p_natureza.selecionados?.valor?:nulo;
p_programa = parametros.p_programa.selecionados?.valor?:nulo;
p_acao = parametros.p_acao.selecionados?.valor?:nulo;
p_recurso = parametros.p_recurso.selecionados?.valor?:nulo;
se(p_despesa!=nulo){p_despesa = ("" + p_despesa).expressao(~/[\[\]]/).substituirPor("");}
se(p_funcao!=nulo){p_funcao = ("" + p_funcao).expressao(~/[\[\]]/).substituirPor("");}
se(p_subfuncao!=nulo){p_subfuncao = ("" + p_subfuncao).expressao(~/[\[\]]/).substituirPor("");}
se(p_natureza!=nulo){p_natureza = ("" + p_natureza).expressao(~/[\[\]]/).substituirPor("");}
se(p_programa!=nulo){p_programa = ("" + p_programa).expressao(~/[\[\]]/).substituirPor("");}
se(p_acao!=nulo){p_acao = ("" + p_acao).expressao(~/[\[\]]/).substituirPor("");}
se(p_recurso!=nulo){p_recurso = ("" + p_recurso).expressao(~/[\[\]]/).substituirPor("");}
imprimir "despesa " + p_despesa
//Formatações de data
dataMenor = Datas.data(dataIni.ano,1,1).formatar("yyyy-MM-dd");
p_exercicio = dataIni.ano;
dataIni  = dataIni.format("yyyy-MM-dd");
dataFim = dataFim.format("yyyy-MM-dd");

//Utilitários
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"}
idRecursoM = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}
idNatureza = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"}
idFuncional = configuracoesOrcamentarias.find{item -> item.configuracao == "FUNCIONAL"}
mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso = utilitarios.formatacaoMascara(idRecursoM);
mascaraNatureza = utilitarios.formatacaoMascara(idNatureza);
mascaraFuncional = utilitarios.formatacaoMascara(idFuncional);

//Variáveis
mapaDespesa = [:];

//Busca das despesas
criteriosDespesas = "entidade.id = $p_entidade and parametroOrcamentario.exercicio.ano = $p_exercicio";
se(p_despesa){ criteriosDespesas+= " and numero in ($p_despesa)"}
se(p_funcao){ criteriosDespesas+= " and funcao.id in ($p_funcao)"}
se(p_subfuncao){ criteriosDespesas+= " and subfuncao.id in ($p_subfuncao)"}
se(p_programa){ criteriosDespesas+= " and programa.id in ($p_programa)"}
se(p_acao){ criteriosDespesas+= " and acao.id in ($p_acao)"}
se(p_natureza) {
  natureza = p_natureza.dividir(~/,/);
  criteriosDespesas += " and (";
  percorrer(natureza) {
    se(indice == 0){
      criteriosDespesas += "natureza.numero like '$item%'"; 
    } senao {
      criteriosDespesas +=" or natureza.numero like '$item%'"; 
    }    
  }
  criteriosDespesas += ")";
}

//imprimir "Critérios despesas: \n •$criteriosDespesas"
camposDespesas = "id, numero, organograma(numero, descricao, organogramaPai(numero, descricao)), funcao(numero, descricao), subfuncao(numero, descricao), natureza(numero, descricao), acao(numero, descricao), programa(numero, descricao)"
fonteDespesaOrcamentaria = Dados.contabilidade.v1.despesaOrcamentaria;
dadosDespesaOrcamentaria = fonteDespesaOrcamentaria.busca(campos: camposDespesas, criterio: criteriosDespesas)

percorrer (dadosDespesaOrcamentaria) { d ->
  idDespesa = d.id;
  
  //Percorrer a fonte de movimentação para encontrar o saldo e o recurso
  criterioSaldoDespesa = "exercicio.ano = $p_exercicio and entidade.id = $p_entidade and dataMovimentacao >= $dataMenor and despesa.id = $idDespesa";
  se(p_recurso!=nulo){
    criterioSaldoDespesa += " and recursoDespesa.id in ($p_recurso)"
  }
  //imprimir "Critérios saldos das despesas: \n •$criterioSaldoDespesa"
  camposSaldoDespesa = "despesa.id, dataMovimentacao, valorOrcado, valorBloqueado, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorDesbloqueado, valorCreditoAlteracaoOrcamentaria, valorOrigemAlteracaoOrcamentaria,recursoDespesa(id, numero, descricao)"
  
  fonteSaldoDespesa = Dados.contabilidade.v1.movimentacaoContabilDespesa;
  dadosSaldoDespesa = fonteSaldoDespesa.busca(criterio: criterioSaldoDespesa,campos: camposSaldoDespesa, ordenacao: "dataMovimentacao asc");
  
  percorrer (dadosSaldoDespesa) { i ->
    idRecurso = i.recursoDespesa.id;
    
    chave = [
      idDespesa: idDespesa,
      idRecurso: idRecurso
    ];
    
    //Adicionar apenas o primeiro valor encontrado
    se(!mapaDespesa[chave]){  
      mapaDespesa[chave] = [
        despesaRecurso: d.numero+"-"+utilitarios.formatarCampo(mascaraRecurso, (""+i.recursoDespesa.numero)),
        numeroDespesa: d.numero,
        numeroOrgao: utilitarios.formatarCampo(mascaraOrganograma, (""+d.organograma.organogramaPai.numero)),
        descricaoOrgao: d.organograma.descricao,
        numeroUnidade: utilitarios.formatarCampo(mascaraOrganograma, (""+d.organograma.numero)),
        descricaoUnidade: d.organograma.organogramaPai.descricao,
        numeroFuncao: d.funcao.numero,
        descricaoFuncao: d.funcao.descricao,
        numeroSubfuncao: d.subfuncao.numero,
        descricaoSubfuncao: d.subfuncao.descricao,
        numeroPrograma: d.programa.numero,
        descricaoPrograma: d.programa.descricao,
        numeroNatureza: utilitarios.formatarCampo(mascaraNatureza, (""+d.natureza.numero)),
        descricaoNatureza: d.natureza.descricao,
        numeroAcao: d.acao.numero,
        descricaoAcao: d.acao.descricao,
        dotacaoInicial :  i.valorOrcado?:0,
        numeroRecurso: utilitarios.formatarCampo(mascaraRecurso, (""+i.recursoDespesa.numero)),
        descricaoRecurso: i.recursoDespesa.descricao,
        valorDesbloqueio: i.valorDesbloqueado,
        valorBloqueio: i.valorBloqueado
      ]
    }
  }
}

mapaDespesa.each{ k, v ->
 // imprimir "$k - $v";
  idDespesa = k.idDespesa;
  idRecurso = k.idRecurso;
  dotacaoInicial = v.dotacaoInicial;
  listaMovimentos = [];
  
  /* Propostas orcamentarias*/
  mapaProposta = [:];
  listaPropostas = "0";
  criteriosPropostas="creditoOrcamentario.exercicio.ano = $p_exercicio and creditoOrcamentario.dataSancao >= $dataMenor and creditoOrcamentario.dataSancao <= $dataFim"// and creditoOrcamentario.despesa.id = $idDespesa
 // imprimir "Critérios propostas orçamentárias: \n •$criteriosPropostas"
  propostaDados = Dados.contabilidade.v1.creditoPropostaOrcamentaria.busca(campos: "creditoOrcamentario.id, propostaOrcamentaria(atoAbertura(numero, dataSancao))",criterio: criteriosPropostas)
  percorrer(propostaDados){ prop ->
  listaPropostas += ", $prop.creditoOrcamentario.id";
    chaveCredito = [
      idCredito: prop.creditoOrcamentario.id
    ];
    mapaProposta[chaveCredito] = [
      numeroDoc: prop.propostaOrcamentaria.atoAbertura.numero +"/" + Datas.ano(prop.propostaOrcamentaria.atoAbertura.dataSancao)
    ];
  }
  
  /*ADICAO ORCAMENTARIA*/
  criteriosAdicao= "creditoOrcamentario.exercicio.ano = $p_exercicio and creditoOrcamentario.despesa.id = $idDespesa and recursoVinculo.recurso.id = $idRecurso";
//  imprimir "Critérios adições orçamentárias: \n •$criteriosAdicao"
  fonteCreditosOrcamentarios = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
  recursosCreditosOrcamentarios = fonteCreditosOrcamentarios.busca(campos: "creditoOrcamentario(id, valor, situacao, dataSancao, despesa(numero)),recursoVinculo(valor)", criterio: criteriosAdicao);
  percorrer(recursosCreditosOrcamentarios){ alt ->
    idCredito = alt.creditoOrcamentario.id;
    chaveCredito = [idCredito: idCredito];
    se(!mapaProposta[chaveCredito]){
      continuar()
    }
    data= alt.creditoOrcamentario.dataSancao;
    tipoDocumento= "Adição Orçamentária";
    valor= item?.recursoVinculo?.valor?:valor;
    valorCredAdd= item?.creditoOrcamentario.valor;
    
    se(data.formatar("yyyy-MM-dd")<dataIni ){
      dotacaoInicial = dotacaoInicial + valor;
    }senao{
      listaMovimentos << [
        data: data,
        tipoDocumento : tipoDocumento,
        numeroDoc: mapaProposta[chaveCredito].numeroDoc,
        valor: valor,
      //  valorCredAdd: valorCredAdd
      ]
    }
  }
  
  /*REDUCAO ORCAMENTARIA*/
  criteriosReducao="origemCreditoOrcamentarioVinculo.creditoOrcamentario.exercicio.ano = $p_exercicio and origemCreditoOrcamentarioVinculo.despesa.id = $idDespesa and recursoVinculo.recurso.id = $idRecurso";
 // imprimir "Critérios reduções orçamentárias: \n •$criteriosReducao"
  fonteOrigensCreditosOrcamentarios = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
  dadosOrigensCreditosOrcamentarios = fonteOrigensCreditosOrcamentarios.busca(campos: "origemCreditoOrcamentarioVinculo.creditoOrcamentario(id,finalidade,dataSancao,situacao), recursoVinculo(valor, recurso(id))",
                                                                              criterio: criteriosReducao);
  percorrer(dadosOrigensCreditosOrcamentarios){ alt ->
    idOrigem = alt.origemCreditoOrcamentarioVinculo.despesa.id;
    chaveOrigem = [idCredito: alt.origemCreditoOrcamentarioVinculo.creditoOrcamentario.id];
     se(!mapaProposta[chaveOrigem]){
      continuar()
    }
    data= alt.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao;
    tipoDocumento= "Redução Orçamentária";
    valor= alt.recursoVinculo.valor;
    se(data.formatar("yyyy-MM-dd")<dataIni ){
      dotacaoInicial = dotacaoInicial - valor;
    }senao{
      //Caso seja, insere à lista
      listaMovimentos << [
        data: data,
        tipoDocumento : tipoDocumento,
        numeroDoc: mapaProposta[chaveOrigem].numeroDoc,
        valor: valor,
       // valorCredAdd: mapaProposta[chaveCredito].valorCredAdd
      ]
    }
  }
  
  /*EMPENHOS*/
  criterioEmpenhos = "entidade.id = $p_entidade and exercicio.ano = $p_exercicio and despesa.id = $idDespesa and recursoVinculo.recurso.id = $idRecurso and data >= $dataMenor and data <= $dataFim and numeroCadastro.numero > 0";
 // imprimir "Critérios empenhos: \n •$criterioEmpenhos"
  fonteEmpenhos = Dados.contabilidade.v1.empenhos;
  dadosEmpenhos = fonteEmpenhos.busca(criterio: criterioEmpenhos,campos: "data, valor, numeroCadastro(numero), exercicio(ano), credor(nome)");
  
  percorrer (dadosEmpenhos) { EMP ->
    data= EMP.data;
    tipoDocumento= "Empenho";
    numeroDoc= EMP.numeroCadastro.numero + "/" + EMP.exercicio.ano;
    valor= EMP.valor;
    credor= EMP.credor.nome;
    se(data.formatar("yyyy-MM-dd")<dataIni ){
      dotacaoInicial = dotacaoInicial - valor;
    }senao{
      listaMovimentos << [
        data: data,
        tipoDocumento : tipoDocumento,
        numeroDoc: numeroDoc,
        valor: valor,
        credor: credor,
       // valorCredAdd: valorCredAdd
      ]
    }
  }
  
  /*ANULACAO EMPENHOS*/
  criteriosAnlEmp = "empenho.despesa.id = $idDespesa and empenho.exercicio.ano = $p_exercicio and anulacao.entidade.id = $p_entidade and empenho.recursoVinculo.recurso.id = $idRecurso and anulacao.data >= $dataMenor and anulacao.data <= $dataFim"
 // imprimir "Critérios anulações de empenhos: \n •$criteriosAnlEmp"
  fonteALEmpenhos = Dados.contabilidade.v1.anulacoes.empenhos;
  dadosALEmpenhos = fonteALEmpenhos.busca(campos: "empenho(exercicio(ano),numeroCadastro(numero), despesa(id)), id, anulacao(data, valor, motivo)", criterio: criteriosAnlEmp);
  
  percorrer (dadosALEmpenhos) { ANL ->
    data= ANL.anulacao.data;
    tipoDocumento= "Anulação de Empenho";
    numeroDoc= ANL.empenho.numeroCadastro.numero + "/" + ANL.empenho.exercicio.ano;
    valor= ANL.anulacao.valor;
    credor= ANL.empenho.credor.nome;
    se(data.formatar("yyyy-MM-dd")<dataIni ){
      dotacaoInicial = dotacaoInicial + valor;
    }senao{
      listaMovimentos << [
        data: data,
        tipoDocumento : tipoDocumento,
        numeroDoc: numeroDoc,
        valor: valor,
        credor: credor,
       // valorCredAdd: valorCredAdd
      ]
    }
  }
  
  /*BLOQUEIOS DA DESPESA*/
  //and bloqueio.estadoCadastro.estado = 'PRONTO'
  criteriosBloqueios = "bloqueio.despesa.numero = $p_despesa and recursoVinculo.recurso.id = $idRecurso and bloqueio.exercicio.ano = $p_exercicio and bloqueio.entidade.id = $p_entidade and bloqueio.data >= $dataMenor and bloqueio.data <= $dataFim "
  imprimir "Critérios bloqueios de despesa: \n •$criteriosBloqueios"
  fonteBloqueios = Dados.contabilidade.v1.recursos.bloqueios;
  dadosBloqueios = fonteBloqueios.busca(campos: "recursoVinculo.valor, bloqueio(id, data, finalidade, despesa(id,numero),processoAdministrativo.numeroProcesso,exercicio(ano))", criterio: criteriosBloqueios)
  percorrer (dadosBloqueios) { BLO ->
    imprimir "blo " + BLO
    data= BLO.bloqueio.data;
    tipoDocumento= "Bloqueio";
    numeroDoc= BLO.bloqueio.despesa.numero+"/"+BLO.bloqueio.exercicio.ano;
    
    valor= BLO.recursoVinculo.valor;
    imprimir "Valor " +  valor
    imprimir "Recurso vinculo " + BLO.recursoVinculo.valor
    se(data.formatar("yyyy-MM-dd")<dataIni ){
      dotacaoInicial = dotacaoInicial - valor;
    }senao{
      listaMovimentos << [
        data: data,
        tipoDocumento : tipoDocumento,
        numeroDoc: numeroDoc,
        valor: valor,
       // valorBloqueado: valorBloqueado
      ]
    }
  }
  /*DESBLOQUEIO DA DESPESA*/
  // and desbloqueio.estadoCadastro.estado = 'PRONTO'
  criteriosDesbloqueios = "desbloqueio.bloqueio.despesa.numero = $p_despesa and recursoVinculo.recurso.id = $idRecurso and desbloqueio.exercicio.ano = $p_exercicio and desbloqueio.entidade.id = $p_entidade and desbloqueio.data >= $dataMenor and desbloqueio.data <= $dataFim  "
  imprimir "Critérios desbloqueios de despesa: \n •$criteriosDesbloqueios"
  fonteDesbloqueios = Dados.contabilidade.v1.recursos.desbloqueios;
  dadosDesbloqueios = fonteDesbloqueios.busca(campos: "recursoVinculo.valor, desbloqueio(data, finalidade, bloqueio(despesa(id,numero)),exercicio(ano))", criterio: criteriosDesbloqueios)
  percorrer (dadosDesbloqueios) { DBL ->
    imprimir "desbloqueios " + DBL
    data= DBL.desbloqueio.data;
    tipoDocumento= "Desbloqueio";
    numeroDoc= DBL.desbloqueio.bloqueio.despesa.numero+"/"+DBL.desbloqueio.exercicio.ano;
    valor= DBL.recursoVinculo.valor;
    se(data.formatar("yyyy-MM-dd")<dataIni ){
      dotacaoInicial = dotacaoInicial + valor;
    }senao{
      listaMovimentos << [
        data: data,
        tipoDocumento : tipoDocumento,
        numeroDoc: numeroDoc,
        valor: valor,
       // valorDesbloqueado: valorDesbloqueado
      ]
    }
  }
  
  se((""+listaMovimentos).expressao(~/[\[\]]/).substituirPor("")!=""){
    percorrer(listaMovimentos){ lm->
      //imprimir "Despesa: $idDespesa ; $numeroDespesa  ;$numeroOrgao  ; $descricaoOrgao  ; $numeroUnidade  ; $descricaoUnidade  ; $numeroFuncao  ; $descricaoFuncao  ; $numeroSubfuncao  ; $descricaoSubfuncao  ; $numeroPrograma  ; $descricaoPrograma  ; $numeroNatureza  ; $descricaoNatureza ; Recurso: $idRecurso ; $numeroRecurso  ; $descricaoRecurso  ; $numeroAcao  ; $descricaoAcao  ; $dotacaoInicial ; $lm.data ; $lm.tipoDocumento  ; $lm.numeroDoc  ; $lm.valor"
      linha = [
        despesaRecurso		: v.despesaRecurso,
        idDespesa			: idDespesa,
        numeroOrgao			: v.numeroOrgao,
        descricaoOrgao		: v.descricaoOrgao,
        numeroUnidade		: v.numeroUnidade,
        descricaoUnidade	: v.descricaoUnidade,
        numeroFuncao		: v.numeroFuncao,
        descricaoFuncao 	: v.descricaoFuncao,
        numeroSubfuncao		: v.numeroSubfuncao,
        descricaoSubfuncao  : v.descricaoSubfuncao,
        numeroPrograma	    : v.numeroPrograma,
        descricaoPrograma   : v.descricaoPrograma,
        numeroNatureza		: v.numeroNatureza,
        descricaoNatureza	: v.descricaoNatureza,
        numeroRecurso	    : v.numeroRecurso,
        descricaoRecurso	: v.descricaoRecurso,
        numeroAcao		    : v.numeroAcao,
        descricaoAcao		: v.descricaoAcao,
        numeroDespesa		: v.numeroDespesa,
        dotacaoInicial		: dotacaoInicial,
        idRecurso		  	: idRecurso,
        data				: lm.data,
        tipoDocumento		: lm.tipoDocumento,
        numeroDoc			: lm.numeroDoc,
        valor				: lm.valor,
        credor				: lm.credor,
        valorCredAdd		: lm.valorCredAdd,
        valorDesbloqueado	: lm.valorDesbloqueado,
        valorBloqueado		: lm.valorBloqueado
      ]
    // imprimir 'lista movimentos: ' + listaMovimentos
      //imprimir 'linha1: ' + linha
      fonte.inserirLinha(linha)
    }
  }senao{
    linha = [
      despesaRecurso: v.despesaRecurso,
      idDespesa: idDespesa,
      numeroOrgao: v.numeroOrgao,
      descricaoOrgao: v.descricaoOrgao,
      numeroUnidade: v.numeroUnidade,
      descricaoUnidade: v.descricaoUnidade,
      numeroFuncao: v.numeroFuncao,
      descricaoFuncao: v.descricaoFuncao,
      numeroSubfuncao: v.numeroSubfuncao,
      descricaoSubfuncao: v.descricaoSubfuncao,
      numeroPrograma: v.numeroPrograma,
      descricaoPrograma: v.descricaoPrograma,
      numeroNatureza: v.numeroNatureza,
      descricaoNatureza: v.descricaoNatureza,
      numeroRecurso: v.numeroRecurso,
      descricaoRecurso: v.descricaoRecurso,
      numeroAcao: v.numeroAcao,
      descricaoAcao: v.descricaoAcao,
      numeroDespesa: v.numeroDespesa,
      dotacaoInicial: dotacaoInicial,
      idRecurso: idRecurso,
      data: nulo,
      tipoDocumento: "",
      numeroDoc: "",
      valor: 0,
      credor: v.credor,
      valorDesbloqueio: v.valorDesbloqueio,
      valorBloqueio: v.valorBloqueado
    ];
  //  imprimir 'linha2: ' + linha
    fonte.inserirLinha(linha);
  }
}
retornar fonte;
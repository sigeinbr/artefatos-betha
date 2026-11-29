utilitarios = Scripts.utilitarios_contabil_cloud.importar();
esquema = [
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
  valor: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema);
/*PARAMETROS*/
p_entidade = parametros.p_entidade.selecionado.valor;
p_exercicio = parametros.p_exercicio.valor;
p_recurso = parametros.p_recurso.selecionados?.valor?:nulo;
p_despesa = parametros.p_despesa.selecionados?.valor?:nulo;
p_organograma = parametros.p_organograma.selecionados?.valor?:nulo;
p_funcao = parametros.p_funcao.selecionados?.valor?:nulo;
p_subfuncao = parametros.p_subfuncao.selecionados?.valor?:nulo;
p_natureza = parametros.p_natureza.selecionados?.valor?:nulo;
p_programa = parametros.p_programa.selecionados?.valor?:nulo;
p_acao = parametros.p_acao.selecionados?.valor?:nulo;
se(p_recurso!=nulo){p_recurso = ("" + p_recurso).expressao(~/[\[\]]/).substituirPor("");}
se(p_despesa!=nulo){p_despesa = ("" + p_despesa).expressao(~/[\[\]]/).substituirPor("");}
se(p_organograma!=nulo){p_organograma = ("" + p_organograma).expressao(~/[\[\]]/).substituirPor("");}
se(p_funcao!=nulo){p_funcao = ("" + p_funcao).expressao(~/[\[\]]/).substituirPor("");}
se(p_subfuncao!=nulo){p_subfuncao = ("" + p_subfuncao).expressao(~/[\[\]]/).substituirPor("");}
se(p_natureza!=nulo){p_natureza = ("" + p_natureza).expressao(~/[\[\]]/).substituirPor("");}
se(p_programa!=nulo){p_programa = ("" + p_programa).expressao(~/[\[\]]/).substituirPor("");}
se(p_acao!=nulo){p_acao = ("" + p_acao).expressao(~/[\[\]]/).substituirPor("");}

configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
  idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
    idNatureza     = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
      idFuncional         = configuracoesOrcamentarias.find{item -> item.configuracao == "FUNCIONAL"};
        mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
mascaraNatureza     = utilitarios.formatacaoMascara(idNatureza);
mascaraFuncional         = utilitarios.formatacaoMascara(idFuncional);

camposDespesa = "despesa.programa.numero,despesa.programa.descricao,despesa.acao.numero,despesa.acao.descricao,despesa.organograma.numero,despesa.organograma.descricao,despesa.funcao.numero,despesa.funcao.descricao,despesa.subfuncao.numero,despesa.subfuncao.descricao,despesa.natureza.numero,despesa.natureza.descricao,despesa.numero,despesa.id,tipoRegistro,valorPrevisto,valorAlteracao,recurso(id,numero,descricao),entidade(nome,codigoNatureza),despesa.organograma.organogramaPai.numero,despesa.organograma.organogramaPai.descricao";
criteriosDespesa = "entidade.id = $p_entidade and exercicio.ano = $p_exercicio and mes = 1 and tipoRegistro = 'ORCAMENTO'";
if(p_recurso!=nulo){ criteriosDespesa+= " and recurso.id in($p_recurso)"}
if(p_despesa!=nulo){ criteriosDespesa+= " and despesa.numero in($p_despesa)"}
if(p_organograma!=nulo){ criteriosDespesa+= " and despesa.organograma.id in($p_organograma)"}
if(p_funcao!=nulo){ criteriosDespesa+= " and despesa.funcao.id in($p_funcao)"}
if(p_subfuncao!=nulo){ criteriosDespesa+= " and despesa.subfuncao.id in($p_subfuncao)"}
if(p_natureza!=nulo){ criteriosDespesa+= " and despesa.natureza.id in($p_natureza)"}
if(p_programa!=nulo){ criteriosDespesa+= " and despesa.programa.id in($p_programa)"}
if(p_acao!=nulo){ criteriosDespesa+= " and despesa.acao.id in($p_acao)"}

imprimir criteriosDespesa
fonteDespesaOrcamentaria = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
dadosDespesaOrcamentaria = fonteDespesaOrcamentaria.busca(campos: camposDespesa, criterio: criteriosDespesa, ordenacao: "despesa.numero");
percorrer (dadosDespesaOrcamentaria) { dPo ->
  numeroDespesa = dPo.despesa.numero;
  imprimir numeroDespesa;
  listaMovimentos = [];
  despId = dPo.despesa.id;
  idRecurso = dPo.recurso.id;
  numeroOrgao= utilitarios.formatarCampo(mascaraOrganograma, (""+dPo.despesa.organograma.organogramaPai.numero));
  descricaoOrgao= dPo.despesa.organograma.organogramaPai.descricao;
  numeroUnidade= utilitarios.formatarCampo(mascaraOrganograma, (""+dPo.despesa.organograma.numero));
  descricaoUnidade= dPo.despesa.organograma.descricao;
  numeroFuncao=dPo.despesa.funcao.numero;
  descricaoFuncao=dPo.despesa.funcao.descricao;
  numeroSubfuncao=dPo.despesa.subfuncao.numero;
  descricaoSubfuncao=dPo.despesa.subfuncao.descricao;
  numeroPrograma=dPo.despesa.programa.numero;
  descricaoPrograma=dPo.despesa.programa.descricao;
  numeroAcao =  dPo.despesa.acao.numero;
  descricaoAcao = dPo.despesa.acao.descricao;
  numeroNatureza=utilitarios.formatarCampo(mascaraNatureza, (""+dPo.despesa.natureza.numero));
  descricaoNatureza=dPo.despesa.natureza.descricao;
  numeroRecurso=dPo.recurso.numero;
  descricaoRecurso=dPo.recurso.descricao;
  numeroDespesa=dPo.despesa.numero;
  valorReduzido= 0;
  se(dPo.tipoRegistro=="ORCAMENTO"&& dPo.valorPrevisto>0){dotacaoInicial= dPo.valorPrevisto;}
  se(dPo.tipoRegistro=="ORCAMENTO"&& dPo.valorPrevisto<=0){valorReduzido= dPo.valorAlteracao;}
  valorEmpenhado= 0;
  valorAnulado = 0;
  valorBloqueado= 0;
  valorDesbloqueado= 0;
  
  /*REDUCAO ORCAMENTARIA*/
  criteriosReducao = "origemCreditoOrcamentarioExercicio.exercicio.ano = $p_exercicio and despesa.id = $despId and creditoOrcamentario.dataSancao !=1800-01-01";
  imprimir criteriosReducao;
  fonteAlteracoes = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
  dadosAlteracoes = fonteAlteracoes.busca(campos: "valor,creditoOrcamentario(id,finalidade,dataSancao,situacao)", criterio: criteriosReducao)
  
  percorrer (dadosAlteracoes) { alt ->
    idCredito = alt.creditoOrcamentario.id;
    data= alt.creditoOrcamentario.dataSancao;
    tipoDocumento= "Redução Orçamentária";
    propostaDados = Dados.contabilidade.v1.creditoPropostaOrcamentaria.busca(campos: "propostaOrcamentaria(atoAbertura(numero, dataSancao))",criterio: "creditoOrcamentario.id = $idCredito", primeiro:true)
    numeroDoc = propostaDados.propostaOrcamentaria.atoAbertura.numero +"/" + Datas.ano(propostaDados.propostaOrcamentaria.atoAbertura.dataSancao);
    valor= alt.valor;
    listaMovimentos << [
      data: data,
      tipoDocumento : tipoDocumento,
      numeroDoc: numeroDoc,
      valor: valor
    ]
  }
  /*ADICAO ORCAMENTARIA*/
  criteriosAdicao="creditoOrcamentario.exercicio.ano = $p_exercicio and creditoOrcamentario.despesa.id = $despId"
  imprimir criteriosAdicao;
  fonteCreditosOrcamentarios = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
  dadosCreditosOrcamentarios = fonteCreditosOrcamentarios.busca(campos: "creditoOrcamentario(id,situacao, valor, dataSancao, despesa(numero))", criterio: criteriosAdicao);
  
  percorrer (dadosCreditosOrcamentarios) { alt ->
    idCredito = alt.creditoOrcamentario.id;
    data= alt.creditoOrcamentario.dataSancao;
    if(data!="1800-01-01"){
      tipoDocumento= "Adição Orçamentária";
      propostaDados = Dados.contabilidade.v1.creditoPropostaOrcamentaria.busca(campos: "propostaOrcamentaria(atoAbertura(numero, dataSancao))",criterio: "creditoOrcamentario.id = $idCredito", primeiro:true)
      numeroDoc = propostaDados.propostaOrcamentaria.atoAbertura.numero +"/" + Datas.ano(propostaDados.propostaOrcamentaria.atoAbertura.dataSancao);
      valor= alt.creditoOrcamentario.valor;
      listaMovimentos << [
        data: data,
        tipoDocumento : tipoDocumento,
        numeroDoc: numeroDoc,
        valor: valor
      ]
    }
    
  }
  
  /*BLOQUEIOS DA DESPESA*/
  fonteBloqueios = Dados.contabilidade.v1.bloqueios;
  dadosBloqueios = fonteBloqueios.busca(campos: "id, data, valor, finalidade, despesa(id,numero),processoAdministrativo.numeroProcesso", criterio: "despesa.id = $despId and exercicio.ano = $p_exercicio and entidade.id = $p_entidade")
  percorrer (dadosBloqueios) { BLO ->
    data= BLO.data;
    tipoDocumento= "Bloqueio";
    numeroDoc= BLO.despesa.numero;
    valor= BLO.valor;
    
    listaMovimentos << [
      data: data,
      tipoDocumento : tipoDocumento,
      numeroDoc: numeroDoc,
      valor: valor
    ]
  }
  /*DESBLOQUEIO DA DESPESA*/
  fonteDesbloqueios = Dados.contabilidade.v1.desbloqueios;
  dadosDesbloqueios = fonteDesbloqueios.busca(campos: "data, valor, finalidade, bloqueio(despesa(id,numero)),bloqueio.processoAdministrativo.numeroProcesso", criterio: "bloqueio.despesa.id = $despId and exercicio.ano = $p_exercicio and entidade.id = $p_entidade")  
  percorrer (dadosDesbloqueios) { DBL ->
    data= DBL.data;
    tipoDocumento= "Desbloqueio";
    numeroDoc= DBL.bloqueio.despesa.numero;
    valor= DBL.valor;
    
    listaMovimentos << [
      data: data,
      tipoDocumento : tipoDocumento,
      numeroDoc: numeroDoc,
      valor: valor
    ]
  }
  /*EMPENHOS*/
  fonteEmpenhos = Dados.contabilidade.v1.empenhos;
  dadosEmpenhos = fonteEmpenhos.busca(campos: "numeroCadastro(numero), despesa(id), data, id, especificacao, tipo, valor,exercicio.ano", criterio: "despesa.id = $despId and exercicio.ano = $p_exercicio and entidade.id = $p_entidade")
  
  percorrer (dadosEmpenhos) { EMP ->
    data= EMP.data;
    tipoDocumento= "Empenho";
    numeroDoc= EMP.numeroCadastro.numero + "/" + EMP.exercicio.ano;
    valor= EMP.valor;
    
    listaMovimentos << [
      data: data,
      tipoDocumento : tipoDocumento,
      numeroDoc: numeroDoc,
      valor: valor
    ]
  }
  /*ANULACAO EMPENHOS*/
  fonteALEmpenhos = Dados.contabilidade.v1.anulacoes.empenhos;
  dadosALEmpenhos = fonteALEmpenhos.busca(campos: "empenho(exercicio(ano),numeroCadastro(numero), despesa(id)), id, anulacao(data, valor, motivo)", criterio: "empenho.despesa.id = $despId and empenho.exercicio.ano = $p_exercicio and anulacao.entidade.id = $p_entidade");
  
  percorrer (dadosALEmpenhos) { ANL ->
    data= ANL.anulacao.data;
    tipoDocumento= "Anulação de Empenho";
    numeroDoc= ANL.empenho.numeroCadastro.numero + "/" + ANL.empenho.exercicio.ano;
    valor= ANL.anulacao.valor;
    
    listaMovimentos << [
      data: data,
      tipoDocumento : tipoDocumento,
      numeroDoc: numeroDoc,
      valor: valor
    ]
  }
  se((""+listaMovimentos).expressao(~/[\[\]]/).substituirPor("")!=""){
    percorrer(listaMovimentos){ i->
      fonte.inserirLinha([
        numeroOrgao: numeroOrgao,
        descricaoOrgao: descricaoOrgao,
        numeroUnidade: numeroUnidade,
        descricaoUnidade: descricaoUnidade,
        numeroFuncao: numeroFuncao,
        descricaoFuncao: descricaoFuncao,
        numeroSubfuncao: numeroSubfuncao,
        descricaoSubfuncao: descricaoSubfuncao,
        numeroPrograma: numeroPrograma,
        descricaoPrograma: descricaoPrograma,
        numeroNatureza: numeroNatureza,
        descricaoNatureza: descricaoNatureza,
        numeroRecurso: numeroRecurso,
        descricaoRecurso: descricaoRecurso,
        numeroAcao: numeroAcao,
        descricaoAcao: descricaoAcao,
        numeroDespesa: numeroDespesa,
        dotacaoInicial: dotacaoInicial,
        valorReduzido: valorReduzido,
        valorEmpenhado: valorEmpenhado,
        valorAnulado: valorAnulado,
        valorBloqueado: valorBloqueado,
        valorDesbloqueado: valorDesbloqueado,
        idRecurso: idRecurso,
        data: i.data,
        tipoDocumento: i.tipoDocumento,
        numeroDoc: i.numeroDoc,
        valor: i.valor
      ])
    }
  }senao{
    fonte.inserirLinha([
      numeroOrgao: numeroOrgao,
      descricaoOrgao: descricaoOrgao,
      numeroUnidade: numeroUnidade,
      descricaoUnidade: descricaoUnidade,
      numeroFuncao: numeroFuncao,
      descricaoFuncao: descricaoFuncao,
      numeroSubfuncao: numeroSubfuncao,
      descricaoSubfuncao: descricaoSubfuncao,
      numeroPrograma: numeroPrograma,
      descricaoPrograma: descricaoPrograma,
      numeroNatureza: numeroNatureza,
      descricaoNatureza: descricaoNatureza,
      numeroRecurso: numeroRecurso,
      descricaoRecurso: descricaoRecurso,
      numeroAcao: numeroAcao,
      descricaoAcao: descricaoAcao,
      numeroDespesa: numeroDespesa,
      dotacaoInicial: dotacaoInicial,
      valorReduzido: valorReduzido,
      valorEmpenhado: valorEmpenhado,
      valorAnulado: valorAnulado,
      valorBloqueado: valorBloqueado,
      valorDesbloqueado: valorDesbloqueado,
      idRecurso: idRecurso,
      data: nulo,
      tipoDocumento: "",
      numeroDoc: "",
      valor: 0
    ])
  }
}

retornar fonte;
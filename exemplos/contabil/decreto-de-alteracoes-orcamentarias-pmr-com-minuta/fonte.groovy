utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

idsParametro = parametros.id?.selecionados?.valor?:null;
consolidado = parametros.consolidado?.selecionado?.valor?:null;
p_entidadeId = parametros.p_entidadeId?.valor?:null;
dataInicial = parametros.dataInicial?.valor?:null;
dataFinal = parametros.dataFinal?.valor?:null;
numeroAtoAbertura = parametros.numeroAtoAbertura?.selecionados.valor?:null;
agrupar = parametros.agrupar?.selecionado?.valor?:"NAO";
codigoAssinatura = parametros.codigoAssinatura?.selecionado?.valor?:null;

// Identifica se a nota é emitida a partir do cadastro ou não.
ehCadastro = true;
if(Integer.valueOf(idsParametro[0]) == 0){
  ehCadastro = false;
}

if(ehCadastro == true){
  def fonte = Dados.contabilidade.v1.assinatura.busca(campos:"grupoConfiguracaoAssinatura.descricao,grupoConfiguracaoAssinatura.id",criterio:"entidade.id = $contextoExecucao.idEntidade")
  def content = fonte.collect{it -> it}.unique()
  resultFind = content.findAll{it.grupoConfiguracaoAssinatura.descricao.toUpperCase() =~ /GERA/}
  if(resultFind.size() > 1){
    if(!resultFind.findAll{it.grupoConfiguracaoAssinatura.descricao.toUpperCase() =~ /NOTA/}.isEmpty()){
      resultFind = resultFind.find{it.grupoConfiguracaoAssinatura.descricao.toUpperCase() =~ /NOTA/}
    }else{
      resultFind = content[0]
    }
  }else{
    if(resultFind.size() == 0){
      resultFind = content[0]
    }
  }
  if((resultFind?.grupoConfiguracaoAssinatura?.id?:null) == null ){
    codigoAssinatura = "0"
  }else{
    codigoAssinatura = String.valueOf(resultFind.grupoConfiguracaoAssinatura.id).replace('[','').replace(']','');
  }
}

def listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: (p_entidadeId != null ? p_entidadeId : contextoExecucao.idEntidade ))

def getTipoCredito = { via ->
  tipoCredito = ""
  switch(via){
    case "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR": tipoCredito = "Abertura de crédito adicional suplementar"; break;
    case "ABERTURA_CREDITO_ADICIONAL_ESPECIAL": tipoCredito = "Abertura de crédito adicional especial"; break;
    case "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO": tipoCredito = "Abertura de crédito adicional extraordinário"; break;
    case "REABERTURA_CREDITO_ADICIONAL_ESPECIAL": tipoCredito = "Reabertura de crédito adicional especial"; break;
    case "REABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO": tipoCredito = "Reabertura de crédito adicional extraordinário"; break;
    case "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_ESPECIAL": tipoCredito = "Reabertura suplementar de crédito adicional especial"; break;
    case "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_EXTRAORDINARIO": tipoCredito = "Reabertura suplementar de crédito adicional extraordinário"; break;
    case "REMANEJAMENTO_RECURSOS_ORCAMENTARIOS": tipoCredito = "Remanejamento de recursos orçamentários"; break;
    case "TRANSPOSICAO_RECURSOS_ORCAMENTARIOS": tipoCredito = "Transposição de recursos orçamentários"; break;
    case "TRANSFERENCIAS_RECURSOS_ORCAMENTARIOS": tipoCredito = "Transferência de recursos orçamentários"; break;
    case "ALTERACAO_CLASSIFICATORIA": tipoCredito = "Alteração classificatória"; break;
    default: tipoCredito = "Não identificado";
  }
  return tipoCredito
}

fonte = Dados.dinamico.v2.novo([ 
  nomeEntidade: Esquema.caracter,
  agrupador: Esquema.inteiro,
  idPropostaOrcamentaria: Esquema.inteiro,
  atoAbertura: Esquema.caracter,
  dataPublicacao: Esquema.caracter,
  anoPublicacao: Esquema.caracter,
  atoAutorizativo: Esquema.caracter,
  dataVigorAbertura: Esquema.caracter, 
  dataAtoAutorizativo: Esquema.caracter,
  tipoCredito: Esquema.caracter,
  idCreditoOrcamentario: Esquema.caracter,
  orgao: Esquema.caracter,
  descricaoOrgao: Esquema.caracter,
  unidade: Esquema.caracter,
  descricaoUnidade: Esquema.caracter,
  funcao: Esquema.caracter,
  subfuncao: Esquema.caracter,
  programa: Esquema.caracter,
  acao: Esquema.caracter,
  naturezaDespesa: Esquema.caracter,
  descricaoNaturezaDespesa: Esquema.caracter,
  valor: Esquema.numero,
  isCredito: Esquema.caracter,
  total: Esquema.numero,
  totalAlteracoes: Esquema.numero,
  listaRecursos: Esquema.objeto([ recurso: Esquema.caracter,
                                 descricao: Esquema.caracter,
                                 superavit: Esquema.caracter,
                                 valor: Esquema.numero ]),
  totalOrigens: Esquema.numero,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                    cpf: Esquema.caracter,
                                    funcao: Esquema.caracter,
                                    complemento: Esquema.caracter ]) 
]
                              );

dados = [];
dadosOrigens = [];
mapa = [:];
mapaOrigens = [:];
listaOrigens = [];
listaCreditos = [];
listaPropostas = [];
listaIdsAltOrcamentaria = [];
criterioCreditoPropOrcam = "";


if(ehCadastro == false){
  
  if((dataInicial == null || dataFinal == null) || numeroAtoAbertura == null){
    suspender("Para emissão deste relatório devem ser informados Entidade/Consolidado, o Número do Ato de Abertura e um intervalo de datas, inicial e final!");
  }
  
  // Organiza os parâmetros para utilizar nos filtros
  if(numeroAtoAbertura){ numeroAtoAbertura = numeroAtoAbertura.join(",") }
  criterioCreditoPropOrcam = "propostaOrcamentaria.atoAbertura.id in ($numeroAtoAbertura)"
  
  if(p_entidadeId){
    p_entidadeId = p_entidadeId.toString().expressao(~/[\[\]]/).substituirPor("")
    criterioCreditoPropOrcam += " and creditoOrcamentario.despesa.entidade.id in ($p_entidadeId)"
  }
  
  if(dataInicial != null && dataFinal != null ){
    exercicio = Numeros.numero(dataFinal.format("yyyy"));
    dataInicial = Datas.formatar(dataInicial,'yyyy-MM-dd')
    dataFinal = Datas.formatar(dataFinal,'yyyy-MM-dd')
    criterioCreditoPropOrcam += " and (propostaOrcamentaria.dataSancao >= $dataInicial and propostaOrcamentaria.dataSancao <= $dataFinal)" 
  }
  
}else{
  
  idsParametro = idsParametro.toString().replace("[","").replace("]","");
  exercicio = Dados.contabilidade.v1.creditosOrcamentarios.busca(campos: "exercicio.ano", criterio: "id in ($idsParametro)", primeiro: true).exercicio?.ano?:""
  criterioCreditoPropOrcam = "creditoOrcamentario.exercicio.ano = $exercicio and id in ($idsParametro)"
}


//montando dados para executar o filtro do organograma corretamente
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
  mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);
idOrganograma = idOrganograma.id;

idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
  mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);


camposCreditoPropOrcam = "creditoOrcamentario.despesa.entidade(nome,id), creditoOrcamentario(id,valor,finalidade,dataSancao,situacao,via,tipo,motivo),"
camposCreditoPropOrcam += " creditoOrcamentario.despesa.organograma(id,numero,descricao), creditoOrcamentario.despesa.organograma.organogramaPai(id,numero,descricao),"
camposCreditoPropOrcam += " creditoOrcamentario.despesa.funcao(id,numero,descricao), creditoOrcamentario.despesa.subfuncao(id,numero,descricao), "
camposCreditoPropOrcam += " creditoOrcamentario.despesa.programa(id,numero,descricao), creditoOrcamentario.despesa.acao(id,numero,descricao), creditoOrcamentario.despesa.natureza(id,numero,descricao), "
camposCreditoPropOrcam += " propostaOrcamentaria.atoAutorizativo(id,numero,dataSancao,dataCriacao,anoCriacao), propostaOrcamentaria.atoAbertura(id,numero,anoCriacao),"
camposCreditoPropOrcam += " propostaOrcamentaria(id,titulo,subtitulo,situacao,dataEnvioLegislativo,dataSancao,dataConclusao,exercicio.ano)"

//criterioCreditoPropOrcam = "creditoOrcamentario.id = 605851"

Dados.contabilidade.v1.creditoPropostaOrcamentaria.busca(campos: camposCreditoPropOrcam, criterio: criterioCreditoPropOrcam).each{ itemCreditoPropOrcam -> 
  
  listaRecursos = []
  
  if(!itemCreditoPropOrcam.creditoOrcamentario.despesa.funcao.numero){
    listaRecursos = [[
      recurso: "Não identificado",
      descricao: "Não identificado",
      superavit: "",
      valor: itemCreditoPropOrcam.creditoOrcamentario.valor
    ]]
  }
  
  idAltOrcamentaria = itemCreditoPropOrcam.id
  listaIdsAltOrcamentaria << idAltOrcamentaria
  
  idCreditoOrcamentario = itemCreditoPropOrcam.creditoOrcamentario.id
  idPropostaOrcamentaria = itemCreditoPropOrcam.propostaOrcamentaria.id
  
  nomeEntidade = itemCreditoPropOrcam.creditoOrcamentario.despesa.entidade.nome
  
  idAtoAbertura = itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.id
  atoAbertura = itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.numero + "/" + itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.anoCriacao
  dataVigorAbertura = itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.dataVigorar
  dataPublicacao = itemCreditoPropOrcam.propostaOrcamentaria.dataSancao
  dataPublicacao = dataPublicacao.dia + " de " + dataPublicacao.nomeMes + " de " + dataPublicacao.ano
  anoPublicacao = itemCreditoPropOrcam.propostaOrcamentaria.dataSancao.ano
  
  atoAutorizativo = itemCreditoPropOrcam.propostaOrcamentaria.atoAutorizativo.numero + "/" + itemCreditoPropOrcam.propostaOrcamentaria.atoAutorizativo.anoCriacao
  dataAtoAutorizativo = itemCreditoPropOrcam.propostaOrcamentaria.atoAutorizativo.dataCriacao
  dataAtoAutorizativo = dataAtoAutorizativo.dia + " de " + dataAtoAutorizativo.nomeMes + " de " + dataAtoAutorizativo.ano
  
  orgao = utilitarios.formatarCampo(mascaraOrganograma, itemCreditoPropOrcam.creditoOrcamentario.despesa.organograma.organogramaPai.numero)
  descricaoOrgao = itemCreditoPropOrcam.creditoOrcamentario.despesa.organograma.organogramaPai.descricao.toUpperCase()
  
  unidade = utilitarios.formatarCampo(mascaraOrganograma, itemCreditoPropOrcam.creditoOrcamentario.despesa.organograma.numero)
  descricaoUnidade = itemCreditoPropOrcam.creditoOrcamentario.despesa.organograma.descricao.toUpperCase()
  
  funcao = itemCreditoPropOrcam.creditoOrcamentario.despesa.funcao.numero
  subfuncao = itemCreditoPropOrcam.creditoOrcamentario.despesa.subfuncao.numero
  programa = itemCreditoPropOrcam.creditoOrcamentario.despesa.programa.numero
  acao = itemCreditoPropOrcam.creditoOrcamentario.despesa.acao.numero
  
  naturezaDespesa = utilitarios.formatarCampo(mascaraNaturezaDespesa, itemCreditoPropOrcam.creditoOrcamentario.despesa.natureza.numero)
  descricaoNaturezaDespesa = itemCreditoPropOrcam.creditoOrcamentario.despesa.natureza.descricao
  
  tipoCredito = getTipoCredito(itemCreditoPropOrcam.creditoOrcamentario.via);
  
  valorCredito = itemCreditoPropOrcam.creditoOrcamentario.valor
  valorOrigem = 0
  
  chave = [ idCreditoOrcamentario: idCreditoOrcamentario, isCredito: "S", unidade: unidade, natureza: naturezaDespesa, funcao: funcao, subfuncao: subfuncao, programa: programa, acao: acao]
  
  if(!mapa[chave]){
    
    mapa[chave] = [
      nomeEntidade: nomeEntidade,
      idPropostaOrcamentaria: idPropostaOrcamentaria,
      idAtoAbertura: idAtoAbertura,
      atoAbertura: atoAbertura,
      dataVigorAbertura: dataVigorAbertura,
      dataPublicacao: dataPublicacao,
      anoPublicacao: anoPublicacao,
      atoAutorizativo: atoAutorizativo,
      dataAtoAutorizativo: dataAtoAutorizativo,
      tipoCredito: tipoCredito,
      idCreditoOrcamentario: idCreditoOrcamentario,
      orgao: orgao,
      descricaoOrgao: descricaoOrgao,
      unidade: unidade,
      descricaoUnidade: descricaoUnidade,
      funcao: funcao,
      subfuncao: subfuncao,
      programa: programa,
      acao: acao,
      naturezaDespesa: naturezaDespesa,
      descricaoNaturezaDespesa: descricaoNaturezaDespesa,
      valor: valorCredito,
      listaRecursos: listaRecursos
    ]
  }  
}


listaIdsAltOrcamentaria = listaIdsAltOrcamentaria.unique();

def idsAltOrcamentaria = null
if(listaIdsAltOrcamentaria.size() > 0 ){
  
  idsAltOrcamentaria = listaIdsAltOrcamentaria.join(",")  
  
  //recursos dos créditos 
  Dados.contabilidade.v1.recursos.creditosOrcamentarios.busca(
    criterio: "creditoOrcamentario.id in ($idsAltOrcamentaria)",
    campos: "creditoOrcamentario.despesa.natureza.numero, creditoOrcamentario.despesa.organograma.numero, creditoOrcamentario.despesa.programa.numero, creditoOrcamentario.despesa.acao.numero, creditoOrcamentario.despesa.funcao.numero, creditoOrcamentario.despesa.subfuncao.numero, creditoOrcamentario.id, recursoVinculo(recurso(id,numero,descricao,superavitFinanceiro), valor, tipoPositivoNegativo)"
  ).each{ itemCreditosOrcamentarios ->
    
    listaRecursos = [
      recurso: utilitarios.formatarCampo(mascaraRecurso,itemCreditosOrcamentarios.recursoVinculo.recurso.numero),
      descricao: itemCreditosOrcamentarios.recursoVinculo.recurso.descricao,
      superavit: itemCreditosOrcamentarios.recursoVinculo.recurso.superavitFinanceiro,
      valor: itemCreditosOrcamentarios.recursoVinculo.valor
    ]
    
    idCreditoOrcamentario = itemCreditosOrcamentarios.creditoOrcamentario.id
    unidade = utilitarios.formatarCampo(mascaraOrganograma,itemCreditosOrcamentarios.creditoOrcamentario.despesa.organograma.numero)
    naturezaDespesa = utilitarios.formatarCampo(mascaraNaturezaDespesa, itemCreditosOrcamentarios.creditoOrcamentario.despesa.natureza.numero)
    
    funcao = itemCreditosOrcamentarios.creditoOrcamentario.despesa.funcao.numero
    subfuncao = itemCreditosOrcamentarios.creditoOrcamentario.despesa.subfuncao.numero
    programa = itemCreditosOrcamentarios.creditoOrcamentario.despesa.programa.numero
    acao = itemCreditosOrcamentarios.creditoOrcamentario.despesa.acao.numero
    
    
    chave = [ idCreditoOrcamentario: idCreditoOrcamentario, isCredito: "S", unidade: unidade, natureza: naturezaDespesa, funcao: funcao, subfuncao: subfuncao, programa: programa, acao: acao ]
    
    if(mapa[chave]){ mapa[chave].listaRecursos << listaRecursos }   
    
  }
  
  //origens
  fonteOrigensCreditoOrcam = 
    
    camposOrigensCreditoOrcam = "id, valor, tipo, motivo, creditoOrcamentario.id, origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario(id,descricao,enquadramento),"
  camposOrigensCreditoOrcam += " despesa.organograma(id,numero,descricao), despesa.organograma.organogramaPai(id,numero,descricao),"
  camposOrigensCreditoOrcam += " despesa.funcao(id,numero,descricao), despesa.subfuncao(id,numero,descricao), "
  camposOrigensCreditoOrcam += " despesa.programa(id,numero,descricao), despesa.acao(id,numero,descricao), despesa.natureza(id,numero,descricao)"
  
  Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos.busca(
    campos: camposOrigensCreditoOrcam, 
    criterio: "creditoOrcamentario.id in ($idsAltOrcamentaria)"
  ).each{itemOrigensCreditoOrcam -> 
    
    listaRecursos = []
    listaOrigens = []
    listaRecursosOrig = []
    
    //imprimir itemOrigensCreditoOrcam
    enquadramento = itemOrigensCreditoOrcam.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento
    
    if(enquadramento == "ANULACAO_DOTACAO" || enquadramento == "RESERVA_CONTINGENCIA" ){
      
      orgao = utilitarios.formatarCampo(mascaraOrganograma, itemOrigensCreditoOrcam.despesa.organograma.organogramaPai.numero)
      descricaoOrgao = itemOrigensCreditoOrcam.despesa.organograma.organogramaPai.descricao.toUpperCase()
      
      unidade = utilitarios.formatarCampo(mascaraOrganograma, itemOrigensCreditoOrcam.despesa.organograma.numero)
      descricaoUnidade = itemOrigensCreditoOrcam.despesa.organograma.descricao.toUpperCase()
      
      funcao = itemOrigensCreditoOrcam.despesa.funcao.numero
      subfuncao = itemOrigensCreditoOrcam.despesa.subfuncao.numero     
      programa = itemOrigensCreditoOrcam.despesa.programa.numero
      acao = itemOrigensCreditoOrcam.despesa.acao.numero
      
      naturezaDespesa = utilitarios.formatarCampo(mascaraNaturezaDespesa, itemOrigensCreditoOrcam.despesa.natureza.numero)
      descricaoNaturezaDespesa = itemOrigensCreditoOrcam.despesa.natureza.descricao
      
      valorOrigem = itemOrigensCreditoOrcam.valor
      
    }else{
      
      orgao = ""
      descricaoOrgao = ""
      
      unidade = ""
      descricaoUnidade = ""
      
      funcao = ""
      subfuncao = ""
      
      programa = ""
      acao = ""
      
      naturezaDespesa = ""
      
      switch(enquadramento){
        case "ANULACAO_DOTACAO": descricaoNaturezaDespesa = "Anulação de dotação (Art. 43, § 1º, inciso III da Lei 4.320/64)"; break;
        case "EXCESSO_ARRECADACAO": descricaoNaturezaDespesa = "Excesso de arrecadação (Art. 43, § 1º, inciso II da Lei 4.320/64)"; break;
        case "OPERACAO_CREDITO": descricaoNaturezaDespesa = "Operação de crédito (Art. 43, § 1º, inciso IV da Lei 4.320/64)"; break;
        case "RECURSOS_ORIUNDOS_CREDITO": descricaoNaturezaDespesa = "Recursos oriundos de veto, emenda ou rejeição (Art. 166, § 8º da CF/88)"; break;
        case "SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR": descricaoNaturezaDespesa = "Superávit financeiro do exercício anterior (Art. 43, § 1º, inciso I da Lei 4.320/64)"; break;
        case "RESERVA_CONTINGENCIA": descricaoNaturezaDespesa = "Reserva de contingência (Art. 91 do Decreto-Lei 200/67)"; break;
        default: descricaoNaturezaDespesa = "Não identificado";
      }
      
      valorOrigem = itemOrigensCreditoOrcam.valor
      
    }
    
    idCreditoOrcamentario = itemOrigensCreditoOrcam.creditoOrcamentario.id
    idOrigensCreditoOrcamentario = itemOrigensCreditoOrcam.id
    
    nomeEntidade = itemOrigensCreditoOrcam.creditoOrcamentario.despesa.entidade.nome
    tipoCredito = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.tipoCredito
    idPropostaOrcamentaria = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.idPropostaOrcamentaria
    idAtoAbertura = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.idAtoAbertura
    atoAbertura = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.atoAbertura
    dataPublicacao = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.dataPublicacao
    anoPublicacao = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.anoPublicacao
    atoAutorizativo = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.atoAutorizativo
    dataAtoAutorizativo = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.dataAtoAutorizativo
    unidade = unidade == "" ? descricaoNaturezaDespesa : unidade //CON-78201
    naturezaDespesa = utilitarios.formatarCampo(mascaraNaturezaDespesa, itemOrigensCreditoOrcam.despesa.natureza.numero)
    
    chave = [ idCreditoOrcamentario: idCreditoOrcamentario, isCredito: "N", unidade: unidade, natureza: naturezaDespesa, funcao: funcao, subfuncao: subfuncao, programa: programa, acao: acao ]
    // chaveOrig = [idOrigemCredito: idOrigensCreditoOrcamentario, natureza: naturezaDespesa ]
    
    reg = [ 
      nomeEntidade: nomeEntidade,
      idPropostaOrcamentaria: idPropostaOrcamentaria,
      idAtoAbertura: idAtoAbertura,
      atoAbertura: atoAbertura,
      dataVigorAbertura: dataVigorAbertura,
      dataPublicacao: dataPublicacao,
      anoPublicacao: anoPublicacao,
      atoAutorizativo: atoAutorizativo,
      dataAtoAutorizativo: dataAtoAutorizativo,
      tipoCredito: tipoCredito,
      idCreditoOrcamentario: idCreditoOrcamentario,
      orgao: orgao,
      descricaoOrgao: descricaoOrgao,
      unidade: unidade,
      descricaoUnidade: descricaoUnidade,
      funcao: funcao,
      subfuncao: subfuncao,
      programa: programa,
      acao: acao,
      naturezaDespesa: naturezaDespesa,
      descricaoNaturezaDespesa: descricaoNaturezaDespesa,
      valor: valorCredito,
      listaRecursos: listaRecursos
    ] 
    
    if(mapa[chave]){
      mapa[chave] << reg
    }else{
      mapa[chave] = reg
    }
  }  
}   

//recurso das origens
if(idsAltOrcamentaria) {
  for(idAlteracaoOrcamentaria in idsAltOrcamentaria.split(',').collect{it -> it.toInteger()}) {  
    
    filtroOrigensCreditosOrcamentarios = "origemCreditoOrcamentarioVinculo.creditoOrcamentario.id = ${idAlteracaoOrcamentaria}"
    
    def chaveOrig = []
    
    Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios.busca(
      criterio: filtroOrigensCreditosOrcamentarios,
      campos: "origemCreditoOrcamentarioVinculo.despesa.natureza.numero, origemCreditoOrcamentarioVinculo.despesa.numero, origemCreditoOrcamentarioVinculo.despesa.programa.numero, origemCreditoOrcamentarioVinculo.despesa.acao.numero, origemCreditoOrcamentarioVinculo.despesa.funcao.numero, origemCreditoOrcamentarioVinculo.despesa.subfuncao.numero, origemCreditoOrcamentarioVinculo.id,origemCreditoOrcamentarioVinculo.despesa.organograma.numero,recursoVinculo(valor, recurso(numero, superavitFinanceiro, descricao)), origemCreditoOrcamentarioVinculo(creditoOrcamentario(id)),origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento"
    ).each{ itemOrigens ->
      
      def listaRecursosOrigens = []       
      
      
      listaRecursosOrigens << [ 
        recurso: utilitarios.formatarCampo(mascaraRecurso,itemOrigens.recursoVinculo.recurso.numero),
        descricao: itemOrigens.recursoVinculo.recurso.descricao,
        superavit: itemOrigens.recursoVinculo.recurso.superavitFinanceiro,
        valor: itemOrigens.recursoVinculo.valor 
      ]
      
      idCreditoOrcamentario = itemOrigens.origemCreditoOrcamentarioVinculo.creditoOrcamentario.id
      idOrigensCreditoOrcamentario = itemOrigens.origemCreditoOrcamentarioVinculo.id
      
      enquadramento = itemOrigens.origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento
      descricaoNaturezaDespesa = ""
      switch(enquadramento){
        case "ANULACAO_DOTACAO": descricaoNaturezaDespesa = "Anulação de dotação (Art. 43, § 1º, inciso III da Lei 4.320/64)"; break;
        case "EXCESSO_ARRECADACAO": descricaoNaturezaDespesa = "Excesso de arrecadação (Art. 43, § 1º, inciso II da Lei 4.320/64)"; break;
        case "OPERACAO_CREDITO": descricaoNaturezaDespesa = "Operação de crédito (Art. 43, § 1º, inciso IV da Lei 4.320/64)"; break;
        case "RECURSOS_ORIUNDOS_CREDITO": descricaoNaturezaDespesa = "Recursos oriundos de veto, emenda ou rejeição (Art. 166, § 8º da CF/88)"; break;
        case "SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR": descricaoNaturezaDespesa = "Superávit financeiro do exercício anterior (Art. 43, § 1º, inciso I da Lei 4.320/64)"; break;
        case "RESERVA_CONTINGENCIA": descricaoNaturezaDespesa = "Reserva de contingência (Art. 91 do Decreto-Lei 200/67)"; break;
        default: descricaoNaturezaDespesa = "Não identificado";
      }
      
      unidade = utilitarios.formatarCampo(mascaraOrganograma,itemOrigens.origemCreditoOrcamentarioVinculo.despesa.organograma.numero)
      unidade = unidade == "" ? descricaoNaturezaDespesa : unidade //CON-78201
      
      if(enquadramento == "ANULACAO_DOTACAO" || enquadramento == "RESERVA_CONTINGENCIA" ){
        naturezaDespesa = utilitarios.formatarCampo(mascaraNaturezaDespesa, itemOrigens.origemCreditoOrcamentarioVinculo.despesa.natureza.numero)
        funcao = itemOrigens.origemCreditoOrcamentarioVinculo.despesa.funcao.numero
        subfuncao = itemOrigens.origemCreditoOrcamentarioVinculo.despesa.subfuncao.numero
        programa = itemOrigens.origemCreditoOrcamentarioVinculo.despesa.programa.numero
        acao = itemOrigens.origemCreditoOrcamentarioVinculo.despesa.acao.numero
      }else{
        naturezaDespesa = ""
        funcao = ""
        subfuncao = ""
        programa = ""
        acao = ""
      }
      
      chave = [ idCreditoOrcamentario: idCreditoOrcamentario, isCredito: "N", unidade: unidade, natureza: naturezaDespesa, funcao: funcao, subfuncao: subfuncao, programa: programa, acao: acao]
      
      if(mapa[chave]){mapa[chave].listaRecursos << listaRecursosOrigens}
      
    } 
  }
}

def resultFind = "";

def totalAlteracoes = mapa.findAll{it.key.isCredito == "S"}.collect{it.value?.listaRecursos?.valor}.flatten().sum()

mapa.each{ key, value ->
  dado = []
  valor = [value.listaRecursos.valor].sum().flatten()
  if(agrupar == "NAO"){
    agrupador = value.idPropostaOrcamentaria
  }else{ 
    agrupador = value.idAtoAbertura
  }
  
  listaCreditos = [];
  listaCreditos = mapa.findAll{ it.value.idPropostaOrcamentaria == value.idPropostaOrcamentaria && it.key.isCredito == key.isCredito }.collect{ it.value.idCreditoOrcamentario }
  total = value.listaRecursos.valor.flatten().sum()
  
  //imprimir 'aqui ' + value.listaRecursos
  
  dados << [ 
    nomeEntidade: value.nomeEntidade,
    agrupador: agrupador, 
    idPropostaOrcamentaria: value.idPropostaOrcamentaria,
    atoAbertura: value.atoAbertura,
    dataVigorAbertura: value.dataVigorAbertura,
    dataPublicacao: value.dataPublicacao,
    anoPublicacao: value.anoPublicacao,
    atoAutorizativo: value.atoAutorizativo,
    dataAtoAutorizativo: value.dataAtoAutorizativo,
    tipoCredito: value.tipoCredito,
    idCreditoOrcamentario: value.idCreditoOrcamentario,
    orgao: value.orgao,
    descricaoOrgao: value.descricaoOrgao, 
    unidade: value.unidade,
    descricaoUnidade: value.descricaoUnidade,
    funcao: value.funcao,
    subfuncao: value.subfuncao,
    programa: value.programa,
    acao: value.acao,
    naturezaDespesa: value.naturezaDespesa,
    descricaoNaturezaDespesa: value.descricaoNaturezaDespesa,
    valor: valor[0]?:0,//(value.listaRecursos.valor.sum() != null ? value.listaRecursos.valor.sum() : value.valor),
    isCredito: key.isCredito,
    listaRecursos: value.listaRecursos.flatten(),
    total: total?:0,
    totalAlteracoes: totalAlteracoes,
    siaficIdentificacao: siaficIdentificacao,
    listaAssinaturas: listaAssinaturas 
  ] 
  
} // FIM DA ITERACAO NO MAPA

dados=dados.groupBy{"$it.isCredito $it.atoAutorizativo $it.unidade $it.naturezaDespesa $it.funcao $it.subfuncao $it.programa $it.acao"}

dados.each{ k,v ->
  lista_recursos_var = v.listaRecursos.flatten().groupBy{it.recurso}
  lista_recursos_var = lista_recursos_var.collect{[
    recurso: it.key,
    descricao: it.value[0].descricao,
    superavit: it.value[0].superavit,
    valor: it.value.sum{a -> a.valor}
  ]}
  imprimir dados
  fonte.inserirLinha(
    nomeEntidade: v[0].nomeEntidade,
    agrupador: v[0].agrupador, 
    idPropostaOrcamentaria: v[0].idPropostaOrcamentaria,
    atoAbertura: v[0].atoAbertura,
    dataVigorAbertura: v[0].dataVigorAbertura,
    dataPublicacao: v[0].dataPublicacao,
    anoPublicacao: v[0].anoPublicacao,
    atoAutorizativo: v[0].atoAutorizativo,
    dataAtoAutorizativo: v[0].dataAtoAutorizativo,
    tipoCredito: v[0].tipoCredito,
    idCreditoOrcamentario: v[0].idCreditoOrcamentario,
    orgao:v[0].orgao,
    descricaoOrgao: v[0].descricaoOrgao, 
    unidade: v[0].unidade,
    descricaoUnidade: v[0].descricaoUnidade,
    funcao: v[0].funcao,
    subfuncao: v[0].subfuncao,
    programa: v[0].programa,
    acao: v[0].acao,
    naturezaDespesa: v[0].naturezaDespesa,
    descricaoNaturezaDespesa: v[0].descricaoNaturezaDespesa,
    valor:v.sum{it.valor},//(value.listaRecursos.valor.sum() != null ? value.listaRecursos.valor.sum() : value.valor),
    isCredito: v[0].isCredito,
    listaRecursos: lista_recursos_var,
    total: v.sum{it.total},
    totalAlteracoes: v[0].totalAlteracoes,
    siaficIdentificacao: v.siaficIdentificacao,
    listaAssinaturas: v.listaAssinaturas.flatten()
  )
}

retornar fonte;
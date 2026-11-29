//AJUSTADO EM 27/12/2023 POR pedro.correa COM BASE NO TICKET 28163

utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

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

esquema = [ nomeEntidade: Esquema.caracter,
           agrupador: Esquema.inteiro,
           idPropostaOrcamentaria: Esquema.inteiro,
           atoAbertura: Esquema.caracter,
           dataPublicacao: Esquema.caracter,
           anoPublicacao: Esquema.caracter,
           atoAutorizativo: Esquema.caracter,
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
           listaRecursos: Esquema.objeto([ recurso: Esquema.caracter,
                                          descricao: Esquema.caracter,
                                          superavit: Esquema.caracter,
                                          valor: Esquema.numero ]),
           totalOrigens: Esquema.numero,
           siaficIdentificacao: Esquema.caracter,
           listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                             cpf: Esquema.caracter,
                                             funcao: Esquema.caracter,
                                             complemento: Esquema.caracter ]) ];

fonte = Dados.dinamico.v2.novo(esquema);

dados = [];

idsParametro = parametros.id?.selecionados?.valor?:null;
consolidado = parametros.consolidado?.selecionado?.valor?:null;
p_entidadeId = parametros.p_entidadeId?.selecionados.valor?:null;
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


mapa = [:];
mapaRecurso = [:];
listaOrigens = [];
listaCreditos = [];
listaPropostas = [];
listaAssinaturas = [];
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
  criterioCreditoPropOrcam = "id in ($idsParametro)"
  
  exercicio = Dados.contabilidade.v1.creditosOrcamentarios.busca(campos: "exercicio.ano",
                                                                 criterio: criterioCreditoPropOrcam,
                                                                 primeiro: true).exercicio?.ano?:""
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

if(ehCadastro){
  fonteCreditosOrcamentario = Dados.contabilidade.v1.creditosOrcamentarios;
  
  camposCreditosOrcamentario = "id, valor, finalidade, dataSancao, situacao, via, tipo, motivo, exercicio.ano, despesa.programa(id,numero,descricao),"
  camposCreditosOrcamentario +=" despesa.acao(id,numero,descricao), despesa.entidade(id,nome,cnpj), despesa.organograma(id,numero,descricao),"
  camposCreditosOrcamentario +=" despesa.funcao(id,numero,descricao), despesa.subfuncao(id,numero,descricao), despesa.natureza(id,numero,descricao),"
  camposCreditosOrcamentario +=" despesa(id,numero,tipo), despesa.organograma.organogramaPai(id,numero,descricao)"
  
  dadosCreditosOrcamentario = fonteCreditosOrcamentario.busca(campos: camposCreditosOrcamentario,
                                                              criterio: criterioCreditoPropOrcam,
                                                              ordenacao: "id asc")
  
  for(itemCreditosOrcamentario in dadosCreditosOrcamentario){
    imprimir "itemCreditosOrcamentario: $itemCreditosOrcamentario"
    listaRecursos = [];
    
    idPropostaOrcamentaria = "";
    idAtoAbertura = "";
    atoAbertura = "";
    dataPublicacao = "";
    anoPublicacao = "";
    atoAutorizativo = "";
    dataAtoAutorizativo = "";
    
    idAltOrcamentaria = itemCreditosOrcamentario.id
    listaIdsAltOrcamentaria << idAltOrcamentaria
    
    idCreditoOrcamentario = itemCreditosOrcamentario.id
    idPropostaOrcamentaria = itemCreditosOrcamentario.id
    
    nomeEntidade = itemCreditosOrcamentario.despesa.entidade.nome  
    
    orgao = utilitarios.formatarCampo(mascaraOrganograma, itemCreditosOrcamentario.despesa.organograma.organogramaPai.numero)
    descricaoOrgao = itemCreditosOrcamentario.despesa.organograma.organogramaPai.descricao.toUpperCase()
    
    unidade = utilitarios.formatarCampo(mascaraOrganograma, itemCreditosOrcamentario.despesa.organograma.numero)
    descricaoUnidade = itemCreditosOrcamentario.despesa.organograma.descricao.toUpperCase()
    
    funcao = itemCreditosOrcamentario.despesa.funcao.numero
    subfuncao = itemCreditosOrcamentario.despesa.subfuncao.numero
    programa = itemCreditosOrcamentario.despesa.programa.numero
    acao = itemCreditosOrcamentario.despesa.acao.numero
    
    naturezaDespesa = utilitarios.formatarCampo(mascaraNaturezaDespesa, itemCreditosOrcamentario.despesa.natureza.numero)
    descricaoNaturezaDespesa = itemCreditosOrcamentario.despesa.natureza.descricao
    
    tipoCredito = getTipoCredito(itemCreditosOrcamentario.via);
    
    valorCredito = itemCreditosOrcamentario.valor;
    valorOrigem = 0;
    
    chave = [ idCreditoOrcamentario: idCreditoOrcamentario, isCredito: "S",  unidade: unidade, orgao: orgao, acao: acao, naturezaDespesa:naturezaDespesa]
    
    if(mapa[chave]){
      imprimir "chave if: $chave"
      mapa[chave] = [
        nomeEntidade: nomeEntidade,
        idPropostaOrcamentaria: idPropostaOrcamentaria,
        idAtoAbertura: idAtoAbertura,
        atoAbertura: atoAbertura,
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
    }else{
      imprimir "chave else: $chave"
      mapa[chave] = [
        nomeEntidade: nomeEntidade,
        idPropostaOrcamentaria: idPropostaOrcamentaria,
        idAtoAbertura: idAtoAbertura,
        atoAbertura: atoAbertura,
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
}
// Fim do ehCadastro

fonteCreditoPropOrcam = Dados.contabilidade.v1.creditoPropostaOrcamentaria;

camposCreditoPropOrcam = "creditoOrcamentario.despesa.entidade(nome,id), creditoOrcamentario(id,valor,finalidade,dataSancao,situacao,via,tipo,motivo),"
camposCreditoPropOrcam += " creditoOrcamentario.despesa.organograma(id,numero,descricao), creditoOrcamentario.despesa.organograma.organogramaPai(id,numero,descricao),"
camposCreditoPropOrcam += " creditoOrcamentario.despesa.funcao(id,numero,descricao), creditoOrcamentario.despesa.subfuncao(id,numero,descricao), "
camposCreditoPropOrcam += " creditoOrcamentario.despesa.programa(id,numero,descricao), creditoOrcamentario.despesa.acao(id,numero,descricao), creditoOrcamentario.despesa.natureza(id,numero,descricao), "
camposCreditoPropOrcam += " propostaOrcamentaria.atoAutorizativo(id,numero,dataSancao,dataCriacao,anoCriacao), propostaOrcamentaria.atoAbertura(id,numero,anoCriacao),"
camposCreditoPropOrcam += " propostaOrcamentaria(id,titulo,subtitulo,situacao,dataEnvioLegislativo,dataSancao,dataConclusao,exercicio.ano)"

ordenacaoCreditoPropOrcam = "creditoOrcamentario.despesa.entidade.id, propostaOrcamentaria.dataSancao"

dadosCreditoPropOrcam = fonteCreditoPropOrcam.busca(campos: camposCreditoPropOrcam,
                                                    criterio: criterioCreditoPropOrcam,
                                                    ordenacao: ordenacaoCreditoPropOrcam)

for(itemCreditoPropOrcam in dadosCreditoPropOrcam){
  imprimir "itemCreditoPropOrcam: $itemCreditoPropOrcam"
  listaRecursos = []
  
  idAltOrcamentaria = itemCreditoPropOrcam.id
  listaIdsAltOrcamentaria << idAltOrcamentaria
  
  idCreditoOrcamentario = itemCreditoPropOrcam.creditoOrcamentario.id
  idPropostaOrcamentaria = itemCreditoPropOrcam.propostaOrcamentaria.id
  
  nomeEntidade = itemCreditoPropOrcam.creditoOrcamentario.despesa.entidade.nome
  
  idAtoAbertura = itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.id
  atoAbertura = itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.numero + "/" + itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.anoCriacao
  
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
  
  chave = [ idCreditoOrcamentario: idCreditoOrcamentario, isCredito: "S", unidade: unidade, orgao: orgao, acao: acao, naturezaDespesa:naturezaDespesa]
  
  if(mapa[chave]){
    imprimir "chave2 if: $chave"
    reg = [
      
      nomeEntidade: nomeEntidade,
      idPropostaOrcamentaria: idPropostaOrcamentaria,
      idAtoAbertura: idAtoAbertura,
      atoAbertura: atoAbertura,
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
    imprimir "reg: $reg"
    mapa[chave] = reg
  }else{
    imprimir "chave2 else: $chave"
    reg = [
      nomeEntidade: nomeEntidade,
      idPropostaOrcamentaria: idPropostaOrcamentaria,
      idAtoAbertura: idAtoAbertura,
      atoAbertura: atoAbertura,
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
    imprimir "reg: $reg"
    mapa[chave] = reg
  } 
  imprimir "mapa prop: " + mapa
}

listaIdsAltOrcamentaria = listaIdsAltOrcamentaria.unique();
//mapaRecurso = mapa.clone()

if(listaIdsAltOrcamentaria.size() > 0 ){
  idsAltOrcamentaria = listaIdsAltOrcamentaria.join(",")  
  //recursos dos créditos 
  
  fonteCreditosOrcamentarios = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
  
  filtroCreditosOrcamentarios = "creditoOrcamentario.id in ($idsAltOrcamentaria)"
  
  dadosCreditosOrcamentarios = fonteCreditosOrcamentarios.busca(criterio: filtroCreditosOrcamentarios,campos: "creditoOrcamentario.despesa.organograma.numero, creditoOrcamentario.despesa.acao.numero,creditoOrcamentario.id, creditoOrcamentario(despesa(natureza(numero, descricao))), recursoVinculo(recurso(id,numero,descricao,superavitFinanceiro), valor, tipoPositivoNegativo)")
  
  for (itemCreditosOrcamentarios in dadosCreditosOrcamentarios) {
    imprimir "itemCreditosOrcamentarios2: $itemCreditosOrcamentarios"
    listaRecursos = []
    recursoNumero = utilitarios.formatarCampo(mascaraRecurso,itemCreditosOrcamentarios.recursoVinculo.recurso.numero)
    
    idCreditoOrcamentario = itemCreditosOrcamentarios.creditoOrcamentario.id
    unidade = utilitarios.formatarCampo(mascaraOrganograma,itemCreditosOrcamentarios.creditoOrcamentario.despesa.organograma.numero)
    acao = itemCreditosOrcamentarios.creditoOrcamentario.despesa.acao.numero
    naturezaDespesa = utilitarios.formatarCampo(mascaraNaturezaDespesa, itemCreditosOrcamentarios.creditoOrcamentario.despesa.natureza.numero)
    
    //chaves
    chave = [ idCreditoOrcamentario: idCreditoOrcamentario, isCredito: "S", unidade: unidade, orgao : orgao, acao: acao, naturezaDespesa:naturezaDespesa]
    chaveRecurso = [ idCreditoOrcamentario: idCreditoOrcamentario, isCredito: "S", unidade: unidade, orgao : orgao, acao: acao, naturezaDespesa:naturezaDespesa, recurso:recursoNumero]
    
    if(mapa[chave]){
      if(mapaRecurso[chaveRecurso]){
        listaRecursos = mapaRecurso[chaveRecurso]?.listaRecursos?:[]
        
        listaRecursos << [
          recurso: recursoNumero,
          descricao: itemCreditosOrcamentarios.recursoVinculo.recurso.descricao,
          superavit: itemCreditosOrcamentarios.recursoVinculo.recurso.superavitFinanceiro,
          valor: itemCreditosOrcamentarios.recursoVinculo.valor
        ]
      }else{
        mapaRecurso[chaveRecurso] = mapa[chave]
        
        listaRecursos << [
          recurso: utilitarios.formatarCampo(mascaraRecurso,itemCreditosOrcamentarios.recursoVinculo.recurso.numero),
          descricao: itemCreditosOrcamentarios.recursoVinculo.recurso.descricao,
          superavit: itemCreditosOrcamentarios.recursoVinculo.recurso.superavitFinanceiro,
          valor: itemCreditosOrcamentarios.recursoVinculo.valor
        ]
      }
      
      mapaRecurso[chaveRecurso] << [ listaRecursos: listaRecursos ]
    }
  }
  
  fonteOrigensCreditoOrcam = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos
  
  camposOrigensCreditoOrcam = "id, valor, tipo, motivo, creditoOrcamentario.id, origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario(id,descricao,enquadramento),"
  camposOrigensCreditoOrcam += " despesa.organograma(id,numero,descricao), despesa.organograma.organogramaPai(id,numero,descricao),"
  camposOrigensCreditoOrcam += " despesa.funcao(id,numero,descricao), despesa.subfuncao(id,numero,descricao), "
  camposOrigensCreditoOrcam += " despesa.programa(id,numero,descricao), despesa.acao(id,numero,descricao), despesa.natureza(id,numero,descricao),"
  camposOrigensCreditoOrcam += " creditoOrcamentario( despesa(programa(numero, descricao), acao(numero, descricao), organograma(organogramaPai(descricao,numero), numero, descricao), funcao(numero, descricao), subfuncao(descricao, numero), natureza(numero, descricao), id, numero, situacao))"
  
  criterioOrigensCreditoOrcam = "creditoOrcamentario.id in ($idsAltOrcamentaria)"  
  ordenacaoOrigensCreditoOrcam = "creditoOrcamentario.despesa.entidade.id, creditoOrcamentario.id"
  
  dadosOrigensCreditoOrcam = fonteOrigensCreditoOrcam.busca(campos: camposOrigensCreditoOrcam,
                                                            criterio: criterioOrigensCreditoOrcam,
                                                            ordenacao: ordenacaoOrigensCreditoOrcam)
  
  for(itemOrigensCreditoOrcam in dadosOrigensCreditoOrcam){
    imprimir "itemOrigensCreditoOrcamvinc: $itemOrigensCreditoOrcam"
    listaRecursos = []
    
    enquadramento = itemOrigensCreditoOrcam.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento
    
    if(enquadramento == "ANULACAO_DOTACAO" || enquadramento == "RESERVA_CONTINGENCIA" ){
      imprimir "enquadramento: $enquadramento"
      orgao = utilitarios.formatarCampo(mascaraOrganograma, itemOrigensCreditoOrcam.creditoOrcamentario.despesa.organograma.organogramaPai.numero)
      descricaoOrgao = itemOrigensCreditoOrcam.creditoOrcamentario.despesa.organograma.organogramaPai.descricao.toUpperCase()
      
      unidade = utilitarios.formatarCampo(mascaraOrganograma, itemOrigensCreditoOrcam.creditoOrcamentario.despesa.organograma.numero)
      descricaoUnidade = itemOrigensCreditoOrcam.creditoOrcamentario.despesa.organograma.descricao.toUpperCase()
      
      funcao = itemOrigensCreditoOrcam.creditoOrcamentario.despesa.funcao.numero
      subfuncao = itemOrigensCreditoOrcam.creditoOrcamentario.despesa.subfuncao.numero     
      programa = itemOrigensCreditoOrcam.creditoOrcamentario.despesa.programa.numero
      acao = itemOrigensCreditoOrcam.creditoOrcamentario.despesa.acao.numero
      
      naturezaDespesa = utilitarios.formatarCampo(mascaraNaturezaDespesa, itemOrigensCreditoOrcam.creditoOrcamentario.despesa.natureza.numero)
      descricaoNaturezaDespesa = itemOrigensCreditoOrcam.creditoOrcamentario.despesa.natureza.descricao
      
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
        default : descricaoNaturezaDespesa = "Não identificado";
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
    //unidade = unidade == "" ? descricaoNaturezaDespesa : unidade //CON-78201
    unidade = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.unidade
    naturezaDespesa = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.naturezaDespesa
    acao = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.acao
    orgao = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.orgao
    descricaoUnidade = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.descricaoUnidade
    descricaoOrgao = mapa.find{ it.value.idCreditoOrcamentario == idCreditoOrcamentario}.value.descricaoOrgao
    
    chave = [ idCreditoOrcamentario: idCreditoOrcamentario, isCredito: "N", unidade: unidade, orgao: orgao, acao: acao, naturezaDespesa:naturezaDespesa ]
    imprimir "chave: $chave"
    if(mapa[chave]){
      registro1 = [
        nomeEntidade: nomeEntidade,
        idPropostaOrcamentaria: idPropostaOrcamentaria,
        idAtoAbertura: idAtoAbertura,
        atoAbertura: atoAbertura,
        dataPublicacao: dataPublicacao,
        anoPublicacao: anoPublicacao,
        atoAutorizativo: atoAutorizativo,
        dataAtoAutorizativo: dataAtoAutorizativo,
        tipoCredito: tipoCredito,
        idCreditoOrcamentario: idCreditoOrcamentario,
        idOrigensCreditoOrcamentario: idOrigensCreditoOrcamentario,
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
        valor: valorOrigem,
        listaRecursos: listaRecursos
      ]
      mapa[chave] = registro1
    }else{
      registro = [
        nomeEntidade: nomeEntidade,
        idPropostaOrcamentaria: idPropostaOrcamentaria,
        idAtoAbertura: idAtoAbertura,
        atoAbertura: atoAbertura,
        dataPublicacao: dataPublicacao,
        anoPublicacao: anoPublicacao,
        atoAutorizativo: atoAutorizativo,
        dataAtoAutorizativo: dataAtoAutorizativo,
        tipoCredito: tipoCredito,
        idCreditoOrcamentario: idCreditoOrcamentario,
        idOrigensCreditoOrcamentario: idOrigensCreditoOrcamentario,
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
        valor: valorOrigem,
        listaRecursos: listaRecursos
      ]
      mapa[chave] = registro
    }
    imprimir "mapaChave: " + mapa[chave]
  }

  //recurso das origens
  fonteOrigensCreditosOrcamentarios = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;

  filtroOCO = "origemCreditoOrcamentarioVinculo.creditoOrcamentario.id in ($idsAltOrcamentaria)"
  camposOCO =  "origemCreditoOrcamentarioVinculo.despesa.organograma.numero,origemCreditoOrcamentarioVinculo.despesa(natureza(numero,descricao),acao.numero),recursoVinculo(valor, recurso(numero, superavitFinanceiro, descricao)), origemCreditoOrcamentarioVinculo(creditoOrcamentario(id)),origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento"
  dadosOrigensCreditosOrcamentarios = fonteOrigensCreditosOrcamentarios.busca(criterio:filtroOCO,campos:camposOCO)
  
  for (itemOrigens in dadosOrigensCreditosOrcamentarios) {
    
    idCreditoOrcamentario = itemOrigens.origemCreditoOrcamentarioVinculo.creditoOrcamentario.id
    fonteOrigem = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
    filtroOrigem = "creditoOrcamentario.id = $idCreditoOrcamentario "
    dadosOrigem = fonteOrigem.busca(primeiro: true, criterio: filtroOrigem,campos: "id, tipo, creditoOrcamentario(despesa(programa(numero, descricao), acao(numero, descricao), organograma(organogramaPai.numero, numero, descricao), funcao(numero, descricao), subfuncao(descricao, numero), natureza(numero, descricao), id, numero, situacao))")
    
    imprimir "itemOrigensOCO: $itemOrigens"
    imprimir "dadosOrigemOCO: $dadosOrigem"
    listaRecursos = []
    
    
    orgao = utilitarios.formatarCampo(mascaraOrganograma, dadosOrigem.creditoOrcamentario.despesa.organograma.organogramaPai.numero)
    enquadramento = itemOrigens.origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento
    naturezaDespesa = utilitarios.formatarCampo(mascaraNaturezaDespesa, dadosOrigem.creditoOrcamentario.despesa.natureza.numero)
    descricaoNaturezaDespesa = dadosOrigem.creditoOrcamentario.despesa.natureza.descricao
    
    switch(enquadramento){
      case "ANULACAO_DOTACAO": descricaoNaturezaDespesa = "Anulação de dotação (Art. 43, § 1º, inciso III da Lei 4.320/64)"; break;
      case "EXCESSO_ARRECADACAO": descricaoNaturezaDespesa = "Excesso de arrecadação (Art. 43, § 1º, inciso II da Lei 4.320/64)"; break;
      case "OPERACAO_CREDITO": descricaoNaturezaDespesa = "Operação de crédito (Art. 43, § 1º, inciso IV da Lei 4.320/64)"; break;
      case "RECURSOS_ORIUNDOS_CREDITO": descricaoNaturezaDespesa = "Recursos oriundos de veto, emenda ou rejeição (Art. 166, § 8º da CF/88)"; break;
      case "SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR": descricaoNaturezaDespesa = "Superávit financeiro do exercício anterior (Art. 43, § 1º, inciso I da Lei 4.320/64)"; break;
      case "RESERVA_CONTINGENCIA": descricaoNaturezaDespesa = "Reserva de contingência (Art. 91 do Decreto-Lei 200/67)"; break;
      default: descricaoNaturezaDespesa = "Não identificado";
    }
    
    unidade = utilitarios.formatarCampo(mascaraOrganograma,dadosOrigem.creditoOrcamentario.despesa.organograma.numero)
    unidade = unidade == "" ? descricaoNaturezaDespesa : unidade //CON-78201
    acao = dadosOrigem.creditoOrcamentario.despesa.acao.numero
    
    //Chaves
    chave = [ idCreditoOrcamentario: idCreditoOrcamentario, isCredito: "N", unidade: unidade, orgao: orgao, acao: acao, naturezaDespesa:naturezaDespesa]
    imprimir "chaveOCO: $chave"
    chaveRecurso = [ idCreditoOrcamentario: idCreditoOrcamentario, isCredito: "N", unidade: unidade, orgao: orgao, acao: acao, naturezaDespesa:naturezaDespesa, recurso:recursoNumero]
    imprimir "chaveOCORecurso: $chaveRecurso"
    if(mapa[chave]){
      if(mapaRecurso[chaveRecurso]){
        listaRecursos = mapaRecurso[chaveRecurso].listaRecursos
        
        listaRecursos << [
          recurso: utilitarios.formatarCampo(mascaraRecurso,itemOrigens.recursoVinculo.recurso.numero),
          descricao: itemOrigens.recursoVinculo.recurso.descricao,
          superavit: itemOrigens.recursoVinculo.recurso.superavitFinanceiro,
          valor: itemOrigens.recursoVinculo.valor
        ]
      }else{
        mapaRecurso[chaveRecurso] = mapa[chave]
        
        listaRecursos << [
          recurso: utilitarios.formatarCampo(mascaraRecurso,itemOrigens.recursoVinculo.recurso.numero),
          descricao: itemOrigens.recursoVinculo.recurso.descricao,
          superavit: itemOrigens.recursoVinculo.recurso.superavitFinanceiro,
          valor: itemOrigens.recursoVinculo.valor
        ]  
      }
      imprimir "listaRecursos: $listaRecursos"
      mapaRecurso[chaveRecurso] << [ listaRecursos: listaRecursos ]
    }
  }
} // FIM DA ITERAÇÃO listaIdsAltOrcamentaria

/* INICIO DAS ASSINATURAS*/
def listaAssinaturas = [];
def resultFind = "";

if(ehCadastro == true){
  def fonte = Dados.contabilidade.v1.assinatura.busca(campos:"grupoConfiguracaoAssinatura.descricao,grupoConfiguracaoAssinatura.id",criterio:"entidade.id = $contextoExecucao.idEntidade")
  def content = fonte.collect{it -> it}.unique()
  resultFind = content.findAll{it.grupoConfiguracaoAssinatura.descricao.toUpperCase() =~ /ALTERAÇ/}
  if(resultFind.size() > 1){
    if(!resultFind.findAll{it.grupoConfiguracaoAssinatura.descricao.toUpperCase() =~ /ALTERAÇ/}.isEmpty()){
      resultFind = resultFind.find{it.grupoConfiguracaoAssinatura.descricao.toUpperCase() =~ /ALTERAÇ/}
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

// chama função utilitária que gera a assintura dos relatórios
listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: (p_entidadeId != null ? p_entidadeId : contextoExecucao.idEntidade ))
/* FIM DAS ASSINATURAS */

mapaRecurso.each{ key, value ->
  imprimir "mapaRecurso: $key, $value"
  if(agrupar == "NAO"){
    agrupador = value.idPropostaOrcamentaria
  }else{ 
    agrupador = value.idAtoAbertura
  }
  
  listaCreditos = [];
  listaCreditos = mapa.findAll{ it.value.idPropostaOrcamentaria == value.idPropostaOrcamentaria && it.key.isCredito == key.isCredito }.collect{ it.value.idCreditoOrcamentario }
  
  // Retorna os resultados gerados na coleção
  dados << [ 
    nomeEntidade: value.nomeEntidade,
    agrupador: agrupador, 
    idPropostaOrcamentaria: value.idPropostaOrcamentaria,
    atoAbertura: value.atoAbertura,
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
    valor: (value.listaRecursos.valor.sum() != null ? value.listaRecursos.valor.sum() : value.valor),
    isCredito: key.isCredito,
    listaRecursos: value.listaRecursos,
    total: mapa.findAll{ (agrupar == "NAO" ? (it.value.idPropostaOrcamentaria == value.idPropostaOrcamentaria && it.value.idCreditoOrcamentario in listaCreditos) : it.value.idAtoAbertura == value.idAtoAbertura) && it.key.isCredito == key.isCredito }.collect{it.value.valor}.sum(),
    siaficIdentificacao: siaficIdentificacao,
    listaAssinaturas: listaAssinaturas 
  ]
} // FIM DA ITERACAO NO MAPA

dados = dados.groupBy{ i -> i.funcao + "" + i.subfuncao + "" + i.programa + "" + i.acao + "" + i.naturezaDespesa + "" + i.descricaoNaturezaDespesa + "" + i.isCredito + "" + i.unidade + "" + i.listaRecursos[0].recurso + "" + i.agrupador }

dados = dados.collect{ it ->
  it.value.listaRecursos.groupBy{ i -> i.recurso }.collect{ j->
    aux = j.value.flatten()
  }
  [
    nomeEntidade: it.value[0].nomeEntidade, 
    agrupador: it.value[0].agrupador, 
    idPropostaOrcamentaria: it.value[0].idPropostaOrcamentaria, 
    atoAbertura: it.value[0].atoAbertura, 
    dataPublicacao: it.value[0].dataPublicacao, 
    anoPublicacao: it.value[0].anoPublicacao, 
    atoAutorizativo: it.value[0].atoAutorizativo,
    dataAtoAutorizativo: it.value[0].dataAtoAutorizativo, 
    tipoCredito: it.value[0].tipoCredito, 
    idCreditoOrcamentario: it.value[0].idCreditoOrcamentario, 
    orgao: it.value[0].orgao, 
    descricaoOrgao: it.value[0].descricaoOrgao,
    unidade: it.value[0].unidade, 
    descricaoUnidade: it.value[0].descricaoUnidade, 
    funcao: ("00" + it.value[0].funcao).direita(2), 
    subfuncao: ("000" + it.value[0].subfuncao).direita(3), 
    programa: it.value[0].programa, 
    acao: it.value[0].acao,
    naturezaDespesa: it.value[0].naturezaDespesa, 
    descricaoNaturezaDespesa: it.value[0].descricaoNaturezaDespesa,
    valor: it.value.valor.sum(),
    isCredito: it.value[0].isCredito,
    listaRecursos: agrupar.equals("SIM") ? it.value.listaRecursos.groupBy{ i -> i.recurso }.collect{ j-> 
      aux = j.value.flatten();
      [recurso: aux[0].recurso, 
       descricao: aux[0].descricao, 
       superavit: aux[0].superavit, 
       valor: aux.sum{ k -> k.valor }
      ]} : it.value.listaRecursos.flatten(),
    total: it.value[0].total,
    siaficIdentificacao: it.value[0].siaficIdentificacao,
    listaAssinaturas: it.value[0].listaAssinaturas
  ]}

dados.each{ i ->
  imprimir "i: $i"
  fonte.inserirLinha(i)
}

retornar fonte;
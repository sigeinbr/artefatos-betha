/*NEEMIAS*/

utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
  idCred: Esquema.caracter,
  entId: Esquema.caracter,
  entNome: Esquema.caracter,
  fundamento: Esquema.caracter,
  lei: Esquema.caracter,
  tipo: Esquema.caracter,
  dotacao: Esquema.caracter,
  descricaoDotacao: Esquema.caracter, //fazer
  data: Esquema.caracter,
  tipoMov: Esquema.caracter,
  origem: Esquema.caracter,
  valor: Esquema.numero,
  valorAdicionar: Esquema.numero,
  valorSubtrair: Esquema.numero,
  numDesp: Esquema.caracter,
  projAtiv: Esquema.caracter,
  elemento: Esquema.caracter,
  recurso: Esquema.caracter,
  orgao: Esquema.caracter, //fazer
  nomeOrgao: Esquema.caracter,//fazer
  unidade: Esquema.caracter,//fazer
  nomeUnidade: Esquema.caracter,//fazer
  
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  listaResumos:Esquema.lista(
    Esquema.objeto([
      origem: Esquema.caracter,
      valor: Esquema.numero
    ]))
]
fonte = Dados.dinamico.v2.novo(esquema);
/*PARAMETROS*/
p_entidade = parametros.p_entidade.valor;
p_dataInicial  = parametros.p_dataInicial.valor;
p_dataFinal  = parametros.p_dataFinal.valor;
p_exercicio = parametros.p_exercicio.valor;
p_atoAbertura  = parametros.p_atoAbertura.valor?:nulo;
p_recurso  = parametros.p_recurso.valor?:nulo;
p_tipoCredito = parametros.p_tipoCredito?.valor?:nulo;
p_assinatura = parametros.p_assinatura?.valor?:"";
p_origem = parametros.p_origem?.selecionados?.valor?:"";
se(p_dataInicial!=nulo){
  p_dataInicial = p_dataInicial.formatar("yyyy-MM-dd");
}
se(p_dataFinal!=nulo){
  p_dataFinal = p_dataFinal.formatar("yyyy-MM-dd");
}
se(p_entidade!=nulo){
  entidadeAssinatura = p_entidade.split(',')[0]
  p_entidade = ("" + p_entidade).expressao(~/[\[\]]/).substituirPor("");
}
se(p_atoAbertura!=nulo){p_atoAbertura = ("" + p_atoAbertura).expressao(~/[\[\]]/).substituirPor("");}
se(p_recurso!=nulo){p_recurso = ("" + p_recurso).expressao(~/[\[\]]/).substituirPor("");}
se(p_origem!=nulo){p_origem = ("" + p_origem).expressao(~/[\[\]]/).substituirPor("");}
se(p_tipoCredito!=nulo){
  p_tipoCredito = ("'" + p_tipoCredito).expressao(~/[\[\]]/).substituirPor("'");
  p_tipoCredito = p_tipoCredito.substituir(",", "','");
  p_tipoCredito = p_tipoCredito+"'";
}

/*CONFIG DAS FORMATACOES*/
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idNatureza = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"}
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}
idOrganograma         = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"}
mascaraNatureza = utilitarios.formatacaoMascara(idNatureza);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
mascaraOrganograma         = utilitarios.formatacaoMascara(idOrganograma);

mapaPropostas = [:];
mapaRecursos = [:];
mapaOrigens = [:];
mapaRecursosOrigens = [:];
listaResumos = [];
mapaResumos = [:];
idsPropostas = "0";
valorAdicionar = 0
valorSubtrair = 0

//Propostas das alterações
criteriosPropostas = "creditoOrcamentario.exercicio.ano = $p_exercicio"
se(p_dataInicial!=nulo){
  criteriosPropostas+=" and creditoOrcamentario.dataSancao >= $p_dataInicial";
}
se(p_dataFinal!=nulo){
  criteriosPropostas+=" and creditoOrcamentario.dataSancao <= $p_dataFinal";
}
se(p_entidade!=nulo){
  criteriosPropostas+=" and creditoOrcamentario.despesa.entidade.id in ($p_entidade)";
}
se(p_atoAbertura!=nulo){
  criteriosPropostas+=" and propostaOrcamentaria.atoAbertura.id in ($p_atoAbertura)";
}
se(p_tipoCredito!=nulo){
  criteriosPropostas+=" and creditoOrcamentario.via in ($p_tipoCredito)";
}
imprimir "criteriosPropostas: $criteriosPropostas"
fonteCreditoPropostaOrcamentaria = Dados.contabilidade.v1.creditoPropostaOrcamentaria;
dadosCreditoPropostaOrcamentaria = fonteCreditoPropostaOrcamentaria.busca(campos: "propostaOrcamentaria(id, atoAutorizativo(numero, dataSancao), atoAbertura(numero, dataSancao,tipo.descricao)), creditoOrcamentario(id)", criterio: criteriosPropostas)

percorrer (dadosCreditoPropostaOrcamentaria) { prop ->
  idCredito = prop.creditoOrcamentario.id;
  idsPropostas += ", " + idCredito;
  fundamento= prop.propostaOrcamentaria.atoAbertura.tipo.descricao+ " N° "+ prop.propostaOrcamentaria.atoAbertura.numero +"/"+ (""+ Datas.ano(prop.propostaOrcamentaria.atoAbertura.dataSancao)).direita(2);
  lei= prop.propostaOrcamentaria.atoAutorizativo.numero +"/"+ (""+Datas.ano(prop.propostaOrcamentaria.atoAutorizativo.dataSancao)).direita(2);
  
  chavePropostas = [
    idCredito: idCredito
  ];
  mapaPropostas[chavePropostas] = [
    fundamento: fundamento,
    lei: lei,
  ];
}
//Fim propostas

//Recursos das propostas
criteriosRecursos = "creditoOrcamentario.exercicio.ano = $p_exercicio"
se(p_entidade!=nulo){
  criteriosRecursos+=" and creditoOrcamentario.despesa.entidade.id in ($p_entidade)";
}
se(p_tipoCredito!=nulo){
  criteriosRecursos+=" and creditoOrcamentario.via in ($p_tipoCredito)";
}    
se(p_recurso!=nulo){
  criteriosRecursos+=" and recursoVinculo.recurso.id in ($p_recurso)";
}
imprimir "criteriosRecursos: $criteriosRecursos"
camposRecursos = "recursoVinculo(valor, recurso(numero, descricao)), creditoOrcamentario(id, dataSancao, via, despesa(id, organograma(organogramaPai(numero,descricao),numero,descricao), funcao(numero), subfuncao(numero), programa(numero), acao(numero), numero, entidade(id, nome), natureza(numero, descricao)), id)";
fonteRecursos = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
dadosRecursos = fonteRecursos.busca(campos: camposRecursos,criterio: criteriosRecursos)

percorrer(dadosRecursos){ re->
  se(!mapaPropostas[[idCredito: re.creditoOrcamentario.id]]){
    continuar()
  }
  dataS = re.creditoOrcamentario.dataSancao;
  
  recurso = re?.recursoVinculo?.recurso?.numero?:""
  se(recurso!=""){
    recurso = utilitarios.formatarCampo(mascaraRecurso, (""+recurso)) + 
      "-" + re?.recursoVinculo?.recurso?.descricao?:"";
  }
  
  elemento = utilitarios.formatarCampo(mascaraNatureza, (""+re.creditoOrcamentario.despesa.natureza.numero));
  se(re.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR"){tipo = "Suplementar";}
  se(re.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_ESPECIAL"){tipo = "Especial";}
  se(re.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO"){tipo = "Extraordinário";}
  
  entId = re.creditoOrcamentario.despesa.entidade.id;
  
  orgao = utilitarios.formatarCampo(mascaraOrganograma, re.creditoOrcamentario.despesa.organograma.organogramaPai.numero)
  nomeOrgao = re.creditoOrcamentario.despesa.organograma.organogramaPai.descricao
  unidade = utilitarios.formatarCampo(mascaraOrganograma,re.creditoOrcamentario.despesa.organograma.numero)
  nomeUnidade = re.creditoOrcamentario.despesa.organograma.descricao
    
  chaveRecurso = [idRecurso: re.id];
  mapaRecursos[chaveRecurso] = [
    recurso: recurso,
    idCredito: re.creditoOrcamentario.id,
    entId: entId,
    entNome: re.creditoOrcamentario.despesa.entidade.nome,
    projAtiv: re.creditoOrcamentario.despesa.acao.numero,
    dotacao: utilitarios.formatarCampo(mascaraOrganograma, (""+re.creditoOrcamentario.despesa.organograma.numero))+"."+Caracteres.direita("00"+re.creditoOrcamentario.despesa.funcao.numero,2)
    +"."+Caracteres.direita("000"+re.creditoOrcamentario.despesa.subfuncao.numero,3)+"."+Caracteres.direita("0000"+re.creditoOrcamentario.despesa.programa.numero,4)
    +"."+Caracteres.direita("0000"+re.creditoOrcamentario.despesa.acao.numero,4),
    descricaoDotacao: re.creditoOrcamentario.despesa.natureza.descricao,
    tipo: tipo,
    data: dataS,
    tipoMov: "Adicionar",
    valor: re.recursoVinculo.valor,
    numDesp: re.creditoOrcamentario.despesa.numero,
    elemento: elemento,
    orgao: orgao,
    nomeOrgao: nomeOrgao,
    unidade: unidade,
    nomeUnidade: nomeUnidade
  ];
}
//Fim Recurso

//Origens dos créditos
criteriosOrigens = "creditoOrcamentario.exercicio.ano = $p_exercicio"
criteriosOrigens += " and origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento not in ('ANULACAO_DOTACAO', 'EXCESSO_ARRECADACAO', 'RECURSOS_ORIUNDOS_CREDITO', 'SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR', 'RESERVA_CONTINGENCIA')"
se(p_entidade!=nulo){
  criteriosOrigens+=" and (despesa.entidade.id in ($p_entidade) or creditoOrcamentario.despesa.entidade.id in ($p_entidade))";
}  
se(p_tipoCredito!=nulo){
  criteriosOrigens+=" and creditoOrcamentario.via in ($p_tipoCredito)";
}
se(p_origem!=""){
  criteriosOrigens+=" and origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.id in ($p_origem)";
}

imprimir "criteriosOrigens: $criteriosOrigens"
camposOrigens = "id, despesa(entidade(id, nome)), creditoOrcamentario(id, despesa(organograma(organogramaPai(numero,descricao), numero, descricao), entidade(id, nome), id, numero, acao(numero), natureza(numero)), via, dataSancao), origemCreditoOrcamentarioExercicio(origemCreditoOrcamentario(descricao)), valor";
fonteOrigensCreditosOrcamentariosVinculos = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
dadosOrigensCreditosOrcamentariosVinculos = fonteOrigensCreditosOrcamentariosVinculos.busca(campos: camposOrigens,criterio: criteriosOrigens)

percorrer (dadosOrigensCreditosOrcamentariosVinculos) { oC ->
  se(!mapaPropostas[[idCredito: oC.creditoOrcamentario.id]]){
    continuar()
  }
  
  se(oC.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR"){
    tipo = "Suplementar";
  }senao{
    se(oC.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_ESPECIAL"){
      tipo = "Especial";
    }senao{
      se(oC.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO"){
        tipo = "Extraordinário";
      }
    }
  }
  entId = oC.creditoOrcamentario?.despesa?.entidade?.id?: oC.despesa.entidade.id;
  entNome = oC.creditoOrcamentario?.despesa?.entidade?.nome?:oC.despesa.entidade.nome;
  
  orgao = utilitarios.formatarCampo(mascaraOrganograma, oC.creditoOrcamentario.despesa.organograma.organogramaPai.numero)
  nomeOrgao = oC.creditoOrcamentario.despesa.organograma.organogramaPai.descricao
  unidade = utilitarios.formatarCampo(mascaraOrganograma,oC.creditoOrcamentario.despesa.organograma.numero)
  nomeUnidade = oC.creditoOrcamentario.despesa.organograma.descricao
  
  chaveOrigens = [
    idOrigem: oC.id
  ];
  mapaOrigens[chaveOrigens] = [
    idCredito: oC.creditoOrcamentario.id,
    entId: entId,
    entNome: entNome,
    tipo: tipo,
    dotacao: "",
    descricaoDotacao: "",
    data: oC.creditoOrcamentario.dataSancao,
    tipoMov: "Subtrair",
    origem: oC.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao,
    valor: oC.valor,
    numDesp: "",
    projAtiv: "",
    elemento: "",
    orgao: orgao,
    nomeOrgao: nomeOrgao,
    unidade: unidade,
    nomeUnidade: nomeUnidade,
    inserir: 's'
  ];
  
  //Monta o resumo dinâmico
  chaveResumos = [
    origem: oC.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao
  ];
  se(mapaResumos[chaveResumos]){
    mapaResumos[chaveResumos].valor += oC.valor
  }senao{
    mapaResumos[chaveResumos] = [
      valor: oC.valor
    ];
  }
}
imprimir "Mapa origens: $mapaOrigens"
//Fim das origens

//Encontra os recursos das origens
criterioRecursosOrigens = "origemCreditoOrcamentarioVinculo.creditoOrcamentario.exercicio.ano = $p_exercicio"
criterioRecursosOrigens += " and origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ('ANULACAO_DOTACAO', 'EXCESSO_ARRECADACAO', 'RECURSOS_ORIUNDOS_CREDITO', 'SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR', 'RESERVA_CONTINGENCIA')"
se(p_entidade!=nulo){
  criterioRecursosOrigens+=" and (origemCreditoOrcamentarioVinculo.despesa.entidade.id in ($p_entidade) or origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.id in ($p_entidade))";
}
se(p_tipoCredito!=nulo){
  criterioRecursosOrigens+=" and origemCreditoOrcamentarioVinculo.creditoOrcamentario.via in ($p_tipoCredito)";
}    
se(p_recurso!=nulo){
  criterioRecursosOrigens+=" and recursoVinculo.recurso.id in ($p_recurso)";
}
se(p_origem!=""){
  criterioRecursosOrigens+=" and origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.id in ($p_origem)";
}
imprimir "criterioRecursosOrigens: $criterioRecursosOrigens"
fonteRecursosOrigens = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
dadosRecursosOrigens = fonteRecursosOrigens.busca(criterio: criterioRecursosOrigens,campos: "id, recursoVinculo(entidade(id, nome), valor, recurso(numero, descricao)), origemCreditoOrcamentarioVinculo(id, despesa(id, organograma(numero), funcao(numero), subfuncao(numero), programa(numero), acao(numero), numero, entidade(id, nome), natureza(numero,descricao)), creditoOrcamentario(id, dataSancao, via, despesa(entidade(id,nome))), origemCreditoOrcamentarioExercicio(origemCreditoOrcamentario(descricao, enquadramento)))")

percorrer (dadosRecursosOrigens) { recO ->
   se(!mapaPropostas[[idCredito: recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.id]]){
    continuar()
  }
  se(recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR"){
    tipo = "Suplementar";
  }senao{
    se(recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_ESPECIAL"){
      tipo = "Especial";
    }senao{
      se(recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO"){
        tipo = "Extraordinário";
      }
    }
  }
  se(recO.origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento == 'SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR'){
    numDesp = "";
    entId = recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.id;
    entNome = recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.nome;
    projAtiv = "";
    elemento = "";
  }senao{
    numDesp = recO.origemCreditoOrcamentarioVinculo.despesa.numero==0?'':recO.origemCreditoOrcamentarioVinculo.despesa.numero;
    //ALTERADO ENTID E ENTNOME DE ACORDO COM O CI-73815
    entId = recO.origemCreditoOrcamentarioVinculo?.despesa?.entidade?.id?:recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.id;
    entNome = recO.origemCreditoOrcamentarioVinculo?.despesa?.entidade?.nome?:recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.nome;
    
    projAtiv = recO.origemCreditoOrcamentarioVinculo.despesa.acao.numero;
    elemento = utilitarios.formatarCampo(mascaraNatureza, (""+recO.origemCreditoOrcamentarioVinculo.despesa.natureza.numero));
  }
  recurso = utilitarios.formatarCampo(mascaraRecurso, (""+recO.recursoVinculo.recurso.numero))+"-"+recO.recursoVinculo.recurso.descricao;
  
  orgao = recO.origemCreditoOrcamentarioVinculo?.despesa?.organograma?.organogramaPai?.numero?:recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.organograma.organogramaPai.numero;
  orgao = utilitarios.formatarCampo(mascaraOrganograma, orgao)
  nomeOrgao = recO.origemCreditoOrcamentarioVinculo?.despesa?.organograma?.organogramaPai?.descricao?:recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.organograma.organogramaPai.descricao;
  
  unidade = recO.origemCreditoOrcamentarioVinculo?.despesa?.organograma?.numero?:recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.organograma.numero;
  unidade = utilitarios.formatarCampo(mascaraOrganograma,unidade)
  nomeUnidade = recO.origemCreditoOrcamentarioVinculo?.despesa?.organograma?.descricao?:recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.organograma.descricao;
  
  chaveRecursosOrigens = [
    idRec: recO.id
  ];
  mapaRecursosOrigens[chaveRecursosOrigens] = [
    idCredito: recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.id,
    entId: entId,
    entNome: entNome,
    tipo: tipo,
    dotacao: recO.origemCreditoOrcamentarioVinculo.despesa.organograma.numero?
    utilitarios.formatarCampo(mascaraOrganograma, (""+recO.origemCreditoOrcamentarioVinculo.despesa.organograma.numero))+"."+Caracteres.direita("00"+recO.origemCreditoOrcamentarioVinculo.despesa.funcao.numero,2)+"."
    +Caracteres.direita("000"+recO.origemCreditoOrcamentarioVinculo.despesa.subfuncao.numero,3)+"."+Caracteres.direita("0000"+recO.origemCreditoOrcamentarioVinculo.despesa.programa.numero,4)
    +"."+Caracteres.direita("0000"+recO.origemCreditoOrcamentarioVinculo.despesa.acao.numero,4):"",
    descricaoDotacao: recO.origemCreditoOrcamentarioVinculo.despesa.natureza.descricao,
    data: recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao,
    tipoMov: "Subtrair",
    origem: recO.origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao,
    valor: recO.recursoVinculo.valor,
    numDesp: numDesp,
    projAtiv: projAtiv,
    elemento: elemento,
    recurso: recurso,
    orgao: orgao,
    nomeOrgao: nomeOrgao,
    unidade: unidade,
    nomeUnidade: nomeUnidade
  ];
  //Monta o resumo dinâmico
  chaveResumos = [
    origem: recO.origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao
  ];
  se(mapaResumos[chaveResumos]){
    mapaResumos[chaveResumos].valor += recO.recursoVinculo.valor
  }senao{
    mapaResumos[chaveResumos] = [
      valor: recO.recursoVinculo.valor
    ];
  }
}

// INFORMAÇÕES SOBRE A ASSINATURA
fonteAssinaturas    = Dados.contabilidade.v1.assinatura;
camposAssinatura    = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)";
se(p_assinatura!=nulo){
  se(p_entidade!=nulo){
    criteriosAssinantes = "entidade.id = $entidadeAssinatura and grupoConfiguracaoAssinatura.descricao = '$p_assinatura'";
  }senao{
    criteriosAssinantes = "entidade.id = $entId and grupoConfiguracaoAssinatura.descricao = '$p_assinatura'";
  }
  ordenacaoAssinatura = "assinante.ordem asc"
  fonteAssinaturas    = fonteAssinaturas.busca(campos:camposAssinatura, criterio: criteriosAssinantes, ordenacao: ordenacaoAssinatura);
  listaAssinaturas    = [] 
  percorrer(fonteAssinaturas){ assinatura ->               	
    listaAssinaturas << [
      nome: assinatura.assinante.nome,
      cpf: assinatura.assinante.cpfFormatado,
      funcao: assinatura.assinante.funcao, 
      complemento: assinatura.assinante.complemento
    ];
  }
}
//Conversão em lista e total dos resumos
totalResumo = 0;
mapaResumos.each{ k,v ->
  totalResumo += v.valor;
  listaResumos << [
    origem: k.origem,
    valor: v.valor
  ];
}
listaResumos << [
  origem: "Total: ",
  valor: totalResumo
];
//somar os valores
valorAdicionar = 0
valorSubtrair = 0
mapaRecursos.each{ k, v ->
  se(v.tipoMov == "Adicionar"){
    valorAdicionar += v.valor
  }senao{
    valorSubtrair +=v.valor
  }
}
mapaOrigens.each{ k, v ->
  se(v.tipoMov == "Adicionar"){
    valorAdicionar += v.valor
  }senao{
    valorSubtrair +=v.valor
  }
}
mapaRecursosOrigens.each{ k, v ->
  se(v.tipoMov == "Adicionar"){
    valorAdicionar += v.valor
  }senao{
    valorSubtrair +=v.valor
  }
}

//Início da inserção a fonte
mapaRecursos.each{ k,v ->
  fundamento = mapaPropostas[[idCredito: v.idCredito]].fundamento;
  lei = mapaPropostas[[idCredito: v.idCredito]].lei;
  fonte.inserirLinha([
    idCred: v.idCredito,
    entId: v.entId,
    entNome: v.entNome,
    fundamento: fundamento,
    lei: lei,
    tipo: v.tipo,
    dotacao: v.dotacao,
    descricaoDotacao: v.descricaoDotacao,
    data: v.data.formatar("dd/MM/yyyy"),
    tipoMov: v.tipoMov,
    origem: "",
    projAtiv: v.projAtiv,
    valor: v.valor,
    valorAdicionar: valorAdicionar,
    valorSubtrair: valorSubtrair,
    numDesp: v.numDesp,
    elemento: v.elemento,
    recurso: v.recurso,
    orgao: v.orgao,
    nomeOrgao: v.nomeOrgao,
    unidade: v.unidade,
    nomeUnidade: v.nomeUnidade,
    listaResumos: listaResumos,
    listaAssinaturas: listaAssinaturas 
  ]);
}
//Inserção das origens sem despesa
mapaOrigens.each{ k,v ->
  fundamento = mapaPropostas[[idCredito: v.idCredito]].fundamento;
  lei = mapaPropostas[[idCredito: v.idCredito]].lei;
  fonte.inserirLinha([
    idCred: v.idCredito,
    entId: v.entId,
    entNome: v.entNome,
    fundamento: fundamento,
    lei: lei,
    tipo: v.tipo,
    dotacao: "",
    descricaoDotacao: "",
    data: v.data.formatar("dd/MM/yyyy"),
    tipoMov: v.tipoMov,
    origem: v.origem,
    projAtiv: v.projAtiv,
    valor: v.valor,
    valorAdicionar: valorAdicionar,
    valorSubtrair: valorSubtrair,
    numDesp: "",
    elemento: "",
    recurso: "",
    orgao: v.orgao,
    nomeOrgao: v.nomeOrgao,
    unidade: v.unidade,
    nomeUnidade: v.nomeUnidade,
    listaResumos: listaResumos,
    listaAssinaturas: listaAssinaturas 
  ]);
}
mapaRecursosOrigens.each{ k,v ->
  
  imprimir "$k -> $v"
  fundamento = mapaPropostas[[idCredito: v.idCredito]].fundamento;
  lei = mapaPropostas[[idCredito: v.idCredito]].lei;
  fonte.inserirLinha([
    idCred: v.idCredito,
    entId: v.entId,
    entNome: v.entNome,
    fundamento: fundamento,
    lei: lei,
    tipo: v.tipo,
    dotacao: v.dotacao,
    descricaoDotacao: v.descricaoDotacao,
    data: v.data.formatar("dd/MM/yyyy"),
    tipoMov: v.tipoMov,
    origem: v.origem,
    projAtiv: v.projAtiv,
    valor: v.valor,
    valorAdicionar: valorAdicionar,
    valorSubtrair: valorSubtrair,
    numDesp: v.numDesp,
    elemento: v.elemento,
    recurso: v.recurso,
    orgao: v.orgao,
    nomeOrgao: v.nomeOrgao,
    unidade: v.unidade,
    nomeUnidade: v.nomeUnidade,
    listaResumos: listaResumos,
    listaAssinaturas: listaAssinaturas 
  ]);
}
retornar fonte;
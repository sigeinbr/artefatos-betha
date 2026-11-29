// Alterado por pedro.correa em 23/01/2026 com base no ticket 60521 - ao filtrar o relatório por origens é filtrado apenas subtrações e adições não é filtrado
// Alterado por pedro.correa em 05/06/2026 com base no ticket 64634 - adicionado filtro baseado na checkbox de "Não considera para os limites de alterações orçamentárias"
// Alterado por pedro.correa em 31/08/2026 com base no ticket 68715 - separando nos totalizadores de subtração as origens de "Anulação de crédito" das origens de "Crédito suplementar"

utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
  idCred: Esquema.caracter,
  entId: Esquema.caracter,
  entNome: Esquema.caracter,
  fundamento: Esquema.caracter,
  lei: Esquema.caracter,
  tipo: Esquema.caracter,
  dotacao: Esquema.caracter,
  data: Esquema.data,
  tipoMov: Esquema.caracter,
  origem: Esquema.caracter,
  valor: Esquema.numero,
  numDesp: Esquema.caracter,
  projAtiv: Esquema.caracter,
  elemento: Esquema.caracter,
  recurso: Esquema.caracter,
  origemNaoSubtracao: Esquema.caracter,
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
    ])),
  listaResumoRecursos: Esquema.lista(
    Esquema.objeto([
      recurso: Esquema.caracter,
      adicoes: Esquema.numero,
      subtracoes: Esquema.numero,
      diferenca: Esquema.numero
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
p_desconsideraLimite = parametros.p_desconsideraLimite.selecionado.valor;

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

//Propostas das alterações
criteriosPropostas = "creditoOrcamentario.exercicio.ano = $p_exercicio and creditoOrcamentario.dataSancao is not null"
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

fonteCreditoPropostaOrcamentaria = Dados.contabilidade.v1.creditoPropostaOrcamentaria;
camposCreditoPropostaOrcamentaria = "propostaOrcamentaria(id, atoAutorizativo(numero, dataSancao), atoAbertura(numero, dataSancao,tipo.descricao)), creditoOrcamentario(id, desconsideraLimite)"
dadosCreditoPropostaOrcamentaria = fonteCreditoPropostaOrcamentaria.busca(campos:camposCreditoPropostaOrcamentaria, criterio:criteriosPropostas)

percorrer (dadosCreditoPropostaOrcamentaria) { prop ->
  //filtrando com base na checkbox de "Não considerar para os limites de alterações orçamentárias"
  se(p_desconsideraLimite == "NAO" && prop.creditoOrcamentario.desconsideraLimite == true){
    continuar()
  }
  se(p_desconsideraLimite == "APENAS" && prop.creditoOrcamentario.desconsideraLimite == false){
    continuar()
  }
  
  idCredito = prop.creditoOrcamentario.id;
  idsPropostas += ", " + idCredito;
  fundamento= prop.propostaOrcamentaria.atoAbertura.tipo.descricao+ " "+ prop.propostaOrcamentaria.atoAbertura.numero +"/"+ (""+ Datas.ano(prop.propostaOrcamentaria.atoAbertura.dataSancao)).direita(2);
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

camposRecursos = "recursoVinculo(valor, recurso(numero, descricao)), creditoOrcamentario(id, dataSancao, via, despesa(id, organograma(numero), funcao(numero), subfuncao(numero), programa(numero), acao(numero), numero, entidade(id, nome), natureza(numero)), id)";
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
    tipo: tipo,
    data: dataS,
    tipoMov: "Adicionar",
    valor: re.recursoVinculo.valor,
    numDesp: re.creditoOrcamentario.despesa.numero,
    elemento: elemento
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

camposOrigens = "id, despesa(entidade(id, nome)), creditoOrcamentario(id, despesa(entidade(id, nome), id, numero, acao(numero), natureza(numero)), via, dataSancao), origemCreditoOrcamentarioExercicio(origemCreditoOrcamentario(descricao)), valor";
fonteOrigensCreditosOrcamentariosVinculos = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
dadosOrigensCreditosOrcamentariosVinculos = fonteOrigensCreditosOrcamentariosVinculos.busca(campos:camposOrigens, criterio:criteriosOrigens)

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
  entNome = oC.creditoOrcamentario?.despesa?.entidade?.nome?:oC.recursoVinculo.entidade.nome;
  chaveOrigens = [
    idOrigem: oC.id
  ];
  mapaOrigens[chaveOrigens] = [
    idCredito: oC.creditoOrcamentario.id,
    entId: entId,
    entNome: entNome,
    tipo: tipo,
    dotacao: "",
    data: oC.creditoOrcamentario.dataSancao,
    tipoMov: "Subtrair",
    origem: oC.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao,
    origemNaoSubtracao: oC.origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ["OPERACAO_CREDITO"] ? "S" : "N",
    valor: oC.valor,
    numDesp: "",
    projAtiv: "",
    elemento: "",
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

fonteRecursosOrigens = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
camposRecursosOrigens = "id, recursoVinculo(entidade(id, nome), valor, recurso(numero, descricao)), origemCreditoOrcamentarioVinculo(id, despesa(id, organograma(numero), funcao(numero), subfuncao(numero), programa(numero), acao(numero), numero, entidade(id, nome), natureza(numero)), creditoOrcamentario(id, dataSancao, via, despesa(entidade(id,nome))), origemCreditoOrcamentarioExercicio(origemCreditoOrcamentario(descricao, enquadramento)))"
dadosRecursosOrigens = fonteRecursosOrigens.busca(campos:camposRecursosOrigens, criterio:criterioRecursosOrigens)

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
    entId = recO.recursoVinculo.entidade.id;
    entNome = /*recO.origemCreditoOrcamentarioVinculo?.despesa?.entidade?.nome?:*/recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.nome;
    projAtiv = "";
    elemento = "";
  }senao{
    numDesp = recO.origemCreditoOrcamentarioVinculo.despesa.numero==0?'':recO.origemCreditoOrcamentarioVinculo.despesa.numero;
    //ALTERADO ENTID E ENTNOME DE ACORDO COM O CI-73815
    entId = recO.origemCreditoOrcamentarioVinculo?.despesa?.entidade?.id?:recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.id;
    entNome = recO.origemCreditoOrcamentarioVinculo?.despesa?.entidade?.nome?:recO.origemCreditoOrcamentarioVinculo?.creditoOrcamentario?.despesa?.entidade?.nome?:recO.recursoVinculo.entidade.nome;
    
    projAtiv = recO.origemCreditoOrcamentarioVinculo.despesa.acao.numero;
    elemento = utilitarios.formatarCampo(mascaraNatureza, (""+recO.origemCreditoOrcamentarioVinculo.despesa.natureza.numero));
  }
  recurso = utilitarios.formatarCampo(mascaraRecurso, (""+recO.recursoVinculo.recurso.numero))+"-"+recO.recursoVinculo.recurso.descricao;
  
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
    data: recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao,
    tipoMov: "Subtrair",
    origem: recO.origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao,
    origemNaoSubtracao: recO.origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ["EXCESSO_ARRECADACAO", "SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR"] ? "S" : "N",
    valor: recO.recursoVinculo.valor,
    numDesp: numDesp,
    projAtiv: projAtiv,
    elemento: elemento,
    recurso: recurso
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
    se(entId!=nulo){
      criteriosAssinantes = "entidade.id = $entId and grupoConfiguracaoAssinatura.descricao = '$p_assinatura'";
    }senao{
      criteriosAssinantes = "entidade.id = 0 and grupoConfiguracaoAssinatura.descricao = '$p_assinatura'";
    }
      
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
//em caso de filtro por origem, filtrando apenas as adições relacionadas às subtrações das origens filtradas
se(p_origem != ""){
  mapaRecursos = mapaRecursos.findAll{it.value.idCredito in (mapaOrigens.collect{it.value.idCredito} + mapaRecursosOrigens.collect{it.value.idCredito})}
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
//Totalizador de Recursos
mapaResumoRecursos = [:];
mapaRecursos.each{ k,v ->
  se (mapaResumoRecursos[v.recurso]){
    mapaResumoRecursos[v.recurso].adicoes += v.valor;
    mapaResumoRecursos[v.recurso].diferenca += v.valor;
  }senao{
    mapaResumoRecursos[v.recurso] = [
      adicoes: v.valor,
      subtracoes: 0,
      diferenca: v.valor
    ]
  }
}
mapaRecursosOrigens.each{ k,v ->
  se (mapaResumoRecursos[v.recurso]){
    mapaResumoRecursos[v.recurso].subtracoes += v.valor;
    mapaResumoRecursos[v.recurso].diferenca -= v.valor;
  }senao{
    mapaResumoRecursos[v.recurso] = [
      adicoes: 0,
      subtracoes: v.valor,
      diferenca: v.valor
    ]
  }
}
listaResumoRecursos = [];
mapaResumoRecursos.each{k,v ->
  listaResumoRecursos << [
    adicoes: v.adicoes, 
    subtracoes: v.subtracoes, 
    diferenca: v.diferenca,
    recurso: k
  ];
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
    data: v.data,
    tipoMov: v.tipoMov,
    origem: "",
    origemNaoSubtracao: "N",
    projAtiv: v.projAtiv,
    valor: v.valor,
    numDesp: v.numDesp,
    elemento: v.elemento,
    recurso: v.recurso,
    listaResumos: listaResumos,
    listaAssinaturas: listaAssinaturas,
    listaResumoRecursos: listaResumoRecursos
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
    data: v.data,
    tipoMov: v.tipoMov,
    origem: v.origem,
    origemNaoSubtracao: v.origemNaoSubtracao,
    projAtiv: v.projAtiv,
    valor: v.valor,
    numDesp: "",
    elemento: "",
    recurso: "",
    listaResumos: listaResumos,
    listaAssinaturas: listaAssinaturas,
    listaResumoRecursos: listaResumoRecursos
  ]);
}
mapaRecursosOrigens.each{ k,v ->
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
    data: v.data,
    tipoMov: v.tipoMov,
    origem: v.origem,
    origemNaoSubtracao: v.origemNaoSubtracao,
    projAtiv: v.projAtiv,
    valor: v.valor,
    numDesp: v.numDesp,
    elemento: v.elemento,
    recurso: v.recurso,
    listaResumos: listaResumos,
    listaAssinaturas: listaAssinaturas,
    listaResumoRecursos: listaResumoRecursos
  ]);
}
retornar fonte;

//estranho: a fonte que trás recurso tá buscando justo os tipos de origem que não tem recurso próprio
// e a fonte de origem que não trás recurso tá puxando justo operação de crédito que tem recurso próprio

	
//também foi feito um teste com uma origem com enquadramento RECURSOS_ORIUNDOS_CREDITO e foi percebido que ela veio com um id de crédito orçamentário diferente daquele que está na proposta
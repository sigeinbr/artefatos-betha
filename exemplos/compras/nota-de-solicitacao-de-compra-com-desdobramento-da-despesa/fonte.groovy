/*Gera a definição da fonte de dados dinâmica*/
esquema = [
	id: Esquema.inteiro,
	solicitacao_id: Esquema.inteiro,
	solicitacao_entidadeGestora_id: Esquema.inteiro,
	solicitacao_entidadeGestora_nome: Esquema.caracter,    
	solicitacao_entidadeGestora_cnpj: Esquema.caracter,
	solicitacao_organograma_id: Esquema.inteiro,
	solicitacao_organograma_configuracao_descricao: Esquema.caracter,
	solicitacao_organograma_configuracao_mascara: Esquema.caracter,
	solicitacao_organograma_numero: Esquema.caracter,
	solicitacao_organograma_descricao: Esquema.caracter,
	solicitacao_localEntrega_descricao: Esquema.caracter,
	solicitacao_parametroExercicio_exercicio: Esquema.inteiro,
	solicitacao_nomeSolicitante: Esquema.caracter,
	solicitacao_codSolicitacao: Esquema.inteiro,
	solicitacao_dataSolicitacao: Esquema.data,
	solicitacao_assunto: Esquema.caracter,
	solicitacao_tipoNecessidade: Esquema.caracter,
	solicitacao_objetoSolicitacao: Esquema.caracter,
	solicitacao_justificativa: Esquema.caracter,
	solicitacao_observacao: Esquema.caracter,
	solicitacao_status: Esquema.caracter,
	solicitacao_valorTotal: Esquema.numero,
	solicitacao_quantidade: Esquema.numero,
	entidade_nome: Esquema.caracter,
    entidade_cnpj: Esquema.caracter,
	entidade_bairro: Esquema.caracter,
 	entidade_endereco: Esquema.caracter,
	entidade_complemento: Esquema.caracter,
	entidade_numero: Esquema.caracter,
	entidade_email: Esquema.caracter, 
	entidade_site: Esquema.caracter,
	entidade_cep: Esquema.caracter,
	entidade_id: Esquema.inteiro,
  	entidade_telefone: Esquema.caracter,
  	entidade_nomeEstado: Esquema.caracter,
	entidade_nomeMunicipio: Esquema.caracter,
	material_id: Esquema.inteiro,
  	material_codigo: Esquema.inteiro,
	material_grupo_descricao: Esquema.caracter,
	material_classe_descricao: Esquema.caracter,
	material_descricao: Esquema.caracter,
	material_unidadeMedida_simbolo: Esquema.caracter,
	especificacaoMaterial_id: Esquema.inteiro,
	especificacaoMaterial_descricao: Esquema.caracter,
  	especificacaoMaterial_cod_especificacao: Esquema.inteiro,
	nroItem: Esquema.inteiro,
	qtdSolicitada: Esquema.numero,
	valorUnitario: Esquema.numero,
	valorTotal: Esquema.numero,
    desdobramento: Esquema.caracter,
    fundamentoLegal: Esquema.caracter,
    justificativaValores: Esquema.caracter,
    prazoExecucao: Esquema.caracter,
    modalidade_sc: Esquema.caracter,
    numeroMaterial: Esquema.caracter,
    objDespesa: Esquema.lista(
                Esquema.objeto([
                  despesa_descricao: Esquema.caracter,
                  despesa_mascara: Esquema.caracter,
                  despesa_formatada: Esquema.caracter,
                  valorEstimado: Esquema.numero,
                  aux_numeroDespesa: Esquema.caracter,
                  aux_recurso: Esquema.caracter,
                  aux_recurso_descricao: Esquema.caracter,
                  aux_saldoDespesa: Esquema.numero,
                  aux_ordem: Esquema.inteiro,
                  aux_tipoLinha: Esquema.caracter,
                  aux_desdobramento: Esquema.caracter,
                  aux_valorTotalDesdobramento: Esquema.numero
                ])),
  assinantes: Esquema.objeto([
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    funcao: Esquema.caracter
  ])
  ];

fonte = Dados.dinamico.v2.novo(esquema);
aux_numeroDespesa = 0.0;
objDespesa = [];

/*Organiza os parâmetros recebidos;*/
p_entidadeId      = parametros.p_entidadeId.selecionados.valor?:nulo;
p_nrSolicitacao   = parametros.p_nrSolicitacao.valor?:nulo;
p_anoSolicitacao  = parametros.p_anoSolicitacao.valor?:nulo;
p_id              = parametros.p_id.valor?:nulo;
pAssinantes = parametros.pAssinantes.selecionado ?: nulo;

/*Faz o percorrer conforme parametros definidos*/
bItensSolicitacao = Dados.compras.v1.solicitacoes.itens;
fonteGruposAssinantes = Dados.contratos.v1.gruposAssinantes;


/*Configura as variáveis advindas de parâmetros de seleção múltipla*/

se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 
}

/*Declaração de demais variáveis utilizadas na lógica*/

se(!p_id){
  criteriosItens = "solicitacao.parametroExercicio.exercicio > 1800";
  
  /*Configura o parâmetro opcional de entidade*/
  
  se(p_entidadeId) {
      criteriosItens += " and solicitacao.entidade.id in ($p_entidadeId)";
  }
  
  se(p_nrSolicitacao) {
      criteriosItens += " and solicitacao.codSolicitacao = $p_nrSolicitacao";
  }
  
  se(p_anoSolicitacao) {
      criteriosItens += " and solicitacao.parametroExercicio.exercicio = $p_anoSolicitacao";
  }
} senao {
  criteriosItens = "solicitacao.id = $p_id";
}

assinantes = []
assinantes << [
  nome: "Assinatura do Responsável",
  cpfCnpj: "",
  funcao: ""
]
if(pAssinantes){
  assinantes.clear()
  fonteGruposAssinantes.busca(criterio:"grupoAssinatura.id = $pAssinantes", ordenacao:"ordem asc", campos: "ordem, grupoAssinatura(nome), responsavel(pessoa(nome), funcao)").each{ itemAssinantes ->
    assinantes << [
	  nome: itemAssinantes.responsavel.pessoa.nome.toUpperCase(),
      cpfCnpj: itemAssinantes.responsavel.pessoa.cpfCnpj,
      funcao: itemAssinantes.responsavel.funcao
    ]
  }
}
/*Lista os campos necessários no retorno da busca*/

camposItens = "id, solicitacao(id, entidadeGestora(id, nome, cnpj), organograma(id, configuracao(descricao, mascara), numero, descricao), localEntrega(descricao), parametroExercicio(exercicio), nomeSolicitante, codSolicitacao, dataSolicitacao, assunto, tipoNecessidade, objetoSolicitacao, justificativa, observacao, status, valorTotal, quantidade),entidade(nome, cnpj, bairro, endereco, complemento, numero, email, site, cep, id, telefone, nomeEstado, nomeMunicipio), material(id, codigoMaterial, grupo(descricao), classe(descricao), descricaoCompleta, unidadeMedida(simbolo)), especificacaoMaterial(id, descricaoCompleta), nroItem, qtdSolicitada, valorUnitario, valorTotal,solicitacao.camposAdicionais.padrao.desdobramento,solicitacao.camposAdicionais.padrao.fundamentoLegal,solicitacao.camposAdicionais.padrao.justificaValores,solicitacao.camposAdicionais.padrao.prazoExecucao,solicitacao.camposAdicionais.padrao.modalidade_sc, material.codigoMaterial,especificacaoMaterial.codigoEspecificacao";

/*Faz a ordenação do resultado da busca*/
aux_desdobramento = "";

ordenacaoItens = "solicitacao.entidade.id asc, solicitacao.codSolicitacao asc, solicitacao.id asc, nroItem asc";

/*Loop dos dados retornados*/

percorrer(bItensSolicitacao.busca(criterio: criteriosItens, campos: camposItens, ordenacao: ordenacaoItens)) { bItensSolicitacao ->

  /*Organiza variáveis e trata resultados*/
	
	id = bItensSolicitacao.id?:0;
	solicitacao_id = bItensSolicitacao.solicitacao.id?:0;
	solicitacao_entidadeGestora_id = bItensSolicitacao.solicitacao.entidadeGestora.id?:0;
	solicitacao_entidadeGestora_nome = bItensSolicitacao.solicitacao.entidadeGestora.nome?:"";
	solicitacao_entidadeGestora_cnpj = bItensSolicitacao.solicitacao.entidadeGestora.cnpj?:"";
	solicitacao_organograma_id = bItensSolicitacao.solicitacao.organograma.id?:"";
	solicitacao_organograma_configuracao_descricao = bItensSolicitacao.solicitacao.organograma.configuracao.descricao?:"";
	solicitacao_organograma_configuracao_mascara = bItensSolicitacao.solicitacao.organograma.configuracao.mascara?:"";
	solicitacao_organograma_numero = bItensSolicitacao.solicitacao.organograma.numero?:"";
	solicitacao_organograma_descricao = bItensSolicitacao.solicitacao.organograma.descricao?:"";
	solicitacao_localEntrega_descricao = bItensSolicitacao.solicitacao.localEntrega.descricao?:"";
	solicitacao_parametroExercicio_exercicio = bItensSolicitacao.solicitacao.parametroExercicio.exercicio?:"";
	solicitacao_nomeSolicitante = bItensSolicitacao.solicitacao.nomeSolicitante?:"";
	solicitacao_codSolicitacao = bItensSolicitacao.solicitacao.codSolicitacao?:0;
	solicitacao_dataSolicitacao = bItensSolicitacao.solicitacao.dataSolicitacao?:"";
	solicitacao_assunto = bItensSolicitacao.solicitacao.assunto?:"";
	solicitacao_tipoNecessidade = bItensSolicitacao.solicitacao.tipoNecessidade?:"";
	solicitacao_objetoSolicitacao = bItensSolicitacao.solicitacao.objetoSolicitacao?:"";
	solicitacao_justificativa = bItensSolicitacao.solicitacao.justificativa?:"";
	solicitacao_observacao = bItensSolicitacao.solicitacao.observacao?:"";
	solicitacao_status = bItensSolicitacao.solicitacao.status?:"";
	solicitacao_valorTotal = bItensSolicitacao.solicitacao.valorTotal?:0.0;
	solicitacao_quantidade = bItensSolicitacao.solicitacao.quantidade?:0.0;
	entidade_nome = bItensSolicitacao.entidade.nome?:"";
	entidade_cnpj = bItensSolicitacao.entidade.cnpj?:"";
	entidade_bairro = bItensSolicitacao.entidade.bairro?:"";
	entidade_endereco = bItensSolicitacao.entidade.endereco?:"";
	entidade_complemento = bItensSolicitacao.entidade.complemento?:"";
	entidade_numero = bItensSolicitacao.entidade.numero?:"";
	entidade_email = bItensSolicitacao.entidade.email?:"";
	entidade_site = bItensSolicitacao.entidade.site?:"";
	entidade_cep = bItensSolicitacao.entidade.cep?:"";
	entidade_id = bItensSolicitacao.entidade.id?:0;
	entidade_telefone = bItensSolicitacao.entidade.telefone?:"";
	entidade_nomeEstado = bItensSolicitacao.entidade.nomeEstado?:"";
	entidade_nomeMunicipio = bItensSolicitacao.entidade.nomeMunicipio?:"";
	material_id = bItensSolicitacao.material.id?:0;
  	material_codigo = bItensSolicitacao.material.codigoMaterial?:0;
	material_grupo_descricao = bItensSolicitacao.material.grupo.descricao?:"";
	material_classe_descricao = bItensSolicitacao.material.classe.descricao?:"";
	material_descricao = bItensSolicitacao.material.descricaoCompleta?:"";
	material_unidadeMedida_simbolo = bItensSolicitacao.material.unidadeMedida.simbolo?:"";
	especificacaoMaterial_id = bItensSolicitacao.especificacaoMaterial.id?:"";
	especificacaoMaterial_descricao = bItensSolicitacao.especificacaoMaterial.descricaoCompleta?:"";
  	especificacaoMaterial_cod_especificacao = bItensSolicitacao.especificacaoMaterial?.codigoEspecificacao?:0;
	nroItem = bItensSolicitacao.nroItem?:0;
	qtdSolicitada = bItensSolicitacao.qtdSolicitada?:0.0;
	valorUnitario = bItensSolicitacao.valorUnitario?:0.0;
	valorTotal = bItensSolicitacao.valorTotal?:0.0;  
    numeroMaterial = bItensSolicitacao?.material?.codigoMaterial?:"";
 
   auxSolicitacoes = Dados.compras.v1.solicitacoes.busca(criterio: "id = $solicitacao_id", campos: "id, camposAdicionais.padrao(modalidade_sc, desdobramento,fundamentoLegal,justificaValores,prazoExecucao)", primeiro: true);
  
  if(auxSolicitacoes.camposAdicionais?.padrao?.desdobramento){
    aux_desdobramento = auxSolicitacoes.camposAdicionais?.padrao?.desdobramento ?: ""
  }
  
  aux_fundamentoLegal = auxSolicitacoes.camposAdicionais?.padrao?.fundamentoLegal?:""; 
  aux_justificativaValores = auxSolicitacoes.camposAdicionais?.padrao?.justificaValores?:"";
  aux_prazoExecucao = auxSolicitacoes.camposAdicionais?.padrao?.prazoExecucao?:"";
  aux_modalidadesc = auxSolicitacoes.camposAdicionais?.padrao?.modalidade_sc?.descricao?:"";
  
  if(aux_desdobramento == ""){
    imprimir 'entrou'
    listDesdobramento = []
    fonteDespesa = Dados.compras.v1.solicitacaoItem.despesa;
    desdobramentosDespesas = fonteDespesa.busca(ordenacao: "numeroDespesa asc", criterio: "item.solicitacao.id = $solicitacao_id", campos: "despesa(numeroDespesa), numeroDesdobramentoDespesa").each{ itemDespesas ->
      listDesdobramento << "(Despesa ${itemDespesas.despesa.numeroDespesa}) ${itemDespesas.numeroDesdobramentoDespesa}"
    }
    aux_desdobramento = listDesdobramento.join(', ')
  }
  
  imprimir 'aux_desdobramento: ' + aux_desdobramento

  /*Despesas das Solicitações de Compra*/
  
  bDespSolicitacao = Dados.compras.v1.solicitacoes.despesas;
 
  idSolicitacao = bItensSolicitacao.solicitacao.id;
  nrSolicitacao = bItensSolicitacao.solicitacao.codSolicitacao;
  
  criteriosDespSol = "solicitacao.id = $idSolicitacao and solicitacao.codSolicitacao = $nrSolicitacao"; 
  camposDespSol = "despesa(organograma, funcao, subFuncao,acao,natureza, programa, mascaraFormatada, descricao, mascara, id, numeroDespesa,recursoContabil.numeroFormatado, recursoContabil.descricao), valorEstimado, saldoDespesa";  
  ordenacaoDespSol = "solicitacao.codSolicitacao asc";
  
    
  /*Desdobramentos por despesa: agrupa por desdobramento e soma quantidade x valor unitario (RNG001)*/
  mDesdobramentos = [:];
  Dados.compras.v1.solicitacaoItem.despesa.busca(criterio: "item.solicitacao.id = $idSolicitacao", campos: "despesa(id), numeroDesdobramentoDespesa, quantidade, solicitacaoItem(valorUnitario)").each{ itDesd ->
    if(!itDesd.numeroDesdobramentoDespesa){ return }
    sChaveDesp = "${itDesd.despesa.id}".toString();
    if(!mDesdobramentos[sChaveDesp]){ mDesdobramentos[sChaveDesp] = [:] }
    nValorDesd = Numeros.arredonda((itDesd.quantidade?:0.0) * (itDesd.solicitacaoItem?.valorUnitario?:0.0), 2);
    mDesdobramentos[sChaveDesp][itDesd.numeroDesdobramentoDespesa] = (mDesdobramentos[sChaveDesp][itDesd.numeroDesdobramentoDespesa]?:0.0) + nValorDesd;
  }

  objDespesa = [];
  nOrdemDesp = 0;
  percorrer(bDespSolicitacao.busca(criterio: criteriosDespSol, campos: camposDespSol, ordenacao: ordenacaoDespSol)) { bDespSolicitacao ->    
    objDespesa << [
      despesa_descricao: bDespSolicitacao.despesa.descricao?:"sem_descricao",
      despesa_mascara: bDespSolicitacao.despesa.mascara?:"sem_mascara",
      despesa_formatada: bDespSolicitacao.despesa.mascaraFormatada,
      valorEstimado: bDespSolicitacao.valorEstimado?:0.0,
      aux_numeroDespesa: bDespSolicitacao.despesa.numeroDespesa?:"",
      aux_recurso: bDespSolicitacao.despesa.recursoContabil.numeroFormatado?:"",
      aux_recurso_descricao: bDespSolicitacao.despesa.recursoContabil.descricao?:"sem_descricao",
      aux_saldoDespesa: bDespSolicitacao.saldoDespesa?:0.0,
      aux_ordem: (nOrdemDesp = nOrdemDesp + 1),
      aux_tipoLinha: "D",
      aux_desdobramento: "",
      aux_valorTotalDesdobramento: 0.0
    ]
    /*Registros filhos (desdobramentos) logo abaixo da dotacao; sem desdobramento nao gera linha (RNG002)*/
    mDesdobramentos["${bDespSolicitacao.despesa.id}".toString()]?.each{ sDesd, nVlr ->
      objDespesa << [
        despesa_descricao: "", despesa_mascara: "", despesa_formatada: "", valorEstimado: 0.0,
        aux_numeroDespesa: bDespSolicitacao.despesa.numeroDespesa?:"",
        aux_recurso: "", aux_recurso_descricao: "", aux_saldoDespesa: 0.0,
        aux_ordem: (nOrdemDesp = nOrdemDesp + 1),
        aux_tipoLinha: "F",
        aux_desdobramento: sDesd,
        aux_valorTotalDesdobramento: nVlr
      ]
    }
  }
  
  objDespesa = objDespesa.unique();
  
  /*Fim Despesas das Solicitações de Compra*/

 fonte.inserirLinha([
    id: id,
	solicitacao_id: solicitacao_id,
	solicitacao_entidadeGestora_id: solicitacao_entidadeGestora_id,
	solicitacao_entidadeGestora_nome: solicitacao_entidadeGestora_nome,
	solicitacao_entidadeGestora_cnpj: solicitacao_entidadeGestora_cnpj,
	solicitacao_organograma_id: solicitacao_organograma_id,
	solicitacao_organograma_configuracao_descricao: solicitacao_organograma_configuracao_descricao,
	solicitacao_organograma_configuracao_mascara: solicitacao_organograma_configuracao_mascara,
	solicitacao_organograma_numero: solicitacao_organograma_numero,
	solicitacao_organograma_descricao: solicitacao_organograma_descricao,
	solicitacao_localEntrega_descricao: solicitacao_localEntrega_descricao,
	solicitacao_parametroExercicio_exercicio: solicitacao_parametroExercicio_exercicio,
	solicitacao_nomeSolicitante: solicitacao_nomeSolicitante,
	solicitacao_codSolicitacao: solicitacao_codSolicitacao,
	solicitacao_dataSolicitacao: solicitacao_dataSolicitacao,
	solicitacao_assunto: solicitacao_assunto,
	solicitacao_tipoNecessidade: solicitacao_tipoNecessidade,
	solicitacao_objetoSolicitacao: solicitacao_objetoSolicitacao,
	solicitacao_justificativa: solicitacao_justificativa,
	solicitacao_observacao: solicitacao_observacao,
	solicitacao_status: solicitacao_status,
	solicitacao_valorTotal: solicitacao_valorTotal,
	solicitacao_quantidade: solicitacao_quantidade,
	entidade_nome: entidade_nome,
	entidade_cnpj: entidade_cnpj,
	entidade_bairro: entidade_bairro,
	entidade_endereco: entidade_endereco,
	entidade_complemento: entidade_complemento,
	entidade_numero: entidade_numero,
	entidade_email: entidade_email,
	entidade_site: entidade_site,
	entidade_cep: entidade_cep,
	entidade_id: entidade_id,
	entidade_telefone: entidade_telefone,
	entidade_nomeEstado: entidade_nomeEstado,
	entidade_nomeMunicipio: entidade_nomeMunicipio,
	material_id: material_id,
    material_codigo: material_codigo,
	material_grupo_descricao: material_grupo_descricao,
	material_classe_descricao: material_classe_descricao,
	material_descricao: material_descricao,
	material_unidadeMedida_simbolo: material_unidadeMedida_simbolo,
	especificacaoMaterial_id: especificacaoMaterial_id,
	especificacaoMaterial_descricao: especificacaoMaterial_descricao,
   	especificacaoMaterial_cod_especificacao: especificacaoMaterial_cod_especificacao,
	nroItem: nroItem,
	qtdSolicitada: qtdSolicitada,
	valorUnitario: valorUnitario,
	valorTotal: valorTotal,
   	desdobramento: aux_desdobramento,   
    fundamentoLegal: aux_fundamentoLegal,
    justificativaValores: aux_justificativaValores,
    prazoExecucao: aux_prazoExecucao,
    modalidade_sc: aux_modalidadesc,
   	numeroMaterial: numeroMaterial + "",
    objDespesa: objDespesa,
    assinantes: assinantes
]); 

}

retornar fonte;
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
  material_grupo_descricao: Esquema.caracter,
  material_classe_descricao: Esquema.caracter,
  material_descricao: Esquema.caracter,
  material_unidadeMedida_simbolo: Esquema.caracter,
  especificacaoMaterial_id: Esquema.inteiro,
  especificacaoMaterial_descricao: Esquema.caracter,
  nroItem: Esquema.inteiro,
  qtdSolicitada: Esquema.numero,
  valorUnitario: Esquema.numero,
  valorTotal: Esquema.numero,
  listaDespesas: Esquema.lista(Esquema.objeto([
    despesaDescricao: Esquema.caracter,
    despesaMascara: Esquema.caracter,
    valorEstimado: Esquema.numero
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

/*Organiza os parâmetros recebidos;*/
p_entidadeId      = parametros.p_entidadeId.selecionados.valor?:nulo;
p_nrSolicitacao   = parametros.p_nrSolicitacao.valor?:nulo;
p_anoSolicitacao  = parametros.p_anoSolicitacao.valor?:nulo;
id              = parametros.id.valor?:nulo;

/*Faz o percorrer conforme parametros definidos*/
bItensSolicitacao = Dados.compras.v1.solicitacoes.itens;

listaDespesas = [];

/*Configura as variáveis advindas de parâmetros de seleção múltipla*/

se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 
}

/*Declaração de demais variáveis utilizadas na lógica*/

criteriosItens = "solicitacao.parametroExercicio.exercicio > 1800";

/*Configura o parâmetro opcional de entidade*/

se(!id){
se(p_entidadeId) {
  criteriosItens += " and solicitacao.entidadeGestora.id in ($p_entidadeId)";
}

  se(p_nrSolicitacao) {
      criteriosItens += " and solicitacao.codSolicitacao = $p_nrSolicitacao";
  }
  
  se(p_anoSolicitacao) {
      criteriosItens += " and solicitacao.parametroExercicio.exercicio = $p_anoSolicitacao";
}
}senao{
  criteriosItens = "solicitacao.id = $id";
}
  
/*
se(p_nrSolicitacao) {
  criteriosItens += " and solicitacao.codSolicitacao = $p_nrSolicitacao";
}

se(p_anoSolicitacao) {
  criteriosItens += " and solicitacao.parametroExercicio.exercicio = $p_anoSolicitacao";
}
*/

/*Lista os campos necessários no retorno da busca*/

camposItens = "id, solicitacao(id, entidadeGestora(id, nome, cnpj), organograma(id, configuracao(descricao, mascara), numero, descricao), localEntrega(descricao), parametroExercicio(exercicio), nomeSolicitante, codSolicitacao, dataSolicitacao, assunto, tipoNecessidade, objetoSolicitacao, justificativa, observacao, status, valorTotal, quantidade),entidade(nome, cnpj, bairro, endereco, complemento, numero, email, site, cep, id, telefone, nomeEstado, nomeMunicipio), material(id, grupo(descricao), classe(descricao), descricao, unidadeMedida(simbolo)), especificacaoMaterial(id, descricao), nroItem, qtdSolicitada, valorUnitario, valorTotal";

/*Faz a ordenação do resultado da busca*/

ordenacaoItens = "solicitacao.entidadeGestora.id asc, solicitacao.codSolicitacao asc, solicitacao.id asc, nroItem asc";

/*Loop dos dados retornados*/
contSolicitacao = 0;
percorrer(bItensSolicitacao.busca(criterio: criteriosItens, campos: camposItens, ordenacao: ordenacaoItens)) { bItensSolicitacao ->
  
  /*Organiza variáveis e trata resultados*/
  
  id = bItensSolicitacao.id?:0;
  solicitacao_id = bItensSolicitacao.solicitacao.id?:0;
  solicitacao_entidadeGestora_id = bItensSolicitacao.solicitacao.entidadeGestora.id?:0;
  solicitacao_entidadeGestora_nome = bItensSolicitacao.solicitacao.entidadeGestora.nome?:"";
  solicitacao_entidadeGestora_cnpj = bItensSolicitacao.solicitacao.entidadeGestora.cnpj?:"";
  solicitacao_organograma_id = bItensSolicitacao.solicitacao.organograma.id?:0;
  solicitacao_organograma_configuracao_descricao = bItensSolicitacao.solicitacao.organograma.configuracao.descricao?:"";
  solicitacao_organograma_configuracao_mascara = bItensSolicitacao.solicitacao.organograma.configuracao.mascara?:"";
  solicitacao_organograma_numero = bItensSolicitacao.solicitacao.organograma.numero?:"";
  solicitacao_organograma_descricao = bItensSolicitacao.solicitacao.organograma.descricao?:"";
  solicitacao_localEntrega_descricao = bItensSolicitacao.solicitacao.localEntrega.descricao?:"";
  solicitacao_parametroExercicio_exercicio = bItensSolicitacao.solicitacao.parametroExercicio.exercicio?:0;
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
  material_grupo_descricao = bItensSolicitacao.material.grupo.descricao?:"";
  material_classe_descricao = bItensSolicitacao.material.classe.descricao?:"";
  material_descricao = bItensSolicitacao.material.descricao?:"";
  material_unidadeMedida_simbolo = bItensSolicitacao.material.unidadeMedida.simbolo?:"";
  especificacaoMaterial_id = bItensSolicitacao.especificacaoMaterial.id?:0;
  especificacaoMaterial_descricao = bItensSolicitacao.especificacaoMaterial.descricao?:"";
  nroItem = bItensSolicitacao.nroItem?:0;
  qtdSolicitada = bItensSolicitacao.qtdSolicitada?:0.0;
  valorUnitario = bItensSolicitacao.valorUnitario?:0.0;
  valorTotal = bItensSolicitacao.valorTotal?:0.0;
  
  
  //contSolicitacao = contSolicitacao + 1;  
  
/*------------------------------------------------------------------------------------------------------------*/  
  /*Despesas das Solicitações de Compra*/
  
  bDespSolicitacao = Dados.compras.v1.solicitacoes.despesas;
  
  idSolicitacao = bItensSolicitacao.solicitacao.id;
  nrSolicitacao = bItensSolicitacao.solicitacao.codSolicitacao;
  
  
  criteriosDespSol = "solicitacao.id = $idSolicitacao"/* and solicitacao.codSolicitacao = $nrSolicitacao"; */;
  
  camposDespSol = "despesa(descricao, mascara), valorEstimado";  
   
  despesaDescricao = "";
  despesaMascara = "";
  valorEstimado = 0.0;
  
 	percorrer(bDespSolicitacao.busca(criterio: criteriosDespSol, campos: camposDespSol)) {bDespSolicitacao ->    
		listaDespesas << [
		despesaDescricao: bDespSolicitacao.despesa.descricao?:"sem_descricao",
		despesaMascara: bDespSolicitacao.despesa.mascara?:"sem_mascara",
		valorEstimado: bDespSolicitacao.valorEstimado?:0.0,
		];
	}
	imprimir "LISTA DESPESAS>> " + listaDespesas
  
  
  /*Fim Despesas das Solicitações de Compra*/
/*------------------------------------------------------------------------------------------------------------*/
  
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
    material_grupo_descricao: material_grupo_descricao,
    material_classe_descricao: material_classe_descricao,
    material_descricao: material_descricao,
    material_unidadeMedida_simbolo: material_unidadeMedida_simbolo,
    especificacaoMaterial_id: especificacaoMaterial_id,
    especificacaoMaterial_descricao: especificacaoMaterial_descricao,
    nroItem: nroItem,
    qtdSolicitada: qtdSolicitada,
    valorUnitario: valorUnitario,
    valorTotal: valorTotal,
    listaDespesas: listaDespesas     
  ]);
  
  
  /*   imprimir "id: " +  id;
imprimir "solicitacao_id: " +  solicitacao_id;
imprimir "solicitacao_entidadeGestora_id: " +  solicitacao_entidadeGestora_id;
imprimir "solicitacao_entidadeGestora_nome: " +  solicitacao_entidadeGestora_nome;
imprimir "solicitacao_entidadeGestora_cnpj: " +  solicitacao_entidadeGestora_cnpj;
imprimir "solicitacao_organograma_id: " + solicitacao_organograma_id;
imprimir "solicitacao_organograma_configuracao_descricao: " + solicitacao_organograma_configuracao_descricao;
imprimir "solicitacao_organograma_configuracao_mascara: " + solicitacao_organograma_configuracao_mascara;
imprimir "solicitacao_organograma_numero: " + solicitacao_organograma_numero;
imprimir "solicitacao_organograma_descricao: " + solicitacao_organograma_descricao;
imprimir "solicitacao_localEntrega_descricao: " + solicitacao_localEntrega_descricao;
imprimir "solicitacao_parametroExercicio_exercicio: " + solicitacao_parametroExercicio_exercicio;
imprimir "solicitacao_nomeSolicitante: " + solicitacao_nomeSolicitante;
imprimir "solicitacao_codSolicitacao: " + solicitacao_codSolicitacao;
imprimir "solicitacao_dataSolicitacao: " + solicitacao_dataSolicitacao;
imprimir "solicitacao_assunto: " + solicitacao_assunto;
imprimir "solicitacao_tipoNecessidade: " + solicitacao_tipoNecessidade;
imprimir "solicitacao_objetoSolicitacao: " + solicitacao_objetoSolicitacao;
imprimir "solicitacao_justificativa: " + solicitacao_justificativa;
imprimir "solicitacao_observacao: " + solicitacao_observacao;
imprimir "solicitacao_status: " + solicitacao_status;
imprimir "solicitacao_valorTotal: " + solicitacao_valorTotal;
imprimir "solicitacao_quantidade: " + solicitacao_quantidade;
imprimir "entidade_nome: " + entidade_nome;
imprimir "entidade_cnpj: " + entidade_cnpj;
imprimir "entidade_bairro: " + entidade_bairro;
imprimir "entidade_endereco: " + entidade_endereco;
imprimir "entidade_complemento: " + entidade_complemento;
imprimir "entidade_numero: " + entidade_numero;
imprimir "entidade_email: " + entidade_email;
imprimir "entidade_site: " + entidade_site;
imprimir "entidade_cep: " + entidade_cep;
imprimir "entidade_id: " + entidade_id;
imprimir "entidade_telefone: " + entidade_telefone;
imprimir "entidade_nomeEstado: " + entidade_nomeEstado;
imprimir "entidade_nomeMunicipio: " + entidade_nomeMunicipio;
imprimir "material_id: " + material_id;
imprimir "material_grupo_descricao: " + material_grupo_descricao;
imprimir "material_classe_descricao: " + material_classe_descricao;
imprimir "material_descricao: " + material_descricao;
imprimir "material_unidadeMedida_simbolo: " + material_unidadeMedida_simbolo;
imprimir "especificacaoMaterial_id: " + especificacaoMaterial_id;
imprimir "especificacaoMaterial_descricao: " + especificacaoMaterial_descricao;
imprimir "nroItem: " + nroItem;
imprimir "qtdSolicitada: " + qtdSolicitada;
imprimir "valorUnitario: " + valorUnitario;
imprimir "valorTotal: " + valorTotal;
imprimir "despesa_descricao: " + despesa_descricao;
imprimir "despesa_mascara: " + despesa_mascara;
imprimir "valorEstimado: " +  valorEstimado;*/    
} 


retornar fonte;
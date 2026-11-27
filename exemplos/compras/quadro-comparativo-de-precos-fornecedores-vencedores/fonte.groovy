esquema = [  
  id: Esquema.inteiro,
  numeroProcesso: Esquema.inteiro,
  dataProcesso: Esquema.inteiro,
  anoLicitacao: Esquema.inteiro,
  objeto: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  formaContratacao_numeroSequencial: Esquema.inteiro, 	
  formaContratacao_modalidade_sigla: Esquema.caracter,
  entidade_nome: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone:Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  formaContratacao_modalidade_descricao: Esquema.caracter,
  membroComissao_responsavel_pessoa_nome: Esquema.caracter,
  membroComissao_atribuicao: Esquema.caracter,
  
  itens: Esquema.lista(Esquema.objeto([
    item_numero: Esquema.inteiro,
  	item_material_descricao: Esquema.caracter,
  	item_id: Esquema.inteiro,
    
    participantes: Esquema.lista(Esquema.objeto([
      participante_fornecedor_pessoa_nome: Esquema.caracter,
      marca: Esquema.caracter,
      quantidade: Esquema.numero,
      item_material_unidadeMedida_simbolo: Esquema.caracter,
      valorUnitarioPercentual: Esquema.numero,
      valorTotal: Esquema.numero,
      participanteClassificacao_classificacao: Esquema.inteiro,
      participanteClassificacao_situacao: Esquema.caracter,
      participante_declaracaoMPE: Esquema.caracter,
      item_tipoParticipacao: Esquema.caracter
    ]))
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

p_processoAno = parametros.p_processoAno.selecionado.valor?:nulo;
p_entidade = parametros.p_entidade.selecionados.valor?:nulo;
p_fornecedor = parametros.p_fornecedores.selecionados?.valor?:nulo;
p_itens = parametros.p_itens.selecionados?.valor?:nulo;

entidade_nome = "";
entidade_cnpj = "";
entidade_bairro = "";
entidade_endereco = "";
entidade_cep = "";
entidade_numero = "";
entidade_telefone = "";
entidade_email = "";
entidade_site = "";
entidade_nomeEstado = "";
entidade_nomeMunicipio = "";
numeroProcesso = 0;
dataProcesso = 0;
objeto = "";
formaContratacao_modalidade_descricao = "";
formaContratacao_modalidade_sigla = "";
formaContratacao_numeroSequencial = "";
membroComissao_responsavel_pessoa_nome  = "";
membroComissao_atribuicao =  "";
id = 0;

bParticipantesItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
  
if(p_entidade) { 
  p_entidade = ("" + p_entidade).expressao(~/[\[\]]/).substituirPor(""); 
}

if(p_fornecedor) { 
  p_fornecedor = ("" + p_fornecedor).expressao(~/[\[\]]/).substituirPor(""); 
}

if(p_itens) { 
  p_itens = ("" + p_itens).expressao(~/[\[\]]/).substituirPor(""); 
}

camposParticipantesItens = "id,marca,entidade(id,nome, endereco, numero, bairro, nomeMunicipio, nomeEstado, cep, cnpj, telefone,email, site),processoAdministrativo(id,numeroProcesso,dataProcesso,objeto,parametroExercicio(exercicio),formaContratacao(numeroSequencial, anoSequencial, modalidade(descricao, sigla),membroComissao(atribuicao,responsavel(pessoa(nome))))),participanteClassificacao(classificacao,situacao,itemPropostaParticipante(valorTotal,valorUnitarioPercentual,item(tipoParticipacao,quantidade, total, percentual,id,numero,material(id,descricao,unidadeMedida)))),participante(id,declaracaoMPE,fornecedor(id,pessoa(nome))),item(numero, quantidade, total, id, material(unidadeMedida(simbolo)))";
camposPartClass = "participanteClassificacao(participante(fornecedor(pessoa(nome))), situacao), valorTotal, valorUnitarioPercentual, quantidade, itemPropostaParticipante(item.id)";
  
criterioitensfor = "entidade.id in ($p_entidade) and participante.fornecedor.id in ($p_fornecedor) and processoAdministrativo.id = $p_processoAno and participanteClassificacao.situacao = 'VENCEU'";
if(p_itens != nulo){
 criterioitensfor = criterioitensfor + " and item.material.id in ($p_itens)"
}

filtroProcessosAdministrativos = "id = $p_processoAno and entidade.id in ($p_entidade)";
tipoJulgamento = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos,campos: "formaJulgamento(tipoJulgamento)", primeiro: true).formaJulgamento.tipoJulgamento;
listaParticipantes = [];
if(tipoJulgamento == 'ITEM') {

    preencheuDadosProcesso = false;
    listaItens = [];
    //Busca os itens que o fornecedor venceu
    buscaParticipantesItens = bParticipantesItens.busca(criterio: criterioitensfor, campos:camposParticipantesItens);
    for(def participanteItensVenc : buscaParticipantesItens){
    if (!preencheuDadosProcesso) {
        entidade_nome = participanteItensVenc.entidade.nome?:"";
        entidade_cnpj = participanteItensVenc.entidade.cnpj?:"";
        entidade_bairro = participanteItensVenc.entidade.bairro?:"";
        entidade_endereco = participanteItensVenc.entidade.endereco?:"";
        entidade_cep = participanteItensVenc.entidade.cep?:"";
        entidade_numero = participanteItensVenc.entidade.numero?:"";
        entidade_telefone = participanteItensVenc.entidade.telefone?:"";
        entidade_email = participanteItensVenc.entidade.email?:"";
        entidade_site = participanteItensVenc.entidade.site?:"";
        entidade_nomeEstado = participanteItensVenc.entidade.nomeEstado?:"";
        entidade_nomeMunicipio = participanteItensVenc.entidade.nomeMunicipio?:"";
        numeroProcesso = participanteItensVenc.processoAdministrativo.numeroProcesso?:0;
        dataProcesso = participanteItensVenc.processoAdministrativo.parametroExercicio.exercicio?:0;
        objeto = participanteItensVenc.processoAdministrativo.objeto?:"";
        formaContratacao_modalidade_descricao = participanteItensVenc.processoAdministrativo.formaContratacao.modalidade.descricao?:"";
        formaContratacao_modalidade_sigla = participanteItensVenc.processoAdministrativo.formaContratacao.modalidade.sigla?:"";
        formaContratacao_numeroSequencial = participanteItensVenc.processoAdministrativo.formaContratacao.numeroSequencial?:"";
        anoLicitacao = participanteItensVenc.processoAdministrativo.formaContratacao.anoSequencial?:0;
        membroComissao_responsavel_pessoa_nome  = participanteItensVenc.processoAdministrativo.formaContratacao.membroComissao.responsavel.pessoa.nome?:"";
        membroComissao_atribuicao =  participanteItensVenc.processoAdministrativo.formaContratacao.membroComissao.atribuicao?:"";
        id = participanteItensVenc.processoAdministrativo.id?:0;
        
        preencheuDadosProcesso = true;
    }
    
    criterioPartClass = "item.id = $participanteItensVenc.item.id";
    
    listaParticipantes = [];
    buscaParticipantesItensClass = bParticipantesItens.busca(criterio: criterioPartClass, campos:camposParticipantesItens);
    for(def participanteItem : buscaParticipantesItensClass) {
        listaParticipantes << [
        participante_fornecedor_pessoa_nome : participanteItem.participante.fornecedor.pessoa.nome?:"",
        quantidade : participanteItem.participanteClassificacao.itemPropostaParticipante.item.quantidade?:0,
        valorTotal : participanteItem.participanteClassificacao.itemPropostaParticipante.valorTotal?:0,
        valorUnitarioPercentual : participanteItem.participanteClassificacao.itemPropostaParticipante.valorUnitarioPercentual?:0,
        marca : participanteItem.marca?:"",
        item_material_unidadeMedida_simbolo : participanteItem.item.material.unidadeMedida.simbolo?:"",
        participante_declaracaoMPE : participanteItem.participanteClassificacao.itemPropostaParticipante.participante.declaracaoMPE?:"",
        item_tipoParticipacao : participanteItem.participanteClassificacao.itemPropostaParticipante.item.tipoParticipacao?:"",
        participanteClassificacao_situacao : participanteItem.participanteClassificacao.situacao?:"",
        participanteClassificacao_classificacao : participanteItem.participanteClassificacao.classificacao?:0
        ];
    }
    
    listaItens << [
        item_numero : participanteItensVenc.participanteClassificacao.itemPropostaParticipante.item.numero?:0,
        item_material_descricao : participanteItensVenc.participanteClassificacao.itemPropostaParticipante.item.material.descricao?:"",
        item_id : participanteItensVenc.participanteClassificacao.itemPropostaParticipante.item.id?:0,
        participantes: listaParticipantes
    ];
    }

    if(listaParticipantes.size() > 0){
        fonte.inserirLinha([
            //dados de endereço   
            entidade_nome:entidade_nome,
            entidade_cnpj:entidade_cnpj,
            entidade_bairro:entidade_bairro,
            entidade_endereco:entidade_endereco,
            entidade_cep:entidade_cep,
            entidade_numero:entidade_numero,
            entidade_telefone:entidade_telefone,
            entidade_email:entidade_email,
            entidade_site:entidade_site,
            entidade_nomeEstado:entidade_nomeEstado,
            entidade_nomeMunicipio:entidade_nomeMunicipio,
            numeroProcesso:numeroProcesso,
            dataProcesso:dataProcesso,
            anoLicitacao: anoLicitacao,
            objeto:objeto,
            formaContratacao_modalidade_descricao:formaContratacao_modalidade_descricao,
            formaContratacao_modalidade_sigla: formaContratacao_modalidade_sigla,
            formaContratacao_numeroSequencial: formaContratacao_numeroSequencial,
            membroComissao_responsavel_pessoa_nome:membroComissao_responsavel_pessoa_nome,
            membroComissao_atribuicao:membroComissao_atribuicao,
            id: id,
            itens: listaItens
        ]);
    }
}

return fonte;
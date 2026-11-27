/*p_entidade = parametros.p_entidade.selecionado.valor
p_processo = parametros.p_processo.selecionado.valor
MAXIMO_TENTATIVAS_AJUSTE = 10; // Quantidade máxima de tentativas de ajuste de propostas pendentes
totalPropostas = 0;
totalErros = 0;
resultado = "";

// Fontes usadas
fonteAtosFinais = Dados.compras.v1.processosAdministrativos.atosFinais;
fonteFormasContratacao = Dados.compras.v1.processosAdministrativos.formasContratacao;
fonteHistorico = Dados.compras.v1.historicoLancesPregao;

getIdProcesso = {
  idProcesso = "";
  tentar {
    critProcesso = "id = $p_processo and entidade.id = $p_entidade";
    idProcesso = Dados.compras.v1
    .processosAdministrativos
    .busca(criterio: critProcesso, primeiro: true)
    .id?:"";        
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'getIdProcesso'. [$excecao]";
  }
  retornar idProcesso;
}

verificaExistenciaPropostaPendente = {
  r = false;
  tentar {
    r = (Dados.compras.v1
         .processosAdministrativos.participantes.itens
         .busca(criterio: "processoAdministrativo.id = ${getIdProcesso()} and participanteClassificacao.situacao = 'DESCLASSIFICADO_LANCE'",
                primeiro: true)).size() > 0;    
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'verificaExistenciaPropostaPendente'. [$excecao]";
  }
  retornar r;
}

idProcessoAdministrativo = getIdProcesso();

// Verificar se há um ato final que não seja "Suspensao" ou "Reinicio"
filtroAtosFinais = "processoAdministrativo.id = $idProcessoAdministrativo"
dadosAtosFinais = fonteAtosFinais.busca(criterio: filtroAtosFinais, campos: "tipoAto", primeiro:true)

se(dadosAtosFinais.size() > 0 && dadosAtosFinais.tipoAto != "SUSPENSAO" && dadosAtosFinais.tipoAto != "REINICIO"){
  resultado = "--Esse processo administrativo contêm um ato final que não seja de 'Suspensão' ou 'Reinício'--"
  suspender resultado
}

// Verificar se o modo de disputa da forma de contratação está diferente de "Aberto" ou "Conjunto"
filtroFormasContratacao = "id = $idProcessoAdministrativo"
dadosFormasContratacao = fonteFormasContratacao.busca(criterio: filtroFormasContratacao, campos: "modoDisputa", primeiro:true)

se(dadosFormasContratacao.modoDisputa != "ABERTO" && dadosFormasContratacao.modoDisputa != "CONJUNTO"){
    resultado = "--O modo de disputa da forma de contratação desse processo administrativo está diferente de 'Aberto' ou 'Conjunto'--"
  suspender resultado
}

// Verifica se já foi iniciado lances de algum dos itens
filtroHistorico = "processoAdministrativo.id = $idProcessoAdministrativo"
dadosHistoricoLancesPregao = fonteHistorico.busca(criterio: filtroHistorico, campos: "rodadaLancePregao(numeroRodada)").collect{it.rodadaLancePregao.numeroRodada}

se(dadosHistoricoLancesPregao.size() != 0){
    resultado = "--O lance de algum dos itens já foi iniciado--"
  suspender resultado
}

imprimir "---";
imprimir "--- Iniciando configuração.";
tentar {
  existePropPendente = verificaExistenciaPropostaPendente()
  contadorInteracao = 1;
  critProposta = "processoAdministrativo.id = $idProcessoAdministrativo and participanteClassificacao.situacao = 'DESCLASSIFICADO_LANCE'"; 
  camposProposta = "id, item.numero, participante.fornecedor.pessoa.nome, participanteClassificacao.classificacao, valorUnitarioPercentual, marca, processoAdministrativo.id, participante.id, item.id, quantidade, valorTotal, participanteClassificacao.id, participanteClassificacao.participante.id, participanteClassificacao.classificacao, participanteClassificacao.situacao, item.numero, item.loteItem.id.processoAdministrativoLote.id";    
  percorrer(enquanto: { existePropPendente && contadorInteracao <= MAXIMO_TENTATIVAS_AJUSTE}){
    dadosProposta = Dados.compras.v1
    .processosAdministrativos.participantes.itens
    .busca(ordenacao: "participante.id, item.numero asc", criterio: critProposta, campos: camposProposta);
    percorrer(dadosProposta) { dadosProposta ->
      objDadosProposta = [
        id: dadosProposta.id,
        processoAdministrativo: [id: dadosProposta.processoAdministrativo.id],
        participante: [id: dadosProposta.participante.id],
        item: [id: dadosProposta.item.id],
        quantidade: dadosProposta.quantidade,
        valorUnitarioPercentual: dadosProposta.valorUnitarioPercentual,
        valorTotal: dadosProposta.valorTotal,
        marca: dadosProposta.marca,
        classificacao: [
          id: dadosProposta.participanteClassificacao.id,
          processoAdministrativo: [id: dadosProposta.processoAdministrativo.id],
          participante: [id: dadosProposta.participante.id],
          itemPropostaParticipante: [id: dadosProposta.id],
          colocacao: dadosProposta.participanteClassificacao.classificacao,
        ],
        situacao: 'CLASSIFICADO_LANCE'
      ];
      imprimir "Dados anteriores: $dadosProposta"
      Dados.compras.v1.processosAdministrativos.participantes.itens.atualizarProposta(parametros: [idProposta: dadosProposta.id], conteudo: objDadosProposta);
      imprimir "Dados atualizados: $objDadosProposta"
      imprimir "----"
      totalPropostas++
    }
    existePropPendente = verificaExistenciaPropostaPendente()
    contadorInteracao++;
  }
  imprimir "Atualização das propostas finalizada.";
  imprimir "Propostas atualizadas: $totalPropostas";
} tratar {
  totalErros++;
  imprimir "Execução finalizada com erro: [Erro ao atualizar a proposta no item do participante da sessão de julgamento. [$excecao]]";
  suspender("Erro ao cadastrar proposta do participante da sessão de julgamento. [$excecao]");      
}*/
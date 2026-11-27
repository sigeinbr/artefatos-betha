// AJUSTADO EM 06/02/2025 POR pedro.correa CONFORME TICKET 44449

numProcesso = parametros.numProcesso.valor
exercicio = parametros.exercicio.valor
entidade = parametros.entidade.selecionado.valor
situacao = parametros.situacao.selecionado.valor
auth = parametros.auth.selecionado.valor
chaveIntegracao = Variavel.CHAVE_INTEGRACAO

se(auth == 'NAO'){
  suspender("Você optou por não progredir na execução deste script, revise o último parâmetro se isso foi um engano")
}senao{
  se(situacao == 'LIVRE') {
    fonteItens = Dados.compras.v1.processosAdministrativos.itens;
    filtroItens = "entidade.id = $entidade and configuracao.processoAdministrativo.parametroExercicio.exercicio = $exercicio and configuracao.processoAdministrativo.numeroProcesso = $numProcesso"
    
    dadosItens = fonteItens.busca(criterio: filtroItens,campos: "tipoParticipacao, numero, quantidade, configuracao.valorTotal, configuracao.quantidade, configuracao.valorUnitario, configuracao.materialEspecificacao.descricao, configuracao.id")
    
    percorrer (dadosItens) { itemItens ->
      url = "https://services.compras.betha.cloud/compras-services/api/exercicios/$exercicio/processos-administrativo/$itemItens.id/item-configuracao/$itemItens.configuracao.id"
      
      servico = Http.servico(url).chaveIntegracao(chaveIntegracao)
      resultado = servico.GET().json()
      resultado.remove('links')
      
      se(resultado.tipoBeneficio.valor == 'EXCLUSIVA_MPES'){
        resultado << [tipoBeneficio: [valor: 'NAO_SE_APLICA', descricao: 'NAO_SE_APLICA']]
      }
      imprimir resultado
      
      req = Http.servico(url).chaveIntegracao(chaveIntegracao)
                             .PUT(resultado, Http.JSON).imprimir()
      
    }
  }senao{
    fonteItens = Dados.compras.v1.processosAdministrativos.itens;
    filtroItens = "entidade.id = $entidade and configuracao.processoAdministrativo.parametroExercicio.exercicio = $exercicio and configuracao.processoAdministrativo.numeroProcesso = $numProcesso"
    
    dadosItens = fonteItens.busca(criterio: filtroItens,campos: "tipoParticipacao, numero, quantidade, configuracao.valorTotal, configuracao.quantidade, configuracao.valorUnitario, configuracao.materialEspecificacao.descricao, configuracao.id")
    
    percorrer (dadosItens) { itemItens ->
      url = "https://services.compras.betha.cloud/compras-services/api/exercicios/$exercicio/processos-administrativo/$itemItens.id/item-configuracao/$itemItens.configuracao.id"
      
      servico = Http.servico(url).chaveIntegracao(chaveIntegracao)
      resultado = servico.GET().json()
      resultado.remove('links')
      
      se(resultado.tipoBeneficio.valor == 'NAO_SE_APLICA'){
        resultado << [tipoBeneficio: [valor: 'EXCLUSIVA_MPES', descricao: 'EXCLUSIVA_MPES']]
      }
      req = Http.servico(url).chaveIntegracao(chaveIntegracao)
                             .PUT(resultado, Http.JSON).imprimir()
      imprimir resultado
    }
  }
}
// CRIADO EM 29/10/2025 POR pedro.correa CONFORME TICKET 57866

numProcesso = parametros.numProcesso.valor
exercicio = parametros.exercicio.valor
entidade = parametros.entidade.selecionado.valor
exigeRegistroANVISA = parametros. exigeRegistroANVISA.selecionado.valor
auth = parametros.auth.selecionado.valor
chaveIntegracao = Variavel.CHAVE_INTEGRACAO

se(auth == 'NAO'){
  suspender("Você optou por não progredir na execução deste script, revise o último parâmetro se isso foi um engano")
}senao{
  fonteItens = Dados.compras.v1.processosAdministrativos.itens;
  camposItens = "tipoParticipacao, numero, quantidade, configuracao(valorTotal, quantidade, valorUnitario, materialEspecificacao.descricao, id, processoAdministrativo.id)"
  filtroItens = "entidade.id = $entidade and configuracao.processoAdministrativo.parametroExercicio.exercicio = $exercicio and configuracao.processoAdministrativo.numeroProcesso = $numProcesso"
  dadosItens = fonteItens.busca(campos:camposItens, criterio:filtroItens)
  
  percorrer (dadosItens) { itemItens ->
    url = "https://services.compras.betha.cloud/compras-services/api/exercicios/$exercicio/processos-administrativo/$itemItens.id/item-configuracao/adicionais/campos"
           
    servico = Http.servico(url).chaveIntegracao(chaveIntegracao)
    resultado = servico.GET().json()
    resultado.remove('links')
    
    envio = []

    resultado.each{ a ->
      a.campos.each{ b ->
        se(b.variavel == "exigeRegistro_ANVISA"){
          envio << [identificadorConfiguracao:a.identificadorConfiguracao, exigeRegistro_ANVISA:exigeRegistroANVISA]
        }
      }
    }
    
    url2 = "https://services.compras.betha.cloud/compras-services/api/exercicios/$exercicio/processos-administrativo/$itemItens.id/item-configuracao/adicionais/$itemItens.configuracao.id"
    
    servico = Http.servico(url2).chaveIntegracao(chaveIntegracao)
    resultado = servico.PATCH(JSON.escrever(envio),Http.JSON)
    
    imprimir "${resultado.codigo()} == ${resultado.conteudo()}"
  }
}
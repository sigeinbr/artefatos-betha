p_almoxarifado = parametros.p_almoxarifado.selecionado.valor
p_saidas = parametros.p_saidas.selecionados.valor

p_saidas.each{ sai ->
  se(!Numeros.ehNumero(sai)){
    suspender("$sai não é um número de saída válido!")
  }
  
  fonteSM = Dados.almoxarifado.v1.saidaMaterial;
  camposSM = "id, dataSaida, entidade.id"
  criterioSM = "almoxarifado.id = $p_almoxarifado and numeroSaida = $sai"
  dadosSM = fonteSM.busca(campos:camposSM, criterio:criterioSM)
  
  percorrer (dadosSM) { ism ->  
    registro = [
      id: ism.id
    ]
    
    se(!(Variavel.CHAVE_INTEGRACAO?:false)){
      suspender("O valor na variável CHAVE_INTEGRACAO é inválido!")
    }
    
    /*Validando se a entidade da saída e a entidade da CHAVE_INTEGRACAO é a mesma*/
    /*senao{
      entId = JSON.ler(buscaEnt.conteudo()).content[0].id
      
      //já tentei usar um GET na API, mas vem todas as entidade do database
      //olhei a documentação mas até então, parece não ter meio de identificar qual a entidade da chave
      //não posso usar API nenhuma para checar isto porque todas ou só filtram por id ou pegam do database inteiro
      //não parece ter API próprio para validar chave de integração
      
      //se(entId.toInteger() != ism.entidade.id){
      //  suspender("A variável CHAVE_INTEGRACAO se refere a uma entidade diferente da entidade das saídas marcadas")
      //}
    }*/
    /*---------------------------------------------------------------------------*/
    
    url = "https://services.almoxarifado.betha.cloud/estoque-services/api/exercicios/${ism.dataSaida.ano}/almoxarifados/$p_almoxarifado/saidas/finalizar"
    
    envio = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    envio = envio.POST(JSON.escrever(registro), Http.JSON)
    
    se(!(envio.codigo() in 200..204)){
      suspender("Ocorreu um erro ao finalizar a saída: ERRO ${envio.codigo()} - ${envio.conteudo()}")
    }
  }
}
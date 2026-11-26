/*
SCRIPT PARA DELETAR DADOS DA MIGRACAO.
*/

entidade = parametros.entidade.selecionado.valor;
exercicio = parametros.exercicio.valor;
authorization = parametros.authorization.valor;
recurso = parametros.recurso.selecionados.valor;
metodo = parametros.metodo.selecionado.valor;
numeroRegistro = parametros.numeroRegistro.selecionados.valor;
numeroRegistro = (""+numeroRegistro).expressao(~/[\[\]]/).substituirPor("")

dataInicial = Datas.data(exercicio, 1, 1);
dataFinal = Datas.data(exercicio, 12, 31);
imprimir numeroRegistro
se(metodo == "PUT"){
  imprimir "atualizando..."
  se("BENS_ORGAN" in recurso){
    fonteBens = Dados.patrimonio.v1.bens;
    filtroBens = "entidade.id = $entidade and numeroRegistro in ($numeroRegistro) "
    campos = "bemValores.id, bemImovel.id, id,tipoBem.id,grupoBem.id,especieBem.id,tipoUtilizacaoBem.id,tipoAquisicao.id,fornecedor.id,responsavel.id,estadoConservacao.id,tipoComprovante.id,organograma.id,localizacaoFisica.id,numeroRegistro,numeroComprovante,descricao,dataInclusao,dataAquisicao,consomeCombustivel,qtdDiasGarantia,dataInicioGarantia,dataFinalGarantia,dtProximaManutencao,situacaoBem,numeroPlaca,observacao,numeroAnoProcesso,numeroAnoEmpenho";
    campos +=",bemValores(vlAquisicao, vlAquisicaoConvertido, vlResidual, vlDepreciavel, vlDepreciado, saldoDepreciar, vlUltimaReavaliacao, vlLiquidoContabil, anosVidaUtil, taxaDepreciacaoAnual, dtInicioDepreciacao, dtUltimaReavaliacao, capacidadeProdutiva)"
    campos +=",bemImovel.unidadeMedida.id,bemImovel.areaImovel"
    dadosBens = fonteBens.busca(criterio: filtroBens,campos: campos)
    percorrer (dadosBens) { b ->
      
      se(b.situacaoBem != "EM_EDICAO"){
        url = "https://patrimonio.betha.cloud/patrimonio-services/api/bens/$b.id"
        requisicao = Http.servico(url);
        requisicao.cabecalho('Authorization', authorization);
        conteudo = requisicao.GET().conteudo();
        conteudo = Caracteres.substituir(""+conteudo,'"organograma":{"id":197338','"organograma":{"id":197344');
        imprimir "Conteudo: $conteudo";
        resposta = requisicao.PUT(conteudo, Http.JSON);
        resposta.imprimir();
      }
    }
  }
  se("SITUACAO_BENS" in recurso){
    fonteBens = Dados.patrimonio.v1.bens;
    filtroBens = "entidade.id = $entidade and numeroRegistro in ($numeroRegistro) "
    campos = "bemValores.id, bemImovel.id, id,tipoBem.id,grupoBem.id,especieBem.id,tipoUtilizacaoBem.id,tipoAquisicao.id,fornecedor.id,responsavel.id,estadoConservacao.id,tipoComprovante.id,organograma.id,localizacaoFisica.id,numeroRegistro,numeroComprovante,descricao,dataInclusao,dataAquisicao,consomeCombustivel,qtdDiasGarantia,dataInicioGarantia,dataFinalGarantia,dtProximaManutencao,situacaoBem,numeroPlaca,observacao,numeroAnoProcesso,numeroAnoEmpenho";
    campos +=",bemValores(vlAquisicao, vlAquisicaoConvertido, vlResidual, vlDepreciavel, vlDepreciado, saldoDepreciar, vlUltimaReavaliacao, vlLiquidoContabil, anosVidaUtil, taxaDepreciacaoAnual, dtInicioDepreciacao, dtUltimaReavaliacao, capacidadeProdutiva)"
    campos +=",bemImovel.unidadeMedida.id,bemImovel.areaImovel"
    dadosBens = fonteBens.busca(criterio: filtroBens,campos: campos)
    percorrer (dadosBens) { b ->
      
      se(b.situacaoBem != "EM_EDICAO"){
        url = "https://patrimonio.betha.cloud/patrimonio-services/api/bens/$b.id"
        requisicao = Http.servico(url);
        requisicao.cabecalho('Authorization', authorization);
        conteudo = requisicao.GET().conteudo();
        conteudo = Caracteres.substituir(""+conteudo,'EM_USO','AGUARDANDO_TOMBAMENTO');
        imprimir "Conteudo: $conteudo";
        resposta = requisicao.PUT(conteudo, Http.JSON);
        //resposta = requisicao.POST("$b.id", Http.JSON);
        resposta.imprimir();
      }
    }
  }
}
se(metodo == "DELETE"){
  imprimir "deletando..."
  
  se("BENS" in recurso){
    fonteBens = Dados.patrimonio.v1.bens;
    filtroBens = "entidade.id = $entidade and numeroRegistro in ($numeroRegistro) "
    campos = "bemValores.id, bemImovel.id, id,tipoBem.id,grupoBem.id,especieBem.id,tipoUtilizacaoBem.id,tipoAquisicao.id,fornecedor.id,responsavel.id,estadoConservacao.id,tipoComprovante.id,organograma.id,localizacaoFisica.id,numeroRegistro,numeroComprovante,descricao,dataInclusao,dataAquisicao,consomeCombustivel,qtdDiasGarantia,dataInicioGarantia,dataFinalGarantia,dtProximaManutencao,situacaoBem,numeroPlaca,observacao,numeroAnoProcesso,numeroAnoEmpenho";
    campos +=",bemValores(vlAquisicao, vlAquisicaoConvertido, vlResidual, vlDepreciavel, vlDepreciado, saldoDepreciar, vlUltimaReavaliacao, vlLiquidoContabil, anosVidaUtil, taxaDepreciacaoAnual, dtInicioDepreciacao, dtUltimaReavaliacao, capacidadeProdutiva)"
    campos +=",bemImovel.unidadeMedida.id,bemImovel.areaImovel"
    dadosBens = fonteBens.busca(criterio: filtroBens,campos: campos)
    percorrer (dadosBens) { b ->
      url = "https://patrimonio.betha.cloud/patrimonio-services/api/bens/$b.id"
      requisicao = Http.servico(url);
      requisicao.cabecalho('Authorization', authorization);
      resposta = requisicao.DELETE();
      resposta.imprimir();
    }
  }
}

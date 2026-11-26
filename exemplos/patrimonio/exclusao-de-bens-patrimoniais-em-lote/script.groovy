//Parâmetros
pEntidade = parametros.pEntidade.selecionado.valor
pEmpenho = parametros.pEmpenho.selecionados?.valor
pComprovante = parametros.pComprovante.selecionados?.valor
pNumeroAnoSf = parametros.pNumeroAnoSf.selecionados?.valor
pFornecedor = parametros.pFornecedor.selecionados?.valor
pDataAquisicao = parametros.pDataAquisicao.valor?.format("yyyy-MM-dd")
pNumeroRegistroInicial = parametros.pNumeroRegistroInicial?.valor
pNumeroRegistroFinal = parametros.pNumeroRegistroFinal?.valor
pNumeroPlacaInicial = parametros.pNumeroPlacaInicial?.valor
pNumeroPlacaFinal = parametros.pNumeroPlacaFinal?.valor
pNumeroPlaca = parametros.pNumeroPlaca.selecionados?.valor

chaveIntegracao = Variavel.CHAVE_INTEGRACAO

if(!chaveIntegracao){
  suspender "A variável de ambiente 'CHAVE_INTEGRACAO' não está configurada! É necessário sua configuração para realização das interações!"
}

criterioBens = "entidade.id = $pEntidade"

if(pEmpenho){
  criterioBens += " and numeroAnoEmpenho in ('${pEmpenho.join("', '")}')"
}

if(pComprovante){
  criterioBens += " and numeroComprovante in ('${pComprovante.join("', '")}')"
}

if(pNumeroAnoSf){
  criterioBens += " and numeroAnoSolicitacao in ('${pNumeroAnoSf.join("', '")}')"
}

if(pFornecedor){
  criterioBens += " and fornecedor.id in (${pFornecedor.join(', ')})"
}

if(pDataAquisicao){
  criterioBens += " and dataAquisicao = $pDataAquisicao"
}

if(pNumeroRegistroInicial){
  criterioBens += " and numeroRegistro >= $pNumeroRegistroInicial"
}

if(pNumeroRegistroFinal){
  criterioBens += " and numeroRegistro <= $pNumeroRegistroFinal"
}

if(pNumeroPlacaInicial){
  criterioBens += " and numeroPlacaNumerico >= $pNumeroPlacaInicial"
}

if(pNumeroPlacaFinal){
  criterioBens += " and numeroPlacaNumerico <= $pNumeroPlacaFinal"
}

if(pNumeroPlaca){
  criterioBens += " and numeroPlaca in ('${pNumeroPlaca.join("', '")}')"
}

if(criterioBens.equals("entidade.id = $pEntidade")){
  suspender "É necessário preencher 2 ou mais parâmetros!"
}

registroRetorno = Arquivo.novo('log_exclusao_bens','txt')

imprimir 'criterioBens: ' + criterioBens

fonteBens = Dados.patrimonio.v1.bens.busca(criterio: criterioBens, campos: "id, numeroRegistro, numeroPlaca, descricao");


cont = 0

registroRetorno.escrever("Log de Execução da Exclusão em Lote de Bens Patrimoniais:")
registroRetorno.novaLinha()
registroRetorno.novaLinha()

for(bem in fonteBens){
  
  registroRetorno.escrever("Excluindo Bem Placa: ${bem.numeroPlaca}")
  registroRetorno.novaLinha()
  
  erro = false
  bemId = bem.id;
 
  urlReq = "https://services.patrimonio.betha.cloud/patrimonio-services/api/bens/${bemId}"
 
  try{
    resposta = Http.servico(urlReq)
    .chaveIntegracao(chaveIntegracao)
    .DELETE()
    
    conteudo = JSON.ler(resposta.conteudo())
    codigo = resposta.codigo().toLong()
    
    if(codigo == 400){
      erro = true
      registroRetorno.escrever("Erro ao excluir o bem. Motivo: ${conteudo.message}")
  	  registroRetorno.novaLinha()
    }else if(codigo == 401){
      erro = true
      registroRetorno.escrever("Erro ao excluir o bem. Motivo: Token inválido.")
  	  registroRetorno.novaLinha()
    }else if(codigo == 404){
      erro = true
      registroRetorno.escrever("Erro ao excluir o bem. Motivo: Não foi possível efetuar a requisição, verifique o serviço.")
  	  registroRetorno.novaLinha()
    }else if(codigo == 422){
      registroRetorno.escrever("Erro ao excluir o bem. Motivo: Problema na formação do JSON. Favor verificar o item.")
  	  registroRetorno.novaLinha()
      erro = true
    }
    
    if(!erro){ 
      registroRetorno.escrever("Bem excluído com sucesso")
      cont++;
    } 
    
  }catch (e){
    imprimir 'Erro ao executar exclusão: ' + e;
  }
  
  registroRetorno.escrever("-------------------------------------------------------------------------------------------------------------------------------------------------")
  registroRetorno.novaLinha()
}
  
registroRetorno.novaLinha()
registroRetorno.novaLinha()
registroRetorno.novaLinha()
registroRetorno.novaLinha()
registroRetorno.escrever("Fim da Execução - Total de Registros Excluídos: ${cont}")
Resultado.arquivo(registroRetorno)
/*##ATENÇÃO, SCRIPT DEVE SER UTILIZADO COM ATENÇÃO, UMA VEZ QUE REALIZA A EXCLUSÃO DOS REGISTROS 
DA FONTE DE CONTROLE DO PNCP. EM CASO DE DÚVIDAS, CONTATE O SUPORTE ANTES DE EXECUTÁ-LO!##*/

fonteControle = Dados.compras.v1.pncp.controle;

pProcesso = parametros.pProcesso.selecionado?.valor

listFilhos = []
idsPai = []

dadosControle = fonteControle.busca(criterio: "idDado = $pProcesso", campos: "id, tipoDado, idDado, operacao, cnpjOrgao, codUnidadeCompradora, idRegistroPai, anoRegistroPncp, sequencialRegistroPncp, urlRegistroPncp, dadosEnvio, dadosEnvioHash, dadosRetorno, uuidEnvio, sistema, situacao, descricaoNegocio, ambiente, tipoRegistro, versaoEnvio, dataHoraCriacao, dataHoraAlteracao, usuarioCriacao, usuarioAlteracao, entidade(id)").each{ itemControle ->
  imprimir 'Registros Fonte: ' + itemControle
}

imprimir '==========================================================================================================='
imprimir 'INICIANDO EXCLUSÃO DE REGISTROS'

dadosControle = fonteControle.busca(criterio: "idDado = $pProcesso", campos: "id, tipoDado, idDado, operacao, cnpjOrgao, codUnidadeCompradora, idRegistroPai, anoRegistroPncp, sequencialRegistroPncp, urlRegistroPncp, dadosEnvio, dadosEnvioHash, dadosRetorno, uuidEnvio, sistema, situacao, descricaoNegocio, ambiente, tipoRegistro, versaoEnvio, dataHoraCriacao, dataHoraAlteracao, usuarioCriacao, usuarioAlteracao, entidade(id)").each{ itemControle ->
  
  imprimir 'REGISTRO PAI: ' + itemControle.id
  
  if(!itemControle.idRegistroPai){
    idsPai << itemControle.id
  }
  
  dadosControleFilhos = fonteControle.busca(criterio: "idRegistroPai = $itemControle.id", campos: "id, tipoDado, idRegistroPai").each{ itemControleFilhos ->
    
    listFilhos << [
      id: itemControleFilhos.id,
      tipoDado: itemControleFilhos.tipoDado,
      idRegistroPai: itemControleFilhos.idRegistroPai
    ]
    
  }
}

naoDoc = listFilhos.findAll{it.tipoDado != 'Dados.compras.v1.processosAdministrativos.busca().Doc'}
qtdNaoDoc = naoDoc.size()

if(qtdNaoDoc > 0){
  imprimir 'REGISTROS FILHO DETECTADO: '
  naoDoc.each{
    imprimir it
  }
  suspender "O processo possui registros filhos. Portanto não é possível excluí-lo. IDs Registros Filhos: ${naoDoc.id.join(', ')}"
}else{
  
  idsFilhos = listFilhos.findAll{it.tipoDado == 'Dados.compras.v1.processosAdministrativos.busca().Doc'}.collect{it.id}
  
  idsFilhos.each{ idFilho ->
    imprimir 'Excluindo Registro Filho: ' + idFilho
    
    dadosExclusao = fonteControle.exclui(parametros:["id": idFilho]).each{ itemControleExcluir ->
      imprimir itemControleExcluir == -1 ? "Registro excluído com sucesso!" : itemControleExcluir
    }
  }
  
  idsPai.each{ idPai ->
    imprimir 'Excluindo Registro Pai: ' + idPai
    
    dadosExclusao = fonteControle.exclui(parametros:["id": idPai]).each{ itemControleExcluir ->
      imprimir itemControleExcluir == -1 ? "Registro excluído com sucesso!" : itemControleExcluir
    }
  }
}

imprimir 'CONCLUINDO EXCLUSÃO DE REGISTROS'
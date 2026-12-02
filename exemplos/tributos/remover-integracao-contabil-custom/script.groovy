
identificador = parametros.identificador.valor;
//TODO: Remover Token fisico(teste)
token = "<REDIGIDO>"
urlDelete = "https://tributos.betha.cloud/service-layer-tributos/api/integracoesContabeisDadosIntegrados"
requisicaoDelete = Http.servico(urlDelete);
requisicaoDelete.cabecalho('Authorization', 'Bearer '+token);

urlGet = "https://tributos.betha.cloud/service-layer-tributos/api/integracoesContabeisDadosIntegrados/{identificador}"
requisicaoGet = Http.servico(urlGet);
requisicaoGet.cabecalho('Authorization', 'Bearer '+token);

fonteIntegracoesContabeis = Dados.tributos.v2.integracoesContabeis;
filtro = "identificacaoIntegracao = '$identificador'"
dadosIntegracoesContabeis = fonteIntegracoesContabeis.busca(criterio: filtro, primeiro: true)
if(dadosIntegracoesContabeis){
  
  fonteDadosintegrados = Dados.tributos.v2.integracoescontabeis.dadosintegrados;
  dadosDadosintegrados = fonteDadosintegrados.busca(criterio: "integracoesContabeis.id = ${dadosIntegracoesContabeis.id}")
  percorrer (dadosDadosintegrados) { itemDadosintegrados ->
    imprimir itemDadosintegrados
    imprimir """-----------------------------------------------------
Integração -> ${dadosIntegracoesContabeis.identificacaoIntegracao}"
Data: ${dadosIntegracoesContabeis.dataMovimentacao.format("dd/MM/yyyy")}
Convênio: ${dadosIntegracoesContabeis.convenio.descricao}
Valor lote: ${itemDadosintegrados.valorLote}
-----------------------------------------------------"""
    idIntegrados = itemDadosintegrados.id
    dados = [
      idIntegracao: dadosIntegracoesContabeis.identificacaoIntegracao,
      integracoesContabeisDadosIntegrados: [
        idGerado: [
          id: idIntegrados
        ]
      ]
    ]
    imprimir dados
    
    respostaDelete = requisicaoDelete.DELETE(dados, Http.JSON);
    se(respostaDelete.sucesso()){
      respJsonDelete = respostaDelete.json()
      idLote = respJsonDelete.idLote
      imprimir "idLote: $idLote"
      sleep(1000)
      respostaGet = requisicaoGet.GET([identificador: idLote]); 
      respostaGet.imprimir()
      respJsonGet = respostaGet.json()
      imprimir respJsonGet
      statusLote = respJsonGet.statusLote
      imprimir statusLote
      
      finalizado = false;
      while(!finalizado){
        imprimir "loop"
        respostaGet = requisicaoGet.GET([identificador: idLote]); 
        se(respostaGet.sucesso()){
          respJsonGet = respostaGet.json()
          statusLote = respJsonGet.statusLote
          imprimir statusLote
          if(statusLote == "PROCESSADO" || statusLote == "PROCESSADO_COM_ERRO"){
            finalizado = true
          }
          sleep(1000)
        }senao{
          finalizado = true
          respostaGet.imprimir()
        }
      }
    }senao{
      respostaDelete.imprimir();
    }
  }
  
}else{
  imprimir "Sem dados"
}


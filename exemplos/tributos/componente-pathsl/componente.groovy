registrar = { tokenAtualiza,json,servicoAtualiza -> 
urlBase = "https://tributos.betha.cloud/service-layer-tributos/api";
             
token = tokenAtualiza;

enviar = { servico, conteudo -> 
    imprimir 'urlServico---> ' + servico;
   imprimir 'conteudo---> ' + conteudo;
    urlServico = urlBase + "/" + servico
    imprimir 'urlServico---> ' + urlServico;
    ret =  Http.servico(urlServico)
	.cabecalho("Authorization",  token)
	.cabecalho("Content-Type", "application/json")
	.aceitarTipoMidia('application/json').PATCH(conteudo);
    return ret.json(); 
}

consultar = { servico, idLote -> 
  esperar 5.segundo;
  statusLote = 'NAO_PROCESSADO';
  json = [];
  percorrer(enquanto: {statusLote != 'PROCESSADO'}) {
    imprimir "Consultando lote $idLote";
    respostaGet = Http.servico( urlBase + "/${servico}/${idLote}")
      .cabecalho("Authorization", token)
      .cabecalho("Content-Type", "application/json")
      .aceitarTipoMidia('application/json')
      .GET();
    imprimir "conteudo ${respostaGet.conteudo()}"
    resp = respostaGet.json();
    statusLote = resp.statusLote;
    esperar 5.segundo;
    if (statusLote == 'PROCESSADO') {
      resp.retorno.each{ j ->
        if(j?.status != 'ERRO'){
          json << [
            idIntegracao: j.idIntegracao,
            idGerado: j.idGerado.id
          ];
        } else {
          json << [
            erro: j.status,
            mensagem: j.mensagem
          ];
        }
      }
    }
  }
  return json;
}

resposta = enviar(servicoAtualiza,json)
imprimir resposta
imprimir consultar(servicoAtualiza,resposta.idLote)  
} 
Scripts.exportar(registrar: registrar);
  
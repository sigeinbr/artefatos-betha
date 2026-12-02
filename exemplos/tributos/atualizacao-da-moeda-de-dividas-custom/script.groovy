fonteDividas = Dados.tributos.v2.dividas;

auth = parametros.auth.valor
tipo = parametros.tipo.selecionado.valor
se(tipo == "PATCH"){
  dadosDividas = fonteDividas.busca(criterio: "situacaoDivida = 'ABERTO'", campos: "id,referente.codigo, contribuinte.codigo")
  idIntegracao = 0
  conteudo = []
  retornoLotes = []
  totalRegistro = dadosDividas.size()
  totalEnviado = 0
  enviar = false;
  percorrer (dadosDividas) { d ->
    idIntegracao++;
    totalEnviado++;
    divida = [
      idIntegracao: idIntegracao,
      dividas:[idGerado:[ id: d.id], "idIndexador": 20441]
    ]
    if(idIntegracao < 50){
      conteudo << divida
      enviar = false;
    }else{
      conteudo << divida
      enviar = true;
    }
    se(enviar){
      idIntegracao = 0;
      resposta = Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/dividas").
        cabecalho("content-type","application/json").
        cabecalho("Authorization", auth).PATCH(conteudo, Http.JSON);
      se(resposta.sucesso()){
        lote = [lote: resposta.json().idLote, referente: d.referente.codigo, contribuinte: d.contribuinte.codigo]
        retornoLotes << lote
        imprimir lote
      }
    }		
  }
}
se(tipo == "GET"){
  arquivo = parametros.arquivo.valor
  texto = Arquivo.ler(arquivo, 'txt')
  percorrer(enquanto: { texto.contemProximaLinha() }) {
    lote = texto.lerLinha()
    resposta = Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/dividas/$lote").
      cabecalho("content-type","application/json").
      cabecalho("Authorization", auth).GET();
    conteudo = resposta.json()
    imprimir conteudo
  }
}
configPlanoContasOrigem = parametros.configPlanoContasOrigem.valor;
authorizationOrigem = parametros.authorizationOrigem.valor;
configPlanoContasDestino = parametros.configPlanoContasDestino.valor;
authorizationDestino = parametros.authorizationDestino.valor;
acao = parametros.acao.selecionado.valor;

se (acao == "CRIAR"){
  
  urlConfigGET = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/configuracoes-planos-contas/$configPlanoContasOrigem"
  imprimir "urlConfigGET: " +urlConfigGET
  
  requisicaoGET = Http.servico(urlConfigGET);
  requisicaoGET.cabecalho('Authorization', authorizationOrigem);
  requisicaoGET.cabecalho('Content-Type', "application/json");
  respostaGET = requisicaoGET.GET().json();
  
  imprimir "respostaGET: "+respostaGET
  
  se (configPlanoContasDestino=="0"){
    urlConfigPOST = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/configuracoes-planos-contas/";
    imprimir "urlConfigPOST: " +urlConfigPOST
    
    requisicaoPOST = Http.servico(urlConfigPOST);
    requisicaoPOST.cabecalho('Authorization', authorizationDestino);
    requisicaoPOST.cabecalho('Content-Type', "application/json");
    niveis = [];
    percorrer(respostaGET.content.niveis){
      niveis << [
        descricao: item.descricao,
        nivel: item.nivel,
        digitos: item.digitos,
        separador: item.separador.key
      ]
    }
    
    dados = [
      idIntegracao: "1",
      content: [
        descricao: respostaGET.content.descricao,
        niveis: niveis
      ]
    ]
    imprimir "dados: "+dados
    requisicaoPOST = requisicaoPOST.POST(dados, Http.JSON);
    respostaPOST = requisicaoPOST.json();
    imprimir "respostaPOST: "+ respostaPOST
    
    urlLote = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/lotes/$respostaPOST.idLote"
    imprimir "urlLote: "+urlLote
    
    status = 0;
    percorrer(enquanto: { status == 0 }){  
      
      requisicaoLote = Http.servico(urlLote);
      requisicaoLote.cabecalho('Authorization', authorizationOrigem);
      requisicaoLote.cabecalho('Content-Type', "application/json");
      respostaLOTE = requisicaoLote.GET().json();
      
      novaConfigPlanoContasID = ""+respostaLOTE?.retorno?.idGerado?.id?:0
      resp = ""+respostaLOTE?.retorno?.status?:"";
      se(["SUCESSO", "ERRO"].contains(resp.expressao(~/[\[\]]/).substituirPor(""))){
        imprimir "respostaLOTE: "+respostaLOTE
        status = 1;
        parar();
      }
    }
  }senao{
    novaConfigPlanoContasID = "$configPlanoContasDestino"
  }
  
  fonteContaContabil = Dados.contabilidade.v1.contaContabil;
  
  filtroContaContabil = "configuracao.id = $configPlanoContasOrigem"
  
  dadosContaContabil = fonteContaContabil.busca(criterio: filtroContaContabil,campos: "mascara, descricao, tipo, funcao, dataVigenciaInicial, dataVigenciaFinal")
  
  percorrer (dadosContaContabil) { itemContaContabil ->
    urlPOST = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/contas-contabeis/";
    imprimir "urlPOST: " +urlPOST
    
    requisicaoPOST = Http.servico(urlPOST);
    requisicaoPOST.cabecalho('Authorization', authorizationDestino);
    requisicaoPOST.cabecalho('Content-Type', "application/json");
    dados = [
      idIntegracao: "1",
      content: [
        configuracao: [id: Numeros.numero(novaConfigPlanoContasID.expressao(~/[\[\]]/).substituirPor(""))],
        mascara: itemContaContabil.mascara,
        descricao: itemContaContabil.descricao,
        tipo: itemContaContabil.tipo,
        funcao: itemContaContabil.funcao,
        dataVigenciaInicial: itemContaContabil.dataVigenciaInicial.formatar("yyyy-MM-dd")
      ]
    ];
    imprimir "dados: "+dados
    requisicaoPOST = requisicaoPOST.POST(dados, Http.JSON);
    respostaPOST = requisicaoPOST.json();
    imprimir "respostaPOST: "+ respostaPOST
    
  }
}

se (acao == "VALIDAR"){
  offset = 0;
  hasNext = true;
  mapaDestino = [:];
  mapaOrigem = [:];
  percorrer(enquanto: { hasNext }){
    
    url = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/contas-contabeis?offset=$offset"
    //imprimir "url: " +url
    
    requisicaoDestino = Http.servico(url);
    requisicaoDestino.cabecalho('Authorization', authorizationDestino);
    requisicaoDestino.cabecalho('Content-Type', "application/json");
    respostaDestino = requisicaoDestino.GET().json();
    
    //imprimir "respostaDestino: "+respostaDestino
    percorrer(respostaDestino.content.content){ destino ->
      chaveDestino = [
        mascara: destino.mascara
      ]
      descricao = destino?.descricao?:"";
      mapaDestino[chaveDestino] = [
        tipo: destino.tipo.key,
        descricao: descricao
      ]
    }
    
    hasNext = respostaDestino.hasNext;
    offset += 100;
  }
  fonteContaContabil = Dados.contabilidade.v1.contaContabil;
  
  filtroContaContabil = "configuracao.id = $configPlanoContasOrigem"
  
  dadosContaContabil = fonteContaContabil.busca(criterio: filtroContaContabil,campos: "mascara, tipo, nivel, descricao")
  
  percorrer (dadosContaContabil) { origem ->
    chaveOrigem = [
      mascara: origem.mascara
    ]
    mapaOrigem[chaveOrigem] = [
      tipo: origem.tipo,
      descricao: origem.descricao,
      nivel: origem.nivel
    ]
    se(mapaDestino[[mascara:origem.mascara]]){
      tipoDestino = mapaDestino[[mascara:origem.mascara]]?.tipo?:""
      descricaoDestino = mapaDestino[[mascara:origem.mascara]]?.descricao?:""
      funcaoDestino = mapaDestino[[mascara:origem.mascara]]?.funcao?:""
      
      se(tipoDestino.tamanho != origem.tipo.tamanho){
        imprimir "Conta $origem.mascara: Tipo Destino($tipoDestino) - Tipo Origem($origem.tipo)"
      }
      se(descricaoDestino != origem.descricao){
        imprimir "Conta $origem.mascara: Descrição Destino($descricaoDestino) - Descrição Origem($origem.descricao)"
      }
    }senao{
      imprimir "Conta $origem.mascara - $origem.descricao: Não existe no Destino"
    }
  }
  mapaDestino.each{ kDestino, vDestino ->
    se(!mapaOrigem[[mascara:kDestino.mascara]]){
      imprimir "Conta $kDestino.mascara - $vDestino.descricao: Não existe na Origem"
    }
  }
}
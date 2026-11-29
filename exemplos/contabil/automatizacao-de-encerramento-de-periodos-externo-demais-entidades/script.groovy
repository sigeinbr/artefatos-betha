
// Parâmetros
p_entidadeId = parametros.p_entidadeId?.selecionados?.valor?:nulo;
//p_execricio = parametros.p_data.valor.format("yyyy")            
//p_data      = parametros.p_data.valor.format("yyyy-MM-dd")
p_consultar_lotes = "SIM"//(parametros.p_consultar_lotes?.selecionado?.valor ?: "NAO") // "SIM" ou c

//p_entidadeId1 = entidade.id


p_entidadeId = contextoExecucao.idEntidade

fonteBloqueioOperacional = Dados.contabilidade.v1.bloqueioOperacional

dadosBloqueioOperacional = fonteBloqueioOperacional.busca(
    campos: "entidade(databaseId,id,nome,cnpj,fusoHorario,uf,descricaoNatureza,codigoNatureza), exercicio(ano), id, data, motivo"
)

// Filtra entidades que contêm 'PREF' no nome
dadosPref = dadosBloqueioOperacional.findAll { it.entidade.nome?.toUpperCase()?.contains('PREF') }

// Define p_data pela data mais recente
if (dadosPref) {

    // AQUI O AJUSTE IMPORTANTE
    registroMaisRecente = dadosPref.max { it.data }   // compara data, não texto

    p_data = registroMaisRecente.data.format("yyyy-MM-dd")
    p_exercicio = registroMaisRecente.data.format("yyyy").toInteger()
    
    imprimir "Usando data mais recente encontrada: ${p_data}"

} else {
    suspender("Nenhum registro encontrado contendo 'PREF' no nome.")
}



chaveIntegracao = Variavel.BTH_CONTABIL_CHAVE
imprimir chaveIntegracao

MOTIVO_FIXO = "Encerramento"
dataBloqueio = p_data



se(!(dataBloqueio ?: false) || dataBloqueio.size() != 10){
  suspender("Data inválida ou não informada. Esperado yyyy-MM-dd.")
}

// Montagem da lista de envio (pode ser expandida para múltiplos itens, se necessário)
listaEnvio = []
idIntegracaoSeq = 1

listaEnvio << [
  idIntegracao: "$idIntegracaoSeq",
  content: [
    exercicio: p_exercicio,
    data: dataBloqueio,
    motivo: MOTIVO_FIXO
  ]
]

// Envio em lotes de 50 (padrão do seu baseline)
listaLotes = []
listaEnvio.collate(50).each {lote ->
  imprimir "Enviando lote com ${lote.size()} item(ns) => ${JSON.escrever(lote)}"
  
 requisicaoPOST = Http.servico("https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/bloqueios-operacionais")
  .chaveIntegracao(chaveIntegracao)
  .POST(JSON.escrever(lote), Http.JSON)
  
  se(!(requisicaoPOST.codigo() in 200..205)){
    se(p_consultar_lotes == "NAO"){
      suspender("POST: ${requisicaoPOST.codigo()} => ${requisicaoPOST.conteudo()}")
    } senao {
      imprimir "POST: ${requisicaoPOST.codigo()} => ${requisicaoPOST.conteudo()}"
    }
  } senao {
    imprimir "POST: ${requisicaoPOST.codigo()} => ${requisicaoPOST.conteudo()}"
    se(p_consultar_lotes == "SIM"){
      se (requisicaoPOST?.conteudo()?.contains("idLote")) {
        conteudoResp = JSON.ler(requisicaoPOST.conteudo())
        se (conteudoResp?.idLote ?: false) { listaLotes << conteudoResp.idLote }
      } senao {
        imprimir "Aviso: resposta sem idLote para consulta posterior. Payload: ${requisicaoPOST.conteudo()}"
      }
    }
  }
  
  // Respeita ritmo de processamento
  esperar(1.segundo)
}

// Consulta de lotes (opcional)
se(p_consultar_lotes == "SIM" && listaLotes.size() > 0){
  mapaLotes = JSON.ler("{${listaLotes.collect{ "\"$it\":\".\"" }.join(",")}}")
  imprimir mapaLotes
  while(mapaLotes.size() > 0){
    esperar(10.segundo)
    mapaTemp = mapaLotes.clone()
    
    mapaTemp.each { idLote, status ->
      urlConsulta = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/lotes/${idLote}"
      consultaLote = Http.servico(urlConsulta).chaveIntegracao(chaveIntegracao).GET()
      
      se(consultaLote.codigo() in 200..205){
        respLote = JSON.ler(consultaLote.conteudo())
        // Quando todo o retorno estiver processado (nenhum NAO_PROCESSADO)
        statusRetornos = (respLote?.retorno ?: []).collect{ it.status } ?: []
        se( !("NAO_PROCESSADO" in statusRetornos) ){
          imprimir "$idLote => ${respLote?.status} => ${consultaLote.conteudo()}"
          mapaLotes.remove(idLote)
        }
      } senao {
        imprimir "Erro ao consultar lote $idLote => ${consultaLote.codigo()} => ${consultaLote.conteudo()}"
      }
    }
  }
}

imprimir "Concluído."


/// Busca de ids para realização do PUT



// Fonte
fonteBloqueioOperacional = Dados.contabilidade.v1.bloqueioOperacional

// ===== Filtros =====
filtroBloqueioOperacional = "exercicio.ano = $p_exercicio"

se (p_entidadeId) {
  // Remove colchetes se vier no formato [1,2,3]
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("")
  filtroBloqueioOperacional += " and entidade.id in ($p_entidadeId)"
}

// ===== Busca =====
// Observ.: trazemos os campos da entidade + id, data, motivo
dadosBloqueioOperacional = fonteBloqueioOperacional.busca(
  criterio: filtroBloqueioOperacional,
  campos: "entidade(id, nome, cnpj, fusoHorario, uf, descricaoNatureza, codigoNatureza), exercicio(ano), id, data, motivo"
)

// ===== Seleção do mais recente por entidade =====
// mapaUltimo[chaveEntidade] = [id, data, nome, motivo]
mapaUltimo = [:]

percorrer (dadosBloqueioOperacional) { i ->
  entId   = i.entidade.id
  entNome = i.entidade.nome
  // i.data costuma vir como Date (ou String ISO). Compara de forma segura:
  dataAtual = i.data

  se (mapaUltimo[entId] == nulo) {
    mapaUltimo[entId] = [ id: i.id, data: dataAtual, nome: entNome, motivo: i.motivo ]
  } senao {
    dataGuardada = mapaUltimo[entId].data
    // Se a data atual for mais recente que a guardada, substitui
    se (dataGuardada == nulo || (dataAtual != nulo && dataAtual > dataGuardada)) {
      mapaUltimo[entId] = [ id: i.id, data: dataAtual, nome: entNome, motivo: i.motivo ]
    }
  }
}

// ===== Monta listas finais =====
listaPorEntidade = mapaUltimo.collect { entId, v ->
  [
    entidadeId   : entId,
    entidadeNome : v.nome,
    idMaisRecente: v.id,
    data         : v.data,
    motivo       : v.motivo
  ]
}

// Ordena por nome da entidade só pra ficar bonito
listaPorEntidade = listaPorEntidade.sort { it.entidadeNome ?: "" }

// Só ids (um por entidade)
listaIds = listaPorEntidade.collect { it.idMaisRecente }

// ===== Saída =====
imprimir "IDs mais recentes por entidade (ordenado por nome):"
percorrer (listaPorEntidade) { r ->
  imprimir "- ${r.entidadeNome} [${r.entidadeId}] => id=${r.idMaisRecente}, data=${r.data}, motivo=${r.motivo}"
}
/*
imprimir "listaIds:"
imprimir listaIds
*/




// ============================================================================
// PUT de atualização dos Bloqueios Operacionais usando os IDs mais recentes
// (um registro por entidade), em lotes de 50, com consulta de lotes opcional.
// Campo 'data' usa dataBloqueio; 'motivo' usa MOTIVO_FIXO; 'exercicio' usa p_exercicio.
// ============================================================================

se( (listaPorEntidade ?: []).size() == 0 ){
  imprimir "Nenhum bloqueio encontrado para atualização via PUT (listaPorEntidade vazia)."
} senao {
  // Monta o payload para PUT (batch)
  listaAtualizacao = []
  idIntegracaoSeqPUT = 1

  percorrer (listaPorEntidade) { r ->
    idGeradoItem = r.idMaisRecente
    imprimir idGeradoItem
    se(idGeradoItem){
      listaAtualizacao << [
        idIntegracao: "${idIntegracaoSeqPUT++}",
        idGerado    : [ id: idGeradoItem ],
        content     : [
       //  id       : idGeradoItem,             // muitos endpoints exigem o id também dentro de content
          exercicio: ("" + p_exercicio).toInteger(),
          data     : dataBloqueio,             // "yyyy-MM-dd"
          motivo   : MOTIVO_FIXO
        ]
      ]
    }
  }

  se(listaAtualizacao.size() == 0){
    imprimir "Aviso: não há itens válidos (com id) para PUT."
  } senao {
    // Envio em lotes de 50 itens
    listaLotesPUT = []
    listaAtualizacao.collate(50).each { lote ->
      imprimir "PUT: enviando lote com ${lote.size()} item(ns) => ${JSON.escrever(lote)}"

      requisicaoPUT = Http
        .servico("https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/bloqueios-operacionais")
        .chaveIntegracao(chaveIntegracao)
        .PUT(JSON.escrever(lote), Http.JSON)

      se(!(requisicaoPUT.codigo() in 200..205)){
        se(p_consultar_lotes == "NAO"){
          suspender("PUT: ${requisicaoPUT.codigo()} => ${requisicaoPUT.conteudo()}")
        } senao {
          imprimir "PUT: ${requisicaoPUT.codigo()} => ${requisicaoPUT.conteudo()}"
        }
      } senao {
        imprimir "PUT: ${requisicaoPUT.codigo()} => ${requisicaoPUT.conteudo()}"
        se(p_consultar_lotes == "SIM"){
          se (requisicaoPUT?.conteudo()?.contains("idLote")) {
            conteudoRespPUT = JSON.ler(requisicaoPUT.conteudo())
            se (conteudoRespPUT?.idLote ?: false) { listaLotesPUT << conteudoRespPUT.idLote }
          } senao {
            imprimir "Aviso: resposta de PUT sem idLote para consulta posterior. Payload: ${requisicaoPUT.conteudo()}"
          }
        }
      }

      // dá um respiro no processamento
      esperar(1.segundo)
    }

    // Consulta dos lotes do PUT (opcional)
    se(p_consultar_lotes == "SIM" && listaLotesPUT.size() > 0){
      mapaLotesPUT = JSON.ler("{${listaLotesPUT.collect{ "\"$it\":\".\"" }.join(",")}}")
      imprimir mapaLotesPUT

      while(mapaLotesPUT.size() > 0){
        esperar(2.segundo)
        mapaTempPUT = mapaLotesPUT.clone()

        mapaTempPUT.each { idLote, status ->
          urlConsultaPUT = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/lotes/${idLote}"
          consultaLotePUT = Http.servico(urlConsultaPUT).chaveIntegracao(chaveIntegracao).GET()

          se(consultaLotePUT.codigo() in 200..205){
            respLotePUT = JSON.ler(consultaLotePUT.conteudo())
            statusRetornosPUT = (respLotePUT?.retorno ?: []).collect{ it.status } ?: []

            // remove da fila quando não houver mais "NAO_PROCESSADO"
            se( !("NAO_PROCESSADO" in statusRetornosPUT) ){
              imprimir "PUT ${idLote} => ${respLotePUT?.status} => ${consultaLotePUT.conteudo()}"
              mapaLotesPUT.remove(idLote)
            }
          } senao {
            imprimir "Erro ao consultar lote (PUT) $idLote => ${consultaLotePUT.codigo()} => ${consultaLotePUT.conteudo()}"
          }
        }
      }
    }

    imprimir "PUT concluído para ${listaAtualizacao.size()} item(ns)."
  }
}





// Mordomo de API do Maia - Tributos
// Envia lotes ao Service Layer do Tributos (https://tributos.betha.cloud/service-layer-tributos/api).
// Documentacao: https://swagger.betha.cloud/?url=https://tributos.betha.cloud/service-layer-tributos/docs
//
// Pedido atual: PATCH em manutencoesCalculos (requerimentos/manutencoes de calculo)
// alterando so a data final de vigencia (dtFimVigencia) do requerimento.
// Ticket de origem: Movidesk 70947.
//
// Parametros:
//   token         (Senha, obrigatorio)   token de integracao do Service Layer da entidade
//   idGerado      (Inteiro, obrigatorio) id do requerimento (manutencoesCalculos.idGerado.id)
//   dtFimVigencia (Data, obrigatorio)    nova data final de vigencia

URL_SL = "https://tributos.betha.cloud/service-layer-tributos/api"
token = parametros.token?.valor
se (!token) { suspender "Informe o token do Service Layer no parametro token." }

// Envia o lote e devolve o idLote
enviarLote = { recurso, verbo, lote ->
  servico = Http.servico("${URL_SL}/${recurso}")
    .cabecalho('Authorization', 'Bearer ' + token)
    .cabecalho('Content-Type', 'application/json')
  resposta = nulo
  se (verbo == 'PATCH') { resposta = servico.PATCH(lote, Http.JSON) }
  se (verbo == 'PUT') { resposta = servico.PUT(lote, Http.JSON) }
  se (verbo == 'POST') { resposta = servico.POST(lote, Http.JSON) }
  imprimir "${verbo} ${recurso}: HTTP ${resposta.codigo()} - ${resposta.conteudo()}"
  se (resposta.codigo() != 200) { suspender "Service Layer recusou o lote (${recurso}): HTTP ${resposta.codigo()} - ${resposta.conteudo()}" }
  retornar JSON.ler(resposta.conteudo()).idLote
}

// Consulta o lote ate sair da fila (no maximo ~2 min)
acompanharLote = { recurso, idLote ->
  lote = nulo
  tentativas = 0
  while (tentativas < 24) {
    tentativas = tentativas + 1
    esperar 5.segundos
    consulta = Http.servico("${URL_SL}/${recurso}/${idLote}")
      .cabecalho('Authorization', 'Bearer ' + token)
      .GET()
    se (consulta.codigo() != 200) { suspender "Erro ao consultar o lote ${idLote}: HTTP ${consulta.codigo()} - ${consulta.conteudo()}" }
    lote = JSON.ler(consulta.conteudo())
    se (!(lote.statusLote in ['NAO_PROCESSADO', 'EM_PROCESSAMENTO'])) {
      tentativas = 99
    }
  }
  imprimir "Lote ${idLote}: ${lote.statusLote}"
  percorrer(lote.retorno ?: []) { item ->
    imprimir "  ${item.idIntegracao}: ${item.status} ${item.mensagem ?: ''}"
  }
  retornar lote
}

// ---- Pedido atual: data final de vigencia do requerimento ----
idGerado = parametros.idGerado?.valor
dtFim = parametros.dtFimVigencia?.valor
se (!idGerado) { suspender "Informe o idGerado do requerimento." }
se (!dtFim) { suspender "Informe a nova data final de vigencia." }

lote = [[
  idIntegracao: "VIGENCIA${idGerado}",
  manutencoesCalculos: [
    idGerado: [id: idGerado],
    dtFimVigencia: dtFim.formatar('yyyy-MM-dd')
  ]
]]
imprimir "Enviando: ${lote}"

idLote = enviarLote('manutencoesCalculos', 'PATCH', lote)
resultado = acompanharLote('manutencoesCalculos', idLote)

se (resultado?.statusLote == 'PROCESSADO') {
  imprimir "OK: requerimento ${idGerado} com fim de vigencia em ${dtFim.formatar('dd/MM/yyyy')}."
} senao {
  suspender "Lote ${idLote} terminou como ${resultado?.statusLote}. Veja o retorno acima."
}

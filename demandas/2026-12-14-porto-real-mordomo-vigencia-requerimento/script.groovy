// Mordomo de API do Maia - Tributos
// Envia registros ao Service Layer do Tributos (https://tributos.betha.cloud/service-layer-tributos/api).
// Documentacao: https://swagger.betha.cloud/?url=https://tributos.betha.cloud/service-layer-tributos/docs
//
// Pedido atual: PATCH em manutencoesCalculos (requerimentos/manutencoes de calculo)
// alterando so a data final de vigencia (dtFimVigencia) do requerimento.
// Ticket de origem: Movidesk 70947.
//
// Variavel de ambiente: token (chave de integracao da entidade)
// Parametros:
//   idGerado      (Inteiro, obrigatorio) id do requerimento (manutencoesCalculos.idGerado.id)
//   dtFimVigencia (Data, obrigatorio)    nova data final de vigencia

token = Variavel.token
idGerado = parametros.idGerado?.valor
dtFim = parametros.dtFimVigencia?.valor

conteudo = [
  idIntegracao: "$idGerado",
  manutencoesCalculos: [
    idGerado: [
      id: idGerado
    ],
    dtFimVigencia: dtFim.formatar('yyyy-MM-dd')
  ]
];

imprimir JSON.escrever(conteudo);

url = "https://tributos.betha.cloud/service-layer-tributos/api/manutencoesCalculos"
requisicao = Http.servico(url).chaveIntegracao(token)
requisicao = requisicao.PATCH(JSON.escrever(conteudo), Http.JSON)
imprimir "envio => ${requisicao.codigo()} => ${requisicao.conteudo()}"

se(!(requisicao.codigo() in 200..205)){
  imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
}

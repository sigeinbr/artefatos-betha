fonteOrganogramas = Dados.pessoal.v2.organogramas;
filtroOrganogramas = "configuracao.emUso = true"
organogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas,campos: "id, descricao, numero, configuracao.id")

fonteRemuneracoes = Dados.folha.v1.remuneracoes;

filtroRemuneracoes = Criterio.onde("subTipoProcessamento").contidoEm(parametros.subTipoProcessamento.selecionados.valor, [delimitador: "'"]).
  e("tipoProcessamento").contidoEm(parametros.tipoProcessamento.selecionados.valor, [delimitador: "'"]).
  e("competencia").contidoEm(parametros.competencia.toString())

dadosRemuneracoes = fonteRemuneracoes.busca(criterio: filtroRemuneracoes,campos: "matricula.organograma.configuracao.id, matricula(organograma(id, numero, descricao), id, tipo, dataInicioContrato), codigoMatricula(numero, contrato), id")
imprimir dadosRemuneracoes.size()
dadosRemuneracoes = dadosRemuneracoes.findAll{s -> !(s.matricula.organograma.id in organogramas*.id)}

imprimir dadosRemuneracoes.size()

arquivo = Arquivo.novo("organogramas invalidos.csv", 'csv', [delimitador: ";"])

arquivo.escrever("matricula; codigo matricula; id config organograma; id organograma; numero organograma; descricao organograma; ativo; novo config organograma; novo id organograma; novo numero organograma; nova descricao organograma; lote")
arquivo.novaLinha()
percorrer (dadosRemuneracoes) { r ->
  imprimir r
  novoOrganograma = organogramas.find{s -> s.numero == r.matricula.organograma.numero}
  
  arquivo.escrever(r.codigoMatricula.numero)
  arquivo.escrever(r.codigoMatricula.contrato)
  arquivo.escrever(r.matricula.organograma.configuracao.id)
  arquivo.escrever(r.matricula.organograma.id)
  arquivo.escrever(r.matricula.organograma.numero)
  arquivo.escrever(r.matricula.organograma.descricao)
  arquivo.escrever("falso")
  arquivo.escrever(novoOrganograma.configuracao.id)
  arquivo.escrever(novoOrganograma.id)
  arquivo.escrever(novoOrganograma.numero)
  arquivo.escrever(novoOrganograma.descricao)
  
  
  se(parametros.resolver.selecionado.valor == "sim"){
    //da get, substitui o id da configuracao e devolve a api, confira se é somente isso que precisa antes de executar.
    token = Variavel.TOKEN_FOLHA
    se(r.matricula.organograma.configuracao.id != novoOrganograma.configuracao.id && novoOrganograma.numero == r.matricula.organograma.numero){
      conteudo = Http.servico("https://pessoal.betha.cloud/service-layer/v1/api/historico-matricula/$r.matricula.id")
      .chaveIntegracao(token)
      .GET().json()
      
      imprimir novoOrganograma.id, conteudo
      conteudo.organograma.id = novoOrganograma.id
      //conteudo.organograma.configuracao.id = novoOrganograma.configuracao.id
      resposta = [[idIntegracao: "$r.id", idGerado: r.id, conteudo: conteudo]]
      resposta = JSON.escrever(resposta)
      imprimir "resposta alterada: $resposta"
      token = Http.servico("https://pessoal.betha.cloud/service-layer/v1/api/historico-matricula")
      .chaveIntegracao(token).POST(resposta, Http.JSON).json()
      arquivo.escrever(token?.id?:"enviado")
    }senao{
      arquivo.escrever("Nao alterado. Numero do organograma é diferente.")
    }
    
  }
  arquivo.novaLinha()
  
}

Resultado.arquivo(arquivo)
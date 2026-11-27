fonteMateriais = Dados.compras.v1.materiais;
filtroMateriais = "grupo.id = 126006 and dataCriacao >= '2026-05-01 00:00:00' and dataCriacao <= '2026-05-31 23:59:59'"
//filtroMateriais = ""
dadosMateriais = fonteMateriais.busca(criterio: filtroMateriais, campos: "id, descricao, grupo(id, descricao), dataCriacao")

imprimir dadosMateriais.size()

percorrer (dadosMateriais) { m ->
  imprimir m
  
  idEspecificacao = 0
  
  fonteEspecificacoes = Dados.compras.v1.materiais.especificacoes;
  filtroEspecificacoes = "material.id = $m.id"
  //filtroEspecificacoes = "material.id = 71763049"
  dadosEspecificacoes = fonteEspecificacoes.busca(criterio: filtroEspecificacoes, campos: "id", primeiro: true)
  
  idEspecificacao = dadosEspecificacoes.id

conteudo = [
  
  solicitacao: [
    id: 6496288
  ],
  materialEspecificacao: [
    id: idEspecificacao
    //id: 36994571
  ],
  material: [
    id: m.id
    //id: 71763049
  ],
  numero: 0,
  quantidade: 1,
  valorUnitario: 0,
  valorTotal: 0,
  status: [
    valor: "EM_EDICAO",
    descricao: "EM_EDICAO"
  ]
  
]
imprimir conteudo

/*url = "https://services.compras.betha.cloud/compras-services/api/exercicios/2025/solicitacoes/6496288/itens"
requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
requisicao = requisicao.POST(JSON.escrever(conteudo), Http.JSON);
//requisicao.imprimir()
if(requisicao.sucesso()){
  imprimir "Material inserido com sucesso: " + requisicao.conteudo()
}else{
  imprimir "Erro ao inserir o material: ${requisicao.conteudo()}"
}*/
  
}
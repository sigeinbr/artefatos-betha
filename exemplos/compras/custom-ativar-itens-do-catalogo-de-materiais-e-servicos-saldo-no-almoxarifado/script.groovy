// Organiza os parâmetros recebidos;
p_almoxarifado = parametros.p_almoxarifado.selecionados.valor;
p_dataFin = parametros.p_datafin?.valor?:nulo;
p_descricaoCompl = parametros.p_descricaoCompl?.selecionado?.valor?:nulo;

// Adicionando segundos na data
se(p_dataFin?:nulo){
  p_dataFin = Datas.dataHora(p_dataFin.ano, p_dataFin.mes, p_dataFin.dia + 1, 0, 0)
}
imprimir p_dataFin

//variaveis extras
totalGeral = 0

// Lista dos materiais que possuem saldo na data informada
materiaisComSaldo = []

// Percorrendo os movimentos
fonteMA = Dados.almoxarifado.v1.movimentoAlmoxarifado

criterioMA = Criterio.onde("almoxarifado.id")
.contidoEm(p_almoxarifado, [delimitador: ""])
.e("dataHoraMovimento").menorQue(p_dataFin)

camposMA = "tipoMovimento, material(id, descricaoCompleta, descricao, codigoMaterial, unidadeMedida.simbolo), materialEspecificacao.descricao, quantidadeMovimento, valorTotalMovimento, dataHoraMovimento"

dadosMA = fonteMA.busca(
  campos: camposMA,
  criterio: criterioMA
)

dadosMA = dadosMA.groupBy { [
  idMaterial: it.material.id,
  descMaterial: p_descricaoCompl == "SIM" ?
  it.material.descricaoCompleta : it.material.descricao,
  descEspecif: it.materialEspecificacao.descricao,
  codMaterial: it.material.codigoMaterial,
  unidadeMedida: it.material.unidadeMedida.simbolo
] }

// Calculando saldos
dadosMA.sort { a, b ->
  a.key.descMaterial <=> b.key.descMaterial ?:
  a.key.codMaterial <=> b.key.codMaterial
}.each { k, v ->
  
  saldoFisico = v.sum { a ->
    a.tipoMovimento == "ENTRADA" ?
      a.quantidadeMovimento : -a.quantidadeMovimento
  } ?: 0
  
  saldoFinanceiro = v.sum { a ->
    a.tipoMovimento == "ENTRADA" ?
      a.valorTotalMovimento : -a.valorTotalMovimento
  } ?: 0
  
  // Guarda o ID quando o saldo físico for positivo
  if (saldoFisico > 0) {
    se (!materiaisComSaldo.contains(k.idMaterial)) {
      materiaisComSaldo << k.idMaterial
    }
  }
  
  // Reativando os materiais que possuem saldo
  se (materiaisComSaldo.size() > 0) {
    
    fonteMateriais = Dados.compras.v1.materiais
    
    criterioMateriais = Criterio.onde("id")
    .contidoEm(materiaisComSaldo, [delimitador: ""])
    
    dadosMateriais = fonteMateriais.busca(
      criterio: criterioMateriais,
      campos: "id, codigoMaterial, ativo"
    )
    
    percorrer(dadosMateriais) { itemMateriais ->
      
      se (itemMateriais.ativo == false) {
        
        conteudo = [
          ativo: true
        ]
        
        url = "https://services.compras.betha.cloud/compras-services/api/materiais/${itemMateriais.id}"
        
        requisicao = Http.servico(url)
        .chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
        
        requisicao = requisicao.PATCH(conteudo, Http.JSON)
        requisicao.imprimir()
      }
    }
  }
}
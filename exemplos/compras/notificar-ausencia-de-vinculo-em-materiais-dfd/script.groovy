p_exercicio = parametros.p_exercicio.valor
p_entidade = parametros.p_entidade.selecionado.valor

fonteItens = Dados.compras.v1.documentoFormalizacaoDemanda.itens;

criterioItens = "parametroExercicio.exercicio = $p_exercicio"

dadosItens = fonteItens.busca(campos: "materialEspecificacao(identificadorComprasNet, descricao, codigoEspecificacao, material(codigoMaterial)), documentoFormalizacaoDemanda(entidade.id, numeroDocumento, organograma(numero, descricao))", criterio: criterioItens)

dadosItens = dadosItens.findAll{it.documentoFormalizacaoDemanda.entidade.id == p_entidade.toInteger()}

listaCATMAT = []

percorrer (dadosItens) { itemItens ->
  imprimir itemItens.materialEspecificacao.identificadorComprasNet
  se (itemItens.materialEspecificacao.identificadorComprasNet == 0 || itemItens.materialEspecificacao.identificadorComprasNet == null) {
    item = [DFD: itemItens.documentoFormalizacaoDemanda.numeroDocumento,
            organograma: itemItens.documentoFormalizacaoDemanda.organograma.numero,
            orgDescricao: itemItens.documentoFormalizacaoDemanda.organograma.descricao,
            codigo: itemItens.materialEspecificacao.material.codigoMaterial,
            descEspecificacao: itemItens.materialEspecificacao.descricao,
            codEspecificacao: itemItens.materialEspecificacao.codigoEspecificacao
           ]
    listaCATMAT<<item
  }
}

listaCATMAT = listaCATMAT.groupBy{[
  DFD:it.DFD,
  organograma:it.organograma,
  orgDescricao:it.orgDescricao
]}.sort{it.key.DFD}

listaCATMAT = listaCATMAT.groupBy{it.key.organograma}.sort()

listaCATMAT.each{organograma, listaDFDs ->
   orgDescricao = ''
  
  listaDFDs.each{k,v ->
    orgDescricao = k.orgDescricao
  }

  assuntoEmail = "CATMAT ausente nos DFDs do organograma $organograma - $orgDescricao"
  textoEmail = "<p>Os seguintes Documentos de Formalização de Demanda (DFDs) possuem itens e suas especificações sem Código CATMAT/CATSER.</p>"
  
  textoEmail += "<h2>$organograma - $orgDescricao</h2>"
  listaDFDs.each{k,v -> 
    textoEmail += """
      <h3>DFD: ${k.DFD}</h3>
      <table border="1" cellpadding="10">
          <tr>
              <th>Código</th>
              <th>Descrição</th>
              <th>Código Especificação</th>
          </tr>
    """
    percorrer (v.sort{it.codigo}) {material ->
    textoEmail+="""
      <tr>
          <th>${material.codigo}</th> 
          <th>${material.descEspecificacao}</th>
          <th>${material.codEspecificacao}</th>
      </tr>
    """
    }
    textoEmail += "</table>"
  }
  destinatario = ''
  se (organograma.substring(0,2) == '01') {
    destinatario = 'pedro.souza@atendimentocloud.com.br'
  }
  imprimir destinatario, organograma
  se (destinatario != '') {
  	email = Email.novo().de('betha@betha.com.br','Betha Sistemas').para(destinatario,"Usuário interessado")
      .assunto(assuntoEmail)
      .mensagemHtml(textoEmail)
      .enviar()
  }
}
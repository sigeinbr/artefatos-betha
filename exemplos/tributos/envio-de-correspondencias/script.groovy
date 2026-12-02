// Fontes
fonteContribuintes = Dados.tributos.v2.contribuintes;
fonteNotificacoesDebitos = Dados.tributos.v2.notificacoes.debitos;
fonteEntidades = Dados.suite.licenciamento.v1.entidades;

// Parâmetros
entidade = fonteEntidades.busca(campos: "nome", primeiro: true).nome

hoje = Datas.hoje().formatar("yyyy-MM-dd")
p_tipo = parametros.tipo.selecionados.valor
imprimir p_tipo

// Variávies
listaEnvios = []

// NOTIFICAÇÕES DE DÉBITOS NOVAS ---------------------------------------------------------------------------------------------------------------
se ("notificacao_lancamento" in p_tipo) {
  filtroDocumentos = "cancelada = 'NAO' and dtEmissao = '${hoje}'"
  dadosNotificacoesDebitos = fonteNotificacoesDebitos.busca(criterio: filtroDocumentos)
  dadosNotificacoesDebitos = dadosNotificacoesDebitos.groupBy{it.idLancamento}.each{ knd, vnb ->
    periodo = vnb[0].configGeracaoParcelas.configuracoesParcelas.ano + "/" + vnb.collect{it.parcela}.unique().join(",")
    valor = vnb.sum{it.valorTotalParcela}
    
    vnb = vnb[0]
    
    dadosContribuinte = fonteContribuintes.busca(criterio: "id = ${vnb.contribuinte.id}", primeiro: true)
        
    envio = [
      tipo: "notificacao_lancamento",
      id: knd,
      id_pessoa: vnb.contribuinte.id,
      email: dadosContribuinte.email,
      telefone: dadosContribuinte.telefone,
      
      conteudo: [
        contribuinte: dadosContribuinte.nome.esquerda(30),
        entidade: entidade,
        credito: vnb.creditoTributario.abreviatura,
        periodo: periodo,
        valor: valor
      ]
    ]
    
    listaEnvios << envio
  }
}
  
// FAZENDO OS ENVIOS ---------------------------------------------------------------------------------------------------------------
percorrer (listaEnvios) { env ->
  imprimir "env", env
  conteudo = [
    messaging_product: "whatsapp",
    to: "5521964210978",
    type: "template",
    template: [
      name: "notificacao",
      language: [code: "pt_BR"],
      components: [
        [
          type: "header",
          parameters: [
            [
              type: "text",
              parameter_name: "contribuinte",
              text: env.conteudo.contribuinte
            ]
          ]
        ],
        [
          type: "body",
          parameters: [
            [
              type: "text",
              parameter_name: "entidade",
              text: env.conteudo.entidade
            ],
            [
              type: "text",
              parameter_name: "credito",
              text: env.conteudo.credito
            ],
            [
              type: "text",
              parameter_name: "perido",
              text: env.conteudo.periodo
            ],
            [
              type: "text",
              parameter_name: "valor",
              text: env.conteudo.valor.toString()
            ],
            [
              type: "text",
              parameter_name: "link",
              text: "https://e-gov.betha.com.br/cdweb"
            ]
          ]
        ]
      ]
    ]
  ]
    
  resposta = Http.servico('https://graph.facebook.com/v22.0/797796470085887/messages')
  	.cabecalho('Authorization', 'Bearer <REDIGIDO>')
    .POST(conteudo, Http.JSON)
  
  imprimir "resp", resposta.conteudo()
}
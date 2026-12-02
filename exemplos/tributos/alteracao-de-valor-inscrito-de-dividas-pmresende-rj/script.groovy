urlTrib = "https://tributos.betha.cloud/service-layer-tributos"
urlProc = "https://procuradoria.betha.cloud/service-layer-procuradoria"

// FUNCTIONS
getLoteRetorno = { sistema, api, idLote ->
  url = ""
  
  switch(sistema) { 
    case "tributos":
      url = "${urlTrib}/api";
      break;
    case "procuradoria":
      url = "${urlProc}/api";
      break;
  }
  
  verifica = Http.servico("${url}/${api}/${idLote}")
    .cabecalho('Authorization','Bearer ' + token)
    .GET();
  
  se (verifica.codigo() != 200) { suspender "Problemas ao ler lote da api (${api}), sistema (${sistema})! -> " + verifica.conteudo(); }
  
  retornar JSON.ler(verifica.conteudo())
}

verificaLoteRetorno = { sistema, api, idLote ->
  lote = getLoteRetorno(sistema, api, idLote)
  
  while (lote.statusLote in ["NAO_PROCESSADO", "EM_PROCESSAMENTO"]) { esperar 2.segundos; lote = getLoteRetorno(sistema, api, idLote); }
  
  retornos = lote.retorno
  
  percorrer (retornos) { item ->
    se (item.status != "SUCESSO") {
      imprimir lote
      suspender "Problemas no SL: (${api}), sistema (${sistema})! -> ";
    }
  }
  
  retornar true
}

// FONTES
fonteRegistro = Dados.tributos.v2.tabelaAuxiliar.registro
fonteDividas = Dados.tributos.v2.dividas
fonteReceitas = Dados.tributos.v2.dividas.receitas
fonteDividasProc = Dados.procuradoria.v2.dividas
fonteReceitasProc = Dados.procuradoria.v1.dividasReceitas
fonteTabelasAuxiliares = Dados.tributos.v2.tabelasAuxiliares
fonteTabAuxiliarRegistro = Dados.tributos.v2.tabelaAuxiliar.registros

// PARÂMETROS
dividaCodigo = parametros.codigo.valor
processo = parametros.processo.valor
observacao = parametros.observacao.valor
valor = parametros.valor.valor

// MONTAGEM
codigoTabelaAuxiliar = fonteTabelasAuxiliares.busca(criterio: "descricao = 'Variáveis globais'",campos: "codigoTabelaAuxiliar", primeiro: true).codigoTabelaAuxiliar

// Verificar se a dívida existe e se está em aberto
tribDadosDividas = fonteDividas.busca(criterio: "codigoLong = ${dividaCodigo} and situacaoDivida = 'ABERTO'", primeiro: true)
tribDadosDividasReceitas = fonteReceitas.busca(criterio: "divida.codigoLong = ${dividaCodigo}")
procDadosDividas = fonteDividasProc.buscar(criterio: "idUnico = ${dividaCodigo} and situacaoDivida = 'ABERTO'", primeiro: true)
procDadosDividasReceitas = fonteReceitasProc.buscar(criterio: "idDivida = ${procDadosDividas.id}")
percorrer (tribDadosDividasReceitas) {
  imprimir it
}

// Validações
se (!codigoTabelaAuxiliar) { suspender "Não foi encontrado a tabela de variáveis globais!" }
se (!tribDadosDividas) { suspender "A dívida não foi encontrada ou não está em aberto!" }
se (tribDadosDividasReceitas.size() > 1) { suspender "A dívida possui mais de uma receita!" }
valorSaldo = (fonteReceitas.busca(criterio: "divida.codigoLong = ${dividaCodigo}").sum{it -> it.valorSaldo}) + (valor - tribDadosDividas.valorTributoInscrito)
se (valorSaldo <= 0) { suspender "O saldo da dívida não pode ser zero!" }

// Buscando token
token = fonteRegistro.busca(campos: "campo1",parametros:["codigoTabelaAuxiliar":codigoTabelaAuxiliar,"idCampo":1,"valorCampo":"token"], primeiro: true).campo2

// Passo 1 -> Alterar o valor inscrito e saldo na dívida no tributos
divida = [
  idIntegracao: tribDadosDividas.id,
  dividas: [
    idGerado: [
      id: tribDadosDividas.id
    ],
    valorInscrito: valor,
    valorSaldo: valorSaldo
  ]
]

servico = Http.servico("${urlTrib}/api/dividas")
  .cabecalho('Authorization','Bearer ' + token)
  .PATCH(JSON.escrever(divida), Http.JSON);

se (servico.codigo() != 200) { suspender servico.conteudo() } 

idLote = JSON.ler(servico.conteudo()).idLote

ret = verificaLoteRetorno("tributos", "dividas", idLote)

// Passo 2 -> Alterar o valor inscrito e saldo na receita da dívida no tributos
dividasReceitas = []
percorrer (tribDadosDividasReceitas) { tdr ->
  receita = [
    idIntegracao: tdr.id,
    dividasReceitas: [
      idGerado: [
        id: tdr.id
      ],
      valorInscrito: valor,
      valorSaldo: tdr.valorSaldo + (valor - tdr.valorTributoInscrito)
    ]
  ]
  
  dividasReceitas << receita
}

servico = Http.servico("${urlTrib}/api/dividasReceitas")
  .cabecalho('Authorization','Bearer ' + token)
  .PATCH(JSON.escrever(dividasReceitas), Http.JSON);

se (servico.codigo() != 200) { suspender servico.conteudo() } 

idLote = JSON.ler(servico.conteudo()).idLote

ret = verificaLoteRetorno("tributos", "dividasReceitas", idLote)

// Passo 3 -> Registra uma avervação na dívida no tributos
dividasMovtos = [
  idIntegracao: tribDadosDividas.id,
  dividasMovtos: [
    idDividas: tribDadosDividas.id,
    nroProcesso: processo,
    tiposMovimentacoesDivida: "AVERBACAO",
    comentario: "Alteração de valor inscrito para: ${valor}. Obs.: ${observacao}" + " [USUÁRIO: ${usuario.id}]."
  ]
]

servico = Http.servico("${urlTrib}/api/dividasMovtos")
  .cabecalho('Authorization','Bearer ' + token)
  .POST(JSON.escrever(dividasMovtos), Http.JSON);

se (servico.codigo() != 200) { suspender servico.conteudo() } 

idLote = JSON.ler(servico.conteudo()).idLote

ret = verificaLoteRetorno("tributos", "dividasMovtos", idLote)

// Passo 4 -> Alterar o valor inscrito e saldo na dívida no procuradoria
divida = [
  idIntegracao: procDadosDividas.id,
  dividas: [
    idGerado: [
      id: procDadosDividas.id
    ],
    valorInscrito: valor,
    valorSaldo: valorSaldo
  ]
]

servico = Http.servico("${urlProc}/api/dividas")
  .cabecalho('Authorization','Bearer ' + token)
  .PATCH(JSON.escrever(divida), Http.JSON);

se (servico.codigo() != 200) { suspender servico.conteudo() } 

idLote = JSON.ler(servico.conteudo()).idLote

ret = verificaLoteRetorno("procuradoria", "dividas", idLote)

// Passo 5 -> Alterar o valor inscrito e saldo na receita da dívida no procuradoria
dividasReceitas = []
percorrer (procDadosDividasReceitas) { tdr ->
  receita = [
    idIntegracao: tdr.id,
    dividasReceitas: [
      idGerado: [
        id: tdr.id
      ],
      valorInscrito: valor,
      valorSaldo: tdr.valorSaldoAtual + (valor - tdr.valorInscritoCredito)
    ]
  ]
  
  dividasReceitas << receita
}

servico = Http.servico("${urlProc}/api/dividasReceitas")
  .cabecalho('Authorization','Bearer ' + token)
  .PATCH(JSON.escrever(dividasReceitas), Http.JSON);

se (servico.codigo() != 200) { suspender servico.conteudo() } 

idLote = JSON.ler(servico.conteudo()).idLote

ret = verificaLoteRetorno("procuradoria", "dividasReceitas", idLote)

// Passo 6 -> Registra na tabela "Alteração de Valor Inscrito de Dívidas"
codigoTabelaAuxiliar = fonteTabelasAuxiliares.busca(criterio: "descricao = 'Alteração de Valor Inscrito de Dívidas'",campos: "codigoTabelaAuxiliar", primeiro: true).codigoTabelaAuxiliar

retorno = fonteTabAuxiliarRegistro.cria(
  parametros: [codigoTabelaAuxiliar: codigoTabelaAuxiliar],
  conteudo: [
    campo1: dividaCodigo,
    campo2: Datas.hoje(),
    campo3: tribDadosDividas.valorTributoInscrito,
    campo4: valor,
    campo5: observacao,
  ]
);

se (retorno) {
  Notificacao.nova("Alteração de valor inscrito de dívida efetuado com sucesso!").para(usuario.id).enviar()
} senao {
  suspender "Problemas ao concluir a alteração!"
}
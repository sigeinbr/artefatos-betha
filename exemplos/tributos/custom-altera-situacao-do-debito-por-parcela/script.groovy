
arquivo = Arquivo.novo('Registro_de_execucao.txt');

datahora = Datas.hoje().formatar('dd/MM/yyyy  HH:mm:ss');

fonteDebitos = Dados.tributos.v2.debitos;
filtroDebitos = "ano = ${parametros.ano.valor} and nroParcela >= ${parametros.parcelaInicial.valor} and nroParcela <= ${parametros.parcelaFinal.valor} and idCredito = ${parametros.credito.selecionado} and contribuinte.id = ${parametros.Contribuinte.selecionado} and idLancamento = ${parametros.lancamento.valor} and referente.identificador = '${parametros.refer.valor}' and situacao = '${parametros.situacaoAtual.selecionado}'";
dadosDebitos = fonteDebitos.busca(criterio: filtroDebitos)

Debitos = [];
Lancamento = [];
vlrminimo = parametros.valor_minimo.valor;
vlrmaximo = parametros.valor_maximo.valor;
ticket  = parametros.Ticket.valor;

arquivo.escrever("Parametros usados na alteração de dados - Solicitação do ticket: " + ticket + ' - ' + datahora)
arquivo.novaLinha()
arquivo.escrever("Ano :" + parametros.ano.valor)
arquivo.novaLinha()
arquivo.escrever("id contribuinte Atual: "+ parametros.Contribuinte.selecionado.valor + " - nome  " + (Dados.tributos.v2.contribuintes.busca(criterio: "id = " + parametros.Contribuinte.selecionado.valor, primeiro: true)?.nome) +  " - Código: " + (Dados.tributos.v2.contribuintes.busca(criterio: "id = " + parametros.Contribuinte.selecionado.valor, primeiro: true)?.codigo))
arquivo.novaLinha()
arquivo.escrever("codigo do referente: " + parametros.refer.valor)
arquivo.novaLinha()
arquivo.escrever("id dos Créditos: " + parametros.credito.selecionado + " - " + (Dados.tributos.v2.debitos.busca(criterio: "idCredito = " + parametros.credito.selecionado, primeiro: true)?.descricaoCredito))
arquivo.novaLinha()
arquivo.escrever("Parcela Inicial: " + parametros.parcelaInicial.valor)
arquivo.novaLinha()
arquivo.escrever("Parcela Final: " + parametros.parcelaFinal.valor)
arquivo.novaLinha()
arquivo.escrever("Valor mínimo da parcela: " + parametros.valor_minimo.valor)
arquivo.novaLinha()
arquivo.escrever("Valor máximo da parcela: " + parametros.valor_maximo.valor)
arquivo.novaLinha()
arquivo.escrever("Situação dos Débitos: " + parametros.situacaoAtual.selecionado)
arquivo.novaLinha()
arquivo.escrever("Situação dos Débitos após alteração: " + parametros.situacaoAlterar.selecionado)
arquivo.novaLinha()
arquivo.novaLinha()

percorrer (dadosDebitos) {dadosDebitos ->
  
   se ( vlrminimo != 0 || vlrminimo != ' '){
  
     se( dadosDebitos.vlLancado >= vlrminimo & dadosDebitos.vlLancado <= vlrmaximo){
  
  Debitos << [
    idIntegracao: 'PATCH Ticket '+ ticket + ' - ' + dadosDebitos.id,
    guias: [
      idGerado: [
        id: dadosDebitos.id
      ],
      situacao: parametros.situacaoAlterar.selecionado.toString(),
      idPessoaAtual: dadosDebitos.idContribuinte
    ]
  ]     
  se(indice == 0){    
    Lancamento << [
      idIntegracao: 'PATCH Ticket '+ ticket + ' - ' + dadosDebitos.idLancamento,
      lancamentos: [
        idGerado: [
          id: dadosDebitos.idLancamento
        ],
        situacao: (parametros.situacaoAlterar.selecionado.toString() == 'CANCELADA' ? 'CANCELADO' : parametros.situacaoAlterar.selecionado.toString() == 'SUSPENSA' ? 'SUSPENSO' : 'ABERTO'),
        idPessoaAtual: dadosDebitos.idContribuinte
      ]
    ]    
  }
}
}
    arquivo.novaLinha()  
 arquivo.escrever("id do lancamento: " + dadosDebitos.idLancamento)
     arquivo.novaLinha()
 arquivo.escrever("id do Débito: " + dadosDebitos.id)
     arquivo.novaLinha()
 arquivo.escrever("Crédito: " + dadosDebitos.abreviaturaCredito)
     arquivo.novaLinha() 
 arquivo.escrever("Ano: " + dadosDebitos.ano)
     arquivo.novaLinha() 
 arquivo.escrever("Nr Parcela: " + dadosDebitos.nroParcela)
     arquivo.novaLinha() 
 arquivo.escrever("Situacao: " + dadosDebitos.situacao.valor)
     arquivo.novaLinha() 
 arquivo.escrever("Valor Lançado: " + dadosDebitos.vlLancado)
     arquivo.novaLinha() 
 arquivo.escrever("Referente: " + dadosDebitos.referente.codigo + " - " + dadosDebitos.referente.tipo.valor)
     arquivo.novaLinha() 
 arquivo.escrever("Contribuinte Atual: " + (Dados.tributos.v2.contribuintes.busca(criterio: "id = " + dadosDebitos.idContribuinte, primeiro: true)?.nome) +  " - Código: " + (Dados.tributos.v2.contribuintes.busca(criterio: "id = " + dadosDebitos.idContribuinte, primeiro: true)?.codigo))
 arquivo.novaLinha()
 arquivo.novaLinha()    
}


se (Debitos.size() > 0){
  //Atualiza o Débito
  json = Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/guias")
              .cabecalho('Authorization','Bearer ' + parametros.token?.valor)
              .cabecalho('Content-Type','application/json')
              .PATCH(Debitos,Http.JSON);
  
  imprimir json.codigo() + ' - ' + json.conteudo()
  arquivo.escrever(json.codigo() + ' - ' + json.conteudo())
   arquivo.novaLinha() 
  imprimir Debitos
  arquivo.escrever(Debitos)
   arquivo.novaLinha() 
  
  se(json.codigo() == 200){
    Notificacao.nova('Altera a situação do débito enviado para Processamento !').para(usuario.id).enviar()
  }senao{
    Notificacao.nova('Erro ao enviar a alteração do débito para Processamento !').para(usuario.id).enviar()
  }
  //Atualiza o Lançamento
  json = Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/lancamentos")
              .cabecalho('Authorization','Bearer ' + parametros.token?.valor)
              .cabecalho('Content-Type','application/json')
              .PATCH(Lancamento,Http.JSON);
  
  imprimir json.codigo() + ' - ' + json.conteudo()
  arquivo.escrever(json.codigo() + ' - ' + json.conteudo())
   arquivo.novaLinha() 
  imprimir Lancamento
  arquivo.escrever(Lancamento)
   arquivo.novaLinha() 
  
  se (json.codigo() == 200){
    Notificacao.nova('Script enviado para Processamento !').para(usuario.id).enviar()
    arquivo.escrever('Script enviado para Processamento !')
    arquivo.novaLinha() 
  }senao{
    Notificacao.nova('Erro ao enviar Script para Processamento !').para(usuario.id).enviar()
    arquivo.escrever('Erro ao enviar Script Processamento !')
    arquivo.novaLinha() 
    
  }
}senao{
  Notificacao.nova('Não foram enviados dados processamento. Verifique os parametros informados !').para(usuario.id).enviar()
  imprimir 'Não foram enviados dados processamento. Verifique os parametros informados !'
  arquivo.escrever('Não foram enviados dados processamento. Verifique os parametros informados !')
  arquivo.novaLinha() 
}

arquivo.novaLinha() 
arquivo.novaLinha() 
arquivo.novaLinha() 
arquivo.escrever("Fim da execução")

Resultado.arquivo(arquivo);

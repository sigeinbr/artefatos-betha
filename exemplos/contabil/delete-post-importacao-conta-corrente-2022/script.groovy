entidade = parametros.entidade.selecionado.valor
ano = parametros.ano.valor
arquivo = parametros.arquivo?.valor?:nulo
acao = parametros.acao.selecionado.valor


app_context = parametros.app_context.valor
authorization = parametros.authorization.valor
user_access = parametros.user_access.valor

listaContas = []
se(arquivo != nulo){
  arquivo = Arquivo.ler(arquivo, 'txt', [ encoding: 'UTF-8' ])
  percorrer(enquanto: { arquivo.contemProximaLinha() }) {
    texto = arquivo.lerLinha()
    contaCorrente = texto.split("\t")[0]
    contaContabil = texto.split("\t")[1]
    listaContas << [contaCorrente: contaCorrente, contaContabil: contaContabil]
  }
}
listaContasCorrentesUnicas = listaContas.contaCorrente.unique()
imprimir "contasCorrentes: $listaContasCorrentesUnicas"

se(acao == "DELETAR"){
  fonteConfiguracaoContaCorrenteMascarasContas = Dados.contabilidade.v1.configuracaoContaCorrenteMascarasContas;
  campos = "id, mascara, configuracao(id, exercicio(ano), entidade(nome, id), configuracao(id, descricao), lote, descricao), mascaraReduzida"
  filtro = Criterio.onde("configuracao.exercicio.ano").igual(ano).
    e("configuracao.configuracao.id").igual(5817).
    e("configuracao.entidade.id").igual(entidade,[delimitador: ""]).
    e("configuracao.descricao").contidoEm(listaContasCorrentesUnicas, [delimitador:"'"]).
    e("configuracao.lote").igual("SICONFI")
  imprimir "Filtro: $filtro"
  dadosConfiguracaoContaCorrenteMascarasContas = fonteConfiguracaoContaCorrenteMascarasContas.busca(campos: campos, criterio: filtro)
  
  percorrer (dadosConfiguracaoContaCorrenteMascarasContas) { cc ->
    configId = cc.configuracao.configuracao.id
    contaCorrenteId = cc.configuracao.id
    id = cc.id
    imprimir "$cc.configuracao.descricao; configId: $configId; contaCorrente: $contaCorrenteId; id: $id >> $cc"
    url = "https://esc-api-rest.cloud.betha.com.br/escrituracao/api/configuracoes-planos-contas/$configId/contas-correntes/configuracoes/$contaCorrenteId/mascaras-contas-contabeis/$id"
    imprimir "URL: $url"
    
    resultado = Http.servico(url).
      cabecalho("Authorization", authorization).
      cabecalho("app-context", app_context).
      cabecalho("user-access", user_access).
      DELETE();
    resultado.imprimir()
  }
}
se(acao == "POST"){
  fonteConfiguracaoContaCorrente = Dados.contabilidade.v1.configuracaoContaCorrente;
  filtroConfiguracaoContaCorrente = "entidade.id = $entidade and lote = 'SICONFI' and exercicio.ano = $ano"
  dadosConfiguracaoContaCorrente = fonteConfiguracaoContaCorrente.busca(criterio: filtroConfiguracaoContaCorrente,campos: "id, configuracao(id, descricao), lote, descricao")
  mapaConta = [:]
  percorrer (dadosConfiguracaoContaCorrente) { cc ->
    chave = [descricao: cc.descricao]
    mapaConta[chave] = [
      configId: cc.configuracao.id,
      contaCorrenteId: cc.id
    ]
  }
  mapaRetorno = [:]
  percorrer(listaContas){ cc ->
    chave = [descricao: cc.contaCorrente]
    mascara = cc.contaContabil
    
    se(mapaConta[chave]){
      configId = mapaConta[chave].configId
      contaCorrenteId = mapaConta[chave].contaCorrenteId
      url = "https://esc-api-rest.cloud.betha.com.br/escrituracao/api/configuracoes-planos-contas/$configId/contas-correntes/configuracoes/$contaCorrenteId/mascaras-contas-contabeis"
      conteudo = [mascara: mascara]
      imprimir "URL: $url"
      resultado = Http.servico(url).
      cabecalho("Authorization", authorization).
      cabecalho("app-context", app_context).
      cabecalho("user-access", user_access).
      POST(conteudo, Http.JSON).json()
      
      se(resultado?.mascara?:"" == mascara){
        chave = [contaCorrente: cc.contaCorrente, url: url, erros: false]
        se(mapaRetorno[chave]){
          mapaRetorno[chave].registros += 1
        }senao{
          mapaRetorno[chave] = [
            registros: 1
          ]
        }
      }senao{
        chave = [contaCorrente: cc.contaCorrente, url: url, erros: true]
        se(mapaRetorno[chave]){
          mapaRetorno[chave].registros += 1
          mapaRetorno[chave].erros << resultado
        }senao{
          mapaRetorno[chave] = [
            registros: 1,
            erros: [resultado]
          ]
        }
      }
    }
  }
  imprimir "---------------------- Retorno dos lotes ----------------------"
  mapaRetorno.each { k, v ->
    totalErros = 0
    totalSucesso = 0
    se(k.erros){
      erros = v.erros.unique()
      totalErros +=v.registros
      imprimir "$k.contaCorrente importado com $v.registros registros com erro. ($erros)"
    }senao{
      totalSucesso += v.registros
      imprimir "$k.contaCorrente importado com $v.registros registros com sucesso."
    }
    imprimir "Total registros com sucesso: $totalSucesso; total de erros: $totalErros"
}
}

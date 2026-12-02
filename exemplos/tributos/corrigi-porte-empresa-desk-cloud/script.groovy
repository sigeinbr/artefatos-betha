removerLetras = {a ->
  return a.expressao(~/[à|á|ã|â]/).substituirPor("")
  .expressao(~/[Á|Ã|À|Â]/).substituirPor("")
  .expressao(~/[é|ê]/).substituirPor("")
  .expressao(~/[É|É]/).substituirPor("")
  .expressao(~/[í|î]/).substituirPor("")  
  .expressao(~/[Í|Î]/).substituirPor("")  
  .expressao(~/[õ|ó|ô]/).substituirPor("")  
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("")
  .expressao(~/[ü|ú|û]/).substituirPor("")
  .expressao(~/[Ú|Ü|Û]/).substituirPor("")
  .expressao(~/[ç]/).substituirPor("")
  .expressao(~/[Ç]/).substituirPor("")
  .expressao(~/ /).substituirPor("")
  .expressao(~/	/).substituirPor("")
  .expressao(~/[A-z]/).substituirPor("")
  .expressao(~/[,|\\n\|\/\|-|_||.|!|@|#|$|%|¨|&||^|´|.||:|;|)|(|%|\-|]/).substituirPor("")              
}
//credenciais de tela
bearer = 'Bearer <REDIGIDO>'
userAcess = '3V1r5V9pwbI='

// estruturas do arquivo deve ser separado em ; e os campos: codigo pessoa;cnpj;inscricaoEstadual;porteEmpresa

arquivoLido = Arquivo.ler(parametros.arquivoLido.valor, 'csv', [delimitador: ';', encoding: 'iso-8859-1']);
// PERCORRENDO AS LINHAS DO ARQUIVO LIDO //
percorrer(enquanto: { arquivoLido.contemProximaLinha() }){  
  linha = arquivoLido.lerLinha();
  composicao = Caracteres.dividir(linha, ~/\;/); 
  
  //pessoas no arquivo
  pessoa = Dados.tributos.v2.contribuintes.busca(criterio:"codigo = '${composicao[0]}'")  
  percorrer (pessoa) { p ->
    teveAlteracao = 0
    imprimir p
    //verificando se teve alteração no cloud
    hist = Dados.tributos.v2.contribuintes.historico.busca(criterio: "idContribuinte = $p.id").collect{it.alteracaoCadastral.alteracoes.campo}.join(",")
    se(hist.expressao(~/porteEmpresa/).encontrouPadrao()){teveAlteracao+=1}
    
    //se não teve alteração e ta diferente do desktop
    se(p.pessoaJuridica.porteEmpresa.valor!=composicao[3] && teveAlteracao == 0){
      
      //captandojson do a ser corridigo
      requisicao = Http.servico('https://tributos.betha.cloud/tributos/v1/api/cadastros/referentes/contribuintes/'+p.id)
      .cabecalho('Authorization', bearer)
      .cabecalho('User-Access', userAcess)  
      requisicao = requisicao.GET()
      jsonCorrigido =  JSON.ler(requisicao.conteudo())  
      
      //corrigindo json
      jsonCorrigido.pessoaJuridica.porteEmpresa = "${composicao[3]}" 
      jsonCorrigido.pessoaJuridica.inscricaoEstadual = removerLetras(jsonCorrigido?.pessoaJuridica?.inscricaoEstadual?:"")
      
      //indo o corrigido
      requisicao = Http.servico('https://tributos.betha.cloud/tributos/v1/api/cadastros/referentes/contribuintes/'+p.id)
      .cabecalho('Authorization',bearer)
      .cabecalho('User-Access',userAcess)  
      requisicao = requisicao.PUT(JSON.escrever(jsonCorrigido), Http.JSON)
      imprimir "=> ${requisicao.codigo()} => ${requisicao.conteudo()}"
      se(!(requisicao.codigo() in 200..205)){
        imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
      }
    }
  }  
}
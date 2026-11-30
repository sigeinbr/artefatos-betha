fonteMatriculas = Dados.pessoal.v2.matriculas;
filtroMatriculas = "tipo = 'PENSIONISTA' and formaPagamento = 'CREDITO_EM_CONTA'"
dadosMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas,campos: " codigoMatricula.numero, codigoMatricula.contrato, id, pessoa.id, contaBancariaPagamento.id ")

fontePessoaFisica = Dados.pessoal.v2.pessoaFisica; 
imprimir filtroMatriculas
percorrer (dadosMatriculas) { m ->
  imprimir "matricula/contrato: $m.codigoMatricula.numero / $m.codigoMatricula.contrato; contaBancoId: $m.contaBancariaPagamento.id; pessoa: $m.pessoa.id"
  se(m.contaBancariaPagamento?.id?:0 != 0){
    imprimir "CONTINUANDO..."
    continuar()
  }
  imprimir "Atualizando..."
  url = "https://pessoal.betha.cloud/service-layer/v1/api/matricula/$m.id"
  imprimir "URL: $url "
  servico = Http.servico(url).cabecalho('Authorization', 'Bearer <REDIGIDO>')
  
  
  //imprimir "resultado: " + result.json();
  idPessoa = m.pessoa.id.toInteger()
  imprimir "idPessoa: $m.pessoa.id"
  
  pessoaConta = fontePessoaFisica.buscaContaBancaria(campos: "id, situacao, principal",parametros:["pessoaFisicaId":idPessoa])
  percorrer(pessoaConta){ pc ->
    se(pc.situacao == "ABERTA" && pc.principal){      
      conteudo = servico.GET().conteudo()
      
      result = Caracteres.substituir(""+conteudo,"\"contaBancariaPagamento\":null","\"contaBancariaPagamento\":{\"id\":$pc.id}")
      result = "[{\"conteudo\": " + result + "}]"
      imprimir result
      url = "https://pessoal.betha.cloud/service-layer/v1/api/matricula"
      result2 = Http.servico(url).cabecalho('Authorization', 'Bearer <REDIGIDO>')
      			.POST(result, Http.JSON).json();
      imprimir "Resposta: $result2"
    }
  }
  
  
  
}
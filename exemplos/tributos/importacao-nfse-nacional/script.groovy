//Link do Layout : https://docs.google.com/document/d/e/2PACX-1vREtMJEP3-qk69a6G0QPQgOY-G3b7IqyVJpt51tuNAub5A5zlvbxhYOHwcSSzxV8a9LIcNBm7uNBqFb/pub

//* NOTAS DO DEV*//

// IMPORTAR NO E-NOTA APENAS ARQUIVOS COM NOME DE: Solicitação de Acesso ao sistema - Prestadores
// O demilitador deve ser o | e o separador deve estar em branco, deixei um exemplo no documento de layout do link acima

//lendo arquivo de liberação de acesso
mapaAcessos = [:]
arquivoLiberacao = Arquivo.ler(parametros.arquivoLiberacao.valor, 'csv', [delimitador: '|', encoding: 'iso-8859-1']);
percorrer(enquanto: { arquivoLiberacao.contemProximaLinha() }){
  linha = arquivoLiberacao.lerLinha();
  composicao = Caracteres.dividir(linha, ~/\|/); 
  deferimento = composicao[5]
  se("$deferimento" == "C" || "$deferimento" == "D"){
    mapaAcessos["${composicao[2]}"] = Datas.data(composicao[16].esquerda(10).drop(6).toInteger() , composicao[16].esquerda(5).drop(3).toInteger() , composicao[16].esquerda(2).toInteger())
  }
}

// remover caracteres poroblematicos na formatação do CSV
removerAcentos = {a ->
  return a.expressao(~/[à|á|ã|â]/).substituirPor("a")
  .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|É]/).substituirPor("E")
  .expressao(~/[í|î]/).substituirPor("i")  
  .expressao(~/[Í|Î]/).substituirPor("I")  
  .expressao(~/[õ|ó|ô]/).substituirPor("o")  
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú|û]/).substituirPor("u")
  .expressao(~/[Ú|Ü|Û]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  .expressao(~/  /).substituirPor(" ")
  .expressao(~/[,|\/\|-|_||.|!|@|#|$|%|¨|&||^|´|.||:|;|)|(|%|\-|]/).substituirPor("")
}

// arquivo CSV a ser montado
arquivo = Arquivo.novo('NFE_Export.csv', 'csv', [ encoding: 'iso-8859-1', delimitador: '' ]);


// LENDO O CONTEÚDO ARQUIVO LIDO//
arquivoLido = Arquivo.ler(parametros.arquivoLido.valor, 'csv', [delimitador: '|', encoding: 'iso-8859-1']);

// PERCORRENDO AS LINHAS DO ARQUIVO LIDO //
percorrer(enquanto: { arquivoLido.contemProximaLinha() }){
  
  linha = arquivoLido.lerLinha();
  composicao = Caracteres.dividir(linha, ~/\|/);  
  
  se(composicao[12].size()<11){
  docEscaneado = Caracteres.repetir("0", 11 - (composicao[12]).tamanho()) + composicao[12]
  }
  se(composicao[12].size()>11){
  docEscaneado = Caracteres.repetir("0", 14 - (composicao[12]).tamanho()) + composicao[12]
  }
  
  //fonte de dados do economico
  e = Dados.tributos.v2.economicos.busca(criterio:"contribuinte.cpfCnpj = '${docEscaneado}'", primeiro:true)?:nulo;
  imprimir e
  
  se(e==nulo){continuar()}
  
  dataLiberacaoSistema = mapaAcessos["${docEscaneado}"]?:nulo;
  se(dataLiberacaoSistema==nulo){continuar()}
  dataLiberacaoSistemaFormatada = dataLiberacaoSistema.formatar("yyyy-MM-dd")
  
  //variáveis
  docContribuinte = e.contribuinte.cpfCnpj != nulo ? ("$e.contribuinte.cpfCnpj" + "|")  : nulo;
  inscMun = e.contribuinte.inscricaoMunicipal != nulo ? ("$e.contribuinte.inscricaoMunicipal" + "|") : nulo;
  imprimir inscMun
  //
  dataInscMun = e.dhInicioAtividade?.formatar("yyyy-MM-dd")+"|"?:nulo;
  //
  situacaoNfe = nulo
  se(composicao[1]=="S"){situacaoNfe = "1|"}
  se(composicao[1]=="N"){situacaoNfe = "0|"}
  //
  nomeFantasia = e.nomeFantasia != nulo ? ("$e.nomeFantasia"+"|") : "|";
  cep = e.cep != nulo ? ("$e.cep"+"|") : nulo;
  bairro = e.bairro.nome != nulo ? ("$e.bairro.nome"+"|") :nulo;  
  logradouro = e.logradouro.nome != nulo ? ("$e.logradouro.nome"+"|") : nulo;  
  numero = e.numero != nulo ? ("$e.numero"+"|") :nulo;
  complemento = "|"
  telefone = "|"
  email = e.contribuinte.email != nulo ? ("$e.contribuinte.email"+"|") : "|";
  situacao = e.contribuinte.situacao?.valor != nulo ? ("$e.contribuinte.situacao.valor"+"|") : "|";
  motivoSituacao = "|"
  situacaoNfe = situacaoNfe
  situacaoCnc = situacaoNfe
  dataAutoriza = dataLiberacaoSistemaFormatada  
  
  //tratativa
  se(docContribuinte == nulo || dataInscMun == nulo || situacaoNfe == nulo || cep == nulo || bairro == nulo || logradouro == nulo || numero == nulo){continuar()}
  
  se((inscMun?:false) && inscMun != "|"){
  
  //montando csv
  arquivo.escrever(docContribuinte)
  arquivo.escrever(inscMun)
  arquivo.escrever(dataInscMun)
  arquivo.escrever(nomeFantasia)
  arquivo.escrever(cep)
  arquivo.escrever(bairro)
  arquivo.escrever(logradouro)
  arquivo.escrever(numero)
  arquivo.escrever(complemento)
  arquivo.escrever(telefone)
  arquivo.escrever(email)
  arquivo.escrever(situacao)
  arquivo.escrever(motivoSituacao)
  arquivo.escrever(situacaoNfe)
  arquivo.escrever(situacaoCnc)
  arquivo.escrever(dataAutoriza)
  //  
  arquivo.novaLinha()
  }
}

Resultado.arquivo(arquivo);


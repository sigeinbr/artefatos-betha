rec = Arquivo.novo('dividas.csv', 'csv', [ encoding: 'iso-8859-1', delimitador: ';' ]);

rec.escrever("Codigo Divida")
rec.escrever("Ano Divida")
rec.escrever("Codigo Contribuinte")
rec.escrever("Contribuinte")
rec.escrever("CpfCnpj")
rec.escrever("Credito Tributario")
rec.escrever("Situacao")
rec.escrever("Tipo Referente")
rec.escrever("Codigo Referente")
rec.escrever("Vencimento")
rec.escrever("Prescricao")
rec.escrever("Executada")
rec.escrever("Protestada")
rec.escrever("Execucao Fiscal")
rec.escrever("Processo Judicial")
rec.escrever("Valor Inscrito")
rec.escrever("Valor Multa")
rec.escrever("Valor Juros")
rec.escrever("Valor Correcao")
rec.escrever("Valor Total")
rec.novaLinha()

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
  .expressao(~/[,|\\n\|\/\|-|_||.|!|@|#|$|%|¨|&||^|´|.||:|;|)|(|%|\-|]/).substituirPor("")
}

p_ano = parametros.ano?.valor?:nulo;
p_credito = parametros.creditoTributario?.selecionado?.valor?:nulo;
p_situacao = parametros.situacao?.selecionado?.valor?:nulo;
imprimir p_situacao
criterio = Criterio.onde('ano').igual(p_ano).e('creditoTributario.id').igual(p_credito?.toInteger()).e('situacaoDivida').igual(p_situacao)
dadosDividas = Dados.tributos.v2.dividas.busca(criterio: criterio)

percorrer (dadosDividas) { div ->    
  
  situacaoDivida = div.situacaoDivida.valor
  
  //dados no procuradoria
  codigoExecucao = "-"
  processoJudicial = "-"
  codigoDivida = Dados.procuradoria.v2.dividas.buscar(criterio: "idUnico = $div.codigo",primeiro:true).id?:0
  codigoExecucao = Dados.procuradoria.v2.execucoesFiscaisDividas.buscar(criterio: "idDivida = $codigoDivida and desativado = 'NAO'",primeiro:true)?:nulo
  idExecucao = codigoExecucao?.idExecucaoFiscal?:0 
  processoFiscal = Dados.procuradoria.v2.execucoesFiscais.buscar(criterio: "id = $idExecucao and situacao not in ('CANCELADO','ENCERRADO','SUSPENSO')",primeiro:true)?:nulo  
  
  se(processoFiscal != nulo && div.situacaoDivida.valor == 'ABERTO' && processoFiscal.processo == nulo){ situacaoDivida = "EM EXECUCAO" }        
  //dados no procuradoria(fim)
  
  //Verificando prescrição
  dataPresc = div.dataPrescricao.formatar("dd/MM/yyyy") == "01/01/1800" ? "-" : div.dataPrescricao.formatar("dd/MM/yyyy")
  se(dataPresc != "-"){situacaoDivida = "PRESCRITA"}
  //Verificando prescrição (fim)
  
  //valores atuais da divida
  
  valoresDivida = Dados.tributos.v2.acrescimos.dividas.calcula(parametros:["dividas":div.id,"dataBase":Datas.hoje()])?.findAll{it}
  
  multa = valoresDivida.collect{it.multa}?.sum()?:0
  correcao = valoresDivida.collect{it.correcao}?.sum()?:0
  juro = valoresDivida.collect{it.juro}?.sum()?:0
  total = valoresDivida.collect{it.total}?.sum()?:0
    
  //valores atuais da divida (fim)
  
  processoNumero = processoFiscal?.processo?:""
  
  rec.escrever(div.codigo)
  rec.escrever(div.ano)
  rec.escrever(div.contribuinte.codigo)
  rec.escrever(removerAcentos(div.contribuinte.nome?:"-"))
  rec.escrever("'$div.contribuinte.cpfCnpj'")
  rec.escrever(div.creditoTributario.abreviatura)
  rec.escrever(situacaoDivida)
  rec.escrever(div.tipoReferente.valor)
  rec.escrever(div.referente.codigo)
  rec.escrever(div.dataVencimento.formatar("dd-MM-yyyy"))
  rec.escrever(dataPresc)
  rec.escrever(div.executada.valor)
  rec.escrever(div.protestada.valor)
  rec.escrever(processoFiscal?.codigoExecucao?:"")
  rec.escrever("'$processoNumero'")
  rec.escrever(("$div.valorTributoInscrito").replace(".",","))
  rec.escrever(("$multa").replace(".",","))
  rec.escrever(("$juro").replace(".",","))
  rec.escrever(("$correcao").replace(".",","))
  rec.escrever(("$total").replace(".",","))   
  rec.novaLinha() 
}

Resultado.arquivo(rec, 'dividas.csv', 'dividas');
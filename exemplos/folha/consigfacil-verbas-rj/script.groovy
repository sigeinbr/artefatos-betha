dadoVerbas = []
eventos = []
competencia = parametros.competencia.valor
tipoProcessamento = parametros.tipoProcessamento.selecionado.valor
subTipoProcessamento = parametros.subTipoProcessamento.selecionado.valor
formatoMatricula = parametros.formatoMatricula.selecionado.valor
nomeArquivo = 'ATIVOS_VERBAS.TXT'
arquivoCsv = Arquivo.novo(nomeArquivo, 'txt', [encoding: 'iso-8859-1', entreAspas: 'N', delimitador:';'])

fonteRemuneracoes = Dados.folha.v2.remuneracoes;

filtroRemuneracoes = "competencia = '$competencia' and tipoProcessamento in ('$tipoProcessamento') and subTipoProcessamento in ('$subTipoProcessamento')"
dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(ordenacao:"matricula.codigoMatricula.numero",criterio: filtroRemuneracoes,campos: "competencia,codigoMatricula(numero, contrato), matricula(id), eventos(lancamentoVariavel, id,tipo, valorCalculado, codigoEvento, descricaoEvento, replicado),eventos(lancamentoEvento(dataFinal, dataInicial, parcelas))") //.findAll{ s -> s.eventos.findAll{ d -> d.tipo in ['VENCIMENTO', 'DESCONTO']}}.collect()

percorrer (dadosRemuneracoes) { j ->
  percorrer(j.eventos) { e ->
    if(e.tipo in ['INFORMATIVO_MAIS','INFORMATIVO_MENOS']){
      continuar()
    }
    dataAtual = Datas.data(Numeros.numero((""+competencia).esquerda(4)), Numeros.numero((""+competencia).direita(2)), 1)
    dataInicial = ""
    dataFinal = ""
    parcelas = ""
    parcelaAtual = ""
    restante = ""
    tipo = ""
    se(e.lancamentoVariavel){
      dataInicial = e.lancamentoEvento.dataInicial
      dataFinal = e.lancamentoEvento.dataFinal
      
      parcelas = e.lancamentoEvento.parcelas
      parcelaAtual = Datas.diferencaMeses(dataInicial, dataAtual)
      restante = parcelas - parcelaAtual
      dataInicial= dataInicial.formatar("dd/MM/yyyy")
      dataFinal = dataFinal.formatar("dd/MM/yyyy")
    }
    
    if(e.tipo == 'VENCIMENTO') {
      tipo = 'P'
    }else {
      tipo = 'D'
    }
    

    
    linhaDoArquivo = []
    contrato = ""
    se("$j.codigoMatricula.contrato" != "0"){
      contrato = "$j.codigoMatricula.contrato"
    }
    
    se(formatoMatricula == "SOMENTE_MATRICULA"){
      matricula = "$j.codigoMatricula.numero"
    }
    se(formatoMatricula == "MATRICULA_BARRA_CONTRATO"){
      matricula = "$j.codigoMatricula.numero"+"/$contrato"
    }
    se(formatoMatricula == "MATRICULA_CONTRATO"){
      matricula = "$j.codigoMatricula.numero"+"$contrato"
    }
    
    
    
    
    imprimir matricula
    imprimir contrato
    
    linhaDoArquivo.add("$matricula")
    linhaDoArquivo.add(e.codigoEvento)
    linhaDoArquivo.add(e.descricaoEvento)  
    linhaDoArquivo.add(tipo)
    linhaDoArquivo.add(e.valorCalculado.toString().replaceAll("\\.",","))
    linhaDoArquivo.add("1") //parcela_inicial
    linhaDoArquivo.add(parcelaAtual) //parcela_atual
    linhaDoArquivo.add(restante) //parcelas_restante
    linhaDoArquivo.add(dataInicial)
    linhaDoArquivo.add(dataFinal)
    arquivoCsv.escrever(linhaDoArquivo.join(';'))
    imprimir "linha: " + linhaDoArquivo                        
    linhaDoArquivo = []
    arquivoCsv.novaLinha()
    
  }
}

Resultado.arquivo(arquivoCsv, nomeArquivo)
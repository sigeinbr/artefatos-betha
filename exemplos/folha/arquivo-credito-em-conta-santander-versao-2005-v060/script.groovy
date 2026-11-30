//	Funções
preencherComEspacos = { texto, tamanho ->
  texto = (texto + Caracteres.repetir(' ', tamanho))
  return texto.esquerda(tamanho)
}

preencherZero = { numero, tamanho ->
  numero = (Caracteres.repetir('0', tamanho) + numero)
  return numero.direita(tamanho)
}

def truncaValor(valor, casas) {
  return valor.trunca(casas)    
}

def removerPontos(valor) {
  return (""+valor).substituir(".","")
}

def removerCochetes(valor) {
  return (""+valor).substituir("[","''").substituir("]","''")
}

// Parâmetros competencia
competencia = parametros.competencia.valor

def getParametrosListas = { param ->
  def parametro = param.collect { it.toString() }
  if (parametro.size() == 0) return null
  return parametro
}

// Parâmetro de Processamento
processamentosSelecao = getParametrosListas(parametros.processamentos.selecionados)
processamentoFormatado = removerCochetes(processamentosSelecao)

// Parâmetro de Sub Tipo de Processamentos
subProcessamentosSelecao = getParametrosListas(parametros.subTipoProcessamento.selecionado)
subProcessamentosSelecaoFormatado = removerCochetes(subProcessamentosSelecao)

// codigoConvenioBanco
codigoConvenioBanco = parametros.codigoConvenioBanco.valor ? parametros.codigoConvenioBanco.valor : 0

// agencia empresa
agenciaEmpresa = parametros.agenciaEmpresa.valor ? parametros.agenciaEmpresa.valor : 0

// numeroContaCorrente
numeroContaCorrente = parametros.contaCorrente.valor

// digitoVerificadorConta
digitoVerificadorConta = parametros.digitoVerificadorConta.valor

//Sequencial
sequencialArquivo = parametros.sequencialArquivo.valor ? parametros.sequencialArquivo.valor : 0

//Parâmetros de data de pagamento
dataPagamento = parametros.dataCredito?.valor?:Datas.data(1800,1,1)
dataPagamentoFormatada = dataPagamento.formatar('ddMMyyyy')

//Paramêtro numero do banco
idBanco = parametros.idBanco.selecionado.valor

// lote
lote = parametros.lote.valor

// Parâmetro organograma
organogramas = getParametrosListas(parametros.organogramas.selecionados)

// Parâmetro grupo funcional
grupoFuncional = getParametrosListas(parametros.grupoFuncional.selecionados)

// Parâmetro matricula
matriculas = getParametrosListas(parametros.matriculas.selecionados)

// Parâmetro de Liquidos
liquidoInicial = parametros.liquidoInicial.valor ? parametros.liquidoInicial.valor : 0
liquidoFinal = parametros.liquidoFinal.valor ? parametros.liquidoFinal.valor : 99999999

// Fontes utilizadas
fonteRemuneracoes = Dados.folha.v2.remuneracoes
def dadosEntidade = Dados.pessoal.v2.entidade
def entidade

// Variáveis
nomeBanco = Dados.pessoal.v2.bancos.busca(criterio: "id = $idBanco",campos: "nome", primeiro:true).nome
nsrA = 0
nsrB = 0
qtdRegistrosLotes = 0
somaValorLote = 0
somaValorLoteFormatada = 0
qtdRegistrosLotesArquivo = 0

//Mapas
mapaRemuneracao = [:]

// Arquivo
def arquivo = Arquivo.novo("PAGAMENTOS" + " $competencia"+ ".txt", 'txt', [encoding: 'iso-8859-1']);

// ---- Entidade --------------------- // -------------------
dadosEntidade.buscaEntidade().each { item ->
  
  entidade = item
  
  // Header Arquivo
  qtdRegistrosLotesArquivo++
    arquivo.escrever(preencherZero("$idBanco", 3)) //codigoBanco
  arquivo.escrever(preencherZero("0000", 4)) //loteServico
  arquivo.escrever(preencherZero("0", 1)) //tipoRegistro
  arquivo.escrever(preencherComEspacos("", 9)) //Filler
  arquivo.escrever(preencherZero("2", 1)) //tipoInscricaoEmpresa
  arquivo.escrever(preencherZero("$item.cnpj", 14)) //numeroInscricaoEmpresa
  arquivo.escrever(preencherZero("$codigoConvenioBanco", 20)) //codigoConvenioBanco
  arquivo.escrever(preencherZero("$agenciaEmpresa", 5)) //agenciaMantenedoraConta
  arquivo.escrever(preencherComEspacos("", 1)) //digitoVerificadorAgencia
  arquivo.escrever(preencherZero("$numeroContaCorrente", 12)) //numeroContaCorrente
  arquivo.escrever(preencherZero("$digitoVerificadorConta", 1)) //digitoVerificadorConta
  arquivo.escrever(preencherComEspacos("", 1)) //digitoVerificadorAgenciaConta
  arquivo.escrever(preencherComEspacos("$item.nome", 30)) //nomeEmpresa
  arquivo.escrever(preencherComEspacos("$nomeBanco", 30)) //nomeBanco
  arquivo.escrever(preencherComEspacos("", 10)) //Filler
  arquivo.escrever(preencherZero("1", 1)) //codigoRemessaRetorno
  arquivo.escrever(Datas.hoje().formatar('ddMMyyyyHHmmss')) //dataGeracaoArquivo//horaGeracaoArquivo
  arquivo.escrever(preencherZero("$sequencialArquivo", 6)) //numeroSequencialArquivo
  arquivo.escrever(preencherZero("060", 3)) //numeroVersaoLayout
  arquivo.escrever(preencherZero("0", 5)) //densidadeGravacaoArquivo
  arquivo.escrever(preencherComEspacos("", 20)) //usoReservadoBanco
  arquivo.escrever(preencherComEspacos("", 20)) //usoReservadoEmpresa
  arquivo.escrever(preencherComEspacos("", 19)) //usoReservadoEmpresa
  arquivo.escrever(preencherComEspacos("", 10)) //ocorrenciasRetorno
  arquivo.novaLinha()
  
  //Header Lote
  qtdRegistrosLotesArquivo++
    qtdRegistrosLotes++
    arquivo.escrever(preencherZero("$idBanco", 3)) //codigoBanco
  arquivo.escrever(preencherZero("0001", 4)) //loteServico
  arquivo.escrever(preencherZero("1", 1)) //tipoRegistro
  arquivo.escrever(preencherComEspacos("C", 1)) //tipoOperacao
  arquivo.escrever(preencherZero("30", 2)) //tipoServico
  arquivo.escrever(preencherZero("01", 2)) //formaLancamento
  arquivo.escrever(preencherZero("031", 3)) //numeroVersaoLote
  arquivo.escrever(preencherComEspacos("", 1)) //filler
  arquivo.escrever(preencherZero("2", 1)) //tipoInscricaoEmpresa
  arquivo.escrever(preencherZero("$item.cnpj", 14)) //numeroInscricaoEmpresa
  arquivo.escrever(preencherZero("$codigoConvenioBanco", 20)) //codigoConvenioBanco
  arquivo.escrever(preencherZero("$agenciaEmpresa", 5)) //agenciaMantenedoraConta
  arquivo.escrever(preencherComEspacos("", 1)) //digitoVerificadorAgencia
  arquivo.escrever(preencherZero("$numeroContaCorrente", 12)) //numeroContaCorrente
  arquivo.escrever(preencherZero("$digitoVerificadorConta", 1)) //digitoVerificadorConta
  arquivo.escrever(preencherComEspacos("", 1)) //digitoVerificadorAgenciaConta
  arquivo.escrever(preencherComEspacos("$item.nome", 30)) //nomeEmpresa
  arquivo.escrever(preencherComEspacos("", 40)) //filler
  arquivo.escrever(preencherComEspacos("$item.endereco.logradouro.descricao", 30)) //endereco
  arquivo.escrever(preencherZero("$item.endereco.numero", 5)) //numero
  arquivo.escrever(preencherComEspacos("", 15)) //complemento
  arquivo.escrever(preencherComEspacos("$item.endereco.logradouro.municipio.nome", 20)) //cidade
  arquivo.escrever(preencherZero("$item.endereco.cep", 5)) //CEP
  arquivo.escrever(preencherZero("", 3)) //complemento CEP
  arquivo.escrever(preencherComEspacos("$item.endereco.logradouro.municipio.estado.sigla", 2)) //UF
  arquivo.escrever(preencherComEspacos("", 8)) //UF
  arquivo.escrever(preencherComEspacos("", 10)) //ocorrenciasRetornoHeaderArquivo
  arquivo.novaLinha()
}

// Percorrer Remuneracoes

filtroRemuneracoes = Criterio.onde('competencia').igual(competencia.toString())
.e('tipoProcessamento').contidoEm(processamentosSelecao)
.e('subTipoProcessamento').contidoEm(subProcessamentosSelecao)
.e('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
.e('matricula.id').contidoEm(matriculas, [delimitador: ''])
.e('matricula.grupoFuncional.id').contidoEm(grupoFuncional, [delimitador: ''])
.e('matricula.organograma.id').contidoEm(organogramas, [delimitador: ''])

se(dataPagamento != Datas.data(1800,1,1)){
filtroRemuneracoes = filtroRemuneracoes.e('dataPagamento').igual(dataPagamento, [formatacao: 'yyyy-MM-dd'])
}

imprimir filtroRemuneracoes

dadosRemuneracoes = fonteRemuneracoes.busca(criterio: filtroRemuneracoes,campos: "matricula.pessoa.cpf, codigoMatricula.numero, matricula.pessoa.id, matricula(contaBancariaPagamento(agencia(banco(numeroBanco), numero), numero, digito), pessoa(nome), id), dataPagamento, valorLiquido", ordenacao: 'matricula.pessoa.nome, matricula.codigoMatricula.numero, tipoProcessamento')

percorrer (dadosRemuneracoes) { remuneracoes ->
  chaveRemuneracao = [
    idPessoa: remuneracoes.matricula.id    
  ]    
  mapaRemuneracao[chaveRemuneracao] = [
    codigoAgenciaFavorecido: remuneracoes.matricula.contaBancariaPagamento.agencia.numero,
    contaCorrenteFavorecido: remuneracoes.matricula.contaBancariaPagamento.numero,
    digitoVerificadorConta: remuneracoes.matricula.contaBancariaPagamento.digito,
    nomeFavorecido: remuneracoes.matricula.pessoa.nome,
    numeroDocumentoAtribuidoCliente: remuneracoes.codigoMatricula.numero,   
    
    dataPagamento: remuneracoes.dataPagamento,
    
    valorPagamento: remuneracoes.valorLiquido,
    
    cnpjCpfFavorecido: remuneracoes.matricula.pessoa.cpf,
  ]
  
  fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
  camposEndereco = "logradouro(descricao), numero, complemento, bairro(nome, municipio(nome, estado(uf))), cep, id, logradouro.tipoLogradouro.descricao"
  dadosPessoaFisica = fontePessoaFisica.buscaEndereco(campos: camposEndereco, parametros:["pessoaFisicaId": remuneracoes.matricula.pessoa.id])
  percorrer(dadosPessoaFisica) { endereco ->
    mapaRemuneracao[chaveRemuneracao] << [
      logradouroFavorecido: endereco.logradouro.tipoLogradouro.descricao + ' ' + endereco.logradouro.descricao,
      numeroLocalFavorecido: endereco.numero,
      complementoLocalFavorecido: endereco.complemento,
      bairroFavorecido: endereco.bairro.nome,
      cidadeFavorecido: endereco.bairro.municipio.nome,
      cepFavorecido: endereco.cep,
      estadoFavorecido: endereco.bairro.municipio.estado.uf
    ]
  }
  somaValorLote += remuneracoes.valorLiquido
  somaValorLoteFormatada = removerPontos(somaValorLote)
}
// Fim percorrer
// Percorrendo o Mapa
mapaRemuneracao.each{k, v ->
  imprimir "$k - $v"
  //Detalhe A
  nsrA++
    arquivo.escrever(preencherZero("$idBanco", 3)) //codigoBanco
  arquivo.escrever(preencherZero("0001", 4)) //loteServico
  arquivo.escrever(preencherZero("3", 1)) //tipoRegistro
  arquivo.escrever(preencherZero("$nsrA", 5)) //tipoRegistro
  arquivo.escrever(preencherComEspacos("A", 1)) //codigoSegmentoRegistroDetalhe
  arquivo.escrever(preencherZero("0", 1)) //tipoMovimento
  arquivo.escrever(preencherZero("0", 2)) //codigoInstrucaoMovimento
  arquivo.escrever(preencherZero("0", 3)) //codigoCamaraCompensacao
  arquivo.escrever(preencherZero("$idBanco", 3)) //codigoBanco
  arquivo.escrever(preencherZero(v.codigoAgenciaFavorecido, 5)) //codigoAgenciaFavorecido
  arquivo.escrever(preencherComEspacos("", 1)) //digitoVerificadorAgencia
  arquivo.escrever(preencherZero(v.contaCorrenteFavorecido, 12)) //contaCorrenteFavorecido
  arquivo.escrever(preencherZero(v.digitoVerificadorConta, 1)) //digitoVerificadorConta
  arquivo.escrever(preencherComEspacos("", 1)) //digitoVerificadorAgenciaConta
  arquivo.escrever(preencherComEspacos(v.nomeFavorecido, 30)) //nomeFavorecido
  arquivo.escrever(preencherZero(removerPontos(v.numeroDocumentoAtribuidoCliente), 20)) //numeroDocumentoAtribuidoCliente
  arquivo.escrever(v.dataPagamento.formatar('ddMMyyyy')) //dataPagamento
  arquivo.escrever(preencherComEspacos("BRL", 3)) //tipoMoeda
  arquivo.escrever(preencherZero("0", 15)) //quantidadeMoeda
  arquivo.escrever(preencherZero(removerPontos(v.valorPagamento), 15)) //valorPagamento
  arquivo.escrever(preencherComEspacos("", 20)) //numeroAtribuidoBanco
  arquivo.escrever(v.dataPagamento.formatar('ddMMyyyy')) //dataRealPagamento
  arquivo.escrever(preencherZero(removerPontos(v.valorPagamento), 15)) //valorRealPagamento
  arquivo.escrever(preencherComEspacos("", 40)) //outrasInformacoes
  arquivo.escrever(preencherZero("06", 2)) //finalidadeDocTedCipTedStr
  arquivo.escrever(preencherComEspacos("", 10)) //filler
  arquivo.escrever(preencherZero("0", 1)) //emissaoAvisoFavorecido
  arquivo.escrever(preencherComEspacos("", 10)) //ocorrenciasRetorno
  qtdRegistrosLotes++
    qtdRegistrosLotesArquivo++
    arquivo.novaLinha()
  
  //Detalhes B
  nsrB++
    arquivo.escrever(preencherZero("$idBanco", 3)) //codigoBanco
  arquivo.escrever(preencherZero("0001", 4)) //loteServico
  arquivo.escrever(preencherZero("3", 1)) //tipoRegistro
  arquivo.escrever(preencherZero("$nsrB", 5)) //tipoRegistro
  arquivo.escrever(preencherComEspacos("B", 1)) //codigoSegmentoRegistroDetalhe
  arquivo.escrever(preencherComEspacos("", 3)) //filler
  arquivo.escrever(preencherZero("1", 1)) //tipoInscricaoFavorecido
  arquivo.escrever(preencherZero(v.cnpjCpfFavorecido, 14)) //cnpjCpfFavorecido
  arquivo.escrever(preencherComEspacos(v.logradouroFavorecido?:'', 30)) //logradouroFavorecido
  arquivo.escrever(preencherZero(v.numeroLocalFavorecido?:'', 5)) //numeroLocalFavorecido
  arquivo.escrever(preencherComEspacos(v.complementoLocalFavorecido?:'', 15)) //complementoLocalFavorecido
  arquivo.escrever(preencherComEspacos(v.bairroFavorecido?:'', 15)) //bairroFavorecido
  arquivo.escrever(preencherComEspacos(v.cidadeFavorecido?:'', 20)) //cidadeFavorecido
  arquivo.escrever(preencherComEspacos(v.cepFavorecido?:'', 8)) //cepFavorecido
  arquivo.escrever(preencherComEspacos(v.estadoFavorecido?:'', 2)) //estadoFavorecido
  arquivo.escrever(v.dataPagamento.formatar('ddMMyyyy'))  //dataVencimento
  arquivo.escrever(preencherZero(removerPontos(v.valorPagamento), 15)) //valorDocumento
  arquivo.escrever(preencherZero("0", 15)) //valorAbatimento
  arquivo.escrever(preencherZero("0", 15)) //valorDesconto
  arquivo.escrever(preencherZero("0", 15)) //valorMora
  arquivo.escrever(preencherZero("0", 15)) //valorMulta
  arquivo.escrever(preencherZero("0", 4)) //horarioEnvioTedStr
  arquivo.escrever(preencherComEspacos("", 11)) //filler
  arquivo.escrever(preencherZero("2007", 5)) //codigoHistoricoCredito
  arquivo.escrever(preencherComEspacos("", 10)) //ocorrenciasRetorno
  qtdRegistrosLotes++
    qtdRegistrosLotesArquivo++
    arquivo.novaLinha()
  
}

// Trailler Lote
qtdRegistrosLotes++
  qtdRegistrosLotesArquivo++
  arquivo.escrever(preencherZero("$idBanco", 3)) //codigoBanco
arquivo.escrever(preencherZero("0001", 4)) //loteServico
arquivo.escrever(preencherZero("5", 1)) //tipoRegistro
arquivo.escrever(preencherComEspacos("", 9)) //filler
arquivo.escrever(preencherZero("$qtdRegistrosLotes", 6)) //qtdRegistrosLotes 
arquivo.escrever(preencherZero("$somaValorLoteFormatada", 18)) //somatoriaValores         
arquivo.escrever(preencherZero("", 18)) //somatoriaQuantidadeMoeda  
arquivo.escrever(preencherZero("0", 6)) //numeroAvisoDebito 
arquivo.escrever(preencherComEspacos("", 165)) //filler
arquivo.escrever(preencherComEspacos("", 10)) //ocorrenciasRetorno
arquivo.novaLinha()

// Trailler Arquivo
qtdRegistrosLotesArquivo++
  arquivo.escrever(preencherZero("$idBanco", 3)) //codigoBanco
arquivo.escrever(preencherZero("9999", 4)) //loteServico
arquivo.escrever(preencherZero("9", 1)) //tipoRegistro
arquivo.escrever(preencherComEspacos("", 9)) //filler
arquivo.escrever(preencherZero("1", 6))//quantidadeLotesArquivo
arquivo.escrever(preencherZero("$qtdRegistrosLotesArquivo", 6)) //quantidadeRegistrosArquivo //Corrigir
arquivo.escrever(preencherComEspacos("", 211)) //filler

// Gravar
Resultado.arquivo(arquivo)
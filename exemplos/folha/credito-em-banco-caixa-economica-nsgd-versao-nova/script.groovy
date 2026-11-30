//Desenvolvedor: Elias Takak
//Modificado por Neemias 10/10/2025
//Modelo 080 v023 micro
//REMOVE CARACTER ESPECIAL
removerCaracteresEspeciais = { texto ->
  texto.expressao(~/[à|á|ã|â]/).substituirPor("a")
  .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
  .expressao(~/[é|ê|è]/).substituirPor("e")
  .expressao(~/[É|Ê|È]/).substituirPor("E")
  .expressao(~/[í]/).substituirPor("i")  
  .expressao(~/[Í]/).substituirPor("I")  
  .expressao(~/[õ|ó|ô]/).substituirPor("o")  
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú]/).substituirPor("u")
  .expressao(~/[Ú|Ú|Ü]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  .expressao(~/  /).substituirPor(" ")
  .expressao(~/[,|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("")
}

// Funções
preencherComEspacos = { texto, tamanho ->
  texto + Caracteres.repetir(" ", tamanho - texto.tamanho())
}

preencherZerosEsquerda = { numero, tamanho ->
  Caracteres.repetir('0', tamanho - numero.tamanho()) + numero
}

preencherZerosDireita = { numero, tamanho ->
  numero + Caracteres.repetir('0', tamanho - numero.tamanho())
}

def truncarValor(valor, casas) {
  return valor.setScale(casas, BigDecimal.ROUND_DOWN)
}

def formatarContaBancaria(valor) {
  return valor.replace('.', '')
}

def getParametrosListas = { param ->
  def parametro = param.collect { it.toString() }
  if (parametro.size() == 0) return null
  return parametro
}

// Parâmetro CNPJ
cnpj_entidade = parametros.entidadeContabil.selecionado.valor
nomeEntidadeContabil = parametros.entidadeContabil.selecionado.descricao

fonteEntidadesDatabase = Dados.pessoal.v2.entidadesDatabase;
dadosEntidadesDatabase = fonteEntidadesDatabase.buscaEntidadesMesmoDatabase(campos: "id, cnpj, nome", criterio: Criterio.onde("cnpj").igual(parametros.entidadeContabil?.selecionado?.valor))

se(dadosEntidadesDatabase.size() > 1){
  suspender "Selecione uma entidade contabil no parametro."
}senao{
  percorrer (dadosEntidadesDatabase) { e ->
    cnpj_entidade = e.cnpj
    nomeEntidadeContabil = e.nome 
  }
}

// Parâmetros competencia
competencia = parametros.competencia.valor
dataPagamentoParam = parametros.dataPagamento.valor

//Parametro de matricula
matriculaSelecao = getParametrosListas(parametros.matriculaSelecao.selecionados)

// Parâmetro Seleção Avançada
selecoesSelecao = getParametrosListas(parametros.selecaoAvancada.selecionados)

// Parâmetro situação matricula
situacaoSelecao = getParametrosListas(parametros.situacaoSelecao.selecionados)

// Parâmetro tipos matricula
tipoMatriculaSelecao = getParametrosListas(parametros.tipoMatriculaSelecao.selecionados)

// Parâmetro organograma
organogramaSelecao = getParametrosListas(parametros.organogramaSelecao.selecionados)

// Parâmetro grupo funcional
grupoFuncionalSelecao = getParametrosListas(parametros.grupoFuncionalSelecao.selecionados)

// Parâmetro de Processamentos
processamentosSelecao = getParametrosListas(parametros.processamentos.selecionados)

// Parâmetro de Sub Tipo de Processamentos
subProcessamentosSelecao = getParametrosListas(parametros.subTipoProcessamento.selecionados)

// Parâmetro de Liquidos
liquidoInicial = parametros.liquidoInicial.valor ? parametros.liquidoInicial.valor : 0
liquidoFinal = parametros.liquidoFinal.valor ? parametros.liquidoFinal.valor : 99999999

//Código febraban do banco
numeroBanco = parametros.numeroBanco.valor.toString()

// Parâmetro de Salarios
salarioInicial = parametros.salarioInicial.valor ? parametros.salarioInicial.valor : 0
salarioFinal = parametros.salarioFinal.valor ? parametros.salarioFinal.valor : 99999999

//Sequencial
sequencial = parametros.sequencial.valor

// codigoConvenioBanco
codigoConvenioBanco = parametros.codigoConvenioBanco.valor ? parametros.codigoConvenioBanco.valor : 0

// agenciaMantenedoraConta
agenciaMantenedoraConta = parametros.agenciaMantenedoraConta.valor ? parametros.agenciaMantenedoraConta.valor : 0
digitoVerificadorAgencia = parametros.digitoVerificadorAgencia.valor ? parametros.digitoVerificadorAgencia.valor : 0

// dataLancamento
dataLancamento = parametros.dataLancamento.valor

// lote
lote = parametros.lote.valor

// digitoVerificadorConta
digitoVerificadorConta = parametros.digitoVerificadorConta.valor

// numeroContaCorrente
numeroContaCorrente = parametros.numeroContaCorrente.valor

// Parametro de transmissao
parametroTransmissao = parametros.parametroTransmissao.valor.toString()

// ambiente caixa
ambienteCaixa = parametros.ambienteCaixa.selecionado.valor

// tipo de compromisso
tipoCompromisso = parametros.tipoCompromisso.valor.toString()

// codigo do compromisso
codigoCompromisso = parametros.codigoCompromisso.valor.toString()

// Fontes utilizadas
def dadosFolha = Dados.folha.v2.remuneracoes
def dadosEntidade = Dados.pessoal.v2.entidade
def dadosMatriculas = Dados.pessoal.v2.matriculas;
def entidade

// Variáveis
matricula = null
tipoAnterior = 'inicio'
matriculasId = []
loteTipoConta = 0
sequencialMatGrupo = 0
sequenciaArquivo = 0
totalLiquidoGrupo = 0
countMatDistinct = 0
totalLiquidoTipoProc = 0
numeroBancoMatriculaAnterior = ''

// Arquivo
def arquivo = Arquivo.novo("CAIXA_240.txt", 'txt', [encoding: 'iso-8859-1']);

// ---- Entidade --------------------- // -------------------
// HEADER 0
dadosEntidade.buscaEntidade().each { item ->
  
  loteServico = "0000"
  codigoRegistro = "0"
  tipoArquivo = "1"
  versaoLayout = "080"
  densidadeGravacao = "01600"
  exclusivoPix = preencherComEspacos("",20)
  reservadoEmpresa = preencherComEspacos("",20)
  exclusivoFebraban = preencherComEspacos("",11)
  identificadorCobranca = preencherComEspacos("",3)
  exclusivoVAN = preencherZerosEsquerda("0",3)
  tipoServico = preencherComEspacos("",2)
  ocorCobrSemPapel = preencherComEspacos("",10)
  entidade = item
  
  arquivo.escrever(preencherZerosEsquerda(numeroBanco,3).take(3))
  arquivo.escrever(loteServico.take(4))
  arquivo.escrever(codigoRegistro.take(1))
  arquivo.escrever(preencherComEspacos("", 9))
  arquivo.escrever("2")
  //arquivo.escrever(preencherZerosEsquerda("$item.cnpj", 14).take(14))
  arquivo.escrever(preencherZerosEsquerda("$cnpj_entidade", 14).take(14))
  arquivo.escrever(preencherZerosEsquerda("$codigoConvenioBanco", 6).take(6))
  arquivo.escrever(preencherZerosEsquerda(parametroTransmissao,2).take(2))
  arquivo.escrever(ambienteCaixa.take(1) + preencherComEspacos("", 1) + preencherComEspacos("", 3))
  arquivo.escrever("0000" + preencherComEspacos("", 3))
  arquivo.escrever(preencherZerosEsquerda("$agenciaMantenedoraConta", 5).take(5))
  arquivo.escrever(digitoVerificadorAgencia)
  arquivo.escrever(preencherZerosEsquerda("$numeroContaCorrente", 12).take(12))
  arquivo.escrever("$digitoVerificadorConta".take(1) + preencherComEspacos("", 1))
  //arquivo.escrever(preencherComEspacos("$item.nome", 30).take(30) + preencherComEspacos("CAIXA", 30).take(30))
  arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais("$nomeEntidadeContabil"), 30).take(30))
  arquivo.escrever(preencherComEspacos("CAIXA", 30).take(30))
  arquivo.escrever(preencherComEspacos("", 10) + "$tipoArquivo".take(1))
  arquivo.escrever("${Datas.hoje().formatar('ddMMyyyyHHmmss').take(14)}")
  arquivo.escrever("${preencherZerosEsquerda("$sequencial", 6)}")
  //arquivo.escrever("$versaoLayout" + "$densidadeGravacao" + preencherComEspacos("", 54) + "000" + preencherComEspacos("", 12))
  arquivo.escrever("$versaoLayout$densidadeGravacao$exclusivoPix$reservadoEmpresa")
  arquivo.escrever("$exclusivoFebraban$identificadorCobranca$exclusivoVAN$tipoServico$ocorCobrSemPapel")
  arquivo.novaLinha()
}

// --------- Folhas  ----------------------------- // --------------

criterioFolha = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('tipoProcessamento').contidoEm(processamentosSelecao)
.e('subTipoProcessamento').contidoEm(subProcessamentosSelecao)
.e('matricula.situacao').contidoEm(situacaoSelecao)
.e('matricula.tipo').contidoEm(tipoMatriculaSelecao)
.e('matricula.grupoFuncional.id').contidoEm(grupoFuncionalSelecao, [delimitador: ''])
.e('matricula.organograma.id').contidoEm(organogramaSelecao, [delimitador: ''])
.e('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
//.e('matricula.rendimentoMensal').maiorOuIgualQue(salarioInicial)
//.e('matricula.rendimentoMensal').menorOuIgualQue(salarioFinal)
.e('competencia').igual(competencia.toString())
.e("dataPagamento").igual(dataPagamentoParam, [formatacao: 'yyyy-MM-dd'])
imprimir "criterioFolha: $criterioFolha"
criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

folhas = []
folhasOutrosBancos = []


/**
* Busca todas as folhas com contas bancárias conforme o filtro passado, após a busca separa entre folhas do HSBC e outros bancos
**/


def folhasItems = dadosFolha.busca(campos: "competencia, tipoProcessamento, subTipoProcessamento, valorLiquido, matricula.id, matricula.codigoMatricula.numero, matricula.codigoMatricula.contrato," +
                                   "matricula.pessoa.nome, matricula.pessoa.cpf, matricula.situacao, matricula.rendimentoMensal, matricula.organograma.id, matricula.grupoFuncional.id," +
                                   "matricula.pessoa.id, matricula.contaBancariaPagamento.numero, matricula.contaBancariaPagamento.tipo, matricula.contaBancariaPagamento.agencia.banco.numeroBanco," +
                                   "matricula.contaBancariaPagamento.agencia.numero, matricula.contaBancariaPagamento.agencia.digito, matricula.contaBancariaPagamento.tipo, matricula.contaBancariaPagamento.digito", 
                                   ordenacao: 'matricula.contaBancariaPagamento.tipo, matricula.pessoa.nome, matricula.codigoMatricula.numero, tipoProcessamento', 
                                   parametros: [selecaoAvancada: criterioSelecaoAvancada], criterio: criterioFolha)

folhasItems = folhasItems.findAll{ it ->  it.matricula.contaBancariaPagamento.agencia.banco.numeroBanco.toString() == numeroBanco.toString() }


folhasItems.each { item ->
  
  imprimir item.matricula.contaBancariaPagamento.agencia.banco.numeroBanco
  
  if (item.matricula.contaBancariaPagamento.agencia.banco.numeroBanco == numeroBanco) {
    folhas << item
  } else {
    imprimir "outros bancos: $item"
    folhasOutrosBancos << item
  }
}

/**
* Insere as folhas dos outros bancos
**/
if (folhasOutrosBancos.size() > 0) {
  folhasOutrosBancosSorted = folhasOutrosBancos.sort { a, b ->
    a.matricula.pessoa.nome <=> b.matricula.pessoa.nome ?:
    a.matricula.codigoMatricula.numero <=> b.matricula.codigoMatricula.numero ?:
    a.tipoProcessamento <=> b.tipoProcessamento
  }
  
  folhas.addAll(folhasOutrosBancosSorted)
}


/**
* Após toda a trativa de ordenação das folhas, inicia-se a lógica para criar o arquivo bancário
**/

geraArquivo = []

folhas.eachWithIndex { folha, i ->
  
  def m = 1
  for (id in matriculasId) {
    if (id == folha.matricula.id) {
      m = 0
      break
    }
  }
  
  matriculasId << folha.matricula.id
  
  if (folhas[i.plus(1)]) {
    def proximaFolha = folhas[i.plus(1)]
    proximoTipo = proximaFolha.matricula.contaBancariaPagamento.tipo
    proximoProcessamento = proximaFolha.tipoProcessamento
    proximaMatricula = proximaFolha.matricula.id
    proximoNumeroBancoMatricula = proximaFolha.matricula.contaBancariaPagamento.agencia.banco.numeroBanco
  } else {
    proximoTipo = 'fim'
    proximoProcessamento = ''
    proximaMatricula = ''
    proximoNumeroBancoMatricula = ''
  }
  
  def pessoaNome = folha.matricula.pessoa.nome
  def cpf = folha.matricula.pessoa.cpf
  def matriculaId = folha.matricula.id
  def matriculaNumero = folha.matricula.codigoMatricula.numero
  def matriculaContrato = folha.matricula.codigoMatricula.contrato
  
  def matriculaSituacao = folha.matricula.situacao.toString() != null ? folha.matricula.situacao.toString() : 'TRABALHANDO'
  
  def rendimentoMensal = folha.matricula.rendimentoMensal
  def totalLiquido = folha.valorLiquido
  def tipoProcessamento = folha.tipoProcessamento
  
  // ----- Conta ---- // -------
  def numeroConta = folha.matricula.contaBancariaPagamento.numero
  def digitoConta = folha.matricula.contaBancariaPagamento.digito
  def tipoConta = folha.matricula.contaBancariaPagamento.tipo
  def numeroBancoMatricula = folha.matricula.contaBancariaPagamento.agencia.banco.numeroBanco
  def numeroAgencia = folha.matricula.contaBancariaPagamento.agencia.numero
  def digitoAgencia = folha.matricula.contaBancariaPagamento.agencia.digito
  def contaFunc = ''
  def tcon = ''
  
  
  // ------ Detalhe B (Endereço) ---- // -----
  filtroMatriculas = "numeroMatricula = '$matriculaNumero'"
  def dadosMatriculasItens = dadosMatriculas.busca(criterio: filtroMatriculas,
                                                   campos: "pessoa(endereco(cep, numero, complemento, bairro(nome, municipio(nome, uf)), logradouro(descricao)))")
  
  
  if (numeroBancoMatricula != numeroBanco) {
    tcon = '03'
  } else {
    if (tipoConta == 'POUPANCA') {
      tcon = '05'
    } else {
      if (tipoConta == 'CORRENTE') {
        tcon = '01'
      } else {
        if (tipoConta == 'SALARIO') {
          tcon = '01'
        }
      }
    }
  }
  
  if (numeroBancoMatriculaAnterior != numeroBanco) {
    tconAnterior = '03'
  } else {
    if (tipoAnterior == 'POUPANCA') {
      tconAnterior = '05'
    } else {
      if (tipoAnterior == 'CORRENTE') {
        tconAnterior = '01'
      } else {
        if (tipoAnterior == 'SALARIO') {
          tconAnterior = '00'
        }
      }
    }
  }
  
  if (proximoNumeroBancoMatricula != numeroBanco) {
    proximoTcon = '03'
  } else {
    if (proximoTipo == 'POUPANCA') {
      proximoTcon = '05'
    } else {
      if (proximoTipo == 'CORRENTE') {
        proximoTcon = '01'
      } else {
        if (proximoTipo == 'SALARIO') {
          proximoTcon = '00'
        }
      }
    }
  }
  
  if (tipoAnterior == 'inicio') {
    loteTipoConta++
      
      // HEADER 1  
      arquivo.escrever(numeroBanco.toString() + preencherZerosEsquerda("$loteTipoConta", 4).take(4) + "1" + "C" + "30")
    arquivo.escrever(tcon + "041" + preencherComEspacos("", 1) + "2")
    arquivo.escrever(preencherZerosEsquerda("$entidade.cnpj", 14).take(14))
    arquivo.escrever(preencherZerosEsquerda("$codigoConvenioBanco", 6).take(6) + tipoCompromisso + codigoCompromisso + parametroTransmissao + preencherComEspacos("", 6))
    arquivo.escrever(preencherZerosEsquerda("$agenciaMantenedoraConta", 5).take(5) + digitoVerificadorAgencia)
    arquivo.escrever(preencherZerosEsquerda("$numeroContaCorrente", 12).take(12))
    arquivo.escrever("$digitoVerificadorConta".take(1) + preencherComEspacos("", 1))
    arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais("$entidade.nome"), 30).take(30) + preencherComEspacos("", 40))
    arquivo.escrever(preencherComEspacos("$entidade.endereco.logradouro.tipoLogradouro.abreviatura " + removerCaracteresEspeciais("$entidade.endereco.logradouro.descricao"), 30).take(30))
    arquivo.escrever(preencherZerosEsquerda("$entidade.endereco.numero", 5).take(5))
    arquivo.escrever(preencherComEspacos("${entidade.endereco.complemento ? entidade.endereco.complemento : ''}", 15).take(15))
    arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais("$entidade.endereco.logradouro.municipio.nome"), 20).take(20))
    arquivo.escrever(preencherComEspacos("$entidade.endereco.cep", 8).take(8))
    arquivo.escrever(preencherComEspacos("$entidade.endereco.logradouro.municipio.estado.sigla", 2).take(2))
    arquivo.escrever(preencherComEspacos("", 18))
    arquivo.novaLinha()
  }
  
  
  sequenciaArquivo = sequenciaArquivo + m
  compensacao = totalLiquido > 5000 ? "018" : "700"
  numeroContrato = matriculaNumero //+ "" + matriculaContrato
  
  totalLiquidoTipoProc = totalLiquidoTipoProc + totalLiquido
  
  if (matriculaId != proximaMatricula) {
    totalLiquidoTruncado = truncarValor(totalLiquidoTipoProc, 2)
    
    totalLiquidoTipoProc = Caracteres.substituir("" + totalLiquidoTruncado, ".", "")
    
    if (digitoConta == "null" || digitoConta == null) {
      digitoConta = ""
    }
    
    //Para gerar paras as contas NGSD e Conta Corrente no mesmo arquivo      
    //if(tipoConta == "NSGD"){
      contaFunc = preencherZerosEsquerda(formatarContaBancaria("$numeroConta") + "$digitoConta", 13).take(13)
    /*}else{
      contaFunc = "0037" + preencherZerosEsquerda(formatarContaBancaria("$numeroConta") + "$digitoConta", 9).take(9)
    }*/
    
    geraArquivo << [
      matricula: matriculaNumero,
      nome: pessoaNome,
      liquido: totalLiquidoTruncado
    ]
    // DETALHE A
    sequencialMatGrupo += 1
    arquivo.escrever(numeroBanco.toString() + preencherZerosEsquerda("$loteTipoConta", 4).take(4))
    arquivo.escrever("3" + preencherZerosEsquerda("$sequencialMatGrupo", 5).take(5) + "A" + "0" + "00")
    arquivo.escrever("000") //preencherZerosEsquerda("$compensacao", 3).take(3))
    arquivo.escrever(preencherZerosEsquerda("$numeroBancoMatricula", 3).take(3))
    arquivo.escrever(preencherZerosEsquerda("$numeroAgencia", 5).take(5) + digitoAgencia)
    arquivo.escrever(contaFunc)  
    arquivo.escrever(preencherComEspacos("", 1))
    arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais("$pessoaNome"), 30).take(30))
    arquivo.escrever(preencherComEspacos(preencherZerosEsquerda("$numeroContrato",6), 19).take(19))
    arquivo.escrever("0" + preencherZerosEsquerda(dataLancamento.formatar('ddMMyyyy'), 8).take(8) + "BRL" + preencherZerosEsquerda("", 17))
    arquivo.escrever(preencherZerosEsquerda("$totalLiquidoTipoProc", 13).take(13) + preencherZerosEsquerda("", 9) + preencherComEspacos("", 3))
    arquivo.escrever("01N128" + preencherZerosEsquerda("", 25) + preencherComEspacos("", 40) + "00" + preencherComEspacos("", 10) + "0" + preencherComEspacos("", 10))
    arquivo.novaLinha()
    
    //DETALHE B
    mat = dadosMatriculasItens.first()
    //dadosMatriculasItens.each{ mat ->
    def logradouro     = removerCaracteresEspeciais(mat.pessoa.endereco.logradouro.descricao)
    def logNumero      = removerCaracteresEspeciais(mat.pessoa.endereco.numero?:'')
    def logCEP         = mat.pessoa.endereco.cep
    def logBairro 	 = removerCaracteresEspeciais(mat.pessoa.endereco.bairro.nome)
    def logCidade      = removerCaracteresEspeciais(mat.pessoa.endereco.bairro.municipio.nome)
    def UFCidade 	     = mat.pessoa.endereco.bairro.municipio.uf
    def logComplemento = removerCaracteresEspeciais(mat.pessoa.endereco.complemento?:'')
    sequencialMatGrupo += 1
    
    arquivo.escrever(numeroBanco.toString() + preencherZerosEsquerda("$loteTipoConta", 4).take(4))
    arquivo.escrever("3" + preencherZerosEsquerda("$sequencialMatGrupo", 5).take(5) + "B" + preencherComEspacos("", 3))
    arquivo.escrever("1" + preencherZerosEsquerda("$cpf", 14).take(14))
    arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais("$logradouro"), 30).take(30))
    arquivo.escrever(preencherZerosEsquerda("$logNumero", 5).take(5))
    arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais("$logComplemento"), 15).take(15))
    arquivo.escrever(preencherComEspacos("$logBairro", 15).take(15) + preencherComEspacos("$logCidade", 20).take(20))
    arquivo.escrever(logCEP.take(8) + UFCidade.take(2) + dataLancamento.formatar('ddMMyyyy'))
    arquivo.escrever(preencherZerosEsquerda("", 75).take(75) + preencherComEspacos("", 30).take(30))                 
    arquivo.novaLinha()
    //}  
    totalLiquidoTipoProc = 0
  }
  
  
  
  if (matriculaId != proximaMatricula) {
    totalLiquidoGrupo = totalLiquidoGrupo + totalLiquido
  } else {
    if (tipoProcessamento != proximoProcessamento) {
      totalLiquidoGrupo = totalLiquidoGrupo + totalLiquido
    }
  }
  
  if (proximoTipo == "fim") {
    totalLiquidoGrupoTruncado = truncarValor(totalLiquidoGrupo, 2)
    
    totalLiquidoGrupo = Caracteres.substituir("" + totalLiquidoGrupoTruncado, ".", "")
    sequencialMatGrupo = sequencialMatGrupo + 2
    
    
    somaGeral = truncarValor(geraArquivo.sum(0,{it.liquido}),2)
    somaGeral2 = Caracteres.substituir("" + somaGeral, ".", "")
    
    
    arquivo.escrever(preencherZerosEsquerda(numeroBanco,3).take(3) + preencherZerosEsquerda("$loteTipoConta", 4).take(4))
    arquivo.escrever("5" + preencherComEspacos("", 9))
    arquivo.escrever(preencherZerosEsquerda("$sequencialMatGrupo", 6).take(6))
    //arquivo.escrever(preencherZerosEsquerda("$totalLiquidoGrupo", 18).take(18) + preencherZerosEsquerda("0", 18))
    arquivo.escrever(preencherZerosEsquerda("$somaGeral2", 18).take(18) + preencherZerosEsquerda("0", 18))
    arquivo.escrever(preencherZerosEsquerda("0", 6)+ preencherComEspacos("", 165)+ preencherComEspacos("", 10))
    arquivo.novaLinha()
    
    
    totalLiquidoGrupo = 0
    //sequencialMatGrupo = 0
    totalLiquidoTipoProc = 0
    matriculasId = []
  }
  
  sequencial++;
  tipoAnterior = tipoConta
  numeroBancoMatriculaAnterior = numeroBancoMatricula
}


// ------ Rodapé ------------------------- // ------------------------------
totalLinha = 0
totalLinha = sequencialMatGrupo + 2

arquivo.escrever(numeroBanco + "9999" + "9" + preencherComEspacos("", 9))
arquivo.escrever(preencherZerosEsquerda("$loteTipoConta", 6))
arquivo.escrever(preencherZerosEsquerda("$totalLinha", 6).take(6) + preencherZerosEsquerda("", 6).take(6) + preencherComEspacos("", 205))

// Imprime linha vazia
arquivo.novaLinha()

arquivoTxt = Arquivo.novo("arquivo.csv", "csv",[delimitador: ";"])
percorrer(geraArquivo){ g ->
  arquivoTxt.escrever(g.matricula)
  arquivoTxt.escrever(g.nome)
  arquivoTxt.escrever(g.liquido)
  arquivoTxt.novaLinha()
}


Resultado.arquivo(arquivoTxt)
// ------ Gravar ------------------------- // ------------------------------
Resultado.arquivo(arquivo)
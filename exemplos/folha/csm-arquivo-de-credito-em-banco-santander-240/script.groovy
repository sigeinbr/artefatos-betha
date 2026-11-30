//Revisado por André Brunelli em 24/03/2020 : #FOL-15695
//Editado por Elias Takak em 13/11/2020 : #CSMCSM-65942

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

//Máscara MM/yyyy
def mascaraCompetencia(competencia) {
    array = competencia.toString().split("-")
    return array[1] + "/" + array[0]
}

// Parâmetros competencia
competencia = parametros.competencia.valor

def getParametrosListas = { param ->
  def parametro = param.collect { it.toString() }
  if (parametro.size() == 0) return null
  return parametro
}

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

//Parâmetros de data de pagamento
dataPagamento = parametros.dataPagamento.valor

//Sequencial
sequencial = parametros.sequencial.valor ? parametros.sequencial.valor : 0

// codigoConvenioBanco
codigoConvenioBanco = parametros.codigoConvenioBanco.valor ? parametros.codigoConvenioBanco.valor : 0

// agenciaMantenedoraConta
agenciaMantenedoraConta = parametros.agenciaMantenedoraConta.valor ? parametros.agenciaMantenedoraConta.valor : 0

// dataLancamento
dataLancamento = parametros.dataLancamento.valor

// lote
lote = parametros.lote.valor

// digitoVerificadorConta
digitoVerificadorConta = parametros.digitoVerificadorConta.valor

// numeroContaCorrente
numeroContaCorrente = parametros.numeroContaCorrente.valor

// Fontes utilizadas
def dadosFolha = Dados.folha.v2.remuneracoes
def dadosEntidade = Dados.pessoal.v2.entidade
def entidade

// Variáveis
matricula = null
tipoAnterior = 'inicio'
matriculasId = []
loteTipoConta = 0
sequencialMatGrupo = 0
totalLiquidoGrupo = 0
countMatDistinct = 0
totalLiquidoTipoProc = 0
numeroBancoMatriculaAnterior = ''

// Arquivo
def arquivo = Arquivo.novo("PAGAMENTOS.txt", 'txt', [encoding: 'iso-8859-1']);

// ---- Entidade --------------------- // -------------------

dadosEntidade.buscaEntidade().each { item ->
  
  entidade = item
  
  arquivo.escrever("0" + numeroBanco + "0000" + "0" + preencherComEspacos("", 9) + "2")
  arquivo.escrever(preencherZerosEsquerda("$item.cnpj", 14).take(14))
  arquivo.escrever(preencherZerosEsquerda("$numeroBanco", 4).take(4))
  arquivo.escrever(preencherZerosEsquerda("$agenciaMantenedoraConta", 4).take(4))
  arquivo.escrever(preencherZerosEsquerda("$codigoConvenioBanco", 12).take(12))
  arquivo.escrever(preencherZerosEsquerda("$agenciaMantenedoraConta", 5).take(5) + preencherComEspacos("", 1))
  arquivo.escrever(preencherZerosEsquerda("$numeroContaCorrente", 12).take(12) + "$digitoVerificadorConta".take(1) + preencherComEspacos("", 1))
  arquivo.escrever(preencherComEspacos("$item.nome", 30).take(30) + preencherComEspacos("BANCO SANTANDER BANESPA", 30).take(30))
  arquivo.escrever(preencherComEspacos("", 10) + "1")
  arquivo.escrever(Datas.hoje().formatar('ddMMyyyyHHmmss').take(14) + "" + preencherZerosEsquerda("11", 6)) /*preencherZerosEsquerda("$sequencial", 6))*/
  arquivo.escrever("060" + "00000" + preencherComEspacos("", 51) + "CSP000" + preencherComEspacos("", 12)) 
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
.e('matricula.rendimentoMensal').maiorOuIgualQue(salarioInicial)
.e('matricula.rendimentoMensal').menorOuIgualQue(salarioFinal)
.e('matricula.contaBancariaPagamento.tipo').diferenteDe('ELETRONICA')
.e('matricula.contaBancariaPagamento.tipo').diferenteDe('NSGD')
.e('competencia').igual(competencia.toString())
.e('dataPagamento').igual(dataPagamento, [formatacao: 'yyyy-MM-dd']);

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

folhas = []
folhasOutrosBancos = []


/**
* Busca todas as folhas com contas bancárias conforme o filtro passado, após a busca separa entre folhas do HSBC e outros bancos
**/


dadosFolha.busca(campos: "competencia, tipoProcessamento, subTipoProcessamento, valorLiquido, matricula.id, matricula.codigoMatricula.numero, matricula.codigoMatricula.contrato," + 
                         "matricula.pessoa.nome, matricula.pessoa.cpf, matricula.situacao, matricula.rendimentoMensal, matricula.organograma.id, matricula.grupoFuncional.id," +
                         "matricula.contaBancariaPagamento.numero, matricula.contaBancariaPagamento.tipo, matricula.contaBancariaPagamento.agencia.banco.numeroBanco," +
                         "matricula.contaBancariaPagamento.agencia.numero, matricula.contaBancariaPagamento.agencia.digito, matricula.contaBancariaPagamento.digito", 
                 ordenacao: 'matricula.contaBancariaPagamento.tipo, matricula.pessoa.nome, matricula.codigoMatricula.numero, tipoProcessamento', 
                 parametros: [selecaoAvancada: criterioSelecaoAvancada], criterio: criterioFolha).each { item ->
  
  if (item.matricula.contaBancariaPagamento.agencia.banco.numeroBanco == numeroBanco) {
    folhas << item
  } else {
    folhasOutrosBancos << item
  }
}

/**
* Insere as folhas dos outros bancos
**/
if (folhasOutrosBancos.size() > 0) {
  /**
* Faz a ordenação das folhas de outros bancos por NOME, CÓDIGO DA MATRÍCULA, TIPO DE PROCESSAMENTO
**/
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
  
  def tcon = ''
  
  if (numeroBancoMatricula != numeroBanco) {
    tcon = '01'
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
          tconAnterior = '01'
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
          proximoTcon = '01'
        }
      }
    }
  }
  
  if (/*tcon != tconAnterior ||*/ tipoAnterior == 'inicio') {
    loteTipoConta++
      
    arquivo.escrever("0" + numeroBanco.toString() + preencherZerosEsquerda("$loteTipoConta", 4).take(4) + "1" + "C" + "30")
    arquivo.escrever(tcon + "031" + preencherComEspacos("", 1) + "2")
    arquivo.escrever(preencherZerosEsquerda("$entidade.cnpj", 14).take(14))
    arquivo.escrever(preencherZerosEsquerda("$numeroBanco", 4).take(4))
    arquivo.escrever(preencherZerosEsquerda("$agenciaMantenedoraConta", 4).take(4))
    arquivo.escrever(preencherZerosEsquerda("$codigoConvenioBanco", 12).take(12))
    arquivo.escrever(preencherZerosEsquerda("$agenciaMantenedoraConta", 5).take(5) + preencherComEspacos("", 1))
    arquivo.escrever(preencherZerosEsquerda("$numeroContaCorrente", 12).take(12))
    arquivo.escrever("$digitoVerificadorConta".take(1) + preencherComEspacos("", 1))
    arquivo.escrever(preencherComEspacos("$entidade.nome", 30).take(30) + preencherComEspacos("", 40))
    arquivo.escrever(preencherComEspacos("$entidade.endereco.logradouro.tipoLogradouro.abreviatura " + "$entidade.endereco.logradouro.descricao", 30).take(30))
    arquivo.escrever(preencherZerosEsquerda("$entidade.endereco.numero", 5).take(5))
    arquivo.escrever(preencherComEspacos("${entidade.endereco.complemento ? entidade.endereco.complemento : ''}", 15).take(15))
    arquivo.escrever(preencherComEspacos("$entidade.endereco.logradouro.municipio.nome", 20).take(20))
    arquivo.escrever(preencherComEspacos("$entidade.endereco.cep", 8).take(8))
    arquivo.escrever(preencherComEspacos("$entidade.endereco.logradouro.municipio.estado.sigla", 2).take(2))
    arquivo.escrever(preencherComEspacos("", 18))
    arquivo.novaLinha()
  }
  
  sequencialMatGrupo = sequencialMatGrupo + m
  compensacao = totalLiquido > 5000 ? "018" : "000"
  numeroContrato = matriculaNumero //+ "" + matriculaContrato
  
  totalLiquidoTipoProc = totalLiquidoTipoProc + totalLiquido
  
  if (matriculaId != proximaMatricula) {
    totalLiquidoTruncado = truncarValor(totalLiquidoTipoProc, 2)
    
    totalLiquidoTipoProc = Caracteres.substituir("" + totalLiquidoTruncado, ".", "")
    
    if (digitoConta == "null" || digitoConta == null) {
      digitoConta = ""
    }
    
    arquivo.escrever("0" + numeroBanco.toString() + preencherZerosEsquerda("$loteTipoConta", 4).take(4))
    arquivo.escrever("3" + preencherZerosEsquerda("$sequencialMatGrupo", 5).take(5) + "A" + "0" + "00")
    arquivo.escrever(preencherZerosEsquerda("$compensacao", 3).take(3))
    arquivo.escrever(preencherZerosEsquerda("$numeroBancoMatricula", 3).take(3))
    arquivo.escrever(preencherZerosEsquerda("$numeroAgencia", 5).take(5) + preencherComEspacos("", 1))
    arquivo.escrever(preencherZerosEsquerda(formatarContaBancaria("$numeroConta") + "$digitoConta", 13).take(13))
    arquivo.escrever(preencherComEspacos("", 1))
    arquivo.escrever(preencherComEspacos("$pessoaNome", 30).take(30))
    arquivo.escrever(preencherComEspacos(preencherZerosEsquerda("$numeroContrato",6), 20).take(20))
    arquivo.escrever(preencherZerosEsquerda(dataLancamento.formatar('ddMMyyyy'), 8).take(8) + "BRL" + preencherZerosEsquerda("0",17).take(17))/*preencherComEspacos("", 17))*/
    arquivo.escrever(preencherZerosEsquerda("$totalLiquidoTipoProc", 13).take(13) + preencherComEspacos("", 20) + preencherZerosEsquerda("0",23).take(23) + preencherComEspacos("", 52))
    arquivo.escrever("0" + preencherComEspacos("", 10))
    arquivo.novaLinha()
    
    totalLiquidoTipoProc = 0
  }
  
  if (matriculaId != proximaMatricula) {
    totalLiquidoGrupo = totalLiquidoGrupo + totalLiquido
  } else {
    if (tipoProcessamento != proximoProcessamento) {
      totalLiquidoGrupo = totalLiquidoGrupo + totalLiquido
    }
  }
  
  if (/*tcon != proximoTcon ||*/ proximoTipo == "fim") {
    totalLiquidoGrupoTruncado = truncarValor(totalLiquidoGrupo, 2)
    
    totalLiquidoGrupo = Caracteres.substituir("" + totalLiquidoGrupoTruncado, ".", "")
    sequencialMatGrupo = sequencialMatGrupo + 2
    
    arquivo.escrever("0" + numeroBanco + preencherZerosEsquerda("$loteTipoConta", 4).take(4))
    arquivo.escrever("5" + preencherComEspacos("", 9))
    arquivo.escrever(preencherZerosEsquerda("$sequencialMatGrupo", 6).take(6) + preencherZerosEsquerda("0", 3).take(3))
    arquivo.escrever(preencherZerosEsquerda("$totalLiquidoGrupo", 15).take(15) + preencherZerosEsquerda("0", 18).take(18) + preencherComEspacos("", 181))
    arquivo.novaLinha()
    
    totalLiquidoGrupo = 0
    sequencialMatGrupo = 0
    totalLiquidoTipoProc = 0
    matriculasId = []
  }
  
  sequencial++
    countMatDistinct = countMatDistinct + m
  tipoAnterior = tipoConta
  numeroBancoMatriculaAnterior = numeroBancoMatricula
}


// ------ Rodapé ------------------------- // ------------------------------
totalLinha = 0
totalLinha = ((countMatDistinct + 2) + (2 * loteTipoConta))

arquivo.escrever("0" + numeroBanco + "9999" + "9" + preencherComEspacos("", 9))
arquivo.escrever(preencherZerosEsquerda("$loteTipoConta", 6))
arquivo.escrever(preencherZerosEsquerda("$totalLinha", 6).take(6) + preencherZerosEsquerda("0", 6).take(6) + preencherComEspacos("", 205))

// Imprime linha vazia
arquivo.novaLinha()

// ------ Gravar ------------------------- // ------------------------------
Resultado.arquivo(arquivo)
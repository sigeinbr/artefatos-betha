//informações do script
//Layout de Arquivos CNAB - Versão 086 (SISPAG Itaú, fevereiro/24)
//Atualizado para permitir pagamento a favorecidos de qualquer banco (TED) além do Itaú
//Somente pagamentos a CPF. Segmento A para CREDITO_EM_CONTA/TED; Segmento A+B para PIX.
//DOC foi descontinuado pelo BACEN em 15/01/2024 (Nota 45 do manual) - pagamentos
//para outros bancos via CREDITO_EM_CONTA usam exclusivamente TED (forma 41).
//PIX é enviado obrigatoriamente em arquivo separado dos demais (item 2.2 do manual),
//usando a chave PIX = CPF do favorecido.

// ---------------------------------------------------------------------------
// Constantes de layout
// ---------------------------------------------------------------------------
// CÓDIGO DO BANCO vem do parâmetro numeroBanco (lido mais abaixo em codigoBanco),
// não é fixo aqui.
LAYOUT_ARQUIVO = '080'
LAYOUT_LOTE = '040'
TIPO_PAGAMENTO_SALARIOS = '30'
FORMA_CREDITO_CONTA_ITAU = '01'
FORMA_CREDITO_POUPANCA_ITAU = '05'
FORMA_TED_OUTRO_TITULAR = '41'
FORMA_PIX_TRANSFERENCIA = '45'
TIPO_CHAVE_PIX_CPF = '03'

// ---------------------------------------------------------------------------
// Funções auxiliares de formatação
// ---------------------------------------------------------------------------
preencherComEspacos = { texto, tamanho ->
  texto + Caracteres.repetir(" ", tamanho - texto.tamanho())
}

preencherZerosEsquerda = { numero, tamanho ->
  Caracteres.repetir('0', tamanho - numero.tamanho()) + numero
}

def truncarValor(valor, casas) {
  return valor.setScale(casas, BigDecimal.ROUND_DOWN)
}

def valorOuVazio(valor) {
  se (valor == nulo || "$valor" == 'null') {
    return ''
  }
  return "$valor"
}

removerCaracteresEspeciais = { texto ->
  return texto.expressao(~/[à|á|ã|â]/).substituirPor("a")
          .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
          .expressao(~/[é|ê]/).substituirPor("e")
          .expressao(~/[É|É]/).substituirPor("E")
          .expressao(~/[í]/).substituirPor("i")
          .expressao(~/[Í]/).substituirPor("I")
          .expressao(~/[õ|ó|ô]/).substituirPor("o")
          .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
          .expressao(~/[ü|ú]/).substituirPor("u")
          .expressao(~/[Ú|Ü]/).substituirPor("U")
          .expressao(~/[ç]/).substituirPor("c")
          .expressao(~/[Ç]/).substituirPor("C")
          .expressao(~/  /).substituirPor(" ")
          .expressao(~/[,|~\\~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("")
}

def formatarValorMonetario(valor, tamanho) {
  valorTruncado = truncarValor(valor, 2)
  semPonto = Caracteres.substituir("" + valorTruncado, '.', '')
  return preencherZerosEsquerda(semPonto, tamanho)
}

// Forma de pagamento CNAB conforme a forma cadastrada na matrícula e, para
// CREDITO_EM_CONTA, o banco/tipo de conta do favorecido (Nota 5)
// PIX             -> 45 (PIX Transferência, sempre em arquivo separado)
// 341 + POUPANCA  -> 05 (crédito poupança Itaú)
// 341 + demais    -> 01 (crédito conta corrente Itaú)
// outros bancos   -> 41 (TED outro titular) - DOC descontinuado (Nota 45)
def calcularFormaPagamento(formaPagamentoMatricula, numeroBancoFavorecido, tipoConta, codigoBanco) {
  se (formaPagamentoMatricula == 'PIX') {
    return FORMA_PIX_TRANSFERENCIA
  }
  se (numeroBancoFavorecido == codigoBanco) {
    se (tipoConta == 'POUPANCA') {
      return FORMA_CREDITO_POUPANCA_ITAU
    }
    return FORMA_CREDITO_CONTA_ITAU
  }
  return FORMA_TED_OUTRO_TITULAR
}

// Campo "Agência/Conta" do Segmento A (20 posições) - Nota 11
// Itaú/Unibanco (341/409): 0 + agência(4) + branco + zeros(6) + conta(6) + branco + dac(1)
// Outros bancos:           agência(5) + branco + conta(12) + branco + dac(1)
def formatarAgenciaConta(banco, agencia, conta, dac, codigoBanco) {
  dacFormatado = valorOuVazio(dac)
  se (banco == codigoBanco || banco == '409') {
    return preencherZerosEsquerda('', 1) +
           preencherZerosEsquerda("$agencia", 4).take(4) +
           preencherComEspacos('', 1) +
           preencherZerosEsquerda('', 6) +
           preencherZerosEsquerda("$conta", 6).take(6) +
           preencherComEspacos('', 1) +
           preencherZerosEsquerda(dacFormatado, 1).take(1)
  }
  return preencherZerosEsquerda("$agencia", 5).take(5) +
         preencherComEspacos('', 1) +
         preencherZerosEsquerda("$conta", 12).take(12) +
         preencherComEspacos('', 1) +
         preencherComEspacos(dacFormatado, 1).take(1)
}

// ---------------------------------------------------------------------------
// Escritores de registro (um campo por linha, com a posição exata do layout)
// ---------------------------------------------------------------------------

// Registro 0 - Header de Arquivo (240 bytes)
def escreverHeaderArquivo(arquivo, entidade, agencia, conta, dac, dataHoraGeracao, codigoBanco, nomeBanco) {
  arquivo.escrever(codigoBanco)                                               //001-003 CÓDIGO DO BANCO
  arquivo.escrever('0000')                                                    //004-007 CÓDIGO DO LOTE
  arquivo.escrever('0')                                                       //008     TIPO DE REGISTRO
  arquivo.escrever(preencherComEspacos('', 6))                                //009-014 BRANCOS
  arquivo.escrever(LAYOUT_ARQUIVO)                                            //015-017 LAYOUT DE ARQUIVO
  arquivo.escrever('2')                                                       //018     EMPRESA-INSCRIÇÃO (2=CNPJ)
  arquivo.escrever(preencherZerosEsquerda("${entidade.cnpj}", 14).take(14))   //019-032 INSCRIÇÃO NÚMERO
  arquivo.escrever(preencherComEspacos('', 20))                               //033-052 BRANCOS
  arquivo.escrever(preencherZerosEsquerda("$agencia", 5).take(5))             //053-057 AGÊNCIA
  arquivo.escrever(preencherComEspacos('', 1))                                //058     BRANCOS
  arquivo.escrever(preencherZerosEsquerda("$conta", 12).take(12))             //059-070 CONTA
  arquivo.escrever(preencherComEspacos('', 1))                                //071     BRANCOS
  arquivo.escrever(preencherZerosEsquerda("$dac", 1).take(1))                 //072     DAC
  arquivo.escrever(preencherComEspacos(entidade.nome, 30).take(30))           //073-102 NOME DA EMPRESA
  arquivo.escrever(preencherComEspacos(nomeBanco, 30).take(30))               //103-132 NOME DO BANCO
  arquivo.escrever(preencherComEspacos('', 10))                               //133-142 BRANCOS
  arquivo.escrever('1')                                                       //143     ARQUIVO-CÓDIGO (1=REMESSA)
  arquivo.escrever(dataHoraGeracao.formatar('ddMMyyyy'))                      //144-151 DATA DE GERAÇÃO
  arquivo.escrever(dataHoraGeracao.formatar('HHmmss'))                        //152-157 HORA DA GERAÇÃO
  arquivo.escrever(preencherZerosEsquerda('', 9))                             //158-166 ZEROS
  arquivo.escrever(preencherZerosEsquerda('', 5))                             //167-171 UNIDADE DE DENSIDADE (zeros - Nota 2)
  arquivo.escrever(preencherComEspacos('', 69))                               //172-240 BRANCOS
  arquivo.escrever('\r')
  arquivo.novaLinha()
}

// Registro 1 - Header de Lote (240 bytes)
def escreverHeaderLote(arquivo, numeroLote, formaPagamento, entidade, agencia, conta, dac, codigoBanco) {
  arquivo.escrever(codigoBanco)                                               //001-003 CÓDIGO DO BANCO
  arquivo.escrever(preencherZerosEsquerda("$numeroLote", 4).take(4))          //004-007 CÓDIGO DO LOTE
  arquivo.escrever('1')                                                       //008     TIPO DE REGISTRO
  arquivo.escrever('C')                                                       //009     TIPO DE OPERAÇÃO
  arquivo.escrever(TIPO_PAGAMENTO_SALARIOS)                                   //010-011 TIPO DE PAGAMENTO
  arquivo.escrever(formaPagamento)                                            //012-013 FORMA DE PAGAMENTO
  arquivo.escrever(LAYOUT_LOTE)                                               //014-016 LAYOUT DO LOTE
  arquivo.escrever(preencherComEspacos('', 1))                                //017     BRANCOS
  arquivo.escrever('2')                                                       //018     EMPRESA-INSCRIÇÃO (2=CNPJ)
  arquivo.escrever(preencherZerosEsquerda("${entidade.cnpj}", 14).take(14))   //019-032 INSCRIÇÃO NÚMERO
  arquivo.escrever(preencherComEspacos('', 4))                                //033-036 IDENTIFICAÇÃO DO LANÇAMENTO
  arquivo.escrever(preencherComEspacos('', 16))                               //037-052 BRANCOS
  arquivo.escrever(preencherZerosEsquerda("$agencia", 5).take(5))             //053-057 AGÊNCIA
  arquivo.escrever(preencherComEspacos('', 1))                                //058     BRANCOS
  arquivo.escrever(preencherZerosEsquerda("$conta", 12).take(12))             //059-070 CONTA
  arquivo.escrever(preencherComEspacos('', 1))                                //071     BRANCOS
  arquivo.escrever(preencherZerosEsquerda("$dac", 1).take(1))                 //072     DAC
  arquivo.escrever(preencherComEspacos(entidade.nome, 30).take(30))           //073-102 NOME DA EMPRESA
  arquivo.escrever(preencherComEspacos('', 30))                               //103-132 FINALIDADE DO LOTE
  arquivo.escrever(preencherComEspacos('', 10))                               //133-142 HISTÓRICO DE C/C
  arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais("${entidade.endereco.logradouro.descricao}"), 30).take(30)) //143-172 ENDEREÇO DA EMPRESA
  arquivo.escrever(preencherZerosEsquerda("${entidade.endereco.numero}", 5).take(5)) //173-177 NÚMERO
  arquivo.escrever(preencherComEspacos("${entidade.endereco.bairro.nome}", 15).take(15)) //178-192 COMPLEMENTO (bairro da empresa, mantido do script original)
  arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais("${entidade.endereco.logradouro.municipio.nome}"), 20).take(20)) //193-212 CIDADE
  arquivo.escrever(preencherComEspacos("${entidade.endereco.cep}", 8).take(8)) //213-220 CEP
  arquivo.escrever(preencherComEspacos("${entidade.endereco.logradouro.municipio.estado.sigla}", 2).take(2)) //221-222 ESTADO
  arquivo.escrever(preencherComEspacos('', 8))                                //223-230 BRANCOS
  arquivo.escrever(preencherComEspacos('', 10))                               //231-240 OCORRÊNCIAS (só no retorno)
  arquivo.escrever('\r')
  arquivo.novaLinha()
}

// Registro 3, Segmento A - detalhe do pagamento (240 bytes)
// pix=false: crédito em conta Itaú ou TED outro titular (Nota 11/35)
// pix=true : PIX Transferência por chave - câmara 009, campo 113-114 = 04 (chave
//            de endereçamento), agência/conta do favorecido fica zerada (Nota 11/36)
//            porque quem carrega a chave é o Segmento B
def escreverSegmentoA(arquivo, numeroLote, numeroRegistro, pagamento, dataLancamento, codigoBanco, pix) {
  contaAgencia = pix ? preencherZerosEsquerda('', 20) : formatarAgenciaConta(pagamento.numeroBancoFavorecido, pagamento.numeroAgencia, pagamento.numeroConta, pagamento.digitoConta, codigoBanco)
  valorFormatado = formatarValorMonetario(pagamento.totalLiquido, 15)
  camara = pix ? '009' : '000'
  identificacaoTransferencia = pix ? '04' : preencherComEspacos('', 2)

  arquivo.escrever(codigoBanco)                                               //001-003 CÓDIGO DO BANCO
  arquivo.escrever(preencherZerosEsquerda("$numeroLote", 4).take(4))          //004-007 CÓDIGO DO LOTE
  arquivo.escrever('3')                                                       //008     TIPO DE REGISTRO
  arquivo.escrever(preencherZerosEsquerda("$numeroRegistro", 5).take(5))      //009-013 NÚMERO DO REGISTRO
  arquivo.escrever('A')                                                       //014     SEGMENTO
  arquivo.escrever('000')                                                     //015-017 TIPO DE MOVIMENTO (inclusão)
  arquivo.escrever(camara)                                                    //018-020 CÂMARA (009 = PIX/SPI, Nota 35)
  arquivo.escrever(preencherZerosEsquerda("${pagamento.numeroBancoFavorecido}", 3).take(3)) //021-023 BANCO FAVORECIDO
  arquivo.escrever(contaAgencia)                                              //024-043 AGÊNCIA CONTA
  arquivo.escrever(preencherComEspacos(pagamento.nome, 30).take(30))          //044-073 NOME DO FAVORECIDO
  arquivo.escrever(preencherComEspacos("${pagamento.matriculaNumero}", 20).take(20)) //074-093 SEU NÚMERO
  arquivo.escrever(dataLancamento.formatar('ddMMyyyy'))                       //094-101 DATA DE PAGTO
  arquivo.escrever('REA')                                                     //102-104 MOEDA-TIPO
  arquivo.escrever(preencherZerosEsquerda('', 8))                             //105-112 CÓDIGO ISPB (não é TED p/ corretora/conta pagamento)
  arquivo.escrever(identificacaoTransferencia)                                //113-114 IDENTIF. TRANSFERÊNCIA (04 = chave PIX, Nota 36)
  arquivo.escrever(preencherZerosEsquerda('', 5))                             //115-119 ZEROS
  arquivo.escrever(valorFormatado)                                            //120-134 VALOR DO PAGTO
  arquivo.escrever(preencherComEspacos('', 15))                               //135-149 NOSSO NÚMERO (só no retorno)
  arquivo.escrever(preencherComEspacos('', 5))                                //150-154 BRANCOS
  arquivo.escrever(preencherZerosEsquerda('', 8))                             //155-162 DATA EFETIVA (só no retorno)
  arquivo.escrever(preencherZerosEsquerda('', 15))                            //163-177 VALOR EFETIVO (só no retorno)
  arquivo.escrever(preencherComEspacos('', 20))                               //178-197 FINALIDADE DETALHE
  arquivo.escrever(preencherZerosEsquerda('', 6))                             //198-203 Nº DO DOCUMENTO (só no retorno)
  arquivo.escrever(preencherZerosEsquerda("${pagamento.cpf}", 14).take(14))   //204-217 Nº DE INSCRIÇÃO (CPF)
  arquivo.escrever(preencherComEspacos('', 2))                                //218-219 FINALIDADE DOC E STATUS FUNCIONÁRIO
  arquivo.escrever(preencherComEspacos('', 5))                                //220-224 FINALIDADE TED
  arquivo.escrever(preencherComEspacos('', 5))                                //225-229 BRANCOS
  arquivo.escrever('0')                                                       //230     AVISO (0 = não emite)
  arquivo.escrever(preencherComEspacos('', 10))                               //231-240 OCORRÊNCIAS (só no retorno)
  arquivo.escrever('\r')
  arquivo.novaLinha()
}

// Registro 3, Segmento B - obrigatório para PIX Transferência por chave (240 bytes)
// Usa o mesmo NÚMERO DO REGISTRO do Segmento A correspondente (Nota 9).
// Chave PIX = CPF do favorecido (tipo de chave 03).
def escreverSegmentoBPix(arquivo, numeroLote, numeroRegistro, pagamento, codigoBanco) {
  cpfFormatado = preencherZerosEsquerda("${pagamento.cpf}", 11).take(11)

  arquivo.escrever(codigoBanco)                                               //001-003 CÓDIGO DO BANCO
  arquivo.escrever(preencherZerosEsquerda("$numeroLote", 4).take(4))          //004-007 CÓDIGO DO LOTE
  arquivo.escrever('3')                                                       //008     TIPO DE REGISTRO
  arquivo.escrever(preencherZerosEsquerda("$numeroRegistro", 5).take(5))      //009-013 NÚMERO DO REGISTRO
  arquivo.escrever('B')                                                       //014     CÓDIGO DO SEGMENTO
  arquivo.escrever(TIPO_CHAVE_PIX_CPF)                                        //015-016 TIPO CHAVE (03 = CPF/CNPJ, Nota 37)
  arquivo.escrever(preencherComEspacos('', 1))                                //017     BRANCOS
  arquivo.escrever('1')                                                       //018     EMPRESA-INSCRIÇÃO (1=CPF)
  arquivo.escrever(preencherZerosEsquerda("${pagamento.cpf}", 14).take(14))   //019-032 Nº DE INSCRIÇÃO (CPF)
  arquivo.escrever(preencherComEspacos('', 30))                               //033-062 BRANCOS
  arquivo.escrever(preencherComEspacos('', 65))                               //063-127 INFORMAÇÕES ENTRE USUÁRIOS
  arquivo.escrever(preencherComEspacos(cpfFormatado, 100).take(100))          //128-227 CHAVE PIX (CPF, Nota 40)
  arquivo.escrever(preencherComEspacos('', 3))                                //228-230 BRANCOS
  arquivo.escrever(preencherComEspacos('', 10))                               //231-240 OCORRÊNCIAS (só no retorno)
  arquivo.escrever('\r')
  arquivo.novaLinha()
}

// Registro 5 - Trailer de Lote (240 bytes)
def escreverTrailerLote(arquivo, numeroLote, totalRegistros, totalValor, codigoBanco) {
  arquivo.escrever(codigoBanco)                                               //001-003 CÓDIGO DO BANCO
  arquivo.escrever(preencherZerosEsquerda("$numeroLote", 4).take(4))          //004-007 CÓDIGO DO LOTE
  arquivo.escrever('5')                                                       //008     TIPO DE REGISTRO
  arquivo.escrever(preencherComEspacos('', 9))                                //009-017 BRANCOS
  arquivo.escrever(preencherZerosEsquerda("$totalRegistros", 6).take(6))      //018-023 TOTAL QTDE REGISTROS
  arquivo.escrever(formatarValorMonetario(totalValor, 18))                    //024-041 TOTAL VALOR PAGTOS
  arquivo.escrever(preencherZerosEsquerda('', 18))                            //042-059 ZEROS
  arquivo.escrever(preencherComEspacos('', 171))                              //060-230 BRANCOS
  arquivo.escrever(preencherComEspacos('', 10))                               //231-240 OCORRÊNCIAS (só no retorno)
  arquivo.escrever('\r')
  arquivo.novaLinha()
}

// Registro 9 - Trailer de Arquivo (240 bytes)
def escreverTrailerArquivo(arquivo, totalLotes, totalRegistros, codigoBanco) {
  arquivo.escrever(codigoBanco)                                               //001-003 CÓDIGO DO BANCO
  arquivo.escrever('9999')                                                    //004-007 CÓDIGO DO LOTE
  arquivo.escrever('9')                                                       //008     TIPO DE REGISTRO
  arquivo.escrever(preencherComEspacos('', 9))                                //009-017 BRANCOS
  arquivo.escrever(preencherZerosEsquerda("$totalLotes", 6).take(6))          //018-023 TOTAL QTDE DE LOTES
  arquivo.escrever(preencherZerosEsquerda("$totalRegistros", 6).take(6))      //024-029 TOTAL QTDE REGISTROS
  arquivo.escrever(preencherComEspacos('', 211))                              //030-240 BRANCOS
  arquivo.escrever('\r')
  arquivo.novaLinha()
}

// ---------------------------------------------------------------------------
// Parâmetros
// ---------------------------------------------------------------------------
processamentosSelecao = parametros.processamentos.selecionados.valor
subProcessamentosSelecao = parametros.subTipoProcessamento.selecionados.valor
competencia = parametros.competencia.valor

agenciaMantenedoraConta = parametros.agenciaMantenedoraConta.valor
numeroContaCorrente = parametros.numeroContaCorrente.valor
digitoVerificadorConta = parametros.digitoVerificadorConta.valor
dataLancamento = parametros.dataLancamento.valor

codigoBanco = parametros.numeroBanco.valor
formaPagamentoSelecao = parametros.formaPagamento.selecionados.valor

situacaoSelecao = parametros.situacaoSelecao.selecionados.size() > 0 ? parametros.situacaoSelecao.selecionados.valor : nulo
tipoMatriculaSelecao = parametros.tipoMatriculaSelecao.selecionados.size() > 0 ? parametros.tipoMatriculaSelecao.selecionados.valor : nulo
organogramaSelecao = parametros.organogramaSelecao.selecionados.size() > 0 ? parametros.organogramaSelecao.selecionados.valor : nulo
grupoFuncionalSelecao = parametros.grupoFuncionalSelecao.selecionados.size() > 0 ? parametros.grupoFuncionalSelecao.selecionados.valor : nulo
matriculaSelecao = parametros.matriculaSelecao.selecionados.size() > 0 ? parametros.matriculaSelecao.selecionados.valor : nulo
selecoesSelecao = parametros.selecaoAvancada.selecionados.size() > 0 ? parametros.selecaoAvancada.selecionados.valor : nulo

salarioInicial = parametros.salarioInicial.valor
salarioFinal = parametros.salarioFinal.valor
liquidoInicial = parametros.liquidoInicial.valor
liquidoFinal = parametros.liquidoFinal.valor

// ---------------------------------------------------------------------------
// Arquivo e fontes de dados
// ---------------------------------------------------------------------------
dataHoraGeracao = Datas.hoje()
carimboArquivo = dataHoraGeracao.formatar("ddMMyyyyHHmmss")

arquivo = Arquivo.novo("ITAU_240${carimboArquivo}.rem", 'txt', [encoding: 'iso-8859-1'])

dadosFolha = Dados['folha'].v2.remuneracoes
dadosEntidade = Dados['pessoal'].v2.entidade
dadosBancos = Dados.pessoal.v2.bancos

entidade = nulo
dadosEntidade.buscaEntidade().each { item -> entidade = item }

// Nome do banco (Header de Arquivo, posição 103-132) buscado a partir do código
// do banco informado no parâmetro numeroBanco, em vez de fixo no script
criterioBanco = "numeroBanco = '${codigoBanco}'"
imprimir('Criterio banco: ' + criterioBanco)

nomeBanco = ''
dadosBancos.busca(criterio: criterioBanco, campos: 'nome, numeroBanco').each { itemBanco ->
  nomeBanco = itemBanco.nome
}

escreverHeaderArquivo(arquivo, entidade, agenciaMantenedoraConta, numeroContaCorrente, digitoVerificadorConta, dataHoraGeracao, codigoBanco, nomeBanco)

// ---------------------------------------------------------------------------
// Busca das folhas
// ---------------------------------------------------------------------------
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
  .e('matricula.formaPagamento').contidoEm(formaPagamentoSelecao)
  .e('competencia').igual(competencia.toString())

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

imprimir('Criterio folha: ' + criterioFolha)

campos = 'valorLiquido, matricula.id, matricula.formaPagamento, matricula.codigoMatricula.numero, ' +
         'matricula.pessoa.nome, matricula.pessoa.cpf, matricula.contaBancariaPagamento.numero, ' +
         'matricula.contaBancariaPagamento.tipo, matricula.contaBancariaPagamento.agencia.banco.numeroBanco, ' +
         'matricula.contaBancariaPagamento.agencia.numero, matricula.contaBancariaPagamento.digito'

linhasFolha = []
dadosFolha.busca(campos: campos, ordenacao: 'matricula.pessoa.nome, matricula.codigoMatricula.numero',
                  parametros: [selecaoAvancada: criterioSelecaoAvancada], criterio: criterioFolha).each { item ->
  linhasFolha << item
}

// ---------------------------------------------------------------------------
// Agrupa por matrícula (soma o líquido de todos os processamentos da pessoa
// na competência em um único crédito) e monta a lista de pagamentos
// ---------------------------------------------------------------------------
pagamentos = []
linhasFolha.groupBy { it.matricula.id }.each { matriculaId, linhas ->
  primeira = linhas[0]
  totalLiquido = 0
  linhas.each { linha -> totalLiquido = totalLiquido + linha.valorLiquido }

  numeroBancoFavorecido = "${primeira.matricula.contaBancariaPagamento.agencia.banco.numeroBanco}"
  tipoConta = primeira.matricula.contaBancariaPagamento.tipo
  formaPagamentoMatricula = "${primeira.matricula.formaPagamento}"

  pagamentos << [
    nome: removerCaracteresEspeciais(primeira.matricula.pessoa.nome),
    cpf: primeira.matricula.pessoa.cpf,
    matriculaNumero: primeira.matricula.codigoMatricula.numero,
    numeroBancoFavorecido: numeroBancoFavorecido,
    numeroAgencia: primeira.matricula.contaBancariaPagamento.agencia.numero,
    numeroConta: primeira.matricula.contaBancariaPagamento.numero,
    digitoConta: valorOuVazio(primeira.matricula.contaBancariaPagamento.digito),
    totalLiquido: truncarValor(totalLiquido, 2),
    forma: calcularFormaPagamento(formaPagamentoMatricula, numeroBancoFavorecido, tipoConta, codigoBanco)
  ]
}

// ---------------------------------------------------------------------------
// Separa PIX dos demais - PIX vai obrigatoriamente em arquivo à parte (item 2.2
// do manual). Dentro dos demais, agrupa por forma de pagamento (cada forma vira
// um lote) e ordena por nome.
// ---------------------------------------------------------------------------
pagamentosPadrao = pagamentos.findAll { it.forma != FORMA_PIX_TRANSFERENCIA }
pagamentosPix = pagamentos.findAll { it.forma == FORMA_PIX_TRANSFERENCIA }

porForma = pagamentosPadrao.groupBy { it.forma }
ordemFormas = [FORMA_CREDITO_CONTA_ITAU, FORMA_CREDITO_POUPANCA_ITAU, FORMA_TED_OUTRO_TITULAR]

numeroLote = 0
totalLotesArquivo = 0
totalRegistrosArquivo = 2 // header de arquivo + trailer de arquivo

ordemFormas.each { forma ->
  linhasForma = porForma[forma]
  se (linhasForma != nulo && linhasForma.size() > 0) {
    linhasOrdenadas = linhasForma.sort { a, b -> a.nome <=> b.nome ?: a.matriculaNumero <=> b.matriculaNumero }

    numeroLote++
    escreverHeaderLote(arquivo, numeroLote, forma, entidade, agenciaMantenedoraConta, numeroContaCorrente, digitoVerificadorConta, codigoBanco)

    sequencialRegistro = 0
    totalValorLote = 0
    linhasOrdenadas.each { pagamento ->
      sequencialRegistro++
      escreverSegmentoA(arquivo, numeroLote, sequencialRegistro, pagamento, dataLancamento, codigoBanco, false)
      totalValorLote = totalValorLote + pagamento.totalLiquido
      imprimir(pagamento.nome + ' - banco ' + pagamento.numeroBancoFavorecido + ' - forma ' + forma + ' - valor ' + pagamento.totalLiquido)
    }

    totalRegistrosLote = sequencialRegistro + 2 // header de lote + trailer de lote
    escreverTrailerLote(arquivo, numeroLote, totalRegistrosLote, totalValorLote, codigoBanco)

    totalLotesArquivo++
    totalRegistrosArquivo = totalRegistrosArquivo + totalRegistrosLote
  }
}

escreverTrailerArquivo(arquivo, totalLotesArquivo, totalRegistrosArquivo, codigoBanco)

Resultado.arquivo(arquivo)

// ---------------------------------------------------------------------------
// Arquivo separado de PIX (item 2.2 do manual): um único lote, forma 45, cada
// pagamento gera Segmento A (chave de endereçamento) + Segmento B (chave = CPF)
// ---------------------------------------------------------------------------
se (pagamentosPix.size() > 0) {
  arquivoPix = Arquivo.novo("ITAU_240${carimboArquivo}_PIX.rem", 'txt', [encoding: 'iso-8859-1'])
  escreverHeaderArquivo(arquivoPix, entidade, agenciaMantenedoraConta, numeroContaCorrente, digitoVerificadorConta, dataHoraGeracao, codigoBanco, nomeBanco)

  pagamentosPixOrdenados = pagamentosPix.sort { a, b -> a.nome <=> b.nome ?: a.matriculaNumero <=> b.matriculaNumero }

  escreverHeaderLote(arquivoPix, 1, FORMA_PIX_TRANSFERENCIA, entidade, agenciaMantenedoraConta, numeroContaCorrente, digitoVerificadorConta, codigoBanco)

  sequencialPix = 0
  totalValorPix = 0
  pagamentosPixOrdenados.each { pagamento ->
    sequencialPix++
    escreverSegmentoA(arquivoPix, 1, sequencialPix, pagamento, dataLancamento, codigoBanco, true)
    escreverSegmentoBPix(arquivoPix, 1, sequencialPix, pagamento, codigoBanco)
    totalValorPix = totalValorPix + pagamento.totalLiquido
    imprimir(pagamento.nome + ' - PIX (chave CPF) - valor ' + pagamento.totalLiquido)
  }

  totalRegistrosLotePix = (sequencialPix * 2) + 2 // header de lote + (Segmento A + Segmento B por pessoa) + trailer de lote
  escreverTrailerLote(arquivoPix, 1, totalRegistrosLotePix, totalValorPix, codigoBanco)

  totalRegistrosArquivoPix = 2 + totalRegistrosLotePix // header de arquivo + trailer de arquivo
  escreverTrailerArquivo(arquivoPix, 1, totalRegistrosArquivoPix, codigoBanco)

  Resultado.arquivo(arquivoPix)
}
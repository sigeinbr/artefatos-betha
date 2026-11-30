// Funções
preencherComEspacos = { texto, tamanho ->
  valor = texto + Caracteres.repetir(" ", tamanho - texto.tamanho())
  retornar valor.take(tamanho)
}

preencherZerosEsquerda = { numero, tamanho ->
  valor = Caracteres.repetir('0', tamanho - numero.tamanho()) + numero
  retornar valor.take(tamanho)
}

preencherZerosDireita = { numero, tamanho ->
  valor = numero + Caracteres.repetir('0', tamanho - numero.tamanho())
  retornar valor.take(tamanho)
}

def truncarValor(valor, casas) {
  return valor.setScale(casas, BigDecimal.ROUND_DOWN)
}

def formatarContaBancaria(valor) {
  return valor.replace('.', '')
}

def removerCaracteresEspeciais = { texto ->
  return texto.expressao(~/[à|á|ã|â]/).substituirPor("a")
  .expressao(~/[Á|Ã|À|Â|Ã]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|É|Ê]/).substituirPor("E")
  .expressao(~/[É|É]/).substituirPor("")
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
  //imprimir texto
}
removerEspacoEmBranco = { texto ->
  texto.expressao(~/  /).substituirPor("")
}

// Parâmetros competencia
competencia = parametros.competencia.valor

//Parâmetro de matricula
contador = 0
matriculaSelecao = []
percorrer(parametros.matriculaSelecao.selecionados) {
  matriculaSelecao << item.valor
  contador++;
}

se (contador == 0) {
  matriculaSelecao = nulo
}

// Parâmetro Seleção Avançada
contador = 0
selecoesSelecao = []
percorrer (parametros.selecaoAvancada.selecionados) {
  selecoesSelecao << item.valor
  contador++;
}

se(contador == 0){
  selecoesSelecao = nulo
}

// Parâmetro situação matricula
//contador = 0
situacaoSelecao = []
se(parametros.situacaoSelecao.selecionados.size()){
  percorrer (parametros.situacaoSelecao.selecionados) {
    situacaoSelecao << item.valor
    //contador++
  }
}senao{
  situacaoSelecao = nulo
}

// Parâmetro tipos matricula
contador = 0
tipoMatriculaSelecao = []
percorrer (parametros.tipoMatriculaSelecao.selecionados) {
  tipoMatriculaSelecao << item.valor
  contador++;
}

se(contador == 0){
  tipoMatriculaSelecao = nulo
}

// Parâmetro organograma
contador = 0
organogramaSelecao = []
percorrer (parametros.organogramaSelecao.selecionados) {
  organogramaSelecao << item.valor
  contador++;
}

se(contador == 0){
  organogramaSelecao = nulo
}

// Parâmetro grupo funcional
contador = 0
grupoFuncionalSelecao = []
percorrer (parametros.grupoFuncionalSelecao.selecionados) {
  grupoFuncionalSelecao << item.valor
  contador++;
}

se(contador == 0){
  grupoFuncionalSelecao = nulo
}

// Parâmetro de Processamentos
processamentosSelecao = []
percorrer(parametros.processamentos.selecionados) {
  processamentosSelecao << item.valor
}

// Parâmetro de Sub Tipo de Processamentos
subProcessamentosSelecao = []
percorrer(parametros.subTipoProcessamento.selecionados) {
  subProcessamentosSelecao << item.valor
}

// Parâmetro de Líquidos
liquidoInicial = 0;
liquidoInicial = parametros.liquidoInicial.valor

liquidoFinal = 0;
liquidoFinal = parametros.liquidoFinal.valor

// Parâmetro de Salários
salarioInicial = 0;
salarioInicial = parametros.salarioInicial.valor

salarioFinal = 0;
salarioFinal = parametros.salarioFinal.valor

//Sequencial
sequencial = 0;
sequencial = parametros.sequencial.valor

// codigoConvenioBanco
codigoConvenioBanco = 0;
codigoConvenioBanco = removerCaracteresEspeciais(removerEspacoEmBranco(parametros.codigoConvenioBanco.valor.maiusculo()))

// agenciaMantenedoraConta
agenciaMantenedoraConta = 0;
agenciaMantenedoraConta = removerCaracteresEspeciais(removerEspacoEmBranco(parametros.agenciaMantenedoraConta.valor.maiusculo()))

// dataLancamento
dataLancamento = 0;
dataLancamento = parametros.dataLancamento.valor

// lote
lote = 0;
lote = parametros.lote.valor

// numeroContaCorrente
numeroContaCorrente = 0;
numeroContaCorrente = removerCaracteresEspeciais(removerEspacoEmBranco(parametros.numeroContaCorrente.valor.maiusculo()))

// numeroBanco
numeroBanco = 0;
numeroBanco = parametros.numeroBanco.valor

// configuracaoEvento
configuracaoEvento = parametros.configuracaoEvento.selecionados.valor
configuracaoEvento = configuracaoEvento.collect{Numeros.numero(it)}

nomeArquivo = 'credito-bb-' + competencia + '.rem'

// Arquivo
arquivo = Arquivo.novo(nomeArquivo, 'txt', [encoding: 'iso-8859-1']);


// ----------------------------- // ------------------------------------ //

// Fontes utilizadas
//dadosFolha = Dados['folha'].v1.remuneracoes
//dadosEntidade = Dados['pessoal'].v1.entidade
//fontePessoaFisica = Dados['pessoal'].v1.pessoaFisica
dadosFolha = Dados.folha.v2.remuneracoes
dadosEntidade = Dados.pessoal.v2.entidade
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

// Variáveis
matricula = nulo
entidade = nulo
tipoAnterior = 'inicio'
matriculasId = []
bancoID = []
pessoasId = []
loteTipoConta = 0
sequencialMatGrupo = 0
totalLiquidoGrupo = 0
countMatDistinct = 0
totalLiquidoTipoProc = 0
numeroBancoMatriculaAnterior = ''


// ---- Entidade --------------------- // -------------------

entidade = dadosEntidade.buscaEntidade(campos:"cnpj, nome, endereco(numero, complemento, cep, logradouro(descricao, municipio(nome, estado.sigla), tipoLogradouro(abreviatura, descricao)))",primeiro:true)

arquivo.escrever("001" + "0000" + "0" + preencherComEspacos("", 9) + "2")
arquivo.escrever(preencherZerosEsquerda("30301589000129", 14))
arquivo.escrever(preencherZerosEsquerda("$codigoConvenioBanco", 9) + "0126" + preencherComEspacos("", 7))
//arquivo.escrever(preencherComEspacos("${codigoConvenioBanco}", 20))
arquivo.escrever(preencherZerosEsquerda("$agenciaMantenedoraConta", 6))
arquivo.escrever(preencherZerosEsquerda("$numeroContaCorrente", 13) + preencherComEspacos("", 1))
//arquivo.escrever(preencherZerosEsquerda("${removerCaracteresEspeciais(removerEspacoEmBranco(agenciaMantenedoraConta.maiusculo()))}" + "0", 6).take(6))
//arquivo.escrever(preencherZerosEsquerda("${removerCaracteresEspeciais(removerEspacoEmBranco(numeroContaCorrente.maiusculo()))}", 13).take(13) + preencherComEspacos("", 1))
arquivo.escrever(preencherComEspacos("${removerCaracteresEspeciais(entidade.nome)}", 30) + preencherComEspacos("BANCO DO BRASIL", 30))
arquivo.escrever(preencherComEspacos("", 10) + "1")
arquivo.escrever(Datas.hoje().formatar('ddMMyyyyHHmmss').take(14) + "" + preencherZerosEsquerda("${sequencial}", 6))
//arquivo.escrever("082" + "01600" + preencherComEspacos("", 69)) ALTERADO PARA SE PARECE COM O DESKTOP
arquivo.escrever("030" + "01600" + preencherComEspacos("", 69))
arquivo.escrever('\r')
arquivo.novaLinha()




organogramasFundeb = [301587, 301579, 301582, 301578, 301581, 301586]
// --------- Folhas  ----------------------------- // --------------
criterioFolha = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('tipoProcessamento').contidoEm(processamentosSelecao)
.e('subTipoProcessamento').contidoEm(subProcessamentosSelecao)
.e('matricula.situacao').contidoEm(situacaoSelecao)
.e('matricula.tipo').contidoEm(tipoMatriculaSelecao)
.e('matricula.grupoFuncional.id').contidoEm(grupoFuncionalSelecao, [delimitador: ''])
.e('matricula.organograma.id').contidoEm(organogramaSelecao, [delimitador: ''])
//.e('matricula.organograma.id').naoContidoEm(organogramasFundeb, [delimitador: ''])
.e('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
.e('matricula.rendimentoMensal').maiorOuIgualQue(salarioInicial)
.e('matricula.rendimentoMensal').menorOuIgualQue(salarioFinal)
//.e('matricula.contaBancariaPagamento.tipo').diferenteDe('ELETRONICA')
//.e('matricula.contaBancariaPagamento.tipo').diferenteDe('NSGD')
.e('competencia').igual(competencia.toString());

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

contador = 0
folhas = []
folhasOutrosBancos = []


/**
* Busca todas as folhas com contas bancárias conforme o filtro passado, após a busca separa entre folhas do Banco do Brasil e outros bancos
**/
campos = "id,competencia, tipoProcessamento, subTipoProcessamento, valorLiquido, matricula.id, matricula.codigoMatricula.numero, matricula.codigoMatricula.contrato, matricula.pessoa.id, matricula.pessoa.nome, matricula.pessoa.cpf, matricula.situacao, matricula.rendimentoMensal, matricula.organograma.id, matricula.grupoFuncional.id, matricula.contaBancariaPagamento(numero,digito,tipo, agencia(numero,digito,banco.numeroBanco)), matricula.funcionario.cargo.descricao"
ordenacao = 'matricula.contaBancariaPagamento.tipo, matricula.pessoa.nome, matricula.codigoMatricula.numero, tipoProcessamento, dataPagamento'

/*
dadosFolha.busca(campos:campos, ordenacao: ordenacao, parametros:[selecaoAvancada: criterioSelecaoAvancada], criterio: criterioFolha).each{item ->
if (item.matricula.contaBancariaPagamento.agencia.banco.numeroBanco == numeroBanco) {
imprimir(item.matricula.contaBancariaPagamento.agencia.banco.numeroBanco)    
imprimir(numeroBanco) 
folhas << item
} else {
folhasOutrosBancos << item     digito
}
}
*/
dadosFolha.busca(campos:campos, ordenacao: ordenacao, parametros:[selecaoAvancada: criterioSelecaoAvancada], criterio: criterioFolha).each{r ->
  //criterioEvento = "configuracao.codigo = 44"
  
  //dadosFolha.buscaEventosDaFolha(criterio: criterioEvento, campos:"id, valorCalculado, valorReferencia", parametros: [idFolha: r.id]).each{ e ->
    //dadosFolhaDep = dadosFolha.buscaRateioDependentesEventoDaFolha(campos:"dependencia(pessoaDependente(nome, id, cpf)), valor, id", parametros:["idFolha":r.id,"idEvento":e.id])
    
    //percorrer(dadosFolhaDep){ folhaDep ->
      //fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
      //dadosPessoaFisica = fontePessoaFisica.buscaContaBancaria(campos:"principal, agencia(banco(numeroBanco, nome), numero, nome, digito), numero, digito, tipo", parametros:["pessoaFisicaId":folhaDep.dependencia.pessoaDependente.id])
      
      //percorrer(dadosPessoaFisica){ pf ->
        se(r.matricula.contaBancariaPagamento.agencia.banco.numeroBanco in["001","00100"]){
          folhas << r
        }
      //}
    //}
  //}
}

/**
* Insere as folhas dos outros bancos
**/
if (folhas.size() > 0) {
  /**
* Faz a ordenação pelo nome para quem tem o banco 001
**/
  folhas = folhas.sort{a, b ->
    a.matricula.pessoa.nome <=> b.matricula.pessoa.nome ?:
    a.matricula.codigoMatricula.numero <=> b.matricula.codigoMatricula.numero ?:
    a.tipoProcessamento <=> b.tipoProcessamento
  }
  
  //folhas.addAll(folhasOutrosBancosSorted)
}


/**
*Após toda a trativa de ordenação das folhas, inicia-se a lógica para criar o arquivo bancário
**/

folhas.eachWithIndex{folha, i ->
  m = 1
  //percorrer(matriculasId){ id ->
  //  se (id == folha.dependencia.pessoaDependente.id) {
  //    //m = 0
  //    parar()
  //  }
  //}
  
  matriculasId << folha.matricula.id

  se (folhas[i+1]) {
    proximaFolha = folhas[i+1]
    proximoTipo = proximaFolha.matricula.contaBancariaPagamento.tipo
    proximoProcessamento = proximaFolha.tipoProcessamento
    proximaMatricula = proximaFolha.matricula.id
    proximoNumeroBancoMatricula = proximaFolha.matricula.contaBancariaPagamento.agencia.banco.numeroBanco
  } senao {
    proximoTipo = 'fim'
    proximoProcessamento = ''
    proximaMatricula = ''
    proximoNumeroBancoMatricula = ''
  }
  
  pessoaNome = folha.matricula.pessoa.nome
  cpf = folha.matricula.pessoa.cpf
  matriculaId = folha.matricula.id
  matriculaNumero = folha.matricula.codigoMatricula.numero
  matriculaContrato = folha.matricula.codigoMatricula.contrato
  matriculaSituacao = folha.matricula.$situacao.descricao
  rendimentoMensal = folha.matricula.rendimentoMensal
  totalLiquido = folha.valorLiquido
  tipoProcessamento = folha.tipoProcessamento
  
  //PEGANDO ENDEREÇO DA MATRICULA
  // AVISO: Se a pessoaFisica possuir mais de um endereço, talvez os dados não batam, pois este Script só considera o primeiro da lista
  fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
  camposEnd = "logradouro(descricao, tipoLogradouro(descricao)), bairro(nome, municipio(nome, estado.uf)), numero, complemento, cep"
  pessoaEndereco = fontePessoaFisica.buscaEndereco(campos:camposEnd, parametros:["pessoaFisicaId":folha.matricula.pessoa.id], primeiro:true)
  nomeRua = Caracteres.removeEspacos("$pessoaEndereco.logradouro.tipoLogradouro.descricao $pessoaEndereco.logradouro.descricao".maiusculo())
  numeroCasa = pessoaEndereco.numero.expressao(~/[0-9]+/).concatenarValoresEncontrados()
  complementoEnd = Caracteres.removeEspacos("$pessoaEndereco.complemento".maiusculo())
  bairroEnd = Caracteres.removeEspacos("$pessoaEndereco.bairro.nome".maiusculo())
  cidadeEnd = Caracteres.removeEspacos("$pessoaEndereco.bairro.municipio.nome".maiusculo())
  estadoEnd = Caracteres.removeEspacos("$pessoaEndereco.bairro.municipio.estado.uf".maiusculo())
  cepEnd = Caracteres.removeEspacos("$pessoaEndereco.cep")
  
  // ----- Conta ---- // ------
  numeroConta = folha.matricula.contaBancariaPagamento.numero
  digitoConta = folha.matricula.contaBancariaPagamento.digito
  numeroBancoMatricula = (folha.matricula.contaBancariaPagamento.agencia.banco.numeroBanco).esquerda(3)
  tipoConta = folha.matricula.contaBancariaPagamento.tipo
  numeroAgencia = folha.matricula.contaBancariaPagamento.agencia.numero
  digitoAgencia = folha.matricula.contaBancariaPagamento.agencia.digito
  
  se (numeroBancoMatricula == numeroBanco) {
    tcon = ''
    se (numeroBancoMatricula != numeroBanco) {
      tcon = '03'
    } senao {
      se (tipoConta == 'POUPANCA') {
        tcon = '05'
      } senao {
        se (tipoConta == 'CORRENTE') {
          tcon = '01'
        } senao {
          se (tipoConta == 'SALARIO') {
            tcon = '01'
          }
        }
      }
    }
    se (numeroBancoMatriculaAnterior != numeroBanco) {
      tconAnterior = '03'
    } senao {
      se (tipoAnterior == 'POUPANCA') {
        tconAnterior = '05'
      } senao {
        se (tipoAnterior == 'CORRENTE') {
          tconAnterior = '01'
        } senao {
          se (tipoAnterior == 'SALARIO') {
            tconAnterior = '01'
          }
        }
      }
    }
    
    se (proximoNumeroBancoMatricula != numeroBanco) {
      proximoTcon = '03'
    } senao {
      se (proximoTipo == 'POUPANCA') {
        proximoTcon = '05'
      } senao {
        se (proximoTipo == 'CORRENTE') {
          proximoTcon = '01'
        } senao {
          se (proximoTipo == 'SALARIO') {
            proximoTcon = '01'
          }
        }
      }
    }
    
    se (/*tcon != tconAnterior ||*/ tipoAnterior == 'inicio') { //MODIFICADO
      loteTipoConta++;
      
      arquivo.escrever("$numeroBanco" + preencherZerosEsquerda("${loteTipoConta}", 4) + "1" + "C" + "30")
      arquivo.escrever(tcon + "020" + preencherComEspacos("", 1) + "2") //ESSE 020 ERA 040
      arquivo.escrever(preencherZerosEsquerda("30301589000129", 14))
      arquivo.escrever(preencherZerosEsquerda("$codigoConvenioBanco", 9) + '0126' + preencherComEspacos("", 7))
      //arquivo.escrever(preencherZerosEsquerda("$codigoConvenioBanco", 6) + preencherComEspacos("", 14))
      arquivo.escrever(preencherZerosEsquerda("$agenciaMantenedoraConta", 6))
      arquivo.escrever(preencherZerosEsquerda("$numeroContaCorrente", 13) + preencherComEspacos("", 1))
      arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais("$entidade.nome".maiusculo()), 30) + preencherComEspacos("", 40))
      arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais("$entidade.endereco.logradouro.tipoLogradouro.descricao " + "$entidade.endereco.logradouro.descricao").maiusculo(), 30))
      arquivo.escrever(preencherZerosEsquerda("$entidade.endereco.numero", 5))
      arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais("${entidade.endereco.complemento ? entidade.endereco.complemento : ''}"), 15))
      arquivo.escrever(preencherComEspacos("$entidade.endereco.logradouro.municipio.nome", 20))
      arquivo.escrever(preencherComEspacos("$entidade.endereco.cep", 8))
      arquivo.escrever(preencherComEspacos("$entidade.endereco.logradouro.municipio.estado.sigla", 2))
      //arquivo.escrever("S" + preencherComEspacos("", 18)) EDITADO PARA SE PARECER COM O DESKTOP
      arquivo.escrever(preencherComEspacos("",18))
      arquivo.escrever('\r')
      arquivo.novaLinha()
    }
    
    sequencialMatGrupo = sequencialMatGrupo + m
    compensacao = totalLiquido > 5000 ? "018" : "700"
    numeroContrato = matriculaNumero //+ "" + matriculaContrato
    
    totalLiquidoTipoProc = totalLiquidoTipoProc + totalLiquido
    
    se (matriculaId != proximaMatricula) {
      totalLiquidoTruncado = truncarValor(totalLiquidoTipoProc, 2)
      
      totalLiquidoTipoProc = Caracteres.substituir(""+totalLiquidoTruncado, ".", "")
      
      // CONVERTENDO OS DIGITOS PARA ESPAÇO VAZIO CASO ELES FOREM NULOS
      if (digitoConta == "null" || digitoConta == null) {
        digitoConta = " "
      }
      
      if (digitoAgencia == "null" || digitoAgencia == null) {
        digitoAgencia = " "
      }
      
      imprimir "numeroConta: '$numeroConta' -- digitoConta: '$digitoConta'"
      
      /////////////////////////// Segmento A ///////////////////////////
      arquivo.escrever("001" + preencherZerosEsquerda("${loteTipoConta}", 4)) //Código do Banco +Lote de Serviço 
      arquivo.escrever("3" + preencherZerosEsquerda("${sequencialMatGrupo}", 5) + "A" + "0" + "00" + "000")
      arquivo.escrever(preencherZerosEsquerda("${numeroBancoMatricula}", 3))
      arquivo.escrever(preencherZerosEsquerda("${numeroAgencia}", 5) + preencherComEspacos("${digitoAgencia}", 1))
      arquivo.escrever(preencherZerosEsquerda(formatarContaBancaria("${numeroConta}"), 12) + preencherComEspacos("${digitoConta}", 1))
      arquivo.escrever(preencherComEspacos("", 1))
      arquivo.escrever(preencherComEspacos("${removerCaracteresEspeciais(pessoaNome.maiusculo())}", 30))
      arquivo.escrever(preencherComEspacos("${preencherZerosEsquerda(numeroContrato.toString(), 6)}", 20))
      arquivo.escrever(preencherZerosEsquerda(dataLancamento.formatar('ddMMyyyy'), 8) + "BRL" + preencherZerosEsquerda("", 15))
      arquivo.escrever(preencherZerosEsquerda("${totalLiquidoTipoProc}", 15) + preencherComEspacos("", 9))
      //arquivo.escrever(preencherComEspacos("", 3) + "01" + "N" + "1" + preencherZerosEsquerda(dataLancamento.formatar('dd'), 2).take(2) + preencherZerosEsquerda("", 65)) EU
      arquivo.escrever(preencherComEspacos("", 11) + preencherZerosEsquerda("", 21)) //EU
      arquivo.escrever(tcon == "03" ? "06" : "00")
      arquivo.escrever(preencherComEspacos("", 52) + "0" + preencherComEspacos("", 10)) //EU
      arquivo.escrever('\r')
      arquivo.novaLinha()
      
      sequencialMatGrupo = sequencialMatGrupo + m
      
      /////////////////////////// Segmento B ///////////////////////////
      arquivo.escrever("001" + preencherZerosEsquerda("${loteTipoConta}", 4))
      arquivo.escrever("3" +  preencherZerosEsquerda("${sequencialMatGrupo}", 5) + "B" + preencherComEspacos("", 3)) //PULADO, MAS PARECE QUE O PRIMEIRO É TIPO UM CONTADOR DE REGISTRO
      //INFORMAÇÕES DO FAVORECIDO
      arquivo.escrever("1" + preencherZerosEsquerda("${cpf}",14)) //TIPO 1 + CPF do beneficiario
      arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais(nomeRua),30)) //RUA
      arquivo.escrever(preencherZerosEsquerda("${numeroCasa}",5)) //NÚMERO DA CASA
      arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais(complementoEnd),15)) //COMPLEMENTO
      arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais(bairroEnd),15)) //BAIRRO
      arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais(cidadeEnd),20)) //CIDADE
      arquivo.escrever(preencherComEspacos(cepEnd.esquerda(5),5)) //CEP
      arquivo.escrever(preencherComEspacos(cepEnd.direita(3),3)) //COMPLEMENTO CEP
      arquivo.escrever(preencherComEspacos(estadoEnd,2)) //ESTADO
      //INFORMAÇÕES DO PAGAMENTO
      arquivo.escrever(preencherZerosEsquerda(dataLancamento.formatar('ddMMyyyy'), 8)) //DATA VENCIMENTO
      arquivo.escrever(preencherZerosEsquerda("${totalLiquidoTipoProc}", 15)) //VALOR DOCUMENTO
      arquivo.escrever(preencherZerosEsquerda("", 15)) //VALOR ABATIMENTO
      arquivo.escrever(preencherZerosEsquerda("", 15)) //VALOR DESCONTO
      arquivo.escrever(preencherZerosEsquerda("", 15)) //VALOR MORA
      arquivo.escrever(preencherZerosEsquerda("", 15)) //VALOR MULTA
      arquivo.escrever(preencherComEspacos("${numeroContrato}".take(6), 15)) //CÓDIGO DO FAVORECIDO
      arquivo.escrever(preencherComEspacos("", 15))
      arquivo.escrever('\r')
      arquivo.novaLinha()
      
      totalLiquidoTipoProc = 0
    }
    //inicio registro A
    // sequencialMatGrupo2 = sequencialMatGrupo
    //sequencialMatGrupo = sequencialMatGrupo + m
    
    //Segmento B
    /*  arquivo.escrever("001" + preencherZerosEsquerda("${loteTipoConta}", 4).take(4))
arquivo.escrever("3" + preencherZerosEsquerda("${sequencialMatGrupo}", 5).take(5) + "B" + preencherComEspacos("", 3) + "1")
arquivo.escrever(preencherZerosEsquerda("${cpf}", 14).take(14))
arquivo.escrever(preencherComEspacos("${logradouro}", 30).take(30))
arquivo.escrever(preencherZerosEsquerda("${numeroLogradouro}", 5).take(5))
arquivo.escrever(preencherComEspacos("${complemento}", 15).take(15))
arquivo.escrever(preencherComEspacos("${bairro}", 15).take(15))    
arquivo.escrever(preencherComEspacos("${municipio}", 20).take(20))
arquivo.escrever(preencherComEspacos("${cep}", 8).take(8))
arquivo.escrever(preencherComEspacos("${estado}", 2).take(2))
arquivo.escrever(preencherZerosEsquerda(dataLancamento.formatar('ddMMyyyy'), 8).take(8) + preencherZerosEsquerda("", 72))
arquivo.escrever(tcon == "03" ? "06" : "00")
arquivo.escrever("0" + preencherComEspacos("", 30))
arquivo.escrever('\r')
arquivo.novaLinha() */
    
    se (matriculaId != proximaMatricula) {
      totalLiquidoGrupo = totalLiquidoGrupo + totalLiquido
    } senao {
      se (tipoProcessamento != proximoProcessamento){
        totalLiquidoGrupo = totalLiquidoGrupo + totalLiquido
      }
    }
    
    /////////////////////////// Rodapé matrícula ///////////////////////////
    se (/*tcon != proximoTcon || */proximoTipo == "fim") {
      
      totalLiquidoGrupoTruncado = truncarValor(totalLiquidoGrupo, 2)
      totalLiquidoGrupoConvertido = Caracteres.substituir(""+totalLiquidoGrupoTruncado, ".", "")
      sequencialMatGrupo = sequencialMatGrupo + 2
      
      arquivo.escrever("001" + preencherZerosEsquerda("${loteTipoConta}", 4).take(4)) // Código do banco na compensação + lote de serviço
      arquivo.escrever("5" + preencherComEspacos("", 9)) // Tipo de registro + Uso exclusivo FEBRABAN-2
      arquivo.escrever(preencherZerosEsquerda("${sequencialMatGrupo}", 6).take(6)) // Quantidade de registros do lote
      arquivo.escrever(preencherZerosEsquerda("${totalLiquidoGrupoConvertido}", 18).take(18)) // Somatório de valores
      arquivo.escrever(preencherZerosEsquerda("", 18) + preencherComEspacos("", 181)) // Somatório quantidade de moedas + (Número Aviso Débito + Uso exclusivo FEBRABAN-2 + Ocorrências)
      arquivo.escrever('\r')
      arquivo.novaLinha()
      
      //totalLiquidoGrupo = 0
      //sequencialMatGrupo = 0
      totalLiquidoTipoProc = 0
      matriculasId = []
    }
    
    sequencial++;
    countMatDistinct = countMatDistinct + m
    tipoAnterior = tipoConta
    numeroBancoMatriculaAnterior = numeroBancoMatricula
  }
}

// ------ Rodapé tcon ------------------------- // ------------------------------
totalLinha = 0
totalLinha = (((countMatDistinct * 2) + 2) + (2 * loteTipoConta))

arquivo.escrever("001" + "9999" + "9" + preencherComEspacos("", 9))
arquivo.escrever(preencherZerosEsquerda("${loteTipoConta}", 6))
arquivo.escrever(preencherZerosEsquerda("${totalLinha}", 6).take(6))
arquivo.escrever(preencherZerosEsquerda("", 6) + preencherComEspacos("", 205))

// Imprime linha vazia
arquivo.escrever('\r')
arquivo.novaLinha()
// ------ Gravar ------------------------- // ------------------------------
Resultado.arquivo(arquivo)	
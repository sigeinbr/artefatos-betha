//informações do script
//https://docs.google.com/document/d/1fe9dMk3x3cP3kDovUkvXtpJzZdsy7TduOrv_8AWwxvQ/edit?usp=sharing
//Editado por Elias Takak | Tarefa CSMCSM-81545
//Correção Neemias para atender Frontin 26042023


//COMPONENTE
//comp_genericos = importar('comp_genericos')

// Funções
preencherComEspacos = { texto, tamanho ->
  texto + Caracteres.repetir(" ", tamanho - texto.tamanho())
}

preencherZerosEsquerda = { numero, tamanho ->
  Caracteres.repetir('0', tamanho - numero.tamanho()) + numero
}

preencherZerosDireita = { numero, tamanho ->''
  numero + Caracteres.repetir('0', tamanho - numero.tamanho())
}

def truncarValor(valor, casas) {
  return valor.setScale(casas, BigDecimal.ROUND_DOWN)
}

def formatarContaBancaria(valor) {
  return valor.replace('.', '')
}

def removerCaracteresEspeciais = { texto ->
    return texto.expressao(~/[à|á|ã|â]/).substituirPor("a")
            .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
            .expressao(~/[é|ê]/).substituirPor("e")
            .expressao(~/[É|É]/).substituirPor("E")
            .expressao(~/[É|É|É]/).substituirPor("E")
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

// Arquivo
arquivo = Arquivo.novo("ITAU_240${Datas.hoje().formatar("ddMMyyyyHHmmss")}.rem", 'txt', [encoding: 'iso-8859-1']);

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

// Parâmetros competencia
competencia = parametros.competencia.valor

//Sequencial
sequencial = 0;
sequencial = parametros.sequencial.valor

// numeroBanco
numeroBanco = 0;
numeroBanco = parametros.numeroBanco.valor

// codigoConvenioBanco
codigoConvenioBanco = 0;
codigoConvenioBanco = parametros.codigoConvenioBanco.valor

// tipoCompromisso
tipoCompromisso = 0;
tipoCompromisso = parametros.tipoCompromisso.valor

// codigoCompromisso
codigoCompromisso = 0;
codigoCompromisso = parametros.codigoCompromisso.valor

// parametroTransmissao
parametroTransmissao = 0;
parametroTransmissao = parametros.parametroTransmissao.valor

// agenciaMantenedoraConta
agenciaMantenedoraConta = 0;
agenciaMantenedoraConta = parametros.agenciaMantenedoraConta.valor

// numeroContaCorrente
numeroContaCorrente = 0;
numeroContaCorrente = parametros.numeroContaCorrente.valor

// digitoVerificadorConta
digitoVerificadorConta = 0;
digitoVerificadorConta = parametros.digitoVerificadorConta.valor

// dataLancamento
dataLancamento = 0;
dataLancamento = parametros.dataLancamento.valor

// Parâmetro situação matricula
situacaoSelecao = []
se(parametros.situacaoSelecao.selecionados.size() > 0){
  percorrer (parametros.situacaoSelecao.selecionados) {
    situacaoSelecao << item.valor
  }
}senao{
  situacaoSelecao = nulo
}

// Parâmetro tipos matricula
tipoMatriculaSelecao = []
se(parametros.tipoMatriculaSelecao.selecionados.size() > 0){
  percorrer (parametros.tipoMatriculaSelecao.selecionados) {
    tipoMatriculaSelecao << item.valor
  }
}senao{
  tipoMatriculaSelecao = nulo
}


// Parâmetro de Sal?rios
salarioInicial = 0;
salarioInicial = parametros.salarioInicial.valor

salarioFinal = 0;
salarioFinal = parametros.salarioFinal.valor

// parametroNumeroBancoMatriculas
parametroNumeroBancoMatriculas = 0;
parametroNumeroBancoMatriculas = parametros.numeroBanco.valor
if(parametroNumeroBancoMatriculas == null){
 	parametroNumeroBancoMatriculas = 0
}

// Parâmetro organograma
organogramaSelecao = []
se(parametros.organogramaSelecao.selecionados.size() > 0){
  percorrer (parametros.organogramaSelecao.selecionados) {
    organogramaSelecao << item.valor
  }
}senao{
  organogramaSelecao = nulo
}


// Parâmetro grupo funcional

grupoFuncionalSelecao = []
se(parametros.grupoFuncionalSelecao.selecionados.size() > 0){
  percorrer (parametros.grupoFuncionalSelecao.selecionados) {
    grupoFuncionalSelecao << item.valor
  }
}senao{
  grupoFuncionalSelecao = nulo
}

//Parametro de matricula
matriculaSelecao = []
se(parametros.matriculaSelecao.selecionados.size() >0){
  percorrer(parametros.matriculaSelecao.selecionados) {
    matriculaSelecao << item.valor
  }
}senao{
  matriculaSelecao = nulo
}

// Parâmetro Seleção Avançada
selecoesSelecao = []
se(parametros.selecaoAvancada.selecionados.size()>0){
  percorrer (parametros.selecaoAvancada.selecionados) {
    selecoesSelecao << item.valor    
  }
}senao{
  selecoesSelecao = nulo
}
// Parâmetro de Liquidos
liquidoInicial = 0;
liquidoInicial = parametros.liquidoInicial.valor

liquidoFinal = 0;
liquidoFinal = parametros.liquidoFinal.valor

// lote
lote = 0;
lote = parametros.lote.valor


// ----------------------------- // ------------------------------------ //

// Fontes utilizadas

fontePessoaFisica = Dados['pessoal'].v2.pessoaFisica
dadosFolha = Dados['folha'].v2.remuneracoes
dadosEntidade = Dados['pessoal'].v2.entidade

// Variáveis
matricula = nulo
entidade = nulo
tipoAnterior = 'inicio'
matriculasId = []
numerosGrupoTexto = ''
tiposGrupoTexto = ''
loteTipoConta = 0
sequencialMatGrupo = 0
sequencialMatGrupo2 = 0 
totalLiquidoGrupo = 0
countMatDistinct = 0
totalLiquidoTipoProc = 0
numeroBancoMatriculaAnterior = ''


// ---- Entidade --------------------- // -------------------
//INICIANDO HEADER DO ARQUIVO

percorrer(dadosEntidade.buscaEntidade()){ item ->
  entidade = item
  
  arquivo.escrever("$numeroBanco" + "0000" + "0" + preencherComEspacos("", 6) + '050'+ "2") //CÓDIGO DO BANCO + CÓDIGO DO LOTE + TIPO DE REGISTRO + BRANCOS + LAYOUT DE ARQUIVO +CÓDIGO DE INSCRIÇÃO
  arquivo.escrever(preencherZerosEsquerda("$item.cnpj", 14).take(14)) //INSCRIÇÃO NÚMERO
  arquivo.escrever(preencherComEspacos("", 20)) //BRANCOS
  arquivo.escrever('0') //ZEROS
  arquivo.escrever(preencherZerosEsquerda("$agenciaMantenedoraConta", 4).take(4)+preencherComEspacos("", 1)) //AGÊNCIA+BRANCOS
  arquivo.escrever('0000000') //ZEROS
  arquivo.escrever(preencherZerosEsquerda("$numeroContaCorrente", 5).take(5))//CONTA
  arquivo.escrever(preencherComEspacos("", 1)) //BRANCOS
  arquivo.escrever(preencherZerosEsquerda("$digitoVerificadorConta",1).take(1)) //DAC
  //arquivo.escrever(preencherComEspacos("$item.nome", 30).take(30)) //NOME DA EMPRESA
  arquivo.escrever(preencherComEspacos(item.nome, 30).take(30)) //NOME DA EMPRESA
  arquivo.escrever(preencherComEspacos("BANCO ITAU S.A.", 30).take(30)) //NOME DO BANCO
  arquivo.escrever(preencherComEspacos("", 10)) //BRANCOS
  arquivo.escrever('1') //CÓDIGO DO ARQUIVO
  arquivo.escrever(Datas.hoje().formatar('ddMMyyyyHHmmss'))//DATA DE GERAÇÃO
  arquivo.escrever('000000000') //ZEROS        
  arquivo.escrever('01600') //UNIDADE DE DENSIDADE  
  arquivo.escrever(preencherComEspacos("", 69)) //BRANCOS                  
  arquivo.escrever('\r')
  arquivo.novaLinha()
}

//FINALIZADO HEADER ARQUIVO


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
.e('matricula.formaPagamento').igual("CREDITO_EM_CONTA")
/*.e('matricula.contaBancariaPagamento.tipo').diferenteDe('ELETRONICA')
.e('matricula.contaBancariaPagamento.tipo').diferenteDe('NSGD')*/
.e('competencia').igual(competencia.toString());

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])
imprimir(matriculaSelecao)
folhas = []
folhasOutrosBancos = []
folhasBancoAtual = []


/**
* Busca todas as folhas com contas bancárias conforme o filtro passado, após a busca separa entre folhas e outros bancos
**/
dadosFolha.busca(campos:"competencia, tipoProcessamento, subTipoProcessamento, valorLiquido, matricula.tipo, matricula.id, matricula.codigoMatricula.numero, matricula.codigoMatricula.contrato, matricula.pessoa.nome, matricula.pessoa.id, matricula.pessoa.cpf, matricula.situacao, matricula.rendimentoMensal, matricula.organograma.id, matricula.grupoFuncional.id, matricula.contaBancariaPagamento.numero, matricula.contaBancariaPagamento.tipo, matricula.contaBancariaPagamento.agencia.banco.numeroBanco, matricula.contaBancariaPagamento.agencia.numero, matricula.contaBancariaPagamento.agencia.digito, matricula.contaBancariaPagamento.digito", ordenacao: 'matricula.contaBancariaPagamento.tipo, matricula.pessoa.nome, matricula.codigoMatricula.numero, tipoProcessamento', parametros:[selecaoAvancada: criterioSelecaoAvancada], criterio: criterioFolha).each{item ->
  if (item.matricula.contaBancariaPagamento.agencia.banco.numeroBanco == '341') {
    folhasBancoAtual << item
    imprimir(item.matricula.pessoa.nome)
  } else {
    if(parametroNumeroBancoMatriculas != 0){
    }else{
    	folhasOutrosBancos << item
    }
    imprimir(item.matricula.pessoa.nome)
  }
}
/*Insere as folhas do banco, verificar se não deu problema com a ordenação do tipo de conta*/
if(folhasBancoAtual.size() > 0){
  /* Faz a ordenação pelo nome para quem tem o banco 341*/
   folhasBancoAtualSorted = folhasBancoAtual.sort{a, b ->
    a.matricula.pessoa.nome <=> b.matricula.pessoa.nome ?:
    a.matricula.pessoa.id <=> b.matricula.pessoa.id ?:
    a.matricula.codigoMatricula.numero <=> b.matricula.codigoMatricula.numero ?:
    a.tipoProcessamento <=> b.tipoProcessamento
  }
  folhas.addAll(folhasBancoAtualSorted)  
}


/**
* Insere as folhas dos outros bancos
**/
if (folhasOutrosBancos.size() > 0) {
  /**
* Faz a ordenação das folhas de outros bancos por NOME, CÓDIGO DA MATRÍCULA, TIPO DE PROCESSAMENTO
**/
  folhasOutrosBancosSorted = folhasOutrosBancos.sort{a, b ->
    a.matricula.pessoa.nome <=> b.matricula.pessoa.nome ?:
    a.matricula.pessoa.id <=> b.matricula.pessoa.id ?:
    a.matricula.codigoMatricula.numero <=> b.matricula.codigoMatricula.numero ?:
    a.tipoProcessamento <=> b.tipoProcessamento
  }
  folhas.addAll(folhasOutrosBancosSorted)
}


/**
* Após toda a trativa de ordenação das folhas, inicia-se a lógica para criar o arquivo bancário
**/
sequenciaMatGrupo = 0
folhas.eachWithIndex{folha, i ->
  
  
  m = 1
  percorrer(matriculasId){ id ->
    se (id == folha.matricula.id) {
      //m = 0
      parar()
    }
  }
  
  matriculasId << folha.matricula.id
  
  se (folhas[i+1]) {
    proximaFolha = folhas[i+1]
    proximoTipo = proximaFolha.matricula.contaBancariaPagamento.tipo
    proximoProcessamento = proximaFolha.tipoProcessamento
    proximaMatricula = "${proximaFolha.matricula.pessoa.id}|${proximaFolha.matricula.contaBancariaPagamento.agencia.numero}|${proximaFolha.matricula.contaBancariaPagamento.numero}|${proximaFolha.matricula.contaBancariaPagamento.digito}" //ticket 71031: mesma pessoa e conta = um pagamento so
    proximoNumeroBancoMatricula = proximaFolha.matricula.contaBancariaPagamento.agencia.banco.numeroBanco
  } senao {
    proximoTipo = 'fim'
    proximoProcessamento = ''
    proximaMatricula = ''
    proximoNumeroBancoMatricula = ''
  }
  pessoaNome = removerCaracteresEspeciais(folha.matricula.pessoa.nome)
  cpf = folha.matricula.pessoa.cpf
  matriculaTipo = ''
  se(folha.matricula.tipo != nulo){
    matriculaTipo = "${folha.matricula.tipo}".replace('_', ' ') //ticket 71031: tipo (aposentado/pensionista) vai na FINALIDADE DETALHE
  }
  matriculaId = "${folha.matricula.pessoa.id}|${folha.matricula.contaBancariaPagamento.agencia.numero}|${folha.matricula.contaBancariaPagamento.numero}|${folha.matricula.contaBancariaPagamento.digito}" //ticket 71031: soma as matriculas da mesma pessoa e conta
  matriculaNumero = folha.matricula.codigoMatricula.numero
  imprimir(matriculaNumero)
  matriculaContrato = folha.matricula.codigoMatricula.contrato
  imprimir(matriculaContrato)
  matriculaSituacao = folha.matricula.$situacao.get("descricao")
  rendimentoMensal = folha.matricula.rendimentoMensal
  totalLiquido = folha.valorLiquido
  tipoProcessamento = folha.tipoProcessamento
  
  //variaveis endereço
  cep = ''
  logradouro =''
  numeroLogradouro=''
  complemento=''
  bairro =''
  municipio = ''
  estado =''
  
  enderecoPessoa = fontePessoaFisica.buscaEndereco(campos: "logradouro(tipoLogradouro(id, descricao, abreviatura), id, descricao), bairro(municipio(estado(id, uf, nome, pais), id, nome), id, nome), id, cep, numero, complemento, descricao", parametros:["pessoaFisicaId": folha.matricula.pessoa.id])
  
  percorrer(enderecoPessoa){endereco->
    logradouro = endereco.logradouro.tipoLogradouro.descricao + " " + endereco.logradouro.descricao
    numeroLogradouro = endereco.numero.expressao(~/[0-9]+/).concatenarValoresEncontrados()
    complemento = endereco.complemento
    bairro = endereco.bairro.nome
    cep = endereco?.cep?:"0000000"
    municipio = endereco.bairro.municipio.nome
    estado = endereco.bairro.municipio.estado.uf  
  }  
  
  // ----- Conta ---- // -------
  numeroConta = folha.matricula.contaBancariaPagamento.numero
  digitoConta = folha.matricula.contaBancariaPagamento.digito
  tipoConta = folha.matricula.contaBancariaPagamento.tipo
  numeroBancoMatricula = folha.matricula.contaBancariaPagamento.agencia.banco.numeroBanco
  numeroAgencia = folha.matricula.contaBancariaPagamento.agencia.numero
  digitoAgencia = folha.matricula.contaBancariaPagamento.agencia.digito
  
  tcon = ''
  se((numeroBancoMatricula != '341') && (totalLiquido >=5000.00)) {
    tcon = '41'
  }senao{
    se((numeroBancoMatricula != '341') && (totalLiquido <5000.00)){
      tcon = '03'
    }senao {
      se (tipoConta == 'POUPANCA') {
        tcon = '05'
      }senao{
        se ((tipoConta == 'CORRENTE') || (tipoConta == 'ELETRONICA')) {
          tcon = '01'
        } senao {
          se ((tipoConta == 'SALARIO') || (tipoConta == 'NSGD'))  {
            tcon = '01'
          }
        }
      }
    }
  }
  se ((numeroBancoMatriculaAnterior != '341') && (totalLiquido >= 5000.00)) {
    tconAnterior = '41'
  } senao{
    se((numeroBancoMatriculaAnterior != '341') && (totalLiquido <5000.00)) {
      tconAnterior = '03'
    }senao{
      se (tipoAnterior == 'POUPANCA') {
        tconAnterior = '05'
      } senao {
        se ((tipoAnterior == 'CORRENTE') || (tipoAnterior == 'ELETRONICA')){
          tconAnterior = '01'
        } senao {
          se ((tipoAnterior == 'SALARIO') || (tipoAnterior =='NSGD')) {
            tconAnterior = '01'
          }
        }
      }
    }
  }
  
  se ((proximoNumeroBancoMatricula != '341') && (totalLiquido >=5000.00)){
    proximoTcon = '41'
  }senao{
    se((proximoNumeroBancoMatricula != '341') && (totalLiquido <5000.00)){
      proximoTcon = '03'
    }senao{
      se (proximoTipo == 'POUPANCA') {
        proximoTcon = '05'
      }senao {
        se ((proximoTipo == 'CORRENTE')||(proximoTipo =='ELETRONICA')) {
          proximoTcon = '01'
        } senao {
          se ((proximoTipo == 'SALARIO') ||(proximoTipo == 'NSGD')) {
            proximoTcon = '01'
          }
        }
      }
    }
  }
  se (tcon != tconAnterior || tipoAnterior == 'inicio') {
    loteTipoConta++
    // Descrição do Registro “HEADER” de Lote - “1”  
    arquivo.escrever("$numeroBanco" + "0001" + "1" + "C") //CÓDIGO DO BANCO + CÓDIGO DO LOTE + TIPO DE REGISTRO + TIPO DE OPERAÇÃO 
    arquivo.escrever('30') //TIPO DE PAGAMENTO
    arquivo.escrever('01') //FORMA DE PAGAMENTO
    arquivo.escrever('031') //LAYOUT DO LOTE
    arquivo.escrever(preencherComEspacos("", 1)) //BRANCOS
    arquivo.escrever('2') //EMPRESA – INSCRIÇÃO
    arquivo.escrever(preencherZerosEsquerda("$entidade.cnpj", 14).take(14)) //INSCRIÇÃO NÚMERO
    arquivo.escrever(preencherComEspacos("", 4)) //IDENTIFICAÇÃO DO LANÇAMENTO
    arquivo.escrever(preencherComEspacos("", 16)) //BRANCOS
    arquivo.escrever(preencherZerosEsquerda("$agenciaMantenedoraConta", 5).take(5)) //AGÊNCIA
    arquivo.escrever(preencherComEspacos("", 1)) //BRANCOS
    arquivo.escrever(preencherZerosEsquerda("$numeroContaCorrente", 12).take(12)) //CONTA
    arquivo.escrever(preencherComEspacos("", 1)) //BRANCOS
    arquivo.escrever(preencherZerosEsquerda("$digitoVerificadorConta",1).take(1)) //DAC
    arquivo.escrever(preencherComEspacos("$entidade.nome", 30).take(30) + preencherComEspacos("", 30) + preencherComEspacos("", 10))  //NOME DA EMPRESA +FINALIDADE DO LOTE+HISTÓRICO DE C/C
    arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais("$entidade.endereco.logradouro.descricao"), 30).take(30)) //ENDEREÇO DA EMPRESA
    arquivo.escrever(preencherZerosEsquerda("$entidade.endereco.numero", 5).take(5)) //NÚMERO      
    arquivo.escrever(preencherComEspacos("$entidade.endereco.bairro.nome", 15).take(15)) //BAIRRO 
    arquivo.escrever(preencherComEspacos(removerCaracteresEspeciais("$entidade.endereco.logradouro.municipio.nome"), 20).take(20)) //CIDADE	
    arquivo.escrever(preencherComEspacos("$entidade.endereco.cep", 8).take(8)) //CEP
    arquivo.escrever(preencherComEspacos("$entidade.endereco.logradouro.municipio.estado.sigla", 2).take(2)) //ESTADO
    arquivo.escrever(preencherComEspacos("", 18)) //BRANCOS + OCORRÊNCIAS
    arquivo.escrever('\r')
    arquivo.novaLinha()
  }
  
  compensacao = totalLiquido > 5000 ? "018" : "700"
  numeroContrato = matriculaNumero
  
  se(!tiposGrupoTexto.contains(matriculaTipo)){
    se(tiposGrupoTexto == ''){
      tiposGrupoTexto = matriculaTipo
    } senao {
      tiposGrupoTexto = tiposGrupoTexto + ' ' + matriculaTipo
    }
  }
  se(numerosGrupoTexto == ''){
    numerosGrupoTexto = "$numeroContrato" //ticket 71031: SEU NUMERO leva so a primeira matricula do grupo (o banco nao aceita / nem +)
  }
  totalLiquidoTipoProc = totalLiquidoTipoProc + totalLiquido
  
  se (matriculaId != proximaMatricula) {
    sequencialMatGrupo = sequencialMatGrupo + m
    totalLiquidoTruncado = truncarValor(totalLiquidoTipoProc, 2)
    tipo_conta_funcionario = 0
    totalLiquidoTipoProc = Caracteres.substituir(""+totalLiquidoTruncado, ".", "")
    
    
    if((tipoConta == 'CORRENTE')||(tipoConta == 'SALARIO')|| (tipoConta == 'ELETRONICA')|| (tipoConta == 'NSGD')){
      tipo_conta_funcionario = '1'
    }else{
      if(tipoConta == 'POUPANCA'){
        tipo_conta_funcionario = '2'
      }else{
        tipo_conta_funcionario = '0'
      }
    }
    
    if (digitoConta == "null" || digitoConta == null) {
      digitoConta = ""
    }
    //inicio registro A
    sequencialMatGrupo2 = sequencialMatGrupo
    //imprimir sequencialMatGrupo2
    arquivo.escrever(preencherZerosEsquerda("$numeroBancoMatricula",3).take(3)) //CÓDIGO DO BANCO
    arquivo.escrever(preencherZerosEsquerda("$loteTipoConta", 4).take(4)) //CÓDIGO DO LOTE
    arquivo.escrever("3") //TIPO DE REGISTRO
    arquivo.escrever(preencherZerosEsquerda("$sequencialMatGrupo", 5).take(5)) //NÚMERO DO REGISTRO
    arquivo.escrever("A") //SEGMENTO
    arquivo.escrever("000")//TIPO DE MOVIMENTO
    arquivo.escrever("000")//CÂMARA
    arquivo.escrever(preencherZerosEsquerda("$numeroBancoMatricula", 3).take(3)) //BANCO FAVORECIDO
    arquivo.escrever(preencherZerosEsquerda("$numeroAgencia", 5).take(5) +' '+ preencherZerosEsquerda("$numeroConta", 12).take(12)+ ' ' +"$digitoConta") //AGÊNCIA CONTA
    arquivo.escrever(preencherComEspacos("$pessoaNome", 30).take(30)) //NOME DO FAVORECIDO
    arquivo.escrever(preencherComEspacos("$numerosGrupoTexto",20).take(20)) //SEU NÚMERO
    arquivo.escrever(preencherZerosEsquerda(dataLancamento.formatar('ddMMyyyy'), 8).take(8)) //DATA DE PAGTO
    arquivo.escrever('REA') //MOEDA – TIPO
    arquivo.escrever('00000000') //CÓDIGO ISPB
    arquivo.escrever('000000000') //ZEROS
    arquivo.escrever(preencherZerosEsquerda("$totalLiquidoTipoProc", 13).take(15)) //VALOR DO PAGTO
    arquivo.escrever(preencherComEspacos("", 15))  // NOSSO NÚMERO
    arquivo.escrever(preencherComEspacos("", 5)) //BRANCOS
    arquivo.escrever("00") //ZEROS
    //arquivo.escrever(preencherZerosEsquerda(dataLancamento.formatar('ddMMyyyy'), 8).take(8)) //DATA EFETIVA
    arquivo.escrever(preencherZerosEsquerda("0", 8).take(8)) //DATA EFETIVA
    //arquivo.escrever(preencherZerosEsquerda("$totalLiquidoTipoProc", 13).take(15)) //VALOR EFETIVO
    arquivo.escrever(preencherZerosEsquerda("0", 13).take(15)) //VALOR EFETIVO
    arquivo.escrever(preencherComEspacos("$tiposGrupoTexto", 18).take(18)) //FINALIDADE DETALHE (tipo da matricula)
    arquivo.escrever(preencherComEspacos("", 2)) //BRANCOS
    arquivo.escrever('000000') // N DO DOCUMENTO
    arquivo.escrever(preencherZerosEsquerda("$cpf",14).take(14)) //N DE INSCRIÇÃO
    arquivo.escrever(preencherComEspacos("", 2))//FINALIDADE DOC E STATUS FUNCIONÁRIO
    arquivo.escrever(preencherComEspacos("", 5)) //FINALIDADE TED
    arquivo.escrever(preencherComEspacos("", 5)) //BRANCOS
    arquivo.escrever(preencherComEspacos("0", 1)) //AVISO
    arquivo.escrever(preencherComEspacos("", 10)) //OCORRÊNCIAS
    arquivo.escrever('\r')
    arquivo.novaLinha()
    //finalizado registro A
    
    //inicando registro B
    
    //sequencialMatGrupo2 = sequencialMatGrupo2 + 1
    
    //arquivo.escrever(preencherZerosEsquerda("$numeroBancoMatricula",3).take(3) + preencherZerosEsquerda("$loteTipoConta", 4).take(4)) // Código do Banco + Lote de Serviço 
    //arquivo.escrever("3" + preencherZerosEsquerda("$sequencialMatGrupo2", 5).take(5) + "B" + preencherComEspacos("",3) + "1" ) //Código do registro + NSR + Cód. Segmento  + Uso FEBRABAN + Tipo Inscrição
    //arquivo.escrever(preencherZerosEsquerda("$cpf",14).take(14)) //Número Inscrição 
    //sequencialMatGrupo = sequencialMatGrupo2
    //numeroende = 0
    //arquivo.escrever(preencherComEspacos("${logradouro}", 30).take(30))
    //arquivo.escrever(preencherZerosEsquerda("${numeroLogradouro}", 5).take(5))
    //arquivo.escrever(preencherComEspacos("${complemento}", 15).take(15))
    //arquivo.escrever(preencherComEspacos("${bairro}", 15).take(15))    
    //arquivo.escrever(preencherComEspacos("${municipio}", 20).take(20))
    //arquivo.escrever(preencherComEspacos("${cep}", 8).take(8))
    //arquivo.escrever(preencherComEspacos("${estado}", 2).take(2))
    
    //arquivo.escrever(preencherZerosEsquerda(dataLancamento.formatar('ddMMyyyy'), 8).take(8) + preencherZerosEsquerda("",75)) //Data do Vencimento + Valor do Documento +Valor do Abatimento +Valor do Desconto +Valor da Mora+Valor da Multa 
    //arquivo.escrever(preencherComEspacos("",30)) //Código Documento Favorecido + Uso da FEBRABAN 
    //arquivo.escrever('\r')
    //arquivo.novaLinha()
    
    //finalizado registro B
    
    totalLiquidoTipoProc = 0
    numerosGrupoTexto = ''
    tiposGrupoTexto = ''
  }
  
  //se (matriculaId != proximaMatricula) {
  //  totalLiquidoGrupo = totalLiquidoGrupo + totalLiquido
  //} senao {
  //  se (tipoProcessamento != proximoProcessamento){
  //    totalLiquidoGrupo = totalLiquidoGrupo + totalLiquido
  //  }
  //}
  totalLiquidoGrupo = totalLiquidoGrupo + totalLiquido
  imprimir('Total:'+totalLiquido)
  
  se (tcon != proximoTcon || proximoTipo == "fim") {
   
    totalLiquidoGrupoTruncado = truncarValor(totalLiquidoGrupo, 2)
    
    totalLiquidoGrupo = Caracteres.substituir(""+totalLiquidoGrupoTruncado, ".", "")
    sequencialMatGrupo = sequencialMatGrupo + 2
     imprimir('Total Grupo:'+totalLiquidoGrupo)
    arquivo.escrever("341" + preencherZerosEsquerda("$loteTipoConta", 4).take(4)) //Código do Banco +Lote de Serviço 
    arquivo.escrever("5" + preencherComEspacos("", 9)) //Código do registro + Uso exclusivo FEBRABAN  
    arquivo.escrever(preencherZerosEsquerda("$sequencialMatGrupo", 6).take(6)) //Quantidade de Registros no Lote
    arquivo.escrever(preencherZerosEsquerda("$totalLiquidoGrupo", 18).take(18) + preencherZerosEsquerda ("", 13)) //Somatória dos Valores  + Somatório Qtde Moeda
    arquivo.escrever(preencherZerosEsquerda("",11) + preencherComEspacos("",165) + preencherComEspacos("",10)) //Número Aviso Débito + Uso exclusivo FEBRABAN-2 + Ocorrências
    arquivo.escrever('\r')
    arquivo.novaLinha()
    
    totalLiquidoGrupo = 0
    sequencialMatGrupo = 0
    totalLiquidoTipoProc = 0
    matriculasId = []
    
  }
  
  sequencial++
  countMatDistinct = countMatDistinct + 1
  tipoAnterior = tipoConta
  numeroBancoMatriculaAnterior = numeroBancoMatricula
  
}



// ------ Rodapé ------------------------- // ------------------------------
totalLinha = 0
totalLinha = ((sequencialMatGrupo2 + 2) + (2 * loteTipoConta))
imprimir(countMatDistinct)
imprimir(sequencialMatGrupo)
arquivo.escrever("341" + "9999" + "9" + preencherComEspacos("", 9)) //Código do Banco + Lote de Serviço + Código do registro + Uso exclusivo FEBRABAN 
arquivo.escrever(preencherZerosEsquerda("$loteTipoConta", 6)) //Quantidade de Lotes no Arquivo 
arquivo.escrever(preencherZerosEsquerda("$totalLinha", 6).take(6) + "000000" + preencherComEspacos("", 205)) //Quantidade de Registro do Arquivo + Quantidade de Contas para Conciliação  + Uso exclusivo FEBRABAN 

// Imprime linha vazia
arquivo.escrever('\r')
arquivo.novaLinha()
// ------ Gravar ------------------------- // ------------------------------
Resultado.arquivo(arquivo)	
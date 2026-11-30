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

// Arquivo
arquivo = Arquivo.novo('bamerindus_240.txt', 'txt', [encoding: 'iso-8859-1']);

//Máscara MM/yyyy
def mascaraCompetencia(competencia) {
    array = competencia.toString().split("-")
    return array[1] + "/" + array[0]
}

// Parâmetros competencia
competencia = parametros.competencia.valor

//Par?metro de matricula
contador = 0
matriculaSelecao = []
percorrer(parametros.matriculaSelecao.selecionados) {
    matriculaSelecao << item.valor
    contador++
}

se (contador == 0) {
    matriculaSelecao = nulo
}

// Parâmetro Seleção Avançada
contador = 0
selecoesSelecao = []
percorrer (parametros.selecaoAvancada.selecionados) {
    selecoesSelecao << item.valor
    contador++
}

se(contador == 0){
    selecoesSelecao = nulo
}

// Parâmetro situação matricula
contador = 0
situacaoSelecao = []
percorrer (parametros.situacaoSelecao.selecionados) {
    situacaoSelecao << item.valor
    contador++
}

se(contador == 0){
    situacaoSelecao = nulo
}

// Parâmetro tipos matricula
contador = 0
tipoMatriculaSelecao = []
percorrer (parametros.tipoMatriculaSelecao.selecionados) {
    tipoMatriculaSelecao << item.valor
    contador++
}

se(contador == 0){
    tipoMatriculaSelecao = nulo
}

// Parâmetro organograma
contador = 0
organogramaSelecao = []
percorrer (parametros.organogramaSelecao.selecionados) {
    organogramaSelecao << item.valor
    contador++
}

se(contador == 0){
    organogramaSelecao = nulo
}

// Parâmetro grupo funcional
contador = 0
grupoFuncionalSelecao = []
percorrer (parametros.grupoFuncionalSelecao.selecionados) {
    grupoFuncionalSelecao << item.valor
    contador++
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

// Parâmetro de L?quidos
liquidoInicial = 0;
liquidoInicial = parametros.liquidoInicial.valor

liquidoFinal = 0;
liquidoFinal = parametros.liquidoFinal.valor

// Parâmetro de Sal?rios
salarioInicial = 0;
salarioInicial = parametros.salarioInicial.valor

salarioFinal = 0;
salarioFinal = parametros.salarioFinal.valor

//Sequencial
sequencial = 0;
sequencial = parametros.sequencial.valor

// codigoConvenioBanco
codigoConvenioBanco = 0;
codigoConvenioBanco = parametros.codigoConvenioBanco.valor

// agenciaMantenedoraConta
agenciaMantenedoraConta = 0;
agenciaMantenedoraConta = parametros.agenciaMantenedoraConta.valor

// dataLancamento
dataLancamento = 0;
dataLancamento = parametros.dataLancamento.valor

// lote
lote = 0;
lote = parametros.lote.valor

// digitoVerificadorConta
digitoVerificadorConta = 0;
digitoVerificadorConta = parametros.digitoVerificadorConta.valor

// numeroContaCorrente
numeroContaCorrente = 0;
numeroContaCorrente = parametros.numeroContaCorrente.valor

// numeroBanco
numeroBanco = 0;
numeroBanco = parametros.numeroBanco.valor

// ----------------------------- // ------------------------------------ //

// Fontes utilizadas
dadosFolha = Dados['folha'].v2.remuneracoes
dadosEntidade = Dados['pessoal'].v2.entidade

// Variáveis
matricula = nulo
entidade = nulo
tipoAnterior = 'inicio'
matriculasId = []
loteTipoConta = 0
sequencialMatGrupo = 0
totalLiquidoGrupo = 0
countMatDistinct = 0
totalLiquidoTipoProc = 0
numeroBancoMatriculaAnterior = ''


// ---- Entidade --------------------- // -------------------

percorrer(dadosEntidade.buscaEntidade(campos: "cnpj, nome")){ item ->
    entidade = item

    arquivo.escrever("399" + "0000" + "0" + preencherComEspacos("", 9) + "2")
    arquivo.escrever(preencherZerosEsquerda("$item.cnpj", 14).take(14))
    arquivo.escrever(preencherZerosEsquerda("$codigoConvenioBanco", 6).take(6) + preencherComEspacos("", 14))
    arquivo.escrever(preencherZerosEsquerda("$agenciaMantenedoraConta", 5).take(5) + preencherComEspacos("", 1))
    arquivo.escrever(preencherZerosEsquerda("$numeroContaCorrente", 12).take(12) + "$digitoVerificadorConta".take(1)+preencherComEspacos("", 1))
    arquivo.escrever(preencherComEspacos("$item.nome", 30).take(30) + preencherComEspacos("HSBC BANK BRASIL", 30).take(30))
    arquivo.escrever(preencherComEspacos("", 10) + "1")
    arquivo.escrever(Datas.hoje().formatar('ddMMyyyyHHmmss').take(14) + "" + preencherZerosEsquerda("$sequencial", 6))
    arquivo.escrever("020" + "01600" + "CPG" + "Y2K" + preencherComEspacos("", 63))
    arquivo.escrever('\r')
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
        .e('competencia').igual(competencia.toString());

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

folhas = []
folhasOutrosBancos = []


/**
 * Busca todas as folhas com contas bancárias conforme o filtro passado, após a busca separa entre folhas do HSBC e outros bancos
 **/
dadosFolha.busca(campos:"competencia, tipoProcessamento, subTipoProcessamento, valorLiquido, matricula.id, matricula.codigoMatricula.numero, matricula.codigoMatricula.contrato, matricula.pessoa.nome, matricula.pessoa.cpf, matricula.situacao, matricula.rendimentoMensal, matricula.organograma.id, matricula.grupoFuncional.id, matricula.contaBancariaPagamento.numero, matricula.contaBancariaPagamento.tipo, matricula.contaBancariaPagamento.agencia.banco.numeroBanco, matricula.contaBancariaPagamento.agencia.numero, matricula.contaBancariaPagamento.agencia.digito", ordenacao: 'matricula.contaBancariaPagamento.tipo, matricula.pessoa.nome, matricula.codigoMatricula.numero, tipoProcessamento', parametros:[selecaoAvancada: criterioSelecaoAvancada], criterio: criterioFolha).each{item ->
    if (item.matricula.contaBancariaPagamento.agencia.banco.numeroBanco == '399') {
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
    folhasOutrosBancosSorted = folhasOutrosBancos.sort{a, b ->
        a.matricula.pessoa.nome <=> b.matricula.pessoa.nome ?:
                a.matricula.codigoMatricula.numero <=> b.matricula.codigoMatricula.numero ?:
                        a.tipoProcessamento <=> b.tipoProcessamento
    }

    folhas.addAll(folhasOutrosBancosSorted)
}


/**
 * Após toda a trativa de ordenação das folhas, inicia-se a lógica para criar o arquivo bancário
 **/
folhas.eachWithIndex{folha, i ->

    m = 1
    percorrer(matriculasId){ id ->
        se (id == folha.matricula.id) {
            m = 0
            parar()
        }
    }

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
    matriculaSituacao = folha.matricula.$situacao.get("descricao")
    rendimentoMensal = folha.matricula.rendimentoMensal
    totalLiquido = folha.valorLiquido
    tipoProcessamento = folha.tipoProcessamento

    // ----- Conta ---- // -------
    numeroConta = folha.matricula.contaBancariaPagamento.numero
    digitoConta = folha.matricula.contaBancariaPagamento.digito
    tipoConta = folha.matricula.contaBancariaPagamento.tipo
    numeroBancoMatricula = folha.matricula.contaBancariaPagamento.agencia.banco.numeroBanco
    numeroAgencia = folha.matricula.contaBancariaPagamento.agencia.numero
    digitoAgencia = folha.matricula.contaBancariaPagamento.agencia.digito

    tcon = ''

    se (numeroBancoMatricula != '399') {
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

    se (numeroBancoMatriculaAnterior != '399') {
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

    se (proximoNumeroBancoMatricula != '399') {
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

    se (tcon != tconAnterior || tipoAnterior == 'inicio') {
        loteTipoConta++

        arquivo.escrever("399" + preencherZerosEsquerda("$loteTipoConta", 4).take(4) + "1" + "C" + "30")
        arquivo.escrever(tcon + "020" + preencherComEspacos("", 1) + "2")
        arquivo.escrever(preencherZerosEsquerda("$entidade.cnpj", 14).take(14))
        arquivo.escrever(preencherZerosEsquerda("$codigoConvenioBanco", 6).take(6) + preencherComEspacos("", 14))
        arquivo.escrever(preencherZerosEsquerda("$agenciaMantenedoraConta", 5).take(5) + preencherComEspacos("", 1))
        arquivo.escrever(preencherZerosEsquerda("$numeroContaCorrente", 12).take(12))
        arquivo.escrever("$digitoVerificadorConta".take(1) + preencherComEspacos("", 1))
        arquivo.escrever(preencherComEspacos("$entidade.nome", 30).take(30) + preencherComEspacos("", 40))
        arquivo.escrever(preencherComEspacos("$entidade.endereco.logradouro.tipoLogradouro.abreviatura " + "$entidade.endereco.logradouro.descricao", 30).take(30))
        arquivo.escrever(preencherZerosEsquerda("$entidade.endereco.numero", 5).take(5))
        arquivo.escrever(preencherComEspacos("$entidade.endereco.complemento", 15).take(15))
        arquivo.escrever(preencherComEspacos("$entidade.endereco.logradouro.municipio.nome", 20).take(20))
        arquivo.escrever(preencherComEspacos("$entidade.endereco.cep", 8).take(8))
        arquivo.escrever(preencherComEspacos("$entidade.endereco.logradouro.municipio.estado.sigla", 2).take(2))
        arquivo.escrever("S" + preencherComEspacos("", 17))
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

        if (digitoConta == "null" || digitoConta == null) {
            digitoConta = ""
        }

        arquivo.escrever("399" + preencherZerosEsquerda("$loteTipoConta", 4).take(4))
        arquivo.escrever("3" + preencherZerosEsquerda("$sequencialMatGrupo", 5).take(5) + "A" + "0" + "00")
        arquivo.escrever(preencherZerosEsquerda("$compensacao", 3).take(3))
        arquivo.escrever(preencherZerosEsquerda("$numeroBancoMatricula", 3).take(3))
        arquivo.escrever(preencherZerosEsquerda("$numeroAgencia", 5).take(5) + preencherComEspacos("", 1))
        arquivo.escrever(preencherZerosEsquerda(formatarContaBancaria("$numeroConta") + "$digitoConta", 13).take(13))
        arquivo.escrever(preencherComEspacos("", 1))
        arquivo.escrever(preencherComEspacos("$pessoaNome", 30).take(30))
        arquivo.escrever(preencherComEspacos("$numeroContrato", 20).take(20))
        arquivo.escrever(preencherZerosEsquerda(dataLancamento.formatar('ddMMyyyy'), 8).take(8) + "R\$ " + preencherComEspacos("", 17))
        arquivo.escrever(preencherZerosEsquerda("$totalLiquidoTipoProc", 13).take(13) + "S" + preencherComEspacos("", 94))
        arquivo.escrever("0" + preencherComEspacos("", 10))
        arquivo.escrever('\r')
        arquivo.novaLinha()

        totalLiquidoTipoProc = 0
    }

    se (matriculaId != proximaMatricula) {
        totalLiquidoGrupo = totalLiquidoGrupo + totalLiquido
    } senao {
        se (tipoProcessamento != proximoProcessamento){
            totalLiquidoGrupo = totalLiquidoGrupo + totalLiquido
        }
    }

    se (tcon != proximoTcon || proximoTipo == "fim") {
        totalLiquidoGrupoTruncado = truncarValor(totalLiquidoGrupo, 2)

        totalLiquidoGrupo = Caracteres.substituir(""+totalLiquidoGrupoTruncado, ".", "")
        sequencialMatGrupo = sequencialMatGrupo + 2

        arquivo.escrever("399" + preencherZerosEsquerda("$loteTipoConta", 4).take(4))
        arquivo.escrever("5" + preencherComEspacos("", 9))
        arquivo.escrever(preencherZerosEsquerda("$sequencialMatGrupo", 6).take(6) + preencherComEspacos("", 3))
        arquivo.escrever(preencherZerosEsquerda("$totalLiquidoGrupo", 15).take(15) + preencherComEspacos("", 199))
        arquivo.escrever('\r')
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

arquivo.escrever("399" + "9999" + "9" + preencherComEspacos("", 9))
arquivo.escrever(preencherZerosEsquerda("$loteTipoConta", 6))
arquivo.escrever(preencherZerosEsquerda("$totalLinha", 6).take(6) + preencherComEspacos("", 211))

// Imprime linha vazia
arquivo.escrever('\r')
arquivo.novaLinha()

// ------ Gravar ------------------------- // ------------------------------
Resultado.arquivo(arquivo)
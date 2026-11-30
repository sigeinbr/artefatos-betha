fonteMatriculas = Dados.pessoal.v2.matriculas
fontePeriodoAquisitivo = Dados.folha.v1.periodoAquisitivo

filtroMatriculas = "situacao != 'DEMITIDO' and tipo = 'FUNCIONARIO'"

// dry-run: só imprime o payload que seria enviado. Só virar true depois de revisar a saída.
EXECUTAR = true

GAP_LIMITE_MESES = 6
LOTE_MAXIMO = 1 // SL não aceita mais que isso por chamada
TOKEN_INTEGRACAO = Variavel.TOKEN_FOLHA // ajuste pro nome real da Variavel cadastrada no sistema
URL_PERIODO_FERIAS = "https://pessoal.betha.cloud/service-layer/v1/api/periodo-aquisitivo-ferias"

dadosMatriculas = fonteMatriculas.busca(
    criterio: filtroMatriculas,
    campos: "id, tipo, dataInicioContrato, situacao, inicioVigencia, codigoMatricula(numero), pessoa(id, nome, cpf), funcionario.configuracaoFerias.id"
)

inconsistencias = []
operacoesPeriodoAquisitivo = []
exclusoesPeriodoAquisitivo = []

enviarLotePost = { lista ->
    payload = JSON.escrever(lista)
    resposta = Http.servico(URL_PERIODO_FERIAS)
        .chaveIntegracao(TOKEN_INTEGRACAO)
        .POST(payload, Http.JSON)
    imprimir resposta.json()
}

enviarLoteDelete = { lista ->
    payload = JSON.escrever(lista)
    resposta = Http.servico(URL_PERIODO_FERIAS)
        .chaveIntegracao(TOKEN_INTEGRACAO)
        .DELETE(payload, Http.JSON)
    imprimir resposta.json()
}

// acumula uma operação de correção de GAP e já dispara o lote assim que chega em LOTE_MAXIMO
// (evita acumular os 3 mil itens até o fim e só então mandar - script tem limite de tempo)
adicionarOperacao = { op ->
    operacoesPeriodoAquisitivo << op

    if (EXECUTAR && operacoesPeriodoAquisitivo.size() >= LOTE_MAXIMO) {
        enviarLotePost(operacoesPeriodoAquisitivo)
        operacoesPeriodoAquisitivo = []
    }
}

// marca um período pra exclusão (sem repetir id já marcado) e já dispara o lote em LOTE_MAXIMO
marcarExclusao = { p ->
    jaMarcado = false
    k = 0
    while (k < exclusoesPeriodoAquisitivo.size()) {
        if (exclusoesPeriodoAquisitivo[k].idGerado == p.id) {
            jaMarcado = true
        }
        k = k + 1
    }

    if (!jaMarcado) {
        exclusoesPeriodoAquisitivo << [
            "idIntegracao": p.id.toString(),
            "idGerado"    : p.id,
            "conteudo"    : ["id": p.id]
        ]

        if (EXECUTAR && exclusoesPeriodoAquisitivo.size() >= LOTE_MAXIMO) {
            enviarLoteDelete(exclusoesPeriodoAquisitivo)
            exclusoesPeriodoAquisitivo = []
        }
    }
}

percorrer (dadosMatriculas) { m ->

    montaLinha = { p, tipo, idRelacionado ->
        idPeriodo = nulo
        situacaoPeriodo = nulo
        dataInicioPeriodo = nulo
        dataFinalPeriodo = nulo
        if (p != nulo) {
            idPeriodo = p.id
            situacaoPeriodo = p.situacao
            dataInicioPeriodo = p.dataInicial
            dataFinalPeriodo = p.dataFinal
        }

        [
            "tipo"                 : tipo,
            "idPeriodoAquisitivo"  : idPeriodo,
            "idPeriodoRelacionado" : idRelacionado,
            "idMatricula"          : m.id,
            "nome"                 : m.pessoa.nome,
            "cpf"                  : m.pessoa.cpf,
            "dataInicioContrato"   : m.dataInicioContrato,
            "situacao"             : situacaoPeriodo,
            "dataInicio"           : dataInicioPeriodo,
            "dataFinal"            : dataFinalPeriodo
        ]
    }

    dadosPeriodoAquisitivo = fontePeriodoAquisitivo.buscaPeriodoAquisitivo(
        campos: "id, situacao, dataInicial, dataFinal, competenciaFechamentoProvisao, faltas, diasAdquiridos, cancelados, suspensos, saldo, pagou1TercoIntegral, diasAnuladosRescisao, faltasBrutasPerAnt",
        parametros: ["matriculaId": m.id]
    )

    if (dadosPeriodoAquisitivo == nulo || dadosPeriodoAquisitivo.size() == 0) {
        inconsistencias << montaLinha(nulo, "SEM_PERIODO_AQUISITIVO", nulo)
        continuar()
    }

    // 1) ordena por dataInicial (selection sort que reconstrói listas com <<,
    //    já que a lista retornada por buscaPeriodoAquisitivo() não aceita lista[i] = valor)
    origem = dadosPeriodoAquisitivo
    periodos = []
    while (origem.size() > 0) {
        idxMenor = 0
        i = 1
        while (i < origem.size()) {
            if (origem[i].dataInicial < origem[idxMenor].dataInicial) {
                idxMenor = i
            }
            i = i + 1
        }

        periodos << origem[idxMenor]

        restante = []
        i = 0
        while (i < origem.size()) {
            if (i != idxMenor) {
                restante << origem[i]
            }
            i = i + 1
        }
        origem = restante
    }

    n = periodos.size()

    // 2) primeiro período deve começar igual ao início do contrato
    //    gap pequeno -> estende o primeiro período pra trás até a data de admissão
    //    gap grande -> cria um período novo cobrindo exatamente o intervalo faltante
    //    (mesmo critério usado no item 4 pra GAP entre períodos consecutivos)
    primeiro = periodos[0]
    if (primeiro.dataInicial != m.dataInicioContrato) {
        inconsistencias << montaLinha(primeiro, "INICIO_DIVERGENTE", nulo)

        gapMesesInicio = Datas.diferencaMeses(m.dataInicioContrato, primeiro.dataInicial)

        if (gapMesesInicio <= GAP_LIMITE_MESES) {
            // estende o primeiro período pra trás até a data de admissão
            adicionarOperacao([
                "idIntegracao": primeiro.id.toString(),
                "idGerado"    : primeiro.id,
                "conteudo"    : [
                    "id"                          : primeiro.id,
                    "configuracaoFerias"          : ["id": m.funcionario.configuracaoFerias.id],
                    "matricula"                   : ["id": m.id],
                    "situacao"                    : primeiro.situacao,
                    "dataInicial"                 : m.dataInicioContrato,
                    "dataFinal"                   : primeiro.dataFinal,
                    "competenciaFechamentoProvisao": primeiro.competenciaFechamentoProvisao,
                    "faltas"                       : primeiro.faltas,
                    "diasAdquiridos"               : primeiro.diasAdquiridos,
                    "cancelados"                   : primeiro.cancelados,
                    "suspensos"                    : primeiro.suspensos,
                    "saldo"                        : primeiro.saldo,
                    "pagou1TercoIntegral"          : primeiro.pagou1TercoIntegral,
                    "diasAnuladosRescisao"         : primeiro.diasAnuladosRescisao,
                    "faltasBrutasPerAnt"           : primeiro.faltasBrutasPerAnt
                ]
            ])
        } else {
            // cria um período novo cobrindo do início do contrato até 1 dia antes do primeiro período existente
            novoFim = Datas.formatar(Datas.removeDias(primeiro.dataInicial, 1), "yyyy-MM-dd")

            adicionarOperacao([
                "idIntegracao": primeiro.id.toString() + "-INICIO",
                "idGerado"    : 0,
                "conteudo"    : [
                    "id"                          : 0,
                    "configuracaoFerias"          : ["id": m.funcionario.configuracaoFerias.id],
                    "matricula"                   : ["id": m.id],
                    "situacao"                    : "QUITADO",
                    "dataInicial"                 : m.dataInicioContrato,
                    "dataFinal"                   : novoFim,
                    "competenciaFechamentoProvisao": nulo,
                    "faltas"                       : 0,
                    "diasAdquiridos"               : 0,
                    "cancelados"                   : 0,
                    "suspensos"                    : 0,
                    "saldo"                        : 0,
                    "pagou1TercoIntegral"          : true,
                    "diasAnuladosRescisao"         : 0,
                    "faltasBrutasPerAnt"           : 0
                ]
            ])
        }
    }

    // 3) duplicados: mesma dataInicial e/ou mesma dataFinal em qualquer par
    //    duplicado PARCIAL (só uma das datas igual) -> só reporta, sem correção definida ainda
    //    duplicado EXATO (as duas datas iguais) -> reporta e manda os DOIS pra exclusão
    //    (a SL decide na hora quem aceita - já vimos período "gerado via sistema" ser rejeitado
    //    independente de qual dos dois era escolhido, então não vale a pena tentar adivinhar)
    i = 0
    while (i < n) {
        j = i + 1
        while (j < n) {
            a = periodos[i]
            b = periodos[j]
            dataInicialIgual = a.dataInicial == b.dataInicial
            dataFinalIgual = a.dataFinal != nulo && a.dataFinal == b.dataFinal

            if (dataInicialIgual || dataFinalIgual) {
                inconsistencias << montaLinha(a, "DUPLICADO", b.id)
                inconsistencias << montaLinha(b, "DUPLICADO", a.id)

                if (dataInicialIgual && dataFinalIgual) {
                    marcarExclusao(a)
                    marcarExclusao(b)
                }
            }
            j = j + 1
        }
        i = i + 1
    }

    // 4) sobreposição (reporta + corrige recuando o dataFinal do atual) e
    //    gap (reporta + gera operação de correção) entre períodos consecutivos
    i = 0
    while (i < n - 1) {
        atual = periodos[i]
        proximo = periodos[i + 1]

        if (atual.dataFinal != nulo && proximo.dataInicial != nulo) {
            esperado = Datas.adicionaDias(atual.dataFinal, 1)

            if (proximo.dataInicial < esperado) {
                inconsistencias << montaLinha(atual, "SOBREPOSTO", proximo.id)
                inconsistencias << montaLinha(proximo, "SOBREPOSTO", atual.id)

                // migração deixou dataFinal igual (ou depois) do dataInicial do próximo período;
                // o correto é o dataFinal terminar 1 dia antes do próximo começar - só o
                // dataFinal do atual é ajustado, dataInicial de ambos os períodos não muda
                dataFinalCorrigidaSobreposto = Datas.removeDias(proximo.dataInicial, 1)

                if (dataFinalCorrigidaSobreposto >= atual.dataInicial) {
                    adicionarOperacao([
                        "idIntegracao": atual.id.toString(),
                        "idGerado"    : atual.id,
                        "conteudo"    : [
                            "id"                          : atual.id,
                            "configuracaoFerias"          : ["id": m.funcionario.configuracaoFerias.id],
                            "matricula"                   : ["id": m.id],
                            "situacao"                    : atual.situacao,
                            "dataInicial"                 : atual.dataInicial,
                            "dataFinal"                   : Datas.formatar(dataFinalCorrigidaSobreposto, "yyyy-MM-dd"),
                            "competenciaFechamentoProvisao": atual.competenciaFechamentoProvisao,
                            "faltas"                       : atual.faltas,
                            "diasAdquiridos"               : atual.diasAdquiridos,
                            "cancelados"                   : atual.cancelados,
                            "suspensos"                    : atual.suspensos,
                            "saldo"                        : atual.saldo,
                            "pagou1TercoIntegral"          : atual.pagou1TercoIntegral,
                            "diasAnuladosRescisao"         : atual.diasAnuladosRescisao,
                            "faltasBrutasPerAnt"           : atual.faltasBrutasPerAnt
                        ]
                    ])
                } else {
                    imprimir "AVISO: sobreposição não corrigida automaticamente (dataFinal calculada ficaria antes da dataInicial) - id " + atual.id
                }
            } else if (proximo.dataInicial > esperado) {
                inconsistencias << montaLinha(atual, "GAP", proximo.id)
                inconsistencias << montaLinha(proximo, "GAP", atual.id)

                gapMeses = Datas.diferencaMeses(atual.dataFinal, proximo.dataInicial)

                if (gapMeses <= GAP_LIMITE_MESES) {
                    // estende o período anterior até 1 dia antes do próximo
                    novaDataFinal = Datas.formatar(Datas.removeDias(proximo.dataInicial, 1), "yyyy-MM-dd")

                    adicionarOperacao([
                        "idIntegracao": atual.id.toString(),
                        "idGerado"    : atual.id,
                        "conteudo"    : [
                            "id"                          : atual.id,
                            "configuracaoFerias"          : ["id": m.funcionario.configuracaoFerias.id],
                            "matricula"                   : ["id": m.id],
                            "situacao"                    : atual.situacao,
                            "dataInicial"                 : atual.dataInicial,
                            "dataFinal"                   : novaDataFinal,
                            "competenciaFechamentoProvisao": atual.competenciaFechamentoProvisao,
                            "faltas"                       : atual.faltas,
                            "diasAdquiridos"               : atual.diasAdquiridos,
                            "cancelados"                   : atual.cancelados,
                            "suspensos"                    : atual.suspensos,
                            "saldo"                        : atual.saldo,
                            "pagou1TercoIntegral"          : atual.pagou1TercoIntegral,
                            "diasAnuladosRescisao"         : atual.diasAnuladosRescisao,
                            "faltasBrutasPerAnt"           : atual.faltasBrutasPerAnt
                        ]
                    ])
                } else {
                    // cria um período novo cobrindo exatamente o gap
                    novoInicio = Datas.formatar(Datas.adicionaDias(atual.dataFinal, 1), "yyyy-MM-dd")
                    novoFim = Datas.formatar(Datas.removeDias(proximo.dataInicial, 1), "yyyy-MM-dd")

                    adicionarOperacao([
                        "idIntegracao": atual.id.toString(),
                        "idGerado"    : 0,
                        "conteudo"    : [
                            "id"                          : 0,
                            "configuracaoFerias"          : ["id": m.funcionario.configuracaoFerias.id],
                            "matricula"                   : ["id": m.id],
                            "situacao"                    : "QUITADO",
                            "dataInicial"                 : novoInicio,
                            "dataFinal"                   : novoFim,
                            "competenciaFechamentoProvisao": nulo,
                            "faltas"                       : 0,
                            "diasAdquiridos"               : 0,
                            "cancelados"                   : 0,
                            "suspensos"                    : 0,
                            "saldo"                        : 0,
                            "pagou1TercoIntegral"          : true,
                            "diasAnuladosRescisao"         : 0,
                            "faltasBrutasPerAnt"           : 0
                        ]
                    ])
                }
            }
        }

        i = i + 1
    }

}

// agrupa por tipo (sem depender de groupBy/iteração de mapa - só o que já validamos: percorrer + if/else)
duplicados = []
sobrepostos = []
gaps = []
iniciosDivergentes = []
semPeriodo = []

percorrer (inconsistencias) { inc ->
    if (inc.tipo == "DUPLICADO") {
        duplicados << inc
    } else if (inc.tipo == "SOBREPOSTO") {
        sobrepostos << inc
    } else if (inc.tipo == "GAP") {
        gaps << inc
    } else if (inc.tipo == "INICIO_DIVERGENTE") {
        iniciosDivergentes << inc
    } else if (inc.tipo == "SEM_PERIODO_AQUISITIVO") {
        semPeriodo << inc
    }
}

imprimir "===== Resumo por tipo ====="
imprimir "DUPLICADO: " + duplicados.size()
imprimir "SOBREPOSTO: " + sobrepostos.size()
imprimir "GAP: " + gaps.size()
imprimir "INICIO_DIVERGENTE: " + iniciosDivergentes.size()
imprimir "SEM_PERIODO_AQUISITIVO: " + semPeriodo.size()
imprimir "Total: " + inconsistencias.size()

// ordena inconsistencias por tipo (selection sort reconstruindo listas com <<,
// mesmo padrão usado pra ordenar periodos - assim o print já sai agrupado por tipo)
origemOrdenacao = inconsistencias
inconsistenciasOrdenadas = []
while (origemOrdenacao.size() > 0) {
    idxMenor = 0
    i = 1
    while (i < origemOrdenacao.size()) {
        if (origemOrdenacao[i].tipo < origemOrdenacao[idxMenor].tipo) {
            idxMenor = i
        }
        i = i + 1
    }

    inconsistenciasOrdenadas << origemOrdenacao[idxMenor]

    restanteOrdenacao = []
    i = 0
    while (i < origemOrdenacao.size()) {
        if (i != idxMenor) {
            restanteOrdenacao << origemOrdenacao[i]
        }
        i = i + 1
    }
    origemOrdenacao = restanteOrdenacao
}

imprimir "===== Detalhe (ordenado por tipo) ====="
tipoAnterior = nulo
percorrer (inconsistenciasOrdenadas) { inc ->
    if (inc.tipo != tipoAnterior) {
        imprimir "----- " + inc.tipo + " -----"
        tipoAnterior = inc.tipo
    }
    imprimir inc
}

// o que sobrou (menos de LOTE_MAXIMO) já que o resto foi enviado incrementalmente durante o loop
imprimir "Operacoes de correcao de GAP pendentes no ultimo lote: " + operacoesPeriodoAquisitivo.size()
imprimir "Exclusoes de DUPLICADO exato pendentes no ultimo lote: " + exclusoesPeriodoAquisitivo.size()

if (operacoesPeriodoAquisitivo.size() > 0 && EXECUTAR) {
    enviarLotePost(operacoesPeriodoAquisitivo)
}

if (exclusoesPeriodoAquisitivo.size() > 0 && EXECUTAR) {
    enviarLoteDelete(exclusoesPeriodoAquisitivo)
}
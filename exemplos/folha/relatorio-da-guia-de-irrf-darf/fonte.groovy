UtilParam = importar("utilitario_parametro")

//Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
        TotalIRRF        : Esquema.numero,
        editDataApuracao : Esquema.data,
        editCodigoReceita: Esquema.caracter,
        cnpjEntidade     : Esquema.caracter,
        telefone         : Esquema.caracter,
        editNumeroRef    : Esquema.caracter,
        dataVencimento   : Esquema.caracter,
        editValorMulta   : Esquema.numero,
        editValorEncargos: Esquema.numero,
        competenciaFiltro: Esquema.caracter,
        ultimoDiaMes     : Esquema.caracter,
]
// -------------------------- Inicializar váriveis --------------------------

ultimoDiaMes = ''
TotalIRRF = 0

// -------------------------- Parâmetro de Matrículas -----------------------

contadorMatricula = 0
percorrer(parametros.matriculaSelecao.selecionados) {
    contadorMatricula++
}
se(contadorMatricula > 0) {
    matriculaSelecao = ("" + parametros.matriculaSelecao.selecionados).substituir("[", "").substituir("]", "")
}senao {
    matriculaSelecao = nulo
}

// -------------------------- Parâmetro Seleção Avançada ----------------------

contador = 0
percorrer(parametros.selecaoAvancada.selecionados) {
    contador++
}
se(contador > 0) {
    selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
    filtroSelecaoAvancada = "id in ($selecaoId)"
} senao {
    filtroSelecaoAvancada = ''
}


// -------------------------- Parâmetro Competência --------------------------
competenciaParam = parametros.competencia.valor
competenciaFiltro = UtilParam.retornaInicioFimMes(competenciaParam)
competencia1 = competenciaFiltro.inicio.formatar("yyyy-MM")

// -------------------------- Parâmetro de Processamentos ---------------------

processamentosSelecao = []
percorrer(parametros.processamentos.selecionados) {
    processamentosSelecao << item.valor
}

// -------------------------- Parâmetro de Sub-Processamentos -----------------

subTipoProcessamentoSelecao = []
percorrer(parametros.subTipoProcessamento.selecionados) {
    subTipoProcessamentoSelecao << item.valor
}

// -------------------------- Parâmetros editáveis ----------------------------

editCodigoReceita = parametros.editCodigoReceita.valor
editNumeroRef = parametros.editNumeroRef.valor
editValorMulta = parametros.editValorMulta.valor
editValorEncargos = parametros.editValorEncargos.valor


// -------------------------- Fontes de Dados Utilizadas ----------------------

fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes
dadosMatricula = Dados.pessoal.v2.matriculas
dadosEntidade = Dados.pessoal.v2.entidade

imprimir "1"
imprimir competencia1

// --------------------------- Critério Folha --------------------------------
criterioDadosFolha = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
        .e('competencia').igual(competencia1)
        .e('tipoProcessamento').contidoEm(processamentosSelecao)
        .e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao);

//Percorrer das fontes utilizadas
// -------------------------- Dados Folha -----------------------------------
percorrer(dadosFolha.busca(campos: "id, competencia, tipoProcessamento, subTipoProcessamento, matricula.pessoa.nome, matricula.codigoMatricula.numero", criterio: criterioDadosFolha, parametros: [selecaoAvancada: filtroSelecaoAvancada])) { folhas ->

    competencia = folhas.competencia
    tipoProcessamento = folhas.tipoProcessamento
    subTipoProcessamento = folhas.subTipoProcessamento
    nome = folhas.matricula.pessoa.nome
    codigoMatricula = folhas.matricula.codigoMatricula.numero

  	imprimir "2"
  
// Definir data de Apuração

    ultimoDiaMes = competenciaFiltro.fim

// Definir data vencimento
    dataNova = Datas.adicionaMeses(Datas.data(competenciaFiltro.inicio.ano, competenciaFiltro.inicio.mes, 20), 1)

    Calendar cal = Calendar.getInstance();
    cal.setTime(dataNova);

    int dayOfTheWeek = cal.get(Calendar.DAY_OF_WEEK);

    if (dayOfTheWeek == Calendar.SUNDAY) {
        dataVencimento = Datas.removeDias(dataNova, 2)
        imprimir "Vencimento18: " + dataVencimento.formatar("dd/MM/yyyy")
    } else {
        if (dayOfTheWeek == Calendar.SATURDAY) {
            dataVencimento = Datas.removeDias(dataNova, 1)
            imprimir "Vencimento19: " + dataVencimento.formatar("dd/MM/yyyy")
        } else {
            dataVencimento = dataNova
            imprimir "Vencimento20: " + dataVencimento.formatar("dd/MM/yyyy")
        }
    }
  
// --------------------- Percorrer de Base IRRF das Folhas ------------------
//valorIRRF = 0
    percorrer(dadosFolha.buscaEventosDaFolha(campos: "valorCalculado", parametros: [idFolha: folhas.id], criterio: "configuracao.classificacao in ('IRRF','IRRF13SAL','IRRFFERIASRESC')")) { valor_irrf ->
        //valorIRRF += valor_irrf.valorCalculado

        imprimir "IRRF: " + valor_irrf.valorCalculado
        TotalIRRF = TotalIRRF + valor_irrf.valorCalculado
    }
}

// --------------------- Percorrer Dados entidade  --------------------------

percorrer(dadosEntidade.buscaEntidade(campos: "cnpj, telefone.telefonePrincipal")) { ent ->
    cnpjEntidade = ent.cnpj
    telefone = ent.telefone.telefonePrincipal != "" ? ent.telefone.telefonePrincipal : ''
}



se(TotalIRRF > 0) {
    fonte.inserirLinha(
            TotalIRRF: TotalIRRF,
            editCodigoReceita: editCodigoReceita,
            editNumeroRef: editNumeroRef,
            dataVencimento: dataVencimento.formatar("dd/MM/yyyy"),
            editValorMulta: editValorMulta,
            editValorEncargos: editValorEncargos,
            cnpjEntidade: cnpjEntidade,
            telefone: telefone,
            competenciaFiltro: competenciaFiltro.inicio.formatar("MM/yyyy"),
            ultimoDiaMes: ultimoDiaMes.formatar("dd/MM/yyyy")
    )
}

//Retorno dos dados
retornar fonte
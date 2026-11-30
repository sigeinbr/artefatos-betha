UtilParam = importar("utilitario_parametro")

esquema = [
        nomeMatricula            : Esquema.caracter,
        contratoMatricula        : Esquema.caracter,
        codigoMatricula          : Esquema.caracter,
        salarioContratual        : Esquema.numero,
        campo1                   : Esquema.caracter,
        campo2                   : Esquema.caracter,
        campo3                   : Esquema.caracter,
        campo4                   : Esquema.caracter,
        campo5                   : Esquema.caracter,
        campo6                   : Esquema.caracter,
        quebra                   : Esquema.caracter,
        ordemQuebra              : Esquema.caracter,
        imprimirSalarioContratual: Esquema.caracter,
        competencia              : Esquema.caracter,
        descricaoQuebra          : Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula;

contador = 0
filtroSelecaoAvancada = ''
percorrer(parametros.selecaoAvancadaMatricula.selecionados) {
    contador++
}

se(contador > 0) {
    selecaoId = ("" + parametros.selecaoAvancadaMatricula.selecionados).substituir("[", "").substituir("]", "");
    filtroSelecaoAvancada = "id in ($selecaoId)"
} senao {
    filtroSelecaoAvancada = ''
}

imprimirSalarioContratual = (parametros.imprimirSalarioContratual.selecionado).toString()

quebra = parametros.quebra.selecionado != null ? (parametros.quebra.selecionado).toString() : ''
ordemQuebra = parametros.ordemQuebra.selecionado != null ? (parametros.ordemQuebra.selecionado).toString() : ''

competenciaParam = parametros.competencia.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam)
fimCompetencia = competencia.fim

//Variaveis globais
descricaoQuebra = ''
parametroQuebra = ''

ordemMatriculaHistorico = (ordemQuebra ? ordemQuebra : ' codigoMatricula.numero') + " asc"

if (quebra == 'GRUPO_FUNCIONAL') {
    ordemMatriculaHistorico = "grupoFuncional.id asc," + ordemMatriculaHistorico
} else if (quebra == 'ESTRUTURA_ORGANIZACIONAL') {
    ordemMatriculaHistorico = "organograma.descricao asc," + ordemMatriculaHistorico
} else if (quebra == 'SECRETARIA') {
    ordemMatriculaHistorico = "organograma.descricao asc," + ordemMatriculaHistorico
}

demitidos = parametros.demitidos.selecionado
situacao = ['DEMITIDO', 'INATIVO', 'CESSADO']

if (demitidos.toString() == 'nao') {
    criterioMatricula = Criterio.onde('situacao').naoContidoEm(situacao)
} else {
    criterioMatricula = ''
}

ordemFinal = []

def camposHistoricoMatricula = "grupoFuncional(descricao, id), organograma(descricao, id), pessoa(nome), codigoMatricula(numero, contrato), rendimentoMensal, situacao";
for (historicoMatricula in fonteHistoricoMatricula.buscaHistoricoMatricula(criterio: criterioMatricula, parametros: ["selecaoAvancada": filtroSelecaoAvancada, "inicioVigencia": formatarInicioVigencia()], ordenacao: ordemMatriculaHistorico, campos: camposHistoricoMatricula)) {

    if (quebra == 'GRUPO_FUNCIONAL') {
        parametroQuebra = historicoMatricula.grupoFuncional.descricao
        descricaoQuebra = historicoMatricula.grupoFuncional.descricao
    } else if (quebra == 'ESTRUTURA_ORGANIZACIONAL') {
        parametroQuebra = historicoMatricula.organograma.descricao
        descricaoQuebra = historicoMatricula.organograma.descricao
    } else if (quebra == 'SECRETARIA') {
        parametroQuebra = UtilParam.getDescricaoOrganograma(historicoMatricula.organograma.id, true, 0).secretariaDescricao
        descricaoQuebra = parametroQuebra
        if (!descricaoQuebra) {
            continue
        }
    } else {
        parametroQuebra = "SEM_QUEBRA"
    }
    ordemFinal << [
            descricaoQuebra  : descricaoQuebra,
            ordemQuebra      : ordemQuebra,
            parametroQuebra  : parametroQuebra,
            nomeMatricula    : historicoMatricula.pessoa.nome,
            codigoMatricula  : historicoMatricula.codigoMatricula.numero,
            contratoMatricula: historicoMatricula.codigoMatricula.contrato,
            salarioContratual: historicoMatricula.rendimentoMensal,
    ]
}

def sorted = []
if (ordemQuebra.equals("pessoa.nome")) {
    sorted = ordemFinal.sort { o1, o2 -> o1.descricaoQuebra <=> o2.descricaoQuebra ?: o1.nomeMatricula <=> o2.nomeMatricula }
} else {
    sorted = ordemFinal.sort { o1, o2 -> o1.descricaoQuebra <=> o2.descricaoQuebra ?: o1.codigoMatricula <=> o2.codigoMatricula ?: o1.contratoMatricula <=> o2.contratoMatricula }
}

sorted.each { item ->
    fonte.inserirLinha(
            nomeMatricula: item.nomeMatricula,
            codigoMatricula: item.codigoMatricula,
            contratoMatricula: item.contratoMatricula,
            salarioContratual: item.salarioContratual,
            campo1: parametros.campo1.valor != null ? (parametros.campo1.valor).toString() : '',
            campo2: parametros.campo2.valor != null ? (parametros.campo2.valor).toString() : '',
            campo3: parametros.campo3.valor != null ? (parametros.campo3.valor).toString() : '',
            campo4: parametros.campo4.valor != null ? (parametros.campo4.valor).toString() : '',
            campo5: parametros.campo5.valor != null ? (parametros.campo5.valor).toString() : '',
            campo6: parametros.campo6.valor != null ? (parametros.campo6.valor).toString() : '',
            quebra: item.parametroQuebra,
            ordemQuebra: (item.ordemQuebra) ? (item.ordemQuebra) : '',
            descricaoQuebra: item.descricaoQuebra,
            imprimirSalarioContratual: imprimirSalarioContratual,
            competencia: fimCompetencia.formatar('MM/yyyy')
    )
}

def formatarInicioVigencia() {
    DATA = fimCompetencia.formatar('yyyy-MM-dd')
    T = "T"
    HORA = "23:59:59"

    return DATA + T + HORA
}

return fonte
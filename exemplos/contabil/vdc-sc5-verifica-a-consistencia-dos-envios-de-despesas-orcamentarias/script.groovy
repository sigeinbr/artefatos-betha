def script = importar "vdc.script";
def utilitarios = importar "utilitarios_contabil_cloud";
def utilitarios_esfinge = importar "ctb.utilitarios.esfinge";
def params = script.resolver(parametros)
params.put('dataInicial',Datas.data(parametros.dataFinal.valor.ano(),parametros.dataFinal.valor.mes(),1))
def formDataInicial = params.dataInicial.formatar('yyyy-MM-dd')
def formDataFinal = params.dataFinal//.formatar('yyyy/MM/dd')
def inconsistencias = [];

def validarAlteracõesOrcamentarias = {

    def fCreditosOrcamentarios = Dados.contabilidade.v1.creditosOrcamentarios.busca(
        campos: "id, exercicio(ano), despesa(numero, id, entidade(id, nome)), valor, tipo, via, situacao, dataSancao, finalidade, motivo",
        criterio: "exercicio.ano = $params.exercicio and despesa.entidade.id = $params.entidadeId"
    ).collect{it}
    def lCreditosId = fCreditosOrcamentarios.collect{it.id}
    // println "lCreditosId: $lCreditosId"

    def fPropostaOrcamentariaAgrupada = []
    for(pag in lCreditosId.collate(300)){
        def fPropostaOrcamentaria = Dados.contabilidade.v1.creditoPropostaOrcamentaria.busca(
            // criterio: "creditoOrcamentario.id in (${pag.join(',')})",
            criterio: "creditoOrcamentario.id in (${pag.join(',')}) and propostaOrcamentaria.dataSancao >= $formDataInicial and propostaOrcamentaria.dataSancao <= $formDataFinal",
            campos: "propostaOrcamentaria(titulo, id, subtitulo, situacao, dataEnvioLegislativo, dataSancao, dataConclusao, atoAbertura(numero, tipo(classificacao), dataSancao)), creditoOrcamentario(via, tipo, motivo, finalidade, situacao, valor)"
        ).collect{it}
        fPropostaOrcamentariaAgrupada += fPropostaOrcamentaria
    }

    def lPropostas = fPropostaOrcamentariaAgrupada.propostaOrcamentaria.id.toSet()

    def filtroControleTce = "nomeArquivo = 'ALTERACAO_ORCAMENTARIA_DESPESA' and " 
    filtroControleTce    += "nomeTce = 'e-Sfinge_TCE-SC' and "
    filtroControleTce    += "tipoDado = 'PROPOSTA_ORCAMENTARIA' and "
    filtroControleTce    += "status = 'SUCESSO' and "
    filtroControleTce    += "operacao = 'INCLUIR' and "
    filtroControleTce    += "cancelado = false"
    //filtroControleTce    += "entidade.id = $params.entidadeId"
  
    def fControleTce = Dados.contabilidade.v1.controleTce.busca(
        campos: "id, nomeTce, idDado, idGrupo, tipoDado, nomeArquivo, codigoTce, operacao, status, cancelado, sistema, dadosEnvio, dataHoraEnvio",
        criterio: filtroControleTce
    )
    .collect{it}
    .findAll{it.dataHoraEnvio.ano() >= params.exercicio-1}
    def lPropostasEnviadasTce = fControleTce.collect{it.idDado.toInteger()}.toSet()

    for(proposta in fPropostaOrcamentariaAgrupada){
        if(!lPropostasEnviadasTce.contains(proposta.propostaOrcamentaria.id.toString().toInteger())){
            inconsistencias << [ descricao: "Alteração Orçamentária da despesa",
                valor: "${proposta.propostaOrcamentaria.atoAbertura.tipo.classificacao} - ${proposta.propostaOrcamentaria.atoAbertura.numero}/${proposta.propostaOrcamentaria.atoAbertura.dataSancao.ano()}",
                detalhes: [
                    "Valor": Numeros.arredonda(proposta.creditoOrcamentario.valor, 2),
                    "Data": proposta.propostaOrcamentaria.dataSancao.format('dd/MM/yyyy')
                ]
            ]
        }
    }
}


def validarUtilitariosDadosTce = {
    mapaOrigem = utilitarios_esfinge.getDados(params);
    for (itemDados in mapaOrigem.sort{ a, b -> a.key.layout <=> b.key.layout }) {
        if(itemDados.value.status == 'PENDENTE'){
            inconsistencias << [ 
                descricao: itemDados.value.layout,
                valor: itemDados.value.numero,
                detalhes: [
                    "Valor": Numeros.arredonda(itemDados.value.valor, 2),
                    "Data": itemDados.value.dataReg.format('dd/MM/yyyy')
                ]
            ]
            
        }
    }
}


def validarDespesaLoa = {
    imprimir "Entrei na função"
    def LOA = Dados.contabilidade.v1.loa.busca(criterio: "exercicio.ano = $params.exercicio",campos: "id",primeiro: true)
    imprimir "LOA : ${LOA}"
  	def filtroControleTce  = "nomeTce = 'e-Sfinge_TCE-SC' and "
  		filtroControleTce += "nomeArquivo = 'LEI_ORCAMENTARIA' and "
  		filtroControleTce += "cancelado = false and "
  		filtroControleTce += "status = 'SUCESSO'"
    def lControleTce = Dados.contabilidade.v1.controleTce.busca(
        campos: "idDado, nomeArquivo, codigoTce,cancelado,status",
        criterio: filtroControleTce
    ).collect{ it.idDado.toInteger() }.toSet()
    imprimir "lControleTce : ${lControleTce}"
    if(!lControleTce.contains(LOA.id.toString().toInteger())){
        inconsistencias << [ 
            descricao: "Lei Orçamentária Anual",
            valor: "Lei Orçamentária Anual não enviada ao e-Sfinge",
            detalhes: [
                "Exercício": params.exercicio,
                "Data": Datas.data(params.exercicio,1,1).format('dd/MM/yyyy')
            ]
        ]
    }
}

validarUtilitariosDadosTce()
validarAlteracõesOrcamentarias()
if(params.dataFinal.subTexto(5,2) == '01'){
    validarDespesaLoa()
}

script.anexar([titulo: "Verifica a consistência dos envios do orçamento e da execução orçamentária",
               validacao: "Foram encontrados despesa orçamentarias que não foram enviados para o e-Sfinge online.",
               correcao: "Enviar os cadastros pendentes ao e-Sfinge. Pode-se acompanhar os envios pendentes pelo relatório 'Extrato da despesa do e-Sfinge Online'.",
               nomeCampoDescricao: "Tipo do documento",
               nomeCampoValor: "Documento",
               inconsistencias: inconsistencias])


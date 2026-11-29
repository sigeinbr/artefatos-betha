def limit = 300 // limit para consumo no collate
def utils = importar("utilitarios_contabil_cloud");
siaficIdentificacao = utils.siaficIdentificacao()

def objReport = {
    return [
        'ordenacao' : '',
        'idRegistoOrigem' : 0,
        'tipo' : " - ",
        'numero' : " - ",
        'empenho' : " - ",
        'sequencial' : 9999999 ,
        'credor' : " - ",
        'dataPagamento' : Datas.data(1800,1,1),
        'dataUtilizacao' : Datas.data(1800,1,1),
        'dataPrestacao' : Datas.data(1800,1,1),
        'valorPagamento' : 0.00,
        'valorPrestacao' : 0.00,
        'valorDevolvido' : 0.00,
        'saldo' : 0.00 
    ]
}

def resolver = { param -> 
    stringToInteger = { p -> return Integer.valueOf(String.valueOf(p))} 
    dataFormat = { date -> 
        return [
            ano : date.ano(),
            mes : date.mes(),
            dia : date.dia(),
            data: date,
            dataFormatada : date.format('yyyy-MM-dd')
        ]
    }
    dataIntervalo = { dtIni,dtFim -> 
        def interval = []
        if(stringToInteger(dtIni.ano()) == stringToInteger(dtFim.ano())){
            interval.add(
                dataIni : dtIni.formatar('yyyy-MM-dd'),
                dataFim : dtFim.formatar('yyyy-MM-dd')
            )
        }else{  
            for(ano in stringToInteger(dtIni.ano())..stringToInteger(dtFim.ano())){
                if(ano == Integer.valueOf(String.valueOf(dtIni.ano()))){
                    interval.add(
                        dataIni : dtIni.formatar('yyyy-MM-dd'),
                        dataFim : Datas.data(ano,12,31).formatar('yyyy-MM-dd')
                    )
                }else if(ano == Integer.valueOf(String.valueOf(dtFim.ano()))){
                    interval.add(
                        dataIni : Datas.data(ano,1,1).formatar('yyyy-MM-dd'),
                        dataFim : dtFim.formatar('yyyy-MM-dd')
                    )
                }else{
                    interval.add(
                        dataIni : Datas.data(ano,1,1).formatar('yyyy-MM-dd'),
                        dataFim : Datas.data(ano,12,31).formatar('yyyy-MM-dd')
                    )
                }
            }
        }
        return interval
    }

    params = {
        param.put('consolidado',param.consolidado.valor == "S" ? true : false)
        param.put('entidade', (!param.consolidado && param.entidade.valor) ? param.entidade.valor.dividir(/,/) : [])
        param.put('visao',[
          "PAGAR" : param.visao.valor == "PAGTO" ? true : false,
          "PRESTAR_CONTAS" : param.visao.valor == "PT_CONTAS" ? true : false
        ])
        param.put('tipo',[
            "TODOS" : [
                isValido : param.tipo.valor == "T" ? true : false,
                filtro : ['ADIANTAMENTO','DIARIA','CONVENIO']
            ],
            "ADIANTAMENTO" : [
                isValido : param.tipo.valor == "A" ? true : false,
                filtro : ['ADIANTAMENTO']
            ],
            "DIARIA" : [
                isValido : param.tipo.valor == "D" ? true : false,
                filtro : ['DIARIA']
            ],
            "CONVENIO" : [
                isValido : param.tipo.valor == "C" ? true : false,
                filtro : ['CONVENIO']
            ]
        ])
        if(!param.dtIniPagto.valor) {
            param.put('dtIniPagto',false) 
        }else{
            param.put('dtIniPagto',dataFormat(param.dtIniPagto.valor))
        }
        if(!param.dtFimPagto.valor) {
            param.put('dtFimPagto',false) 
        }else{
            param.put('dtFimPagto',dataFormat(param.dtFimPagto.valor))
        }
        if(!param.utilizacaoAte.valor) {
            param.put('utilizacaoAte',false) 
        }else{
            param.put('utilizacaoAte',dataFormat(param.utilizacaoAte.valor))
        }
        if(!param.prestacaoAte.valor) {
            param.put('prestacaoAte',false) 
        }else{
            param.put('prestacaoAte',dataFormat(param.prestacaoAte.valor))
        }
        param.put('credor',!param.credor.valor ? [] : param.credor.valor.dividir(/,/))
        param.put('tipoConvenio', !param.tipoConvenio.valor ? [] : param.tipoConvenio.valor.dividir(/,/))
        param.put('convenioRepassado',!param.convenioRepassado.valor ? [] : param.convenioRepassado.valor.dividir(/,/))
        param.put('destinoDiaria', !param.destinoDiaria.valor ? [] : param.destinoDiaria.valor.dividir(/,/))
        param.put('numeroDiaria', !param.numeroDiaria.valor ? [] : param.numeroDiaria.valor.dividir(/,/))
        param.put('numeroEmpenho', !param.numeroEmpenho.valor ? [] : param.numeroEmpenho.valor.dividir(/,/))
        param.put('assinatura',param?.assinatura?.valor?:null)
        param.put('isCredor' , !param.credor.isEmpty())
        param.put('isTipoConvenio' , !param.tipoConvenio.isEmpty())
        param.put('isConvenio' , !param.convenioRepassado.isEmpty())
        param.put('isDestinoDiaria' , !param.destinoDiaria.isEmpty())
        param.put('isDiaria' , !param.numeroDiaria.isEmpty())
        param.put('isEmpenho' , !param.numeroEmpenho.isEmpty())
        param.put('isConsolidado', param.consolidado)
        param.put('rangeExercicios', Dados.contabilidade.v1.parametrosOrcamentarios.busca(
            campos : "exercicio.ano",
            criterio:"exercicio.ano <= $param.exercicio and (configNaturezaDespesa.id is not null or configNaturezaReceita.id is not null or configOrganograma.id is not null or configRecurso.id is not null or configFuncional.id is not null)",
            ordenacao: "exercicio.ano asc"
        ).collect{it.exercicio.ano})
        if(param.dtIniPagto && param.dtFimPagto){
            param.put('intervaloData' , dataIntervalo(param.dtIniPagto.data,param.dtFimPagto.data))
            param.put('isIntervaloData', true)
        }else if(!param.dtIniPagto && param.dtFimPagto){
            param.put('intervaloData' , dataIntervalo(Datas.data(param.rangeExercicios[0],1,1),param.dtFimPagto.data))
            param.put('isIntervaloData', true)
        }else{
            param.put('isIntervaloData', false)
        }

        param.put('typeEnum',[
            'DIARIA' : 'Diária',
            'CONVENIO' : 'Convênio repassado',
            'ADIANTAMENTO' : 'Adiantamento'
        ])
        param.put('sort', [
            "adiantamento" : '1_ADIANTAMENTO',
            "diaria" : '2_DIARIA',
            "convenio" : '3_CONVENIO',
        ])
        // trabalhando com os argumentos combinados
        if((parametros.isConvenio || parametros.isTipoConvenio) && 
           (parametros.isDiaria || parametros.isDestinoDiaria)){ // quando tivermos mais de um tipo especifico não trouxemos nada
            param.tipo.TODOS['isValido'] = false
            param.tipo.ADIANTAMENTO['isValido'] = false
            param.tipo.CONVENIO['isValido'] = false
            param.tipo.DIARIA['isValido'] = false
        }
        if(param.tipo.TODOS.isValido){
            if(param.isConvenio || param.isTipoConvenio){
                param.tipo.TODOS['isValido'] = false
                param.tipo.CONVENIO['isValido'] = true
            }
            if(param.isDiaria || param.isDestinoDiaria){
                param.tipo.TODOS['isValido'] = false
                param.tipo.DIARIA['isValido'] = true
            }
        }
        return param
    }
    return params 
}

/*
* fonte dinamica
*/

def esquema = [
    ordenacao : Esquema.caracter,
    idRegistoOrigem : Esquema.inteiro,
    tipo : Esquema.caracter,
    numero : Esquema.caracter,
    empenho : Esquema.caracter,
    sequencial : Esquema.caracter,
    credor : Esquema.caracter,
    dataPagamento : Esquema.data,
    dataUtilizacao : Esquema.caracter,
    dataPrestacao : Esquema.caracter,
    valorPagamento : Esquema.numero,
    valorPrestacao : Esquema.numero,
    valorDevolvido : Esquema.numero,
    saldo : Esquema.numero,
    processo : Esquema.caracter,
    listaAssinaturas: Esquema.objeto([nome: Esquema.caracter,
                                    cpf: Esquema.caracter,
                                    funcao: Esquema.caracter,
                                    complemento: Esquema.caracter]),
  	siaficIdentificacao: Esquema.caracter,
]

def fonte = Dados.dinamico.v2.novo(esquema)
def newMapReport = [:]
resolver(parametros).params()
imprimir "${JSON.escrever(parametros)}"
def param_assinatura = [
    codigoAssinatura: parametros.assinatura , 
    entidade: (parametros.isConsolidado || (!parametros.isConsolidado && parametros.entidade )) ? contextoExecucao.idEntidade : parametros.entidade
]
def listaAssinaturas = utils.geraAssinatura(param_assinatura)

/*
* validações
*/
if(!parametros.isConsolidado && parametros.entidade.isEmpty()){
    suspender("\n[ERRO] - Quando consolidado igual a 'Não',\n se torna necessário a seleção de uma entidade!")
}
if(parametros.dtIniPagto && !parametros.dtFimPagto){
    suspender("\n[ERRO] - É necessário preencher o argumento \n'data pagamento fim' quanto o argumento \n'data pagamento inicio' estiver preenchido !")
}

// suspender(' >> DEPURAÇÃO << ')
/*
* Convênios (encontrando os ids dos convênios que possuem o tipo de convênio (classificação)). 
* Não temos esse filtro na arvore de convênios, por isso tivemos que preveamente pegar as informações
*/
def listConvenioPessadosId = []
// TODO : DEFINIR UMA LISTA/MAPA DE CONVENIOS CONTENDO OS CONVENTES DO CONVENIO EM QUESTÃO
if(parametros.tipo.TODOS.isValido || parametros.tipo.CONVENIO.isValido){
    //TODO : se filtrar por credor, temos que filtar por convenente aqui, visto que não temos o filtro dentro da fonte de pagamentos de empenhos
    //TODO : e os aditivos de convenio como ficam ? O argumento é só número do convenio repassado.. teremos que ver se existem aditivos para aqueles convenios ? 
    def filterConv = parametros.isConsolidado ? "convenio.entidade.id is not null" : "convenio.entidade.id in (${parametros.entidade.join(',')})"
    filterConv += parametros.isConvenio ? " and id in (${parametros.convenioRepassado.join(',')})" : ""
    if(parametros.isTipoConvenio){
        listConvenioPessadosId = Dados.convenio.v1.conveniosRepassados.busca(
            campos: "convenio(id),tipoRepasse.classificacao", 
            criterio : filterConv
        ).findAll{
            parametros.tipoConvenio.contains(it.tipoRepasse.classificacao)
        }.collect{it.convenio.id}
    }else{
        listConvenioPessadosId = Dados.convenio.v1.conveniosRepassados.busca(
            campos: "convenio(id),tipoRepasse.classificacao", 
            criterio : filterConv
        ).collect{it.convenio.id}
    }
}

imprimir "Convênios : ${listConvenioPessadosId}"

/*
* Diária (somente quando o número da diaria ou o destino de diária estiver preenchido temos que vir aqui)
* TODO : Falar com o allan sobre validações, se eu preencher o numero da diaria, mais selecionar adiantamento, devo buscar mesmo assim as diarias ?
*/
def listDiariasId = []
if((parametros.tipo.TODOS.isValido || parametros.tipo.DIARIA.isValido) && 
    (parametros.isDiaria || parametros.isDestinoDiaria)){
    for(newCriterio in (parametros.isIntervaloData ? parametros.intervaloData : parametros.rangeExercicios)){
        def listDiaria = []
        def filterDiaria = parametros.isIntervaloData ? "data >= ${newCriterio.dataIni} and data <= ${newCriterio.dataFim}" : "exercicio.ano = ${newCriterio}"
        filterDiaria += parametros.isDiaria ? " and numeroCadastro.numero in (${parametros.numeroDiaria.join(',')})" : ""
        filterDiaria += !parametros.isConsolidado ? " and entidade.id in (${parametros.entidade.join(',')})" : ""
        // imprimir "${filterDiaria}"
        def fonteDiaria = Dados.contabilidade.v1.diarias.busca(
           campos : "id,data,exercicio.ano,entidade.id,numeroCadastro.numero",
           criterio : filterDiaria)
        for(it in fonteDiaria){
            listDiaria.add(it.id)
        }

        def listDiariaDestinoId = []
        if(parametros.isDestinoDiaria && !listDiaria.isEmpty()){ // caso tenha o filtro por destino de diária ele vai entrar aqui e filtar ainda mais nossa lista.
            for(paginaDiara in listDiaria.collate(limit)){
                def filterDestino = "municipioDestino.id in (${parametros.destinoDiaria.join(',')})"
                filterDestino += " and diaria.id in (${paginaDiara.join(',')})"
                // imprimir "Filtro Destino Diária : ${filterDestino}"
                def fonteDestinoDiaria = Dados.contabilidade.v1.destinosDiarias.busca(
                campos : "diaria.id",
                criterio : filterDestino)
                for(ftDestino in fonteDestinoDiaria){
                    listDiariaDestinoId.add(ftDestino.diaria.id)
                }
            }
            listDiaria = listDiariaDestinoId;
        }
        listDiariasId += listDiaria // incrementando a lista principal.
    }
}

imprimir "Lista de Diária Filtro : ${listDiariasId}"

/*
* pagamentos de empenhos
*/
for(identificador in (parametros.tipo.TODOS.isValido ? parametros.tipo.TODOS.filtro :
                     parametros.tipo.ADIANTAMENTO.isValido ? parametros.tipo.ADIANTAMENTO.filtro : 
                     parametros.tipo.DIARIA.isValido ? parametros.tipo.DIARIA.filtro : 
                     parametros.tipo.CONVENIO.isValido ? parametros.tipo.CONVENIO.filtro : [])){
    def listRegistrosId = ['NAO_APLICA']
    if(parametros.tipo.DIARIA.filtro.contains(identificador) && !listDiariasId.isEmpty()){
        listRegistrosId = listDiariasId 
        parametros.put('isFiltroAddDiaria',true)
    }
    if(parametros.tipo.CONVENIO.filtro.contains(identificador)){
        if(!listConvenioPessadosId.isEmpty()){
            listRegistrosId = listConvenioPessadosId
            parametros.put('isFiltroAddConvenio',true)
        }else{
            continue ; // se não tiver na lista de convênios não tem que buscar nada, os ids foram carregados anteriormente.
        }
    }
    for(filterAdd in listRegistrosId.collate(limit)){
        // imprimir " >> " + filterAdd
        // imprimir " ++ " + filterAdd.join(',')

        def isListaRegistro = (filterAdd.join(',') == 'NAO_APLICA') ? false : true ;
        
        def filterFtPagamento = "empenho.identificador = '${identificador}'"
        filterFtPagamento += !parametros.isConsolidado ? " and entidade.id in (${parametros.entidade.join(',')})" : ""
        filterFtPagamento += parametros.isEmpenho ? " and empenho.numeroCadastro.numero in (${parametros.numeroEmpenho.join(',')})" : ""

        if(parametros.tipo.DIARIA.filtro.contains(identificador)){
            if(isListaRegistro){
                filterFtPagamento += " and empenho.diaria.id in (${filterAdd.join(',')})"
            }
            filterFtPagamento += parametros.isCredor ? " and empenho.credor.id in (${parametros.credor.join(',')})" : ""
        }else if(parametros.tipo.CONVENIO.filtro.contains(identificador)){
            if(isListaRegistro){
                filterFtPagamento += " and empenho.convenio.convenioId in (${filterAdd.join(',')})"
            }
            filterFtPagamento += parametros.isCredor ? " and empenho.credor.id in (${parametros.credor.join(',')})" : ""
        }else{
            filterFtPagamento += parametros.isCredor ? " and empenho.credor.id in (${parametros.credor.join(',')})" : ""
        }
        // TODO: A consulta da data ou ano fica por ultimo, todos os outros filtros devem ser feitos anteriormente a esse loop, os filtros estaticos que não vão mudar.
        for(newCriterio in (parametros.isIntervaloData ? parametros.intervaloData : parametros.rangeExercicios)){
            def camposPG = "exercicio(ano), entidade(id, nome),baixa(numeroDocumento, valor), valorTotalPagamento, data,empenho.exercicio(ano)," 
            camposPG += "empenho(numeroCadastro(numero), data, especificacao, id, identificador, tipo, valor, marcadores, estadoCadastro(estado), recursoVinculo(recurso(id, numero, descricao)), natureza(numero, descricao, id), credor(nome, id, tipo, credorFisica(pessoaFisica(rg, cpf)), credorJuridica(pessoaJuridica(cnpj)))),"  //adiantamento
            camposPG += "empenho(convenio(aditivo(id, aditivoId, numeroAditivo, tipoAditivo), id, convenioId, numeroConvenio, tipo)),"  //convênio
            camposPG += "empenho(diaria(exercicio(ano),numeroCadastro(numero), credor(id, nome,tipo, credorFisica(pessoaFisica(rg, cpf)), credorJuridica(pessoaJuridica(cnpj))), id, data, valor))"  //diária
          
            def fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos.busca(
                campos: camposPG,
                criterio: filterFtPagamento.concat(parametros.isIntervaloData ? " and data >= ${newCriterio.dataIni} and data <= ${newCriterio.dataFim}" : " and exercicio.ano = ${newCriterio}")
            )
            // imprimir "Filter Pagamento : ${filterFtPagamento.concat(parametros.isIntervaloData ? " and data >= ${newCriterio.dataIni} and data <= ${newCriterio.dataFim}" : " and exercicio.ano = ${newCriterio}")}"
            for(itPG in fontePagamentosEmpenhos){  
                // imprimir "Dados Fonte Pagamento : ${JSON.escrever(itPG)}"
                // def newObjReport = objReport()
                def key = [idPagamento : itPG.id ]
                if(!newMapReport[key]){
                    newMapReport[key] = objReport()
                }
              	
              	
              
                if(parametros.tipo.ADIANTAMENTO.filtro.contains(identificador)){
                    newMapReport[key].put('ordenacao',parametros.sort.adiantamento)
                    newMapReport[key].put('idRegistroOrigem',itPG.empenho.id) // para adiantamento o id será o do próprio empenho
                    newMapReport[key].put('tipo',parametros.typeEnum.ADIANTAMENTO)
                    newMapReport[key].put('credor',itPG.empenho.credor.nome.toUpperCase().concat(" (${utils.formatacoesUtilitarias((itPG.empenho.credor.tipo == 'FISICA' ? "CPF" : "CNPJ"),itPG?.empenho?.credor?.credorFisica?.pessoaFisica?.cpf?:itPG.empenho.credor.credorJuridica.pessoaJuridica.cnpj)})"))
                    
                }else if(parametros.tipo.CONVENIO.filtro.contains(identificador)){
                    imprimir "Convênio (empenho) : ${itPG}"
                    newMapReport[key].put('ordenacao',parametros.sort.convenio)
                    newMapReport[key].put('idRegistroOrigem',itPG.empenho.convenio.convenioId)
                    newMapReport[key].put('tipo',parametros.typeEnum.CONVENIO)
                    newMapReport[key].put('numero',itPG.empenho.convenio.numeroConvenio)
                    newMapReport[key].put('credor',itPG.empenho.credor.nome.toUpperCase().concat(" (${utils.formatacoesUtilitarias((itPG.empenho.credor.tipo == 'FISICA' ? "CPF" : "CNPJ"),itPG?.empenho?.credor?.credorFisica?.pessoaFisica?.cpf?:itPG.empenho.credor.credorJuridica.pessoaJuridica.cnpj)})"))

                }else if(parametros.tipo.DIARIA.filtro.contains(identificador)){
                    newMapReport[key].put('ordenacao',parametros.sort.diaria)
                    newMapReport[key].put('idRegistroOrigem',itPG.empenho.diaria.id)
                    newMapReport[key].put('tipo',parametros.typeEnum.DIARIA)
                    newMapReport[key].put('numero',"${itPG.empenho.diaria.numeroCadastro.numero}/${itPG.empenho.diaria.exercicio.ano}")
                    newMapReport[key].put('credor',itPG.empenho.diaria.credor.nome.toUpperCase().concat(" (${utils.formatacoesUtilitarias((itPG.empenho.diaria.credor.tipo == 'FISICA' ? "CPF" : "CNPJ"),itPG?.empenho?.diaria?.credor?.credorFisica?.pessoaFisica?.cpf?:itPG.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj)})"))
                }else{
                    imprimir "Linha com Problema!! -- ${JSON.escrever(itPG)}"
                }
                // dados que não mudam indiferente do identificador
                newMapReport[key].put('empenho',"${itPG.empenho.numeroCadastro.numero}/${itPG.empenho.exercicio.ano}")
                newMapReport[key].put('dataPagamento',itPG.data)
                newMapReport[key].put('valorPagamento',itPG.baixa.valor) // TODO : Verificar se é o valor da baixa, ou outro valor como 'valorTotalPagamento'
                // 'sequencial' : " - " // TODO : Falta implementar 
                // 'dataUtilizacao' : Datas.data(1800,1,1) // TODO : Falta implementar 
                // 'dataPrestacao' : Datas.data(1800,1,1) // TODO : Falta implementar 
                // break;
            }
        }
    }

    // TODO : Temos o tipo do convênio para quando não existir filtro de número do convêio
    // TODO : O parâmetros exercicio serve para buscar os pagamentos de exercicio menor ou igual ao informado, precisamos de um ano de corte.. e este será o ano de implantação. >= 2020 <= 2021 por exemplo.
    // TODO : 
    // TODO : 

}


/*
* anulação de pagamentos de empenhos (adiantamento, diaria e convênio)
*/
for(page in newMapReport.keySet().idPagamento.collate(limit)){
    def camposAnl = "valorAnulacaoBaixa, valorTotalRetencao, numeroCadastro(numero), pagamento(id), anulacao(id, data, valor,motivo)"
    def filterAnl = "pagamento.id in (${page.join(',')})"
    // imprimir "Filtro Anl : ${filterAnl}"
    def ftAnl = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(
        campos: camposAnl, 
        criterio: filterAnl
    )
    for(anl in ftAnl){
        // imprimir "${JSON.escrever(anl)}"
        key = [idPagamento : anl.pagamento.id]
        if(newMapReport[key]){
            if(anl.anulacao.motivo.expressao(~/^Devolução do pagamento do empenho \(.*/).encontrouPadrao()){
                newMapReport[key].put('valorDevolvido' , newMapReport[key].valorDevolvido + anl.valorAnulacaoBaixa)
            }else{
                newMapReport[key].put('valorPagamento' , newMapReport[key].valorPagamento - anl.valorAnulacaoBaixa)
            }
        }else{imprimir "Anulação de um pagamento que não está dentro do map : ${JSON.escrever(anl)}"}
    }
}


/*
* prestação de contas de diarias (prestacaoContasAdiantamentosDiarias.lista)
*/
def newMapPrestacao = newMapReport.findAll{
    it.value.tipo == parametros.typeEnum.DIARIA && 
    it.value.ordenacao == parametros.sort.diaria
}.clone()
// def diariaXpagamento = newMapPrestacao.collectEntries{k,v -> [(v.idRegistroOrigem) : k.idPagamento]}
// diariaXpagamento[ptContas.adiantamentoDiaria.pagamento.empenho.diaria.id]

for(it in newMapPrestacao.keySet().idPagamento.collate(limit)){
    def filterPT = "tipo = 'DIARIA' and pagamento.id in (${it.join(',')})"
    def ftAdiantamentoDiaria = Dados.contabilidade.v1.adiantamentoDiaria.lista(
        campos: "numeroCadastro(numero), id, dataUtilizacaoAte, dataPrestacaoAte, tipo, pagamento(id, data)",
        criterio: filterPT
    )
    // imprimir "Filtro Diária (adiantamentoDiaria) : ${filterPT}"
    for(ptContas in ftAdiantamentoDiaria){
        // imprimir JSON.escrever(ptContas)
        key = [idPagamento : ptContas.pagamento.id]
        if(newMapReport[key]){
            newMapReport[key].put('sequencial', ptContas.numeroCadastro.numero)
            newMapReport[key].put('dataUtilizacao', ptContas.dataUtilizacaoAte)
            newMapReport[key].put('dataPrestacao', ptContas.dataPrestacaoAte)
        }else{imprimir "Fonte diária (adiantamentoDiaria) não está dentro do map : ${JSON.escrever(ptContas)}"}
    }
}

def prestacoesId = []
for(it in newMapPrestacao.values().idRegistroOrigem.collate(limit)){
    def filterPT = "adiantamentoDiaria.tipo = 'DIARIA' and adiantamentoDiaria.diaria.id in (${it.join(',')})"
    def ftPrestacaoContas = Dados.contabilidade.v1.prestacaoContasAdiantamentosDiarias.lista(
        campos: "adiantamentoDiaria(pagamento(id), id, tipo, dataPrestacaoAte, dataUtilizacaoAte), dataPrestacao, valor, id,adiantamentoDiaria.pagamento.empenho.diaria.id,adiantamentoDiaria.pagamento.id,numeroCadastro.numero",
        criterio: filterPT
    )
    // imprimir "Filtro PT Diária : ${filterPT}"
    for(ptContas in ftPrestacaoContas){
        prestacoesId.add(ptContas.id)
        key = [idPagamento : ptContas.adiantamentoDiaria.pagamento.id]
        if(newMapReport[key]){
            newMapReport[key].put('valorPrestacao',newMapReport[key].valorPrestacao + ptContas.valor)
        }else{imprimir "Prestação de contas de diária não está dentro do map : ${JSON.escrever(ptContas)}"}
    }
}

/*
* anulação de prestação de contas de diarias (anulacoesPrestacoesContasAdiantamentosDiarias.lista)
*/
for(filterAdd in prestacoesId.collate(limit)){
    def ftAnlPrestacaoContas = Dados.contabilidade.v1.anulacoesPrestacoesContasAdiantamentosDiarias.lista(
        campos: "anulacao(valor), prestacaoContas(adiantamentoDiaria(pagamento(id)))",
        criterio: "prestacaoContas.id in (${filterAdd.join(',')})"
    )
    for(it in ftAnlPrestacaoContas){
        key = [idPagamento : it.prestacaoContas.adiantamentoDiaria.pagamento.id]
        if(newMapReport[key]){
            newMapReport[key].put('valorPrestacao',newMapReport[key].valorPrestacao - it.anulacao.valor)
        }else{imprimir "Anulação prestação de contas de diária não está dentro do map : ${JSON.escrever(it)}"}
    }
}

/*
* prestação de contas de adiantamento (prestacaoContasAdiantamentosDiarias.lista)
*/
newMapPrestacao = newMapReport.findAll{
    it.value.tipo == parametros.typeEnum.ADIANTAMENTO && 
    it.value.ordenacao == parametros.sort.adiantamento
}.clone()

for(it in newMapPrestacao.keySet().idPagamento.collate(limit)){
    def filterPT = "tipo = 'ADIANTAMENTO' and pagamento.id in (${it.join(',')})"
    def ftAdiantamentoDiaria = Dados.contabilidade.v1.adiantamentoDiaria.lista(
        campos: "numeroCadastro(numero), id, dataUtilizacaoAte, dataPrestacaoAte, tipo, pagamento(id, data)",
        criterio: filterPT
    )
    // imprimir "Filtro Adiantamento (adiantamentoDiaria) : ${filterPT}"
    for(ptContas in ftAdiantamentoDiaria){
        // imprimir JSON.escrever(ptContas)
        key = [idPagamento : ptContas.pagamento.id]
        if(newMapReport[key]){
            newMapReport[key].put('sequencial', ptContas.numeroCadastro.numero)
            newMapReport[key].put('dataUtilizacao', ptContas.dataUtilizacaoAte)
            newMapReport[key].put('dataPrestacao', ptContas.dataPrestacaoAte)
        }else{imprimir "Fonte adiantamento (adiantamentoDiaria) não está dentro do map : ${JSON.escrever(ptContas)}"}
    }
}
prestacoesId = []
for(it in newMapPrestacao.values().idRegistroOrigem.collate(limit)){
    def filterPT = "adiantamentoDiaria.tipo = 'ADIANTAMENTO' and adiantamentoDiaria.pagamento.empenho.id in (${it.join(',')})"
    def ftPrestacaoContas = Dados.contabilidade.v1.prestacaoContasAdiantamentosDiarias.lista(
        campos: "adiantamentoDiaria(pagamento(id), id, tipo, dataPrestacaoAte, dataUtilizacaoAte), dataPrestacao, valor, id,adiantamentoDiaria.pagamento.empenho.id,adiantamentoDiaria.pagamento.id,numeroCadastro.numero",
        criterio: filterPT
    )
    // imprimir "Filtro PT Adiantamento : ${filterPT}"
    for(ptContas in ftPrestacaoContas){
        prestacoesId.add(ptContas.id)
        key = [idPagamento : ptContas.adiantamentoDiaria.pagamento.id]
        if(newMapReport[key]){
            newMapReport[key].put('valorPrestacao',newMapReport[key].valorPrestacao + ptContas.valor)
        }else{imprimir "Prestação de contas de adiantamento não está dentro do map : ${JSON.escrever(ptContas)}"}
    }
}

/*
* anulação de prestação de contas de adiantamentos (anulacoesPrestacoesContasAdiantamentosDiarias.lista)
*/
for(filterAdd in prestacoesId.collate(limit)){
    def ftAnlPrestacaoContas = Dados.contabilidade.v1.anulacoesPrestacoesContasAdiantamentosDiarias.lista(
        campos: "anulacao(valor), prestacaoContas(adiantamentoDiaria(pagamento(id)))",
        criterio: "prestacaoContas.id in (${filterAdd.join(',')})"
    )
    for(it in ftAnlPrestacaoContas){
        key = [idPagamento : it.prestacaoContas.adiantamentoDiaria.pagamento.id]
        if(newMapReport[key]){
            newMapReport[key].put('valorPrestacao',newMapReport[key].valorPrestacao - it.anulacao.valor)
        }else{imprimir "Anulação prestação de contas de adiantamento não está dentro do map : ${JSON.escrever(it)}"}
    }
}



/*
* prestação de contas de convênios
*/
newMapPrestacao = newMapReport.findAll{
    it.value.tipo == parametros.typeEnum.CONVENIO && 
    it.value.ordenacao == parametros.sort.convenio
}.clone()

imprimir newMapPrestacao

for(it in newMapPrestacao.keySet().idPagamento.collate(limit)){
    imprimir "Criterio Prestação Convênios : pagamentoConvenioRepassado.idPagamentoContabil in (${it.join(',')})"
    def ftPrestacaoContasConv =  Dados.convenio.v1.conveniosRepassadoPrestacaoContas.busca(
        campos: "id, valorPrestacao, dataPrestacao, pagamentoConvenioRepassado(idPagamentoContabil, valorPrestacoes, valor, convenioRepassado(id, convenio(id)))",
        criterio : "pagamentoConvenioRepassado.idPagamentoContabil in (${it.join(',')}) and situacao = 'APROVADA'"
    )
    for(ptContasConv in ftPrestacaoContasConv){
        key = [idPagamento : ptContasConv.pagamentoConvenioRepassado.idPagamentoContabil]
        newMapReport[key].put('valorPrestacao', newMapReport[key].valorPrestacao + ptContasConv.valorPrestacao)
        imprimir "Prestação Contas Convênio : ${JSON.escrever(ptContasConv)}"    
    }
}

/*
PEGANDO NUMERO DOS DO PROCESSSO
*/

fontePagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;

dadosPagamentosVinculosLiquidacoes = fontePagamentosVinculosLiquidacoes.busca(campos: "pagamento(id), liquidacao(empenho(camposAdicionais(padrao(ano_processo_desp, processo_desp))), camposAdicionais(padrao(ano_processo_desp, processo_desp)))")

percorrer (dadosPagamentosVinculosLiquidacoes) { itemLQProcesso ->
  
  key = [idPagamento : itemLQProcesso.pagamento.id]
  
  itemLQanoProcesso = itemLQProcesso.liquidacao.camposAdicionais.padrao.ano_processo_desp
  itemLQanoProcesso = itemLQanoProcesso ? itemLQanoProcesso : itemLQProcesso.liquidacao.empenho.camposAdicionais.padrao.ano_processo_desp
  
  itemLQnumeroProcesso = itemLQProcesso.liquidacao.camposAdicionais.padrao.processo_desp
  itemLQnumeroProcesso = itemLQnumeroProcesso ? itemLQnumeroProcesso : itemLQProcesso.liquidacao.empenho.camposAdicionais.padrao.processo_desp
  
  if(itemLQanoProcesso && itemLQnumeroProcesso && newMapReport[key]){
  	//imprimir "processo: " + itemLQanoProcesso + "/" + itemLQnumeroProcesso
    
    newMapReport[key].put('processo',itemLQnumeroProcesso + "/" + itemLQanoProcesso)
  }
  
  if(newMapReport[key]){
  	  imprimir newMapReport[key]
  }
}


/*
* gerando dados para o relatório
*/
// criando o saldo
for(it in newMapReport){
    newMapReport[it.key].put('saldo' , (newMapReport[it.key].valorPagamento - (newMapReport[it.key].valorPrestacao + newMapReport[it.key].valorDevolvido))) 
}

// filtrando por data de utilização ou data de prestação
if(parametros.prestacaoAte && parametros.utilizacaoAte){
    newMapReport = newMapReport.findAll{
        it.value.tipo == parametros.typeEnum.convenio ||
        ((it.value.dataUtilizacao.ano() != 1800 && it.value.dataUtilizacao <= parametros.utilizacaoAte.data) &&
         (it.value.dataPrestacao.ano() != 1800 && it.value.dataPrestacao <= parametros.prestacaoAte.data))
    }
}else if(parametros.prestacaoAte){
    newMapReport = newMapReport.findAll{
        it.value.tipo == parametros.typeEnum.convenio ||
        (it.value.dataPrestacao.ano() != 1800 && it.value.dataPrestacao <= parametros.prestacaoAte.data) 
    }
}else if(parametros.utilizacaoAte){
    newMapReport = newMapReport.findAll{
        it.value.tipo == parametros.typeEnum.convenio ||
        (it.value.dataUtilizacao.ano() != 1800 && it.value.dataUtilizacao <= parametros.utilizacaoAte.data) 
    }
}else{}

if(parametros.visao.PRESTAR_CONTAS){ //
    newMapReport = newMapReport.findAll{
        it.value.saldo != 0.00
    }
}


// alimentando a fonte dinamica
for(it in newMapReport.values().sort{a,b ->
   a.ordenacao <=> b.ordenacao ?: 
   b.dataPagamento <=> a.dataPagamento ?: 
   b.sequencial <=> a.sequencial ?:
   a.credor <=> b.credor
}){
    // imprimir JSON.escrever(it)
    def linha = [
        'ordenacao' : it.ordenacao,
        'idRegistoOrigem' : it.idRegistoOrigem,
        'tipo' : it.tipo,
        'numero' : it.numero,
        'empenho' : it.empenho,
        'sequencial' : (it.sequencial == 9999999) ? " - " : "${it.sequencial}",
        'credor' : it.credor,
        'dataPagamento' : it.dataPagamento,
        'dataUtilizacao' : (it.dataUtilizacao.ano() == 1800) ? "-" : it.dataUtilizacao.formatar('dd/MM/yyyy'),
        'dataPrestacao' : (it.dataPrestacao.ano() == 1800) ? "-" : it.dataPrestacao.formatar('dd/MM/yyyy'),
        'valorPagamento' : it.valorPagamento,
        'valorPrestacao' : it.valorPrestacao,
        'valorDevolvido' : it.valorDevolvido,
        'saldo' : it.saldo,
        'listaAssinaturas' : listaAssinaturas,
      	'siaficIdentificacao' : siaficIdentificacao,
        'processo' : it.processo?:"-"
    ]
  
    fonte.inserirLinha(linha)
}



retornar fonte
def entidade = parametros.entidade.selecionado.valor // entidade logada
def authorization = parametros.token.valor
def user_access = parametros.user_access.valor
def exercicio = parametros.exercicio.valor
def exercicioAnt = (exercicio - 1)
def app_context = BaseCodec.padrao64().codifica("{\"exercicio\":$exercicio}", 'iso-8859-1').texto()
def app_contextAnt = BaseCodec.padrao64().codifica("{\"exercicio\":$exercicioAnt}", 'iso-8859-1').texto()
// def app_context = String.valueOf("{\"exercicio\":$exercicio}").bytes.encodeBase64().toString()
// def app_contextAnt = String.valueOf("{\"exercicio\":$exercicioAnt}").bytes.encodeBase64().toString()

fonteConfig = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos: "configNaturezaReceita.id" ,criterio: "exercicio.ano = $exercicio",primeiro : true)
idConfigNaturezaReceita = fonteConfig.configNaturezaReceita.id

criterioNR = "configuracao.id = $idConfigNaturezaReceita"
fonteNR = Dados.contabilidade.v1.naturezasReceitas.busca(campos : "id, numero, numeroFormatado, numeroFormatadoReduzido, descricao" , criterio : criterioNR)
mapNaturezasReceita = [:]
for( NR in fonteNR){
    if(!mapNaturezasReceita[NR.numero]){
        mapNaturezasReceita[NR.numero] = [
                id : NR.id,
                mascara : NR.numero ,
                descricao : NR.descricao
        ]
    }else{
        continue
    }
}


mapReceitasLoa = [:]
// RECEITA LOA
camposRecLoa = "entidade(id, nome), organograma(id, numero, descricao, nivel), natureza(id, numero, descricao, tipo, nivel), id, numero, metaFinanceira, tipo"
criterioRecLoa = "loa.exercicio.ano = $exercicio and entidade.id = $entidade"
fonte = Dados.contabilidade.v1.loa.receitas.busca(campos : camposRecLoa,criterio : criterioRecLoa)

for(it in fonte){
    chave = [
            receitaLoaId : it.id,
            natureza : it.natureza.id
    ]
    if(!mapReceitasLoa[chave]){
        mapReceitasLoa[chave] = [
                receitaNro : it.numero,
                naturezaNro : it.natureza.numero,
                naturezaDescricao : it.natureza.descricao,
                tipoDespesa : it.tipo,
                recursos : [],
                deducoes : [:]
        ]
    }else{
        logErros << [
                conteudo : "[PROBLEMA 1.0] >>  $it"
        ]
    }
}



//recursosReceitas
camposRecLoa = "receita.entidade(id, nome), receita.organograma(id, numero, descricao, nivel), receita.natureza(id, numero, descricao, tipo, nivel), receita(id, numero, metaFinanceira, tipo),"
camposRecLoa += "detalhe(recurso(id, numero, descricao, tipo), valor, percentual)"
//criterioRecLoa = "receita.loa.exercicio.ano = $exercicio and entidade.id = $entidade"
criterioRecLoa  = "receita.id in (${mapReceitasLoa.keySet().receitaLoaId.join(',')})"
fonte = Dados.contabilidade.v1.loa.recursosReceitas.busca(campos : camposRecLoa, criterio : criterioRecLoa)
for(it in fonte){
    idRecurso = it.detalhe.recurso.id
    chave = [
            receitaLoaId : it.receita.id,
            natureza : it.receita.natureza.id
    ]
    if(!mapReceitasLoa[chave]){
        logErros << [
                conteudo : "[PROBLEMA 2.0] $it"
        ]
        continue;
    }
    if(mapReceitasLoa[chave].recursos.size > 0) {
        list = mapReceitasLoa[chave].recursos
        list << [
                id : idRecurso,
                numero : it.detalhe.recurso.numero,
                valor  : BigDecimal.valueOf(it.detalhe.valor),
                percentual : BigDecimal.valueOf(it.detalhe.percentual)
        ]
        mapReceitasLoa[chave] << [recursos : list]
    }else{
        list = []
        list << [
                id : idRecurso,
                numero : it.detalhe.recurso.numero,
                valor  : BigDecimal.valueOf(it.detalhe.valor),
                percentual : BigDecimal.valueOf(it.detalhe.percentual)
        ]
        mapReceitasLoa[chave] << [recursos : list]
    }
}


camposRecLoa = "detalhe(deducao(deducaoReceita(tipo, descricao, id), id), valor, percentual), receita(natureza(id, numero, descricao, tipo), id, numero)"
//criterioRecLoa = "detalhe.deducao.deducaoReceita.tipo = 'FUNDEB' and receita.id in (${mapReceitasLoa.keySet().receitaLoaId.join(',')})"
criterioRecLoa = "receita.id in (${mapReceitasLoa.keySet().receitaLoaId.join(',')})"

fonte = Dados.contabilidade.v1.loa.deducoesReceitas.busca(campos : camposRecLoa , criterio : criterioRecLoa)

for(it in fonte){
    chave = [
            receitaLoaId : it.receita.id,
            natureza : it.receita.natureza.id
    ]
    if(!mapReceitasLoa[chave]){
        logErros << [
                conteudo : "[PROBLEMA 3.0] $it"
        ]
        continue;
    }
    if(!mapReceitasLoa[chave].deducoes[it.detalhe.deducao.id]) {
        mapReceitasLoa[chave].deducoes[it.detalhe.deducao.id] = [
                idDeducao  : it.detalhe.deducao.id,
                idDeducaoExercicio : it.detalhe.deducao.deducaoReceita.id,
                descricao  : it.detalhe.deducao.deducaoReceita.descricao,
                percentual : BigDecimal.valueOf(it.detalhe.percentual),
                valor      : BigDecimal.valueOf(it.detalhe.valor),
                recursos   : []
        ]
    }else{
        logErros << [
                conteudo : "[PROBLEMA 3.1] $it"
        ]
    }
}


//recursosDeducoesReceitas
camposRecLoa = "deducao(receita(natureza(id, numero, descricao), id, numero), detalhe(deducao(id))), detalhe(recurso(id, numero, descricao), valor, percentual)"
criterioRecLoa = "deducao.receita.id in (${mapReceitasLoa.keySet().receitaLoaId.join(',')})"
fonte = Dados.contabilidade.v1.loa.recursosDeducoesReceitas.busca(campos : camposRecLoa, criterio : criterioRecLoa)
for(it in fonte){
    chave = [
            receitaLoaId : it.deducao.receita.id,
            natureza : it.deducao.receita.natureza.id
    ]
    if(!mapReceitasLoa[chave]){
        logErros << [
                conteudo :  "[PROBLEMA 4.0] $it"
        ]
        continue;
    }
    if(!mapReceitasLoa[chave].deducoes[it.deducao.detalhe.deducao.id]){
        logErros << [
                conteudo :  "[PROBLEMA 4.1] $it"
        ]
        continue;
    }
    if(mapReceitasLoa[chave].deducoes[it.deducao.detalhe.deducao.id].recursos.size() > 0) {
        list = mapReceitasLoa[chave].deducoes[it.deducao.detalhe.deducao.id].recursos
        list << [
                id : it.detalhe.recurso.id,
                numero : it.detalhe.recurso.numero,
                valor  : BigDecimal.valueOf(it.detalhe.valor),
                percentual : BigDecimal.valueOf(it.detalhe.percentual)
        ]
        mapReceitasLoa[chave].deducoes[it.deducao.detalhe.deducao.id] << [recursos : list]
    }else{
        list = []
        list << [
                id : it.detalhe.recurso.id,
                numero : it.detalhe.recurso.numero,
                valor  : BigDecimal.valueOf(it.detalhe.valor),
                percentual : BigDecimal.valueOf(it.detalhe.percentual)
        ]
        mapReceitasLoa[chave].deducoes[it.deducao.detalhe.deducao.id] << [recursos : list]
    }
}

//imprimir mapReceitasLoa
for(map in mapReceitasLoa){
    JSONEnvio = [
            naturezaReceita : [
                    id : map.key.natureza
            ]
    ]
    // recursos
    if(map.value.recursos.size() > 0 ) {
        recurso = []
        for (rec in map.value.recursos) {
            recurso << [
                    percentual: rec.percentual,
                    recurso   : [
                            id: rec.id
                    ]
            ]
        }
        JSONEnvio += [recursos: recurso] // alimentando os recursos
    }
    // deducoes
    deducoes  = []
    if(map.value.deducoes.size() > 0){
        deducoesIncrement = []
        index = 0 // indice para alimentar a lista
        for(deducao in map.value.deducoes){
            deducoesIncrement << [
                    percentual :  BigDecimal.valueOf(deducao.value.percentual),
                    deducao : [
                            id : deducao.value.idDeducaoExercicio
                    ]
            ]
            if(deducao.value.recursos.size() > 0){
                recursos = []
                for(rec in deducao.value.recursos){
                    recursos << [
                            percentual : BigDecimal.valueOf(rec.percentual),
                            recurso : [
                                    id : rec.id
                            ]
                    ]
                }
                deducoesIncrement[index] += [recursos : recursos]
                index++
            }
        }
        JSONEnvio += [deducoes : deducoesIncrement]
    }
    imprimir JSON.escrever(JSONEnvio)
    API = "https://con-api-rest.betha.cloud/contabilidade/api/receitas/desmembramento-receitas"
    servico = Http.servico(API)
            .cabecalho('app-context' , app_context )
            .cabecalho('authorization' , authorization )
            .cabecalho('user-access' , user_access )
            .cabecalho('Content-Type','application/json')
            .POST(JSON.escrever(JSONEnvio),Http.JSON)
    //imprimir servico.conteudo()
    if((servico.codigo() in [200,201]) == false) {
       imprimir "ERRO [${servico.codigo()}] >> " + servico.conteudo()
    }
}

/*
  Verificando as mascaras que possuem desmembramento no ano passado e não possuem dados esse ano,
  vamos levar tambem essas informações julgando que elas serão as receitas não previstas na LOA.
*/


offSet = 0
desmembramentoReceitasAnt = []

for(i in 1..4){
    API = "https://con-api-rest.betha.cloud/contabilidade/api/receitas/desmembramento-receitas?filter=&limit=100&offset=$offSet"
    servico = Http.servico(API)
            .cabecalho('app-context' , app_contextAnt)
            .cabecalho('authorization' , authorization )
            .cabecalho('user-access' , user_access)
            .GET()
    if((servico.codigo()  in [200,201]) == false){
        imprimir "ERRO >> $API"
        imprimir servico.conteudo()
        imprimir "**************"
        suspender "Erro ao exercuar o script, verificar os dados de acesso no argumento."
    }else{
        retorno = servico.json()
        desmembramentoReceitasAnt += retorno.content
    }
    offSet += 100
}


for(it in desmembramentoReceitasAnt){
    idNaturezaReceita = mapNaturezasReceita[it.naturezaReceita.numero.replace(".", "")]?.id?:null
    if(!idNaturezaReceita){ imprimir "[INFO - NATUREZA DE RECEITA INEXISTENTE NO EXERCICIO ATUAL] >> $it" ; continue ;}
    if(mapReceitasLoa.findAll { reg -> reg.value.naturezaNro == mapNaturezasReceita[it.naturezaReceita.numero.replace(".", "")].mascara }.size() > 0) {
        continue   // desconsiderar as naturezas que já foram inseridas
        imprimir " >>> " + mapNaturezasReceita[it.naturezaReceita.numero.replace(".", "")]
    }
    JSONEnvio = [
            naturezaReceita : [
                    id : idNaturezaReceita
            ]
    ]
    // recursos
    if(it.recursos.size() == 0){
        imprimir "SEM RECURSOS >> " + it.naturezaReceita.numero.replace(".", "")
        continue // não podemos inserir dados sem recurso
    }
    if(it.recursos.size() > 0 ) {
        recurso = []
        for (rec in it.recursos) {
            recurso << [
                    percentual: BigDecimal.valueOf(rec.percentual),
                    recurso   : [
                            id: rec.recurso.id
                    ]
            ]
        }
        JSONEnvio += [recursos: recurso] // alimentando os recursos
    }
    // deducoes
    deducoes  = []
    if(it.deducoes.size() > 0){
        deducoesIncrement = []
        index = 0 // indice para alimentar a lista
        for(deducao in it.deducoes){
            deducoesIncrement << [
                    percentual :  BigDecimal.valueOf(deducao.percentual),
                    deducao : [
                            id : deducao.deducao.id
                    ]
            ]
            if(deducao.recursos.size() > 0){
                recursos = []
                for(rec in deducao.recursos){
                    recursos << [
                            percentual : BigDecimal.valueOf(rec.percentual),
                            recurso : [
                                    id : rec.recurso.id
                            ]
                    ]
                }
                deducoesIncrement[index] += [recursos : recursos]
                index++
            }
        }
        JSONEnvio += [deducoes : deducoesIncrement]
    }

    API = "https://con-api-rest.betha.cloud/contabilidade/api/receitas/desmembramento-receitas"
    servico = Http.servico(API)
            .cabecalho('app-context' , app_context )
            .cabecalho('authorization' , authorization )
            .cabecalho('user-access' , user_access )
            .cabecalho('Content-Type','application/json')
            .POST(JSONEnvio,Http.JSON)
    if((servico.codigo() in [200,201]) == false) {
        imprimir "ERRO [${servico.codigo()}] >> " + servico.conteudo()
    }
}
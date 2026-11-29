utilitarios = Scripts.utilitarios_contabil_cloud.importar();
esquema = [
        numeroRecurso: Esquema.caracter,
        descricaoRecurso: Esquema.caracter,
        numeroRecursoFormatado: Esquema.caracter,
        ehRecursoSuperavit: Esquema.caracter,
        tipoRecurso: Esquema.caracter,
        dataAtual: Esquema.caracter,
        acumuladoDespesaPrevista: Esquema.numero,
        acumuladoDespesaExecutada: Esquema.numero,
        acumuladoReceitaPrevista: Esquema.numero,
        acumuladoReceitaExecutada: Esquema.numero,
        meses: Esquema.lista(Esquema.objeto([numeroRecurso: Esquema.caracter,
                                             descricaoRecurso: Esquema.caracter,
                                             mes: Esquema.caracter,
                                             valorDespesaPrevista: Esquema.numero,
                                             valorDespesaExecutada: Esquema.numero,
                                             valorReceitaPrevista: Esquema.numero,
                                             valorReceitaExecutada: Esquema.numero])),
        listaAssinaturas: Esquema.lista(Esquema.objeto([nome: Esquema.caracter,
                                                        cpf: Esquema.caracter,
                                                        funcao: Esquema.caracter,
                                                        complemento: Esquema.caracter]))
];

fonte = Dados.dinamico.v2.novo(esquema);

/*PARAMETROS*/
// TODO : Descomentar parametros
exercicio       = parametros.exercicio.valor;
consolidado     = parametros.consolidado?.selecionado?.valor;
entidades       = parametros.entidades?.selecionados?.valor?:nulo;
mes_fim         = parametros.mes_fim.selecionado?.valor?:nulo;
despesa         = parametros.despesa.selecionado?.valor?:nulo;
recurso         = parametros.recurso.valor?:nulo;
agrupar_recurso = parametros.agrupar_recurso.selecionado?.valor?:nulo;
assinantes      = parametros.assinantes?.valor?:nulo;

dataAtual = Datas.hoje();
dataAtual = dataAtual.formatar('dd/MM/yyyy');

ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 


// pré definindo as entidades conforme os parâmetros
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "";

if(consolidado == "N" && entidades != null){
    entidade = entidades.join(',');
    criterioEntidades = "id in ($entidade)"
}else{
    criterioEntidades = "id > 0 ";
}

listaEntidade = [];
listaEntidadeAux = [];
for(e in fonteEntidades.busca(campos:camposEntidades,
        criterio: criterioEntidades)){
    listaEntidade << e.id
    listaEntidadeAux << e.id
}

entidade = listaEntidade;
entidade = listaEntidade.join(',')

//ACHANDO O ID DA CONFIGURAÇÃO DO RECURSO
utilitariosCloud = importar('utilitarios_contabil_cloud'); // TODO : Retirar o comentário na produção
//utilitariosCloud = utilitarios; // TODO : comentar na produção
configuracoesOrcamentarias = utilitariosCloud.configuracoesCloud(exercicio);
idConfiguracaoRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
idConfig = idConfiguracaoRecurso["id"];

//VARIAVEIS GLOBAIS
listaDados = [];
mapaRecurso = [:];
mapaRecursoSF = [:];

fonteRecursos = Dados.contabilidade.v1.recursos;
camposRecursos = "configuracao(id, emUso), numeroFormatado, numero, descricao, tipo, superavitFinanceiro, recursoSuperavitFinanceiro(id,numero,numeroFormatado,superavitFinanceiro)"
criterioRecursos = "configuracao.id = $idConfig"

// Adiciona o filtros opcional de recurso, caso inserido pelo usuario
if(recurso){
    recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
    criterioRecursos += " and id in ($recurso)";
}


dadosRecursos = fonteRecursos.busca(campos: camposRecursos,
        criterio: criterioRecursos);

for (itemRecursos in dadosRecursos){
    //CRIANDO O MAPA
    for(indice in 1..12){
        chaveMapaRecurso = [mes: (""+indice),
                            numeroRecurso: itemRecursos.numero,
                            descricaoRecurso: itemRecursos.descricao]

        if(!mapaRecurso[chaveMapaRecurso]){
            mapaRecurso[chaveMapaRecurso] = [
                numeroRecursoFormatado : itemRecursos.numeroFormatado,
                ehRecursoSuperavit: itemRecursos.superavitFinanceiro,
                tipoRecurso: itemRecursos.tipo,
                numeroRecursoVinculadoSF: itemRecursos?.recursoSuperavitFinanceiro?.numero?:null,
                valorDespesaPrevista: 0.0,
                valorDespesaExecutada: 0.0,
                valorReceitaPrevista: 0.0,
                valorReceitaExecutada: 0.0
            ]
        }

        if(itemRecursos.superavitFinanceiro == true){
            if(!mapaRecursoSF[chaveMapaRecurso]){
                mapaRecursoSF[chaveMapaRecurso] = [
                    numeroRecursoFormatado : itemRecursos.numeroFormatado,
                    ehRecursoSuperavit: itemRecursos.superavitFinanceiro,
                    tipoRecurso: itemRecursos.tipo,
                    numeroRecursoVinculadoSF: itemRecursos.recursoSuperavitFinanceiro?.numero?:null,
                    valorDespesaPrevista: 0.0,
                    valorDespesaExecutada: 0.0,
                    valorReceitaPrevista: 0.0,
                    valorReceitaExecutada: 0.0
                ]
            }
        }
    }
}



/*_____________FONTE DE DADOS BALANCETE MENSAL DA DESPESA____________*/
camposBalDesp = "mes, tipoRegistro, valorPrevisto, valorAlteracao, valorBloqueado, valorEmpenhado, valorEmLiquidado, valorLiquidado, valorPago, exercicio.ano, recurso(id, numero, descricao, tipo, recursoSuperavitFinanceiroAutomatico, superavitFinanceiro),despesa(id,numero)";
criterioBalDesp = "entidade.id in ($entidade) and (exercicio.ano = $exercicio and mes <= $mes_fim)";

// Adiciona o filtros opcional de recurso, caso inseridos pelo usuario
if(recurso){
    recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
    criterioBalDesp += " and recurso.id in ($recurso)";
}

ordenacaoBalDesp = "exercicio.ano, mes, recurso.numero, tipoRegistro";

dadosBalanceteDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa.busca(campos: camposBalDesp,
        criterio: criterioBalDesp,
        ordenacao: ordenacaoBalDesp);

for(movDespesas in dadosBalanceteDespesa){

    valorDespesaPrevista = 0.0
    valorDespesaExecutada = 0.0
    valorDespesaPrevista = movDespesas.valorPrevisto

    if(despesa == "E"){
        valorDespesaExecutada = movDespesas.valorEmpenhado
    }else if(despesa == "L"){
        valorDespesaExecutada = movDespesas.valorLiquidado
    }else{
        valorDespesaExecutada = movDespesas.valorPago
    }

    chaveMapaRecurso = [mes: ""+movDespesas.mes,
                        numeroRecurso: movDespesas.recurso.numero,
                        descricaoRecurso: movDespesas.recurso.descricao]

    // TODO VERIFICAR AQUI
    if(mapaRecurso[chaveMapaRecurso]){
        mapaRecurso[chaveMapaRecurso] << [
                valorDespesaPrevista: mapaRecurso[chaveMapaRecurso].valorDespesaPrevista + valorDespesaPrevista,
                valorDespesaExecutada: mapaRecurso[chaveMapaRecurso].valorDespesaExecutada + valorDespesaExecutada
        ]
    }

    if(mapaRecursoSF[chaveMapaRecurso]){
        mapaRecursoSF[chaveMapaRecurso] << [
                valorDespesaPrevista: mapaRecursoSF[chaveMapaRecurso].valorDespesaPrevista + valorDespesaPrevista,
                valorDespesaExecutada: mapaRecursoSF[chaveMapaRecurso].valorDespesaExecutada + valorDespesaExecutada
        ]
    }
} //fim percorrer fonte balancete da Despesa

/*
* Ajustes do valor previsto despesa
*/

for(map in mapaRecurso.findAll{it.key.mes == "1" && it.value.valorDespesaPrevista > 0.00}){
    vlPrevisao = map.value.valorDespesaPrevista
    for(new_mes in 1..12){
        def vlRateio = ((new_mes != 12) ? 
                        Numeros.arredonda((vlPrevisao/12),2) : 
                        Numeros.arredonda((vlPrevisao - (Numeros.arredonda((vlPrevisao/12),2) * 11)),2))
        // imprimir "MES($new_mes) - Valor Rareio : ${vlRateio}"
        // imprimir "${vlPrevisao} - ${Numeros.arredonda((vlPrevisao/12),2) * 11} = ${Numeros.arredonda((vlPrevisao - (Numeros.arredonda((vlPrevisao/12),2) * 11)),2)}"
        def key = [
            mes: String.valueOf(new_mes),
            numeroRecurso: map.key.numeroRecurso,
            descricaoRecurso: map.key.descricaoRecurso
        ]
        // imprimir "key : ${mapaRecurso[key]}"
        mapaRecurso[key] << [
            valorPrevistoOriginal : vlPrevisao,
            valorDespesaPrevista : vlRateio
        ]
    }
}


for(map in mapaRecursoSF.findAll{it.key.mes == "1" && it.value.valorDespesaPrevista > 0.00}){
    vlPrevisao = map.value.valorDespesaPrevista
    for(new_mes in 1..12){
        def vlRateio = ((new_mes != 12) ? 
                        Numeros.arredonda((vlPrevisao/12),2) : 
                        Numeros.arredonda((vlPrevisao - (Numeros.arredonda((vlPrevisao/12),2) * 11)),2))
        // imprimir "MES($new_mes) - Valor Rareio : ${vlRateio}"
        // imprimir "${vlPrevisao} - ${Numeros.arredonda((vlPrevisao/12),2) * 11} = ${Numeros.arredonda((vlPrevisao - (Numeros.arredonda((vlPrevisao/12),2) * 11)),2)}"
        def key = [
            mes: String.valueOf(new_mes),
            numeroRecurso: map.key.numeroRecurso,
            descricaoRecurso: map.key.descricaoRecurso
        ]
        // imprimir "key : ${mapaRecursoSF[key]}"
        mapaRecursoSF[key] << [
            valorPrevistoOriginal : vlPrevisao,
            valorDespesaPrevista : vlRateio
        ]
    }
}

// imprimir mapaRecurso.findAll{it.key.numeroRecurso == "0102000000"}

// return 


/*_____________FONTE DE DADOS BALANCETE MENSAL DA RECEITA____________*/
camposBalRec = "mes, valorPrevisto, valorAlteracao, valorRealizado, exercicio(ano), recurso(id, numero, descricao, tipo, recursoSuperavitFinanceiroAutomatico, superavitFinanceiro), receita(id, numero)";
criterioBalRec = "entidade.id in ($entidade) and (exercicio.ano = $exercicio and mes <= $mes_fim)";

// Adiciona o filtros opcional de recurso, caso inseridos pelo usuario
if(recurso){
    recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
    criterioBalRec += " and recurso.id in ($recurso)";
}

ordenacaoBalRec = "exercicio.ano, mes, recurso.numero";

dadosBalanceteReceita = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita.busca(campos: camposBalRec,
        criterio: criterioBalRec,
        ordenacao: ordenacaoBalRec);

for(movReceitas in dadosBalanceteReceita){
    valorReceitaPrevista = 0.0
    valorReceitaExecutada = 0.0
    valorReceitaPrevista = movReceitas.valorPrevisto
    valorReceitaExecutada = movReceitas.valorRealizado

    chaveMapaRecurso = [mes: ""+movReceitas.mes,
                        numeroRecurso: movReceitas.recurso.numero,
                        descricaoRecurso: movReceitas.recurso.descricao]

    // TODO VERIFICAR AQUI
    if(mapaRecurso[chaveMapaRecurso]){
        mapaRecurso[chaveMapaRecurso] << [valorReceitaPrevista: mapaRecurso[chaveMapaRecurso].valorReceitaPrevista + valorReceitaPrevista,
                                          valorReceitaExecutada: mapaRecurso[chaveMapaRecurso].valorReceitaExecutada + valorReceitaExecutada
        ]
    }

    if(mapaRecursoSF[chaveMapaRecurso]){
        mapaRecursoSF[chaveMapaRecurso] << [valorReceitaPrevista: mapaRecursoSF[chaveMapaRecurso].valorReceitaPrevista + valorReceitaPrevista,
                                            valorReceitaExecutada: mapaRecursoSF[chaveMapaRecurso].valorReceitaExecutada + valorReceitaExecutada
        ]
    }
} //fim percorrer fonte balancete da Receita


/*
* Ajustes do valor previsto receitas
*/

for(map in mapaRecurso.findAll{it.key.mes == "1" && it.value.valorReceitaPrevista > 0.00}){
    vlPrevisao = map.value.valorReceitaPrevista
    for(new_mes in 1..12){
        def vlRateio = ((new_mes != 12) ? 
                        Numeros.arredonda((vlPrevisao/12),2) : 
                        Numeros.arredonda((vlPrevisao - (Numeros.arredonda((vlPrevisao/12),2) * 11)),2))
        def key = [
            mes: String.valueOf(new_mes),
            numeroRecurso: map.key.numeroRecurso,
            descricaoRecurso: map.key.descricaoRecurso
        ]
        mapaRecurso[key] << [
            valorReceitaPrevistaOriginal : vlPrevisao,
            valorReceitaPrevista : vlRateio
        ]
    }
}


for(map in mapaRecursoSF.findAll{it.key.mes == "1" && it.value.valorReceitaPrevista > 0.00}){
    vlPrevisao = map.value.valorReceitaPrevista
    for(new_mes in 1..12){
        def vlRateio = ((new_mes != 12) ? 
                        Numeros.arredonda((vlPrevisao/12),2) : 
                        Numeros.arredonda((vlPrevisao - (Numeros.arredonda((vlPrevisao/12),2) * 11)),2))
        def key = [
            mes: String.valueOf(new_mes),
            numeroRecurso: map.key.numeroRecurso,
            descricaoRecurso: map.key.descricaoRecurso
        ]
        mapaRecursoSF[key] << [
            valorReceitaPrevistaOriginal : vlPrevisao,
            valorReceitaPrevista : vlRateio
        ]
    }
}

// imprimir mapaRecurso.findAll{it.key.numeroRecurso == "0238000099"}


/*ASSINATURAS */
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(assinantes)

//mapaRecurso = mapaRecurso.sort{a,b -> a.key.get('numeroRecurso').toInteger() <=> b.key.get('numeroRecurso').toInteger()  ?: a.key.get('mes').toInteger() <=> b.key.get('mes').toInteger() }
mapaRecurso = mapaRecurso.sort{a,b -> a.key.get('numeroRecurso') <=> b.key.get('numeroRecurso')  ?: a.key.get('mes').toInteger() <=> b.key.get('mes').toInteger() }

mapRecursoMes = [:]
mapaRecurso.each{chave, valor ->
// imprimir chave.numeroRecurso
    key = [
        numeroRecurso : chave.numeroRecurso,
        descricaoRecurso : chave.descricaoRecurso
    ];
    if(mapRecursoMes[key]){

        meses = mapRecursoMes[key].meses
        meses << [
            numeroRecurso: chave.numeroRecurso,
            descricaoRecurso: chave.descricaoRecurso,
            mes: Integer.valueOf(chave.mes),
            valorDespesaPrevista: valor.valorDespesaPrevista,
            valorDespesaExecutada: valor.valorDespesaExecutada,
            valorReceitaPrevista: valor.valorReceitaPrevista,
            valorReceitaExecutada: valor.valorReceitaExecutada
        ]

        mapRecursoMes[key] << [
            meses: meses,
            numeroRecursoFormatado: valor.numeroRecursoFormatado,
            ehRecursoSuperavit: valor.ehRecursoSuperavit,
            tipoRecurso: valor.tipoRecurso,
            acumuladoDespesaPrevista: mapRecursoMes[key].acumuladoDespesaPrevista + valor.valorDespesaPrevista,
            acumuladoDespesaExecutada: mapRecursoMes[key].acumuladoDespesaExecutada + valor.valorDespesaExecutada,
            acumuladoReceitaPrevista: mapRecursoMes[key].acumuladoReceitaPrevista + valor.valorReceitaPrevista,
            acumuladoReceitaExecutada: mapRecursoMes[key].acumuladoReceitaExecutada + valor.valorReceitaExecutada
        ]

    }else{
        meses = [];
        meses << [
            numeroRecurso: chave.numeroRecurso,
            descricaoRecurso: chave.descricaoRecurso,
            mes: Integer.valueOf(chave.mes),
            valorDespesaPrevista: valor.valorDespesaPrevista,
            valorDespesaExecutada: valor.valorDespesaExecutada,
            valorReceitaPrevista: valor.valorReceitaPrevista,
            valorReceitaExecutada: valor.valorReceitaExecutada
        ]
        mapRecursoMes[key] = [
            meses : meses,
            numeroRecursoFormatado: valor.numeroRecursoFormatado,
            ehRecursoSuperavit: valor.ehRecursoSuperavit,
            tipoRecurso: valor.tipoRecurso,
            acumuladoDespesaPrevista: valor.valorDespesaPrevista,
            acumuladoDespesaExecutada: valor.valorDespesaExecutada,
            acumuladoReceitaPrevista: valor.valorReceitaPrevista,
            acumuladoReceitaExecutada: valor.valorReceitaExecutada
        ]
    }
} //fim percorrer mapaRecurso



mapRecursoMes.each{a, b ->

    if (b.acumuladoDespesaPrevista != 0 || b.acumuladoDespesaExecutada != 0 || b.acumuladoReceitaPrevista != 0 || b.acumuladoReceitaExecutada !=0){

        if(agrupar_recurso == "N" || (agrupar_recurso == "S" && b.ehRecursoSuperavit == false)){

            fonte.inserirLinha([numeroRecurso: a.numeroRecurso,
                                descricaoRecurso: a.descricaoRecurso,
                                meses: b.meses,
                                numeroRecursoFormatado: b.numeroRecursoFormatado,
                                ehRecursoSuperavit: b.ehRecursoSuperavit,
                                tipoRecurso: b.tipoRecurso,
                                acumuladoDespesaPrevista: b.acumuladoDespesaPrevista,
                                acumuladoDespesaExecutada: b.acumuladoDespesaExecutada,
                                acumuladoReceitaPrevista: b.acumuladoReceitaPrevista,
                                acumuladoReceitaExecutada: b.acumuladoReceitaExecutada,
                                listaAssinaturas: listaAssinaturas,
                                dataAtual: dataAtual]);
        }
    }

    if(agrupar_recurso == "S"){

        mapaRecursoSF.each{ x, y ->

            if(x.acumuladoDespesaPrevista != 0 || x.acumuladoDespesaExecutada != 0 || x.acumuladoReceitaPrevista != 0 || x.acumuladoReceitaExecutada !=0){

                if(x.numeroRecurso == a.numeroRecursoVinculadoSF){

                    fonte.inserirLinha([numeroRecurso: a.numeroRecurso,
                                        descricaoRecurso: a.descricaoRecurso,
                                        meses: b.meses,
                                        numeroRecursoFormatado: b.numeroRecursoFormatado,
                                        ehRecursoSuperavit: b.ehRecursoSuperavit,
                                        tipoRecurso: b.tipoRecurso,
                                        acumuladoDespesaPrevista: x.acumuladoDespesaPrevista,
                                        acumuladoDespesaExecutada: x.acumuladoDespesaExecutada,
                                        acumuladoReceitaPrevista: x.acumuladoReceitaPrevista,
                                        acumuladoReceitaExecutada: x.acumuladoReceitaExecutada,
                                        listaAssinaturas: listaAssinaturas,
                                        dataAtual: dataAtual]);
                }
            }
        }
    }
}

// imprimir mapRecursoMes

retornar fonte;


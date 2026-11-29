// importação dos componentes que serão utilizados para geração das fases e arquivos..
JSONutil = importar 'bth.contabil.utilitarios.escrever.json'
EncerramentoUtil = importar 'bth.contabil.utilitarios.encerramento.inicio'
ArquivoUtil =  importar 'bth.contabil.encerramentoinicio.gerar.arquivo'

def relacionamentosContasCorrentesSICONFI(){
    codigoExecucaoOrcamentaria = { p -> 
        switch(p) {
            case {it =~ /^[12]111.*/} : return '1001' ; break ;
            case {it =~ /^[12]211.*|^2211.*/} : return '1002' ; break ;
            case {it =~ /^[12]112.*/} : return '1070' ; break ;
            default: return "" ; break; //? ne não tiver de x para alimenta em branco
        }
    }

    fonteDestinacao = { p -> 
        // imprimir "Validação Entrada : ${p}"
        switch(p) {
            case {it =~ /^1001.*|^1111.*|^1150.*|^1211.*|^1250.*/} : return '1500' ; break ;
            case {it =~ /^1090.*/} : return '1501' ; break ;
            case {it =~ /^1112.*|^1113.*|^1116.*|^1151.*|^1152.*/} : return '1540' ; break ;
            case {it =~ /^1114.*|^1115.*|^1117.*/} : return '1541' ; break ;
            case {it =~ /^1118.*|^1119.*|^1129.*/} : return '1542' ; break ;
            case {it =~ /^1120.*/} : return '1550' ; break ;
            case {it =~ /^1121.*/} : return '1551' ; break ;
            case {it =~ /^1122.*/} : return '1552' ; break ;
            case {it =~ /^1123.*/} : return '1553' ; break ;
            case {it =~ /^1124.*/} : return '1569' ; break ;
            case {it =~ /^1125.*/} : return '1571' ; break ;
            case {it =~ /^1140.*/} : return '1573' ; break ;
            case {it =~ /^1130.*/} : return '1574' ; break ;
            case {it =~ /^1190.*/} : return '1599' ; break ;
            case {it =~ /^12140000.*/} : return '1600' ; break ;
            case {it =~ /^12150000.*/} : return '1601' ; break ;
            case {it =~ /^12142100.*/} : return '1602' ; break ;
            case {it =~ /^12152100.*/} : return '1603' ; break ;
            case {it =~ /^1213.*/} : return '1621' ; break ;
            case {it =~ /^1212.*/} : return '1622' ; break ;
            case {it =~ /^1220.*/} : return '1632' ; break ;
            case {it =~ /^1230.*/} : return '1634' ; break ;
            case {it =~ /^1240.*/} : return '1635' ; break ;
            case {it =~ /^1290.*/} : return '1659' ; break ;
            case {it =~ /^1311.*/} : return '1660' ; break ;
            case {it =~ /^1312.*/} : return '1665' ; break ;
            case {it =~ /^1390.*/} : return '1669' ; break ;
            case {it =~ /^1510.*/} : return '1700' ; break ;
            case {it =~ /^1520.*/} : return '1701' ; break ;
            case {it =~ /^1530.*/} : return '1704' ; break ;
            case {it =~ /^1540.*/} : return '1705' ; break ;
            case {it =~ /^1550.*/} : return '1706' ; break ;
            case {it =~ /^1560.*/} : return '1707' ; break ;
            case {it =~ /^1940.*/} : return '1749' ; break ;
            case {it =~ /^1610.*/} : return '1750' ; break ;
            case {it =~ /^1620.*/} : return '1751' ; break ;
            case {it =~ /^1630.*/} : return '1752' ; break ;
            case {it =~ /^1950.*/} : return '1753' ; break ;
            case {it =~ /^1920.*/} : return '1754' ; break ;
            case {it =~ /^1930.*/} : return '1755' ; break ;
            case {it =~ /^1961.*/} : return '1757' ; break ;
            case {it =~ /^1962.*/} : return '1758' ; break ;
            case {it =~ /^1410.*/} : return '1800' ; break ;
            case {it =~ /^1420.*/} : return '1801' ; break ;
            case {it =~ /^1430.*/} : return '1802' ; break ;
            case {it =~ /^1460.*/} : return '1803' ; break ;
            case {it =~ /^1971.*/} : return '1860' ; break ;
            case {it =~ /^1972.*/} : return '1861' ; break ;
            case {it =~ /^1979.*/} : return '1869' ; break ;
            case {it =~ /^1910.*/} : return '1880' ; break ;
            case {it =~ /^1980.*/} : return '1898' ; break ;
            case {it =~ /^1990.*/} : return '1899' ; break ;
            case {it =~ /^2001.*|^2111.*|^2150.*|^2211.*|^2250.*/} : return '2500' ; break ;
            case {it =~ /^2090.*/} : return '2501' ; break ;
            case {it =~ /^2112.*|^2113.*|^2116.*|^2151.*|^2152.*/} : return '2540' ; break ;
            case {it =~ /^2114.*|^2115.*|^2117.*/} : return '2541' ; break ;
            case {it =~ /^2118.*|^2119.*|^2129.*/} : return '2542' ; break ;
            case {it =~ /^2120.*/} : return '2550' ; break ;
            case {it =~ /^2121.*/} : return '2551' ; break ;
            case {it =~ /^2122.*/} : return '2552' ; break ;
            case {it =~ /^2123.*/} : return '2553' ; break ;
            case {it =~ /^2124.*/} : return '2569' ; break ;
            case {it =~ /^2125.*/} : return '2571' ; break ;
            case {it =~ /^2140.*/} : return '2573' ; break ;
            case {it =~ /^2130.*/} : return '2574' ; break ;
            case {it =~ /^2190.*/} : return '2599' ; break ;
            case {it =~ /^22140000.*/} : return '2600' ; break ;
            case {it =~ /^22150000.*/} : return '2601' ; break ;
            case {it =~ /^22142100.*/} : return '2602' ; break ;
            case {it =~ /^22152100.*/} : return '2603' ; break ;
            case {it =~ /^2213.*/} : return '2621' ; break ;
            case {it =~ /^2212.*/} : return '2622' ; break ;
            case {it =~ /^2220.*/} : return '2632' ; break ;
            case {it =~ /^2230.*/} : return '2634' ; break ;
            case {it =~ /^2240.*/} : return '2635' ; break ;
            case {it =~ /^2290.*/} : return '2659' ; break ;
            case {it =~ /^2311.*/} : return '2660' ; break ;
            case {it =~ /^2312.*/} : return '2665' ; break ;
            case {it =~ /^2390.*/} : return '2669' ; break ;
            case {it =~ /^2510.*/} : return '2700' ; break ;
            case {it =~ /^2520.*/} : return '2701' ; break ;
            case {it =~ /^2530.*/} : return '2704' ; break ;
            case {it =~ /^2540.*/} : return '2705' ; break ;
            case {it =~ /^2550.*/} : return '2706' ; break ;
            case {it =~ /^2560.*/} : return '2707' ; break ;
            case {it =~ /^2940.*/} : return '2749' ; break ;
            case {it =~ /^2610.*/} : return '2750' ; break ;
            case {it =~ /^2620.*/} : return '2751' ; break ;
            case {it =~ /^2630.*/} : return '2752' ; break ;
            case {it =~ /^2950.*/} : return '2753' ; break ;
            case {it =~ /^2920.*/} : return '2754' ; break ;
            case {it =~ /^2930.*/} : return '2755' ; break ;
            case {it =~ /^2961.*/} : return '2757' ; break ;
            case {it =~ /^2962.*/} : return '2758' ; break ;
            case {it =~ /^2410.*/} : return '2800' ; break ;
            case {it =~ /^2420.*/} : return '2801' ; break ;
            case {it =~ /^2430.*/} : return '2802' ; break ;
            case {it =~ /^2460.*/} : return '2803' ; break ;
            case {it =~ /^2971.*/} : return '2860' ; break ;
            case {it =~ /^2972.*/} : return '2861' ; break ;
            case {it =~ /^2979.*/} : return '2869' ; break ;
            case {it =~ /^2910.*/} : return '2880' ; break ;
            case {it =~ /^2980.*/} : return '2898' ; break ;
            case {it =~ /^2990.*/} : return '2899' ; break ;
            default : return p ; break;
        }
    }    

    contasDescarteContaCorrente = { p -> 
        if(p =~ /^7211.*/){
            return true
        }else{
            return false
        }
    }

    return[
        codigoExecucaoOrcamentaria : codigoExecucaoOrcamentaria,
        fonteDestinacao : fonteDestinacao,
        contasDescarteContaCorrente : contasDescarteContaCorrente
    ]
}

def contasCorrentesLotes = [
    "eSfinge" : [
        "lote" : "e-Sfinge",
        "contasCorrentes" : [
            "celulaReceita" : "1-Célula da Receita",
            "destinacaoRecurso" : "2-Destinação de Recursos",
            "celulaDespesa" : "3-Célula da Despesa",
            "contaBancaria" : "5-Conta Bancária+FR",
            "empenho" : "7-Empenho",
            "unidadeGestora" : "9-Especificação da Unidade Gestora",
            "consorcios": "13-Consórcios",
            "credor" : "18-Credor+FR",
            "despesasExecutadas" : "19-Despesas Executadas sem Prévio Empenho",
            "dividaFundada" : "11-Dívida Fundada"
        ],
        "componente" : []
    ],
    "SICONFI" : [
        "lote" : "SICONFI",
        "contasCorrentes" : [
            "atributoSuperavit" : "2-Atributos do Superávit Financeiro",
            "financeiroPorFonte" : "4-Financeiro por fonte",
            "fonteRecurso" : "5-Fonte de recursos",
            "celulaReceita" : "6-Célula da Receita",
            "celulaDespesa" : "7-Célula da Despesa",
            "restosPagar" :  "9-Restos a Pagar",
            "financeiroPorFonteMaisDivida" : "8-Financeiro por fonte mais dívida consolidada"
        ],
        "componentes" : [
            "codigoExecucaoOrcamentaria" : "CO-Código Exec. Orçamentária",
            "fonteDestinacao" : "Fonte/Destinação",
            "complementoFonteDestinacao" : "Complemento Fonte/Destinação",
            "atributo" : "Atributo"
        ]
    ],
    "PCASP" : [
        "lote" : "PCASP",
        "contasCorrentes" : [
            "indicadorSuperavit" : "Indicador de superávit financeiro"
        ],
        "componentes" : [
            "atributo" : "Atributo"
        ]
    ],
    "Gerencial" : [
        "lote" : "Gerencial",
        "contasCorrentes" : [
            "dividaFundada" : "Dívida Fundada",
            "destinacaoRecurso" : "Destinação de recurso",
            "credor" : "Credor"
        ],
        "componentes" : [
            "divitaPrecatorio" : "Dívida/Precatório",
            "cpfCnpj" : "CNPJ/CPF",
            "numeroRecurso" : "Núm. recurso"
        ]
    ]
]

def contasSemRelacionamento = []

def entidade = parametros.entidade.valor
def naturezaJuridica = Dados.suite.licenciamento.v1.entidades.busca(campos: "natureza(id)",criterio : "id = $entidade", primeiro : true)?.natureza?.id?:""
def exercicio = parametros.exercicio.valor
def exercicioAnt = (exercicio - 1)
def protocolo = contextoExecucao.idProtocolo
def idFase = parametros.idFase.valor
def codigoLancamento = 1
def dataInicial = Datas.data(exercicioAnt,1,1).formatar('yyyy-MM-dd');
def dataFinal = Datas.data(exercicioAnt,12,31).formatar('yyyy-MM-dd');
// def dataFinal = Datas.data(exercicioAnt,11,28).formatar('yyyy-MM-dd');
def idPlanoContasAnt = EncerramentoUtil.getPlanoContas(entidade,exercicioAnt)
def idPlanoContas = EncerramentoUtil.getPlanoContas(entidade,exercicio)

def getFilterContas = { param ->
    criterioContas = ""
    for(i in param){
        criterioContas += (criterioContas == "") ? "(" : " or "
        criterioContas += " conta.mascara like '$i*'"
    }
    criterioContas += (criterioContas == "") ? criterioContas : ")"
    return criterioContas
}

// aqui teremos as mascaras que serão exceção na rotina de saldo incial, por exemplo, vamos levar todas as contas do grupo 8 exceto as que estiverem dentro dessa função.

def desconsideraContasContabeisSaldosIniciais = { param ->
    switch(param) {
        case {it =~ /^8322.*|^8324.*|^8325.*|^8512.*|^8524.*|^8526.*|^8531.*|^8535.*|^8932.*/} : return true ; break;
        case {it =~ /^82114.*|^85321.*|^85322.*|^85323.*|^85324.*|^85334.*|^85336.*|^85338.*|^85342.*|^85343.*/} : return true ; break;
        case {it =~ /^85345.*/} : return true ; break;
        case {it =~ /^8119102.*|^8129102.*|^8912103.*|^8912106.*|^8912202.*/} : return true ; break;
        case {it =~ /^811110102.*|^811110104.*|^811110106.*|^811110108.*|^811110110.*|^811110112.*|^811110114.*|^811110116.*|^811110199.*|^811110202.*/} : return true ; break;
        case {it =~ /^811110204.*|^811110206.*|^811110208.*|^811110210.*|^811110212.*|^811110214.*|^811110216.*|^811110299.*|^811110302.*|^811110304.*/} : return true ; break;
        case {it =~ /^811110306.*|^811110399.*|^811110402.*|^811110404.*|^811110406.*|^811110499.*|^811210104.*|^811210108.*|^811210109.*|^811210110.*/} : return true ; break;
        case {it =~ /^811210112.*|^811210204.*|^811210208.*|^811210209.*|^811210210.*|^811219904.*|^811219908.*|^811219909.*|^811219910.*|^811310102.*/} : return true ; break;
        case {it =~ /^811310202.*|^811310302.*|^811310402.*|^811310502.*|^811310803.*|^811319902.*|^812110103.*|^812110106.*|^812110109.*|^812110112.*/} : return true ; break;
        case {it =~ /^812110115.*|^812110118.*|^812110121.*|^812110203.*|^812110206.*|^812110209.*|^812110212.*|^812110215.*|^812110218.*|^812110221.*/} : return true ; break;
        case {it =~ /^812110303.*|^812110306.*|^812110309.*|^812110312.*|^812110403.*|^812110406.*|^812110409.*|^812110412.*|^812210104.*|^812210108.*/} : return true ; break;
        case {it =~ /^812210109.*|^812210110.*|^812210112.*|^812210204.*|^812210208.*|^812210209.*|^812210210.*|^812219904.*|^812219908.*|^812219909.*/} : return true ; break;
        case {it =~ /^812219910.*|^812310102.*|^812310202.*|^812310302.*|^812310402.*|^812310502.*|^812310602.*|^812310702.*|^812310802.*|^812310804.*/} : return true ; break;
        case {it =~ /^812310806.*|^812310903.*|^812319902.*/} : return true ; break;
        default : return false ; break;
    }
}

def ajustesContasCorrentesSaldoInicial = { param , mascara = null -> 
    reordenacaoComponentes = { params -> 
            reordena = { p ->
                params.put('novoContaCorrente' , [])
                if(p.posicao == params.contaCorrente.posicao.min()){
                    params.novoContaCorrente.add(p)
                    params.contaCorrente.eachWithIndex{ el,idx -> 
                        list = el.clone()
                        list['posicao'] += 1
                        params.novoContaCorrente.add(list)
                    }
                    params.put('contaCorrente' , params.novoContaCorrente)  
                    // objContaCorrente = params.novoContaCorrente
                }else if(params.contaCorrente.posicao.max() < p.posicao){
                    params.contaCorrente.add(p)
                    // objContaCorrente = params.contaCorrente
                }else{
                    params.contaCorrente.findAll{it.posicao < p.posicao}.each{params.novoContaCorrente.add(it)}
                    params.novoContaCorrente.add(p)
                    params.contaCorrente.findAll{it.posicao >= p.posicao}.eachWithIndex{ el,idx -> 
                        list = el.clone()
                        list['posicao'] += 1
                        params.novoContaCorrente.add(list)
                    }
                    params.put('contaCorrente' , params.novoContaCorrente) 
                    // objContaCorrente = param.novoContaCorrente
                }
            }

            for(alt in params.alteracoes.sort{it.posicao}){
                reordena(alt)
            }
            return params.contaCorrente
    }

    atualizaComponentes = { params -> 
        // imprimir "Função Atualiza Componentes : ${params}" 
        for(it in params.atualizacoes){
            if(it.index == -1) {
                continue ; // ? sem indice correto agente passar para a próxima atualização
            }
            // imprimir "it >> ${it}"
            params.contaCorrente[it.index].put('propriedade',it.propriedade)
            params.contaCorrente[it.index].put('valor',it.valor)
        }
        // imprimir "Função Atualiza Componentes - Saída : ${params.contaCorrente}"
    }
    def objContaCorrente = param.componentes.sort{it.posicao}.collect{[
        "posicao" : it.posicao,
        "propriedade" : it.propriedade,
        "valor" : it.valor
    ]}
    
    if(param.lote == contasCorrentesLotes.SICONFI.lote){ //* SICONFI
        /*
        * sequencia da rotina de ajustes de contas correntes
        * 1 - verifica as contas que devem ser desconsideradas a geração de contas correntes do siconfi
        * 2 - verifica as contas que tiveram troca de conta corrente e reajusta o conta corrente
        * 3 - verifica os ajustes que os contas correntes tiveram e ajusta a reodenação e adição de componentes, além de ajustes no conteudo dos componentes com base em de x para de negócio.
        */
        if(relacionamentosContasCorrentesSICONFI().contasDescarteContaCorrente(mascara)){
            return [abort : true]
        }else if(mascara =~ /^1138199.*/){
            if(param.descricao == contasCorrentesLotes.SICONFI.contasCorrentes.atributoSuperavit){
                index = objContaCorrente.findIndexOf{it.propriedade == contasCorrentesLotes.SICONFI.componentes.atributo}
                if(index == -1){ return objContaCorrente} //? se ele não achar o componente que está sendo pedido ele simplesmente retorna o conta corrente atual, sem alteração nenhuma.
                // atualizaComponentes(
                //     "contaCorrente" : objContaCorrente,
                //     "atualizacoes" : [
                //         ["index": index ,
                //         "propriedade" : contasCorrentesLotes.SICONFI.componentes.fonteDestinacao,
                //         "valor" : relacionamentosContasCorrentesSICONFI().fonteDestinacao(objContaCorrente[index].valor)]
                // ])
                reordenacaoComponentes(
                    "contaCorrente" : objContaCorrente,
                    "alteracoes" : [
                        ["posicao": 2,
                         "propriedade" : contasCorrentesLotes.SICONFI.componentes.fonteDestinacao,
                         "valor" : ""],
                        ["posicao": 3,
                         "propriedade" : contasCorrentesLotes.SICONFI.componentes.codigoExecucaoOrcamentaria,
                         "valor" : ""]
                ])
                return [
                    "lote" : contasCorrentesLotes.SICONFI.lote, 
                    "descricao" : contasCorrentesLotes.SICONFI.contasCorrentes.financeiroPorFonte , 
                    "componentes" : objContaCorrente
                ]
            }
        }else if(param.descricao == contasCorrentesLotes.SICONFI.contasCorrentes.financeiroPorFonte){
            index = objContaCorrente.findIndexOf{it.propriedade == contasCorrentesLotes.SICONFI.componentes.fonteDestinacao}
            if(index == -1){ return objContaCorrente} //? se ele não achar o componente que está sendo pedido ele simplesmente retorna o conta corrente atual, sem alteração nenhuma.
            reordenacaoComponentes(
                "contaCorrente" : objContaCorrente,
                "alteracoes" : [
                    ["posicao": (objContaCorrente.posicao.max() + 1),
                     "propriedade" : contasCorrentesLotes.SICONFI.componentes.codigoExecucaoOrcamentaria,
                     "valor" : relacionamentosContasCorrentesSICONFI().codigoExecucaoOrcamentaria(objContaCorrente[index].valor)]
                ]
            )
            // imprimir "Validação Saída : ${relacionamentosContasCorrentesSICONFI().fonteDestinacao(objContaCorrente[index].valor)}"
            atualizaComponentes(
                "contaCorrente" : objContaCorrente,
                "atualizacoes" : [
                    ["index": index ,
                     "propriedade" : contasCorrentesLotes.SICONFI.componentes.fonteDestinacao,
                     "valor" : relacionamentosContasCorrentesSICONFI().fonteDestinacao(objContaCorrente[index].valor)]
            ])
            return ["lote" : param.lote , "descricao" : param.descricao , "componentes" : objContaCorrente]
        }else if(param.descricao == contasCorrentesLotes.SICONFI.contasCorrentes.fonteRecurso){
            index = objContaCorrente.findIndexOf{it.propriedade == contasCorrentesLotes.SICONFI.componentes.fonteDestinacao}
            if(index == -1){ return objContaCorrente} //? se ele não achar o componente que está sendo pedido ele simplesmente retorna o conta corrente atual, sem alteração nenhuma.
            reordenacaoComponentes(
                "contaCorrente" : objContaCorrente,
                "alteracoes" : [
                    ["posicao": (objContaCorrente.posicao.max() + 1),
                     "propriedade" : contasCorrentesLotes.SICONFI.componentes.codigoExecucaoOrcamentaria,
                     "valor" : relacionamentosContasCorrentesSICONFI().codigoExecucaoOrcamentaria(objContaCorrente[index].valor)]
                ]
            )
            atualizaComponentes(
                "contaCorrente" : objContaCorrente,
                "atualizacoes" : [
                    ["index": index ,
                     "propriedade" : contasCorrentesLotes.SICONFI.componentes.fonteDestinacao,
                     "valor" : relacionamentosContasCorrentesSICONFI().fonteDestinacao(objContaCorrente[index].valor)]
            ])
            return ["lote" : param.lote , "descricao" : param.descricao , "componentes" : objContaCorrente]
        }else if(param.descricao == contasCorrentesLotes.SICONFI.contasCorrentes.celulaReceita){//* 6-Celula Receita
            index = objContaCorrente.findIndexOf{it.propriedade == contasCorrentesLotes.SICONFI.componentes.fonteDestinacao}
            if(index == -1){ return objContaCorrente} //? se ele não achar o componente que está sendo pedido ele simplesmente retorna o conta corrente atual, sem alteração nenhuma.
            atualizaComponentes(
                "contaCorrente" : objContaCorrente,
                "atualizacoes" : [
                    ["index": objContaCorrente.findIndexOf{it.propriedade == contasCorrentesLotes.SICONFI.componentes.complementoFonteDestinacao},
                     "propriedade" : contasCorrentesLotes.SICONFI.componentes.codigoExecucaoOrcamentaria,
                     "valor" : relacionamentosContasCorrentesSICONFI().codigoExecucaoOrcamentaria(objContaCorrente[index].valor)],
                    ["index": index ,
                     "propriedade" : contasCorrentesLotes.SICONFI.componentes.fonteDestinacao,
                     "valor" : relacionamentosContasCorrentesSICONFI().fonteDestinacao(objContaCorrente[index].valor)]
            ])
            return ["lote" : param.lote , "descricao" : param.descricao , "componentes" : objContaCorrente]
        }else if(param.descricao == contasCorrentesLotes.SICONFI.contasCorrentes.celulaDespesa){//* 7-Celula Despesa 
            index = objContaCorrente.findIndexOf{it.propriedade == contasCorrentesLotes.SICONFI.componentes.fonteDestinacao}
            if(index == -1){ return objContaCorrente} //? se ele não achar o componente que está sendo pedido ele simplesmente retorna o conta corrente atual, sem alteração nenhuma.
            atualizaComponentes(
                "contaCorrente" : objContaCorrente,
                "atualizacoes" : [
                    ["index": objContaCorrente.findIndexOf{it.propriedade == contasCorrentesLotes.SICONFI.componentes.complementoFonteDestinacao},
                     "propriedade" : contasCorrentesLotes.SICONFI.componentes.codigoExecucaoOrcamentaria,
                     "valor" : relacionamentosContasCorrentesSICONFI().codigoExecucaoOrcamentaria(objContaCorrente[index].valor)],
                    ["index": index ,
                     "propriedade" : contasCorrentesLotes.SICONFI.componentes.fonteDestinacao,
                     "valor" : relacionamentosContasCorrentesSICONFI().fonteDestinacao(objContaCorrente[index].valor)]
            ])
            return ["lote" : param.lote , "descricao" : param.descricao , "componentes" : objContaCorrente]
        }else if(param.descricao == contasCorrentesLotes.SICONFI.contasCorrentes.restosPagar){//* 9-Restos Pagar 
            index = objContaCorrente.findIndexOf{it.propriedade == contasCorrentesLotes.SICONFI.componentes.fonteDestinacao}
            if(index == -1){ return objContaCorrente} //? se ele não achar o componente que está sendo pedido ele simplesmente retorna o conta corrente atual, sem alteração nenhuma.
            atualizaComponentes(
                "contaCorrente" : objContaCorrente,
                "atualizacoes" : [
                    ["index": objContaCorrente.findIndexOf{it.propriedade == contasCorrentesLotes.SICONFI.componentes.complementoFonteDestinacao},
                     "propriedade" : contasCorrentesLotes.SICONFI.componentes.codigoExecucaoOrcamentaria,
                     "valor" : relacionamentosContasCorrentesSICONFI().codigoExecucaoOrcamentaria(objContaCorrente[index].valor)],
                    ["index": index ,
                     "propriedade" : contasCorrentesLotes.SICONFI.componentes.fonteDestinacao,
                     "valor" : relacionamentosContasCorrentesSICONFI().fonteDestinacao(objContaCorrente[index].valor)]
            ])
            return ["lote" : param.lote , "descricao" : param.descricao , "componentes" : objContaCorrente]
        }else{
            return ["lote" : param.lote , "descricao" : param.descricao , "componentes" : objContaCorrente]
        }
    // }else if(param.lote == contasCorrentesLotes.eSfinge.lote){ //* e-Sfinge
    }else{
        return ["lote" : param.lote , "descricao" : param.descricao , "componentes" : objContaCorrente]
    }
}

/* 
* OBS : para o saldo inicial teremos um comportamento diferente, visto que ele possui apenas uma conta por lançamento,
* vamos gerar um arquivo unico com apenas uma númeração de lançamento e o back vai trabalhar identificando que esse arquivo é de saldo inicial
* com isso ele mesmo vai fazer o processo de inserção dos lancamento por meio do arquivo de itens.
*/

def newMapLancto = [:] // mapa que irá armazenar os lancamentos de saldo inicial
def newMapItens = [:] // map dos itens do lancamento
def final  mascaras = ['1','2'] // inicio das mascara analiticas que transferem saldo
def final historicoLancamento1 = "Início de exercício: inscrição de saldos iniciais remanescentes do exercício anterior (etapa 3)."
def final historicoLancamento2 = "Início de exercício: inscrição de saldos iniciais remanescentes do exercício anterior (etapa 4)."

// DADOS DO LANCAMENTO
// TODO : Voltar aqui e olhar o leiaute do Deny sobre a estrutura dos arquivos csv
newMapLancto[codigoLancamento] = [
        codigoLancamento : codigoLancamento ,
        historico : historicoLancamento1
]


def criterioFonte = "conta.tipo = 'A' and "
criterioFonte += getFilterContas(mascaras)
// criterioFonte += "conta.id = 4928537"

def mapPlanoContas = EncerramentoUtil.getContasContabeis([exercicio : exercicio , entidade : entidade ]) // busca o plano de contas para o exercicio novo..

def param = [
        exercicio : (exercicio-1) ,
        entidadeId : entidade ,
        configuracaoPlanoContasId : idPlanoContasAnt,
        dataInicial : "$exercicioAnt-01-01",
        dataFinal :  "$exercicioAnt-12-31"
        // dataFinal :  "$exercicioAnt-11-28" //! devolver a data original aqui
]
def fonteBalancete = Dados.contabilidade.v1.balanceteDinamico.busca(
    campos: "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), saldoAtual" , 
    criterio : criterioFonte, 
    parametros : param , 
    ordenacao : "conta.mascara asc"
);

def listContaFiltro = []
countItemLancto = 0
for(fonte in fonteBalancete) {
    if(desconsideraContasContabeisSaldosIniciais(fonte.conta.mascara)){
        continue ; // as contas que começam com as mascaras de exceção não serão levadas
    } 
    if (fonte.saldoAtual == 0.00){
        continue ;
    }
    if(mapPlanoContas[fonte.conta.mascara]){// TODO : De x Para de contas, para aquelas que tiverem saldo porem foram excluidas para o novo exercicio.
        listContaFiltro.add(fonte.conta.id)
    }else{
        imprimir ">> Conta deve possuir De x Para -> ".concat(fonte.conta.mascara) // TODO : Fazer um componente com de x para das contas
        continue;
    }
}

// buscando as configurações dos contas correntes
def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio)
def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio)



for(pagina in listContaFiltro.collate(150)){
    criterioFonte = "conta.tipo = 'A' and "
    criterioFonte += "conta.id in (${pagina.join(',')})" 
    // imprimir "criterioFonte : $criterioFonte"
    fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteComSaldo.busca(
        campos: "conta(id, mascara, mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual)" , 
        criterio : criterioFonte, 
        parametros : param , 
        ordenacao : "conta.mascara asc");

    def countContaCorrente = 0

    for(fonte in fonteBalancete){
        if(desconsideraContasContabeisSaldosIniciais(fonte.conta.mascara)){ //? contas que não terão seus saldos levados
            continue; 
        }
        if(mapPlanoContas[fonte.conta.mascara]){//? verifica se a conta existe no novo plano de contas
            if(mapPlanoContas[fonte.conta.mascara].tipo == "SINTETICO"){ //* se a conta existir e for sinteica não efetua lançamento, isso vai deixar o lançamento inconsistende na etapa de efetivação.
                imprimir "[ERRO] - A conta ${fonte.conta.mascara} possui tipo Sintetico para o novo plano de contas." 
                continue;
            }
            def idContaSaldoInicial = mapPlanoContas[fonte.conta.mascara].id
            def mapContaCorrente = [:]

            def query = fonte.contasCorrentes
                .findAll{it.saldoAtual.abs() != 0.00}
                .findAll{it.contaCorrente.lote == contasCorrentesLotes.PCASP.lote && 
                        it.contaCorrente.descricao == contasCorrentesLotes.PCASP.contasCorrentes.indicadorSuperavit}
            def isSaldoAtributoPF = (query.contaCorrente.size() >= 2) //? pode não atender se na base tiver 'P' e também 'p' (maiusculo e minusculo)
            // if(query.contaCorrente.size() >= 2){ //! utilizar essa parte da rotina se somente o filtro size() >= 2 não atender
            //     def queryAtributo = query.contaCorrente.componentes.flatten().findAll{
            //         it.propriedade == contasCorrentesLotes.PCASP.componentes.atributo
            //     }.valor
            // }
            if(!isSaldoAtributoPF){
                continue; // ? esse lanlçamento já foi feito na fase 1, desconsiderar a conta aqui.
            }
            //? gerando os itens dos lançamentos
            def listAtributoP = []
            def listAtributoF = [] 
            // ? define o lançamento primeiro conforme requisito.
            fonte.contasCorrentes 
                .findAll{it.saldoAtual.abs() != 0.00}
                .findAll{it.contaCorrente.lote == contasCorrentesLotes.PCASP.lote && it.contaCorrente.descricao == contasCorrentesLotes.PCASP.contasCorrentes.indicadorSuperavit}
                .each{ el -> 
                    countItemLancto++
                    if(el.contaCorrente.componentes.findAll{it.valor == "P"}){
                        listAtributoP.add(el)
                        key = ["idConta" : idContaSaldoInicial , "atributo" : "P"]
                        newMapItens[key] = [
                                codigoItem : countItemLancto,
                                codigoLancto : codigoLancamento ,
                                codigoConta : idContaSaldoInicial ,
                                tipo : (el.saldoAtual > 0) ? "D" : "C" ,
                                valor : BigDecimal.valueOf(el.saldoAtual.abs()),
                                mascaraFormatada : fonte.conta.mascaraFormatada,
                                idContaAnt : fonte.conta.id,
                                historico : historicoLancamento2,
                                lanctoItemContaCorrente : [:]
                        ]
                    }else{
                        listAtributoF.add(el)
                        key = ["idConta" : idContaSaldoInicial , "atributo" : "F"]
                        newMapItens[key] = [
                            codigoItem : countItemLancto,
                            codigoLancto : codigoLancamento ,
                            codigoConta : idContaSaldoInicial ,
                            tipo : (el.saldoAtual > 0) ? "D" : "C" ,
                            valor : BigDecimal.valueOf(el.saldoAtual.abs()),
                            mascaraFormatada : fonte.conta.mascaraFormatada,
                            idContaAnt : fonte.conta.id,
                            historico : historicoLancamento1,
                            lanctoItemContaCorrente : [:]
                        ]
                    }
                }
            //* dados do atributo P
            listAtributoP += fonte.contasCorrentes 
                            .findAll{it.saldoAtual.abs() != 0.00}
                            .findAll{ 
                                (it.contaCorrente.lote == contasCorrentesLotes.SICONFI.lote && it.contaCorrente.descricao in [contasCorrentesLotes.SICONFI.contasCorrentes.financeiroPorFonteMaisDivida,
                                                                                                                            contasCorrentesLotes.SICONFI.contasCorrentes.financeiroPorFonte]) || 
                                (it.contaCorrente.lote == contasCorrentesLotes.eSfinge.lote && it.contaCorrente.descricao != contasCorrentesLotes.eSfinge.contasCorrentes.empenho) || 
                                (it.contaCorrente.lote == contasCorrentesLotes.Gerencial.lote && it.contaCorrente.descricao == contasCorrentesLotes.Gerencial.contasCorrentes.dividaFundada)
                            }
            imprimir "${fonte.conta.mascara} >> listAtributoP : ${JSON.escrever(listAtributoP)}"
            //* dados do atributo F
            listAtributoF += fonte.contasCorrentes 
                            .findAll{it.saldoAtual.abs() != 0.00}
                            .findAll{
                                (it.contaCorrente.lote == contasCorrentesLotes.Gerencial.lote && it.contaCorrente.descricao != contasCorrentesLotes.Gerencial.contasCorrentes.dividaFundada) ||
                                (it.contaCorrente.lote == contasCorrentesLotes.eSfinge.lote && it.contaCorrente.descricao == contasCorrentesLotes.eSfinge.contasCorrentes.empenho) ||
                                (it.contaCorrente.lote == contasCorrentesLotes.SICONFI.lote && it.contaCorrente.descricao in [contasCorrentesLotes.SICONFI.contasCorrentes.financeiroPorFonteMaisDivida,
                                                                                                                            contasCorrentesLotes.SICONFI.contasCorrentes.financeiroPorFonte]) 
                            }
            imprimir "${fonte.conta.mascara} >> listAtributoF : ${JSON.escrever(listAtributoF)}"



            for (cc in listAtributoP) { //? retira do filtro todos os contas correntes com saldo ZERO
                if(cc.contaCorrente.componentes.findAll{it.propriedade == 'Atributo' && it.valor != "P"}){ continue } //? existem contas correntes que tem o atributo na sua chave, estamos elimiando isso pois no findAll não conseguimos eliminar visto que ele está dentro da arvore componentes
                // imprimir "Contas Correntes : ${cc.contaCorrente}"
                def configuracoesContaCorrente = ajustesContasCorrentesSaldoInicial(cc.contaCorrente,fonte.conta.mascara)
                if(configuracoesContaCorrente?.abort?:false){
                    continue ; //? validação de contas que não devem ter seu saldo de determinado conta correntes remanejado para o novo exercício.
                }
                // imprimir "old_contaCorrente : ${cc.contaCorrente}"
                // imprimir "new_configuracoesContaCorrente : ${configuracoesContaCorrente}"
                try{
                    key = ["idConta" : idContaSaldoInicial , "atributo" : "P"]
                    def componentes =  configuracoesContaCorrente.componentes.collect{[
                        codigo: newMapConfigComponente[[lote: configuracoesContaCorrente.lote, descricao: configuracoesContaCorrente.descricao, componente: it.propriedade]]?.idComponente ?: null,
                        valor : it.valor
                    ]}
                    def idConfiguracao = newMapConfig[[lote: configuracoesContaCorrente.lote, descricao: configuracoesContaCorrente.descricao]]?.idConfiguracao ?: null //? buscando a configuração do conta corrente
                    if(componentes.findAll{!it.codigo}.size() > 0){ //? gerando log de componentes com problemas
                        imprimir "[ERRO] O conta ${fonte.conta.mascara} possui o conta correntes ${configuracoesContaCorrente.descricao}(${configuracoesContaCorrente.lote}) com problemas. Conteúdo : ${componentes.valor.join("|")}"
                    }/*else{
                        imprimir "[SUCESSO] O conta ${fonte.conta.mascara} possui o conta correntes ${configuracoesContaCorrente.descricao}(${configuracoesContaCorrente.lote}) com problemas. Conteúdo : ${componentes.valor.join("|")}"
                    }*/
                    tipoLancto = ((cc.saldoAtual > 0) ? "D" : "C")
                    if(newMapItens[key].lanctoItemContaCorrente[idConfiguracao]){
                        countContaCorrente++
                        list = newMapItens[key].lanctoItemContaCorrente[idConfiguracao].contaCorrente
                        list.add("codigo"        : countContaCorrente,
                                 "idConfiguracao": idConfiguracao,
                                 "tipo"          : tipoLancto,
                                 "valor"         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                                 "componentes"   : componentes)
                        newMapItens[key].lanctoItemContaCorrente[idConfiguracao] << [contaCorrente: list]
                    } else {
                        countContaCorrente++
                        list = []
                        list.add("codigo"        : countContaCorrente,
                                 "idConfiguracao": idConfiguracao,
                                 "tipo"          : tipoLancto,
                                 "valor"         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                                 "componentes"   : componentes)
                        newMapItens[key].lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
                    }
                }catch(e){
                    imprimir "#ERRO - ${fonte.conta.mascara} - ${cc.contaCorrente.descricao} - ${cc.contaCorrente.lote}"
                }
            }

            for (cc in listAtributoF) { //? retira do filtro todos os contas correntes com saldo ZERO
                if(cc.contaCorrente.componentes.findAll{it.propriedade == 'Atributo' && it.valor != "F"}){ continue } //? existem contas correntes que tem o atributo na sua chave, estamos elimiando isso pois no findAll não conseguimos eliminar visto que ele está dentro da arvore componentes
                // imprimir "Contas Correntes : ${cc.contaCorrente}"
                def configuracoesContaCorrente = ajustesContasCorrentesSaldoInicial(cc.contaCorrente,fonte.conta.mascara)
                if(configuracoesContaCorrente?.abort?:false){
                    continue ; //? validação de contas que não devem ter seu saldo de determinado conta correntes remanejado para o novo exercício.
                }
                // imprimir "old_contaCorrente : ${cc.contaCorrente}"
                // imprimir "new_configuracoesContaCorrente : ${configuracoesContaCorrente}"
                try{
                    key = ["idConta" : idContaSaldoInicial , "atributo" : "F"]
                    def componentes =  configuracoesContaCorrente.componentes.collect{[
                        codigo: newMapConfigComponente[[lote: configuracoesContaCorrente.lote, descricao: configuracoesContaCorrente.descricao, componente: it.propriedade]]?.idComponente ?: null,
                        valor : it.valor
                    ]}
                    imprimir '1'
                    def idConfiguracao = newMapConfig[[lote: configuracoesContaCorrente.lote, descricao: configuracoesContaCorrente.descricao]]?.idConfiguracao ?: null //? buscando a configuração do conta corrente
                    if(componentes.findAll{!it.codigo}.size() > 0){ //? gerando log de componentes com problemas
                        imprimir "[ERRO] O conta ${fonte.conta.mascara} possui o conta correntes ${configuracoesContaCorrente.descricao}(${configuracoesContaCorrente.lote}) com problemas. Conteúdo : ${componentes.valor.join("|")}"
                    }/*else{
                        imprimir "[SUCESSO] O conta ${fonte.conta.mascara} possui o conta correntes ${configuracoesContaCorrente.descricao}(${configuracoesContaCorrente.lote}) com problemas. Conteúdo : ${componentes.valor.join("|")}"
                    }*/
                    imprimir '2'
                    tipoLancto = ((cc.saldoAtual > 0) ? "D" : "C")
                    if(newMapItens[key].lanctoItemContaCorrente[idConfiguracao]){
                        countContaCorrente++
                        list = newMapItens[key].lanctoItemContaCorrente[idConfiguracao].contaCorrente
                        list.add("codigo"        : countContaCorrente,
                                 "idConfiguracao": idConfiguracao,
                                 "tipo"          : tipoLancto,
                                 "valor"         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                                 "componentes"   : componentes)
                        newMapItens[key].lanctoItemContaCorrente[idConfiguracao] << [contaCorrente: list]
                    } else {
                        countContaCorrente++
                        list = []
                        list.add("codigo"        : countContaCorrente,
                                 "idConfiguracao": idConfiguracao,
                                 "tipo"          : tipoLancto,
                                 "valor"         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                                 "componentes"   : componentes)
                        newMapItens[key].lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
                    }
                    imprimir '3'
                }catch(e){
                    imprimir "#ERRO - ${fonte.conta.mascara} - ${cc.contaCorrente.descricao} - ${cc.contaCorrente.lote}"
                }
            }
        }else { // TODO : fazer o de x para de contas aqui
            imprimir ">> Conta deve possuir De x Para -> ".concat(fonte.conta.mascara)
        }
    }
}

// alimentando o map com os itens
newMapLancto[codigoLancamento] << [
        saldoInicial : newMapItens
]


metadados = []
def arrLancamentoItens = [] // variavel que irá armazenar os registros todos de itens para lancamento a serem gerados.
for(lancamento in newMapLancto) {
    for (lanctoItem in lancamento.value.saldoInicial) {
        arrLancamentoItens << [
                codigoItem  : lanctoItem.value.codigoItem,
                tipo        : lanctoItem.value.tipo,
                valor       : Numeros.arredonda(lanctoItem.value.valor.abs(), 2),
                codigoConta : lanctoItem.value.codigoConta,
                historico   : lanctoItem.value.historico
        ]
    }
}

def countArqItens = arrLancamentoItens.collate(1000).size()
def countRegArqItens = arrLancamentoItens.size()
count = 0 
for(itensArq in arrLancamentoItens.collate(1000)){
    count++
    arqItem = ArquivoUtil.arquivoItem(ArquivoUtil.itensArquivoNome(),count) 
    ArquivoUtil.cabecalhoItensSaldoInicial(arqItem.arquivo)
    metadados << [ arquivo : arqItem.nome, tipo : "ITENS"]
    for(item in itensArq) {
        ArquivoUtil.escreverArquivo([
            elementos : item,
            arquivo : arqItem.arquivo
        ])
    }
    Resultado.arquivo(arqItem.arquivo)
}

arrContaCorrente = []
for(lancamento in newMapLancto) {
    for (lanctoItem in lancamento.value.saldoInicial) {
        for(lanctoCC in lanctoItem.value.lanctoItemContaCorrente) {
            for(contaCorrente in lanctoCC.value.contaCorrente) {
                arrContaCorrente << [
                        codigo        : contaCorrente.codigo,
                        codigoItem    : lanctoItem.value.codigoItem,
                        idConfiguracao: contaCorrente.idConfiguracao,
                        tipo          : contaCorrente.tipo,
                        valor         : contaCorrente.valor.abs(),
                        componentes   : contaCorrente.componentes
                ]
            }
        }
    }
}

def countArqContaCorrente = arrContaCorrente.collate(1000).size()
def countRegArqContaCorrente = arrContaCorrente.size()
count = 0
for(contaCorrente in arrContaCorrente.sort{it.codigo}.collate(1000)){
    count++
    arqContaCorrente = ArquivoUtil.arquivoContaCorrente(ArquivoUtil.contasCorrentesArquivoNome(),count)
    ArquivoUtil.cabecalhoContasCorrentesSaldoInicial(arqContaCorrente.arquivo)
    metadados << [ arquivo : arqContaCorrente.nome, tipo : "CONTAS_CORRENTES"]
    for(item in contaCorrente) {
        ArquivoUtil.escreverArquivo([
                elementos : item,
                arquivo : arqContaCorrente.arquivo
        ])
    }
    Resultado.arquivo(arqContaCorrente.arquivo)
}

def ARRAY_ARQUIVOS = []
for(i in metadados) ARRAY_ARQUIVOS.add(["arquivo" : i.arquivo,"tipo" : i.tipo]);
def ARRAY_JSON = [
    "versao" : 1,
    "arquivos" : ARRAY_ARQUIVOS,
    "quantidadeArquivos" : (countArqContaCorrente + countArqItens), 
    "quantidadeArquivosItens" : countArqItens, 
    "quantidadeArquivosContasCorrentes" : countArqContaCorrente, 
    "exercicio" : exercicio, 
    "configuracaoPlanoContas" : idPlanoContas, 
    "fase" : idFase, 
    "protocolo" : protocolo
]

arqJSON = Arquivo.novo('Metadados.json','txt')
arqJSON.escrever(JSON.escrever(ARRAY_JSON))
Resultado.arquivo(arqJSON)


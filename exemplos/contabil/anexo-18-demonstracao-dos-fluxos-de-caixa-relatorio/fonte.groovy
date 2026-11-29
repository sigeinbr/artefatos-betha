utilitarios = Scripts.utilitarios_contabil_cloud.importar();
utilitarioCadastral = importar "bth.contabil.utilitarios.auxiliar.cadastral";
siaficIdentificacao = utilitarios.siaficIdentificacao();

def consolidado = parametros.consolidado.selecionado.valor
def entidade  = []
if(consolidado == "N") {
    entidade = parametros?.entidade?.selecionados?.valor?:null
    if(entidade == null){ for(idEntidade in Dados.contabilidade.v1.entidades.busca(campos: "id")){ entidade << idEntidade.id} }
}else{
    for(idEntidade in Dados.contabilidade.v1.entidades.busca(campos: "id")){ entidade << idEntidade.id}
}

listaEntidade = []
listaEntidade = entidade.collect { it.toString() }

def exercicio = parametros.exercicio.valor;
def mes = parametros.mes.selecionado.valor;
def assinatura = parametros?.assinatura?.selecionado?.valor?:null;
def isAnalitico = ((parametros.modelo.selecionado.valor in ["A","Q"]) ? true : false)
def entidadeParam = entidade.join(',')
def isExercicioAnt = (parametros.exibirExercicio.selecionado.valor == "N") ? false : true;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null;

/* INICIO DAS ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)
/* FIM DAS ASSINATURAS */

// função que vai colocar propriedades ao texto do relatório - @ esse estilo só funciona com a fonte arial
def textReport = { param ->
    tag = "<style"
    if(param?.negrito?:false){
        tag += " isBold='true'"
    }
    if(param?.italico?:false){
        tag += "  isItalic='true'"
    }
    if(param?.underline?:false){
        tag += "  isUnderline='true'"
    }
    if(param?.riscado?:false){
        tag += " isStrikeThrough='true'"
    }
    if(param?.cor?:false){
        tag += " forecolor='$param.cor'"
    }
    if(param?.tamanho?:false){
        retorno += " size='$param.tamanho'"
    }
    if(param?.numero?:false){
        descricao = String.valueOf(Numeros.arredonda(BigDecimal.valueOf(param.desc), 2) + 0.00).replace('.',',')
        pulo = 6
        for(def i = 0; i < descricao.length(); i++){
            if(descricao.length() - pulo > 0){
                esquerda = descricao.esquerda(descricao.length() - pulo)
                direita = descricao.direita(pulo)
                descricao = esquerda + '.' + direita
                pulo += 4
            }
        }
        descricao = descricao.replace('-.','-')
        param['desc'] = descricao
    }
    tag += ">"

    return tag.concat(param.desc).concat("</style>")
}

// funções de classificação do relatório
def isTransfUniao = { param ->
    if(param.expressao(~/^..2[02]/).encontrouPadrao()){
        return true
    }
    return false
}
def isTransfEstado = { param ->
    if(param.expressao(~/^..3[01256]/).encontrouPadrao()){
        return true
    }
    return false
}
def isTransfMunicipio = { param ->
    if(param.expressao(~/^..4[01256]/).encontrouPadrao()){
        return true
    }
    return false
}
def isTransfOutras = { param ->
    if(param.expressao(~/^..[5678]0/).encontrouPadrao()){
        return true
    }
    return false
}
def isIntra = { param ->
    if(param.expressao(~/^..91/).encontrouPadrao()){
        return true
    }
    return false
}
//* @CON-145516: Despesas de consórcio 4.4.71 (Investimentos - Transferências a Consórcios Públicos) passam a compor a linha 'Transferências concedidas'
def isConsorcioInvestimento = { param ->
    if(param.expressao(~/^4471/).encontrouPadrao()){
        return true
    }
    return false
}


def setViewDespesa = { param ->
    def newMap = param.newMap
    switch (param){
    //FLUXOS DE CAIXA DAS ATIVIDADES OPERACIONAIS
    //Juros e encargos da dívida
        case {it -> it.natureza.expressao(~/^32..2[135]|^46..7[345]/).encontrouPadrao() && !isTransfUniao(it.natureza) && !isTransfEstado(it.natureza) && !isTransfMunicipio(it.natureza) && !isTransfOutras(it.natureza) && !isIntra(it.natureza) && !it.subFuncao.expressao(~/^84[25]/).encontrouPadrao()}:
            newMap["DESP"] << [jurosCorrMonetariaDividaInterna: newMap["DESP"].jurosCorrMonetariaDividaInterna + param.valor ] ; break; //Juros e Correção Monetária da Dívida Interna
        case {it -> it.natureza.expressao(~/^32..2[135]|^46..7[345]/).encontrouPadrao() && !isTransfUniao(it.natureza) && !isTransfEstado(it.natureza) && !isTransfMunicipio(it.natureza) && !isTransfOutras(it.natureza) && !isIntra(it.natureza) && it.subFuncao.expressao(~/^84[25]/).encontrouPadrao()}:
            newMap["DESP"] << [jurosCorrMonetariaDividaExterna: newMap["DESP"].jurosCorrMonetariaDividaExterna + param.valor ]; break; //Juros e Correção Monetária da Dívida Externa
        case {it -> it.natureza.expressao(~/^32/).encontrouPadrao() && !isTransfUniao(it.natureza) && !isTransfEstado(it.natureza) && !isTransfMunicipio(it.natureza) && !isTransfOutras(it.natureza) && !isIntra(it.natureza)}:
            newMap["DESP"] << [outrosEncargosDivida: newMap["DESP"].outrosEncargosDivida + param.valor ]; break; //   Outros Encargos da Dívida
    //FLUXOS DE CAIXA DAS ATIVIDADES OPERACIONAIS
    //Transferências correntes concedidas
    //Intergovernamentais
        case {it -> isTransfUniao(it.natureza)}:
            newMap["DESP"] << [interGovUniao: newMap["DESP"].interGovUniao + param.valor ]; break; // a União
        case {it -> isTransfEstado(it.natureza)}:
            newMap["DESP"] << [interGovEstadosDF: newMap["DESP"].interGovEstadosDF + param.valor ]; break; //a Estados e Distrito Federal
        case {it -> isTransfMunicipio(it.natureza)} :
            newMap["DESP"] << [interGovMunicipios: newMap["DESP"].interGovMunicipios + param.valor ]; break; //a Municípios
        case {it -> isIntra(it.natureza)}:
            newMap["DESP"] << [interGovernamentais: newMap["DESP"].interGovernamentais + param.valor ]; break; //Intragovernamentais
        case {it -> isTransfOutras(it.natureza)}:
            newMap["DESP"] << [interGovOutrasTransfConcedidas: newMap["DESP"].interGovOutrasTransfConcedidas + param.valor ]; break; //Outras transferências concedidas
        //* @CON-145516: 4.4.71 deixa de compor 'Outros desembolsos de investimentos' e passa para 'Transferências concedidas' (Outras transferências concedidas)
        case {it -> isConsorcioInvestimento(it.natureza)}:
            newMap["DESP"] << [interGovOutrasTransfConcedidas: newMap["DESP"].interGovOutrasTransfConcedidas + param.valor ]; break; //Outras transferências concedidas
    //FLUXOS DE CAIXA DAS ATIVIDADES DE INVESTIMENTO
    //Desembolsos
        case {it -> it.natureza.expressao(~/^44..(5[12]|6[1345])|^45..(5[12]|6[1345])/).encontrouPadrao() && !isTransfUniao(it.natureza) && !isTransfEstado(it.natureza) && !isTransfMunicipio(it.natureza) && !isTransfOutras(it.natureza) && !isIntra(it.natureza)}:
            newMap["DESP"] << [desembolsoAquisicaoAtivoNaoCirculante: newMap["DESP"].desembolsoAquisicaoAtivoNaoCirculante + param.valor ]; break; //Aquisição de ativo não circulante
        case {it -> it.natureza.expressao(~/^45..66/).encontrouPadrao() && !isTransfUniao(it.natureza) && !isTransfEstado(it.natureza) && !isTransfMunicipio(it.natureza) && !isTransfOutras(it.natureza) && !isIntra(it.natureza)}:
            newMap["DESP"] << [desembolsoConcessaoEmprestimosFinanciamentos: newMap["DESP"].desembolsoConcessaoEmprestimosFinanciamentos + param.valor ]; break; //Concessão de empréstimos e financiamentos
        case {it -> it.natureza.expressao(~/^44|^45/).encontrouPadrao() && !isTransfUniao(it.natureza) && !isTransfEstado(it.natureza) && !isTransfMunicipio(it.natureza) && !isTransfOutras(it.natureza) && !isIntra(it.natureza)}:
            newMap["DESP"] << [desembolsoOutrosInvestimentos: newMap["DESP"].desembolsoOutrosInvestimentos + param.valor ]
            ; break; //Outros desembolsos de investimentos
    //FLUXOS DE CAIXA DAS ATIVIDADES DE FINANCIAMENTO
    //Desembolsos
        case {it -> it.natureza.expressao(~/^46..7[1267]]/).encontrouPadrao() && !isTransfUniao(it.natureza) && !isTransfEstado(it.natureza) && !isTransfMunicipio(it.natureza) && !isTransfOutras(it.natureza) && !isIntra(it.natureza)}:
            newMap["DESP"] << [desembolsoOutrosFinanciamentos: newMap["DESP"].desembolsoOutrosFinanciamentos + param.valor ]; break; //Outros desembolsos de financiamentos
        case {it -> it.natureza.expressao(~/^46/).encontrouPadrao() && !isTransfUniao(it.natureza) && !isTransfEstado(it.natureza) && !isTransfMunicipio(it.natureza) && !isTransfOutras(it.natureza) && !isIntra(it.natureza)}:
            newMap["DESP"] << [desembolsoAmortizacaoRefinanciamentoDivida: newMap["DESP"].desembolsoAmortizacaoRefinanciamentoDivida + param.valor ]; break; //Amortização /Refinanciamento da dívida
    //FLUXOS DE CAIXA DAS ATIVIDADES OPERACIONAIS
    //Pessoal e demais despesas
        case {it -> it.funcao == 1}:
            newMap["DESP"] << [despPessesoalLegislativa: newMap["DESP"].despPessesoalLegislativa + param.valor ]; break; //Legislativa
        case {it -> it.funcao == 2}:
            newMap["DESP"] << [despPessesoalJudiciaria: newMap["DESP"].despPessesoalJudiciaria + param.valor ]; break; //Judiciária
        case {it -> it.funcao == 3}:
            newMap["DESP"] << [despPessesoalEssencial: newMap["DESP"].despPessesoalEssencial + param.valor ]; break; //Essencial à Justiça
        case {it -> it.funcao == 4}:
            newMap["DESP"] << [despPessesoalAdministracao: newMap["DESP"].despPessesoalAdministracao + param.valor ]; break; //Administração
        case {it -> it.funcao == 5}:
            newMap["DESP"] << [despPessesoalDefesa: newMap["DESP"].despPessesoalDefesa + param.valor ]; break; //Defesa Nacional
        case {it -> it.funcao == 6}:
            newMap["DESP"] << [despPessesoalSeguranca: newMap["DESP"].despPessesoalSeguranca + param.valor ]; break; //Segurança Pública
        case {it -> it.funcao == 7}:
            newMap["DESP"] << [despPessesoalRelacoes: newMap["DESP"].despPessesoalRelacoes + param.valor ]; break; //Relações Exteriores
        case {it -> it.funcao == 8}:
            newMap["DESP"] << [despPessesoalAssistencia: newMap["DESP"].despPessesoalAssistencia + param.valor ]; break; //Assistência Social
        case {it -> it.funcao == 9}:
            newMap["DESP"] << [despPessesoalPrevidencia: newMap["DESP"].despPessesoalPrevidencia + param.valor ]; break; //   Previdência Social
        case {it -> it.funcao == 10}:
            newMap["DESP"] << [despPessesoalSaude: newMap["DESP"].despPessesoalSaude + param.valor ]; break; //   Saúde
        case {it -> it.funcao == 11}:
            newMap["DESP"] << [despPessesoalTrabalho: newMap["DESP"].despPessesoalTrabalho + param.valor ]; break; //   Trabalho
        case {it -> it.funcao == 12}:
            newMap["DESP"] << [despPessesoalEducacao: newMap["DESP"].despPessesoalEducacao + param.valor ]; break; //   Educação
        case {it -> it.funcao == 13}:
            newMap["DESP"] << [despPessesoalCultura: newMap["DESP"].despPessesoalCultura + param.valor ]; break; //   Cultura
        case {it -> it.funcao == 14}:
            newMap["DESP"] << [despPessesoalDireitos: newMap["DESP"].despPessesoalDireitos + param.valor ]; break; //   Direitos da Cidadania
        case {it -> it.funcao == 15}:
            newMap["DESP"] << [despPessesoalUrbanismo: newMap["DESP"].despPessesoalUrbanismo + param.valor ]; break; //   Urbanismo
        case {it -> it.funcao == 16}:
            newMap["DESP"] << [despPessesoalHabitacao: newMap["DESP"].despPessesoalHabitacao + param.valor ]; break; //   Habitação
        case {it -> it.funcao == 17}:
            newMap["DESP"] << [despPessesoalSaneamento: newMap["DESP"].despPessesoalSaneamento + param.valor ]; break; //   Saneamento
        case {it -> it.funcao == 18}:
            newMap["DESP"] << [despPessesoalGestao: newMap["DESP"].despPessesoalGestao + param.valor ]; break; //   Gestão Ambiental
        case {it -> it.funcao == 19}:
            newMap["DESP"] << [despPessesoalCiencia: newMap["DESP"].despPessesoalCiencia + param.valor ]; break; //   Ciência e Tecnologia
        case {it -> it.funcao == 20}:
            newMap["DESP"] << [despPessesoalAgricultura: newMap["DESP"].despPessesoalAgricultura + param.valor ]; break; //   Agricultura
        case {it -> it.funcao == 21}:
            newMap["DESP"] << [despPessesoalOrganizacao: newMap["DESP"].despPessesoalOrganizacao + param.valor ]; break; //   Organização Agrária
        case {it -> it.funcao == 22}:
            newMap["DESP"] << [despPessesoalIndustria: newMap["DESP"].despPessesoalIndustria + param.valor ]; break; //   Indústria
        case {it -> it.funcao == 23}:
            newMap["DESP"] << [despPessesoalComercio: newMap["DESP"].despPessesoalComercio + param.valor ]; break; //   Comércio e Serviços
        case {it -> it.funcao == 24}:
            newMap["DESP"] << [despPessesoalComunicacoes: newMap["DESP"].despPessesoalComunicacoes + param.valor ]; break; //   Comunicações
        case {it -> it.funcao == 25}:
            newMap["DESP"] << [despPessesoalEnergia: newMap["DESP"].despPessesoalEnergia + param.valor ]; break; //   Energia
        case {it -> it.funcao == 26}:
            newMap["DESP"] << [despPessesoalTransporte: newMap["DESP"].despPessesoalTransporte + param.valor ]; break; //   Transporte
        case {it -> it.funcao == 27}:
            newMap["DESP"] << [despPessesoalDesporto: newMap["DESP"].despPessesoalDesporto + param.valor ]; break; //   Desporto e Lazer
        case {it -> it.funcao == 28}:
            newMap["DESP"] << [despPessesoalEncargos: newMap["DESP"].despPessesoalEncargos + param.valor ]; break; //   Encargos Especiais
    }
    return newMap
}

def esquema = [
        listFirstReport: Esquema.lista(Esquema.objeto([
                linha: Esquema.caracter,
                valor: Esquema.numero,
                valorAnoAnterior: Esquema.numero,
                valorString: Esquema.caracter,
                valorStringAnoAnterior: Esquema.caracter,
                quebraLinha: Esquema.caracter,
                divisao: Esquema.caracter
        ])),
        listQuadroTransferencias: Esquema.lista(Esquema.objeto([
                linha: Esquema.caracter,
                valor: Esquema.numero,
                valorAnoAnterior: Esquema.numero,
                valorString: Esquema.caracter,
                valorStringAnoAnterior: Esquema.caracter,
                quebraLinha: Esquema.caracter,
                divisao: Esquema.caracter
        ])),
        listQuadroDesenbolso: Esquema.lista(Esquema.objeto([
                linha: Esquema.caracter,
                valor: Esquema.numero,
                valorAnoAnterior: Esquema.numero,
                valorString: Esquema.caracter,
                valorStringAnoAnterior: Esquema.caracter,
                quebraLinha: Esquema.caracter,
                divisao: Esquema.caracter
        ])),
        listQuadroDivida: Esquema.lista(Esquema.objeto([
                linha: Esquema.caracter,
                valor: Esquema.numero,
                valorAnoAnterior: Esquema.numero,
                valorString: Esquema.caracter,
                valorStringAnoAnterior: Esquema.caracter,
                quebraLinha: Esquema.caracter,
                divisao: Esquema.caracter
        ])),
        listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                           cpf: Esquema.caracter,
                                           funcao: Esquema.caracter,
                                           complemento: Esquema.caracter ]),
        listReportCSV: Esquema.lista(Esquema.objeto([
            linha: Esquema.caracter,
            valor: Esquema.numero,
            valorAnoAnterior: Esquema.numero,
            valorString: Esquema.caracter,
            valorStringAnoAnterior: Esquema.caracter,
            quebraLinha: Esquema.caracter,
            divisao: Esquema.caracter
        ])),
  		siaficIdentificacao: Esquema.caracter
]

def fonte = Dados.dinamico.v2.novo(esquema)

// montagem do layout do relatório
def dataInicial = Datas.formatar(Datas.data(exercicio,1,1),'yyyy-MM-dd')
def dataFinal = Datas.formatar(utilitarios.ultimoDiaMes(mes,exercicio),'yyyy-MM-dd')

//? @CON-133791: Criada regra para busca cadastral, a fim de otimizar a chamada nas fontes de consolidação
def mapDespesas = utilitarioCadastral.getDespesas();
def mapNaturezasDespesa = utilitarioCadastral.getNaturezasDespesa();


// dados do relatório
//linhas relatório
def paramSwitch = []
def totalAjustesBancarios = 0.00
// dados da disponibilidade
def newMapDisponibilidade = [:]
newMapDisponibilidade["DISP"] = [
        //FLUXOS DE CAIXA DAS ATIVIDADES OPERACIONAIS
        //  Ingressos
        dispOutrosIngressosOperacionais: 0.00,
        //FLUXOS DE CAIXA DAS ATIVIDADES DE FINANCIAMENTO
        // Ingressos
        dispOutrosIngressosFinanciamento: 0.00, // Outros ingressos de financiamento
        //FLUXOS DE CAIXA DAS ATIVIDADES OPERACIONAIS
        //  Desembolsos
        dispOutrosDesembolsosOperacionais: 0.00,
        //FLUXOS DE CAIXA DAS ATIVIDADES DE FINANCIAMENTO
        //  Desembolsos
        dispOutrosDesembolsosFinanciamentos: 0.00 // Outros desembolsos de financiamentos
]

// dados das fontes de saldos e disponibilidade
def newMapSaldos = [:]
newMapSaldos["SALDOS"] = [
        caixaEquivalenteCaixaInicial: 0.00,
        caixaEquivalenteCaixaFinal: 0.00
]

// dados das fontes de saldos e disponibilidade
def newMapSaldosAnoAnt = [:]
newMapSaldosAnoAnt["SALDOS"] = [
        caixaEquivalenteCaixaInicial: 0.00,
        caixaEquivalenteCaixaFinal: 0.00
]

// dados da disponibilidade ano anterior
def newMapDisponibilidadeAnoAnt = [:]
newMapDisponibilidadeAnoAnt["DISP"] = [
        dispOutrosIngressosOperacionais: 0.00,
        dispOutrosIngressosFinanciamento: 0.00,
        dispOutrosDesembolsosOperacionais: 0.00,
        dispOutrosDesembolsosFinanciamentos: 0.00
]


// receitas
def newMapReceitas = [:]
newMapReceitas["REC"] = [
        //FLUXO DE CAIXA DAS ATIVIDADES OPERACIONAIS
        //  Ingressos
        recTributaria: 0.00,
        recContraibuicoes: 0.00,
        recPatrimonial: 0.00,
        recAgropecuaria: 0.00,
        recIndustrial: 0.00,
        recServicos: 0.00,
        remuDisponibilidades: 0.00,
        recOutrasDericadasOriginarias: 0.00,
        //Transferências correntes recebidas
        //   Intergovernamentais
        transfCorrentesUniao: 0.00,
        transfCorrentesEstadoDF: 0.00,
        transfCorrentesMunicipios: 0.00,
        //   Intragovernamentais
        intraGovernamentais: 0.00,
        //   Outras transferências correntes recebidas
        recOutrasTransRecebidas: 0.00,
        //FLUXO DE CAIXA DAS ATIVIDADES DE INVESTIMENTO"
        //  Ingressos
        alienacaoBens: 0.00,
        amortEmprestimosConcedidos: 0.00,
        //FLUXOS DE CAIXA DAS ATIVIDADES DE FINANCIAMENTO
        //  Ingressos
        operacaoCredito: 0.00,
        integCapitalSocial: 0.00,
        transCapitalRecebidas: 0.00
]

// receitas ano anterior
def newMapReceitasAnoAnt = [:]
newMapReceitasAnoAnt["REC"] = [
        //FLUXO DE CAIXA DAS ATIVIDADES OPERACIONAIS
        //  Ingressos
        recTributaria: 0.00,
        recContraibuicoes: 0.00,
        recPatrimonial: 0.00,
        recAgropecuaria: 0.00,
        recIndustrial: 0.00,
        recServicos: 0.00,
        remuDisponibilidades: 0.00,
        recOutrasDericadasOriginarias: 0.00,
        //Transferências correntes recebidas
        //   Intergovernamentais
        transfCorrentesUniao: 0.00,
        transfCorrentesEstadoDF: 0.00,
        transfCorrentesMunicipios: 0.00,
        //   Intragovernamentais
        intraGovernamentais: 0.00,
        //   Outras transferências correntes recebidas
        recOutrasTransRecebidas: 0.00,
        //FLUXO DE CAIXA DAS ATIVIDADES DE INVESTIMENTO"
        //  Ingressos
        alienacaoBens: 0.00,
        amortEmprestimosConcedidos: 0.00,
        //FLUXOS DE CAIXA DAS ATIVIDADES DE FINANCIAMENTO
        //  Ingressos
        operacaoCredito: 0.00,
        integCapitalSocial: 0.00,
        transCapitalRecebidas: 0.00
]

// despesas
def newMapDespesa = [:]
newMapDespesa["DESP"] = [
        //Pessoal e demais despesas
        despPessesoalLegislativa: 0.00,
        despPessesoalJudiciaria: 0.00,
        despPessesoalEssencial: 0.00,
        despPessesoalAdministracao: 0.00,
        despPessesoalDefesa: 0.00,
        despPessesoalSeguranca: 0.00,
        despPessesoalRelacoes: 0.00,
        despPessesoalAssistencia: 0.00,
        despPessesoalPrevidencia: 0.00,
        despPessesoalSaude: 0.00,
        despPessesoalTrabalho: 0.00,
        despPessesoalEducacao: 0.00,
        despPessesoalCultura: 0.00,
        despPessesoalDireitos: 0.00,
        despPessesoalUrbanismo: 0.00,
        despPessesoalHabitacao: 0.00,
        despPessesoalSaneamento: 0.00,
        despPessesoalGestao: 0.00,
        despPessesoalCiencia: 0.00,
        despPessesoalAgricultura: 0.00,
        despPessesoalOrganizacao: 0.00,
        despPessesoalIndustria: 0.00,
        despPessesoalComercio: 0.00,
        despPessesoalComunicacoes: 0.00,
        despPessesoalEnergia: 0.00,
        despPessesoalTransporte: 0.00,
        despPessesoalDesporto: 0.00,
        despPessesoalEncargos: 0.00,
        // Juros e encargos da dívida
        jurosCorrMonetariaDividaInterna: 0.00,
        jurosCorrMonetariaDividaExterna: 0.00,
        outrosEncargosDivida: 0.00,
        //Transferências correntes concedidas
        interGovUniao: 0.00,
        interGovEstadosDF: 0.00,
        interGovMunicipios: 0.00,
        interGovernamentais: 0.00,
        interGovOutrasTransfConcedidas: 0.00,
        //FLUXOS DE CAIXA DAS ATIVIDADES DE INVESTIMENTO
        //Desembolsos
        desembolsoAquisicaoAtivoNaoCirculante: 0.00,
        desembolsoConcessaoEmprestimosFinanciamentos: 0.00,
        desembolsoOutrosInvestimentos: 0.00,
        //FLUXOS DE CAIXA DAS ATIVIDADES DE FINANCIAMENTO
        //Desembolsos
        desembolsoAmortizacaoRefinanciamentoDivida: 0.00,
        desembolsoOutrosFinanciamentos: 0.00
]

// despesa anos anteriores
def newMapDespesaAnoAnt = [:]
newMapDespesaAnoAnt["DESP"] = [
        //Pessoal e demais despesas
        despPessesoalLegislativa: 0.00,
        despPessesoalJudiciaria: 0.00,
        despPessesoalEssencial: 0.00,
        despPessesoalAdministracao: 0.00,
        despPessesoalDefesa: 0.00,
        despPessesoalSeguranca: 0.00,
        despPessesoalRelacoes: 0.00,
        despPessesoalAssistencia: 0.00,
        despPessesoalPrevidencia: 0.00,
        despPessesoalSaude: 0.00,
        despPessesoalTrabalho: 0.00,
        despPessesoalEducacao: 0.00,
        despPessesoalCultura: 0.00,
        despPessesoalDireitos: 0.00,
        despPessesoalUrbanismo: 0.00,
        despPessesoalHabitacao: 0.00,
        despPessesoalSaneamento: 0.00,
        despPessesoalGestao: 0.00,
        despPessesoalCiencia: 0.00,
        despPessesoalAgricultura: 0.00,
        despPessesoalOrganizacao: 0.00,
        despPessesoalIndustria: 0.00,
        despPessesoalComercio: 0.00,
        despPessesoalComunicacoes: 0.00,
        despPessesoalEnergia: 0.00,
        despPessesoalTransporte: 0.00,
        despPessesoalDesporto: 0.00,
        despPessesoalEncargos: 0.00,
        // Juros e encargos da dívida
        jurosCorrMonetariaDividaInterna: 0.00,
        jurosCorrMonetariaDividaExterna: 0.00,
        outrosEncargosDivida: 0.00,
        //Transferências correntes concedidas
        interGovUniao: 0.00,
        interGovEstadosDF: 0.00,
        interGovMunicipios: 0.00,
        interGovernamentais: 0.00,
        interGovOutrasTransfConcedidas: 0.00,
        //FLUXOS DE CAIXA DAS ATIVIDADES DE INVESTIMENTO
        //Desembolsos
        desembolsoAquisicaoAtivoNaoCirculante: 0.00,
        desembolsoConcessaoEmprestimosFinanciamentos: 0.00,
        desembolsoOutrosInvestimentos: 0.00,
        //FLUXOS DE CAIXA DAS ATIVIDADES DE FINANCIAMENTO
        //Desembolsos
        desembolsoAmortizacaoRefinanciamentoDivida: 0.00,
        desembolsoOutrosFinanciamentos: 0.00
]



// anos anteriores
def investimentosOutrosInvestimentosAnoAnterior = 0.00
if (isExercicioAnt) {
    def lEntidades = listaEntidade.collect{it.toString()}
    content = false;
    dadosCSV = false;
    entidadeCSV = "";

    fonteAdiconal = Dados.contabilidade.v1.fonteAdicionalAnexoFluxoDeCaixa;

    percorrer(Dados.contabilidade.v1.entidades.busca(campos: "nome,id")){ entidadeFonte ->
      idCorrente = entidadeFonte.id;
      if(content == true){
        continuar();
      }else{
        percorrer(fonteAdiconal.busca(parametros: [entidadeId: idCorrente,exercicio: (exercicio - 1)])){ itCSV ->
          if(content == true){
            continuar();
          }else{
            // TODO :
            if(lEntidades.contains(itCSV.entidade.toString())){
              entidadeCSV = idCorrente;
              content = (BigDecimal.valueOf(Double.valueOf(itCSV.valor)) == 0.00) ? false : true;
            }
          }
        }
      }
    }


    if(content) {

        dadosFonteAdiconal = fonteAdiconal.busca(parametros: [entidadeId: entidadeCSV, exercicio: (exercicio - 1)])

        dadosCSV = true;

        for(adicional in dadosFonteAdiconal) {
          if(adicional.entidade in listaEntidade){

            if(Integer.valueOf(adicional.mes) > Integer.valueOf(String.valueOf(mes))) {
                continue;
            }
            def valor = BigDecimal.valueOf(Double.valueOf(adicional.valor))
            switch (adicional.chave) {
                case "INGRESSOS_OPERACIONAIS_RECEITA_TRIBUTARIA": newMapReceitasAnoAnt["REC"] << [recTributaria: newMapReceitasAnoAnt["REC"].recTributaria + valor]; break;
                case "INGRESSOS_OPERACIONAIS_RECEITA_DE_CONTRIBUICOES": newMapReceitasAnoAnt["REC"] << [recContraibuicoes: newMapReceitasAnoAnt["REC"].recContraibuicoes + valor]; break;
                case "INGRESSOS_OPERACIONAIS_RECEITA_PATRIMONIAL": newMapReceitasAnoAnt["REC"] << [recPatrimonial: newMapReceitasAnoAnt["REC"].recPatrimonial + valor]; break;
                case "INGRESSOS_OPERACIONAIS_RECEITA_AGROPECUARIA": newMapReceitasAnoAnt["REC"] << [recAgropecuaria: newMapReceitasAnoAnt["REC"].recAgropecuaria + valor]; break;
                case "INGRESSOS_OPERACIONAIS_RECEITA_INDUSTRIAL": newMapReceitasAnoAnt["REC"] << [recIndustrial: newMapReceitasAnoAnt["REC"].recIndustrial + valor]; break;
                case "INGRESSOS_OPERACIONAIS_RECEITA_DE_SERVICOS": newMapReceitasAnoAnt["REC"] << [recServicos: newMapReceitasAnoAnt["REC"].recServicos + valor]; break;
                case "INGRESSOS_OPERACIONAIS_REMUNERACAO_DAS_DISPONIBILIDADES": newMapReceitasAnoAnt["REC"] << [remuDisponibilidades: newMapReceitasAnoAnt["REC"].remuDisponibilidades + valor]; break;
                case "INGRESSOS_OPERACIONAIS_OUTRAS_RECEITAS_DERIVADAS_ORIGINARIAS": newMapReceitasAnoAnt["REC"] << [recOutrasDericadasOriginarias: newMapReceitasAnoAnt["REC"].recOutrasDericadasOriginarias + valor]; break;
                case "INGRESSOS_OPERACIONAIS_TRANSFERENCIAS_INTERGOVERNAMENTAIS_DA_UNIAO": newMapReceitasAnoAnt["REC"] << [transfCorrentesUniao: newMapReceitasAnoAnt["REC"].transfCorrentesUniao + valor]; break;
                case "INGRESSOS_OPERACIONAIS_TRANSFERENCIAS_INTERGOVERNAMENTAIS_DE_ESTADOS_E_DF": newMapReceitasAnoAnt["REC"] << [transfCorrentesEstadoDF: newMapReceitasAnoAnt["REC"].transfCorrentesEstadoDF + valor]; break;
                case "INGRESSOS_OPERACIONAIS_TRANSFERENCIAS_INTERGOVERNAMENTAIS_DE_MUNICIPIOS": newMapReceitasAnoAnt["REC"] << [transfCorrentesMunicipios: newMapReceitasAnoAnt["REC"].transfCorrentesMunicipios + valor]; break;
                case "INGRESSOS_OPERACIONAIS_TRANSFERENCIAS_INTRAGOVERNAMENTAIS": newMapReceitasAnoAnt["REC"] << [intraGovernamentais: newMapReceitasAnoAnt["REC"].intraGovernamentais + valor]; break;
                case "INGRESSOS_OPERACIONAIS_OUTRAS_TRANSFERENCIAS_CORRENTES_RECEBIDAS": newMapReceitasAnoAnt["REC"] << [recOutrasTransRecebidas: newMapReceitasAnoAnt["REC"].recOutrasTransRecebidas + valor]; break;
                //case "INGRESSOS_OPERACIONAIS_OUTROS_INGRESSOS_OPERACIONAIS": newMapDisponibilidadeAnoAnt["DISP"] << [ dispOutrosIngressosOperacionais: newMapDisponibilidadeAnoAnt["DISP"].dispOutrosIngressosOperacionais + valor ] ; break;
                case "INGRESSOS_OPERACIONAIS_OUTROS_INGRESSOS_OPERACIONAIS": newMapReceitasAnoAnt["REC"] << [recOutrasDericadasOriginarias: newMapReceitasAnoAnt["REC"].recOutrasDericadasOriginarias + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_LEGISLATIVA": newMapDespesaAnoAnt["DESP"] << [despPessesoalLegislativa: newMapDespesaAnoAnt["DESP"].despPessesoalLegislativa + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_JUDICIARIA": newMapDespesaAnoAnt["DESP"] << [despPessesoalJudiciaria: newMapDespesaAnoAnt["DESP"].despPessesoalJudiciaria + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_ESSENCIAL_JUSTICA": newMapDespesaAnoAnt["DESP"] << [despPessesoalEssencial: newMapDespesaAnoAnt["DESP"].despPessesoalEssencial + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_ADMINISTRACAO": newMapDespesaAnoAnt["DESP"] << [despPessesoalAdministracao: newMapDespesaAnoAnt["DESP"].despPessesoalAdministracao + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_DEFESA_NACIONAL": newMapDespesaAnoAnt["DESP"] << [despPessesoalDefesa: newMapDespesaAnoAnt["DESP"].despPessesoalDefesa + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_SEGURANCA_PUBLICA": newMapDespesaAnoAnt["DESP"] << [despPessesoalSeguranca: newMapDespesaAnoAnt["DESP"].despPessesoalSeguranca + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_RELACOES_EXTERIORES": newMapDespesaAnoAnt["DESP"] << [despPessesoalRelacoes: newMapDespesaAnoAnt["DESP"].despPessesoalRelacoes + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_ASSISTENCIA_SOCIAL": newMapDespesaAnoAnt["DESP"] << [despPessesoalAssistencia: newMapDespesaAnoAnt["DESP"].despPessesoalAssistencia + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_PREVIDENCIA_SOCIAL": newMapDespesaAnoAnt["DESP"] << [despPessesoalPrevidencia: newMapDespesaAnoAnt["DESP"].despPessesoalPrevidencia + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_SAUDE": newMapDespesaAnoAnt["DESP"] << [despPessesoalSaude: newMapDespesaAnoAnt["DESP"].despPessesoalSaude + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_TRABALHO": newMapDespesaAnoAnt["DESP"] << [despPessesoalTrabalho: newMapDespesaAnoAnt["DESP"].despPessesoalTrabalho + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_EDUCACAO": newMapDespesaAnoAnt["DESP"] << [despPessesoalEducacao: newMapDespesaAnoAnt["DESP"].despPessesoalEducacao + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_CULTURA": newMapDespesaAnoAnt["DESP"] << [despPessesoalCultura: newMapDespesaAnoAnt["DESP"].despPessesoalCultura + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_DIREITOS_CIDADANIA": newMapDespesaAnoAnt["DESP"] << [despPessesoalDireitos: newMapDespesaAnoAnt["DESP"].despPessesoalDireitos + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_URBANISMO": newMapDespesaAnoAnt["DESP"] << [despPessesoalUrbanismo: newMapDespesaAnoAnt["DESP"].despPessesoalUrbanismo + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_HABITACAO": newMapDespesaAnoAnt["DESP"] << [despPessesoalHabitacao: newMapDespesaAnoAnt["DESP"].despPessesoalHabitacao + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_SANEAMENTO": newMapDespesaAnoAnt["DESP"] << [despPessesoalSaneamento: newMapDespesaAnoAnt["DESP"].despPessesoalSaneamento + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_GESTAO_AMBIENTAL": newMapDespesaAnoAnt["DESP"] << [despPessesoalGestao: newMapDespesaAnoAnt["DESP"].despPessesoalGestao + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_CIENCIA_TECNOLOGIA": newMapDespesaAnoAnt["DESP"] << [despPessesoalCiencia: newMapDespesaAnoAnt["DESP"].despPessesoalCiencia + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_AGRICULTURA": newMapDespesaAnoAnt["DESP"] << [despPessesoalAgricultura: newMapDespesaAnoAnt["DESP"].despPessesoalAgricultura + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_ORGANIZACAO_AGRARIA": newMapDespesaAnoAnt["DESP"] << [despPessesoalOrganizacao: newMapDespesaAnoAnt["DESP"].despPessesoalOrganizacao + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_INDUSTRIA": newMapDespesaAnoAnt["DESP"] << [despPessesoalIndustria: newMapDespesaAnoAnt["DESP"].despPessesoalIndustria + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_COMERCIO_SERVICOS": newMapDespesaAnoAnt["DESP"] << [despPessesoalComercio: newMapDespesaAnoAnt["DESP"].despPessesoalComercio + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_COMUNICACOES": newMapDespesaAnoAnt["DESP"] << [despPessesoalComunicacoes: newMapDespesaAnoAnt["DESP"].despPessesoalComunicacoes + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_ENERGIA": newMapDespesaAnoAnt["DESP"] << [despPessesoalEnergia: newMapDespesaAnoAnt["DESP"].despPessesoalEnergia + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_TRANSPORTE": newMapDespesaAnoAnt["DESP"] << [despPessesoalTransporte: newMapDespesaAnoAnt["DESP"].despPessesoalTransporte + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_DESPORTO_LAZER": newMapDespesaAnoAnt["DESP"] << [despPessesoalDesporto: newMapDespesaAnoAnt["DESP"].despPessesoalDesporto + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_ENCARGOS_ESPECIAIS": newMapDespesaAnoAnt["DESP"] << [despPessesoalEncargos: newMapDespesaAnoAnt["DESP"].despPessesoalEncargos + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_JUROS_CORRECAO_MONETARIA_DIVIDA_INTERNA": newMapDespesaAnoAnt["DESP"] << [jurosCorrMonetariaDividaInterna: newMapDespesaAnoAnt["DESP"].jurosCorrMonetariaDividaInterna + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_JUROS_CORRECAO_MONETARIA_DIVIDA_EXTERNA": newMapDespesaAnoAnt["DESP"] << [jurosCorrMonetariaDividaExterna: newMapDespesaAnoAnt["DESP"].jurosCorrMonetariaDividaExterna + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_OUTROS_ENCARGOS_DIVIDA": newMapDespesaAnoAnt["DESP"] << [outrosEncargosDivida: newMapDespesaAnoAnt["DESP"].outrosEncargosDivida + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_TRANSFERENCIAS_INTERGOVERNAMENTAIS_UNIAO": newMapDespesaAnoAnt["DESP"] << [interGovUniao: newMapDespesaAnoAnt["DESP"].interGovUniao + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_TRANSFERENCIAS_INTERGOVERNAMENTAIS_ESTADOS_DF": newMapDespesaAnoAnt["DESP"] << [interGovEstadosDF: newMapDespesaAnoAnt["DESP"].interGovEstadosDF + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_TRANSFERENCIAS_INTERGOVERNAMENTAIS_MUNICIPIOS": newMapDespesaAnoAnt["DESP"] << [interGovMunicipios: newMapDespesaAnoAnt["DESP"].interGovMunicipios + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_TRANSFERENCIAS_INTRAGOVERNAMENTAIS": newMapDespesaAnoAnt["DESP"] << [interGovernamentais: newMapDespesaAnoAnt["DESP"].interGovernamentais + valor]; break; // TODO : INTER OU INTRA ???
                case "DESEMBOLSOS_OPERACIONAIS_OUTRAS_TRANSFERENCIAS_CONCEDIDAS": newMapDespesaAnoAnt["DESP"] << [interGovOutrasTransfConcedidas: newMapDespesaAnoAnt["DESP"].interGovOutrasTransfConcedidas + valor]; break;
                case "DESEMBOLSOS_OPERACIONAIS_OUTROS_DESEMBOLSOS_OPERACIONAIS": newMapDisponibilidadeAnoAnt["DISP"] << [ dispOutrosDesembolsosOperacionais: newMapDisponibilidadeAnoAnt["DISP"].dispOutrosDesembolsosOperacionais + valor ]; break;
                case "INGRESSOS_INVESTIMENTO_ALIENACAO_BENS": newMapReceitasAnoAnt["REC"] << [alienacaoBens: newMapReceitasAnoAnt["REC"].alienacaoBens + valor]; break;
                case "INGRESSOS_INVESTIMENTO_AMORTIZACAO_EMPRESTIMOS_FINANCIAMENTOS_CONCEDIDOS": newMapReceitasAnoAnt["REC"] << [amortEmprestimosConcedidos: newMapReceitasAnoAnt["REC"].amortEmprestimosConcedidos + valor]; break;
                case "INGRESSOS_INVESTIMENTO_OUTROS_INGRESSOS_INVESTIMENTOS":investimentosOutrosInvestimentosAnoAnterior = investimentosOutrosInvestimentosAnoAnterior + valor; break;
                case "DESEMBOLSOS_INVESTIMENTO_AQUISICAO_ATIVO_NAO_CIRCULANTE": newMapDespesaAnoAnt["DESP"] << [desembolsoAquisicaoAtivoNaoCirculante: newMapDespesaAnoAnt["DESP"].desembolsoAquisicaoAtivoNaoCirculante + valor]; break;
                case "DESEMBOLSOS_INVESTIMENTO_CONCESSAO_EMPRESTIMOS_FINANCIAMENTOS": newMapDespesaAnoAnt["DESP"] << [desembolsoConcessaoEmprestimosFinanciamentos: newMapDespesaAnoAnt["DESP"].desembolsoConcessaoEmprestimosFinanciamentos + valor]; break;
                case "DESEMBOLSOS_INVESTIMENTO_OUTROS_DESEMBOLSOS_INVESTIMENTOS": newMapDespesaAnoAnt["DESP"] << [desembolsoOutrosInvestimentos: newMapDespesaAnoAnt["DESP"].desembolsoOutrosInvestimentos + valor]; break;
                case "INGRESSOS_FINANCIAMENTO_OPERACOES_CREDITO": newMapReceitasAnoAnt["REC"] << [operacaoCredito: newMapReceitasAnoAnt["REC"].operacaoCredito + valor]; break;
                case "INGRESSOS_FINANCIAMENTO_INTEGRALIZACAO_DO_CAPITAL_SOCIAL_EMPRESAS_DEPENDENTES": newMapReceitasAnoAnt["REC"] << [integCapitalSocial: newMapReceitasAnoAnt["REC"].integCapitalSocial + valor]; break;
                //case "INGRESSOS_FINANCIAMENTO_TRANSFERENCIAS_DE_CAPITAL_RECEBIDAS": newMapReceitasAnoAnt["REC"] << [transCapitalRecebidas: newMapReceitasAnoAnt["REC"].transCapitalRecebidas + valor]; break;
                case "INGRESSOS_FINANCIAMENTO_OUTROS_INGRESSOS_FINANCIAMENTO": newMapDisponibilidadeAnoAnt["DISP"] << [dispOutrosIngressosFinanciamento: newMapDisponibilidadeAnoAnt["DISP"].dispOutrosIngressosFinanciamento + valor ]; break;
                case "DESEMBOLSOS_FINANCIAMENTO_AMORTIZACAO_REFINANCIAMENTO_DIVIDA": newMapDespesaAnoAnt["DESP"] << [ desembolsoAmortizacaoRefinanciamentoDivida: newMapDespesaAnoAnt["DESP"].desembolsoAmortizacaoRefinanciamentoDivida + valor ]; break;
                case "DESEMBOLSOS_FINANCIAMENTO_OUTROS_DESEMBOLSOS_FINANCIAMENTOS": newMapDisponibilidadeAnoAnt["DISP"] << [ dispOutrosDesembolsosFinanciamentos: newMapDisponibilidadeAnoAnt["DISP"].dispOutrosDesembolsosFinanciamentos + valor ]; break;
                case "GERACAO_LIQUIDA_CAIXA_CAIXA_INICIAL": newMapSaldosAnoAnt["SALDOS"] << [ caixaEquivalenteCaixaInicial: newMapSaldosAnoAnt["SALDOS"].caixaEquivalenteCaixaInicial + valor ]; break;
                case "GERACAO_LIQUIDA_CAIXA_CAIXA_FINAL": newMapSaldosAnoAnt["SALDOS"] << [ caixaEquivalenteCaixaFinal: newMapSaldosAnoAnt["SALDOS"].caixaEquivalenteCaixaFinal + valor ]; break;
            }
        }
        }
    }

    //Busca dados do exercício anterior quando não encontrar CSV
    if(!dadosCSV){
        saldosExercicioAnterior = importar "anexo18_exercicio_anterior"

        param  = [
          exercicio: exercicio,
          entidade: entidadeParam,
          consolidado: consolidado,
          mes: mes,
          isAnalitico: isAnalitico,
          isExercicioAnt: isExercicioAnt,
          listaEntidade: listaEntidade,
          mapDespesas: mapDespesas,
          mapNaturezasDespesa: mapNaturezasDespesa
        ]

        // chamada do componente que alimentara os dados referente ao exercicio anterior.
        dadosExercicioAnt = saldosExercicioAnterior.exercicioAnterior(param);

        newMapSaldosAnoAnt = dadosExercicioAnt.newMapSaldosAnoAnt
        newMapReceitasAnoAnt = dadosExercicioAnt.newMapReceitasAnoAnt
        newMapDespesaAnoAnt = dadosExercicioAnt.newMapDespesaAnoAnt
        newMapDisponibilidadeAnoAnt = dadosExercicioAnt.newMapDisponibilidadeAnoAnt

    }

}


// balancete da disponibilidade
// <DESPESA_EXTRAORÇAMENTÁRIA> e <RECEITA_EXTRAORÇAMENTÁRIA>
def camposDisponibilidade = "contaBancariaEntidade.id,dinheiro,entidade.id,mes,receita(id),receitaExtraExercicio.receitaExtra.tipo,retencaoExercicio.id,valorAjusteBancario,valorAplicacaoBancaria,valorArrecadacaoExtraorcamentaria,valorArrecadacaoOrcamentaria,valorBaixado,valorDepositoBancario,valorDespesaExtra,valorDevolucaoReceita,valorResgateAplicacaoBancaria,valorRetido,valorSaqueBancario,valorTransferenciaBancaria"
def criterioDisponibilidade = "exercicio.ano = $exercicio"

for(ent in listaEntidade){

  for(newMes in 1..Integer.valueOf(String.valueOf(mes))) {
      //newMap = [:]
      newCriterio = criterioDisponibilidade.concat(" and entidade.id = $ent and mes = $newMes")
      def fonteDisponibilidade = Dados.contabilidade.v1.balanceteMensalDisponibilidade

      fonteDisponibilidade = fonteDisponibilidade.busca(campos: camposDisponibilidade,
                                                        criterio: newCriterio )

      for (disponibilidade in fonteDisponibilidade){
          totalAjustesBancarios = totalAjustesBancarios + disponibilidade.valorAjusteBancario
          paramSwitch = [
                  valorArrecadacaoExtraorcamentaria: disponibilidade.valorArrecadacaoExtraorcamentaria,
                  valorRetido: (((disponibilidade?.receita?.id?:null) == null) ? disponibilidade.valorRetido : 0.00),
                  valorDespesaExtra: disponibilidade.valorDespesaExtra,
                  tipoReceitaExtra: disponibilidade.receitaExtraExercicio.receitaExtra.tipo
          ]

          if(paramSwitch.valorDespesaExtra != 0.00 && paramSwitch.tipoReceitaExtra == "ARO"){
              newMapDisponibilidade["DISP"] << [ dispOutrosDesembolsosFinanciamentos: newMapDisponibilidade["DISP"].dispOutrosDesembolsosFinanciamentos + paramSwitch.valorDespesaExtra ]
          }
          if(paramSwitch.valorDespesaExtra != 0.00 && paramSwitch.tipoReceitaExtra != "ARO"){
              newMapDisponibilidade["DISP"] << [ dispOutrosDesembolsosOperacionais: newMapDisponibilidade["DISP"].dispOutrosDesembolsosOperacionais + paramSwitch.valorDespesaExtra ]
          }
          if((paramSwitch.valorArrecadacaoExtraorcamentaria != 0.00 || paramSwitch.valorRetido != 0.00) && paramSwitch.tipoReceitaExtra == "ARO"){
              newMapDisponibilidade["DISP"] << [ dispOutrosIngressosFinanciamento: newMapDisponibilidade["DISP"].dispOutrosIngressosFinanciamento + (paramSwitch.valorArrecadacaoExtraorcamentaria + paramSwitch.valorRetido) ]
          }
          if((paramSwitch.valorArrecadacaoExtraorcamentaria != 0.00 || paramSwitch.valorRetido != 0.00) && paramSwitch.tipoReceitaExtra != "ARO"){
              newMapReceitas["REC"] << [recOutrasDericadasOriginarias: newMapReceitas["REC"].recOutrasDericadasOriginarias + (paramSwitch.valorArrecadacaoExtraorcamentaria + paramSwitch.valorRetido)]
          }


          // TODO : Inserir filtro na fonte para o campos 'disponibilidade.contaBancariaEntidade.id
          if((disponibilidade?.contaBancariaEntidade?.id?:false) != false || disponibilidade.dinheiro == true) {
              newMapSaldos["SALDOS"] << [
                      caixaEquivalenteCaixaFinal: newMapSaldos["SALDOS"].caixaEquivalenteCaixaFinal + (
                                      disponibilidade.valorArrecadacaoOrcamentaria +
                                      disponibilidade.valorArrecadacaoExtraorcamentaria +
                                      disponibilidade.valorDevolucaoReceita +
                                      disponibilidade.valorDespesaExtra +
                                      disponibilidade.valorRetido +
                                      disponibilidade.valorBaixado +
                                      disponibilidade.valorTransferenciaBancaria +
                                      disponibilidade.valorAplicacaoBancaria +
                                      disponibilidade.valorResgateAplicacaoBancaria +
                                      disponibilidade.valorDepositoBancario +
                                      disponibilidade.valorSaqueBancario +
                                      disponibilidade.valorAjusteBancario)
              ]
          }else{
              continue;
          }

      }
  }

  //Anulações de retenção do tipo Pagamento Antecipado de liquidações de restos 
  filtroLiquidacoes = "anulacao.entidade.id = $ent and anulacao.exercicio.ano = $exercicio and restoPagar = true and anulacao.data <= $dataFinal"
  dadosLiquidacoes = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes.busca(criterio: filtroLiquidacoes,campos: "retencaoVinculo(retencaoExercicio(retencao(pagamentoAntecipado)), valor), anulacao.liquidacao.exercicio.ano")

  for(ret in dadosLiquidacoes) {
    if(ret.anulacao.liquidacao.exercicio.ano != exercicio){
      newMapDisponibilidade["DISP"] << [ dispOutrosDesembolsosOperacionais: newMapDisponibilidade["DISP"].dispOutrosDesembolsosOperacionais - (ret.retencaoVinculo.valor) ]
    }
  }

}

// TODO : Verificar isso aqui
if(Numeros.arredonda(totalAjustesBancarios,2) > 0.00){
    newMapReceitas["REC"] << [recOutrasDericadasOriginarias: newMapReceitas["REC"].recOutrasDericadasOriginarias + totalAjustesBancarios]
}else{
    newMapDisponibilidade["DISP"] << [ dispOutrosDesembolsosOperacionais: newMapDisponibilidade["DISP"].dispOutrosDesembolsosOperacionais + totalAjustesBancarios.abs() ]
}


// dados da fonte saldoBancario
def fonteSaldoAnterior = Dados.contabilidade.v1.saldoBancario
def camposSaldo = "saldoAnterior"
def param = [
        dataInicial: dataInicial,
        dataFinal  : Datas.formatar(Datas.data(exercicio,1,2),'yyyy-MM-dd')
]
fonteSaldoAnterior = fonteSaldoAnterior.busca(campos: camposSaldo, criterio: "entidadeId in (${listaEntidade.join(',')})", parametros: param)
for(saldo in fonteSaldoAnterior){
    newMapSaldos["SALDOS"] << [
            caixaEquivalenteCaixaInicial: newMapSaldos["SALDOS"].caixaEquivalenteCaixaInicial + saldo.saldoAnterior,
            caixaEquivalenteCaixaFinal: newMapSaldos["SALDOS"].caixaEquivalenteCaixaFinal + saldo.saldoAnterior // este valor esta sendo somando tambem porque o saldo final considera junto a linha 'Caixa e Equivalentes de caixa inicial'
    ]
}

// balancete mensal despesa
// <DESPESA_ORÇAMENTÁRIA>

for(ent in listaEntidade){
  //? @CON-133791: Adequada busca otimizando a chamada das fontes de consolidação, para utilizar dados de memória do map cadastral
  def camposDespesa = "id, valorPago, empenho.natureza.id, despesa.id" ;
  def criterioDespesa = "exercicio.ano = $exercicio and entidade.id = $ent and resto = false";
  for(newMes in 1..Integer.valueOf(String.valueOf(mes))){
      newCriterio = criterioDespesa.concat(" and mes = $newMes")
      def fonteDespesa = Dados.contabilidade.v1.balanceteMensalEmpenhos
      fonteDespesa = fonteDespesa.busca(campos: camposDespesa, criterio: newCriterio)
      for(movDespesa in fonteDespesa){
          if(movDespesa.valorPago != 0.00){
              paramSwitch = [
                      natureza : (mapNaturezasDespesa[movDespesa.empenho.natureza.id]?.numero?:""), //? movDespesa.empenho.natureza.numero,
                      funcao   : (mapDespesas[movDespesa.despesa.id]?.numeroFuncao?:""), //? movDespesa.despesa.funcao.numero,
                      subFuncao: String.valueOf(mapDespesas[movDespesa.despesa.id]?.numeroSubFuncao?:""), //? String.valueOf(movDespesa.despesa.subfuncao.numero),
                      valor    : movDespesa.valorPago,
                      newMap   : newMapDespesa
              ]
              newMapDespesa = setViewDespesa(paramSwitch);
          }else{
              continue
          }
      }
  }
}


// movimentação de empenhos - restos
//? @CON-133791: Adequada busca otimizando a chamada das fontes de consolidação, para utilizar dados de memória do map cadastral
def camposResto = "valorPagoRestosPagarNaoProcessados,valorPagoAnuladoRestosPagarNaoProcessados,valorPagoRestosPagarProcessados,valorPagoAnuladoRestosPagarProcessados,"
    camposResto += "empenho.natureza.id,empenho.despesa.id"
def criterioResto = "exercicio.ano = $exercicio"

for(ent in listaEntidade) {

  for(newMes in 1..Integer.valueOf(String.valueOf(mes))){

    newCriterioResto = criterioResto.concat(" and mes = $newMes and entidade.id = $ent")

    def fonteResto = Dados.contabilidade.v1.balanceteRestosMensal
    fonteResto = fonteResto.busca(campos: camposResto, criterio: newCriterioResto)
    for(resto in fonteResto){
        paramSwitch = [
              natureza: (mapNaturezasDespesa[resto.empenho.natureza.id]?.numero?:""), //? resto.empenho.natureza.numero,
              funcao: (mapDespesas[resto.empenho.despesa.id]?.numeroFuncao?:""), //? resto.empenho.despesa.funcao.numero,
              subFuncao: String.valueOf(mapDespesas[resto.empenho.despesa.id]?.numeroSubfuncao?:""), //? String.valueOf(resto.empenho.despesa.subfuncao.numero),
              valor: ((resto.valorPagoRestosPagarNaoProcessados - resto.valorPagoAnuladoRestosPagarNaoProcessados) + (resto.valorPagoRestosPagarProcessados - resto.valorPagoAnuladoRestosPagarProcessados)),
              newMap: newMapDespesa
        ]
        if(paramSwitch.valor != 0) {
            newMapDespesa = setViewDespesa(paramSwitch); // alimenta os dados no map conforem regra para despesa.
        }
    }

    //* @CON-119862: Criada regra para cômputo das transações financeiras do tipo 'INEXISTENTE' e 'OBRIGACAO';
    fonteExtratoRecursos = Dados.contabilidade.v1.extratoRecursos;
    camposExtratoRecursos = "valor,data,idRegistro,tipoTransacaoFinanceira,tipoRegistroDetalhamento";
    filtroExtratoRecursos = "entidade.id = $ent and exercicio.ano = $exercicio and (data >= $exercicio-${String.format("%02d",newMes)}-01 and data <= ${utilitarios.ultimoDiaMes(newMes,exercicio).formatar('yyyy-MM-dd')}) and ("
    filtroExtratoRecursos += "(tipoRegistroDetalhamento in ('ARRECADACAO_EXTRA_RECEITA','ANULACAO_ARRECADACAO_EXTRA_RECEITA') and tipoTransacaoFinanceira = 'INEXISTENTE') or "
    filtroExtratoRecursos += "(tipoRegistroDetalhamento in ('DESPESA_EXTRA_BAIXA','ANULACAO_DESPESA_EXTRA_BAIXA') and tipoTransacaoFinanceira = 'OBRIGACAO'))"

    dadosExtratoRecursos = fonteExtratoRecursos.busca(campos: camposExtratoRecursos,
                                                      criterio: filtroExtratoRecursos)

    for(extR in dadosExtratoRecursos) {
        switch(extR.tipoRegistroDetalhamento.key) {
            case "ARRECADACAO_EXTRA_RECEITA":
                newMapReceitas["REC"] << [ recOutrasDericadasOriginarias: newMapReceitas["REC"].recOutrasDericadasOriginarias - extR.valor ]
            break;
            case "ANULACAO_ARRECADACAO_EXTRA_RECEITA":
                newMapReceitas["REC"] << [ recOutrasDericadasOriginarias: newMapReceitas["REC"].recOutrasDericadasOriginarias + extR.valor ]
            break;
            case "DESPESA_EXTRA_BAIXA":
                newMapDisponibilidade["DISP"] << [ dispOutrosDesembolsosOperacionais: newMapDisponibilidade["DISP"].dispOutrosDesembolsosOperacionais - extR.valor ]
            break;
            case "ANULACAO_DESPESA_EXTRA_BAIXA":
                newMapDisponibilidade["DISP"] << [ dispOutrosDesembolsosOperacionais: newMapDisponibilidade["DISP"].dispOutrosDesembolsosOperacionais + extR.valor ]
            break;
        }
    }

  }

}

// balancete mensal receita
// <RECEITA_ORÇAMENTÁRIA>
def camposReceita = "receita(id, natureza(numero)), mes, valorRealizado";
for (ent in listaEntidade){
  def criterioReceita = "exercicio.ano = $exercicio and mes <= $mes and entidade.id = $ent";
  def fonteReceita = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita
  fonteReceita = fonteReceita.busca(campos: camposReceita, criterio: criterioReceita)
  for(movReceita in fonteReceita){
      switch (movReceita.receita.natureza.numero){
          case {it -> it.expressao(~/^11|^71/).encontrouPadrao()} :newMapReceitas["REC"] << [ recTributaria: (newMapReceitas["REC"].recTributaria + movReceita.valorRealizado)]; break;
          case {it.expressao(~/^12|^72/).encontrouPadrao()}: newMapReceitas["REC"] << [ recContraibuicoes: newMapReceitas["REC"].recContraibuicoes + movReceita.valorRealizado]; break;
          case {it.expressao(~/^13/).encontrouPadrao() && !it.expressao(~/^132100[1235]|^732100[1235]|^1321004|^7321004|^13210[12345]|^73210[12345]/).encontrouPadrao()}: newMapReceitas["REC"] << [ recPatrimonial: newMapReceitas["REC"].recPatrimonial + movReceita.valorRealizado]; break;
          case {it.expressao(~/^14|^74/).encontrouPadrao()}: newMapReceitas["REC"] << [recAgropecuaria: newMapReceitas["REC"].recAgropecuaria + movReceita.valorRealizado ]; break;
          case {it.expressao(~/^15|^75/).encontrouPadrao()}: newMapReceitas["REC"] << [recIndustrial: newMapReceitas["REC"].recIndustrial + movReceita.valorRealizado ]; break;
          case {it.expressao(~/^16|^76/).encontrouPadrao()}: newMapReceitas["REC"] << [recServicos: newMapReceitas["REC"].recServicos + movReceita.valorRealizado ]; break;
          case {it.expressao(~/^132100[1235]|^732100[1235]|^293|^893|^1321004|^7321004|^13210[12345]|^73210[12345]/).encontrouPadrao()}: newMapReceitas["REC"] << [remuDisponibilidades: newMapReceitas["REC"].remuDisponibilidades + movReceita.valorRealizado]; break;
          case {it.expressao(~/^171|^241/).encontrouPadrao()}: newMapReceitas["REC"] << [transfCorrentesUniao: newMapReceitas["REC"].transfCorrentesUniao + movReceita.valorRealizado ]; break;
          case {it.expressao(~/^172|^242/).encontrouPadrao()}: newMapReceitas["REC"] << [transfCorrentesEstadoDF: newMapReceitas["REC"].transfCorrentesEstadoDF + movReceita.valorRealizado ]; break;
          case {it.expressao(~/^173|^243/).encontrouPadrao()}: newMapReceitas["REC"] << [transfCorrentesMunicipios: newMapReceitas["REC"].transfCorrentesMunicipios + movReceita.valorRealizado ]; break;
          case {it.expressao(~/^77[123]|^84[123]/).encontrouPadrao()}: newMapReceitas["REC"] << [intraGovernamentais: newMapReceitas["REC"].intraGovernamentais + movReceita.valorRealizado ]; break;
          case {it.expressao(~/^17|^77/).encontrouPadrao() && it.expressao(~/^17[123]|^77[123]/).encontrouPadrao() == false}: newMapReceitas["REC"] << [recOutrasTransRecebidas: newMapReceitas["REC"].recOutrasTransRecebidas + movReceita.valorRealizado ]; break;
          case {it.expressao(~/^24|^84/).encontrouPadrao() && it.expressao(~/^24[123]|^84[123]/).encontrouPadrao() == false}: newMapReceitas["REC"] << [recOutrasTransRecebidas: newMapReceitas["REC"].recOutrasTransRecebidas + movReceita.valorRealizado ]; break;
          case {it.expressao(~/^22|^82/).encontrouPadrao()}: newMapReceitas["REC"] << [alienacaoBens: newMapReceitas["REC"].alienacaoBens + movReceita.valorRealizado ]; break;
          case {it.expressao(~/^23|^83/).encontrouPadrao()}: newMapReceitas["REC"] << [amortEmprestimosConcedidos: newMapReceitas["REC"].amortEmprestimosConcedidos + movReceita.valorRealizado ]; break;
          case {it.expressao(~/^21|^81/).encontrouPadrao()}: newMapReceitas["REC"] << [operacaoCredito: newMapReceitas["REC"].operacaoCredito + movReceita.valorRealizado ]; break;
          case {it.expressao(~/^291|^891/).encontrouPadrao()}: newMapReceitas["REC"] << [integCapitalSocial: newMapReceitas["REC"].integCapitalSocial + movReceita.valorRealizado ]; break;
          //case {it.expressao(~/^24|^84/).encontrouPadrao()}: newMapReceitas["REC"] << [transCapitalRecebidas: newMapReceitas["REC"].transCapitalRecebidas + movReceita.valorRealizado ]; break;
          case {it.expressao(~/^19|^29[249]|^79|^89[249]/).encontrouPadrao()}: newMapReceitas["REC"] << [recOutrasDericadasOriginarias: newMapReceitas["REC"].recOutrasDericadasOriginarias + movReceita.valorRealizado]; break;
          default: newMapReceitas["REC"] << [recOutrasDericadasOriginarias: newMapReceitas["REC"].recOutrasDericadasOriginarias + movReceita.valorRealizado]; break; // com natureza ainda não enquadrada em nenhum linha do relatório
      }
  }
}

// dados da fonte saldoInicialEmDinheiro
def fonteSaldoInicial = Dados.contabilidade.v1.saldoInicialEmDinheiro
def camposSaldoIni = "valor"
def criterioSaldoIni = "data = $dataInicial and entidade.id in (${listaEntidade.join(',')})"
fonteSaldoInicial = fonteSaldoInicial.busca(campos: camposSaldoIni, criterio: criterioSaldoIni)
for(saldoIni in fonteSaldoInicial){
    newMapSaldos["SALDOS"] << [
        caixaEquivalenteCaixaInicial: newMapSaldos["SALDOS"].caixaEquivalenteCaixaInicial + saldoIni.valor,
        caixaEquivalenteCaixaFinal: newMapSaldos["SALDOS"].caixaEquivalenteCaixaFinal + saldoIni.valor  // este valor esta sendo somando tambem porque o saldo final considera junto a linha 'Caixa e Equivalentes de caixa inicial'
    ]
}


// DADOS DOS QUADROS
def indexList = 0 // essa variavel servirá para pegar o indice de linhas que precisam ser alimentadas após serem inseridas no relatório, no caso dos ingressos, que temos varias linhas com essa descrição, ai o find não irá resolver.
def listFirstReport = [];
def listQuadroTransferencias = [];
def listQuadroDesenbolso = [];
def listQuadroDivida = [];

// QAUDRO 1.
def totalFluxoCaixaAtividadesOperacionais = 0.00
def totalFluxoCaixaAtividadesOperacionaisAnoAnt = 0.00
listFirstReport << [linha: "FLUXO DE CAIXA DAS ATIVIDADES OPERACIONAIS", valor: 0.00, valorAnoAnterior: 0.00, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false] // TODO : Totalizador
def totalIngressFluxoCaixaAtivOpe = (newMapReceitas["REC"].recTributaria +
        newMapReceitas["REC"].recContraibuicoes +
        newMapReceitas["REC"].recPatrimonial +
        newMapReceitas["REC"].recAgropecuaria +
        newMapReceitas["REC"].recIndustrial +
        newMapReceitas["REC"].recServicos +
        newMapReceitas["REC"].remuDisponibilidades +
        newMapReceitas["REC"].recOutrasDericadasOriginarias) // total de ingressos fluxo de caixa das atividades operacionais

def totalIngressFluxoCaixaAtivOpeAnoAnt = (newMapReceitasAnoAnt["REC"].recTributaria +
        newMapReceitasAnoAnt["REC"].recContraibuicoes +
        newMapReceitasAnoAnt["REC"].recPatrimonial +
        newMapReceitasAnoAnt["REC"].recAgropecuaria +
        newMapReceitasAnoAnt["REC"].recIndustrial +
        newMapReceitasAnoAnt["REC"].recServicos +
        newMapReceitasAnoAnt["REC"].remuDisponibilidades +
        newMapReceitasAnoAnt["REC"].recOutrasDericadasOriginarias) // total de ingressos fluxo de caixa das atividades operacionais

listFirstReport << [linha: "${textReport([desc: 'Ingressos', negrito: true])}", valor: 0.00, valorAnoAnterior: 0.00, valorString: textReport([desc: totalIngressFluxoCaixaAtivOpe, negrito: true, numero: true]), valorStringAnoAnterior: textReport([desc: totalIngressFluxoCaixaAtivOpeAnoAnt, negrito: true, numero: true]), quebraLinha: false, divisao: false]
indexList = (listFirstReport.size() - 1)
listFirstReport << [linha: "  Impostos, Taxas e Contribuições de Melhoria", valor: newMapReceitas['REC'].recTributaria, valorAnoAnterior: newMapReceitasAnoAnt['REC'].recTributaria,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Receita de Contribuições", valor: newMapReceitas['REC'].recContraibuicoes, valorAnoAnterior: newMapReceitasAnoAnt['REC'].recContraibuicoes,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Receita Patrimonial", valor: newMapReceitas['REC'].recPatrimonial, valorAnoAnterior: newMapReceitasAnoAnt['REC'].recPatrimonial,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Receita Agropecuária", valor: newMapReceitas['REC'].recAgropecuaria, valorAnoAnterior: newMapReceitasAnoAnt['REC'].recAgropecuaria,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Receita Industrial", valor: newMapReceitas['REC'].recIndustrial, valorAnoAnterior: newMapReceitasAnoAnt['REC'].recIndustrial, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Receita Serviços", valor: newMapReceitas['REC'].recServicos, valorAnoAnterior: newMapReceitasAnoAnt['REC'].recServicos, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Remuneração das Disponibilidades", valor: newMapReceitas['REC'].remuDisponibilidades, valorAnoAnterior: newMapReceitasAnoAnt['REC'].remuDisponibilidades, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Outras Receitas/Ingressos Operacionais", valor: newMapReceitas['REC'].recOutrasDericadasOriginarias, valorAnoAnterior: newMapReceitasAnoAnt['REC'].recOutrasDericadasOriginarias,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Transferências recebidas", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false] // TODO: trasnfCorrentesRecebidas
def totalIntergovernamentais = (newMapReceitas["REC"].transfCorrentesUniao +
        newMapReceitas["REC"].transfCorrentesEstadoDF +
        newMapReceitas["REC"].transfCorrentesMunicipios)
def totalIntergovernamentaisAnoAnt = (newMapReceitasAnoAnt["REC"].transfCorrentesUniao +
        newMapReceitasAnoAnt["REC"].transfCorrentesEstadoDF +
        newMapReceitasAnoAnt["REC"].transfCorrentesMunicipios)
if(isAnalitico) {
    listFirstReport << [linha: "    Intergovernamentais", valor: totalIntergovernamentais, valorAnoAnterior: totalIntergovernamentaisAnoAnt, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "      da União", valor: newMapReceitas["REC"].transfCorrentesUniao, valorAnoAnterior: newMapReceitasAnoAnt["REC"].transfCorrentesUniao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "      de Estados e Distrito Federal", valor: newMapReceitas["REC"].transfCorrentesEstadoDF, valorAnoAnterior: newMapReceitasAnoAnt["REC"].transfCorrentesEstadoDF, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "      de Municípios", valor: newMapReceitas["REC"].transfCorrentesMunicipios, valorAnoAnterior: newMapReceitasAnoAnt["REC"].transfCorrentesMunicipios, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Intragovernamentais", valor: newMapReceitas["REC"].intraGovernamentais, valorAnoAnterior: newMapReceitasAnoAnt["REC"].intraGovernamentais, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Outras transferências recebidas", valor: newMapReceitas["REC"].recOutrasTransRecebidas, valorAnoAnterior: newMapReceitasAnoAnt["REC"].recOutrasTransRecebidas, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
}
//listFirstReport << [linha: "  Outros ingressos operacionais", valor: newMapDisponibilidade["DISP"].dispOutrosIngressosOperacionais, valorAnoAnterior: newMapDisponibilidadeAnoAnt["DISP"].dispOutrosIngressosOperacionais, valorString : "", valorStringAnoAnterior : "", quebraLinha: false, divisao : false]
def trasnfCorrentesRecebidas = (totalIntergovernamentais +
        newMapReceitas["REC"].intraGovernamentais +
        newMapReceitas["REC"].recOutrasTransRecebidas)
def trasnfCorrentesRecebidasAnoAnt = (totalIntergovernamentaisAnoAnt +
        newMapReceitasAnoAnt["REC"].intraGovernamentais +
        newMapReceitasAnoAnt["REC"].recOutrasTransRecebidas)

totalIngressFluxoCaixaAtivOpe  = totalIngressFluxoCaixaAtivOpe + (trasnfCorrentesRecebidas + newMapDisponibilidade["DISP"].dispOutrosIngressosOperacionais) // atualizando o total de ingressos do FC ativo operacional
totalIngressFluxoCaixaAtivOpeAnoAnt  = totalIngressFluxoCaixaAtivOpeAnoAnt + (trasnfCorrentesRecebidasAnoAnt + newMapDisponibilidadeAnoAnt["DISP"].dispOutrosIngressosOperacionais) // atualizando o total de ingressos do FC ativo operacional

listFirstReport[indexList]['valorString'] = textReport([desc: totalIngressFluxoCaixaAtivOpe, negrito: true, numero: true]) // atualizando o valor da linha
listFirstReport[indexList]['valorStringAnoAnterior'] = textReport([desc: totalIngressFluxoCaixaAtivOpeAnoAnt, negrito: true, numero: true])  // atualizando o valor da linha

totalFluxoCaixaAtividadesOperacionais = totalIngressFluxoCaixaAtivOpe // alimentando o total do quadro
totalFluxoCaixaAtividadesOperacionaisAnoAnt = totalIngressFluxoCaixaAtivOpeAnoAnt // alimentando o total do quadro

listFirstReport.find{it -> it.linha == "  Transferências recebidas"}['valor'] = trasnfCorrentesRecebidas; // update no valor da linha
listFirstReport.find{it -> it.linha == "  Transferências recebidas"}['valorAnoAnterior'] = trasnfCorrentesRecebidasAnoAnt; // update no valor da linha

listFirstReport << [linha: "", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: true, divisao: false]

listQuadroTransferencias << [linha: "TRANSFERÊNCIAS CORRENTES RECEBIDAS", valor: 0.00, valorAnoAnterior: 0.00, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false] // TODO: Totalizador
listQuadroTransferencias << [linha: "Intergovernamentais", valor: totalIntergovernamentais, valorAnoAnterior: totalIntergovernamentaisAnoAnt, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "    da União", valor: newMapReceitas["REC"].transfCorrentesUniao, valorAnoAnterior: newMapReceitasAnoAnt["REC"].transfCorrentesUniao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "    de Estados e Distrito Federal", valor: newMapReceitas["REC"].transfCorrentesEstadoDF, valorAnoAnterior: newMapReceitasAnoAnt["REC"].transfCorrentesEstadoDF, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "    de Municípios", valor: newMapReceitas["REC"].transfCorrentesMunicipios, valorAnoAnterior: newMapReceitasAnoAnt["REC"].transfCorrentesMunicipios, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "Intragovernamentais", valor: newMapReceitas["REC"].intraGovernamentais, valorAnoAnterior: newMapReceitasAnoAnt["REC"].intraGovernamentais, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "Outras transferências recebidas", valor: newMapReceitas["REC"].recOutrasTransRecebidas, valorAnoAnterior: newMapReceitasAnoAnt["REC"].recOutrasTransRecebidas, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: true, divisao: false]
listQuadroTransferencias << [linha: "${textReport([desc: 'Total das Transferências Recebidas', negrito: true, italico: true])}", valor: trasnfCorrentesRecebidas, valorAnoAnterior: trasnfCorrentesRecebidasAnoAnt, valorString: textReport([desc: trasnfCorrentesRecebidas, negrito: true, numero: true]), valorStringAnoAnterior: textReport([desc: trasnfCorrentesRecebidasAnoAnt, negrito: true, numero: true]), quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: true, divisao: false]

listFirstReport << [linha: "${textReport([desc: 'Desembolsos', negrito: true])}", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
indexList = (listFirstReport.size() - 1)
def totalPessoalDemaisDespesas = ( newMapDespesa["DESP"].despPessesoalLegislativa +
        newMapDespesa["DESP"].despPessesoalJudiciaria +
        newMapDespesa["DESP"].despPessesoalEssencial +
        newMapDespesa["DESP"].despPessesoalAdministracao +
        newMapDespesa["DESP"].despPessesoalDefesa +
        newMapDespesa["DESP"].despPessesoalSeguranca +
        newMapDespesa["DESP"].despPessesoalRelacoes +
        newMapDespesa["DESP"].despPessesoalAssistencia +
        newMapDespesa["DESP"].despPessesoalPrevidencia +
        newMapDespesa["DESP"].despPessesoalSaude +
        newMapDespesa["DESP"].despPessesoalTrabalho +
        newMapDespesa["DESP"].despPessesoalEducacao +
        newMapDespesa["DESP"].despPessesoalCultura +
        newMapDespesa["DESP"].despPessesoalDireitos +
        newMapDespesa["DESP"].despPessesoalUrbanismo +
        newMapDespesa["DESP"].despPessesoalHabitacao +
        newMapDespesa["DESP"].despPessesoalSaneamento +
        newMapDespesa["DESP"].despPessesoalGestao +
        newMapDespesa["DESP"].despPessesoalCiencia +
        newMapDespesa["DESP"].despPessesoalAgricultura +
        newMapDespesa["DESP"].despPessesoalOrganizacao +
        newMapDespesa["DESP"].despPessesoalIndustria +
        newMapDespesa["DESP"].despPessesoalComercio +
        newMapDespesa["DESP"].despPessesoalComunicacoes +
        newMapDespesa["DESP"].despPessesoalEnergia +
        newMapDespesa["DESP"].despPessesoalTransporte +
        newMapDespesa["DESP"].despPessesoalDesporto +
        newMapDespesa["DESP"].despPessesoalEncargos)

def totalPessoalDemaisDespesasAnoAnt = ( newMapDespesaAnoAnt["DESP"].despPessesoalLegislativa +
        newMapDespesaAnoAnt["DESP"].despPessesoalJudiciaria +
        newMapDespesaAnoAnt["DESP"].despPessesoalEssencial +
        newMapDespesaAnoAnt["DESP"].despPessesoalAdministracao +
        newMapDespesaAnoAnt["DESP"].despPessesoalDefesa +
        newMapDespesaAnoAnt["DESP"].despPessesoalSeguranca +
        newMapDespesaAnoAnt["DESP"].despPessesoalRelacoes +
        newMapDespesaAnoAnt["DESP"].despPessesoalAssistencia +
        newMapDespesaAnoAnt["DESP"].despPessesoalPrevidencia +
        newMapDespesaAnoAnt["DESP"].despPessesoalSaude +
        newMapDespesaAnoAnt["DESP"].despPessesoalTrabalho +
        newMapDespesaAnoAnt["DESP"].despPessesoalEducacao +
        newMapDespesaAnoAnt["DESP"].despPessesoalCultura +
        newMapDespesaAnoAnt["DESP"].despPessesoalDireitos +
        newMapDespesaAnoAnt["DESP"].despPessesoalUrbanismo +
        newMapDespesaAnoAnt["DESP"].despPessesoalHabitacao +
        newMapDespesaAnoAnt["DESP"].despPessesoalSaneamento +
        newMapDespesaAnoAnt["DESP"].despPessesoalGestao +
        newMapDespesaAnoAnt["DESP"].despPessesoalCiencia +
        newMapDespesaAnoAnt["DESP"].despPessesoalAgricultura +
        newMapDespesaAnoAnt["DESP"].despPessesoalOrganizacao +
        newMapDespesaAnoAnt["DESP"].despPessesoalIndustria +
        newMapDespesaAnoAnt["DESP"].despPessesoalComercio +
        newMapDespesaAnoAnt["DESP"].despPessesoalComunicacoes +
        newMapDespesaAnoAnt["DESP"].despPessesoalEnergia +
        newMapDespesaAnoAnt["DESP"].despPessesoalTransporte +
        newMapDespesaAnoAnt["DESP"].despPessesoalDesporto +
        newMapDespesaAnoAnt["DESP"].despPessesoalEncargos)

listFirstReport << [linha: "  Pessoal e demais despesas", valor: totalPessoalDemaisDespesas, valorAnoAnterior: totalPessoalDemaisDespesasAnoAnt, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
if(isAnalitico) {
    listFirstReport << [linha: "    Legislativa", valor: newMapDespesa["DESP"].despPessesoalLegislativa, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalLegislativa, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Judiciária", valor: newMapDespesa["DESP"].despPessesoalJudiciaria, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalJudiciaria, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Essencial à Justiça", valor: newMapDespesa["DESP"].despPessesoalEssencial, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalEssencial, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Administração", valor: newMapDespesa["DESP"].despPessesoalAdministracao, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalAdministracao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Defesa Nacional", valor: newMapDespesa["DESP"].despPessesoalDefesa, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalDefesa, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Segurança Pública", valor: newMapDespesa["DESP"].despPessesoalSeguranca, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalSeguranca, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Relações Exteriores", valor: newMapDespesa["DESP"].despPessesoalRelacoes, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalRelacoes, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Assistência Social", valor: newMapDespesa["DESP"].despPessesoalAssistencia, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalAssistencia, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Previdência Social", valor: newMapDespesa["DESP"].despPessesoalPrevidencia, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalPrevidencia, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Saúde", valor: newMapDespesa["DESP"].despPessesoalSaude, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalSaude, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Trabalho", valor: newMapDespesa["DESP"].despPessesoalTrabalho, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalTrabalho, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Educação", valor: newMapDespesa["DESP"].despPessesoalEducacao, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalEducacao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Cultura", valor: newMapDespesa["DESP"].despPessesoalCultura, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalCultura, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Direitos da Cidadania", valor: newMapDespesa["DESP"].despPessesoalDireitos, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalDireitos, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Urbanismo", valor: newMapDespesa["DESP"].despPessesoalUrbanismo, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalUrbanismo, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Habitação", valor: newMapDespesa["DESP"].despPessesoalHabitacao, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalHabitacao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Saneamento", valor: newMapDespesa["DESP"].despPessesoalSaneamento, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalSaneamento, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Gestão Ambiental", valor: newMapDespesa["DESP"].despPessesoalGestao, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalGestao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Ciência e Tecnologia", valor: newMapDespesa["DESP"].despPessesoalCiencia, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalCiencia, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Agricultura", valor: newMapDespesa["DESP"].despPessesoalAgricultura, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalAgricultura, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Organização Agrária", valor: newMapDespesa["DESP"].despPessesoalOrganizacao, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalOrganizacao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Indústria", valor: newMapDespesa["DESP"].despPessesoalIndustria, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalIndustria, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Comércio e Serviços", valor: newMapDespesa["DESP"].despPessesoalComercio, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalComercio, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Comunicações", valor: newMapDespesa["DESP"].despPessesoalComunicacoes, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalComunicacoes, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Energia", valor: newMapDespesa["DESP"].despPessesoalEnergia, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalEnergia, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Transporte", valor: newMapDespesa["DESP"].despPessesoalTransporte, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalTransporte, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Desporto e Lazer", valor: newMapDespesa["DESP"].despPessesoalDesporto, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalDesporto, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Encargos Especiais", valor: newMapDespesa["DESP"].despPessesoalEncargos, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalEncargos, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
}

listQuadroDesenbolso << [linha: "Legislativa", valor: newMapDespesa["DESP"].despPessesoalLegislativa, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalLegislativa, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Judiciária", valor: newMapDespesa["DESP"].despPessesoalJudiciaria, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalJudiciaria, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Essencial à Justiça", valor: newMapDespesa["DESP"].despPessesoalEssencial, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalEssencial, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Administração", valor: newMapDespesa["DESP"].despPessesoalAdministracao, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalAdministracao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Defesa Nacional", valor: newMapDespesa["DESP"].despPessesoalDefesa, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalDefesa, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Segurança Pública", valor: newMapDespesa["DESP"].despPessesoalSeguranca, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalSeguranca, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Relações Exteriores", valor: newMapDespesa["DESP"].despPessesoalRelacoes, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalRelacoes, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Assistência Social", valor: newMapDespesa["DESP"].despPessesoalAssistencia, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalAssistencia, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Previdência Social", valor: newMapDespesa["DESP"].despPessesoalPrevidencia, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalPrevidencia, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Saúde", valor: newMapDespesa["DESP"].despPessesoalSaude, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalSaude, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Trabalho", valor: newMapDespesa["DESP"].despPessesoalTrabalho, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalTrabalho, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Educação", valor: newMapDespesa["DESP"].despPessesoalEducacao, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalEducacao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Cultura", valor: newMapDespesa["DESP"].despPessesoalCultura, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalCultura, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Direitos da Cidadania", valor: newMapDespesa["DESP"].despPessesoalDireitos, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalDireitos, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Urbanismo", valor: newMapDespesa["DESP"].despPessesoalUrbanismo, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalUrbanismo, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Habitação", valor: newMapDespesa["DESP"].despPessesoalHabitacao, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalHabitacao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Saneamento", valor: newMapDespesa["DESP"].despPessesoalSaneamento, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalSaneamento, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Gestão Ambiental", valor: newMapDespesa["DESP"].despPessesoalGestao, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalGestao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Ciência e Tecnologia", valor: newMapDespesa["DESP"].despPessesoalCiencia, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalCiencia, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Agricultura", valor: newMapDespesa["DESP"].despPessesoalAgricultura, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalAgricultura, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Organização Agrária", valor: newMapDespesa["DESP"].despPessesoalOrganizacao, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalOrganizacao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Indústria", valor: newMapDespesa["DESP"].despPessesoalIndustria, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalIndustria, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Comércio e Serviços", valor: newMapDespesa["DESP"].despPessesoalComercio, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalComercio, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Comunicações", valor: newMapDespesa["DESP"].despPessesoalComunicacoes, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalComunicacoes, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Energia", valor: newMapDespesa["DESP"].despPessesoalEnergia, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalEnergia, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Transporte", valor: newMapDespesa["DESP"].despPessesoalTransporte, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalTransporte, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Desporto e Lazer", valor: newMapDespesa["DESP"].despPessesoalDesporto, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalDesporto, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "Encargos Especiais", valor: newMapDespesa["DESP"].despPessesoalEncargos, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].despPessesoalEncargos, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: true, divisao: false]
listQuadroDesenbolso << [linha: "${textReport([desc: 'Total dos Desembolsos de Pessoal e Demais Despesas por Função', negrito: true, italico: true])}", valor: totalPessoalDemaisDespesas, valorAnoAnterior: totalPessoalDemaisDespesasAnoAnt, valorString: textReport([desc: totalPessoalDemaisDespesas, negrito: true, numero: true]), valorStringAnoAnterior: textReport([desc: totalPessoalDemaisDespesasAnoAnt, negrito: true, numero: true]), quebraLinha: false, divisao: false]
listQuadroDesenbolso << [linha: "", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: true, divisao: false]

def totalJurosEncargosDivida = ( newMapDespesa["DESP"].jurosCorrMonetariaDividaInterna +
        newMapDespesa["DESP"].jurosCorrMonetariaDividaExterna +
        newMapDespesa["DESP"].outrosEncargosDivida )

def totalJurosEncargosDividaAnoAnt = ( newMapDespesaAnoAnt["DESP"].jurosCorrMonetariaDividaInterna +
        newMapDespesaAnoAnt["DESP"].jurosCorrMonetariaDividaExterna +
        newMapDespesaAnoAnt["DESP"].outrosEncargosDivida )

listFirstReport << [linha: "  Juros e encargos da dívida", valor: totalJurosEncargosDivida, valorAnoAnterior: totalJurosEncargosDividaAnoAnt,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
if (isAnalitico){
    listFirstReport << [linha: "    Juros e Correção Monetária da Dívida Interna", valor: newMapDespesa["DESP"].jurosCorrMonetariaDividaInterna, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].jurosCorrMonetariaDividaInterna,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Juros e Correção Monetária da Dívida Externa", valor: newMapDespesa["DESP"].jurosCorrMonetariaDividaExterna, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].jurosCorrMonetariaDividaExterna,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Outros Encargos da Dívida", valor: newMapDespesa["DESP"].outrosEncargosDivida, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].outrosEncargosDivida,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
}
listFirstReport << [linha: "  Transferências concedidas", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]

listQuadroDivida << [linha: "Juros e Correção Monetária da Dívida Interna", valor: newMapDespesa["DESP"].jurosCorrMonetariaDividaInterna, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].jurosCorrMonetariaDividaInterna,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDivida << [linha: "Juros e Correção Monetária da Dívida Externa", valor: newMapDespesa["DESP"].jurosCorrMonetariaDividaExterna, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].jurosCorrMonetariaDividaExterna,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDivida << [linha: "Outros Encargos da Dívida", valor: newMapDespesa["DESP"].outrosEncargosDivida, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].outrosEncargosDivida,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroDivida << [linha: "", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: true, divisao: false]
listQuadroDivida << [linha: "${textReport([desc: 'Total dos Juros e Encargos da Dívida', negrito: true, italico: true])}", valor: totalJurosEncargosDivida, valorAnoAnterior: totalJurosEncargosDividaAnoAnt, valorString: textReport([desc: totalJurosEncargosDivida, negrito: true, numero: true]), valorStringAnoAnterior: textReport([desc: totalJurosEncargosDividaAnoAnt, negrito: true, numero: true]), quebraLinha: false, divisao: false]
listQuadroDivida << [linha: "", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: true, divisao: false]

def totalTransCorrConIntergovernamentais = ( newMapDespesa["DESP"].interGovUniao +
        newMapDespesa["DESP"].interGovEstadosDF +
        newMapDespesa["DESP"].interGovMunicipios)

def totalTransCorrConIntergovernamentaisAnoAnt = ( newMapDespesaAnoAnt["DESP"].interGovUniao +
        newMapDespesaAnoAnt["DESP"].interGovEstadosDF +
        newMapDespesaAnoAnt["DESP"].interGovMunicipios)

if(isAnalitico) {
    listFirstReport << [linha: "    Intergovernamentais", valor: totalTransCorrConIntergovernamentais, valorAnoAnterior: totalTransCorrConIntergovernamentaisAnoAnt, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "      a União", valor: newMapDespesa["DESP"].interGovUniao, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].interGovUniao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "      a Estados e Distrito Federal", valor: newMapDespesa["DESP"].interGovEstadosDF, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].interGovEstadosDF, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "      a Municípios", valor: newMapDespesa["DESP"].interGovMunicipios, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].interGovMunicipios, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Intragovernamentais", valor: newMapDespesa["DESP"].interGovernamentais, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].interGovernamentais, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
    listFirstReport << [linha: "    Outras transferências concedidas", valor: newMapDespesa["DESP"].interGovOutrasTransfConcedidas, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].interGovOutrasTransfConcedidas, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
}

listFirstReport << [linha: "  Outros desembolsos operacionais", valor: newMapDisponibilidade["DISP"].dispOutrosDesembolsosOperacionais, valorAnoAnterior: newMapDisponibilidadeAnoAnt["DISP"].dispOutrosDesembolsosOperacionais, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]

def totalTransferenciasCorrentesConcedidas = ( totalTransCorrConIntergovernamentais +
        newMapDespesa["DESP"].interGovernamentais +
        newMapDespesa["DESP"].interGovOutrasTransfConcedidas)

def totalTransferenciasCorrentesConcedidasAnoAnt = ( totalTransCorrConIntergovernamentaisAnoAnt +
        newMapDespesaAnoAnt["DESP"].interGovernamentais +
        newMapDespesaAnoAnt["DESP"].interGovOutrasTransfConcedidas)

listFirstReport.find{it -> it.linha == "  Transferências concedidas"}['valor'] = totalTransferenciasCorrentesConcedidas; // update no valor da linha
listFirstReport.find{it -> it.linha == "  Transferências concedidas"}['valorAnoAnterior'] = totalTransferenciasCorrentesConcedidasAnoAnt; // update no valor da linha

listQuadroTransferencias << [linha: "TRANSFERÊNCIAS CONCEDIDAS", valor: 0.00, valorAnoAnterior: 0.00, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "Intergovernamentais", valor: totalTransCorrConIntergovernamentais, valorAnoAnterior: totalTransCorrConIntergovernamentaisAnoAnt, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "    a União", valor: newMapDespesa["DESP"].interGovUniao, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].interGovUniao, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "    a Estados e Distrito Federal", valor: newMapDespesa["DESP"].interGovEstadosDF, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].interGovEstadosDF, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "    a Municípios", valor: newMapDespesa["DESP"].interGovMunicipios, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].interGovMunicipios, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "Intragovernamentais", valor: newMapDespesa["DESP"].interGovernamentais, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].interGovernamentais, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "Outras transferências concedidas", valor: newMapDespesa["DESP"].interGovOutrasTransfConcedidas, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].interGovOutrasTransfConcedidas, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: true, divisao: false]
listQuadroTransferencias << [linha: "${textReport([desc: 'Total das Transferências Concedidas', negrito: true, italico: true])}", valor: totalTransferenciasCorrentesConcedidas, valorAnoAnterior: totalTransferenciasCorrentesConcedidasAnoAnt, valorString: textReport([desc: totalTransferenciasCorrentesConcedidas, negrito: true, numero: true]), valorStringAnoAnterior: textReport([desc: totalTransferenciasCorrentesConcedidasAnoAnt, negrito: true, numero: true]), quebraLinha: false, divisao: false]
listQuadroTransferencias << [linha: "", valor: 0.00, valorAnoAnterior: 0.00, valorString: "", valorStringAnoAnterior: "", quebraLinha: true, divisao: false]

def totalDesenbolsoFluxoCaixaAtivOpe = ( totalPessoalDemaisDespesas +
        totalJurosEncargosDivida +
        totalTransferenciasCorrentesConcedidas +
        newMapDisponibilidade["DISP"].dispOutrosDesembolsosOperacionais)

def totalDesenbolsoFluxoCaixaAtivOpeAnoAnt = ( totalPessoalDemaisDespesasAnoAnt +
        totalJurosEncargosDividaAnoAnt +
        totalTransferenciasCorrentesConcedidasAnoAnt +
        newMapDisponibilidadeAnoAnt["DISP"].dispOutrosDesembolsosOperacionais)

listFirstReport[indexList]['valorString'] = textReport([desc: totalDesenbolsoFluxoCaixaAtivOpe, negrito: true, numero: true])
listFirstReport[indexList]['valorStringAnoAnterior'] = textReport([desc: totalDesenbolsoFluxoCaixaAtivOpeAnoAnt, negrito: true, numero: true])

totalFluxoCaixaAtividadesOperacionais = totalFluxoCaixaAtividadesOperacionais - totalDesenbolsoFluxoCaixaAtivOpe // finalizando o total do quadro  'FLUXO DE CAIXA DAS ATIVIDADES OPERACIONAIS'
totalFluxoCaixaAtividadesOperacionaisAnoAnt = totalFluxoCaixaAtividadesOperacionaisAnoAnt - totalDesenbolsoFluxoCaixaAtivOpeAnoAnt // finalizando o total do quadro  'FLUXO DE CAIXA DAS ATIVIDADES OPERACIONAIS'

listFirstReport << [linha: "${textReport([desc: 'Fluxos de caixa líquido das atividades operacionais (I)', negrito: true, italico: true])}", valor: 0.00, valorAnoAnterior: 0.00, valorString: textReport([desc: totalFluxoCaixaAtividadesOperacionais, negrito: true, italico: true,numero: true]), valorStringAnoAnterior: textReport([desc: totalFluxoCaixaAtividadesOperacionaisAnoAnt, negrito: true, italico: true,numero: true]), quebraLinha: false, divisao: true]
listFirstReport << [linha: "", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: true, divisao: false]

// QAUDRO 2.
listFirstReport << [linha: "FLUXO DE CAIXA DAS ATIVIDADES DE INVESTIMENTO", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
def totalIngressFluxoCaixaAtivInvest = (newMapReceitas["REC"].alienacaoBens +
        newMapReceitas["REC"].amortEmprestimosConcedidos ) // TODO: Quando a linha 'Outros ingressos de investimentos' tiver valor temos que colocar aqui.

def totalIngressFluxoCaixaAtivInvestAnoAnt = (newMapReceitasAnoAnt["REC"].alienacaoBens +
        newMapReceitasAnoAnt["REC"].amortEmprestimosConcedidos +
        investimentosOutrosInvestimentosAnoAnterior) // TODO: Quando a linha 'Outros ingressos de investimentos' tiver valor temos que colocar aqui.

listFirstReport << [linha: "${textReport([desc: 'Ingressos', negrito: true])}", valor: 0.00, valorAnoAnterior: 0.00,valorString: textReport([desc: totalIngressFluxoCaixaAtivInvest, negrito: true, numero: true]), valorStringAnoAnterior: textReport([desc: totalIngressFluxoCaixaAtivInvestAnoAnt, negrito: true, numero: true]), quebraLinha: false, divisao: false]

//indexList = (listFirstReport.size() - 1)
listFirstReport << [linha: "  Alienação de bens", valor: newMapReceitas["REC"].alienacaoBens, valorAnoAnterior: newMapReceitasAnoAnt["REC"].alienacaoBens,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Amortização de empréstimos e financiamentos concedidos", valor: newMapReceitas["REC"].amortEmprestimosConcedidos, valorAnoAnterior: newMapReceitasAnoAnt["REC"].amortEmprestimosConcedidos, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Outros ingressos de investimentos", valor: 0.00, valorAnoAnterior: investimentosOutrosInvestimentosAnoAnterior,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]

def totalDesembolsoFluxoCaixaAtivInvest = (newMapDespesa["DESP"].desembolsoAquisicaoAtivoNaoCirculante +
        newMapDespesa["DESP"].desembolsoConcessaoEmprestimosFinanciamentos +
        newMapDespesa["DESP"].desembolsoOutrosInvestimentos)

def totalDesembolsoFluxoCaixaAtivInvestAnoAnt = (newMapDespesaAnoAnt["DESP"].desembolsoAquisicaoAtivoNaoCirculante +
        newMapDespesaAnoAnt["DESP"].desembolsoConcessaoEmprestimosFinanciamentos +
        newMapDespesaAnoAnt["DESP"].desembolsoOutrosInvestimentos)

listFirstReport << [linha: "${textReport([desc: 'Desembolsos', negrito: true])}", valor: 0.00, valorAnoAnterior: 0.00, valorString: textReport([desc: totalDesembolsoFluxoCaixaAtivInvest, negrito: true, numero: true]), valorStringAnoAnterior: textReport([desc: totalDesembolsoFluxoCaixaAtivInvestAnoAnt, negrito: true, numero: true]), quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Aquisição de ativo não circulante", valor: newMapDespesa["DESP"].desembolsoAquisicaoAtivoNaoCirculante, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].desembolsoAquisicaoAtivoNaoCirculante,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Concessão de empréstimos e financiamentos", valor: newMapDespesa["DESP"].desembolsoConcessaoEmprestimosFinanciamentos, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].desembolsoConcessaoEmprestimosFinanciamentos,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Outros desembolsos de investimentos", valor: newMapDespesa["DESP"].desembolsoOutrosInvestimentos, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].desembolsoOutrosInvestimentos, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "${textReport([desc: 'Fluxos de caixa líquido das atividades de investimento (II)', negrito: true, italico: true])}", valor: 0.00, valorAnoAnterior: 0.00, valorString: textReport([desc: (totalIngressFluxoCaixaAtivInvest - totalDesembolsoFluxoCaixaAtivInvest), negrito: true, italico: true, numero: true]), valorStringAnoAnterior: textReport([desc: (totalIngressFluxoCaixaAtivInvestAnoAnt - totalDesembolsoFluxoCaixaAtivInvestAnoAnt), negrito: true, italico: true, numero: true]), quebraLinha: false, divisao: true]
listFirstReport << [linha: "", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: true, divisao: false]

// QADRO 3.
listFirstReport << [linha: "FLUXOS DE CAIXA DAS ATIVIDADES DE FINANCIAMENTO", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
def totalIngressFluxoCaixaAtivFinanciamento = (newMapReceitas["REC"].operacaoCredito +
        newMapReceitas["REC"].integCapitalSocial +
        newMapReceitas["REC"].transCapitalRecebidas +
        newMapDisponibilidade["DISP"].dispOutrosIngressosFinanciamento)

def totalIngressFluxoCaixaAtivFinanciamentoAnoAnt = (newMapReceitasAnoAnt["REC"].operacaoCredito +
        newMapReceitasAnoAnt["REC"].integCapitalSocial +
        newMapReceitasAnoAnt["REC"].transCapitalRecebidas +
        newMapDisponibilidadeAnoAnt["DISP"].dispOutrosIngressosFinanciamento)

listFirstReport << [linha: "${textReport([desc: 'Ingressos', negrito: true])}", valor: 0.00, valorAnoAnterior: 0.00,valorString: textReport([desc: totalIngressFluxoCaixaAtivFinanciamento, negrito: true, numero: true]), valorStringAnoAnterior: textReport([desc: totalIngressFluxoCaixaAtivFinanciamentoAnoAnt, negrito: true, numero: true]), quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Operações de crédito", valor: newMapReceitas["REC"].operacaoCredito, valorAnoAnterior: newMapReceitasAnoAnt["REC"].operacaoCredito, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Integração do capital social de empresas dependentes", valor: newMapReceitas["REC"].integCapitalSocial, valorAnoAnterior: newMapReceitasAnoAnt["REC"].integCapitalSocial, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
//listFirstReport << [linha: "  Transferências de capital recebidas", valor: newMapReceitas["REC"].transCapitalRecebidas, valorAnoAnterior: newMapReceitasAnoAnt["REC"].transCapitalRecebidas, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Outros ingressos de financiamento", valor: newMapDisponibilidade["DISP"].dispOutrosIngressosFinanciamento, valorAnoAnterior: newMapDisponibilidadeAnoAnt["DISP"].dispOutrosIngressosFinanciamento, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]

def totalDesenbolsoFluxoCaixaAtivFinanciamento = (newMapDespesa["DESP"].desembolsoAmortizacaoRefinanciamentoDivida +
        newMapDespesa["DESP"].desembolsoOutrosFinanciamentos +
        newMapDisponibilidade["DISP"].dispOutrosDesembolsosFinanciamentos)

def totalDesenbolsoFluxoCaixaAtivFinanciamentoAnoAnt = (newMapDespesaAnoAnt["DESP"].desembolsoAmortizacaoRefinanciamentoDivida +
        newMapDespesaAnoAnt["DESP"].desembolsoOutrosFinanciamentos +
        newMapDisponibilidadeAnoAnt["DISP"].dispOutrosDesembolsosFinanciamentos)

listFirstReport << [linha: "${textReport([desc: 'Desembolsos', negrito: true])}", valor: 0.00, valorAnoAnterior: 0.00, valorString: textReport([desc: totalDesenbolsoFluxoCaixaAtivFinanciamento, negrito: true, numero: true]), valorStringAnoAnterior: textReport([desc: totalDesenbolsoFluxoCaixaAtivFinanciamentoAnoAnt, negrito: true, numero: true]), quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Amortização / Refinanciamento da dívida", valor: newMapDespesa["DESP"].desembolsoAmortizacaoRefinanciamentoDivida, valorAnoAnterior: newMapDespesaAnoAnt["DESP"].desembolsoAmortizacaoRefinanciamentoDivida, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "  Outros desembolsos de financiamentos", valor: (newMapDespesa["DESP"].desembolsoOutrosFinanciamentos + newMapDisponibilidade["DISP"].dispOutrosDesembolsosFinanciamentos), valorAnoAnterior: (newMapDespesaAnoAnt["DESP"].desembolsoOutrosFinanciamentos + newMapDisponibilidadeAnoAnt["DISP"].dispOutrosDesembolsosFinanciamentos),valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "${textReport([desc: 'Fluxos de caixa líquido das atividades de financiamento (III)', negrito: true, italico: true])}", valor: 0.00, valorAnoAnterior: 0.00, valorString: textReport([desc: (totalIngressFluxoCaixaAtivFinanciamento - totalDesenbolsoFluxoCaixaAtivFinanciamento), negrito: true, italico: true, numero: true]), valorStringAnoAnterior: textReport([desc: (totalIngressFluxoCaixaAtivFinanciamentoAnoAnt - totalDesenbolsoFluxoCaixaAtivFinanciamentoAnoAnt), negrito: true, italico: true, numero: true]), quebraLinha: false, divisao: false]
def i = totalFluxoCaixaAtividadesOperacionais
def ii = (totalIngressFluxoCaixaAtivInvest - totalDesembolsoFluxoCaixaAtivInvest)
def iii = (totalIngressFluxoCaixaAtivFinanciamento - totalDesenbolsoFluxoCaixaAtivFinanciamento)

def iAnoAnt = totalFluxoCaixaAtividadesOperacionaisAnoAnt
def iiAnoAnt = (totalIngressFluxoCaixaAtivInvestAnoAnt - totalDesembolsoFluxoCaixaAtivInvestAnoAnt)
def iiiAnoAnt = (totalIngressFluxoCaixaAtivFinanciamentoAnoAnt - totalDesenbolsoFluxoCaixaAtivFinanciamentoAnoAnt)
listFirstReport << [linha: "${textReport([desc: 'GERAÇÃO LÍQUIDA DE CAIXA E EQUIVALENTE DE CAIXA (I+II+III)', negrito: true])}", valor: 0.00, valorAnoAnterior: 0.00, valorString: textReport([desc: (i + ii + iii), negrito: true, numero: true]), valorStringAnoAnterior: textReport([desc: (iAnoAnt + iiAnoAnt + iiiAnoAnt), negrito: true, numero: true]), quebraLinha: false, divisao: true]

def diferenca = Numeros.arredonda(((newMapSaldos["SALDOS"].caixaEquivalenteCaixaInicial - newMapSaldos["SALDOS"].caixaEquivalenteCaixaFinal) +  (i + ii + iii)),2)
def diferencaAnoAnt = Numeros.arredonda(((newMapSaldosAnoAnt["SALDOS"].caixaEquivalenteCaixaInicial - newMapSaldosAnoAnt["SALDOS"].caixaEquivalenteCaixaFinal) + (iAnoAnt + iiAnoAnt + iiiAnoAnt)),2)

listFirstReport << [linha: "", valor: 0.00, valorAnoAnterior: 0.00,valorString: "", valorStringAnoAnterior: "", quebraLinha: true, divisao: false]
listFirstReport << [linha: "Caixa e Equivalentes de caixa inicial", valor: newMapSaldos["SALDOS"].caixaEquivalenteCaixaInicial, valorAnoAnterior: newMapSaldosAnoAnt["SALDOS"].caixaEquivalenteCaixaInicial, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]
listFirstReport << [linha: "Caixa e Equivalentes de caixa final", valor: newMapSaldos["SALDOS"].caixaEquivalenteCaixaFinal, valorAnoAnterior: newMapSaldosAnoAnt["SALDOS"].caixaEquivalenteCaixaFinal, valorString: "", valorStringAnoAnterior: "", quebraLinha: false, divisao: false]

if(isExercicioAnt){
    if (diferenca != 0.00 || diferencaAnoAnt != 0.00) {
        listFirstReport << [linha: "${textReport([desc: 'Diferença ((CX Inicial - CX Final) + (I+II+III))'])}", valor: 0.00, valorAnoAnterior: 0.00, valorString: textReport([desc: diferenca, numero: true]).replaceAll(/<style>|<\/style>/,''), valorStringAnoAnterior: textReport([desc: diferencaAnoAnt, numero: true]).replaceAll(/<style>|<\/style>/,''), quebraLinha: false, divisao: true]
    }
}else{
    if (diferenca != 0.00) {
        listFirstReport << [linha: "${textReport([desc: 'Diferença ((CX Inicial - CX Final) + (I+II+III))'])}", valor: 0.00, valorAnoAnterior: 0.00, valorString: textReport([desc: diferenca, numero: true]).replaceAll(/<style>|<\/style>/,''), valorStringAnoAnterior: textReport([desc: diferencaAnoAnt, numero: true]).replaceAll(/<style>|<\/style>/,''), quebraLinha: false, divisao: true]
    }
}

// def unionList = (listFirstReport + listQuadroTransferencias + listQuadroDesenbolso + listQuadroDivida ).flatten()
def unionList = (listFirstReport).flatten()
for(ii=0;ii<=unionList.size()-1;ii++){
    if(unionList[ii].linha != ""){
        if(unionList[ii]['valorString'] != ""){
            unionList[ii]['valorString'] = unionList[ii].valorString.replaceAll(/<style isBold='true'>|<\/style>|<style isBold='true'  isItalic='true'>/,'')
            unionList[ii]['valorStringAnoAnterior'] = unionList[ii].valorStringAnoAnterior.replaceAll(/<style isBold='true'>|<\/style>|<style isBold='true'  isItalic='true'>/,'')
        }else{
            unionList[ii]['valorString'] = textReport([desc: unionList[ii].valor, numero: true])
            unionList[ii]['valorStringAnoAnterior'] = textReport([desc: unionList[ii].valorAnoAnterior, numero: true])
        }
    }
}



fonte.inserirLinha([
        listFirstReport: listFirstReport,
        listQuadroTransferencias: listQuadroTransferencias,
        listQuadroDesenbolso: listQuadroDesenbolso,
        listQuadroDivida: listQuadroDivida,
        listaAssinaturas: listaAssinaturas,
        listReportCSV: unionList,
        siaficIdentificacao: siaficIdentificacao
])

retornar fonte
def fonteDados = importar "vdc.fonte.dados"
def script = importar "vdc.script"
def numeros = importar "vdc.numeros"
def criterios = importar "vdc.criterios"

// imprimir "CONTABIL"
// fonte = Dados.contabilidade.v1.entidades.busca(campos: "id,nome", criterio : "id = $contextoExecucao.idEntidade")
// for(i in fonte) imprimir i;
// imprimir "-------------------------------"
// imprimir "PATRIMONIO"
// fonte = Dados.patrimonio.v1.entidades.busca(campos: "id,nome",criterio : "id = $contextoExecucao.idEntidade")
// for(i in fonte) imprimir i;
// def isPatrim = ((Dados.patrimonio.v1.entidades.busca(campos: "id,nome",criterio : "id = $contextoExecucao.idEntidade",primeiro : true)?.id?:null) == null ? false : true)
def isPatrim = ((Dados.patrimonio.v1.bens.busca(criterio: "entidade.id = $contextoExecucao.idEntidade",campos: "id",primeiro:true)?.id?:null) == null ? false : true)
imprimir isPatrim

def newMapBalancete = [:]
def newMapPatrim = [:]
def inconsistencias = []

def params = script.resolver(parametros)
// Bens móveis: 1231, 1239101, 1238101, 1238103, 1238105
// Bens imóveis: 1232, 1239102, 1238102, 1238104, 1238106
// Bens intangíveis: 124

def filtroBalancete = "(conta.mascara like '1231*'"
filtroBalancete += " or conta.mascara like '1239101*'"
filtroBalancete += " or conta.mascara like '1238101*'"
filtroBalancete += " or conta.mascara like '1238103*'"
filtroBalancete += " or conta.mascara like '1238105*'"
filtroBalancete += " or conta.mascara like '1232*'"
filtroBalancete += " or conta.mascara like '1239102*'"
filtroBalancete += " or conta.mascara like '1238102*'"
filtroBalancete += " or conta.mascara like '1238104*'"
filtroBalancete += " or conta.mascara like '1238106*'"
filtroBalancete += " or conta.mascara like '124*')"
filtroBalancete += " and conta.tipo = 'A'"

def buscaBalanceteDinamico = { filtro ->
    dadosBalanceteDinamico = fonteDados.balanceteDinamico().busca(criterio: filtro,
                                                                campos: "conta(mascara, mascaraFormatada, descricao), saldoAnterior, saldoAtual, totalDebito, totalCredito",
                                                                parametros: fonteDados.pathParamsBalanceteDinamico_GET(params))
    return dadosBalanceteDinamico
}

def indetifyPatrimonio(param){
    tipoPatrimonio = null
    switch(param) {
        case {it.expressao(~/^1231.*|^1239101.*|123810[135].*/).encontrouPadrao() == true} : 
            tipoPatrimonio = "MOVEIS"
            break;
        case {it.expressao(~/^1232.*|^1239102.*|^123810[246].*/).encontrouPadrao() == true} :            
            tipoPatrimonio = "IMOVEIS"
            break;
        case {it.expressao(~/124.*/).encontrouPadrao() == true } :            
            tipoPatrimonio = "INTANGIVEIS"
            break;
    }
    return tipoPatrimonio
}

// GET DADOS CONTABIL
if(isPatrim){
    for(ln in buscaBalanceteDinamico(filtroBalancete)){
        def tipoPatrim = indetifyPatrimonio(ln.conta.mascara)
        if(newMapBalancete[tipoPatrim]){
            newMapBalancete[tipoPatrim].saldoPatrim += ln.saldoAtual
        }else{
            newMapBalancete[tipoPatrim] = [saldoPatrim : ln.saldoAtual]
        }
    }
}

// GET DADOS PATRIM
if(isPatrim){
    def dtTombamento = params.dataFinal + "T23:59:59" 
    def filter = "entidade.id = $params.entidadeId and (organograma.entidadeGestora = $params.entidadeId or organograma.entidadeGestora is null)"
        filter += " and tipoBem.classificacao in ('IMOVEIS','INTANGIVEIS','MOVEIS') and dhTombamento <= $dtTombamento"
    def fields = "id,descricao,vlSaldo,tipoBem(classificacao),grupoBem(id,descricao),organograma.entidadeGestora,dhTombamento,"
        fields += "entidade(nomeMunicipio, nomeEstado, cep, cnpj, telefone, nome, endereco, numero, bairro)"
    def dtPatrimFim = parametros.dataFinal.valor
    dtPatrimFim = Datas.adicionaSegundos(Datas.dataHora(dtPatrimFim.ano,dtPatrimFim.mes ,dtPatrimFim.dia , 23, 59), 59).formatar("dd/MM/yyyy HH:mm:ss")
    def fonteMovimentos = Dados.patrimonio.v1.bensSaldos.busca(campos: fields,criterio : filter, parametros : [dhSaldo : dtPatrimFim] )

    for(itemMovimentos in fonteMovimentos){
        def descricaoTipoBem = itemMovimentos.tipoBem.classificacao;
        if(newMapPatrim[descricaoTipoBem]){
            newMapPatrim[descricaoTipoBem] << [ saldoPatrim:  newMapPatrim[descricaoTipoBem].saldoPatrim + itemMovimentos.vlSaldo ]
        }else{
            newMapPatrim[descricaoTipoBem] = [ saldoPatrim: itemMovimentos.vlSaldo]
        }
    }
}

// validação 
for(type in ['MOVEIS','IMOVEIS','INTANGIVEIS']){
    if(newMapPatrim[type]?.saldoPatrim  != newMapBalancete[type]?.saldoPatrim){
        def vlPatrim = newMapPatrim[type]?.saldoPatrim?:0.00
        def vlContabil = newMapBalancete[type]?.saldoPatrim?:0.00
        def dif = vlContabil - vlPatrim
         //imprimir "VALOR PATRIMONIAL : $vlPatrim"
         //imprimir "VALOR CONTABIL : $vlContabil"
         //imprimir "DIFERENÇA : $dif"
      if(dif != 0.00) {
        inconsistencias << [descricao: "Problemas entre o confronto dos saldos patrimoniais.", 
                            valor: "$type",
                            detalhes: ["Saldo conta contábil": numeros.formata(vlContabil),
                                    "Saldo patrimônio": numeros.formata(vlPatrim),
                                    "Diferença": numeros.formata(dif)]
        ]
      }
    }
}

script.anexar([titulo: "Saldo imobilizado/intangível físico versus saldo imobilizado/intangível contábil",
            validacao: "Foram encontradas classes de bens com saldos desequilibrados entre físico (Patrimônio Cloud) versus contábil (Contábil Cloud: grupos \"1.2.3 Imobilizado\" e \"1.2.4 Intangível\") na presente data da validação ${parametros.dataFinal.valor.formatar('dd/MM/yyyy')}.",
            nomeCampoDescricao: "Problema",
            nomeCampoValor: "Tipo patrimônio",
            inconsistencias: inconsistencias])
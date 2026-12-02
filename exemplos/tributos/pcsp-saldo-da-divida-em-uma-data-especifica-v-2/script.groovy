// Fontes de dados
fonteTributos = Dados.tributos.v2
fonteDividas = fonteTributos.dividas
fonteAcrescimos = fonteTributos.acrescimos.dividas
fonteCalcula = fonteTributos.acrescimos.dividaValor.calcula

// Importações de utilitários
def enumerador = importar("enumerador")
def montarfiltros = importar("montarfiltros")

// Configuração inicial
dataBase = parametros.dataBase?.valor ?: Datas.hoje()
dataCorte = dataBase.formatar('yyyy-MM-dd')
def nomeArquivo = "${Datas.formatar(Datas.hoje(), 'dd-MM-yyyy_hh-mm-ss')}_situacao_divida.CSV"
def arquivo = Arquivo.novo(nomeArquivo, 'csv', [encoding: 'UTF-8', entreAspas: 'N', delimitador: ';'])

criterioDividaBasico = "((situacao in ('ABERTO', 'SUSPENSA', 'PARCELADA')) or dataQuitacao > '${dataCorte}' or dataCancelamento > '${dataCorte}' or dataPrescricao > '${dataCorte}') and dataInscricao <= '${dataCorte}'";
//criterioDividaBasico += " and id in (182846800)"


mapaCreditoTributario = [:]

criterioCreditoDivida = ""
se (parametros.idCreditoExcessao?.selecionados?.size() > 0){
 criterioCreditoDivida = "(creditoTributario.id not in (" + parametros.idCreditoExcessao?.selecionados?.join(',') + "))";
}senao{
  se(parametros.idCredito?.selecionado != ''){
  criterioCreditoDivida = "(creditoTributario.id in (" + parametros.idCredito?.selecionado + "))"}
}

criterioDivida = montarfiltros.juntar([
criterioCreditoDivida, criterioDividaBasico
]);

def processarDividas(divida) {
    def situacao = divida.situacaoDivida.valor

  
    if ((divida.valorTributoInscrito != divida.valorTributoAtual && situacao != 'PARCELADA' && situacao != 'PAGA_PARCELAMENTO') || situacao == 'CANCELADA' || situacao == 'SUSPENSA' || situacao == 'PRESCRITA'){
        situacao = "RECALCULAR"
    }
  
    if (situacao == 'PARCELADA') {
        situacao = "RECALCULAR"
        Dados.tributos.v2.parcelamentos.busca(criterio: "situacao = 'ABERTO' and divida.id = ${divida.id} and dtParcelamento <= ${dataCorte}").each {
            situacao = "PARCELADA"
        }
    }
    if (situacao == 'PAGA_PARCELAMENTO' && divida.dataQuitacao.formatar('yyyy-MM-dd') > dataCorte) { //15/04/2012
        situacao = "RECALCULAR"
        Dados.tributos.v2.parcelamentos.busca(criterio: "situacao = 'ABERTO' and divida.id = ${divida.id} and dtParcelamento <= ${dataCorte}").each {
            situacao = 'PARCELADA'
        }
      if (situacao != 'PARCELADA') { // 22/04/2025
         Dados.tributos.v2.parcelamentos.busca(criterio: "situacao = 'QUITADO' and divida.id = ${divida.id} and dtParcelamento <= ${dataCorte}").each {
            situacao = 'PAGA_PARCELAMENTO'
        }
      }
    } 
    def chaveMapa = "${divida.creditoTributario.id}_${situacao}".trim()
    mapaCreditoTributario[chaveMapa] = mapaCreditoTributario.get(chaveMapa, [
        idDividas: [], chave: divida.creditoTributario.id, situacao: situacao,
        valorTributoAtual: 0.0, valorCorrecaoAtual: 0.0, valorJurosAtual: 0.0, valorMultaAtual: 0.0, valorDevido: 0.0
    ])
    mapaCreditoTributario[chaveMapa].idDividas << divida.id
}

fonteDividas.busca(criterio: criterioDivida).each { processarDividas(it) }

def calcularValores(valores) {
    def idDividas = valores.idDividas
  
    switch (valores.situacao) {
        case 'ABERTO':
            idDividas.collate(100).each { lote ->
                def acrescimos = fonteAcrescimos.calcula(parametros: ["dividas": lote.join(','), "dataBase": dataBase])
                acrescimos.each { acc ->
                    valores.valorDevido += acc.total ?: 0
                    valores.valorJurosAtual += acc.juro ?: 0
                    valores.valorCorrecaoAtual += acc.correcao ?: 0
                    valores.valorMultaAtual += acc.multa ?: 0
                    valores.valorTributoAtual += acc.valor ?: 0
                }
            }
            break
        case 'PARCELADA':
            idDividas.each { divida ->
                fonteTributos.parcelamentos.receitas.busca(criterio: "divida.id = ${divida}").each { rec ->
                    valores.valorDevido += rec.valorTributo + rec.valorCorrecao + rec.valorJuro + rec.valorMulta
                    valores.valorJurosAtual += rec.valorJuro
                    valores.valorCorrecaoAtual += rec.valorCorrecao
                    valores.valorMultaAtual += rec.valorMulta
                    valores.valorTributoAtual += rec.valorTributo
                }
                fonteTributos.pagamentos.detalhes.busca(criterio: "dataPagamento <= ${dataCorte} and tipoPagamento in ('NORMAL','INDEVIDO') and dataHoraEstorno is null and divida.id = ${divida}").each {
                  if (it.pagamento.parcela.parcelamento.situacao.valor == "ABERTO") { 
                    valores.valorDevido -= ((it.valorPagoLancado + it.valorPagoCorrecaoParcelada + it.valorPagoJurosParcelado + it.valorPagoMultaParcelada) + (it.valorDescontoConcedidoLancado + it.valorDescontoConcedidoCorrecao + it.valorDescontoConcedidoJuros + it.valorDescontoConcedidoMulta))
                    valores.valorTributoAtual -= (it.valorPagoLancado + it.valorDescontoConcedidoLancado)
                    valores.valorCorrecaoAtual -= (it.valorPagoCorrecaoParcelada + it.valorDescontoConcedidoCorrecao)
                    valores.valorJurosAtual -= (it.valorPagoJurosParcelado + it.valorDescontoConcedidoJuros)
                    valores.valorMultaAtual -= (it.valorPagoMultaParcelada + it.valorDescontoConcedidoMulta)
                  }
                }
            }
            break
        case 'PAGA_PARCELAMENTO': //22/04/2025
            idDividas.each { divida ->
                fonteTributos.parcelamentos.receitas.busca(criterio: "divida.id = ${divida}").each { rec ->
                    valores.valorDevido += rec.valorTributo + rec.valorCorrecao + rec.valorJuro + rec.valorMulta
                    valores.valorJurosAtual += rec.valorJuro
                    valores.valorCorrecaoAtual += rec.valorCorrecao
                    valores.valorMultaAtual += rec.valorMulta
                    valores.valorTributoAtual += rec.valorTributo
                }
                fonteTributos.pagamentos.detalhes.busca(criterio: "dataPagamento <= ${dataCorte} and tipoPagamento in ('NORMAL','INDEVIDO') and dataHoraEstorno is null and divida.id = ${divida}").each {
                  if (it.pagamento.parcela.parcelamento.situacao.valor == "QUITADO") { 
                    valores.valorDevido -= ((it.valorPagoLancado + it.valorPagoCorrecaoParcelada + it.valorPagoJurosParcelado + it.valorPagoMultaParcelada) + (it.valorDescontoConcedidoLancado + it.valorDescontoConcedidoCorrecao + it.valorDescontoConcedidoJuros + it.valorDescontoConcedidoMulta))
                    valores.valorTributoAtual -= (it.valorPagoLancado + it.valorDescontoConcedidoLancado)
                    valores.valorCorrecaoAtual -= (it.valorPagoCorrecaoParcelada + it.valorDescontoConcedidoCorrecao)
                    valores.valorJurosAtual -= (it.valorPagoJurosParcelado + it.valorDescontoConcedidoJuros)
                    valores.valorMultaAtual -= (it.valorPagoMultaParcelada + it.valorDescontoConcedidoMulta)
                  }
                }
            }
            break
        case 'RECALCULAR':
            def recalcular = [:]
            idDividas.each { divida ->
                fonteTributos.dividas.receitas.busca(criterio: "divida.id = ${divida}").each { receitas ->
                    def valorInscritoReceita = receitas.valorTributoInscrito - receitas.valorRemissao
                    def hasPagto = false;
                    fonteTributos.pagamentos.detalhes.busca(criterio: "tipoPagamento in ('NORMAL','INDEVIDO') and dataHoraEstorno is null and divida.id = ${divida} and idReceita = ${receitas.creditoReceita.receita.id}").each {
                      if (it.pagamento.dataPagamento.formatar('yyyy-MM-dd') <= dataCorte) {
                        valorInscritoReceita -= it.valorPagoLancado
                      }
                        hasPagto = true
                    }
                    if (!hasPagto) {
                      valorInscritoReceita = receitas.valorTributoAtual;
                    }
                    receitasDivida = recalcular[divida]?recalcular[divida].receitas:[]
                    receitasDivida << [idReceita: receitas.id, valor: valorInscritoReceita]
                    recalcular[divida] = [idDivida: divida, receitas: receitasDivida]
                }
            }
            recalcular.each { lote,key ->
                def acrescimos = fonteCalcula.calculaDividasValor(parametros: ["dataBase": dataBase], conteudo: [key])
                acrescimos.each { acc ->
                    valores.valorDevido += acc.total ?: 0
                    valores.valorJurosAtual += acc.juro ?: 0
                    valores.valorCorrecaoAtual += acc.correcao ?: 0
                    valores.valorMultaAtual += acc.multa ?: 0
                    valores.valorTributoAtual += acc.valor ?: 0
                }
            }
            break
        default:
            idDividas.each { divida ->
                def dadosDividas = fonteTributos.dividas.busca(criterio: "id = ${divida}", primeiro: true)
                valores.valorDevido += dadosDividas.valorTributoInscrito
                valores.valorTributoAtual += dadosDividas.valorTributoInscrito
            }
    }
}

mapaCreditoTributario.each { _, valores -> calcularValores(valores) }

def mapaUnificado = [:]
mapaCreditoTributario.each { chaveMapa, dados ->
    def chave = dados.chave
    mapaUnificado[chave] = mapaUnificado.get(chave, [
        idDividas: [], chave: chave,
        valorTributoAtual: 0.0, valorCorrecaoAtual: 0.0, valorJurosAtual: 0.0, valorMultaAtual: 0.0, valorDevido: 0.0
    ])
    mapaUnificado[chave].idDividas.addAll(dados.idDividas)
    mapaUnificado[chave].valorTributoAtual += dados.valorTributoAtual
    mapaUnificado[chave].valorCorrecaoAtual += dados.valorCorrecaoAtual
    mapaUnificado[chave].valorJurosAtual += dados.valorJurosAtual
    mapaUnificado[chave].valorMultaAtual += dados.valorMultaAtual
    mapaUnificado[chave].valorDevido += dados.valorDevido
}

arquivo.escrever("DATA_BASE;CREDITO_TRIBUTARIO_ID;NOME_CREDITO_TRIBUTARIO;VALOR_TOTAL_DIVIDA;VALOR_TOTAL_CORRECAO;VALOR_TOTAL_JUROS;VALOR_TOTAL_MULTA;VALOR_TOTAL_DEVIDO;LISTA_DIVIDAS")
arquivo.novaLinha()

mapaUnificado.each { chave, valores ->
  imprimir valores
    def creditoTributario = fonteTributos.creditosTributarios.busca(criterio: "id = ${valores.chave}", primeiro: true)
    arquivo.escrever("${dataBase.formatar('yyyy-MM-dd')};${creditoTributario.id};${creditoTributario?.descricao ?: 'N/A'};${valores.valorTributoAtual};${valores.valorCorrecaoAtual};${valores.valorJurosAtual};${valores.valorMultaAtual};${valores.valorDevido};${valores.idDividas}")
    arquivo.novaLinha()
}

Resultado.arquivo(arquivo)
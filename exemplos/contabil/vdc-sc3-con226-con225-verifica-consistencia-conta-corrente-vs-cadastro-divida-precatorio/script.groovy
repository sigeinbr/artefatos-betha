def script = importar "vdc.script"
def utilitarios = importar "utilitarios_contabil_cloud";

def params = script.resolver(parametros)
def mesFinal = params.dataFinal.substring(5,7).toInteger();

def mapDados = [:];
def inconsistencias = [];


def getDescricaoDocumento = { tipoDocumento ->

  descricaoTipoDocumento = tipoDocumento;

  switch(tipoDocumento) {
    case 'PAGAMENTO': descricaoTipoDocumento = 'Pagamento de empenho'; break;
    case ['ANULACAO_PAGAMENTO','ANULACAO_BAIXA_PAGAMENTO','ANULACAO_RECURSO_RETENCAO_PAGAMENTO']: descricaoTipoDocumento = 'Anulação de pagamento de empenho'; break;
    case ['BAIXA_DESPESA_EXTRA','DESPESA_EXTRA']: descricaoTipoDocumento = 'Despesa extra'; break;
    case ['ANULACAO_PAGAMENTO_DESPESA_EXTRA','ANULACAO_DESPESA_EXTRA']: descricaoTipoDocumento = 'Anulação de despesa extra'; break ;
    case ['ANULACAO_BAIXA_DESPESA_EXTRA','ANULACAO_CLASSIFICACAO_DESPESA_EXTRA']: descricaoTipoDocumento = 'Anulação de despesa extra'; break;
    case 'ANULACAO_RECURSO_RETENCAO_DESPESA_EXTRA': descricaoTipoDocumento = 'Anulação de despesa extra'; break;
    case 'ARRECADACAO_ORCAMENTARIA': descricaoTipoDocumento = 'Arrecadação Orçamentária'; break;
    case 'ANULACAO_ARRECADACAO_ORCAMENTARIA': descricaoTipoDocumento = 'Anulação de arrecadação Orçamentária'; break ;
    case 'ARRECADACAO_EXTRA_ORCAMENTARIA': descricaoTipoDocumento = 'Arrecadação Extraorçamentária'; break;
    case ['ANULACAO_ARRECADACAO_EXTRA','ANULACAO_ARRECADACAO_EXTRA_ORCAMENTARIA']: descricaoTipoDocumento = 'Anulação arrecadação Extraorçamentária'; break;
    case 'TRANSFERENCIA': descricaoTipoDocumento = 'Transferência'; break;
    case 'APLICACAO_BANCARIA': descricaoTipoDocumento = 'Aplicação'; break;
    case 'RESGATE_APLICACAO_BANCARIA': descricaoTipoDocumento = 'Resgate'; break;
    case 'DEPOSITO_BANCARIO': descricaoTipoDocumento = 'Depósito'; break;
    case 'SAQUE_BANCARIO': descricaoTipoDocumento = 'Saque'; break;
    case 'AJUSTE_BANCARIO': descricaoTipoDocumento = 'Ajuste bancário'; break;
    case 'DEVOLUCAO_RECEITA': descricaoTipoDocumento = 'Devolução de receita'; break;
    case 'LANCAMENTO_CONTABIL': descricaoTipoDocumento = 'Lançamento contábil manual'; break;
    case 'ESTORNO_LANCAMENTO_CONTABIL': descricaoTipoDocumento = 'Estorno de Lançamento contábil manual'; break;
    case 'AJUSTE_RECURSO': descricaoTipoDocumento = 'Ajuste de recurso'; break;
    case 'SALDO_INICIAL': descricaoTipoDocumento = 'Saldos iniciais'; break;
    case 'LANCAMENTO_ABERTURA': descricaoTipoDocumento = 'Lançamento de abertura'; break;
    case 'LANCAMENTO_ENCERRAMENTO': descricaoTipoDocumento = 'Lançamento de encerramento'; break;
    case 'EMPENHO': descricaoTipoDocumento = 'Empenho'; break;
    case 'ANULACAO_EMPENHO': descricaoTipoDocumento = 'Anulação de empenho'; break;
    case 'EM_LIQUIDACAO': descricaoTipoDocumento = 'Em liquidação'; break;
    case 'ANULACAO_EM_LIQUIDACAO': descricaoTipoDocumento = 'Anulação de em liquidação'; break;
    case 'LIQUIDACAO': descricaoTipoDocumento = 'Liquidação'; break;
    case 'ANULACAO_LIQUIDACAO': descricaoTipoDocumento = 'Anulação de liquidação'; break;
    case 'PRECATORIO': descricaoTipoDocumento = 'Precatório'; break;
    case 'ACRESCIMO_PRECATORIO': descricaoTipoDocumento = 'Acréscimo do precatório'; break;
    case 'CANCELAMENTO_PRECATORIO': descricaoTipoDocumento = 'Cancelamento do precatório'; break;
    case 'INCORPORACAO_JUROS_DIVIDA': descricaoTipoDocumento = 'Incorporação de juros na dívida'; break;
    case 'INCORPORACAO_ENCARGOS_DIVIDA': descricaoTipoDocumento = 'Incorporação de encargos na dívida'; break;
    case 'DIVIDA': descricaoTipoDocumento = 'Dívida'; break;
    case 'ACRESCIMO_DIVIDA': descricaoTipoDocumento = 'Acréscimo do principal da dívida'; break;
    case 'CANCELAMENTO_PRINCIPAL_DIVIDA': descricaoTipoDocumento = 'Cancelamento do principal da dívida'; break;
    case 'CANCELAMENTO_JUROS_DIVIDA': descricaoTipoDocumento = 'Cancelamento de juros da dívida'; break;
    case 'CANCELAMENTO_ENCARGOS_DIVIDA': descricaoTipoDocumento = 'Cancelamento de encargos da dívida'; break;
    case 'APLICACAO_BANCARIA': descricaoTipoDocumento = 'Aplicação bancária'; break;
    case 'RESGATE_APLICACAO_BANCARIA': descricaoTipoDocumento = 'Resgate de aplicação bancária'; break;
    case 'AJUSTE_BANCARIO': descricaoTipoDocumento = 'Ajuste bancário'; break;
    case 'DEPOSITO_BANCARIO': descricaoTipoDocumento = 'Depósito bancário'; break;
    case 'SAQUE_BANCARIO': descricaoTipoDocumento = 'Saque bancário'; break;
    case 'AJUSTE_RECURSO': descricaoTipoDocumento = 'Ajuste de recurso'; break;
  }

  return descricaoTipoDocumento

}


def getContaCorrente = {

  fonteRegistroContabil = Dados.contabilidade.v1.contaCorrenteRegistroContabil;

  camposRegistroContabil = "id, contaCorrenteRegistroContabilId, registroContabilId, tipo, data, valor, lote, descricao, historico, identificacao," 
  camposRegistroContabil += " componentes(propriedade,posicao,valor), documento(id,tipo,documentoOrigemId), conta(id,mascara,mascaraFormatada,descricao)"

  parametrosRegistroContabil = [ "exercicio": params.exercicio, "entidadeId":params.entidadeId, "configuracaoPlanoContasId": params.planoContasId ]

  filtroRegistroContabil = "lote in ('e-Sfinge') and componentes.propriedade in ('Ano contrato/precatório','Núm. contrato/precatório')"
  filtroRegistroContabil += " and (data >= $params.dataInicial and data <= $params.dataFinal)"

  dadosRegistroContabil = fonteRegistroContabil.busca(campos: camposRegistroContabil,
                                                      criterio: filtroRegistroContabil,
                                                      parametros: parametrosRegistroContabil)

  for(itemRegistroContabil in dadosRegistroContabil) {

    divida = "";
    anoDivida = "";

    descricaoDivida = "";
    descricaoAnoDivida = "";

    for(itComponente in itemRegistroContabil.componentes) {
        switch(itComponente.propriedade) {
          case "Ano contrato/precatório":
            anoDivida = itComponente.valor;
            descricaoAnoDivida = itComponente.propriedade;
          break;
          case "Núm. contrato/precatório":
            divida = itComponente.valor;
            descricaoDivida = itComponente.propriedade;
          break;
        }
    }

    chave = [ tipoDocumento: itemRegistroContabil.documento.tipo,
              idDocumento: itemRegistroContabil.documento.documentoOrigemId ]

    if(!mapDados[chave]) {
      mapDados[chave] = [ anoDivida: anoDivida,
                          descricaoAnoDivida: descricaoAnoDivida,
                          divida: divida,
                          numeroDivida: divida.expressao(~/[^A-Za-z0-9]/).substituirPor(""),
                          descricaoDivida: descricaoDivida,
                          contaCorrente: itemRegistroContabil.descricao,
                          loteContaCorrente: itemRegistroContabil.lote,
                          contaContabil: itemRegistroContabil.conta.mascaraFormatada,
                          descricaoContaContabil: itemRegistroContabil.conta.descricao,
                          data: itemRegistroContabil.data,
                          valor: itemRegistroContabil.valor,
                          achouCadastro: false ]
    }

  }

}


def getPrecatorios = {

  fontePrecatorios = Dados.contabilidade.v1.precatorios;
  camposPrecatorios = "id, numero, data, valor, especificacao, exercicio.ano"

  filtroPrecatorios = "entidade.id = $params.entidadeId"

  dadosPrecatorios = fontePrecatorios.busca(campos: camposPrecatorios,
                                            criterio: filtroPrecatorios,
                                            ordenacao: "numero")

  for(itemPrecatorio in dadosPrecatorios) {

    for(map in mapDados.findAll{ it.value.achouCadastro == false &&
                                 it.value.anoDivida == itemPrecatorio.exercicio.ano.toString() &&
                                 (it.value.divida == itemPrecatorio.numero || it.value.numeroDivida == itemPrecatorio.numero) }) {

      chave = [ tipoDocumento: map.key.tipoDocumento,
                idDocumento: map.key.idDocumento ]

      if(mapDados[chave]){
        mapDados[chave].put("achouCadastro", true)
      }

    }

  }

}


def getDividas = {

  fonteDividas = Dados.contabilidade.v1.dividas;
  camposDividas = "id, numero, data, valor, especificacao, exercicio.ano"

  filtroDividas = "entidade.id = $params.entidadeId"

  dadosDividas = fonteDividas.busca(campos: camposDividas,
                                    criterio: filtroDividas,
                                    ordenacao: "numero")

  for(itemDivida in dadosDividas) {

    for(map in mapDados.findAll{ it.value.achouCadastro == false &&
                                 it.value.anoDivida == itemDivida.exercicio.ano.toString() &&
                                 (it.value.divida == itemDivida.numero || it.value.numeroDivida == itemDivida.numero) }) {

      chave = [ tipoDocumento: map.key.tipoDocumento,
                idDocumento: map.key.idDocumento ]

      if(mapDados[chave]){
        mapDados[chave].put("achouCadastro", true)
      }

    }

  }

}



getContaCorrente();
getPrecatorios();
getDividas();



for(map in mapDados.findAll{ it.value.achouCadastro == false }
                   .sort{ a, b -> a.value.anoDivida <=> b.value.anoDivida ?:
                                  a.value.divida <=> b.value.divida }) {

  inconsistencias << [ descricao: map.value.contaContabil.concat(" - $map.value.descricaoContaContabil"),
                       valor: map.value.contaCorrente.concat(" ($map.value.loteContaCorrente)"),
                       detalhes: ["$map.value.descricaoAnoDivida": map.value.anoDivida,
                                  "$map.value.descricaoDivida": map.value.divida,
                                  "Documento": getDescricaoDocumento(map.key.tipoDocumento),
                                  "Data": map.value.data.format('dd/MM/yyyy'),
                                  "Valor": Numeros.arredonda(map.value.valor,2)] ]

}



script.anexar([titulo: "Conta corrente Dívida Fundada com valor incorreto para número e ano da operação",
               validacao: "Foram encontrados registros contábeis com conta corrente de dívida fundada inválido no período.",
               correcao: "Acesse o balancete dinâmico, filtrando pelo CC Dívida Fundada e analise as diferenças apresentadas, ou, entre em contato com seu suporte técnico. Complementarmente, abaixo listamos os itens que causam a diferença supracitada.",
               nomeCampoDescricao: "Conta contábil",
               nomeCampoValor: "Conta Corrente",
               inconsistencias: inconsistencias])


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

  filtroRegistroContabil = "conta.mascara like '1*' and lote in ('e-Sfinge') and componentes.propriedade in ('Núm. banco','Núm. agência','Núm. conta bancária')"
  filtroRegistroContabil += " and (data >= $params.dataInicial and data <= $params.dataFinal)"

  dadosRegistroContabil = fonteRegistroContabil.busca(campos: camposRegistroContabil,
                                                      criterio: filtroRegistroContabil,
                                                      parametros: parametrosRegistroContabil)

  for(itemRegistroContabil in dadosRegistroContabil) {

    numeroBanco = "";
    numeroAgencia = "";
    numeroConta = "";
    descricaoBanco = "";
    descricaoAgencia = "";
    descricaoConta = "";

    for(itComponente in itemRegistroContabil.componentes) {
        switch(itComponente.propriedade) {
          case "Núm. banco":
            numeroBanco = itComponente.valor;
            descricaoBanco = itComponente.propriedade;
          break;
          case "Núm. agência":
            numeroAgencia = itComponente.valor;
            descricaoAgencia = itComponente.propriedade;
          break;
          case "Núm. conta bancária":
            numeroConta = itComponente.valor;
            descricaoConta = itComponente.propriedade;
          break;
        }
    }

    chave = [ tipoDocumento: itemRegistroContabil.documento.tipo,
              idDocumento: itemRegistroContabil.documento.documentoOrigemId ]

    if(!mapDados[chave]) {
      mapDados[chave] = [ numeroBanco: numeroBanco,
                          descricaoBanco: descricaoBanco,
                          agencia: numeroAgencia,
                          numeroAgencia: numeroAgencia.replaceAll("-",""),
                          descricaoAgencia: descricaoAgencia,
                          conta: numeroConta,
                          numeroConta: numeroConta.replaceAll("-",""),
                          contaCorrente: itemRegistroContabil.descricao,
                          loteContaCorrente: itemRegistroContabil.lote,
                          descricaoConta: descricaoConta,
                          contaContabil: itemRegistroContabil.conta.mascaraFormatada,
                          descricaoContaContabil: itemRegistroContabil.conta.descricao,
                          data: itemRegistroContabil.data,
                          valor: itemRegistroContabil.valor,
                          achouCadastro: false ]
    }

  }
}


def getContasBancarias = {

  fonteContasBancarias = Dados.contabilidade.v1.contasBancariasEntidades;
  camposContasBancarias = "conta.banco(id,nome,numeroBanco), conta.agencia(id,nome,numeroAgencia,digitoAgencia), conta(id,numero,digito)"

  filtroContasBancarias = "entidade.id = $params.entidadeId"

  dadosContasBancarias = fonteContasBancarias.busca(campos: camposContasBancarias,
                                                    criterio: filtroContasBancarias,
                                                    ordenacao: "conta.id")

  for(itemConta in dadosContasBancarias) {
    
    numeroBanco = itemConta.conta.banco.numeroBanco
    numeroConta = itemConta.conta.numero.replaceAll("-","")
    digitoConta = itemConta.conta.digito
    numeroAgencia = itemConta.conta.agencia.numeroAgencia
    digitoAgencia = itemConta.conta.agencia.digitoAgencia
    

    for(map in mapDados.findAll{ it.value.numeroBanco == numeroBanco && 
                                 (it.value.numeroAgencia == "$numeroAgencia$digitoAgencia" || it.value.numeroAgencia == numeroAgencia) &&
                                 (it.value.numeroConta == "$numeroConta$digitoConta" || it.value.numeroConta == numeroConta) }) {

      chave = [ tipoDocumento: map.key.tipoDocumento,
                idDocumento: map.key.idDocumento ]

      if(mapDados[chave]){
        mapDados[chave].put("achouCadastro", true)
      }

    }

  }

}



getContaCorrente();
getContasBancarias();



for(map in mapDados.findAll{ it.value.achouCadastro == false }
                   .sort{ a, b -> a.value.numeroBanco <=> b.value.numeroBanco ?:
                                  a.value.numeroAgencia <=> b.value.numeroAgencia ?: 
                                  a.value.numeroConta <=> b.value.numeroConta }) {

  inconsistencias << [ descricao: map.value.contaContabil.concat(" - $map.value.descricaoContaContabil"),
                       valor: map.value.contaCorrente.concat(" ($map.value.loteContaCorrente)"),
                       detalhes: ["$map.value.descricaoBanco": map.value.numeroBanco,
                                  "$map.value.descricaoAgencia": map.value.agencia,
                                  "$map.value.descricaoConta": map.value.conta,
                                  "Documento": getDescricaoDocumento(map.key.tipoDocumento),
                                  "Data": map.value.data.format('dd/MM/yyyy'),
                                  "Valor": Numeros.arredonda(map.value.valor,2)] ]

}



// for(it in inconsistencias){
//   imprimir "inconsistencias: " + it
// }


script.anexar([titulo: "CON220 - Verifica consistência: Conta corrente vs Conta bancári",
               validacao: "Foram encontrados registros contábeis com conta corrente de conta bancária, inválido.",
               correcao: "Verificar conteúdo do conta corrente ou cadastro da conta bancária.",
               nomeCampoDescricao: "Conta contábil",
               nomeCampoValor: "Conta corrente",
               inconsistencias: inconsistencias])


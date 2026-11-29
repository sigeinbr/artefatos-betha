utilitarios = Scripts.utilitarios_contabil_cloud.importar()
def siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [
  data  : Esquema.data,
  numeroControle : Esquema.inteiro, 
  listaLancamento: Esquema.lista(
    Esquema.objeto([
      numControle : Esquema.inteiro,
      dataLanc  : Esquema.data,
      contaMasc : Esquema.caracter,
      contaDesc :  Esquema.caracter,
      historico :   Esquema.caracter,
      numeroControle : Esquema.inteiro,
      valorDebito : Esquema.numero,
      valorCredito : Esquema.numero
    ])),
  totalDebito : Esquema.numero,
  totalCredito : Esquema.numero,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                    cpf: Esquema.caracter,
                                    funcao: Esquema.caracter,
                                    complemento: Esquema.caracter ]),
  siaficIdentificacao: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema);

// parametros

entidade = parametros.entidade.valor
dataInicial = parametros.dataIni.valor
dataFinal = parametros.dataFim.valor
exercicio = Datas.ano(dataFinal)
dataInicial = dataInicial.formatar('yyyy-MM-dd');
dataFinal = dataFinal.formatar('yyyy-MM-dd');
codigoAssinatura = parametros.assinatura?.valor?:nulo;

// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
// imprimir "listaAssinaturas: $listaAssinaturas"

// parametros da fonte
planoContasId = Dados.contabilidade.v1.parametroEscrituracao.busca(campos: "configuracao.id",criterio : "entidade.id = $entidade and exercicio.ano = $exercicio",primeiro:true).configuracao.id
param = [
  entidadeId : entidade,
  exercicio : exercicio,
  configuracaoPlanoContasId : planoContasId
];

registroContabil = Dados.contabilidade.v1.registroContabil
camposFonte  = "documento(id, tipo, documentoOrigemId, tipoSubdocumento, subdocumentoOrigemId, documentoEscrituracaoId, documentoEscrituracaoNumeroControle, estorno),"
camposFonte += "exercicio(ano), entidade(id),registroContabilId,evento.numeroEvento,"
camposFonte += "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel),"
camposFonte += "valor, data, tipo, historico, identificacao"
criterioFonte = "data >= $dataInicial and data <= $dataFinal"
//ordenacaoFonte = "data,documento.documentoEscrituracaoNumeroControle,conta.mascara asc"
registroContabil = registroContabil.busca(campos: camposFonte, criterio : criterioFonte , /*ordenacao : ordenacaoFonte,*/ parametros : param)

arrayLanc = []
for(rgc in registroContabil) {
  arrayLanc << [
    numControle : (rgc?.documento?.documentoEscrituracaoNumeroControle?:0),
    idDocumento : BaseCodec.padrao64().decodifica(rgc.documento.id).texto(),
    subDocumentoOrigem  : (rgc?.documento?.subdocumentoOrigemId?:0),
    dataLanc : rgc.data,
    contaMasc : rgc.conta.mascaraFormatada, 
    contaDesc : rgc.conta.descricao,
    numeroControle : (rgc?.documento?.documentoEscrituracaoNumeroControle?:0),
    historico : rgc.historico ,
    valorDebito : ((rgc.tipo == "D") ? rgc.valor : 0.00) ,
    valorCredito : ((rgc.tipo == "C") ? rgc.valor : 0.00) 
  ]
}

arrayLanc = arrayLanc.groupBy{it.subMap('dataLanc', 
                                        'numControle',
                                        'idDocumento')}
.sort{a,b -> a.key.get('dataLanc') <=> b.key.get('dataLanc')  ?: 
  a.key.get('numControle') <=> b.key.get('numControle')  ?:
  a.key.get('idDocumento') <=> b.key.get('idDocumento')}
arrayLanc.each{ a,b -> 
  arrayLanc[a] = [
    listaLancamento : b.sort{c,d -> c.subDocumentoOrigem <=> d.subDocumentoOrigem ?: 
      c.contaMasc <=> d.contaMasc },
    totalDebito : b.sum{it.valorDebito},
    totalCredito : b.sum{it.valorCredito}
  ]
  
  // TODO : Se quisermos colocar depois um modo resumido que pegue apenas a conta e depois listar os lancamentos dessa conta, para não repetir sempre a conta, 
  // conseguiremos com essa logica que foi implementada ali acima utilizando o groupBy()
  fonte.inserirLinha([
    data : a.dataLanc,
    numeroControle : a.numControle,
    listaLancamento : arrayLanc[a].listaLancamento,
    totalDebito : arrayLanc[a].totalDebito,
    totalCredito : arrayLanc[a].totalCredito,
    listaAssinaturas : listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
  ]);
}

retornar fonte
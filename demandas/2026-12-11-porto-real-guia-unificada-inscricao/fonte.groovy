enderecoUtils = importar "endereco_utils"

esquemaContribuinte = Esquema.objeto([
  id: Esquema.inteiro,
  nome: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  endereco: Esquema.caracter
])
esquema = [
  contribuinte: esquemaContribuinte,
  vias: Esquema.lista(Esquema.objeto([
    representacaoNumerica: Esquema.caracter,
    codigoBarras: Esquema.caracter,
    dataDocumento: Esquema.data,
    dataProcessamento: Esquema.data,
    dataVencimento: Esquema.data,
    cedente: Esquema.caracter,
    agencia: Esquema.caracter,
    dataDocumento: Esquema.data,
    nroBaixa: Esquema.inteiro,
    nroParcela: Esquema.inteiro,
    carteira: Esquema.caracter,
    especieMoeda: Esquema.caracter,
    valorPagar: Esquema.numero,
    valorDesconto: Esquema.numero,
    taxaExpediente: Esquema.numero,
    informacoesGuia: Esquema.caracter,
    correcao: Esquema.numero,
    acrescimos: Esquema.numero,
    valorTotal: Esquema.numero,
    contribuinte: esquemaContribuinte
  ])),
  composicao: Esquema.lista(Esquema.objeto([
    sequencia: Esquema.inteiro,
    tipo: Esquema.caracter,
    ano: Esquema.inteiro,
    referente: Esquema.caracter,
    parcelamento: Esquema.caracter,
    nrParcelamento: Esquema.caracter,
    receita: Esquema.caracter,
    nroParcela: Esquema.inteiro, 
    dtVencimento: Esquema.data,
    valor: Esquema.numero,
    correcao: Esquema.numero,
    juros: Esquema.numero,
    multa: Esquema.numero,
    total: Esquema.numero
  ]))
];
fonte = Dados.dinamico.v2.novo(esquema);

fonteGuiaUnificada = Dados.tributos.v2.guiaUnificada;

guiaUnificada = fonteGuiaUnificada.busca(parametros: [
  idGuiaUnificada: parametros.idGuiaUnificada.valor
], primeiro: true);
enderecoContrib = Dados.tributos.v2.contribuintes.enderecos.busca(criterio:"idContribuinte = $guiaUnificada.contribuinte.id and principal = 'SIM'", primeiro:true)

contribuinte = [
  id: guiaUnificada.contribuinte.codigo,
  nome: guiaUnificada.contribuinte.nome,
  cpfCnpj: guiaUnificada.contribuinte.cpfCnpj,
  endereco: enderecoUtils.contribuinteEndereco(enderecoContrib, guiaUnificada.contribuinte.id)
]

//PEGANDO INFORMAÇÕES DA COMPOSIÇÃO DA GUIA UNIFICADA
compGuia = Dados.tributos.v2.guiaUnificada.composicao.busca(parametros:[idGuiaUnificada:guiaUnificada.id], primeiro:true)
informacoesGuia = "$compGuia.abreviaturaCredito - $compGuia.ano"

idsDivida = Dados.tributos.v2.guiaUnificada.composicao.busca(parametros:[idGuiaUnificada:guiaUnificada.id]).collect{it.divida.id}
se(idsDivida?:false){
  verificaDivida = Dados.tributos.v2.dividas.busca(criterio: "executada = 'SIM' and situacaoDivida = 'ABERTO' and id in (${idsDivida.join(",")})",primeiro:true)?:nulo
  se(verificaDivida != nulo){suspender "Dívidas ajuizadas não podem ter guias geradas, devem ser parceladas."}
}
se(compGuia.referente.tipo.valor == "IMOVEIS"){
  fonteImoveis = Dados.tributos.v2.imoveis;
  dadosImoveis = fonteImoveis.busca(criterio:"id = $compGuia.referente.id", primeiro:true)
  
  se(dadosImoveis?.id?:false){
    referencialCadastral = dadosImoveis?.inscricaoImobiliariaFormatada?.substring(0,14) + Caracteres.direita('000' + dadosImoveis?.unidade?:"", 3)
    informacoesGuia = "$informacoesGuia - $referencialCadastral"

  }
}

vias = [];

percorrer(de:1, ate:2){
  via = [
    representacaoNumerica: guiaUnificada.representacaoNumerica,
    codigoBarras: guiaUnificada.codigoBarras,
    dataVencimento: guiaUnificada.dtVencimento,
    cedente: guiaUnificada.convenio.cedente,
    //agencia: guiaUnificada.convenio.agenciaBancaria.nome,
    agencia: guiaUnificada.convenio.agenciaBancaria.nroAgencia + '-' + guiaUnificada.convenio.agenciaBancaria.digAgencia,
    dataDocumento: Datas.hoje(),
    dataProcessamento: Datas.hoje(),
    especieMoeda: guiaUnificada.siglaIndexador,
    nroBaixa: guiaUnificada.nroBaixa,
    nroParcela: 1,
    carteira: guiaUnificada.convenio.carteira,
    valorPagar: guiaUnificada.vlTotalGuiaUnificada,
    valorDesconto: guiaUnificada.vlDescontoGuiaUnificada,
    taxaExpediente: guiaUnificada.vlTaxaExpediente,
    informacoesGuia: informacoesGuia,
    correcao: 0,
    acrescimos: 0,
    valorTotal: 0,
    contribuinte: contribuinte
  ];
  vias << via;
}


composicao = [];
sequencia = 1;
inscricoes = [:]  // cache id do imóvel -> inscrição formatada
percorrer(fonteGuiaUnificada.composicao.busca(parametros: [
  idGuiaUnificada: parametros.idGuiaUnificada.valor
])) {
  referenteTexto = "${item.referente.identificador ?: ''}"
  se(item.referente?.tipo?.valor == "IMOVEIS" && item.referente?.id){
    idImovel = item.referente.id
    se(!inscricoes.containsKey(idImovel)){
      imovel = Dados.tributos.v2.imoveis.busca(criterio: "id = $idImovel", primeiro: true)
      inscricoes[idImovel] = imovel?.inscricaoImobiliariaFormatada ?: ''
    }
    se(inscricoes[idImovel]){
      referenteTexto = "$referenteTexto - ${inscricoes[idImovel]}"
    }
  }
  
  fonteTributos = Dados.tributos.v2;
  parcelamento = fonteTributos.parcelamentos.busca(criterio: "id = $item.referente.id",  primeiro: true);
  
  comp = [
    tipo: item.tipoLancamentoDescricao,
    ano: item.ano,
    referente: referenteTexto,
    
    parcelamento: item.referente.id,
    nrParcelamento: parcelamento.nroParcelamento,
    
    receita: item.abreviaturaCredito,
    nroParcela: item.nroParcela,
    dtVencimento: item.dtVencimentoParcela,
    valor: item.vlTributo,
    correcao: item.vlCorrecao,
    juros: item.vlJuros,
    multa: item.vlMulta,
    total: item.vlTotalParcela
  ]
  sequencia = sequencia + 1;
  composicao << comp
}




linha = [
  contribuinte: contribuinte,
  vias: vias,
  composicao: composicao.sort{it.nroParcela}
];

fonte.inserirLinha(linha);

retornar fonte;
// 2026-12-11
esquema  = [
  idContribuinte: Esquema.inteiro,
  nomeContribuinte: Esquema.caracter,
  codigoContribuinte: Esquema.caracter,
  ano: Esquema.inteiro,
  cpfCnpj: Esquema.caracter,
  numeroInscricao: Esquema.inteiro,
  executada: Esquema.caracter,
  protestada: Esquema.caracter,
  valorOriginal: Esquema.numero,
  valorCorrecao: Esquema.numero,
  valorMulta: Esquema.numero,
  valorJuros: Esquema.numero,
  valorTotal: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)

mapaDividas = [:]

fonteDividas = Dados.tributos.v2.dividas;
fonteAcrescimos = Dados.tributos.v2.acrescimos.dividas;

pContribuinteInicial = parametros.pContribuinteInicial.valor
pContribuinteFinal = parametros.pContribuinteFinal.valor
pExecutada = parametros.pExecutada.selecionado
pProtestada = parametros.pProtestada.selecionado

filtroDividas = "contribuinte.codigo = null"
filtroDividas = "situacaoDivida in ('ABERTO', 'PARCELADA')"

if (pContribuinteInicial) {
  filtroDividas += " and contribuinte.codigo >= $pContribuinteInicial"
}
if (pContribuinteFinal) {
  filtroDividas += " and contribuinte.codigo <= $pContribuinteFinal"
}
if (pExecutada) {
  filtroDividas += " and executada = '${pExecutada}'"
}
if (pProtestada) {
  filtroDividas += " and protestada = '${pProtestada}'"
}

imprimir "Critério: " + filtroDividas

fonteDividas.busca(criterio: filtroDividas).each { itemDividas ->
  
  //imprimir itemDividas
  
  chave = itemDividas.id
  
  mapaDividas[chave] = [
    idContribuinte: itemDividas.contribuinte.id,
    nomeContribuinte: itemDividas.contribuinte.nome,
    codigoContribuinte: itemDividas.contribuinte.codigo,
    ano: itemDividas.ano,
  	cpfCnpj: formataCpfCnpj(itemDividas.contribuinte.cpfCnpj),
    numeroInscricao: itemDividas.numeroInscricao,
    executada: itemDividas.executada.descricao,
    protestada: itemDividas.protestada.descricao,
    valorOriginal: itemDividas.valorTributoInscrito,
    valorCorrecao: 0,
    valorMulta: 0,
    valorJuros: 0,
    valorTotal: itemDividas.valorTributoInscrito,
  ]
  
  //imprimir mapaDividas[chave]
  
}

mapaDividas.keySet().collate(200).each { listId -> 
  fonteAcrescimos.calcula(campos: "id, total", parametros:[dividas: listId.join(',')]).each { itemAcrescimos ->
    
    chave = itemAcrescimos.idDivida
    
    correcao = itemAcrescimos.correcao
    juro = itemAcrescimos.juro
    multa = itemAcrescimos.multa
    
    mapaDividas[chave] << [
      valorCorrecao: mapaDividas[chave].valorCorrecao + correcao,
      valorMulta: mapaDividas[chave].valorMulta + multa,
      valorJuros: mapaDividas[chave].valorJuros + juro,
      valorTotal: mapaDividas[chave].valorTotal + correcao + multa + juro,
    ]
  }
}


mapaDividas = mapaDividas.values().sort { a, b -> a.nomeContribuinte <=> b.nomeContribuinte ?: a.ano <=> b.ano ?: a.numeroInscricao <=> b.numeroInscricao }

mapaDividas.each {
  fonte.inserirLinha(it)
}

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return " (${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]})"
    } else if (pCpfCnpj.length() == 14) {
      return " (${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]})"
    }
  }
  return ""
}

retornar fonte
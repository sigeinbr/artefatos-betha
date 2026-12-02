// esquema
esquema = [
  credDescricao: Esquema.caracter,
  tpCadastro: Esquema.caracter,
  refCodigo: Esquema.caracter,
  refInscricao: Esquema.caracter,
  pesCodigo: Esquema.caracter,
  pesNome: Esquema.caracter,
  ano: Esquema.caracter,
  parcelas: Esquema.caracter,
  valor: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)

// parâmetros
pAnoInicial = parametros.pAnoInicial.valor;
pAnoFinal = parametros.pAnoFinal.valor;
pCreditos = parametros.creditos?.selecionados?.valor?:nulo;
imprimir pCreditos
// imports
acrescimos = importar "acrescimos";

// fontes
fntTrib = Dados.tributos.v2

// montagem
filtro = Criterio.onde('ano').maiorOuIgualQue(pAnoInicial).e('ano').menorOuIgualQue(pAnoFinal).e('situacao').igual('ABERTO').e('unica').igual('NAO').e('idCredito').contidoEm(pCreditos,[delimitador:""]);
fntDebs = fntTrib.debitos.busca(criterio: filtro,ordenacao: "ano, contribuinte.nome, id asc")
group = []
percorrer (fntDebs) { d ->
  fntContrib = fntTrib.contribuintes.busca(criterio: "id = ${d.idContribuinte}",primeiro: true)
  
  acreDeb = acrescimos.calcular('debitos', [d.id]);
  
  refInscricao = ""
  if (d.tipoCadastro.valor == 'IMOVEIS') {
    imo = fntTrib.imoveis.busca(criterio: "id = ${d.referente.identificador}",campos: "inscricaoImobiliariaFormatada",primeiro: true)
    refInscricao = imo.inscricaoImobiliariaFormatada
  }

  group << [
    credDescricao: d.abreviaturaCredito,
    tpCadastro: d.tipoCadastro.descricao,
    refCodigo: d.referente.codigo,
    refInscricao: refInscricao,
    pesCodigo: fntContrib.codigo,
    pesNome: fntContrib.nome,
    ano: d.ano,
    parcela: d.nroParcela,
    valor: acreDeb.sum { it.total }
  ]
}

fntDebsAgr = group.groupBy{ it -> [
  credDescricao: it.credDescricao,
  tpCadastro: it.tpCadastro,
  refCodigo: it.refCodigo,
  refInscricao: it.refInscricao,
  pesCodigo: it.pesCodigo,
  pesNome: it.pesNome,
  ano: it.ano
]}.collect{it -> [
  group: it.key,
  parcelas: it.value.parcela.sort().unique().join(','),
  valor: it.value.sum{it.valor}?:0
]}.each{ it ->
  linha = [
    credDescricao: it.group.credDescricao,
    tpCadastro: it.group.tpCadastro,
    refCodigo: it.group.refCodigo,
    refInscricao: it.group.refInscricao,
    pesCodigo: it.group.pesCodigo,
    pesNome: it.group.pesNome,
    ano: it.group.ano,
    parcelas: it['parcelas'],
    valor: it['valor']?:0
  ]
  
  //imprimir linha
  fonte.inserirLinha(linha)
}

retornar fonte
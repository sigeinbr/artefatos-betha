def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

enumerador = importar "enumerador";

codigo = parametros.codigo.valor;

esquema = [ 
  codigoContribuinte: Esquema.caracter,
  contribuinte: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  natureza: Esquema.caracter,
  ano: Esquema.caracter,
  dtInsc: Esquema.caracter,
  codReferente: Esquema.caracter,
  valor: Esquema.numero,
  numeroInscricao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

dataAtual = Datas.hoje()
anoAtual = dataAtual.ano()

i = Dados.tributos.v2.dividas.busca(criterio: "codigo = '$codigo'",primeiro:true)?:nulo
i_dividas = i.id

se(i_dividas==nulo){suspender "O código de dívida não existe!"}

ano_itbi = ""
se(i.referente.tipo.valor=='TRANSFERENCIA_IMOVEIS'){
  
  fonteTransferenciasImoveis = Dados.tributos.v2.transferenciasImoveis;
  filtroTransferenciasImoveis = "id = $i.idTransferenciaImoveis"
  dadosTransferenciasImoveis = fonteTransferenciasImoveis.busca(criterio: filtroTransferenciasImoveis)
  
  percorrer (dadosTransferenciasImoveis) { itemTransferenciasImoveis ->
    ano_itbi = itemTransferenciasImoveis.anoCadastro
  }
  
}

tipo = enumerador.converter(i.referente.tipo)
switch(tipo.valor) {
  case "ECONOMICOS":
  refer = "Econômico " + i.referente.codigo
  break
  case "IMOVEIS":
  refer = "Imóvel $i.referente.codigo"
  break
  case "RECEITAS_DIVERSAS":
  refer = "Pedido "+i.referente.codigo
  break
  case "TRANSFERENCIA_IMOVEIS":
  refer = "ITBI "+i.referente.codigo+"/"+ano_itbi
  break
  case "AUTO_INFRACAO":
  refer = i.referente.codigo
  break
  case "PROJETOS":
  refer = i.referente.codigo
  break
  default:
    refer = i.referente.codigo
  break
}

 codigoContribuinte = i.codigo
  nomeContribuinte = i.contribuinte.nome
  cpfCnpj = i.contribuinte.cpfCnpj

linha = [
  codigoContribuinte: codigoContribuinte,
  contribuinte: nomeContribuinte,
  cpfCnpj: formataCpfCnpj(cpfCnpj),
  natureza: i.creditoTributario.abreviatura +" - "+ i.creditoTributario.descricao,
  ano: i.ano,
  dtInsc: i.dataInscricao.formatar("dd/MM/yyyy"),
  codReferente: refer,
  valor: i.valorTributoInscrito,
  numeroInscricao: i.numeroInscricao
]

imprimir linha

fonte.inserirLinha(linha)
retornar fonte
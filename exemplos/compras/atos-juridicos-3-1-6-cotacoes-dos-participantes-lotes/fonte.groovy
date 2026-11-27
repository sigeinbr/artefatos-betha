//Esquema
esquema = [
  participante: Esquema.caracter,
  precoUnitario: Esquema.caracter,
  situacao: Esquema.caracter,
  numeroLote: Esquema.caracter,
  numeroItem: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
pEntidade = parametros.pEntidade.selecionado.valor;
pidProcesso = parametros.pNumeroProcesso.selecionado.valor;


//Mapa para Itens
mapaItens = [:]
fonteItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
filtroItens = "entidade.id = $pEntidade and processoAdministrativo.id = $pidProcesso"
imprimir "filtroItens: $filtroItens"
dadosItens = fonteItens.busca(criterio: filtroItens,campos: "valorUnitarioPercentual,participante(fornecedor(pessoa(cpfCnpj))),item.loteItem.id.processoAdministrativoLote.numeroLote, item(numero, configuracao(valorUnitario))")
percorrer (dadosItens) { itemItens ->
     precoUnitario = itemItens.valorUnitarioPercentual
  se(precoUnitario) { 
    precoUnitario = ("" + precoUnitario).expressao(~/[.]/).substituirPor(","); 
  }
  chave = [
    participante: itemItens.participante.fornecedor.pessoa.cpfCnpj,
    lote:itemItens.item.loteItem.id.processoAdministrativoLote.numeroLote,
    item:itemItens.item.numero
  ]
  mapaItens[chave] = [
    valorUnitario: precoUnitario
  ]
}
imprimir mapaItens

//Percorrendo os dados
fonteItens = Dados.compras.v1.processosAdministrativos.participantes.classificacoes

filtroItens = "entidade.id = $pEntidade and processoAdministrativo.id = $pidProcesso"

dadosItens = fonteItens.busca(criterio: filtroItens,campos: "participante(fornecedor(pessoa(cpfCnpj))), situacao, lote(numeroLote)")

percorrer (dadosItens) { itens ->
  //Condição para situação
  situacao = itens.situacao;
  switch(situacao){
    case 'PERDEU':
    situacao = '1'
    break;
    
    case 'NAO_COTOU' || 'NAO_ANALISADO':
    situacao = '2'
    break;
    
    case 'VENCEU':
    situacao = '3'
    break;
    
    default:
      situacao = '6'
  }
  
  //Condição para Preço Unitario
  numeroLote = itens.lote.numeroLote
  participante = itens.participante.fornecedor.pessoa.cpfCnpj
  numeroItem = 0
  precoUnitario = "0";
  
  mapaItens.each{k,v->
    se (k.participante == participante && k.lote == numeroLote){
      dados = [
        participante: participante,
        precoUnitario: v.valorUnitario,
        situacao: situacao,
        numeroItem: k.item,
        numeroLote: numeroLote,
      ]
      fonte.inserirLinha(dados) 
      imprimir dados;
    }
  }
}

retornar fonte
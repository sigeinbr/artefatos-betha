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

//Percorrendo os dados
fonteItens = Dados.compras.v1.processosAdministrativos.participantes.itens;

filtroItens = "entidade.id = $pEntidade and processoAdministrativo.id = $pidProcesso"

dadosItens = fonteItens.busca(criterio: filtroItens,campos: "participante.fornecedor.pessoa.cpfCnpj, valorUnitarioPercentual, participanteClassificacao.situacao, item.numero, item.loteItem.id.processoAdministrativoLote.numeroLote")

percorrer (dadosItens) { itens ->
  //Condição para situação
  situacao = itens.participanteClassificacao.situacao;
  switch(situacao){
    case 'PERDEU':
    situacao = '1'
    break;
    
    case 'NAO_COTOU':
    situacao = '2'
    break;
    
    case 'NAO_ANALISADO':
    situacao = '2'
    break;
    
    case 'VENCEU':
    situacao = '3'
    break;
    
    default:
      situacao = '6'
  }
  
  //Condição para Preço Unitario
  precoUnitario = itens.valorUnitarioPercentual
  se(precoUnitario) { 
    precoUnitario = ("" + precoUnitario).expressao(~/[.]/).substituirPor(","); 
  }
  
  //Escrevendo os dados no relatório
  se (precoUnitario == 0){
    situacao = '2' //NAO_COTOU
  }
  fonte.inserirLinha([
    participante: itens.participante.fornecedor.pessoa.cpfCnpj,
    precoUnitario: precoUnitario,
    situacao: situacao,
    numeroItem: itens.item.numero,
    numeroLote: itens.item.loteItem.id.processoAdministrativoLote.numeroLote?:"",
  ])
  
  imprimir precoUnitario
}

retornar fonte
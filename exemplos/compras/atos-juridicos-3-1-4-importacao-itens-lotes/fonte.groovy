esquema = [
  numeroItem: Esquema.numero,
  fontedeRef: Esquema.caracter,
  codDeRef: Esquema.caracter,
  dataDeRef: Esquema.caracter,
  descriçao: Esquema.caracter,
  quantidade: Esquema.numero,
  unidadeDeMedida: Esquema.caracter,
  valorUnitario: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema);

//PARAMETROS

p_entidade = parametros.p_entidade.selecionado.valor;
p_anoProcesso = parametros.p_anoProcesso.valor?:nulo;
p_processo = parametros.p_processo.valor?:nulo;
p_lote = parametros.p_lote.valor?:0;

//BUSCA DE FONTE


fonteItens = Dados.compras.v1.processosAdministrativos.itens;

filtroItens = "configuracao.processoAdministrativo.numeroProcesso = $p_processo and entidade.id = $p_entidade and configuracao.processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso"

se (p_lote != 0){
  filtroItens += " and loteItem.id.processoAdministrativoLote.numeroLote = $p_lote"
}

dadosItens = fonteItens.busca(criterio: filtroItens, campos: "numero,materialEspecificacao.descricao,quantidade,configuracao.material.unidadeMedida.simbolo, configuracao.valorUnitario ")

percorrer (dadosItens) { itemItens ->
  //valorUnitario = Numeros.arredonda(valorUnitario,2)
  //imprimir valorUnitario
  
  unidadeMedida = itemItens.configuracao.material.unidadeMedida.simbolo
  switch(unidadeMedida){
    case "AP" : 
    unidadeMedida = "Ampola"
    break;
    case "CS" : 
    unidadeMedida = "Capsula"
    break;
    case "CM/C" : 
    unidadeMedida = "cm/col"
    break;
    case "DI" : 
    unidadeMedida = "dia"
    break;
    case "DZ" : 
    unidadeMedida = "Duzia"
    break;
    case "FR" : 
    unidadeMedida = "Frasco"
    break;
    case "H" : 
    unidadeMedida = "h"
    break;
    case "KG" : 
    unidadeMedida = "Kg"
    break;
    case "KT" : 
    unidadeMedida = "kit"
    break;
    case "KM" : 
    unidadeMedida = "km"
    break;
    case "L" : 
    unidadeMedida = "l"
    break;
    case "M" : 
    unidadeMedida = "m"
    break;
    case "M2" : 
    unidadeMedida = "m²"
    break;
    case "ME" : 
    unidadeMedida = "mês"
    break;
    case "ML" : 
    unidadeMedida = "ml"
    break;
    case "PC" : 
    unidadeMedida = "pct"
    break;
    case "RL" : 
    unidadeMedida = "rolo"
    break;
    case "SE" : 
    unidadeMedida = "serv"
    break;
    case "TN" : 
    unidadeMedida = "ton"
    break;
    case "T X K" : 
    unidadeMedida = "ton/km"
    break;
    case "TR" : 
    unidadeMedida = "TR"
    break;
    /* case "UT" : 
unidadeMedida = "UR"
break;*/
    case "TB" : 
    unidadeMedida = "Tubo"
    break;
    case "UN" : 
    unidadeMedida = "unid"
    break;
    case "HA" : 
    unidadeMedida = "Ha"
    break;     
    default: 
      unidadeMedida = "unid";}
  //unidadeMedida = itemItens.configuracao.material.unidadeMedida.simbolo;}
  
  fonte.inserirLinha([
    numeroItem: itemItens.numero,
    fontedeRef: "",
    codDeRef: "",
    dataDeRef: "",
    descriçao: itemItens.materialEspecificacao.descricao,
    quantidade: itemItens.quantidade,
    unidadeDeMedida: unidadeMedida,
    valorUnitario: itemItens.configuracao.valorUnitario
  ]);
  
  
  
  //imprimir itemItens
}
/*fonte.inserirLinha([
numeroItem: 1,
fontedeRef: "",
codDeRef: "",
dataDeRef: "",
descriçao: "Teste",
quantidade: 80.00,
unidadeDeMedida: "unid",
valorUnitario: 220.00
]);*/



retornar fonte;


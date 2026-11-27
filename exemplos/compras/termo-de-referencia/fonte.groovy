esquema = [
  entidade_nome: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  anoProcesso: Esquema.caracter,
  item_numero: Esquema.inteiro,
  item_descricao: Esquema.caracter,
  item_espec: Esquema.caracter,
  item_qtd: Esquema.numero,
  item_und: Esquema.caracter,
  item_vlrUni: Esquema.numero,
  item_vlrTotal: Esquema.numero,
  item_tipo: Esquema.caracter,
  reg_anvisa: Esquema.caracter,
  ca_mte: Esquema.caracter,
  lote: Esquema.inteiro,
  descricaoLote: Esquema.caracter,
];
fonte = Dados.dinamico.v2.novo(esquema);

/* PARÂMETROS */
p_entidade = parametros.p_entidade.selecionado.valor?:""
p_processo = parametros.p_processo.valor?:nulo;
p_anoProcesso = parametros.p_anoProcesso.valor?:nulo;

/* VARIÁVEIS */
entidade_nome = "";
numeroProcesso = "";
anoProcesso = "";
item_numero = "";
item_descricao = "";
item_qtd = "";
item_und = "";
item_vlrUni = "";
item_vlrTotal = "";
item_tipo = "";
reg_anvisa = "";
ca_mte = "";



// Busca na fonte de itens dos participantes do processo
criteriosItens = " entidade.id = $p_entidade and configuracao.processoAdministrativo.numeroProcesso = $p_processo and configuracao.processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso";

fonteItens = Dados.compras.v1.processosAdministrativos.itens;
dadosItens = fonteItens.busca(criterio: criteriosItens,campos: "entidade(nome), configuracao(processoAdministrativo(numeroProcesso, dataProcesso)), numero, material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao, unidadeMedida(simbolo)), quantidade, total, percentual,loteItem.id.processoAdministrativoLote.numeroLote,loteItem.id.processoAdministrativoLote.descricao,configuracao.valorUnitario,configuracao.valorTotal,configuracao.tipoBeneficio,material.camposAdicionais.padrao.reg_Anvisa,material.camposAdicionais.padrao.ca_mte");

percorrer (dadosItens) { itens ->
  tipoBeneficio = itens.configuracao.tipoBeneficio
  item_vlrTotal = itens.configuracao.valorTotal
  item_qtd = itens.quantidade
  item_vlrUni = itens.configuracao.valorUnitario
  switch(tipoBeneficio) { 
    case "NAO_SE_APLICA": 
    tipoBeneficio = "Não se Aplica" 
    break
    case "EXCLUSIVA_MPES": 
    tipoBeneficio = "Esclusivo para MPEs (Inciso I,art 48. LC 123/2006)" 
    break
    case "PERMITE_SUBCONTRATACAO": 
    tipoBeneficio = "Permite subcontratação (Inciso II,art 48. LC 123/2006)" 
    break
    case "DIVISAO_COTAS": 
    tipoBeneficio = "Com divisão de cotas (Inciso III,art 48. LC 123/2006)"
    item_vlrTotal = item_qtd*item_vlrUni
    break
    default:
      ""    
  } 
  
  material_descricao = itens.material.descricao.expressao(~/[\;,\,,\',\",\[,\]]+/).substituirPor("")
  material_especifi = itens.materialEspecificacao.descricao.expressao(~/[\;,\,,\',\"]+/).substituirPor("")
  fonte.inserirLinha([
    lista = [
    lote: itens.loteItem?.id?.processoAdministrativoLote?.numeroLote?:null,
    descricaoLote: itens.loteItem?.id?.processoAdministrativoLote?.descricao?:"",
    entidade_nome: itens.entidade.nome,
    numeroProcesso: itens.configuracao.processoAdministrativo.numeroProcesso,
    anoProcesso: itens.configuracao.processoAdministrativo.dataProcesso.ano,
    item_numero: itens.numero,
    item_descricao: material_descricao,
    item_espec: material_especifi,
    item_qtd: itens.quantidade,
    item_und: itens.materialEspecificacao?.unidadeMedida?.simbolo?:itens.material.unidadeMedida.simbolo,
    item_vlrUni: itens.configuracao.valorUnitario,
    item_vlrTotal: item_vlrTotal,
    item_tipo: tipoBeneficio,
    reg_anvisa: itens.material?.camposAdicionais?.padrao?.reg_Anvisa?.descricao?:"",
    ca_mte: itens.material?.camposAdicionais?.padrao?.ca_mte?.descricao?:""
    
  ]]);
  
  imprimir lista
}

retornar fonte;
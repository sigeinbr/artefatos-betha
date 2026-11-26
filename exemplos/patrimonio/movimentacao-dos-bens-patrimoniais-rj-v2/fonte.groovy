numeroProcesso = { item ->
  numero = "";
  if(item.origem == "BAIXA"){
    numero = "Lote: " + item.baixa.numeroLote;
  }else if(item.origem == "ESTORNO"){
    numero = "Lote: " + item.estorno.baixa.numeroLote;
  }else if(item.origem == "REAVALIACAO"){
    numero = "Lote: " + item.reavaliacao.numeroLote;
  }else if(item.origem == "TRANSFERENCIA_SAIDA" || item.origem == "TRANSFERENCIA_ENTRADA"){
    numero = "Lote: " + item.transferencia.nroTransferencia;
  }else if(item.origem == "DEPRECIACAO"){
    numero = "Lote: " + item.depreciacao.nroLote;
  }
  
  retornar numero;
}

descricaoOrigem = { origem ->
  origemDescricao = "";
  if(origem == "AQUISICAO"){
    origemDescricao = "Aquisição/Tombamento";
  }else if(origem == "BAIXA"){
    origemDescricao = "Baixa";
  }else if(origem == "ESTORNO"){
    origemDescricao = "Estorno de baixa";
  }else if(origem == "REAVALIACAO"){
    origemDescricao = "Reavaliação";
  }else if(origem == "TRANSFERENCIA_SAIDA" || origem == "TRANSFERENCIA_ENTRADA"){
    origemDescricao = "Transferência";
  }else if(origem == "DEPRECIACAO"){
    origemDescricao = "Depreciação";
  }
  
  retornar origemDescricao;
}

tipoTransferencia = { origem, classificacao ->
  if (origem == "TRANSFERENCIA_SAIDA" || origem == "TRANSFERENCIA_ENTRADA") {
    classificacaoMap = [
      "RESPONSAVEL"         : "Responsável",
      "ORGANOGRAMA"         : "Organograma",
      "GRUPO_BEM"           : "Grupo",
      "LOCALIZACAO_FISICA"  : "Localização Física",
      "ENTIDADE"            : "Entidade",
      "CONFIGURACAO_ORGANOGRAMA": "Configuração de Organograma"
    ]
      retornar classificacaoMap[classificacao] ?: ""
  }
}

complementoOrigem = { origem, variacao ->
  complemento = "";
  
  if(origem == "REAVALIACAO"){
    if(variacao == "V"){
      complemento = "Valorização";
    }else if(variacao == "D"){
      complemento = "Desvalorização";
    }
  }else if(origem == "TRANSFERENCIA_SAIDA"){
    complemento = "Saída";
  }else if(origem == "TRANSFERENCIA_ENTRADA"){
    complemento = "Entrada";
  }
  
  retornar complemento;
}

operacaoOrigem = { origem, variacao ->
  operacao = "";
  
  if(origem == "AQUISICAO"){
    operacao = "+";
  }else if(origem == "BAIXA"){
    operacao = "-";
  }else if(origem == "ESTORNO"){
    operacao = "+";
  }else if(origem == "REAVALIACAO"){
    if(variacao == "V"){
      operacao = "+";
    }else if(variacao == "D"){
      operacao = "-";
    }
  }else if(origem == "TRANSFERENCIA_SAIDA"){
    operacao = "-";
  }else if( origem == "TRANSFERENCIA_ENTRADA"){
    operacao = "+";
  }else if(origem == "DEPRECIACAO"){
    operacao = "-";
  }
  
  retornar operacao;
}

def vidaUtilRestante (vidaUtil, dataAquisicao){
  
  vidaUtilRestante = ''
  dataAtual = Datas.hoje()
  
  if(vidaUtil > 0){
    
    diferencaMesesDataAquisicaoAtual = Datas.diferencaMeses(dataAquisicao, dataAtual)
    vidaUtilMeses = vidaUtil * 12
    
    vidaUtilRestanteMeses = vidaUtilMeses - diferencaMesesDataAquisicaoAtual
    restanteMeses = Numeros.resto(vidaUtilRestanteMeses, 12)
    restanteAnos = (vidaUtilRestanteMeses - restanteMeses) / 12
    
    if(restanteAnos > 0){
      vidaUtilRestante += restanteAnos + ' Ano(s) '
    }
    if(restanteMeses > 0){
      vidaUtilRestante += restanteMeses + ' Mes(es)'
    }
    
    if(restanteAnos == 0 && restanteMeses == 0){
      restanteDias = Datas.diferencaDias(dataAquisicao, dataAtual)
      if(restanteDias < 1){
        vidaUtilRestante = '0 Dias'
      }else{
        vidaUtilRestante += (365 - restanteDias) + ' Dia(s)'
      }
    }
  }
  retornar vidaUtilRestante
}


fonteMovimentos = Dados.patrimonio.v1.bens.movimentos;
fonteEntidades = Dados.patrimonio.v1.entidades;

// importação dos componentes
utilitarios = Scripts.utilitarios_relatorio.importar();

esquema = [
  bem_descricao: Esquema.caracter,
  bem_numero_placa: Esquema.caracter,
  bem_numero_registro: Esquema.caracter,
  bem_organograma: Esquema.caracter,
  bem_organograma_destino: Esquema.caracter,
  bem_vida_util: Esquema.caracter,
  bem_vida_util_restante: Esquema.caracter,
  bem_estado_conservacao: Esquema.caracter,
  bem_grupoBem: Esquema.caracter,
  
  origem: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  complemento: Esquema.caracter,
  operacao: Esquema.caracter,
  tipo: Esquema.caracter,
  
  vl_movimento: Esquema.numero,
  dh_movimento: Esquema.data,
  
  entidade_nome: Esquema.caracter,
  entidade_estado_sigla: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_nome_municipio: Esquema.caracter,
  entidade_nome_estado: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  layoutAquisicao: Esquema.caracter,
  transferencia: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);


dataInicial = parametros.data_inicial.valor;
dataFinal = parametros.data_final.valor;

entidade = parametros.entidade.selecionado.valor;
organogramas = parametros.organograma.selecionados.valor;
numerosPlaca = parametros.numeroPlaca.selecionados.valor;
gruposBem = parametros.grupoBem.selecionados.valor;
origens = parametros.origem.selecionados.valor;

dataInicialFilter = Datas.adicionaSegundos(Datas.dataHora(parametros.data_inicial.valor.ano, parametros.data_inicial.valor.mes, parametros.data_inicial.valor.dia, 00, 00), 00).formatar("yyyy-MM-dd HH:mm:ss");
dataFinalFilter = Datas.adicionaSegundos(Datas.dataHora(parametros.data_final.valor.ano, parametros.data_final.valor.mes, parametros.data_final.valor.dia, 23, 59), 59).formatar("yyyy-MM-dd HH:mm:ss");

dadosEntidade = fonteEntidades.busca(criterio: "id = $entidade", campos: "id, nomeMunicipio, nomeEstado, cep, cnpj, telefone, nome, endereco, numero, bairro", primeiro: true);

filter = "dhMovimento >= '$dataInicialFilter' and dhMovimento <= '$dataFinalFilter' and bem.entidade.id = $entidade";

if(organogramas != []){
  organogramaFilter = ("" + organogramas).expressao(~/[\[\]]/).substituirPor("");
  filter = filter + " and organograma.id in($organogramaFilter)";
}



if(numerosPlaca && numerosPlaca != []){
  placaFilter = ("" + numerosPlaca).substituir("[", "'").substituir("]", "'").substituir(", ", "', '");
  filter = filter + " and bem.numeroPlaca in($placaFilter)";
}



if(gruposBem){
  grupoFilter = ("" + gruposBem).expressao(~/[\[\]]/).substituirPor("");
  filter = filter + " and grupoBem.id in($grupoFilter)";
}

if(origens){
  filterAux = []
  origensAux = origens.minus(['REAVALIACAO_V', 'REAVALIACAO_D'])
  if (origensAux) {
    filterAux << "(origem in ('${origensAux.join("','")}'))";
  }
  origensAux = origens.findAll { it in (['REAVALIACAO_V', 'REAVALIACAO_D']) }
  if (origensAux) {
    variacaoList = origensAux.collect { it.split('_')[1] }
    filterAux << "(origem in ('REAVALIACAO') and tipoReavaliacao.variacao in ('${variacaoList.join("','")}'))";
  }
  filter += " and (${filterAux.join(' or ')})"
}

fields = "id, origem, dhMovimento, vlMovimento, bem(descricao, numeroPlaca, numeroRegistro, dataAquisicao, organograma(numero, descricao), bemValores(anosVidaUtil), estadoConservacao(descricao)), organograma(numero, descricao), grupoBem(descricao), tipoReavaliacao(variacao), reavaliacao(numeroLote), baixa(numeroLote), estorno(baixa(numeroLote)), transferencia(nroTransferencia, organograma(numero, descricao), tipoTransferencia(classificacao)), depreciacao(nroLote)";

mapBem = [:]
listIdsAuxiliar = []
listIdsAuxiliarTransferencia = []

imprimir "filter: " + filter

dadosMovimentos = fonteMovimentos.busca(criterio: filter, campos: fields, ordenacao: "bem.numeroRegistro, dhMovimento asc");

percorrer (dadosMovimentos) { itemMovimentos ->
  
  if (itemMovimentos.origem == 'TRANSFERENCIA_SAIDA' && itemMovimentos.transferencia?.organograma) {
    bem_organograma = itemMovimentos.organograma.numero + ' - ' + itemMovimentos.organograma.descricao
  }else{
    bem_organograma = itemMovimentos.bem.organograma.numero + ' - ' + itemMovimentos.bem.organograma.descricao
  }
  
  chave = [itemMovimentos.bem.numeroPlaca]
  
  objDados = [
    bem_descricao: itemMovimentos.bem.descricao,
    bem_numero_placa: itemMovimentos.bem.numeroPlaca,
    bem_numero_registro: itemMovimentos.bem.numeroRegistro + "",
    bem_organograma: bem_organograma,
    bem_organograma_destino: itemMovimentos.bem.organograma.numero + ' - ' + itemMovimentos.bem.organograma.descricao,
    bem_vida_util: itemMovimentos.bem.bemValores.anosVidaUtil + ' Ano(s)',
    bem_vida_util_restante: vidaUtilRestante(itemMovimentos.bem.bemValores.anosVidaUtil, itemMovimentos.bem.dataAquisicao),
    bem_estado_conservacao: itemMovimentos.bem.estadoConservacao.descricao,
    bem_grupoBem: itemMovimentos.grupoBem.descricao,
    
    origem:  descricaoOrigem(itemMovimentos.origem),
    numeroProcesso: numeroProcesso(itemMovimentos),
    complemento: complementoOrigem(itemMovimentos.origem, itemMovimentos.tipoReavaliacao.variacao),
    operacao:  operacaoOrigem(itemMovimentos.origem, itemMovimentos.tipoReavaliacao.variacao),
    tipo: tipoTransferencia(itemMovimentos.origem, itemMovimentos.transferencia.tipoTransferencia.classificacao) ?: "",
    
    vl_movimento: itemMovimentos.vlMovimento,
    dh_movimento: itemMovimentos.dhMovimento,
    
    entidade_nome: dadosEntidade.nome,
    entidade_estado_sigla: utilitarios.nomeEstadoPorSigla(dadosEntidade.nomeEstado),
    entidade_cep: utilitarios.formatarCampos("CEP", dadosEntidade.cep),
    entidade_cnpj: utilitarios.formatarCampos("CNPJ", dadosEntidade.cnpj),
    entidade_telefone: utilitarios.formatarCampos("TELEFONE", dadosEntidade.telefone),
    entidade_nome_municipio: dadosEntidade.nomeMunicipio,
    entidade_nome_estado: dadosEntidade.nomeEstado,
    entidade_endereco: dadosEntidade.endereco,
    entidade_numero: dadosEntidade.numero,
    entidade_bairro: dadosEntidade.bairro
  ]
  
  if(!mapBem[chave]){
    mapBem[chave] = [objDados]
  }else{
    mapBem[chave] << objDados
  }
  
  if(objDados.origem.equals("Aquisição/Tombamento")){
    listIdsAuxiliar << chave
  }
  if(objDados.origem.equals("Transferência")){
    listIdsAuxiliarTransferencia << chave
  }
}

listIdsAuxiliarTransferencia = listIdsAuxiliarTransferencia.unique()
listIdsAuxiliar = listIdsAuxiliar.unique()

mapBem.each{ chave, valor ->
  
  if(chave in listIdsAuxiliar){
    layout = 'SIM'
  }else{
    layout = 'NAO'
  }
  
  if(chave in listIdsAuxiliarTransferencia){
    transferencia = 'SIM'
  }else{
    transferencia = 'NAO'
  }
  
  valor.each{ item -> 
    item['layoutAquisicao'] = layout
    item['transferencia'] = transferencia
    fonte.inserirLinha(item)
  }
}

retornar fonte;
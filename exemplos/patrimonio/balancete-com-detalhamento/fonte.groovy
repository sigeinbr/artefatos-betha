fonteSintetico = Dados.patrimonio.v1.balancete.sintetico;
fonteEntidades = Dados.patrimonio.v1.entidades;

// importação dos componentes
utilitarios = Scripts.utilitarios_relatorio.importar();

esquema = [
  tipoBem: Esquema.caracter,
  grupoBem: Esquema.caracter,
  saldoAnterior: Esquema.numero,
  entrada: Esquema.numero,
  saida: Esquema.numero,
  
  mapMovimentos: Esquema.objeto([
    movimento: Esquema.caracter,
    tipo: Esquema.caracter,
    valor: Esquema.numero
  ]),  
  
  listBens: Esquema.objeto([
    placa: Esquema.caracter,
    descricao: Esquema.caracter,
    saldo: Esquema.numero
  ]),  
  
  entidade_nome: Esquema.caracter,
  entidade_nome_estado: Esquema.caracter,
  entidade_cep_formatado: Esquema.caracter,
  entidade_cnpj_formatado: Esquema.caracter,
  entidade_telefone_formatado: Esquema.caracter,
  entidade_nome_municipio: Esquema.caracter,
  entidade_nome_estado: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);
fonteMovimentos = Dados.patrimonio.v1.bens.movimentos;
fonteSintetico = Dados.patrimonio.v1.balancete.sintetico;
fonteGruposBem = Dados.patrimonio.v1.gruposBem;

dataInicial = parametros.data_inicial.valor.format("yyyy-MM-dd 00:00:00")
dataFinal = parametros.data_final.valor.format("yyyy-MM-dd 23:59:59")
entidade = parametros.entidade.selecionado.valor
pGrupoBem = parametros.pGrupoBem.selecionados
placasBem = parametros.placasBem.selecionados
pOrganograma = parametros.pOrganograma.selecionados?.valor ?: [""]
pVisualizacao = parametros.pVisualizacao.selecionado.valor
pEmitirSemMovimento = parametros.pEmitirSemMovimento.selecionado.valor

mesInicial = parametros.data_inicial.valor.mes
mesFinal = parametros.data_final.valor.mes

dataFinalSaldo = parametros.data_final.valor.format("dd/MM/yyyy 23:59:59")

dadosEntidade = fonteEntidades.busca(criterio: "id = $entidade", campos: "id, nomeMunicipio, nomeEstado, cep, cnpj, telefone, nome, endereco, numero, bairro, email, site", primeiro: true);

mapBalanceteSintetico = [:]
mapMovimentos = [:]

camposMovimentos = "grupoBem(id), tipoReavaliacao(variacao), vlMovimento, origem"
criterioMovimento = "bem.entidade.id = $entidade and dhMovimento >= '$dataInicial' and dhMovimento <= '$dataFinal' and origem != 'REAVALIACAO_DEPRECIADO'"

if(pGrupoBem){
  criterioMovimento += " and grupoBem.id in (${pGrupoBem.join(', ')})"
}

if(placasBem){
  criterioMovimento += " and bem.numeroPlaca in ('${placasBem.join("', '")}')"
}

if(pOrganograma != [""]){
  criterioMovimento += " and organograma.numero in ('${pOrganograma.join("', '")}')"
}

//imprimir 'criterioMovimento: ' + criterioMovimento

//ALIMENTA A MOVIMENTAÇÃO DO PERÍODO
dadosMovimentos = fonteMovimentos.busca(criterio: criterioMovimento,campos: camposMovimentos).each { itemMovimentos ->

  chave = itemMovimentos.grupoBem.id

  // Normaliza o valor para todos os acumuladores
  valorMovimento = itemMovimentos.vlMovimento ?: 0.0

  // Identifica se é uma entrada ou saída
  isEntrada = itemMovimentos.origem in ['AQUISICAO', 'TRANSFERENCIA_ENTRADA', 'ESTORNO'] || (itemMovimentos.origem == 'REAVALIACAO' && itemMovimentos.tipoReavaliacao?.variacao == 'V')

  tipoMovimento = isEntrada ? "Entrada" : "Saída"

  valorEntrada = isEntrada ? valorMovimento : 0.0
  valorSaida = isEntrada ? 0.0 : valorMovimento

  // A chave diferencia entradas e saídas da mesma origem
  chaveMov = [
    grupo: chave,
    movimento: itemMovimentos.origem,
    tipo: tipoMovimento
  ]

  if(!mapBalanceteSintetico.containsKey(chave)){

    mapBalanceteSintetico[chave] = [
      tipoBem: '',
      grupoBem: '',
      saldoAnterior: 0.0,
      entrada: 0.0,
      saida: 0.0,

      listBens: [],
      saldoBens: 0.0,

      mapMovimentos: [:],

      entidade_nome: dadosEntidade.nome,
      entidade_nome_estado: utilitarios.nomeEstadoPorSigla(dadosEntidade.nomeEstado),
      entidade_cep_formatado: formatarCampos("CEP", dadosEntidade.cep),
      entidade_cnpj_formatado: formatarCampos("CNPJ", dadosEntidade.cnpj),
      entidade_telefone_formatado: formatarCampos("TELEFONE", dadosEntidade.telefone),
      entidade_nome_municipio: dadosEntidade.nomeMunicipio,
      entidade_endereco: dadosEntidade.endereco,
      entidade_numero: dadosEntidade.numero,
      entidade_bairro: dadosEntidade.bairro,
      entidade_email: dadosEntidade.email,
      entidade_site: dadosEntidade.site
    ]
  }

  // Atualiza os totalizadores independentemente
  mapBalanceteSintetico[chave].entrada += valorEntrada
  mapBalanceteSintetico[chave].saida += valorSaida

  // Agrupa as movimentações pela chave completa
  if(!mapBalanceteSintetico[chave].mapMovimentos.containsKey(chaveMov)){

    mapBalanceteSintetico[chave].mapMovimentos[chaveMov] = [
      movimento: getTipoMovimento(itemMovimentos.origem, itemMovimentos.tipoReavaliacao?.variacao),
      tipo: tipoMovimento,
      valor: valorMovimento
    ]

  }else{
    mapBalanceteSintetico[chave].mapMovimentos[chaveMov].valor += valorMovimento
  }
}

//ALIMENTA OS SALDOS ANTERIORES, CASO NÃO TENHA MOVIMENTAÇÃO NO PERÍODO ALIMENTA O SALDO ANTERIOR TAMBÉM DEMONSTRANDO NO RELATÓRIO
pOrganograma.each{ idOrganograma ->
  dadosBalanceteSintetico = fonteSintetico.busca(campos: "id, saldoAnterior", parametros:[idEntidade: entidade, grupoBens: pGrupoBem, placas: placasBem, nroOrganograma: idOrganograma, dhInicio: dataInicial, dhFinal: dataInicial]).each{ itemSintetico ->
    
    chave = itemSintetico.id
    
    if(mapBalanceteSintetico[chave]){
      mapBalanceteSintetico[chave]['saldoAnterior'] = itemSintetico.saldoAnterior
    }else{
      mapBalanceteSintetico[chave] = [
        tipoBem: '',
        grupoBem: '',
        saldoAnterior: itemSintetico.saldoAnterior,
        entrada: 0.0,
        saida: 0.0,
        listBens: [],
        saldoBens: 0.0,
        entidade_nome: dadosEntidade.nome,
        entidade_nome_estado: utilitarios.nomeEstadoPorSigla(dadosEntidade.nomeEstado),
        entidade_cep_formatado: formatarCampos("CEP", dadosEntidade.cep),
        entidade_cnpj_formatado: formatarCampos("CNPJ", dadosEntidade.cnpj),
        entidade_telefone_formatado: formatarCampos("TELEFONE", dadosEntidade.telefone),
        entidade_nome_municipio: dadosEntidade.nomeMunicipio,
        entidade_nome_estado: dadosEntidade.nomeEstado,
        entidade_endereco: dadosEntidade.endereco,
        entidade_numero: dadosEntidade.numero,
        entidade_bairro: dadosEntidade.bairro
      ]
    }
  }
}

fonteBensSaldos = Dados.patrimonio.v1.bensSaldos;
listBens = []
saldoTotal = 0.0

if(pVisualizacao.equals("A") || pEmitirSemMovimento.equals("N")){
  mapBalanceteSintetico = mapBalanceteSintetico.findAll{ it.value.saldoAnterior > 0 || it.value.entrada > 0 || it.value.saida > 0 }
}

//ALIMENTA OS DADOS DO TIPO E GRUPO DO BEM
mapBalanceteSintetico.keySet().collate(75).each{ idGrupo ->
  
  dadosGruposBem = fonteGruposBem.busca(criterio: "id in (${idGrupo.join(', ')}) and entidade.id = $entidade", campos: "id, descricao, tipoBem(descricao)").each{ itemGruposBem ->
    
    chave = itemGruposBem.id
    
    if(mapBalanceteSintetico[chave]){
      mapBalanceteSintetico[chave]['tipoBem'] = itemGruposBem.tipoBem.descricao
      mapBalanceteSintetico[chave]['grupoBem'] = itemGruposBem.descricao
    }
  }
  
  criterioBensSaldos = "entidade.id = $entidade and grupoBem.id in (${idGrupo.join(', ')}) and dhTombamento <= '$dataFinal'"
  
  if(placasBem){
    criterioBensSaldos += " and numeroPlaca in ('${placasBem.join("', '")}')"
  }

  if(pOrganograma != [""]){
    criterioBensSaldos += " and organograma.numero in ('${pOrganograma.join("', '")}')"
  }
  
  if(pVisualizacao.equals("A")){
    dadosBensSaldos = fonteBensSaldos.busca(criterio: criterioBensSaldos, campos: "grupoBem(id), numeroPlaca, descricao, vlSaldo, dataAquisicao, dhTombamento, dataInclusao", parametros:["dhSaldo":dataFinalSaldo]).each{ itemBensSaldos ->
      
      imprimir 'itemBensSaldos: ' + itemBensSaldos.descricao + ' - ' + itemBensSaldos.dataAquisicao
      
      if(itemBensSaldos.vlSaldo == 0){
        return
      }
      
      chave = itemBensSaldos.grupoBem.id
      
      objDados = [
        placa: itemBensSaldos.numeroPlaca,
        descricao: itemBensSaldos.descricao,
        saldo: itemBensSaldos.vlSaldo,
      ]

      mapBalanceteSintetico[chave]['listBens'] << objDados
      mapBalanceteSintetico[chave]['saldoBens'] += itemBensSaldos.vlSaldo
      
    }
  }
}

//FUNÇÕES AUXILIARES
def getTipoMovimento(movimento, variacao){
  
  identificacao = ""
  if(variacao == 'V'){
    identificacao = 'Valorização'
  }else{
    identificacao = 'Desvalorização'
  }
  
  switch(movimento){
    case 'AQUISICAO': tipo = "Aquisição";break;
    case 'BAIXA': tipo = "Baixa";break;
    case 'ESTORNO': tipo = "Estorno";break;
    case 'REAVALIACAO': tipo = "Reavaliação ${identificacao}";break;
    case 'TRANSFERENCIA_SAIDA': tipo = "Transferência saída";break;
    case 'TRANSFERENCIA_ENTRADA': tipo = "Transferência entrada";break;
    case 'DEPRECIACAO': tipo = "Depreciação";break;
    default: tipo = ""
    
    return tipo
  }
}

def formatarCampos(tipo, campo){
  campoFormatado = "";
  if(tipo == "CNPJ"){
    campoFormatado = campo.subTexto(0,2) + ".";
    campoFormatado += campo.subTexto(2,3) + ".";
    campoFormatado += campo.subTexto(5,3) + "/";
    campoFormatado += campo.subTexto(8,4) + "-";
    campoFormatado += campo.subTexto(12,2);
  }
  if(tipo == "CPF"){
    campoFormatado = campo.subTexto(0,3) + ".";
    campoFormatado += campo.subTexto(3,3) + ".";
    campoFormatado += campo.subTexto(6,3) + "-";
    campoFormatado += campo.subTexto(9,2);
  }
  if(tipo == "CEP"){
    campoFormatado = campo.esquerda(5) + "-" + campo.direita(3);
  }
  if(tipo == "TELEFONE"){
    if(campo.tamanho == 11){
      campoFormatado = "(" + campo.subTexto(0,2) + ")";
      campoFormatado += " "+ campo.subTexto(2,5) + "-";
      campoFormatado += campo.subTexto(7,4);
    }else{
      campoFormatado = "(" + campo.subTexto(0,2) + ")";
      campoFormatado += " "+ campo.subTexto(2,4) + "-";
      campoFormatado += campo.subTexto(6,4);		
    }
  }
  retornar campoFormatado;
}


mapBalanceteSintetico = mapBalanceteSintetico.findAll{ it.value.grupoBem != '' }.sort{a, b -> a.value.get('tipoBem') <=> b.value.get('tipoBem') ?: a.value.get('grupoBem') <=> b.value.get('grupoBem')}

//imprimir 'mapBalanceteSintetico: ' + mapBalanceteSintetico

mapBalanceteSintetico.each{chave, valor ->
  
  valor.mapMovimentos = valor.mapMovimentos?.values() ?: []
  fonte.inserirLinha(valor)
}

retornar fonte;
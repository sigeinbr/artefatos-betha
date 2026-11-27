// Gera a definição da fonte de dados dinâmica

esquema = [
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  
  idEntidadeProcesso: Esquema.caracter,
  nomeEntidadeProcesso: Esquema.caracter,
  numProcesso: Esquema.caracter,
  descricaoItem: Esquema.caracter,
  unidadeMedidaItem: Esquema.caracter,
  quantidadeItem: Esquema.numero,
  valorTotalItem: Esquema.numero,
  listFornecedores: Esquema.objeto([
    nomeFornecedor: Esquema.caracter,
    cpfCnpjFornecedor: Esquema.caracter,
    qtdCompra: Esquema.numero,
    vlrUnitarioCompra: Esquema.numero,
    vlrTotalCompra: Esquema.numero,
    economia: Esquema.numero,
  ])
]

//FONTES DE DADOS
fonte = Dados.dinamico.v2.novo(esquema);
fonteEntidades = Dados.compras.v1.entidades;
fonteItens = Dados.compras.v1.processosAdministrativos.itens;
fonteItensParticipantes = Dados.compras.v1.processosAdministrativos.participantes.itens;
fonteItensGlobal = Dados.compras.v1.processosAdministrativoGlobal.participantes.itens;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = formataCpfCnpj(itemEntidades.cnpj, true);
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = formataCep(itemEntidades.cep);  
  entidade_telefone = formatarTelefone(itemEntidades.telefone);
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}


//PARÂMETROS E CRITÉRIOS
pEntidade = parametros.pEntidade.selecionado?.valor?:null
pItem = parametros.pItem.selecionados?.valor?:null

filtroProcesso = "id > 0"

if(pEntidade){
  filtroProcesso = "entidade.id = $pEntidade"
}

if(pItem){
  filtroProcesso = "material.id in (${pItem.join(', ')})"
}

mapItens = [:]

dadosItens = fonteItens.busca(criterio: filtroProcesso, campos: "id, entidade(id, nome), quantidade, total, material(id, descricao, unidadeMedida(simbolo)), configuracao(processoAdministrativo(id, numeroProcesso, dataProcesso, parametroExercicio(exercicio)))").each{ itemItens ->
  
  chave = [
    processoId: itemItens.configuracao.processoAdministrativo.id,
    itemId: itemItens.material.id
  ]
  
  mapItens[chave] = [
    idEntidadeProcesso: itemItens.entidade.id,
    nomeEntidadeProcesso: itemItens.entidade.nome,
    numProcesso: itemItens.configuracao.processoAdministrativo.numeroProcesso + "/" + itemItens.configuracao.processoAdministrativo.parametroExercicio.exercicio,
    descricaoItem: itemItens.material.descricao,
    unidadeMedidaItem: itemItens.material.unidadeMedida.simbolo,
    quantidadeItem: itemItens.quantidade,
    valorTotalItem: itemItens.total,
    listFornecedores: [],
    
    entidade_cnpj: entidade_cnpj,
    entidade_endereco: entidade_endereco,
    entidade_numero: entidade_numero,
    entidade_bairro: entidade_bairro,
    entidade_nomeMunicipio: entidade_nomeMunicipio,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_cep: entidade_cep,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
  ]
}

mapItens.keySet().each{ chaveMap ->
  
  dadosItens = fonteItensParticipantes.busca(criterio: "processoAdministrativo.id = ${chaveMap.processoId} and item.material.id = ${chaveMap.itemId} and participanteClassificacao.situacao in ('VENCEU', 'CREDENCIADO')", campos: "processoAdministrativo(id, formaJulgamento(tipoJulgamento)), quantidade, valorUnitarioPercentual, valorTotal, id, participante(id, fornecedor(id)), item(material(id), configuracao(valorTotal)), participanteClassificacao(id, participante(fornecedor(pessoa(cpfCnpj, nome))))").each{ itemItens ->
    
    if(itemItens.processoAdministrativo.formaJulgamento.tipoJulgamento in (['GLOBAL','LOTE'])){
      return
    }
    
    chave = [
      processoId: itemItens.processoAdministrativo.id,
      itemId: itemItens.item.material.id
    ]
    
    mapItens[chave]['listFornecedores'] << [
      nomeFornecedor: itemItens.participanteClassificacao.participante.fornecedor.pessoa.nome,
      cpfCnpjFornecedor: formataCpfCnpj(itemItens.participanteClassificacao.participante.fornecedor.pessoa.cpfCnpj, false),
      qtdCompra: itemItens.quantidade,
      vlrUnitarioCompra: itemItens.valorUnitarioPercentual,
      vlrTotalCompra: itemItens.valorTotal,
      economia: mapItens[chave].valorTotalItem - itemItens.valorTotal
    ]
  }
  
  
  dadosItens = fonteItensGlobal.busca(criterio: "processoAdministrativo.id = ${chaveMap.processoId} and item.material.id = ${chaveMap.itemId} and situacao in ('VENCEU', 'CREDENCIADO')", campos: "processoAdministrativo(id, formaJulgamento(tipoJulgamento)), quantidade, valorUnitarioPercentual, valorTotal, id, participante(id, fornecedor(id, pessoa(cpfCnpj, nome))), item(material(id), configuracao(valorTotal))").each{ itemItens ->
    
    if(itemItens.processoAdministrativo.formaJulgamento.tipoJulgamento.equals(['ITEM','LOTE'])){
      return
    }
    
    chave = [
      processoId: itemItens.processoAdministrativo.id,
      itemId: itemItens.item.material.id
    ]
    
    mapItens[chave]['listFornecedores'] << [
      nomeFornecedor: itemItens.participante.fornecedor.pessoa.nome,
      cpfCnpjFornecedor: formataCpfCnpj(itemItens.participante.fornecedor.pessoa.cpfCnpj, false),
      qtdCompra: itemItens.quantidade,
      vlrUnitarioCompra: itemItens.valorUnitarioPercentual,
      vlrTotalCompra: itemItens.valorTotal,
      economia: mapItens[chave].valorTotalItem - itemItens.valorTotal
    ]
  }

  //PROCESSO POR LOTE
  def fonteItens = Dados.compras.v1.processosAdministrativos.lotes.itens;
  def filtroItens = "id.processoAdministrativoLote.processoAdministrativo.id = ${chaveMap.processoId}";
  def dadosItens = fonteItens.busca(criterio: filtroItens,campos: "id(processoAdministrativoLote(id), processoAdministrativoItem(material(id)))");
  for(def itemItens in dadosItens.findAll{it.id.processoAdministrativoItem.material.id == chaveMap.itemId}){
      def loteId = itemItens.id.processoAdministrativoLote.id;

      //PARTICIPANTE VENCEDOR DO LOTE
      def fonteClassificacoes = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
      def filtroClassificacoes = "processoAdministrativo.id = ${chaveMap.processoId} and lote.id = $loteId and situacao in ('VENCEU', 'CREDENCIADO')";
      def participanteId = fonteClassificacoes.busca(criterio: filtroClassificacoes,campos: "participante(id)", primeiro: true).participante.id;

      def fonteParticipanteItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
      def filtroParticipantesItens = "processoAdministrativo.id = ${chaveMap.processoId} and participante.id = $participanteId and item.material.id = ${chaveMap.itemId}";
      def dadosParticipantesItens = fonteParticipanteItens.busca(criterio: filtroParticipantesItens,campos: "processoAdministrativo(formaJulgamento(tipoJulgamento)), participante(fornecedor(pessoa(nome, cpfCnpj))), quantidade, valorUnitarioPercentual, valorTotal")
      
      for(def itemClassificacao in dadosParticipantesItens){
          
        chave = [
          processoId: chaveMap.processoId,
          itemId: chaveMap.itemId
        ];
        
        mapItens[chave]['listFornecedores'] << [
          nomeFornecedor: itemClassificacao.participante.fornecedor.pessoa.nome,
          cpfCnpjFornecedor: formataCpfCnpj(itemClassificacao.participante.fornecedor.pessoa.cpfCnpj, false),
          qtdCompra: itemClassificacao.quantidade,
          vlrUnitarioCompra: itemClassificacao.valorUnitarioPercentual,
          vlrTotalCompra: itemClassificacao.valorTotal,
          economia: mapItens[chave].valorTotalItem - itemClassificacao.valorTotal
        ];
      }
  }
}

//Funções reservadas
def formataCpfCnpj(pCpfCnpj, ehEntidade){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      if(ehEntidade){
        return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
      }else{
        return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
      }
      
    } else if (pCpfCnpj.length() == 14) {
      if(ehEntidade){
        return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
      }else{
        return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
      }
    }
  }
  return ""
}

def formataCep(pCep){
  if(pCep){
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formatarTelefone(pTelefone){
  if(pTelefone){
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    }
    else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
  
}


mapItens = mapItens.sort{a, b -> a.value.get('descricaoItem') <=> b.value.get('descricaoItem') ?: a.value.get('nomeEntidadeProcesso') <=> b.value.get('nomeEntidadeProcesso') }

//imprimir 'mapItens: ' + mapItens

mapItens.each{ chave, valor ->
  fonte.inserirLinha(valor)
}

retornar fonte;
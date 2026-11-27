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
  
  numeroProcesso: Esquema.caracter,
  anoProcesso: Esquema.caracter,
  modalidade: Esquema.caracter,
  orgao: Esquema.caracter,
  processoInterno: Esquema.caracter,
  abertura: Esquema.caracter,
  listDados: Esquema.objeto([
    numeroItem: Esquema.inteiro,
    codigoMaterial: Esquema.inteiro,
    descricaoMaterial: Esquema.caracter,
    descricaoEspecificacao: Esquema.caracter,
    quantidade: Esquema.numero,
    valorReferencia: Esquema.numero,
    valorOfertado: Esquema.numero,
    desagio: Esquema.caracter,
  ]),
  referenciaParcial: Esquema.numero,
  ofertadoParcial: Esquema.numero,
  referenciaTotal: Esquema.numero,
  ofertadoTotal: Esquema.numero,
  desagioTotal: Esquema.caracter,
]


//FONTES DE DADOS
fonte = Dados.dinamico.v2.novo(esquema);
fonteProcessosItens = Dados.compras.v1.processosAdministrativos.itens;
fonteItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
fonteEntidades = Dados.frotas.v1.entidades;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades?.cep ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}


//PARÂMETROS E CRITÉRIOS
pEntidade = parametros.pEntidade.selecionado
pProcesso = parametros?.pProcesso?.selecionados?:nulo;

filtroProcesso = "entidade.id = $pEntidade"

if(pProcesso){
  filtroProcesso += " and configuracao.processoAdministrativo.id in (${pProcesso.join(', ')})"
}

mapProcessos = [:]
listItens = []
referenciaTotal = 0
ofertadoTotal = 0

imprimir filtroProcesso

dadosItens = fonteProcessosItens.busca(criterio: filtroProcesso, campos: "id, numero, configuracao(processoAdministrativo(id, situacao, numeroProcesso, numeroProtocolo, anoProtocolo, parametroExercicio(exercicio), formaContratacao(dataAberturaEnvelope, modalidade(descricao))), material(id, descricao), materialEspecificacao(id, descricao), valorUnitario, valorTotal, quantidade), situacaoLances").each{ itensProcesso ->
  
  if(itensProcesso.configuracao.processoAdministrativo.situacao != 'HOMOLOGADO'){
    return
  }
  
  valorOfertado = 0
  valorUnitario = 0
  desagioTotal = ''
  
  chave = itensProcesso.configuracao.processoAdministrativo.id
  
  valorUnitario = itensProcesso.configuracao.valorUnitario
  
  if(!mapProcessos[chave]){
    mapProcessos[chave] = [
      numeroProcesso: itensProcesso.configuracao.processoAdministrativo.numeroProcesso, 
      anoProcesso: itensProcesso.configuracao.processoAdministrativo.parametroExercicio.exercicio,
      modalidade: itensProcesso.configuracao.processoAdministrativo.formaContratacao.modalidade.descricao,
      orgao: '',
      processoInterno: itensProcesso.configuracao.processoAdministrativo.numeroProtocolo + "/" + itensProcesso.configuracao.processoAdministrativo.anoProtocolo,
      abertura: itensProcesso.configuracao.processoAdministrativo.formaContratacao.dataAberturaEnvelope.format("dd/MM/yyyy hh:MM:ss"),
      listDados: [],
      referenciaParcial: 0,
      ofertadoParcial: 0,
      
      entidade_cnpj: entidade_cnpj,
      entidade_bairro: entidade_bairro,
      entidade_endereco: entidade_endereco,
      entidade_cep: entidade_cep,
      entidade_numero: entidade_numero,
      entidade_telefone: entidade_telefone,
      entidade_email: entidade_email,
      entidade_site: entidade_site,
      entidade_nomeEstado: entidade_nomeEstado,
      entidade_nomeMunicipio: entidade_nomeMunicipio,
      
    ]
  }
}

mapProcessos.keySet().collate(200).each { idProcesso ->
  
  criterioItens = "processoAdministrativo.id in (${idProcesso.join(', ')}) and participanteClassificacao.situacao = 'VENCEU'"
  
  dadosItensParticipantes = fonteItens.busca(criterio: criterioItens, campos: "processoAdministrativo(id), item(material(codigoMaterial, descricao), materialEspecificacao(descricao), configuracao(quantidade, valorUnitario), numero), valorUnitarioPercentual").each{ itemParticipantes ->
    
    chave = itemParticipantes.processoAdministrativo.id
    
    valorUnitario = itemParticipantes.item.configuracao.valorUnitario
    valorOfertado = itemParticipantes.valorUnitarioPercentual ?: 0
    
    listItens = [
      numeroItem: itemParticipantes.item.numero,
      codigoMaterial: itemParticipantes.item.material.codigoMaterial,
      descricaoMaterial: itemParticipantes.item.material.descricao,
      descricaoEspecificacao: itemParticipantes.item.materialEspecificacao.descricao,
      quantidade: itemParticipantes.item.configuracao.quantidade,
      valorReferencia: valorUnitario,
      valorOfertado: valorOfertado,
      desagio: String.format("%.4f", 100 - ((valorOfertado * 100) / valorUnitario)) + '%'
    ]
  
  
  mapProcessos[chave]['listDados'] << listItens
  mapProcessos[chave]['referenciaParcial'] += valorUnitario
  mapProcessos[chave]['ofertadoParcial'] += valorOfertado
  
  referenciaTotal += valorUnitario
  ofertadoTotal += valorOfertado
}
  desagioTotal = String.format("%.4f", 100 - ((ofertadoTotal * 100) / referenciaTotal)) + '%'
}



mapProcessos = mapProcessos.sort{a, b -> a.value.get("anoProcesso") <=> b.value.get("anoProcesso") ?: a.value.get("numeroProcesso") <=> b.value.get("numeroProcesso")}

mapProcessos.each{ chave, valor ->
  
  if(valor.listDados.desagio[0] == '0,0000%'){
    return
  }
  
  fonte.inserirLinha(
    numeroProcesso: valor.numeroProcesso,
    anoProcesso: valor.anoProcesso,
    modalidade: valor.modalidade,
    orgao: valor.orgao,
    processoInterno: valor.processoInterno,
    abertura: valor.abertura,
    listDados: valor.listDados,
    referenciaParcial: valor.referenciaParcial,
    ofertadoParcial: valor.ofertadoParcial,
    
    entidade_cnpj: valor.entidade_cnpj,
    entidade_bairro: valor.entidade_bairro,
    entidade_endereco: valor.entidade_endereco,
    entidade_cep: valor.entidade_cep,
    entidade_numero: valor.entidade_numero,
    entidade_telefone: valor.entidade_telefone,
    entidade_email: valor.entidade_email,
    entidade_site: valor.entidade_site,
    entidade_nomeEstado: valor.entidade_nomeEstado,
    entidade_nomeMunicipio: valor.entidade_nomeMunicipio,
    
    referenciaTotal: referenciaTotal,
    ofertadoTotal: ofertadoTotal,
    desagioTotal: desagioTotal,
  )
}

retornar fonte;    
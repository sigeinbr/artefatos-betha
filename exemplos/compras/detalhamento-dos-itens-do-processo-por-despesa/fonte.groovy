esquema = [
  idEntidade: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  idDespesa: Esquema.caracter,
  despesaItem: Esquema.caracter,
  numeroItem: Esquema.caracter,
  organograma: Esquema.caracter,
  quantidade:  Esquema.numero,
  valorUnitario: Esquema.numero,
  valorTotal: Esquema.numero,
  natureza:  Esquema.caracter,
  material: Esquema.caracter,
  materialEspec: Esquema.caracter,
  processoAno: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  modalidadeProcesso: Esquema.caracter,
  valorTotalProcesso: Esquema.numero,
  mascaraDespesa: Esquema.caracter,
  listaDivisaoOrg: Esquema.objeto([
    numeroItem: Esquema.caracter,
    organograma: Esquema.caracter,
    quantidade: Esquema.numero,
    valorUnitario: Esquema.numero,
    valorTotal: Esquema.numero,
    material: Esquema.caracter,
    materialEspec: Esquema.caracter
  ]),
  listaOrgaosParticipantes: Esquema.objeto([
    orgao: Esquema.caracter,
  ]),
  valorTotalGeral: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteProcessoAdministrativoEntidadeParticipanteItem = Dados.compras.v1.processoAdministrativoEntidadeParticipanteItem;
fonteDespesas = Dados.compras.v1.processoAdministrativoEntidadeParticipanteItem.despesas;
fonteProcessoadministrativoitemdivisaoorganograma = Dados.compras.v1.processoadministrativoitemdivisaoorganograma;
fonteDespesaUnica = Dados.compras.v1.processosAdministrativos.despesas;

//PARÂMETROS
p_entidade = parametros.entidade.selecionado
p_processoAno = parametros.processoAno.selecionado
p_organograma = parametros.organograma.selecionados.valor
p_material = parametros.material.selecionados.valor
p_especMaterial = parametros.especificacaoMaterial.selecionados.valor
p_mostrarEspec = parametros.mostrarEspecificacao.selecionado.valor

listaOrganograma =[]
if(p_organograma){
  p_organograma.each{
    listaOrganograma << it.esquerda(5)
  }
}

fonteEntidades = Dados.compras.v1.entidades;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades.cnpj;  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades.cep;  
  entidade_telefone = itemEntidades.telefone;
  entidade_email = itemEntidades?.email ?: null;
  entidade_site = itemEntidades?.site ?: null;
}


//CRIAÇÃO CRITÉRIO                                      entidadeParticipante.entidade.id = $p_entidade 
filtroProcessoAdministrativoEntidadeParticipanteItem = " entidade.id = $p_entidade and entidadeParticipante.processoAdministrativo.id = $p_processoAno " 
if (p_material){
  filtroProcessoAdministrativoEntidadeParticipanteItem += " and item.material.id in (${p_material.join(', ')}) "
}
//imprimir filtroProcessoAdministrativoEntidadeParticipanteItem
objDados = []
listaProc = []
listaDivisaoOrg = []
listaOrgaosParticipantes = []
valorTotalGeral = 0

dadosProcessoAdministrativoEntidadeParticipanteItem = fonteProcessoAdministrativoEntidadeParticipanteItem.busca(criterio: filtroProcessoAdministrativoEntidadeParticipanteItem, campos: "entidadeParticipante(id,processoAdministrativo(id,numeroProcesso,valorTotalItens,parametroExercicio(exercicio), formaContratacao(modalidade(descricao))), entidade(id,nome, endereco, bairro, numero, telefone, email, site, nomeEstado, nomeMunicipio, cep, cnpj)), item(id,numero,material(descricao,codigoMaterial, unidadeMedida(simbolo)),especificacao(id,descricao,codigoEspecificacao), procAdmItem(configuracao(valorUnitario)),total,quantidade)")
percorrer (dadosProcessoAdministrativoEntidadeParticipanteItem) { item ->
  //imprimir "entrou"
  divisaoPorDespesa = "NAO"
  materialEspec = ""
  valorItemDespesa = item.item.total
  quantidade = item.item.quantidade
  valorUnitario = valorItemDespesa /quantidade
  
  
  if (!(p_especMaterial.isEmpty()) && !(item.item.especificacao.id in p_especMaterial)){
    continuar() 
  }  
  
  
  if (p_mostrarEspec == 'SIM'){
    materialEspec = "("+item.item.especificacao.codigoEspecificacao+" - "+item.item.especificacao.descricao+")"
  }
  
  
  
  dadosProcessoadministrativoitemdivisaoorganograma = fonteProcessoadministrativoitemdivisaoorganograma.busca(criterio: "processoAdministrativoItem.id = $item.item.id" ,campos:"quantidadeDistribuida, quantidadeContratada,organograma(numero, descricao, configuracao(id, mascara)), processoAdministrativoItem(id,numero,total,configuracao(valorUnitario, processoAdministrativo(numeroProcesso, parametroExercicio(exercicio))), materialEspecificacao(codigoEspecificacao,descricao), material(codigoMaterial,descricao)), processoAdministrativoEntidadeParticipanteItem(entidadeParticipante(id))")
  percorrer (dadosProcessoadministrativoitemdivisaoorganograma) { itemDivisaoOrg ->
    processoItemId = itemDivisaoOrg.processoAdministrativoItem.id
    materialEspec = ""
    organograma = itemDivisaoOrg.organograma.numero
    mascara = itemDivisaoOrg.organograma.configuracao.mascara
    organogramaFormatado = getOrganograma(organograma,mascara)
    vlrTotal =  itemDivisaoOrg.quantidadeDistribuida * itemDivisaoOrg.processoAdministrativoItem.configuracao.valorUnitario
    vlrUnitario = itemDivisaoOrg.processoAdministrativoItem.configuracao.valorUnitario
    quantidade = itemDivisaoOrg.quantidadeDistribuida
    
    if (p_mostrarEspec == 'SIM'){
      materialEspec = "("+itemDivisaoOrg.processoAdministrativoItem.materialEspecificacao.codigoEspecificacao+" - "+itemDivisaoOrg.processoAdministrativoItem.materialEspecificacao.descricao+")"
    }
    
    listaOrgaosParticipantes << [
      orgao: getOrganogramaPai(organogramaFormatado.split('\\.')[0], itemDivisaoOrg.organograma.configuracao.id),
    ]
    
    listaDivisaoOrg << [
      idEntidade: itemDivisaoOrg.processoAdministrativoEntidadeParticipanteItem.entidadeParticipante.id,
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
      nomeEntidade: itemDivisaoOrg.processoAdministrativoEntidadeParticipanteItem.entidadeParticipante.entidade.nome,
      numeroItem: itemDivisaoOrg.processoAdministrativoItem.numero,
      organograma: organogramaFormatado,
      quantidade:  quantidade,
      valorUnitario: vlrUnitario,
      valorTotal: vlrTotal,
      material: itemDivisaoOrg.processoAdministrativoItem.material.codigoMaterial+" - "+itemDivisaoOrg.processoAdministrativoItem.material.descricao,
      materialEspec: materialEspec,
      processoAno: itemDivisaoOrg.processoAdministrativoItem.configuracao.processoAdministrativo.numeroProcesso +"/"+itemDivisaoOrg.processoAdministrativoItem.configuracao.processoAdministrativo.parametroExercicio.exercicio
    ]
    valorTotalGeral += vlrTotal
    // imprimir "passou"
  }
  
  listaDivisaoOrg = listaDivisaoOrg.sort{ a, b -> a.numeroItem <=> b.numeroItem ?: a.organograma <=> b.organograma }
  
  listaOrgaosParticipantes = listaOrgaosParticipantes.unique().sort{ a, b-> a.orgao <=> b.orgao }
  mascaraDefaultDespesa = /(\d{2})(\d{3})(\d{2})(\d{3})(\d{4})(\d{4})(\d)(\d)(\d{2})(\d{2})(\d{2})/
  
  filtroDespesas = "processoAdministrativo.numeroProcesso = $item.entidadeParticipante.processoAdministrativo.numeroProcesso and processoAdministrativo.exercicio = $item.entidadeParticipante.processoAdministrativo.parametroExercicio.exercicio and entidade.id = $p_entidade and procAdmItem.numero = $item.item.numero"
  if (p_material){
    filtroDespesas += "  and material.id in (${p_material.join(', ')})" 
  }
  
  dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas,campos: "valorTotal, despesa(id, mascara, descricao, organograma, natureza, numeroDespesa, parametroExercicio(exercicio,configOrgan(mascara)), recursoContabil(numeroFormatado, descricao)), procAdmItem(id,numero,configuracao(valorUnitario,processoAdministrativo(numeroProcesso, parametroExercicio(exercicio))), material(codigoMaterial, descricao),materialEspecificacao(id, codigoEspecificacao, descricao)),procAdmEntidParticItem(entidadeParticipante(id,entidade(nome)))")
  percorrer (dadosDespesas) { itemDespesas ->
    
    divisaoPorDespesa = "SIM"
    idDespesa = itemDespesas.despesa.id
    despesa = itemDespesas.despesa.numeroDespesa + "/" + itemDespesas.despesa.parametroExercicio.exercicio + " - " + itemDespesas.despesa.descricao
    
    valorItemDespesa = itemDespesas.valorTotal
    valorUnitario = itemDespesas.procAdmItem.configuracao.valorUnitario
    quantidade = valorItemDespesa / valorUnitario
    
    organograma = itemDespesas.despesa.organograma
    
    mascaraDespesa = itemDespesas.despesa.mascara.replaceAll(mascaraDefaultDespesa, '$1.$2.$3.$4.$5.$6.$7.$8.$9.$10.$11') + " / " + itemDespesas.despesa.recursoContabil.numeroFormatado + ' - ' + itemDespesas.despesa.recursoContabil.descricao
    
    mascara =  itemDespesas.despesa.parametroExercicio.configOrgan.mascara
    organogramaDespesa = getOrganograma(organograma,mascara)
    natureza = itemDespesas.despesa.natureza
    natureza = natureza.esquerda(1)+"." +natureza.subTexto(1,1)+"."+natureza.subTexto(2,2)+"."+natureza.subTexto(4,2)+"."+natureza.subTexto(6,2)
    
    if (!(listaOrganograma.isEmpty()) && !(organograma in (listaOrganograma.join(',')))){
      continuar()
    }
    
    objDados << [
      idEntidade: item.entidadeParticipante.id,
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
      nomeEntidade: item.entidadeParticipante.entidade.nome,
      idDespesa: idDespesa,
      despesaItem: despesa,
      numeroItem: item.item.numero,
      organograma: organogramaDespesa,
      quantidade:  quantidade,
      valorUnitario: valorUnitario,
      valorTotal: valorItemDespesa,
      natureza:  natureza,
      material: item.item.material.codigoMaterial+" - "+item.item.material.descricao,
      materialEspec: materialEspec,
      unidadeMedida: item.item.material.unidadeMedida.simbolo,
      processoAno: item.entidadeParticipante.processoAdministrativo.numeroProcesso + "/" + item.entidadeParticipante.processoAdministrativo.parametroExercicio.exercicio,
      modalidadeProcesso: item.entidadeParticipante.processoAdministrativo.formaContratacao.modalidade.descricao,
      valorTotalProcesso: item.entidadeParticipante.processoAdministrativo.valorTotalItens,
      listaDivisaoOrg: listaDivisaoOrg,
      listaOrgaosParticipantes: listaOrgaosParticipantes,
      valorTotalGeral: 0.0,
      mascaraDespesa: mascaraDespesa
    ]
    
  }
  
  if (divisaoPorDespesa == "NAO"){
    
    
    filtroDespesaUnica = "processoAdm.parametroExercicio.exercicio = $item.entidadeParticipante.processoAdministrativo.parametroExercicio.exercicio and processoAdm.numeroProcesso = $item.entidadeParticipante.processoAdministrativo.numeroProcesso"
    
    dadosDespesaUnica = fonteDespesaUnica.busca(campos: "despesa(id,numeroDespesa,mascara,mascaraFormatada,descricao,organograma,natureza,parametroExercicio(exercicio,configOrgan(mascara)), recursoContabil(numeroFormatado, descricao))",criterio: filtroDespesaUnica)
    
    percorrer (dadosDespesaUnica) { itemDespesas ->
      idDespesa = itemDespesas.despesa.id
      despesa = itemDespesas.despesa.numeroDespesa+"/"+itemDespesas.despesa.parametroExercicio.exercicio+ " - "+ itemDespesas.despesa.descricao
      organograma = itemDespesas.despesa.organograma
      mascara =  itemDespesas.despesa.parametroExercicio.configOrgan.mascara
      organogramaDespesa = getOrganograma(organograma,mascara)
      natureza = itemDespesas.despesa.natureza
      natureza = natureza.esquerda(1)+"." +natureza.subTexto(1,1)+"."+natureza.subTexto(2,2)+"."+natureza.subTexto(4,2)+"."+natureza.subTexto(6,2)
      mascaraDespesa = itemDespesas.despesa.mascara.replaceAll(mascaraDefaultDespesa, '$1.$2.$3.$4.$5.$6.$7.$8.$9.$10.$11') + " / " + itemDespesas.despesa.recursoContabil.numeroFormatado + ' - ' + itemDespesas.despesa.recursoContabil.descricao
      
    }
  }
  
  if (!(listaOrganograma.isEmpty()) && !(organograma in (listaOrganograma.join(',')))){
    continuar()
  }
  if (divisaoPorDespesa == "NAO" && dadosDespesaUnica.size() > 0){
    objDados << [
      idEntidade: item.entidadeParticipante.id,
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
      nomeEntidade: item.entidadeParticipante.entidade.nome,
      idDespesa: idDespesa,
      despesaItem: despesa,
      numeroItem: item.item.numero,
      organograma: organogramaDespesa,
      quantidade:  quantidade,
      valorUnitario: valorUnitario,
      valorTotal: valorItemDespesa,
      natureza:  natureza,
      material: item.item.material.codigoMaterial+" - "+item.item.material.descricao,
      materialEspec: materialEspec,
      unidadeMedida: item.item.material.unidadeMedida.simbolo,
      processoAno: item.entidadeParticipante.processoAdministrativo.numeroProcesso +"/"+item.entidadeParticipante.processoAdministrativo.parametroExercicio.exercicio,
      modalidadeProcesso: item.entidadeParticipante.processoAdministrativo.formaContratacao.modalidade.descricao,
      valorTotalProcesso: item.entidadeParticipante.processoAdministrativo.valorTotalItens,
      listaDivisaoOrg: listaDivisaoOrg,
      listaOrgaosParticipantes: listaOrgaosParticipantes,
      valorTotalGeral: 0.0,
      mascaraDespesa: mascaraDespesa
    ]
  }
}

sorted = objDados.sort { o1, o2 -> o1.idEntidade <=> o2.idEntidade ?: o1.despesaItem <=> o2.despesaItem ?: o1.numeroItem <=> o2.numeroItem }

sorted.each{ item ->
  item.valorTotalGeral = valorTotalGeral
  imprimir item
  fonte.inserirLinha(item)  
}

retornar fonte

/***FUNÇÕES***
*************/
def getOrganograma(organograma, mascara){
  organograma.each{
    mascara = mascara.replaceFirst("#",it) 
  }
  mascara = mascara.replaceAll(".#","").replaceAll("#","")
  return mascara
}

def getOrganogramaPai(organograma, idConfiguracao){
  org = ""
  descricao = ""
  
  fonteOrganogramas = Dados.compras.v1.organogramas;
  
  dadosOrganograma = fonteOrganogramas.busca(campos: "numero, descricao, nivel, configuracao(id, mascara, descricao)", criterio: "numero like '${organograma}%' and nivel = 1 and configuracao.id = $idConfiguracao").each{ itemOrganogramas ->
    
    org = itemOrganogramas.configuracao.mascara
    descricao = itemOrganogramas.descricao
    
    itemOrganogramas.numero.each{
      org = org.replaceFirst("#", it)
    }
    org = org.replaceAll(".#","").replaceAll("#","")
  }
  
  return org.split('\\.')[0] + ' - ' + descricao
}

def getDespesa(idProcessoAdministrativo){
  fonteDespesas = Dados.compras.v1.processosAdministrativos.despesas;
  filtroDespesas = "processoAdm.id = $idProcessoAdministrativo"
  dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas,campos: "despesa(numeroDespesa, parametroExercicio(exercicio), descricao)")
  
  percorrer (dadosDespesas) { itemDespesas ->
    despesa = itemDespesas.despesa.numeroDespesa+"/"+itemDespesas.despesa.parametroExercicio.exercicio+ " - "+ itemDespesas.despesa.descricao
  }
  return despesa
}
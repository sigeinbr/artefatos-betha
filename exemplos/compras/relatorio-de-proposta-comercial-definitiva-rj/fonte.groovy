/* Atualizado dia 14/08/2025 - Pedro Souza - ticket 55726 */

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
  
  processoId: Esquema.inteiro,
  processoNumero: Esquema.caracter,
  processoAno: Esquema.caracter,
  vigencia: Esquema.caracter,
  idParticipante: Esquema.inteiro,
  nomeParticipante: Esquema.caracter,
  cpfCpnjParticipante: Esquema.caracter,
  telefoneParticipante: Esquema.caracter,
  emailParticipante: Esquema.caracter,
  nomeRepresentante: Esquema.caracter,
  cpfRepresentante: Esquema.caracter,
  itens: Esquema.objeto([
    numeroItem: Esquema.caracter,
    codigoItem: Esquema.inteiro,
    descricaoItem: Esquema.caracter,
    especificacao: Esquema.caracter,
    marca: Esquema.caracter,
    quantidade: Esquema.inteiro,
    valorUnitario: Esquema.numero,
    valorTotal: Esquema.numero,
    classificacao: Esquema.caracter,
  ]),
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
fonteEntidades = Dados.compras.v1.entidades;
fonteLancesPregao = Dados.compras.v1.lancesPregao;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = formataCpfCnpj(itemEntidades.cnpj, false);  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = formataCep(itemEntidades.cep);  
  entidade_telefone = formatarTelefone(itemEntidades.telefone, false);
  entidade_email = itemEntidades?.email ?: null;
  entidade_site = itemEntidades?.site ?: null;
}

mapaParticipante = [:]

pEntidade = parametros.pEntidade.selecionado
pProcesso = parametros.pProcesso.selecionado
pFornecedor = parametros.pFornecedor.selecionados
pEspecificacao = parametros.pEspecificacao.selecionado
pSituacao = parametros?.pSituacao?.selecionado?.toString()?: "VENCEDORES"


filtroItens = "entidade.id = $pEntidade"

if(pProcesso){
  filtroItens += " and processoAdministrativo.id = $pProcesso"
}

if(pFornecedor){
  filtroItens += " and participante.id in (${pFornecedor.join(', ')})"
}

/*if(pSituacao == "VENCEDORES"){
filtroItens += " and participanteClassificacao.situacao in ('VENCEU')"
}else{
filtroItens += " and participanteClassificacao.situacao in ('VENCEU', 'PERDEU')"
}*/

mapClassificacao = [:]

se(pSituacao == "LANCES"){
  imprimir "Situação LANCES"
  
  filtroLancesPregao = "entidade.id = $pEntidade and processoAdministrativo.id = $pProcesso"
  dadosLances = fonteLancesPregao.busca(
    criterio: filtroLancesPregao,
    campos: "situacaoDisputaLance, propostaParticipanteClassificacao(itemPropostaParticipante(item(id, numero)), participante(fornecedor(id, pessoa(nome, id)))), valorLance"
  ).findAll{it.situacaoDisputaLance == "LANCES" || it.situacaoDisputaLance == "DECLINOU"}
  
  percorrer (dadosLances) { itemLances ->
    
    itemId = itemLances.propostaParticipanteClassificacao.itemPropostaParticipante.item.id
    participanteId = itemLances.propostaParticipanteClassificacao.participante.fornecedor.id
    
    filtroItensAtual = filtroItens + " and item.id = $itemId and participante.fornecedor.id = $participanteId"
    fonteItens.busca(
      ordenacao: "participanteClassificacao.classificacao asc", 
      criterio: filtroItensAtual, 
      campos: "item(numero, material(descricaoCompleta, codigoMaterial), materialEspecificacao(descricaoCompleta)), marca, quantidade, valorUnitarioPercentual, valorTotal, participanteClassificacao(classificacao, situacao), participante(id, fornecedor(id, pessoa(nome, cpfCnpj, email, telefone, celular)), nomeRepresentante, cpfRepresentante, representanteLegal), processoAdministrativo(formaJulgamento(tipoJulgamento), id, vigencia, numeroProcesso, parametroExercicio(exercicio))"
    ).each { item ->
      
      classificacao = item.participanteClassificacao.classificacao
      situacao = item.participanteClassificacao.situacao
      tipoJulgamento = item.processoAdministrativo.formaJulgamento.tipoJulgamento
      
      if(tipoJulgamento.equals("GLOBAL")){
        chave =  item.participante.fornecedor.id
        
        if(!mapClassificacao[chave]){
          mapClassificacao[chave] = [
            classificacao: item.participanteClassificacao.classificacao,
            situacao: item.participanteClassificacao.situacao
          ]
        }
        
        classificacao = mapClassificacao[chave].classificacao
        situacao = mapClassificacao[chave].situacao
      }
      
      chave = [
        processoId: item.processoAdministrativo.id,
        participanteId: item.participante.id
      ]
      
      listaItem = [
        numeroItem: item.item.numero,
        codigoItem: item.item.material.codigoMaterial,
        descricaoItem: item.item.material.descricaoCompleta,
        especificacao: item.item.materialEspecificacao.descricaoCompleta.replaceAll("\n", ""),
        marca: item.marca,
        quantidade: item.quantidade,
        valorUnitario: item.valorUnitarioPercentual,
        valorTotal: item.valorTotal,
        classificacao: classificacao,
      ]
      
      if(!mapaParticipante[chave]){
        mapaParticipante[chave] = [
          processoId: item.processoAdministrativo.id,
          processoNumero: item.processoAdministrativo.numeroProcesso,
          processoAno: item.processoAdministrativo.parametroExercicio.exercicio,
          vigencia: item.processoAdministrativo.vigencia,
          idParticipante: item.participante.fornecedor.id,
          nomeParticipante: item.participante.fornecedor.pessoa.nome,
          cpfCpnjParticipante: formataCpfCnpj(item.participante.fornecedor.pessoa.cpfCnpj, false),
          telefoneParticipante: formatarTelefone(item.participante.fornecedor.pessoa.telefone, false),
          emailParticipante: item.participante.fornecedor.pessoa.email,
          nomeRepresentante: item.participante.nomeRepresentante,
          cpfRepresentante: formataCpfCnpj(item.participante.cpfRepresentante, false),
          itens: [listaItem],
        ]
      }else{
        mapaParticipante[chave]["itens"] << listaItem
      }
    }
  }
} senao {
  imprimir "Situação VENCEDORES OU CLASSIFICACAO"
  
  fonteItens.busca(
    ordenacao: "participanteClassificacao.classificacao asc", 
    criterio: filtroItens, 
    campos: "item(numero, material(descricaoCompleta, codigoMaterial), materialEspecificacao(descricaoCompleta)), marca, quantidade, valorUnitarioPercentual, valorTotal, participanteClassificacao(classificacao, situacao), participante(id, fornecedor(id, pessoa(nome, cpfCnpj, email, telefone, celular)), nomeRepresentante, cpfRepresentante, representanteLegal), processoAdministrativo(formaJulgamento(tipoJulgamento), id, vigencia, numeroProcesso, parametroExercicio(exercicio))"
  ).each { item ->
    
    classificacao = item.participanteClassificacao.classificacao
    situacao = item.participanteClassificacao.situacao
    tipoJulgamento = item.processoAdministrativo.formaJulgamento.tipoJulgamento
    
    if(tipoJulgamento.equals("GLOBAL")){
      chave =  item.participante.fornecedor.id
      
      if(!mapClassificacao[chave]){
        mapClassificacao[chave] = [
          classificacao: item.participanteClassificacao.classificacao,
          situacao: item.participanteClassificacao.situacao
        ]
      }
      
      classificacao = mapClassificacao[chave].classificacao
      situacao = mapClassificacao[chave].situacao
    }
    
    imprimir 'situacao: ' + situacao
    
    if(pSituacao == "VENCEDORES" && situacao != "VENCEU"){
      return
    }else if (pSituacao == "CLASSIFICACAO" && (situacao != "VENCEU" && situacao != "PERDEU")){
      return
    }
    
    imprimir 'item: ' + item
    
    chave = [
      processoId: item.processoAdministrativo.id,
      participanteId: item.participante.id
    ]
    
    listaItem = [
      numeroItem: item.item.numero,
      codigoItem: item.item.material.codigoMaterial,
      descricaoItem: item.item.material.descricaoCompleta,
      especificacao: item.item.materialEspecificacao.descricaoCompleta.replaceAll("\n", ""),
      marca: item.marca,
      quantidade: item.quantidade,
      valorUnitario: item.valorUnitarioPercentual,
      valorTotal: item.valorTotal,
      classificacao: classificacao,
    ]
    
    if(!mapaParticipante[chave]){
      mapaParticipante[chave] = [
        processoId: item.processoAdministrativo.id,
        processoNumero: item.processoAdministrativo.numeroProcesso,
        processoAno: item.processoAdministrativo.parametroExercicio.exercicio,
        vigencia: item.processoAdministrativo.vigencia,
        idParticipante: item.participante.fornecedor.id,
        nomeParticipante: item.participante.fornecedor.pessoa.nome,
        cpfCpnjParticipante: formataCpfCnpj(item.participante.fornecedor.pessoa.cpfCnpj, false),
        telefoneParticipante: formatarTelefone(item.participante.fornecedor.pessoa.telefone, false),
        emailParticipante: item.participante.fornecedor.pessoa.email,
        nomeRepresentante: item.participante.nomeRepresentante,
        cpfRepresentante: formataCpfCnpj(item.participante.cpfRepresentante, false),
        itens: [listaItem],
      ]
    }else{
      mapaParticipante[chave]["itens"] << listaItem
    }
  }
}

mapaParticipante = mapaParticipante.sort{b, a -> a.value.get('processoAno') <=> b.value.get('processoAno') ?: a.value.get('processoNumero') <=> b.value.get('processoNumero')}
mapaParticipante = mapaParticipante.values().groupBy{ it.processoId }

mapaParticipante.each{ chave, valor ->
  valor.each{ 
    
    listaItensSorted = it.itens.sort {a, b -> a.numeroItem <=> b.numeroItem}  
    linha = [
      processoId: it.processoId,
      processoNumero: it.processoNumero,
      processoAno: it.processoAno,
      vigencia: it.vigencia,
      idParticipante: it.idParticipante,
      nomeParticipante: it.nomeParticipante,
      cpfCpnjParticipante: it.cpfCpnjParticipante,
      telefoneParticipante: it.telefoneParticipante,
      emailParticipante: it.emailParticipante,
      nomeRepresentante: it.nomeRepresentante,
      cpfRepresentante: it.cpfRepresentante,
      itens: listaItensSorted,
      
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
    //imprimir linha
    fonte.inserirLinha(linha)
  }
}


def formataCpfCnpj(pCpfCnpj, ehEntidade){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      if(ehEntidade){
        return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
      }else{
        return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}"
      }
    } else if (pCpfCnpj.length() == 14) {
      if(ehEntidade){
        return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
      }else{
        return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}"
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

def formatarTelefone(pTelefone, ehEntidade){
  if(pTelefone){
    if (pTelefone.length() == 10) {
      if(ehEntidade){
        return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
      }else{
        return "(${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
      }
    }
    else if (pTelefone.length() == 11) {
      if(ehEntidade){
        return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
      }else{
        return "(${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
      }
    }
  }
  return ""
}

retornar fonte
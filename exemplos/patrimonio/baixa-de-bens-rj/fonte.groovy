//criado por pedro.correa em 29/10/2026 a partir do "Fonte Baixa de bens" com base no ticket 70051 - adicionado valor depreciado

esquema = [
  quebra: Esquema.inteiro,
  quebraDesc: Esquema.caracter,
  bem_descricao: Esquema.caracter,
  bem_dataAquisicao: Esquema.data,
  bem_numeroPlaca: Esquema.caracter,
  numeroBem: Esquema.inteiro,
  bem_organograma_numero: Esquema.caracter,
  bem_organograma_descricao: Esquema.caracter,
  bem_bemValores_vlAquisicao: Esquema.numero,
  bem_bemValores_vlLiquidoContabil: Esquema.numero,  
  bem_numeroComprovante: Esquema.caracter,
  bem_bemValores_anosVidaUtil: Esquema.inteiro,
  bem_estadoConservacao_descricao: Esquema.caracter,
  bem_valor_depreciado: Esquema.numero,
  baixa_numeroLote: Esquema.inteiro,
  baixa_dhBaixa: Esquema.data,
  baixa_motivo: Esquema.caracter,
  baixa_fornecedor_pessoa_nome: Esquema.caracter,
  baixa_tipoBaixa_classificacao: Esquema.caracter,
  baixa_situacao: Esquema.caracter,
  baixa_tipoBaixa_descricao: Esquema.caracter,
  fornecedor_pessoa_nome: Esquema.caracter,
  localizacaoFisica: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteBaixaBens = Dados.patrimonio.v1.baixaBens;
fonteConfiguracoesorganogramasexercicio = Dados.patrimonio.v1.configuracoesorganogramasexercicio;

entidade = parametros.entidade.selecionado
dataInicio = parametros.dataInicio.valor.format("yyyy-MM-dd'T'00:00:00")
dataFinal = parametros.dataFinal.valor.format("yyyy-MM-dd'T'23:59:59")
nLote = parametros.nLote.valor
numeroPlaca = parametros.numeroPlaca.selecionados
grupoBem = parametros.grupoBem.selecionados
//configuracaoOrganograma = parametros.configuracaoOrganograma.selecionado
nOrganograma = parametros.nOrganograma.selecionados
pTipoBaixa = parametros.pTipoBaixa.selecionados
localizacaoFisica = parametros.localizacaoFisica.selecionados
especie = parametros.especie.selecionados
agruparPor = parametros.agruparPor.selecionado?.valor
exercicio = parametros.dataFinal.valor.ano

criterioBens = "bem.entidade.id = $entidade and baixa.dhBaixa >= $dataInicio and baixa.dhBaixa <= $dataFinal and baixa.situacao = 'FINALIZADA'"

if (nLote) {
  criterioBens += " and baixa.numeroLote = $nLote"
}
if (numeroPlaca) {
  criterioBens += " and bem.numeroPlaca in ('${numeroPlaca.join("', '")}')"
}
if (grupoBem) {
  criterioBens += " and bem.grupoBem.id in (${grupoBem.join(',')})"
}
if (nOrganograma) {
  criterioBens += " and bem.organograma.id in (${nOrganograma.join(',')})"
}
if (pTipoBaixa) {
  criterioBens += " and tipoBaixa.descricao in ('${pTipoBaixa.join("', '")}')"
}
if (localizacaoFisica) {
  criterioBens += " and bem.localizacaoFisica.id in (${localizacaoFisica.join(',')})"
}
if (especie) {
  criterioBens += " and bem.especieBem.id in (${especie.join(',')})"
}

fonteEntidades = Dados.patrimonio.v1.entidades;
camposEntidades = "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio"
dadosEntidades = fonteEntidades.busca(campos:camposEntidades, criterio:"id = $contextoExecucao.idEntidade")

dadosEntidades.each{ itemEntidades ->
  entidade_cnpj = formataCpfCnpj(itemEntidades.cnpj);  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = formataCep(itemEntidades.cep);  
  entidade_telefone = formatarTelefone(itemEntidades.telefone);
  entidade_email = itemEntidades?.email ?: null;
  entidade_site = itemEntidades?.site ?: null;
}

mapBaixas = [:]

camposLocalizacaoFisica = "localizacaoFisica(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao))))))))"
camposLocalizacaoFisica2 = "id, baixa(dhBaixa, motivo, tipoBaixa(descricao, classificacao), numeroLote, fornecedor(pessoa(nome))), bem(id, grupoBem(id, descricao), organograma(id, configuracao(mascara), numero, descricao), numeroPlaca, descricao, dataAquisicao, numeroComprovante, bemValores(anosVidaUtil, vlAquisicao, vlLiquidoContabil, vlDepreciado), estadoConservacao(descricao), ${camposLocalizacaoFisica}), fornecedor(pessoa(nome))"
fonteBaixaBens.busca(campos:camposLocalizacaoFisica2, criterio:criterioBens).each{ item ->
  
  // buscando dados da quebra
  quebra = agruparPor.equals("GRUPO") ? item.bem.grupoBem.id : agruparPor.equals("ORGAO") ? getOrgao(item.bem.organograma.numero).id : agruparPor.equals("ORGANOGRAMA") ? item.bem.organograma.id : 0
  quebraDesc = agruparPor.equals("GRUPO") ? "Grupo: " + item.bem.grupoBem.descricao : agruparPor.equals("ORGAO") ? "Órgão: " + getOrgao(item.bem.organograma.numero).numero + " - " + listOrgao.descricao : agruparPor.equals("ORGANOGRAMA") ? "Organograma: " + formataOrganograma(item.bem.organograma.numero, item.bem.organograma.configuracao.mascara) + " - " + item.bem.organograma.descricao : ""
  quebraSort = agruparPor.equals("GRUPO") ? item.bem.grupoBem.descricao : agruparPor.equals("ORGAO") ? getOrgao(item.bem.organograma.numero).numeroSorted : agruparPor.equals("ORGANOGRAMA") ? item.bem.organograma.numero : ""
  
  chave = item.id
  
  mapBaixas[chave] = [
    quebra: quebra,
    quebraDesc: quebraDesc,
    quebraSort: quebraSort,
    bem_descricao: item.bem.descricao,
    bem_dataAquisicao: item.bem.dataAquisicao,
    bem_numeroPlaca: item.bem.numeroPlaca,
    numeroBem: item.numeroBem,
    bem_organograma_numero: formataOrganograma(item.bem.organograma.numero, item.bem.organograma.configuracao.mascara),
    bem_organograma_descricao: item.bem.organograma.descricao,
    bem_bemValores_vlAquisicao: item.bem.bemValores.vlAquisicao,
    bem_bemValores_vlLiquidoContabil: item.bem.bemValores.vlLiquidoContabil,
    bem_numeroComprovante: item.bem.numeroComprovante,
    bem_bemValores_anosVidaUtil: item.bem.bemValores.anosVidaUtil,
    bem_estadoConservacao_descricao: item.bem.estadoConservacao.descricao,
    bem_valor_depreciado: item.bem.bemValores.vlDepreciado,
    baixa_numeroLote: item.baixa.numeroLote,
    baixa_dhBaixa: item.baixa.dhBaixa,
    baixa_motivo: item.baixa.motivo,
    baixa_fornecedor_pessoa_nome: item.baixa.fornecedor.pessoa.nome,
    baixa_tipoBaixa_classificacao: item.baixa.tipoBaixa.classificacao,
    baixa_situacao: item.baixa.situacao,
    baixa_tipoBaixa_descricao: item.baixa.tipoBaixa.descricao,
    fornecedor_pessoa_nome: item.fornecedor.pessoa.nome,
    localizacaoFisica: getLocalizacaoFisica(item.bem.localizacaoFisica),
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

mapBaixas = mapBaixas.sort{a, b -> a.value.get('quebraSort') <=> b.value.get('quebraSort') ?:a.value.get('baixa_dhBaixa') <=> b.value.get('baixa_dhBaixa') ?: a.value.get('baixa_numeroLote') <=> b.value.get('baixa_numeroLote') ?: a.value.get('bem_numeroPlaca') <=> b.value.get('bem_numeroPlaca')}


mapBaixas.each{ chave, valor ->
  //imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte

def getOrgao(organograma){
  numeroOrg = organograma.toString().substring(0,2)
  filtroConfiguracoesorganogramasexercicio = "organograma.nivel = 1 and organograma.numero like '$numeroOrg%' and parametroExercicio.exercicio = $exercicio"
  
  dadosConfiguracoesorganogramasexercicio = fonteConfiguracoesorganogramasexercicio.busca(criterio: filtroConfiguracoesorganogramasexercicio, campos: "configuracao(mascara), parametroExercicio(exercicio), organograma(id, numero, descricao, nivel)").each{ itemConfiguracoesorganogramasexercicio ->
    listOrgao = [
      id: itemConfiguracoesorganogramasexercicio.organograma.id,
      numero: formataOrganograma(itemConfiguracoesorganogramasexercicio.organograma.numero, itemConfiguracoesorganogramasexercicio.configuracao.mascara),
      numeroSorted: itemConfiguracoesorganogramasexercicio.organograma.numero.toInteger(),
      descricao: itemConfiguracoesorganogramasexercicio.organograma.descricao
    ]
  }
  
  return listOrgao
}

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

def formataCep(pCep) {
  if (pCep) {
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formatarTelefone(pTelefone) {
  if (pTelefone) {
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    } else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
}

def getLocalizacaoFisica(listaLocalizacao) {
  localizacao = listaLocalizacao?.descricao?:""
  
  if (localizacao) {   
    nivel = "localizacaoFisicaPai"
    localizacaoAux = listaLocalizacao
    for(i = 0; i < 9 ;i++) {
      
      localizacaoAux = localizacaoAux."${nivel}"    
      descricao = localizacaoAux.descricao
      
      if (!descricao) {
        break
      }   
      localizacao = descricao + " > " + localizacao      
    }    
  }
  return localizacao
}

def formataOrganograma(organograma, mascara) {
  organograma.each{
    mascara = mascara.replaceFirst("#",it)  
  }
  mascara = mascara.replaceAll(".#","").replaceAll("#","")
  return mascara
}
esquema = [
  bem_id: Esquema.inteiro,
  bem_descricao: Esquema.caracter,
  bem_numeroPlaca: Esquema.caracter,
  bem_grupoBem_descricao: Esquema.caracter,
  bem_grupoBem_id: Esquema.inteiro,
  bem_bemValores_anosVidaUtil: Esquema.caracter,
  depreciacao_nroLote: Esquema.inteiro,
  depreciacao_mesAno: Esquema.caracter,
  vlAtualizado: Esquema.numero,
  vlDepreciado: Esquema.numero,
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
  entidade_nomeMunicipio: Esquema.caracter,  
];

fonte = Dados.dinamico.v2.novo(esquema);

p_entidades = parametros.entidades.selecionado
p_Data_inicial = parametros.Data_inicial.valor
p_Data_final = parametros.Data_final.valor
p_organograma = parametros.organograma.selecionados
p_numero = parametros.numero.valor
p_numeroLote = parametros.numeroLote.selecionados
p_numeroPlaca = parametros.numeroPlaca.selecionados
p_grupoBem = parametros.grupoBem.selecionados
p_classificacaoBem = parametros.classificacaoBem.selecionados
p_especieBem = parametros.especieBem.selecionados
p_localizacaoFisica = parametros.localizacaoFisica.selecionados

dhInicial = Datas.dataHora(p_Data_inicial.ano, p_Data_inicial.mes, p_Data_inicial.dia, 0, 0)+0.segundos;
dhFinal = Datas.dataHora(p_Data_final.ano, p_Data_final.mes, p_Data_final.dia, 23, 59)+59.segundos;

fonteDepreciacaoBens = Dados.patrimonio.v1.depreciacaoBens;
fonteEntidades = Dados.patrimonio.v1.entidades;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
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


filtroDepreciacao = "bem.entidade.id = $p_entidades and depreciacao.dhDepreciacao >= '${dhInicial.format("yyyy-MM-dd HH:mm:ss")}' and depreciacao.dhDepreciacao <= '${dhFinal.format("yyyy-MM-dd HH:mm:ss")}'";

if (p_organograma) {
  filtroDepreciacao += " and bem.organograma.id in (${p_organograma.join(', ')})";
}
if (p_numero) {
  filtroDepreciacao += " and bem.organograma.numero like '$p_numero%'";
}
if (p_numeroLote) {
  filtroDepreciacao += " and depreciacao.nroLote in (${p_numeroLote.join(', ')})";
}
if (p_numeroPlaca) {
  filtroDepreciacao += " and bem.numeroPlaca in (${p_numeroPlaca.join(', ')})";
}
if (p_grupoBem) {
  filtroDepreciacao += " and bem.grupoBem.id in (${p_grupoBem.join(', ')})";
}
if (p_classificacaoBem) {
  filtroDepreciacao += " and bem.tipoBem.classificacao in ('${p_classificacaoBem.join("', '")}')";
}
if (p_especieBem) {
  filtroDepreciacao += " and bem.especieBem.id in (${p_especieBem.join(', ')})";
}
if (p_localizacaoFisica) {
  filtroDepreciacao += " and bem.localizacaoFisica.id in (${p_localizacaoFisica.join(', ')})";
}

imprimir "Critério: " + filtroDepreciacao

camposLocalizacaoFisica = "localizacaoFisica(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao))))))))"

camposDepreciacao = "id, vlDepreciado, vlAtualizado,  depreciacao(nroLote, mesAno), bem(id, descricao, numeroPlaca, grupoBem(id, descricao), bemValores(anosVidaUtil), ${camposLocalizacaoFisica})"

buscaDepreciacaoBens = fonteDepreciacaoBens.busca(campos: camposDepreciacao, criterio: filtroDepreciacao);

for(def item in buscaDepreciacaoBens) {
  
  
  
  registro = [  
    bem_id: item.bem.id,
    bem_numeroPlaca: item.bem.numeroPlaca,
    bem_descricao: item.bem.descricao, 
    bem_grupoBem_descricao: item.bem.grupoBem.descricao,
    bem_grupoBem_id: item.bem.grupoBem.id,
    bem_bemValores_anosVidaUtil: item.bem.bemValores.anosVidaUtil,
    depreciacao_nroLote: item.depreciacao.nroLote,
    depreciacao_mesAno: item.depreciacao.mesAno,
    vlDepreciado: item.vlDepreciado,
    vlAtualizado: item.vlAtualizado,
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
  
  imprimir registro
  
  fonte.inserirLinha(registro)
  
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




return fonte
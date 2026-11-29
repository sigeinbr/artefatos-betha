utilitariosCloud = importar('utilitarios_contabil_cloud');
siaficIdentificacao = utilitariosCloud.siaficIdentificacao();

esquema = [
  entidadeId: Esquema.caracter,
  entidade: Esquema.caracter,
  consorcioId: Esquema.caracter,
  consorcio: Esquema.caracter,
  contratoId: Esquema.caracter,
  contrato: Esquema.caracter,
  data: Esquema.caracter,
  especificacao: Esquema.caracter,
  competencia: Esquema.caracter,
  sequencial: Esquema.caracter,
  funcao: Esquema.caracter,
  subfuncao: Esquema.caracter,
  natureza: Esquema.caracter,
  recursoNumero: Esquema.caracter,
  recursoDescricao: Esquema.caracter,
  valorEmpenhado: Esquema.numero,
  valorLiquidado: Esquema.numero,
  valorPago: Esquema.numero,
  assinantes: Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ]),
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
  siaficIdentificacao: Esquema.caracter
]

Dados.compras.v1.entidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = formataCpfCnpj(itemEntidades.cnpj);
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = formataCep(itemEntidades.cep);
  entidade_telefone = formataTelefone(itemEntidades.telefone);
  entidade_email = itemEntidades?.email ?: null;
  entidade_site = itemEntidades?.site ?: null;
}

fonte = Dados.dinamico.v2.novo(esquema)

p_exercicio   = parametros.p_exercicio?.valor?:null;
pConsolidado  = parametros.pConsolidado.selecionado?.valor
pEntidade     = parametros.pEntidade.selecionados
p_dataInicial = parametros.p_dataInicial?.valor?:null;
p_dataFinal   = parametros.p_dataFinal?.valor?:null;
pContrato     = parametros.pContrato.selecionados?.valor
p_natureza    = parametros.p_natureza?.valor?:null;
p_recurso     = parametros.p_recurso?.selecionados?.valor?:null;
p_funcao      = parametros.p_funcao?.selecionados?.valor?:null;
p_subfuncao   = parametros.p_subFuncao?.selecionados?.valor?:null;
pAssinatura   = parametros.pAssinatura.selecionado

if (pConsolidado && !pEntidade) {
  pEntidade = [contextoExecucao.idEntidade]
}

assinantes = utilitariosCloud.geraAssinaturaPorConfiguracao(pAssinatura)

mapRegistro = [:]
mapAcumulador = [:]
mapaConfiguracao = [:]


p_dataInicial = p_dataInicial.format("yyyy-MM-dd");
p_dataFinal = p_dataFinal.format("yyyy-MM-dd");

criterio = "(data >= $p_dataInicial and data <= $p_dataFinal)";

if (pEntidade) {
  criterio += " and despesaConsorcio.contrato.entidade.id in (${pEntidade.join(',')})"
}

if(p_natureza){
  p_natureza = p_natureza.replace("?", "_")
  natureza = p_natureza.split(",");
  criterio += " and (";
  index = 0;
  for(item in natureza){
    if(index == 0){
      criterio += "despesaConsorcio.natureza.numero like '$item%' or despesaConsorcio.natureza.numero like '$item%'";
    }else{
      criterio +=" or despesaConsorcio.natureza.numero like '$item%' or despesaConsorcio.natureza.numero like '$item%'";
    }
    index++
  }
  criterio += ")";
}

if(p_recurso){
  p_recurso = p_recurso.toString().expressao(~/[\[\]]/).substituirPor("").replaceAll(", ",",");
  criterio += " and despesaConsorcio.recurso.id in ($p_recurso)";
}

if(p_funcao){
  p_funcao = p_funcao.toString().expressao(~/[\[\]]/).substituirPor("").replaceAll(", ",",");
  criterio += " and despesaConsorcio.funcao.id in ($p_funcao)";
}

if(p_subfuncao){
  p_subfuncao = p_subfuncao.toString().expressao(~/[\[\]]/).substituirPor("").replaceAll(", ",",");
  criterio += " and despesaConsorcio.subFuncao.id in ($p_subfuncao)"
}


fonteDespesaConsorcio = Dados.contabilidade.v1.despesaConsorcioPrestacaoContas;
camposDespesaConsorcio = "data, valorEmpenhado, valorLiquidado, valorPago, especificacao, competencia, numeroCadastro(numero), despesaConsorcio(contrato(entidade(id, nome), id, contratacaoId, numeroContratacao, anoContratacao), funcao(numero), subfuncao(numero), natureza(configuracao(id), numero), recurso(configuracao(id), numero, descricao), credor(id, nome))";

fonteDespesaConsorcio.busca(criterio: criterio, campos: camposDespesaConsorcio, ordenacao: "competencia asc").each{ item ->
  
  contrato = item.despesaConsorcio.contrato.numeroContratacao +"/"+ item.despesaConsorcio.contrato.anoContratacao
  
  if(pContrato){
    if (!pContrato.contains(contrato) && !pContrato.contains(item.despesaConsorcio.contrato.numeroContratacao.toString())) {
      return
    }
  }
  
  mascaraNatureza = getMascaras(item.despesaConsorcio.natureza.configuracao.id, "NATUREZA_DESPESA")
  mascaraRecurso = getMascaras(item.despesaConsorcio.recurso.configuracao.id, "RECURSO")
  
  keyRegistro = [
    entidadeId: item.despesaConsorcio.contrato.entidade.id,
    consorcioId: item.despesaConsorcio.credor.id,
    contratoId: item.despesaConsorcio.contrato.id,
    competencia: getCompetencia(item.competencia+1),
    competenciaSort: (item.competencia+1),
    funcao: item.despesaConsorcio.funcao.numero,
    subfuncao: item.despesaConsorcio.subfuncao.numero,
    natureza: utilitariosCloud.formatarCampo(mascaraNatureza, item.despesaConsorcio.natureza.numero),
    recursoNumero: utilitariosCloud.formatarCampo(mascaraRecurso, item.despesaConsorcio.recurso.numero)
  ]
  
  keyAcumulador = [
    entidadeId: item.despesaConsorcio.contrato.entidade.id,
    consorcioId: item.despesaConsorcio.credor.id,
    contratoId: item.despesaConsorcio.contrato.id,
    funcao: item.despesaConsorcio.funcao.numero,
    subfuncao: item.despesaConsorcio.subfuncao.numero,
    natureza: utilitariosCloud.formatarCampo(mascaraNatureza, item.despesaConsorcio.natureza.numero),
    recursoNumero: utilitariosCloud.formatarCampo(mascaraRecurso, item.despesaConsorcio.recurso.numero)
  ]
  
  if(mapRegistro[keyRegistro]){
    mapRegistro[keyRegistro] << [
      valorEmpenhado: mapAcumulador[keyAcumulador] ? item.valorEmpenhado - mapAcumulador[keyAcumulador].valorEmpenhado : item.valorEmpenhado,
      valorLiquidado: mapAcumulador[keyAcumulador] ? item.valorLiquidado - mapAcumulador[keyAcumulador].valorLiquidado : item.valorLiquidado,
      valorPago: mapAcumulador[keyAcumulador] ? item.valorPago - mapAcumulador[keyAcumulador].valorPago : item.valorPago
    ]
  }else{
    mapRegistro[keyRegistro] = [
      entidade: item.despesaConsorcio.contrato.entidade.nome,
      consorcio: item.despesaConsorcio.credor.nome,
      contrato: contrato,
      contratoSort: item.despesaConsorcio.contrato.anoContratacao + "-"+ item.despesaConsorcio.contrato.numeroContratacao,
      sequencial: item.numeroCadastro.numero,
      data: item.data.format('dd/MM/yyyy'),
      especificacao: item.especificacao,
      recursoDescricao: item.despesaConsorcio.recurso.descricao,
      valorEmpenhado: mapAcumulador[keyAcumulador] ? item.valorEmpenhado - mapAcumulador[keyAcumulador].valorEmpenhado : item.valorEmpenhado,
      valorLiquidado: mapAcumulador[keyAcumulador] ? item.valorLiquidado - mapAcumulador[keyAcumulador].valorLiquidado : item.valorLiquidado,
      valorPago: mapAcumulador[keyAcumulador] ? item.valorPago - mapAcumulador[keyAcumulador].valorPago : item.valorPago
    ]
  }
  
  //* @CON-120640: Criada regra para levar apenas o valor da própria competência (não acumulado dos meses anteriores), alterado comportamento da @CON-120003
  if(!mapAcumulador[keyAcumulador]){
    mapAcumulador[keyAcumulador] = [
      valorEmpenhado: item.valorEmpenhado,
      valorLiquidado: item.valorLiquidado,
      valorPago: item.valorPago
    ]
  }else{
    mapAcumulador[keyAcumulador] << [
      valorEmpenhado: item.valorEmpenhado,
      valorLiquidado: item.valorLiquidado,
      valorPago: item.valorPago
    ]
  }
}

mapRegistro = mapRegistro.sort { a, b -> a.key.entidadeId <=> b.key.entidadeId ?: 
  a.value.contratoSort <=> b.value.contratoSort ?: 
  a.key.consorcioId <=> b.key.consorcioId ?: 
  a.key.sequencial <=> b.key.sequencial }

mapRegistro.each{ chave, valor ->
  
  registro = [ entidadeId: chave.entidadeId,
              entidade: valor.entidade,
              consorcioId: chave.consorcioId,
              consorcio: valor.consorcio,
              contratoId: chave.contratoId,
              contrato: valor.contrato,
              contratoSort: valor.contratoSort,
              data: valor.data,
              especificacao: valor.especificacao,
              competencia: chave.competencia,
              sequencial: valor.sequencial,
              funcao: chave.funcao,
              subfuncao: chave.subfuncao,
              natureza: chave.natureza,
              recursoNumero: chave.recursoNumero,
              recursoDescricao: valor.recursoDescricao,
              valorEmpenhado: valor.valorEmpenhado,
              valorLiquidado: valor.valorLiquidado,
              valorPago: valor.valorPago,
              assinantes: assinantes,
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
              siaficIdentificacao: siaficIdentificacao ]
  
  fonte.inserirLinha(registro)
}

retornar fonte

def getMascaras(pId, pConfiguracao) {
  if (!mapaConfiguracao[pId, pConfiguracao]) {
    mapaConfiguracao[pId, pConfiguracao] = [
      mascara: utilitariosCloud.formatacaoMascara([configuracao: pConfiguracao, id: pId])
    ]
  }
  return mapaConfiguracao[pId, pConfiguracao].mascara
}

def getCompetencia(pMes) {
  data = Date.parse("yyyy-MM-dd", "2021-${pMes}-01")
  return data.nomeMes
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

def formataTelefone(pTelefone) {
  if (pTelefone) {
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    } else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
}

esquema = [
  //entidade
  entidade_id: Esquema.caracter,
  entidade_nome: Esquema.caracter,
  entidade_sigla: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_complemento: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  //Almoxarifado e valor
  descAlmoxarifado: Esquema.caracter,
  tipoMovimento: Esquema.caracter,
  dataHoraMovimento: Esquema.caracter,
  qtdMovimento: Esquema.numero,
  qtdMensal: Esquema.numero,
  vlUnitario: Esquema.numero,
  vlTotal: Esquema.numero,
  vlTotalMensal: Esquema.numero,
  //Material
  descMaterial: Esquema.caracter,
  unidMedida: Esquema.caracter,
  codigoMaterial: Esquema.caracter,
  idGrupo: Esquema.caracter,
  descGrupo: Esquema.caracter,
  idOrganograma: Esquema.caracter,
  nroOrganograma: Esquema.caracter,
  descOrganograma: Esquema.caracter,
  configOrganograma: Esquema.caracter,
  //Especificacao
  especId: Esquema.caracter,
  especDescricao: Esquema.caracter,
  especCodigo: Esquema.caracter,
  //Entrada
  nroEntrada: Esquema.caracter,
  //Saida
  nroSaida: Esquema.caracter,
  temGrupo: Esquema.caracter,
  temOrganograma: Esquema.caracter,
  agrupador1: Esquema.caracter,
  agrupador2: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

//Parâmetros
hoje = Datas.hoje()
p_almoxarifado = parametros.p_almoxarifado.selecionado.valor
p_material = parametros.p_material.selecionados.valor.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")

dataInicial = parametros.p_dataIni.valor
p_dataIni = parametros.p_dataIni.valor.formatar("yyyy-MM-dd 00:00:00")
dataFinal = parametros.p_dataFin.valor
p_dataFin = parametros.p_dataFin.valor.formatar("yyyy-MM-dd 23:59:59")
p_demonstEspecificacao = parametros.demonstEspecificacao.selecionado.valor

p_natMov = parametros.natMov.selecionados.valor.collect{"'$it'"}
p_natMov = p_natMov.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")

p_grupo = parametros.p_grupo.selecionados.valor.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")

p_organograma = parametros.p_organograma?.selecionado?.valor?:null

agrupador = parametros.agrupador?.selecionado?.valor?:nulo;

mapaItens = [:]
temGrupo = "NAO"
temOrganograma = "NAO"
nroMeses = Datas.diferencaMeses(dataInicial, dataFinal)+1
//imprimir "nroMeses -- $nroMeses"
agrupador1 = ""
agrupador2 = ""

filtroMovimentoAlmoxarifado = "almoxarifado.id = $p_almoxarifado and saida.natureza.classificacao not in ($p_natMov) and tipoMovimento = 'SAIDA' and dataHoraMovimento >= '$p_dataIni' and dataHoraMovimento <= '$p_dataFin'"

if(p_material){
  filtroMovimentoAlmoxarifado += " and material.id in ($p_material)"
}
if(p_grupo){
  temGrupo = "SIM"
  filtroMovimentoAlmoxarifado += " and material.grupo.id in ($p_grupo)"
}
if(p_organograma){
  temOrganograma = "SIM"
  filtroMovimentoAlmoxarifado += " and organograma.id = $p_organograma"
}
//imprimir filtroMovimentoAlmoxarifado

fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(campos: "entidade(id, nome, sigla, cnpj, bairro, endereco, cep, numero, complemento, telefone, fax, email, site, nomeEstado, nomeMunicipio), almoxarifado(descricao), tipoMovimento, dataHoraMovimento, quantidadeMovimento, valorUnitarioMovimento, valorTotalMovimento, organograma(id, numero, descricao, configuracao(descricao)), material(descricao, unidadeMedida(simbolo), codigoMaterial, grupo(id, descricao)), materialEspecificacao(id, descricao, codigoEspecificacao), entradaMaterial(numeroEntrada), saidaMaterial(numeroSaida)", criterio: filtroMovimentoAlmoxarifado)

percorrer (dadosMovimentoAlmoxarifado) { mov ->
  
  entidade_id = mov.entidade.id
  entidade_nome = mov.entidade.nome
  entidade_sigla = mov.entidade?.sigla?:""
  entidade_cnpj = mov.entidade?.cnpj?:""
  entidade_bairro = mov.entidade?.bairro?:""
  entidade_endereco = mov.entidade?.endereco?:""
  entidade_cep = mov.entidade?.cep?:""
  entidade_numero = mov.entidade?.numero?:""
  entidade_complemento = mov.entidade?.complemento?:""
  entidade_telefone = mov.entidade?.telefone?:""
  entidade_email = mov.entidade?.email?:""
  entidade_site = mov.entidade?.site?:nulo
  entidade_nomeEstado = mov.entidade?.nomeEstado?:""
  entidade_nomeMunicipio = mov.entidade?.nomeMunicipio?:""
  
  descAlmoxarifado = mov.almoxarifado.descricao
  tipoMovimento = mov.tipoMovimento
  dataHoraMovimento = mov.dataHoraMovimento
  
  if(agrupador){
    if(agrupador == "NAO"){
      agrupador1 = ""
      agrupador2 = ""
    }else if (agrupador == "GRUPO"){
      temGrupo = "SIM"
      agrupador1 = mov.material.grupo.descricao
      agrupador2 = ""
    }else if (agrupador == "ORGANOGRAMA"){
      temOrganograma = "SIM"
      agrupador1 = mov.organograma.descricao
      agrupador2 = ""
    }else if (agrupador == "AMBOS"){
      temGrupo = "SIM"
      temOrganograma = "SIM"
      agrupador1 = mov.organograma.descricao
      agrupador2 = mov.material.grupo.descricao
    }
  }
  /*imprimir temGrupo
  imprimir temOrganograma
  imprimir agrupador1
  imprimir agrupador2*/
  
  chave = [mov.materialEspecificacao.id]
  
  if(mapaItens[chave]){
    mapaItens[chave].qtdMovimento += mov.quantidadeMovimento
    mapaItens[chave].vlUnitario += mov.valorUnitarioMovimento
    mapaItens[chave].vlTotal += mov.valorTotalMovimento
  } else {
    mapaItens[chave] = [
      descMaterial: mov.material.descricao,
      codigoMaterial: mov.material.codigoMaterial,
      especId: mov.materialEspecificacao.id,
      especCodigo: mov.materialEspecificacao.codigoEspecificacao,
      especDescricao: mov.materialEspecificacao.descricao,
      unidMedida: mov.material.unidadeMedida.simbolo,
      qtdMovimento: mov.quantidadeMovimento,
      vlUnitario: mov.valorUnitarioMovimento,
      vlTotal: mov.valorTotalMovimento,
      idGrupo: mov.material.grupo.id,
      descGrupo: mov.material.grupo.descricao,
      idOrganograma: mov.organograma.id,
      nroOrganograma: mov.organograma.numero,
      descOrganograma: mov.organograma.descricao,
      configOrganograma: mov.organograma.configuracao.descricao,
      agrupador1: agrupador1,
      agrupador2: agrupador2
    ]
  }
}
  //imprimir mapaItens[chave]
  
mapaItens.each { k,v ->
  //imprimir "$k -> $v" 
  registro = [
    entidade_id: entidade_id,
    entidade_nome: entidade_nome,
    entidade_sigla: entidade_sigla,
    entidade_cnpj: entidade_cnpj,
    entidade_bairro: entidade_bairro,
    entidade_endereco: entidade_endereco,
    entidade_cep: entidade_cep,
    entidade_numero: entidade_numero,
    entidade_complemento: entidade_complemento,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio,
    
    descAlmoxarifado: descAlmoxarifado,
    tipoMovimento: tipoMovimento,
    dataHoraMovimento: dataHoraMovimento,
    //Almoxarifado e valor
    qtdMovimento: v.qtdMovimento,
    qtdMensal: v.qtdMovimento/nroMeses,
    vlUnitario: v.vlUnitario,
    vlTotal: v.vlTotal,
    vlTotalMensal: v.vlTotal/nroMeses,
    //Material
    descMaterial: v.descMaterial,
    unidMedida: v.unidMedida,
    codigoMaterial: v.codigoMaterial,
    idGrupo: v.idGrupo,
    descGrupo: v.descGrupo,
    idOrganograma: v.idOrganograma,
    nroOrganograma: v.nroOrganograma,
    descOrganograma: v.descOrganograma,
    configOrganograma: v.configOrganograma,
    //Especificacao
    especId: v.especId,
    especDescricao: v.especDescricao,
    especCodigo: v.especCodigo,
    //Entrada
    nroEntrada: "",
    //Saida
    nroSaida: "",
    temGrupo: temGrupo,
    temOrganograma: temOrganograma,
    agrupador1: v.agrupador1,
    agrupador2: v.agrupador2
  ]
  //imprimir registro
  fonte.inserirLinha(registro)
}

retornar fonte
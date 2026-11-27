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
  
  codigoMaterial: Esquema.inteiro,
  descricao: Esquema.caracter,
  dataUltimaMovimentacao: Esquema.caracter,
  valorUltimaMovimentacao: Esquema.numero,
  quantidade: Esquema.inteiro,
  especificacoes: Esquema.objeto([
    especificacao: Esquema.caracter
  ]),
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteEntidades = Dados.almoxarifado.v1.entidades;
fonteMovimento = Dados.almoxarifado.v1.movimentoAlmoxarifado;
fonteMateriais = Dados.almoxarifado.v1.materiais;
fonteEspecificacoes = Dados.almoxarifado.v1.materiais.especificacoes;

pAlmoxarifado = parametros.pAlmoxarifado.selecionados
pDataInicial = parametros.pDataInicial.valor + 1.dias()
pDataFinal = parametros.pDataFinal.valor.format("yyyy-MM-dd'T'23:59:59")
pMaterial  = parametros.pMaterial.selecionados
pConsiderar = parametros?.pConsiderar?.selecionado?.toString()?: "ESTOQUE"
pEspecificacao = parametros?.pEspecificacao?.selecionado?.toString()?: "NAO"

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

mapaMaterial = [:]

criterioMovimento = "almoxarifado.id in (${pAlmoxarifado.join(', ')}) and dataHoraMovimento <= $pDataFinal"
if(pMaterial){
  criterioMovimento += " and material.id in (${pMaterial.join(', ')})"
}        

imprimir "Criterio: " + criterioMovimento

fonteMovimento.busca(campos: "quantidadeMovimento, dataHoraMovimento, valorTotalMovimento, material(codigoMaterial, descricaoCompleta)", ordenacao: "dataHoraMovimento asc", criterio: criterioMovimento).each{ itemMovimento ->
  
  codigo = itemMovimento.material.codigoMaterial
  
  registro = [
    codigoMaterial: codigo,
    descricao: itemMovimento.material.descricaoCompleta,
    especificacoes: [],
    dataUltimaMovimentacao: itemMovimento.dataHoraMovimento.format("dd/MM/yyyy"),
    valorUltimaMovimentacao: itemMovimento.valorTotalMovimento,
    quantidade: itemMovimento.quantidadeMovimento,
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
  
  if(!(itemMovimento.dataHoraMovimento > pDataInicial)){
    
    tipoMovimento = itemMovimento.tipoMovimento
    
    if(!mapaMaterial[codigo]){  
      mapaMaterial[codigo] = registro
    }else{
      mapaMaterial[codigo]["dataUltimaMovimentacao"] = itemMovimento.dataHoraMovimento.format("dd/MM/yyyy")
      mapaMaterial[codigo]["valorUltimaMovimentacao"] = itemMovimento.valorTotalMovimento
      
      if(tipoMovimento == "ENTRADA"){
        mapaMaterial[codigo]["quantidade"] += itemMovimento.quantidadeMovimento
      }else{
        mapaMaterial[codigo]["quantidade"] -= itemMovimento.quantidadeMovimento        
      }
    }
  }else{
    mapaMaterial.remove(codigo)
  }
  
}

if(pConsiderar == "ESTOQUE"){
  mapaMaterial = mapaMaterial.findAll{ it.value.quantidade > 0}
}else if(pConsiderar == "TODOS" && !pMaterial){
  
  mapaMaterial.keySet().collate(100).each{ listCodigo ->
    fonteMateriais.busca(campos: "codigoMaterial, descricaoCompleta", criterio: "codigoMaterial not in (${listCodigo.join(', ')})").each{ itemMateriais ->
      mapaMaterial[itemMateriais.codigoMaterial] = [
        codigoMaterial: itemMateriais.codigoMaterial,
        descricao: itemMateriais.descricaoCompleta,
        especificacoes: [],
        dataUltimaMovimentacao: "",
        valorUltimaMovimentacao: null,
        quantidade: 0,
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
}

if(pEspecificacao == "SIM"){
  mapaMaterial.keySet().collate(100).each{ listCodigo ->
    fonteEspecificacoes.busca(criterio: "material.codigoMaterial in (${listCodigo.join(', ')})",campos: "descricaoCompleta, codigoEspecificacao, material(codigoMaterial)", ordenacao: "codigoEspecificacao asc").each{ itemEspecificacoes ->

      codigoMaterial = itemEspecificacoes.material.codigoMaterial
      especificacao = itemEspecificacoes.codigoEspecificacao + " - " + itemEspecificacoes.descricaoCompleta
      mapaMaterial[codigoMaterial]["especificacoes"] << [especificacao: especificacao]
    }
  }
}

mapaMaterial.each{ chave, valor ->
  fonte.inserirLinha(valor)
}



retornar fonte
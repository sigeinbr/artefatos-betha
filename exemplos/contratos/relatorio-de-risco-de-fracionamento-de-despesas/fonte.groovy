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
  
  sequencial: Esquema.caracter,
  dataContratacao: Esquema.caracter,
  dataContratacaoSort: Esquema.data,
  numeroContrato: Esquema.caracter,
  fornecedor: Esquema.caracter,
  objetoContratacao: Esquema.caracter,
  valorContratacao: Esquema.numero,
  valorTotalContratacoes: Esquema.numero,
  
  tipoObjeto: Esquema.caracter,
  objeto: Esquema.caracter,
  valor: Esquema.numero,
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidades = Dados.contratos.v1.entidades;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = formataCpfCnpj(itemEntidades.cnpj, true);  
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

pEntidade = parametros.pEntidade.selecionado.valor
pDataInicial = parametros.pDataInicial?.valor?.format("yyyy-MM-dd")
pDataFinal = parametros.pDataFinal?.valor?.format("yyyy-MM-dd")
pObjeto = parametros.pObjeto.selecionado?.valor?:null
pTipoObjeto = parametros.pTipoObjeto.selecionado?.valor?:null
pAgrupar = parametros.pAgrupar.selecionado?.valor?:null
pExibir = parametros.pExibir.selecionado?.valor?:null

fonteContratacoes = Dados.contratos.v1.contratacoes;
fonteItens = Dados.contratos.v1.contratacoes.itens;

filtroContratacoes = "entidade.id = $pEntidade and tipoInstrumento.classificacao = 'SEM_TERMO'" //and id = 8116689

if(pDataInicial){
  filtroContratacoes += " and dataAssinatura >= $pDataInicial"
}

if(pDataFinal){
  filtroContratacoes += " and dataAssinatura <= $pDataFinal"
}

if(pTipoObjeto){
  filtroContratacoes += " and tipoObjeto.id = $pTipoObjeto"
}

mapContratacoes = [:]
mapObjetos = [:]
mapTotalizador = [:]
//valorTotalContratacoes = 0

dadosContratacoes = fonteContratacoes.busca(criterio: filtroContratacoes, campos: "id, sequencial, numeroTermo, ano, dataAssinatura, fornecedor(pessoa(nome, cpfCnpj)), objetoContratacao, valorOriginal, valorAditivos, tipoObjeto(descricao)").each{ itemContratacoes ->
  
  //imprimir 'itemContratacoes: ' + itemContratacoes
  
  chave = itemContratacoes.id
  
  //valorTotalContratacoes += itemContratacoes.valorOriginal + itemContratacoes.valorAditivos
  
  mapContratacoes[chave] = [
    sequencial: itemContratacoes.sequencial,
    dataContratacao: itemContratacoes.dataAssinatura.ano != 1800 ? itemContratacoes.dataAssinatura.format("dd/MM/yyyy") : "",
    dataContratacaoSort: itemContratacoes.dataAssinatura,
    numeroContrato: itemContratacoes.numeroTermo ? itemContratacoes.numeroTermo + "/" + itemContratacoes.ano : "",
    fornecedor: itemContratacoes.fornecedor.pessoa.nome,// + " (" + formataCpfCnpj(itemContratacoes.fornecedor.pessoa.cpfCnpj) + ")",
    objetoContratacao: itemContratacoes.objetoContratacao.length() > 160 ? itemContratacoes.objetoContratacao.take(160) + "..." : itemContratacoes.objetoContratacao,
    valorContratacao: itemContratacoes.valorOriginal + itemContratacoes.valorAditivos,
    tipoObjeto: itemContratacoes.tipoObjeto.descricao,
  ]
  
}

mapContratacoes.keySet().collate(200).each{ idContratacao ->
  
  filtroItens = "contratacao.id in (${idContratacao.join(', ')})"
  
  if(pObjeto){
    filtroItens += " and objetoLicitacao.id = $pObjeto"
  }
  
  dadosItens = fonteItens.busca(criterio: filtroItens,campos: "contratacao(id, tipoObjeto(id, descricao), valorOriginal, valorAditivos), objetoLicitacao(descricao, id), valorTotal").each{ itemItens ->
    
    //imprimir itemItens
    
    chaveObj = [
      objeto: pExibir.equals("OBJETO") ? itemItens.objetoLicitacao.id : itemItens.contratacao.tipoObjeto.id,
      contratacao: itemItens.contratacao.id
    ]
    
    chave = itemItens.contratacao.id
    
    mapTotalizador[chave] = itemItens.contratacao.valorOriginal + itemItens.contratacao.valorAditivos
    
    if(!mapObjetos[chaveObj]){
      mapObjetos[chaveObj] = [
        sequencial: mapContratacoes[chave].sequencial,

        
        dataContratacao: mapContratacoes[chave].dataContratacao,
        dataContratacaoSort: mapContratacoes[chave].dataContratacaoSort,
        numeroContrato: mapContratacoes[chave].numeroContrato,
        fornecedor: mapContratacoes[chave].fornecedor,
        objetoContratacao: mapContratacoes[chave].objetoContratacao,
        valorContratacao: mapContratacoes[chave].valorContratacao,
        
        tipoObjeto: mapContratacoes[chave].tipoObjeto,
        objeto: itemItens.objetoLicitacao.id != 0 ? itemItens.objetoLicitacao.descricao : "Não informado",
        valor: itemItens.objetoLicitacao.id != 0 ? itemItens.valorTotal : 0.00,
        valorTotalContratacoes: 0.00,
        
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
    }else{
      mapObjetos[chaveObj]['valor'] += itemItens.objetoLicitacao.id != 0 ? itemItens.valorTotal : 0.00
    }
  }
}

//imprimir 'mapObjetos: ' + mapObjetos

if(pAgrupar && pAgrupar.equals("S")){
  
  if(pExibir.equals("OBJETO")){
  mapObjetos = mapObjetos.sort{a, b -> a.value.get('objeto') <=> b.value.get('objeto') ?: a.value.get('dataContratacaoSort') <=> b.value.get('dataContratacaoSort') ?: a.value.get('objetoContratacao') <=> b.value.get('objetoContratacao') ?: a.value.get('numeroContrato') <=> b.value.get('numeroContrato')}
  }else{
    mapObjetos = mapObjetos.sort{a, b -> a.value.get('tipoObjeto') <=> b.value.get('tipoObjeto') ?: a.value.get('dataContratacaoSort') <=> b.value.get('dataContratacaoSort') ?: a.value.get('objetoContratacao') <=> b.value.get('objetoContratacao') ?: a.value.get('numeroContrato') <=> b.value.get('numeroContrato')}
  }
    
}else{
  mapObjetos = mapObjetos.sort{a, b -> a.value.get('dataContratacaoSort') <=> b.value.get('dataContratacaoSort')?:a.value.get('objetoContratacao') <=> b.value.get('objetoContratacao') ?: a.value.get('numeroContrato') <=> b.value.get('numeroContrato')}
}

//FUNÇÕES RESERVADAS
def formataCpfCnpj(pCpfCnpj, ehEntidade=false){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      if(ehEntidade){
        return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
      } else {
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
  if (pCep) {
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formatarTelefone(pTelefone){
  if (pTelefone) {
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    }
    else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
}


mapObjetos.each{chave, valor ->
  
  valorTotalContratacoes = mapTotalizador.values().sum()
  valor.valorTotalContratacoes = valorTotalContratacoes
  imprimir 'valor: ' + valor
  fonte.inserirLinha(valor)
}


retornar fonte
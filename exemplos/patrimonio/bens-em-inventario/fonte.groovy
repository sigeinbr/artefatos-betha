esquema = [
  idInventario: Esquema.inteiro, 
  nroInventario: Esquema.inteiro,
  dataAbertura: Esquema.caracter,
  situacao: Esquema.caracter,
  agrupador: Esquema.caracter,
  
  idBem: Esquema.inteiro, 
  bem: Esquema.caracter,
  nroRegistro: Esquema.inteiro, 
  nroPlaca: Esquema.caracter, 
  organogramaId: Esquema.inteiro, 
  organogramaDescricao: Esquema.caracter,
  organogramaNumero: Esquema.caracter,
  responsavelId: Esquema.inteiro, 
  responsavelDescricao: Esquema.caracter,
  localizacaoId: Esquema.inteiro, 
  localizacaoDescricao: Esquema.caracter,
  estadoConservacao: Esquema.caracter,
  IdTipoConferencia: Esquema.inteiro,
  tipoConferencia: Esquema.caracter,
  grupoBem: Esquema.caracter,
  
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
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteInventariosBens = Dados.patrimonio.v1.inventariosBens;
fonteEntidades = Dados.patrimonio.v1.entidades;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "nome, endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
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


pEntidade = parametros.pEntidade.selecionado
pDataInicial = parametros.pDataInicial?.valor?.format("yyyy-MM-dd'T'00:00:00")
pDataFinal = parametros.pDataFinal?.valor?.format("yyyy-MM-dd'T'23:59:59")
pInventario = parametros.pInventario.selecionados
pTipoConferencia = parametros.pTipoConferencia.selecionados
pPlaca = parametros.pPlaca.selecionados
pResponsavel = parametros.pResponsavel.selecionados
pLocalizacao = parametros.pLocalizacao.selecionados
pOrganograma = parametros.pOrganograma.selecionados
pSituacao = parametros.pSituacao.selecionados
pSituacaoBem = parametros.pSituacaoBem?.selecionados?.valor
pGrupo = parametros.pGrupo.selecionados
pAgrupar = parametros.pAgrupar?.selecionado?.valor

filtroInventario = "entidade.id = $pEntidade and inventario.dhAbertura >= $pDataInicial and inventario.dhAbertura <= $pDataFinal"

if(pInventario){
  filtroInventario += " and inventario.numero in (${pInventario.join(', ')})"
}

if(pTipoConferencia){
  filtroInventario += " and inventarioBem.tipoconferencia.id in (${pTipoConferencia.join(', ')})"
}

if(pPlaca){
  filtroInventario += " and bem.numeroPlaca in (${pPlaca.join(', ')})"
}

if(pGrupo){
  filtroInventario += " and bem.grupoBem.id in (${pGrupo.join(', ')})"
}

if(pSituacao){
  filtroInventario += " and inventario.situacao in ('${pSituacao.join("', '")}')"
}

if(pResponsavel){
  filtroInventario += " and bem.responsavel.id in (${pResponsavel.join(', ')})"
}

if(pLocalizacao){
  filtroInventario += " and bem.localizacaoFisica.id in (${pLocalizacao.join(', ')})"
}

if(pOrganograma){
  filtroInventario += " and bem.organograma.id in (${pOrganograma.join(', ')})"
}


imprimir pSituacaoBem
//suspender 'teste'

if(pSituacaoBem){
  
  percorrer(pSituacaoBem){ item ->
    
    if(indice == 0){
      filtroInventario += " and ("
    }else{
      filtroInventario += " or "
    }
    
    if(item.equals('LOC')){
      filtroInventario += "inventarioBem.localizacao is not null"
    }else if(item.equals('ORG')){
      filtroInventario += "inventarioBem.organograma is not null"
    }else if(item.equals('RESP')){
      filtroInventario += "inventarioBem.responsavel is not null"
    }else{
      filtroInventario += "(inventarioBem.localizacao is null and inventarioBem.organograma is null and inventarioBem.responsavel is null)"
    } 
    
  }
  filtroInventario += ")"
}

ordenacaoInventario = "inventario.id asc, inventarioBem.tipoconferencia.descricao asc, bem.id asc"

mapInventario = [:]

dadosInventariosBens = fonteInventariosBens.busca(ordenacao: ordenacaoInventario, criterio: filtroInventario, campos: "id, inventario(id, nroInventario, situacao, dhAbertura, comissao(ato(numeroAto, tipoAto(descricao)))), organograma(id, numero, descricao), estadoConservacao(descricao), tipoConferencia(id, descricao, classificacao), bem(id, numeroRegistro, descricao, numeroPlaca, localizacaoFisica(id, descricao), grupoBem(descricao), responsavel(id, pessoa(id, nome)), organograma(id, numero, descricao)), localizacaoFisica(id, descricao), responsavel(id, pessoa(id, nome))").each{ itemInventariosBens ->
  
  //imprimir itemInventariosBens
  
  chave = itemInventariosBens.id
    
    mapInventario[chave] = [
      agrupador: getAgrupador(itemInventariosBens),
      idInventario: itemInventariosBens.inventario.id,
      nroInventario: itemInventariosBens.inventario.nroInventario,
      dataAbertura: itemInventariosBens.inventario.dhAbertura.format("dd/MM/yyyy"),
      situacao: getSituacao(itemInventariosBens.inventario.situacao),
      
      idBem: itemInventariosBens.bem.id,
      bem: itemInventariosBens.bem.descricao,
      nroRegistro: itemInventariosBens.bem.numeroRegistro,
      nroPlaca: itemInventariosBens.bem.numeroPlaca,
      organogramaId: itemInventariosBens.organograma.id,
      organogramaDescricao: itemInventariosBens.bem.organograma.descricao, 
      organogramaNumero: itemInventariosBens.bem.organograma.numero,
      responsavelId: itemInventariosBens.bem.responsavel.id,
      responsavelDescricao: itemInventariosBens.bem.responsavel.pessoa.nome,
      localizacaoId: itemInventariosBens.bem.localizacaoFisica.id,
      localizacaoDescricao: itemInventariosBens.bem.localizacaoFisica.descricao,
      estadoConservacao: itemInventariosBens.estadoConservacao.descricao,
      IdTipoConferencia: itemInventariosBens.tipoConferencia.id,
      tipoConferencia: itemInventariosBens.tipoConferencia.descricao ?: 'Sem conferência',
      grupoBem: itemInventariosBens.bem.grupoBem.descricao,
      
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

mapInventario = mapInventario.sort{a, b -> a.value.get('nroInventario') <=> b.value.get('nroInventario') ?: a.value.get('agrupador') <=> b.value.get('agrupador') ?: a.value.get('nroPlaca') <=> b.value.get('nroPlaca')}

mapInventario.each{ chave, valor ->
  fonte.inserirLinha(valor)
}


//FUNÇÕES RESERVADAS
def getAgrupador(obj){
  agrupador = obj.tipoConferencia.descricao ?: 'Sem conferência'
  
  if(pAgrupar){
    if(pAgrupar.equals("LOCALIZACAO")){
      agrupador = obj.bem.localizacaoFisica.descricao ?: 'Sem localização definida'
    }else if(pAgrupar.equals("GRUPO")){
      agrupador = obj.bem.grupoBem.descricao
    }else if(pAgrupar.equals("RESPONSAVEL")){
      agrupador = obj.bem.responsavel.pessoa.nome
    }else{
      agrupador = obj.bem.organograma.numero + ' - ' + obj.bem.organograma.descricao
    }
    
  }
  retornar agrupador
}

def getSituacao(sit){
  situacao = ''
  if(sit.equals('ABERTO')){
    situacao = 'Aberto'
  }else if(sit.equals('EM_CONFERENCIA')){
    situacao = 'Em conferência'
  }else{
    situacao = 'Encerrado'
  }
  retornar situacao
}

def formataCpfCnpj(pCpfCnpj){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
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

retornar fonte
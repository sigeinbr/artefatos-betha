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
  grupoId: Esquema.inteiro,
  grupo: Esquema.caracter,
  classeId: Esquema.inteiro,
  classe: Esquema.caracter,
  codigo: Esquema.inteiro,
  descricao: Esquema.caracter,
  unidade: Esquema.caracter,
  estocavel: Esquema.caracter,
  tipo: Esquema.caracter,
  assinantes: Esquema.objeto([
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    funcao: Esquema.caracter
  ]),
  especificacoes: Esquema.objeto([
    descricao: Esquema.caracter
  ])
  
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteClasses = Dados.compras.v1.classes;
fonteMateriais = Dados.compras.v1.materiais;
fonteEspecificacoes = Dados.compras.v1.materiais.especificacoes;
fonteEntidades = Dados.compras.v1.entidades;
fonteGruposAssinantes = Dados.contratos.v1.gruposAssinantes;

//parametros
pGrupo = parametros.pGrupo.selecionados
pClasse = parametros.pClasse.selecionados
pListarMateriais = parametros?.pListarMateriais?.selecionado?.toString()?: "SIM"
pDataInicial = parametros?.pDataInicial?.valor?.format("yyyy-MM-dd'T'00:00:00")
pDataFinal = parametros?.pDataFinal?.valor?.format("yyyy-MM-dd'T'23:59:59")
pSituacao = parametros?.pSituacao?.selecionado?.toString()
pAssinantes = parametros.pAssinantes.selecionado
pEspecificacao = parametros?.pEspecificacao?.selecionado?.toString()?: "NAO"


assinantes = []
if(pAssinantes){
  assinantes.clear()
  fonteGruposAssinantes.busca(criterio:"grupoAssinatura.id = $pAssinantes", ordenacao:"ordem asc", campos: "ordem, grupoAssinatura(nome), responsavel(pessoa(nome), funcao)").each{ itemAssinantes ->
    assinantes << [
      nome: itemAssinantes.responsavel.pessoa.nome.toUpperCase(),
      cpfCnpj: itemAssinantes.responsavel.pessoa.cpfCnpj,
      funcao: itemAssinantes.responsavel.funcao
    ]
  }
}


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

if(pListarMateriais == "NAO"){
  
  criterio = ""
  
  if(pGrupo){
    criterio += "grupo.id in (${pGrupo.join(', ')})"
  }
  if(pClasse){
    verificaCriterio()
    criterio += "id in (${pClasse.join(', ')})"
  }
  
  dadosClasses = fonteClasses.busca(criterio: criterio, campos: "id, descricao, grupos(id, descricao)", ordenacao: "grupo.id asc, id asc").each{ itemClasses ->
    //imprimir itemClasses
    registro = [
      grupoId: itemClasses.grupos.id,
      grupo: itemClasses.grupos.descricao,
      classeId: itemClasses.id,
      classe: itemClasses.descricao,      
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
      assinantes: assinantes
    ]
    fonte.inserirLinha(registro)
  }
  
  
  
  
  
}else{
  criterio = ""
  
  if(pGrupo){
    criterio += "grupo.id in (${pGrupo.join(', ')})"
  }
  if(pClasse){
    verificaCriterio()
    criterio += "classe.id in (${pClasse.join(', ')})"
  }
  if(pDataInicial){
    verificaCriterio()
    criterio += "dataCriacao >= '${pDataInicial}'"
  }
  if(pDataFinal){
    verificaCriterio()
    criterio += "dataCriacao <= '${pDataFinal}'"
  }
  especificacoes = []
  mapaMateriais = [:]
  fonteMateriais.busca(criterio: criterio, campos: "id, ativo, dataCriacao, codigoMaterial, descricao, unidadeMedida(nome), estocavel, tipoMaterial, grupo(id, descricao), classe(id, descricao)", ordenacao: "grupo.id asc, classe.id asc, codigoMaterial asc").each{ itemMateriais ->
    
    
    ativo = itemMateriais.ativo
    
    if(pSituacao){   
      if(pSituacao == "ATIVOS"){
        if(!ativo){
          return
        }
      }else{
        if(ativo){
          return
        }
      }
    }
    
    registro = [
      grupoId: itemMateriais.grupo.id,
      grupo: itemMateriais.grupo.descricao,
      classeId: itemMateriais.classe.id,
      classe: itemMateriais.classe.descricao,
      codigo: itemMateriais.codigoMaterial,
      descricao: itemMateriais.descricao,
      unidade: itemMateriais.unidadeMedida.nome,
      estocavel: itemMateriais.estocavel? "Sim":"Não",
      tipo: getTipo(itemMateriais.tipoMaterial),      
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
      assinantes: assinantes,
      especificacoes: []
    ]
    if(pEspecificacao == "NAO"){
      fonte.inserirLinha(registro)
    }else{
      mapaMateriais[itemMateriais.id] = registro
    }
  }
}


if(pEspecificacao == "SIM"){
  mapaMateriais.keySet().collate(300).each{  listaId ->
    fonteEspecificacoes.busca(criterio: "material.id in (${listaId.join(', ')})", campos: "material(id), codigoEspecificacao, descricaoCompleta", ordenacao: "codigoEspecificacao asc").each{ itemEspecificacoes ->
      chave = itemEspecificacoes.material.id
      especificacao = itemEspecificacoes.codigoEspecificacao + " - " + itemEspecificacoes.descricaoCompleta
      mapaMateriais[chave]["especificacoes"] << [descricao: especificacao]
    }
  }
  mapaMateriais.each{chave, valor -> 
    fonte.inserirLinha(valor)
  }
}

retornar fonte

def getTipo(tipo){  
  switch(tipo){
    case "MATERIAL":
    return "Material";
    break;
    case "PERMANENTE":
    return "Bem Permanente";
    break;
    case "SERVICO":
    return "Serviço";
    break;
    default: return "";
    break;    
  }  
}

def verificaCriterio(){
  if(!!criterio){
    criterio += " and "
  }
  return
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

utilitarios = Scripts.utilitarios_compras_cloud.importar();

// Gera a definição da fonte de dados dinâmica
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
  
  entidade: Esquema.caracter,
  dataCadastro: Esquema.caracter,
  situacao: Esquema.caracter,
  numero: Esquema.caracter,
  idDfd: Esquema.inteiro,
  organograma: Esquema.caracter,
  responsavelNome: Esquema.caracter,
  responsavelCpf: Esquema.caracter,
  responsavelCargo: Esquema.caracter,
  entidadeGestora: Esquema.caracter,
  objeto: Esquema.caracter,
  justificativa: Esquema.caracter,
  dataContratacao: Esquema.caracter,
  codigoContratacao: Esquema.caracter,
  nomeContratacaoFutura: Esquema.caracter,
  
  itens: Esquema.objeto([
    numero: Esquema.inteiro,
    descricao: Esquema.caracter,
    especificacao: Esquema.caracter,
    unidade: Esquema.caracter,
    quantidade: Esquema.numero,
    valorUnitario: Esquema.numero,
    valorTotal: Esquema.numero,
    valorOrcamentario: Esquema.numero,
  ]),
  
  listaAssinaturas: Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
  ]),
]

//FONTES DE DADOS
fonte = Dados.dinamico.v2.novo(esquema);
fonteEntidades = Dados.compras.v1.entidades;
fonteDocumentoFormalizacaoDemanda = Dados.compras.v1.documentoFormalizacaoDemanda;
fonteItens = Dados.compras.v1.documentoFormalizacaoDemanda.itens;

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

//PARÂMETROS E CRITÉRIOS
pEntidade = parametros.pEntidade.selecionado?.valor?:""
pDFD = parametros.pDFD.selecionado?.valor?:""
p_assinatura = parametros.pAssinantes.selecionado?.valor
idDFD = parametros.id.selecionados.valor
pObjeto = parametros.pObjeto?.valor?:""
pOrganograma = parametros.pOrganograma?.selecionado?.valor?:""

ehAmbiente = true
def listaAssinaturas = [] 

if(Integer.valueOf(idDFD[0]) == 0){
  ehAmbiente = false 
}

criterioRegex = ['DFD']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinatura,
                                             ehAmbiente, 
                                             criterioRegex,
                                             debug = true)  

criterioDfd = ""

if(!ehAmbiente){
  if(!pEntidade && !pDFD && !pOrganograma && !pObjeto){
    suspender "Deve ser informado Entidade ou DFD desejado para emissão!"
  }else{
    if(pDFD){
      imprimir "tem dfd informado"
      if(criterioDfd == ""){
        criterioDfd = "id = $pDFD"
      }else{
        criterioDfd += " and id = $pDFD"
      }
    }
    
    if(pEntidade){
      imprimir "tem entidade"
      if(criterioDfd == ""){
        criterioDfd = "entidadeGestora.id = $pEntidade"
      }else{
        criterioDfd += " and entidadeGestora.id = $pEntidade"
      }
    }
    
    if(pOrganograma){
      imprimir "tem organograma"
      if(criterioDfd == ""){
        criterioDfd = "organograma.id = $pOrganograma"
      }else{
        criterioDfd += " and organograma.id = $pOrganograma"
      }
    }
    
    if(pObjeto){
      if(criterioDfd == ""){
        criterioDfd = "descricaoObjeto = '$pObjeto'"
      }else{
        criterioDfd += " and descricaoObjeto = '$pObjeto'"
      }
    }
  }
}else{
  criterioDfd = "id in (${idDFD.join(', ')})"
}

imprimir criterioDfd
//CONSULTAFONTE

mapDfd = [:]

dadosDocumentoFormalizacaoDemanda = fonteDocumentoFormalizacaoDemanda.busca(criterio: criterioDfd, campos: "entidade(nome), data, situacao, id, numeroDocumento, organograma(numero, descricao, configuracao(mascara)), responsavel(pessoa(nome, cpfCnpj), cargo(nome), funcao), entidadeGestora(nome, cnpj), descricaoObjeto, justificativaContratacao, dataContratacao, codigoContratacaoFutura, nomeContratacaoFutura, id, parametroExercicio(exercicio)").each{ itemDocumentoFormalizacaoDemanda ->
  
  chave = itemDocumentoFormalizacaoDemanda.id
  
  mapDfd[chave] = [
    entidade: itemDocumentoFormalizacaoDemanda.entidade.nome,
    dataCadastro: itemDocumentoFormalizacaoDemanda.data.format("dd/MM/yyyy"),
    situacao: itemDocumentoFormalizacaoDemanda.$situacao.descricao,
    numeroDfd: itemDocumentoFormalizacaoDemanda.numeroDocumento,
    idDfd: itemDocumentoFormalizacaoDemanda.id,
    anoDfd: itemDocumentoFormalizacaoDemanda.parametroExercicio.exercicio,
    numero: itemDocumentoFormalizacaoDemanda.numeroDocumento + "/" + itemDocumentoFormalizacaoDemanda.parametroExercicio.exercicio,
    organograma: getOrganograma(itemDocumentoFormalizacaoDemanda.organograma.numero, itemDocumentoFormalizacaoDemanda.organograma.configuracao.mascara) + ' - ' + itemDocumentoFormalizacaoDemanda.organograma.descricao,
    responsavelNome: itemDocumentoFormalizacaoDemanda.responsavel.pessoa.nome,
    responsavelCpf: formataCpfCnpj(itemDocumentoFormalizacaoDemanda.responsavel.pessoa.cpfCnpj),
    responsavelCargo: itemDocumentoFormalizacaoDemanda.responsavel.cargo.nome,
    entidadeGestora: itemDocumentoFormalizacaoDemanda.entidadeGestora.nome + " (" + formataCpfCnpj(itemDocumentoFormalizacaoDemanda.entidadeGestora.cnpj) + ")",
    objeto: itemDocumentoFormalizacaoDemanda.descricaoObjeto,
    justificativa: itemDocumentoFormalizacaoDemanda.justificativaContratacao,
    dataContratacao: itemDocumentoFormalizacaoDemanda.dataContratacao.ano != 1800 ? itemDocumentoFormalizacaoDemanda.dataContratacao.format("dd/MM/yyyy") : "",
    codigoContratacao: itemDocumentoFormalizacaoDemanda.codigoContratacaoFutura,
    nomeContratacaoFutura: itemDocumentoFormalizacaoDemanda.nomeContratacaoFutura,
    itens: [],
    
    listaAssinaturas: listaAssinaturas,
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

mapDfd.keySet().collate(100).each{ idDfd ->
  
  filtroItens = "dfd.id in (${idDfd.join(', ')})"
  
  dadosItens = fonteItens.busca(criterio: filtroItens,campos: "documentoFormalizacaoDemanda(id), numeroItem, materialEspecificacao(descricao, material(descricao, codigoMaterial), unidadeMedida(simbolo)), quantidade, valorUnitario, valorTotal, valorOrcamentario").each{ itemItens ->
    
    chave = itemItens.documentoFormalizacaoDemanda.id
    
    mapDfd[chave]['itens'] << [
      numero: itemItens.numeroItem,
      descricao: itemItens.materialEspecificacao.material.codigoMaterial + ' - ' + itemItens.materialEspecificacao.material.descricao,
      especificacao: itemItens.materialEspecificacao.descricao,
      unidade: itemItens.materialEspecificacao.unidadeMedida.simbolo,
      quantidade: itemItens.quantidade,
      valorUnitario: itemItens.valorUnitario,
      valorTotal: itemItens.valorTotal,
      valorOrcamentario: itemItens.valorOrcamentario,
    ]
  }
}

def getOrganograma(organograma, mascara){
  organograma.each{
    mascara = mascara.replaceFirst("#",it) 
  }
  mascara = mascara.replaceAll(".#","").replaceAll("#","")
  return mascara
}

def formataCpfCnpj(pCpfCnpj, ehEntidade = false){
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

mapDfd = mapDfd.sort{a, b -> a.value.get('entidadeGestora') <=> b.value.get('entidadeGestora') ?: a.value.get('anoDfd') <=> b.value.get('anoDfd') ?: a.value.get('numeroDfd') <=> b.value.get('numeroDfd')}

mapDfd.each{ chave, valor ->
  imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte;    
esquema = [  
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_rua: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  
  numeroProcesso: Esquema.caracter,
  exercicio:  Esquema.caracter,
  dataProcesso: Esquema.caracter,
  nomePregoeiro: Esquema.caracter,
  atribuicao:   Esquema.caracter,
  numeroItem: Esquema.caracter,
  descricaoItem: Esquema.caracter,
  numeroRodada: Esquema.inteiro,
  fornecedorProposta: Esquema.caracter,
  valorLance:  Esquema.numero,
  situacaoHistorico: Esquema.caracter,
  dataLance:  Esquema.caracter,
  tipoJulgamento: Esquema.caracter,
  
  listParticipantes: Esquema.objeto([
    nomeParticipantes:  Esquema.caracter,
    cpfCnpjParticipantes:  Esquema.caracter,
  ]),
  
  listRepresentantes:Esquema.objeto([
    nomeRepresentantes:  Esquema.caracter,
  ]),
]

//Parâmetros 
p_Entidade =  parametros.p_Entidade.selecionado.valor
p_ProcessoAno =  parametros.p_ProcessoAno.selecionado.valor
p_Item =  parametros.p_Item.selecionados?.valor?:nulo;

//Fontes 
fonte = Dados.dinamico.v2.novo(esquema);
fonteEntidades = Dados.compras.v1.entidades;
fonteHistoricoLancesPregao = Dados.compras.v1.historicoLancesPregao;
fonteParticipantes = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.participantes;

//Dados da Entidade 
fonteEntidades.busca(criterio:  "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_rua = itemEntidades?.endereco ?: "";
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


listLances = []
listRepresentantes = [].toSet()
listParticipantes = [].toSet()

criterioLancesPregao =  "processoAdministrativo.id = $p_ProcessoAno and entidade.id = $p_Entidade and tipoHistorico = 'LANCES'"
//criterioLancesPregao =  "processoAdministrativo.id = $p_ProcessoAno and entidade.id = $p_Entidade"

if(p_Item){
  criterioLancesPregao += " and item.numero in (${p_Item.join(', ')})"
}

dadosHistoricoLancesPregao = fonteHistoricoLancesPregao.busca(criterio: criterioLancesPregao, campos: "dataLance, valorUnitarioPercentual, valorNegociacao, situacaoHistorico, formaContratacao(processoAdministrativo(id, parametroExercicio(exercicio), numeroProcesso, dataProcesso, formaJulgamento(tipoJulgamento)), membroComissao(atribuicao, responsavel(pessoa(cpfCnpj, nome)))), rodadaLancePregao(itemGerado(material(descricao),situacaoLances), numeroRodada), situacao, propostaParticipanteClassificacao(lote(numeroLote,descricao),itemPropostaParticipante(item(numero, material(descricao))), participante(nomeRepresentante, fornecedor(id, pessoa(nome, cpfCnpj))))").each{ itemHistoricoLancesPregao ->
  
  listRepresentantes << [
    nomeRepresentantes: itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.nomeRepresentante
  ]
  
  listParticipantes << [
    nomeParticipantes: itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome,
    cpfCnpjParticipantes: formataCpfCnpj(itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.cpfCnpj),
  ]
  
  chave = itemHistoricoLancesPregao.propostaParticipanteClassificacao.itemPropostaParticipante.item.numero
  
  listLances << [
    numeroRodada: itemHistoricoLancesPregao.rodadaLancePregao.numeroRodada,
    fornecedorProposta:   itemHistoricoLancesPregao.propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome,
    valorUnitarioPercentual:  itemHistoricoLancesPregao.valorUnitarioPercentual,
    situacaoLance: itemHistoricoLancesPregao.rodadaLancePregao.itemGerado.situacaoLances, 
    dataLance:      itemHistoricoLancesPregao.dataLance.format("dd/MM/yyyy hh:mm:ss") ?:"",    
    dataProcesso:   itemHistoricoLancesPregao.formaContratacao.processoAdministrativo.dataProcesso.format("dd/MM/yyyy"),
    valorNegociacao: itemHistoricoLancesPregao.valorNegociacao,
    situacaoHistorico: itemHistoricoLancesPregao.situacaoHistorico ?: "",
    valorLance: itemHistoricoLancesPregao.valorNegociacao ?: itemHistoricoLancesPregao.valorUnitarioPercentual ?: 0.0,
    numeroItem: itemHistoricoLancesPregao.propostaParticipanteClassificacao.itemPropostaParticipante.item.numero ?: itemHistoricoLancesPregao.propostaParticipanteClassificacao.lote.numeroLote,
    descricaoItem: itemHistoricoLancesPregao.propostaParticipanteClassificacao.itemPropostaParticipante.item.material.descricao ?:itemHistoricoLancesPregao.propostaParticipanteClassificacao.lote.descricao,
    numeroProcesso: itemHistoricoLancesPregao.formaContratacao.processoAdministrativo.numeroProcesso,
    exercicio: itemHistoricoLancesPregao.formaContratacao.processoAdministrativo.parametroExercicio.exercicio,
    cpfCnpjPregoeiro: formataCpfCnpj(itemHistoricoLancesPregao.formaContratacao.membroComissao.responsavel.pessoa.cpfCnpj),
    nomePregoeiro:  itemHistoricoLancesPregao.formaContratacao.membroComissao.responsavel.pessoa.nome,
    atribuicao:  itemHistoricoLancesPregao.formaContratacao.membroComissao.atribuicao,
    tipoJulgamento:  itemHistoricoLancesPregao.formaContratacao.processoAdministrativo.formaJulgamento.tipoJulgamento,
    listRepresentantes: listRepresentantes,
    listParticipantes: listParticipantes,
    
    
    entidade_cnpj: entidade_cnpj,
    entidade_bairro: entidade_bairro,
    entidade_rua: entidade_rua,
    entidade_cep: entidade_cep,
    entidade_numero: entidade_numero,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio	 
  ]
}

listLances = listLances.sort{a, b -> a.get('numeroItem') <=> b.get('numeroItem') ?: a.get('numeroRodada') <=> b.get('numeroRodada') }

imprimir 'listLances: ' + JSON.escrever(listLances)

//Funções Reservadas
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


listLances.each{
  it.listRepresentantes = it.listRepresentantes.sort{ it.nomeRepresentantes }
  it.listParticipantes = it.listParticipantes.sort{ it.nomeParticipantes }
  
  fonte.inserirLinha(it)
}

retornar  fonte
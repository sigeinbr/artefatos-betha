p_codigoIni = parametros.codigoIni?.valor?:nulo
p_codigoFin = parametros.codigoFin?.valor?:nulo
p_grupo = parametros.grupo?.selecionado?.valor?:nulo
p_classe = parametros.classe?.selecionado?.valor?:nulo
p_tipoMaterial = parametros.tipoMaterial?.selecionado?.valor?:nulo
p_dataInat = parametros.dataInat.valor
p_dataLimite = parametros.dataLimite.valor
p_dataInatFormat = parametros.dataInat.valor.formatar("yyyy-MM-dd")
p_dataLimiteFormat = parametros.dataLimite.valor.formatar("yyyy-MM-dd")
p_dataLimiteFormatHora = parametros.dataLimite.valor.formatar("yyyy-MM-dd 23:59:59")

// Validações
if(p_dataInat > Datas.hoje()){
 suspender("A data de inativação não pode ser maior que a data de hoje") 
}
if((p_codigoIni < 0 && p_codigoIni != null) || (p_codigoFin < 0 && p_codigoFin != null)){
 suspender("Há números negativos no parâmetro de código, favor verificar") 
}

// Montando filtro
filtroMateriais = "ativo = true"

if(p_codigoIni && !p_codigoFin){
  if(filtroMateriais == ""){
    filtroMateriais += "codigoMaterial = $p_codigoIni"
  }else{
    filtroMateriais +=  " and codigoMaterial = $p_codigoIni"
  }
}
if(p_codigoIni && p_codigoFin){
  if(filtroMateriais == ""){
    filtroMateriais += "codigoMaterial >= $p_codigoIni and codigoMaterial <= $p_codigoFin"
  }else{
    filtroMateriais +=  " and codigoMaterial >= $p_codigoIni and codigoMaterial <= $p_codigoFin"
  }
}
if(p_grupo){
  if(filtroMateriais == ""){
    filtroMateriais += "grupo.id = $p_grupo"
  }else{
    filtroMateriais += " and grupo.id = $p_grupo"
  }
}
if(p_classe){
  if(filtroMateriais == ""){
    filtroMateriais += "classe.id = $p_classe"
  }else{
    filtroMateriais += " and classe.id = $p_classe"
  }
}
if(p_tipoMaterial){
  if(filtroMateriais == ""){
    filtroMateriais += "tipoMaterial = '$p_tipoMaterial'" 
  }else{
    filtroMateriais += " and tipoMaterial = '$p_tipoMaterial'"
  }
}

/*
	BUSCANDO MATERIAIS PRESENTES EM SOLICITAÇÕES DE COMPRA E ENTRADAS NO ALMOXARIFADO A PARTIR DA DATA ESCOLHIDA NO PARÂMETRO "dataLimite"
	materiais presentes nessas solicitações e entradas não serão inativados
*/
materiais_em_uso = []

fonteSolicitacoes = Dados.compras.v1.solicitacoes;
filtroSolicitacoes = "dataSolicitacao >= $p_dataLimiteFormat"
dadosSolicitacoes = fonteSolicitacoes.busca(campos:"id", criterio: filtroSolicitacoes)

dadosSolicitacoes.each{ sol ->
  fonteItens = Dados.compras.v1.solicitacoes.itens;
  materiais_em_uso += fonteItens.busca(campos: "material.id", criterio:"solicitacao.id = $sol.id").collect{it.material.id}
}

fonteEntrada = Dados.almoxarifado.v1.entradaMaterial;
filtroEntrada = "dataCadastro >= '$p_dataLimiteFormatHora'"
dadosEntradas = fonteEntrada.busca(campos:"id", criterio: filtroEntrada)

dadosEntradas.each{ entrada ->
  
  fonteEntradaMaterialItem = Dados.almoxarifado.v1.entradaMaterialItem;
  materiais_em_uso += fonteEntradaMaterialItem.busca(campos: "material.id", criterio:"entrada.id = $entrada.id").collect{it.material.id}
}


materiais_em_uso = materiais_em_uso.unique()

//imprimir materiais_em_uso

fonteMateriais = Dados.compras.v1.materiais;
dadosMateriais = fonteMateriais.busca(criterio: filtroMateriais,campos: "grupo(descricao), classe(descricao), id, codigoMaterial, descricao, tipoMaterial, ativo, dataInativacao")

percorrer (dadosMateriais) { itemMateriais ->
  se(!(itemMateriais.id in materiais_em_uso)){
    conteudo = [
      ativo: "false",
      dataInativacao: p_dataInatFormat
    ]
	
    url = "https://services.compras.betha.cloud/compras-services/api/materiais/${itemMateriais.id}"
	requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
	requisicao = requisicao.PATCH(conteudo , Http.JSON);
	requisicao.imprimir()
  }
}
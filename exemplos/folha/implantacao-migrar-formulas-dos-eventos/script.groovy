pAuthorizationHomologacao = parametros.authorizationHomologacao.valor
pUserAccessHomologacao    = parametros.userAccessHomologacao.valor
pAuthorizationOficial     = parametros.authorizationOficial.valor
pUserAccessOficial        = parametros.userAccessOficial.valor

eventosHomologacao = []
eventosOficial     = []
dados              = []

//----------------Testes----------------
//pAuthorizationHomologacao = "<REDIGIDO>"
//pUserAccessHomologacao    = "<REDIGIDO>" 
//pAuthorizationOficial     = "<REDIGIDO>"
//pUserAccessOficial        = "<REDIGIDO>"
//--------------------------------------

//Busca os eventos na base de Homologação
hasNext = true
limit   = 20
pagina  = 0

while (hasNext) {
	offset = pagina * limit
  	cabecalhoHomologacao = ['Authorization': "Bearer ${pAuthorizationHomologacao}", 'user-access': pUserAccessHomologacao]
    consulta = Http.servico('https://folha.betha.cloud/folha/api/configuracao-evento/').cabecalho(cabecalhoHomologacao)
      
    consulta = consulta.parametro(['limit': limit, 'offset': offset]).GET()
    
    if (consulta.codigo() == 401) {
      	imprimir "Token expirado! "
      	hasNext = false
    } else {
    	responseEventos = consulta.json()
      	responseEventos.content.each { i -> 
      		eventosHomologacao << i
      	}
      	hasNext = responseEventos.hasNext
    }
	pagina += 1
}

bases = ['MARGECONSIG', 'FGTS13AFASES','DEDUCIRRFMES','DEDUCIRRF13','ABTMAT13','FGTSAFASES','INSSOUTAUTO','EXCEINSSFER']

percorrer(bases){ b ->
  conteudo = [sigla:b,descricao:b]
  conteudo = JSON.escrever(conteudo)
  cabecalhoOficial = ['Authorization': "Bearer ${pAuthorizationOficial}", 'user-access': pUserAccessOficial]
    Http.servico('https://api.folha.betha.cloud/folha/api/base').cabecalho(cabecalhoOficial).
      POST(conteudo, Http.JSON).imprimir()
}

//Busca os eventos na base Oficial
hasNext = true
limit   = 20
pagina  = 0

while (hasNext) {
	offset = pagina * limit
  	cabecalhoOficial = ['Authorization': "Bearer ${pAuthorizationOficial}", 'user-access': pUserAccessOficial]
    consulta = Http.servico('https://folha.betha.cloud/folha/api/configuracao-evento/').cabecalho(cabecalhoOficial)
      
    consulta = consulta.parametro(['limit': limit, 'offset': offset]).GET()
    
    if (consulta.codigo() == 401) {
      	imprimir "Token expirado! "
      	hasNext = false
    } else {
    	responseEventos = consulta.json()
      	responseEventos.content.each { i -> 
      		eventosOficial << i
      	}
      	hasNext = responseEventos.hasNext
    }
	pagina += 1
}

//Procura o evento pelo codigo para fazer a cópia da formula
eventosOficial.each { i -> 
  j = eventosHomologacao.find{ s -> s.codigo == i.codigo}
  se(j != null){
    
    //Procura o evento para pegar a fórmula
    consultaFormula = Http.servico("https://folha.betha.cloud/folha/api/configuracao-evento/${j.id}").cabecalho(['Authorization': "Bearer ${pAuthorizationHomologacao}", 'user-access': pUserAccessHomologacao]).GET()
    
    if (!consultaFormula.sucesso()) {
      imprimir "Não possivel buscar as informações do evento ${i.codigo} - ${i.descricao}" 
    }
    response = consultaFormula.json()
    
    tetoRemuneratorio = false
    if (response.enviaEsocial == true){
      tetoRemuneratorio = true
    }
    
    dados = [
      configuracaoEvento: [ 
        "id": i.id,
        "descricao": response.descricao.substituir("(NAO_PADRAO) (REVISAR)", ""),
        "formula": response.formula,
        "desabilitado": response.desabilitado,
        "inicioVigencia": '2025-08', //Datas.hoje().formatar('yyyy-MM'),
        "tetoRemuneratorio": tetoRemuneratorio
      ]
    ]
    
    update = Http.servico("https://folha.betha.cloud/folha/api/configuracao-evento/${i.id}?force=false").cabecalho(['Authorization': "Bearer ${pAuthorizationOficial}", 'user-access': pUserAccessOficial])
    
    update = update.PUT(JSON.escrever(dados), Http.JSON)
    
    if (!update.sucesso()) {
      imprimir "Erro ao copiar a fórmula para o evento ${i.codigo} - ${i.descricao}" 
    } else {
      imprimir "O evento ${i.codigo} - ${i.descricao} foi atualizado com sucesso!" 
    }
    imprimir update.imprimir()
  }        
}

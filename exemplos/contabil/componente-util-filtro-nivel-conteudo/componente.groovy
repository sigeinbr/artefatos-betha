organograma = { pExercicio, pOrganograma, pNivelOrganograma, pConteudoOganograma -> 
  
  if (pConteudoOganograma && !pNivelOrganograma) {
    suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
  }
  if (pOrganograma && pConteudoOganograma) {
    suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
  }
  
  def filtroListOrg = [];
  def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configOrganograma(id)",criterio : "exercicio.ano = $pExercicio", primeiro : true)?.configOrganograma?.id?:null
  def niveisOrganogramas = []
  if (pConteudoOganograma) {
    if (!idConfigOrganograma) {
      suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de organograma valida!")
    }
    
    niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas.busca(campos: "nivel, descricao, digitos", criterio: "configuracao.id = $idConfigOrganograma").collect {it}.sort {it.nivel}
    
    for (it in pConteudoOganograma) {
      if ("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true) {
        suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível organograma' aceita somente números! \nConteúdo com erro : ${it}")
      }
    }
    
    def qtdAnt = (niveisOrganogramas.findAll {it.nivel < pNivelOrganograma}.size() > 0) ? niveisOrganogramas.findAll{it.nivel < pNivelOrganograma}.digitos.sum() : 0
    def nvOrganograma = niveisOrganogramas.find {it.nivel == pNivelOrganograma}
    
    for (it in pConteudoOganograma) {
      def aux = nvOrganograma.digitos - "$it".tamanho()
      if (aux < 0) {
        suspender("\n[ERRO] O conteúdo do nível do organograma informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvOrganograma.nivel}-${nvOrganograma.descricao}' aceita no máximo ${nvOrganograma.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      filtroListOrg.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
  }
  return filtroListOrg
}



acao = { pExercicio, pAcao, pNivelAcao, pConteudoAcao -> 
  
  if (pConteudoAcao && !pNivelAcao) {
    suspender("\n[ERRO] - Para filtrar por conteúdo do nível do ação, é necessário selecionar um nível!")
  }
  if (pAcao && pConteudoAcao) {
    suspender("\n[ERRO] - Não podemos aplicar o filtro por ação e por conteúdo do nível de um ação ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
  }
  
  def filtroListAcao = [];
  def idConfigAcao = Dados.contabilidade.v1.acoes.busca(criterio: "ppa.quadrienio.inicio <= $pExercicio and ppa.quadrienio.fim >= $pExercicio", campos: "configuracaoAcao(id)", primeiro : true)?.configuracaoAcao?.id?:null
  def niveisAcoes = []
  if (pConteudoAcao) {
    if (!idConfigAcao) {
      suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de ação valida!")
    }
    
    niveisAcoes = Dados.contabilidade.v1.niveisConfiguracoesAcoes.busca(campos: "nivel, descricao, digitos", criterio: "configuracaoAcao.id = $idConfigAcao").collect {it}.sort {it.nivel}
    
    for(it in pConteudoAcao){
      if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
        suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível ação' aceita somente números! \nConteúdo com erro : ${it}")
      }
    }
    
    def qtdAnt = (niveisAcoes.findAll {it.nivel < pNivelAcao}.size() > 0) ? niveisAcoes.findAll{it.nivel < pNivelAcao}.digitos.sum() : 0
    def nvAcao = niveisAcoes.find {it.nivel == pNivelAcao}
    
    for (it in pConteudoAcao) {
      def aux = nvAcao.digitos - "$it".tamanho()
      if (aux < 0) {
        suspender("\n[ERRO] O conteúdo do nível do ação informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvAcao.nivel}-${nvAcao.descricao}' aceita no máximo ${nvAcao.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      filtroListAcao.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
  }
  return filtroListAcao
}

recurso = { pExercicio, pNivelRecurso, pConteudoRecurso -> 
  
  def filtroList = []
  def idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos: "configRecurso(id)", criterio: "exercicio.ano = $pExercicio", primeiro: true)?.configRecurso?.id?:null
  def niveisRecurso = []
  if (pConteudoRecurso) {
    if (!idConfigRecurso) {
      suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
    }
    
    niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(campos: "nivel, descricao, digitos", criterio: "configuracao.id = $idConfigRecurso").collect {it}.sort {it.nivel}
    
    for (it in pConteudoRecurso) {
      if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
        suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
      }
    }
    
    def qtdAnt = (niveisRecurso.findAll {it.nivel < pNivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < pNivelRecurso}.digitos.sum() : 0
    def nvRecurso = niveisRecurso.find {it.nivel == pNivelRecurso}
    
    for (it in pConteudoRecurso) {
      def aux = nvRecurso.digitos - "$it".tamanho()
      if(aux < 0){
        suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
  }
  return filtroList  
}

validaRecurso = { pRecurso, pNivelRecurso, pConteudoRecurso -> 
  if (pConteudoRecurso && !pNivelRecurso) {
    suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
  }
  if (pRecurso && pConteudoRecurso) { 
    suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
  }
  if (pNivelRecurso && !pConteudoRecurso) {
    suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")
  }
}

Scripts.exportar (
  organograma: organograma,
  acao: acao,
  recurso: recurso,
  validaRecurso: validaRecurso
)
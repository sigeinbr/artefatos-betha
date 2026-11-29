try{

  utilitarios = Scripts.utilitarios_contabil_cloud.importar();
  siaficIdentificacao = utilitarios.siaficIdentificacao();
  utilitarioCadastral = importar "bth.contabil.utilitarios.auxiliar.cadastral";

  flagFiltroEntidadeRecurso = [4419, 2934] //? CON-140147: 2934 (Prefeitura Municipal Lucas do Rio Verde) confirmado com timeout na fonte "Exercicio" no mês 5 — mesmo padrão do CON-136846 (4419), desviada para a fonte mensal antiga.
  LIMIT_ORIGENS_DE = 25

  isMovContabilDespesa = true;
  isMovBalanceteMensalDespesa = true;
  isProgramacaoFinanceira = true;

  getMes = { param ->
    desc = ""
    switch (param){
      case 1: desc = "Janeiro"; break;
      case 2: desc = "Fevereiro"; break;
      case 3: desc = "Marco"; break;
      case 4: desc = "Abril"; break;
      case 5: desc = "Maio"; break;
      case 6: desc = "Junho"; break;
      case 7: desc = "Julho"; break;
      case 8: desc = "Agosto"; break;
      case 9: desc = "Setembro"; break;
      case 10: desc = "Outubro"; break;
      case 11: desc = "Novembro"; break;
      case 12: desc = "Dezembro"; break;
    }
    return desc
  }

  getListMonth = {
    array = [
      "JANEIRO": 0.00,
      "FEVEREIRO": 0.00,
      "MARCO": 0.00,
      "ABRIL": 0.00,
      "MAIO": 0.00,
      "JUNHO": 0.00,
      "JULHO": 0.00,
      "AGOSTO": 0.00,
      "SETEMBRO": 0.00,
      "OUTUBRO": 0.00,
      "NOVEMBRO": 0.00,
      "DEZEMBRO": 0.00
    ]
    return array
  }

  // Função para extrair dígitos da ação de acordo com o nível
  // Exemplo de uso:
  // Ação: "2.0702" - Nível 1 -> Retorna: "2"
  // Ação: "2.0702" - Nível 2 -> Retorna: "20702"
  // Ação: "2.0702.0001" - Nível 3 -> Retorna: "207020001"
  extrairDigitosAcao = { String acao, Integer nivelDesejado ->
    // Remove todos os pontos da ação para trabalhar apenas com dígitos
    def acaoSemPontos = acao.replaceAll('\\.', '')

    // Busca a configuração de ação para o exercício
    def idConfigAcao = Dados.contabilidade.v1.acoes.busca(
      criterio: "ppa.quadrienio.inicio <= $p_exercicio and ppa.quadrienio.fim >= $p_exercicio", 
      campos: "configuracaoAcao(id)", 
      primeiro: true
    )?.configuracaoAcao?.id ?: null

    if (idConfigAcao == null) {
      suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de ação válida!")
    }

    // Busca os níveis configurados para as ações
    def niveisAcoes = Dados.contabilidade.v1.niveisConfiguracoesAcoes.busca(
      campos: "nivel, descricao, digitos",
      criterio: "configuracaoAcao.id = $idConfigAcao"
    ).collect{it}.sort{it.nivel}

    // Valida se o nível desejado existe
    def nivelConfig = niveisAcoes.find{it.nivel == nivelDesejado}
    if (nivelConfig == null) {
      suspender("\n[ERRO] - O nível ${nivelDesejado} não existe na configuração de ações!")
    }

    // Calcula quantos dígitos devem ser extraídos
    // Soma dos dígitos de todos os níveis até o nível desejado (inclusive)
    def totalDigitos = niveisAcoes.findAll{it.nivel <= nivelDesejado}.digitos.sum()

    // Valida se a ação tem dígitos suficientes
    if (acaoSemPontos.length() < totalDigitos) {
      suspender("\n[ERRO] - A ação '${acao}' não possui dígitos suficientes para o nível ${nivelDesejado}. \nEsperado: ${totalDigitos} dígitos, encontrado: ${acaoSemPontos.length()} dígitos")
    }

    // Extrai os dígitos correspondentes ao nível desejado
    def digitosExtraidos = acaoSemPontos.substring(0, totalDigitos)

    return digitosExtraidos
  }

  formataOrganograma = { organograma, nivel, niveisOrganogramas ->
    if(organograma != ""){
      switch(nivel){
        case ["QO_N1","O_N1"]:
          chave = [nivel: 1]
          digitos = niveisOrganogramas[chave].soma
          organograma = organograma.subTexto(0,digitos)
        break;
        case ["QO_N2","O_N2"]:
          chave = [nivel: 2]
          digitos = niveisOrganogramas[chave].soma
          organograma = organograma.subTexto(0,digitos)
        break;
        case ["QO_N3","O_N3"]:
          chave = [nivel: 3]
          digitos = niveisOrganogramas[chave].soma
          organograma = organograma.subTexto(0,digitos)
        break;
      }
    }
    return organograma;
  }

  def descquebra = { quebra ->
    desc = ""
    switch (quebra) {
      case "QO_N1" : desc = "Organograma Nível 1"; break;
      case "QO_N2": desc = "Organograma Nível 2"; break;
      case "QO_N3" : desc = "Organograma Nível 3"; break;
      case "QO_N4": desc = "Organograma Nível 4"; break;
      case "QF": desc = "Função"; break;
      case "QS": desc = "Subfunção"; break;
      case "QA2": desc = "Ação Nível 2"; break;
      case "QA3": desc = "Ação Nível 3"; break;
      case "QP": desc = "Programa"; break;
      case "QE": desc = "Entidade"; break ;
      case "QNPO": desc = "Natureza da despesa (LOA)"; break;
      case "QNPE": desc = "Natureza da despesa (Executada)"; break;
      case "QRO": desc = "Recurso (LOA)"; break;
      case "QRE": desc = "Recurso (Executado)"; break;
      case "QN1" : desc = "Natureza da despesa - Nível 1"; break;
      case "QN2": desc = "Natureza da despesa - Nível 2"; break;
      case "QN3" : desc = "Natureza da despesa - Nível 3"; break;
      case "QN4": desc = "Natureza da despesa - Nível 4"; break;
    }
    return desc
  }

  def descvisao = { visao ->
    desc = ""
    switch (visao) {
      case "O_N1": desc = "Organograma Nível 1"; break;
      case "O_N2": desc = "Organograma Nível 2"; break;
      case "O_N3": desc = "Organograma Nível 3"; break;
      case "O_N4": desc = "Organograma Nível 4"; break;
      case "F": desc = "Função"; break;
      case "S": desc = "Subfunção"; break;
      case "A2": desc = "Ação Nível 2"; break;
      case "A3": desc = "Ação Nível 3"; break;
      case "P": desc = "Programa"; break;
      case "NPO": desc = "Natureza da despesa (LOA)"; break;
      case "NPE": desc =  "Natureza da despesa (Executada)"; break;
      case "RO": desc = "Recurso (LOA)"; break;
      case "RE": desc = "Recurso (Executado)"; break;
      case "E": desc = "Entidade"; break;
      case "ND_RLOA": desc = "Número despesa + Recurso (LOA)"; break;
      case "M": desc = "Marcador"; break;
      case "QN1" : desc = "Natureza da despesa - Nível 1"; break;
      case "QN2": desc = "Natureza da despesa - Nível 2"; break;
      case "QN3" : desc = "Natureza da despesa - Nível 3"; break;
      case "QN4": desc = "Natureza da despesa - Nível 4"; break;
    }
    return desc
  }

  def defineQuebra = { p_p_quebra, params ->
    quebra = []
    switch (p_p_quebra) {
      case "QO_N4":
        numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganograma)
        quebra = [
          quebra : numeroFormatado,
          descricao : params.descOrganograma
        ]
      break; //Quebra por - Organograma Primeiro Nivel
      case "QO_N3":
        numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganogramaPai)
        quebra = [
          quebra : numeroFormatado,
          descricao : params.descOrganogramaPai
        ]
      break; //Quebra por - Organograma Segundo Nivel
      case "QO_N2":
        numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganogramaTerceiro)
        quebra = [
          quebra : numeroFormatado,
          descricao : params.descOrganogramaTerceiro
        ]
      break; //Quebra por - Organograma Terceiro Nivel
      case "QO_N1":
        numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganogramaQuarto)
        quebra = [
          quebra : numeroFormatado,
          descricao : params.descOrganogramaQuarto
        ]
      break; //Quebra por - Organograma Quarto Nivel
      case "QF":
        quebra = [
          quebra : String.format("%02d",params.numFuncao),
          descricao : params.descFuncao
        ]
      break; //Quebra por  - Função
      case "QS":
        quebra = [
          quebra : params.numSubFuncao,
          descricao : params.descSubFuncao
        ]
      break; //Quebra por  - Subfunção
      case "QA2":
        quebra = [
          quebra : params.numAcao,
          descricao : params.descAcao
        ]
      break; //Quebra por  - Ação Nível 2
      case "QA3":
        quebra = [
          quebra : params.numAcao,
          descricao : params.descAcao
        ]
      break; //Quebra por  - Ação Nível 3
      case "QP":
        quebra = [
          quebra : String.format("%04d",params.numPrograma),
          descricao : params.descPrograma
        ]
      break; //Quebra por - Programa
      case "QE":
        quebra = [
          quebra : params.entidadeDespesa,
          descricao : ""
        ]
      break; //Quebra por  - Entidade
      case "QNPO":
        numeroFormatado = utilitarios.formatarCampo(params.mascaraNaturezaDespesa, params.numNaturezaOrc)
        quebra = [
          quebra : numeroFormatado,
          descricao : params.descricaoNaturezaOrc
        ]
      break; //Quebra por - Natureza da despesa (LOA)
      case "QNPE":
        numeroFormatado = utilitarios.formatarCampo(params.mascaraNaturezaDespesa, params.numNatureza)
        quebra = [
          quebra : numeroFormatado,
          descricao : params.descricaoNatureza
        ]
      break; //Quebra por - Natureza da despesa (Executada)
      case "QRO":
        if(params.numRecurso != "0"){ numeroFormatado = utilitarios.formatarCampo(mascaraRecurso,params.numRecurso) }else{ numeroFormatado = params.numRecurso }
        if(mapRelRecursos[params.numRecurso]){ numeroFormatado = utilitarios.formatarCampo(mascaraRecurso,mapRelRecursos[params.numRecurso].recursoDestino) }
        quebra = [
          quebra : numeroFormatado,
          descricao : params.descRecurso
        ]
      break; //Quebra por  - Recurso (LOA)
      case "QRE":
        if(params.numRecursoExecutado != "0"){ numeroFormatado = utilitarios.formatarCampo(mascaraRecurso,params.numRecursoExecutado) }else{ numeroFormatado = params.numRecursoExecutado }
        quebra = [
          quebra : numeroFormatado,
          descricao : params.descRecursoExecutado
        ]
      break; //Quebra por  - Recurso (Executado)
      case "QN4":
        numeroFormatado = utilitarios.formatarCampo(params.mascaraNaturezaDespesa, params.dadosNaturezaNivel.numeroNaturezaNivel4)
        quebra = [
          quebra : numeroFormatado,
          descricao : params.dadosNaturezaNivel.descricaoNaturezaNivel4
        ]
      break; // Quebra por - Natureza da despesa - Nível 4
      case "QN3":
        numeroFormatado = utilitarios.formatarCampo(params.mascaraNaturezaDespesa, params.dadosNaturezaNivel.numeroNaturezaNivel3)
        quebra = [
          quebra : numeroFormatado,
          descricao : params.dadosNaturezaNivel.descricaoNaturezaNivel3
        ]
      break; // Quebra por - Natureza da despesa - Nível 3
      case "QN2":
        numeroFormatado = utilitarios.formatarCampo(params.mascaraNaturezaDespesa, params.dadosNaturezaNivel.numeroNaturezaNivel2)
        quebra = [
          quebra : numeroFormatado,
          descricao : params.dadosNaturezaNivel.descricaoNaturezaNivel2
        ]
      break; // Quebra por - Natureza da despesa - Nível 2
      case "QN1":
        numeroFormatado = utilitarios.formatarCampo(params.mascaraNaturezaDespesa, params.dadosNaturezaNivel.numeroNaturezaNivel1)
        quebra = [
          quebra : numeroFormatado,
          descricao : params.dadosNaturezaNivel.descricaoNaturezaNivel1
        ]
      break; // Quebra por - Natureza da despesa - Nível 1
    }
    return quebra
  }

  def getNaturezaNivelAnterior = { nivel, dados ->

    if(nivel == ""){ return []; }

    numeroNaturezaNivel4 = "";
    descricaoNaturezaNivel4 = "";
    numeroNaturezaNivel3 = "";
    descricaoNaturezaNivel3 = "";
    numeroNaturezaNivel2 = "";
    descricaoNaturezaNivel2 = "";
    numeroNaturezaNivel1 = "";
    descricaoNaturezaNivel1 = "";

    for(nv in nivel..1){
      switch(nv) {
        case 4:
          numeroNaturezaNivel4 = dados.naturezaNivel4.numero;
          descricaoNaturezaNivel4 = dados.naturezaNivel4.descricao;
        break;
        case 3:
          numeroNaturezaNivel3 = dados.naturezaNivel3.numero;
          descricaoNaturezaNivel3 = dados.naturezaNivel3.descricao;
        break;
        case 2:
          numeroNaturezaNivel2 = dados.naturezaNivel2.numero;
          descricaoNaturezaNivel2 = dados.naturezaNivel2.descricao;
        break;
        case 1:
          numeroNaturezaNivel1 = dados.naturezaNivel1.numero;
          descricaoNaturezaNivel1 = dados.naturezaNivel1.descricao;
        break;
      }
    }

    return [ numeroNaturezaNivel4: numeroNaturezaNivel4, descricaoNaturezaNivel4: descricaoNaturezaNivel4,
             numeroNaturezaNivel3: numeroNaturezaNivel3, descricaoNaturezaNivel3: descricaoNaturezaNivel3,
             numeroNaturezaNivel2: numeroNaturezaNivel2, descricaoNaturezaNivel2: descricaoNaturezaNivel2,
             numeroNaturezaNivel1: numeroNaturezaNivel1, descricaoNaturezaNivel1: descricaoNaturezaNivel1 ]
  }


  def getDadosDespesa = { exercicio, entidade = "" ->

    camposDespesa = "id, numero, funcao(numero,descricao), subfuncao(numero,descricao), programa(numero,descricao), acao(numero,descricao), natureza(id,numero,nivel,descricao), "
    camposDespesa += "organograma(nivel,numero,descricao), organograma.organogramaPai(numero,descricao, organogramaPai(numero,descricao, organogramaPai(numero,descricao)))"
    filtroDespesa = "loa.exercicio.ano = $exercicio";

    if(entidade){
      filtroDespesa += " and entidade.id in (${entidade})"
    }

    despesasOrcamentarias = Dados.contabilidade.v1.despesaOrcamentaria.busca(criterio: filtroDespesa, campos: camposDespesa + ", marcadores, lotesMarcadores")
    despesasNaoPrevistas = Dados.contabilidade.v1.despesasNaoPrevistas.busca(criterio: filtroDespesa, campos: camposDespesa)

    for(despesa in despesasOrcamentarias){
      mapDespesa[despesa.id] = despesa;
    }
    for(despesa in despesasNaoPrevistas){
      mapDespesa[despesa.id] = despesa;
      mapDespesa[despesa.id] += [marcadores:"",
                                 lotesMarcadores:""];
    }

  }


  // Organiza os parâmetros inseridos pelo usuário
  p_exercicio = parametros.p_exercicio.valor;
  p_consolidado = parametros.p_consolidado.selecionado.valor;
  p_entidadeId = parametros.p_entidadeId?.valor?:nulo;
  p_tipoperiodo = parametros.p_tipoperiodo.selecionado.valor;
  p_mesIni = parametros.p_mesIni?.selecionado?.valor?:null;
  p_mesFim = parametros.p_mesFim?.selecionado?.valor?:null;
  p_demonstrarDespesas = parametros.p_demonstrarDespesas.selecionado.valor;
  p_quebra = parametros.p_quebra?.selecionado?.valor?:'';
  p_segunda_quebra = parametros.p_segunda_quebra?.valor?:'';
  p_terceira_quebra = parametros.p_terceira_quebra?.valor?:'';
  p_visao = parametros?.p_visao?.selecionado?.valor?:'';
  modelo = parametros.modelo.selecionado.valor
  p_numeroDespesa  = parametros.p_numeroDespesa?.valor?:nulo;
  p_natureza = parametros.p_natureza?.valor?:nulo;
  p_organograma = parametros.p_organograma?.selecionados?.valor?:nulo;
  p_tipoRecurso = parametros.p_tipoRecurso?.selecionado?.valor?:nulo;
  p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:nulo;
  p_nivel = (parametros.p_nivelRecurso.valor?:null != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null;
  p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null;
  p_nivelAcao = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null;
  p_conteudo_acao = parametros?.p_conteudo_acao?.selecionados?.valor?:[];
  p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[];
  p_conteudo_nivel = parametros?.p_conteudoNivel?.selecionados?.valor?:[];
  p_recurso = parametros.p_recurso?.selecionados?.valor?:nulo;
  p_funcao = parametros.p_funcao?.selecionados?.valor?:nulo;
  p_subfuncao = parametros.p_subFuncao?.selecionados?.valor?:nulo;
  p_programa = parametros.p_programa?.selecionados?.valor?:nulo;
  p_acao = parametros.p_acao?.selecionados?.valor?:nulo;
  p_marcador = parametros.p_marcador?.selecionados?.valor?:nulo;
  p_loteMarcador = parametros.p_loteMarcador?.selecionados?.valor?:nulo;
  p_retencao = parametros.p_retencao.valor?:nulo;
  p_receitaExtra = parametros.p_receitaExtra.valor?:nulo;
  p_tipoReceitaExtra = parametros.p_tipoReceitaExtra?.selecionados?.valor?:null;
  codigoAssinatura = parametros.codigoAssinatura?.selecionado?.valor?:nulo;
  ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
  def p_assinatura_fonte = null 

  p_demonstrarRecursoNivel = parametros?.p_demonstrarRecursoNivel?.valor?:null;
  isRecursoByNivel = (p_demonstrarRecursoNivel ? true : false);


  estagioRetencao = utilitarios.estagioRetencao(exercicio: p_exercicio);

  isOrigemDespesa = ((p_numeroDespesa || p_natureza || p_organograma || p_funcao || p_subfuncao || p_programa || p_acao || p_marcador || p_loteMarcador) ? true : false);

  nivelOrg = 0
  if(p_quebra == "QO_N3" || p_segunda_quebra == "QO_N3" || p_terceira_quebra == "QO_N3" || p_visao == "O_N3"){
    nivelOrg = 3
  }else if(p_quebra == "QO_N4" || p_segunda_quebra == "QO_N4" || p_terceira_quebra == "QO_N4" || p_visao == "O_N4") {
    nivelOrg = 4
  }

  // VALIDACAO DOS PARAMETROS INFORMADOS PELO USUÁRIO
  if(nivelOrg != 0){
    a = Dados.contabilidade.v1.niveisOrganogramas.busca(criterio: "nivel = $nivelOrg and configuracao.ano = $p_exercicio", campos: "nivel", primeiro: true).nivel?:0
    if(a != 3 && (p_quebra == 'QO_N3' || p_segunda_quebra == 'QO_N3' || p_terceira_quebra == 'QO_N3' || p_visao == "O_N3")){
      suspender("\n[ERRO] - Não existe organograma nível 3");
    }else if(a != 4 && (p_quebra == 'QO_N4' || p_segunda_quebra == 'QO_N4' || p_terceira_quebra == 'QO_N4' || p_visao == "O_N4")){
      suspender("\n[ERRO] - Não existe organograma nível 4");
    }
  }

  if(p_demonstrarDespesas in ["O","A"] && p_visao == ''){
    suspender("Quando o parâmetro 'Demonstrar despesas' for 'Orçamentárias' ou 'Ambas' o parâmetro 'Listar despesas orçamentárias por' deve ser preenchido!");
  }

  if(p_tipoperiodo == "NO" && !p_mesIni) {
    suspender("\n[ERRO] - Quando o argumento emissão for 'No período' é necessário preencher o argumento 'Mês Início'!");
  }else if(p_tipoperiodo == "ATE" && p_mesIni){
    suspender("\n[ERRO] - Quando o argumento emissão for 'Até o mês' o argumento 'Mês Início' não deve ser preenchido!");
  }

  if(p_mesIni && Integer.valueOf(p_mesIni) > Integer.valueOf(p_mesFim)) {
    suspender("\n[ERRO] - O argumento 'Mês Inicio' não pode ser maior que o argumento 'Mês Fim'!")
  }

  if(p_conteudo_nivel.size() > 0 && p_nivel == null){
    suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, é necessário selecionar um nível!")
  }
  if(p_recurso != null && p_conteudo_nivel.size() > 0){ 
    suspender("\n[ERRO] - Não podemos aplicar o filtro por recurso e por conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
  }

  // RECURSOS
  def filtroList = [];
  def idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos: "configRecurso(id)", criterio: "exercicio.ano = $p_exercicio", primeiro: true)?.configRecurso?.id?:null
  def niveisRecurso = []
  if(p_conteudo_nivel.size() > 0){
    if(idConfigRecurso == null){
      suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso valida!")
    }
    niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(campos: "nivel, descricao, digitos", criterio: "configuracao.id = $idConfigRecurso").collect{it}.sort{it.nivel}
    for(it in p_conteudo_nivel){
      if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
        suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
      }
    }
    def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivel}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivel}.digitos.sum() : 0
    def nvRecurso = niveisRecurso.find{it.nivel == p_nivel}
    for(it in p_conteudo_nivel){
      def aux = nvRecurso.digitos - "$it".tamanho()
      if(aux < 0){
        suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
  }

  // ORGANOGRAMAS
  if(p_conteudo_organograma.size() > 0 && p_nivelOrganograma == null){
    suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
  }
  if(p_organograma != null && p_conteudo_organograma.size() > 0){
    suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
  }

  def filtroListOrg = [];
  def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos: "configOrganograma(id)", criterio: "exercicio.ano = $p_exercicio", primeiro: true)?.configOrganograma?.id?:null
  def niveisOrganogramas = [:];

  for(niv in Dados.contabilidade.v1.niveisOrganogramas.busca(campos: "nivel, descricao, digitos", criterio: "configuracao.id = $idConfigOrganograma", ordenacao: "nivel asc")){
    chave = [nivel: niv.nivel]
    chaveAnt = [nivel: niv.nivel - 1]
    if(!niveisOrganogramas[chave]){
      niveisOrganogramas[chave] = [digitos: niv.digitos,
                                   soma: niv.nivel == 1 ? niv.digitos : niveisOrganogramas[chaveAnt].soma + niv.digitos + 1]
    }
  }

  if(p_conteudo_organograma.size() > 0){
    if(idConfigOrganograma == null){
      suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de organograma valida!")
    }
    for(it in p_conteudo_organograma){
      if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
        suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível organograma' aceita somente números! \nConteúdo com erro : ${it}")
      }
    }
    def qtdAnt = (niveisOrganogramas.findAll{it.key.nivel < p_nivelOrganograma}.size() > 0) ? niveisOrganogramas.findAll{it.key.nivel < p_nivelOrganograma}.collect{it.value}.digitos.sum() : 0
    def nvOrganograma = niveisOrganogramas.find{it.key.nivel == p_nivelOrganograma}
    for(it in p_conteudo_organograma){
      def aux = nvOrganograma.value.digitos - "$it".tamanho()
      if(aux < 0){
        suspender("\n[ERRO] O conteúdo do nível do organograma informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvOrganograma.nivel}-${nvOrganograma.descricao}' aceita no máximo ${nvOrganograma.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      filtroListOrg.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
  }

  // AÇÕES
  if(p_conteudo_acao.size() > 0 && p_nivelAcao == null){
    suspender("\n[ERRO] - Para filtrar por conteúdo do nível do ação, é necessário selecionar um nível!")
  }

  def idConfigAcao = null;
  def nivel2 = false;
  if(p_quebra == "QA2" || p_segunda_quebra == "QA2" || p_terceira_quebra == "QA2" || p_visao == "A2") { nivel2 = true }

  criterioAcoes = "ppa.quadrienio.inicio <= $p_exercicio and ppa.quadrienio.fim >= $p_exercicio"
  if(nivel2) {criterioAcoes += " and nivel <= 2"}

  def fonteAcoes = Dados.contabilidade.v1.acoes.busca(criterio: criterioAcoes,
                                                      campos: "configuracaoAcao(id),nivel,numero,numeroFormatado,numeroFormatadoReduzido,descricao",
                                                      ordenacao: "numero asc")
  def mapAcoes = [:];
  for(ac in fonteAcoes){
    idConfigAcao = ac.configuracaoAcao.id;

    chave = [nivel2 ? extrairDigitosAcao(ac.numero, 2) : ac.numero]
    if(!mapAcoes[chave]){
      mapAcoes[chave] = [ numeroFormatado: nivel2 ? ac.numeroFormatadoReduzido : ac.numeroFormatado,
                         descricao: ac.descricao,
                         nivel: ac.nivel ]
    }
  }

  if((p_quebra == "QA3" || p_segunda_quebra == "QA3" || p_terceira_quebra == "QA3" || p_visao == "A3") && mapAcoes.find{it.value.nivel == 3} == null) {
    suspender("[ERRO] - Não existe ação nível 3");
  }

  def filtroListAcao = [];
  def niveisAcoes = []
  if(p_conteudo_acao.size() > 0){
    if(idConfigAcao == null){
      suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de ação valida!")
    }
    niveisAcoes = Dados.contabilidade.v1.niveisConfiguracoesAcoes.busca(campos: "nivel, descricao, digitos",criterio : "configuracaoAcao.id = $idConfigAcao").collect{it}.sort{it.nivel}
    for(it in p_conteudo_acao){
      if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
        suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível ação' aceita somente números! \nConteúdo com erro : ${it}")
      }
    }
    def qtdAnt = (niveisAcoes.findAll{it.nivel < p_nivelAcao}.size() > 0) ? niveisAcoes.findAll{it.nivel < p_nivelAcao}.digitos.sum() : 0
    def nvAcao = niveisAcoes.find{it.nivel == p_nivelAcao}
    for(it in p_conteudo_acao){
      def aux = nvAcao.digitos - "$it".tamanho()
      if(aux < 0){
        suspender("\n[ERRO] O conteúdo do nível do ação informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvAcao.nivel}-${nvAcao.descricao}' aceita no máximo ${nvAcao.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      filtroListAcao.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
  }

  // se for algum modelo que utiliza o detalhamento mensal, mudar o tipo periodo para até o mês infomado no parametro.
  se(modelo in ["CLL","CLE","CLP","PM","PB"]) {
    p_tipoperiodo = "ATE"
  }

  periodoEmissao = ("${getMes(Integer.valueOf(p_mesIni?:1))} a ${getMes(Integer.valueOf(p_mesFim?:12))}").replaceAll('Marco','Março');

  // condições para verificar se existe uma segunda quebra.
  def isPrimeiraQuebra = false;
  def isSegundaQuebra = false;
  def isTerceiraQuebra = false;

  // trata o preenchimento dos dados da quebra no parametro do relatório
  switch ([p_quebra,p_segunda_quebra,p_terceira_quebra]) {
    case {it -> it[0] != '' && it[1] != '' && it[2] != ''}:
      isPrimeiraQuebra = true;
      isSegundaQuebra = true;
      isTerceiraQuebra = true; break;
    case {it -> it[0] != '' && it[1] != '' && it[2] == ''}:
      isPrimeiraQuebra = true;
    isSegundaQuebra = true; break;
    case {it -> it[0] == '' && it[1] != '' && it[2] != ''}:
      isPrimeiraQuebra = true;
      isSegundaQuebra = true;
      p_quebra = p_segunda_quebra;
      p_segunda_quebra = p_terceira_quebra;
      p_terceira_quebra = ''; break;
    case {it -> it[0] == '' && it[1] == '' && it[2] != ''}:
      isPrimeiraQuebra = true;
      p_quebra = p_terceira_quebra;
      p_terceira_quebra = ''; break;
    case {it -> it[0] != '' && it[1] == '' && it[2] != ''}:
      isPrimeiraQuebra = true;
      isSegundaQuebra = true;
      p_segunda_quebra = p_terceira_quebra;
      p_terceira_quebra = ''; break;
    case {it -> it[0] == '' && it[1] != '' && it[2] == ''}:
      isPrimeiraQuebra = true;
      p_quebra = p_segunda_quebra;
      p_segunda_quebra = ''; break;
    case {it -> it[0] != '' && it[1] == '' && it[2] == ''}:
      isPrimeiraQuebra = true; break;
  }

  if(isPrimeiraQuebra) {
    // case que trata a igualdade que os campos parametros possuem agora, visto que eles foram alterados no switch de preenchimento
    switch ([p_quebra, p_segunda_quebra, p_terceira_quebra,isPrimeiraQuebra,isSegundaQuebra,isTerceiraQuebra]) {
      case { it -> it[0] == it[1] && it[0] == it[2] }:
        isPrimeiraQuebra = true;
        isSegundaQuebra = false;
        isTerceiraQuebra = false;
        p_segunda_quebra = '';
        p_terceira_quebra = ''; break;
      case { it -> it[0] != it[1] && it[1] == it[2] }:
        isTerceiraQuebra = false;
        p_terceira_quebra = ''; break;
      case { it -> it[0] == it[1] && it[1] != it[2] }:
        isPrimeiraQuebra = true;
        isSegundaQuebra = true;
        isTerceiraQuebra = false;
        p_terceira_quebra = ''; break;
    }
  }

  //montando dados para executar o filtro do organograma corretamente
  configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

  // pegando os ids das configurações do exercicio retornada pelo componente anterior
  idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
  idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

  // pegando as formatações das mascaras de configurações do sistema
  mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
  mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
  mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

  //? @CON-139257: Criada a possibilidade de demonstração do recurso com base no nível
  def mapRecursos = utilitarioCadastral.getRecursos(p_exercicio,"numero");
  def mapNiveisRecursos = utilitarioCadastral.getRecursosNiveis(p_exercicio);

  def maxNivelRecurso = (isRecursoByNivel ? (mapNiveisRecursos.isEmpty() ? 0 : mapNiveisRecursos.keySet().max()) : 0);
  def qtdDigitosAteNivel = (isRecursoByNivel ? (mapNiveisRecursos[p_demonstrarRecursoNivel.toInteger()]?.digitosAteNivel ?: 0) : 0);
  def totalDigitosMaxNivel = (isRecursoByNivel ? (mapNiveisRecursos[maxNivelRecurso]?.digitosAteNivel ?: 0) : 0);

  idOrganograma = idOrganograma.id;
  if(p_organograma){
    p_organograma = p_organograma.sort{it}
  }
  p_organograma_aux = "";
  arrayFilterOrgan = [];

  if(p_acao){
    p_acao = p_acao.sort{it}
  }
  p_acao_aux = "";
  arrayFilterAcao = [];

  mapRelRecursos = [:];
  if(p_quebra == "QRO" || p_segunda_quebra == "QRO" || p_terceira_quebra == "QRO"){

    filtroRelacionamentoRecurso = "recursoDestino.configuracao.id = $idRecurso.id and recursoOrigem.id > 0 and recursoDestino.id > 0"

    dadosRelacionamentoRecurso = Dados.contabilidade.v1.relacionamentoRecurso.busca(criterio: filtroRelacionamentoRecurso, campos: "recursoOrigem(numero, id, descricao), recursoDestino(id, numero, descricao)")

    percorrer(dadosRelacionamentoRecurso) { itemRelacionamentoRecurso ->
      if(!mapRelRecursos[itemRelacionamentoRecurso.recursoOrigem.numero]){
        mapRelRecursos[itemRelacionamentoRecurso.recursoOrigem.numero] = [recursoDestino: itemRelacionamentoRecurso.recursoDestino.numero]
      }
    }

  }


  mapDespesa = [:];
  mapaBalanceteDespesa = [:];
  mapNaturezaDespesa = utilitarioCadastral.getNaturezasDespesaNiveis(p_exercicio);

  mapMarcadores = [:];
  if(p_loteMarcador){
    dadosMarcadores = Dados.contabilidade.v1.marcadores.busca(campos: "descricao, lote")
    percorrer(dadosMarcadores) { itemMarcadores ->
      mapMarcadores[itemMarcadores.descricao] = [lote: itemMarcadores.lote]
    }
  }

  // Despesas Orçamentárias
  se(p_demonstrarDespesas in ["O","A"]) {

    listaEntidades = [];

    // Fonte de entidades
    fonteEntidades = Dados.contabilidade.v1.entidades;

    //? @CON-132744: Alterada fonte de dados, para utilizar a fonte despesa exercicio
    // Fonte de movimentacao contábil da despesa
    fonteMovContDespesa = Dados.contabilidade.v1.movimentacaoContabilDespesaExercicio;
    camposMovContDespesa = "tipoRegistro, despesa.id, mes, valorEmpenhadoAnulado, valorLiquidadoAnulado, valorBaixadoAnulado, valorRetidoAnulado, marcadorEmpenho, entidade(id,nome), naturezaDespesa(id,nivel,numero,tipo,descricao), naturezaDespesaEmpenho(id,numero,descricao,tipo,nivel), despesa(id,marcadores,numero), despesa.natureza(numero,descricao), "
    camposMovContDespesa += "despesa.acao(numero,descricao), despesa.organograma(nivel,numero,descricao), despesa.organograma.organogramaPai(numero,descricao, organogramaPai(numero,descricao, organogramaPai(numero,descricao))), despesa.funcao(numero,descricao), despesa.subfuncao(numero,descricao), despesa.programa(numero,descricao),"
    camposMovContDespesa += "recursoDespesa(id,numero,descricao,superavitFinanceiro,marcadores,configuracao.id), recursoEmpenho(id,numero,descricao,superavitFinanceiro)"

    //? @CON-132744: Alterada fonte de dados, para utilizar a fonte despesa exercicio
    // Fonte de balancete de despesa
    //? CON-140147: tentamos reduzir esses campos (eles não são lidos diretamente do resultado, só via
    //? mapDespesa/mapEmpenho), mas o corte quebrou o filtro de recurso e o de natureza para registros
    //? ORCAMENTO (sem empenho associado) — revertido para a versão original por segurança.
    camposMovBalDespesa = "entidade(id,nome), empenho.natureza(numero,descricao), despesa.organograma(numero,descricao), despesa(organograma(nivel, numero, descricao, organogramaPai(numero, descricao, organogramaPai(numero, descricao, organogramaPai(numero, descricao))))), despesa.funcao(numero,descricao), despesa.subfuncao(numero,descricao), despesa.programa(numero,descricao), despesa.acao(numero,descricao), despesa.natureza(numero,descricao), exercicio.ano, empenho.exercicio.ano,"
    camposMovBalDespesa += "despesa.numero, recurso(id,numero,descricao,marcadores,lotesMarcadores, superavitFinanceiro), despesa(marcadores,lotesMarcadores), empenho(marcadores,lotesMarcadores), valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago, valorBloqueado, mes, tipoRegistro, despesa.natureza.nivel, empenho.recursoVinculo.recurso(id,numero,descricao,superavitFinanceiro),"
    camposMovBalDespesa += "empenho.recursoVinculoDetalhamento.recurso(id,numero,descricao,marcadores,lotesMarcadores,superavitFinanceiro), despesa.id, empenho.id "
    ordenacaoBalDespesa = "entidade.id asc";

    // Filtros
    paramExercicio = [ "exercicio": p_exercicio ]
    criterioMovBalDespesa = "exercicio.ano = $p_exercicio";
    criterioMovContDespesa = "exercicio.ano = $p_exercicio";
    criterioProgramacaoFinanceira = "despesa.loa.exercicio.ano = $p_exercicio"

    if(p_entidadeId) {
      p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("");
      criterioProgramacaoFinanceira += " and despesa.entidade.id in ($p_entidadeId)"
      filtroEntidades = "id in ($p_entidadeId)";
    }else{
      filtroEntidades = "id != 0";
    }

    dadosEntidades = fonteEntidades.busca(campos: "id", criterio: filtroEntidades)

    for(itemEntidades in dadosEntidades) {
      listaEntidades << itemEntidades.id
    }

    if(p_numeroDespesa) {
      p_numeroDespesa = ("" + p_numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
      criterioMovBalDespesa += " and despesa.numero in ($p_numeroDespesa)";
      criterioMovContDespesa += " and despesa.numero in ($p_numeroDespesa)";
      criterioProgramacaoFinanceira += " and despesa.numero in ($p_numeroDespesa)"
    }
    def filtroRecursoBalMovDesp = [] //? Por performance, eu tinha percebido que era um filtro OR joguei dentro de uma lista e busquei com o filtro AND
    def filtroRecursoBalDespStr = ""
    if(p_recurso) {
      p_recurso = ("" + p_recurso).expressao(~/[\[\]]/).substituirPor("");
      p_recurso = Caracteres.substituir(p_recurso,",","',")
      p_recurso = Caracteres.substituir(p_recurso," ","'")
      filtroRecursoBalMovDesp << " and recurso.numero in ('$p_recurso')"
      filtroRecursoBalMovDesp << " and empenho.recursoDetalhamento.numero in ('$p_recurso')"
      //? CON-140147: a visão "Recurso (Executado)" (p_visao == "RE") exibe/agrupa pelo recurso vinculado do
      //? empenho (empenho.recursoVinculoDetalhamento.recurso.numero ou empenho.recursoVinculo.recurso.numero),
      //? não pelos campos acima. Sem esse filtro, um recurso com vínculo (ex.: FUNDEB Complementação da
      //? União) aparece no relatório sem filtro, mas some quando filtrado por Recurso.
      //? Aplicado só na fonte "Exercicio" (filtroRecursoBalDespStr) - a fonte antiga (filtroRecursoBalMovDesp)
      //? rejeitou esses caminhos como filtro ("verifique os filtros e ordenações informados"), então não
      //? adicionamos aqui para não quebrar o caminho das entidades em flagFiltroEntidadeRecurso.
      filtroRecursoBalDespStr += " and (recurso.numero in ('$p_recurso') or empenho.recursoDetalhamento.numero in ('$p_recurso') or empenho.recursoVinculoDetalhamento.recurso.numero in ('$p_recurso') or empenho.recursoVinculo.recurso.numero in ('$p_recurso'))";
      criterioMovContDespesa += " and (recursoDespesa.numero in ('$p_recurso') or recursoEmpenho.numero in ('$p_recurso'))";
      criterioProgramacaoFinanceira += " and recurso.numero in ('$p_recurso')"
    }

    if(p_tipoRecurso == "ORDINARIO") {
      criterioMovBalDespesa += " and (recurso.tipo = 'ORDINARIO' or empenho.recursoDetalhamento.tipo = 'ORDINARIO')";
      criterioMovContDespesa += " and (recursoDespesa.tipo = 'ORDINARIO' or recursoEmpenho.tipo = 'ORDINARIO')";
      criterioProgramacaoFinanceira += " and recurso.tipo = 'ORDINARIO'"
    }else if(p_tipoRecurso == "VINCULADO") {
      criterioMovBalDespesa += " and (recurso.tipo = 'VINCULADO' or empenho.recursoDetalhamento.tipo = 'VINCULADO')";
      criterioMovContDespesa += " and (recursoDespesa.tipo = 'VINCULADO' or recursoEmpenho.tipo = 'VINCULADO')";
      criterioProgramacaoFinanceira += " and recurso.tipo = 'VINCULADO'"
    }

    if(p_categoriaRecurso == "PRINCIPAL") {
      criterioMovBalDespesa += " and (recurso.superavitFinanceiro = false and empenho.recursoDetalhamento.superavitFinanceiro = false)";
    }else if(p_categoriaRecurso == "SUPERAVIT") {
      criterioMovBalDespesa += " and (recurso.superavitFinanceiro = true or empenho.recursoDetalhamento.superavitFinanceiro = true)";
    }

    if(p_conteudo_nivel.size() > 0) {
      criterioMovBalDespesa += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')} or ${filtroList.collect{"empenho.recursoDetalhamento.${it}"}.join(' or ')})"
      criterioMovContDespesa += " and (${filtroList.collect{"recursoDespesa.${it}"}.join(' or ')} or ${filtroList.collect{"recursoEmpenho.${it}"}.join(' or ')})"
      criterioProgramacaoFinanceira += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')})"
    }

    if(p_conteudo_organograma.size() > 0) {
      criterioMovBalDespesa += " and (${filtroListOrg.collect{"despesa.organograma.${it}"}.join(' or ')})"
      criterioMovContDespesa += " and (${filtroListOrg.collect{"despesa.organograma.${it}"}.join(' or ')})"
      criterioProgramacaoFinanceira += " and (${filtroListOrg.collect{"despesa.organograma.${it}"}.join(' or ')})"
    }

    if(p_conteudo_acao.size() > 0) {
      criterioMovBalDespesa += " and (${filtroListAcao.collect{"despesa.acao.${it}"}.join(' or ')})"
      criterioMovContDespesa += " and (${filtroListAcao.collect{"despesa.acao.${it}"}.join(' or ')})"
      criterioProgramacaoFinanceira += " and (${filtroListAcao.collect{"despesa.acao.${it}"}.join(' or ')})"
    }

    if(p_organograma) {
      criterioMovBalDespesa += " and (";
      criterioMovContDespesa += " and (";
      criterioProgramacaoFinanceira += " and (";
      for(item in p_organograma){
        if(p_organograma_aux != ""){p_organograma_aux += ","}
        p_organograma_aux += "'$item'"
      }

      fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
      camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
      criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"

      //percorre a fonte de organogramas para identificar o numero formatado
      def index = 0
      for(configOrganograma in fonteConfigOrganograma.busca(campos: camposConfigOrganograma, criterio: criterioConfigOrganograma, ordenacao:"numero asc")){
        for(item in p_organograma){
          if(configOrganograma.numero == item){
            numOrganograma = configOrganograma.numeroFormatadoReduzido;
            o =  Caracteres.substituir(numOrganograma,".", "");
            if(index == 0){
              arrayFilterOrgan << "$o"
              criterioMovBalDespesa += "despesa.organograma.numero like '$o%'";
              criterioMovContDespesa += "despesa.organograma.numero like '$o%'";
              criterioProgramacaoFinanceira += "despesa.organograma.numero like '$o%'";
            }else{
              arrayFilterOrgan << "$o"
              criterioMovBalDespesa +=" or despesa.organograma.numero like '$o%'";
              criterioMovContDespesa +=" or despesa.organograma.numero like '$o%'";
              criterioProgramacaoFinanceira +=" or despesa.organograma.numero like '$o%'"
            }
            break;
          }
          index++
        }
      }
      criterioMovBalDespesa += ")";
      criterioMovContDespesa += ")";
      criterioProgramacaoFinanceira += ")"
    }

    if(p_acao) {
      criterioMovBalDespesa += " and (";
      criterioMovContDespesa += " and (";
      criterioProgramacaoFinanceira += " and (";
      for(item in p_acao){
        if(p_acao_aux != ""){p_acao_aux += ","}
        p_acao_aux += "'$item'"
      }

      fonteConfigAcao = Dados.contabilidade.v1.acoes;
      camposConfigAcao = "configuracaoAcao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
      criterioConfigAcao = "configuracao.id = $idConfigAcao and numero in ($p_acao_aux)"

      //percorre a fonte de ações para identificar o numero formatado
      def index = 0
      for(configAcao in fonteConfigAcao.busca(campos: camposConfigAcao, criterio: criterioConfigAcao, ordenacao: "numero asc")){
        for(item in p_acao){
          if(configAcao.numero == item){
            numAcao = configAcao.numeroFormatadoReduzido;
            o =  Caracteres.substituir(numAcao,".", "");
            if(index == 0){
              arrayFilterOrgan << "$o"
              criterioMovBalDespesa += "despesa.acao.numero like '$o%'";
              criterioMovContDespesa += "despesa.acao.numero like '$o%'";
              criterioProgramacaoFinanceira += "despesa.acao.numero like '$o%'";
            }else{
              arrayFilterOrgan << "$o"
              criterioMovBalDespesa +=" or despesa.acao.numero like '$o%'";
              criterioMovContDespesa +=" or despesa.acao.numero like '$o%'";
              criterioProgramacaoFinanceira +=" or despesa.acao.numero like '$o%'"
            }
            break;
          }
          index++
        }
      }
      criterioMovBalDespesa += ")";
      criterioMovContDespesa += ")";
      criterioProgramacaoFinanceira += ")"
    }

    if(p_funcao) {
      p_funcao = ("" + p_funcao).expressao(~/[\[\]]/).substituirPor("");
      criterioMovBalDespesa += " and despesa.funcao.id in ($p_funcao)";
      criterioMovContDespesa += " and despesa.funcao.id in ($p_funcao)";
      criterioProgramacaoFinanceira += " and despesa.funcao.id in ($p_funcao)"
    }

    if(p_subfuncao) {
      p_subfuncao = ("" + p_subfuncao).expressao(~/[\[\]]/).substituirPor("");
      criterioMovBalDespesa += " and despesa.subfuncao.id in ($p_subfuncao)";
      criterioMovContDespesa += " and despesa.subfuncao.id in ($p_subfuncao)";
      criterioProgramacaoFinanceira += " and despesa.subfuncao.id in ($p_subfuncao)"
    }

    if(p_programa) {
      p_programa = ("" + p_programa).expressao(~/[\[\]]/).substituirPor("");
      criterioMovBalDespesa += " and despesa.programa.id in ($p_programa)";
      criterioMovContDespesa += " and despesa.programa.id in ($p_programa)";
      criterioProgramacaoFinanceira += " and despesa.programa.id in ($p_programa)"
    }

    def filtroNaturezaBalDesp = [];
    def filtroNaturezaBalDespStr = ""
    if(p_natureza) {
      natureza = p_natureza.replace("?", "_").split(",");
      filtroNaturezaBalDespStr += " and (";
      criterioMovContDespesa += " and (";
      criterioProgramacaoFinanceira += " and ("
      index = 0
      for(item in natureza) {
        if(index == 0){
          filtroNaturezaBalDesp << " and despesa.natureza.numero like '$item%'"
          filtroNaturezaBalDesp << " and empenho.natureza.numero like '$item%'"
          filtroNaturezaBalDespStr += "despesa.natureza.numero like '$item%' or empenho.natureza.numero like '$item%'";
          criterioMovContDespesa += "naturezaDespesa.numero like '$item%' or naturezaDespesaEmpenho.numero like '$item%'";
          criterioProgramacaoFinanceira += "despesa.natureza.numero like '$item%'"
        }else{
          filtroNaturezaBalDesp << " and despesa.natureza.numero like '$item%'"
          filtroNaturezaBalDesp << " and empenho.natureza.numero like '$item%'"
          filtroNaturezaBalDespStr +=" or despesa.natureza.numero like '$item%' or empenho.natureza.numero like '$item%'";
          criterioMovContDespesa +=" or naturezaDespesa.numero like '$item%' or naturezaDespesaEmpenho.numero like '$item%'";
          criterioProgramacaoFinanceira +=" or despesa.natureza.numero like '$item%'"
        }
        index++;
      }
      filtroNaturezaBalDespStr += ")";
      criterioMovContDespesa += ")";
      criterioProgramacaoFinanceira += ")"
    }

    //Busca somente os valores Anulados
    criterioMovContDespesa += " and (valorEmpenhadoAnulado > 0 or valorLiquidadoAnulado > 0 or valorBaixadoAnulado > 0)"

    if(modelo in ["PM","PB"] == false) {

      for(entidade in listaEntidades) {

        //* Busca os dados cadastrais da despesa, alimentando o mapDespesa
        getDadosDespesa(p_exercicio,entidade);

        criteriosMovBalDespesaEntidade = criterioMovBalDespesa.concat(" and entidade.id in ($entidade)");
        criterioMovContDespesaEntidade = criterioMovContDespesa.concat(" and entidade.id in ($entidade)");

        for(mes in 1..(p_mesFim.toInteger())) {
          criteriosMovBalDespesaEntidadeMes = criteriosMovBalDespesaEntidade.concat(" and mes = $mes")
          criterioMovContDespesaEntidadeMes = criterioMovContDespesaEntidade.concat(" and mes = $mes")

          if(modelo in ["CLE","CLL","CLP"] == false) {

            if(isMovContabilDespesa) {

              dadosMovContDespesa = fonteMovContDespesa.busca(campos: camposMovContDespesa,
                                                              criterio: criterioMovContDespesaEntidadeMes,
                                                              parametros: paramExercicio);

              for(movDespesa in dadosMovContDespesa) {

                if(movDespesa.recursoDespesa.configuracao.id != idRecurso.id) { continue; }
                if(mapDespesa[movDespesa.despesa.id] == null){ continue; }

                //descarta os registros SINTETICOS
                if(p_visao == "NPO"){
                  if(movDespesa.naturezaDespesa.numero != movDespesa.despesa.natureza.numero) { continue };
                }else{
                  if(movDespesa.naturezaDespesa.nivel != movDespesa.naturezaDespesaEmpenho.nivel) { continue };
                }

                if(p_categoriaRecurso == "PRINCIPAL") {
                  if(movDespesa.recursoDespesa.superavitFinanceiro || movDespesa.recursoEmpenho.superavitFinanceiro ) { continue };
                }else if(p_categoriaRecurso == "SUPERAVIT") {
                  if(movDespesa.recursoDespesa.superavitFinanceiro == false && movDespesa.recursoEmpenho.superavitFinanceiro == false ) { continue };
                }

                mes                   = movDespesa.mes;
                entidadeNumero        = movDespesa.entidade.id;
                entidadeDespesa       = movDespesa.entidade.nome;
                numDespesa            = movDespesa.despesa.numero;
                if(movDespesa.despesa.organograma.nivel == 2){
                  numOrganograma        = "";
                  descOrganograma       = "";
                  numOrganogramaPai     = "";
                  descOrganogramaPai    = "";
                  numOrganogramaTerceiro  = movDespesa.despesa.organograma.numero;
                  descOrganogramaTerceiro = movDespesa.despesa.organograma.descricao;
                  numOrganogramaQuarto    = movDespesa.despesa.organograma.organogramaPai.numero;
                  descOrganogramaQuarto   = movDespesa.despesa.organograma.organogramaPai.descricao;
                }else if(movDespesa.despesa.organograma.nivel == 3){
                  numOrganograma        = "";
                  descOrganograma       = "";
                  numOrganogramaPai     = movDespesa.despesa.organograma.numero;
                  descOrganogramaPai    = movDespesa.despesa.organograma.descricao;
                  numOrganogramaTerceiro  = movDespesa.despesa.organograma.organogramaPai.numero;
                  descOrganogramaTerceiro = movDespesa.despesa.organograma.organogramaPai.descricao;
                  numOrganogramaQuarto    = movDespesa.despesa.organograma.organogramaPai.organogramaPai.numero;
                  descOrganogramaQuarto   = movDespesa.despesa.organograma.organogramaPai.organogramaPai.descricao;
                }else if(movDespesa.despesa.organograma.nivel == 4){
                  numOrganograma        = movDespesa.despesa.organograma.numero;
                  descOrganograma       = movDespesa.despesa.organograma.descricao;
                  numOrganogramaPai     = movDespesa.despesa.organograma.organogramaPai.numero;
                  descOrganogramaPai    = movDespesa.despesa.organograma.organogramaPai.descricao;
                  numOrganogramaTerceiro  = movDespesa.despesa.organograma.organogramaPai.organogramaPai.numero;
                  descOrganogramaTerceiro = movDespesa.despesa.organograma.organogramaPai.organogramaPai.descricao;
                  numOrganogramaQuarto    = movDespesa.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.numero;
                  descOrganogramaQuarto   = movDespesa.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.descricao;
                }
                numFuncao             = movDespesa.despesa.funcao.numero;
                descFuncao            = movDespesa.despesa.funcao.descricao;
                numSubFuncao          = movDespesa.despesa.subfuncao.numero;
                descSubFuncao         = movDespesa.despesa.subfuncao.descricao;
                numPrograma           = movDespesa.despesa.programa.numero;
                descPrograma          = movDespesa.despesa.programa.descricao;
                numAcao               = movDespesa.despesa.acao.numero;
                descAcao              = movDespesa.despesa.acao.descricao;
                numNatureza           = movDespesa.naturezaDespesa.numero;
                descricaoNatureza     = movDespesa.despesa.natureza.descricao

                numRecurso            = movDespesa.recursoDespesa.numero;
                recursoSuperavit      = movDespesa.recursoDespesa.superavitFinanceiro;
                descRecurso           = ((recursoSuperavit == true ? "(SF) - " : "" ) + movDespesa.recursoDespesa.descricao);
                numRecursoExecutado   = (movDespesa?.recursoEmpenho?.numero?: movDespesa.recursoDespesa.numero);
                recursoExecutadoSuperavit = (movDespesa?.recursoEmpenho?.superavitFinanceiro?: movDespesa.recursoDespesa.superavitFinanceiro);
                descRecursoExecutado  = ((recursoExecutadoSuperavit == true ? "(SF) - " : "" ) + (movDespesa.recursoEmpenho?.descricao?: movDespesa.recursoDespesa.descricao));

                valorEmpenhadoAnulado = movDespesa.valorEmpenhadoAnulado?:0.0;
                valorLiquidadoAnulado = movDespesa.valorLiquidadoAnulado?:0.0;
                valorBaixadoAnulado   = movDespesa.valorBaixadoAnulado?:0.0;
                valorRetidoAnulado    = movDespesa.valorRetidoAnulado?:0.0;

                if(p_tipoperiodo == "NO" && (mes.toInteger() < p_mesIni.toInteger())) {
                  valorEmpenhadoAnulado = 0.0;
                  valorLiquidadoAnulado = 0.0;
                  valorBaixadoAnulado   = 0.0;
                  valorRetidoAnulado    = 0.0;
                }

                valorPrevisto   = 0;
                valorAtualizado = 0;
                valorEmpenhado  = 0;
                valorLiquidado  = 0;
                valorPago       = 0;
                valorBloqueado  = 0;
                valorProgramado = 0;

                hasValor = (valorEmpenhadoAnulado != 0 || valorLiquidadoAnulado != 0 || valorBaixadoAnulado != 0 || valorRetidoAnulado != 0)

                if(hasValor && (p_quebra == "QO_N2" || p_visao == "O_N2") && numOrganogramaTerceiro == ""){
                  numOrganogramaTerceiro = numOrganogramaQuarto?:"";
                  numOrganogramaTerceiro = descOrganogramaQuarto?:"";
                }else if(hasValor && (p_quebra == "QO_N3" || p_visao == "O_N3") && numOrganogramaPai == ""){
                  numOrganogramaPai = numOrganogramaTerceiro?:numOrganogramaQuarto?:"";
                  descOrganogramaPai = descOrganogramaTerceiro?:descOrganogramaQuarto?:"";
                }else if(hasValor && (p_quebra == "QO_N4" || p_visao == "O_N4") && numOrganograma == ""){
                  numOrganograma = numOrganogramaPai?:numOrganogramaTerceiro?:numOrganogramaQuarto?:"";
                  descOrganograma = descOrganogramaPai?:descOrganogramaTerceiro?:descOrganogramaQuarto?:"";
                }

                if(p_visao == "NPE" || p_quebra == "QNPE"){
                  numNatureza = movDespesa.naturezaDespesaEmpenho.numero;
                  descricaoNatureza = movDespesa.naturezaDespesaEmpenho.descricao;
                }else if(p_quebra == "QNPO"){
                  break; // quando for natureza do orçamento não precisamos calcular nada nessa fonte.
                }

                if(p_visao == "RE"){
                  numRecurso = movDespesa.recursoEmpenho.numero;
                  recursoSuperavit = movDespesa.recursoEmpenho.superavitFinanceiro;
                  descRecurso = ((recursoSuperavit == true ? "(SF) - " : "" ) + movDespesa.recursoEmpenho.descricao);
                }

                //? @CON-139257: Regra para demonstração do recurso com base no nível
                if(isRecursoByNivel) {
                  numRecurso = numRecurso.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
                  descRecurso = ((recursoSuperavit == true ? "(SF) - " : "" ) + (mapRecursos[numRecurso]?.descricao?:" "));

                  numRecursoExecutado = numRecursoExecutado.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
                  descRecursoExecutado  = ((recursoExecutadoSuperavit == true ? "(SF) - " : "" ) + (mapRecursos[numRecursoExecutado]?.descricao?:" "));
                }

                nivelNatureza = (mapNaturezaDespesa[movDespesa.naturezaDespesaEmpenho.id] ? mapNaturezaDespesa[movDespesa.naturezaDespesaEmpenho.id].nivel : (mapNaturezaDespesa[movDespesa.naturezaDespesa.id] ? mapNaturezaDespesa[movDespesa.naturezaDespesa.id].nivel : ""));
                objNaturezaNiveis = (mapNaturezaDespesa[movDespesa.naturezaDespesaEmpenho.id]?:mapNaturezaDespesa[movDespesa.naturezaDespesa.id]);
                dadosNaturezaNivel = getNaturezaNivelAnterior(nivelNatureza, objNaturezaNiveis);

                param = [
                  entidadeNumero          : entidadeNumero,
                  entidadeDespesa         : entidadeDespesa,
                  numDespesa              : numDespesa,
                  numOrganograma          : numOrganograma,
                  descOrganograma         : descOrganograma,
                  numOrganogramaPai       : numOrganogramaPai,
                  descOrganogramaPai      : descOrganogramaPai,
                  numOrganogramaTerceiro  : numOrganogramaTerceiro,
                  descOrganogramaTerceiro : descOrganogramaTerceiro,
                  numOrganogramaQuarto    : numOrganogramaQuarto,
                  descOrganogramaQuarto   : descOrganogramaQuarto,
                  numFuncao               : numFuncao,
                  descFuncao              : descFuncao,
                  numSubFuncao            : numSubFuncao,
                  descSubFuncao           : descSubFuncao,
                  numPrograma             : numPrograma,
                  descPrograma            : descPrograma,
                  numAcao                 : numAcao,
                  descAcao                : descAcao,
                  numNatureza             : numNatureza,
                  descricaoNatureza       : descricaoNatureza,
                  numNaturezaOrc          : numNatureza,
                  descricaoNaturezaOrc    : descricaoNatureza,
                  numRecurso              : numRecurso,
                  descRecurso             : descRecurso,
                  numRecursoExecutado     : numRecursoExecutado,
                  descRecursoExecutado    : descRecursoExecutado,
                  mascaraOrganograma      : mascaraOrganograma,
                  mascaraNaturezaDespesa  : mascaraNaturezaDespesa,
                  mascaraRecurso          : mascaraRecurso,
                  dadosNaturezaNivel      : dadosNaturezaNivel
                ]

                existeMarcador = "false"
                existeLote = "false"

                if(movDespesa.tipoRegistro == "ORCAMENTO"){
                  marcadoresRegistro = movDespesa.recursoDespesa.marcadores?:"";
                  lotesMarcadores = movDespesa.recursoDespesa.lotesMarcadores?:"";
                }else{
                  marcadoresRegistro = movDespesa.marcadorEmpenho?:"";
                  lotesMarcadores = mapMarcadores[movDespesa.marcadorEmpenho]?.lote?:"";
                }

                // marcadores
                if(marcadoresRegistro == "" && p_marcador != null){
                  continue;
                }else{
                  if(marcadoresRegistro != "" && p_marcador != null){
                    for(item2 in p_marcador){
                      item2 = item2.replace('(','\\(').replace(')','\\)')
                      if(marcadoresRegistro.expressao(~/$item2/).encontrouPadrao() == true){
                        existeMarcador = "true"; break;
                      }
                    }
                  }
                  // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâmetro)
                  if(p_marcador != null && existeMarcador == "false"){continue;}
                }

                // lotes marcadores
                if(lotesMarcadores == "" && p_loteMarcador != null){
                  continue;
                }else{
                  if(lotesMarcadores != "" && p_loteMarcador != null){
                    for(item2 in p_loteMarcador){
                      if(lotesMarcadores.expressao(~/$item2/).encontrouPadrao() == true){
                        existeLote = "true"; break;
                      }
                    }
                  }
                  // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâmetro)
                  if(p_loteMarcador != null && existeLote == "false"){continue;}
                }

                marcadoresRegistro = ( (modelo in ["DI","DA","BL"]) ? movDespesa.despesa?.marcadores?:"" : movDespesa.marcadorEmpenho?:"" );

                // Alimenta a quebra da listagem
                quebraChave = "";
                quebraDescricao = "";
                defquebra = defineQuebra(p_quebra,param);
                quebraChave = defquebra.quebra
                quebraDescricao = defquebra.descricao

                // segunda quebra
                segundaQuebraChave = "";
                segundaQuebraDescricao = "";
                if(isSegundaQuebra) {
                  defquebra = defineQuebra(p_segunda_quebra,param);
                  segundaQuebraChave = defquebra.quebra
                  segundaQuebraDescricao = defquebra.descricao
                }

                // terceira quebra
                terceiraQuebraChave = "";
                terceiraQuebraDescricao = "";
                if(isTerceiraQuebra) {
                  defquebra = defineQuebra(p_terceira_quebra,param);
                  terceiraQuebraChave = defquebra.quebra
                  terceiraQuebraDescricao = defquebra.descricao
                }

                // Monta a chave da listagem de acordo com a visão escolhida
                switch(p_visao) {
                  case "O_N1":
                    numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma,numOrganogramaQuarto)
                    chave = [numero: numOrganogramaQuarto, descricao: descOrganogramaQuarto, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                  break; //O - Organograma Primeiro Nivel
                  case "O_N2":
                    numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma,numOrganogramaTerceiro)
                    chave = [numero: numOrganogramaTerceiro,descricao: descOrganogramaTerceiro, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                  break; //O - Organograma Segundo Nivel
                  case "O_N3":
                    numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma,numOrganogramaPai)
                    chave = [numero: numOrganogramaPai,descricao: descOrganogramaPai, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                  break; //O - Organograma Terceiro Nivel
                  case "O_N4":
                    numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma,numOrganograma)
                    chave = [numero: numOrganograma,descricao: descOrganograma, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                  break; //O - Organograma Quarto Nivel
                  case "F": chave = [numero: numFuncao, descricao: descFuncao, numeroFormatado: numFuncao, quebra: quebraChave, descricaoQuebra: quebraDescricao ]; break; //F - Função
                  case "S": chave = [numero: numSubFuncao, descricao: descSubFuncao, numeroFormatado: numSubFuncao, quebra: quebraChave, descricaoQuebra: quebraDescricao ]; break; //S - Subfunção
                  case "A2":
                    numAcao = extrairDigitosAcao(numAcao, 2)
                    if(mapAcoes[[numAcao]]){
                      numeroFormatadoAcoes = mapAcoes[[numAcao]].numeroFormatado
                      descAcoes = mapAcoes[[numAcao]].descricao;
                    }else{
                      numeroFormatadoAcoes = ""
                      descAcoes = ""
                    }
                    numeroFormatado = numeroFormatadoAcoes;
                    descAcao = descAcoes;
                    chave = [numero: numAcao, descricao: descAcao, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]; break; //A2 - Ação Nível 2
                  case "A3":
                    numeroFormatado = mapAcoes[[numAcao]].numeroFormatado;
                    chave = [numero: numAcao, descricao: descAcao, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]; break; //A3 - Ação Nível 3
                  case "P": chave = [numero: numPrograma, descricao: descPrograma, numeroFormatado: numPrograma, quebra: quebraChave, descricaoQuebra: quebraDescricao ]; break; //P - Programa
                  case "E": chave = [numero: entidadeNumero, descricao: entidadeDespesa, numeroFormatado: "", quebra: quebraChave, descricaoQuebra: quebraDescricao ]; break; //E - Entidade
                  case "NPO":
                    numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa,numNatureza)
                    chave = [numero: numNatureza, descricao: descricaoNatureza, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                  break; //NPO - Natureza da despesa (LOA)
                  case "NPE":
                    numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa,numNatureza)
                    chave = [numero: numNatureza, descricao: descricaoNatureza, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                  break; //NPE - Natureza da despesa (Executada)
                  case "RO":
                    numeroFormatado = utilitarios.formatarCampo(mascaraRecurso,numRecurso)
                    chave = [numero: numRecurso, descricao: descRecurso, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                  break; //RO  - Recurso (LOA)
                  case "RE":
                    numeroFormatado = utilitarios.formatarCampo(mascaraRecurso,numRecurso)
                    chave = [numero: numRecurso, descricao: descRecurso, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                  break; //RE  - Recurso (Executado)
                  case "ND_RLOA":
                    numeroFormatado = utilitarios.formatarCampo(mascaraRecurso,numRecurso)
                    chave = [ numero: Long.valueOf(numDespesa.toString() + numRecurso.toString().take(5)),
                              descricao: descRecurso,
                              numeroFormatado: (numDespesa + " - " + numeroFormatado),
                              quebra: quebraChave,
                              descricaoQuebra: quebraDescricao ]
                  break; // ND_RLOA  - Número despesa + Recurso (LOA)
                  case "M":
                    chave = [ numero: 0,
                              descricao: (marcadoresRegistro != "" ? marcadoresRegistro : "Sem marcador(es)"),
                              numeroFormatado: "",
                              quebra: quebraChave,
                              descricaoQuebra: quebraDescricao ];
                  break; // M - Marcador
                  case "QN4":
                    numeroNaturezaNivel = dadosNaturezaNivel.numeroNaturezaNivel4
                    descricaoNaturezaNivel = dadosNaturezaNivel.descricaoNaturezaNivel4
                    numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, numeroNaturezaNivel)
                    chave = [numero: numeroNaturezaNivel, descricao: descricaoNaturezaNivel, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                  break; // Natureza da despesa - Nível 4
                  case "QN3":
                    numeroNaturezaNivel = dadosNaturezaNivel.numeroNaturezaNivel3
                    descricaoNaturezaNivel = dadosNaturezaNivel.descricaoNaturezaNivel3
                    numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, numeroNaturezaNivel)
                    chave = [numero: numeroNaturezaNivel, descricao: descricaoNaturezaNivel, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                  break; // Natureza da despesa - Nível 3
                  case "QN2":
                    numeroNaturezaNivel = dadosNaturezaNivel.numeroNaturezaNivel2
                    descricaoNaturezaNivel = dadosNaturezaNivel.descricaoNaturezaNivel2
                    numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, numeroNaturezaNivel)
                    chave = [numero: numeroNaturezaNivel, descricao: descricaoNaturezaNivel, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                  break; // Natureza da despesa - Nível 2
                  case "QN1":
                    numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, dadosNaturezaNivel.numeroNaturezaNivel1)
                    chave = [numero: dadosNaturezaNivel.numeroNaturezaNivel1, descricao: dadosNaturezaNivel.descricaoNaturezaNivel1, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                  break; // Natureza da despesa - Nível 1
                }

                if(isSegundaQuebra){
                  chave << [ segundaQuebra: segundaQuebraChave, descricaoSegundaQuebra: segundaQuebraDescricao ]
                }
                if(isTerceiraQuebra){
                  chave << [ terceiraQuebra: terceiraQuebraChave, descricaoTerceiraQuebra: terceiraQuebraDescricao ]
                }

                chave << [ tipoRegistro: "ORCAMENTARIO" ]

                if(mapaBalanceteDespesa[chave]) {
                  mapaBalanceteDespesa[chave] << [
                    valorPrevisto        : mapaBalanceteDespesa[chave].valorPrevisto + valorPrevisto,
                    valorAtualizado      : mapaBalanceteDespesa[chave].valorAtualizado + valorPrevisto,
                    valorEmpenhado       : mapaBalanceteDespesa[chave].valorEmpenhado + valorEmpenhado,
                    valorLiquidado       : mapaBalanceteDespesa[chave].valorLiquidado + valorLiquidado,
                    valorPago            : mapaBalanceteDespesa[chave].valorPago + valorPago,
                    valorBloqueado       : mapaBalanceteDespesa[chave].valorBloqueado + valorBloqueado,
                    valorEmpenhadoAnulado: mapaBalanceteDespesa[chave].valorEmpenhadoAnulado + valorEmpenhadoAnulado,
                    valorLiquidadoAnulado: mapaBalanceteDespesa[chave].valorLiquidadoAnulado + valorLiquidadoAnulado,
                    valorBaixadoAnulado  : mapaBalanceteDespesa[chave].valorBaixadoAnulado + (valorBaixadoAnulado + valorRetidoAnulado),
                    valorProgramado      : mapaBalanceteDespesa[chave].valorProgramado + valorProgramado
                  ];
                }else{
                  mapaBalanceteDespesa[chave] = [
                    entidadeID           : entidadeNumero,
                    entidadeDespesa      : entidadeDespesa,
                    valorPrevisto        : 0,
                    valorAtualizado      : 0,
                    valorEmpenhado       : 0,
                    valorLiquidado       : 0,
                    valorPago            : 0,
                    valorBloqueado       : 0,
                    valorEmpenhadoAte    : 0,
                    valorLiquidadoAte    : 0,
                    valorPagoAte         : 0,
                    valorBloqueadoAte    : 0,
                    valorEmpenhadoAnulado: valorEmpenhadoAnulado,
                    valorLiquidadoAnulado: valorLiquidadoAnulado,
                    valorBaixadoAnulado  : (valorBaixadoAnulado + valorRetidoAnulado),
                    valorProgramado      : 0,
                    p_visao              : p_visao
                  ];
                }

              } //FIM PERCORRER MOVIMENTACAO CONTABIL DA DESPESA

            } // FIM DO isMovContabilDespesa

          } // FIM DO if modelo "CLE","CLL","CLP"


          if(isMovBalanceteMensalDespesa) {
            def dadosFonte = [:];

            //? CON-140147/CON-136846: consulta pela fonte mensal antiga (comprovadamente estável, sem o
            //? problema de timeout da fonte "Exercicio"). Extraída em closure para ser reaproveitada tanto
            //? pelas entidades já conhecidas como problemáticas (flagFiltroEntidadeRecurso) quanto pelo
            //? fallback automático abaixo, sem duplicar a lógica de filtro por recurso/natureza.
            def buscarBalanceteFonteAntigaCON140147 = {
              def lFiltroRecursoBalMovDesp = (filtroRecursoBalMovDesp.size() > 0 ? filtroRecursoBalMovDesp : [""]);
              def lFiltroNaturezaBalMovDesp = (filtroNaturezaBalDesp.size() > 0 ? filtroNaturezaBalDesp : [""]);
              for(filtroRec in lFiltroRecursoBalMovDesp){
                for(filtroND in lFiltroNaturezaBalMovDesp){//! CON-136846 estamos com problemas em uma entidade com o filtro empenho.recursoDetalhamento na nova fonte de dados, na antiga não ocorre o erro para não travar o cliente, vamos mudar de fonte neste filtro especifico.
                  def novoCriterio = "${criteriosMovBalDespesaEntidadeMes}${filtroRec}${filtroND}"//? CON-136846
                  fonteMovBalDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
                  fonteMovBalDespesa.busca(
                    campos: camposMovBalDespesa,
                    criterio: novoCriterio
                  ).each{
                    if(it?.id != null && !dadosFonte.containsKey(it.id)) {
                      dadosFonte[it.id] = it
                    }
                  }
                }
              }
            }

            if(flagFiltroEntidadeRecurso.contains(Integer.valueOf("${entidade}"))){
              buscarBalanceteFonteAntigaCON140147()
            }else{
              def novoCriterio = "${criteriosMovBalDespesaEntidadeMes}${filtroRecursoBalDespStr}${filtroNaturezaBalDespStr}"//? CON-136846
              try {
                fonteMovBalDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesaExercicio;
                fonteMovBalDespesa.busca(
                  campos: camposMovBalDespesa,
                  criterio: novoCriterio,
                  parametros: paramExercicio
                ).each{
                  if(it?.id != null && !dadosFonte.containsKey(it.id)) {
                    dadosFonte[it.id] = it
                  }
                }
              } catch (erroFonteExercicioCON140147) {
                //? CON-140147: se a fonte "Exercicio" falhar (ex.: timeout) para qualquer entidade/mês não
                //? mapeado ainda em flagFiltroEntidadeRecurso, cai automaticamente para a fonte mensal antiga
                //? em vez de derrubar o script inteiro. dadosFonte é limpo antes, para não ficar com resultado
                //? parcial de uma tentativa que falhou no meio.
                println "[CON-140147] Falha na fonte movimentacaoBalanceteMensalDespesaExercicio (entidade: ${entidade}, mes: ${mes}) - usando fonte mensal antiga como contingência. Motivo: ${erroFonteExercicioCON140147}"
                dadosFonte = [:];
                buscarBalanceteFonteAntigaCON140147()
              }
            }

            mapEmpenho = [:];
            dadosFonte = dadosFonte.values();
            camposEmpenhos = "natureza(id,numero,descricao), exercicio.ano, marcadores, lotesMarcadores, recursoVinculo.recurso(id,numero,descricao,superavitFinanceiro), recursoVinculoDetalhamento.recurso(id,numero,descricao,marcadores,superavitFinanceiro)"
            for(idsEmpenho in dadosFonte.collect{it?.empenho?.id}.findAll{it != null && it != 0}.toSet().collate(500)){
              empenhos = Dados.contabilidade.v1.empenhos.busca(criterio: "id in (${idsEmpenho.join(',')})", campos: camposEmpenhos)
              for(empenho in empenhos){
                mapEmpenho[empenho.id] = empenho;
              }
            }

            for(bDespesa in dadosFonte) {
              if(modelo in ["PM","PB"]){ break; }
              //desconsidera os Restos
              if(bDespesa.tipoRegistro == "EXECUCAO" && (mapEmpenho[bDespesa.empenho.id].exercicio.ano != p_exercicio)) {continue;}
              if(mapDespesa[bDespesa.despesa.id] == null){ continue; }

              mes                  = bDespesa.mes;
              chaveMes             = getMes(bDespesa.mes).toUpperCase()
              nivelDespesa         = mapDespesa[bDespesa.despesa.id].natureza.nivel;
              entidadeNumero       = bDespesa.entidade.id;
              entidadeDespesa      = bDespesa.entidade.nome;
              numDespesa           = mapDespesa[bDespesa.despesa.id].numero;
              numFuncao            = mapDespesa[bDespesa.despesa.id].funcao.numero;
              descFuncao           = mapDespesa[bDespesa.despesa.id].funcao.descricao;
              numSubFuncao         = mapDespesa[bDespesa.despesa.id].subfuncao.numero;
              descSubFuncao        = mapDespesa[bDespesa.despesa.id].subfuncao.descricao;
              numPrograma          = mapDespesa[bDespesa.despesa.id].programa.numero;
              descPrograma         = mapDespesa[bDespesa.despesa.id].programa.descricao;
              numAcao              = mapDespesa[bDespesa.despesa.id].acao.numero;
              descAcao             = mapDespesa[bDespesa.despesa.id].acao.descricao;
              numNatureza          = mapDespesa[bDespesa.despesa.id].natureza.numero;
              descricaoNatureza    = mapDespesa[bDespesa.despesa.id].natureza.descricao
              numNaturezaOrc       = mapDespesa[bDespesa.despesa.id].natureza.numero;
              descricaoNaturezaOrc = mapDespesa[bDespesa.despesa.id].natureza.descricao;

              numRecurso           = bDespesa.recurso.numero;
              recursoSuperavit     = bDespesa.recurso.superavitFinanceiro;
              descRecurso          = ((recursoSuperavit == true ? "(SF) - " : "" ) + bDespesa.recurso.descricao);
              numRecursoExecutado  = (mapEmpenho[bDespesa.empenho.id]?.recursoVinculoDetalhamento?.recurso?.numero?: mapEmpenho[bDespesa.empenho.id]?.recursoVinculo?.recurso?.numero?: bDespesa.recurso.numero);
              recursoExecutadoSuperavit = (mapEmpenho[bDespesa.empenho.id]?.recursoVinculoDetalhamento?.recurso?.superavitFinanceiro?: mapEmpenho[bDespesa.empenho.id]?.recursoVinculo?.recurso?.superavitFinanceiro?: bDespesa.recurso.superavitFinanceiro);
              descRecursoExecutado = ((recursoExecutadoSuperavit == true ? "(SF) - " : "" ) + (mapEmpenho[bDespesa.empenho.id]?.recursoVinculoDetalhamento?.recurso?.descricao?: mapEmpenho[bDespesa.empenho.id]?.recursoVinculo?.recurso?.descricao?: bDespesa.recurso.descricao));

              valorPrevisto        = bDespesa.valorPrevisto?:0.0;
              valorAlteracao       = bDespesa.valorAlteracao?:0.0;
              valorEmpenhado       = bDespesa.valorEmpenhado?:0.0;
              valorLiquidado       = bDespesa.valorLiquidado?:0.0;
              valorBloqueado       = bDespesa.valorBloqueado?:0.0;
              valorPago            = bDespesa.valorPago?:0.0;
              valorEmpenhadoAte    = bDespesa.valorEmpenhado?:0.0;
              valorLiquidadoAte    = bDespesa.valorLiquidado?:0.0;
              valorBloqueadoAte    = bDespesa.valorBloqueado?:0.0;
              valorPagoAte         = bDespesa.valorPago?:0.0;

              if(mapDespesa[bDespesa.despesa.id].organograma.nivel == 2){
                numOrganograma       = "";
                descOrganograma      = "";
                numOrganogramaPai    = "";
                descOrganogramaPai   = "";
                numOrganogramaTerceiro  = mapDespesa[bDespesa.despesa.id].organograma.numero;
                descOrganogramaTerceiro = mapDespesa[bDespesa.despesa.id].organograma.descricao;
                numOrganogramaQuarto    = mapDespesa[bDespesa.despesa.id].organograma.organogramaPai.numero;
                descOrganogramaQuarto   = mapDespesa[bDespesa.despesa.id].organograma.organogramaPai.descricao;
              }else if(mapDespesa[bDespesa.despesa.id].organograma.nivel == 3){
                numOrganograma       = "";
                descOrganograma      = "";
                numOrganogramaPai    = mapDespesa[bDespesa.despesa.id].organograma.numero;
                descOrganogramaPai   = mapDespesa[bDespesa.despesa.id].organograma.descricao;
                numOrganogramaTerceiro  = mapDespesa[bDespesa.despesa.id].organograma.organogramaPai.numero;
                descOrganogramaTerceiro = mapDespesa[bDespesa.despesa.id].organograma.organogramaPai.descricao;
                numOrganogramaQuarto    = mapDespesa[bDespesa.despesa.id].organograma.organogramaPai.organogramaPai.numero;
                descOrganogramaQuarto   = mapDespesa[bDespesa.despesa.id].organograma.organogramaPai.organogramaPai.descricao;
              }else if(mapDespesa[bDespesa.despesa.id].organograma.nivel == 4){
                numOrganograma       = mapDespesa[bDespesa.despesa.id].organograma.numero;
                descOrganograma      = mapDespesa[bDespesa.despesa.id].organograma.descricao;
                numOrganogramaPai    = mapDespesa[bDespesa.despesa.id].organograma.organogramaPai.numero;
                descOrganogramaPai   = mapDespesa[bDespesa.despesa.id].organograma.organogramaPai.descricao;
                numOrganogramaTerceiro  = mapDespesa[bDespesa.despesa.id].organograma.organogramaPai.organogramaPai.numero;
                descOrganogramaTerceiro = mapDespesa[bDespesa.despesa.id].organograma.organogramaPai.organogramaPai.descricao;
                numOrganogramaQuarto    = mapDespesa[bDespesa.despesa.id].organograma.organogramaPai.organogramaPai.organogramaPai.numero;
                descOrganogramaQuarto   = mapDespesa[bDespesa.despesa.id].organograma.organogramaPai.organogramaPai.organogramaPai.descricao;
              }

              hasValor = ((modelo in ["DI"] && valorPrevisto != 0) || (modelo in ["DA"] && (valorPrevisto != 0 || valorAlteracao != 0)) || (modelo in ["CLE","EMP"] && valorEmpenhado != 0) ||
                          (modelo in ["CLL","LIQ"] && valorLiquidado != 0) || (modelo in ["CLP","PAGO"] && valorPago != 0) || (modelo in ["BL"] && valorBloqueado != 0) ||
                          (modelo in ["SD","ES","EA","SDP"] && (valorPrevisto != 0 || valorAlteracao != 0 || valorEmpenhado != 0 || valorLiquidado != 0 || valorPago != 0 || valorBloqueado != 0)))

              if(hasValor && (p_quebra == "QO_N2" || p_visao == "O_N2") && numOrganogramaTerceiro == ""){
                numOrganogramaTerceiro = numOrganogramaQuarto?:"";
                numOrganogramaTerceiro = descOrganogramaQuarto?:"";
              }else if(hasValor && (p_quebra == "QO_N3" || p_visao == "O_N3") && numOrganogramaPai == ""){
                numOrganogramaPai = numOrganogramaTerceiro?:numOrganogramaQuarto?:"";
                descOrganogramaPai = descOrganogramaTerceiro?:descOrganogramaQuarto?:"";
              }else if(hasValor && (p_quebra == "QO_N4" || p_visao == "O_N4") && numOrganograma == ""){
                numOrganograma = numOrganogramaPai?:numOrganogramaTerceiro?:numOrganogramaQuarto?:"";
                descOrganograma = descOrganogramaPai?:descOrganogramaTerceiro?:descOrganogramaQuarto?:"";
              }

              if(p_tipoperiodo == "NO" && (mes.toInteger() < p_mesIni.toInteger() ) ) {
                valorEmpenhado = 0.0;
                valorLiquidado = 0.0;
                valorBloqueado = 0.0;
                valorPago      = 0.0;
              }

              valorEmpenhadoAnulado = 0.0;
              valorLiquidadoAnulado = 0.0;
              valorBaixadoAnulado   = 0.0;
              valorProgramado       = 0.0;

              if(p_visao == "NPE" || p_quebra == "QNPE"){
                if(bDespesa.tipoRegistro == "ORCAMENTO"){
                  if(p_quebra == "QNPE"){continue; } // continuar para não mostrar as contas sinteticas dentro do relatório, visto que ele quebra por naturezas da despesa executadas
                  numNatureza = mapDespesa[bDespesa.despesa.id].natureza.numero;
                  descricaoNatureza = mapDespesa[bDespesa.despesa.id].natureza.descricao
                }else{
                  numNatureza = mapEmpenho[bDespesa.empenho.id].natureza.numero;
                  descricaoNatureza = mapEmpenho[bDespesa.empenho.id].natureza.descricao;
                }
              }else if(p_quebra == "QNPO" && bDespesa.tipoRegistro != "ORCAMENTO"){// quando for natureza orçada não pega movimentações de execução
                continue;
              }

              if(p_visao == "RE"){
                if(bDespesa.tipoRegistro != "ORCAMENTO"){
                  numRecurso = (mapEmpenho[bDespesa.empenho.id]?.recursoVinculoDetalhamento?.recurso?.numero?: mapEmpenho[bDespesa.empenho.id]?.recursoVinculo.recurso.numero);
                  recursoSuperavit = (mapEmpenho[bDespesa.empenho.id]?.recursoVinculoDetalhamento?.recurso?.superavitFinanceiro?: mapEmpenho[bDespesa.empenho.id].recursoVinculo.recurso.superavitFinanceiro);
                  descRecurso = ((recursoSuperavit == true ? "(SF) - " : "" ) + (mapEmpenho[bDespesa.empenho.id]?.recursoVinculoDetalhamento?.recurso?.descricao?: mapEmpenho[bDespesa.empenho.id].recursoVinculo.recurso.descricao));
                }
              }

              //? @CON-139257: Regra para demonstração do recurso com base no nível
              if(isRecursoByNivel) {
                numRecurso = numRecurso.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
                descRecurso = ((recursoSuperavit == true ? "(SF) - " : "" ) + (mapRecursos[numRecurso]?.descricao?:" "));

                numRecursoExecutado = numRecursoExecutado.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
                descRecursoExecutado  = ((recursoExecutadoSuperavit == true ? "(SF) - " : "" ) + (mapRecursos[numRecursoExecutado]?.descricao?:" "));
              }

              existeMarcador = "false"
              existeLote = "false"

              if(bDespesa.tipoRegistro == "ORCAMENTO"){
                marcadoresRegistro = bDespesa.recurso.marcadores?:"";
                lotesMarcadores = bDespesa.recurso.lotesMarcadores?:"";
                if(marcadoresRegistro == "") { marcadoresRegistro = mapDespesa[bDespesa.despesa.id]?.marcadores?:""; }
                if(lotesMarcadores == "") { lotesMarcadores = mapDespesa[bDespesa.despesa.id]?.lotesMarcadores?:""; }
              }else{
                marcadoresRegistro = mapEmpenho[bDespesa.empenho.id]?.marcadores?:"";
                lotesMarcadores = mapEmpenho[bDespesa.empenho.id]?.lotesMarcadores?:"";
              }

              // marcadores
              if(marcadoresRegistro == "" && p_marcador != null){
                continue;
              }else{
                if(marcadoresRegistro != "" && p_marcador != null){
                  for(item2 in p_marcador){
                    item2 = item2.replace('(','\\(').replace(')','\\)')
                    if(marcadoresRegistro.expressao(~/$item2/).encontrouPadrao() == true){
                      existeMarcador = "true"; break;
                    }
                  }
                }
                // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâmetro)
                if(p_marcador != null && existeMarcador == "false"){continue;}
              }

              // lotes marcadores
              if(lotesMarcadores == "" && p_loteMarcador != null){
                continue;
              }else{
                if(lotesMarcadores != "" && p_loteMarcador != null){
                  for(item2 in p_loteMarcador){
                    if(lotesMarcadores.expressao(~/$item2/).encontrouPadrao() == true){
                      existeLote = "true"; break;
                    }
                  }
                }
                // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâmetro)
                if(p_loteMarcador != null && existeLote == "false"){continue;}
              }

              marcadoresRegistro = ( (modelo in ["DI","DA","BL"]) ? mapDespesa[bDespesa.despesa.id]?.marcadores?:"" : mapEmpenho[bDespesa.empenho.id]?.marcadores?:"" );

              idNaturezaEmp = mapEmpenho[bDespesa.empenho.id]?.natureza?.id?:"";
              idNaturezaDesp = mapDespesa[bDespesa.despesa.id]?.natureza?.id?:"";
              nivelNatureza = (mapNaturezaDespesa[idNaturezaEmp] ? mapNaturezaDespesa[idNaturezaEmp].nivel : (mapNaturezaDespesa[idNaturezaDesp] ? mapNaturezaDespesa[idNaturezaDesp].nivel : ""));
              objNaturezaNiveis = (mapNaturezaDespesa[idNaturezaEmp]?:mapNaturezaDespesa[idNaturezaDesp]);
              dadosNaturezaNivel = getNaturezaNivelAnterior(nivelNatureza, objNaturezaNiveis);

              if(dadosNaturezaNivel.size() == 0) { continue; }

              param = [
                entidadeNumero          : entidadeNumero,
                entidadeDespesa         : entidadeDespesa,
                numDespesa              : numDespesa,
                numOrganograma          : numOrganograma,
                descOrganograma         : descOrganograma,
                numOrganogramaPai       : numOrganogramaPai,
                descOrganogramaPai      : descOrganogramaPai,
                numOrganogramaTerceiro  : numOrganogramaTerceiro,
                descOrganogramaTerceiro : descOrganogramaTerceiro,
                numOrganogramaQuarto    : numOrganogramaQuarto,
                descOrganogramaQuarto   : descOrganogramaQuarto,
                numFuncao               : numFuncao,
                descFuncao              : descFuncao,
                numSubFuncao            : numSubFuncao,
                descSubFuncao           : descSubFuncao,
                numPrograma             : numPrograma,
                descPrograma            : descPrograma,
                numAcao                 : numAcao,
                descAcao                : descAcao,
                numNatureza             : numNatureza,
                descricaoNatureza       : descricaoNatureza,
                numNaturezaOrc          : numNaturezaOrc,
                descricaoNaturezaOrc    : descricaoNaturezaOrc,
                numRecurso              : numRecurso,
                descRecurso             : descRecurso,
                numRecursoExecutado     : numRecursoExecutado,
                descRecursoExecutado    : descRecursoExecutado,
                mascaraOrganograma      : mascaraOrganograma,
                mascaraNaturezaDespesa  : mascaraNaturezaDespesa,
                mascaraRecurso          : mascaraRecurso,
                dadosNaturezaNivel      : dadosNaturezaNivel
              ]

              // Alimenta a quebra da listagem
              quebraChave = "";
              quebraDescricao = "";
              defquebra = defineQuebra(p_quebra,param);
              quebraChave = defquebra.quebra
              quebraDescricao = defquebra.descricao

              // segunda quebra
              segundaQuebraChave = "";
              segundaQuebraDescricao = "";
              if(isSegundaQuebra) {
                defquebra = defineQuebra(p_segunda_quebra,param);
                segundaQuebraChave = defquebra.quebra
                segundaQuebraDescricao = defquebra.descricao
              }

              // terceira quebra
              terceiraQuebraChave = "";
              terceiraQuebraDescricao = "";
              if(isTerceiraQuebra) {
                defquebra = defineQuebra(p_terceira_quebra,param);
                terceiraQuebraChave = defquebra.quebra
                terceiraQuebraDescricao = defquebra.descricao
              }

              // Monta a chave da listagem de acordo com a visão escolhida
              switch(p_visao) {
                case "O_N1":
                  numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma,numOrganogramaQuarto)
                  chave = [numero: numOrganogramaQuarto, descricao: descOrganogramaQuarto, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                break; //O - Organograma Primiero Nivel
                case "O_N2":
                  numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma,numOrganogramaTerceiro)
                  chave = [numero: numOrganogramaTerceiro, descricao: descOrganogramaTerceiro, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                break; //O - Organograma Segundo Nivel
                case "O_N3":
                  numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma,numOrganogramaPai)
                  chave = [numero: numOrganogramaPai, descricao: descOrganogramaPai, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                break; //O - Organograma Terceiro Nivel
                case "O_N4":
                  numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma,numOrganograma)
                  chave = [numero: numOrganograma, descricao: descOrganograma, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                break; //O - Organograma Quarto Nivel
                case "F": chave = [numero: numFuncao, descricao: descFuncao, numeroFormatado: numFuncao, quebra: quebraChave, descricaoQuebra: quebraDescricao ]; break; //F - Função
                case "S": chave = [numero: numSubFuncao, descricao: descSubFuncao, numeroFormatado: numSubFuncao, quebra: quebraChave, descricaoQuebra: quebraDescricao ]; break; //S - Subfunção
                case "A2":
                  numAcao = extrairDigitosAcao(numAcao, 2)
                  numeroFormatado = mapAcoes[[numAcao]].numeroFormatado;
                  descAcao = mapAcoes[[numAcao]].descricao;
                  chave = [numero: numAcao, descricao: descAcao, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]; break; //A2 - Ação Nível 2
                case "A3": 
                  numeroFormatado = mapAcoes[[numAcao]].numeroFormatado;
                  chave = [numero: numAcao, descricao: descAcao, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]; break; //A3 - Ação Nível 3
                case "P": chave = [numero: numPrograma, descricao: descPrograma, numeroFormatado: numPrograma, quebra: quebraChave, descricaoQuebra: quebraDescricao ]; break; //P - Programa
                case "E": chave = [numero: entidadeNumero, descricao: entidadeDespesa, numeroFormatado: "", quebra: quebraChave, descricaoQuebra: quebraDescricao ]; break; //E - Entidade
                case "NPO":
                  numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa,numNatureza)
                  chave = [numero: numNatureza, descricao: descricaoNatureza, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                break; //NPO - Natureza da despesa (LOA)
                case "NPE":
                  numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa,numNatureza)
                  chave = [numero: numNatureza, descricao: descricaoNatureza, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                break; //NPE - Natureza da despesa (Executada)
                case "RO":
                  numeroFormatado = utilitarios.formatarCampo(mascaraRecurso,numRecurso)
                  chave = [numero: numRecurso, descricao: descRecurso, numeroFormatado: numeroFormatado,quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                break; //RO  - Recurso (LOA)
                case "RE":
                  numeroFormatado = utilitarios.formatarCampo(mascaraRecurso,numRecurso)
                  chave = [numero: numRecurso, descricao: descRecurso, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                break; //RE  - Recurso (Executado)
                case "ND_RLOA":
                  numeroFormatado = utilitarios.formatarCampo(mascaraRecurso,numRecurso)
                  chave = [ numero: Long.valueOf(numDespesa.toString() + numRecurso.toString().take(5)),
                            descricao: descRecurso,
                            numeroFormatado: (numDespesa + " - " + numeroFormatado),
                            quebra: quebraChave,
                            descricaoQuebra: quebraDescricao ]
                break; //ND_RLOA - Numero da despesa + Recurso da (LOA)
                case "M":
                  chave = [ numero: 0,
                            descricao: (marcadoresRegistro != "" ? marcadoresRegistro : "Sem marcador(es)"),
                            numeroFormatado: "",
                            quebra: quebraChave,
                            descricaoQuebra: quebraDescricao ];
                break; // M - Marcador
                case "QN4":
                  numeroNaturezaNivel = dadosNaturezaNivel.numeroNaturezaNivel4
                  descricaoNaturezaNivel = dadosNaturezaNivel.descricaoNaturezaNivel4
                  numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, numeroNaturezaNivel)
                  chave = [numero: numeroNaturezaNivel, descricao: descricaoNaturezaNivel, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                break; // Natureza da despesa - Nível 4
                case "QN3":
                  numeroNaturezaNivel = dadosNaturezaNivel.numeroNaturezaNivel3
                  descricaoNaturezaNivel = dadosNaturezaNivel.descricaoNaturezaNivel3
                  numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, numeroNaturezaNivel)
                  chave = [numero: numeroNaturezaNivel, descricao: descricaoNaturezaNivel, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                break; // Natureza da despesa - Nível 3
                case "QN2":
                  numeroNaturezaNivel = dadosNaturezaNivel.numeroNaturezaNivel2
                  descricaoNaturezaNivel = dadosNaturezaNivel.descricaoNaturezaNivel2
                  numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, numeroNaturezaNivel)
                  chave = [numero: numeroNaturezaNivel, descricao: descricaoNaturezaNivel, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                break; // Natureza da despesa - Nível 2
                case "QN1":
                  numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, dadosNaturezaNivel.numeroNaturezaNivel1)
                  chave = [numero: dadosNaturezaNivel.numeroNaturezaNivel1, descricao: dadosNaturezaNivel.descricaoNaturezaNivel1, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
                break; // Natureza da despesa - Nível 1
              }

              if(isSegundaQuebra){
                chave << [segundaQuebra: segundaQuebraChave, descricaoSegundaQuebra: segundaQuebraDescricao]
              }

              if(isTerceiraQuebra){
                chave << [terceiraQuebra: terceiraQuebraChave, descricaoTerceiraQuebra: terceiraQuebraDescricao]
              }

              chave << [ tipoRegistro: "ORCAMENTARIO" ]

              // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
              if(modelo in ["CLE","CLL","CLP"]) {
                valorList = 0.00
                switch(modelo) {
                  case "CLE": valorList = valorEmpenhado ; break ;
                  case "CLL": valorList = valorLiquidado ; break ;
                  case "CLP": valorList = valorPago ; break ;
                }
                if(mapaBalanceteDespesa[chave]) {
                  detalhamentoMes = mapaBalanceteDespesa[chave].detalheMes
                  detalhamentoMes["$chaveMes"] = detalhamentoMes["$chaveMes"] + valorList;
                  mapaBalanceteDespesa[chave] << [ detalheMes: detalhamentoMes ]
                }else{
                  mapaBalanceteDespesa[chave] = [
                    detalheMes : getListMonth(),
                    p_visao    : p_visao,
                  ];
                  detalhamentoMes = mapaBalanceteDespesa[chave].detalheMes
                  detalhamentoMes["$chaveMes"] = detalhamentoMes["$chaveMes"] + valorList;
                  mapaBalanceteDespesa[chave] << [ detalheMes: detalhamentoMes ] ;
                }
              }else{
                if(mapaBalanceteDespesa[chave]) {
                  mapaBalanceteDespesa[chave] << [
                    valorPrevisto        : mapaBalanceteDespesa[chave].valorPrevisto + valorPrevisto,
                    valorAtualizado      : mapaBalanceteDespesa[chave].valorAtualizado + (valorPrevisto + valorAlteracao),
                    valorEmpenhado       : mapaBalanceteDespesa[chave].valorEmpenhado + valorEmpenhado,
                    valorLiquidado       : mapaBalanceteDespesa[chave].valorLiquidado + valorLiquidado,
                    valorPago            : mapaBalanceteDespesa[chave].valorPago + valorPago,
                    valorBloqueado       : mapaBalanceteDespesa[chave].valorBloqueado + valorBloqueado,
                    valorEmpenhadoAte    : mapaBalanceteDespesa[chave].valorEmpenhadoAte + valorEmpenhadoAte,
                    valorLiquidadoAte    : mapaBalanceteDespesa[chave].valorLiquidadoAte + valorLiquidadoAte,
                    valorPagoAte         : mapaBalanceteDespesa[chave].valorPagoAte + valorPagoAte,
                    valorBloqueadoAte    : mapaBalanceteDespesa[chave].valorBloqueadoAte + valorBloqueadoAte,
                    valorEmpenhadoAnulado: mapaBalanceteDespesa[chave].valorEmpenhadoAnulado + valorEmpenhadoAnulado,
                    valorLiquidadoAnulado: mapaBalanceteDespesa[chave].valorLiquidadoAnulado + valorLiquidadoAnulado,
                    valorBaixadoAnulado  : mapaBalanceteDespesa[chave].valorBaixadoAnulado + valorBaixadoAnulado,
                    valorProgramado      : mapaBalanceteDespesa[chave].valorProgramado + valorProgramado
                  ];
                }else{
                  mapaBalanceteDespesa[chave] = [
                    entidadeID           : entidadeNumero,
                    entidadeDespesa      : entidadeDespesa,
                    valorPrevisto        : valorPrevisto,
                    valorAtualizado      : (valorPrevisto + valorAlteracao),
                    valorEmpenhado       : valorEmpenhado,
                    valorLiquidado       : valorLiquidado,
                    valorPago            : valorPago,
                    valorBloqueado       : valorBloqueado,
                    valorEmpenhadoAte    : valorEmpenhadoAte,
                    valorLiquidadoAte    : valorLiquidadoAte,
                    valorPagoAte         : valorPagoAte,
                    valorBloqueadoAte    : valorBloqueadoAte,
                    valorEmpenhadoAnulado: 0,
                    valorLiquidadoAnulado: 0,
                    valorBaixadoAnulado  : 0,
                    valorProgramado      : 0,
                    p_visao              : p_visao
                  ];
                }
              }

            } // FIM PERCORRER BALANCETE DA DESPESA

          } // FIM DO isMovBalanceteMensalDespesa

        } // FIM DO FOR MES

      } // FIM DO FOR ENTIDADES

    }else{ // FIM DO if modelo "PM","PB"

      if(isProgramacaoFinanceira) {

        //* Busca os dados cadastrais da despesa, alimentando o mapDespesa
        getDadosDespesa(p_exercicio,p_entidadeId);

        fonteCronogramasMensais = Dados.contabilidade.v1.cronogramasMensaisProgramacaoDespesa;
        camposCronogramasMensais = "cronograma(id,mes,valorMensal), cronograma.recurso(id,numero,descricao,tipo,superavitFinanceiro,marcadores,lotesMarcadores), "
        camposCronogramasMensais += "programacao.marcadores, programacao.despesa.loa.exercicio.ano, programacao.despesa(id,numero,tipo,valorProgramado), programacao.despesa.natureza(id,numero,descricao,nivel), "
        camposCronogramasMensais += "programacao.despesa.entidade(id,nome), programacao.despesa.acao(id,numero,descricao), programacao.despesa.funcao(id,numero,descricao), programacao.despesa.subfuncao(id,numero,descricao), "
        camposCronogramasMensais += "programacao.despesa.programa(id,numero,descricao), programacao.despesa.organograma(id,numero,descricao,nivel), programacao.despesa.organograma.organogramaPai(id,numero,descricao,nivel), "
        camposCronogramasMensais += "programacao.despesa.organograma.organogramaPai.organogramaPai(id,numero,descricao,nivel), programacao.despesa.organograma.organogramaPai.organogramaPai.organogramaPai(id,numero,descricao,nivel)"

        dadosCronogramasMensais = fonteCronogramasMensais.busca(campos: camposCronogramasMensais,
                                                                criterio: criterioProgramacaoFinanceira,
                                                                ordenacao: "despesa.numero, cronograma.mes, cronograma.id asc")

        for(itCronograma in dadosCronogramasMensais) {

          mes = "";
          if(String.valueOf(itCronograma.cronograma.mes).expressao(~/[A-Z]|[a-z]/).encontrouPadrao()) {
            switch(itCronograma.cronograma.mes){
              case 'JANUARY': mes = 1; break;
              case 'FEBRUARY': mes = 2; break;
              case 'MARCH': mes = 3; break;
              case 'APRIL': mes = 4; break;
              case 'MAY': mes = 5; break;
              case 'JUNE': mes = 6; break;
              case 'JULY': mes = 7; break;
              case 'AUGUST': mes = 8; break;
              case 'SEPTEMBER': mes = 9; break;
              case 'OCTOBER': mes = 10; break;
              case 'NOVEMBER': mes = 11; break;
              default: mes = 12; break;
            }
          }else{
            mes = itCronograma.cronograma.mes;
          }

          chaveMes = getMes(mes).toUpperCase();

          nivelDespesa          = mapNaturezaDespesa[itCronograma.programacao.despesa.natureza.id]?.nivel?:""
          entidadeNumero        = itCronograma.programacao.despesa.entidade.id;
          entidadeDespesa       = itCronograma.programacao.despesa.entidade.nome;
          numDespesa            = itCronograma.programacao.despesa.numero;
          if(itCronograma.programacao.despesa.organograma.nivel == 2){
            numOrganograma        = "";
            descOrganograma       = "";
            numOrganogramaPai     = "";
            descOrganogramaPai    = "";
            numOrganogramaTerceiro  = itCronograma.programacao.despesa.organograma.numero;
            descOrganogramaTerceiro = itCronograma.programacao.despesa.organograma.descricao;
            numOrganogramaQuarto    = itCronograma.programacao.despesa.organograma.organogramaPai.numero;
            descOrganogramaQuarto   = itCronograma.programacao.despesa.organograma.organogramaPai.descricao;
          }else if(itCronograma.programacao.despesa.organograma.nivel == 3){
            numOrganograma        = "";
            descOrganograma       = "";
            numOrganogramaPai     = itCronograma.programacao.despesa.organograma.numero;
            descOrganogramaPai    = itCronograma.programacao.despesa.organograma.descricao;
            numOrganogramaTerceiro  = itCronograma.programacao.despesa.organograma.organogramaPai.numero;
            descOrganogramaTerceiro = itCronograma.programacao.despesa.organograma.organogramaPai.descricao;
            numOrganogramaQuarto    = itCronograma.programacao.despesa.organograma.organogramaPai.organogramaPai.numero;
            descOrganogramaQuarto   = itCronograma.programacao.despesa.organograma.organogramaPai.organogramaPai.descricao;
          }else if(itCronograma.programacao.despesa.organograma.nivel == 4){
            numOrganograma        = itCronograma.programacao.despesa.organograma.numero;
            descOrganograma       = itCronograma.programacao.despesa.organograma.descricao;
            numOrganogramaPai     = itCronograma.programacao.despesa.organograma.organogramaPai.numero;
            descOrganogramaPai    = itCronograma.programacao.despesa.organograma.organogramaPai.descricao;
            numOrganogramaTerceiro  = itCronograma.programacao.despesa.organograma.organogramaPai.organogramaPai.numero;
            descOrganogramaTerceiro = itCronograma.programacao.despesa.organograma.organogramaPai.organogramaPai.descricao;
            numOrganogramaQuarto    = itCronograma.programacao.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.numero;
            descOrganogramaQuarto   = itCronograma.programacao.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.descricao;
          }
          numFuncao             = itCronograma.programacao.despesa.funcao.numero;
          descFuncao            = itCronograma.programacao.despesa.funcao.descricao;
          numSubFuncao          = itCronograma.programacao.despesa.subfuncao.numero;
          descSubFuncao         = itCronograma.programacao.despesa.subfuncao.descricao;
          numPrograma           = itCronograma.programacao.despesa.programa.numero;
          descPrograma          = itCronograma.programacao.despesa.programa.descricao;
          numAcao               = itCronograma.programacao.despesa.acao.numero;
          descAcao              = itCronograma.programacao.despesa.acao.descricao;
          numNatureza           = mapNaturezaDespesa[itCronograma.programacao.despesa.natureza.id]?.numero?:""
          descricaoNatureza     = mapNaturezaDespesa[itCronograma.programacao.despesa.natureza.id]?.descricao?:""

          numRecurso            = itCronograma.cronograma?.recurso?.numero?:"0";
          recursoSuperavit      = itCronograma.cronograma?.recurso?.superavitFinanceiro?:false;
          descRecurso           = ((recursoSuperavit == true ? "(SF) - " : "" ) + (itCronograma.cronograma?.recurso?.descricao?:"Recurso não informado"));

          valorPrevisto         = 0.0;
          valorAlteracao        = 0.0;
          valorEmpenhado        = 0.0;
          valorLiquidado        = 0.0;
          valorBloqueado        = 0.0;
          valorPago             = 0.0;
          valorEmpenhadoAnulado = 0.0;
          valorLiquidadoAnulado = 0.0;
          valorBaixadoAnulado   = 0.0;
          valorProgramado       = itCronograma.cronograma.valorMensal;

          //? @CON-139257: Regra para demonstração do recurso com base no nível
          if(isRecursoByNivel) {
            numRecurso = numRecurso.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
            descRecurso = ((recursoSuperavit == true ? "(SF) - " : "" ) + (mapRecursos[numRecurso]?.descricao?:" "));
          }

          existeMarcador = "false";
          existeLote = "false";

          marcadoresRegistro = itCronograma.programacao.marcadores?:"";
          lotesRegistro = itCronograma.cronograma.recurso.lotesMarcadores?:"";

          // marcadores
          if(marcadoresRegistro == "" && p_marcador != null){
            continue;
          }else{
            if(marcadoresRegistro != "" && p_marcador != null){
              for(item2 in p_marcador){
                item2 = item2.replace('(','\\(').replace(')','\\)')
                if(marcadoresRegistro.expressao(~/$item2/).encontrouPadrao() == true){
                  existeMarcador = "true"; break;
                }
              }
            }
            // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâemtro)
            if(p_marcador != null && existeMarcador == "false"){ continue; }
          }

          // lotes marcadores
          if(lotesRegistro == "" && p_loteMarcador != null){
            continue;
          }else{
            if(lotesRegistro != "" && p_loteMarcador != null){
              for(item2 in p_loteMarcador){
                if(lotesRegistro.expressao(~/$item2/).encontrouPadrao() == true){
                  existeMarcador = "true"; break;
                }
              }
            }
            // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâemtro)
            if(p_loteMarcador != null && existeLote == "false"){ continue; }
          }

          if(valorProgramado != 0 && (p_quebra == "QO_N2" || p_visao == "O_N2") && numOrganogramaTerceiro == ""){
            numOrganogramaTerceiro = numOrganogramaQuarto?:"";
            numOrganogramaTerceiro = descOrganogramaQuarto?:"";
          }else if(valorProgramado != 0 && (p_quebra == "QO_N3" || p_visao == "O_N3") && numOrganogramaPai == ""){
            numOrganogramaPai = numOrganogramaTerceiro?:numOrganogramaQuarto?:"";
            descOrganogramaPai = descOrganogramaTerceiro?:descOrganogramaQuarto?:"";
          }else if(valorProgramado != 0 && (p_quebra == "QO_N4" || p_visao == "O_N4") && numOrganograma == ""){
            numOrganograma = numOrganogramaPai?:numOrganogramaTerceiro?:numOrganogramaQuarto?:"";
            descOrganograma = descOrganogramaPai?:descOrganogramaTerceiro?:descOrganogramaQuarto?:"";
          }

          if(marcadoresRegistro == "") {
            marcadoresRegistro = "Sem marcador(es)";
          }

          nivelNatureza = mapNaturezaDespesa[itCronograma.programacao.despesa.natureza.id] ? mapNaturezaDespesa[itCronograma.programacao.despesa.natureza.id].nivel : "";
          objNaturezaNiveis = mapNaturezaDespesa[itCronograma.programacao.despesa.natureza.id];
          dadosNaturezaNivel = getNaturezaNivelAnterior(nivelNatureza, objNaturezaNiveis);

          param = [
            entidadeNumero          : entidadeNumero,
            entidadeDespesa         : entidadeDespesa,
            numDespesa              : numDespesa,
            numOrganograma          : numOrganograma,
            descOrganograma         : descOrganograma,
            numOrganogramaPai       : numOrganogramaPai,
            descOrganogramaPai      : descOrganogramaPai,
            numOrganogramaTerceiro  : numOrganogramaTerceiro,
            descOrganogramaTerceiro : descOrganogramaTerceiro,
            numOrganogramaQuarto    : numOrganogramaQuarto,
            descOrganogramaQuarto   : descOrganogramaQuarto,
            numFuncao               : numFuncao,
            descFuncao              : descFuncao,
            numSubFuncao            : numSubFuncao,
            descSubFuncao           : descSubFuncao,
            numPrograma             : numPrograma,
            descPrograma            : descPrograma,
            numAcao                 : numAcao,
            descAcao                : descAcao,
            numNatureza             : numNatureza,
            descricaoNaturez        : descricaoNatureza,
            numNaturezaOrc          : numNatureza,
            descricaoNaturezaOrc    : descricaoNatureza,
            numRecurso              : numRecurso,
            descRecurso             : descRecurso,
            numRecursoExecutado     : numRecurso,
            descRecursoExecutado    : descRecurso,
            mascaraOrganograma      : mascaraOrganograma,
            mascaraNaturezaDespesa  : mascaraNaturezaDespesa,
            mascaraRecurso          : mascaraRecurso,
            dadosNaturezaNivel      : dadosNaturezaNivel
          ]

          // Alimenta a quebra da listagem
          quebraChave = "";
          quebraDescricao = "";
          defquebra = defineQuebra(p_quebra,param);
          quebraChave = defquebra.quebra
          quebraDescricao = defquebra.descricao

          // segunda quebra
          segundaQuebraChave = "";
          segundaQuebraDescricao = "";
          if(isSegundaQuebra) {
            defquebra = defineQuebra(p_segunda_quebra,param);
            segundaQuebraChave = defquebra.quebra
            segundaQuebraDescricao = defquebra.descricao
          }

          // terceira quebra
          terceiraQuebraChave = "";
          terceiraQuebraDescricao = "";
          if(isTerceiraQuebra) {
            defquebra = defineQuebra(p_terceira_quebra,param);
            terceiraQuebraChave = defquebra.quebra
            terceiraQuebraDescricao = defquebra.descricao
          }

          // Monta a chave da listagem de acordo com a visão escolhida
          switch(p_visao) {
            case "O_N1":
              numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma,numOrganogramaQuarto)
              chave = [numero: numOrganogramaQuarto, descricao: descOrganogramaQuarto, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao]
            break; //O - Organograma Primiero Nivel
            case "O_N2":
              numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma,numOrganogramaTerceiro)
              chave = [numero: numOrganogramaTerceiro, descricao: descOrganogramaTerceiro, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao]
            break; //O - Organograma Segundo Nivel
            case "O_N3":
              numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma,numOrganogramaPai)
              chave = [numero: numOrganogramaPai, descricao: descOrganogramaPai, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao]
            break; //O - Organograma Segundo Nivel
            case "O_N4":
              numeroFormatado = utilitarios.formatarCampo(mascaraOrganograma,numOrganograma)
              chave = [numero: numOrganograma, descricao: descOrganograma, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao]
            break; //O - Organograma Segundo Nivel
            case "F": chave = [numero: numFuncao, descricao: descFuncao, numeroFormatado: numFuncao, quebra: quebraChave, descricaoQuebra: quebraDescricao]; break; //F - Função
            case "S": chave = [numero: numSubFuncao, descricao: descSubFuncao, numeroFormatado: numSubFuncao, quebra: quebraChave, descricaoQuebra: quebraDescricao]; break; //S - Subfunção
            case "A2": 
              numAcao = extrairDigitosAcao(numAcao, 2)
              numeroFormatado = mapAcoes[[numAcao]].numeroFormatado;
              descAcao = mapAcoes[[numAcao]].descricao;
              chave = [numero: numAcao, descricao: descAcao, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao]; break; //A2 - Ação Nível 2
            case "A3": 
              numeroFormatado = mapAcoes[[numAcao]].numeroFormatado;
              chave = [numero: numAcao, descricao: descAcao, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao]; break; //A3 - Ação Nível 3
            case "P": chave = [numero: numPrograma, descricao: descPrograma, numeroFormatado: numPrograma, quebra: quebraChave, descricaoQuebra: quebraDescricao]; break; //P - Programa
            case "E": chave = [numero: entidadeNumero, descricao: entidadeDespesa, numeroFormatado: "", quebra: quebraChave, descricaoQuebra: quebraDescricao]; break; //E - Entidade
            case "NPO":
              numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa,numNatureza)
              chave = [numero: numNatureza, descricao: descricaoNatureza, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao]
            break; //NPO - Natureza da despesa (LOA)
            case "NPE":
              numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa,numNatureza)
              chave = [numero: numNatureza, descricao: descricaoNatureza, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao]
            break; //NPE - Natureza da despesa (Executada)
            case "RO":
              if(numRecurso != "0"){ numeroFormatado = utilitarios.formatarCampo(mascaraRecurso,numRecurso) }else{ numeroFormatado = numRecurso }
              chave = [numero: numRecurso, descricao: descRecurso, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao]
            break; //RO  - Recurso (LOA)
            case "RE":
              if(numRecurso != "0"){ numeroFormatado = utilitarios.formatarCampo(mascaraRecurso,numRecurso) }else{ numeroFormatado = numRecurso }
              chave = [numero: numRecurso, descricao: descRecurso, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao]
            break; //RE  - Recurso (Executado)
            case "ND_RLOA":
              if(numRecurso != "0"){ numeroFormatado = utilitarios.formatarCampo(mascaraRecurso,numRecurso) }else{ numeroFormatado = numRecurso }
              chave = [ numero: Long.valueOf(numDespesa.toString() + numRecurso.toString().take(5)),
                        descricao: descRecurso,
                        numeroFormatado: (numDespesa + " - " + numeroFormatado),
                        quebra: quebraChave, 
                        descricaoQuebra: quebraDescricao ]
            break; //RE  - Recurso (Executado)
            case "M": 
              chave = [ numero: 0, 
                        descricao: marcadoresRegistro, 
                        numeroFormatado: "",
                        quebra: quebraChave,
                        descricaoQuebra: quebraDescricao ];
            break; // M - Marcador
            case "QN4":
              numeroNaturezaNivel = dadosNaturezaNivel.numeroNaturezaNivel4
              descricaoNaturezaNivel = dadosNaturezaNivel.descricaoNaturezaNivel4
              numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, numeroNaturezaNivel)
              chave = [numero: numeroNaturezaNivel, descricao: descricaoNaturezaNivel, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
            break; // Natureza da despesa - Nível 4
            case "QN3":
              numeroNaturezaNivel = dadosNaturezaNivel.numeroNaturezaNivel3
              descricaoNaturezaNivel = dadosNaturezaNivel.descricaoNaturezaNivel3
              numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, numeroNaturezaNivel)
              chave = [numero: numeroNaturezaNivel, descricao: descricaoNaturezaNivel, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
            break; // Natureza da despesa - Nível 3
            case "QN2":
              numeroNaturezaNivel = dadosNaturezaNivel.numeroNaturezaNivel2
              descricaoNaturezaNivel = dadosNaturezaNivel.descricaoNaturezaNivel2
              numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, numeroNaturezaNivel2)
              chave = [numero: numeroNaturezaNivel, descricao: descricaoNaturezaNivel, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
            break; // Natureza da despesa - Nível 2
            case "QN1":
              numeroFormatado = utilitarios.formatarCampo(mascaraNaturezaDespesa, dadosNaturezaNivel.numeroNaturezaNivel1)
              chave = [numero: dadosNaturezaNivel.numeroNaturezaNivel1, descricao: dadosNaturezaNivel.descricaoNaturezaNivel1, numeroFormatado: numeroFormatado, quebra: quebraChave, descricaoQuebra: quebraDescricao ]
            break; // Natureza da despesa - Nível 1
          }

          if(isSegundaQuebra){
            chave << [segundaQuebra: segundaQuebraChave, descricaoSegundaQuebra: segundaQuebraDescricao]
          }

          if(isTerceiraQuebra){
            chave << [terceiraQuebra: terceiraQuebraChave, descricaoTerceiraQuebra: terceiraQuebraDescricao]
          }

          chave << [ tipoRegistro: "ORCAMENTARIO" ]

          // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
          if(modelo in ["CLE","CLL","CLP","PM","PB"]){
            valorList = 0.00
            switch (modelo) {
              case "CLE": valorList = valorEmpenhado ; break ;
              case "CLL": valorList = valorLiquidado ; break ;
              case "CLP": valorList = valorPago ; break ;
              case "PM": valorList = valorProgramado ; break ;
              case "PB": valorList = valorProgramado ; break ;
            }
            if(mapaBalanceteDespesa[chave]) {
              detalhamentoMes = mapaBalanceteDespesa[chave].detalheMes
              detalhamentoMes["$chaveMes"] = detalhamentoMes["$chaveMes"] + valorList;
              mapaBalanceteDespesa[chave] << [ detalheMes: detalhamentoMes ];
            }else{
              mapaBalanceteDespesa[chave] = [
                detalheMes : getListMonth(),
                p_visao    : p_visao,
              ];
              detalhamentoMes = mapaBalanceteDespesa[chave].detalheMes
              detalhamentoMes["$chaveMes"] = detalhamentoMes["$chaveMes"] + valorList;
              mapaBalanceteDespesa[chave] << [ detalheMes: detalhamentoMes ];
            }
          }else{
            if(mapaBalanceteDespesa[chave]) {
              mapaBalanceteDespesa[chave] << [
                valorPrevisto        : mapaBalanceteDespesa[chave].valorPrevisto + valorPrevisto,
                valorAtualizado      : mapaBalanceteDespesa[chave].valorAtualizado + (valorPrevisto + valorAlteracao),
                valorEmpenhado       : mapaBalanceteDespesa[chave].valorEmpenhado + valorEmpenhado,
                valorLiquidado       : mapaBalanceteDespesa[chave].valorLiquidado + valorLiquidado,
                valorPago            : mapaBalanceteDespesa[chave].valorPago + valorPago,
                valorBloqueado       : mapaBalanceteDespesa[chave].valorBloqueado + valorBloqueado,
                valorEmpenhadoAnulado: mapaBalanceteDespesa[chave].valorEmpenhadoAnulado + valorEmpenhadoAnulado,
                valorLiquidadoAnulado: mapaBalanceteDespesa[chave].valorLiquidadoAnulado + valorLiquidadoAnulado,
                valorBaixadoAnulado  : mapaBalanceteDespesa[chave].valorBaixadoAnulado + valorBaixadoAnulado,
                valorProgramado      : mapaBalanceteDespesa[chave].valorProgramado + valorProgramado
              ];
            }else{
              mapaBalanceteDespesa[chave] = [
                entidadeID           : entidadeNumero,
                entidadeDespesa      : entidadeDespesa,
                valorPrevisto        : valorPrevisto,
                valorAtualizado      : (valorPrevisto + valorAlteracao),
                valorEmpenhado       : valorEmpenhado,
                valorLiquidado       : valorLiquidado,
                valorPago            : valorPago,
                valorBloqueado       : valorBloqueado,
                valorEmpenhadoAte    : 0,
                valorLiquidadoAte    : 0,
                valorPagoAte         : 0,
                valorBloqueadoAte    : 0,
                valorEmpenhadoAnulado: 0,
                valorLiquidadoAnulado: 0,
                valorBaixadoAnulado  : 0,
                valorProgramado      : valorProgramado,
                p_visao              : p_visao,
              ];
            }
          }

        } // FIM DO PERCORRER DA PROGRAMACAO FINANCEIRA DA DESPESA

      } // FIM DO isProgramacao

    } // FIM DO ELSE DO modelo "PM","PB"

  } // FIM DESPESAS ORCAMENTARIAS


  // Despesas Extraorçamentárias
  if(p_demonstrarDespesas in ["E","A"] && modelo in ["PAGO","EA","CLP"]) {

    mapAnlDespExtra = [:];

    fonteAnlRecursosClassifDE = Dados.contabilidade.v1.recursosClassificacaoAnulacaoDespesaExtra;

    camposAnlRecursosClassifDE = "recursoVinculo(id,valor,tipoPositivoNegativo), recursoVinculo.recurso(id,numero,descricao,tipo),"
    camposAnlRecursosClassifDE += "recursoVinculo.valor, classificacaoAnulacaoDespesaExtra.entidade.id, classificacaoAnulacaoDespesaExtra.tipo,"
    camposAnlRecursosClassifDE += "classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.id, classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.id,"
    camposAnlRecursosClassifDE += "classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.id"

    filtroAnlRecursosClassifDE = (p_entidadeId != nulo ? "recursoVinculo.entidade.id in ($p_entidadeId)" : "recursoVinculo.entidade.id != 0")

    //! TODO: ADICIONA FILTRO PELO TIPO DO RECURSO
    if(p_recurso) {
      p_recurso = ("" + p_recurso).expressao(~/[\[\]]/).substituirPor("");
      p_recurso = Caracteres.substituir(p_recurso, "'", "");
      p_recurso = Caracteres.substituir(p_recurso, " ", "");
      p_recurso = Caracteres.substituir(p_recurso, ",", "','");
      filtroAnlRecursosClassifDE += " and recursoVinculo.recurso.numero in ('$p_recurso')";
    }

    dadosAnlRecursosClassifDE = fonteAnlRecursosClassifDE.busca(campos: camposAnlRecursosClassifDE,
                                                                criterio: filtroAnlRecursosClassifDE )

    for(itemAnlRecursosClassifDE in dadosAnlRecursosClassifDE) {

      idClassifExtra = (itemAnlRecursosClassifDE.classificacaoAnulacaoDespesaExtra.tipo == "RETENCAO_EXTRA" ? 
                        itemAnlRecursosClassifDE.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.id : 
                        itemAnlRecursosClassifDE.classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.id )

      chaveAnlDespExtra = [ idEntidade: itemAnlRecursosClassifDE.classificacaoAnulacaoDespesaExtra.entidade.id,
                            idDespExtra: itemAnlRecursosClassifDE.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.id,
                            tipoClassifExtra: itemAnlRecursosClassifDE.classificacaoAnulacaoDespesaExtra.tipo,
                            idClassifExtra: idClassifExtra,
                            idRecurso: itemAnlRecursosClassifDE.recursoVinculo.recurso.id ];

      if(mapAnlDespExtra[chaveAnlDespExtra]) {
        mapAnlDespExtra[chaveAnlDespExtra] = [ valorAnulacao: mapAnlDespExtra[chaveAnlDespExtra].valorAnulacao + itemAnlRecursosClassifDE.recursoVinculo.valor ];
      }else{
        mapAnlDespExtra[chaveAnlDespExtra] = [ valorAnulacao: itemAnlRecursosClassifDE.recursoVinculo.valor ];
      }

    }


    if(p_retencao) {

      //! TODO: REMOVER DEPOIS QUE O FILTRO FOR IMPLEMENTADO NA FONTE
      // Localiza o ID das retenções para aplica o filtro
      listaRetencoesId = [];
      fonteRetencoes = Dados.contabilidade.v1.retencoesExercicios
      camposRetencoes = "id, entidade.id, retencao(id,descricao,tipo), exercicio.ano"
      ordenacaoRetencoes = "retencao.id"
      criterioRetencoes = "exercicio.ano = $p_exercicio and id in ($p_retencao)";

      dadosRetencoes = fonteRetencoes.busca(campos: camposRetencoes,
                                            criterio: criterioRetencoes,
                                            ordenacao: ordenacaoRetencoes )

      for(retencoes in dadosRetencoes){
        listaRetencoesId << retencoes.retencao.id;
      }

      listaRetencoesId = listaRetencoesId.unique();
    }

    if(p_receitaExtra) {

      //! TODO: REMOVER DEPOIS QUE O FILTRO FOR IMPLEMENTADO NA FONTE
      // Localiza o ID das receitas Extra para aplicar o filtro
      listaReceitasExtraId = [];
      fonteReceitasExtra = Dados.contabilidade.v1.receitasExtrasExercicio;
      camposReceitasExtra = "id, entidade.id, receitaExtra(id,descricao,tipo), exercicio.ano"
      ordenacaoReceitasExtra = "receitaExtra.id"
      criterioReceitasExtra = "exercicio.ano = $p_exercicio and id in ($p_receitaExtra)";

      dadosReceitasExtra = fonteReceitasExtra.busca(campos: camposReceitasExtra,
                                                    criterio: criterioReceitasExtra,
                                                    ordenacao: ordenacaoReceitasExtra )

      for(receitasExtra in dadosReceitasExtra) {
        listaReceitasExtraId << receitasExtra.receitaExtra.id;
      }

      listaReceitasExtraId = listaReceitasExtraId.unique();

    }

    fonteDespesasExtra = Dados.contabilidade.v1.despesasExtras;

    filtrosDespesasExtra = (p_entidadeId != nulo ? "entidade.id in ($p_entidadeId)" : "entidade.id != 0")
    filtrosDespesasExtra += " and estadoCadastro.prontoOuEmConversao = true"

    for(mes in 1..(p_mesFim.toInteger() ) ) {

      dtInicial = "$p_exercicio-${String.format("%02d",mes)}-01"
      dtFinal = utilitarios.ultimoDiaMes(mes,p_exercicio).formatar('yyyy-MM-dd')

      filtrosDespesasExtraPeriodo = filtrosDespesasExtra.concat(" and baixa.data >= $dtInicial and baixa.data <= $dtFinal");

      dadosFiltroDespesasExtra = fonteDespesasExtra.busca(campos: "id", 
                                                          criterio: filtrosDespesasExtraPeriodo)

      idDespesaExtra = dadosFiltroDespesasExtra.collect{ it -> it.id }.toSet();
      if(idDespesaExtra.size() == 0) idDespesaExtra << 0;

      fonteOrigensDE = Dados.contabilidade.v1.origensClassificacoesDespesasExtras;
      camposOrigensDE = "classificacaoDespesaExtra.despesaExtra.id,classificacaoDespesaExtra.tipo,"
      camposOrigensDE += "recursoVinculo(id,valor), recursoVinculo.recurso(id,numero,descricao),"
      camposOrigensDE += "liquidacaoOrigem.empenho.marcadores, liquidacaoOrigem.empenho.lotesMarcadores, pagamentoOrigem.empenho.marcadores, pagamentoOrigem.empenho.lotesMarcadores,"
      camposOrigensDE += "liquidacaoOrigem.empenho.despesa(id,numero), pagamentoOrigem.empenho.despesa(id,numero),"
      camposOrigensDE += "liquidacaoOrigem.empenho.natureza(id,numero), pagamentoOrigem.empenho.natureza(id,numero),"
      // camposOrigensDE += "liquidacaoOrigem.empenho.despesa.natureza(id,numero,descricao), pagamentoOrigem.empenho.despesa.natureza(id,numero,descricao),"
      camposOrigensDE += "liquidacaoOrigem.empenho.despesa.acao(id,numero,descricao), pagamentoOrigem.empenho.despesa.acao(id,numero,descricao),"
      camposOrigensDE += "liquidacaoOrigem.empenho.despesa.funcao(id,numero,descricao), pagamentoOrigem.empenho.despesa.funcao(id,numero,descricao),"
      camposOrigensDE += "liquidacaoOrigem.empenho.despesa.subfuncao(id,numero,descricao), pagamentoOrigem.empenho.despesa.subfuncao(id,numero,descricao),"
      camposOrigensDE += "liquidacaoOrigem.empenho.despesa.programa(id,numero,descricao), pagamentoOrigem.empenho.despesa.programa(id,numero,descricao),"
      camposOrigensDE += "liquidacaoOrigem.empenho.despesa.organograma(id,numero,descricao), pagamentoOrigem.empenho.despesa.organograma(id,numero,descricao)"

      if(isOrigemDespesa) {

        // Busca única à API — dados carregados em memória para todos os filtros subsequentes
        def todosOrigensDE = []
        for(pag in idDespesaExtra.collate(LIMIT_ORIGENS_DE)) {
          todosOrigensDE += fonteOrigensDE.busca(campos: camposOrigensDE,
                                                 criterio: "classificacaoDespesaExtra.despesaExtra.id in (${pag.join(',')})").collect{ it }
        }

        if(p_numeroDespesa || p_natureza) {

          def isNumDesp = (p_numeroDespesa == null) ? false : true;
          def isNatDesp = (p_natureza == null) ? false : true;

          def arrayFilterNumDesp = (isNumDesp ? p_numeroDespesa.split(",").collect() : "" );
          def arrayFilterNatDesp = (isNatDesp ? p_natureza.split(",").collect() : "" );

          def idDespesaExtraNumNatDesp = [];
          for(origem in todosOrigensDE.findAll{ it.classificacaoDespesaExtra.despesaExtra.id in idDespesaExtra }) {

            if(isNumDesp) {
              numDespesa = origem?.liquidacaoOrigem?.empenho?.despesa?.numero?:origem?.pagamentoOrigem?.empenho?.despesa?.numero;
              for(i in arrayFilterNumDesp) {
                if(i == String.valueOf(numDespesa)) idDespesaExtraNumNatDesp << origem.classificacaoDespesaExtra.despesaExtra.id;
              }
            }
            if(isNatDesp) {
              natDespesa = origem?.liquidacaoOrigem?.empenho?.natureza?.numero?:origem?.pagamentoOrigem?.empenho?.natureza?.numero;
              for(i in arrayFilterNatDesp) {
                if(i == String.valueOf(natDespesa.take(i.length()))) idDespesaExtraNumNatDesp << origem.classificacaoDespesaExtra.despesaExtra.id;
              }
            }

          }

          if(idDespesaExtraNumNatDesp.size() > 0) {
            idDespesaExtra = idDespesaExtraNumNatDesp.toSet();
          }else{
            idDespesaExtra = [].toSet();
            idDespesaExtra << 0
          }

        }

        if(p_acao) {

          arrayFilterAcao = p_acao; // (p_demonstrarDespesas == "A" ? p_acao.split(",").collect() : p_acao);

          def idDespesaExtraAcao = [];
          for(origem in todosOrigensDE.findAll{ it.classificacaoDespesaExtra.despesaExtra.id in idDespesaExtra }) {

            idAcao = origem?.liquidacaoOrigem?.empenho?.despesa?.acao?.numero?:origem?.pagamentoOrigem?.empenho?.despesa?.acao?.numero;
            for(i in arrayFilterAcao) {
              if(i == String.valueOf(idAcao)) idDespesaExtraAcao << origem.classificacaoDespesaExtra.despesaExtra.id;
            }

          }

          if(idDespesaExtraAcao.size() > 0) {
            idDespesaExtra = idDespesaExtraAcao.unique();
          }else{
            idDespesaExtra = [];
            idDespesaExtra << 0
          }

        }

        if(p_funcao || p_subfuncao) {

          def isFuncao = (p_funcao == null) ? false : true;
          def isSubfuncao = (p_subfuncao == null) ? false : true;

          def arrayFuncao = (isFuncao ? (p_demonstrarDespesas == "A" ? p_funcao.split(",").collect() : p_funcao ) : "" );
          def arraySubfuncao = (isSubfuncao ? (p_demonstrarDespesas == "A" ? p_subfuncao.split(",").collect() : p_subfuncao ) : "");

          def idDespesaExtraFunSubFunc = [];

          for(origem in todosOrigensDE.findAll{ it.classificacaoDespesaExtra.despesaExtra.id in idDespesaExtra }) {

            if(isFuncao) {
              idFuncao = origem?.liquidacaoOrigem?.empenho?.despesa?.funcao?.id?:origem?.pagamentoOrigem?.empenho?.despesa?.funcao?.id;
              for(i in arrayFuncao) {
                if(i == String.valueOf(idFuncao)) idDespesaExtraFunSubFunc << origem.classificacaoDespesaExtra.despesaExtra.id;
              }
            }

            if(isSubfuncao) {
              idSubfuncao = origem?.liquidacaoOrigem?.empenho?.despesa?.subfuncao?.id?:origem?.pagamentoOrigem?.empenho?.despesa?.subfuncao?.id;
              for(i in arraySubfuncao) {
                if(i == String.valueOf(idSubfuncao)) idDespesaExtraFunSubFunc << origem.classificacaoDespesaExtra.despesaExtra.id;
              }
            }
            
          }

          if(idDespesaExtraFunSubFunc.size() > 0) {
            idDespesaExtra = idDespesaExtraFunSubFunc.unique();
          }else{
            idDespesaExtra = [];
            idDespesaExtra << 0
          }

        }

        if(p_organograma) {

          def organogramaList = (p_organograma instanceof List) ? p_organograma : p_organograma.split(",").collect()
          arrayFilterOrgan = (p_demonstrarDespesas == "A" ? organogramaList : p_organograma );

          def idDespesaExtraOrigem = [];

          for(origem in todosOrigensDE.findAll{ it.classificacaoDespesaExtra.despesaExtra.id in idDespesaExtra }) {

            numOrganograma = origem?.liquidacaoOrigem?.empenho?.despesa?.organograma?.numero?:origem?.pagamentoOrigem?.empenho?.despesa?.organograma?.numero;
            if(numOrganograma in arrayFilterOrgan) {
              idDespesaExtraOrigem << origem.classificacaoDespesaExtra.despesaExtra.id;
            }

          }

          if(idDespesaExtraOrigem.size() > 0) {
            idDespesaExtra = idDespesaExtraOrigem.unique()
          }else{
            idDespesaExtra = [] 
            idDespesaExtra << 0
          }

        }

        if(p_programa) {

          arrayFilterPrograma = (p_demonstrarDespesas == "A" ? p_programa.split(",").collect() : p_programa );

          def idDespesaExtraPrograma = [];
          for(origem in todosOrigensDE.findAll{ it.classificacaoDespesaExtra.despesaExtra.id in idDespesaExtra }) {

            idPrograma = origem?.liquidacaoOrigem?.empenho?.despesa?.programa?.id?:origem?.pagamentoOrigem?.empenho?.despesa?.programa?.id;
            for(i in arrayFilterPrograma) {
              if(i == String.valueOf(idPrograma)) idDespesaExtraPrograma << origem.classificacaoDespesaExtra.despesaExtra.id;
            }

          }

          if(idDespesaExtraPrograma.size() > 0) {
            idDespesaExtra = idDespesaExtraPrograma.unique();
          }else{
            idDespesaExtra = [];
            idDespesaExtra << 0
          }

        }

        if(p_marcador) {

          arrayFilterMarcador = p_marcador;

          def idDespesaExtraMarcador = [];
          for(origem in todosOrigensDE.findAll{ it.classificacaoDespesaExtra.despesaExtra.id in idDespesaExtra }) {

            marcadoresRegistro = origem?.liquidacaoOrigem?.empenho?.marcadores?:origem?.pagamentoOrigem?.empenho?.marcadores?:"";
            if(marcadoresRegistro != ""){
              for(i in arrayFilterMarcador){
                if(marcadoresRegistro.expressao(~/$i/).encontrouPadrao() == true){
                  idDespesaExtraMarcador << origem.classificacaoDespesaExtra.despesaExtra.id;
                }
              }

            }

          }

          if(idDespesaExtraMarcador.size() > 0) {
            idDespesaExtra = idDespesaExtraMarcador.unique();
          }else{
            idDespesaExtra = [];
            idDespesaExtra << 0
          }

        }

        if(p_loteMarcador) {

          arrayFilterLoteMarcador = p_loteMarcador;

          def idDespesaExtraLoteMarcador = [];
          for(origem in todosOrigensDE.findAll{ it.classificacaoDespesaExtra.despesaExtra.id in idDespesaExtra }) {

            lotesRegistro = origem?.liquidacaoOrigem?.empenho?.lotesMarcadores?:origem?.pagamentoOrigem?.empenho?.lotesMarcadores?:"";
            if(lotesRegistro != ""){
              for(i in arrayFilterLoteMarcador){
                if(lotesRegistro.expressao(~/$i/).encontrouPadrao() == true){
                  idDespesaExtraMarcador << origem.classificacaoDespesaExtra.despesaExtra.id;
                }
              }

            }

          }

          if(idDespesaExtraLoteMarcador.size() > 0) {
            idDespesaExtra = idDespesaExtraLoteMarcador.unique();
          }else{
            idDespesaExtra = [];
            idDespesaExtra << 0
          }

        }

      } // Fim do filtro pelas origens da despesa extra

      fonteRecursosClassifDE = Dados.contabilidade.v1.recursos.classificacoesDespesasExtras;
      camposRecursosClassifDE = "recursoVinculo(id,valor), recursoVinculo.entidade(id,nome), recursoVinculo.recurso(id,numero,descricao,superavitFinanceiro,recursoSuperavitFinanceiro(id,numero)),"
      camposRecursosClassifDE += "classificacaoDespesaExtra.retencao(id,descricao), classificacaoDespesaExtra.receitaExtra(id,descricao,tipo), "
      camposRecursosClassifDE += "classificacaoDespesaExtra.despesaExtra(id,data,valor), classificacaoDespesaExtra.despesaExtra(numeroCadastro.numero),"
      camposRecursosClassifDE += "classificacaoDespesaExtra.despesaExtra.baixa.data, classificacaoDespesaExtra.tipo"

      criterioRecursosClassifDE = (p_entidadeId != nulo ? "recursoVinculo.entidade.id in ($p_entidadeId)" : "recursoVinculo.entidade.id != 0")
      criterioRecursosClassifDE += " and classificacaoDespesaExtra.despesaExtra.baixa.data >= $dtInicial and classificacaoDespesaExtra.despesaExtra.baixa.data <= $dtFinal"

      if(p_tipoRecurso == "ORDINARIO") {
        criterioRecursosClassifDE += " and recursoVinculo.recurso.tipo = 'ORDINARIO'";
      }else if(p_tipoRecurso == "VINCULADO") {
        criterioRecursosClassifDE += " and recursoVinculo.recurso.tipo = 'VINCULADO'";
      }

      if(p_recurso) {
        criterioRecursosClassifDE += " and recursoVinculo.recurso.numero in ('$p_recurso')";
      }

      if(p_conteudo_nivel.size() > 0) {
        criterioRecursosClassifDE += " and (${filtroList.collect{"recursoVinculo.recurso.${it}"}.join(' or ')})"
      }

      if(idDespesaExtra.size() > 0 ) {
        criterioRecursosClassifDE += " and classificacaoDespesaExtra.despesaExtra.id in (${idDespesaExtra.join(',')})"
      }

      dadosRecursosClassifDE = fonteRecursosClassifDE.busca(campos: camposRecursosClassifDE,
                                                            criterio: criterioRecursosClassifDE)

      for(itemRecClassifDE in dadosRecursosClassifDE) {

        tipoExtra = "";
        idClassifExtra = "";
        if(itemRecClassifDE.classificacaoDespesaExtra.tipo == "RETENCAO_EXTRA") {
          idClassifExtra = itemRecClassifDE.classificacaoDespesaExtra.retencao.id;
          tipoExtra = itemRecClassifDE.classificacaoDespesaExtra.retencao.descricao;
        }else{
          idClassifExtra = itemRecClassifDE.classificacaoDespesaExtra.receitaExtra.id;
          tipoExtra = itemRecClassifDE.classificacaoDespesaExtra.receitaExtra.descricao;
        }

        numeroFormatado = "";
        if(p_visao in ["RO","RE"]){
          numeroRecurso = itemRecClassifDE.recursoVinculo.recurso.numero;
          descricaoRecurso = itemRecClassifDE.recursoVinculo.recurso.descricao;

          //? @CON-139257: Regra para demonstração do recurso com base no nível
          if(isRecursoByNivel) {
            numeroRecurso = numeroRecurso.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
            descricaoRecurso = (mapRecursos[numeroRecurso]?.descricao?:" ");
          }

          numeroFormatado = utilitarios.formatarCampo(mascaraRecurso, numeroRecurso);
          tipoExtra = descricaoRecurso;
        }

        //! TODO: REMOVER DEPOIS QUE O FILTRO FOR IMPLEMENTADO NA FONTE
        if(p_retencao && p_receitaExtra == null && idClassifExtra in listaRetencoesId == false){ continue };
        if(p_receitaExtra && p_retencao == null && idClassifExtra in listaReceitasExtraId == false){ continue };
        if(p_retencao && p_receitaExtra && (idClassifExtra in listaRetencoesId == false && idClassifExtra in listaReceitasExtraId == false)){ continue };
        if(p_tipoReceitaExtra && itemRecClassifDE.classificacaoDespesaExtra.receitaExtra.tipo in p_tipoReceitaExtra == false){ continue };
        if(p_categoriaRecurso == "PRINCIPAL" && itemRecClassifDE.recursoVinculo.recurso.superavitFinanceiro){ continue };
        if(p_categoriaRecurso == "SUPERAVIT" && itemRecClassifDE.recursoVinculo.recurso.superavitFinanceiro == false){ continue };

        // DEDUÇÃO DO VALOR DA ANULAÇÃO DA DESPESA EXTRA
        valorAnulacao = 0.0;

        chaveAnlDespExtra = [ idEntidade: itemRecClassifDE.recursoVinculo.entidade.id,
                              idDespExtra: itemRecClassifDE.classificacaoDespesaExtra.despesaExtra.id,
                              tipoClassifExtra: itemRecClassifDE.classificacaoDespesaExtra.tipo,
                              idClassifExtra: idClassifExtra,
                              idRecurso: itemRecClassifDE.recursoVinculo.recurso.id ];

        if(mapAnlDespExtra[chaveAnlDespExtra]) {
          valorAnulacao = mapAnlDespExtra[chaveAnlDespExtra].valorAnulacao
        }

        valorExtra = ((itemRecClassifDE.recursoVinculo?.valor?:0.0) - valorAnulacao);
        valorExtraAte = ((itemRecClassifDE.recursoVinculo?.valor?:0.0) - valorAnulacao);
        mes = itemRecClassifDE.classificacaoDespesaExtra.despesaExtra.baixa.data.format("MM").toInteger();

        if(p_tipoperiodo == "NO" && (mes.toInteger() < p_mesIni.toInteger())) {
          valorExtra = 0.0;
        }

        chave = [ tipoRegistro: "EXTRA",
                  numero: idClassifExtra,
                  numeroFormatado: numeroFormatado,
                  descricao: tipoExtra ]

        // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
        if(modelo in ["CLP"]) {

          chaveMes = getMes(mes).toUpperCase();

          valorList = valorExtra;

          if(mapaBalanceteDespesa[chave]) {
            detalhamentoMes = mapaBalanceteDespesa[chave].detalheMes;
            detalhamentoMes["$chaveMes"] = detalhamentoMes["$chaveMes"] + valorList;
            mapaBalanceteDespesa[chave] << [ detalheMes: detalhamentoMes ];
          }else{
            mapaBalanceteDespesa[chave] = [
              detalheMes : getListMonth(),
              p_visao    : p_visao,
            ];
            detalhamentoMes = mapaBalanceteDespesa[chave].detalheMes;
            detalhamentoMes["$chaveMes"] = detalhamentoMes["$chaveMes"] + valorList;
            mapaBalanceteDespesa[chave] << [ detalheMes: detalhamentoMes ];
          }

        }else{

          if(mapaBalanceteDespesa[chave]) {
            mapaBalanceteDespesa[chave] << [
              valorPrevisto        : mapaBalanceteDespesa[chave].valorPrevisto + 0,
              valorAtualizado      : mapaBalanceteDespesa[chave].valorAtualizado + 0,
              valorEmpenhado       : mapaBalanceteDespesa[chave].valorEmpenhado + 0,
              valorLiquidado       : mapaBalanceteDespesa[chave].valorLiquidado + 0,
              valorPago            : mapaBalanceteDespesa[chave].valorPago + valorExtra,
              valorBloqueado       : mapaBalanceteDespesa[chave].valorBloqueado + 0,
              valorEmpenhadoAnulado: mapaBalanceteDespesa[chave].valorEmpenhadoAnulado + 0,
              valorLiquidadoAnulado: mapaBalanceteDespesa[chave].valorLiquidadoAnulado + 0,
              valorPagoAte         : mapaBalanceteDespesa[chave].valorPagoAte + valorExtraAte,
              valorBaixadoAnulado  : mapaBalanceteDespesa[chave].valorBaixadoAnulado + valorAnulacao,
              valorProgramado      : mapaBalanceteDespesa[chave].valorProgramado + 0
            ];
          }else{
            mapaBalanceteDespesa[chave] = [
              entidadeID           : itemRecClassifDE.recursoVinculo.entidade.id,
              entidadeDespesa      : itemRecClassifDE.recursoVinculo.entidade.nome,
              valorPrevisto        : 0,
              valorAtualizado      : 0,
              valorEmpenhado       : 0,
              valorLiquidado       : 0,
              valorPago            : valorExtra,
              valorBloqueado       : 0,
              valorEmpenhadoAte    : 0,
              valorLiquidadoAte    : 0,
              valorPagoAte         : valorExtraAte,
              valorBloqueadoAte    : 0,
              valorEmpenhadoAnulado: 0,
              valorLiquidadoAnulado: 0,
              valorBaixadoAnulado  : valorAnulacao,
              valorProgramado      : 0,
              p_visao              : p_visao
            ];
          }

        } // FIM listMonth

      } // FIM DO FOR PARA dadosRecursosClassifDE

      fonteBalanceteMensalRecurso = Dados.contabilidade.v1.balanceteMensalRecurso;

      camposBalanceteMensalRecurso = "mes, valorAjusteExtra, retencaoExercicio.retencao(id,descricao,tipo,pagamentoAntecipado), receitaExtraExercicio.receitaExtra(id,descricao,tipo),"
      camposBalanceteMensalRecurso += " entidade(id,nome), recurso(id,numero,descricao,tipo,superavitFinanceiro), receita(id,numero,natureza(numero,nivel))"

      filtroBalanceteMensalRecurso = "exercicio.ano = $p_exercicio and mes = $mes and (receitaExtra.id > 0 or retencao.id > 0)"

      if(p_entidadeId) {
        filtroBalanceteMensalRecurso += " and entidade.id in ($p_entidadeId)"; 
      }

      if(p_categoriaRecurso == "PRINCIPAL") {
        criterioMovBalDespesa += " and (recurso.superavitFinanceiro = false)";
      }else if(p_categoriaRecurso == "SUPERAVIT") {
        criterioMovBalDespesa += " and (recurso.superavitFinanceiro = true)";
      }

      if(p_retencao && p_receitaExtra && p_receitaExtra != -1) {
        filtroBalanceteMensalRecurso += " and (retencaoExercicio.id in ($p_retencao) or receitaExtraExercicio.id in ($p_receitaExtra))"
      }else if(p_retencao) {
        filtroBalanceteMensalRecurso += " and retencaoExercicio.id in ($p_retencao)"
      }else if(p_receitaExtra) {
        filtroBalanceteMensalRecurso += " and receitaExtraExercicio.id in ($p_receitaExtra)"
      }

      if(p_tipoReceitaExtra){
        def tipos = p_tipoReceitaExtra.collect { "'$it'" }.join(',')
        filtroBalanceteMensalRecurso += " and receitaExtra.tipo in ($tipos)";
      }

      if(p_tipoRecurso == "ORDINARIO") {
        filtroBalanceteMensalRecurso += " and recurso.tipo = 'ORDINARIO'";
      }else if(p_tipoRecurso == "VINCULADO") {
        filtroBalanceteMensalRecurso += " and recurso.tipo = 'VINCULADO'";
      }

      if(p_recurso) {
        filtroBalanceteMensalRecurso += " and recurso.numero in ('$p_recurso')";
      }

      if(p_conteudo_nivel.size() > 0) {
        filtroBalanceteMensalRecurso += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')})"
      }

      dadosBalanceteMensalRecurso = fonteBalanceteMensalRecurso.busca(campos: camposBalanceteMensalRecurso,
                                                                      criterio: filtroBalanceteMensalRecurso,
                                                                      ordenacao: "mes, entidade.id")

      for(itemBMR in dadosBalanceteMensalRecurso) {
        //mes = itemBMR.mes;

        descricaoExtra = (itemBMR.retencaoExercicio.retencao.descricao != "" ? itemBMR.retencaoExercicio.retencao.descricao : 
                          (itemBMR.receitaExtraExercicio.receitaExtra.descricao != "" ? itemBMR.receitaExtraExercicio.receitaExtra.descricao : ""));

        tipoExtra = "";
        idClassifExtra = "";

        if(itemBMR.retencaoExercicio.retencao.tipo == "EXTRAORCAMENTARIA") {
          idClassifExtra = itemBMR.retencaoExercicio.retencao.id;
          tipoExtra = itemBMR.retencaoExercicio.retencao.descricao;
        }else{
          idClassifExtra = itemBMR.receitaExtraExercicio.receitaExtra.id;
          tipoExtra = itemBMR.receitaExtraExercicio.receitaExtra.descricao;
        }

        numeroFormatado = "";
        if(p_visao in ["RO","RE"]){
          numeroRecurso = itemBMR.recurso.numero;
          descricaoRecurso = itemBMR.recurso.descricao;

          //? @CON-139257: Regra para demonstração do recurso com base no nível
          if(isRecursoByNivel) {
            numeroRecurso = numeroRecurso.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
            descricaoRecurso = (mapRecursos[numeroRecurso]?.descricao?:" ");
          }

          numeroFormatado = utilitarios.formatarCampo(mascaraRecurso, numeroRecurso);
          tipoExtra = descricaoRecurso;
        }

        valorExtra = (itemBMR.valorAjusteExtra < 0 ? itemBMR.valorAjusteExtra?:0.0 : 0.0);
        valorExtra = valorExtra * -1
        valorExtraAte =  (itemBMR.valorAjusteExtra < 0 ? itemBMR.valorAjusteExtra?:0.0 : 0.0);
        valorExtraAte = valorExtraAte * -1

        if(p_tipoperiodo == "NO" && (mes.toInteger() < p_mesIni.toInteger())) {
          valorExtra = 0.0;
        }

        chave = [ tipoRegistro: "EXTRA",
                  numero: idClassifExtra,
                  numeroFormatado: numeroFormatado,
                  descricao: tipoExtra ]

        // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
        if(modelo in ["CLP"]) {

          chaveMes = getMes(mes).toUpperCase();

          valorList = valorExtra;

          if(mapaBalanceteDespesa[chave]) {
            detalhamentoMes = mapaBalanceteDespesa[chave].detalheMes;
            detalhamentoMes["$chaveMes"] = detalhamentoMes["$chaveMes"] + valorList;
            mapaBalanceteDespesa[chave] << [ detalheMes: detalhamentoMes ];
          }else{
            mapaBalanceteDespesa[chave] = [
              detalheMes : getListMonth(),
              p_visao    : p_visao,
            ];
            detalhamentoMes = mapaBalanceteDespesa[chave].detalheMes;
            detalhamentoMes["$chaveMes"] = detalhamentoMes["$chaveMes"] + valorList;
            mapaBalanceteDespesa[chave] << [ detalheMes: detalhamentoMes ];
          }

        }else{
          if(mapaBalanceteDespesa[chave]) {
            mapaBalanceteDespesa[chave] << [
              valorPrevisto        : mapaBalanceteDespesa[chave].valorPrevisto + 0,
              valorAtualizado      : mapaBalanceteDespesa[chave].valorAtualizado + 0,
              valorEmpenhado       : mapaBalanceteDespesa[chave].valorEmpenhado + 0,
              valorLiquidado       : mapaBalanceteDespesa[chave].valorLiquidado + 0,
              valorPago            : mapaBalanceteDespesa[chave].valorPago + valorExtra,
              valorBloqueado       : mapaBalanceteDespesa[chave].valorBloqueado + 0,
              valorEmpenhadoAnulado: mapaBalanceteDespesa[chave].valorEmpenhadoAnulado + 0,
              valorLiquidadoAnulado: mapaBalanceteDespesa[chave].valorLiquidadoAnulado + 0,
              valorPagoAte         : mapaBalanceteDespesa[chave].valorPagoAte + valorExtraAte,
              valorBaixadoAnulado  : mapaBalanceteDespesa[chave].valorBaixadoAnulado /*+ valorAnulacao*/,
              valorProgramado      : mapaBalanceteDespesa[chave].valorProgramado + 0
            ];
          }else{
            mapaBalanceteDespesa[chave] = [
              entidadeID           : itemBMR.entidade.id,,
              entidadeDespesa      : itemBMR.entidade.nome,
              valorPrevisto        : 0,
              valorAtualizado      : 0,
              valorEmpenhado       : 0,
              valorLiquidado       : 0,
              valorPago            : valorExtra,
              valorBloqueado       : 0,
              valorEmpenhadoAte    : 0,
              valorLiquidadoAte    : 0,
              valorPagoAte         : valorExtraAte,
              valorBloqueadoAte    : 0,
              valorEmpenhadoAnulado: 0,
              valorLiquidadoAnulado: 0,
              valorBaixadoAnulado  : 0,
              valorProgramado      : 0,
              p_visao              : p_visao
            ];
          }
        } // FIM listMonth

      } // FIM DO FOR PARA dadosRecursosClassifDE

    } // FIM DO FOR MESES

  } // FIM DO p_demonstrarDespesas

  totalDespesaLOA = 0.00;

  if(modelo in ["SDP"]) {

    dadosDespesasLOA = Dados.contabilidade.v1.loa.despesas.busca(campos: "metaFinanceira",
                                                                 criterio: "loa.exercicio.ano = $p_exercicio")
    for(itemDespesas in dadosDespesasLOA) {
      totalDespesaLOA += itemDespesas.metaFinanceira;
    }

  }

  // ASSINATURAS
  criterioRegex = ['NOTA','TODAS']
  listaAssinaturas = [] 
  listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                               false,
                                               ordemAcertividadeAssinatura,
                                               criterioRegex)

  esquema = [
    cabecalho: Esquema.caracter,
    periodoEmissao: Esquema.caracter,
    entidadeID: Esquema.caracter,
    entidadeDespesa: Esquema.caracter,
    numeroFormatado: Esquema.caracter,
    numero: Esquema.numero,
    quebra: Esquema.caracter,
    descricaoQuebra: Esquema.caracter,
    segundaQuebra: Esquema.caracter,
    descricaoSegundaQuebra: Esquema.caracter,
    terceiraQuebra: Esquema.caracter,
    descricaoTerceiraQuebra: Esquema.caracter,
    isPrimeiraQuebra: Esquema.caracter,
    isSegundaQuebra: Esquema.caracter,
    isTerceiraQuebra: Esquema.caracter,
    descricao: Esquema.caracter,
    valorPrevisto: Esquema.numero,
    valorAtualizado: Esquema.numero,
    valorBloqueado: Esquema.numero,
    percBloqueado: Esquema.numero,
    valorBloqueadoAte: Esquema.numero,
    valorEmpenhado: Esquema.numero,
    percEmpenhado: Esquema.numero,
    valorEmpenhadoAte: Esquema.numero,
    valorLiquidado: Esquema.numero,
    valorLiquidadoAte: Esquema.numero,
    valorPago: Esquema.numero,
    valorPagoAte: Esquema.numero,
    valorEmpenhadoAnulado: Esquema.numero,
    valorLiquidadoAnulado: Esquema.numero,
    valorBaixadoAnulado: Esquema.numero,
    saldoDespesa: Esquema.numero,
    percSaldoDespesa: Esquema.numero,
    percSaldoDespesaEntidade: Esquema.numero,
    valorJaneiro: Esquema.numero,
    valorFevereiro: Esquema.numero,
    valorMarco: Esquema.numero,
    valorAbril: Esquema.numero,
    valorMaio: Esquema.numero,
    valorJunho: Esquema.numero,
    valorJulho: Esquema.numero,
    valorAgosto: Esquema.numero,
    valorSetembro: Esquema.numero,
    valorOutubro: Esquema.numero,
    valorNovembro: Esquema.numero,
    valorDezembro: Esquema.numero,
    valorTotalMeses: Esquema.numero,
    totalDespesaLOA: Esquema.numero,
    listaAssinaturas: Esquema.lista(Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
    tipoRegistro: Esquema.caracter,
    siaficIdentificacao: Esquema.caracter
  ];

  fonte = Dados.dinamico.v2.novo(esquema);

  cabecalho = (p_demonstrarDespesas == "E" ? "Despesas extraorçamentárias" : ((descquebra(p_quebra) != "") ? descquebra(p_quebra) : "").concat((descquebra(p_segunda_quebra) != "") ? " / ".concat(descquebra(p_segunda_quebra)) : "").concat((descquebra(p_terceira_quebra) != "") ? " / ".concat(descquebra(p_terceira_quebra)) : "").concat((descquebra(p_quebra) != "" || descquebra(p_segunda_quebra) != "" || descquebra(p_terceira_quebra) != "" ) ? " / ".concat(descvisao(p_visao)) : descvisao(p_visao)));

  for(map in mapaBalanceteDespesa.sort{a, b -> b.key.tipoRegistro <=> a.key.tipoRegistro}) {

    if(modelo in ["CLE","CLL","CLP","PM","PB"] && map.value.detalheMes.values().sum() == 0.00){
      continue
    }

    switch (modelo){
      case {it -> it == "SD" && map.value.valorPrevisto == 0.00 && map.value.valorAtualizado == 0.00 && map.value.valorEmpenhado == 0.00 && map.value.valorBloqueado == 0.00 } : continue; break;
      case {it -> it == "ES" && map.value.valorPrevisto == 0.00 && map.value.valorAtualizado == 0.00 && map.value.valorEmpenhado == 0.00 && map.value.valorLiquidado == 0.00 && map.value.valorPago == 0.00 && map.value.valorEmpenhadoAte == 0.00 && map.value.valorLiquidadoAte == 0.00 && map.value.valorPagoAte == 0.00 } : continue; break;
      case {it -> it == "EA" && map.value.valorPrevisto == 0.00 && map.value.valorAtualizado == 0.00 && map.value.valorEmpenhado == 0.00 && map.value.valorLiquidado == 0.00 && map.value.valorPago == 0.00 &&  map.value.valorEmpenhadoAnulado == 0.00 && map.value.valorLiquidadoAnulado == 0.00 && map.value.valorBaixadoAnulado == 0.00 } : continue; break;
      case {it -> it == "DI" && map.value.valorPrevisto == 0.00 }: continue; break;
      case {it -> it == "DA" && map.value.valorAtualizado == 0.00 }: continue; break;
      case {it -> it == "BL" && (map.value.valorBloqueado == 0.00 && map.value.valorBloqueadoAte == 0.00) }: continue; break;
      case {it -> it == "EMP" && (map.value.valorEmpenhado == 0.00 && map.value.valorEmpenhadoAte == 0.00) }: continue; break;
      case {it -> it == "LIQ" && (map.value.valorLiquidado == 0.00 && map.value.valorLiquidadoAte == 0.00) }: continue; break;
      case {it -> it == "PAGO" && (map.value.valorPago == 0.00 && map.value.valorPagoAte == 0.00) } : continue; break;
    }

    if(p_visao in ["NPO","NPE","ND_RLOA","RO","RE"]){
      numeroRel = map.key.numero
    }else{
      numeroRel = Long.valueOf(""+map.key.numero?:0)
    }

    if(map.key.descricao != ""){
      valorPrevisto = map.value?.valorPrevisto?:0.00
      valorAtualizado = map.value?.valorAtualizado?:0.00
      valorEmpenhado = map.value?.valorEmpenhado?:0.00
      valorEmpenhadoAte = map.value?.valorEmpenhadoAte?:0.00
      valorLiquidado = map.value?.valorLiquidado?:0.00
      valorLiquidadoAte = map.value?.valorLiquidadoAte?:0.00
      valorPago = map.value?.valorPago?:0.00
      valorPagoAte = map.value?.valorPagoAte?:0.00
    }else{
      valorPrevisto = 0.00
      valorAtualizado = 0.00
      valorEmpenhado = 0.00
      valorEmpenhadoAte = 0.00
      valorLiquidado = 0.00
      valorLiquidadoAte = 0.00
      valorPago = 0.00
      valorPagoAte = 0.00
    }

    fonte.inserirLinha([
      cabecalho: cabecalho,
      periodoEmissao: periodoEmissao,
      numero: (map.key.tipoRegistro == "EXTRA" ? 0 : numeroRel),
      quebra: p_quebra in ["QO_N1","QO_N2","QO_N3"] ? formataOrganograma(map?.key?.quebra?:'',p_quebra, niveisOrganogramas) : map?.key?.quebra?:'',
      descricaoQuebra: map?.key?.descricaoQuebra?:'',
      segundaQuebra: p_segunda_quebra in ["QO_N1","QO_N2","QO_N3"] ? formataOrganograma(map?.key?.segundaQuebra?:'',p_segunda_quebra, niveisOrganogramas) : map?.key?.segundaQuebra?:'',
      descricaoSegundaQuebra: map?.key?.descricaoSegundaQuebra?:'',
      terceiraQuebra: p_terceira_quebra in ["QO_N1","QO_N2","QO_N3"] ? formataOrganograma(map?.key?.terceiraQuebra?:'',p_terceira_quebra, niveisOrganogramas) : map?.key?.terceiraQuebra?:'',
      descricaoTerceiraQuebra: map?.key?.descricaoTerceiraQuebra?:'',
      isPrimeiraQuebra: isPrimeiraQuebra,
      isSegundaQuebra: isSegundaQuebra,
      isTerceiraQuebra: isTerceiraQuebra,
      numeroFormatado: p_visao in ["O_N1","O_N2","O_N3"] ? formataOrganograma(map.key.numeroFormatado,p_visao, niveisOrganogramas) : map.key.numeroFormatado,
      descricao: map.key.descricao,
      entidadeID: map.value?.entidadeID?:"",
      entidadeDespesa: map.value?.entidadeDespesa?:"",
      valorPrevisto: valorPrevisto,
      valorAtualizado: valorAtualizado,
      valorBloqueado: map.value?.valorBloqueado?:0.00,
      percBloqueado: ((modelo in ["SDP"] && map.value?.valorAtualizado?:0.00 > 0.00) ? Numeros.arredonda(((map.value.valorBloqueado / map.value.valorAtualizado) *100), 2) : 0.00),
      valorBloqueadoAte: map.value?.valorBloqueadoAte?:0.00,
      valorEmpenhado: valorEmpenhado,
      percEmpenhado: ((modelo in ["SDP"] && map.value?.valorAtualizado?:0.00 > 0.00) ? Numeros.arredonda(((map.value.valorEmpenhado / map.value.valorAtualizado) *100), 2) : 0.00),
      valorEmpenhadoAte: valorEmpenhadoAte,
      valorLiquidado: valorLiquidado,
      valorLiquidadoAte: valorLiquidadoAte,
      valorPago: valorPago,
      valorPagoAte: valorPagoAte,
      valorEmpenhadoAnulado: map.value?.valorEmpenhadoAnulado?:0.00,
      valorLiquidadoAnulado: map.value?.valorLiquidadoAnulado?:0.00,
      valorBaixadoAnulado: map.value?.valorBaixadoAnulado?:0.00,
      saldoDespesa: (modelo in ["SD","SDP"] ? (map.value.valorAtualizado - (map.value.valorBloqueado + map.value.valorEmpenhado)) : 0.00),
      percSaldoDespesa: ((modelo in ["SDP"] && map.value?.valorAtualizado?:0.00 > 0.00) ? Numeros.arredonda((((map.value.valorAtualizado - (map.value.valorBloqueado + map.value.valorEmpenhado)) / map.value.valorAtualizado) * 100), 2) : 0.00),
      percSaldoDespesaEntidade: ((modelo in ["SDP"] && totalDespesaLOA > 0.00) ? Numeros.arredonda((((map.value.valorAtualizado - (map.value.valorBloqueado + map.value.valorEmpenhado)) / totalDespesaLOA) * 100), 2) : 0.00),
      valorJaneiro: ((modelo in ["CLE","CLL","CLP","PM","PB"]) ? map.value?.detalheMes["JANEIRO"] : 0.00),
      valorFevereiro: ((modelo in ["CLE","CLL","CLP","PM","PB"]) ? map.value?.detalheMes["FEVEREIRO"] : 0.00),
      valorMarco: ((modelo in ["CLE","CLL","CLP","PM","PB"]) ? map.value?.detalheMes["MARCO"] : 0.00),
      valorAbril: ((modelo in ["CLE","CLL","CLP","PM","PB"]) ? map.value?.detalheMes["ABRIL"] : 0.00),
      valorMaio: ((modelo in ["CLE","CLL","CLP","PM","PB"]) ? map.value?.detalheMes["MAIO"] : 0.00),
      valorJunho: ((modelo in ["CLE","CLL","CLP","PM","PB"]) ? map.value?.detalheMes["JUNHO"] : 0.00),
      valorJulho: ((modelo in ["CLE","CLL","CLP","PM","PB"]) ? map.value?.detalheMes["JULHO"] : 0.00),
      valorAgosto: ((modelo in ["CLE","CLL","CLP","PM","PB"]) ? map.value?.detalheMes["AGOSTO"] : 0.00),
      valorSetembro: ((modelo in ["CLE","CLL","CLP","PM","PB"]) ? map.value?.detalheMes["SETEMBRO"] : 0.00),
      valorOutubro: ((modelo in ["CLE","CLL","CLP","PM","PB"]) ? map.value?.detalheMes["OUTUBRO"] : 0.00),
      valorNovembro: ((modelo in ["CLE","CLL","CLP","PM","PB"]) ? map.value?.detalheMes["NOVEMBRO"] : 0.00),
      valorDezembro: ((modelo in ["CLE","CLL","CLP","PM","PB"]) ? map.value?.detalheMes["DEZEMBRO"] : 0.00),
      valorTotalMeses: ((modelo in ["CLE","CLL","CLP","PM","PB"]) ? map.value?.detalheMes.values().sum() : 0.00),
      totalDespesaLOA: totalDespesaLOA,
      listaAssinaturas: listaAssinaturas,
      tipoRegistro: (map.key.tipoRegistro == "EXTRA" ? 2 : 1),
      siaficIdentificacao: siaficIdentificacao 
    ]);
  }

  retornar fonte;

} catch (msgError) {
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "BALANCETE-DESP", isMsgApp: false);
  suspender("${msgError.toString()}");
}

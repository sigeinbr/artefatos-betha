// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

// criando esquema
esquema = [
  idEntidade : Esquema.caracter,
  nomeEntidade : Esquema.caracter,
  numeroEmpenho : Esquema.caracter,
  anoEmpenho : Esquema.caracter,
  tipoEmpenho : Esquema.caracter,
  numProcesso : Esquema.caracter,
  anoProcesso : Esquema.caracter,
  especificacao : Esquema.caracter,
  data : Esquema.data,
  numContaCredor : Esquema.caracter,
  digContaCredor : Esquema.caracter,
  numFuncao : Esquema.caracter,
  numSubfuncao : Esquema.caracter,
  numPrograma : Esquema.caracter,
  numRecurso : Esquema.caracter,
  numAcao : Esquema.caracter,
  numDespesa : Esquema.caracter,
  numNaturezaDesp : Esquema.caracter,
  numNaturezaEmp : Esquema.caracter,
  idCredor : Esquema.caracter,
  idEmpenho : Esquema.caracter,
  nomeCredor : Esquema.caracter,
  valorEmpenhadoBruto : Esquema.numero,
  valorEmpenhadoAnulado : Esquema.numero,
  valorLiquidadoBruto : Esquema.numero,
  valorLiquidadoAnulado : Esquema.numero,
  valorBaixadoBruto : Esquema.numero,
  valorBaixadoAnulado : Esquema.numero,
  valorRetidoBruto : Esquema.numero,
  valorRetidoAnulado : Esquema.numero,
  valorPagoRestosPagarProcessados : Esquema.numero,
  valorPagoRestosPagarNaoProcessados : Esquema.numero,
  valorPagoAnuladoRestosPagarProcessados : Esquema.numero,
  valorPagoAnuladoRestosPagarNaoProcessados : Esquema.numero,
  saldoBaixado : Esquema.numero,
  saldoAnulado : Esquema.numero,
  saldoPagar : Esquema.numero,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  siaficIdentificacao: Esquema.caracter
];

// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

// acessando os dados do parâmetro
ids = parametros.id.selecionados.valor
isAmbiente = (Integer.valueOf(ids[0]) == 0) ? false : true  
empenhos = parametros.numero.valor?:nulo; 
entidade= parametros.entidade?.valor?:nulo; 
credor  = parametros.credor.valor?:nulo;
dataIni = parametros.dataIni?.valor?:nulo;

if(dataIni != nulo){
  anoDataIni = Datas.ano(dataIni)
  dataIni = dataIni.format("yyyy-MM-dd");
}


dataFim = parametros.dataFim?.valor?:nulo;
if(dataFim != nulo){
  exercicio = Datas.ano(dataFim);
  dataFim = dataFim.format("yyyy-MM-dd");
}

if(isAmbiente == false && (dataIni == null || dataFim == null)){
  suspender("\n[ERRO] - Para emissão a emissão do relatório, é necessário informar a data inicial e a data final!")
}


p_tipoRecurso      = parametros.p_tipoRecurso?.selecionado?.valor?:nulo;
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:nulo;
p_nivelRecurso     = (parametros.p_nivelRecurso.valor != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null
p_conteudoNivel    = parametros.p_conteudoNivel?.selecionados?.valor?:nulo;
recurso     = parametros.recurso?.selecionados?.valor?:nulo;
numeroDespesa =  parametros.numeroDespesa?.valor?:nulo;
p_natureza = parametros.natureza?.valor?:nulo;
organograma = parametros.organograma?.selecionados.valor?:nulo;
funcao = parametros.funcao?.selecionados?.valor?:nulo;
subFuncao = parametros.subFuncao?.selecionados?.valor?:nulo;
programa = parametros.programa?.selecionados?.valor?:nulo;
acao   = parametros.acao?.selecionados?.valor?:nulo;
nao_incluir_empenho_tipo = parametros.nao_incluir_empenho_tipo?.selecionados?.valor?:nulo;
anoProcesso = parametros.anoProcesso?.valor?:nulo;
numeroProcesso = parametros.numeroProcesso?.valor?:nulo;
identificador = parametros.identificador?.selecionados?.valor?:nulo;
valorInicial = parametros.valorInicial?.valor?:nulo;
valorFinal = parametros.valorFinal?.valor?:nulo;
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_nivelAcao = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null
p_conteudo_acao = parametros?.p_conteudo_acao?.selecionados?.valor?:[]
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[]

if(p_conteudoNivel != null && p_nivelRecurso == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(recurso != null && p_conteudoNivel != null){ // quando tiver filtro por recurso e por nível deve 
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_nivelRecurso != null && p_conteudoNivel == null){
  suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")
  
}

// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;
//montando dados para executar o filtro do organograma corretamente
if(isAmbiente){
  for(e in Dados.contabilidade.v1.empenhos.busca(campos: "exercicio.ano" , criterio : "id = ${ids[0]}")){
    exercicio = e.exercicio.ano
    break;
  }
  configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
}else{
  configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
}

// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
// imprimir "listaAssinaturas: $listaAssinaturas"

// ORGANOGRAMAS
if(p_conteudo_organograma.size() > 0 && p_nivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(organograma != null && p_conteudo_organograma.size() > 0){ // quando tiver filtro por organograma e por nível deve 
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}


def filtroListOrg = [];
def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configOrganograma(id)",criterio : "exercicio.ano = $exercicio", primeiro : true)?.configOrganograma?.id?:null
def niveisOrganogramas = []
if(p_conteudo_organograma.size() > 0){
  if(idConfigOrganograma == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de organograma valida!")
  }
  niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigOrganograma"
  ).collect{it}.sort{it.nivel}
  for(it in p_conteudo_organograma){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível organograma' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisOrganogramas.findAll{it.nivel < p_nivelOrganograma}.size() > 0) ? niveisOrganogramas.findAll{it.nivel < p_nivelOrganograma}.digitos.sum() : 0
  def nvOrganograma = niveisOrganogramas.find{it.nivel == p_nivelOrganograma}
  for(it in p_conteudo_organograma){
    def aux = nvOrganograma.digitos - "$it".tamanho()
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
if(acao != null && p_conteudo_acao.size() > 0){ // quando tiver filtro por acao e por nível deve 
  suspender("\n[ERRO] - Não podemos aplicar o filtro por ação e por conteúdo do nível de um ação ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}


def filtroListAcao = [];
def idConfigAcao = Dados.contabilidade.v1.acoes.busca(criterio: "ppa.quadrienio.inicio <= $exercicio and ppa.quadrienio.fim >= $exercicio", campos: "configuracaoAcao(id)", primeiro : true)?.configuracaoAcao?.id?:null
def niveisAcoes = []
if(p_conteudo_acao.size() > 0){
  if(idConfigAcao == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de ação valida!")
  }
  niveisAcoes = Dados.contabilidade.v1.niveisConfiguracoesAcoes.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracaoAcao.id = $idConfigAcao"
  ).collect{it}.sort{it.nivel}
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

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      // pegando as formatações das mascaras de configurações do sistema
      mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

idOrganograma = idOrganograma.id;
se(organograma){
  organograma = organograma.sort{it}
}
p_organograma_aux = ""


fonteMovimentoEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;

// CORREÇÃO: filtros de recurso aplicados em memória (vínculo + detalhamento)
recursoIdsFiltro = []     // ids dos recursos selecionados no parâmetro "recurso"
filtroNivelRecurso = []   // posições/conteúdos do filtro por nível do recurso

camposFonte  = "tipoRegistro, entidade(id,nome), empenho(id, valor,data, tipo, identificador, especificacao), empenho.numeroCadastro.numero, "
camposFonte += "empenho.recursoVinculo.recurso(id,numero), empenho.recursoVinculoDetalhamento.recurso(id,numero), empenho.despesa.numero, empenho.exercicio.ano, empenho.credor(id,nome), "
camposFonte += "empenho.processoAdministrativo(numeroProcesso,anoProcesso), valorEmpenhadoBruto, valorEmpenhadoAnulado, empenho.credor.tipo, "
camposFonte += "valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado,valorLiquidadoBruto,"
camposFonte += "valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarNaoProcessados,"
camposFonte += "valorCanceladoRestosPagarProcessados, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados,"
camposFonte += "valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados, empenho.contaBancariaCredor.conta(numero,digito),"
camposFonte += "empenho.contaBancariaCredor.credor.nome, empenho.despesa.programa.numero, empenho.despesa.acao.numero,"
camposFonte += "empenho.despesa.funcao.numero, empenho.despesa.subfuncao.numero, empenho.despesa.natureza.numero, empenho.natureza.numero"

if(isAmbiente){
  criterioFonte = "tipoRegistro = 'EMPENHO' and empenho.id in (${ids.join(',')})";
}else{
  criterioFonte = "tipoRegistro = 'EMPENHO' ";
  if(valorInicial != nulo && valorFinal != nulo){
    criterioFonte +=" and (empenho.valor >= $valorInicial and empenho.valor <= $valorFinal)";  
  }else{
    if(valorInicial != nulo && (valorFinal == nulo || valorFinal == "")){
      criterioFonte +=" and (empenho.valor >= $valorInicial)";        
    }else{  
      if(valorInicial == nulo && (valorFinal != nulo || valorFinal == "")){
        criterioFonte +=" and (empenho.valor <= $valorFinal)";      
      }
    }  
  }
  
  if(nao_incluir_empenho_tipo){
    criterioFonte += " and (";
    percorrer(nao_incluir_empenho_tipo){ tipoEmp ->
      if(indice == 0){
        criterioFonte += "empenho.tipo not in ('$tipoEmp')"; 
      } else {
        criterioFonte +=" and empenho.tipo not in ('$tipoEmp')"; 
      }    
    }
    criterioFonte += ")";
  }
  
  if(identificador){
    criterioFonte += " and (";
    percorrer(identificador){ ident ->     
      if(indice == 0){
        criterioFonte += "empenho.identificador in ('$ident')"; 
      } else {
        criterioFonte +=" or empenho.identificador in ('$ident')"; 
      }    
    }
    criterioFonte += ")";
  }
  
  if(anoProcesso){
    criterioFonte += " and processoAdministrativo.anoProcesso in ($anoProcesso)";
  }
  
  if(numeroProcesso){
    criterioFonte += " and processoAdministrativo.numero in ($numeroProcesso)";
  }
  
  parametrosCredores = [];
  if(credor){
    credor = credor.dividir(~/,/)
    percorrer(credor){
      parametrosCredores << Integer.valueOf(item)
    }
  }
  
  if(entidade) { 
    entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
    criterioFonte += " and entidade.id in ($entidade)"; 
  }
  
  if(credor){
    credorAux = credor.join(",")
    criterioFonte += " and credor.id in ($credorAux)"; 
  }
  
  if(numeroDespesa) {
    numeroDespesa = ("" + numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
    criterioFonte += " and despesa.numero in ($numeroDespesa)";    
  }
  
  if (empenhos){
    empenhos = Caracteres.esquerda(""+empenhos,10000)
    empenhos = Caracteres.substituir(empenhos,"]", "");
    empenhos = Caracteres.substituir(empenhos,"[", "");
    
    empenhos = empenhos.expressao(~/["|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("");
    empenhos = ("" + empenhos).expressao(~/[\[\]]/).substituirPor("");
    criterioFonte += " and empenho.numero in ($empenhos)";
  }
  
  // ADICIONA FILTRO PELO TIPO DO RECURSO
  if(p_tipoRecurso == "ORDINARIO"){
    criterioFonte += " and recurso.tipo = 'ORDINARIO'";
  }else if(p_tipoRecurso == "VINCULADO"){
    criterioFonte += " and recurso.tipo = 'VINCULADO'";
  }
  
  // Adiciona filtro pela categoria do recurso
  if(p_categoriaRecurso == 'PRINCIPAL'){
    criterioFonte += " and recurso.superavitFinanceiro = false"
  }else if(p_categoriaRecurso == 'SUPERAVIT'){
    criterioFonte += " and recurso.superavitFinanceiro = true"
  }
  
  // Adiciona filtro pelo conteúdo do nível do recurso
  def filtroList = []
  def idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $exercicio", primeiro : true)?.configRecurso?.id?:null
  def niveisRecurso = []
  if(p_conteudoNivel != null){
    if(idConfigRecurso == null){
      suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
    }
    niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
      campos: "nivel, descricao, digitos",
      criterio : "configuracao.id = $idConfigRecurso"
    ).collect{it}.sort{it.nivel}
    for(it in p_conteudoNivel){
      if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
        suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
      }
    }
    // CORREÇÃO: mantém o conteúdo como texto (sem Integer.valueOf) para não perder
    // zeros à esquerda (ex.: "000" virava 0), o que gerava o LIKE com tamanho errado
    p_conteudoNivel = p_conteudoNivel.collect{ ("" + it).trim() }
    def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivelRecurso}.digitos.sum() : 0
    def nvRecurso = niveisRecurso.find{it.nivel == p_nivelRecurso}
    for(it in p_conteudoNivel){
      def aux = nvRecurso.digitos - "$it".tamanho()
      if(aux < 0){
        suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      // imprimir "numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'"
      filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
      // CORREÇÃO: guarda a posição do conteúdo dentro do número do recurso para
      // filtrar em memória (ver recursoAtendeFiltro), equivalente ao LIKE anterior
      filtroNivelRecurso.add([inicio: qtdAnt + aux, fim: qtdAnt + nvRecurso.digitos, conteudo: "$it"])
    }
    // CORREÇÃO: o empenho pode estar vinculado ao recurso principal (recursoVinculo)
    // ou ao recurso detalhado (recursoVinculoDetalhamento). O filtro anterior
    // ("recurso.numero like ..." no critério) considerava apenas o vínculo principal,
    // fazendo com que recursos detalhados (ex.: 1.540.000.1072) não retornassem dados.
    // Como o critério da fonte não aceita os caminhos do detalhamento, o filtro exato
    // é aplicado em memória na closure recursoAtendeFiltro.
    // PERFORMANCE: quando o nível filtrado NÃO é o último (detalhamento), o vínculo e o
    // detalhamento compartilham esses dígitos, então o LIKE é mantido no critério como
    // pré-filtro. Se o nível filtrado for o último, não há pré-filtro possível.
    def ultimoNivelRecurso = niveisRecurso.collect{ it.nivel }.max()
    if(p_nivelRecurso < ultimoNivelRecurso){
      criterioFonte += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')})"
    }
  }

  //imprimir "criterioFonte: $criterioFonte"

  if(recurso) {
    // CORREÇÃO: considera tanto o recurso do vínculo principal quanto o recurso
    // do detalhamento. Antes era "recurso.id in (...)" no critério, que não
    // encontrava empenhos vinculados a recursos detalhados (ex.: 1.540.000.1072).
    // O filtro exato é aplicado em memória na closure recursoAtendeFiltro.
    recursoIdsFiltro = recurso.collect{ ("" + it).trim() }

    // PERFORMANCE: pré-filtro no critério pela "família" do recurso selecionado,
    // ou seja, todos os níveis exceto o último (detalhamento). Ex.: para 1.540.000.1072
    // o critério fica "recurso.numero like '1540000%'", que alcança o recurso do
    // vínculo sem trazer os empenhos de todos os recursos do período.
    if(idConfigRecurso != null){
      def niveisPreFiltro = Dados.contabilidade.v1.niveisRecursos.busca(
        campos: "nivel, digitos",
        criterio : "configuracao.id = $idConfigRecurso"
      ).collect{it}.sort{it.nivel}
      def ultimoNivel = niveisPreFiltro.collect{ it.nivel }.max()
      def qtdPrefixo = niveisPreFiltro.findAll{ it.nivel < ultimoNivel }.collect{ it.digitos }.sum() ?: 0

      def prefixos = []
      def qtdRecursosComPrefixo = 0
      for(r in Dados.contabilidade.v1.recursos.busca(campos: "id, numero", criterio: "id in (${recursoIdsFiltro.join(',')})")){
        def num = "" + (r.numero ?: "")
        if(qtdPrefixo > 0 && num.length() >= qtdPrefixo){
          prefixos << num.substring(0, qtdPrefixo)
          qtdRecursosComPrefixo++
        }
      }
      prefixos = prefixos.unique()

      // só aplica o pré-filtro se encontrou o prefixo de TODOS os recursos selecionados;
      // caso contrário, segue sem pré-filtro para não perder dados
      if(prefixos.size() > 0 && qtdRecursosComPrefixo == recursoIdsFiltro.size()){
        criterioFonte += " and (${prefixos.collect{ "recurso.numero like '${it}%'" }.join(' or ')})"
      }
    }
  }
  
  if(funcao) {
    funcao = ("" + funcao).expressao(~/[\[\]]/).substituirPor("");
    criterioFonte += " and funcao.id in ($funcao)";  
  }
  
  // Adiciona o filtros opcional de subfunção, caso inseridos pelo usuario
  if(subFuncao) {
    subFuncao = ("" + subFuncao).expressao(~/[\[\]]/).substituirPor("");
    criterioFonte += " and subfuncao.id in ($subFuncao)";    
  }
  
  // Adiciona o filtros opcional de programa, caso inseridos pelo usuario
  if(programa) {
    programa = ("" + programa).expressao(~/[\[\]]/).substituirPor("");
    criterioFonte += " and programa.id in ($programa)";    
  }
  
  // Adiciona o filtros opcional de programa, caso inseridos pelo usuario
  
  index = 0
if(acao) {

  criterioFonte += " and ("
  for(item in acao){
    o =  Caracteres.substituir(item,".", "");
    if(index == 0){
      criterioFonte += "acao.numero like '$o%'";
    } else {
      criterioFonte +=" or acao.numero like '$o%'"
    }
    index++
      } 
  
  criterioFonte += ")"
}
  
  
  if(p_conteudo_acao.size() > 0) {
  criterioFonte += " and (${filtroListAcao.collect{"acao.${it}"}.join(' or ')})"
}
  
  if(p_natureza) {
    p_natureza = p_natureza.replace("?", "_")
    natureza = p_natureza.dividir(~/,/);
    criterioFonte += " and (";
    percorrer(natureza) {
      if(indice == 0){
        criterioFonte += "empenho.naturezaDespesa.numero like '$item%'"; 
      } else {
        criterioFonte +=" or empenho.naturezaDespesa.numero like '$item%'"; 
      }    
    }
    criterioFonte += ")";
  }
  
  // Configura o parâmetro opcional de organograma no filtro
  if(organograma){
    criterioFonte += " and (";
    percorrer(organograma){
      if(p_organograma_aux != ""){p_organograma_aux += ","}
      p_organograma_aux += "'$item'"
    }
    
    fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
    camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
    criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"    
    
    //percorre a fonte de organogramas para identificar o numero formatado 
    percorrer(fonteConfigOrganograma.busca(campos:camposConfigOrganograma,criterio:criterioConfigOrganograma,ordenacao:"numero asc")){ configOrganograma ->
      percorrer(organograma){
        if(configOrganograma.numero == item){
          numOrganograma = configOrganograma.numeroFormatadoReduzido;
          o =  Caracteres.substituir(numOrganograma,".", "");
          if(indice == 0){
            criterioFonte += "organograma.numero like '$o%'"; 
          } else {
            criterioFonte +=" or organograma.numero like '$o%'"; 
          }  
          parar();
        }
      }
    }
    criterioFonte += ")";
  }
if(p_conteudo_organograma.size() > 0) {
  imprimir "p_conteudo_organograma" + filtroListOrg.collect{"organograma.${it}"}.join(' or ')
  criterioFonte += " and (${filtroListOrg.collect{"organograma.${it}"}.join(' or ')})"
}  
}



valorEmpenhadoBruto = 0.0;
valorEmpenhadoAnulado = 0.0;
valorLiquidadoBruto = 0.0;
valorLiquidadoAnulado = 0.0;
valorBaixadoBruto = 0.0;
valorBaixadoAnulado = 0.0;
valorRetidoBruto = 0.0;
valorRetidoAnulado = 0.0;
valorPagoRestosPagarProcessados = 0.0;
valorPagoRestosPagarNaoProcessados = 0.0;
valorPagoAnuladoRestosPagarProcessados = 0.0;
valorPagoAnuladoRestosPagarNaoProcessados = 0.0;
valorAnulacaoEmpenho = 0.0;
saldoBaixado = 0.0;
saldoAnulado = 0.0;
saldoPagar = 0.0;
mapa = [:];


arrayEmp = []  // armazena os ids de empenhos para que seja novamente batido na fonte de dados  para buscar os saldos corretos dos empenhos

// bloco de processamento de cada registro retornado pela fonte de movimentação,
// extraído para uma closure para ser reutilizado tanto na emissão via ambiente
// quanto na emissão via Gerenciador (por período)
// CORREÇÃO: verifica se o registro atende aos filtros de recurso, considerando
// tanto o recurso do vínculo principal quanto o recurso do detalhamento
recursoAtendeFiltro = { emp ->
  def recursosEmp = [emp?.empenho?.recursoVinculo?.recurso, emp?.empenho?.recursoVinculoDetalhamento?.recurso].findAll{ it?.id != null }

  if(recursoIdsFiltro.size() > 0){
    if(!recursosEmp.any{ r -> recursoIdsFiltro.contains("" + r.id) }){
      return false
    }
  }

  if(filtroNivelRecurso.size() > 0){
    def atende = recursosEmp.any{ r ->
      def num = "" + (r.numero ?: "")
      filtroNivelRecurso.any{ f -> num.length() >= f.fim && num.substring(f.inicio, f.fim) == f.conteudo }
    }
    if(!atende){
      return false
    }
  }

  return true
}

processarRegistro = { emp ->

  // CORREÇÃO: descarta registros que não atendem ao filtro de recurso
  if(!recursoAtendeFiltro(emp)){
    return
  }

  idEmpenho = emp.empenho.id;
  arrayEmp << idEmpenho // armazena os ids de empenhos para que seja novamente batido na fonte de dados  para buscar os saldos corretos dos empenhos

  saldoBaixado = 0.0;
  saldoAnulado = 0.0;
  saldoPagar = 0.0;

  idEntidade = emp.entidade.id;
  nomeEntidade = emp.entidade.nome;
  numeroEmpenho = emp.empenho.numeroCadastro.numero;
  anoEmpenho = emp.empenho.exercicio.ano;
  tipoEmpenho = emp.empenho.tipo;
  especificacao = emp.empenho.especificacao;
  numProcesso = emp.empenho.processoAdministrativo.numeroProcesso;
  anoProcesso = emp.empenho.processoAdministrativo.anoProcesso;
  data = emp.empenho.data;
  numContaCredor = emp.empenho.contaBancariaCredor.conta.numero;
  digContaCredor = emp.empenho.contaBancariaCredor.conta.digito;
  numFuncao = emp.empenho.despesa.funcao.numero;
  numSubfuncao = emp.empenho.despesa.subfuncao.numero;
  numPrograma = emp.empenho.despesa.programa.numero;
  numRecurso = (emp?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?utilitarios.formatarCampo(mascaraRecurso,emp.empenho.recursoVinculoDetalhamento.recurso.numero):utilitarios.formatarCampo(mascaraRecurso,emp.empenho.recursoVinculo.recurso.numero));
  numAcao = emp.empenho.despesa.acao.numero;
  numDespesa = emp.empenho.despesa.numero;
  numNaturezaDesp = emp.empenho.despesa.natureza.numero;
  numNaturezaEmp = utilitarios.formatarCampo(mascaraNaturezaDespesa,emp.empenho.natureza.numero);
  idCredor = emp.empenho.credor.id;
  idEmpenho = emp.empenho.id;
  nomeCredor = emp.empenho.credor.nome;
  valorEmpenhadoBruto = emp.valorEmpenhadoBruto;
  valorEmpenhadoAnulado = emp.valorEmpenhadoAnulado;
  valorLiquidadoBruto = emp.valorLiquidadoBruto;
  valorLiquidadoAnulado = emp.valorLiquidadoAnulado;
  valorBaixadoBruto = emp.valorBaixadoBruto;
  valorBaixadoAnulado = emp.valorBaixadoAnulado;
  valorRetidoBruto = emp.valorRetidoBruto;
  valorRetidoAnulado = emp.valorRetidoAnulado;
  valorPagoRestosPagarProcessados = emp.valorPagoRestosPagarProcessados;
  valorPagoRestosPagarNaoProcessados = emp.valorPagoRestosPagarNaoProcessados;
  valorPagoAnuladoRestosPagarProcessados = emp.valorPagoAnuladoRestosPagarProcessados;
  valorPagoAnuladoRestosPagarNaoProcessados = emp.valorPagoAnuladoRestosPagarNaoProcessados;

  if(emp.tipoRegistro == "RESTO"){
    valorRetidoBruto = 0.0
    valorRetidoAnulado = 0.0;
  }

  saldoBaixado = (valorBaixadoBruto + valorPagoRestosPagarProcessados + valorPagoRestosPagarNaoProcessados + valorRetidoBruto);
  saldoAnulado = (valorBaixadoAnulado + valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarNaoProcessados + valorRetidoAnulado);
  saldoPagar = (valorEmpenhadoBruto - valorEmpenhadoAnulado) - (saldoBaixado - saldoAnulado);


  grupo = [
    idEntidade: idEntidade,
    numeroEmpenho: numeroEmpenho,
    idEmpenho: idEmpenho,
    anoEmpenho: anoEmpenho
  ];

  if(mapa[grupo]) {
    mapa[grupo] << [
      valorEmpenhadoBruto: mapa[grupo].valorEmpenhadoBruto + valorEmpenhadoBruto,
      valorEmpenhadoAnulado: mapa[grupo].valorEmpenhadoAnulado + valorEmpenhadoAnulado,
      valorLiquidadoBruto: mapa[grupo].valorLiquidadoBruto + valorLiquidadoBruto,
      valorLiquidadoAnulado: mapa[grupo].valorLiquidadoAnulado + valorLiquidadoAnulado,
      valorBaixadoBruto: mapa[grupo].valorBaixadoBruto + valorBaixadoBruto,
      valorBaixadoAnulado: mapa[grupo].valorBaixadoAnulado + valorBaixadoAnulado,
      valorRetidoBruto: mapa[grupo].valorRetidoBruto + valorRetidoBruto,
      valorRetidoAnulado: mapa[grupo].valorRetidoAnulado + valorRetidoAnulado,
      valorPagoRestosPagarProcessados: mapa[grupo].valorPagoRestosPagarProcessados + valorPagoRestosPagarProcessados,
      valorPagoRestosPagarNaoProcessados: mapa[grupo].valorPagoRestosPagarNaoProcessados + valorPagoRestosPagarNaoProcessados,
      valorPagoAnuladoRestosPagarProcessados: mapa[grupo].valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarProcessados,
      valorPagoAnuladoRestosPagarNaoProcessados: mapa[grupo].valorPagoAnuladoRestosPagarNaoProcessados + valorPagoAnuladoRestosPagarNaoProcessados,
      saldoBaixado: mapa[grupo].saldoBaixado + saldoBaixado,
      saldoAnulado: mapa[grupo].saldoAnulado + saldoAnulado,
      saldoPagar: mapa[grupo].saldoPagar + saldoPagar
    ];
  } else {
    mapa[grupo] = [
      idEntidade: idEntidade,
      nomeEntidade: nomeEntidade,
      numeroEmpenho: numeroEmpenho,
      anoEmpenho: anoEmpenho,
      tipoEmpenho: tipoEmpenho,
      especificacao: especificacao,
      numProcesso: numProcesso,
      anoProcesso : anoProcesso,
      data : data,
      numContaCredor : numContaCredor,
      digContaCredor : digContaCredor,
      numFuncao : numFuncao,
      numSubfuncao : numSubfuncao,
      numPrograma : numPrograma,
      numRecurso : numRecurso,
      numAcao : numAcao,
      numDespesa : numDespesa,
      numNaturezaDesp : numNaturezaDesp,
      numNaturezaEmp : numNaturezaEmp,
      idCredor : idCredor,
      idEmpenho : idEmpenho,
      nomeCredor : nomeCredor,
      valorEmpenhadoBruto : valorEmpenhadoBruto,
      valorEmpenhadoAnulado : valorEmpenhadoAnulado,
      valorLiquidadoBruto : valorLiquidadoBruto,
      valorLiquidadoAnulado : valorLiquidadoAnulado,
      valorBaixadoBruto : valorBaixadoBruto,
      valorBaixadoAnulado : valorBaixadoAnulado,
      valorRetidoBruto : valorRetidoBruto,
      valorRetidoAnulado : valorRetidoAnulado,
      valorPagoRestosPagarProcessados : valorPagoRestosPagarProcessados,
      valorPagoRestosPagarNaoProcessados : valorPagoRestosPagarNaoProcessados,
      valorPagoAnuladoRestosPagarProcessados : valorPagoAnuladoRestosPagarProcessados,
      valorPagoAnuladoRestosPagarNaoProcessados : valorPagoAnuladoRestosPagarNaoProcessados,
      saldoBaixado : saldoBaixado,
      saldoAnulado : saldoAnulado,
      saldoPagar  : saldoPagar
    ];
  }
}

if(isAmbiente){
  // CORREÇÃO: emissão via ambiente deve respeitar exatamente os cadastros/IDs
  // selecionados pelo usuário (que podem pertencer a exercícios diferentes),
  // sem aplicar nenhum filtro adicional de período ou de exercício, já que
  // "criterioFonte" já contém "empenho.id in (...)" com os IDs selecionados.
  imprimir "criterio: " + criterioFonte
  percorrer(fonteMovimentoEmpenho.busca(campos:camposFonte,criterio:criterioFonte)){ emp ->
    processarRegistro(emp)
  }//percorrer
}else{
  // CORREÇÃO: emissão via Gerenciador deve considerar o período informado
  // (dataIni/dataFim) com base na data de emissão do empenho (empenho.data),
  // percorrendo mês a mês somente dentro do intervalo informado
  inicio = parametros.dataIni.valor
  dataInicioParametro = inicio
  dataFimParametro = parametros.dataFim.valor

  for(mes in dataInicioParametro.mes()..dataFimParametro.mes()){
    fim = ((Datas.data(inicio.ano,inicio.mes,1) + 1.mes) - 1.dia)

    if(mes > inicio.mes){inicio = Datas.data(inicio.ano,inicio.mes,1) + 1.mes}

    if(fim.mes <= dataFimParametro.mes && inicio.mes != dataFimParametro.mes){
      fim = ((Datas.data(inicio.ano,inicio.mes,1) + 1.mes) - 1.dia)
    }else{
      fim = dataFimParametro
    }
    println "de ${inicio.format('yyyy-MM-dd')} ate ${fim.format('yyyy-MM-dd')}"

    criterio = criterioFonte + " and (empenho.data >= ${inicio.format('yyyy-MM-dd')} and empenho.data <= ${fim.format('yyyy-MM-dd')}) and exercicio.ano = ${inicio.ano}"
    imprimir "criterio: " +criterio
    percorrer(fonteMovimentoEmpenho.busca(campos:camposFonte,criterio:criterio)){ emp ->
      processarRegistro(emp)
    }//percorrer
  }
}
arrayEmp = arrayEmp.unique()

// buscando alimenando os saldos anteriores... 
if(!isAmbiente){
  for(getPage in arrayEmp.collate(400)){
    idPage = getPage.join(",")
    if(isAmbiente){
      criterioFonte = "empenho.id in ($idPage) and tipoRegistro = 'EMPENHO'"
    }else{
      dataInicial = Datas.data(anoDataIni,1,1).formatar('yyyy-MM-dd');
      criterioFonte = "empenho.id in ($idPage) and tipoRegistro = 'EMPENHO' and empenho.data >= $dataInicial and empenho.data < $dataIni"
    }
    println criterioFonte
    for(emp in fonteMovimentoEmpenho.busca(campos:camposFonte,criterio:criterioFonte)){ 
      idEmpenho = emp.empenho.id;
      idEntidade = emp.entidade.id;
      numeroEmpenho = emp.empenho.numeroCadastro.numero;
      anoEmpenho = emp.empenho.exercicio.ano;
      saldoBaixado = 0.0;
      saldoAnulado = 0.0;
      saldoPagar = 0.0;
      valorEmpenhadoBruto = emp.valorEmpenhadoBruto //((emp.valorEmpenhadoBruto != 0.00) ?  emp.valorEmpenhadoBruto : emp.empenho.valor);
      valorEmpenhadoAnulado = emp.valorEmpenhadoAnulado;
      valorLiquidadoBruto = emp.valorLiquidadoBruto;
      valorLiquidadoAnulado = emp.valorLiquidadoAnulado;
      valorBaixadoBruto = emp.valorBaixadoBruto;
      valorBaixadoAnulado = emp.valorBaixadoAnulado;
      valorRetidoBruto = emp.valorRetidoBruto;
      valorRetidoAnulado = emp.valorRetidoAnulado;
      valorPagoRestosPagarProcessados = emp.valorPagoRestosPagarProcessados;
      valorPagoRestosPagarNaoProcessados = emp.valorPagoRestosPagarNaoProcessados;
      valorPagoAnuladoRestosPagarProcessados = emp.valorPagoAnuladoRestosPagarProcessados;
      valorPagoAnuladoRestosPagarNaoProcessados = emp.valorPagoAnuladoRestosPagarNaoProcessados;
      
      if(emp.tipoRegistro == "RESTO"){
        valorRetidoBruto = 0.0
        valorRetidoAnulado = 0.0;
      }
      
      saldoBaixado = (valorBaixadoBruto + valorPagoRestosPagarProcessados + valorPagoRestosPagarNaoProcessados + valorRetidoBruto);
      saldoAnulado = (valorBaixadoAnulado + valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarNaoProcessados + valorRetidoAnulado);
      saldoPagar = (valorEmpenhadoBruto - valorEmpenhadoAnulado) - (saldoBaixado - saldoAnulado);
      
      grupo = [
        idEntidade: idEntidade,
        numeroEmpenho: numeroEmpenho,
        idEmpenho: idEmpenho,
        anoEmpenho: anoEmpenho
      ];
      
      if(mapa[grupo]) {
        mapa[grupo] << [
          valorEmpenhadoBruto: mapa[grupo].valorEmpenhadoBruto + valorEmpenhadoBruto,
          valorEmpenhadoAnulado: mapa[grupo].valorEmpenhadoAnulado + valorEmpenhadoAnulado,
          valorLiquidadoBruto: mapa[grupo].valorLiquidadoBruto + valorLiquidadoBruto,
          valorLiquidadoAnulado: mapa[grupo].valorLiquidadoAnulado + valorLiquidadoAnulado,
          valorBaixadoBruto: mapa[grupo].valorBaixadoBruto + valorBaixadoBruto,
          valorBaixadoAnulado: mapa[grupo].valorBaixadoAnulado + valorBaixadoAnulado,
          valorRetidoBruto: mapa[grupo].valorRetidoBruto + valorRetidoBruto,
          valorRetidoAnulado: mapa[grupo].valorRetidoAnulado + valorRetidoAnulado,
          valorPagoRestosPagarProcessados: mapa[grupo].valorPagoRestosPagarProcessados + valorPagoRestosPagarProcessados,
          valorPagoRestosPagarNaoProcessados: mapa[grupo].valorPagoRestosPagarNaoProcessados + valorPagoRestosPagarNaoProcessados,
          valorPagoAnuladoRestosPagarProcessados: mapa[grupo].valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarProcessados,
          valorPagoAnuladoRestosPagarNaoProcessados: mapa[grupo].valorPagoAnuladoRestosPagarNaoProcessados + valorPagoAnuladoRestosPagarNaoProcessados,
          saldoBaixado: mapa[grupo].saldoBaixado + saldoBaixado,
          saldoAnulado: mapa[grupo].saldoAnulado + saldoAnulado,
          saldoPagar: mapa[grupo].saldoPagar + saldoPagar
        ];
      }
    }
  }
}


mapa.each { k, v ->
  imprimir 'k: ' + k
  fonte.inserirLinha([
    idEntidade : k.idEntidade,
    nomeEntidade : v.nomeEntidade,
    numeroEmpenho : k.numeroEmpenho,
    anoEmpenho : k.anoEmpenho,
    tipoEmpenho : v.tipoEmpenho,
    especificacao : v.especificacao,
    numProcesso : v.numProcesso,
    anoProcesso : v.anoProcesso,
    data : v.data,
    numContaCredor : v.numContaCredor,
    digContaCredor : v.digContaCredor,
    numFuncao : v.numFuncao,
    numSubfuncao : v.numSubfuncao,
    numPrograma : v.numPrograma,
    numRecurso : v.numRecurso,
    numAcao : v.numAcao,
    numDespesa : v.numDespesa,
    numNaturezaDesp : v.numNaturezaDesp,
    numNaturezaEmp : v.numNaturezaEmp,
    idCredor : v.idCredor,
    idEmpenho : k.idEmpenho,
    nomeCredor : v.nomeCredor,
    valorEmpenhadoBruto : v.valorEmpenhadoBruto,
    valorEmpenhadoAnulado : v.valorEmpenhadoAnulado,
    valorLiquidadoBruto : v.valorLiquidadoBruto,
    valorLiquidadoAnulado : v.valorLiquidadoAnulado,
    valorBaixadoBruto : v.valorBaixadoBruto,
    valorBaixadoAnulado : v.valorBaixadoAnulado,
    valorRetidoBruto : v.valorRetidoBruto,
    valorRetidoAnulado : v.valorRetidoAnulado,
    valorPagoRestosPagarProcessados : v.valorPagoRestosPagarProcessados,
    valorPagoRestosPagarNaoProcessados : v.valorPagoRestosPagarNaoProcessados,
    valorPagoAnuladoRestosPagarProcessados : v.valorPagoAnuladoRestosPagarProcessados,
    valorPagoAnuladoRestosPagarNaoProcessados : v.valorPagoAnuladoRestosPagarNaoProcessados,
    valorAnulacaoEmpenho : v.valorAnulacaoEmpenho,
    saldoBaixado : v.saldoBaixado,
    saldoAnulado : v.saldoAnulado,
    saldoPagar : v.saldoPagar,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
  ]); // finaliza a inserção das linhas
}


// retornar fonte de dados
retornar fonte
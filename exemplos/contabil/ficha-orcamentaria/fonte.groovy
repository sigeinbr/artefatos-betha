utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

// Monta o objeto contendo a definição da fonte de dados
esquema = [
  entidadeDespesa: Esquema.caracter,
  numDespesa: Esquema.inteiro,
  numOrganograma: Esquema.caracter,
  descOrganograma: Esquema.caracter,
  orgao: Esquema.caracter,
  descOrgao: Esquema.caracter,
  unidade: Esquema.caracter,
  descUnidade: Esquema.caracter,
  unidadeGestora: Esquema.caracter,
  unidadeGestoraResponsavel: Esquema.caracter,
  numFuncao: Esquema.inteiro,
  descFuncao: Esquema.caracter,
  numSubFuncao: Esquema.inteiro,
  descSubFuncao: Esquema.caracter,
  numPrograma: Esquema.inteiro,
  descPrograma: Esquema.caracter,
  numAcao: Esquema.caracter,
  descAcao: Esquema.caracter,
  numNatureza: Esquema.caracter,
  descNatureza: Esquema.caracter,
  numRecurso: Esquema.caracter,
  descRecurso: Esquema.caracter,
  nivelDespesa: Esquema.inteiro,
  numNaturezaDespesaEmpenho: Esquema.caracter,
  idRecurso: Esquema.inteiro,
  numNaturezaDesp: Esquema.caracter,
  numNaturezaDespFormatado: Esquema.caracter,
  descNaturezaDesp: Esquema.caracter,
  dataMovimentacao: Esquema.caracter,
  tipoRegistro: Esquema.caracter,
  valorOrcado: Esquema.numero,
  valorBloqueado: Esquema.numero,
  valorEmpenhadoBruto: Esquema.numero,
  valorEmpenhadoAnulado: Esquema.numero,
  valorCreditoAlteracaoOrcamentaria: Esquema.numero,
  valorOrigemAlteracaoOrcamentaria: Esquema.numero,
  valorDesbloqueado: Esquema.numero,
  valorSubempenhadoBruto: Esquema.numero,
  valorSubempenhadoAnulado: Esquema.numero,
  valorEmLiquidadoBruto: Esquema.numero,
  valorEmLiquidadoAnulado: Esquema.numero,
  valorLiquidadoBruto: Esquema.numero,
  valorLiquidadoAnulado: Esquema.numero,
  valorBaixadoBruto: Esquema.numero,
  valorBaixadoAnulado: Esquema.numero,
  valorRetidoBruto: Esquema.numero,
  valorRetidoAnulado: Esquema.numero,
  periodo: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  siaficIdentificacao: Esquema.caracter
];

// Cria a fonte dinâmica propriamente dita
fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros inseridos pelo usuário
p_entidadeId  = parametros.p_entidadeId?.valor?:nulo;
dataini   = parametros.dataini.valor;
datafim   = parametros.datafim.valor;

mesIni = Datas.mes(dataini) 
mesFim = Datas.mes(datafim)

p_recurso     = parametros.p_recurso?.selecionados?.valor?:nulo; 
p_organograma = parametros.p_organograma?.selecionados.valor?:nulo;
p_funcao    = parametros.p_funcao?.selecionados?.valor?:nulo;
p_subfuncao   = parametros.p_subFuncao?.selecionados?.valor?:nulo;
p_programa    = parametros.p_programa?.selecionados?.valor?:nulo;
p_acao      = parametros.p_acao?.selecionados?.valor?:nulo;
//codigoAssinatura = parametros.codigoAssinatura?.selecionado?.valor?:nulo;
p_numeroDespesa =  parametros.p_numeroDespesa?.valor?:nulo;
p_natureza = parametros.p_natureza?.valor?:nulo;
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_nivelAcao = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null
p_conteudo_acao = parametros?.p_conteudo_acao?.selecionados?.valor?:[]
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[]
p_exercicio = Numeros.numero(parametros.datafim.valor.format("yyyy"));


// ORGANOGRAMAS
if(p_conteudo_organograma.size() > 0 && p_nivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(p_organograma != null && p_conteudo_organograma.size() > 0){ // quando tiver filtro por organograma e por nível deve 
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}

def filtroListOrg = [];
def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configOrganograma(id)",criterio : "exercicio.ano = $p_exercicio", primeiro : true)?.configOrganograma?.id?:null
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
if(p_acao != null && p_conteudo_acao.size() > 0){ // quando tiver filtro por acao e por nível deve 
  suspender("\n[ERRO] - Não podemos aplicar o filtro por ação e por conteúdo do nível de um ação ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}


def filtroListAcao = [];
def idConfigAcao = Dados.contabilidade.v1.acoes.busca(criterio: "ppa.quadrienio.inicio <= $p_exercicio and ppa.quadrienio.fim >= $p_exercicio", campos: "configuracaoAcao(id)", primeiro : true)?.configuracaoAcao?.id?:null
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

fonteAcoes = Dados.contabilidade.v1.acoes;
mapFormatacaoAcoes = [:]

mapFormatacaoAcoes = fonteAcoes.busca(criterio: "ppa.quadrienio.inicio <= $p_exercicio and ppa.quadrienio.fim >= $p_exercicio", campos: "numero, numeroFormatado").collectEntries {[it.numero, it.numeroFormatado]}

def getAcaoFormatada(numeroAcao){
  numeroFormatado = ''
  numeroFormatado = mapFormatacaoAcoes[numeroAcao]
  retornar numeroFormatado
}

// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;
//imprimir "codigoAssinatura : $codigoAssinatura"

// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
// imprimir "listaAssinaturas: $listaAssinaturas"

//montando dados para executar o filtro do organograma corretamente
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
  mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);
  idOrganograma = idOrganograma.id;
se(p_organograma){
  p_organograma = p_organograma.sort{it}
}
p_organograma_aux = ""

idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
  mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);

// Adiciona filtros obrigatórios
periodoIni = Datas.formatar(dataini,'dd/MM/yyyy')
periodoFim = Datas.formatar(datafim,'dd/MM/yyyy')
periodo = ("Período de " + (periodoIni) + " a " + (periodoFim));
//imprimir periodo;

dataini = Datas.formatar(dataini,'yyyy-MM-dd')
datafim = Datas.formatar(datafim,'yyyy-MM-dd')


//criteriosBalDespesa = "dataMovimentacao >= $dataini and dataMovimentacao <= $datafim and despesa.loa.exercicio.ano = $p_exercicio";
criteriosBalDespesa = "dataMovimentacao >= $dataini and dataMovimentacao <= $datafim and exercicio.ano = $p_exercicio";

se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and entidade.id in ($p_entidadeId)"; 
}

// Adiciona o filtros opcional de numero da despesa, caso inseridos pelo usuario
se(p_numeroDespesa) {
  p_numeroDespesa = ("" + p_numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
  criteriosBalDespesa += " and despesa.numero in ($p_numeroDespesa)";    
}

// Adiciona o filtros opcional de recurso, caso inseridos pelo usuario
se(p_recurso) { 
  p_recurso = ("" + p_recurso).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and recursoDespesa.id in ($p_recurso)"; 
}

// Adiciona o filtros opcional pelo conteúdo do nível do organograma, caso inseridos pelo usuario
if(p_conteudo_organograma.size() > 0) {
  criteriosBalDespesa += " and (${filtroListOrg.collect{"despesa.organograma.${it}"}.join(' or ')})"
}

// Adiciona o filtros opcional pelo conteúdo do nível do ação, caso inseridos pelo usuario
if(p_conteudo_acao.size() > 0) {
  criteriosBalDespesa += " and (${filtroListAcao.collect{"despesa.acao.${it}"}.join(' or ')})"
}


// Configura o parâmetro opcional de organograma no filtro
se(p_organograma){
  criteriosBalDespesa += " and (";
  percorrer(p_organograma){
    se(p_organograma_aux != ""){p_organograma_aux += ","}
    p_organograma_aux += "'$item'"
  }
  
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"    
  
  //percorre a fonte de organogramas para identificar o numero formatado 
  percorrer(fonteConfigOrganograma.busca(campos:camposConfigOrganograma,criterio:criterioConfigOrganograma,ordenacao:"numero asc")){ configOrganograma ->
    percorrer(p_organograma){
      se(configOrganograma.numero == item){
        numOrganograma = configOrganograma.numeroFormatadoReduzido;
        
        o =  Caracteres.substituir(numOrganograma,".", "");
        se(indice == 0){
          criteriosBalDespesa += "despesa.organograma.numero like '$o%'"; 
        } senao {
          criteriosBalDespesa +=" or despesa.organograma.numero like '$o%'"; 
        }  
        parar();
      }
    }
  }
  criteriosBalDespesa += ")";
}  

// Adiciona o filtros opcional de função, caso inseridos pelo usuario
se(p_funcao) {
  p_funcao = ("" + p_funcao).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.funcao.id in ($p_funcao)";  
}

// Adiciona o filtros opcional de subfunção, caso inseridos pelo usuario
se(p_subfuncao) {
  p_subfuncao = ("" + p_subfuncao).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.subfuncao.id in ($p_subfuncao)";    
}

// Adiciona o filtros opcional de programa, caso inseridos pelo usuario
se(p_programa) {
  p_programa = ("" + p_programa).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.programa.id in ($p_programa)";    
}

// Adiciona o filtros opcional de programa, caso inseridos pelo usuario
index = 0
se(p_acao) {
  //p_acao = ("" + p_acao).expressao(~/[\[\]]/).substituirPor("");
  //criteriosBalDespesa += " and despesa.acao.id in ($p_acao)";   
  criteriosBalDespesa += " and ("
  for(item in p_acao){
    o =  Caracteres.substituir(item,".", "");
    if(index == 0){
      criteriosBalDespesa += " despesa.acao.numero like '$o%'";
    } else {
      criteriosBalDespesa +=" or despesa.acao.numero like '$o%'"
    }
    index++
      }
  criteriosBalDespesa += ")"
}


//imprimir p_natureza;
se(p_natureza) {
  natureza = p_natureza.dividir(~/,/);
  criteriosBalDespesa += " and (";
  percorrer(natureza) {
    se(indice == 0){
      criteriosBalDespesa += "naturezaDespesa.numero like '$item%'"; 
    } senao {
      criteriosBalDespesa +=" or naturezaDespesa.numero like '$item%'"; 
    }    
  }
  criteriosBalDespesa += ")";
}
//imprimir "CRITERIO>> " +  criteriosBalDespesa

valorOrcado = 0.0;
valorBloqueado = 0.0;
valorEmpenhadoBruto = 0.0;
valorEmpenhadoAnulado = 0.0;
valorCreditoAlteracaoOrcamentaria = 0.0;
valorOrigemAlteracaoOrcamentaria = 0.0;
valorDesbloqueado = 0.0;
valorSubempenhadoBruto = 0.0;
valorSubempenhadoAnulado = 0.0;
valorEmLiquidadoBruto = 0.0;
valorEmLiquidadoAnulado = 0.0;
valorLiquidadoBruto = 0.0;
valorLiquidadoAnulado = 0.0;
valorBaixadoBruto = 0.0;
valorBaixadoAnulado = 0.0;
valorRetidoBruto = 0.0;
valorRetidoAnulado = 0.0;
//mapDados = [:]

// Cria variável organizando a ordenação da busca na fonte de balancete de despesa
ordenacaoBalDespesa = "entidade.id, despesa.organograma.numero, despesa.acao.numero, despesa.numero, recursoDespesa.numero asc";

// Campos que serão lidos do balancete de despesas
camposBalDespesa = "id, mes, dataMovimentacao, entidade.nome, despesa.organograma(numero, descricao, nivel), despesa.funcao(numero, descricao), despesa.subfuncao(numero, descricao), despesa.programa(numero, descricao), despesa.acao(numero, descricao), naturezaDespesa(numero, descricao, nivel), naturezaDespesaEmpenho.numero, despesa.loa.exercicio.ano,"
camposBalDespesa += "despesa.numero,recursoDespesa(numero, descricao), tipoRegistro, despesa.natureza(numero,descricao), recursoDespesa.id, "
camposBalDespesa += "valorOrcado, valorCreditoAlteracaoOrcamentaria, valorOrigemAlteracaoOrcamentaria, valorBloqueado, valorDesbloqueado, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorSubempenhadoBruto, valorSubempenhadoAnulado, valorEmLiquidadoBruto, valorEmLiquidadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado";

for(newMes in mesIni..mesFim){
  newCriteriosBalDespesa = criteriosBalDespesa
  newCriteriosBalDespesa += " and mes = $newMes"
  
  imprimir 'newCriteriosBalDespesa: ' + newCriteriosBalDespesa
  // Objeto de busca na fonte de balancetes de despesa
  movimentacaoDespesa = Dados.contabilidade
  .v1
  .movimentacaoContabilDespesa
  //.busca(criterio: criteriosBalDespesa, 
  .busca(criterio: newCriteriosBalDespesa, 
         campos: camposBalDespesa,
         ordenacao: ordenacaoBalDespesa);
  
  percorrer(movimentacaoDespesa) { bDespesa ->
    
    if(bDespesa.despesa.loa.exercicio.ano != p_exercicio){
      return
    }
    
    numNatureza = bDespesa.naturezaDespesa.numero;
    descNatureza  = bDespesa.naturezaDespesa.descricao;
    numNaturezaDesp = bDespesa.despesa.natureza.numero;
    numNaturezaDespFormatado = bDespesa.despesa.natureza.numero;
    descNaturezaDesp  = bDespesa.despesa.natureza.descricao;
    nivelDespesa    = bDespesa.naturezaDespesa.nivel;
    entidadeDespesa = bDespesa.entidade.nome;
    numDespesa      = bDespesa.despesa.numero;
    numOrganograma  = utilitarios.formatarCampo(mascaraOrganograma, bDespesa.despesa.organograma.numero);
    nivelOrganograma= bDespesa.despesa.organograma.nivel;
    descOrganograma = bDespesa.despesa.organograma.descricao;
    numFuncao       = bDespesa.despesa.funcao.numero;
    descFuncao      = bDespesa.despesa.funcao.descricao;
    numSubFuncao    = bDespesa.despesa.subfuncao.numero;
    descSubFuncao   = bDespesa.despesa.subfuncao.descricao;
    numPrograma     = bDespesa.despesa.programa.numero;
    descPrograma    = bDespesa.despesa.programa.descricao;
    numAcao         = getAcaoFormatada(bDespesa.despesa.acao.numero);
    descAcao        = bDespesa.despesa.acao.descricao;
    idRecurso      = bDespesa.recursoDespesa.id;
    numRecurso      = bDespesa.recursoDespesa.numero;
    descRecurso     = bDespesa.recursoDespesa.descricao;  
    numNaturezaDespesaEmpenho = bDespesa.naturezaDespesaEmpenho.numero;
    tipoRegistro	= bDespesa.tipoRegistro;
    valorOrcado     = bDespesa.valorOrcado?:0.0;
    valorCreditoAlteracaoOrcamentaria = bDespesa.valorCreditoAlteracaoOrcamentaria?:0.0;
    valorOrigemAlteracaoOrcamentaria  = bDespesa.valorOrigemAlteracaoOrcamentaria?:0.0;
    valorBloqueado  = bDespesa.valorBloqueado?:0.0;
    valorDesbloqueado  = bDespesa.valorDesbloqueado?:0.0;
    valorEmpenhadoBruto  = bDespesa.valorEmpenhadoBruto?:0.0;
    valorEmpenhadoAnulado  = bDespesa.valorEmpenhadoAnulado?:0.0;
    valorSubempenhadoBruto  = bDespesa.valorSubempenhadoBruto?:0.0;
    valorSubempenhadoAnulado  = bDespesa.valorSubempenhadoAnulado?:0.0;
    valorEmLiquidadoBruto  = bDespesa.valorEmLiquidadoBruto?:0.0;
    valorEmLiquidadoAnulado  = bDespesa.valorEmLiquidadoAnulado?:0.0;
    valorLiquidadoBruto  = bDespesa.valorLiquidadoBruto?:0.0;
    valorLiquidadoAnulado  = bDespesa.valorLiquidadoAnulado?:0.0;
    valorBaixadoBruto  = bDespesa.valorBaixadoBruto?:0.0;
    valorBaixadoAnulado  = bDespesa.valorBaixadoAnulado?:0.0;
    valorRetidoBruto  = bDespesa.valorRetidoBruto?:0.0;
    valorRetidoAnulado  = bDespesa.valorRetidoAnulado?:0.0;
    
   //Desmembra valores do Organograma por agrupamento
      orgao = ''
      descOrgao = ''
      unidade = ''
      descUnidade = ''
      unidadeGestora = ''
      unidadeGestoraResponsavel = ''

      if(nivelOrganograma >= 1){
        def partesOrg = numOrganograma.split('\\.')
        orgao = partesOrg[0]
        // Buscar descrição do órgão (nível 1)
        def numeroOrgaoSemPonto = orgao.replace('.', '')
        def dadosOrgao = Dados.contabilidade.v1.organogramas.busca(
          criterio: "configuracao.id = $idOrganograma and nivel = 1 and numero like '$numeroOrgaoSemPonto%'",
          campos: "descricao",
          primeiro: true
        )
        descOrgao = dadosOrgao?.descricao ?: ''
      }
      if(nivelOrganograma >= 2){
        def partesOrg = numOrganograma.split('\\.')
        unidade = partesOrg[1]
        // Buscar descrição da unidade (nível 2)
        def numeroUnidadeSemPonto = (partesOrg[0] + partesOrg[1]).replace('.', '')
        def dadosUnidade = Dados.contabilidade.v1.organogramas.busca(
          criterio: "configuracao.id = $idOrganograma and nivel = 2 and numero like '$numeroUnidadeSemPonto%'",
          campos: "descricao",
          primeiro: true
        )
        descUnidade = dadosUnidade?.descricao ?: ''
      }
      if(nivelOrganograma >= 3){
        def partesOrg = numOrganograma.split('\\.')
        unidadeGestora = partesOrg[2]
      }
      if(nivelOrganograma >= 4){
        def partesOrg = numOrganograma.split('\\.')
        unidadeGestoraResponsavel = partesOrg[3]
      }
    
    
    //imprimir "Antes inserir linha:"+ listaAssinaturas
    
    //chave = bDespesa.id
    
    // Retorna os resultados gerados na coleção
    //mapDados[chave] = [
    fonte.inserirLinha([
      entidadeDespesa: entidadeDespesa,
      numOrganograma: numOrganograma,
      descOrganograma: descOrganograma,
      orgao: orgao,
      descOrgao: descOrgao,
      unidade: unidade,
      descUnidade: descUnidade,
      unidadeGestora: unidadeGestora,
      unidadeGestoraResponsavel: unidadeGestoraResponsavel,
      numFuncao: numFuncao,
      descFuncao: descFuncao,
      numSubFuncao: numSubFuncao,
      descSubFuncao: descSubFuncao,
      numPrograma: numPrograma,
      descPrograma: descPrograma,
      numAcao: numAcao,
      descAcao: descAcao,
      numNatureza: numNatureza,
      descNatureza: descNatureza,
      numNaturezaDesp: numNaturezaDesp,
      numNaturezaDespFormatado: utilitarios.formatarCampo(mascaraNaturezaDespesa,numNaturezaDespFormatado),
      descNaturezaDesp: descNaturezaDesp,
      idRecurso: idRecurso,
      numNaturezaDespesaEmpenho: numNaturezaDespesaEmpenho,
      numRecurso: utilitarios.formatarCampo(mascaraRecurso,numRecurso),
      descRecurso: descRecurso,
      tipoRegistro: tipoRegistro,
      valorOrcado: valorOrcado,
      valorCreditoAlteracaoOrcamentaria: valorCreditoAlteracaoOrcamentaria,
      valorOrigemAlteracaoOrcamentaria: valorOrigemAlteracaoOrcamentaria,
      valorBloqueado: valorBloqueado,
      valorDesbloqueado: valorDesbloqueado,
      valorEmpenhadoBruto: valorEmpenhadoBruto,
      valorEmpenhadoAnulado: valorEmpenhadoAnulado,
      valorSubempenhadoBruto: valorSubempenhadoBruto,
      valorSubempenhadoAnulado: valorSubempenhadoAnulado,
      valorEmLiquidadoBruto: valorEmLiquidadoBruto,
      valorEmLiquidadoAnulado: valorEmLiquidadoAnulado,
      valorLiquidadoBruto: valorLiquidadoBruto,
      valorLiquidadoAnulado: valorLiquidadoAnulado,
      valorBaixadoBruto: valorBaixadoBruto,
      valorBaixadoAnulado: valorBaixadoAnulado,
      valorRetidoBruto: valorRetidoBruto,
      valorRetidoAnulado: valorRetidoAnulado,
      nivelDespesa: nivelDespesa,
      numDespesa: numDespesa,
      periodo: periodo,
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ])
  }
}


/*
mapDados = mapDados.sort{a, b -> a.value.get('entidadeDespesa') <=> b.value.get('entidadeDespesa')?:a.value.get('numOrganograma') <=> b.value.get('numOrganograma')?:a.value.get('numAcao') <=> b.value.get('numAcao')?:a.value.get('numDespesa') <=> b.value.get('numDespesa')?:a.value.get('numRecurso') <=> b.value.get('numRecurso')}

mapDados.each{ chave, valor ->
  fonte.inserirLinha(valor)
}
*/
retornar fonte;
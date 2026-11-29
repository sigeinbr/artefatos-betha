
// importando um componente
def utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();


//DEFININDO A ESTRUTURA DA FONTE DINAMICA, ESSES CAMPOS IRÃO COMPOR AS FIELDS DO JRXML
esquema = [
  idEntidade: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  idLiq: Esquema.caracter,
  numeroLiq: Esquema.caracter,
  dataLiq: Esquema.data,
  valorLiq: Esquema.numero,
  valorAnlLiq: Esquema.numero,
  valorRetLiq: Esquema.numero,
  valorSaldo: Esquema.numero,
  numeroEmp: Esquema.caracter,  
  numeroRec: Esquema.caracter,
  numeroFuncao: Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  numeroPrograma: Esquema.caracter,
  numeroAcao: Esquema.caracter,
  numeroDespesa: Esquema.caracter,
  numeroNaturezaDesp: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  numeroContrato: Esquema.caracter,
  numeroSF: Esquema.caracter,
  modalidade: Esquema.caracter,
  licitacao: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  idCredor: Esquema.caracter,
  numeroOrgao: Esquema.caracter,
  numeroUnidade: Esquema.caracter,
  anoEmp:  Esquema.inteiro,
  periodo: Esquema.caracter,
  quebraCampo: Esquema.caracter,
  descricaoQuebra: Esquema.caracter,
  especificacaoLiquidacao: Esquema.caracter,
  especificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  siaficIdentificacao: Esquema.caracter,
  listaComprovantes: Esquema.lista(
    Esquema.objeto([
      numero: Esquema.caracter,
      data: Esquema.caracter,
      credor: Esquema.caracter,
      valor: Esquema.numero,
      retencoesPrevidenciarias: Esquema.objeto([
        codigo: Esquema.caracter,
        valorInss: Esquema.numero,
        baseInss: Esquema.numero,
        valorSubContratados: Esquema.numero,
        valor15Anos: Esquema.numero,
        valor20Anos: Esquema.numero,
        valor25Anos: Esquema.numero,
      ]),
      retencoesFontes: Esquema.objeto([
        credor: Esquema.caracter,
        natureza: Esquema.caracter,
        classificacao: Esquema.caracter,
        isentoOuNaoTributavel: Esquema.caracter,
        valorBruto: Esquema.numero,
        valorImpostoRenda: Esquema.numero,
        valorImpostoRendaBaseCalculo: Esquema.numero,
        valorRendimentoIsento: Esquema.numero,
        valorCsll: Esquema.numero,
        valorCsllBaseCalculo: Esquema.numero,
        valorCofins: Esquema.numero,
        valorCofinsBaseCalculo: Esquema.numero,
        valorPisPasep: Esquema.numero,
        valorPisPasepBaseCalculo: Esquema.numero,
        valorAgregado: Esquema.numero,
        valorAgregadoBaseCalculo: Esquema.numero,
      ])
    ])),
  listaRetencoes: Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter,
      valor: Esquema.numero
    ])),
];

fonte = Dados.dinamico.v2.novo(esquema);

//parametros
pAnulacoes = parametros.pAnulacoes.selecionado.valor;
dataIni = parametros.dataIni.valor;
dataFim = parametros.dataFim.valor;
exercicioEmp = parametros.exercicioEmp.valor;
consolidado = parametros.consolidado.selecionado.valor;
entidade = parametros.entidade?.valor?:nulo;
numerosLiq = parametros.numerosLiq?.selecionados?.valor?:nulo;
despesa = parametros.despesa?.valor?:nulo;
p_tipoRecurso   = parametros.p_tipoRecurso?.selecionado?.valor?:"TODOS";
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:nulo;
p_nivelRecurso    = (parametros.p_nivelRecurso.valor != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null
p_conteudoNivel   = parametros.p_conteudoNivel?.selecionados?.valor?:null;
recurso = parametros.recurso?.selecionados?.valor?:nulo;
credor = parametros.credor?.valor?:nulo;
natureza = parametros.natureza?.valor?:nulo;
organograma = parametros.organograma?.selecionados.valor?:nulo;
funcao = parametros.funcao?.selecionados?.valor?:nulo;
subfuncao = parametros.subfuncao?.selecionados?.valor?:nulo;
programa = parametros.programa?.selecionados?.valor?:nulo;
acao = parametros.acao?.selecionados?.valor?:nulo;
marcador = parametros.marcador?.selecionados?.valor?:nulo;
quebra = parametros.quebra?.selecionado?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:null;
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_nivelAcao = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null
p_conteudo_acao = parametros?.p_conteudo_acao?.selecionados?.valor?:[]
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[]
p_anoProcesso = parametros.p_anoProcesso?.valor?:null;
p_numeroProcesso = parametros.p_numeroProcesso?.valor?:null;
p_contrato = parametros.p_contrato?.selecionados?:null;
p_listarRetencao = parametros.p_listarRetencao?.selecionado?.valor
p_listarCompovantes = parametros.p_listarCompovantes?.selecionado?.valor
p_retencao = parametros.p_retencao.selecionados
p_retencoesEFDReinf = parametros.p_retencoesEFDReinf?.selecionado?.valor
numeroEmpenho = parametros.numeroEmpenho?.selecionados?.valor
ordenar = parametros.ordenar?.selecionado?.valor;
isHistorico = ((parametros.especificacaoLiquidacao.selecionado.valor == "SIM") ? true : false);

if(p_contrato){
  contratosFilter = p_contrato.collect { it.toString() }
}

exercicio = Numeros.numero(parametros.dataFim.valor.format("yyyy"));

def intervaloDatas = utilitarios.rangeDate(dataIni,dataFim,5)

//imprimir intervaloDatas

if(p_conteudoNivel != null && p_nivelRecurso == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(recurso != null && p_conteudoNivel != null){ // quando tiver filtro por recurso e por nível deve 
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_nivelRecurso != null && p_conteudoNivel == null){
  suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")
  
}
if (consolidado == "N" && !entidade) {
  entidade = "[$contextoExecucao.idEntidade]"
}

// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)

//imprimir listaAssinaturas

//Verifica se existe troca de configuração de recursos de um exercício para o outro para mostrar o recurso de acordo com a configuração atual
hasTrocaConfiguracao = false;

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
configuracoesOrcamentariasAux = utilitarios.configuracoesCloud(exercicioEmp);

if(configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}.id != configuracoesOrcamentariasAux.find{item -> item.configuracao == "RECURSO"}.id) {hasTrocaConfiguracao = true}

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma   = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso     = hasTrocaConfiguracao ? configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"} : configuracoesOrcamentariasAux.find{item -> item.configuracao == "RECURSO"};
      
      // pegando as formatações das mascaras de configurações do sistema
      marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
marcaraOrganograma 	   = utilitarios.formatacaoMascara(idOrganograma);
marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

//montando dados para executar o filtro do organograma corretamente
idOrganograma = idOrganograma.id;
if(organograma){
  organograma = organograma.sort{it}
}
organograma_aux = ""

// Adiciona filtros obrigatórios
periodoIni = Datas.formatar(dataIni,'dd/MM/yyyy')
periodoFim = Datas.formatar(dataFim,'dd/MM/yyyy')
periodo = ("Período de " + (periodoIni) + " a " + (periodoFim));

dataIni = dataIni.format("yyyy-MM-dd");
dataFim = dataFim.format("yyyy-MM-dd");

criterioEmpenhos = "empenho.exercicio.ano = $exercicioEmp"
criterioLiquidacoes = ""
criterioRecursoEmpenhoExercicio = "empenho.exercicio.ano = $exercicioEmp"

if(entidade) { 
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += "entidade.id in ($entidade)";
  criterioRecursoEmpenhoExercicio += " and empenho.entidade.id in ($entidade)";
}else{
  criterioLiquidacoes += "entidade.id  > 0";
  criterioRecursoEmpenhoExercicio += " and empenho.entidade.id  > 0";
}

if(credor) { 
  credor = ("" + credor).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and (empenho.credor.id in ($credor) or empenho.precatorio.credor.id in ($credor) or empenho.divida.credor.id in ($credor))";
  criterioEmpenhos += " and (empenho.credor.id in ($credor) or empenho.precatorio.credor.id in ($credor) or empenho.divida.credor.id in ($credor))";
  criterioRecursoEmpenhoExercicio += " and (empenho.credor.id in ($credor) or empenho.precatorio.credor.id in ($credor) or empenho.divida.credor.id in ($credor))";
}

if(despesa) { 
  despesa = ("" + despesa).expressao(~/[\[\]]/).substituirPor("");
  criterioEmpenhos += " and empenho.despesa.numero in ($despesa)";
  criterioRecursoEmpenhoExercicio += " and empenho.despesa.numero in ($despesa)";
}

//criterioRecursoEmpenhoExercicio = ''
criterioRecurso = ''

if(p_tipoRecurso == "ORDINARIO"){
  criterioRecursoEmpenhoExercicio += " and recurso.tipo = 'ORDINARIO'";
  criterioRecurso += " and (empenho.recursoVinculoDetalhamento.recurso.tipo = 'ORDINARIO' or empenho.recursoVinculo.recurso.tipo = 'ORDINARIO')";
}else if(p_tipoRecurso == "VINCULADO"){
  criterioRecursoEmpenhoExercicio += " and recurso.tipo = 'VINCULADO'";
  criterioRecurso += " and (empenho.recursoVinculoDetalhamento.recurso.tipo = 'VINCULADO' or empenho.recursoVinculo.recurso.tipo = 'VINCULADO')";
}

if(p_categoriaRecurso == 'PRINCIPAL'){
  criterioEmpenhos += " and recurso.superavitFinanceiro = false"
  criterioRecursoEmpenhoExercicio += " and recurso.superavitFinanceiro = false"
}else if(p_categoriaRecurso == 'SUPERAVIT'){
  criterioEmpenhos += " and recurso.superavitFinanceiro = true"
  criterioRecursoEmpenhoExercicio += " and recurso.superavitFinanceiro = true"
}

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
  def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivelRecurso}.digitos.sum() : 0
  def nvRecurso = niveisRecurso.find{it.nivel == p_nivelRecurso}
  for(it in p_conteudoNivel){
    def aux = nvRecurso.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
  criterioEmpenhos += " and (${filtroList.collect{"(recursoVinculoDetalhamento.recurso.${it} or recursoVinculo.recurso.${it})"}.join(' or ')})"
  criterioRecursoEmpenhoExercicio += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')})"
}

fonteAcoes = Dados.contabilidade.v1.acoes;
mapFormatacaoAcoes = [:]

mapFormatacaoAcoes = fonteAcoes.busca(criterio: "ppa.quadrienio.inicio <= $exercicioEmp and ppa.quadrienio.fim >= $exercicioEmp", campos: "numero, numeroFormatado").collectEntries {[it.numero, it.numeroFormatado]}

def getAcaoFormatada(numeroAcao){
  numeroFormatado = ''
  numeroFormatado = mapFormatacaoAcoes[numeroAcao]
  numeroFormatado
}

if(recurso) { 
  recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
  criterioEmpenhos += " and ((recursoVinculo.recurso.id in ($recurso) and recursoVinculoDetalhamento.recurso.numero is null) or recursoVinculoDetalhamento.recurso.id in ($recurso))";
  criterioRecursoEmpenhoExercicio += " and recurso.id in ($recurso)";
}

if(natureza) {
  natureza = natureza.replace("?", "_")
  natureza = natureza.dividir(~/,/);
  criterioEmpenhos += " and (";
  criterioRecursoEmpenhoExercicio += " and (";
  percorrer(natureza) {
    se(indice == 0){
      criterioEmpenhos += "empenho.natureza.numero like '$item%'"; 
      criterioRecursoEmpenhoExercicio += "empenho.natureza.numero like '$item%'"; 
    } senao {
      criterioEmpenhos += " or empenho.natureza.numero like '$item%'"; 
      criterioRecursoEmpenhoExercicio += " or empenho.natureza.numero like '$item%'"; 
    }    
  }
  criterioEmpenhos += ")";
  criterioRecursoEmpenhoExercicio += ")";
}

if(organograma) { 
  criterioEmpenhos += " and (";
  criterioRecursoEmpenhoExercicio += " and (";
  percorrer (organograma){
    if(organograma_aux != ""){organograma_aux += ","}
    organograma_aux += "'$item'"
  }
  
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($organograma_aux)"    
  
  //percorre a fonte de organogramas para identificar o numero formatado 
  percorrer(fonteConfigOrganograma.busca(campos:camposConfigOrganograma,criterio:criterioConfigOrganograma,ordenacao:"numero asc")){ configOrganograma ->
    percorrer(organograma){
      if(configOrganograma.numero == item){
        numOrganograma = configOrganograma.numeroFormatadoReduzido;
        o =  Caracteres.substituir(numOrganograma,".", "");
        if(indice == 0){
          criterioEmpenhos += "empenho.despesa.organograma.numero like '$o%'"; 
          criterioRecursoEmpenhoExercicio += "empenho.despesa.organograma.numero like '$o%'"; 
        } else {
          criterioEmpenhos += " or empenho.despesa.organograma.numero like '$o%'"; 
          criterioRecursoEmpenhoExercicio += " or empenho.despesa.organograma.numero like '$o%'"; 
        }  
        parar();
      }
    }
  }
  criterioEmpenhos += ")";
  criterioRecursoEmpenhoExercicio += ")";
}

if(funcao) {
  funcao = ("" + funcao).expressao(~/[\[\]]/).substituirPor("");
  criterioEmpenhos += " and empenho.despesa.funcao.id in ($funcao)";
  criterioRecursoEmpenhoExercicio += " and empenho.despesa.funcao.id in ($funcao)";
}

if(subfuncao) { 
  subfuncao = ("" + subfuncao).expressao(~/[\[\]]/).substituirPor("");
  criterioEmpenhos += " and empenho.despesa.subfuncao.id in ($subfuncao)";
  criterioRecursoEmpenhoExercicio += " and empenho.despesa.subfuncao.id in ($subfuncao)";
}

if(programa) { 
  programa = ("" + programa).expressao(~/[\[\]]/).substituirPor("");
  criterioEmpenhos += " and empenho.despesa.programa.id in ($programa)";
  criterioRecursoEmpenhoExercicio += " and empenho.despesa.programa.id in ($programa)";
}

index = 0
if(acao) { 
  //acao = ("" + acao).expressao(~/[\[\]]/).substituirPor("");
  //criterioLiquidacoes += " and empenho.despesa.acao.id in ($acao)";
  criterioEmpenhos += " and ("
  criterioRecursoEmpenhoExercicio += " and ("
  for(item in acao){
    o =  Caracteres.substituir(item,".", "");
    if(index == 0){
      criterioEmpenhos += " empenho.despesa.acao.numero like '$o%'";
      criterioRecursoEmpenhoExercicio += " empenho.despesa.acao.numero like '$o%'";
    } else {
      criterioEmpenhos +=" or empenho.despesa.acao.numero like '$o%'"
      criterioRecursoEmpenhoExercicio +=" or empenho.despesa.acao.numero like '$o%'"
    }
    index++
      }
  criterioEmpenhos += ")"
  criterioRecursoEmpenhoExercicio += ")"
} 

if(p_conteudo_organograma.size() > 0) {
  criterioEmpenhos += " and (${filtroListOrg.collect{"empenho.despesa.organograma.${it}"}.join(' or ')})"
  criterioRecursoEmpenhoExercicio += " and (${filtroListOrg.collect{"empenho.despesa.organograma.${it}"}.join(' or ')})"
}
if(p_conteudo_acao.size() > 0) {
  criterioEmpenhos += " and (${filtroListAcao.collect{"empenho.despesa.acao.${it}"}.join(' or ')})"
  criterioRecursoEmpenhoExercicio += " and (${filtroListAcao.collect{"empenho.despesa.acao.${it}"}.join(' or ')})"
}
if(p_anoProcesso){
  criterioEmpenhos += " and empenho.processoAdministrativo.anoProcesso in ($p_anoProcesso)";
  criterioRecursoEmpenhoExercicio += " and empenho.processoAdministrativo.anoProcesso in ($p_anoProcesso)";
}
if(p_numeroProcesso){
  criterioEmpenhos += " and empenho.processoAdministrativo.numeroProcesso in ($p_numeroProcesso)";
  criterioRecursoEmpenhoExercicio += " and empenho.processoAdministrativo.numeroProcesso in ($p_numeroProcesso)";
}
if(numeroEmpenho){
  criterioEmpenhos += " and empenho.numero in (${numeroEmpenho.join(',')})";
  criterioRecursoEmpenhoExercicio += " and empenho.numero in (${numeroEmpenho.join(',')})";
}

criterioContrato = ""
if(p_contrato){
  percorrer (contratosFilter) { item ->
    dados = item.tokenize('/')
    numero = dados[0]
    ano = dados[1]
    
    if(indice == 0){
      criterioContrato += " and ((empenho.contrato.numeroContratacao = $numero and empenho.contrato.anoContratacao = $ano) or (empenho.processoAdministrativo.contrato.numeroContratacao = $numero and empenho.processoAdministrativo.contrato.anoContratacao = $ano))"; 
    }else{
      criterioContrato += " or ((empenho.contrato.numeroContratacao = $numero and empenho.contrato.anoContratacao = $ano) or (empenho.processoAdministrativo.contrato.numeroContratacao = $numero and empenho.processoAdministrativo.contrato.anoContratacao = $ano))"; 
    }
  }
}

valorLiq = 0;
//valorAnlLiq = 0;
//valorRetLiq = 0;
valorSaldo = 0;
idCredor = 0;
nomeCredor = "";
mapaAnulacaoLiq = [:];
mapaAnlRetencoes = [:]; 
mapaRetencoes = [:];
//valorAnulado = 0;
//valorAnlRet = 0;
//valorRetencao = 0;
quebraCampo = "";
descricaoQuebra = "";
registro = [];
mapaLiquidacoes = [:]
mapaRecursos = [:];
mascarasRecursos = [:];
idsLiquidacoes = []

if(hasTrocaConfiguracao){
  fonteRecursosEmpenhosExercicios = Dados.contabilidade.v1.recursosEmpenhosExercicios;
  
  dadosRecursosEmpenhosExercicios = fonteRecursosEmpenhosExercicios.busca(criterio: criterioRecursoEmpenhoExercicio + criterioContrato,
                                                                          campos: "empenho.exercicio.ano, exercicio.ano, empenho.id, recurso(descricao, numero, superavitFinanceiro, tipo)",
                                                                          ordenacao: "empenho.exercicio.ano asc")
  
  for (itemRecursosEmpenhos in dadosRecursosEmpenhosExercicios) { 
    mapaRecursos[itemRecursosEmpenhos.empenho.id] = [
      exercicioAno: itemRecursosEmpenhos.exercicio.ano,
      numeroRecurso: itemRecursosEmpenhos.recurso.numero,
      descricaoRecurso: (itemRecursosEmpenhos.recurso.superavitFinanceiro == true? "(SF) - " : "") + itemRecursosEmpenhos.recurso.descricao,
      tipoRecurso: itemRecursosEmpenhos.recurso.tipo
    ]
  }
  mapaRecursos.groupBy{it.value.exercicioAno}.collect{it.key}.each{ ano ->
    mascarasRecursos[ano] = utilitarios.formatacaoMascara(utilitarios.configuracoesCloud(ano).find{item -> item.configuracao == "RECURSO"})
  }
}

//Caso tenha troca de configuração, monta o filtro utilizando somente os ids, o exercício e as datas
/*if(mapaRecursos.size() > 0){
  //listaIds = mapaRecursos.collect{it.key};
  //criterioEmpenhos = "empenho.exercicio.ano = $exercicioEmp";  //REMOVIDO DE-16177
}else{
  listaIds = [];
  if(recurso){ 
    criterioEmpenhos = criterioEmpenhos.replaceAll("recurso.id","recursoVinculo.recurso.id") //REMOVIDO DE-16744 - TRATAMENTO DIRETO NA CONDIÇÃO DO FILTRO DE RECURSO PARA ENVOLVER DETALHAMENTO TAMBÉM
  }
}*/

criterioEmpenhos = criterioEmpenhos.replaceAll(/empenho\./,'')


//BUSCA LIQUIDACOES
if(numerosLiq){
  numerosLiq = utilitarios.numeracaoDocumentosLotes(numerosLiq);
  criterioLiquidacoes += " and $numerosLiq";
}
if(numeroEmpenho){
  criterioLiquidacoes += " and empenho.numero in (${numeroEmpenho.join(',')})";
}

def fonteLiquidacoes = []

camposLiquidacoes = "especificacao, entidade(id, nome), empenho(id, exercicio(ano), numero, natureza(id, numero), despesa(natureza(numero), id, numero, funcao(id, numero), subfuncao(id, numero), organograma(id, numero), programa(id, numero), acao(id, numero)), recursoVinculo(recurso(id, numero)), identificador, id, credor(id, nome), diaria(credor(id, nome)), precatorio(credor(id, nome)), divida(credor(id, nome)), marcadores), numeroCadastro(numero), id, data, valor, estadoCadastro(estado, pronto, prontoOuEmConversao)"

for(intervalo in intervaloDatas){
  def newCriterioLiquidacao = criterioLiquidacoes.concat(" and data >= ${intervalo[0]} and data <= ${intervalo[1]} and estadoCadastro.estado in ('PRONTO','EM_CONVERSAO')")
  //imprimir "newCriterioLiquidacao >> ${newCriterioLiquidacao}"
  fonteLiquidacoes += Dados.contabilidade.v1.liquidacoesEmpenhos.busca(
    campos: camposLiquidacoes,
    criterio: newCriterioLiquidacao
  ).collect{ it }
}
if(fonteLiquidacoes.size() == 0){
  return fonte; //* retornar a fonte dinamica vazia se não tiver nenhum liquidação para estes cenários 
}

lEmpenhos = fonteLiquidacoes.empenho.id.toSet()

camposEmpenhos = "especificacao, despesa(id,numero), recursoVinculo.recurso(id,numero,tipo), recursoVinculoDetalhamento(id, recurso(id, numero)), processoAdministrativo(modalidade, numeroProcesso, anoProcesso, numeroContratacao, anoContratacao, contrato(numeroContratacao, anoContratacao, numeroSolicitacaoFornecimento, anoSolicitacaoFornecimento)),";
camposEmpenhos += "identificador, credor(id,nome), diaria.credor(id,nome), precatorio.credor(id,nome), divida.credor(id,nome),";
camposEmpenhos += "despesa.funcao(id,numero), despesa.subfuncao(id,numero), despesa.organograma(id,numero, descricao), contrato(numeroSolicitacaoFornecimento, anoSolicitacaoFornecimento, numeroContratacao,anoContratacao), despesa.organograma.organogramaPai(numero,descricao),";
camposEmpenhos += "despesa.programa(id,numero), despesa.acao(id,numero), marcadores,id,numeroCadastro(numero),natureza(numero),exercicio(ano)";
def ftEmpenhos = []

for(lEmp in lEmpenhos.collate(200)){
  ftEmpenhos += Dados.contabilidade.v1.empenhos.busca(
    campos: camposEmpenhos,
    criterio: criterioEmpenhos.concat(" and id in (${lEmp.join(',')})")
  ).collect{ it }
} 

// imprimir "liquidações busca >> ${fonteLiquidacoes.size()}"
// imprimir "empenhos liquidação >> ${lEmpenhos.size()}"
// imprimir "fonte empenho >> ${ftEmpenhos.size()}"
// imprimir "empenhos que sobraram depois do filtro : ${lEmpenhos.size()}"
// imprimir "liquidações que sobraram depois do filtro >> ${fonteLiquidacoes.size()}"

lEmpenhos = ftEmpenhos.id.toSet()
fonteLiquidacoes = fonteLiquidacoes.findAll{ lEmpenhos.contains(it.empenho.id) }


def gbEmpenho = ftEmpenhos.groupBy({it.id});
gbEmpenho.each{ el -> gbEmpenho[el.key] = el.value.first()}

// TODO : Não posso esquecer de fazer essa ordenação logo após deixar tudo certo dentro do MAP de liquidações
// if(quebra.toString() == "recurso") { 
//   ordenacaoliquidacoes = "entidade.id asc, empenho.recursoVinculo.recurso.numero asc, data asc, numeroCadastro.numero asc";
// }else if (quebra.toString() == "organogramaNivel2"){
//   ordenacaoliquidacoes = "entidade.id asc, empenho.despesa.organograma.numero asc, data asc, numeroCadastro.numero asc";
// }else {
//   ordenacaoliquidacoes = "entidade.id asc, data asc, numeroCadastro.numero asc"
// }

//? nova parte refatorada
for(liquidacao in fonteLiquidacoes){ 
  
  if(!gbEmpenho[liquidacao.empenho.id]){
    imprimir "[ERRO] - Empenho vinculado a liquidação ${liquidacao.numeroCadastro.numero} não encontrado."
    continue;
  }
  
  def empenho = gbEmpenho[liquidacao.empenho.id]; //* dados cadastrais do empenho
  //imprimir "empenho >> ${empenho}"
  if(p_contrato){
    contrato = empenho.contrato.numeroContratacao == 0 ? empenho.processoAdministrativo.contrato.numeroContratacao + '/' + empenho.processoAdministrativo.contrato.anoContratacao : empenho.contrato.numeroContratacao + '/' + empenho.contrato.anoContratacao
    
    if(!(contrato in (contratosFilter))){
      continue;
    }
  }
  
  idsLiquidacoes << liquidacao.id
  
  //valorAnulado = 0;
  //valorAnlRet = 0;
  //valorRetencao = 0;
  
  idEntidade = liquidacao.entidade.id;
  nomeEntidade = liquidacao.entidade.nome;
  idLiq = liquidacao.id;
  numeroLiq = liquidacao.numeroCadastro.numero;
  dataLiq = liquidacao.data;
  valorLiq = liquidacao.valor;
  numeroEmp = empenho.numeroCadastro.numero;
  numeroFuncao = empenho.despesa.funcao.numero;
  numeroSubfuncao = empenho.despesa.subfuncao.numero;
  numeroPrograma = empenho.despesa.programa.numero;
  numeroAcao = getAcaoFormatada(empenho.despesa.acao.numero);
  numeroDespesa = empenho.despesa.numero;
  especificacao = liquidacao.especificacao;
  numeroProcesso = "$empenho.processoAdministrativo.numeroProcesso/$empenho.processoAdministrativo.anoProcesso";
  
  if(empenho.processoAdministrativo.contrato.numeroContratacao || empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento){
    numeroContrato = "$empenho.processoAdministrativo.contrato.numeroContratacao/$empenho.processoAdministrativo.contrato.anoContratacao"
    numeroSF = "$empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento/$empenho.processoAdministrativo.contrato.anoSolicitacaoFornecimento"
  }else{
    numeroContrato = "$empenho.contrato.numeroContratacao/$empenho.contrato.anoContratacao";
    numeroSF = "$empenho.contrato.numeroSolicitacaoFornecimento/$empenho.contrato.anoSolicitacaoFornecimento"
  }
  
  modalidade = empenho.processoAdministrativo?.modalidade ?: " ";
  licitacao = "$empenho.processoAdministrativo.numeroContratacao/$empenho.processoAdministrativo.anoContratacao";
  numeroNaturezaDesp = utilitarios.formatarCampo(marcaraNaturezaDespesa,empenho.natureza.numero);
  numeroOrgao = utilitarios.formatarCampo(marcaraOrganograma,empenho.despesa.organograma.numero);
  descricaoOrgao = empenho.despesa.organograma.descricao
  numeroOrgaoPai = utilitarios.formatarCampo(marcaraOrganograma,empenho.despesa.organograma.organogramaPai.numero);
  descricaoOrgaoPai = empenho.despesa.organograma.organogramaPai.descricao;
  
  anoEmp = empenho.exercicio.ano;
  
  if(mapaRecursos[empenho.id]){
    mapa = mapaRecursos[empenho.id];
    numeroRec = utilitarios.formatarCampo(mascarasRecursos[mapa.exercicioAno], mapa.numeroRecurso);
  }else{
    numeroRec =  utilitarios.formatarCampo(marcaraRecurso,empenho.recursoVinculoDetalhamento.recurso.numero ?: empenho.recursoVinculo.recurso.numero);
  }
  
  if (empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
    cpfCnpjCredor = empenho.credor?.credorJuridica?.pessoaJuridica?.cnpj?:empenho.credor?.credorFisica?.pessoaFisica?.cpf
    idCredor = empenho.credor.id;  
    nomeCredor = empenho.credor.nome;
  } else if (empenho.identificador in ["DIARIA"]) {
    cpfCnpjCredor = empenho.diaria.credor?.credorJuridica?.pessoaJuridica?.cnpj?:empenho.diaria.credor?.credorFisica?.pessoaFisica?.cpf
    idCredor = empenho.diaria.credor.id;
    nomeCredor = empenho.diaria.credor.nome;
  }else if (empenho.identificador in ["PRECATORIO"]) {
    cpfCnpjCredor = empenho.precatorio.credor?.credorJuridica?.pessoaJuridica?.cnpj?:empenho.precatorio.credor?.credorFisica?.pessoaFisica?.cpf
    idCredor = empenho.precatorio.credor.id;
    nomeCredor = empenho.precatorio.credor.nome;
  }else  if (empenho.identificador in ["DIVIDA"]) {
    cpfCnpjCredor = empenho.divida.credor?.credorJuridica?.pessoaJuridica?.cnpj?:empenho.divida.credor?.credorFisica?.pessoaFisica?.cpf
    idCredor = empenho.divida.credor.id;
    nomeCredor = empenho.divida.credor.nome;
  }
  
  
  if (quebra.toString() == 'recurso') { 
    quebraCampo = numeroRec
    descricaoQuebra = "Recurso: " 
  } else if (quebra.toString() == 'organogramaNivel1') {
    quebraCampo = numeroOrgaoPai + " - " + descricaoOrgaoPai
    descricaoQuebra = "Organograma Nível 1: " 
  } else if (quebra.toString() == 'organogramaNivel2') { 
    quebraCampo = numeroOrgao + " - "+ descricaoOrgao
    descricaoQuebra = "Organograma Nível 2: "        
  } else if (quebra.toString() == 'credor') { 
    quebraCampo = nomeCredor + " ("+ formataCpfCnpj(cpfCnpjCredor) + ")" 
    descricaoQuebra = "Credor: "        
  }
  
  valorSaldo = valorLiq //- valorRetLiq - valorAnlLiq;
  
  existeMarcador = "false";
  // pega marcador da despesa
  marcadorEmp = empenho.marcadores?:"";
  // se não tiver marcador 
  if(marcadorEmp == "" && marcador != nulo){
    //valorAnlLiq = 0.0;
    //valorAnlRet = 0.0;
    //valorRetLiq = 0.0;
    valorSaldo = 0.0;
    //valorRetencao = 0.0;
    continue;
  }else{
    if(marcadorEmp != "" && marcador != nulo){
      for(item2 in marcador){ 
        if(marcadorEmp.expressao(~/$item2/).encontrouPadrao() == true){
          existeMarcador = "true"; 
          break;
        }    
      }
    }
  }
  if(marcador != null && existeMarcador == "false"){
    //valorAnlLiq = 0.0;
    //valorAnlRet = 0.0;
    //valorRetLiq = 0.0;
    valorSaldo = 0.0;
    //valorRetencao = 0.0;
    continue;
  }
  mapaLiquidacoes[idLiq] = [
    idEntidade: idEntidade,
    nomeEntidade: nomeEntidade,
    idLiq: idLiq,
    numeroLiq: numeroLiq,
    dataLiq: dataLiq,
    valorLiq: valorLiq,
    valorAnlLiq: 0.0,
    valorRetLiq: 0.0,
    valorSaldo: valorSaldo,
    numeroEmp: numeroEmp,
    especificacao: especificacao,
    numeroRec: numeroRec,
    numeroFuncao: numeroFuncao,
    numeroSubfuncao: numeroSubfuncao,
    numeroPrograma: numeroPrograma,
    numeroAcao: numeroAcao,
    numeroDespesa: numeroDespesa,
    numeroProcesso: numeroProcesso,
    numeroContrato: numeroContrato,
    numeroSF: numeroSF,
    modalidade: modalidade,
    licitacao: licitacao,
    numeroNaturezaDesp: numeroNaturezaDesp,
    idCredor: idCredor,
    nomeCredor: nomeCredor,
    numeroOrgao: numeroOrgao,
    anoEmp: anoEmp,
    periodo: periodo,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao,
    quebraCampo: quebraCampo,
    descricaoQuebra: descricaoQuebra,
    listaRetencoes: [],
    listaComprovantes: [],
    retencaoFiltro: 'N',
  ];
  
  valorAnlLiq = 0.0;
  //valorAnlRet = 0.0;
  valorRetLiq = 0.0;
  valorSaldo = 0.0;
  //valorRetencao = 0.0;
} //! FIM BUSCA LIQUIDAÇÕES


idsLiquidacoes = idsLiquidacoes.unique()
IdsLiqRetencao = []

idsLiquidacoes.collate(100).each{ idsLiq ->
  
  //BUSCA ANULACOES DAS LIQUIDACOES
  fonteAnulacao = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
  
  criterioAnulacao = "liquidacao.id in (${idsLiq.join(', ')})";
  
  if(pAnulacoes == "N"){
    criterioAnulacao += " and anulacao.data >= $dataIni and anulacao.data <= $dataFim"
  }  
  
  percorrer(fonteAnulacao.busca(campos:"id, liquidacao.id, anulacao.valor", criterio: criterioAnulacao)){anulacaoLiq ->
    //idAnulacao = anulacaoLiq.id;
    valorAnulado = anulacaoLiq.anulacao.valor;
    
    //Criação do Mapa com valor da Retenção por Id do pagamento
    chave = anulacaoLiq.liquidacao.id
    
    if(mapaLiquidacoes[chave]){
      mapaLiquidacoes[chave]['valorSaldo'] -= valorAnulado
      mapaLiquidacoes[chave]['valorAnlLiq'] += valorAnulado
    }
  } // FIM BUSCA ANULACOES DAS LIQUIDACOES
  
  //BUSCA VALOR DAS RETENÇÕES NA LIQUIDAÇÃO
  retencoes = Dados.contabilidade.v1.retencoes.liquidacoes;
  camposRetencoes = "retencaoVinculo.retencaoExercicio.retencao.id, retencaoVinculo.valor, liquidacao.id, retencaoVinculo.retencaoExercicio.retencao.descricao";
  criterioRetencoes = "liquidacao.id in (${idsLiq.join(', ')})";
  
  if(p_retencao){
    criterioRetencoes += " and retencaoVinculo.retencaoExercicio.retencao.id in (${p_retencao.join(',')})"
  }
  
  percorrer(retencoes.busca(campos: camposRetencoes, criterio: criterioRetencoes)){ retencoes ->
    
    IdsLiqRetencao << retencoes.liquidacao.id
    
    liquidacaoID = retencoes.liquidacao.id;
    retencaoID = retencoes.retencaoVinculo.retencaoExercicio.retencao.id
    valorRetencao	= retencoes.retencaoVinculo.valor;
    descricaoRetencao = retencoes.retencaoVinculo.retencaoExercicio.retencao.descricao
    
    //BUSCA ANULACOES DA RETENÇÃO DA LIQUIDACAO
    percorrer(Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes.busca(campos:"retencaoVinculo.retencaoExercicio.retencao.id, retencaoVinculo.valor, anulacao.liquidacao.id")){ anulacaoRet ->
      if (anulacaoRet.anulacao.liquidacao.id == liquidacaoID && anulacaoRet.retencaoVinculo.retencaoExercicio.retencao.id == retencaoID){
        valorAnlRet = 0;
        idLiqAnulacao = anulacaoRet.anulacao.liquidacao.id;
        valorAnlRet = anulacaoRet.retencaoVinculo.valor;
        
        valorRetencao = valorRetencao - valorAnlRet
      }
    }
    
    //Criação do Mapa com valor da Retenção por Id do pagamento
    chave = liquidacaoID
    
    listaRetencoes = []
    
    if(p_listarRetencao == "SIM"){
      listaRetencoes = [
        descricao: descricaoRetencao,
        valor: valorRetencao
      ]
      
      mapaLiquidacoes[chave]['listaRetencoes'] << listaRetencoes
    }
    
    if(mapaLiquidacoes[chave]){
      mapaLiquidacoes[chave]['valorSaldo'] -= valorRetencao
      mapaLiquidacoes[chave]['valorRetLiq'] += valorRetencao
      mapaLiquidacoes[chave]['retencaoFiltro'] = 'S'
    } 
  }//FIM BUSCA RETENÇÕES NA LIQUIDAÇÃO
}

//----------------------------------------------


// imprimir mapaLiquidacoes
// suspender("Filtro...")

if (p_listarCompovantes == "SIM" || p_retencoesEFDReinf == "SIM") {
  
  fonteRetencoesPrevidenciarias = Dados.contabilidade.v1.retencoesPrevidenciariasPrestadorServico;
  retencoesPrevidenciarias = fonteRetencoesPrevidenciarias.busca(campos: "retencaoPrevidenciariaPrestadorServico(codigoServico, valorInss, baseCalculoInss, valorRetSubContratados, valorServico15Anos, valorServico20Anos, valorServico25Anos), comprovante(id)").groupBy { it.comprovante.id }.collectEntries { chave, valor ->
    
    [
      (chave): valor.collect { [
        codigo: it.retencaoPrevidenciariaPrestadorServico.codigoServico?.value,
        valorInss: it.retencaoPrevidenciariaPrestadorServico.valorInss,
        baseInss: it.retencaoPrevidenciariaPrestadorServico.baseCalculoInss,
        valorSubContratados: it.retencaoPrevidenciariaPrestadorServico.valorRetSubContratados,
        valor15Anos: it.retencaoPrevidenciariaPrestadorServico.valorServico15Anos,
        valor20Anos: it.retencaoPrevidenciariaPrestadorServico.valorServico20Anos,
        valor25Anos: it.retencaoPrevidenciariaPrestadorServico.valorServico25Anos
      ] }
    ]
  }
  
  fonteRetencoesFontes = Dados.contabilidade.v1.retencoesFontesComprovantes;
  retencoesFontes = fonteRetencoesFontes.busca(campos: "comprovante(id), retencaoFonte(credor(nome), naturezaRendimento, origemNaturezaRendimento, origemRendimentoIsento, valorBruto, valorImpostoRenda, valorImpostoRendaBaseCalculo, valorRendimentoIsento, valorCsll, valorCsllBaseCalculo, valorCofins, valorCofinsBaseCalculo, valorPisPasep, valorPisPasepBaseCalculo, valorAgregado, valorAgregadoBaseCalculo)").groupBy { it.comprovante.id }.collectEntries { chave, valor ->
    [
      (chave): valor.collect { [
        credor: it.retencaoFonte.credor.nome,
        natureza: getValor(it.retencaoFonte.naturezaRendimento),
        classificacao: getDescricao(it.retencaoFonte.origemNaturezaRendimento),
        isentoOuNaoTributavel: getValor(it.retencaoFonte.origemRendimentoIsento),
        valorBruto: it.retencaoFonte.valorBruto,
        valorImpostoRenda: it.retencaoFonte.valorImpostoRenda,
        valorImpostoRendaBaseCalculo: it.retencaoFonte.valorImpostoRendaBaseCalculo,
        valorRendimentoIsento: it.retencaoFonte.valorRendimentoIsento,
        valorCsll: it.retencaoFonte.valorCsll,
        valorCsllBaseCalculo: it.retencaoFonte.valorCsllBaseCalculo,
        valorCofins: it.retencaoFonte.valorCofins,
        valorCofinsBaseCalculo: it.retencaoFonte.valorCofinsBaseCalculo,
        valorPisPasep: it.retencaoFonte.valorPisPasep,
        valorPisPasepBaseCalculo: it.retencaoFonte.valorPisPasepBaseCalculo,
        valorAgregado: it.retencaoFonte.valorAgregado,
        valorAgregadoBaseCalculo: it.retencaoFonte.valorAgregadoBaseCalculo,
      ] }
    ]
  }
  
  mapaLiquidacoes.keySet().collate(500).each { listId ->
    
    fonteComprovante = Dados.contabilidade.v1.comprovantesLiquidacoes    
    for(ln in fonteComprovante.busca(campos: "comprovanteVinculo(comprovante(id, numero, data, valor, credor(nome))), liquidacao(id)" , criterio: "liquidacao.id in (${listId.join(',')})")){
      //imprimir ln
      mapaLiquidacoes[ln.liquidacao.id]['listaComprovantes'] << [
        numero: ln.comprovanteVinculo.comprovante.numero,
        data: ln.comprovanteVinculo.comprovante.data.formatar('dd/MM/yyyy'),
        credor: ln.comprovanteVinculo.comprovante.credor.nome?:"" ,
        valor: ln.comprovanteVinculo.comprovante.valor,
        retencoesPrevidenciarias: retencoesPrevidenciarias[ln.comprovanteVinculo.comprovante.id],
        retencoesFontes: retencoesFontes[ln.comprovanteVinculo.comprovante.id],
      ]
    }
  }
}

if (p_retencoesEFDReinf == "SIM") {
  mapaLiquidacoes = mapaLiquidacoes.findAll { liquidacao ->
    liquidacao.value.listaComprovantes.any { comprovante ->
      comprovante.retencoesPrevidenciarias || comprovante.retencoesFontes
    }
  }
}

if(p_retencao){
  mapaLiquidacoes = mapaLiquidacoes.findAll{ chave, valor -> valor.retencaoFiltro.equals("S") }
}

def criterioOrdenacao = { o1, o2 ->  
  if (quebra) {
    return o1.idEntidade <=> o2.idEntidade ?: 
           o1.quebraCampo <=> o2.quebraCampo ?: 
           (ordenar == 'dataLiq' ? o1.dataLiq <=> o2.dataLiq : o1.numeroLiq <=> o2.numeroLiq)
  } else {
    return o1.idEntidade <=> o2.idEntidade ?: 
           (ordenar == 'dataLiq' ? o1.dataLiq <=> o2.dataLiq : o1.numeroLiq <=> o2.numeroLiq)
  }
}

sorted = mapaLiquidacoes.values().sort(criterioOrdenacao)

sorted.each { item -> 
  // imprimir item
  fonte.inserirLinha(item)
}
def getDescricao(param) {
  if (param) {
    return param.description
  }
  return "-"
}

def getValor(param) {
  if (param) {
    return param.value
  }
  return "-"
}

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

retornar fonte
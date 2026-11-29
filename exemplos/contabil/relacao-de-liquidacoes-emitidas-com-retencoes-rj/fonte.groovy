// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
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
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

//parametros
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
p_retencoes = parametros.p_retencoes?.selecionados?.valor?:nulo;
quebra = parametros.quebra?.selecionado?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:null;
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_nivelAcao = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null
p_conteudo_acao = parametros?.p_conteudo_acao?.selecionados?.valor?:[]
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[]
p_anoProcesso = parametros.p_anoProcesso?.valor?:null;
p_numeroProcesso = parametros.p_numeroProcesso?.valor?:null;
p_contrato = parametros.p_contrato?.selecionados?:null;

if(p_contrato){
  contratosFilter = p_contrato.collect { it.toString() }
}

exercicio = Numeros.numero(parametros.dataFim.valor.format("yyyy"));

if(p_conteudoNivel != null && p_nivelRecurso == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(recurso != null && p_conteudoNivel != null){ // quando tiver filtro por recurso e por nível deve 
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_nivelRecurso != null && p_conteudoNivel == null){
  suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")
  
}

// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: entidade)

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

criterioLiquidacoes = "empenho.exercicio.ano = $exercicioEmp"

if(entidade) { 
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and empenho.entidade.id in ($entidade)";
}

if(credor) { 
  credor = ("" + credor).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and (empenho.credor.id in ($credor) or empenho.precatorio.credor.id in ($credor) or empenho.divida.credor.id in ($credor))";
}

if(despesa) { 
  despesa = ("" + despesa).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and empenho.despesa.numero in ($despesa)";
}

if(p_tipoRecurso == "ORDINARIO"){
  criterioLiquidacoes += " and recurso.tipo = 'ORDINARIO'";
}else if(p_tipoRecurso == "VINCULADO"){
  criterioLiquidacoes += " and recurso.tipo = 'VINCULADO'";
}

if(p_categoriaRecurso == 'PRINCIPAL'){
  criterioLiquidacoes += " and recurso.superavitFinanceiro = false"
}else if(p_categoriaRecurso == 'SUPERAVIT'){
  criterioLiquidacoes += " and recurso.superavitFinanceiro = true"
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
  criterioLiquidacoes += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')})"
}

fonteAcoes = Dados.contabilidade.v1.acoes;
mapFormatacaoAcoes = [:]

mapFormatacaoAcoes = fonteAcoes.busca(criterio: "ppa.quadrienio.inicio <= $exercicioEmp and ppa.quadrienio.fim >= $exercicioEmp", campos: "numero, numeroFormatado").collectEntries {[it.numero, it.numeroFormatado]}

def getAcaoFormatada(numeroAcao){
  numeroFormatado = ''
  numeroFormatado = mapFormatacaoAcoes[numeroAcao]
  retornar numeroFormatado
}

if(recurso) { 
  recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and recurso.id in ($recurso)";
}

if(natureza) {
  natureza = natureza.replace("?", "_")
  natureza = natureza.dividir(~/,/);
  criterioLiquidacoes += " and (";
  percorrer(natureza) {
    se(indice == 0){
      criterioLiquidacoes += "empenho.natureza.numero like '$item%'"; 
    } senao {
      criterioLiquidacoes +=" or empenho.natureza.numero like '$item%'"; 
    }    
  }
  criterioLiquidacoes += ")";
}

if(organograma) { 
  criterioLiquidacoes += " and (";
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
          criterioLiquidacoes += "empenho.despesa.organograma.numero like '$o%'"; 
        } else {
          criterioLiquidacoes +=" or empenho.despesa.organograma.numero like '$o%'"; 
        }  
        parar();
      }
    }
  }
  criterioLiquidacoes += ")";
}

if(funcao) {
  funcao = ("" + funcao).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and empenho.despesa.funcao.id in ($funcao)";  
}

if(subfuncao) { 
  subfuncao = ("" + subfuncao).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and empenho.despesa.subfuncao.id in ($subfuncao)";
}

if(programa) { 
  programa = ("" + programa).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and empenho.despesa.programa.id in ($programa)";
}

index = 0
if(acao) { 
  //acao = ("" + acao).expressao(~/[\[\]]/).substituirPor("");
  //criterioLiquidacoes += " and empenho.despesa.acao.id in ($acao)";
  criterioLiquidacoes += " and ("
  for(item in acao){
    o =  Caracteres.substituir(item,".", "");
    if(index == 0){
      criterioLiquidacoes += " empenho.despesa.acao.numero like '$o%'";
    } else {
      criterioLiquidacoes +=" or empenho.despesa.acao.numero like '$o%'"
    }
    index++
      }
  criterioLiquidacoes += ")"
} 

if(p_conteudo_organograma.size() > 0) {
  criterioLiquidacoes += " and (${filtroListOrg.collect{"empenho.despesa.organograma.${it}"}.join(' or ')})"
}
if(p_conteudo_acao.size() > 0) {
  criterioLiquidacoes += " and (${filtroListAcao.collect{"empenho.despesa.acao.${it}"}.join(' or ')})"
}
if(p_anoProcesso){
  criterioLiquidacoes += " and empenho.processoAdministrativo.anoProcesso in ($p_anoProcesso)";
}
if(p_numeroProcesso){
  criterioLiquidacoes += " and empenho.processoAdministrativo.numeroProcesso in ($p_numeroProcesso)";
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
valorAnlLiq = 0;
valorRetLiq = 0;
valorSaldo = 0;
idCredor = 0;
nomeCredor = "";
mapaLiquidacoes = [:];
mapaAnulacaoLiq = [:];
mapaAnlRetencoes = [:]; 
mapaRetencoes = [:];
valorAnulado = 0;
valorAnlRet = 0;
valorRetencao = 0;
quebraCampo = "";
descricaoQuebra = "";
registro = [];

mapaRecursos = [:];
mascarasRecursos = [:];

if(hasTrocaConfiguracao){
  
  fonteRecursosEmpenhosExercicios = Dados.contabilidade.v1.recursosEmpenhosExercicios;

  dadosRecursosEmpenhosExercicios = fonteRecursosEmpenhosExercicios.busca(criterio: criterioLiquidacoes + criterioContrato,
                                                                          campos: "exercicio.ano, empenho.id, recurso(descricao, numero, superavitFinanceiro, tipo)",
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


//BUSCA ANULACOES DAS LIQUIDACOES
fonteAnulacao = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
criterioAnulacao = "liquidacao.empenho.exercicio.ano = $exercicioEmp and liquidacao.data >= $dataIni and liquidacao.data <= $dataFim and anulacao.data >= $dataIni and anulacao.data <= $dataFim";

if(entidade) { 
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
  criterioAnulacao += " and liquidacao.entidade.id in ($entidade)";
}

percorrer(fonteAnulacao.busca(campos:"id, liquidacao.id, anulacao.valor", criterio: criterioAnulacao)){anulacaoLiq ->
  
  idAnulacao = anulacaoLiq.id;
  idLiqAnulacao = anulacaoLiq.liquidacao.id;
  valorAnulado = anulacaoLiq.anulacao.valor;
  
  //Criação do Mapa com valor da Retenção por Id do pagamento
  chaveAnulacaoLiq = [
    idLiqAnulacao: idLiqAnulacao
  ];
  
  if(mapaAnulacaoLiq[chaveAnulacaoLiq]){
    mapaAnulacaoLiq[chaveAnulacaoLiq] = [
      valorAnulado: mapaAnulacaoLiq[chaveAnulacaoLiq].valorAnulado + valorAnulado
    ];
  }else{
    mapaAnulacaoLiq[chaveAnulacaoLiq] = [
      valorAnulado: valorAnulado
    ]
  }
} // FIM BUSCA ANULACOES DAS LIQUIDACOES


//BUSCA VALOR DAS RETENÇÕES NA LIQUIDAÇÃO
retencoes = Dados.contabilidade.v1.retencoes.liquidacoes;
camposRetencoes = "retencaoVinculo.valor, liquidacao.id";
criterioRetencoes = "liquidacao.empenho.exercicio.ano = $exercicioEmp and liquidacao.data >= $dataIni and liquidacao.data <= $dataFim";

se(p_retencoes){
  criterioRetencoes +=  " and retencaoVinculo.retencaoExercicio.retencao.id in (${p_retencoes.join(',')})"
}

if(entidade) { 
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
  criterioRetencoes += " and liquidacao.entidade.id in ($entidade)";
}

percorrer(retencoes.busca(campos:camposRetencoes,criterio:criterioRetencoes)){retencoes ->
  
  liquidacaoID  = retencoes.liquidacao.id;
  valorRetencao	= retencoes.retencaoVinculo.valor;
  
  
  //BUSCA ANULACOES DA RETENÇÃO DA LIQUIDACAO
  percorrer(Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes.busca(campos:"retencaoVinculo.valor,anulacao.liquidacao.id")){anulacaoRet ->
    if (anulacaoRet.anulacao.liquidacao.id == liquidacaoID){
      valorAnlRet = 0;
      idLiqAnulacao = anulacaoRet.anulacao.liquidacao.id;
      valorAnlRet = anulacaoRet.retencaoVinculo.valor;
      
      valorRetencao = valorRetencao - valorAnlRet
    }
  }
  
  //Criação do Mapa com valor da Retenção por Id do pagamento
  chaveRetencoes = [
    idLiqAnulacao: liquidacaoID
  ];
  
  if(mapaRetencoes[chaveRetencoes]){
    mapaRetencoes[chaveRetencoes] << [
      valorRetencao: mapaRetencoes[chaveRetencoes].valorRetencao + valorRetencao
    ];
  }else{
    mapaRetencoes[chaveRetencoes] = [
      valorRetencao: valorRetencao
    ]
  }
}//FIM BUSCA RETENÇÕES NA LIQUIDAÇÃO


//Caso tenha troca de configuração, monta o filtro utilizando somente os ids, o exercício e as datas
if(mapaRecursos.size() > 0){
  listaIds = mapaRecursos.collect{it.key};
    criterioLiquidacoes = "empenho.exercicio.ano = $exercicioEmp";
}else{
  listaIds = [];
  if(recurso){ criterioLiquidacoes = criterioLiquidacoes.replaceAll("recurso.id","empenho.recursoVinculo.recurso.id") }
}

if(numerosLiq){
  numerosLiq = utilitarios.numeracaoDocumentosLotes(numerosLiq);
  criterioLiquidacoes += " and $numerosLiq";
}

criterioLiquidacoes += " and data >= $dataIni and data <= $dataFim and estadoCadastro.estado in ('PRONTO','EM_CONVERSAO')"

//BUSCA LIQUIDACOES
fonteLiquidacoes = Dados.contabilidade.v1.liquidacoesEmpenhos;
camposLiquidacoes = "entidade(id,nome),empenho.exercicio.ano,numeroCadastro.numero, id, data, valor, empenho.numero,empenho.natureza(id,numero,descricao),";
camposLiquidacoes += "empenho.despesa.natureza.numero, empenho.despesa(id,numero), empenho.recursoVinculo.recurso(id,numero,tipo,superavitFinanceiro), empenho.processoAdministrativo(modalidade, numeroProcesso, anoProcesso, numeroContratacao, anoContratacao, contrato(numeroContratacao, anoContratacao, numeroSolicitacaoFornecimento, anoSolicitacaoFornecimento)),";
camposLiquidacoes += "empenho.identificador, empenho.credor(id,nome), empenho.diaria.credor(id,nome),empenho.precatorio.credor(id,nome),empenho.divida.credor(id,nome),";
camposLiquidacoes += "empenho.despesa.funcao(id,numero), empenho.despesa.subfuncao(id,numero), empenho.despesa.organograma(id,numero, descricao), empenho.contrato(numeroSolicitacaoFornecimento, anoSolicitacaoFornecimento, numeroContratacao,anoContratacao), empenho.despesa.organograma.organogramaPai(numero,descricao),";
camposLiquidacoes += "empenho.despesa.programa(id,numero), empenho.despesa.acao(id,numero), empenho.marcadores,empenho.id";

if(quebra.toString() == "recurso") { 
  ordenacaoliquidacoes = "entidade.id asc, empenho.recursoVinculo.recurso.numero asc, data asc, numeroCadastro.numero asc";
}else if (quebra.toString() == "organogramaNivel2"){
  ordenacaoliquidacoes = "entidade.id asc, empenho.despesa.organograma.numero asc, data asc, numeroCadastro.numero asc";
}else {
  ordenacaoliquidacoes = "entidade.id asc, data asc, numeroCadastro.numero asc"
}

//imprimir criterioLiquidacoes
for(it in (listaIds.size() > 0 ? listaIds.collate(100) : 1)){
  
  newCriterio = listaIds.size() > 0 ? criterioLiquidacoes.concat(" and empenho.id in (${it.join(',')})") : criterioLiquidacoes;
  
  percorrer(fonteLiquidacoes.busca(campos:camposLiquidacoes, criterio:newCriterio, ordenacao: ordenacaoliquidacoes)){ liquidacao ->
    
    if(p_contrato){
      contrato = liquidacao.empenho.contrato.numeroContratacao == 0 ? liquidacao.empenho.processoAdministrativo.contrato.numeroContratacao + '/' + liquidacao.empenho.processoAdministrativo.contrato.anoContratacao : liquidacao.empenho.contrato.numeroContratacao + '/' + liquidacao.empenho.contrato.anoContratacao
      
      if(!(contrato in (contratosFilter))){
        return
      }
    }
    
    valorAnulado = 0;
    valorAnlRet = 0;
    valorRetencao = 0;
    
    idEntidade = liquidacao.entidade.id;
    nomeEntidade = liquidacao.entidade.nome;
    idLiq = liquidacao.id;
    numeroLiq = liquidacao.numeroCadastro.numero;
    dataLiq = liquidacao.data;
    valorLiq = liquidacao.valor;
    numeroEmp = liquidacao.empenho.numero;
    numeroFuncao = liquidacao.empenho.despesa.funcao.numero;
    numeroSubfuncao = liquidacao.empenho.despesa.subfuncao.numero;
    numeroPrograma = liquidacao.empenho.despesa.programa.numero;
    numeroAcao = getAcaoFormatada(liquidacao.empenho.despesa.acao.numero);
    numeroDespesa = liquidacao.empenho.despesa.numero;
    numeroProcesso = "$liquidacao.empenho.processoAdministrativo.numeroProcesso/$liquidacao.empenho.processoAdministrativo.anoProcesso";
    
    if(liquidacao.empenho.processoAdministrativo.contrato.numeroContratacao || liquidacao.empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento){
      numeroContrato = "$liquidacao.empenho.processoAdministrativo.contrato.numeroContratacao/$liquidacao.empenho.processoAdministrativo.contrato.anoContratacao"
      numeroSF = "$liquidacao.empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento/$liquidacao.empenho.processoAdministrativo.contrato.anoSolicitacaoFornecimento"
    }else{
      numeroContrato = "$liquidacao.empenho.contrato.numeroContratacao/$liquidacao.empenho.contrato.anoContratacao";
      numeroSF = "$liquidacao.empenho.contrato.numeroSolicitacaoFornecimento/$liquidacao.empenho.contrato.anoSolicitacaoFornecimento"
    }

    modalidade = liquidacao.empenho.processoAdministrativo?.modalidade ?: " ";
    licitacao = "$liquidacao.empenho.processoAdministrativo.numeroContratacao/$liquidacao.empenho.processoAdministrativo.anoContratacao";
    numeroNaturezaDesp = utilitarios.formatarCampo(marcaraNaturezaDespesa,liquidacao.empenho.natureza.numero);
    numeroOrgao = utilitarios.formatarCampo(marcaraOrganograma,liquidacao.empenho.despesa.organograma.numero);
    descricaoOrgao = liquidacao.empenho.despesa.organograma.descricao
    numeroOrgaoPai = utilitarios.formatarCampo(marcaraOrganograma,liquidacao.empenho.despesa.organograma.organogramaPai.numero);
    descricaoOrgaoPai = liquidacao.empenho.despesa.organograma.organogramaPai.descricao;
    
    anoEmp = liquidacao.empenho.exercicio.ano;
    
    if(mapaRecursos[liquidacao.empenho.id]){
      mapa = mapaRecursos[liquidacao.empenho.id];
      numeroRec = utilitarios.formatarCampo(mascarasRecursos[mapa.exercicioAno], mapa.numeroRecurso);
    }else{
      numeroRec =  utilitarios.formatarCampo(marcaraRecurso,liquidacao.empenho.recursoVinculo.recurso.numero);
    }
    
    if(liquidacao.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
      idCredor = liquidacao.empenho.credor.id;  
      nomeCredor = liquidacao.empenho.credor.nome;
    }else{
      if(liquidacao.empenho.identificador in ["DIARIA"]){
        idCredor = liquidacao.empenho.diaria.credor.id;
        nomeCredor = liquidacao.empenho.diaria.credor.nome;
      }else{
        if(liquidacao.empenho.identificador in ["PRECATORIO"]){
          idCredor = liquidacao.empenho.precatorio.credor.id;
          nomeCredor = liquidacao.empenho.precatorio.credor.nome;
        }else{
          if(liquidacao.empenho.identificador in ["DIVIDA"]){
            idCredor = liquidacao.empenho.divida.credor.id;
            nomeCredor = liquidacao.empenho.divida.credor.nome;
          }
        }
      }
    }
    
    if(quebra.toString() == 'recurso') { 
      quebraCampo = numeroRec
      descricaoQuebra = "Recurso: " 
    } else if(quebra.toString() == 'organogramaNivel1') {
      quebraCampo = numeroOrgaoPai + " - " + descricaoOrgaoPai
      descricaoQuebra = "Organograma Nível 1: " 
    } else if (quebra.toString() == 'organogramaNivel2') { 
      quebraCampo = numeroOrgao + " - "+ descricaoOrgao
      descricaoQuebra = "Organograma Nível 2: "        
    }
    
    //IDENTIFICA VALOR DA ANULACAO DA LIQUIDAÇÃO
    chaveAnulacaoLiq = [
      idLiqAnulacao: idLiq
    ];
    
    se(mapaAnulacaoLiq[chaveAnulacaoLiq]){
      valorAnlLiq = mapaAnulacaoLiq[chaveAnulacaoLiq].valorAnulado
    }
    
    //IDENTIFICA VALOR DA RETENÇÃO DA LIQUIDAÇÃO
    chaveRetencoes = [
      idLiqAnulacao: idLiq
    ];
    
    se(mapaRetencoes[chaveRetencoes]){
      valorRetLiq = mapaRetencoes[chaveRetencoes].valorRetencao
    }senao{
      //Deixando de inserir liquidação caso não tiver uma das retenções escolhidas
      continuar()}
    
    valorSaldo = valorLiq - valorRetLiq - valorAnlLiq;
    
    existeMarcador = "false";
    // pega marcador da despesa
    marcadorEmp = liquidacao.empenho.marcadores?:"";
    // se não tiver marcador 
    se(marcadorEmp == "" && marcador != nulo){
      valorAnlLiq = 0.0;
      valorAnlRet = 0.0;
      valorRetLiq = 0.0;
      valorSaldo = 0.0;
      valorRetencao = 0.0;
      continuar();
    }senao{
      se(marcadorEmp != "" && marcador != nulo){
        percorrer(marcador){ item2 ->
          se(marcadorEmp.expressao(~/$item2/).encontrouPadrao() == true){
            existeMarcador = "true"; parar();
          }    
        }
      }
    }
    if(marcador != null && existeMarcador == "false"){
      valorAnlLiq = 0.0;
      valorAnlRet = 0.0;
      valorRetLiq = 0.0;
      valorSaldo = 0.0;
      valorRetencao = 0.0;
      continuar();
    }
   
    registro << [
      idEntidade: idEntidade,
      nomeEntidade: nomeEntidade,
      idLiq: idLiq,
      numeroLiq: numeroLiq,
      dataLiq: dataLiq,
      valorLiq: valorLiq,
      valorAnlLiq: valorAnlLiq,
      valorRetLiq: valorRetLiq,
      valorSaldo: valorSaldo,
      numeroEmp: numeroEmp,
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
      descricaoQuebra: descricaoQuebra
    ];
    
    valorAnlLiq = 0.0;
    valorAnlRet = 0.0;
    valorRetLiq = 0.0;
    valorSaldo = 0.0;
    valorRetencao = 0.0;
    
  } // FIM BUSCA LIQUIDAÇÕES
  
}

if (quebra) {
  sorted = registro.sort { o1, o2 -> o1.idEntidade <=> o2.idEntidade ?: o1.quebraCampo <=> o2.quebraCampo ?: o1.dataLiq <=> o2.dataLiq }
} else {
  sorted = registro.sort { o1, o2 -> o1.idEntidade <=> o2.idEntidade ?: o1.dataLiq <=> o2.dataLiq }
}


sorted.each { item ->
  //imprimir item
  fonte.inserirLinha (item)
}

retornar fonte;
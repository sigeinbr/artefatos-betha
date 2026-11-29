utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

// FUNÇÔES INTERNAS DO SCRIPT
buscaParametros = { exercicio ->
  dadosParametros = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos: "exercicio.ano,estagioEfetivacaoRetencao", criterio: "exercicio.ano = $exercicio")
  estagioEfetivacaoRetencao = 'LIQUIDACAO'
  for (parametroOrc in dadosParametros) {
    estagioEfetivacaoRetencao = parametroOrc.estagioEfetivacaoRetencao
  }
  return estagioEfetivacaoRetencao
}

def descquebra = { quebra ->
  desc = ""
  switch (quebra) {
    case "QO_N1" : desc = "Organograma Nível 1"; break;
    case "QO_N2": desc = "Organograma Nível 2"; break;
    case "QF": desc = "Função"; break;
    case "QS": desc = "Subfunção"; break;
    case "QA": desc = "Ação" ; break;
    case "QP": desc = "Programa"; break;
    case "QE": desc = "Entidade"; break ;
    case "QNPO": desc = "Natureza da despesa (LOA)"; break;
    case "QNPE": desc = "Natureza da despesa (Executada)"; break;
    case "QRO": desc = "Recurso (LOA)"; break;
    case "QRE": desc = "Recurso (Executado)"; break;
    case "QC" : desc = "Credor"; break;
    case "QI" : desc = "Identificador"; break;
    case "QD" : desc = "Número Despesa"; break;
    case "QDT" : desc = "Data"; break;
    case "QTP" : desc = "Tipo"; break;
    case "QM" : desc = "Mensal"; break;
  }
  return desc
}

def defineQuebra = { p_p_quebra,params ->
  quebra = []
  switch (p_p_quebra) {
    case "QO_N1":
    numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganogramaPai)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descOrganogramaPai
    ]
    break; //Quebra por - Organograma Primiero Nivel
    case "QO_N2":
    numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganograma)
    quebra = [
      quebra : numeroFormatado ,
      descricao : params.descOrganograma
    ]
    break; //Quebra por - Organograma Segundo Nivel
    case "QF":
    quebra = [
      quebra : params.numFuncao,
      descricao : params.descFuncao
    ]
    break; //Quebra por  - Função
    case "QS":
    quebra = [
      quebra : params.numSubFuncao,
      descricao : params.descSubFuncao
    ]
    break; //Quebra por  - Subfunção
    case "QA":
    quebra = [
      quebra : params.numAcao,
      descricao : params.descAcao
    ]
    break; //Quebra por  - Ação
    case "QP":
    quebra = [
      quebra : params.numPrograma,
      descricao : params.descPrograma
    ]
    break; //Quebra por - Programa
    case "QE":
    quebra = [
      quebra : params.entidadeNumero,
      descricao : params.entidadeDespesa
    ]
    break; //Quebra por  - Entidade
    case "QNPO":
    numeroFormatado = utilitarios.formatarCampo(params.mascaraNaturezaDespesa, params.numNaturezaDesp)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descNaturezaDesp
    ]
    break; //Quebra por - Natureza da despesa (LOA)
    case "QNPE":
    numeroFormatado = utilitarios.formatarCampo(params.mascaraNaturezaDespesa, params.numNaturezaEmp)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descNaturezaEmp
    ]
    break; //Quebra por - Natureza da despesa (Executada)
    case "QRO":
    numeroFormatado = utilitarios.formatarCampo(params.mascaraRecurso, params.numRecurso.replace(".",""))
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descRecurso
    ]
    break; //Quebra por  - Recurso (LOA)
    case "QRE":
    if(params.numRecursoExecutado != "0"){ numeroFormatado = utilitarios.formatarCampo(params.mascaraRecurso,params.numRecursoExecutado) } else { numeroFormatado = params.numRecursoExecutado }
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descRecursoExecutado
    ]
    break; //Quebra por  - Recurso (Executado)
    case "QC":
    quebra = [
      quebra : params.nomeCredor,
      descricao : ""
    ]
    break; //Quebra por  - Credor
    case "QI":
    quebra = [
      quebra : params.identificador,
      descricao : "Identificador"
    ]
    break; //Quebra por  - Identificador do empenho
    case "QD":
    quebra = [
      quebra : params.numDespesa,
      descricao : "Número da Despesa"
    ]
    break; //Quebra por  - Despesa
    case "QDT":
    quebra = [
      quebra : params.data,
      descricao : "Data"
    ]
    break; //Quebra por  - Data
    case "QTP":
    quebra = [
      quebra : params.tipoEmp,
      descricao : "Tipo Empenho"
    ]
    break; //Quebra por  - Tipo do empenho
    case "QM":
    imprimir params.data
    quebra = [
      quebra : params.dataMes,
      descricao : "Mensal"
    ]
    break; //Quebra por  - Tipo do empenho
  }
  return quebra
}

// função para pegar os dados de comprovantes e de retenções
def GET_COMPRO_RET = { param -> 
  
  def mapLiq = [:]
  def fonteLiq = Dados.contabilidade.v1.liquidacoesEmpenhos
  def fontePag = Dados.contabilidade.v1.pagamentosEmpenhos
  def camposFonte = "empenho.id,id,numeroCadastro.numero,valor,data,exercicio.ano"
  def criterioFonte = "exercicio.ano = $param.exercicio"
  if(!param.entidades.isEmpty()){
    criterioFonte += " and entidade.id in (${param.entidades.join(',')})"
  }
  fonteLiq = fonteLiq.busca(campos : camposFonte , criterio : criterioFonte)
  fonteLiq.groupBy({it.empenho.id}).collect{ emp, liquidacao -> 
    def liq = [:]
    for(it in liquidacao){
      if(param.tipoData == "MOVIMENTACAO"){ // se for movimentação
        if(!(it.data >= param.datas[0] && it.data <= param.datas[1])){
          continue;
        }
      }
      liq[it.id] = [
        numero : it.numeroCadastro.numero,
        valor : it.valor,
        data : it.data,
        comprovantes :[] ,
        retencoes : []
      ]
    }
    if(!liq.isEmpty()){
      mapLiq[emp] = [liquidacoes : liq]
    }
  }
  
  // busca todos os ids de liquidação necessarios para acessar os comprovantes e retenções
  def listLiquidacoesId = []
  for(i in mapLiq.values()){
    for(y in i.values()){
      listLiquidacoesId += y.keySet()
    }
  }
  
  for(i in listLiquidacoesId.collate(500)){
    // comprovantes das liquidações
    def fonteComprovante = Dados.contabilidade.v1.comprovantesLiquidacoes    
    camposFonte  = "comprovanteVinculo.comprovante(numero,serie,data,valor,valorDesconto,valorLiquido),comprovanteVinculo.comprovante.tipo.descricao,"
    camposFonte += "comprovanteVinculo.comprovante.credor.nome,"
    camposFonte += "liquidacao.id,liquidacao.empenho.id"
    criterioFonte = "liquidacao.id in (${i.join(',')})"
    for(ln in fonteComprovante.busca(campos : camposFonte , criterio : criterioFonte)){
      def result = mapLiq[ln.liquidacao.empenho.id].liquidacoes[ln.liquidacao.id].comprovantes 
      result << [
        numero : ln.comprovanteVinculo.comprovante.numero,
        data : ln.comprovanteVinculo.comprovante.data.formatar('dd/MM/yyyy'),
        credor : ln.comprovanteVinculo.comprovante.credor.nome?:"" ,
        valor : ln.comprovanteVinculo.comprovante.valor
      ]
    }
    // retenções das liquidações   
    if (estagioEfetivacaoRetencao == "LIQUIDACAO") {
      def fonteRetencoes = Dados.contabilidade.v1.retencoes.liquidacoes
      camposFonte = "retencaoVinculo.retencaoExercicio.retencao.descricao, retencaoVinculo.retencaoExercicio.retencao.tipo,retencaoVinculo.valor,liquidacao.id,liquidacao.empenho.id"
      
      for(ln in fonteRetencoes.busca(campos: camposFonte , criterio: criterioFonte)){
        def result = mapLiq[ln.liquidacao.empenho.id].liquidacoes[ln.liquidacao.id].retencoes 
        result << [
          retencao : ln.retencaoVinculo.retencaoExercicio.retencao.descricao,
          valor : ln.retencaoVinculo.valor,
          tipo: ln.retencaoVinculo.retencaoExercicio.retencao.tipo
        ]
      }
    }
  }
  
  if (estagioEfetivacaoRetencao == "PAGAMENTO") {
    listPagamentosId = fontePag.busca(campos: "id" , criterio: "exercicio.ano = $param.exercicio").collect { it.id }
    
    fontePagamentosAnulados = Dados.contabilidade.v1.retencoes.anulacoes.pagamentos;
    
    for(i in listPagamentosId.collate(500)){ 
      
      listPagsAnulados = fontePagamentosAnulados.busca(campos: "anulacao(pagamento(id))", criterio: "anulacao.pagamento.id in (${i.join(',')})").collect{it.anulacao.pagamento.id}
      
      def fonteRetencoes = Dados.contabilidade.v1.retencoes.pagamentos 
      
      camposFonte = "retencaoVinculo.retencaoExercicio.retencao.descricao, retencaoVinculo.retencaoExercicio.retencao.tipo,retencaoVinculo.valor,pagamento.id,pagamento.empenho.id"
      criterioFonte = "pagamento.id in (${i.join(',')})"
      for(ln in fonteRetencoes.busca(campos: camposFonte , criterio: criterioFonte)){        
        
        if(ln.pagamento.id in listPagsAnulados){          
          continue
        }      
        
        if (!mapLiq[ln.pagamento.empenho.id]?.pagamentos || mapLiq[ln.pagamento.empenho.id]?.pagamentos && !mapLiq[ln.pagamento.empenho.id]?.pagamentos[ln.pagamento.id]) {          
          
          pag = [:]
          pag[ln.pagamento.id] = [
            retencoes: []
          ]
          if (mapLiq[ln.pagamento.empenho.id]){
            if (!mapLiq[ln.pagamento.empenho.id].pagamentos) {            
              mapLiq[ln.pagamento.empenho.id] = [
                pagamentos: pag
              ]
            } else {            
              mapLiq[ln.pagamento.empenho.id].pagamentos << [pag]
            }
          }     
        }
        
        if (mapLiq[ln.pagamento.empenho.id]){
          def result = mapLiq[ln.pagamento.empenho.id].pagamentos[ln.pagamento.id].retencoes 
          result << [
            retencao : ln.retencaoVinculo.retencaoExercicio.retencao.descricao,
            valor : ln.retencaoVinculo.valor,
            tipo: ln.retencaoVinculo.retencaoExercicio.retencao.tipo
          ] 
        }        
      }
    }
  }  
  return mapLiq
}

listaAssinaturas = [];
// funcao para criação da assintura
geraAssinatura = { codigoAssinatura ->
  listaAssinaturas = []
  // verifica se temos assintura no parâmetro
  if (codigoAssinatura != null){
    criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura and entidade.id = $contextoExecucao.idEntidade";
  }else{
    criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
  }
  // acessa fonte de assintura
  camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
  ordenacaoAssinantes = "assinante.ordem asc";
  assinantes = Dados.contabilidade
  .v1
  .assinatura
  .busca(criterio: criteriosAssinantes,
         campos: camposAssinantes,
         ordenacao: ordenacaoAssinantes);
  
  for(a in assinantes) {
    listaAssinaturas << [
      nome: a.assinante.nome,
      cpf: a.assinante.cpfFormatado,
      funcao: a.assinante.funcao,
      complemento: a.assinante.complemento
    ];
  }
  return listaAssinaturas
}

// criando esquema
esquema = [
  quebra: Esquema.caracter,
  descricaoQuebra: Esquema.caracter,
  segundaQuebra: Esquema.caracter,
  descricaoSegundaQuebra: Esquema.caracter,
  terceiraQuebra: Esquema.caracter,
  descricaoTerceiraQuebra: Esquema.caracter,
  isPrimeiraQuebra : Esquema.caracter,
  isSegundaQuebra : Esquema.caracter,
  isTerceiraQuebra : Esquema.caracter,
  q1 : Esquema.caracter,
  q2 : Esquema.caracter,
  q3 : Esquema.caracter,
  idEntidade : Esquema.caracter,
  nomeEntidade : Esquema.caracter,
  numeroEmpenho : Esquema.inteiro,
  anoEmpenho : Esquema.caracter,
  tipoEmpenho : Esquema.caracter,
  numProcesso : Esquema.caracter,
  anoProcesso : Esquema.caracter,
  contrato : Esquema.caracter,
  numeroSF: Esquema.caracter,
  modalidade : Esquema.caracter,
  licitacao : Esquema.caracter,
  proc: Esquema.caracter,
  SF: Esquema.caracter,
  especificacao : Esquema.caracter,
  data : Esquema.data,
  numContaCredor : Esquema.caracter,
  digContaCredor : Esquema.caracter,
  ContaCredor: Esquema.caracter,
  numFuncao : Esquema.caracter,
  numSubfuncao : Esquema.caracter,
  numPrograma : Esquema.caracter,
  numFuncional: Esquema.caracter,
  numRecurso : Esquema.caracter,
  numAcao : Esquema.caracter,
  numDespesa : Esquema.caracter,
  numNaturezaDesp : Esquema.caracter,
  numNaturezaEmp : Esquema.caracter,
  idCredor : Esquema.caracter,
  idEmpenho : Esquema.inteiro,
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
  saldoLiquidar : Esquema.numero,
  especificacaoEmpenho : Esquema.caracter,
  listaComprovantes: Esquema.lista(
    Esquema.objeto([
      numero : Esquema.caracter,
      data : Esquema.caracter,
      credor : Esquema.caracter,
      valor : Esquema.numero
    ])),
  listaRetencoes: Esquema.lista(
    Esquema.objeto([
      retencao : Esquema.caracter,
      valor : Esquema.numero
    ])),
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  somaPorTipoRet: Esquema.lista(
    Esquema.objeto([
      tipo: Esquema.caracter,
      valor: Esquema.numero,     
    ])),
  ordenaString : Esquema.caracter , 
  ordenaInteger : Esquema.inteiro,
  siaficIdentificacao : Esquema.caracter,
  totalExtraorcamentaria: Esquema.numero,
  totalOrcamentaria: Esquema.numero,
];

// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

// acessando os dados do parâmetro
empenhos = parametros.numero?.selecionados?.valor?:null;
consolidado = parametros.consolidado?.selecionado?.valor?:null;
entidade = parametros.entidade?.selecionados?.valor?:null; 
credor  = parametros.credor.valor?:null;
dataIni = parametros.dataIni?.valor?:null;
dataFim = parametros.dataFim?.valor?:null;
def datas = [parametros.dataIni?.valor?:Datas.data(exercicio,1,1),parametros.dataFim?.valor?:Datas.data(exercicio,12,31)]
exercicio = parametros.exercicio?.valor?:Datas.ano(dataFim); 
exercicioIni = Datas.ano(dataIni);
mesInicio = exercicioIni < exercicio ? 1 : Integer.valueOf(dataIni.format("MM"));
dataIni = exercicioIni < exercicio ? "$exercicio-01-01" : dataIni.format("yyyy-MM-dd");
//@CON29189 - Adicionado filtro exercício, para restrição do período abrangendo multiplos exercício (data inicial e final)
//Essas condições garantem que a paginação fique dentro do exercício do parâmetro
mesFinal = Integer.valueOf(dataFim.format("MM"));
dataFim = dataFim.format("yyyy-MM-dd");
p_quebra         = parametros.p_quebra?.valor?:'';
p_segunda_quebra = parametros.p_segunda_quebra?.valor?:'';
p_terceira_quebra = parametros.p_terceira_quebra?.valor?:'';
p_tipoRecurso      = parametros.p_tipoRecurso?.selecionado?.valor?:nulo;
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:nulo;
p_nivelRecurso     = (parametros.p_nivelRecurso.valor != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null
p_conteudoNivel    = parametros.p_conteudoNivel?.selecionados?.valor?:nulo;
recurso     = parametros.recurso?.selecionados?.valor?:null;
numeroDespesa =  parametros.numeroDespesa?.valor?:null;
p_natureza = parametros.natureza?.valor?:null;
organograma = parametros.organograma?.selecionados.valor?:null;
funcao = parametros.funcao?.selecionados?.valor?:null;
subFuncao = parametros.subFuncao?.selecionados?.valor?:null;
programa = parametros.programa?.selecionados?.valor?:null;
acao   = parametros.acao?.selecionados?.valor?:null;
nao_incluir_empenho_tipo = parametros.nao_incluir_empenho_tipo?.selecionados?.valor?:null;
anoProcesso = parametros.anoProcesso?.valor?:null;
numeroProcesso = parametros.numeroProcesso?.valor?:null;
identificador = parametros.identificador?.selecionados?.valor?:null;
valorInicial = parametros.valorInicial?.valor?:null;
valorFinal = parametros.valorFinal?.valor?:null;
conta = parametros.conta?.selecionados?.valor?:null;
divida = parametros.divida?.selecionados?.valor?:null;
emitirPor = parametros.emitirPor?.selecionado?.valor?:null;
marcador = parametros.marcador?.selecionados?.valor?:null;
marcadorEmp = "";
p_loteMarcador = parametros.p_loteMarcador?.selecionados?.valor?:null;
ordena = parametros.ordena?.selecionado?.valor?:null;
isEmissao = ((parametros.tipoData.selecionado.valor == "EMISSAO") ? true : false);
isHistorico = ((parametros.especificacaoEmpenho.selecionado.valor == "SIM") ? true : false);
solicitacaoFornecimento = parametros.solicitacaoFornecimento.valor?:null;
conveniosFilter = parametros.p_convenio.valor?:null;
precatorioFilter = parametros.p_precatorio.valor?:null;
contratosFilter = parametros.p_contrato?.selecionados?:null; 
isDespesaLancada = parametros?.p_despesa_lancada?.selecionado?.valor?:"N";
isDespesaLancada = ((isDespesaLancada == "S") ? true : false);
def DESPESA_LANCADA = "\"despesaLancada\":true";  // metodo para identificar a despesa lancada
isComprovanteRetencao = parametros.p_retencao_comprovante.selecionado.valor;
isComprovanteRetencao = ((isComprovanteRetencao == "S") ? true : false);
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_nivelAcao = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null
p_conteudo_acao = parametros?.p_conteudo_acao?.selecionados?.valor?:[]
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[]

if(contratosFilter){
  contratosFilter = contratosFilter.collect { it.toString() }
}

if(parametros.dataIni?.valor.ano != exercicio || parametros.dataFim?.valor.ano != exercicio) {suspender("Data inicial e final não pertencem ao exercício informado.")}

if(parametros.dataIni?.valor > parametros.dataFim?.valor) {suspender("A data inicial deve ser menor que a data final.")}

if(consolidado == 'N' && entidade == null) {
  suspender("Para emissão deste relatório deve ser informado uma ou mais entidades.");
}

if(p_conteudoNivel != null && p_nivelRecurso == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(recurso != null && p_conteudoNivel != null){
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_nivelRecurso != null && p_conteudoNivel == null){
  suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")
  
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

fonteAcoes = Dados.contabilidade.v1.acoes;
mapFormatacaoAcoes = [:]

mapFormatacaoAcoes = fonteAcoes.busca(criterio: "ppa.quadrienio.inicio <= $exercicio and ppa.quadrienio.fim >= $exercicio", campos: "numero, numeroFormatado").collectEntries {[it.numero, it.numeroFormatado]}

def getAcaoFormatada(numeroAcao){
  numeroFormatado = ''
  numeroFormatado = mapFormatacaoAcoes[numeroAcao]
  retornar numeroFormatado
}

estagioEfetivacaoRetencao = buscaParametros(exercicio);

def RESULT_GET = [:]

if(isComprovanteRetencao){
  def p_params = [
    exercicio : exercicio , 
    entidades : (entidade == null) ? [] : entidade , 
    datas: datas,
    tipoData : ((isEmissao == true) ? "EMISSAO" : "MOVIMENTACAO")
  ]
  RESULT_GET = GET_COMPRO_RET(p_params)
}

// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;
// imprimir "codigoAssinatura : $codigoAssinatura"
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
// chama função que gera a assintura dos relatórios
// imprimir "Assinaturas : " + listaAssinaturas


// condições para verificar se existe quebras
def isPrimeiraQuebra = false
def isSegundaQuebra = false
def isTerceiraQuebra = false


// trata o preenchimento dos dados da quebra no paramentro do relatório
switch ([p_quebra,p_segunda_quebra,p_terceira_quebra]){
  case {it -> it[0] != '' && it[1] != '' && it[2] != ''} :
    isPrimeiraQuebra = true
  isSegundaQuebra = true
  isTerceiraQuebra = true; break;
  case {it -> it[0] != '' && it[1] != '' && it[2] == ''} :
    isPrimeiraQuebra = true
  isSegundaQuebra = true; break;
  case {it -> it[0] == '' && it[1] != '' && it[2] != ''  } :
    isPrimeiraQuebra = true
  isSegundaQuebra = true
  p_quebra = p_segunda_quebra
  p_segunda_quebra = p_terceira_quebra
  p_terceira_quebra = ''; break;
  case {it -> it[0] == '' && it[1] == '' && it[2] != ''} :
    isPrimeiraQuebra = true
  p_quebra = p_terceira_quebra
  p_terceira_quebra = ''; break;
  case {it -> it[0] != '' && it[1] == '' && it[2] != ''} :
    isPrimeiraQuebra = true
  isSegundaQuebra = true
  p_segunda_quebra = p_terceira_quebra
  p_terceira_quebra = ''; break;
  case {it -> it[0] == '' && it[1] != '' && it[2] == ''} :
    isPrimeiraQuebra = true
  p_quebra = p_segunda_quebra
  p_segunda_quebra = ''; break;
  case {it -> it[0] != '' && it[1] == '' && it[2] == ''} :
    isPrimeiraQuebra = true; break;
}


if(isPrimeiraQuebra) { // se tivermos um quebra
  // case que trata a igualdade que os campos parametros possuem agora, visto que eles foram alterados no switch de preenchimento
  switch ([p_quebra, p_segunda_quebra, p_terceira_quebra,isPrimeiraQuebra,isSegundaQuebra,isTerceiraQuebra]) {
    case { it -> it[0] == it[1] && it[0] == it[2] }:
      isPrimeiraQuebra = true
    isSegundaQuebra = false
    isTerceiraQuebra = false
    p_segunda_quebra = ''
    p_terceira_quebra = ''; break;
    case { it -> it[0] != it[1] && it[1] == it[2] }:
      isTerceiraQuebra = false
    p_terceira_quebra = ''; break;
    case { it -> it[0] == it[1] && it[1] != it[2] }:
      isPrimeiraQuebra = true
    isSegundaQuebra = true
    isTerceiraQuebra = false
    p_terceira_quebra = ''; break;
  }
}

// imprimir "isPrimeiraQuebra : $isPrimeiraQuebra >> conteudo : $p_quebra"
// imprimir "isSegundaQuebra : $isSegundaQuebra >> conteudo : $p_segunda_quebra"
// imprimir "isTerceiraQuebra : $isTerceiraQuebra >> conteudo : $p_terceira_quebra"


p_solicitacaoFornecimento = [];
se(solicitacaoFornecimento){
  solicitacaoFornecimento = solicitacaoFornecimento.dividir(~/,/)
  percorrer(solicitacaoFornecimento){
    p_solicitacaoFornecimento << Integer.valueOf(item)
  }
}

//montando dados para executar o filtro do organograma corretamente
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      // pegando as formatações das mascaras de configurações do sistema
      mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
idOrganograma = idOrganograma.id;

if(organograma){
  organograma = organograma.sort{it}
}
p_organograma_aux = ""

if (conta){
  conta = (""+conta).substituir("[","").substituir("]","");  
}

if (divida){
  divida = (""+divida).substituir("[","").substituir("]","");  
}

if(recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel != null){
  
  idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $exercicio", primeiro : true)?.configRecurso?.id?:null
  filtroList = []
  niveisRecurso = []
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
  }
  
  //Monta a lista de recursos de acordo com os parâmetros selecionados
  listaIdsRecursos = [];
  fonteRecursos = Dados.contabilidade.v1.recursos;
  
  filtroRecursos = "configuracao.id = $idConfigRecurso"
  
  if(recurso){
    recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("'").replaceAll(",","','").replaceAll(" ","");
    filtroRecursos += " and numero in ($recurso)"; 
  }
  
  if(p_tipoRecurso == "ORDINARIO"){
    filtroRecursos += " and tipo = 'ORDINARIO'";
  }else if(p_tipoRecurso == "VINCULADO"){
    filtroRecursos += " and tipo = 'VINCULADO'";
  }
  
  if(p_categoriaRecurso == 'PRINCIPAL'){
    filtroRecursos += " and superavitFinanceiro = false"
  }else if(p_categoriaRecurso == 'SUPERAVIT'){
    filtroRecursos += " and superavitFinanceiro = true"
  }
  
  if(p_conteudoNivel != null){
    
    niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
      campos: "nivel, descricao, digitos",
      criterio : "configuracao.id = $idConfigRecurso"
    ).collect{it}.sort{it.nivel}
    for(it in p_conteudoNivel){
      if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
        suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
      }
    }
    //p_conteudoNivel = p_conteudoNivel.collect{Integer.valueOf(it)}
    
    def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivelRecurso}.digitos.sum() : 0
    
    def nvRecurso = niveisRecurso.find{it.nivel == p_nivelRecurso}
    for(it in p_conteudoNivel){
      def aux = nvRecurso.digitos - "$it".tamanho()
      if(aux < 0){
        suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
    filtroRecursos += " and (${filtroList.collect{"${it}"}.join(' or ')})"
  }
  
  
  dadosRecursos = fonteRecursos.busca(criterio: filtroRecursos,campos: "id, numero, tipo, superavitFinanceiro")
  
  percorrer (dadosRecursos) { itemRecursos ->
    listaIdsRecursos << itemRecursos.id
  }
  
  listaIdsRecursos = (listaIdsRecursos.size() > 0) ? listaIdsRecursos.unique() : [0];
}

mapa = [:];
mapaFin = [:];
mapaAux = [:];

fonteMovimentoEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;

camposFonteEmpenhos = "";

camposFonte  = "dataMovimentacao,tipoRegistro, entidade(id,nome), empenho.id,"
camposFonte += "valorEmpenhadoBruto, valorEmpenhadoAnulado,"
camposFonte += "valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado,valorLiquidadoBruto,"
camposFonte += "valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados, recursoEmpenho.numero,"
camposFonte += "valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados "
camposFonteEmpenhos = "id,valor,data,tipo,identificador,especificacao, numeroCadastro.numero,despesaLancada,"
camposFonteEmpenhos += "recursoVinculo.recurso(id, numero, superavitFinanceiro,descricao), despesa.numero, exercicio.ano, credor(id,nome,tipo), "
camposFonteEmpenhos += "processoAdministrativo(numeroProcesso,anoProcesso, modalidade, numeroContratacao, anoContratacao), "
camposFonteEmpenhos += "contaBancariaCredor.conta(numero,digito),"
camposFonteEmpenhos += "despesa.programa(numero,descricao), despesa.acao(numero,descricao),marcadores,lotesMarcadores,recursoVinculoDetalhamento.recurso(id,numero,superavitFinanceiro,descricao),"
camposFonteEmpenhos += "despesa.funcao(numero,descricao), despesa.subfuncao(numero,descricao), despesa.natureza(numero,descricao), natureza(numero,descricao),"
camposFonteEmpenhos += "despesa.organograma(numero,descricao),despesa.organograma.organogramaPai(numero,descricao),"
camposFonteEmpenhos += "processoAdministrativo.contrato(anoContratacao, numeroContratacao, numeroSolicitacaoFornecimento, anoSolicitacaoFornecimento), contrato(anoSolicitacaoFornecimento, numeroSolicitacaoFornecimento),"
camposFonteEmpenhos += "contrato(id, contratacaoId, numeroContratacao,anoContratacao), recursoVinculo.recurso.superavitFinanceiro, recursoVinculo.recurso.tipo, recursoVinculo.recurso.numero"

//@CON29189 - Adicionado filtro exercício, para restrição do período abrangendo multiplos exercício (data inicial e final)
criterioFonte = "exercicio.ano in ($exercicio)"
criterioBalanceteEmpenhos = "exercicio.ano in ($exercicio)"

if(valorInicial != null && valorFinal != null){ 
  valorFinal = valorFinal.toString().toBigDecimal().toPlainString() //! @CON-123269
  criterioFonte +=" and (empenho.valor >= $valorInicial and empenho.valor <= ${valorFinal})";  
}else{
  if(valorInicial != null && (valorFinal == null || valorFinal == "")){
    criterioFonte +=" and (empenho.valor >= $valorInicial)";        
  }else{
    if(valorInicial == null && (valorFinal != null || valorFinal == "")){
      valorFinal = valorFinal.toString().toBigDecimal().toPlainString() //! @CON-123269
      criterioFonte +=" and (empenho.valor <= ${valorFinal})";      
    }
  }  
}


if(marcador) {
  criterioFonte += " and marcador.descricao in ('${marcador.join('\',\'')}') "
  criterioBalanceteEmpenhos += " and empenho.marcador.descricao in ('${marcador.join('\',\'')}') "
}

if(p_loteMarcador) {
  criterioFonte += " and marcador.lote in ('${p_loteMarcador.join('\',\'')}') "
  criterioBalanceteEmpenhos += " and empenho.marcador.lote in ('${p_loteMarcador.join('\',\'')}') "
}

if(nao_incluir_empenho_tipo){
  criterioFonte += " and (";
  percorrer(nao_incluir_empenho_tipo){ tipoEmp ->
    if(indice == 0){
      criterioFonte += "tipo not in ('$tipoEmp')"; 
    } else {
      criterioFonte +=" and tipo not in ('$tipoEmp')"; 
    }    
  }
  criterioFonte += ")";
}

if(anoProcesso){
  criterioFonte += " and processoAdministrativo.anoProcesso in ($anoProcesso)";
}

if(numeroProcesso){
  criterioFonte += " and processoAdministrativo.numeroProcesso in ($numeroProcesso)";
  criterioBalanceteEmpenhos += " and empenho.processoAdministrativo.numeroProcesso in ($numeroProcesso)";
}

if(entidade) { 
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and entidade.id in ($entidade)"; 
  criterioBalanceteEmpenhos += " and entidade.id in ($entidade)"; 
}

if(credor){
  credor = credor.dividir(~/,/)
  criterioFonte += " and credor.id in (${credor.join(',')})"; 
  criterioBalanceteEmpenhos += " and empenho.credor.id in (${credor.join(',')})"; 
}

if(numeroDespesa) {
  numeroDespesa = ("" + numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
  criterioFonte += " and despesa.numero in ($numeroDespesa)";    
  criterioBalanceteEmpenhos += " and despesa.numero in ($numeroDespesa)";
}

if(empenhos){
  criterioFonte += " and numeroCadastro.numero in (${empenhos.join(',')})";
  criterioBalanceteEmpenhos += " and empenho.numeroCadastro.numero in (${empenhos.join(',')})";
}

if(recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel != null){
  criterioFonte += " and (recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')}) or recursoVinculoDetalhamento.recurso.id in (${listaIdsRecursos.join(',')}))";
}

if(funcao) {
  funcao = ("" + funcao).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and despesa.funcao.id in ($funcao)";
  criterioBalanceteEmpenhos += " and despesa.funcao.id in ($funcao)";
}

if(subFuncao) {
  subFuncao = ("" + subFuncao).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and despesa.subfuncao.id in ($subFuncao)";
  criterioBalanceteEmpenhos += " and despesa.subfuncao.id in ($subFuncao)";
}

if(programa) {
  programa = ("" + programa).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and despesa.programa.id in ($programa)";
  criterioBalanceteEmpenhos += " and despesa.programa.id in ($programa)";
}

index = 0
if(acao) {
  criterioFonte += " and ("
  criterioBalanceteEmpenhos += " and ("
  
  for(item in acao){
    o =  Caracteres.substituir(item,".", "");
    if(index == 0){
      criterioFonte += "despesa.acao.numero like '$o%'";
      criterioBalanceteEmpenhos += "despesa.acao.numero like '$o%'";
    } else {
      criterioFonte += " or despesa.acao.numero like '$o%'"
      criterioBalanceteEmpenhos += " or despesa.acao.numero like '$o%'"
    }
    index++
      } 
  
  criterioFonte += ")"
  criterioBalanceteEmpenhos += ")"
}

if(p_natureza) {
  p_natureza = p_natureza.replace("?", "_")
  natureza = p_natureza.dividir(~/,/);
  criterioFonte += " and (";
  percorrer(natureza) {
    if(indice == 0){
      criterioFonte += "natureza.numero like '$item%'"; 
    } else {
      criterioFonte += " or natureza.numero like '$item%'"; 
    }    
  }
  criterioFonte += ")";
}

if(divida){    
  criterioFonte += " and divida.id in ($divida)"; 
  criterioBalanceteEmpenhos += " and empenho.divida.id in ($divida)"; 
}

if(conveniosFilter){
  criterioFonte += " and convenio.convenioId in ($conveniosFilter)"
}

if(contratosFilter){  
}

if(precatorioFilter){
  criterioFonte += " and precatorio.id in ($precatorioFilter)"
  criterioBalanceteEmpenhos += " and empenho.precatorio.id in ($precatorioFilter)"
}

if(p_conteudo_organograma.size() > 0) {
  criterioFonte += " and (${filtroListOrg.collect{"despesa.organograma.${it}"}.join(' or ')})"
  criterioBalanceteEmpenhos += " and (${filtroListOrg.collect{"despesa.organograma.${it}"}.join(' or ')})"
}

if(p_conteudo_acao.size() > 0) {
  criterioFonte += " and (${filtroListAcao.collect{"despesa.acao.${it}"}.join(' or ')})"
  criterioBalanceteEmpenhos += " and (${filtroListAcao.collect{"despesa.acao.${it}"}.join(' or ')})"
}

if(organograma){
  criterioFonte += " and (";
  criterioBalanceteEmpenhos += " and (";
  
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
          criterioFonte += "despesa.organograma.numero like '$o%'"; 
          criterioBalanceteEmpenhos += "despesa.organograma.numero like '$o%'"; 
        } else {
          criterioFonte += " or despesa.organograma.numero like '$o%'"; 
          criterioBalanceteEmpenhos += " or despesa.organograma.numero like '$o%'"; 
        }  
        parar();
      }
    }
  }
  criterioFonte += ")";
  criterioBalanceteEmpenhos += ")";
}  

dtInicial = "$dataIni";  
dtFinal = "$dataFim";

if(isEmissao){
  fonteEmpenhos = Dados.contabilidade.v1.empenhos;
  dadosEmpenhos = fonteEmpenhos.busca(campos: camposFonteEmpenhos, criterio: "data >= $dataIni and data <= $dataFim and ".concat(criterioFonte))
  idsEmpenhos = dadosEmpenhos*.id;
  mapEmpenhos = dadosEmpenhos.groupBy{it.id.toString()}
}else{
  fonteBalanceteEmpenhos = Dados.contabilidade.v1.balanceteDiarioEmpenhos;
  
  criterioBalanceteEmpenhos += " and data >= $dataIni and data <= $dataFim"
  
  idsBalanceteEmpenhos = fonteBalanceteEmpenhos.busca(campos: "empenho(id)", criterio: criterioBalanceteEmpenhos).collect{it.empenho.id}

  fonteEmpenhos = Dados.contabilidade.v1.empenhos;
  dadosEmpenhos = []
  
  idsBalanceteEmpenhos.collate(200).each{ idEmp ->
    dadosEmpenhos += fonteEmpenhos.busca(campos: camposFonteEmpenhos, criterio: "id in (${idEmp.join(', ')}) and ".concat(criterioFonte)).collect{it}
  }
  
  idsEmpenhos = dadosEmpenhos*.id;
  mapEmpenhos = dadosEmpenhos.groupBy{it.id.toString()}
}

for(ids in idsEmpenhos.unique().collate(50)){
  criterioFonte = "empenho.id in (${ids.join(',')}) and tipoRegistro = 'EMPENHO'"
  if(isEmissao){ 
    newCriterio = criterioFonte.concat(" and (empenho.data >= $dtInicial and empenho.data <= $dtFinal)");
  }else{    
    //dataInicial = Datas.data(exercicioIni,1,1).formatar('yyyy-MM-dd');					
    //newCriterio = criterioFonte.concat(" and (dataMovimentacao >=$dataInicial and dataMovimentacao <= $dtFinal)");
    newCriterio = criterioFonte.concat(" and (dataMovimentacao >= $dtInicial and dataMovimentacao <= $dtFinal)");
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
  
  if(conta){
    //FONTE PARA PEGAR A CONTA BANCARIA DA BAIXA
    fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
    camposPag = "entidade.id,baixa(contaBancariaEntidade(id,conta(numero, digito, id))), empenho(id)";  
    
    criterioPagEmpenhos = "exercicio.ano = $exercicio"
    
    if(entidade) {
      entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
      criterioPagEmpenhos += " and entidade.id in ($entidade)"; 
    }
    criterioPagEmpenhos += " and baixa.contaBancariaEntidade.id in ($conta) and data <= $dataFim and data >= $dataIni";
    
    dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: camposPag, criterio: criterioPagEmpenhos).findAll{0 < 1};
      }
  
  switch(ordena){
    case "EMPENHO": ordenacaoFonte = "entidade.id asc, empenho.data asc, empenho.numero asc"; break;
    case "ELEMENTO": ordenacaoFonte = "entidade.id asc, empenho.naturezaDespesa.numero asc, empenho.data asc, empenho.numero asc"; break;
    case "RECURSO": ordenacaoFonte = "entidade.id asc, recurso.numero, empenho.data asc, empenho.numero asc"; break;  
    case "CREDOR" : ordenacaoFonte = "entidade.id asc, credor.nome asc, empenho.data asc, empenho.numero asc"; break;
    case "ACAO" : ordenacaoFonte = "entidade.id asc, acao.numero asc, empenho.data asc, empenho.numero asc"; break;
  }

  arrayEmp = []  // armazena os ids de empenhos para que seja novamente batido na fonte de dados  para buscar os saldos corretos dos empenhos
  percorrer(fonteMovimentoEmpenho.busca(campos:camposFonte,criterio:newCriterio, ordenacao: ordenacaoFonte)){ emp ->   

    empenho = mapEmpenhos[emp.empenho.id.toString()][0]

    if(recurso != null && empenho.recursoVinculoDetalhamento.recurso.id > 0 && empenho.recursoVinculoDetalhamento.recurso.id in listaIdsRecursos == false){
      continuar();
    }
    
    // quando tiver filtro por despesa lancamento temos que implementar por aqui mesmo o filtro
    if(isDespesaLancada){
      text = String.valueOf(empenho) // convertendo o texto para string para fazer uma checagem por expressao regular
      if(!(text =~/$DESPESA_LANCADA/)){
        continuar(); // colocando aqui ele nem entre nos ids de empenhos consultados depois, e não precisamos colocar esse código na proxima requisição da fonte.  
      }
    } 
    
    if(contratosFilter){
      contrato = empenho.contrato.numeroContratacao == 0 ? empenho.processoAdministrativo.contrato.numeroContratacao + '/' + empenho.processoAdministrativo.contrato.anoContratacao : empenho.contrato.numeroContratacao + '/' + empenho.contrato.anoContratacao
      
      if(!(contrato in (contratosFilter))){
        return
      }
    }
    
    if(identificador && !(empenho.identificador in identificador)) {
      continuar();
    }
    
    idEmpenho = empenho.id;
    //if(!isEmissao && empenho.data <= emp.dataMovimentacao) {
    if(!isEmissao && empenho.data < emp.dataMovimentacao) {
      arrayEmp << idEmpenho // armazena os ids de empenhos para que seja novamente batido na fonte de dados  para buscar os saldos corretos dos empenhos
      arrayEmp = arrayEmp.unique()
    }
    saldoBaixado = 0.0;
    saldoAnulado = 0.0;
    saldoPagar = 0.0;
    saldoLiquidar = 0.0;
    idEntidade = emp.entidade.id;
    if(consolidado == 'N'){       
      if(entidade.expressao(~/[,]+/).encontrouPadrao() == false){       
        nomeEntidade = emp.entidade.nome;
      }else{      
        nomeEntidade = "";
      }
    }else{  
      nomeEntidade = "";
    }
    numeroEmpenho = empenho.numeroCadastro.numero;
    anoEmpenho = empenho.exercicio.ano;
    tipoEmpenho = empenho.tipo;
    especificacao = empenho.especificacao;
    
    if(empenho.processoAdministrativo.contrato.numeroContratacao || empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento){
      contrato = "$empenho.processoAdministrativo.contrato.numeroContratacao/$empenho.processoAdministrativo.contrato.anoContratacao";
      numeroSF = "$empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento/$empenho.processoAdministrativo.contrato.anoSolicitacaoFornecimento"
    }else{
      contrato =  "$empenho.contrato.numeroContratacao/$empenho.contrato.anoContratacao";
      numeroSF = "$empenho.contrato.numeroSolicitacaoFornecimento/$empenho.contrato.anoSolicitacaoFornecimento"
    }
    
    modalidade = empenho.processoAdministrativo.modalidade;
    licitacao = "$empenho.processoAdministrativo.numeroContratacao/$empenho.processoAdministrativo.anoContratacao";
    numProcessoEmpenho = empenho.processoAdministrativo.numeroProcesso?:"";
    anoProcessoEmpenho = empenho.processoAdministrativo.anoProcesso?:"";
    if(numProcessoEmpenho){    
      proc = numProcessoEmpenho+"/"+anoProcessoEmpenho;
    }else{
      proc = "";
    }
    SF = empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento?:empenho.contrato.numeroSolicitacaoFornecimento?:"";
    data = empenho.data;
    numContaCredor = empenho.contaBancariaCredor.conta.numero;
    digContaCredor = empenho.contaBancariaCredor.conta.digito;
    if(digContaCredor){
      ContaCredor = numContaCredor+"-"+digContaCredor
    }else{
      ContaCredor = numContaCredor
    }
    entidadeNumero  = emp.entidade.id
    entidadeDespesa = emp.entidade.nome
    numFuncao = empenho.despesa.funcao.numero;
    descFuncao = empenho.despesa.funcao.descricao;
    numSubfuncao = empenho.despesa.subfuncao.numero;
    descSubFuncao = empenho.despesa.subfuncao.descricao;
    numPrograma = empenho.despesa.programa.numero;
    descPrograma = empenho.despesa.programa.descricao;
    numFuncional = numFuncao+"."+numSubfuncao+"."+numPrograma;  
    numRecurso = utilitarios.formatarCampo(mascaraRecurso,empenho.recursoVinculo.recurso.numero);
    descRecurso = empenho.recursoVinculo.recurso.descricao
    numRecursoExecutado =       (empenho?.recursoVinculoDetalhamento?.recurso?.numero?:              empenho.recursoVinculo.recurso.numero);
    recursoExecutadoSuperavit = (empenho?.recursoVinculoDetalhamento?.recurso?.superavitFinanceiro?: empenho.recursoVinculo.recurso.superavitFinanceiro);
    descRecursoExecutado = ((recursoExecutadoSuperavit == true ? "(SF) - " : "" ) + (empenho.recursoVinculoDetalhamento.recurso.descricao != "" ? empenho.recursoVinculoDetalhamento.recurso.descricao : empenho.recursoVinculo.recurso.descricao));
    numAcao = getAcaoFormatada(empenho.despesa.acao.numero);
    descAcao = empenho.despesa.acao.descricao;
    numDespesa = empenho.despesa.numero;
    numNaturezaDesp = empenho.despesa.natureza.numero;
    descNaturezaDesp = empenho.despesa.natureza.descricao;
    numNaturezaEmp = empenho.natureza.numero;
    descNaturezaEmp = empenho.natureza.descricao;
    numOrganograma = empenho.despesa.organograma.numero ;
    descOrganograma = empenho.despesa.organograma.descricao ;
    numOrganogramaPai = empenho.despesa.organograma.organogramaPai.numero ;
    descOrganogramaPai = empenho.despesa.organograma.organogramaPai.descricao ;
    dataEmp = empenho.data.formatar('dd/MM/yyyy') ;
    dataMes = empenho.data.formatar('MM') ;
    identificadorEmpenho = empenho.identificador ;   
    
    //numNaturezaEmp = utilitarios.formatarCampo(mascaraNaturezaDespesa,empenho.natureza.numero);
    idCredor = empenho?.credor?.id?:0;
    nomeCredor = empenho?.credor?.nome?:"";
    valorEmpenhadoBruto = emp.valorEmpenhadoBruto //((emp.valorEmpenhadoBruto != 0.00) ?  emp.valorEmpenhadoBruto : empenho.valor);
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
    
    param = [
      entidadeNumero : entidadeNumero,
      entidadeDespesa : entidadeDespesa,
      numDespesa      : numDespesa,
      numOrganograma  : numOrganograma,
      descOrganograma : descOrganograma,
      numOrganogramaPai  : numOrganogramaPai,
      descOrganogramaPai : descOrganogramaPai,
      numFuncao       : numFuncao,
      descFuncao      : descFuncao,
      numSubFuncao    : numSubfuncao,
      descSubFuncao   : descSubFuncao,
      numPrograma     : numPrograma,
      descPrograma    : descPrograma,
      numAcao         : numAcao,
      descAcao        : descAcao,
      numNaturezaDesp : numNaturezaDesp,
      descNaturezaDesp : descNaturezaDesp,
      numNaturezaEmp : numNaturezaEmp,
      descNaturezaEmp : descNaturezaEmp,
      numRecurso : numRecurso,
      numRecursoExecutado   : numRecursoExecutado,
      descRecursoExecutado  : descRecursoExecutado,
      descRecurso : descRecurso,
      mascaraOrganograma : mascaraOrganograma,
      mascaraNaturezaDespesa : mascaraNaturezaDespesa,
      mascaraRecurso : mascaraRecurso,
      idCredor : idCredor,
      nomeCredor : nomeCredor,
      data : dataEmp,
      dataMes : dataMes,
      identificador : identificadorEmpenho,
      tipoEmp : tipoEmpenho
    ]
    
    if(emp.tipoRegistro == "RESTO"){
      valorRetidoBruto = 0.0
      valorRetidoAnulado = 0.0;
    }
    
    saldoBaixado = (valorBaixadoBruto + valorPagoRestosPagarProcessados + valorPagoRestosPagarNaoProcessados + valorRetidoBruto);
    saldoAnulado = (valorBaixadoAnulado + valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarNaoProcessados + valorRetidoAnulado);
    saldoPagar = (valorEmpenhadoBruto - valorEmpenhadoAnulado) - (saldoBaixado - saldoAnulado);
    saldoLiquidar = (valorEmpenhadoBruto - valorEmpenhadoAnulado) - (valorLiquidadoBruto - valorLiquidadoAnulado);
    
    contaId = 0;
    if(conta){ contaId = dadosPagamentosEmpenhos.find{k -> k.empenho.id == idEmpenho}?.baixa?.contaBancariaEntidade?.id?:0}
    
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
    
    grupo = [
      idEmpenho: idEmpenho,
      contaId: contaId,
    ];
    // incrementando o agrupamento caso necessário
    if(isPrimeiraQuebra){
      grupo << [quebra : quebraChave, descricaoQuebra: quebraDescricao]
    }
    if(isSegundaQuebra){
      grupo << [segundaQuebra: segundaQuebraChave , descricaoSegundaQuebra: segundaQuebraDescricao]
    }
    if(isTerceiraQuebra){
      grupo << [terceiraQuebra: terceiraQuebraChave , descricaoTerceiraQuebra: terceiraQuebraDescricao]
    }
    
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
        saldoPagar: mapa[grupo].saldoPagar + saldoPagar,
        saldoLiquidar: mapa[grupo].saldoLiquidar + saldoLiquidar
      ];
    } else {
      def listaComprovantes = []
      def listaRetencoes = []
      if(isComprovanteRetencao){
        if(RESULT_GET[empenho.id]){
          
          for(map in RESULT_GET[empenho.id].liquidacoes){
            listaComprovantes += map.value.comprovantes
            listaRetencoes += map.value.retencoes 
          }
          if (estagioEfetivacaoRetencao == "PAGAMENTO" && RESULT_GET[empenho.id].pagamentos) { 
            for(map in RESULT_GET[empenho.id].pagamentos){
              listaRetencoes += map.value.retencoes 
            }
          }
        }
        
      }
      
      mapa[grupo] = [
        idEntidade: idEntidade,
        nomeEntidade: nomeEntidade,
        numeroEmpenho: numeroEmpenho,
        anoEmpenho: anoEmpenho,
        tipoEmpenho: tipoEmpenho,
        especificacao: especificacao,
        numProcesso: numProcessoEmpenho,
        contrato: contrato,
        numeroSF: numeroSF,
        modalidade: modalidade,
        licitacao: licitacao,
        anoProcesso: anoProcessoEmpenho,
        proc: proc,
        SF: SF,
        data : data,
        dataMes : dataMes,
        numContaCredor : numContaCredor,
        digContaCredor : digContaCredor,
        ContaCredor: ContaCredor,
        contaId: contaId,
        numFuncao : numFuncao,
        numSubfuncao : numSubfuncao,
        numPrograma : numPrograma,
        numFuncional: numFuncional,
        numRecurso : utilitarios.formatarCampo(mascaraRecurso,numRecursoExecutado),
        numAcao : numAcao,
        numDespesa : numDespesa,
        numNaturezaDesp : numNaturezaDesp,
        numNaturezaEmp : numNaturezaEmp,
        idCredor : idCredor,
        idEmpenho : idEmpenho,
        nomeCredor : nomeCredor,
        listaComprovantes : listaComprovantes,
        listaRetencoes : listaRetencoes,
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
        saldoPagar  : saldoPagar,
        saldoLiquidar : saldoLiquidar
      ];    
    }  
  }//percorrer
}//Fim mes

// buscando alimenando os saldos anteriores... 
if(!isEmissao && emitirPor != "EMPENHO"){
  for(getPage in arrayEmp.collate(300)){
    idPage = getPage.join(",")
    dataInicial = Datas.data(exercicioIni,1,1).formatar('yyyy-MM-dd');
    //@CON29189 - Adicionado filtro exercício, para restrição do período abrangendo multiplos exercício (data inicial e final)
    criterioFonte = "empenho.id in ($idPage) and tipoRegistro = 'EMPENHO' and exercicio.ano in ($exercicio)" 
    criterioFonte += " and dataMovimentacao >= $dataInicial and dataMovimentacao < $dataIni"
    
    for(emp in fonteMovimentoEmpenho.busca(campos:camposFonte,criterio:criterioFonte, ordenacao: ordenacaoFonte)){ 
      idEmpenho = empenho.id;
      idEntidade = emp.entidade.id;
      numeroEmpenho = empenho.numeroCadastro.numero;
      anoEmpenho = empenho.exercicio.ano;
      saldoBaixado = 0.0;
      saldoAnulado = 0.0;
      saldoPagar = 0.0;
      saldoLiquidar = 0.0;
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
      
      entidadeNumero  = emp.entidade.id
      entidadeDespesa = emp.entidade.nome
      numFuncao = empenho.despesa.funcao.numero;
      descFuncao = empenho.despesa.funcao.descricao;
      numSubfuncao = empenho.despesa.subfuncao.numero;
      descSubFuncao = empenho.despesa.subfuncao.descricao;
      numPrograma = empenho.despesa.programa.numero;
      descPrograma = empenho.despesa.programa.descricao;
      numFuncional = numFuncao+"."+numSubfuncao+"."+numPrograma;  
      numRecurso = utilitarios.formatarCampo(mascaraRecurso,empenho.recursoVinculo.recurso.numero);
      numRecursoExecutado =       (empenho?.recursoVinculoDetalhamento?.recurso?.numero?:              empenho.recursoVinculo.recurso.numero);
      recursoExecutadoSuperavit = (empenho?.recursoVinculoDetalhamento?.recurso?.superavitFinanceiro?: empenho.recursoVinculo.recurso.superavitFinanceiro);
      descRecursoExecutado = ((recursoExecutadoSuperavit == true ? "(SF) - " : "" ) + (empenho.recursoVinculoDetalhamento.recurso.descricao != "" ? empenho.recursoVinculoDetalhamento.recurso.descricao : empenho.recursoVinculo.recurso.descricao));
      descRecurso = empenho.recursoVinculo.recurso.descricao;
      numAcao = getAcaoFormatada(empenho.despesa.acao.numero);
      descAcao = empenho.despesa.acao.descricao;
      numDespesa = empenho.despesa.numero;
      numNaturezaDesp = empenho.despesa.natureza.numero;
      descNaturezaDesp = empenho.despesa.natureza.descricao;
      numNaturezaEmp = empenho.natureza.numero;
      descNaturezaEmp = empenho.natureza.descricao;
      numOrganograma = empenho.despesa.organograma.numero ;
      descOrganograma = empenho.despesa.organograma.descricao ;
      numOrganogramaPai = empenho.despesa.organograma.organogramaPai.numero ;
      descOrganogramaPai = empenho.despesa.organograma.organogramaPai.descricao ;
      dataEmp = empenho.data.formatar('dd/MM/yyyyy') ;
      dataMes = empenho.data.formatar('MM') ;
      identificadorEmpenho = empenho.identificador ;
      tipoEmpenho = empenho.tipo ;
      
      param = [
        entidadeNumero : entidadeNumero,
        entidadeDespesa : entidadeDespesa,
        numDespesa      : numDespesa,
        numOrganograma  : numOrganograma,
        descOrganograma : descOrganograma,
        numOrganogramaPai  : numOrganogramaPai,
        descOrganogramaPai : descOrganogramaPai,
        numFuncao       : numFuncao,
        descFuncao      : descFuncao,
        numSubFuncao    : numSubfuncao,
        descSubFuncao   : descSubFuncao,
        numPrograma     : numPrograma,
        descPrograma    : descPrograma,
        numAcao         : numAcao,
        descAcao        : descAcao,
        numNaturezaDesp : numNaturezaDesp,
        descNaturezaDesp : descNaturezaDesp,
        numNaturezaEmp : numNaturezaEmp,
        descNaturezaEmp : descNaturezaEmp,
        numRecurso : utilitarios.formatarCampo(mascaraRecurso,numRecursoExecutado),
        descRecurso : descRecurso,
        numRecursoExecutado   : numRecursoExecutado,
        descRecursoExecutado  : descRecursoExecutado,
        mascaraOrganograma : mascaraOrganograma,
        mascaraNaturezaDespesa : mascaraNaturezaDespesa,
        mascaraRecurso : mascaraRecurso,
        idCredor : idCredor,
        nomeCredor : nomeCredor,
        data : dataEmp,
        dataMes : dataMes,
        identificador : identificadorEmpenho,
        tipoEmp : tipoEmpenho
      ]
      
      
      if(emp.tipoRegistro == "RESTO"){
        valorRetidoBruto = 0.0
        valorRetidoAnulado = 0.0;
      }
      
      saldoBaixado = (valorBaixadoBruto + valorPagoRestosPagarProcessados + valorPagoRestosPagarNaoProcessados + valorRetidoBruto);
      saldoAnulado = (valorBaixadoAnulado + valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarNaoProcessados + valorRetidoAnulado);
      saldoPagar = (valorEmpenhadoBruto - valorEmpenhadoAnulado) - (saldoBaixado - saldoAnulado);
      saldoLiquidar = (valorEmpenhadoBruto - valorEmpenhadoAnulado) - (valorLiquidadoBruto - valorLiquidadoAnulado);
      
      contaId = 0;
      if(conta){ contaId = dadosPagamentosEmpenhos.find{k -> k.empenho.id == idEmpenho}?.baixa?.contaBancariaEntidade?.id?:0}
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
      
      grupo = [
        idEmpenho: idEmpenho,
        contaId: contaId,
      ];
      // incrementando o agrupamento caso necessário
      if(isPrimeiraQuebra){
        grupo <<  [quebra : quebraChave, descricaoQuebra: quebraDescricao]
      }
      if(isSegundaQuebra){
        grupo <<  [segundaQuebra: segundaQuebraChave , descricaoSegundaQuebra: segundaQuebraDescricao]
      }
      if(isTerceiraQuebra){
        grupo <<  [terceiraQuebra: terceiraQuebraChave , descricaoTerceiraQuebra: terceiraQuebraDescricao]
      }
      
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
          saldoPagar: mapa[grupo].saldoPagar + saldoPagar,
          saldoLiquidar: mapa[grupo].saldoLiquidar + saldoLiquidar
        ];
      }
    }
  }
}

if(conta){
  mapaAux = mapa.findAll{a -> a.key.get("contaId") != 0};
    }else{
  mapaAux = mapa;
}

switch(emitirPor){
  case "EMPENHO":
  mapaFin = mapaAux;
  break;  
  case "PAGOS":
  mapaFin = mapaAux.findAll{a -> a.value.get("saldoPagar") == 0}; 
    break;
  case "PAGAR":
  mapaFin = mapaAux.findAll{a -> a.value.get("saldoPagar") != 0}; 
    break;
  case "LIQUIDAR":
  mapaFin = mapaAux.findAll{a -> ((a.value.get("valorEmpenhadoBruto") - a.value.get("valorEmpenhadoAnulado")) - (a.value.get("valorLiquidadoBruto") - a.value.get("valorLiquidadoAnulado"))) != 0}; 
    break;
}  

q1 = (isPrimeiraQuebra == true) ? descquebra(p_quebra) : ''
q2 = (isSegundaQuebra == true) ? descquebra(p_segunda_quebra) : ''
q3 = (isTerceiraQuebra == true) ? descquebra(p_terceira_quebra) : ''

listaDepuracao = []

mapaFin.each { k, v ->  
  somaPorTipoRet = [:]
  def ordenaString = ""
  def ordenaInteger = 0
  def totalOrcamentaria = 0
  def totalExtraorcamentaria = 0
  if (v.listaRetencoes.size() > 0) {
    somaPorTipoRet = v.listaRetencoes.groupBy { it.tipo }.collectEntries { tipo, lista ->
      def totalPorTipo = lista.sum { it.valor }
      
      if (tipo == "ORCAMENTARIA") {
        totalOrcamentaria += totalPorTipo
      } else if (tipo == "EXTRAORCAMENTARIA") {
        totalExtraorcamentaria += totalPorTipo
      }
     
      [tipo, totalPorTipo]
    }
  }
  
  switch(ordena){
    case "EMPENHO": ordenaInteger =  Integer.valueOf(String.valueOf(v.numeroEmpenho)) ; break;
    case "ELEMENTO": ordenaString =  v.numNaturezaEmp; break;
    case "RECURSO": ordenaString  =  v.numRecurso; break;  
    case "CREDOR" : ordenaString  =  v.nomeCredor; break;
    case "ACAO" : ordenaString  =  v.numAcao; break;
    
  }
  se(solicitacaoFornecimento != null){
    se(v.SF in p_solicitacaoFornecimento ){
      listaDepuracao << [
        quebra: k?.quebra?:'',
        descricaoQuebra: k?.descricaoQuebra?:'',
        segundaQuebra: k?.segundaQuebra?:'',
        descricaoSegundaQuebra: k?.descricaoSegundaQuebra?:'',
        terceiraQuebra: k?.terceiraQuebra?:'',
        descricaoTerceiraQuebra: k?.descricaoTerceiraQuebra?:'',
        isPrimeiraQuebra :  isPrimeiraQuebra,
        isSegundaQuebra : isSegundaQuebra,
        isTerceiraQuebra : isTerceiraQuebra,
        q1 : q1,
        q2 : q2,
        q3 : q3,
        idEntidade : v.idEntidade,
        nomeEntidade : v.nomeEntidade,
        numeroEmpenho : Integer.valueOf(String.valueOf(v.numeroEmpenho)),
        anoEmpenho : v.anoEmpenho,
        tipoEmpenho : v.tipoEmpenho,
        especificacao : v.especificacao,
        numProcesso: v.numProcesso,
        anoProcesso: v.anoProcesso,
        contrato: v.contrato,
        numeroSF: v.numeroSF,
        modalidade: v.modalidade,
        licitacao: v.licitacao,
        proc : v.proc,
        SF: v.SF,
        data : v.data,
        dataMes : v.dataMes,
        numContaCredor : v.numContaCredor,
        digContaCredor : v.digContaCredor,
        ContaCredor: v.ContaCredor,
        numFuncao : v.numFuncao,
        numSubfuncao : v.numSubfuncao,
        numPrograma : v.numPrograma,
        numFuncional: v.numFuncional,
        numRecurso : v.numRecurso,
        numAcao : v.numAcao,
        numDespesa : v.numDespesa,
        numNaturezaDesp : v.numNaturezaDesp,
        numNaturezaEmp : v.numNaturezaEmp,
        idCredor : v.idCredor,
        idEmpenho : Integer.valueOf(String.valueOf(k.idEmpenho)),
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
        saldoLiquidar : v.saldoLiquidar,
        listaComprovantes : v.listaComprovantes ,
        listaRetencoes : v.listaRetencoes,
        listaAssinaturas: listaAssinaturas,
        ordenaString : ordenaString , 
        ordenaInteger : ordenaInteger,
        somaPorTipoRet: somaPorTipoRet,
        totalOrcamentaria: totalOrcamentaria,
        totalExtraorcamentaria: totalExtraorcamentaria
      ]
      fonte.inserirLinha([
        quebra: k?.quebra?:'',
        descricaoQuebra: k?.descricaoQuebra?:'',
        segundaQuebra: k?.segundaQuebra?:'',
        descricaoSegundaQuebra: k?.descricaoSegundaQuebra?:'',
        terceiraQuebra: k?.terceiraQuebra?:'',
        descricaoTerceiraQuebra: k?.descricaoTerceiraQuebra?:'',
        isPrimeiraQuebra :  isPrimeiraQuebra,
        isSegundaQuebra : isSegundaQuebra,
        isTerceiraQuebra : isTerceiraQuebra,
        q1 : q1,
        q2 : q2,
        q3 : q3,
        idEntidade : v.idEntidade,
        nomeEntidade : v.nomeEntidade,
        numeroEmpenho : Integer.valueOf(String.valueOf(v.numeroEmpenho)),
        anoEmpenho : v.anoEmpenho,
        tipoEmpenho : v.tipoEmpenho,
        especificacao : v.especificacao,
        numProcesso: v.numProcesso,
        anoProcesso: v.anoProcesso,
        contrato: v.contrato,
        numeroSF: v.numeroSF,
        modalidade: v.modalidade,
        licitacao: v.licitacao,
        proc : v.proc,
        SF: v.SF,
        data : v.data,
        dataMes : v.dataMes,
        numContaCredor : v.numContaCredor,
        digContaCredor : v.digContaCredor,
        ContaCredor: v.ContaCredor,
        numFuncao : v.numFuncao,
        numSubfuncao : v.numSubfuncao,
        numPrograma : v.numPrograma,
        numFuncional: v.numFuncional,
        numRecurso : v.numRecurso,
        numAcao : v.numAcao,
        numDespesa : v.numDespesa,
        numNaturezaDesp : v.numNaturezaDesp,
        numNaturezaEmp : v.numNaturezaEmp,
        idCredor : v.idCredor,
        idEmpenho : Integer.valueOf(String.valueOf(k.idEmpenho)),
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
        saldoLiquidar : v.saldoLiquidar,
        listaComprovantes : v.listaComprovantes ,
        listaRetencoes : v.listaRetencoes,
        listaAssinaturas: listaAssinaturas,
        ordenaString : ordenaString , 
        ordenaInteger : ordenaInteger,
        siaficIdentificacao : siaficIdentificacao,
        somaPorTipoRet: somaPorTipoRet,
        totalOrcamentaria: totalOrcamentaria,
        totalExtraorcamentaria: totalExtraorcamentaria
      ]);
    }
  }senao{
    listaDepuracao << [
      quebra: k?.quebra?:'',
      descricaoQuebra: k?.descricaoQuebra?:'',
      segundaQuebra: k?.segundaQuebra?:'',
      descricaoSegundaQuebra: k?.descricaoSegundaQuebra?:'',
      terceiraQuebra: k?.terceiraQuebra?:'',
      descricaoTerceiraQuebra: k?.descricaoTerceiraQuebra?:'',
      isPrimeiraQuebra :  isPrimeiraQuebra,
      isSegundaQuebra : isSegundaQuebra,
      isTerceiraQuebra : isTerceiraQuebra,
      q1 : q1,
      q2 : q2,
      q3 : q3,
      idEntidade : v.idEntidade,
      nomeEntidade : v.nomeEntidade,
      numeroEmpenho : Integer.valueOf(String.valueOf(v.numeroEmpenho)),
      anoEmpenho : v.anoEmpenho,
      tipoEmpenho : v.tipoEmpenho,
      especificacao : v.especificacao,
      numProcesso: v.numProcesso,
      anoProcesso: v.anoProcesso,
      contrato: v.contrato,
      numeroSF: v.numeroSF,
      modalidade: v.modalidade,
      licitacao: v.licitacao,
      proc : v.proc,
      SF: v.SF,
      data : v.data,
      dataMes : v.dataMes,
      numContaCredor : v.numContaCredor,
      digContaCredor : v.digContaCredor,
      ContaCredor: v.ContaCredor,
      numFuncao : v.numFuncao,
      numSubfuncao : v.numSubfuncao,
      numPrograma : v.numPrograma,
      numFuncional: v.numFuncional,
      numRecurso : v.numRecurso,
      numAcao : v.numAcao,
      numDespesa : v.numDespesa,
      numNaturezaDesp : v.numNaturezaDesp,
      numNaturezaEmp : v.numNaturezaEmp,
      idCredor : v.idCredor,
      idEmpenho : Integer.valueOf(String.valueOf(k.idEmpenho)),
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
      saldoLiquidar : v.saldoLiquidar,
      listaComprovantes : v.listaComprovantes ,
      listaRetencoes : v.listaRetencoes,
      listaAssinaturas: listaAssinaturas,
      ordenaString : ordenaString , 
      ordenaInteger : ordenaInteger,
      somaPorTipoRet: somaPorTipoRet,
      totalOrcamentaria: totalOrcamentaria,
      totalExtraorcamentaria: totalExtraorcamentaria
    ]
    fonte.inserirLinha([
      quebra: k?.quebra?:'',
      descricaoQuebra: k?.descricaoQuebra?:'',
      segundaQuebra: k?.segundaQuebra?:'',
      descricaoSegundaQuebra: k?.descricaoSegundaQuebra?:'',
      terceiraQuebra: k?.terceiraQuebra?:'',
      descricaoTerceiraQuebra: k?.descricaoTerceiraQuebra?:'',
      isPrimeiraQuebra :  isPrimeiraQuebra,
      isSegundaQuebra : isSegundaQuebra,
      isTerceiraQuebra : isTerceiraQuebra,
      q1 : q1,
      q2 : q2,
      q3 : q3,
      idEntidade : v.idEntidade,
      nomeEntidade : v.nomeEntidade,
      numeroEmpenho : Integer.valueOf(String.valueOf(v.numeroEmpenho)),
      anoEmpenho : v.anoEmpenho,
      tipoEmpenho : v.tipoEmpenho,
      especificacao : v.especificacao,
      numProcesso: v.numProcesso,
      anoProcesso: v.anoProcesso,
      contrato: v.contrato,
      numeroSF: v.numeroSF,
      modalidade: v.modalidade,
      licitacao: v.licitacao,
      proc : v.proc,
      SF: v.SF,
      data : v.data,
      dataMes : v.dataMes,
      numContaCredor : v.numContaCredor,
      digContaCredor : v.digContaCredor,
      ContaCredor: v.ContaCredor,
      numFuncao : v.numFuncao,
      numSubfuncao : v.numSubfuncao,
      numPrograma : v.numPrograma,
      numFuncional: v.numFuncional,
      numRecurso : v.numRecurso,
      numAcao : v.numAcao,
      numDespesa : v.numDespesa,
      numNaturezaDesp : v.numNaturezaDesp,
      numNaturezaEmp : v.numNaturezaEmp,
      idCredor : v.idCredor,
      idEmpenho : Integer.valueOf(String.valueOf(k.idEmpenho)),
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
      saldoLiquidar : v.saldoLiquidar,
      listaComprovantes : v.listaComprovantes ,
      listaRetencoes : v.listaRetencoes,
      listaAssinaturas: listaAssinaturas,
      ordenaString : ordenaString , 
      ordenaInteger : ordenaInteger,
      siaficIdentificacao : siaficIdentificacao,
      somaPorTipoRet: somaPorTipoRet,
      totalOrcamentaria: totalOrcamentaria,
      totalExtraorcamentaria: totalExtraorcamentaria
    ]);
  }  
}

retornar fonte
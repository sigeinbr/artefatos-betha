utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();
utilitarioCadastral = importar "bth.contabil.utilitarios.auxiliar.cadastral";

// FUNCAO RESPONSAVEL POR GERAR O AGRUPAMENTO, CONFORME SELECAO DO USUÁRIO
def setAgrupamentos = { grupo, dados ->
  aux = [
    grupo1: null,
    descGrupo1: null,
    agrupador1: null,
    grupo2: null,
    descGrupo2: null,
    agrupador2: null,
    grupo3: null,
    descGrupo3: null,
    agrupador3: null,
    grupo4: null,
    descGrupo4: null,
    agrupador4: null,
    grupo5: null,
    descGrupo5: null,
    agrupador5: null,
    grupo6: null,
    descGrupo6: null,
    agrupador6: null,
    grupo7: null,
    descGrupo7: null,
    agrupador7: null
  ]

  getValor = { a, b ->
    log = [];
    switch(a){
      case "BANCO": log = [ numero: b.banco, descricao: (" - " + b.bancoNome), agrupador: "Banco" ]; break;
      case "AGENCIA": log = [ numero: (b.agencia + "-" + b.agenciaDigito), descricao: (" - " + b.agenciaNome), agrupador: "Agência" ]; break;
      case "TP_CONTA": log = [ numero: b.tipoContaMapa, descricao: "", agrupador: "Tipo da conta" ]; break;
      case "TP_APLIC": log = [ numero: b.tipoAplicacaoD?:"Corrente", descricao: "", agrupador: "Tipo da aplicação" ]; break;
      case "REC": log = [ numero: b.recursoN, descricao: (" - " + b.recursoD), agrupador: "Recurso" ]; break;
      case "TP_REC": log = [ numero: b.recursoTipo, descricao: "", agrupador: "Tipo do recurso" ]; break;
      case "CT_REC": log = [ numero: "Recurso", descricao: (b.recursoSF == false ? " Principal" : " de Superávit financeiro"), agrupador: "Categoria do recurso" ]; break;
      case "M_REC": log = [ numero: b.recursoMarcador?:"Marcador não informado", descricao: "", agrupador: "Marcador do recurso" ]; break;
      case "ORG_1": log = [ numero: b.organogramaN1.size() > 0 ? b.organogramaN1.join(', ') : "Sem organograma informado", descricao: "", agrupador: "Organograma Nível 1" ]; break;
      // @CON-140950: Quando a conta não tem vínculo no nível pedido pelo agrupamento (ex.: ORG_2), mas tem
      // em um nível mais alto (ex.: só nível 1), usamos esse nível mais alto como fallback em vez de mostrar
      // "Sem organograma informado" - a conta TEM organograma informado, só não no nível mais detalhado.
      case "ORG_2":
        if(b.organogramaN2.size() > 0){
          log = [ numero: b.organogramaN2.join(', '), descricao: "", agrupador: "Organograma Nível 2" ]
        }else if(b.organogramaN1.size() > 0){
          log = [ numero: b.organogramaN1.join(', '), descricao: "", agrupador: "Organograma Nível 2" ]
        }else{
          log = [ numero: "Sem organograma informado", descricao: "", agrupador: "Organograma Nível 2" ]
        }
        break;
      case "ORG_3":
        if(b.organogramaN3.size() > 0){
          log = [ numero: b.organogramaN3.join(', '), descricao: "", agrupador: "Organograma Nível 3" ]
        }else if(b.organogramaN2.size() > 0){
          log = [ numero: b.organogramaN2.join(', '), descricao: "", agrupador: "Organograma Nível 3" ]
        }else if(b.organogramaN1.size() > 0){
          log = [ numero: b.organogramaN1.join(', '), descricao: "", agrupador: "Organograma Nível 3" ]
        }else{
          log = [ numero: "Sem organograma informado", descricao: "", agrupador: "Organograma Nível 3" ]
        }
        break;
      case "ORG_4":
        if(b.organogramaN4.size() > 0){
          log = [ numero: b.organogramaN4.join(', '), descricao: "", agrupador: "Organograma Nível 4" ]
        }else if(b.organogramaN3.size() > 0){
          log = [ numero: b.organogramaN3.join(', '), descricao: "", agrupador: "Organograma Nível 4" ]
        }else if(b.organogramaN2.size() > 0){
          log = [ numero: b.organogramaN2.join(', '), descricao: "", agrupador: "Organograma Nível 4" ]
        }else if(b.organogramaN1.size() > 0){
          log = [ numero: b.organogramaN1.join(', '), descricao: "", agrupador: "Organograma Nível 4" ]
        }else{
          log = [ numero: "Sem organograma informado", descricao: "", agrupador: "Organograma Nível 4" ]
        }
        break;
      case "ORG_1_EXEC": log = [ numero: b.organogramaN1Exec ?: "Sem organograma informado (Nível 1)", descricao: b.organogramaN1ExecDesc ?: "", agrupador: "Organograma Nível 1 (movimento)" ]; break;
      case "ORG_2_EXEC": log = [ numero: b.organogramaN2Exec ?: "Sem organograma informado (Nível 2)", descricao: b.organogramaN2ExecDesc ?: "", agrupador: "Organograma Nível 2 (movimento)" ]; break;
    }
    return log
  }

  grupo.eachWithIndex{ k, v ->
    valores = getValor(k,dados);
    posicao = (v+1);
    aux["grupo$posicao"] = valores.numero;
    aux["descGrupo$posicao"] = valores.descricao;
    aux["agrupador$posicao"] = valores.agrupador;
  }

  return aux
}

def getVigencias = {
  dadosVigencias = Dados.contabilidade.v1.contasBancarias.vigencias.busca(criterio: "entidade.id = $entidade", //contaBancariaEntidade.id = null
                                                                          campos: "contaBancariaEntidade.id, dataInicial, dataFinal",
                                                                          ordenacao: "id desc")

  for (item in dadosVigencias) {
    chave = [conta: item.contaBancariaEntidade.id]
    if(!mapVigencias[chave]){
      mapVigencias[chave] = [dataInicial: item.dataInicial,
                             dataFinal: Datas.ano(item.dataFinal) == 1800 ? null : item.dataFinal];
    }
  }
}

esquema = [ grupo1: Esquema.caracter,
            descGrupo1: Esquema.caracter,
            agrupador1: Esquema.caracter,
            grupo2: Esquema.caracter,
            descGrupo2: Esquema.caracter,
            agrupador2: Esquema.caracter,
            grupo3: Esquema.caracter,
            descGrupo3: Esquema.caracter,
            agrupador3: Esquema.caracter,
            grupo4: Esquema.caracter,
            descGrupo4: Esquema.caracter,
            agrupador4: Esquema.caracter,
            grupo5: Esquema.caracter,
            descGrupo5: Esquema.caracter,
            agrupador5: Esquema.caracter,
            grupo6: Esquema.caracter,
            descGrupo6: Esquema.caracter,
            agrupador6: Esquema.caracter,
            grupo7: Esquema.caracter,
            descGrupo7: Esquema.caracter,
            agrupador7: Esquema.caracter,
            banco: Esquema.caracter,
            bancoNome: Esquema.caracter,
            agencia: Esquema.caracter,
            agenciaDigito: Esquema.caracter,
            agenciaNome: Esquema.caracter,
            entidadeConta: Esquema.caracter,
            contaId: Esquema.caracter,
            conta: Esquema.caracter,
            contaDigito: Esquema.caracter,
            contaDescricao: Esquema.caracter,
            tipoConta: Esquema.caracter,
            tipoAplicacaoId: Esquema.inteiro,
            tipoAplicacaoD: Esquema.caracter,
            recursoN: Esquema.caracter,
            recursoD: Esquema.caracter,
            recursoSF: Esquema.caracter,
            recursoTipo: Esquema.caracter,
            saldoant: Esquema.numero,
            valorEntr: Esquema.numero,
            valorSaid: Esquema.numero,
            saldofinal: Esquema.numero,
            periodoEmissao: Esquema.caracter,
            detalharContas: Esquema.caracter,
            listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                               cpf: Esquema.caracter,
                                               funcao: Esquema.caracter,
                                               complemento: Esquema.caracter ]),
            siaficIdentificacao: Esquema.caracter
          ];

fonte = Dados.dinamico.v2.novo(esquema);

consolidado = parametros.consolidado?.selecionado?.valor?:null;
entidade = parametros.entidade?.valor?:null;
p_data = parametros.p_data?.valor?:null;
p_data_fim = parametros.p_data_fim.valor?:null;
p_agrupar = parametros.p_agrupar?.valor?:null;
conta = parametros.conta?.selecionados?.valor?:null;
tipoAplicacao = parametros.tipoAplicacao?.selecionados?.valor?:null;
detalharContas = parametros.detalharContas?.selecionado?.valor?:null;
tipoRecurso = parametros.tipoRecurso?.selecionado?.valor?:"TODOS";
categoriaRecurso= parametros.categoriaRecurso?.selecionado?.valor?:null;
p_nivel = (parametros.p_nivelRecurso.valor?:null != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null
p_conteudo_nivel = parametros?.p_conteudoNivel?.selecionados?.valor?:[]
recurso = parametros.recurso?.selecionados?.valor?:null;
agrupar_recurso = parametros.agrupar_recurso.selecionado?.valor?:null;
p_marcador = parametros.p_marcador?.selecionados?.valor?:null;
p_loteMarcador = parametros.p_loteMarcador?.selecionados?.valor?:null;
exibirMovimento = parametros.somenteMovimento.valor?:null;
p_organograma = parametros.p_organograma?.selecionados?.valor?:nulo;
p_nivelOrganograma = (parametros.p_nivelOrganograma.selecionado?.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.selecionado.valor) : null;
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[];
p_contasSemMov = parametros.p_contasSemMov?.selecionado?.valor?:"N";
p_contasInativas = parametros.p_contasInativas?.selecionado?.valor?:"N";
codigoAssinatura = parametros.assinatura.valor?:null;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null

ehCadastro = true;
if(entidade == 0){
  ehCadastro = false;
}

// VALIDACAO DOS PARAMETROS INFORMADOS PELO USUÁRIO
if(p_conteudo_nivel.size() > 0 && p_nivel == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, é necessário selecionar um nível!")
}
if(recurso != null && p_conteudo_nivel.size() > 0){
  suspender("\n[ERRO] - Não podemos aplicar o filtro por recurso e por conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_conteudo_organograma.size() > 0 && p_nivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(p_organograma != null && p_conteudo_organograma.size() > 0){
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}

verificaOrganograma = p_organograma != null || p_conteudo_organograma.size() > 0 || (p_agrupar != null && (p_agrupar.contains('ORG_1') || p_agrupar.contains('ORG_2') || p_agrupar.contains('ORG_3') || p_agrupar.contains('ORG_4')))

if(p_nivelOrganograma != null || (p_agrupar != null && (p_agrupar.contains('ORG_3') || p_agrupar.contains('ORG_4')))){
  nivel = p_nivelOrganograma ? p_nivelOrganograma : (p_agrupar.contains('ORG_3') ? 3 : 4)
  a = Dados.contabilidade.v1.niveisOrganogramas.busca(criterio: "nivel = $nivel and configuracao.ano = ${Datas.ano(p_data_fim)}",campos: "nivel", primeiro: true).nivel?:0
  if(a != 3 && (p_nivelOrganograma == 3 || (p_agrupar != null && p_agrupar.contains('ORG_3')))){
    suspender("\n[ERRO] - Não existe organograma nível 3");
  }else if(a != 4 && (p_nivelOrganograma == 4 || (p_agrupar != null && p_agrupar.contains('ORG_4')))){
    suspender("\n[ERRO] - Não existe organograma nível 4");
  }
}

// ACHANDO O ID DA CONFIGURAÇÃO DO RECURSO
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_data_fim.format("yyyy"));
idRecurso = configuracoesOrcamentarias.find{ item -> item.configuracao == "RECURSO"};
idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};

mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);
mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);

// Data inicial e data final formatada (string)
data_inicial = p_data.format("yyyy-MM-dd");
data_final = p_data_fim.format("yyyy-MM-dd");

// Data inicial e data final formatada (string) para formar período de emissão do relatório
periodoEmissao = "Período: ${p_data.format("dd/MM/yyyy")} até ${p_data_fim.format("dd/MM/yyyy")}"

if(recurso) { recurso = recurso.join(",") }
if(entidade) { entidade = entidade.replace("[","").replace("]",""); };
if(conta) { conta = conta.join(",") };
if(p_agrupar) { p_agrupar = p_agrupar.split(",") };
if(p_organograma){ p_organograma = p_organograma.sort{it} }

def filtroList = [];
def idConfigRecurso = idRecurso?.id?:null;
def niveisRecurso = []
if(p_conteudo_nivel.size() > 0){
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso valida!")
  }
  niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigRecurso"
  ).collect{it}.sort{it.nivel}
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

def filtroListOrg = [];
def listaOrganogramas = [];
def idConfigOrganograma = idOrganograma?.id?:null;
def niveisOrganogramas = [:];

for(niv in Dados.contabilidade.v1.niveisOrganogramas.busca(campos: "nivel, descricao, digitos",criterio : "configuracao.id = $idConfigOrganograma",ordenacao: "nivel asc")){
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

/************** ASSINATURAS*******************/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = []
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

mapRecursos = [:];
mapRecursosSF = [:];
mapaSaldoContas = [:];
mapContasBancarias = [:];
mapOrganogramas = [:];
mapVigencias = [:];

// @CON-98757: Criada lógica para efetuar a busca das tabelas externas armazenando em memória, com o objetivo de melhorar a performance da saldosDisponibilidadeRecursos
def mapContasBancarias = utilitarioCadastral.getContasBancarias(entidade,conta); //já faz o filtro pelas contas bancárias
def mapRecursos = utilitarioCadastral.getRecursos();
def mapRecursosSF = utilitarioCadastral.getRecursosSF();


// @TES-21251 (performance): chave de conta sempre como String, para evitar falhas de lookup em mapas
// quando o id vem como Long em uma fonte e Integer em outra.
def chaveConta = { id -> "" + id }
def anoRelatorio = Datas.ano(p_data_fim)

// @TES-21251 (performance): contas inativas são descartadas ANTES das consultas, em vez de depois de
// processar todos os saldos. Com "Demonstrar contas inativas = Sim" a consulta de vigências nem é feita.
def contasConsulta = mapContasBancarias.keySet().collect{ it }
if(p_contasInativas == "N" && contasConsulta.size() > 0){
  getVigencias();
  contasConsulta = contasConsulta.findAll{ contaIdV ->
    def dataFinalV = mapVigencias[[conta: contaIdV]]?.dataFinal
    dataFinalV == null || dataFinalV >= p_data
  }
}

// SALDO DISPONIBILIDADE DE RECURSOS
fonteSaldosDispRecursos = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;
camposSaldosDispRecursos = "saldoAnterior, saldoEntrada, saldoSaida, saldoAtual, tipoConta, enquadramento, contaBancariaEntidade.id, "
camposSaldosDispRecursos += "entidade(id,nome), tipoAplicacaoExercicio(id, tipoAplicacao(id,descricao)), recurso(id,numero,descricao,superavitFinanceiro, configuracao(id,descricao)),";
camposSaldosDispRecursos += "organograma(organogramaPai(descricao, numero, nivel, id),descricao, numero, nivel, id)"

parametroData = [ dataInicial: data_inicial,
                  dataFinal: data_final ];

filtroSaldosDispRecursos = "entidade.id = $entidade and enquadramento in ('DISPONIVEL')";

if(tipoRecurso == "ORDINARIO"){
  filtroSaldosDispRecursos += " and recurso.tipo = 'ORDINARIO'";
}else if(tipoRecurso == "VINCULADO"){
  filtroSaldosDispRecursos += " and recurso.tipo = 'VINCULADO'";
}

if(categoriaRecurso == "PRINCIPAL") {
  filtroSaldosDispRecursos += " and recurso.superavitFinanceiro = false";
}else if(categoriaRecurso == "SUPERAVIT") {
  filtroSaldosDispRecursos += " and recurso.superavitFinanceiro = true";
}

if(recurso) {
  filtroSaldosDispRecursos += " and (recurso.id in ($recurso))";
}

if(p_loteMarcador){
  filtroSaldosDispRecursos += " and (recurso.marcador.lote in ('${p_loteMarcador.join("','")}'))";
}

if(p_marcador){
  filtroSaldosDispRecursos += " and (recurso.marcador.descricao in ('${p_marcador.join("','")}'))";
}

if(tipoAplicacao) {
  listTipoAplicacao = [];

  dadosTiposAplicacaoExercicios = Dados.contabilidade.v1.tiposAplicacaoExercicios.busca(criterio: "id in (${tipoAplicacao.join(",")}) and entidade.id = $entidade",campos: "tipoAplicacao(id)")

  for(tipo in dadosTiposAplicacaoExercicios) {
    listTipoAplicacao << tipo.tipoAplicacao.id;
  }

  filtroSaldosDispRecursos += " and tipoAplicacaoExercicio.tipoAplicacao.id in (${listTipoAplicacao.join(",")})";
}

if(p_conteudo_nivel.size() > 0) {
  filtroSaldosDispRecursos += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')} or ${filtroList.collect{"recurso.recursoPrincipal.${it}"}.join(' or ')})"
}

// @TES-21251 (performance): os saldos são buscados ANTES do organograma. Assim as consultas de organograma
// (principalmente o fallback, que é feito conta a conta) rodam só para as contas que de fato têm saldo no
// período, e não para todas as contas da entidade.
def linhasSaldo = []
def contasComSaldo = [:]       // chaveConta -> true (conta retornou alguma linha)
def contasComMovimento = [:]   // chaveConta -> true (conta tem algum valor diferente de zero)

for(pag in contasConsulta.collate(100)){

  filtroSaldosDispRecursosContas = filtroSaldosDispRecursos.concat(" and contaBancariaEntidade.id in (${pag.join(",")})");

  dadosSaldosDispRecursos = fonteSaldosDispRecursos.busca(campos: camposSaldosDispRecursos,
                                                          criterio: filtroSaldosDispRecursosContas,
                                                          parametros: parametroData);

  for(itemSDR in dadosSaldosDispRecursos) {
    def kc = chaveConta(itemSDR.contaBancariaEntidade.id)
    linhasSaldo << itemSDR
    contasComSaldo[kc] = true
    if(itemSDR.saldoAnterior != 0 || itemSDR.saldoEntrada != 0 || itemSDR.saldoSaida != 0 || itemSDR.saldoAtual != 0){
      contasComMovimento[kc] = true
    }
  }
}

// Contas que realmente podem aparecer no relatório: se não demonstra contas sem movimentação,
// conta com todos os valores zerados seria descartada no final de qualquer forma.
def contaRelevante = { kc -> p_contasSemMov == "N" ? contasComMovimento[kc] == true : contasComSaldo[kc] == true }
def contasOrg = contasConsulta.findAll{ contaRelevante(chaveConta(it)) }

// ORGANOGRAMAS DAS CONTAS BANCÁRIAS
def orgPorConta = [:]  // chaveConta -> [n1: [], n2: [], n3: [], n4: []]

if(verificaOrganograma && contasOrg.size() > 0){

  // @TES-21251: Critério do filtro de organograma (parâmetros "Organograma" e "Conteúdo Nível do Organograma")
  // montado uma única vez e aplicado tanto na consulta principal (contaBancariaEntidadeExercicioOrganograma)
  // quanto no fallback (ContaBancariaExercicioOrganograma). Antes o fallback não aplicava o filtro, então as
  // contas descartadas pela consulta principal recebiam organograma pelo fallback e voltavam ao relatório,
  // exibindo organogramas diferentes do informado.
  def criterioFiltroOrg = ""

  if(p_conteudo_organograma.size() > 0) {
    criterioFiltroOrg += " and (${filtroListOrg.collect{"organograma.${it}"}.join(' or ')})"
  }

  if(p_organograma) {
    def likesOrg = []
    //percorre a fonte de organogramas para identificar o numero formatado
    for(configOrganograma in Dados.contabilidade.v1.organogramas.busca(campos: "numero, numeroFormatadoReduzido",
                                                                       criterio: "configuracao.id = ${idOrganograma.id} and numero in (${p_organograma.collect{"'$it'"}.join(',')})",
                                                                       ordenacao: "numero asc")){
      def o = Caracteres.substituir(configOrganograma.numeroFormatadoReduzido, ".", "")
      likesOrg << "organograma.numero like '$o%'"
    }
    // Se nenhum organograma informado existir na configuração do exercício, nenhuma conta deve ser retornada
    criterioFiltroOrg += likesOrg.size() > 0 ? " and (${likesOrg.join(' or ')})" : " and organograma.id = 0"
  }

  // Monta as descrições N1..N4 a partir do organograma retornado (usado na consulta principal e no fallback)
  def montarNiveisOrg = { org ->
    def n = [n1: "", n2: "", n3: "", n4: ""]
    def fmt = { o -> utilitarios.formatarCampo(mascaraOrganograma, o.numero) + " " + o.descricao }
    // @CON-140950: tratamento para vínculo direto no nível 1 (sem unidade de nível 2/3/4 informada).
    if(org.nivel == 1){
      n.n1 = fmt(org)
    }else if(org.nivel == 2){
      n.n2 = fmt(org); n.n1 = fmt(org.organogramaPai)
    }else if(org.nivel == 3){
      n.n3 = fmt(org); n.n2 = fmt(org.organogramaPai); n.n1 = fmt(org.organogramaPai.organogramaPai)
    }else if(org.nivel == 4){
      n.n4 = fmt(org); n.n3 = fmt(org.organogramaPai); n.n2 = fmt(org.organogramaPai.organogramaPai); n.n1 = fmt(org.organogramaPai.organogramaPai.organogramaPai)
    }
    return n
  }

  def camposOrg = "organograma(id, numero, nivel, descricao, organogramaPai(id, numero, nivel, descricao, organogramaPai(id, numero, nivel, descricao, organogramaPai(id, numero, nivel, descricao))))"

  for(pag in contasOrg.collate(50)){

    dadosContaBancariaEntidadeExercicioOrganograma = Dados.contabilidade.v1.contaBancariaEntidadeExercicioOrganograma.busca(
      campos: "contaBancariaExercicio(contaBancariaEntidade(id), exercicio(ano)), " + camposOrg,
      criterio: "contaBancariaExercicio.contaBancariaEntidade.id in (${pag.join(",")})" + criterioFiltroOrg
    )

    for(item in dadosContaBancariaEntidadeExercicioOrganograma) {
      def n = montarNiveisOrg(item.organograma)
      chave = [conta: chaveConta(item.contaBancariaExercicio.contaBancariaEntidade.id), organograma: item.organograma.numero];
      if(!mapOrganogramas[chave]){
        mapOrganogramas[chave] = [ organogramaN1: n.n1?.trim()?:"",
                                   organogramaN2: n.n2?.trim()?:"",
                                   organogramaN3: n.n3?.trim()?:"",
                                   organogramaN4: n.n4?.trim()?:"",
                                   exercicioAno: item.contaBancariaExercicio.exercicio.ano ]
      }
    }
  }

  //? Fallback: contas sem organograma detalhado (nível 2/3/4) no ano do relatório buscam em ContaBancariaExercicioOrganograma
  //? Consulta individual pois o retorno desta entidade não expõe o contaBancariaEntidade.id
  // @CON-140950: só consideramos a conta "resolvida" quando já existir, para o ano do relatório, uma entrada
  // com nível 2, 3 ou 4 preenchido - uma entrada só de nível 1 não é suficiente.
  // @TES-21251 (performance): contas resolvidas identificadas em uma única passada pelo mapa
  // (antes era um laço contas x mapOrganogramas, quadrático).
  def contasResolvidas = [:]
  for(entryOrg in mapOrganogramas){
    def mesmoAno = ("${entryOrg.value.exercicioAno}" == "${anoRelatorio}")
    def temNivelDetalhado = (entryOrg.value.organogramaN2 != "" || entryOrg.value.organogramaN3 != "" || entryOrg.value.organogramaN4 != "")
    if(mesmoAno && temNivelDetalhado){
      contasResolvidas[entryOrg.key.conta] = true
    }
  }

  for(contaIdFb in contasOrg.findAll{ !contasResolvidas[chaveConta(it)] }){
    def dadosFallback = Dados.contabilidade.v1.ContaBancariaExercicioOrganograma.busca(
      criterio: "contaBancariaExercicio.contaBancariaEntidade.id = ${contaIdFb} and contaBancariaExercicio.exercicio.ano = ${anoRelatorio}" + criterioFiltroOrg,
      campos: camposOrg
    )
    for(itemFb in dadosFallback){
      def n = montarNiveisOrg(itemFb.organograma)
      def chaveFb = [conta: chaveConta(contaIdFb), organograma: itemFb.organograma.numero]
      if(!mapOrganogramas[chaveFb]){
        mapOrganogramas[chaveFb] = [ organogramaN1: n.n1?.trim()?:"", organogramaN2: n.n2?.trim()?:"",
                                     organogramaN3: n.n3?.trim()?:"", organogramaN4: n.n4?.trim()?:"",
                                     exercicioAno: anoRelatorio ]
      }
    }
  }

  // @TES-21251 (performance): organogramas indexados por conta UMA vez. Antes, para cada linha de saldo, o
  // script fazia mapOrganogramas.findAll (varredura completa do mapa) e recalculava o exercício mais recente.
  def entradasPorConta = [:]
  for(entryOrg in mapOrganogramas){
    def kc = entryOrg.key.conta
    if(!entradasPorConta[kc]){ entradasPorConta[kc] = [] }
    entradasPorConta[kc] << entryOrg
  }

  for(ec in entradasPorConta){
    def lista = ec.value
    //? Mantém apenas os organogramas do exercício mais recente <= ano do relatório para evitar concatenação de organogramas de anos diferentes na mesma conta
    def maxExercicioAno = lista.collect{it.value.exercicioAno}.findAll{it <= anoRelatorio}.max();
    if(maxExercicioAno != null){ lista = lista.findAll{ it.value.exercicioAno == maxExercicioAno } }

    def n1 = []; def n2 = []; def n3 = []; def n4 = []
    for(aux in lista.sort{it.key.organograma}){
      if(aux.value.organogramaN1 != ""){ n1 << aux.value.organogramaN1; }
      if(aux.value.organogramaN2 != ""){ n2 << aux.value.organogramaN2; }
      if(aux.value.organogramaN3 != ""){ n3 << aux.value.organogramaN3; }
      if(aux.value.organogramaN4 != ""){ n4 << aux.value.organogramaN4; }
    }
    orgPorConta[ec.key] = [n1: n1.unique(), n2: n2.unique(), n3: n3.unique(), n4: n4.unique()]
  }
}

// AGRUPAMENTO DOS SALDOS
def filtraOrganograma = (p_organograma || p_conteudo_organograma.size() > 0)
def quebraOrg1Exec = (p_agrupar != null && p_agrupar.contains('ORG_1_EXEC'))
def quebraOrg2Exec = (p_agrupar != null && p_agrupar.contains('ORG_2_EXEC'))
def cacheRecurso = [:]   // @TES-21251 (performance): formatação do recurso feita uma vez por recurso
tipoContaM = "";

for(itemSDR in linhasSaldo) {

  def kc = chaveConta(itemSDR.contaBancariaEntidade.id)
  if(!contaRelevante(kc)){ continue; }

  def orgConta = orgPorConta[kc]
  if(verificaOrganograma && filtraOrganograma && orgConta == null){ continue; }

  organogramaN1 = orgConta ? orgConta.n1 : [];
  organogramaN2 = orgConta ? orgConta.n2 : [];
  organogramaN3 = orgConta ? orgConta.n3 : [];
  organogramaN4 = orgConta ? orgConta.n4 : [];

  def kr = "" + itemSDR.recurso.id
  if(!cacheRecurso[kr]){
    def numFmt = utilitarios.formatarCampo(mascaraRecurso, mapRecursos[itemSDR.recurso.id]?.numero);
    def descRec = ((mapRecursos[itemSDR.recurso.id]?.superavitFinanceiro == true ? "(SF) - " : "" ) + mapRecursos[itemSDR.recurso.id]?.descricao);

    //* @CON-125062: Criada regra para agrupamento dos saldos de recurso de superavit financeiro
    if(agrupar_recurso == "S" && itemSDR.recurso.superavitFinanceiro) {
      numFmt = utilitarios.formatarCampo(mascaraRecurso, mapRecursosSF[itemSDR.recurso.id]?.numero?: numFmt);
      descRec = (mapRecursosSF[itemSDR.recurso.id]?.descricao?: descRec);
    }
    cacheRecurso[kr] = [numero: numFmt, descricao: descRec]
  }
  numeroFormatado = cacheRecurso[kr].numero;
  descricaoRecurso = cacheRecurso[kr].descricao;

  switch(itemSDR.tipoConta) {
    case "POUPANCA": tipoContaM = "3Aplicação"; break;
    case "SALARIO": tipoContaM = "2Salário"; break;
    case "CORRENTE": tipoContaM = "1Corrente"; break;
  }

  def contaBanc = mapContasBancarias[itemSDR.contaBancariaEntidade.id]

  chave = [
    banco: contaBanc.numeroBanco,
    bancoNome: contaBanc.nomeBanco,
    agencia: contaBanc.numeroAgencia,
    agenciaDigito: contaBanc.digitoAgencia,
    entidadeConta: itemSDR.entidade.nome,
    contaId: itemSDR.contaBancariaEntidade.id,
    conta: contaBanc.numeroConta,
    contaDigito: contaBanc.digitoConta,
    tipoContaMapa: tipoContaM,
    tipoAplicacaoId: detalharContas == "R" ? null : itemSDR.tipoAplicacaoExercicio.tipoAplicacao.id, //? Quando não detalha por tipo de aplicação, remove da chave para não fragmentar/duplicar o agrupamento por recurso
    tipoAplicacaoD: detalharContas == "R" ? null : itemSDR.tipoAplicacaoExercicio.tipoAplicacao.descricao, //? Quando não detalha por tipo de aplicação, remove da chave para não fragmentar/duplicar o agrupamento por recurso
    // recursoId: itemSDR.recurso.id, //? CON-126831: Removido id e descrição da regra para agrupamento do recurso
    recursoN: numeroFormatado,
    // recursoD: descricaoRecurso, //? CON-126831: Removido id e descrição da regra para agrupamento do recurso
    organogramaN1: organogramaN1,
    organogramaN2: organogramaN2,
    organogramaN3: organogramaN3,
    organogramaN4: organogramaN4,
    //? Organograma de execução só deve fragmentar o agrupamento quando o usuário pediu essa quebra (ORG_1_EXEC/ORG_2_EXEC em p_agrupar); caso contrário, o campo nem aparece no relatório e só causava duplicação dos valores
    organogramaN1Exec: quebraOrg1Exec ? (itemSDR.organograma.organogramaPai ? itemSDR.organograma.organogramaPai.numero : "") : null,
    organogramaN1ExecDesc: quebraOrg1Exec ? (itemSDR.organograma.organogramaPai ? itemSDR.organograma.organogramaPai.descricao : "") : null,
    organogramaN2Exec: quebraOrg2Exec ? (itemSDR.organograma.numero ?: "") : null,
    organogramaN2ExecDesc: quebraOrg2Exec ? (itemSDR.organograma.descricao ?: "") : null
  ];
  //println "${JSON.escrever(chave)}"
  // mapa de agrupamento de dados
  def atual = mapaSaldoContas[chave]
  if(atual) {
    atual.saldoAnterior = atual.saldoAnterior + itemSDR.saldoAnterior
    atual.entradas = atual.entradas + itemSDR.saldoEntrada
    atual.saidas = atual.saidas + itemSDR.saldoSaida
    atual.saldofim = atual.saldofim + itemSDR.saldoAtual
  }else{
    mapaSaldoContas[chave] = [
      banco: contaBanc.numeroBanco,
      bancoNome: contaBanc.nomeBanco,
      agencia: contaBanc.numeroAgencia,
      agenciaDigito: contaBanc.digitoAgencia,
      agenciaNome: contaBanc.nomeAgencia,
      entidadeConta: itemSDR.entidade.nome,
      contaId: itemSDR.contaBancariaEntidade.id,
      conta: contaBanc.numeroConta,
      contaDigito: contaBanc.digitoConta,
      contaDescricao: contaBanc.descricao,
      tipoContaMapa: tipoContaM,
      tipoAplicacaoId: itemSDR.tipoAplicacaoExercicio.tipoAplicacao.id,
      tipoAplicacaoD: itemSDR.tipoAplicacaoExercicio.tipoAplicacao.descricao,
      recursoId: itemSDR.recurso.id,
      recursoN: numeroFormatado,
      recursoD: descricaoRecurso,
      organogramaN1: organogramaN1,
      organogramaN2: organogramaN2,
      organogramaN3: organogramaN3,
      organogramaN4: organogramaN4,
      organogramaN1Exec: itemSDR.organograma.organogramaPai ? "${itemSDR.organograma.organogramaPai.numero} " : "Sem organograma informado (Nível 1)",
      organogramaN1ExecDesc: itemSDR.organograma.organogramaPai ? itemSDR.organograma.organogramaPai.descricao : "",
      organogramaN2Exec: itemSDR.organograma.numero ? "${itemSDR.organograma.numero} " : "Sem organograma informado (Nível 2)",
      organogramaN2ExecDesc: itemSDR.organograma.descricao ?: "",
      recursoTipo: mapRecursos[itemSDR.recurso.id]?.tipo.toLowerCase().capitalize(),
      recursoMarcador: mapRecursos[itemSDR.recurso.id]?.marcadores,
      recursoSF: mapRecursos[itemSDR.recurso.id]?.superavitFinanceiro,
      saldoAnterior: itemSDR.saldoAnterior,
      entradas: itemSDR.saldoEntrada,
      saidas: itemSDR.saldoSaida,
      saldofim: itemSDR.saldoAtual
    ]
  }

}


// TRATANDO DADOS DO MAP, CONFORME FILTROS DO USUÁRIO
// Descartando contas sem movimento no período
if(p_contasSemMov == "N") {
  for(map in mapaSaldoContas.findAll{ it.value.saldoAnterior == 0.00 && it.value.entradas == 0.00 && it.value.saidas == 0.00 && it.value.saldofim == 0.00 }) {
    mapaSaldoContas.remove(map.key)
  }
}

// Descartando movimentos com tipo de recurso diferente da seleção do usuário
if(tipoRecurso != "TODOS") {
  for(map in mapaSaldoContas.findAll{ it.value.recursoTipo.take(1) != tipoRecurso.take(1) }) {
    mapaSaldoContas.remove(map.key);
  }
}

// @TES-21251 (performance): o descarte de contas inativas passou a ser feito antes das consultas (contasConsulta).


// GERA O AGRUPAMENTO, CONFORME SELECAO DO USUÁRIO
def newListDatabase = [];

for(ln in mapaSaldoContas.values()) {
  linha = [];
  linha = setAgrupamentos(p_agrupar,ln);
  linha << ln;
  newListDatabase << linha
}


for(it in newListDatabase) {

  def linha = [ grupo1: it.grupo1,
                descGrupo1: it.descGrupo1,
                agrupador1: it.agrupador1,
                grupo2: it.grupo2,
                descGrupo2: it.descGrupo2,
                agrupador2: it.agrupador2,
                grupo3: it.grupo3,
                descGrupo3: it.descGrupo3,
                agrupador3: it.agrupador3,
                grupo4: it.grupo4,
                descGrupo4: it.descGrupo4,
                agrupador4: it.agrupador4,
                grupo5: it.grupo5,
                descGrupo5: it.descGrupo5,
                agrupador5: it.agrupador5,
                grupo6: it.grupo6,
                descGrupo6: it.descGrupo6,
                agrupador6: it.agrupador6,
                grupo7: it.grupo7,
                descGrupo7: it.descGrupo7,
                agrupador7: it.agrupador7,
                banco: it.banco,
                bancoNome: it.bancoNome,
                agencia: it.agencia,
                agenciaDigito: it.agenciaDigito,
                agenciaNome: it.agenciaNome,
                entidadeConta: it.entidadeConta,
                contaId: it.contaId,
                conta: it.conta,
                contaDigito: it.contaDigito,
                contaDescricao: it.contaDescricao,
                tipoConta: it.tipoContaMapa,
                tipoAplicacaoId: it.tipoAplicacaoId,
                tipoAplicacaoD: detalharContas != "R" ? (it.tipoAplicacaoD?"2" + it.tipoAplicacaoD:"1Corrente") : " ",
                recursoN: it.recursoN,
                recursoD: it.recursoD,
                recursoTipo: it.recursoTipo,
                recursoSF: (it.recursoSF == true ? "S" : "N"),
                valorEntr: Numeros.arredonda(it.entradas, 2),
                valorSaid: Numeros.arredonda(it.saidas, 2),
                saldoant: Numeros.arredonda(it.saldoAnterior, 2),
                saldofinal: Numeros.arredonda(it.saldofim, 2),
                periodoEmissao: periodoEmissao,
                detalharContas: it.detalharContas,
                listaAssinaturas: listaAssinaturas,
                siaficIdentificacao: siaficIdentificacao ]

  if(ehCadastro){
    utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
  }

  fonte.inserirLinha(linha);
}

retornar fonte;
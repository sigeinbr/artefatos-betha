p_exercicio = parametros.p_exercicio.valor
p_entidade = parametros.p_entidade.valor
p_dataInicial = parametros.p_dataInicial.valor
p_dataFinal = parametros.p_dataFinal.valor

//-----Esquema-----
esquema = [
  numeroProcesso  : Esquema.numero,
  dataProcesso	  : Esquema.caracter,
  descModalidade  : Esquema.caracter,
  idModalidade	  : Esquema.numero,
  objeto		  : Esquema.caracter,
  numeroLicitacao : Esquema.numero,
  dataJulgamento  : Esquema.caracter
]
fonteDinamica = Dados.dinamico.v2.novo(esquema);

//-----Variveis-----
mapaJulgamentos = [:]

//-----Fontes-----
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;

//-----Filtros-----
filtroProcessosAdministrativos = "parametroExercicio.exercicio = ${p_exercicio} and entidade.id = ${p_entidade}"
if(p_dataInicial){
  p_dataInicial = p_dataInicial.formatar("yyyy-MM-dd")
  filtroProcessosAdministrativos += " and dataProcesso >= ${p_dataInicial}"
}
if(p_dataFinal){
  p_dataFinal = p_dataFinal.formatar("yyyy-MM-dd")
  filtroProcessosAdministrativos += " and dataProcesso <= ${p_dataFinal}"
}
//-----Função para pegar a data de julgamento do processo-----
getDataJulgamento = { idProcesso ->
  dataAbertura = "-"
  tentar{
    dadosSessoesJulgamento = Dados.compras.v1
    .processosAdministrativos
    .sessoesJulgamento
    .busca(criterio: "processoAdministrativo.id = ${idProcesso}",
           campos: "dataHoraAbertura",
           primeiro: true).dataHoraAbertura?:""
    dataAbertura = dadosSessoesJulgamento
  }tratar{
    imprimir "Erro ao executar função 'getDataJulgamento'. Erro: $excecao"; 
  }
  	 retornar dataAbertura
}

//-----Campos processos-----
camposProcessos =  "formaContratacao(modalidade(id,descricao)), numeroProcesso,formaContratacao.numeroSequencial, dataProcesso, objeto"
dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos,campos:camposProcessos )
dadosProcessosAdministrativos.each{ processos ->
  chave = [
    idProcesso : processos.id
  ]
  mapaJulgamentos[chave] = [
    numeroProcesso	: processos.numeroProcesso,
    dataProcesso	: processos.dataProcesso,
    descModalidade  : processos.formaContratacao.modalidade.descricao,
    idModalidade    : processos.formaContratacao.modalidade.id,
    objeto			: processos.objeto,
    numeroLicitacao : processos.formaContratacao.numeroSequencial,
    dataJulgamento  : getDataJulgamento(processos.id)
  ]
}

mapaJulgamentos.each{k,v ->
  imprimir k
  imprimir v
  fonteDinamica.inserirLinha(
  numeroProcesso  : v.numeroProcesso,
  dataProcesso	  : v.dataProcesso.formatar("dd/MM/yyyy hh:mm:ss"),
  descModalidade  : v.descModalidade,
  idModalidade	  : v.idModalidade,
  objeto		  : v.objeto,
  numeroLicitacao : v.numeroLicitacao,
  dataJulgamento  : v.dataJulgamento.formatar("dd/MM/yyyy hh:mm:ss")
  )
}
retornar fonteDinamica
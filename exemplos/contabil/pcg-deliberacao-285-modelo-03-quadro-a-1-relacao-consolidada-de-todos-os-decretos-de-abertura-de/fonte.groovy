//Fonte Dinâmica - PCG (Deliberação 285) Modelo 03 - Quadro A.1 - Relação consolidada de todos os decretos de abertura de créditos adicionais suplementares), abertos com base em autorização na Lei Orçamentária Anual – LOA
util = importar("sigein_util_contabil");

esquema = [
  exercicio: Esquema.caracter,
  municipio: Esquema.caracter,
  decreto: Esquema.caracter,
  dataPublicacao: Esquema.data,
  jornalPublicacao: Esquema.data,
  superavit: Esquema.numero,
  convenios: Esquema.numero,
  outros: Esquema.numero,
  anulacoes: Esquema.numero,
  operacoesCredito: Esquema.numero,
  excecoesLoa: Esquema.caracter,
  responsavelElaboracaoNome: Esquema.caracter,
  responsavelElaboracaoMatricula: Esquema.caracter,
  responsavelElaboracaoCargo: Esquema.caracter,
  responsavelContabilNome: Esquema.caracter,
  responsavelContabilMatricula: Esquema.caracter,
  responsavelContabilCrc: Esquema.caracter,
  prefeitoNome: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema);

// Parametros
exercicio = parametros.exercicio.valor;
lei = parametros.lei.selecionado.valor;
responsavelElaboracao = parametros.responsavelElaboracao?.valor?:0;
responsavelContabil = parametros.responsavelContabil?.valor?:0;
prefeito = parametros.prefeito?.valor?:0;
imprimir "Parametros: exercicio = $exercicio, responsavelElaboracao = $responsavelElaboracao, responsavelContabil = $responsavelContabil, prefeito = $prefeito"

//Municipio
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
dadosEntidades = fonteEntidades.busca(campos: "municipio(nome)", primeiro:true)
municipio = dadosEntidades.municipio.nome;

//Assinaturas
responsavelElaboracaoNome = "";
responsavelElaboracaoMatricula = "";
responsavelElaboracaoCargo = "";
responsavelContabilNome = "";
responsavelContabilMatricula = "";
responsavelContabilCrc = "";
prefeitoNome = "";
se (responsavelElaboracao!=0){
  fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
  filtroResponsaveis = "id = $responsavelElaboracao"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, nome, camposAdicionais(padrao(matricula)), descricaoCargo")
  percorrer (dadosResponsaveis) { itemResponsaveis ->
    responsavelElaboracaoNome = itemResponsaveis.nome
    responsavelElaboracaoMatricula = itemResponsaveis.camposAdicionais?.padrao?.matricula?:""
    responsavelElaboracaoCargo = itemResponsaveis.descricaoCargo
  }
}
se (responsavelContabil!=0){
  fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
  filtroResponsaveis = "id = $responsavelContabil"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, nome, camposAdicionais(padrao(matricula)), registro")
  percorrer (dadosResponsaveis) { itemResponsaveis ->
    responsavelContabilNome = itemResponsaveis.nome
    responsavelContabilMatricula = itemResponsaveis.camposAdicionais?.padrao?.matricula?:""
    responsavelContabilCrc = itemResponsaveis.registro
  }
}
se (prefeito!=0){
  fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
  filtroResponsaveis = "id = $prefeito"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, nome")
  percorrer (dadosResponsaveis) { itemResponsaveis ->
    prefeitoNome = itemResponsaveis.nome
  }
}

dataInicial = Datas.data(exercicio,1,1)
dataFinal = Datas.data(exercicio,12,31)

mapa = util.getAlteracoesOrcamentarias(0, exercicio, dataInicial, dataFinal)
mapaDados = [:]

mapa.each{ mov ->
//imprimir mov
  se(mov.leiId == lei.toInteger() && mov.tipoMovimentacao == "DESTINO"){
    chave = [numero: mov.decretoNumero, decretoData: mov.dataSancao]
      se(!mapaDados[chave]){
        mapaDados[chave] = [
          decreto: ('000000' + mov.decretoNumero).direita(6) + "/" +Datas.ano(mov.dataSancao),
          dataPublicacao: mov.dataSancao,
          jornalPublicacao: mov.decretoData,
          superavit: 0,
          convenios: 0,
          outros: 0,
          anulacoes: 0,
          operacoesCredito: 0
        ]
      }
    mapaDados[chave].superavit += mov.enquadramento in (['SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR']) ? mov.valor : 0
    mapaDados[chave].convenios += (mov.enquadramento == 'EXCESSO_ARRECADACAO' && mov.descricaoOrigem.expressao(~/conv*/).encontrouPadrao()) ? mov.valor : 0
    mapaDados[chave].outros += (mov.enquadramento == 'EXCESSO_ARRECADACAO' && !mov.descricaoOrigem.expressao(~/conv*/).encontrouPadrao()) ? mov.valor : 0
    mapaDados[chave].outros += mov.enquadramento in(['RECURSOS_ORIUNDOS_CREDITO']) ? mov.valor : 0
    mapaDados[chave].anulacoes += mov.enquadramento in(['ANULACAO_DOTACAO','RESERVA_CONTINGENCIA']) ? mov.valor : 0
    mapaDados[chave].operacoesCredito += mov.enquadramento in(['OPERACAO_CREDITO']) ? mov.valor : 0
    
  }
}

mapaDados.each{k, v ->
  
  linha = [
    exercicio: exercicio,
    municipio: municipio,
    decreto: v.decreto,
    dataPublicacao: v.dataPublicacao,
    jornalPublicacao: v.jornalPublicacao,
    superavit: v.superavit,
    convenios: v.convenios,
    outros: v.outros,
    anulacoes: v.anulacoes,
    operacoesCredito: v.operacoesCredito,
    excecoesLoa: "***",
    responsavelElaboracaoNome: responsavelElaboracaoNome,
    responsavelElaboracaoMatricula: responsavelElaboracaoMatricula,
    responsavelElaboracaoCargo: responsavelElaboracaoCargo,
    responsavelContabilNome: responsavelContabilNome,
    responsavelContabilMatricula: responsavelContabilMatricula,
    responsavelContabilCrc: responsavelContabilCrc,
    prefeitoNome: prefeitoNome
  ]
  fonte.inserirLinha(linha);
  imprimir "Imprimindo o resultado da linha"
  imprimir linha
  
}

retornar fonte;
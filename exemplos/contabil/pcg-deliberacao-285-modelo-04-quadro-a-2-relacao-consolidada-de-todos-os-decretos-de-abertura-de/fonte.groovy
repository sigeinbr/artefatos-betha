//Fonte Dinâmica - PCG (Deliberação 285) Modelo 04 - Quadro A.2 - Relação consolidada de todos os decretos de abertura de créditos adicionais suplementares, especiais e extraordinários), abertos com base nas demais leis autorizativas
util = importar("sigein_util_contabil");

esquema = [
  exercicio: Esquema.caracter,
  municipio: Esquema.caracter,
  leiAutorizativa: Esquema.caracter,
  decreto: Esquema.caracter,
  dataPublicacaoDecreto: Esquema.data,
  jornalPublicacao: Esquema.data,
  superavit: Esquema.numero,
  convenios: Esquema.numero,
  outros: Esquema.numero,
  anulacoes: Esquema.numero,
  operacoesCredito: Esquema.numero,
  tipoCredito: Esquema.caracter,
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

dataInicial = Datas.data(exercicio,1 ,1 )
dataFinal = Datas.data(exercicio,12 ,31 )

mapa = util.getAlteracoesOrcamentarias(0, exercicio, dataInicial, dataFinal)
mapaDados = [:]

mapaTipoCredito = [:]
mapaTipoCredito['ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR'] = [tipo: 'S']
mapaTipoCredito['ABERTURA_CREDITO_ADICIONAL_ESPECIAL'] = [tipo: 'E']
mapaTipoCredito['ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO'] = [tipo: 'Ex']
mapaTipoCredito['REABERTURA_CREDITO_ADICIONAL_ESPECIAL'] = [tipo: 'E']
mapaTipoCredito['REABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO'] = [tipo: 'Ex']
mapaTipoCredito['REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_ESPECIAL'] = [tipo: 'E']
mapaTipoCredito['REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_EXTRAORDINARIO'] = [tipo: 'Ex']
mapaTipoCredito['REMANEJAMENTO_RECURSOS_ORCAMENTARIOS'] = [tipo: 'S']
mapaTipoCredito['TRANSPOSICAO_RECURSOS_ORCAMENTARIOS'] = [tipo: 'S']
mapaTipoCredito['TRANSFERENCIAS_RECURSOS_ORCAMENTARIOS'] = [tipo: 'S']
mapaTipoCredito['ALTERACAO_CLASSIFICATORIA'] = [tipo: 'S']

mapa.each{ mov ->
  
  se(mov.leiTipo != "ORCAMENTO" && mov.tipoMovimentacao == "DESTINO"){
    
    chave = [numero: mov.decretoNumero, decretoData: mov.dataSancao]
    imprimir 
      se(!mapaDados[chave]){
        
        mapaDados[chave] = [
          leiAutorizativa:  ('000000' + mov.leiNumero).direita(6) + "/" +Datas.ano(mov.leiData), 
          decreto: ('000000' + mov.decretoNumero).direita(6) + "/" +Datas.ano(mov.dataSancao),
          dataPublicacao: mov.dataSancao,
          jornalPublicacao: mov.decretoData,
          superavit: 0,
          convenios: 0,
          outros: 0,
          anulacoes: 0,
          operacoesCredito: 0,
          tipoCredito: mapaTipoCredito[mov.via].tipo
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
    leiAutorizativa: v.leiAutorizativa,
    decreto: v.decreto,
    dataPublicacaoDecreto: v.dataPublicacao,
    jornalPublicacao: v.jornalPublicacao,
    superavit: v.superavit,
    convenios: v.convenios,
    outros: v.outros,
    anulacoes: v.anulacoes,
    operacoesCredito: v.operacoesCredito,
    tipoCredito: 'Ex',
    responsavelElaboracaoNome: responsavelElaboracaoNome,
    responsavelElaboracaoMatricula: responsavelElaboracaoMatricula,
    responsavelElaboracaoCargo: responsavelElaboracaoCargo,
    responsavelContabilNome: responsavelContabilNome,
    responsavelContabilMatricula: responsavelContabilMatricula,
    responsavelContabilCrc: responsavelContabilCrc,
    prefeitoNome: prefeitoNome
  ]
  
  fonte.inserirLinha(linha);
  imprimir linha;
}

retornar fonte;
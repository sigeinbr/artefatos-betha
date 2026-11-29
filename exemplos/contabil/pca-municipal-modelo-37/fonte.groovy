/*PARA O SISTEMA CONTABIL É NECESSARIO FAZER O VALOR REPASSADO.*/

esquema = [
  unidadeGestora: Esquema.caracter,
  municipio: Esquema.caracter,
  anoExercicio: Esquema.caracter,
  nomeResponsavelElaboracao: Esquema.caracter,
  matriculaResponsavelElaboracao: Esquema.caracter,
  nomeResponsavelContabil: Esquema.caracter,
  matriculaResponsavelContabil: Esquema.caracter,
  crcContabil: Esquema.caracter,
  guardaParidade: Esquema.caracter,
  demonstrativoMensal: Esquema.lista(Esquema.objeto([
    mes: Esquema.numero,
    descricaoMes: Esquema.caracter,
    numeroSegurados: Esquema.numero,
    aliquotaSuplementarDevido: Esquema.numero,
    aliquotaSuplementarRepassado: Esquema.numero, //CONTABIL
    aportePeriodicoDevido: Esquema.numero,
    aportePeriodicoRepassado: Esquema.numero //CONTABIL
    
  ])),
  
  //ANTERIORES
  numeroSeguradosAnterior: Esquema.numero, //CONTABIL
  aliquotaSuplementarAnteriorRepassado: Esquema.numero, //CONTABIL
  aportePeriodicoAnteriorRepassado: Esquema.numero //CONTABIL
  
];

//FONTES
fonte = Dados.dinamico.v2.novo(esquema);
fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
fonteEntidade = Dados.pessoal.v2.entidade;
fonteEntidadesContabil = Dados.contabilidade.v1.entidades;
fonteManutencaoEstabelecimento = Dados.folha.v1.manutencaoEstabelecimento;
fonteRemuneracoes = Dados.folha.v1.remuneracoes;

//PARAMETROS
exercicio = parametros.exercicio.valor
entidadeId = parametros.entidade.selecionado.valor.toLong()
idResponsavelElaboracao = parametros.responsavelElaboracao?.selecionado?.valor?:0
idResponsavelContabil = parametros.responsavelContabil?.selecionado?.valor?:0
guardaParidade = parametros.guardaParidade.selecionado.valor.toBoolean()

if(guardaParidade){
  guardaParidade = "Declaro que os valores acima descritos guardam paridade com o constante nos registros contábeis."
}else{
  guardaParidade = "Não guardam paridade com o constante nos registros contábeis, conforme apontado em Notas Explicativas." 
}

competenciaInicial = Datas.data(exercicio,1,1).formatar("yyyy-MM")
competenciaFinal = Datas.data(exercicio,12,1).formatar("yyyy-MM")

//RESPONSAVEL ELABORACAO

responsavelElaboracao = fonteResponsaveis.busca(criterio: "id = $idResponsavelElaboracao",campos: "id, nome, registro, camposAdicionais.padrao.matricula", primeiro:true)

//RESPONSAVEL CONTABIL
responsavelContabil = fonteResponsaveis.busca(criterio: "id = $idResponsavelContabil",campos: "id, nome, registro, camposAdicionais.padrao.matricula", primeiro:true)

//CRIACAO DA LISTAGEM MES A MES (folha e contabil)
mapaDadosMensal = [:]
percorrer(1..13){
  se(item != 13){
    descricaoMes = Datas.data(exercicio, item, 1).nomeMes
  }senao{
    descricaoMes = "13° Salário"
  }
  mapaDadosMensal[[mes: item.toLong()]] =[
    mes: item,
    descricaoMes: descricaoMes,
    numeroSegurados: 0,
    aliquotaSuplementarDevido: 0,
    aliquotaSuplementarRepassado: 0,
    aportePeriodicoDevido: 0,
    aportePeriodicoRepassado: 0
  ]
}
imprimir mapaDadosMensal


//VALIDACAO ENTIDADE
municipio = ""
dadosEntidade = fonteEntidade.buscaEntidade(campos: "id, entityId, nome, cnpj, endereco.bairro.municipio.nome")
percorrer (dadosEntidade) { e ->
  imprimir "Dados Entidade folha: $e"
  imprimir "Id entidade selecionada: $entidadeId"
  se(e.entityId != entidadeId){
    suspender "A entidade selecionada não é igual a entidade da folha."
  }
  municipio = e.endereco?.bairro?.municipio?.nome?:""
}

//DADO ADICIONAL ENTIDADE
unidadeGestora = fonteEntidadesContabil.busca(criterio: "id = $entidadeId",campos: "id, camposAdicionais(padrao(unidade_tce))", primeiro:true)?.camposAdicionais?.padrao?.unidade_tce?:""

//Aliquota RPPS

dadosManutencaoEstabelecimento = fonteManutencaoEstabelecimento.busca(campos: "encargosFundoPrevidencias(taxaAdministrativaContribuicaoEntidade, fundoContribuicaoEntidade, tipoPrevidencia, indiceAporteContribuicaoEntidade), inicioVigencia, tetoSalarial",ordenacao: "inicioVigencia desc")

//REMUNERACOES

filtroRemuneracoes = "competencia >= '$competenciaInicial' and competencia <= '$competenciaFinal'"
dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: filtroRemuneracoes,campos: "id, tipoProcessamento, subTipoProcessamento, competencia, totalBruto, totalDesconto, valorLiquido, eventos(id, tipo, classificacaoEvento, valorReferencia, valorCalculado, codigoEvento, descricaoEvento), matricula(tipo, funcionario(previdenciaFundoPrevidencia, previdenciaFundoAssistencia, previdenciaEstadual, previdenciaFundoFinanceiro), conselheiroTutelar(previdenciaFundoPrevidencia), aposentado(previdenciaFundoPrevidencia), pensionista(previdenciaFundoPrevidencia)), matricula.codigoMatricula.numero")

imprimir "total registro: " + dadosRemuneracoes.size()
dadosRemuneracoes = dadosRemuneracoes.findAll{s -> s.matricula.funcionario?.previdenciaFundoPrevidencia?:false == true ||
  s.matricula.conselheiroTutelar?.previdenciaFundoPrevidencia?:false == true ||
    s.matricula.aposentado?.previdenciaFundoPrevidencia?:false == true || 
      s.matricula.pensionista?.previdenciaFundoPrevidencia?:false == true
}

imprimir "total registro após filtro: " + dadosRemuneracoes.size()
dadosSegurados = dadosRemuneracoes.groupBy{[competencia: it.competencia, tipoProcessamento: it.tipoProcessamento, subTipoProcessamento: it.subTipoProcessamento, matricula: it.matricula.codigoMatricula.numero]}
imprimir "dados segurados group by: $dadosSegurados"
percorrer (dadosRemuneracoes) { r ->
  numeroSegurados = 0
  //Aliquota de RPPS
  aliquota = 0
  estabelecimento = dadosManutencaoEstabelecimento.find{s -> s.inicioVigencia <= r.competencia}
  percorrer(estabelecimento.encargosFundoPrevidencias){ manutencao ->
    se(manutencao.tipoPrevidencia == "PREVIDENCIA_PROPRIA"){
      se(manutencao.indiceAporteContribuicaoEntidade?:0 > 0){
        aliquota = (manutencao.indiceAporteContribuicaoEntidade?:0);
      }senao{
        imprimir "Indice de aporte está zerado. Para ajustar ir em 'Configurando > Cálculo > Manutenção de estabelecimento' na competência de calculo que precisa, ir aba RPPS e editar o índice de aporte."
        imprimir "competencia: $r.competencia"
      }
    }
  }
  
  se(aliquota == 0){
    continuar()
  }
  
  mes = Numeros.numero(r.competencia.toString().direita(2))
  
  chave = [mes: mes.toLong()]
  se(r.tipoProcessamento == "DECIMO_TERCEIRO_SALARIO"){
    chave = [mes: "13".toLong()]
    numeroSegurados = dadosSegurados.findAll{it.key.tipoProcessamento == "DECIMO_TERCEIRO_SALARIO" && it.key.subTipoProcessamento == "INTEGRAL"}.size()
  }senao{
    numeroSegurados = dadosSegurados.findAll{it.key.competencia == r.competencia && it.key.tipoProcessamento == "MENSAL" && it.key.subTipoProcessamento == "INTEGRAL"}.size()
  }
  //imprimir "Competencia: $r.competencia, mes: $mes: aliquota: $aliquota; chave: $chave"
  
  
  //BASES
  dadosBases = fonteRemuneracoes.buscaComposicoesBasesFolha(criterio: "base.classificacao in ('FUNDO_PREVIDENCIA', 'FUNDO_PREVIDENCIA_FERIAS', 'FUNDO_PREVIDENCIA_13_SALARIO')",campos: "codigoEvento, classificacaoBaseCalculo, descricaoEvento, valor",parametros:["idFolha":r.id])  
    
  //EVENTOS
  eventos = r.eventos.findAll{s -> s.classificacaoEvento in ['FUNDPREV13SAL','FUNDPREV']}
  
  //Adiciona os dados principais caso tenha evento e base na composicao
  se(dadosBases.size() > 0 && eventos.size() > 0){
    //mapaDadosMensal[chave].numeroSegurados = mapaDadosMensal[chave].numeroSegurados+1;
    mapaDadosMensal[chave].numeroSegurados = numeroSegurados;
  }
  
  percorrer(eventos){ e ->
    valorCalculado = Numeros.arredonda((aliquota/100) * e.valorCalculado,2)
    
    //por tipo
    se(e.classificacaoEvento == "FUNDPREV"){
      //mensal
      mapaDadosMensal[chave].aliquotaSuplementarDevido += valorCalculado
      
    }
    se(e.classificacaoEvento == "FUNDPREV13SAL"){
      //decimo terceiro
      mapaDadosMensal[chave].aliquotaSuplementarDevido += valorCalculado
    }
  }
}

//INSERIR DADOS NA FONTE COM OS VALORES DE TOTAL

demonstrativoMensal = []
mapaDadosMensal.each{ k, v ->
  demonstrativoMensal << v
}

registro = [
  unidadeGestora: unidadeGestora,
  municipio: municipio,
  anoExercicio: exercicio.toString(),
  matriculaResponsavelElaboracao: responsavelElaboracao?.camposAdicionais?.padrao?.matricula?:"",
  nomeResponsavelElaboracao: responsavelElaboracao?.nome?:"",
  nomeResponsavelContabil:responsavelContabil?.nome?:"",
  matriculaResponsavelContabil: responsavelContabil?.camposAdicionais?.padrao?.matricula?:"",
  crcContabil: responsavelContabil?.registro?:"",
  guardaParidade: guardaParidade,
  demonstrativoMensal: demonstrativoMensal,
  aliquotaSuplementarAnteriorRepassado: 0,
  aportePeriodicoAnteriorRepassado: 0,
  numeroSeguradosAnterior: 0
]

imprimir "Registro: $registro"
fonte.inserirLinha(registro)

retornar fonte


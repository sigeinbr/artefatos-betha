funcoesSIGFIS = importar("util_sigfis_funcoes_2026")
tabelasSIGFIS = importar("util_sigfis_tabelas_2026")

getRemessaLiquidacaoDeEmpenho = { exercicio, entidade, mes, codigoUnidadeGestora ->
  // fontes
  remessaLiquidacaoEmpenhoNotaFiscal = getRemessaLiquidacaoEmpenhoNotaFiscal(exercicio, entidade, mes, codigoUnidadeGestora)
  equivalenciaConsignacoes = funcoesSIGFIS.getEquivalenciaConsignacoes(exercicio, entidade)
  fonteLiqEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos
  fonteRetLiquidacoes = Dados.contabilidade.v1.retencoes.liquidacoes
  fonteListaNatDespesaTCE = tabelasSIGFIS.getListaNatDespesaTCE()
  
  // mapas
  mapaRetorno = [:]
  mapaRetLiquidacoes = [:]
  
  // montagem
  dataInicial = Datas.data(exercicio, mes, 1)
  dataFinal = (dataInicial+1.mes-1.dia).formatar("yyyy-MM-dd")
  dataInicial = dataInicial.formatar("yyyy-MM-dd")
  
  // buscando retenções nas liquidações
  camposRetLiquidacoes = "liquidacao(id), retencaoVinculo(retencaoExercicio(retencao(descricao, tipo)), valor, credor(nome, tipo, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))))"
  criterioRetLiquidacoes = "liquidacao.exercicio.ano = $exercicio and liquidacao.entidade.id = $entidade and liquidacao.data >= $dataInicial and liquidacao.data <= $dataFinal and liquidacao.empenho.exercicio.ano = $exercicio"
  dadosRetLiquidacoes = fonteRetLiquidacoes.busca(campos: camposRetLiquidacoes, criterio: criterioRetLiquidacoes)
  percorrer (dadosRetLiquidacoes) { v ->
    contaContabil = equivalenciaConsignacoes[[retencao:v.retencaoVinculo.retencaoExercicio.retencao.descricao]]?.mascara?:"";
    
    TipoConsignacaoRetencao = 8
    
    Retencao = [
      Valor: v.retencaoVinculo.valor,
      TipoConsignacaoRetencao: TipoConsignacaoRetencao,
      ContaContabil: contaContabil?.esquerda(9)?:"",
      CpfCnpjCredor: (v.retencaoVinculo.credor.tipo == 'JURIDICA' ? v.retencaoVinculo.credor.credorJuridica.pessoaJuridica.cnpj : v.retencaoVinculo.credor.credorFisica.pessoaFisica.cpf)?:"",
      NaturezaCredor: v.retencaoVinculo.credor.tipo == 'JURIDICA' ? 1 : 2,
      NomeCredor: v.retencaoVinculo?.credor?.nome?:"",
    ]
    
    registro = [
      ConsignacoesRetencoes: [Retencao]
    ]
    
    se (!mapaRetLiquidacoes[v.liquidacao.id]) {
      mapaRetLiquidacoes[v.liquidacao.id] = registro
    } senao {
      mapaRetLiquidacoes[v.liquidacao.id].ConsignacoesRetencoes << Retencao
    }
  }
  
  // buscando liquidações
  camposLiqEmpenhos = "id, numeroCadastro(numero), data, valor, empenho(identificador, despesa(organograma(numero), entidade.camposAdicionais.padrao.responsavel_cpf)"
  camposLiqEmpenhos += ", numeroCadastro(numero), natureza(camposAdicionais(padrao(natureza_tce)), numero)), camposAdicionais(padrao(cpfResponsavel1, cpfResponsavel2, cpfResponsavel3))"
  criterioLiqEmpenhos = "exercicio.ano = $exercicio and entidade.id = $entidade and data >= $dataInicial and data <= $dataFinal and empenho.exercicio.ano = $exercicio and numeroCadastro.numero > 0"
  dadosLiqEmpenhos = fonteLiqEmpenhos.busca(campos: camposLiqEmpenhos, criterio: criterioLiqEmpenhos)
  percorrer (dadosLiqEmpenhos) { v ->
    
    TipoDocumento = 3
    switch(v.empenho.identificador) {
      case "ADIANTAMENTO": TipoDocumento = 5; break;
      case "DIARIA": TipoDocumento = 4; break;
      case "FOLHA": TipoDocumento = 2; break;
    }
    
    se (remessaLiquidacaoEmpenhoNotaFiscal.containsKey(v.id)) {
      TipoDocumento = 1
    }

    //pegando CPFs dos responsáveis da liquidação
    listaCPFs = []
    cpfResponsavel1 = v.camposAdicionais?.padrao?.cpfResponsavel1?:""
    se (cpfResponsavel1 != "") {listaCPFs << cpfResponsavel1}
    cpfResponsavel2 = v.camposAdicionais?.padrao?.cpfResponsavel2?:""
    se (cpfResponsavel2 != "") {listaCPFs << cpfResponsavel2}
    cpfResponsavel3 = v.camposAdicionais?.padrao?.cpfResponsavel3?:""
    se (cpfResponsavel3 != "") {listaCPFs << cpfResponsavel3}

    //pegando CPFs dos ordenadores do organograma analítico caso não achou CPF do campo adicional da liquidação
    se(listaCPFs.size() == 0){
      fonteODO = Dados.contabilidade.v1.ordenadoresDespesas.organogramas.periodos;
      criterioODO = "organogramaOrdenador.organograma.numero = '$v.empenho.despesa.organograma.numero' and dataInicial <= ${v.data?.formatar('yyyy-MM-dd')}"
      dadosODO = fonteODO.busca(campos: "organogramaOrdenador.ordenador.cpf, dataFinal", criterio:criterioODO)
      dadosODO = dadosODO.findAll{it.dataFinal == Datas.data(1800,1,1) || it.dataFinal >= v.data}

      percorrer (dadosODO) { io ->
        listaCPFs << io.organogramaOrdenador.ordenador.cpf
      }
    }
    
    //pegando CPFs dos ordenadores do organograma sintético caso não achou CPF do ordenador do organograma analítico
    se(listaCPFs.size() == 0){
      fonteODO = Dados.contabilidade.v1.ordenadoresDespesas.organogramas.periodos;
      criterioODO = "organogramaOrdenador.organograma.numero = '${v.empenho.despesa.organograma.numero.take(2)}000' and dataInicial <= ${v.data?.formatar('yyyy-MM-dd')}"
      dadosODO = fonteODO.busca(campos: "organogramaOrdenador.ordenador.cpf, dataFinal", criterio:criterioODO)
      dadosODO = dadosODO.findAll{it.dataFinal == Datas.data(1800,1,1) || it.dataFinal >= v.data}

      percorrer (dadosODO) { io ->
        listaCPFs << io.organogramaOrdenador.ordenador.cpf
      }
    }
    
    //pegando CPF do campo adicional da entidade se ainda assim não achou CPF ainda
    se(listaCPFs.size() == 0){
      se(v.empenho.despesa.entidade?.camposAdicionais?.padrao?.responsavel_cpf?:false){
        listaCPFs << v.empenho.despesa.entidade.camposAdicionais.padrao.responsavel_cpf
      }
    }
    
    ResponsaveisLiquidacao = []
    se (listaCPFs[0]?:false) { ResponsaveisLiquidacao << [CPF: listaCPFs[0]]}
    se (listaCPFs[1]?:false) { ResponsaveisLiquidacao << [CPF: listaCPFs[1]]}
    se (listaCPFs[2]?:false) { ResponsaveisLiquidacao << [CPF: listaCPFs[2]]}
    
    NaturezaDespesa = (v.empenho.natureza.camposAdicionais.padrao.natureza_tce ?: v.empenho.natureza.numero).esquerda(8)
    
    SubElementos = []
    SubElementos << [
      Valor: v.valor,
      NaturezaDespesa: fonteListaNatDespesaTCE.contains(NaturezaDespesa) ? NaturezaDespesa : "",
      NaturezaDespesaOriginal: NaturezaDespesa // Para validação
    ]
    /* Comentado devido ao grande número de problemas no envio e permissão do manual do SIGFIS 2024 página 50
* ConsignacoesRetencoes = mapaRetLiquidacoes[v.id]?.ConsignacoesRetencoes?:[]
*/
    ConsignacoesRetencoes = []
    
    registro = [
      CodigoUnidadeGestora: codigoUnidadeGestora,
      Ano: exercicio,
      Competencia: exercicio+Caracteres.direita("00"+mes,2),
      NumeroLiquidacaoEmpenho: v.numeroCadastro.numero,
      DataLiquidacao: v.data?.formatar("yyyy-MM-dd")?:"",
      ValorBrutoLiquidacao: v.valor,
      NumeroEmpenho: v.empenho.numeroCadastro.numero,
      AnoEmpenho: exercicio,
      TipoDocumento: TipoDocumento,
      CodigoOrgao: v.empenho.despesa.organograma.numero.esquerda(2),
      CodigoUnidadeOrcamentaria: v.empenho.despesa.organograma.numero.subTexto(2,3),
      ResponsaveisLiquidacao: ResponsaveisLiquidacao,
      SubElementos: SubElementos,
      ConsignacoesRetencoes: ConsignacoesRetencoes
    ]
    
    chave = [
      NumeroLiquidacaoEmpenho: registro.NumeroLiquidacaoEmpenho
    ]
    
    se (!mapaRetorno[chave]){
      mapaRetorno[chave] = registro
    }
  }
  retornar mapaRetorno
}

getRemessaLiquidacaoEmpenhoFolhaPagamento = { exercicio, entidade, mes, codigoUnidadeGestora ->
  mapaRetorno = [:]
  dataInicial = Datas.data(exercicio, mes, 1)
  dataFinal = (dataInicial+1.mes-1.dia).formatar("yyyy-MM-dd")
  dataInicial = dataInicial.formatar("yyyy-MM-dd")
  fonteDados = Dados.contabilidade.v1.liquidacoesEmpenhos
  camposDados = "numeroCadastro.numero, data, valor, especificacao"
  camposDados += ", empenho.identificador, empenho.despesa.organograma.numero, empenho.numeroCadastro.numero"
  camposDados += ", camposAdicionais(padrao(mesFolha, anoFolha))"
  criterioDados = "exercicio.ano = $exercicio and entidade.id = $entidade and data >= $dataInicial and data <= $dataFinal and empenho.exercicio.ano = $exercicio"
  criterioDados += " and empenho.identificador = 'FOLHA'"
  dadosBusca = fonteDados.busca(campos: camposDados, criterio: criterioDados)
  percorrer (dadosBusca) { v ->
    if (v.numeroCadastro.numero){
      registro = [
        CodigoUnidadeGestora: codigoUnidadeGestora,
        NumeroEmpenho: v.empenho.numeroCadastro.numero,
        AnoEmpenho: exercicio,
        Competencia: exercicio+Caracteres.direita("00"+mes,2),
        NumeroLiquidacaoEmpenho: v.numeroCadastro.numero,
        CodigoTipoFolhaPagamento: 1, // TODO -> Abrir chamado na Betha para trazer a classificação do identificador: CI-96764
        NumeroFolhaPagamento: "01",
        AnoReferencia: v.camposAdicionais?.padrao?.anoFolha?: "",
        MesReferencia: v.camposAdicionais?.padrao?.mesFolha?: "",
        Valor: v.valor,
        Objeto: (v.especificacao?:"Sem objeto definido").esquerda(200),
        AnoLiquidacaoDeEmpenho: exercicio,
        CodigoOrgao: v.empenho.despesa.organograma.numero.esquerda(2),
        CodigoUnidadeOrcamentaria: v.empenho.despesa.organograma.numero.subTexto(2,3),
        CodigoUnidadeGestoraResponsavel: codigoUnidadeGestora
      ]
      
      chave = [
        NumeroLiquidacaoEmpenho: registro.NumeroLiquidacaoEmpenho
      ]
      
      se (!mapaRetorno[chave]){
        mapaRetorno[chave] = registro
      }
    }
  }
  retornar mapaRetorno
}

getRemessaLiquidacaoEmpenhoAdiantamento = { exercicio, entidade, mes, codigoUnidadeGestora ->
  // fontes
  fonteDados = Dados.contabilidade.v1.liquidacoesEmpenhos
  fontePrestContas = Dados.contabilidade.v1.prestacoesContasAdiantamentos
  
  // mapas
  mapaRetorno = [:]
  
  // motagem
  dataInicial = Datas.data(exercicio, mes, 1)
  dataFinal = (dataInicial+1.mes-1.dia).formatar("yyyy-MM-dd")
  dataInicial = dataInicial.formatar("yyyy-MM-dd")
  
  camposDados = "numeroCadastro(numero), camposAdicionais(padrao(cpfResponsavel1)), exercicio(ano), data, valor, especificacao"
  camposDados += ", empenho(id, exercicio(ano), numeroCadastro(numero), camposAdicionais(padrao(ano_processo_desp, processo_desp)), especificacao, despesa(organograma(numero), entidade.camposAdicionais.padrao.responsavel_cpf)"
  camposDados += ", credor(nome, credorFisica(pessoaFisica(cpf)), camposAdicionais(padrao(cpfServidor)), tipo))"
  criterioDados = "exercicio.ano = $exercicio and entidade.id = $entidade and data >= $dataInicial and data <= $dataFinal and empenho.exercicio.ano = $exercicio"
  criterioDados += " and empenho.identificador = 'ADIANTAMENTO'"
  dadosBusca = fonteDados.busca(campos: camposDados, criterio: criterioDados)
  percorrer (dadosBusca) { v ->
    camposPrestContas = "adiantamento(pagamento(data), dataPrestacaoAte)"
    criterioPrestContas = "adiantamento.pagamento.empenho.id = $v.empenho.id and adiantamento.pagamento.data >= $dataInicial and adiantamento.pagamento.data <= $dataFinal"
    dadosPrestContas = fontePrestContas.busca(campos: camposPrestContas, criterio: criterioPrestContas, primeiro: true)
    
    DataConcessao = dadosPrestContas.adiantamento?.pagamento?.data?.formatar("yyyy-MM-dd")?:""
    DataLimite = dadosPrestContas.adiantamento?.dataPrestacaoAte?.formatar("yyyy-MM-dd")?:""
    
    CpfServidor = v.empenho.credor.tipo == "JURIDICA" ? v.empenho.credor.camposAdicionais?.padrao?.cpfServidor?:"" : v.empenho.credor.credorFisica.pessoaFisica.cpf?:""
    
    //pegando CPF do responsável
    CPFResponsavel = v.camposAdicionais?.padrao?.cpfResponsavel1?:"";
    se(CPFResponsavel == ""){
      CPFResponsavel = funcoesSIGFIS.getCpfOrdenadorByOrganograma(v.empenho.despesa.organograma.numero, v.data)?:""
    }
    se(CPFResponsavel == ""){
      CPFResponsavel = v.empenho.despesa.entidade?.camposAdicionais?.padrao?.responsavel_cpf?:""
    }

    registro = [
      CodigoUnidadeGestora: codigoUnidadeGestora,
      NumeroEmpenho: v.empenho.numeroCadastro.numero,
      AnoEmpenho: v.empenho.exercicio.ano,
      NumeroLiquidacaoEmpenho: v.numeroCadastro.numero,
      Competencia: exercicio+Caracteres.direita("00"+mes,2),
      CpfResponsavel: CPFResponsavel,
      CpfServidor: CpfServidor,
      NomeServidor: v.empenho.credor.nome,
      NumeroProcessoAdministrativo: (v.empenho.camposAdicionais?.padrao?.processo_desp?:"") + "/" + (v.empenho.camposAdicionais?.padrao?.ano_processo_desp?:""),
      ValorConcedido: v.valor,
      DataConcessao: DataConcessao != "1800-01-01" ? DataConcessao : "",
      DataLimite: DataLimite != "1800-01-01" ? DataLimite : "",
      Finalidade: v.especificacao.esquerda(240),
      AnoLiquidacaoDeEmpenho: v.exercicio.ano,
      CodigoOrgao: v.empenho.despesa.organograma.numero.esquerda(2),
      CodigoUnidadeOrcamentaria: v.empenho.despesa.organograma.numero.subTexto(2,3)
    ]
    
    chave = [
      NumeroLiquidacaoEmpenho: registro.NumeroLiquidacaoEmpenho
    ]
    
    se (!mapaRetorno[chave]){
      mapaRetorno[chave] = registro
    }
  }
  retornar mapaRetorno
}

getRemessaLiquidacaoEmpenhoDiaria = { exercicio, entidade, mes, codigoUnidadeGestora ->
  // fontes
  fonteDados = Dados.contabilidade.v1.liquidacoesEmpenhos
  fonteDiarias = Dados.contabilidade.v1.diarias
  fonteDestinosDiarias = Dados.contabilidade.v1.destinosDiarias
  fonteMunicipios = Dados.contabilidade.v1.enderecos.municipios
  // montagem
  mapaRetorno = [:]
  dataInicial = Datas.data(exercicio, mes, 1)
  dataFinal = (dataInicial+1.mes-1.dia).formatar("yyyy-MM-dd")
  dataInicial = dataInicial.formatar("yyyy-MM-dd")
  camposDados = "numeroCadastro.numero, data, valor"
  camposDados += ", empenho.diaria.id, empenho.diaria.numeroCadastro.numero, empenho.diaria.exercicio.ano, empenho.identificador, empenho.despesa.organograma.numero, empenho.numeroCadastro.numero"
  criterioDados = "exercicio.ano = $exercicio and entidade.id = $entidade and data >= $dataInicial and data <= $dataFinal and empenho.exercicio.ano = $exercicio"
  criterioDados += " and empenho.identificador = 'DIARIA'"
  dadosBusca = fonteDados.busca(campos: camposDados, criterio: criterioDados)
  percorrer (dadosBusca) { v ->
    sequencialDiaria = 0
    
    camposDiarias = "id, camposAdicionais.padrao.matricula, finalidade"
    camposDiarias += ", credor.nome, credor.credorFisica.pessoaFisica.cpf"
    criterioDiarias = "id = $v.empenho.diaria.id"
    dadosDiarias = fonteDiarias.busca(campos: camposDiarias, criterio: criterioDiarias, primeiro: true)
    
    camposDadosDestinosDiarias = "diaria(id, exercicio.ano), dataPartida, dataRetorno, quantidade, valorTotal, diaria.numeroCadastro.numero"
    camposDadosDestinosDiarias += ", municipioDestino(id,nome,uf)"
    criterioDadosDestinosDiarias = "diaria.id = $dadosDiarias.id"
    fonteDestinosDiarias.busca(campos: camposDadosDestinosDiarias, criterio: criterioDadosDestinosDiarias).each{ dd ->
      sequencialDiaria += 1
      
      filtroMunicipios = "id = $dd.municipioDestino.id"
      dadosMunicipios = fonteMunicipios.busca(criterio: filtroMunicipios,campos: "estado(pais(nome))", primeiro: true)
      
      IndicadorDestino = dadosMunicipios.estado.pais.nome == "Brasil" ? 1 : 2
      
      registro = [
        CodigoUnidadeGestora: codigoUnidadeGestora,
        NumeroEmpenho: v.empenho.numeroCadastro.numero,
        AnoEmpenho: exercicio,
        NumeroLiquidacaoEmpenho: v.numeroCadastro.numero,
        AnoLiquidacaoDeEmpenho: exercicio,
        Competencia: exercicio+Caracteres.direita("00"+mes,2),
        CPFServidor: dadosDiarias.credor.credorFisica.pessoaFisica.cpf?:"",
        NumeroDiaria: "$v.empenho.diaria.numeroCadastro.numero/$v.empenho.diaria.exercicio.ano-$sequencialDiaria",
        Nome: dadosDiarias.credor.nome,
        Valor: dd.valorTotal,
        QuantidadeDiarias: dd.quantidade,
        DataSaida: dd.dataPartida.formatar("yyyy-MM-dd"),
        DataRetorno: dd.dataRetorno.formatar("yyyy-MM-dd"),
        IndicadorDestino: IndicadorDestino,
        EstadoDestino: IndicadorDestino == 1 ? dd.municipioDestino.uf : "",
        CidadeDestino: IndicadorDestino == 1 ? dd.municipioDestino.nome : "",
        PaisDestino: IndicadorDestino == 2 ? dadosMunicipios.estado.pais.nome : "",
        ObjetoDiaria: dadosDiarias.finalidade,
        CodigoOrgao: v.empenho.despesa.organograma.numero.esquerda(2),
        CodigoUnidadeOrcamentaria: v.empenho.despesa.organograma.numero.subTexto(2,3)
      ]
      
      chave = [
        NumeroDiaria: registro.NumeroDiaria
      ]
      
      se (!mapaRetorno[chave]){
        mapaRetorno[chave] = registro
      }
    }
  }
  retornar mapaRetorno
}

getRemessaLiquidacaoEmpenhoNotaFiscal = { exercicio, entidade, mes, codigoUnidadeGestora ->
  mapaRetorno = [:]
  dataInicial = Datas.data(exercicio, mes, 1)
  dataFinal = (dataInicial+1.mes-1.dia).formatar("yyyy-MM-dd")
  dataInicial = dataInicial.formatar("yyyy-MM-dd")
  fonteDados = Dados.contabilidade.v1.comprovantesLiquidacoes
  camposDados = "liquidacao(id, data, valor, numeroCadastro(numero), empenho(despesa(organograma(numero)), numeroCadastro(numero))"
  camposDados += ",  camposAdicionais(padrao(cpfResponsavel1, cpfResponsavel2, cpfResponsavel3))), comprovanteVinculo(comprovante(numero, serie, data, codigoValidacao, valor,camposAdicionais(padrao(dataAtestacao))))"
  criterioDados = "liquidacao.exercicio.ano = $exercicio and liquidacao.entidade.id = $entidade and liquidacao.data >= $dataInicial and liquidacao.data <= $dataFinal and liquidacao.empenho.exercicio.ano = $exercicio"
  criterioDados += " and comprovanteVinculo.comprovante.tipo.tipoPadrao = 'NOTA_FISCAL'"
  dadosBusca = fonteDados.busca(campos: camposDados, criterio: criterioDados)
  
  percorrer (dadosBusca) { v ->
    Atestadores = []
    cpfAtestador1 = v.liquidacao.camposAdicionais?.padrao?.cpfAtestador1?:""
    se (cpfAtestador1 != "") { Atestadores << [NomeAtestador:"Atestador", CPF: cpfAtestador1] }
    cpfAtestador2 = v.liquidacao.camposAdicionais?.padrao?.cpfAtestador2?:""
    se (cpfAtestador2 != "") { Atestadores << [NomeAtestador:"Atestador", CPF: cpfAtestador2] }
    cpfAtestador3 = v.liquidacao.camposAdicionais?.padrao?.cpfAtestador3?:""
    se (cpfAtestador3 != "") { Atestadores << [NomeAtestador:"Atestador", CPF: cpfAtestador3] }
    
    registro = [
      CodigoUnidadeGestora: codigoUnidadeGestora,
      NumeroEmpenho: v.liquidacao.empenho.numeroCadastro.numero,
      AnoEmpenho: exercicio,
      Competencia: exercicio+Caracteres.direita("00"+mes,2),
      NumeroLiquidacaoEmpenho: v.liquidacao.numeroCadastro.numero,
      AnoLiquidacaoEmpenho: exercicio,
      CodigoOrgao: v.liquidacao.empenho.despesa.organograma.numero.esquerda(2),
      CodigoUnidadeOrcamentaria: v.liquidacao.empenho.despesa.organograma.numero.subTexto(2,3),
      DANFE: false,
      ChaveDANFE: v.comprovanteVinculo.comprovante.codigoValidacao.replaceAll(/\D/,""),
      NumeroNF: v.comprovanteVinculo.comprovante.numero,
      Serie: v.comprovanteVinculo.comprovante.serie,
      Data: v.comprovanteVinculo.comprovante.data?.formatar("yyyy-MM-dd")?:"",
      DataAtestacao: (v.comprovanteVinculo?.comprovante?.camposAdicionais?.padrao?.dataAtestacao?:v.liquidacao.data).formatar("yyyy-MM-dd"), 
      Valor: v.liquidacao.valor,
      Atestadores: Atestadores
    ]
    
    chave = [
      liquidacaoId: v.liquidacao.id
    ]
    
    se (!mapaRetorno[chave]){
      mapaRetorno[chave] = registro
    }
  }
  retornar mapaRetorno
}

getRemessaLiquidacaoEmpenhoDocumentoDiverso = { exercicio, entidade, mes, codigoUnidadeGestora ->
  mapaRetorno = [:]
  dataInicial = Datas.data(exercicio, mes, 1)
  dataFinal = (dataInicial+1.mes-1.dia).formatar("yyyy-MM-dd")
  dataInicial = dataInicial.formatar("yyyy-MM-dd")
  fonteDados = Dados.contabilidade.v1.comprovantesLiquidacoes
  camposDados = "liquidacao.empenho.identificador, comprovanteVinculo.valor, liquidacao(data,numeroCadastro(numero), data, valor, empenho(despesa(organograma(numero)), numeroCadastro(numero)))"
  camposDados += ", comprovanteVinculo(comprovante(numero, data, valor, camposAdicionais(padrao(cpfAtestador2, cpfAtestador3, cpfAtestador1,dataAtestacao))"
  camposDados += ", credor(nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)), tipo), tipo(tipoPadrao)))"
  criterioDados = "liquidacao.exercicio.ano = $exercicio and liquidacao.entidade.id = $entidade and liquidacao.data >= $dataInicial and liquidacao.data <= $dataFinal and liquidacao.empenho.exercicio.ano = $exercicio"
  criterioDados += " and comprovanteVinculo.comprovante.tipo.tipoPadrao != 'NOTA_FISCAL'"
  dadosBusca = fonteDados.busca(campos: camposDados, criterio: criterioDados)
  
  percorrer (dadosBusca) { v ->
    se(!(v.liquidacao.empenho.identificador in ['FOLHA', 'DIARIA', 'ADIANTAMENTO'])){ 
      NaturezaEmitente = "3"
      se(v.comprovanteVinculo.comprovante.credor.tipo == 'JURIDICA'){
        NaturezaEmitente = "1"
      }
      se(v.comprovanteVinculo.comprovante.credor.tipo == 'FISICA'){
        NaturezaEmitente = "2"
      }
      /*se(v.liquidacao.empenho.identificador == 'FOLHA'){
        NaturezaEmitente = "4"
      }*/
      
      Atestadores = []
      cpfAtestador1 = v.comprovanteVinculo.comprovante.camposAdicionais?.padrao?.cpfAtestador1?: ""
      se (cpfAtestador1 != "") { Atestadores << [Nome:"Atestador", CPF: cpfAtestador1] }
      cpfAtestador2 = v.comprovanteVinculo.comprovante.camposAdicionais?.padrao?.cpfAtestador2?: ""
      se (cpfAtestador2 != "") { Atestadores << [Nome:"Atestador", CPF: cpfAtestador2] }
      cpfAtestador3 = v.comprovanteVinculo.comprovante.camposAdicionais?.padrao?.cpfAtestador3?: ""
      se (cpfAtestador3 != "") { Atestadores << [Nome:"Atestador", CPF: cpfAtestador3] }
      
      se (v.comprovanteVinculo.comprovante.tipo.tipoPadrao == "GUIA_RECOLHIMENTO" || v.comprovanteVinculo.comprovante.tipo.tipoPadrao == "FATURA"){Tipo = 2}  
      se (v.comprovanteVinculo.comprovante.tipo.tipoPadrao == "RECIBO"){Tipo = 1}
      se (v.comprovanteVinculo.comprovante.tipo.tipoPadrao != "RECIBO" || v.comprovanteVinculo.comprovante.tipo.tipoPadrao != "GUIA_RECOLHIMENTO" || v.comprovanteVinculo.comprovante.tipo.tipoPadrao != "FATURA" ){Tipo = 6}
      
      
      registro = [
        CodigoUnidadeGestora: codigoUnidadeGestora,
        NumeroEmpenho: v.liquidacao.empenho.numeroCadastro.numero,
        AnoEmpenho: exercicio,
        Competencia: exercicio+Caracteres.direita("00"+mes,2),
        NumeroLiquidacaoEmpenho: v.liquidacao.numeroCadastro.numero,
        Tipo: Tipo,//v.comprovanteVinculo.comprovante.tipo.tipoPadrao == "GUIA_RECOLHIMENTO" ? 2 : 1,
        FornecedorEstrangeiro: NaturezaEmitente == "3" ? "Sim" : "Nao",
        NumeroDocumento: v.comprovanteVinculo.comprovante.numero,
        DataEmissao: v.comprovanteVinculo.comprovante.data?.formatar("yyyy-MM-dd")?:"",
        Valor:  v.comprovanteVinculo.valor,
        CpfCnpjNifEmitente: NaturezaEmitente == "3" ? "" : v.comprovanteVinculo.comprovante.credor.credorFisica.pessoaFisica.cpf?:v.comprovanteVinculo.comprovante.credor.credorJuridica.pessoaJuridica.cnpj,
        NaturezaEmitente: NaturezaEmitente,
        Nome: v.comprovanteVinculo.comprovante.credor.nome,
        DataAtestacao: (v.comprovanteVinculo.comprovante.camposAdicionais?.padrao?.dataAtestacao?: v.liquidacao.data).formatar("yyyy-MM-dd"),//v.comprovanteVinculo.comprovante.data?.formatar("yyyy-MM-dd")?:"",
        AnoLiquidacaoDeEmpenho: exercicio,
        CodigoOrgao: v.liquidacao.empenho.despesa.organograma.numero.esquerda(2),
        CodigoUnidadeOrcamentaria: v.liquidacao.empenho.despesa.organograma.numero.subTexto(2,3),
        Atestadores: Atestadores
      ]
      
      chave = [
        NumeroLiquidacaoEmpenho: registro.NumeroLiquidacaoEmpenho,
        Tipo: registro.Tipo,
        NumeroDocumento: registro.NumeroDocumento
      ]
      
      se (!mapaRetorno[chave]){
        mapaRetorno[chave] = registro
      }
    }
  }
  retornar mapaRetorno
}

pEntidade = parametros.pEntidade.selecionado.valor
pExercicio = parametros.pExercicio.valor
pMes = parametros.pMes.selecionado.valor.toInteger()

RemessaLiquidacaoDeEmpenho = getRemessaLiquidacaoDeEmpenho(pExercicio, pEntidade, pMes, 1)
RemessaLiquidacaoEmpenhoFolhaPagamento = getRemessaLiquidacaoEmpenhoFolhaPagamento(pExercicio, pEntidade, pMes, 1)
RemessaLiquidacaoEmpenhoAdiantamento = getRemessaLiquidacaoEmpenhoAdiantamento(pExercicio, pEntidade, pMes, 1)
RemessaLiquidacaoEmpenhoDiaria = getRemessaLiquidacaoEmpenhoDiaria(pExercicio, pEntidade, pMes, 1)
RemessaLiquidacaoEmpenhoNotaFiscal = getRemessaLiquidacaoEmpenhoNotaFiscal(pExercicio, pEntidade, pMes, 1)
RemessaLiquidacaoEmpenhoDocumentoDiverso = getRemessaLiquidacaoEmpenhoDocumentoDiverso(pExercicio, pEntidade, pMes, 1)

lista_LiquidacaoDeEmpenho = RemessaLiquidacaoDeEmpenho.collect{"$it.value.NumeroLiquidacaoEmpenho/$it.value.Ano"}
lista_LiquidacaoEmpenhoFolhaPagamento = RemessaLiquidacaoEmpenhoFolhaPagamento.collect{"$it.value.NumeroLiquidacaoEmpenho/$it.value.AnoLiquidacaoDeEmpenho"}
lista_LiquidacaoEmpenhoAdiantamento = RemessaLiquidacaoEmpenhoAdiantamento.collect{"$it.value.NumeroLiquidacaoEmpenho/$it.value.AnoLiquidacaoDeEmpenho"}
lista_LiquidacaoEmpenhoDiaria = RemessaLiquidacaoEmpenhoDiaria.collect{"$it.value.NumeroLiquidacaoEmpenho/$it.value.AnoLiquidacaoDeEmpenho"}
lista_LiquidacaoEmpenhoNotaFiscal = RemessaLiquidacaoEmpenhoNotaFiscal.collect{"$it.value.NumeroLiquidacaoEmpenho/$it.value.AnoLiquidacaoEmpenho"}
lista_LiquidacaoEmpenhoDocumentoDiverso = RemessaLiquidacaoEmpenhoDocumentoDiverso.collect{"$it.value.NumeroLiquidacaoEmpenho/$it.value.AnoLiquidacaoDeEmpenho"}

listaLiquidacaoAcumulada = lista_LiquidacaoEmpenhoFolhaPagamento + lista_LiquidacaoEmpenhoAdiantamento + lista_LiquidacaoEmpenhoDiaria + lista_LiquidacaoEmpenhoNotaFiscal + lista_LiquidacaoEmpenhoDocumentoDiverso
imprimir "listaLiquidacaoAcumulada_filtrada: ${lista_LiquidacaoDeEmpenho.findAll{!(it in listaLiquidacaoAcumulada)}}"


/*imprimir "lista_LiquidacaoDeEmpenho: $lista_LiquidacaoDeEmpenho"
imprimir "lista_LiquidacaoEmpenhoFolhaPagamento: $lista_LiquidacaoEmpenhoFolhaPagamento"
imprimir "lista_LiquidacaoEmpenhoAdiantamento: $lista_LiquidacaoEmpenhoAdiantamento"
imprimir "lista_LiquidacaoEmpenhoDiaria: $lista_LiquidacaoEmpenhoDiaria"
imprimir "lista_LiquidacaoEmpenhoNotaFiscal: $lista_LiquidacaoEmpenhoNotaFiscal"
imprimir "lista_LiquidacaoEmpenhoDocumentoDiverso: $lista_LiquidacaoEmpenhoDocumentoDiverso"*/

//PM PORTO REAL
//01 - [42963/2026, 42965/2026, 42961/2026, 43039/2026, 43093/2026, 43033/2026, 43085/2026, 43032/2026, 43006/2026, 43007/2026, 43087/2026, 43094/2026]
//02 - [43165/2026, 43334/2026, 43288/2026, 43282/2026, 43283/2026]
//03 - [43452/2026, 43527/2026, 43543/2026, 43541/2026, 43542/2026, 43445/2026, 43546/2026, 43574/2026, 43526/2026, 43544/2026, 43545/2026, 43548/2026, 43626/2026, 43627/2026]
//04 - [43628/2026, 43630/2026, 43632/2026, 43633/2026, 43635/2026, 43637/2026, 43641/2026, 43642/2026, 43643/2026, 43655/2026, 43658/2026, 43660/2026, 43669/2026, 43676/2026, 43677/2026, 43678/2026, 43679/2026, 43680/2026, 43685/2026, 43687/2026, 43688/2026, 43690/2026, 43691/2026, 43692/2026, 43697/2026, 43702/2026, 43703/2026, 43704/2026, 43705/2026, 43718/2026, 43719/2026]
//05 - [43726/2026, 43731/2026, 43733/2026, 43734/2026, 43735/2026, 43737/2026, 43738/2026, 43740/2026, 43748/2026, 43755/2026, 43760/2026, 43761/2026, 43765/2026, 43766/2026, 43770/2026, 43771/2026, 43772/2026, 43773/2026, 43777/2026, 43778/2026, 43780/2026, 43789/2026, 43790/2026, 43816/2026, 43817/2026, 43818/2026]
//06 - [43824/2026, 43825/2026, 43826/2026, 43827/2026, 43836/2026, 43842/2026, 43846/2026, 43857/2026, 43858/2026, 43859/2026, 43860/2026, 43861/2026, 43862/2026, 43863/2026, 43864/2026, 43865/2026, 43866/2026, 43867/2026, 43868/2026, 43869/2026, 43870/2026, 43873/2026, 43883/2026, 43884/2026, 43885/2026, 43886/2026, 43887/2026, 43891/2026, 43892/2026, 43893/2026, 43894/2026, 43895/2026, 43896/2026, 43897/2026, 43899/2026]


//depois criar nos 5 arquivos uma validação que chega se as liquidações aparecem no RemessaLiquidacaoDeEmpenho, vou precisar criar uma variável que pega do arquivo RemessaLiquidacaoDeEmpenho em cada um e fazer o mesmo findAll acima